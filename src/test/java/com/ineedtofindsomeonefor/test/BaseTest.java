package com.ineedtofindsomeonefor.test;

import com.ineedtofindsomeonefor.test.listeners.TestResultLogger;
import com.ineedtofindsomeonefor.ui.core.BrowserFactory;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.openqa.selenium.WebDriver;
import org.testng.Reporter;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.lang.reflect.Method;
import java.util.List;

@Listeners(TestResultLogger.class)
public class BaseTest {

    protected static final String APP_URL = "https://test.ineedtofindsomeonefor.com/";
    protected final String assertionFilePath;
    protected WebDriver driver;
    protected SoftAssert softAssert;

    protected BaseTest() {
        this(null);
    }

    public BaseTest(String assertionFilePath) {
        this.assertionFilePath = assertionFilePath;
    }

    @BeforeClass(alwaysRun = true)
    public void openBrowser() {
        driver = BrowserFactory.createDriver();
        driver.manage().window().maximize();
        driver.get(APP_URL);
    }

    @BeforeMethod(alwaysRun = true)
    public void initializeSoftAssert() {
        softAssert = new SoftAssert();
    }

    // The result listener finalizes these before reporting the test outcome.
    public void verifySoftAssertions() {
        if (softAssert != null) {
            softAssert.assertAll();
        }
    }

    protected void setPassReason(String reason) {
        Reporter.getCurrentTestResult().setAttribute(TestResultLogger.PASS_REASON_ATTRIBUTE, reason);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        try {
            BrowserFactory.quitDriver();
        } finally {
            driver = null;
        }
    }

    @DataProvider
    public Object[][] commonDataProvider(Method method) {
        String testDescription = method.getAnnotation(Test.class).description();
        String testCaseId = testDescription.split(" - ", 2)[0];
        List<TestData> testDataList = JsonHandler.getTestDataListById(assertionFilePath, testCaseId);
        Object[][] testDataArray = new Object[testDataList.size()][1];

        for (int index = 0; index < testDataList.size(); index++) {
            testDataArray[index][0] = testDataList.get(index);
        }

        return testDataArray;
    }
}
