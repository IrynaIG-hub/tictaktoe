package pages;

import framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static framework.base.Wait.waitForCondition;

/**
 * Page Object for "A small game for test automation" - Main Game/Landing Page
 * Focuses on the core Tic-Tac-Toe game interface and gameplay mechanics
 */
public class GamePage extends BasePage {

    // ============ Header Section ============
    private By appContainer = By.cssSelector("[data-testid='app']");
    private By gameTitle = By.cssSelector("[data-testid='title']");
    private By gameSubtitle = By.cssSelector("[data-testid='subtitle']");
    private By themeButton = By.cssSelector("[data-testid='btn-theme']");
    private By languageSelect = By.cssSelector("[data-testid='select-language']");

    // ============ Game Board Section ============
    private By gameBoard = By.cssSelector("[data-testid='board']");
    private By gameCells = By.cssSelector("[data-testid^='cell-']");

    // ============ Game Status Section ============
    private By statusDisplay = By.cssSelector("[data-testid='status']");

    // ============ Game Controls Section ============
    private By difficultySelector = By.cssSelector("[data-testid='select-difficulty']");
    private By newGameButton = By.cssSelector("[data-testid='btn-new']");
    private By hintButton = By.cssSelector("[data-testid='btn-hint']");
    private By resetButton = By.cssSelector("[data-testid='btn-reset']");
    private By playButton = By.cssSelector("[data-testid='nav-play']");
    private By profileButton = By.cssSelector("[data-testid='nav-profile']");
    private By historyButton = By.cssSelector("[data-testid='nav-history']");
    private By logoutButton = By.cssSelector("[data-testid='btn-logout']");


    // ============ Authentication Section ============
    private By navigationBar = By.cssSelector("[data-testid='nav']");
    private By userGreeting = By.cssSelector("[data-testid='hello-user']");
    private By userAvatar = By.cssSelector("[data-testid='avatar']");

    /**
     * Constructor with implicit page load wait
     */
    public GamePage() {
        waitForPageToLoad();
    }

    /**
     * Wait for the game page to fully load
     */
    public GamePage waitForPageToLoad() {
        // allow longer time for the bundled page script to render the board when opened via file://
        wait.until(ExpectedConditions.visibilityOfElementLocated(appContainer), 20);
        wait.until(ExpectedConditions.visibilityOfElementLocated(gameBoard), 20);
        return this;
    }

    /**
     * Verify game page is loaded and functional
     */
    public boolean isGamePageLoaded() {
        return isVisible(appContainer, 5) && isVisible(gameBoard, 5);
    }

    // ============ Page Information Methods ============

    /**
     * Get the main game title
     */
    public String getGameTitle() {
        return getTextFromWebElement(gameTitle);
    }

    /**
     * Get the game subtitle
     */
    public String getGameSubtitle() {
        return getTextFromWebElement(gameSubtitle);
    }

    /**
     * Verify game subtitle contains "A small game for test automation"
     */
    public boolean isCorrectGamePage() {
        String subtitle = getGameSubtitle();
        return subtitle != null && subtitle.contains("A small game for test automation");
    }

    /**
     * Utility: wait until a board cell equals expected state or fail after timeout
     */
    public static void waitForCellValue(GamePage game, int index, String expected, int timeoutMillis){
        try {
            long end = System.currentTimeMillis() + timeoutMillis;
            while (System.currentTimeMillis() < end) {
                String val = game.getCellValue(index);
                if (val != null && val.equalsIgnoreCase(expected)) return;
                Thread.sleep(100);
            }
            Assert.fail("Timeout waiting for cell " + index + " to become '" + expected + "'");
        } catch(InterruptedException ex) {
            ex.printStackTrace();
        }

    }

    /**
     * Navigate to play/game view
     */
    public GamePage navigateToPlay() {
        clickOnElement(playButton);
        wait.waitFor(500);
        return new GamePage();
    }

    /**
     * Navigate to profile view
     */
    public ProfilePage navigateToProfileButton() {
        clickOnElement(profileButton);
        wait.waitFor(500);
        return new ProfilePage();
    }

    /**
     * Navigate to history view
     */
    public HistoryPage navigateToHistory() {
        clickOnElement(historyButton);
        wait.waitFor(500);
        return new HistoryPage();
    }

