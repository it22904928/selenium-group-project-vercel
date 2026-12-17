package com.ineedtofindsomeonefor.ui.functions;


import com.ineedtofindsomeonefor.ui.pages.FilterPanelPage;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class FilterPanelFunctions {

    private final  FilterPanelPage filterPanelPage;


    public FilterPanelFunctions(WebDriver driver){
        this.filterPanelPage = new FilterPanelPage(driver);
    }

    public FilterPanelPage getFilterPanelPage(){
        return  filterPanelPage;
    }


    public void clickBrowseProfessionals() {
        filterPanelPage.clickBrowseProfessionals();
    }

    public void clickBrowseFriends() {
        filterPanelPage.clickBrowseFriends();
    }

    public void clickFindFriendIntent(){
        filterPanelPage.clickFindFriendIntent();
    }

    public void clickStudyBuddyIntent(){
        filterPanelPage.clickStudyBuddyIntent();
    }

    public String getLocationPlaceholder(){
        return filterPanelPage.getLocationPlaceholder();
    }

    public void enterLocation(String location){
        filterPanelPage.typeLocation(location);
    }

    public String getLocationValue(){
        return filterPanelPage.getLocationValue();
    }

    public void blurLocation() {
        filterPanelPage.blurLocation();
    }

    public FilterPanelPage.LocationObservation observeLocation() {
        return filterPanelPage.observeLocation();
    }

    public int waitForVisibleSearchResults() {
        return filterPanelPage.waitForVisibleSearchResults();
    }

    public void waitForAppliedLocation(String location) {
        filterPanelPage.waitForAppliedLocation(location);
    }

    public FilterPanelPage.ProfessionalResults observeProfessionalResults() {
        return filterPanelPage.observeProfessionalResults();
    }

    public void waitForNoSearchResults(String location) {
        filterPanelPage.waitForNoSearchResults(location);
    }

    public boolean isMainCategoryDisplayed() {
        return filterPanelPage.isMainCategoryDisplayed();
    }

    public String getSelectMainCategory(){
        return filterPanelPage.getSelectMainCategory();
    }

    public void selectMainCategory(String mainCategory){
        filterPanelPage.selectMainCategory(mainCategory);
    }

    public boolean isSubCategoryDisplayed(){
        return filterPanelPage.isSubCategoryDisplayed();
    }

    public String getSelectSubCategory(){
        return filterPanelPage.getSelectSubCategory();
    }

    public void selectSubCategory(String subCategory){
        filterPanelPage.selectSubCategory(subCategory);
    }

    public List<String> getAvailableSubCategories() {
        return filterPanelPage.getAvailableSubCategories();
    }

    public FilterPanelPage.SubCategoryState waitForSubCategoryRefresh(List<String> previousOptions) {
        return filterPanelPage.waitForSubCategoryRefresh(previousOptions);
    }

    public boolean isMinRatingDisplayed(){
        return filterPanelPage.isMinRatingDisplayed();
    }

    public String getMinRatingValue(){
        return filterPanelPage.getMinRatingValue();
    }

    public void enterMinRating(String rating){
        filterPanelPage.typeMinRating(rating);
    }

    public boolean isSearchRadiusDisplayed(){
        return filterPanelPage.isSearchRadiusDisplayed();
    }

    public void enterSearchRadius(String radius){
        filterPanelPage.typeSearchRadius(radius);
    }

    public String getSearchRadiusValue(){
        return filterPanelPage.getSearchRadiusValue();
    }

    public void blurSearchRadius() {
        filterPanelPage.blurSearchRadius();
    }

    public void blurMinRating() {
        filterPanelPage.blurMinRating();
    }

    public FilterPanelPage.NumericValidation getSearchRadiusValidation() {
        return filterPanelPage.getSearchRadiusValidation();
    }

    public FilterPanelPage.NumericValidation getMinRatingValidation() {
        return filterPanelPage.getMinRatingValidation();
    }

    public boolean isMapDisplayed() {
        return filterPanelPage.isMapDisplayed();
    }

    public boolean isZoomInButtonDisplayed() {
        return filterPanelPage.isZoomInButtonDisplayed();
    }

    public boolean isZoomOutButtonDisplayed() {
        return filterPanelPage.isZoomOutButtonDisplayed();
    }

    public void clickZoomIn() {
        filterPanelPage.clickZoomInButton();
    }

    public void clickZoomOut() {
        filterPanelPage.clickZoomOutButton();
    }

    public boolean isUseMyLocationButtonDisplayed() {
        return filterPanelPage.isUseMyLocationButtonDisplayed();
    }

    public void clickUseMyLocation() {
        filterPanelPage.clickUseMyLocationButton();
    }

    public void selectLocationOnMap() {
        filterPanelPage.selectLocationOnMap();
    }

    public boolean isSelectedMapPinDisplayed() {
        return filterPanelPage.isSelectedMapPinDisplayed();
    }


    public boolean isClearPinButtonDisplayed() {
        return filterPanelPage.isClearPinButtonDisplayed();
    }

    public void clickClearPin() {
        filterPanelPage.clickClearPinButton();
    }

    public boolean isPreferredCurrencyDisplayed() {
        return filterPanelPage.isCurrencyDisplayed();
    }

    public String getSelectedPreferredCurrency() {
        return filterPanelPage.getSelectedCurrency();
    }

    public void selectPreferredCurrency(String currency) {
        filterPanelPage.selectCurrency(currency);
    }

    public String selectAnotherMainCategory() {
        return filterPanelPage.selectAnotherMainCategory();
    }

    public String selectAnotherSubCategory() {
        return filterPanelPage.selectAnotherSubCategory();
    }

    public String selectAnotherCurrency() {
        return filterPanelPage.selectAnotherCurrency();
    }

    public boolean areAllFilterControlsDisplayed() {
        return isMainCategoryDisplayed()
                && isSubCategoryDisplayed()
                && isMinRatingDisplayed()
                && isSearchRadiusDisplayed()
                && isMapDisplayed()
                && isZoomInButtonDisplayed()
                && isZoomOutButtonDisplayed()
                && isUseMyLocationButtonDisplayed()
                && isPreferredCurrencyDisplayed();
    }
}
