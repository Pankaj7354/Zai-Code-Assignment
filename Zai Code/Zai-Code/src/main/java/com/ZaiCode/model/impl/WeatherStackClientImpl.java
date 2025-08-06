package com.ZaiCode.model.impl;

import com.ZaiCode.model.WeatherResponse;
import com.ZaiCode.model.client.WeatherStackClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class WeatherStackClientImpl implements WeatherStackClient {
    @Value("${weather.api.weatherstack.url}")
    private String baseUrl;
    @Value("${weather.api.weatherstack.key}")
    private String apiKey;

    private final RestTemplate rest = new RestTemplate();

    @Override
    public WeatherResponse fetchCurrentWeather(String city) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("access_key", apiKey)
                .queryParam("query", city)
                .toUriString();
        // Actual response mapping omitted for brevity
        var resp = rest.getForObject(url, java.util.Map.class);
        var current = (java.util.Map<?, ?>) resp.get("current");
        double temp = ((Number) current.get("temperature")).doubleValue();
        double wind = ((Number) current.get("wind_speed")).doubleValue();
        return new WeatherResponse(temp, wind);
    }
}
