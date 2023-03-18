package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class HumanVsHumanTest {

	@Test
	public void testHumanVsHuman() {
		String title = "Human Vs Human Test";

		GUI gui = new GUI(title);

		gui.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);

		gui.startNewGame();

		while (true) ;
	}

}
