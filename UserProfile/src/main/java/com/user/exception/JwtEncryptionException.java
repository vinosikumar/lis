package com.user.exception;

/**
 * The type JwtEncryptionException.
 */
public class JwtEncryptionException extends RuntimeException {
    public JwtEncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}

