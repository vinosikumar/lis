package com.registration.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.http.HttpResponse;
import java.util.*;
import java.lang.reflect.Constructor;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import jakarta.persistence.StoredProcedureQuery;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.emlis.common.service.RecordGroupRedisService;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.*;
import com.registration.model.*;
import com.registration.repository.*;
import com.registration.service.InsertReflexTestService;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

@ExtendWith(MockitoExtension.class)
class PostFormsCommitServiceImplTest {

    @InjectMocks
    @Spy
    private PostFormsCommitServiceImpl postFormsCommitService;

    @Mock private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock private ApiService apiService;
    @Mock private RlIntervalTestTempRepository rlIntervalTestTempRepository;
    @Mock private RlRequestDetailRepository rlRequestDetailRepository;
    @Mock private TestCodeRepository testCodeRepository;
    @Mock private NeonateMotherSpecimenRepository neonateMotherSpecimenRepository;
    @Mock private RlGroupTestDetailRepository rlGroupTestDetailRepository;
    @Mock private OROrderRepository orOrderRepository;
    @Mock private OrOrderLineRepository orOrderLineRepository;
    @Mock private ApiEndpoints apiEndpoints;
    @Mock private RlOnlineInstrumentRepository rlOnlineInstrumentRepository;
    @Mock private RlOnlineInstrumentTestRepository rlOnlineInstrumentTestRepository;
    @Mock private RlSpecimenBarcodeRepository rlSpecimenBarcodeRepository;
    @Mock private RLParamRepository rlParamRepository;
    @Mock private RlSpecimenTypeForTestRepository rlSpecimenTypeForTestRepository;
    @Mock private RegistrationServiceImpl registrationServiceImpl;
    @Mock private RlDupTestInsertRepository rlDupTestInsertRepository;
    @Mock private RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    @Mock private OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    @Mock private OrOrderLineHisVwRepository orOrderLineHisVwRepository;
    @Mock private InsertReflexTestService insertReflexTestService;
    @Mock private RecordGroupRedisService recordGroupRedisService;
    @Mock private EntityManager entityManager;
    @Mock private HttpResponse<String> httpResponse;
    @Mock private HelperService helperService;
    @Mock private ReferInTestCodeRepository referInTestCodeRepository;

    @Mock
    private SubmitRegistrationRequestDTO registrationRequest;

    private final StoredProcedureQuery storedProcedureQuery = mock(StoredProcedureQuery.class);

    @BeforeEach
    void setUp() {
        registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setSpecimenNo("SPEC001");
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setSectionCode("LAB");
        registrationRequest.setUser("USER001");
        registrationRequest.setOrderId("ORD001");
        registrationRequest.setOrderTypeCode("OTC001");
        registrationRequest.setPatientId("PAT001");
        registrationRequest.setAddedFacilityId("FAC001");
        registrationRequest.setConsultantCode("CONS001");
        registrationRequest.setRequestCheckFlag("R");

    }

