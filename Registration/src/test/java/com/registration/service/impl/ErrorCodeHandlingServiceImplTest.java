package com.registration.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.registration.exception.BusinessException;
import com.registration.model.RLParam;
import com.registration.repository.RLParamRepository;
import com.registration.repository.SmMessageViewRepository;

@ExtendWith(MockitoExtension.class)
class ErrorCodeHandlingServiceImplTest {

    @Mock
    private RLParamRepository rlParamRepository;

    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @InjectMocks
    private ErrorCodeHandlingServiceImpl errorCodeHandlingService;

    private static final String LANG_ID = "en";
    private static final String PATIENT_ID = "12345";
    private static final String EPISODE_TYPE_R = "R";
    private static final String EPISODE_TYPE_OTHER = "O";
    private static final String ERROR_MESSAGE = "Test Error Message";

    @Test
    void handleErrorCodeRL3209_WhenPatientIdLengthExceedsConfig_AndEpisodeTypeR_ThrowsException() {
        // Arrange
        RLParam rlParam = mock(RLParam.class);
        when(rlParam.getPatientIdLength()).thenReturn(3);
        when(rlParamRepository.getAllRLParam()).thenReturn(rlParam);
        when(smMessageViewRepository.getErrorMessage("RL3209", LANG_ID)).thenReturn(ERROR_MESSAGE);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
                errorCodeHandlingService.handleErrorCodeRL3209(PATIENT_ID, EPISODE_TYPE_R, LANG_ID)
        );
        verify(smMessageViewRepository).getErrorMessage("RL3209", LANG_ID);
        assertEquals("RL3209", exception.getErrorCode());
        assertEquals("RL3209- " + ERROR_MESSAGE, exception.getExceptionMessage());
    }

    @Test
    void handleErrorCodeRL3209_WhenPatientIdLengthWithinConfig_DoesNotThrowException() {
        // Arrange
        RLParam rlParam = mock(RLParam.class);
        when(rlParam.getPatientIdLength()).thenReturn(10);
        when(rlParamRepository.getAllRLParam()).thenReturn(rlParam);

        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL3209(PATIENT_ID, EPISODE_TYPE_R, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }

    @Test
    void handleErrorCodeRL3209_WhenEpisodeTypeNotR_DoesNotThrowException() {
        // Arrange
        RLParam rlParam = mock(RLParam.class);
        when(rlParam.getPatientIdLength()).thenReturn(3);
        when(rlParamRepository.getAllRLParam()).thenReturn(rlParam);

        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL3209(PATIENT_ID, EPISODE_TYPE_OTHER, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }

    @Test
    void handleErrorCodeRL3209_WhenPatientIdNull_DoesNotThrowException() {
        // Arrange
        RLParam rlParam = mock(RLParam.class);
        when(rlParam.getPatientIdLength()).thenReturn(3);
        when(rlParamRepository.getAllRLParam()).thenReturn(rlParam);

        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL3209(null, EPISODE_TYPE_R, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }

    @Test
    void handleErrorCodeRL7087_WhenOrderIdNullAndPerformSiteCodeNotNullAndEpisodeTypeR_ThrowsException() {
        // Arrange
        when(smMessageViewRepository.getErrorMessage("RL7087", LANG_ID)).thenReturn(ERROR_MESSAGE);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
                errorCodeHandlingService.handleErrorCodeRL7087(null, "SITE1", EPISODE_TYPE_R, LANG_ID)
        );
        verify(smMessageViewRepository).getErrorMessage("RL7087", LANG_ID);
        assertEquals("RL7087", exception.getErrorCode());
        assertEquals("RL7087- " + ERROR_MESSAGE, exception.getExceptionMessage());
    }

    @Test
    void handleErrorCodeRL7087_WhenOrderIdNotNull_DoesNotThrowException() {
        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL7087("ORDER1", "SITE1", EPISODE_TYPE_R, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }

    @Test
    void handleErrorCodeRL7087_WhenPerformSiteCodeNull_DoesNotThrowException() {
        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL7087(null, null, EPISODE_TYPE_R, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }

    @Test
    void handleErrorCodeRL7087_WhenEpisodeTypeNotR_DoesNotThrowException() {
        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL7087(null, "SITE1", EPISODE_TYPE_OTHER, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }

    @Test
    void handleErrorCodeRL7690_WhenEncounterIdNull_ThrowsException() {
        // Arrange
        when(rlParamRepository.findEncounterId(PATIENT_ID)).thenReturn(null);
        when(smMessageViewRepository.getErrorMessage("RL7690", LANG_ID)).thenReturn(ERROR_MESSAGE);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
                errorCodeHandlingService.handleErrorCodeRL7690(PATIENT_ID, LANG_ID)
        );
        verify(smMessageViewRepository).getErrorMessage("RL7690", LANG_ID);
        assertEquals("RL7690", exception.getErrorCode());
        assertEquals("RL7690- " + ERROR_MESSAGE, exception.getExceptionMessage());
    }

    @Test
    void handleErrorCodeRL7690_WhenEncounterIdExists_DoesNotThrowException() {
        // Arrange
        when(rlParamRepository.findEncounterId(PATIENT_ID)).thenReturn("ENC123");

        // Act & Assert
        assertDoesNotThrow(() ->
                errorCodeHandlingService.handleErrorCodeRL7690(PATIENT_ID, LANG_ID)
        );
        verify(smMessageViewRepository, never()).getErrorMessage(anyString(), anyString());
    }
} 