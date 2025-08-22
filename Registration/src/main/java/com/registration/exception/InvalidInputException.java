package com.registration.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Exception thrown when an invalid or null input is provided.
 */

@RequiredArgsConstructor
@Getter
public class InvalidInputException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}