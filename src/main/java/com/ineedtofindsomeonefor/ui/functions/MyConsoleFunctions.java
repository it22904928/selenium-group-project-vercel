package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.MyConsolePage;
import org.openqa.selenium.WebDriver;

public class MyConsoleFunctions {
    private final MyConsolePage myConsolePage;

    // Constructor
    public MyConsoleFunctions(WebDriver driver) {
        this.myConsolePage = new MyConsolePage(driver);
    }

    public boolean isMyConsolePageDisplayed() {
        return myConsolePage.isMyConsolePageDisplayed();
    }

    public boolean isIncomingRequestsDisplayed() {
        return myConsolePage.isIncomingRequestsSectionDisplayed();
    }

    public boolean isIncomingRequestsTableDisplayed() {
        return myConsolePage.isIncomingRequestsTableDisplayed();
    }

    public int getIncomingRequestsCount() {
        return extractCount(
                myConsolePage.getIncomingRequestsCount()
        );
    }

    public int getIncomingRequestsRowsCount() {
        return myConsolePage.getIncomingRequestsRowsCount();
    }

    public boolean isIncomingRequestsEmptyMessageDisplayed() {
        return myConsolePage.isIncomingRequestsEmptyMessageDisplayed();
    }

    public boolean isIncomingRequestCountMatching() {
        return getIncomingRequestsCount()
                == getIncomingRequestsRowsCount();
    }

    public int getSentRequestsCount() {
        return extractCount(myConsolePage.getSentRequestsCount());
    }

    public int getSentRequestsRowsCount() {
        return myConsolePage.getSentRequestsRowsCount();
    }

    public boolean isSentRequestsEmptyMessageDisplayed() {
        return myConsolePage.isSentRequestsEmptyMessageDisplayed();
    }

    public boolean isSentRequestsDisplayed() {
        return myConsolePage.isSentRequestsSectionDisplayed();
    }

    public String getIncomingRequestSeeker(int rowIndex) {
        return myConsolePage.getIncomingRequestSeeker(rowIndex);
    }

    public String getIncomingRequestPurpose(int rowIndex) {
        return myConsolePage.getIncomingRequestPurpose(rowIndex);
    }

    public String getIncomingRequestMessage(int rowIndex) {
        return myConsolePage.getIncomingRequestMessage(rowIndex);
    }

    public String getIncomingRequestStatus(int rowIndex) {
        return myConsolePage.getIncomingRequestStatus(rowIndex);
    }

    public boolean isChatButtonDisplayed(int rowIndex) {
        return myConsolePage.isChatButtonDisplayed(rowIndex);
    }

    public void clickChatButton(int rowIndex) {
        myConsolePage.clickChatButton(rowIndex);
    }

    public void clickApproveButton(int rowIndex) {
        myConsolePage.clickApproveButton(rowIndex);
    }

    public int getApprovableIncomingRequestRowIndex() {
        return myConsolePage.getApprovableIncomingRequestRowIndex();
    }

    public int getRejectableIncomingRequestRowIndex() {
        return myConsolePage.getRejectableIncomingRequestRowIndex();
    }

    public void clickRejectButton(int rowIndex) {
        myConsolePage.clickRejectButton(rowIndex);
    }

    public boolean isApprovedLabelDisplayed(int rowIndex) {
        return myConsolePage.isApprovedLabelDisplayed(rowIndex);
    }

    public boolean isRequestApproved(int rowIndex) {
        return myConsolePage.isApprovedLabelDisplayed(rowIndex);
    }

    public boolean isRequestRejected(int rowIndex) {
        return myConsolePage.isRejectedLabelDisplayed(rowIndex);
    }

    private int extractCount(String countText) {

        String number = countText.replaceAll("[^0-9]", "");

        if (number.isEmpty()) {
            return 0;
        }

        return Integer.parseInt(number);
    }
}
