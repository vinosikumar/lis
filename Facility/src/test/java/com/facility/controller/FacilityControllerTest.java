package com.facility.controller;

import com.facility.exception.GlobalExceptionHandler;
import com.facility.exception.ResourceNotFoundException;
import com.facility.service.FacilityService;
import com.facility.service.RlParamForFacilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class FacilityControllerTest {

    @Mock
    private RlParamForFacilityService rlParamForFacilityService;

    @Mock
    private FacilityService facilityService;

    @InjectMocks
    private FacilityController facilityController;

    private MockMvc mockMvc;

    private static final String VALID_FACILITY_ID = "FAC001";
    private static final String VALID_LANGUAGE_ID = "LANG001";
    private static final String VALID_SECTION_CODE = "SEC001";
    private static final String VALID_PERFORM_SITE_CODE = "SITE001";
    private static final String VALID_ND_LOC_ACCESS_TYPE = "ACCESS001";
    private static final String VALID_USER_ID = "USER001";
    private static final String SITE_CODE = "SITE001";

    private Map<String, String> facilityParams;
    private Map<String, Object> performSiteDescription;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(facilityController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

        // Initialize test data
        facilityParams = new HashMap<>();
        facilityParams.put("regPossibleBeforeCollYn", "Y");
        facilityParams.put("regPossibleBeforeDispYn", "N");

        performSiteDescription = new HashMap<>();
        performSiteDescription.put("performSiteDescription", "Test Description");
        performSiteDescription.put("vStat", "ACTIVE");
    }

    @Test
    void getParamsFromFacility_ValidFacilityId_ReturnsParams() {
        // Arrange
        Map<String, String> expectedParams = new HashMap<>();
        expectedParams.put("param1", "value1");
        expectedParams.put("param2", "value2");
        when(rlParamForFacilityService.getParamsForFacility(VALID_FACILITY_ID))
            .thenReturn(expectedParams);

        // Act
        Map<String, String> result = facilityController.getParamsFromFacility(VALID_FACILITY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(expectedParams, result);
        verify(rlParamForFacilityService).getParamsForFacility(VALID_FACILITY_ID);
    }

    @Test
    void getParamsFromFacility_NullFacilityId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            facilityController.getParamsFromFacility(null));
    }

    @Test
    void getParamsFromFacility_EmptyFacilityId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
            facilityController.getParamsFromFacility(""));
    }

    @Test
    void getParamsFromFacility_NoParamsFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(rlParamForFacilityService.getParamsForFacility(VALID_FACILITY_ID))
            .thenReturn(new HashMap<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> 
            facilityController.getParamsFromFacility(VALID_FACILITY_ID));
    }

    @Test
    void getPerformSiteDescription_ValidParameters_ReturnsDescription() {
        // Arrange
        Map<String, Object> expectedResult = new HashMap<>();
        expectedResult.put("description", "Test Description");
        when(facilityService.getPerformSiteDescription(
            VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
            VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID))
            .thenReturn(expectedResult);

        // Act
        Map<String, Object> result = facilityController.getPerformSiteDescription(
            VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
            VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID);

        // Assert
        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(facilityService).getPerformSiteDescription(
            VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
            VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID);
    }

    @Test
    void getPerformSiteDescription_NullParameters_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            facilityController.getPerformSiteDescription(
                null, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID));
    }

    @Test
    void getFacilityNameByFacilityId_ValidFacilityId_ReturnsName() {
        // Arrange
        String expectedName = "Test Facility";
        when(facilityService.getFacilityNameByFacilityId(VALID_FACILITY_ID))
            .thenReturn(expectedName);

        // Act
        String result = facilityController.getFacilityNameByFacilityId(VALID_FACILITY_ID);

        // Assert
        assertNotNull(result);
        assertEquals(expectedName, result);
        verify(facilityService).getFacilityNameByFacilityId(VALID_FACILITY_ID);
    }

    @Test
    void getFacilityNameByFacilityId_NullFacilityId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            facilityController.getFacilityNameByFacilityId(null));
    }

    @Test
    void getFacilityNameByFacilityId_EmptyFacilityId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            facilityController.getFacilityNameByFacilityId(""));
    }

    @Test
    void getSiteLangDetails_ValidParameters_ReturnsDetails() {
        // Arrange
        String expectedDetails = "Test Site Language Details";
        when(facilityService.getSiteLangDetails(VALID_FACILITY_ID, VALID_PERFORM_SITE_CODE, VALID_LANGUAGE_ID))
            .thenReturn(expectedDetails);

        // Act
        String result = facilityController.getSiteLangDetails(
            VALID_FACILITY_ID, VALID_PERFORM_SITE_CODE, VALID_LANGUAGE_ID);

        // Assert
        assertNotNull(result);
        assertEquals(expectedDetails, result);
        verify(facilityService).getSiteLangDetails(
            VALID_FACILITY_ID, VALID_PERFORM_SITE_CODE, VALID_LANGUAGE_ID);
    }
    @Test
    void getPerformSiteDescription_NullSectionCode_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, null,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID
        ));
    }

    @Test
    void getPerformSiteDescription_EmptySectionCode_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, " ",
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID
        ));
    }

    @Test
    void getFacilityNameByFacilityId_NoFacilityNameFound_ThrowsResourceNotFoundException() {
        // Arrange: service returns null
        when(facilityService.getFacilityNameByFacilityId(VALID_FACILITY_ID))
                .thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                facilityController.getFacilityNameByFacilityId(VALID_FACILITY_ID)
        );

        // OR: service returns empty string (also valid test)
        when(facilityService.getFacilityNameByFacilityId(VALID_FACILITY_ID))
                .thenReturn("  "); // whitespace is also considered empty

        assertThrows(ResourceNotFoundException.class, () ->
                facilityController.getFacilityNameByFacilityId(VALID_FACILITY_ID)
        );
    }

    @Test
    void getPerformSiteDescription_NullLanguageId_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, null, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID
        ));
    }

    @Test
    void getPerformSiteDescription_EmptyLanguageId_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, " ", VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID
        ));
    }

    @Test
    void getPerformSiteDescription_NullNdLocAccessType_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, null, VALID_USER_ID
        ));
    }

    @Test
    void getPerformSiteDescription_NoResultFound_ThrowsResourceNotFoundException() {
        when(facilityService.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID))
                .thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID
        ));
    }

    @Test
    void getPerformSiteDescription_EmptyResultFound_ThrowsResourceNotFoundException() {
        when(facilityService.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID))
                .thenReturn(new HashMap<>());

        assertThrows(ResourceNotFoundException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, VALID_USER_ID
        ));
    }

    @Test
    void getPerformSiteDescription_EmptyUserId_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, " "
        ));
    }

    @Test
    void getPerformSiteDescription_NullUserId_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, VALID_ND_LOC_ACCESS_TYPE, null
        ));
    }
    @Test
    void getPerformSiteDescription_EmptyNdLocAccessType_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> facilityController.getPerformSiteDescription(
                VALID_FACILITY_ID, VALID_LANGUAGE_ID, VALID_SECTION_CODE,
                VALID_PERFORM_SITE_CODE, " ", VALID_USER_ID
        ));
    }

}