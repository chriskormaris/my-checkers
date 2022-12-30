package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.ai.AI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAlphaBetaPruningAI;
import com.chriskormaris.mycheckers.api.ai.RandomChoiceAI;
import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptyTile;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.checker_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.enumeration.GameResult;
import com.chriskormaris.mycheckers.api.exception.InvalidPositionFormatException;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.PositionUtils;
import com.chriskormaris.mycheckers.api.util.Utilities;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.ResourceLoader;
import com.chriskormaris.mycheckers.gui.util.SoundUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.border.LineBorder;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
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

import static com.chriskormaris.mycheckers.gui.util.GuiConstants.FIRST_TURN_TEXT;
import static com.chriskormaris.mycheckers.gui.util.GuiConstants.TITLE;
import static com.chriskormaris.mycheckers.gui.util.GuiConstants.ZERO_SCORE_TEXT;
import static com.chriskormaris.mycheckers.gui.util.SoundUtils.CHECKER_MOVE_SOUND;
import static com.chriskormaris.mycheckers.gui.util.SoundUtils.WIN_SOUND;
import static javax.swing.JOptionPane.PLAIN_MESSAGE;
import static javax.swing.JOptionPane.QUESTION_MESSAGE;


public class CheckersGUI {

    private static final int HEIGHT = GuiConstants.DEFAULT_HEIGHT;
    private static final int WIDTH = GuiConstants.DEFAULT_WIDTH;

    public static GameParameters gameParameters = new GameParameters();
    public static GameParameters newGameParameters = new GameParameters(gameParameters);

    public static int NUM_OF_ROWS = Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS;
    public static int NUM_OF_COLUMNS = Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS;

    public static JFrame frame;
    public static JPanel gui = new JPanel();

    public static JToolBar tools = new JToolBar();

    public static JPanel checkerBoardPanel;
    public static JPanel capturedCheckersPanel;

    public static JTextPane turnTextPane = new JTextPane();

    // The position (0, 0) of the checkerBoardSquares,
    // corresponds to the position (0, 0) of the CheckerBoard's gameBoard.
    public static JButton[][] checkerBoardSquares;

    // 30 captured checkers at maximum, plus 1 label for displaying the score = 31 labels size.
    public static JLabel[] capturedCheckersImages;

    // The position (0, 0) of the "checkerBoard.getGameBoard()" is the lower left button
    // of the JButton array "checkerBoardSquares".
    // The position (NUM_OF_ROWS-1, 0) of the "checkerBoard.getGameBoard()" is the upper left button
    // of the JButton array "checkerBoardSquares".
    public static CheckerBoard checkerBoard = new CheckerBoard();

    public static String savedStartingPosition;
    public static String startingPosition = "";
    public static String endingPosition = "";

    // These stacks of Positions String objects are used to handle the "undo" and "redo" functionality.
    public static Stack<String> undoCheckerPositions = new Stack<>();
    public static Stack<String> redoCheckerPositions = new Stack<>();

    // These stacks of "JLabel" arrays are used to handle the "undo" and "redo" functionality.
    public static Stack<JLabel[]> undoCapturedCheckersImages = new Stack<>();
    public static Stack<JLabel[]> redoCapturedCheckersImages = new Stack<>();
    public static boolean startingButtonIsClicked = false;
    public static Set<String> hintPositions = new HashSet<>();
    public static boolean buttonsEnabled = true;

    // This variable is used for the implementation of "Human Vs AI".
    public static AI ai;

    // This variable is used for the implementation of "AI Vs AI".
    public static boolean isGameOver;

    public static JLabel[] aiVsAiNewCapturedCheckersImages;

    // These stack of Position String objects are used to check for a threefold repetition of a checker board position.
    public static Stack<String> halfMoveCheckerPositions = new Stack<>();
    public static Stack<String> redoHalfMoveCheckerPositions = new Stack<>();

    // Does not do anything at the moment.
    public static GameResult gameResult;

    private static JMenuBar menuBar;
    private static JMenu fileMenu;
    private static JMenuItem newGameItem;
    private static JMenuItem undoItem;
    private static JMenuItem redoItem;
    private static JMenuItem exportToGifItem;
    private static JMenuItem settingsItem;
    private static JMenuItem importPositionItem;
    private static JMenuItem exportPositionItem;
    private static JMenuItem saveCheckpointItem;
    private static JMenuItem loadCheckpointItem;
    private static JMenuItem exitItem;
    private static JMenu helpMenu;
    private static JMenuItem howToPlayItem;
    private static JMenuItem aboutItem;
    private static Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();

    // public static int whiteMinimaxAiMoveElapsedSecs;
    // public static int blackMinimaxAiMoveElapsedSecs;

    // public static double whiteMinimaxAiMoveAverageSecs;
    // public static double blackMinimaxAiMoveAverageSecs;


