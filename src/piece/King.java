package piece;

import checkers.CheckersBoard;
import enumeration.Allegiance;
import utility.Constants;
import utility.Utilities;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


public class King extends CheckersPiece {
	
	public King(Allegiance allegiance) {
		super(allegiance);
	}

	@Override
	public CheckersPiece makeCopy() {
		return new King(super.getAllegiance());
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

		if (!(checkersPiece instanceof King)) {
			return nextAndCapturePositions;
		}

		Map<String, Set<String>> nextNoCapturePositions = new HashMap<>();
		getDiagonalNoCapturePositions(nextNoCapturePositions, initialPosition, checkersBoard, returnCovers);
		// System.out.println("nextNoCapturePositions: " + nextNoCapturePositions);

		getDiagonalCapturePositions(nextAndCapturePositions, initialPosition, checkersBoard);
		// System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

		// Merge two HashMaps into one, keeping the values of the HashMap "nextAndCapturePositions",
		// where the keys are the same.
		Map<String, Set<String>> mergedNextPositions = new HashMap<>(nextNoCapturePositions);
		nextAndCapturePositions.forEach((key, value) -> mergedNextPositions.merge(key, value, (v1, v2) -> new HashSet<>(v2)));
		// System.out.println("mergedNextPositions: " + mergedNextPositions);

		// If the next position is after an opponent's piece position,
		// we should set all the opponent pieces to there as capture pieces.

		// Forward left positions.
		updateMergedNextPositions(mergedNextPositions, initialPosition, checkersBoard, Constants.FORWARD, Constants.LEFT);

		// Forward right positions.
		updateMergedNextPositions(mergedNextPositions, initialPosition, checkersBoard, Constants.FORWARD, Constants.RIGHT);

		// Backwards right positions.
		updateMergedNextPositions(mergedNextPositions, initialPosition, checkersBoard, Constants.BACKWARDS, Constants.RIGHT);

		// Backwards left positions.
		updateMergedNextPositions(mergedNextPositions, initialPosition, checkersBoard, Constants.BACKWARDS, Constants.LEFT);

		// System.out.println("mergedNextPositions: " + mergedNextPositions);
		return mergedNextPositions;
	}


	void updateMergedNextPositions(Map<String, Set<String>> mergedNextPositions, String initialPosition, CheckersBoard checkersBoard,
								   boolean forwardOrBackwards, boolean leftOrRight) {
		int row = Utilities.getRowFromPosition(initialPosition);
		int column = Utilities.getColumnFromPosition(initialPosition);

		int newColumn = 0;

		int counter = 1;
		List<Integer> is = null;
		if (forwardOrBackwards == Constants.FORWARD) {
			is = IntStream.range(row+1, checkersBoard.getNumOfRows()).boxed().collect(Collectors.toList());
		} else if (forwardOrBackwards == Constants.BACKWARDS) {
			is = IntStream.range(0, row).boxed().collect(Collectors.toList());
			Collections.reverse(is);
		}

		Set<String> capturePositions = new HashSet<>();
		for (Integer newRow : is) {

			if (leftOrRight == Constants.LEFT) {
				newColumn = column - counter;
				if (newColumn < 0) {
					break;
				}
			} else if (leftOrRight == Constants.RIGHT) {
				newColumn = column + counter;
				if (newColumn > checkersBoard.getNumOfColumns() - 1) {
					break;
				}
			}

			String newPosition = Utilities.getPositionByRowCol(newRow, newColumn);

			if (newRow < 0 || newRow > checkersBoard.getNumOfRows() - 1
				|| newColumn < 0 || newColumn > checkersBoard.getNumOfColumns() - 1) {
				return;
			}

			CheckersPiece currentCheckerPiece = checkersBoard.getGameBoard()[newRow][newColumn];
			if (this.getAllegiance() != currentCheckerPiece.getAllegiance()
					&& currentCheckerPiece.getAllegiance() != Allegiance.EMPTY) {
				capturePositions.add(newPosition);
			} else if (currentCheckerPiece.getAllegiance() == Allegiance.EMPTY
					&& mergedNextPositions.containsKey(newPosition)) {
				mergedNextPositions.put(newPosition, new HashSet<>(capturePositions));
			}
			counter++;
		}
	}

}
