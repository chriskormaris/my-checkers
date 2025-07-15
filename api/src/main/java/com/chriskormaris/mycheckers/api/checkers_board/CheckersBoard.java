package com.chriskormaris.mycheckers.api.checkers_board;

import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameResult;
import com.chriskormaris.mycheckers.api.square.Checker;
import com.chriskormaris.mycheckers.api.square.EmptySquare;
import com.chriskormaris.mycheckers.api.square.King;
import com.chriskormaris.mycheckers.api.square.Piece;
import com.chriskormaris.mycheckers.api.square.Square;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.FenUtils;
import com.chriskormaris.mycheckers.api.util.Utilities;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;


@Getter
@Setter
public class CheckersBoard {

	private int numOfRows;
	private int numOfColumns;

	private int numOfCheckers;

	/* Immediate move that led to this board. */
	private Move lastMove;


	/*
	 * The CheckerBoard's gameBoard:
	 *
	 *      A     B     C     D     E     F     G     H
	 *   _________________________________________________
	 * 8 |(0,0)|(0,1)|(0,2)|(0,3)|(0,4)|(0,5)|(0,6)|(0,7)| 8
	 * 7 |(1,0)|(1,1)|(1,2)|(1,3)|(1,4)|(1,5)|(1,6)|(1,7)| 7
	 * 6 |(2,0)|(2,1)|(2,2)|(2,3)|(2,4)|(2,5)|(2,6)|(2,7)| 6
	 * 5 |(3,0)|(3,1)|(3,2)|(3,3)|(3,4)|(3,5)|(3,6)|(3,7)| 5
	 * 4 |(4,0)|(4,1)|(4,2)|(4,3)|(4,4)|(4,5)|(4,6)|(4,7)| 4
	 * 3 |(5,0)|(5,1)|(5,2)|(5,3)|(5,4)|(5,5)|(5,6)|(5,7)| 3
	 * 2 |(6,0)|(6,1)|(6,2)|(6,3)|(6,4)|(6,5)|(6,6)|(6,7)| 2
	 * 1 |(7,0)|(7,1)|(7,2)|(7,3)|(7,4)|(7,5)|(7,6)|(7,7)| 1
	 *   -------------------------------------------------
	 *      A     B     C     D     E     F     G     H
	 * E.g: A1 = (7,0), H8 = (0,7), B3 = (5,1), C2 = (6,2) etc. */
	private Square[][] gameBoard;

	/* The player who plays next. True is for White. False is for Black.
	 * The player who control the white checkers plays first. */
	private boolean player;

	/* This variable is used to determine a draw,
	 * if no checker has been captured in 50 full-moves (100 half-moves). */
	private int halfMoveClock;

	/* 1 fullMove corresponds to 2 halfMoves. */
	private int halfMoveNumber;

	public GameResult gameResult;

	private int lastCapturedCheckersValue;

	// These variables should be used on the GUI implementation.
	private Set<String> positionsToRemove;
	private Map<String, Square> checkersToPlace;

	// This stack of "String" objects is used to check for a threefold repetition of the current Checkers board position.
	private Stack<String> previousHalfMoveFenPositions;

	private boolean capture;

	public CheckersBoard() {
		this(Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS, Constants.DEFAULT_NUM_OF_CHECKERS);
	}

	public CheckersBoard(int numOfRowsAndColumns, int numOfCheckers) {
		this.numOfRows = numOfRowsAndColumns;
		this.numOfColumns = numOfRowsAndColumns;
		this.numOfCheckers = numOfCheckers;

		this.lastMove = new Move();

		this.gameBoard = new Square[numOfRows][numOfColumns];
		placeCheckersToStartingPositions(numOfCheckers);

		// this.gameBoard = PositionUtilities.createGameBoard(this, Constants.DEFAULT_STARTING_PIECES);

		this.player = Constants.WHITE;  // White plays first.

		this.halfMoveClock = 0;
		this.halfMoveNumber = 1;

		this.gameResult = GameResult.NONE;

		this.lastCapturedCheckersValue = 0;

		this.positionsToRemove = new HashSet<>();
		this.checkersToPlace = new HashMap<>();

		this.previousHalfMoveFenPositions = new Stack<>();
	}

