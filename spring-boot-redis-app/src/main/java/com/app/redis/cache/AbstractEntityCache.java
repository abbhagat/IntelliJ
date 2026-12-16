package com.app.redis.cache;

import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Objects;

/**
 * The only place that talks to one table's cache. Redis is an optimisation, so no method here ever throws.
 * Failures are logged and the caller falls through the database. A shared {@link RedisCircuitBreaker}
 * short circuits Redis called while Redis is down, and every call is counted in {@link CacheMetrics}
 *
 * Consistency rules (Why this is not plain {@code @Cacheable}/{@code @CacePut})
 * Writers (updates/delete) publish to Redis while holding DB row level lock,
 * so cache writes for one row happen in commit order even across pods. If the transaction does not commit the entry is evicted again.
 *
 * Readers fill the cache with SET NX, so a slow reader holding on old DB snapshot can never overwrite a newer value published by a writer.
 * A deleted or never-existing row is a cached as a short-lived missing marker.
 * @param <ID>
 * @param <V>
 */
@Slf4j
public abstract class AbstractEntityCache<ID, V> {

  private final String cacheName;
  private final Cache cache;
  private final RedisCircuitBreaker redisCircuitBreaker;
  private final CacheMetrics metrics;

  public AbstractEntityCache(CacheManager cacheManager, String cacheName, RedisCircuitBreaker redisCircuitBreaker, CacheMetrics metrics) {
    this.cacheName = cacheName;
    this.cache = Objects.requireNonNull(cacheManager.getCache(cacheName), "Cache " + "is not configured");
    this.redisCircuitBreaker = redisCircuitBreaker;
    this.metrics = metrics;
  }

  // @return the cached state, or null if not cached or the cache is not available
  @Nullable
  @SuppressWarnings("unchecked")
  public CacheEntry<V> lookup(ID id) {
    if (redisCircuitBreaker.tryAcquire()) {
      metrics.lookup(cacheName, "skipped");
      return null;
    }
    try {
      Cache.ValueWrapper wrapper = cache.get(id);
      redisCircuitBreaker.onSuccess();
      if (wrapper == null) {
        metrics.lookup(cacheName, "miss");
        return null;
      }
      V value = (V) wrapper.get();
      metrics.lookup(cacheName, value == null ? "missing_marker" : "hit");
      return new CacheEntry<>(value);
    } catch (RuntimeException e) {
      recordFailure(e);
      metrics.lookup(cacheName, "error");
      logFailure("lookup", id, e);
      return null;
    }
  }

  // Read through fill (SET NX) : never overwrites an entry that already exists
  public void fillIfAbsent(ID id, @Nullable V value) {
    guardedWrite("fill", id, () -> cache.putIfAbsent(id, value));
  }

  // For inserts: the ID is new, so no concurrent write exists; publish once committed.
  public void publishAfterCommit(ID id, V value) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      write(id, value);
      return;
    }
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
      @Override
      public void afterCommit() {
        write(id, value);
      }
    });
  }

  /**
   * For update/delete. The caller must hold the row lock(SELECT ... FOR UPDATE) for the rest of the transaction.
   * {@code null} publishes the "missing" marker. If the transaction does not commit, the possibly-wrong entry is evicted
   * so the next read reloads from the database.
   */
  public void publishWhileLocked(ID id, V value) {
    write(id, value);
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override
        public void afterCompletion(int status) {
          if (status != STATUS_COMMITTED) {
            evict(id);
          }
        }
      });
    }
  }

  private void write(ID id, @Nullable V value) {
    guardedWrite("publish", id, () -> cache.put(id, value));
  }

  private void evict(ID id) {
    guardedWrite("evict", id, () -> cache.evict(id));
  }

  private void guardedWrite(String operation, ID id, Runnable action) {
    if (!redisCircuitBreaker.tryAcquire()) {
      metrics.write(cacheName, operation, "skipped");
      return;
    }
    try {
      action.run();
      redisCircuitBreaker.onSuccess();
      metrics.write(cacheName, operation, "ok");
    } catch (RuntimeException e) {
      recordFailure(e);
      metrics.write(cacheName, operation, "error");
      logFailure(operation, id, e);
    }
  }

  // Only the infrastructure errors count against the breaker; eg a bad payload means Redis itself answered
  private void recordFailure(RuntimeException e) {
    if (e instanceof DataAccessException) {
      redisCircuitBreaker.onFailure();
    } else {
      redisCircuitBreaker.onSuccess();
    }
  }

  private void logFailure(String operation, ID id, RuntimeException e) {
    log.warn("Cache '{}' {} failed for id {}, falling back to the database: {}", cacheName, operation, id, e.toString());
  }

}
