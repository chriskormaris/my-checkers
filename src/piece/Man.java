package piece;

import java.util.*;

import checkers.CheckersBoard;
import enumeration.Allegiance;
import utility.Utilities;


public class Man extends CheckersPiece {

	public Man(Allegiance allegiance) {
		super(allegiance);
	}

	@Override
	public CheckersPiece makeCopy() {
		return new Man(super.getAllegiance());
	}
	
	@Override
	public Map<String, Set<String>> getNextAndCapturePositions(String initialPosition, CheckersBoard checkersBoard, boolean returnCovers) {
		// System.out.println("initialPosition: " + initialPosition);

		Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();


		// First, find the row && the column
		// that corresponds to the given initialPosition String.
		int row = Utilities.getRowFromPosition(initialPosition);
		int column = Utilities.getColumnFromPosition(initialPosition);
		CheckersPiece checkersPiece = checkersBoard.getGameBoard()[row][column];

		if (!(checkersPiece instanceof Man)) {
			return nextAndCapturePositions;
		}

		getDiagonalNoCapturePositions(nextAndCapturePositions, initialPosition, checkersBoard, returnCovers);
		// System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

		getDiagonalCapturePositions(nextAndCapturePositions, initialPosition, checkersBoard);
		// System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

		return nextAndCapturePositions;
	}

}
