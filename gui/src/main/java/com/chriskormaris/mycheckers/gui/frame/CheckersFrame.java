package com.chriskormaris.mycheckers.gui.frame;

import com.chriskormaris.mycheckers.api.ai.AI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAlphaBetaPruningAI;
import com.chriskormaris.mycheckers.api.ai.RandomChoiceAI;
import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.enumeration.GameResult;
import com.chriskormaris.mycheckers.api.square.Square;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.FenUtils;
import com.chriskormaris.mycheckers.api.util.Utilities;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.GuiUtils;
import com.chriskormaris.mycheckers.gui.util.ResourceLoader;
import com.chriskormaris.mycheckers.gui.util.SoundUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static javax.swing.JOptionPane.PLAIN_MESSAGE;
import static javax.swing.JOptionPane.QUESTION_MESSAGE;

public abstract class CheckersFrame extends JFrame {

    public GameParameters gameParameters;
    public GameParameters newGameParameters;

    int width;
    int height;

    JPanel guiPanel;

    JToolBar tools;

    JPanel checkersPanel;
    JPanel capturedCheckersPanel;

    JTextPane moveTextPane;

    JButton undoButton;
    JButton redoButton;

    // 2 * checkersBoard.getNumOfCheckers() captured checkers at maximum,
    // plus 1 label for displaying the score.
    JLabel[] capturedCheckersImages;

    String startingPosition;
    String endingPosition;

    // The position (0, 0) of the "checkersBoard.getGameBoard()" is the lower left button
    // of the JButton array "checkersButtons".
    // The position (checkersBoard.getNumOfRows() - 1, 0) of the "checkersBoard.getGameBoard()" is the upper left button
    // of the JButton array "checkersButtons".
    CheckersBoard checkersBoard;

    int score;

    int whiteCapturedCheckersCounter;
    int blackCapturedCheckersCounter;

    // These deques of "CheckersBoard" objects are used to handle the "undo" and "redo" functionality.
    Deque<CheckersBoard> undoCheckersBoards;
    Deque<CheckersBoard> redoCheckersBoards;

    // The length of this array is 12 (or 8) elements.
    // The first 12 (or 8) elements represent White captured checkers and are capital chars.
    // The last 12 (or 8) elements represent Black captured checkers and are lowercase chars.
    // The elements could also be '-', which is a placeholder for future captured checkers.
    char[] capturedCheckers;

    // These deques of "char" arrays are used to handle the "undo" and "redo" functionality.
    Deque<char[]> undoCapturedCheckers;
    Deque<char[]> redoCapturedCheckers;

    String savedFenPosition;

    // This variable is used for the implementation of "AI vs AI".
    boolean isGameOver;

    boolean flipBoard;

    Map<String, Set<String>> nextAndCapturePositions;
    Set<String> nextPositions;

    JMenuItem undoItem;
    JMenuItem redoItem;
    JMenuItem exportFenPositionItem;
    JMenuItem saveCheckpointItem;
    JMenuItem loadCheckpointItem;

    // This variable is used for the implementation of "Human vs AI" game mode.
    AI ai;

    Timer whiteTimer;
    Timer blackTimer;
    int whiteElapsedSeconds;
    int blackElapsedSeconds;
    boolean timeUp;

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

    public CheckersFrame() {
        this(GuiConstants.TITLE);
    }

    public CheckersFrame(String title) throws HeadlessException {
        super(title);

        guiPanel = new JPanel();
        moveTextPane = new JTextPane();

        tools = new JToolBar();

        checkersBoard = new CheckersBoard();

        undoCheckersBoards = new ArrayDeque<>();
        redoCheckersBoards = new ArrayDeque<>();

        initializeCapturedCheckers();

        undoCapturedCheckers = new ArrayDeque<>();
        redoCapturedCheckers = new ArrayDeque<>();

        startingPosition = "";
        endingPosition = "";

        isGameOver = false;

        flipBoard = false;

        nextPositions = new HashSet<>();

        addMenus();

        super.setVisible(true);
        super.addKeyListener(undoRedoKeyListener);
    }

