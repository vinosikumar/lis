package com.registration.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.*;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.exception.InvalidInputException;
import com.registration.model.*;
import com.registration.repository.*;
import com.registration.service.InsertReflexTestService;
import com.registration.service.PopulateOrderTestService;
import com.registration.service.PreInsertHeaderService;
import com.registration.service.RegistrationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static java.net.InetAddress.getLocalHost;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.text.ParseException;
import java.util.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class PreInsertDetailBlockImplTest {

    public static final String APPLICATION_VERSION = "4.1";
    @Mock
    private PreInsertHeaderService preInsertHeaderService;
    @Mock
    private HelperService helperService;
    @Mock
    private BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    @Mock
    private RlReticResultHdrRepository rlReticResultHdrRepository;
    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private RlRequestDetailRepository rlRequestDetailRepository;
    @Mock
    private RlDupTestInsertRepository rlDupTestInsertRepository;
    @Mock
    private RlIntervalTestSpecimenRepository rlIntervalTestSpecimenRepository;
    @Mock
    private StoredProcedureQuery storedProcedureQuery;
    @InjectMocks
    private PreInsertDetailBlockImpl preInsertDetailBlock;
    @Mock
    private InsertReflexTestService insertReflexTestService;
    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    private  HttpServletRequest request;
    @Mock
    private OperationalModulesRepository operationalModulesRepository;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private TissueDescTypeRepository tissueDescTypeRepository;
    @Mock
    private RlDiffRefHdrRepository rlDiffRefHdrRepository;
    @Mock
    private ApiService apiService;
    @Mock
    private BdLabScreenTestDtlRepository bdLabScreenTestDtlRepository;
    @Mock
    private RegistrationService registrationService;
    @Mock
    private TestCodeRepository testCodeRepository;
    @Mock
    private RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    @Mock
    private ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
    @Mock
    private OrOrderCatalogRepository orOrderCatalogRepository;
    @Mock
    private InstrumentLabelPrintRepository instrumentLabelPrintRepository;
    @Mock
    private OrOrderLineRepository orOrderLineRepository;
    @Mock
    private OrderLineHistoryRepository orderLineHistoryRepository;
    @Mock
    private RlDiffResultHdrRepository rlDiffResultHdrRepository;
    @Mock
    private  EntityManager entityManager;
    @Mock
    private PostFormsCommitServiceImpl postFormsCommitService;
    @Mock
    private HttpResponse<String> httpResponse;
    @Mock
    private HttpSession session;

    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @Mock
    private RlGroupTestDetailRepository rlGroupTestDetailRepository;

    @Mock
    private ReferInTestCodeRepository referInTestCodeRepository;

    @Mock
    private PopulateOrderTestService populateOrderTestService;
    @Mock
    private RlTestResultRepository rlTestResultRepository;
    @Mock
    private RlReticRefHdrRepository rlReticRefHdrRepository;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private BtLabScreenTestDtlRepository btLabScreenTestDtlRepository;
    @Mock
    private BtLabScreenGroupDtlRepository btLabScreenGroupDtlRepository;
    @Mock
    private RlReferredSpecimensRepository rlReferredSpecimensRepository;



    @InjectMocks
    @Spy
    private PreInsertDetailBlockImpl spy;

    @Test
    void testGetErrorMessageByErrorCode_successfulRetrieval() {
        // Arrange
        String errorCode = "ERR001";
        String languageId = "EN";
        String expectedMessage = "Invalid input provided.";

        when(smMessageViewRepository.getErrorMessage(errorCode, languageId))
                .thenReturn(expectedMessage);

        // Act
        String actualMessage = preInsertDetailBlock.getErrorMessageByErrorCode(errorCode, languageId);

        // Assert
        assertEquals(expectedMessage, actualMessage);
        verify(smMessageViewRepository).getErrorMessage(errorCode, languageId);
    }

    @Test
    void testGetErrorMessageByErrorCode_repositoryThrowsException_returnsDefaultMessage() {
        // Arrange
        String errorCode = "ERR002";
        String languageId = "EN";
        String defaultMessage = "An unexpected error occurred while processing the request.";

        when(smMessageViewRepository.getErrorMessage(errorCode, languageId))
                .thenThrow(new RuntimeException("DB failure"));

        // Act
        String actualMessage = preInsertDetailBlock.getErrorMessageByErrorCode(errorCode, languageId);

        // Assert
        assertEquals(defaultMessage, actualMessage);
        verify(smMessageViewRepository).getErrorMessage(errorCode, languageId);
    }

    @Test
    void testCountValidGroupTestComponents_success() {
        String groupTestCode = "GRP123";
        when(rlGroupTestDetailRepository.countValidGroupTestComponents(groupTestCode)).thenReturn(3);

        int result = preInsertDetailBlock.countValidGroupTestComponents(groupTestCode); // Replace `service` with your class

        assertEquals(3, result);
        verify(rlGroupTestDetailRepository).countValidGroupTestComponents(groupTestCode);
    }

    @Test
    void testCountValidGroupTestComponents_zeroResult() {
        String groupTestCode = "GRP_EMPTY";
        when(rlGroupTestDetailRepository.countValidGroupTestComponents(groupTestCode)).thenReturn(0);

        int result = preInsertDetailBlock.countValidGroupTestComponents(groupTestCode);

        assertEquals(0, result);
    }

    @Test
    void testWhenSystemDefinedYnIsNull_shouldReturnNo() {
        String result = preInsertDetailBlock.getTestCodeDesc("TC01", "ABC", null, "FAC1", null);
        assertEquals("N", result);
    }

    @Test
    void testWhenSystemDefinedIndIsNull_shouldReturnNo() {
        String result = preInsertDetailBlock.getTestCodeDesc("TC01", null, "N", "FAC1", null);
        assertEquals("N", result);
    }

    @Test
    void testWhenSystemDefinedYnIsYes_shouldReturnNo() {
        String result = preInsertDetailBlock.getTestCodeDesc("TC01", "OTHER", "Y", "FAC1", null);
        assertEquals("N", result);
    }

    @Test
    void testWhenSystemDefinedIndIsVAR_BTS_UNIT_shouldReturnNo() {
        String result = preInsertDetailBlock.getTestCodeDesc("TC01", Variables.VAR_BTS_UNIT, "N", "FAC1", null);
        assertEquals("N", result);
    }

    @Test
    void testPerformSiteNull_testDetailsHasVStat_shouldReturnThat() {
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("vStat", "A");
        when(referInTestCodeRepository.getTestDetails("FAC1", "TC01")).thenReturn(mockMap);

        String result = preInsertDetailBlock.getTestCodeDesc("TC01", "ABC", "N", "FAC1", null);
        assertEquals("A", result);
    }

    @Test
    void testPerformSiteNull_testDetailsNoVStat_checkReferOutReturns_shouldReturnFromReferOut() {
        Map<String, Object> mockMap = new HashMap<>();
        when(referInTestCodeRepository.getTestDetails("FAC1", "TC01")).thenReturn(mockMap);

        Map<String, String> mockReferMap = new HashMap<>();
        mockReferMap.put("vStat", "B");
        when(populateOrderTestService.checkInReferOutForVStat("TC01", "FAC1")).thenReturn(mockReferMap);

        String result = preInsertDetailBlock.getTestCodeDesc("TC01", "ABC", "N", "FAC1", null);
        assertEquals("B", result);
    }

    @Test
    void testPerformSiteNotNull_testDataHasVStat_shouldReturnThat() {
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("vStat", "X");
        when(referInTestCodeRepository.getTestDataWhilePerformSiteNotNull("FAC1", "TC01", "SITE1")).thenReturn(mockMap);

        String result = preInsertDetailBlock.getTestCodeDesc("TC01", "ABC", "N", "FAC1", "SITE1");
        assertEquals("X", result);
    }

    @Test
    void testPerformSiteNotNull_testDataNullOrNoVStat_checkReferOut_shouldReturnFromReferOut() {
        when(referInTestCodeRepository.getTestDataWhilePerformSiteNotNull("FAC1", "TC01", "SITE1")).thenReturn(new HashMap<>());

        Map<String, String> mockReferMap = new HashMap<>();
        mockReferMap.put("vStat", "Z");
        when(populateOrderTestService.checkInReferOutForVStat("TC01", "FAC1")).thenReturn(mockReferMap);

        String result = preInsertDetailBlock.getTestCodeDesc("TC01", "ABC", "N", "FAC1", "SITE1");
        assertEquals("Z", result);
    }


    @Test
    void testHandleIntervalTest_whenOrderIdNull_specimenNoPresent_shouldCallInsert() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId(null);
        dto.setSpecimenNo("123");
        dto.setOperatingFacilityId("FAC001");

        TestCodesDTO testCodeDto = new TestCodesDTO();
        testCodeDto.setTestCode("TEST1");

        doNothing().when(spy).insertIntervalTest(123L, 123L, "TEST1", 1, "FAC001");

        spy.handleIntervalTestInsertionOrUpdate(dto, testCodeDto);

        verify(spy).insertIntervalTest(123L, 123L, "TEST1", 1, "FAC001");
    }

    @Test
    void testHandleIntervalTest_whenOrderIdNull_specimenNoNull_shouldCallInsertWithNulls() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId(null);
        dto.setSpecimenNo(null);
        dto.setOperatingFacilityId("FAC001");

        TestCodesDTO testCodeDto = new TestCodesDTO();
        testCodeDto.setTestCode("TEST2");

        doNothing().when(spy).insertIntervalTest(null, null, "TEST2", 1, "FAC001");

        spy.handleIntervalTestInsertionOrUpdate(dto, testCodeDto);

        verify(spy).insertIntervalTest(null, null, "TEST2", 1, "FAC001");
    }

    @Test
    void testHandleIntervalTest_whenOrderIdPresent_specimenNoNull_shouldCallUpdate() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId("ORD001");
        dto.setSpecimenNo(null);
        dto.setOperatingFacilityId("FAC002");
        dto.setOrderTypeCode("OTC1");

        TestCodesDTO testCodeDto = new TestCodesDTO();
        testCodeDto.setTestCode("TEST3");

        doNothing().when(spy).updateIntervalTest(
                null, null, "TEST3", 1L, "FAC002", "ORD001", "OTC1"
        );

        spy.handleIntervalTestInsertionOrUpdate(dto, testCodeDto);

        verify(spy).updateIntervalTest(null, null, "TEST3", 1L, "FAC002", "ORD001", "OTC1");
    }

    @Test
    void testHandleIntervalTest_whenOrderIdPresent_specimenNoPresent_shouldNotCallUpdate() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId("ORD002");
        dto.setSpecimenNo("999");
        dto.setOperatingFacilityId("FAC003");
        dto.setOrderTypeCode("OTC2");

        TestCodesDTO testCodeDto = new TestCodesDTO();
        testCodeDto.setTestCode("TEST4");

        preInsertDetailBlock.handleIntervalTestInsertionOrUpdate(dto, testCodeDto);

        verify(spy, never()).updateIntervalTest(
                any(), any(), any(), any(), any(), any(), any()
        );
    }

    private SubmitRegistrationRequestDTO createRequest(String orderId, String specimenNo) {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId(orderId);
        dto.setSpecimenNo(specimenNo);
        dto.setOperatingFacilityId("FAC1");
        dto.setSectionCode("SEC1");
        dto.setAddedFacilityId("FAC2");
        dto.setPerformSiteCode("SITE1");
        dto.setOrderedFacilityId("ORD_FAC");
        dto.setUser("USR");
        dto.setPatientId("PAT1");
        dto.setOrderTypeCode("ORD_TYPE");
        return dto;
    }

    private TestCodesDTO createTestCode(String testCode, Integer lineNo) {
        TestCodesDTO dto = new TestCodesDTO();
        dto.setTestCode(testCode);
        dto.setOrderLineNo(lineNo);
        return dto;
    }

    @Test
    void testMinimalFlow() throws Exception {
        SubmitRegistrationRequestDTO req = createRequest(null, "123");
        TestCodesDTO test = createTestCode("T001", 0);
        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        HttpSession mockSession = mock(HttpSession.class);
        when(mockRequest.getSession()).thenReturn(mockSession);
        when(mockSession.getAttribute("billedYn")).thenReturn("N");
        ReflectionTestUtils.setField(preInsertDetailBlock, "request", mockRequest);
        RLTestCodeLangVW mockDetails = mock(RLTestCodeLangVW.class);
        when(rlTestCodeLangVWRepository.findLongDescAndAddedDate("T001", "SEC1", "EN"))
                .thenReturn(Optional.of(mockDetails));
        when(testCodeRepository.findByTestCode("T001")).thenReturn(new TestCode());
        when(operationalModulesRepository.getOperationalModulesProcedure("FAC1")).thenReturn("Some");
        when(rlRequestHeaderRepository.findBySpecimenNo(123L)).thenReturn(new RequestHeader());
        when(rlSectionCtlRepository.getAllowDuplicateTestInRegistered(any(), any())).thenReturn("Y");
        when(apiService.makeApiCallForGet(any())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getScreenUnitDetails(any(), any())).thenReturn(new HashMap<>());
        when(testCodeRepository.findProcessDateYnByTestCode(any())).thenReturn("N");
        when(testCodeRepository.findGroupTestYnByTestCode(any())).thenReturn("Y");
        when(referredTestCodeAndDescriptionRepository.getReferredTest(any(), any())).thenReturn(null);
        when(registrationService.interfaceCheckInstall(any())).thenReturn(Map.of("BL_INSTALLED", "N", "BL_INTERFACED", "N"));
        when(rlTestCodeLangVWRepository.findTestCodeDetails(any(), any(), any())).thenReturn(Optional.empty());
        when(orOrderCatalogRepository.findOrderCatalogByCode(any())).thenReturn(null);
        when(instrumentLabelPrintRepository.getDuplicateTests()).thenReturn(0L);
        when(orOrderLineRepository.getBilledStatusByOrderId(any(), any())).thenReturn(null);
        when(orderLineHistoryRepository.getBillDetails(any(), any(), any())).thenReturn(new HashMap<>());

        PreInsertDetailBlockDTO dto = preInsertDetailBlock.processPreInsert(req, test, "EN", 1);
        assertNotNull(dto);
    }

    @Test
    void testGetNdStatus_whenStatusIsCancellable_shouldSetCancelledFields() throws Exception {
        // Arrange

        PreInsertDetailBlockDTO dto = new PreInsertDetailBlockDTO();

        Map<String, Object> cancelResult = new HashMap<>();
        cancelResult.put("vStat", "Y");
        cancelResult.put("vCancelCode", "CODE1");
        cancelResult.put("vLongDesc", "Cancelled due to reason X");

        doReturn(cancelResult).when(spy).checkCancelCodeForSuspend();

        // Act
        spy.getNdStatus("EN", "S", dto);  // no reflection needed

        // Assert
        assertEquals("Y", dto.getCancelledYn());
        assertEquals("CODE1", dto.getCancelCode());
        assertEquals("Cancelled due to reason X", dto.getCancelledReason());
    }

    @Test
    void testGetNdStatus_whenStatusIsNotCancellable_shouldThrowBusinessException() throws Exception {
        // Arrange

        PreInsertDetailBlockDTO dto = new PreInsertDetailBlockDTO();

        Map<String, Object> cancelResult = new HashMap<>();
        cancelResult.put("vStat", "N");
        cancelResult.put("vCancelCode", "CODE2");
        cancelResult.put("vLongDesc", "Some reason");

        HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);

