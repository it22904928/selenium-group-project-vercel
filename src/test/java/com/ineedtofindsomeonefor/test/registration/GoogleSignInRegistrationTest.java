package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.ui.models.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Tests Google authentication through Sign in → Create Account → Continue with Google.
 */
@Epic("INeedToFindSomeoneFor")
@Feature("Registration with Google")
public class GoogleSignInRegistrationTest extends RegistrationBaseTest {

    @Test(description = "Google-001 - First-Time Google User")
    public void firstTimeGoogleUserCanCreateAnAppAccount() {
        TestData testData = registerFunctions.getGoogleTestData(assertionFilePath, "Google-001");
        String email = registerFunctions.resolveGoogleCredential(testData.getGoogleEmailProperty());
        String password = registerFunctions.resolveGoogleCredential(testData.getGooglePasswordProperty());
        if (email == null) {
            throw new SkipException("Configure " + testData.getGoogleEmailProperty()
                    + " as a JVM property or environment variable");
        }
        if (password == null) {
            throw new SkipException("Configure " + testData.getGooglePasswordProperty()
                    + " as a JVM property or environment variable");
        }

        registerFunctions.navigateToGoogleSignIn();
        String appWindow = registerFunctions.startGoogleLogin(email, password);
        registerFunctions.finishGoogleFlow(appWindow);
        Assert.assertTrue(registerFunctions.isGoogleAuthenticated(),
                "A first-time Google user should be able to create an app account");
    }

    @Test(description = "Google-002 - Google Login - Existing Account")
    public void existingGoogleAccountCanSignInFromRegistration() {
        TestData testData = registerFunctions.getGoogleTestData(assertionFilePath, "Google-002");
        String email = registerFunctions.resolveGoogleCredential(testData.getGoogleEmailProperty());
        String password = registerFunctions.resolveGoogleCredential(testData.getGooglePasswordProperty());
        if (email == null) {
            throw new SkipException("Configure " + testData.getGoogleEmailProperty()
                    + " as a JVM property or environment variable");
        }
        if (password == null) {
            throw new SkipException("Configure " + testData.getGooglePasswordProperty()
                    + " as a JVM property or environment variable");
        }

        registerFunctions.navigateToGoogleSignIn();
        String appWindow = registerFunctions.startGoogleLogin(email, password);
        registerFunctions.finishGoogleFlow(appWindow);
        Assert.assertTrue(registerFunctions.isGoogleAuthenticated(),
                "The existing Google account should sign in to the app");
    }

    @Test(description = "Google-003 - Close Popup Mid Flow")
    public void closingGooglePopupMidFlowKeepsRegistrationPageOpen() {
        String appWindow = registerFunctions.openGooglePopupFromSignIn();
        String popupWindow = driver.getWindowHandle();
        Assert.assertNotEquals(popupWindow, appWindow,
                "Google sign-in should open in a separate popup");

        registerFunctions.closeGooglePopup(appWindow);

        Assert.assertTrue(driver.getCurrentUrl() != null
                        && driver.getCurrentUrl().contains("/register"),
                "Closing the Google popup should return to the registration page");
        Assert.assertFalse(registerFunctions.isGoogleAuthenticated(),
                "Closing the popup before completing sign-in should not authenticate the user");
    }
}
