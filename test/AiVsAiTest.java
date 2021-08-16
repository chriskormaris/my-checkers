import checkers_gui.CheckersGUI;
import checkers.CheckerBoard;
import enumeration.GameMode;
import org.junit.jupiter.api.Test;


class AiVsAiTest {

	@Test
	public void testAiVsAi() {
		String title = "AI Vs AI Test";

		@SuppressWarnings("unused")
		CheckersGUI cbg = new CheckersGUI(title);

		CheckersGUI.gameParameters.setGameMode(GameMode.AI_VS_AI);
		// CheckersGUI.gameParameters.setAiType(AiType.RANDOM_AI);

		CheckersGUI.restoreDefaultValues();

		CheckersGUI.placeCheckersToCheckersBoard();

		// System.out.println("player: " + CheckersGUI.CheckersBoard.getPlayer());
		
		CheckerBoard.printCheckersBoard(CheckersGUI.checkerBoard.getGameBoard());

		CheckersGUI.playAiVsAi();
		
		System.out.println();

		System.out.println("*****************************");
		System.out.println();
		
		while (true);

	}

}
