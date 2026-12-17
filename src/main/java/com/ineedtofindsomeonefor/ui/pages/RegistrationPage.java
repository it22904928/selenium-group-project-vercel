package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Page actions for registration forms, agreements, verification, profile images, and Google sign-in.
 */
public class RegistrationPage extends BasePage {
    // Keep waits bounded while allowing extra time for Google's external sign-in and image cropping.
    private static final Duration REGISTRATION_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration GOOGLE_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration CROP_TIMEOUT = Duration.ofMinutes(5);

    // Shared registration fields and role selector used by both Seeker and Both account forms.
    private final By registerEmail = By.xpath("//label[text()=\"Email\"]/following-sibling::input");
    private final By registerPassword = By.xpath("//label[text()=\"Password\"]/following-sibling::input");
    private final By displayName = By.xpath("//label[text()=\"Display name\"]/following-sibling::input");
    private final By seekerRadioButton = By.xpath("//input[@value=\"seeker\"]");
    private final By bothRole = By.xpath("//input[@value=\"both\"]");
    private final By bornCity = By.xpath("//label[text()=\"City\"]/following-sibling::input");
    private final By bornCountry = By.xpath("//label[text()=\"Country\"]/following-sibling::input");
    private final By detailsBio = By.xpath("//label[text()=\"Bio\"]/following-sibling::textarea");
    private final By createAccountButton = By.xpath("//button[text()=\"Create account\"]");

    // Fields shown only when the user registers with the Both role.
    private final By bothSpecialCategory = By.xpath("//label[text()=\"Category\"]/following-sibling::select");
    private final By bothSubCategory = By.xpath("//label[text()=\"Sub-category\"]/following-sibling::select");
    private final By bothExperiencedYears =
            By.xpath("//label[text()=\"Experience (years)\"]/following-sibling::input");
    private final By bothHourlyRate = By.xpath("//label[text()=\"Hourly rate\"]/following-sibling::input");
    private final By bothPrimaryWorkArea = By.xpath("//input[@placeholder=\"e.g., Colombo 05\"]");
    private final By bothPreferredArea =
            By.xpath("//input[@placeholder=\"e.g., Nugegoda, Rajagiriya, Battaramulla\"]");
    private final By bothRateCurrency = By.xpath("//label[text()=\"Rate currency\"]/following-sibling::select");
    private final By bothServiceRadius = By.xpath("//label[text()=\"Service radius (km)\"]/following-sibling::input");
    private final By bothServiceLocationPin =
            By.xpath("//label[text()=\"Service location pin\"]/following-sibling::div");
    private final By bothUseMyLocation = By.xpath("//button[text()=\"Use my location\"]");
    private final By bothClearPin = By.xpath("//button[text()=\"Clear pin\"]");

    // Controls for the verification-code step and the terms agreement dialog.
    private final By verificationEmail = By.xpath("//label[text()=\"Email\"]/following-sibling::input");
    private final By verificationCode = By.xpath("//label[text()=\"6-digit code\"]/following-sibling::input");
    private final By verificationButton = By.xpath("//button[text()=\"Verify and continue\"]");
    private final By registrationError = By.xpath(
            "//*[contains(@class,'error-text') or (contains(@class,'muted') and contains(@style,'crimson'))]");
    private final By agreementCheckbox = By.name("seeker_terms");
    private final By professionalAgreementCheckbox = By.name("professional_terms");
    private final By agreementContinueButton = By.xpath("//button[text()='I agree and continue']");

    private final By[] professionalFieldLabels = {
            By.xpath("//label[normalize-space()='Category']"),
            By.xpath("//label[normalize-space()='Sub-category']"),
            By.xpath("//label[normalize-space()='Experience (years)']"),
            By.xpath("//label[normalize-space()='Hourly rate']"),
            By.xpath("//label[normalize-space()='Rate currency']"),
            By.xpath("//label[normalize-space()='Service radius (km)']"),
            By.xpath("//label[normalize-space()='Service location pin']")
    };
    private final By[] professionalFields = {
            bothSpecialCategory, bothSubCategory, bothExperiencedYears, bothHourlyRate, bothPrimaryWorkArea,
            bothPreferredArea, bothRateCurrency, bothServiceRadius, bothServiceLocationPin
    };

