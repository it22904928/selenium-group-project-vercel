package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.test.BaseTest;
import com.ineedtofindsomeonefor.ui.functions.RegisterFunctions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

/**
 * Loads registration test data and shares the common browser setup.
 */
public class RegistrationBaseTest extends BaseTest {
    protected RegisterFunctions registerFunctions;

    public RegistrationBaseTest() {
        super("TestData/Registration/register.json");
    }

    @BeforeClass(alwaysRun = true)
    public void initializeRegistrationFunctions() {
        registerFunctions = new RegisterFunctions(driver, APP_URL);
    }

    @BeforeMethod(alwaysRun = true)
    public void resetRegistrationSession() {
        registerFunctions.resetRegistrationSession();
    }
}
