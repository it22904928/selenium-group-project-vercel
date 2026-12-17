package com.ineedtofindsomeonefor.test.messagerequest;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;


@Epic("INeedToFindSomeoneFor")
@Feature("Message Request Dismissal")
public class MessageRequestDismissalTest extends MessageRequestBaseTest {
    private static final long VISUAL_PAUSE_MS = Long.getLong("messageRequest.visualPauseMs", 1500L);

    private final By sentForApproval = By.xpath("//*[normalize-space()='Sent for approval.']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");

    @Test(description = "TC-MSG-002: Cancel closes the request form without sending")
    public void cancelClosesRequestForm() {
        openMessageRequestFromSearchCard();
        pauseForVisualCheck();
        driver.findElement(cancelButton).click();

        softAssert.assertTrue(waitForRequestDialogToClose(), "Cancel should close the dialog");
        pauseForVisualCheck();
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "Cancel should not submit the request");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-003: Close control dismisses the request form")
    public void closeControlClosesRequestForm() {
        openMessageRequestFromSearchCard();
        pauseForVisualCheck();
        driver.findElement(closeButton).click();

        softAssert.assertTrue(waitForRequestDialogToClose(), "Close should dismiss the dialog");
        pauseForVisualCheck();
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "Close should not submit the request");
        softAssert.assertAll();
    }

    private boolean waitForRequestDialogToClose() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("The message request dialog did not close")
                .until(ExpectedConditions.invisibilityOfElementLocated(requestDialog));
    }

    private void pauseForVisualCheck() {
        if (VISUAL_PAUSE_MS <= 0) {
            return;
        }
        try {
            Thread.sleep(VISUAL_PAUSE_MS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Visual pause was interrupted", interrupted);
        }
    }
}
