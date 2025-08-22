package com.patient.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Custom exception class to handle cases where a resource is not found.
 * This exception is typically thrown when a requested resource is missing
 * or cannot be found in the system.
 */
@Getter
@RequiredArgsConstructor
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}
