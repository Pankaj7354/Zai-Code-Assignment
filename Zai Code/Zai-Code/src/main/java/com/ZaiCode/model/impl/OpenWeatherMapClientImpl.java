package com.ZaiCode.model.impl;

import com.ZaiCode.model.WeatherResponse;
import com.ZaiCode.model.client.OpenWeatherMapClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OpenWeatherMapClientImpl implements OpenWeatherMapClient {
    @Value("${weather.api.openweathermap.url}")
    private String baseUrl;
    @Value("${weather.api.openweathermap.key}")
    private String apiKey;

    private final RestTemplate rest = new RestTemplate();

    @Override
    public WeatherResponse fetchCurrentWeather(String city) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("q", city)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .toUriString();
        var resp = rest.getForObject(url, java.util.Map.class);
        var main = (java.util.Map<?, ?>) resp.get("main");
        var wind = (java.util.Map<?, ?>) resp.get("wind");
        double temp = ((Number) main.get("temp")).doubleValue();
        double windSpeed = ((Number) wind.get("speed")).doubleValue();
        return new WeatherResponse(temp, windSpeed);
    }
}