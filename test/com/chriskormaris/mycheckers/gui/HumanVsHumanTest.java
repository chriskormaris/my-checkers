package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.Test;

import static com.chriskormaris.mycheckers.gui.CheckersGUI.checkersBoard;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.newGameParameters;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.placeCheckersToStartingPositions;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.startNewGame;


public class HumanVsHumanTest {

    @Test
    public void testHumanVsHuman() {
        String title = "Human Vs Human Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);

        startNewGame();

        placeCheckersToStartingPositions();

        // System.out.println("player: " + CheckerBoard.getPlayer());

        CheckersBoard.printCheckerBoard(checkersBoard.getGameBoard());

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true);
    }

}
