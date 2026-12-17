package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.ChatsPage;
import org.openqa.selenium.WebDriver;

public class chatFunctions {

    private ChatsPage ChatsPage;

    public chatFunctions(WebDriver driver) {
        ChatsPage = new ChatsPage(driver);
    }

    public boolean verifyChatsPageIsDisplayed() {
        return ChatsPage.isChatsHeadingDisplayed();
    }

    public String getChatsPageHeading() {
        return ChatsPage.getChatsHeading();
    }

    public int getConversationCount() {
        return ChatsPage.getConversationCount();
    }

    public String getFirstConversationName() {
        return ChatsPage.getFirstConversationName();
    }

    public boolean verifyConversationIsDisplayed(String name) {
        return ChatsPage.isConversationDisplayed(name);
    }

    public void openConversation(String name) {
        ChatsPage.openConversation(name);
    }
    public boolean isConversationOpen() {
        return ChatsPage.isConversationOpen();
    }
}
