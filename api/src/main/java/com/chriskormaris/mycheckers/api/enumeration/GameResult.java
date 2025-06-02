package com.chriskormaris.mycheckers.api.enumeration;

// This enum has NO effect on the code at the moment.
public enum GameResult {
	NONE,

	WHITE_WIN,
	BLACK_WIN,

	CONDITIONAL_NO_CAPTURE_DRAW,
	UNCONDITIONAL_NO_CAPTURE_DRAW,
	THREEFOLD_REPETITION_DRAW,
	FIVEFOLD_REPETITION_DRAW

	// WIN_BY_RESIGNATION,
	// DRAW_BY_MUTUAL_AGREEMENT
}
