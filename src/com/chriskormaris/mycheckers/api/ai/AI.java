package com.chriskormaris.mycheckers.api.ai;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;

public abstract class AI {

    // Variable that holds which player plays.
    private boolean aiPlayer;

    public AI(boolean aiPlayer) {
        this.aiPlayer = aiPlayer;
    }

    public boolean getAiPlayer() {
        return aiPlayer;
    }

    public void setAiPlayer(boolean aiPlayer) {
        this.aiPlayer = aiPlayer;
    }

    public abstract Move getNextMove(CheckersBoard checkersBoard);

}
