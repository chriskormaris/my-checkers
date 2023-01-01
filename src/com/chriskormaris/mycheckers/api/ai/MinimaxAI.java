package com.chriskormaris.mycheckers.api.ai;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
import com.chriskormaris.mycheckers.api.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MinimaxAI extends AI {

    // Variable that holds the maximum depth the MinimaxAi algorithm will reach for this player.
    private int maxDepth;

    public MinimaxAI() {
        super(Constants.BLACK);
        maxDepth = 2;
    }

    public MinimaxAI(int maxDepth, boolean aiPlayer) {
        super(aiPlayer);
        this.maxDepth = maxDepth;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    @Override
    public Move getNextMove(CheckersBoard checkersBoard) {
        // If White plays, then it wants to maximize the heuristics value.
        if (getAiPlayer() == Constants.WHITE) {
            return max(new CheckersBoard(checkersBoard), 0);
        }
        // If Black plays, then it wants to minimize the heuristics value.
        else {
            return min(new CheckersBoard(checkersBoard), 0);
        }
    }

    // The max and min functions are called interchangeably, one after another until a max depth is reached
    private Move max(CheckersBoard checkersBoard, int depth) {
        Random r = new Random();

        /* If MAX is called on a state that is terminal or after a maximum depth is reached,
         * then a heuristic is calculated on the state and the move returned.
         */
        if ((checkersBoard.checkForTerminalState()) || (depth == maxDepth)) {
            // System.out.println("max, depth: " + depth + ", lastMove -> " + checkerBoard.getLastMove());
            return new Move(checkersBoard.getLastMove());
        }
        // The children-moves of the state are calculated
        List<CheckersBoard> children = new ArrayList<>(checkersBoard.getChildren(Constants.WHITE));
        if (children.size() == 1) {
            return children.get(0).getLastMove();
        }

        Move maxMove = new Move(Integer.MIN_VALUE);
        for (CheckersBoard child : children) {
            // And for each child min is called, on a lower depth
            Move move = min(child, depth + 1);
            // The child-move with the greatest value is selected and returned by max
            if (move.getValue() >= maxMove.getValue()) {
                if ((move.getValue() == maxMove.getValue())) {
                    // If the heuristic has the same value then we randomly choose one of the two moves
                    if (r.nextInt(2) == 0) {
                        maxMove.setPositions(child.getLastMove().getPositions());
                        maxMove.setCapturePositions(child.getLastMove().getCapturePositions());
                        maxMove.setValue(move.getValue());
                    }
                } else {
                    maxMove.setPositions(child.getLastMove().getPositions());
                    maxMove.setCapturePositions(child.getLastMove().getCapturePositions());
                    maxMove.setValue(move.getValue());
                }
            }
        }
        // System.out.println("max, depth: " + depth + ", maxMove -> " + maxMove);
        return maxMove;
    }

    // Min works similarly to max
    private Move min(CheckersBoard checkersBoard, int depth) {
        Random r = new Random();

        if ((checkersBoard.checkForTerminalState()) || (depth == maxDepth)) {
            // System.out.println("min, depth: " + depth + ", lastMove -> " + checkerBoard.getLastMove());
            return new Move(checkersBoard.getLastMove());
        }
        List<CheckersBoard> children = new ArrayList<>(checkersBoard.getChildren(Constants.BLACK));
        if (children.size() == 1) {
            return children.get(0).getLastMove();
        }

        Move minMove = new Move(Integer.MAX_VALUE);
        for (CheckersBoard child : children) {
            Move move = max(child, depth + 1);
            if (move.getValue() <= minMove.getValue()) {
                if ((move.getValue() == minMove.getValue())) {
                    if (r.nextInt(2) == 0) {
                        minMove.setPositions(child.getLastMove().getPositions());
                        minMove.setCapturePositions(child.getLastMove().getCapturePositions());
                        minMove.setValue(move.getValue());
                    }
                } else {
                    minMove.setPositions(child.getLastMove().getPositions());
                    minMove.setCapturePositions(child.getLastMove().getCapturePositions());
                    minMove.setValue(move.getValue());
                }
            }
        }
        // System.out.println("min, depth: " + depth + ", minMove -> " + minMove);
        return minMove;
    }

}
