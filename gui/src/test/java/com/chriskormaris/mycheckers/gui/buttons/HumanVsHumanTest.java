package com.chriskormaris.mycheckers.gui.buttons;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class HumanVsHumanTest {

	@Test
	public void testHumanVsHuman() {
		String title = "Human vs Human Test";

		ButtonsGui buttonsGui = new ButtonsGui(title);

		buttonsGui.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);

		buttonsGui.startNewGame();

		while (true) ;
	}

}
