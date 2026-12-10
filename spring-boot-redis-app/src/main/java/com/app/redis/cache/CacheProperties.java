package com.app.redis.cache;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.cache")
public record CacheProperties(@DefaultValue("24h") Duration ttl, @DefaultValue("60s") Duration notFoundTtl, @DefaultValue Warmup warmup) {

  public CacheProperties {
    requirePositive(ttl, "app.cache.ttl");
    requirePositive(notFoundTtl, "app.cache.not-found-ttl");
  }

  public record Warmup(@DefaultValue("true") Duration enabled,
                       @DefaultValue("500") int batchSize,
                       @DefaultValue("6h") Duration refreshInterval,
                       @DefaultValue("5m") Duration lockTtl) {
    public Warmup {
      if (batchSize < 1) {
        throw new IllegalArgumentException("app.cache.warmup");
      }
      requirePositive(refreshInterval, "app.cache.ttl");
      requirePositive(lockTtl, "app.cache.not-found-ttl");
    }

  }

  private static void requirePositive(Duration ttl, String property) {
    if (ttl == null || ttl.isZero() || ttl.isNegative()) {
      throw new IllegalArgumentException(property + " must be a positive duration");
    }
  }

}
