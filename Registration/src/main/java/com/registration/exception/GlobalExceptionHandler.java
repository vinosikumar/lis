package com.registration.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler for handling exceptions across all controllers.
 * <p>
 * This class is used to catch and handle exceptions thrown by the controllers
 * in the OrderHistory service. It provides a centralized way of managing error
 * responses in the application, ensuring consistent error handling across the
 * system.
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles RuntimeExceptions thrown within the application.
     * <p>
     * This method catches all unchecked exceptions of type {@link RuntimeException}
     * and returns a response with a 400 BAD REQUEST status.
     * </p>
     *
     * @param ex the RuntimeException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status
     * .
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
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
     * Handles ResourceNotFoundException.
     *
     * @param ex the ResourceNotFoundException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode());
        errorResponse.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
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
     * Handles BusinessException.
     *
     * @param ex the BusinessException to be handled.
     * @return a {@link ResponseEntity} containing the error message and HTTP status.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> handleBusinessException(BusinessException ex) {
        Map<String, String> errorResponse = new LinkedHashMap<>();
        errorResponse.put("errorCode", ex.getErrorCode());
        errorResponse.put("message", ex.getExceptionMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }


    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<String> handleDateTimeParseException(DateTimeParseException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
}