    /**
     * Navigate to Auth page
     */
    public AuthPage clickLogoutButton() {
        clickOnElement(logoutButton);
        wait.waitFor(500);
        return new AuthPage();
    }

    /**
     * Get current theme
     */
    public String getCurrentTheme() {
        return findWebElement(By.cssSelector("html")).getAttribute("data-theme");
    }

    /**
     * Verify theme is light mode
     */
    public boolean isLightMode() {
        return getCurrentTheme().equalsIgnoreCase("light");
    }

    /**
     * Verify theme is dark mode
     */
    public boolean isDarkMode() {
        return getCurrentTheme().equalsIgnoreCase("dark");
    }


    // ============ Navigation Methods ============
    /**
     * Navigate to profile view
     */
    public ProfilePage navigateToProfile() {
        clickOnElement(profileButton);
        wait.waitFor(500);
        return new ProfilePage();
    }

    // ============ Theme Control Methods ============

    /**
     * Click theme toggle button
     */
    public GamePage clickThemeToggle() {
        clickOnElement(themeButton);
        wait.waitFor(300);
        return this;
    }

    /**
     * Get theme button label
     */
    public String getThemeButtonLabel() {
        return getTextFromWebElement(themeButton);
    }

    /**
     * Switch to light theme
     */
    public GamePage switchToLightTheme() {
        if (isDarkMode()) {
            clickThemeToggle();
        }
        return this;
    }

    /**
     * Switch to dark theme
     */
    public GamePage switchToDarkTheme() {
        if (isLightMode()) {
            clickThemeToggle();
        }
        return this;
    }

    // ============ Language Control Methods ============

    /**
     * Change language
     */
    public GamePage changeLanguage(String languageCode) {
        selectByValue(languageSelect, languageCode);
        wait.waitFor(500);
        return this;
    }

    /**
     * Get current language
     */
    public String getCurrentLanguage() {
        return findWebElement(languageSelect).getAttribute("value");
    }

    /**
     * Switch to English
     */
    public GamePage switchToEnglish() {
        changeLanguage("en");
        return this;
    }

    /**
     * Switch to Persian/Farsi
     */
    public GamePage switchToPersian() {
        changeLanguage("fa");
        return this;
    }

    // ============ Game Board Methods ============

    /**
     * Verify game board is visible
     */
    public boolean isGameBoardVisible() {
        return isVisible(gameBoard, 5);
    }

    /**
     * Get total number of cells on the board
     */
    public int getBoardSize() {
        return findWebElements(gameCells).size();
    }

    /**
     * Click on a specific cell by index (0-8)
     * Board layout:
     * 0 | 1 | 2
     * ---------
     * 3 | 4 | 5
     * ---------
     * 6 | 7 | 8
     */
    public GamePage clickCell(int cellIndex) {
        validateCellIndex(cellIndex);
        By cellLocator = By.cssSelector(String.format("[data-testid='cell-%d']", cellIndex));
        clickOnElement(cellLocator);
        wait.waitFor(500);
        return this;
    }

    /**
     * Get value of a specific cell (X, O, or empty)
     */
    public String getCellValue(int cellIndex) {
        validateCellIndex(cellIndex);
        By cellLocator = By.cssSelector(String.format("[data-testid='cell-%d']", cellIndex));
        return findWebElement(cellLocator).getAttribute("data-state");
    }

    /**
     * Validate cells are empty
     */
    public void validateCellsAreEmpty(String[] state) {
        for (int i = 0; i < state.length; i++) {
            Assert.assertEquals(state[i], "empty", "Cell " + i + " should be empty on new game");
        }
    }

    /**
     * Check if cell contains X
     */
    public boolean isCellX(int cellIndex) {
        return "x".equalsIgnoreCase(getCellValue(cellIndex));
    }

    /**
     * Check if cell contains O
     */
    public boolean isCellO(int cellIndex) {
        return "o".equalsIgnoreCase(getCellValue(cellIndex));
    }

    /**
     * Check if cell is empty
     */
    public boolean isCellEmpty(int cellIndex) {
        return "empty".equalsIgnoreCase(getCellValue(cellIndex));
    }

