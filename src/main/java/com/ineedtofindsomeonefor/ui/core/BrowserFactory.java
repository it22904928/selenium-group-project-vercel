package com.ineedtofindsomeonefor.ui.core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.List;
import java.util.Map;

public final class BrowserFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private BrowserFactory() { }

    public static WebDriver createDriver() {
        if (DRIVER.get() != null) {
            throw new IllegalStateException("Driver is already initialized for this thread");
        }
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        if (System.getProperty("os.name", "").toLowerCase().contains("linux")) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        options.setExperimentalOption("excludeSwitches", List.of("disable-background-networking", "test-type"));
        options.setExperimentalOption("prefs", Map.of("profile.default_content_setting_values.geolocation", 1));
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-gpu");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }
        WebDriver driver = new ChromeDriver(options);
        DRIVER.set(driver);
        return driver;
    }

    public static void initializeDriver() { createDriver(); }

    public static void setDriver(WebDriver driver) {
        if (driver == null) throw new IllegalArgumentException("Driver cannot be null");
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) throw new IllegalStateException("Driver is not initialized");
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) driver.quit();
        } finally {
            DRIVER.remove();
        }
    }
}
