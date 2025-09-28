package com.accuweather.service;

import com.accuweather.model.WeatherData;
import reactor.core.publisher.Mono;

/**
 * Strategy interface for API services
 * Uses Strategy Pattern for different API implementations
 */
public interface ApiService {
    
    /**
     * Get current weather conditions for a location
     * @param locationKey Location key for the API call
     * @return Mono containing WeatherData
     */
    Mono<WeatherData> getCurrentConditions(String locationKey);
    
    /**
     * Get 10-day weather forecast for a location
     * @param locationKey Location key for the API call
     * @return Mono containing WeatherData with daily forecasts
     */
    Mono<WeatherData> getDailyForecast(String locationKey);
    
    /**
     * Get location key for a city name
     * @param cityName Name of the city
     * @return Mono containing location key
     */
    Mono<String> getLocationKey(String cityName);
}
