package piece;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import checkers.CheckersBoard;
import enumeration.Allegiance;
import utility.Constants;
import utility.Utilities;

public abstract class CheckersPiece {

	// 3 enumerations: WHITE, BLACK, EMPTY
	private Allegiance allegiance;
	
	// A capital letter if the allegiance is White,
	// a small letter if the allegiance is Black. 
	private char checkersPieceChar;

	public CheckersPiece() {

	}

	public CheckersPiece(Allegiance allegiance) {
		this.allegiance = allegiance;
		if (allegiance == Allegiance.WHITE) {
			if (this instanceof Man) {
				this.checkersPieceChar = Constants.WHITE_MAN;
			} else if (this instanceof King) {
				this.checkersPieceChar = Constants.WHITE_KING;
			}
		} else if (allegiance == Allegiance.BLACK) {
			if (this instanceof Man) {
				this.checkersPieceChar = Constants.BLACK_MAN;
			} else if (this instanceof King) {
				this.checkersPieceChar = Constants.BLACK_KING;
			}
		} else {
			this.checkersPieceChar = '-';
		}
	}
		
	public Allegiance getAllegiance() {
		return allegiance;
	}

	public void setAllegiance(Allegiance allegiance) {
		this.allegiance = allegiance;
	}

	// Capital for White, small for Black, '-' for Empty.
	public char getCheckersPieceChar() {
		return checkersPieceChar;
	}
	
	public abstract CheckersPiece makeCopy();

	public abstract Map<String, Set<String>> getNextAndCapturePositions(String position, CheckersBoard checkersBoard, boolean returnCovers);



