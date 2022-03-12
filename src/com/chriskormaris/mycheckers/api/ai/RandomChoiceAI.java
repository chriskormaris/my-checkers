package com.chriskormaris.mycheckers.api.ai;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker_board.CheckerBoard;
import com.chriskormaris.mycheckers.api.checker_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.Utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class RandomChoiceAI extends AI {

    public RandomChoiceAI() {
        super(Constants.BLACK);
    }

    public RandomChoiceAI(boolean aiPlayer) {
        super(aiPlayer);
    }

    // Initiates the random move.
    @Override
    public Move getNextMove(CheckerBoard checkerBoard) {

        String randomAiStartingPosition = "";
        String randomAiEndingPosition = "";

        // This map is used for the Random AI implementation.
        Map<String, Set<String>> randomStartingEndingPositions = new HashMap<>();

        /* STEP 1. Random starting position. */
        if (checkerBoard.whitePlays() && getAiPlayer() == Constants.WHITE
                ||
                checkerBoard.blackPlays() && getAiPlayer() == Constants.BLACK) {
            for (int i = 0; i < checkerBoard.getNumOfRows(); i++) {
                for (int j = 0; j < checkerBoard.getNumOfColumns(); j++) {
                    Checker currentChecker = checkerBoard.getGameBoard()[i][j];
                    if (getAiPlayer() == Constants.WHITE && currentChecker.getAllegiance() == Allegiance.WHITE
                            || getAiPlayer() == Constants.BLACK && currentChecker.getAllegiance() == Allegiance.BLACK) {

                        String randomStartingPosition = Utilities.getPositionByRowCol(i, j, checkerBoard.getNumOfRows());

                        Allegiance playerAllegiance = checkerBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
                        boolean captureMoveExists = checkerBoard.checkIfCapturePositionExists(playerAllegiance);
                        Map<String, Set<String>> nextAndCapturePositions = checkerBoard.getNextAndCapturePositions(randomStartingPosition);
                        if (captureMoveExists) {
                            checkerBoard.removeNoCapturePositions(nextAndCapturePositions);
                        }

                        Set<String> randomEndingPositions = nextAndCapturePositions.keySet();

                        if (randomEndingPositions.size() > 0) {
                            randomStartingEndingPositions.put(randomStartingPosition, randomEndingPositions);
                            // System.out.println("randomStartingPosition: " + randomStartingPosition + " -> " + randomEndingPositions);
                        }

                    }
                }
            }

            Random r = new Random();
            List<String> keys = new ArrayList<>(randomStartingEndingPositions.keySet());
            if (randomStartingEndingPositions.size() > 0) {
                int randomStartingPositionIndex = r.nextInt(randomStartingEndingPositions.size());
                // System.out.println("randomStartingPositionIndex: " + randomStartingPositionIndex);
                randomAiStartingPosition = keys.get(randomStartingPositionIndex);
            }

        }
        // System.out.println("random starting position: " + randomAiStartingPosition);

        /* STEP 2. Random ending position. */
        Set<String> possibleEndingPositions = randomStartingEndingPositions.get(randomAiStartingPosition);

        // Get a random element from the set.
        Random r = new Random();
        int randomEndingPositionIndex = r.nextInt(possibleEndingPositions.size());
        // System.out.println("randomEndingPositionIndex: " + randomEndingPositionIndex);
        int i = 0;
        for (String possibleEndingPosition : possibleEndingPositions) {
            if (i == randomEndingPositionIndex) {
                randomAiEndingPosition = possibleEndingPosition;
                break;
            }
            i++;
        }
        // System.out.println("random ending position: " + randomAiEndingPosition);

        // checkerBoard.moveCheckerFromAPositionToAnother(randomAiStartingPosition, randomAiEndingPosition, true);
        // hideHintPositions(possibleEndingPositions);

        Allegiance playerAllegiance = checkerBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
        boolean captureMoveExists = checkerBoard.checkIfCapturePositionExists(playerAllegiance);
        // int currentRow = Utilities.getRowFromPosition(randomAiStartingPosition);
        // int currentColumn = Utilities.getColumnFromPosition(randomAiStartingPosition);
        // Checker checker = checkerBoard.getGameBoard()[currentRow][currentColumn];
        Map<String, Set<String>> nextAndCapturePositions = checkerBoard.getNextAndCapturePositions(randomAiStartingPosition);
        if (captureMoveExists) {
            checkerBoard.removeNoCapturePositions(nextAndCapturePositions);
        }

        Set<String> capturePositions = nextAndCapturePositions.get(randomAiEndingPosition);

        return new Move(randomAiStartingPosition, randomAiEndingPosition, capturePositions, checkerBoard.evaluate());
    }

}