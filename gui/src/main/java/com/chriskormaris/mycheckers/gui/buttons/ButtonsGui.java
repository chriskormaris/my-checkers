package com.chriskormaris.mycheckers.gui.buttons;


import static javax.swing.JOptionPane.PLAIN_MESSAGE;
import static javax.swing.JOptionPane.QUESTION_MESSAGE;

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
import com.chriskormaris.mycheckers.api.enumeration.GameResult;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.FenUtils;
import com.chriskormaris.mycheckers.api.util.Utilities;
import com.chriskormaris.mycheckers.gui.drag_and_drop.DragAndDropGui;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.enumeration.GuiType;
import com.chriskormaris.mycheckers.gui.settings.SettingsWindow;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.GuiUtils;
import com.chriskormaris.mycheckers.gui.util.ResourceLoader;
import com.chriskormaris.mycheckers.gui.util.SoundUtils;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Stack;
import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.LineBorder;
import javax.swing.plaf.metal.MetalButtonUI;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;


public class ButtonsGui extends JFrame {

	public GameParameters gameParameters;
	public GameParameters newGameParameters;

	int width;
	int height;

	JPanel guiPanel;

	JToolBar tools;

	JPanel checkersPanel;
	JPanel capturedCheckersPanel;

	JTextPane turnTextPane;

	// The position (0, 0) of the checkersButtons,
	// corresponds to the position (0, 0) of the CheckersBoard's gameBoard.
	JButton[][] checkersButtons;

	// 2 * checkersBoard.getNumOfCheckers() captured checkers at maximum,
	// plus 1 label for displaying the score.
	JLabel[] capturedCheckersImages;

	int score;

	int whiteCapturedCheckersCounter;
	int blackCapturedCheckersCounter;

	// The position (0, 0) of the "checkersBoard.getGameBoard()" is the lower left button
	// of the JButton array "checkersButtons".
	// The position (checkersBoard.getNumOfRows() - 1, 0) of the "checkersBoard.getGameBoard()" is the upper left button
	// of the JButton array "checkersButtons".
	CheckersBoard checkersBoard;

	String savedFenPosition;

	String startingPosition;
	String endingPosition;

	// This stack of "String" objects is used to handle the "undo" and "redo" functionality.
	Stack<String> nextHalfMoveFenPositions;

	// The length of this array is 12 (or 8) elements.
	// The first 12 (or 8) elements represent White captured checkers and are capital chars.
	// The last 12 (or 8) elements represent Black captured checkers and are lowercase chars.
	// The elements could also be '-', which is a placeholder for future captured pieces.
	char[] capturedCheckers;

	// These stacks of "char" arrays are used to handle the "undo" and "redo" functionality.
	Stack<char[]> undoCapturedCheckers;
	Stack<char[]> redoCapturedCheckers;

	boolean startingButtonIsClicked;
	Set<String> hintPositions;
	boolean buttonsEnabled;

	// This variable is used for the implementation of "Human vs AI".
	AI ai;

	// This variable is used for the implementation of "AI vs AI".
	boolean isGameOver;

	Map<String, Set<String>> nextAndCapturePositions;

	JMenuItem undoItem;
	JMenuItem redoItem;

	JMenuItem exportFenPositionItem;

	JMenuItem saveCheckpointItem;
	JMenuItem loadCheckpointItem;

	KeyListener undoRedoKeyListener = new KeyListener() {
		@Override
		public void keyTyped(KeyEvent e) {
		}

		@Override
		public void keyPressed(KeyEvent e) {
			if ((e.getModifiersEx() & KeyEvent.CTRL_DOWN_MASK) != 0 && e.getKeyCode() == KeyEvent.VK_Z) {
				undo();
			} else if ((e.getModifiersEx() & KeyEvent.CTRL_DOWN_MASK) != 0 && e.getKeyCode() == KeyEvent.VK_Y) {
				redo();
			}
		}

		@Override
		public void keyReleased(KeyEvent e) {
		}
	};

	public ButtonsGui() {
		this(GuiConstants.TITLE);
	}

