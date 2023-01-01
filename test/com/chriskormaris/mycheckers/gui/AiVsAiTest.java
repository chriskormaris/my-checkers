package com.chriskormaris.mycheckers.gui;

import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.Test;


public class AiVsAiTest {

    @Test
    public void testAiVsAi() {
        String title = "AI Vs AI Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        CheckersGUI.gameParameters.setGameMode(GameMode.AI_VS_AI);
        // CheckersGUI.gameParameters.setAiType(AiType.RANDOM_AI);

        CheckersGUI.restoreDefaultValues();

        CheckersGUI.placeCheckersToStartingPositions();

        // System.out.println("player: " + CheckersGUI.CheckerBoard.getPlayer());

        CheckerBoard.printCheckerBoard(CheckersGUI.checkerBoard.getGameBoard());

        CheckersGUI.playAiVsAi();

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true) ;

    }

}
