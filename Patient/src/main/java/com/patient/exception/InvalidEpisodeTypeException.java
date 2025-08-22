package com.patient.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class InvalidEpisodeTypeException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;

}
