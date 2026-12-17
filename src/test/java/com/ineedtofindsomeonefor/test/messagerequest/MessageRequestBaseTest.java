package com.ineedtofindsomeonefor.test.messagerequest;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;

import java.time.Duration;
import java.util.List;


public class MessageRequestBaseTest extends BaseTest {
    protected final By requestDialog = By.xpath("//*[@role='dialog' and @aria-modal='true']");
    protected final By closeButton = By.xpath("//button[@aria-label='Close request contact modal']");

    public MessageRequestBaseTest() {
        super("TestData/Authentication/auth.json");
    }

    @BeforeClass(alwaysRun = true)
    public void signInForMessageRequestTests() {
        List<TestData> credentials = JsonHandler.getTestDataListById(
                "TestData/Authentication/auth.json", "TC-001");
        if (credentials.isEmpty()) {
            throw new IllegalStateException("Valid TC-001 credentials are required in "
                    + "TestData/Authentication/auth.json for message request tests");
        }

        TestData account = credentials.getFirst();
        if (account.getLoginEmail() == null || account.getLoginPassword() == null
                || account.getLoginEmail().isBlank() || account.getLoginPassword().isBlank()) {
            throw new IllegalStateException("Valid TC-001 credentials are required in "
                    + "TestData/Authentication/auth.json for message request tests");
        }
        new NavigationFunctions(driver).navigateToSignInPage();
        HomePage homePage = new SignInFunctions(driver)
                .signInUsingCredentials(account.getLoginEmail(), account.getLoginPassword());
        homePage.getGreetingText();
    }

    /** Opens one search card's message form, dismissing only a leftover form from a prior test. */
    protected void openMessageRequestFromSearchCard() {
        closeRequestDialogIfOpen();
        new NavigationFunctions(driver).navigateToSearchPage();
        new SearchPage(driver).clickFirstMessageButton();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .withMessage("The result card did not open the message request form; current URL: "
                        + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(requestDialog));
    }

    private void closeRequestDialogIfOpen() {
        for (WebElement dialog : driver.findElements(requestDialog)) {
            if (dialog.isDisplayed()) {
                driver.findElement(closeButton).click();
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.invisibilityOfElementLocated(requestDialog));
                return;
            }
        }
    }
}
