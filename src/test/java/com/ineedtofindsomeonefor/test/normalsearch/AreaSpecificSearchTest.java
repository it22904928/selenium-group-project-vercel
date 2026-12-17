package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SearchFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@Epic("INeedToFindSomeoneFor")
@Feature("Area Search")
public class AreaSpecificSearchTest extends NormalSearchBaseTest{

    private NavigationFunctions navigationFunctions;
    private SearchFunctions searchFunctions;

    public AreaSpecificSearchTest() {
        super("TestData/NormalSearch/areaSpecificSearch.json");
    }

    @BeforeClass
    public void initializeFunctions() {
        navigationFunctions = new NavigationFunctions(driver);
        searchFunctions = new SearchFunctions(driver);
    }

    @Test(description = "TC-AREA-001", dataProvider = "commonDataProvider")
    public void verifyHomePageSearchForUnknownAreaDisplaysNoResultsMessage(TestData testData) {
        driver.get("https://test.ineedtofindsomeonefor.com/");
        SearchPage searchPage = searchFunctions.searchFromHomePage(testData.getLocation());

        softAssert.assertTrue(driver.getCurrentUrl().contains("q=" + testData.getLocation()),
                "The search URL should contain the area typed in the homepage search box");
        softAssert.assertEquals(searchPage.getNoResultsMessage(),
                "No results. Try widening your filters.",
                "The no-results message should be displayed for an unknown area searched from the homepage");
    }

    @Test(description = "TC-AREA-002", dataProvider = "commonDataProvider")
    public void verifySearchResultsCanBeFilteredByArea(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getLocationFilter(), testData.getLocation(),
                "The location filter should contain the requested area");
    }

    @Test(description = "TC-AREA-009", dataProvider = "commonDataProvider")
    public void verifyHomePageSearchReturnsResultsForArea(TestData testData) {
        driver.get("https://test.ineedtofindsomeonefor.com/");
        SearchPage searchPage = searchFunctions.searchFromHomePage(testData.getLocation());

        softAssert.assertTrue(driver.getCurrentUrl().contains("q=" + testData.getLocation()),
                "The search URL should contain the area typed in the homepage search box");
        softAssert.assertTrue(searchPage.getSearchResultCount() > 0,
                "At least one result should be displayed for the homepage area search");
    }

    @Test(description = "TC-AREA-003", dataProvider = "commonDataProvider")
    public void verifyAreaFilterIsAppliedToSearchUrl(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertTrue(driver.getCurrentUrl().contains("location=" + testData.getLocation()),
                "The search URL should contain the requested area");
    }

    @Test(description = "TC-AREA-004", dataProvider = "commonDataProvider")
    public void verifyAreaFilterCanBeChanged(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation("Colombo");
        searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getLocationFilter(), testData.getLocation(),
                "The location filter should show the updated area");
        softAssert.assertTrue(driver.getCurrentUrl().contains(testData.getLocation()),
                "The search URL should be updated to the new area");
    }

    @Test(description = "TC-AREA-005", dataProvider = "commonDataProvider")
    public void verifyAreaFilterCanBeCleared(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());
        searchPage.clearLocationFilter();

        softAssert.assertEquals(searchPage.getLocationFilter(), "",
                "The location filter should be empty after clearing it");
    }

    @Test(description = "TC-AREA-006", dataProvider = "commonDataProvider")
    public void verifyKandyCanBeUsedAsSearchArea(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getLocationFilter(), testData.getLocation(),
                "The location filter should contain the requested area");
        softAssert.assertTrue(driver.getCurrentUrl().contains("location=" + testData.getLocation()),
                "The search URL should contain Kandy as the requested area");
    }

    @Test(description = "TC-AREA-007", dataProvider = "commonDataProvider")
    public void verifyAreaSearchDoesNotApplyProfessionFilter(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertFalse(driver.getCurrentUrl().matches(".*[?&]category_id=[^&]+.*"),
                "Searching by area alone should not apply a profession filter");
    }

    @Test(description = "TC-AREA-008", dataProvider = "commonDataProvider", priority = 1)
    public void verifySpecialCharacterSearchDisplaysNoResultsMessage(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getNoResultsMessage(),
                "No results. Try widening your filters.",
                "The no-results message should be displayed for a special-character area search");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC-AREA-010", dataProvider = "commonDataProvider")
    public void verifyHomePageAreaSearchCanBeSubmittedWithEnterKey(TestData testData) {
        driver.get("https://test.ineedtofindsomeonefor.com/");
        SearchPage searchPage = searchFunctions.searchFromHomePageUsingEnterKey(testData.getLocation());

        softAssert.assertTrue(driver.getCurrentUrl().contains("q=" + testData.getLocation()),
                "Pressing Enter should submit the homepage search with the typed area");
        softAssert.assertTrue(searchPage.getSearchResultCount() > 0,
                "At least one result should be displayed when the area is searched with the Enter key");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC-AREA-011", dataProvider = "commonDataProvider")
    public void verifyHomePageAreaSearchIsCaseInsensitive(TestData testData) {
        driver.get("https://test.ineedtofindsomeonefor.com/");
        SearchPage searchPage = searchFunctions.searchFromHomePage(testData.getLocation());

        softAssert.assertTrue(driver.getCurrentUrl().contains("q=" + testData.getLocation()),
                "The search URL should contain the lowercase area typed in the homepage search box");
        softAssert.assertTrue(searchPage.getSearchResultCount() > 0,
                "A lowercase area name should still return search results");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "TC-AREA-012", dataProvider = "commonDataProvider")
    public void verifyProfileCanBeOpenedFromHomePageAreaSearch(TestData testData) {
        driver.get("https://test.ineedtofindsomeonefor.com/");
        SearchPage searchPage = searchFunctions.searchFromHomePage(testData.getLocation());
        searchPage.openFirstProfile();

        softAssert.assertTrue(driver.getCurrentUrl().contains("/profile/"),
                "View Profile on a homepage area search result should open the profile page");
    }
}
