package com.facility.service.impl;

import com.facility.model.RlParamForFacility;
import com.facility.repository.RlParamForFacilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RlParamForFacilityImplTest {

    @Mock
    private RlParamForFacilityRepository rlParamForFacilityRepository;

    @InjectMocks
    private RlParamForFacilityImpl rlParamForFacilityService;

    private static final String FACILITY_ID = "FAC001";
    private static final String PARENT_FACILITY_ID = "PARENT001";
    private static final String SPECIMEN_LENGTH = "10";
    private RlParamForFacility rlParamForFacility;

    @BeforeEach
    void setUp() {
        // Initialize test data
        rlParamForFacility = new RlParamForFacility();
        rlParamForFacility.setOperatingFacilityId(FACILITY_ID);
        rlParamForFacility.setRegPossibleBeforeCollYn("Y");
        rlParamForFacility.setRegPossibleBeforeDispYn("N");
    }

    @Test
    void getParamsForFacility_WhenFacilityExists_ShouldReturnParameters() {
        // Arrange
        when(rlParamForFacilityRepository.getByOperatingFacilityId(FACILITY_ID))
            .thenReturn(Optional.of(rlParamForFacility));

        // Act
        Map<String, String> result = rlParamForFacilityService.getParamsForFacility(FACILITY_ID);

        // Assert
        assertNotNull(result);
        assertEquals("Y", result.get("regPossibleBeforeCollYn"));
        assertEquals("N", result.get("regossibleBeforeDispYn"));
        verify(rlParamForFacilityRepository, times(1)).getByOperatingFacilityId(FACILITY_ID);
    }

    @Test
    void getParamsForFacility_WhenFacilityDoesNotExist_ShouldReturnNullValues() {
        // Arrange
        when(rlParamForFacilityRepository.getByOperatingFacilityId(FACILITY_ID))
            .thenReturn(Optional.empty());

        // Act
        Map<String, String> result = rlParamForFacilityService.getParamsForFacility(FACILITY_ID);

        // Assert
        assertNotNull(result);
        assertNull(result.get("regPossibleBeforeCollYn"));
        assertNull(result.get("regossibleBeforeDispYn"));
        verify(rlParamForFacilityRepository, times(1)).getByOperatingFacilityId(FACILITY_ID);
    }

    @Test
    void getFacilityParamsAsMap_ShouldReturnParentFacilityIdAndSpecimenLength() {
        // Arrange
        List<String> expectedResult = Arrays.asList(PARENT_FACILITY_ID, SPECIMEN_LENGTH);
        when(rlParamForFacilityRepository.findParentFacilityIdAndSpecimenLength(SPECIMEN_LENGTH, FACILITY_ID))
            .thenReturn(expectedResult);

        // Act
        Map<String, String> result = rlParamForFacilityService.getFacilityParamsAsMap(FACILITY_ID, SPECIMEN_LENGTH);

        // Assert
        assertNotNull(result);
        assertEquals(PARENT_FACILITY_ID, result.get("parentFacilityId"));
        assertEquals(SPECIMEN_LENGTH, result.get("specimenLength"));
        verify(rlParamForFacilityRepository, times(1))
            .findParentFacilityIdAndSpecimenLength(SPECIMEN_LENGTH, FACILITY_ID);
    }

    @Test
    void getFacilityParamsAsMap_WhenRepositoryReturnsEmptyList_ShouldThrowException() {
        // Arrange
        when(rlParamForFacilityRepository.findParentFacilityIdAndSpecimenLength(SPECIMEN_LENGTH, FACILITY_ID))
            .thenReturn(List.of());

        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () ->
            rlParamForFacilityService.getFacilityParamsAsMap(FACILITY_ID, SPECIMEN_LENGTH));
    }

    @Test
    void checkParentFacilityExists_WhenParentFacilityExists_ShouldReturnParentFacilityId() {
        // Arrange
        when(rlParamForFacilityRepository.findParentFacilityIdExists(PARENT_FACILITY_ID))
            .thenReturn(PARENT_FACILITY_ID);

        // Act
        String result = rlParamForFacilityService.checkParentFacilityExists(PARENT_FACILITY_ID);

        // Assert
        assertEquals(PARENT_FACILITY_ID, result);
        verify(rlParamForFacilityRepository, times(1)).findParentFacilityIdExists(PARENT_FACILITY_ID);
    }

    @Test
    void checkParentFacilityExists_WhenParentFacilityDoesNotExist_ShouldReturnNull() {
        // Arrange
        when(rlParamForFacilityRepository.findParentFacilityIdExists(PARENT_FACILITY_ID))
            .thenReturn(null);

        // Act
        String result = rlParamForFacilityService.checkParentFacilityExists(PARENT_FACILITY_ID);

        // Assert
        assertNull(result);
        verify(rlParamForFacilityRepository, times(1)).findParentFacilityIdExists(PARENT_FACILITY_ID);
    }

    @Test
    void getParamsForFacility_WithNullFacilityId_ShouldReturnNullValues() {
        // Arrange
        when(rlParamForFacilityRepository.getByOperatingFacilityId(null))
            .thenReturn(Optional.empty());

        // Act
        Map<String, String> result = rlParamForFacilityService.getParamsForFacility(null);

        // Assert
        assertNotNull(result);
        assertNull(result.get("regPossibleBeforeCollYn"));
        assertNull(result.get("regossibleBeforeDispYn"));
        verify(rlParamForFacilityRepository, times(1)).getByOperatingFacilityId(null);
    }

    @Test
    void getFacilityParamsAsMap_WithNullInputs_ShouldThrowException() {
        // Arrange
        when(rlParamForFacilityRepository.findParentFacilityIdAndSpecimenLength(null, null))
            .thenReturn(List.of());

        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () ->
            rlParamForFacilityService.getFacilityParamsAsMap(null, null));
    }

    @Test
    void checkParentFacilityExists_WithNullParentFacilityId_ShouldReturnNull() {
        // Arrange
        when(rlParamForFacilityRepository.findParentFacilityIdExists(null))
            .thenReturn(null);

        // Act
        String result = rlParamForFacilityService.checkParentFacilityExists(null);

        // Assert
        assertNull(result);
        verify(rlParamForFacilityRepository, times(1)).findParentFacilityIdExists(null);
    }
} 