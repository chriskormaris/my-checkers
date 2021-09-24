package utility;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;

public class Constants {

    public static final String VERSION = "1.2.3";
    public static final Dimension SCREEN_SIZE = Toolkit.getDefaultToolkit().getScreenSize();

    public static final int DEFAULT_HEIGHT = (int) SCREEN_SIZE.getHeight() - 60;
    public static final int DEFAULT_WIDTH = DEFAULT_HEIGHT + 40;
    public static final int CHECKER_SQUARE_PIXEL_SIZE = 48;
    public static final int CAPTURED_PIECE_PIXEL_SIZE = 16;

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

    public static final Color BROWN = new Color(100, 70, 36);
    public static final Color BRIGHT_PINK = new Color(240, 207, 207);
    public static final Color DARK_GREEN = new Color(37, 82, 59);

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
    public static final String ICON_PATH = "images/icon.png";
    public static final String WHITE_IMG_PATH = "images/white/";
    public static final String WHITE_PIECE_IMG_PATH = WHITE_IMG_PATH + "piece.png";
    public static final String WHITE_KING_IMG_PATH = WHITE_IMG_PATH + "king.png";
    public static final String BLACK_IMG_PATH = "images/black/";
    public static final String BLACK_PIECE_IMG_PATH = BLACK_IMG_PATH + "piece.png";
    public static final String BLACK_KING_IMG_PATH = BLACK_IMG_PATH + "king.png";

    public static final double PIECE_VALUE = 1;
    public static final double KING_VALUE = 10;

    // public static final double MOBILITY_MULTIPLIER = 1;
    // public static final double ATTACK_MULTIPLIER = 1;

    public static final double WIN_VALUE = Integer.MAX_VALUE;

    public static final String RULES =
            "The game of checkers is strictly played by 2 players, White and Black.\n"
                    + "In this variation the checkers board is 8x8 and it consists of 8, or 12 (the default) for each player.\n"
                    + "There are 2 different checker types: 1) \"Piece\", 2) \"King\". White always plays first.\n"
                    + "A checker can only move to an empty diagonal tile, capturing one or more opponent's checkers or none at all.\n"
                    + "It can jump diagonally over opponent's checkers, to capture them.\n"
                    + "\nTo win the game you must:\n"
                    + "Make the opponent run out of moves, either by trapping its checkers, just so they can't move, or by capturing them all.\n"
                    + "\nThe game ends in a draw if:\n"
                    + "50 turns have passed and neither player has captured any opponent's checker, and then the player that plays next decides to declare a draw.\n"
                    + "\nThe checkers can move on the checkers board as follows:\n"
                    + "  1) The \"Piece\" can move one tile forward left or right diagonally if not capturing opponent's checkers.\n"
                    + "     It can move backwards only if it makes a capture move.\n"
                    + "     If a \"Piece\" reaches the final row of the opponent's side of the checkers board, the player can promote it to a \"King\".\n"
                    + "  2) The \"King\" can move diagonally any number of tiles. It is the strongest checker in the game.\n"
                    + "\nIf a player has at least one capture move to make, he must make it and he can't make a no capture move that turn.\n"
                    + "If there are two checkers next to each other in the same diagonal, another checker can't jump over them and thus, it can't make a capture move.";

    private Constants() {
    }  // Prevents instantiation.

}
