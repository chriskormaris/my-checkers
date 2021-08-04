import checkers.CheckersBoard;
import checkers_gui.CheckersGUI;
import enumeration.AiType;
import enumeration.GameMode;
import org.junit.jupiter.api.Test;


class HumanVsRandomAiTest {

	@Test
	public void testHumanVsRandomAi() {
		String title = "Human Vs Random AI Test";

		@SuppressWarnings("unused")
		CheckersGUI cbg = new CheckersGUI(title);

		CheckersGUI.gameParameters.setGameMode(GameMode.HUMAN_VS_AI);
		CheckersGUI.gameParameters.setAiType(AiType.RANDOM_AI);

		CheckersGUI.restoreDefaultValues();

		CheckersGUI.placePiecesToCheckersBoard();

		// System.out.println("player: " + CheckersGUI.CheckersBoard.getPlayer());
		
		CheckersBoard.printCheckersBoard(CheckersGUI.checkersBoard.getGameBoard());

		System.out.println();

		System.out.println("*****************************");
		System.out.println();
		
		while (true);

	}

}
