package com.app.redis.cache;

import com.app.redis.config.BreakerProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.LongSupplier;

@Slf4j
@Component
public class RedisCircuitBreaker {

  enum State {CLOSED, HALF_OPEN, OPEN}

  private final boolean enabled;
  private final int failureThreshold;
  private final long openNanos;
  private final LongSupplier nanoClock;
  private final CacheMetrics metrics;

  private volatile State state = State.CLOSED;
  private int consecutiveFailures;
  private long stateSinceNanos;

  @Autowired

  public RedisCircuitBreaker(BreakerProperties properties, CacheMetrics metrics) {
    this(properties.enabled(), properties.failureThreshold(), properties.openDuration(), System::nanoTime, metrics);
  }

  public RedisCircuitBreaker(boolean enabled, int failureThreshold, Duration openDuration, LongSupplier nanoClock, CacheMetrics metrics) {
    this.enabled = enabled;
    this.failureThreshold = failureThreshold;
    this.openNanos = openDuration.toNanos();
    this.nanoClock = nanoClock;
    this.metrics = metrics;
    metrics.getMeterRegistry().gauge("app.cache.breaker.state", this, RedisCircuitBreaker::stateCode);
  }

  // Return true if the caller may call Redis; false means skip it and use the database.
  public synchronized boolean tryAcquire() {
    if (!enabled) {
      return true;
    }
    long now = nanoClock.getAsLong();
    switch (state) {
      case CLOSED:
        return true;
      case OPEN:
        if (now - stateSinceNanos >= openNanos) {
          transistionTo(State.HALF_OPEN, now);
          return true;  // the caller is the probe
        }
        return false;
      default:  // HALF_OPEN : a probe is in flight; replace it only if it never reported back
        if (now - stateSinceNanos >= openNanos) {
          stateSinceNanos = now;
          return true;
        }
        return false;
    }
  }

  public synchronized void onSuccess() {
    if (state == State.HALF_OPEN) {
      transistionTo(State.CLOSED, nanoClock.getAsLong());
    } else if (state == State.CLOSED) {
      consecutiveFailures = 0;
    }
  }

  public synchronized void onFailure() {
    if (state == State.HALF_OPEN) {
      transistionTo(State.CLOSED, nanoClock.getAsLong());
    } else if (state == State.CLOSED && ++consecutiveFailures >= failureThreshold) {
      transistionTo(State.OPEN, nanoClock.getAsLong());
    }
  }

  State state() {
    return state;
  }

  double stateCode() {
    return state.ordinal();
  }

  private void transistionTo(State next, long now) {
    log.warn("Redis circuit breaker {} -> {}", state, next);
    state = next;
    stateSinceNanos = now;
    consecutiveFailures = 0;
    metrics.breakerTransition(next.name().toLowerCase());
  }

}
