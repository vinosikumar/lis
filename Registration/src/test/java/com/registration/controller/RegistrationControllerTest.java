package com.registration.controller;

import com.emlis.common.constant.CommonVariables;
import com.registration.constant.Defaultvalues;
import com.registration.dto.*;
import com.registration.exception.BusinessException;
import com.registration.exception.InvalidInputException;
import com.registration.exception.ResourceNotFoundException;
import com.registration.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationControllerTest {

    @Mock
    private RegistrationService registrationService;

    @Mock
    private PostFormsCommitService postFormsCommitService;

    @Mock
    private PopulateOrderTestService populateOrderTestService;

    @Mock
    private PreInsertDetailBlock preInsertDetailBlock;


    @Mock
    private InsertReflexTestService insertReflexTestService;

    @InjectMocks
    private RegistrationController registrationController;

    private SubmitRegistrationRequestDTO registrationRequest;
    private PrintLabelRequestDTO printLabelRequest;
    private TestCodesDTO testCode;

    @BeforeEach
    void setUp() {
        testCode = new TestCodesDTO();
        testCode.setTestCode("GTT");

        registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setSpecimenNo("12345");
        registrationRequest.setTestCode(List.of(testCode));
        registrationRequest.setSectionCode("LAB");
        registrationRequest.setOperatingFacilityId("FAC1");
        registrationRequest.setApplicationVersion("1.0");
        registrationRequest.setUser("USER1");
        registrationRequest.setSpecRecdDateTime("2023-01-01T10:00");
        registrationRequest.setSpecColltdDateTime("2023-01-01T09:00");
        registrationRequest.setSpecRegdDateTime("2023-01-01T11:00");

        printLabelRequest = new PrintLabelRequestDTO();
        printLabelRequest.setSpecimenNo("12345");
        printLabelRequest.setFacilityId("FAC1");
        printLabelRequest.setLanguageId("EN");
        printLabelRequest.setUserId("USER1");
        printLabelRequest.setSourceCode("SRC1");
        printLabelRequest.setSourceType("TYPE1");
        printLabelRequest.setTestCodes(List.of(testCode));
        printLabelRequest.setSectionCode("LAB");
    }

    // Test cases for searchBySpecimenNo
    @Test
    void searchBySpecimenNo_Success() throws IOException, InterruptedException {
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("specimenNo", "12345");

        when(registrationService.getRegistrationDetails(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = registrationController.searchBySpecimenNo(
                "12345", "FAC1", "1.0", "EN", "USER1", "FORM1", CommonVariables.DEFAULT_WS_NO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
    }

    @Test
    void searchBySpecimenNo_InvalidSpecimenNo() {
        assertThrows(InvalidInputException.class, () ->
                registrationController.searchBySpecimenNo(null, "FAC1", "1.0", "EN", "USER1", "FORM1", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void searchBySpecimenNo_InvalidFacilityId() {
        assertThrows(InvalidInputException.class, () ->
                registrationController.searchBySpecimenNo("12345", null, "1.0", "EN", "USER1", "FORM1", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void searchBySpecimenNo_EmptyResponse() throws IOException, InterruptedException {
        when(registrationService.getRegistrationDetails(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new HashMap<>());

        assertThrows(InvalidInputException.class, () ->
                registrationController.searchBySpecimenNo("12345", "FAC1", "1.0", "EN", "USER1", "FORM1", CommonVariables.DEFAULT_WS_NO));
    }

    // Test cases for searchBySpecimenNoAck
    @Test
    void searchBySpecimenNoAck_Success() throws IOException, InterruptedException {
        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("specimenNo", "12345");

        when(registrationService.getRegistrationDetailsAck(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = registrationController.searchBySpecimenNoAck(
                "12345", "FAC1", "1.0", "EN", "FORM1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
    }

    @Test
    void searchBySpecimenNoAck_ResourceNotFound() throws IOException, InterruptedException {
        when(registrationService.getRegistrationDetailsAck(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new HashMap<>());

        assertThrows(ResourceNotFoundException.class, () ->
                registrationController.searchBySpecimenNoAck("12345", "FAC1", "1.0", "EN", "FORM1"));
    }

    // Test cases for submitRegistration
    @Test
    void submitRegistration_Success() throws IOException, InterruptedException, ParseException {
        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("alert", "Success");

        when(registrationService.postCommitValidation(any(), anyString())).thenReturn(alertMap);
        when(registrationService.commitFormProc(any(), anyString())).thenReturn(registrationRequest);

        ResponseEntity<Map<String, Object>> response = registrationController.submitRegistration(registrationRequest, "EN");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().containsKey("value"));
    }

    @Test
    void submitRegistration_InvalidDates() throws ParseException {
        registrationRequest.setSpecRecdDateTime("2023-01-01T09:00");
        registrationRequest.setSpecColltdDateTime("2023-01-01T10:00");

        doThrow(new InvalidInputException("400", "Invalid dates")).when(registrationService)
                .validatespecRecDates(anyString(), anyString(), anyString());

        assertThrows(InvalidInputException.class, () ->
                registrationController.submitRegistration(registrationRequest, "EN"));
    }

    // Test cases for getAllSpecimensForAcknowledgeAndVerify
    @Test
    void getAllSpecimensForAcknowledgeAndVerify_Success() throws IOException, InterruptedException, ParseException {
        List<Map<String, Object>> expectedList = List.of(new HashMap<>());

        when(registrationService.getAllSpecimensForAcknowledgeAndVerify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(expectedList);

        ResponseEntity<List<Map<String, Object>>> response = registrationController.getAllSpecimensForAcknowledgeAndVerify(
                "FAC1", "USER1", "LAB", "SITE1", "EN", 0, 10, "specimenNo,asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
    }

    // Test cases for getSpecimenDescription
    @Test
    void getSpecimenDescription_Success() {
        when(registrationService.getSpecimenDescription(anyString(), anyString())).thenReturn("Blood Sample");

        String result = registrationController.getSpecimenDescription("BLD", "EN");
        assertEquals("Blood Sample", result);
    }

    // Test cases for getPreviousDateForPatient
    @Test
    void getPreviousDateForPatient_Success() {
        List<Map<String, String>> expectedList = List.of(new HashMap<>());

        when(registrationService.getPreviousDateForPatient(anyString(), anyString(), anyString(), anyString(), any()))
                .thenReturn(expectedList);

        ResponseEntity<List<Map<String, String>>> response = registrationController.getPreviousDateForPatient(
                "PAT1", "12345", "FAC1", "LAB", LocalDateTime.now());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
    }

    // Test cases for getSpecimenDetailsForResultEntry
    @Test
    void getSpecimenDetailsForResultEntry_Success() {
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("specimenNo", "12345");

        when(registrationService.getSpecimenDetailsForResultEntry(anyLong())).thenReturn(expectedMap);

        ResponseEntity<Map<String, String>> response = registrationController.getSpecimenDetailsForResultEntry(12345L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedMap, response.getBody());
    }

    // Test cases for getRequestDetailStatus
    @Test
    void getRequestDetailStatus_Success() {
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("status", "COMPLETED");

        when(registrationService.getRequestDetailStatus(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedMap);

        ResponseEntity<Map<String, String>> response = registrationController.getRequestDetailStatus(
                "12345", "PAT1", "TEST1", "FAC1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedMap, response.getBody());
    }

    // Test cases for populateOrderTests
    @Test
    void populateOrderTests_Success() throws IOException, InterruptedException {
        List<Map<String, Object>> expectedList = List.of(new HashMap<>());

        when(populateOrderTestService.populateOrderTests(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedList);

        ResponseEntity<List<Map<String, Object>>> response = registrationController.populateOrderTests(
                "ORD1", "TYPE1", "LAB", "EN", "FAC1", "1.0", "TEST1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
    }

    // Test cases for checkPromtResultAndDateStatus
    @Test
    void checkPromtResultAndDateStatus_Success() {
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("status", "VALID");

        when(registrationService.checkPromtResultAndDateStatus(anyString(), anyString(), anyString()))
                .thenReturn(expectedMap);

        ResponseEntity<Map<String, String>> response = registrationController.checkPromtResultAndDateStatus(
                "TEST1", "EN", "100");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedMap, response.getBody());
    }

    // Test cases for validatePerformSite
    @Test
    void validatePerformSite_Success() throws IOException, InterruptedException {
        ResponseEntity<String> response = registrationController.validatePerformSite(
                "FAC1", "EN", "LAB", "SITE1", "USER1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void validatePerformSite_NullSiteCode() throws IOException, InterruptedException {
        ResponseEntity<String> response = registrationController.validatePerformSite(
                "FAC1", "EN", "LAB", null, "USER1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    // Test cases for updateOrderLineBilledYn
    @Test
    void updateOrderLineBilledYn_Success() {
        when(insertReflexTestService.updateOrderLineBilledYn(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Success");

        ResponseEntity<String> response = registrationController.updateOrderLineBilledYn(
                "ORD1", "TYPE1", "TEST1", "Y", "STAT", "1.0");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success", response.getBody());
    }

    // Test cases for getPreviousDate
    @Test
    void getPreviousDate_Success() {
        List<Map<String, String>> expectedList = List.of(new HashMap<>());

        when(registrationService.previousDate(anyString(), anyString(), anyString(), any()))
                .thenReturn(expectedList);

        ResponseEntity<List<Map<String, String>>> response = registrationController.getPreviousDate(
                "PAT1", "12345", "LAB", LocalDateTime.now());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
    }

    // Test cases for getSpecimenTypeDesc
    @Test
    void getSpecimenTypeDesc_Success() {
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("description", "Blood Sample");

        when(registrationService.getSpecimenTypeDesc(anyString(), anyString()))
                .thenReturn(expectedMap);

        ResponseEntity<Map<String, Object>> response = registrationController.getSpecimenTypeDesc("BLD", "EN");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedMap, response.getBody());
    }

    // Test cases for printLabel
    @Test
    void printLabel_Success() throws IOException, InterruptedException {
        when(registrationService.runC(anyString(), anyString(), anyInt(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Label printed");

        ResponseEntity<String> response = registrationController.printLabel(printLabelRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Label printed", response.getBody());
    }

    @Test
    void printLabel_InvalidSpecimenNo() {
        printLabelRequest.setSpecimenNo(null);

        assertThrows(BusinessException.class, () ->
                registrationController.printLabel(printLabelRequest));
    }

    @Test
    void printLabel_InvalidFacilityId() {
        printLabelRequest.setFacilityId(null);

        assertThrows(BusinessException.class, () ->
                registrationController.printLabel(printLabelRequest));
    }

    @Test
    void printLabel_InvalidLanguageId() {
        printLabelRequest.setLanguageId(null);

        assertThrows(BusinessException.class, () ->
                registrationController.printLabel(printLabelRequest));
    }

    @Test
    void printLabel_InvalidUserId() {
        printLabelRequest.setUserId(null);

        assertThrows(BusinessException.class, () ->
                registrationController.printLabel(printLabelRequest));
    }

    @Test
    void printLabel_InvalidSectionCode() {
        printLabelRequest.setSectionCode(null);

        assertThrows(BusinessException.class, () ->
                registrationController.printLabel(printLabelRequest));
    }

    // Test for date reformatting helper method
    @Test
    void testReformatDate() {
        String isoDate = "2023-01-01T10:00";
        String expected = "01/01/2023 10:00";

        String result = registrationController.reformat(isoDate);
        assertEquals(expected, result);
    }
    @Test
    void submitRegistration_WithNullDates() throws IOException, InterruptedException, ParseException {
        registrationRequest.setSpecRecdDateTime(null);
        registrationRequest.setSpecColltdDateTime(null);
        registrationRequest.setSpecRegdDateTime(null);

        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("alert", "Success");

        when(registrationService.postCommitValidation(any(), anyString())).thenReturn(alertMap);
        when(registrationService.commitFormProc(any(), anyString())).thenReturn(registrationRequest);

        ResponseEntity<Map<String, Object>> response = registrationController.submitRegistration(registrationRequest, "EN");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test
    void submitRegistration_WithEmptyTestCodes() throws IOException, InterruptedException, ParseException {
        registrationRequest.setTestCode(Collections.emptyList());

        Map<String, Object> alertMap = new HashMap<>();
        alertMap.put("alert", "Success");

        when(registrationService.postCommitValidation(any(), anyString())).thenReturn(alertMap);
        when(registrationService.commitFormProc(any(), anyString())).thenReturn(registrationRequest);

        ResponseEntity<Map<String, Object>> response = registrationController.submitRegistration(registrationRequest, "EN");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test
    void printLabel_WithNullTestCodes() throws IOException, InterruptedException {
        printLabelRequest.setTestCodes(null);

        when(registrationService.runC(anyString(), anyString(), anyInt(), isNull(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Label printed");

        ResponseEntity<String> response = registrationController.printLabel(printLabelRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Label printed", response.getBody());
    }

    @Test
    void getAllSpecimensForAcknowledgeAndVerify_WithDescSort() throws IOException, InterruptedException, ParseException {
        List<Map<String, Object>> expectedList = List.of(new HashMap<>());

        when(registrationService.getAllSpecimensForAcknowledgeAndVerify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(expectedList);

        ResponseEntity<List<Map<String, Object>>> response = registrationController.getAllSpecimensForAcknowledgeAndVerify(
                "FAC1", "USER1", "LAB", "SITE1", "EN", 0, 10, "specimenNo,desc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
    }
    @Test
    void getAllSpecimensForAcknowledgeAndVerify_WithDefaultSort() throws IOException, InterruptedException, ParseException {
        List<Map<String, Object>> expectedList = List.of(new HashMap<>());

        when(registrationService.getAllSpecimensForAcknowledgeAndVerify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(expectedList);

        ResponseEntity<List<Map<String, Object>>> response = registrationController.getAllSpecimensForAcknowledgeAndVerify(
                "FAC1", "USER1", "LAB", "SITE1", "EN", 0, 10, "specimenNo");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
    }
}