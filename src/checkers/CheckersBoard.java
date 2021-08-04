package checkers;

import java.util.*;

import javax.swing.JOptionPane;

import checkers_gui.CheckersGUI;
import enumeration.Allegiance;
import piece.CheckersPiece;
import piece.King;
import piece.EmptyTile;
import piece.Man;
import utility.Constants;
import utility.Utilities;


public class CheckersBoard {

	private int numOfRows = CheckersGUI.NUM_OF_ROWS_AND_COLUMNS;
	private int numOfColumns = CheckersGUI.NUM_OF_ROWS_AND_COLUMNS;

    /* Immediate move that led to this board. */
    private Move lastMove;
    
    
    /*
     * The CheckersBoard's gameBoard:
     * 
     *      A     B     C     D     E     F     G     H
     *   _________________________________________________
     * 8 |(7,0)|(7,1)|(7,2)|(7,3)|(7,4)|(7,5)|(7,6)|(7,7)| 8
	 * 7 |(6,0)|(6,1)|(6,2)|(6,3)|(6,4)|(6,5)|(6,6)|(6,7)| 7
	 * 6 |(5,0)|(5,1)|(5,2)|(5,3)|(5,4)|(5,5)|(5,6)|(5,7)| 6
	 * 5 |(4,0)|(4,1)|(4,2)|(4,3)|(4,4)|(4,5)|(4,6)|(4,7)| 5
	 * 4 |(3,0)|(3,1)|(3,2)|(3,3)|(3,4)|(3,5)|(3,6)|(3,7)| 4
	 * 3 |(2,0)|(2,1)|(2,2)|(2,3)|(2,4)|(2,5)|(2,6)|(2,7)| 3
	 * 2 |(1,0)|(1,1)|(1,2)|(1,3)|(1,4)|(1,5)|(1,6)|(1,7)| 2
	 * 1 |(0,0)|(0,1)|(0,2)|(0,3)|(0,4)|(0,5)|(0,6)|(0,7)| 1
	 *   -------------------------------------------------
	 *      A     B     C     D     E     F     G     H
	 * 
	 * E.g: A1 = (0,0), H8 = (7,7), B3 = (2,1), C2 = (1,2) etc.
     */
	private CheckersPiece[][] gameBoard;

	/* A board with:
	 * 1 for areas covered by white pieces.
	 * 0 for areas not covered by white pieces.
	 */ 
	private int[][] tilesCoveredByWhite;

	/* A board with:
	 * 1 for areas covered by black pieces.
	 * 0 for areas not covered by black pieces.
	 */
	private int[][] tilesCoveredByBlack;

	/* The player who plays next. True is for White. False is for Black. 
	 * The player who control the white pieces plays first. */
	private boolean player;

	/* This variable is used to determine a draw, 
	 * if no checkersPiece has been captured in 50 fullmoves (100 halfMoves). */
	private int halfMoveClock;

	/* 1 fullmove corresponds to 2 halfMoves. */
	private int halfMoveNumber;

	/* These variables are also used for the "undo" functionality. */
	private boolean isWhiteWin;
	private boolean isBlackWin;

	private int whiteCapturedPiecesCounter;
	private int blackCapturedPiecesCounter;
	
