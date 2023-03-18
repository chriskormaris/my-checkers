package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class HumanVsRandomAiTest {

	@Test
	public void testHumanVsRandomAi() {
		String title = "Human Vs Random AI Test";

		GUI gui = new GUI(title);

		gui.newGameParameters.setGameMode(GameMode.HUMAN_VS_AI);
		gui.newGameParameters.setAi1Type(AiType.RANDOM_AI);

		gui.startNewGame();

		while (true) ;
	}

}
