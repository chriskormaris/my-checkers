package com.chriskormaris.mycheckers.gui.drag_and_drop;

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
import com.chriskormaris.mycheckers.gui.buttons.ButtonsGui;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.enumeration.GuiType;
import com.chriskormaris.mycheckers.gui.settings.SettingsWindow;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.GuiUtils;
import com.chriskormaris.mycheckers.gui.util.ResourceLoader;
import com.chriskormaris.mycheckers.gui.util.SoundUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import static javax.swing.JOptionPane.QUESTION_MESSAGE;

/**
 * Example showing the use of a JLayeredPane to implement dragging an object
 * across a JPanel containing other objects.
 * <p>
 * Basic idea: Create a JLayeredPane as a container, then put the JPanel containing
 * the application's components or whatever in the JLayeredPane.DEFAULT_LAYER layer of that layered pane.
 * The code is going to drag a JComponent object by calling JComponent.setPosition(x, y)
 * on the component. When a mouse is clicked on the panel to start the dragging, put the
 * component on the drag layer of the layered pane; as it is dragged, continue to call
 * setPosition to move it. When the mouse is released, use the x.y position of the release
 * to decide what to do with it next.
 */
public class DragAndDropGui extends JFrame implements MouseListener, MouseMotionListener {


	public GameParameters gameParameters;
	public GameParameters newGameParameters;

	int width;
	int height;

	// The size of each square on the checkersPanel is almost: 125 x 120
	int squareWidth;
	int squareHeight;

	JTextPane turnTextPane;

	// This stack of "String" objects is used to handle the "undo" and "redo" functionality.
	Stack<String> nextHalfMoveFenPositions;

	// The length of this array is 12 (or 8) elements.
	// The first 12 (or 8) elements represent White captured checkers and are capital chars.
	// The last 12 (or 8) elements represent Black captured checkers and are lowercase chars.
	// The elements could also be '-', which is a placeholder for future captured checkers.
	char[] capturedCheckers;

	// These stacks of "char" arrays are used to handle the "undo" and "redo" functionality.
	Stack<char[]> undoCapturedCheckers;
	Stack<char[]> redoCapturedCheckers;

	// The position (0, 0) of the "checkersBoard.getGameBoard()" is the upper left square
	// of the JPanel "checkersPanel".
	// The position (checkersBoard.getNumOfRows() - 1, 0) of the "checkersBoard.getGameBoard()" is the lower left square
	// of the JPanel "checkersPanel".
	CheckersBoard checkersBoard;

	// This variable is used for the implementation of "Human vs AI".
	AI ai;

	JPanel guiPanel;

	JToolBar tools;
	JPanel capturedCheckersPanel;

	// 2 * checkersBoard.getNumOfCheckers() captured checkers at maximum,
	// plus 1 label for displaying the score.
	JLabel[] capturedCheckersImages;

	int score;

	int whiteCapturedCheckersCounter;
	int blackCapturedCheckersCounter;

	JLayeredPane layeredPane;
	JPanel checkersPanel;

	JLabel pieceLabel;

	int xAdjustment;
	int yAdjustment;

	String startingPosition;
	String endingPosition;

	boolean mouseIsPressed;

	Set<String> hintPositions;

	boolean checkersPanelEnabled;
	boolean isGameOver;

	Map<String, Set<String>> nextAndCapturePositions;

	String savedFenPosition;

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

	public DragAndDropGui() {
		this(GuiConstants.TITLE);
	}

