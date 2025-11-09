package com.example.weather.sdk;

import com.example.weather.sdk.exceptions.ErrorCode;
import com.example.weather.sdk.exceptions.WeatherSdkException;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Entry point for the Weather SDK.
 * Provides access to current weather data with optional caching and polling.
 *
 * <p>Example usage:
 * <pre>
 *     WeatherSdk sdk = WeatherSdk.create("YOUR_API_KEY", Mode.ON_DEMAND);
 *     WeatherData data = sdk.getWeather("London");
 *     System.out.println(data.getName());
 * </pre>
 */
public class WeatherSdk {

    /** Defines SDK operation mode. */
    public enum Mode { ON_DEMAND, POLLING }

    private static final Map<String, WeatherSdk> instances = new ConcurrentHashMap<>();

    private final String apiKey;
    private final Mode mode;
    private final WeatherApiClient apiClient;
    private final WeatherCache cache;
    private final PollingService pollingService;

    private WeatherSdk(String apiKey, Mode mode) {
        this.apiKey = apiKey;
        this.mode = mode;
        this.apiClient = new WeatherApiClient(apiKey);
        this.cache = new WeatherCache(10, Duration.ofMinutes(10));
        this.pollingService = mode == Mode.POLLING ? new PollingService(this) : null;
    }

    /**
     * Creates new SDK instance for given API key and mode.
     * Only one instance per API key is allowed.
     *
     * @param apiKey OpenWeather API key
     * @param mode SDK mode (on-demand or polling)
     * @return WeatherSdk instance
     * @throws WeatherSdkException if instance with same key already exists
     */
    public static synchronized WeatherSdk create(String apiKey, Mode mode) {
        if (instances.containsKey(apiKey)) {
            throw new WeatherSdkException(ErrorCode.BAD_REQUEST, "SDK instance with this API key already exists", 0);
        }
        WeatherSdk sdk = new WeatherSdk(apiKey, mode);
        instances.put(apiKey, sdk);
        return sdk;
    }

    /**
     * Deletes an SDK instance associated with given API key.
     *
     * @param apiKey API key of the instance
     */
    public static synchronized void delete(String apiKey) {
        WeatherSdk sdk = instances.remove(apiKey);
        if (sdk != null && sdk.pollingService != null) {
            sdk.pollingService.shutdown();
        }
    }

    /**
     * Retrieves weather data for a given city.
     * Returns cached data if fresh, otherwise fetches from API.
     *
     * @param cityName City name
     * @return WeatherData with current conditions
     * @throws WeatherSdkException if API request fails
     */
    public WeatherData getWeather(String cityName) {
        WeatherData cached = cache.get(cityName);
        if (cached != null) return cached;

        try {
            WeatherData data = apiClient.fetchWeather(cityName);
            cache.put(cityName, data);
            return data;
        } catch (IOException e) {
            throw new WeatherSdkException(ErrorCode.NETWORK, "Failed to fetch weather for " + cityName, 0, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherSdkException(ErrorCode.NETWORK, "Interrupted while fetching weather for " + cityName, 0, e);
        }
    }

    /**
     * Returns the weather data for the given city in the standardized JSON format.
     *
     * @param cityName the name of the city to retrieve weather data for
     * @return a JSON string representing the normalized weather data
     * @throws WeatherSdkException if the provider request fails or the data cannot be retrieved
     */
    public String getWeatherJson(String cityName) {
        return getWeather(cityName).toStandardJson();
    }

    /** @return SDK mode */
    public Mode getMode() {
        return mode;
    }

    /** @return internal cache instance */
    WeatherCache getCache() {
        return cache;
    }

    /** @return internal API client */
    WeatherApiClient getApiClient() {
        return apiClient;
    }
}
