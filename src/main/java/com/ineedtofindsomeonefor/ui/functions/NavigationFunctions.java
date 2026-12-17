package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.LandingPage;
import org.openqa.selenium.WebDriver;

public class NavigationFunctions {

    private final LandingPage landingPage;


    public NavigationFunctions(WebDriver driver) {
        this.landingPage = new LandingPage(driver);
    }

    public void navigateToSignInPage(){
        landingPage.clickOnSignInMenuButton();
    }


    public void navigateToRegisterPage(){
        landingPage.clickOnCreateAccountButton();
    }

    public void navigateToSearchPage(){
        landingPage.clickOnFindMenuButton();
    }

    public void navigateToMyConsole(){landingPage.clickOnMyConsole();}

}
