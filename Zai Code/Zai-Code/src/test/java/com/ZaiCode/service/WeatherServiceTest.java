package com.ZaiCode.service;

import com.ZaiCode.config.CacheConfig;
import com.ZaiCode.model.WeatherResponse;
import com.ZaiCode.model.client.OpenWeatherMapClient;
import com.ZaiCode.model.client.WeatherStackClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class WeatherServiceTest {
    private WeatherStackClient mockPrimary;
    private OpenWeatherMapClient mockFallback;
    private WeatherService service;

    @BeforeEach
    void setUp() {
        mockPrimary = mock(WeatherStackClient.class);
        mockFallback = mock(OpenWeatherMapClient.class);
        // Use simple cache manager for tests (ignores TTL)
        CacheManager cm = new ConcurrentMapCacheManager("weather");
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        ctx.registerBean(CacheManager.class, () -> cm);
        ctx.register(CacheConfig.class);
        ctx.refresh();
        service = new WeatherService(mockPrimary, mockFallback);
    }

    @Test
    void testPrimarySuccess() throws Exception {
        WeatherResponse resp = new WeatherResponse(20.0, 5.0);
        when(mockPrimary.fetchCurrentWeather("Melbourne")).thenReturn(resp);
        WeatherResponse result = service.getWeather("Melbourne");
        assertEquals(20.0, result.getTemperatureDegrees());
        verify(mockPrimary, times(1)).fetchCurrentWeather("Melbourne");
        verify(mockFallback, never()).fetchCurrentWeather(anyString());
    }

    @Test
    void testFailoverSuccess() throws Exception {
        when(mockPrimary.fetchCurrentWeather("Melbourne")).thenThrow(new RuntimeException());
        WeatherResponse fallbackResp = new WeatherResponse(15.0, 3.0);
        when(mockFallback.fetchCurrentWeather("Melbourne")).thenReturn(fallbackResp);
        WeatherResponse result = service.getWeather("Melbourne");
        assertEquals(15.0, result.getTemperatureDegrees());
        verify(mockPrimary, times(1)).fetchCurrentWeather("Melbourne");
        verify(mockFallback, times(1)).fetchCurrentWeather("Melbourne");
    }

    @Test
    void testBothFailReturnLastKnown() throws Exception {
        // set a known last response
        service = new WeatherService(mockPrimary, mockFallback);
        // simulate initial cache fill
        WeatherResponse initial = new WeatherResponse(10.0, 2.0);
        when(mockPrimary.fetchCurrentWeather("Melbourne")).thenReturn(initial);
        service.getWeather("Melbourne");

        // now both fail
        when(mockPrimary.fetchCurrentWeather("Melbourne")).thenThrow(new RuntimeException());
        when(mockFallback.fetchCurrentWeather("Melbourne")).thenThrow(new RuntimeException());
        WeatherResponse result = service.getWeather("Melbourne");
        assertEquals(10.0, result.getTemperatureDegrees());
    }

    @Test
    void testCacheBehavior() throws Exception {
        WeatherResponse resp = new WeatherResponse(25.0, 4.0);
        when(mockPrimary.fetchCurrentWeather("Melbourne")).thenReturn(resp);
        // First call fetches
        WeatherResponse first = service.getWeather("Melbourne");
        // Change mock to throw if called again
        when(mockPrimary.fetchCurrentWeather("Melbourne")).thenThrow(new RuntimeException());
        WeatherResponse second = service.getWeather("Melbourne");
        // Should return cached without primary invoked again
        assertEquals(25.0, second.getTemperatureDegrees());
    }
}
