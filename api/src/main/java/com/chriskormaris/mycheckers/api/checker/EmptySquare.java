package com.chriskormaris.mycheckers.api.checker;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class EmptySquare extends Checker {

	public EmptySquare() {
		super(Allegiance.NONE);
	}

	@Override
	public Map<String, Set<String>> getNextAndCapturePositions(String startingPosition, CheckersBoard checkersBoard) {
		return new HashMap<>();
	}

}
