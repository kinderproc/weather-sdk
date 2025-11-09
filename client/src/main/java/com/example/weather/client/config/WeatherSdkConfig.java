package com.example.weather.client.config;

import com.example.weather.sdk.WeatherSdk;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WeatherSdkConfig {

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.mode:ON_DEMAND}")
    private String mode;

    @Bean(destroyMethod = "")
    public WeatherSdk weatherSdk() {
        WeatherSdk.Mode m = WeatherSdk.Mode.valueOf(mode);
        return WeatherSdk.create(apiKey, m);
    }

    @PreDestroy
    public void cleanup() {
        WeatherSdk.delete(apiKey);
    }
}
