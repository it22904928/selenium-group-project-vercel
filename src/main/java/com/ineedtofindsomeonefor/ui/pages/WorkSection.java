package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** Controls scoped to one of the two work sections on My Profile. */
public final class WorkSection extends BasePage {
    private static final Duration FORM_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration UPLOAD_TIMEOUT = Duration.ofMinutes(5);
    private final String label;
    private final String root;
    private final By cards;
    private final By addButton;
    private final MyProfilePage profile;

    private WorkSection(WebDriver driver, String label) {
        super(driver);
        this.label = label;
        root = "//label[normalize-space()='" + label + "']/following-sibling::div";
        cards = By.xpath(root + "//div[contains(concat(' ',normalize-space(@class),' '),' work-item-card ')]");
        addButton = By.xpath(root + "//button[normalize-space()='Add work']");
        profile = new MyProfilePage(driver);
    }

    public static WorkSection lastWorks(WebDriver driver) {
        return new WorkSection(driver, "My last two works");
    }

    public static WorkSection preferredWorks(WebDriver driver) {
        return new WorkSection(driver, "My preferred two works");
    }

    public String getLabel() {
        return label;
    }

    private String card(int number) {
        if (number < 1) {
            throw new IllegalArgumentException("Work numbers start at 1");
        }
        return "(" + root + "//div[contains(concat(' ',normalize-space(@class),' '),' work-item-card ')])[" + number + "]";
    }

    private By title(int number) {
        return By.xpath(card(number) + "//label[normalize-space()='Title']/following-sibling::input");
    }

    private By imageInput(int number) {
        return By.xpath(card(number) + "//input[@type='file']");
    }

    private By imagePreviews(int number) {
        return By.xpath(card(number) + "//img[contains(concat(' ',normalize-space(@class),' '),' work-image-preview ')]");
    }

    private boolean isUploading(int number) {
        return selenium.isDisplayed(By.xpath(card(number) + "//div[normalize-space()='Uploading image...']"));
    }

    public int getCount() {
        return driver.findElements(cards).size();
    }

    public List<MyProfilePage.WorkEntry> getEntries() {
        return driver.findElements(cards).stream().map(item -> new MyProfilePage.WorkEntry(
                item.findElement(By.xpath(".//label[normalize-space()='Title']/following-sibling::input")).getDomProperty("value"),
                item.findElement(By.xpath(".//label[normalize-space()='Description']/following-sibling::textarea")).getDomProperty("value"),
                item.findElements(By.xpath(".//img[contains(concat(' ',normalize-space(@class),' '),' work-image-preview ')]"))
                        .stream().map(image -> image.getDomAttribute("src")).toList())).toList();
    }

    public boolean isEmptyPlaceholderDisplayed() {
        return selenium.isDisplayed(By.xpath(root + "//*[normalize-space()='No work items added yet.']"));
    }

    public String getHeading(int number) {
        return selenium.waitUntilVisible(By.xpath(card(number) + "//div[@class='specialty-main']"), FORM_TIMEOUT).getText().trim();
    }

    public String getAddButtonState() {
        List<WebElement> buttons = driver.findElements(addButton);
        if (buttons.isEmpty() || !buttons.getFirst().isDisplayed()) {
            return "hidden";
        }
        return buttons.getFirst().isEnabled() ? "enabled" : "disabled";
    }

    public void add() {
        int previous = getCount();
        selenium.scrollToElement(addButton);
        selenium.click(addButton);
        new WebDriverWait(driver, FORM_TIMEOUT).withMessage(label + ": Add work did not create a card")
                .until(ignored -> getCount() == previous + 1);
    }

