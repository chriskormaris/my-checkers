package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class AiVsAiTest {

	@Test
	public void testAiVsAi() {
		String title = "AI Vs AI Test";

		GUI gui = new GUI(title);

		gui.newGameParameters.setGameMode(GameMode.AI_VS_AI);
		// gui.newGameParameters.setAiType(AiType.RANDOM_AI);

		gui.startNewGame();

		while (!gui.checkersBoard.isTerminalState()) ;
	}

}
