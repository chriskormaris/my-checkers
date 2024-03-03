package com.chriskormaris.mycheckers.gui.frame;


import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptySquare;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.FenUtils;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.enumeration.GuiType;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.GuiUtils;
import com.chriskormaris.mycheckers.gui.util.ResourceLoader;
import com.chriskormaris.mycheckers.gui.util.SoundUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.plaf.metal.MetalButtonUI;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;


public class ButtonsFrame extends CheckersFrame {

	// The position (0, 0) of the checkersButtons,
	// corresponds to the position (0, 0) of the CheckersBoard's gameBoard.
	JButton[][] checkersButtons;

	boolean startingButtonIsClicked;
	boolean buttonsEnabled;

	public ButtonsFrame() {
		this(GuiConstants.TITLE);
	}

	public ButtonsFrame(String title) {
		super(title);

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		height = (int) screenSize.getHeight() - 60;
		width = height + 60;

		gameParameters = new GameParameters();
		gameParameters.setGuiType(GuiType.BUTTONS);
		newGameParameters = new GameParameters(gameParameters);

		buttonsEnabled = true;

		nextAndCapturePositions = new HashMap<>();

		// Change JDialog style.
		// JDialog.setDefaultLookAndFeelDecorated(true);

		initializeGUI();
		initializeAI();

		super.add(guiPanel);
		super.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		super.pack();
		super.setSize(new Dimension(width, height));
		super.setMinimumSize(super.getSize());
		super.setLocation((int) (screenSize.getWidth() - super.getWidth()) / 2, 5);
		super.setResizable(false);
		// super.setFocusable(true);

		BufferedImage icon;
		try {
			icon = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
			super.setIconImage(icon);
		} catch (IOException ex) {
			throw new RuntimeException(ex);
		}
	}

	@Override
	void initializeGUI() {
		configureGuiStyle();

		// Set up the main GUI.
		// guiPanel.setBorder(new EmptyBorder(0, 0, 0, 0));
		guiPanel.setLayout(new BoxLayout(guiPanel, BoxLayout.Y_AXIS));

		initializeMoveTextPaneBar();
		setMoveMessage();

		initializeCheckersButtons();
		initializeCheckersPanel();

		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();

		setScoreAndTimeMessage();
	}

