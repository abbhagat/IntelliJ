package com.app.redis.cache;

import com.app.redis.config.CacheNames;
import jakarta.annotation.PreDestroy;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// @param <K> the type of the cache key
// @param <V> the type of the cache value
@Slf4j
@AllArgsConstructor
public abstract class AbstractCacheWarmer<K, V> {

  private static final int LOG_EVERY_N_BATCHES = 1000;
  private static final int TTL_JITTER_PERCENT = 10;
  private static final int MAX_WRITE_ATTEMPTS = 3;
  private static final long RETRY_BACKOFF_MILLIS = 200;

  private final String cacheName;
  private final StringRedisTemplate redisTemplate;
  private final RedisSerializer<V> valueSerializer;
  private final RedisLock redisLock;
  private final CacheProperties cacheProperties;
  private final CacheMetrics metrics;
  private final String lockKey;
  private final String doneKey;
  private final String instanceId;
  private volatile boolean stopping;

  // The next batch of rows with a key greater than {@code lastId}, ordered by key(key set pagination)
  protected abstract List<V> fetchBatchAfter(K lastId, Pageable page);

  protected abstract K idOf(V value);

  // A Key smaller than every real key: where the sweep starts
  protected abstract K startAfter();

  @Scheduled(initialDelayString = "${app.cache.warmup.initial-delay:PT10S}", fixedDelayString = "${app.cache.warmup.initial-delay:PT30S}")
  public void scheduledWarmup() {
    try {
      warmIfNeeded();
    } catch (RuntimeException e) {
      log.warn("Cache '{}' warm-up attempt failed, will retry on the next cycle : {}", cacheName, e.toString());
    }
  }

  // @return true if this call completed a full warm-up sweep
  public void warmIfNeeded() {
    if (Boolean.TRUE.equals(redisTemplate.hasKey(doneKey))) {
      return;
    }
    Duration lockTtl = cacheProperties.warmup().lockTtl();
    if (!redisLock.tryAcquire(lockKey, instanceId, lockTtl)) {
      log.debug("Another instance is warming cache '{}'", cacheName);
      return;
    }
    long startedNanos = System.nanoTime();
    String result = "failed";
    try {
      boolean completed = warm(lockTtl);
      result = completed ? "completed" : "aborted";
      if (!completed) {
        return;
      }
      redisTemplate.opsForValue().set(doneKey, Instant.now().toString(), cacheProperties.warmup().refreshInterval());
    } finally {
      metrics.warmupRun(cacheName, result, Duration.ofNanos(System.nanoTime() - startedNanos));
      redisLock.release(lockKey, instanceId);
    }
  }

  private static void pause(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted during cache warm-up", e);
    }
  }

  private boolean warm(Duration lockTtl) {
    Pageable page = PageRequest.ofSize(cacheProperties.warmup().batchSize());
    K lastId = startAfter();
    long total = 0, batches = 0;
    log.info("Cache '{}' warm-up started (instance {}) ", cacheName, instanceId);
    while (!stopping) {
      List<V> batch = fetchBatchAfter(lastId, page);
      if (batch.isEmpty()) {
        log.info("Cache '{}' warm-up finished: {} entries processed ", cacheName, instanceId);
        return true;
      }
      if (!redisLock.renew(lockKey, instanceId, lockTtl)) {
        log.warn("Cache '{}' warm-up lost its lock after {} entries; aborting (another instance continues)", cacheName, total);
        return false;
      }
      writeBatchWithRetry(batch);
      lastId = idOf(batch.get(batch.size() - 1));
      total += batch.size();
      metrics.warmupEntries(cacheName, batch.size());
      if (++batches % LOG_EVERY_N_BATCHES == 0) {
        log.info("Cache '{}' warm-up progress : {} entries", cacheName, total);
      }
    }
    log.info("Cache '{}' warm-up interrupted by shutdown after {} entries", cacheName, total);
    return false;
  }

  /**
   * A pipeline must finish within the Redis command timeout, which a large batch can exceed on a slow or busy network.
   * On failure, retry with the batch split into ever smaller pipelines.
   * Safe to repeat : SET NX never overwrites what an earlier attempt (or a CRUD call) already wrote.
   */
  private void writeBatchWithRetry(List<V> batch) {
    int chunkSize = batch.size();
    int attempt = 1;
    while (true) {
      try {
        for (int from = 0; from < batch.size(); from += chunkSize) {
          writeBatch(batch.subList(from, Integer.min(from + chunkSize, batch.size())));
        }
        return;
      } catch (RuntimeException e) {
        if (attempt >= MAX_WRITE_ATTEMPTS) {
          throw e;
        }
        chunkSize = Integer.max(1, chunkSize / 4);
        log.warn("");
        pause(RETRY_BACKOFF_MILLIS * attempt);
      }
      attempt++;
    }
  }

  private void writeBatch(List<V> batch) {
    redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
      for (V value : batch) {
        connection.stringCommands().set(redisTemplate.getStringSerializer().serialize(CacheNames.key(cacheName, idOf(value))),
            valueSerializer.serialize(value),
            Expiration.seconds(ttlWithJitterSeconds()),
            RedisStringCommands.SetOption.SET_IF_ABSENT);
      }
      return null;
    });
  }

  private long ttlWithJitterSeconds() {
    long ttl = cacheProperties.ttl().toSeconds();
    long maxJitter = ttl * TTL_JITTER_PERCENT / 100;
    return Math.max(1, ttl - ThreadLocalRandom.current().nextLong(maxJitter + 1));
  }

  @PreDestroy
  public void stop() {
    this.stopping = true;
  }
}
