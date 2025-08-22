package com.registration.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.repository.InstrumentLabelPrintRepository;
import com.registration.repository.RlDupTestInsertRepository;

@ExtendWith(MockitoExtension.class)
class GenerateDocumentServiceImplTest {

    @Mock
    private InstrumentLabelPrintRepository instrumentLabelPrintRepository;

    @Mock
    private RlDupTestInsertRepository rlDupTestInsertRepository;

    @Mock
    private ApiService apiService;

    @Mock
    private ApiEndpoints apiEndpoints;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private GenerateDocumentServiceImpl generateDocumentService;

    private static final String TEST_SESSION_ID = "TEST_SESSION_123";
    private static final String TEST_FACILITY_ID = "FACILITY_123";
    private static final String TEST_WS_NO = "WS_123";
    private static final String TEST_USER_ID = "USER_123";
    private static final String TEST_SPECIMEN_NO = "SPEC_123";
    private static final String TEST_SECTION_CODE = "SECTION_123";
    private static final String TEST_LANGUAGE_ID = "LANG_123";

    @BeforeEach
    void setUp() {
        when(rlDupTestInsertRepository.getSessionId()).thenReturn(TEST_SESSION_ID);
        when(apiEndpoints.getUserprofile()).thenReturn("http://test-api-url");
    }

