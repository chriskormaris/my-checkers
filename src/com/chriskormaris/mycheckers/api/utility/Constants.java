package com.chriskormaris.mycheckers.api.utility;

public class Constants {

    /* the default number of rows, (this may not always be 8) */
    public static final int DEFAULT_NUM_OF_ROWS_AND_COLUMNS = 8;

    // public static final int DEFAULT_NUM_OF_CHECKERS = 8;
    public static final int DEFAULT_NUM_OF_CHECKERS = 12;

    // public static final int DEFAULT_NUM_OF_ROWS_AND_COLUMNS = 12;
    /* this could be 1, 2, 3, 4 or 5 at maximum */
    public static final int DEFAULT_MAX_DEPTH = 4;

    // public static final int DEFAULT_NUM_OF_CHECKERS = 16;

    public static final int NO_CAPTURE_DRAW_MOVES_LIMIT = 50;
    public static final int NO_CAPTURE_DRAW_HALF_MOVES_LIMIT = NO_CAPTURE_DRAW_MOVES_LIMIT * 2;

    public static final long AI_MOVE_MILLISECONDS = 250;

    // public static final int MIDDLE_GAME_MOVES_THRESHOLD = 12;
    // public static final int MIDDLE_GAME_HALF_MOVES_THRESHOLD = MIDDLE_GAME_MOVES_THRESHOLD * 2;

    public static final boolean WHITE = true;
    public static final boolean BLACK = false;

    // NOT USED
	/*
	public static String[][] checkersPositions = new String[][]{
		{"A8", "B8", "C8", "D8", "E8", "F8", "G8", "H8"},
		{"A7", "B7", "C7", "D7", "E7", "F7", "G7", "H7"},
		{"A6", "B6", "C6", "D6", "E6", "F6", "G6", "H6"},
		{"A5", "B5", "C5", "D5", "E5", "F5", "G5", "H5"},
		{"A4", "B4", "C4", "D4", "E4", "F4", "G4", "H4"},
		{"A3", "B3", "C3", "D3", "E3", "F3", "G3", "H3"},
		{"A2", "B2", "C2", "D2", "E2", "F2", "G2", "H2"},
		{"A1", "B1", "C1", "D1", "E1", "F1", "G1", "H1"}
    };
    */

    public static final boolean FORWARD = true;
    public static final boolean BACKWARDS = false;
    public static final boolean LEFT = true;
    public static final boolean RIGHT = false;

    public static final char WHITE_PIECE = 'P';
    public static final char WHITE_KING = 'K';
    public static final char BLACK_PIECE = 'p';
    public static final char BLACK_KING = 'k';

    public static final String DEFAULT_STARTING_PIECES = "1p1p1p1p/p1p1p1p1/1p1p1p1p/8/8/P1P1P1P1/1P1P1P1P/P1P1P1P1";
    public static final String DEFAULT_STARTING_POSITION = DEFAULT_STARTING_PIECES + " w 0 1";

    public static final double PIECE_VALUE = 1;
    public static final double KING_VALUE = 10;

    // public static final double MOBILITY_MULTIPLIER = 1;
    // public static final double ATTACK_MULTIPLIER = 1;

    public static final double WIN_VALUE = Integer.MAX_VALUE;

    private Constants() {
    }  // Prevents instantiation.

}