	public DragAndDropGui(String title) {
		super(title);

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		height = (int) screenSize.getHeight() - 120;
		width = height + 60;

		guiPanel = new JPanel();
		turnTextPane = new JTextPane();

		gameParameters = new GameParameters();
		gameParameters.setGuiType(GuiType.DRAG_AND_DROP);
		gameParameters.setNumOfRowsAndColumns(Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS);
		newGameParameters = new GameParameters(gameParameters);

		nextHalfMoveFenPositions = new Stack<>();

		checkersBoard = new CheckersBoard();

		initializeCapturedCheckers();

		undoCapturedCheckers = new Stack<>();
		redoCapturedCheckers = new Stack<>();

		tools = new JToolBar();

		startingPosition = "";
		endingPosition = "";

		hintPositions = new HashSet<>();
		checkersPanelEnabled = true;

		initializeGUI();

		BufferedImage icon;
		try {
			icon = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
			super.setIconImage(icon);
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		super.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		super.pack();
		super.setLocationRelativeTo(null);
		super.setVisible(true);
		super.setResizable(false);

		int cornerPosition = getSquareIndex(checkersBoard.getNumOfRows(), checkersBoard.getNumOfColumns());
		JPanel piecePanel = (JPanel) checkersPanel.getComponent(cornerPosition);

		squareHeight = (int) piecePanel.getLocation().getY() / checkersBoard.getNumOfRows();
		squareWidth = (int) piecePanel.getLocation().getX() / checkersBoard.getNumOfColumns();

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
			exportFenPositionItem.setEnabled(true);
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
					"Please insert the starting \"FEN\" position in the text field below:"
							+ "                      ",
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
			String exportedFenPositionFilename = (String) JOptionPane.showInputDialog(
					this,
					"Please type the name of the export file:",
					"Export FEN position",
					QUESTION_MESSAGE,
					null,
					null,
					"exported_FEN_position.txt"
			);

			if (exportedFenPositionFilename != null) {
				try (BufferedWriter bw = new BufferedWriter(new FileWriter(exportedFenPositionFilename))) {
					String fenPosition = FenUtils.getFenPositionFromCheckersBoard(checkersBoard);
					bw.write(fenPosition + "\n");
				} catch (IOException ex) {
					ex.printStackTrace();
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

		howToPlayItem.addActionListener(
				e -> JOptionPane.showMessageDialog(
						this,
						GuiConstants.RULES,
						"How to Play",
						JOptionPane.INFORMATION_MESSAGE
				)
		);

		aboutItem.addActionListener(e -> {
			JLabel label = new JLabel(
					"<html>A traditional Checkers game implementation using Minimax AI,<br>"
							+ "with Alpha-Beta Pruning.<br>"
							+ "&copy; Created by: Christos Kormaris, Athens 2021<br>"
							+ "Version " + GuiConstants.VERSION + "</html>"
			);

			try {
				BufferedImage img = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));

				Image dImg = img.getScaledInstance(
						GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
						GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
						Image.SCALE_SMOOTH
				);
				ImageIcon imageIcon = new ImageIcon(dImg);

				JOptionPane.showMessageDialog(this, label, "About", JOptionPane.PLAIN_MESSAGE, imageIcon);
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
		guiPanel.setLayout(new BoxLayout(guiPanel, BoxLayout.Y_AXIS));

		initializeTurnTextPaneBar();
		setTurnMessage();

		initializeCheckersPanel();

		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();

		setScoreMessage();
	}

	private void initializeCheckersPanel() {
		// Use a Layered Pane for this application

		layeredPane = new JLayeredPane();
		layeredPane.setPreferredSize(new Dimension(width, height));
		layeredPane.addMouseListener(this);
		layeredPane.addMouseMotionListener(this);

		//  Add a checkers board to the Layered Pane on the DEFAULT layer
		checkersPanel = new JPanel();
		checkersPanel.setLayout(new GridLayout(checkersBoard.getNumOfRows() + 2, checkersBoard.getNumOfColumns() + 2));
		checkersPanel.setPreferredSize(new Dimension(width, height));
		checkersPanel.setBounds(0, 0, width, height);
		checkersPanel.setFocusable(false);

		layeredPane.add(checkersPanel, JLayeredPane.DEFAULT_LAYER);
		layeredPane.setFocusable(false);


		// fill the checkers panel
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

		// Build the Checkers Board squares
		// We use a 8x8 grid, and put a JPanel with BorderLayout on each square.
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns() + 1; j++) {
				JPanel square = new JPanel(new BorderLayout());
				square.setBackground((i + j) % 2 == 0
						? gameParameters.getWhiteSquareColor()
						: gameParameters.getBlackSquareColor());
				square.setFocusable(false);

				if (j == 0 || j == checkersBoard.getNumOfColumns()) {
					int rankNumber = checkersBoard.getNumOfRows() - i;
					if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
							&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
						rankNumber = i + 1;
					}
					checkersPanel.add(new JLabel(String.valueOf(rankNumber), SwingConstants.CENTER));
				} else {
					checkersPanel.add(square);
				}
				if (j == 0) {
					checkersPanel.add(square);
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

		guiPanel.add(layeredPane, BorderLayout.CENTER);
		super.getContentPane().add(guiPanel);
	}

	private void initializeTurnTextPaneBar() {
		if (tools != null) {
			guiPanel.remove(tools);
		}

		tools = new JToolBar();
		tools.setFloatable(false);

		turnTextPane.setEditable(false);
		turnTextPane.setFocusable(false);
		centerTextPaneAndMakeBold();

		tools.add(turnTextPane);

		guiPanel.add(tools, BorderLayout.NORTH);
	}

	private void centerTextPaneAndMakeBold() {
		// Center textPane
		StyledDocument style = turnTextPane.getStyledDocument();
		SimpleAttributeSet align = new SimpleAttributeSet();
		StyleConstants.setAlignment(align, StyleConstants.ALIGN_CENTER);
		style.setParagraphAttributes(0, style.getLength(), align, false);

		// Make textPane bold
		MutableAttributeSet attrs = turnTextPane.getInputAttributes();
		StyleConstants.setBold(attrs, true);
		turnTextPane.getStyledDocument().setCharacterAttributes(0, style.getLength(), attrs, false);
	}

	private void exportToGif() {
		String gifName = JOptionPane.showInputDialog(
				this,
				"Please type the exported \".gif\" file name:",
				"checkers_board.gif"
		);

		if (gifName != null) {
			BufferedImage bufferedImage = new BufferedImage(
					checkersPanel.getSize().width,
					checkersPanel.getSize().height,
					BufferedImage.TYPE_INT_ARGB
			);
			Graphics graphics = bufferedImage.createGraphics();
			checkersPanel.paint(graphics);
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

	private void undo() {
		if (mouseIsPressed) return;
		if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
				&& !checkersBoard.getPreviousHalfMoveFenPositions().isEmpty()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& checkersBoard.getPreviousHalfMoveFenPositions().size() >= 2) {
			System.out.println("Undo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				if (!checkersPanelEnabled) {
					checkersPanelEnabled = true;
				}

				mouseIsPressed = false;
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
			redrawCheckersPanel();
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
	private void redo() {
		if (mouseIsPressed) return;
		if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI && !nextHalfMoveFenPositions.isEmpty()
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_AI && nextHalfMoveFenPositions.size() >= 2) {
			System.out.println("Redo is pressed!");

			if (gameParameters.getGameMode() != GameMode.AI_VS_AI) {
				mouseIsPressed = false;
			}

			checkersBoard.getPreviousHalfMoveFenPositions().push(FenUtils.getFenPositionFromCheckersBoard(checkersBoard));
			undoCapturedCheckers.push(capturedCheckers.clone());
			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
				checkersBoard.getPreviousHalfMoveFenPositions().push(nextHalfMoveFenPositions.pop());
				undoCapturedCheckers.push(redoCapturedCheckers.pop());
			}
			Stack<String> previousHalfMoveFenPositions = checkersBoard.getPreviousHalfMoveFenPositions();

			placeCheckersToCheckersBoard(nextHalfMoveFenPositions.pop());
			redrawCheckersPanel();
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

			if (undoItem != null) {
				undoItem.setEnabled(true);
			}

			checkForGameOver();
		}
	}

	private void resetCapturedCheckersPanel() {
		initializeCapturedCheckersPanel();
		initializeCapturedCheckersImages();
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


	private void resetScore() {
		score = 0;
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				String position = checkersBoard.getPositionByRowCol(i, j);
				Checker checker = checkersBoard.getCheckerFromPosition(position);

				if (checker.getAllegiance() == Allegiance.WHITE) {
					score += Utilities.getCheckerValue(checker);
				} else if (checker.getAllegiance() == Allegiance.BLACK) {
					score -= Utilities.getCheckerValue(checker);
				}
			}
		}
	}


	private void initializeCapturedCheckersPanel() {
		if (capturedCheckersPanel != null) {
			guiPanel.remove(capturedCheckersPanel);
		}
		capturedCheckersPanel = new JPanel();
		guiPanel.add(capturedCheckersPanel, BorderLayout.SOUTH);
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

	private void incrementCapturedCheckersCounter(Allegiance allegiance) {
		if (allegiance == Allegiance.WHITE) {
			whiteCapturedCheckersCounter++;
		} else if (allegiance == Allegiance.BLACK) {
			blackCapturedCheckersCounter++;
		}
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

	private void initializeCapturedCheckers() {
		capturedCheckers = new char[2 * checkersBoard.getNumOfCheckers()];
		for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers(); i++) {
			capturedCheckers[i] = '-';
		}
	}

	public void startNewGame() {
		if (newGameParameters.getGuiType() == GuiType.DRAG_AND_DROP) {
			startNewGame(Constants.DEFAULT_STARTING_FEN_POSITION);
		} else if (newGameParameters.getGuiType() == GuiType.BUTTONS) {
			super.dispose();
			ButtonsGui buttonsGui = new ButtonsGui();
			buttonsGui.newGameParameters = newGameParameters;
			buttonsGui.startNewGame();
		}
	}

	public void startNewGame(String fenPosition) {
		System.out.println("Starting new game!");

		gameParameters = new GameParameters(newGameParameters);

		if (undoItem != null) {
			undoItem.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
		}

		guiPanel.removeAll();

		restoreDefaultValues(fenPosition);

		initializeGUI();

		guiPanel.revalidate();
		guiPanel.repaint();
		super.paint(getGraphics());
		super.repaint();

		redrawCheckersPanel();
		revalidate();

		initializeAI();

		setTurnMessage();

		System.out.println();
		System.out.println(checkersBoard);

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			aiMove(ai);
		} else if (gameParameters.getGameMode() == GameMode.AI_VS_AI) {
			playAiVsAi();
		}
	}

	public void aiMove(AI ai) {
		Move aiMove = ai.getNextMove(checkersBoard);
		System.out.println("aiMove: " + aiMove);

		makeDisplayMove(aiMove);

		checkForGameOver();
	}

	public void playAiVsAi() {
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
		super.paint(getGraphics());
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

	private void redrawCheckersPanel() {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				Checker checker = checkersBoard.getGameBoard()[i][j];
				String position = checkersBoard.getPositionByRowCol(i, j);
				removeCheckerFromPosition(position);
				placeCheckerToPosition(position, checker);
			}
		}
	}

	// Restores all the default values.
	private void restoreDefaultValues(String fenPosition) {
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

		mouseIsPressed = false;

		hintPositions = new HashSet<>();

		if (undoItem != null) {
			undoItem.setEnabled(false);
		}
		if (redoItem != null) {
			redoItem.setEnabled(false);
		}
		if (exportFenPositionItem != null) {
			exportFenPositionItem.setEnabled(true);
		}
		if (saveCheckpointItem != null) {
			saveCheckpointItem.setEnabled(true);
		}

		checkersPanelEnabled = true;
		isGameOver = false;

		setTurnMessage();
	}

	public void addChecker(ImageIcon checker, int row, int column) {
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}

		int squareIndex = getSquareIndex(row, column);
		squareIndex += 11;  // skip the first row (10 JLabels) + 1 column

		try {
			JPanel piecePanel = (JPanel) checkersPanel.getComponent(squareIndex);
			JLabel pieceLabel = new JLabel(checker);
			piecePanel.add(pieceLabel);

			piecePanel.setBackground((row + column) % 2 == 0
					? gameParameters.getWhiteSquareColor()
					: gameParameters.getBlackSquareColor());
		} catch (ClassCastException ignored) {
		}
	}

	public void placeCheckersToCheckersBoard() {
		placeCheckersToCheckersBoard(Constants.DEFAULT_STARTING_FEN_POSITION);
	}

	public void placeCheckersToCheckersBoard(String fenPosition) {
		checkersBoard = FenUtils.getCheckersBoardFromFenPosition(fenPosition);

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 8; j++) {
				String piecePosition = checkersBoard.getPositionByRowCol(i, j);
				placeCheckerToPosition(piecePosition, checkersBoard.getGameBoard()[i][j]);
			}
		}
	}

