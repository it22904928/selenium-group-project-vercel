package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.RegistrationPage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Combines page actions into reusable registration and Google sign-in test workflows. */
public class RegisterFunctions {
    private final RegistrationPage registrationPage;
    private final WebDriver driver;
    private final String appUrl;

    /** Creates workflows for the current Selenium browser and application URL. */
    public RegisterFunctions(WebDriver driver, String appUrl) {
        this.driver = driver;
        this.registrationPage = new RegistrationPage(driver);
        this.appUrl = appUrl;
    }

    /** Opens the registration route using the application's normal navigation. */
    public void navigateToRegisterPage() {
        new NavigationFunctions(driver).navigateToRegisterPage();
    }

    /** Starts a clean registration browser session before a test. */
    public void resetRegistrationSession() {
        closeExtraWindows();
        driver.get(appUrl);
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.removeItem('authToken');"
                        + "localStorage.removeItem('authRole');"
                        + "window.dispatchEvent(new Event('auth-changed'));"
        );
        driver.navigate().refresh();
    }

    /** Opens the sign-in page where users can choose Google sign-in. */
    public void navigateToGoogleSignIn() {
        new NavigationFunctions(driver).navigateToSignInPage();
    }

    /** Loads the first test-data row for a Google scenario from the shared registration JSON. */
    public TestData getGoogleTestData(String dataFile, String testCaseId) {
        return JsonHandler.getTestDataListById(dataFile, testCaseId).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No Google test data is configured for test case: " + testCaseId));
    }

    /** Gets a Google credential from a JVM property or environment variable, or null when unset. */
    public String resolveGoogleCredential(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Google credential property name must be configured in test data");
        }
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Opens the Google popup, enters credentials, and approves consent when requested. */
    public String startGoogleLogin(String email, String password) {
        String appWindow = registrationPage.openGooglePopupFromSignIn();
        registrationPage.enterCredentials(email, password, appWindow);
        String googleError = registrationPage.getGoogleErrorSummary();
        if (googleError != null) {
            throw new IllegalStateException("Google sign-in failed: " + googleError
                    + " Check the dedicated test account and OAuth authorization.");
        }
        if (registrationPage.isConsentDisplayed()) {
            registrationPage.approveConsent();
        }
        return appWindow;
    }

    /** Opens the Google popup from the sign-in page. */
    public String openGooglePopupFromSignIn() {
        navigateToGoogleSignIn();
        return registrationPage.openGooglePopupFromSignIn();
    }

    /** Closes the Google popup and returns focus to the app window. */
    public void closeGooglePopup(String appWindow) {
        driver.close();
        driver.switchTo().window(appWindow);
    }

    /** Waits for Google authentication to finish and returns focus to the app window. */
    public void finishGoogleFlow(String appWindow) {
        registrationPage.finishGoogleFlow(appWindow);
    }

    /** Returns whether the app shows an authenticated identity. */
    public boolean isGoogleAuthenticated() {
        return registrationPage.isAuthenticatedInAppWindow();
    }

    /** Closes stale popups and returns focus to the app window, or the first available window. */
    private void closeExtraWindows() {
        ArrayList<String> handles = new ArrayList<>(driver.getWindowHandles());
        if (handles.isEmpty()) {
            return;
        }
        String appWindow = handles.getFirst();
        for (String handle : handles) {
            try {
                driver.switchTo().window(handle);
                String currentUrl = driver.getCurrentUrl();
                if (currentUrl != null && currentUrl.startsWith(appUrl)) {
                    appWindow = handle;
                    break;
                }
            } catch (NoSuchWindowException ignored) {
                // A popup may close itself while its saved handle is being checked.
            }
        }
        for (String handle : handles) {
            if (!handle.equals(appWindow) && driver.getWindowHandles().contains(handle)) {
                driver.switchTo().window(handle);
                driver.close();
            }
        }
        if (driver.getWindowHandles().contains(appWindow)) {
            driver.switchTo().window(appWindow);
        }
    }

    /** Runs configured password cases and checks input visibility and validation results. */
    public void assertPasswordRuleCases(String accountType, String dataFile, String testCaseId) {
        if (!"Seeker".equalsIgnoreCase(accountType) && !"Both".equalsIgnoreCase(accountType)) {
            throw new IllegalArgumentException("Unsupported registration account type: " + accountType);
        }
        List<TestData> testCases = JsonHandler.getTestDataListById(dataFile, testCaseId);
        if (testCases.isEmpty()) {
            throw new IllegalArgumentException("Password rule test cases must be configured for " + testCaseId);
        }

        for (int index = 0; index < testCases.size(); index++) {
            TestData testCase = testCases.get(index);
            if (testCase.getRegisterPassword() == null || testCase.getPasswordTestDescription() == null) {
                throw new IllegalArgumentException("Password and its description must be configured for case "
                        + index);
            }
            // Start a fresh form directly so a prior valid case's agreement modal cannot block the nav link.
            driver.get(URI.create(appUrl).resolve("register").toString());
            registrationPage.selectRegisteringAs(accountType);
            registrationPage.typeRegisterPassword(testCase.getRegisterPassword());
            require(registrationPage.isRegisterPasswordDisplayed(),
                    accountType + " password field should remain visible while entering "
                            + testCase.getPasswordTestDescription());
            require(registrationPage.hasRegisterPasswordValue(testCase.getRegisterPassword()),
                    accountType + " password field should contain the complete entered value for "
                            + testCase.getPasswordTestDescription());

            // These cases test password rules only; the invalid-domain address cannot be a real account.
            String email = generateEmailWithTimestamp()
                    .replace("@gmail.com", "-" + accountType.toLowerCase() + "-" + index + "@example.invalid");
            if ("Seeker".equalsIgnoreCase(accountType)) {
                createAccountForSeeker(
                        email, testCase.getRegisterPassword(), "Password Test", "Seeker", "Colombo",
                        "Password validation test");
            } else {
                registrationPage.typeBothRegisterEmail(email);
                registrationPage.typeBothDisplayName("Password Test");
                registrationPage.selectRegisteringAs("Both");
                registrationPage.submitRegistrationForClientValidation();
            }

            require(registrationPage.waitForRegistrationOutcome(),
                    accountType + " registration should return a result for "
                            + testCase.getPasswordTestDescription());
            if (testCase.isPasswordExpectedValid()) {
                if ("Both".equalsIgnoreCase(accountType)) {
                    String errorMessage = registrationPage.waitForRegistrationError();
                    require(errorMessage.toLowerCase().contains("specialt"),
                            "Both should pass password validation before the missing-specialty check for "
                                    + testCase.getPasswordTestDescription() + "; found: " + errorMessage);
                } else {
                    require(!registrationPage.isRegistrationErrorDisplayed(),
                            accountType + " should accept a password " + testCase.getPasswordTestDescription());
                    require(registrationPage.isRegistrationAgreementDisplayed(),
                            accountType + " should continue to the agreement step for a password "
                                    + testCase.getPasswordTestDescription());
                }
            } else {
                require(registrationPage.isRegistrationErrorDisplayed(),
                        accountType + " should reject a password " + testCase.getPasswordTestDescription());
                String errorMessage = registrationPage.waitForRegistrationError();
                String expectedMessage = testCase.getPasswordExpectedMessage();
                if (expectedMessage == null || expectedMessage.isBlank()) {
                    throw new IllegalArgumentException("Expected validation message must be configured for "
                            + testCase.getPasswordTestDescription());
                }
                require(errorMessage.contains(expectedMessage),
                        accountType + " should show the configured password requirement message for "
                                + testCase.getPasswordTestDescription() + "; found: " + errorMessage);
                require(registrationPage.isRegistrationFormDisplayed(),
                        accountType + " should remain on the form after rejecting "
                                + testCase.getPasswordTestDescription());
            }
            require(!registrationPage.isVerificationStepDisplayed(),
                    accountType + " password validation must not proceed to email verification for "
                            + testCase.getPasswordTestDescription());
        }
    }

    /** Fails a password test with a readable message when a check is false. */
    private void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Fills and submits a Seeker form without an optional profile picture. */
    public void createAccountForSeeker(String registerEmail,
                                       String registerPassword,
                                       String displayName,
                                       String registeringAs,
                                       String bornCity,
                                       String detailsBio) {
        createAccountForSeeker(registerEmail, registerPassword, displayName, registeringAs, bornCity, detailsBio, null);
    }

    /** Fills and submits the Seeker form; blank credentials stay empty and the profile image is optional. */
    public void createAccountForSeeker(String registerEmail,
                                       String registerPassword,
                                       String displayName,
                                       String registeringAs,
                                       String bornCity,
                                       String detailsBio,
                                       String profileImage) {
        if (registerEmail != null && !registerEmail.isBlank()) {
            registrationPage.typeRegisterEmail(registerEmail);
        }
        if (registerPassword != null && !registerPassword.isBlank()) {
            registrationPage.typeRegisterPassword(registerPassword);
        }

        registrationPage.typeDisplayName(displayName);
        registrationPage.selectRegisteringAs(registeringAs);
        registrationPage.typeBornCity(bornCity);
        registrationPage.typeDetailsBio(detailsBio);

        if (profileImage != null && !profileImage.isBlank()) {
            registrationPage.chooseProfilePicture(profileImage);
        }
        registrationPage.clickCreateAccountButton();
    }

    /** Selects required agreements and continues only when the test data requests it. */
    public boolean acceptAgreement(TestData testData) {
        registrationPage.waitForAgreementPopup();
        boolean bothRole = "both".equalsIgnoreCase(testData.getBothRole());

        if (testData.isSelectTermsCheckbox() && !registrationPage.isAgreementSelected()) {
            registrationPage.selectAgreementCheckbox();
        }

        if (bothRole && testData.isSelectTermsCheckbox()
                && !registrationPage.isProfessionalAgreementSelected()) {
            registrationPage.selectProfessionalAgreementCheckbox();
        }

        boolean agreementSelected = registrationPage.isAgreementSelected()
                && (!bothRole || registrationPage.isProfessionalAgreementSelected());
        if (testData.isClickAgreeButton()) {
            if (!agreementSelected) {
                throw new IllegalStateException(
                        "Cannot continue without selecting all required registration agreements");
            }
            registrationPage.clickAgreementButton();
        }

        return agreementSelected;
    }

    /** Enters and submits the one-time email verification code. */
    public void verifyEmailAndCode(String verifyCode) {
        registrationPage.typeVerificationCode(verifyCode);
        registrationPage.clickOnVerificationButton();
    }

    /** Fills and submits a Both form without an optional profile picture. */
    public void createAccountForBoth(String bothRegisterEmail,
                                     String bothRegisterPassword,
                                     String bothDisplayName,
                                     String bothRole,
                                     String bothSpecialCategory,
                                     String bothSubCategory,
                                     String bothExperiencedYears,
                                     String bothHourlyRate,
                                     String bothPrimaryWorkArea,
                                     String bothPreferredAreas,
                                     String bothRateCurrency,
                                     String bothServiceRadius,
                                     boolean bothServiceLocationPin,
                                     boolean bothUseMyLocation,
                                     boolean bothClearPin,
                                     String bothCity,
                                     String bothBio) {
        createAccountForBoth(
                bothRegisterEmail,
                bothRegisterPassword,
                bothDisplayName,
                bothRole,
                bothSpecialCategory,
                bothSubCategory,
                bothExperiencedYears,
                bothHourlyRate,
                bothPrimaryWorkArea,
                bothPreferredAreas,
                bothRateCurrency,
                bothServiceRadius,
                bothServiceLocationPin,
                bothUseMyLocation,
                bothClearPin,
                bothCity,
                bothBio,
                null
        );
    }

    /** Fills and submits the Both form; blank credentials stay empty and the profile image is optional. */
    public void createAccountForBoth(String bothRegisterEmail,
                                     String bothRegisterPassword,
                                     String bothDisplayName,
                                     String bothRole,
                                     String bothSpecialCategory,
                                     String bothSubCategory,
                                     String bothExperiencedYears,
                                     String bothHourlyRate,
                                     String bothPrimaryWorkArea,
                                     String bothPreferredAreas,
                                     String bothRateCurrency,
                                     String bothServiceRadius,
                                     boolean bothServiceLocationPin,
                                     boolean bothUseMyLocation,
                                     boolean bothClearPin,
                                     String bothCity,
                                     String bothBio,
                                     String profileImage) {
        if (bothRegisterEmail != null && !bothRegisterEmail.isBlank()) {
            registrationPage.typeBothRegisterEmail(bothRegisterEmail);
        }
        if (bothRegisterPassword != null && !bothRegisterPassword.isBlank()) {
            registrationPage.typeBothRegisterPassword(bothRegisterPassword);
        }

        registrationPage.typeBothDisplayName(bothDisplayName);
        registrationPage.selectRegisteringAs(bothRole);
        boolean categoryNotConfigured = bothSpecialCategory == null || bothSpecialCategory.isBlank();
        boolean subcategoryNotConfigured = bothSubCategory == null || bothSubCategory.isBlank();
        if (categoryNotConfigured && subcategoryNotConfigured) {
            registrationPage.selectAnyBothSpecialty();
        } else if (!categoryNotConfigured && !subcategoryNotConfigured) {
            registrationPage.selectBothSpecialCategory(bothSpecialCategory);
            registrationPage.selectBothSubCategory(bothSubCategory);
        } else {
            throw new IllegalArgumentException("Both category and subcategory must be provided together");
        }
        registrationPage.typeBothExperience(bothExperiencedYears);
        registrationPage.typeBothHourlyRate(bothHourlyRate);

        registrationPage.typeBothPrimaryWorkArea(bothPrimaryWorkArea);
        registrationPage.typeBothPreferredArea(bothPreferredAreas);
        registrationPage.selectBothRateCurrency(bothRateCurrency);
        registrationPage.typeBothServiceRadius(bothServiceRadius);

        // Location controls run only when the scenario requests them.
        if (bothUseMyLocation) {
            registrationPage.clickBothUseMyLocation();
        }
        if (bothClearPin) {
            registrationPage.clickBothClearPin();
        }
        if (bothServiceLocationPin) {
            registrationPage.clickBothServiceLocationPin();
        }

        registrationPage.typeBothCity(bothCity);
        registrationPage.typeBothBio(bothBio);
        if (profileImage != null && !profileImage.isBlank()) {
            registrationPage.chooseProfilePicture(profileImage);
        }

        registrationPage.clickBothCreateAccountButton();
    }

    /** Creates a timestamped email address for a registration test run. */
    public static String generateEmailWithTimestamp() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        return "user" + timestamp + "@gmail.com";
    }
}
