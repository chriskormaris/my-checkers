package com.chriskormaris.mycheckers.api.square;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import lombok.Getter;

import java.util.Map;
import java.util.Set;

@Getter
public abstract class Square {

	// 3 enumerations: WHITE, BLACK, NONE
	private final Allegiance allegiance;

	public Square(Allegiance allegiance) {
		this.allegiance = allegiance;
	}

	public boolean isChecker() {
		return this instanceof Checker;
	}

	public boolean isEmpty() {
		return this instanceof EmptySquare;
	}

	public boolean isPiece() {
		return this instanceof Piece;
	}

	public boolean isKing() {
		return this instanceof King;
	}

	public boolean isWhite() {
		return this.allegiance.isWhite();
	}

	public boolean isBlack() {
		return this.allegiance.isBlack();
	}

	public abstract Map<String, Set<String>> getNextAndCapturePositions(
			String startingPosition,
			CheckersBoard checkersBoard
	);

	@Override
	public String toString() {
		if (isEmpty()) {
			return "Empty Square";
		} else {
			String returnString = "";
			if (this.allegiance.isWhite()) {
				returnString += "White ";
			} else if (this.allegiance.isBlack()) {
				returnString += "Black ";
			}

			if (isPiece()) {
				returnString += "Piece";
			} else if (isKing()) {
				returnString += "King";
			}

			return returnString;
		}
	}

}
