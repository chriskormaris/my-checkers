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

	public static Square getChecker(char checkerChar) {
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

	public static char getCheckerChar(Square square) {
		if (square.isWhite()) {
			if (square.isPiece()) {
				return Constants.WHITE_PIECE;
			} else if (square.isKing()) {
				return Constants.WHITE_KING;
			}
		} else if (square.isBlack()) {
			if (square.isPiece()) {
				return Constants.BLACK_PIECE;
			} else if (square.isKing()) {
				return Constants.BLACK_KING;
			}
		}
		if (square.isChecker()) {
			System.err.println("Invalid checker value \"" + square + "\"!");
		}
		return '-';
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
