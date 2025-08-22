package com.testbase.controller;

import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestCodeDTO;
import com.testbase.dto.TestCodeDescriptionDTO;
import com.testbase.model.RlTestResult;
import com.testbase.service.ProcessDateService;
import com.testbase.service.TestCodeService;
import com.testbase.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestCodeControllerTest {

    @Mock
    private TestCodeService testCodeService;

    @Mock
    private ProcessDateService processDateService;

    @InjectMocks
    private TestCodeController testCodeController;

    private TestCodeDTO testCodeDTO;
    private static final String VALID_TEST_CODE = "TEST001";
    private static final String VALID_SPECIMEN_NO = "SPEC001";
    private static final String VALID_FACILITY_ID = "FAC001";
    private static final String VALID_PATIENT_ID = "PAT001";
    private static final String VALID_SECTION_CODE = "SEC001";

    @BeforeEach
    void setUp() {
        testCodeDTO = new TestCodeDTO();
        testCodeDTO.setTestCode(VALID_TEST_CODE);
        testCodeDTO.setFunction("Y");
        testCodeDTO.setDeriveResult("N");
    }

    @Test
    void createTestCode_ValidData_ReturnsCreatedTestCode() {
        // Arrange
        when(testCodeService.createTestCode(any(TestCodeDTO.class))).thenReturn(testCodeDTO);

        // Act
        ResponseEntity<TestCodeDTO> response = testCodeController.createTestCode(testCodeDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(VALID_TEST_CODE, response.getBody().getTestCode());
        assertEquals("Y", response.getBody().getFunction());
        assertEquals("N", response.getBody().getDeriveResult());
        verify(testCodeService).createTestCode(testCodeDTO);
    }

    @Test
    void updateTestCode_ValidData_ReturnsUpdatedTestCode() {
        // Arrange
        when(testCodeService.updateTestCode(any(TestCodeDTO.class))).thenReturn(testCodeDTO);

        // Act
        ResponseEntity<TestCodeDTO> response = testCodeController.updateTestCode(testCodeDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(VALID_TEST_CODE, response.getBody().getTestCode());
        assertEquals("Y", response.getBody().getFunction());
        assertEquals("N", response.getBody().getDeriveResult());
        verify(testCodeService).updateTestCode(testCodeDTO);
    }

    @Test
    void deleteTestCode_ValidId_ReturnsNoContent() {
        // Act
        ResponseEntity<Void> response = testCodeController.deleteTestCode(VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(testCodeService).deleteTestCode(VALID_TEST_CODE);
    }

    @Test
    void getTestCodeById_ValidId_ReturnsTestCode() {
        // Arrange
        when(testCodeService.getTestCodeById(VALID_TEST_CODE)).thenReturn(testCodeDTO);

        // Act
        ResponseEntity<TestCodeDTO> response = testCodeController.getTestCodeById(VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(VALID_TEST_CODE, response.getBody().getTestCode());
        assertEquals("Y", response.getBody().getFunction());
        assertEquals("N", response.getBody().getDeriveResult());
        verify(testCodeService).getTestCodeById(VALID_TEST_CODE);
    }

    @Test
    void checkForIntervalTests_ValidTestCode_ReturnsStatus() {
        // Arrange
        String expectedStatus = "Y";
        when(testCodeService.checkForIntervalTests(VALID_TEST_CODE)).thenReturn(expectedStatus);

        // Act
        ResponseEntity<String> response = testCodeController.checkForIntervalTests(VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedStatus, response.getBody());
        verify(testCodeService).checkForIntervalTests(VALID_TEST_CODE);
    }

    @Test
    void checkForIntervalTests_NullTestCode_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> testCodeController.checkForIntervalTests(null));
    }

    @Test
    void checkSpecimenRequired_ValidData_ReturnsSpecimenRequiredStatus() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Arrays.asList(VALID_TEST_CODE));
        requestBody.put("sectionCode", VALID_SECTION_CODE);
        String expectedStatus = "Y";
        when(testCodeService.checkSpecimenRequirement(anyList(), anyString())).thenReturn(expectedStatus);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedStatus, response.getBody());
        verify(testCodeService).checkSpecimenRequirement(anyList(), eq(VALID_SECTION_CODE));
    }

    @Test
    void checkSpecimenRequired_InvalidTestCodeType_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", "invalid"); // Not a list
        requestBody.put("sectionCode", VALID_SECTION_CODE);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code must be a list.", response.getBody());
    }

    @Test
    void getInvestigationResult_ValidParameters_ReturnsResults() {
        // Arrange
        List<RlTestResultDTO> expectedResults = Collections.singletonList(new RlTestResultDTO());
        when(testCodeService.getInvestigationResult(VALID_SPECIMEN_NO, VALID_FACILITY_ID)).thenReturn(expectedResults);

        // Act
        ResponseEntity<List<RlTestResultDTO>> response = testCodeController.getInvestigationResult(VALID_SPECIMEN_NO, VALID_FACILITY_ID);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedResults.size(), response.getBody().size());
        verify(testCodeService).getInvestigationResult(VALID_SPECIMEN_NO, VALID_FACILITY_ID);
    }

    @Test
    void getFunctionYnForInvestigationTab_ValidTestCode_ReturnsTestCode() {
        // Arrange
        when(testCodeService.getFunctionYnForInvestigationTab(VALID_TEST_CODE)).thenReturn(testCodeDTO);

        // Act
        ResponseEntity<TestCodeDTO> response = testCodeController.getFunctionYnForInvestigationTab(VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(VALID_TEST_CODE, response.getBody().getTestCode());
        assertEquals("Y", response.getBody().getFunction());
        assertEquals("N", response.getBody().getDeriveResult());
        verify(testCodeService).getFunctionYnForInvestigationTab(VALID_TEST_CODE);
    }

    @Test
    void getTestCodeDesc_ValidTestCode_ReturnsDescription() {
        // Arrange
        TestCodeDescriptionDTO expectedDesc = new TestCodeDescriptionDTO();
        when(testCodeService.getTestCodeDesc(VALID_TEST_CODE)).thenReturn(expectedDesc);

        // Act
        ResponseEntity<TestCodeDescriptionDTO> response = testCodeController.getTestCodeDesc(VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(testCodeService).getTestCodeDesc(VALID_TEST_CODE);
    }

    @Test
    void displayPrevResult_ValidParameters_ReturnsResults() {
        // Arrange
        List<RlTestResult> expectedResults = Collections.singletonList(new RlTestResult());
        when(testCodeService.displayPrevResult(VALID_SPECIMEN_NO, VALID_FACILITY_ID)).thenReturn(expectedResults);

        // Act
        ResponseEntity<List<RlTestResult>> response = testCodeController.displayPrevResult(VALID_SPECIMEN_NO, VALID_FACILITY_ID);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedResults.size(), response.getBody().size());
        verify(testCodeService).displayPrevResult(VALID_SPECIMEN_NO, VALID_FACILITY_ID);
    }

    @Test
    void getTestResultDetails_ValidParameters_ReturnsResults() {
        // Arrange
        List<RlTestResult> expectedResults = Collections.singletonList(new RlTestResult());
        when(testCodeService.getTestResultDetails(VALID_SPECIMEN_NO, VALID_PATIENT_ID, VALID_FACILITY_ID))
                .thenReturn(expectedResults);

        // Act
        ResponseEntity<List<RlTestResult>> response = testCodeController.getTestResultDetails(
                VALID_SPECIMEN_NO, VALID_PATIENT_ID, VALID_FACILITY_ID);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedResults.size(), response.getBody().size());
        verify(testCodeService).getTestResultDetails(VALID_SPECIMEN_NO, VALID_PATIENT_ID, VALID_FACILITY_ID);
    }

    @Test
    void getListOfPastNumericResults_ValidParameters_ReturnsResults() {
        // Arrange
        List<Map<String, Object>> expectedResults = Collections.singletonList(new HashMap<>());
        when(testCodeService.getListOfPastNumericResults(VALID_PATIENT_ID, VALID_TEST_CODE))
                .thenReturn(expectedResults);

        // Act
        ResponseEntity<List<Map<String, Object>>> response = testCodeController.getListOfPastNumericResults(
                VALID_PATIENT_ID, VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedResults.size(), response.getBody().size());
        verify(testCodeService).getListOfPastNumericResults(VALID_PATIENT_ID, VALID_TEST_CODE);
    }

    @Test
    void getGraphPastNumericResult_ValidParameters_ReturnsResult() {
        // Arrange
        Map<String, Object> expectedResult = new HashMap<>();
        String sex = "M";
        String age = "30";
        String languageId = "EN";
        when(testCodeService.getGraphPastNumericResult(VALID_TEST_CODE, sex, age, languageId))
                .thenReturn(expectedResult);

        // Act
        ResponseEntity<Map<String, Object>> response = testCodeController.getGraphPastNumericResult(
                VALID_TEST_CODE, sex, age, languageId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(testCodeService).getGraphPastNumericResult(VALID_TEST_CODE, sex, age, languageId);
    }

    @Test
    void getProcessDateYn_ValidTestCode_ReturnsStatus() {
        // Arrange
        String expectedStatus = "Y";
        when(processDateService.getProcessDateYn(VALID_TEST_CODE)).thenReturn(expectedStatus);

        // Act
        String response = testCodeController.getProcessDateYn(VALID_TEST_CODE);

        // Assert
        assertNotNull(response);
        assertEquals(expectedStatus, response);
        verify(processDateService).getProcessDateYn(VALID_TEST_CODE);
    }

    @Test
    void getTestDetails_ValidParameters_ReturnsDetails() {
        // Arrange
        Map<String, Object> expectedDetails = new HashMap<>();
        when(testCodeService.getDetails(VALID_TEST_CODE, VALID_FACILITY_ID)).thenReturn(expectedDetails);

        // Act
        Map<String, Object> response = testCodeController.getTestDetails(VALID_TEST_CODE, VALID_FACILITY_ID);

        // Assert
        assertNotNull(response);
        assertEquals(expectedDetails, response);
        verify(testCodeService).getDetails(VALID_TEST_CODE, VALID_FACILITY_ID);
    }

    @Test
    void checkSpecimenRequired_EmptyTestCodes_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Collections.emptyList());  // empty list
        requestBody.put("sectionCode", VALID_SECTION_CODE);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_NullSectionCode_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Arrays.asList(VALID_TEST_CODE));
        requestBody.put("sectionCode", null);  // null sectionCode

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_EmptyTestCodesAndNullSectionCode_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Collections.emptyList());
        requestBody.put("sectionCode", null);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }


    @Test
    void checkSpecimenRequired_ValidInput_ReturnsOk() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Arrays.asList("TEST001", "TEST002"));
        requestBody.put("sectionCode", "SEC001");
        String expectedResponse = "Y";

        when(testCodeService.checkSpecimenRequirement(anyList(), anyString())).thenReturn(expectedResponse);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(testCodeService).checkSpecimenRequirement(anyList(), eq("SEC001"));
    }

    @Test
    void checkSpecimenRequired_TestCodeNotList_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", "invalidString"); // Not a list
        requestBody.put("sectionCode", "SEC001");

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code must be a list.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_EmptyTestCodeList_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Collections.emptyList());
        requestBody.put("sectionCode", "SEC001");

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_MissingSectionCodeKey_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Arrays.asList(VALID_TEST_CODE));
        // No "sectionCode" key

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }


    @Test
    void checkSpecimenRequired_EmptyTestCodeListAndNullSectionCode_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Collections.emptyList());
        requestBody.put("sectionCode", null);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_ValidTestCodesAndSectionCode_ReturnsOk() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        List<String> testCodes = Arrays.asList("TEST001");
        requestBody.put("testCode", testCodes);
        requestBody.put("sectionCode", VALID_SECTION_CODE);

        String expectedResponse = "Y";
        when(testCodeService.checkSpecimenRequirement(testCodes, VALID_SECTION_CODE)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(testCodeService).checkSpecimenRequirement(testCodes, VALID_SECTION_CODE);
    }


    @Test
    void checkSpecimenRequired_SectionCodeNull_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Arrays.asList("TEST001"));
        requestBody.put("sectionCode", null);  // null sectionCode

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_WhenTestCodeListIsEmpty_ShouldReturnBadRequest() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Collections.emptyList()); // Empty list
        requestBody.put("sectionCode", "SEC001");

        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_WhenSectionCodeIsNull_ShouldReturnBadRequest() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Arrays.asList("TEST001")); // Valid list
        requestBody.put("sectionCode", null); // Null sectionCode

        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_WhenTestCodeIsEmptyAndSectionCodeIsNull_ShouldReturnBadRequest() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", Collections.emptyList());
        requestBody.put("sectionCode", null);

        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test Code list and Section Code are required.", response.getBody());
    }

    @Test
    void checkSpecimenRequired_EntityNotFoundException_ReturnsBadRequest() {
        // Arrange
        Map<String, Object> requestBody = new HashMap<>();
        List<String> testCodes = List.of("TEST001");
        requestBody.put("testCode", testCodes);
        requestBody.put("sectionCode", "SEC001");
        String errorCode = "RL7800"; // Use a relevant error code from your ErrorCodes class if needed
        String errorMessage = "Entity not found!";

        when(testCodeService.checkSpecimenRequirement(testCodes, "SEC001"))
                .thenThrow(new EntityNotFoundException(errorCode, errorMessage));

        // Act
        ResponseEntity<String> response = testCodeController.checkSpecimenRequired(requestBody);

        // Assert
        assertEquals(400, response.getStatusCodeValue());
        assertEquals(errorMessage, response.getBody());
        verify(testCodeService).checkSpecimenRequirement(testCodes, "SEC001");
    }

    @Test
    void checkForIntervalTests_EmptyTestCode_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> testCodeController.checkForIntervalTests("   "));
    }
}