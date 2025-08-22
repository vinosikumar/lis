package com.registration.exception;

/**
 * Exception thrown when there is an error with document number operations.
 */
public class DocumentNumberException extends RuntimeException {

    private final String errorCode;

    public DocumentNumberException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DocumentNumberException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
