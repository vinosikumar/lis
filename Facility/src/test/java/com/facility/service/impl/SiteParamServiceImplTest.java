package com.facility.service.impl;

import com.facility.dto.SiteParamDTO;
import com.facility.model.SiteParam;
import com.facility.repository.SiteParamRepository;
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
class SiteParamServiceImplTest {

    @Mock
    private SiteParamRepository siteParamRepository;

    @InjectMocks
    private SiteParamServiceImpl siteParamService;

    private static final String SITE_ID = "SITE001";
    private SiteParam siteParam;
    private SiteParamDTO siteParamDTO;

    @BeforeEach
    void setUp() {
        // Initialize test data
        siteParam = new SiteParam();
        siteParam.setSiteId(SITE_ID);
        siteParam.setSiteName("Test Site");

        siteParamDTO = new SiteParamDTO();
        siteParamDTO.setSiteId(SITE_ID);
        siteParamDTO.setSiteName("Test Site");
    }

    @Test
    void createSiteParam_ShouldReturnCreatedSiteParam() {
        // Arrange
        when(siteParamRepository.save(any(SiteParam.class))).thenReturn(siteParam);

        // Act
        SiteParamDTO result = siteParamService.createSiteParam(siteParamDTO);

        // Assert
        assertNotNull(result);
        assertEquals(SITE_ID, result.getSiteId());
        assertEquals("Test Site", result.getSiteName());
        verify(siteParamRepository, times(1)).save(any(SiteParam.class));
    }

    @Test
    void updateSiteParam_WhenSiteExists_ShouldReturnUpdatedSiteParam() {
        // Arrange
        when(siteParamRepository.findBySiteId(SITE_ID)).thenReturn(Optional.of(siteParam));
        when(siteParamRepository.save(any(SiteParam.class))).thenReturn(siteParam);

        siteParamDTO.setSiteName("Updated Site Name");

        // Act
        SiteParamDTO result = siteParamService.updateSiteParam(siteParamDTO);

        // Assert
        assertNotNull(result);
        assertEquals(SITE_ID, result.getSiteId());
        assertEquals("Updated Site Name", result.getSiteName());
        verify(siteParamRepository, times(1)).findBySiteId(SITE_ID);
        verify(siteParamRepository, times(1)).save(any(SiteParam.class));
    }

    @Test
    void updateSiteParam_WhenSiteDoesNotExist_ShouldThrowException() {
        // Arrange
        when(siteParamRepository.findBySiteId(SITE_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            siteParamService.updateSiteParam(siteParamDTO));
        verify(siteParamRepository, times(1)).findBySiteId(SITE_ID);
        verify(siteParamRepository, never()).save(any(SiteParam.class));
    }

    @Test
    void updateSiteParam_WithNullSiteId_ShouldThrowException() {
        // Arrange
        siteParamDTO.setSiteId(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            siteParamService.updateSiteParam(siteParamDTO));
        verify(siteParamRepository, never()).findBySiteId(anyString());
        verify(siteParamRepository, never()).save(any(SiteParam.class));
    }

    @Test
    void deleteSiteParam_ShouldDeleteSuccessfully() {
        // Arrange
        doNothing().when(siteParamRepository).deleteById(SITE_ID);

        // Act
        siteParamService.deleteSiteParam(SITE_ID);

        // Assert
        verify(siteParamRepository, times(1)).deleteById(SITE_ID);
    }

    @Test
    void deleteSiteParam_WithNullSiteId_ShouldThrowException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            siteParamService.deleteSiteParam(null));
        verify(siteParamRepository, never()).deleteById(anyString());
    }

    @Test
    void getSiteParamById_WhenSiteExists_ShouldReturnSiteParam() {
        // Arrange
        when(siteParamRepository.findBySiteId(SITE_ID)).thenReturn(Optional.of(siteParam));

        // Act
        SiteParamDTO result = siteParamService.getSiteParamById(SITE_ID);

        // Assert
        assertNotNull(result);
        assertEquals(SITE_ID, result.getSiteId());
        assertEquals("Test Site", result.getSiteName());
        verify(siteParamRepository, times(1)).findBySiteId(SITE_ID);
    }

    @Test
    void getSiteParamById_WhenSiteDoesNotExist_ShouldThrowException() {
        // Arrange
        when(siteParamRepository.findBySiteId(SITE_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            siteParamService.getSiteParamById(SITE_ID));
        verify(siteParamRepository, times(1)).findBySiteId(SITE_ID);
    }

    @Test
    void getAllSiteParams_ShouldReturnListOfSiteParams() {
        // Arrange
        List<SiteParam> siteParams = Arrays.asList(siteParam);
        when(siteParamRepository.findAll()).thenReturn(siteParams);

        // Act
        List<SiteParamDTO> result = siteParamService.getAllSiteParams();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(SITE_ID, result.get(0).getSiteId());
        verify(siteParamRepository, times(1)).findAll();
    }

    @Test
    void getNewAgeSexRangeFun_ShouldReturnInteger() {
        // Arrange
        Integer expectedValue = 10;
        when(siteParamRepository.getNewAgeSexRangeFun()).thenReturn(expectedValue);

        // Act
        Integer result = siteParamService.getNewAgeSexRangeFun();

        // Assert
        assertEquals(expectedValue, result);
        verify(siteParamRepository, times(1)).getNewAgeSexRangeFun();
    }

    @Test
    void getCriticalValueCheck_ShouldReturnString() {
        // Arrange
        String expectedValue = "CRITICAL";
        when(siteParamRepository.getCriticalValueCheck()).thenReturn(expectedValue);

        // Act
        String result = siteParamService.getCriticalValueCheck();

        // Assert
        assertEquals(expectedValue, result);
        verify(siteParamRepository, times(1)).getCriticalValueCheck();
    }
} 