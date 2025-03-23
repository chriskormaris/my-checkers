package com.chriskormaris.mycheckers.api.ai;

import com.chriskormaris.mycheckers.api.checkers_board.CheckersBoard;
import com.chriskormaris.mycheckers.api.checkers_board.Move;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.square.Square;
import com.chriskormaris.mycheckers.api.util.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class RandomChoiceAI extends AI {

	private static final Random RANDOM = new Random();

	public RandomChoiceAI() {
		super(Constants.BLACK);
	}

	public RandomChoiceAI(boolean aiPlayer) {
		super(aiPlayer);
	}

	// Initiates the random move.
	@Override
	public Move getNextMove(CheckersBoard checkersBoard) {
		String randomAiStartingPosition = "";
		String randomAiEndingPosition = "";

		// This map is used for the Random AI implementation.
		Map<String, Set<String>> randomStartingEndingPositions = new HashMap<>();

		/* STEP 1. Random starting position. */
		if (checkersBoard.whitePlays() && whitePlays() || checkersBoard.blackPlays() && blackPlays()) {
			for (int i = 0; i < checkersBoard.getNumOfRows(); i++) {
				for (int j = 0; j < checkersBoard.getNumOfColumns(); j++) {
					Square currentSquare = checkersBoard.getGameBoard()[i][j];
					if (whitePlays() && currentSquare.isWhite()
							|| blackPlays() && currentSquare.isBlack()) {

						String randomStartingPosition = checkersBoard.getPositionByRowCol(i, j);

						Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
						boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);
						Map<String, Set<String>> nextAndCapturePositions = checkersBoard
								.getNextAndCapturePositions(randomStartingPosition);
						if (captureMoveExists) {
							checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
						}

						Set<String> randomEndingPositions = nextAndCapturePositions.keySet();

						if (!randomEndingPositions.isEmpty()) {
							randomStartingEndingPositions.put(randomStartingPosition, randomEndingPositions);
						}

					}
				}
			}

			List<String> keys = new ArrayList<>(randomStartingEndingPositions.keySet());
			if (!randomStartingEndingPositions.isEmpty()) {
				int randomStartingPositionIndex = RANDOM.nextInt(randomStartingEndingPositions.size());
				randomAiStartingPosition = keys.get(randomStartingPositionIndex);
			}

		}

		/* STEP 2. Random ending position. */
		Set<String> possibleEndingPositions = randomStartingEndingPositions.get(randomAiStartingPosition);

		// Get a random element from the set.
		int randomEndingPositionIndex = RANDOM.nextInt(possibleEndingPositions.size());
		int i = 0;
		for (String possibleEndingPosition : possibleEndingPositions) {
			if (i == randomEndingPositionIndex) {
				randomAiEndingPosition = possibleEndingPosition;
				break;
			}
			i++;
		}

		Allegiance playerAllegiance = checkersBoard.whitePlays() ? Allegiance.WHITE : Allegiance.BLACK;
		boolean captureMoveExists = checkersBoard.checkIfCapturePositionExists(playerAllegiance);

		Map<String, Set<String>> nextAndCapturePositions = checkersBoard
				.getNextAndCapturePositions(randomAiStartingPosition);
		if (captureMoveExists) {
			checkersBoard.removeNoCapturePositions(nextAndCapturePositions);
		}

		Set<String> capturePositions = nextAndCapturePositions.get(randomAiEndingPosition);

		return new Move(randomAiStartingPosition, randomAiEndingPosition, capturePositions, checkersBoard.evaluate());
	}

}