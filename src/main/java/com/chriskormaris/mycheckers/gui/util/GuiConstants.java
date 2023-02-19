package com.chriskormaris.mycheckers.gui.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.awt.*;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class GuiConstants {

	public static final String TITLE = "My Checkers Game";

	public static final String VERSION = "3.6.8";

	public static final String FIRST_TURN_TEXT = "Turn: 1. White plays first.";
	public static final String ZERO_SCORE_TEXT = "Score: 0";

	public static final Dimension SCREEN_SIZE = Toolkit.getDefaultToolkit().getScreenSize();

	public static final int DEFAULT_HEIGHT = (int) SCREEN_SIZE.getHeight() - 60;
	public static final int DEFAULT_WIDTH = DEFAULT_HEIGHT + 40;

	public static final int CHECKER_SQUARE_PIXEL_SIZE = 64;
	public static final int CAPTURED_CHECKER_PIXEL_SIZE = 16;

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

	public static final String RULES =
			"The game of checkers is strictly played by 2 players, White and Black.\n"
					+ "In this variation the Checkers board is 8x8 and it consists of 8, or 12 (the default) for each player.\n"
					+ "There are 2 different checker types: 1) \"Piece\", 2) \"King\". White always plays first.\n"
					+ "A checker can only move to an empty diagonal square, capturing one or more opponent's checkers or none at all.\n"
					+ "It can jump diagonally over opponent's checkers, to capture them.\n"
					+ "\nTo win the game you must:\n"
					+ "Make the opponent run out of moves, either by trapping its checkers, just so they can't move, or by capturing them all.\n"
					+ "\nThe game ends in a draw if:\n"
					+ "50 turns have passed and neither player has captured any opponent's checker, and then the player that plays next decides to declare a draw.\n"
					+ "\nThe checkers can move on the Checkers board as follows:\n"
					+ "  1) The \"Piece\" can move one square forward left or right diagonally if not capturing opponent's checkers.\n"
					+ "     It can move backwards only if it makes a capture move.\n"
					+ "     If a \"Piece\" reaches the final row of the opponent's side of the Checkers board, the player can promote it to a \"King\".\n"
					+ "  2) The \"King\" can move diagonally any number of squares. It is the strongest checker in the game.\n"
					+ "\nIf a player has at least one capture move to make, he must make it and he can't make a no capture move that turn.\n"
					+ "If there are two checkers next to each other in the same diagonal, another checker can't jump over them and thus, it can't make a capture move.";

}
