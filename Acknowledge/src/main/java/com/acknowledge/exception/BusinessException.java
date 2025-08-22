package com.acknowledge.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;

/**
 * The type Business exception.
 */
@RequiredArgsConstructor
@Getter
public class BusinessException extends RuntimeException implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}