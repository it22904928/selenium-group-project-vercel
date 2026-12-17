
package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.FilterPanelFunctions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.openqa.selenium.TimeoutException;
import org.testng.annotations.Test;
import org.testng.Reporter;
import org.testng.SkipException;

import java.time.Duration;

@Epic("INeedToFindSomeoneFor")
@Feature("Filter Panel Search")
public class FilterPanelSearchTest extends NormalSearchBaseTest {

    public FilterPanelSearchTest() {
        super("TestData/NormalSearch/filterPanelSearch.json");
    }

    private FilterPanelFunctions filterPanelFunctions;
    private String professionalSearchUrl;


    @BeforeClass(alwaysRun = true)
    public void initializeFunctions() {
        filterPanelFunctions = new FilterPanelFunctions(driver);
        professionalSearchUrl = JsonHandler.getTestDataListById(assertionFilePath, "FILTER_PANEL_SETUP")
                .getFirst().getSearchUrl();
    }

    @BeforeMethod(alwaysRun = true)
    public void setupFilterPanel() {

        driver.get(professionalSearchUrl);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(d -> filterPanelFunctions.isMainCategoryDisplayed());
    }


    @Test(description = "TCFP-001")
    public void verifyFilterPanelControls() {

        softAssert.assertTrue(
                filterPanelFunctions.isMainCategoryDisplayed(),
                "Main category dropdown should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isSubCategoryDisplayed(),
                "Subcategory dropdown should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isMinRatingDisplayed(),
                "Minimum rating input should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isSearchRadiusDisplayed(),
                "Search radius input should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isMapDisplayed(),
                "Map should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isZoomInButtonDisplayed(),
                "Zoom in button should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isZoomOutButtonDisplayed(),
                "Zoom out button should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isUseMyLocationButtonDisplayed(),
                "Use my location button should be visible"
        );


        softAssert.assertTrue(
                filterPanelFunctions.isPreferredCurrencyDisplayed(),
                "Preferred currency dropdown should be visible"
        );
    }

    @Test(description = "TCFP-002", dataProvider = "commonDataProvider")
    public void verifyMinimumRatingFilter(TestData data) {

        filterPanelFunctions.enterMinRating(data.getMinRating());


        String actualRating =
                filterPanelFunctions.getMinRatingValue();


        softAssert.assertEquals(
                Double.parseDouble(actualRating), Double.parseDouble(data.getMinRating()),
                0.0001, "Minimum rating should match the entered value");
    }


    @Test(description = "TCFP-003", dataProvider = "commonDataProvider")
    public void verifySearchRadiusFilter(TestData data) {

        filterPanelFunctions.enterSearchRadius(data.getSearchRadius());

        String actualRadius =
                filterPanelFunctions.getSearchRadiusValue();

        softAssert.assertEquals(
                actualRadius, data.getSearchRadius(), "Search radius should match the entered value"
        );
    }

    @Test(description = "TCFP-004", dataProvider = "commonDataProvider")
    public void verifySubCategorySelection(TestData data) {
        filterPanelFunctions.selectMainCategory(data.getMainCategory());
        filterPanelFunctions.selectSubCategory(data.getSubCategory());

        softAssert.assertEquals(filterPanelFunctions.getSelectMainCategory().trim(), data.getMainCategory(),
                "Main category selection failed");
        softAssert.assertEquals(filterPanelFunctions.getSelectSubCategory().trim(), data.getSubCategory(),
                "Subcategory selection failed");
    }

    @Test(description = "TCFP-005", dataProvider = "commonDataProvider")
    public void verifyLocationInput(TestData data) {

        filterPanelFunctions.enterLocation(data.getLocation());

        softAssert.assertEquals(filterPanelFunctions.getLocationValue(), data.getLocation(), "Location input value mismatch");
    }

    @Test(description = "TCFP-006")
    public void verifyPreferredCurrencySelection() {

        String currency = filterPanelFunctions.selectAnotherCurrency();

        softAssert.assertEquals(filterPanelFunctions.getSelectedPreferredCurrency(), currency, "Preferred currency selection failed");
    }

    @Test(description = "TCFP-007")
    public void verifyZoomInButton() {

        boolean zoomInDisplayed = filterPanelFunctions.isZoomInButtonDisplayed();
        softAssert.assertTrue(zoomInDisplayed, "Zoom In button should be displayed");
        if (!zoomInDisplayed) {
            return;
        }

        filterPanelFunctions.clickZoomIn();

        softAssert.assertTrue(filterPanelFunctions.isMapDisplayed(), "Map should remain displayed after Zoom In");
    }

