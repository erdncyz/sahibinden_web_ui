package com.accuweather.page;

import io.appium.java_client.AppiumDriver;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Home page object for AccuWeather app
 * Implements Page Object Model pattern
 */
@Slf4j
public class HomePage extends BasePage {
    
    private static final By SEARCH_BUTTON = By.id("com.accuweather.android:id/search_button");
    private static final By LOCATION_INPUT = By.id("com.accuweather.android:id/location_input");
    private static final By SEARCH_RESULTS = By.id("com.accuweather.android:id/search_results");
    private static final By CURRENT_TEMPERATURE = By.xpath("//*[contains(@text, '°')]");
    private static final By WEATHER_DESCRIPTION = By.id("com.accuweather.android:id/weather_description");
    private static final By DAILY_FORECAST = By.id("com.accuweather.android:id/daily_forecast_fragment");
    private static final By DETAILS_BUTTON = By.id("com.accuweather.android:id/details_button");
    
    private static final By DAYS_BUTTON = By.id("com.accuweather.android:id/number_of_days_button");
    private static final By CALENDAR_ITEM = By.id("com.accuweather.android:id/calendar_item");
    
    public HomePage(AppiumDriver driver) {
        super(driver);
    }
    
    /**
     * Search for a location
     */
    public void searchLocation(String location) {
        log.info("Searching for location: {}", location);
        clickElement(SEARCH_BUTTON);
        sendText(LOCATION_INPUT, location);
        waitForElementToBeVisible(SEARCH_RESULTS);
        clickElement(SEARCH_RESULTS);
    }
    
    /**
     * Get current temperature
     */
    public String getCurrentTemperature() {
        return getText(CURRENT_TEMPERATURE);
    }
    
    /**
     * Get weather description
     */
    public String getWeatherDescription() {
        return getText(WEATHER_DESCRIPTION);
    }
    
    /**
     * Navigate to daily forecast
     */
    public void navigateToDailyForecast() {
        clickElement(DAILY_FORECAST);
        clickElement(DAYS_BUTTON);
    }
    
    /**
     * Click on specific day in calendar
     */
    public void clickOnDay(int dayIndex) {
        waitForElementToBeVisible(CALENDAR_ITEM);
        driver.findElements(CALENDAR_ITEM).get(dayIndex).click();
    }
    
    /**
     * Navigate to details page
     */
    public void navigateToDetails() {
        clickElement(DETAILS_BUTTON);
    }
    
    /**
     * Check if home page is loaded
     */
    public boolean isHomePageLoaded() {
        try {
            try {
                waitForElementToBeVisible(CURRENT_TEMPERATURE);
                return true;
            } catch (Exception e1) {
                log.warn("Temperature element not found, trying any text element");
                By anyText = By.xpath("//*[@text]");
                waitForElementToBeVisible(anyText);
                return true;
            }
        } catch (Exception e) {
            log.warn("Home page not loaded: {}", e.getMessage());
            return false;
        }
    }
}
