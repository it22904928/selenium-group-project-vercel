package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.testng.annotations.BeforeClass;

import java.util.List;

public class NormalSearchBaseTest extends BaseTest {

    public NormalSearchBaseTest(String testDataFilePath) {
        super(testDataFilePath);
    }

    @BeforeClass(alwaysRun = true)
    public void signInForSearchTests() {
        List<TestData> credentials = JsonHandler.getTestDataListById(
                "TestData/Authentication/auth.json", "TC-001");
        if (credentials.isEmpty() || credentials.get(0).getLoginEmail() == null
                || credentials.get(0).getLoginPassword() == null
                || credentials.get(0).getLoginEmail().isBlank()
                || credentials.get(0).getLoginPassword().isBlank()) {
            throw new IllegalStateException("Valid TC-001 credentials are required in "
                    + "TestData/Authentication/auth.json for search tests");
        }

        TestData account = credentials.get(0);
        new NavigationFunctions(driver).navigateToSignInPage();
        HomePage homePage = new SignInFunctions(driver)
                .signInUsingCredentials(account.getLoginEmail(), account.getLoginPassword());
        homePage.getGreetingText();
    }
}
