import checkers.CheckersBoard;
import checkers_gui.CheckersGUI;
import org.junit.jupiter.api.Test;


class KingCaptureTest {

	@Test
	public void testKingCapture() {
		String title = "King Capture Test";

		@SuppressWarnings("unused")
		CheckersGUI cbg = new CheckersGUI(title);

		// String startingPosition = "1k1k1k1k/k1k1k1k1/1k1k1k1k/8/8/K1K1K1K1/1K1K1K1K/K1K1K1K1 w 0 1";
		// String startingPosition = "8/k1k1k1k1/8/k1k1k1k1/1K1K1K1K/K1K1K1K1/8/K1K1K1K1 w 0 1";

		// String startingPosition = "8/k1k1k1k1/8/k1k1k1k1/1K1K1K1K/8/8/K1K1K1K1 w 0 1";
		// String startingPosition = "8/8/8/k1k1k1k1/1K1K1K1K/8/8/K1K1K1K1 w 0 1";

		// String startingPosition = "8/8/8/k1k1k1k1/8/K1K1K1K1/8/K1K1K1K1 w 0 1";
		// String startingPosition = "8/8/1k1k1k1k/8/8/K1K1K1K1/8/K1K1K1K1 w 0 1";
		// String startingPosition = "8/8/8/8/1k1k1k1k/K1K1K1K1/8/K1K1K1K1 w 0 1";

		// String startingPosition = "8/8/1k1k1k1k/8/1K1K1K1K/K1K1K1K1/8/K1K1K1K1 w 0 1";

		// String startingPosition = "8/m1m1m1m1/8/m1m1k1m1/3K4/m1m1m1m1/8/8 w 0 1";
		// String startingPosition = "8/m1m1m1m1/8/m1m1k1m1/3K4/m1m1m1m1/1m1m1m1m/8 w 0 1";
		// String startingPosition = "8/2K5/1m1m1m1m/m1m1k1m1/8/m1m1m1m1/8/8 w 0 1";
		// String startingPosition = "8/m1m1m1m1/8/m1m1m1m1/5K2/m1m1m1m1/8/8 w 0 1";

		String startingPosition = "7m/m1m1m3/5m2/m1m3m1/3K4/m1m1m1m1/8/8 w 0 1";
		// String startingPosition = "8/m1m1m1m1/5m2/m1m3m1/3K4/m1m1m1m1/8/8 w 0 1";

		// String startingPosition = "8/m1m1m1m1/1m1m1m1m/8/3K4/m1m1m1m1/1m1m1m1m/8 w 0 1";
		// String startingPosition = "8/m1m1m1m1/1m1m1m1m/8/5K2/m1m1m1m1/1m1m1m1m/8 w 0 1";

		// String startingPosition = "3K1m2/8/1m1M4/8/5m1m/M7/8/8 w 0 1";

		// String startingPosition = "3K4/4m3/5M2/8/5m1m/M7/8/8 w 0 1";

		CheckersGUI.placePiecesToCheckersBoard(startingPosition);

		// System.out.println("player: " + CheckersGUI.CheckersBoard.getPlayer());
		
		CheckersBoard.printCheckersBoard(CheckersGUI.checkersBoard.getGameBoard());

		System.out.println();

		System.out.println("*****************************");
		System.out.println();
		
		while (true);

	}

}