	private int score;
	private double lastCapturedPiecesValue;

	
    public CheckersBoard() {
    	this.lastMove = new Move();

    	int n1 = numOfRows;
    	int n2 = numOfColumns;
    	this.gameBoard = new CheckersPiece[n1][n2];
        for (int i=0; i<n1; i++) {
            for (int j=0; j<n2; j++) {
            	this.gameBoard[i][j] = new EmptyTile();
            }
		}
		
    	// this.gameBoard = PositionUtilities.createGameBoard(this, Constants.DEFAULT_STARTING_PIECES);
    	
		this.tilesCoveredByWhite = new int[numOfRows][numOfColumns];
		this.tilesCoveredByBlack = new int[numOfRows][numOfColumns];

		this.player = Constants.WHITE;  // White plays first.

		this.halfMoveClock = 0;
		this.halfMoveNumber = 1;
		
		this.whiteCapturedPiecesCounter = 0;
		this.blackCapturedPiecesCounter = 0;
		
		this.score = 0;
		this.lastCapturedPiecesValue = 0;

		setCovers();
	}
    
    
    // Copy constructor
    public CheckersBoard(CheckersBoard otherBoard) {
		this.lastMove = new Move(otherBoard.lastMove);
		
		int n1 = otherBoard.getGameBoard().length;
		int n2 = otherBoard.getGameBoard()[0].length;
		this.gameBoard = new CheckersPiece[n1][n2];
        for (int i=0; i<n1; i++) {
            for (int j=0; j<n2; j++) {
            	this.gameBoard[i][j] = otherBoard.getGameBoard()[i][j];
            }
		}
        
		n1 = otherBoard.getTilesCoveredByWhite().length;
		n2 = otherBoard.getTilesCoveredByWhite()[0].length;
		this.tilesCoveredByWhite = new int[n1][n2];
        for (int i=0; i<n1; i++) {
            for (int j=0; j<n2; j++) {
            	this.tilesCoveredByWhite[i][j] = otherBoard.getTilesCoveredByWhite()[i][j];
            }
		}
        
		n1 = otherBoard.getTilesCoveredByBlack().length;
		n2 = otherBoard.getTilesCoveredByBlack()[0].length;
		this.tilesCoveredByBlack = new int[n1][n2];
        for (int i=0; i<n1; i++) {
            for (int j=0; j<n2; j++) {
            	this.tilesCoveredByBlack[i][j] = otherBoard.getTilesCoveredByBlack()[i][j];
            }
		}

		this.player = otherBoard.whitePlays();

		this.halfMoveClock = otherBoard.getHalfMoveClock();
		this.halfMoveNumber = otherBoard.getHalfMoveNumber();

		this.isWhiteWin = otherBoard.isWhiteWin();
		this.isBlackWin = otherBoard.isBlackWin();

		this.whiteCapturedPiecesCounter = otherBoard.getWhiteCapturedPiecesCounter();
		this.blackCapturedPiecesCounter = otherBoard.getBlackCapturedPiecesCounter();
		
		this.score = otherBoard.getScore();
		this.lastCapturedPiecesValue = otherBoard.getLastCapturedPiecesValue();
	}
    

