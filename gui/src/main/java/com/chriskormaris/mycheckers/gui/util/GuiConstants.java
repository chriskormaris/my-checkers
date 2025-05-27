package com.chriskormaris.mycheckers.gui.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.awt.*;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class GuiConstants {

	public static final String TITLE = "My Checkers Game";

	public static final String VERSION = "5.1.1";

	public static final String FIRST_MOVE_TEXT = "Move: 1. White plays first.";
	public static final String ZERO_SCORE_TEXT = "Score: 0";

	public static final int CHECKER_SQUARE_PIXEL_SIZE = 56;
	public static final int CAPTURED_CHECKER_PIXEL_SIZE = 16;

	public static final long AI_MOVE_DELAY_MILLISECONDS = 100L;

	public static final int DEFAULT_TIME_LIMIT_SECONDS = 300;

	public static final Color BROWN = new Color(100, 70, 36);
	public static final Color BRIGHT_PINK = new Color(240, 207, 207);
	public static final Color DARK_GREEN = new Color(37, 82, 59);

	public static final String IMG_PATH = "images/";
	public static final String ICON_PATH = IMG_PATH + "icon.png";
	public static final String WHITE_IMG_PATH = IMG_PATH + "white/";
	public static final String WHITE_PIECE_IMG_PATH = WHITE_IMG_PATH + "piece.png";
	public static final String WHITE_KING_IMG_PATH = WHITE_IMG_PATH + "king.png";
	public static final String BLACK_IMG_PATH = IMG_PATH + "black/";
	public static final String BLACK_PIECE_IMG_PATH = BLACK_IMG_PATH + "piece.png";
	public static final String BLACK_KING_IMG_PATH = BLACK_IMG_PATH + "king.png";

	public static final String RULES = "The game of Checkers is strictly played by 2 players, White and Black.\n"
			+ "In this variation the Checkers board is 8x8 and it consists of 8, or 12 (the default) for each player.\n"
			+ "There are 2 different Checker types: 1) \"Piece\", 2) \"King\". White always plays first.\n"
			+ "A Checker can only move to an empty diagonal square, capturing one or more opponent's Checkers or none at all.\n"
			+ "It can jump diagonally over opponent's Checkers, to capture them.\n"
			+ "\nTo win the game you must:\n"
			+ "Make the opponent run out of moves, either by trapping its Checkers, just so they can't move, or by capturing them all.\n"
			+ "\nThe following scenarios are considered a draw:\n"
			+ "  1) If 50 moves have been played and neither player has captured any opponent's Checker, then the player that plays next can declare a draw.\n"
			+ "  2) If 75 moves have been played and neither player has captured any opponent's Checker, then the game automatically ends in a draw.\n"
			+ "  3) If the exact Checkers board position is repeated 3 times, at any time in the game, not necessarily successively,\n"
			+ "     then the player that plays next can declare a draw. This scenario is called threefold repetition.\n"
			+ "  4) If the exact Checkers board position is repeated 5 times, at any time in the game, not necessarily successively,\n"
			+ "     then the game automatically ends in a draw. This scenario is called fivefold repetition.\n"
			+ "\nThe Checkers can move on the Checkers board as follows:\n"
			+ "  1) The \"Piece\" can move one square forward left or right diagonally if not capturing opponent's Checkers.\n"
			+ "     It can jump over opponent's Checkers to capture one or more, if possible.\n"
			+ "     If a \"Piece\" reaches the final row of the opponent's side of the Checkers board, the player can promote it to a \"King\".\n"
			+ "  2) The \"King\" can move diagonally any number of squares, forwards or backwards, either to simply move or to make a capture.\n"
			+ "     It is the strongest Checker in the game.\n"
			+ "\nIf a player has at least one capture move to make, he must make it and he can't make a no capture move that time.\n"
			+ "If there are two Checkers next to each other in the same diagonal, another Checker can't jump over them and thus, it can't make a capture move.";

}
