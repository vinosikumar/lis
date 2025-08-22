package com.example.gateway.exception;

/**
 * Custom exception for handling JWT validation errors.
 * This exception is thrown when a JWT token fails validation
 * due to issues like invalid signature, expired token, or decryption failure.
 */
public class JwtValidationException extends RuntimeException {
    public JwtValidationException(String message) {
        super(message);
    }

    public JwtValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

