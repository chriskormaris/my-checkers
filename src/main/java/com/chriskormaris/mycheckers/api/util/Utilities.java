package com.chriskormaris.mycheckers.api.util;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptySquare;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;


@UtilityClass
public class Utilities {


	public Checker getChecker(char checkerChar) {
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
		return new EmptySquare();
	}


	public char getCheckerChar(Checker checker) {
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
		if (!(checker instanceof EmptySquare)) {
			System.err.println("Invalid checker value \"" + checker + "\"!");
		}
		return '-';
	}


	public Checker[][] copyGameBoard(Checker[][] otherGameBoard) {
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


	public double getCheckerValue(Checker checker) {
		double value = 0;
		if (checker instanceof Piece) {
			value = Constants.PIECE_VALUE;
		} else if (checker instanceof King) {
			value = Constants.KING_VALUE;
		}
		return value;
	}

	public List<Integer> intRange(int startInclusive, int endExclusive) {
		List<Integer> integerRangeList = new ArrayList<>();
		for (int i = startInclusive; i < endExclusive; i++) {
			integerRangeList.add(i);
		}
		return integerRangeList;
	}

}
