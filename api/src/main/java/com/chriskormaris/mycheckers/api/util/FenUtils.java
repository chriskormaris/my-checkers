package com.chriskormaris.mycheckers.api.util;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.exception.InvalidFenPositionException;
import com.chriskormaris.mycheckers.api.square.Checker;
import com.chriskormaris.mycheckers.api.square.EmptySquare;
import com.chriskormaris.mycheckers.api.square.Square;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FenUtils {

	public static CheckersBoard getCheckersBoardFromFenPosition(String fenPosition) {
		return getCheckersBoardFromFenPosition(
				fenPosition,
				Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS,
				Constants.DEFAULT_NUM_OF_CHECKERS
		);
	}

	public static CheckersBoard getCheckersBoardFromFenPosition(
			String fenPosition,
			int numOfRowsAndColumns,
			int numOfCheckers
	) {
		fenPosition = fenPosition.trim();
		String[] fenPositionTokens = fenPosition.split(" ");
		if (fenPositionTokens.length != 4) {
			throw new InvalidFenPositionException(
					"FEN position must contain 3 white spaces in between. White spaces in between: "
							+ (fenPositionTokens.length - 1));
		}

		String startingCheckers = fenPositionTokens[0];

		String nextPlayerChar = fenPositionTokens[1];
		boolean whitePlays;
		if (nextPlayerChar.equals("w")) {
			whitePlays = true;
		} else if (nextPlayerChar.equals("b")) {
			whitePlays = false;
		} else {
			throw new InvalidFenPositionException(
					"Invalid player character. It should be \"w\" or \"b\", NOT: \"" + nextPlayerChar + "\"!");
		}

		int halfMoveClock;
		try {
			halfMoveClock = Integer.parseInt(fenPositionTokens[2]);
		} catch (NumberFormatException ex) {
			throw new InvalidFenPositionException("Provided half-move clock value is not a number!");
		}

		int fullMoveNumber;
		try {
			fullMoveNumber = Integer.parseInt(fenPositionTokens[3]);
		} catch (NumberFormatException ex) {
			throw new InvalidFenPositionException("Provided full-move counter value is not a number!");
		}

		int halfMoveNumber = fullMoveNumber * 2;
		if (whitePlays) {
			halfMoveNumber -= 1;
		}

		CheckersBoard checkersBoard = new CheckersBoard(numOfRowsAndColumns, numOfCheckers);

		// set the CheckerBoard parameters, according to the given position
		populateGameBoard(checkersBoard, startingCheckers);

		checkersBoard.setPlayer(whitePlays);

		checkersBoard.setHalfMoveClock(halfMoveClock);

		checkersBoard.setHalfMoveNumber(halfMoveNumber);

		return checkersBoard;
	}

	public static void populateGameBoard(CheckersBoard checkersBoard, String startingCheckers) {
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				checkersBoard.getGameBoard()[i][j] = EmptySquare.getInstance();
			}
		}

		int counter = 0;
		int i = 0, j = 0;
		while (counter < startingCheckers.length()) {
			char checkerChar = startingCheckers.charAt(counter);

			j = j % checkersBoard.getNumOfColumns();

			if (Character.isDigit(checkerChar)) {
				j = j + Character.getNumericValue(checkerChar);
				counter++;
				continue;
			} else if (checkerChar == '/') {
				i++;
				j = 0;
				counter++;
				continue;
			}

			try {
				checkersBoard.getGameBoard()[i][j] = Utilities.getChecker(checkerChar);
			} catch (ArrayIndexOutOfBoundsException ex) {
				throw new RuntimeException(ex);
			}

			j++;
			counter++;
		}
	}

	public static String getFenPositionFromCheckersBoard(CheckersBoard checkersBoard) {
		StringBuilder fenPosition = new StringBuilder();

		/* Step 1: Append the checkers gameBoard checkers positions */
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			int emptySquaresCounter = 0;
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				// Get the checker in the indices [i][j], from the gameBoard.
				Square checkersSquare = checkersBoard.getGameBoard()[i][j];
				// Convert checker value to checker character.
				if (checkersSquare.isChecker()) {
					char symbol = ((Checker) checkersSquare).getSymbol();
					if (emptySquaresCounter != 0) {
						// Append the number of empty consecutive empty squares in a row
						// and then, the checker character.
						fenPosition.append(emptySquaresCounter).append(symbol);
					} else {
						// Append the checker character.
						fenPosition.append(symbol);
					}
					emptySquaresCounter = 0;
				} else {
					emptySquaresCounter++;
				}
			}
			if (emptySquaresCounter != 0) {
				// Append the checker character.
				fenPosition.append(emptySquaresCounter);
			}
			if (i < checkersBoard.getNumOfRows() - 1) {
				// Append the row terminator character.
				fenPosition.append('/');
			}
		}

		/* Step 2: Append the player who plays next. */
		fenPosition.append(" ").append(checkersBoard.whitePlays() ? 'w' : 'b');

		/* Step 3: Append the half-move clock. */
		fenPosition.append(" ").append(checkersBoard.getHalfMoveClock());

		/* Step 4: Append the full-move number. */
		fenPosition.append(" ").append((int) Math.ceil((float) checkersBoard.getHalfMoveNumber() / 2));

		return fenPosition.toString();
	}

	// Returns the position, but without the half-move clock and the full-move number.
	public static String skipCounters(String fenPosition) {
		String[] fenPositionParts = fenPosition.split(" ");
		StringBuilder formattedFenPosition = new StringBuilder();
		for (int i = 0; i < fenPositionParts.length; i++) {
			if (i < fenPositionParts.length - 2) {
				if (i > 0) {
					formattedFenPosition.append(" ");
				}
				formattedFenPosition.append(fenPositionParts[i]);
			}
		}
		return formattedFenPosition.toString();
	}

}
