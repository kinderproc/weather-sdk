package com.example.weather.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Data transfer object returned by the SDK. Provides convenient getters
 * and a method to produce the "standard" nested JSON structure required by the task.
 */
public class WeatherData {

    private final String weatherMain;
    private final String weatherDescription;
    private final double temp;
    private final double feelsLike;
    private final int visibility;
    private final double windSpeed;
    private final long datetime;
    private final int timezone;
    private final String name;
    private final long sunrise;
    private final long sunset;

    public WeatherData(String weatherMain, String weatherDescription, double temp, double feelsLike,
                       int visibility, double windSpeed, long datetime, int timezone,
                       String name, long sunrise, long sunset) {
        this.weatherMain = weatherMain;
        this.weatherDescription = weatherDescription;
        this.temp = temp;
        this.feelsLike = feelsLike;
        this.visibility = visibility;
        this.windSpeed = windSpeed;
        this.datetime = datetime;
        this.timezone = timezone;
        this.name = name;
        this.sunrise = sunrise;
        this.sunset = sunset;
    }

    /** Builds WeatherData from OpenWeather raw JSON. */
    static WeatherData fromOpenWeather(JsonNode root) {
        String main = root.path("weather").isArray() && root.path("weather").size() > 0
                ? root.path("weather").get(0).path("main").asText(null) : null;
        String description = root.path("weather").isArray() && root.path("weather").size() > 0
                ? root.path("weather").get(0).path("description").asText(null) : null;
        double temp = root.path("main").path("temp").asDouble(Double.NaN);
        double feelsLike = root.path("main").path("feels_like").asDouble(Double.NaN);
        int visibility = root.path("visibility").asInt(0);
        double windSpeed = root.path("wind").path("speed").asDouble(Double.NaN);
        long dt = root.path("dt").asLong(0);
        int timezone = root.path("timezone").asInt(0);
        String name = root.path("name").asText(null);
        long sunrise = root.path("sys").path("sunrise").asLong(0);
        long sunset = root.path("sys").path("sunset").asLong(0);

        return new WeatherData(main, description, temp, feelsLike, visibility, windSpeed, dt, timezone, name, sunrise, sunset);
    }

    /**
     * Produces the nested JSON (as String) in the exact structure required by the assignment.
     */
    public String toStandardJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        Map<String, Object> weather = new LinkedHashMap<>();
        weather.put("main", weatherMain);
        weather.put("description", weatherDescription);
        map.put("weather", weather);

        Map<String, Object> temperature = new LinkedHashMap<>();
        temperature.put("temp", temp);
        temperature.put("feels_like", feelsLike);
        map.put("temperature", temperature);

        map.put("visibility", visibility);

        Map<String, Object> wind = new LinkedHashMap<>();
        wind.put("speed", windSpeed);
        map.put("wind", wind);

        map.put("datetime", datetime);

        Map<String, Object> sys = new LinkedHashMap<>();
        sys.put("sunrise", sunrise);
        sys.put("sunset", sunset);
        map.put("sys", sys);

        map.put("timezone", timezone);
        map.put("name", name);

        try {
            return new ObjectMapper().writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    // Getters
    public String getWeatherMain() { return weatherMain; }
    public String getWeatherDescription() { return weatherDescription; }
    public double getTemp() { return temp; }
    public double getFeelsLike() { return feelsLike; }
    public int getVisibility() { return visibility; }
    public double getWindSpeed() { return windSpeed; }
    public long getDatetime() { return datetime; }
    public int getTimezone() { return timezone; }
    public String getName() { return name; }
    public long getSunrise() { return sunrise; }
    public long getSunset() { return sunset; }
}