    public CheckersGUI(String title) {
        // Change JDialog style.
        // JDialog.setDefaultLookAndFeelDecorated(true);

        configureGuiStyle();

        initializeGui();

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
            if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
                if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
                    ai = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.BLACK);
                } else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    ai = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
                }
            } else if (gameParameters.getAi1Type() == AiType.RANDOM_AI) {
                if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
	                ai = new RandomChoiceAI(Constants.BLACK);
                } else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
	                ai = new RandomChoiceAI(Constants.WHITE);
                }
            }
        }

        frame = new JFrame(title);
        frame.add(gui);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationByPlatform(true);

        // ensures the frame is the minimum size it needs to be
        // in order display the components within it
        frame.pack();

        frame.setSize(new Dimension(WIDTH, HEIGHT));

        // ensures the minimum size is enforced.
        frame.setMinimumSize(frame.getSize());

        frame.setLocation((int) (GuiConstants.SCREEN_SIZE.getWidth() - frame.getWidth()) / 2, 5);

        frame.setResizable(false);
        // frame.setFocusable(true);

        BufferedImage icon;
        try {
            icon = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
            frame.setIconImage(icon);
        } catch (IOException e1) {
            e1.printStackTrace();
        }

        menuBar = new JMenuBar();
        fileMenu = new JMenu("File");
        newGameItem = new JMenuItem("New Game");
        undoItem = new JMenuItem("Undo");
        redoItem = new JMenuItem("Redo");
        exportToGifItem = new JMenuItem("Export to .gif");
        settingsItem = new JMenuItem("Settings");
        importPositionItem = new JMenuItem("Import Position");
        exportPositionItem = new JMenuItem("Export Position to file");
        saveCheckpointItem = new JMenuItem("Save Checkpoint");
        loadCheckpointItem = new JMenuItem("Load Checkpoint");
        exitItem = new JMenuItem("Exit");

        helpMenu = new JMenu("Help");
        howToPlayItem = new JMenuItem("How to Play");
        aboutItem = new JMenuItem("About");

        undoItem.setEnabled(false);
        redoItem.setEnabled(false);

        loadCheckpointItem.setEnabled(false);

        newGameItem.addActionListener(e -> startNewGame());

        undoItem.addActionListener(e -> {
            undoLastMove();
            saveCheckpointItem.setEnabled(true);
        });

        redoItem.addActionListener(e -> redoNextMove());

        exportToGifItem.addActionListener(e -> exportToGif());

        settingsItem.addActionListener(e -> {
            SettingsWindow settings = new SettingsWindow(frame);
            settings.setVisible(true);
        });

        importPositionItem.addActionListener(e -> {
            String position = (String) JOptionPane.showInputDialog(frame,
                    "Please input the position in the text field below:" +
                            "                                                     ",
                    "Import Position",
                    QUESTION_MESSAGE, null, null,
                    Constants.DEFAULT_STARTING_POSITION);

            if (position != null) {
                // gameParameters.numOfRows = Constants.DEFAULT_NUM_OF_ROWS;
                startNewGame();
                placeCheckersToCheckerBoard(position);
            }
        });

        exportPositionItem.addActionListener(e -> {
            String exportedPositionFilename = (String) JOptionPane.showInputDialog(
                    frame,
                    "Please type the name of the export file:",
                    "Export Position",
                    QUESTION_MESSAGE,
                    null,
                    null,
                    "exported_position.txt"
            );

            if (exportedPositionFilename != null) {
                String position = PositionUtils.getPositionFromCheckerBoard(checkerBoard);

                BufferedWriter bw = null;
                try {
                    bw = new BufferedWriter(new FileWriter(exportedPositionFilename));
                    bw.write(position + "\n");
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
            if (!checkerBoard.isTerminalState()) {
                savedStartingPosition = PositionUtils.getPositionFromCheckerBoard(checkerBoard);
                loadCheckpointItem.setEnabled(true);
            }
        });

        loadCheckpointItem.addActionListener(e -> {
            if (savedStartingPosition != null) {
                startNewGame();
                placeCheckersToCheckerBoard(savedStartingPosition);
            }
        });

        exitItem.addActionListener(e -> System.exit(0));

        howToPlayItem.addActionListener(e -> JOptionPane.showMessageDialog(frame, GuiConstants.RULES, "How to Play",
                JOptionPane.INFORMATION_MESSAGE));

        aboutItem.addActionListener(e -> {
            JLabel label = new JLabel("<html>A traditional checkers game implementation using Minimax AI,<br>"
                    + "with Alpha-Beta Pruning.<br>© Created by: Christos Kormaris, Athens 2021<br>"
                    + "Version " + GuiConstants.VERSION + "</html>");

            BufferedImage img = null;
            try {
                img = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            Image dImg = img.getScaledInstance(GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
                    GuiConstants.CHECKER_SQUARE_PIXEL_SIZE, Image.SCALE_SMOOTH);
            ImageIcon icon1 = new ImageIcon(dImg);

            JOptionPane.showMessageDialog(frame, label, "About", PLAIN_MESSAGE, icon1);
        });

        fileMenu.add(newGameItem);
        fileMenu.add(undoItem);
        fileMenu.add(redoItem);
        fileMenu.add(exportToGifItem);
        fileMenu.add(settingsItem);
        fileMenu.add(importPositionItem);
        fileMenu.add(exportPositionItem);
        fileMenu.add(saveCheckpointItem);
        fileMenu.add(loadCheckpointItem);
        fileMenu.add(exitItem);

        helpMenu.add(howToPlayItem);
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        frame.setJMenuBar(menuBar);

        frame.setVisible(true);
    }


    public static void configureGuiStyle() {
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            if (gameParameters.getGuiStyle() == GuiStyle.CROSS_PLATFORM_STYLE) {
                // Option 1
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } else if (gameParameters.getGuiStyle() == GuiStyle.NIMBUS_STYLE) {
                // Option 2
                for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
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


    public static void setTurnMessage() {
        if (checkerBoard.getHalfMoveNumber() == 1) {
            turnTextPane.setText(FIRST_TURN_TEXT);
        } else {
            String turnMessage = "Turn: " + (int) Math.ceil((float) checkerBoard.getHalfMoveNumber() / 2) + ". ";
            turnMessage += (checkerBoard.whitePlays()) ? "White plays." : "Black plays.";

            turnTextPane.setText(turnMessage);
        }
    }
	

	/*
	public static void updateMinimaxAiMoveElapsedSecs() {
		setTurnMessage();

		String turnMessage = turnTextPane.getText();

		if (checkerBoard.blackPlays() &&
				(gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
				|| gameParameters.getGameMode() == GameMode.AI_VS_AI
                        && gameParameters.getAiType() == AiType.MINIMAX_AI)) {
			blackMinimaxAiMoveElapsedSecs++;
			turnMessage += " Minimax AI has been thinking for: " + blackMinimaxAiMoveElapsedSecs + " secs";
	    	// System.out.println("blackMinimaxAiMoveElapsedSecs: " + blackMinimaxAiMoveElapsedSecs);
		} else if (checkerBoard.whitePlays() &&
				(gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
				|| gameParameters.getGameMode() == GameMode.AI_VS_AI
                        && gameParameters.getAiType() == AiType.MINIMAX_AI)) {
	    	whiteMinimaxAiMoveElapsedSecs++;
			turnMessage += " Minimax AI has been thinking for: " + whiteMinimaxAiMoveElapsedSecs + " secs";
	    	// System.out.println("whiteMinimaxAiMoveElapsedSecs: " + whiteMinimaxAiMoveElapsedSecs);
		}
		
		turnTextPane.setText(turnMessage);
	}
	*/


    public static void setScoreMessage() {
        if (checkerBoard.getScore() == 0) {
            capturedCheckersImages[15].setText(ZERO_SCORE_TEXT);
        } else if (checkerBoard.getScore() > 0) {
            capturedCheckersImages[15].setText("White: +" + checkerBoard.getScore());
        } else if (checkerBoard.getScore() < 0) {
            capturedCheckersImages[15].setText("Black: +" + (-checkerBoard.getScore()));
        }
    }


	/*
	private static Timer initializeMinimaxAiMoveTimer() {
		Timer timer = new Timer(true);
		
		timer.schedule(new TimerTask() {  
		    @Override  
		    public void run() {
		    	updateMinimaxAiMoveElapsedSecs();
				
				checkerBoardPanel.revalidate();
				checkerBoardPanel.repaint();
		    }
		}, 0, 1000);
		
		return timer;
	}
	*/


    private static void undoLastMove() {
        if (!undoCheckerPositions.isEmpty()) {
            System.out.println("Undo is pressed!");

            if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                    || gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN) {
                startingButtonIsClicked = false;
                hideHintPositions(hintPositions);

                int startingPositionRow = Utilities.getRowFromPosition(startingPosition, NUM_OF_ROWS);
                int startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);

                JButton startingButton;
                Color startingButtonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    startingButton = checkerBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkerBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                changeTileColor(startingButton, startingButtonColor);
            }

            redoCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

            // Push to the redoCapturedCheckersImages Stack.
            JLabel[] newCapturedCheckersImages = new JLabel[31];
            for (int i = 0; i <= 30; i++) {
                newCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
            }
            redoCapturedCheckersImages.push(newCapturedCheckersImages);

            checkerBoard = PositionUtils.getCheckerBoardFromPosition(undoCheckerPositions.pop());

            redoHalfMoveCheckerPositions.push(halfMoveCheckerPositions.pop());
            // System.out.println("size of halfMoveGameBoards: " + halfMoveGameBoards.size());

            // Display the "undo" captured checkers icons.
            initializeCapturedCheckersPanel();
            capturedCheckersImages = undoCapturedCheckersImages.pop();
            for (int i = 0; i < 31; i++) {
                capturedCheckersPanel.add(capturedCheckersImages[i]);
            }

            // This is true if any terminal state has occurred.
            // The terminal states are: "draw", & "win"
            if (!buttonsEnabled && gameParameters.getGameMode() != GameMode.AI_VS_AI) {
                enableCheckerBoardSquares();
            }

            // Display the "undo" checkers board.
            for (int i = 0; i < NUM_OF_ROWS; i++) {
                for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                    placeCheckerToPosition(
                            Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS),
                            checkerBoard.getGameBoard()[i][j]
                    );
                }
            }

            System.out.println();
            System.out.println(checkerBoard);

            setTurnMessage();
            setScoreMessage();

            if (undoCheckerPositions.isEmpty()) {
                undoItem.setEnabled(false);
            }

            if (redoItem != null)
                redoItem.setEnabled(true);
        }
    }


    // NOTE: We are not able to perform a redo,
    // if we are in a terminal state, because the game has ended.
    private static void redoNextMove() {
        if (!redoCheckerPositions.isEmpty()) {
            System.out.println("Redo is pressed!");

            if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                    || gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN) {
                startingButtonIsClicked = false;
                hideHintPositions(hintPositions);

                int startingPositionRow = Utilities.getRowFromPosition(startingPosition, NUM_OF_ROWS);
                int startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);

                JButton startingButton;
                Color startingButtonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    startingButton = checkerBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkerBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                changeTileColor(startingButton, startingButtonColor);
            }

            undoCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

            halfMoveCheckerPositions.push(redoHalfMoveCheckerPositions.pop());
            // System.out.println("size of halfMoveGameBoards: " + halfMoveGameBoards.size());

            // Push to the "undoCapturedCheckersImages" Stack.
            JLabel[] newCapturedCheckersImages = new JLabel[31];
            for (int i = 0; i <= 30; i++) {
                newCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
            }
            undoCapturedCheckersImages.push(newCapturedCheckersImages);

            // Display the "redo" captured checkers icons.
            initializeCapturedCheckersPanel();
            capturedCheckersImages = redoCapturedCheckersImages.pop();
            for (int i = 0; i < 31; i++) {
                capturedCheckersPanel.add(capturedCheckersImages[i]);
            }

            CheckerBoard redoCheckerBoard = PositionUtils.getCheckerBoardFromPosition(redoCheckerPositions.pop());

            if (redoCheckerPositions.isEmpty()) {
                redoItem.setEnabled(false);
            }

            // Display the "redo" checkers board.
            for (int i = 0; i < NUM_OF_ROWS; i++) {
                for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                    placeCheckerToPosition(
                            Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS),
                            redoCheckerBoard.getGameBoard()[i][j]
                    );
                }
            }

            System.out.println();
            System.out.println(checkerBoard);

            setTurnMessage();
            setScoreMessage();

            if (undoItem != null) {
                undoItem.setEnabled(true);
            }

            checkForGameOver();
        }
    }


    public static void exportToGif() {
        String gifName = JOptionPane.showInputDialog(
                frame,
                "Please type the exported \".gif\" file name:",
                "checkers_board.gif"
        );

        if (gifName != null) {
            BufferedImage bi = new BufferedImage(
                    gui.getSize().width,
                    gui.getSize().height,
                    BufferedImage.TYPE_INT_ARGB
            );
            Graphics g = bi.createGraphics();
            gui.paint(g);
            g.dispose();
            try {
                ImageIO.write(bi, "gif", new File(gifName));
                System.out.println("Exported .gif file!");
            } catch (Exception e) {
                System.err.println("Error exporting .gif file!");
                System.err.flush();
            }
        }
    }

    private static void initializeTurnTextPaneBar() {
        if (tools != null) {
            gui.remove(tools);
        }

        tools = new JToolBar();
        tools.setFloatable(false);

        turnTextPane.setEditable(false);
        centerTextPaneAndMakeBold(turnTextPane);

        tools.add(turnTextPane);

        gui.add(tools, BorderLayout.NORTH);
    }

    private static void centerTextPaneAndMakeBold(JTextPane textPane) {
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

    public static void initializeCheckerBoardPanel() {
        if (checkerBoardPanel != null) {
            gui.remove(checkerBoardPanel);
        }
        checkerBoardPanel = new JPanel(new GridLayout(NUM_OF_ROWS + 2, NUM_OF_COLUMNS + 2));
        checkerBoardPanel.setBorder(new LineBorder(Color.BLACK));
        checkerBoardPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT - 100));
        gui.add(checkerBoardPanel, BorderLayout.CENTER);
    }

    public static void initializeCapturedCheckersPanel() {
        if (capturedCheckersPanel != null) {
            gui.remove(capturedCheckersPanel);
        }
        capturedCheckersPanel = new JPanel();
        gui.add(capturedCheckersPanel, BorderLayout.SOUTH);
    }

    public static void initializeCheckerBoardSquareButtons() {

        checkerBoardSquares = new JButton[NUM_OF_ROWS][NUM_OF_COLUMNS];

        // Create the checkers board square buttons.
        Insets buttonMargin = new Insets(0, 0, 0, 0);
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                JButton button = new JButton();
                button.setMargin(buttonMargin);

                // Our checkers are 64x64 px in size, so we'll
                // "fill this in" using a transparent icon...
                ImageIcon icon = new ImageIcon(
                        new BufferedImage(
                                GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
                                GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
                                BufferedImage.TYPE_INT_ARGB
                        )
                );
                button.setIcon(icon);

                Color color = getColorByRowCol(i, j);

                button.setBackground(color);

                // button.setBorderPainted(false);
                button.setFocusPainted(false);
                // button.setRolloverEnabled(true);
                // button.setOpaque(false);

                int row;
                int column;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    row = NUM_OF_ROWS - 1 - i;
                    column = NUM_OF_COLUMNS - 1 - j;
                } else {
                    row = i;
                    column = j;
                }

                button.addActionListener(e -> checkersButtonClick(row, column, button));

                checkerBoardSquares[i][j] = button;
            }
        }

        // fill the checkers board panel
        checkerBoardPanel.add(new JLabel(""));

        // fill the top row
        // Remember: ASCII decimal character code for the character 'A' is 65
        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            for (int j = NUM_OF_COLUMNS - 1; j >= 0; j--) {
                checkerBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        } else {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                checkerBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        }

        checkerBoardPanel.add(new JLabel(""));

        // fill the black non-pawn checker row
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS + 1; j++) {
                if (j == 0 || j == NUM_OF_COLUMNS) {
                    if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                            && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                        checkerBoardPanel.add(new JLabel(String.valueOf(i + 1), SwingConstants.CENTER));
                    } else {
                        checkerBoardPanel.add(new JLabel(String.valueOf(NUM_OF_ROWS - i), SwingConstants.CENTER));
                    }
                } else {
                    checkerBoardPanel.add(checkerBoardSquares[i][j]);
                }
                if (j == 0) {
                    checkerBoardPanel.add(checkerBoardSquares[i][j]);
                }
            }
        }

        // fill the bottom row
        checkerBoardPanel.add(new JLabel(""));
        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            for (int j = NUM_OF_COLUMNS - 1; j >= 0; j--) {
                checkerBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        } else {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                checkerBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        }
    }

    public static void initializeCapturedCheckersImages() {

        capturedCheckersImages = new JLabel[31];

        // Create the captured checkers icons.
        for (int i = 0; i < 31; i++) {
            capturedCheckersImages[i] = new JLabel();

            if (i == 15) {
                capturedCheckersImages[i].setText(ZERO_SCORE_TEXT);
            } else {
                // We'll "fill this in" using a transparent icon...
                ImageIcon icon = new ImageIcon(
                        new BufferedImage(
                                GuiConstants.CAPTURED_PIECE_PIXEL_SIZE,
                                GuiConstants.CAPTURED_PIECE_PIXEL_SIZE,
                                BufferedImage.TYPE_INT_ARGB
                        )
                );
                capturedCheckersImages[i].setIcon(icon);

                /* This is for TESTING.
                ImageIcon checkerImage = prepareCheckerIcon(
                        GuiConstants.WHITE_PIECE_IMG_PATH,
                        GuiConstants.CAPTURED_PIECE_PIXEL_SIZE
                );
                capturedCheckersImages[i].setIcon(checkerImage);
                */
            }

            capturedCheckersPanel.add(capturedCheckersImages[i]);
        }

    }

    public static void startNewGame() {
        System.out.println("Starting new game!");

        gameParameters = new GameParameters(newGameParameters);
        NUM_OF_ROWS = gameParameters.getNumOfRowsAndColumns();
        NUM_OF_COLUMNS = gameParameters.getNumOfRowsAndColumns();

        if (undoItem != null) {
            undoItem.setEnabled(false);
        }
        if (redoItem != null) {
            redoItem.setEnabled(false);
        }

        configureGuiStyle();

        /* If running "CheckersGUI.java", you must use this! */
        checkerBoardPanel.removeAll();

        initializeCheckerBoardPanel();
        initializeCapturedCheckersPanel();

        initializeCheckerBoardSquareButtons();
        initializeCapturedCheckersImages();

        // if (!buttonsEnabled) {
        //     enableCheckerBoardButtons();
        // }

        restoreDefaultValues();

        redrawCheckerBoard();

        halfMoveCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

        System.out.println();
        System.out.println(checkerBoard);

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
	        aiMove(ai);
        } else if (gameParameters.getGameMode() == GameMode.AI_VS_AI) {
            playAiVsAi();
        }

    }

    // Restores all the default values.
    public static void restoreDefaultValues() {
        checkerBoard = new CheckerBoard(gameParameters.getNumOfRowsAndColumns(), gameParameters.getNumOfCheckers());

        startingPosition = "";
        endingPosition = "";

        undoCheckerPositions.clear();
        undoCapturedCheckersImages.clear();
        redoCheckerPositions.clear();
        redoCapturedCheckersImages.clear();

        halfMoveCheckerPositions.clear();
        redoHalfMoveCheckerPositions.clear();

        startingButtonIsClicked = false;

        hintPositions = new HashSet<>();

        if (undoItem != null) {
            undoItem.setEnabled(false);
        }
        if (redoItem != null) {
            redoItem.setEnabled(false);
        }

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
            if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
                if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
                    ai = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.BLACK);
                } else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    ai = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
                }
            } else if (gameParameters.getAi1Type() == AiType.RANDOM_AI) {
                if (gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE) {
                    ai = new RandomChoiceAI(Constants.BLACK);
                } else if (gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
	                ai = new RandomChoiceAI(Constants.WHITE);
                }
            }
        }

        isGameOver = false;

        gameResult = GameResult.NONE;

        setTurnMessage();

        // whiteMinimaxAiMoveAverageSecs = 0;
        // blackMinimaxAiMoveAverageSecs = 0;
    }

    // This method is only called from inside a checkers button listener.
    public static void checkersButtonClick(int row, int column, JButton button) {
        // System.out.println("row: " + row + ", column: " + column);

        hideHintPositions(hintPositions);

        String position = Utilities.getPositionByRowCol(row, column, NUM_OF_ROWS);
        // System.out.println("position: " + position);
        Checker checker = checkerBoard.getGameBoard()[row][column];
        // System.out.println("checker: " + checker);

        int startingPositionRow = 0;
        int startingPositionColumn = 0;
        Checker startingChecker = null;
        if (!startingPosition.equals("")) {
            startingPositionRow = Utilities.getRowFromPosition(startingPosition, NUM_OF_ROWS);
            startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);
            startingChecker = checkerBoard.getGameBoard()[startingPositionRow][startingPositionColumn];
        }

        if (!startingButtonIsClicked &&
                (checker.getAllegiance() == Allegiance.WHITE && checkerBoard.whitePlays()
                        || checker.getAllegiance() == Allegiance.BLACK && checkerBoard.blackPlays())) {

            startingPosition = position;
            // System.out.println("startingPosition: " + startingPosition);

            // System.out.println("checkerBoard: ");
            // System.out.println(checkerBoard);

            if (!(checker instanceof EmptyTile)) {

                Allegiance playerAllegiance = checkerBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
                boolean captureMoveExists = checkerBoard.checkIfCapturePositionExists(playerAllegiance);
                nextAndCapturePositions = checkerBoard.getNextAndCapturePositions(position);
                if (captureMoveExists) {
                    checkerBoard.removeNoCapturePositions(nextAndCapturePositions);
                }
                // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

                // Get the hint positions.
                hintPositions = nextAndCapturePositions.keySet();

                // System.out.print("checker: " + checker + ", position: " + position);
                // System.out.println(", hintPositions: " + hintPositions);

                // System.out.println("checkerBoard: ");
                // System.out.println(checkerBoard);

                changeTileColor(button, Color.CYAN);

                // Display the hint positions.
                if (hintPositions != null && hintPositions.size() != 0) {
                    // System.out.println("hintPositions: " + hintPositions);
                    for (String hintPosition : hintPositions) {
                        // System.out.println("hintPosition: " + hintPosition);

                        int hintPositionRow = Utilities.getRowFromPosition(hintPosition, NUM_OF_ROWS);
                        int hintPositionColumn = Utilities.getColumnFromPosition(hintPosition);

                        JButton hintPositionButton;

                        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                            hintPositionButton = checkerBoardSquares
                                    [NUM_OF_ROWS - 1 - hintPositionRow]
                                    [NUM_OF_COLUMNS - 1 - hintPositionColumn];
                        } else {
                            hintPositionButton = checkerBoardSquares[hintPositionRow][hintPositionColumn];
                        }

                        // System.out.println("startingChecker: " + startingChecker);
                        // System.out.println("hint position: " + hintPosition);

                        Checker hintPositionChecker = checkerBoard.getGameBoard()[hintPositionRow][hintPositionColumn];

                        Set<String> capturePositions = nextAndCapturePositions.get(hintPosition);
                        if (capturePositions.size() > 0) {
                            changeTileColor(hintPositionButton, Color.RED);
                        } else if (hintPositionChecker instanceof EmptyTile) {
                            changeTileColor(hintPositionButton, Color.BLUE);
                        }

                        if (checker instanceof Piece &&
                                (checker.getAllegiance() == Allegiance.WHITE && hintPositionRow == 0
                                        || checker.getAllegiance() == Allegiance.BLACK
                                        && hintPositionRow == NUM_OF_ROWS - 1)) {
                            changeTileColor(hintPositionButton, Color.GREEN);
                        }

                    }
                }

                // System.out.println("checkerBoard: ");
                // System.out.println(checkerBoard);

                startingButtonIsClicked = true;
            }

        } else if (startingButtonIsClicked && startingChecker != null &&
                (startingChecker.getAllegiance() == Allegiance.WHITE && checkerBoard.whitePlays()
                        || startingChecker.getAllegiance() == Allegiance.BLACK && checkerBoard.blackPlays())) {

            startingButtonIsClicked = false;

            endingPosition = position;
            // System.out.println("endingPosition: " + endingPosition);

            if (startingPosition.equals(endingPosition) || !hintPositions.contains(endingPosition)) {

                JButton startingButton;
                Color startingButtonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    startingButton = checkerBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkerBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                // System.out.println("startingButtonColor: " + startingButtonColor);
                changeTileColor(startingButton, startingButtonColor);

                startingButtonIsClicked = false;
                return;
            } else {
                if (hintPositions.contains(endingPosition)) {

                    undoCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

                    // Push to the "undoCapturedCheckersImages" Stack.
                    JLabel[] newCapturedCheckersImages = new JLabel[31];
                    for (int i = 0; i <= 30; i++) {
                        newCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
                    }
                    undoCapturedCheckersImages.push(newCapturedCheckersImages);

                    redoCheckerPositions.clear();
                    redoCapturedCheckersImages.clear();

                    // System.out.println("startingPositionGameBoard: ");
                    // CheckerBoard.printCheckerBoard(startingPositionCheckerBoard.getGameBoard());

                    // checkerBoard.moveCheckerFromAPositionToAnother(startingPosition, endingPosition, true);

                    Set<String> capturePositions = nextAndCapturePositions.get(endingPosition);
                    // System.out.println("capturePositions: " + capturePositions);

                    Move move = new Move(startingPosition, endingPosition, capturePositions);
                    makeDisplayMove(move);

                    // Store the checker board of the HalfMove that was just made.
                    halfMoveCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));
                    // System.out.println("size of halfMoveGameBoards: " + halfMoveGameBoards.size());

                    hideHintPositions(hintPositions);
                }

                JButton startingButton;
                Color startingButtonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    startingButton = checkerBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkerBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                // System.out.println("startingButtonColor: " + startingButtonColor);
                changeTileColor(startingButton, startingButtonColor);

            }

            if (checkForGameOver()) return;

            if (gameParameters.isEnableSounds()) {
                SoundUtils.playSound(CHECKER_MOVE_SOUND);
            }

            if (hintPositions.contains(endingPosition)) {
                System.out.println();
                System.out.println(checkerBoard);

                if (undoItem != null) {
                    undoItem.setEnabled(true);
                }
                if (redoItem != null) {
                    redoItem.setEnabled(false);
                }

                // Change checkerBoard turn.
                checkerBoard.setHalfMoveNumber(checkerBoard.getHalfMoveNumber() + 1);
                checkerBoard.setPlayer(!checkerBoard.getPlayer());
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN) {
                    setTurnMessage();
                }
                else if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
	                aiMove(ai);
                }
            }
        }
    }

    private static void makeDisplayMove(Move move) {
        String positionStart = move.getPositions().get(0);
        int rowStart = Utilities.getRowFromPosition(positionStart, NUM_OF_ROWS);
        int columnStart = Utilities.getColumnFromPosition(positionStart);
        Checker startingChecker = checkerBoard.getGameBoard()[rowStart][columnStart];

        String positionEnd = move.getPositions().get(1);
        int rowEnd = Utilities.getRowFromPosition(positionEnd, NUM_OF_ROWS);

        Set<String> capturePositions = move.getCapturePositions();

        checkerBoard.makeMove(move, true);

        // Remove captured checkers implementation here.
        if (capturePositions.size() > 0) {
            for (String capturePosition : capturePositions) {
                if (!capturePosition.equals(positionEnd)) {
                    checkerBoard.getCheckersToPlace().put(capturePosition, new EmptyTile());
                }
            }
        }

        // Implementation of "piece promotion" here.
        if (startingChecker instanceof Piece
                && (startingChecker.getAllegiance() == Allegiance.WHITE && rowEnd == 0
                || startingChecker.getAllegiance() == Allegiance.BLACK && rowEnd == NUM_OF_ROWS - 1)) {

            if (startingChecker.getAllegiance() == Allegiance.WHITE) {
                JOptionPane.showMessageDialog(null, "Promoting White Piece to King!",
                        "White Piece Promotion", JOptionPane.INFORMATION_MESSAGE);
            } else if (startingChecker.getAllegiance() == Allegiance.BLACK) {
                JOptionPane.showMessageDialog(null, "Promoting Black Piece to King!",
                        "Black Piece Promotion", JOptionPane.INFORMATION_MESSAGE);
            }

            Checker king = new King(startingChecker.getAllegiance());
            checkerBoard.getCheckersToPlace().put(positionEnd, king);
        }

        // Add captured pieces to "capturedCheckersPanel".
        if (capturePositions.size() > 0) {
            if (startingChecker.getAllegiance() == Allegiance.WHITE) {
                for (int i = 0; i < capturePositions.size(); i++) {
                    addCapturedCheckerImage(Allegiance.BLACK);
                }
            } else if (startingChecker.getAllegiance() == Allegiance.BLACK) {
                for (int i = 0; i < capturePositions.size(); i++) {
                    addCapturedCheckerImage(Allegiance.WHITE);
                }
            }
        }

        for (String position : checkerBoard.getPositionsToRemove()) {
            removeCheckerFromPosition(position);
        }
        for (String position : checkerBoard.getCheckersToPlace().keySet()) {
            Checker checkerToPlace = checkerBoard.getCheckersToPlace().get(position);
            placeCheckerToPosition(position, checkerToPlace);
        }
        checkerBoard.getPositionsToRemove().clear();
        checkerBoard.getCheckersToPlace().clear();
    }

    public static void addCapturedCheckerImage(Allegiance allegiance) {
        if (allegiance == Allegiance.WHITE) {
            ImageIcon checkerImage = prepareCheckerIcon(
                    GuiConstants.WHITE_PIECE_IMG_PATH,
                    GuiConstants.CAPTURED_PIECE_PIXEL_SIZE
            );
            capturedCheckersImages[checkerBoard.getWhiteCapturedCheckersCounter()].setIcon(checkerImage);
        } else if (allegiance == Allegiance.BLACK) {
            ImageIcon checkerImage = prepareCheckerIcon(
                    GuiConstants.BLACK_PIECE_IMG_PATH,
                    GuiConstants.CAPTURED_PIECE_PIXEL_SIZE
            );
            capturedCheckersImages[31 - checkerBoard.getBlackCapturedCheckersCounter() - 1].setIcon(checkerImage);
        }

        checkerBoard.incrementCapturedCheckersCounter(allegiance);

        setScoreMessage();
    }

    public static boolean checkForGameOver() {
        /* Check for White win. */
        if (checkerBoard.whitePlays()) {
            checkerBoard.checkForWhiteWin();
            if (checkerBoard.isWhiteWin()) {
                gameResult = GameResult.WHITE_WIN;

                String turnMessage = "Move number: "
                        + (int) Math.ceil((float) checkerBoard.getHalfMoveNumber() / 2) + ". White wins!";
                turnTextPane.setText(turnMessage);

                if (gameParameters.isEnableSounds()) {
                    SoundUtils.playSound(WIN_SOUND);
                }

                int dialogResult = JOptionPane.showConfirmDialog(
                        gui,
                        "White wins! Black has no moves. Start a new game?",
                        "Win",
                        JOptionPane.YES_NO_OPTION
                );

                // System.out.println("dialogResult:" + dialogResult);

                startNewGameOrNot(dialogResult);

                return true;
            }
        }

        /* Check for Black win. */
        else {
            checkerBoard.checkForBlackWin();
            if (checkerBoard.isBlackWin()) {
                gameResult = GameResult.BLACK_WIN;

                String turnMessage = "Move number: "
                        + (int) Math.ceil((float) checkerBoard.getHalfMoveNumber() / 2) + ". Black wins!";
                turnTextPane.setText(turnMessage);

                if (gameParameters.isEnableSounds()) {
                    SoundUtils.playSound(WIN_SOUND);
                }

                int dialogResult = JOptionPane.showConfirmDialog(
                        gui,
                        "Black wins! White has no moves. Start a new game?",
                        "Win",
                        JOptionPane.YES_NO_OPTION
                );

                // System.out.println("dialogResult:" + dialogResult);

                startNewGameOrNot(dialogResult);

                return true;
            }
        }


        // 50 full moves without a checker capture Draw implementation.
        if (checkerBoard.checkForNoCheckerCaptureDraw()) {
            int dialogResult = -1;

            if (!checkerBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
                    || !checkerBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
                    || gameParameters.getGameMode() == GameMode.AI_VS_AI) {
                dialogResult = JOptionPane.showConfirmDialog(gui,
                        Constants.NO_CAPTURE_DRAW_MOVES_LIMIT +
                                " full moves have passed without a checker capture! Do you want to declare a draw?",
                        "Draw", JOptionPane.YES_NO_OPTION);
            }

            // System.out.println("dialogResult:" + dialogResult);
            if (dialogResult == JOptionPane.YES_OPTION) {
                gameResult = GameResult.NO_CAPTURE_DRAW;
                showDeclareDrawDialog();
                return true;
            }

        }


        // Three-fold repetition draw rule implementation.
        // This situation occurs when we end up with the same checker board position 3 different times
        // at any time in the game, not necessarily successively.
        if (checkForThreefoldRepetitionDraw()) {
            int dialogResult = -1;

            if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI &&
                    (!checkerBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
                    || !checkerBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK)
                    || gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN
                    || gameParameters.getGameMode() == GameMode.AI_VS_AI) {
                dialogResult = JOptionPane.showConfirmDialog(gui,
                        "Threefold repetition of the same checker board position has occurred! "
                                + "Do you want to declare a draw?", "Draw", JOptionPane.YES_NO_OPTION);
            }

            // System.out.println("dialogResult:" + dialogResult);
            if (dialogResult == JOptionPane.YES_OPTION) {
                gameResult = GameResult.THREEFOLD_REPETITION_DRAW;
                showDeclareDrawDialog();
                return true;
            }

        }

        return false;
    }

    public static boolean checkForThreefoldRepetitionDraw() {

        if (!halfMoveCheckerPositions.isEmpty()) {
            int N = halfMoveCheckerPositions.size();
            Checker[][] lastHalfMoveGameBoard = PositionUtils.getCheckerBoardFromPosition(
                    halfMoveCheckerPositions.get(N-1)).getGameBoard();
            int numOfRepeats = 0;
            for (int i = N-2; i >= 0; i--) {
                // Skip the last iteration, if the number of repeats found is less ore equal to 1.
                // Also, skip the second to last iteration, if the number of repeats found is 0.
                if (!(numOfRepeats <= 1 && i == 0 || numOfRepeats == 0 && i == 1)) {
                    // System.out.println("i: " + i);
                    Checker[][] otherHalfMoveGameBoard = PositionUtils.getCheckerBoardFromPosition(
                            halfMoveCheckerPositions.get(i)).getGameBoard();
                    if (Utilities.checkEqualGameBoards(lastHalfMoveGameBoard, otherHalfMoveGameBoard)) {
                        // System.out.println("i: " + i + ");
                        // ChessBoard.printChessBoard(lastHalfMoveGameBoard);
                        // ChessBoard.printChessBoard(otherHalfMoveGameBoard);
                        numOfRepeats++;
                        if (numOfRepeats == 3) {
                            break;
                        }
                    }
                }
            }
            // System.out.println("numOfRepeats: " + numOfRepeats);
            return numOfRepeats == 3;
        }

        return false;
    }

    private static void showDeclareDrawDialog() {

        String turnMessage = "Move number: "
                + (int) Math.ceil((float) checkerBoard.getHalfMoveNumber() / 2)
                + ". It is a draw.";
        turnTextPane.setText(turnMessage);

        int dialogResult = JOptionPane.showConfirmDialog(gui,
                "It is a draw! Start a new game?",
                "Draw", JOptionPane.YES_NO_OPTION);

        startNewGameOrNot(dialogResult);

    }

    private static void startNewGameOrNot(int dialogResult) {
        // calculateAverageMinimaxAiMoveSecs();

        if (dialogResult == JOptionPane.YES_OPTION) {
            startNewGame();
        } else {
            if (undoItem != null) {
                undoItem.setEnabled(true);
            }
            if (redoItem != null) {
                redoItem.setEnabled(false);
            }
            disableCheckerBoardSquares();
        }
    }


	/*
	private static void calculateAverageMinimaxAiMoveSecs() {
		if ((gameParameters.getGameMode() == GameMode.HUMAN_VS_AI || gameParameters.getGameMode() == GameMode.AI_VS_AI)
				&& gameParameters.getAiType() == AiType.MINIMAX_AI) {
			
			whiteMinimaxAiMoveAverageSecs = whiteMinimaxAiMoveAverageSecs
                    / Math.ceil((double) checkerBoard.getHalfMoveNumber() / 2.0);
			blackMinimaxAiMoveAverageSecs = blackMinimaxAiMoveAverageSecs
                    / Math.floor((double) checkerBoard.getHalfMoveNumber() / 2.0);


			if ((gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                    && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
					|| gameParameters.getGameMode() == GameMode.AI_VS_AI)) {
				System.out.println("Black Minimax AI move Average seconds: " + blackMinimaxAiMoveAverageSecs);
            }
			if ((gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                    && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
					|| gameParameters.getGameMode() == GameMode.AI_VS_AI)) {
				System.out.println("White Minimax AI move Average seconds: " + whiteMinimaxAiMoveAverageSecs);
            }

		}
	}
	*/

    // Gets called after the human player makes a move. It makes a Minimax AI move.
    public static void aiMove(AI ai) {
		/*
		if (checkerBoard.whitePlays()) {
			whiteMinimaxAiMoveElapsedSecs = -1;
		} else if (checkerBoard.blackPlays()) {
			blackMinimaxAiMoveElapsedSecs = -1;
		}
		Timer timer = initializeMinimaxAiMoveTimer();
		setTurnMessage();
		checkerBoardPanel.revalidate();
		checkerBoardPanel.repaint();
		*/

        Move aiMove = ai.getNextMove(checkerBoard);
        System.out.println("aiMove: " + aiMove);
        // System.out.println("lastCapturedCheckerValue: " + checkerBoard.getLastCapturedCheckersValue());

        makeDisplayMove(aiMove);
        System.out.println("board value after aiMove -> " + checkerBoard.evaluate());

		/*
        timer.cancel();
		if (checkerBoard.whitePlays())
			whiteMinimaxAiMoveAverageSecs += whiteMinimaxAiMoveElapsedSecs;
		else if (checkerBoard.blackPlays())
			blackMinimaxAiMoveAverageSecs += blackMinimaxAiMoveElapsedSecs;
		*/

        isGameOver = checkForGameOver();
        // System.out.println("isGameOver: " + isGameOver);
        if (isGameOver) return;

        checkerBoard.setHalfMoveNumber(checkerBoard.getHalfMoveNumber() + 1);
        checkerBoard.setPlayer(!checkerBoard.getPlayer());

        setTurnMessage();
	    setScoreMessage();

        System.out.println();
        System.out.println(checkerBoard);
    }

    public static void playAiVsAi() {
        AI ai1;
        AI ai2;
        if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
            ai1 = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
        } else {
            ai1 = new RandomChoiceAI(Constants.WHITE);
        }
	    if (gameParameters.getAi2Type() == AiType.MINIMAX_AI) {
		    ai2 = new MinimaxAlphaBetaPruningAI(gameParameters.getAi2MaxDepth(), Constants.BLACK);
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
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                aiVsAiMove(ai2);
            }

            if (!isGameOver) {
                try {
                    Thread.sleep(Constants.AI_MOVE_MILLISECONDS);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }

        if (undoItem != null) {
            undoItem.setEnabled(true);
        }
    }

    private static void aiVsAiMove(AI ai) {
        undoCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

        // Push to the "undoCapturedCheckersImages" Stack.
        aiVsAiNewCapturedCheckersImages = new JLabel[31];
        for (int i = 0; i <= 30; i++) {
            aiVsAiNewCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
        }
        undoCapturedCheckersImages.push(aiVsAiNewCapturedCheckersImages);

        // System.out.println("white plays: " + checkerBoard.whitePlays());
        aiMove(ai);
        halfMoveCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

        setTurnMessage();
        setScoreMessage();

        frame.revalidate();
        frame.repaint();
        frame.paint(frame.getGraphics());
    }

    public static void hideHintPositions(Set<String> positionsToHide) {
        if (positionsToHide != null && positionsToHide.size() != 0) {
            for (String hintPosition : positionsToHide) {
                // System.out.println("hide hint position: " + hintPosition);
                int row = Utilities.getRowFromPosition(hintPosition, NUM_OF_ROWS);
                int column = Utilities.getColumnFromPosition(hintPosition);
                // System.out.println("hide hint row: " + row + ", hide hint column: " + column);

                JButton button;
                Color buttonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    button = checkerBoardSquares[NUM_OF_ROWS - 1 - row][NUM_OF_COLUMNS - 1 - column];
                    buttonColor = getColorByRowCol(NUM_OF_ROWS - 1 - row, NUM_OF_COLUMNS - 1 - column);
                } else {
                    button = checkerBoardSquares[row][column];
                    buttonColor = getColorByRowCol(row, column);
                }

                changeTileColor(button, buttonColor);
            }
        }
    }

    private static void changeTileColor(JButton button, Color color) {
        button.setBackground(color);
    }

    public static Color getColorByRowCol(int row, int column) {
        Color color;
        if ((column % 2 == 1 && row % 2 == 1)
                //) {
                || (column % 2 == 0 && row % 2 == 0)) {
            color = gameParameters.getWhiteTileColor();
        } else {
            color = gameParameters.getBlackTileColor();
        }
        return color;
    }

    public static ImageIcon prepareCheckerIcon(String imagePath, int size) {
        ImageIcon checkerIcon = new ImageIcon(ResourceLoader.load(imagePath));
        Image image = checkerIcon.getImage(); // transform it
        // scale it the smooth way
        Image newImg = image.getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH);
        checkerIcon = new ImageIcon(newImg);  // transform it back
        return checkerIcon;
    }

    // It inserts the given checker to the given position on the board
    // (both the data structure and the GUI)
    public static void placeCheckerToPosition(String position, Checker checker) {
        String imagePath = "";

        if (checker.getAllegiance() == Allegiance.WHITE) {
            if (checker instanceof Piece) {
                imagePath = GuiConstants.WHITE_PIECE_IMG_PATH;
            } else if (checker instanceof King) {
                imagePath = GuiConstants.WHITE_KING_IMG_PATH;
            }
        } else if (checker.getAllegiance() == Allegiance.BLACK) {
            if (checker instanceof Piece) {
                imagePath = GuiConstants.BLACK_PIECE_IMG_PATH;
            } else if (checker instanceof King) {
                imagePath = GuiConstants.BLACK_KING_IMG_PATH;
            }
        }

        ImageIcon checkerImage = prepareCheckerIcon(imagePath, GuiConstants.CHECKER_SQUARE_PIXEL_SIZE);

        // int column = (int) Character.toUpperCase(position.charAt(0)) - (int) 'A';
        // int row = N - Character.getNumericValue(position.charAt(1));

        int column = Utilities.getColumnFromPosition(position);
        int row = Utilities.getRowFromPosition(position, NUM_OF_ROWS);

        // System.out.println("checkerBoardSquares.length: " + checkerBoardSquares.length);
        // System.out.println("checkerBoardSquares[0].length: " + checkerBoardSquares[0].length);

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            checkerBoardSquares[NUM_OF_ROWS - 1 - row][NUM_OF_COLUMNS - 1 - column].setIcon(checkerImage);
        } else {
            checkerBoardSquares[row][column].setIcon(checkerImage);
        }

        checkerBoard.getGameBoard()[row][column] = checker;
    }

    // It removes the given checker from the board (both the data structure and the GUI).
    public static void removeCheckerFromPosition(String position) {

        // int column = (int) Character.toUpperCase(position.charAt(0)) - (int) 'A';
        // int row = N - Character.getNumericValue(position.charAt(1));

        int column = Utilities.getColumnFromPosition(position);
        int row = Utilities.getRowFromPosition(position, NUM_OF_ROWS);

        // Our checkers are 64x64 px in size, so we'll
        // 'fill this in' using a transparent icon.
        ImageIcon icon = new ImageIcon(new BufferedImage(GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
                GuiConstants.CHECKER_SQUARE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            checkerBoardSquares[NUM_OF_ROWS - 1 - row][NUM_OF_COLUMNS - 1 - column].setIcon(icon);
        } else {
            checkerBoardSquares[row][column].setIcon(icon);
        }

        checkerBoard.getGameBoard()[row][column] = new EmptyTile();
    }

    public static void redrawCheckerBoard() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                Checker checker = checkerBoard.getGameBoard()[i][j];
                String position = Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS);
                placeCheckerToPosition(position, checker);
            }
        }
    }

    public static void placeCheckersToStartingPositions() {
        checkerBoard.placeCheckersToStartingPositions(gameParameters.getNumOfCheckers());
        redrawCheckerBoard();

        halfMoveCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

        setTurnMessage();
    }

    public static void placeCheckersToCheckerBoard(CheckerBoard checkerBoard) {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                String checkerPosition = Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS);
                placeCheckerToPosition(checkerPosition, checkerBoard.getGameBoard()[i][j]);
            }
        }

        halfMoveCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

        setTurnMessage();
    }

    public static void placeCheckersToCheckerBoard(String position) {
        try {
            checkerBoard = PositionUtils.getCheckerBoardFromPosition(position);
        } catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage());
            System.exit(1);
        }

        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                String checkerPosition = Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS);
                placeCheckerToPosition(checkerPosition, checkerBoard.getGameBoard()[i][j]);
            }
        }

        halfMoveCheckerPositions.push(PositionUtils.getPositionFromCheckerBoard(checkerBoard));

        setTurnMessage();
    }

    public static void makeCheckerBoardSquaresEmpty() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                // checkerBoardSquares[i][j].setEnabled(true);

                // Our checkers are 64x64 px in size, so we'll
                // 'fill this in' using a transparent icon.
                ImageIcon icon = new ImageIcon(new BufferedImage(GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
                        GuiConstants.CHECKER_SQUARE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));
                checkerBoardSquares[i][j].setIcon(icon);

                Color color = getColorByRowCol(i, j);
                checkerBoardSquares[i][j].setBackground(color);
                checkerBoardSquares[i][j].setOpaque(true);
                // checkerBoardSquares[i][j].setBorderPainted(false);

                checkerBoard.getGameBoard()[NUM_OF_ROWS - 1 - i][j] = new EmptyTile();
            }
        }
    }

    public static void enableCheckerBoardSquares() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                JButton button = checkerBoardSquares[i][j];
                button.setEnabled(true);

                int row;
                int column;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    row = NUM_OF_ROWS - 1 - i;
                    column = NUM_OF_COLUMNS - 1 - j;
                } else {
                    row = i;
                    column = j;
                }

                button.addActionListener(e -> checkersButtonClick(row, column, button));
            }
        }
        buttonsEnabled = true;
    }

    public static void disableCheckerBoardSquares() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                // checkerBoardSquares[i][j].setEnabled(false);

                checkerBoardSquares[i][j].removeActionListener(checkerBoardSquares[i][j].getActionListeners()[0]);
            }
        }
        buttonsEnabled = false;
    }

    public final void initializeGui() {
        // Set up the main GUI.
        // gui.setBorder(new EmptyBorder(0,0,0,0));
        gui.setLayout(new BoxLayout(gui, BoxLayout.Y_AXIS));

        initializeTurnTextPaneBar();

        initializeCheckerBoardPanel();
        initializeCheckerBoardSquareButtons();

        initializeCapturedCheckersPanel();
        initializeCapturedCheckersImages();
    }

    public static void main(String[] args) {
        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(TITLE);
        placeCheckersToStartingPositions();

        System.out.println(checkerBoard);
    }

}