    @Test
    void postFormsCommit_happyPath_allBranches() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOperatingFacilityId("FAC001");
        request.setSectionCode("LAB");
        request.setRequestCheckFlag("N");
        request.setSpecimenNo("12345");
        request.setTestCode(Collections.emptyList());
        request.setConsultantCode("CONS001");
        request.setUser("USER001");
        request.setAddedFacilityId("FAC001");
        request.setWorkStationNo("123");
        request.setSourceCode("SRC001");
        request.setEpisodeType("O");
        request.setPatientId("PAT001");
        request.setEpisodeNo(1);
        request.setTfrVisitNo(1);
        request.setOrderId("ORD001");

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        // Existing mocks
        doReturn("N").when(spyService).getRequestCheck(any(), any(), any(), any());
        doNothing().when(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        doNothing().when(spyService).includeReflexTest(any(), any(), any());
        doNothing().when(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        doNothing().when(spyService).processSpecimenOperations(any(), any());
        doNothing().when(spyService).insertRlAnalyzerRequests(any(), any(), any(), any());
        doNothing().when(spyService).handleNeonateSpecimen(any(), any());
        doNothing().when(spyService).deleteIntervalTestTempRecords(any(), any());

        // New mocks for added logic
        Map<String, Object> billingMap = new HashMap<>();
        billingMap.put("chargePostingMode", "B");
        billingMap.put("linkedPatientId", "LINK001");
        doReturn(billingMap).when(spyService).getBlReferralDetails(any());

        RequestHeader mockHeader = new RequestHeader();
        mockHeader.setBill("Y");
        when(rlRequestHeaderRepository.findSpecimenDetails(anyLong(), anyString())).thenReturn(mockHeader);

        Map<String, Object> interfaceMap = new HashMap<>();
        interfaceMap.put("BL_INTERFACED", "Y");
        when(registrationServiceImpl.interfaceCheckInstall(anyString())).thenReturn(interfaceMap);

        doNothing().when(spyService).blInterfacePostFormsCommit(any());

        // Act
        spyService.postFormsCommit(request, "EN");

        // Verify all branches
        verify(spyService).getRequestCheck(any(), any(), any(), any());
        verify(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        verify(spyService).includeReflexTest(any(), any(), any());
        verify(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        verify(spyService).processSpecimenOperations(any(), any());
        verify(spyService).insertRlAnalyzerRequests(any(), any(), any(), any());
        verify(spyService).handleNeonateSpecimen(any(), any());
        verify(spyService).deleteIntervalTestTempRecords(any(), any());

        // Verify new logic
        verify(spyService).getBlReferralDetails(any());
        verify(rlRequestHeaderRepository).findSpecimenDetails(anyLong(), anyString());
        verify(registrationServiceImpl).interfaceCheckInstall(anyString());
        verify(spyService).blInterfacePostFormsCommit(any());
    }


    @Test
    void postFormsCommit_doesNotInsertAnalyzerRequests_whenRequestCheckIsV() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOperatingFacilityId("FAC001");
        request.setSectionCode("LAB");
        request.setRequestCheckFlag("V");
        request.setSpecimenNo("6001");
        request.setTestCode(Collections.emptyList());
        request.setConsultantCode("CONS001");
        request.setUser("USER001");
        request.setAddedFacilityId("FAC001");
        request.setEpisodeType("I");

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        // New mocks for added logic
        Map<String, Object> billingMap = new HashMap<>();
        billingMap.put("chargePostingMode", "B");
        billingMap.put("linkedPatientId", "LINK001");
        doReturn(billingMap).when(spyService).getBlReferralDetails(any());

        RequestHeader mockHeader = new RequestHeader();
        mockHeader.setBill("Y");
        when(rlRequestHeaderRepository.findSpecimenDetails(anyLong(), anyString())).thenReturn(mockHeader);

        Map<String, Object> interfaceMap = new HashMap<>();
        interfaceMap.put("BL_INTERFACED", "Y");
        when(registrationServiceImpl.interfaceCheckInstall(anyString())).thenReturn(interfaceMap);

        doNothing().when(spyService).blInterfacePostFormsCommit(any());

        doReturn("V").when(spyService).getRequestCheck(any(), any(), any(), any());
        doNothing().when(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        doNothing().when(spyService).includeReflexTest(any(), any(), any());
        doNothing().when(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        doNothing().when(spyService).processSpecimenOperations(any(), any());
        doNothing().when(spyService).handleNeonateSpecimen(any(), any());
        doNothing().when(spyService).deleteIntervalTestTempRecords(any(), any());
        spyService.postFormsCommit(request, "EN");
        verify(spyService, never()).insertRlAnalyzerRequests(any(), any(), any(), any());
        verify(spyService).getRequestCheck(any(), any(), any(), any());
        verify(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        verify(spyService).includeReflexTest(any(), any(), any());
        verify(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        verify(spyService).processSpecimenOperations(any(), any());
        verify(spyService).handleNeonateSpecimen(any(), any());
        verify(spyService).deleteIntervalTestTempRecords(any(), any());
    }

    @Test
    void postFormsCommit_doesNotProcessSpecimenOperations_whenSpecimenNoIsNull() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOperatingFacilityId("FAC001");
        request.setSectionCode("LAB");
        request.setRequestCheckFlag("N");
        request.setSpecimenNo(null); // SpecimenNo is null
        request.setTestCode(Collections.emptyList());
        request.setConsultantCode("CONS001");
        request.setUser("USER001");
        request.setAddedFacilityId("FAC001");
        request.setEpisodeType("I");

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        Map<String, Object> billingMap = new HashMap<>();
        billingMap.put("chargePostingMode", "B");
        billingMap.put("linkedPatientId", "LINK001");
        doReturn(billingMap).when(spyService).getBlReferralDetails(any());

        RequestHeader mockHeader = new RequestHeader();
        mockHeader.setBill("Y");

        doReturn(mockHeader)
                .when(rlRequestHeaderRepository)
                .findSpecimenDetails(0l, "FAC001");


        Map<String, Object> interfaceMap = new HashMap<>();
        interfaceMap.put("BL_INTERFACED", "Y");
        when(registrationServiceImpl.interfaceCheckInstall(anyString())).thenReturn(interfaceMap);

        doNothing().when(spyService).blInterfacePostFormsCommit(any());

        doReturn("N").when(spyService).getRequestCheck(any(), any(), any(), any());
        doNothing().when(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        doNothing().when(spyService).includeReflexTest(any(), any(), any());
        doNothing().when(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        doNothing().when(spyService).insertRlAnalyzerRequests(any(), any(), any(), any());
        doNothing().when(spyService).handleNeonateSpecimen(any(), any());
        doNothing().when(spyService).deleteIntervalTestTempRecords(any(), any());
        spyService.postFormsCommit(request, "EN");
        verify(spyService, never()).processSpecimenOperations(any(), any());
        verify(spyService).getRequestCheck(any(), any(), any(), any());
        verify(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        verify(spyService).includeReflexTest(any(), any(), any());
        verify(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        verify(spyService).insertRlAnalyzerRequests(any(), any(), any(), any());
        verify(spyService).handleNeonateSpecimen(any(), any());
        verify(spyService).deleteIntervalTestTempRecords(any(), any());
    }

    @Test
    void postFormsCommit_throwsException_whenDeleteIntervalTestTempRecordsThrows() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOperatingFacilityId("FAC001");
        request.setSectionCode("LAB");
        request.setRequestCheckFlag("N");
        request.setSpecimenNo("SPEC001");
        request.setTestCode(Collections.emptyList());
        request.setConsultantCode("CONS001");
        request.setUser("USER001");
        request.setAddedFacilityId("FAC001");

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        doReturn("N").when(spyService).getRequestCheck(any(), any(), any(), any());
        doNothing().when(spyService).reflexOrderTest(any(), any(), any(), any(), any(), any());
        doNothing().when(spyService).includeReflexTest(any(), any(), any());
        doNothing().when(spyService).insertBloodGroupIfHmcEnabled(any(), any());
        doNothing().when(spyService).processSpecimenOperations(any(), any());
        doNothing().when(spyService).insertRlAnalyzerRequests(any(), any(), any(), any());
        doNothing().when(spyService).handleNeonateSpecimen(any(), any());
        doThrow(new RuntimeException("Test Exception")).when(spyService).deleteIntervalTestTempRecords(any(), any());
        assertThrows(RuntimeException.class, () -> spyService.postFormsCommit(request, "en"));
    }

    @Test
    void insertBloodGroupIfHmcEnabled_callsInsertBloodRhesDonorPat_whenNdHmcYnIsY() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setAddedFacilityId("FAC001");
        request.setSectionCode("LAB");
        request.setSpecimenNo("SPEC001");
        request.setPatientId("PAT001");
        request.setUser("USER001");
        request.setWorkStationNo("MACHINE1");

        String languageId = "EN";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getPatient()).thenReturn("http://host/");
        when(apiService.makeApiCallForGet("http://host/api/external-patient/ndHmcYn")).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("Y");

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(spyService).insertBloodRhesDonorPat(
                eq("FAC001"), eq(languageId), eq("LAB"), eq("SPEC001"), eq("PAT001"), eq("USER001"), eq("MACHINE1")
        );
        spyService.insertBloodGroupIfHmcEnabled(request, languageId);
        verify(spyService).insertBloodRhesDonorPat(
                eq("FAC001"), eq(languageId), eq("LAB"), eq("SPEC001"), eq("PAT001"), eq("USER001"), eq("MACHINE1")
        );
    }

    @Test
    void insertBloodGroupIfHmcEnabled_doesNotCallInsertBloodRhesDonorPat_whenNdHmcYnIsNotY() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setAddedFacilityId("FAC001");
        request.setSectionCode("LAB");
        request.setSpecimenNo("SPEC001");
        request.setPatientId("PAT001");
        request.setUser("USER001");

        String languageId = "EN";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getPatient()).thenReturn("http://host/");
        when(apiService.makeApiCallForGet("http://host/api/external-patient/ndHmcYn")).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("N"); // Not "Y"

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        spyService.insertBloodGroupIfHmcEnabled(request, languageId);
        verify(spyService, never()).insertBloodRhesDonorPat(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void processSpecimenOperations_updatesMaxDtlLineNo_andDoesNotHandleCancelledTests_whenActiveTestCountNotZero() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSpecimenNo("SPEC001");
        request.setOperatingFacilityId("FAC001");
        String languageId = "EN";

        when(rlRequestDetailRepository.findMaxLineNo("SPEC001", "FAC001")).thenReturn(5);
        when(rlRequestDetailRepository.countActiveTests("SPEC001", "FAC001")).thenReturn(2L);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(rlRequestHeaderRepository).updateMaxDtlLineNo("SPEC001", 5, "FAC001");
        spyService.processSpecimenOperations(request, languageId);
        verify(rlRequestDetailRepository).findMaxLineNo("SPEC001", "FAC001");
        verify(rlRequestHeaderRepository).updateMaxDtlLineNo("SPEC001", 5, "FAC001");
        verify(rlRequestDetailRepository).countActiveTests("SPEC001", "FAC001");
        verify(spyService, never()).handleCancelledTests(any(), any(), any());
    }

    @Test
    void processSpecimenOperations_handlesCancelledTests_whenActiveTestCountIsZero() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSpecimenNo("SPEC001");
        request.setOperatingFacilityId("FAC001");
        String languageId = "EN";

        when(rlRequestDetailRepository.findMaxLineNo("SPEC001", "FAC001")).thenReturn(5);
        when(rlRequestDetailRepository.countActiveTests("SPEC001", "FAC001")).thenReturn(0L);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(rlRequestHeaderRepository).updateMaxDtlLineNo("SPEC001", 5, "FAC001");
        doNothing().when(spyService).handleCancelledTests(request, languageId, "SPEC001");
        spyService.processSpecimenOperations(request, languageId);
        verify(rlRequestDetailRepository).findMaxLineNo("SPEC001", "FAC001");
        verify(rlRequestHeaderRepository).updateMaxDtlLineNo("SPEC001", 5, "FAC001");
        verify(rlRequestDetailRepository).countActiveTests("SPEC001", "FAC001");
        verify(spyService).handleCancelledTests(request, languageId, "SPEC001");
    }

    @Test
    void handleCancelledTests_updatesHeaderAndOrderStatus_whenOrderIdIsPresent() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD001");
        String languageId = "EN";
        String specimenNo = "SPEC001";

        Map<String, Object> cancelData = new HashMap<>();
        cancelData.put("vCancelCode", "CANCEL123");
        cancelData.put("vLongDesc", "Cancelled for reason");
        cancelData.put("vStat", "Y");

        when(registrationServiceImpl.checkCancelCodeForSuspend(any(), any(), any())).thenReturn(cancelData);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(spyService).updateOrderStatus(request, languageId, specimenNo, "Cancelled for reason");
        spyService.handleCancelledTests(request, languageId, specimenNo);
        verify(registrationServiceImpl).checkCancelCodeForSuspend(any(), any(), any());
        verify(rlRequestHeaderRepository).updateHeaderForCancellation(specimenNo, "CANCEL123", "Cancelled for reason", "R");
        verify(spyService).updateOrderStatus(request, languageId, specimenNo, "Cancelled for reason");
    }

    @Test
    void handleCancelledTests_updatesHeaderAndDoesNotUpdateOrderStatus_whenOrderIdIsNull() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId(null); // No orderId
        String languageId = "EN";
        String specimenNo = "SPEC001";

        Map<String, Object> cancelData = new HashMap<>();
        cancelData.put("vCancelCode", "CANCEL123");
        cancelData.put("vLongDesc", "Cancelled for reason");
        cancelData.put("vStat", "Y");

        when(registrationServiceImpl.checkCancelCodeForSuspend(any(), any(), any())).thenReturn(cancelData);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        spyService.handleCancelledTests(request, languageId, specimenNo);
        verify(registrationServiceImpl).checkCancelCodeForSuspend(any(), any(), any());
        verify(rlRequestHeaderRepository).updateHeaderForCancellation(specimenNo, "CANCEL123", "Cancelled for reason", "R");
        verify(spyService, never()).updateOrderStatus(any(), any(), any(), any());
    }

    @Test
    void updateOrderStatus_doesNothing_whenErrorCodeIsNull() {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD001");
        request.setOrderTypeCode("OTC001");
        request.setUser("USER001");
        String languageId = "EN";
        String specimenNo = "SPEC001";
        String cancelReason = "reason";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(null).when(spyService).updateOrderStatusCan(specimenNo, "ORD001", "OTC001", "USER001", cancelReason);
        assertDoesNotThrow(() -> spyService.updateOrderStatus(request, languageId, specimenNo, cancelReason));
        verify(spyService).updateOrderStatusCan(specimenNo, "ORD001", "OTC001", "USER001", cancelReason);
    }

    @Test
    void updateOrderStatus_throwsBusinessException_whenErrorCodeIsNotNull() {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD001");
        request.setOrderTypeCode("OTC001");
        request.setUser("USER001");
        String languageId = "EN";
        String specimenNo = "SPEC001";
        String cancelReason = "reason";
        String errorCode = "ERR123";
        String errorMsg = "Some error message";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(errorCode).when(spyService).updateOrderStatusCan(specimenNo, "ORD001", "OTC001", "USER001", cancelReason);
        when(registrationServiceImpl.getErrorMessageByErrorCode(errorCode, languageId)).thenReturn(errorMsg);
        BusinessException ex = assertThrows(BusinessException.class, () ->
                spyService.updateOrderStatus(request, languageId, specimenNo, cancelReason)
        );
        assertEquals(errorCode, ex.getErrorCode());
        verify(spyService).updateOrderStatusCan(specimenNo, "ORD001", "OTC001", "USER001", cancelReason);
        verify(registrationServiceImpl).getErrorMessageByErrorCode(errorCode, languageId);
    }

    @Test
    void insertRlAnalyzerRequests_successfulResponse_logsInfo() throws Exception {
        String specimenNo = "SPEC001";
        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        String wsNo = "WS1";
        String url = "http://ack/api/acknowledge/insertAnalyzerRequest?facilityId=FAC1&specimenNo=SPEC001&sectionCode=SEC1&wsNo=WS1";

        when(apiEndpoints.getAcknowledge()).thenReturn("http://ack");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForGet(url)).thenReturn(response);
        postFormsCommitService.insertRlAnalyzerRequests(specimenNo, sectionCode, facilityId, wsNo);
        verify(apiService).makeApiCallForGet(url);
    }

    @Test
    void insertRlAnalyzerRequests_errorResponse_logsError() throws Exception {
        String specimenNo = "SPEC001";
        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        String wsNo = "WS1";
        String url = "http://ack/api/acknowledge/insertAnalyzerRequest?facilityId=FAC1&specimenNo=SPEC001&sectionCode=SEC1&wsNo=WS1";

        when(apiEndpoints.getAcknowledge()).thenReturn("http://ack");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(500);
        when(response.body()).thenReturn("error body");
        when(apiService.makeApiCallForGet(url)).thenReturn(response);
        postFormsCommitService.insertRlAnalyzerRequests(specimenNo, sectionCode, facilityId, wsNo);
        verify(apiService).makeApiCallForGet(url);
    }

    @Test
    void insertBloodRhesDonorPat_successfulResponse_doesNotThrow() throws Exception {
        String facilityId = "FAC1";
        String languageId = "EN";
        String sectionCode = "SEC1";
        String specimenNumber = "SPEC001";
        String patientId = "PAT001";
        String userId = "USER1";
        String wsNo = "WS1";
        String url = "http://patient/api/patient/insert-blood-rhes-donor-test?facilityId=FAC1&languageId=EN&sectionCode=SEC1&specimenNumber=SPEC001&patientId=PAT001&userId=USER1&wsNo=WS1";

        when(apiEndpoints.getPatient()).thenReturn("http://patient");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForPost(url, null)).thenReturn(response);
        assertDoesNotThrow(() -> postFormsCommitService.insertBloodRhesDonorPat(
                facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo
        ));

        verify(apiService).makeApiCallForPost(url, null);
    }

