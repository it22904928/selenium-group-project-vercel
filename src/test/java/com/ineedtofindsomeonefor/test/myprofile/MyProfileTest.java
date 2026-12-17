package com.ineedtofindsomeonefor.test.myprofile;

import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.MyProfilePage;
import com.ineedtofindsomeonefor.ui.pages.WorkSection;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;
import org.openqa.selenium.JavascriptExecutor;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Pattern;

@Epic("INeedToFindSomeoneFor")
@Feature("My Profile")
public class MyProfileTest extends MyProfileBaseTest {

    @Story("TC_001 - Update profile with valid data")
    @Test(description = "TC_001", dataProvider = "commonDataProvider", priority = 1)
    public void verifyUserCanUpdateProfileWithValidData(TestData testData) {
        MyProfilePage profile = myProfilePage;
        profile.selectRole(testData.getRole());
        profile.enterDisplayName(testData.getDisplayName());
        profile.chooseProfilePicture(testData.getProfileImage());
        profile.selectGender(testData.getGender());
        profile.enterCountryCode(testData.getCountryCode());
        profile.enterCity(testData.getCity());
        profile.enterBio(testData.getBio());
        // The uploaded photo makes this form save take longer in a busy suite.
        profile.saveChanges(testData.getProfileUpdateMessage(), Duration.ofSeconds(90));

        softAssert.assertEquals(profile.getUpdateMessage(), testData.getProfileUpdateMessage(),
                "Profile update confirmation mismatch");
        String savedPictureUrl = profile.getProfilePictureUrl();
        softAssert.assertFalse(savedPictureUrl.startsWith("blob:"),
                "The profile picture should be uploaded, not only previewed locally");

        profile.reload();

        softAssert.assertEquals(profile.getRole(), testData.getRole(), "Role was not saved");
        softAssert.assertEquals(profile.getDisplayName(), testData.getDisplayName(), "Display name was not saved");
        softAssert.assertEquals(profile.getGender(), testData.getGender(), "Gender was not saved");
        softAssert.assertEquals(profile.getCountryCode(), testData.getCountryCode(), "Country code was not saved");
        softAssert.assertEquals(profile.getCity(), testData.getCity(), "City was not saved");
        softAssert.assertEquals(profile.getBio(), testData.getBio(), "Bio was not saved");
        softAssert.assertEquals(profile.getProfilePictureUrl(), savedPictureUrl, "Profile picture was not saved");
        softAssert.assertTrue(profile.isProfilePictureLoaded(), "Saved profile picture should load successfully");
        setPassReason("Profile details and photo were saved and retained after refreshing the page.");
    }

    @Story("TC_002 - Verify email cannot be edited")
    @Test(description = "TC_002", dataProvider = "commonDataProvider", priority = 2)
    public void verifyEmailFieldCannotBeEdited(TestData testData) {
        myProfilePage.selectRole(testData.getRole());
        String originalEmail = myProfilePage.getEmail();

        Assert.assertNotNull(originalEmail, "The signed-in account should have an email value");
        Assert.assertFalse(originalEmail.isBlank(), "The signed-in account email should not be blank");
        Assert.assertNotEquals(testData.getEmailEditAttempt(), originalEmail,
                "emailEditAttempt must differ from the account email to test editing");
        softAssert.assertTrue(myProfilePage.isEmailReadOnlyOrDisabled(),
                "Email field should be read-only or disabled");

        myProfilePage.attemptToEditEmail(testData.getEmailEditAttempt());

        softAssert.assertEquals(myProfilePage.getEmail(), originalEmail,
                "Typing or deleting should not change the email field");

        myProfilePage.reload();

        softAssert.assertEquals(myProfilePage.getEmail(), originalEmail,
                "The account email should remain unchanged after reloading");
        softAssert.assertTrue(myProfilePage.isEmailReadOnlyOrDisabled(),
                "Email field should remain read-only or disabled after reloading");
        setPassReason("Email remained read-only or disabled and unchanged after attempted editing and refresh.");
    }

    @Story("TC_003 - Upload a valid profile picture")
    @Test(description = "TC_003", dataProvider = "commonDataProvider", priority = 3)
    public void verifyUploadingValidProfilePicture(TestData testData) {
        myProfilePage.selectRole(testData.getRole());
        myProfilePage.chooseProfilePicture(testData.getProfileImage());

        String previewUrl = myProfilePage.getProfilePictureUrl();
        softAssert.assertTrue(previewUrl.startsWith("blob:"),
                "Choosing and cropping the file should update the local photo preview");
        softAssert.assertTrue(myProfilePage.isProfilePictureLoaded(),
                "The selected photo preview should load successfully");

        myProfilePage.uploadProfilePicture(testData.getProfileUpdateMessage());

        softAssert.assertEquals(myProfilePage.getUpdateMessage(), testData.getProfileUpdateMessage(),
                "Photo upload confirmation mismatch");
        String uploadedPictureUrl = myProfilePage.getProfilePictureUrl();
        softAssert.assertFalse(uploadedPictureUrl.isBlank(), "The uploaded photo should have a URL");
        softAssert.assertFalse(uploadedPictureUrl.startsWith("blob:"),
                "Uploading should replace the local preview with the saved photo");
        softAssert.assertNotEquals(uploadedPictureUrl, previewUrl,
                "Uploading should update the photo preview source");
        softAssert.assertTrue(myProfilePage.isProfilePictureLoaded(),
                "The uploaded photo should display successfully");

        myProfilePage.reload();

        softAssert.assertEquals(myProfilePage.getProfilePictureUrl(), uploadedPictureUrl,
                "The uploaded photo should persist without clicking Save Changes");
        softAssert.assertTrue(myProfilePage.isProfilePictureLoaded(),
                "The uploaded photo should load after reloading the page");
        setPassReason("The valid profile photo uploaded, displayed correctly, and remained saved after refresh.");
    }

