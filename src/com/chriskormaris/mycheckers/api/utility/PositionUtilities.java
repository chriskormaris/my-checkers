package com.chriskormaris.mycheckers.api.utility;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptyTile;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.exception.InvalidPositionFormatException;

public class PositionUtilities {


    public static CheckerBoard getCheckerBoardFromPosition(String position) throws InvalidPositionFormatException {
        CheckerBoard checkerBoard = new CheckerBoard();

        position = position.trim();
        String[] positionTokens = position.split(" ");
        if (positionTokens.length != 4) {
            throw new InvalidPositionFormatException(
                    "position must contain 3 white spaces in between. White spaces in between: "
                            + (positionTokens.length - 1));
        }

        String startingCheckers = positionTokens[0];
        Checker[][] gameBoard = createGameBoard(checkerBoard, startingCheckers);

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

        // set the CheckerBoard parameters, according to the given position
        checkerBoard.setGameBoard(gameBoard);

        checkerBoard.setPlayer(playerFlag);

        checkerBoard.setHalfMoveClock(halfMoveClock);

        checkerBoard.setHalfMoveNumber(halfMoveNumber);

        return checkerBoard;
    }


    public static Checker[][] createGameBoard(CheckerBoard checkerBoard, String startingCheckers) {
        Checker[][] gameBoard = new Checker[checkerBoard.getNumOfRows()][checkerBoard.getNumOfColumns()];
        for (int i = 0; i < checkerBoard.getNumOfRows(); i++) {
            for (int j = 0; j < checkerBoard.getNumOfColumns(); j++) {
                gameBoard[i][j] = new EmptyTile();
            }
        }

        int counter = 0;
        int i = 0, j = 0;
        while (counter < startingCheckers.length()) {
            char checkerChar = startingCheckers.charAt(counter);
            // System.out.println("counter: " + counter + ", checkerChar: " + checkerChar);

            j = j % checkerBoard.getNumOfColumns();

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
            gameBoard[checkerBoard.getNumOfRows() - 1 - i][j] = getCheckerByChar(checkerChar);

            j++;
            counter++;
        }


        return gameBoard;
    }


    public static Checker getCheckerByChar(char checkerChar) {
        try {
            if (checkerChar == Constants.WHITE_PIECE) {
                return new Piece(Allegiance.WHITE);
            } else if (checkerChar == Constants.WHITE_KING) {
                return new King(Allegiance.WHITE);
            }

            if (checkerChar == Constants.BLACK_PIECE) {
                return new Piece(Allegiance.BLACK);
            } else if (checkerChar == Constants.BLACK_KING) {
                return new King(Allegiance.BLACK);
            } else {
                throw new InvalidPositionFormatException("Invalid checker character \"" + checkerChar + "\"!");
            }
        } catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage());
            return new EmptyTile();
        }
    }


    public static char getCheckerChar(Checker checker) {
        try {

            if (checker.getAllegiance() == Allegiance.WHITE) {
                if (checker instanceof Piece) {
                    return Constants.WHITE_PIECE;
                } else if (checker instanceof King) {
                    return Constants.WHITE_KING;
                }
            } else if (checker.getAllegiance() == Allegiance.BLACK) {
                if (checker instanceof Piece) {
                    return Constants.BLACK_PIECE;
                } else if (checker instanceof King) {
                    return Constants.BLACK_KING;
                }
            } else if (checker instanceof EmptyTile) {
                return '-';
            } else {
                throw new InvalidPositionFormatException("Invalid checker value \"" + checker + "\"!");
            }

        } catch (InvalidPositionFormatException ex) {
            System.err.println(ex.getMessage());
        }
        return '-';
    }


    public static String getPositionFromCheckerBoard(CheckerBoard checkerBoard) {
        StringBuilder position = new StringBuilder();

        /* Step 1: Append the checkers gameBoard checkers positions */
        for (int i = 0; i < checkerBoard.getNumOfRows(); i++) {
            int emptyTilesCounter = 0;
            for (int j = 0; j < checkerBoard.getNumOfColumns(); j++) {
                // Get the checker in the indices [numOfRows-i-1][j], from the gameBoard.
                Checker checker = checkerBoard.getGameBoard()[checkerBoard.getNumOfRows() - i - 1][j];
                // Convert checker value to checker character.
                char checkerChar = getCheckerChar(checker);
                if (checkerChar != '-') {
                    if (emptyTilesCounter != 0) {
                        // Append the number of empty consecutive empty tiles in a row
                        // and then, the checker character.
                        position.append(emptyTilesCounter).append(checkerChar);
                    } else {
                        // Append the checker character.
                        position.append(checkerChar);
                    }
                    emptyTilesCounter = 0;
                } else {
                    emptyTilesCounter++;
                }
            }
            if (emptyTilesCounter != 0) {
                // Append the checker character.
                position.append(emptyTilesCounter);
            }
            if (i < checkerBoard.getNumOfRows() - 1) {
                // Append the row terminator character.
                position.append('/');
            }
        }

        /* Step 2: Append the player who plays next. */
        position.append(" ").append(checkerBoard.whitePlays() ? 'w' : 'b');

        /* Step 3: Append the half move clock. */
        position.append(" ").append(checkerBoard.getHalfMoveClock());

        /* Step 4: Append the half move number. */
        position.append(" ").append(checkerBoard.getHalfMoveNumber());

        return position.toString();
    }


}
