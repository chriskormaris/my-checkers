package com.chriskormaris.mycheckers.api.checker;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class Piece extends Checker {

	public Piece(Allegiance allegiance) {
		super(allegiance);
	}

	@Override
	public Map<String, Set<String>> getNextAndCapturePositions(String startingPosition, CheckersBoard checkersBoard) {
		Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();

		// First, find the row && the column
		// that corresponds to the given startingPosition String.
		int row = checkersBoard.getRowFromPosition(startingPosition);
		int column = checkersBoard.getColumnFromPosition(startingPosition);
		Checker checker = checkersBoard.getGameBoard()[row][column];

		if (!(checker instanceof Piece)) {
			return nextAndCapturePositions;
		}

		getDiagonalNoCapturePositions(nextAndCapturePositions, startingPosition, checkersBoard);

		getDiagonalCapturePositions(nextAndCapturePositions, startingPosition, checkersBoard);

		return nextAndCapturePositions;
	}

}
