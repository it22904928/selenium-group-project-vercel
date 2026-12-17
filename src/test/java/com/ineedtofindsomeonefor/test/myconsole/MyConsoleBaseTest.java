package com.ineedtofindsomeonefor.test.myconsole;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.MyConsoleFunctions;
import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.util.List;

public class MyConsoleBaseTest extends BaseTest {

    public MyConsoleBaseTest() {
        super("TestData/Authentication/auth.json");
    }

    private SignInFunctions signInFunctions;
    private NavigationFunctions navigationFunctions;

    protected MyConsoleFunctions myConsoleFunctions;

    @BeforeClass(alwaysRun = true)
    public void initializeFunctionsAndSignIn(){
        signInFunctions = new SignInFunctions(driver);
        navigationFunctions = new NavigationFunctions(driver);
        myConsoleFunctions = new MyConsoleFunctions(driver);

        List<TestData> testDataList = JsonHandler.getTestDataListById("TestData/Authentication/auth.json", "TC-001");
        if (testDataList.isEmpty()) {
            throw new RuntimeException(
                    "Authentication test data not found for TC-001"
            );
        }

        TestData testData = testDataList.get(0);

        navigationFunctions.navigateToSignInPage();
        HomePage homePage = signInFunctions.signInUsingCredentials(
                testData.getLoginEmail(),
                testData.getLoginPassword()
        );
        // Wait for the authenticated navigation bar before the first
        // @BeforeMethod attempts to open My Console.
        homePage.getGreetingText();
    }

    @BeforeMethod(alwaysRun = true)
    public void navigateToMyConsole(){
        navigationFunctions.navigateToMyConsole();
        if (!myConsoleFunctions.isMyConsolePageDisplayed()) {
            throw new IllegalStateException("My Console page did not load");
        }
    }


}
