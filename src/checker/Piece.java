package checker;

import java.util.*;

import checker_board.CheckerBoard;
import enumeration.Allegiance;
import utility.Utilities;


public class Piece extends Checker {

    public Piece(Allegiance allegiance) {
        super(allegiance);
    }

    @Override
    public Checker makeCopy() {
        return new checker.Piece(super.getAllegiance());
    }

    @Override
    public Map<String, Set<String>> getNextAndCapturePositions(String initialPosition, CheckerBoard checkerBoard) {
        // System.out.println("initialPosition: " + initialPosition);

        Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();


        // First, find the row && the column
        // that corresponds to the given initialPosition String.
        int row = Utilities.getRowFromPosition(initialPosition);
        int column = Utilities.getColumnFromPosition(initialPosition);
        Checker checker = checkerBoard.getGameBoard()[row][column];

        if (!(checker instanceof checker.Piece)) {
            return nextAndCapturePositions;
        }

        getDiagonalNoCapturePositions(nextAndCapturePositions, initialPosition, checkerBoard);
        // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

        getDiagonalCapturePositions(nextAndCapturePositions, initialPosition, checkerBoard);
        // System.out.println("nextAndCapturePositions: " + nextAndCapturePositions);

        return nextAndCapturePositions;
    }

}
