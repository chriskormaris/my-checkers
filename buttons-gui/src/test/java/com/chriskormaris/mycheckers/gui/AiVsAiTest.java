package com.chriskormaris.mycheckers.gui;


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

		while (!GUI.checkersBoard.isTerminalState()) ;
	}

}
