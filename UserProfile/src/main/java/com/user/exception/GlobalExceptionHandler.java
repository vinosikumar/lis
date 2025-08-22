package com.user.exception;

import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for managing application-specific exceptions.
 * <p>
 * This class provides centralized exception handling across the application,
 * ensuring consistent error responses for different types of exceptions.
 * </p>
 */
@Slf4j

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles database-related exceptions.
     *
     * @param ex the DataAccessException
     * @return a response entity with a proper error message and status code
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<String> handleDataAccessException(DataAccessException ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Database error occurred. Please contact support.");
    }

    /**
     * Handles InvalidInputException for invalid or null inputs.
     *
     * @param ex the InvalidInputException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<String> handleInvalidInputException(InvalidInputException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }


    /**
     * Handles RuntimeExceptions thrown within the application.
     * <p>
     * This method catches all unchecked exceptions of type {@link RuntimeException}
     * and returns a response with a 400 BAD REQUEST status.
     * </p>
     *
     * @param ex the RuntimeException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }


    /**
     * Handles ResourceNotFoundException.
     *
     * @param ex the ResourceNotFoundException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }



    /**
     * Handles IllegalStateException for conflicts.
     *
     * @param ex the IllegalStateException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalStateException(IllegalStateException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT);
    }

    /**
     * Handles PropertyCopyException.
     *
     * @param ex the PropertyCopyException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(PropertyCopyException.class)
    public ResponseEntity<String> handlePropertyCopyException(PropertyCopyException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles general Exceptions thrown within the application.
     * <p>
     * This method catches all exceptions of type {@link Exception}
     * and returns a response with a 500 INTERNAL SERVER ERROR status.
     * </p>
     *
     * @param ex the Exception to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * <p>
     * This method catches exception of type {@link InterruptedException}
     * and returns a response with a 500 INTERNAL SERVER ERROR status.
     * </p>
     * @param ex
     * @return
     */
    public ResponseEntity<String> handleInterruptedException(InterruptedException ex) {
        // Preserve the interrupted state
        Thread.currentThread().interrupt();
        log.error("Operation was interrupted: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("The request was interrupted. Please try again later.");
    }

    /**
     * Handles VersionNotFoundException and returns a meaningful response.
     *
     * @param ex the VersionNotFoundException thrown when the version is not found.
     * @return a ResponseEntity containing the exception message and a 404 NOT FOUND status.
     */
    @ExceptionHandler(VersionNotFoundException.class)
    public ResponseEntity<String> handleVersionNotFoundException(VersionNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ErrorCodeException.class)
    public ResponseEntity<Map<String, String>> handleErrorCodeException(ErrorCodeException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode());
        errorResponse.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> handleBusinessException(BusinessException ex) {
        log.error("Resource not found error: {}", ex.getMessage());
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode().toString());
        errorResponse.put("message", ex.getExceptionMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
}
