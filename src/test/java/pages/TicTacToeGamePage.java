package pages;

import framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class TicTacToeGamePage extends BasePage {

    // Main application container
    private By appContainer = By.cssSelector("[data-testid='app']");
    private By appHeader = By.cssSelector("[data-testid='app-header']");

    // Header elements
    private By title = By.cssSelector("[data-testid='title']");
    private By subtitle = By.cssSelector("[data-testid='subtitle']");
    private By labelLanguage = By.cssSelector("[data-testid='label-language']");
    private By selectLanguage = By.cssSelector("[data-testid='select-language']");
    private By btnTheme = By.cssSelector("[data-testid='btn-theme']");

    // Main content area
    private By rootPanel = By.cssSelector("[data-testid='root']");

    // Authentication elements
    private By authForm = By.cssSelector("[data-testid='auth-form']");
    private By authTitle = By.cssSelector("[data-testid='auth-title']");
    private By authNameInput = By.cssSelector("[data-testid='input-name']");
    private By authErrorMessage = By.cssSelector("[data-testid='error-auth']");
    private By authRegisterButton = By.cssSelector("[data-testid='btn-switch-mode']");
    private By authLoginButton = By.cssSelector("[data-testid='btn-register']");
    private By authSwitchModeButton = By.cssSelector("[data-testid='btn-switch-auth-mode']");


    /**
     * Constructor to wait for page load
     */
    public TicTacToeGamePage() {
        waitForPageLoad();
    }

    /**
     * Wait for the application to load
     */
    public TicTacToeGamePage waitForPageLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(appContainer), 10);
        return this;
    }

    /**
     * Verify page is loaded by checking if app container is visible
     */
    public boolean isPageLoaded() {
        return isVisible(appContainer, 5);
    }

    /**
     * Get the application title
     */
    public String getApplicationTitle() {
        return getTextFromWebElement(title);
    }

    /**
     * Get the application subtitle
     */
    public String getApplicationSubtitle() {
        return getTextFromWebElement(subtitle);
    }

    /**
     * Change language
     */
    public TicTacToeGamePage changeLanguage(String languageCode) {
        selectByValue(selectLanguage, languageCode);
        return this;
    }

    /**
     * Get currently selected language
     */
    public String getSelectedLanguage() {
        return findWebElement(selectLanguage).getAttribute("value");
    }

    /**
     * Toggle theme (Light/Dark)
     */
    public TicTacToeGamePage toggleTheme() {
        clickOnElement(btnTheme);
        return this;
    }

    /**
     * Get theme button text
     */
    public String getThemeButtonText() {
        return getTextFromWebElement(btnTheme);
    }

    /**
     * Enter username in auth form
     */
    public TicTacToeGamePage enterUsername(String username) {
        typeText(authNameInput, username);
        return this;
    }

    /**
     * Register new account
     */
    public TicTacToeGamePage registerNewAccount(String username) {
        clickOnElement(authNameInput);
        findWebElement(authNameInput).clear();
        typeText(authNameInput, username);
        clickOnElement(authRegisterButton);
        wait.waitFor(1000);
        return this;
    }

    /**
     * Login with username
     */
    public TicTacToeGamePage login(String username) {
        clickOnElement(authNameInput);
        findWebElement(authNameInput).clear();
        typeText(authNameInput, username);
        clickOnElement(authLoginButton);
        wait.waitFor(1000);
        return this;
    }

    /**
     * Get authentication error message
     */
    public String getAuthErrorMessage() {
        return isVisible(authErrorMessage, 2) ? getTextFromWebElement(authErrorMessage) : null;
    }

    /**
     * Switch between login and register mode
     */
    public TicTacToeGamePage switchAuthMode() {
        clickOnElement(authSwitchModeButton);
        return this;
    }

    /**
     * Get auth form title
     */
    public String getAuthFormTitle() {
        return isVisible(authTitle, 2) ? getTextFromWebElement(authTitle) : null;
    }

    /**
     * Click on a game cell by index (0-8)
     */
    public TicTacToeGamePage clickCell(int cellIndex) {
        if (cellIndex < 0 || cellIndex > 8) {
            throw new IllegalArgumentException("Cell index must be between 0 and 8");
        }
        By cellLocator = By.cssSelector("[data-testid='cell-" + cellIndex + "']");
        clickOnElement(cellLocator);
        wait.waitFor(500);
        return this;
    }

    /**
     * Get the value of a cell (X, O, or empty)
     */
    public String getCellValue(int cellIndex) {
        if (cellIndex < 0 || cellIndex > 8) {
            throw new IllegalArgumentException("Cell index must be between 0 and 8");
        }
        By cellLocator = By.cssSelector("[data-testid='cell-" + cellIndex + "']");
        return findWebElement(cellLocator).getAttribute("data-state");
    }

    /**
     * Get count of game records in history
     */
    public int getHistoryGameCount() {
        return findWebElements(By.cssSelector("[data-testid^='history-row-']")).size();
    }

    /**
     * Clear all cookies
     */
    public TicTacToeGamePage clearCookies() {
        deleteAllCookies();
        return this;
    }

    /**
     * Refresh page
     */
    public TicTacToeGamePage refreshPage() {
        super.refreshPage();
        wait.waitFor(500);
        return this;
    }

    /**
     * Get current page URL
     */
    public String getCurrentPageUrl() {
        return getCurrentUrl();
    }

    /**
     * Check if app is in dark mode
     */
    public boolean isDarkMode() {
        String dataTheme = findWebElement(By.cssSelector("html")).getAttribute("data-theme");
        return "dark".equals(dataTheme);
    }

    /**
     * Get all game cell values as array
     */
    public String[] getAllCellValues() {
        String[] cells = new String[9];
        for (int i = 0; i < 9; i++) {
            cells[i] = getCellValue(i);
        }
        return cells;
    }

    /**
     * Play a complete game move (click on cell and wait for AI response)
     */
    public TicTacToeGamePage playMove(int cellIndex) {
        clickCell(cellIndex);
        wait.waitFor(1500); // Wait for AI to make its move
        return this;
    }

    /**
     * Get info about a specific cell
     */
    public String getCellAriaLabel(int cellIndex) {
        if (cellIndex < 0 || cellIndex > 8) {
            throw new IllegalArgumentException("Cell index must be between 0 and 8");
        }
        By cellLocator = By.cssSelector("[data-testid='cell-" + cellIndex + "']");
        return findWebElement(cellLocator).getAttribute("aria-label");
    }
}