	public ButtonsGui(String title) {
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
			SettingsWindow settings = new SettingsWindow(this, newGameParameters);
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

	private void configureGuiStyle() {
		try {
			if (gameParameters.getGuiStyle() == GuiStyle.CROSS_PLATFORM) {
				// Option 1
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} else if (gameParameters.getGuiStyle() == GuiStyle.SYSTEM) {
				// Option 2
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} else if (gameParameters.getGuiStyle() == GuiStyle.NIMBUS) {
				// Option 3
				for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
					if ("Nimbus".equals(info.getName())) {
						UIManager.setLookAndFeel(info.getClassName());
						break;
					}
				}
			}
		} catch (Exception ex1) {
			try {
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} catch (Exception ex2) {
				ex2.printStackTrace();
			}
		}
	}

	private void initializeGUI() {
		configureGuiStyle();

		// Set up the main GUI.
		// gui.setBorder(new EmptyBorder(0, 0, 0, 0));
		guiPanel.setLayout(new BoxLayout(guiPanel, BoxLayout.Y_AXIS));

		initializeTurnTextPaneBar();
		setTurnMessage();

		initializeCheckersPanel();
		initializeCheckersButtons();

		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();

		setScoreMessage();
	}


	private void setTurnMessage() {
		if (checkersBoard.getHalfMoveNumber() == 1) {
			turnTextPane.setText(GuiConstants.FIRST_TURN_TEXT);
		} else {
			String turnMessage = "Turn: " + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". ";
			turnMessage += (checkersBoard.whitePlays()) ? "White plays." : "Black plays.";

			turnTextPane.setText(turnMessage);
		}
	}


	private void setScoreMessage() {
		if (score > 0) {
			capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText("White: +" + score);
		} else if (score < 0) {
			capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText("Black: +" + (-score));
		} else {
			capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText(GuiConstants.ZERO_SCORE_TEXT);
		}
	}


