package com.chriskormaris.mycheckers.gui;


import com.chriskormaris.mycheckers.api.enumeration.GameMode;
import org.junit.jupiter.api.Test;


public class HumanVsHumanTest {

	@Test
	public void testHumanVsHuman() {
		String title = "Human Vs Human Test";

		GUI.create(title);

		GUI.newGameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);

		GUI.startNewGame();

		GUI.placeCheckersToStartingPositions();

		System.out.println(GUI.checkersBoard);

		System.out.println();

		System.out.println("*****************************");
		System.out.println();

		while (true) ;
	}

}
