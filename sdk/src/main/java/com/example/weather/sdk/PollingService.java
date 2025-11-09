package com.example.weather.sdk;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Background polling service that periodically refreshes cached cities.
 * Default interval is 5 minutes.
 * For such interval and 10 cities single-thread executor is enough.
 * It can be improved later on.
 */
class PollingService {

    // Using system logger to minimize
    private static final System.Logger LOG = System.getLogger(PollingService.class.getName());
    private final WeatherSdk sdk;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Duration interval = Duration.ofMinutes(5);

    PollingService(WeatherSdk sdk) {
        this.sdk = sdk;
        scheduler.scheduleAtFixedRate(this::tick, interval.toSeconds(), interval.toSeconds(), TimeUnit.SECONDS);
    }

    private void tick() {
        try {
            var cities = sdk.getCache().keySetSnapshot();
            for (String city : cities) {
                try {
                    var fresh = sdk.getApiClient().fetchWeather(city);
                    sdk.getCache().put(city, fresh);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    LOG.log(System.Logger.Level.WARNING, "Polling interrupted while updating city {0}", city);
                    return;
                } catch (Exception ex) {
                    LOG.log(System.Logger.Level.WARNING, "Polling error updating city {0}: {1}", city, ex.getMessage());
                }
            }
        } catch (Exception ex) {
            LOG.log(System.Logger.Level.WARNING, "Polling cycle failed: {0}", ex.getMessage());
        }
    }

    void shutdown() {
        scheduler.shutdownNow();
        try {
            scheduler.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
