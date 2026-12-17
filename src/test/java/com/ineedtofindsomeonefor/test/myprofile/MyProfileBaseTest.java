package com.ineedtofindsomeonefor.test.myprofile;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.MyProfileFunctions;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.pages.MyProfilePage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.util.List;

public class MyProfileBaseTest extends BaseTest {

    private static final String AUTH_DATA = "TestData/Authentication/auth.json";
    protected MyProfileFunctions myProfileFunctions;
    protected MyProfilePage myProfilePage;

    public MyProfileBaseTest() {
        super("TestData/MyProfile/myprofile.json");
    }

    @BeforeClass(alwaysRun = true)
    public void signInForProfileTests() {
        TestData credentials = readCredentials();
        new NavigationFunctions(driver).navigateToSignInPage();
        HomePage homePage = new SignInFunctions(driver).signInUsingCredentials(
                credentials.getLoginEmail(), credentials.getLoginPassword());
        // The existing login function returns immediately after clicking Sign in.
        // Waiting for the greeting ensures authentication has finished before /me.
        homePage.getGreetingText();
        myProfileFunctions = new MyProfileFunctions(driver);
        myProfilePage = new MyProfilePage(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void openMyProfilePage() {
        myProfilePage.open();
    }

    private TestData readCredentials() {
        List<TestData> authenticationData;
        try {
            // Authentication uses TC-001; the Excel profile case uses TC_001.
            authenticationData = JsonHandler.getTestDataListById(AUTH_DATA, "TC-001");
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Populate " + AUTH_DATA
                    + " using auth.example.json before running My Profile tests", exception);
        }

        if (authenticationData.isEmpty()) {
            throw new IllegalStateException("Add login data for TC-001 in " + AUTH_DATA);
        }
        TestData credentials = authenticationData.get(0);
        if (credentials.getLoginEmail() == null || credentials.getLoginEmail().isBlank()
                || credentials.getLoginPassword() == null || credentials.getLoginPassword().isBlank()) {
            throw new IllegalStateException("Set loginEmail and loginPassword for TC-001 in " + AUTH_DATA);
        }
        return credentials;
    }
}
