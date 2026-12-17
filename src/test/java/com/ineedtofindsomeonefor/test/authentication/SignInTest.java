package com.ineedtofindsomeonefor.test.authentication;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.RegisterFunctions;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.HomePage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@Epic("INeedToFindSomeoneFor")
@Feature("Sign In")
public class SignInTest extends AuthenticationBaseTest{

    private SignInFunctions signInFunctions;
    private NavigationFunctions navigationFunctions;

    @BeforeClass
    public void initializeFunctions(){
        signInFunctions = new SignInFunctions(driver);
        navigationFunctions = new NavigationFunctions(driver);
    }

    @Test(description="TC-001", dataProvider = "commonDataProvider")
    public void verifySignInUsingCorrectAuthorization(TestData testData) {
        navigationFunctions.navigateToSignInPage();
        HomePage homePage = signInFunctions.signInUsingCredentials(
                testData.getLoginEmail(), testData.getLoginPassword());
        softAssert.assertEquals(homePage.getGreetingText(), testData.getGreetingText(),
                "Greeting text mismatch");
        setPassReason("Valid credentials signed the user in and the greeting matched the expected text.");
    }

}
