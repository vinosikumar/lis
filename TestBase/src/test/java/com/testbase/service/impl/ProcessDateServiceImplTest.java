package com.testbase.service.impl;

import com.testbase.exception.BusinessException;
import com.testbase.repository.TestCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessDateServiceImplTest {

    @Mock
    private TestCodeRepository testCodeRepository;

    @InjectMocks
    private ProcessDateServiceImpl processDateService;

    private static final String TEST_CODE = "TEST001";
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    @BeforeEach
    void setUp() {
        // No setup needed for this test class
    }

    @Test
    void getProcessDateYn_WhenProcessDateYnIsY_ReturnsCurrentDate() {
        // Arrange
        when(testCodeRepository.findProcessDateYnByTestCode(TEST_CODE)).thenReturn("Y");
        String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));

        // Act
        String result = processDateService.getProcessDateYn(TEST_CODE);

        // Assert
        assertNotNull(result);
        assertEquals(expectedDate, result);
        verify(testCodeRepository, times(1)).findProcessDateYnByTestCode(TEST_CODE);
    }

    @Test
    void getProcessDateYn_WhenProcessDateYnIsYCaseInsensitive_ReturnsCurrentDate() {
        // Arrange
        when(testCodeRepository.findProcessDateYnByTestCode(TEST_CODE)).thenReturn("y");
        String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT));

        // Act
        String result = processDateService.getProcessDateYn(TEST_CODE);

        // Assert
        assertNotNull(result);
        assertEquals(expectedDate, result);
        verify(testCodeRepository, times(1)).findProcessDateYnByTestCode(TEST_CODE);
    }

    @Test
    void getProcessDateYn_WhenProcessDateYnIsN_ReturnsNull() {
        // Arrange
        when(testCodeRepository.findProcessDateYnByTestCode(TEST_CODE)).thenReturn("N");

        // Act
        String result = processDateService.getProcessDateYn(TEST_CODE);

        // Assert
        assertNull(result);
        verify(testCodeRepository, times(1)).findProcessDateYnByTestCode(TEST_CODE);
    }

    @Test
    void getProcessDateYn_WhenProcessDateYnIsNull_ReturnsNull() {
        // Arrange
        when(testCodeRepository.findProcessDateYnByTestCode(TEST_CODE)).thenReturn(null);

        // Act
        String result = processDateService.getProcessDateYn(TEST_CODE);

        // Assert
        assertNull(result);
        verify(testCodeRepository, times(1)).findProcessDateYnByTestCode(TEST_CODE);
    }

    @Test
    void getProcessDateYn_WhenProcessDateYnIsInvalid_ReturnsN() {
        // Arrange
        when(testCodeRepository.findProcessDateYnByTestCode(TEST_CODE)).thenReturn("INVALID");

        // Act
        String result = processDateService.getProcessDateYn(TEST_CODE);

        // Assert
        assertEquals("N", result);
        verify(testCodeRepository, times(1)).findProcessDateYnByTestCode(TEST_CODE);
    }

    @Test
    void getProcessDateYn_WhenRepositoryThrowsException_ThrowsBusinessException() {
        // Arrange
        when(testCodeRepository.findProcessDateYnByTestCode(TEST_CODE))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> processDateService.getProcessDateYn(TEST_CODE));

        assertEquals("FETCH_ERROR", exception.getErrorCode());
        assertEquals("Failed to fetch processDateYn for testCode: " + TEST_CODE,
                exception.getExceptionMessage());
        verify(testCodeRepository, times(1)).findProcessDateYnByTestCode(TEST_CODE);
    }

}