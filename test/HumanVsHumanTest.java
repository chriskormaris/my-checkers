import checkers.CheckersBoard;
import checkers_gui.CheckersGUI;
import enumeration.GameMode;
import org.junit.jupiter.api.Test;


class HumanVsHumanTest {

	@Test
	public void testHumanVsHuman() {
		String title = "Human Vs Human Test";

		@SuppressWarnings("unused")
		CheckersGUI cbg = new CheckersGUI(title);

		CheckersGUI.gameParameters.setGameMode(GameMode.HUMAN_VS_HUMAN);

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
