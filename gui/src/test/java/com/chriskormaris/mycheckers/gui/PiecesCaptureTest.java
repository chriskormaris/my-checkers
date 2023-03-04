package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import org.junit.jupiter.api.Test;


public class PiecesCaptureTest {

	@Test
	public void testPiecesCapture() {
		String title = "Pieces Capture Test";

		GUI.create(title);

		String fenPosition = "8/p1p1p1p1/8/p1p1p1p1/1P1P1P1P/P1P1P1P1/8/P1P1P1P1 w 0 1";
		// String fenPosition = "8/p1p1p1p1/8/p1p1k1p1/3P4/p1p1p1p1/8/8 w 0 1";

		GUI.placeCheckersToCheckersBoard(fenPosition);

		CheckersBoard.printCheckerBoard(GUI.checkersBoard.getGameBoard());

		System.out.println();

		System.out.println("*****************************");
		System.out.println();

		while (true) ;
	}

}
