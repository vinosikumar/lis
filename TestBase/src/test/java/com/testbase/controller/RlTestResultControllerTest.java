package com.testbase.controller;

import com.emlis.common.constant.CommonVariables;
import com.testbase.dto.CheckResultCommentDTO;
import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestResultDTO;
import com.testbase.model.RlTestResult;
import com.testbase.model.compositeKey.RlTestResultForId;
import com.testbase.service.RlTestResultService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RlTestResultControllerTest {

    @Mock
    private RlTestResultService rlTestResultService;

    @InjectMocks
    private RlTestResultController rlTestResultController;

    private RlTestResultDTO sampleTestResultDTO;
    private RlTestResult sampleTestResult;
    private static final String VALID_TEST_CODE = "TEST001";
    private static final String VALID_SPECIMEN_NUMBER = "SPEC001";
    private static final String VALID_FACILITY_ID = "FAC001";
    private static final String VALID_PATIENT_ID = "PAT001";
    private static final String VALID_SEX = "M";
    private static final String VALID_AGE = "30";
    private static final String VALID_GROUP_TEST_CODE = "GT001";
    private static final String VALID_LANGUAGE_ID = "LANG001";

    @BeforeEach
    void setUp() {
        sampleTestResultDTO = new RlTestResultDTO();
        sampleTestResultDTO.setTestCode(VALID_TEST_CODE);
        sampleTestResultDTO.setSpecimenNo(1L);
        sampleTestResultDTO.setPatientId(VALID_PATIENT_ID);
        sampleTestResultDTO.setGroupTestCode(VALID_GROUP_TEST_CODE);
        sampleTestResultDTO.setOperatingFacilityId(VALID_FACILITY_ID);

        RlTestResultForId id = new RlTestResultForId();
        id.setTestCode(VALID_TEST_CODE);
        id.setSpecimenNo(1L);
        id.setPatientId(VALID_PATIENT_ID);
        id.setGroupTestCode(VALID_GROUP_TEST_CODE);
        id.setOperatingFacilityId(VALID_FACILITY_ID);

        sampleTestResult = new RlTestResult();
        sampleTestResult.setId(id);
    }

    @Test
    void createRLTestResult_ValidData_ReturnsCreatedResult() {
        when(rlTestResultService.create(any(RlTestResultDTO.class))).thenReturn(sampleTestResultDTO);

        ResponseEntity<RlTestResultDTO> response = rlTestResultController.createRLTestResult(sampleTestResultDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(VALID_TEST_CODE, response.getBody().getTestCode());
        verify(rlTestResultService).create(any(RlTestResultDTO.class));
    }

    @Test
    void getAllRLTestResults_ReturnsListOfResults() {
        List<RlTestResultDTO> expectedResults = Collections.singletonList(sampleTestResultDTO);
        when(rlTestResultService.findAll()).thenReturn(expectedResults);

        Iterable<RlTestResultDTO> results = rlTestResultController.getAllRLTestResults();

        assertNotNull(results);
        List<RlTestResultDTO> resultList = new ArrayList<>();
        results.forEach(resultList::add);
        assertEquals(1, resultList.size());
        assertEquals(VALID_TEST_CODE, resultList.get(0).getTestCode());
        verify(rlTestResultService).findAll();
    }

    @Test
    void getTestDetailsForEyeIcon_ValidParameters_ReturnsTestDetails() throws IOException, InterruptedException {
        TestResultDTO expectedResult = new TestResultDTO();
        when(rlTestResultService.getTestDetailsForEyeIcon(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedResult);

        ResponseEntity<TestResultDTO> response = rlTestResultController.getTestDetailsForEyeIcon(
                VALID_TEST_CODE, VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID,
                VALID_SEX, VALID_AGE, VALID_GROUP_TEST_CODE, VALID_LANGUAGE_ID);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(rlTestResultService).getTestDetailsForEyeIcon(
                VALID_TEST_CODE, VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID,
                VALID_SEX, VALID_AGE, VALID_GROUP_TEST_CODE, VALID_LANGUAGE_ID);
    }

    @Test
    void getPreviousTestDetails_ValidParameters_ReturnsPreviousDetails() {
        List<Map<String, Object>> expectedResults = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        result.put("testCode", VALID_TEST_CODE);
        result.put("groupTestCode", VALID_GROUP_TEST_CODE);
        result.put("numericPrefix", "prefix");
        result.put("numericResult", "123.45");
        result.put("commentResultDescription", "Test Description");
        result.put("commentResultCode", "CODE1");
        result.put("techStatus", "Y");
        result.put("deltaStatus", "N");
        result.put("qualityStatus", "Y");
        result.put("commentStatus", "N");
        result.put("resultStatus", "Y");
        result.put("pathStatus", "N");
        result.put("sectionCode", "SEC001");
        result.put("isCommentEnable", "Y");
        expectedResults.add(result);

        when(rlTestResultService.getPreviousTestResultDetails(
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expectedResults);

        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "asc");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(VALID_TEST_CODE, response.getBody().get(0).get("testCode"));
        verify(rlTestResultService).getPreviousTestResultDetails(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "asc");
    }

    @Test
    void getPreviousTestDetails_EmptyParameters_ReturnsBadRequest() {
        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                "", "", "", "asc");

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().get(0).containsKey("error"));
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_InvalidSortDirection_ReturnsBadRequest() {
        ResponseEntity<Map<String, Object>> response = rlTestResultController.getPreviousTestDetailCommentsByTestCode(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "invalid", VALID_TEST_CODE);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("error"));
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_EmptyParameters_ReturnsBadRequest() {
        ResponseEntity<Map<String, Object>> response = rlTestResultController.getPreviousTestDetailCommentsByTestCode(
                "", "", "", "asc", VALID_TEST_CODE);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("error"));
    }

    @Test
    void getTestResultByTestCode_ValidCode_ReturnsTestResult() {
        when(rlTestResultService.getTestResultTestCode(anyString())).thenReturn(sampleTestResult);

        RlTestResult result = rlTestResultController.getTestResultByTestCode(VALID_TEST_CODE);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(VALID_TEST_CODE, result.getId().getTestCode());
        verify(rlTestResultService).getTestResultTestCode(VALID_TEST_CODE);
    }

    @Test
    void checkNumericResult_ValidParameters_ReturnsResult() {
        String expectedResult = "123.45";
        when(rlTestResultService.checkNumericResult(anyString(), anyString(), anyString()))
                .thenReturn(expectedResult);

        String result = rlTestResultController.checkNumericResult(VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID, VALID_TEST_CODE);

        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(rlTestResultService).checkNumericResult(VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID, VALID_TEST_CODE);
    }

    @Test
    void checkResultComments_ValidParameters_ReturnsComments() {
        CheckResultCommentDTO expectedResult = new CheckResultCommentDTO();
        when(rlTestResultService.checkResultComments(anyString(), anyString(), anyString()))
                .thenReturn(expectedResult);

        CheckResultCommentDTO result = rlTestResultController.checkResultComments(VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID, VALID_TEST_CODE);

        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(rlTestResultService).checkResultComments(VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID, VALID_TEST_CODE);
    }

    @Test
    void getValidTestResults_ValidSpecimenNo_ReturnsTestResults() {
        List<RlTestResult> expectedResults = Collections.singletonList(sampleTestResult);
        when(rlTestResultService.getValidTestResultsBySpecimenNo(anyLong())).thenReturn(expectedResults);

        ResponseEntity<List<RlTestResult>> response = rlTestResultController.getValidTestResults(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(VALID_TEST_CODE, response.getBody().get(0).getId().getTestCode());
        verify(rlTestResultService).getValidTestResultsBySpecimenNo(1L);
    }

    @Test
    void getCount_ValidParameters_ReturnsCount() {
        String bloodGroup = "A+";
        int expectedCount = 5;
        when(rlTestResultService.getCountFromRlTestResult(anyString(), anyString(), anyString()))
                .thenReturn(expectedCount);

        ResponseEntity<Integer> response = rlTestResultController.getCount(VALID_SPECIMEN_NUMBER, bloodGroup, VALID_FACILITY_ID);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedCount, response.getBody());
        verify(rlTestResultService).getCountFromRlTestResult(VALID_FACILITY_ID, VALID_SPECIMEN_NUMBER, bloodGroup);
    }
    @Test
    void testGetPreviousTestDetailCommentsByTestCode_Success() {
        // Arrange
        String specimenNumber = "SP001";
        String patientId = "PAT001";
        String facilityId = "FAC001";
        String sortDirection = "ASC";
        String testCode = "TC001";

        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("comment", "Test passed");
        List<Map<String, Object>> mockList = List.of(mockResult);

        when(rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                specimenNumber, patientId, facilityId, sortDirection.toLowerCase(), testCode))
                .thenReturn(mockList);

        // Act
        ResponseEntity<?> response = rlTestResultController.getPreviousTestDetailCommentsByTestCode(
                specimenNumber, patientId, facilityId, sortDirection, testCode);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof Map);

        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertTrue(responseBody.containsKey("value"));
        assertEquals(mockList, responseBody.get("value"));
    }
    @Test
    void getTestResultByTestCode_ReturnsNull() {
        when(rlTestResultService.getTestResultTestCode(anyString())).thenReturn(null);

        RlTestResult result = rlTestResultController.getTestResultByTestCode(VALID_TEST_CODE);

        assertNull(result);
    }

    @Test
    void checkNumericResult_ServiceReturnsNull() {
        when(rlTestResultService.checkNumericResult(anyString(), anyString(), anyString()))
                .thenReturn(null);

        String result = rlTestResultController.checkNumericResult(VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID, VALID_TEST_CODE);

        assertNull(result);
    }

    @Test
    void checkResultComments_ServiceReturnsNull() {
        when(rlTestResultService.checkResultComments(anyString(), anyString(), anyString()))
                .thenReturn(null);

        CheckResultCommentDTO result = rlTestResultController.checkResultComments(
                VALID_SPECIMEN_NUMBER, VALID_FACILITY_ID, VALID_TEST_CODE);

        assertNull(result);
    }

    @Test
    void getValidTestResults_NoResults_ReturnsEmptyList() {
        when(rlTestResultService.getValidTestResultsBySpecimenNo(anyLong())).thenReturn(Collections.emptyList());

        ResponseEntity<List<RlTestResult>> response = rlTestResultController.getValidTestResults(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getPreviousTestDetails_InvalidSortDirectionStillProcesses() {
        List<Map<String, Object>> expected = new ArrayList<>();
        when(rlTestResultService.getPreviousTestResultDetails(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(expected);

        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "unexpected");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    @Test
    void getPreviousTestDetails_BlankSpecimenNumber_ReturnsBadRequest() {
        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                "", VALID_PATIENT_ID, VALID_FACILITY_ID, "asc");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_AscSortDirection_ReturnsOk() {
        when(rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                any(), any(), any(), any(), any())).thenReturn(List.of());

        ResponseEntity<Map<String, Object>> response = rlTestResultController.getPreviousTestDetailCommentsByTestCode(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "asc", VALID_TEST_CODE);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_DescSortDirection_ReturnsOk() {
        when(rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                any(), any(), any(), any(), any())).thenReturn(List.of());

        ResponseEntity<Map<String, Object>> response = rlTestResultController.getPreviousTestDetailCommentsByTestCode(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "desc", VALID_TEST_CODE);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getPreviousTestDetails_BlankPatientId_ReturnsBadRequest() {
        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                VALID_SPECIMEN_NUMBER, " ", VALID_FACILITY_ID, "asc");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void getPreviousTestDetails_BlankFacilityId_ReturnsBadRequest() {
        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, " ", "asc");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void getPreviousTestDetails_AllValid_ReturnsOK() {
        List<Map<String, Object>> mockList = List.of(Map.of("testCode", "TC01"));
        when(rlTestResultService.getPreviousTestResultDetails(any(), any(), any(), any()))
                .thenReturn(mockList);

        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, VALID_FACILITY_ID, "asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockList, response.getBody());
    }

    @Test
    void getPreviousTestDetails_AllFieldsValid_ReturnsOk() {
        List<Map<String, Object>> mockResults = List.of(Map.of("key", "value"));
        when(rlTestResultService.getPreviousTestResultDetails(any(), any(), any(), any()))
                .thenReturn(mockResults);

        ResponseEntity<List<Map<String, Object>>> response =
                rlTestResultController.getPreviousTestDetails("SPEC001", "PAT001", "FAC001", "asc");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResults, response.getBody());
    }


    @Test
    void getPreviousTestDetailCommentsByTestCode_BlankPatientId_ReturnsBadRequest() {
        ResponseEntity<Map<String, Object>> response = rlTestResultController
                .getPreviousTestDetailCommentsByTestCode(VALID_SPECIMEN_NUMBER, " ", VALID_FACILITY_ID, "asc", VALID_TEST_CODE);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_BlankSpecimenNumber_ReturnsBadRequest() {
        ResponseEntity<Map<String, Object>> response = rlTestResultController
                .getPreviousTestDetailCommentsByTestCode(" ", VALID_PATIENT_ID, VALID_FACILITY_ID, "asc", VALID_TEST_CODE);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_BlankFacilityId_ReturnsBadRequest() {
        ResponseEntity<Map<String, Object>> response = rlTestResultController
                .getPreviousTestDetailCommentsByTestCode(VALID_SPECIMEN_NUMBER, VALID_PATIENT_ID, " ", "asc", VALID_TEST_CODE);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("error"));
    }

    @Test
    void getPreviousTestDetails_BlankParameters_ReturnsBadRequestWithErrorMessage() {
        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                " ", " ", " ", "asc");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());

        Map<String, Object> firstErrorMap = response.getBody().get(0);
        assertTrue(firstErrorMap.containsKey("error"));
        assertEquals("specimenNumber, patientId, and facilityId are required and cannot be empty",
                firstErrorMap.get("error"));
    }

    @Test
    void getPreviousTestDetailCommentsByTestCode_BlankParameters_ReturnsBadRequestWithErrorMessage() {
        ResponseEntity<Map<String, Object>> response = rlTestResultController.getPreviousTestDetailCommentsByTestCode(
                " ", " ", " ", "asc", VALID_TEST_CODE);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("error"));
        assertEquals("specimenNumber, patientId, and facilityId are required and cannot be empty",
                response.getBody().get("error"));
    }
    @Test
    void getPreviousTestDetails_BlankSpecimenNumber_ReturnsBadRequestWithErrorMessage() {
        ResponseEntity<List<Map<String, Object>>> response = rlTestResultController.getPreviousTestDetails(
                " ", VALID_PATIENT_ID, VALID_FACILITY_ID, "asc");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        Map<String, Object> firstErrorMap = response.getBody().get(0);
        assertTrue(firstErrorMap.containsKey("error"));
        assertEquals("specimenNumber, patientId, and facilityId are required and cannot be empty",
                firstErrorMap.get("error"));
    }

    @Test
    void GIVEN_addedAtNull_WHEN_createRLTestResult_THEN_defaultAddedAtSet() {
        sampleTestResultDTO.setAddedAtWsNo(null);
        sampleTestResultDTO.setModifiedAtWsNo("WS002");

        RlTestResultDTO expected = new RlTestResultDTO();
        expected.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        expected.setModifiedAtWsNo("WS002");

        when(rlTestResultService.create(any())).thenReturn(expected);

        ResponseEntity<RlTestResultDTO> response = rlTestResultController.createRLTestResult(sampleTestResultDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(CommonVariables.DEFAULT_WS_NO, response.getBody().getAddedAtWsNo());
        assertEquals("WS002", response.getBody().getModifiedAtWsNo());
    }

    @Test
    void GIVEN_modifiedAtNull_WHEN_createRLTestResult_THEN_defaultModifiedAtSet() {
        sampleTestResultDTO.setAddedAtWsNo("WS001");
        sampleTestResultDTO.setModifiedAtWsNo(null);

        RlTestResultDTO expected = new RlTestResultDTO();
        expected.setAddedAtWsNo("WS001");
        expected.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);

        when(rlTestResultService.create(any())).thenReturn(expected);

        ResponseEntity<RlTestResultDTO> response = rlTestResultController.createRLTestResult(sampleTestResultDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("WS001", response.getBody().getAddedAtWsNo());
        assertEquals(CommonVariables.DEFAULT_WS_NO, response.getBody().getModifiedAtWsNo());
    }

    @Test
    void GIVEN_bothPresent_WHEN_createRLTestResult_THEN_noDefaultSet() {
        sampleTestResultDTO.setAddedAtWsNo("WS001");
        sampleTestResultDTO.setModifiedAtWsNo("WS002");

        when(rlTestResultService.create(any())).thenReturn(sampleTestResultDTO);

        ResponseEntity<RlTestResultDTO> response = rlTestResultController.createRLTestResult(sampleTestResultDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("WS001", response.getBody().getAddedAtWsNo());
        assertEquals("WS002", response.getBody().getModifiedAtWsNo());
    }

}
