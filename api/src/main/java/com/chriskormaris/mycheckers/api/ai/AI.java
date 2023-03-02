package com.chriskormaris.mycheckers.api.ai;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;

public abstract class AI {

	// Variable that holds which player plays.
	private final boolean aiPlayer;

	public AI(boolean aiPlayer) {
		this.aiPlayer = aiPlayer;
	}

	public boolean whitePlays() {
		return aiPlayer;
	}

	public boolean blackPlays() {
		return !aiPlayer;
	}

	public abstract Move getNextMove(CheckersBoard checkersBoard);

}
