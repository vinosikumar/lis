package com.user.exception;

/**
 * Exception thrown when an invalid or null input is provided.
 */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}