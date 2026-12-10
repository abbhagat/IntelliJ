package com.app.redis.config;

// Single source of truth for cache names and Redis keys layout (shared by the cache manager and thw warmer)
public final class CacheNames {

  public static final String KEY_PREFIX = "department-service";
  public static final String DEPARTMENTS = "departments";

  private CacheNames() {
    // private constructor to prevent instantiation
  }

  public static String prefixFor(String cacheName) {
    return KEY_PREFIX + cacheName + ":";
  }

  public static String key(String cacheName, Object id) {
    return prefixFor(cacheName) + id;
  }

  // Pre-table warm up lock and completion marker, so table warm independently
  public static String warmupLockKey(String cacheName) {
    return KEY_PREFIX + "warmup:" + cacheName + ":lock";
  }

  public static String warmupDoneKey(String cacheName) {
    return KEY_PREFIX + "warmup:" + cacheName + ":done";
  }

  public static String departmentKey(Long depId) {
    return prefixFor(DEPARTMENTS) + depId;
  }

  public static String employeeKey(Long empId) {
    return prefixFor(DEPARTMENTS) + empId;
  }

  public static String locationKey(Long locId) {
    return prefixFor(DEPARTMENTS) + locId;
  }

}
