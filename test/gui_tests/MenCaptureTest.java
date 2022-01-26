package gui_tests;

import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.gui.CheckersGUI;
import org.junit.jupiter.api.Test;


class MenCaptureTest {

    @Test
    public void testManCapture() {
        String title = "Men Capture Test";

        @SuppressWarnings("unused")
        CheckersGUI cbg = new CheckersGUI(title);

        String startingPosition = "8/p1p1p1p1/8/p1p1p1p1/1P1P1P1P/P1P1P1P1/8/P1P1P1P1 w 0 1";
        // String startingPosition = "8/p1p1p1p1/8/p1p1k1p1/3P4/p1p1p1p1/8/8 w 0 1";

        CheckersGUI.placePiecesToStartingPositions(startingPosition);

        // System.out.println("player: " + CheckersGUI.CheckerBoard.getPlayer());

        CheckerBoard.printCheckerBoard(CheckersGUI.checkerBoard.getGameBoard());

        System.out.println();

        System.out.println("*****************************");
        System.out.println();

        while (true) ;

    }

}
