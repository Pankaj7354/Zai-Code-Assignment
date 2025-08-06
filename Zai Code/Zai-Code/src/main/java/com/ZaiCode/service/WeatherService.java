package com.ZaiCode.service;

import com.ZaiCode.model.WeatherResponse;
import com.ZaiCode.model.client.OpenWeatherMapClient;
import com.ZaiCode.model.client.WeatherStackClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {
    private final WeatherStackClient primary;
    private final OpenWeatherMapClient fallback;
    private WeatherResponse lastKnown;

    public WeatherService(WeatherStackClient primary, OpenWeatherMapClient fallback) {
        this.primary = primary;
        this.fallback = fallback;
    }

    @Cacheable(value = "weather", key = "#city")
    public WeatherResponse getWeather(String city) {
        try {
            lastKnown = primary.fetchCurrentWeather(city);
            return lastKnown;
        } catch (Exception e1) {
            try {
                lastKnown = fallback.fetchCurrentWeather(city);
                return lastKnown;
            } catch (Exception e2) {
                // both providers failed
                return lastKnown;
            }
        }
    }
}