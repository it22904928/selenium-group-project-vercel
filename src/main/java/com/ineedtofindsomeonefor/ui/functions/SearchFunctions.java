package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import org.openqa.selenium.WebDriver;

public class SearchFunctions {

    private final SearchPage searchPage;
    private final HomePage homePage;

    public SearchFunctions(WebDriver driver) {
        this.searchPage = new SearchPage(driver);
        this.homePage = new HomePage(driver);
    }

    public SearchPage searchFromHomePage(String keyword) {
        return homePage.searchFromHomePage(keyword);
    }

    public SearchPage searchUsingPopularSearch(String searchName) {
        return homePage.clickPopularSearch(searchName);
    }

    public SearchPage searchFromHomePageUsingEnterKey(String keyword) {
        return homePage.searchFromHomePageUsingEnterKey(keyword);
    }
    public SearchPage searchByLocation(String location) {
        searchPage.setLocationFilter(location);
        return searchPage;
    }

    public SearchPage searchByProfession(String mainCategory, String subCategory) {
        searchPage.selectMainCategory(mainCategory);
        searchPage.selectSubCategory(subCategory);
        return searchPage;
    }
}
