package com.chriskormaris.mycheckers.api.exception;

public class InvalidPositionFormatException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 4797768551407700600L;

    public InvalidPositionFormatException(String message) {
        super("Invalid position format given.\n" + message);
    }

}
