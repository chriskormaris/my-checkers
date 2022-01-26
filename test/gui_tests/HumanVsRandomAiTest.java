package gui_tests;

import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.gui.CheckersGUI;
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

        CheckersGUI.placeCheckersToStartingPositions();

        // System.out.println("player: " + CheckersGUI.CheckerBoard.getPlayer());

        CheckerBoard.printCheckerBoard(CheckersGUI.checkerBoard.getGameBoard());

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true) ;

    }

}
