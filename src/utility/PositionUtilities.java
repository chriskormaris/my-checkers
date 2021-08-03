package utility;

import checkers.CheckersBoard;
import enumeration.Allegiance;
import piece.CheckersPiece;
import piece.King;
import piece.EmptyTile;
import piece.Man;

public class PositionUtilities {
	
	
	public static CheckersBoard getCheckersBoardFromPosition(String position) throws InvalidPositionFormatException {
		CheckersBoard checkersBoard = new CheckersBoard();
		
		position = position.trim();
		String[] positionTokens = position.split(" ");
		if (positionTokens.length != 4) {
			throw new InvalidPositionFormatException(
					"position must contain 3 white spaces in between. White spaces in between: "
							+ (positionTokens.length-1));
		}
		
		String startingPieces = positionTokens[0];
		CheckersPiece[][] gameBoard = createGameBoard(checkersBoard, startingPieces);
		
		String nextPlayerChar = positionTokens[1];
		boolean playerFlag;
		if (nextPlayerChar.equals("w")) {
			playerFlag = true;
		} else if (nextPlayerChar.equals("b")) {
			playerFlag = false;
		} else {
			throw new InvalidPositionFormatException(
				"Invalid player character. It should be \"w\" or \"b\", NOT: \"" + nextPlayerChar + "\"!");
		}

		int halfMoveClock = Integer.parseInt(positionTokens[2]);
		
		int fullMoveNumber = Integer.parseInt(positionTokens[3]);
		int halfMoveNumber = fullMoveNumber * 2;
		if (playerFlag) {
			halfMoveNumber -= 1;
		}
		
		// set the CheckersBoard parameters, according to the given position
		checkersBoard.setGameBoard(gameBoard);
		
		checkersBoard.setPlayer(playerFlag);
		
		checkersBoard.setHalfMoveClock(halfMoveClock);
		
		checkersBoard.setHalfMoveNumber(halfMoveNumber);
		
		return checkersBoard;
	}
	
	
	public static CheckersPiece[][] createGameBoard(CheckersBoard checkersBoard, String startingPieces) {
		CheckersPiece[][] gameBoard = new CheckersPiece[checkersBoard.getNumOfRows()][checkersBoard.getNumOfColumns()];
        for (int i=0; i<checkersBoard.getNumOfRows(); i++) {
            for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
            	gameBoard[i][j] = new EmptyTile();
            }
		}
		
		int counter = 0;
		int i = 0, j = 0;
		while (counter < startingPieces.length()) {
			char pieceChar = startingPieces.charAt(counter);
			// System.out.println("counter: " + counter + ", pieceChar: " + pieceChar);
			
			j = j % checkersBoard.getNumOfColumns();

			if (Character.isDigit(pieceChar)) {
				j = j + Character.getNumericValue(pieceChar);
				counter++;
				continue;
			} else if (pieceChar == '/') {
				i++;
				j = 0;
				counter++;
				continue;
			}
			
			// System.out.println("i: " + i + ", j: " + j);
			// System.out.println("checkersPiece: " + getCheckersPieceByChar(pieceChar));
			gameBoard[checkersBoard.getNumOfRows()-1-i][j] = getCheckersPieceByChar(pieceChar);
			
			j++;
			counter++;
		}
		
		
		return gameBoard;
	}
	
	
	public static CheckersPiece getCheckersPieceByChar(char checkersPieceChar) {
		try {
			if (checkersPieceChar == Constants.WHITE_MAN) {
				return new Man(Allegiance.WHITE);
			} else if (checkersPieceChar == Constants.WHITE_KING) {
				return new King(Allegiance.WHITE);
			}
			
			if (checkersPieceChar == Constants.BLACK_MAN) {
				return new Man(Allegiance.BLACK);
			} else if (checkersPieceChar == Constants.BLACK_KING) {
				return new King(Allegiance.BLACK);
			}
			
			else {
				throw new InvalidPositionFormatException("Invalid checkersPiece character \"" + checkersPieceChar + "\"!");
			}
		} catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage()); 
            return new EmptyTile();
		}
	}
	
	
	public static char getPieceChar(CheckersPiece checkersPiece) {
		try {
			
			if (checkersPiece.getAllegiance() == Allegiance.WHITE) {
				if (checkersPiece instanceof Man) {
					return Constants.WHITE_MAN;
				} else if (checkersPiece instanceof King) {
					return Constants.WHITE_KING;
				}
			}

			else if (checkersPiece.getAllegiance() == Allegiance.BLACK) {
				if (checkersPiece instanceof Man) {
					return Constants.BLACK_MAN;
				} else if (checkersPiece instanceof King) {
					return Constants.BLACK_KING;
				}
			}
			
			else if (checkersPiece instanceof EmptyTile) {
				return '-';
			}
			
			else {
				throw new InvalidPositionFormatException("Invalid checkersPiece value \"" + checkersPiece + "\"!");
			}
			
		} catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage()); 
		}
		return '-';
	}

	
	public static String getPositionFromCheckersBoard(CheckersBoard checkersBoard) {
		StringBuilder position = new StringBuilder();
		
		/* Step 1: Append the checkers gameBoard pieces positions */
		for (int i=0; i<checkersBoard.getNumOfRows(); i++) {
			int emptyTilesCounter = 0;
			for (int j=0; j<checkersBoard.getNumOfColumns(); j++) {
				// Get the checkersPiece in the indices [numOfRows-i-1][j], from the gameBoard. 
				CheckersPiece checkersPiece = checkersBoard.getGameBoard()[checkersBoard.getNumOfRows() - i - 1][j];
				// Convert checkersPiece value to checkersPiece character.
				char pieceChar = getPieceChar(checkersPiece);
				if (pieceChar != '-') {
					if (emptyTilesCounter != 0) {
						// Append the number of empty consecutive empty tiles in a row 
						// and then, the checkersPiece character.
						position.append(emptyTilesCounter).append(pieceChar);
					} else {
						// Append the checkersPiece character.
						position.append(pieceChar);
					}
					emptyTilesCounter = 0;
				} else {
					emptyTilesCounter++;
				}
			}
			if (emptyTilesCounter != 0) {
				// Append the checkersPiece character.
				position.append(emptyTilesCounter);
			}
			if (i < checkersBoard.getNumOfRows() - 1) {
				// Append the row terminator character.
				position.append('/');
			}
		}
		
		/* Step 2: Append the player who plays next. */
		position.append(" ").append(checkersBoard.whitePlays() ? 'w' : 'b');
		
		/* Step 3: Append the half move clock. */
		position.append(" ").append(checkersBoard.getHalfMoveClock());
		
		/* Step 4: Append the half move number. */
		position.append(" ").append(checkersBoard.getHalfMoveNumber());
				
		return position.toString();
	}

	
}
