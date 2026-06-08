package pages;

import framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for Profile Page
 * Handles user profile management, statistics viewing, and account operations
 */
public class ProfilePage extends BasePage {

    // ============ Profile Panel Section ============
    private By profilePanel = By.cssSelector("[data-testid='view-profile']");
    private By profileTitle = By.cssSelector("[data-testid='profile-title']");

    // ============ Profile Form Section ============
    private By profileForm = By.cssSelector("[data-testid='profile-form']");
    private By profileNameLabel = By.cssSelector("[data-testid='hello-user']");
    private By profileNameInput = By.cssSelector("[data-testid='input-profile-name']");
    private By profileSaveButton = By.cssSelector("[data-testid='btn-save-profile']");

    // ============ Profile Messages Section ============
    private By profileErrorMessage = By.cssSelector("[data-testid='error-profile']");
    private By profileSuccessMessage = By.cssSelector("[data-testid='profile-message']");

    // ============ Profile Statistics Section ============
    private By profileStats = By.cssSelector("[data-testid='profile-stats']");
    private By profileStatsWins = By.cssSelector("[data-testid='profile-wins']");
    private By profileStatsLosses = By.cssSelector("[data-testid='profile-losses']");
    private By profileStatsDraws = By.cssSelector("[data-testid='profile-draws']");

    // ============ Account Management Section ============
    private By deleteAccountButton = By.cssSelector("[data-testid='btn-delete-account']");

    // ============ Navigation Section ============
    private By navBar = By.cssSelector("[data-testid='nav']");

    /**
     * Constructor with implicit page load wait
     */
    public ProfilePage() {
        waitForProfilePageToLoad();
    }

