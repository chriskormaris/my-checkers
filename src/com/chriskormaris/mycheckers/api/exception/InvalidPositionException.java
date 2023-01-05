package com.chriskormaris.mycheckers.api.exception;

public class InvalidPositionException extends RuntimeException {

	public InvalidPositionException(String message) {
		super("Invalid position given.\n" + message);
	}

}