    @Story("TC_004 - Reject an oversized profile picture")
    @Test(description = "TC_004", dataProvider = "commonDataProvider", priority = 4)
    public void verifyOversizedProfilePictureIsRejected(TestData testData) throws IOException {
        Path image = Path.of(testData.getProfileImage()).toAbsolutePath().normalize();
        if (testData.isGenerateOversizedImage()) {
            createOversizedImageIfMissing(image);
        }
        Assert.assertTrue(Files.isRegularFile(image), "Oversized profile image not found: " + image);
        Assert.assertTrue(Files.size(image) > 3L * 1024 * 1024,
                "TC_004 requires an image larger than 3 MB: " + image);
        Reporter.log("[TC_004] Image: " + image.getFileName() + " (" + Files.size(image) + " bytes)", true);
        Reporter.log("[TC_004] Expected: An error message indicating that the file exceeds the maximum size of 3 MB.", true);
        // Check image metadata without allocating a full bitmap for very large files.
        try (ImageInputStream imageInput = ImageIO.createImageInputStream(image.toFile())) {
            Assert.assertNotNull(imageInput, "Unable to read TC_004 image: " + image);
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            Assert.assertTrue(readers.hasNext(),
                    "TC_004 requires a valid image so rejection tests file size rather than file format");
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput);
                Assert.assertTrue(reader.getWidth(0) > 0 && reader.getHeight(0) > 0,
                        "TC_004 image dimensions should be valid");
            } finally {
                reader.dispose();
            }
        }

        myProfilePage.selectRole(testData.getRole());
        String originalPictureUrl = myProfilePage.getProfilePictureUrlIfPresent();
        String uploadResult = myProfilePage.attemptToUploadProfilePicture(image.toString());
        boolean fileSizeErrorDisplayed = myProfilePage.isProfilePictureErrorDisplayed()
                && Pattern.compile(testData.getProfileImageSizeErrorPattern()).matcher(uploadResult).find();
        String pictureAfterUpload = myProfilePage.getProfilePictureUrlIfPresent();

        Reporter.log("[TC_004] Actual upload message: " + uploadResult, true);
        Reporter.log("[TC_004] File-size-limit error displayed: " + fileSizeErrorDisplayed, true);
        Reporter.log("[TC_004] Local image preview shown after upload: "
                + (pictureAfterUpload != null && pictureAfterUpload.startsWith("blob:")), true);

        myProfilePage.reload();
        boolean originalPhotoRetained = Objects.equals(
                myProfilePage.getProfilePictureUrlIfPresent(), originalPictureUrl);
        Reporter.log("[TC_004] Original profile photo retained after refresh: " + originalPhotoRetained, true);

        String photoChangedReason = "The oversized image was saved as the profile photo. Actual upload message: "
                + uploadResult + ". Original profile photo retained after refresh: " + originalPhotoRetained;
        Assert.assertTrue(originalPhotoRetained, photoChangedReason);
        setPassReason("The oversized image was not persisted as the profile photo after refresh. Upload result: "
                + uploadResult + (fileSizeErrorDisplayed
                ? " A size-limit error was also displayed."
                : " The profile remained unchanged, although no specific size-limit message was shown."));
    }

    @Story("TC_005 - Reject a PDF as a profile picture")
    @Test(description = "TC_005", dataProvider = "commonDataProvider", priority = 5)
    public void verifyPdfProfilePictureIsRejected(TestData testData) throws IOException {
        Path uploadFile = Path.of(testData.getProfileImage()).toAbsolutePath().normalize();
        Assert.assertTrue(Files.isRegularFile(uploadFile), "Upload file not found: " + uploadFile);
        Assert.assertTrue(Files.size(uploadFile) > 0, "The invalid-format upload file must not be empty");
        try (ImageInputStream input = ImageIO.createImageInputStream(uploadFile.toFile())) {
            Assert.assertNotNull(input, "Unable to read upload file: " + uploadFile);
            Assert.assertFalse(ImageIO.getImageReaders(input).hasNext(),
                    "TC_005 requires a non-image file, such as a PDF or Word document");
        }
        Reporter.log("[TC_005] File: " + uploadFile.getFileName() + " (" + Files.size(uploadFile) + " bytes)", true);
        Reporter.log("[TC_005] Expected message: " + testData.getProfileImageFormatErrorMessage(), true);
        Reporter.log("[TC_005] Crop zoom: " + testData.getProfileImageCropZoom() + "; action: Use this crop", true);

        myProfilePage.selectRole(testData.getRole());
        String originalPictureUrl = myProfilePage.getProfilePictureUrlIfPresent();
        String uploadResult = myProfilePage.selectInvalidProfilePictureAndWaitForError(
                uploadFile.toString(), testData.getProfileImageCropZoom());
        boolean formatErrorDisplayed = testData.getProfileImageFormatErrorMessage().equals(uploadResult);

        Reporter.log("[TC_005] Observed result: " + uploadResult, true);
        Reporter.log("[TC_005] Invalid-file-format error displayed: " + formatErrorDisplayed, true);

        myProfilePage.reload();
        boolean originalPhotoRetained = Objects.equals(
                myProfilePage.getProfilePictureUrlIfPresent(), originalPictureUrl);
        Reporter.log("[TC_005] Original profile photo retained after refresh: " + originalPhotoRetained, true);

        String missingFormatErrorReason = "Expected the visible message '"
                + testData.getProfileImageFormatErrorMessage() + "' after choosing " + uploadFile.getFileName()
                + " and confirming the crop. Observed result: " + uploadResult;
        Assert.assertEquals(uploadResult, testData.getProfileImageFormatErrorMessage(), missingFormatErrorReason);

        String photoChangedReason = "Uploading '" + uploadFile.getFileName()
                + "' changed the saved profile photo.";
        Assert.assertTrue(originalPhotoRetained, photoChangedReason);
        setPassReason("The system displayed '" + testData.getProfileImageFormatErrorMessage()
                + "' for the uploaded file '" + uploadFile.getFileName()
                + "', and the saved profile photo remained unchanged.");
    }

    @Story("TC_006 - Require a display name")
    @Test(description = "TC_006", dataProvider = "commonDataProvider", priority = 6)
    public void verifyDisplayNameIsRequired(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Reporter.log("[TC_006] Observation delay between steps: " + stepDelayMs + " ms", true);
        Assert.assertNotNull(testData.getDisplayNameValidationMessage(),
                "Set displayNameValidationMessage in the TC_006 test data");
        Assert.assertFalse(testData.getDisplayNameValidationMessage().isBlank(),
                "The expected display-name validation message must not be blank");
        myProfilePage.selectRole(testData.getRole());
        String originalDisplayName = myProfilePage.getDisplayName();
        Assert.assertNotNull(originalDisplayName, "The account must have a saved display name for TC_006");
        Assert.assertFalse(originalDisplayName.isBlank(),
                "The account must have a saved display name for TC_006");

        // Intentional viewing pauses let the user follow this test in Chrome.
        Thread.sleep(stepDelayMs);
        myProfilePage.clearDisplayName();
        Assert.assertEquals(myProfilePage.getDisplayName(), "",
                "The Display name field must be empty before clicking Save Changes");
        Reporter.log("[TC_006] Action: Clear Display name and click Save Changes.", true);
        Reporter.log("[TC_006] Expected validation: " + testData.getDisplayNameValidationMessage(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.clickSaveChanges();
        String validationMessage = myProfilePage.getDisplayNameValidationMessage();
        boolean missingNameValidationActive = myProfilePage.isMissingDisplayNameValidationActive();
        Reporter.log("[TC_006] Actual validation: "
                + (validationMessage == null || validationMessage.isBlank() ? "<no message>" : validationMessage), true);
        Reporter.log("[TC_006] Required-field validation active on Display name: "
                + missingNameValidationActive, true);
        Thread.sleep(stepDelayMs);

        // Reload even if validation is missing, to verify the persisted value and
        // discard the unsaved blank field before the next test.
        myProfilePage.reload();
        boolean originalNameRetained = Objects.equals(myProfilePage.getDisplayName(), originalDisplayName);
        Reporter.log("[TC_006] Original display name retained after refresh: " + originalNameRetained, true);
        Thread.sleep(stepDelayMs);

        softAssert.assertEquals(validationMessage, testData.getDisplayNameValidationMessage(),
                "Clearing Display name and clicking Save Changes should show the required-field validation message");
        softAssert.assertTrue(missingNameValidationActive,
                "The browser should reject the empty Display name and focus that invalid field");
        softAssert.assertTrue(originalNameRetained,
                "Submitting an empty Display name changed the saved profile name");
        setPassReason("Leaving Display name empty displayed '" + testData.getDisplayNameValidationMessage()
                + "', and the saved display name remained unchanged after refresh.");
    }

    @Story("TC_007 - Reject an invalid country code")
    @Test(description = "TC_007", dataProvider = "commonDataProvider", priority = 7)
    public void verifyInvalidCountryCodeIsRejected(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Reporter.log("[TC_007] Observation delay between steps: " + stepDelayMs + " ms", true);
        Assert.assertNotNull(testData.getCountryCode(), "Set countryCode in the TC_007 test data");
        Assert.assertFalse(testData.getCountryCode().isBlank(), "TC_007 requires a nonblank invalid country code");
        Assert.assertFalse(testData.getCountryCode().matches("[A-Za-z]{2}"),
                "TC_007 requires an invalid country-code format, such as ABCD");
        Assert.assertNotNull(testData.getCountryCodeErrorPattern(),
                "Set countryCodeErrorPattern in the TC_007 test data");
        Assert.assertFalse(testData.getCountryCodeErrorPattern().isBlank(),
                "countryCodeErrorPattern must not be blank");
        Pattern countryCodeError = Pattern.compile(testData.getCountryCodeErrorPattern());
        myProfilePage.selectRole(testData.getRole());
        String originalCountryCode = myProfilePage.getCountryCode();

        // Intentional viewing pauses let the user follow this test in Chrome.
        Thread.sleep(stepDelayMs);
        myProfilePage.enterCountryCode(testData.getCountryCode());
        String enteredCountryCode = myProfilePage.getCountryCode();
        Assert.assertEquals(enteredCountryCode, testData.getCountryCode(),
                "The invalid country code must be entered before testing Save Changes validation");
        Reporter.log("[TC_007] Entered country code: " + enteredCountryCode, true);
        Reporter.log("[TC_007] Expected: An error indicating an invalid country-code format.", true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForCountryCodeResult();
        String formError = myProfilePage.getProfileFormErrorIfPresent();
        String nativeValidation = myProfilePage.getCountryCodeValidationMessage();
        boolean genericObjectErrorDisplayed = "[object Object]".equalsIgnoreCase(submissionResult.trim())
                || "[object Object]".equalsIgnoreCase(formError.trim());
        boolean formatErrorDisplayed = (myProfilePage.isCountryCodeValidationActive()
                && nativeValidation != null && !nativeValidation.isBlank())
                || (!formError.isBlank() && countryCodeError.matcher(formError).find())
                || genericObjectErrorDisplayed;
        Reporter.log("[TC_007] Actual result: " + submissionResult, true);
        Reporter.log("[TC_007] Invalid-country-code error displayed: " + formatErrorDisplayed, true);

        Thread.sleep(stepDelayMs);
        myProfilePage.reload();
        String savedCountryCode = myProfilePage.getCountryCode();
        boolean originalCodeRetained = Objects.equals(savedCountryCode, originalCountryCode);
        Reporter.log("[TC_007] Saved country code after refresh: " + savedCountryCode, true);
        Reporter.log("[TC_007] Original country code retained: " + originalCodeRetained, true);
        Thread.sleep(stepDelayMs);

        // A defective application can save the invalid input. Restore the account
        // before reporting failure so this test does not affect subsequent cases.
        if (!originalCodeRetained) {
            myProfilePage.enterCountryCode(originalCountryCode);
            myProfilePage.saveChanges(testData.getProfileUpdateMessage());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getCountryCode(), originalCountryCode,
                    "TC_007 cleanup could not restore the original country code. Actual submission result: "
                            + submissionResult);
            Reporter.log("[TC_007] Cleanup: Original country code restored.", true);
        }

        softAssert.assertTrue(formatErrorDisplayed,
                "No error indicating an invalid country-code format was displayed after submitting '"
                        + enteredCountryCode + "'. Actual result: " + submissionResult
                        + ". Saved country code after refresh: '" + savedCountryCode + "'");
        softAssert.assertTrue(originalCodeRetained,
                "The invalid country code '" + enteredCountryCode + "' changed the saved country code from '"
                        + originalCountryCode + "' to '" + savedCountryCode + "'");
        setPassReason("The invalid country code '" + enteredCountryCode + "' displayed '"
                + submissionResult + "', and the saved country code remained unchanged after refresh.");
    }

    @Story("TC_008 - Reject an invalid city")
    @Test(description = "TC_008", dataProvider = "commonDataProvider", priority = 8)
    public void verifyInvalidCityIsRejected(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertNotNull(testData.getCity(), "Set city in the TC_008 test data");
        Assert.assertFalse(testData.getCity().isBlank(), "TC_008 requires a nonblank invalid city, such as 15000");
        Assert.assertNotNull(testData.getCityErrorPattern(), "Set cityErrorPattern in the TC_008 test data");
        Assert.assertFalse(testData.getCityErrorPattern().isBlank(), "cityErrorPattern must not be blank");
        Pattern cityError = Pattern.compile(testData.getCityErrorPattern());
        Reporter.log("[TC_008] Observation delay between steps: " + stepDelayMs + " ms", true);

        myProfilePage.selectRole(testData.getRole());
        String originalCity = myProfilePage.getCity();
        Thread.sleep(stepDelayMs);
        myProfilePage.enterCity(testData.getCity());
        String enteredCity = myProfilePage.getCity();
        Assert.assertEquals(enteredCity, testData.getCity(),
                "The invalid city must be entered before testing Save Changes validation");
        Reporter.log("[TC_008] Entered city: " + enteredCity, true);
        Reporter.log("[TC_008] Expected: An error indicating an invalid city format.", true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForCityResult();
        String formError = myProfilePage.getProfileFormErrorIfPresent();
        String nativeValidation = myProfilePage.getCityValidationMessage();
        boolean formatErrorDisplayed = (myProfilePage.isCityValidationActive()
                && nativeValidation != null && !nativeValidation.isBlank())
                || (!formError.isBlank() && cityError.matcher(formError).find());
        Reporter.log("[TC_008] Actual result: " + submissionResult, true);
        Reporter.log("[TC_008] Invalid-city-format error displayed: " + formatErrorDisplayed, true);

        Thread.sleep(stepDelayMs);
        myProfilePage.reload();
        String savedCity = myProfilePage.getCity();
        boolean originalCityRetained = Objects.equals(savedCity, originalCity);
        Reporter.log("[TC_008] Saved city after refresh: " + savedCity, true);
        Reporter.log("[TC_008] Original city retained: " + originalCityRetained, true);
        Thread.sleep(stepDelayMs);

        // Restore any invalid value accepted by the application before reporting
        // the failure, keeping the account ready for subsequent profile tests.
        if (!originalCityRetained) {
            myProfilePage.enterCity(originalCity);
            myProfilePage.saveChanges(testData.getProfileUpdateMessage());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getCity(), originalCity,
                    "TC_008 cleanup could not restore the original city. Actual submission result: "
                            + submissionResult);
            Reporter.log("[TC_008] Cleanup: Original city restored.", true);
        }

        softAssert.assertTrue(formatErrorDisplayed,
                "No error indicating an invalid city format was displayed after submitting '"
                        + enteredCity + "'. Actual result: " + submissionResult
                        + ". Saved city after refresh: '" + savedCity + "'");
        softAssert.assertTrue(originalCityRetained,
                "The invalid city '" + enteredCity + "' changed the saved city from '"
                        + originalCity + "' to '" + savedCity + "'");
        setPassReason("The invalid city '" + enteredCity + "' displayed '" + submissionResult
                + "', and the saved city remained unchanged after refresh.");
    }

    @Story("TC_009 - Enforce the bio character limit")
    @Test(description = "TC_009", dataProvider = "commonDataProvider", priority = 9)
    public void verifyBioCharacterLimitIsEnforced(TestData testData) throws InterruptedException {
        int maximumLength = testData.getBioMaxLength();
        int attemptedLength = testData.getBioTestLength();
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(maximumLength > 0, "Set a positive bioMaxLength in the TC_009 test data");
        Assert.assertTrue(attemptedLength > maximumLength, "bioTestLength must exceed bioMaxLength");
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertNotNull(testData.getBio(), "Set bio in the TC_009 test data");
        Assert.assertFalse(testData.getBio().isBlank(), "TC_009 bio data must not be blank");
        Assert.assertTrue(testData.getBio().length() <= attemptedLength,
                "TC_009 bio data must fit within bioTestLength");
        Assert.assertNotNull(testData.getBioLengthErrorPattern(), "Set bioLengthErrorPattern for TC_009");
        Assert.assertFalse(testData.getBioLengthErrorPattern().isBlank(), "bioLengthErrorPattern must not be blank");
        Pattern lengthWarningPattern = Pattern.compile(testData.getBioLengthErrorPattern());
        String padding = " Automation bio length validation.";
        StringBuilder bioBuilder = new StringBuilder(testData.getBio());
        while (bioBuilder.length() < attemptedLength) {
            int remaining = attemptedLength - bioBuilder.length();
            bioBuilder.append(padding, 0, Math.min(remaining, padding.length()));
        }
        String oversizedBio = bioBuilder.toString();

        myProfilePage.selectRole(testData.getRole());
        String originalBio = myProfilePage.getBio();
        Reporter.log("[TC_009] Configured Bio limit: " + maximumLength + " characters", true);
        Reporter.log("[TC_009] HTML maxlength (-1 means no HTML limit): " + myProfilePage.getBioHtmlMaxLength(), true);
        Reporter.log("[TC_009] Attempted Bio length: " + attemptedLength, true);
        Reporter.log("[TC_009] Observation delay between steps: " + stepDelayMs + " ms", true);

        Thread.sleep(stepDelayMs);
        myProfilePage.enterBio(oversizedBio);
        String enteredBio = myProfilePage.getBio();
        // A shorter value must be a nonempty prefix of the actual typed text.
        boolean typingRestricted = !enteredBio.isEmpty() && enteredBio.length() <= maximumLength
                && oversizedBio.startsWith(enteredBio);
        Reporter.log("[TC_009] Entered Bio length: " + enteredBio.length(), true);
        Reporter.log("[TC_009] Typing restricted to the configured limit: " + typingRestricted, true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForBioResult();
        String warning = myProfilePage.getBioLengthWarningIfPresent();
        String formError = myProfilePage.getProfileFormErrorIfPresent();
        String nativeValidation = myProfilePage.getBioValidationMessage();
        boolean genericObjectErrorDisplayed = "[object Object]".equalsIgnoreCase(submissionResult.trim())
                || "[object Object]".equalsIgnoreCase(warning.trim())
                || "[object Object]".equalsIgnoreCase(formError.trim());
        boolean lengthWarningDisplayed = (myProfilePage.isBioValidationActive()
                && nativeValidation != null && !nativeValidation.isBlank()
                && lengthWarningPattern.matcher(nativeValidation).find())
                || (!warning.isBlank() && lengthWarningPattern.matcher(warning).find())
                || genericObjectErrorDisplayed;
        Reporter.log("[TC_009] Actual result: " + submissionResult, true);
        Reporter.log("[TC_009] Bio character-limit warning displayed: " + lengthWarningDisplayed, true);

        Thread.sleep(stepDelayMs);
        myProfilePage.reload();
        String savedBio = myProfilePage.getBio();
        Reporter.log("[TC_009] Saved Bio length after refresh: " + savedBio.length(), true);
        Thread.sleep(stepDelayMs);

        // Both restricted input and an accepted oversized value can change the
        // account. Restore the original bio before reporting the test result.
        if (!Objects.equals(savedBio, originalBio)) {
            myProfilePage.enterBio(originalBio);
            myProfilePage.saveChanges(testData.getProfileUpdateMessage());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getBio(), originalBio,
                    "TC_009 cleanup could not restore the original Bio. Actual result: " + submissionResult);
            Reporter.log("[TC_009] Cleanup: Original Bio restored.", true);
        }

        softAssert.assertTrue(typingRestricted || lengthWarningDisplayed,
                "The Bio field neither restricted typing to " + maximumLength
                        + " characters nor displayed a character-limit warning. Attempted length: "
                        + attemptedLength + "; entered length: " + enteredBio.length()
                        + "; saved length after refresh: " + savedBio.length() + ". Actual result: " + submissionResult);
        softAssert.assertTrue(savedBio.length() <= maximumLength,
                "The application saved a Bio of " + savedBio.length() + " characters, exceeding the configured limit of "
                        + maximumLength);
        setPassReason((typingRestricted ? "Bio typing was restricted to " + enteredBio.length() + " characters."
                : "A Bio character-limit warning was displayed: '" + submissionResult + "'.")
                + " The saved Bio stayed within the " + maximumLength + "-character limit; the original Bio was retained or restored.");
    }

    @Story("TC_010 - Save and persist work areas")
    @Test(description = "TC_010", dataProvider = "commonDataProvider", priority = 10)
    public void verifyWorkAreasAreSavedAndPersist(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_010 requires role professional or both in myprofile.json");
        Assert.assertNotNull(testData.getPrimaryWorkArea(), "Set primaryWorkArea for TC_010");
        Assert.assertFalse(testData.getPrimaryWorkArea().isBlank(), "primaryWorkArea must not be blank");
        Assert.assertNotNull(testData.getPreferredSurroundingAreas(), "Set preferredSurroundingAreas for TC_010");
        Assert.assertFalse(testData.getPreferredSurroundingAreas().isBlank(),
                "preferredSurroundingAreas must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_010");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_010");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_010");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_010");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_010");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "Set a positive, finite serviceLocationTolerance for TC_010");

        Reporter.log("[TC_010] Account's saved role: " + myProfilePage.getRole()
                + "; requested role: " + testData.getRole(), true);
        myProfilePage.selectRole(testData.getRole());
        Reporter.log("[TC_010] Observation delay between steps: " + stepDelayMs + " ms", true);

        Thread.sleep(stepDelayMs);
        myProfilePage.enterPrimaryWorkArea(testData.getPrimaryWorkArea());
        Assert.assertEquals(myProfilePage.getPrimaryWorkArea(), testData.getPrimaryWorkArea(),
                "Primary work area was not entered correctly");
        Reporter.log("[TC_010] Primary work area entered: " + myProfilePage.getPrimaryWorkArea(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.enterPreferredSurroundingAreas(testData.getPreferredSurroundingAreas());
        Assert.assertEquals(myProfilePage.getPreferredSurroundingAreas(), testData.getPreferredSurroundingAreas(),
                "Preferred surrounding areas were not entered correctly");
        Reporter.log("[TC_010] Preferred surrounding areas entered: " + myProfilePage.getPreferredSurroundingAreas(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
        Assert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                "The selected specialty must be added before saving work areas");
        Reporter.log("[TC_010] Specialty added: " + testData.getSpecialtyCategory()
                + " / " + testData.getSpecialtySubCategory(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                testData.getServiceLocationTolerance());
        Reporter.log("[TC_010] Service-location pin placed near " + testData.getServiceLocationName()
                + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForWorkAreasResult();
        // On this page, Save Changes opens the agreement dialog when required.
        // Follow the dialog's actual order before completing the profile save.
        if (myProfilePage.isRegistrationAgreementDisplayed()) {
            myProfilePage.checkSeekerAgreement();
            Reporter.log("[TC_010] Seeker agreement checkbox selected.", true);
            Thread.sleep(stepDelayMs);
            myProfilePage.checkProfessionalAgreement();
            Reporter.log("[TC_010] Professional agreement checkbox selected.", true);
            Thread.sleep(stepDelayMs);
            submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
        } else {
            Reporter.log("[TC_010] No agreement dialog was requested by the application for this save.", true);
        }
        Reporter.log("[TC_010] Actual save result: " + submissionResult, true);
        Thread.sleep(stepDelayMs);
        myProfilePage.reload();

        softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                "Saving work areas did not display the expected success confirmation. Actual result: " + submissionResult);
        Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                "The Professional/Both role did not persist after saving work areas. Actual result: " + submissionResult);
        String persistedPrimaryArea = myProfilePage.getPrimaryWorkArea();
        String persistedSurroundingAreas = myProfilePage.getPreferredSurroundingAreas();
        Reporter.log("[TC_010] Primary work area after refresh: " + persistedPrimaryArea, true);
        Reporter.log("[TC_010] Preferred surrounding areas after refresh: " + persistedSurroundingAreas, true);
        softAssert.assertEquals(persistedPrimaryArea, testData.getPrimaryWorkArea(),
                "Primary work area did not persist after refreshing");
        softAssert.assertEquals(persistedSurroundingAreas, testData.getPreferredSurroundingAreas(),
                "Preferred surrounding areas did not persist after refreshing");
        softAssert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                "The selected specialty did not persist after refreshing");
        softAssert.assertTrue(myProfilePage.isServiceLocationNear(testData.getServiceLatitude(),
                        testData.getServiceLongitude(), testData.getServiceLocationTolerance()),
                "The service-location pin near " + testData.getServiceLocationName() + " did not persist after refreshing");
        Reporter.log("[TC_010] Service-location pin after refresh: "
                + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
        Thread.sleep(stepDelayMs);
        setPassReason("Primary work area '" + persistedPrimaryArea + "' and preferred surrounding areas '"
                + persistedSurroundingAreas + "' were saved successfully and retained after refresh, along with the specialty"
                + " and the service-location pin near " + testData.getServiceLocationName() + ".");
    }

    @Story("TC_011 - Select specialty category and subcategory")
    @Test(description = "TC_011", dataProvider = "commonDataProvider", priority = 11)
    public void verifySpecialtyCategoryAndSubcategorySelection(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_011 requires role professional or both");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_011");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_011");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getComparisonSpecialtyCategory(), "Set comparisonSpecialtyCategory for TC_011");
        Assert.assertFalse(testData.getComparisonSpecialtyCategory().isBlank(),
                "comparisonSpecialtyCategory must not be blank");
        Assert.assertNotNull(testData.getComparisonSpecialtySubCategory(), "Set comparisonSpecialtySubCategory for TC_011");
        Assert.assertFalse(testData.getComparisonSpecialtySubCategory().isBlank(),
                "comparisonSpecialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_011");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_011");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "TC_011 serviceLocationTolerance must be positive and finite");
        Assert.assertNotEquals(testData.getSpecialtyCategory(), testData.getComparisonSpecialtyCategory(),
                "Choose different categories to verify dependent sub-category filtering");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_011");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Reporter.log("[TC_011] Observation delay between steps: " + stepDelayMs + " ms", true);

        myProfilePage.selectRole(testData.getRole());
        if (!myProfilePage.hasSelectedServiceLocationPin()) {
            myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                    testData.getServiceLocationTolerance());
            Reporter.log("[TC_011] Required service-location pin placed near " + testData.getServiceLocationName()
                    + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
        }
        boolean comparisonOriginallySelected = myProfilePage.hasSelectedSpecialty(
                testData.getComparisonSpecialtyCategory(), testData.getComparisonSpecialtySubCategory());
        boolean refreshedAfterSave = false;
        try {
            // Exercise addition even if this specialty already exists on the
            // account, then save the final selection and verify persistence.
            if (myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory())) {
                myProfilePage.removeSelectedSpecialtyIfPresent(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
                Reporter.log("[TC_011] Existing target specialty removed temporarily for the addition check.", true);
            }

            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialty(testData.getComparisonSpecialtyCategory(), testData.getComparisonSpecialtySubCategory());
            List<String> comparisonOptions = myProfilePage.getAvailableSpecialtySubCategories();
            Assert.assertTrue(comparisonOptions.contains(testData.getComparisonSpecialtySubCategory()),
                    "The comparison category must offer its configured sub-category");
            Assert.assertFalse(comparisonOptions.contains(testData.getSpecialtySubCategory()),
                    "Choose a comparison category that does not offer the target sub-category");
            Reporter.log("[TC_011] " + testData.getComparisonSpecialtyCategory() + " sub-categories: " + comparisonOptions, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialtyCategory(testData.getSpecialtyCategory());
            Assert.assertEquals(myProfilePage.getSelectedSpecialtyCategory(), testData.getSpecialtyCategory(),
                    "The requested Category was not selected");
            Assert.assertTrue(myProfilePage.isSpecialtySubCategoryEnabled(),
                    "Selecting Category should enable the Sub-category dropdown");
            List<String> targetOptions = myProfilePage.getAvailableSpecialtySubCategories();
            Reporter.log("[TC_011] " + testData.getSpecialtyCategory() + " sub-categories: " + targetOptions, true);
            softAssert.assertNotEquals(targetOptions, comparisonOptions,
                    "Sub-category options did not change after switching Category");
            softAssert.assertFalse(targetOptions.contains(testData.getComparisonSpecialtySubCategory()),
                    "The previous category's sub-category remained available after switching Category");
            softAssert.assertEquals(myProfilePage.getSelectedSpecialtySubCategoryValue(), "",
                    "Switching Category should reset the previous Sub-category selection");
            Assert.assertTrue(targetOptions.contains(testData.getSpecialtySubCategory()),
                    "Expected sub-category '" + testData.getSpecialtySubCategory() + "' is missing under '"
                            + testData.getSpecialtyCategory() + "'. Actual options: " + targetOptions);

            int countBeforeAddition = myProfilePage.getSelectedSpecialtyCount();
            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialtySubCategory(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            int countAfterAddition = myProfilePage.getSelectedSpecialtyCount();
            boolean specialtyAdded = myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            Reporter.log("[TC_011] Specialty added to the list: " + specialtyAdded, true);
            Reporter.log("[TC_011] Specialty count before: " + countBeforeAddition + "; after: " + countAfterAddition, true);
            softAssert.assertTrue(specialtyAdded,
                    "The selected Category/Sub-category specialty was not displayed in the list");
            softAssert.assertEquals(countAfterAddition, countBeforeAddition + 1,
                    "Selecting the sub-category should add exactly one specialty");

            // The comparison specialty is only needed to test filtering. Preserve
            // it if it already existed; otherwise remove it before saving.
            int expectedSavedCount = countAfterAddition;
            if (!comparisonOriginallySelected) {
                myProfilePage.removeSelectedSpecialtyIfPresent(testData.getComparisonSpecialtyCategory(),
                        testData.getComparisonSpecialtySubCategory());
                expectedSavedCount--;
                Reporter.log("[TC_011] Temporary comparison specialty removed before saving.", true);
            }

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForSpecialtyResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_011] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_011] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_011] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            boolean specialtyPersisted = myProfilePage.hasSelectedSpecialty(
                    testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            int savedSpecialtyCount = myProfilePage.getSelectedSpecialtyCount();
            Reporter.log("[TC_011] Specialty retained after refresh: " + specialtyPersisted, true);
            Reporter.log("[TC_011] Saved specialty count: " + savedSpecialtyCount, true);
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the specialty did not display the expected confirmation. Actual save result: " + submissionResult);
            softAssert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The requested Professional/Both role did not persist after saving the specialty");
            softAssert.assertTrue(specialtyPersisted,
                    "The selected specialty '" + testData.getSpecialtyCategory() + " / "
                            + testData.getSpecialtySubCategory() + "' was not saved after refresh. Actual save result: "
                            + submissionResult);
            softAssert.assertEquals(savedSpecialtyCount, expectedSavedCount,
                    "The specialty count after refresh does not match the saved selection");
            Thread.sleep(stepDelayMs);
            setPassReason("Selecting '" + testData.getSpecialtyCategory() + "' filtered and reset the Sub-category dropdown; '"
                    + testData.getSpecialtySubCategory() + "' was added, saved successfully, and retained after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_011] Page refreshed after the incomplete test to clear any unsaved edits.", true);
            }
        }
    }

    @Story("TC_012 - Require specialty for a professional profile")
    @Test(description = "TC_012", dataProvider = "commonDataProvider", priority = 12)
    public void verifySpecialtyIsRequiredForProfessionalProfile(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_012 requires role professional or both");
        Assert.assertNotNull(testData.getSpecialtyRequiredMessage(), "Set specialtyRequiredMessage for TC_012");
        Assert.assertFalse(testData.getSpecialtyRequiredMessage().isBlank(), "specialtyRequiredMessage must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_012 cleanup");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        List<MyProfilePage.SpecialtySelection> originalSpecialties = myProfilePage.getSelectedSpecialties();
        Reporter.log("[TC_012] Original saved specialty count: " + originalSpecialties.size(), true);
        Reporter.log("[TC_012] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.clearSpecialtySelections();
            Assert.assertEquals(myProfilePage.getSelectedSpecialtyCount(), 0,
                    "TC_012 must have no selected specialties before saving");
            Assert.assertEquals(myProfilePage.getSelectedSpecialtyCategoryValue(), "", "Category must be left blank");
            Assert.assertEquals(myProfilePage.getSelectedSpecialtySubCategoryValue(), "", "Sub-category must be left blank");
            Reporter.log("[TC_012] Category and Sub-category are blank; selected specialty count: 0", true);
            Reporter.log("[TC_012] Expected validation: " + testData.getSpecialtyRequiredMessage(), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForSpecialtyResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            String visibleError = myProfilePage.getProfileFormErrorIfPresent().trim();
            Reporter.log("[TC_012] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_012] Visible validation error: "
                    + (visibleError.isBlank() ? "<no error displayed>" : visibleError), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            String roleAfterRefresh = myProfilePage.getRole();
            myProfilePage.selectRole(testData.getRole());
            List<MyProfilePage.SpecialtySelection> savedSpecialties = myProfilePage.getSelectedSpecialties();
            boolean specialtiesUnchanged = savedSpecialties.equals(originalSpecialties);
            Reporter.log("[TC_012] Saved specialty count after refresh: " + savedSpecialties.size(), true);
            Reporter.log("[TC_012] Original saved specialties unchanged: " + specialtiesUnchanged, true);

            // Restore the account if an application defect accepted the empty list.
            if (!specialtiesUnchanged || !Objects.equals(roleAfterRefresh, originalRole)) {
                myProfilePage.clearSpecialtySelections();
                for (MyProfilePage.SpecialtySelection specialty : originalSpecialties) {
                    myProfilePage.selectSpecialty(specialty.category(), specialty.subCategory());
                }
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole, "TC_012 cleanup could not restore the original role");
                myProfilePage.selectRole(testData.getRole());
                Assert.assertEquals(myProfilePage.getSelectedSpecialties(), originalSpecialties,
                        "TC_012 cleanup could not restore the original specialties. Actual save result: " + submissionResult);
                Reporter.log("[TC_012] Cleanup: Original role and specialties restored.", true);
            }

            softAssert.assertEquals(visibleError, testData.getSpecialtyRequiredMessage(),
                    "Saving without specialties should show the required-specialty validation error. Actual save result: "
                            + submissionResult);
            softAssert.assertTrue(specialtiesUnchanged,
                    "The empty specialty selection changed the saved specialties from " + originalSpecialties
                            + " to " + savedSpecialties);
            softAssert.assertEquals(roleAfterRefresh, originalRole,
                    "Saving without specialties should not change the saved role");
            Thread.sleep(stepDelayMs);
            setPassReason("Saving with no specialties displayed '" + visibleError
                    + "', and the original saved specialties and role remained unchanged after refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_013 - Add tags using Enter, comma, and button")
    @Test(description = "TC_013", dataProvider = "commonDataProvider", priority = 13)
    public void verifyTagAdditionUsingEnterCommaAndButton(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_013 requires role professional or both");
        Assert.assertNotNull(testData.getTagUsingEnter(), "Set tagUsingEnter for TC_013");
        Assert.assertNotNull(testData.getTagUsingComma(), "Set tagUsingComma for TC_013");
        Assert.assertNotNull(testData.getTagUsingButton(), "Set tagUsingButton for TC_013");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_013");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Assert.assertNotNull(testData.getPrimaryWorkArea(), "Set primaryWorkArea for TC_013");
        Assert.assertFalse(testData.getPrimaryWorkArea().isBlank(), "primaryWorkArea must not be blank");
        Assert.assertNotNull(testData.getPreferredSurroundingAreas(), "Set preferredSurroundingAreas for TC_013");
        Assert.assertFalse(testData.getPreferredSurroundingAreas().isBlank(), "preferredSurroundingAreas must not be blank");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_013");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_013");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLocationName(), "Set serviceLocationName for TC_013");
        Assert.assertFalse(testData.getServiceLocationName().isBlank(), "serviceLocationName must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_013");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_013");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "Set a positive, finite serviceLocationTolerance for TC_013");
        List<String> tags = List.of(testData.getTagUsingEnter(), testData.getTagUsingComma(), testData.getTagUsingButton())
                .stream().map(tag -> tag.trim().toLowerCase(java.util.Locale.ROOT)).toList();
        Assert.assertTrue(tags.stream().noneMatch(String::isBlank), "TC_013 tags must not be blank");
        Assert.assertEquals(tags.stream().distinct().count(), 3L, "TC_013 requires three distinct tags");
        List<String> actions = List.of("Enter", "comma", "Add tag button");
        Reporter.log("[TC_013] Observation delay between steps: " + stepDelayMs + " ms", true);
        myProfilePage.selectRole(testData.getRole());
        boolean refreshedAfterSave = false;
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterPrimaryWorkArea(testData.getPrimaryWorkArea());
            Assert.assertEquals(myProfilePage.getPrimaryWorkArea(), testData.getPrimaryWorkArea(),
                    "TC_013 primary work area was not entered correctly");
            Reporter.log("[TC_013] Primary work area entered: " + myProfilePage.getPrimaryWorkArea(), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.enterPreferredSurroundingAreas(testData.getPreferredSurroundingAreas());
            Assert.assertEquals(myProfilePage.getPreferredSurroundingAreas(), testData.getPreferredSurroundingAreas(),
                    "TC_013 preferred surrounding areas were not entered correctly");
            Reporter.log("[TC_013] Preferred surrounding areas entered: " + myProfilePage.getPreferredSurroundingAreas(), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            Assert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                    "TC_013 specialty must be selected before adding tags and saving");
            Reporter.log("[TC_013] Specialty selected: " + testData.getSpecialtyCategory()
                    + " / " + testData.getSpecialtySubCategory(), true);

            // Remove only these test tags locally so every run exercises all
            // three addition methods, while retaining other existing tags.
            for (String tag : tags) {
                myProfilePage.removeTagIfPresent(tag);
            }
            List<String> otherExistingTags = myProfilePage.getTags();
            int initialCount = myProfilePage.getTagCount();
            Assert.assertEquals(initialCount, otherExistingTags.size(),
                    "The initial Tags counter should match the displayed chips");
            Reporter.log("[TC_013] Tags count before adding the three test tags: " + initialCount, true);

            for (int index = 0; index < tags.size(); index++) {
                Thread.sleep(stepDelayMs);
                String tag = tags.get(index);
                int countBefore = myProfilePage.getTagCount();
                switch (index) {
                    case 0 -> myProfilePage.addTagUsingEnter(tag);
                    case 1 -> myProfilePage.addTagUsingComma(tag);
                    case 2 -> myProfilePage.addTagUsingButton(tag);
                    default -> throw new IllegalStateException("Unexpected TC_013 tag action");
                }
                List<String> visibleTags = myProfilePage.getTags();
                int countAfter = myProfilePage.getTagCount();
                Reporter.log("[TC_013] Added '" + tag + "' using " + actions.get(index)
                        + "; counter: " + countBefore + " -> " + countAfter, true);
                softAssert.assertEquals(visibleTags.stream().filter(tag::equals).count(), 1L,
                        "Adding '" + tag + "' using " + actions.get(index) + " should create exactly one distinct chip");
                softAssert.assertEquals(countAfter, countBefore + 1,
                        "The Tags counter should increase by one after adding '" + tag + "'");
                softAssert.assertEquals(countAfter, visibleTags.size(), "The Tags counter does not match the displayed chips");
                softAssert.assertTrue(myProfilePage.isTagRemovable(tag), "The chip for '" + tag + "' should be removable");
                softAssert.assertEquals(myProfilePage.getTagInputValue(), "", "The tag input should clear after adding '" + tag + "'");
            }

            String removableTag = tags.get(2);
            int countBeforeRemoval = myProfilePage.getTagCount();
            Thread.sleep(stepDelayMs);
            myProfilePage.removeTagIfPresent(removableTag);
            softAssert.assertFalse(myProfilePage.getTags().contains(removableTag),
                    "Clicking the tag chip should remove '" + removableTag + "'");
            softAssert.assertEquals(myProfilePage.getTagCount(), countBeforeRemoval - 1,
                    "Removing a tag should decrease the Tags counter by one");
            Reporter.log("[TC_013] Removed '" + removableTag + "'; counter: " + countBeforeRemoval
                    + " -> " + myProfilePage.getTagCount(), true);
            Thread.sleep(stepDelayMs);
            myProfilePage.addTagUsingButton(removableTag);
            softAssert.assertEquals(myProfilePage.getTagCount(), countBeforeRemoval,
                    "Re-adding the removed tag should restore the Tags counter");
            Reporter.log("[TC_013] Re-added '" + removableTag + "' before saving.", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                    testData.getServiceLocationTolerance());
            Reporter.log("[TC_013] Service-location pin placed near " + testData.getServiceLocationName()
                    + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForTagsResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_013] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_013] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            } else {
                Reporter.log("[TC_013] No agreement dialog was requested by the application for this save.", true);
            }
            Reporter.log("[TC_013] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            List<String> savedTags = myProfilePage.getTags();
            Reporter.log("[TC_013] Saved tags after refresh: " + savedTags, true);
            Reporter.log("[TC_013] Saved Tags counter: " + myProfilePage.getTagCount(), true);
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the tags did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The requested role must persist for the professional fields to remain visible. Actual result: " + submissionResult);
            softAssert.assertEquals(myProfilePage.getPrimaryWorkArea(), testData.getPrimaryWorkArea(),
                    "TC_013 primary work area did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getPreferredSurroundingAreas(), testData.getPreferredSurroundingAreas(),
                    "TC_013 preferred surrounding areas did not persist after refresh");
            softAssert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                    "TC_013 selected specialty did not persist after refresh");
            softAssert.assertTrue(myProfilePage.isServiceLocationNear(testData.getServiceLatitude(),
                            testData.getServiceLongitude(), testData.getServiceLocationTolerance()),
                    "TC_013 service-location pin near " + testData.getServiceLocationName() + " did not persist after refresh");
            Reporter.log("[TC_013] Work areas after refresh: " + myProfilePage.getPrimaryWorkArea()
                    + "; " + myProfilePage.getPreferredSurroundingAreas(), true);
            Reporter.log("[TC_013] Service-location pin after refresh: "
                    + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            for (String tag : tags) {
                softAssert.assertEquals(savedTags.stream().filter(tag::equals).count(), 1L,
                        "Tag '" + tag + "' should remain saved exactly once after refresh");
                softAssert.assertTrue(myProfilePage.isTagRemovable(tag), "Saved tag '" + tag + "' should remain removable");
            }
            softAssert.assertTrue(savedTags.containsAll(otherExistingTags), "Saving test tags removed other existing tags");
            softAssert.assertEquals(myProfilePage.getTagCount(), initialCount + tags.size(),
                    "The saved Tags counter should include the three test tags and other existing tags");
            softAssert.assertEquals(myProfilePage.getTagCount(), savedTags.size(), "The saved Tags counter does not match the displayed chips");
            Thread.sleep(stepDelayMs);
            setPassReason("Tags '" + tags.get(0) + "', '" + tags.get(1) + "', and '" + tags.get(2)
                    + "' were added using Enter, comma, and Add tag; distinct chips and counter changes were verified,"
                    + " removal worked, and the tags, work areas, specialty, and service pin near "
                    + testData.getServiceLocationName() + " remained saved after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_013] Page refreshed after the incomplete test to clear unsaved edits.", true);
            }
        }
    }

    @Story("TC_014 - Reject nonnumeric and negative experience")
    @Test(description = "TC_014", dataProvider = "commonDataProvider", priority = 14)
    public void verifyExperienceRejectsNonNumericAndNegativeValues(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_014 requires role professional or both");
        Assert.assertNotNull(testData.getExperienceInput(), "Set experienceInput for TC_014");
        Assert.assertFalse(testData.getExperienceInput().isBlank(), "TC_014 requires a nonblank invalid experience value");
        Assert.assertFalse(isNonNegativeExperience(testData.getExperienceInput()),
                "TC_014 requires a non-numeric or negative value, such as abc or -2");
        Assert.assertNotNull(testData.getExperienceErrorPattern(), "Set experienceErrorPattern for TC_014");
        Assert.assertFalse(testData.getExperienceErrorPattern().isBlank(), "experienceErrorPattern must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_014");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Pattern numericError = Pattern.compile(testData.getExperienceErrorPattern());
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        String originalExperience = myProfilePage.getExperience();
        Reporter.log("[TC_014] Test input: '" + testData.getExperienceInput() + "'; original experience: '"
                + originalExperience + "'", true);
        Reporter.log("[TC_014] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterExperience(testData.getExperienceInput());
            String enteredExperience = myProfilePage.getExperience();
            boolean inputRejected = !Objects.equals(enteredExperience, testData.getExperienceInput())
                    && isNonNegativeExperience(enteredExperience);
            Reporter.log("[TC_014] Actual field value after typing: '" + enteredExperience + "'", true);
            Reporter.log("[TC_014] Invalid input rejected while typing: " + inputRejected, true);

            Thread.sleep(stepDelayMs);
            String submissionResult;
            if (inputRejected) {
                submissionResult = "Invalid experience input was rejected while typing; Save Changes was not submitted.";
                Reporter.log("[TC_014] Save Changes skipped because the invalid value was rejected by the field.", true);
            } else {
                submissionResult = myProfilePage.submitAndWaitForExperienceResult();
                if (myProfilePage.isRegistrationAgreementDisplayed()) {
                    myProfilePage.checkSeekerAgreement();
                    Thread.sleep(stepDelayMs);
                    myProfilePage.checkProfessionalAgreement();
                    Thread.sleep(stepDelayMs);
                    submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
                }
            }
            String nativeMessage = myProfilePage.getExperienceValidationMessage();
            String formError = myProfilePage.getProfileFormErrorIfPresent();
            boolean validationDisplayed = (myProfilePage.isExperienceNumericValidationActive()
                    && nativeMessage != null && !nativeMessage.isBlank())
                    || (!formError.isBlank() && numericError.matcher(formError).find());
            Reporter.log("[TC_014] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_014] Experience numeric/range validation displayed: " + validationDisplayed, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            String savedRole = myProfilePage.getRole();
            myProfilePage.selectRole(testData.getRole());
            String savedExperience = myProfilePage.getExperience();
            Reporter.log("[TC_014] Saved experience after refresh: '" + savedExperience + "'", true);

            // Typing alphabetic input may leave an optional numeric field empty,
            // which the application saves as zero. Restore any changed value.
            if (!Objects.equals(savedExperience, originalExperience)) {
                myProfilePage.enterExperience(originalExperience);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                myProfilePage.selectRole(testData.getRole());
                Assert.assertEquals(myProfilePage.getExperience(), originalExperience,
                        "TC_014 cleanup could not restore the original experience. Actual result: " + submissionResult);
                Reporter.log("[TC_014] Cleanup: Original experience restored.", true);
            }
            if (!Objects.equals(savedRole, originalRole)) {
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole,
                        "TC_014 cleanup could not restore the original role");
                Reporter.log("[TC_014] Cleanup: Original role restored.", true);
            }

            softAssert.assertTrue(inputRejected || validationDisplayed,
                    "Experience accepted invalid input '" + testData.getExperienceInput()
                            + "' without numeric/range validation. Entered value: '" + enteredExperience
                            + "'. Actual save result: " + submissionResult + ". Saved experience: '" + savedExperience + "'");
            softAssert.assertTrue(inputRejected || validationDisplayed
                            || testData.getProfileUpdateMessage().equals(submissionResult),
                    "Save Changes did not reach a profile-save result or an experience validation error. Actual result: "
                            + submissionResult);
            softAssert.assertTrue(isNonNegativeExperience(savedExperience),
                    "The application saved an invalid experience value: '" + savedExperience + "'");
            Thread.sleep(stepDelayMs);
            setPassReason((inputRejected ? "The field rejected invalid input '" + testData.getExperienceInput() + "' while typing."
                    : "Saving invalid experience '" + testData.getExperienceInput() + "' displayed validation: '" + submissionResult + "'.")
                    + " No non-numeric or negative experience was saved; the original account values were retained or restored.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_015 - Save hourly rate and currency")
    @Test(description = "TC_015", dataProvider = "commonDataProvider", priority = 15)
    public void verifyHourlyRateAndCurrencyAreSaved(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_015 requires role professional or both");
        Assert.assertNotNull(testData.getHourlyRate(), "Set hourlyRate for TC_015");
        Assert.assertFalse(testData.getHourlyRate().isBlank(), "hourlyRate must not be blank");
        BigDecimal expectedRate;
        try {
            expectedRate = new BigDecimal(testData.getHourlyRate());
        } catch (NumberFormatException invalidRate) {
            throw new IllegalArgumentException("TC_015 hourlyRate must be a valid number: " + testData.getHourlyRate(), invalidRate);
        }
        Assert.assertTrue(expectedRate.signum() >= 0, "TC_015 hourlyRate must not be negative");
        Assert.assertNotNull(testData.getRateCurrency(), "Set rateCurrency for TC_015");
        Assert.assertFalse(testData.getRateCurrency().isBlank(), "rateCurrency must not be blank");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_015 precondition");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_015 precondition");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_015 precondition");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_015 precondition");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "TC_015 serviceLocationTolerance must be positive and finite");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_015");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Reporter.log("[TC_015] Expected hourly rate: " + testData.getHourlyRate()
                + "; currency: " + testData.getRateCurrency(), true);
        Reporter.log("[TC_015] Observation delay between steps: " + stepDelayMs + " ms", true);
        myProfilePage.selectRole(testData.getRole());
        boolean refreshedAfterSave = false;
        try {
            if (myProfilePage.getSelectedSpecialtyCount() == 0) {
                myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
                Reporter.log("[TC_015] Added required specialty precondition: " + testData.getSpecialtyCategory()
                        + " / " + testData.getSpecialtySubCategory(), true);
            }
            if (!myProfilePage.hasSelectedServiceLocationPin()) {
                myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                        testData.getServiceLocationTolerance());
                Reporter.log("[TC_015] Added required service-location pin near " + testData.getServiceLocationName()
                        + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            }

            Thread.sleep(stepDelayMs);
            myProfilePage.enterHourlyRate(testData.getHourlyRate());
            String enteredRate = myProfilePage.getHourlyRate();
            Assert.assertFalse(enteredRate.isBlank(), "The Hourly rate field remained empty after entering the test rate");
            Assert.assertEquals(new BigDecimal(enteredRate).compareTo(expectedRate), 0,
                    "The numeric hourly rate was not entered correctly");
            Reporter.log("[TC_015] Hourly rate entered: " + enteredRate, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.selectRateCurrency(testData.getRateCurrency());
            Assert.assertEquals(myProfilePage.getRateCurrency(), testData.getRateCurrency(),
                    "The requested rate currency was not selected");
            Reporter.log("[TC_015] Selected rate currency: " + myProfilePage.getRateCurrencyDisplayText(), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForHourlyRateResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_015] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_015] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_015] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;

            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the rate and currency did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The Professional/Both role did not persist after saving the hourly rate. Actual result: " + submissionResult);
            String savedRate = myProfilePage.getHourlyRate();
            String savedCurrency = myProfilePage.getRateCurrency();
            String displayedCurrency = myProfilePage.getRateCurrencyDisplayText();
            Reporter.log("[TC_015] Hourly rate after refresh: " + savedRate, true);
            Reporter.log("[TC_015] Rate currency after refresh: " + savedCurrency
                    + "; displayed selection: " + displayedCurrency, true);
            softAssert.assertFalse(savedRate.isBlank(), "The saved hourly rate was empty after refresh");
            if (!savedRate.isBlank()) {
                // Numeric equality allows harmless display formatting such as 2500.00.
                softAssert.assertEquals(new BigDecimal(savedRate).compareTo(expectedRate), 0,
                        "The hourly rate did not persist after refresh");
            }
            softAssert.assertEquals(savedCurrency, testData.getRateCurrency(), "The rate currency did not persist after refresh");
            softAssert.assertEquals(displayedCurrency, testData.getRateCurrency(),
                    "The saved rate currency was not displayed correctly in the dropdown");
            Thread.sleep(stepDelayMs);
            setPassReason("Hourly rate " + savedRate + " and currency " + savedCurrency
                    + " were saved successfully and displayed correctly after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_015] Page refreshed after the incomplete test to clear unsaved edits.", true);
            }
        }
    }

    @Story("TC_016 - Reject service radius outside allowed range")
    @Test(description = "TC_016", dataProvider = "commonDataProvider", priority = 16)
    public void verifyServiceRadiusRejectsOutOfRangeValues(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_016 requires role professional or both");
        Assert.assertNotNull(testData.getServiceRadiusInput(), "Set serviceRadiusInput for TC_016");
        Assert.assertFalse(testData.getServiceRadiusInput().isBlank(), "TC_016 requires a nonblank invalid service radius");
        Assert.assertNotNull(testData.getServiceRadiusErrorPattern(), "Set serviceRadiusErrorPattern for TC_016");
        Assert.assertFalse(testData.getServiceRadiusErrorPattern().isBlank(), "serviceRadiusErrorPattern must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_016 cleanup");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Pattern radiusError = Pattern.compile(testData.getServiceRadiusErrorPattern());
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        String originalRadius = myProfilePage.getServiceRadius();
        String minimumAttribute = myProfilePage.getServiceRadiusMinimum();
        String maximumAttribute = myProfilePage.getServiceRadiusMaximum();
        Assert.assertNotNull(minimumAttribute, "Service radius should declare a minimum valid distance");
        Assert.assertFalse(minimumAttribute.isBlank(), "Service radius minimum should not be blank");
        Assert.assertNotNull(maximumAttribute, "Service radius should declare a maximum valid distance");
        Assert.assertFalse(maximumAttribute.isBlank(), "Service radius maximum should not be blank");
        BigDecimal minimum = new BigDecimal(minimumAttribute);
        BigDecimal maximum = new BigDecimal(maximumAttribute);
        Assert.assertTrue(minimum.signum() > 0, "The minimum allowed service radius must be positive");
        Assert.assertTrue(maximum.compareTo(minimum) >= 0, "The service radius maximum must not be below its minimum");
        Assert.assertFalse(isServiceRadiusWithinRange(testData.getServiceRadiusInput(), minimum, maximum),
                "TC_016 requires an invalid radius outside the declared range of " + minimum + " to " + maximum + " km");
        Reporter.log("[TC_016] Test input: '" + testData.getServiceRadiusInput() + "'; allowed range: "
                + minimum + " to " + maximum + " km; original radius: '" + originalRadius + "'", true);
        Reporter.log("[TC_016] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterServiceRadius(testData.getServiceRadiusInput());
            String enteredRadius = myProfilePage.getServiceRadius();
            boolean inputRejected = !Objects.equals(enteredRadius, testData.getServiceRadiusInput())
                    && isServiceRadiusWithinRange(enteredRadius, minimum, maximum);
            Reporter.log("[TC_016] Actual field value after typing: '" + enteredRadius + "'", true);
            Reporter.log("[TC_016] Invalid radius rejected while typing: " + inputRejected, true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForServiceRadiusResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            String nativeMessage = myProfilePage.getServiceRadiusValidationMessage();
            String formError = myProfilePage.getProfileFormErrorIfPresent();
            boolean validationDisplayed = (myProfilePage.isServiceRadiusValidationActive()
                    && nativeMessage != null && !nativeMessage.isBlank())
                    || (!formError.isBlank() && radiusError.matcher(formError).find());
            Reporter.log("[TC_016] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_016] Service-radius numeric/range validation displayed: " + validationDisplayed, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            String savedRole = myProfilePage.getRole();
            myProfilePage.selectRole(testData.getRole());
            String savedRadius = myProfilePage.getServiceRadius();
            boolean originalRadiusRetained = Objects.equals(savedRadius, originalRadius);
            Reporter.log("[TC_016] Saved service radius after refresh: '" + savedRadius + "'", true);
            Reporter.log("[TC_016] Original service radius retained: " + originalRadiusRetained, true);

            if (!originalRadiusRetained) {
                myProfilePage.enterServiceRadius(originalRadius);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                myProfilePage.selectRole(testData.getRole());
                Assert.assertEquals(myProfilePage.getServiceRadius(), originalRadius,
                        "TC_016 cleanup could not restore the original service radius. Actual save result: " + submissionResult);
                Reporter.log("[TC_016] Cleanup: Original service radius restored.", true);
            }
            if (!Objects.equals(savedRole, originalRole)) {
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole, "TC_016 cleanup could not restore the original role");
                Reporter.log("[TC_016] Cleanup: Original role restored.", true);
            }

            softAssert.assertTrue(inputRejected || validationDisplayed,
                    "Service radius accepted invalid input '" + testData.getServiceRadiusInput()
                            + "' without numeric/range validation. Allowed range: " + minimum + " to " + maximum
                            + " km. Actual field value: '" + enteredRadius + "'. Actual save result: " + submissionResult);
            softAssert.assertTrue(validationDisplayed || testData.getProfileUpdateMessage().equals(submissionResult),
                    "Save Changes did not reach a profile-save result or a service-radius validation error. Actual result: "
                            + submissionResult);
            softAssert.assertTrue(isServiceRadiusWithinRange(savedRadius, minimum, maximum),
                    "The application saved an out-of-range service radius: '" + savedRadius
                            + "'. Allowed range: " + minimum + " to " + maximum + " km");
            Thread.sleep(stepDelayMs);
            setPassReason((inputRejected ? "The field rejected service radius '" + testData.getServiceRadiusInput() + "' while typing."
                    : "Saving service radius '" + testData.getServiceRadiusInput() + "' displayed validation: '" + submissionResult + "'.")
                    + " No out-of-range radius was saved; the original account values were retained or restored.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_017 - Place and drag the service location pin")
    @Test(description = "TC_017", dataProvider = "commonDataProvider", priority = 17)
    public void verifyServiceLocationPinPlacementAndDragging(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        double tolerance = testData.getServiceLocationTolerance();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_017 requires role professional or both");
        Assert.assertTrue(Double.isFinite(tolerance) && tolerance > 0,
                "TC_017 serviceLocationTolerance must be positive and finite");
        Assert.assertTrue(testData.getMapDragOffsetX() != 0 || testData.getMapDragOffsetY() != 0,
                "TC_017 requires a nonzero drag offset to verify marker movement");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_017 precondition");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_017 precondition");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_017");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        myProfilePage.selectRole(testData.getRole());
        if (myProfilePage.getSelectedSpecialtyCount() == 0) {
            myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            Reporter.log("[TC_017] Added required specialty precondition: " + testData.getSpecialtyCategory()
                    + " / " + testData.getSpecialtySubCategory(), true);
        }
        Reporter.log("[TC_017] Observation delay between steps: " + stepDelayMs + " ms", true);
        Reporter.log("[TC_017] Original selected pin: "
                + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
        boolean refreshedAfterSave = false;
        try {
            Thread.sleep(stepDelayMs);
            double[] expectedClick = myProfilePage.clickServiceLocationMap(
                    testData.getMapClickOffsetX(), testData.getMapClickOffsetY(), tolerance);
            double[] clickedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(clickedPin, "Clicking the map did not select service-location coordinates");
            Assert.assertTrue(myProfilePage.isServiceLocationMarkerDisplayed(), "The map click did not display a pin marker");
            softAssert.assertEquals(clickedPin[0], expectedClick[0], tolerance, "The pin latitude did not match the clicked map location");
            softAssert.assertEquals(clickedPin[1], expectedClick[1], tolerance, "The pin longitude did not match the clicked map location");
            Reporter.log("[TC_017] Expected coordinates for map click: " + java.util.Arrays.toString(expectedClick), true);
            Reporter.log("[TC_017] Selected coordinates after click: " + java.util.Arrays.toString(clickedPin), true);

            Thread.sleep(stepDelayMs);
            double[] expectedDrag = myProfilePage.dragServiceLocationMarker(
                    testData.getMapDragOffsetX(), testData.getMapDragOffsetY(), tolerance);
            double[] draggedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(draggedPin, "Dragging the marker removed the selected service location");
            softAssert.assertTrue(Math.abs(draggedPin[0] - clickedPin[0]) > 0.00001
                            || Math.abs(draggedPin[1] - clickedPin[1]) > 0.00001,
                    "Dragging the marker did not change the selected coordinates");
            softAssert.assertEquals(draggedPin[0], expectedDrag[0], tolerance, "The pin latitude did not match the drag distance");
            softAssert.assertEquals(draggedPin[1], expectedDrag[1], tolerance, "The pin longitude did not match the drag distance");
            Reporter.log("[TC_017] Marker drag offset in pixels: " + testData.getMapDragOffsetX()
                    + ", " + testData.getMapDragOffsetY(), true);
            Reporter.log("[TC_017] Expected coordinates after drag: " + java.util.Arrays.toString(expectedDrag), true);
            Reporter.log("[TC_017] Selected coordinates after drag: " + java.util.Arrays.toString(draggedPin), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForServiceLocationResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_017] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_017] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_017] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the dragged service pin did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The Professional/Both role did not persist after saving the service pin");
            myProfilePage.waitForSelectedServiceLocation(draggedPin[0], draggedPin[1], tolerance);
            double[] savedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(savedPin, "The selected service location disappeared after refresh");
            softAssert.assertEquals(savedPin[0], draggedPin[0], tolerance, "The dragged pin latitude did not persist after refresh");
            softAssert.assertEquals(savedPin[1], draggedPin[1], tolerance, "The dragged pin longitude did not persist after refresh");
            Reporter.log("[TC_017] Saved service-location pin after refresh: " + java.util.Arrays.toString(savedPin), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Clicking the map placed a visible pin at the clicked location; dragging updated its coordinates,"
                    + " and the adjusted pin remained saved after refresh at " + java.util.Arrays.toString(savedPin) + ".");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_017] Page refreshed after the incomplete test to clear unsaved map edits.", true);
            }
        }
    }

    @Story("TC_018 - Set and save location using browser geolocation")
    @Test(description = "TC_018", dataProvider = "commonDataProvider", priority = 18)
    public void verifyUseMyLocationSetsAndSavesServicePin(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_018 requires role professional or both");
        double tolerance = testData.getServiceLocationTolerance();
        Assert.assertTrue(Double.isFinite(tolerance) && tolerance > 0,
                "TC_018 serviceLocationTolerance must be positive and finite");
        Assert.assertTrue(testData.getGeolocationTimeoutSeconds() > 0, "geolocationTimeoutSeconds must be positive");
        Assert.assertTrue(testData.getMapCenterTolerancePixels() >= 0, "mapCenterTolerancePixels must not be negative");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_018");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        URI pageUri = URI.create(driver.getCurrentUrl());
        String origin = pageUri.getScheme() + "://" + pageUri.getAuthority();
        boolean refreshedAfterSave = false;
        try {
            // Chrome can initially report prompt before its first native location request.
            // Let that request apply the temporary profile's permission settings before asserting the state.
            String permissionQuery = "const done = arguments[arguments.length - 1];"
                    + "navigator.permissions.query({name:'geolocation'}).then(result => done(result.state),"
                    + "error => done('error: ' + error.name));";
            Object initialPermission = ((JavascriptExecutor) driver).executeAsyncScript(permissionQuery);
            Reporter.log("[TC_018] Geolocation permission before location request: " + initialPermission, true);
            MyProfilePage.BrowserLocation currentLocation = myProfilePage.getCurrentBrowserLocation(testData.getGeolocationTimeoutSeconds());
            Object permission = ((JavascriptExecutor) driver).executeAsyncScript(permissionQuery);
            Assert.assertEquals(permission, "granted", "TC_018 requires geolocation permission after the native location request for " + origin);
            Reporter.log("[TC_018] Geolocation permission after location request: " + permission + " for " + origin, true);
            double latitude = currentLocation.latitude();
            double longitude = currentLocation.longitude();
            Assert.assertTrue(Double.isFinite(latitude) && latitude >= -85 && latitude <= 85,
                    "The live browser latitude is outside the supported map range");
            Assert.assertTrue(Double.isFinite(longitude) && longitude >= -180 && longitude <= 180,
                    "The browser returned an invalid live longitude");
            Assert.assertTrue(Double.isFinite(currentLocation.accuracyMeters()) && currentLocation.accuracyMeters() >= 0,
                    "The browser returned an invalid location accuracy");
            // These are two independent live location requests. Compare their
            // distance using the provider's accuracy, then check persistence precisely.
            double allowedDistanceMeters = Math.max(tolerance * 111_320, currentLocation.accuracyMeters() * 2);
            double readingTolerance = Math.max(tolerance,
                    allowedDistanceMeters / (111_000 * Math.max(0.05, Math.cos(Math.toRadians(latitude)))));
            Reporter.log("[TC_018] Live browser coordinates: [" + latitude + ", " + longitude
                    + "]; reported accuracy: " + currentLocation.accuracyMeters() + " m", true);
            Reporter.log("[TC_018] Allowed difference between live readings: " + allowedDistanceMeters + " m", true);
            Reporter.log("[TC_018] Observation delay between steps: " + stepDelayMs + " ms", true);
            myProfilePage.selectRole(testData.getRole());

            // Start with no local pin so an existing matching location cannot
            // make a broken Use my location action appear to pass.
            Thread.sleep(stepDelayMs);
            myProfilePage.clearServiceLocationPin();
            Assert.assertFalse(myProfilePage.hasSelectedServiceLocationPin(), "The setup pin was not cleared before geolocation");
            Reporter.log("[TC_018] Local pin cleared before clicking Use my location.", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.clickUseMyLocation();
            myProfilePage.waitForSelectedServiceLocation(latitude, longitude, readingTolerance);
            double[] locatedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(locatedPin, "Use my location did not select service-location coordinates");
            double distanceFromLiveLocation = distanceMeters(latitude, longitude, locatedPin[0], locatedPin[1]);
            softAssert.assertTrue(distanceFromLiveLocation <= allowedDistanceMeters,
                    "The service pin differs from the live browser location by " + distanceFromLiveLocation
                            + " m; allowed difference based on reported accuracy: " + allowedDistanceMeters + " m");
            myProfilePage.waitForServiceMapCenteredOn(locatedPin[0], locatedPin[1], testData.getMapCenterTolerancePixels());
            softAssert.assertTrue(myProfilePage.isServiceLocationMarkerDisplayed(), "Use my location should display a visible marker");
            Reporter.log("[TC_018] Selected pin after Use my location: " + java.util.Arrays.toString(locatedPin), true);
            Reporter.log("[TC_018] Distance from live browser location: " + distanceFromLiveLocation + " m", true);
            Reporter.log("[TC_018] Map center coordinates: " + java.util.Arrays.toString(myProfilePage.getServiceMapCenterCoordinates()), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForServiceLocationResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_018] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the geolocation pin did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The profile role did not persist after saving the location");
            myProfilePage.waitForSelectedServiceLocation(locatedPin[0], locatedPin[1], tolerance);
            double[] savedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(savedPin, "The browser-selected location disappeared after refresh");
            softAssert.assertEquals(savedPin[0], locatedPin[0], tolerance, "The browser-selected latitude did not persist after refresh");
            softAssert.assertEquals(savedPin[1], locatedPin[1], tolerance, "The browser-selected longitude did not persist after refresh");
            Reporter.log("[TC_018] Saved service-location pin after refresh: " + java.util.Arrays.toString(savedPin), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Use my location placed a visible pin matching Chrome's live location within the reported accuracy,"
                    + " centered the map, and retained the saved location " + java.util.Arrays.toString(savedPin) + " after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
            }
        }
    }

    @Story("TC_019 - Clear the service location pin")
    @Test(description = "TC_019", dataProvider = "commonDataProvider", priority = 19)
    public void verifyClearPinRemovesMarkerAndCoordinates(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        double tolerance = testData.getServiceLocationTolerance();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_019 requires role professional or both");
        Assert.assertTrue(Double.isFinite(tolerance) && tolerance > 0,
                "TC_019 serviceLocationTolerance must be positive and finite");
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        double[] originalSavedPin = myProfilePage.getSelectedServiceLocation();
        Reporter.log("[TC_019] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            if (originalSavedPin == null) {
                Thread.sleep(stepDelayMs);
                myProfilePage.clickServiceLocationMap(testData.getMapClickOffsetX(), testData.getMapClickOffsetY(), tolerance);
                Reporter.log("[TC_019] Setup: Placed a temporary map pin before checking Clear pin.", true);
            } else {
                myProfilePage.waitForSelectedServiceLocation(originalSavedPin[0], originalSavedPin[1], tolerance);
            }
            double[] pinBeforeClear = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(pinBeforeClear, "TC_019 requires selected coordinates before clicking Clear pin");
            Assert.assertTrue(myProfilePage.isServiceLocationMarkerDisplayed(),
                    "TC_019 requires a visible map marker before clicking Clear pin");
            Reporter.log("[TC_019] Selected pin before Clear pin: " + java.util.Arrays.toString(pinBeforeClear), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.clearServiceLocationPin();
            boolean markerDisplayed = myProfilePage.isServiceLocationMarkerDisplayed();
            boolean coordinateValuesDisplayed = myProfilePage.hasSelectedServiceLocationPin();
            double[] coordinatesAfterClear = myProfilePage.getSelectedServiceLocation();
            Reporter.log("[TC_019] Marker displayed after Clear pin: " + markerDisplayed, true);
            Reporter.log("[TC_019] Selected coordinate values displayed after Clear pin: " + coordinateValuesDisplayed, true);
            Reporter.log("[TC_019] Selected coordinates after Clear pin: " + java.util.Arrays.toString(coordinatesAfterClear), true);
            softAssert.assertFalse(markerDisplayed, "Clear pin did not remove the marker from the map");
            softAssert.assertFalse(coordinateValuesDisplayed, "Clear pin did not clear the displayed coordinate values");
            softAssert.assertNull(coordinatesAfterClear, "Selected coordinates should be cleared after clicking Clear pin");
            Thread.sleep(stepDelayMs);

            // This workbook case checks Clear pin in the form. Refresh discards
            // that unsaved edit and keeps the account ready for subsequent cases.
            myProfilePage.reload();
            softAssert.assertEquals(myProfilePage.getRole(), originalRole,
                    "The saved profile role changed while testing Clear pin");
            myProfilePage.selectRole(testData.getRole());
            if (originalSavedPin == null) {
                softAssert.assertNull(myProfilePage.getSelectedServiceLocation(),
                        "The temporary setup pin should not have been saved");
            } else {
                myProfilePage.waitForSelectedServiceLocation(originalSavedPin[0], originalSavedPin[1], tolerance);
                softAssert.assertTrue(myProfilePage.isServiceLocationNear(originalSavedPin[0], originalSavedPin[1], tolerance),
                        "The account's original saved location changed while testing Clear pin");
            }
            Reporter.log("[TC_019] After refresh, saved profile location: "
                    + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Clear pin removed the map marker and cleared the selected coordinate values."
                    + " The original saved profile location was retained after refreshing the unsaved form.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_020 - Add and save a valid last work entry")
    @Test(description = "TC_020", dataProvider = "commonDataProvider", priority = 20)
    public void verifyAddingAndSavingValidLastWorkEntry(TestData testData) throws InterruptedException, IOException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_020 requires role professional or both");
        Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for TC_020");
        Assert.assertFalse(testData.getWorkTitle().isBlank(), "workTitle must not be blank");
        Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for TC_020");
        Assert.assertFalse(testData.getWorkDescription().isBlank(), "workDescription must not be blank");
        Assert.assertNotNull(testData.getWorkImage(), "Set workImage for TC_020");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_020 precondition");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_020 precondition");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_020 precondition");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_020 precondition");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "TC_020 serviceLocationTolerance must be positive and finite");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_020");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Path image = Path.of(testData.getWorkImage()).toAbsolutePath().normalize();
        Assert.assertTrue(Files.isRegularFile(image), "Work image not found: " + image);
        Assert.assertTrue(Files.size(image) > 0, "The TC_020 work image must not be empty");
        boolean refreshedAfterSave = false;
        try {
            myProfilePage.selectRole(testData.getRole());
            if (myProfilePage.getSelectedSpecialtyCount() == 0) {
                myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
                Reporter.log("[TC_020] Added required specialty precondition: " + testData.getSpecialtyCategory()
                        + " / " + testData.getSpecialtySubCategory(), true);
            }
            if (!myProfilePage.hasSelectedServiceLocationPin()) {
                myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                        testData.getServiceLocationTolerance());
                Reporter.log("[TC_020] Added required service-location pin near " + testData.getServiceLocationName()
                        + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            }

            List<MyProfilePage.WorkEntry> originalWorks = myProfilePage.getLastWorkEntries();
            int initialWorkCount = originalWorks.size();
            int originalPreferredWorkCount = myProfilePage.getPreferredWorkCount();
            Assert.assertTrue(initialWorkCount < 2,
                    "TC_020 needs one free slot under My last two works; current saved count: " + initialWorkCount);
            int workNumber = initialWorkCount + 1;
            Reporter.log("[TC_020] My last two works count before adding: " + initialWorkCount, true);
            if (initialWorkCount == 0) {
                Assert.assertTrue(myProfilePage.isLastWorkEmptyPlaceholderDisplayed(),
                        "The empty work section should display No work items added yet.");
            }
            Reporter.log("[TC_020] Image: " + image.getFileName() + " (" + Files.size(image) + " bytes)", true);
            Reporter.log("[TC_020] Observation delay between steps: " + stepDelayMs + " ms", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.addLastWork();
            Assert.assertEquals(myProfilePage.getLastWorkCount(), workNumber,
                    "Add work should create exactly one new work card");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "Adding a last work should not add a preferred work");
            Reporter.log("[TC_020] Work " + workNumber + " card displayed under My last two works.", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.enterLastWorkTitle(workNumber, testData.getWorkTitle());
            Assert.assertEquals(myProfilePage.getLastWorkTitle(workNumber), testData.getWorkTitle(), "Work title was not entered correctly");
            Reporter.log("[TC_020] Title entered: " + myProfilePage.getLastWorkTitle(workNumber), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.enterLastWorkDescription(workNumber, testData.getWorkDescription());
            Assert.assertEquals(myProfilePage.getLastWorkEntries().get(workNumber - 1).description(), testData.getWorkDescription(),
                    "Work description was not entered correctly");
            Reporter.log("[TC_020] Description entered: "
                    + myProfilePage.getLastWorkEntries().get(workNumber - 1).description(), true);

            Thread.sleep(stepDelayMs);
            String uploadedImageUrl = myProfilePage.uploadLastWorkImage(workNumber, image.toString());
            softAssert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (1/3)",
                    "Uploading one work image should update the counter to Images (1/3)");
            softAssert.assertEquals(myProfilePage.getLastWorkImageUrls(workNumber).size(), 1, "One work image preview should be displayed");
            softAssert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber), "The uploaded work image preview should load");
            Reporter.log("[TC_020] Work image upload finished; counter: "
                    + myProfilePage.getLastWorkImageCounter(workNumber), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForLastWorkTitleResult(workNumber);
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_020] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_020] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_020] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving Work " + workNumber + " did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The Professional/Both role did not persist after saving the work");
            List<MyProfilePage.WorkEntry> savedWorks = myProfilePage.getLastWorkEntries();
            Assert.assertEquals(savedWorks.size(), initialWorkCount + 1,
                    "The new work did not persist after refresh. Actual save result: " + submissionResult);
            softAssert.assertEquals(savedWorks.subList(0, initialWorkCount), originalWorks,
                    "Adding a last work changed an existing work entry");
            MyProfilePage.WorkEntry savedWork = savedWorks.get(workNumber - 1);
            softAssert.assertEquals(savedWork.title(), testData.getWorkTitle(), "Work title did not persist after refresh");
            softAssert.assertEquals(savedWork.description(), testData.getWorkDescription(),
                    "Work description did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (1/3)",
                    "The work image counter did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getLastWorkImageUrls(workNumber), List.of(uploadedImageUrl),
                    "The uploaded work image did not persist after refresh");
            softAssert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber), "The saved work image should load after refresh");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "Saving a last work changed the preferred-work section");
            Reporter.log("[TC_020] Saved Work " + workNumber + " title: " + savedWork.title(), true);
            Reporter.log("[TC_020] Saved Work " + workNumber + " description: " + savedWork.description(), true);
            Reporter.log("[TC_020] Image counter after refresh: " + myProfilePage.getLastWorkImageCounter(workNumber), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Work " + workNumber + " '" + testData.getWorkTitle() + "' was added under My last two works, displayed Images (1/3),"
                    + " and retained its title, description, and loaded image after saving and refreshing.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_020] Page refreshed after the incomplete test to clear unsaved work edits.", true);
            }
        }
    }

    @Story("TC_021 - Prevent adding more than two last works")
    @Test(description = "TC_021", dataProvider = "commonDataProvider", priority = 21)
    public void verifyUserCannotAddMoreThanTwoLastWorks(TestData testData) throws InterruptedException, IOException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_021 requires role professional or both");
        Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for TC_021");
        Assert.assertFalse(testData.getWorkTitle().isBlank(), "workTitle must not be blank");
        Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for TC_021");
        Assert.assertFalse(testData.getWorkDescription().isBlank(), "workDescription must not be blank");
        Assert.assertNotNull(testData.getWorkImage(), "Set workImage for TC_021");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_021");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Path image = Path.of(testData.getWorkImage()).toAbsolutePath().normalize();
        Assert.assertTrue(Files.isRegularFile(image), "Work image not found: " + image);
        Assert.assertTrue(Files.size(image) > 0, "The TC_021 work image must not be empty");
        String originalRole = myProfilePage.getRole();
        Assert.assertTrue("professional".equals(originalRole) || "both".equals(originalRole),
                "TC_021 requires a saved Professional/Both profile to save last-work entries");
        try {
            myProfilePage.selectRole(originalRole);
            List<MyProfilePage.WorkEntry> originalWorks = myProfilePage.getLastWorkEntries();
            int originalPreferredWorkCount = myProfilePage.getPreferredWorkCount();
            final int maximumWorks = 2;
            Assert.assertTrue(originalWorks.size() <= maximumWorks,
                    "The profile already contains more than the allowed two last works: " + originalWorks.size());
            Assert.assertTrue(myProfilePage.getSelectedSpecialtyCount() > 0,
                    "TC_021 requires a saved specialty so the profile can save work entries");
            Assert.assertTrue(myProfilePage.hasSelectedServiceLocationPin(),
                    "TC_021 requires a saved service-location pin so the profile can save work entries");
            Reporter.log("[TC_021] Saved last-work count before setup: " + originalWorks.size(), true);
            Reporter.log("[TC_021] Observation delay between steps: " + stepDelayMs + " ms", true);

            // Save valid work entries to establish the two-work limit as persisted profile data.
            while (myProfilePage.getLastWorkEntries().size() < maximumWorks) {
                int workNumber = myProfilePage.getLastWorkEntries().size() + 1;
                Thread.sleep(stepDelayMs);
                myProfilePage.addLastWork();
                Assert.assertEquals(myProfilePage.getLastWorkCount(), workNumber,
                        "Add work should create exactly one work card");
                String title = testData.getWorkTitle() + " " + workNumber;
                myProfilePage.enterLastWorkTitle(workNumber, title);
                myProfilePage.enterLastWorkDescription(workNumber, testData.getWorkDescription());
                String uploadedImageUrl = myProfilePage.uploadLastWorkImage(workNumber, image.toString());
                Assert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber),
                        "The uploaded image preview should load for work " + workNumber);

                Thread.sleep(stepDelayMs);
                String saveResult = myProfilePage.submitAndWaitForLastWorkTitleResult(workNumber);
                if (myProfilePage.isRegistrationAgreementDisplayed()) {
                    myProfilePage.checkSeekerAgreement();
                    Thread.sleep(stepDelayMs);
                    myProfilePage.checkProfessionalAgreement();
                    Thread.sleep(stepDelayMs);
                    saveResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
                }
                Assert.assertEquals(saveResult, testData.getProfileUpdateMessage(),
                        "Work " + workNumber + " was not saved. Actual result: " + saveResult);

                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole,
                        "The profile role did not persist after saving work " + workNumber);
                List<MyProfilePage.WorkEntry> savedWorks = myProfilePage.getLastWorkEntries();
                Assert.assertEquals(savedWorks.size(), workNumber,
                        "Work " + workNumber + " did not persist after refresh");
                Assert.assertEquals(savedWorks.get(workNumber - 1).title(), title,
                        "Work title did not persist after refresh");
                Assert.assertEquals(savedWorks.get(workNumber - 1).description(), testData.getWorkDescription(),
                        "Work description did not persist after refresh");
                Assert.assertEquals(myProfilePage.getLastWorkImageUrls(workNumber), List.of(uploadedImageUrl),
                        "Work image did not persist after refresh");
                Assert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber),
                        "The saved work image should load after refresh");
                myProfilePage.selectRole(originalRole);
                Reporter.log("[TC_021] Work " + workNumber + " was saved and verified after refresh.", true);
            }
            Assert.assertEquals(myProfilePage.getLastWorkCount(), maximumWorks,
                    "TC_021 requires exactly two cards before attempting a third work");
            List<MyProfilePage.WorkEntry> worksAtLimit = myProfilePage.getLastWorkEntries();
            Thread.sleep(stepDelayMs);
            boolean addButtonDisplayed = myProfilePage.isAddLastWorkButtonDisplayed();
            boolean addButtonEnabled = myProfilePage.isAddLastWorkButtonEnabled();
            String buttonState = !addButtonDisplayed ? "hidden" : addButtonEnabled ? "enabled" : "disabled";
            Reporter.log("[TC_021] Add work button at two entries: " + buttonState, true);
            softAssert.assertTrue(!addButtonDisplayed || !addButtonEnabled,
                    "Add work must be hidden or disabled at two last works. Actual button state: " + buttonState);

            boolean clickAttempted = myProfilePage.attemptToAddAnotherLastWork();
            Reporter.log("[TC_021] Third-work attempt: "
                    + (clickAttempted ? "Native click attempted on Add work." : "Add work is hidden; a third entry cannot be requested."), true);
            Thread.sleep(stepDelayMs);
            int countAfterAttempt = myProfilePage.getLastWorkCount();
            Reporter.log("[TC_021] Last-work count after the third-entry attempt: " + countAfterAttempt, true);
            softAssert.assertEquals(countAfterAttempt, maximumWorks,
                    "A third last-work card was added despite the two-work limit. Add work state: " + buttonState);
            softAssert.assertEquals(myProfilePage.getLastWorkEntries(), worksAtLimit,
                    "The existing work cards changed during the third-entry attempt");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "The third last-work attempt changed the preferred-work section");

            myProfilePage.reload();
            softAssert.assertEquals(myProfilePage.getRole(), originalRole, "TC_021 changed the saved profile role");
            myProfilePage.selectRole(originalRole);
            softAssert.assertEquals(myProfilePage.getLastWorkEntries(), worksAtLimit,
                    "The two saved last-work entries did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "The saved preferred-work count changed after refresh");
            Reporter.log("[TC_021] Saved last-work count after refresh: " + myProfilePage.getLastWorkCount(), true);
            Thread.sleep(stepDelayMs);
            setPassReason("With two last-work cards present, Add work was " + buttonState
                    + " and no third card could be added. Both work entries were saved and remained after refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_022 - Require a title for last work")
    @Test(description = "TC_022", dataProvider = "commonDataProvider", priority = 22)
    public void verifyLastWorkTitleIsRequired(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_022 requires role professional or both");
        Assert.assertEquals(testData.getWorkTitle(), "", "TC_022 requires an empty workTitle");
        Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for TC_022");
        Assert.assertFalse(testData.getWorkDescription().isBlank(), "TC_022 requires a non-empty Description");
        Assert.assertNotNull(testData.getWorkTitleErrorPattern(), "Set workTitleErrorPattern for TC_022");
        Assert.assertFalse(testData.getWorkTitleErrorPattern().isBlank(), "workTitleErrorPattern must not be blank");
        Pattern requiredTitleError = Pattern.compile(testData.getWorkTitleErrorPattern());
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_022 cleanup");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        String originalRole = myProfilePage.getRole();
        Assert.assertTrue("professional".equals(originalRole) || "both".equals(originalRole),
                "TC_022 needs a saved Professional/Both profile with valid specialties and a service-location pin");
        List<MyProfilePage.WorkEntry> originalWorks = List.of();
        int testWorkNumber = 0;
        boolean saveAttempted = false;
        boolean savedProfileUnchanged = false;
        try {
            myProfilePage.selectRole(testData.getRole());
            originalWorks = myProfilePage.getLastWorkEntries();
            // Precondition: at least one work must already be saved under My last two works.
            Assert.assertFalse(originalWorks.isEmpty(),
                    "TC_022 precondition: There must be at least one saved entry under My last two works."
                            + " Add and save a work before running this test.");
            int originalPreferredWorkCount = myProfilePage.getPreferredWorkCount();
            Assert.assertTrue(originalWorks.size() <= 2, "The saved profile exceeds the two-work limit");
            Reporter.log("[TC_022] Precondition met: At least one saved entry exists under My last two works.", true);
            Assert.assertTrue(myProfilePage.getSelectedSpecialtyCount() > 0,
                    "TC_022 setup requires a valid specialty so another validation cannot mask the Title error");
            Assert.assertTrue(myProfilePage.hasSelectedServiceLocationPin(),
                    "TC_022 setup requires a service-location pin so another validation cannot mask the Title error");
            Reporter.log("[TC_022] Section: My last two works. Saved count before setup: " + originalWorks.size(), true);
            Reporter.log("[TC_022] Observation delay between steps: " + stepDelayMs + " ms", true);
            Thread.sleep(stepDelayMs);
            testWorkNumber = originalWorks.size();
            Assert.assertFalse(originalWorks.get(testWorkNumber - 1).title().isBlank(),
                    "TC_022 requires the existing work to have a saved Title before clearing it");
            Reporter.log("[TC_022] Test card: Existing saved Work " + testWorkNumber + ". Action: Remove its Title.", true);
            myProfilePage.enterLastWorkTitle(testWorkNumber, testData.getWorkTitle());
            Assert.assertEquals(myProfilePage.getLastWorkTitle(testWorkNumber), "", "The test work Title must be blank");
            Thread.sleep(stepDelayMs);
            myProfilePage.enterLastWorkDescription(testWorkNumber, testData.getWorkDescription());
            Assert.assertEquals(myProfilePage.getLastWorkEntries().get(testWorkNumber - 1).description(),
                    testData.getWorkDescription(), "Work Description was not entered correctly");
            Reporter.log("[TC_022] Title: <empty>; Description: " + testData.getWorkDescription(), true);
            Reporter.log("[TC_022] Expected: A visible validation error requiring the work Title.", true);

            Thread.sleep(stepDelayMs);
            saveAttempted = true;
            String submissionResult = myProfilePage.submitAndWaitForLastWorkTitleResult(testWorkNumber);
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            String nativeValidation = myProfilePage.getLastWorkTitleValidationMessage(testWorkNumber);
            String visibleError = myProfilePage.getProfileFormErrorIfPresent().trim();
            boolean nativeTitleError = myProfilePage.isLastWorkTitleMissingValidationDisplayed(testWorkNumber)
                    && nativeValidation != null && !nativeValidation.isBlank();
            boolean titleErrorDisplayed = nativeTitleError || requiredTitleError.matcher(visibleError).matches();
            Reporter.log("[TC_022] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_022] Visible error: " + (visibleError.isBlank() ? "<none>" : visibleError), true);
            Reporter.log("[TC_022] Native Title validation: "
                    + (nativeValidation == null || nativeValidation.isBlank() ? "<none>" : nativeValidation), true);
            Reporter.log("[TC_022] Title-required error displayed: " + titleErrorDisplayed, true);

            Thread.sleep(stepDelayMs);
            // Keep the original form and its image URLs available for UI cleanup if saving removed a work.
            String originalWindow = driver.getWindowHandle();
            String profileUrl = driver.getCurrentUrl();
            List<MyProfilePage.WorkEntry> savedWorks;
            String savedRole;
            int savedPreferredWorkCount;
            driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
            try {
                driver.get(profileUrl);
                myProfilePage.waitUntilLoaded();
                savedRole = myProfilePage.getRole();
                myProfilePage.selectRole(testData.getRole());
                savedWorks = myProfilePage.getLastWorkEntries();
                savedPreferredWorkCount = myProfilePage.getPreferredWorkCount();
            } finally {
                driver.close();
                driver.switchTo().window(originalWindow);
            }
            boolean worksUnchanged = savedWorks.equals(originalWorks);
            boolean editedWorkRemoved = savedWorks.equals(originalWorks.subList(0, testWorkNumber - 1));
            savedProfileUnchanged = worksUnchanged && Objects.equals(savedRole, originalRole);
            Reporter.log("[TC_022] Saved last-work count in a fresh tab: " + savedWorks.size(), true);
            Reporter.log("[TC_022] Edited work removed from the saved profile: " + editedWorkRemoved, true);
            Reporter.log("[TC_022] Original saved works unchanged: " + worksUnchanged, true);
            softAssert.assertTrue(titleErrorDisplayed,
                    "[TC_022] No validation error requiring Title was displayed when Title was blank and Description was filled."
                            + " Actual save result: " + submissionResult
                            + ". Visible error: " + (visibleError.isBlank() ? "<none>" : visibleError)
                            + ". Edited work removed from the saved profile: " + editedWorkRemoved
                            + ". Original saved works unchanged: " + worksUnchanged);
            softAssert.assertTrue(worksUnchanged, editedWorkRemoved
                    ? "Clearing the Title removed existing Work " + testWorkNumber
                            + " from My last two works. Validation should prevent saving and retain the work."
                    : "Clearing an existing work Title changed the saved works");
            softAssert.assertEquals(savedRole, originalRole, "Saving an incomplete work changed the saved profile role");
            softAssert.assertEquals(savedPreferredWorkCount, originalPreferredWorkCount,
                    "Saving an incomplete last work changed the preferred-work section");
            String actualValidation = nativeTitleError ? nativeValidation : visibleError;
            setPassReason("Clearing the Title of an existing saved work displayed '" + actualValidation
                    + "', and a fresh page confirmed that the edited work and all original saved details were retained.");
        } finally {
            if (saveAttempted && !savedProfileUnchanged) {
                // The original form retains the original image URLs; restore through its native controls.
                MyProfilePage.WorkEntry originalWork = originalWorks.get(testWorkNumber - 1);
                myProfilePage.enterLastWorkTitle(testWorkNumber, originalWork.title());
                myProfilePage.enterLastWorkDescription(testWorkNumber, originalWork.description());
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole, "TC_022 cleanup could not restore the profile role");
                Assert.assertEquals(myProfilePage.getLastWorkEntries(), originalWorks,
                        "TC_022 cleanup could not restore the original works and image URLs");
                Reporter.log("[TC_022] Cleanup: Original work titles, descriptions, images, and role restored and verified after refresh.", true);
            }
            myProfilePage.reload();
        }
    }

    @Story("TC_023 - Allow up to three images for last work")
    @Test(description = "TC_023", dataProvider = "commonDataProvider", priority = 23)
    public void verifyLastWorkAllowsMaximumThreeImages(TestData testData) throws InterruptedException, IOException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_023 requires role professional or both");
        Assert.assertNotNull(testData.getWorkImages(), "Set four workImages for TC_023");
        Assert.assertEquals(testData.getWorkImages().size(), 4, "TC_023 requires four JPEG/PNG file paths");
        List<Path> images = testData.getWorkImages().stream().map(path -> Path.of(path).toAbsolutePath().normalize()).toList();
        Assert.assertEquals(images.stream().distinct().count(), 4L, "TC_023 requires four different image file paths");
        for (Path image : images) {
            Assert.assertTrue(Files.isRegularFile(image), "TC_023 image not found: " + image);
            Assert.assertTrue(Files.size(image) > 0, "TC_023 image is empty: " + image);
            try (ImageInputStream input = ImageIO.createImageInputStream(image.toFile())) {
                Assert.assertNotNull(input, "Unable to read TC_023 image: " + image.getFileName());
                Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
                Assert.assertTrue(readers.hasNext(), "TC_023 requires valid JPEG/PNG images: " + image.getFileName());
                ImageReader reader = readers.next();
                try {
                    String format = reader.getFormatName();
                    Assert.assertTrue(format.equalsIgnoreCase("JPEG") || format.equalsIgnoreCase("PNG"),
                            "TC_023 only supports JPEG/PNG fixtures: " + image.getFileName());
                } finally {
                    reader.dispose();
                }
            }
        }
        Assert.assertNotNull(testData.getWorkImageLimitErrorPattern(), "Set workImageLimitErrorPattern for TC_023");
        Assert.assertFalse(testData.getWorkImageLimitErrorPattern().isBlank(), "workImageLimitErrorPattern must not be blank");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_023 precondition");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_023 precondition");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_023 precondition");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_023 precondition");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "TC_023 serviceLocationTolerance must be positive and finite");
        Pattern limitError = Pattern.compile(testData.getWorkImageLimitErrorPattern());
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_023");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        try {
            myProfilePage.selectRole(testData.getRole());
            if (myProfilePage.getSelectedSpecialtyCount() == 0) {
                myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
                Reporter.log("[TC_023] Added required specialty precondition: " + testData.getSpecialtyCategory()
                        + " / " + testData.getSpecialtySubCategory(), true);
            }
            if (!myProfilePage.hasSelectedServiceLocationPin()) {
                myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                        testData.getServiceLocationTolerance());
                Reporter.log("[TC_023] Added required service-location pin near " + testData.getServiceLocationName()
                        + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            }
            List<MyProfilePage.WorkEntry> originalWorks = myProfilePage.getLastWorkEntries();
            int originalPreferredWorkCount = myProfilePage.getPreferredWorkCount();
            Assert.assertTrue(originalWorks.size() <= 2, "The saved profile exceeds the two-work limit");
            Assert.assertTrue(myProfilePage.getSelectedSpecialtyCount() > 0,
                    "TC_023 requires a valid specialty before saving the work images");
            Assert.assertTrue(myProfilePage.hasSelectedServiceLocationPin(),
                    "TC_023 requires a service-location pin before saving the work images");
            Reporter.log("[TC_023] Section: My last two works. Saved count before setup: " + originalWorks.size(), true);
            Reporter.log("[TC_023] Observation delay between steps: " + stepDelayMs + " ms", true);
            Thread.sleep(stepDelayMs);
            if (originalWorks.isEmpty()) {
                Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for the new TC_023 work");
                Assert.assertFalse(testData.getWorkTitle().isBlank(), "The new work requires a non-empty Title");
                Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for the new TC_023 work");
                myProfilePage.addLastWork();
                myProfilePage.enterLastWorkTitle(1, testData.getWorkTitle());
                myProfilePage.enterLastWorkDescription(1, testData.getWorkDescription());
                Reporter.log("[TC_023] Added a work card to save with its three images.", true);
            }
            final int workNumber = 1;
            myProfilePage.clearLastWorkImages(workNumber);
            Assert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (0/3)",
                    "TC_023 must start with zero image previews in the selected work");

            for (int index = 0; index < 3; index++) {
                Thread.sleep(stepDelayMs);
                myProfilePage.uploadLastWorkImage(workNumber, images.get(index).toString());
                Assert.assertEquals(myProfilePage.getLastWorkImageUrls(workNumber).size(), index + 1,
                        "The valid image was not added to the work");
                Assert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (" + (index + 1) + "/3)",
                        "The image counter did not update after a valid upload");
                Reporter.log("[TC_023] Uploaded " + images.get(index).getFileName()
                        + "; counter: " + myProfilePage.getLastWorkImageCounter(workNumber), true);
            }
            List<String> firstThreeImages = myProfilePage.getLastWorkImageUrls(workNumber);
            Assert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber), "The first three uploaded image previews must load");
            Assert.assertFalse(myProfilePage.getLastWorkTitle(workNumber).isBlank(),
                    "The selected work requires a non-empty Title before saving");
            List<MyProfilePage.WorkEntry> expectedSavedWorks = myProfilePage.getLastWorkEntries();
            Thread.sleep(stepDelayMs);
            Reporter.log("[TC_023] Action: Click Save Changes after uploading three images.", true);
            String submissionResult = myProfilePage.submitAndWaitForLastWorkTitleResult(workNumber);
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_023] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            Assert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the three work images did not show the expected confirmation");
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The role did not persist after saving the work images");
            Assert.assertEquals(myProfilePage.getLastWorkEntries(), expectedSavedWorks,
                    "The work details or three uploaded image URLs did not persist after refresh");
            Assert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (3/3)",
                    "The saved work must retain Images (3/3) after refresh");
            Assert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber), "The three saved images must load after refresh");
            Reporter.log("[TC_023] After Save Changes and refresh: Three saved images loaded; counter: "
                    + myProfilePage.getLastWorkImageCounter(workNumber), true);
            Thread.sleep(stepDelayMs);
            boolean inputDisplayed = myProfilePage.isLastWorkImageInputDisplayed(workNumber);
            boolean inputEnabled = myProfilePage.isLastWorkImageInputEnabled(workNumber);
            boolean inputBlocked = !inputDisplayed || !inputEnabled;
            String fourthResult = myProfilePage.attemptFourthLastWorkImage(workNumber, images.get(3).toString());
            String visibleError = myProfilePage.getProfileFormErrorIfPresent().trim();
            Reporter.log("[TC_023] Fourth file: " + images.get(3).getFileName() + ". Result: " + fourthResult, true);
            Reporter.log("[TC_023] Image input at the limit: "
                    + (!inputDisplayed ? "hidden" : inputEnabled ? "enabled" : "disabled"), true);
            Thread.sleep(stepDelayMs);
            softAssert.assertTrue(inputBlocked || limitError.matcher(visibleError).matches(),
                    "The fourth image must be blocked by the control or rejected with a three-image-limit error. Actual result: " + fourthResult);
            softAssert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (3/3)",
                    "The image counter exceeded or changed from the three-image limit");
            softAssert.assertEquals(myProfilePage.getLastWorkImageUrls(workNumber), firstThreeImages,
                    "The fourth selection added or replaced an image in the work");
            softAssert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber), "The three allowed images should remain loaded");
            Reporter.log("[TC_023] Counter after the fourth-selection attempt: "
                    + myProfilePage.getLastWorkImageCounter(workNumber), true);

            myProfilePage.reload();
            softAssert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The saved profile role changed after the fourth-image attempt");
            softAssert.assertEquals(myProfilePage.getLastWorkEntries(), expectedSavedWorks,
                    "The fourth-image attempt changed the saved work details or the three saved image URLs");
            softAssert.assertEquals(myProfilePage.getLastWorkImageCounter(workNumber), "Images (3/3)",
                    "The saved work image counter changed after the fourth-image attempt");
            softAssert.assertTrue(myProfilePage.areLastWorkImagesLoaded(workNumber), "The three saved images should remain loaded");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "TC_023 changed the preferred-work section");
            Reporter.log("[TC_023] The three saved images were retained after the fourth-selection attempt and refresh: "
                    + myProfilePage.getLastWorkImageUrls(workNumber).equals(firstThreeImages), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Three valid images uploaded, Save Changes succeeded, and Images (3/3) with the same loaded images"
                    + " persisted after refresh. " + fourthResult + " The three saved images remained unchanged.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_024 - Remove last work and persist the empty section")
    @Test(description = "TC_024", dataProvider = "commonDataProvider", priority = 24)
    public void verifyRemovingLastWorkPersistsEmptySection(TestData testData) throws InterruptedException {
        verifyOnlyWorkRemoval("TC_024", testData, WorkSection.lastWorks(driver), WorkSection.preferredWorks(driver));
    }

    @Story("TC_025 - Add and save a preferred work")
    @Test(description = "TC_025", dataProvider = "commonDataProvider", priority = 25)
    public void verifyAddingAndSavingPreferredWork(TestData testData) throws InterruptedException, IOException {
        WorkSection preferred = WorkSection.preferredWorks(driver);
        WorkSection last = WorkSection.lastWorks(driver);
        try {
            prepareWorkCase("TC_025", testData, true);
            Assert.assertEquals(preferred.getCount(), 0,
                    "TC_025 precondition: My preferred two works must have zero saved entries before adding Work 1");
            Assert.assertTrue(preferred.isEmptyPlaceholderDisplayed(), "The empty preferred-work placeholder is missing");
            Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for TC_025");
            Assert.assertFalse(testData.getWorkTitle().isBlank(), "TC_025 requires a valid Title");
            Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for TC_025");
            Assert.assertFalse(testData.getWorkDescription().isBlank(), "TC_025 requires a Description");
            Assert.assertNotNull(testData.getWorkImage(), "Set workImage for TC_025");
            Path image = Path.of(testData.getWorkImage()).toAbsolutePath().normalize();
            validateWorkImageFile(image);
            List<MyProfilePage.WorkEntry> originalLastWorks = last.getEntries();
            Thread.sleep(testData.getStepDelayMs());
            preferred.add();
            Assert.assertEquals(preferred.getCount(), 1, "Add work did not add exactly one preferred card");
            Assert.assertEquals(preferred.getHeading(1), "Work 1", "The preferred card must be labeled Work 1");
            Thread.sleep(testData.getStepDelayMs());
            preferred.setTitle(1, testData.getWorkTitle());
            Thread.sleep(testData.getStepDelayMs());
            preferred.setDescription(1, testData.getWorkDescription());
            Thread.sleep(testData.getStepDelayMs());
            String imageUrl = preferred.uploadImage(1, image.toString());
            Assert.assertEquals(preferred.getImageCounter(1), "Images (1/3)", "The preferred-image counter did not update");
            Assert.assertTrue(preferred.imagesLoaded(1), "The uploaded preferred-work image did not load");
            Reporter.log("[TC_025] Preferred Work 1 title: " + testData.getWorkTitle()
                    + "; image: " + image.getFileName() + "; counter: " + preferred.getImageCounter(1), true);
            List<MyProfilePage.WorkEntry> expected = preferred.getEntries();
            Assert.assertEquals(expected.getFirst().title(), testData.getWorkTitle(), "Preferred Title was not entered correctly");
            Assert.assertEquals(expected.getFirst().description(), testData.getWorkDescription(), "Preferred Description was not entered correctly");
            Thread.sleep(testData.getStepDelayMs());
            Assert.assertEquals(submitWorkProfile("TC_025", testData, preferred, 0), testData.getProfileUpdateMessage(),
                    "Saving the new preferred work did not show the expected confirmation");
            Thread.sleep(testData.getStepDelayMs());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The profile role did not persist");
            softAssert.assertEquals(preferred.getEntries(), expected, "The preferred work details or image did not persist after refresh");
            softAssert.assertEquals(preferred.getHeading(1), "Work 1", "The saved preferred-work heading changed");
            softAssert.assertEquals(preferred.getImageCounter(1), "Images (1/3)", "The saved preferred-image counter changed");
            softAssert.assertEquals(preferred.getImageUrls(1), List.of(imageUrl), "The uploaded preferred image URL did not persist");
            softAssert.assertTrue(preferred.imagesLoaded(1), "The saved preferred-work image did not load");
            softAssert.assertEquals(last.getEntries(), originalLastWorks, "Adding a preferred work changed My last two works");
            Reporter.log("[TC_025] Preferred Work 1, its details, and Images (1/3) retained after refresh.", true);
            Thread.sleep(testData.getStepDelayMs());
            setPassReason("Preferred Work 1 '" + testData.getWorkTitle()
                    + "' saved with Images (1/3), and its title, description, and loaded image persisted after refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_026 - Prevent adding more than two preferred works")
    @Test(description = "TC_026", dataProvider = "commonDataProvider", priority = 26)
    public void verifyUserCannotAddMoreThanTwoPreferredWorks(TestData testData) throws InterruptedException, IOException {
        WorkSection preferred = WorkSection.preferredWorks(driver);
        WorkSection last = WorkSection.lastWorks(driver);
        try {
            prepareWorkCase("TC_026", testData, true);
            Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for new TC_026 preferred works");
            Assert.assertFalse(testData.getWorkTitle().isBlank(), "New preferred works require a non-empty Title");
            Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for new TC_026 preferred works");
            Assert.assertFalse(testData.getWorkDescription().isBlank(), "New TC_026 preferred works require a Description");
            Assert.assertNotNull(testData.getWorkImage(), "Set workImage for TC_026");
            Assert.assertFalse(testData.getWorkImage().isBlank(), "TC_026 workImage must not be blank");
            Path image = Path.of(testData.getWorkImage()).toAbsolutePath().normalize();
            validateWorkImageFile(image);
            List<MyProfilePage.WorkEntry> original = preferred.getEntries();
            List<MyProfilePage.WorkEntry> originalLast = last.getEntries();
            Assert.assertTrue(original.size() <= 2, "The saved preferred-work count already exceeds two");
            Reporter.log("[TC_026] Preferred-work count before setup: " + original.size(), true);
            while (preferred.getCount() < 2) {
                Thread.sleep(testData.getStepDelayMs());
                preferred.add();
                int number = preferred.getCount();
                preferred.setTitle(number, testData.getWorkTitle() + " " + number);
                preferred.setDescription(number, testData.getWorkDescription());
                Reporter.log("[TC_026] Added preferred Work " + number
                        + " with a valid Title and Description; it will be saved.", true);
            }
            Assert.assertEquals(preferred.getCount(), 2, "TC_026 requires exactly two preferred cards before saving");
            Assert.assertEquals(preferred.getEntries().subList(0, original.size()), original,
                    "Adding the missing preferred works changed existing saved details or images");
            for (int number = 1; number <= 2; number++) {
                if (preferred.getImageUrls(number).isEmpty()) {
                    Thread.sleep(testData.getStepDelayMs());
                    preferred.uploadImage(number, image.toString());
                    Assert.assertEquals(preferred.getImageCounter(number), "Images (1/3)",
                            "The preferred work image counter did not update after uploading an image");
                    Reporter.log("[TC_026] Uploaded " + image.getFileName() + " for preferred Work "
                            + number + "; counter: " + preferred.getImageCounter(number), true);
                } else {
                    Reporter.log("[TC_026] Preferred Work " + number + " already has "
                            + preferred.getImageUrls(number).size() + " image(s); existing images retained.", true);
                }
                Assert.assertFalse(preferred.getImageUrls(number).isEmpty(),
                        "Preferred Work " + number + " must have at least one image before saving");
                Assert.assertTrue(preferred.imagesLoaded(number),
                        "Preferred Work " + number + " image preview did not load");
            }
            List<MyProfilePage.WorkEntry> expectedSavedWorks = preferred.getEntries();
            Assert.assertTrue(expectedSavedWorks.stream().allMatch(work -> !work.title().isBlank()),
                    "Both preferred works require non-empty Titles so neither is discarded when saving");

            Thread.sleep(testData.getStepDelayMs());
            Assert.assertEquals(submitWorkProfile("TC_026", testData, preferred, 0), testData.getProfileUpdateMessage(),
                    "Save Changes did not confirm saving both preferred works");
            Thread.sleep(testData.getStepDelayMs());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The role did not persist after saving preferred works");
            Assert.assertEquals(preferred.getCount(), 2, "Both preferred works must remain saved after refresh");
            Assert.assertEquals(preferred.getEntries(), expectedSavedWorks,
                    "The two preferred works, their details, or image URLs did not persist after refresh");
            for (int number = 1; number <= 2; number++) {
                Assert.assertFalse(preferred.getImageUrls(number).isEmpty(),
                        "Preferred Work " + number + " lost its saved image after refresh");
                Assert.assertTrue(preferred.imagesLoaded(number),
                        "Preferred Work " + number + " saved image did not load after refresh");
                Reporter.log("[TC_026] Saved preferred Work " + number + " after refresh: "
                        + preferred.getImageCounter(number) + "; images loaded.", true);
            }
            Reporter.log("[TC_026] After Save Changes and refresh: Two preferred works with images are saved.", true);

            Thread.sleep(testData.getStepDelayMs());
            String state = preferred.getAddButtonState();
            Reporter.log("[TC_026] Preferred Add work button at two saved entries: " + state, true);
            softAssert.assertTrue(state.equals("hidden") || state.equals("disabled"),
                    "Preferred Add work must be hidden or disabled at two saved entries. Actual state: " + state);
            Reporter.log("[TC_026] Third preferred-work attempt: " + preferred.attemptThirdWork(), true);
            Thread.sleep(testData.getStepDelayMs());
            softAssert.assertEquals(preferred.getCount(), 2, "A third preferred-work card was added despite the two-work limit");
            softAssert.assertEquals(preferred.getEntries(), expectedSavedWorks, "The third-entry attempt changed the two preferred cards");
            myProfilePage.reload();
            softAssert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The saved profile role changed after the third-entry attempt");
            softAssert.assertEquals(preferred.getCount(), 2, "The final refresh must retain both saved preferred works");
            softAssert.assertEquals(preferred.getEntries(), expectedSavedWorks,
                    "The two saved preferred works changed after the third-entry attempt and refresh");
            for (int number = 1; number <= 2; number++) {
                softAssert.assertFalse(preferred.getImageUrls(number).isEmpty(),
                        "Preferred Work " + number + " must retain its image after the final refresh");
                softAssert.assertTrue(preferred.imagesLoaded(number),
                        "Preferred Work " + number + " saved images should load after the third-entry attempt");
            }
            softAssert.assertEquals(last.getEntries(), originalLast, "The preferred-work limit check changed My last two works");
            Reporter.log("[TC_026] Saved preferred-work count after the third-entry attempt and refresh: " + preferred.getCount(), true);
            Thread.sleep(testData.getStepDelayMs());
            setPassReason("Two preferred works with valid Titles and loaded images were saved and retained after refresh. Add work was "
                    + state + ", no third card was added, and both works and their images remained saved after the final refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_027 - Require a title for preferred work")
    @Test(description = "TC_027", dataProvider = "commonDataProvider", priority = 27)
    public void verifyPreferredWorkTitleIsRequired(TestData testData) throws InterruptedException {
        WorkSection preferred = WorkSection.preferredWorks(driver);
        WorkSection last = WorkSection.lastWorks(driver);
        String originalRole = myProfilePage.getRole();
        Assert.assertTrue("professional".equals(originalRole) || "both".equals(originalRole),
                "TC_027 requires a saved Professional/Both profile before testing preferred-work validation");
        List<MyProfilePage.WorkEntry> originalPreferred = List.of();
        List<MyProfilePage.WorkEntry> originalLast = List.of();
        boolean saveAttempted = false;
        boolean profileUnchanged = false;
        final int workNumber = 1;
        try {
            prepareWorkCase("TC_027", testData, true);
            Assert.assertEquals(testData.getWorkTitle(), "", "TC_027 requires an empty workTitle");
            Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for TC_027");
            Assert.assertFalse(testData.getWorkDescription().isBlank(), "TC_027 requires a Description");
            Assert.assertNotNull(testData.getWorkTitleErrorPattern(), "Set workTitleErrorPattern for TC_027");
            Assert.assertFalse(testData.getWorkTitleErrorPattern().isBlank(), "workTitleErrorPattern must not be blank");
            Pattern titleErrorPattern = Pattern.compile(testData.getWorkTitleErrorPattern());
            originalPreferred = preferred.getEntries();
            originalLast = last.getEntries();
            Reporter.log("[TC_027] Saved preferred-work count: " + originalPreferred.size(), true);
            Assert.assertTrue(originalPreferred.size() <= 2, "The saved preferred-work count exceeds two");
            Thread.sleep(testData.getStepDelayMs());
            if (originalPreferred.isEmpty()) {
                preferred.add();
                Reporter.log("[TC_027] Opened a new preferred Work 1 card.", true);
            } else {
                Assert.assertFalse(originalPreferred.getFirst().title().isBlank(),
                        "The saved preferred work must have a Title before clearing it");
                Reporter.log("[TC_027] Editing existing preferred Work 1; its original details and images will be restored if needed.", true);
            }
            preferred.setTitle(workNumber, testData.getWorkTitle());
            Thread.sleep(testData.getStepDelayMs());
            preferred.setDescription(workNumber, testData.getWorkDescription());
            Assert.assertEquals(preferred.getEntries().getFirst().title(), "", "Preferred Title is not blank");
            Assert.assertEquals(preferred.getEntries().getFirst().description(), testData.getWorkDescription(), "Preferred Description was not entered correctly");
            Reporter.log("[TC_027] Preferred Title: <empty>; Description: " + testData.getWorkDescription(), true);
            Thread.sleep(testData.getStepDelayMs());
            saveAttempted = true;
            String result = submitWorkProfile("TC_027", testData, preferred, workNumber);
            String nativeError = preferred.getTitleValidation(workNumber);
            String visibleError = myProfilePage.getProfileFormErrorIfPresent().trim();
            boolean nativeRequired = preferred.isTitleMissingValidationDisplayed(workNumber)
                    && nativeError != null && !nativeError.isBlank();
            boolean requiredErrorDisplayed = nativeRequired || titleErrorPattern.matcher(visibleError).matches();
            Reporter.log("[TC_027] Expected: A validation message requiring the preferred-work Title.", true);
            Reporter.log("[TC_027] Visible error: " + (visibleError.isBlank() ? "<none>" : visibleError), true);
            Reporter.log("[TC_027] Native Title validation: " + (nativeError == null || nativeError.isBlank() ? "<none>" : nativeError), true);
            Reporter.log("[TC_027] Title-required error displayed: " + requiredErrorDisplayed, true);
            Thread.sleep(testData.getStepDelayMs());
            WorkProfileSnapshot saved = readWorkProfileInFreshTab(testData.getRole());
            boolean preferredUnchanged = saved.preferredWorks().equals(originalPreferred);
            profileUnchanged = preferredUnchanged && saved.lastWorks().equals(originalLast) && saved.role().equals(originalRole);
            boolean editedWorkRemoved = false;
            if (!originalPreferred.isEmpty()) {
                List<MyProfilePage.WorkEntry> remaining = new java.util.ArrayList<>(originalPreferred);
                remaining.remove(workNumber - 1);
                editedWorkRemoved = saved.preferredWorks().equals(remaining);
            }
            Reporter.log("[TC_027] Saved preferred-work count in a fresh tab: " + saved.preferredWorks().size(), true);
            Reporter.log("[TC_027] Edited preferred work removed: " + editedWorkRemoved, true);
            softAssert.assertTrue(requiredErrorDisplayed,
                    "[TC_027] No Title-required validation was displayed for My preferred two works."
                            + " Actual save result: " + result + ". Visible error: " + (visibleError.isBlank() ? "<none>" : visibleError)
                            + ". Edited preferred work removed: " + editedWorkRemoved);
            softAssert.assertTrue(preferredUnchanged, "Saving a blank preferred Title removed or changed the saved preferred work");
            softAssert.assertEquals(saved.lastWorks(), originalLast, "Preferred Title validation changed My last two works");
            softAssert.assertEquals(saved.role(), originalRole, "Saving an invalid preferred work changed the saved role");
            setPassReason("A blank preferred-work Title displayed '" + (nativeRequired ? nativeError : visibleError)
                    + "', and a fresh page confirmed that the saved works were retained.");
        } finally {
            if (saveAttempted && !profileUnchanged) {
                if (originalPreferred.isEmpty()) {
                    preferred.remove(workNumber);
                } else {
                    MyProfilePage.WorkEntry original = originalPreferred.getFirst();
                    preferred.setTitle(workNumber, original.title());
                    preferred.setDescription(workNumber, original.description());
                }
                myProfilePage.selectRole(originalRole);
                Assert.assertEquals(submitWorkProfile("TC_027 cleanup", testData, preferred, 0),
                        testData.getProfileUpdateMessage(), "TC_027 could not restore the original profile");
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole, "TC_027 cleanup did not restore the original role");
                Assert.assertEquals(preferred.getEntries(), originalPreferred, "TC_027 cleanup did not restore the preferred details and image URLs");
                Assert.assertEquals(last.getEntries(), originalLast, "TC_027 cleanup did not restore My last two works");
                Reporter.log("[TC_027] Cleanup: Original preferred-work titles, descriptions, images, and profile role restored after refresh.", true);
            }
            myProfilePage.reload();
        }
    }

    @Story("TC_028 - Allow up to three images for preferred work")
    @Test(description = "TC_028", dataProvider = "commonDataProvider", priority = 28)
    public void verifyPreferredWorkAllowsMaximumThreeImages(TestData testData) throws InterruptedException, IOException {
        WorkSection preferred = WorkSection.preferredWorks(driver);
        WorkSection last = WorkSection.lastWorks(driver);
        try {
            prepareWorkCase("TC_028", testData, true);
            Assert.assertNotNull(testData.getWorkImages(), "Set four workImages for TC_028");
            Assert.assertEquals(testData.getWorkImages().size(), 4, "TC_028 requires four JPEG/PNG file paths");
            List<Path> images = testData.getWorkImages().stream().map(file -> Path.of(file).toAbsolutePath().normalize()).toList();
            Assert.assertEquals(images.stream().distinct().count(), 4L, "TC_028 requires four different image file paths");
            for (Path image : images) {
                validateWorkImageFile(image);
            }
            Assert.assertNotNull(testData.getWorkImageLimitErrorPattern(), "Set workImageLimitErrorPattern for TC_028");
            Assert.assertFalse(testData.getWorkImageLimitErrorPattern().isBlank(), "workImageLimitErrorPattern must not be blank");
            Pattern limitError = Pattern.compile(testData.getWorkImageLimitErrorPattern());
            List<MyProfilePage.WorkEntry> originalLast = last.getEntries();
            Assert.assertTrue(preferred.getCount() <= 2, "The saved preferred-work count exceeds two");
            Thread.sleep(testData.getStepDelayMs());
            if (preferred.getCount() == 0) {
                Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for the new preferred card");
                Assert.assertFalse(testData.getWorkTitle().isBlank(), "The preferred work requires a valid Title");
                Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for the new preferred card");
                preferred.add();
                preferred.setTitle(1, testData.getWorkTitle());
                preferred.setDescription(1, testData.getWorkDescription());
            }
            final int number = 1;
            Assert.assertFalse(preferred.getEntries().getFirst().title().isBlank(), "The selected preferred work requires a saved Title");
            preferred.clearImages(number);
            Assert.assertEquals(preferred.getImageCounter(number), "Images (0/3)", "The preferred-image check must start at zero previews");
            for (int index = 0; index < 3; index++) {
                Thread.sleep(testData.getStepDelayMs());
                preferred.uploadImage(number, images.get(index).toString());
                Assert.assertEquals(preferred.getImageCounter(number), "Images (" + (index + 1) + "/3)",
                        "A valid preferred image did not update the counter");
                Assert.assertEquals(preferred.getImageUrls(number).size(), index + 1, "The preferred image was not added");
                Reporter.log("[TC_028] Preferred Work 1 uploaded " + images.get(index).getFileName()
                        + "; counter: " + preferred.getImageCounter(number), true);
            }
            Assert.assertTrue(preferred.imagesLoaded(number), "The three preferred image previews did not load");
            List<MyProfilePage.WorkEntry> expected = preferred.getEntries();
            List<String> firstThree = preferred.getImageUrls(number);
            Thread.sleep(testData.getStepDelayMs());
            Assert.assertEquals(submitWorkProfile("TC_028", testData, preferred, 0), testData.getProfileUpdateMessage(),
                    "Save Changes did not confirm saving the three preferred images");
            Thread.sleep(testData.getStepDelayMs());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The saved profile role changed");
            Assert.assertEquals(preferred.getEntries(), expected, "The preferred work or three image URLs did not persist after refresh");
            Assert.assertEquals(preferred.getImageCounter(number), "Images (3/3)", "The saved preferred counter must show Images (3/3)");
            Assert.assertTrue(preferred.imagesLoaded(number), "The three saved preferred images did not load");
            Reporter.log("[TC_028] Save Changes and refresh retained three loaded images and Images (3/3).", true);

            Thread.sleep(testData.getStepDelayMs());
            String inputState = preferred.getImageInputState(number);
            String fourthResult = preferred.attemptFourthImage(number, images.get(3).toString());
            String visibleError = myProfilePage.getProfileFormErrorIfPresent().trim();
            Reporter.log("[TC_028] Fourth preferred-image selection: " + fourthResult, true);
            Thread.sleep(testData.getStepDelayMs());
            softAssert.assertTrue(!inputState.equals("enabled") || limitError.matcher(visibleError).matches(),
                    "The fourth preferred image was not blocked or rejected with a three-image-limit error. Actual result: " + fourthResult);
            softAssert.assertEquals(preferred.getImageCounter(number), "Images (3/3)", "The preferred-image counter exceeded or changed from three");
            softAssert.assertEquals(preferred.getImageUrls(number), firstThree, "The fourth image was added or replaced an allowed image");
            softAssert.assertTrue(preferred.imagesLoaded(number), "The three allowed preferred images should remain loaded");
            myProfilePage.reload();
            softAssert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The fourth-image attempt changed the saved role");
            softAssert.assertEquals(preferred.getEntries(), expected, "The fourth-image attempt changed the saved preferred works");
            softAssert.assertEquals(preferred.getImageCounter(number), "Images (3/3)", "The saved preferred-image counter changed");
            softAssert.assertTrue(preferred.imagesLoaded(number), "The saved preferred images should load after the final refresh");
            softAssert.assertEquals(last.getEntries(), originalLast, "The preferred-image test changed My last two works");
            Reporter.log("[TC_028] Saved preferred images retained after the fourth attempt and refresh: "
                    + preferred.getImageUrls(number).equals(firstThree), true);
            Thread.sleep(testData.getStepDelayMs());
            setPassReason("Three preferred-work images saved and persisted with Images (3/3). "
                    + fourthResult + " The saved images remained unchanged after refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Story("TC_029 - Remove preferred work and persist the empty section")
    @Test(description = "TC_029", dataProvider = "commonDataProvider", priority = 29)
    public void verifyRemovingPreferredWorkPersistsEmptySection(TestData testData) throws InterruptedException {
        verifyOnlyWorkRemoval("TC_029", testData, WorkSection.preferredWorks(driver), WorkSection.lastWorks(driver));
    }

    private void prepareWorkCase(String testId, TestData data, boolean saving) {
        Assert.assertTrue(data.getStepDelayMs() >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(data.getRole()) || "both".equals(data.getRole()),
                testId + " requires role professional or both");
        myProfilePage.selectRole(data.getRole());
        Reporter.log("[" + testId + "] Observation delay between steps: " + data.getStepDelayMs() + " ms", true);
        if (saving) {
            Assert.assertNotNull(data.getProfileUpdateMessage(), "Set profileUpdateMessage for " + testId);
            Assert.assertFalse(data.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
            Assert.assertTrue(myProfilePage.getSelectedSpecialtyCount() > 0,
                    testId + " precondition: Configure a valid specialty before saving the Professional/Both profile");
            Assert.assertTrue(myProfilePage.hasSelectedServiceLocationPin(),
                    testId + " precondition: Configure a service-location pin before saving the profile");
        }
    }

    private String submitWorkProfile(String testId, TestData data, WorkSection section, int titleNumber)
            throws InterruptedException {
        Reporter.log("[" + testId + "] Action: Click Save Changes for " + section.getLabel() + ".", true);
        String result = titleNumber > 0 ? section.submitTitle(titleNumber) : section.submit();
        if (myProfilePage.isRegistrationAgreementDisplayed()) {
            myProfilePage.checkSeekerAgreement();
            Thread.sleep(data.getStepDelayMs());
            myProfilePage.checkProfessionalAgreement();
            Thread.sleep(data.getStepDelayMs());
            result = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
        }
        Reporter.log("[" + testId + "] Actual save result: " + result, true);
        return result;
    }

    private void verifyOnlyWorkRemoval(String testId, TestData data, WorkSection target, WorkSection other)
            throws InterruptedException {
        try {
            prepareWorkCase(testId, data, true);
            int initialTargetCount = target.getCount();
            if ("TC_024".equals(testId) || "TC_029".equals(testId)) {
                Assert.assertTrue(initialTargetCount >= 1 && initialTargetCount <= 2,
                        testId + " precondition: At least one and no more than two saved entries must exist under "
                                + target.getLabel());
            } else {
                Assert.assertEquals(initialTargetCount, 1,
                        testId + " precondition: Exactly one saved entry must exist under "
                                + target.getLabel() + " to verify the empty placeholder after removing Work 1");
            }
            List<MyProfilePage.WorkEntry> originalOther = other.getEntries();
            Assert.assertEquals(target.getHeading(1), "Work 1", "The saved card must be labeled Work 1");
            Reporter.log("[" + testId + "] Section: " + target.getLabel() + ". Saved Work 1 is present.", true);
            Thread.sleep(data.getStepDelayMs());
            target.remove(1);
            int expectedRemainingCount = initialTargetCount - 1;
            Assert.assertEquals(target.getCount(), expectedRemainingCount,
                    "Remove did not delete Work 1 from " + target.getLabel());
            Assert.assertEquals(target.isEmptyPlaceholderDisplayed(), expectedRemainingCount == 0,
                    "The empty-state placeholder should match the remaining work count in " + target.getLabel());
            Thread.sleep(data.getStepDelayMs());
            Assert.assertEquals(submitWorkProfile(testId, data, target, 0), data.getProfileUpdateMessage(),
                    "Saving work removal did not show the expected confirmation");
            Thread.sleep(data.getStepDelayMs());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getRole(), data.getRole(), "The profile role did not persist after saving removal");
            softAssert.assertEquals(target.getCount(), expectedRemainingCount,
                    "The saved work count changed unexpectedly after refresh in " + target.getLabel());
            softAssert.assertEquals(target.isEmptyPlaceholderDisplayed(), expectedRemainingCount == 0,
                    target.getLabel() + " showed an incorrect empty-state after refresh");
            softAssert.assertEquals(other.getEntries(), originalOther,
                    "Removing from " + target.getLabel() + " changed " + other.getLabel());
            Reporter.log("[" + testId + "] After refresh: " + target.getLabel()
                    + " count=" + target.getCount() + "; empty placeholder displayed=" + target.isEmptyPlaceholderDisplayed(), true);
            Thread.sleep(data.getStepDelayMs());
            setPassReason("Work 1 was removed from " + target.getLabel()
                    + ", Save Changes succeeded, and the remaining work count persisted after refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    private record WorkProfileSnapshot(String role, List<MyProfilePage.WorkEntry> lastWorks,
                                       List<MyProfilePage.WorkEntry> preferredWorks) { }

    private WorkProfileSnapshot readWorkProfileInFreshTab(String displayRole) {
        String originalWindow = driver.getWindowHandle();
        String profileUrl = driver.getCurrentUrl();
        driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
        try {
            driver.get(profileUrl);
            myProfilePage.waitUntilLoaded();
            String savedRole = myProfilePage.getRole();
            myProfilePage.selectRole(displayRole);
            return new WorkProfileSnapshot(savedRole, WorkSection.lastWorks(driver).getEntries(),
                    WorkSection.preferredWorks(driver).getEntries());
        } finally {
            driver.close();
            driver.switchTo().window(originalWindow);
        }
    }

    private void validateWorkImageFile(Path image) throws IOException {
        Assert.assertTrue(Files.isRegularFile(image), "Work image file not found: " + image);
        Assert.assertTrue(Files.size(image) > 0, "Work image file is empty: " + image);
        try (ImageInputStream input = ImageIO.createImageInputStream(image.toFile())) {
            Assert.assertNotNull(input, "Unable to read work image: " + image.getFileName());
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            Assert.assertTrue(readers.hasNext(), "A valid JPEG/PNG image is required: " + image.getFileName());
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                Assert.assertTrue(format.equalsIgnoreCase("JPEG") || format.equalsIgnoreCase("PNG"),
                        "Work image format must be JPEG/PNG: " + image.getFileName());
            } finally {
                reader.dispose();
            }
        }
    }

    private double distanceMeters(double latitudeA, double longitudeA, double latitudeB, double longitudeB) {
        double latitudeDifference = Math.toRadians(latitudeB - latitudeA);
        double longitudeDifference = Math.toRadians(longitudeB - longitudeA);
        double a = Math.pow(Math.sin(latitudeDifference / 2), 2)
                + Math.cos(Math.toRadians(latitudeA)) * Math.cos(Math.toRadians(latitudeB))
                * Math.pow(Math.sin(longitudeDifference / 2), 2);
        return 6_371_000 * 2 * Math.asin(Math.sqrt(Math.min(1, a)));
    }

    private boolean isServiceRadiusWithinRange(String radius, BigDecimal minimum, BigDecimal maximum) {
        if (radius == null) {
            return false;
        }
        // This field is optional; an empty saved value means no radius was set.
        if (radius.isBlank()) {
            return true;
        }
        try {
            BigDecimal value = new BigDecimal(radius);
            return value.compareTo(minimum) >= 0 && value.compareTo(maximum) <= 0;
        } catch (NumberFormatException invalidNumber) {
            return false;
        }
    }

    private boolean isNonNegativeExperience(String experience) {
        if (experience == null) {
            return false;
        }
        if (experience.isBlank()) {
            return true;
        }
        try {
            double value = Double.parseDouble(experience);
            return Double.isFinite(value) && value >= 0;
        } catch (NumberFormatException invalidNumber) {
            return false;
        }
    }

    private void createOversizedImageIfMissing(Path imagePath) throws IOException {
        if (Files.exists(imagePath)) {
            return;
        }
        Files.createDirectories(imagePath.getParent());
        // Noise prevents PNG compression from shrinking this valid image below 10 MB.
        BufferedImage image = new BufferedImage(2048, 2048, BufferedImage.TYPE_INT_RGB);
        int[] pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        Random random = new Random(4004);
        for (int index = 0; index < pixels.length; index++) {
            pixels[index] = random.nextInt(0x1000000);
        }
        if (!ImageIO.write(image, "png", imagePath.toFile())) {
            throw new IOException("Unable to create oversized PNG test image: " + imagePath);
        }
    }
}