    // File upload and image-crop dialog controls for an optional registration profile picture.
    private final By profilePictureInput = By.xpath("//input[@type=\"file\"]");
    private final By cropImage = By.xpath(
            "//div[contains(@class,'crop-modal')]//img[contains(@class,'reactEasyCrop_Image')]");
    private final By cropSelection =
            By.xpath("//div[contains(@class,'crop-modal')]//div[@data-testid='cropper']");
    private final By confirmCrop =
            By.xpath("//div[contains(@class,'crop-modal')]//button[normalize-space()='Use this crop']");
    private final By cropBackdrop = By.xpath(
            "//div[@class='modal-backdrop'][div[contains(@class,'crop-modal')]]");
    private final By profilePictureError =
            By.xpath("//div[contains(@class,'crop-modal')]//div[contains(@style,'crimson')]");

    // Google Identity Services button, OAuth dialog steps, and the signed-in identity in the app.
    private final By googleSignInButtonFrame = By.cssSelector(".google-auth-wrap iframe");
    private final By googleSignInButton = By.cssSelector("[role='button']");
    private final By createAccountLink = By.xpath(
            "//a[@href='/register' or normalize-space()='Create account' "
                    + "or normalize-space()='Create Account']"
                    + " | //button[normalize-space()='Create account' or normalize-space()='Create Account']");
    private final By googleEmail = By.cssSelector("input[type='email'], input#identifierId");
    private final By googlePassword = By.cssSelector("input[type='password']");
    private final By googleAccountCards = By.cssSelector("[data-email]");
    private final By useAnotherGoogleAccount = By.xpath(
            "//*[self::button or self::div][contains(normalize-space(.), 'Use another account')]");
    private final By googleNext = By.id("identifierNext");
    private final By googlePasswordNext = By.id("passwordNext");
    private final By googleConsent = By.id("submit_approve_access");
    private final By googleCancel = By.xpath(
            "//button[@id='cancel' or @name='cancel' or normalize-space()='Cancel' "
                    + "or normalize-space()='Deny' or normalize-space()='No thanks']");
    private final By appIdentity = By.cssSelector(".user-identity");

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    /** Enters the shared email value on the registration form. */
    public void typeRegisterEmail(String value) {
        selenium.type(registerEmail, value);
    }

    /** Enters the shared password value on the registration form. */
    public void typeRegisterPassword(String value) {
        selenium.type(registerPassword, value);
    }

    /** Checks that the password input is visible while the user is entering a password. */
    public boolean isRegisterPasswordDisplayed() {
        return selenium.isDisplayed(registerPassword);
    }

    /** Checks the current input value without exposing it in test output. */
    public boolean hasRegisterPasswordValue(String expectedValue) {
        return expectedValue.equals(selenium.getValue(registerPassword));
    }

    /** Enters the account's display name. */
    public void typeDisplayName(String value) {
        selenium.type(displayName, value);
    }

    /** Compatibility alias for entering the Both registration email. */
    public void typeBothRegisterEmail(String value) {
        typeRegisterEmail(value);
    }

    /** Compatibility alias for entering the Both registration password. */
    public void typeBothRegisterPassword(String value) {
        typeRegisterPassword(value);
    }

    /** Compatibility alias for entering the Both account display name. */
    public void typeBothDisplayName(String value) {
        typeDisplayName(value);
    }

    /** Selects a supported registration role; rejects unknown values rather than choosing a default. */
    public void selectRegisteringAs(String role) {
        if ("seeker".equalsIgnoreCase(role)) {
            selenium.click(seekerRadioButton);
        } else if ("both".equalsIgnoreCase(role)) {
            selenium.click(bothRole);
        } else {
            throw new IllegalArgumentException("Unsupported registering type: " + role);
        }
    }

    /** Returns whether the Seeker role option is selected. */
    public boolean isSeekerRoleSelected() {
        return selenium.isSelected(seekerRadioButton);
    }

    /** Returns whether the Both role option is selected. */
    public boolean isBothRoleSelected() {
        return selenium.isSelected(bothRole);
    }

