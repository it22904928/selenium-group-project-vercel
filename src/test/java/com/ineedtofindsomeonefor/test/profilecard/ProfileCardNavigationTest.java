package com.ineedtofindsomeonefor.test.profilecard;

import com.ineedtofindsomeonefor.test.normalsearch.NormalSearchBaseTest;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/** Positive and negative checks for View Profile navigation from search cards. */
@Epic("INeedToFindSomeoneFor")
@Feature("Profile Card Navigation")
public class ProfileCardNavigationTest extends NormalSearchBaseTest {
    private final By requestDialog = By.xpath("//*[@role='dialog' and @aria-modal='true']");
    private final By requestDialogHeading = By.xpath("//*[@role='dialog']//h3");
    private final By profileHeading = By.xpath("//h2[contains(@class,'h2')]");
    private final By closeRequestDialog = By.xpath("//button[@aria-label='Close request contact modal']");

    public ProfileCardNavigationTest() {
        super(null);
    }

    @Test(description = "TC-PROFILE-CARD-001: View Profile opens the selected user's profile")
    public void viewProfileNavigatesToSelectedProfile() {
        new NavigationFunctions(driver).navigateToSearchPage();
        SearchPage searchPage = new SearchPage(driver);
        Assert.assertTrue(searchPage.getSearchResultCount() > 0,
                "Search must display at least one profile card");

        String expectedProfileName = searchPage.getFirstProfileName();
        String expectedProfileUrl = searchPage.getFirstProfileUrl();
        String searchUrl = driver.getCurrentUrl();
        Assert.assertNotNull(expectedProfileUrl, "The first profile card should have a profile destination");

        searchPage.openFirstProfile();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("The selected profile destination did not finish loading")
                .until(ignored -> {
                    String currentUrl = driver.getCurrentUrl();
                    Assert.assertNotNull(currentUrl);
                    return currentUrl.equals(expectedProfileUrl);
                });
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("The selected user's profile heading did not load")
                .until(ExpectedConditions.visibilityOfElementLocated(profileHeading));

        Assert.assertNotEquals(driver.getCurrentUrl(), searchUrl,
                "Clicking View Profile should navigate away from Search");
        Assert.assertEquals(driver.getCurrentUrl(), expectedProfileUrl,
                "The profile card should open its own user's profile destination");
        Assert.assertEquals(driver.findElement(profileHeading).getText().trim(), expectedProfileName,
                "The opened profile should belong to the name shown on the selected card");
    }

    @Test(description = "TC-PROFILE-CARD-002: Message button opens a request, not a profile")
    public void messageButtonDoesNotNavigateToProfile() {
        new NavigationFunctions(driver).navigateToSearchPage();
        SearchPage searchPage = new SearchPage(driver);
        Assert.assertTrue(searchPage.getSearchResultCount() > 0,
                "Search must display a profile card before its Message button can be checked");
        String selectedProfileName = searchPage.getFirstProfileName();
        String searchUrl = driver.getCurrentUrl();

        searchPage.clickFirstMessageButton();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("The card's Message button did not open its request dialog")
                .until(ExpectedConditions.visibilityOfElementLocated(requestDialog));

        Assert.assertEquals(driver.getCurrentUrl(), searchUrl,
                "The Message button should open its dialog without navigating to the user's profile");
        Assert.assertEquals(driver.findElement(requestDialogHeading).getText().trim(),
                "Send message request to " + selectedProfileName,
                "The request should belong to the same user as the selected result card");
        driver.findElement(closeRequestDialog).click();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.invisibilityOfElementLocated(requestDialog));
    }
}
