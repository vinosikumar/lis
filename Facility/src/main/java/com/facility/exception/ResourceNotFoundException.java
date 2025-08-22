package com.facility.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Custom exception for resource not found scenarios.
 */
@Getter
@RequiredArgsConstructor
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;


}
