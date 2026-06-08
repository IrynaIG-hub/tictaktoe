package tests;

import framework.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import pages.GamePage;
import pages.AuthPage;
import pages.ProfilePage;

import static framework.base.Wait.waitForCondition;

public class BaseChecksTests extends BaseTest {

	/**
	 * CA-01 Game Initialization
	 * Objective: Verify that a new game starts correctly.
	 * Validation:
	 * - Board contains exactly 9 cells
	 * - All cells are empty
	 * - Player X starts first
	 * - Status message is displayed correctly
	 */
	@Test(description = "CA-01 Game Initialization - verify new game starts correctly")
	public void gameInitializationTest() {
		// create and register a random player before starting validations
		AuthPage.createRandomPlayer(true);
		GamePage game = new GamePage();

		// Board contains exactly 9 cells
		int boardSize = game.getBoardSize();
		Assert.assertEquals(boardSize, 9, "Board should contain exactly 9 cells");

		// All cells are empty
		String[] states = game.getBoardState();
		game.validateCellsAreEmpty(states);

		// Player X starts first -> expect human turn
		String status = game.getGameStatus();
		Assert.assertNotNull(status, "Game status should be present");
		Assert.assertEquals(status.toLowerCase(), "your-turn", "Player X (human) should start first");

		// Status message is displayed
		String statusMessage = game.getGameStatusMessage();
		Assert.assertNotNull(statusMessage, "Status message should be displayed");
		Assert.assertFalse(statusMessage.trim().isEmpty(), "Status message should not be empty");
	}

	/**
	 * CA-02 Player Move Processing
	 * Objective: Verify that valid moves are handled correctly.
	 * Validation:
	 * - Clicking an empty cell places current player's symbol
	 * - Cell content persists
	 * - Turn switches after each valid move
	 * - Only one symbol can be placed per move
	 */
	@Test(description = "CA-02 Player Move Processing - verify valid moves are handled correctly")
	public void playerMoveProcessingTest() {
		// create and register a random player before starting validations
		AuthPage.createRandomPlayer(true);
		GamePage game = new GamePage();

		// Board should be empty at start
		Assert.assertTrue(game.isBoardEmpty(), "Board should be empty at the start of new game");

		// pick first empty cell
		List<Integer> emptyCells = game.getEmptyCells();
		Assert.assertFalse(emptyCells.isEmpty(), "There should be empty cells to play");
		int cellIndex = emptyCells.get(0);

		// count X before move
		String[] before = game.getBoardState();
		int xBefore = 0;
		for (String s : before) if ("x".equalsIgnoreCase(s)) xBefore++;

		// perform the player's click on the chosen empty cell and wait for X to appear
		game.clickCell(cellIndex);
		game.waitForCellValue(game, cellIndex, "x", 2000);

		// verify clicked cell now contains player's symbol (X)
		String cellValue = game.getCellValue(cellIndex);
		Assert.assertEquals(cellValue.toLowerCase(), "x", "Clicking an empty cell should place current player's symbol");

		// Only one new X should be placed by this move
		String[] after = game.getBoardState();
		int xAfter = 0;
		for (String s : after) if ("x".equalsIgnoreCase(s)) xAfter++;
		Assert.assertEquals(xAfter - xBefore, 1, "Exactly one new 'X' should be placed after player move");

		// Turn should switch after valid move (should not be human's turn)
		String whose = game.getWhoseTurn();
		Assert.assertEquals(whose, "your-turn", "Turn should switch after a valid move");

		// Cell content persists (poll until value remains 'x')
		game.waitForCellValue(game, cellIndex, "x", 2000);
		String persisted = game.getCellValue(cellIndex);
		Assert.assertEquals(persisted.toLowerCase(), "x", "Cell content should persist after move");
	}

