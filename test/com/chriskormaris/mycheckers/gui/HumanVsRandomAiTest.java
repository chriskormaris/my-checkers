package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.Test;

import static com.chriskormaris.mycheckers.gui.CheckersGUI.checkerBoard;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.gameParameters;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.placeCheckersToStartingPositions;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.restoreDefaultValues;


public class HumanVsRandomAiTest {

    @Test
    public void testHumanVsRandomAi() {
        String title = "Human Vs Random AI Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        gameParameters.setGameMode(GameMode.HUMAN_VS_AI);
        gameParameters.setAi1Type(AiType.RANDOM_AI);

        restoreDefaultValues();

        placeCheckersToStartingPositions();

        // System.out.println("player: " + CheckerBoard.getPlayer());

        CheckerBoard.printCheckerBoard(checkerBoard.getGameBoard());

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true);

    }

}
