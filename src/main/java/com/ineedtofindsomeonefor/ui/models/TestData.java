package com.ineedtofindsomeonefor.ui.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestData {

    private String tcId;
    private String loginEmail;
    private String loginPassword;
    private String greetingText;
    private String location;
    private String mainCategory;
    private String subCategory;
    private String minRating;
    private String searchRadius;
    private String nextMainCategory;
    private String searchUrl;

    private String role;
    private String displayName;
    private String profileImage;
    private String gender;
    private String countryCode;
    private String city;
    private String bio;
    private String primaryWorkArea;
    private String preferredSurroundingAreas;
    private String specialtyCategory;
    private String specialtySubCategory;
    private String comparisonSpecialtyCategory;
    private String comparisonSpecialtySubCategory;
    private String specialtyRequiredMessage;
    private String tagUsingEnter;
    private String tagUsingComma;
    private String tagUsingButton;
    private String experienceInput;
    private String experienceErrorPattern;
    private String hourlyRate;
    private String rateCurrency;
    private String workTitle;
    private String workDescription;
    private String workImage;
    private String workTitleErrorPattern;
    private java.util.List<String> workImages;
    private String workImageLimitErrorPattern;
    private String serviceRadiusInput;
    private String serviceRadiusErrorPattern;
    private int mapClickOffsetX;
    private int mapClickOffsetY;
    private int mapDragOffsetX;
    private int mapDragOffsetY;
    private int geolocationTimeoutSeconds;
    private int mapCenterTolerancePixels;
    private String serviceLocationName;
    private Double serviceLatitude;
    private Double serviceLongitude;
    private double serviceLocationTolerance;
    private String profileUpdateMessage;
    private String emailEditAttempt;
    private boolean generateOversizedImage;
    private String profileImageSizeErrorPattern;
    private String profileImageFormatErrorMessage;
    private Double profileImageCropZoom;
    private String displayNameValidationMessage;
    private String countryCodeErrorPattern;
    private String cityErrorPattern;
    private int bioMaxLength;
    private int bioTestLength;
    private String bioLengthErrorPattern;
    private long stepDelayMs;

    // Registration JSON fields are loaded by commonDataProvider into this model.
    private String registerEmail;
    private String registerPassword;
    private String registeringAs;
    private String bornCity;
    private String bornCountry;
    private String detailsBio;
    private String verificationEmail;
    private String verificationCode;
    private String verificationButton;
    private String googleEmailProperty;
    private String googlePasswordProperty;
    private String passwordTestDescription;
    private boolean passwordExpectedValid;
    private String passwordExpectedMessage;

    private String createAccountButton;
    private String bothCreateAccountButton;
    private boolean selectTermsCheckbox;
    private boolean clickAgreeButton;

    private String bothRegisterEmail;
    private String bothRegisterPassword;
    private String bothDisplayName;
    private String bothRole;
    private String bothSpecialCategory;
    private String bothSubCategory;
    private String bothExperiencedYears;
    private String bothHourlyRate;
    private String bothPrimaryWorkArea;
    private String bothPreferredArea;
    private String bothRateCurrency;
    private String bothServiceRadius;
    private boolean bothServiceLocationPin;
    private boolean bothUseMyLocation;
    private boolean bothClearPin;
    private String bothCity;
    private String bothCountry;
    private String bothBio;

}
