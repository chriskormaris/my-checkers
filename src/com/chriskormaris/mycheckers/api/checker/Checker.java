package com.chriskormaris.mycheckers.api.checker;

import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.Utilities;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class Checker {

    // 3 enumerations: WHITE, BLACK, EMPTY
    private Allegiance allegiance;

    // A capital letter if the allegiance is White,
    // a small letter if the allegiance is Black.
    private char checkerChar;

    public Checker() {

    }

    public Checker(Allegiance allegiance) {
        this.allegiance = allegiance;
        if (allegiance == Allegiance.WHITE) {
            if (this instanceof Piece) {
                this.checkerChar = Constants.WHITE_PIECE;
            } else if (this instanceof King) {
                this.checkerChar = Constants.WHITE_KING;
            }
        } else if (allegiance == Allegiance.BLACK) {
            if (this instanceof Piece) {
                this.checkerChar = Constants.BLACK_PIECE;
            } else if (this instanceof King) {
                this.checkerChar = Constants.BLACK_KING;
            }
        } else {
            this.checkerChar = '-';
        }
    }

    public Allegiance getAllegiance() {
        return allegiance;
    }

    public void setAllegiance(Allegiance allegiance) {
        this.allegiance = allegiance;
    }

    // Capital for White, small for Black, '-' for Empty.
    public char getCheckerChar() {
        return checkerChar;
    }

    public abstract Checker makeCopy();

    public abstract Map<String, Set<String>> getNextAndCapturePositions(String position, CheckerBoard checkerBoard);


    void getDiagonalNoCapturePositions(
            Map<String, Set<String>> nextNoCapturePositions,
            String currentPosition,
            CheckerBoard checkerBoard
    ) {
        // System.out.println("currentPosition: " + currentPosition);

        if (this.getAllegiance() == Allegiance.WHITE || this instanceof King) {

            // Find all the forward left diagonal positions.
            getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkerBoard,
                    Constants.FORWARD, Constants.LEFT);

            // Find all the forward right diagonal positions.
            getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkerBoard,
                    Constants.FORWARD, Constants.RIGHT);

        }

        if (this.getAllegiance() == Allegiance.BLACK || this instanceof King) {

            // Find all the backwards right diagonal positions.
            getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkerBoard,
                    Constants.BACKWARDS, Constants.RIGHT);

            // Find all the backwards left diagonal positions.
            getDiagonalNoCapturePositionsGivenDirection(nextNoCapturePositions, currentPosition, checkerBoard,
                    Constants.BACKWARDS, Constants.LEFT);

        }

    }


    void getDiagonalNoCapturePositionsGivenDirection(
            Map<String, Set<String>> nextNoCapturePositions,
            String currentPosition,
            CheckerBoard checkerBoard,
            boolean forwardOrBackwards,
            boolean leftOrRight
    ) {
        // System.out.print("currentPosition: " + currentPosition);
        // System.out.println(", nextAndCapturePositions: " + nextAndCapturePositions);

        String newPosition;

        int currentRow = Utilities.getRowFromPosition(currentPosition, checkerBoard.getNumOfRows());
        int currentColumn = Utilities.getColumnFromPosition(currentPosition);

        int newColumn = 0;
        int previousNewRow = 0;
        int previousNewColumn = 0;
        int counter;

        counter = 1;
        List<Integer> is = null;
        if (forwardOrBackwards == Constants.FORWARD) {
            is = Utilities.intRange(0, currentRow);
            Collections.reverse(is);
        } else if (forwardOrBackwards == Constants.BACKWARDS) {
            is = Utilities.intRange(currentRow + 1, checkerBoard.getNumOfRows());

        }

        for (Integer newRow : is) {

            if (forwardOrBackwards == Constants.FORWARD) {
                previousNewRow = newRow + 1;
                if (previousNewRow > checkerBoard.getNumOfRows() - 1) {
                    previousNewRow = checkerBoard.getNumOfRows() - 1;
                }
            } else if (forwardOrBackwards == Constants.BACKWARDS) {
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
            } else if (leftOrRight == Constants.RIGHT) {
                newColumn = currentColumn + counter;
                if (newColumn > checkerBoard.getNumOfColumns() - 1) {
                    return;
                }

                previousNewColumn = currentColumn + counter - 1;
                if (previousNewColumn > checkerBoard.getNumOfColumns() - 1) {
                    previousNewColumn = checkerBoard.getNumOfColumns() - 1;
                }
            }

            // System.out.println("newRow: " + newRow + ", newColumn: " + newColumn);
            newPosition = Utilities.getPositionByRowCol(newRow, newColumn, checkerBoard.getNumOfRows());
            // System.out.println("newPosition: " + newPosition);
            Checker endTile = checkerBoard.getGameBoard()[newRow][newColumn];
            // System.out.println("endTile: " + endTile);

            if (endTile instanceof EmptyTile && !nextNoCapturePositions.containsKey(newPosition)) {
                Set<String> capturePositions;
                if (nextNoCapturePositions.containsKey(currentPosition)) {
                    capturePositions = new HashSet<>(nextNoCapturePositions.get(currentPosition));
                } else {
                    capturePositions = new HashSet<>();
                }
                nextNoCapturePositions.put(newPosition, capturePositions);
            }

            // Stop searching for other positions, if another chessChecker of the same Allegiance is reached.
            if (this.getAllegiance() == endTile.getAllegiance()
                    // If there are two checkers of the same Allegiance next to each other,
		            // in the same diagonal, then stop.
                    || checkerBoard.getGameBoard()
		                [previousNewRow][previousNewColumn].getAllegiance() == endTile.getAllegiance()
                    && endTile.getAllegiance() != Allegiance.EMPTY
                    || this instanceof Piece) {
                break;
            }
            counter++;
        }

    }

    void getDiagonalCapturePositions(
			Map<String, Set<String>> nextAndCapturePositions,
			String currentPosition,
			CheckerBoard checkerBoard
    ) {
        // System.out.println("getDiagonalCapturePositions!");
        // System.out.print("currentPosition: " + currentPosition);
        // System.out.println(", nextAndCapturePositions: " + nextAndCapturePositions);

        // Two steps diagonally forward left.
        getDiagonalCapturePositionsGivenDirection(
				nextAndCapturePositions,
		        currentPosition,
		        checkerBoard,
		        Constants.FORWARD,
		        Constants.LEFT
        );

        // Two steps diagonally forward right.
        getDiagonalCapturePositionsGivenDirection(
				nextAndCapturePositions,
		        currentPosition,
		        checkerBoard,
		        Constants.FORWARD,
		        Constants.RIGHT
        );

        // Two steps diagonally backwards right.
        getDiagonalCapturePositionsGivenDirection(
				nextAndCapturePositions,
		        currentPosition,
		        checkerBoard,
		        Constants.BACKWARDS,
		        Constants.RIGHT
        );

        // Two steps diagonally backwards left.
        getDiagonalCapturePositionsGivenDirection(
				nextAndCapturePositions,
		        currentPosition,
		        checkerBoard,
		        Constants.BACKWARDS,
		        Constants.LEFT
        );

    }

    void getDiagonalCapturePositionsGivenDirection(
			Map<String, Set<String>> nextAndCapturePositions,
			String currentPosition,
			CheckerBoard checkerBoard,
			boolean forwardOrBackwards,
			boolean leftOrRight
    ) {
        int currentRow = Utilities.getRowFromPosition(currentPosition, checkerBoard.getNumOfRows());
        int currentColumn = Utilities.getColumnFromPosition(currentPosition);

        int newRow = 0;
        int newColumn = 0;
        int opponentRow = 0;
        int opponentColumn = 0;

        if (forwardOrBackwards == Constants.FORWARD) {
            newRow = currentRow - 2;
            opponentRow = currentRow - 1;
            if (newRow < 0) {
                return;
            }
        } else if (forwardOrBackwards == Constants.BACKWARDS) {
            newRow = currentRow + 2;
            opponentRow = currentRow + 1;
            if (newRow > checkerBoard.getNumOfRows() - 1) {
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
            if (newColumn > checkerBoard.getNumOfRows() - 1) {
                return;
            }
        }

        String newPosition = Utilities.getPositionByRowCol(newRow, newColumn, checkerBoard.getNumOfRows());
        Checker endTile = checkerBoard.getGameBoard()[newRow][newColumn];
        // System.out.println("endTile: " + endTile + ", newPosition: " + newPosition);

        String opponentPosition = Utilities.getPositionByRowCol(
				opponentRow,
		        opponentColumn,
		        checkerBoard.getNumOfRows()
        );
        Checker opponentTile = checkerBoard.getGameBoard()[opponentRow][opponentColumn];
        // System.out.println("opponentTile: " + opponentTile + ", opponentPosition: " + opponentPosition);

        if (this.getAllegiance() != opponentTile.getAllegiance() && opponentTile.getAllegiance() != Allegiance.EMPTY
                && endTile.getAllegiance() == Allegiance.EMPTY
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

            if (newRow == 0 || newRow == checkerBoard.getNumOfRows() - 1) {
                return;
            }

            getDiagonalCapturePositions(nextAndCapturePositions, newPosition, checkerBoard);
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
            } else if (this instanceof Piece) {
                returnString += "Piece";
            }

            return returnString;
        }

    }

}
