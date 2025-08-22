package com.acknowledge.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class InvalidSpecimenException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    private final Integer errorCode;
    private final String exceptionMessage;
}