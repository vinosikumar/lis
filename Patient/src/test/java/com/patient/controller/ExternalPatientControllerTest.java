package com.patient.controller;

import com.patient.dto.ExternalPatientSearchDTO;
import com.patient.exception.ResourceNotFoundException;
import com.patient.service.ExternalPatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalPatientControllerTest {

    @Mock
    private ExternalPatientService externalPatientService;

    @InjectMocks
    private ExternalPatientController externalPatientController;

    private ExternalPatientSearchDTO externalPatientSearchDTO;

    @BeforeEach
    void setUp() {
        externalPatientSearchDTO = new ExternalPatientSearchDTO();
        externalPatientSearchDTO.setExtPatientId("1");
        externalPatientSearchDTO.setPatientName("John Doe");
    }

    @Test
    void testGetAllPersons() {
        // Prepare a mock map to return from the service
        Map<String, Object> mockResults = new HashMap<>();
        mockResults.put("patients", Collections.singletonList(externalPatientSearchDTO));

        // Mock service method
        when(externalPatientService.getAllExternalPersons(
                anyString(), anyString(), anyString(), anyString(), anyString(), any()))
                .thenReturn(mockResults);

        // Call the controller method
        ResponseEntity<Map<String, Object>> response = externalPatientController.getAllPersons(
                "en", "N", "N", "N", "", 0, 10, "id,asc");

        // Assertions
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("patients"));
        assertEquals(1, ((List<?>)response.getBody().get("patients")).size());

        // Verify service method was called once
        verify(externalPatientService, times(1)).getAllExternalPersons(
                anyString(), anyString(), anyString(), anyString(), anyString(), any());
    }


    @Test
    void testSearchExternalPatients() {
        when(externalPatientService.searchExternalPatients(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(Collections.singletonList(externalPatientSearchDTO));

        ResponseEntity<List<ExternalPatientSearchDTO>> response = externalPatientController.searchExternalPatients("1", "1234567890", "John", "en", "N", "N", "N");

        assertNotNull(response);
        assertEquals(1, response.getBody().size());
        verify(externalPatientService, times(1)).searchExternalPatients(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testSearchPatients() {
        // Prepare mock return map
        Map<String, Object> mockResults = new HashMap<>();
        mockResults.put("patients", Collections.singletonList(externalPatientSearchDTO));

        // Mock the service method call
        when(externalPatientService.searchPatients(anyMap(), any(Pageable.class)))
                .thenReturn(mockResults);

        // Prepare the search criteria map
        Map<String, Object> searchCriteria = new HashMap<>();
        searchCriteria.put("personId", "1");

        // Call the controller method with search criteria and pagination params
        ResponseEntity<Map<String, Object>> response = externalPatientController.searchPatients(
                searchCriteria,
                0,          // page number
                10,         // size
                "id,asc"    // sort string
        );

        // Assert response is not null and contains expected data
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("patients"));
        assertEquals(1, ((List<?>) response.getBody().get("patients")).size());

        // Verify service method was called exactly once with any map and pageable
        verify(externalPatientService, times(1)).searchPatients(anyMap(), any(Pageable.class));
    }


    @Test
    void testGetPersonDetails() {
        String personId = "12345";
        String languageId = "en";

        // Prepare mock return data
        Map<String, Object> mockDetails = new HashMap<>();
        mockDetails.put("name", "John Doe");
        mockDetails.put("age", 30);

        // Mock the service call
        when(externalPatientService.getPersonDetails(personId, languageId))
                .thenReturn(mockDetails);

        // Call the controller method
        ResponseEntity<Map<String, Object>> response = externalPatientController.getPersonDetails(personId, languageId);

        // Verify response and content
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John Doe", response.getBody().get("name"));
        assertEquals(30, response.getBody().get("age"));

        // Verify service was called once with correct arguments
        verify(externalPatientService, times(1)).getPersonDetails(personId, languageId);
    }

    @Test
    void testGetReferralPatientDetails() throws IOException, InterruptedException {
        // Arrange
        String patientId = "PAT001";
        String languageId = "en";
        String sourceType = "REF";
        String facilityId = "FAC001";
        String applicationVersion = "1.0";
        String specimenNumber = "SPEC001";
        String sectionCode = "SEC001";

        Map<String, Object> expectedReferralDetails = Map.of(
                "patientId", patientId,
                "patientName", "John Doe",
                "age", 45,
                "gender", "Male",
                "referralDate", "2024-03-20",
                "referringDoctor", "Dr. Smith",
                "specialization", "Cardiology",
                "facilityName", "City Hospital"
        );

        // Test successful case
        doReturn(expectedReferralDetails).when(externalPatientService).getReferralPatientDetails(
                eq(patientId), eq(languageId), eq(sourceType), eq(facilityId),
                eq(applicationVersion), eq(specimenNumber), eq(sectionCode));

        // Act
        ResponseEntity<Map<String, Object>> response = externalPatientController.getReferralPatientDetails(
                patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedReferralDetails, response.getBody());

        // Verify service method call
        verify(externalPatientService).getReferralPatientDetails(
                eq(patientId), eq(languageId), eq(sourceType), eq(facilityId),
                eq(applicationVersion), eq(specimenNumber), eq(sectionCode));

        // Test null patientId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                null, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode),
                "Should throw IllegalArgumentException when patientId is null"
        );

        // Test empty patientId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                "", languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode),
                "Should throw IllegalArgumentException when patientId is empty"
        );

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, null, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test null sourceType
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, languageId, null, facilityId, applicationVersion, specimenNumber, sectionCode),
                "Should throw IllegalArgumentException when sourceType is null"
        );

        // Test null facilityId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, languageId, sourceType, null, applicationVersion, specimenNumber, sectionCode),
                "Should throw IllegalArgumentException when facilityId is null"
        );

        // Test null applicationVersion
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, languageId, sourceType, facilityId, null, specimenNumber, sectionCode),
                "Should throw IllegalArgumentException when applicationVersion is null"
        );

        // Test null sectionCode
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, null),
                "Should throw IllegalArgumentException when sectionCode is null"
        );

        // Test when referral details are null
        doReturn(null).when(externalPatientService).getReferralPatientDetails(
                eq(patientId), eq(languageId), eq(sourceType), eq(facilityId),
                eq(applicationVersion), eq(specimenNumber), eq(sectionCode));
        assertThrows(ResourceNotFoundException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode),
                "Should throw ResourceNotFoundException when referral details are null"
        );

        // Test when referral details are empty
        doReturn(Map.of()).when(externalPatientService).getReferralPatientDetails(
                eq(patientId), eq(languageId), eq(sourceType), eq(facilityId),
                eq(applicationVersion), eq(specimenNumber), eq(sectionCode));
        assertThrows(ResourceNotFoundException.class, () ->
                        externalPatientController.getReferralPatientDetails(
                                patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode),
                "Should throw ResourceNotFoundException when referral details are empty"
        );

        // Verify all interactions with externalPatientService
        verify(externalPatientService, times(3)).getReferralPatientDetails(
                eq(patientId), eq(languageId), eq(sourceType), eq(facilityId),
                eq(applicationVersion), eq(specimenNumber), eq(sectionCode));
        verifyNoMoreInteractions(externalPatientService);
    }   
    @Test
    void testGetSpecimenData() {
        // Arrange
        String languageId = "en";
        String testCode = "TEST001";

        List<Map<String, String>> expectedSpecimenData = List.of(
                Map.of(
                        "specimenCode", "SPEC001",
                        "specimenDescription", "Blood Sample",
                        "collectionMethod", "Venipuncture",
                        "containerType", "Vacutainer",
                        "storageConditions", "Room Temperature",
                        "processingTime", "24 hours"
                ),
                Map.of(
                        "specimenCode", "SPEC002",
                        "specimenDescription", "Urine Sample",
                        "collectionMethod", "Mid-stream",
                        "containerType", "Sterile Container",
                        "storageConditions", "Refrigerated",
                        "processingTime", "48 hours"
                )
        );

        // Test successful case
        doReturn(expectedSpecimenData).when(externalPatientService).fetchSpecimenData(
                eq(languageId), eq(testCode));

        // Act
        ResponseEntity<List<Map<String, String>>> response = externalPatientController.getSpecimenData(
                languageId, testCode);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedSpecimenData, response.getBody());
        assertEquals(2, response.getBody().size());

        // Verify service method call
        verify(externalPatientService).fetchSpecimenData(eq(languageId), eq(testCode));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getSpecimenData(null, testCode),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getSpecimenData("", testCode),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getSpecimenData("   ", testCode),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test null testCode
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getSpecimenData(languageId, null),
                "Should throw IllegalArgumentException when testCode is null"
        );

        // Test empty testCode
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getSpecimenData(languageId, ""),
                "Should throw IllegalArgumentException when testCode is empty"
        );

        // Test blank testCode
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getSpecimenData(languageId, "   "),
                "Should throw IllegalArgumentException when testCode is blank"
        );

        // Test when specimen data is null
        doReturn(null).when(externalPatientService).fetchSpecimenData(
                eq(languageId), eq(testCode));
        assertThrows(ResourceNotFoundException.class, () ->
                        externalPatientController.getSpecimenData(languageId, testCode),
                "Should throw ResourceNotFoundException when specimen data is null"
        );

        // Test when specimen data is empty
        doReturn(Collections.emptyList()).when(externalPatientService).fetchSpecimenData(
                eq(languageId), eq(testCode));
        assertThrows(ResourceNotFoundException.class, () ->
                        externalPatientController.getSpecimenData(languageId, testCode),
                "Should throw ResourceNotFoundException when specimen data is empty"
        );

        // Verify all interactions with externalPatientService
        verify(externalPatientService, times(3)).fetchSpecimenData(eq(languageId), eq(testCode));
        verifyNoMoreInteractions(externalPatientService);
    }

    @Test
    void testGetDoctorDetails() throws Exception {
        // Arrange
        String facilityId = "FAC001";
        String parameterFacilityId = "PARAM001";
        String orderedFacilityId = "ORDER001";
        String languageId = "en";
        String sourceType = "REF";
        String sourceCode = "SRC001";
        String episodeType = "EP001";

        List<Map<String, Object>> expectedDoctorDetails = List.of(
                Map.of(
                        "doctorId", "DOC001",
                        "doctorName", "Dr. John Smith",
                        "specialization", "Cardiology",
                        "department", "Cardiac Care",
                        "qualification", "MD",
                        "experience", "15 years",
                        "consultationFee", 150.00
                ),
                Map.of(
                        "doctorId", "DOC002",
                        "doctorName", "Dr. Sarah Johnson",
                        "specialization", "Neurology",
                        "department", "Neurology",
                        "qualification", "MD, PhD",
                        "experience", "12 years",
                        "consultationFee", 200.00
                )
        );

        // Test successful case
        doReturn(expectedDoctorDetails).when(externalPatientService).getPhysicianDetails(
                eq(facilityId), eq(orderedFacilityId), eq(parameterFacilityId),
                eq(languageId), eq(sourceType), eq(sourceCode), eq(episodeType));

        // Act
        ResponseEntity<List<Map<String, Object>>> response = externalPatientController.getDoctorDetails(
                facilityId, parameterFacilityId, orderedFacilityId, languageId,
                sourceType, sourceCode, episodeType);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedDoctorDetails, response.getBody());
        assertEquals(2, response.getBody().size());

        // Verify service method call
        verify(externalPatientService).getPhysicianDetails(
                eq(facilityId), eq(orderedFacilityId), eq(parameterFacilityId),
                eq(languageId), eq(sourceType), eq(sourceCode), eq(episodeType));

        // Test null facilityId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                null, parameterFacilityId, orderedFacilityId, languageId,
                                sourceType, sourceCode, episodeType),
                "Should throw IllegalArgumentException when facilityId is null"
        );

        // Test empty facilityId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                "", parameterFacilityId, orderedFacilityId, languageId,
                                sourceType, sourceCode, episodeType),
                "Should throw IllegalArgumentException when facilityId is empty"
        );

        // Test null parameterFacilityId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, null, orderedFacilityId, languageId,
                                sourceType, sourceCode, episodeType),
                "Should throw IllegalArgumentException when parameterFacilityId is null"
        );

        // Test null orderedFacilityId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, parameterFacilityId, null, languageId,
                                sourceType, sourceCode, episodeType),
                "Should throw IllegalArgumentException when orderedFacilityId is null"
        );

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, parameterFacilityId, orderedFacilityId, null,
                                sourceType, sourceCode, episodeType),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test null sourceType
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, parameterFacilityId, orderedFacilityId, languageId,
                                null, sourceCode, episodeType),
                "Should throw IllegalArgumentException when sourceType is null"
        );

        // Test null sourceCode
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, parameterFacilityId, orderedFacilityId, languageId,
                                sourceType, null, episodeType),
                "Should throw IllegalArgumentException when sourceCode is null"
        );

        // Test null episodeType
        assertThrows(IllegalArgumentException.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, parameterFacilityId, orderedFacilityId, languageId,
                                sourceType, sourceCode, null),
                "Should throw IllegalArgumentException when episodeType is null"
        );

        // Test when service throws exception
        doThrow(new RuntimeException("Service error")).when(externalPatientService).getPhysicianDetails(
                eq(facilityId), eq(orderedFacilityId), eq(parameterFacilityId),
                eq(languageId), eq(sourceType), eq(sourceCode), eq(episodeType));
        assertThrows(Exception.class, () ->
                        externalPatientController.getDoctorDetails(
                                facilityId, parameterFacilityId, orderedFacilityId, languageId,
                                sourceType, sourceCode, episodeType),
                "Should throw Exception when service throws an error"
        );

        // Verify all interactions with externalPatientService
        verify(externalPatientService, times(2)).getPhysicianDetails(
                eq(facilityId), eq(orderedFacilityId), eq(parameterFacilityId),
                eq(languageId), eq(sourceType), eq(sourceCode), eq(episodeType));
        verifyNoMoreInteractions(externalPatientService);
    }

    @Test
    void testGetSourceCodeAndDescription() {
        when(externalPatientService.getSourceCodeAndDescription(anyString(), anyString(), anyString()))
            .thenReturn(new HashMap<>());

        ResponseEntity<Map<String, String>> response = externalPatientController.getSourceCodeAndDescription("episodeType", "facilityId", "languageId");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(externalPatientService, times(1)).getSourceCodeAndDescription(anyString(), anyString(), anyString());
    }

    @Test
    void testGetNdHmcYnData() {
        when(externalPatientService.getndHmcYNData()).thenReturn("Y");

        ResponseEntity<String> response = externalPatientController.getNdHmcYnData();

        assertNotNull(response);
        assertEquals("Y", response.getBody());
        verify(externalPatientService, times(1)).getndHmcYNData();
    }

    @Test
    void testGetSpecnoUniqueInEntprYnAndSpecimenLength() {
        // Prepare mock return data
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("uniqueSpecNo", 123);
        mockResult.put("specimenLength", 456);

        // Mock service method
        when(externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(mockResult);

        // Call controller method
        ResponseEntity<Map<String, Object>> response = externalPatientController.getSpecnoUniqueInEntprYnAndSpecimenLength();

        // Assertions
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(123, response.getBody().get("uniqueSpecNo"));
        assertEquals(456, response.getBody().get("specimenLength"));

        // Verify service was called once
        verify(externalPatientService, times(1)).getSpecnoUniqueInEntprYnAndSpecimenLength();
    }

}