    /**
     * Wait for the profile page to fully load
     */
    public ProfilePage waitForProfilePageToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(profilePanel), 10);
        wait.until(ExpectedConditions.visibilityOfElementLocated(profileForm), 10);
        return this;
    }

    /**
     * Verify profile page is loaded and functional
     */
    public boolean isProfilePageLoaded() {
        return isVisible(profilePanel, 5) && isVisible(profileForm, 5);
    }

    // ============ Page Information Methods ============

    /**
     * Get the profile page title
     */
    public String getProfileTitle() {
        return getTextFromWebElement(profileTitle);
    }

    /**
     * Verify profile page title is correct
     */
    public boolean isProfileTitleCorrect() {
        String title = getProfileTitle();
        return title != null && (title.contains("Profile") || title.contains("پروفایل"));
    }

    /**
     * Check if profile panel is visible
     */
    public boolean isProfilePanelVisible() {
        return isVisible(profilePanel, 5);
    }

    /**
     * Check if profile form is visible
     */
    public boolean isProfileFormVisible() {
        return isVisible(profileForm, 5);
    }

    // ============ Profile Name Methods ============

    /**
     * Get the profile name label text
     */
    public String getProfileNameLabel() {
        return getTextFromWebElement(profileNameLabel);
    }

    /**
     * Get current username displayed in the input field
     */
    public String getCurrentUsername() {
        return findWebElement(profileNameInput).getAttribute("value");
    }

    /**
     * Set a new username
     */
    public ProfilePage setUsername(String newUsername) {
        clickOnElement(profileNameInput);
        findWebElement(profileNameInput).clear();
        typeText(profileNameInput, newUsername);
        return this;
    }

    /**
     * Clear the username field
     */
    public ProfilePage clearUsernameField() {
        clickOnElement(profileNameInput);
        findWebElement(profileNameInput).clear();
        return this;
    }

    /**
     * Get the username field placeholder
     */
    public String getUsernameFieldPlaceholder() {
        return findWebElement(profileNameInput).getAttribute("placeholder");
    }

    /**
     * Check if username field is required
     */
    public boolean isUsernameFieldRequired() {
        String required = findWebElement(profileNameInput).getAttribute("required");
        return required != null && !required.isEmpty();
    }

    /**
     * Get minimum length requirement for username
     */
    public int getUsernameMinLength() {
        String minLength = findWebElement(profileNameInput).getAttribute("minlength");
        return minLength != null ? Integer.parseInt(minLength) : -1;
    }

    // ============ Profile Save Methods ============

    /**
     * Click the save button to update profile
     */
    public ProfilePage clickSaveButton() {
        clickOnElement(profileSaveButton);
        wait.waitFor(1000);
        return this;
    }

    /**
     * Update username and save
     */
    public ProfilePage updateUsername(String newUsername) {
        setUsername(newUsername);
        clickSaveButton();
        return this;
    }

    /**
     * Check if save button is enabled
     */
    public boolean isSaveButtonEnabled() {
        String disabled = findWebElement(profileSaveButton).getAttribute("disabled");
        return disabled == null || disabled.isEmpty() || disabled.equals("false");
    }

    /**
     * Get save button text
     */
    public String getSaveButtonText() {
        return getTextFromWebElement(profileSaveButton);
    }

    // ============ Error Message Methods ============

    /**
     * Check if error message is displayed
     */
    public boolean isErrorMessageDisplayed() {
        return isVisible(profileErrorMessage, 2);
    }

    /**
     * Get the error message text
     */
    public String getErrorMessage() {
        return isErrorMessageDisplayed() ? getTextFromWebElement(profileErrorMessage) : null;
    }

    /**
     * Check if error message contains specific text
     */
    public boolean doesErrorContainText(String text) {
        String errorMsg = getErrorMessage();
        return errorMsg != null && errorMsg.contains(text);
    }

    /**
     * Get error message type (e.g., "username already exists", "too short")
     */
    public String getErrorType() {
        String errorMsg = getErrorMessage();
        if (errorMsg == null) return null;

        if (errorMsg.contains("already") || errorMsg.contains("exists")) {
            return "ALREADY_EXISTS";
        } else if (errorMsg.contains("short") || errorMsg.contains("length")) {
            return "TOO_SHORT";
        } else if (errorMsg.contains("empty") || errorMsg.contains("required")) {
            return "EMPTY";
        }
        return "UNKNOWN";
    }

    /**
     * Wait for error message to appear
     */
    public ProfilePage waitForErrorMessage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(profileErrorMessage), 5);
        return this;
    }

    // ============ Success Message Methods ============

    /**
     * Check if success message is displayed
     */
    public boolean isSuccessMessageDisplayed() {
        return isVisible(profileSuccessMessage, 2);
    }

    /**
     * Get the success message text
     */
    public String getSuccessMessage() {
        return isSuccessMessageDisplayed() ? getTextFromWebElement(profileSuccessMessage) : null;
    }

    /**
     * Check if success message contains specific text
     */
    public boolean doesSuccessContainText(String text) {
        String successMsg = getSuccessMessage();
        return successMsg != null && successMsg.contains(text);
    }

    /**
     * Wait for success message to appear
     */
    public ProfilePage waitForSuccessMessage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(profileSuccessMessage), 5);
        return this;
    }

    /**
     * Clear success message (wait for it to disappear)
     */
    public ProfilePage waitForSuccessMessageDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(profileSuccessMessage), 5);
        return this;
    }

    // ============ Profile Statistics Methods ============

    /**
     * Check if profile statistics section is visible
     */
    public boolean isProfileStatsVisible() {
        return isVisible(profileStats, 5);
    }

    /**
     * Get number of wins
     */
    public int getProfileWins() {
        if (isVisible(profileStatsWins, 2)) {
            String winsText = getTextFromWebElement(profileStatsWins);
            return parseStatNumber(winsText);
        }
        return -1;
    }

    /**
     * Get number of losses
     */
    public int getProfileLosses() {
        if (isVisible(profileStatsLosses, 2)) {
            String lossesText = getTextFromWebElement(profileStatsLosses);
            return parseStatNumber(lossesText);
        }
        return -1;
    }

    /**
     * Get number of draws
     */
    public int getProfileDraws() {
        if (isVisible(profileStatsDraws, 2)) {
            String drawsText = getTextFromWebElement(profileStatsDraws);
            return parseStatNumber(drawsText);
        }
        return -1;
    }

    /**
     * Get total games played
     */
    public int getTotalGamesPlayed() {
        int wins = getProfileWins();
        int losses = getProfileLosses();
        int draws = getProfileDraws();

        if (wins < 0 || losses < 0 || draws < 0) {
            return -1;
        }
        return wins + losses + draws;
    }

    /**
     * Get win rate percentage
     */
    public double getWinRate() {
        int total = getTotalGamesPlayed();
        if (total == 0) return 0.0;
        return (getProfileWins() * 100.0) / total;
    }

    /**
     * Verify win statistics increased
     */
    public boolean hasPlayedGames() {
        return getTotalGamesPlayed() > 0;
    }

    /**
     * Get all statistics as formatted string
     */
    public String getFormattedStatistics() {
        int wins = getProfileWins();
        int losses = getProfileLosses();
        int draws = getProfileDraws();
        return String.format("W: %d | L: %d | D: %d | Total: %d", wins, losses, draws, wins + losses + draws);
    }

    /**
     * Parse statistic number from text
     */
    private int parseStatNumber(String text) {
        if (text == null || text.isEmpty()) return -1;
        try {
            return Integer.parseInt(text.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ============ Account Management Methods ============

    /**
     * Check if delete account button is visible
     */
    public boolean isDeleteAccountButtonVisible() {
        return isVisible(deleteAccountButton, 2);
    }

    /**
     * Get delete account button text
     */
    public String getDeleteAccountButtonText() {
        return getTextFromWebElement(deleteAccountButton);
    }

    /**
     * Click delete account button (triggers confirmation dialog)
     */
    public ProfilePage clickDeleteAccount() {
        clickOnElement(deleteAccountButton);
        return this;
    }

    /**
     * Delete account with confirmation
     */
    public ProfilePage deleteAccountWithConfirmation() {
        clickDeleteAccount();
        acceptAlert();
        wait.waitFor(1000);
        return this;
    }

    /**
     * Delete account and cancel confirmation
     */
    public ProfilePage cancelDeleteAccount() {
        clickDeleteAccount();
        dismissAlert();
        return this;
    }

    /**
     * Get the confirmation dialog message
     */
    public String getDeleteConfirmationMessage() {
        try {
            return getAlertText();
        } catch (Exception e) {
            return null;
        }
    }

    // ============ Navigation Methods ============

    /**
     * Check if navigation bar is visible
     */
    public boolean isNavigationBarVisible() {
        return isVisible(navBar, 2);
    }

    // ============ Validation Methods ============

    /**
     * Validate that profile form is in edit mode
     */
    public boolean isProfileFormInEditMode() {
        return isVisible(profileForm, 2) && isSaveButtonEnabled();
    }

    /**
     * Verify username is not empty
     */
    public boolean isUsernameNotEmpty() {
        String username = getCurrentUsername();
        return username != null && !username.trim().isEmpty();
    }

    /**
     * Validate username format (minimum length)
     */
    public boolean isUsernameValid() {
        String username = getCurrentUsername();
        int minLength = getUsernameMinLength();

        if (minLength < 0) return true; // No validation requirement
        return username != null && username.length() >= minLength;
    }

    /**
     * Check if username has changed from original
     */
    public boolean hasUsernameChanged(String originalUsername) {
        return !getCurrentUsername().equals(originalUsername);
    }

    // ============ General Page Methods ============

    /**
     * Refresh the profile page
     */
    public ProfilePage refresh() {
        refreshPage();
        waitForProfilePageToLoad();
        return this;
    }

    /**
     * Get current page URL
     */
    public String getCurrentPageUrl() {
        return getCurrentUrl();
    }

    /**
     * Wait for profile page to be ready for interaction
     */
    public ProfilePage waitUntilReady() {
        wait.until(ExpectedConditions.elementToBeClickable(profileNameInput), 10);
        return this;
    }

    /**
     * Scroll profile form into view
     */
    public ProfilePage scrollToForm() {
        WebElement form = findWebElement(profileForm);
        if (form != null) {
            scrollUpToElement(form);
        }
        return this;
    }

    /**
     * Scroll profile stats into view
     */
    public ProfilePage scrollToStats() {
        WebElement stats = findWebElement(profileStats);
        if (stats != null) {
            scrollUpToElement(stats);
        }
        return this;
    }

    // ============ Common Operations ============

    /**
     * Complete flow: Update username and verify success
     */
    public ProfilePage updateUsernameAndVerify(String newUsername) {
        setUsername(newUsername);
        clickSaveButton();
        waitForSuccessMessage();
        return this;
    }

    /**
     * Complete flow: Attempt update and handle error
     */
    public ProfilePage updateUsernameAndCheckError(String newUsername) {
        setUsername(newUsername);
        clickSaveButton();
        waitForErrorMessage();
        return this;
    }

    /**
     * Get summary of profile data
     */
    public String getProfileSummary() {
        return String.format(
            "Username: %s | %s | Wins: %d, Losses: %d, Draws: %d",
            getCurrentUsername(),
            getProfileTitle(),
            getProfileWins(),
            getProfileLosses(),
            getProfileDraws()
        );
    }
}

