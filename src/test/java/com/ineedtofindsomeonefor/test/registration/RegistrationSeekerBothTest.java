package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.ui.functions.RegisterFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.RegistrationPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.TimeoutException;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Covers Seeker and Both registration flows using values from the shared test data.
 */
@Epic("INeedToFindSomeoneFor")
@Feature("Registration")
public class RegistrationSeekerBothTest extends RegistrationBaseTest {
    // REG-001: Create a Seeker account with the configured registration details.
    @Test(description = "REG-001 - Seeker Account Creation E2E", dataProvider = "commonDataProvider", priority = 1)
    public void verifyCreateAccountForSeekerEndToEndFlow(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage seekerRegisterPage = new RegistrationPage(driver);
        softAssert.assertEquals(seekerRegisterPage.getCreateAccountButtonText(), testData.getCreateAccountButton(),
                "Create account button label should match the expected value");

        testData.setRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        registerFunctions.createAccountForSeeker(
                testData.getRegisterEmail(),
                testData.getRegisterPassword(),
                testData.getDisplayName(),
                testData.getRegisteringAs(),
                testData.getBornCity(),
                testData.getDetailsBio(),
                testData.getProfileImage()
        );

        softAssert.assertTrue(registerFunctions.acceptAgreement(testData),
                "Seeker agreement should be selected before continuing");
        RegistrationPage emailVerificationPage = new RegistrationPage(driver);
        softAssert.assertEquals(emailVerificationPage.getVerificationButtonText(),
                testData.getVerificationButton(),
                "Email verification button label should match the expected value");
        registerFunctions.verifyEmailAndCode(
                testData.getVerificationCode()
        );
    }

    // REG-002: Create a Both account with the configured registration details.
    @Test(description = "REG-002 - Both Account Creation E2E (when categories are available)",
            dataProvider = "commonDataProvider", priority = 2)
    public void verifyCreateAccountForBothEndToEndFlow(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage bothRegisterPage = new RegistrationPage(driver);
        softAssert.assertEquals(bothRegisterPage.getBothCreateAccountButtonText(), testData.getBothCreateAccountButton(),
                "Create account button label should match the expected value");
        if (assertCatalogUnavailableIfNeeded(bothRegisterPage)) {
            return;
        }

        testData.setBothRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        registerFunctions.createAccountForBoth(
                testData.getBothRegisterEmail(),
                testData.getBothRegisterPassword(),
                testData.getBothDisplayName(),
                testData.getBothRole(),
                testData.getBothSpecialCategory(),
                testData.getBothSubCategory(),
                testData.getBothExperiencedYears(),
                testData.getBothHourlyRate(),
                testData.getBothPrimaryWorkArea(),
                testData.getBothPreferredArea(),
                testData.getBothRateCurrency(),
                testData.getBothServiceRadius(),
                testData.isBothServiceLocationPin(),
                testData.isBothUseMyLocation(),
                testData.isBothClearPin(),
                testData.getBothCity(),
                testData.getBothBio(),
                testData.getProfileImage()
        );

        softAssert.assertTrue(registerFunctions.acceptAgreement(testData),
                "Both agreement should be selected before continuing");
        RegistrationPage emailVerificationPage = new RegistrationPage(driver);
        softAssert.assertEquals(emailVerificationPage.getVerificationButtonText(),
                testData.getVerificationButton(),
                "Email verification button label should match the expected value");
        registerFunctions.verifyEmailAndCode(
                testData.getVerificationCode()
        );
    }

