package com.example.weather.sdk;

import com.example.weather.sdk.exceptions.ErrorCode;
import com.example.weather.sdk.exceptions.WeatherSdkException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Low-level HTTP client for calling the OpenWeather API.
 */
public class WeatherApiClient {

    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public WeatherApiClient(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newHttpClient();
    }

    public WeatherApiClient(String apiKey, HttpClient httpClient) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
    }

    /**
     * Fetches current weather for a city using OpenWeather API.
     *
     * @param cityName City name
     * @return WeatherData object
     * @throws IOException          if network error occurs
     * @throws InterruptedException if interrupted
     * @throws WeatherSdkException  if API returns error
     */
    public WeatherData fetchWeather(String cityName) throws IOException, InterruptedException {
        String url = BASE_URL
                + "?q=" + URLEncoder.encode(cityName, StandardCharsets.UTF_8)
                + "&appid=" + apiKey
                + "&units=metric";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        ensureSuccess(response.statusCode());

        JsonNode root = mapper.readTree(response.body());
        return WeatherData.fromOpenWeather(root);
    }

    private void ensureSuccess(int status) {
        if (status == 200) return;
        switch (status) {
            case 401, 403 -> throw new WeatherSdkException(ErrorCode.AUTH, "Invalid API key", status);
            case 404 -> throw new WeatherSdkException(ErrorCode.NOT_FOUND, "City not found", status);
            default -> {
                if (status >= 500) {
                    throw new WeatherSdkException(ErrorCode.SERVER, "Provider error", status);
                }
                throw new WeatherSdkException(ErrorCode.BAD_REQUEST, "Bad request to provider", status);
            }
        }
    }
}
