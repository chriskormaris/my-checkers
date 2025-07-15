package com.chriskormaris.mycheckers.api.util;

import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.square.EmptySquare;
import com.chriskormaris.mycheckers.api.square.King;
import com.chriskormaris.mycheckers.api.square.Piece;
import com.chriskormaris.mycheckers.api.square.Square;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Utilities {

	public static Square getChecker(char symbol) {
		if (symbol == Constants.WHITE_PIECE_CHAR) {
			return new Piece(Allegiance.WHITE);
		} else if (symbol == Constants.WHITE_KING_CHAR) {
			return new King(Allegiance.WHITE);
		}

		if (symbol == Constants.BLACK_PIECE_CHAR) {
			return new Piece(Allegiance.BLACK);
		} else if (symbol == Constants.BLACK_KING_CHAR) {
			return new King(Allegiance.BLACK);
		}

		if (symbol != '-') {
			System.err.println("Invalid checker character \"" + symbol + "\"!");
		}
		return EmptySquare.getInstance();
	}

	public static Square[][] copyGameBoard(Square[][] otherGameBoard) {
		int n1 = otherGameBoard.length;
		int n2 = otherGameBoard[0].length;

		Square[][] newGameBoard = new Square[n1][n2];
		for (int i = 0; i < n1; i++) {
			System.arraycopy(otherGameBoard[i], 0, newGameBoard[i], 0, n2);
		}
		return newGameBoard;
	}

	public static int getCheckerValue(Square square) {
		if (square.isPiece()) {
			return Constants.PIECE_VALUE;
		} else if (square.isKing()) {
			return Constants.KING_VALUE;
		}
		return 0;
	}

	public static List<Integer> intRange(int startInclusive, int endExclusive) {
		List<Integer> integerRangeList = new ArrayList<>();
		for (int i = startInclusive; i < endExclusive; i++) {
			integerRangeList.add(i);
		}
		return integerRangeList;
	}

}
