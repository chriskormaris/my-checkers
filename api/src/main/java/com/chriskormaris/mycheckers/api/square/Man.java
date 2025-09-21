package com.chriskormaris.mycheckers.api.square;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.util.Constants;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class Man extends Checker {

	public Man(Allegiance allegiance) {
		super(allegiance);
	}

	@Override
	public Map<String, Set<String>> getNextAndCapturePositions(String startingPosition, CheckersBoard checkersBoard) {
		Map<String, Set<String>> nextAndCapturePositions = new HashMap<>();

		// First, find the row && the column
		// that corresponds to the given startingPosition String.
		int row = checkersBoard.getRowFromPosition(startingPosition);
		int column = checkersBoard.getColumnFromPosition(startingPosition);
		Square square = checkersBoard.getGameBoard()[row][column];

		if (!square.isMan()) {
			return nextAndCapturePositions;
		}

		getDiagonalNoCapturePositions(nextAndCapturePositions, startingPosition, checkersBoard);

		getDiagonalCapturePositions(nextAndCapturePositions, startingPosition, checkersBoard);

		return nextAndCapturePositions;
	}

	@Override
	public char getSymbol() {
		return isWhite() ? Constants.WHITE_MAN_CHAR : Constants.BLACK_MAN_CHAR;
	}

}