    // REG-003: Confirm that a Seeker account cannot be created without an email.
    @Test(description = "REG-003 - Seeker Acc ,Email Mandatory", dataProvider = "commonDataProvider", priority = 3)
    public void validateSeekerEmailIsMandatory(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage seekerRegisterPage = new RegistrationPage(driver);
        testData.setRegisterEmail(null);
        softAssert.assertEquals(seekerRegisterPage.getCreateAccountButtonText(), testData.getCreateAccountButton(),
                "Create account button label should match the expected value");

        registerFunctions.createAccountForSeeker(
                testData.getRegisterEmail(),
                testData.getRegisterPassword(),
                testData.getDisplayName(),
                testData.getRegisteringAs(),
                testData.getBornCity(),
                testData.getDetailsBio()
        );

        String validationMessage = seekerRegisterPage.waitForEmailValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing seeker email should show a browser email validation message");
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "Missing seeker email should keep the user on the registration form");
        Assert.assertFalse(seekerRegisterPage.isVerificationStepDisplayed(),
                "Missing seeker email must not proceed to email verification");
    }

    // REG-004: Confirm that a Seeker account cannot be created without a password.
    @Test(description = "REG-004 - Seeker Acc ,Password Mandatory", dataProvider = "commonDataProvider", priority = 4)
    public void validateSeekerPasswordIsMandatory(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage seekerRegisterPage = new RegistrationPage(driver);
        testData.setRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        testData.setRegisterPassword(null);
        registerFunctions.createAccountForSeeker(
                testData.getRegisterEmail(),
                testData.getRegisterPassword(),
                testData.getDisplayName(),
                testData.getRegisteringAs(),
                testData.getBornCity(),
                testData.getDetailsBio()
        );

        String validationMessage = seekerRegisterPage.waitForPasswordValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing seeker password should show the password requirement message");
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "Missing seeker password should keep the user on the registration form");
        Assert.assertFalse(seekerRegisterPage.isVerificationStepDisplayed(),
                "Missing seeker password must not proceed to email verification");
    }

    // REG-005: Confirm that a previously registered Seeker email is rejected.
    @Test(description = "REG-005 - Seeker Acc,Existing Email", dataProvider = "commonDataProvider", priority = 5)
    public void validateSeekerAccExistingEmail(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage seekerRegisterPage = new RegistrationPage(driver);
        registerFunctions.createAccountForSeeker(
                testData.getRegisterEmail(),
                testData.getRegisterPassword(),
                testData.getDisplayName(),
                testData.getRegisteringAs(),
                testData.getBornCity(),
                testData.getDetailsBio()
        );

        Assert.assertTrue(seekerRegisterPage.waitForRegistrationOutcome(),
                "Registration should show an error, agreement, or verification outcome");

        if (seekerRegisterPage.isRegistrationAgreementDisplayed()) {
            Assert.assertTrue(registerFunctions.acceptAgreement(testData),
                    "Seeker agreement should be selected before duplicate-email validation");
            Assert.assertTrue(seekerRegisterPage.waitForRegistrationOutcome(),
                    "Accepting the agreement should produce a registration result");
        }

        Assert.assertTrue(seekerRegisterPage.isRegistrationErrorDisplayed(),
                "A previously registered seeker email should be rejected after agreement submission");

        String errorMessage = seekerRegisterPage.waitForRegistrationError().toLowerCase();
        Assert.assertTrue(errorMessage.contains("email") || errorMessage.contains("already"),
                "Registered seeker email should show a duplicate email error; found: " + errorMessage);
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "Duplicate email should keep the user on the registration form");
        Assert.assertFalse(seekerRegisterPage.isVerificationStepDisplayed(),
                "Duplicate email must not proceed to email verification");
        Assert.assertFalse(seekerRegisterPage.isRegistrationAgreementDisplayed(),
                "Duplicate email must not open the registration agreement");
    }

    // REG-006: Confirm that a Both account cannot be created without an email.
    @Test(description = "REG-006 - Both Acc, Email is Mandatory", dataProvider = "commonDataProvider", priority = 6)
    public void validateBothAccEmailIsMandatory(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage bothRegisterPage = new RegistrationPage(driver);
        testData.setBothRegisterEmail(null);
        softAssert.assertEquals(bothRegisterPage.getBothCreateAccountButtonText(), testData.getBothCreateAccountButton(),
                "Create account button label should match the expected value");

        bothRegisterPage.typeBothRegisterPassword(testData.getBothRegisterPassword());
        bothRegisterPage.typeBothDisplayName(testData.getBothDisplayName());
        bothRegisterPage.selectRegisteringAs(testData.getBothRole());
        bothRegisterPage.clickBothCreateAccountButton();

        String validationMessage = bothRegisterPage.waitForEmailValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing Both email should show a browser email validation message");
        Assert.assertTrue(bothRegisterPage.isRegistrationFormDisplayed(),
                "Missing Both email should keep the user on the registration form");
        Assert.assertFalse(bothRegisterPage.isVerificationStepDisplayed(),
                "Missing Both email must not proceed to email verification");
    }

    // REG-007: Confirm that a Both account cannot be created without a password.
    @Test(description = "REG-007 - Both Acc, Password is Mandatory", dataProvider = "commonDataProvider", priority = 7)
    public void validateBothAccPasswordIsMandatory(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage bothRegisterPage = new RegistrationPage(driver);
        testData.setBothRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        testData.setBothRegisterPassword(null);
        bothRegisterPage.typeBothRegisterEmail(testData.getBothRegisterEmail());
        bothRegisterPage.typeBothDisplayName(testData.getBothDisplayName());
        bothRegisterPage.selectRegisteringAs(testData.getBothRole());
        bothRegisterPage.clickBothCreateAccountButton();

        String validationMessage = bothRegisterPage.waitForPasswordValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing Both password should show the password requirement message");
        Assert.assertTrue(bothRegisterPage.isRegistrationFormDisplayed(),
                "Missing Both password should keep the user on the registration form");
        Assert.assertFalse(bothRegisterPage.isVerificationStepDisplayed(),
                "Missing Both password must not proceed to email verification");
    }

    // REG-008: Confirm that a previously registered Both email is rejected.
    @Test(description = "REG-008 - Both Acc, Existing Email (when categories are available)",
            dataProvider = "commonDataProvider", priority = 8)
    public void validateBothAccExistingEmail(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage bothRegisterPage = new RegistrationPage(driver);
        if (assertCatalogUnavailableIfNeeded(bothRegisterPage)) {
            return;
        }
        registerFunctions.createAccountForBoth(
                testData.getBothRegisterEmail(),
                testData.getBothRegisterPassword(),
                testData.getBothDisplayName(),
                testData.getBothRole(),
                testData.getBothSpecialCategory(),
                testData.getBothSubCategory(),
                testData.getBothExperiencedYears(),
                testData.getBothHourlyRate(),
                testData.getBothPrimaryWorkArea(),
                testData.getBothPreferredArea(),
                testData.getBothRateCurrency(),
                testData.getBothServiceRadius(),
                testData.isBothServiceLocationPin(),
                testData.isBothUseMyLocation(),
                testData.isBothClearPin(),
                testData.getBothCity(),
                testData.getBothBio()
        );

        Assert.assertTrue(bothRegisterPage.waitForRegistrationOutcome(),
                "Registration should show an error, agreement, or verification outcome");

        if (bothRegisterPage.isRegistrationAgreementDisplayed()) {
            Assert.assertTrue(registerFunctions.acceptAgreement(testData),
                    "Both agreements should be selected before duplicate-email validation");
            Assert.assertTrue(bothRegisterPage.waitForRegistrationOutcome(),
                    "Accepting the agreement should produce a registration result");
        }

        Assert.assertTrue(bothRegisterPage.isRegistrationErrorDisplayed(),
                "A previously registered email should be rejected for a Both account");

        String errorMessage = bothRegisterPage.waitForRegistrationError().toLowerCase();
        Assert.assertTrue(errorMessage.contains("email") || errorMessage.contains("already"),
                "Registered email should show a duplicate email error; found: " + errorMessage);
        Assert.assertTrue(bothRegisterPage.isRegistrationFormDisplayed(),
                "Duplicate email should keep the user on the registration form");
        Assert.assertFalse(bothRegisterPage.isVerificationStepDisplayed(),
                "Duplicate email must not proceed to email verification");
        Assert.assertFalse(bothRegisterPage.isRegistrationAgreementDisplayed(),
                "Duplicate email must not open the registration agreement");
    }

    // REG-009: Switch from Seeker to Both, then complete a new Both registration.
    @Test(description = "REG-009 - Change Role from Seeker to Both (register when categories are available)",
            dataProvider = "commonDataProvider", priority = 9)
    public void changeRegistrationRoleFromSeekerToBothAndRegister(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage seekerRegisterPage = new RegistrationPage(driver);
        RegistrationPage bothRegisterPage = new RegistrationPage(driver);

        seekerRegisterPage.selectRegisteringAs("Seeker");
        Assert.assertTrue(seekerRegisterPage.isSeekerRoleSelected(),
                "Seeker should be selected before changing roles");
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "The shared Seeker registration fields should be visible");

        bothRegisterPage.selectRegisteringAs("Both");
        Assert.assertTrue(bothRegisterPage.isBothRoleSelected(),
                "Both should be selected after changing roles");
        Assert.assertTrue(bothRegisterPage.areProfessionalFieldLabelsDisplayed(),
                "Selecting Both should show the professional field labels");
        Assert.assertTrue(bothRegisterPage.areProfessionalFieldsDisplayed(),
                "Selecting Both should show the professional fields");
        if (assertCatalogUnavailableIfNeeded(bothRegisterPage)) {
            return;
        }

        softAssert.assertEquals(bothRegisterPage.getBothCreateAccountButtonText(),
                testData.getBothCreateAccountButton(),
                "Create account button label should match the expected value");
        testData.setBothRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        registerFunctions.createAccountForBoth(
                testData.getBothRegisterEmail(),
                testData.getBothRegisterPassword(),
                testData.getBothDisplayName(),
                testData.getBothRole(),
                testData.getBothSpecialCategory(),
                testData.getBothSubCategory(),
                testData.getBothExperiencedYears(),
                testData.getBothHourlyRate(),
                testData.getBothPrimaryWorkArea(),
                testData.getBothPreferredArea(),
                testData.getBothRateCurrency(),
                testData.getBothServiceRadius(),
                testData.isBothServiceLocationPin(),
                testData.isBothUseMyLocation(),
                testData.isBothClearPin(),
                testData.getBothCity(),
                testData.getBothBio(),
                testData.getProfileImage()
        );

        softAssert.assertTrue(registerFunctions.acceptAgreement(testData),
                "Both agreements should be selected before continuing");
        RegistrationPage emailVerificationPage = new RegistrationPage(driver);
        softAssert.assertEquals(emailVerificationPage.getVerificationButtonText(),
                testData.getVerificationButton(),
                "Email verification button label should match the expected value");
        registerFunctions.verifyEmailAndCode(testData.getVerificationCode());
    }

    // REG-010: Switch from Both to Seeker, then complete a new Seeker registration.
    @Test(description = "REG-010 - Change Role from Both to Seeker", dataProvider = "commonDataProvider", priority = 10)
    public void changeRegistrationRoleFromBothToSeekerAndRegister(TestData testData) {
        registerFunctions.navigateToRegisterPage();
        RegistrationPage seekerRegisterPage = new RegistrationPage(driver);
        RegistrationPage bothRegisterPage = new RegistrationPage(driver);

        bothRegisterPage.selectRegisteringAs("Both");
        Assert.assertTrue(bothRegisterPage.isBothRoleSelected(),
                "Both should be selected before changing roles");
        Assert.assertTrue(bothRegisterPage.areProfessionalFieldLabelsDisplayed(),
                "Both role should show the professional field labels");
        Assert.assertTrue(bothRegisterPage.areProfessionalFieldsDisplayed(),
                "Both role should show the professional fields");

        seekerRegisterPage.selectRegisteringAs("Seeker");
        Assert.assertTrue(seekerRegisterPage.isSeekerRoleSelected(),
                "Seeker should be selected after changing roles");
        Assert.assertTrue(bothRegisterPage.waitForProfessionalDetailsToHide(),
                "Selecting Seeker should hide the Both-specific labels and fields");
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "The shared Seeker registration fields should remain visible");

        softAssert.assertEquals(seekerRegisterPage.getCreateAccountButtonText(),
                testData.getCreateAccountButton(),
                "Create account button label should match the expected value");
        testData.setRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        registerFunctions.createAccountForSeeker(
                testData.getRegisterEmail(),
                testData.getRegisterPassword(),
                testData.getDisplayName(),
                testData.getRegisteringAs(),
                testData.getBornCity(),
                testData.getDetailsBio(),
                testData.getProfileImage()
        );

        softAssert.assertTrue(registerFunctions.acceptAgreement(testData),
                "Seeker agreement should be selected before continuing");
        RegistrationPage emailVerificationPage = new RegistrationPage(driver);
        softAssert.assertEquals(emailVerificationPage.getVerificationButtonText(),
                testData.getVerificationButton(),
                "Email verification button label should match the expected value");
        registerFunctions.verifyEmailAndCode(testData.getVerificationCode());
    }

    // REG-011: Verify the password length and composition rules for a Seeker account.
    @Test(description = "REG-011 - Seeker Password Length and Composition Rules", priority = 11)
    public void validateSeekerPasswordLengthAndCompositionRules() {
        registerFunctions.assertPasswordRuleCases("Seeker", assertionFilePath, "REG-011");
    }

    // REG-012: Verify the same password rules for a Both account.
    @Test(description = "REG-012 - Both Password Length and Composition Rules", priority = 12)
    public void validateBothPasswordLengthAndCompositionRules() {
        registerFunctions.assertPasswordRuleCases("Both", assertionFilePath, "REG-012");
    }

    private boolean assertCatalogUnavailableIfNeeded(RegistrationPage registrationPage) {
        registrationPage.selectRegisteringAs("Both");
        try {
            registrationPage.selectAnyBothSpecialty();
            return false;
        } catch (TimeoutException exception) {
            Assert.assertFalse(registrationPage.hasAvailableBothCategory(),
                    "A category was available, but its sub-category did not load");
            Assert.assertTrue(registrationPage.isRegistrationFormDisplayed(),
                    "The registration form should remain visible when the category catalog is empty");
            Assert.assertFalse(registrationPage.isVerificationStepDisplayed(),
                    "Registration must not proceed without an available category and sub-category");
            return true;
        }
    }
}
