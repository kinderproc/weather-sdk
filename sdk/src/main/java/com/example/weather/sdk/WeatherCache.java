package com.example.weather.sdk;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Simple in-memory LRU cache with TTL.
 * Synchronized methods keep order/TTL checks consistent.
 * No external deps like Caffeine/Guava.
 * Fine for ≤10 cities and low contention.
 */
public class WeatherCache {

    private final int maxSize;
    private final Duration ttl;
    private final Map<String, CacheEntry> store;

    public WeatherCache(int maxSize, Duration ttl) {
        this.maxSize = maxSize;
        this.ttl = ttl;
        this.store = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                return size() > WeatherCache.this.maxSize;
            }
        };
    }

    public synchronized WeatherData get(String city) {
        CacheEntry entry = store.get(city);
        if (entry == null) return null;
        if (Duration.between(entry.timestamp, Instant.now()).compareTo(ttl) > 0) {
            store.remove(city);
            return null;
        }
        return entry.data;
    }

    public synchronized void put(String city, WeatherData data) {
        store.put(city, new CacheEntry(data, Instant.now()));
    }

    /** Returns a snapshot of cached city keys for polling. */
    public synchronized Set<String> keySetSnapshot() {
        return new HashSet<>(store.keySet());
    }

    private static class CacheEntry {
        final WeatherData data;
        final Instant timestamp;
        CacheEntry(WeatherData data, Instant timestamp) {
            this.data = data;
            this.timestamp = timestamp;
        }
    }
}
