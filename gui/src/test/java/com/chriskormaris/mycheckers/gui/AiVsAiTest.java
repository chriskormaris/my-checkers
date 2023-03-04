package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class AiVsAiTest {

	@Test
	public void testAiVsAi() {
		String title = "AI Vs AI Test";

		GUI.create(title);

		GUI.newGameParameters.setGameMode(GameMode.AI_VS_AI);
		// GUI.newGameParameters.setAiType(AiType.RANDOM_AI);

		GUI.startNewGame();

		GUI.placeCheckersToStartingPositions();

		CheckersBoard.printCheckerBoard(GUI.checkersBoard.getGameBoard());

		GUI.playAiVsAi();

		System.out.println();

		System.out.println("*****************************");
		System.out.println();

		while (!GUI.checkersBoard.isTerminalState()) ;
	}

}
