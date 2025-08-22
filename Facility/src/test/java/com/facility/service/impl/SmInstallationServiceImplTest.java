package com.facility.service.impl;

import com.facility.dto.SmInstallationDTO;
import com.facility.model.SmInstallation;
import com.facility.repository.SmInstallationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmInstallationServiceImplTest {

    @Mock
    private SmInstallationRepository smInstallationRepository;

    @InjectMocks
    private SmInstallationServiceImpl smInstallationService;

    private static final String PRODUCT_ID = "PROD001";
    private SmInstallation smInstallation;
    private SmInstallationDTO smInstallationDTO;

    @BeforeEach
    void setUp() {
        // Initialize test data
        smInstallation = new SmInstallation();
        smInstallation.setProductId(PRODUCT_ID);
        smInstallation.setProductName("Test Product");
        smInstallation.setVersionNo("1.0");

        smInstallationDTO = new SmInstallationDTO();
        smInstallationDTO.setProductId(PRODUCT_ID);
        smInstallationDTO.setProductName("Test Product");
        smInstallationDTO.setVersionNo("1.0");
    }

    @Test
    void createSmInstallation_ShouldReturnCreatedInstallation() {
        // Arrange
        when(smInstallationRepository.save(any(SmInstallation.class))).thenReturn(smInstallation);

        // Act
        SmInstallationDTO result = smInstallationService.createSmInstallation(smInstallationDTO);

        // Assert
        assertNotNull(result);
        assertEquals(PRODUCT_ID, result.getProductId());
        assertEquals("Test Product", result.getProductName());
        assertEquals("1.0", result.getVersionNo());
        verify(smInstallationRepository, times(1)).save(any(SmInstallation.class));
    }

    @Test
    void updateSmInstallation_WhenInstallationExists_ShouldReturnUpdatedInstallation() {
        // Arrange
        when(smInstallationRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.of(smInstallation));
        when(smInstallationRepository.save(any(SmInstallation.class))).thenReturn(smInstallation);

        smInstallationDTO.setProductName("Updated Product Name");

        // Act
        SmInstallationDTO result = smInstallationService.updateSmInstallation(smInstallationDTO);

        // Assert
        assertNotNull(result);
        assertEquals(PRODUCT_ID, result.getProductId());
        assertEquals("Updated Product Name", result.getProductName());
        verify(smInstallationRepository, times(1)).findByProductId(PRODUCT_ID);
        verify(smInstallationRepository, times(1)).save(any(SmInstallation.class));
    }

    @Test
    void updateSmInstallation_WhenInstallationDoesNotExist_ShouldThrowException() {
        // Arrange
        when(smInstallationRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            smInstallationService.updateSmInstallation(smInstallationDTO));
        assertEquals("SM Installation not found", exception.getMessage());
        verify(smInstallationRepository, times(1)).findByProductId(PRODUCT_ID);
        verify(smInstallationRepository, never()).save(any(SmInstallation.class));
    }

    @Test
    void deleteSmInstallation_ShouldDeleteSuccessfully() {
        // Arrange
        when(smInstallationRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.of(smInstallation));
        doNothing().when(smInstallationRepository).delete(any(SmInstallation.class));

        // Act
        smInstallationService.deleteSmInstallation(PRODUCT_ID);

        // Assert
        verify(smInstallationRepository, times(1)).findByProductId(PRODUCT_ID);
        verify(smInstallationRepository, times(1)).delete(any(SmInstallation.class));
    }

    @Test
    void deleteSmInstallation_WhenInstallationDoesNotExist_ShouldThrowException() {
        // Arrange
        when(smInstallationRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            smInstallationService.deleteSmInstallation(PRODUCT_ID));
        assertEquals("SM Installation not found", exception.getMessage());
        verify(smInstallationRepository, times(1)).findByProductId(PRODUCT_ID);
        verify(smInstallationRepository, never()).delete(any(SmInstallation.class));
    }

    @Test
    void getSmInstallationById_WhenInstallationExists_ShouldReturnInstallation() {
        // Arrange
        when(smInstallationRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.of(smInstallation));

        // Act
        SmInstallationDTO result = smInstallationService.getSmInstallationById(PRODUCT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(PRODUCT_ID, result.getProductId());
        assertEquals("Test Product", result.getProductName());
        assertEquals("1.0", result.getVersionNo());
        verify(smInstallationRepository, times(1)).findByProductId(PRODUCT_ID);
    }

    @Test
    void getSmInstallationById_WhenInstallationDoesNotExist_ShouldThrowException() {
        // Arrange
        when(smInstallationRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            smInstallationService.getSmInstallationById(PRODUCT_ID));
        assertEquals("SM Installation not found", exception.getMessage());
        verify(smInstallationRepository, times(1)).findByProductId(PRODUCT_ID);
    }

    @Test
    void getAllSmInstallations_ShouldReturnListOfInstallations() {
        // Arrange
        List<SmInstallation> installations = Arrays.asList(smInstallation);
        when(smInstallationRepository.findAll()).thenReturn(installations);

        // Act
        List<SmInstallationDTO> result = smInstallationService.getAllSmInstallations();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(PRODUCT_ID, result.get(0).getProductId());
        assertEquals("Test Product", result.get(0).getProductName());
        verify(smInstallationRepository, times(1)).findAll();
    }

    @Test
    void getAllSmInstallations_WhenNoInstallationsExist_ShouldReturnEmptyList() {
        // Arrange
        when(smInstallationRepository.findAll()).thenReturn(List.of());

        // Act
        List<SmInstallationDTO> result = smInstallationService.getAllSmInstallations();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(smInstallationRepository, times(1)).findAll();
    }
} 