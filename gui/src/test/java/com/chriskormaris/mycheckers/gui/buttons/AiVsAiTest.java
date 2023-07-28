package com.chriskormaris.mycheckers.gui.buttons;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.gui.frame.ButtonsFrame;
import org.junit.jupiter.api.Test;


public class AiVsAiTest {

	@Test
	public void testAiVsAi() {
		String title = "AI vs AI Test";

		ButtonsFrame buttonsFrame = new ButtonsFrame(title);

		buttonsFrame.newGameParameters.setGameMode(GameMode.AI_VS_AI);
		// buttonsFrame.newGameParameters.setAi1Type(AiType.RANDOM_AI);

		buttonsFrame.startNewGame();
	}

}
