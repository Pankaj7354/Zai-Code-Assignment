package com.ZaiCode.model.client;

import com.ZaiCode.model.WeatherResponse;

public interface WeatherStackClient {
    WeatherResponse fetchCurrentWeather(String city) throws Exception;
}