	// It inserts the given checker to the given position on the board
	// (both the data structure and the GUI).
	private void placeCheckerToPosition(String position, Checker checker) {
		int column = checkersBoard.getColumnFromPosition(position);
		int row = checkersBoard.getRowFromPosition(position);
		checkersBoard.getGameBoard()[row][column] = checker;

		String imagePath = GuiUtils.getImagePath(checker);
		ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(imagePath, GuiConstants.CHECKER_SQUARE_PIXEL_SIZE);
		addChecker(checkerImage, row, column);
	}

	private int getSquareIndex(int row, int column) {
		return row * (checkersBoard.getNumOfRows() + 2) + column;
	}

	private int getSquareRow(MouseEvent event) {
		return event.getY() / squareHeight;
	}

	private int getSquareColumn(MouseEvent event) {
		return event.getX() / squareWidth;
	}

	// It removes the given checker from the board (both the data structure and the JFrame).
	private void removeCheckerFromPosition(String position) {
		int row = checkersBoard.getRowFromPosition(position);
		int column = checkersBoard.getColumnFromPosition(position);

		checkersBoard.getGameBoard()[row][column] = new EmptySquare();

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			row = checkersBoard.getNumOfRows() - 1 - row;
			column = checkersBoard.getNumOfColumns() - 1 - column;
		}