    /** Enters the user's city. */
    public void typeBornCity(String value) {
        selenium.type(bornCity, value);
    }

    /** Replaces the country value to avoid appending to any pre-filled content. */
    public void typeBornCountry(String value) {
        selenium.clear(bornCountry);
        selenium.type(bornCountry, value);
    }

    /** Enters the user's biography. */
    public void typeDetailsBio(String value) {
        selenium.type(detailsBio, value);
    }

    /** Compatibility alias for entering the Both account's city. */
    public void typeBothCity(String value) {
        typeBornCity(value);
    }

    /** Compatibility alias for entering the Both account's country. */
    public void typeBothCountry(String value) {
        typeBornCountry(value);
    }

    /** Compatibility alias for entering the Both account's biography. */
    public void typeBothBio(String value) {
        typeDetailsBio(value);
    }

    /**
     * Uploads a profile image, waits for the cropper to load, confirms its default crop, and
     * reports missing, unreadable, or rejected image files as explicit failures.
     */
    public void chooseProfilePicture(String imagePath) {
        Path image = Path.of(imagePath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(image)) {
            throw new IllegalArgumentException("Registration profile image not found: " + image);
        }

        selenium.waitUntilPresent(profilePictureInput).sendKeys(image.toString());
        WebDriverWait cropWait = new WebDriverWait(driver, CROP_TIMEOUT);
        WebElement selectedImage = selenium.waitUntilPresent(cropImage, CROP_TIMEOUT);
        cropWait.withMessage("The selected registration profile image did not finish loading")
                .until(ignored -> "true".equals(selectedImage.getDomProperty("complete")));
        if (Integer.parseInt(selectedImage.getDomProperty("naturalWidth")) == 0) {
            throw new IllegalArgumentException("Selected registration profile file is not a readable image: " + image);
        }

        cropWait.withMessage("The registration image cropper did not initialize")
                .until(ExpectedConditions.visibilityOfElementLocated(cropSelection));
        // Wait for two animation frames so the cropper has rendered before confirming the crop.
        ((JavascriptExecutor) driver).executeAsyncScript(
                "const done = arguments[arguments.length - 1];"
                        + "requestAnimationFrame(() => requestAnimationFrame(() => done(true)));");
        selenium.waitUntilClickable(confirmCrop, CROP_TIMEOUT).click();
        cropWait.withMessage("The registration profile image crop did not finish")
                .until(ExpectedConditions.or(
                        ExpectedConditions.invisibilityOfElementLocated(cropBackdrop),
                        ExpectedConditions.visibilityOfElementLocated(profilePictureError)));
        List<WebElement> errors = driver.findElements(profilePictureError);
        if (!errors.isEmpty() && errors.get(0).isDisplayed()) {
            throw new IllegalStateException("Registration profile image upload failed: "
                    + errors.get(0).getText().trim());
        }
    }

    /** Submits the registration form. */
    public void clickCreateAccountButton() {
        selenium.click(createAccountButton);
    }

    /** Dispatches the form event directly to isolate application validation from required-field checks. */
    public void submitRegistrationForClientValidation() {
        selenium.executeScript(
                "arguments[0].closest('form').dispatchEvent(new Event('submit', "
                        + "{bubbles: true, cancelable: true}));",
                selenium.findElement(createAccountButton));
    }

    /** Compatibility alias for submitting the Both registration form. */
    public void clickBothCreateAccountButton() {
        clickCreateAccountButton();
    }

    /** Returns the visible label of the registration submit button. */
    public String getCreateAccountButtonText() {
        return selenium.getText(createAccountButton);
    }

    /** Compatibility alias for reading the Both form's submit button label. */
    public String getBothCreateAccountButtonText() {
        return getCreateAccountButtonText();
    }

    /** Waits for and returns the browser's required-email validation message. */
    public String waitForEmailValidationMessage() {
        return waitForFieldValidationMessage(registerEmail);
    }

    /** Waits for and returns the browser's required-password validation message. */
    public String waitForPasswordValidationMessage() {
        return waitForFieldValidationMessage(registerPassword);
    }

