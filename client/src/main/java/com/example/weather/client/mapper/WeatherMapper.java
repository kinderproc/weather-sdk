package com.example.weather.client.mapper;

import com.example.weather.client.dto.WeatherDto;
import com.example.weather.sdk.WeatherData;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WeatherMapper {

    WeatherDto toDto(WeatherData data);
}
