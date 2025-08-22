package com.facility.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for managing application-specific exceptions.
 * <p>
 * This handler catches exceptions that occur within the application and returns appropriate error responses
 * to the client. It handles different types of exceptions, such as runtime exceptions and general exceptions,
 * and provides meaningful HTTP status codes and messages in the response.
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles runtime exceptions that occur in the application.
     * <p>
     * This method catches any runtime exceptions thrown by the application and returns a response with a
     * BAD_REQUEST (400) status and the exception message as the response body.
     * </p>
     *
     * @param ex the runtime exception that was thrown
     * @return a ResponseEntity containing the exception message and a BAD_REQUEST status
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles general exceptions that occur in the application.
     * <p>
     * This method catches any exceptions that are not specifically handled elsewhere and returns a response
     * with an INTERNAL_SERVER_ERROR (500) status and the exception message as the response body.
     * </p>
     *
     * @param ex the exception that was thrown
     * @return a ResponseEntity containing the exception message and an INTERNAL_SERVER_ERROR status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handle resource not found exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode());
        errorResponse.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handle invalid input exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidInputException(IllegalArgumentException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