		int threshold = 4;
		Component component = checkersPanel.findComponentAt(
				(squareWidth + threshold) * (column + 1),
				(squareHeight + threshold) * (row + 1)
		);

		try {
			pieceLabel = (JLabel) component;
			pieceLabel.setVisible(false);
			layeredPane.remove(pieceLabel);
		} catch (ClassCastException ignored) {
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

			for (String position : checkersBoard.getPositionsToRemove()) {
				removeCheckerFromPosition(position);
			}
			for (String position : checkersBoard.getCheckersToPlace().keySet()) {
				removeCheckerFromPosition(position);
				Checker checkerToPlace = checkersBoard.getCheckersToPlace().get(position);
				placeCheckerToPosition(position, checkerToPlace);
			}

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

		// Add captured checkers to "capturedCheckersPanel".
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
			removeCheckerFromPosition(position);
		}
		for (String position : checkersBoard.getCheckersToPlace().keySet()) {
			removeCheckerFromPosition(position);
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

	public boolean checkForGameOver() {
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
		String turnMessage = "Turn: "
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

			checkersPanelEnabled = false;
		}
	}

	private void hideHintPositions() {
		int startingPositionRow = checkersBoard.getRowFromPosition(startingPosition);
		int startingPositionColumn = checkersBoard.getColumnFromPosition(startingPosition);

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			startingPositionRow = checkersBoard.getNumOfRows() - 1 - startingPositionRow;
			startingPositionColumn = checkersBoard.getNumOfColumns() - 1 - startingPositionColumn;
		}

