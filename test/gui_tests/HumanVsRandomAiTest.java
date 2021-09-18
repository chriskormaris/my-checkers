package gui_tests;

import checker_board.CheckerBoard;
import gui.CheckersGUI;
import enumeration.AiType;
import enumeration.GameMode;
import org.junit.jupiter.api.Test;


class HumanVsRandomAiTest {

    @Test
    public void testHumanVsRandomAi() {
        String title = "Human Vs Random AI Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        CheckersGUI.gameParameters.setGameMode(GameMode.HUMAN_VS_AI);
        CheckersGUI.gameParameters.setAiType(AiType.RANDOM_AI);

        CheckersGUI.restoreDefaultValues();

        CheckersGUI.placeCheckersToCheckerBoard();

        // System.out.println("player: " + CheckersGUI.CheckerBoard.getPlayer());

        CheckerBoard.printCheckerBoard(CheckersGUI.checkerBoard.getGameBoard());

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true) ;

    }

}
