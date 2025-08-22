package com.acknowledge.exception;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class SpecimenNotFoundException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    private final Integer errorCode;
    private final String exceptionMessage;


}