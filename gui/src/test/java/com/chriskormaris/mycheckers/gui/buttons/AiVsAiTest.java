package com.chriskormaris.mycheckers.gui.buttons;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class AiVsAiTest {

	@Test
	public void testAiVsAi() {
		String title = "AI vs AI Test";

		ButtonsGui buttonsGui = new ButtonsGui(title);

		buttonsGui.newGameParameters.setGameMode(GameMode.AI_VS_AI);
		// gui.newGameParameters.setAiType(AiType.RANDOM_AI);

		buttonsGui.startNewGame();

		while (!buttonsGui.checkersBoard.isTerminalState()) ;
	}

}
