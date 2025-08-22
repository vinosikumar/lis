package com.user.controller;

import com.user.service.DocumentGenerationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class GenerateDocumentControllerTest {

    @Mock
    private DocumentGenerationService generateDocumentService;

    @InjectMocks
    private GenerateDocumentController generateDocumentController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void generateDocument_ShouldReturnUrl_WhenAllRequiredParamsArePresent() throws Exception {
        // Arrange
        Map<String, Object> additionalParams = new HashMap<>();
        additionalParams.put("key", "value");

        when(generateDocumentService.generateDocument(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), any(),
                anyString(), anyInt(), anyMap()))
                .thenReturn("http://example.com/document.pdf");

        // Act
        ResponseEntity<String> response = generateDocumentController.generateDocument(
                "WS123", "FAC001", "MOD001", "REP001", "user1",
                "SEC001", "SP123", "EN", "PRINTER", new Object[]{},
                "session123", 1, additionalParams);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("http://example.com/document.pdf", response.getBody());
    }

    @Test
    void generateDocument_ShouldThrowException_WhenRequiredParamIsMissing() {
        // Arrange
        Map<String, Object> additionalParams = new HashMap<>();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            generateDocumentController.generateDocument(
                    "WS123", null, "MOD001", "REP001", "user1",
                    "SEC001", "SP123", "EN", "PRINTER", new Object[]{},
                    "session123", 1, additionalParams);
        });
    }

    @Test
    void generateDocument_ShouldThrowException_WhenRequiredParamIsEmpty() {
        // Arrange
        Map<String, Object> additionalParams = new HashMap<>();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            generateDocumentController.generateDocument(
                    "WS123", "FAC001", "", "REP001", "user1",
                    "SEC001", "SP123", "EN", "PRINTER", new Object[]{},
                    "session123", 1, additionalParams);
        });
    }

    @Test
    void isNullOrEmpty_ShouldReturnTrue_ForNullValue() {
        assertTrue(generateDocumentController.isNullOrEmpty(null));
    }

    @Test
    void isNullOrEmpty_ShouldReturnTrue_ForEmptyString() {
        assertTrue(generateDocumentController.isNullOrEmpty(""));
    }

    @Test
    void isNullOrEmpty_ShouldReturnTrue_ForWhitespaceString() {
        assertTrue(generateDocumentController.isNullOrEmpty("   "));
    }

    @Test
    void isNullOrEmpty_ShouldReturnFalse_ForValidString() {
        assertFalse(generateDocumentController.isNullOrEmpty("valid"));
    }

    @Test
    void generateDocument_ShouldThrowException_WhenRequiredParamsAreMissingOrEmpty() {
        Map<String, Object> additionalParams = new HashMap<>();

        List<Arguments> testCases = Arrays.asList(
                Arguments.of(null, "MOD001", "REP001", "user1", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", null, "REP001", "user1", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", null, "user1", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", null, "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", null, "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "SEC001", null, "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "SEC001", "SP123", null, "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "SEC001", "SP123", "EN", null),
                Arguments.of("", "MOD001", "REP001", "user1", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "", "REP001", "user1", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "", "user1", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "", "SEC001", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "", "SP123", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "SEC001", "", "EN", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "SEC001", "SP123", "", "PRINTER"),
                Arguments.of("FAC001", "MOD001", "REP001", "user1", "SEC001", "SP123", "EN", "")
        );

        testCases.forEach(testCase -> {
            assertThrows(IllegalArgumentException.class, () -> {
                generateDocumentController.generateDocument(
                        "WS123", // wsNo (optional)
                        (String) testCase.get()[0], // facilityId
                        (String) testCase.get()[1], // moduleId
                        (String) testCase.get()[2], // reportId
                        (String) testCase.get()[3], // userName
                        (String) testCase.get()[4], // sectionCode
                        (String) testCase.get()[5], // specimenNumber
                        (String) testCase.get()[6], // languageId
                        (String) testCase.get()[7], // destinationType
                        new Object[]{}, // locationArray (optional)
                        "session123", // sessionId (optional)
                        1, // lNoOfCopies (optional)
                        additionalParams
                );
            });
        });
    }
}