package com.app.redis.cache;

public abstract class AbstractEntityCache<ID, V> {

  public void publishAfterCommit(ID idOf, V response) {
  }

  public CacheEntry<V> lookup(ID id) {
    return null;
  }

  public void fillIfAbsent(ID id, V loaded) {
  }

  public void publishWhileLocked(ID id, V response) {
  }
}
