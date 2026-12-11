package com.app.redis.dto;

import com.app.redis.model.Location;

// API response and the Object stored in Redis cache(never the JPA entity)
public record LocRes(Long deptId, String deptName, String deptLoc) {

  public static LocRes from(Location location) {
    return new LocRes(location.getLocId(), location.getCity(), location.getCountryCode());
  }
}
