package com.chriskormaris.mycheckers.api.square;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.Utilities;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class King extends Checker {

	public King(Allegiance allegiance) {
		super(allegiance);
	}

	@Override
	public Map<String, Set<String>> getNextAndCapturePositions(String startingPosition, CheckersBoard checkersBoard) {
		Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();

		// First, find the row && the column
		// that corresponds to the given startingPosition String.
		int row = checkersBoard.getRowFromPosition(startingPosition);
		int column = checkersBoard.getColumnFromPosition(startingPosition);
		Square king = checkersBoard.getGameBoard()[row][column];

		if (!king.isKing()) {
			return nextAndCapturePositions;
		}

		Map<String, Set<String>> nextNoCapturePositions = new HashMap<>();
		getDiagonalNoCapturePositions(nextNoCapturePositions, startingPosition, checkersBoard);

		getDiagonalCapturePositions(nextAndCapturePositions, startingPosition, checkersBoard);

		// Merge two HashMaps into one, keeping the values of the HashMap "nextAndCapturePositions",
		// where the keys are the same.
		Map<String, Set<String>> mergedNextPositions = new HashMap<>(nextNoCapturePositions);
		nextAndCapturePositions.forEach(
				(key, value) -> mergedNextPositions.merge(key, value, (v1, v2) -> new HashSet<>(v2))
		);

		// If the next position is after an opponent's checker position,
		// we should set all the opponent checkers to there as capture checkers.

		// Forward left positions.
		updateMergedNextPositions(
				mergedNextPositions,
				startingPosition,
				checkersBoard,
				Constants.FORWARD,
				Constants.LEFT
		);

		// Forward right positions.
		updateMergedNextPositions(
				mergedNextPositions,
				startingPosition,
				checkersBoard,
				Constants.FORWARD,
				Constants.RIGHT
		);

		// Backward right positions.
		updateMergedNextPositions(
				mergedNextPositions,
				startingPosition,
				checkersBoard,
				Constants.BACKWARD,
				Constants.RIGHT
		);

		// Backward left positions.
		updateMergedNextPositions(
				mergedNextPositions,
				startingPosition,
				checkersBoard,
				Constants.BACKWARD,
				Constants.LEFT
		);

		return mergedNextPositions;
	}

	void updateMergedNextPositions(
			Map<String, Set<String>> mergedNextPositions,
			String startingPosition,
			CheckersBoard checkersBoard,
			boolean forwardOrBackward,
			boolean leftOrRight
	) {
		int row = checkersBoard.getRowFromPosition(startingPosition);
		int column = checkersBoard.getColumnFromPosition(startingPosition);

		int newColumn = 0;
		int previousNewRow = 0;
		int previousNewColumn = 0;

		int counter = 1;

		List<Integer> is;
		if (forwardOrBackward == Constants.FORWARD) {
			is = Utilities.intRange(0, row);
			Collections.reverse(is);
		} else {
			is = Utilities.intRange(row + 1, checkersBoard.getNumOfRows());
		}

		Set<String> capturePositions = new HashSet<>();
		for (Integer newRow : is) {

			if (forwardOrBackward == Constants.FORWARD) {
				previousNewRow = newRow + 1;
				if (previousNewRow > checkersBoard.getNumOfRows() - 1) {
					previousNewRow = checkersBoard.getNumOfRows() - 1;
				}
			} else if (forwardOrBackward == Constants.BACKWARD) {
				previousNewRow = newRow - 1;
				if (previousNewRow < 0) {
					previousNewRow = 0;
				}
			}

			if (leftOrRight == Constants.LEFT) {
				newColumn = column - counter;
				if (newColumn < 0) {
					return;
				}

				previousNewColumn = column - counter + 1;
				if (previousNewColumn < 0) {
					previousNewColumn = 0;
				}
			} else if (leftOrRight == Constants.RIGHT) {
				newColumn = column + counter;
				if (newColumn > checkersBoard.getNumOfColumns() - 1) {
					return;
				}

				previousNewColumn = column + counter - 1;
				if (previousNewColumn > checkersBoard.getNumOfColumns() - 1) {
					previousNewColumn = checkersBoard.getNumOfColumns() - 1;
				}
			}

			String newPosition = checkersBoard.getPositionByRowCol(newRow, newColumn);

			Square previousNewSquare = checkersBoard.getGameBoard()[previousNewRow][previousNewColumn];
			Square currentSquare = checkersBoard.getGameBoard()[newRow][newColumn];

			// If there are two checkers next to each other, in the same diagonal,
			// or if the current square contains a checker with the same allegiance as the initial checker, then stop.
			if (previousNewSquare != this
					&& checkersBoard.getGameBoard()
					[previousNewRow][previousNewColumn].isChecker()
					&& currentSquare.isChecker()
					|| currentSquare.getAllegiance() == this.getAllegiance()) {
				return;
			}

			if (currentSquare.isEmpty()) {
				mergedNextPositions.put(newPosition, new HashSet<>(capturePositions));
			} else {
				capturePositions.add(newPosition);
			}
			counter++;
		}
	}

	@Override
	public char getSymbol() {
		return isWhite() ? Constants.WHITE_KING_CHAR : Constants.BLACK_KING_CHAR;
	}

}
