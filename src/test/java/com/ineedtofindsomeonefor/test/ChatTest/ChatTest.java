
package com.ineedtofindsomeonefor.test.ChatTest;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.chatFunctions;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.utils.ConfigReader;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

@Epic("INeedToFindSomeoneFor")
@Feature("Chats")
public class ChatTest extends BaseTest {

    private chatFunctions chatFunctions;

    @BeforeClass(alwaysRun = true)
    public void signInForChatTests() {
        List<TestData> credentials = JsonHandler.getTestDataListById(
                "TestData/Authentication/auth.json", "TC-001");
        if (credentials.isEmpty()) {
            throw new IllegalStateException("Authentication test data TC-001 was not found");
        }
        NavigationFunctions navigation = new NavigationFunctions(driver);
        navigation.navigateToSignInPage();
        HomePage home = new SignInFunctions(driver).signInUsingCredentials(
                credentials.get(0).getLoginEmail(), credentials.get(0).getLoginPassword());
        home.getGreetingText();
    }

    @BeforeMethod
    public void openChatsPage() {

        // Navigate to Chats page after login
        driver.get(ConfigReader.getProperty("chatsUrl"));

        chatFunctions = new chatFunctions(driver);

        // Verify that the Chats page is displayed
        Assert.assertTrue(
                chatFunctions.verifyChatsPageIsDisplayed(),
                "Unable to open Chats page. Check whether login was successful."
        );
    }

    // TC_CHAT_001
    // Verify that the Chats page opens successfully.
    @Test
    public void verifyChatsPageIsDisplayed() {

        Assert.assertTrue(
                chatFunctions.verifyChatsPageIsDisplayed(),
                "Chats page is not displayed."
        );
    }

    // TC_CHAT_002
    // Verify the Chats page heading.
    @Test
    public void verifyChatsPageHeading() {

        String actualHeading =
                chatFunctions.getChatsPageHeading();

        Assert.assertEquals(
                actualHeading,
                "My Chats",
                "Incorrect Chats page heading."
        );
    }

    // TC_CHAT_003
    // Verify that a conversation is displayed.
    @Test
    public void verifyConversationIsDisplayed() {
        String conversationName = chatFunctions.getFirstConversationName();

        Assert.assertTrue(
                conversationName != null
                        && chatFunctions.verifyConversationIsDisplayed(conversationName),
                "Expected conversation was not displayed."
        );
    }

    // TC_CHAT_004
    // Verify that the conversation list is not empty.
    @Test
    public void verifyConversationListIsNotEmpty() {

        int count = chatFunctions.getConversationCount();

        Assert.assertTrue(
                count > 0,
                "No conversation cards were found."
        );
    }

    // TC_CHAT_005
    // Verify that a conversation can be opened.
    @Test
    public void verifyConversationCanBeOpened() {
        String conversationName = chatFunctions.getFirstConversationName();

        Assert.assertNotNull(conversationName, "No conversation is available to open.");
        chatFunctions.openConversation(conversationName);

        // Conversation opening should be verified
        // using the actual conversation page element.
        Assert.assertTrue(
                chatFunctions.isConversationOpen(),
                "Conversation did not open."
        );
    }

    // TC_CHAT_006
    // Verify that the browser is on the Chats route.
    @Test
    public void verifyChatsPageRoute() {
        Assert.assertTrue(
                driver.getCurrentUrl().endsWith("/chats"),
                "Browser is not on the Chats page route."
        );
    }

    // TC_CHAT_007
    // Verify that a conversation that does not exist is not shown.
    @Test
    public void verifyUnknownConversationIsNotDisplayed() {
        Assert.assertFalse(
                chatFunctions.verifyConversationIsDisplayed("Unknown Test User"),
                "An unknown conversation was unexpectedly displayed."
        );
    }

    // TC_CHAT_008
    // Verify that opening a conversation navigates to its chat route.
    @Test
    public void verifyConversationDetailRoute() {
        String conversationName = chatFunctions.getFirstConversationName();
        Assert.assertNotNull(conversationName, "No conversation is available to open.");
        chatFunctions.openConversation(conversationName);

        Assert.assertTrue(
                chatFunctions.isConversationOpen()
                        && driver.getCurrentUrl().contains("/chat/"),
                "Opening the conversation did not navigate to its detail route."
        );
    }
}
