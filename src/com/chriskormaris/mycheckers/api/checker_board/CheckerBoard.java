package com.chriskormaris.mycheckers.api.checker_board;

import com.chriskormaris.mycheckers.api.checker.Checker;
import com.chriskormaris.mycheckers.api.checker.EmptyTile;
import com.chriskormaris.mycheckers.api.checker.King;
import com.chriskormaris.mycheckers.api.checker.Piece;
import com.chriskormaris.mycheckers.api.enumeration.Allegiance;
import com.chriskormaris.mycheckers.api.enumeration.GameResult;
import com.chriskormaris.mycheckers.api.util.Constants;
import com.chriskormaris.mycheckers.api.util.Utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class CheckerBoard {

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
    private Checker[][] gameBoard;

    /* The player who plays next. True is for White. False is for Black.
     * The player who control the white checkers plays first. */
    private boolean player;

    /* This variable is used to determine a draw,
     * if no checker has been captured in 50 fullMoves (100 halfMoves). */
    private int halfMoveClock;

    /* 1 fullMove corresponds to 2 halfMoves. */
    private int halfMoveNumber;

    public GameResult gameResult;

    private int whiteCapturedCheckersCounter;
    private int blackCapturedCheckersCounter;

    private int score;
    private double lastCapturedCheckersValue;

    private Set<String> positionsToRemove;
    private Map<String, Checker> checkersToPlace;

    public CheckerBoard() {
        this(Constants.DEFAULT_NUM_OF_ROWS_AND_COLUMNS, Constants.DEFAULT_NUM_OF_CHECKERS);
    }

    public CheckerBoard(int numOfRowsAndColumns, int numOfCheckers) {
        this.numOfRows = numOfRowsAndColumns;
        this.numOfColumns = numOfRowsAndColumns;
        this.numOfCheckers = numOfCheckers;

        this.lastMove = new Move();

        this.gameBoard = new Checker[numOfRows][numOfColumns];
        placeCheckersToStartingPositions(numOfCheckers);

        // this.gameBoard = PositionUtilities.createGameBoard(this, Constants.DEFAULT_STARTING_PIECES);

        this.player = Constants.WHITE;  // White plays first.

        this.halfMoveClock = 0;
        this.halfMoveNumber = 1;

        this.gameResult = GameResult.NONE;

        this.whiteCapturedCheckersCounter = 0;
        this.blackCapturedCheckersCounter = 0;

        this.score = 0;
        this.lastCapturedCheckersValue = 0;

        this.positionsToRemove = new HashSet<>();
        this.checkersToPlace = new HashMap<>();
    }


    // Copy constructor
    public CheckerBoard(CheckerBoard otherBoard) {
        this.numOfRows = otherBoard.getNumOfRows();
        this.numOfColumns = otherBoard.getNumOfColumns();

        this.lastMove = new Move(otherBoard.lastMove);

        this.gameBoard = new Checker[numOfRows][numOfColumns];
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                this.gameBoard[i][j] = otherBoard.getGameBoard()[i][j];
            }
        }

        this.player = otherBoard.whitePlays();

        this.halfMoveClock = otherBoard.getHalfMoveClock();
        this.halfMoveNumber = otherBoard.getHalfMoveNumber();

        this.gameResult = otherBoard.getGameResult();

        this.whiteCapturedCheckersCounter = otherBoard.getWhiteCapturedCheckersCounter();
        this.blackCapturedCheckersCounter = otherBoard.getBlackCapturedCheckersCounter();

        this.score = otherBoard.getScore();
        this.lastCapturedCheckersValue = otherBoard.getLastCapturedCheckersValue();

        this.positionsToRemove = new HashSet<>(otherBoard.getPositionsToRemove());
        this.checkersToPlace = new HashMap<>(otherBoard.getCheckersToPlace());
    }

    public void placeCheckersToStartingPositions(int numOfCheckers) {
        if (numOfCheckers == 12) {
            this.gameBoard = new Checker[][]{
                {new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK),
                        new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK)},
                {new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(),
                        new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile()},
                {new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK),
                        new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK)},
                {new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile(),
                        new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile()},
                {new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile(),
                        new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile()},
                {new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(),
                        new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile()},
                {new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE),
                        new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE)},
                {new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(),
                        new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile()},
            };
        } else {
            this.gameBoard = new Checker[][]{
                {new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK),
                        new EmptyTile(),new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK)},
                {new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile(),
                        new Piece(Allegiance.BLACK), new EmptyTile(), new Piece(Allegiance.BLACK), new EmptyTile()},
                {new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile(),
                        new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile()},
                {new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile(),
                        new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile()},
                {new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile(),
                        new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile()},
                {new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile(),
                        new EmptyTile(), new EmptyTile(), new EmptyTile(), new EmptyTile()},
                {new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE),
                        new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE)},
                {new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile(),
                        new Piece(Allegiance.WHITE), new EmptyTile(), new Piece(Allegiance.WHITE), new EmptyTile()}
            };
        }
    }

    // ALTERNATIVE
    /*
    public void placeCheckersToStartingPositions(int numOfCheckers) {
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                this.gameBoard[i][j] = new EmptyTile();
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

    // It prints the Checkers board on the console.
    public static void printCheckerBoard(Checker[][] checkerBoard) {
        System.out.println(getCheckerBoardString(checkerBoard));
    }

    public static String getCheckerBoardString(Checker[][] checkerBoard) {
        StringBuilder output = new StringBuilder();
        output.append("    A   B   C   D   E   F   G   H\n");
        output.append("  ---------------------------------\n");
        int n1 = checkerBoard.length;
        int n2 = checkerBoard[0].length;
        for (int i = 0; i < n1; i++) {
            output.append(n1 - i).append(" |");
            for (int j = 0; j < n2; j++) {
                output.append(" ").append(checkerBoard[i][j].getCheckerChar()).append(" |");
            }
            output.append(" ").append(n1 - i).append("\n");
        }
        output.append("  ---------------------------------\n");
        output.append("    A   B   C   D   E   F   G   H\n");

        return output.toString();
    }

    // Make a move; it places a letter in the board
    public void makeMove(Move move, boolean displayMove) {
        moveCheckerFromAPositionToAnother(move, displayMove);
        this.lastMove = new Move(move);
    }

    // The parameter "displayMove" should be set to true when we
    // make the move on the actual board. If the method is called
    // while searching for a win, then the parameter "displayMove" should be set to false.
    public void moveCheckerFromAPositionToAnother(Move move, boolean displayMove) {
        // System.out.println("startPosition: " + startPosition);
        // System.out.println("endPosition: " + endPosition);

        String positionStart = move.getPositions().get(0);
        String positionEnd = move.getPositions().get(1);
        Set<String> capturePositions = move.getCapturePositions();

        // Remove captured checkers implementation here.
        if (capturePositions.size() > 0) {
            for (String capturePosition : capturePositions) {
                if (!capturePosition.equals(positionEnd)) {
                    int row = Utilities.getRowFromPosition(capturePosition, numOfRows);
                    int column = Utilities.getColumnFromPosition(capturePosition);
                    this.gameBoard[row][column] = new EmptyTile();
                }
            }
        }

        int rowStart = Utilities.getRowFromPosition(positionStart, numOfRows);
        int columnStart = Utilities.getColumnFromPosition(positionStart);
        Checker checker = this.gameBoard[rowStart][columnStart];
        // if (displayMove) {
        // 	System.out.println("rowStart: " + rowStart + ", columnStart: " + columnStart);
        // 	System.out.println("checker:" + checker);
        // }

        int rowEnd = Utilities.getRowFromPosition(positionEnd, numOfRows);
        int columnEnd = Utilities.getColumnFromPosition(positionEnd);
        Checker endTile = this.gameBoard[rowEnd][columnEnd];
        // if (displayMove) {
        // 	System.out.println("rowEnd: " + rowEnd + ", columnEnd: " + columnEnd);
        // 	System.out.println("endTile:" + endTile);
        // }

        // Allow only valid moves, for all the checkers.
        // Move only if the tile is empty or the tile contains an opponent checker.
        // Also allow promotion moves.
        if (endTile instanceof EmptyTile ||
                checker.getAllegiance() != endTile.getAllegiance()) {

            for (String capturePosition : getLastMove().getCapturePositions()) {
                int captureRow = Utilities.getRowFromPosition(capturePosition, numOfRows);
                int captureColumn = Utilities.getColumnFromPosition(capturePosition);
                Checker captureChecker = this.gameBoard[captureRow][captureColumn];

                if (checker.getAllegiance() == Allegiance.WHITE) {
                    this.lastCapturedCheckersValue += Utilities.getCheckerValue(captureChecker);
                } else if (checker.getAllegiance() == Allegiance.BLACK) {
                    this.lastCapturedCheckersValue -= Utilities.getCheckerValue(captureChecker);
                }

            }

            this.gameBoard[rowStart][columnStart] = new EmptyTile();
            this.gameBoard[rowEnd][columnEnd] = checker;
            if (displayMove) {
                positionsToRemove.add(positionStart);
                checkersToPlace.put(positionEnd, checker);
            }

            // Implementation of "piece promotion" here.
            if (checker instanceof Piece) {
                if ((checker.getAllegiance() == Allegiance.WHITE && rowEnd == numOfRows - 1
                        || checker.getAllegiance() == Allegiance.BLACK && rowEnd == 0) && !displayMove) {
                    this.gameBoard[rowEnd][columnEnd] = new King(checker.getAllegiance());
                }
            }

            // Increase the halfMoveClock if no capture has occurred.
            if (capturePositions.size() == 0) {
                this.halfMoveClock++;
            } else {  // a capture has occurred
                this.halfMoveClock = 0;
            }

            // If a checker capture has occurred.
            if (capturePositions.size() > 0) {
                updateScoreAfterCheckersCapture(checker, capturePositions);
            }

        }

    }

    private void updateScoreAfterCheckersCapture(Checker checker, Set<String> capturePositions) {
        // System.out.println("capturePositions.size(): " + capturePositions.size());
        // System.out.println("capturePositions: " + capturePositions);
        if (checker.getAllegiance() == Allegiance.WHITE) {
            this.score += capturePositions.size();
        } else if (checker.getAllegiance() == Allegiance.BLACK) {
            this.score -= capturePositions.size();
        }
    }

    public void incrementCapturedCheckersCounter(Allegiance allegiance) {
        if (allegiance == Allegiance.WHITE) {
            this.whiteCapturedCheckersCounter++;
        } else if (allegiance == Allegiance.BLACK) {
            this.blackCapturedCheckersCounter++;
        }
    }

    // Checks whether a given tile (with given row and column) contains a checker of the given player.
    // White checkers have positive values. Black checkers have negative values.
    private boolean rowColContainsPlayerChecker(int row, int column, boolean player) {
        return player == Constants.WHITE && gameBoard[row][column].getAllegiance() == Allegiance.WHITE
                || player == Constants.BLACK && gameBoard[row][column].getAllegiance() == Allegiance.BLACK;
    }

    /* Generates the children of the state
     * Any square in the board that is empty,
     * or is an opponent checker, results to a child.
     * Some special cases include "en passant" and castling.
     */
    public List<CheckerBoard> getChildren(boolean player) {
        List<CheckerBoard> children = new ArrayList<>();

        // int childPlayer = (getLastPlayer() == Constants.WHITE) ? Constants.BLACK : Constants.BLACK;

        // int i = 0;
        // System.out.println("**********************************************");

        Allegiance playerAllegiance = player == Constants.WHITE ? Allegiance.WHITE : Allegiance.BLACK;
        boolean captureMoveExists = checkIfCapturePositionExists(playerAllegiance);
        for (int row = 0; row < numOfRows; row++) {
            for (int column = 0; column < numOfColumns; column++) {
                Checker currentChecker = this.gameBoard[row][column];
                if (currentChecker.getAllegiance() == playerAllegiance) {
                    String initialPosition = Utilities.getPositionByRowCol(row, column, numOfRows);

                    Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(initialPosition);
                    if (captureMoveExists) {
                        removeNoCapturePositions(nextAndCapturePositions);
                    }

                    Set<String> nextPositions = nextAndCapturePositions.keySet();
                    // System.out.println("nextPositions: " + nextPositions);

                    if (nextPositions.size() != 0) {
                        for (String nextPosition : nextPositions) {
                            // System.out.println(initialPosition + ": " + nextPositions);
                            CheckerBoard child = new CheckerBoard(this);

                            List<String> moves = new ArrayList<>();
                            moves.add(initialPosition);
                            moves.add(nextPosition);

                            Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);

                            // Move move = new Move(moves, capturePositions, evaluate());
                            Move move = new Move(moves, capturePositions);

                            // move.setValue(this.evaluate());

                            child.makeMove(move, false);
                            this.player = !this.player;

                            // System.out.println("**********************************************");
                            child.getLastMove().setPositions(moves);
                            child.getLastMove().setCapturePositions(capturePositions);
                            child.getLastMove().setValue(child.evaluate());
                            // System.out.println("**********************************************\n");

                            // System.out.println("**********************************************");
                            // System.out.print("player " + player + ", child " + i);
                            // System.out.println(", last move -> " + child.getLastMove());
                            // System.out.println("**********************************************\n");

                            children.add(child);

                            // i++;
                        }
                    }
                }
            }
        }
        // System.out.println("**********************************************\n");

        return children;
    }

    @SuppressWarnings("unused")
    private int countLegalMoves(boolean player) {

        Allegiance playerAllegiance = player == Constants.WHITE ? Allegiance.WHITE : Allegiance.BLACK;
        boolean captureMoveExists = checkIfCapturePositionExists(playerAllegiance);
        int counter = 0;
        for (int row = 0; row < numOfRows; row++) {
            for (int column = 0; column < numOfColumns; column++) {
                Checker currentChecker = this.gameBoard[row][column];
                if (currentChecker.getAllegiance() == playerAllegiance) {
                    String initialPosition = Utilities.getPositionByRowCol(row, column, numOfRows);

                    Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(initialPosition);
                    if (captureMoveExists) {
                        removeNoCapturePositions(nextAndCapturePositions);
                    }
                    Set<String> nextPositions = nextAndCapturePositions.keySet();

                    if (nextPositions.size() != 0) {
                        counter += nextPositions.size();
                    }

                }
            }
        }

        return counter;

    }

    private int countLegalMovesFromRowCol(int row, int column, boolean player, boolean captureMoveExists) {

        int counter = 0;
        if (rowColContainsPlayerChecker(row, column, player)) {
            String initialPosition = Utilities.getPositionByRowCol(row, column, numOfRows);

            Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(initialPosition);
            if (captureMoveExists) {
                removeNoCapturePositions(nextAndCapturePositions);
            }

            Set<String> nextPositions = nextAndCapturePositions.keySet();

            if (nextPositions.size() != 0) {
                counter += nextPositions.size();
            }

        }

        return counter;
    }

    /* We use a heuristic function that takes into consideration
     * how close we are to a win and the importance of
     * the opponent's checkers we capture. */
    public double evaluate() {
        // System.out.println("EVALUATE!");
        int whiteScore = 0;
        int blackScore = 0;

        checkForWhiteWin();
        if (this.gameResult == GameResult.WHITE_WIN) return Constants.WIN_VALUE;
        checkForBlackWin();
        if (this.gameResult == GameResult.BLACK_WIN) return -Constants.WIN_VALUE;
        checkForNoCheckerCaptureDraw();
        if (this.gameResult == GameResult.NO_CAPTURE_DRAW) return 0;

        // String startPosition = lastMove.getPositions().get(0);
        String endPosition = lastMove.getPositions().get(1);
        // int endRow = Utilities.getRowFromPosition(endPosition);
        // int endColumn = Utilities.getColumnFromPosition(endPosition);
        Checker lastMovedChecker = Utilities.getCheckerFromPosition(this.gameBoard, endPosition);
        // double lastMovedCheckerValue = Utilities.getCheckerValue(lastMovedChecker);
        // System.out.println("lastChecker: " + Utilities.getCheckerNameByValue(lastChecker));

        /* DEBUGGING. */
        // System.out.println(lastMove);
        // System.out.println("lastCapturedCheckersValue: " + this.lastCapturedCheckersValue);

        // System.out.println("gameBoard");
        // printCheckerBoard(gameBoard);

        // Calculate the values of each checker and store them in the "valueBoard" array.
        int n1 = numOfRows;
        int n2 = numOfColumns;
        double[][] valueBoard = new double[n1][n2];
        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                /* In the beginning, these sum up to 12, for each player. */
                valueBoard[i][j] = Utilities.getCheckerValue(this.gameBoard[i][j]);
            }
        }

        /* Evaluation for a capture move. */
        // Check if a White checker captured a Black checker, which means that the score has increased.
        if (lastMovedChecker.getAllegiance() == Allegiance.WHITE && this.lastCapturedCheckersValue != 0) {
            whiteScore += this.lastCapturedCheckersValue;
        }
        // If a Black checker captured a White checker, which means that the score has decreased.
        else if (lastMovedChecker.getAllegiance() == Allegiance.BLACK && this.lastCapturedCheckersValue != 0) {
            blackScore += this.lastCapturedCheckersValue;
        }

        /* Add to the score the sum of the values of all the checkers of each player. */
        // boolean whiteCaptureMoveExists = checkIfCapturePositionExists(Allegiance.WHITE);
        // boolean blackCaptureMoveExists = checkIfCapturePositionExists(Allegiance.BLACK);
        // int whiteLegalMoves = 0;
        // int blackLegalMoves = 0;
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                if (this.gameBoard[i][j].getAllegiance() == Allegiance.WHITE) {
                    whiteScore += valueBoard[i][j];
                }
                if (this.gameBoard[i][j].getAllegiance() == Allegiance.BLACK) {
                    blackScore += valueBoard[i][j];
                }

                // whiteLegalMoves += countLegalMovesFromRowCol(i, j, Constants.WHITE, whiteCaptureMoveExists);
                // blackLegalMoves += countLegalMovesFromRowCol(i, j, Constants.BLACK, blackCaptureMoveExists);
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

        return whiteScore - blackScore;
    }

    @SuppressWarnings("unused")
    // Might be used to determine if we are in a late game state.
    private int getPlayerNumOfCheckersLeft(boolean player) {
        int numOfCheckers = 0;
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                if ((player == Constants.WHITE && gameBoard[i][j].getAllegiance() == Allegiance.WHITE)
                        || (player == Constants.BLACK && gameBoard[i][j].getAllegiance() == Allegiance.BLACK))
                    numOfCheckers++;
            }
        }
        return numOfCheckers;
    }

    private boolean isKingLost(Allegiance playerAllegiance) {
        int n1 = this.gameBoard.length;
        int n2 = this.gameBoard[0].length;
        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                if (this.gameBoard[i][j] instanceof King &&
                        playerAllegiance == this.gameBoard[i][j].getAllegiance())
                    return false;
            }
        }

        return true;
    }

    /*
     * A state is terminal if there is a win or draw condition.
     */
    public boolean checkForTerminalState() {
        if (checkForWhiteWin()) return true;
        if (checkForBlackWin()) return true;
        return checkForNoCheckerCaptureDraw();
    }

    public boolean isTerminalState() {
        return gameResult != GameResult.NONE;
    }

    public void emptyTheCheckerBoard() {
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                gameBoard[i][j] = new EmptyTile();
            }
        }
    }

    // This function is used for the Draw implementation.
    // If the number of empty tiles before the HalfMove,
    // is the same as the number of empty tiles after the HalfMove,
    // the halfMoveClock increments by 1.
    public int countNumberOfEmptyTiles() {
        int numEmptyTiles = 0;
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                if (gameBoard[i][j] instanceof EmptyTile) {
                    numEmptyTiles++;
                }
            }
        }
        return numEmptyTiles;
    }

    public Map<String, Set<String>> getNextAndCapturePositions(String position) {
        // First, find the row && the column
        // that corresponds to the given position String.
        int row = Utilities.getRowFromPosition(position, numOfRows);
        int column = Utilities.getColumnFromPosition(position);
        Checker checker = this.getGameBoard()[row][column];

        return checker.getNextAndCapturePositions(position, this);
    }

    public boolean checkIfCapturePositionExists(Allegiance allegiance) {
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                Checker currentChecker = this.getGameBoard()[i][j];
                if (allegiance == currentChecker.getAllegiance()) {
                    String currentPosition = Utilities.getPositionByRowCol(i, j, numOfRows);
                    Map<String, Set<String>> currentNextAndCapturePositions = currentChecker.getNextAndCapturePositions(
                            currentPosition, this);

                    Set<String> currentNextPositions = currentNextAndCapturePositions.keySet();
                    for (String currentNextPosition : currentNextPositions) {
                        Set<String> currentCapturePositions = currentNextAndCapturePositions.get(currentNextPosition);
                        if (currentCapturePositions != null && currentCapturePositions.size() > 0) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public void removeNoCapturePositions(Map<String, Set<String>> nextAndCapturePositions) {
        Set<String> nextPositions = new HashSet<>(nextAndCapturePositions.keySet());

        if (nextPositions.size() != 0) {
            for (String nextPosition : nextPositions) {
                Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);
                if (capturePositions.size() == 0) {
                    nextAndCapturePositions.remove(nextPosition);
                }
            }
        }
    }

    // Check if White wins!
    public boolean checkForWhiteWin() {

        boolean isWhiteWin = true;
        boolean captureMoveExists = checkIfCapturePositionExists(Allegiance.BLACK);
        for (int i = 0; i < numOfRows; i++) {
            for (int j = 0; j < numOfColumns; j++) {
                Checker currentChecker = this.gameBoard[i][j];
                if (currentChecker.getAllegiance() == Allegiance.BLACK) {
                    String position = Utilities.getPositionByRowCol(i, j, numOfRows);

                    Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(position);
                    if (captureMoveExists) {
                        removeNoCapturePositions(nextAndCapturePositions);
                    }

                    Set<String> nextPositions = nextAndCapturePositions.keySet();

                    if (nextPositions.size() != 0) {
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
                Checker currentChecker = this.gameBoard[i][j];
                if (currentChecker.getAllegiance() == Allegiance.WHITE) {
                    String position = Utilities.getPositionByRowCol(i, j, numOfRows);

                    Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(position);
                    if (captureMoveExists) {
                        removeNoCapturePositions(nextAndCapturePositions);
                    }

                    Set<String> nextPositions = nextAndCapturePositions.keySet();

                    if (nextPositions.size() != 0) {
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

    public int getNumOfRows() {
        return numOfRows;
    }

    public void setNumOfRows(int numOfRows) {
        this.numOfRows = numOfRows;
    }

    public int getNumOfColumns() {
        return numOfColumns;
    }

    public void setNumOfColumns(int numOfColumns) {
        this.numOfColumns = numOfColumns;
    }

    public int getNumOfCheckers() {
        return numOfCheckers;
    }

    public void setNumOfCheckers(int numOfCheckers) {
        this.numOfCheckers = numOfCheckers;
    }

    public Move getLastMove() {
        return lastMove;
    }

    public void setLastMove(Move lastMove) {
        this.lastMove.setPositions(lastMove.getPositions());
        this.lastMove.setCapturePositions(lastMove.getCapturePositions());
        this.lastMove.setValue(lastMove.getValue());
    }

    public Checker[][] getGameBoard() {
        return gameBoard;
    }

    public void setGameBoard(Checker[][] gameBoard) {
        int n1 = gameBoard.length;
        int n2 = gameBoard[0].length;
        this.gameBoard = new Checker[n1][n2];
        for (int i = 0; i < n1; i++) {
            for (int j = 0; j < n2; j++) {
                this.gameBoard[i][j] = gameBoard[i][j];
            }
        }
    }

    public boolean whitePlays() {
        return (this.player == Constants.WHITE);
    }

    public boolean blackPlays() {
        return (this.player == Constants.BLACK);
    }

    public boolean getPlayer() {
        return player;
    }

    public void setPlayer(boolean player) {
        this.player = player;
    }

    public int getHalfMoveNumber() {
        return halfMoveNumber;
    }

    public void setHalfMoveNumber(int halfMoveNumber) {
        this.halfMoveNumber = halfMoveNumber;
    }

    public GameResult getGameResult() {
        return gameResult;
    }

    public void setGameResult(GameResult gameResult) {
        this.gameResult = gameResult;
    }

    public int getHalfMoveClock() {
        return halfMoveClock;
    }

    public void setHalfMoveClock(int halfMoveClock) {
        this.halfMoveClock = halfMoveClock;
    }

    public boolean checkForNoCheckerCaptureDraw() {
        if (this.halfMoveClock >= Constants.NO_CAPTURE_DRAW_HALF_MOVES_LIMIT) {
            this.gameResult = GameResult.NO_CAPTURE_DRAW;
            return true;
        }
        return false;
    }

    public int getWhiteCapturedCheckersCounter() {
        return whiteCapturedCheckersCounter;
    }

    public void incrementWhiteCapturedCheckersCounter() {
        this.whiteCapturedCheckersCounter++;
    }

    public int getBlackCapturedCheckersCounter() {
        return blackCapturedCheckersCounter;
    }

    public void incrementBlackCapturedCheckersCounter() {
        this.blackCapturedCheckersCounter++;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public double getLastCapturedCheckersValue() {
        return lastCapturedCheckersValue;
    }

    public void setLastCapturedCheckersValue(int lastCapturedCheckersValue) {
        this.lastCapturedCheckersValue = lastCapturedCheckersValue;
    }

    public Set<String> getPositionsToRemove() {
        return positionsToRemove;
    }

    public void setPositionsToRemove(Set<String> positionsToRemove) {
        this.positionsToRemove = new HashSet<>(positionsToRemove);
    }

    public Map<String, Checker> getCheckersToPlace() {
        return checkersToPlace;
    }

    public void setCheckersToPlace(Map<String, Checker> checkersToPlace) {
        this.checkersToPlace = new HashMap<>(checkersToPlace);
    }

    @Override
    public String toString() {
        return getCheckerBoardString(this.gameBoard);
    }

}
