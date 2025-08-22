package com.user.exception;

/**
 * Custom exception thrown when a resource (user) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructor for ResourceNotFoundException.
     *
     * @param message the error message.
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
