package com.facility.exception;

/**
 * Custom exception class for handling errors related to SiteParam.
 * <p>
 * This exception is thrown when an entity is not found or an invalid operation occurs.
 * </p>
 */
public class CustomException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     *
     * @param message the detail message, which provides more information about the exception
     */
    public CustomException(String message) {
        super(message);
    }
}