	// Copy constructor
	public CheckersBoard(CheckersBoard otherBoard) {
		this.numOfRows = otherBoard.getNumOfRows();
		this.numOfColumns = otherBoard.getNumOfColumns();
		this.numOfCheckers = otherBoard.getNumOfCheckers();

		this.lastMove = new Move(otherBoard.lastMove);

		this.gameBoard = Utilities.copyGameBoard(otherBoard.getGameBoard());

		this.player = otherBoard.whitePlays();

		this.halfMoveClock = otherBoard.getHalfMoveClock();
		this.halfMoveNumber = otherBoard.getHalfMoveNumber();

		this.gameResult = otherBoard.getGameResult();

		this.lastCapturedCheckersValue = otherBoard.getLastCapturedCheckersValue();

		this.positionsToRemove = new HashSet<>(otherBoard.getPositionsToRemove());
		this.checkersToPlace = new HashMap<>(otherBoard.getCheckersToPlace());

		this.previousHalfMoveFenPositions = (Stack<String>) otherBoard.getPreviousHalfMoveFenPositions().clone();

		this.capture = otherBoard.isCapture();
	}

	public void placeCheckersToStartingPositions(int numOfCheckers) {
		if (numOfCheckers == 12) {
			this.gameBoard = new Square[][]{
					{EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK),
							EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK)},
					{new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(),
							new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK),
							EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK)},
					{EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(),
							EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(),
							EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance()},
					{new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(),
							new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE),
							EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE)},
					{new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(),
							new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance()},
			};
		} else {
			this.gameBoard = new Square[][]{
					{EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK),
							EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK)},
					{new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance(),
							new Piece(Allegiance.BLACK), EmptySquare.getInstance(), new Piece(Allegiance.BLACK), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(),
							EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(),
							EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(),
							EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(),
							EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance(), EmptySquare.getInstance()},
					{EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE),
							EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE)},
					{new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance(),
							new Piece(Allegiance.WHITE), EmptySquare.getInstance(), new Piece(Allegiance.WHITE), EmptySquare.getInstance()}
			};
		}
	}

	// ALTERNATIVE
    /*
    public void placeCheckersToStartingPositions(int numOfCheckers) {
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                this.gameBoard[i][j] = EmptySquare.getInstance();
            }
        }

        this.gameBoard[0][1] = new Piece(Allegiance.BLACK);  // B8
        this.gameBoard[0][3] = new Piece(Allegiance.BLACK);  // D8
        this.gameBoard[0][5] = new Piece(Allegiance.BLACK);  // F8
        this.gameBoard[0][7] = new Piece(Allegiance.BLACK);  // H8
        this.gameBoard[1][0] = new Piece(Allegiance.BLACK);  // A7
        this.gameBoard[1][2] = new Piece(Allegiance.BLACK);  // C7
        this.gameBoard[1][4] = new Piece(Allegiance.BLACK);  // E7
        this.gameBoard[1][6] = new Piece(Allegiance.BLACK);  // G7
        if (numOfCheckers == 12) {
            this.gameBoard[2][1] = new Piece(Allegiance.BLACK);  // B6
            this.gameBoard[2][3] = new Piece(Allegiance.BLACK);  // D6
            this.gameBoard[2][5] = new Piece(Allegiance.BLACK);  // F6
            this.gameBoard[2][7] = new Piece(Allegiance.BLACK);  // H6
        }

        if (numOfCheckers == 12) {
            this.gameBoard[5][0] = new Piece(Allegiance.WHITE);  // A3
            this.gameBoard[5][2] = new Piece(Allegiance.WHITE);  // C3
            this.gameBoard[5][4] = new Piece(Allegiance.WHITE);  // E3
            this.gameBoard[5][6] = new Piece(Allegiance.WHITE);  // G3
        }
        this.gameBoard[6][1] = new Piece(Allegiance.WHITE);  // B2
        this.gameBoard[6][3] = new Piece(Allegiance.WHITE);  // D2
        this.gameBoard[6][5] = new Piece(Allegiance.WHITE);  // F2
        this.gameBoard[6][7] = new Piece(Allegiance.WHITE);  // H2
        this.gameBoard[7][0] = new Piece(Allegiance.WHITE);  // A1
        this.gameBoard[7][2] = new Piece(Allegiance.WHITE);  // C1
        this.gameBoard[7][4] = new Piece(Allegiance.WHITE);  // E1
        this.gameBoard[7][6] = new Piece(Allegiance.WHITE);  // G1
    }
    */

	// Make a move; it places a letter in the board.
	// The parameter "displayMove" should be set to true when we
	// make the move on the actual board. If the method is called
	// while searching for a win, then the parameter "displayMove" should be set to false.
	public void makeMove(Move move, boolean displayMove) {
		String positionStart = move.getPositionStart();
		String positionEnd = move.getPositionEnd();
		Set<String> capturePositions = move.getCapturePositions();

		int rowStart = getRowFromPosition(positionStart);
		int columnStart = getColumnFromPosition(positionStart);
		Square square = this.gameBoard[rowStart][columnStart];

		int rowEnd = getRowFromPosition(positionEnd);
		int columnEnd = getColumnFromPosition(positionEnd);
		Square endSquare = this.gameBoard[rowEnd][columnEnd];

		// Allow only valid moves, for all the checkers.
		// Move only if the square is empty or the square contains an opponent checker.
		// Also allow promotion moves.
		if (endSquare.isEmpty() || square.getAllegiance() != endSquare.getAllegiance()) {
			previousHalfMoveFenPositions.push(FenUtils.getFenPositionFromCheckersBoard(this));

			// Remove captured checkers implementation here.
			for (String capturePosition : capturePositions) {
				if (!capturePosition.equals(positionEnd)) {
					int row = getRowFromPosition(capturePosition);
					int column = getColumnFromPosition(capturePosition);
					this.gameBoard[row][column] = EmptySquare.getInstance();
				}
			}

			for (String capturePosition : getLastMove().getCapturePositions()) {
				int captureRow = getRowFromPosition(capturePosition);
				int captureColumn = getColumnFromPosition(capturePosition);
				Square captureSquare = this.gameBoard[captureRow][captureColumn];

				this.lastCapturedCheckersValue += Utilities.getCheckerValue(captureSquare);
			}

			this.gameBoard[rowStart][columnStart] = EmptySquare.getInstance();
			this.gameBoard[rowEnd][columnEnd] = square;
			if (displayMove) {
				positionsToRemove.add(positionStart);
				checkersToPlace.put(positionEnd, square);
			}

			// Implementation of "piece promotion" here.
			if (square.isPiece()) {
				if ((square.isWhite() && rowEnd == numOfRows - 1
						|| square.isBlack() && rowEnd == 0) && !displayMove) {
					this.gameBoard[rowEnd][columnEnd] = new King(square.getAllegiance());
				}
			}

			if (capturePositions.isEmpty()) {
				capture = false;
				if (square.isPiece()) {
					halfMoveClock = 0;
				}
				// Increase the halfMoveClock if no capture has occurred and no Piece has been moved.
				else {
					halfMoveClock++;
				}
			} else {
				capture = true;
				halfMoveClock = 0;
			}
		}

		this.lastMove = new Move(move);
	}

	/* Generates the children of the state
	 * Any square in the board that is empty,
	 * or is an opponent checker, results to a child.
	 * Some special cases include "en passant" and castling.
	 */
	public List<CheckersBoard> getChildren(boolean player) {
		List<CheckersBoard> children = new ArrayList<>();

		Allegiance playerAllegiance = player == Constants.WHITE ? Allegiance.WHITE : Allegiance.BLACK;
		boolean captureMoveExists = checkIfCapturePositionExists(playerAllegiance);
		for (int i = 0; i < numOfRows; i++) {
			for (int j = 0; j < numOfColumns; j++) {
				Square currentSquare = this.gameBoard[i][j];
				if (currentSquare.getAllegiance() == playerAllegiance) {
					String startingPosition = getPositionByRowCol(i, j);

					Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(startingPosition);
					if (captureMoveExists) {
						removeNoCapturePositions(nextAndCapturePositions);
					}

					Set<String> nextPositions = nextAndCapturePositions.keySet();

					for (String nextPosition : nextPositions) {
						CheckersBoard child = new CheckersBoard(this);

						Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);

						Move move = new Move(startingPosition, nextPosition, capturePositions);

						child.makeMove(move, false);

						// Increase halfMove.
						child.setHalfMoveNumber(child.getHalfMoveNumber() + 1);
						child.setPlayer(child.getNextPlayer());

						child.getLastMove().setPositionStart(startingPosition);
						child.getLastMove().setPositionEnd(nextPosition);
						child.getLastMove().setCapturePositions(capturePositions);
						child.getLastMove().setValue(child.evaluate());
						children.add(child);
					}
				}
			}
		}

		return children;
	}


	/* We use a heuristic function that takes into consideration
	 * how close we are to a win and the importance of
	 * the opponent's checkers we capture. */
	public double evaluate() {
		int whiteScore = 0;
		int blackScore = 0;

		if (checkForWhiteWin()) return Integer.MAX_VALUE;
		if (checkForBlackWin()) return Integer.MIN_VALUE;
		if (checkForConditionalNoCaptureDraw()) return 0;
		if (checkForThreefoldRepetitionDraw()) return 0;

		String endPosition = lastMove.getPositionEnd();
		Square lastMovedSquare = getCheckerFromPosition(endPosition);

		// Calculate the values of each checker and store them in the "valueBoard" array.
		int n1 = numOfRows;
		int n2 = numOfColumns;
		int[][] valueBoard = new int[n1][n2];
		for (int i = 0; i < n1; i++) {
			for (int j = 0; j < n2; j++) {
				/* In the beginning, these sum up to 12, for each player. */
				valueBoard[i][j] = Utilities.getCheckerValue(this.gameBoard[i][j]);
			}
		}

		/* Evaluation for a capture move. */
		// Check if a White checker captured a Black checker, which means that the score has increased.
		if (lastMovedSquare.isWhite() && this.lastCapturedCheckersValue != 0) {
			whiteScore += this.lastCapturedCheckersValue;
		}
		// If a Black checker captured a White checker, which means that the score has decreased.
		else if (lastMovedSquare.isBlack() && this.lastCapturedCheckersValue != 0) {
			blackScore += this.lastCapturedCheckersValue;
		}

		/* Add to the score the sum of the values of all the checkers of each player. */
		// boolean whiteCaptureMoveExists = checkIfCapturePositionExists(Allegiance.WHITE);
		// boolean blackCaptureMoveExists = checkIfCapturePositionExists(Allegiance.BLACK);
		// int whiteLegalMoves = 0;
		// int blackLegalMoves = 0;
		for (int i = 0; i < numOfRows; i++) {
			for (int j = 0; j < numOfColumns; j++) {
				if (this.gameBoard[i][j].isWhite()) {
					whiteScore += valueBoard[i][j];
				} else if (this.gameBoard[i][j].isBlack()) {
					blackScore += valueBoard[i][j];
				}
			}
		}

		/*
		if (whiteCaptureMoveExists) {
			whiteScore += Constants.ATTACK_MULTIPLIER * whiteLegalMoves;
		} else {
			whiteScore += Constants.MOBILITY_MULTIPLIER * whiteLegalMoves;
		}

		if (blackCaptureMoveExists) {
			blackScore += Constants.ATTACK_MULTIPLIER * blackLegalMoves;
		} else {
			blackScore += Constants.MOBILITY_MULTIPLIER * blackLegalMoves;
		}
		*/

		return (double) whiteScore - blackScore;
	}

	/*
	 * A state is terminal if there is a win or draw condition.
	 */
	public boolean checkForTerminalState() {
		if (checkForWhiteWin()) return true;

		if (checkForBlackWin()) return true;

		if (checkForUnconditionalNoCaptureDraw()) return true;

		checkForConditionalNoCaptureDraw();

		if (this.gameResult != GameResult.CONDITIONAL_NO_CAPTURE_DRAW) {
			checkForThreefoldRepetitionDraw();
		}

		return isTerminalState();
	}

	public boolean isTerminalState() {
		return this.gameResult != GameResult.NONE
				&& this.gameResult != GameResult.CONDITIONAL_NO_CAPTURE_DRAW
				&& this.gameResult != GameResult.THREEFOLD_REPETITION_DRAW;
	}

	public Map<String, Set<String>> getNextAndCapturePositions(String startingPosition) {
		// First, find the row && the column
		// that corresponds to the given position String.
		int row = getRowFromPosition(startingPosition);
		int column = getColumnFromPosition(startingPosition);
		Square square = this.getGameBoard()[row][column];

		return square.getNextAndCapturePositions(startingPosition, this);
	}

	public boolean checkIfCapturePositionExists(Allegiance allegiance) {
		for (int i = 0; i < numOfRows; i++) {
			for (int j = 0; j < numOfColumns; j++) {
				Square currentSquare = this.getGameBoard()[i][j];
				if (allegiance == currentSquare.getAllegiance()) {
					String currentPosition = getPositionByRowCol(i, j);
					if (currentSquare.isChecker()) {
						Map<String, Set<String>> currentNextAndCapturePositions = currentSquare
								.getNextAndCapturePositions(currentPosition, this);

						Set<String> currentNextPositions = currentNextAndCapturePositions.keySet();
						for (String currentNextPosition : currentNextPositions) {
							Set<String> currentCapturePositions = currentNextAndCapturePositions.get(currentNextPosition);
							if (currentCapturePositions != null && !currentCapturePositions.isEmpty()) {
								return true;
							}
						}
					}
				}
			}
		}

		return false;
	}

	public void removeNoCapturePositions(Map<String, Set<String>> nextAndCapturePositions) {
		Set<String> nextPositions = new HashSet<>(nextAndCapturePositions.keySet());

		for (String nextPosition : nextPositions) {
			Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);
			if (capturePositions.isEmpty()) {
				nextAndCapturePositions.remove(nextPosition);
			}
		}
	}

	// Check if White wins!
	public boolean checkForWhiteWin() {
		boolean isWhiteWin = true;
		boolean captureMoveExists = checkIfCapturePositionExists(Allegiance.BLACK);
		for (int i = 0; i < numOfRows; i++) {
			for (int j = 0; j < numOfColumns; j++) {
				Square currentSquare = this.gameBoard[i][j];
				if (currentSquare.isBlack()) {
					String position = getPositionByRowCol(i, j);

					Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(position);
					if (captureMoveExists) {
						removeNoCapturePositions(nextAndCapturePositions);
					}

					Set<String> nextPositions = nextAndCapturePositions.keySet();

					if (!nextPositions.isEmpty()) {
						isWhiteWin = false;
					}
				}

			}
		}
		if (isWhiteWin) {
			this.gameResult = GameResult.WHITE_WIN;
		}

		return isWhiteWin;
	}

	// Check if Black wins!
	public boolean checkForBlackWin() {
		boolean isBlackWin = true;
		boolean captureMoveExists = checkIfCapturePositionExists(Allegiance.WHITE);
		for (int i = 0; i < numOfRows; i++) {
			for (int j = 0; j < numOfColumns; j++) {
				Square currentSquare = this.gameBoard[i][j];
				if (currentSquare.isWhite()) {
					String position = getPositionByRowCol(i, j);

					Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(position);
					if (captureMoveExists) {
						removeNoCapturePositions(nextAndCapturePositions);
					}

					Set<String> nextPositions = nextAndCapturePositions.keySet();

					if (!nextPositions.isEmpty()) {
						isBlackWin = false;
					}
				}

			}
		}
		if (isBlackWin) {
			this.gameResult = GameResult.BLACK_WIN;
		}

		return isBlackWin;
	}

	// We are comparing Checkers positions, but without checking the half-move clock and the full-move number.
	public boolean checkForThreefoldRepetitionDraw() {
		int numOfRepeats = 1;
		if (!previousHalfMoveFenPositions.isEmpty()) {
			String currentHalfMoveFenPosition = FenUtils.getFenPositionFromCheckersBoard(this);
			currentHalfMoveFenPosition = FenUtils.skipCounters(currentHalfMoveFenPosition);
			int N = previousHalfMoveFenPositions.size();
			for (int i = N - 1; i >= 0; i--) {
				// Skip the last 2 iterations, if the number of repeats is 1.
				// and there are less 2 or fewer iterations left.
				if (!(numOfRepeats == 1 && i < 2)) {
					String otherHalfMoveFenPosition = previousHalfMoveFenPositions.get(i);
					otherHalfMoveFenPosition = FenUtils.skipCounters(otherHalfMoveFenPosition);
					if (currentHalfMoveFenPosition.equals(otherHalfMoveFenPosition)) {
						numOfRepeats++;
						if (numOfRepeats == 3) {
							setGameResult(GameResult.THREEFOLD_REPETITION_DRAW);
						} else if (numOfRepeats == 5) {
							setGameResult(GameResult.FIVEFOLD_REPETITION_DRAW);
							return true;
						}
					}
				}
			}
		}

		return numOfRepeats >= 3;
	}

	public boolean whitePlays() {
		return (this.player);
	}

	public boolean blackPlays() {
		return (!this.player);
	}

	public boolean getNextPlayer() {
		return !player;
	}

	public boolean checkForConditionalNoCaptureDraw() {
		if (this.halfMoveClock >= Constants.CONDITIONAL_NO_CAPTURE_DRAW_MOVES_LIMIT * 2) {
			setGameResult(GameResult.CONDITIONAL_NO_CAPTURE_DRAW);
		}
		return this.gameResult == GameResult.CONDITIONAL_NO_CAPTURE_DRAW;
	}

	public boolean checkForUnconditionalNoCaptureDraw() {
		if (this.halfMoveClock >= Constants.UNCONDITIONAL_NO_CAPTURE_DRAW_MOVES_LIMIT * 2) {
			setGameResult(GameResult.UNCONDITIONAL_NO_CAPTURE_DRAW);
		}
		return this.gameResult == GameResult.UNCONDITIONAL_NO_CAPTURE_DRAW;
	}

	public String getPositionByRowCol(int row, int column) {
		String columnString = (char) (column + 65) + "";
		String rowString = (numOfRows - row) + "";

		return columnString + rowString;
	}

	// ALTERNATIVE
	/*
	public static String getPositionByRowCol(int row, int column) {
		return Constants.CHECKERS_POSITIONS[row][column];
	}
	*/

	public int getRowFromPosition(String position) {
		// examples:
		// A8, column = 0, row = 0
		// A2, column = 0, row = 6
		// A1, column = 0, row = 7
		return numOfRows - Character.getNumericValue(position.charAt(1));
	}

	public int getColumnFromPosition(String position) {
		// examples:
		// A1, column = 0, row = 7
		// B1, column = 1, row = 7
		return (int) position.charAt(0) - (int) 'A';
	}

	public Square getCheckerFromPosition(String position) {
		int row = getRowFromPosition(position);
		int column = getColumnFromPosition(position);
		return gameBoard[row][column];
	}

	private String getGameBoardAsString() {
		StringBuilder output = new StringBuilder();
		output.append("    A   B   C   D   E   F   G   H").append("\n");
		output.append("   -------------------------------").append("\n");
		for (int i = 0; i < numOfRows; i++) {
			output.append(numOfRows - i).append(" |");
			for (int j = 0; j < numOfColumns; j++) {
				output.append(" ");
				if (gameBoard[i][j].isChecker()) {
					output.append(((Checker) gameBoard[i][j]).getSymbol());
				} else {
					output.append("-");
				}
				output.append(" |");
			}
			output.append(" ").append(numOfRows - i).append("\n");
		}
		output.append("   -------------------------------").append("\n");
		output.append("    A   B   C   D   E   F   G   H").append("\n");

		return output.toString();
	}

	@Override
	public String toString() {
		return getGameBoardAsString();
	}

}
