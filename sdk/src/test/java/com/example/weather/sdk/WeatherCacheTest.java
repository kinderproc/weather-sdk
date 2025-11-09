package com.example.weather.sdk;

import org.junit.jupiter.api.Test;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class WeatherCacheTest {

    @Test
    void returnsNullWhenExpired() throws Exception {
        WeatherCache cache = new WeatherCache(10, Duration.ofMillis(30));
        WeatherData data = new WeatherData("Clouds","scattered",10,9,10000,3.2,1,0,"City",2,3);
        cache.put("City", data);

        Thread.sleep(50);
        assertNull(cache.get("City"));
    }

    @Test
    void evictsLeastRecentlyUsedWhenOverCapacity() {
        WeatherCache cache = new WeatherCache(2, Duration.ofMinutes(5));
        WeatherData d = new WeatherData("Clouds","scattered",10,9,10000,3.2,1,0,"X",2,3);

        cache.put("A", d);
        cache.put("B", d);

        assertNotNull(cache.get("A"));

        cache.put("C", d);
        assertNotNull(cache.get("A"));
        assertNull(cache.get("B")); // B should be evicted
        assertNotNull(cache.get("C"));
    }
}