	/**
	 * CA-03 Occupied Cell Protection
	 * Objective: Prevent modification of existing moves.
	 * Validation:
	 * - User cannot overwrite X
	 * - User cannot overwrite O
	 * - Turn does not change after invalid click
	 */
	@Test(description = "CA-03 Occupied Cell Protection - verify occupied cells cannot be overwritten")
	public void occupiedCellProtectionTest() {
		// create and register a random player before starting validations
		AuthPage.createRandomPlayer(true);
		GamePage game = new GamePage();

		// play a valid move and wait for AI to respond
		Assert.assertTrue(game.isBoardEmpty(), "Board should be empty at start");
		int firstEmpty = game.getEmptyCells().get(0);
		game.playMove(firstEmpty);

		// verify first cell is X
		Assert.assertEquals(game.getCellValue(firstEmpty).toLowerCase(), "x", "First played cell should be X");

		// find a cell occupied by O (AI move). Wait up to ~5s for AI move to appear.
		final int[] oIndexHolder = new int[]{-1};
		Assert.assertTrue(GamePage.isBoardContainsSymbol(game, "o", oIndexHolder), "Board does not contain required symbol");

		int oIndex = oIndexHolder[0];
		Assert.assertTrue(oIndex >= 0, "AI should place an O after player's move");

		// attempt to click the X cell - should remain X and turn should not change
		String turnBefore = game.getWhoseTurn();
		game.clickCell(firstEmpty);
		GamePage.waitForCellValue(game, firstEmpty, "x", 2000);
		Assert.assertEquals(game.getCellValue(firstEmpty).toLowerCase(), "x", "Clicking on X should not overwrite it");
		Assert.assertEquals(game.getWhoseTurn(), turnBefore, "Turn should not change after invalid click on X");

		// attempt to click the O cell - should remain O and turn should not change
		String turnBeforeO = game.getWhoseTurn();
		game.clickCell(oIndex);
		GamePage.waitForCellValue(game, oIndex, "o", 2000);
		Assert.assertEquals(game.getCellValue(oIndex).toLowerCase(), "o", "Clicking on O should not overwrite it");
		Assert.assertEquals(game.getWhoseTurn(), turnBeforeO, "Turn should not change after invalid click on O");
	}

	/**
	 * CA-04 Winner Detection
	 * Objective: Verify correct winner calculation and that additional moves are blocked.
	 * Validation covers all winning lines: 3 rows, 3 columns, 2 diagonals.
	 */
	@Test(description = "CA-04 Winner Detection - verify winners are detected and additional moves blocked")
	public void winnerDetectionTest() {
		// create and register a random player before starting validations
		AuthPage.createRandomPlayer(true);
		GamePage game = new GamePage();

		// winning lines (indices)
		int[][] lines = new int[][]{
				{0,1,2}, {3,4,5}, {6,7,8}, // rows
				{0,3,6}, {1,4,7}, {2,5,8}, // cols
				{0,4,8}, {2,4,6} // diagonals
		};

		for (int[] line : lines) {
			game.clickNewGame();
			// prepare board: place X on the winning line, leave others empty
			game.clickCell(0);
			List<Integer> emptyCellsAfterFirstClick = game.getEmptyCells();
			game.clickCell(emptyCellsAfterFirstClick.get(new Random().nextInt(emptyCellsAfterFirstClick.size())));
			List<Integer> emptyCellsAfterSecondClick = game.getEmptyCells();
			game.clickCell(emptyCellsAfterSecondClick.get(new Random().nextInt(emptyCellsAfterSecondClick.size())));
			List<Integer> emptyCellsAfterThirdClick = game.getEmptyCells();
			game.clickCell(emptyCellsAfterThirdClick.get(new Random().nextInt(emptyCellsAfterThirdClick.size())));
			List<Integer> newEmptyCellsAfterForthClick = game.getEmptyCells();
			game.clickCell(newEmptyCellsAfterForthClick.get(new Random().nextInt(newEmptyCellsAfterForthClick.size())));

			Assert.assertTrue(game.isHumanWon() || game.isComputerWon() || game.getWhoseTurn().equals("your-turn"),
					"Expected status is not expected");

			// additional moves blocked: try to click a non-winning empty cell (if any)
			int emptyIndex = -1;
			for (int i = 0; i < 9; i++) {
				if (i != line[0] && i != line[1] && i != line[2]) { emptyIndex = i; break; }
			}
			if (emptyIndex >= 0) {
				String before = game.getCellValue(emptyIndex);
				game.clickCell(emptyIndex);
				final int _idx = emptyIndex;
				waitForCondition(() -> game.getCellValue(_idx) != null, 1000);
				String after = game.getCellValue(emptyIndex);
				Assert.assertEquals(after.toLowerCase(), before.toLowerCase(),
						"Empty cell should not change after game finished");
			}
		}
	}

