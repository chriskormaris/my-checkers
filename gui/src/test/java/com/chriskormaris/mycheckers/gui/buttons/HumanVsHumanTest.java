package com.chriskormaris.mycheckers.gui.buttons;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.gui.frame.ButtonsFrame;
import org.junit.jupiter.api.Test;


public class HumanVsHumanTest {

	@Test
	public void testHumanVsHuman() {
		String title = "Human vs Human Test";

		ButtonsFrame buttonsFrame = new ButtonsFrame(title);

		buttonsFrame.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);

		buttonsFrame.startNewGame();

		while (true) ;
	}

}