    @Test(description = "TCFP-008")
    public void verifyZoomOutButton() {

        boolean zoomOutDisplayed = filterPanelFunctions.isZoomOutButtonDisplayed();
        softAssert.assertTrue(zoomOutDisplayed, "Zoom Out button should be displayed");
        if (!zoomOutDisplayed) {
            return;
        }

        filterPanelFunctions.clickZoomOut();

        softAssert.assertTrue(filterPanelFunctions.isMapDisplayed(), "Map should remain displayed after Zoom Out");
    }


    @Test(description = "TCFP-009")
    public void verifyUseMyLocationButton() {

        softAssert.assertTrue(filterPanelFunctions.isUseMyLocationButtonDisplayed(), "Use My Location button should be displayed");
    }

    @Test(description = "TCFP-010")
    public void verifyClearPinButton() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(d -> filterPanelFunctions.isMapDisplayed());

        filterPanelFunctions.selectLocationOnMap();

        wait.until(d -> filterPanelFunctions.isSelectedMapPinDisplayed());

        boolean pinDisplayed = filterPanelFunctions.isSelectedMapPinDisplayed();
        softAssert.assertTrue(pinDisplayed, "Selected map pin should appear");
        if (!pinDisplayed) {
            return;
        }

        wait.until(d -> filterPanelFunctions.isClearPinButtonDisplayed());

        filterPanelFunctions.clickClearPin();

        wait.until(d -> !filterPanelFunctions.isSelectedMapPinDisplayed());

