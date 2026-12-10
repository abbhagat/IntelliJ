package com.app.redis.config;

// Circuit breaker around Redis call: stop paying the command timeout while Redis is down

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.cache.breaker")
public record BreakerProperties(@DefaultValue("true") boolean enabled,
                                @DefaultValue("5") int failureThreshold,
                                @DefaultValue("10s") Duration openDuration) {

  public BreakerProperties {
    if (failureThreshold < 1) {
      throw new IllegalArgumentException("app.cache.breaker.failure-threshold must be >= 1");
    }
    if (openDuration == null || openDuration.isZero() || openDuration().isNegative()) {
      throw new IllegalArgumentException("app.cache.breaker.open-duration must be a positive duration");
    }
  }
}
