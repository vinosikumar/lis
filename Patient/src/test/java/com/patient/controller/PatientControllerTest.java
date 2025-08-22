package com.patient.controller;

import com.patient.dto.*;
import com.patient.exception.ResourceNotFoundException;
import com.patient.service.ExternalPatientService;
import com.patient.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.patient.config.ApiEndpoints;
import com.patient.client.ApiService;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private PatientService patientService;

    @Mock
    private ExternalPatientService externalPatientService;


    @InjectMocks
    private PatientController patientController;

    @Mock
    private ApiService apiService;

    @Mock
    private ApiEndpoints apiEndpoints;

    private PatientDTO patientDTO;

    @BeforeEach
    void setUp() {
        patientDTO = new PatientDTO();
        patientDTO.setPatientId("1");
        patientDTO.setPatientName("John");
    }

    @Test
    void testGetPatientDetails() throws IOException, InterruptedException {
        // Arrange
        String patientId = "P123";
        String patientClass = "IP";
        String orderId = "O456";
        String facilityId = "F789";
        String consultantCode = "C101";
        String languageId = "L202";

        // Mock patient details
        Map<String, Object> inOutPatientDetails = new HashMap<>();
        inOutPatientDetails.put("name", "John Doe");
        inOutPatientDetails.put("age", 30);
        doReturn(inOutPatientDetails).when(patientService).fetchInOutPatientDetails(eq(patientId), eq(consultantCode));

        // Mock episode type details
        Map<String, Object> episodeDetails = new HashMap<>();
        episodeDetails.put("episodeType", "IP");
        doReturn(episodeDetails).when(patientService).getEpisodeType(eq(patientClass), eq(languageId));

        // Mock consult description
        Map<String, Object> consultDescription = new HashMap<>();
        consultDescription.put("consultantName", "Dr. Smith");
        doReturn(consultDescription).when(patientService).getConsultDescription(
                eq(orderId), eq(facilityId), eq(consultantCode), eq(patientClass));

        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("Inpatient Episode");
        doReturn(mockResponse).when(apiService).makeApiCallForGet(anyString());
        when(apiEndpoints.getOrder()).thenReturn("http://api.example.com/");

        // Act
        ResponseEntity<Map<String, Object>> response = patientController.getPatientDetails(
                patientId, patientClass, orderId, facilityId, consultantCode, languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("John Doe", responseBody.get("name"));
        assertEquals(30, responseBody.get("age"));
        assertEquals("IP", responseBody.get("episodeTypeShort"));
        assertEquals("Inpatient Episode", responseBody.get("episodeType"));
        assertEquals("Dr. Smith", responseBody.get("consultantName"));

        // Verify service method calls with correct arguments
        verify(patientService).fetchInOutPatientDetails(eq(patientId), eq(consultantCode));
        verify(patientService).getEpisodeType(eq(patientClass), eq(languageId));
        verify(patientService).getConsultDescription(eq(orderId), eq(facilityId), eq(consultantCode), eq(patientClass));
        verify(apiService).makeApiCallForGet(anyString());

        // Test error cases
        // Test null patient ID
        assertThrows(IllegalArgumentException.class, () ->
                patientController.getPatientDetails(null, patientClass, orderId, facilityId, consultantCode, languageId));

        // Test empty patient ID
        assertThrows(IllegalArgumentException.class, () ->
                patientController.getPatientDetails("", patientClass, orderId, facilityId, consultantCode, languageId));

        // Test patient details not found
        doReturn(null).when(patientService).fetchInOutPatientDetails(eq(patientId), eq(consultantCode));
        assertThrows(ResourceNotFoundException.class, () ->
                patientController.getPatientDetails(patientId, patientClass, orderId, facilityId, consultantCode, languageId));

        // Test episode type not found
        doReturn(inOutPatientDetails).when(patientService).fetchInOutPatientDetails(eq(patientId), eq(consultantCode));
        doReturn(null).when(patientService).getEpisodeType(eq(patientClass), eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                patientController.getPatientDetails(patientId, patientClass, orderId, facilityId, consultantCode, languageId));

        // Test consultant description not found
        doReturn(episodeDetails).when(patientService).getEpisodeType(eq(patientClass), eq(languageId));
        doReturn(null).when(patientService).getConsultDescription(eq(orderId), eq(facilityId), eq(consultantCode), eq(patientClass));
        assertThrows(ResourceNotFoundException.class, () ->
                patientController.getPatientDetails(patientId, patientClass, orderId, facilityId, consultantCode, languageId));

        // Test episode type description not available
        doReturn(consultDescription).when(patientService).getConsultDescription(eq(orderId), eq(facilityId), eq(consultantCode), eq(patientClass));
        doReturn(null).when(apiService).makeApiCallForGet(anyString());
        assertThrows(InterruptedException.class, () ->
                patientController.getPatientDetails(patientId, patientClass, orderId, facilityId, consultantCode, languageId));
    }

    @Test
    void testGetEpisodeType() {
        String patientClass = "IN";
        String orderId = "ORD123";
        Map<String, Object> mockEpisodeTypeMap = new HashMap<>();
        mockEpisodeTypeMap.put("episodeType", "EMERGENCY");
        when(patientService.getEpisodeType(patientClass, orderId))
                .thenReturn(mockEpisodeTypeMap);

        ResponseEntity<Object> response = patientController.getEpisodeType(patientClass, orderId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("EMERGENCY", response.getBody());

        verify(patientService, times(1)).getEpisodeType(patientClass, orderId);
    }

    @Test
    void testFetchReferralDetails() {
        // Arrange
        Map<String, String> requestBody = Map.of(
                "moduleId", "MOD001",
                "referralCode", "REF001",
                "languageId", "en",
                "sourcePatientId", "PAT001"
        );

        Map<String, Object> expectedReferralDetails = Map.of(
                "referralId", "REF001",
                "patientName", "John Doe",
                "referralDate", "2024-03-20",
                "referringDoctor", "Dr. Smith",
                "specialization", "Cardiology"
        );

        // Test successful case
        doReturn(expectedReferralDetails).when(patientService).processReferralDetails(
                eq("MOD001"), eq("REF001"), eq("en"), eq("PAT001"));

        // Act
        ResponseEntity<Object> response = patientController.fetchReferralDetails(requestBody);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedReferralDetails, response.getBody());

        // Verify service method call
        verify(patientService).processReferralDetails(
                eq("MOD001"), eq("REF001"), eq("en"), eq("PAT001"));

        // Test null moduleId
        Map<String, String> nullModuleIdBody = new HashMap<>(requestBody);
        nullModuleIdBody.put("moduleId", null);
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.fetchReferralDetails(nullModuleIdBody),
                "Should throw IllegalArgumentException when moduleId is null"
        );

        // Test empty moduleId
        Map<String, String> emptyModuleIdBody = new HashMap<>(requestBody);
        emptyModuleIdBody.put("moduleId", "");
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.fetchReferralDetails(emptyModuleIdBody),
                "Should throw IllegalArgumentException when moduleId is empty"
        );

        // Test null referralCode
        Map<String, String> nullReferralCodeBody = new HashMap<>(requestBody);
        nullReferralCodeBody.put("referralCode", null);
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.fetchReferralDetails(nullReferralCodeBody),
                "Should throw IllegalArgumentException when referralCode is null"
        );

        // Test null languageId
        Map<String, String> nullLanguageIdBody = new HashMap<>(requestBody);
        nullLanguageIdBody.put("languageId", null);
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.fetchReferralDetails(nullLanguageIdBody),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test null sourcePatientId
        Map<String, String> nullSourcePatientIdBody = new HashMap<>(requestBody);
        nullSourcePatientIdBody.put("sourcePatientId", null);
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.fetchReferralDetails(nullSourcePatientIdBody),
                "Should throw IllegalArgumentException when sourcePatientId is null"
        );

        // Test when referral details are null
        doReturn(null).when(patientService).processReferralDetails(
                eq("MOD001"), eq("REF001"), eq("en"), eq("PAT001"));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.fetchReferralDetails(requestBody),
                "Should throw ResourceNotFoundException when referral details are null"
        );

        // Test when referral details are empty
        doReturn(Map.of()).when(patientService).processReferralDetails(
                eq("MOD001"), eq("REF001"), eq("en"), eq("PAT001"));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.fetchReferralDetails(requestBody),
                "Should throw ResourceNotFoundException when referral details are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).processReferralDetails(
                eq("MOD001"), eq("REF001"), eq("en"), eq("PAT001"));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testSavePatientDetails() {
        NewPatientRequestWrapper requestWrapper = new NewPatientRequestWrapper();

        ExternalPatientDTO externalPatientDTO = new ExternalPatientDTO();
        externalPatientDTO.setPerSerGrpCode(null);
        externalPatientDTO.setAddedFacilityId("S");
        externalPatientDTO.setAltId1No("ALT123");
        externalPatientDTO.setSex("M");
        requestWrapper.setExternalPatient(externalPatientDTO);

        PersonAddressDTO address = new PersonAddressDTO();
        requestWrapper.setPersonAddress(address);

        PersonContact1DTO contact1 = new PersonContact1DTO();
        requestWrapper.setPersonContact1(contact1);

        PersonContact2DTO contact2 = new PersonContact2DTO();
        requestWrapper.setPersonContact2(contact2);

        when(patientService.getSiteOrFacility(isNull(), eq("S"))).thenReturn("facilityId");
        when(patientService.generatePatientId(any(PatientIdRequest.class))).thenReturn("1");
        doNothing().when(patientService).saveExternalPatient(any(ExternalPatientDTO.class), eq("en"));
        doNothing().when(patientService).savePersonAddress(any(PersonAddressDTO.class));
        doNothing().when(patientService).savePersonContactKin(any(PersonContact1DTO.class));
        doNothing().when(patientService).savePersonContactEmployee(any(PersonContact2DTO.class));

        ResponseEntity<String> response = patientController.savePatientDetails(requestWrapper, "en");

        assertNotNull(response);
        assertEquals("New Patient details saved successfully!.Patient Id Generated as 1", response.getBody());

        verify(patientService, times(1)).saveExternalPatient(any(ExternalPatientDTO.class), anyString());
        verify(patientService, times(1)).savePersonAddress(any(PersonAddressDTO.class));
        verify(patientService, times(1)).savePersonContactKin(any(PersonContact1DTO.class));
        verify(patientService, times(1)).savePersonContactEmployee(any(PersonContact2DTO.class));
    }

    @Test
    void testGetBirthPlaces() {
        // Arrange
        String languageId = "en";
        Map<String, Object> mockBirthPlaceDetails = new HashMap<>();
        mockBirthPlaceDetails.put("birthPlaces", Arrays.asList(
                Map.of("code", "US", "description", "United States"),
                Map.of("code", "UK", "description", "United Kingdom")
        ));

        // Test successful case
        doReturn(mockBirthPlaceDetails).when(patientService).getBirthPlaceDetails(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getBirthPlaces(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockBirthPlaceDetails, response.getBody());

        // Verify service method call
        verify(patientService).getBirthPlaceDetails(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getBirthPlaces(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getBirthPlaces(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getBirthPlaces("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when no birth place details found
        doReturn(null).when(patientService).getBirthPlaceDetails(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getBirthPlaces(languageId),
                "Should throw ResourceNotFoundException when no birth place details found"
        );

        // Test when empty birth place details found
        doReturn(new HashMap<>()).when(patientService).getBirthPlaceDetails(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getBirthPlaces(languageId),
                "Should throw ResourceNotFoundException when empty birth place details found"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getBirthPlaceDetails(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetActiveLanguages() {
        // Arrange
        Map<String, Object> expectedLanguages = Map.of(
                "en", "English",
                "es", "Spanish",
                "fr", "French",
                "de", "German",
                "it", "Italian"
        );

        // Test successful case
        doReturn(expectedLanguages).when(patientService).getActiveLanguages();

        // Act
        ResponseEntity<Object> response = patientController.getActiveLanguages();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedLanguages, response.getBody());

        // Verify service method call
        verify(patientService).getActiveLanguages();

        // Test when languages are null
        doReturn(null).when(patientService).getActiveLanguages();
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getActiveLanguages(),
                "Should throw ResourceNotFoundException when languages are null"
        );

        // Test when languages are empty
        doReturn(Map.of()).when(patientService).getActiveLanguages();
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getActiveLanguages(),
                "Should throw ResourceNotFoundException when languages are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getActiveLanguages();
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetNamePrefix() {
        // Arrange
        Map<String, Object> expectedNamePrefixes = Map.of(
                "MR", "Mr.",
                "MRS", "Mrs.",
                "MS", "Ms.",
                "DR", "Dr.",
                "PROF", "Prof."
        );

        // Test successful case
        doReturn(expectedNamePrefixes).when(patientService).getNamePrefix();

        // Act
        ResponseEntity<Map<String, Object>> response = patientController.getNamePrefix();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedNamePrefixes, response.getBody());

        // Verify service method call
        verify(patientService).getNamePrefix();

        // Test when name prefixes are null
        doReturn(null).when(patientService).getNamePrefix();
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getNamePrefix(),
                "Should throw ResourceNotFoundException when name prefixes are null"
        );

        // Test when name prefixes are empty
        doReturn(Map.of()).when(patientService).getNamePrefix();
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getNamePrefix(),
                "Should throw ResourceNotFoundException when name prefixes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getNamePrefix();
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetMartialStatus() {
        // Arrange
        String languageId = "en";
        Map<String, Object> mockMaritalStatusDetails = new HashMap<>();
        mockMaritalStatusDetails.put("maritalStatuses", Arrays.asList(
                Map.of("code", "S", "description", "Single"),
                Map.of("code", "M", "description", "Married"),
                Map.of("code", "D", "description", "Divorced"),
                Map.of("code", "W", "description", "Widowed")
        ));

        // Test successful case
        doReturn(mockMaritalStatusDetails).when(patientService).getMartialStatus(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getMartialStatus(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockMaritalStatusDetails, response.getBody());

        // Verify service method call
        verify(patientService).getMartialStatus(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getMartialStatus(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getMartialStatus(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getMartialStatus("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when no marital status details found
        doReturn(null).when(patientService).getMartialStatus(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getMartialStatus(languageId),
                "Should throw ResourceNotFoundException when no marital status details found"
        );

        // Test when empty marital status details found
        doReturn(new HashMap<>()).when(patientService).getMartialStatus(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getMartialStatus(languageId),
                "Should throw ResourceNotFoundException when empty marital status details found"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getMartialStatus(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }


    @Test
    void testGetCategoryCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> mockCategoryCodeDetails = new HashMap<>();
        mockCategoryCodeDetails.put("categories", Arrays.asList(
                Map.of("code", "GEN", "description", "General"),
                Map.of("code", "VIP", "description", "VIP"),
                Map.of("code", "STAFF", "description", "Staff"),
                Map.of("code", "EMERG", "description", "Emergency")
        ));

        // Test successful case
        doReturn(mockCategoryCodeDetails).when(patientService).getCategoryCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getCategoryCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockCategoryCodeDetails, response.getBody());

        // Verify service method call
        verify(patientService).getCategoryCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getCategoryCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getCategoryCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getCategoryCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when no category code details found
        doReturn(null).when(patientService).getCategoryCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getCategoryCode(languageId),
                "Should throw ResourceNotFoundException when no category code details found"
        );

        // Test when empty category code details found
        doReturn(new HashMap<>()).when(patientService).getCategoryCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getCategoryCode(languageId),
                "Should throw ResourceNotFoundException when empty category code details found"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getCategoryCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetCountryCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedCountryCodes = Map.of(
                "US", "United States",
                "UK", "United Kingdom",
                "IN", "India"
        );

        // Test successful case
        doReturn(expectedCountryCodes).when(patientService).getCountryCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getCountryCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedCountryCodes, response.getBody());

        // Verify service method call
        verify(patientService).getCountryCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getCountryCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getCountryCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getCountryCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when country codes are null
        doReturn(null).when(patientService).getCountryCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getCountryCode(languageId),
                "Should throw ResourceNotFoundException when country codes are null"
        );

        // Test when country codes are empty
        doReturn(Map.of()).when(patientService).getCountryCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getCountryCode(languageId),
                "Should throw ResourceNotFoundException when country codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getCountryCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetRaceCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedRaceCodes = Map.of(
                "ASIAN", "Asian",
                "AFRICAN", "African",
                "CAUCASIAN", "Caucasian",
                "HISPANIC", "Hispanic"
        );

        // Test successful case
        doReturn(expectedRaceCodes).when(patientService).getRaceCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getRaceCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedRaceCodes, response.getBody());

        // Verify service method call
        verify(patientService).getRaceCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRaceCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRaceCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRaceCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when race codes are null
        doReturn(null).when(patientService).getRaceCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getRaceCode(languageId),
                "Should throw ResourceNotFoundException when race codes are null"
        );

        // Test when race codes are empty
        doReturn(Map.of()).when(patientService).getRaceCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getRaceCode(languageId),
                "Should throw ResourceNotFoundException when race codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getRaceCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetReligionCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedReligionCodes = Map.of(
                "R001", "Christianity",
                "R002", "Islam",
                "R003", "Hinduism",
                "R004", "Buddhism",
                "R005", "Judaism"
        );

        // Test successful case
        doReturn(expectedReligionCodes).when(patientService).getReligionCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getReligionCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedReligionCodes, response.getBody());

        // Verify service method call
        verify(patientService).getReligionCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReligionCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReligionCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReligionCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when religion codes are null
        doReturn(null).when(patientService).getReligionCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getReligionCode(languageId),
                "Should throw ResourceNotFoundException when religion codes are null"
        );

        // Test when religion codes are empty
        doReturn(Map.of()).when(patientService).getReligionCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getReligionCode(languageId),
                "Should throw ResourceNotFoundException when religion codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getReligionCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetEthnicCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedEthnicCodes = Map.of(
                "E001", "Asian",
                "E002", "African",
                "E003", "Caucasian",
                "E004", "Hispanic",
                "E005", "Middle Eastern"
        );

        // Test successful case
        doReturn(expectedEthnicCodes).when(patientService).getEthnicCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getEthnicCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedEthnicCodes, response.getBody());

        // Verify service method call
        verify(patientService).getEthnicCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getEthnicCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getEthnicCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getEthnicCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when ethnic codes are null
        doReturn(null).when(patientService).getEthnicCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getEthnicCode(languageId),
                "Should throw ResourceNotFoundException when ethnic codes are null"
        );

        // Test when ethnic codes are empty
        doReturn(Map.of()).when(patientService).getEthnicCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getEthnicCode(languageId),
                "Should throw ResourceNotFoundException when ethnic codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getEthnicCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }
    @Test
    void testGetAreaCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedAreaCodes = Map.of(
                "A001", "Downtown",
                "A002", "Uptown",
                "A003", "Midtown",
                "A004", "Suburbs",
                "A005", "Industrial Zone"
        );

        // Test successful case
        doReturn(expectedAreaCodes).when(patientService).getAreaCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getAreaCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedAreaCodes, response.getBody());

        // Verify service method call
        verify(patientService).getAreaCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getAreaCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getAreaCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getAreaCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when area codes are null
        doReturn(null).when(patientService).getAreaCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getAreaCode(languageId),
                "Should throw ResourceNotFoundException when area codes are null"
        );

        // Test when area codes are empty
        doReturn(Map.of()).when(patientService).getAreaCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getAreaCode(languageId),
                "Should throw ResourceNotFoundException when area codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getAreaCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetTownCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedTownCodes = Map.of(
                "T001", "Manhattan",
                "T002", "Brooklyn",
                "T003", "Queens",
                "T004", "Bronx",
                "T005", "Staten Island"
        );

        // Test successful case
        doReturn(expectedTownCodes).when(patientService).getTownCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getTownCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedTownCodes, response.getBody());

        // Verify service method call
        verify(patientService).getTownCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getTownCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getTownCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getTownCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when town codes are null
        doReturn(null).when(patientService).getTownCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getTownCode(languageId),
                "Should throw ResourceNotFoundException when town codes are null"
        );

        // Test when town codes are empty
        doReturn(Map.of()).when(patientService).getTownCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getTownCode(languageId),
                "Should throw ResourceNotFoundException when town codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getTownCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetRegionCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedRegionCodes = Map.of(
                "NE", "Northeast",
                "SE", "Southeast",
                "NW", "Northwest",
                "SW", "Southwest",
                "CENT", "Central"
        );

        // Test successful case
        doReturn(expectedRegionCodes).when(patientService).getRegionCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getRegionCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedRegionCodes, response.getBody());

        // Verify service method call
        verify(patientService).getRegionCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRegionCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRegionCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRegionCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when region codes are null
        doReturn(null).when(patientService).getRegionCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getRegionCode(languageId),
                "Should throw ResourceNotFoundException when region codes are null"
        );

        // Test when region codes are empty
        doReturn(Map.of()).when(patientService).getRegionCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getRegionCode(languageId),
                "Should throw ResourceNotFoundException when region codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getRegionCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetPostalCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedPostalCodes = Map.of(
                "10001", "New York",
                "20001", "Washington DC",
                "30001", "Atlanta",
                "40001", "Chicago",
                "50001", "Los Angeles"
        );

        // Test successful case
        doReturn(expectedPostalCodes).when(patientService).getPostalCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getPostalCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedPostalCodes, response.getBody());

        // Verify service method call
        verify(patientService).getPostalCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getPostalCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getPostalCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getPostalCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when postal codes are null
        doReturn(null).when(patientService).getPostalCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getPostalCode(languageId),
                "Should throw ResourceNotFoundException when postal codes are null"
        );

        // Test when postal codes are empty
        doReturn(Map.of()).when(patientService).getPostalCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getPostalCode(languageId),
                "Should throw ResourceNotFoundException when postal codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getPostalCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetRelationshipCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedRelationshipCodes = Map.of(
                "SPOUSE", "Spouse",
                "PARENT", "Parent",
                "CHILD", "Child",
                "SIBLING", "Sibling",
                "GUARDIAN", "Guardian"
        );

        // Test successful case
        doReturn(expectedRelationshipCodes).when(patientService).getRelationshipCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getRelationshipCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedRelationshipCodes, response.getBody());

        // Verify service method call
        verify(patientService).getRelationshipCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRelationshipCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRelationshipCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getRelationshipCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when relationship codes are null
        doReturn(null).when(patientService).getRelationshipCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getRelationshipCode(languageId),
                "Should throw ResourceNotFoundException when relationship codes are null"
        );

        // Test when relationship codes are empty
        doReturn(Map.of()).when(patientService).getRelationshipCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getRelationshipCode(languageId),
                "Should throw ResourceNotFoundException when relationship codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getRelationshipCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetOccupationClassCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedOccupationClassCodes = Map.of(
                "PROF", "Professional",
                "SKLD", "Skilled Worker",
                "UNSK", "Unskilled Worker",
                "SELF", "Self Employed",
                "RETD", "Retired"
        );

        // Test successful case
        doReturn(expectedOccupationClassCodes).when(patientService).getOccupationClassCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getOccupationClassCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedOccupationClassCodes, response.getBody());

        // Verify service method call
        verify(patientService).getOccupationClassCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getOccupationClassCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getOccupationClassCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getOccupationClassCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when occupation class codes are null
        doReturn(null).when(patientService).getOccupationClassCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getOccupationClassCode(languageId),
                "Should throw ResourceNotFoundException when occupation class codes are null"
        );

        // Test when occupation class codes are empty
        doReturn(Map.of()).when(patientService).getOccupationClassCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getOccupationClassCode(languageId),
                "Should throw ResourceNotFoundException when occupation class codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getOccupationClassCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetOccupationCode() {
        // Arrange
        String languageId = "en";
        Map<String, Object> expectedOccupationCodes = Map.of(
                "ENG", "Engineer",
                "DOC", "Doctor",
                "TCH", "Teacher",
                "LAW", "Lawyer",
                "ACC", "Accountant"
        );

        // Test successful case
        doReturn(expectedOccupationCodes).when(patientService).getOccupationCode(eq(languageId));

        // Act
        ResponseEntity<Object> response = patientController.getOccupationCode(languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedOccupationCodes, response.getBody());

        // Verify service method call
        verify(patientService).getOccupationCode(eq(languageId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getOccupationCode(null),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getOccupationCode(""),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getOccupationCode("   "),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test when occupation codes are null
        doReturn(null).when(patientService).getOccupationCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getOccupationCode(languageId),
                "Should throw ResourceNotFoundException when occupation codes are null"
        );

        // Test when occupation codes are empty
        doReturn(Map.of()).when(patientService).getOccupationCode(eq(languageId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getOccupationCode(languageId),
                "Should throw ResourceNotFoundException when occupation codes are empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getOccupationCode(eq(languageId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetReferralList() {
        // Arrange
        String languageId = "en";
        String moduleId = "RL";
        List<Map<String, Object>> expectedReferralList = List.of(
                Map.of("referralCode", "REF001", "description", "Test Referral 1"),
                Map.of("referralCode", "REF002", "description", "Test Referral 2")
        );

        // Test successful case
        doReturn(expectedReferralList).when(patientService).getReferralList(
                eq(languageId),
                eq(moduleId)
        );

        // Act
        ResponseEntity<Object> response = patientController.getReferralList(languageId, moduleId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedReferralList, response.getBody());

        // Verify service method call
        verify(patientService).getReferralList(eq(languageId), eq(moduleId));

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReferralList(null, moduleId),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test empty languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReferralList("", moduleId),
                "Should throw IllegalArgumentException when languageId is empty"
        );

        // Test blank languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReferralList("   ", moduleId),
                "Should throw IllegalArgumentException when languageId is blank"
        );

        // Test null moduleId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReferralList(languageId, null),
                "Should throw IllegalArgumentException when moduleId is null"
        );

        // Test empty moduleId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReferralList(languageId, ""),
                "Should throw IllegalArgumentException when moduleId is empty"
        );

        // Test blank moduleId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getReferralList(languageId, "   "),
                "Should throw IllegalArgumentException when moduleId is blank"
        );

        // Test when referral list is null
        doReturn(null).when(patientService).getReferralList(eq(languageId), eq(moduleId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getReferralList(languageId, moduleId),
                "Should throw ResourceNotFoundException when referral list is null"
        );

        // Test when referral list is empty
        doReturn(List.of()).when(patientService).getReferralList(eq(languageId), eq(moduleId));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getReferralList(languageId, moduleId),
                "Should throw ResourceNotFoundException when referral list is empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getReferralList(eq(languageId), eq(moduleId));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetConsultDescription() {
        // Arrange
        String facilityId = "F001";
        String physicianId = "P001";
        String languageId = "en";
        String episodeType = "IP";
        Map<String, Object> expectedConsultDescription = Map.of(
                "consultantName", "Dr. John Smith",
                "specialization", "Cardiology",
                "department", "Cardiac Care",
                "consultationFee", "150.00",
                "availableHours", "9:00 AM - 5:00 PM"
        );

        // Test successful case
        doReturn(expectedConsultDescription).when(patientService).getConsultDescription(
                eq(facilityId), eq(physicianId), eq(languageId), eq(episodeType));

        // Act
        ResponseEntity<Object> response = patientController.getConsultDescription(
                facilityId, physicianId, languageId, episodeType);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedConsultDescription, response.getBody());

        // Verify service method call
        verify(patientService).getConsultDescription(
                eq(facilityId), eq(physicianId), eq(languageId), eq(episodeType));

        // Test null facilityId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getConsultDescription(null, physicianId, languageId, episodeType),
                "Should throw IllegalArgumentException when facilityId is null"
        );

        // Test empty facilityId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getConsultDescription("", physicianId, languageId, episodeType),
                "Should throw IllegalArgumentException when facilityId is empty"
        );

        // Test blank facilityId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getConsultDescription("   ", physicianId, languageId, episodeType),
                "Should throw IllegalArgumentException when facilityId is blank"
        );

        // Test null physicianId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getConsultDescription(facilityId, null, languageId, episodeType),
                "Should throw IllegalArgumentException when physicianId is null"
        );

        // Test null languageId
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getConsultDescription(facilityId, physicianId, null, episodeType),
                "Should throw IllegalArgumentException when languageId is null"
        );

        // Test null episodeType
        assertThrows(IllegalArgumentException.class, () ->
                        patientController.getConsultDescription(facilityId, physicianId, languageId, null),
                "Should throw IllegalArgumentException when episodeType is null"
        );

        // Test when consult description is null
        doReturn(null).when(patientService).getConsultDescription(
                eq(facilityId), eq(physicianId), eq(languageId), eq(episodeType));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getConsultDescription(facilityId, physicianId, languageId, episodeType),
                "Should throw ResourceNotFoundException when consult description is null"
        );

        // Test when consult description is empty
        doReturn(Map.of()).when(patientService).getConsultDescription(
                eq(facilityId), eq(physicianId), eq(languageId), eq(episodeType));
        assertThrows(ResourceNotFoundException.class, () ->
                        patientController.getConsultDescription(facilityId, physicianId, languageId, episodeType),
                "Should throw ResourceNotFoundException when consult description is empty"
        );

        // Verify all interactions with patientService
        verify(patientService, times(3)).getConsultDescription(
                eq(facilityId), eq(physicianId), eq(languageId), eq(episodeType));
        verifyNoMoreInteractions(patientService);
    }


    @Test
    void testGetEncounterLists() {
        Map<String, Object> mockEncountersMap = new HashMap<>();
        mockEncountersMap.put("total", 1);
        mockEncountersMap.put("data", List.of("encounter1"));

        when(patientService.getEncountersByFacilityIdAndPatientId(
                anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(mockEncountersMap);

        ResponseEntity<Map<String, Object>> response = patientController.getEncounterLists(
                "patientId", "facilityId", "languageId", 0, 10, "ENCOUNTER_ID,desc");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockEncountersMap, response.getBody());

        verify(patientService, times(1))
                .getEncountersByFacilityIdAndPatientId(anyString(), anyString(), anyString(), any(Pageable.class));
    }

    @Test
    void testGetSelectReferralDetails() throws IOException, InterruptedException {
        Map<String, Object> mockReferralDetails = new HashMap<>();
        mockReferralDetails.put("referralId", "REF001");

        when(patientService.whenSelectAsReferral(
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString()))
                .thenReturn(mockReferralDetails);

        ResponseEntity<Map<String, Object>> response = patientController.getSelectReferralDetails(
                "patientId", "episodeType", "episodeId", "visitId", "facilityId",
                "performSiteCode", "languageId", "specimenNumber", "applicationVersion", "sectionCode");

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals("REF001", response.getBody().get("referralId"));

        verify(patientService, times(1)).whenSelectAsReferral(
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString());
    }

    @Test
    void testGetPerformSiteLists() throws IOException, InterruptedException {
        List<Map<String, Object>> mockPerformSiteList = new ArrayList<>();
        Map<String, Object> mockSite = new HashMap<>();
        mockSite.put("siteCode", "SC001");
        mockSite.put("description", "Site Description");
        mockPerformSiteList.add(mockSite);

        when(patientService.getPerformSiteCodeDescriptionList(
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockPerformSiteList);

        ResponseEntity<List<Map<String, Object>>> response = patientController.getPerformSiteLists(
                "facilityId", "languageId", "userId", "sectionCode");

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("SC001", response.getBody().get(0).get("siteCode"));

        verify(patientService, times(1)).getPerformSiteCodeDescriptionList(
                anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetReferralPatientDetails() throws IOException, InterruptedException {
        when(externalPatientService.getReferralPatientDetails(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(new HashMap<>());
        when(patientService.fetchInOutPatientDetails(anyString(), anyString())).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = patientController.getReferralPatientDetails("patientId", "languageId", "sourceType", "facilityId", "applicationVersion", "specimenNumber","sectionCode");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(externalPatientService, times(1)).getReferralPatientDetails(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        verify(patientService, times(1)).fetchInOutPatientDetails(anyString(), anyString());
    }

    @Test
    void testGetEncountersFilteredByDoctorName() {
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("total", 1);
        mockResponse.put("data", List.of(Map.of("encounterId", "E001", "physicianCode", "DR123")));

        when(patientService.getFilteredEncountersByDoctorName(
                anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = patientController.getEncountersFilteredByDoctorName(
                "facilityId", "patientId", "languageId", "Dr. John", 0, 10, "ENCOUNTER_ID,asc");

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().get("total"));
        verify(patientService, times(1)).getFilteredEncountersByDoctorName(
                anyString(), anyString(), anyString(), anyString(), any(Pageable.class));
    }

    @Test
    void testGetOrderListByEncounter() throws IOException, InterruptedException {
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("totalElements", 1);
        mockResponse.put("content", List.of(Map.of("orderId", "ORD001", "orderTypeCode", "LAB")));

        when(patientService.getOrderListByEncounter(
                anyString(), anyString(), anyString(), anyString(),
                anyInt(), anyInt(), anyString()))
                .thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = patientController.getOrderListByEncounter(
                "patientId", "facilityId", "v1.0", "LAB", 0, 10, "ORD_DATE_TIME");

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().get("totalElements"));
        verify(patientService, times(1)).getOrderListByEncounter(
                anyString(), anyString(), anyString(), anyString(),
                anyInt(), anyInt(), anyString());
    }

    @Test
    void testGetOrdersByDoctorName() throws IOException, InterruptedException {
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("totalElements", 1);
        mockResponse.put("content", List.of(Map.of("orderId", "ORD001", "doctorName", "dr. smith")));

        when(patientService.getOrdersByDoctorName(
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyInt(), anyInt(), anyString()))
                .thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = patientController.getOrdersByDoctorName(
                "Dr. Smith", "patient123", "facility456", "v1.0", "LAB", 0, 10, "ORD_DATE_TIME");

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().get("totalElements"));
        verify(patientService, times(1)).getOrdersByDoctorName(
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    void testGetEncounterOrdersDetails() throws IOException, InterruptedException {
        when(patientService.orderDetailsLinking(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = patientController.getEncounterOrdersDetails("facilityId", "specimenNo", "orderId", "languageId", "orderTypeCode", "applicationVersion", "sectionCode","userId");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(patientService, times(1)).orderDetailsLinking(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(),anyString());
    }

    @Test
    void testGetPatientName() {
        when(patientService.getPatientName(anyString(), anyString(), anyString())).thenReturn("John Doe");

        ResponseEntity<String> response = patientController.getPatientName("patientId", "languageId", "episodeType");

        assertNotNull(response);
        assertEquals("John Doe", response.getBody());
        verify(patientService, times(1)).getPatientName(anyString(), anyString(), anyString());
    }

    @Test
    void testFindPatientName() {
        // Arrange
        String patientId = "P123";
        String languageId = "en";
        String episodeType = "IP";
        String expectedPatientName = "John Doe";

        // Test successful case
        doReturn(expectedPatientName).when(patientService).findPatientName(
                eq(patientId),
                eq(languageId),
                eq(episodeType)
        );

        // Act
        ResponseEntity<String> response = patientController.findPatientName(patientId, languageId, episodeType);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedPatientName, response.getBody());

        // Verify service method call
        verify(patientService).findPatientName(eq(patientId), eq(languageId), eq(episodeType));

        // Test when patient name not found
        doReturn(null).when(patientService).findPatientName(eq(patientId), eq(languageId), eq(episodeType));
        ResponseEntity<String> nullResponse = patientController.findPatientName(patientId, languageId, episodeType);
        assertNotNull(nullResponse);
        assertEquals(HttpStatus.OK, nullResponse.getStatusCode());
        assertNull(nullResponse.getBody());

        // Test when patient name is empty
        doReturn("").when(patientService).findPatientName(eq(patientId), eq(languageId), eq(episodeType));
        ResponseEntity<String> emptyResponse = patientController.findPatientName(patientId, languageId, episodeType);
        assertNotNull(emptyResponse);
        assertEquals(HttpStatus.OK, emptyResponse.getStatusCode());
        assertEquals("", emptyResponse.getBody());

        // Verify all interactions with patientService
        verify(patientService, times(3)).findPatientName(eq(patientId), eq(languageId), eq(episodeType));
        verifyNoMoreInteractions(patientService);
    }

    @Test
    void testGetInOutPatientDetails() {
        when(patientService.fetchInOutPatientDetails(anyString(), anyString())).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = patientController.getInOutPatientDetails("patientId", "languageId");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(patientService, times(1)).fetchInOutPatientDetails(anyString(), anyString());
    }

    @Test
    void testGetReferralPatientDetailsForAckAndVerify() {
        when(patientService.getReferralPatientDetails(anyString(), anyString())).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = patientController.getPatientDetails("patientId", "languageId");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(patientService, times(1)).getReferralPatientDetails(anyString(), anyString());
    }

    @Test
    void testGetAllPatientDetails() {
        String patientId = "P123";
        String languageId = "EN";
        String episodeType = "OPD";

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("name", "Jane Doe");
        mockResponse.put("age", 30);

        when(patientService.getAllPatientDetails(patientId, languageId, episodeType))
                .thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = patientController.getAllPatientDetails(patientId, languageId, episodeType);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Jane Doe", response.getBody().get("name"));
        assertEquals(30, response.getBody().get("age"));

        verify(patientService, times(1)).getAllPatientDetails(patientId, languageId, episodeType);
    }

    @Test
    void testGetSourceDescriptionAckAndVerify() {
        when(patientService.getSourceDescriptionForAckAndVerify(anyString(), anyString(), anyString(), anyString())).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = patientController.getSourceDescriptionAckAndVerify("episodeType", "sourceCode", "facilityId", "languageId");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(patientService, times(1)).getSourceDescriptionForAckAndVerify(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetPerformSiteDescriptionForAckAndVerify() throws IOException, InterruptedException {
        when(patientService.getSiteDescriptionForAckAndVerify(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(new HashMap<>());

        ResponseEntity<Map<String, Object>> response = patientController.getPerformSiteDescriptionForAckAndVerify("performSiteCode", "sectionCode", "facilityId", "languageId", "userId");

        assertNotNull(response);
        assertNotNull(response.getBody());
        verify(patientService, times(1)).getSiteDescriptionForAckAndVerify(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetEncounterByEpisodeId() {
        String facilityId = "FAC123";
        String patientId = "PAT456";
        String languageId = "EN";
        String episodeId = "EPI789";
        String sectionCode = "SC01";
        int page = 0;
        int size = 10;
        String sort = "patientId,asc";

        Map<String, Object> mockEncounterDetails = new HashMap<>();
        mockEncounterDetails.put("encounterId", "ENC001");
        mockEncounterDetails.put("status", "active");

        when(patientService.getEncounterByEpisodeId(
                eq(facilityId), eq(patientId), eq(languageId), eq(episodeId), any(Pageable.class), eq(sectionCode)))
                .thenReturn(mockEncounterDetails);

        ResponseEntity<Map<String, Object>> response = patientController.getEncounterByEpisodeId(
                facilityId, patientId, languageId, episodeId, sectionCode, page, size, sort);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("ENC001", response.getBody().get("encounterId"));
        assertEquals("active", response.getBody().get("status"));

        verify(patientService, times(1)).getEncounterByEpisodeId(
                eq(facilityId), eq(patientId), eq(languageId), eq(episodeId), any(Pageable.class), eq(sectionCode));
    }

    @Test
    void testGetPatientDetailsResult() {
        String specimenNo = "SPEC123";
        String facilityId = "FAC001";
        String languageId = "EN";
        String defaultFacilityId = "DEF001";
        String userId = "USER01";
        String sectionCode = "SEC01";

        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("resultKey", "resultValue");

        when(patientService.processResultBlock(
                eq(specimenNo),
                eq(facilityId),
                eq(languageId),
                eq(defaultFacilityId),
                eq(userId),
                eq(sectionCode)
        )).thenReturn(mockResult);

        ResponseEntity<Map<String, Object>> response = patientController.getPatientDetailsResult(
                specimenNo, facilityId, languageId, defaultFacilityId, userId, sectionCode);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("resultValue", response.getBody().get("resultKey"));

        verify(patientService, times(1)).processResultBlock(
                eq(specimenNo),
                eq(facilityId),
                eq(languageId),
                eq(defaultFacilityId),
                eq(userId),
                eq(sectionCode)
        );
    }

    @Test
    void testGetClinicalCommentsDescription() {
        String specimenNo = "SPEC123";
        String facilityId = "FAC001";

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("comment", "Sample clinical comment");

        when(patientService.getClinicalCommentsDescription(specimenNo, facilityId)).thenReturn(mockResponse);

        assertAll(
                () -> {
                    ResponseEntity<Map<String, Object>> response = patientController.getClinicalCommentsDescription(specimenNo, facilityId);
                    assertNotNull(response);
                    assertEquals(HttpStatus.OK, response.getStatusCode());
                    assertEquals("Sample clinical comment", response.getBody().get("comment"));
                    verify(patientService, times(1)).getClinicalCommentsDescription(specimenNo, facilityId);
                },
                () -> {
                    String blankSpecimenNo = "  ";
                    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
                        patientController.getClinicalCommentsDescription(blankSpecimenNo, facilityId);
                    });
                    assertEquals("Specimen No cannot be null or blank.", exception.getMessage());
                }
        );
    }

    @Test
    void testGetTotalDaysFromDOB() {
        String patientId = "patient123";
        String expectedDays = "12345";

        when(patientService.getTotalDaysFromDOB(patientId)).thenReturn(expectedDays);

        ResponseEntity<String> response = patientController.getTotalDaysFromDOB(patientId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedDays, response.getBody());
        verify(patientService, times(1)).getTotalDaysFromDOB(patientId);
    }

    @Test
    void testGetTotalDaysAndGenderFromDOB() {
        String patientId = "patient123";
        Map<String, Object> mockResponse = Map.of(
                "totalDays", 12345,
                "gender", "Male"
        );

        when(patientService.getTotalDaysFromDob(patientId)).thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = patientController.getTotalDaysAndGenderFromDOB(patientId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
        verify(patientService, times(1)).getTotalDaysFromDob(patientId);

        List<String> invalidPatientIds = Arrays.asList(null, "", "   ");

        for (String invalidId : invalidPatientIds) {
            Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
                patientController.getTotalDaysAndGenderFromDOB(invalidId);
            });
            assertTrue(exception.getMessage().contains("Patient Id cannot be null or blank"));
        }
    }

    @Test
    void testGetBtSectionCode() {
        String expectedSectionCode = "B";

        when(patientService.getBtSectionCode()).thenReturn(expectedSectionCode);

        String result = patientController.getBtSectionCode();

        assertNotNull(result);
        assertEquals(expectedSectionCode, result);

        verify(patientService, times(1)).getBtSectionCode();
    }

    @Test
    void testGetBloodRhesusAntibody() {
        BloodTestDTO mockDto = new BloodTestDTO();

        when(patientService.getBloodRhesusAntibody()).thenReturn(mockDto);

        BloodTestDTO result = patientController.getBloodRhesusAntibody();

        assertNotNull(result);
        assertEquals(mockDto, result);

        verify(patientService, times(1)).getBloodRhesusAntibody();
    }

    @Test
    void testGetPatientChart() {
        String patientId = "patient1";
        String respId = "resp1";
        String facilityId = "fac1";
        String encounterId = "enc1";
        String episodeType = "episode1";
        String loginUser = "user1";
        String wsNo = "ws1";
        String specimenNo = "specimen1";
        String langId = "en";
        String sectionCode = "section1";

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("key", "value");

        when(patientService.getPatientChart(patientId, respId, facilityId, encounterId, episodeType, loginUser, wsNo, specimenNo, langId, sectionCode))
                .thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = patientController.getPatientChart(
                patientId, respId, facilityId, encounterId, episodeType, loginUser, wsNo, specimenNo, langId, sectionCode);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());

        verify(patientService, times(1)).getPatientChart(patientId, respId, facilityId, encounterId, episodeType, loginUser, wsNo, specimenNo, langId, sectionCode);
    }

    @Test
    void testGetTotalDaysOfFromDOB() throws IOException, InterruptedException {
        String patientId = "patient123";
        String expectedTotalDays = "1500";

        when(patientService.getTotalDaysOfFromDOB(patientId)).thenReturn(expectedTotalDays);

        ResponseEntity<String> response = patientController.getTotalDaysOfFromDOB(patientId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedTotalDays, response.getBody());

        verify(patientService, times(1)).getTotalDaysOfFromDOB(patientId);
    }

    @Test
    void testGetConsultantDescription() {
        String consultantCode = "consultant123";
        String sourceCode = "sourceX";
        String episodeType = "episodeY";
        String facilityId = "facilityZ";
        String languageId = "en";

        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("description", "Dr. Smith");

        when(patientService.getConsultantDescription(consultantCode, sourceCode, episodeType, facilityId, languageId))
                .thenReturn(expectedMap);

        ResponseEntity<Map<String, String>> response = patientController.getConsultantDescription(
                consultantCode, sourceCode, episodeType, facilityId, languageId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedMap, response.getBody());

        verify(patientService, times(1))
                .getConsultantDescription(consultantCode, sourceCode, episodeType, facilityId, languageId);
    }

    @Test
    void testInsertBloodRhesDonorTest() throws IOException, InterruptedException {
        String facilityId = "facility1";
        String languageId = "en";
        String sectionCode = "sectionA";
        String specimenNumber = "spec123";
        String patientId = "patientX";
        String userId = "userY";
        String wsNo = "ws789";

        doNothing().when(patientService).insertBloodRhesDonorTest(
                facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);

        ResponseEntity<Void> response = patientController.insertBloodRhesDonorTest(
                facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(patientService, times(1)).insertBloodRhesDonorTest(
                facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);
    }
}