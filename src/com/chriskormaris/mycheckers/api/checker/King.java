package com.chriskormaris.mycheckers.api.checker;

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
    public Checker makeCopy() {
        return new King(super.getAllegiance());
    }

    @Override
    public Map<String, Set<String>> getNextAndCapturePositions(String initialPosition, CheckersBoard checkersBoard) {
        // System.out.println("initialPosition: " + initialPosition);

        Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();

        // First, find the row && the column
        // that corresponds to the given initialPosition String.
        int row = Utilities.getRowFromPosition(initialPosition, checkersBoard.getNumOfRows());
        int column = Utilities.getColumnFromPosition(initialPosition);
        Checker checker = checkersBoard.getGameBoard()[row][column];

        if (!(checker instanceof King)) {
            return nextAndCapturePositions;
        }

        Map<String, Set<String>> nextNoCapturePositions = new HashMap<>();
        getDiagonalNoCapturePositions(nextNoCapturePositions, initialPosition, checkersBoard);
        // System.out.println("nextNoCapturePositions: " + nextNoCapturePositions);

        getDiagonalCapturePositions(nextAndCapturePositions, initialPosition, checkersBoard);
        // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

        // Merge two HashMaps into one, keeping the values of the HashMap "nextAndCapturePositions",
        // where the keys are the same.
        Map<String, Set<String>> mergedNextPositions = new HashMap<>(nextNoCapturePositions);
        nextAndCapturePositions.forEach(
                (key, value) -> mergedNextPositions.merge(key, value, (v1, v2) -> new HashSet<>(v2)));
        // System.out.println("mergedNextPositions: " + mergedNextPositions);

        // If the next position is after an opponent's checker position,
        // we should set all the opponent checkers to there as capture checkers.

        // Forward left positions.
        updateMergedNextPositions(
                mergedNextPositions,
                initialPosition,
                checkersBoard,
                Constants.FORWARD,
                Constants.LEFT
        );

        // Forward right positions.
        updateMergedNextPositions(
                mergedNextPositions,
                initialPosition,
                checkersBoard,
                Constants.FORWARD,
                Constants.RIGHT
        );

        // Backwards right positions.
        updateMergedNextPositions(
                mergedNextPositions,
                initialPosition,
                checkersBoard,
                Constants.BACKWARDS,
                Constants.RIGHT
        );

        // Backwards left positions.
        updateMergedNextPositions(
                mergedNextPositions,
                initialPosition,
                checkersBoard,
                Constants.BACKWARDS,
                Constants.LEFT
        );

        // System.out.println("mergedNextPositions: " + mergedNextPositions);
        return mergedNextPositions;
    }


    void updateMergedNextPositions(
            Map<String, Set<String>> mergedNextPositions,
            String initialPosition,
            CheckersBoard checkersBoard,
            boolean forwardOrBackwards,
            boolean leftOrRight
    ) {
        int row = Utilities.getRowFromPosition(initialPosition, checkersBoard.getNumOfRows());
        int column = Utilities.getColumnFromPosition(initialPosition);

        int newColumn = 0;
        int previousNewRow = 0;
        int previousNewColumn = 0;

        int counter = 1;

        List<Integer> is;
        if (forwardOrBackwards == Constants.FORWARD) {
            is = Utilities.intRange(0, row);
            Collections.reverse(is);
        } else {
            is = Utilities.intRange(row + 1, checkersBoard.getNumOfRows());
        }

        Set<String> capturePositions = new HashSet<>();
        for (Integer newRow : is) {

            if (forwardOrBackwards == Constants.FORWARD) {
                previousNewRow = newRow + 1;
                if (previousNewRow > checkersBoard.getNumOfRows() - 1) {
                    previousNewRow = checkersBoard.getNumOfRows() - 1;
                }
            } else if (forwardOrBackwards == Constants.BACKWARDS) {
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

            String newPosition = Utilities.getPositionByRowCol(newRow, newColumn, checkersBoard.getNumOfRows());

            Checker previousNewChecker = checkersBoard.getGameBoard()[previousNewRow][previousNewColumn];
            Checker currentChecker = checkersBoard.getGameBoard()[newRow][newColumn];
            // If there are two checkers next to each other, in the same diagonal,
			// or if the current tile contains a checker with the same allegiance as the initial checker, then stop.
            if (previousNewChecker != this
                    && checkersBoard.getGameBoard()
                    [previousNewRow][previousNewColumn].getAllegiance() != Allegiance.EMPTY
                    && currentChecker.getAllegiance() != Allegiance.EMPTY
                || currentChecker.getAllegiance() == this.getAllegiance()) {
                return;
            }

            if (this.getAllegiance() != currentChecker.getAllegiance()
                    && currentChecker.getAllegiance() != Allegiance.EMPTY) {
                capturePositions.add(newPosition);
            } else if (currentChecker.getAllegiance() == Allegiance.EMPTY) {
                mergedNextPositions.put(newPosition, new HashSet<>(capturePositions));
            }
            counter++;
        }
    }

}
