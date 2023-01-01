package com.chriskormaris.mycheckers.api.util;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptyTile;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.exception.InvalidPositionFormatException;

import java.util.ArrayList;
import java.util.List;


public class Utilities {


    public static Checker getChecker(char checkerChar) {
        if (checkerChar == Constants.WHITE_PIECE) {
            return new Piece(Allegiance.WHITE);
        } else if (checkerChar == Constants.WHITE_KING) {
            return new King(Allegiance.WHITE);
        }

        if (checkerChar == Constants.BLACK_PIECE) {
            return new Piece(Allegiance.BLACK);
        } else if (checkerChar == Constants.BLACK_KING) {
            return new King(Allegiance.BLACK);
        }
        System.err.println("Invalid checker character \"" + checkerChar + "\"!");
        return new EmptyTile();
    }


    public static char getCheckerChar(Checker checker) {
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
        }
        if (!(checker instanceof EmptyTile)) {
            System.err.println("Invalid checker value \"" + checker + "\"!");
        }
        return '-';
    }


    public static String getPositionByRowCol(int row, int column, int numOfRows) {
        String columnString = (char) (column + 65) + "";
        String rowString = (numOfRows - row) + "";

        return columnString + rowString;
    }

    // ALTERNATIVE
	/*
	public static String getPositionByRowCol(int row, int column) {
		return Constants.checkersPositions[row][column];
	}
	*/


    public static int getRowFromPosition(String position, int numOfRows) {
        // examples:
        // A8, column = 0, row = 0
        // A2, column = 0, row = 6
        // A1, column = 0, row = 7
        return numOfRows - Integer.parseInt(position.substring(1));
    }


    public static int getColumnFromPosition(String position) {
        // examples:
        // A1, column = 0, row = 7
        // B1, column = 1, row = 7
        return (int) position.charAt(0) - 65;
    }


    public static Checker getCheckerFromPosition(Checker[][] gameBoard, String position) {
        int row = getRowFromPosition(position, gameBoard.length);
        int column = getColumnFromPosition(position);
        return gameBoard[row][column];
    }


    public static Checker[][] copyGameBoard(Checker[][] otherGameBoard) {
        int n1 = otherGameBoard.length;
        int n2 = otherGameBoard[0].length;

        Checker[][] newGameBoard = new Checker[n1][n2];
        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                newGameBoard[i][j] = otherGameBoard[i][j].makeCopy();
            }
        }
        return newGameBoard;
    }


    public static boolean checkEqualGameBoards(Checker[][] gameBoard, Checker[][] otherGameBoard) {
        int n1 = gameBoard.length;
        int n2 = gameBoard[0].length;

        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                if (!(gameBoard[i][j].getAllegiance() == otherGameBoard[i][j].getAllegiance()
                        && gameBoard[i][j].getCheckerChar() == otherGameBoard[i][j].getCheckerChar())) {
                    return false;
                }
            }
        }
        return true;
    }


    public static double getCheckerValue(Checker checker) {
        double value = 0;
        if (checker instanceof Piece) {
            value = Constants.PIECE_VALUE;
        } else if (checker instanceof King) {
            value = Constants.KING_VALUE;
        }
        return value;
    }

    public static List<Integer> intRange(int startInclusive, int endExclusive) {
        List<Integer> integerRangeList = new ArrayList<>();
        for (int i=startInclusive; i<endExclusive; i++) {
            integerRangeList.add(i);
        }
        return integerRangeList;
    }

}
