package com.acknowledge.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ReportSubmissionException extends RuntimeException {
    private final String exceptionMessage;
}

