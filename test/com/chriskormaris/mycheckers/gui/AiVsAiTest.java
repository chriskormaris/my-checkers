package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.Test;

import static com.chriskormaris.mycheckers.gui.CheckersGUI.checkerBoard;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.gameParameters;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.placeCheckersToStartingPositions;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.playAiVsAi;
import static com.chriskormaris.mycheckers.gui.CheckersGUI.restoreDefaultValues;


public class AiVsAiTest {

    @Test
    public void testAiVsAi() {
        String title = "AI Vs AI Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        gameParameters.setGameMode(GameMode.AI_VS_AI);
        // gameParameters.setAiType(AiType.RANDOM_AI);

        restoreDefaultValues();

        placeCheckersToStartingPositions();

        // System.out.println("player: " + CheckerBoard.getPlayer());

        CheckerBoard.printCheckerBoard(checkerBoard.getGameBoard());

        playAiVsAi();

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true);

    }

}