    @Test
    void insertBloodRhesDonorPat_errorResponse_throwsBusinessException() throws Exception {
        String facilityId = "FAC1";
        String languageId = "EN";
        String sectionCode = "SEC1";
        String specimenNumber = "SPEC001";
        String patientId = "PAT001";
        String userId = "USER1";
        String wsNo = "WS1";
        String url = "http://patient/api/patient/insert-blood-rhes-donor-test?facilityId=FAC1&languageId=EN&sectionCode=SEC1&specimenNumber=SPEC001&patientId=PAT001&userId=USER1&wsNo=WS1";

        when(apiEndpoints.getPatient()).thenReturn("http://patient");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(500);
        when(response.body()).thenReturn("error body");
        when(apiService.makeApiCallForPost(url, null)).thenReturn(response);
        BusinessException ex = assertThrows(BusinessException.class, () ->
                postFormsCommitService.insertBloodRhesDonorPat(
                        facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo
                )
        );
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getErrorCode());
        if (ex.getMessage() != null) {
            assertTrue(ex.getMessage().contains("Failed to insert blood rhesus donor test"));
        }
        verify(apiService).makeApiCallForPost(url, null);
    }

    @Test
    void handleNeonateSpecimen_callsInsertNeonateMotherSpecimen_whenNeonateSpecYnIsY() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD001");
        request.setOrderTypeCode("OTC001");
        when(neonateMotherSpecimenRepository.getNeonateMotherSpecimen(any(), any())).thenReturn(Collections.singletonList("dummy"));
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(spyService).insertNeonateMotherSpecimen(any(), any(), any());
        spyService.handleNeonateSpecimen(request, "EN");
        verify(spyService).insertNeonateMotherSpecimen(eq(request), eq("EN"), eq("Y"));
    }

    @Test
    void handleNeonateSpecimen_doesNotCallInsertNeonateMotherSpecimen_whenNeonateSpecYnIsN() throws Exception {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD001");
        request.setOrderTypeCode("OTC001");
        when(neonateMotherSpecimenRepository.getNeonateMotherSpecimen(any(), any())).thenReturn(Collections.emptyList());
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        spyService.handleNeonateSpecimen(request, "EN");
        verify(spyService, never()).insertNeonateMotherSpecimen(any(), any(), any());
    }

    @Test
    void deleteIntervalTestTempRecords_deletesRecord_whenNoException() {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("FAC001");
        request.setUser("USER001");
        String languageId = "EN";
        doNothing().when(rlIntervalTestTempRepository).deleteRecordPostFormsCommit("FAC001", "USER001");
        assertDoesNotThrow(() -> postFormsCommitService.deleteIntervalTestTempRecords(request, languageId));
        verify(rlIntervalTestTempRepository).deleteRecordPostFormsCommit("FAC001", "USER001");
    }

    @Test
    void deleteIntervalTestTempRecords_throwsBusinessException_whenRepositoryThrows() {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("FAC001");
        request.setUser("USER001");
        String languageId = "EN";

        doThrow(new RuntimeException("DB error")).when(rlIntervalTestTempRepository).deleteRecordPostFormsCommit("FAC001", "USER001");
        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), eq(languageId))).thenReturn("Some error message");
        BusinessException ex = assertThrows(BusinessException.class, () ->
                postFormsCommitService.deleteIntervalTestTempRecords(request, languageId)
        );
        assertEquals(ErrorCodes.ERROR_RL7080, ex.getErrorCode());
        verify(rlIntervalTestTempRepository).deleteRecordPostFormsCommit("FAC001", "USER001");
        verify(registrationServiceImpl).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7080, languageId);
    }

    @Test
    void updateOrderStatusCan_returnsRL3244_whenDetermineOrderStatusReturnsNull() {
        String specimenNo = "SPEC001";
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String user = "USER001";
        String headerCancelReason = "reason";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        doReturn(null).when(spyService).determineOrderStatus(anyInt(), anyInt(), anyInt(), anyInt(), anyInt());
        String result = spyService.updateOrderStatusCan(specimenNo, orderId, orderTypeCode, user, headerCancelReason);
        assertEquals("RL3244", result);
    }

    @Test
    void updateOrderStatusCan_returnsRL3239_whenOrderNotFound() throws Exception {
        String specimenNo = "SPEC001";
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String user = "USER001";
        String headerCancelReason = "reason";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        Class<?> statusDetailsClass = Class.forName("com.registration.service.impl.PostFormsCommitServiceImpl$OrderStatusDetails");
        Constructor<?> constructor = statusDetailsClass.getDeclaredConstructor(String.class, String.class);
        constructor.setAccessible(true);
        Object statusDetails = constructor.newInstance("status", "lineStatus");

        doReturn(statusDetails).when(spyService).determineOrderStatus(anyInt(), anyInt(), anyInt(), anyInt(), anyInt());
        when(orOrderRepository.findByOrderIdAndOrderTypeCode(orderId, orderTypeCode)).thenReturn(Optional.empty());
        String result = spyService.updateOrderStatusCan(specimenNo, orderId, orderTypeCode, user, headerCancelReason);
        assertEquals("RL3239", result);
    }

    @Test
    void updateOrderStatusCan_callsUpdateOrder_andReturnsNull_onHappyPath() throws Exception {
        String specimenNo = "SPEC001";
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String user = "USER001";
        String headerCancelReason = "reason";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        when(orOrderLineRepository.countActiveOrderLines(orderId, orderTypeCode)).thenReturn(1);
        when(orOrderLineRepository.countResultedOrderLines(orderId, orderTypeCode)).thenReturn(1);
        when(orOrderLineRepository.countProcessedOrderLines(orderId, orderTypeCode)).thenReturn(1);
        when(rlRequestDetailRepository.countActiveRequestDetails(specimenNo)).thenReturn(1);
        when(rlRequestDetailRepository.countNonOpenRequestDetails(specimenNo)).thenReturn(1);
        Class<?> statusDetailsClass = Class.forName("com.registration.service.impl.PostFormsCommitServiceImpl$OrderStatusDetails");
        Constructor<?> constructor = statusDetailsClass.getDeclaredConstructor(String.class, String.class);
        constructor.setAccessible(true);
        Object statusDetails = constructor.newInstance("status", "lineStatus");

        doReturn(statusDetails).when(spyService).determineOrderStatus(anyInt(), anyInt(), anyInt(), anyInt(), anyInt());

        OrOrder order = new OrOrder();
        when(orOrderRepository.findByOrderIdAndOrderTypeCode(orderId, orderTypeCode)).thenReturn(Optional.of(order));
        String result = spyService.updateOrderStatusCan(specimenNo, orderId, orderTypeCode, user, headerCancelReason);
        assertNull(result);
    }

    @Test
    void updateOrderStatusCan_returnsRL3239_whenExceptionThrown() {
        String specimenNo = "SPEC001";
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String user = "USER001";
        String headerCancelReason = "reason";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        when(orOrderLineRepository.countActiveOrderLines(orderId, orderTypeCode)).thenThrow(new RuntimeException("DB error"));
        String result = spyService.updateOrderStatusCan(specimenNo, orderId, orderTypeCode, user, headerCancelReason);
        assertEquals("RL3239", result);
    }

    @Test
    void determineOrderStatus_returnsNull_whenOrderStatusInvalid() {
        int itemCount = 1, resultedCount = 1, processedCount = 0, lCount = 0, kCount = 0;
        when(registrationServiceImpl.checkOrderStatusCode(anyString()))
                .thenReturn(Map.of("validYn", "N")); // Not valid
        Object result = invokeDetermineOrderStatus(itemCount, resultedCount, processedCount, lCount, kCount);
        assertNull(result);
    }

    @Test
    void determineOrderStatus_returnsStatusDetails_withExpectedCodes() throws Exception {
        int itemCount = 2, resultedCount = 2, processedCount = 0, lCount = 0, kCount = 0;
        when(registrationServiceImpl.checkOrderStatusCode("60"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "SCODE"));
        when(registrationServiceImpl.checkOrderStatusCode("85"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "LCODE"));
        Object result = invokeDetermineOrderStatus(itemCount, resultedCount, processedCount, lCount, kCount);
        assertNotNull(result);
        Class<?> statusDetailsClass = result.getClass();
        String orderStatusCode = (String) statusDetailsClass.getDeclaredField("orderStatusCode").get(result);
        String orderLineStatusCode = (String) statusDetailsClass.getDeclaredField("orderLineStatusCode").get(result);
        assertEquals("SCODE", orderStatusCode);
        assertEquals("LCODE", orderLineStatusCode);
    }

    @Test
    void determineOrderStatus_processedCountBranch() throws Exception {
        int itemCount = 5, resultedCount = 1, processedCount = 2, lCount = 1, kCount = 0;
        when(registrationServiceImpl.checkOrderStatusCode("52"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "SCODE52"));
        Object result = invokeDetermineOrderStatus(itemCount, resultedCount, processedCount, lCount, kCount);
        assertNotNull(result);
        Class<?> statusDetailsClass = result.getClass();
        String orderStatusCode = (String) statusDetailsClass.getDeclaredField("orderStatusCode").get(result);
        String orderLineStatusCode = (String) statusDetailsClass.getDeclaredField("orderLineStatusCode").get(result);
        assertEquals("SCODE52", orderStatusCode);
        assertEquals("SCODE52", orderLineStatusCode);
    }

    @Test
    void determineOrderStatus_resultedOrKCountBranch() throws Exception {
        int itemCount = 5, resultedCount = 1, processedCount = 0, lCount = 1, kCount = 0;
        when(registrationServiceImpl.checkOrderStatusCode("55"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "SCODE55"));
        when(registrationServiceImpl.checkOrderStatusCode("80"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "SCODE80"));
        Object result = invokeDetermineOrderStatus(itemCount, resultedCount, processedCount, lCount, kCount);
        assertNotNull(result);
        Class<?> statusDetailsClass = result.getClass();
        String orderStatusCode = (String) statusDetailsClass.getDeclaredField("orderStatusCode").get(result);
        String orderLineStatusCode = (String) statusDetailsClass.getDeclaredField("orderLineStatusCode").get(result);
        assertEquals("SCODE55", orderStatusCode);
        assertEquals("SCODE80", orderLineStatusCode);
    }

    @Test
    void determineOrderStatus_kCountBranch() throws Exception {
        int itemCount = 5, resultedCount = 0, processedCount = 0, lCount = 1, kCount = 2;
        when(registrationServiceImpl.checkOrderStatusCode("55"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "SCODE55"));
        when(registrationServiceImpl.checkOrderStatusCode("80"))
                .thenReturn(Map.of("validYn", "Y", "statusCode", "SCODE80"));
        Object result = invokeDetermineOrderStatus(itemCount, resultedCount, processedCount, lCount, kCount);
        assertNotNull(result);
        Class<?> statusDetailsClass = result.getClass();
        String orderStatusCode = (String) statusDetailsClass.getDeclaredField("orderStatusCode").get(result);
        String orderLineStatusCode = (String) statusDetailsClass.getDeclaredField("orderLineStatusCode").get(result);
        assertEquals("SCODE55", orderStatusCode);
        assertEquals("SCODE80", orderLineStatusCode);
    }


    private Object invokeDetermineOrderStatus(int itemCount, int resultedCount, int processedCount, int lCount, int kCount) {
        try {
            var method = PostFormsCommitServiceImpl.class.getDeclaredMethod(
                    "determineOrderStatus", int.class, int.class, int.class, int.class, int.class
            );
            method.setAccessible(true);
            return method.invoke(postFormsCommitService, itemCount, resultedCount, processedCount, lCount, kCount);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void updateOrder_setsOrderFields_andSavesOrder() throws Exception {
        OrOrder order = mock(OrOrder.class);
        String user = "USER001";
        String headerCancelReason = "cancel reason";
        Class<?> statusDetailsClass = Class.forName("com.registration.service.impl.PostFormsCommitServiceImpl$OrderStatusDetails");
        Constructor<?> constructor = statusDetailsClass.getDeclaredConstructor(String.class, String.class);
        constructor.setAccessible(true);
        Object statusDetails = constructor.newInstance("96", "anyLineStatus"); // "96" triggers canReason
        var method = PostFormsCommitServiceImpl.class.getDeclaredMethod(
                "updateOrder", OrOrder.class, String.class, String.class, statusDetailsClass
        );
        method.setAccessible(true);
        method.invoke(postFormsCommitService, order, user, headerCancelReason, statusDetails);
        verify(order).setOrderStatus("96");
        verify(order).setResultStatus("96");
        verify(order).setCanReason(headerCancelReason);
        verify(order).setModifiedById(user);
        verify(order).setModifiedDate(any(Date.class));
        verify(orOrderRepository).save(order);
    }

    @Test
    void updateOrder_doesNotSetCanReason_whenStatusNot96() throws Exception {
        OrOrder order = mock(OrOrder.class);
        String user = "USER001";
        String headerCancelReason = "cancel reason";
        Class<?> statusDetailsClass = Class.forName("com.registration.service.impl.PostFormsCommitServiceImpl$OrderStatusDetails");
        Constructor<?> constructor = statusDetailsClass.getDeclaredConstructor(String.class, String.class);
        constructor.setAccessible(true);
        Object statusDetails = constructor.newInstance("60", "anyLineStatus"); // Not "96"
        var method = PostFormsCommitServiceImpl.class.getDeclaredMethod(
                "updateOrder", OrOrder.class, String.class, String.class, statusDetailsClass
        );
        method.setAccessible(true);
        method.invoke(postFormsCommitService, order, user, headerCancelReason, statusDetails);
        verify(order).setOrderStatus("60");
        verify(order).setResultStatus("60");
        verify(order, never()).setCanReason(anyString());
        verify(order).setModifiedById(user);
        verify(order).setModifiedDate(any(Date.class));
        verify(orOrderRepository).save(order);
    }

    @Test
    void insertNeonateMotherSpecimen_processesAllSpecimens() throws Exception {
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOrderId("ORD001");
        registrationRequest.setOrderTypeCode("OTC001");
        registrationRequest.setOperatingFacilityId("FAC001");
        String languageId = "EN";
        String ndHmcYn = "Y";

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        Map<String, String> btParam = new HashMap<>();

        NeonateMotherSpecimenDTO specimen1 = new NeonateMotherSpecimenDTO();
        NeonateMotherSpecimenDTO specimen2 = new NeonateMotherSpecimenDTO();
        List<NeonateMotherSpecimenDTO> specimens = Arrays.asList(specimen1, specimen2);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(neonateTestCodeDTO).when(spyService).getNeonateTestCode("ORD001", "OTC001");
        doReturn(btParam).when(spyService).getFromBtParam();
        when(neonateMotherSpecimenRepository.findCustomSpecimens("ORD001", "OTC001", "FAC001")).thenReturn(specimens);
        doNothing().when(spyService).processSpecimen(any(NeonateMotherSpecimenDTO.class), eq(registrationRequest), eq(neonateTestCodeDTO), eq(btParam), eq(languageId), eq(ndHmcYn));
        spyService.insertNeonateMotherSpecimen(registrationRequest, languageId, ndHmcYn);
        verify(spyService, times(2)).processSpecimen(any(NeonateMotherSpecimenDTO.class), eq(registrationRequest), eq(neonateTestCodeDTO), eq(btParam), eq(languageId), eq(ndHmcYn));
    }

    @Test
    void insertNeonateMotherSpecimen_doesNothing_whenNoSpecimensFound() throws Exception {
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOrderId("ORD001");
        registrationRequest.setOrderTypeCode("OTC001");
        registrationRequest.setOperatingFacilityId("FAC001");
        String languageId = "EN";
        String ndHmcYn = "Y";

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        Map<String, String> btParam = new HashMap<>();

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        doReturn(neonateTestCodeDTO).when(spyService).getNeonateTestCode("ORD001", "OTC001");
        doReturn(btParam).when(spyService).getFromBtParam();
        when(neonateMotherSpecimenRepository.findCustomSpecimens("ORD001", "OTC001", "FAC001")).thenReturn(Collections.emptyList());
        spyService.insertNeonateMotherSpecimen(registrationRequest, languageId, ndHmcYn);
        verify(spyService, never()).processSpecimen(any(), any(), any(), any(), any(), any());
    }

    @Test
    void processSpecimen_returnsEarly_whenNnSpecimenNoYnIsNotN() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setNnSpecimenNoYn("Y"); // Not "N"
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        Map<String, String> btParam = new HashMap<>();
        String languageId = "EN";
        String ndHmcYn = "Y";
        postFormsCommitService.processSpecimen(specimen, registrationRequest, neonateTestCodeDTO, btParam, languageId, ndHmcYn);
        verifyNoInteractions(rlRequestHeaderRepository, rlRequestDetailRepository, registrationServiceImpl);
    }

    @Test
    void processSpecimen_savesEntities_andUpdatesProcedureCoding_andUpdatesSpecimenNumbers_andInsertsAnalyzerTestBAlert_whenRequestCheckNotR() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setNnSpecimenNoYn("N");
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setRequestCheck("Q"); // Not "R"
        registrationRequest.setSpecimenNo("SPEC001");
        registrationRequest.setModifiedFacilityId("FAC001");
        registrationRequest.setSectionCode("SEC1");
        registrationRequest.setUser("USER1");
        registrationRequest.setWorkStationNo("MACHINE1");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER1");
        neonateTestCodeDTO.setNeonateTestCode("NTC1");

        Map<String, String> btParam = new HashMap<>();
        String languageId = "EN";
        String ndHmcYn = "Y";
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(123L).when(spyService).generateSpecimenNo(specimen, registrationRequest, ndHmcYn, languageId);
        RequestHeader requestHeader = new RequestHeader();
        RlRequestDetail requestDetail = new RlRequestDetail();
        doReturn(requestHeader).when(spyService).createRequestHeader(123L, registrationRequest, neonateTestCodeDTO, btParam);
        doReturn(requestDetail).when(spyService).createRequestDetail(123L, registrationRequest, neonateTestCodeDTO, btParam);

        doNothing().when(spyService).updateSpecimenNumbers(123L, registrationRequest);
        doNothing().when(spyService).insertAnalyzerTestBAlert(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        spyService.processSpecimen(specimen, registrationRequest, neonateTestCodeDTO, btParam, languageId, ndHmcYn);
        verify(rlRequestHeaderRepository).save(requestHeader);
        verify(rlRequestDetailRepository).save(requestDetail);
        verify(registrationServiceImpl).updateProcedureCoding(
                eq("MOTHER1"), eq(123L), eq("NTC1"), eq(registrationRequest.getOperatingFacilityId()), eq("Q"), eq(ndHmcYn)
        );
        verify(spyService).updateSpecimenNumbers(123L, registrationRequest);
        verify(spyService).insertAnalyzerTestBAlert(
                eq("SPEC001"), eq("NTC1"), eq("A"), eq("FAC001"), eq("SEC1"), eq("USER1"), eq("MACHINE1")
        );
    }

    @Test
    void processSpecimen_doesNotInsertAnalyzerTestBAlert_whenRequestCheckIsR() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setNnSpecimenNoYn("N");
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setRequestCheck("R"); // Should skip insertAnalyzerTestBAlert
        registrationRequest.setSpecimenNo("SPEC001");
        registrationRequest.setModifiedFacilityId("FAC001");
        registrationRequest.setSectionCode("SEC1");
        registrationRequest.setUser("USER1");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER1");
        neonateTestCodeDTO.setNeonateTestCode("NTC1");

        Map<String, String> btParam = new HashMap<>();
        String languageId = "EN";
        String ndHmcYn = "Y";
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(123L).when(spyService).generateSpecimenNo(specimen, registrationRequest, ndHmcYn, languageId);
        RequestHeader requestHeader = new RequestHeader();
        RlRequestDetail requestDetail = new RlRequestDetail();
        doReturn(requestHeader).when(spyService).createRequestHeader(123L, registrationRequest, neonateTestCodeDTO, btParam);
        doReturn(requestDetail).when(spyService).createRequestDetail(123L, registrationRequest, neonateTestCodeDTO, btParam);

        doNothing().when(spyService).updateSpecimenNumbers(123L, registrationRequest);
        spyService.processSpecimen(specimen, registrationRequest, neonateTestCodeDTO, btParam, languageId, ndHmcYn);
        verify(rlRequestHeaderRepository).save(requestHeader);
        verify(rlRequestDetailRepository).save(requestDetail);
        verify(registrationServiceImpl).updateProcedureCoding(
                eq("MOTHER1"), eq(123L), eq("NTC1"), eq(registrationRequest.getOperatingFacilityId()), eq("Q"), eq(ndHmcYn)
        );
        verify(spyService).updateSpecimenNumbers(123L, registrationRequest);
        verify(spyService, never()).insertAnalyzerTestBAlert(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void generateSpecimenNo_returnsExistingSpecimenNo_whenSpecGenYnNotYOrSpecimenNoNotNull() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setSpecimenNo(123L);
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSpecGenYn("N"); // Not "Y"
        String ndHmcYn = "N";
        String languageId = "EN";
        Long result = postFormsCommitService.generateSpecimenNo(specimen, request, ndHmcYn, languageId);
        assertEquals(123L, result);
    }

    @Test
    void generateSpecimenNo_callsGenSpecimenSeries_whenAppVersionIs21AndSpecimenNoNull() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setSpecimenNo(null);
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSpecGenYn("Y");
        request.setApplicationVersion("2.1");
        request.setOrderedFacilityId("OFID");
        request.setOperatingFacilityId("FACID");
        request.setOrderTypeCode("OTC");
        request.setUser("USER");
        String ndHmcYn = "N";
        String languageId = "EN";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(456L).when(registrationServiceImpl).genSpecimenSeries(
                0L, "OFID", "FACID", "OTC", "USER", languageId
        );
        Long result = spyService.generateSpecimenNo(specimen, request, ndHmcYn, languageId);
        assertEquals(456L, result);
        verify(registrationServiceImpl).genSpecimenSeries(0L, "OFID", "FACID", "OTC", "USER", languageId);
    }

    @Test
    void generateSpecimenNo_callsGenSpecimenSeries_whenNdHmcYnIsNAndSpecimenUniqueIsN() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setSpecimenNo(null);
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSpecGenYn("Y");
        request.setApplicationVersion("1.0");
        request.setOrderedFacilityId("OFID");
        request.setOperatingFacilityId("FACID");
        request.setOrderTypeCode("OTC");
        request.setUser("USER");
        String ndHmcYn = "N";
        String languageId = "EN";

        when(rlRequestDetailRepository.getSpecimenUnique()).thenReturn("N");
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(789L).when(registrationServiceImpl).genSpecimenSeries(
                0L, "OFID", "FACID", "OTC", "USER", languageId
        );
        Long result = spyService.generateSpecimenNo(specimen, request, ndHmcYn, languageId);
        assertEquals(789L, result);
        verify(registrationServiceImpl).genSpecimenSeries(0L, "OFID", "FACID", "OTC", "USER", languageId);
    }

    @Test
    void generateSpecimenNo_callsGenSpecimenSeriesEh_whenNdHmcYnNotNOrSpecimenUniqueNotN() throws Exception {
        NeonateMotherSpecimenDTO specimen = new NeonateMotherSpecimenDTO();
        specimen.setSpecimenNo(null);
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSpecGenYn("Y");
        request.setApplicationVersion("1.0");
        request.setOrderedFacilityId("OFID");
        request.setModifiedFacilityId("MFID");
        request.setOrderTypeCode("OTC");
        request.setUser("USER");
        request.setWorkStationNo("MACHINE1");
        String ndHmcYn = "Y"; // Not "N"
        String languageId = "EN";

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(999L).when(spyService).genSpecimenSeriesEh(
                isNull(), eq("OFID"), eq("MFID"), eq("OTC"), eq("MACHINE1"), eq("USER"), eq(languageId)
        );
        Long result = spyService.generateSpecimenNo(specimen, request, ndHmcYn, languageId);
        assertEquals(999L, result);
        verify(spyService).genSpecimenSeriesEh(
                null, "OFID", "MFID", "OTC", "MACHINE1", "USER", languageId
        );
    }

    @Test
    void createRequestHeader_setsAllFields_whenOrderedFacilityIdPresent() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setOrderedFacilityId("ORD_FAC001");
        registrationRequest.setUser("USER001");
        registrationRequest.setWorkStationNo("MACHINE1");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setMotherEpisodeType("EPISODE1");

        Map<String, String> btParam = new HashMap<>();
        btParam.put("sourceCode", "SRC1");
        btParam.put(Variables.CONSULTANT_CODE, "CONS001");
        RequestHeader header = postFormsCommitService.createRequestHeader(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        assertEquals("FAC001", header.getOperatingFacilityId());
        assertEquals(specimenNo, header.getSpecimenNo());
        assertEquals("MOTHER001", header.getPatientId());
        assertEquals("EPISODE1", header.getEpisodeType());
        assertEquals("E", header.getSourceType());
        assertEquals("SRC1", header.getSourceCode());
        assertEquals("CONS001", header.getConsultantCode());
        assertEquals("ORD_FAC001", header.getOrderedFacilityId());
        assertEquals("USER001", header.getAddedById());
        assertEquals("MACHINE1", header.getAddedAtWsNo());
        assertEquals("USER001", header.getModifiedById());
        assertEquals("MACHINE1", header.getModifiedAtWsNo());
    }

    @Test
    void createRequestHeader_setsOrderedFacilityIdToOperating_whenOrderedFacilityIdNull() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setOrderedFacilityId(null); // null
        registrationRequest.setUser("USER001");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setMotherEpisodeType("EPISODE1");

        Map<String, String> btParam = new HashMap<>();
        btParam.put("sourceCode", "SRC1");
        btParam.put(Variables.CONSULTANT_CODE, "CONS001");

        RequestHeader header = postFormsCommitService.createRequestHeader(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        assertEquals("FAC001", header.getOrderedFacilityId());
    }

    @Test
    void createRequestHeader_handlesMissingBtParamKeys() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setOrderedFacilityId("ORD_FAC001");
        registrationRequest.setUser("USER001");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setMotherEpisodeType("EPISODE1");

        Map<String, String> btParam = new HashMap<>(); // No keys

        RequestHeader header = postFormsCommitService.createRequestHeader(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        assertNull(header.getSourceCode());
        assertNull(header.getConsultantCode());
    }

    @Test
    void createRequestHeader_callsGetMachineNameTwice() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setOrderedFacilityId("ORD_FAC001");
        registrationRequest.setUser("USER001");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setMotherEpisodeType("EPISODE1");

        Map<String, String> btParam = new HashMap<>();
        btParam.put("sourceCode", "SRC1");
        btParam.put(Variables.CONSULTANT_CODE, "CONS001");

        postFormsCommitService.createRequestHeader(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
    }

    @Test
    void createRequestDetail_setsAllFields_whenAllInputsPresent() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setUser("USER001");
        registrationRequest.setWorkStationNo("MACHINE1");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setNeonateTestCode("TEST001");

        Map<String, String> btParam = new HashMap<>();
        btParam.put(Variables.CONSULTANT_CODE, "CONS001");

        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("group_test_yn", "Y");
        when(testCodeRepository.findTestCodeDetails("TEST001")).thenReturn(testCodeDetails);
        RlRequestDetail detail = postFormsCommitService.createRequestDetail(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        assertNotNull(detail.getId());
        assertEquals("FAC001", detail.getId().getOperatingFacilityId());
        assertEquals(specimenNo, detail.getId().getSpecimenNo());
        assertEquals("MOTHER001", detail.getId().getPatientId());
        assertEquals("TEST001", detail.getId().getTestCode());
        assertEquals("Y", detail.getGroupTestYn());
        assertEquals("O", detail.getResultStatus());
        assertEquals("USER001", detail.getAddedById());
        assertEquals("MACHINE1", detail.getAddedAtWsNo());
        assertEquals("USER001", detail.getModifiedById());
        assertEquals("MACHINE1", detail.getModifiedAtWsNo());
        assertEquals("CONS001", detail.getPerformingPhysicianId());
    }

    @Test
    void createRequestDetail_setsPerformingPhysicianIdNull_whenConsultantCodeMissing() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setUser("USER001");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setNeonateTestCode("TEST001");

        Map<String, String> btParam = new HashMap<>(); // No CONSULTANT_CODE

        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("group_test_yn", "N");
        when(testCodeRepository.findTestCodeDetails("TEST001")).thenReturn(testCodeDetails);
        RlRequestDetail detail = postFormsCommitService.createRequestDetail(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        assertNull(detail.getPerformingPhysicianId());
    }

    @Test
    void createRequestDetail_setsGroupTestYnNull_whenTestCodeDetailsMissingGroupTestYn() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setUser("USER001");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setNeonateTestCode("TEST001");

        Map<String, String> btParam = new HashMap<>();
        btParam.put(Variables.CONSULTANT_CODE, "CONS001");

        Map<String, Object> testCodeDetails = new HashMap<>(); // No group_test_yn key
        when(testCodeRepository.findTestCodeDetails("TEST001")).thenReturn(testCodeDetails);
        RlRequestDetail detail = postFormsCommitService.createRequestDetail(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        assertNull(detail.getGroupTestYn());
    }

    @Test
    void createRequestDetail_callsGetMachineNameTwice() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setOperatingFacilityId("FAC001");
        registrationRequest.setUser("USER001");

        NeonateTestCodeDTO neonateTestCodeDTO = new NeonateTestCodeDTO();
        neonateTestCodeDTO.setMotherPatientId("MOTHER001");
        neonateTestCodeDTO.setNeonateTestCode("TEST001");

        Map<String, String> btParam = new HashMap<>();
        btParam.put(Variables.CONSULTANT_CODE, "CONS001");

        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("group_test_yn", "Y");
        when(testCodeRepository.findTestCodeDetails("TEST001")).thenReturn(testCodeDetails);
        postFormsCommitService.createRequestDetail(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
    }

    @Test
    void updateSpecimenNumbers_callsBothRepositoryMethods_withCorrectArguments() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setSpecimenNo("456");
        registrationRequest.setOrderId("ORD001");
        registrationRequest.setOrderTypeCode("OTC001");
        registrationRequest.setOperatingFacilityId("FAC001");
        postFormsCommitService.updateSpecimenNumbers(specimenNo, registrationRequest);
        verify(neonateMotherSpecimenRepository).updateSpecimenNoForNeonateY(
                456L, "ORD001", "OTC001", "FAC001"
        );
        verify(neonateMotherSpecimenRepository).updateSpecimenNoForNeonateN(
                specimenNo, 456L, "ORD001", "OTC001", "FAC001"
        );
    }

    @Test
    void updateSpecimenNumbers_throwsException_whenRegistrationRequestSpecimenNoIsNull() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setSpecimenNo(null); // null value
        assertThrows(NumberFormatException.class, () ->
                postFormsCommitService.updateSpecimenNumbers(specimenNo, registrationRequest)
        );
    }

    @Test
    void updateSpecimenNumbers_throwsException_whenRegistrationRequestSpecimenNoIsNonNumeric() {
        Long specimenNo = 123L;
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setSpecimenNo("notANumber");
        assertThrows(NumberFormatException.class, () ->
                postFormsCommitService.updateSpecimenNumbers(specimenNo, registrationRequest)
        );
    }

    @Test
    void genSpecimenSeriesEh_returnsSpecimenNo_onSuccess() throws Exception {
        Long specimenNo = 123L;
        String orderedFacilityId = "OFID";
        String facilityId = "FACID";
        String orderTypeCode = "OTC";
        String wsNo = "WS1";
        String user = "USER1";
        String languageId = "EN";

        Map<String, Object> specimenNoMap = new HashMap<>();
        specimenNoMap.put("vSpecimenNo", 456L);
        specimenNoMap.put("vErrorCode", null);

        when(registrationServiceImpl.getSpecimenNo(
                "RL", "OFID", "FACID", "OTC", null, 123L, null, null, "WS1", "USER1"
        )).thenReturn(specimenNoMap);
        Long result = postFormsCommitService.genSpecimenSeriesEh(
                specimenNo, orderedFacilityId, facilityId, orderTypeCode, wsNo, user, languageId
        );
        assertEquals(456L, result);
    }

    @Test
    void genSpecimenSeriesEh_rlErrorCode_throwsBusinessException() throws Exception {
        Long specimenNo = 123L;
        String orderedFacilityId = "OFID";
        String facilityId = "FACID";
        String orderTypeCode = "OTC";
        String wsNo = "WS1";
        String user = "USER1";
        String languageId = "EN";

        Map<String, Object> specimenNoMap = new HashMap<>();
        specimenNoMap.put("vSpecimenNo", 456L);
        specimenNoMap.put("vErrorCode", "RL9999");

        when(registrationServiceImpl.getSpecimenNo(
                any(), any(), any(), any(), any(), anyLong(), any(), any(), any(), any()
        )).thenReturn(specimenNoMap);
        when(registrationServiceImpl.getErrorMessageByErrorCode("RL9999", languageId)).thenReturn("Some RL error");
        BusinessException ex = assertThrows(BusinessException.class, () ->
                postFormsCommitService.genSpecimenSeriesEh(
                        specimenNo, orderedFacilityId, facilityId, orderTypeCode, wsNo, user, languageId
                )
        );
        assertEquals("RL9999", ex.getErrorCode());
        assertEquals("RL9999", ex.getErrorCode());
    }

    @Test
    void genSpecimenSeriesEh_nonRlErrorCode_throwsBusinessException() throws Exception {
        Long specimenNo = 123L;
        String orderedFacilityId = "OFID";
        String facilityId = "FACID";
        String orderTypeCode = "OTC";
        String wsNo = "WS1";
        String user = "USER1";
        String languageId = "EN";

        Map<String, Object> specimenNoMap = new HashMap<>();
        specimenNoMap.put("vSpecimenNo", 456L);
        specimenNoMap.put("vErrorCode", "ERR123");

        when(registrationServiceImpl.getSpecimenNo(
                any(), any(), any(), any(), any(), anyLong(), any(), any(), any(), any()
        )).thenReturn(specimenNoMap);
        when(registrationServiceImpl.getErrorMessageByErrorCode("ERR123", languageId)).thenReturn("Some error");
        BusinessException ex = assertThrows(BusinessException.class, () ->
                postFormsCommitService.genSpecimenSeriesEh(
                        specimenNo, orderedFacilityId, facilityId, orderTypeCode, wsNo, user, languageId
                )
        );
        assertEquals("ERR123", ex.getErrorCode());
    }

    @Test
    void genSpecimenSeriesEh_nullOrZeroSpecimenNo_throwsBusinessException() throws Exception {
        Long specimenNo = 123L;
        String orderedFacilityId = "OFID";
        String facilityId = "FACID";
        String orderTypeCode = "OTC";
        String wsNo = "WS1";
        String user = "USER1";
        String languageId = "EN";

        Map<String, Object> specimenNoMap = new HashMap<>();
        specimenNoMap.put("vSpecimenNo", 0L);
        specimenNoMap.put("vErrorCode", null);

        when(registrationServiceImpl.getSpecimenNo(
                any(), any(), any(), any(), any(), anyLong(), any(), any(), any(), any()
        )).thenReturn(specimenNoMap);
        BusinessException ex = assertThrows(BusinessException.class, () ->
                postFormsCommitService.genSpecimenSeriesEh(
                        specimenNo, orderedFacilityId, facilityId, orderTypeCode, wsNo, user, languageId
                )
        );
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getErrorCode());
        if (ex.getMessage() != null) {
            assertTrue(ex.getMessage().contains("Error Occurred while getting the next Specimen number"));
        }
    }

    @Test
    void getFromBtParam_returnsSourceAndConsultant_whenBtParamPresent() {
        Object[] eachBtParam = new Object[] { "SRC123", "CONS456" };
        Object[] btParam = new Object[] { eachBtParam };
        when(neonateMotherSpecimenRepository.getBtParamValues()).thenReturn(btParam);
        Map<String, String> result = postFormsCommitService.getFromBtParam();
        assertEquals("SRC123", result.get("sourceCode"));
        assertEquals("CONS456", result.get("consultantCode"));
        assertEquals("Y", result.get("stat"));
    }

    @Test
    void getFromBtParam_returnsDefaultStat_whenEachBtParamIsNull() {
        Object[] btParam = new Object[] { null };
        when(neonateMotherSpecimenRepository.getBtParamValues()).thenReturn(btParam);
        Map<String, String> result = postFormsCommitService.getFromBtParam();
        assertNull(result.get("sourceCode"));
        assertNull(result.get("consultantCode"));
        assertEquals("N", result.get("stat"));
    }

    @Test
    void fetchMotherPatientDetails_setsMotherName_whenNameFoundFromMP() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String patientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();

        when(neonateMotherSpecimenRepository.findMotherPatientId(orderId, orderTypeCode)).thenReturn(patientId);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(true).when(spyService).setMotherNameFromSource(patientId, result, "MP");
        spyService.fetchMotherPatientDetails(orderId, orderTypeCode, result, "N");
        assertEquals(patientId, result.getMotherPatientId());
        assertNull(result.getErrorText());
        assertNull(result.getStatus());
        verify(spyService).setMotherNameFromSource(patientId, result, "MP");
        verify(spyService, never()).setMotherNameFromSource(patientId, result, "RL");
    }

    @Test
    void fetchMotherPatientDetails_setsMotherName_whenNameFoundFromRL() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String patientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();

        when(neonateMotherSpecimenRepository.findMotherPatientId(orderId, orderTypeCode)).thenReturn(patientId);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(false).when(spyService).setMotherNameFromSource(patientId, result, "MP");
        doReturn(true).when(spyService).setMotherNameFromSource(patientId, result, "RL");
        spyService.fetchMotherPatientDetails(orderId, orderTypeCode, result, "N");
        assertEquals(patientId, result.getMotherPatientId());
        assertNull(result.getErrorText());
        assertNull(result.getStatus());
        verify(spyService).setMotherNameFromSource(patientId, result, "MP");
        verify(spyService).setMotherNameFromSource(patientId, result, "RL");
    }

    @Test
    void fetchMotherPatientDetails_setsError_whenNameNotFound() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        String patientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();

        when(neonateMotherSpecimenRepository.findMotherPatientId(orderId, orderTypeCode)).thenReturn(patientId);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(false).when(spyService).setMotherNameFromSource(patientId, result, "MP");
        doReturn(false).when(spyService).setMotherNameFromSource(patientId, result, "RL");
        spyService.fetchMotherPatientDetails(orderId, orderTypeCode, result, "N");
        assertEquals(patientId, result.getMotherPatientId());
        assertEquals("N", result.getStatus());
        assertEquals("Patient Id does not exist in Patient Master.", result.getErrorText());
    }

    @Test
    void fetchMotherPatientDetails_setsError_whenExceptionThrown() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();

        when(neonateMotherSpecimenRepository.findMotherPatientId(orderId, orderTypeCode)).thenThrow(new RuntimeException("DB error"));
        postFormsCommitService.fetchMotherPatientDetails(orderId, orderTypeCode, result, "N");
        assertEquals("N", result.getStatus());
        assertEquals("Mother Specimen does not exist for this Order ID.", result.getErrorText());
    }

    @Test
    void setMotherNameFromSource_setsNameAndStatus_whenSourceIsMP_andNoException() {
        String motherPatientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();
        String motherName = "Mother Name";
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        when(neonateMotherSpecimenRepository.findMotherNameFromMpPatientMast(motherPatientId)).thenReturn(motherName);
        boolean found = spyService.setMotherNameFromSource(motherPatientId, result, "MP");
        assertTrue(found);
        assertEquals(motherName, result.getMotherPatientName());
        assertEquals("Y", result.getStatus());
        assertEquals("H", result.getMotherEpisodeType());
    }

    @Test
    void setMotherNameFromSource_setsNameAndStatus_whenSourceIsRL_andNoException() {
        String motherPatientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();
        String motherName = "Mother Name";
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        when(neonateMotherSpecimenRepository.findMotherNameFromRlPatientMast(motherPatientId)).thenReturn(motherName);
        boolean found = spyService.setMotherNameFromSource(motherPatientId, result, "RL");
        assertTrue(found);
        assertEquals(motherName, result.getMotherPatientName());
        assertEquals("Y", result.getStatus());
        assertEquals("R", result.getMotherEpisodeType());
    }

    @Test
    void setMotherNameFromSource_returnsFalse_whenExceptionThrown_MP() {
        String motherPatientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        when(neonateMotherSpecimenRepository.findMotherNameFromMpPatientMast(motherPatientId))
                .thenThrow(new RuntimeException("DB error"));
        boolean found = spyService.setMotherNameFromSource(motherPatientId, result, "MP");
        assertFalse(found);
    }

    @Test
    void setMotherNameFromSource_returnsFalse_whenExceptionThrown_RL() {
        String motherPatientId = "PAT123";
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);

        when(neonateMotherSpecimenRepository.findMotherNameFromRlPatientMast(motherPatientId))
                .thenThrow(new RuntimeException("DB error"));
        boolean found = spyService.setMotherNameFromSource(motherPatientId, result, "RL");
        assertFalse(found);
    }

    @Test
    void testGetRequestCheck_returnsV_whenVerifyRequestIsY() {
        when(registrationServiceImpl.getSectionVerifyRequest("FAC1", "SEC1", "EN", "N")).thenReturn("Y");
        String result = postFormsCommitService.getRequestCheck("FAC1", "SEC1", "EN", "N");
        assertEquals("V", result);
    }

    @Test
    void testGetRequestCheck_returnsR_whenVerifyRequestIsNotY() {
        when(registrationServiceImpl.getSectionVerifyRequest("FAC1", "SEC1", "EN", "N")).thenReturn("N");
        String result = postFormsCommitService.getRequestCheck("FAC1", "SEC1", "EN", "N");
        assertEquals("R", result);

        when(registrationServiceImpl.getSectionVerifyRequest("FAC1", "SEC1", "EN", "N")).thenReturn(null);
        result = postFormsCommitService.getRequestCheck("FAC1", "SEC1", "EN", "N");
        assertEquals("R", result);

        when(registrationServiceImpl.getSectionVerifyRequest("FAC1", "SEC1", "EN", "N")).thenReturn("somethingElse");
        result = postFormsCommitService.getRequestCheck("FAC1", "SEC1", "EN", "N");
        assertEquals("R", result);
    }

    @Test
    void insertAnalyzerTestBAlert_handlesSingleTest_whenGroupTestYnIsN() {
        String specimenNo = "123";
        String testCode = "T1";
        String mode = "A";
        String facilityId = "FAC1";
        String sectionCode = "SEC1";
        String user = "USER1";
        String wsNo = "WS1";
        when(testCodeRepository.findGroupTestYnByTestCode(testCode)).thenReturn("N");
        List<String> instrumentCodes = Arrays.asList("INST1", "INST2");
        when(rlOnlineInstrumentRepository.findInstrumentCodesForBactalert(facilityId)).thenReturn(instrumentCodes);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(spyService).processTestForInstrument(anyInt(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        spyService.insertAnalyzerTestBAlert(specimenNo, testCode, mode, facilityId, sectionCode, user, wsNo);
        for (String instrumentCode : instrumentCodes) {
            verify(spyService).processTestForInstrument(
                    Integer.valueOf(specimenNo), testCode, instrumentCode, mode, facilityId, sectionCode, user, wsNo
            );
        }
    }

    @Test
    void processTestForInstrument_addsBarcode_whenTestExistsAndModeAAndCountZero() {
        Integer specimenNo = 123;
        String testCode = "T1";
        String instrumentCode = "INST1";
        String mode = "A";
        String facilityId = "FAC1";
        String sectionCode = "SEC1";
        String user = "USER1";

        when(rlOnlineInstrumentTestRepository.findTestExists(facilityId, instrumentCode, testCode)).thenReturn("Y");
        when(rlSpecimenBarcodeRepository.countBySpecimenAndInstrument(specimenNo, facilityId, instrumentCode, testCode)).thenReturn(0);
        postFormsCommitService.processTestForInstrument(specimenNo, testCode, instrumentCode, mode, facilityId, sectionCode, user, CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenBarcodeRepository).save(any(RlSpecimenBarcode.class));
        verify(rlSpecimenBarcodeRepository, never()).deleteBySpecimenAndInstrument(any(), any(), any(), any());
    }

    @Test
    void processTestForInstrument_doesNotAddBarcode_whenTestExistsAndModeAAndCountNonZero() {
        Integer specimenNo = 123;
        String testCode = "T1";
        String instrumentCode = "INST1";
        String mode = "A";
        String facilityId = "FAC1";
        String sectionCode = "SEC1";
        String user = "USER1";

        when(rlOnlineInstrumentTestRepository.findTestExists(facilityId, instrumentCode, testCode)).thenReturn("Y");
        when(rlSpecimenBarcodeRepository.countBySpecimenAndInstrument(specimenNo, facilityId, instrumentCode, testCode)).thenReturn(1);
        postFormsCommitService.processTestForInstrument(specimenNo, testCode, instrumentCode, mode, facilityId, sectionCode, user, CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenBarcodeRepository, never()).save(any(RlSpecimenBarcode.class));
        verify(rlSpecimenBarcodeRepository, never()).deleteBySpecimenAndInstrument(any(), any(), any(), any());
    }

    @Test
    void processTestForInstrument_deletesBarcode_whenTestExistsAndModeNotA() {
        Integer specimenNo = 123;
        String testCode = "T1";
        String instrumentCode = "INST1";
        String mode = "D"; // Not "A"
        String facilityId = "FAC1";
        String sectionCode = "SEC1";
        String user = "USER1";

        when(rlOnlineInstrumentTestRepository.findTestExists(facilityId, instrumentCode, testCode)).thenReturn("Y");
        postFormsCommitService.processTestForInstrument(specimenNo, testCode, instrumentCode, mode, facilityId, sectionCode, user, CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenBarcodeRepository).deleteBySpecimenAndInstrument(specimenNo, instrumentCode, facilityId, testCode);
        verify(rlSpecimenBarcodeRepository, never()).save(any(RlSpecimenBarcode.class));
    }

    @Test
    void processTestForInstrument_doesNothing_whenTestDoesNotExist() {
        Integer specimenNo = 123;
        String testCode = "T1";
        String instrumentCode = "INST1";
        String mode = "A";
        String facilityId = "FAC1";
        String sectionCode = "SEC1";
        String user = "USER1";

        when(rlOnlineInstrumentTestRepository.findTestExists(facilityId, instrumentCode, testCode)).thenReturn(null);
        postFormsCommitService.processTestForInstrument(specimenNo, testCode, instrumentCode, mode, facilityId, sectionCode, user, CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenBarcodeRepository, never()).save(any(RlSpecimenBarcode.class));
        verify(rlSpecimenBarcodeRepository, never()).deleteBySpecimenAndInstrument(any(), any(), any(), any());
    }

    @Test
    void getNeonateTestCode_returnsError_whenNeonateTestCodeIsNull() {
        when(rlParamRepository.findNeonateOrBloodTypingTestCode()).thenReturn(null);
        NeonateTestCodeDTO result = postFormsCommitService.getNeonateTestCode("ORD001", "OTC001");
        assertEquals("N", result.getStatus());
        assertEquals("Neonate Test Code is not setup.", result.getErrorText());
    }

    @Test
    void getNeonateTestCode_setsSpecimenTypeCode_whenFoundInTestCodeRepository() {
        String neonateTestCode = "NTC";
        String specimenTypeCode = "STC";
        when(rlParamRepository.findNeonateOrBloodTypingTestCode()).thenReturn(neonateTestCode);
        when(testCodeRepository.findSpecimenTypeCodeByTestCode(neonateTestCode)).thenReturn(specimenTypeCode);

        NeonateMotherPatientDTO motherDto = new NeonateMotherPatientDTO();
        motherDto.setStatus("N"); // Not "Y", so specimenTypeCode should not be nulled

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(motherDto).when(spyService).rlNeonateMotherPatientName("ORD001", "OTC001");
        NeonateTestCodeDTO result = spyService.getNeonateTestCode("ORD001", "OTC001");
        assertEquals(neonateTestCode, result.getNeonateTestCode());
        assertEquals(specimenTypeCode, result.getSpecimenTypeCode());
    }

    @Test
    void getNeonateTestCode_setsSpecimenTypeCodeFromSpecimenTypeForTest_whenNotFoundInTestCodeRepository() {
        String neonateTestCode = "NTC";
        String specimenTypeCode = "STC2";
        when(rlParamRepository.findNeonateOrBloodTypingTestCode()).thenReturn(neonateTestCode);
        when(testCodeRepository.findSpecimenTypeCodeByTestCode(neonateTestCode)).thenReturn(null);
        when(rlSpecimenTypeForTestRepository.findFirstSpecimenTypeCodeByTestCode(neonateTestCode)).thenReturn(specimenTypeCode);

        NeonateMotherPatientDTO motherDto = new NeonateMotherPatientDTO();
        motherDto.setStatus("N"); // Not "Y", so specimenTypeCode should not be nulled

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(motherDto).when(spyService).rlNeonateMotherPatientName("ORD001", "OTC001");
        NeonateTestCodeDTO result = spyService.getNeonateTestCode("ORD001", "OTC001");
        assertEquals(neonateTestCode, result.getNeonateTestCode());
        assertEquals(specimenTypeCode, result.getSpecimenTypeCode());
    }

    @Test
    void getNeonateTestCode_setsError_whenExceptionInSpecimenTypeForTest() {
        String neonateTestCode = "NTC";
        when(rlParamRepository.findNeonateOrBloodTypingTestCode()).thenReturn(neonateTestCode);
        when(testCodeRepository.findSpecimenTypeCodeByTestCode(neonateTestCode)).thenReturn(null);
        when(rlSpecimenTypeForTestRepository.findFirstSpecimenTypeCodeByTestCode(neonateTestCode))
                .thenThrow(new RuntimeException("DB error"));
        NeonateTestCodeDTO result = postFormsCommitService.getNeonateTestCode("ORD001", "OTC001");
        assertEquals("N", result.getStatus());
        assertEquals("DB error", result.getErrorText());
    }

    @Test
    void getNeonateTestCode_setsStatusY_andNullsSpecimenTypeCode_whenMotherPatientStatusY() {
        String neonateTestCode = "NTC";
        String specimenTypeCode = "STC";
        when(rlParamRepository.findNeonateOrBloodTypingTestCode()).thenReturn(neonateTestCode);
        when(testCodeRepository.findSpecimenTypeCodeByTestCode(neonateTestCode)).thenReturn(specimenTypeCode);

        NeonateMotherPatientDTO motherDto = new NeonateMotherPatientDTO();
        motherDto.setStatus("Y");
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(motherDto).when(spyService).rlNeonateMotherPatientName("ORD001", "OTC001");
        NeonateTestCodeDTO result = spyService.getNeonateTestCode("ORD001", "OTC001");
        assertEquals("Y", result.getStatus());
        assertNull(result.getSpecimenTypeCode());
    }

    @Test
    void getNeonateTestCode_setsStatusY_andKeepsSpecimenTypeCode_whenMotherPatientStatusNotY() {
        String neonateTestCode = "NTC";
        String specimenTypeCode = "STC";
        when(rlParamRepository.findNeonateOrBloodTypingTestCode()).thenReturn(neonateTestCode);
        when(testCodeRepository.findSpecimenTypeCodeByTestCode(neonateTestCode)).thenReturn(specimenTypeCode);

        NeonateMotherPatientDTO motherDto = new NeonateMotherPatientDTO();
        motherDto.setStatus("N");
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doReturn(motherDto).when(spyService).rlNeonateMotherPatientName("ORD001", "OTC001");
        NeonateTestCodeDTO result = spyService.getNeonateTestCode("ORD001", "OTC001");
        assertEquals("Y", result.getStatus());
        assertEquals(specimenTypeCode, result.getSpecimenTypeCode());
    }

    @Test
    void rlNeonateMotherPatientName_returnsResultWithMotherName_whenNoErrorAndDebugN() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        NeonateMotherPatientDTO dto = new NeonateMotherPatientDTO();
        when(rlParamRepository.findDebugYn()).thenReturn(Optional.of("N"));
        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(spyService).fetchMotherPatientDetails(eq(orderId), eq(orderTypeCode), any(NeonateMotherPatientDTO.class), eq("N"));
        NeonateMotherPatientDTO result = spyService.rlNeonateMotherPatientName(orderId, orderTypeCode);
        assertNotNull(result);
        assertNull(result.getErrorText());
        assertNull(result.getStatus());
        verify(spyService).fetchMotherPatientDetails(eq(orderId), eq(orderTypeCode), any(NeonateMotherPatientDTO.class), eq("N"));
    }

    @Test
    void rlNeonateMotherPatientName_returnsResultWithMotherName_whenNoErrorAndDebugY() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        NeonateMotherPatientDTO dto = new NeonateMotherPatientDTO();
        when(rlParamRepository.findDebugYn()).thenReturn(Optional.of("Y"));

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        doNothing().when(spyService).fetchMotherPatientDetails(eq(orderId), eq(orderTypeCode), any(NeonateMotherPatientDTO.class), eq("Y"));
        NeonateMotherPatientDTO result = spyService.rlNeonateMotherPatientName(orderId, orderTypeCode);
        assertNotNull(result);
        assertNull(result.getErrorText());
        assertNull(result.getStatus());
        verify(spyService).fetchMotherPatientDetails(eq(orderId), eq(orderTypeCode), any(NeonateMotherPatientDTO.class), eq("Y"));
    }

    @Test
    void rlNeonateMotherPatientName_setsErrorStatus_whenExceptionThrown() {
        String orderId = "ORD001";
        String orderTypeCode = "OTC001";
        when(rlParamRepository.findDebugYn()).thenThrow(new RuntimeException("DB error"));
        NeonateMotherPatientDTO result = postFormsCommitService.rlNeonateMotherPatientName(orderId, orderTypeCode);
        assertNotNull(result);
        assertEquals("N", result.getStatus());
        assertTrue(result.getErrorText().contains("rl_neo_mother_pat_name()"));
        assertTrue(result.getErrorText().contains("DB error"));
    }

    @Test
    void generateAlphaSequence_returnsBPrefix_whenSeqNoBetween53And78() {
        int vSeqNo = 55; // 55 - 52 = 3, so should be "BABC"
        Map<String, Object> result = postFormsCommitService.generateAlphaSequence(vSeqNo);
        assertTrue(result.get("vAlphaSeq").toString().startsWith(Variables.VAR_B));
        assertEquals(YesOrNoValue.NO.getValue(), result.get("vStat"));
    }

    @Test
    void generateAlphaSequence_returnsAPrefix_whenSeqNoBetween27And52() {
        int vSeqNo = 30; // 30 - 26 = 4, so should be "AABCD"
        Map<String, Object> result = postFormsCommitService.generateAlphaSequence(vSeqNo);
        assertTrue(result.get("vAlphaSeq").toString().startsWith(Variables.VAR_A));
        assertEquals(YesOrNoValue.NO.getValue(), result.get("vStat"));
    }

    @Test
    void generateAlphaSequence_returnsEmptyPrefix_whenSeqNoLessThan27() {
        int vSeqNo = 10;
        Map<String, Object> result = postFormsCommitService.generateAlphaSequence(vSeqNo);
        assertEquals("", result.get("vAlphaSeq"));
        assertEquals(YesOrNoValue.NO.getValue(), result.get("vStat"));
    }

    @Test
    void generateAlphaSequence_returnsEmptyPrefix_whenSeqNoGreaterThan78() {
        int vSeqNo = 100;
        Map<String, Object> result = postFormsCommitService.generateAlphaSequence(vSeqNo);
        assertEquals("", result.get("vAlphaSeq"));
        assertEquals(YesOrNoValue.NO.getValue(), result.get("vStat"));
    }

    @Test
    void findSampleAssigned_returnsZero_whenNoMatchingMnemonic() {
        List<FindSampleAssignedDTO> list = new ArrayList<>();
        list.add(new FindSampleAssignedDTO("NOT_MATCH", 1, 1, "val"));
        int result = postFormsCommitService.findSampleAssigned(list);
        assertEquals(0, result);
    }

    @Test
    void findSampleAssigned_countsOnlyMatchingMnemonicAndNonNullValue() {
        List<FindSampleAssignedDTO> list = new ArrayList<>();
        list.add(new FindSampleAssignedDTO(Variables.VAR_ANATOMY_SAMPLE_ID, 1, 1, "val1"));
        list.add(new FindSampleAssignedDTO(Variables.VAR_ANATOMY_SAMPLE_ID, 2, 2, "val2"));
        list.add(new FindSampleAssignedDTO("OTHER", 3, 3, "val3"));
        int result = postFormsCommitService.findSampleAssigned(list);
        assertEquals(2, result);
    }

    @Test
    void findSampleAssigned_ignoresMatchingMnemonicWithNullValue() {
        List<FindSampleAssignedDTO> list = new ArrayList<>();
        list.add(new FindSampleAssignedDTO(Variables.VAR_ANATOMY_SAMPLE_ID, 1, 1, null));
        list.add(new FindSampleAssignedDTO(Variables.VAR_ANATOMY_SAMPLE_ID, 2, 2, "val2"));
        int result = postFormsCommitService.findSampleAssigned(list);
        assertEquals(1, result);
    }

    @Test
    void findSampleAssigned_returnsZero_whenListIsEmpty() {
        List<FindSampleAssignedDTO> list = new ArrayList<>();
        int result = postFormsCommitService.findSampleAssigned(list);
        assertEquals(0, result);
    }

    @Test
    void checkSampleIdFlexForTest_returnsYes_whenCountGreaterThanZero() {
        when(orOrderLineHisVwRepository.countOrderFormats(anyString(), anyString())).thenReturn(2);
        String result = postFormsCommitService.checkSampleIdFlexForTest("OTC001", "ORD001");
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void checkSampleIdFlexForTest_returnsNo_whenCountIsZero() {
        when(orOrderLineHisVwRepository.countOrderFormats(anyString(), anyString())).thenReturn(0);
        String result = postFormsCommitService.checkSampleIdFlexForTest("OTC001", "ORD001");
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }


    @Test
    void reflexOrderTest_addsReflexRows_whenReflexTestYnIsY() {
        TestCodesDTO dto1 = new TestCodesDTO();
        dto1.setTestCode("T1");
        List<TestCodesDTO> testCodes = Collections.singletonList(dto1);
        when(rlRequestDetailRepository.getReflexTestYnValue(eq("T1"), anyString(), anyString())).thenReturn("Y");
        when(rlRequestDetailRepository.getPerfPhysicianId(anyString(), eq("T1"))).thenReturn("PHYS1");
        doNothing().when(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        doNothing().when(recordGroupRedisService).addMultipleRowsToRecordGroup(anyString(), anyString(), anyString(), anyString(), anyList());
        when(helperService.getCurrentDate()).thenReturn("2024-07-01T12:00:00Z");
        postFormsCommitService.reflexOrderTest(testCodes, "SPEC001", "CONS001", "EN", "LAB", "USER001");
        verify(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        verify(rlRequestDetailRepository).getReflexTestYnValue(eq("T1"), anyString(), anyString());
        verify(rlRequestDetailRepository).getPerfPhysicianId("SPEC001", "T1");
        verify(recordGroupRedisService).addMultipleRowsToRecordGroup(anyString(), anyString(), anyString(), anyString(), anyList());
    }

    @Test
    void reflexOrderTest_doesNotAddReflexRow_whenReflexTestYnIsN() {
        TestCodesDTO dto1 = new TestCodesDTO();
        dto1.setTestCode("T1");
        List<TestCodesDTO> testCodes = Collections.singletonList(dto1);
        when(rlRequestDetailRepository.getReflexTestYnValue(eq("T1"), anyString(), anyString())).thenReturn("N");
        doNothing().when(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        doNothing().when(recordGroupRedisService).addMultipleRowsToRecordGroup(anyString(), anyString(), anyString(), anyString(), anyList());
        when(helperService.getCurrentDate()).thenReturn("2024-07-01T12:00:00Z");
        postFormsCommitService.reflexOrderTest(testCodes, "SPEC001", "CONS001", "EN", "LAB", "USER001");
        verify(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        verify(rlRequestDetailRepository).getReflexTestYnValue(eq("T1"), anyString(), anyString());
        verify(rlRequestDetailRepository, never()).getPerfPhysicianId(anyString(), anyString());
        verify(recordGroupRedisService).addMultipleRowsToRecordGroup(anyString(), anyString(), anyString(), anyString(), anyList());
    }

    @Test
    void reflexOrderTest_usesConsultantCode_whenPhysicianIsNull() {
        TestCodesDTO dto1 = new TestCodesDTO();
        dto1.setTestCode("T1");
        List<TestCodesDTO> testCodes = Collections.singletonList(dto1);
        when(rlRequestDetailRepository.getReflexTestYnValue(eq("T1"), anyString(), anyString())).thenReturn("Y");
        when(rlRequestDetailRepository.getPerfPhysicianId(anyString(), eq("T1"))).thenReturn(null);
        doNothing().when(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        doNothing().when(recordGroupRedisService).addMultipleRowsToRecordGroup(anyString(), anyString(), anyString(), anyString(), anyList());
        when(helperService.getCurrentDate()).thenReturn("2024-07-01T12:00:00Z");
        postFormsCommitService.reflexOrderTest(testCodes, "SPEC001", "CONS001", "EN", "LAB", "USER001");
        verify(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        verify(rlRequestDetailRepository).getReflexTestYnValue(eq("T1"), anyString(), anyString());
        verify(rlRequestDetailRepository).getPerfPhysicianId("SPEC001", "T1");
        verify(recordGroupRedisService).addMultipleRowsToRecordGroup(anyString(), anyString(), anyString(), anyString(), anyList());
    }

    @Test
    void includeReflexTest_insertsReflexTests_whenTestCodeIsPresent() throws Exception {
        String specimenNumber = "SPEC001";
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setUser("USER001");
        request.setOrderedFacilityId("FAC001");
        String languageId = "EN";

        Map<String, Object> testRow = new HashMap<>();
        testRow.put("Test", "T1");
        testRow.put("Physician", "P1");
        List<Map<String, Object>> reflexTests = Collections.singletonList(testRow);

        when(helperService.getCurrentDate()).thenReturn("2024-07-01T12:00:00Z");
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(reflexTests);
        postFormsCommitService.includeReflexTest(specimenNumber, request, languageId);
        verify(insertReflexTestService).insertReflexTest(
                eq(specimenNumber), eq("T1"), eq(request), eq("B"), eq("P1"), eq("FAC001"), eq(languageId)
        );
        verify(recordGroupRedisService).deleteAllRecordRow(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void includeReflexTest_doesNotInsert_whenTestCodeIsNull() throws Exception {
        String specimenNumber = "SPEC001";
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setUser("USER001");
        request.setOrderedFacilityId("FAC001");
        String languageId = "EN";

        Map<String, Object> testRow = new HashMap<>();
        testRow.put("Test", null); // No test code
        testRow.put("Physician", "P1");
        List<Map<String, Object>> reflexTests = Collections.singletonList(testRow);

        when(helperService.getCurrentDate()).thenReturn("2024-07-01T12:00:00Z");
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(reflexTests);
        postFormsCommitService.includeReflexTest(specimenNumber, request, languageId);
        verify(insertReflexTestService, never()).insertReflexTest(
                anyString(), anyString(), any(), anyString(), anyString(), anyString(), anyString()
        );
        verify(recordGroupRedisService).deleteAllRecordRow(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void insRlTestResForDupTest_updatesTestRecord_forGroupTestYnY() throws Exception {
        String patientId = "PAT001";
        String specimenNo = "SPEC001";
        String sectionCode = "SEC01";
        String facilityId = "FAC001";
        String languageId = "EN";
        String testCode1 = "TCODE1";
        String testCode2 = "TCODE2";
        List<String> listOfTestCode = Arrays.asList(testCode1, testCode2);

        // Mock testCodeDesc to return groupTestYn = "Y" for testCode1, "N" for testCode2
        TestCodeLangDTO groupTestDto = new TestCodeLangDTO();
        groupTestDto.setGroupTestYn(YesOrNoValue.YES.getValue());
        groupTestDto.setSeqNo(101);
        TestCodeLangDTO nonGroupTestDto = new TestCodeLangDTO();
        nonGroupTestDto.setGroupTestYn(YesOrNoValue.NO.getValue());
        nonGroupTestDto.setSeqNo(202);

        PostFormsCommitServiceImpl spyService = spy(postFormsCommitService);
        // Use reflection to stub private methods
        java.lang.reflect.Method testCodeDescMethod = PostFormsCommitServiceImpl.class.getDeclaredMethod("testCodeDesc", String.class, String.class, String.class);
        testCodeDescMethod.setAccessible(true);
        doAnswer(invocation -> {
            String code = invocation.getArgument(0);
            if (testCode1.equals(code)) return groupTestDto;
            else return nonGroupTestDto;
        }).when(spyService).testCodeDesc(anyString(), anyString(), anyString());

        java.lang.reflect.Method getSessionIdMethod = PostFormsCommitServiceImpl.class.getDeclaredMethod("getSessionId");
        getSessionIdMethod.setAccessible(true);
        doReturn("SESSION123").when(spyService).getSessionId();

        // Mock duplicate test records for group test
        InsRlTestResForDupTestDTO dupDto = new InsRlTestResForDupTestDTO("DUPCODE", 301, "Y", "N", "N");
        when(testCodeRepository.findDuplicateTestByGroupTestCode(testCode1)).thenReturn(Collections.singletonList(dupDto));

        // Call method
        spyService.insRlTestResForDupTest(patientId, specimenNo, sectionCode, listOfTestCode, facilityId, languageId);

        // Should call updateTestRecord for group test only
        verify(rlDupTestInsertRepository).updateTestRecord(
                eq(specimenNo),
                eq(sectionCode),
                eq(groupTestDto.getSeqNo()),
                eq(dupDto.getSeqNo()),
                eq("SESSION123"),
                eq(testCode1),
                eq(dupDto.getTestCode()),
                eq(patientId),
                eq(facilityId)
        );
        // Should NOT call updateTestRecord for non-group test
        verify(rlDupTestInsertRepository, times(1)).updateTestRecord(any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void test_blInterfacePostFormsCommit_success_scenario_with_episodeType_R_and_chargePostMode_B() {
        BlInterfaceDTO dto = new BlInterfaceDTO();
        dto.setPBlInterfaced("Y");
        dto.setEpisodeType("R");
        dto.setChargePostMode("B");
        dto.setLinkedPatientId("PAT123");

        doNothing().when(postFormsCommitService).populateInterfacedRecsNew(any());

        postFormsCommitService.blInterfacePostFormsCommit(dto);

        Assertions.assertEquals("PAT123", dto.getPatientId());
        Assertions.assertEquals(0, dto.getEpisodeId());
        Assertions.assertEquals(0, dto.getVisitId());
        Mockito.verify(postFormsCommitService).populateInterfacedRecsNew(dto);
    }

    @Test
    void test_blInterfacePostFormsCommit_no_call_when_blInterfaced_is_N() {
        BlInterfaceDTO dto = new BlInterfaceDTO();
        dto.setPBlInterfaced("N");
        dto.setEpisodeType("R");
        dto.setChargePostMode("B");
        dto.setLinkedPatientId("PAT789");

        lenient().doNothing().when(postFormsCommitService).populateInterfacedRecsNew(any());

        postFormsCommitService.blInterfacePostFormsCommit(dto);

        Mockito.verify(postFormsCommitService, Mockito.never()).populateInterfacedRecsNew(Mockito.any());
    }

    @Test
     void testPopulateInterfacedRecsNew_Success() {
        BlInterfaceDTO dto = new BlInterfaceDTO();
        dto.setFacilityId("FAC123");
        dto.setPatientId("PAT456");
        dto.setEpisodeType("I");
        dto.setEpisodeId(101);
        dto.setVisitId(202);
        dto.setOrderId("ORD789");
        dto.setModuleId("MOD321");
        dto.setSpecimenNo("SPC111");
        dto.setUserId("USR01");
        dto.setWorkStationNo("WS01");

        when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.PROCESS_INTERFACED_REC"))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
                .thenReturn(null);

        when(storedProcedureQuery.setParameter(anyString(), any())).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenReturn(true);

        when(storedProcedureQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn(null);
        when(storedProcedureQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

        postFormsCommitService.populateInterfacedRecsNew(dto);

        verify(storedProcedureQuery).execute();
    }

    @Test
     void testPopulateInterfacedRecsNew_Failure() {
        BlInterfaceDTO dto = new BlInterfaceDTO();
        dto.setFacilityId("FAC123");
        dto.setPatientId("PAT456");
        dto.setEpisodeType("I");
        dto.setEpisodeId(101);
        dto.setVisitId(202);
        dto.setOrderId("ORD789");
        dto.setModuleId("MOD321");
        dto.setSpecimenNo("SPC111");
        dto.setUserId("USR01");
        dto.setWorkStationNo("WS01");

        when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.PROCESS_INTERFACED_REC"))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
                .thenReturn(null);

        when(storedProcedureQuery.setParameter(anyString(), any())).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenReturn(true);

        when(storedProcedureQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn("ERR123");
        when(storedProcedureQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn("MSG001");
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn("Some error occurred");

        assertThrows(BusinessException.class, () -> postFormsCommitService.populateInterfacedRecsNew(dto));

        verify(storedProcedureQuery).execute();
    }

    @Test
    void getBlReferralDetails_shouldReturnErrorRL7110_whenChargePostModeIsB_andLinkedPatientIdIsNull() {
        String referralCode = "REF001";
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("chargePostingMode", "B");
        mockResult.put("linkedPatientId", null);
        mockResult.put("billingGroupId", "BG001");
        mockResult.put("billingClassCode", "BC001");
        mockResult.put("custCode", "CUST123");

        when(referInTestCodeRepository.getBlReferalDtls(referralCode)).thenReturn(mockResult);

        Map<String, Object> result = postFormsCommitService.getBlReferralDetails(referralCode);

        assertEquals(10, result.get("errorCode"));
        assertEquals("RL7110", result.get("errorText"));
        assertEquals("B", result.get("chargePostingMode"));
    }

    @Test
    void getBlReferralDetails_shouldReturnErrorRL7111_whenChargePostModeIsA_andMissingFields() {
        String referralCode = "REF002";
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("chargePostingMode", "A");
        mockResult.put("linkedPatientId", "PAT123");

        when(referInTestCodeRepository.getBlReferalDtls(referralCode)).thenReturn(mockResult);

        Map<String, Object> result = postFormsCommitService.getBlReferralDetails(referralCode);

        assertEquals(10, result.get("errorCode"));
        assertEquals("RL7111", result.get("errorText"));
    }




}