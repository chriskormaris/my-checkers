package com.chriskormaris.mycheckers.gui.buttons;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import com.chriskormaris.mycheckers.gui.frame.ButtonsFrame;
import org.junit.jupiter.api.Test;


class ThreefoldRepetitionDrawTest {

	@Test
	void testThreefoldRepetition() {
		String title = "Threefold Repetition Test";

		ButtonsFrame buttonsFrame = new ButtonsFrame(title);

		buttonsFrame.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);
		buttonsFrame.newGameParameters.setEnableTimeLimit(false);
		buttonsFrame.startNewGame();

		String fenPosition = "8/8/3k4/8/8/4K3/8/8 w 0 1";

		buttonsFrame.startNewGame(fenPosition);

		while (true) ;
	}

}
