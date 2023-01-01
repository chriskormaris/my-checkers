package com.chriskormaris.mycheckers.api.checker;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.util.Utilities;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class Piece extends Checker {

    public Piece(Allegiance allegiance) {
        super(allegiance);
    }

    @Override
    public Checker makeCopy() {
        return new Piece(super.getAllegiance());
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

        if (!(checker instanceof Piece)) {
            return nextAndCapturePositions;
        }

        getDiagonalNoCapturePositions(nextAndCapturePositions, initialPosition, checkersBoard);
        // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

        getDiagonalCapturePositions(nextAndCapturePositions, initialPosition, checkersBoard);
        // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

        return nextAndCapturePositions;
    }

}
