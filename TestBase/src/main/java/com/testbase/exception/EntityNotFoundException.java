package com.testbase.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for entity not found.
 */
@Getter
@RequiredArgsConstructor
public class EntityNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}