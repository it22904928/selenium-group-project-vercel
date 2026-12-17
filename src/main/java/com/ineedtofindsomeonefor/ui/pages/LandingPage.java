package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LandingPage extends BasePage{

    private By signInMenuButton = By.linkText("Sign in");
    private final By createAccountButton = By.cssSelector("a[href='/register']");
    private By findMenuButton = By.linkText("Find");
    // The authenticated navigation renders this as an anchor, sometimes with
    // nested text. Match the visible label or the console route without
    // affecting the public navigation links.
    private final By myConsoleLink = By.xpath(
            "//a[normalize-space()='My Console' or contains(@href,'console')]"
                    + " | //button[normalize-space()='My Console']");

    public LandingPage(WebDriver driver) {
        super(driver);
    }

    public void clickOnSignInMenuButton(){
        selenium.click(signInMenuButton);
    }

    public void clickOnCreateAccountButton(){
        selenium.click(createAccountButton);
    }

    public void clickOnFindMenuButton(){
        selenium.click(findMenuButton);
    }

    public void clickOnMyConsole(){
        selenium.click(myConsoleLink);
    }
}
