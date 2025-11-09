package com.example.weather.client.service;

import com.example.weather.client.dto.WeatherDto;
import com.example.weather.client.mapper.WeatherMapper;
import com.example.weather.sdk.WeatherSdk;
import com.example.weather.sdk.exceptions.ErrorCode;
import com.example.weather.sdk.exceptions.WeatherSdkException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final WeatherSdk weatherSdk;
    private final WeatherMapper mapper;

    @Retryable(
        retryFor = WeatherSdkException.class,
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2.0)
    )
    public WeatherDto getWeather(String city) {
        log.info("Requesting weather for city='{}'", city);
        return mapper.toDto(weatherSdk.getWeather(city));
    }

    @Recover
    public WeatherDto recover(WeatherSdkException ex, String city) {
        if (ex.getCode() == ErrorCode.NETWORK || ex.getCode() == ErrorCode.SERVER) {
            // TODO: fallback (kind of return cache or throw error)
        }
        throw ex;
    }
}
