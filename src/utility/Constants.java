package utility;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;

public class Constants {

	private Constants() { }  // Prevents instantiation.

	public static final String VERSION = "1.0.0";

	public static final Dimension SCREEN_SIZE = Toolkit.getDefaultToolkit().getScreenSize();

	public static final int DEFAULT_HEIGHT = (int) SCREEN_SIZE.getHeight() - 60;
	public static final int DEFAULT_WIDTH = DEFAULT_HEIGHT + 40;

	public static final int CHESS_SQUARE_PIXEL_SIZE = 48;
	public static final int CAPTURED_PIECE_PIXEL_SIZE = 16;

	/* the default number of rows, (this may not always be 8) */
	public static final int DEFAULT_NUM_OF_ROWS_AND_COLUMNS = 8;
	// public static final int DEFAULT_NUM_OF_ROWS_AND_COLUMNS = 12;

	// public static final int DEFAULT_NUM_OF_CHECKERS = 8;
	public static final int DEFAULT_NUM_OF_CHECKERS = 12;
	// public static final int DEFAULT_NUM_OF_CHECKERS = 16;

	/* this could be 1, 2 or 3 at maximum */
	public static final int DEFAULT_MAX_DEPTH = 2;

	public static final int NO_PIECE_CAPTURE_DRAW_HALF_MOVES_LIMIT = 100;
	public static final int MIDDLE_GAME_HALF_MOVES_THRESHOLD = 24;

	public static final long AI_MOVE_MILLISECONDS = 250;

	public static final Color BROWN = new Color(100, 70, 36);
	public static final Color BRIGHT_PINK = new Color(240, 207, 207);
	public static final Color DARK_GREEN = new Color(37, 82, 59);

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

	public static final boolean WHITE = true;
	public static final boolean BLACK = false;

	public static final boolean FORWARD = true;
	public static final boolean BACKWARDS = false;

	public static final boolean LEFT = true;
	public static final boolean RIGHT = false;

	public static final char WHITE_MAN = 'M';
	public static final char WHITE_KING = 'K';

	public static final char BLACK_MAN = 'm';
	public static final char BLACK_KING = 'k';

	public static final String DEFAULT_STARTING_PIECES = "1m1m1m1m/m1m1m1m1/1m1m1m1m/8/8/M1M1M1M1/1M1M1M1M/M1M1M1M1";
	public static final String DEFAULT_STARTING_POSITION = DEFAULT_STARTING_PIECES + " w 0 1";

	public static final String ICON_PATH = "images/icon.png";

	public static final String WHITE_IMG_PATH = "images/white/";

	public static final String WHITE_MAN_IMG_PATH = WHITE_IMG_PATH + "pawn.png";
	public static final String WHITE_KING_IMG_PATH = WHITE_IMG_PATH + "king.png";

	public static final String BLACK_IMG_PATH = "images/black/";

	public static final String BLACK_MAN_IMG_PATH = BLACK_IMG_PATH + "pawn.png";
	public static final String BLACK_KING_IMG_PATH = BLACK_IMG_PATH + "king.png";

	public static final double MAN_VALUE = 1;
	public static final double KING_VALUE = 10;

	public static final double MOBILITY_MULTIPLIER = 2;
	public static final double ATTACK_MULTIPLIER = 2;
	public static final double WIN_VALUE = Integer.MAX_VALUE;

}
