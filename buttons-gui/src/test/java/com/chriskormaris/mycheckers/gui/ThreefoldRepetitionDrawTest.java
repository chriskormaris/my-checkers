package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class ThreefoldRepetitionDrawTest {

	@Test
	public void testThreefoldRepetition() {
		String title = "Threefold Repetition Test";

		GUI gui = new GUI(title);

		gui.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);
		gui.startNewGame();

		String fenPosition = "8/8/3k4/8/8/4K3/8/8 w 0 1";

		gui.startNewGame(fenPosition);

		while (true) ;
	}

}