    public String attemptThirdWork() {
        String state = getAddButtonState();
        if (state.equals("hidden")) {
            return "Add work is hidden; a third work cannot be requested.";
        }
        int previous = getCount();
        selenium.scrollToElement(addButton);
        driver.findElement(addButton).click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(ignored -> getCount() != previous);
        } catch (TimeoutException unchanged) {
            // A native disabled-button click leaves the count unchanged.
        }
        return "Native Add work click attempted; initial button state: " + state + ".";
    }

    public void setTitle(int number, String value) {
        setText(title(number), value);
    }

    public void setDescription(int number, String value) {
        setText(By.xpath(card(number) + "//label[normalize-space()='Description']/following-sibling::textarea"), value);
    }

    private void setText(By locator, String value) {
        WebElement field = selenium.waitUntilVisible(locator, FORM_TIMEOUT);
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (!value.isEmpty()) {
            field.sendKeys(value);
        }
        field.sendKeys(Keys.TAB);
    }

    public String getTitleValidation(int number) {
        List<WebElement> fields = driver.findElements(title(number));
        return fields.isEmpty() ? "" : fields.getFirst().getDomProperty("validationMessage");
    }

    public boolean isTitleMissingValidationDisplayed(int number) {
        List<WebElement> fields = driver.findElements(title(number));
        return !fields.isEmpty() && Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valueMissing && document.activeElement === arguments[0];", fields.getFirst()));
    }

    public String submit() {
        return profile.submitAndWaitForWorkAreasResult();
    }

    public String submitTitle(int number) {
        return profile.submitAndWaitForFieldValidationResult(title(number), label + " Title");
    }

    public void remove(int number) {
        int previous = getCount();
        By remove = By.xpath(card(number)
                + "/div[contains(concat(' ',normalize-space(@class),' '),' cluster ')]/button[normalize-space()='Remove']");
        selenium.scrollToElement(remove);
        selenium.click(remove);
        try {
            driver.switchTo().alert().accept();
        } catch (NoAlertPresentException noConfirmation) {
            // The current application removes a card immediately.
        }
        new WebDriverWait(driver, FORM_TIMEOUT).withMessage(label + ": Remove did not remove the selected card")
                .until(ignored -> getCount() == previous - 1);
    }

    public String getImageCounter(int number) {
        return selenium.waitUntilVisible(By.xpath(card(number) + "//label[starts-with(normalize-space(),'Images (')]"),
                FORM_TIMEOUT).getText().trim();
    }

    public List<String> getImageUrls(int number) {
        return driver.findElements(imagePreviews(number)).stream().map(image -> image.getDomAttribute("src")).toList();
    }

    public void clearImages(int number) {
        By remove = By.xpath(card(number) + "//button[contains(concat(' ',normalize-space(@class),' '),' work-image-remove ')]");
        while (!getImageUrls(number).isEmpty()) {
            int previous = getImageUrls(number).size();
            selenium.scrollToElement(remove);
            selenium.click(remove);
            new WebDriverWait(driver, FORM_TIMEOUT).withMessage(label + ": Remove image did not update the previews")
                    .until(ignored -> getImageUrls(number).size() == previous - 1);
        }
    }

    public String getImageInputState(int number) {
        List<WebElement> inputs = driver.findElements(imageInput(number));
        if (inputs.isEmpty() || !inputs.getFirst().isDisplayed()) {
            return "hidden";
        }
        return inputs.getFirst().isEnabled() ? "enabled" : "disabled";
    }

    public String uploadImage(int number, String file) {
        Path path = Path.of(file).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Work image not found: " + path);
        }
        WebElement input = selenium.waitUntilPresent(imageInput(number), FORM_TIMEOUT);
        if (!input.isEnabled()) {
            throw new IllegalStateException(label + ": Image input is disabled before the valid upload");
        }
        int expectedCount = getImageUrls(number).size() + 1;
        input.sendKeys(path.toString());
        return new WebDriverWait(driver, UPLOAD_TIMEOUT).ignoring(StaleElementReferenceException.class)
                .withMessage(label + ": Upload did not finish with a loaded preview and updated counter")
                .until(ignored -> {
                    String error = profile.getProfileFormErrorIfPresent();
                    if (!error.isBlank()) {
                        throw new IllegalStateException("Work image '" + path.getFileName() + "' upload failed: " + error);
                    }
                    List<WebElement> images = driver.findElements(imagePreviews(number));
                    if (isUploading(number) || images.size() != expectedCount
                            || !getImageCounter(number).equals("Images (" + expectedCount + "/3)")) {
                        return null;
                    }
                    WebElement image = images.getLast();
                    String source = image.getDomAttribute("src");
                    return isLoaded(image) && source != null && !source.isBlank() && !source.startsWith("blob:") ? source : null;
                });
    }

    public String attemptFourthImage(int number, String file) {
        String state = getImageInputState(number);
        if (!state.equals("enabled")) {
            return "Fourth selection blocked: image input is " + state + " at Images (3/3).";
        }
        Path path = Path.of(file).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Fourth-image file not found: " + path);
        }
        int previous = getImageUrls(number).size();
        driver.findElement(imageInput(number)).sendKeys(path.toString());
        try {
            return new WebDriverWait(driver, UPLOAD_TIMEOUT).ignoring(StaleElementReferenceException.class).until(ignored -> {
                if (isUploading(number)) {
                    return null;
                }
                String error = profile.getProfileFormErrorIfPresent();
                if (!error.isBlank()) {
                    return error;
                }
                int count = getImageUrls(number).size();
                return count != previous ? "The fourth selection changed the image count to " + count + "." : null;
            });
        } catch (TimeoutException noResult) {
            return "No rejection or changed image count appeared within " + UPLOAD_TIMEOUT.toSeconds() + " seconds.";
        }
    }

    private boolean isLoaded(WebElement image) {
        return image.isDisplayed() && "true".equals(image.getDomProperty("complete"))
                && Integer.parseInt(image.getDomProperty("naturalWidth")) > 0;
    }

    public boolean imagesLoaded(int number) {
        return new WebDriverWait(driver, FORM_TIMEOUT).ignoring(StaleElementReferenceException.class)
                .withMessage(label + ": Work image previews did not load").until(ignored -> {
                    List<WebElement> images = driver.findElements(imagePreviews(number));
                    return !images.isEmpty() && images.stream().allMatch(this::isLoaded);
                });
    }
}
