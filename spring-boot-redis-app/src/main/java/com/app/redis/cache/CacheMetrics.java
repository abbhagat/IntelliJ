package com.app.redis.cache;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Getter
@Component
public class CacheMetrics {

  private final MeterRegistry meterRegistry;

  public CacheMetrics(MeterRegistry meterRegistry) {
    this.meterRegistry = meterRegistry;
  }

  @Autowired
  public CacheMetrics(ObjectProvider<MeterRegistry> meterRegistry) {
    this(meterRegistry.getIfAvailable(SimpleMeterRegistry::new));
  }

  public void lookup(String cache, String result) {
    meterRegistry.counter("app.cache.lookups", "cache", cache, "result", result).increment();
  }

  public void write(String cache, String result) {
    meterRegistry.counter("app.cache.writes", "cache", cache, "result", result).increment();
  }

  public void write(String cache, String op, String result) {
    meterRegistry.counter("app.cache.writes", "cache", cache, "op", op, "result", result).increment();
  }

  public void breakerTransition(String to) {
    meterRegistry.counter("app.cache.breaker.transitions", "to", to).increment();
  }

  public void warmupEntries(String cache, long count) {
    meterRegistry.counter("app.cache.warmup.entries", "cache", cache).increment(count);
  }

  public void warmupRun(String cache, String result, Duration took) {
    meterRegistry.counter("app.cache.warmup.runs", "cache", cache, "result", result).increment();
    meterRegistry.timer("app.cache.warmup.duration","cache", cache).record(took);
  }

}
