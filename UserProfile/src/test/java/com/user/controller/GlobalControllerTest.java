package com.user.controller;

import com.user.service.GlobalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GlobalControllerTest {

    @Mock
    private GlobalService globalService;

    @InjectMocks
    private GlobalController globalController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getErrorCodeDefinition_ShouldReturnErrorDefinitions_WhenValidInput() {
        // Arrange
        String lang = "en";
        String screen = "login";
        List<String> errorCodes = Arrays.asList("ERR001", "ERR002");
        List<Map<String, String>> expectedResponse = List.of(
                Map.of("code", "ERR001", "message", "Invalid credentials"),
                Map.of("code", "ERR002", "message", "Account locked")
        );

        when(globalService.getErrorCodeDefinition(lang, screen, errorCodes))
                .thenReturn(ResponseEntity.ok(expectedResponse));

        // Act
        ResponseEntity<List<Map<String, String>>> response = 
                globalController.getErrorCodeDefinition(lang, screen, errorCodes);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResponse, response.getBody());
        verify(globalService, times(1)).getErrorCodeDefinition(lang, screen, errorCodes);
    }

    @Test
    void getErrorCodeDefinition_ShouldLogInputParameters() {
        // Arrange
        String lang = "fr";
        String screen = "dashboard";
        List<String> errorCodes = List.of("ERR100");

        // Act
        globalController.getErrorCodeDefinition(lang, screen, errorCodes);

        // Verify logging happened (can't directly assert logs without a logger mock)
        verify(globalService, times(1)).getErrorCodeDefinition(lang, screen, errorCodes);
    }

    @Test
    void getErrorCodeDefinition_ShouldHandleEmptyErrorCodesList() {
        // Arrange
        String lang = "es";
        String screen = "profile";
        List<String> emptyErrorCodes = List.of();
        List<Map<String, String>> emptyResponse = List.of();

        when(globalService.getErrorCodeDefinition(lang, screen, emptyErrorCodes))
                .thenReturn(ResponseEntity.ok(emptyResponse));

        // Act
        ResponseEntity<List<Map<String, String>>> response = 
                globalController.getErrorCodeDefinition(lang, screen, emptyErrorCodes);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getErrorCodeDefinition_ShouldPassThroughServiceResponse() {
        // Arrange - simulate a service returning 404
        String lang = "de";
        String screen = "settings";
        List<String> errorCodes = List.of("ERR404");

        when(globalService.getErrorCodeDefinition(lang, screen, errorCodes))
                .thenReturn(ResponseEntity.notFound().build());

        // Act
        ResponseEntity<List<Map<String, String>>> response = 
                globalController.getErrorCodeDefinition(lang, screen, errorCodes);

        // Assert
        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
    }
}