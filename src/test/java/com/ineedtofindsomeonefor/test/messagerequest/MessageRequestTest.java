package com.ineedtofindsomeonefor.test.messagerequest;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;


@Epic("INeedToFindSomeoneFor")
@Feature("Message Requests")
public class MessageRequestTest extends MessageRequestBaseTest {
    private final By purposeSelect = By.xpath("//label[normalize-space()='Purpose']/following-sibling::select");
    private final By serviceInput = By.xpath("//label[normalize-space()='Service']/following-sibling::input");
    private final By messageField = By.xpath("//label[normalize-space()='Message']/following-sibling::textarea");
    private final By sentForApproval = By.xpath("//*[normalize-space()='Sent for approval.']");
    private final By sendButton = By.xpath("//button[normalize-space()='Send message']");

    @Test(description = "TC-MSG-001: Open, fill, and submit one friendship request")
    public void sendsFriendshipRequestForApproval() {
        openMessageRequestFromSearchCard();

        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(), "Request dialog should open");
        softAssert.assertTrue(driver.findElement(purposeSelect).isDisplayed(), "Purpose should be shown");
        softAssert.assertTrue(driver.findElement(messageField).isDisplayed(), "Message field should be shown");

        WebElement service = driver.findElement(serviceInput);
        softAssert.assertTrue(service.getAttribute("readonly") != null,
                "The selected profile service should be read-only");
        softAssert.assertEquals(service.getAttribute("value"), "Friend > Study Buddy");

        new Select(driver.findElement(purposeSelect)).selectByValue("friendship");
        driver.findElement(messageField).sendKeys("Hello, I would like to connect about this service.");
        driver.findElement(sendButton).click();

        softAssert.assertTrue(waitForSentForApproval(),
                "Submitting the request should display 'Sent for approval.'");
        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(),
                "The request modal should remain open after a successful send");
        softAssert.assertAll();
    }

    private boolean waitForSentForApproval() {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .withMessage("The message request submission confirmation did not appear")
                .until(ExpectedConditions.visibilityOfElementLocated(sentForApproval))
                .isDisplayed();
    }
}
