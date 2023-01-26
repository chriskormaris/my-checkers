package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;

import static com.chriskormaris.mycheckers.gui.GUI.checkersBoard;
import static com.chriskormaris.mycheckers.gui.GUI.newGameParameters;
import static com.chriskormaris.mycheckers.gui.GUI.placeCheckersToStartingPositions;
import static com.chriskormaris.mycheckers.gui.GUI.playAiVsAi;
import static com.chriskormaris.mycheckers.gui.GUI.startNewGame;


public class AiVsAiTest {

	@Test
	public void testAiVsAi() {
		String title = "AI Vs AI Test";

		@SuppressWarnings("unused")
		GUI gui = new GUI(title);

		newGameParameters.setGameMode(GameMode.AI_VS_AI);
		// newGameParameters.setAiType(AiType.RANDOM_AI);

		startNewGame();

		placeCheckersToStartingPositions();

		// System.out.println("player: " + CheckerBoard.getPlayer());

		CheckersBoard.printCheckerBoard(checkersBoard.getGameBoard());

		playAiVsAi();

		System.out.println();

		System.out.println("*****************************");
		System.out.println();

		while (!checkersBoard.isTerminalState()) ;
	}

}
