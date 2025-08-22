package com.user.exception;

/**
 * Custom exception thrown when a version is not found for a given ID.
 */
public class VersionNotFoundException extends RuntimeException {

    /**
     * Constructs a new VersionNotFoundException with the specified detail message.
     *
     * @param message the detail message, which provides additional information about the exception.
     */
    public VersionNotFoundException(String message) {
        super(message);
    }
}