	void getDiagonalNoCapturePositions(Map<String, Set<String>> nextNoCapturePositions, String currentPosition,
									   CheckersBoard checkersBoard, boolean returnCovers) {
		// System.out.println("currentPosition: " + currentPosition);

		if (this.getAllegiance() == Allegiance.WHITE || this instanceof King) {

			// Find all the forward left diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkersBoard,
					returnCovers, Constants.FORWARD, Constants.LEFT);

			// Find all the forward right diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkersBoard,
					returnCovers, Constants.FORWARD, Constants.RIGHT);

		}

		if (this.getAllegiance() == Allegiance.BLACK || this instanceof King) {

			// Find all the backwards right diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkersBoard,
					returnCovers, Constants.BACKWARDS, Constants.RIGHT);

			// Find all the backwards left diagonal positions.
			getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkersBoard,
					returnCovers, Constants.BACKWARDS, Constants.LEFT);

		}

	}


	void getDiagonalNoCapturePositionsGivenDirection(Map<String, Set<String>> nextNoCapturePositions, String currentPosition,
													 CheckersBoard checkersBoard, boolean returnCovers,
													 boolean forwardOrBackwards, boolean leftOrRight) {
		// System.out.println("currentPosition: " + currentPosition + ", nextAndCapturePositions: " + nextAndCapturePositions);

		String newPosition;

		int currentRow = Utilities.getRowFromPosition(currentPosition);
		int currentColumn = Utilities.getColumnFromPosition(currentPosition);

		int newColumn = 0;
		int previousNewRow = 0; int previousNewColumn = 0;
		int counter;

		counter = 1;
		List<Integer> is = null;
		if (forwardOrBackwards == Constants.FORWARD) {
			is = IntStream.range(currentRow+1, checkersBoard.getNumOfRows()).boxed().collect(Collectors.toList());
		} else if (forwardOrBackwards == Constants.BACKWARDS) {
			is = IntStream.range(0, currentRow).boxed().collect(Collectors.toList());
			Collections.reverse(is);
		}

		for (Integer newRow : is) {

			if (leftOrRight == Constants.LEFT) {
				newColumn = currentColumn - counter;
				if (newColumn < 0) {
					break;
				}
			} else if (leftOrRight == Constants.RIGHT) {
				newColumn = currentColumn + counter;
				if (newColumn > checkersBoard.getNumOfColumns() - 1) {
					break;
				}
			}

			if (forwardOrBackwards == Constants.FORWARD) {
				previousNewRow = newRow - 1;
				if (previousNewRow < 0) {
					previousNewRow = 0;
				}
			} else if (forwardOrBackwards == Constants.BACKWARDS) {
				previousNewRow = newRow + 1;
				if (previousNewRow > checkersBoard.getNumOfRows() - 1) {
					previousNewRow = checkersBoard.getNumOfRows() - 1;
				}
			}

			if (leftOrRight == Constants.LEFT) {
				previousNewColumn = currentColumn - counter + 1;
				if (previousNewColumn < 0) {
					previousNewColumn = 0;
				}
			} else if (leftOrRight == Constants.RIGHT) {
				previousNewColumn = currentColumn + counter + 1;
				if (previousNewColumn > checkersBoard.getNumOfColumns() - 1) {
					previousNewColumn = checkersBoard.getNumOfColumns() - 1;
				}
			}
			// System.out.println("newRow: " + newRow + ", newColumn: " + newColumn);
			newPosition = Utilities.getPositionByRowCol(newRow, newColumn);
			// System.out.println("newPosition: " + newPosition);
			CheckersPiece endTile = checkersBoard.getGameBoard()[newRow][newColumn];
			// System.out.println("endTile: " + endTile);

			if ((endTile instanceof EmptyTile || counter == 1 && returnCovers) && !nextNoCapturePositions.containsKey(newPosition)) {
				Set<String> capturePositions;
				if (nextNoCapturePositions.containsKey(currentPosition)) {
					capturePositions = new HashSet<>(nextNoCapturePositions.get(currentPosition));
				} else {
					capturePositions = new HashSet<>();
				}
				nextNoCapturePositions.put(newPosition, capturePositions);
			}

			// Stop searching for other positions, if another chessPiece of the same Allegiance is reached.
			if (this.getAllegiance() == endTile.getAllegiance()
					// If there are two pieces of the same Allegiance next to each other, in the same diagonal, then stop.
					|| checkersBoard.getGameBoard()[previousNewRow][previousNewColumn].getAllegiance() == endTile.getAllegiance()
					&& endTile.getAllegiance() != Allegiance.EMPTY
					|| this instanceof Man) {
				break;
			}
			counter++;
		}

	}

	void getDiagonalCapturePositions(Map<String, Set<String>> nextAndCapturePositions, String currentPosition, CheckersBoard checkersBoard) {
		// System.out.println("getDiagonalCapturePositions!");
		// System.out.println("currentPosition: " + currentPosition + ", nextAndCapturePositions: " + nextAndCapturePositions);

		// Two steps diagonally forward left.
		getDiagonalCapturePositionsGivenDirection(nextAndCapturePositions, currentPosition, checkersBoard, Constants.FORWARD, Constants.LEFT);

		// Two steps diagonally forward right.
		getDiagonalCapturePositionsGivenDirection(nextAndCapturePositions, currentPosition, checkersBoard, Constants.FORWARD, Constants.RIGHT);

		// Two steps diagonally backwards right.
		getDiagonalCapturePositionsGivenDirection(nextAndCapturePositions, currentPosition, checkersBoard, Constants.BACKWARDS, Constants.RIGHT);

		// Two steps diagonally backwards left.
		getDiagonalCapturePositionsGivenDirection(nextAndCapturePositions, currentPosition, checkersBoard, Constants.BACKWARDS, Constants.LEFT);

	}

	void getDiagonalCapturePositionsGivenDirection(Map<String, Set<String>> nextAndCapturePositions, String currentPosition,
												   CheckersBoard checkersBoard, boolean forwardOrBackwards, boolean leftOrRight) {

		int currentRow = Utilities.getRowFromPosition(currentPosition);
		int currentColumn = Utilities.getColumnFromPosition(currentPosition);

		int newRow = 0; int newColumn = 0;
		int opponentRow = 0; int opponentColumn = 0;

		if (forwardOrBackwards == Constants.FORWARD) {
			newRow = currentRow + 2;
			opponentRow = currentRow + 1;
			if (newRow > checkersBoard.getNumOfRows() - 1) {
				return;
			}
		} else if (forwardOrBackwards == Constants.BACKWARDS) {
			newRow = currentRow - 2;
			opponentRow = currentRow - 1;
			if (newRow < 0) {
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

		String newPosition = Utilities.getPositionByRowCol(newRow, newColumn);
		CheckersPiece endTile = checkersBoard.getGameBoard()[newRow][newColumn];
		// System.out.println("endTile: " + endTile + ", newPosition: " + newPosition);

		String opponentPosition = Utilities.getPositionByRowCol(opponentRow, opponentColumn);
		CheckersPiece opponentTile = checkersBoard.getGameBoard()[opponentRow][opponentColumn];
		// System.out.println("opponentTile: " + opponentTile + ", opponentPosition: " + opponentPosition);

		if (this.getAllegiance() != opponentTile.getAllegiance() && opponentTile.getAllegiance() != Allegiance.EMPTY
				&& endTile.getAllegiance() == Allegiance.EMPTY
				&& !nextAndCapturePositions.containsKey(newPosition)) {
			//		|| (nextAndCapturePositions.containsKey(newPosition) && nextAndCapturePositions.containsKey(currentPosition)
			//			&& (nextAndCapturePositions.get(currentPosition).size() > nextAndCapturePositions.get(newPosition).size())))) {
			Set<String> capturePositions;
			if (nextAndCapturePositions.containsKey(currentPosition)) {
				capturePositions = new HashSet<>(nextAndCapturePositions.get(currentPosition));
			} else {
				capturePositions = new HashSet<>();
			}
			capturePositions.add(opponentPosition);

			nextAndCapturePositions.put(newPosition, capturePositions);

			if (newRow == 0 || newRow == checkersBoard.getNumOfRows() - 1) {
				return;
			}

			getDiagonalCapturePositions(nextAndCapturePositions, newPosition, checkersBoard);
		}

	}

	@Override
	public String toString() {
		if (this instanceof EmptyTile) {
			return "Empty Tile";
		} else {
			String returnString = "";
			if (this.allegiance == Allegiance.WHITE) {
				returnString += "White ";
			} else if (this.allegiance == Allegiance.BLACK) {
				returnString += "Black ";
			}
			
			if (this instanceof King) {
				returnString += "King";
			} else if (this instanceof Man) {
				returnString += "Man";
			}
			
			return returnString;
		}
		
	}
	
}
