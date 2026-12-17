package com.ineedtofindsomeonefor.test.myconsole;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Epic("INeedToFindSomeoneFor")
@Feature("My Console - Sent Requests")
public class SentRequestsTest extends MyConsoleBaseTest {
    public SentRequestsTest() {
        super();
    }

    @Test(description = "Verify Sent Requests section is displayed")
    public void verifySentRequestsSectionDisplayed() {
        softAssert.assertTrue(
                myConsoleFunctions.isSentRequestsDisplayed(),
                "Sent Requests section should be displayed"
        );
        softAssert.assertAll();
    }

    @Test(description = "Verify Sent Requests count matches table rows")
    public void verifySentRequestsCountMatchesTableRows() {
        int displayedCount = myConsoleFunctions.getSentRequestsCount();
        int tableRowCount = myConsoleFunctions.getSentRequestsRowsCount();

        softAssert.assertEquals(
                displayedCount,
                tableRowCount,
                "Sent Requests count should match the number of table rows"
        );
        softAssert.assertAll();
    }

    @Test(description = "Verify empty message is displayed when there are no Sent Requests")
    public void verifyEmptyMessageDisplayedWhenThereAreNoSentRequests() {
        if (myConsoleFunctions.getSentRequestsRowsCount() > 0) {
            return;
        }

        softAssert.assertTrue(
                myConsoleFunctions.isSentRequestsEmptyMessageDisplayed(),
                "Empty message should be displayed when there are no sent requests"
        );
        softAssert.assertAll();
    }
}
