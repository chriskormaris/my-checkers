package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.Test;

import static com.chriskormaris.mycheckers.gui.CheckersGUI.checkersBoard;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.newGameParameters;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.placeCheckersToCheckersBoard;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.startNewGame;


public class KingCaptureTest {

    @Test
    public void testKingCapture() {
        String title = "King Capture Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);
        startNewGame();

        // String startingPosition = "1k1k1k1k/k1k1k1k1/1k1k1k1k/8/8/K1K1K1K1/1K1K1K1K/K1K1K1K1 w 0 1";
        // String startingPosition = "8/k1k1k1k1/8/k1k1k1k1/1K1K1K1K/K1K1K1K1/8/K1K1K1K1 w 0 1";

        // String startingPosition = "8/k1k1k1k1/8/k1k1k1k1/1K1K1K1K/8/8/K1K1K1K1 w 0 1";
        // String startingPosition = "8/8/8/k1k1k1k1/1K1K1K1K/8/8/K1K1K1K1 w 0 1";

        // String startingPosition = "8/8/8/k1k1k1k1/8/K1K1K1K1/8/K1K1K1K1 w 0 1";
        // String startingPosition = "8/8/1k1k1k1k/8/8/K1K1K1K1/8/K1K1K1K1 w 0 1";
        // String startingPosition = "8/8/8/8/1k1k1k1k/K1K1K1K1/8/K1K1K1K1 w 0 1";

        // String startingPosition = "8/8/1k1k1k1k/8/1K1K1K1K/K1K1K1K1/8/K1K1K1K1 w 0 1";

        String startingPosition = "8/p1p1p1p1/8/p1p1k1p1/3K4/p1p1p1p1/8/8 w 0 1";
        // String startingPosition = "8/p1p1p1p1/8/p1p1k1p1/3K4/p1p1p1p1/1p1p1p1p/8 w 0 1";
        // String startingPosition = "8/2K5/1p1p1p1p/p1p1k1p1/8/p1p1p1p1/8/8 w 0 1";
        // String startingPosition = "8/p1p1p1p1/8/p1p1p1p1/5K2/p1p1p1p1/8/8 w 0 1";

        // String startingPosition = "7p/p1p1p3/5p2/p1p3p1/3K4/p1p1p1p1/8/8 w 0 1";
        // String startingPosition = "8/p1p1p1p1/5p2/p1p3p1/3K4/p1p1p1p1/8/8 w 0 1";

        // String startingPosition = "8/p1p1p1p1/1p1p1p1p/8/3K4/p1p1p1p1/1p1p1p1p/8 w 0 1";
        // String startingPosition = "8/p1p1p1p1/1p1p1p1p/8/5K2/p1p1p1p1/1p1p1p1p/8 w 0 1";

        // String startingPosition = "3K1p2/8/1p1P4/8/5p1p/P7/8/8 w 0 1";

        // String startingPosition = "3K4/4p3/5P2/8/5p1p/P7/8/8 w 0 1";

        // String startingPosition = "8/8/8/6P1/8/2p5/8/k7 w 0 1";
        // String startingPosition = "8/8/5p2/8/8/2P5/8/K7 w 0 1";
        // String startingPosition = "8/8/8/6k1/8/2P5/8/K7 w 0 1";

        placeCheckersToCheckersBoard(startingPosition);

        // System.out.println("player: " + CheckerBoard.getPlayer());

        CheckersBoard.printCheckerBoard(checkersBoard.getGameBoard());

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true);
    }

}