	// Make a move; it places a letter in the board
    public void makeMove(Move move, boolean displayMove) {
        List<String> positionsList = move.getPositions();

		// previous position
		// String previousPosition = positionsList.get(0);
		
        // next position
        String nextPosition = positionsList.get(1);

        Set<String> capturePositions = move.getCapturePositions();

        if (capturePositions.size() != 0) {
			for (String capturePosition : capturePositions) {
				if (!capturePosition.equals(nextPosition)) {
					int row = Utilities.getRowFromPosition(capturePosition);
					int column = Utilities.getColumnFromPosition(capturePosition);
					if (displayMove) {
						CheckersGUI.placePieceToPosition(capturePosition, new EmptyTile());
					} else {
						this.gameBoard[row][column] = new EmptyTile();
					}
				}
			}
		}
		
		movePieceFromAPositionToAnother(move, displayMove);
		
		this.lastMove = new Move(move);
	}
    
    
    // The parameter "displayMove" should be set to true when we
 	// make the move on the actual board. If the method is called
 	// while searching for a win, then the parameter "displayMove" should be set to false.
 	public void movePieceFromAPositionToAnother(Move move, boolean displayMove) {
 		// System.out.println("startPosition: " + startPosition);
 		// System.out.println("endPosition: " + endPosition);

		String positionStart = move.getPositions().get(0);
		String positionEnd = move.getPositions().get(1);
		Set<String> capturePositions = move.getCapturePositions();

 		int rowStart = Utilities.getRowFromPosition(positionStart);
 		int columnStart = Utilities.getColumnFromPosition(positionStart);
 		CheckersPiece checkersPiece = this.gameBoard[rowStart][columnStart];
 		// if (displayMove) {
	 	// 	System.out.println("rowStart: " + rowStart + ", columnStart: " + columnStart);
	 	// 	System.out.println("checkersPiece:" + checkersPiece);
 		// }
 		
 		int rowEnd = Utilities.getRowFromPosition(positionEnd);
 		int columnEnd = Utilities.getColumnFromPosition(positionEnd);
 		CheckersPiece endTile = this.gameBoard[rowEnd][columnEnd];
 		// if (displayMove) {
	 	// 	System.out.println("rowEnd: " + rowEnd + ", columnEnd: " + columnEnd);
	 	// 	System.out.println("endTile:" + endTile);
 		// }

 		// Allow only valid moves, for all the checkers pieces.
 		// Move only if the tile is empty or the tile contains an opponent checkersPiece.
 		// Also allow promotion moves.
 		// System.out.println("hintPositions: " + hintPositions);
 		if (endTile instanceof EmptyTile || 
 				checkersPiece.getAllegiance() != endTile.getAllegiance()) {

 			for (String capturePosition : getLastMove().getCapturePositions()) {
 				int captureRow = Utilities.getRowFromPosition(capturePosition);
 				int captureColumn = Utilities.getColumnFromPosition(capturePosition);
 				CheckersPiece capturePiece = this.gameBoard[captureRow][captureColumn];

				if (checkersPiece.getAllegiance() == Allegiance.WHITE) {
					this.lastCapturedPiecesValue += Utilities.getCheckersPieceValue(capturePiece);
				} else if (checkersPiece.getAllegiance() == Allegiance.BLACK) {
					this.lastCapturedPiecesValue -= Utilities.getCheckersPieceValue(capturePiece);
				}

			}

 			if (displayMove) {
				// System.out.println("before move board: " + this);
				CheckersGUI.removePieceFromPosition(positionStart);
				// System.out.println("after remove piece board: " + this);
				CheckersGUI.placePieceToPosition(positionEnd, checkersPiece);
				// System.out.println("after move board: " + this);
			} else {
				this.gameBoard[rowStart][columnStart] = new EmptyTile();
 				this.gameBoard[rowEnd][columnEnd] = checkersPiece;
			}

 			// Implementation of "man promotion" here.
 			if (checkersPiece instanceof Man) {

				if (checkersPiece.getAllegiance() == Allegiance.WHITE && rowEnd == numOfRows -1
					|| checkersPiece.getAllegiance() == Allegiance.BLACK && rowEnd == 0) {

 					CheckersPiece king = null;
 					
 					if (checkersPiece.getAllegiance() == Allegiance.WHITE) {
 						king = new King(Allegiance.WHITE);
 					} else if (checkersPiece.getAllegiance() == Allegiance.BLACK) {
 						king = new King(Allegiance.BLACK);
 					}

	 				if (displayMove) {
						if (checkersPiece.getAllegiance() == Allegiance.WHITE) {
							JOptionPane.showMessageDialog(null, "Promoting White Man to King",
									"White Man promotion", JOptionPane.INFORMATION_MESSAGE);
						} else if (checkersPiece.getAllegiance() == Allegiance.BLACK) {
							JOptionPane.showMessageDialog(null, "Promoting Black Man to King",
									"Black Man promotion", JOptionPane.INFORMATION_MESSAGE);
						}

						CheckersGUI.placePieceToPosition(positionEnd, king);
	 				} else {
						this.gameBoard[rowEnd][columnEnd] = king;
					}
 				
				}

 			}

 			setCovers();
 			
 			// Increase the halfMoveClock if no capture has occurred.
 	 		if (capturePositions.size() == 0) {
 	 			halfMoveClock++;
 	 		} else {  // a capture has occurred
 	 			halfMoveClock = 0;
 	 		}

 	 		// If a checkersPiece capture has occurred.
 	 		if (capturePositions.size() > 0) {

				if (checkersPiece.getAllegiance() == Allegiance.WHITE && capturePositions.size() > 0) {
					score += capturePositions.size();
					if (displayMove) {
						CheckersGUI.configureCapturedPiecesImages(Constants.BLACK);
					}
					this.blackCapturedPiecesCounter++;
				} else if (checkersPiece.getAllegiance() == Allegiance.BLACK && capturePositions.size() > 0) {
					score -= capturePositions.size();
					if (displayMove) {
						CheckersGUI.configureCapturedPiecesImages(Constants.WHITE);
					}
					this.whiteCapturedPiecesCounter++;
				}

 	 		}
 	 		
 		}
 		
 	}
 	
 	
    // Checks whether a given tile (with given row and column) contains a checkersPiece of the given player.
    // White pieces have positive values. Black pieces have negative values.
    private boolean rowColContainsPlayerPiece(int row, int column, boolean player) {
		return player == Constants.WHITE && gameBoard[row][column].getAllegiance() == Allegiance.WHITE
				|| player == Constants.BLACK && gameBoard[row][column].getAllegiance() == Allegiance.BLACK;
	}
    
