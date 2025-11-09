package com.example.weather.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherDto {
    private String weatherMain;
    private String weatherDescription;
    private double temp;
    private double feelsLike;
    private int visibility;
    private double windSpeed;
    private long datetime;
    private int timezone;
    private String name;
    private long sunrise;
    private long sunset;
}
