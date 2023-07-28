package com.chriskormaris.mycheckers.gui.frame;

import com.chriskormaris.mycheckers.api.ai.AI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAI;
import com.chriskormaris.mycheckers.api.ai.MinimaxAlphaBetaPruningAI;
import com.chriskormaris.mycheckers.api.ai.RandomChoiceAI;
import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.Utilities;
import com.chriskormaris.mycheckers.gui.enumeration.GuiStyle;
import com.chriskormaris.mycheckers.gui.util.GameParameters;
import com.chriskormaris.mycheckers.gui.util.GuiConstants;
import com.chriskormaris.mycheckers.gui.util.GuiUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

public class CheckersFrame extends JFrame {

    public GameParameters gameParameters;
    public GameParameters newGameParameters;

    int width;
    int height;

    JPanel guiPanel;

    JToolBar tools;

    JPanel checkersPanel;
    JPanel capturedCheckersPanel;

    JTextPane turnTextPane;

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

    String savedFenPosition;

    // This variable is used for the implementation of "AI vs AI".
    boolean isGameOver;

    Map<String, Set<String>> nextAndCapturePositions;
    Set<String> hintPositions;

    JMenuItem undoItem;
    JMenuItem redoItem;
    JMenuItem exportFenPositionItem;
    JMenuItem saveCheckpointItem;
    JMenuItem loadCheckpointItem;

    // This variable is used for the implementation of "Human vs AI" game mode.
    AI ai;

    public CheckersFrame(String title) throws HeadlessException {
        super(title);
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
                ex2.printStackTrace();
            }
        }
    }

    void setTurnMessage() {
        if (checkersBoard.getHalfMoveNumber() == 1) {
            turnTextPane.setText(GuiConstants.FIRST_TURN_TEXT);
        } else {
            String turnMessage = "Turn: " + (int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2) + ". ";
            turnMessage += (checkersBoard.whitePlays()) ? "White plays." : "Black plays.";

            turnTextPane.setText(turnMessage);
        }
    }

    void setScoreMessage() {
        if (score > 0) {
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText("White: +" + score);
        } else if (score < 0) {
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText("Black: +" + (-score));
        } else {
            capturedCheckersImages[checkersBoard.getNumOfCheckers()].setText(GuiConstants.ZERO_SCORE_TEXT);
        }
    }

    void resetScore() {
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

    void initializeTurnTextPaneBar() {
        if (tools != null) {
            guiPanel.remove(tools);
        }

        tools = new JToolBar();
        tools.setFloatable(false);

        turnTextPane.setEditable(false);
        turnTextPane.setFocusable(false);
        GuiUtils.centerTextPaneAndMakeBold(turnTextPane);

        tools.add(turnTextPane);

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

    void initializeAI() {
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

}
