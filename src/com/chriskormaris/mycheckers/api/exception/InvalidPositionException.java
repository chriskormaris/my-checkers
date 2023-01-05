package com.chriskormaris.mycheckers.api.exception;

public class InvalidPositionException extends RuntimeException {

	/**
	 *
	 */
	private static final long serialVersionUID = 4797768551407700600L;

	public InvalidPositionException(String message) {
		super("Invalid position given.\n" + message);
	}

}
