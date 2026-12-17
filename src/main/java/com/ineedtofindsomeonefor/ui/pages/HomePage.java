package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public class HomePage extends BasePage{
    SignInPage signInPage;

    private By greetingText = By.xpath("//span[@class='user-identity']");
    private final By browseProfessionalsButton = By.xpath("//a[@href='/search?q=Plumbing']");
    private final By homeSearchInput = By.cssSelector("input.home-search-input");
    private final By homeSearchButton = By.cssSelector("button.home-search-button");

    public HomePage(WebDriver driver) {

        super(driver);
    }

    public String getGreetingText(){

        return selenium.getText(greetingText);
    }

    /** Types a keyword into the homepage search box and submits it. */
    public SearchPage searchFromHomePage(String keyword){
        selenium.type(homeSearchInput, keyword);
        selenium.click(homeSearchButton);
        selenium.waitUntilUrlContains("q=");
        return new SearchPage(driver);
    }

    /** Clicks one of the "Popular searches" chips under the homepage search box. */
    public SearchPage clickPopularSearch(String searchName){
        selenium.click(By.xpath("//button[contains(@class,'home-chip-button') and normalize-space()='"
                + searchName + "']"));
        selenium.waitUntilUrlContains("q=");
        return new SearchPage(driver);
    }

    /** Types a keyword into the homepage search box and submits it with the Enter key. */
    public SearchPage searchFromHomePageUsingEnterKey(String keyword){
        selenium.type(homeSearchInput, keyword);
        selenium.pressKey(homeSearchInput, Keys.ENTER);
        selenium.waitUntilUrlContains("q=");
        return new SearchPage(driver);
    }

    public FilterPanelPage clickBrowseProfessionals(){
        selenium.click(browseProfessionalsButton);
        return new FilterPanelPage(driver);
    }
}
