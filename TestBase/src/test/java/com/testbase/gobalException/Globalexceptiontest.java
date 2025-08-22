package com.testbase.gobalException; // fixed typo from gobalException

import com.testbase.exception.BusinessException;
import com.testbase.exception.EntityNotFoundException;
import com.testbase.exception.GlobalExceptionHandler;
import com.testbase.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class Globalexceptiontest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid input");

        ResponseEntity<String> response = exceptionHandler.handleIllegalArgumentException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid input", response.getBody());
    }

    @Test
    void testHandleResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("404", "Resource not found");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleResourceNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("404", response.getBody().get("errorCode"));
        assertEquals("Resource not found", response.getBody().get("message"));
    }

    @Test
    void testHandleDataAccessException() {
        DataAccessException ex = mock(DataAccessException.class);

        ResponseEntity<String> response = exceptionHandler.handleDataAccessException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("A database error occurred. Please try again later.", response.getBody());
    }

    @Test
    void testHandleRuntimeException() {
        RuntimeException ex = new RuntimeException("Runtime error");

        ResponseEntity<String> response = exceptionHandler.handleRuntimeException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Runtime error"));
        assertTrue(response.getBody().startsWith("An unexpected error occurred: "));
    }

    @Test
    void testHandleException() {
        Exception ex = new Exception("General error");

        ResponseEntity<String> response = exceptionHandler.handleException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred. Please try again later.", response.getBody());
    }

    @Test
    void testHandleEntityNotFoundException() {
        EntityNotFoundException ex = new EntityNotFoundException("404", "Entity not found");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleEntityNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("404", response.getBody().get("errorCode"));
        assertEquals("Entity not found", response.getBody().get("message"));
    }
    @Test
    void handleIllegalArgumentException_ReturnsBadRequest() {
        String errorMessage = "Invalid parameter";
        IllegalArgumentException ex = new IllegalArgumentException(errorMessage);

        ResponseEntity<String> response = exceptionHandler.handleIllegalArgumentException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(errorMessage, response.getBody());
    }
    @Test
    void handleResourceNotFoundException_ReturnsNotFound() {
        ResourceNotFoundException ex = new ResourceNotFoundException("NOT_FOUND", "Resource not found");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleResourceNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("NOT_FOUND", response.getBody().get("errorCode"));
        assertEquals("Resource not found", response.getBody().get("message"));
    }

    @Test
    void handleDataAccessException_ReturnsInternalServerError() {
        DataAccessException ex = new DataAccessException("DB failure") {};

        ResponseEntity<String> response = exceptionHandler.handleDataAccessException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("A database error occurred. Please try again later.", response.getBody());
    }

    @Test
    void handleRuntimeException_ReturnsInternalServerError() {
        RuntimeException ex = new RuntimeException("Something went wrong");

        ResponseEntity<String> response = exceptionHandler.handleRuntimeException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred: Something went wrong", response.getBody());
    }

    @Test
    void handleException_ReturnsInternalServerError() {
        Exception ex = new Exception("Unhandled exception");

        ResponseEntity<String> response = exceptionHandler.handleException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected error occurred. Please try again later.", response.getBody());
    }

    @Test
    void handleEntityNotFoundException_ReturnsNotFound() {
        EntityNotFoundException ex = mock(EntityNotFoundException.class);
        when(ex.getErrorCode()).thenReturn("ENTITY_NOT_FOUND");
        when(ex.getMessage()).thenReturn("Entity not found");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleEntityNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("ENTITY_NOT_FOUND", response.getBody().get("errorCode"));
        assertEquals("Entity not found", response.getBody().get("message"));
    }

    @Test
    void handleBusinessException_ReturnsNotFound() {
        BusinessException ex = mock(BusinessException.class);
        when(ex.getErrorCode()).thenReturn("BUSINESS_ERROR");
        when(ex.getMessage()).thenReturn("Business logic failed");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleBusinessException(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("BUSINESS_ERROR", response.getBody().get("errorCode"));
        assertEquals("Business logic failed", response.getBody().get("message"));
    }

}
