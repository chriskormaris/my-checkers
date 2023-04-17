package com.chriskormaris.mycheckers.api.checkers_board;

import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/* A class describing a move in the board
 * Every produced child corresponds to a move,
 * and we need to keep the moves as well as the states.
 */
@Getter
@Setter
@ToString
public class Move {

	private String positionStart;
	private String positionEnd;

	private Set<String> capturePositions;

	private double value;

	public Move() {
		this.positionStart = "A1";
		this.positionEnd = "A1";
		this.capturePositions = new HashSet<>();
		this.value = 0;
	}

	public Move(String positionStart, String positionEnd, Set<String> capturePositions) {
		this.positionStart = positionStart;
		this.positionEnd = positionEnd;
		if (capturePositions != null) {
			this.capturePositions = new HashSet<>(capturePositions);
		} else {
			this.capturePositions = new HashSet<>();
		}
		this.value = 0;
	}

	public Move(String positionStart, String positionEnd, Set<String> capturePositions, double value) {
		this.positionStart = positionStart;
		this.positionEnd = positionEnd;
		if (capturePositions != null) {
			this.capturePositions = new HashSet<>(capturePositions);
		} else {
			this.capturePositions = new HashSet<>();
		}
		this.value = value;
	}

	public Move(int value) {
		this.positionStart = "A1";
		this.positionEnd = "A1";
		this.capturePositions = new HashSet<>();
		this.value = value;
	}

	public Move(Move otherMove) {
		this.positionStart = otherMove.getPositionStart();
		this.positionEnd = otherMove.getPositionEnd();
		if (otherMove.getCapturePositions() != null) {
			this.capturePositions = new HashSet<>(otherMove.getCapturePositions());
		} else {
			this.capturePositions = new HashSet<>();
		}
		this.value = otherMove.getValue();
	}

}
