import checkers.CheckersBoard;
import checkers_gui.CheckersGUI;
import enumeration.AiType;
import enumeration.GameMode;
import org.junit.jupiter.api.Test;


class MenCaptureTest {

	@Test
	public void testManCapture() {
		String title = "Man Capture Test";

		@SuppressWarnings("unused")
		CheckersGUI cbg = new CheckersGUI(title);

		// String startingPosition = "8/m1m1m1m1/8/m1m1m1m1/1M1M1M1M/M1M1M1M1/8/M1M1M1M1 w 0 1";
		// TODO: bug when Man is promoted to King! It disappears!
		String startingPosition = "8/m1m1m1m1/8/m1m1k1m1/3M4/m1m1m1m1/8/8 w 0 1";

		CheckersGUI.placePiecesToCheckersBoard(startingPosition);

		// System.out.println("player: " + CheckersGUI.CheckersBoard.getPlayer());
		
		CheckersBoard.printCheckersBoard(CheckersGUI.checkersBoard.getGameBoard());

		System.out.println();

		System.out.println("*****************************");
		System.out.println();
		
		while (true);

	}

}
