package com.patient.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;

@RequiredArgsConstructor
@Getter
public class InvalidPatientIdException extends RuntimeException implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String errorCode;
    private final String message;
}