        softAssert.assertFalse(filterPanelFunctions.isSelectedMapPinDisplayed(), "Selected pin should disappear after clearing");
    }


    @Test(description = "TCFP-011", dataProvider = "commonDataProvider")
    public void verifyFindFriendIntent(TestData data) {

        driver.get(data.getSearchUrl());

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(d -> filterPanelFunctions.getFilterPanelPage().isFindFriendIntentDisplayed());

        boolean intentDisplayed = filterPanelFunctions.getFilterPanelPage().isFindFriendIntentDisplayed();
        softAssert.assertTrue(intentDisplayed, "Find a Friend intent should be displayed");
        if (!intentDisplayed) {
            return;
        }

        filterPanelFunctions.clickFindFriendIntent();
    }

    @Test(description = "TCFP-012", dataProvider = "commonDataProvider")
    public void verifyStudyBuddyIntent(TestData data) {

        driver.get(data.getSearchUrl());

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(d ->
                filterPanelFunctions.getFilterPanelPage().isStudyBuddyIntentDisplayed());

        boolean intentDisplayed = filterPanelFunctions.getFilterPanelPage().isStudyBuddyIntentDisplayed();
        softAssert.assertTrue(intentDisplayed, "Study Buddy intent should be displayed");
        if (!intentDisplayed) {
            return;
        }

        filterPanelFunctions.clickStudyBuddyIntent();
    }

    @Test(description = "TCFP-013", dataProvider = "commonDataProvider")
    public void verifyCombinedFilterInputs(TestData data) {

        filterPanelFunctions.enterMinRating(data.getMinRating());
        filterPanelFunctions.enterSearchRadius(data.getSearchRadius());

        softAssert.assertEquals(
                Double.parseDouble(filterPanelFunctions.getMinRatingValue()), Double.parseDouble(data.getMinRating()),
                0.0001, "Minimum rating should match the entered value");

        softAssert.assertEquals(
                Double.parseDouble(filterPanelFunctions.getSearchRadiusValue()), Double.parseDouble(data.getSearchRadius()),
                0.0001, "Search radius should match the entered value");
    }

    @Test(description = "TCFP-014", dataProvider = "commonDataProvider")
    public void verifyNegativeSearchRadiusHtmlValidation(TestData data) {
        filterPanelFunctions.enterSearchRadius(data.getSearchRadius());
        filterPanelFunctions.blurSearchRadius();

        var validation = filterPanelFunctions.getSearchRadiusValidation();
        softAssert.assertEquals(validation.min(), "1", "Search radius should declare an HTML minimum of 1");
        softAssert.assertTrue(validation.willValidate(), "Search radius should participate in HTML validation");
        softAssert.assertTrue(validation.rangeUnderflow(), "Negative search radius should flag HTML range underflow");
        softAssert.assertFalse(validation.valid(), "Negative search radius should be invalid under HTML constraints");
    }

    @Test(description = "TCFP-015", dataProvider = "commonDataProvider")
    public void verifyNonNumericSearchRadiusHtmlInput(TestData data) {
        filterPanelFunctions.enterSearchRadius(data.getSearchRadius());
        var afterEntry = filterPanelFunctions.getSearchRadiusValidation();
        filterPanelFunctions.blurSearchRadius();
        var afterBlur = filterPanelFunctions.getSearchRadiusValidation();

        softAssert.assertEquals(afterEntry.type(), "number", "Search radius should use an HTML numeric input");
        softAssert.assertEquals(afterEntry.value(), "", "Alphabetic characters should not be retained by the numeric input");
        softAssert.assertEquals(afterBlur.value(), "", "Search radius should remain empty after blur");
        softAssert.assertTrue(afterBlur.valid(), "An empty optional radius should satisfy HTML constraints");
    }

    @Test(description = "TCFP-016", dataProvider = "commonDataProvider")
    public void verifyNegativeMinimumRatingHtmlValidation(TestData data) {
        filterPanelFunctions.enterMinRating(data.getMinRating());
        filterPanelFunctions.blurMinRating();

        var validation = filterPanelFunctions.getMinRatingValidation();
        softAssert.assertEquals(validation.min(), "0", "Minimum rating should declare an HTML minimum of 0");
        softAssert.assertTrue(validation.willValidate(), "Minimum rating should participate in HTML validation");
        softAssert.assertTrue(validation.rangeUnderflow(), "Negative minimum rating should flag HTML range underflow");
        softAssert.assertFalse(validation.valid(), "Negative minimum rating should be invalid under HTML constraints");
    }

    @Test(description = "TCFP-017", dataProvider = "commonDataProvider")
    public void verifyMinimumRatingAboveRangeHtmlValidation(TestData data) {
        filterPanelFunctions.enterMinRating(data.getMinRating());
        filterPanelFunctions.blurMinRating();

        var validation = filterPanelFunctions.getMinRatingValidation();
        softAssert.assertEquals(validation.max(), "5", "Minimum rating should declare an HTML maximum of 5");
        softAssert.assertTrue(validation.willValidate(), "Minimum rating should participate in HTML validation");
        softAssert.assertTrue(validation.rangeOverflow(), "Minimum rating above 5 should flag HTML range overflow");
        softAssert.assertFalse(validation.valid(), "Minimum rating above 5 should be invalid under HTML constraints");
    }


    @Test(description = "TCFP-018", dataProvider = "commonDataProvider", groups = {"filter-panel-diagnostic"})
    public void verifyDependentSubCategoryWhenMainCategoryChanges(TestData data) {
        String mainCategory = data.getMainCategory();
        String initialSubCategoryInput = data.getSubCategory();
        String nextMainCategory = data.getNextMainCategory();

        filterPanelFunctions.selectMainCategory(mainCategory);
        String initialMainCategory = filterPanelFunctions.getSelectMainCategory().trim();
        softAssert.assertEquals(initialMainCategory, mainCategory,
                mainCategory + " must be selected before choosing " + initialSubCategoryInput);
        if (!mainCategory.equals(initialMainCategory)) {
            return;
        }

        filterPanelFunctions.selectSubCategory(initialSubCategoryInput);
        String initialSubCategory = filterPanelFunctions.getSelectSubCategory().trim();
        softAssert.assertEquals(initialSubCategory, initialSubCategoryInput,
                initialSubCategoryInput + " must be selected before changing Main Category");
        if (!initialSubCategoryInput.equals(initialSubCategory)) {
            return;
        }
        var previousOptions = filterPanelFunctions.getAvailableSubCategories();

        filterPanelFunctions.selectMainCategory(nextMainCategory);
        var subCategory = filterPanelFunctions.waitForSubCategoryRefresh(previousOptions);
        Reporter.log("TCFP-018 - After selecting " + nextMainCategory + ", available subcategories: "
                + subCategory.availableOptions() + ", selected label: [" + subCategory.selectedLabel()
                + "], selected value: [" + subCategory.selectedValue() + "]", true);

        String selectedMainCategory = filterPanelFunctions.getSelectMainCategory().trim();
        boolean previousSubCategoryAvailable = subCategory.availableOptions().contains(initialSubCategoryInput);
        softAssert.assertEquals(selectedMainCategory, nextMainCategory, nextMainCategory + " should be selected");
        softAssert.assertFalse(previousSubCategoryAvailable,
                initialSubCategoryInput + " should no longer be selectable under " + nextMainCategory);
        softAssert.assertNotEquals(subCategory.selectedLabel(), initialSubCategoryInput,
                initialSubCategoryInput + " should no longer be selected under " + nextMainCategory);


        softAssert.assertEquals(subCategory.selectedLabel(), "Any",
                "Changing the main category should reset the dependent subcategory to Any");
        softAssert.assertTrue(subCategory.selectedValue().isBlank(),
                "No subcategory value should remain selected after changing the main category");
    }

    @Test(description = "TCFP-019", dataProvider = "commonDataProvider")
    public void verifyNoMatchingProfessionals(TestData data) {
        String noMatchLocation = data.getLocation();
        int baselineCount = filterPanelFunctions.waitForVisibleSearchResults();
        Reporter.log("TCFP-019 - Visible professional results before filtering: " + baselineCount, true);

        filterPanelFunctions.enterLocation(noMatchLocation);
        try {
            filterPanelFunctions.waitForNoSearchResults(noMatchLocation);
        } catch (TimeoutException timeout) {
            softAssert.fail("Search did not show the empty state with zero visible results for "
                    + noMatchLocation, timeout);
        }
    }

    @Test(description = "TCFP-020", dataProvider = "commonDataProvider", groups = {"filter-panel-diagnostic"})
    public void investigateUnknownLocationHandling(TestData data) {
        String unknownLocation = data.getLocation();
        var beforeEntry = filterPanelFunctions.observeLocation();
        filterPanelFunctions.enterLocation(unknownLocation);
        var afterEntry = filterPanelFunctions.observeLocation();
        filterPanelFunctions.blurLocation();
        var afterBlur = filterPanelFunctions.observeLocation();

        Reporter.log("TCFP-020 - Before entry: " + beforeEntry, true);
        Reporter.log("TCFP-020 - After entering " + unknownLocation + ": " + afterEntry, true);
        Reporter.log("TCFP-020 - After blur: " + afterBlur, true);

        var invalidAfterEntry = afterEntry.invalidCoordinateParameters();
        var invalidAfterBlur = afterBlur.invalidCoordinateParameters();
        softAssert.assertTrue(invalidAfterEntry.isEmpty(),
                "Search URL should not contain invalid coordinates after entry: " + invalidAfterEntry);
        softAssert.assertTrue(invalidAfterBlur.isEmpty(),
                "Search URL should not contain invalid coordinates after blur: " + invalidAfterBlur);
        softAssert.assertTrue(afterEntry.fieldState().contains(unknownLocation),
                "The entered unknown location should remain in the location field");
        softAssert.assertTrue(afterBlur.fieldState().contains(unknownLocation),
                "The location field should retain the value after blur");
        softAssert.assertTrue(afterBlur.url().contains("location="),
                "The entered location should be reflected in the search URL");
    }

    @Test(description = "TCFP-021", dataProvider = "commonDataProvider")
    public void verifyAutomaticProfessionalFiltering(TestData data) {
        String location = data.getLocation();
        String mainCategory = data.getMainCategory();
        String subCategory = data.getSubCategory();

        filterPanelFunctions.waitForVisibleSearchResults();
        var baseline = filterPanelFunctions.observeProfessionalResults();
        boolean matchingBaselineCard = baseline.cards().stream().anyMatch(card -> card.matches(subCategory, location));
        boolean excludedBaselineCard = baseline.cards().stream()
                .anyMatch(card -> !card.profession().isBlank() && !card.location().isBlank()
                        && !card.matches(subCategory, location));
        if (!matchingBaselineCard || !excludedBaselineCard) {
            throw new SkipException("TCFP-021 requires a baseline with a matching card and a card that should be excluded.");
        }

        filterPanelFunctions.enterLocation(location);
        filterPanelFunctions.waitForAppliedLocation(location);
        filterPanelFunctions.selectMainCategory(mainCategory);
        filterPanelFunctions.selectSubCategory(subCategory);
        filterPanelFunctions.waitForAppliedLocation(location);
        var filtered = filterPanelFunctions.observeProfessionalResults();

        String actualMain = filterPanelFunctions.getSelectMainCategory().trim();
        String actualSub = filterPanelFunctions.getSelectSubCategory().trim();
        String actualLocation = filterPanelFunctions.getLocationValue();
        softAssert.assertEquals(actualMain, mainCategory, "Main category should remain selected after filtering");
        softAssert.assertEquals(actualSub, subCategory, "Subcategory should remain selected after filtering");
        softAssert.assertEquals(actualLocation, location, "Location should remain applied after filtering");

        softAssert.assertFalse(filtered.emptyStateVisible(), "The matching baseline professional should remain available");
        softAssert.assertFalse(filtered.cards().isEmpty(), "Filtered results should contain a matching professional card");
        for (var card : filtered.cards()) {
            softAssert.assertEquals(card.profession(), subCategory, "Result card should display the selected profession");
            softAssert.assertEquals(card.location(), location, "Result card should display the selected location");
        }
        Reporter.log("TCFP-021 - Baseline cards: " + baseline.cards()
                + ", filtered cards: " + filtered.cards(), true);
    }

}