    private String waitForFieldValidationMessage(By field) {
        selenium.waitUntilPresent(field);
        String message = (String) selenium.executeScript(
                "return arguments[0].validationMessage;", selenium.findElement(field));
        if (message == null || message.isBlank()) {
            throw new IllegalStateException("The browser did not provide a validation message for " + field);
        }
        return message;
    }

    /** Checks that the key controls of the registration form are visible. */
    public boolean isRegistrationFormDisplayed() {
        return selenium.isDisplayed(registerEmail)
                && selenium.isDisplayed(registerPassword)
                && selenium.isDisplayed(createAccountButton);
    }

    /** Waits for and returns the registration error text. */
    public String waitForRegistrationError() {
        return selenium.getText(registrationError);
    }

    /** Checks whether a registration error is currently visible. */
    public boolean isRegistrationErrorDisplayed() {
        return selenium.isDisplayed(registrationError);
    }

    /** Waits until registration reaches verification, an error, or the agreement step. */
    public boolean waitForRegistrationOutcome() {
        return new WebDriverWait(driver, REGISTRATION_TIMEOUT).until(ignored ->
                selenium.isDisplayed(verificationCode)
                        || selenium.isDisplayed(registrationError)
                        || selenium.isDisplayed(agreementContinueButton));
    }

    /** Checks whether the verification-code step is visible. */
    public boolean isVerificationStepDisplayed() {
        return selenium.isDisplayed(verificationCode);
    }

    /** Checks whether the terms agreement step is visible. */
    public boolean isRegistrationAgreementDisplayed() {
        return selenium.isDisplayed(agreementContinueButton);
    }

    /** Checks that every professional-only field label is visible. */
    public boolean areProfessionalFieldLabelsDisplayed() {
        return java.util.Arrays.stream(professionalFieldLabels).allMatch(selenium::isDisplayed);
    }

    /** Checks that every professional-only form control is visible. */
    public boolean areProfessionalFieldsDisplayed() {
        return java.util.Arrays.stream(professionalFields).allMatch(selenium::isDisplayed);
    }

    /** Checks whether the category selector contains a selectable category. */
    public boolean hasAvailableBothCategory() {
        return new Select(driver.findElement(bothSpecialCategory)).getOptions().stream()
                .anyMatch(option -> option.isEnabled()
                        && option.getAttribute("value") != null
                        && !option.getAttribute("value").isBlank());
    }

    /** Waits until role changes have hidden all professional-only controls and labels. */
    public boolean waitForProfessionalDetailsToHide() {
        return new WebDriverWait(driver, REGISTRATION_TIMEOUT).until(ignored ->
                java.util.Arrays.stream(professionalFieldLabels).noneMatch(selenium::isDisplayed)
                        && java.util.Arrays.stream(professionalFields).noneMatch(selenium::isDisplayed));
    }

    /** Selects the requested category for a Both account. */
    public void selectBothSpecialCategory(String value) {
        selenium.selectByVisibleTextWhenAvailable(bothSpecialCategory, value);
    }

    /** Selects the requested sub-category for a Both account. */
    public void selectBothSubCategory(String value) {
        selenium.selectByVisibleTextWhenAvailable(bothSubCategory, value);
    }

    /** Selects the first available category and its first available subcategory from the form. */
    public void selectAnyBothSpecialty() {
        selectFirstAvailableOption(bothSpecialCategory);
        new WebDriverWait(driver, REGISTRATION_TIMEOUT)
                .until(ignored -> selectFirstAvailableOptionIfPresent(bothSubCategory));
    }

    private void selectFirstAvailableOption(By dropdownLocator) {
        new WebDriverWait(driver, REGISTRATION_TIMEOUT)
                .until(ignored -> selectFirstAvailableOptionIfPresent(dropdownLocator));
    }