    /**
     * Get all cell values as array [0-8]
     */
    public String[] getBoardState() {
        String[] boardState = new String[9];
        for (int i = 0; i < 9; i++) {
            boardState[i] = getCellValue(i);
        }
        return boardState;
    }

    /**
     * Print board state in formatted way
     */
    public void printBoardState() {
        String[] state = getBoardState();
        System.out.println("Current Board State:");
        System.out.println(String.format("%s | %s | %s", formatCell(state[0]), formatCell(state[1]), formatCell(state[2])));
        System.out.println("---------");
        System.out.println(String.format("%s | %s | %s", formatCell(state[3]), formatCell(state[4]), formatCell(state[5])));
        System.out.println("---------");
        System.out.println(String.format("%s | %s | %s", formatCell(state[6]), formatCell(state[7]), formatCell(state[8])));
    }

    /**
     * Get all cells that have the hint marker applied
     */
    public int getHintedCellIndex() {
        List<WebElement> cells = findWebElements(gameCells);
        for (int i = 0; i < cells.size(); i++) {
            String classList = cells.get(i).getAttribute("class");
            if (classList != null && classList.contains("is-hint")) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Check if any cell has the hint marker
     */
    public boolean isHintActive() {
        return getHintedCellIndex() >= 0;
    }

    /**
     * Validate cell index is within range
     */
    private void validateCellIndex(int cellIndex) {
        if (cellIndex < 0 || cellIndex > 8) {
            throw new IllegalArgumentException("Cell index must be between 0 and 8, got: " + cellIndex);
        }
    }

    /**
     * Format cell value for display
     */
    private String formatCell(String value) {
        switch (value.toLowerCase()) {
            case "x":
                return "X";
            case "o":
                return "O";
            default:
                return " ";
        }
    }

    // ============ Game Status Methods ============

    /**
     * Get game status
     */
    public String getGameStatus() {
        return findWebElement(statusDisplay).getAttribute("data-status");
    }

    /**
     * Get game status message displayed to player
     */
    public String getGameStatusMessage() {
        return getTextFromWebElement(statusDisplay);
    }

    /**
     * Check if game is in "playing" status
     */
    public boolean isGamePlaying() {
        return "playing".equalsIgnoreCase(getGameStatus());
    }

    /**
     * Check if human player won
     */
    public boolean isHumanWon() {
        return "human".equalsIgnoreCase(getGameStatus());
    }

    /**
     * Check if computer won
     */
    public boolean isComputerWon() {
        return "computer".equalsIgnoreCase(getGameStatus());
    }

    /**
     * Check if game is a draw
     */
    public boolean isGameDraw() {
        return "draw".equalsIgnoreCase(getGameStatus());
    }

    /**
     * Check if game is finished
     */
    public boolean isGameFinished() {
        String status = getGameStatus();
        return !status.equalsIgnoreCase("playing");
    }

    /**
     * Get whose turn it is (from status message)
     */
    public String getWhoseTurn() {
        String status = getGameStatus();
        if ("human".equalsIgnoreCase(status)) return "Human";
        if ("computer".equalsIgnoreCase(status)) return "Computer";
        if ("computer-thinking".equalsIgnoreCase(status)) return "Computer (Thinking)";
        return status;
    }

    // ============ Game Control Methods ============

    /**
     * Get current difficulty level
     */
    public String getCurrentDifficulty() {
        return findWebElement(difficultySelector).getAttribute("value");
    }

    /**
     * Set difficulty level
     */
    public GamePage setDifficulty(String difficulty) {
        String[] validDifficulties = {"easy", "medium", "hard"};
        boolean isValid = false;
        for (String d : validDifficulties) {
            if (d.equalsIgnoreCase(difficulty)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            throw new IllegalArgumentException("Invalid difficulty: " + difficulty + ". Must be: easy, medium, or hard");
        }
        selectByValue(difficultySelector, difficulty.toLowerCase());
        wait.waitFor(500);
        return this;
    }

    /**
     * Set easy difficulty
     */
    public GamePage setEasyDifficulty() {
        setDifficulty("easy");
        return this;
    }

    /**
     * Set medium difficulty
     */
    public GamePage setMediumDifficulty() {
        setDifficulty("medium");
        return this;
    }

    /**
     * Set hard difficulty
     */
    public GamePage setHardDifficulty() {
        setDifficulty("hard");
        return this;
    }

    /**
     * Click New Game button
     */
    public GamePage clickNewGame() {
        clickOnElement(newGameButton);
        wait.waitFor(1000);
        return this;
    }

    /**
     * Click Hint button
     */
    public GamePage clickHint() {
        if (isHintButtonEnabled()) {
            clickOnElement(hintButton);
            wait.waitFor(800);
        }
        return this;
    }

    /**
     * Click Reset button
     */
    public GamePage clickReset() {
        clickOnElement(resetButton);
        wait.waitFor(500);
        return this;
    }

    /**
     * Check if New Game button is enabled
     */
    public boolean isNewGameButtonEnabled() {
        return !findWebElement(newGameButton).getAttribute("disabled").equals("true");
    }

    /**
     * Check if Hint button is enabled
     */
    public boolean isHintButtonEnabled() {
        String disabled = findWebElement(hintButton).getAttribute("disabled");
        return disabled == null || disabled.isEmpty() || disabled.equals("false");
    }

    /**
     * Check if Reset button is enabled
     */
    public boolean isResetButtonEnabled() {
        String disabled = findWebElement(resetButton).getAttribute("disabled");
        return disabled == null || disabled.isEmpty() || disabled.equals("false");
    }

    // ============ Game Play Helpers ============

    /**
     * Play a move and wait for AI response
     */
    public GamePage playMove(int cellIndex) {
        clickCell(cellIndex);
        wait.waitFor(1500); // Wait for AI to respond
        return this;
    }

    /**
     * Start a new game with specific difficulty
     */
    public GamePage startNewGame(String difficulty) {
        setDifficulty(difficulty);
        clickNewGame();
        return this;
    }

    /**
     * Get all empty cell indices
     */
    public List<Integer> getEmptyCells() {
        java.util.List<Integer> emptyCells = new java.util.ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (isCellEmpty(i)) {
                emptyCells.add(i);
            }
        }
        return emptyCells;
    }

    /**
     * Get number of empty cells
     */
    public int getEmptyCellCount() {
        return getEmptyCells().size();
    }

    /**
     * Check if board is empty (new game)
     */
    public boolean isBoardEmpty() {
        return getEmptyCellCount() == 9;
    }

    /**
     * Check if board contains symbol
     */
    public static boolean isBoardContainsSymbol(GamePage game, String symbol, final int[] oIndexHolder) {
        boolean result = false;
            String[] state = game.getBoardState();
            for (int i = 0; i < state.length; i++) {
                if (symbol.equalsIgnoreCase(state[i])) {
                    oIndexHolder[0] = i;
                    result = true;
                    break;
                }
            }
        return result;
    }

    /**
     * Check if board is full
     */
    public boolean isBoardFull() {
        return getEmptyCellCount() == 0;
    }

    // ============ User Navigation Methods ============

    /**
     * Check if user is logged in
     */
    public boolean isUserLoggedIn() {
        return isVisible(userGreeting, 2);
    }

    /**
     * Get logged in username
     */
    public String getLoggedInUsername() {
        return isUserLoggedIn() ? getTextFromWebElement(userGreeting) : null;
    }

    /**
     * Get user avatar initials
     */
    public String getUserAvatarInitials() {
        return isUserLoggedIn() ? getTextFromWebElement(userAvatar) : null;
    }

    /**
     * Check if navigation bar is visible
     */
    public boolean isNavigationBarVisible() {
        return isVisible(navigationBar, 2);
    }

    // ============ General Page Methods ============

    /**
     * Refresh the page
     */
    public GamePage refresh() {
        refreshPage();
        waitForPageToLoad();
        return this;
    }

    /**
     * Get current URL
     */
    public String getCurrentUrl() {
        return super.getCurrentUrl();
    }

    /**
     * Wait for game to complete (finish playing)
     */
    public GamePage waitForGameCompletion() {
        wait.until(ExpectedConditions.attributeContains(statusDisplay, "data-status", "human"), 30);
        return this;
    }

    /**
     * Clear browser cookies and reload
     */
    public GamePage clearCookiesAndReload() {
        deleteAllCookies();
        refresh();
        return this;
    }
}