    private void addMenus() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem newGameItem = new JMenuItem("New Game");
        undoItem = new JMenuItem("Undo    Ctrl+Z");
        redoItem = new JMenuItem("Redo    Ctrl+Y");
        JMenuItem exportToGifItem = new JMenuItem("Export to .gif");
        JMenuItem settingsItem = new JMenuItem("Settings");
        JMenuItem importStartingFenPositionItem = new JMenuItem("Import Starting FEN Position");
        exportFenPositionItem = new JMenuItem("Export FEN Position to File");
        saveCheckpointItem = new JMenuItem("Save Checkpoint");
        loadCheckpointItem = new JMenuItem("Load Checkpoint");
        JMenuItem flipBoardItem = new JMenuItem("Flip Board");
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
            String exportedFenPositionFilename = (String) JOptionPane.showInputDialog(
                    this,
                    "Please type the name of the export file:",
                    "Export FEN Position",
                    QUESTION_MESSAGE,
                    null,
                    null,
                    "exported_FEN_position.txt"
            );

            if (exportedFenPositionFilename != null) {
                String currentPosition = FenUtils.getFenPositionFromCheckersBoard(checkersBoard);

                try (BufferedWriter bw = new BufferedWriter(new FileWriter(exportedFenPositionFilename))) {
                    bw.write(currentPosition + "\n");
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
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

        flipBoardItem.addActionListener(e -> {
            flipBoard = !flipBoard;

            guiPanel.removeAll();
            initializeGUI();

            guiPanel.revalidate();
            guiPanel.repaint();
            super.paint(getGraphics());
            super.repaint();

            redrawCheckersBoard();
            super.revalidate();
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
                    "<html>A traditional Checkers game implementation using Minimax AI.<br>"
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
                throw new RuntimeException(ex);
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
        fileMenu.add(flipBoardItem);
        fileMenu.add(exitItem);

        helpMenu.add(howToPlayItem);
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        super.setJMenuBar(menuBar);
    }

    void configureGuiStyle() {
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
                throw new RuntimeException(ex2);
            }
        }
    }

    void setMoveText() {
        if (checkersBoard.getHalfMoveNumber() == 1) {
            moveTextPane.setText(GuiConstants.FIRST_MOVE_TEXT);
        } else {
            String moveText = "Move: " + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". ";
            moveText += (checkersBoard.whitePlays()) ? "White plays." : "Black plays.";

            moveTextPane.setText(moveText);
        }
    }

    void setScoreAndTimeText() {
        String text;
        if (score > 0) {
            text = "White: +" + score;
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText(text);
        } else if (score < 0) {
            text = "Black: +" + (-score);
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText(text);
        } else {
            text = GuiConstants.ZERO_SCORE_TEXT;
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText(text);
        }

        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_HUMAN && gameParameters.isEnableTimeLimit()) {
            int whiteRemainingSeconds = gameParameters.getTimeLimitSeconds() - whiteElapsedSeconds;
            text += ", White time: " + whiteRemainingSeconds + "''";
            int blackRemainingSeconds = gameParameters.getTimeLimitSeconds() - blackElapsedSeconds;
            text += ", Black time: " + blackRemainingSeconds + "''";
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText(text);
        }
    }

