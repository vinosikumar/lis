package com.testbase.exception;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Custom exception thrown when a resource is not found.
 */
@Getter
@RequiredArgsConstructor
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}