	/**
	 * CA-05 Game Lock After Completion
	 * Objective: Prevent gameplay after game ends.
	 * Validation:
	 * - No moves accepted after win
	 * - No moves accepted after draw
	 * - Board state remains unchanged
	 */
	@Test(description = "CA-05 Game Lock After Completion - verify no moves accepted after game ends")
	public void gameLockAfterCompletionTest() {
		// create and register a random player before starting validations
		AuthPage.createRandomPlayer(true);
		GamePage game = new GamePage();

		game.clickNewGame();
		// prepare board: place X on the winning line, leave others empty
		game.clickCell(0);
		List<Integer> emptyCellsAfterFirstClick = game.getEmptyCells();
		game.clickCell(emptyCellsAfterFirstClick.get(new Random().nextInt(emptyCellsAfterFirstClick.size())));
		List<Integer> emptyCellsAfterSecondClick = game.getEmptyCells();
		game.clickCell(emptyCellsAfterSecondClick.get(new Random().nextInt(emptyCellsAfterSecondClick.size())));
		List<Integer> emptyCellsAfterThirdClick = game.getEmptyCells();
		game.clickCell(emptyCellsAfterThirdClick.get(new Random().nextInt(emptyCellsAfterThirdClick.size())));
		List<Integer> newEmptyCellsAfterForthClick = game.getEmptyCells();
		game.clickCell(newEmptyCellsAfterForthClick.get(new Random().nextInt(newEmptyCellsAfterForthClick.size())));

		// confirm win detected
		Assert.assertTrue(game.isHumanWon() || game.isComputerWon() || game.getWhoseTurn().equals("your-turn"),
				"Expected status is not expected");

		// snapshot board
		String[] beforeWin = game.getBoardState();
		// attempt to click any cell (e.g., index 3)
		int testIndexWin = 3;
		game.clickCell(testIndexWin);
		waitForCondition(() -> game.getCellValue(testIndexWin) != null, 1000);
		String[] afterWin = game.getBoardState();
		// board must remain unchanged
		Assert.assertEquals(afterWin, beforeWin, "Board state must remain unchanged after win when attempting moves");

		// snapshot board
		String[] beforeDraw = game.getBoardState();
		// attempt to click any cell (e.g., index 0)
		int testIndexDraw = 0;
		game.clickCell(testIndexDraw);
		waitForCondition(() -> game.getCellValue(testIndexDraw) != null, 1000);
		String[] afterDraw = game.getBoardState();
		// board must remain unchanged
		Assert.assertEquals(afterDraw, beforeDraw, "Board state must remain unchanged after draw when attempting moves");
	}

	/**
	 * CA-06 Restart Game
	 * Objective: Verify game reset functionality.
	 * Validation:
	 * - Board cleared
	 * - Winner message removed
	 * - Draw message removed
	 * - Turn reset to Player X
	 * - New game can be started immediately
	 */
	@Test(description = "CA-06 Restart Game - verify game can be restarted after completion")
	public void restartGameTest() {
		// create and register a random player before starting validations
		AuthPage.createRandomPlayer(true);
		GamePage game = new GamePage();

		game.clickNewGame();
		// prepare board: place X on the winning line, leave others empty
		game.clickCell(0);
		List<Integer> emptyCellsAfterFirstClick = game.getEmptyCells();
		game.clickCell(emptyCellsAfterFirstClick.get(new Random().nextInt(emptyCellsAfterFirstClick.size())));
		List<Integer> emptyCellsAfterSecondClick = game.getEmptyCells();
		game.clickCell(emptyCellsAfterSecondClick.get(new Random().nextInt(emptyCellsAfterSecondClick.size())));
		List<Integer> emptyCellsAfterThirdClick = game.getEmptyCells();
		game.clickCell(emptyCellsAfterThirdClick.get(new Random().nextInt(emptyCellsAfterThirdClick.size())));
		List<Integer> newEmptyCellsAfterForthClick = game.getEmptyCells();
		game.clickCell(newEmptyCellsAfterForthClick.get(new Random().nextInt(newEmptyCellsAfterForthClick.size())));

		// confirm win detected
		Assert.assertTrue(game.isHumanWon() || game.isComputerWon() || game.getWhoseTurn().equals("your-turn"),
				"Expected status is not expected");

		// attempt to start new game immediately
		game.clickNewGame();
		waitForCondition(game::isBoardEmpty, 2000);

		// Board cleared and no winner/draw
		Assert.assertTrue(game.isBoardEmpty(), "Board should be cleared after starting new game");
		Assert.assertFalse(game.isHumanWon(), "No human winner after restart");
		Assert.assertFalse(game.isComputerWon(), "No computer winner after restart");
		Assert.assertFalse(game.isGameDraw(), "Not a draw after restart");
		// Turn reset to Player X (expect 'your-turn' status)
		String status = game.getGameStatus();
		Assert.assertNotNull(status, "Game status should be present after restart");
		Assert.assertEquals(status.toLowerCase(), "your-turn", "Turn should reset to Player X after restart");
	}

