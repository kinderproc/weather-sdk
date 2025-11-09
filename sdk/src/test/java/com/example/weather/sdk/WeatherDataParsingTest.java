package com.example.weather.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherDataParsingTest {

    @Test
    void fromOpenWeather_parsesAllExpectedFields() throws Exception {
        String json = """
        {"weather":[{"main":"Clouds","description":"broken clouds"}],
         "main":{"temp":12.91,"feels_like":12.48},
         "visibility":10000,
         "wind":{"speed":4.02},
         "dt":1762712555,
         "sys":{"sunrise":1762670629,"sunset":1762705229},
         "timezone":0,"name":"London"}
        """;
        JsonNode root = new ObjectMapper().readTree(json);

        WeatherData data = WeatherData.fromOpenWeather(root);

        assertEquals("Clouds", data.getWeatherMain());
        assertEquals("broken clouds", data.getWeatherDescription());
        assertEquals(12.91, data.getTemp(), 0.001);
        assertEquals(12.48, data.getFeelsLike(), 0.001);
        assertEquals(10000, data.getVisibility());
        assertEquals(4.02, data.getWindSpeed(), 0.001);
        assertEquals(1762712555L, data.getDatetime());
        assertEquals(0, data.getTimezone());
        assertEquals("London", data.getName());
        assertEquals(1762670629L, data.getSunrise());
        assertEquals(1762705229L, data.getSunset());
    }
}
