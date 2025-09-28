package com.accuweather.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for API settings
 * Uses Configuration Properties pattern
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "accuweather.api")
public class ApiConfig {
    
    private String baseUrl = "https://dataservice.accuweather.com";
    private String apiKey;
    private int timeout = 30000;
    private int retryAttempts = 3;
    
    // AccuWeather specific endpoints
    private String currentConditionsEndpoint = "/currentconditions/v1";
    private String dailyForecastEndpoint = "/forecasts/v1/daily/5day";
    private String locationSearchEndpoint = "/locations/v1/cities/search";
    
    // Getter methods for compatibility
    public String getApiKey() {
        return apiKey;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public String getCurrentConditionsEndpoint() {
        return currentConditionsEndpoint;
    }
    
    public String getLocationSearchEndpoint() {
        return locationSearchEndpoint;
    }
    
    public String getDailyForecastEndpoint() {
        return dailyForecastEndpoint;
    }
}
