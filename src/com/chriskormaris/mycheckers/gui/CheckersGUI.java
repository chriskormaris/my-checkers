package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.ai.AI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAlphaBetaPruningAI;
import com.chriskormaris.mycheckers.api.ai.RandomChoiceAI;
import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptyTile;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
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
import java.awt.event.ActionListener;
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

    public static JPanel checkersBoardPanel;
    public static JPanel capturedCheckersPanel;

    public static JTextPane turnTextPane = new JTextPane();

    // The position (0, 0) of the checkersBoardSquares,
    // corresponds to the position (0, 0) of the CheckersBoard's gameBoard.
    public static JButton[][] checkersBoardSquares;

    // 30 captured checkers at maximum, plus 1 label for displaying the score = 31 labels size.
    public static JLabel[] capturedCheckersImages;

    // The position (0, 0) of the "checkersBoard.getGameBoard()" is the lower left button
    // of the JButton array "checkersBoardSquares".
    // The position (NUM_OF_ROWS-1, 0) of the "checkersBoard.getGameBoard()" is the upper left button
    // of the JButton array "checkersBoardSquares".
    public static CheckersBoard checkersBoard = new CheckersBoard();

    public static String savedStartingPosition;
    public static String startingPosition = "";
    public static String endingPosition = "";

    // These stacks of "CheckersBoard" objects are used to handle the "undo" and "redo" functionality.
    public static Stack<CheckersBoard> undoCheckersBoards = new Stack<>();
    public static Stack<CheckersBoard> redoCheckersBoards = new Stack<>();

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

    // These stacks of 2d "Checker" arrays are used to check for a threefold repetition of a Checker gameBoard position.
    public static Stack<Checker[][]> halfMoveGameBoards = new Stack<>();
    public static Stack<Checker[][]> redoHalfMoveGameBoards = new Stack<>();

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
                placeCheckersToCheckersBoard(position);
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
                String position = PositionUtils.getPositionFromCheckersBoard(checkersBoard);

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
            if (!checkersBoard.isTerminalState()) {
                savedStartingPosition = PositionUtils.getPositionFromCheckersBoard(checkersBoard);
                loadCheckpointItem.setEnabled(true);
            }
        });

        loadCheckpointItem.addActionListener(e -> {
            if (savedStartingPosition != null) {
                startNewGame();
                placeCheckersToCheckersBoard(savedStartingPosition);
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
        if (checkersBoard.getHalfMoveNumber() == 1) {
            turnTextPane.setText(FIRST_TURN_TEXT);
        } else {
            String turnMessage = "Turn: " + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". ";
            turnMessage += (checkersBoard.whitePlays()) ? "White plays." : "Black plays.";

            turnTextPane.setText(turnMessage);
        }
    }


    public static void setScoreMessage() {
        if (checkersBoard.getScore() == 0) {
            capturedCheckersImages[15].setText(ZERO_SCORE_TEXT);
        } else if (checkersBoard.getScore() > 0) {
            capturedCheckersImages[15].setText("White: +" + checkersBoard.getScore());
        } else if (checkersBoard.getScore() < 0) {
            capturedCheckersImages[15].setText("Black: +" + (-checkersBoard.getScore()));
        }
    }


    private static void undoLastMove() {
        if (!undoCheckersBoards.isEmpty()) {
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
                    startingButton = checkersBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkersBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                changeTileColor(startingButton, startingButtonColor);
            }

            redoCheckersBoards.push(new CheckersBoard(checkersBoard));

            // Push to the redoCapturedCheckersImages Stack.
            JLabel[] newCapturedCheckersImages = new JLabel[31];
            for (int i = 0; i <= 30; i++) {
                newCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
            }
            redoCapturedCheckersImages.push(newCapturedCheckersImages);

            checkersBoard = undoCheckersBoards.pop();

            redoHalfMoveGameBoards.push(halfMoveGameBoards.pop());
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
                enableCheckersBoardSquares();
            }

            // Display the "undo" Checkers board.
            for (int i = 0; i < NUM_OF_ROWS; i++) {
                for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                    placeCheckerToPosition(
                            Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS),
                            checkersBoard.getGameBoard()[i][j]
                    );
                }
            }

            System.out.println();
            System.out.println(checkersBoard);

            setTurnMessage();
            setScoreMessage();

            if (undoCheckersBoards.isEmpty()) {
                undoItem.setEnabled(false);
            }

            if (redoItem != null) {
                redoItem.setEnabled(true);
            }
        }
    }


    // NOTE: We are not able to perform a redo,
    // if we are in a terminal state, because the game has ended.
    private static void redoNextMove() {
        if (!redoCheckersBoards.isEmpty()) {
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
                    startingButton = checkersBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkersBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                changeTileColor(startingButton, startingButtonColor);
            }

            undoCheckersBoards.push(new CheckersBoard(checkersBoard));

            halfMoveGameBoards.push(redoHalfMoveGameBoards.pop());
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

            CheckersBoard redoCheckersBoard = redoCheckersBoards.pop();

            if (redoCheckersBoards.isEmpty()) {
                redoItem.setEnabled(false);
            }

            // Display the "redo" Checkers board.
            for (int i = 0; i < NUM_OF_ROWS; i++) {
                for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                    placeCheckerToPosition(
                            Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS),
                            redoCheckersBoard.getGameBoard()[i][j]
                    );
                }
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

    public static void initializeCheckersBoardPanel() {
        if (checkersBoardPanel != null) {
            gui.remove(checkersBoardPanel);
        }
        checkersBoardPanel = new JPanel(new GridLayout(NUM_OF_ROWS + 2, NUM_OF_COLUMNS + 2));
        checkersBoardPanel.setBorder(new LineBorder(Color.BLACK));
        checkersBoardPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT - 100));
        gui.add(checkersBoardPanel, BorderLayout.CENTER);
    }

    public static void initializeCapturedCheckersPanel() {
        if (capturedCheckersPanel != null) {
            gui.remove(capturedCheckersPanel);
        }
        capturedCheckersPanel = new JPanel();
        gui.add(capturedCheckersPanel, BorderLayout.SOUTH);
    }

    public static void initializeCheckersBoardSquareButtons() {

        checkersBoardSquares = new JButton[NUM_OF_ROWS][NUM_OF_COLUMNS];

        // Create the Checkers board square buttons.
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

                checkersBoardSquares[i][j] = button;
            }
        }

        // fill the Checkers board panel
        checkersBoardPanel.add(new JLabel(""));

        // fill the top row
        // Remember: ASCII decimal character code for the character 'A' is 65
        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            for (int j = NUM_OF_COLUMNS - 1; j >= 0; j--) {
                checkersBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        } else {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                checkersBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        }

        checkersBoardPanel.add(new JLabel(""));

        // fill the black non-pawn checker row
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS + 1; j++) {
                if (j == 0 || j == NUM_OF_COLUMNS) {
                    if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                            && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                        checkersBoardPanel.add(new JLabel(String.valueOf(i + 1), SwingConstants.CENTER));
                    } else {
                        checkersBoardPanel.add(new JLabel(String.valueOf(NUM_OF_ROWS - i), SwingConstants.CENTER));
                    }
                } else {
                    checkersBoardPanel.add(checkersBoardSquares[i][j]);
                }
                if (j == 0) {
                    checkersBoardPanel.add(checkersBoardSquares[i][j]);
                }
            }
        }

        // fill the bottom row
        checkersBoardPanel.add(new JLabel(""));
        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            for (int j = NUM_OF_COLUMNS - 1; j >= 0; j--) {
                checkersBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
            }
        } else {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                checkersBoardPanel.add(new JLabel(String.valueOf((char) ((int) 'A' + j)), SwingConstants.CENTER));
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
        checkersBoardPanel.removeAll();

        initializeCheckersBoardPanel();
        initializeCapturedCheckersPanel();

        initializeCheckersBoardSquareButtons();
        initializeCapturedCheckersImages();

        // if (!buttonsEnabled) {
        //     enableCheckersBoardButtons();
        // }

        restoreDefaultValues();

        redrawCheckersBoard();

        halfMoveGameBoards.push(Utilities.copyGameBoard(checkersBoard.getGameBoard()));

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
    public static void restoreDefaultValues() {
        checkersBoard = new CheckersBoard(gameParameters.getNumOfRowsAndColumns(), gameParameters.getNumOfCheckers());

        startingPosition = "";
        endingPosition = "";

        undoCheckersBoards.clear();
        undoCapturedCheckersImages.clear();
        redoCheckersBoards.clear();
        redoCapturedCheckersImages.clear();

        halfMoveGameBoards.clear();
        redoHalfMoveGameBoards.clear();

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

        setTurnMessage();
    }

    // This method is only called from inside a checkers button listener.
    public static void checkersButtonClick(int row, int column, JButton button) {
        // System.out.println("row: " + row + ", column: " + column);

        hideHintPositions(hintPositions);

        String position = Utilities.getPositionByRowCol(row, column, NUM_OF_ROWS);
        // System.out.println("position: " + position);
        Checker checker = checkersBoard.getGameBoard()[row][column];
        // System.out.println("checker: " + checker);

        int startingPositionRow = 0;
        int startingPositionColumn = 0;
        Checker startingChecker = null;
        if (!startingPosition.equals("")) {
            startingPositionRow = Utilities.getRowFromPosition(startingPosition, NUM_OF_ROWS);
            startingPositionColumn = Utilities.getColumnFromPosition(startingPosition);
            startingChecker = checkersBoard.getGameBoard()[startingPositionRow][startingPositionColumn];
        }

        if (!startingButtonIsClicked &&
                (checker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
                        || checker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {

            startingPosition = position;
            // System.out.println("startingPosition: " + startingPosition);

            // System.out.println("checkersBoard: ");
            // System.out.println(checkersBoard);

            if (!(checker instanceof EmptyTile)) {

                Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
                boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);
                nextAndCapturePositions = checkersBoard.getNextAndCapturePositions(position);
                if (captureMoveExists) {
                    checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
                }
                // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

                // Get the hint positions.
                hintPositions = nextAndCapturePositions.keySet();

                // System.out.print("checker: " + checker + ", position: " + position);
                // System.out.println(", hintPositions: " + hintPositions);

                // System.out.println("checkersBoard: ");
                // System.out.println(checkersBoard);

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
                            hintPositionButton = checkersBoardSquares
                                    [NUM_OF_ROWS - 1 - hintPositionRow]
                                    [NUM_OF_COLUMNS - 1 - hintPositionColumn];
                        } else {
                            hintPositionButton = checkersBoardSquares[hintPositionRow][hintPositionColumn];
                        }

                        // System.out.println("startingChecker: " + startingChecker);
                        // System.out.println("hint position: " + hintPosition);

                        Checker hintPositionChecker = checkersBoard.getGameBoard()[hintPositionRow][hintPositionColumn];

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

                // System.out.println("checkersBoard: ");
                // System.out.println(checkersBoard);

                startingButtonIsClicked = true;
            }

        } else if (startingButtonIsClicked && startingChecker != null &&
                (startingChecker.getAllegiance() == Allegiance.WHITE && checkersBoard.whitePlays()
                        || startingChecker.getAllegiance() == Allegiance.BLACK && checkersBoard.blackPlays())) {

            startingButtonIsClicked = false;

            endingPosition = position;
            // System.out.println("endingPosition: " + endingPosition);

            if (startingPosition.equals(endingPosition) || !hintPositions.contains(endingPosition)) {

                JButton startingButton;
                Color startingButtonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    startingButton = checkersBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkersBoardSquares[startingPositionRow][startingPositionColumn];
                    startingButtonColor = getColorByRowCol(startingPositionRow, startingPositionColumn);
                }

                // System.out.println("startingButtonColor: " + startingButtonColor);
                changeTileColor(startingButton, startingButtonColor);

                startingButtonIsClicked = false;
                return;
            } else {
                if (hintPositions.contains(endingPosition)) {

                    undoCheckersBoards.push(new CheckersBoard(checkersBoard));

                    // Push to the "undoCapturedCheckersImages" Stack.
                    JLabel[] newCapturedCheckersImages = new JLabel[31];
                    for (int i = 0; i <= 30; i++) {
                        newCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
                    }
                    undoCapturedCheckersImages.push(newCapturedCheckersImages);

                    redoCheckersBoards.clear();
                    redoCapturedCheckersImages.clear();

                    // System.out.println("startingPositionGameBoard: ");
                    // CheckersBoard.printCheckersBoard(startingPositionCheckersBoard.getGameBoard());

                    // checkersBoard.moveCheckerFromAPositionToAnother(startingPosition, endingPosition, true);

                    Set<String> capturePositions = nextAndCapturePositions.get(endingPosition);
                    // System.out.println("capturePositions: " + capturePositions);

                    Move move = new Move(startingPosition, endingPosition, capturePositions);
                    makeDisplayMove(move);

                    // Store the Checkers board of the HalfMove that was just made.
                    halfMoveGameBoards.push(Utilities.copyGameBoard(checkersBoard.getGameBoard()));
                    // System.out.println("size of halfMoveGameBoards: " + halfMoveGameBoards.size());

                    hideHintPositions(hintPositions);
                }

                JButton startingButton;
                Color startingButtonColor;
                if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                        && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
                    startingButton = checkersBoardSquares
                            [NUM_OF_ROWS - 1 - startingPositionRow]
                            [NUM_OF_COLUMNS - 1 - startingPositionColumn];
                    startingButtonColor = getColorByRowCol(
                            NUM_OF_ROWS - 1 - startingPositionRow,
                            NUM_OF_COLUMNS - 1 - startingPositionColumn
                    );
                } else {
                    startingButton = checkersBoardSquares[startingPositionRow][startingPositionColumn];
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
                System.out.println(checkersBoard);

                if (undoItem != null) {
                    undoItem.setEnabled(true);
                }
                if (redoItem != null) {
                    redoItem.setEnabled(false);
                }

                // Change checkersBoard turn.
                checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
                checkersBoard.setPlayer(!checkersBoard.getPlayer());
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
        Checker startingChecker = checkersBoard.getGameBoard()[rowStart][columnStart];

        String positionEnd = move.getPositions().get(1);
        int rowEnd = Utilities.getRowFromPosition(positionEnd, NUM_OF_ROWS);

        Set<String> capturePositions = move.getCapturePositions();

        checkersBoard.makeMove(move, true);

        // Remove captured checkers implementation here.
        if (capturePositions.size() > 0) {
            for (String capturePosition : capturePositions) {
                if (!capturePosition.equals(positionEnd)) {
                    checkersBoard.getCheckersToPlace().put(capturePosition, new EmptyTile());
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
            checkersBoard.getCheckersToPlace().put(positionEnd, king);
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

        for (String position : checkersBoard.getPositionsToRemove()) {
            removeCheckerFromPosition(position);
        }
        for (String position : checkersBoard.getCheckersToPlace().keySet()) {
            Checker checkerToPlace = checkersBoard.getCheckersToPlace().get(position);
            placeCheckerToPosition(position, checkerToPlace);
        }
        checkersBoard.getPositionsToRemove().clear();
        checkersBoard.getCheckersToPlace().clear();
    }

    public static void addCapturedCheckerImage(Allegiance allegiance) {
        if (allegiance == Allegiance.WHITE) {
            ImageIcon checkerImage = prepareCheckerIcon(
                    GuiConstants.WHITE_PIECE_IMG_PATH,
                    GuiConstants.CAPTURED_PIECE_PIXEL_SIZE
            );
            capturedCheckersImages[checkersBoard.getWhiteCapturedCheckersCounter()].setIcon(checkerImage);
        } else if (allegiance == Allegiance.BLACK) {
            ImageIcon checkerImage = prepareCheckerIcon(
                    GuiConstants.BLACK_PIECE_IMG_PATH,
                    GuiConstants.CAPTURED_PIECE_PIXEL_SIZE
            );
            capturedCheckersImages[31 - checkersBoard.getBlackCapturedCheckersCounter() - 1].setIcon(checkerImage);
        }

        checkersBoard.incrementCapturedCheckersCounter(allegiance);

        setScoreMessage();
    }

    public static boolean checkForGameOver() {
        /* Check for White win. */
        if (checkersBoard.whitePlays()) {
            checkersBoard.checkForWhiteWin();
            if (checkersBoard.getGameResult() == GameResult.WHITE_WIN) {
                String turnMessage = "Move number: "
                        + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". White wins!";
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
            checkersBoard.checkForBlackWin();
            if (checkersBoard.getGameResult() == GameResult.BLACK_WIN) {
                String turnMessage = "Move number: "
                        + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". Black wins!";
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
        if (checkersBoard.checkForNoCheckerCaptureDraw()) {
            int dialogResult = -1;

            if (!checkersBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
                    || !checkersBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK
                    || gameParameters.getGameMode() == GameMode.AI_VS_AI) {
                dialogResult = JOptionPane.showConfirmDialog(gui,
                        Constants.NO_CAPTURE_DRAW_MOVES_LIMIT +
                                " full moves have passed without a checker capture! Do you want to declare a draw?",
                        "Draw", JOptionPane.YES_NO_OPTION);
            }

            // System.out.println("dialogResult:" + dialogResult);
            if (dialogResult == JOptionPane.YES_OPTION) {
                checkersBoard.setGameResult(GameResult.NO_CAPTURE_DRAW);
                showDeclareDrawDialog();
                return true;
            }

        }


        // Three-fold repetition draw rule implementation.
        // This situation occurs when we end up with the same Checkers board 3 different times
        // at any time in the game, not necessarily successively.
        if (checkForThreefoldRepetitionDraw()) {
            int dialogResult = -1;

            if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI &&
                    (!checkersBoard.whitePlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.WHITE
                    || !checkersBoard.blackPlays() && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK)
                    || gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN
                    || gameParameters.getGameMode() == GameMode.AI_VS_AI) {
                dialogResult = JOptionPane.showConfirmDialog(gui,
                        "Threefold repetition of the same Checkers board has occurred! "
                                + "Do you want to declare a draw?", "Draw", JOptionPane.YES_NO_OPTION);
            }

            // System.out.println("dialogResult:" + dialogResult);
            if (dialogResult == JOptionPane.YES_OPTION) {
                checkersBoard.setGameResult(GameResult.THREEFOLD_REPETITION_DRAW);
                showDeclareDrawDialog();
                return true;
            }

        }

        return false;
    }

    public static boolean checkForThreefoldRepetitionDraw() {

        if (!halfMoveGameBoards.isEmpty()) {
            int N = halfMoveGameBoards.size();
            Checker[][] lastHalfMoveGameBoard = halfMoveGameBoards.get(N-1);
            int numOfRepeats = 0;
            for (int i = N-2; i >= 0; i--) {
                // Skip the last iteration, if the number of repeats found is less ore equal to 1.
                // Also, skip the second to last iteration, if the number of repeats found is 0.
                if (!(numOfRepeats <= 1 && i == 0 || numOfRepeats == 0 && i == 1)) {
                    // System.out.println("i: " + i);
                    Checker[][] otherHalfMoveGameBoard = halfMoveGameBoards.get(i);
                    if (Utilities.checkEqualGameBoards(lastHalfMoveGameBoard, otherHalfMoveGameBoard)) {
                        // System.out.println("i: " + i + ");
                        // ChessBoard.printChessBoard(lastHalfMoveGameBoard);
                        // ChessBoard.printChessBoard(otherHalfMoveGameBoard);
                        // System.out.println("numOfRepeats: " + numOfRepeats);
                        numOfRepeats++;
                        if (numOfRepeats == 3) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private static void showDeclareDrawDialog() {

        String turnMessage = "Move number: "
                + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
                + ". It is a draw.";
        turnTextPane.setText(turnMessage);

        int dialogResult = JOptionPane.showConfirmDialog(gui,
                "It is a draw! Start a new game?",
                "Draw", JOptionPane.YES_NO_OPTION);

        startNewGameOrNot(dialogResult);

    }

    private static void startNewGameOrNot(int dialogResult) {
        if (dialogResult == JOptionPane.YES_OPTION) {
            startNewGame();
        } else {
            if (undoItem != null) {
                undoItem.setEnabled(true);
            }
            if (redoItem != null) {
                redoItem.setEnabled(false);
            }
            disableCheckersBoardSquares();
        }
    }


    // Gets called after the human player makes a move. It makes a Minimax AI move.
    public static void aiMove(AI ai) {
        Move aiMove = ai.getNextMove(checkersBoard);
        System.out.println("aiMove: " + aiMove);
        // System.out.println("lastCapturedCheckerValue: " + checkersBoard.getLastCapturedCheckersValue());

        makeDisplayMove(aiMove);
        System.out.println("board value after aiMove -> " + checkersBoard.evaluate());

        isGameOver = checkForGameOver();
        // System.out.println("isGameOver: " + isGameOver);
        if (isGameOver) return;

        checkersBoard.setHalfMoveNumber(checkersBoard.getHalfMoveNumber() + 1);
        checkersBoard.setPlayer(!checkersBoard.getPlayer());

        setTurnMessage();
	    setScoreMessage();

        System.out.println();
        System.out.println(checkersBoard);
    }

    public static void playAiVsAi() {
        disableCheckersBoardSquares();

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
        undoCheckersBoards.push(new CheckersBoard(checkersBoard));

        // Push to the "undoCapturedCheckersImages" Stack.
        aiVsAiNewCapturedCheckersImages = new JLabel[31];
        for (int i = 0; i <= 30; i++) {
            aiVsAiNewCapturedCheckersImages[i] = new JLabel(capturedCheckersImages[i].getIcon());
        }
        undoCapturedCheckersImages.push(aiVsAiNewCapturedCheckersImages);

        // System.out.println("white plays: " + checkersBoard.whitePlays());
        aiMove(ai);
        halfMoveGameBoards.push(Utilities.copyGameBoard(checkersBoard.getGameBoard()));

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
                    button = checkersBoardSquares[NUM_OF_ROWS - 1 - row][NUM_OF_COLUMNS - 1 - column];
                    buttonColor = getColorByRowCol(NUM_OF_ROWS - 1 - row, NUM_OF_COLUMNS - 1 - column);
                } else {
                    button = checkersBoardSquares[row][column];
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

        // System.out.println("checkersBoardSquares.length: " + checkersBoardSquares.length);
        // System.out.println("checkersBoardSquares[0].length: " + checkersBoardSquares[0].length);

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI
                && gameParameters.getHumanPlayerAllegiance() == Allegiance.BLACK) {
            checkersBoardSquares[NUM_OF_ROWS - 1 - row][NUM_OF_COLUMNS - 1 - column].setIcon(checkerImage);
        } else {
            checkersBoardSquares[row][column].setIcon(checkerImage);
        }

        checkersBoard.getGameBoard()[row][column] = checker;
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
            checkersBoardSquares[NUM_OF_ROWS - 1 - row][NUM_OF_COLUMNS - 1 - column].setIcon(icon);
        } else {
            checkersBoardSquares[row][column].setIcon(icon);
        }

        checkersBoard.getGameBoard()[row][column] = new EmptyTile();
    }

    public static void redrawCheckersBoard() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                Checker checker = checkersBoard.getGameBoard()[i][j];
                String position = Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS);
                placeCheckerToPosition(position, checker);
            }
        }
    }

    public static void placeCheckersToStartingPositions() {
        checkersBoard.placeCheckersToStartingPositions(gameParameters.getNumOfCheckers());
        redrawCheckersBoard();

        halfMoveGameBoards.push(Utilities.copyGameBoard(checkersBoard.getGameBoard()));

        setTurnMessage();
    }

    public static void placeCheckersToCheckersBoard(CheckersBoard checkersBoard) {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                String checkerPosition = Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS);
                placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
            }
        }

        halfMoveGameBoards.push(Utilities.copyGameBoard(checkersBoard.getGameBoard()));

        setTurnMessage();
    }

    public static void placeCheckersToCheckersBoard(String position) {
        try {
            checkersBoard = PositionUtils.getCheckersBoardFromPosition(position);
        } catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage());
            System.exit(1);
        }

        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                String checkerPosition = Utilities.getPositionByRowCol(i, j, NUM_OF_ROWS);
                placeCheckerToPosition(checkerPosition, checkersBoard.getGameBoard()[i][j]);
            }
        }

        halfMoveGameBoards.push(Utilities.copyGameBoard(checkersBoard.getGameBoard()));

        setTurnMessage();
    }

    public static void makeCheckersBoardSquaresEmpty() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                // checkersBoardSquares[i][j].setEnabled(true);

                // Our checkers are 64x64 px in size, so we'll
                // 'fill this in' using a transparent icon.
                ImageIcon icon = new ImageIcon(new BufferedImage(GuiConstants.CHECKER_SQUARE_PIXEL_SIZE,
                        GuiConstants.CHECKER_SQUARE_PIXEL_SIZE, BufferedImage.TYPE_INT_ARGB));
                checkersBoardSquares[i][j].setIcon(icon);

                Color color = getColorByRowCol(i, j);
                checkersBoardSquares[i][j].setBackground(color);
                checkersBoardSquares[i][j].setOpaque(true);
                // checkersBoardSquares[i][j].setBorderPainted(false);

                checkersBoard.getGameBoard()[NUM_OF_ROWS - 1 - i][j] = new EmptyTile();
            }
        }
    }

    public static void enableCheckersBoardSquares() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                JButton button = checkersBoardSquares[i][j];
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

    public static void disableCheckersBoardSquares() {
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLUMNS; j++) {
                // checkersBoardSquares[i][j].setEnabled(false);
                ActionListener[] actionListeners = checkersBoardSquares[i][j].getActionListeners();
                if (actionListeners.length > 0) {
                    checkersBoardSquares[i][j].removeActionListener(actionListeners[0]);
                }
            }
        }
        buttonsEnabled = false;
    }

    public final void initializeGui() {
        // Set up the main GUI.
        // gui.setBorder(new EmptyBorder(0,0,0,0));
        gui.setLayout(new BoxLayout(gui, BoxLayout.Y_AXIS));

        initializeTurnTextPaneBar();

        initializeCheckersBoardPanel();
        initializeCheckersBoardSquareButtons();

        initializeCapturedCheckersPanel();
        initializeCapturedCheckersImages();
    }

    public static void main(String[] args) {
        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(TITLE);
        placeCheckersToStartingPositions();

        System.out.println(checkersBoard);
    }

}
