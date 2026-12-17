package com.ineedtofindsomeonefor.ui.pages;

import com.ineedtofindsomeonefor.ui.selenium.SeleniumCardrige;
import com.ineedtofindsomeonefor.ui.utils.Waitutils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class BasePage {
    protected final WebDriver driver;
    protected final SeleniumCardrige selenium;
    protected final Waitutils wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.selenium = new SeleniumCardrige();
        this.wait = new Waitutils(driver);
    }

    protected WebElement find(By locator) {
        return wait.waitForVisibility(locator);
    }

    protected String getText(By locator) {
        return find(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElements(locator).get(0).isDisplayed();
    }
}
