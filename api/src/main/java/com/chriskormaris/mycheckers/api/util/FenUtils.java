package com.chriskormaris.mycheckers.api.util;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptySquare;
import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.exception.InvalidFenPositionException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class FenUtils {


	public static CheckersBoard getCheckersBoardFromFenPosition(String fenPositions) {
		CheckersBoard checkersBoard = new CheckersBoard();

		fenPositions = fenPositions.trim();
		String[] fenPositionTokens = fenPositions.split(" ");
		if (fenPositionTokens.length != 4) {
			throw new InvalidFenPositionException(
					"FEN position must contain 3 white spaces in between. White spaces in between: "
							+ (fenPositionTokens.length - 1));
		}

		String startingCheckers = fenPositionTokens[0];
		Checker[][] gameBoard = createGameBoard(checkersBoard, startingCheckers);

		String nextPlayerChar = fenPositionTokens[1];
		boolean playerFlag;
		if (nextPlayerChar.equals("w")) {
			playerFlag = true;
		} else if (nextPlayerChar.equals("b")) {
			playerFlag = false;
		} else {
			throw new InvalidFenPositionException(
					"Invalid player character. It should be \"w\" or \"b\", NOT: \"" + nextPlayerChar + "\"!");
		}

		int halfMoveClock = Integer.parseInt(fenPositionTokens[2]);

		int fullMoveNumber = Integer.parseInt(fenPositionTokens[3]);
		int halfMoveNumber = fullMoveNumber * 2;
		if (playerFlag) {
			halfMoveNumber -= 1;
		}

		// set the CheckerBoard parameters, according to the given position
		checkersBoard.setGameBoard(gameBoard);

		checkersBoard.setPlayer(playerFlag);

		checkersBoard.setHalfMoveClock(halfMoveClock);

		checkersBoard.setHalfMoveNumber(halfMoveNumber);

		return checkersBoard;
	}


	public static Checker[][] createGameBoard(CheckersBoard checkersBoard, String startingCheckers) {
		Checker[][] gameBoard = new Checker[checkersBoard.getNumOfRows()][checkersBoard.getNumOfColumns()];
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				gameBoard[i][j] = new EmptySquare();
			}
		}

		int counter = 0;
		int i = 0, j = 0;
		while (counter < startingCheckers.length()) {
			char checkerChar = startingCheckers.charAt(counter);
			// System.out.println("counter: " + counter + ", checkerChar: " + checkerChar);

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

			// System.out.println("i: " + i + ", j: " + j);
			// System.out.println("checker: " + getCheckerByChar(checkerChar));
			gameBoard[i][j] = Utilities.getChecker(checkerChar);

			j++;
			counter++;
		}

		return gameBoard;
	}


	public static String getFenPositionFromCheckersBoard(CheckersBoard checkersBoard) {
		StringBuilder fenPosition = new StringBuilder();

		/* Step 1: Append the checkers gameBoard checkers positions */
		for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
			int emptySquaresCounter = 0;
			for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
				// Get the checker in the indices [i][j], from the gameBoard.
				Checker checker = checkersBoard.getGameBoard()[i][j];
				// Convert checker value to checker character.
				char checkerChar = Utilities.getCheckerChar(checker);
				if (checkerChar != '-') {
					if (emptySquaresCounter != 0) {
						// Append the number of empty consecutive empty squares in a row
						// and then, the checker character.
						fenPosition.append(emptySquaresCounter).append(checkerChar);
					} else {
						// Append the checker character.
						fenPosition.append(checkerChar);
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
			if (i > 0) {
				formattedFenPosition.append(" ");
			}
			if (i < fenPositionParts.length - 2) {
				formattedFenPosition.append(fenPositionParts[i]);
			}
		}
		return formattedFenPosition.toString();
	}


}
