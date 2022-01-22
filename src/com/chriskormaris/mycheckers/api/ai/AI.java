package com.chriskormaris.mycheckers.api.ai;
/*
 * Athens 2021
 *
 * Created on : 2021-09-16
 * Author     : Christos Kormaris
 */

import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.checker_board.Move;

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

    public abstract Move getNextMove(CheckerBoard checkerBoard);

}
