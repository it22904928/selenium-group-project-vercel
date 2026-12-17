package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.pages.SignInPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public class SignInFunctions {
    private final SignInPage signInPage;
    private final WebDriver driver;

    public SignInFunctions(WebDriver driver) {
        this.driver = driver;
        this.signInPage = new SignInPage(driver);
    }

    public HomePage signInUsingCredentials(String email, String password) {
        signInPage.typeLoginEmail(email);
        signInPage.typeLoginPassword(password);
        signInPage.clickOnLoginButton();
        return PageFactory.initElements(driver, HomePage.class);
    }

    /** Compatibility wrapper for older authentication tests. */
    public void performLogin(String email, String password) {
        signInUsingCredentials(email, password);
    }
}
