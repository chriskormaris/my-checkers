package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class HumanVsRandomAiTest {

	@Test
	public void testHumanVsRandomAi() {
		String title = "Human Vs Random AI Test";

		GUI.create(title);

		GUI.newGameParameters.setGameMode(GameMode.HUMAN_VS_AI);
		GUI.newGameParameters.setAi1Type(AiType.RANDOM_AI);

		GUI.startNewGame();

		GUI.placeCheckersToStartingPositions();

		CheckersBoard.printCheckerBoard(GUI.checkersBoard.getGameBoard());

		System.out.println();

		System.out.println("*****************************");
		System.out.println();

		while (true) ;
	}

}
