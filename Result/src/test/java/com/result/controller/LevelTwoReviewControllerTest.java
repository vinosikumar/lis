package com.result.controller;

import com.result.dto.InvestigationResultDTO;
import com.result.dto.ValidationRequestDTO;
import com.result.service.LevelTwoReviewService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.text.ParseException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LevelTwoReviewControllerTest {

    @Mock
    private LevelTwoReviewService levelTwoReviewService;

    @InjectMocks
    private LevelTwoReviewController controller;

    @Test
    void testProcessComputeRequest() throws IOException, InterruptedException, ParseException {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO(); // add field mocks if needed
        InvestigationResultDTO result1 = new InvestigationResultDTO();
        InvestigationResultDTO result2 = new InvestigationResultDTO();
        List<InvestigationResultDTO> mockResultList = Arrays.asList(result1, result2);

        when(levelTwoReviewService.whenButtonPressed(requestDTO)).thenReturn(mockResultList);

        // Act
        List<InvestigationResultDTO> response = controller.processComputeRequest(requestDTO);

        // Assert
        assertEquals(2, response.size());
        verify(levelTwoReviewService, times(1)).whenButtonPressed(requestDTO);
    }

    @Test
    void testProcessComputeRequest_ReturnsEmptyList() throws IOException, InterruptedException, ParseException {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        when(levelTwoReviewService.whenButtonPressed(requestDTO)).thenReturn(List.of());

        // Act
        List<InvestigationResultDTO> response = controller.processComputeRequest(requestDTO);

        // Assert
        assertEquals(0, response.size());
        verify(levelTwoReviewService, times(1)).whenButtonPressed(requestDTO);
    }

    @Test
    void testProcessComputeRequest_ThrowsIOException() throws InterruptedException, ParseException, IOException {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();

        assertThrows(IOException.class, () -> {
            when(levelTwoReviewService.whenButtonPressed(requestDTO)).thenThrow(new IOException("IO failure"));
            controller.processComputeRequest(requestDTO);
        });

        verify(levelTwoReviewService, times(1)).whenButtonPressed(requestDTO);
    }


    @Test
    void testProcessComputeRequest_ThrowsParseException() throws IOException, InterruptedException, ParseException {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();

        assertThrows(ParseException.class, () -> {
            when(levelTwoReviewService.whenButtonPressed(requestDTO)).thenThrow(new ParseException("Parse error", 0));
            controller.processComputeRequest(requestDTO);
        });

        verify(levelTwoReviewService, times(1)).whenButtonPressed(requestDTO);
    }


    @Test
    void testProcessComputeRequest_ThrowsInterruptedException() throws IOException, ParseException, InterruptedException {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();

        assertThrows(InterruptedException.class, () -> {
            when(levelTwoReviewService.whenButtonPressed(requestDTO)).thenThrow(new InterruptedException("Thread interrupted"));
            controller.processComputeRequest(requestDTO);
        });

        verify(levelTwoReviewService, times(1)).whenButtonPressed(requestDTO);
    }

}
