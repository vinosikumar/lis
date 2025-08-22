package com.first_review.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@RequiredArgsConstructor
@Getter
public class ErrorCodeException extends RuntimeException implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;
}
