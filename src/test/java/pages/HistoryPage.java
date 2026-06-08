package pages;

import framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;

/**
 * Page Object for History Page
 * Handles viewing and managing game history records
 */
public class HistoryPage extends BasePage {

    // ============ History Panel Section ============
    private By historyPanel = By.cssSelector("[data-testid='view-history']");
    private By historyTitle = By.cssSelector("[data-testid='history-title']");

    // ============ History Table Section ============
    private By historyTable = By.cssSelector("[data-testid='history-table']");
    private By historyRows = By.cssSelector("[data-testid^='history-row-']");

    // ============ History Controls Section ============
    private By clearHistoryButton = By.cssSelector("[data-testid='btn-clear-history']");
    private By emptyMessage = By.cssSelector("[data-testid='history-empty']");

    // ============ Navigation Section ============
    private By navBar = By.cssSelector("[data-testid='nav']");


    /**
     * Constructor with implicit page load wait
     */
    public HistoryPage() {
        waitForHistoryPageToLoad();
    }

    /**
     * Wait for history page to fully load
     */
    public HistoryPage waitForHistoryPageToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(historyPanel), 10);
        return this;
    }

    /**
     * Verify history page is loaded
     */
    public boolean isHistoryPageLoaded() {
        return isVisible(historyPanel, 5);
    }

    // ============ Page Information Methods ============

    /**
     * Get history page title
     */
    public String getHistoryTitle() {
        return getTextFromWebElement(historyTitle);
    }

    /**
     * Verify history page title is correct
     */
    public boolean isHistoryTitleCorrect() {
        String title = getHistoryTitle();
        return title != null && (title.contains("History") || title.contains("تاریخچه"));
    }

    /**
     * Check if history panel is visible
     */
    public boolean isHistoryPanelVisible() {
        return isVisible(historyPanel, 5);
    }

    // ============ History Table Methods ============

    /**
     * Check if history table is visible
     */
    public boolean isHistoryTableVisible() {
        return isVisible(historyTable, 5);
    }

    /**
     * Check if history is empty (no games played)
     */
    public boolean isHistoryEmpty() {
        return isVisible(emptyMessage, 2);
    }

    /**
     * Get empty history message
     */
    public String getEmptyHistoryMessage() {
        return isHistoryEmpty() ? getTextFromWebElement(emptyMessage) : null;
    }

    /**
     * Get total number of game records
     */
    public int getGameRecordCount() {
        return findWebElements(historyRows).size();
    }

    /**
     * Get all history rows as WebElements
     */
    public List<WebElement> getHistoryRows() {
        return findWebElements(historyRows);
    }

    // ============ History Record Methods ============

    /**
     * Get game result from a specific record (by index)
     */
    public String getGameResultByIndex(int recordIndex) {
        List<WebElement> rows = getHistoryRows();
        if (recordIndex < 0 || recordIndex >= rows.size()) {
            return null;
        }
        return rows.get(recordIndex).getAttribute("data-result");
    }

    /**
     * Get game date from a specific record (by index)
     */
    public String getGameDateByIndex(int recordIndex) {
        List<WebElement> rows = getHistoryRows();
        if (recordIndex < 0 || recordIndex >= rows.size()) {
            return null;
        }
        WebElement cells = rows.get(recordIndex).findElement(By.cssSelector("td:first-child"));
        return cells.getText();
    }

    /**
     * Get game difficulty from a specific record (by index)
     */
    public String getGameDifficultyByIndex(int recordIndex) {
        List<WebElement> rows = getHistoryRows();
        if (recordIndex < 0 || recordIndex >= rows.size()) {
            return null;
        }
        WebElement cells = rows.get(recordIndex).findElement(By.cssSelector("td:nth-child(2)"));
        return cells.getText();
    }

    /**
     * Get game result label from a specific record (by index)
     */
    public String getGameResultLabelByIndex(int recordIndex) {
        List<WebElement> rows = getHistoryRows();
        if (recordIndex < 0 || recordIndex >= rows.size()) {
            return null;
        }
        WebElement cells = rows.get(recordIndex).findElement(By.cssSelector("td:nth-child(3)"));
        return cells.getText();
    }

    /**
     * Count wins in history
     */
    public int getWinCount() {
        List<WebElement> rows = getHistoryRows();
        int winCount = 0;
        for (WebElement row : rows) {
            String result = row.getAttribute("data-result");
            if (result != null && result.equalsIgnoreCase("win")) {
                winCount++;
            }
        }
        return winCount;
    }

    /**
     * Count losses in history
     */
    public int getLossCount() {
        List<WebElement> rows = getHistoryRows();
        int lossCount = 0;
        for (WebElement row : rows) {
            String result = row.getAttribute("data-result");
            if (result != null && result.equalsIgnoreCase("loss")) {
                lossCount++;
            }
        }
        return lossCount;
    }

    /**
     * Count draws in history
     */
    public int getDrawCount() {
        List<WebElement> rows = getHistoryRows();
        int drawCount = 0;
        for (WebElement row : rows) {
            String result = row.getAttribute("data-result");
            if (result != null && result.equalsIgnoreCase("draw")) {
                drawCount++;
            }
        }
        return drawCount;
    }

    /**
     * Get most recent game result
     */
    public String getMostRecentGameResult() {
        if (isHistoryEmpty()) {
            return null;
        }
        return getGameResultByIndex(0);
    }

    /**
     * Get oldest game result
     */
    public String getOldestGameResult() {
        int recordCount = getGameRecordCount();
        if (recordCount == 0) {
            return null;
        }
        return getGameResultByIndex(recordCount - 1);
    }

    /**
     * Get win rate from history
     */
    public double getWinRateFromHistory() {
        int total = getGameRecordCount();
        if (total == 0) return 0.0;
        return (getWinCount() * 100.0) / total;
    }

    /**
     * Get game statistics summary from history
     */
    public String getHistoryStatsSummary() {
        return String.format(
            "Total: %d | Wins: %d | Losses: %d | Draws: %d | Win Rate: %.1f%%",
            getGameRecordCount(),
            getWinCount(),
            getLossCount(),
            getDrawCount(),
            getWinRateFromHistory()
        );
    }

    /**
     * Print formatted history table
     */
    public void printHistory() {
        System.out.println("=== Game History ===");
        System.out.println("Date | Difficulty | Result");
        System.out.println("------------------------");
        for (int i = 0; i < getGameRecordCount(); i++) {
            System.out.println(
                getGameDateByIndex(i) + " | " +
                getGameDifficultyByIndex(i) + " | " +
                getGameResultByIndex(i)
            );
        }
        System.out.println("=== Summary ===");
        System.out.println(getHistoryStatsSummary());
    }

    // ============ Clear History Methods ============

    /**
     * Check if clear history button is visible
     */
    public boolean isClearHistoryButtonVisible() {
        return isVisible(clearHistoryButton, 2);
    }

    /**
     * Get clear history button text
     */
    public String getClearHistoryButtonText() {
        return getTextFromWebElement(clearHistoryButton);
    }

    /**
     * Check if clear history button is enabled
     */
    public boolean isClearHistoryButtonEnabled() {
        String disabled = findWebElement(clearHistoryButton).getAttribute("disabled");
        return disabled == null || disabled.isEmpty() || disabled.equals("false");
    }

    /**
     * Click clear history button (triggers confirmation)
     */
    public HistoryPage clickClearHistory() {
        clickOnElement(clearHistoryButton);
        return this;
    }

    /**
     * Clear history with confirmation
     */
    public HistoryPage clearHistoryWithConfirmation() {
        clickClearHistory();
        acceptAlert();
        wait.waitFor(1000);
        return this;
    }

    /**
     * Cancel clear history confirmation
     */
    public HistoryPage cancelClearHistory() {
        clickClearHistory();
        dismissAlert();
        return this;
    }

    /**
     * Get clear confirmation dialog message
     */
    public String getClearConfirmationMessage() {
        try {
            return getAlertText();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Check if navigation bar is visible
     */
    public boolean isNavigationBarVisible() {
        return isVisible(navBar, 2);
    }

    // ============ Filtering & Sorting Methods ============

    /**
     * Check if history contains games with specific difficulty
     */
    public boolean hasGamesWithDifficulty(String difficulty) {
        List<WebElement> rows = getHistoryRows();
        for (int i = 0; i < rows.size(); i++) {
            String gameDifficulty = getGameDifficultyByIndex(i);
            if (gameDifficulty != null && gameDifficulty.toLowerCase().contains(difficulty.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Count games with specific difficulty
     */
    public int getGameCountByDifficulty(String difficulty) {
        List<WebElement> rows = getHistoryRows();
        int count = 0;
        for (int i = 0; i < rows.size(); i++) {
            String gameDifficulty = getGameDifficultyByIndex(i);
            if (gameDifficulty != null && gameDifficulty.toLowerCase().contains(difficulty.toLowerCase())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Count games with specific result
     */
    public int getGameCountByResult(String result) {
        List<WebElement> rows = getHistoryRows();
        int count = 0;
        for (WebElement row : rows) {
            String rowResult = row.getAttribute("data-result");
            if (rowResult != null && rowResult.equalsIgnoreCase(result)) {
                count++;
            }
        }
        return count;
    }

    // ============ Validation Methods ============

    /**
     * Verify history structure is valid
     */
    public boolean isHistoryStructureValid() {
        if (isHistoryEmpty()) {
            return isEmptyMessageDisplayed();
        }
        return isHistoryTableVisible() && getGameRecordCount() > 0;
    }

    /**
     * Check if empty message is displayed
     */
    public boolean isEmptyMessageDisplayed() {
        return isVisible(emptyMessage, 2);
    }

    /**
     * Verify history matches expected game count
     */
    public boolean verifyHistoryCount(int expectedCount) {
        return getGameRecordCount() == expectedCount;
    }

    // ============ General Methods ============

    /**
     * Refresh history page
     */
    public HistoryPage refresh() {
        refreshPage();
        waitForHistoryPageToLoad();
        return this;
    }

    /**
     * Get current page URL
     */
    public String getCurrentPageUrl() {
        return getCurrentUrl();
    }

    /**
     * Wait for history to load completely
     */
    public HistoryPage waitUntilReady() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(historyTable), 10);
        return this;
    }

    /**
     * Scroll history table into view
     */
    public HistoryPage scrollToTable() {
        WebElement table = findWebElement(historyTable);
        if (table != null) {
            scrollUpToElement(table);
        }
        return this;
    }

    /**
     * Get detailed history summary
     */
    public String getDetailedHistorySummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(getHistoryTitle()).append("\n");
        summary.append("Total Games: ").append(getGameRecordCount()).append("\n");
        summary.append("Wins: ").append(getWinCount()).append("\n");
        summary.append("Losses: ").append(getLossCount()).append("\n");
        summary.append("Draws: ").append(getDrawCount()).append("\n");
        summary.append("Win Rate: ").append(String.format("%.1f", getWinRateFromHistory())).append("%\n");
        summary.append("Easy Games: ").append(getGameCountByDifficulty("easy")).append("\n");
        summary.append("Medium Games: ").append(getGameCountByDifficulty("medium")).append("\n");
        summary.append("Hard Games: ").append(getGameCountByDifficulty("hard")).append("\n");
        return summary.toString();
    }
}


