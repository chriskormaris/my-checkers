package com.chriskormaris.mycheckers.gui.frame;


import com.chriskormaris.mycheckers.api.ai.AI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAlphaBetaPruningAI;
import com.chriskormaris.mycheckers.api.ai.RandomChoiceAI;
import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptySquare;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.FenUtils;
import com.chriskormaris.mycheckers.api.util.Utilities;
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
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Stack;

import static javax.swing.JOptionPane.PLAIN_MESSAGE;
import static javax.swing.JOptionPane.QUESTION_MESSAGE;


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

		guiPanel = new JPanel();

		tools = new JToolBar();

		turnTextPane = new JTextPane();

		checkersBoard = new CheckersBoard();

		startingPosition = "";
		endingPosition = "";

		nextHalfMoveFenPositions = new Stack<>();

		initializeCapturedCheckers();

		undoCapturedCheckers = new Stack<>();
		redoCapturedCheckers = new Stack<>();

		hintPositions = new HashSet<>();
		buttonsEnabled = true;

		nextAndCapturePositions = new HashMap<>();

		// Change JDialog style.
		// JDialog.setDefaultLookAndFeelDecorated(true);

		initializeGUI();
		initializeAI();

		super.add(guiPanel);
		super.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		super.setLocationByPlatform(true);

		// ensures the frame is the minimum size it needs to be
		// in order display the components within it
		super.pack();

		super.setSize(new Dimension(width, height));

		// ensures the minimum size is enforced.
		super.setMinimumSize(super.getSize());

		super.setLocation((int) (screenSize.getWidth() - super.getWidth()) / 2, 5);

		super.setResizable(false);
		// super.setFocusable(true);

		BufferedImage icon;
		try {
			icon = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
			super.setIconImage(icon);
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		JMenuBar menuBar = new JMenuBar();
		JMenu fileMenu = new JMenu("File");
		JMenuItem newGameItem = new JMenuItem("New Game");
		undoItem = new JMenuItem("Undo    Ctrl+Z");
		redoItem = new JMenuItem("Redo    Ctrl+Y");
		JMenuItem exportToGifItem = new JMenuItem("Export to .gif");
		JMenuItem settingsItem = new JMenuItem("Settings");
		JMenuItem importStartingFenPositionItem = new JMenuItem("Import starting FEN position");
		exportFenPositionItem = new JMenuItem("Export FEN position to file");
		saveCheckpointItem = new JMenuItem("Save Checkpoint");
		loadCheckpointItem = new JMenuItem("Load Checkpoint");
		JMenuItem exitItem = new JMenuItem("Exit");

		JMenu helpMenu = new JMenu("Help");
		JMenuItem howToPlayItem = new JMenuItem("How to Play");
		JMenuItem aboutItem = new JMenuItem("About");

		undoItem.setEnabled(false);
		redoItem.setEnabled(false);

		loadCheckpointItem.setEnabled(false);

		newGameItem.addActionListener(e -> startNewGame());

		undoItem.addActionListener(e -> {
			undo();
			saveCheckpointItem.setEnabled(true);
		});

		redoItem.addActionListener(e -> redo());

		exportToGifItem.addActionListener(e -> exportToGif());

		settingsItem.addActionListener(e -> {
			SettingsFrame settings = new SettingsFrame(this, newGameParameters);
			settings.setVisible(true);
		});

		importStartingFenPositionItem.addActionListener(e -> {
			String fenPosition = (String) JOptionPane.showInputDialog(
					this,
					"Please input the starting \"FEN\" position in the text field below:"
							+ "                                                     ",
					"Import starting FEN position",
					QUESTION_MESSAGE,
					null,
					null,
					Constants.DEFAULT_STARTING_FEN_POSITION
			);

			if (fenPosition != null) {
				startNewGame(fenPosition);
			}
		});

		exportFenPositionItem.addActionListener(e -> {
			String exportedFenPositionsFilename = (String) JOptionPane.showInputDialog(
					this,
					"Please type the name of the export file:",
					"Export FEN Position",
					QUESTION_MESSAGE,
					null,
					null,
					"exported_FEN_position.txt"
			);

			if (exportedFenPositionsFilename != null) {
				String currentPosition = FenUtils.getFenPositionFromCheckersBoard(checkersBoard);

				BufferedWriter bw = null;
				try {
					bw = new BufferedWriter(new FileWriter(exportedFenPositionsFilename));
					bw.write(currentPosition + "\n");
				} catch (IOException ex) {
					ex.printStackTrace();
				} finally {
					try {
						if (bw != null) {
							bw.flush();
							bw.close();
						}
					} catch (IOException ex) {
						ex.printStackTrace();
					}
				}
			}
		});

		saveCheckpointItem.addActionListener(e -> {
			if (!checkersBoard.isTerminalState()) {
				savedFenPosition = FenUtils.getFenPositionFromCheckersBoard(checkersBoard);
				loadCheckpointItem.setEnabled(true);
			}
		});

		loadCheckpointItem.addActionListener(e -> {
			if (savedFenPosition != null) {
				startNewGame(savedFenPosition);
			}
		});

		exitItem.addActionListener(e -> System.exit(0));

		howToPlayItem.addActionListener(e -> JOptionPane.showMessageDialog(
				this,
				GuiConstants.RULES,
				"How to Play",
				JOptionPane.INFORMATION_MESSAGE
		));

		aboutItem.addActionListener(e -> {
			JLabel label = new JLabel(
					"<html>A traditional Checkers game implementation using Minimax AI,<br>"
							+ "with Alpha-Beta Pruning.<br>"
							+ "&copy; Created by: Christos Kormaris, Athens 2021<br>"
							+ "Version " + GuiConstants.VERSION + "</html>"
			);

			BufferedImage img;
			try {
				img = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));

				Image dImg = img.getScaledInstance(
						GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
						GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
						Image.SCALE_SMOOTH
				);
				ImageIcon imageIcon = new ImageIcon(dImg);

				JOptionPane.showMessageDialog(this, label, "About", PLAIN_MESSAGE, imageIcon);
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		});

		fileMenu.add(newGameItem);
		fileMenu.add(undoItem);
		fileMenu.add(redoItem);
		fileMenu.add(exportToGifItem);
		fileMenu.add(settingsItem);
		fileMenu.add(importStartingFenPositionItem);
		fileMenu.add(exportFenPositionItem);
		fileMenu.add(saveCheckpointItem);
		fileMenu.add(loadCheckpointItem);
		fileMenu.add(exitItem);

		helpMenu.add(howToPlayItem);
		helpMenu.add(aboutItem);

		menuBar.add(fileMenu);
		menuBar.add(helpMenu);

		super.setJMenuBar(menuBar);

		super.setVisible(true);
		super.addKeyListener(undoRedoKeyListener);
	}

	@Override
	void initializeGUI() {
		configureGuiStyle();

		// Set up the main GUI.
		// guiPanel.setBorder(new EmptyBorder(0, 0, 0, 0));
		guiPanel.setLayout(new BoxLayout(guiPanel, BoxLayout.Y_AXIS));

		initializeTurnTextPaneBar();
		setTurnMessage();

		initializeCheckersButtons();
		initializeCheckersPanel();

		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();

		setScoreMessage();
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
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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
					if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
							&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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
		if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
				&& !checkersBoard.getPreviousHalfMoveFenPositions().isEmpty()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& checkersBoard.getPreviousHalfMoveFenPositions().size() >= 2) {
			System.out.println("Undo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				if (!buttonsEnabled) {
					enableCheckersButtons();
				}

				startingButtonIsClicked = false;
				hideHintPositions();
			}

			nextHalfMoveFenPositions.push(FenUtils.getFenPositionFromCheckersBoard(checkersBoard));
			redoCapturedCheckers.push(capturedCheckers.clone());
			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && !(checkersBoard.blackPlays() && isGameOver)) {
				nextHalfMoveFenPositions.push(checkersBoard.getPreviousHalfMoveFenPositions().pop());
				redoCapturedCheckers.push(undoCapturedCheckers.pop());
			}

			String fenPosition = checkersBoard.getPreviousHalfMoveFenPositions().pop();
			Stack<String> previousHalfMoveFenPositions = checkersBoard.getPreviousHalfMoveFenPositions();
			placeCheckersToCheckersBoard(fenPosition);
			checkersBoard.setPreviousHalfMoveFenPositions(previousHalfMoveFenPositions);
			capturedCheckers = undoCapturedCheckers.pop();

			resetCapturedCheckersPanel();

			resetScore();
			setScoreMessage();

			setTurnMessage();

			System.out.println();
			System.out.println(checkersBoard);

			if (checkersBoard.getPreviousHalfMoveFenPositions().isEmpty()) {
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
		if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI && !nextHalfMoveFenPositions.isEmpty()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && nextHalfMoveFenPositions.size() >= 2) {
			System.out.println("Redo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				startingButtonIsClicked = false;
				hideHintPositions();
			}

			checkersBoard.getPreviousHalfMoveFenPositions().push(FenUtils.getFenPositionFromCheckersBoard(checkersBoard));
			undoCapturedCheckers.push(capturedCheckers.clone());
			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
				checkersBoard.getPreviousHalfMoveFenPositions().push(nextHalfMoveFenPositions.pop());
				undoCapturedCheckers.push(redoCapturedCheckers.pop());
			}
			Stack<String> previousHalfMoveFenPositions = checkersBoard.getPreviousHalfMoveFenPositions();

			placeCheckersToCheckersBoard(nextHalfMoveFenPositions.pop());
			checkersBoard.setPreviousHalfMoveFenPositions(previousHalfMoveFenPositions);
			capturedCheckers = redoCapturedCheckers.pop();

			resetCapturedCheckersPanel();

			resetScore();
			setScoreMessage();

			setTurnMessage();

			if (nextHalfMoveFenPositions.isEmpty()) {
				redoItem.setEnabled(false);
			}

			System.out.println();
			System.out.println(checkersBoard);

			setTurnMessage();
			setScoreMessage();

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

				// Our checkers are 64x64 px in size, so we'll
				// "fill this in" using a transparent icon...
				ImageIcon imageIcon = new ImageIcon(
						new BufferedImage(
								GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
								GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
								BufferedImage.TYPE_INT_ARGB
						)
				);
				button.setIcon(imageIcon);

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
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
						&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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

		if (undoItem != null) {
			undoItem.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
		}

		/* If running "CheckersGUI.java", you must use this! */
		checkersPanel.removeAll();

		restoreDefaultValues(fenPosition);

		initializeGUI();

		redrawCheckersButtons();

		initializeAI();

		System.out.println();
		System.out.println(checkersBoard);

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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

		nextHalfMoveFenPositions.clear();

		initializeCapturedCheckers();

		undoCapturedCheckers.clear();
		redoCapturedCheckers.clear();

		if (fenPosition.equals(Constants.DEFAULT_STARTING_FEN_POSITION)) {
			score = 0;
		} else {
			resetScore();
		}

		whiteCapturedCheckersCounter = 0;
		blackCapturedCheckersCounter = 0;

		startingButtonIsClicked = false;

		hintPositions = new HashSet<>();

		buttonsEnabled = true;

		if (undoItem != null) {
			undoItem.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
		}

		isGameOver = false;

		setTurnMessage();
	}

	// This method is only called from inside a checkers button listener.
	private void checkersButtonClick(int row, int column, JButton button) {
		hideHintPositions();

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

				hintPositions = nextAndCapturePositions.keySet();
				button.setBackground(Color.CYAN);

				// Display the hint positions.
				for (String hintPosition : hintPositions) {
					int hintPositionRow = checkersBoard.getRowFromPosition(hintPosition);
					int hintPositionColumn = checkersBoard.getColumnFromPosition(hintPosition);

					int hintPositionButtonRow = hintPositionRow;
					int hintPositionButtonColumn = hintPositionColumn;
					if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
							&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
						hintPositionButtonRow = checkersBoard.getNumOfRows() - 1 - hintPositionRow;
						hintPositionButtonColumn = checkersBoard.getNumOfColumns() - 1 - hintPositionColumn;
					}
					JButton hintPositionButton = checkersButtons[hintPositionButtonRow][hintPositionButtonColumn];
					Checker hintPositionChecker = checkersBoard.getGameBoard()[hintPositionRow][hintPositionColumn];

					Set<String> capturePositions = nextAndCapturePositions.get(hintPosition);
					if (!capturePositions.isEmpty()) {
						hintPositionButton.setBackground(Color.RED);
					} else if (hintPositionChecker instanceof EmptySquare) {
						hintPositionButton.setBackground(Color.BLUE);
					}

					if (checker instanceof Piece &&
							(checker.getAllegiance() == Allegiance.WHITE && hintPositionRow == 0
									|| checker.getAllegiance() == Allegiance.BLACK
									&& hintPositionRow == checkersBoard.getNumOfRows() - 1)) {
						hintPositionButton.setBackground(Color.GREEN);
					}
				}

				startingButtonIsClicked = true;
			}

		} else if (startingButtonIsClicked && startingChecker != null &&
				(startingChecker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
						|| startingChecker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {

			startingButtonIsClicked = false;
			endingPosition = position;

			if (hintPositions.contains(endingPosition)) {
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

		undoCapturedCheckers.push(capturedCheckers.clone());

		nextHalfMoveFenPositions.clear();
		redoCapturedCheckers.clear();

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

		setTurnMessage();

		resetScore();
		setScoreMessage();

		System.out.println();
		System.out.println(checkersBoard);
	}

	@Override
	void hideHintPositions() {
		if (startingPosition != null && !startingPosition.isEmpty()) {
			int startingPositionRow = checkersBoard.getRowFromPosition(startingPosition);
			int startingPositionColumn = checkersBoard.getColumnFromPosition(startingPosition);

			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
					&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
				startingPositionRow = checkersBoard.getNumOfRows() - 1 - startingPositionRow;
				startingPositionColumn = checkersBoard.getNumOfColumns() - 1 - startingPositionColumn;
			}
			JButton startingButton = checkersButtons[startingPositionRow][startingPositionColumn];

			startingButton.setBackground(getColorByRowCol(startingPositionRow, startingPositionColumn));
		}
		for (String hintPosition : hintPositions) {
			int row = checkersBoard.getRowFromPosition(hintPosition);
			int column = checkersBoard.getColumnFromPosition(hintPosition);

			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
					&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
				row = checkersBoard.getNumOfRows() - 1 - row;
				column = checkersBoard.getNumOfColumns() - 1 - column;
			}
			JButton button = checkersButtons[row][column];

			button.setBackground(getColorByRowCol(row, column));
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

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}

		// Our checkers are 64x64 px in size, so we'll
		// 'fill this in' using a transparent icon.
		ImageIcon imageIcon = new ImageIcon(new BufferedImage(
				GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
				GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
				BufferedImage.TYPE_INT_ARGB
		));
		checkersButtons[row][column].setIcon(imageIcon);
	}

	private void redrawCheckersButtons() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				Checker checker = checkersBoard.getGameBoard()[i][j];
				String position = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(position, checker);
			}
		}
	}

	@Override
	void placeCheckersToCheckersBoard(String fenPosition) {
		checkersBoard = FenUtils.getCheckersBoardFromFenPosition(fenPosition);

		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				String checkerPosition = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
			}
		}

		setTurnMessage();
	}

	private void enableCheckersButtons() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				JButton button = checkersButtons[i][j];
				button.setEnabled(true);

				int row;
				int column;
				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
						&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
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

	void disableCheckersButtons() {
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

	public static void main(String[] args) {
		CheckersFrame buttonsFrame = new ButtonsFrame();
		buttonsFrame.startNewGame();
	}

}
