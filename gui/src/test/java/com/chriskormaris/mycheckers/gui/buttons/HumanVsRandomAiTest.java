package com.chriskormaris.mycheckers.gui.buttons;


import com.chriskormaris.mycheckers.api.enumeration.AiType;
import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class HumanVsRandomAiTest {

	@Test
	public void testHumanVsRandomAi() {
		String title = "Human vs Random AI Test";

		ButtonsGui buttonsGui = new ButtonsGui(title);

		buttonsGui.newGameParameters.setGameMode(GameMode.HUMAN_VS_AI);
		buttonsGui.newGameParameters.setAi1Type(AiType.RANDOM_AI);

		buttonsGui.startNewGame();

		while (true) ;
	}

}
