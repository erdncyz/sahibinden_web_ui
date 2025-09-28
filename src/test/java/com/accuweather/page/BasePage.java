package com.accuweather.page;

import io.appium.java_client.AppiumDriver;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * Base page class implementing Page Object Model pattern
 * Contains common functionality for all page objects
 */
@Slf4j
public abstract class BasePage {
    
    protected final AppiumDriver driver;
    protected final WebDriverWait wait;
    
    public BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    /**
     * Wait for element to be visible and clickable
     */
    protected void waitForElementToBeClickable(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator));
    }
    
    /**
     * Wait for element to be visible
     */
    protected void waitForElementToBeVisible(By locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    
    /**
     * Click on element with wait
     */
    protected void clickElement(By locator) {
        waitForElementToBeClickable(locator);
        driver.findElement(locator).click();
        log.info("Clicked on element: {}", locator);
    }
    
    /**
     * Send text to element
     */
    protected void sendText(By locator, String text) {
        waitForElementToBeVisible(locator);
        WebElement element = driver.findElement(locator);
        element.clear();
        element.sendKeys(text);
        log.info("Sent text '{}' to element: {}", text, locator);
    }
    
    /**
     * Get text from element
     */
    protected String getText(By locator) {
        waitForElementToBeVisible(locator);
        String text = driver.findElement(locator).getText();
        log.info("Got text '{}' from element: {}", text, locator);
        return text;
    }
    
    /**
     * Check if element is displayed
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    protected void takeScreenshot(String testName) {
        log.info("Taking screenshot for test: {}", testName);
    }
}
