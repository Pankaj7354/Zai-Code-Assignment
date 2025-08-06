package com.ZaiCode.model.client;

import com.ZaiCode.model.WeatherResponse;

public interface OpenWeatherMapClient {
    WeatherResponse fetchCurrentWeather(String city) throws Exception;
}