    private boolean selectFirstAvailableOptionIfPresent(By dropdownLocator) {
        try {
            Select dropdown = new Select(driver.findElement(dropdownLocator));
            for (WebElement option : dropdown.getOptions()) {
                String value = option.getAttribute("value");
                if (option.isEnabled() && value != null && !value.isBlank()) {
                    dropdown.selectByValue(value);
                    return true;
                }
            }
            return false;
        } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
            return false;
        }
    }

    /** Enters the number of years of professional experience. */
    public void typeBothExperience(String value) {
        selenium.type(bothExperiencedYears, value);
    }

    /** Enters the professional's hourly rate. */
    public void typeBothHourlyRate(String value) {
        selenium.type(bothHourlyRate, value);
    }

    /** Enters the primary area where the professional provides services. */
    public void typeBothPrimaryWorkArea(String value) {
        selenium.type(bothPrimaryWorkArea, value);
    }

    /** Enters additional preferred service areas. */
    public void typeBothPreferredArea(String value) {
        selenium.type(bothPreferredArea, value);
    }

    /** Selects the currency used for the hourly rate. */
    public void selectBothRateCurrency(String value) {
        selenium.selectByVisibleText(bothRateCurrency, value);
    }

    /** Enters the maximum service distance in kilometres. */
    public void typeBothServiceRadius(String value) {
        selenium.type(bothServiceRadius, value);
    }

    /** Opens the map control for choosing a service location. */
    public void clickBothServiceLocationPin() {
        selenium.click(bothServiceLocationPin);
    }

    /** Asks the page to use the browser's current location for the service pin. */
    public void clickBothUseMyLocation() {
        selenium.click(bothUseMyLocation);
    }

    /** Clears the currently selected service-location pin. */
    public void clickBothClearPin() {
        selenium.click(bothClearPin);
    }

    /** Waits for the registration terms dialog to appear. */
    public void waitForAgreementPopup() {
        selenium.waitUntilVisible(agreementContinueButton);
    }

    /** Selects the Seeker terms checkbox. */
    public void selectAgreementCheckbox() {
        selenium.click(agreementCheckbox);
    }

    /** Returns whether the Seeker terms checkbox is selected. */
    public boolean isAgreementSelected() {
        return selenium.isSelected(agreementCheckbox);
    }

    /** Selects the professional terms checkbox shown for Both accounts. */
    public void selectProfessionalAgreementCheckbox() {
        selenium.click(professionalAgreementCheckbox);
    }

    /** Returns whether the professional terms checkbox is selected. */
    public boolean isProfessionalAgreementSelected() {
        return selenium.isSelected(professionalAgreementCheckbox);
    }

    /** Confirms the selected terms and continues registration. */
    public void clickAgreementButton() {
        selenium.click(agreementContinueButton);
    }

    /** Replaces the email in the verification step. */
    public void typeVerificationEmail(String value) {
        selenium.clear(verificationEmail);
        selenium.type(verificationEmail, value);
    }

    /** Enters the one-time verification code. */
    public void typeVerificationCode(String value) {
        selenium.type(verificationCode, value);
    }

    /** Submits the verification code. */
    public void clickOnVerificationButton() {
        selenium.click(verificationButton);
    }

    /** Returns the current label of the verification submit button. */
    public String getVerificationButtonText() {
        return selenium.getText(verificationButton);
    }

    /**
     * Follows Sign in → Create Account → Continue with Google and returns the app window.
     */
    public String openGooglePopupFromSignIn() {
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.contains("/signin")) {
            selenium.waitUntilClickable(createAccountLink).click();
            new WebDriverWait(driver, GOOGLE_TIMEOUT).until(currentDriver ->
                    currentDriver.getCurrentUrl() != null
                            && currentDriver.getCurrentUrl().contains("/register"));
        } else if (currentUrl == null || !currentUrl.contains("/register")) {
            throw new IllegalStateException(
                    "Google sign-in flow must start on the sign-in or registration page; current URL: " + currentUrl);
        }
        return openGooglePopup();
    }

    /**
     * Clicks the Google Identity Services button inside its iframe, waits for the OAuth window,
     * switches to it, and returns the original application window handle.
     */
    public String openGooglePopup() {
        String appWindow = driver.getWindowHandle();
        Set<String> windowsBeforeClick = driver.getWindowHandles();
        try {
            // GIS renders its sign-in button inside an iframe and may recreate it while loading.
            new WebDriverWait(driver, GOOGLE_TIMEOUT).until(currentDriver -> {
                try {
                    WebElement frame = currentDriver.findElement(googleSignInButtonFrame);
                    currentDriver.switchTo().frame(frame);
                    WebElement button = currentDriver.findElement(googleSignInButton);
                    if (!button.isDisplayed() || !button.isEnabled()) {
                        currentDriver.switchTo().defaultContent();
                        return false;
                    }
                    button.click();
                    currentDriver.switchTo().defaultContent();
                    return true;
                } catch (org.openqa.selenium.NoSuchElementException
                         | org.openqa.selenium.StaleElementReferenceException ignored) {
                    currentDriver.switchTo().defaultContent();
                    return currentDriver.getWindowHandles().size() > windowsBeforeClick.size();
                }
            });
        } catch (org.openqa.selenium.TimeoutException exception) {
            List<String> visibleActions = driver.findElements(By.xpath("//button | //a | //*[@role='button']"))
                    .stream().filter(WebElement::isDisplayed)
                    .map(element -> element.getText() + " [" + element.getAttribute("aria-label") + "]")
                    .toList();
            throw new IllegalStateException("Google sign-in control was not found. Visible actions: "
                    + visibleActions, exception);
        }

        new WebDriverWait(driver, GOOGLE_TIMEOUT).until(currentDriver -> {
            String currentUrl = currentDriver.getCurrentUrl();
            return currentDriver.getWindowHandles().size() > windowsBeforeClick.size()
                    || (currentUrl != null && currentUrl.contains("accounts.google.com"));
        });
        String googleWindow = driver.getWindowHandles().stream()
                .filter(handle -> !windowsBeforeClick.contains(handle))
                .findFirst().orElse(appWindow);
        driver.switchTo().window(googleWindow);
        return appWindow;
    }

    /**
     * Completes whichever Google credential steps are currently required. A previously selected
     * account, a consent page, an OAuth error, or closure of the popup are all valid stopping states.
     */
    public void enterCredentials(String email, String password, String appWindow) {
        WebDriverWait googleWait = new WebDriverWait(driver, GOOGLE_TIMEOUT);
        googleWait.until(currentDriver ->
                isVisible(googleEmail) || isVisible(googlePassword) || isVisible(googleAccountCards)
                        || isVisible(useAnotherGoogleAccount) || isConsentDisplayed() || isGoogleErrorDisplayed()
                        || currentDriver.getWindowHandles().size() == 1 || isAuthenticatedInAppWindow(appWindow));
        // Use the requested account when Google offers remembered accounts in the popup.
        selectGoogleAccountIfAvailable(email);
        if (!isVisible(googleEmail) && isVisible(useAnotherGoogleAccount)) {
            selenium.waitUntilClickable(useAnotherGoogleAccount).click();
        }
        if (isVisible(googleEmail)) {
            WebElement emailField = googleWait.until(ExpectedConditions.visibilityOfElementLocated(googleEmail));
            emailField.clear();
            emailField.sendKeys(email);
            selenium.waitUntilClickable(googleNext).click();
            googleWait.until(currentDriver ->
                    isVisible(googlePassword) || isConsentDisplayed() || isGoogleErrorDisplayed()
                            || currentDriver.getWindowHandles().size() == 1 || isAuthenticatedInAppWindow(appWindow));
        }
        if (!isConsentDisplayed() && !isGoogleErrorDisplayed() && isVisible(googlePassword)) {
            googleWait.until(ExpectedConditions.visibilityOfElementLocated(googlePassword)).sendKeys(password);
            selenium.waitUntilClickable(googlePasswordNext).click();
        }
        waitForGoogleStepOrCompletion(googleWait, appWindow);
    }

    /** Approves the requested OAuth permissions when the consent page is displayed. */
    public void approveConsent() {
        selenium.waitUntilClickable(googleConsent).click();
    }

    /** Cancels or denies the current Google consent prompt. */
    public void cancelConsent() {
        selenium.waitUntilClickable(googleCancel).click();
    }

    /** Waits until Google's popup is closed, then restores focus to the application window. */
    public void returnToAppAfterPopupCloses(String appWindow) {
        new WebDriverWait(driver, GOOGLE_TIMEOUT)
                .until(currentDriver -> currentDriver.getWindowHandles().size() == 1);
        driver.switchTo().window(appWindow);
    }

    /** Waits for sign-in completion, closes any remaining OAuth windows, and restores the app window. */
    public void finishGoogleFlow(String appWindow) {
        new WebDriverWait(driver, GOOGLE_TIMEOUT).until(currentDriver ->
                currentDriver.getWindowHandles().size() == 1 || isAuthenticatedInAppWindow(appWindow));
        for (String window : driver.getWindowHandles()) {
            if (!window.equals(appWindow)) {
                driver.switchTo().window(window);
                driver.close();
            }
        }
        driver.switchTo().window(appWindow);
    }

    /** Checks whether the application displays its signed-in user identity. */
    public boolean isAuthenticatedInAppWindow() {
        return driver.findElements(appIdentity).stream().anyMatch(WebElement::isDisplayed);
    }

    /** Returns the identity shown by the application after Google authentication. */
    public String getAuthenticatedIdentity() {
        return selenium.getText(appIdentity);
    }

    /** Checks whether Google's OAuth consent action is available. */
    public boolean isConsentDisplayed() {
        return isVisible(googleConsent);
    }

    /** Checks whether a recognized Google sign-in or OAuth error is present. */
    public boolean isGoogleErrorDisplayed() {
        return getGoogleErrorSummary() != null;
    }

    /**
     * Converts common Google authentication failures into actionable test diagnostics,
     * or returns {@code null} when the page does not show a recognized failure.
     */
    public String getGoogleErrorSummary() {
        try {
            String pageText = driver.findElement(By.tagName("body")).getText().toLowerCase();
            if (pageText.contains("wrong password")) {
                return "Google rejected the password. Verify the dedicated test account credentials.";
            }
            if (pageText.contains("couldn't find your google account")
                    || pageText.contains("couldn’t find your google account")) {
                return "Google could not find the configured account. Verify the test account email.";
            }
            if (pageText.contains("couldn't sign you in") || pageText.contains("couldn’t sign you in")) {
                return "Google rejected this sign-in. Verify the test account credentials and account access "
                        + "for the OAuth app; complete any required verification manually.";
            }
            if (pageText.contains("access_denied")) {
                return "Google denied OAuth access. Verify consent and the OAuth app's authorized test users.";
            }
            if (pageText.contains("something went wrong")) {
                return "Google reported a sign-in error. Verify the test account and OAuth configuration.";
            }
            return null;
        } catch (org.openqa.selenium.NoSuchWindowException ignored) {
            return null;
        }
    }

    /**
     * Checks visibility without failing when the OAuth window closes or an element becomes stale
     * during Google's dynamic page updates.
     */
    private boolean isVisible(By locator) {
        try {
            return driver.findElements(locator).stream().anyMatch(element -> {
                try {
                    return element.isDisplayed();
                } catch (org.openqa.selenium.StaleElementReferenceException ignored) {
                    return false;
                }
            });
        } catch (org.openqa.selenium.NoSuchWindowException ignored) {
            return false;
        }
    }

    /**
     * Checks authentication in the original app window without leaving the browser focused on a
     * different window than the one active before the check.
     */
    private boolean isAuthenticatedInAppWindow(String appWindow) {
        if (!driver.getWindowHandles().contains(appWindow)) {
            return false;
        }
        String currentWindow = driver.getWindowHandle();
        try {
            driver.switchTo().window(appWindow);
            return isAuthenticatedInAppWindow();
        } finally {
            if (driver.getWindowHandles().contains(currentWindow)) {
                driver.switchTo().window(currentWindow);
            }
        }
    }

    /** Selects a remembered Google account if its email exactly matches the requested account. */
    private void selectGoogleAccountIfAvailable(String email) {
        for (WebElement accountCard : driver.findElements(googleAccountCards)) {
            if (email.equalsIgnoreCase(accountCard.getAttribute("data-email"))) {
                accountCard.click();
                return;
            }
        }
    }

    /** Waits for a consent page, a recognized error, popup closure, or successful app authentication. */
    private void waitForGoogleStepOrCompletion(WebDriverWait googleWait, String appWindow) {
        googleWait.until(currentDriver ->
                isConsentDisplayed() || isGoogleErrorDisplayed()
                        || currentDriver.getWindowHandles().size() == 1 || isAuthenticatedInAppWindow(appWindow));
    }
}
