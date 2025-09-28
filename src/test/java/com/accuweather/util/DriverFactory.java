package com.accuweather.util;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.ITestContext;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

@Slf4j
public class DriverFactory {
    
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();
    
    /**
     * Create Appium driver for the current thread
     */
    public static AppiumDriver createDriver(ITestContext context) throws MalformedURLException {
        String deviceName = context.getCurrentXmlTest().getParameter("deviceName");
        String udid = context.getCurrentXmlTest().getParameter("udid");
        String port = context.getCurrentXmlTest().getParameter("port");
        
        log.info("Creating driver for device: {} with UDID: {} on port: {}", deviceName, udid, port);
        
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("platformName", "Android");
        capabilities.setCapability("deviceName", deviceName);
        capabilities.setCapability("udid", udid);
        capabilities.setCapability("app", "/path/to/accuweather.apk");
        capabilities.setCapability("automationName", "UiAutomator2");
        capabilities.setCapability("newCommandTimeout", 300);
        capabilities.setCapability("autoGrantPermissions", true);
        capabilities.setCapability("noReset", false);
        capabilities.setCapability("systemPort", Integer.parseInt(port.replace("472", "82")));
        
        AppiumDriver driver = new AndroidDriver(
                new URL("http://localhost:" + port + "/wd/hub"), 
                capabilities
        );
        
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        
        driverThreadLocal.set(driver);
        return driver;
    }
    
    /**
     * Get current thread's driver
     */
    public static AppiumDriver getDriver() {
        return driverThreadLocal.get();
    }
    
    /**
     * Close current thread's driver
     */
    public static void closeDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Closing driver for thread: {}", Thread.currentThread().getName());
            driver.quit();
            driverThreadLocal.remove();
        }
    }
    
    /**
     * Check if driver exists for current thread
     */
    public static boolean hasDriver() {
        return driverThreadLocal.get() != null;
    }
}