    /* Generates the children of the state
     * Any square in the board that is empty, 
     * or is an opponent checkersPiece, results to a child.
     * Some special cases include "en passant" and castling.
     */
    public List<CheckersBoard> getChildren(boolean player) {
        List<CheckersBoard> children = new ArrayList<>();
        
        // int childPlayer = (getLastPlayer() == Constants.WHITE) ? Constants.BLACK : Constants.BLACK;
        
		// int i = 0;
        // System.out.println("**********************************************");

		Allegiance playerAllegiance = player == Constants.WHITE ? Allegiance.WHITE : Allegiance.BLACK;
		boolean captureMoveExists = checkIfCapturePositionExists(playerAllegiance);
		for (int row = 0; row< numOfRows; row++) {
			for (int column = 0; column< numOfColumns; column++) {
				CheckersPiece currentCheckersPiece = this.gameBoard[row][column];
				if (currentCheckersPiece.getAllegiance() == playerAllegiance) {
					String initialPosition = Utilities.getPositionByRowCol(row, column);

					Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(initialPosition);
					if (captureMoveExists) {
						removeNoCapturePositions(nextAndCapturePositions);
					}

					Set<String> nextPositions = nextAndCapturePositions.keySet();
					// System.out.println("nextPositions: " + nextPositions);
					
					if (nextPositions.size() != 0) {
				        for (String nextPosition: nextPositions) {
				        	// System.out.println(initialPosition + ": " + nextPositions);
							CheckersBoard child = new CheckersBoard(this);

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
		                    // System.out.println("player " + player + ", child " + i + ", last move -> " + child.getLastMove());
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
		for (int row = 0; row< numOfRows; row++) {
			for (int column = 0; column< numOfColumns; column++) {
				CheckersPiece currentCheckersPiece = this.gameBoard[row][column];
				if (currentCheckersPiece.getAllegiance() == playerAllegiance) {
					String initialPosition = Utilities.getPositionByRowCol(row, column);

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
    
    
    private int countLegalMovesFromRowCol(int row, int column, boolean player) {

		Allegiance playerAllegiance = player == Constants.WHITE ? Allegiance.WHITE : Allegiance.BLACK;
		boolean captureMoveExists = checkIfCapturePositionExists(playerAllegiance);
		int counter = 0;
	    if (rowColContainsPlayerPiece(row, column, player)) {
			String initialPosition = Utilities.getPositionByRowCol(row, column);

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


	/*
     * We use a heuristic function that takes into consideration 
     * how close we are to a win and the importance of 
     * the opponent's pieces we capture.
     */
    public double evaluate() {
		// System.out.println("EVALUATE!");
		int whiteScore = 0;
		int blackScore = 0;

		this.isWhiteWin = checkForWhiteWin();
		this.isBlackWin = checkForBlackWin();

		if (this.isWhiteWin) return Constants.WIN_VALUE;
		if (this.isBlackWin) return -Constants.WIN_VALUE;
		// if (checkForNoPieceCaptureDraw()) return 0;


		// String startPosition = lastMove.getPositions().get(0);
		String endPosition = lastMove.getPositions().get(1);
		// int endRow = Utilities.getRowFromPosition(endPosition);
		// int endColumn = Utilities.getColumnFromPosition(endPosition);
		CheckersPiece lastMovedPiece = Utilities.getCheckersPieceFromPosition(this.gameBoard, endPosition);
		// double lastMovedCheckersPieceValue = Utilities.getCheckersPieceValue(lastMovedPiece);
		// System.out.println("lastPiece: " + Utilities.getPieceNameByValue(lastPiece));


		/* DEBUGGING. */
		// System.out.println(lastMove);
		// System.out.println("lastCapturedPiecesValue: " + this.lastCapturedPiecesValue);

		// System.out.println("gameBoard");
		// printCheckersBoard(gameBoard);

		// Calculate the values of each checkersPiece and store them in the "valueBoard" array.
		int n1 = numOfRows;
		int n2 = numOfColumns;
		double[][] valueBoard = new double[n1][n2];
		for (int i = 0; i < n1; i++) {
			for (int j = 0; j < n2; j++) {
				/* In the beginning, these sum up to 12, for each player. */
				valueBoard[i][j] = Utilities.getCheckersPieceValue(this.gameBoard[i][j]);
			}
		}

		/* Evaluation for a capture move. */
		// Check if a White checkersPiece captured a Black checkersPiece, which means that the score has increased.
		if (lastMovedPiece.getAllegiance() == Allegiance.WHITE && this.lastCapturedPiecesValue != 0) {
			whiteScore += this.lastCapturedPiecesValue;
		}
		// If a Black checkersPiece captured a White checkersPiece, which means that the score has decreased.
		else if (lastMovedPiece.getAllegiance() == Allegiance.BLACK && this.lastCapturedPiecesValue != 0) {
			blackScore += this.lastCapturedPiecesValue;
		}
		/*
    	// Check if a White checkersPiece captured a Black checkersPiece, which means that the score has increased.
    	if (lastMovedPiece.getAllegiance() == Allegiance.WHITE && this.lastCapturedPiecesValue != 0) {
			// System.out.println("White captured a Black checkersPiece.");
			// If the White checkersPiece is covered, and it has no cover.
			if (this.tilesCoveredByBlack[endRow][endColumn] == 1 && this.tilesCoveredByWhite[endRow][endColumn] == 0) {
				whiteScore += 5 * (this.lastCapturedPiecesValue - lastMovedCheckersPieceValue);
				// whiteScore += 1;
			} 
			// If the White checkersPiece is covered, and it has cover.
			else if (this.tilesCoveredByBlack[endRow][endColumn] == 1 && this.tilesCoveredByWhite[endRow][endColumn] == 1) {
	    		whiteScore += 10 * (this.lastCapturedPiecesValue - lastMovedCheckersPieceValue);
				// whiteScore += 1;
			}
			// If the White checkersPiece is not covered, and it has no cover.
			else if (this.tilesCoveredByBlack[endRow][endColumn] == 0 && this.tilesCoveredByWhite[endRow][endColumn] == 0) {
				whiteScore += 80 * this.lastCapturedPiecesValue;
				// whiteScore += 1;
			}
			// If the White checkersPiece is not covered, and it has cover.
			else if (this.tilesCoveredByBlack[endRow][endColumn] == 0 && this.tilesCoveredByWhite[endRow][endColumn] == 1) {
				whiteScore += 100 * this.lastCapturedPiecesValue;
				// whiteScore += 2;
			}
		}
    	// If a Black checkersPiece captured a White checkersPiece, which means that the score has decreased.
    	else if (lastMovedPiece.getAllegiance() == Allegiance.BLACK && this.lastCapturedPiecesValue != 0) {
			// System.out.println("Black captured a White checkersPiece.");
    		// If the Black checkersPiece is covered, and it has no cover.
			if (this.tilesCoveredByWhite[endRow][endColumn] == 1 && this.tilesCoveredByBlack[endRow][endColumn] == 0) {
				blackScore += 5 * (this.lastCapturedPiecesValue - lastMovedCheckersPieceValue);
				// blackScore += 1;
			} 
			// If the Black checkersPiece is covered, and it has cover.
			else if (this.tilesCoveredByWhite[endRow][endColumn] == 1 && this.tilesCoveredByBlack[endRow][endColumn] == 1) {
				blackScore += 10 * (this.lastCapturedPiecesValue - lastMovedCheckersPieceValue);
				// blackScore += 1;
			}
			// If the Black checkersPiece is not covered, and it has no cover.
			else if (this.tilesCoveredByWhite[endRow][endColumn] == 0 && this.tilesCoveredByBlack[endRow][endColumn] == 0) {
				blackScore += 80 * this.lastCapturedPiecesValue;
				// blackScore += 1;
			}
			// If the Black checkersPiece is not covered, and it has cover.
			else if (this.tilesCoveredByWhite[endRow][endColumn] == 0 && this.tilesCoveredByBlack[endRow][endColumn] == 1) {
				blackScore += 100 * this.lastCapturedPiecesValue;
				// blackScore += 2;
			}
		}
    	*/


		/* Add to the score the sum of the values of all the pieces of each player. */
		/* Lower the score, for each checkersPiece covered by the opponent. */
		int whiteLegalMoves = 0;
		int blackLegalMoves = 0;
		for (int i = 0; i < numOfRows; i++) {
			for (int j = 0; j < numOfColumns; j++) {
				if (this.gameBoard[i][j].getAllegiance() == Allegiance.WHITE) {
					whiteScore += valueBoard[i][j];
				} if (this.gameBoard[i][j].getAllegiance() == Allegiance.BLACK) {
					blackScore += valueBoard[i][j];
				}
			}
		}
		/*
		for (int i = 0; i< numOfRows; i++) {
			for (int j = 0; j< numOfColumns; j++) {
				
				// Lower the score if the checkersPiece is covered by the opponent.
				// Else, if the checkersPiece is not covered, increment the score.
		    	// If the checkersPiece is White.
				if (this.gameBoard[i][j].getAllegiance() == Allegiance.WHITE) {
					// If the White checkersPiece is covered, and it has no cover.
					if (this.tilesCoveredByBlack[i][j] == 1 && this.tilesCoveredByWhite[i][j] == 0) {
						whiteScore -= 50 * valueBoard[i][j];
						// whiteScore -= Constants.ATTACK_MULTIPLIER * valueBoard[i][j];
					}
					// If the White checkersPiece is covered, and it has cover.
					else if (this.tilesCoveredByBlack[i][j] == 1 && this.tilesCoveredByWhite[i][j] == 1) {
			    		whiteScore -= 20 * valueBoard[i][j];
						// whiteScore -= Constants.ATTACK_MULTIPLIER * valueBoard[i][j];
					}
					// If the White checkersPiece is not covered, and it has no cover.
					else if (this.tilesCoveredByBlack[i][j] == 0 && this.tilesCoveredByWhite[i][j] == 0) {
						// whiteScore += valueBoard[i][j];
						whiteScore += valueBoard[i][j];
					}
					// If the White checkersPiece is not covered, and it has cover.
					else if (this.tilesCoveredByBlack[i][j] == 0 && this.tilesCoveredByWhite[i][j] == 1) {
						// whiteScore += valueBoard[i][j];
						whiteScore += valueBoard[i][j];
					}
				}
		    	// If the checkersPiece is Black.
				if (this.gameBoard[i][j].getAllegiance() == Allegiance.BLACK) {
					// If the Black checkersPiece is covered, and it has no cover.
					if (this.tilesCoveredByWhite[i][j] == 1 && this.tilesCoveredByBlack[i][j] == 0) {
						blackScore -= 50 * valueBoard[i][j];
						// blackScore -= Constants.ATTACK_MULTIPLIER * valueBoard[i][j];
					}
					// If the Black checkersPiece is covered, and it has cover.
					else if (this.tilesCoveredByWhite[i][j] == 1 && this.tilesCoveredByBlack[i][j] == 1) {
						blackScore -= 20 * valueBoard[i][j];
						// blackScore -= Constants.ATTACK_MULTIPLIER * valueBoard[i][j];
					}
					// If the Black checkersPiece is not covered, and it has no cover.
					else if (this.tilesCoveredByWhite[i][j] == 0 && this.tilesCoveredByBlack[i][j] == 0) {
						// blackScore += valueBoard[i][j];
						blackScore += valueBoard[i][j];
					}
					// If the Black checkersPiece is not covered, and it has cover.
					else if (this.tilesCoveredByWhite[i][j] == 0 && this.tilesCoveredByBlack[i][j] == 1) {
						// blackScore += valueBoard[i][j];
						blackScore += valueBoard[i][j];
					}
				}
				
				whiteLegalMoves += countLegalMovesFromRowCol(i, j, Constants.WHITE);
				blackLegalMoves += countLegalMovesFromRowCol(i, j, Constants.BLACK);
				
			}
		}
		*/
		
    	whiteScore += Constants.MOBILITY_MULTIPLIER * whiteLegalMoves;
    	blackScore += Constants.MOBILITY_MULTIPLIER * blackLegalMoves;

		return whiteScore - blackScore;
	}
    
    
    @SuppressWarnings("unused")
    // Might be used to determine if we are in a late game state.
	private int getPlayerNumOfPiecesLeft(boolean player) {
    	int numOfPieces = 0;
    	for (int i = 0; i< numOfRows; i++) {
    		for (int j = 0; j< numOfColumns; j++) {
    			if ((player == Constants.WHITE && gameBoard[i][j].getAllegiance() == Allegiance.WHITE)
    				|| (player == Constants.BLACK && gameBoard[i][j].getAllegiance() == Allegiance.BLACK))
    				numOfPieces++;
    		}
    	}
    	return numOfPieces;
    }
    
    
	private boolean isKingLost(Allegiance playerAllegiance) {
    	int n1 = this.gameBoard.length;
    	int n2 = this.gameBoard[0].length;
    	for (int i=0; i<n1; i++) {
    		for (int j=0; j<n2; j++) {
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

    	// if (checkForNoPieceCaptureDraw()) return true;

        return false;
    }
    

	public boolean isTerminalState() {
		if (isWhiteWin() || isBlackWin()) {
			// || checkForNoPieceCaptureDraw()()) {
			return true;
		}
		return false;
	}
	
	
    public void emptyTheCheckersBoard() {
        for (int i = 0; i< numOfRows; i++) {
            for (int j = 0; j< numOfColumns; j++) {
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
        for (int i = 0; i< numOfRows; i++) {
            for (int j = 0; j< numOfColumns; j++) {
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
		int row = Utilities.getRowFromPosition(position);
		int column = Utilities.getColumnFromPosition(position);
		CheckersPiece checkersPiece = this.getGameBoard()[row][column];

		return checkersPiece.getNextAndCapturePositions(position, this, false);
	}


	public boolean checkIfCapturePositionExists(Allegiance allegiance) {
    	boolean capturePositionExists = false;
		for (int i=0; i<numOfRows; i++) {
			for (int j=0; j<numOfColumns; j++) {
				CheckersPiece currentCheckersPiece = this.getGameBoard()[i][j];
				if (allegiance == currentCheckersPiece.getAllegiance()) {
					String currentPosition = Utilities.getPositionByRowCol(i, j);
					Map<String, Set<String>> currentNextAndCapturePositions = currentCheckersPiece.getNextAndCapturePositions(currentPosition, this, false);
					Set<String> currentNextPositions = currentNextAndCapturePositions.keySet();
					for (String currentNextPosition : currentNextPositions) {
						Set<String> currentCapturePositions = currentNextAndCapturePositions.get(currentNextPosition);
						if (currentCapturePositions.size() > 0) {
							capturePositionExists = true;
						}
					}
				}
			}
		}

		return capturePositionExists;
	}


	public void removeNoCapturePositions(Map<String, Set<String>> nextAndCapturePositions) {
		Set<String> nextPositions = new HashSet<>(nextAndCapturePositions.keySet());

		if (nextPositions.size() != 0) {
			for (String nextPosition: nextPositions) {
				Set<String> capturePositions = nextAndCapturePositions.get(nextPosition);
				if (capturePositions.size() == 0) {
					nextAndCapturePositions.remove(nextPosition);
				}
			}
		}
	}


	// It should be called after we move any checkersPiece in the this.
	// For many checkersPiece moves at once we only need to call this method once in the end
	// (for example when calling the initial state of the checkersBoard).
	public void setCovers() {
		
		// First, remove all the covered areas.
		for (int i=0; i<numOfRows; i++) {
			for (int j=0; j<numOfColumns; j++) {
				this.tilesCoveredByWhite[i][j] = 0;
				this.tilesCoveredByBlack[i][j] = 0;
			}
		}
		
		for (int i = 0; i< numOfRows; i++) {
			for (int j = 0; j< numOfColumns; j++) {

				CheckersPiece checkersPiece = this.gameBoard[i][j];
				String position = Utilities.getPositionByRowCol(i, j);

				Map<String, Set<String>> nextAndCapturePositions = checkersPiece.getNextAndCapturePositions(position, this, true);
				Set<String> coverPositions = nextAndCapturePositions.keySet();

				// System.out.println("position: " + position + ", coverPositions: " + coverPositions);
				
				if (coverPositions.size() != 0) {
					for (String coverPosition: coverPositions) {
						int row = Utilities.getRowFromPosition(coverPosition);
						int column = Utilities.getColumnFromPosition(coverPosition);
						if (checkersPiece.getAllegiance() == Allegiance.WHITE)
							this.tilesCoveredByWhite[row][column] = 1;
						else if (checkersPiece.getAllegiance() == Allegiance.BLACK)
							this.tilesCoveredByBlack[row][column] = 1;
					}
				}
					
			}
		}
		
	}
	

	// Check if White wins!
	public boolean checkForWhiteWin() {
		
		this.isWhiteWin = true;
		boolean captureMoveExists = checkIfCapturePositionExists(Allegiance.BLACK);
		for (int i=0; i<numOfRows; i++) {
			for (int j=0; j<numOfColumns; j++) {
				CheckersPiece currentCheckersPiece = this.gameBoard[i][j];
				if (currentCheckersPiece.getAllegiance() == Allegiance.BLACK) {
					String position = Utilities.getPositionByRowCol(i, j);

					Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(position);
					if (captureMoveExists) {
						removeNoCapturePositions(nextAndCapturePositions);
					}

					Set<String> nextPositions = nextAndCapturePositions.keySet();

					if (nextPositions.size() != 0) {
						this.isWhiteWin = false;
					}
				}

			}
		}

		return this.isWhiteWin;
	}
	

	// Check if Black wins!
	public boolean checkForBlackWin() {

		this.isBlackWin = true;
		boolean captureMoveExists = checkIfCapturePositionExists(Allegiance.WHITE);
		for (int i=0; i<numOfRows; i++) {
			for (int j=0; j<numOfColumns; j++) {
				CheckersPiece currentCheckersPiece = this.gameBoard[i][j];
				if (currentCheckersPiece.getAllegiance() == Allegiance.WHITE) {
					String position = Utilities.getPositionByRowCol(i, j);

					Map<String, Set<String>> nextAndCapturePositions = getNextAndCapturePositions(position);
					if (captureMoveExists) {
						removeNoCapturePositions(nextAndCapturePositions);
					}

					Set<String> nextPositions = nextAndCapturePositions.keySet();

					if (nextPositions.size() != 0) {
						this.isBlackWin = false;
					}
				}

			}
		}

		return this.isBlackWin;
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

	public Move getLastMove() {
		return lastMove;
	}
	
	public void setLastMove(Move lastMove) {
		this.lastMove.setPositions(lastMove.getPositions());
		this.lastMove.setCapturePositions(lastMove.getCapturePositions());
		this.lastMove.setValue(lastMove.getValue());
	}

	public CheckersPiece[][] getGameBoard() {
		return gameBoard;
	}

	public void setGameBoard(CheckersPiece[][] gameBoard) {
		int n1 = gameBoard.length;
		int n2 = gameBoard[0].length;
		this.gameBoard = new CheckersPiece[n1][n2];
		for (int i=0; i<n1; i++) {
			for (int j=0; j<n2; j++) {
				this.gameBoard[i][j] = gameBoard[i][j];
			}
		}
	}
	
	public int[][] getTilesCoveredByWhite() {
		return tilesCoveredByWhite;
	}

	public void setTilesCoveredByWhite(int[][] tilesCoveredByWhite) {
		int n1 = tilesCoveredByWhite.length;
		int n2 = tilesCoveredByWhite[0].length;
		this.tilesCoveredByWhite = new int[n1][n2];
		for (int i=0; i<n1; i++) {
			for (int j=0; j<n2; j++) {
				this.tilesCoveredByWhite[i][j] = tilesCoveredByWhite[i][j];
			}
		}
	}

	public int[][] getTilesCoveredByBlack() {
		return tilesCoveredByBlack;
	}

	public void setTilesCoveredByBlack(int[][] tilesCoveredByBlack) {
		int n1 = tilesCoveredByBlack.length;
		int n2 = tilesCoveredByBlack[0].length;
		this.tilesCoveredByBlack = new int[n1][n2];
		for (int i=0; i<n1; i++) {
			System.arraycopy(tilesCoveredByBlack[i], 0, this.tilesCoveredByBlack[i], 0, n2);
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

	public boolean isWhiteWin() {
		return isWhiteWin;
	}

	public void setWhiteWin(boolean isWhiteWin) {
		this.isWhiteWin = isWhiteWin;
	}

	public boolean isBlackWin() {
		return isBlackWin;
	}

	public void setBlackWin(boolean isBlackWin) {
		this.isBlackWin = isBlackWin;
	}

	public int getHalfMoveClock() {
		return halfMoveClock;
	}

	public void setHalfMoveClock(int halfMoveClock) {
		this.halfMoveClock = halfMoveClock;
	}
	
	public boolean checkForNoPieceCaptureDraw() {
		return this.halfMoveClock >= Constants.NO_PIECE_CAPTURE_DRAW_HALF_MOVES_LIMIT;
	}

	public int getWhiteCapturedPiecesCounter() {
		return whiteCapturedPiecesCounter;
	}

	public void setWhiteCapturedPiecesCounter(int whiteCapturedPiecesCounter) {
		this.whiteCapturedPiecesCounter = whiteCapturedPiecesCounter;
	}

	public int getBlackCapturedPiecesCounter() {
		return blackCapturedPiecesCounter;
	}

	public void setBlackCapturedPiecesCounter(int blackCapturedPiecesCounter) {
		this.blackCapturedPiecesCounter = blackCapturedPiecesCounter;
	}
	
	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
	
	public double getLastCapturedPiecesValue() {
		return lastCapturedPiecesValue;
	}

	public void setLastCapturedPiecesValue(int lastCapturedPiecesValue) {
		this.lastCapturedPiecesValue = lastCapturedPiecesValue;
	}

	// It prints the checkers board on the console.
   	public static void printCheckersBoard(CheckersPiece[][] checkersBoard) {
		System.out.println(getCheckersBoardString(checkersBoard));
	}
   	
   	public static String getCheckersBoardString(CheckersPiece[][] checkersBoard) {
   		StringBuilder output = new StringBuilder();
   		output.append("    A   B   C   D   E   F   G   H\n");
   		output.append("  ---------------------------------\n");
   		int n1 = checkersBoard.length;
   		int n2 = checkersBoard[0].length;
		for (int i=0; i<n1; i++) {
			output.append(n1 - i).append(" |");
			for (int j=0; j<n2; j++) {
				output.append(" ").append(checkersBoard[n1 - 1 - i][j].getCheckersPieceChar()).append(" |");
			}
			output.append(" ").append(n1 - i).append("\n");
		}
		output.append("  ---------------------------------\n");
		output.append("    A   B   C   D   E   F   G   H\n");
		
		return output.toString();
   	}
   	
   	
   	@Override
   	public String toString() {
   		return getCheckersBoardString(this.gameBoard);
   	}
   	
}
