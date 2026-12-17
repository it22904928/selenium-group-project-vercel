package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SignInPage extends BasePage {
    private final By loginEmail = By.xpath("//*[@id='email']");
    private final By loginPassword = By.xpath("//*[@id='password']");
    private final By loginButton = By.xpath("//button[contains(normalize-space(), 'Sign in')]");

    public SignInPage(WebDriver driver) {
        super(driver);
    }

    public void typeLoginEmail(String email) {
        selenium.type(loginEmail, email);
    }

    public void typeLoginPassword(String password) {
        selenium.type(loginPassword, password);
    }

    public void clickOnLoginButton() {
        selenium.click(loginButton);
    }
}