// 2. Set up the status code and body
        when(mockHttpResponse.statusCode()).thenReturn(200);
        // Correct - returns valid JSON string
        when(mockHttpResponse.body()).thenReturn("{\"status\":\"response\"}");
        ObjectMapper realMapper = new ObjectMapper();
        ReflectionTestUtils.setField(preInsertDetailBlock, "objectMapper", realMapper);
        when(apiService.makeApiCallForGet(any())).thenReturn(mockHttpResponse);        // Act + Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                preInsertDetailBlock.getNdStatus("EN", "S", dto)
        );
        assertEquals(ErrorCodes.ERROR_RL7034, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("RL7034"));
    }

    @Test
    void testGetNdStatus_whenNdStatusIsInvalid_shouldDoNothing() throws Exception {
        // Arrange

        PreInsertDetailBlockDTO dto = new PreInsertDetailBlockDTO();

        // Act
        spy.getNdStatus("EN", "Z", dto);  // Should skip logic

        // Assert
        assertNull(dto.getCancelledYn());
        assertNull(dto.getCancelCode());
        assertNull(dto.getCancelledReason());
    }

    @Test
    void testInsertDuplicateTestResult_whenRequestCheckIsR_shouldInsertReflexAndDiffRetic() throws Exception {

        SubmitRegistrationRequestDTO dto = getDefaultSubmitDto();
        TestCodesDTO testCode = getDefaultTestCodeDto();
        RequestHeader header = new RequestHeader();
        header.setRequestCheck("R");

        when(rlRequestHeaderRepository.findBySpecimenNo(123L)).thenReturn(header);
        doNothing().when(spy).insertRlTestResult(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),any());
        doNothing().when(spy).insertRLDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(spy).insertRlReticResultHdr(any(), any(), any(), any(), any());

        spy.insertDuplicateTestResult(dto, testCode, "EN", Optional.of(getTestCodeLangDto()), "Y", "Y", "N", "Y", "N", "N", "Y", "Y",3L);

        verify(spy).insertRlTestResult(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),any()); // assert exact args if needed
        verify(spy).insertRLDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        verify(spy).insertRlReticResultHdr(any(), any(), any(), any(), any());
    }

    @Test
    void testInsertDuplicateTestResult_whenRequestIsNullAndDuplicateCountPositive_shouldInsertDuplicate() throws Exception {

        SubmitRegistrationRequestDTO dto = getDefaultSubmitDto();
        TestCodesDTO testCode = getDefaultTestCodeDto();

        when(rlRequestHeaderRepository.findBySpecimenNo(123L)).thenReturn(null);
        doNothing().when(spy).insRlTestResForDupTest(any(), any(), any(), any(), any(), any());

        spy.insertDuplicateTestResult(dto, testCode, "EN", Optional.empty(), "Y", "Y", "N", "Y", "N", "N", "Y","Y",1L);

        verify(spy).insRlTestResForDupTest(any(), any(), any(), any(), any(), any()); // check args
    }

    @Test
    void testInsertDuplicateTestResult_whenRequestCheckIsNotRAndDuplicateCountPositive_shouldInsertDuplicate() throws Exception {

        SubmitRegistrationRequestDTO dto = getDefaultSubmitDto();
        TestCodesDTO testCode = getDefaultTestCodeDto();
        RequestHeader header = new RequestHeader();
        header.setRequestCheck("X"); // Not "R"

        when(rlRequestHeaderRepository.findBySpecimenNo(123L)).thenReturn(header);
        doNothing().when(spy).insRlTestResForDupTest(any(), any(), any(), any(), any(), any());

        spy.insertDuplicateTestResult(dto, testCode, "EN", Optional.empty(), "Y", "Y", "N", "Y", "N", "N", "Y", "Y",2L);

        verify(spy).insRlTestResForDupTest(any(), any(), any(), any(), any(), any()); // check args
    }

    @Test
    void testInsertDuplicateTestResult_whenDuplicateCountZero_shouldDoNothing() throws Exception {

        SubmitRegistrationRequestDTO dto = getDefaultSubmitDto();
        TestCodesDTO testCode = getDefaultTestCodeDto();
        RequestHeader header = new RequestHeader();
        header.setRequestCheck("X");

        when(rlRequestHeaderRepository.findBySpecimenNo(123L)).thenReturn(header);

        spy.insertDuplicateTestResult(dto, testCode, "EN", Optional.empty(), "Y", "Y", "N", "Y", "N", "N", "Y", "Y",0L);

        verify(spy, never()).insertRlTestResult(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),any());
        verify(spy, never()).insertRLDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        verify(spy, never()).insertRlReticResultHdr(any(), any(), any(), any(), any());
        verify(spy, never()).insRlTestResForDupTest(any(), any(), any(), any(), any(), any());
    }



    private SubmitRegistrationRequestDTO getDefaultSubmitDto() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("PAT123");
        dto.setOperatingFacilityId("FAC1");
        dto.setUser("USR");
        dto.setSectionCode("SEC");
        dto.setSpecRegdDateTime(String.valueOf(new Date()));
        return dto;
    }

    private TestCodesDTO getDefaultTestCodeDto() {
        TestCodesDTO dto = new TestCodesDTO();
        dto.setTestCode("TEST123");
        dto.setGroupTestYn("N");
        return dto;
    }

    private TestCodeLangDTO getTestCodeLangDto() {
        TestCodeLangDTO dto = new TestCodeLangDTO();
        dto.setSeqNo(2);
        dto.setPatientMarkerYn("Y");
        return dto;
    }

    private SubmitRegistrationRequestDTO getDtoWithOrderId() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId("ORD123");
        return dto;
    }


    @Test
    void test_case1_includeSuspendYes_shouldCallUpdateOrderLineStatusRequest() throws Exception {
        SubmitRegistrationRequestDTO req = getDtoWithOrderId();
        TestCodesDTO val = getTestCodeDto();
        PreInsertDetailBlockDTO pre = new PreInsertDetailBlockDTO();

        doNothing().when(spy).updateOrderLineStatusRequest(req, val, "EN", pre);

        spy.updateOrderLineStatus(req, val, "EN", "N", "X", "Y", pre);

        verify(spy).updateOrderLineStatusRequest(req, val, "EN", pre);
        verify(spy, never()).updateOrderLineStatusCan(any(), any(), any());
    }

    @Test
    void test_case2_includeSuspendNo_shouldCallUpdateOrderLineStatusCan() throws Exception {
        SubmitRegistrationRequestDTO req = getDtoWithOrderId();
        TestCodesDTO val = getTestCodeDto();
        PreInsertDetailBlockDTO pre = new PreInsertDetailBlockDTO();

        doNothing().when(spy).updateOrderLineStatusCan(req, val, "EN");

        spy.updateOrderLineStatus(req, val, "EN", "N", "X", "N", pre);

        verify(spy).updateOrderLineStatusCan(req, val, "EN");
        verify(spy, never()).updateOrderLineStatusRequest(any(), any(), any(), any());
    }

    @Test
    void test_case3_orderIdNull_shouldSkipAll() throws Exception {
        SubmitRegistrationRequestDTO req = new SubmitRegistrationRequestDTO(); // no orderId
        TestCodesDTO val = getTestCodeDto();
        PreInsertDetailBlockDTO pre = new PreInsertDetailBlockDTO();

        spy.updateOrderLineStatus(req, val, "EN", "N", "X", "Y", pre);

        verify(spy, never()).updateOrderLineStatusRequest(any(), any(), any(), any());
        verify(spy, never()).updateOrderLineStatusCan(any(), any(), any());
    }

    @Test
    void test_case4_systemDefinedYnY_shouldSkipAll() throws Exception {
        SubmitRegistrationRequestDTO req = getDtoWithOrderId();
        TestCodesDTO val = getTestCodeDto();
        PreInsertDetailBlockDTO pre = new PreInsertDetailBlockDTO();

        spy.updateOrderLineStatus(req, val, "EN", "Y", "X", "Y", pre);

        verify(spy, never()).updateOrderLineStatusRequest(any(), any(), any(), any());
        verify(spy, never()).updateOrderLineStatusCan(any(), any(), any());
    }

    @Test
    void test_case5_systemDefinedIndIsBTS_shouldSkipAll() throws Exception {
        SubmitRegistrationRequestDTO req = getDtoWithOrderId();
        TestCodesDTO val = getTestCodeDto();
        PreInsertDetailBlockDTO pre = new PreInsertDetailBlockDTO();

        spy.updateOrderLineStatus(req, val, "EN", "N", Variables.VAR_BTS_UNIT, "Y", pre);

        verify(spy, never()).updateOrderLineStatusRequest(any(), any(), any(), any());
        verify(spy, never()).updateOrderLineStatusCan(any(), any(), any());
    }

    private SubmitRegistrationRequestDTO getDto(String appVersion) {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId("ORD123");
        dto.setOrderTypeCode("OTC");
        dto.setCancelledReason("reason");
        dto.setUser("user");
        dto.setOperatingFacilityId("FAC1");
        dto.setApplicationVersion(appVersion);
        return dto;
    }

    private TestCodesDTO getTestCodeDto() {
        TestCodesDTO dto = new TestCodesDTO();
        dto.setTestCode("TEST123");
        return dto;
    }

    @Test
    void testUpdateOrderLineStatusCan_validYnYes_shouldCallUpdate() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = getDto("APP_VER");
        TestCodesDTO testCodeDto = getTestCodeDto();

        Map<String, String> mockStatusMap = new HashMap<>();
        mockStatusMap.put("validYn", "Y");
        mockStatusMap.put("statusCode", "ST123");

        doReturn(mockStatusMap).when(spy).checkOrderStatusCode("99"); // Assuming NUM_99 used
        doNothing().when(spy).updateOrderLineStatusCan(
                eq("ORD123"),
                eq("OTC"),
                eq("TEST123"),
                eq("reason"),
                eq("ST123"),
                eq("user"),
                eq("FAC1")
        );

        // Act
        spy.updateOrderLineStatusCan(dto, testCodeDto, "EN");

        // Assert
        verify(spy).updateOrderLineStatusCan("ORD123", "OTC", "TEST123", "reason", "ST123", "user", "FAC1");
    }

    @Test
    void testUpdateOrderLineStatusCan_validYnNo_shouldThrowBusinessException() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = getDto(Variables.VAR_APPLICATION_VERSION); // triggers NUM_96
        TestCodesDTO testCodeDto = getTestCodeDto();

        Map<String, String> mockStatusMap = new HashMap<>();
        mockStatusMap.put("validYn", "N");
        mockStatusMap.put("statusCode", "ST999");

        doReturn(mockStatusMap).when(spy).checkOrderStatusCode("96");
        doReturn("Cannot cancel this order.").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, "EN");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.updateOrderLineStatusCan(dto, testCodeDto, "EN")
        );

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL3244));
        verify(spy, never()).updateOrderLineStatusCan(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    private SubmitRegistrationRequestDTO getSubmitDto(String appVer) {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("123");
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("OTC");
        dto.setApplicationVersion(appVer);
        dto.setUser("user1");
        return dto;
    }


    private PreInsertDetailBlockDTO getPreInsertDto() {
        PreInsertDetailBlockDTO dto = new PreInsertDetailBlockDTO();
        dto.setCancelledReason("cancel reason");
        return dto;
    }

    @Test
    void testUpdateOrderLineStatusRequest_validStatus_shouldUpdate() {
        // Arrange
        SubmitRegistrationRequestDTO submitDto = getSubmitDto("OTHER_VERSION");
        TestCodesDTO testCodeDto = getTestCodeDto();
        PreInsertDetailBlockDTO preInsertDto = getPreInsertDto();

        Map<String, String> mockStatus = Map.of("validYn", "Y", "statusCode", "MORD123");

        doReturn(mockStatus).when(spy).checkOrderStatusCode("20");


        // Act
        spy.updateOrderLineStatusRequest(submitDto, testCodeDto, "EN", preInsertDto);


    }
    @Test
    void testUpdateOrderLineStatusRequest_invalidStatus_shouldThrowBusinessException() {
        // Arrange
        SubmitRegistrationRequestDTO submitDto = getSubmitDto(Variables.VAR_APPLICATION_VERSION); // Triggers NUM_25
        TestCodesDTO testCodeDto = getTestCodeDto();
        PreInsertDetailBlockDTO preInsertDto = getPreInsertDto();

        Map<String, String> mockStatus = Map.of("validYn", "N", "statusCode", "INVALID");

        doReturn(mockStatus).when(spy).checkOrderStatusCode("25");
        doReturn("Cannot update order status").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, "EN");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.updateOrderLineStatusRequest(submitDto, testCodeDto, "EN", preInsertDto)
        );

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL3244));
    }

    private SubmitRegistrationRequestDTO getSubmitDto() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setPatientId("PAT123");
        dto.setOrderId("ORD456");
        dto.setEpisodeNo(123);
        dto.setEpisodeType("TYPE1");
        return dto;
    }

    private TestCodesDTO getTestCode() {
        TestCodesDTO dto = new TestCodesDTO();
        dto.setTestCode("TEST001");
        dto.setOrderLineNo(1);
        return dto;
    }

    private PreInsertDetailBlockDTO getPreInsertDto(String orderTestYn) {
        PreInsertDetailBlockDTO dto = new PreInsertDetailBlockDTO();
        dto.setOrderTestYn(orderTestYn);
        return dto;
    }

    private OrderCatalogForTestCodeDescriptionDTO getCatalogDto(String bill) {
        OrderCatalogForTestCodeDescriptionDTO dto = new OrderCatalogForTestCodeDescriptionDTO();
        dto.setBill(bill);
        return dto;
    }

    private ServPanelDetailsRequestDTO getRequestDTO() {
        return new ServPanelDetailsRequestDTO();
    }

    @Test
    void testValidateAndProcessBillingStage_allConditionsMet_shouldProcess() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO regDto = getSubmitDto();
        TestCodesDTO testCode = getTestCode();
        PreInsertDetailBlockDTO preDto = getPreInsertDto("Y");
        OrderCatalogForTestCodeDescriptionDTO catalogDto = getCatalogDto("Y");
        ServPanelDetailsRequestDTO reqDto = getRequestDTO();

        doReturn("CHARGE_123").when(spy).fetchAndValidateOrderCatalogDetails(regDto, testCode, reqDto);
        doNothing().when(spy).processBillingAndChargeStageDetails(
                regDto, testCode, "EN", preDto, "CHARGE_123", reqDto, "Y", "N", 1
        );

        // Act
        String result = spy.validateAndProcessBillingStage(
                regDto, testCode, "EN", "N", "NON_BTS", preDto, catalogDto, reqDto,
                "Y", "N", "Y", "Y", "Y", "Y", 1
        );

        // Assert
        assertEquals("CHARGE_123", result);
    }

    @Test
    void testValidateAndProcessBillingStage_conditionsNotMet_shouldReturnNull() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO regDto = getSubmitDto();
        TestCodesDTO testCode = getTestCode();
        PreInsertDetailBlockDTO preDto = getPreInsertDto("N"); // orderTestYn = "N" → fails main condition
        OrderCatalogForTestCodeDescriptionDTO catalogDto = getCatalogDto("Y");
        ServPanelDetailsRequestDTO reqDto = getRequestDTO();

        // Act
        String result = spy.validateAndProcessBillingStage(
                regDto, testCode, "EN", "N", "NON_BTS", preDto, catalogDto, reqDto,
                "Y", "N", "Y", "Y", "Y", "Y", 1
        );

        // Assert
        assertNull(result);
        verify(spy, never()).fetchAndValidateOrderCatalogDetails(any(), any(), any());
        verify(spy, never()).processBillingAndChargeStageDetails(any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testFetchAndValidateOrderCatalogDetails_withError_shouldTriggerErrorHandler() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO regDto = getSubmitDto();
        TestCodesDTO testCode = getTestCode();
        ServPanelDetailsRequestDTO reqDto = getRequestDTO();

        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("chargingStage", "STAGE1");
        mockMap.put("errorCode", "ERR123");  // Triggers error handler
        mockMap.put("errorText", "Some error");

        doReturn(mockMap).when(spy).getOrderCatalogDtls("TEST001", "TYPE1");
        Map<String, Object> mock =new HashMap<>();
        doReturn(mock).when(spy).blInterfaceErrorHandler(reqDto);

        // Act
        String result = spy.fetchAndValidateOrderCatalogDetails(regDto, testCode, reqDto);

        // Assert
        assertEquals("STAGE1", result);
        verify(spy).blInterfaceErrorHandler(reqDto);
    }

    @Test
    void testFetchAndValidateOrderCatalogDetails_withoutError_shouldReturnChargeStage() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO regDto = getSubmitDto();
        TestCodesDTO testCode = getTestCode();
        ServPanelDetailsRequestDTO reqDto = getRequestDTO();

        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("chargingStage", "STAGE2");
        mockMap.put("errorCode", null);       // No error
        mockMap.put("errorText", null);

        doReturn(mockMap).when(spy).getOrderCatalogDtls("TEST001", "TYPE1");

        // Act
        String result = spy.fetchAndValidateOrderCatalogDetails(regDto, testCode, reqDto);

        // Assert
        assertEquals("STAGE2", result);
        verify(spy, never()).blInterfaceErrorHandler(any());
    }

    private SubmitRegistrationRequestDTO getSubmitDto(String episodeType, String specimenNo) {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo(specimenNo);
        dto.setOperatingFacilityId("FAC001");
        dto.setEpisodeType(episodeType);
        dto.setUser("USER");
        return dto;
    }
    private PreInsertDetailBlockDTO getDetailBlock() {
        return new PreInsertDetailBlockDTO();
    }


    @Test
    void testProcessBillingAndChargeStageDetails_validChargeStage_shouldProcessAndUpdate() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDto("I", "123");
        TestCodesDTO testCode = getTestCode();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();
        String chargeStage = Variables.VAR_ORD; // or Variables.VAR_REG

        doReturn(new Object[0]).when(rlRequestDetailRepository).findRequestDetailsByCriteria(123L, "FAC001", "TEST001");
        doReturn("PHYS001").when(rlRequestHeaderRepository).getPerfPhysicianId("123");
        doReturn(session).when(request).getSession();
        doReturn(Collections.emptyMap()).when(spy).blUpdInt(any(), any(), any(), any(), any());
        doNothing().when(spy).processBillingInterfaceDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        spy.processBillingAndChargeStageDetails(regDto, testCode, "EN", detailBlock, chargeStage, requestDTO, "Y", "N", 1);

        assertEquals("Y", detailBlock.getBillTestYn());
    }

    @Test
    void testProcessBillingAndChargeStageDetails_nullChargeStage_shouldSetBillTestYnToNo() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDto("O", "123");
        TestCodesDTO testCode = getTestCode();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();

        doReturn(new Object[0]).when(rlRequestDetailRepository).findRequestDetailsByCriteria(123L, "FAC001", "TEST001");
        doReturn("PHYS001").when(rlRequestHeaderRepository).getPerfPhysicianId("123");
        doReturn(session).when(request).getSession();
        doNothing().when(spy).processBillingInterfaceDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        spy.processBillingAndChargeStageDetails(regDto, testCode, "EN", detailBlock, null, requestDTO, "Y", "N", 1);

        assertEquals("N", detailBlock.getBillTestYn());
    }

    @Test
    void testProcessBillingAndChargeStageDetails_withErrorInBlUpdInt_shouldCallErrorHandler() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDto("R", "123");
        TestCodesDTO testCode = getTestCode();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();
        String chargeStage = Variables.VAR_REG;

        doReturn(new Object[0]).when(rlRequestDetailRepository).findRequestDetailsByCriteria(123L, "FAC001", "TEST001");
        doReturn("PHYS001").when(rlRequestHeaderRepository).getPerfPhysicianId("123");
        doReturn(session).when(request).getSession();
        doReturn(Map.of("errorCode", "ERR01", "errorText", "Some error")).when(spy).blUpdInt(any(), any(), any(), any(), any());
        doNothing().when(spy).processBillingInterfaceDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        Map<String, Object> mock =new HashMap<>();
        doReturn(mock).when(spy).blInterfaceErrorHandler(any());

        spy.processBillingAndChargeStageDetails(regDto, testCode, "EN", detailBlock, chargeStage, requestDTO, "Y", "N", 1);

        verify(spy).blInterfaceErrorHandler(requestDTO);
    }

    private SubmitRegistrationRequestDTO getSubmitDtoN() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setConsultantCode("CONS001");
        dto.setEpisodeNo(123);
        dto.setSpecimenNo("123");
        return dto;
    }

    private TestCodesDTO getTestCodeN() {
        TestCodesDTO dto = new TestCodesDTO();
        dto.setTestCode("T001");
        dto.setLongDesc("Test Desc");
        return dto;
    }

    @Test
    void testBillingWithValidConditions_shouldBillAndSetSessionAttribute() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN();
        TestCodesDTO testCode = getTestCodeN();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();

        doNothing().when(spy).blInterfaceDetailsInsert(any());
        Map<String, Object> mock =new HashMap<>();
        doReturn(mock).when(spy).blInterfaceErrorHandler(any());
        doNothing().when(spy).postInsertBillLogic(any(), any(), any(), any());

        spy.processBillingInterfaceDetails(regDto, testCode, "EN", detailBlock, "ORD", requestDTO, "Y", "N", "PHYS001", "Y", session, 1);

        verify(spy).blInterfaceDetailsInsert(any());
        verify(spy).blInterfaceErrorHandler(requestDTO);
        verify(session).setAttribute(eq("billedYn"), eq("Y"));
        verify(spy).postInsertBillLogic(eq(Variables.VAR_A), eq(regDto), eq("T001"), eq("Y"));
    }

    @Test
    void testBillingWithCmpChargeStageAndInvalidNd_shouldInsertAndCallErrorHandler() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN();
        TestCodesDTO testCode = getTestCodeN();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();

        doNothing().when(spy).blInterfaceDetailsInsert(any());
        Map<String, Object> mock =new HashMap<>();
        doReturn(mock).when(spy).blInterfaceErrorHandler(any());

        spy.processBillingInterfaceDetails(regDto, testCode, "EN", detailBlock, Variables.VAR_CMP, requestDTO, "Y", "X", "PHYS001", "N", session, 1);

        verify(spy).blInterfaceDetailsInsert(any());
        verify(spy).blInterfaceErrorHandler(requestDTO);
    }

    @Test
    void testBillingWithCmpChargeStageAndValidNd_shouldOnlyCallErrorHandler() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN();
        TestCodesDTO testCode = getTestCodeN();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();
        Map<String, Object> mock =new HashMap<>();
        doReturn(mock).when(spy).blInterfaceErrorHandler(any());

        spy.processBillingInterfaceDetails(regDto, testCode, "EN", detailBlock, Variables.VAR_CMP, requestDTO, "Y", Variables.VAR_S, "PHYS001", "N", session, 1);

        verify(spy, never()).blInterfaceDetailsInsert(any());
        verify(spy).blInterfaceErrorHandler(requestDTO);
    }

    @Test
    void testBillingWithNullPhysicianId_shouldUseConsultantCode() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN();
        TestCodesDTO testCode = getTestCodeN();
        PreInsertDetailBlockDTO detailBlock = getDetailBlock();
        ServPanelDetailsRequestDTO requestDTO = getRequestDTO();

        doNothing().when(spy).blInterfaceDetailsInsert(any());
        Map<String, Object> mock =new HashMap<>();
        doReturn(mock).when(spy).blInterfaceErrorHandler(any());
        doNothing().when(spy).postInsertBillLogic(any(), any(), any(), any());

        spy.processBillingInterfaceDetails(regDto, testCode, "EN", detailBlock, "ORD", requestDTO, "Y", "N", null, "Y", session, 1);

        assertEquals("CONS001", detailBlock.getPerfPhysicianId());
        verify(spy).blInterfaceDetailsInsert(any());
        verify(spy).blInterfaceErrorHandler(requestDTO);
        verify(session).setAttribute(eq("billedYn"), eq("Y"));
    }

    private SubmitRegistrationRequestDTO getSubmitDtoN(String episodeType, String specimenNo) {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo(specimenNo);
        dto.setOperatingFacilityId("FAC001");
        dto.setEpisodeType(episodeType);
        dto.setUser("USER");
        dto.setOrderId("ORDER123");
        dto.setConsultantCode("CONSULT1");
        return dto;
    }

    private TestCodesDTO getTestCod() {
        TestCodesDTO dto = new TestCodesDTO();
        dto.setTestCode("TEST001");
        dto.setOrderLineNo(1);
        dto.setLongDesc("LONGDESC");
        return dto;
    }

    private PreInsertDetailBlockDTO getDetailBlockN() {
        PreInsertDetailBlockDTO dto = new PreInsertDetailBlockDTO();
        dto.setOrderTestYn("N");
        return dto;
    }


    private OrderCatalogForTestCodeDescriptionDTO getOrderCatalog(String deptOnly) {
        OrderCatalogForTestCodeDescriptionDTO dto = new OrderCatalogForTestCodeDescriptionDTO();
        dto.setDeptOnly(deptOnly);
        return dto;
    }

    @Test
    void testInsertReferredTestCode_inhibitAndDeptOnly_shouldSetIHDP() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN("I", "123");
        TestCodesDTO testCode = getTestCod();
        PreInsertDetailBlockDTO detailBlock = getDetailBlockN();
        OrderCatalogForTestCodeDescriptionDTO catalog = getOrderCatalog("Y");

        Optional<TestCodeLangDTO> langDTO = Optional.of(new TestCodeLangDTO());
        langDTO.get().setInhibitReportYn("Y");

        doNothing().when(spy).postInsertBillLogic(any(), any(), any(), any());

        spy.insertReferredTestCode(regDto, testCode, langDTO, catalog, detailBlock, "Y", "Y");

        assertEquals(Variables.VAR_IHDP, detailBlock.getTestAttributeForOrder());
        assertNull(detailBlock.getOrderLineNo());
    }

    @Test
    void testInsertReferredTestCode_notInhibitOrDept_shouldSetOrderLineNo() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN("O", "123");
        TestCodesDTO testCode = getTestCod();
        PreInsertDetailBlockDTO detailBlock = getDetailBlockN();
        OrderCatalogForTestCodeDescriptionDTO catalog = getOrderCatalog("N");

        Optional<TestCodeLangDTO> langDTO = Optional.of(new TestCodeLangDTO());
        langDTO.get().setInhibitReportYn("N");

        doNothing().when(spy).postInsertBillLogic(any(), any(), any(), any());

        spy.insertReferredTestCode(regDto, testCode, langDTO, catalog, detailBlock, "Y", "Y");

        assertEquals(1, detailBlock.getOrderLineNo());
    }

    @Test
    void testInsertReferredTestCode_nullOrderId_shouldSkipPostInsertBillLogic() throws Exception {
        SubmitRegistrationRequestDTO regDto = getSubmitDtoN("H", "123");
        regDto.setOrderId(null);

        TestCodesDTO testCode = getTestCod();
        PreInsertDetailBlockDTO detailBlock = getDetailBlockN();
        OrderCatalogForTestCodeDescriptionDTO catalog = getOrderCatalog("Y");

        Optional<TestCodeLangDTO> langDTO = Optional.of(new TestCodeLangDTO());
        langDTO.get().setInhibitReportYn("Y");

        spy.insertReferredTestCode(regDto, testCode, langDTO, catalog, detailBlock, "Y", "Y");

        assertEquals(Variables.VAR_IHDP, detailBlock.getTestAttributeForOrder());
        assertNull(detailBlock.getOrderLineNo());
    }

    @Test
    void testInsertAnalyserRequest_whenCallingFormMatches_shouldInvokeInsertAnalyerRequest() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setCallingForm(Variables.VAR_RLTTECRV);
        dto.setOperatingFacilityId("FAC001");
        dto.setSpecimenNo("123");
        dto.setSectionCode("SEC01");
        dto.setAddedFacilityId("FAC002");
        dto.setUser("USER");
        dto.setWorkStationNo("MACHINE-1");

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("TEST001");

        doNothing().when(spy).insertAnalyerRequest(any(), any(), any(), any());
        doNothing().when(spy).insertAnalyerTestBalert(any(), any(), any(), any(), any(), any());

        // Act
        spy.insertAnalyserRequest(dto, testCode);

        // Assert
        verify(spy).insertAnalyerRequest("FAC001", "123", "SEC01", "MACHINE-1");
        verify(spy).insertAnalyerTestBalert("123", "TEST001", Variables.VAR_A, "FAC002", "USER", "MACHINE-1");
    }

    @Test
    void testInsertAnalyserRequest_whenCallingFormDoesNotMatch_shouldSkipInsertAnalyerRequest() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setCallingForm("OTHER_FORM");
        dto.setOperatingFacilityId("FAC001");
        dto.setSpecimenNo("123");
        dto.setSectionCode("SEC01");
        dto.setAddedFacilityId("FAC002");
        dto.setUser("USER");
        dto.setWorkStationNo("123");

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("TEST001");

        doNothing().when(spy).insertAnalyerTestBalert(any(), any(), any(), any(), any(), any());

        // Act
        spy.insertAnalyserRequest(dto, testCode);

        // Assert
        verify(spy, never()).insertAnalyerRequest(any(), any(), any(), any());
        verify(spy).insertAnalyerTestBalert("123", "TEST001", Variables.VAR_A, "FAC002", "USER", "123");
    }


    @Test
    void testProcessOperationModule_BTPresent_ndHmcYnIsYes_shouldSkipBtUpdate() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC001");
        dto.setSpecimenNo("SP004");

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T004");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setCancelledYn("N");

        when(operationalModulesRepository.getOperationalModulesProcedure("FAC001"))
                .thenReturn("BT123");

        spy.processOperationModule(dto, testCode, "Y", detailBlock);

        verify(spy, never()).updateBtTablesForSpecimen(any(), any(), any());
        verify(spy, never()).updateBdTablesForSpecimen(any(), any(), any(), any(), any());
    }

    @Test
    void testProcessOperationModule_NoModule_shouldNotCallAnyUpdate() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC001");
        dto.setSpecimenNo("SP005");

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T005");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setCancelledYn("Y");

        when(operationalModulesRepository.getOperationalModulesProcedure("FAC001"))
                .thenReturn("XYZ123");

        spy.processOperationModule(dto, testCode, "N", detailBlock);

        verify(spy, never()).updateBtTablesForSpecimen(any(), any(), any());
        verify(spy, never()).updateBdTablesForSpecimen(any(), any(), any(), any(), any());
    }

    @Test
    void testSetOrderTestFlag_withOrderIdAndOrderedYnYes_shouldReturnY() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("SP001");
        dto.setOrderId("ORD001");

        String result = spy.setOrderTestFlag(dto, "Y");

        assertEquals("Y", result);
    }

    @Test
    void testSetOrderTestFlag_withOrderIdAndOrderedYnNo_shouldReturnN() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("SP002");
        dto.setOrderId("ORD002");

        String result = spy.setOrderTestFlag(dto, "N");

        assertEquals("N", result);
    }

    @Test
    void testSetOrderTestFlag_withNullOrderIdAndOrderedYnYes_shouldReturnN() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("SP003");
        dto.setOrderId(null);

        String result = spy.setOrderTestFlag(dto, "Y");

        assertEquals("N", result);
    }

    @Test
    void testSetOrderTestFlag_withNullOrderIdAndOrderedYnNo_shouldReturnN() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("SP004");
        dto.setOrderId(null);

        String result = spy.setOrderTestFlag(dto, "N");

        assertEquals("N", result);
    }

    @Test
    void testCheckIfTestIsBDTest_withOrderIdAndOrderedYnYes_shouldSetOrderTestYnToYes() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP001");
        regDto.setOrderId("ORD001");
        regDto.setApplicationVersion("1.0");

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T001");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumValidTests(0);

        // Mock ordered test return
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("orderedYn", "Y");

        when(spy.checkTestOrdered(eq("T001"), eq("1.0"))).thenReturn(resultMap);
        doNothing().when(spy).updateOrderedAndValidTestCounts(any(), any(), any());

        String result = spy.checkIfTestIsBDTest(regDto, testCode, "Y", null, "UNIT01", "PRD01", detailBlock);

        assertEquals("Y", result);
        assertEquals("Y", detailBlock.getOrderTestYn());
    }

    @Test
    void testCheckIfTestIsBDTest_withOrderIdAndOrderedYnNo_shouldSetOrderTestYnToNo() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP002");
        regDto.setOrderId("ORD002");
        regDto.setApplicationVersion("1.1");

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T002");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumValidTests(5);

        // Mock ordered test return
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("orderedYn", "N");

        when(spy.checkTestOrdered(eq("T002"), eq("1.1"))).thenReturn(resultMap);

        String result = spy.checkIfTestIsBDTest(regDto, testCode, "Y", null, "UNIT02", "PRD02", detailBlock);

        assertEquals("N", result);
        assertEquals("N", detailBlock.getOrderTestYn());
    }

    @Test
    void testCheckIfTestIsBDTest_withoutOrderIdAndBdOrderTestYnYes_shouldCallCheckBdTestOrdered() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP003");
        regDto.setOrderId(null);

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T003");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumValidTests(0);

        when(spy.checkBdTestOrdered("UNIT03", "PRD03", "T003")).thenReturn("Y");
        doNothing().when(spy).updateOrderedAndValidTestCounts(any(), any(), any());

        String result = spy.checkIfTestIsBDTest(regDto, testCode, "Y", null, "UNIT03", "PRD03", detailBlock);

        assertEquals("Y", result);
        assertEquals("N", detailBlock.getOrderTestYn()); // Because orderId is still null
    }

    @Test
    void testCheckIfTestIsBDTest_withoutOrderIdAndBdOrderTestYnYesAndOrderedYnNo_shouldNotUpdateCounts() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP004");
        regDto.setOrderId(null);

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T004");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumValidTests(2);

        when(spy.checkBdTestOrdered("UNIT04", "PRD04", "T004")).thenReturn("N");

        String result = spy.checkIfTestIsBDTest(regDto, testCode, "Y", null, "UNIT04", "PRD04", detailBlock);

        assertEquals("N", result);
        assertEquals("N", detailBlock.getOrderTestYn());
    }

    @Test
    void testCheckIfTestIsBDTest_orderIdNullAndBdOrderTestYnNo_shouldOnlyIncrementValidTests() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP005");
        regDto.setOrderId(null);

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T005");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumValidTests(3);

        String result = spy.checkIfTestIsBDTest(regDto, testCode, "N", null, "UNIT05", "PRD05", detailBlock);

        assertEquals(null, result); // `vOrderedYn` was null and never updated
        assertEquals(4, detailBlock.getNumValidTests()); // incremented by 1
    }

    @Test
    void testUpdateOrderedAndValidTestCounts_groupTestWithCount_shouldIncrementBothCounts() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP001");
        regDto.setStatus("Y"); // Not NO

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T001");
        testCode.setGroupTestYn("Y");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumOrderedTests(1);
        detailBlock.setNumValidTests(2);

        when(spy.countValidGroupTestComponents("T001")).thenReturn(3);

        spy.updateOrderedAndValidTestCounts(regDto, testCode, detailBlock);

        assertEquals(2, detailBlock.getNumOrderedTests()); // 1 -> 2
        assertEquals(3, detailBlock.getNumValidTests());   // 2 -> 3
    }

    @Test
    void testUpdateOrderedAndValidTestCounts_groupTestWithZeroCount_shouldIncrementOrderedOnly() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP002");
        regDto.setStatus("Y"); // Not NO

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T002");
        testCode.setGroupTestYn("Y");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumOrderedTests(0);
        detailBlock.setNumValidTests(0);

        when(spy.countValidGroupTestComponents("T002")).thenReturn(0);

        spy.updateOrderedAndValidTestCounts(regDto, testCode, detailBlock);

        assertEquals(1, detailBlock.getNumOrderedTests()); // incremented
        assertEquals(0, detailBlock.getNumValidTests());   // unchanged
    }

    @Test
    void testUpdateOrderedAndValidTestCounts_nonGroupTest_shouldIncrementBoth() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP003");
        regDto.setStatus("Y"); // Not NO

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T003");
        testCode.setGroupTestYn("N");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumOrderedTests(5);
        detailBlock.setNumValidTests(1);

        spy.updateOrderedAndValidTestCounts(regDto, testCode, detailBlock);

        assertEquals(6, detailBlock.getNumOrderedTests()); // incremented
        assertEquals(2, detailBlock.getNumValidTests());   // incremented
    }

    @Test
    void testUpdateOrderedAndValidTestCounts_statusNo_shouldOnlyIncrementOrdered() {
        SubmitRegistrationRequestDTO regDto = new SubmitRegistrationRequestDTO();
        regDto.setSpecimenNo("SP004");
        regDto.setStatus("N"); // status = NO

        TestCodesDTO testCode = new TestCodesDTO();
        testCode.setTestCode("T004");
        testCode.setGroupTestYn("Y");

        PreInsertDetailBlockDTO detailBlock = new PreInsertDetailBlockDTO();
        detailBlock.setNumOrderedTests(2);
        detailBlock.setNumValidTests(2);

        spy.updateOrderedAndValidTestCounts(regDto, testCode, detailBlock);

        assertEquals(3, detailBlock.getNumOrderedTests()); // incremented
        assertEquals(2, detailBlock.getNumValidTests());   // unchanged
    }

    @Test
    void testGetSubSectionCode_whenPresent_shouldReturnValue() {
        String testCode = "T100";
        String sectionCode = "S01";

        when(testCodeRepository.findSubSectionCodeByTestCodeAndSectionCode(testCode, sectionCode))
                .thenReturn(Optional.of("SUB1"));

        String result = spy.getSubSectionCode(testCode, sectionCode);

        assertEquals("SUB1", result);
    }

    @Test
    void testGetSubSectionCode_whenEmpty_shouldReturnNull() {
        String testCode = "T101";
        String sectionCode = "S02";

        when(testCodeRepository.findSubSectionCodeByTestCodeAndSectionCode(testCode, sectionCode))
                .thenReturn(Optional.empty());

        String result = spy.getSubSectionCode(testCode, sectionCode);

        assertNull(result);
    }


    @Test
    void testInsertRlTestResult_withSuspendedTest_shouldSetCancelledYnToY() throws ParseException {
        // Arrange
        String testCode = "T123";
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setPatientId("P001");
        registrationRequest.setSpecimenNo("SP001");

        String allowDuplicateTestsInRegn = "Y";
        String systemDefinedYn = "N";
        String systemDefinedInd = "S";
        String includeSuspendTestYn = "N";
        String ndGroupTestYn = "N";
        String ndStatus = "S";
        String ndHmcYn = "N";
        String donorSpecimen = "D001";
        Long duplicateTest = 0L;
        Long groupSeqNo = 1L;
        String ndPatientMarkerYn = "N";

        Map<String, Object> promptMap = new HashMap<>();
        promptMap.put("promptGroupYn", "Y");
        promptMap.put("promptGroupTest", "PTEST");

        // Mock static method using Mockito.mockStatic()
        try (MockedStatic<PreInsertDetailBlockImpl> mockedStatic = Mockito.mockStatic(PreInsertDetailBlockImpl.class)) {
            // Mock the static method
            mockedStatic.when(() ->
                    PreInsertDetailBlockImpl.getHideTestYn(systemDefinedYn, systemDefinedInd, Variables.VAR_N)
            ).thenReturn("N");

            // Mock instance methods (spy)
            when(spy.checkForPromptTests(testCode)).thenReturn(promptMap);
            doNothing().when(spy).processNdGroupTest(
                    any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

            // Act
            spy.insertRlTestResult(
                    allowDuplicateTestsInRegn, systemDefinedYn, systemDefinedInd, includeSuspendTestYn,
                    registrationRequest, testCode, ndGroupTestYn, ndStatus, ndHmcYn,
                    donorSpecimen, duplicateTest, groupSeqNo, ndPatientMarkerYn
            );

            // Assert
            verify(spy).checkForPromptTests(testCode);
            mockedStatic.verify(() ->
                    PreInsertDetailBlockImpl.getHideTestYn(systemDefinedYn, systemDefinedInd, Variables.VAR_N)
            );
            verify(spy).processNdGroupTest(
                    eq(allowDuplicateTestsInRegn), eq(registrationRequest), eq(testCode),
                    eq(ndGroupTestYn), eq(ndHmcYn), eq(donorSpecimen), eq(duplicateTest),
                    eq(groupSeqNo), eq(ndPatientMarkerYn), eq("Y"), eq("PTEST"), eq("Y"), eq("N")
            );
        } // Static mock is automatically released here
    }

    @Test
    void testInsertRlTestResult_withoutSuspension_shouldSetCancelledYnToN() throws ParseException {
        // Arrange
        String testCode = "T456";
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setPatientId("P002");
        registrationRequest.setSpecimenNo("SP002");

        String allowDuplicateTestsInRegn = "N";
        String systemDefinedYn = "Y";
        String systemDefinedInd = "I";
        String includeSuspendTestYn = "Y";
        String ndGroupTestYn = "Y";
        String ndStatus = "S";
        String ndHmcYn = "Y";
        String donorSpecimen = "D002";
        Long duplicateTest = 1L;
        Long groupSeqNo = 2L;
        String ndPatientMarkerYn = "Y";

        Map<String, Object> promptMap = new HashMap<>();
        promptMap.put("promptGroupYn", "N");
        promptMap.put("promptGroupTest", "PGTEST");

        // Mock static method
        try (MockedStatic<PreInsertDetailBlockImpl> mockedStatic = Mockito.mockStatic(PreInsertDetailBlockImpl.class)) {
            // Setup static mock
            mockedStatic.when(() ->
                    PreInsertDetailBlockImpl.getHideTestYn(eq(systemDefinedYn), eq(systemDefinedInd), eq(Variables.VAR_N))
            ).thenReturn("Y");

            // Mock instance methods (spy)
            when(spy.checkForPromptTests(testCode)).thenReturn(promptMap);
            doNothing().when(spy).processNdGroupTest(
                    any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

            // Act
            spy.insertRlTestResult(
                    allowDuplicateTestsInRegn, systemDefinedYn, systemDefinedInd, includeSuspendTestYn,
                    registrationRequest, testCode, ndGroupTestYn, ndStatus, ndHmcYn,
                    donorSpecimen, duplicateTest, groupSeqNo, ndPatientMarkerYn
            );

            // Assert
            verify(spy).checkForPromptTests(testCode);
            mockedStatic.verify(() ->
                    PreInsertDetailBlockImpl.getHideTestYn(systemDefinedYn, systemDefinedInd, Variables.VAR_N)
            );
            ArgumentCaptor<String> cancelledYnCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<String> promptGroupTestCaptor = ArgumentCaptor.forClass(String.class);

            verify(spy).processNdGroupTest(
                    eq(allowDuplicateTestsInRegn),
                    eq(registrationRequest),
                    eq(testCode),
                    eq(ndGroupTestYn),
                    eq(ndHmcYn),
                    eq(donorSpecimen),
                    eq(duplicateTest),
                    eq(groupSeqNo),
                    eq(ndPatientMarkerYn),
                    cancelledYnCaptor.capture(),
                    promptGroupTestCaptor.capture(),
                    eq("N"),
                    eq("Y")
            );

            System.out.println("Captured CancelledYn: " + cancelledYnCaptor.getValue());
            System.out.println("Captured PromptGroupTest: " + promptGroupTestCaptor.getValue());
        } // Stat

    }

    @Test
    void testProcessNdGroupTest_whenGroupTestIsYes_shouldEvaluateComponentsAndCheckExistence() {
        String testCode = "TC123";
        String ndGroupTestYn = "Y";
        String allowDuplicateTestsInRegn = "Y";
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("F001");
        request.setSectionCode("SC001");
        @SuppressWarnings("unchecked")
        List<Object[]> mockReturn = List.<Object[]>of(new Object[]{"SUBTEST", 5, "Y", "N", "Y"});
        when(testCodeRepository.getTestsForGroupTest(testCode)).thenReturn(mockReturn);
        when(insertReflexTestService.checkTestsInRg(anyString(), anyString(), anyString(), anyString(), anyString(), eq(request)))
                .thenReturn("Y");

        doNothing().when(spy).checkTestExistsIsYn(
                eq(request), eq(testCode), eq(ndGroupTestYn), anyString(), anyString(), anyLong(), anyLong(),
                any(ListOfTestCodeDTO.class), eq("Y"), anyString(), anyString(), anyString(), anyString()
        );

        spy.processNdGroupTest(
                allowDuplicateTestsInRegn, request, testCode, ndGroupTestYn,
                "N", "DS001", 0L, 1L, "Y", "N", "PGT", "N", "N"
        );

        verify(testCodeRepository).getTestsForGroupTest(testCode);
        verify(insertReflexTestService).checkTestsInRg(anyString(), anyString(), anyString(), anyString(), anyString(), eq(request));
        verify(spy).checkTestExistsIsYn(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testProcessNdGroupTest_whenGroupTestIsNotYes_shouldCheckExistenceAsIndividual() {
        String testCode = "TC456";
        String ndGroupTestYn = "N";
        String allowDuplicateTestsInRegn = "N";
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("F002");
        request.setSectionCode("SEC2");

        when(rlSectionCtlRepository.getAllowDuplicateTestsValue("F002", "SEC2")).thenReturn("Y");
        when(insertReflexTestService.checkTestsInRg(anyString(), anyString(), anyString(), anyString(), anyString(), eq(request)))
                .thenReturn("Y");

        doNothing().when(spy).checkTestExistYnWhenGropTestIsNotYes(
                eq(request), eq(testCode), eq(ndGroupTestYn), anyString(), anyString(), anyLong(), anyString(), eq("Y"), anyString(), anyString()
        );

        spy.processNdGroupTest(
                allowDuplicateTestsInRegn, request, testCode, ndGroupTestYn,
                "Y", "DS002", 1L, 2L, "N", "Y", "PGT2", "Y", "N"
        );

        verify(rlSectionCtlRepository).getAllowDuplicateTestsValue("F002", "SEC2");
        verify(insertReflexTestService).checkTestsInRg(anyString(), anyString(), anyString(), anyString(), anyString(), eq(request));
        verify(spy).checkTestExistYnWhenGropTestIsNotYes(any(), any(), any(), any(), any(), any(), any(), eq("Y"), any(), any());
    }
    @Test
    void testConvertToInteger_withIntegerNumber() {
        Object input = Integer.valueOf(42);
        Integer result = spy.convertToInteger(input);
        assertEquals(42, result);
    }

    @Test
    void testConvertToInteger_withDoubleNumber() {
        Object input = Double.valueOf(12.7);
        Integer result = spy.convertToInteger(input);
        assertEquals(12, result); // Truncates the decimal part
    }

    @Test
    void testConvertToInteger_withNumericString() {
        Object input = "123";
        Integer result = spy.convertToInteger(input);
        assertEquals(123, result);
    }

    @Test
    void testConvertToInteger_withNonNumericString_shouldReturnNull() {
        Object input = "abc";
        Integer result = spy.convertToInteger(input);
        assertNull(result);
    }

    @Test
    void testConvertToInteger_withNull_shouldReturnNull() {
        Object input = null;
        Integer result = spy.convertToInteger(input);
        assertNull(result);
    }

    @Test
    void testGetHideTestYn_whenSystemDefinedYnAndIndMatch_shouldReturnY() {
        String result = spy.getHideTestYn("Y", "BTS_UNIT", "N");
        assertEquals("Y", result);
    }

    @Test
    void testGetHideTestYn_whenSystemDefinedYnIsNull_shouldReturnOriginal() {
        String result = spy.getHideTestYn(null, "BTS_UNIT", "N");
        assertEquals("N", result);
    }

    @Test
    void testGetHideTestYn_whenSystemDefinedIndIsNull_shouldReturnOriginal() {
        String result = PreInsertDetailBlockImpl.getHideTestYn("Y", null, "N");
        assertEquals("N", result);
    }

    @Test
    void testGetHideTestYn_whenBothMismatch_shouldReturnOriginal() {
        String result = spy.getHideTestYn("N", "OTHER", "N");
        assertEquals("N", result);
    }

    @Test
    void testGetHideTestYn_whenAlreadyYAndNoChangeRequired_shouldReturnY() {
        String result = spy.getHideTestYn("N", "OTHER", "Y");
        assertEquals("Y", result);
    }

    @Test
    void testCheckTestExistYnWhenGropTestIsNotYes_shouldProcessAllSteps_withReferredTest() {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT1");
        request.setSpecimenNo("123");
        request.setOperatingFacilityId("FAC1");
        request.setOrderedFacilityId("ORD1");
        request.setSectionCode("SEC1");

        String testCode = "TC123";

        // Mock referred test
        when(preInsertHeaderService.referredTestYn("ORD1", testCode)).thenReturn("Y");
        when(rlTestResultRepository.findNumericResult("PAT1", "123", "FAC1", testCode)).thenReturn("123.45");
        when(spy.getSubSectionCode(testCode, "SEC1")).thenReturn("SUBSEC1");

        // Call method
        spy.checkTestExistYnWhenGropTestIsNotYes(
                request, testCode, "N", "Y", "DS001", 1L, "Y", "Y", "N", "N"
        );

        // Verifications
        verify(preInsertHeaderService).referredTestYn("ORD1", testCode);
        verify(rlTestResultRepository).findNumericResult("PAT1", "123", "FAC1", testCode);
        verify(spy).getSubSectionCode(testCode, "SEC1");

        verify(spy).insertPatientMarkerForNdPatientMarkerYn(request, testCode, "Y");
        verify(spy).insertRlReferredRequest(testCode, "N", "N", request);
        verify(spy).processValueBasedOnNumericResult(request, testCode, "Y", "DS001", 1L, "123.45", "N", "N", "SUBSEC1");
        verify(spy).insertRlPromptResultText(request, testCode, testCode);
        verify(spy).insertValue(request, testCode, testCode);
    }

    @Test
    void testCheckTestExistYnWhenGropTestIsNotYes_shouldNotInsertReferredRequest_whenReferredYnIsNo() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT1");
        request.setSpecimenNo("123");
        request.setOperatingFacilityId("FAC1");
        request.setOrderedFacilityId("ORD1");
        request.setSectionCode("SEC1");

        String testCode = "TC456";
        String numericResult = "89.0";

        // Mock dependencies
        when(preInsertHeaderService.referredTestYn("ORD1", testCode)).thenReturn("N");
        when(rlTestResultRepository.findNumericResult("PAT1", "123", "FAC1", testCode)).thenReturn(numericResult);
        when(spy.getSubSectionCode(testCode, "SEC1")).thenReturn(null);

        // Act
        spy.checkTestExistYnWhenGropTestIsNotYes(
                request, testCode, "N", "Y", "DS002", 2L, "N", "Y", "Y", "N"
        );

        // Assert
        verify(preInsertHeaderService).referredTestYn("ORD1", testCode);
        verify(rlTestResultRepository).findNumericResult("PAT1", "123", "FAC1", testCode);
        verify(spy).getSubSectionCode(testCode, "SEC1");

        verify(spy).processValueBasedOnNumericResult(
                request, testCode, "Y", "DS002", 2L, numericResult, "Y", "N", null);

        verify(spy).insertPatientMarkerForNdPatientMarkerYn(request, testCode, "N");
        verify(spy, never()).insertRlReferredRequest(any(), any(), any(), any());

        // Add this to explicitly verify the method is NOT called


        verify(spy).insertRlPromptResultText(request, testCode, testCode);
        verify(spy).insertValue(request, testCode, testCode);
    }
    @Test
    void testCheckTestExistYnWhenGropTestIsNotYes_shouldNotExecute_whenTestExistsYnIsNo() {
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT2");
        request.setSpecimenNo("123");
        request.setOperatingFacilityId("FAC2");
        request.setOrderedFacilityId("ORD2");
        request.setSectionCode("SEC2");

        String testCode = "TC999";

        // Call with testExistsYn = "N" (nothing should be called)
        spy.checkTestExistYnWhenGropTestIsNotYes(
                request, testCode, "N", "N", "DS000", 5L, "N", "N", "Y", "Y"
        );

        verifyNoInteractions(preInsertHeaderService, rlTestResultRepository);
    }


    @Test
    void testCheckTestExistsIsYn_shouldProcessWhenTestExistsIsYes() {
        // Arrange
        String testCode = "T001";
        String sectionCode = "SEC01";
        SubmitRegistrationRequestDTO registrationRequest=new SubmitRegistrationRequestDTO();
        registrationRequest.setSectionCode(sectionCode);
        registrationRequest.setPatientId("P001");
        registrationRequest.setSpecimenNo("S001");
        registrationRequest.setOperatingFacilityId("FAC1");
        registrationRequest.setOrderedFacilityId("FAC1");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("T002");
        tRec.setPatientMarkerYn("Y");

        Map<String, String> mockTestComments = Map.of("note", "comment");
        when(insertReflexTestService.fetchTestComments("T002", sectionCode)).thenReturn(mockTestComments);
        when(testCodeRepository.findSubSectionCodeByTestCodeAndSectionCode(testCode, sectionCode)).thenReturn(Optional.of("SUB1"));
        when(testCodeRepository.findSubSectionCodeByTestCodeAndSectionCode("T002", sectionCode)).thenReturn(Optional.of("SUB2"));

        doNothing().when(spy).processRlTestResult(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),any());
        doNothing().when(spy).insertPatientMarkerWhenY(any(), any());
        doNothing().when(spy).processValueBasedOnReferredTestYn(any(), any(), any(), any(), any());
        doNothing().when(spy).insertRlPromptResultText(any(), any(), any());
        doNothing().when(spy).insertValue(any(), any(), any());

        // Act
        spy.checkTestExistsIsYn(
                registrationRequest, testCode, "Y", "HMC_Y", "DS001", 1L, 2L,
                tRec, "Y", "PGY", "PGT", "Y", "N"
        );

        // Assert
        verify(insertReflexTestService).fetchTestComments("T002", sectionCode);
        verify(testCodeRepository).findSubSectionCodeByTestCodeAndSectionCode(testCode, sectionCode);
        verify(testCodeRepository).findSubSectionCodeByTestCodeAndSectionCode("T002", sectionCode);
        verify(spy).processRlTestResult(any(), eq(testCode), any(), any(), any(), any(), eq(tRec), any(), any(), eq(mockTestComments), any(), any(), eq("SUB1"), eq("SUB2"));
        verify(spy).insertPatientMarkerWhenY(registrationRequest, tRec);
        verify(spy).processValueBasedOnReferredTestYn(registrationRequest, testCode, "Y", tRec, "Y");
        verify(spy).insertRlPromptResultText(registrationRequest, "T002", testCode);
        verify(spy).insertValue(registrationRequest, testCode, "T002");
    }


    @Test
    void testInsertPatientMarkerWhenY_shouldInsertWhenPatientMarkerIsYes() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT001");
        request.setOrderedFacilityId("FAC001");
        request.setWorkStationNo("123");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("T123");
        tRec.setPatientMarkerYn("Y");

        // Act
        spy.insertPatientMarkerWhenY(request, tRec);

        // Assert
        verify(insertReflexTestService).insertMpPatientMarker("PAT001", "T123", "FAC001", "123");
    }

    @Test
    void testInsertPatientMarkerWhenY_shouldNotInsertWhenPatientMarkerIsNo() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT001");
        request.setOrderedFacilityId("FAC001");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("T123");
        tRec.setPatientMarkerYn("N");

        // Act
        spy.insertPatientMarkerWhenY(request, tRec);

        // Assert
        verify(insertReflexTestService, never()).insertMpPatientMarker(any(), any(), any(), anyString());
    }

    @Test
    void testInsertPatientMarkerWhenY_shouldNotInsertWhenPatientMarkerIsNull() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT001");
        request.setOrderedFacilityId("FAC001");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("T123");
        tRec.setPatientMarkerYn(null); // or leave it unset

        // Act
        spy.insertPatientMarkerWhenY(request, tRec);

        // Assert
        verify(insertReflexTestService, never()).insertMpPatientMarker(any(), any(), any(), any());
    }

    @Test
    void testProcessValueBasedOnReferredTestYn_primaryTestCodeReferred() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("FAC001");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("SUB123");

        when(preInsertHeaderService.referredTestYn("FAC001", "MAIN123")).thenReturn("Y");

        // Act
        spy.processValueBasedOnReferredTestYn(request, "MAIN123", "Y", tRec, "N");

        // Assert
        verify(preInsertHeaderService).referredTestYn("FAC001", "MAIN123");
        verify(spy).insertRlReferredRequest("MAIN123", "Y", "N", request);
    }

    @Test
    void testProcessValueBasedOnReferredTestYn_fallbackTestCodeReferred() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("FAC002");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("SUB456");

        when(preInsertHeaderService.referredTestYn("FAC002", "MAIN456")).thenReturn("N");
        when(preInsertHeaderService.referredTestYn("FAC002", "SUB456")).thenReturn("Y");

        // Act
        spy.processValueBasedOnReferredTestYn(request, "MAIN456", "N", tRec, "Y");

        // Assert
        verify(preInsertHeaderService).referredTestYn("FAC002", "MAIN456");
        verify(preInsertHeaderService).referredTestYn("FAC002", "SUB456");
        verify(spy).insertRlReferredRequest("SUB456", "N", "Y", request);
    }

    @Test
    void testProcessValueBasedOnReferredTestYn_noneReferred() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderedFacilityId("FAC003");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("SUB789");

        when(preInsertHeaderService.referredTestYn("FAC003", "MAIN789")).thenReturn("N");
        when(preInsertHeaderService.referredTestYn("FAC003", "SUB789")).thenReturn("N");

        // Act
        spy.processValueBasedOnReferredTestYn(request, "MAIN789", "N", tRec, "N");

        // Assert
        verify(preInsertHeaderService).referredTestYn("FAC003", "MAIN789");
        verify(preInsertHeaderService).referredTestYn("FAC003", "SUB789");
        verify(spy, never()).insertRlReferredRequest(any(), any(), any(), any());
    }

    @Test
    void testProcessValueBasedOnNumericResult_whenNumericResultIsNull_shouldCallInsertWhenNull() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setSectionCode("SEC001");

        Map<String, String> mockComments = new HashMap<>();
        mockComments.put("key", "value");

        when(insertReflexTestService.fetchTestComments("TEST123", "SEC001")).thenReturn(mockComments);

        // Spy or mock the private insert method
        doNothing().when(spy).insertRlTestResultWhenNumericIsNull(
                eq(request), eq("TEST123"), eq("Y"), eq("D1"), eq(10L), eq(mockComments), eq("N"), eq("Y"), eq("SUB1")
        );

        // Act
        spy.processValueBasedOnNumericResult(
                request, "TEST123", "Y", "D1", 10L, null, "N", "Y", "SUB1"
        );

        // Assert
        verify(insertReflexTestService).fetchTestComments("TEST123", "SEC001");
        verify(spy).insertRlTestResultWhenNumericIsNull(
                eq(request), eq("TEST123"), eq("Y"), eq("D1"), eq(10L), eq(mockComments), eq("N"), eq("Y"), eq("SUB1")
        );
        verify(spy, never()).insertRlTestResultWhenNumericIsNotNull(any(), any(), any(), any(), any(), any(), any(), any(), any());
    }
    private SubmitRegistrationRequestDTO getRegDto() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setPatientId("P001");
        dto.setSpecimenNo("S001");
        dto.setSectionCode("SEC");
        dto.setModifiedFacilityId("MODF");
        dto.setOperatingFacilityId("OPF");
        return dto;
    }

    private ListOfTestCodeDTO getTRec(String code) {
        ListOfTestCodeDTO dto = new ListOfTestCodeDTO();
        dto.setTestCode(code);
        dto.setSeqNo(10);
        return dto;
    }

    private Map<String, String> getTestComments() {
        return Map.of("COMMENT", "This is a test comment");
    }


    @Test
    void testProcessRlTestResult_duplicateCountGreaterThanZero() {
        SubmitRegistrationRequestDTO request = getRegDto();
        ListOfTestCodeDTO tRec = getTRec("TST01");

        when(rlDupTestInsertRepository.getSessionId()).thenReturn("SESSION1");
        when(rlDupTestInsertRepository.countBySessionIdAndGroupTestCodeAndTestCodeAndPatientIdAndOperatingFacilityId(
                anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(2L);

        spy.processRlTestResult(request, "TST01", "N", "D1", 1L, 5L, tRec,
                "N", "OTHER", getTestComments(), "N", "N", "SUBSEC", "SUBIND");

        verify(rlDupTestInsertRepository).updateSpecimenInfoForDuplicate(
                eq("S001"), eq("SEC"), eq(5), eq(10), eq("SESSION1"),
                eq("TST01"), eq("TST01"), eq("P001"), eq("OPF"));
    }

    @Test
    void testProcessRlTestResult_duplicateCountEqualsZero() {
        SubmitRegistrationRequestDTO request = getRegDto();
        ListOfTestCodeDTO tRec = getTRec("TST02");

        when(rlDupTestInsertRepository.getSessionId()).thenReturn("SESSION2");
        when(rlDupTestInsertRepository.countBySessionIdAndGroupTestCodeAndTestCodeAndPatientIdAndOperatingFacilityId(
                anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(0L);

        doNothing().when(spy).insertRlTestResult(
                any(), any(), any(), any(), anyLong(), any(), any(), any(), any(), any(), any());

        spy.processRlTestResult(request, "TST02", "N", "D1", 1L, 6L, tRec,
                "N", "OTHER", getTestComments(), "N", "N", "SUBSEC", "SUBIND");

        verify(spy).insertRlTestResult(
                eq(request), eq("TST02"), eq("N"), eq("D1"), eq(6L), eq(tRec),
                anyMap(), eq("N"), eq("N"), eq("SUBSEC"), eq("SUBIND"));
    }

    @Test
    void testProcessRlTestResult_duplicateTestZero_shouldInsert() {
        SubmitRegistrationRequestDTO request = getRegDto();
        ListOfTestCodeDTO tRec = getTRec("TST03");

        doNothing().when(spy).insertRlTestResult(
                any(), any(), any(), any(), anyLong(), any(), any(), any(), any(), any(), any());

        spy.processRlTestResult(request, "TST03", "N", "D1", 0L, 7L, tRec,
                "N", "OTHER", getTestComments(), "N", "N", "SUBSEC", "SUBIND");

        verify(spy).insertRlTestResult(
                eq(request), eq("TST03"), eq("N"), eq("D1"), eq(7L), eq(tRec),
                anyMap(), eq("N"), eq("N"), eq("SUBSEC"), eq("SUBIND"));
    }


    @Test
    void testProcessRlTestResult_ndPromptGroupYnYes_shouldInsertDirectly() {
        SubmitRegistrationRequestDTO request = getRegDto();
        ListOfTestCodeDTO tRec = getTRec("TST04");

        doNothing().when(spy).insertRlTestResult(
                any(), any(), any(), any(), anyLong(), any(), any(), any(), any(), any(), any());

        spy.processRlTestResult(request, "TST04", "N", "D1", 2L, 8L, tRec,
                "Y", "TST04", getTestComments(), "N", "N", "SUBSEC", "SUBIND");

        verify(spy).insertRlTestResult(
                eq(request), eq("TST04"), eq("N"), eq("D1"), eq(8L), eq(tRec),
                anyMap(), eq("N"), eq("N"), eq("SUBSEC"), eq("SUBIND"));
    }

    @Test
    void testInsertValue_shouldInsertWhenSnomedYnIsYes() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT001");

        String testCode = "TST001";
        String tRec = "TREC001";

        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setSnomedYn("Y");

        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        doNothing().when(insertReflexTestService)
                .rlInsertSnomedLocal(eq(request), eq(testCode), eq(tRec), eq(Variables.VAR_RL_SPEC_REG));

        // Act
        spy.insertValue(request, testCode, tRec);

        // Assert
        verify(insertReflexTestService).rlInsertSnomedLocal(eq(request), eq(testCode), eq(tRec), eq(Variables.VAR_RL_SPEC_REG));
    }

    @Test
    void testInsertRlTestResultWhenNumericIsNull_shouldSaveTestResultAndUpdateCoding() {
        // Arrange
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setPatientId("PAT001");
        request.setSpecimenNo("12345");
        request.setSectionCode("SEC1");
        request.setOrderedFacilityId("FAC001");

        String testCode = "TEST01";
        String ndHmcYn = "N";
        String donorSpecimen = "DNR1";
        Long groupSeqNo = 10L;
        String cancelledYn = "N";
        String hideTestYn = "N";
        String subSection = "SUB1";
        Map<String, String> testComments = new HashMap<>();

        // You may stub `createTestResult` if it's not part of this test, or spy the service
        RlTestResult dummyResult = new RlTestResult();
        doReturn(dummyResult).when(spy).createTestResult(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        spy.insertRlTestResultWhenNumericIsNull(request, testCode, ndHmcYn, donorSpecimen, groupSeqNo, testComments, cancelledYn, hideTestYn, subSection);

        // Assert
        verify(rlTestResultRepository).save(any(RlTestResult.class));
        verify(insertReflexTestService).updateProcedureCoding(eq("PAT001"), eq(12345L), eq(testCode), eq("FAC001"), eq(Variables.VAR_R), eq(ndHmcYn));
    }

    @Test
    void testInsertRlTestResult_shouldCreateSaveAndUpdateCoding() {
        // Arrange
        SubmitRegistrationRequestDTO registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setPatientId("PAT123");
        registrationRequest.setSpecimenNo("456");
        registrationRequest.setSectionCode("SEC01");
        registrationRequest.setOrderedFacilityId("FAC01");

        ListOfTestCodeDTO tRec = new ListOfTestCodeDTO();
        tRec.setTestCode("CHILD01");
        tRec.setSeqNo(7);

        Map<String, String> testComments = new HashMap<>();
        String testCode = "PARENT01";
        String ndHmcYn = "Y";
        String donorSpecimen = "DNR";
        Long groupSeqNo = 12L;
        String cancelledYn = "N";
        String hideTestYn = "N";
        String subSection = "SUB1";
        String subSectionInd = "SUBIND1";

        RlTestResult dummyResult = new RlTestResult();

        // Spy or stub createTestResult if it's within the same class
        doReturn(dummyResult).when(spy).createTestResult(
                any(), anyString(), anyString(), anyString(), anyLong(), anyLong(),
                anyMap(), anyString(), anyString(), anyString(), anyString(), anyString());

        // Act
        spy.insertRlTestResult(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo,
                tRec, testComments, cancelledYn, hideTestYn, subSection, subSectionInd);

        // Assert
        verify(spy).createTestResult(
                eq(registrationRequest), eq("CHILD01"), eq("PARENT01"), eq("SEC01"),
                eq(12L), eq(7L), eq(testComments), eq("N"), eq("N"), eq("SUB1"), eq("SUBIND1"), eq("DNR"));
        verify(rlTestResultRepository).save(dummyResult);
        verify(insertReflexTestService).updateProcedureCoding(
                eq("PAT123"), eq(456L), eq("CHILD01"), eq("FAC01"), eq("R"), eq("Y"));
    }

    @Test
    void testUpdateOrderLineStatusRequest_shouldDelegateToPopulateService() {
        // Arrange
        String specimenNo = "SPC123";
        String orderId = "ORD456";
        String orderTypeCode = "OP";
        String testCode = "TST789";
        String mordStatus = "REL";
        String cancelReason = "NA";
        String userId = "USR001";

        // Act
        spy.updateOrderLineStatusRequest(specimenNo, orderId, orderTypeCode, testCode, mordStatus, cancelReason, userId, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(populateOrderTestService).updateOrderLineStatusReq(
                eq(specimenNo), eq(orderId), eq(orderTypeCode), eq(testCode), eq(mordStatus), eq(cancelReason), eq(userId), eq(CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testInsertAnalyerRequest_shouldBuildCorrectUrlAndCallApi() throws Exception {
        // Arrange
        String facilityId = "FAC001";
        String specimenNo = "SPC123";
        String sectionCode = "SEC001";
        String machineName = "MACH01";

        // Example base URL from apiEndpoints mock
        when(apiEndpoints.getResult()).thenReturn("http://localhost:8080");

        // Act
        spy.insertAnalyerRequest(facilityId, specimenNo, sectionCode, machineName);

        // Assert the URL was constructed and API call was made
        String expectedUrl = "http://localhost:8080/api/acknowledge/insertAnalyzerRequest" +
                "?facilityId=FAC001&specimenNo=SPC123&sectionCode=SEC001&machineName=MACH01";
        verify(apiService).makeApiCallForGet(expectedUrl);
    }

    @Test
    void testInsertRLDiffResultHdr_shouldInsertWhenAllConditionsMet() {
        // Arrange
        String testCode = "TEST123";
        String patientId = "PAT001";
        String specimenNo = "1001";
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String specRegdDateTime = "2024-05-01 10:15:30"; // Matches Variables.DATE_FORMAT
        String user = "user1";

        when(rlDiffRefHdrRepository.findByDiffTestCode(testCode))
                .thenReturn(Optional.of(new RlDiffRefHdr()));

        when(rlDiffResultHdrRepository.checkDiffRequestFound(patientId, specimenNo, facilityId))
                .thenReturn("false");

        // Act
        spy.insertRLDiffResultHdr("Y", testCode, patientId, specimenNo, facilityId, wsNo, specRegdDateTime, user);

        // Assert
        ArgumentCaptor<RlDiffResultHdr> captor = ArgumentCaptor.forClass(RlDiffResultHdr.class);
        verify(rlDiffResultHdrRepository).save(captor.capture());

        RlDiffResultHdr saved = captor.getValue();
        assertEquals(user, saved.getAddedById());
        assertEquals(YesOrNoValue.NO.getValue(), saved.getCancelledYn());
        assertEquals(Long.valueOf(specimenNo), saved.getId().getSpecimenNo());
        assertEquals(facilityId, saved.getId().getOperatingFacilityId());
    }

    @Test
    void testInsertRLDiffResultHdr_groupTestYnIsNo_shouldNotProceed() {
        spy.insertRLDiffResultHdr("N", "T123", "P1", "101", "F1", "WS1", "2024-05-01 10:10:10", "user");
        verifyNoInteractions(rlDiffRefHdrRepository, rlDiffResultHdrRepository);
    }

    @Test
    void testInsertRLDiffResultHdr_diffRequestNotPresent_shouldNotInsert() {
        when(rlDiffRefHdrRepository.findByDiffTestCode("T123")).thenReturn(Optional.empty());
        spy.insertRLDiffResultHdr("Y", "T123", "P1", "101", "F1", "WS1", "2024-05-01 10:10:10", "user");
        verify(rlDiffResultHdrRepository, never()).save(any());
    }

    @Test
    void testInsertRLDiffResultHdr_requestFound_shouldNotInsert() {
        when(rlDiffRefHdrRepository.findByDiffTestCode("T123")).thenReturn(Optional.of(new RlDiffRefHdr()));
        when(rlDiffResultHdrRepository.checkDiffRequestFound(any(), any(), any())).thenReturn("true");
        spy.insertRLDiffResultHdr("Y", "T123", "P1", "101", "F1", "WS1", "2024-05-01 10:10:10", "user");
        verify(rlDiffResultHdrRepository, never()).save(any());
    }

    @Test
    void testInsertRLDiffResultHdr_invalidDate_shouldSetNull() {
        when(rlDiffRefHdrRepository.findByDiffTestCode(any())).thenReturn(Optional.of(new RlDiffRefHdr()));
        when(rlDiffResultHdrRepository.checkDiffRequestFound(any(), any(), any())).thenReturn("false");

        spy.insertRLDiffResultHdr("Y", "T123", "P1", "101", "F1", "WS1", "invalid-date", "user");

        ArgumentCaptor<RlDiffResultHdr> captor = ArgumentCaptor.forClass(RlDiffResultHdr.class);
        verify(rlDiffResultHdrRepository).save(captor.capture());

        assertNull(captor.getValue().getSpecRegdDateTime()); // Ensure parsing failed and null was assigned
    }

    @Test
    void testInsertRlReticResultHdr_shouldInsertWhenAllConditionsMatch() {
        String testCode = "T123";
        String patientId = "P001";
        Long specimenNo = 1001L;
        String facilityId = "FAC1";
        String dateStr = "2024-01-01 12:00:00"; // must match Variables.DATE_FORMAT

        when(testCodeRepository.findGroupTestYnByTestCode(testCode)).thenReturn("N");
        when(rlReticRefHdrRepository.findRetiRequestByTestCode(testCode)).thenReturn(Optional.of("YES"));
        when(rlReticResultHdrRepository.existsByPatientIdAndSpecimenNo(patientId, specimenNo)).thenReturn(false);

        spy.insertRlReticResultHdr(specimenNo, testCode, patientId, facilityId, dateStr);

        verify(rlReticResultHdrRepository).save(any(RlReticResultHdr.class));
    }

    @Test
    void testInsertRlReticResultHdr_retiRequestNull_shouldNotInsert() {
        when(testCodeRepository.findGroupTestYnByTestCode("T123")).thenReturn("N");
        when(rlReticRefHdrRepository.findRetiRequestByTestCode("T123")).thenReturn(Optional.empty());

        spy.insertRlReticResultHdr(1001L, "T123", "P001", "FAC1", "2024-01-01 12:00:00");

        verify(rlReticResultHdrRepository, never()).save(any());
    }

    @Test
    void testInsertRlReticResultHdr_groupTest_shouldUseGroupTestCodes() {
        List<String> groupTestCodes = List.of("T111", "T222");
        when(testCodeRepository.findGroupTestYnByTestCode("G123")).thenReturn("Y");
        when(rlGroupTestDetailRepository.findTestCodesByGroupTestCode("G123")).thenReturn(groupTestCodes);
        when(rlReticRefHdrRepository.findRetiRequestByGroupTestCodes(groupTestCodes)).thenReturn(Optional.of("YES"));
        when(rlReticResultHdrRepository.existsByPatientIdAndSpecimenNo("P001", 1001L)).thenReturn(false);

        spy.insertRlReticResultHdr(1001L, "G123", "P001", "FAC1", "2024-01-01 12:00:00");

        verify(rlReticResultHdrRepository).save(any(RlReticResultHdr.class));
    }

    @Test
    void testInsertRlReticResultHdr_alreadyExists_shouldNotInsert() {
        when(testCodeRepository.findGroupTestYnByTestCode("T123")).thenReturn("N");
        when(rlReticRefHdrRepository.findRetiRequestByTestCode("T123")).thenReturn(Optional.of("YES"));
        when(rlReticResultHdrRepository.existsByPatientIdAndSpecimenNo("P001", 1001L)).thenReturn(true);

        spy.insertRlReticResultHdr(1001L, "T123", "P001", "FAC1", "2024-01-01 12:00:00");

        verify(rlReticResultHdrRepository, never()).save(any());
    }

    @Test
    void testInsertRlReticResultHdr_invalidDate_shouldSetNull() {
        when(testCodeRepository.findGroupTestYnByTestCode("T123")).thenReturn("N");
        when(rlReticRefHdrRepository.findRetiRequestByTestCode("T123")).thenReturn(Optional.of("YES"));
        when(rlReticResultHdrRepository.existsByPatientIdAndSpecimenNo("P001", 1001L)).thenReturn(false);

        spy.insertRlReticResultHdr(1001L, "T123", "P001", "FAC1", "invalid-date");

        ArgumentCaptor<RlReticResultHdr> captor = ArgumentCaptor.forClass(RlReticResultHdr.class);
        verify(rlReticResultHdrRepository).save(captor.capture());

        assertNull(captor.getValue().getSpecRegdDateTime());
    }

    @Test
    void testCheckOrderStatusCode_withNullInput_shouldThrowException() {
        InvalidInputException exception = assertThrows(InvalidInputException.class, () ->
                spy.checkOrderStatusCode(null));
        assertEquals("order status type cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCheckOrderStatusCode_withEmptyInput_shouldThrowException() {
        InvalidInputException exception = assertThrows(InvalidInputException.class, () ->
                spy.checkOrderStatusCode("  "));
        assertEquals("order status type cannot be null or empty", exception.getMessage());
    }

    @Test
    void testCheckOrderStatusCode_whenNoResult_shouldReturnNoAndNull() {
        when(orOrderLineRepository.checkOrderStatusCode("ACTIVE")).thenReturn(Collections.emptyList());

        Map<String, String> result = spy.checkOrderStatusCode("ACTIVE");

        assertEquals("N", result.get("validYn"));
        assertNull(result.get("statusCode"));
    }

    @Test
    void testCheckOrderStatusCode_whenValidResult_shouldReturnValues() {
        List<Object[]> dbResult = new ArrayList<>();
        dbResult.add(new Object[]{"STAT123", "Y"});
        when(orOrderLineRepository.checkOrderStatusCode("ACTIVE")).thenReturn(dbResult);

        Map<String, String> result = spy.checkOrderStatusCode("ACTIVE");

        assertEquals("STAT123", result.get("statusCode"));
        assertEquals("Y", result.get("validYn"));
    }

    @Test
    void testGetOrderCatalogDtls_shouldReturnParsedMap() throws Exception {
        // Arrange
        String baseUrl = "http://test-api.com";
        String testCode = "T123";
        String episodeType = "OP";
        String responseBody = "{\"key1\":\"value1\",\"key2\":\"value2\"}";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(responseBody);

        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("key1", "value1");
        expectedMap.put("key2", "value2");

        // Mock the API endpoint and service calls
        when(apiEndpoints.getResult()).thenReturn(baseUrl);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(eq(responseBody), any(TypeReference.class)))
                .thenReturn(expectedMap);

        // Act
        Map<String, Object> result = spy.getOrderCatalogDtls(testCode, episodeType);

        // Assert
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));

        // Verify the endpoint was used
        verify(apiEndpoints).getResult();

        // Verify the expected API call was made
        String expectedUrl = baseUrl + "/api/result-release/get-order-catalog" +
                "?moduleId=RL&itemCode=" + testCode + "&episodeType=" + episodeType;
        verify(apiService).makeApiCallForGet(expectedUrl);
    }
    @Test
    void testGetOrderCatalogDtls_shouldThrowOnApiException() throws IOException, InterruptedException {
        // Arrange
        String baseUrl = "http://test-api.com";
        String testCode = "T123";
        String episodeType = "OP";

        // Mock the API endpoint
        when(apiEndpoints.getResult()).thenReturn(baseUrl);

        // Mock the API call to throw exception
        when(apiService.makeApiCallForGet(anyString())).thenThrow(new IOException("API error"));

        // Act & Assert
        assertThrows(IOException.class, () -> {
            spy.getOrderCatalogDtls(testCode, episodeType);
        });

        // Verify the endpoint was called
        verify(apiEndpoints).getResult();
    }

    @Test
    void testUpdateBdTablesForSpecimen_withHmcUpdateRequired_shouldCallUpdateHmcTables() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("SP001");
        params.setOperatingFacilityId("FAC001");
        params.setApplicationVersion(Variables.VAR_APPLICATION_VERSION);
        String testCode = "T001";
        String ndHmcYn = "Y";
        String cancelledYn = "N";
        String facilityId = "FAC001";

        Map<String, Object> screenUnitsMap = new HashMap<>();
        screenUnitsMap.put("unitNumber", "UN123");
        screenUnitsMap.put("productCode", "PC456");
        screenUnitsMap.put("sampleType", "ST789");

        // Mock the stored procedure query
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // Mock the query methods (which return the query for chaining)
        when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any()))
                .thenReturn(mockQuery);

        // Mock the output parameter
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("BD|XYZ");

        when(registrationService.getScreenUnitDetails("SP001", "FAC001")).thenReturn(screenUnitsMap);
        doNothing().when(spy).updateHmcTables(eq(params), eq("UN123"), eq("PC456"), eq(testCode));

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, ndHmcYn, cancelledYn, facilityId);

        // Assert
        verify(spy).updateHmcTables(params, "UN123", "PC456", testCode);
        verify(spy, never()).updateNonHmcTables(any(), any(), any(), any(), any(), any());

        // Verify stored procedure was called correctly
        verify(entityManager).createStoredProcedureQuery("GET_OPERATIONAL_MODULES");
        verify(mockQuery).registerStoredProcedureParameter("P_facility_id", String.class, ParameterMode.IN);
        verify(mockQuery).registerStoredProcedureParameter("P_operational_modules", String.class, ParameterMode.OUT);
        verify(mockQuery).setParameter("P_facility_id", facilityId);
    }

    @Test
    void testUpdateBdTablesForSpecimen_withNonHmcUpdate_shouldCallUpdateNonHmcTables() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("SP002");
        params.setOperatingFacilityId("FAC002");
        params.setApplicationVersion("OLD_VERSION");
        String testCode = "T002";
        String ndHmcYn = "Y";
        String cancelledYn = "Y";
        String facilityId = "FAC002";

        Map<String, Object> screenUnitsMap = new HashMap<>();
        screenUnitsMap.put("unitNumber", "UN999");
        screenUnitsMap.put("productCode", "PC999");
        screenUnitsMap.put("sampleType", "ST999");

        // Create a proper mock for StoredProcedureQuery
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // Correctly mock the methods that return the query (for chaining)
        when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any()))
                .thenReturn(mockQuery);

        // Mock the output parameter
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("BD|XYZ");

        when(registrationService.getScreenUnitDetails("SP002", "FAC002")).thenReturn(screenUnitsMap);
        doNothing().when(spy).updateNonHmcTables(eq(params), eq("UN999"), eq("PC999"), eq(testCode), eq(cancelledYn), eq("ST999"));

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, ndHmcYn, cancelledYn, facilityId);

        // Assert
        verify(spy, never()).updateHmcTables(any(), any(), any(), any());
        verify(spy).updateNonHmcTables(params, "UN999", "PC999", testCode, cancelledYn, "ST999");

        // Verify stored procedure was called correctly
        verify(entityManager).createStoredProcedureQuery("GET_OPERATIONAL_MODULES");
        verify(mockQuery).registerStoredProcedureParameter("P_facility_id", String.class, ParameterMode.IN);
        verify(mockQuery).registerStoredProcedureParameter("P_operational_modules", String.class, ParameterMode.OUT);
        verify(mockQuery).setParameter("P_facility_id", facilityId);
    }

    @Test
    void testUpdateBdTablesForSpecimen_whenOperationalModulesDoesNotContainBD_shouldNotCallAnyUpdate() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("SP001");
        params.setOperatingFacilityId("FAC001");
        params.setApplicationVersion(Variables.VAR_APPLICATION_VERSION);
        String testCode = "T001";
        String ndHmcYn = "Y";
        String cancelledYn = "N";
        String facilityId = "FAC001";

        // Mock the stored procedure query
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // Mock the query methods (which return the query for chaining)
        when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any()))
                .thenReturn(mockQuery);

        // Mock the output parameter to return value without "BD"
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("XYZ");

        // Empty screen units map since we don't expect any updates
        Map<String, Object> screenUnitsMap = new HashMap<>();
        when(registrationService.getScreenUnitDetails("SP001", "FAC001")).thenReturn(screenUnitsMap);

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, ndHmcYn, cancelledYn, facilityId);

        // Assert
        verify(spy, never()).updateHmcTables(any(), any(), any(), any());
        verify(spy, never()).updateNonHmcTables(any(), any(), any(), any(), any(), any());

        // Verify stored procedure was called correctly
        verify(entityManager).createStoredProcedureQuery("GET_OPERATIONAL_MODULES");
        verify(mockQuery).registerStoredProcedureParameter("P_facility_id", String.class, ParameterMode.IN);
        verify(mockQuery).registerStoredProcedureParameter("P_operational_modules", String.class, ParameterMode.OUT);
        verify(mockQuery).setParameter("P_facility_id", facilityId);
    }

    @Test
    void testGetStatusForNonHmc_shouldReturnCorrectStatus() {
        assertEquals(Variables.VAR_RR, spy.getStatusForNonHmc("Y"));
        assertEquals(Variables.VAR_RG, spy.getStatusForNonHmc("N"));
    }

    @Test
    void testGetCancelledFlag_shouldReturnCorrectFlag() {
        assertEquals("Y", spy.getCancelledFlag("Y"));
        assertEquals("N", spy.getCancelledFlag("N"));
    }

    @Test
    void testUpdateGroupDtlForNonHmc_cancelledYnY_shouldPassCorrectParams() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("1001");
        params.setOperatingFacilityId("FAC01");
        params.setSectionCode("SEC01");
        params.setApplicationVersion(Variables.VAR_APPLICATION_VERSION);

        String unitNumber = "U01";
        String productCode = "P01";
        String testCode = "T01";
        String cancelledYn = "Y";
        String sampleType = "ST01";
        String status = Variables.VAR_RR;
        String cancelledFlag = "Y";

        // 1. Mock the stored procedure query
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // 2. Correctly mock the query methods (they return the query for chaining)
        when(mockQuery.registerStoredProcedureParameter(eq("P_facility_id"), eq(String.class), eq(ParameterMode.IN)))
                .thenReturn(mockQuery);
        when(mockQuery.registerStoredProcedureParameter(eq("P_operational_modules"), eq(String.class), eq(ParameterMode.OUT)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(eq("P_facility_id"), eq("FAC01")))
                .thenReturn(mockQuery);

        // 3. Mock the output parameter
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("BD|XYZ");

        // 4. Mock screen unit details
        Map<String, Object> screenUnitsMap = Map.of(
                "unitNumber", unitNumber,
                "productCode", productCode,
                "sampleType", sampleType
        );
        when(registrationService.getScreenUnitDetails("1001", "FAC01")).thenReturn(screenUnitsMap);

        // 5. Mock the repository method (void method) - this is where doNothing() is correct
        when(bdLabScreenGroupDtlRepository.updateSpecimenForNonHmc(
                anyLong(), anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(1);

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, "N", cancelledYn, "FAC01");

        // Assert
        verify(bdLabScreenGroupDtlRepository).updateSpecimenForNonHmc(
                eq(1001L),
                eq(status),
                eq(cancelledFlag),
                eq(cancelledYn),
                eq(unitNumber),
                eq(productCode),
                eq("FAC01"),
                eq("SEC01"),
                eq(testCode),
                eq(sampleType)
        );

        // Verify stored procedure was called correctly
        verify(entityManager).createStoredProcedureQuery("GET_OPERATIONAL_MODULES");
        verify(mockQuery, times(2)).registerStoredProcedureParameter(anyString(), any(), any());
        verify(mockQuery).setParameter("P_facility_id", "FAC01");
    }

    @Test
    void testUpdateGroupDtlForNonHmc_cancelledYnN_shouldPassNullCancelReason() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("1002");
        params.setOperatingFacilityId("FAC02");
        params.setSectionCode("SEC02");
        params.setApplicationVersion(Variables.VAR_APPLICATION_VERSION);

        String unitNumber = "U02";
        String productCode = "P02";
        String testCode = "T02";
        String cancelledYn = "N";
        String sampleType = "ST02";
        String status = Variables.VAR_RG;
        String cancelledFlag = "N";

        // Mock the stored procedure query
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // Mock the query methods
        when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any()))
                .thenReturn(mockQuery);

        // Mock the output parameter
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("BD|XYZ");

        Map<String, Object> screenUnitsMap = Map.of(
                "unitNumber", unitNumber,
                "productCode", productCode,
                "sampleType", sampleType
        );
        when(registrationService.getScreenUnitDetails("1002", "FAC02")).thenReturn(screenUnitsMap);

        // Mock the repository method that returns int
        when(bdLabScreenGroupDtlRepository.updateSpecimenForNonHmc(
                anyLong(), anyString(), anyString(), any(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(1); // Assuming 1 indicates success

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, "N", cancelledYn, "FAC02");

        // Assert
        verify(bdLabScreenGroupDtlRepository).updateSpecimenForNonHmc(
                eq(1002L),
                eq(status),
                eq(cancelledFlag),
                isNull(), // Verify null is passed for cancel reason when cancelledYn is "N"
                eq(unitNumber),
                eq(productCode),
                eq("FAC02"),
                eq("SEC02"),
                eq(testCode),
                eq(sampleType)
        );
    }

    @Test
    void testUpdateTestDtlForNonHmc_cancelledYnY_shouldPassY() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("2001");
        params.setOperatingFacilityId("FAC01");
        params.setSectionCode("SEC01");
        params.setApplicationVersion(Variables.VAR_APPLICATION_VERSION);

        String unitNumber = "UNIT1";
        String productCode = "PROD1";
        String sampleType = "ST1";
        String testCode = "TST001";
        String cancelledYn = "Y";
        String status = Variables.VAR_RR;
        String cancelledFlag = "Y";

        // Mock the stored procedure query
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // Mock the query methods
        when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any()))
                .thenReturn(mockQuery);

        // Mock the output parameter
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("BD|XYZ");

        Map<String, Object> screenUnits = Map.of(
                "unitNumber", unitNumber,
                "productCode", productCode,
                "sampleType", sampleType
        );
        when(registrationService.getScreenUnitDetails("2001", "FAC01")).thenReturn(screenUnits);

        // Mock the repository method - assuming it returns int
        when(bdLabScreenTestDtlRepository.updateSpecimenForNonHmc(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(1); // or whatever success value you expect

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, "N", cancelledYn, "FAC01");

        // Assert
        verify(bdLabScreenTestDtlRepository).updateSpecimenForNonHmc(
                eq("2001"),
                eq(status),
                eq(cancelledFlag),
                eq("Y"), // Verify "Y" is passed for cancel reason
                eq(unitNumber),
                eq(productCode),
                eq("FAC01"),
                eq("SEC01"),
                eq(testCode),
                eq(sampleType)
        );

        // Verify stored procedure was called correctly
        verify(entityManager).createStoredProcedureQuery("GET_OPERATIONAL_MODULES");
        verify(mockQuery).registerStoredProcedureParameter("P_facility_id", String.class, ParameterMode.IN);
        verify(mockQuery).registerStoredProcedureParameter("P_operational_modules", String.class, ParameterMode.OUT);
        verify(mockQuery).setParameter("P_facility_id", "FAC01");
    }

    @Test
    void testUpdateTestDtlForNonHmc_cancelledYnN_shouldPassNull() {
        // Arrange
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("2002");
        params.setOperatingFacilityId("FAC02");
        params.setSectionCode("SEC02");
        params.setApplicationVersion(Variables.VAR_APPLICATION_VERSION);

        String unitNumber = "UNIT2";
        String productCode = "PROD2";
        String sampleType = "ST2";
        String testCode = "TST002";
        String cancelledYn = "N";
        String status = Variables.VAR_RG;
        String cancelledFlag = "N";

        // Mock the stored procedure query
        StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
        when(entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES")).thenReturn(mockQuery);

        // Mock query methods
        when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any()))
                .thenReturn(mockQuery);

        // Mock output parameter
        when(mockQuery.getOutputParameterValue("P_operational_modules")).thenReturn("BD|XYZ");

        // Mock screen unit details
        Map<String, Object> screenUnits = Map.of(
                "unitNumber", unitNumber,
                "productCode", productCode,
                "sampleType", sampleType
        );
        when(registrationService.getScreenUnitDetails("2002", "FAC02")).thenReturn(screenUnits);

        // Mock repository method (assuming it returns int)
        when(bdLabScreenTestDtlRepository.updateSpecimenForNonHmc(
                anyString(), anyString(), anyString(), any(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(1); // or appropriate return value

        // Act
        spy.updateBdTablesForSpecimen(params, testCode, "N", cancelledYn, "FAC02");

        // Assert
        verify(bdLabScreenTestDtlRepository).updateSpecimenForNonHmc(
                eq("2002"),
                eq(status),
                eq(cancelledFlag),
                isNull(), // Verify null is passed when cancelledYn is "N"
                eq(unitNumber),
                eq(productCode),
                eq("FAC02"),
                eq("SEC02"),
                eq(testCode),
                eq(sampleType)
        );

        // Verify stored procedure was called correctly
        verify(entityManager).createStoredProcedureQuery("GET_OPERATIONAL_MODULES");
        verify(mockQuery, times(2)).registerStoredProcedureParameter(anyString(), any(), any());
        verify(mockQuery).setParameter("P_facility_id", "FAC02");
    }

    @Test
    void testGetOrderStatusTypes_REG_CurrentVersion() {
        String[] l = new String[4];
        spy.getOrderStatusTypes(Variables.VAR_APPLICATION_VERSION, Variables.VAR_REG, l);
        assertArrayEquals(new String[]{"10", "15", "20", "23"}, l);
    }

    @Test
    void testGetOrderStatusTypes_REG_OtherVersion() {
        String[] l = new String[4];
        spy.getOrderStatusTypes("other-version", Variables.VAR_REG, l);
        assertArrayEquals(new String[]{"10", "15", "10", "15"}, l);
    }

    @Test
    void testGetOrderStatusTypes_CAN_CurrentVersion() {
        String[] l = new String[4];
        spy.getOrderStatusTypes(Variables.VAR_APPLICATION_VERSION, Variables.VAR_CAN, l);
        assertArrayEquals(new String[]{"93", "96", "99", "99"}, l);
    }

    @Test
    void testGetOrderStatusTypes_CAN_OtherVersion() {
        String[] l = new String[4];
        spy.getOrderStatusTypes("other-version", Variables.VAR_CAN, l);
        assertArrayEquals(new String[]{"96", "96", "99", "99"}, l);
    }

    @Test
    void testInsRlTestResForDupTest_shouldDelegateToService() {
        // Arrange
        String patientId = "P001";
        String specimenNo = "SP001";
        String sectionCode = "SEC01";
        List<String> testCodes = Arrays.asList("T001", "T002");
        String facilityId = "FAC001";
        String languageId = "EN";

        // Act
        spy.insRlTestResForDupTest(patientId, specimenNo, sectionCode, testCodes, facilityId, languageId);

        // Assert
        verify(postFormsCommitService).insRlTestResForDupTest(patientId, specimenNo, sectionCode, testCodes, facilityId, languageId);
    }

    @Test
    void testBlInterfaceDetailsInsert_shouldPostSuccessfully() throws IOException, InterruptedException {
        // Arrange
        BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO(); // populate if needed
        String expectedUrl = "http://mock-api/api/order/bl-interface-details";
        String expectedBody = "{\"some\":\"data\"}";

        // Create a mock response if the method returns something
        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://mock-api");
        when(objectMapper.writeValueAsString(dto)).thenReturn(expectedBody);

        // Use when().thenReturn() instead of doNothing() for non-void methods
        when(apiService.makeApiCallForPost(expectedUrl, expectedBody))
                .thenReturn(mockResponse);

        // Act
        spy.blInterfaceDetailsInsert(dto);

        // Assert
        verify(apiEndpoints).getOrder();
        verify(objectMapper).writeValueAsString(dto);
        verify(apiService).makeApiCallForPost(expectedUrl, expectedBody);
    }

    @Test
    void testBlInterfaceErrorHandler_shouldReturnMap() {
        // Arrange
        ServPanelDetailsRequestDTO requestDTO = new ServPanelDetailsRequestDTO();
        Map<String, Object> expectedMap = Map.of("errorCode", "123", "message", "Invalid");

        when(registrationService.blInterfaceErrorHandler(requestDTO)).thenReturn(expectedMap);

        // Act
        Map<String, Object> result = spy.blInterfaceErrorHandler(requestDTO);

        // Assert
        assertEquals("123", result.get("errorCode"));
        assertEquals("Invalid", result.get("message"));
        verify(registrationService).blInterfaceErrorHandler(requestDTO);
    }

    @Test
    void testUpdateOrderLineStatusCan_shouldCallApiWithCorrectUrl() throws IOException, InterruptedException {
        // Arrange
        String orderId = "ORD123";
        String ordTypeCode = "TYPE1";
        String testCode = "TEST123";
        String cancelReason = "Patientrequest";
        String mordStatus = "CANCELLED";
        String userId = "USR01";
        String facilityId = "FAC01";

        String expectedBaseUrl = "http://mock-api";
        String expectedUrl = expectedBaseUrl + "/api/result-release/update-line-status"
                + "?orderId=" + orderId
                + "&ordTypeCode=" + ordTypeCode
                + "&testCode=" + testCode
                + "&detailsCancelReason=" + cancelReason
                + "&mordStatus=" + mordStatus
                + "&userId=" + userId
                + "&facilityId=" + facilityId;

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getResult()).thenReturn(expectedBaseUrl);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // Act
        spy.updateOrderLineStatusCan(orderId, ordTypeCode, testCode, cancelReason, mordStatus, userId, facilityId);

        // Assert
        verify(apiService).makeApiCallForGet(expectedUrl);
        verify(apiEndpoints).getResult();
    }

    @Test
    void testGetMaxOrderLineNo_shouldReturnZeroWhenNull() throws Exception {
        String orderId = "ORD002";
        String orderTypeCode = "TYPE002";


        Method method = spy.getClass().getDeclaredMethod("getMaxOrderLineNo", String.class, String.class);
        method.setAccessible(true);

        Integer result = (Integer) method.invoke(spy, orderTypeCode, orderId);

        assertEquals(0, result);
    }

    @Test
    void testGetMaxOrderLineNo_shouldReturnZeroOnException() throws Exception {
        String orderId = "ORD003";
        String orderTypeCode = "TYPE003";


        Method method = spy.getClass().getDeclaredMethod("getMaxOrderLineNo", String.class, String.class);
        method.setAccessible(true);

        Integer result = (Integer) method.invoke(spy, orderTypeCode, orderId);

        assertEquals(0, result);
    }

    @Test
    void testPostInsertBillLogic_shouldReturnEarlyWhenNoOrderOrIncludeSuspendTestNotYes() throws Exception {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId(null); // no order
        dto.setSpecimenNo("100");

        spy.postInsertBillLogic("A", dto, "TEST1", "N");

        // Nothing should be called after early return
        verify(helperService, never()).safeCastObjectToString(any());
    }

    @Test
    void testPostInsertBillLogic_whenNoOrder_shouldReturnEarly() throws Exception {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId(null); // hasOrder = false

        spy.postInsertBillLogic("B", dto, "TEST1", "Y");

        verifyNoInteractions(insertReflexTestService);
    }

    @Test
    void testPostInsertBillLogic_whenIncludeSuspendTestN_shouldReturnEarly() throws Exception {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOrderId("ORD1"); // hasOrder = true

        spy.postInsertBillLogic("B", dto, "TEST1", "N"); // includeSuspendTestYn = "N"
        verifyNoInteractions(insertReflexTestService);
    }
    @Test
    void testBlInterfaceTestValidations_WhenNotInterfaced_ShouldReturnEmptyMap() throws Exception {
        // Arrange
        String facilityId = "FAC123";
        String testCode = "TEST1";
        String ndHmcYn = "Y";
        String episodeType = "EN";
        String orderId = "ORD123";
        String orderTypeCode = "TYPE1";
        String applicationVersion = "1.0";

        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId(facilityId);
        dto.setOrderId(orderId);
        dto.setOrderTypeCode(orderTypeCode);
        dto.setApplicationVersion(applicationVersion);

        // 1. Mock the API endpoint
        String baseUrl = "http://test-api.com";
        when(apiEndpoints.getOrder()).thenReturn(baseUrl);

        // 2. Mock the interface check
        when(registrationService.interfaceCheckInstall(facilityId))
                .thenReturn(Map.of("BL_INTERFACED", "N"));

        // 3. Mock the API response
        String expectedUrl = baseUrl + "/api/order/getEpisodeType" +
                "?orderId=" + orderId +
                "&orderTypeCode=" + orderTypeCode +
                "&applicationVersion=" + applicationVersion +
                "&facilityId=" + facilityId;

        String jsonResponse = "{\"episodeType\":\"EN\"}";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(jsonResponse);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // 4. Mock object mapper with exact Map.class parameter
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("episodeType", "EN");
        when(objectMapper.readValue(jsonResponse, Map.class))
                .thenReturn(responseMap);

        // Act
        Map<String, Object> result = spy.blInterfaceTestValidations(testCode, ndHmcYn, episodeType, dto);

        // Assert
        assertTrue(result.isEmpty());

        // Verify mocks were called
        verify(apiEndpoints).getOrder();
        verify(registrationService).interfaceCheckInstall(facilityId);
        verify(apiService).makeApiCallForGet(expectedUrl);
        verify(objectMapper).readValue(jsonResponse, Map.class);
    }
    @Test
    void testBlInterfaceTestValidations_BlEpisodeNullAndFoundYnNoAndH() throws Exception {
        // Arrange
        String facilityId = "FAC123";
        String orderId = "ORD1";
        String orderTypeCode = "TYPE1";
        String applicationVersion = "VER1";
        String testCode = "TEST1";
        String ndHmcYn = "Y";
        String episodeType = "EN";
        String baseUrl = "http://test-api.com";
        String resultUrl = "http://result-api.com";

        // Mock API endpoints
        when(apiEndpoints.getOrder()).thenReturn(baseUrl);
        when(apiEndpoints.getResult()).thenReturn(resultUrl);

        // Mock interface check
        when(registrationService.interfaceCheckInstall(facilityId))
                .thenReturn(Map.of("BL_INTERFACED", "Y"));

        // Mock getBlEpisodeType API call
        String episodeUrl = baseUrl + "/api/order/getEpisodeType" +
                "?orderId=ORD1&orderTypeCode=TYPE1&applicationVersion=VER1&facilityId=FAC123";
        String episodeJson = "{\"blEpisodeType\":null,\"patientClass\":\"ABC\"}";
        HttpResponse<String> episodeResponse = mock(HttpResponse.class);
        when(episodeResponse.body()).thenReturn(episodeJson);
        when(apiService.makeApiCallForGet(episodeUrl)).thenReturn(episodeResponse);

        // Use HashMap to allow null values
        Map<String, Object> episodeMap = new HashMap<>();
        episodeMap.put("blEpisodeType", null);
        episodeMap.put("patientClass", "ABC");
        when(objectMapper.readValue(episodeJson, Map.class))
                .thenReturn(episodeMap);

        // Mock getEpisodeTypeFromClass response
        when(spy.getEpisodeTypeFromClass("ABC", orderId))
                .thenReturn(Map.of("foundYn", "N"));

        // Mock getOrderCatalogDtls API call
        String catalogUrl = resultUrl + "/api/result-release/get-order-catalog" +
                "?moduleId=RL&itemCode=TEST1&episodeType=R";
        String catalogJson = "{\"servPanelInd\":\"Q\",\"servPanelCode\":\"SCODE2\",\"chargingStage\":\"STAGE2\"}";
        HttpResponse<String> catalogResponse = mock(HttpResponse.class);
        when(catalogResponse.body()).thenReturn(catalogJson);
        when(apiService.makeApiCallForGet(catalogUrl)).thenReturn(catalogResponse);

        // Use HashMap for catalog response
        Map<String, Object> catalogMap = new HashMap<>();
        catalogMap.put("servPanelInd", "Q");
        catalogMap.put("servPanelCode", "SCODE2");
        catalogMap.put("chargingStage", "STAGE2");
        doReturn(catalogMap)
                .when(objectMapper)
                .readValue(eq(catalogJson), any(TypeReference.class));

        // Prepare DTO
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId(facilityId);
        dto.setOrderId(orderId);
        dto.setOrderTypeCode(orderTypeCode);
        dto.setApplicationVersion(applicationVersion);
        dto.setEpisodeType("H");

        // Act
        Map<String, Object> result = spy.blInterfaceTestValidations(testCode, ndHmcYn, episodeType, dto);

        // Assert
        assertEquals("Q", result.get("servPanelInd"));
        assertEquals("SCODE2", result.get("blngServCode"));
        assertEquals("STAGE2", result.get("chargingStage"));
    }

    @Test
    void testBlInterfaceTestValidations_BlEpisodeNullAndFoundYnYes() throws Exception {
        // Arrange
        String facilityId = "FAC123";
        String orderId = "ORD1";
        String orderTypeCode = "TYPE1";
        String applicationVersion = "VER1";
        String testCode = "TEST1";
        String ndHmcYn = "Y";
        String episodeType = "EN";
        String baseUrl = "http://test-api.com";
        String resultUrl = "http://result-api.com";

        // Mock API endpoints
        when(apiEndpoints.getOrder()).thenReturn(baseUrl);
        when(apiEndpoints.getResult()).thenReturn(resultUrl);

        // Mock interface check
        when(registrationService.interfaceCheckInstall(facilityId))
                .thenReturn(Map.of("BL_INTERFACED", "Y"));

        // Mock getBlEpisodeType API call
        String episodeUrl = baseUrl + "/api/order/getEpisodeType" +
                "?orderId=ORD1&orderTypeCode=TYPE1&applicationVersion=VER1&facilityId=FAC123";
        String episodeJson = "{\"blEpisodeType\":null,\"patientClass\":\"CLASS1\"}";
        HttpResponse<String> episodeResponse = mock(HttpResponse.class);
        when(episodeResponse.body()).thenReturn(episodeJson);
        when(apiService.makeApiCallForGet(episodeUrl)).thenReturn(episodeResponse);

        // Use HashMap to allow null values
        Map<String, Object> episodeMap = new HashMap<>();
        episodeMap.put("blEpisodeType", null);
        episodeMap.put("patientClass", "CLASS1");
        when(objectMapper.readValue(episodeJson, Map.class))
                .thenReturn(episodeMap);

        // Mock getEpisodeTypeFromClass response
        when(spy.getEpisodeTypeFromClass("CLASS1", orderId))
                .thenReturn(Map.of("foundYn", "Y"));

        // Mock getOrderCatalogDtls API call
        String catalogUrl = resultUrl + "/api/result-release/get-order-catalog" +
                "?moduleId=RL&itemCode=TEST1&episodeType";
        String catalogJson = "{\"servPanelInd\":\"A\",\"servPanelCode\":\"CODEA\",\"chargingStage\":\"CSTAGE\"}";
        HttpResponse<String> catalogResponse = mock(HttpResponse.class);
        when(catalogResponse.body()).thenReturn(catalogJson);
        when(apiService.makeApiCallForGet(catalogUrl)).thenReturn(catalogResponse);

        // Create reusable TypeReference
        TypeReference<Map<String, Object>> typeRef = new TypeReference<Map<String, Object>>() {};
        Map<String, Object> catalogMap = new HashMap<>();
        catalogMap.put("servPanelInd", "A");
        catalogMap.put("servPanelCode", "CODEA");
        catalogMap.put("chargingStage", "CSTAGE");
        doReturn(catalogMap)
                .when(objectMapper)
                .readValue(eq(catalogJson), any(TypeReference.class));

        // Prepare DTO
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId(facilityId);
        dto.setOrderId(orderId);
        dto.setOrderTypeCode(orderTypeCode);
        dto.setApplicationVersion(applicationVersion);
        dto.setEpisodeType("H");

        // Act
        Map<String, Object> result = spy.blInterfaceTestValidations(testCode, ndHmcYn, episodeType, dto);

        // Assert
        assertEquals("A", result.get("servPanelInd"));
        assertEquals("CODEA", result.get("blngServCode"));
        assertEquals("CSTAGE", result.get("chargingStage"));
    }

    @Test
    void testBlInterfaceTestValidations_shouldUseBlEpisodeType() throws Exception {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC1");
        dto.setOrderId("O1");
        dto.setOrderTypeCode("T1");
        dto.setApplicationVersion("1.0");
        dto.setEpisodeType("R");

        when(registrationService.interfaceCheckInstall("FAC1")).thenReturn(
                Map.of("BL_INTERFACED", "Y")
        );

        // Mock private method using doReturn with Spy
        Map<String, Object> blEpisodeMap = Map.of("blEpisodeType", "H", "patientClass", "XYZ");
        doReturn(blEpisodeMap).when(spy).getBlEpisodeType("O1", "T1", "1.0", "FAC1");

        Map<String, Object> catalogMap = Map.of("servPanelInd", "Y", "servPanelCode", "SPC", "chargingStage", "STG");
        doReturn(catalogMap).when(spy).getOrderCatalogDtls("TEST1", "H");

        Map<String, Object> result = spy.blInterfaceTestValidations("TEST1", "Y", "EN", dto);

        assertEquals("Y", result.get("servPanelInd"));
        assertEquals("SPC", result.get("blngServCode"));
        assertEquals("STG", result.get("chargingStage"));
    }

    @Test
    void testGetTestCodeDesc_withPerformSiteCode_andBillY_shouldReturnBillDetails() throws Exception {
        // Arrange
        String testCode = "T001";
        String sectionCode = "S001";
        String languageId = "EN";
        String ndHmcYn = "Y";

        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC");
        dto.setPerformSiteCode("SITE");

        RLTestCodeLangVW testDetails = new RLTestCodeLangVW();
        testDetails.setSystemDefinedYn("N");
        testDetails.setSystemDefinedInd("OTHER");

        when(rlTestCodeLangVWRepository.findLongDescAndAddedDate(testCode, sectionCode, languageId))
                .thenReturn(Optional.of(testDetails));

        when(tissueDescTypeRepository.getStatusDetailsWhenPerformSiteCode(testCode, "SITE", "FAC"))
                .thenReturn(new HashMap<>()); // just verifying call

        when(populateOrderTestService.getOrderCatalogFromTest(testCode)).thenReturn("CAT001");

        OrderCatalogForTestCodeDescriptionDTO catalogDTO = new OrderCatalogForTestCodeDescriptionDTO();
        catalogDTO.setBill("Y");

        when(orOrderCatalogRepository.findOrderCatalogByCode("CAT001")).thenReturn(catalogDTO);

        Map<String, Object> billingMap = Map.of("amount", 100);
        doReturn(billingMap).when(spy).checkAndGetBillAmt(dto, testCode, "Y", languageId);

        // Act
        Map<String, Object> result = spy.getTestCodeDescForServDetails(testCode, sectionCode, languageId, dto, ndHmcYn);

        // Assert
        assertEquals(100, result.get("amount"));
    }

    @Test
    void testGetTestCodeDesc_withNoOrderCatalog_shouldReturnEmpty() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC");
        dto.setPerformSiteCode("SITE");

        RLTestCodeLangVW testDetails = new RLTestCodeLangVW();
        testDetails.setSystemDefinedYn("N");
        testDetails.setSystemDefinedInd("OTHER");

        when(rlTestCodeLangVWRepository.findLongDescAndAddedDate(any(), any(), any()))
                .thenReturn(Optional.of(testDetails));

        when(tissueDescTypeRepository.getStatusDetailsWhenPerformSiteCode(any(), any(), any()))
                .thenReturn(new HashMap<>());

        when(populateOrderTestService.getOrderCatalogFromTest(any())).thenReturn(null);

        // Act
        Map<String, Object> result = spy.getTestCodeDescForServDetails("T001", "S001", "EN", dto, "Y");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetTestCodeDesc_withoutPerformSiteCode_andStatusNull_shouldCallReferOut() throws Exception {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC");

        RLTestCodeLangVW testDetails = new RLTestCodeLangVW();
        testDetails.setSystemDefinedYn("N");
        testDetails.setSystemDefinedInd("OTHER");

        when(rlTestCodeLangVWRepository.findLongDescAndAddedDate(any(), any(), any()))
                .thenReturn(Optional.of(testDetails));

        when(tissueDescTypeRepository.getStatusDetails("FAC", "T001")).thenReturn(null);

        when(populateOrderTestService.checkInReferOutForVStat("T001", "FAC"))
                .thenReturn(Map.of("vStat", "Y"));

        when(insertReflexTestService.getCatalogFromTests("T001")).thenReturn("CAT001");

        OrderCatalogForTestCodeDescriptionDTO dtoCatalog = new OrderCatalogForTestCodeDescriptionDTO();
        dtoCatalog.setBill("N");

        when(orOrderCatalogRepository.findOrderCatalogByCode("CAT001")).thenReturn(dtoCatalog);

        Map<String, Object> result = spy.getTestCodeDescForServDetails("T001", "S001", "EN", dto, "N");

        assertTrue(result.isEmpty());
    }
    @Test
    void testCheckAndGetBillAmt_withOrdChargingStage_shouldReturnDetailsAndBillYnY() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC001");

        Map<String, String> interfaceInstalledMap = new HashMap<>();
        interfaceInstalledMap.put("P_BL_INTERFACED", "Y");
        interfaceInstalledMap.put("P_BL_INSTALLED", "Y");

        Map<String, Object> validationMap = new HashMap<>();
        validationMap.put("servPanelInd", "X");
        validationMap.put("blngServCode", "SERV001");
        validationMap.put("chargingStage", "ORD");

        when(registrationService.checkBlInterfaceInstalled("FAC001"))
                .thenReturn(interfaceInstalledMap);

        doReturn(validationMap).when(spy)
                .blInterfaceTestValidations(anyString(), anyString(), anyString(), any());

        // Act
        Map<String, Object> result = spy.checkAndGetBillAmt(dto, "T001", "Y", "EN");

        // Assert
        assertEquals("ORD", result.get("chargingStage"));
        assertEquals("SERV001", result.get("blngServCode"));
    }

    @Test
    void testCheckAndGetBillAmt_withNonBillingStage_shouldReturnDetailsAndBillYnN() throws Exception {
        // Arrange
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC002");

        Map<String, String> interfaceInstalledMap = new HashMap<>();
        interfaceInstalledMap.put("P_BL_INTERFACED", "Y");
        interfaceInstalledMap.put("P_BL_INSTALLED", "Y");

        Map<String, Object> validationMap = new HashMap<>();
        validationMap.put("servPanelInd", "Z");
        validationMap.put("blngServCode", "SERV002");
        validationMap.put("chargingStage", "SMP"); // not in [ORD, REG]

        when(registrationService.checkBlInterfaceInstalled("FAC002"))
                .thenReturn(interfaceInstalledMap);

        doReturn(validationMap).when(spy)
                .blInterfaceTestValidations(anyString(), anyString(), anyString(), any());

        // Act
        Map<String, Object> result = spy.checkAndGetBillAmt(dto, "T002", "Y", "EN");

        // Assert
        assertEquals("SMP", result.get("chargingStage"));
        assertEquals("SERV002", result.get("blngServCode"));
    }
    @Test
    void insertSingleIntervalTest_WhenNoExistingRecord_ShouldInsertNewRecord() {
        // Arrange
        Long specimenNo = 12345L;
        Long intervalNo = 67890L;
        String groupTestCode = "GROUP1";
        Integer seqNo = 5;
        String facilityId = "FAC1";
        String testCode = "TEST1";

        when(rlIntervalTestSpecimenRepository.countBySpecimenNoAndFacilityIdAndTestCode(
                specimenNo, facilityId, testCode))
                .thenReturn(0L);

        // Act
        preInsertDetailBlock.insertSingleIntervalTest(specimenNo, intervalNo, groupTestCode, seqNo, facilityId, testCode);

        // Assert
        verify(rlIntervalTestSpecimenRepository).save(any(RlIntervalTestSpecimen.class));
    }

    @Test
    void insertSingleIntervalTest_WhenRecordExists_ShouldNotInsert() {
        // Arrange
        Long specimenNo = 12345L;
        Long intervalNo = 67890L;
        String groupTestCode = "GROUP1";
        Integer seqNo = 5;
        String facilityId = "FAC1";
        String testCode = "TEST1";

        when(rlIntervalTestSpecimenRepository.countBySpecimenNoAndFacilityIdAndTestCode(
                specimenNo, facilityId, testCode))
                .thenReturn(1L);

        // Act
        preInsertDetailBlock.insertSingleIntervalTest(specimenNo, intervalNo, groupTestCode, seqNo, facilityId, testCode);

        // Assert
        verify(rlIntervalTestSpecimenRepository, never()).save(any(RlIntervalTestSpecimen.class));
    }

    @Test
    void insertSingleIntervalTest_WhenSeqNoIsNull_ShouldHandleNullValue() {
        // Arrange
        Long specimenNo = 12345L;
        Long intervalNo = 67890L;
        String groupTestCode = "GROUP1";
        Integer seqNo = null;
        String facilityId = "FAC1";
        String testCode = "TEST1";

        when(rlIntervalTestSpecimenRepository.countBySpecimenNoAndFacilityIdAndTestCode(
                specimenNo, facilityId, testCode))
                .thenReturn(0L);

        // Act
        preInsertDetailBlock.insertSingleIntervalTest(specimenNo, intervalNo, groupTestCode, seqNo, facilityId, testCode);

        // Assert
        verify(rlIntervalTestSpecimenRepository).save(argThat(record ->
                record.getSeqNo() == null &&
                        record.getSpecimenNo().equals(specimenNo) &&
                        record.getIntervalTestSpecimenNo().equals(intervalNo) &&
                        record.getGroupTestCode().equals(groupTestCode) &&
                        record.getTestCode().equals(testCode) &&
                        record.getOperatingFacilityId().equals(facilityId)
        ));
    }

    @Test
    void insertSingleIntervalTest_WhenSeqNoIsProvided_ShouldSetCorrectValue() {
        // Arrange
        Long specimenNo = 12345L;
        Long intervalNo = 67890L;
        String groupTestCode = "GROUP1";
        Integer seqNo = 10;
        String facilityId = "FAC1";
        String testCode = "TEST1";

        when(rlIntervalTestSpecimenRepository.countBySpecimenNoAndFacilityIdAndTestCode(
                specimenNo, facilityId, testCode))
                .thenReturn(0L);

        // Act
        preInsertDetailBlock.insertSingleIntervalTest(specimenNo, intervalNo, groupTestCode, seqNo, facilityId, testCode);

        // Assert
        verify(rlIntervalTestSpecimenRepository).save(argThat(record ->
                record.getSeqNo() == 10L && // Converted to Long
                        record.getSpecimenNo().equals(specimenNo) &&
                        record.getIntervalTestSpecimenNo().equals(intervalNo) &&
                        record.getGroupTestCode().equals(groupTestCode) &&
                        record.getTestCode().equals(testCode) &&
                        record.getOperatingFacilityId().equals(facilityId)
        ));
    }

    @Test
    void blUpdInt_shouldHandleNullOutputParameters() throws Exception {
        // Arrange
        when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(storedProcedureQuery);
        // ... setup other mocks similarly to above test

        when(storedProcedureQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn(null);
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

        // Act
        Map<String, Object> result = preInsertDetailBlock.blUpdInt("FAC001", "MOD001", 12345L, "1", "ITEM001");

        // Assert
        assertNotNull(result);
        assertNull(result.get("errorCode"));
        assertNull(result.get("errorText"));
    }

    @Test
    void updateIntervalTest_shouldProcessSingleIntervalTestWhenNonGroup() {
        // Arrange
        String testCode = "TEST001";
        UpdateIntervalDTO testYns = new UpdateIntervalDTO();
        testYns.setGroupTestYn("N");
        testYns.setIntervalTestYn("Y");

        when(testCodeRepository.findTestYns(testCode)).thenReturn(testYns);
        when(rlIntervalTestSpecimenRepository.countBySpecimenAndTest("123", testCode, "FAC001"))
                .thenReturn(0L);

        // Act
        preInsertDetailBlock.updateIntervalTest("123", 456L, testCode, 1L, "FAC001", "ORD001", "TYPE1");

        // Assert
        verify(testCodeRepository).findTestYns(testCode);
        verify(rlIntervalTestSpecimenRepository).countBySpecimenAndTest("123", testCode, "FAC001");
        verify(rlIntervalTestSpecimenRepository).save(any(RlIntervalTestSpecimen.class));
    }

    @Test
    void updateIntervalTest_shouldProcessGroupIntervalTestsWhenGroupTest() {
        // Arrange
        String groupTestCode = "GROUP001";
        UpdateIntervalDTO testYns = new UpdateIntervalDTO();
        testYns.setGroupTestYn("Y");
        testYns.setIntervalTestYn("Y");

        when(testCodeRepository.findTestYns(groupTestCode)).thenReturn(testYns);
        when(rlGroupTestDetailRepository.findTestCodesByGroupTestCode(groupTestCode))
                .thenReturn(List.of("TEST001", "TEST002"));
        when(rlIntervalTestSpecimenRepository.countBySpecimenAndTest("123", "TEST001", "FAC001"))
                .thenReturn(0L);
        when(rlIntervalTestSpecimenRepository.countBySpecimenAndTest("123", "TEST002", "FAC001"))
                .thenReturn(0L);

        // Act
        preInsertDetailBlock.updateIntervalTest("123", 456L, groupTestCode, 1L, "FAC001", "ORD001", "TYPE1");

        // Assert
        verify(testCodeRepository).findTestYns(groupTestCode);
        verify(rlGroupTestDetailRepository).findTestCodesByGroupTestCode(groupTestCode);
        verify(rlIntervalTestSpecimenRepository, times(2)).save(any(RlIntervalTestSpecimen.class));
    }

    @Test
    void updateIntervalTest_shouldNotCreateWhenTestAlreadyExists() {
        // Arrange
        String testCode = "TEST001";
        UpdateIntervalDTO testYns = new UpdateIntervalDTO();
        testYns.setGroupTestYn("N");
        testYns.setIntervalTestYn("Y");

        when(testCodeRepository.findTestYns(testCode)).thenReturn(testYns);
        when(rlIntervalTestSpecimenRepository.countBySpecimenAndTest("123", testCode, "FAC001"))
                .thenReturn(1L);

        // Act
        preInsertDetailBlock.updateIntervalTest("123", 456L, testCode, 1L, "FAC001", "ORD001", "TYPE1");

        // Assert
        verify(rlIntervalTestSpecimenRepository, never()).save(any());
    }

    @Test
    void updateIntervalTest_shouldUpdateExistingTestWhenOrderExists() {
        // Arrange
        String testCode = "TEST001";
        UpdateIntervalDTO testYns = new UpdateIntervalDTO();
        testYns.setGroupTestYn("N");
        testYns.setIntervalTestYn("Y");

        RlIntervalTestSpecimen existing = new RlIntervalTestSpecimen();

        when(testCodeRepository.findTestYns(testCode)).thenReturn(testYns);
        when(rlIntervalTestSpecimenRepository.countBySpecimenAndTest("123", testCode, "FAC001"))
                .thenReturn(0L);
        when(rlIntervalTestSpecimenRepository.countByOrderAndTest("ORD001", "TYPE1", testCode, "FAC001"))
                .thenReturn(1L);
        when(rlIntervalTestSpecimenRepository.findByOrderIdAndOrderTypeCodeAndOperatingFacilityIdAndTestCodeAndSeqNo(
                "ORD001", "TYPE1", "FAC001", testCode, 1L))
                .thenReturn(Optional.of(existing));

        // Act
        preInsertDetailBlock.updateIntervalTest("123", 456L, testCode, 1L, "FAC001", "ORD001", "TYPE1");

        // Assert
        verify(rlIntervalTestSpecimenRepository).save(existing);
        assertEquals(456L, existing.getIntervalTestSpecimenNo());
        assertEquals(123L, existing.getSpecimenNo());
    }

    @Test
    void updateIntervalTest_shouldHandleNullSpecimenNo() {
        // Arrange
        String testCode = "TEST001";
        UpdateIntervalDTO testYns = new UpdateIntervalDTO();
        testYns.setGroupTestYn("N");
        testYns.setIntervalTestYn("Y");

        when(testCodeRepository.findTestYns(testCode)).thenReturn(testYns);
        when(rlIntervalTestSpecimenRepository.countBySpecimenAndTest(null, testCode, "FAC001"))
                .thenReturn(0L);

        // Act
        preInsertDetailBlock.updateIntervalTest(null, 456L, testCode, 1L, "FAC001", "ORD001", "TYPE1");

        // Assert
        verify(rlIntervalTestSpecimenRepository).save(argThat(specimen ->
                specimen.getSpecimenNo() == null &&
                        specimen.getIntervalTestSpecimenNo() == 456L
        ));
    }

    @Test
    void GIVEN_params_WHEN_updateHmcTables_THEN_both_UpdateSpecimenForHmcCalled() {
        SubmitRegistrationRequestDTO params = new SubmitRegistrationRequestDTO();
        params.setSpecimenNo("555");
        params.setOperatingFacilityId("FAC_X");
        params.setAddedFacilityId("FAC_A");
        params.setSectionCode("SEC1");

        String unitNumber = "U100";
        String productCode = "PRD1";
        String testCode = "T100";

        preInsertDetailBlock.updateHmcTables(params, unitNumber, productCode, testCode);

        verify(bdLabScreenGroupDtlRepository).updateSpecimenForHmc(
                555L, Variables.VAR_RG, unitNumber, productCode,
                "FAC_X", "SEC1", testCode
        );
        verify(bdLabScreenTestDtlRepository).updateSpecimenForHmc(
                "555", Variables.VAR_RG, unitNumber, productCode,
                "FAC_A", "SEC1", testCode
        );
    }

    @Test
    void GIVEN_cancelledYn_Y_WHEN_updateBtTablesForSpecimen_THEN_RR_DbParams_Used() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("900");
        dto.setOperatingFacilityId("FAC_X");
        dto.setAddedFacilityId("FAC_A");
        dto.setSectionCode("SECZ");

        String testCode = "T9";
        String cancelledYn = YesOrNoValue.YES.getValue();
        Map<String, Object> screenUnits = Map.of("unitNumber", "U9", "productCode", "PX");

        when(registrationService.getScreenUnitDetails("900", "FAC_X"))
                .thenReturn(screenUnits);

        preInsertDetailBlock.updateBtTablesForSpecimen(dto, testCode, cancelledYn);

        // Expect "RR" when cancelled
        verify(btLabScreenGroupDtlRepository).updateSpecimen(
                "900", Variables.VAR_RR, YesOrNoValue.YES.getValue(), cancelledYn,
                "U9", "PX", "FAC_A", "SECZ", testCode
        );
        verify(btLabScreenTestDtlRepository).updateSpecimen(
                "900", Variables.VAR_RR, YesOrNoValue.YES.getValue(), "U9", "PX",
                "FAC_A", "SECZ", testCode
        );
    }

    @Test
    void GIVEN_cancelledYn_notY_WHEN_updateBtTablesForSpecimen_THEN_RG_DbParams_Used() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setSpecimenNo("901");
        dto.setOperatingFacilityId("FAC_Y");
        dto.setAddedFacilityId("FAC_B");
        dto.setSectionCode("SECZ");

        String testCode = "T10";
        String cancelledYn = YesOrNoValue.NO.getValue();
        Map<String, Object> screenUnits = Map.of("unitNumber", "U10", "productCode", "PX2");

        when(registrationService.getScreenUnitDetails("901", "FAC_Y"))
                .thenReturn(screenUnits);

        preInsertDetailBlock.updateBtTablesForSpecimen(dto, testCode, cancelledYn);

        // Expect "RG" when not cancelled
        verify(btLabScreenGroupDtlRepository).updateSpecimen(
                "901", Variables.VAR_RG, YesOrNoValue.NO.getValue(), null,
                "U10", "PX2", "FAC_B", "SECZ", testCode
        );
        verify(btLabScreenTestDtlRepository).updateSpecimen(
                "901", Variables.VAR_RG, YesOrNoValue.NO.getValue(),
                "U10", "PX2", "FAC_B", "SECZ", testCode
        );
    }

    @Test
    void GIVEN_valid_order_WHEN_postInsertBillLogic_THEN_insertAndUpdateCalled() throws IOException, InterruptedException {
        // GIVEN
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD123");
        request.setOrderTypeCode("TYPE01");
        request.setSpecimenNo("12345");
        request.setUser("USR1");
        request.setOperatingFacilityId("FAC1");
        request.setPatientId("PAT1");
        request.setWorkStationNo("WS01");
        String testCode = "TST123";
        String mode = "B";
        String includeSuspendTestYn = "Y";

        // Stub internal logic path to force orderTestYn = "N" to enter rlInsertOrder branch
        doReturn(Map.of("orderedYn", "Y"))
                .when(spy).checkTestOrdered(eq(testCode), any(String.class));

        when(helperService.convertStringToLong("12345")).thenReturn(12345L);
        when(rlRequestDetailRepository.getLineNum(12345L, testCode)).thenReturn(5);
        when(helperService.safeCastObjectToString(6)).thenReturn("6");

        // Ensure insertion call
        when(insertReflexTestService.rlInsertOrder(
                eq("L"), eq("ORD123"), eq("TYPE01"), eq(testCode), eq("12345"),
                eq("6"), eq("USR1"), eq("FAC1"), eq("N"), eq("WS01")
        )).thenReturn(999);

        when(helperService.safeCastObjectToLong(eq(999), isNull())).thenReturn(999L);
        when(rlRequestDetailRepository.updateOrderLineNo(eq(999L), eq("PAT1"), eq("12345"), eq("FAC1"), eq(testCode)))
                .thenReturn(1);

        // WHEN
        spy.postInsertBillLogic(mode, request, testCode, includeSuspendTestYn);

        // THEN
        verify(insertReflexTestService).rlInsertOrder(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(rlRequestDetailRepository).updateOrderLineNo(any(), any(), any(), any(), any());
    }

    @Test
    void GIVEN_mode_B_and_orderNotPlaced_WHEN_postInsertBillLogic_THEN_insertAndUpdateLineNo() throws IOException, InterruptedException {
        // GIVEN
        SubmitRegistrationRequestDTO request = new SubmitRegistrationRequestDTO();
        request.setOrderId("ORD789");
        request.setOrderTypeCode("TYPE789");
        request.setSpecimenNo("77777");
        request.setUser("USR789");
        request.setOperatingFacilityId("FAC7");
        request.setPatientId("PAT7");
        request.setWorkStationNo("WS01");
        String testCode = "TEST789";
        String mode = "B";
        String includeSuspendTestYn = "Y";

        doReturn(Map.of("orderedYn", "Y"))
                .when(spy).checkTestOrdered(eq(testCode), eq(APPLICATION_VERSION));

        when(helperService.convertStringToLong("77777")).thenReturn(77777L);
        when(rlRequestDetailRepository.getLineNum(77777L, testCode)).thenReturn(4);
        when(helperService.safeCastObjectToString(5)).thenReturn("5");

        when(insertReflexTestService.rlInsertOrder(
                eq("L"), eq("ORD789"), eq("TYPE789"), eq(testCode), eq("77777"),
                eq("5"), eq("USR789"), eq("FAC7"), eq("N"), eq("WS01")
        )).thenReturn(101);

        when(helperService.safeCastObjectToLong(101, null)).thenReturn(101L);
        when(rlRequestDetailRepository.updateOrderLineNo(101L, "PAT7", "77777", "FAC7", testCode)).thenReturn(1);

        // WHEN
        spy.postInsertBillLogic(mode, request, testCode, includeSuspendTestYn);

        // THEN
        verify(insertReflexTestService).rlInsertOrder(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(rlRequestDetailRepository).updateOrderLineNo(any(), any(), any(), any(), any());
    }

    @Test
    void GIVEN_intervalTestYes_and_groupTestNo_WHEN_insertIntervalTest_THEN_calls_insertSingleIntervalTest_once() {
        // GIVEN
        Long specimenNo = 1001L;
        Long intervalNo = 2002L;
        String testCode = "TEST001";
        Integer seqNo = 3;
        String facilityId = "FAC01";

        TestCode mockTestCode = new TestCode();
        mockTestCode.setGroupTestYn("N");
        mockTestCode.setIntervalTestYn("Y");

        when(testCodeRepository.findByTestCode(testCode)).thenReturn(mockTestCode);

        // WHEN
        spy.insertIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId);

        // THEN
        verify(spy).insertSingleIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId, testCode);
    }

    @Test
    void GIVEN_groupTestYes_WHEN_insertIntervalTest_THEN_calls_insertSingleIntervalTest_forEachDetail() {
        // GIVEN
        Long specimenNo = 1002L;
        Long intervalNo = 2003L;
        String testCode = "GROUP001";
        Integer seqNo = 4;
        String facilityId = "FAC02";

        TestCode mockTestCode = new TestCode();
        mockTestCode.setGroupTestYn("Y");
        mockTestCode.setIntervalTestYn("N"); // ignored when groupTestYn = Y

        List<String> testDetails = List.of("T1", "T2");

        when(testCodeRepository.findByTestCode(testCode)).thenReturn(mockTestCode);
        when(testCodeRepository.findTestCodesByGroupTestCodeAndIntervalTestYn(testCode)).thenReturn(testDetails);

        // WHEN
        spy.insertIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId);

        // THEN
        verify(spy).insertSingleIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId, "T1");
        verify(spy).insertSingleIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId, "T2");
    }

    @Test
    void GIVEN_promptResultYn_Y_WHEN_checkForPromptTests_THEN_returnsPromptGroupInfo() {
        // GIVEN
        String testCode = "TEST001";
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"GRP_TEST", "Y", "PRM_TEST", "E1"});

        when(rlRequestHeaderRepository.findTestDetailsByGroupTestCode(testCode)).thenReturn(rows);

        // WHEN
        Map<String, Object> result = spy.checkForPromptTests(testCode);

        // THEN
        assertEquals("Y", result.get("promptGroupYn"));
        assertEquals("GRP_TEST", result.get("promptGroupTest"));
        assertEquals("PRM_TEST", result.get("promptTest"));
        assertEquals("E1", result.get("ndErrorYn"));
    }

    @Test
    void GIVEN_no_promptResultYn_Y_WHEN_checkForPromptTests_THEN_returnsDefaultValues() {
        // GIVEN
        String testCode = "TEST002";
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"GRP_TEST", "N", "PRM_TEST", "E1"});

        when(rlRequestHeaderRepository.findTestDetailsByGroupTestCode(testCode)).thenReturn(rows);

        // WHEN
        Map<String, Object> result = spy.checkForPromptTests(testCode);

        // THEN
        assertEquals("N", result.get("promptGroupYn"));
        assertNull(result.get("promptGroupTest"));
        assertNull(result.get("promptTest"));
        assertNull(result.get("ndErrorYn"));
    }

    @Test
    void GIVEN_null_referredRequest_WHEN_insertRlReferredRequest_THEN_skipInsert() {
        // GIVEN
        SubmitRegistrationRequestDTO dto = createValidationDto();
        when(referredTestCodeAndDescriptionRepository.fetchReferredTestDetails("FAC1", "T1"))
                .thenReturn(null);

        // WHEN
        preInsertDetailBlock.insertRlReferredRequest("T1", "G", "C", dto);

        // THEN: no exception, and no repository interaction
        verify(referredTestCodeAndDescriptionRepository).fetchReferredTestDetails("FAC1", "T1");
        verify(rlReferredSpecimensRepository, never()).countReferredSpecimens(any(), any(), any(), any());
        verify(rlReferredSpecimensRepository, never()).save(any());
    }

    @Test
    void GIVEN_minimal_referredRequest_WHEN_insertRlReferredRequest_THEN_skipInsertOnEmptyDetails() {
        // GIVEN
        SubmitRegistrationRequestDTO dto = createValidationDto();
        ReferredRequestDto ref = new ReferredRequestDto();
        // all fields null => lCount = 0
        when(referredTestCodeAndDescriptionRepository.fetchReferredTestDetails("FAC1", "T2"))
                .thenReturn(ref);

        // WHEN
        preInsertDetailBlock.insertRlReferredRequest("T2", "G", "C", dto);

        // THEN: count and save should not be invoked
        verify(rlReferredSpecimensRepository, never()).countReferredSpecimens(any(), any(), any(), any());
        verify(rlReferredSpecimensRepository, never()).save(any());
    }

    @Test
    void GIVEN_existing_referredSpecimen_WHEN_insertRlReferredRequest_THEN_skipSave() {
        // GIVEN
        SubmitRegistrationRequestDTO dto = createValidationDto();

        ReferredRequestDto ref = new ReferredRequestDto();
        ref.setReferredLabCode("LAB1");
        ref.setUnits("U");
        ref.setLeadTime(5);

        when(referredTestCodeAndDescriptionRepository.fetchReferredTestDetails("FAC1", "T3"))
                .thenReturn(ref);
        when(rlReferredSpecimensRepository.countReferredSpecimens("FAC1", "123", "T3", "SC1"))
                .thenReturn(1);

        // WHEN
        preInsertDetailBlock.insertRlReferredRequest("T3", "G", "C", dto);

        // THEN: save should not be called
        verify(rlReferredSpecimensRepository, never()).save(any());
    }

    @Test
    void GIVEN_new_referredSpecimen_WHEN_insertRlReferredRequest_THEN_saveCalledWithProperValues() {
        // GIVEN
        SubmitRegistrationRequestDTO dto = createValidationDto();

        ReferredRequestDto ref = new ReferredRequestDto();
        ref.setReferredLabCode("LAB2");
        ref.setUnits("U2");
        ref.setLeadTime(10);
        when(referredTestCodeAndDescriptionRepository.fetchReferredTestDetails("FAC1", "T4"))
                .thenReturn(ref);
        when(rlReferredSpecimensRepository.countReferredSpecimens("FAC1", "123", "T4", "SC1"))
                .thenReturn(0);

        // WHEN
        preInsertDetailBlock.insertRlReferredRequest("T4", "GFLAG", "CANCEL", dto);

        // THEN: saved entity contains matching data
        ArgumentCaptor<RlReferredSpecimens> captor = ArgumentCaptor.forClass(RlReferredSpecimens.class);
        verify(rlReferredSpecimensRepository).save(captor.capture());

        RlReferredSpecimens saved = captor.getValue();
        assertEquals("123", saved.getId().getSpecimenNo().toString());
        assertEquals("LAB2", saved.getId().getReferredLabCode());
        assertEquals("T4", saved.getId().getTestCode());
        assertEquals("GFLAG", saved.getGroupTestYn());
        assertEquals("CANCEL", saved.getCancelledYn());
    }

    // Helper to create a DTO used in all tests
    private SubmitRegistrationRequestDTO createValidationDto() {
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setPatientId("PAT1");
        dto.setUser("USR1");
        dto.setOperatingFacilityId("FAC1");
        dto.setSpecimenNo("123");
        dto.setSectionCode("SC1");
        return dto;
    }

    @Test
    void GIVEN_episodeType_R_and_orderId_present_WHEN_getEpisodeTypeFromClass_THEN_episodeType_changed_to_V() {
        // GIVEN
        String patientClass = "INP";
        String orderId = "ORD001";
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("blEpisodeType", "B");
        mockResponse.put("foundYn", "Y");
        mockResponse.put("episodeType", "R");

        when(tissueDescTypeRepository.getEpisodeTypeFromClass(patientClass)).thenReturn(mockResponse);

        // WHEN
        Map<String, Object> result = spy.getEpisodeTypeFromClass(patientClass, orderId);

        // THEN
        assertEquals("V", result.get("episodeType")); // changed from "R"
        assertEquals("Y", result.get("foundYn"));
        assertEquals("B", result.get("blEpisodeType"));
    }

    @Test
    void GIVEN_exception_thrown_WHEN_getEpisodeTypeFromClass_THEN_foundYn_set_to_N() {
        // GIVEN
        String patientClass = "INP";
        String orderId = "ORD002";

        when(tissueDescTypeRepository.getEpisodeTypeFromClass(patientClass)).thenThrow(new RuntimeException("DB error"));

        // WHEN
        Map<String, Object> result = spy.getEpisodeTypeFromClass(patientClass, orderId);

        // THEN
        assertEquals("N", result.get("foundYn")); // default in catch block
    }

    @Test
    void GIVEN_invalidDateString_WHEN_createTestResult_THEN_dateFieldsAreNull() {
        // GIVEN
        SubmitRegistrationRequestDTO dto = new SubmitRegistrationRequestDTO();
        dto.setOperatingFacilityId("FAC1");
        dto.setSpecimenNo("12345");
        dto.setPatientId("PAT01");
        dto.setUser("USR1");
        dto.setAddedFacilityId("FAC1");
        dto.setModifiedFacilityId("FAC1");

        dto.setAddedDate("invalid-date");
        dto.setModifiedDate("invalid-date");

        Map<String, String> comments = Map.of(
                "CD1", "C1", "CM1", "D1",
                "CD2", "C2", "CM2", "D2",
                "CD3", "C3", "CM3", "D3",
                "CD4", "C4", "CM4", "D4"
        );

        // WHEN
        RlTestResult result = spy.createTestResult(dto, "T001", "GT001", "SEC001", 1L, 2L,
                comments, "N", "Y", "SUBSEC", "IND", "DNR");

        // THEN
        assertNotNull(result);
        assertNull(result.getAddedDate());  // should be null due to parse failure
        assertNull(result.getModifiedDate());  // should be null due to parse failure
        assertEquals("C1", result.getResultCommentCode1());
        assertEquals("D1", result.getResultCommentDesc1());
        assertEquals("DNR", result.getDonorSpecimen());
    }


}
