package com.facility.service.impl;

import com.facility.dto.SiteLangDetailsDTO;
import com.facility.enums.NdLocAccessType;
import com.facility.exception.ResourceNotFoundException;
import com.facility.repository.FacilityRepository;
import com.facility.repository.RlSitesLangVwRepository;
import com.facility.repository.RlUserDeptSiteRepository;
import com.facility.repository.SmFacilityParamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacilityServiceImplTest {

    @Mock
    private FacilityRepository facilityRepository;

    @Mock
    private RlSitesLangVwRepository rlSitesLangVwRepository;

    @Mock
    private RlUserDeptSiteRepository rlUserDeptSiteRepository;

    @Mock
    private SmFacilityParamRepository smFacilityParamRepository;

    @InjectMocks
    private FacilityServiceImpl facilityService;

    private static final String FACILITY_ID = "FAC001";
    private static final String SITE_CODE = "SITE001";
    private static final String LANGUAGE_ID = "LANG001";
    private static final String SECTION_CODE = "SEC001";
    private static final String USER_ID = "USER001";
    private static final String RESP_ID = "RESP001";

    @BeforeEach
    void setUp() {
        // Common setup if needed
    }

    @Test
    void getFacilityIds_ShouldReturnListOfFacilityIds() {
        // Arrange
        List<String> expectedFacilityIds = Arrays.asList("FAC001", "FAC002");
        when(facilityRepository.findFacilityIdsByUserIdAndResponsibility(RESP_ID, USER_ID))
            .thenReturn(expectedFacilityIds);

        // Act
        List<String> actualFacilityIds = facilityService.getFacilityIds(RESP_ID, USER_ID);

        // Assert
        assertNotNull(actualFacilityIds);
        assertEquals(expectedFacilityIds, actualFacilityIds);
        verify(facilityRepository, times(1)).findFacilityIdsByUserIdAndResponsibility(RESP_ID, USER_ID);
    }

    @Test
    void getPerformSiteDescription_WithASAccessType_ShouldReturnDescriptionAndStatus() {
        // Arrange
        SiteLangDetailsDTO siteLangDetails = new SiteLangDetailsDTO();
        siteLangDetails.setLongDesc("Test Description");
        siteLangDetails.setStatus("ACTIVE");

        SiteLangDetailsDTO descriptionAndStatus = new SiteLangDetailsDTO();
        descriptionAndStatus.setLongDesc("Updated Description");
        descriptionAndStatus.setStatus("INACTIVE");

        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
            .thenReturn(siteLangDetails);
        when(rlUserDeptSiteRepository.findDescriptionAndStatus(FACILITY_ID, SECTION_CODE, SITE_CODE, LANGUAGE_ID, USER_ID))
            .thenReturn(descriptionAndStatus);

        // Act
        Map<String, Object> result = facilityService.getPerformSiteDescription(
            FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, NdLocAccessType.AS.getValue(), USER_ID);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Description", result.get("performSiteDescription"));
        assertEquals("INACTIVE", result.get("vStat"));
        verify(rlSitesLangVwRepository).findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
        verify(rlUserDeptSiteRepository).findDescriptionAndStatus(FACILITY_ID, SECTION_CODE, SITE_CODE, LANGUAGE_ID, USER_ID);
    }

    @Test
    void getPerformSiteDescription_WithNonASAccessType_ShouldReturnOriginalDescriptionAndStatus() {
        // Arrange
        SiteLangDetailsDTO siteLangDetails = new SiteLangDetailsDTO();
        siteLangDetails.setLongDesc("Test Description");
        siteLangDetails.setStatus("ACTIVE");

        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
            .thenReturn(siteLangDetails);

        // Act
        Map<String, Object> result = facilityService.getPerformSiteDescription(
            FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, "OTHER", USER_ID);

        // Assert
        assertNotNull(result);
        assertEquals("Test Description", result.get("performSiteDescription"));
        assertEquals("ACTIVE", result.get("vStat"));
        verify(rlSitesLangVwRepository).findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
        verify(rlUserDeptSiteRepository, never()).findDescriptionAndStatus(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void getPerformSiteDescription_WhenSiteLangDetailsNotFound_ShouldThrowException() {
        // Arrange
        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
            .thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
            facilityService.getPerformSiteDescription(
                FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, NdLocAccessType.AS.getValue(), USER_ID));
    }

    @Test
    void getFacilityNameByFacilityId_ShouldReturnFacilityName() {
        // Arrange
        String expectedFacilityName = "Test Facility";
        when(smFacilityParamRepository.getFacilityNameByFacilityId(FACILITY_ID))
            .thenReturn(expectedFacilityName);

        // Act
        String actualFacilityName = facilityService.getFacilityNameByFacilityId(FACILITY_ID);

        // Assert
        assertEquals(expectedFacilityName, actualFacilityName);
        verify(smFacilityParamRepository).getFacilityNameByFacilityId(FACILITY_ID);
    }

    @Test
    void getFacilityNameByFacilityId_WhenFacilityNotFound_ShouldThrowException() {
        // Arrange
        when(smFacilityParamRepository.getFacilityNameByFacilityId(FACILITY_ID))
            .thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
            facilityService.getFacilityNameByFacilityId(FACILITY_ID));
    }

    @Test
    void getSiteLangDetails_ShouldReturnLongDescription() {
        // Arrange
        Map<String, Object> siteLangDetailMap = Map.of("longDesc", "Test Description");
        when(rlSitesLangVwRepository.findSiteDescription(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
            .thenReturn(siteLangDetailMap);

        // Act
        String result = facilityService.getSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);

        // Assert
        assertEquals("Test Description", result);
        verify(rlSitesLangVwRepository).findSiteDescription(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
    }

    @Test
    void getSiteLangDetails_WhenNoDetailsFound_ShouldReturnNull() {
        // Arrange
        when(rlSitesLangVwRepository.findSiteDescription(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
            .thenReturn(null);

        // Act
        String result = facilityService.getSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);

        // Assert
        assertNull(result);
        verify(rlSitesLangVwRepository).findSiteDescription(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
    }

    @Test
    void getPerformSiteDescription_WithSSAccessType_ShouldReturnDescriptionAndStatus() {
        // Arrange
        SiteLangDetailsDTO siteLangDetails = new SiteLangDetailsDTO();
        siteLangDetails.setLongDesc("Test Description");
        siteLangDetails.setStatus("ACTIVE");

        SiteLangDetailsDTO descriptionAndStatus = new SiteLangDetailsDTO();
        descriptionAndStatus.setLongDesc("Updated Description SS");
        descriptionAndStatus.setStatus("INACTIVE");

        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
                .thenReturn(siteLangDetails);
        when(rlUserDeptSiteRepository.findDescriptionAndStatus(FACILITY_ID, SECTION_CODE, SITE_CODE, LANGUAGE_ID, USER_ID))
                .thenReturn(descriptionAndStatus);

        // Act
        Map<String, Object> result = facilityService.getPerformSiteDescription(
                FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, NdLocAccessType.SS.getValue(), USER_ID);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Description SS", result.get("performSiteDescription"));
        assertEquals("INACTIVE", result.get("vStat"));
        verify(rlSitesLangVwRepository).findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
        verify(rlUserDeptSiteRepository).findDescriptionAndStatus(FACILITY_ID, SECTION_CODE, SITE_CODE, LANGUAGE_ID, USER_ID);
    }


    @Test
    void getPerformSiteDescription_WithEmptyAccessType_ShouldReturnOriginalDescriptionAndStatus() {
        // Arrange
        SiteLangDetailsDTO siteLangDetails = new SiteLangDetailsDTO();
        siteLangDetails.setLongDesc("Test Description");
        siteLangDetails.setStatus("ACTIVE");

        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
                .thenReturn(siteLangDetails);

        // Act
        Map<String, Object> result = facilityService.getPerformSiteDescription(
                FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, "", USER_ID);

        // Assert
        assertNotNull(result);
        assertEquals("Test Description", result.get("performSiteDescription"));
        assertEquals("ACTIVE", result.get("vStat"));
        verify(rlSitesLangVwRepository).findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
        verify(rlUserDeptSiteRepository, never()).findDescriptionAndStatus(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void getPerformSiteDescription_WhenDescriptionAndStatusNotFound_ShouldThrowException() {
        // Arrange
        SiteLangDetailsDTO siteLangDetails = new SiteLangDetailsDTO();
        siteLangDetails.setLongDesc("Test Description");
        siteLangDetails.setStatus("ACTIVE");

        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
                .thenReturn(siteLangDetails);
        when(rlUserDeptSiteRepository.findDescriptionAndStatus(FACILITY_ID, SECTION_CODE, SITE_CODE, LANGUAGE_ID, USER_ID))
                .thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                facilityService.getPerformSiteDescription(
                        FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, NdLocAccessType.AS.getValue(), USER_ID));
    }

    @Test
    void getPerformSiteDescription_WithLowerCaseAccessType_ShouldReturnOriginalDescriptionAndStatus() {
        // Arrange
        SiteLangDetailsDTO siteLangDetails = new SiteLangDetailsDTO();
        siteLangDetails.setLongDesc("Test Description");
        siteLangDetails.setStatus("ACTIVE");

        when(rlSitesLangVwRepository.findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID))
                .thenReturn(siteLangDetails);

        // Act
        Map<String, Object> result = facilityService.getPerformSiteDescription(
                FACILITY_ID, LANGUAGE_ID, SECTION_CODE, SITE_CODE, "as", USER_ID);

        // Assert
        // Because "as" != "AS" (case-sensitive), it should not enter the if block
        assertNotNull(result);
        assertEquals("Test Description", result.get("performSiteDescription"));
        assertEquals("ACTIVE", result.get("vStat"));
        verify(rlSitesLangVwRepository).findSiteLangDetails(FACILITY_ID, SITE_CODE, LANGUAGE_ID);
        verify(rlUserDeptSiteRepository, never()).findDescriptionAndStatus(anyString(), anyString(), anyString(), anyString(), anyString());
    }

} 