    void resetScore() {
        score = 0;
        for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
            for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
                String position = checkersBoard.getPositionByRowCol(i, j);
                Square square = checkersBoard.getCheckerFromPosition(position);

                if (square.isWhite()) {
                    score += Utilities.getCheckerValue(square);
                } else if (square.isBlack()) {
                    score -= Utilities.getCheckerValue(square);
                }
            }
        }
    }

    void initializeMoveTextPaneBar() {
        if (tools != null) {
            guiPanel.remove(tools);
        }

        tools = new JToolBar();
        tools.setFloatable(false);

        undoButton = new JButton("Undo");
        undoButton.setFocusable(false);
        undoButton.setEnabled(false);
        undoButton.addActionListener(e -> {
            undo();
            saveCheckpointItem.setEnabled(true);
        });
        tools.add(undoButton);

        moveTextPane.setEditable(false);
        moveTextPane.setFocusable(false);
        GuiUtils.centerTextPaneAndMakeBold(moveTextPane);
        tools.add(moveTextPane);

        redoButton = new JButton("Redo");
        redoButton.setFocusable(false);
        redoButton.setEnabled(false);
        redoButton.addActionListener(e -> redo());
        tools.add(redoButton);

        guiPanel.add(tools, BorderLayout.NORTH);
    }

    void exportToGif() {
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

    void initializeCapturedCheckersPanel() {
        if (capturedCheckersPanel != null) {
            guiPanel.remove(capturedCheckersPanel);
        }
        capturedCheckersPanel = new JPanel();
        guiPanel.add(capturedCheckersPanel, BorderLayout.SOUTH);
    }

    void initializeCapturedCheckersImages() {
        capturedCheckersImages = new JLabel[2 * checkersBoard.getNumOfCheckers() + 1];

        // Create the captured checkers icons.
        for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers() + 1; i++) {
            capturedCheckersImages[i] = new JLabel();

            if (i == checkersBoard.getNumOfCheckers()) {
                capturedCheckersImages[i].setText(GuiConstants.ZERO_SCORE_TEXT);
            } else {
                capturedCheckersImages[i].setText(" ");
            }

            capturedCheckersPanel.add(capturedCheckersImages[i]);
        }
    }

    void resetCapturedCheckersPanel() {
        initializeCapturedCheckersPanel();
        initializeCapturedCheckersImages();
        whiteCapturedCheckersCounter = 0;
        blackCapturedCheckersCounter = 0;
        for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers(); i++) {
            char symbol = capturedCheckers[i];
            if (symbol != '-') {
                Square square = Utilities.getChecker(symbol);
                addCapturedCheckerImage(square.getAllegiance());
            }
        }
    }

    void updateCapturedCheckers(Allegiance allegiance) {
        if (allegiance.isWhite()) {
            int index = Math.min(whiteCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
            capturedCheckers[index] = Constants.WHITE_MAN_CHAR;
        } else if (allegiance.isBlack()) {
            int index = Math.min(blackCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
            index = 2 * checkersBoard.getNumOfCheckers() - index - 1;
            capturedCheckers[index] = Constants.BLACK_MAN_CHAR;
        }
    }

    void addCapturedCheckerImage(Allegiance allegiance) {
        if (allegiance.isWhite()) {
            ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(
                    GuiConstants.WHITE_MAN_IMG_PATH,
                    GuiConstants.CAPTURED_CHECKER_PIXEL_SIZE
            );
            int index = Math.min(whiteCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
            capturedCheckersImages[index].setIcon(checkerImage);
        } else if (allegiance.isBlack()) {
            ImageIcon checkerImage = GuiUtils.prepareCheckerIcon(
                    GuiConstants.BLACK_MAN_IMG_PATH,
                    GuiConstants.CAPTURED_CHECKER_PIXEL_SIZE
            );
            int index = Math.min(blackCapturedCheckersCounter, checkersBoard.getNumOfCheckers() - 1);
            index = 2 * checkersBoard.getNumOfCheckers() - index;
            capturedCheckersImages[index].setIcon(checkerImage);
        }

        incrementCapturedCheckersCounter(allegiance);

        setScoreAndTimeText();
    }

    void incrementCapturedCheckersCounter(Allegiance allegiance) {
        if (allegiance.isWhite()) {
            whiteCapturedCheckersCounter++;
        } else if (allegiance.isBlack()) {
            blackCapturedCheckersCounter++;
        }
    }

    void initializeCapturedCheckers() {
        capturedCheckers = new char[2 * checkersBoard.getNumOfCheckers()];
        for (int i = 0; i < 2 * checkersBoard.getNumOfCheckers(); i++) {
            capturedCheckers[i] = '-';
        }
    }

    void initializeAI() {
        if (gameParameters.getGameMode() == GameMode.HUMAN_VS_AI) {
            if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
                if (gameParameters.getHumanAllegiance().isWhite()) {
                    ai = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.BLACK);
                } else if (gameParameters.getHumanAllegiance().isBlack()) {
                    ai = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
                }
            } else if (gameParameters.getAi1Type() == AiType.MINIMAX_ALPHA_BETA_PRUNING_AI) {
                if (gameParameters.getHumanAllegiance().isWhite()) {
                    ai = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.BLACK);
                } else if (gameParameters.getHumanAllegiance().isBlack()) {
                    ai = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
                }
            } else if (gameParameters.getAi1Type() == AiType.RANDOM_AI) {
                if (gameParameters.getHumanAllegiance().isWhite()) {
                    ai = new RandomChoiceAI(Constants.BLACK);
                } else if (gameParameters.getHumanAllegiance().isBlack()) {
                    ai = new RandomChoiceAI(Constants.WHITE);
                }
            }
        }
    }

    void aiMove(AI ai) {
        Move aiMove = ai.getNextMove(checkersBoard);
        System.out.println("aiMove: " + aiMove);

        makeDisplayMove(aiMove);
        System.out.println("board value after aiMove -> " + checkersBoard.evaluate());

        if (gameParameters.isEnableSounds()) {
            if (checkersBoard.isCapture()) {
                SoundUtils.playCaptureSound();
            } else {
                SoundUtils.playMoveSound();
            }
        }

        if (!checkForGameOver()) {
            setMoveText();
        }
    }

    void playAiVsAi() {
        AI ai1;
        if (gameParameters.getAi1Type() == AiType.MINIMAX_AI) {
            ai1 = new MinimaxAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
        } else if (gameParameters.getAi1Type() == AiType.MINIMAX_ALPHA_BETA_PRUNING_AI) {
            ai1 = new MinimaxAlphaBetaPruningAI(gameParameters.getAi1MaxDepth(), Constants.WHITE);
        } else {
            ai1 = new RandomChoiceAI(Constants.WHITE);
        }

        AI ai2;
        if (gameParameters.getAi2Type() == AiType.MINIMAX_AI) {
            ai2 = new MinimaxAI(gameParameters.getAi2MaxDepth(), Constants.BLACK);
        } else if (gameParameters.getAi2Type() == AiType.MINIMAX_ALPHA_BETA_PRUNING_AI) {
            ai2 = new MinimaxAlphaBetaPruningAI(gameParameters.getAi2MaxDepth(), Constants.BLACK);
        } else {
            ai2 = new RandomChoiceAI(Constants.BLACK);
        }

        while (!isGameOver) {
            System.out.println(moveTextPane.getText());
            aiVsAiMove(ai1);

            if (!isGameOver) {
                System.out.println(moveTextPane.getText());

                try {
                    Thread.sleep(GuiConstants.AI_MOVE_DELAY_MILLISECONDS);
                } catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }

                aiVsAiMove(ai2);
            }

            if (!isGameOver) {
                try {
                    Thread.sleep(GuiConstants.AI_MOVE_DELAY_MILLISECONDS);
                } catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }

        if (undoItem != null) {
            undoItem.setEnabled(true);
            undoButton.setEnabled(true);
        }
    }

    void aiVsAiMove(AI ai) {
        aiMove(ai);

        super.revalidate();
        super.paint(super.getGraphics());
    }

    Color getColorByRowCol(int row, int column) {
        if ((row + column) % 2 == 0) {
            return gameParameters.getWhiteSquareColor();
        } else {
            return gameParameters.getBlackSquareColor();
        }
    }

    boolean checkForGameOver() {
        checkersBoard.checkForTerminalState();
        if (checkersBoard.getGameResult() == GameResult.NONE) return false;

        /* Check for White win. */
        if (checkersBoard.blackPlays()) {
            if (checkersBoard.getGameResult() == GameResult.WHITE_WIN) {
                String moveText = "Move number: "
                        + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". White wins!";
                moveTextPane.setText(moveText);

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
            if (checkersBoard.getGameResult() == GameResult.BLACK_WIN) {
                String moveText = "Move number: "
                        + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". Black wins!";
                moveTextPane.setText(moveText);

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
        if (checkersBoard.getGameResult() == GameResult.UNCONDITIONAL_NO_CAPTURE_DRAW) {
            String moveText = "Move number: "
                    + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
                    + ". It is a draw.";
            moveTextPane.setText(moveText);

            int dialogResult = JOptionPane.showConfirmDialog(
                    this,
                    "It is a draw! 75 moves have been played without a checker capture! Start a new game?",
                    "Draw",
                    JOptionPane.YES_NO_OPTION
            );

            startNewGameOrNot(dialogResult);

            return true;
        }

        // 50 full-moves without a checker capture Draw implementation.
        if (checkersBoard.getGameResult() == GameResult.CONDITIONAL_NO_CAPTURE_DRAW) {
            int dialogResult = JOptionPane.CLOSED_OPTION;

            // In the HUMAN_VS_AI mode, show the draw dialog, only if the AI has just made a move.
            if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
                    || (checkersBoard.blackPlays() && gameParameters.getHumanAllegiance().isWhite()
                    || checkersBoard.whitePlays() && gameParameters.getHumanAllegiance().isBlack())) {
                dialogResult = JOptionPane.showConfirmDialog(
                        this,
                        "50 moves have been played without a checker capture! Do you want to declare a draw?",
                        "Draw", JOptionPane.YES_NO_OPTION
                );
            }

            if (dialogResult == JOptionPane.YES_OPTION) {
                showDeclareDrawDialog();
                return true;
            } else {
                checkersBoard.setGameResult(GameResult.NONE);
                return false;
            }
        }

        // Five-fold repetition draw rule implementation.
        // This situation occurs when we end up with the same Checkers board 5 different times
        // at any time in the game, not necessarily successively.
        if (checkersBoard.getGameResult() == GameResult.FIVEFOLD_REPETITION_DRAW) {
            String moveText = "Move number: "
                    + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
                    + ". It is a draw.";
            moveTextPane.setText(moveText);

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

        // Three-fold repetition draw rule implementation.
        // This situation occurs when we end up with the same Checkers board 3 different times
        // at any time in the game, not necessarily successively.
        if (checkersBoard.getGameResult() == GameResult.THREEFOLD_REPETITION_DRAW) {
            int dialogResult = JOptionPane.CLOSED_OPTION;

            // In the HUMAN_VS_AI mode, show the draw dialog, only if the AI has just made a move.
            if (gameParameters.getGameMode() != GameMode.HUMAN_VS_AI
                    || (checkersBoard.blackPlays() && gameParameters.getHumanAllegiance().isWhite()
                    || checkersBoard.whitePlays() && gameParameters.getHumanAllegiance().isBlack())) {
                dialogResult = JOptionPane.showConfirmDialog(
                        this,
                        "Threefold repetition of the same Checkers board has occurred! "
                                + "Do you want to declare a draw?",
                        "Draw",
                        JOptionPane.YES_NO_OPTION
                );
            }

            if (dialogResult == JOptionPane.YES_OPTION) {
                showDeclareDrawDialog();
                return true;
            } else {
                checkersBoard.setGameResult(GameResult.NONE);
                return false;
            }
        }

        return false;
    }

    private void showDeclareDrawDialog() {
        String moveText = "Move number: "
                + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2)
                + ". It is a draw.";
        moveTextPane.setText(moveText);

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
            if (!undoCheckersBoards.isEmpty() && undoItem != null) {
                undoItem.setEnabled(true);
                undoButton.setEnabled(true);
            }
            if (redoItem != null) {
                redoItem.setEnabled(false);
                redoButton.setEnabled(false);
            }
            if (exportFenPositionItem != null) {
                exportFenPositionItem.setEnabled(false);
            }
            if (saveCheckpointItem != null) {
                saveCheckpointItem.setEnabled(false);
            }

            disableCheckersPanelClicks();
        }
    }

    void initializeTimers() {
        if (whiteTimer == null) {
            whiteTimer = new Timer(1000, e -> {
                if (checkersBoard.whitePlays() && !checkersBoard.isTerminalState() && !timeUp) {
                    if (gameParameters.getTimeLimitSeconds() - whiteElapsedSeconds == 0) {
                        timeUp = true;
                        whiteTimer.stop();
                        int dialogResult = JOptionPane.showConfirmDialog(
                                this,
                                "Time is up! Black wins! Start a new game?",
                                "Out of Time",
                                JOptionPane.YES_NO_OPTION
                        );
                        startNewGameOrNot(dialogResult);
                    } else {
                        whiteElapsedSeconds++;
                        setScoreAndTimeText();
                    }
                }
            });
            whiteTimer.start();
        } else {
            whiteTimer.restart();
        }

        if (blackTimer == null) {
            blackTimer = new Timer(1000, e -> {
                if (checkersBoard.blackPlays() && !checkersBoard.isTerminalState() && !timeUp) {
                    if (gameParameters.getTimeLimitSeconds() - blackElapsedSeconds == 0) {
                        timeUp = true;
                        blackTimer.stop();
                        int dialogResult = JOptionPane.showConfirmDialog(
                                this,
                                "Time is up! White wins! Start a new game?",
                                "Out of Time",
                                JOptionPane.YES_NO_OPTION
                        );
                        startNewGameOrNot(dialogResult);
                    } else {
                        blackElapsedSeconds++;
                        setScoreAndTimeText();
                    }
                }
            });
            blackTimer.start();
        } else {
            blackTimer.restart();
        }
    }

    abstract void initializeGUI();

    abstract void redrawCheckersBoard();

    abstract void initializeCheckersPanel();

    abstract void undo();

    abstract void redo();

    abstract void startNewGame();

    abstract void startNewGame(String fenPosition);

    void restoreDefaultValues() {
        restoreDefaultValues(Constants.DEFAULT_STARTING_FEN_POSITION);
    }

    abstract void restoreDefaultValues(String fenPosition);

    abstract void makeDisplayMove(Move move);

    abstract void showNextPositions(Square square);

    abstract void hideNextPositions();

    abstract void placeCheckerToPosition(String position, Square square);

    abstract void removeCheckerFromPosition(String position);

    abstract void placeCheckersToCheckersBoard(CheckersBoard checkersBoard);

    abstract void placeCheckersToCheckersBoard(String fenPosition);

    abstract void disableCheckersPanelClicks();

}
