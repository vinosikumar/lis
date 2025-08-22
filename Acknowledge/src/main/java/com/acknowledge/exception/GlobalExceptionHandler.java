package com.acknowledge.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for handling exceptions across all controllers.
 * <p>
 * This class is used to catch and handle exceptions thrown by the controllers
 * in the Acknowledge service. It provides a centralized way of managing error
 * responses in the application, ensuring consistent error handling across the
 * system.
 * </p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Handle exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity <Map<String, String>> handleBusinessException(BusinessException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("code", ex.getErrorCode());
        errorResponse.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handle cannot acquire lock exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(CannotAcquireLockException.class)
    public ResponseEntity<String> handleCannotAcquireLockException(CannotAcquireLockException ex) {
        log.error("Table lock error: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Table is locked. Please try again later.");
    }
    /**
     * Handle illegal argument exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("IllegalArgumentException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Argument: " + ex.getMessage());
    }

    /**
     * Handles RuntimeException by returning a 500 (Internal Server Error) response.
     * <p>
     * This method will be invoked whenever an unhandled exception of type {@link RuntimeException}
     * is thrown by any controller in the application. It responds with a 500 Internal Server
     * Error HTTP status code and provides the exception's message in the response body.
     * </p>
     *
     * @param ex The RuntimeException that was thrown.
     * @return A ResponseEntity containing the exception's message.
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        log.error("Internal Server Error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error: " + ex.getMessage());
    }

    /**
     * Handle interrupted exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(InterruptedException.class)
    public ResponseEntity<String> handleInterruptedException(InterruptedException ex) {
        Thread.currentThread().interrupt();
        return new ResponseEntity<>("Interrupted Exception: " + ex.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * Handle io exception response entity.
     *
     * @param ex the ex
     * @return the response entity
     */
    @ExceptionHandler(IOException.class)
    public ResponseEntity<String> handleIOException(IOException ex) {
        return new ResponseEntity<>("I/O Exception: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles general Exception by returning a 500 (Internal Server Error) response.
     * <p>
     * This method will be invoked whenever an unhandled exception of type {@link Exception}
     * is thrown by any controller in the application. It responds with a 500 Internal Server
     * Error HTTP status code and provides the exception's message in the response body.
     * </p>
     *
     * @param ex The exception that was thrown.
     * @return A ResponseEntity containing the exception's message.
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<String> handleException(Exception ex) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }

    @ExceptionHandler(SpecimenNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Map<String, String>> handleSpecimenNotFoundException(SpecimenNotFoundException ex) {
        log.warn("SpecimenNotFoundException: {}", ex.getMessage(), ex);
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode().toString());
        errorResponse.put("message", ex.getExceptionMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(InvalidSpecimenException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<Map<String, String>> handleInvalidSpecimenException(InvalidSpecimenException ex) {
        log.warn("InvalidSpecimenException: {}", ex.getExceptionMessage(), ex);
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode().toString());
        errorResponse.put("message", ex.getExceptionMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> handleDataAccessException(DataAccessException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()));
        errorResponse.put("message", "Database access error. Please try again" + ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<String> handleSQLException(SQLException ex) {
        log.error("Database error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database Error: " + ex.getMessage());
    }

}