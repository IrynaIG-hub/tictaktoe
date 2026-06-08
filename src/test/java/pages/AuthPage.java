package pages;

import framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

/**
 * Page Object for Authentication Page (Login/Register)
 * Handles user authentication, login, and registration flows
 */
public class AuthPage extends BasePage {

    // ============ Authentication Form Section ============
    private By authForm = By.cssSelector("[data-testid='auth-form']");
    private By authTitle = By.cssSelector("[data-testid='auth-title']");
    private By authSubtitle = By.cssSelector("[data-testid='auth-subtitle']");

    // ============ Username Input Section ============
    private By usernameLabel = By.cssSelector("[data-testid='label-auth-name']");
    private By usernameInput = By.cssSelector("[data-testid='input-name']");

    // ============ Action Buttons ============
    private By registerButton = By.cssSelector("[data-testid='btn-register']");
    private By loginButton = By.cssSelector("[data-testid='btn-login']");
    private By switchModeButton = By.cssSelector("[data-testid='btn-switch-mode']");

    // ============ Error Messages ============
    private By errorMessage = By.cssSelector("[data-testid='error-auth']");

    /**
     * Constructor with implicit page load wait
     */
    public AuthPage() {
        waitForAuthPageToLoad();
    }

    /**
     * Wait for authentication page to fully load
     */
    public AuthPage waitForAuthPageToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(authForm), 10);
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput), 10);
        return this;
    }

    /**
     * Verify auth page is loaded
     */
    public boolean isAuthPageLoaded() {
        return isVisible(authForm, 5) && isVisible(usernameInput, 5);
    }

    // ============ Page Information Methods ============

    /**
     * Get the authentication form title
     */
    public String getAuthTitle() {
        return getTextFromWebElement(authTitle);
    }

    /**
     * Get the authentication form subtitle
     */
    public String getAuthSubtitle() {
        return getTextFromWebElement(authSubtitle);
    }

    /**
     * Check if this is login mode
     */
    public boolean isLoginMode() {
        String title = getAuthTitle();
        return title != null && (title.toLowerCase().contains("login") || title.toLowerCase().contains("ورود"));
    }

    /**
     * Check if this is register mode
     */
    public boolean isRegisterMode() {
          return isRegisterButtonVisible();
    }

    // ============ Username Input Methods ============

    /**
     * Get username label text
     */
    public String getUsernameLabel() {
        return getTextFromWebElement(usernameLabel);
    }

    /**
     * Enter username
     */
    public AuthPage enterUsername(String username) {
        clickOnElement(usernameInput);
        findWebElement(usernameInput).clear();
        typeText(usernameInput, username);
        return this;
    }

    /**
     * Get username from input field
     */
    public String getUsername() {
        return findWebElement(usernameInput).getAttribute("value");
    }

    /**
     * Clear username field
     */
    public AuthPage clearUsername() {
        clickOnElement(usernameInput);
        findWebElement(usernameInput).clear();
        return this;
    }

    /**
     * Check if username field is required
     */
    public boolean isUsernameRequired() {
        String required = findWebElement(usernameInput).getAttribute("required");
        return required != null && !required.isEmpty();
    }

    /**
     * Get minimum username length
     */
    public int getMinUsernameLength() {
        String minLength = findWebElement(usernameInput).getAttribute("minlength");
        return minLength != null ? Integer.parseInt(minLength) : -1;
    }

    // ============ Action Button Methods ============

    /**
     * Click login button
     */
    public GamePage clickLogin() {
        clickOnElement(loginButton);
        wait.waitFor(1000);
        return new GamePage();
    }

    /**
     * Click register button
     */
    public GamePage clickRegister() {
        clickOnElement(registerButton);
        wait.waitFor(1000);
        return new GamePage();
    }

    /**
     * Get login button text
     */
    public String getLoginButtonText() {
        return getTextFromWebElement(loginButton);
    }

    /**
     * Get register button text
     */
    public String getRegisterButtonText() {
        return getTextFromWebElement(registerButton);
    }

    /**
     * Check if register button visible
     */
    public boolean isRegisterButtonVisible() {
        return isVisible(registerButton);
    }

    /**
     * Check if login button visible
     */
    public boolean isLoginButtonVisible() {
        return isVisible(loginButton);
    }

    /**
     * Check if login button is enabled
     */
    public boolean isLoginButtonEnabled() {
        String disabled = findWebElement(loginButton).getAttribute("disabled");
        return disabled == null || disabled.isEmpty() || disabled.equals("false");
    }

    /**
     * Check if register button is enabled
     */
    public boolean isRegisterButtonEnabled() {
        String disabled = findWebElement(registerButton).getAttribute("disabled");
        return disabled == null || disabled.isEmpty() || disabled.equals("false");
    }

    /**
     * Click switch mode button (toggle between login and register)
     */
    public AuthPage clickSwitchMode() {
        clickOnElement(switchModeButton);
        return this;
    }

    /**
     * Get switch mode button text
     */
    public String getSwitchModeButtonText() {
        return getTextFromWebElement(switchModeButton);
    }

    // ============ Authentication Flow Methods ============

    /**
     * Complete login flow
     */
    public GamePage login(String username) {
        enterUsername(username);
        return clickLogin();
    }

    /**
     * Complete registration flow
     */
    public GamePage register(String username) {
        if (!isRegisterMode()) {
            clickSwitchMode();
            wait.waitFor(300);
        }
        enterUsername(username);
        return clickRegister();
    }

    /**
     * Switch to login mode
     */
    public AuthPage switchToLoginMode() {
        if (isRegisterMode()) {
            clickSwitchMode();
            wait.waitFor(300);
        }
        return this;
    }

    /**
     * Switch to register mode
     */
    public AuthPage switchToRegisterMode() {
        if (isLoginMode()) {
            clickSwitchMode();
            wait.waitFor(300);
        }
        return this;
    }

    // ============ Error Message Methods ============

    /**
     * Check if error message is displayed
     */
    public boolean isErrorMessageDisplayed() {
        return isVisible(errorMessage, 2);
    }

    /**
     * Get error message text
     */
    public String getErrorMessage() {
        return isErrorMessageDisplayed() ? getTextFromWebElement(errorMessage) : null;
    }

    /**
     * Check if error contains specific text
     */
    public boolean doesErrorContainText(String text) {
        String error = getErrorMessage();
        return error != null && error.contains(text);
    }

    /**
     * Get error type
     */
    public String getErrorType() {
        String error = getErrorMessage();
        if (error == null) return null;

        if (error.contains("found") || error.contains("registered")) {
            return "NOT_FOUND";
        } else if (error.contains("already") || error.contains("exists")) {
            return "ALREADY_EXISTS";
        } else if (error.contains("short") || error.contains("length")) {
            return "TOO_SHORT";
        } else if (error.contains("empty") || error.contains("required")) {
            return "EMPTY";
        }
        return "UNKNOWN";
    }

    /**
     * Wait for error message to appear
     */
    public AuthPage waitForErrorMessage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage), 5);
        return this;
    }

    /**
     * Wait for error message to disappear
     */
    public AuthPage waitForErrorMessageDisappear() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(errorMessage), 5);
        return this;
    }

    // ============ Validation Methods ============

    /**
     * Validate username is not empty
     */
    public boolean isUsernameNotEmpty() {
        String username = getUsername();
        return username != null && !username.trim().isEmpty();
    }

    /**
     * Validate username meets minimum length
     */
    public boolean isUsernameValid() {
        String username = getUsername();
        int minLength = getMinUsernameLength();

        if (minLength < 0) return true;
        return username != null && username.length() >= minLength;
    }

    /**
     * Check overall form validity
     */
    public boolean isFormValid() {
        return isUsernameNotEmpty() && isUsernameValid();
    }

    // ============ General Methods ============

    /**
     * Refresh authentication page
     */
    public AuthPage refresh() {
        refreshPage();
        waitForAuthPageToLoad();
        return this;
    }

    /**
     * Get current page URL
     */
    public String getCurrentPageUrl() {
        return getCurrentUrl();
    }

    /**
     * Get authentication summary
     */
    public String getAuthSummary() {
        return String.format(
            "Mode: %s | Title: %s | Username: %s",
            isLoginMode() ? "LOGIN" : "REGISTER",
            getAuthTitle(),
            getUsername()
        );
    }

    // ============ Random Player Generation Methods ============

    /**
     * Generate a random player name
     * Format: PlayerXXXXXX (6 random numbers)
     */
    public static String generateRandomPlayerName() {
        return "Player" + String.format("%06d", (int)(Math.random() * 1000000));
    }

    /**
     * Generate a random player name with prefix
     */
    public static String generateRandomPlayerNameWithPrefix(String prefix) {
        return prefix + String.format("%04d", (int)(Math.random() * 10000));
    }

    /**
     * Generate random player name from predefined list
     */
    public static String generateRandomPlayerFromList() {
        String[] playerNames = {
            "AlphaBlaze", "BetaStrike", "GammaPulse", "DeltaForce", "EpsilonRush",
            "ZetaWave", "ThetaThunder", "IotaSpecter", "KappaNinja", "LambdaLynx",
            "MuMystery", "NuNova", "XiXenith", "OmicronOracle", "PiPioneer",
            "RhoRioter", "SigmaStorm", "TauTitan", "UpsilonUltra", "PhiPhantom",
            "ChiChampion", "PsiPredator", "OmegaOwl"
        };
        return playerNames[(int)(Math.random() * playerNames.length)];
    }

    /**
     * Generate random player with timestamp
     * Format: Player_YYYYMMDD_HHMMSS
     */
    public static String generateRandomPlayerWithTimestamp() {
        return "Player_" + System.currentTimeMillis();
    }

    /**
     * Create random player and register/login
     */
    public GamePage createRandomPlayerAndRegister() {
        if (!isRegisterMode()) {
            switchToRegisterMode();
        }
        String randomPlayer = generateRandomPlayerName();
        return register(randomPlayer);
    }

    /**
     * Create random player and login
     */
    public GamePage createRandomPlayerAndLogin() {
        if (!isLoginMode()) {
            switchToLoginMode();
        }
        String randomPlayer = generateRandomPlayerName();
        return login(randomPlayer);
    }

    /**
     * Create random player with custom prefix
     */
    public GamePage createRandomPlayerWithPrefix(String prefix, boolean isRegister) {
        if (isRegister && !isRegisterMode()) {
            switchToRegisterMode();
        } else if (!isRegister && !isLoginMode()) {
            switchToLoginMode();
        }

        String randomPlayer = generateRandomPlayerNameWithPrefix(prefix);
        return isRegister ? register(randomPlayer) : login(randomPlayer);
    }

    /**
     * Create random player from predefined list
     */
    public GamePage createRandomPlayerFromList(boolean isRegister) {
        if (isRegister && !isRegisterMode()) {
            switchToRegisterMode();
        } else if (!isRegister && !isLoginMode()) {
            switchToLoginMode();
        }

        String randomPlayer = generateRandomPlayerFromList();
        return isRegister ? register(randomPlayer) : login(randomPlayer);
    }

    /**
     * Create random player with timestamp
     */
    public GamePage createRandomPlayerWithTimestamp(boolean isRegister) {
        if (isRegister && !isRegisterMode()) {
            switchToRegisterMode();
        } else if (!isRegister && !isLoginMode()) {
            switchToLoginMode();
        }

        String randomPlayer = generateRandomPlayerWithTimestamp();
        return isRegister ? register(randomPlayer) : login(randomPlayer);
    }
    /**
     * Create a random player using the AuthPage helpers.
     * @param register if true - register the player, otherwise login
     * @return the created/logged-in username
     */
    public static String createRandomPlayer(boolean register) {
        AuthPage auth = new AuthPage();
        GamePage game = register ? auth.createRandomPlayerAndRegister() : auth.createRandomPlayerAndLogin();

        // Verify user is logged in and a username is present
        Assert.assertTrue(game.isUserLoggedIn(), "User should be logged in after registration/login");
        String username = game.getLoggedInUsername().replace("Hello, ", "");
        Assert.assertNotNull(username, "Logged in username should not be null");
        Assert.assertFalse(username.trim().isEmpty(), "Logged in username should not be empty");
        return username;
    }


}

