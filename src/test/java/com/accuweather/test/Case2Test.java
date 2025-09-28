package com.accuweather.test;

import com.accuweather.model.WeatherData;
import com.accuweather.page.DetailsPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testng.annotations.Test;
import reactor.core.publisher.Mono;

import static org.testng.Assert.*;

@Slf4j
@SpringBootTest
public class Case2Test extends BaseTest {
    
    @Autowired
    private com.accuweather.service.ApiService apiService;
    
    @Test
    public void testNewYorkCurrentConditions() {
        try {
            log.info("Starting Case 2: New York current conditions test");
            
            // Step 1: Launch app and verify home page
            assertTrue(homePage.isHomePageLoaded(), "Home page should be loaded");
            log.info("App launched successfully");
            
            // Step 2: Search for New York location
            homePage.searchLocation("New York");
            log.info("Searched for New York location");
            
            // Step 3: Get current conditions from API
            String locationKey = "349727";
            log.info("Calling API for current conditions - Location Key: {}", locationKey);
            Mono<WeatherData> currentConditionsMono = apiService.getCurrentConditions(locationKey);
            WeatherData apiData = currentConditionsMono.block();
            
            log.info("API Current Conditions Response received: {}", apiData);
            if (apiData != null) {
                if (apiData.getTemperature() != null && apiData.getTemperature().getMetric() != null) {
                    log.info("API Temperature: {}°C", apiData.getTemperature().getMetric().getValue());
                }
                if (apiData.getWeatherText() != null) {
                    log.info("API Weather Text: {}", apiData.getWeatherText());
                }
                if (apiData.getRelativeHumidity() != null) {
                    log.info("API Humidity: {}%", apiData.getRelativeHumidity());
                }
                if (apiData.getWind() != null && apiData.getWind().getSpeed() != null && apiData.getWind().getSpeed().getMetric() != null) {
                    log.info("API Wind Speed: {} km/h", apiData.getWind().getSpeed().getMetric().getValue());
                }
            }
            
            assertNotNull(apiData, "Current conditions data should not be null");
            log.info("Retrieved current conditions from API");
            
            // Step 4: Navigate to current conditions details in app
            homePage.navigateToDetails();
            
            // Step 5: Get current conditions from app
            DetailsPage detailsPage = new DetailsPage(driver);
            assertTrue(detailsPage.isDetailsPageLoaded(), "Details page should be loaded");
            
            String appTemperature = detailsPage.getTemperature();
            String appHumidity = detailsPage.getHumidity();
            String appWindSpeed = detailsPage.getWindSpeed();
            String appPressure = detailsPage.getPressure();
            String appVisibility = detailsPage.getVisibility();
            String appUVIndex = detailsPage.getUVIndex();
            
            log.info("App Current Conditions Data:");
            log.info("App Temperature: {}", appTemperature);
            log.info("App Humidity: {}", appHumidity);
            log.info("App Wind Speed: {}", appWindSpeed);
            log.info("App Pressure: {}", appPressure);
            log.info("App Visibility: {}", appVisibility);
            log.info("App UV Index: {}", appUVIndex);
            log.info("Retrieved current conditions from app");
            
            // Step 6: Compare current conditions
            compareCurrentConditions(apiData, appTemperature, appHumidity, appWindSpeed, 
                                   appPressure, appVisibility, appUVIndex);
            
            log.info("Case 2 test completed successfully");
            
        } catch (Exception e) {
            log.error("Case 2 test failed: {}", e.getMessage(), e);
            fail("Test failed with exception: " + e.getMessage());
        }
    }
    
    private void compareCurrentConditions(WeatherData apiData, 
                                       String appTemperature, 
                                       String appHumidity, 
                                       String appWindSpeed,
                                       String appPressure,
                                       String appVisibility,
                                       String appUVIndex) {
        if (apiData.getTemperature() != null && apiData.getTemperature().getMetric() != null) {
            double apiTempValue = apiData.getTemperature().getMetric().getValue();
            double appTempValue = extractNumericValue(appTemperature);
            
            assertTrue(Math.abs(appTempValue - apiTempValue) <= 1.0, 
                    String.format("Temperature mismatch: API=%.1f°C, App=%.1f°C", apiTempValue, appTempValue));
            
            log.info("Temperature comparison passed: API=%.1f°C, App=%.1f°C", apiTempValue, appTempValue);
        }
        
        if (apiData.getWeatherText() != null) {
            log.info("API Weather Text: {}", apiData.getWeatherText());
            log.info("App Weather Description: {}", appTemperature);
        }
        
        log.info("Current conditions comparison completed successfully");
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
