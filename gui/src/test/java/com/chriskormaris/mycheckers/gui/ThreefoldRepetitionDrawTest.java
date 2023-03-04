package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class ThreefoldRepetitionDrawTest {

	@Test
	public void testThreefoldRepetition() {
		String title = "Threefold Repetition Test";

		GUI.create(title);

		GUI.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);
		GUI.startNewGame();

		String fenPosition = "8/8/3k4/8/8/4K3/8/8 w 0 1";

		GUI.placeCheckersToCheckersBoard(fenPosition);

		CheckersBoard.printCheckerBoard(GUI.checkersBoard.getGameBoard());

		System.out.println();

		System.out.println("*****************************");
		System.out.println();

		while (true) ;
	}

}
