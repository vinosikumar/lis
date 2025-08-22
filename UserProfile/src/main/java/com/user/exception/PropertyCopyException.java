package com.user.exception;

/**
 * Custom exception thrown when an error occurs while copying properties.
 */
public class PropertyCopyException extends RuntimeException {

    /**
     * Constructor for PropertyCopyException.
     *
     * @param message the error message.
     * @param cause the cause of the exception.
     */
    public PropertyCopyException(String message, Throwable cause) {
        super(message, cause);
    }
}