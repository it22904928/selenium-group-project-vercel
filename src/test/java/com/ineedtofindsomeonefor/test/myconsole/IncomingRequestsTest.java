package com.ineedtofindsomeonefor.test.myconsole;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;
import org.testng.Assert;

@Epic("INeedToFindSomeoneFor")
@Feature("My Console - Incoming Requests")
public class IncomingRequestsTest extends MyConsoleBaseTest{
    public IncomingRequestsTest() {
        super();
    }

    @Test(description = "Verify Incoming Requests section is displayed")
    public void verifyIncomingRequestsSectionDisplayed() {
        softAssert.assertTrue(myConsoleFunctions.isIncomingRequestsDisplayed(), "Incoming Requests section should be displayed");
        softAssert.assertAll();
    }

    @Test(description = "Verify Incoming Requests count matches table rows")
    public void verifyIncomingRequestsCountMatchesTableRows() {
        int displayedCount = myConsoleFunctions.getIncomingRequestsCount();
        int tableRowCount = myConsoleFunctions.getIncomingRequestsRowsCount();

        softAssert.assertEquals(
                displayedCount,
                tableRowCount,
                "Incoming Requests count should match the number of table rows"
        );
        softAssert.assertAll();
    }

    @Test(description = "Verify empty message is displayed when there are no Incoming Requests")
    public void verifyEmptyMessageDisplayedWhenThereAreNoIncomingRequests() {
        if (myConsoleFunctions.getIncomingRequestsRowsCount() > 0) {
            return;
        }

        softAssert.assertTrue(
                myConsoleFunctions.isIncomingRequestsEmptyMessageDisplayed(),
                "Empty message should be displayed when there are no incoming requests"
        );
        softAssert.assertAll();
    }

    @Test(description = "Verify an Incoming Request can be approved")
    public void verifyIncomingRequestCanBeApproved() {
        int rowIndex = myConsoleFunctions.getApprovableIncomingRequestRowIndex();
        Assert.assertTrue(rowIndex >= 0, "At least one approvable incoming request is required");

        myConsoleFunctions.clickApproveButton(rowIndex);

        softAssert.assertTrue(
                myConsoleFunctions.isRequestApproved(rowIndex),
                "The approved label should be displayed in the row whose request was approved"
        );
        softAssert.assertTrue(
                myConsoleFunctions.isChatButtonDisplayed(rowIndex),
                "Chat button should be displayed in the approved incoming request row"
        );
        softAssert.assertAll();
    }

    @Test(description = "Verify an Incoming Request can be rejected")
    public void verifyIncomingRequestCanBeRejected() {
        int rowIndex = myConsoleFunctions.getRejectableIncomingRequestRowIndex();
        Assert.assertTrue(rowIndex >= 0, "At least one rejectable incoming request is required");

        myConsoleFunctions.clickRejectButton(rowIndex);

        softAssert.assertTrue(
                myConsoleFunctions.isRequestRejected(rowIndex),
                "The rejected label should be displayed in the row whose request was rejected"
        );
        softAssert.assertAll();
    }

}
