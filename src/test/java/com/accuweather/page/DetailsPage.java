package com.accuweather.page;

import io.appium.java_client.AppiumDriver;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Details page object for AccuWeather app
 * Implements Page Object Model pattern
 */
@Slf4j
public class DetailsPage extends BasePage {
    
    private static final By TEMPERATURE = By.id("com.accuweather.android:id/max_temperature");
    private static final By HUMIDITY = By.id("com.accuweather.android:id/precipitation_text");
    private static final By WIND_SPEED = By.xpath("//android.widget.TextView[contains(@text, 'Average Wind')]");
    private static final By PRESSURE = By.id("com.accuweather.android:id/detail_pressure");
    private static final By VISIBILITY = By.id("com.accuweather.android:id/detail_visibility");
    private static final By UV_INDEX = By.id("com.accuweather.android:id/detail_uv_index");
    private static final By WEATHER_ICON = By.id("com.accuweather.android:id/detail_weather_icon");
    private static final By BACK_BUTTON = By.id("com.accuweather.android:id/back_button");
    private static final By FORECAST_DETAILS = By.id("com.accuweather.android:id/forecast_details");
    
    public DetailsPage(AppiumDriver driver) {
        super(driver);
    }
    
    /**
     * Get temperature from details page
     */
    public String getTemperature() {
        return getText(TEMPERATURE);
    }
    
    /**
     * Get humidity value
     */
    public String getHumidity() {
        return getText(HUMIDITY);
    }
    
    /**
     * Get wind speed
     */
    public String getWindSpeed() {
        return getText(WIND_SPEED);
    }
    
    /**
     * Get pressure value
     */
    public String getPressure() {
        return getText(PRESSURE);
    }
    
    /**
     * Get visibility value
     */
    public String getVisibility() {
        return getText(VISIBILITY);
    }
    
    /**
     * Get UV index
     */
    public String getUVIndex() {
        return getText(UV_INDEX);
    }
    
    /**
     * Get weather icon
     */
    public String getWeatherIcon() {
        return getText(WEATHER_ICON);
    }
    
    /**
     * Navigate back to home page
     */
    public void navigateBack() {
        clickElement(BACK_BUTTON);
    }
    
    /**
     * Check if details page is loaded
     */
    public boolean isDetailsPageLoaded() {
        return isElementDisplayed(FORECAST_DETAILS);
    }
}