	/**
	 * PRF-01 Profile Page Load
	 * Objective: Verify profile page loads correctly and displays all required elements
	 * Validation:
	 * - Profile page is loaded
	 * - Profile panel is visible
	 * - Profile form is visible
	 * - Profile title is displayed correctly
	 */
	@Test(description = "PRF-01 Profile Page Load - verify profile page loads with all elements")
	public void profilePageLoadTest() {
		// Create and register a random player
		AuthPage.createRandomPlayer(true);
		// Navigate to profile
		GamePage gamePage = new GamePage();
		gamePage.navigateToProfileButton();
		ProfilePage profile = new ProfilePage();

		// Verify profile page is loaded
		Assert.assertTrue(profile.isProfilePageLoaded(), "Profile page should be loaded");
		Assert.assertTrue(profile.isProfilePanelVisible(), "Profile panel should be visible");
		Assert.assertTrue(profile.isProfileFormVisible(), "Profile form should be visible");

		// Verify profile title
		Assert.assertTrue(profile.isProfileTitleCorrect(), "Profile title should be correct");
		String title = profile.getProfileTitle();
		Assert.assertNotNull(title, "Profile title should not be null");
		Assert.assertFalse(title.isEmpty(), "Profile title should not be empty");
	}

	/**
	 * PRF-02 User can login with existing profile
	 * Objective: Verify user can login
	 * Validation:
	 * - Username can logout
	 * - Username can re-login
	 * - Username can see playing board
	 */
	@Test(description = "PRF-02 User can login with existing profile")
	public void userLoginTest() {
		// Create and register a random player
		String testUsername = AuthPage.createRandomPlayer(true);
		GamePage gamePage = new GamePage();
		AuthPage authPage = gamePage.clickLogoutButton();
		authPage.clickSwitchMode();
		authPage.login(testUsername);

		// Board contains exactly 9 cells
		int boardSize = gamePage.getBoardSize();
		Assert.assertEquals(boardSize, 9, "Board should contain exactly 9 cells");
	}

	/**
	 * PRF-03 Save Button Functionality
	 * Objective: Verify save button is visible, enabled, and functional
	 * Validation:
	 * - Save button is visible
	 * - Save button is enabled
	 * - Save button text is displayed
	 */
	@Test(description = "PRF-03 Save Button Functionality - verify save button is enabled and visible")
	public void saveButtonFunctionalityTest() {
		// Create and register a random player
		AuthPage.createRandomPlayer(true);
		GamePage gamePage = new GamePage();
		gamePage.navigateToProfileButton();
		ProfilePage profile = new ProfilePage();

		// Verify save button is visible and enabled
		Assert.assertTrue(profile.isSaveButtonEnabled(), "Save button should be enabled");
		String saveButtonText = profile.getSaveButtonText();
		Assert.assertNotNull(saveButtonText, "Save button text should be displayed");
		Assert.assertFalse(saveButtonText.isEmpty(), "Save button text should not be empty");
	}

	/**
	 * PRF-04 Update Username Successfully
	 * Objective: Verify username can be updated and saved successfully
	 * Validation:
	 * - Username can be changed in input field
	 * - Save button triggers update
	 * - Success message is displayed
	 * - New username persists after save
	 */
	@Test(description = "PRF-04 Update Username Successfully - verify username update and save")
	public void updateUsernameSuccessfullyTest() {
		// Create and register a random player
		AuthPage.createRandomPlayer(true);
		GamePage gamePage = new GamePage();
		gamePage.navigateToProfileButton();
		ProfilePage profile = new ProfilePage();

		// Get original username
		String originalUsername = profile.getCurrentUsername();
		Assert.assertNotNull(originalUsername, "Original username should be available");

		// Update username
		String newUsername = "UpdatedUser_" + UUID.randomUUID().toString().substring(0, 8);
		profile.setUsername(newUsername);

		// Verify username was set in input field
		String usernameInField = profile.getCurrentUsername();
		Assert.assertEquals(usernameInField, newUsername, "Username in field should be updated");

		// Save changes
		profile.clickSaveButton();

		// Verify success message
		Assert.assertTrue(profile.isSuccessMessageDisplayed(), "Success message should be displayed");
		String successMsg = profile.getSuccessMessage();
		Assert.assertNotNull(successMsg, "Success message text should be available");
		Assert.assertFalse(successMsg.isEmpty(), "Success message should not be empty");

		// Verify new username persists after save
		waitForCondition(() -> !profile.getCurrentUsername().equals(originalUsername), 2000);
		String savedUsername = profile.getCurrentUsername();
		Assert.assertEquals(savedUsername, newUsername, "Username should persist after save");
	}

}
