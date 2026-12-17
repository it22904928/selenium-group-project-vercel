package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.InvalidElementStateException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MyProfilePage extends BasePage {

    // Relative XPaths identify controls by their labels, text, and attributes.
    private static final By EMAIL = By.xpath("//label[normalize-space()='Email']/following-sibling::input");
    private static final By ROLE = By.xpath("//label[normalize-space()='Role']/following-sibling::select");
    private static final By DISPLAY_NAME = By.xpath("//label[normalize-space()='Display name']/following-sibling::input");
    private static final By PROFILE_PICTURE = By.xpath(
            "//label[normalize-space()='Profile picture']/following-sibling::div/input[@type='file']");
    private static final By PROFILE_PREVIEW = By.xpath(
            "//label[normalize-space()='Profile picture']/following-sibling::div/img[@alt='Profile']");
    private static final By UPLOAD_PHOTO = By.xpath(
            "//label[normalize-space()='Profile picture']/following-sibling::div/button"
                    + "[normalize-space()='Upload photo' or normalize-space()='Uploading...']");
    private static final By GENDER = By.xpath("//label[normalize-space()='Gender']/following-sibling::select");
    private static final By COUNTRY_CODE = By.xpath("//label[normalize-space()='Country code']/following-sibling::input");
    private static final By CITY = By.xpath("//label[normalize-space()='City']/following-sibling::input");
    private static final By EXPERIENCE = By.xpath(
            "//label[normalize-space()='Experience (years)']/following-sibling::input");
    private static final By HOURLY_RATE = By.xpath(
            "//label[normalize-space()='Hourly rate']/following-sibling::input");
    private static final By RATE_CURRENCY = By.xpath(
            "//label[normalize-space()='Rate currency']/following-sibling::select");
    private static final By SERVICE_RADIUS = By.xpath(
            "//label[normalize-space()='Service radius (km)']/following-sibling::input");
    private static final By PRIMARY_WORK_AREA = By.xpath(
            "//label[normalize-space()='Primary work area']/following-sibling::input");
    private static final By PREFERRED_SURROUNDING_AREAS = By.xpath(
            "//label[normalize-space()='Preferred surrounding areas']/following-sibling::input");
    private static final By SPECIALTY_CATEGORY = By.xpath(
            "//label[normalize-space()='Category']/following-sibling::select");
    private static final By SPECIALTY_SUB_CATEGORY = By.xpath(
            "//label[normalize-space()='Sub-category']/following-sibling::select");
    private static final By SELECTED_SPECIALTIES = By.xpath(
            "//label[starts-with(normalize-space(),'Specialties (')]/following-sibling::div"
                    + "//div[contains(concat(' ',normalize-space(@class),' '),' specialty-item ')]");
    private static final By CLEAR_SPECIALTIES = By.xpath(
            "//label[starts-with(normalize-space(),'Specialties (')]/following-sibling::div"
                    + "//button[normalize-space()='Clear all']");
    private static final String LAST_WORK_SECTION_XPATH =
            "//label[normalize-space()='My last two works']/following-sibling::div";
    private static final String FIRST_LAST_WORK_XPATH = "(" + LAST_WORK_SECTION_XPATH
            + "//div[contains(concat(' ',normalize-space(@class),' '),' work-item-card ')])[1]";
    private static final By LAST_WORK_CARDS = By.xpath(LAST_WORK_SECTION_XPATH
            + "//div[contains(concat(' ',normalize-space(@class),' '),' work-item-card ')]");
    private static final By PREFERRED_WORK_CARDS = By.xpath(
            "//label[normalize-space()='My preferred two works']/following-sibling::div"
                    + "//div[contains(concat(' ',normalize-space(@class),' '),' work-item-card ')]");
    private static final By LAST_WORK_EMPTY = By.xpath(LAST_WORK_SECTION_XPATH
            + "//*[normalize-space()='No work items added yet.']");
    private static final By ADD_LAST_WORK = By.xpath(LAST_WORK_SECTION_XPATH
            + "//button[normalize-space()='Add work']");
    private static final By FIRST_LAST_WORK_HEADING = By.xpath(FIRST_LAST_WORK_XPATH
            + "//div[@class='specialty-main']");
    private static final By FIRST_LAST_WORK_TITLE = By.xpath(FIRST_LAST_WORK_XPATH
            + "//label[normalize-space()='Title']/following-sibling::input");
    private static final By FIRST_LAST_WORK_DESCRIPTION = By.xpath(FIRST_LAST_WORK_XPATH
            + "//label[normalize-space()='Description']/following-sibling::textarea");
    private static final By FIRST_LAST_WORK_IMAGE_INPUT = By.xpath(FIRST_LAST_WORK_XPATH + "//input[@type='file']");
    private static final By FIRST_LAST_WORK_IMAGE_COUNTER = By.xpath(FIRST_LAST_WORK_XPATH
            + "//label[starts-with(normalize-space(),'Images (')]");
    private static final By FIRST_LAST_WORK_IMAGES = By.xpath(FIRST_LAST_WORK_XPATH
            + "//img[contains(concat(' ',normalize-space(@class),' '),' work-image-preview ')]");
    private static final By FIRST_LAST_WORK_IMAGE_UPLOADING = By.xpath(FIRST_LAST_WORK_XPATH
            + "//div[normalize-space()='Uploading image...']");
    private static final By TAG_COUNTER = By.xpath("//label[starts-with(normalize-space(),'Tags (')]");
    private static final By TAG_INPUT = By.xpath(
            "//label[starts-with(normalize-space(),'Tags (')]/following-sibling::div"
                    + "/div[contains(concat(' ',normalize-space(@class),' '),' cluster ')]/input");
    private static final By ADD_TAG = By.xpath(
            "//label[starts-with(normalize-space(),'Tags (')]/following-sibling::div"
                    + "//button[normalize-space()='Add tag']");
    // Direct child clusters contain selected chips; suggested chips are nested
    // in a separate panel and must not be counted as selected tags.
    private static final By TAG_CHIPS = By.xpath(
            "//label[starts-with(normalize-space(),'Tags (')]/following-sibling::div"
                    + "/div[contains(concat(' ',normalize-space(@class),' '),' cluster ')]"
                    + "/button[contains(concat(' ',normalize-space(@class),' '),' tag-chip-button ')]");
    private static final By SELECTED_SERVICE_PIN = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div[contains(@class,'muted')]"
                    + "[contains(normalize-space(),'Selected:')]");
    private static final By REGISTRATION_AGREEMENT = By.xpath(
            "//div[@role='dialog' and @aria-label='Registration agreement']");
    private static final By SEEKER_AGREEMENT_CHECKBOX = By.xpath(
            "//div[@role='dialog' and @aria-label='Registration agreement']"
                    + "//input[@type='checkbox' and @name='seeker_terms']");
    private static final By PROFESSIONAL_AGREEMENT_CHECKBOX = By.xpath(
            "//div[@role='dialog' and @aria-label='Registration agreement']"
                    + "//input[@type='checkbox' and @name='professional_terms']");
    private static final By CONFIRM_AGREEMENTS = By.xpath(
            "//div[@role='dialog' and @aria-label='Registration agreement']"
                    + "//button[@type='submit' and normalize-space()='I agree and continue']");
    private static final By SERVICE_LOCATION_MAP = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div[contains(@class,'leaflet-container')]");
    private static final By SERVICE_MAP_TILES = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div[contains(@class,'leaflet-container')]"
                    + "//img[contains(concat(' ',normalize-space(@class),' '),' leaflet-tile ')]");
    private static final By SERVICE_MAP_ZOOM_OUT = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div[contains(@class,'leaflet-container')]"
                    + "//a[@title='Zoom out']");
    private static final By SERVICE_MAP_ZOOM_IN = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div[contains(@class,'leaflet-container')]"
                    + "//a[@title='Zoom in']");
    private static final By SERVICE_MAP_MARKER = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div[contains(@class,'leaflet-container')]"
                    + "//img[contains(concat(' ',normalize-space(@class),' '),' leaflet-marker-icon ')]");
    private static final By USE_MY_LOCATION = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div"
                    + "//button[normalize-space()='Use my location']");
    private static final By CLEAR_SERVICE_PIN = By.xpath(
            "//label[normalize-space()='Service location pin']/following-sibling::div"
                    + "//button[normalize-space()='Clear pin']");
    private static final Pattern MAP_TILE_COORDINATES = Pattern.compile("/(\\d+)/(\\d+)/(\\d+)\\.png(?:\\?.*)?$");
    private static final Pattern SELECTED_PIN_COORDINATES = Pattern.compile(
            "Selected:\\s*(-?\\d+(?:\\.\\d+)?),\\s*(-?\\d+(?:\\.\\d+)?)");
    private static final By BIO = By.xpath("//label[normalize-space()='Bio']/following-sibling::textarea");
    private static final By BIO_LENGTH_WARNING = By.xpath(
            "//label[normalize-space()='Bio']/following-sibling::*[not(self::textarea)]"
                    + "[contains(@class,'error') or contains(@class,'warning') or @role='alert']");
    private static final By SAVE_CHANGES = By.xpath("//form[@class='form']/button[@type='submit']");
    private static final By UPDATE_MESSAGE = By.xpath("//form[@class='form']/div[@class='muted']");
    private static final By PROFILE_FORM_ERROR = By.xpath(
            "//form[@class='form']/div[@class='muted' and contains(@style,'crimson')]");
    private static final By PROFILE_PICTURE_ERROR = By.xpath(
            "//form[@class='form']/div[@class='muted' and contains(@style,'crimson')]"
                    + " | //div[contains(@class,'crop-modal')]/div[contains(@style,'crimson')]");
    private static final By IMAGE_LOAD_ERROR = By.xpath(
            "//div[contains(@class,'crop-modal')]//*[normalize-space()='Could not load image']");

    private static final By CROP_AREA = By.xpath(
            "//div[contains(@class,'crop-modal')]/div[@class='crop-area-wrap']");
    private static final By CROP_IMAGE = By.xpath(
            "//div[contains(@class,'crop-modal')]//img[contains(@class,'reactEasyCrop_Image')]");
    private static final By CROP_SELECTION = By.xpath(
            "//div[contains(@class,'crop-modal')]//div[@data-testid='cropper']");
    private static final By CROP_ZOOM = By.xpath(
            "//div[contains(@class,'crop-modal')]//label[normalize-space()='Zoom']/following-sibling::input[@type='range']");
    private static final By CONFIRM_CROP = By.xpath(
            "//div[contains(@class,'crop-modal')]//button[normalize-space()='Use this crop']");
    private static final By CROP_BACKDROP = By.xpath(
            "//div[@class='modal-backdrop'][div[contains(@class,'crop-modal')]]");
    private static final Duration PROFILE_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration MAP_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration CROP_TIMEOUT = Duration.ofMinutes(5);
    private static final Duration UPLOAD_TIMEOUT = Duration.ofMinutes(5);

    public MyProfilePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(URI.create(driver.getCurrentUrl()).resolve("/me").toString());
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        selenium.waitUntilVisible(DISPLAY_NAME, PROFILE_TIMEOUT);
    }

    public void selectRole(String role) {
        if (!"seeker".equals(role) && !"professional".equals(role) && !"both".equals(role)) {
            throw new IllegalArgumentException("Profile role must be seeker, professional, or both");
        }
        selenium.selectByValue(ROLE, role);
        selenium.waitUntilVisible(BIO);
        if (!"seeker".equals(role)) {
            selenium.waitUntilVisible(PRIMARY_WORK_AREA, PROFILE_TIMEOUT);
            selenium.waitUntilVisible(PREFERRED_SURROUNDING_AREAS, PROFILE_TIMEOUT);
        }
    }

    public String getEmail() {
        return selenium.waitUntilVisible(EMAIL).getDomProperty("value");
    }

    public boolean isEmailReadOnlyOrDisabled() {
        WebElement email = selenium.waitUntilVisible(EMAIL);
        return "true".equals(email.getDomProperty("readOnly")) || !email.isEnabled();
    }

    public void attemptToEditEmail(String attemptedEmail) {
        if (attemptedEmail == null || attemptedEmail.isBlank()) {
            throw new IllegalArgumentException("Set emailEditAttempt in the TC_002 test data");
        }

        WebElement email = selenium.waitUntilVisible(EMAIL);
        try {
            if (email.isEnabled()) {
                email.click();
            }
            // Native keystrokes exercise the edit restriction without altering it.
            email.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, attemptedEmail, Keys.TAB);
        } catch (InvalidElementStateException exception) {
            // WebDriver can reject typing into disabled or read-only inputs.
            // An editable input throwing this exception must still fail the test.
            if (!isEmailReadOnlyOrDisabled()) {
                throw exception;
            }
        }
    }

    public void enterDisplayName(String displayName) {
        selenium.type(DISPLAY_NAME, displayName);
    }

    public void clearDisplayName() {
        WebElement displayName = selenium.waitUntilVisible(DISPLAY_NAME, PROFILE_TIMEOUT);
        displayName.click();
        // Native editing also updates the application's controlled input state.
        displayName.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, Keys.TAB);
    }

    public String getDisplayNameValidationMessage() {
        return selenium.waitUntilVisible(DISPLAY_NAME, PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isMissingDisplayNameValidationActive() {
        WebElement displayName = selenium.waitUntilVisible(DISPLAY_NAME, PROFILE_TIMEOUT);
        // Read native browser validation; do not change the field or its validity.
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valueMissing && document.activeElement === arguments[0];",
                displayName));
    }

    public void chooseProfilePicture(String imagePath) {
        selectProfilePictureFile(imagePath);
        if (!confirmProfilePictureCrop()) {
            throw new IllegalStateException(getProfilePictureFailureMessage());
        }
    }

    private void selectProfilePictureFile(String imagePath) {
        Path image = Path.of(imagePath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(image)) {
            throw new IllegalArgumentException("Profile image not found: " + image);
        }

        selenium.waitUntilPresent(PROFILE_PICTURE).sendKeys(image.toString());
    }

    private boolean confirmProfilePictureCrop() {
        WebDriverWait cropWait = new WebDriverWait(driver, CROP_TIMEOUT);
        // A rejected file such as a PDF can produce a zero-size broken image.
        WebElement cropImage = selenium.waitUntilPresent(CROP_IMAGE, CROP_TIMEOUT);
        cropWait.withMessage("The selected image did not finish loading in the crop dialog")
                .until(ignored -> "true".equals(cropImage.getDomProperty("complete")));
        if (Integer.parseInt(cropImage.getDomProperty("naturalWidth")) == 0) {
            return false;
        }

        // The image can finish loading before the cropper has calculated its bounds.
        cropWait.withMessage("The cropper did not calculate an editable crop selection")
                .until(ExpectedConditions.visibilityOfElementLocated(CROP_SELECTION));
        // Let the cropper commit its default layout and crop-complete callback.
        // Keep its crop position and zoom untouched, matching the manual flow.
        ((JavascriptExecutor) driver).executeAsyncScript(
                "const done = arguments[arguments.length - 1];"
                        + "requestAnimationFrame(() => requestAnimationFrame(() => done(true)));");
        selenium.waitUntilClickable(CONFIRM_CROP, CROP_TIMEOUT).click();
        cropWait.withMessage("The photo crop did not finish within " + CROP_TIMEOUT.toSeconds()
                        + " seconds; the crop dialog is still open")
                .until(ExpectedConditions.or(
                        ExpectedConditions.invisibilityOfElementLocated(CROP_BACKDROP),
                        ExpectedConditions.visibilityOfElementLocated(PROFILE_PICTURE_ERROR)));
        if (isProfilePictureErrorDisplayed()) {
            return false;
        }
        waitForProfilePictureToLoad(CROP_TIMEOUT, false);
        return true;
    }

    public String attemptToUploadProfilePicture(String imagePath) {
        selectProfilePictureFile(imagePath);
        new WebDriverWait(driver, CROP_TIMEOUT).until(ignored ->
                isProfilePictureErrorDisplayed() || selenium.isDisplayed(CROP_AREA));

        // Return an immediate file-selection or crop error when the UI rejects it.
        if (isProfilePictureErrorDisplayed() || !confirmProfilePictureCrop()) {
            return getProfilePictureFailureMessage();
        }
        return clickUploadPhotoAndWaitForResult();
    }

    public String selectInvalidProfilePictureAndWaitForError(String filePath, Double cropZoom) {
        selectProfilePictureFile(filePath);
        new WebDriverWait(driver, PROFILE_TIMEOUT).until(ignored ->
                selenium.isDisplayed(IMAGE_LOAD_ERROR) || isProfilePictureErrorDisplayed()
                        || selenium.isDisplayed(CROP_AREA));
        if (selenium.isDisplayed(IMAGE_LOAD_ERROR)) {
            return driver.findElement(IMAGE_LOAD_ERROR).getText().trim();
        }
        if (isProfilePictureErrorDisplayed()) {
            return driver.findElement(PROFILE_PICTURE_ERROR).getText().trim();
        }

        // Match the crop-dialog interaction shown in the manual test screenshot.
        // Changing the visible slider initializes the cropper even for this PDF.
        if (cropZoom != null) {
            setProfilePictureCropZoom(cropZoom);
        }
        selenium.waitUntilClickable(CONFIRM_CROP, PROFILE_TIMEOUT).click();
        try {
            // Read the application's visible message after its crop attempt.
            return new WebDriverWait(driver, PROFILE_TIMEOUT).until(ignored -> {
                for (WebElement error : driver.findElements(IMAGE_LOAD_ERROR)) {
                    if (error.isDisplayed()) {
                        return error.getText().trim();
                    }
                }
                if (isProfilePictureErrorDisplayed()) {
                    return driver.findElement(PROFILE_PICTURE_ERROR).getText().trim();
                }
                return null;
            });
        } catch (TimeoutException noVisibleError) {
            return getProfilePictureFailureMessage();
        }
    }

    private void setProfilePictureCropZoom(double desiredZoom) {
        WebElement zoom = selenium.waitUntilVisible(CROP_ZOOM, PROFILE_TIMEOUT);
        double minimum = Double.parseDouble(zoom.getDomAttribute("min"));
        double maximum = Double.parseDouble(zoom.getDomAttribute("max"));
        double step = Double.parseDouble(zoom.getDomAttribute("step"));
        int steps = (int) Math.round((desiredZoom - minimum) / step);
        if (!Double.isFinite(desiredZoom) || desiredZoom < minimum || desiredZoom > maximum
                || Math.abs(minimum + steps * step - desiredZoom) > 0.000001) {
            throw new IllegalArgumentException("Crop zoom must be between " + minimum + " and " + maximum
                    + " in increments of " + step);
        }
        zoom.sendKeys(Keys.HOME);
        for (int index = 0; index < steps; index++) {
            zoom.sendKeys(Keys.ARROW_RIGHT);
        }
    }

    private String getProfilePictureFailureMessage() {
        if (isProfilePictureErrorDisplayed()) {
            return driver.findElement(PROFILE_PICTURE_ERROR).getText();
        }
        return "No validation error message was displayed. The selected file could not be loaded"
                + " as an image in the crop dialog, so Upload photo is blocked.";
    }

    private String clickUploadPhotoAndWaitForResult() {
        selenium.scrollToElement(UPLOAD_PHOTO);
        selenium.waitUntilClickable(UPLOAD_PHOTO, UPLOAD_TIMEOUT).click();

        String result = new WebDriverWait(driver, UPLOAD_TIMEOUT)
                .withMessage("The photo upload did not finish and display a result within "
                        + UPLOAD_TIMEOUT.toSeconds() + " seconds")
                .until(ignored -> {
                    // A status message alone does not mean the upload has finished.
                    // The button must also have returned from Uploading... to idle.
                    if (!"Upload photo".equals(driver.findElement(UPLOAD_PHOTO).getText().trim())) {
                        return null;
                    }
                    if (isProfilePictureErrorDisplayed()) {
                        return driver.findElement(PROFILE_PICTURE_ERROR).getText();
                    }
                    for (WebElement message : driver.findElements(UPDATE_MESSAGE)) {
                        if (message.isDisplayed() && !message.getText().isBlank()) {
                            return message.getText();
                        }
                    }
                    return null;
                });

        if (!isProfilePictureErrorDisplayed()) {
            // For an accepted upload, wait for the saved image to fully display
            // before TC_004 checks whether the required size error is missing.
            waitForProfilePictureToLoad(UPLOAD_TIMEOUT, true);
        }
        return result;
    }

    public boolean isProfilePictureErrorDisplayed() {
        return selenium.isDisplayed(PROFILE_PICTURE_ERROR);
    }

    public String getProfilePictureUrlIfPresent() {
        return selenium.isDisplayed(PROFILE_PREVIEW)
                ? driver.findElement(PROFILE_PREVIEW).getDomAttribute("src") : "";
    }

    public void uploadProfilePicture(String expectedMessage) {
        clickUploadPhotoAndWaitForResult();
        waitForUpdateMessage(expectedMessage, UPLOAD_TIMEOUT);
    }

    public void selectGender(String gender) {
        selenium.selectByValue(GENDER, gender);
    }

    public void enterCountryCode(String countryCode) {
        selenium.type(COUNTRY_CODE, countryCode);
    }

    public String getCountryCodeValidationMessage() {
        return selenium.waitUntilVisible(COUNTRY_CODE, PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isCountryCodeValidationActive() {
        WebElement countryCode = selenium.waitUntilVisible(COUNTRY_CODE, PROFILE_TIMEOUT);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return !arguments[0].validity.valid && document.activeElement === arguments[0];", countryCode));
    }

    public String getProfileFormErrorIfPresent() {
        return selenium.isDisplayed(PROFILE_FORM_ERROR) ? driver.findElement(PROFILE_FORM_ERROR).getText() : "";
    }

    public String submitAndWaitForCountryCodeResult() {
        return submitAndWaitForFieldValidationResult(COUNTRY_CODE, "country-code");
    }

    String submitAndWaitForFieldValidationResult(By fieldLocator, String fieldName) {
        clickSaveChanges();
        return waitForFieldValidationResult(fieldLocator, fieldName);
    }

    private String waitForFieldValidationResult(By fieldLocator, String fieldName) {
        try {
            return new WebDriverWait(driver, PROFILE_TIMEOUT).until(ignored -> {
                if (selenium.isDisplayed(REGISTRATION_AGREEMENT)) {
                    return "Registration Agreement must be reviewed and accepted before this profile can be saved.";
                }
                WebElement field = driver.findElement(fieldLocator);
                String validation = field.getDomProperty("validationMessage");
                if (validation != null && !validation.isBlank()
                        && field.equals(driver.switchTo().activeElement())) {
                    return validation;
                }
                if (!driver.findElement(SAVE_CHANGES).isEnabled()) {
                    return null;
                }
                if (fieldLocator.equals(BIO)) {
                    String warning = getBioLengthWarningIfPresent();
                    if (!warning.isBlank()) {
                        return warning;
                    }
                }
                for (WebElement message : driver.findElements(UPDATE_MESSAGE)) {
                    if (message.isDisplayed() && !message.getText().isBlank()) {
                        return message.getText().trim();
                    }
                }
                return null;
            });
        } catch (TimeoutException noResult) {
            return "No " + fieldName + " validation or profile update message appeared within "
                    + PROFILE_TIMEOUT.toSeconds() + " seconds.";
        }
    }

    public void enterCity(String city) {
        selenium.type(CITY, city);
    }

    public String getCityValidationMessage() {
        return selenium.waitUntilVisible(CITY, PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isCityValidationActive() {
        WebElement city = selenium.waitUntilVisible(CITY, PROFILE_TIMEOUT);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return !arguments[0].validity.valid && document.activeElement === arguments[0];", city));
    }

    public String submitAndWaitForCityResult() {
        return submitAndWaitForFieldValidationResult(CITY, "city");
    }

    public int getSelectedSpecialtyCount() {
        return driver.findElements(SELECTED_SPECIALTIES).size();
    }

    public record SpecialtySelection(String category, String subCategory) { }

    public List<SpecialtySelection> getSelectedSpecialties() {
        return driver.findElements(SELECTED_SPECIALTIES).stream().map(specialty -> new SpecialtySelection(
                        specialty.findElement(By.xpath(".//div[@class='specialty-main']")).getText().trim(),
                        specialty.findElement(By.xpath(".//div[@class='specialty-sub']")).getText().trim()))
                .sorted(java.util.Comparator.comparing(SpecialtySelection::category)
                        .thenComparing(SpecialtySelection::subCategory)).toList();
    }

    public String getSelectedSpecialtyCategoryValue() {
        return selenium.waitUntilVisible(SPECIALTY_CATEGORY, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public void clearSpecialtySelections() {
        selenium.selectByValue(SPECIALTY_CATEGORY, "");
        if (selenium.isDisplayed(CLEAR_SPECIALTIES)) {
            selenium.scrollToElement(CLEAR_SPECIALTIES);
            selenium.click(CLEAR_SPECIALTIES);
        } else {
            int initialCount = getSelectedSpecialtyCount();
            for (int attempt = 0; attempt < initialCount && getSelectedSpecialtyCount() > 0; attempt++) {
                int previousCount = getSelectedSpecialtyCount();
                WebElement remove = driver.findElements(SELECTED_SPECIALTIES).getFirst()
                        .findElement(By.xpath(".//button[normalize-space()='Remove']"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", remove);
                remove.click();
                new WebDriverWait(driver, PROFILE_TIMEOUT).until(ignored -> getSelectedSpecialtyCount() < previousCount);
            }
        }
        new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("Specialty selections or dropdowns did not clear")
                .until(ignored -> getSelectedSpecialtyCount() == 0
                        && getSelectedSpecialtyCategoryValue().isEmpty()
                        && getSelectedSpecialtySubCategoryValue().isEmpty());
    }

    public boolean hasSelectedServiceLocationPin() {
        return selenium.isDisplayed(SELECTED_SERVICE_PIN);
    }

    public void selectSpecialty(String categoryName, String subCategoryName) {
        selectSpecialtyCategory(categoryName);
        selectSpecialtySubCategory(categoryName, subCategoryName);
    }

    public void selectSpecialtyCategory(String categoryName) {
        Select category = new Select(selenium.waitUntilVisible(SPECIALTY_CATEGORY, PROFILE_TIMEOUT));
        if (category.getOptions().stream().noneMatch(option -> categoryName.equals(option.getText().trim()))) {
            throw new IllegalArgumentException("Specialty category '" + categoryName + "' is unavailable. Available: "
                    + category.getOptions().stream().map(WebElement::getText).toList());
        }
        category.selectByVisibleText(categoryName);
    }

    public void selectSpecialtySubCategory(String categoryName, String subCategoryName) {
        Select subCategory = new Select(selenium.waitUntilClickable(SPECIALTY_SUB_CATEGORY, PROFILE_TIMEOUT));
        if (subCategory.getOptions().stream().noneMatch(option -> subCategoryName.equals(option.getText().trim()))) {
            throw new IllegalArgumentException("Sub-category '" + subCategoryName + "' is not available under '"
                    + categoryName + "'. Available sub-categories: "
                    + subCategory.getOptions().stream().map(WebElement::getText).toList());
        }
        subCategory.selectByVisibleText(subCategoryName);
        new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("The selected specialty was not added to the profile")
                .until(ignored -> hasSelectedSpecialty(categoryName, subCategoryName));
    }

    public String getSelectedSpecialtyCategory() {
        return new Select(selenium.waitUntilVisible(SPECIALTY_CATEGORY, PROFILE_TIMEOUT))
                .getFirstSelectedOption().getText().trim();
    }

    public String getSelectedSpecialtySubCategoryValue() {
        return selenium.waitUntilVisible(SPECIALTY_SUB_CATEGORY, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public boolean isSpecialtySubCategoryEnabled() {
        return selenium.waitUntilVisible(SPECIALTY_SUB_CATEGORY, PROFILE_TIMEOUT).isEnabled();
    }

    public List<String> getAvailableSpecialtySubCategories() {
        return new Select(selenium.waitUntilVisible(SPECIALTY_SUB_CATEGORY, PROFILE_TIMEOUT)).getOptions().stream()
                .filter(option -> !option.getDomProperty("value").isBlank())
                .map(option -> option.getText().trim()).toList();
    }

    public void removeSelectedSpecialtyIfPresent(String categoryName, String subCategoryName) {
        for (WebElement specialty : driver.findElements(SELECTED_SPECIALTIES)) {
            String category = specialty.findElement(By.xpath(".//div[@class='specialty-main']")).getText().trim();
            String subCategory = specialty.findElement(By.xpath(".//div[@class='specialty-sub']")).getText().trim();
            if (categoryName.equals(category) && subCategoryName.equals(subCategory)) {
                WebElement remove = specialty.findElement(By.xpath(".//button[normalize-space()='Remove']"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", remove);
                remove.click();
                new WebDriverWait(driver, PROFILE_TIMEOUT)
                        .withMessage("The specialty was not removed before the addition check")
                        .until(ignored -> !hasSelectedSpecialty(categoryName, subCategoryName));
                return;
            }
        }
    }

    public boolean hasSelectedSpecialty(String categoryName, String subCategoryName) {
        for (WebElement specialty : driver.findElements(SELECTED_SPECIALTIES)) {
            String category = specialty.findElement(By.xpath(".//div[@class='specialty-main']")).getText().trim();
            String subCategory = specialty.findElement(By.xpath(".//div[@class='specialty-sub']")).getText().trim();
            if (categoryName.equals(category) && subCategoryName.equals(subCategory)) {
                return true;
            }
        }
        return false;
    }

    public double[] getSelectedServiceLocation() {
        if (!hasSelectedServiceLocationPin()) {
            return null;
        }
        Matcher coordinates = SELECTED_PIN_COORDINATES.matcher(driver.findElement(SELECTED_SERVICE_PIN).getText());
        if (!coordinates.find()) {
            return null;
        }
        return new double[]{Double.parseDouble(coordinates.group(1)), Double.parseDouble(coordinates.group(2))};
    }

    public boolean isServiceLocationNear(double latitude, double longitude, double tolerance) {
        double[] selected = getSelectedServiceLocation();
        return selected != null && Math.abs(selected[0] - latitude) <= tolerance
                && Math.abs(selected[1] - longitude) <= tolerance;
    }

    public boolean isServiceLocationMarkerDisplayed() {
        return selenium.isDisplayed(SERVICE_MAP_MARKER);
    }

    public void clearServiceLocationPin() {
        selenium.scrollToElement(CLEAR_SERVICE_PIN);
        selenium.click(CLEAR_SERVICE_PIN);
        new WebDriverWait(driver, MAP_TIMEOUT).withMessage("Clear pin did not remove the selected location and marker")
                .until(ignored -> !hasSelectedServiceLocationPin() && !isServiceLocationMarkerDisplayed());
    }

    public void clickUseMyLocation() {
        selenium.scrollToElement(USE_MY_LOCATION);
        selenium.click(USE_MY_LOCATION);
    }

    public record BrowserLocation(double latitude, double longitude, double accuracyMeters) { }

    public BrowserLocation getCurrentBrowserLocation(int timeoutSeconds) {
        if (timeoutSeconds <= 0) {
            throw new IllegalArgumentException("geolocationTimeoutSeconds must be positive");
        }
        Duration previousTimeout = driver.manage().timeouts().getScriptTimeout();
        try {
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(timeoutSeconds).plusSeconds(5));
            Object result = ((JavascriptExecutor) driver).executeAsyncScript(
                    "const timeout = arguments[0], done = arguments[arguments.length - 1];"
                            + "if (!navigator.geolocation) { done({ok:false, code:'UNSUPPORTED', message:'Geolocation is unavailable'}); return; }"
                            + "navigator.geolocation.getCurrentPosition(position => done({ok:true,"
                            + " latitude:position.coords.latitude, longitude:position.coords.longitude, accuracy:position.coords.accuracy}),"
                            + " error => done({ok:false, code:error.code, message:error.message}),"
                            + " {timeout:timeout, maximumAge:0, enableHighAccuracy:false});", timeoutSeconds * 1000L);
            if (!(result instanceof Map<?, ?> location)) {
                throw new IllegalStateException("The browser returned an unreadable geolocation result");
            }
            if (!Boolean.TRUE.equals(location.get("ok"))) {
                throw new IllegalStateException("Current browser location is unavailable (geolocation error "
                        + location.get("code") + "): " + location.get("message"));
            }
            return new BrowserLocation(((Number) location.get("latitude")).doubleValue(),
                    ((Number) location.get("longitude")).doubleValue(), ((Number) location.get("accuracy")).doubleValue());
        } finally {
            driver.manage().timeouts().scriptTimeout(previousTimeout);
        }
    }

    public void waitForServiceMapCenteredOn(double latitude, double longitude, int tolerancePixels) {
        if (tolerancePixels < 0) {
            throw new IllegalArgumentException("Map center pixel tolerance must not be negative");
        }
        waitForServiceMapToSettle(latitude, longitude);
        new WebDriverWait(driver, MAP_TIMEOUT).withMessage("The service map did not center on the browser location")
                .until(ignored -> {
                    MapClickPoint location = locateMapClickPoint(latitude, longitude);
                    return location != null && Math.abs(location.offsetX()) <= tolerancePixels
                            && Math.abs(location.offsetY()) <= tolerancePixels;
                });
    }

    public double[] getServiceMapCenterCoordinates() {
        return coordinatesAtServiceMapOffset(0, 0);
    }

    public double[] clickServiceLocationMap(int offsetX, int offsetY, double tolerance) {
        selenium.scrollToElement(SERVICE_LOCATION_MAP);
        double[] selected = getSelectedServiceLocation();
        waitForServiceMapToSettle(selected == null ? 0 : selected[0], selected == null ? 0 : selected[1]);
        Rectangle bounds = driver.findElement(SERVICE_LOCATION_MAP).getRect();
        if (Math.abs((long) offsetX) >= bounds.getWidth() / 2 - 25
                || Math.abs((long) offsetY) >= bounds.getHeight() / 2 - 25) {
            throw new IllegalArgumentException("The configured map click must stay inside the service map");
        }
        double[] expected = coordinatesAtServiceMapOffset(offsetX, offsetY);
        new Actions(driver).moveToElement(driver.findElement(SERVICE_LOCATION_MAP), offsetX, offsetY).click().perform();
        waitForSelectedServiceLocation(expected[0], expected[1], tolerance);
        waitForServiceMapToSettle(expected[0], expected[1]);
        return expected;
    }

    private double[] coordinatesAtServiceMapOffset(int offsetX, int offsetY) {
        return new WebDriverWait(driver, MAP_TIMEOUT).ignoring(StaleElementReferenceException.class)
                .withMessage("The map tiles did not provide coordinates for the requested click")
                .until(ignored -> {
                    Rectangle mapBounds = driver.findElement(SERVICE_LOCATION_MAP).getRect();
                    double pointX = mapBounds.getX() + mapBounds.getWidth() / 2 + offsetX;
                    double pointY = mapBounds.getY() + mapBounds.getHeight() / 2 + offsetY;
                    for (WebElement tile : driver.findElements(SERVICE_MAP_TILES)) {
                        String source = tile.getDomAttribute("src");
                        Matcher coordinates = MAP_TILE_COORDINATES.matcher(source == null ? "" : source);
                        Rectangle tileBounds = tile.getRect();
                        if (!tile.isDisplayed() || tileBounds.getWidth() != 256 || tileBounds.getHeight() != 256
                                || !coordinates.find()) {
                            continue;
                        }
                        int zoom = Integer.parseInt(coordinates.group(1));
                        double worldSize = 256 * Math.pow(2, zoom);
                        double worldX = Integer.parseInt(coordinates.group(2)) * 256 + pointX - tileBounds.getX();
                        double worldY = Integer.parseInt(coordinates.group(3)) * 256 + pointY - tileBounds.getY();
                        double latitude = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * worldY / worldSize))));
                        double longitude = worldX / worldSize * 360 - 180;
                        return new double[]{latitude, longitude};
                    }
                    return null;
                });
    }

    public double[] dragServiceLocationMarker(int offsetX, int offsetY, double tolerance) {
        if (offsetX == 0 && offsetY == 0) {
            throw new IllegalArgumentException("Configure a nonzero map marker drag offset");
        }
        selenium.scrollToElement(SERVICE_LOCATION_MAP);
        double[] original = getSelectedServiceLocation();
        if (original == null) {
            throw new IllegalStateException("Place a service-location pin before dragging the marker");
        }
        MapClickPoint point = waitForServiceMapToSettle(original[0], original[1]);
        double worldSize = 256 * Math.pow(2, point.zoom());
        double expectedLongitude = original[1] + offsetX / worldSize * 360;
        double expectedLatitude = Math.toDegrees(Math.atan(Math.sinh(
                Math.PI * (1 - 2 * (mapMercatorY(original[0]) + offsetY / worldSize)))));
        WebElement marker = selenium.waitUntilVisible(SERVICE_MAP_MARKER, MAP_TIMEOUT);
        new Actions(driver).moveToElement(marker).clickAndHold().pause(Duration.ofMillis(250))
                .moveByOffset(offsetX, offsetY).pause(Duration.ofMillis(250)).release().perform();
        waitForSelectedServiceLocation(expectedLatitude, expectedLongitude, tolerance);
        waitForServiceMapToSettle(expectedLatitude, expectedLongitude);
        return new double[]{expectedLatitude, expectedLongitude};
    }

    public void waitForSelectedServiceLocation(double latitude, double longitude, double tolerance) {
        selenium.scrollToElement(SERVICE_LOCATION_MAP);
        new WebDriverWait(driver, MAP_TIMEOUT).ignoring(StaleElementReferenceException.class)
                .withMessage(() -> "The map did not display the expected service pin at [" + latitude + ", " + longitude
                        + "]. Actual selected coordinates: " + java.util.Arrays.toString(getSelectedServiceLocation()))
                .until(ignored -> isServiceLocationNear(latitude, longitude, tolerance) && isServiceLocationMarkerDisplayed());
    }

    public void placeServiceLocationPin(double latitude, double longitude, double tolerance) {
        if (!Double.isFinite(latitude) || latitude < -85 || latitude > 85
                || !Double.isFinite(longitude) || longitude < -180 || longitude > 180
                || !Double.isFinite(tolerance) || tolerance <= 0) {
            throw new IllegalArgumentException("Set valid service coordinates and a positive tolerance in the profile test data");
        }
        selenium.scrollToElement(SERVICE_LOCATION_MAP);
        WebDriverWait mapWait = new WebDriverWait(driver, MAP_TIMEOUT);
        mapWait.ignoring(StaleElementReferenceException.class);
        for (int attempt = 0; attempt < 12; attempt++) {
            MapClickPoint point = waitForServiceMapToSettle(latitude, longitude);
            WebElement map = driver.findElement(SERVICE_LOCATION_MAP);
            Rectangle bounds = map.getRect();
            if (Math.abs(point.offsetX()) < bounds.getWidth() / 2 - 30
                    && Math.abs(point.offsetY()) < bounds.getHeight() / 2 - 30) {
                // Use a native map click. Tile URLs and DOM positions provide the
                // Web Mercator projection without accessing private map state.
                new Actions(driver).moveToElement(map, point.offsetX(), point.offsetY()).click().perform();
                double coarseTolerance = Math.max(tolerance, 720.0 / (256 * Math.pow(2, point.zoom())));
                mapWait.withMessage("The map click did not place a pin near the requested city")
                        .until(ignored -> isServiceLocationNear(latitude, longitude, coarseTolerance));
                // Low zoom rounds the click to a coarse geographic position.
                // The page centers on that pin; zoom in and refine the click.
                int zoom = waitForServiceMapToSettle(latitude, longitude).zoom();
                while (zoom < 11) {
                    int previousZoom = zoom;
                    selenium.click(SERVICE_MAP_ZOOM_IN);
                    MapClickPoint zoomedPoint = mapWait.withMessage("The service map did not finish zooming in")
                            .until(ignored -> {
                                MapClickPoint candidate = locateMapClickPoint(latitude, longitude);
                                return candidate != null && candidate.zoom() > previousZoom ? candidate : null;
                            });
                    zoom = zoomedPoint.zoom();
                    waitForServiceMapToSettle(latitude, longitude);
                }
                // A click over the existing marker can be consumed by the marker
                // instead of the map. Drag the marker to refine its coordinates.
                for (int refinement = 0; refinement < 3
                        && !isServiceLocationNear(latitude, longitude, tolerance); refinement++) {
                    MapClickPoint refinedPoint = waitForServiceMapToSettle(latitude, longitude);
                    double[] selected = getSelectedServiceLocation();
                    if (selected == null) {
                        throw new IllegalStateException("The service-location pin disappeared before refinement");
                    }
                    double worldSize = 256 * Math.pow(2, refinedPoint.zoom());
                    int deltaX = (int) Math.round((longitude - selected[1]) / 360 * worldSize);
                    int deltaY = (int) Math.round((mapMercatorY(latitude) - mapMercatorY(selected[0])) * worldSize);
                    WebElement marker = selenium.waitUntilVisible(SERVICE_MAP_MARKER, MAP_TIMEOUT);
                    new Actions(driver).dragAndDropBy(marker, deltaX, deltaY).perform();
                    waitForServiceMapToSettle(latitude, longitude);
                }
                mapWait.withMessage(() -> "The service-location pin did not reach the requested coordinates within "
                                + MAP_TIMEOUT.toSeconds() + " seconds. Expected: [" + latitude + ", " + longitude
                                + "]; actual: " + java.util.Arrays.toString(getSelectedServiceLocation())
                                + "; tolerance: " + tolerance)
                        .until(ignored -> isServiceLocationNear(latitude, longitude, tolerance));
                return;
            }
            int previousZoom = point.zoom();
            selenium.click(SERVICE_MAP_ZOOM_OUT);
            mapWait.withMessage("The service map did not finish zooming out").until(ignored -> {
                MapClickPoint nextPoint = locateMapClickPoint(latitude, longitude);
                return nextPoint != null && nextPoint.zoom() < previousZoom;
            });
        }
        throw new IllegalStateException("The requested service location could not be brought into view on the map");
    }

    private MapClickPoint locateMapClickPoint(double latitude, double longitude) {
        try {
            return readMapClickPoint(latitude, longitude);
        } catch (StaleElementReferenceException tileReplaced) {
            // Leaflet removes old tiles while zooming. Let the existing bounded
            // wait poll again with fresh elements instead of failing the test.
            return null;
        }
    }

    private MapClickPoint readMapClickPoint(double latitude, double longitude) {
        Rectangle mapBounds = driver.findElement(SERVICE_LOCATION_MAP).getRect();
        for (WebElement tile : driver.findElements(SERVICE_MAP_TILES)) {
            String source = tile.getDomAttribute("src");
            Matcher tileCoordinates = MAP_TILE_COORDINATES.matcher(source == null ? "" : source);
            Rectangle tileBounds = tile.getRect();
            // Ignore tiles being scaled during a zoom animation.
            if (!tile.isDisplayed() || tileBounds.getWidth() != 256 || tileBounds.getHeight() != 256
                    || !tileCoordinates.find()) {
                continue;
            }
            int zoom = Integer.parseInt(tileCoordinates.group(1));
            int tileX = Integer.parseInt(tileCoordinates.group(2));
            int tileY = Integer.parseInt(tileCoordinates.group(3));
            double worldSize = 256 * Math.pow(2, zoom);
            double sine = Math.sin(Math.toRadians(latitude));
            double worldX = (longitude + 180) / 360 * worldSize;
            double worldY = (0.5 - Math.log((1 + sine) / (1 - sine)) / (4 * Math.PI)) * worldSize;
            int offsetX = (int) Math.round(tileBounds.getX() + worldX - tileX * 256
                    - (mapBounds.getX() + mapBounds.getWidth() / 2));
            int offsetY = (int) Math.round(tileBounds.getY() + worldY - tileY * 256
                    - (mapBounds.getY() + mapBounds.getHeight() / 2));
            return new MapClickPoint(offsetX, offsetY, zoom);
        }
        return null;
    }

    private record MapClickPoint(int offsetX, int offsetY, int zoom) { }

    private double mapMercatorY(double latitude) {
        double sine = Math.sin(Math.toRadians(latitude));
        return 0.5 - Math.log((1 + sine) / (1 - sine)) / (4 * Math.PI);
    }

    private MapClickPoint waitForServiceMapToSettle(double latitude, double longitude) {
        MapClickPoint[] previous = {null};
        long[] stableSince = {System.nanoTime()};
        return new WebDriverWait(driver, MAP_TIMEOUT).pollingEvery(Duration.ofMillis(200))
                .withMessage("The service map did not finish its pan or zoom animation")
                .until(ignored -> {
                    MapClickPoint current = locateMapClickPoint(latitude, longitude);
                    String classes = driver.findElement(SERVICE_LOCATION_MAP).getDomAttribute("class");
                    if (current == null || !current.equals(previous[0]) || classes.contains("leaflet-zoom-anim")) {
                        previous[0] = current;
                        stableSince[0] = System.nanoTime();
                        return null;
                    }
                    return System.nanoTime() - stableSince[0] >= Duration.ofMillis(600).toNanos() ? current : null;
                });
    }

    public boolean isRegistrationAgreementDisplayed() {
        return selenium.isDisplayed(REGISTRATION_AGREEMENT);
    }

    public void checkSeekerAgreement() {
        checkAgreement(SEEKER_AGREEMENT_CHECKBOX);
    }

    public void checkProfessionalAgreement() {
        checkAgreement(PROFESSIONAL_AGREEMENT_CHECKBOX);
    }

    private void checkAgreement(By checkbox) {
        selenium.scrollToElement(checkbox);
        WebElement agreement = selenium.waitUntilClickable(checkbox, PROFILE_TIMEOUT);
        if (!agreement.isSelected()) {
            agreement.click();
        }
        if (!agreement.isSelected()) {
            throw new IllegalStateException("The agreement checkbox was not selected: " + checkbox);
        }
    }

    public String confirmAgreementsAndWaitForProfileSaveResult() {
        selenium.scrollToElement(CONFIRM_AGREEMENTS);
        selenium.click(CONFIRM_AGREEMENTS);
        new WebDriverWait(driver, PROFILE_TIMEOUT).until(ExpectedConditions.invisibilityOfElementLocated(REGISTRATION_AGREEMENT));
        return waitForFieldValidationResult(PRIMARY_WORK_AREA, "work-area");
    }

    public void enterPrimaryWorkArea(String workArea) {
        selenium.type(PRIMARY_WORK_AREA, workArea);
    }

    public void enterPreferredSurroundingAreas(String surroundingAreas) {
        selenium.type(PREFERRED_SURROUNDING_AREAS, surroundingAreas);
    }

    public String getPrimaryWorkArea() {
        return selenium.waitUntilVisible(PRIMARY_WORK_AREA, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public String getPreferredSurroundingAreas() {
        return selenium.waitUntilVisible(PREFERRED_SURROUNDING_AREAS, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public String submitAndWaitForWorkAreasResult() {
        return submitAndWaitForFieldValidationResult(PRIMARY_WORK_AREA, "work-area");
    }

    public String submitAndWaitForServiceLocationResult() {
        return submitAndWaitForFieldValidationResult(PRIMARY_WORK_AREA, "service-location");
    }

    public int getLastWorkCount() {
        return driver.findElements(LAST_WORK_CARDS).size();
    }

    public int getPreferredWorkCount() {
        return driver.findElements(PREFERRED_WORK_CARDS).size();
    }

    public boolean isLastWorkEmptyPlaceholderDisplayed() {
        return selenium.isDisplayed(LAST_WORK_EMPTY);
    }

    public void addLastWork() {
        int previousCount = getLastWorkCount();
        selenium.scrollToElement(ADD_LAST_WORK);
        selenium.click(ADD_LAST_WORK);
        new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("Add work did not create a card under My last two works")
                .until(ignored -> getLastWorkCount() == previousCount + 1);
    }

    public record WorkEntry(String title, String description, List<String> imageUrls) { }

    public List<WorkEntry> getLastWorkEntries() {
        return driver.findElements(LAST_WORK_CARDS).stream().map(card -> new WorkEntry(
                card.findElement(By.xpath(".//label[normalize-space()='Title']/following-sibling::input")).getDomProperty("value"),
                card.findElement(By.xpath(".//label[normalize-space()='Description']/following-sibling::textarea")).getDomProperty("value"),
                card.findElements(By.xpath(".//img[contains(concat(' ',normalize-space(@class),' '),' work-image-preview ')]"))
                        .stream().map(image -> image.getDomAttribute("src")).toList())).toList();
    }

    public boolean isAddLastWorkButtonDisplayed() {
        return selenium.isDisplayed(ADD_LAST_WORK);
    }

    public boolean isAddLastWorkButtonEnabled() {
        return driver.findElements(ADD_LAST_WORK).stream().anyMatch(button -> button.isDisplayed() && button.isEnabled());
    }

    public boolean attemptToAddAnotherLastWork() {
        List<WebElement> visibleButtons = driver.findElements(ADD_LAST_WORK).stream().filter(WebElement::isDisplayed).toList();
        if (visibleButtons.isEmpty()) {
            return false;
        }
        int previousCount = getLastWorkCount();
        selenium.scrollToElement(ADD_LAST_WORK);
        // Use a native click; do not bypass a disabled button's state.
        visibleButtons.getFirst().click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ignored -> getLastWorkCount() != previousCount);
        } catch (TimeoutException unchangedCount) {
            // A blocked attempt is the expected result at the two-work limit.
        }
        return true;
    }

    private String lastWorkCardXpath(int workNumber) {
        if (workNumber < 1) {
            throw new IllegalArgumentException("Work card numbers start at 1");
        }
        return "(" + LAST_WORK_SECTION_XPATH
                + "//div[contains(concat(' ',normalize-space(@class),' '),' work-item-card ')])[" + workNumber + "]";
    }

    private By lastWorkTitle(int workNumber) {
        return By.xpath(lastWorkCardXpath(workNumber) + "//label[normalize-space()='Title']/following-sibling::input");
    }

    public String getLastWorkTitle(int workNumber) {
        return selenium.waitUntilVisible(lastWorkTitle(workNumber), PROFILE_TIMEOUT).getDomProperty("value");
    }

    public void enterLastWorkTitle(int workNumber, String title) {
        enterLastWorkText(lastWorkTitle(workNumber), title);
    }

    public void enterLastWorkDescription(int workNumber, String description) {
        enterLastWorkText(By.xpath(lastWorkCardXpath(workNumber)
                + "//label[normalize-space()='Description']/following-sibling::textarea"), description);
    }

    private void enterLastWorkText(By locator, String value) {
        WebElement field = selenium.waitUntilVisible(locator, PROFILE_TIMEOUT);
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (!value.isEmpty()) {
            field.sendKeys(value);
        }
        field.sendKeys(Keys.TAB);
    }

    public String getLastWorkTitleValidationMessage(int workNumber) {
        return selenium.waitUntilVisible(lastWorkTitle(workNumber), PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isLastWorkTitleMissingValidationDisplayed(int workNumber) {
        WebElement title = selenium.waitUntilVisible(lastWorkTitle(workNumber), PROFILE_TIMEOUT);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valueMissing && document.activeElement === arguments[0];", title));
    }

    public String submitAndWaitForLastWorkTitleResult(int workNumber) {
        return submitAndWaitForFieldValidationResult(lastWorkTitle(workNumber), "work-title");
    }

    public void removeLastWork(int workNumber) {
        int previousCount = getLastWorkCount();
        By removeButton = By.xpath(lastWorkCardXpath(workNumber)
                + "/div[contains(concat(' ',normalize-space(@class),' '),' cluster ')]/button[normalize-space()='Remove']");
        selenium.scrollToElement(removeButton);
        selenium.click(removeButton);
        new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("Remove did not remove the selected last-work card")
                .until(ignored -> getLastWorkCount() == previousCount - 1);
    }

    private By lastWorkImages(int workNumber) {
        return By.xpath(lastWorkCardXpath(workNumber)
                + "//img[contains(concat(' ',normalize-space(@class),' '),' work-image-preview ')]");
    }

    private By lastWorkImageInput(int workNumber) {
        return By.xpath(lastWorkCardXpath(workNumber) + "//input[@type='file']");
    }

    private By lastWorkImageUploading(int workNumber) {
        return By.xpath(lastWorkCardXpath(workNumber) + "//div[normalize-space()='Uploading image...']");
    }

    public String getLastWorkImageCounter(int workNumber) {
        return selenium.waitUntilVisible(By.xpath(lastWorkCardXpath(workNumber)
                + "//label[starts-with(normalize-space(),'Images (')]"), PROFILE_TIMEOUT).getText().trim();
    }

    public List<String> getLastWorkImageUrls(int workNumber) {
        return driver.findElements(lastWorkImages(workNumber)).stream().map(image -> image.getDomAttribute("src")).toList();
    }

    public void clearLastWorkImages(int workNumber) {
        By removeImage = By.xpath(lastWorkCardXpath(workNumber)
                + "//button[contains(concat(' ',normalize-space(@class),' '),' work-image-remove ')]");
        while (!getLastWorkImageUrls(workNumber).isEmpty()) {
            int previousCount = getLastWorkImageUrls(workNumber).size();
            selenium.scrollToElement(removeImage);
            selenium.click(removeImage);
            new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("Remove image did not remove the selected work preview")
                    .until(ignored -> getLastWorkImageUrls(workNumber).size() == previousCount - 1);
        }
    }

    public String uploadLastWorkImage(int workNumber, String filePath) {
        Path imagePath = Path.of(filePath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(imagePath)) {
            throw new IllegalArgumentException("Work image not found: " + imagePath);
        }
        int expectedCount = getLastWorkImageUrls(workNumber).size() + 1;
        WebElement fileInput = selenium.waitUntilPresent(lastWorkImageInput(workNumber), PROFILE_TIMEOUT);
        if (!fileInput.isEnabled()) {
            throw new IllegalStateException("The work image input is disabled before uploading image " + expectedCount);
        }
        fileInput.sendKeys(imagePath.toString());
        return new WebDriverWait(driver, UPLOAD_TIMEOUT).ignoring(StaleElementReferenceException.class)
                .withMessage("Work " + workNumber + " image upload did not finish with a loaded preview and updated counter")
                .until(ignored -> {
                    String error = getProfileFormErrorIfPresent();
                    if (!error.isBlank()) {
                        throw new IllegalStateException("Work image upload failed for '" + imagePath.getFileName() + "': " + error);
                    }
                    if (selenium.isDisplayed(lastWorkImageUploading(workNumber))) {
                        return null;
                    }
                    List<WebElement> images = driver.findElements(lastWorkImages(workNumber));
                    if (images.size() != expectedCount
                            || !getLastWorkImageCounter(workNumber).equals("Images (" + expectedCount + "/3)")) {
                        return null;
                    }
                    WebElement uploaded = images.getLast();
                    String source = uploaded.getDomAttribute("src");
                    return isLoadedWorkImage(uploaded) && source != null && !source.isBlank() && !source.startsWith("blob:")
                            ? source : null;
                });
    }

    public boolean isLastWorkImageInputDisplayed(int workNumber) {
        return selenium.isDisplayed(lastWorkImageInput(workNumber));
    }

    public boolean isLastWorkImageInputEnabled(int workNumber) {
        return driver.findElements(lastWorkImageInput(workNumber)).stream()
                .anyMatch(input -> input.isDisplayed() && input.isEnabled());
    }

    public String attemptFourthLastWorkImage(int workNumber, String filePath) {
        List<WebElement> inputs = driver.findElements(lastWorkImageInput(workNumber));
        if (inputs.isEmpty() || !inputs.getFirst().isDisplayed()) {
            return "Fourth selection blocked: the work image input is hidden.";
        }
        if (!inputs.getFirst().isEnabled()) {
            return "Fourth selection blocked: the work image input is disabled at Images (3/3).";
        }
        int previousCount = getLastWorkImageUrls(workNumber).size();
        inputs.getFirst().sendKeys(Path.of(filePath).toAbsolutePath().normalize().toString());
        try {
            return new WebDriverWait(driver, UPLOAD_TIMEOUT).ignoring(StaleElementReferenceException.class)
                    .until(ignored -> {
                        if (selenium.isDisplayed(lastWorkImageUploading(workNumber))) {
                            return null;
                        }
                        String error = getProfileFormErrorIfPresent();
                        if (!error.isBlank()) {
                            return error;
                        }
                        int imageCount = getLastWorkImageUrls(workNumber).size();
                        return imageCount != previousCount
                                ? "Fourth selection changed the work image count to " + imageCount + "." : null;
                    });
        } catch (TimeoutException noResult) {
            return "No rejection message or changed image count appeared within " + UPLOAD_TIMEOUT.toSeconds() + " seconds.";
        }
    }

    public boolean areLastWorkImagesLoaded(int workNumber) {
        return new WebDriverWait(driver, PROFILE_TIMEOUT).ignoring(StaleElementReferenceException.class)
                .withMessage("The work image previews did not finish loading").until(ignored -> {
                    List<WebElement> images = driver.findElements(lastWorkImages(workNumber));
                    return !images.isEmpty() && images.stream().allMatch(this::isLoadedWorkImage);
                });
    }

    public String getFirstLastWorkHeading() {
        return selenium.waitUntilVisible(FIRST_LAST_WORK_HEADING, PROFILE_TIMEOUT).getText().trim();
    }

    public void enterFirstLastWorkTitle(String title) {
        selenium.type(FIRST_LAST_WORK_TITLE, title);
    }

    public String getFirstLastWorkTitle() {
        return selenium.waitUntilVisible(FIRST_LAST_WORK_TITLE, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public void enterFirstLastWorkDescription(String description) {
        selenium.type(FIRST_LAST_WORK_DESCRIPTION, description);
    }

    public String getFirstLastWorkDescription() {
        return selenium.waitUntilVisible(FIRST_LAST_WORK_DESCRIPTION, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public String getFirstLastWorkImageCounter() {
        return selenium.waitUntilVisible(FIRST_LAST_WORK_IMAGE_COUNTER, PROFILE_TIMEOUT).getText().trim();
    }

    public List<String> getFirstLastWorkImageUrls() {
        return driver.findElements(FIRST_LAST_WORK_IMAGES).stream().map(image -> image.getDomAttribute("src")).toList();
    }

    public String uploadFirstLastWorkImage(String filePath) {
        Path imagePath = Path.of(filePath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(imagePath)) {
            throw new IllegalArgumentException("Work image not found: " + imagePath);
        }
        int expectedCount = driver.findElements(FIRST_LAST_WORK_IMAGES).size() + 1;
        selenium.waitUntilPresent(FIRST_LAST_WORK_IMAGE_INPUT, PROFILE_TIMEOUT).sendKeys(imagePath.toString());
        return new WebDriverWait(driver, UPLOAD_TIMEOUT)
                .withMessage("The work image upload did not finish with a loaded preview and updated Images counter")
                .until(ignored -> {
                    String error = getProfileFormErrorIfPresent();
                    if (!error.isBlank()) {
                        throw new IllegalStateException("Work image upload failed for '" + imagePath.getFileName() + "': " + error);
                    }
                    if (selenium.isDisplayed(FIRST_LAST_WORK_IMAGE_UPLOADING)) {
                        return null;
                    }
                    List<WebElement> images = driver.findElements(FIRST_LAST_WORK_IMAGES);
                    if (images.size() != expectedCount
                            || !getFirstLastWorkImageCounter().equals("Images (" + expectedCount + "/3)")) {
                        return null;
                    }
                    WebElement uploaded = images.getLast();
                    String source = uploaded.getDomAttribute("src");
                    return isLoadedWorkImage(uploaded) && source != null && !source.isBlank() && !source.startsWith("blob:")
                            ? source : null;
                });
    }

    public boolean areFirstLastWorkImagesLoaded() {
        return new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("The saved work image previews did not finish loading")
                .until(ignored -> {
                    List<WebElement> images = driver.findElements(FIRST_LAST_WORK_IMAGES);
                    return !images.isEmpty() && images.stream().allMatch(this::isLoadedWorkImage);
                });
    }

    private boolean isLoadedWorkImage(WebElement image) {
        return image.isDisplayed() && "true".equals(image.getDomProperty("complete"))
                && Integer.parseInt(image.getDomProperty("naturalWidth")) > 0;
    }

    public String submitAndWaitForLastWorkResult() {
        return submitAndWaitForFieldValidationResult(FIRST_LAST_WORK_TITLE, "work-entry");
    }

    public String submitAndWaitForSpecialtyResult() {
        return submitAndWaitForFieldValidationResult(SPECIALTY_CATEGORY, "specialty");
    }

    public List<String> getTags() {
        return driver.findElements(TAG_CHIPS).stream().map(this::getTagName).toList();
    }

    private String getTagName(WebElement chip) {
        return chip.getText().trim().replaceFirst("\\s+[x×]$", "").trim();
    }

    public int getTagCount() {
        String label = selenium.waitUntilVisible(TAG_COUNTER, PROFILE_TIMEOUT).getText();
        Matcher count = Pattern.compile("Tags\\s*\\((\\d+)\\)").matcher(label);
        if (!count.find()) {
            throw new IllegalStateException("The Tags counter could not be read: " + label);
        }
        return Integer.parseInt(count.group(1));
    }

    public String getTagInputValue() {
        return selenium.waitUntilVisible(TAG_INPUT, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public boolean isTagRemovable(String tag) {
        return driver.findElements(TAG_CHIPS).stream().anyMatch(chip -> tag.equals(getTagName(chip))
                && chip.isDisplayed() && chip.isEnabled() && "button".equals(chip.getDomAttribute("type")));
    }

    public void addTagUsingEnter(String tag) {
        selenium.type(TAG_INPUT, tag);
        selenium.waitUntilVisible(TAG_INPUT, PROFILE_TIMEOUT).sendKeys(Keys.ENTER);
        waitForTag(tag);
    }

    public void addTagUsingComma(String tag) {
        selenium.type(TAG_INPUT, tag);
        selenium.waitUntilVisible(TAG_INPUT, PROFILE_TIMEOUT).sendKeys(",");
        waitForTag(tag);
    }

    public void addTagUsingButton(String tag) {
        selenium.type(TAG_INPUT, tag);
        selenium.click(ADD_TAG);
        waitForTag(tag);
    }

    private void waitForTag(String tag) {
        String normalizedTag = tag.trim().toLowerCase(java.util.Locale.ROOT);
        new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("The tag '" + normalizedTag + "' was not added")
                .until(ignored -> getTags().contains(normalizedTag));
    }

    public void removeTagIfPresent(String tag) {
        for (WebElement chip : driver.findElements(TAG_CHIPS)) {
            if (tag.equals(getTagName(chip))) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", chip);
                chip.click();
                new WebDriverWait(driver, PROFILE_TIMEOUT).withMessage("The tag '" + tag + "' was not removed")
                        .until(ignored -> !getTags().contains(tag));
                return;
            }
        }
    }

    public String submitAndWaitForTagsResult() {
        return submitAndWaitForFieldValidationResult(TAG_INPUT, "tags");
    }

    public void enterExperience(String experience) {
        WebElement field = selenium.waitUntilVisible(EXPERIENCE, PROFILE_TIMEOUT);
        field.click();
        // Native typing exercises the browser's number-input restrictions and
        // updates the controlled field without changing its type or minimum.
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (!experience.isEmpty()) {
            field.sendKeys(experience);
        }
        field.sendKeys(Keys.TAB);
    }

    public String getExperience() {
        return selenium.waitUntilVisible(EXPERIENCE, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public String getExperienceValidationMessage() {
        return selenium.waitUntilVisible(EXPERIENCE, PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isExperienceNumericValidationActive() {
        WebElement field = selenium.waitUntilVisible(EXPERIENCE, PROFILE_TIMEOUT);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "const validity = arguments[0].validity;"
                        + "return document.activeElement === arguments[0] &&"
                        + " (validity.badInput || validity.typeMismatch || validity.rangeUnderflow || validity.stepMismatch);",
                field));
    }

    public String submitAndWaitForExperienceResult() {
        return submitAndWaitForFieldValidationResult(EXPERIENCE, "experience");
    }

    public void enterHourlyRate(String hourlyRate) {
        selenium.type(HOURLY_RATE, hourlyRate);
    }

    public String getHourlyRate() {
        return selenium.waitUntilVisible(HOURLY_RATE, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public void selectRateCurrency(String currencyCode) {
        Select currency = new Select(selenium.waitUntilVisible(RATE_CURRENCY, PROFILE_TIMEOUT));
        if (currency.getOptions().stream().noneMatch(option -> currencyCode.equals(option.getDomProperty("value")))) {
            throw new IllegalArgumentException("Rate currency '" + currencyCode + "' is unavailable in the dropdown");
        }
        currency.selectByValue(currencyCode);
    }

    public String getRateCurrency() {
        return selenium.waitUntilVisible(RATE_CURRENCY, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public String getRateCurrencyDisplayText() {
        return new Select(selenium.waitUntilVisible(RATE_CURRENCY, PROFILE_TIMEOUT))
                .getFirstSelectedOption().getText().trim();
    }

    public String submitAndWaitForHourlyRateResult() {
        return submitAndWaitForFieldValidationResult(HOURLY_RATE, "hourly-rate");
    }

    public void enterServiceRadius(String radius) {
        WebElement field = selenium.waitUntilVisible(SERVICE_RADIUS, PROFILE_TIMEOUT);
        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (!radius.isEmpty()) {
            field.sendKeys(radius);
        }
        field.sendKeys(Keys.TAB);
    }

    public String getServiceRadius() {
        return selenium.waitUntilVisible(SERVICE_RADIUS, PROFILE_TIMEOUT).getDomProperty("value");
    }

    public String getServiceRadiusMinimum() {
        return selenium.waitUntilVisible(SERVICE_RADIUS, PROFILE_TIMEOUT).getDomAttribute("min");
    }

    public String getServiceRadiusMaximum() {
        return selenium.waitUntilVisible(SERVICE_RADIUS, PROFILE_TIMEOUT).getDomAttribute("max");
    }

    public String getServiceRadiusValidationMessage() {
        return selenium.waitUntilVisible(SERVICE_RADIUS, PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isServiceRadiusValidationActive() {
        WebElement field = selenium.waitUntilVisible(SERVICE_RADIUS, PROFILE_TIMEOUT);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "const validity = arguments[0].validity;"
                        + "return document.activeElement === arguments[0] &&"
                        + " (validity.rangeUnderflow || validity.rangeOverflow || validity.badInput || validity.stepMismatch);",
                field));
    }

    public String submitAndWaitForServiceRadiusResult() {
        return submitAndWaitForFieldValidationResult(SERVICE_RADIUS, "service-radius");
    }

    public void enterBio(String bio) {
        selenium.type(BIO, bio);
    }

    public int getBioHtmlMaxLength() {
        return Integer.parseInt(selenium.waitUntilVisible(BIO, PROFILE_TIMEOUT).getDomProperty("maxLength"));
    }

    public String getBioValidationMessage() {
        return selenium.waitUntilVisible(BIO, PROFILE_TIMEOUT).getDomProperty("validationMessage");
    }

    public boolean isBioValidationActive() {
        WebElement bio = selenium.waitUntilVisible(BIO, PROFILE_TIMEOUT);
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return !arguments[0].validity.valid && document.activeElement === arguments[0];", bio));
    }

    public String getBioLengthWarningIfPresent() {
        StringBuilder warnings = new StringBuilder(getProfileFormErrorIfPresent());
        for (WebElement warning : driver.findElements(BIO_LENGTH_WARNING)) {
            if (warning.isDisplayed() && !warning.getText().isBlank()) {
                if (!warnings.isEmpty()) {
                    warnings.append(" | ");
                }
                warnings.append(warning.getText().trim());
            }
        }
        return warnings.toString();
    }

    public String submitAndWaitForBioResult() {
        String warning = getBioLengthWarningIfPresent();
        if (!driver.findElement(SAVE_CHANGES).isEnabled() && !warning.isBlank()) {
            return warning;
        }
        return submitAndWaitForFieldValidationResult(BIO, "bio-length");
    }

    public void saveChanges(String expectedMessage) {
        clickSaveChanges();
        waitForUpdateMessage(expectedMessage, PROFILE_TIMEOUT);
    }

    public void saveChanges(String expectedMessage, Duration timeout) {
        clickSaveChanges();
        waitForUpdateMessage(expectedMessage, timeout);
    }

    public void clickSaveChanges() {
        selenium.scrollToElement(SAVE_CHANGES);
        selenium.click(SAVE_CHANGES);
    }

    private void waitForUpdateMessage(String expectedMessage, Duration timeout) {
        new WebDriverWait(driver, timeout).until(ignored ->
                selenium.isDisplayed(UPDATE_MESSAGE)
                        && expectedMessage.equals(driver.findElement(UPDATE_MESSAGE).getText()));
    }

    public String getUpdateMessage() {
        return selenium.getText(UPDATE_MESSAGE);
    }

    public String getRole() {
        return selenium.getValue(ROLE);
    }

    public String getDisplayName() {
        return selenium.getValue(DISPLAY_NAME);
    }

    public String getGender() {
        return selenium.getValue(GENDER);
    }

    public String getCountryCode() {
        return selenium.getValue(COUNTRY_CODE);
    }

    public String getCity() {
        return selenium.getValue(CITY);
    }

    public String getBio() {
        return selenium.getValue(BIO);
    }

    public String getProfilePictureUrl() {
        return selenium.waitUntilVisible(PROFILE_PREVIEW, PROFILE_TIMEOUT).getDomAttribute("src");
    }

    public boolean isProfilePictureLoaded() {
        return waitForProfilePictureToLoad(PROFILE_TIMEOUT, false) != null;
    }

    private WebElement waitForProfilePictureToLoad(Duration timeout, boolean requireSavedPicture) {
        return new WebDriverWait(driver, timeout)
                .withMessage("The profile photo did not finish loading within " + timeout.toSeconds() + " seconds")
                .until(ignored -> {
                    for (WebElement image : driver.findElements(PROFILE_PREVIEW)) {
                        String source = image.getDomAttribute("src");
                        boolean savedPicture = source != null && !source.isBlank() && !source.startsWith("blob:");
                        if (image.isDisplayed() && "true".equals(image.getDomProperty("complete"))
                                && Integer.parseInt(image.getDomProperty("naturalWidth")) > 0
                                && (!requireSavedPicture || savedPicture)) {
                            return image;
                        }
                    }
                    return null;
                });
    }

    public void reload() {
        selenium.refresh();
        waitUntilLoaded();
    }
}