		startingPositionRow += 1;
		startingPositionColumn += 1;

		int startingIndex = getSquareIndex(startingPositionRow, startingPositionColumn);
		Component startingComponent = checkersPanel.getComponent(startingIndex);
		startingComponent.setBackground((startingPositionRow + startingPositionColumn) % 2 == 0
				? gameParameters.getWhiteSquareColor()
				: gameParameters.getBlackSquareColor());

		for (String hintPosition : hintPositions) {
			int hintPositionRow = checkersBoard.getRowFromPosition(hintPosition);
			int hintPositionColumn = checkersBoard.getColumnFromPosition(hintPosition);

			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
					&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
				hintPositionRow = checkersBoard.getNumOfRows() - 1 - hintPositionRow;
				hintPositionColumn = checkersBoard.getNumOfColumns() - 1 - hintPositionColumn;
			}

			int hintPositionIndex = getSquareIndex(hintPositionRow + 1, hintPositionColumn + 1);
			Component hintPositionComponent = checkersPanel.getComponent(hintPositionIndex);
			hintPositionComponent.setBackground((hintPositionRow + hintPositionColumn) % 2 == 0
					? gameParameters.getWhiteSquareColor()
					: gameParameters.getBlackSquareColor());
		}
	}

	// Add the selected checker to the dragging layer, so it can be moved.
	@Override
	public void mousePressed(MouseEvent event) {
		if (mouseIsPressed || !checkersPanelEnabled) return;

		// get the component where the user pressed; iff that's not a panel,
		// we'll put it on the dragging layer.
		Component component = checkersPanel.findComponentAt(event.getX(), event.getY());
		try {
			pieceLabel = (JLabel) component;
		} catch (ClassCastException ex) {
			return;
		}

		int row = getSquareRow(event);
		int column = getSquareColumn(event);

		// If the rank and file JLabels are pressed, then return.
		if (row == 0 || row == checkersBoard.getNumOfRows() + 1
				|| column == 0 || column == checkersBoard.getNumOfColumns() + 1) {
			return;
		}

		int startingRow = row;
		int startingColumn = column;
		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			startingRow = (checkersBoard.getNumOfRows() + 2) - 1 - row;
			startingColumn = (checkersBoard.getNumOfColumns() + 2) - 1 - column;
		}

		startingPosition = checkersBoard.getPositionByRowCol(startingRow - 1, startingColumn - 1);
		Checker checker = checkersBoard.getCheckerFromPosition(startingPosition);

		if (checker instanceof EmptySquare) return;

		mouseIsPressed = true;

		boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(checker.getAllegiance());
		nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(startingPosition);
		if (captureMoveExists) {
			checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
		}

		hintPositions = nextAndCapturePositions.keySet();

		if (checker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
				&& (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN)
				|| checker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays()
				&& (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN)) {

			int startingIndex = getSquareIndex(row, column);
			Component startingComponent = checkersPanel.getComponent(startingIndex);
			startingComponent.setBackground(Color.CYAN);

			// Display the hint positions.
			for (String hintPosition : hintPositions) {
				int hintPositionRow = checkersBoard.getRowFromPosition(hintPosition);
				int hintPositionColumn = checkersBoard.getColumnFromPosition(hintPosition);

				if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
						&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
					hintPositionRow = checkersBoard.getNumOfRows() - 1 - hintPositionRow;
					hintPositionColumn = checkersBoard.getNumOfColumns() - 1 - hintPositionColumn;
				}

				int hintPositionIndex = getSquareIndex(hintPositionRow + 1, hintPositionColumn + 1);
				Component hintPositionComponent = checkersPanel.getComponent(hintPositionIndex);
				Checker hintPositionChecker = checkersBoard.getCheckerFromPosition(hintPosition);

				Set<String> capturePositions = nextAndCapturePositions.get(hintPosition);
				if (capturePositions.size() > 0) {
					hintPositionComponent.setBackground(Color.RED);
				} else if (hintPositionChecker instanceof EmptySquare) {
					hintPositionComponent.setBackground(Color.BLUE);
				}

				if (checker instanceof Piece &&
						(checker.getAllegiance() == Allegiance.WHITE && hintPositionRow == 0
								|| checker.getAllegiance() == Allegiance.BLACK
								&& hintPositionRow == checkersBoard.getNumOfRows() - 1)) {
					hintPositionComponent.setBackground(Color.GREEN);
				}
			}
		}

		// Get the location of the panel containing the image panel, i.e.,
		// the square's panel. we adjust the location to which we move the
		// piece by this amount so the piece doesn't 'snap to' the cursor location.
		// Point parentLocation = component.getParent().getLocation();

		Point componentLocation = component.getLocation();
		xAdjustment = componentLocation.x - GuiConstants.CHECKER_SQUARE_PIXEL_SIZE * 2 / 3;
		yAdjustment = componentLocation.y - GuiConstants.CHECKER_SQUARE_PIXEL_SIZE * 2 / 3;
		pieceLabel.setLocation(event.getX() + xAdjustment, event.getY() + yAdjustment);

		// Evidently, this removes it from the default layer also.
		layeredPane.add(pieceLabel, JLayeredPane.DRAG_LAYER);
		layeredPane.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	}

	//  Move the checker around.
	@Override
	public void mouseDragged(MouseEvent event) {
		removeKeyListener(undoRedoKeyListener);
		if (!mouseIsPressed || pieceLabel == null || startingPosition.equals("")) return;

		// The drag location should be within the bounds of the Checkers board.

		int x = event.getX() + xAdjustment;
		int xMax = layeredPane.getWidth() - pieceLabel.getWidth();
		x = Math.min(x, xMax);
		x = Math.max(x, 0);

		int y = event.getY() + yAdjustment;
		int yMax = layeredPane.getHeight() - pieceLabel.getHeight();
		y = Math.min(y, yMax);
		y = Math.max(y, 0);

		// Evidently this works for whatever layer contains the piece.
		// Also, the layout manager of its new home is evidently not the same as lower layers.
		pieceLabel.setLocation(x, y);
	}

	//  Drop the checker back onto the Checkers board.
	@Override
	public void mouseReleased(MouseEvent event) {
		layeredPane.setCursor(null);

		addKeyListener(undoRedoKeyListener);

		if (!mouseIsPressed || pieceLabel == null || startingPosition.equals("")) return;

		mouseIsPressed = false;

		int row = getSquareRow(event);
		int column = getSquareColumn(event);

		if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
				&& gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
			row = (checkersBoard.getNumOfRows() + 2) - 1 - row;
			column = (checkersBoard.getNumOfColumns() + 2) - 1 - column;
		}

		endingPosition = checkersBoard.getPositionByRowCol(row - 1, column - 1);

		// Make sure the checker is no longer painted on the layered pane.
		pieceLabel.setVisible(false);
		layeredPane.remove(pieceLabel);

		// The drop location should be within the bounds of the Checkers board.
		int xMax = layeredPane.getWidth() - pieceLabel.getWidth();
		int x = Math.min(event.getX(), xMax);
		x = Math.max(x, 0);

		int yMax = layeredPane.getHeight() - pieceLabel.getHeight();
		int y = Math.min(event.getY(), yMax);
		y = Math.max(y, 0);

		int rowStart = checkersBoard.getRowFromPosition(startingPosition);
		int columnStart = checkersBoard.getColumnFromPosition(startingPosition);
		Checker startingChecker = checkersBoard.getGameBoard()[rowStart][columnStart];

		hideHintPositions();

		if ((startingChecker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
				&& (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN)
				|| startingChecker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays()
				&& (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
				|| gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN))
				&& hintPositions.contains(endingPosition)) {
			Component component = checkersPanel.findComponentAt(x, y);
			Container parent;
			if (component instanceof JLabel) {
				// If there's a piece on the square already; remove it from the panel.
				parent = component.getParent();
				parent.remove(0);
			} else {
				parent = (Container) component;
			}
			Set<String> capturePositions = nextAndCapturePositions.get(endingPosition);

			Move move = new Move(startingPosition, endingPosition, capturePositions);
			makeDisplayMove(move);

			if (checkForGameOver()) return;

			if (gameParameters.isEnableSounds()) {
				SoundUtils.playMoveSound();
			}

			hintPositions.clear();

			parent.validate();

			if (undoItem != null) {
				undoItem.setEnabled(true);
			}
			if (redoItem != null) {
				redoItem.setEnabled(false);
			}

			if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
				aiMove(ai);
			}
		} else {
			placeCheckerToPosition(startingPosition, startingChecker);
		}

		startingPosition = "";
		pieceLabel = null;
	}

	@Override
	public void mouseClicked(MouseEvent event) {
	}

	@Override
	public void mouseMoved(MouseEvent event) {
	}

	@Override
	public void mouseEntered(MouseEvent event) {
	}

	@Override
	public void mouseExited(MouseEvent event) {
	}

	public static void main(String[] args) {
		DragAndDropGui dragAndDropGui = new DragAndDropGui();
		dragAndDropGui.startNewGame();
	}

}
