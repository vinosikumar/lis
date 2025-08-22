package com.result.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The type Redis exception.
 */
@Getter
@RequiredArgsConstructor
public class RedisException extends RuntimeException  {
    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String exceptionMessage;
}
