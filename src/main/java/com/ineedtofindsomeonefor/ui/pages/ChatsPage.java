package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ChatsPage extends BasePage {

    // Locate only the actual heading text.
    private final By chatsHeading =
            By.xpath("//*[normalize-space(.)='My Chats' and not(*)]");

    private final By loadingIndicator =
            By.xpath("//*[normalize-space(.)='Loading...']");
    private final By conversationCards = By.cssSelector("a[href^='/chat/']");
    private final By openConversationHeading =
            By.xpath("//*[starts-with(normalize-space(.), 'Chat with User #') and not(*)]");

    public ChatsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isChatsHeadingDisplayed() {
        return isDisplayed(chatsHeading);
    }

    public String getChatsHeading() {
        return getText(chatsHeading);
    }

    public int getConversationCount() {
        waitForConversationsLoaded();
        return driver.findElements(conversationCards).size();
    }

    public String getFirstConversationName() {
        waitForConversationsLoaded();
        List<WebElement> cards = driver.findElements(conversationCards);
        if (cards.isEmpty()) {
            return null;
        }
        return cards.get(0).findElement(By.cssSelector(".h3")).getText().trim();
    }

    public boolean isConversationDisplayed(String name) {
        waitForConversationsLoaded();
        return findConversationCard(name) != null;
    }

    public void openConversation(String name) {
        waitForConversationsLoaded();
        WebElement card = findConversationCard(name);
        if (card == null) {
            throw new NoSuchElementException("Conversation not found: " + name);
        }
        card.click();
    }
    public boolean isConversationOpen() {

        try {
            wait.waitForUrl("/chat/");
            return wait.waitForVisibility(openConversationHeading).isDisplayed();

        } catch (Exception e) {
            return false;
        }
    }

    private void waitForConversationsLoaded() {
        wait.waitForVisibility(chatsHeading);
        wait.waitForInvisibility(loadingIndicator);
    }

    private WebElement findConversationCard(String name) {
        for (WebElement card : driver.findElements(conversationCards)) {
            String cardName = card.findElement(By.cssSelector(".h3")).getText().trim();
            if (cardName.equalsIgnoreCase(name.trim())) {
                return card;
            }
        }
        return null;
    }

}
