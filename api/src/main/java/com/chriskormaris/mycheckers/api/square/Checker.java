package com.chriskormaris.mycheckers.api.square;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.Utilities;
import lombok.Getter;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
public abstract class Checker extends Square {

	// A capital letter if the allegiance is White,
	// a small letter if the allegiance is Black,
	// '-' if the allegiance is Empty.
	private final char checkerChar;

	public Checker(Allegiance allegiance) {
		super(allegiance);
		this.checkerChar = Utilities.getCheckerChar(this);
	}

	void getDiagonalNoCapturePositions(
			Map<String, Set<String>> nextNoCapturePositions,
			String currentPosition,
			CheckersBoard checkersBoard
	) {
		if (this.isWhite() || isKing()) {
			// Find all the forward left diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(
					nextNoCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.FORWARD,
					Constants.LEFT
			);

			// Find all the forward right diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(
					nextNoCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.FORWARD,
					Constants.RIGHT
			);
		}

		if (this.isBlack() || isKing()) {
			// Find all the backward right diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(
					nextNoCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.BACKWARD,
					Constants.RIGHT
			);

			// Find all the backward left diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(
					nextNoCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.BACKWARD,
					Constants.LEFT
			);
		}
	}

	void getDiagonalNoCapturePositionsGivenDirection(
			Map<String, Set<String>> nextNoCapturePositions,
			String currentPosition,
			CheckersBoard checkersBoard,
			boolean forwardOrBackward,
			boolean leftOrRight
	) {
		String newPosition;

		int currentRow = checkersBoard.getRowFromPosition(currentPosition);
		int currentColumn = checkersBoard.getColumnFromPosition(currentPosition);

		int newColumn;
		int previousNewRow;
		int previousNewColumn;
		int counter;

		counter = 1;
		List<Integer> is;
		if (forwardOrBackward == Constants.FORWARD) {
			is = Utilities.intRange(0, currentRow);
			Collections.reverse(is);
		} else {
			is = Utilities.intRange(currentRow + 1, checkersBoard.getNumOfRows());
		}

		for (Integer newRow : is) {
			if (forwardOrBackward == Constants.FORWARD) {
				previousNewRow = newRow + 1;
				if (previousNewRow > checkersBoard.getNumOfRows() - 1) {
					previousNewRow = checkersBoard.getNumOfRows() - 1;
				}
			} else {
				previousNewRow = newRow - 1;
				if (previousNewRow < 0) {
					previousNewRow = 0;
				}
			}

			if (leftOrRight == Constants.LEFT) {
				newColumn = currentColumn - counter;
				if (newColumn < 0) {
					return;
				}

				previousNewColumn = currentColumn - counter + 1;
				if (previousNewColumn < 0) {
					previousNewColumn = 0;
				}
			} else {
				newColumn = currentColumn + counter;
				if (newColumn > checkersBoard.getNumOfColumns() - 1) {
					return;
				}

				previousNewColumn = currentColumn + counter - 1;
				if (previousNewColumn > checkersBoard.getNumOfColumns() - 1) {
					previousNewColumn = checkersBoard.getNumOfColumns() - 1;
				}
			}

			newPosition = checkersBoard.getPositionByRowCol(newRow, newColumn);
			Square endSquare = checkersBoard.getGameBoard()[newRow][newColumn];

			if (endSquare.isEmpty() && !nextNoCapturePositions.containsKey(newPosition)) {
				Set<String> capturePositions;
				if (nextNoCapturePositions.containsKey(currentPosition)) {
					capturePositions = new HashSet<>(nextNoCapturePositions.get(currentPosition));
				} else {
					capturePositions = new HashSet<>();
				}
				nextNoCapturePositions.put(newPosition, capturePositions);
			}

			// Stop searching for other positions, if another chessChecker of the same Allegiance is reached.
			if (this.getAllegiance() == endSquare.getAllegiance()
					// If there are two checkers of the same Allegiance next to each other,
					// in the same diagonal, then stop.
					|| checkersBoard.getGameBoard()
					[previousNewRow][previousNewColumn].getAllegiance() == endSquare.getAllegiance()
					&& endSquare.isChecker()
					|| isPiece()) {
				break;
			}
			counter++;
		}
	}

	void getDiagonalCapturePositions(
			Map<String, Set<String>> nextAndCapturePositions,
			String currentPosition,
			CheckersBoard checkersBoard
	) {
		if (this.isWhite() || isKing()) {
			// Two steps diagonally forward left.
			getDiagonalCapturePositionsGivenDirection(
					nextAndCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.FORWARD,
					Constants.LEFT
			);

			// Two steps diagonally forward right.
			getDiagonalCapturePositionsGivenDirection(
					nextAndCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.FORWARD,
					Constants.RIGHT
			);
		}

		if (this.isBlack() || isKing()) {
			// Two steps diagonally backward right.
			getDiagonalCapturePositionsGivenDirection(
					nextAndCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.BACKWARD,
					Constants.RIGHT
			);

			// Two steps diagonally backward left.
			getDiagonalCapturePositionsGivenDirection(
					nextAndCapturePositions,
					currentPosition,
					checkersBoard,
					Constants.BACKWARD,
					Constants.LEFT
			);
		}
	}

	void getDiagonalCapturePositionsGivenDirection(
			Map<String, Set<String>> nextAndCapturePositions,
			String currentPosition,
			CheckersBoard checkersBoard,
			boolean forwardOrBackward,
			boolean leftOrRight
	) {
		int currentRow = checkersBoard.getRowFromPosition(currentPosition);
		int currentColumn = checkersBoard.getColumnFromPosition(currentPosition);

		int newRow = 0;
		int newColumn = 0;
		int opponentRow = 0;
		int opponentColumn = 0;

		if (forwardOrBackward == Constants.FORWARD) {
			newRow = currentRow - 2;
			opponentRow = currentRow - 1;
			if (newRow < 0) {
				return;
			}
		} else if (forwardOrBackward == Constants.BACKWARD) {
			newRow = currentRow + 2;
			opponentRow = currentRow + 1;
			if (newRow > checkersBoard.getNumOfRows() - 1) {
				return;
			}
		}

		if (leftOrRight == Constants.LEFT) {
			newColumn = currentColumn - 2;
			opponentColumn = currentColumn - 1;
			if (newColumn < 0) {
				return;
			}
		} else if (leftOrRight == Constants.RIGHT) {
			newColumn = currentColumn + 2;
			opponentColumn = currentColumn + 1;
			if (newColumn > checkersBoard.getNumOfRows() - 1) {
				return;
			}
		}

		String newPosition = checkersBoard.getPositionByRowCol(newRow, newColumn);
		Square endSquare = checkersBoard.getGameBoard()[newRow][newColumn];

		String opponentPosition = checkersBoard.getPositionByRowCol(opponentRow, opponentColumn);
		Square opponentSquare = checkersBoard.getGameBoard()[opponentRow][opponentColumn];

		if (this.getAllegiance() != opponentSquare.getAllegiance() && opponentSquare.isChecker()
				&& endSquare.isEmpty()
				&& !nextAndCapturePositions.containsKey(newPosition)) {
			// || (nextAndCapturePositions.containsKey(newPosition)
			//     && nextAndCapturePositions.containsKey(currentPosition)
			// 	   && (nextAndCapturePositions.get(currentPosition).size() >
			// 	           nextAndCapturePositions.get(newPosition).size()))) {
			Set<String> capturePositions;
			// if (!nextAndCapturePositions.containsKey(newPosition)) {
			if (nextAndCapturePositions.containsKey(currentPosition)) {
				capturePositions = new HashSet<>(nextAndCapturePositions.get(currentPosition));
			} else {
				capturePositions = new HashSet<>();
			}
			capturePositions.add(opponentPosition);

			nextAndCapturePositions.put(newPosition, capturePositions);
            /*
            } else {
                capturePositions = new HashSet<>(nextAndCapturePositions.get(currentPosition));
                capturePositions.add(opponentPosition);
                nextAndCapturePositions.put(newPosition, capturePositions);
                nextAndCapturePositions.remove(currentPosition);
            }
            */

			if (newRow == 0 || newRow == checkersBoard.getNumOfRows() - 1) {
				return;
			}

			getDiagonalCapturePositions(nextAndCapturePositions, newPosition, checkersBoard);
		}
	}

}