	@Override
	void initializeCheckersPanel() {
		if (checkersPanel != null) {
			guiPanel.remove(checkersPanel);
		}
		checkersPanel = new JPanel(new GridLayout(checkersBoard.getNumOfRows() + 2, checkersBoard.getNumOfColumns() + 2));
		checkersPanel.setBorder(new LineBorder(Color.BLACK));
		checkersPanel.setPreferredSize(new Dimension(width, height - 100));
		guiPanel.add(checkersPanel, BorderLayout.CENTER);

		// fill the Checkers board panel
		checkersPanel.add(new JLabel(""));

		// fill the top row
		// Remember: ASCII decimal character code for the character 'A' is 65
		if (flipBoard) {
			for (int j = checkersBoard.getNumOfColumns() - 1; j >= 0; j--) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		} else {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		}

		checkersPanel.add(new JLabel(""));

		// fill the black non-pawn checker row
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns() + 1; j++) {
				if (j == 0 || j == checkersBoard.getNumOfColumns()) {
					int rankNumber = checkersBoard.getNumOfRows() - i;
					if (flipBoard) {
						rankNumber = i + 1;
					}
					checkersPanel.add(new JLabel(String.valueOf(rankNumber), SwingConstants.CENTER));
				} else {
					checkersPanel.add(checkersButtons[i][j]);
				}
				if (j == 0) {
					checkersPanel.add(checkersButtons[i][j]);
				}
			}
		}

		// fill the bottom row
		checkersPanel.add(new JLabel(""));
		if (flipBoard) {
			for (int j = checkersBoard.getNumOfColumns() - 1; j >= 0; j--) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		} else {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				checkersPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
			}
		}
	}

	@Override
	void undo() {
		if (!undoCheckersBoards.isEmpty()) {
			System.out.println("Undo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				if (!buttonsEnabled) {
					enableCheckersButtons();
				}
				startingButtonIsClicked = false;
				hideNextPositions();
			}

			redoCheckersBoards.push(new CheckersBoard(checkersBoard));
			placeCheckersToCheckersBoard(undoCheckersBoards.pop());

			redoCapturedCheckers.push(capturedCheckers.clone());
			capturedCheckers = undoCapturedCheckers.pop();
			resetCapturedCheckersPanel();

			resetScore();
			setScoreAndTimeMessage();

			setMoveMessage();

			System.out.println();
			System.out.println(checkersBoard);

			if (undoCheckersBoards.isEmpty()) {
				undoItem.setEnabled(false);
			}

			if (redoItem != null) {
				redoItem.setEnabled(true);
			}

			if (exportFenPositionItem != null) {
				exportFenPositionItem.setEnabled(true);
			}

			if (saveCheckpointItem != null) {
				saveCheckpointItem.setEnabled(true);
			}

			isGameOver = false;
		}
	}

	// NOTE: We are not able to perform a redo,
	// if we are in a terminal state, because the game has ended.
	@Override
	void redo() {
		if (!redoCheckersBoards.isEmpty()) {
			System.out.println("Redo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				startingButtonIsClicked = false;
				hideNextPositions();
			}

			undoCheckersBoards.push(new CheckersBoard(checkersBoard));
			checkersBoard = redoCheckersBoards.pop();
			placeCheckersToCheckersBoard(checkersBoard);

			capturedCheckers = redoCapturedCheckers.pop();
			undoCapturedCheckers.push(capturedCheckers.clone());
			resetCapturedCheckersPanel();

			resetScore();
			setScoreAndTimeMessage();

			setMoveMessage();

			if (redoCheckersBoards.isEmpty()) {
				redoItem.setEnabled(false);
			}

			System.out.println();
			System.out.println(checkersBoard);

			setMoveMessage();
			setScoreAndTimeMessage();

			if (undoItem != null) {
				undoItem.setEnabled(true);
			}

			checkForGameOver();
		}
	}

	private void initializeCheckersButtons() {
		checkersButtons = new JButton[checkersBoard.getNumOfRows()][checkersBoard.getNumOfColumns()];

		// Create the Checkers board square buttons.
		Insets buttonMargin = new Insets(0, 0, 0, 0);
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				JButton button = new JButton();
				button.setMargin(buttonMargin);

				button.setIcon(null);

				button.setBackground(getColorByRowCol(i, j));

				// button.setBorderPainted(false);
				button.setFocusPainted(false);
				button.setFocusable(false);
				// button.setRolloverEnabled(true);
				// button.setOpaque(false);

				if (gameParameters.getGuiStyle() == GuiStyle.SYSTEM) {
					button.setUI(new MetalButtonUI());
				}

				int row;
				int column;
				if (flipBoard) {
					row = checkersBoard.getNumOfRows() - 1 - i;
					column = checkersBoard.getNumOfColumns() - 1 - j;
				} else {
					row = i;
					column = j;
				}

				button.addActionListener(e -> checkersButtonClick(row, column, button));

				checkersButtons[i][j] = button;
			}
		}
	}

	@Override
	public void startNewGame() {
		if (newGameParameters.getGuiType() == GuiType.BUTTONS) {
			startNewGame(Constants.DEFAULT_STARTING_FEN_POSITION);
		} else if (newGameParameters.getGuiType() == GuiType.DRAG_AND_DROP) {
			super.dispose();
			CheckersFrame dragAndDropFrame = new DragAndDropFrame();
			dragAndDropFrame.newGameParameters = newGameParameters;
			dragAndDropFrame.startNewGame();
		}
	}

	@Override
	public void startNewGame(String fenPosition) {
		System.out.println("Starting new game!");

		gameParameters = new GameParameters(newGameParameters);

		flipBoard = gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanAllegiance() == Allegiance.BLACK;

		if (undoItem != null) {
			undoItem.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
		}

		/* If running "CheckersGUI.java", you must use this! */
		guiPanel.removeAll();

		restoreDefaultValues(fenPosition);

		initializeGUI();

		redrawCheckersBoard();

		initializeAI();

		setMoveMessage();

		System.out.println();
		System.out.println(checkersBoard);

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanAllegiance() == Allegiance.BLACK) {
			aiMove(ai);
		} else if (gameParameters.getGameMode() == GameMode.AI_VS_AI) {
			playAiVsAi();
		}
	}

	// Restores all the default values.
	@Override
	void restoreDefaultValues(String fenPosition) {
		if (fenPosition.equals(Constants.DEFAULT_STARTING_FEN_POSITION)) {
			checkersBoard = new CheckersBoard(
					gameParameters.getNumOfRowsAndColumns(),
					gameParameters.getNumOfCheckers()
			);
		} else {
			checkersBoard = FenUtils.getCheckersBoardFromFenPosition(fenPosition);
		}

		startingPosition = "";
		endingPosition = "";

		undoCheckersBoards.clear();
		redoCheckersBoards.clear();

		initializeCapturedCheckers();

		undoCapturedCheckers.clear();
		redoCapturedCheckers.clear();

		undoCheckersBoards.push(new CheckersBoard(checkersBoard));
		undoCapturedCheckers.push(capturedCheckers.clone());

		if (fenPosition.equals(Constants.DEFAULT_STARTING_FEN_POSITION)) {
			score = 0;
		} else {
			resetScore();
		}

		whiteCapturedCheckersCounter = 0;
		blackCapturedCheckersCounter = 0;

		startingButtonIsClicked = false;

		nextPositions = new HashSet<>();

		buttonsEnabled = true;

		if (undoItem != null) {
			undoItem.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
		}

		isGameOver = false;

		whitePlayerElapsedSeconds = 0;
		blackPlayerElapsedSeconds = 0;
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN && gameParameters.isEnableTimeLimit()) {
			if (whitePlayerTimer == null || blackPlayerTimer == null) {
				initializeTimers();
			} else {
				whitePlayerTimer.restart();
				blackPlayerTimer.restart();
			}
		} else {
			if (whitePlayerTimer != null) {
				whitePlayerTimer.stop();
			}
			if (blackPlayerTimer != null) {
				blackPlayerTimer.stop();
			}
		}

		timeUp = false;
	}

	// This method is only called from inside a checkers button listener.
	private void checkersButtonClick(int row, int column, JButton button) {
		hideNextPositions();

		String position = checkersBoard.getPositionByRowCol(row, column);
		Checker checker = checkersBoard.getGameBoard()[row][column];

		int startingPositionRow;
		int startingPositionColumn;
		Checker startingChecker = null;
		if (!startingPosition.isEmpty()) {
			startingPositionRow = checkersBoard.getRowFromPosition(startingPosition);
			startingPositionColumn = checkersBoard.getColumnFromPosition(startingPosition);
			startingChecker = checkersBoard.getGameBoard()[startingPositionRow][startingPositionColumn];
		}

		if (!startingButtonIsClicked &&
				(checker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
						|| checker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {

			startingPosition = position;

			if (!(checker instanceof EmptySquare)) {
				Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
				boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);
				nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(position);
				if (captureMoveExists) {
					checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
				}

				nextPositions = nextAndCapturePositions.keySet();
				button.setBackground(Color.CYAN);

				// Display the next positions.
				if (gameParameters.isShowNextMoves()) {
					showNextPositions(checker);
				}

				startingButtonIsClicked = true;
			}

		} else if (startingButtonIsClicked && startingChecker != null &&
				(startingChecker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
						|| startingChecker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {

			startingButtonIsClicked = false;
			endingPosition = position;

			if (nextPositions.contains(endingPosition)) {
				Set<String> capturePositions = nextAndCapturePositions.get(endingPosition);

				Move move = new Move(startingPosition, endingPosition, capturePositions);
				makeDisplayMove(move);

				if (checkForGameOver()) return;

				if (gameParameters.isEnableSounds()) {
					SoundUtils.playMoveSound();
				}

				if (undoItem != null) {
					undoItem.setEnabled(true);
				}
				if (redoItem != null) {
					redoItem.setEnabled(false);
				}

				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
					aiMove(ai);
				}
			}
		}
	}

	@Override
	void makeDisplayMove(Move move) {
		String positionStart = move.getPositionStart();
		int rowStart = checkersBoard.getRowFromPosition(positionStart);
		int columnStart = checkersBoard.getColumnFromPosition(positionStart);
		Checker startingChecker = checkersBoard.getGameBoard()[rowStart][columnStart];

		String positionEnd = move.getPositionEnd();
		int rowEnd = checkersBoard.getRowFromPosition(positionEnd);

		Set<String> capturePositions = move.getCapturePositions();

		redoCheckersBoards.clear();
		redoCapturedCheckers.clear();

		redoCheckersBoards.clear();
		redoCapturedCheckers.clear();

		if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
				|| (gameParameters.getHumanAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
				|| gameParameters.getHumanAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {
			undoCheckersBoards.push(new CheckersBoard(checkersBoard));
			undoCapturedCheckers.push(capturedCheckers.clone());
		}

		checkersBoard.makeMove(move, true);

		// Remove captured checkers implementation here.
		if (!capturePositions.isEmpty()) {
			for (String capturePosition : capturePositions) {
				if (!capturePosition.equals(positionEnd)) {
					checkersBoard.getCheckersToPlace().put(capturePosition, new EmptySquare());
				}
			}
		}

		// Implementation of "piece promotion" here.
		if (startingChecker instanceof Piece
				&& (startingChecker.getAllegiance() == Allegiance.WHITE && rowEnd == 0
				|| startingChecker.getAllegiance() == Allegiance.BLACK && rowEnd == checkersBoard.getNumOfRows() - 1)) {

			if (startingChecker.getAllegiance() == Allegiance.WHITE) {
				JOptionPane.showMessageDialog(
						this,
						"Promoting White Piece to King!",
						"White Piece Promotion",
						JOptionPane.INFORMATION_MESSAGE
				);
			} else {
				JOptionPane.showMessageDialog(
						this,
						"Promoting Black Piece to King!",
						"Black Piece Promotion",
						JOptionPane.INFORMATION_MESSAGE
				);
			}

			Checker king = new King(startingChecker.getAllegiance());
			checkersBoard.getCheckersToPlace().put(positionEnd, king);
		}

		// Increase halfMove.
		checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
		checkersBoard.setPlayer(checkersBoard.getNextPlayer());

		// Add captured pieces to "capturedCheckersPanel".
		if (!capturePositions.isEmpty()) {
			Allegiance capturedCheckersAllegiance = Allegiance.NONE;
			if (startingChecker.getAllegiance() == Allegiance.WHITE) {
				capturedCheckersAllegiance = Allegiance.BLACK;
			} else if (startingChecker.getAllegiance() == Allegiance.BLACK) {
				capturedCheckersAllegiance = Allegiance.WHITE;
			}
			for (int i = 0; i < capturePositions.size(); i++) {
				updateCapturedCheckers(capturedCheckersAllegiance);
				addCapturedCheckerImage(capturedCheckersAllegiance);
			}
		}

		for (String position : checkersBoard.getPositionsToRemove()) {
			removeCheckerFromPosition(position);
		}
		for (String position : checkersBoard.getCheckersToPlace().keySet()) {
			Checker checkerToPlace = checkersBoard.getCheckersToPlace().get(position);
			placeCheckerToPosition(position, checkerToPlace);
		}
		checkersBoard.getPositionsToRemove().clear();
		checkersBoard.getCheckersToPlace().clear();

		setMoveMessage();

		resetScore();
		setScoreAndTimeMessage();

		System.out.println();
		System.out.println(checkersBoard);
	}

	@Override
	void showNextPositions(Checker checker) {
		for (String nextPosition : nextPositions) {
			int nextPositionRow = checkersBoard.getRowFromPosition(nextPosition);
			int nextPositionColumn = checkersBoard.getColumnFromPosition(nextPosition);

			int nextPositionButtonRow = nextPositionRow;
			int nextPositionButtonColumn = nextPositionColumn;
			if (flipBoard) {
				nextPositionButtonRow = checkersBoard.getNumOfRows() - 1 - nextPositionRow;
				nextPositionButtonColumn = checkersBoard.getNumOfColumns() - 1 - nextPositionColumn;
			}
			JButton nextPositionButton = checkersButtons[nextPositionButtonRow][nextPositionButtonColumn];
			Checker nextPositionChecker = checkersBoard.getGameBoard()[nextPositionRow][nextPositionColumn];

			Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);
			if (!capturePositions.isEmpty()) {
				nextPositionButton.setBackground(Color.RED);
			} else if (nextPositionChecker instanceof EmptySquare) {
				nextPositionButton.setBackground(Color.BLUE);
			}

			if (checker instanceof Piece &&
					(checker.getAllegiance() == Allegiance.WHITE
							&& nextPositionRow == 0
							|| checker.getAllegiance() == Allegiance.BLACK
							&& nextPositionRow == checkersBoard.getNumOfRows() - 1)) {
				nextPositionButton.setBackground(Color.GREEN);
			}
		}
	}

	@Override
	void hideNextPositions() {
		if (startingPosition != null && !startingPosition.isEmpty()) {
			int startingPositionRow = checkersBoard.getRowFromPosition(startingPosition);
			int startingPositionColumn = checkersBoard.getColumnFromPosition(startingPosition);

			if (flipBoard) {
				startingPositionRow = checkersBoard.getNumOfRows() - 1 - startingPositionRow;
				startingPositionColumn = checkersBoard.getNumOfColumns() - 1 - startingPositionColumn;
			}
			JButton startingButton = checkersButtons[startingPositionRow][startingPositionColumn];

			startingButton.setBackground(getColorByRowCol(startingPositionRow, startingPositionColumn));
		}
		if (gameParameters.isShowNextMoves()) {
			for (String nextPosition : nextPositions) {
				int row = checkersBoard.getRowFromPosition(nextPosition);
				int column = checkersBoard.getColumnFromPosition(nextPosition);

				if (flipBoard) {
					row = checkersBoard.getNumOfRows() - 1 - row;
					column = checkersBoard.getNumOfColumns() - 1 - column;
				}
				JButton button = checkersButtons[row][column];

				button.setBackground(getColorByRowCol(row, column));
			}
		}
	}

	// It inserts the given checker to the given position on the board
	// (both the data structure and the GUI).
	@Override
	void placeCheckerToPosition(String position, Checker checker) {
		int column = checkersBoard.getColumnFromPosition(position);
		int row = checkersBoard.getRowFromPosition(position);
		checkersBoard.getGameBoard()[row][column] = checker;

		String imagePath = GuiUtils.getImagePath(checker);
		ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(imagePath, GuiConstants.CHECKER_SQUARE_PIXEL_SIZE);

		if (flipBoard) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}
		checkersButtons[row][column].setIcon(checkerImage);
	}

	// It removes the given checker from the board (both the data structure and the GUI).
	@Override
	void removeCheckerFromPosition(String position) {
		int row = checkersBoard.getRowFromPosition(position);
		int column = checkersBoard.getColumnFromPosition(position);

		checkersBoard.getGameBoard()[row][column] = new EmptySquare();

		if (flipBoard) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}

		checkersButtons[row][column].setIcon(null);
	}

	@Override
	void redrawCheckersBoard() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				Checker checker = checkersBoard.getGameBoard()[i][j];
				String position = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(position, checker);
			}
		}
	}

	@Override
	void placeCheckersToCheckersBoard(CheckersBoard checkersBoard) {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				String checkerPosition = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
			}
		}
	}

	@Override
	void placeCheckersToCheckersBoard(String fenPosition) {
		checkersBoard = FenUtils.getCheckersBoardFromFenPosition(
				fenPosition,
				gameParameters.getNumOfRowsAndColumns(),
				gameParameters.getNumOfCheckers()
		);

		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				String checkerPosition = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
			}
		}
	}

	private void enableCheckersButtons() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				JButton button = checkersButtons[i][j];
				button.setEnabled(true);

				int row;
				int column;
				if (flipBoard) {
					row = checkersBoard.getNumOfRows() - 1 - i;
					column = checkersBoard.getNumOfColumns() - 1 - j;
				} else {
					row = i;
					column = j;
				}

				button.addActionListener(e -> checkersButtonClick(row, column, button));
			}
		}
		buttonsEnabled = true;
	}

	private void disableCheckersButtons() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				ActionListener[] actionListeners = checkersButtons[i][j].getActionListeners();
				if (actionListeners.length > 0) {
					checkersButtons[i][j].removeActionListener(actionListeners[0]);
				}
			}
		}
		buttonsEnabled = false;
	}

	@Override
	void disableCheckersPanelClicks() {
		disableCheckersButtons();
	}

	public static void main(String[] args) {
		CheckersFrame buttonsFrame = new ButtonsFrame();
		buttonsFrame.startNewGame();
	}

}
