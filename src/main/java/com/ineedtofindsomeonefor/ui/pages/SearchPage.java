package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Page object for the location and profession filters on the search page. */
public class SearchPage extends BasePage {
    private static final Duration SEARCH_RESULTS_TIMEOUT = Duration.ofSeconds(60);

    private final By locationFilter = By.xpath(
            "//input[@name='location' or @id='location' or @placeholder='Colombo, Kandy...']");
    private final By mainCategoryFilter = By.xpath(
            "//label[normalize-space()='Main category']/following-sibling::select"
                    + " | //select[@name='category' or @name='mainCategory' or @id='category']");
    private final By subCategoryFilter = By.xpath(
            "//label[normalize-space()='Sub-category']/following-sibling::select"
                    + " | //select[@name='subCategory' or @name='subcategory' or @id='subCategory']");
    private final By noResultsMessage =
            By.xpath("//*[normalize-space(text())='No results. Try widening your filters.']");
    // Search cards are rendered as divs on the current page, not <article>
    // elements. Each card has one stable View Profile control.
    private final By searchResults = By.xpath(
            "//a[normalize-space()='View Profile'] | //button[normalize-space()='View Profile']");
    private final By profileLinks = By.xpath("//a[normalize-space()='View Profile']");
    private final By firstProfileName = By.xpath(
            "(//a[normalize-space()='View Profile']"
                    + "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' card ')][1]"
                    + "//div[contains(concat(' ', normalize-space(@class), ' '), ' h3 ')])[1]");
    private final By messageButtons = By.xpath("//button[normalize-space()='Message']");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void setLocationFilter(String location) {
        selenium.type(locationFilter, location);
        selenium.waitUntilUrlContains("location=");
    }

    public String getLocationFilter() {
        return selenium.getValue(locationFilter);
    }

    public String getNoResultsMessage() {
        return selenium.getText(noResultsMessage);
    }

    public int getSearchResultCount() {
        new WebDriverWait(driver, SEARCH_RESULTS_TIMEOUT)
                .withMessage("Search results did not finish loading within "
                        + SEARCH_RESULTS_TIMEOUT.getSeconds() + " seconds")
                .until(ignored ->
                !driver.findElements(searchResults).isEmpty()
                        || !driver.findElements(noResultsMessage).isEmpty());
        return selenium.findElements(searchResults).size();
    }

    /** Opens the request form from the first search result card. */
    public void clickFirstMessageButton() {
        int resultCount = getSearchResultCount();
        if (resultCount == 0) {
            throw new IllegalStateException("Cannot open a message request because the search returned no results");
        }
        selenium.click(messageButtons);
    }

    /** Returns the destination of the first result card's View Profile link. */
    public String getFirstProfileUrl() {
        int resultCount = getSearchResultCount();
        if (resultCount == 0) {
            throw new IllegalStateException("No search result is available to read a profile link from");
        }
        return selenium.waitUntilClickable(profileLinks).getAttribute("href");
    }

    /** Returns the displayed name from the same card as the first View Profile link. */
    public String getFirstProfileName() {
        int resultCount = getSearchResultCount();
        if (resultCount == 0) {
            throw new IllegalStateException("No search result is available to read a profile name from");
        }
        return selenium.getText(firstProfileName).trim();
    }

    /** Opens the first result card's user profile, switching tabs if the link opens one. */
    public void openFirstProfile() {
        int resultCount = getSearchResultCount();
        if (resultCount == 0) {
            throw new IllegalStateException("Cannot open a profile because the search returned no results");
        }

        String currentUrl = driver.getCurrentUrl();
        Set<String> existingWindows = driver.getWindowHandles();
        selenium.click(profileLinks);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .withMessage("View Profile did not navigate to a profile page")
                .until(ignored -> driver.getWindowHandles().size() > existingWindows.size()
                        || !driver.getCurrentUrl().equals(currentUrl));
        driver.getWindowHandles().stream()
                .filter(handle -> !existingWindows.contains(handle))
                .findFirst()
                .ifPresent(handle -> driver.switchTo().window(handle));
    }

    public void clearLocationFilter() {
        selenium.clear(locationFilter);
    }

    public void selectMainCategory(String mainCategory) {
        waitForOption(mainCategoryFilter, mainCategory);
        selenium.selectByVisibleText(mainCategoryFilter, mainCategory);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("Main category did not become selected: " + mainCategory)
                .until(ignored -> mainCategory.equals(getMainCategoryFilter().trim()));
    }

    public String getMainCategoryFilter() {
        return selenium.getSelectedText(mainCategoryFilter);
    }

    public void selectSubCategory(String subCategory) {
        // Selecting the already-selected profession must be a no-op. Otherwise
        // the site appends a second category_id query parameter to the URL.
        if (driver.getCurrentUrl().contains("category_id=")
                && subCategory.equalsIgnoreCase(getSubCategoryFilter())) {
            normalizeCategoryIdParameter();
            return;
        }
        selenium.selectByVisibleTextWhenAvailable(subCategoryFilter, subCategory);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("Subcategory did not become selected: " + subCategory)
                .until(ignored -> subCategory.equalsIgnoreCase(getSubCategoryFilter().trim()));
        selenium.waitUntilUrlContains("category_id=");
        normalizeCategoryIdParameter();
    }

    public String getSubCategoryFilter() {
        return selenium.getSelectedText(subCategoryFilter);
    }

    public String getSubCategoryFilterValue() {
        return selenium.getAttribute(subCategoryFilter, "value");
    }

    private void waitForOption(By select, String text) {
        By option = By.xpath("(" + select.toString().substring(select.toString().indexOf(':') + 1)
                + ")/option[normalize-space()=" + quoteXPath(text) + "]");
        selenium.waitUntilPresent(option);
    }

    private String quoteXPath(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        return "concat('" + value.replace("'", "',\"'\",'") + "')";
    }

    /**
     * The search page can append the same category parameter more than once
     * while its filters update. Keep the first value and preserve every other
     * query parameter so the browser remains on the same search.
     */
    private void normalizeCategoryIdParameter() {
        String currentUrl = driver.getCurrentUrl();
        int queryStart = currentUrl.indexOf('?');
        if (queryStart < 0) {
            return;
        }

        String beforeQuery = currentUrl.substring(0, queryStart);
        String queryAndFragment = currentUrl.substring(queryStart + 1);
        String fragment = "";
        int fragmentStart = queryAndFragment.indexOf('#');
        if (fragmentStart >= 0) {
            fragment = queryAndFragment.substring(fragmentStart);
            queryAndFragment = queryAndFragment.substring(0, fragmentStart);
        }

        String[] parameters = queryAndFragment.split("&", -1);
        List<String> normalized = new ArrayList<>();
        boolean categoryFound = false;
        boolean changed = false;
        for (String parameter : parameters) {
            if (parameter.startsWith("category_id=")) {
                if (categoryFound) {
                    changed = true;
                    continue;
                }
                categoryFound = true;
            }
            normalized.add(parameter);
        }
        if (changed) {
            String canonicalUrl = beforeQuery + "?" + String.join("&", normalized) + fragment;
            // Avoid another server-side filter request, which would append the
            // parameter again; this only canonicalizes the visible URL.
            ((JavascriptExecutor) driver).executeScript(
                    "window.history.replaceState({}, document.title, arguments[0]);", canonicalUrl);
        }
    }
}
