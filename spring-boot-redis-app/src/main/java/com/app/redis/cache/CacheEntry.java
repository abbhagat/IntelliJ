package com.app.redis.cache;

import org.jspecify.annotations.Nullable;

public record CacheEntry<V>(@Nullable V value) {}
