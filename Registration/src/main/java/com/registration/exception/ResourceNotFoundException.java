package com.registration.exception;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Exception thrown when a requested resource is not found.
 *
 * This exception is typically used to indicate that the requested entity or object
 * could not be located within the application's data or storage.
 *
 * Extends {@link RuntimeException}, thus it is an unchecked exception.
 */
@RequiredArgsConstructor
@Getter
public class ResourceNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}
