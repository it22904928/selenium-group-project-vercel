package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.MyProfilePage;
import org.openqa.selenium.WebDriver;

public class MyProfileFunctions {

    private final MyProfilePage myProfilePage;

    public MyProfileFunctions(WebDriver driver) {
        this.myProfilePage = new MyProfilePage(driver);
    }

    public MyProfilePage updateSeekerProfile(TestData testData) {
        myProfilePage.selectRole(testData.getRole());
        myProfilePage.enterDisplayName(testData.getDisplayName());
        myProfilePage.chooseProfilePicture(testData.getProfileImage());
        myProfilePage.selectGender(testData.getGender());
        myProfilePage.enterCountryCode(testData.getCountryCode());
        myProfilePage.enterCity(testData.getCity());
        myProfilePage.enterBio(testData.getBio());
        myProfilePage.saveChanges(testData.getProfileUpdateMessage());
        return myProfilePage;
    }
}
