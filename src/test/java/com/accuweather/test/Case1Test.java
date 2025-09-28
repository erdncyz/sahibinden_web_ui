package com.accuweather.test;

import com.accuweather.model.WeatherData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.Test;
import reactor.core.publisher.Mono;

import static org.testng.Assert.*;

@Slf4j
@SpringBootTest
public class Case1Test extends AbstractTestNGSpringContextTests {
    
    @Autowired
    private com.accuweather.service.ApiService apiService;
    
    private BaseTest baseTest;
    private com.accuweather.page.HomePage homePage;
    
    @Test
    public void testHottestDayComparison() {
        try {
            log.info("Starting Case 1: Hottest day comparison test");
            
            // Step 1: Launch app and verify home page
            initializeDriverAndOnboarding();
            assertTrue(homePage.isHomePageLoaded(), "Home page should be loaded");
            log.info("App launched successfully and onboarding completed");
            
            // Step 2: Get location key for Istanbul, Turkey
            log.info("Getting location key for Istanbul, Turkey");
            String locationKey = apiService.getLocationKey("Istanbul").block();
            log.info("Location key for Istanbul: {}", locationKey);
            
            // Step 3: Get current conditions from API using the location key
            log.info("Calling API for location key: {}", locationKey);
            Mono<WeatherData> currentConditionsMono = apiService.getCurrentConditions(locationKey);
            WeatherData currentConditions = currentConditionsMono.block();
            
            log.info("API Response received: {}", currentConditions);
            if (currentConditions != null) {
                log.info("Current conditions - Temperature: {}, Weather: {}", 
                    currentConditions.getTemperature(), 
                    currentConditions.getWeatherText());
            }
            
            assertNotNull(currentConditions, "Current conditions data should not be null");
            
            // Step 4: Get current temperature from API data and convert to Fahrenheit
            double apiTemperatureCelsius = currentConditions.getTemperature().getMetric().getValue();
            double apiTemperature = celsiusToFahrenheit(apiTemperatureCelsius);
            log.info("API Temperature: {}°C -> {}°F", apiTemperatureCelsius, apiTemperature);
            
            // Step 5: Get current temperature from app
            String appTemperature = homePage.getCurrentTemperature();
            log.info("App Temperature: {}", appTemperature);
            
            // Step 6: Compare API and App temperatures
            log.info("Comparing temperatures - API: {}°C, App: {}", apiTemperature, appTemperature);
            compareTemperatures(apiTemperature, appTemperature);
            
            log.info("Case 1 test completed successfully");
            
        } catch (Exception e) {
            log.error("Case 1 test failed: {}", e.getMessage(), e);
            fail("Test failed with exception: " + e.getMessage());
        } finally {
            if (baseTest != null) {
                baseTest.tearDown();
            }
        }
    }
    
    private void initializeDriverAndOnboarding() throws Exception {
        log.info("Initializing driver and handling onboarding...");
        baseTest = new BaseTest();
        baseTest.setUp();
        this.homePage = baseTest.homePage;
        log.info("Driver initialized and onboarding completed");
    }
    
    private double celsiusToFahrenheit(double celsius) {
        return (celsius * 9.0 / 5.0) + 32.0;
    }
    
    private void compareTemperatures(double apiTemperature, String appTemperature) {
        double appTempValue = extractNumericValue(appTemperature);
        assertTrue(Math.abs(appTempValue - apiTemperature) <= 2.0, 
                String.format("Temperature mismatch: API=%.1f°F, App=%.1f°F", apiTemperature, appTempValue));
        log.info("Temperature comparison passed - API: {}°F, App: {}°F", apiTemperature, appTempValue);
        log.info("Weather data comparison completed successfully");
    }
    
    private double extractNumericValue(String text) {
        if (text == null || text.isEmpty()) {
            return 0.0;
        }
        String numericText = text.replaceAll("[^0-9.-]", "");
        try {
            return Double.parseDouble(numericText);
        } catch (NumberFormatException e) {
            log.warn("Could not parse numeric value from: {}", text);
            return 0.0;
        }
    }
}