	private void undo() {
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

			updateCapturedCheckersPanel();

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
	private void redo() {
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

			updateCapturedCheckersPanel();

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


	private void updateCapturedCheckersPanel() {
		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();
		score = 0;
		whiteCapturedCheckersCounter = 0;
		blackCapturedCheckersCounter = 0;
		for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers(); i++) {
			char pieceChar = capturedCheckers[i];
			if (pieceChar != '-') {
				Checker checker = Utilities.getChecker(pieceChar);
				addCapturedCheckerImage(checker.getAllegiance());
				if (checker.getAllegiance() == Allegiance.WHITE) {
					score--;
				} else if (checker.getAllegiance() == Allegiance.BLACK) {
					score++;
				}
			}
		}
		setScoreMessage();
	}


	private void exportToGif() {
		String gifName = JOptionPane.showInputDialog(
				this,
				"Please type the exported \".gif\" file name:",
				"checkers_board.gif"
		);

		if (gifName != null) {
			BufferedImage bufferedImage = new BufferedImage(
					guiPanel.getSize().width,
					guiPanel.getSize().height,
					BufferedImage.TYPE_INT_ARGB
			);
			Graphics graphics = bufferedImage.createGraphics();
			guiPanel.paint(graphics);
			graphics.dispose();
			try {
				ImageIO.write(bufferedImage, "gif", new File(gifName));
				System.out.println("Exported .gif file!");
			} catch (Exception ex) {
				System.err.println("Error exporting .gif file!");
				System.err.flush();
			}
		}
	}

	private void initializeTurnTextPaneBar() {
		if (tools != null) {
			guiPanel.remove(tools);
		}

		tools = new JToolBar();
		tools.setFloatable(false);

		turnTextPane.setEditable(false);
		turnTextPane.setFocusable(false);
		centerTextPaneAndMakeBold(turnTextPane);

		tools.add(turnTextPane);

		guiPanel.add(tools, BorderLayout.NORTH);
	}

	private void centerTextPaneAndMakeBold(JTextPane textPane) {
		// Center textPane
		StyledDocument style = textPane.getStyledDocument();
		SimpleAttributeSet align = new SimpleAttributeSet();
		StyleConstants.setAlignment(align, StyleConstants.ALIGN_CENTER);
		style.setParagraphAttributes(0, style.getLength(), align, false);

		// Make textPane bold
		MutableAttributeSet attrs = textPane.getInputAttributes();
		StyleConstants.setBold(attrs, true);
		textPane.getStyledDocument().setCharacterAttributes(0, style.getLength(), attrs, false);
	}

	private void initializeCheckersPanel() {
		if (checkersPanel != null) {
			guiPanel.remove(checkersPanel);
		}
		checkersPanel = new JPanel(new GridLayout(checkersBoard.getNumOfRows() + 2, checkersBoard.getNumOfColumns() + 2));
		checkersPanel.setBorder(new LineBorder(Color.BLACK));
		checkersPanel.setPreferredSize(new Dimension(width, height - 100));
		guiPanel.add(checkersPanel, BorderLayout.CENTER);
	}

	private void initializeCapturedCheckersPanel() {
		if (capturedCheckersPanel != null) {
			guiPanel.remove(capturedCheckersPanel);
		}
		capturedCheckersPanel = new JPanel();
		guiPanel.add(capturedCheckersPanel, BorderLayout.SOUTH);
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

				Color color = getColorByRowCol(i, j);

				button.setBackground(color);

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

	private void initializeCapturedCheckersImages() {
		capturedCheckersImages = new JLabel[2 * checkersBoard.getNumOfCheckers() + 1];

		// Create the captured checkers icons.
		for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers() + 1; i++) {
			capturedCheckersImages[i] = new JLabel();

			if (i == checkersBoard.getNumOfCheckers()) {
				capturedCheckersImages[i].setText(GuiConstants.ZERO_SCORE_TEXT);
			} else {
				// We'll "fill this in" using a transparent icon...
				ImageIcon imageIcon = new ImageIcon(
						new BufferedImage(
								GuiConstants.CAPTURED_CHECKER_PIXEL_SIZE,
								GuiConstants.CAPTURED_CHECKER_PIXEL_SIZE,
								BufferedImage.TYPE_INT_ARGB
						)
				);
				capturedCheckersImages[i].setIcon(imageIcon);
			}

			capturedCheckersPanel.add(capturedCheckersImages[i]);
		}
	}

	public void startNewGame() {
		startNewGame(Constants.DEFAULT_STARTING_FEN_POSITION);
	}

	public void startNewGame(String fenPosition) {
		if (newGameParameters.getGuiType() == GuiType.DRAG_AND_DROP) {
			super.dispose();
			DragAndDropGui dragAndDropGui = new DragAndDropGui();
			dragAndDropGui.newGameParameters = newGameParameters;
			dragAndDropGui.startNewGame();
			return;
		}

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

		restoreDefaultValues();

		initializeGUI();

		if (fenPosition.equals(Constants.DEFAULT_STARTING_FEN_POSITION)) {
			redrawCheckersButtons();
		} else {
			placeCheckersToCheckersBoard(fenPosition);
		}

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
	private void restoreDefaultValues() {
		checkersBoard = new CheckersBoard(gameParameters.getNumOfRowsAndColumns(), gameParameters.getNumOfCheckers());

		startingPosition = "";
		endingPosition = "";

		nextHalfMoveFenPositions.clear();

		initializeCapturedCheckers();

		undoCapturedCheckers.clear();
		redoCapturedCheckers.clear();

		score = 0;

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

	private void initializeCapturedCheckers() {
		capturedCheckers = new char[2 * checkersBoard.getNumOfCheckers()];
		for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers(); i++) {
			capturedCheckers[i] = '-';
		}
	}

	private void initializeAI() {
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
			if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
				if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
					if (gameParameters.getAi1MaxDepth() <= 2) {
						ai = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.BLACK);
					} else {
						ai = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.BLACK);
					}
				} else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					if (gameParameters.getAi1MaxDepth() <= 2) {
						ai = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
					} else {
						ai = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
					}
				}
			} else if (gameParameters.getAi1Type() == AiType.RANDOM_AI) {
				if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
					ai = new RandomChoiceAI(Constants.BLACK);
				} else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					ai = new RandomChoiceAI(Constants.WHITE);
				}
			}
		}
	}

	// This method is only called from inside a checkers button listener.
	private void checkersButtonClick(int row, int column, JButton button) {
		hideHintPositions();

		String position = checkersBoard.getPositionByRowCol(row, column);
		Checker checker = checkersBoard.getGameBoard()[row][column];

		int startingPositionRow;
		int startingPositionColumn;
		Checker startingChecker = null;
		if (!startingPosition.equals("")) {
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
				GuiUtils.changeSquareColor(button, Color.CYAN);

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
					if (capturePositions.size() > 0) {
						GuiUtils.changeSquareColor(hintPositionButton, Color.RED);
					} else if (hintPositionChecker instanceof EmptySquare) {
						GuiUtils.changeSquareColor(hintPositionButton, Color.BLUE);
					}

					if (checker instanceof Piece &&
							(checker.getAllegiance() == Allegiance.WHITE && hintPositionRow == 0
									|| checker.getAllegiance() == Allegiance.BLACK
									&& hintPositionRow == checkersBoard.getNumOfRows() - 1)) {
						GuiUtils.changeSquareColor(hintPositionButton, Color.GREEN);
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

	private void makeDisplayMove(Move move) {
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
		if (capturePositions.size() > 0) {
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
		if (capturePositions.size() > 0) {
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
			if (startingChecker.getAllegiance() == Allegiance.WHITE) {
				score += capturePositions.size();
			} else if (startingChecker.getAllegiance() == Allegiance.BLACK) {
				score -= capturePositions.size();
			}

			removeCheckerFromPosition(position);
		}
		for (String position : checkersBoard.getCheckersToPlace().keySet()) {
			Checker checkerToPlace = checkersBoard.getCheckersToPlace().get(position);
			placeCheckerToPosition(position, checkerToPlace);
		}
		checkersBoard.getPositionsToRemove().clear();
		checkersBoard.getCheckersToPlace().clear();

		setTurnMessage();
		setScoreMessage();

		System.out.println();
		System.out.println(checkersBoard);
	}

	private void updateCapturedCheckers(Allegiance allegiance) {
		if (allegiance == Allegiance.WHITE) {
			int index = Math.min(whiteCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
			capturedCheckers[index] = 'P';
		} else if (allegiance == Allegiance.BLACK) {
			int index = Math.min(blackCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
			index = 2 * checkersBoard.getNumOfCheckers() - index - 1;
			capturedCheckers[index] = 'p';
		}
	}

	private void addCapturedCheckerImage(Allegiance allegiance) {
		if (allegiance == Allegiance.WHITE) {
			ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(
					GuiConstants.WHITE_PIECE_IMG_PATH,
					GuiConstants.CAPTURED_CHECKER_PIXEL_SIZE
			);
			int index = Math.min(whiteCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
			capturedCheckersImages[index].setIcon(checkerImage);
		} else if (allegiance == Allegiance.BLACK) {
			ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(
					GuiConstants.BLACK_PIECE_IMG_PATH,
					GuiConstants.CAPTURED_CHECKER_PIXEL_SIZE
			);
			int index = Math.min(blackCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
			index = 2 * checkersBoard.getNumOfCheckers() - index;
			capturedCheckersImages[index].setIcon(checkerImage);
		}

		incrementCapturedCheckersCounter(allegiance);

		setScoreMessage();
	}

	public void incrementCapturedCheckersCounter(Allegiance allegiance) {
		if (allegiance == Allegiance.WHITE) {
			whiteCapturedCheckersCounter++;
		} else if (allegiance == Allegiance.BLACK) {
			blackCapturedCheckersCounter++;
		}
	}

	private boolean checkForGameOver() {
		/* Check for White win. */
		if (checkersBoard.blackPlays()) {
			checkersBoard.checkForWhiteWin();
			if (checkersBoard.getGameResult() == GameResult.WHITE_WIN) {
				String turnMessage = "Move number: "
						+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". White wins!";
				turnTextPane.setText(turnMessage);

				if (gameParameters.isEnableSounds()) {
					SoundUtils.playWinSound();
				}

				int dialogResult = JOptionPane.showConfirmDialog(
						this,
						"White wins! Black has no moves. Start a new game?",
						"Win",
						JOptionPane.YES_NO_OPTION
				);

				startNewGameOrNot(dialogResult);

				return true;
			}
		}

		/* Check for Black win. */
		else {
			checkersBoard.checkForBlackWin();
			if (checkersBoard.getGameResult() == GameResult.BLACK_WIN) {
				String turnMessage = "Move number: "
						+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". Black wins!";
				turnTextPane.setText(turnMessage);

				if (gameParameters.isEnableSounds()) {
					SoundUtils.playWinSound();
				}

				int dialogResult = JOptionPane.showConfirmDialog(
						this,
						"Black wins! White has no moves. Start a new game?",
						"Win",
						JOptionPane.YES_NO_OPTION
				);

				startNewGameOrNot(dialogResult);

				return true;
			}
		}

		// 75 full-moves without a checker capture Draw implementation.
		if (checkersBoard.checkForUnconditionalNoCaptureDraw()) {
			String turnMessage = "Move number: "
					+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
					+ ". It is a draw.";
			turnTextPane.setText(turnMessage);

			int dialogResult = JOptionPane.showConfirmDialog(
					this,
					"It is a draw! 75 full-moves have passed without a checker capture! Start a new game?",
					"Draw",
					JOptionPane.YES_NO_OPTION
			);

			startNewGameOrNot(dialogResult);

			return true;
		}

		// 50 full-moves without a checker capture Draw implementation.
		if (checkersBoard.checkForConditionalNoCaptureDraw()) {
			int dialogResult = -1;

			// In the HUMAN_VS_AI mode, show the draw dialog, only if the AI has just made a move.
			if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
					|| (checkersBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
					|| checkersBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK)) {
				dialogResult = JOptionPane.showConfirmDialog(
						this,
						"50 full-moves have passed without a checker capture! Do you want to declare a draw?",
						"Draw", JOptionPane.YES_NO_OPTION
				);
			}

			if (dialogResult == JOptionPane.YES_OPTION) {
				checkersBoard.setGameResult(GameResult.NO_CAPTURE_DRAW);
				showDeclareDrawDialog();
				return true;
			}
		}

		// Three-fold repetition draw rule implementation.
		// This situation occurs when we end up with the same Checkers board 3 different times
		// at any time in the game, not necessarily successively.
		if (checkersBoard.checkForThreefoldRepetitionDraw()) {
			if (checkersBoard.getGameResult() == GameResult.FIVEFOLD_REPETITION_DRAW) {
				String turnMessage = "Move number: "
						+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
						+ ". It is a draw.";
				turnTextPane.setText(turnMessage);

				int dialogResult = JOptionPane.showConfirmDialog(
						this,
						"It is a draw! Fivefold repetition of the same Checkers board position has occurred! " +
								"Start a new game?",
						"Draw",
						JOptionPane.YES_NO_OPTION
				);

				startNewGameOrNot(dialogResult);

				return true;
			}

			int dialogResult = -1;

			// In the HUMAN_VS_AI mode, show the draw dialog, only if the AI has just made a move.
			if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
					|| (checkersBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
					|| checkersBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK)) {
				dialogResult = JOptionPane.showConfirmDialog(
						this,
						"Threefold repetition of the same Checkers board has occurred! "
								+ "Do you want to declare a draw?",
						"Draw",
						JOptionPane.YES_NO_OPTION
				);
			}

			if (dialogResult == JOptionPane.YES_OPTION) {
				checkersBoard.setGameResult(GameResult.THREEFOLD_REPETITION_DRAW);
				showDeclareDrawDialog();
				return true;
			}
		}

		return false;
	}

	private void showDeclareDrawDialog() {
		String turnMessage = "Move number: "
				+ (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
				+ ". It is a draw.";
		turnTextPane.setText(turnMessage);

		int dialogResult = JOptionPane.showConfirmDialog(
				this,
				"It is a draw! Start a new game?",
				"Draw",
				JOptionPane.YES_NO_OPTION
		);

		startNewGameOrNot(dialogResult);
	}

	private void startNewGameOrNot(int dialogResult) {
		isGameOver = true;

		if (dialogResult == JOptionPane.YES_OPTION) {
			startNewGame();
		} else {
			if (undoItem != null) {
				undoItem.setEnabled(true);
			}
			if (redoItem != null) {
				redoItem.setEnabled(false);
			}
			if (exportFenPositionItem != null) {
				exportFenPositionItem.setEnabled(false);
			}
			if (saveCheckpointItem != null) {
				saveCheckpointItem.setEnabled(false);
			}
			disableCheckersButtons();
		}
	}


	private void aiMove(AI ai) {
		Move aiMove = ai.getNextMove(checkersBoard);
		System.out.println("aiMove: " + aiMove);

		makeDisplayMove(aiMove);
		System.out.println("board value after aiMove -> " + checkersBoard.evaluate());

		checkForGameOver();
	}

	public void playAiVsAi() {
		disableCheckersButtons();

		AI ai1;
		if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
			if (gameParameters.getAi1MaxDepth() <= 2) {
				ai1 = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
			} else {
				ai1 = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
			}
		} else {
			ai1 = new RandomChoiceAI(Constants.WHITE);
		}

		AI ai2;
		if (gameParameters.getAi2Type() == AiType.MINIMAX_AI) {
			if (gameParameters.getAi2MaxDepth() <= 2) {
				ai2 = new MinimaxAI(gameParameters.getAi2MaxDepth(), Constants.BLACK);
			} else {
				ai2 = new MinimaxAlphaBetaPruningAI(gameParameters.getAi2MaxDepth(), Constants.BLACK);
			}
		} else {
			ai2 = new RandomChoiceAI(Constants.BLACK);
		}

		while (!isGameOver) {
			System.out.println(turnTextPane.getText());
			aiVsAiMove(ai1);

			if (!isGameOver) {
				System.out.println(turnTextPane.getText());

				try {
					Thread.sleep(Constants.AI_MOVE_MILLISECONDS);
				} catch (InterruptedException ex) {
					ex.printStackTrace();
				}

				aiVsAiMove(ai2);
			}

			if (!isGameOver) {
				try {
					Thread.sleep(Constants.AI_MOVE_MILLISECONDS);
				} catch (InterruptedException ex) {
					ex.printStackTrace();
				}
			}
		}

		if (undoItem != null) {
			undoItem.setEnabled(true);
		}
	}

	private void aiVsAiMove(AI ai) {
		aiMove(ai);

		super.revalidate();
		super.paint(super.getGraphics());
	}

	private void hideHintPositions() {
		if (startingPosition != null && !startingPosition.equals("")) {
			int startingPositionRow = checkersBoard.getRowFromPosition(startingPosition);
			int startingPositionColumn = checkersBoard.getColumnFromPosition(startingPosition);

			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
					&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
				startingPositionRow = checkersBoard.getNumOfRows() - 1 - startingPositionRow;
				startingPositionColumn = checkersBoard.getNumOfColumns() - 1 - startingPositionColumn;
			}
			JButton startingButton = checkersButtons[startingPositionRow][startingPositionColumn];
			Color startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);

			GuiUtils.changeSquareColor(startingButton, startingButtonColor);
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
			Color buttonColor = getColorByRowCol(row, column);

			GuiUtils.changeSquareColor(button, buttonColor);
		}
	}

	private Color getColorByRowCol(int row, int column) {
		Color color;
		if ((column % 2 == 1 && row % 2 == 1) || (column % 2 == 0 && row % 2 == 0)) {
			color = gameParameters.getWhiteSquareColor();
		} else {
			color = gameParameters.getBlackSquareColor();
		}
		return color;
	}

	// It inserts the given checker to the given position on the board
	// (both the data structure and the GUI).
	private void placeCheckerToPosition(String position, Checker checker) {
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
	private void removeCheckerFromPosition(String position) {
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

	public void placeCheckersToCheckersBoard(String fenPosition) {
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

	public static void main(String[] args) {
		ButtonsGui buttonsGui = new ButtonsGui();
		buttonsGui.startNewGame();
	}

}
