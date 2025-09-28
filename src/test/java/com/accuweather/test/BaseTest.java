package com.accuweather.test;

import com.accuweather.page.HomePage;
import com.accuweather.service.ApiService;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.By;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;


@Slf4j
@SpringBootTest
public class BaseTest {
    
    @Autowired
    protected ApiService apiService;
    
    public AppiumDriver driver;
    protected HomePage homePage;
    
    @BeforeMethod
    public void setUp() throws MalformedURLException {
        log.info("Setting up test environment");
        
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setDeviceName("Android Emulator")
                .setUdid(System.getProperty("appium.udid", "emulator-5554"))
                .setApp(System.getProperty("appium.app", System.getProperty("user.dir") + "/apk/AccuWeather.apk"))
                .setNewCommandTimeout(Duration.ofSeconds(300))
                .setAutoGrantPermissions(true)
                .setNativeWebScreenshot(true)
                .setAutoWebview(false);
        
        driver = new AndroidDriver(new URL("http://localhost:4723/wd/hub"), options);        
        
        // Handle onboarding screens if they appear
        handleOnboardingScreens();
        
        homePage = new HomePage(driver);
        
    }
    
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            log.info("Closing driver");
            driver.quit();
        }
    }
    
    
    /**
     * Handle onboarding screens that may appear on first app launch
     * Based on the actual AccuWeather app onboarding flow
     */
    private void handleOnboardingScreens() {
        log.info("Starting onboarding screens handling...");
        
        try {
            Thread.sleep(5000); // Wait for app to fully load
            
            // Step 1: Welcome screen - "Get Started" button
            handleWelcomeScreen();
            
            // Step 2: Terms & Privacy screen - "Agree and Continue" button
            handleTermsAndPrivacyScreen();
            
            // Step 3: Location permissions screen - "Next" button
            handleLocationPermissionsScreen();
            
            // Step 4: Location permission dialog - "While using the app" or "Don't allow"
            handleLocationPermissionDialog();
            
            // Step 5: Notification permissions screen - "Next" button
            handleNotificationPermissionsScreen();
            
            // Step 6: Notification permission dialog - "Allow" or "Don't allow"
            handleNotificationPermissionDialog();
            
            // Step 7: Personalized ads screen - "Next" button
            handlePersonalizedAdsScreen();
            
            // Step 8: Tracking permission dialog - "Don't allow" (preferred)
            handleTrackingPermissionDialog();
            
            // Step 9: Final notification screen - "Next" button
            handleFinalNotificationScreen();
            
            log.info("Onboarding screens handling completed successfully");
            
        } catch (InterruptedException e) {
            log.warn("Onboarding handling interrupted: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("Error during onboarding handling: {}", e.getMessage());
        }
    }
    
    /**
     * Handle welcome screen with "Get Started" button
     */
    private void handleWelcomeScreen() {
        log.info("Handling welcome screen...");
        if (clickIfExistsByText("Get Started")) {
            log.info("Clicked 'Get Started' button");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle Terms & Privacy screen
     */
    private void handleTermsAndPrivacyScreen() {
        log.info("Handling Terms & Privacy screen...");
        if (clickIfExistsByText("Agree and Continue")) {
            log.info("Clicked 'Agree and Continue' button");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle location permissions screen
     */
    private void handleLocationPermissionsScreen() {
        log.info("Handling location permissions screen...");
        if (clickIfExistsByText("Next")) {
            log.info("Clicked 'Next' on location permissions screen");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle location permission dialog
     */
    private void handleLocationPermissionDialog() {
        log.info("Handling location permission dialog...");
        // Try "While using the app" first, then "Don't allow" as fallback
        if (clickIfExistsByText("While using the app")) {
            log.info("Clicked 'While using the app' for location permission");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else if (clickIfExistsByText("Don't allow")) {
            log.info("Clicked 'Don't allow' for location permission");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle notification permissions screen
     */
    private void handleNotificationPermissionsScreen() {
        log.info("Handling notification permissions screen...");
        if (clickIfExistsByText("Next")) {
            log.info("Clicked 'Next' on notification permissions screen");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle notification permission dialog
     */
    private void handleNotificationPermissionDialog() {
        log.info("Handling notification permission dialog...");
        // Prefer "Allow" for notifications to get weather alerts
        if (clickIfExistsByText("Allow")) {
            log.info("Clicked 'Allow' for notification permission");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else if (clickIfExistsByText("Don't allow")) {
            log.info("Clicked 'Don't allow' for notification permission");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle personalized ads screen
     */
    private void handlePersonalizedAdsScreen() {
        log.info("Handling personalized ads screen...");
        if (clickIfExistsByText("Next")) {
            log.info("Clicked 'Next' on personalized ads screen");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle tracking permission dialog
     */
    private void handleTrackingPermissionDialog() {
        log.info("Handling tracking permission dialog...");
        // Prefer "Don't allow" for tracking
        if (clickIfExistsByText("Don't allow")) {
            log.info("Clicked 'Don't allow' for tracking permission");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else if (clickIfExistsByText("Allow")) {
            log.info("Clicked 'Allow' for tracking permission");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Handle final notification screen
     */
    private void handleFinalNotificationScreen() {
        log.info("Handling final notification screen...");
        if (clickIfExistsByText("Next")) {
            log.info("Clicked 'Next' on final notification screen");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    
    /**
     * Click element if it exists by text content
     */
    private boolean clickIfExistsByText(String text) {
        try {
            driver.findElement(By.xpath("//*[@text='" + text + "']")).click();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get the driver instance
     */
    public AppiumDriver getDriver() {
        return driver;
    }
    
}
