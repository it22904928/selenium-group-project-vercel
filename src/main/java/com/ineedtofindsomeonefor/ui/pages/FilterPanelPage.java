package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.interactions.Actions;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class FilterPanelPage extends BasePage {

    private static final Duration SEARCH_RESULTS_TIMEOUT = Duration.ofSeconds(60);
    private final By searchResultProfileControls = By.xpath(
            "//a[normalize-space()='View Profile'] | //button[normalize-space()='View Profile']");
    private final By noSearchResultsMessage = By.xpath(
            "//*[normalize-space(text())='No results. Try widening your filters.']");

    private final By browseProfessionsButton = By.xpath("//a[@href='/search?q=Plumbing']");
    private final By browseFriendLink = By.xpath("//a[@href='/search?q=Study Buddy']");

    private final By studyBuddyIntent = By.xpath("//div[contains(@class,'intent-chips')]//button[normalize-space()='Study Buddy']");
    private final By findFriendIntent = By.xpath("//div[contains(@class,'intent-chips')]//button[normalize-space()='Find a Friend']");
    private final By locationInput = By.xpath("//input[@placeholder='Colombo, Kandy...']");
    private final By mainCategorySelect = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Main category']]//select");
    private final By subCategorySelect = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Sub-category']]//select");
    private final By minRatingInput = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Min rating']]//input");
    private final By searchRadiusInput = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Search radius (km)']]//input");
    private final By map = By.cssSelector("div.leaflet-container");
    private final By selectedMapPin = By.cssSelector(".leaflet-marker-pane .leaflet-marker-icon");
    private final By zoomInButton = By.xpath("//a[contains(@class,'leaflet-control-zoom-in')]");
    private final By zoomOutButton = By.xpath("//a[contains(@class,'leaflet-control-zoom-out')]");
    private final By useMyLocationButton = By.xpath("//button[normalize-space()='Use my location']");
    private final By clearPinButton = By.xpath("//button[normalize-space()='Clear pin']");
    private final By currencySelect = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Preferred currency']]//select");

    public FilterPanelPage(WebDriver driver){
        super(driver);
    }

    public void clickBrowseProfessionals(){
        selenium.click(browseProfessionsButton);
    }

    public void clickBrowseFriends(){
        selenium.click(browseFriendLink);
    }

    public boolean isStudyBuddyIntentDisplayed() {
        return selenium.isDisplayed(studyBuddyIntent);
    }

    public void clickStudyBuddyIntent(){
        selenium.click(studyBuddyIntent);
    }

    public boolean isFindFriendIntentDisplayed() {
        return selenium.isDisplayed(findFriendIntent);
    }

    public void clickFindFriendIntent(){
        selenium.click(findFriendIntent);
    }

    public String getLocationPlaceholder() {
        return selenium.getAttribute(locationInput, "placeholder");
    }

    public void typeLocation(String location){
        selenium.type(locationInput, location);
    }

    public String getLocationValue(){
        return selenium.getValue(locationInput);
    }

    public void blurLocation() {
        selenium.pressKey(locationInput, Keys.TAB);
    }

    public LocationObservation observeLocation() {
        return waitForStableObservation("Location field and search state did not settle", () -> {
            WebElement input = selenium.findElement(locationInput);
            String fieldState = (String) selenium.executeScript("""
                    const input = arguments[0];
                    const linked = attribute => (input.getAttribute(attribute) || '')
                        .split(/\\s+/).map(id => document.getElementById(id)).filter(Boolean);
                    const visible = el => el.getClientRects().length > 0
                        && getComputedStyle(el).visibility === 'visible';
                    return JSON.stringify({
                        value: input.value, expanded: input.getAttribute('aria-expanded'),
                        suggestions: [...linked('aria-controls'), ...linked('aria-owns')]
                            .filter(visible).map(el => el.innerText),
                        datalistOptions: Array.from(input.list?.options || [], option => option.value),
                        valid: input.validity.valid, validationMessage: input.validationMessage,
                        ariaInvalid: input.getAttribute('aria-invalid'),
                        descriptions: [...linked('aria-describedby'), ...linked('aria-errormessage')]
                            .filter(visible).map(el => el.innerText)
                    });
                    """, input);
            return new LocationObservation(driver.getCurrentUrl(), fieldState,
                    selenium.findElements(selectedMapPin).stream().filter(WebElement::isDisplayed).count());
        });
    }

    private <T> T waitForStableObservation(String message, Supplier<T> readState) {
        AtomicReference<T> previous = new AtomicReference<>();
        long[] unchangedSince = {System.nanoTime()};
        return searchResultsWait().withMessage(message).until(d -> {
            T current = readState.get();
            long now = System.nanoTime();
            if (current == null || !current.equals(previous.getAndSet(current))) {
                unchangedSince[0] = now;
            }
            return now - unchangedSince[0] >= Duration.ofSeconds(2).toNanos() ? current : null;
        });
    }

    public record LocationObservation(String url, String fieldState, long visibleMapMarkers) {
        public List<String> invalidCoordinateParameters() {
            String query = URI.create(url).getRawQuery();
            if (query == null) {
                return List.of();
            }
            return Arrays.stream(query.split("&"))
                    .map(parameter -> parameter.split("=", 2))
                    .filter(parameter -> switch (parameter[0]) {
                        case "lat", "latitude" -> !isCoordinateInRange(parameter, 90);
                        case "lon", "lng", "longitude" -> !isCoordinateInRange(parameter, 180);
                        default -> false;
                    })
                    .map(parameter -> String.join("=", parameter))
                    .toList();
        }

        private static boolean isCoordinateInRange(String[] parameter, int limit) {
            if (parameter.length < 2) {
                return false;
            }
            try {
                double value = Double.parseDouble(URLDecoder.decode(parameter[1], StandardCharsets.UTF_8));
                return Double.isFinite(value) && Math.abs(value) <= limit;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
    }

    public int waitForVisibleSearchResults() {
        return searchResultsWait().withMessage("Professional search did not show any baseline results")
                .until(d -> {
                    int count = getVisibleSearchResultCount();
                    return count > 0 ? count : null;
                });
    }

    public void waitForNoSearchResults(String location) {
        searchResultsWait().withMessage("Search did not apply location " + location
                        + " and show the empty state with zero visible results")
                .until(d -> hasAppliedLocation(d.getCurrentUrl(), location)
                        && selenium.findElements(noSearchResultsMessage).stream().anyMatch(WebElement::isDisplayed)
                        && getVisibleSearchResultCount() == 0);
    }

    public void waitForAppliedLocation(String location) {
        searchResultsWait().withMessage("Search did not apply location " + location)
                .until(d -> hasAppliedLocation(d.getCurrentUrl(), location));
    }

    public ProfessionalResults observeProfessionalResults() {
        return waitForStableObservation("Professional search results did not settle", () -> {
            List<ProfessionalCard> cards = visibleSearchResultControls().stream()
                    .map(this::readProfessionalCard)
                    .toList();
            boolean emptyStateVisible = selenium.findElements(noSearchResultsMessage).stream()
                    .anyMatch(WebElement::isDisplayed);
            if (cards.isEmpty() && !emptyStateVisible) {
                return null;
            }
            return new ProfessionalResults(cards, emptyStateVisible);
        });
    }

    private ProfessionalCard readProfessionalCard(WebElement profileControl) {
        WebElement card = profileControl.findElement(By.xpath(
                "./ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' card ')][1]"));
        String subtitle = card.findElement(By.cssSelector(":scope > .cluster > .stack-sm > .muted")).getText();
        String[] details = subtitle.split(" - ", 3);
        String location = details.length > 1 ? details[1].trim() : "";
        return new ProfessionalCard(details[0].trim(), location);
    }

    public record ProfessionalCard(String profession, String location) {
        public boolean matches(String expectedProfession, String expectedLocation) {
            return profession.equals(expectedProfession) && location.equals(expectedLocation);
        }
    }

    public record ProfessionalResults(List<ProfessionalCard> cards, boolean emptyStateVisible) {}

    private boolean hasAppliedLocation(String url, String location) {
        String query = URI.create(url).getRawQuery();
        return query != null && Arrays.stream(query.split("&"))
                .filter(parameter -> parameter.startsWith("location="))
                .map(parameter -> URLDecoder.decode(parameter.substring("location=".length()), StandardCharsets.UTF_8))
                .anyMatch(location::equals);
    }

    private int getVisibleSearchResultCount() {
        return visibleSearchResultControls().size();
    }

    private List<WebElement> visibleSearchResultControls() {
        return selenium.findElements(searchResultProfileControls).stream()
                .filter(WebElement::isDisplayed)
                .toList();
    }

    private WebDriverWait searchResultsWait() {
        WebDriverWait wait = new WebDriverWait(driver, SEARCH_RESULTS_TIMEOUT);
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    public boolean isMainCategoryDisplayed() {
        return selenium.isDisplayed(mainCategorySelect);
    }

    public WebElement getMainCategoryElement() {
        return selenium.waitUntilVisible(mainCategorySelect);
    }

    public String getSelectMainCategory(){
        return selenium.getSelectedText(mainCategorySelect);
    }

    public void selectMainCategory(String category){
        selectCategoryWhenAvailable(mainCategorySelect, category);
    }

    public boolean isSubCategoryDisplayed() {
        return selenium.isDisplayed(subCategorySelect);
    }

    public String getSelectSubCategory(){
        return selenium.getSelectedText(subCategorySelect);
    }

    public void selectSubCategory(String category){
        selectCategoryWhenAvailable(subCategorySelect, category);
    }

    private void selectCategoryWhenAvailable(By locator, String category) {
        categoryWait().withMessage("Category option did not become selectable: " + category)
                .until(d -> {
                    WebElement dropdown = selenium.findElement(locator);
                    if (!dropdown.isDisplayed() || !dropdown.isEnabled()) {
                        return false;
                    }
                    Select select = new Select(dropdown);
                    if (select.getOptions().stream().noneMatch(option ->
                            option.isEnabled() && category.equals(option.getText().trim()))) {
                        return false;
                    }
                    select.selectByVisibleText(category);
                    return true;
                });
    }

    public List<String> getAvailableSubCategories() {
        return availableSubCategories(new Select(getSubCategoryElement()));
    }

    public SubCategoryState waitForSubCategoryRefresh(List<String> previousOptions) {
        return categoryWait().withMessage("Subcategory choices did not refresh after changing Main Category")
                .until(d -> {
                    WebElement dropdown = selenium.findElement(subCategorySelect);
                    if (!dropdown.isDisplayed() || !dropdown.isEnabled()) {
                        return null;
                    }
                    Select select = new Select(dropdown);
                    List<String> options = availableSubCategories(select);
                    if (options.isEmpty() || options.equals(previousOptions)) {
                        return null;
                    }
                    List<WebElement> selectedOptions = select.getAllSelectedOptions();
                    String selectedLabel = selectedOptions.isEmpty() ? "" : selectedOptions.getFirst().getText().trim();
                    return new SubCategoryState(options, selectedLabel, dropdown.getDomProperty("value"));
                });
    }

    private List<String> availableSubCategories(Select select) {
        return select.getOptions().stream()
                .filter(option -> option.isEnabled() && !"".equals(option.getDomProperty("value")))
                .map(option -> option.getText().trim())
                .toList();
    }

    private WebDriverWait categoryWait() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    public record SubCategoryState(List<String> availableOptions, String selectedLabel, String selectedValue) {}

    public WebElement getSubCategoryElement() {
        return selenium.waitUntilVisible(subCategorySelect);
    }

    public boolean isMinRatingDisplayed() {
        return selenium.isDisplayed(minRatingInput);
    }

    public void typeMinRating(String rating){
        selenium.type(minRatingInput, rating);
    }

    public String getMinRatingValue(){
        return selenium.getValue(minRatingInput);
    }

    public boolean isSearchRadiusDisplayed() {
        return selenium.isDisplayed(searchRadiusInput);
    }

    public void typeSearchRadius(String radius){
        selenium.type(searchRadiusInput, radius);
    }

    public String getSearchRadiusValue(){
        return selenium.getValue(searchRadiusInput);
    }

    public void blurSearchRadius() {
        selenium.pressKey(searchRadiusInput, Keys.TAB);
    }

    public void blurMinRating() {
        selenium.pressKey(minRatingInput, Keys.TAB);
    }

    public NumericValidation getSearchRadiusValidation() {
        return getNumericValidation(searchRadiusInput);
    }

    public NumericValidation getMinRatingValidation() {
        return getNumericValidation(minRatingInput);
    }

    /** Captures native HTML validity without invoking application validation. */
    private NumericValidation getNumericValidation(By locator) {
        WebElement input = selenium.waitUntilVisible(locator);
        List<?> state = (List<?>) selenium.executeScript("""
                const input = arguments[0], validity = input.validity;
                return [input.type, input.min, input.max, input.value, input.willValidate,
                        validity.valid, validity.rangeUnderflow, validity.rangeOverflow];
                """, input);
        return new NumericValidation((String) state.get(0), (String) state.get(1),
                (String) state.get(2), (String) state.get(3), (Boolean) state.get(4),
                (Boolean) state.get(5), (Boolean) state.get(6), (Boolean) state.get(7));
    }

    public record NumericValidation(String type, String min, String max, String value,
                                    boolean willValidate, boolean valid,
                                    boolean rangeUnderflow, boolean rangeOverflow) {}


    public boolean isMapDisplayed(){
        return selenium.isDisplayed(map);
    }

    public boolean isZoomInButtonDisplayed() {
        return selenium.isDisplayed(zoomInButton);
    }

    public void clickZoomInButton(){

        selenium.click(zoomInButton);
    }

    public boolean isZoomOutButtonDisplayed() {
        return selenium.isDisplayed(zoomOutButton);
    }

    public void clickZoomOutButton(){
        selenium.click(zoomOutButton);
    }

    public boolean isUseMyLocationButtonDisplayed() {
        return selenium.isDisplayed(useMyLocationButton);
    }

    public void clickUseMyLocationButton(){
        selenium.click(useMyLocationButton);
    }

    public boolean isSelectedMapPinDisplayed() {
        return selenium.isDisplayed(selectedMapPin);
    }

    public boolean isClearPinButtonDisplayed() {
        return selenium.isDisplayed(clearPinButton);
    }

    public void clickClearPinButton(){
        selenium.click(clearPinButton);
    }

    public void selectLocationOnMap() {

        WebElement mapElement = selenium.waitUntilVisible(map, Duration.ofSeconds(20));

        selenium.scrollToElement(map);

        new Actions(driver).moveToElement(mapElement).click().perform();
    }


    public boolean isCurrencyDisplayed() {
        return selenium.isDisplayed(currencySelect);
    }

    public void selectCurrency(String currency){
        selenium.selectByVisibleText(currencySelect, currency);
    }

    public String getSelectedCurrency(){
        return selenium.getSelectedText(currencySelect);
    }


    private String selectAnotherOption(By locator) {

        Select dropdown =
                new Select(selenium.waitUntilVisible(locator));

        String currentValue =
                dropdown.getFirstSelectedOption().getText().trim();

        for (WebElement option : dropdown.getOptions()) {

            String text = option.getText().trim();
            String value = option.getAttribute("value");

            if (option.isEnabled()
                    && value != null
                    && !value.isBlank()
                    && !text.isBlank()
                    && !text.equals(currentValue)) {

                selenium.selectByVisibleText(locator, text);
                return text;
            }
        }

        throw new IllegalStateException(
                "No alternative option available for: " + locator
        );
    }

    public String selectAnotherMainCategory() {
        return selectAnotherOption(mainCategorySelect);
    }

    public String selectAnotherSubCategory() {
        return selectAnotherOption(subCategorySelect);
    }

    public String selectAnotherCurrency() {
        return selectAnotherOption(currencySelect);
    }
}
