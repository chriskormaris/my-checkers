package com.chriskormaris.mycheckers.api.checker;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class EmptyTile extends Checker {

    public EmptyTile() {
        super(Allegiance.EMPTY);
    }

    @Override
    public Checker makeCopy() {
        return new EmptyTile();
    }

    @Override
    public Map<String, Set<String>> getNextAndCapturePositions(String position, CheckersBoard checkersBoard) {
        return new HashMap<>();
    }

}
