
package com.ineedtofindsomeonefor.ui.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Waitutils {

    private WebDriverWait wait;

    public Waitutils(WebDriver driver) {

        int seconds = Integer.parseInt(
                ConfigReader.getProperty("explicitWait")
        );

        wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(seconds)
        );
    }

    // Wait until an element is visible
    public WebElement waitForVisibility(By locator) {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }

    // Wait until an element is clickable
    public WebElement waitForClickability(By locator) {

        return wait.until(
                ExpectedConditions.elementToBeClickable(locator)
        );
    }

    // Wait until an element is present in the page
    public WebElement waitForPresence(By locator) {

        return wait.until(
                ExpectedConditions.presenceOfElementLocated(locator)
        );
    }

    // Wait until the URL contains the given text
    public boolean waitForUrl(String url) {

        return wait.until(
                ExpectedConditions.urlContains(url)
        );
    }

    // Wait until a matching element is no longer visible or has been removed.
    public boolean waitForInvisibility(By locator) {
        return wait.until(
                ExpectedConditions.invisibilityOfElementLocated(locator)
        );
    }
}