    @Test
    @DisplayName("Test submitToReportServer with RLRALILB program ID")
    void testSubmitToReportServerWithRLRALILB() throws IOException, InterruptedException {
        // Arrange
        String programId = "RLRALILB";

        mockCommonApiDependencies(programId);

        // Act
        String result = generateDocumentService.submitToReportServer(
                programId, 1, "TEST_MODULE", "TEST_CODE", TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        // Assert
        assertEquals("http://generated-document-url", result);
        verify(instrumentLabelPrintRepository).findTransactionAndFacilityBasedYn(programId);
        verify(apiService).makeApiCallForPost(anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServer with RLRSPCLB program ID and facility Y")
    void testSubmitToReportServerWithRLRSPCLB() throws IOException, InterruptedException {
        // Arrange
        String programId = "RLRSPCLB";
        Integer noOfCopies = 1;
        String moduleId = "TEST_MODULE";
        String testCode = "TEST_CODE";

        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[]{"Y", "Y"});

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId))
                .thenReturn(mockResult);
        when(instrumentLabelPrintRepository.findNumberOfCopies(
                eq(TEST_WS_NO), eq(TEST_FACILITY_ID), eq(TEST_SECTION_CODE),
                anyString(), anyString()))
                .thenReturn(2);
        when(apiService.makeApiCallForPost(anyString(), anyString()))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // Act
        String result = generateDocumentService.submitToReportServer(
                programId, noOfCopies, moduleId, testCode, TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        // Assert
        assertNotNull(result);
        assertEquals("http://generated-document-url", result);
        verify(instrumentLabelPrintRepository).findTransactionAndFacilityBasedYn(programId);
        verify(instrumentLabelPrintRepository).findNumberOfCopies(
                eq(TEST_WS_NO), eq(TEST_FACILITY_ID), eq(TEST_SECTION_CODE),
                anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServer with RLRSPCHS program ID and facility Y")
    void testSubmitToReportServerWithRLRSPCHS() throws IOException, InterruptedException {
        // Arrange
        String programId = "RLRSPCHS";
        Integer noOfCopies = 1;
        String moduleId = "TEST_MODULE";
        String testCode = "TEST_CODE";

        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[]{"Y", "Y"});

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId))
                .thenReturn(mockResult);
        when(instrumentLabelPrintRepository.findNumberOfCopiesForRLRSPCHS(
                eq(TEST_WS_NO), eq(TEST_FACILITY_ID), eq(TEST_SECTION_CODE),
                anyString(), anyString()))
                .thenReturn(2);
        when(apiService.makeApiCallForPost(anyString(), anyString()))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // Act
        String result = generateDocumentService.submitToReportServer(
                programId, noOfCopies, moduleId, testCode, TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        // Assert
        assertNotNull(result);
        assertEquals("http://generated-document-url", result);
        verify(instrumentLabelPrintRepository).findTransactionAndFacilityBasedYn(programId);
        verify(instrumentLabelPrintRepository).findNumberOfCopiesForRLRSPCHS(
                eq(TEST_WS_NO), eq(TEST_FACILITY_ID), eq(TEST_SECTION_CODE),
                anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServerReqSlip")
    void testSubmitToReportServerReqSlip() throws IOException, InterruptedException {
        // Arrange
        String programId = "TEST_PROGRAM";
        when(apiService.makeApiCallForPost(anyString(), anyString()))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // Act
        String result = generateDocumentService.submitToReportServerReqSlip(
                programId, TEST_WS_NO, TEST_FACILITY_ID, TEST_SECTION_CODE,
                TEST_LANGUAGE_ID, TEST_USER_ID, TEST_SPECIMEN_NO
        );

        // Assert
        assertNotNull(result);
        assertEquals("http://generated-document-url", result);
        verify(apiService).makeApiCallForPost(anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServer with API error")
    void testSubmitToReportServerWithApiError() throws IOException, InterruptedException {
        // Arrange
        String programId = "RLRALILB";
        Integer noOfCopies = 1;
        String moduleId = "TEST_MODULE";
        String testCode = "TEST_CODE";

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId))
                .thenReturn(Collections.emptyList());
        when(apiService.makeApiCallForPost(anyString(), anyString()))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(500);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // Act
        String result = generateDocumentService.submitToReportServer(
                programId, noOfCopies, moduleId, testCode, TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        // Assert
        assertNull(result);
        verify(instrumentLabelPrintRepository).findTransactionAndFacilityBasedYn(programId);
        verify(apiService).makeApiCallForPost(anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServer with null result from repository")
    void testSubmitToReportServerWithNullResult() throws IOException, InterruptedException {
        // Arrange
        String programId = "RLRALILB";
        Integer noOfCopies = 1;
        String moduleId = "TEST_MODULE";
        String testCode = "TEST_CODE";

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId))
                .thenReturn(null);
        when(apiService.makeApiCallForPost(anyString(), anyString()))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // Act
        String result = generateDocumentService.submitToReportServer(
                programId, noOfCopies, moduleId, testCode, TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        // Assert
        assertNotNull(result);
        assertEquals("http://generated-document-url", result);
        verify(instrumentLabelPrintRepository).findTransactionAndFacilityBasedYn(programId);
        verify(apiService).makeApiCallForPost(anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServer with empty repository result")
    void testSubmitToReportServerWithEmptyResult() throws IOException, InterruptedException {
        // Arrange
        String programId = "RLRSLILB"; // changed to different program ID than RLRALILB
        Integer noOfCopies = 2;
        String moduleId = "MOD_EMPTY";
        String testCode = "CODE_EMPTY";

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId)).thenReturn(Collections.emptyList());
        when(apiService.makeApiCallForPost(anyString(), anyString())).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // Act
        String result = generateDocumentService.submitToReportServer(
                programId, noOfCopies, moduleId, testCode, TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        // Assert
        assertEquals("http://generated-document-url", result);
        verify(instrumentLabelPrintRepository).findTransactionAndFacilityBasedYn(programId);
        verify(apiService).makeApiCallForPost(anyString(), anyString());
        verify(objectMapper).writeValueAsString(any());
    }

    private void mockCommonApiDependencies(String programId) throws IOException, InterruptedException {
        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId))
                .thenReturn(Collections.emptyList());
        when(apiService.makeApiCallForPost(anyString(), anyString()))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
    }

    @Test
    @DisplayName("Test submitToReportServer - covers RLRSLILB testCode logic")
    void testSubmitToReportServerWithRLRSLILB() throws IOException, InterruptedException {
        String programId = "RLRSLILB";

        mockCommonApiDependencies(programId);

        String result = generateDocumentService.submitToReportServer(
                programId, 1, "TEST_MODULE", "TEST_CODE", TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        assertEquals("http://generated-document-url", result);
        verify(apiService).makeApiCallForPost(anyString(), anyString());
    }

    @Test
    @DisplayName("Test submitToReportServer - result contains null row")
    void testSubmitToReportServerWithNullRowResult() throws IOException, InterruptedException {
        String programId = "ANY_PROGRAM";
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(null);

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId)).thenReturn(mockResult);
        when(apiService.makeApiCallForPost(anyString(), anyString())).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        String result = generateDocumentService.submitToReportServer(
                programId, 1, "TEST_MODULE", "TEST_CODE", TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        assertEquals("http://generated-document-url", result);
    }

    @Test
    @DisplayName("Test submitToReportServer - result with valid values in first row")
    void testSubmitToReportServerWithFirstRowData() throws IOException, InterruptedException {
        String programId = "RLRSPCLB";
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[]{"Y", "Y"});

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId)).thenReturn(mockResult);
        when(instrumentLabelPrintRepository.findNumberOfCopies(any(), any(), any(), any(), any())).thenReturn(2);
        when(apiService.makeApiCallForPost(anyString(), anyString())).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        String result = generateDocumentService.submitToReportServer(
                programId, 3, "TEST_MODULE", "TEST_CODE", TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        assertEquals("http://generated-document-url", result);
    }

    @Test
    @DisplayName("Test submitToReportServer - IndexOutOfBoundsException from result")
    void testSubmitToReportServerIndexOutOfBoundsInResult() throws IOException, InterruptedException {
        String programId = "ANY_PROGRAM";

        List<Object[]> brokenList = new ArrayList<>();
        brokenList.add(new Object[0]); // empty row
        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId)).thenReturn(brokenList);
        when(apiService.makeApiCallForPost(anyString(), anyString())).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        String result = generateDocumentService.submitToReportServer(
                programId, 1, "TEST_MODULE", "TEST_CODE", TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        assertEquals("http://generated-document-url", result);
    }

    @Test
    @DisplayName("Test submitToReportServer - RLRSPCHS path with facility Y")
    void testSubmitToReportServerWithRLRSPCHS_YFacility() throws IOException, InterruptedException {
        String programId = "RLRSPCHS";
        List<Object[]> result = new ArrayList<>();
        result.add(new Object[]{"Y", "Y"});

        when(instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(programId)).thenReturn(result);
        when(instrumentLabelPrintRepository.findNumberOfCopiesForRLRSPCHS(any(), any(), any(), any(), any())).thenReturn(2);
        when(apiService.makeApiCallForPost(anyString(), anyString())).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("http://generated-document-url");
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        String res = generateDocumentService.submitToReportServer(
                programId, 2, "TEST_MODULE", "TEST_CODE", TEST_WS_NO,
                TEST_FACILITY_ID, TEST_SECTION_CODE, "sourceType", "sourceCode",
                TEST_USER_ID, TEST_SPECIMEN_NO, TEST_LANGUAGE_ID
        );

        assertEquals("http://generated-document-url", res);
    }


} 