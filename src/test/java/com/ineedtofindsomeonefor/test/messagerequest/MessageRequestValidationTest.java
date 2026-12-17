package com.ineedtofindsomeonefor.test.messagerequest;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;


@Epic("INeedToFindSomeoneFor")
@Feature("Message Request Validation")
public class MessageRequestValidationTest extends MessageRequestBaseTest {
    private final By messageField = By.xpath("//label[normalize-space()='Message']/following-sibling::textarea");
    private final By sendButton = By.xpath("//button[normalize-space()='Send message']");
    private final By sentForApproval = By.xpath("//*[normalize-space()='Sent for approval.']");

    @Test(description = "TC-MSG-004: Empty message is not sent")
    public void rejectsEmptyMessage() {
        openMessageRequestFromSearchCard();
        driver.findElement(messageField).clear();
        driver.findElement(sendButton).click();

        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(),
                "Form should remain open when the message is empty");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "An empty message should not be sent for approval");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-005: Whitespace-only message is not sent")
    public void rejectsWhitespaceOnlyMessage() {
        openMessageRequestFromSearchCard();
        WebElement message = driver.findElement(messageField);
        message.clear();
        message.sendKeys("   ");
        driver.findElement(sendButton).click();

        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(),
                "Form should remain open when the message contains only whitespace");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "Whitespace-only content should not be sent for approval");
        softAssert.assertAll();
    }
}
