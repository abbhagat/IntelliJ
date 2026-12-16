package com.app.redis.cache;

import com.app.redis.config.CacheNames;
import com.app.redis.dto.DepartmentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DepartmentCache extends AbstractEntityCache<Long, DepartmentResponse> {

  public DepartmentCache(CacheManager cacheManager, RedisCircuitBreaker redisCircuitBreaker, CacheMetrics metrics) {
    super(cacheManager, CacheNames.DEPARTMENTS, redisCircuitBreaker, metrics);
  }

}
