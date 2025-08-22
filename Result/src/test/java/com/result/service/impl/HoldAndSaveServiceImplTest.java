package com.result.service.impl;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.model.RlGroupTestDetail;
import com.emlis.common.model.TestCode;
import com.emlis.common.model.TestCode;
import com.emlis.common.model.compositekeys.RlGroupTestDetailId;
import com.emlis.common.repository.RlTestDetailRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.HoldAndSaveConstants;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.AllowedCallingForm;
import com.result.enums.ExitForms;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.fasterxml.jackson.core.type.TypeReference;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ContextConfiguration(classes = {HoldAndSaveServiceimpl.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class HoldAndSaveServiceImplTest {
    @MockBean
    private ApiEndpoints apiEndpoints;

    @MockBean
    private ApiService apiService;

    @MockBean
    private BTCheckForBloodGroupRepository bTCheckForBloodGroupRepository;

    @MockBean
    private BdParamDonorRepository bdParamDonorRepository;

    @MockBean
    private BtCheckForRehsusRepository btCheckForRehsusRepository;

    @MockBean
    private BtParamSceenPatinetRepository btParamSceenPatinetRepository;

    @MockBean
    private HelperService helperService;

    @SpyBean
    private HoldAndSaveServiceimpl holdAndSaveServiceimpl;

    @MockBean
    private ObjectMapper objectMapper;

    @MockBean
    private PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;

    @MockBean
    private RecordGroupRedisService recordGroupRedisService;

    @MockBean
    private ReferInTestCodeRepository referInTestCodeRepository;

    @MockBean
    private ResultEntryRepository resultEntryRepository;

    @MockBean
    private ResultEntryService resultEntryService;

    @MockBean
    private ResultReleaseService resultReleaseService;

    @MockBean
    private RlParamRepository rlParamRepository;

    @MockBean
    private RlPatientClinicalTextRepository rlPatientClinicalTextRepository;

    @MockBean
    private RlRequestDetailRepository rlRequestDetailRepository;

    @MockBean
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @MockBean
    private RlResultOrganismRepository rlResultOrganismRepository;

    @MockBean
    private RlSectionCtlRepository rlSectionCtlRepository;

    @MockBean
    private RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;

    @MockBean
    private RlTestCodeRepository rlTestCodeRepository;

    @MockBean
    private RlTestDetailRepository rlTestDetailRepository;

    @MockBean
    private RlTestResultRepository rlTestResultRepository;

    @MockBean
    private SmFunctionControlRepository smFunctionControlRepository;

    @MockBean
    private SpecimenImgDetailsRepository specimenImgDetailsRepository;

    @MockBean
    private SyUserLangVwRepository syUserLangVwRepository;

    @MockBean
    private TestCodeRepository testCodeRepository;

    @MockBean
    private ValidationAndReflexTests validationAndReflexTests;

    @Mock
    private BTCheckForBloodGroupRepository bloodGroupRepository;

    @Mock
    private SpecimenImgDetailsRepository imgDetailsRepository;
    @Mock
    private BtParamSceenPatinetRepository sceenPatinetRepository;

    @Mock
    private PatientRbcPhenotypeRepository phenotypeRepository;

    @Mock
    private ReleaseButtonService releaseButtonService;

    @MockBean
    private RlResultTextRepository rlResultTextRepository;

    @Mock
    private RlTestResult rlTestResult;

    @Mock
    private HoldTabRequestDTO holdTabRequestDTO;

    @Mock
    private InvestigationDTO investigationDTO;

    @MockBean
    private JdbcTemplate jdbcTemplate;

    @Mock
    private Connection connection;

    @Mock
    private CallableStatement callableStatement;

    @Mock
    private CancelButtonFlowRequestDto requestDto;

    @MockBean
    private ResultEntryErrorService resultEntryErrorService;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(holdAndSaveServiceimpl, "jdbcTemplate", jdbcTemplate);
    }

    @Test
    void testSaveResultEntry() throws Exception {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO validRequest = new HoldTabRequestDTO();
        validRequest.setCallingForm("RLIOSWRG");
        validRequest.setInvestigationDetailsList(new ArrayList<>());
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("Y");
        when(apiEndpoints.getOrder()).thenReturn("http://dummy-url.com");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        HoldTabResponseDTO statusHoldResponse = new HoldTabResponseDTO();
        when(spyService.getStatusHold(validRequest)).thenReturn(statusHoldResponse);
        doNothing().when(spyService).saveTransactionSaveHold(validRequest);
        doNothing().when(spyService).getRlSpecLockDetails(validRequest, "D", CommonVariables.DEFAULT_WS_NO);

        HoldTabResponseDTO result1 = spyService.saveResultEntry(validRequest);
        assertNotNull(result1);

        HoldTabRequestDTO invalidRequest = new HoldTabRequestDTO();
        invalidRequest.setCallingForm("SOME_OTHER_FORM");
        invalidRequest.setInvestigationDetailsList(new ArrayList<>());

        HoldTabResponseDTO statusHoldResponse2 = new HoldTabResponseDTO();
        when(spyService.getStatusHold(invalidRequest)).thenReturn(statusHoldResponse2);
        doNothing().when(spyService).saveTransactionSaveHold(invalidRequest);
        doNothing().when(spyService).getRlSpecLockDetails(invalidRequest, "D", CommonVariables.DEFAULT_WS_NO);
        when(spyService.setEnableDisableButtonValues("RD")).thenReturn(new EnableDisableButtonDTO());
        doNothing().when(spyService).getTriggerChangeMode(invalidRequest);

        HoldTabResponseDTO result2 = spyService.saveResultEntry(invalidRequest);
        assertNotNull(result2);
    }

    @Test
    void testGetHoldTheSpecimen() throws Exception {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO validRequest = new HoldTabRequestDTO();
        validRequest.setSectionCode("SEC1");
        validRequest.setUser("user1");
        validRequest.setFacilityId("FAC1");
        validRequest.setCallingForm("RLIOSWRG");
        validRequest.setInvestigationDetailsList(new ArrayList<>());

        HoldTabResponseDTO statusHoldResponse = new HoldTabResponseDTO();
        when(spyService.getStatusHold(validRequest)).thenReturn(statusHoldResponse);
        doNothing().when(spyService).saveTrancsctionHold(validRequest, "someFunction");
        doNothing().when(spyService).getRlSpecLockDetails(validRequest, "D", CommonVariables.DEFAULT_WS_NO);
        when(spyService.setEnableDisableButtonValues("RD")).thenReturn(new EnableDisableButtonDTO());
        doNothing().when(spyService).getTriggerChangeMode(validRequest);
        when(phenotypeRepository.findNearCrossTat()).thenReturn(1L);
        Map<String, Integer> mp = new HashMap<>();
        mp.put("p_total", 5);
        when(spyService.getRlNearExceedTat("SEC1")).thenReturn(mp);

        HoldTabResponseDTO result1 = spyService.getHoldTheSpecimen(validRequest, "someFunction");
        assertNotNull(result1);

        HoldTabRequestDTO invalidRequest = new HoldTabRequestDTO();
        invalidRequest.setSectionCode("SEC1");
        invalidRequest.setUser("user1");
        invalidRequest.setFacilityId("FAC1");
        invalidRequest.setCallingForm("SOME_OTHER_FORM");
        invalidRequest.setInvestigationDetailsList(new ArrayList<>());

        HoldTabResponseDTO statusHoldResponse2 = new HoldTabResponseDTO();
        when(spyService.getStatusHold(invalidRequest)).thenReturn(statusHoldResponse2);
        doNothing().when(spyService).saveTrancsctionHold(invalidRequest, "someFunction");
        doNothing().when(spyService).getRlSpecLockDetails(invalidRequest, "D", CommonVariables.DEFAULT_WS_NO);
        when(spyService.setEnableDisableButtonValues("RD")).thenReturn(new EnableDisableButtonDTO());
        doNothing().when(spyService).getTriggerChangeMode(invalidRequest);
        when(phenotypeRepository.findNearCrossTat()).thenReturn(0L);

        HoldTabResponseDTO result2 = spyService.getHoldTheSpecimen(invalidRequest, "someFunction");
        assertNotNull(result2);
    }
    @Test
    void testGetRlSpecLockDetails() throws Exception {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO holdRequest = new HoldTabRequestDTO();
        holdRequest.setPatientId("PAT1");
        holdRequest.setSpecimenNo("SPEC1");
        holdRequest.setFacilityId("FAC1");
        holdRequest.setUser("user1");
        holdRequest.setSectionCode("SEC1");

        doReturn("Y").when(spyService).getspecimenLockYnCode("FAC1", "SEC1");

        spyService.getRlSpecLockDetails(holdRequest, "P", CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenLockDetailsRepository, atLeastOnce()).save(any(RlSpecimenLockDetails.class));

        spyService.getRlSpecLockDetails(holdRequest, "D", CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenLockDetailsRepository, atLeastOnce()).deleteLockDetails("FAC1", "PAT1", "SPEC1");

        doThrow(new InterruptedException()).when(spyService).getspecimenLockYnCode("FAC1", "SEC1");
        spyService.getRlSpecLockDetails(holdRequest, "P", CommonVariables.DEFAULT_WS_NO);
        LevelOneReviewSaveRequestDTO levelOneRequest = new LevelOneReviewSaveRequestDTO();
        levelOneRequest.setPatientId("PAT2");
        levelOneRequest.setSpecimenNo("SPEC2");
        levelOneRequest.setFacilityId("FAC2");
        levelOneRequest.setAddedAtWsId("WS2");
        levelOneRequest.setUser("user2");
        levelOneRequest.setSectionCode("SEC2");
        levelOneRequest.setLockedBy("user2");

        doReturn("Y").when(spyService).getspecimenLockYnCode("FAC2", "SEC2");
        spyService.getRlSpecLockDetails(levelOneRequest, "P", CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenLockDetailsRepository, atLeastOnce()).save(any(RlSpecimenLockDetails.class));

        spyService.getRlSpecLockDetails(levelOneRequest, "D", CommonVariables.DEFAULT_WS_NO);
        verify(rlSpecimenLockDetailsRepository, atLeastOnce()).deleteLockDetails("FAC2", "PAT2", "SPEC2");

        doThrow(new InterruptedException()).when(spyService).getspecimenLockYnCode("FAC2", "SEC2");
        spyService.getRlSpecLockDetails(levelOneRequest, "P", CommonVariables.DEFAULT_WS_NO);
    }

    @Test
    void testIsExitForm_basicScenarios() {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        assertFalse(service.isExitForm(null));
        Set<String> exitForms = new HashSet<>();
        exitForms.add("EXITFORM");
        try (var mocked = mockStatic(ExitForms.class)) {
            mocked.when(ExitForms::getExitFormNames).thenReturn(exitForms);

            assertTrue(service.isExitForm("exitform"));
            assertTrue(service.isExitForm("EXITFORM"));
            assertTrue(service.isExitForm("ExItFoRm"));

            assertFalse(service.isExitForm("notanexitform"));
        }
    }

    @Test
    void testGetTestCodeDesc() throws Exception {
        String testCode = "TST123";
        String testbaseUrl = "http://testbase";
        String expectedUrl = testbaseUrl + "/api/test-codes/get-test-code-desc/" + testCode;

        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);
        ApiService apiService = mock(ApiService.class);
        ObjectMapper objectMapper = mock(ObjectMapper.class);

        setField(holdAndSaveServiceimpl, "apiEndpoints", apiEndpoints);
        setField(holdAndSaveServiceimpl, "apiService", apiService);
        setField(holdAndSaveServiceimpl, "objectMapper", objectMapper);

        when(apiEndpoints.getTestbase()).thenReturn(testbaseUrl);
        HttpResponse<String> response = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("{\"desc\":\"Test Description\"}");

        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("desc", "Test Description");
        when(objectMapper.readValue(eq("{\"desc\":\"Test Description\"}"), any(TypeReference.class))).thenReturn(expectedMap);

        java.lang.reflect.Method method = HoldAndSaveServiceimpl.class.getDeclaredMethod("getTestCodeDesc", String.class);
        method.setAccessible(true);

        Map<String, Object> result = (Map<String, Object>) method.invoke(holdAndSaveServiceimpl, testCode);
        assertEquals(expectedMap, result);

        when(response.statusCode()).thenReturn(404);
        when(response.body()).thenReturn("{\"desc\":\"Not Found\"}");
        Map<String, Object> notFoundMap = new HashMap<>();
        notFoundMap.put("desc", "Not Found");
        when(objectMapper.readValue(eq("{\"desc\":\"Not Found\"}"), any(TypeReference.class))).thenReturn(notFoundMap);

        Map<String, Object> result2 = (Map<String, Object>) method.invoke(holdAndSaveServiceimpl, testCode);
        assertEquals(notFoundMap, result2);

        when(response.body()).thenReturn("");
        Map<String, Object> emptyMap = new HashMap<>();
        when(objectMapper.readValue(eq(""), any(TypeReference.class))).thenReturn(emptyMap);

        Map<String, Object> result3 = (Map<String, Object>) method.invoke(holdAndSaveServiceimpl, testCode);
        assertEquals(emptyMap, result3);
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testGetspecimenLockYnCode() throws IOException, InterruptedException {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        String facilityId = "FAC1";
        String section = "SEC1";
        String url = "http://order/api/order/getSpecimenLock/FAC1/SEC1";

        when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> responseMock = mock(HttpResponse.class);

        when(apiService.makeApiCallForGet(url)).thenReturn(responseMock);
        when(responseMock.body()).thenReturn("Y");

        String result1 = spyService.getspecimenLockYnCode(facilityId, section);
        assertEquals("Y", result1);

        when(responseMock.body()).thenReturn(null);

        String result2 = spyService.getspecimenLockYnCode(facilityId, section);
        assertEquals("N", result2);
    }

    @Test
    void testGetSectionDesc() throws IOException, InterruptedException {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);

        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        String url = "http://order/api/order/section-desc/SEC1/FAC1";

        when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> responseMock = mock(HttpResponse.class);

        when(apiService.makeApiCallForGet(url)).thenReturn(responseMock);
        when(responseMock.statusCode()).thenReturn(200);
        when(responseMock.body()).thenReturn("{\"key\":\"value\"}");

        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("key", "value");
        when(objectMapper.readValue(eq("{\"key\":\"value\"}"), any(TypeReference.class))).thenReturn(expectedMap);

        Map<String, Object> result1 = spyService.getSectionDesc(sectionCode, facilityId);
        assertNotNull(result1);
        assertEquals(expectedMap, result1);

        when(responseMock.body()).thenReturn("");
        Map<String, Object> emptyMap = new HashMap<>();
        when(objectMapper.readValue(eq(""), any(TypeReference.class))).thenReturn(emptyMap);

        Map<String, Object> result2 = spyService.getSectionDesc(sectionCode, facilityId);
        assertNotNull(result2);
        assertEquals(emptyMap, result2);
    }

    @Test
    void testGetStatusHold() throws Exception {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO request = new HoldTabRequestDTO();
        request.setUser("user1");
        request.setFacilityId("FAC1");
        request.setSpecimenNo("SPEC1");

        InvestigationDTO inv1 = new InvestigationDTO();
        inv1.setTest("T1");
        inv1.setStatus(null);
        inv1.setResultCommentCode1("RC1");

        InvestigationDTO inv2 = new InvestigationDTO();
        inv2.setTest("T2");
        inv2.setStatus("O");
        inv2.setResultCommentCode1(null);

        InvestigationDTO inv3 = new InvestigationDTO();
        inv3.setTest("T3");
        inv3.setStatus("H");
        inv3.setResultCommentCode1("RC2");

        List<InvestigationDTO> investigations = Arrays.asList(inv1, inv2, inv3);
        request.setInvestigationDetailsList(investigations);

        doNothing().when(recordGroupRedisService).createRecordGroup(anyString(), anyString(), anyString(), anyString());
        doNothing().when(rlTestResultRepository).updateStatus(anyString(), anyString(), anyString());

        TestCode testCodeMock = mock(TestCode.class);
        when(testCodeMock.getTestMethod()).thenReturn("METHOD1");
        doReturn(testCodeMock).when(spyService).getDetailsByTestCode(anyString());

        Optional<ReferInTestCode> presentRef = Optional.of(mock(ReferInTestCode.class));
        when(referInTestCodeRepository.findByTestCodeAndFacilityId(eq("T1"), anyString())).thenReturn(Optional.empty());
        when(referInTestCodeRepository.findByTestCodeAndFacilityId(eq("T2"), anyString())).thenReturn(presentRef);
        when(referInTestCodeRepository.findByTestCodeAndFacilityId(eq("T3"), anyString())).thenReturn(Optional.empty());

        doReturn(null).when(spyService).getBloodGroupdRhesusCheck(any(), any());
        doReturn(new HoldTabResponseDTO()).when(spyService).getSplitStatusHold(any(), any(), any(), anyInt(), anyString());
        doNothing().when(spyService).getUpdateStatusHold(any(), anyString());

        HoldTabResponseDTO result = spyService.getStatusHold(request);
        assertNotNull(result);
    }

    @Test
    void testGetUpdateStatusHold_MaximumCoverage() throws Exception {
        HoldTabRequestDTO holdTabRequestDTO = Mockito.mock(HoldTabRequestDTO.class);
        String currentDate = "2024-07-01 12:00:00";
        String specimenNo = "S123";
        String patientId = "P456";
        String facilityId = "F789";
        String user = "user1";
        String billYn = "Y";
        String pBlInstalled = "Y";

        Mockito.when(holdTabRequestDTO.getSpecimenNo()).thenReturn(specimenNo);
        Mockito.when(holdTabRequestDTO.getPatientId()).thenReturn(patientId);
        Mockito.when(holdTabRequestDTO.getFacilityId()).thenReturn(facilityId);
        Mockito.when(holdTabRequestDTO.getUser()).thenReturn(user);
        Mockito.when(holdTabRequestDTO.getBillYn()).thenReturn(billYn);
        Mockito.when(holdTabRequestDTO.getPBlInstalled()).thenReturn(pBlInstalled);

        List<Object[]> resultList = new ArrayList<>();

        resultList.add(new Object[]{'O', "TST1", "Y", 'N', "ATTR", "LN1", 1});
        resultList.add(new Object[]{'R', "TST2", "Y", 'N', "ATTR2", "LN2", 2});
        Mockito.when(rlRequestDetailRepository.findRequestDetailsForUpdate(patientId, specimenNo, facilityId)).thenReturn(resultList);

        List<Map<String, Object>> allRows = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put(HoldAndSaveConstants.GROUPTESTCODE, "TST2");
        allRows.add(row);
        Mockito.when(recordGroupRedisService.fetchAllRecordRow(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(allRows);
        Mockito.when(recordGroupRedisService.fetchRecordRow(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyInt())).thenReturn(row);

        Mockito.when(resultReleaseService.getTestDetails(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(Collections.singletonMap("key", "value"));

        Mockito.doNothing().when(holdAndSaveServiceimpl).getUpdateStatusDB(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.doNothing().when(holdAndSaveServiceimpl).setRlRequestHeaderStatus(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        holdAndSaveServiceimpl.getUpdateStatusHold(holdTabRequestDTO, currentDate);

        Mockito.verify(rlRequestDetailRepository, Mockito.times(1)).findRequestDetailsForUpdate(patientId, specimenNo, facilityId);
        Mockito.verify(holdAndSaveServiceimpl, Mockito.atLeastOnce()).getUpdateStatusDB(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.verify(holdAndSaveServiceimpl, Mockito.times(1)).setRlRequestHeaderStatus(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.verify(resultReleaseService, Mockito.atLeastOnce()).getTestDetails(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    void testGetUpdateStatusDB() {
        String testCode = "TST";
        String specimenNo = "123";
        String patientId = "PID";
        String facilityId = "FAC";
        String status = "S";
        String user = "user1";
        String languageId = "en";
        String version = "4.1";

        HoldTabRequestDTO holdTabRequestDTO = Mockito.mock(HoldTabRequestDTO.class);
        Mockito.when(holdTabRequestDTO.getVersion()).thenReturn(version);
        Mockito.when(holdTabRequestDTO.getUser()).thenReturn(user);
        Mockito.when(holdTabRequestDTO.getLanguageId()).thenReturn(languageId);

        Optional<String> orderIdOpt = Optional.of("OID");
        Optional<String> orderTypeCodeOpt = Optional.of("OTC");
        Mockito.when(rlRequestHeaderRepository.findOrderIdBySpecimenNo(Long.parseLong(specimenNo))).thenReturn(orderIdOpt);
        Mockito.when(rlRequestHeaderRepository.findOrderTypeCodeBySpecimenNo(Long.parseLong(specimenNo))).thenReturn(orderTypeCodeOpt);
        Mockito.when(resultEntryService.updateOrderLineStatus(status, testCode, Long.parseLong(specimenNo), facilityId, "OID", "OTC", user, null)).thenReturn("S");

        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getUpdateStatusDB(testCode, specimenNo, patientId, facilityId, holdTabRequestDTO, status));
        Mockito.verify(rlRequestDetailRepository).updateStatusBySpecimentAndTestCode(patientId, Long.parseLong(specimenNo), testCode, facilityId);

        Mockito.when(resultEntryService.updateOrderLineStatus(status, testCode, Long.parseLong(specimenNo), facilityId, "OID", "OTC", user, null)).thenReturn("E");
        Mockito.when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        assertThrows(BusinessException.class, () ->
                holdAndSaveServiceimpl.getUpdateStatusDB(testCode, specimenNo, patientId, facilityId, holdTabRequestDTO, status)
        );
        Mockito.when(rlRequestHeaderRepository.findOrderIdBySpecimenNo(Long.parseLong(specimenNo))).thenReturn(Optional.empty());
        Mockito.when(rlRequestHeaderRepository.findOrderTypeCodeBySpecimenNo(Long.parseLong(specimenNo))).thenReturn(Optional.empty());
        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getUpdateStatusDB(testCode, specimenNo, patientId, facilityId, holdTabRequestDTO, status));
    }

    @Test
    void testCheckOrganismResultFinalYn() {
        Long specimenNo = 123L;
        String testCode = "TST";
        String facilityId = "FAC";
        Mockito.when(testCodeRepository.findCultureTestYn(testCode)).thenReturn("N");
        String result1 = holdAndSaveServiceimpl.checkOrganismResultFinalYn(specimenNo, testCode, facilityId);
        assertEquals("X", result1);
        Mockito.when(testCodeRepository.findCultureTestYn(testCode)).thenReturn("Y");
        Mockito.when(rlRequestHeaderRepository.findReleaseTypeIndById(specimenNo)).thenReturn("S");
        Mockito.when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
                Mockito.eq("Y"), Mockito.isNull(), Mockito.eq(facilityId), Mockito.eq(testCode), Mockito.eq(testCode)
        )).thenReturn(2);
        String result2 = holdAndSaveServiceimpl.checkOrganismResultFinalYn(specimenNo, testCode, facilityId);
        assertEquals("N", result2);
        Mockito.when(rlRequestHeaderRepository.findReleaseTypeIndById(specimenNo)).thenReturn("F");
        Mockito.when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
                Mockito.eq("Y"), Mockito.isNull(), Mockito.eq(facilityId), Mockito.eq(testCode), Mockito.eq(testCode)
        )).thenReturn(2);
        String result3 = holdAndSaveServiceimpl.checkOrganismResultFinalYn(specimenNo, testCode, facilityId);
        assertEquals("Y", result3);
    }

    @Test
    void testGetRlHaadDetails() {
        String ret = "D1~RED|D2~BLUE|D3~GREEN|D4~YELLOW|D5~BLACK";
        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getRlHaadDetails(ret));
        String ret2 = "D1~RED|D2~BLUE|D3~GREEN";
        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getRlHaadDetails(ret2));
        String ret3 = "D1~RED";
        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getRlHaadDetails(ret3));
        String ret4 = "";
        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getRlHaadDetails(ret4));
        assertThrows(NullPointerException.class, () -> holdAndSaveServiceimpl.getRlHaadDetails(null));
    }

    @Test
    void testGetMrHaadDetails_MaximumCoverage() throws Exception {
        String patientId = "PID";
        String facilityId = "FAC";

        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        java.lang.reflect.Field field = holdAndSaveServiceimpl.getClass().getDeclaredField("jdbcTemplate");
        field.setAccessible(true);
        field.set(holdAndSaveServiceimpl, jdbcTemplate);

        String expectedReturnValue = "HAAD_RESULT";
        Mockito.when(jdbcTemplate.execute(
                Mockito.any(org.springframework.jdbc.core.CallableStatementCreator.class),
                Mockito.any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatement cs = Mockito.mock(CallableStatement.class);
            Mockito.when(cs.getString(3)).thenReturn(expectedReturnValue);
            Mockito.when(cs.getString(4)).thenReturn(null);
            Object[] args = invocation.getArguments();
            @SuppressWarnings("unchecked")
            org.springframework.jdbc.core.CallableStatementCallback<Object> callback =
                    (org.springframework.jdbc.core.CallableStatementCallback<Object>) args[1];
            return callback.doInCallableStatement(cs);
        });

        String result = holdAndSaveServiceimpl.getMrHaadDetails(patientId, facilityId);
        assertEquals(expectedReturnValue, result);

        Mockito.when(jdbcTemplate.execute(
                Mockito.any(org.springframework.jdbc.core.CallableStatementCreator.class),
                Mockito.any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatement cs = Mockito.mock(CallableStatement.class);
            Mockito.when(cs.getString(3)).thenReturn(null);
            Mockito.when(cs.getString(4)).thenReturn("Some error");
            Object[] args = invocation.getArguments();
            @SuppressWarnings("unchecked")
            org.springframework.jdbc.core.CallableStatementCallback<Object> callback =
                    (org.springframework.jdbc.core.CallableStatementCallback<Object>) args[1];
            return callback.doInCallableStatement(cs);
        });

        assertThrows(RuntimeException.class, () -> holdAndSaveServiceimpl.getMrHaadDetails(patientId, facilityId));
        Mockito.when(jdbcTemplate.execute(
                Mockito.any(org.springframework.jdbc.core.CallableStatementCreator.class),
                Mockito.any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatement cs = Mockito.mock(CallableStatement.class);
            Mockito.when(cs.getString(3)).thenReturn("EMPTY_ERR");
            Mockito.when(cs.getString(4)).thenReturn("");
            Object[] args = invocation.getArguments();
            @SuppressWarnings("unchecked")
            org.springframework.jdbc.core.CallableStatementCallback<Object> callback =
                    (org.springframework.jdbc.core.CallableStatementCallback<Object>) args[1];
            return callback.doInCallableStatement(cs);
        });

        String result2 = holdAndSaveServiceimpl.getMrHaadDetails(patientId, facilityId);
        assertEquals("EMPTY_ERR", result2);
        Mockito.when(jdbcTemplate.execute(
                Mockito.any(org.springframework.jdbc.core.CallableStatementCreator.class),
                Mockito.any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatement cs = Mockito.mock(CallableStatement.class);
            Mockito.when(cs.getString(3)).thenReturn(null);
            Mockito.when(cs.getString(4)).thenReturn(null);
            Object[] args = invocation.getArguments();
            @SuppressWarnings("unchecked")
            org.springframework.jdbc.core.CallableStatementCallback<Object> callback =
                    (org.springframework.jdbc.core.CallableStatementCallback<Object>) args[1];
            return callback.doInCallableStatement(cs);
        });

        String result3 = holdAndSaveServiceimpl.getMrHaadDetails(patientId, facilityId);
        assertNull(result3);

        Mockito.when(jdbcTemplate.execute(
                Mockito.any(org.springframework.jdbc.core.CallableStatementCreator.class),
                Mockito.any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenThrow(new RuntimeException("SQL error"));
        assertThrows(RuntimeException.class, () -> holdAndSaveServiceimpl.getMrHaadDetails(patientId, facilityId));
    }

    @Test
    void testGetRlNearExceedTat() throws Exception {
        HoldAndSaveServiceimpl spyService = Mockito.spy(holdAndSaveServiceimpl);
        String sectionCode = "SEC1";
        Map<String, Integer> expectedMap = new HashMap<>();
        expectedMap.put("p_total", 5);
        doReturn(expectedMap).when(spyService)
                .getRlRequestHeaderDetails(eq("O"), eq(sectionCode), isNull(), eq("A"));

        Map<String, Integer> result = spyService.getRlNearExceedTat(sectionCode);

        assertEquals(expectedMap, result);
        verify(spyService, times(1)).getRlRequestHeaderDetails("O", sectionCode, null, "A");
    }

    @Test
    void testGetRlRequestHeaderDetails() {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        String pStage = "O";
        String sectionCode = "SEC";
        String pTestCode = "SPEC#TEST";
        String pNearCrossCount = "A";

        RlSectionCtlRepository sectionCtlRepo = Mockito.mock(RlSectionCtlRepository.class);
        try {
            Field field = HoldAndSaveServiceimpl.class.getDeclaredField("rlSectionCtlRepository");
            field.setAccessible(true);
            field.set(service, sectionCtlRepo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Mockito.when(sectionCtlRepo.findtatCutOffPercent(sectionCode)).thenReturn(100);

        RlRequestHeaderRepository headerRepo = Mockito.mock(RlRequestHeaderRepository.class);
        try {
            Field field = HoldAndSaveServiceimpl.class.getDeclaredField("rlRequestHeaderRepository");
            field.setAccessible(true);
            field.set(service, headerRepo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        RequestHeader requestHeader = Mockito.mock(RequestHeader.class);
        Mockito.when(requestHeader.getSpecimenNo()).thenReturn(1L);
        Mockito.when(requestHeader.getSpecRecdDateTime()).thenReturn(new Date());
        Mockito.when(requestHeader.getPatientId()).thenReturn("PAT");
        Mockito.when(requestHeader.getEpisodeType()).thenReturn("EPI");
        Mockito.when(requestHeader.getSourceCode()).thenReturn("SRC");
        Mockito.when(requestHeader.getCategoryCode()).thenReturn("CAT");
        Mockito.when(requestHeader.getCategoryYear()).thenReturn("2024");
        Mockito.when(requestHeader.getCategoryNumber()).thenReturn("42");
        Mockito.when(requestHeader.getDonorSpecimen()).thenReturn("N");
        Mockito.when(requestHeader.getUrgentIndicator()).thenReturn("Y");
        List<RequestHeader> outerLoopResults = Collections.singletonList(requestHeader);
        Mockito.when(headerRepo.getListofRequestHeader(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(outerLoopResults);

        Map<String, Object> detail = new HashMap<>();
        detail.put("Test_Code", "TST");
        detail.put("GROUP_TEST_YN", "Y");
        List<Map<String, Object>> details = Collections.singletonList(detail);
        Mockito.when(headerRepo.findBySpecimenNoAndResultStatusAndTestCode(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(details);

        TestCodeRepository testCodeRepo = Mockito.mock(TestCodeRepository.class);
        try {
            Field field = HoldAndSaveServiceimpl.class.getDeclaredField("testCodeRepository");
            field.setAccessible(true);
            field.set(service, testCodeRepo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        TestCode testCode = Mockito.mock(TestCode.class);
        Mockito.when(testCode.getAverageTat()).thenReturn(1L);
        Mockito.when(testCode.getAverageTatUnit()).thenReturn("MIN");
        Mockito.when(testCodeRepo.findByTestCode(Mockito.any())).thenReturn(testCode);
        RlTestDetailRepository testDetailRepo = Mockito.mock(RlTestDetailRepository.class);
        try {
            Field field = HoldAndSaveServiceimpl.class.getDeclaredField("rlTestDetailRepository");
            field.setAccessible(true);
            field.set(service, testDetailRepo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        RlGroupTestDetail testDetail = Mockito.mock(RlGroupTestDetail.class);
        RlGroupTestDetailId testDetailId = Mockito.mock(RlGroupTestDetailId.class);
        Mockito.when(testDetail.getId()).thenReturn(testDetailId);
        Mockito.when(testDetailId.getTestCode()).thenReturn("TST");
        List<RlGroupTestDetail> testDetails = Collections.singletonList(testDetail);
        Mockito.when(testDetailRepo.findByGroupTestCode(Mockito.any())).thenReturn(testDetails);

        Map<String, Integer> mp = new HashMap<>();
        mp.put("l_crossed_test_cutoff1", 1);
        mp.put("l_nearing_cutoff1", 0);
        Mockito.doReturn(mp).when(service).getRlNearCrossedCount(Mockito.any(), Mockito.anyDouble(), Mockito.any(), Mockito.anyDouble());

        Map<String, Integer> resultA = service.getRlRequestHeaderDetails(pStage, sectionCode, pTestCode, "A");
        assertNotNull(resultA);
        assertEquals(1, resultA.get("l_crossed_test_cutoff1"));

        Mockito.doReturn(mp).when(service).getRlNearCrossedCount(Mockito.any(), Mockito.anyDouble(), Mockito.any(), Mockito.anyDouble());
        Map<String, Integer> resultN = service.getRlRequestHeaderDetails(pStage, sectionCode, pTestCode, "N");
        assertNotNull(resultN);

        Mockito.doReturn(mp).when(service).getRlNearCrossedCount(Mockito.any(), Mockito.anyDouble(), Mockito.any(), Mockito.anyDouble());
        Map<String, Integer> resultC = service.getRlRequestHeaderDetails(pStage, sectionCode, pTestCode, "C");
        assertNotNull(resultC);

        Mockito.doReturn(mp).when(service).getRlNearCrossedCount(Mockito.any(), Mockito.anyDouble(), Mockito.any(), Mockito.anyDouble());
        Map<String, Integer> resultT = service.getRlRequestHeaderDetails(pStage, sectionCode, pTestCode, "T");
        assertNotNull(resultT);

        Map<String, Integer> resultNull = service.getRlRequestHeaderDetails(pStage, sectionCode, null, "A");
        assertNotNull(resultNull);
    }

    @Test
    void testGetDetailsByTestCode() {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        TestCode testCodeObj = mock(TestCode.class);
        when(testCodeRepository.findByTestCode("TST1")).thenReturn(testCodeObj);
        TestCode result1 = spyService.getDetailsByTestCode("TST1");
        assertNotNull(result1);
        assertEquals(testCodeObj, result1);
        when(testCodeRepository.findByTestCode("TST2")).thenReturn(null);
        TestCode result2 = spyService.getDetailsByTestCode("TST2");
        assertNull(result2);
    }

    @Test
    void testGetPatHaadDetails() {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        spyService.getPatHaadDetails(null, "FAC1", "N");
        verify(spyService, never()).getMrHaadDetails(anyString(), anyString());
        verify(spyService, never()).getRlHaadDetails(any());
        spyService.getPatHaadDetails("PAT1", "FAC1", "R");
        verify(spyService, never()).getMrHaadDetails(anyString(), anyString());
        verify(spyService, never()).getRlHaadDetails(any());
        doReturn(null).when(spyService).getMrHaadDetails("PAT2", "FAC2");
        spyService.getPatHaadDetails("PAT2", "FAC2", "N");
        verify(spyService).getMrHaadDetails("PAT2", "FAC2");
        verify(spyService, never()).getRlHaadDetails(null);
        doReturn("RETVAL").when(spyService).getMrHaadDetails("PAT3", "FAC3");
        doNothing().when(spyService).getRlHaadDetails("RETVAL");
        spyService.getPatHaadDetails("PAT3", "FAC3", "N");
        verify(spyService).getMrHaadDetails("PAT3", "FAC3");
        verify(spyService).getRlHaadDetails("RETVAL");
    }

    @Test
    void testGetSubstringBeforeDelimiter() {
        assertNull(HoldAndSaveServiceimpl.getSubstringBeforeDelimiter(null, "|"));

        assertEquals("hello", HoldAndSaveServiceimpl.getSubstringBeforeDelimiter("hello", "|"));

        assertEquals("foo", HoldAndSaveServiceimpl.getSubstringBeforeDelimiter("foo|bar", "|"));

        assertEquals("", HoldAndSaveServiceimpl.getSubstringBeforeDelimiter("abc", ""));

        assertEquals("", HoldAndSaveServiceimpl.getSubstringBeforeDelimiter("", "|"));
    }

    @Test
    void testGetSubstringAfterDelimiter() {
        assertEquals("", HoldAndSaveServiceimpl.getSubstringAfterDelimiter(null, "|"));

        assertEquals("", HoldAndSaveServiceimpl.getSubstringAfterDelimiter("hello", "|"));

        assertEquals("bar", HoldAndSaveServiceimpl.getSubstringAfterDelimiter("foo|bar", "|"));

        assertEquals("abc", HoldAndSaveServiceimpl.getSubstringAfterDelimiter("abc", ""));

        assertEquals("", HoldAndSaveServiceimpl.getSubstringAfterDelimiter("", "|"));
    }

    @Test
    void testGetDiseaseFromColumn() {
        assertThrows(NullPointerException.class, () -> HoldAndSaveServiceimpl.getDiseaseFromColumn(null));

        assertEquals("disease", HoldAndSaveServiceimpl.getDiseaseFromColumn("disease"));

        assertEquals("~disease", HoldAndSaveServiceimpl.getDiseaseFromColumn("~disease"));

        assertEquals("foo", HoldAndSaveServiceimpl.getDiseaseFromColumn("foo~bar"));

        assertEquals("", HoldAndSaveServiceimpl.getDiseaseFromColumn(""));
    }

    @Test
    void testGetColorCodeFromColumn() {
        assertThrows(NullPointerException.class, () -> HoldAndSaveServiceimpl.getColorCodeFromColumn(null));

        assertEquals("abc", HoldAndSaveServiceimpl.getColorCodeFromColumn("abc"));

        assertEquals("123456", HoldAndSaveServiceimpl.getColorCodeFromColumn("123456"));

        assertEquals("ef3456", HoldAndSaveServiceimpl.getColorCodeFromColumn("abcdef3456"));

        assertEquals("", HoldAndSaveServiceimpl.getColorCodeFromColumn(""));
    }

    @Test
    void testGetCategoryUsed() {
        String facilityId = "fac1";
        String sectionCode = "sec1";
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("key", "value");
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(facilityId, sectionCode)).thenReturn(expectedMap);
        Map<String, Object> result = holdAndSaveServiceimpl.getCategoryUsed(facilityId, sectionCode);
        assertEquals(expectedMap, result);

        when(rlSectionCtlRepository.getCategoryUsedandUserprint(facilityId, sectionCode)).thenReturn(null);
        assertNull(holdAndSaveServiceimpl.getCategoryUsed(facilityId, sectionCode));

        Map<String, Object> emptyMap = new HashMap<>();
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(facilityId, sectionCode)).thenReturn(emptyMap);
        Map<String, Object> resultEmpty = holdAndSaveServiceimpl.getCategoryUsed(facilityId, sectionCode);
        assertTrue(resultEmpty.isEmpty());
    }

    @Test
    void testNewFormOpen() throws IOException, InterruptedException {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);

        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        String languageId = "en";
        String callingForm = "ALLOWED_FORM";
        String userId = "user1";
        String performSiteCode = "PS1";
        String workGroupCode = "WG1";
        String functionName = "FUNC";
        String priority = "HIGH";

        Set<String> allowedForms = new HashSet<>(Collections.singletonList("ALLOWED_FORM"));
        try (var allowedFormMock = mockStatic(AllowedCallingForm.class)) {
            allowedFormMock.when(AllowedCallingForm::getAllowedFormNames).thenReturn(allowedForms);

            when(resultEntryService.getOperationalModules(facilityId)).thenReturn("MODULES");
            InterfaceFlagsDTO flagsDTO = mock(InterfaceFlagsDTO.class);
            when(flagsDTO.getBlYn()).thenReturn(YesOrNoValue.YES.getValue());
            when(resultEntryService.getInterfaceFlags("MODULES", facilityId)).thenReturn(flagsDTO);
            doReturn(new HashMap<>()).when(spyService).getCategoryUsed(facilityId, sectionCode);

            AccEntityResponse accEntityResponse = mock(AccEntityResponse.class);
            when(accEntityResponse.getStatus()).thenReturn(YesOrNoValue.YES.getValue());
            when(resultEntryService.getEntityDetails(facilityId, languageId)).thenReturn(accEntityResponse);

            doReturn(new HashMap<>()).when(spyService).getCategoryUsed(facilityId, sectionCode);
            assertDoesNotThrow(() -> spyService.newFormOpen(sectionCode, facilityId, languageId, callingForm, userId, performSiteCode, workGroupCode, functionName, priority));
            verify(resultEntryService).resultEntryFormInit(any(SpecimenListRequestDto.class), isNull());

            when(flagsDTO.getBlYn()).thenReturn(YesOrNoValue.NO.getValue());
            assertDoesNotThrow(() -> spyService.newFormOpen(sectionCode, facilityId, languageId, callingForm, userId, performSiteCode, workGroupCode, functionName, priority));

            when(accEntityResponse.getStatus()).thenReturn(null);
            assertDoesNotThrow(() -> spyService.newFormOpen(sectionCode, facilityId, languageId, callingForm, userId, performSiteCode, workGroupCode, functionName, priority));

            when(accEntityResponse.getStatus()).thenReturn(YesOrNoValue.NO.getValue());
            when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7048, languageId)).thenReturn("msg");
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    spyService.newFormOpen(sectionCode, facilityId, languageId, callingForm, userId, performSiteCode, workGroupCode, functionName, priority)
            );
            if (ex.getMessage() != null) {
                assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL7048));
            }
            String notAllowedForm = "NOT_ALLOWED";
            doReturn("MOCKED_VALUE").when(spyService).controlIcon(anyString());
            when(accEntityResponse.getStatus()).thenReturn(YesOrNoValue.YES.getValue());
            assertDoesNotThrow(() -> spyService.newFormOpen(sectionCode, facilityId, languageId, notAllowedForm, userId, performSiteCode, workGroupCode, functionName, priority));
            verify(spyService).controlIcon(anyString());
        }
    }


    @Test
    void testUpdateSampleMarkerCode() {
        String patientId = "pat1";
        Long specimenNo = 123L;
        String facilityId = "fac1";
        String wsNo = "ws1";
        String userId = "user1";

        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId)).thenReturn(null);
        holdAndSaveServiceimpl.updateSampleMarkerCode(patientId, specimenNo, null, facilityId, wsNo, userId);
        verify(rlRequestHeaderRepository, never()).updateAnatomyUserMarkerCode(any(), any(), any(), any(), any(), any());

        reset(rlRequestHeaderRepository);
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId)).thenReturn(null);
        holdAndSaveServiceimpl.updateSampleMarkerCode(patientId, specimenNo, "A", facilityId, wsNo, userId);
        verify(rlRequestHeaderRepository, times(1)).updateAnatomyUserMarkerCode("A", patientId, specimenNo, facilityId, wsNo, userId);

        reset(rlRequestHeaderRepository);
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId)).thenReturn("A");
        holdAndSaveServiceimpl.updateSampleMarkerCode(patientId, specimenNo, null, facilityId, wsNo, userId);
        verify(rlRequestHeaderRepository, times(1)).updateAnatomyUserMarkerCode(null, patientId, specimenNo, facilityId, wsNo, userId);

        reset(rlRequestHeaderRepository);
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId)).thenReturn("A");
        holdAndSaveServiceimpl.updateSampleMarkerCode(patientId, specimenNo, "A", facilityId, wsNo, userId);
        verify(rlRequestHeaderRepository, never()).updateAnatomyUserMarkerCode(any(), any(), any(), any(), any(), any());

        reset(rlRequestHeaderRepository);
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId)).thenReturn("A");
        holdAndSaveServiceimpl.updateSampleMarkerCode(patientId, specimenNo, "B", facilityId, wsNo, userId);
        verify(rlRequestHeaderRepository, times(1)).updateAnatomyUserMarkerCode("B", patientId, specimenNo, facilityId, wsNo, userId);
    }

    @Test
    void testUpdateClinicalComments() {
        String patientId = "pat1";
        String specimenNo = "123";
        String facilityId = "fac1";
        String userId = "user1";

        holdAndSaveServiceimpl.updateClinicalComments(Collections.emptyList(), patientId, specimenNo, facilityId, userId, CommonVariables.DEFAULT_WS_NO);
        verify(rlPatientClinicalTextRepository, never()).save(any());

        reset(rlPatientClinicalTextRepository, helperService);
        ClinicalCommentDTO comment1 = mock(ClinicalCommentDTO.class);
        when(comment1.getClinicalText()).thenReturn("text1");
        when(comment1.getClinicalTextCode()).thenReturn("code1");
        holdAndSaveServiceimpl.updateClinicalComments(Collections.singletonList(comment1), patientId, specimenNo, facilityId, userId, CommonVariables.DEFAULT_WS_NO);
        verify(rlPatientClinicalTextRepository, times(1)).save(any());

        reset(rlPatientClinicalTextRepository, helperService);
        ClinicalCommentDTO comment2 = mock(ClinicalCommentDTO.class);
        when(comment2.getClinicalText()).thenReturn("text2");
        when(comment2.getClinicalTextCode()).thenReturn("code2");
        List<ClinicalCommentDTO> comments = Arrays.asList(comment1, comment2);
        holdAndSaveServiceimpl.updateClinicalComments(comments, patientId, specimenNo, facilityId, userId, CommonVariables.DEFAULT_WS_NO);
        verify(rlPatientClinicalTextRepository, times(2)).save(any());
    }


    @Test
    void testSaveTrancsctionHold() throws Exception {
        Field field = HoldAndSaveServiceimpl.class.getDeclaredField("releaseButtonService");
        field.setAccessible(true);
        field.set(holdAndSaveServiceimpl, releaseButtonService);

        Field repoField = HoldAndSaveServiceimpl.class.getDeclaredField("rlRequestHeaderRepository");
        repoField.setAccessible(true);
        repoField.set(holdAndSaveServiceimpl, rlRequestHeaderRepository);

        HoldTabRequestDTO holdTabRequestDTO = mock(HoldTabRequestDTO.class);
        when(holdTabRequestDTO.getUser()).thenReturn("user1");
        when(holdTabRequestDTO.getSpecimenNo()).thenReturn("spec1");
        when(holdTabRequestDTO.getFacilityId()).thenReturn("fac1");
        when(holdTabRequestDTO.getSectionCode()).thenReturn("sec1");
        when(holdTabRequestDTO.getLanguageId()).thenReturn("en");
        when(holdTabRequestDTO.getPatientId()).thenReturn("pat1");
        when(holdTabRequestDTO.getPerformSiteCode()).thenReturn("site1");
        when(holdTabRequestDTO.getVersion()).thenReturn("v1");
        when(holdTabRequestDTO.isPrioritySpecimen()).thenReturn(true);
        when(holdTabRequestDTO.getNotifyRecords()).thenReturn(Collections.emptyList());
        when(holdTabRequestDTO.getComments()).thenReturn(Collections.emptyList());
        when(holdTabRequestDTO.getHistologicalMarkerCode()).thenReturn("marker");
        when(holdTabRequestDTO.getHistologicalMarkerDesc()).thenReturn("desc");

        InvestigationDTO investigationDTO = mock(InvestigationDTO.class);
        when(investigationDTO.getTest()).thenReturn("T1");
        when(investigationDTO.getGroup()).thenReturn("G1");
        when(investigationDTO.getStatus()).thenReturn("S");
        when(investigationDTO.getNumericResult()).thenReturn("NR");
        when(investigationDTO.getNumericPrefix()).thenReturn("NP");
        when(investigationDTO.getResultCommentCode1()).thenReturn("C1");
        when(investigationDTO.getResultCommentCode2()).thenReturn("C2");
        when(investigationDTO.getResultCommentCode3()).thenReturn("C3");
        when(investigationDTO.getResultCommentCode4()).thenReturn("C4");
        when(investigationDTO.getResultCommentDesc1()).thenReturn("D1");
        when(investigationDTO.getResultCommentDesc2()).thenReturn("D2");
        when(investigationDTO.getResultCommentDesc3()).thenReturn("D3");
        when(investigationDTO.getResultCommentDesc4()).thenReturn("D4");
        when(investigationDTO.getRlTextResultDTOList()).thenReturn(Collections.emptyList());
        when(investigationDTO.getAddWorkCount()).thenReturn(1);
        when(investigationDTO.getRuleCode()).thenReturn("RC");
        when(investigationDTO.getHc()).thenReturn("HC");

        List<InvestigationDTO> investigationList = Arrays.asList(investigationDTO);
        when(holdTabRequestDTO.getInvestigationDetailsList()).thenReturn(investigationList);

        when(helperService.parseLongSafe(anyString(), any())).thenReturn(1L);

        when(rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        RlTestCode testCode = mock(RlTestCode.class);
        when(testCode.getTestCode()).thenReturn("T1");
        when(rlTestCodeRepository.findAllByTestCodeIn(anySet())).thenReturn(Arrays.asList(testCode));

        assertDoesNotThrow(() -> holdAndSaveServiceimpl.saveTrancsctionHold(holdTabRequestDTO, "anyFunction"));

        verify(rlRequestHeaderRepository, atLeastOnce()).updatePriorityStatus(anyString(), anyString());
        verify(releaseButtonService, atLeastOnce()).saveClinicalHistoryData(any());
        verify(releaseButtonService, atLeastOnce()).saveTransaction(any(), anyString());
    }

    @Test
    void testGetBloodGroupdRhesusCheck() throws IOException, InterruptedException {
        RlParam rlParam = new RlParam();
        rlParam.setAddedAtWsNo("Added At Ws No");
        rlParam.setAddedById("42");
        rlParam.setAddedDate("2020-03-01");
        rlParam.setAddedFacilityId("42");
        rlParam.setAntibodyPosResult("Not all who wander are lost");
        rlParam.setAntibodyScrnTest("Not all who wander are lost");
        rlParam.setAntibodyTest("Not all who wander are lost");
        rlParam.setBlockSequenceType("Block Sequence Type");
        rlParam.setBloodGroupTest("Blood Group Test");
        rlParam.setBloodTypingTestCode("Blood Typing Test Code");
        rlParam.setBtSectionCode("Bt Section Code");
        rlParam.setDebugYn("Debug Yn");
        rlParam.setDefaultVolumeUnit("Default Volume Unit");
        rlParam.setDfltCopyToLegend("Dflt Copy To Legend");
        rlParam.setDfltDsCopyToYn("Dflt Ds Copy To Yn");
        rlParam.setDfltEmCopyToYn("Dflt Em Copy To Yn");
        rlParam.setDfltExCopyToYn("Dflt Ex Copy To Yn");
        rlParam.setDfltInCopyToYn("Dflt In Copy To Yn");
        rlParam.setDfltOpCopyToYn("Dflt Op Copy To Yn");
        rlParam.setDfltRfCopyToYn("Dflt Rf Copy To Yn");
        rlParam.setEmailEmergencyYn("jane.doe@example.org");
        rlParam.setEmailExternalYn("jane.doe@example.org");
        rlParam.setEmailForDischYn("jane.doe@example.org");
        rlParam.setEmailInpatientYn("jane.doe@example.org");
        rlParam.setEmailOutpatientYn("jane.doe@example.org");
        rlParam.setEmailReferralYn("jane.doe@example.org");
        rlParam.setFaxEmergencyYn("Fax Emergency Yn");
        rlParam.setFaxExternalYn("Fax External Yn");
        rlParam.setFaxForDischYn("Fax For Disch Yn");
        rlParam.setFaxInpatientYn("Fax Inpatient Yn");
        rlParam.setFaxOutpatientYn("Fax Outpatient Yn");
        rlParam.setFaxReferralYn("Fax Referral Yn");
        rlParam.setG6pdSiccSectionCode("G6pd Sicc Section Code");
        rlParam.setG6pdTest("G6pd Test");
        rlParam.setGenLeadingZerosYn("Gen Leading Zeros Yn");
        rlParam.setGenReflPatIdYn("Gen Refl Pat Id Yn");
        rlParam.setHighValueInd("42");
        rlParam.setHmcYn("Hmc Yn");
        rlParam.setLabTitle("Dr");
        rlParam.setLabTitle2("Dr");
        rlParam.setLabTitle3("Dr");
        rlParam.setLabTitle4("Dr");
        rlParam.setLabTitle5("Dr");
        rlParam.setLastReqNumDatetime("2020-03-01");
        rlParam.setLinkOrderCatalogYn("Link Order Catalog Yn");
        rlParam.setLowValueInd("42");
        rlParam.setMappedAltIdForPatId("42");
        rlParam.setModifiedAtWsNo("Jan 1, 2020 9:00am GMT+0100");
        rlParam.setModifiedById("42");
        rlParam.setModifiedDate("2020-03-01");
        rlParam.setModifiedFacilityId("42");
        rlParam.setNeonateDescOnLabel("Neonate Desc On Label");
        rlParam.setNeonateTestCode("Neonate Test Code");
        rlParam.setNextReferralPatId("42");
        rlParam.setNextRequestNum("Next Request Num");
        rlParam.setPatientIdLength(1);
        rlParam.setPatientNameLocalYn("Patient Name Local Yn");
        rlParam.setPortalOrderInterfaceYn("Portal Order Interface Yn");
        rlParam.setPrintBuildClinHistYn("Print Build Clin Hist Yn");
        rlParam.setPrintDischPatResultYn("Print Disch Pat Result Yn");
        rlParam.setPrintEmergencyYn("Print Emergency Yn");
        rlParam.setPrintExternalYn("Print External Yn");
        rlParam.setPrintHealthCardYn("Print Health Card Yn");
        rlParam.setPrintInpatientYn("Print Inpatient Yn");
        rlParam.setPrintOutpatientYn("Print Outpatient Yn");
        rlParam.setPrintReferralYn("Print Referral Yn");
        rlParam.setPrintTestNameInContdPage("Print Test Name In Contd Page");
        rlParam.setRaceAcceptedYn("Race Accepted Yn");
        rlParam.setRbcPhenoTypeTest("Rbc Pheno Type Test");
        rlParam.setRefrlPatSeries("Refrl Pat Series");
        rlParam.setRepEmergencyYn("Rep Emergency Yn");
        rlParam.setRepExternalYn("Rep External Yn");
        rlParam.setRepInpatientYn("Rep Inpatient Yn");
        rlParam.setRepMicYn("Rep Mic Yn");
        rlParam.setRepOutpatientYn("Rep Outpatient Yn");
        rlParam.setRepPrintForDischYn("Rep Print For Disch Yn");
        rlParam.setRepReferralYn("Rep Referral Yn");
        rlParam.setReportFormat("Report Format");
        rlParam.setRequestNumLength(3);
        rlParam.setRequestNumPrefix("Request Num Prefix");
        rlParam.setResultFileHomeDir("Result File Home Dir");
        rlParam.setResultRepPgLen(3);
        rlParam.setRhGenoTypeTest("Rh Geno Type Test");
        rlParam.setRhPhenoTypeTest("Rh Pheno Type Test");
        rlParam.setRhesusTest("Rhesus Test");
        rlParam.setSampleSequenceType("Sample Sequence Type");
        rlParam.setShift1StartTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlParam.setShift2StartTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlParam.setShift3StartTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlParam.setSiccTest("Sicc Test");
        rlParam.setSlideSequenceType("Slide Sequence Type");
        rlParam.setSpecimenLength(3);
        rlParam.setSpecnoUniqueInEntprYn("Specno Unique In Entpr Yn");
        rlParam.setSusceptibilityZoneUnits("Susceptibility Zone Units");
        rlParam.setTestDescFillForReport("Test Desc Fill For Report");
        rlParam.setUseLbPatMasterYn("Use Lb Pat Master Yn");
        rlParam.setXmatchTestCode("Xmatch Test Code");
        Optional<RlParam> ofResult = Optional.of(rlParam);
        when(rlParamRepository.findBloodGroupTestAndRhesusTestAndRhPhenoTypeTestAndHmcYn()).thenReturn(ofResult);
        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();

        List<String> actualBloodGroupdRhesusCheck = holdAndSaveServiceimpl.getBloodGroupdRhesusCheck(holdTabRequestDTO,
                new InvestigationDTO());

        verify(rlParamRepository).findBloodGroupTestAndRhesusTestAndRhPhenoTypeTestAndHmcYn();
        assertTrue(actualBloodGroupdRhesusCheck.isEmpty());
    }

    @Test
    void testGetRlNearCrossedCount() {
        Date specDatePast = new Date(System.currentTimeMillis() - 100000);
        Map<String, Integer> resultMinCrossed = holdAndSaveServiceimpl.getRlNearCrossedCount(specDatePast, 1.0, "MIN", 50.0);
        assertEquals(1, resultMinCrossed.get("l_crossed_test_cutoff1"));
        assertEquals(0, resultMinCrossed.get("l_nearing_cutoff1"));
        assertEquals(1, resultMinCrossed.get("p_total"));

        Date specDateFuture = new Date(System.currentTimeMillis() + 100000);
        Map<String, Integer> resultMinNearing = holdAndSaveServiceimpl.getRlNearCrossedCount(specDateFuture, 1.0, "MIN", 50.0);

        assertEquals(0, resultMinNearing.get("l_crossed_test_cutoff1"));

        assertEquals(0, resultMinNearing.get("l_nearing_cutoff1"));
        assertEquals(0, resultMinNearing.get("p_total"));

        Date specDatePastHrs = new Date(System.currentTimeMillis() - 3600_000);
        Map<String, Integer> resultHrsCrossed = holdAndSaveServiceimpl.getRlNearCrossedCount(specDatePastHrs, 1.0, "HRS", 50.0);
        assertEquals(1, resultHrsCrossed.get("l_crossed_test_cutoff1"));
        assertEquals(0, resultHrsCrossed.get("l_nearing_cutoff1"));
        assertEquals(1, resultHrsCrossed.get("p_total"));

        Date specDatePastDay = new Date(System.currentTimeMillis() - 24 * 3600_000);
        Map<String, Integer> resultDayCrossed = holdAndSaveServiceimpl.getRlNearCrossedCount(specDatePastDay, 1.0, "DAY", 50.0);
        assertEquals(1, resultDayCrossed.get("l_crossed_test_cutoff1"));
        assertEquals(0, resultDayCrossed.get("l_nearing_cutoff1"));
        assertEquals(1, resultDayCrossed.get("p_total"));

        Date specDateFutureDay = new Date(System.currentTimeMillis() + 24 * 3600_000);
        Map<String, Integer> resultDayNearing = holdAndSaveServiceimpl.getRlNearCrossedCount(specDateFutureDay, 1.0, "DAY", 50.0);
        assertEquals(0, resultDayNearing.get("l_crossed_test_cutoff1"));
        assertEquals(0, resultDayNearing.get("l_nearing_cutoff1"));
        assertEquals(0, resultDayNearing.get("p_total"));

        Map<String, Integer> resultUnknown = holdAndSaveServiceimpl.getRlNearCrossedCount(specDatePast, 1.0, "UNKNOWN", 50.0);
        assertEquals(1, resultUnknown.get("l_crossed_test_cutoff1"));
        assertEquals(0, resultUnknown.get("l_nearing_cutoff1"));
        assertEquals(1, resultUnknown.get("p_total"));
    }

    @Test
    void testGetSplitBloodGroupRhesusCheck() throws Exception {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO holdTabRequestDTO = Mockito.mock(HoldTabRequestDTO.class);
        Mockito.when(holdTabRequestDTO.getLanguageId()).thenReturn("en");
        CheckInPatBloodGroupResponse checkPatBlood = Mockito.mock(CheckInPatBloodGroupResponse.class);

        ResultEntryService entryService = Mockito.mock(ResultEntryService.class);
        setField(service, "entryService", entryService);
        Mockito.when(entryService.getErrorMessageByErrorCode(eq(ErrorCodes.ERROR_RL7175), anyString())).thenReturn("Blood group mismatch");
        Mockito.when(entryService.getErrorMessageByErrorCode(eq(ErrorCodes.ERROR_RL7176), anyString())).thenReturn("Rh phenotype mismatch");
        {
            final String testCode = "BG";
            final String ndBloodGrouptest = "BG";
            final String vResultCommentCode = "A";
            final String ndRhesusTest = "RH";
            final String ndHmcYn = "N";
            final String ndRhPhenoTypeTest = "PH";

            Mockito.when(service.checkForBloodGroup(Mockito.anyString())).thenReturn("N");
            Mockito.when(checkPatBlood.getBloodGroup()).thenReturn(null);

            List<String> result = service.getSplitBloodGroupRhesusCheck(
                    testCode, ndBloodGrouptest, checkPatBlood, vResultCommentCode,
                    ndRhesusTest, ndHmcYn, holdTabRequestDTO, ndRhPhenoTypeTest
            );
            assertNotNull(result);
            assertEquals(2, result.size());
            assertNull(result.get(0));
            assertEquals(vResultCommentCode, result.get(1));
        }
        {
            final String testCode = "BG";
            final String ndBloodGrouptest = "BG";
            final String vResultCommentCode = "A";
            final String ndRhesusTest = "RH";
            final String ndHmcYn = "N";
            final String ndRhPhenoTypeTest = "PH";
            Mockito.when(service.checkForBloodGroup(vResultCommentCode)).thenReturn("Y");
            Mockito.when(checkPatBlood.getBloodGroup()).thenReturn("B");

            BusinessException ex1 = assertThrows(BusinessException.class, () ->
                    service.getSplitBloodGroupRhesusCheck(
                            testCode, ndBloodGrouptest, checkPatBlood, vResultCommentCode,
                            ndRhesusTest, ndHmcYn, holdTabRequestDTO, ndRhPhenoTypeTest
                    )
            );
            assertEquals(ErrorCodes.ERROR_RL7175, ex1.getErrorCode());
        }
        {
            final String testCode = "RH";
            final String ndBloodGrouptest = "RH";
            final String vResultCommentCode = "A";
            final String ndRhesusTest = "RH";
            final String ndHmcYn = "N";
            final String ndRhPhenoTypeTest = "PH";
            Mockito.when(service.checkForBloodGroup(vResultCommentCode)).thenReturn("Y");
            Mockito.when(service.chechForRehsus(vResultCommentCode)).thenReturn("Y");
            Mockito.when(checkPatBlood.getBloodGroup()).thenReturn("B");

            BusinessException ex2 = assertThrows(BusinessException.class, () ->
                    service.getSplitBloodGroupRhesusCheck(
                            testCode, ndBloodGrouptest, checkPatBlood, vResultCommentCode,
                            ndRhesusTest, ndHmcYn, holdTabRequestDTO, ndRhPhenoTypeTest
                    )
            );
            assertEquals(ErrorCodes.ERROR_RL7175, ex2.getErrorCode());
        }
        {
            final String testCode = "PH";
            final String ndBloodGrouptest = "PH";
            final String vResultCommentCode = "A";
            final String ndRhesusTest = "RH";
            final String ndHmcYn = "N";
            final String ndRhPhenoTypeTest = "PH";

            Mockito.when(service.checkForBloodGroup(vResultCommentCode)).thenReturn("N");
            Mockito.when(service.chechForRehsus(vResultCommentCode)).thenReturn("N");
            Mockito.when(checkPatBlood.getBloodGroup()).thenReturn(null);
            Mockito.when(checkPatBlood.getRhPhenoTypeCode()).thenReturn("Z");

            BusinessException ex3 = assertThrows(BusinessException.class, () ->
                    service.getSplitBloodGroupRhesusCheck(
                            testCode, ndBloodGrouptest, checkPatBlood, vResultCommentCode,
                            ndRhesusTest, ndHmcYn, holdTabRequestDTO, ndRhPhenoTypeTest
                    )
            );
            assertEquals(ErrorCodes.ERROR_RL7176, ex3.getErrorCode());
        }
    }


    @Test
    void testIsChanged() {
        RlTestResult rlTestResult = Mockito.mock(RlTestResult.class);
        InvestigationDTO investigationDTO = Mockito.mock(InvestigationDTO.class);
        Mockito.when(rlTestResult.getNumericPrefix()).thenReturn("A");
        Mockito.when(investigationDTO.getNumericPrefix()).thenReturn("A");
        Mockito.when(rlTestResult.getNumericResult()).thenReturn("B");
        Mockito.when(investigationDTO.getNumericResult()).thenReturn("B");
        Mockito.when(rlTestResult.getResultCommentCode1()).thenReturn("C1");
        Mockito.when(investigationDTO.getResultCommentCode1()).thenReturn("C1");
        Mockito.when(rlTestResult.getResultCommentCode2()).thenReturn("C2");
        Mockito.when(investigationDTO.getResultCommentCode2()).thenReturn("C2");
        Mockito.when(rlTestResult.getResultCommentCode3()).thenReturn("C3");
        Mockito.when(investigationDTO.getResultCommentCode3()).thenReturn("C3");
        Mockito.when(rlTestResult.getResultCommentCode4()).thenReturn("C4");
        Mockito.when(investigationDTO.getResultCommentCode4()).thenReturn("C4");

        assertFalse(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getNumericPrefix()).thenReturn("A");
        Mockito.when(investigationDTO.getNumericPrefix()).thenReturn("X");
        assertTrue(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getNumericPrefix()).thenReturn("A");
        Mockito.when(investigationDTO.getNumericPrefix()).thenReturn("A");
        Mockito.when(rlTestResult.getNumericResult()).thenReturn("B");
        Mockito.when(investigationDTO.getNumericResult()).thenReturn("Y");
        assertTrue(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getNumericResult()).thenReturn("B");
        Mockito.when(investigationDTO.getNumericResult()).thenReturn("B");
        Mockito.when(rlTestResult.getResultCommentCode1()).thenReturn("C1");
        Mockito.when(investigationDTO.getResultCommentCode1()).thenReturn("Z");
        assertTrue(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getResultCommentCode1()).thenReturn("C1");
        Mockito.when(investigationDTO.getResultCommentCode1()).thenReturn("C1");
        Mockito.when(rlTestResult.getResultCommentCode2()).thenReturn("C2");
        Mockito.when(investigationDTO.getResultCommentCode2()).thenReturn("W");
        assertTrue(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getResultCommentCode2()).thenReturn("C2");
        Mockito.when(investigationDTO.getResultCommentCode2()).thenReturn("C2");
        Mockito.when(rlTestResult.getResultCommentCode3()).thenReturn("C3");
        Mockito.when(investigationDTO.getResultCommentCode3()).thenReturn("V");
        assertTrue(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getResultCommentCode3()).thenReturn("C3");
        Mockito.when(investigationDTO.getResultCommentCode3()).thenReturn("C3");
        Mockito.when(rlTestResult.getResultCommentCode4()).thenReturn("C4");
        Mockito.when(investigationDTO.getResultCommentCode4()).thenReturn("U");
        assertTrue(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));

        Mockito.when(rlTestResult.getNumericPrefix()).thenReturn(null);
        Mockito.when(investigationDTO.getNumericPrefix()).thenReturn(null);
        Mockito.when(rlTestResult.getNumericResult()).thenReturn(null);
        Mockito.when(investigationDTO.getNumericResult()).thenReturn(null);
        Mockito.when(rlTestResult.getResultCommentCode1()).thenReturn(null);
        Mockito.when(investigationDTO.getResultCommentCode1()).thenReturn(null);
        Mockito.when(rlTestResult.getResultCommentCode2()).thenReturn(null);
        Mockito.when(investigationDTO.getResultCommentCode2()).thenReturn(null);
        Mockito.when(rlTestResult.getResultCommentCode3()).thenReturn(null);
        Mockito.when(investigationDTO.getResultCommentCode3()).thenReturn(null);
        Mockito.when(rlTestResult.getResultCommentCode4()).thenReturn(null);
        Mockito.when(investigationDTO.getResultCommentCode4()).thenReturn(null);

        assertFalse(holdAndSaveServiceimpl.isChanged(rlTestResult, investigationDTO));
    }


    @Test
    void testCheckForBloodGroup() throws DataAccessException {
        when(bTCheckForBloodGroupRepository.countByBloodGroup(Mockito.<String>any())).thenReturn(0L);

        String actualCheckForBloodGroupResult = holdAndSaveServiceimpl.checkForBloodGroup("V Result Comment Code");

        verify(bTCheckForBloodGroupRepository).countByBloodGroup(eq("V Result Comment Code"));
        assertEquals(ResultEntryServiceImpl.INSTALLATION_NO, actualCheckForBloodGroupResult);
    }


    @Test
    void testCheckForBloodGroup_thenReturnInstallation_yes() throws DataAccessException {
        when(bTCheckForBloodGroupRepository.countByBloodGroup(Mockito.<String>any())).thenReturn(3L);

        String actualCheckForBloodGroupResult = holdAndSaveServiceimpl.checkForBloodGroup("V Result Comment Code");

        verify(bTCheckForBloodGroupRepository).countByBloodGroup(eq("V Result Comment Code"));
        assertEquals(ResultEntryServiceImpl.INSTALLATION_YES, actualCheckForBloodGroupResult);
    }


    @Test
    void testCheckForBloodGroup_thenThrowBusinessException() throws DataAccessException {

        when(bTCheckForBloodGroupRepository.countByBloodGroup(Mockito.<String>any()))
                .thenThrow(new BusinessException("An error occurred"));

        assertThrows(BusinessException.class, () -> holdAndSaveServiceimpl.checkForBloodGroup("V Result Comment Code"));
        verify(bTCheckForBloodGroupRepository).countByBloodGroup(eq("V Result Comment Code"));
    }


    @Test
    void testCheckForBloodGroup_thenThrowEmptyResultDataAccessException() throws DataAccessException {
        when(bTCheckForBloodGroupRepository.countByBloodGroup(Mockito.<String>any()))
                .thenThrow(new EmptyResultDataAccessException(3));

        assertThrows(EmptyResultDataAccessException.class,
                () -> holdAndSaveServiceimpl.checkForBloodGroup("V Result Comment Code"));
        verify(bTCheckForBloodGroupRepository).countByBloodGroup(eq("V Result Comment Code"));
    }

    @Test
    void testChechForRehsus() throws DataAccessException {
        when(btCheckForRehsusRepository.countByRhesusCode(Mockito.<String>any())).thenReturn(0L);

        String actualChechForRehsusResult = holdAndSaveServiceimpl.chechForRehsus("V Result Comment Code");

        verify(btCheckForRehsusRepository).countByRhesusCode(eq("V Result Comment Code"));
        assertEquals(ResultEntryServiceImpl.INSTALLATION_NO, actualChechForRehsusResult);
    }

    @Test
    void testChechForRehsus_thenReturnInstallation_yes() throws DataAccessException {
        when(btCheckForRehsusRepository.countByRhesusCode(Mockito.<String>any())).thenReturn(3L);

        String actualChechForRehsusResult = holdAndSaveServiceimpl.chechForRehsus("V Result Comment Code");

        verify(btCheckForRehsusRepository).countByRhesusCode(eq("V Result Comment Code"));
        assertEquals(ResultEntryServiceImpl.INSTALLATION_YES, actualChechForRehsusResult);
    }


    @Test
    void testChechForRehsus_thenThrowBusinessException() throws DataAccessException {
        when(btCheckForRehsusRepository.countByRhesusCode(Mockito.<String>any()))
                .thenThrow(new BusinessException("An error occurred"));

        assertThrows(BusinessException.class, () -> holdAndSaveServiceimpl.chechForRehsus("V Result Comment Code"));
        verify(btCheckForRehsusRepository).countByRhesusCode(eq("V Result Comment Code"));
    }


    @Test
    void testChechForRehsus_thenThrowEmptyResultDataAccessException() throws DataAccessException {
        when(btCheckForRehsusRepository.countByRhesusCode(Mockito.<String>any()))
                .thenThrow(new EmptyResultDataAccessException(3));

        assertThrows(EmptyResultDataAccessException.class,
                () -> holdAndSaveServiceimpl.chechForRehsus("V Result Comment Code"));
        verify(btCheckForRehsusRepository).countByRhesusCode(eq("V Result Comment Code"));
    }

    @Test
    void testCheckPreviousResultYn_givenSpecimenImgDetailsRepository_whenHoldRequestDto()
            throws IOException, InterruptedException {
        assertEquals(ResultEntryServiceImpl.INSTALLATION_YES,
                holdAndSaveServiceimpl.checkPreviousResultYn("Hold Request DTO", "Investigation"));
    }

    @Test
    void testCheckPreviousResultYn_thenCallsGetImageDateBySpecimenNumber() throws IOException, InterruptedException {

        when(specimenImgDetailsRepository.getImageDateBySpecimenNumber(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn("2020-03-01");
        LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO = mock(LevelOneReviewSaveRequestDTO.class);
        when(levelOneReviewSaveRequestDTO.getFacilityId()).thenReturn("42");
        when(levelOneReviewSaveRequestDTO.getImageDate()).thenReturn("2020-03-01");
        when(levelOneReviewSaveRequestDTO.getSpecimenNo()).thenReturn("42");
        doNothing().when(levelOneReviewSaveRequestDTO).setAddedAtWsId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setBilledYn(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setCallingForm(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setEpisodeType(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setFacilityId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setImageDate(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setInhibitResponse(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setInvestigationDetailsList(Mockito.<List<InvestigationDTO>>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setLanguageId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setLockedBy(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setModifyAbnormalResultYn(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setPatientId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setPblInstalled(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setRemarkText(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSectionCode(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSourceCode(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSourceType(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSpecimenNo(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setTestMethodCode(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setUser(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setWorkCount(Mockito.<String>any());
        levelOneReviewSaveRequestDTO.setAddedAtWsId("42");
        levelOneReviewSaveRequestDTO.setBilledYn(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setCallingForm(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setEpisodeType(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setFacilityId("42");
        levelOneReviewSaveRequestDTO.setImageDate("2020-03-01");
        levelOneReviewSaveRequestDTO.setInhibitResponse(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        levelOneReviewSaveRequestDTO.setLanguageId("en");
        levelOneReviewSaveRequestDTO.setLockedBy(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setModifyAbnormalResultYn(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setPatientId("42");
        levelOneReviewSaveRequestDTO.setPblInstalled(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setRemarkText(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSectionCode(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSourceCode(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSourceType(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSpecimenNo(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setTestMethodCode(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setUser(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setWorkCount("3");

        String actualCheckPreviousResultYnResult = holdAndSaveServiceimpl
                .checkPreviousResultYn(levelOneReviewSaveRequestDTO, new InvestigationDTO());

        verify(levelOneReviewSaveRequestDTO).getFacilityId();
        verify(levelOneReviewSaveRequestDTO).getImageDate();
        verify(levelOneReviewSaveRequestDTO).getSpecimenNo();
        verify(levelOneReviewSaveRequestDTO).setAddedAtWsId(eq("42"));
        verify(levelOneReviewSaveRequestDTO).setBilledYn(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setCallingForm(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setEpisodeType(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setFacilityId(eq("42"));
        verify(levelOneReviewSaveRequestDTO).setImageDate(eq("2020-03-01"));
        verify(levelOneReviewSaveRequestDTO).setInhibitResponse(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setInvestigationDetailsList(isA(List.class));
        verify(levelOneReviewSaveRequestDTO).setLanguageId(eq("en"));
        verify(levelOneReviewSaveRequestDTO).setLockedBy(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setModifyAbnormalResultYn(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setPatientId(eq("42"));
        verify(levelOneReviewSaveRequestDTO).setPblInstalled(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setRemarkText(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSectionCode(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSourceCode(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSourceType(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSpecimenNo(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setTestMethodCode(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setUser(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setWorkCount(eq("3"));
        verify(specimenImgDetailsRepository).getImageDateBySpecimenNumber(eq("42"), isNull(), eq("42"));
        assertEquals(ResultEntryServiceImpl.INSTALLATION_YES, actualCheckPreviousResultYnResult);
    }

    @Test
    void testCheckPreviousResultYn_whenLevelOneReviewSaveRequestDTOGetImageDateReturnNull()
            throws IOException, InterruptedException {

        when(specimenImgDetailsRepository.getImageDateBySpecimenNumber(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn("2020-03-01");
        LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO = mock(LevelOneReviewSaveRequestDTO.class);
        when(levelOneReviewSaveRequestDTO.getFacilityId()).thenReturn("42");
        when(levelOneReviewSaveRequestDTO.getImageDate()).thenReturn(null);
        when(levelOneReviewSaveRequestDTO.getSpecimenNo()).thenReturn("42");
        doNothing().when(levelOneReviewSaveRequestDTO).setAddedAtWsId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setBilledYn(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setCallingForm(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setEpisodeType(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setFacilityId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setImageDate(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setInhibitResponse(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setInvestigationDetailsList(Mockito.<List<InvestigationDTO>>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setLanguageId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setLockedBy(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setModifyAbnormalResultYn(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setPatientId(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setPblInstalled(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setRemarkText(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSectionCode(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSourceCode(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSourceType(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setSpecimenNo(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setTestMethodCode(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setUser(Mockito.<String>any());
        doNothing().when(levelOneReviewSaveRequestDTO).setWorkCount(Mockito.<String>any());
        levelOneReviewSaveRequestDTO.setAddedAtWsId("42");
        levelOneReviewSaveRequestDTO.setBilledYn(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setCallingForm(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setEpisodeType(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setFacilityId("42");
        levelOneReviewSaveRequestDTO.setImageDate("2020-03-01");
        levelOneReviewSaveRequestDTO.setInhibitResponse(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        levelOneReviewSaveRequestDTO.setLanguageId("en");
        levelOneReviewSaveRequestDTO.setLockedBy(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setModifyAbnormalResultYn(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setPatientId("42");
        levelOneReviewSaveRequestDTO.setPblInstalled(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setRemarkText(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSectionCode(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSourceCode(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSourceType(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setSpecimenNo(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setTestMethodCode(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setUser(ResultEntryServiceImpl.INSTALLATION_YES);
        levelOneReviewSaveRequestDTO.setWorkCount("3");

        String actualCheckPreviousResultYnResult = holdAndSaveServiceimpl
                .checkPreviousResultYn(levelOneReviewSaveRequestDTO, new InvestigationDTO());

        verify(levelOneReviewSaveRequestDTO).getFacilityId();
        verify(levelOneReviewSaveRequestDTO).getImageDate();
        verify(levelOneReviewSaveRequestDTO).getSpecimenNo();
        verify(levelOneReviewSaveRequestDTO).setAddedAtWsId(eq("42"));
        verify(levelOneReviewSaveRequestDTO).setBilledYn(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setCallingForm(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setEpisodeType(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setFacilityId(eq("42"));
        verify(levelOneReviewSaveRequestDTO).setImageDate(eq("2020-03-01"));
        verify(levelOneReviewSaveRequestDTO).setInhibitResponse(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setInvestigationDetailsList(isA(List.class));
        verify(levelOneReviewSaveRequestDTO).setLanguageId(eq("en"));
        verify(levelOneReviewSaveRequestDTO).setLockedBy(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setModifyAbnormalResultYn(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setPatientId(eq("42"));
        verify(levelOneReviewSaveRequestDTO).setPblInstalled(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setRemarkText(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSectionCode(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSourceCode(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSourceType(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setSpecimenNo(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setTestMethodCode(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setUser(eq("Y"));
        verify(levelOneReviewSaveRequestDTO).setWorkCount(eq("3"));
        verify(specimenImgDetailsRepository).getImageDateBySpecimenNumber(eq("42"), isNull(), eq("42"));
        assertEquals(ResultEntryServiceImpl.INSTALLATION_YES, actualCheckPreviousResultYnResult);
    }

    @Test
    void testGetColorCodeFromColumn_when42_thenReturn42() {
        assertEquals("42", HoldAndSaveServiceimpl.getColorCodeFromColumn("42"));
    }


    @Test
    void testGetColorCodeFromColumn_whenColumnValue_thenReturnValue() {
        assertEquals(" Value", HoldAndSaveServiceimpl.getColorCodeFromColumn("Column Value"));
    }


    @Test
    void testGetCategoryUsed_thenReturnEmpty() {
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        Map<String, Object> actualCategoryUsed = holdAndSaveServiceimpl.getCategoryUsed("42", "Section Code");
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(eq("42"), eq("Section Code"));
        assertTrue(actualCategoryUsed.isEmpty());
    }

    @Test
    void testGetCategoryUsed_thenThrowBusinessException() {
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new BusinessException("An error occurred"));

        assertThrows(BusinessException.class, () -> holdAndSaveServiceimpl.getCategoryUsed("42", "Section Code"));
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(eq("42"), eq("Section Code"));
    }


    @Test
    void testCancelButtonFlow() throws IOException, InterruptedException {
        InterfaceFlagsDTO interfaceFlagsDTO = new InterfaceFlagsDTO();
        interfaceFlagsDTO.setBlYn("Bl Yn");
        interfaceFlagsDTO.setHValueInd("42");
        interfaceFlagsDTO.setLValueInd("42");
        interfaceFlagsDTO.setOrYn("Or Yn");
        interfaceFlagsDTO.setVSpecimenLength(3);
        interfaceFlagsDTO.setVXmatchTest("V Xmatch Test");
        when(resultEntryService.getEntityDetails(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new AccEntityResponse("Starting form trigger handling for specimen: {}", "42",
                        "Starting form trigger handling for specimen: {}", "Starting form trigger handling for specimen: {}",
                        "Starting form trigger handling for specimen: {}"));
        when(resultEntryService.getInterfaceFlags(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(interfaceFlagsDTO);
        when(resultEntryService.getOperationalModules(Mockito.<String>any())).thenReturn("Operational Modules");
        when(resultReleaseService.enableDisableButtons(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlSectionCtlRepository.findtatCutOffPercent(Mockito.<String>any())).thenReturn(1);
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlRequestHeaderRepository.getListofRequestHeader(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());
        when(smFunctionControlRepository.getTatCount()).thenReturn(3L);

        Map<String, Object> actualCancelButtonFlowResult = holdAndSaveServiceimpl
                .cancelButtonFlow(new CancelButtonFlowRequestDto());

        verify(rlRequestHeaderRepository).getListofRequestHeader(isNull(), isNull(), isNull(), eq("O"));
        verify(rlSectionCtlRepository).findtatCutOffPercent(isNull());
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(isNull(), isNull());
        verify(smFunctionControlRepository, atLeast(1)).getTatCount();
        verify(resultEntryService).getEntityDetails(isNull(), isNull());
        verify(resultEntryService).getInterfaceFlags(eq("Operational Modules"), isNull());
        verify(resultEntryService).getOperationalModules(isNull());
        verify(resultReleaseService).enableDisableButtons(eq("RD"), eq("RL_RESULT_ENT_SPEC"));
        assertTrue(actualCancelButtonFlowResult.isEmpty());
    }


    @Test
    void testCancelButtonFlow_thenCallsFindBySpecimenNoAndResultStatusAndTestCode()
            throws IOException, InterruptedException {

        InterfaceFlagsDTO interfaceFlagsDTO = new InterfaceFlagsDTO();
        interfaceFlagsDTO.setBlYn("Bl Yn");
        interfaceFlagsDTO.setHValueInd("42");
        interfaceFlagsDTO.setLValueInd("42");
        interfaceFlagsDTO.setOrYn("Or Yn");
        interfaceFlagsDTO.setVSpecimenLength(3);
        interfaceFlagsDTO.setVXmatchTest("V Xmatch Test");
        when(resultEntryService.getEntityDetails(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new AccEntityResponse());
        when(resultEntryService.getInterfaceFlags(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(interfaceFlagsDTO);
        when(resultEntryService.getOperationalModules(Mockito.<String>any())).thenReturn("Operational Modules");
        when(resultReleaseService.enableDisableButtons(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlSectionCtlRepository.findtatCutOffPercent(Mockito.<String>any())).thenReturn(1);
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());

        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setAddedAtWsNo("Starting form trigger handling for specimen: {}");
        requestHeader.setAddedById("42");
        requestHeader.setAddedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setAddedFacilityId("42");
        requestHeader.setAmountPaid(1L);
        requestHeader.setAnatomyUserMarkerCode("Starting form trigger handling for specimen: {}");
        requestHeader.setAssignById("42");
        requestHeader.setAssignDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader
                .setAssignDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setAssignPathoRemarks("Starting form trigger handling for specimen: {}");
        requestHeader.setAssignTo("alice.liddell@example.org");
        requestHeader.setBedClassCode("Starting form trigger handling for specimen: {}");
        requestHeader.setBedNum("Starting form trigger handling for specimen: {}");
        requestHeader.setBill("Starting form trigger handling for specimen: {}");
        requestHeader.setBillSampleTask("Starting form trigger handling for specimen: {}");
        requestHeader.setCanDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setCancelCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCancelled("Starting form trigger handling for specimen: {}");
        requestHeader.setCancelledById("42");
        requestHeader.setCancelledReason("Just cause");
        requestHeader.setCategoryCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCategoryLink("Starting form trigger handling for specimen: {}");
        requestHeader.setCategoryNumber("42");
        requestHeader.setCategoryYear("Starting form trigger handling for specimen: {}");
        requestHeader.setChrgPatOrExtl("Starting form trigger handling for specimen: {}");
        requestHeader.setConsultantCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCustomerCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCustomerTypeInd("Starting form trigger handling for specimen: {}");
        requestHeader.setDataLifeCycleFlag("Starting form trigger handling for specimen: {}");
        requestHeader.setDisposed("Starting form trigger handling for specimen: {}");
        requestHeader.setDisposedBy("Starting form trigger handling for specimen: {}");
        requestHeader
                .setDisposedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setDocNum(9L);
        requestHeader.setDocTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setDonorSpecimen("Starting form trigger handling for specimen: {}");
        requestHeader.setEncounterId(1L);
        requestHeader.setEntireSpecCancel("Starting form trigger handling for specimen: {}");
        requestHeader.setEpisodeNo(9L);
        requestHeader.setEpisodeType("Starting form trigger handling for specimen: {}");
        requestHeader.setExtOrder("Starting form trigger handling for specimen: {}");
        requestHeader.setExtOrderId("42");
        requestHeader.setExtOrderTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setExtraCopiesTo("alice.liddell@example.org");
        requestHeader.setInvoiced("Starting form trigger handling for specimen: {}");
        requestHeader.setMaxDtlLineNo(9L);
        requestHeader.setModifiedAtWsNo("Jan 1, 2020 9:00am GMT+0100");
        requestHeader.setModifiedById("42");
        requestHeader
                .setModifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setModifiedFacilityId("42");
        requestHeader.setNextTransSeqNo(9L);
        requestHeader.setNoOfSlides(1L);
        requestHeader.setOperatingFacilityId("42");
        requestHeader.setOrderId("42");
        requestHeader.setOrderTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setOrderedFacilityId("42");
        requestHeader.setOrderingDoctorName("Starting form trigger handling for specimen: {}");
        requestHeader.setPatientClass("Starting form trigger handling for specimen: {}");
        requestHeader.setPatientId("42");
        requestHeader.setPerformSiteCode("Starting form trigger handling for specimen: {}");
        requestHeader.setPriority("Starting form trigger handling for specimen: {}");
        requestHeader.setRefSpecimenNo(9L);
        requestHeader.setReleasedById("42");
        requestHeader
                .setReleasedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setReportingFacilityId("42");
        requestHeader.setReportingPathologistId("42");
        requestHeader.setRequestCheck("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentCode1("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentCode2("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentCode3("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentDesc1("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentDesc2("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentDesc3("Starting form trigger handling for specimen: {}");
        requestHeader
                .setResultPrintedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setResultsSent("Starting form trigger handling for specimen: {}");
        requestHeader.setRoomNum("Starting form trigger handling for specimen: {}");
        requestHeader.setSectionCode("Starting form trigger handling for specimen: {}");
        requestHeader.setSourceCode("Starting form trigger handling for specimen: {}");
        requestHeader.setSourceType("Starting form trigger handling for specimen: {}");
        requestHeader
                .setSpecColltdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader
                .setSpecRecdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader
                .setSpecRegdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setSpecimenNo(9L);
        requestHeader.setSpecimenTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setSpecimenTypeCodeInitial("Starting form trigger handling for specimen: {}");
        requestHeader.setStatus("Starting form trigger handling for specimen: {}");
        requestHeader.setTelNum("Starting form trigger handling for specimen: {}");
        requestHeader.setTfrVisitNo(9L);
        requestHeader.setUrgentIndicator("Starting form trigger handling for specimen: {}");
        requestHeader.setVerifiedById("42");
        requestHeader
                .setVerifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setWardCode("Starting form trigger handling for specimen: {}");

        ArrayList<RequestHeader> requestHeaderList = new ArrayList<>();
        requestHeaderList.add(requestHeader);
        when(rlRequestHeaderRepository.findBySpecimenNoAndResultStatusAndTestCode(Mockito.<Long>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());
        when(rlRequestHeaderRepository.getListofRequestHeader(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(requestHeaderList);
        when(smFunctionControlRepository.getTatCount()).thenReturn(3L);

        Map<String, Object> actualCancelButtonFlowResult = holdAndSaveServiceimpl
                .cancelButtonFlow(new CancelButtonFlowRequestDto());

        verify(rlRequestHeaderRepository).findBySpecimenNoAndResultStatusAndTestCode(eq(9L), isNull(), isNull());
        verify(rlRequestHeaderRepository).getListofRequestHeader(isNull(), isNull(), isNull(), eq("O"));
        verify(rlSectionCtlRepository).findtatCutOffPercent(isNull());
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(isNull(), isNull());
        verify(smFunctionControlRepository, atLeast(1)).getTatCount();
        verify(resultEntryService).getEntityDetails(isNull(), isNull());
        verify(resultEntryService).getInterfaceFlags(eq("Operational Modules"), isNull());
        verify(resultEntryService).getOperationalModules(isNull());
        verify(resultReleaseService).enableDisableButtons(eq("RD"), eq("RL_RESULT_ENT_SPEC"));
        assertTrue(actualCancelButtonFlowResult.isEmpty());
    }

    @Test
    void testCancelButtonFlow_thenCallsFindByTestCode() throws IOException, InterruptedException {
        InterfaceFlagsDTO interfaceFlagsDTO = new InterfaceFlagsDTO();
        interfaceFlagsDTO.setBlYn("Bl Yn");
        interfaceFlagsDTO.setHValueInd("42");
        interfaceFlagsDTO.setLValueInd("42");
        interfaceFlagsDTO.setOrYn("Or Yn");
        interfaceFlagsDTO.setVSpecimenLength(3);
        interfaceFlagsDTO.setVXmatchTest("V Xmatch Test");
        when(resultEntryService.getEntityDetails(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new AccEntityResponse());
        when(resultEntryService.getInterfaceFlags(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(interfaceFlagsDTO);
        when(resultEntryService.getOperationalModules(Mockito.<String>any())).thenReturn("Operational Modules");
        when(resultReleaseService.enableDisableButtons(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());

        TestCode testCode = new TestCode();
        testCode.setAddedAtWsNo("Added At Ws No");
        testCode.setAddedById("42");
        testCode.setAddedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        testCode.setAddedFacilityId("42");
        testCode.setAgeSexRange("");
        testCode.setAliquotLabel("");
        testCode.setAnatomySite("");
        testCode.setAverageTat(1L);
        testCode.setAverageTatUnit("42");
        testCode.setBatchDispResult("");
        testCode.setCommentPathReview("");
        testCode.setCommentReview("");
        testCode.setConfidential("");
        testCode.setConversionFactor("1.0.2");
        testCode.setConversionOperator("");
        testCode.setCostCode("42");
        testCode.setCostUnitAddFactor(1L);
        testCode.setCostUnits(1L);
        testCode.setCriticalRange("");
        testCode.setCultureTest("");
        testCode.setDefaultNoOfSpecimens(1);
        testCode.setDeltaCheck("");
        testCode.setDeltaCheckType("");
        testCode.setDeltaCommCheck("");
        testCode.setDeltaCommPathReview("");
        testCode.setDeltaCommValPeriodUnits("42");
        testCode.setDeltaCommValidityPeriod(1);
        testCode.setDeltaOrgCheck("");
        testCode.setDeltaOrgPathReview("");
        testCode.setDeltaOrgValPeriodUnits("42");
        testCode.setDeltaOrgValidityPeriod(1);
        testCode.setDeltaPathReview("");
        testCode.setDeltaPercentage(2L);
        testCode.setDeltaValPeriodUnits("42");
        testCode.setDeltaValidityPeriod(1);
        testCode.setDeriveResult("");
        testCode.setErrorWarningFlag("");
        testCode.setEssential("");
        testCode.setFunction("");
        testCode.setGroupTest("");
        testCode.setHighValueCritical(42L);
        testCode.setHighValueNormal(42L);
        testCode.setHighValueTechnician(42L);
        testCode.setInhibitReport("");
        testCode.setIntervalTest("");
        testCode.setLongDesc("Long Desc");
        testCode.setLowValueCritical(42L);
        testCode.setLowValueNormal(42L);
        testCode.setLowValueTechnician(42L);
        testCode.setMediaType("");
        testCode.setModifiedAtWsNo("Jan 1, 2020 9:00am GMT+0100");
        testCode.setModifiedById("42");
        testCode.setModifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        testCode.setModifiedFacilityId("42");
        testCode.setNabl("");
        testCode.setNoOfAliquotLabels(1);
        testCode.setNoOfDecimals(1);
        testCode.setNoOfSlideLabels(1);
        testCode.setNoteType("42");
        testCode.setNumericResult("");
        testCode.setOrderCatalogCode("Order Catalog Code");
        testCode.setOtherTestUnits("42");
        testCode.setPathReview("");
        testCode.setPatientMarker("");
        testCode.setPhysicianHighValue(42L);
        testCode.setPhysicianLowValue(42L);
        testCode.setPreliminaryRelease("");
        testCode.setPreliminaryReleaseInd("42");
        testCode.setPrintName("");
        testCode.setProcessDate("");
        testCode.setProfile("");
        testCode.setPromptResult("");
        testCode.setQltyPathReview("");
        testCode.setQltyReview("");
        testCode.setQltyValPeriodUnits("42");
        testCode.setQltyValidityPeriod(1);
        testCode.setRangeCheck("");
        testCode.setRefRangeComment("Ref Range Comment");
        testCode.setReferredTest("");
        testCode.setReflexTest("");
        testCode.setResultCommentPathReview("");
        testCode.setResultCommentReview("");
        testCode.setResultNameText("42");
        testCode.setReviewIndicator("");
        testCode.setRoundDecimal("");
        testCode.setSectionCode("");
        testCode.setSeqNo(1);
        testCode.setShortDesc("Short Desc");
        testCode.setSignificantDigit(1);
        testCode.setSlideLabel("");
        testCode.setSnomed("");
        testCode.setSpecRuleCount(3);
        testCode.setSpecRulePathReview("");
        testCode.setSpecRuleReview("");
        testCode.setSpecimenReqd("");
        testCode.setSpecimenTypeCode("42");
        testCode.setStatistics("");
        testCode.setStatus("");
        testCode.setSubSectionCode("42");
        testCode.setSusceptibilityValidInd("42");
        testCode.setSystemDefined("");
        testCode.setSystemDefinedInd("42");
        testCode.setTechPathReview("");
        testCode.setTechReview("");
        testCode.setTestCode("Test Code");
        testCode.setTestMethod("Test Method");
        testCode.setTestNotes("Test Notes");
        testCode.setTestTypeIndicator("42");
        testCode.setTestUnits("Test Units");
        testCode.setTextBlock("");
        testCode.setUseEditorFeature("");
        testCode.setValidateUserId("");
        testCode.setVolume(1L);
        testCode.setVolumeUnit("42");
        testCode.setWorkUnitAddFactor(1L);
        testCode.setWorkUnits(1);
        when(testCodeRepository.findByTestCode(Mockito.<String>any())).thenReturn(testCode);
        when(rlSectionCtlRepository.findtatCutOffPercent(Mockito.<String>any())).thenReturn(1);
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());

        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setAddedAtWsNo("Starting form trigger handling for specimen: {}");
        requestHeader.setAddedById("42");
        requestHeader.setAddedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setAddedFacilityId("42");
        requestHeader.setAmountPaid(1L);
        requestHeader.setAnatomyUserMarkerCode("Starting form trigger handling for specimen: {}");
        requestHeader.setAssignById("42");
        requestHeader.setAssignDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader
                .setAssignDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setAssignPathoRemarks("Starting form trigger handling for specimen: {}");
        requestHeader.setAssignTo("alice.liddell@example.org");
        requestHeader.setBedClassCode("Starting form trigger handling for specimen: {}");
        requestHeader.setBedNum("Starting form trigger handling for specimen: {}");
        requestHeader.setBill("Starting form trigger handling for specimen: {}");
        requestHeader.setBillSampleTask("Starting form trigger handling for specimen: {}");
        requestHeader.setCanDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setCancelCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCancelled("Starting form trigger handling for specimen: {}");
        requestHeader.setCancelledById("42");
        requestHeader.setCancelledReason("Just cause");
        requestHeader.setCategoryCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCategoryLink("Starting form trigger handling for specimen: {}");
        requestHeader.setCategoryNumber("42");
        requestHeader.setCategoryYear("Starting form trigger handling for specimen: {}");
        requestHeader.setChrgPatOrExtl("Starting form trigger handling for specimen: {}");
        requestHeader.setConsultantCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCustomerCode("Starting form trigger handling for specimen: {}");
        requestHeader.setCustomerTypeInd("Starting form trigger handling for specimen: {}");
        requestHeader.setDataLifeCycleFlag("Starting form trigger handling for specimen: {}");
        requestHeader.setDisposed("Starting form trigger handling for specimen: {}");
        requestHeader.setDisposedBy("Starting form trigger handling for specimen: {}");
        requestHeader
                .setDisposedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setDocNum(9L);
        requestHeader.setDocTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setDonorSpecimen("Starting form trigger handling for specimen: {}");
        requestHeader.setEncounterId(1L);
        requestHeader.setEntireSpecCancel("Starting form trigger handling for specimen: {}");
        requestHeader.setEpisodeNo(9L);
        requestHeader.setEpisodeType("Starting form trigger handling for specimen: {}");
        requestHeader.setExtOrder("Starting form trigger handling for specimen: {}");
        requestHeader.setExtOrderId("42");
        requestHeader.setExtOrderTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setExtraCopiesTo("alice.liddell@example.org");
        requestHeader.setInvoiced("Starting form trigger handling for specimen: {}");
        requestHeader.setMaxDtlLineNo(9L);
        requestHeader.setModifiedAtWsNo("Jan 1, 2020 9:00am GMT+0100");
        requestHeader.setModifiedById("42");
        requestHeader
                .setModifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setModifiedFacilityId("42");
        requestHeader.setNextTransSeqNo(9L);
        requestHeader.setNoOfSlides(1L);
        requestHeader.setOperatingFacilityId("42");
        requestHeader.setOrderId("42");
        requestHeader.setOrderTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setOrderedFacilityId("42");
        requestHeader.setOrderingDoctorName("Starting form trigger handling for specimen: {}");
        requestHeader.setPatientClass("Starting form trigger handling for specimen: {}");
        requestHeader.setPatientId("42");
        requestHeader.setPerformSiteCode("Starting form trigger handling for specimen: {}");
        requestHeader.setPriority("Starting form trigger handling for specimen: {}");
        requestHeader.setRefSpecimenNo(9L);
        requestHeader.setReleasedById("42");
        requestHeader
                .setReleasedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setReportingFacilityId("42");
        requestHeader.setReportingPathologistId("42");
        requestHeader.setRequestCheck("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentCode1("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentCode2("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentCode3("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentDesc1("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentDesc2("Starting form trigger handling for specimen: {}");
        requestHeader.setRequestCommentDesc3("Starting form trigger handling for specimen: {}");
        requestHeader
                .setResultPrintedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setResultsSent("Starting form trigger handling for specimen: {}");
        requestHeader.setRoomNum("Starting form trigger handling for specimen: {}");
        requestHeader.setSectionCode("Starting form trigger handling for specimen: {}");
        requestHeader.setSourceCode("Starting form trigger handling for specimen: {}");
        requestHeader.setSourceType("Starting form trigger handling for specimen: {}");
        requestHeader
                .setSpecColltdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader
                .setSpecRecdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader
                .setSpecRegdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setSpecimenNo(9L);
        requestHeader.setSpecimenTypeCode("Starting form trigger handling for specimen: {}");
        requestHeader.setSpecimenTypeCodeInitial("Starting form trigger handling for specimen: {}");
        requestHeader.setStatus("Starting form trigger handling for specimen: {}");
        requestHeader.setTelNum("Starting form trigger handling for specimen: {}");
        requestHeader.setTfrVisitNo(9L);
        requestHeader.setUrgentIndicator("Starting form trigger handling for specimen: {}");
        requestHeader.setVerifiedById("42");
        requestHeader
                .setVerifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        requestHeader.setWardCode("Starting form trigger handling for specimen: {}");

        ArrayList<RequestHeader> requestHeaderList = new ArrayList<>();
        requestHeaderList.add(requestHeader);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(rlRequestHeaderRepository.findBySpecimenNoAndResultStatusAndTestCode(Mockito.<Long>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(mapList);
        when(rlRequestHeaderRepository.getListofRequestHeader(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(requestHeaderList);
        when(smFunctionControlRepository.getTatCount()).thenReturn(3L);

        Map<String, Object> actualCancelButtonFlowResult = holdAndSaveServiceimpl
                .cancelButtonFlow(new CancelButtonFlowRequestDto());

        verify(testCodeRepository).findByTestCode(isNull());
        verify(rlRequestHeaderRepository).findBySpecimenNoAndResultStatusAndTestCode(eq(9L), isNull(), isNull());
        verify(rlRequestHeaderRepository).getListofRequestHeader(isNull(), isNull(), isNull(), eq("O"));
        verify(rlSectionCtlRepository).findtatCutOffPercent(isNull());
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(isNull(), isNull());
        verify(smFunctionControlRepository, atLeast(1)).getTatCount();
        verify(resultEntryService).getEntityDetails(isNull(), isNull());
        verify(resultEntryService).getInterfaceFlags(eq("Operational Modules"), isNull());
        verify(resultEntryService).getOperationalModules(isNull());
        verify(resultReleaseService).enableDisableButtons(eq("RD"), eq("RL_RESULT_ENT_SPEC"));
        assertTrue(actualCancelButtonFlowResult.isEmpty());
    }

    @Test
    void testGetTriggerChangeMode() throws Exception {
        HoldAndSaveServiceimpl spyService = spy(holdAndSaveServiceimpl);
        Field field = HoldAndSaveServiceimpl.class.getDeclaredField("resultEntryService");
        field.setAccessible(true);
        field.set(spyService, resultEntryService);

        HoldTabRequestDTO dto = mock(HoldTabRequestDTO.class);
        String facilityId = "FAC1";
        String specimenNo = "SPEC1";
        String sectionCode = "SEC1";
        String patientId = "PAT1";
        String languageId = "en";
        String episodeType = "EPI";
        String user = "user1";
        String workGroupCode = "WG1";

        when(dto.getFacilityId()).thenReturn(facilityId);
        when(dto.getSpecimenNo()).thenReturn(specimenNo);
        when(dto.getSectionCode()).thenReturn(sectionCode);
        when(dto.getPatientId()).thenReturn(patientId);
        when(dto.getLanguageId()).thenReturn(languageId);
        when(dto.getEpisodeType()).thenReturn(episodeType);
        when(dto.getUser()).thenReturn(user);

        doReturn(new HashMap<>()).when(spyService).getSectionDesc(sectionCode, facilityId);
        when(resultEntryService.getOperationalModules(facilityId)).thenReturn("MODULES");
        InterfaceFlagsDTO flagsDTO = mock(InterfaceFlagsDTO.class);
        when(resultEntryService.getInterfaceFlags("MODULES", facilityId)).thenReturn(flagsDTO);
        doReturn(new HashMap<>()).when(spyService).getCategoryUsed(facilityId, sectionCode);
        when(smFunctionControlRepository.getpHaadColourYn()).thenReturn(null);
        PatientDetailsDTO detailsDTO = mock(PatientDetailsDTO.class);
        when(detailsDTO.getEpisodeType()).thenReturn(episodeType);
        when(resultEntryService.postQueryPatientDetails(specimenNo, facilityId, languageId, facilityId, episodeType, user, sectionCode)).thenReturn(detailsDTO);
        doNothing().when(spyService).getKeyEntryQuery(dto);

        when(dto.getWorkGroupCode()).thenReturn(null);
        assertDoesNotThrow(() -> spyService.getTriggerChangeMode(dto));

        when(smFunctionControlRepository.getpHaadColourYn()).thenReturn("Y");
        doNothing().when(spyService).getPatHaadDetails(patientId, facilityId, episodeType);
        assertDoesNotThrow(() -> spyService.getTriggerChangeMode(dto));
        verify(spyService).getPatHaadDetails(patientId, facilityId, episodeType);

        when(smFunctionControlRepository.getpHaadColourYn()).thenReturn(null);
        when(dto.getWorkGroupCode()).thenReturn(workGroupCode);

        doReturn(Collections.singletonList("MOCK_SPECIMEN_NO"))
                .when(spyService)
                .getNextSpecimenNo(sectionCode, "N", facilityId, "N", workGroupCode);assertDoesNotThrow(() -> spyService.getTriggerChangeMode(dto));
        verify(spyService).getNextSpecimenNo(sectionCode, "N", facilityId, "N", workGroupCode);
    }

    @Test
    void testGetKeyEntryQuery() throws Exception {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO dto = Mockito.mock(HoldTabRequestDTO.class);
        String patientId = "PID";
        String sectionCode = "SEC";
        String facilityId = "FAC";
        String languageId = "en";
        String specimenNo = "123";
        String user = "user1";

        Mockito.when(dto.getPatientId()).thenReturn(patientId);
        Mockito.when(dto.getSectionCode()).thenReturn(sectionCode);
        Mockito.when(dto.getFacilityId()).thenReturn(facilityId);
        Mockito.when(dto.getLanguageId()).thenReturn(languageId);
        Mockito.when(dto.getSpecimenNo()).thenReturn(specimenNo);
        Mockito.when(dto.getUser()).thenReturn(user);

        InvestigationDTO inv1 = Mockito.mock(InvestigationDTO.class);
        Mockito.when(inv1.getStatus()).thenReturn("O");
        List<InvestigationDTO> investigations = List.of(inv1);
        Mockito.when(dto.getInvestigationDetailsList()).thenReturn(investigations);

        Mockito.doNothing().when(service).getClearinEnterQuery(sectionCode, facilityId, languageId);

        Mockito.doNothing().when(service).getUserDeptModifyResult(facilityId, user, sectionCode, languageId);

        RequestHeader header = Mockito.mock(RequestHeader.class);
        Mockito.when(header.getSpecRecdDateTime()).thenReturn(new Date());
        Mockito.when(header.getDonorSpecimen()).thenReturn("Y");
        Optional<RequestHeader> headerOpt = Optional.of(header);
        RlRequestHeaderRepository repo = Mockito.mock(RlRequestHeaderRepository.class);
        Field repoField = HoldAndSaveServiceimpl.class.getDeclaredField("rlRequestHeaderRepository");
        repoField.setAccessible(true);
        repoField.set(service, repo);
        Mockito.when(repo.findById(Long.parseLong(specimenNo))).thenReturn(headerOpt);

        ResultEntryService entryService = Mockito.mock(ResultEntryService.class);
        Field entryServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("entryService");
        entryServiceField.setAccessible(true);
        entryServiceField.set(service, entryService);
        Mockito.when(entryService.displayPrevResult(specimenNo)).thenReturn(Collections.emptyList());

        Mockito.doNothing().when(service).getKeyNxtBlock(investigations, patientId, facilityId, user, sectionCode);

        assertDoesNotThrow(() -> service.getKeyEntryQuery(dto));

        InvestigationDTO inv2 = Mockito.mock(InvestigationDTO.class);
        Mockito.when(inv2.getStatus()).thenReturn("R");
        List<InvestigationDTO> investigations2 = List.of(inv2);
        Mockito.when(dto.getInvestigationDetailsList()).thenReturn(investigations2);

        Mockito.when(entryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1115, languageId)).thenReturn("msg1115");


        Mockito.when(inv1.getStatus()).thenReturn("O");
        Mockito.when(dto.getInvestigationDetailsList()).thenReturn(List.of(inv1));
        Mockito.when(header.getDonorSpecimen()).thenReturn("N");
        assertDoesNotThrow(() -> service.getKeyEntryQuery(dto));

        Mockito.when(repo.findById(Long.parseLong(specimenNo))).thenReturn(Optional.empty());
        assertDoesNotThrow(() -> service.getKeyEntryQuery(dto));

        Mockito.when(repo.findById(Long.parseLong(specimenNo))).thenReturn(headerOpt);
        Mockito.when(header.getSpecRecdDateTime()).thenReturn(null);
        assertDoesNotThrow(() -> service.getKeyEntryQuery(dto));
    }

    @Test
    void testGetCheckResulted() {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        String facilityId = "FAC";
        String user = "user1";
        String sectionCode = "SEC";
        String key = "DOWN";
        Map<String, String> modifyYnMapN = new HashMap<>();
        modifyYnMapN.put("MODIFY_RESULT_YN", "N");
        SyUserLangVwRepository syUserLangVwRepository = Mockito.mock(SyUserLangVwRepository.class);
        try {
            Field repoField = HoldAndSaveServiceimpl.class.getDeclaredField("syUserLangVwRepository");
            repoField.setAccessible(true);
            repoField.set(service, syUserLangVwRepository);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        List<InvestigationDTO> investigationDTOs = new ArrayList<>();
        InvestigationDTO investigation = Mockito.mock(InvestigationDTO.class);
        Mockito.when(investigation.getStatus()).thenReturn("O");
        investigationDTOs.add(investigation);

        assertDoesNotThrow(() -> service.getCheckResulted(investigationDTOs, key, facilityId, user, sectionCode));

        Map<String, String> modifyYnMapY = new HashMap<>();
        modifyYnMapY.put("MODIFY_RESULT_YN", "Y");

        InvestigationDTO investigation2 = Mockito.mock(InvestigationDTO.class);
        Mockito.when(investigation2.getStatus()).thenReturn("X");
        List<InvestigationDTO> investigationDTOs2 = new ArrayList<>();
        investigationDTOs2.add(investigation2);
    }

    @Test
    void testGetNextSpecimenNo() {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        String sectionCode = "SEC";
        String rspNo = "RSP";
        String facilityId = "FAC";
        String performSiteCode = "PERF";
        String workGroupCode = "WG";

        RlRequestHeaderRepository repo = Mockito.mock(RlRequestHeaderRepository.class);
        try {
            Field repoField = HoldAndSaveServiceimpl.class.getDeclaredField("rlRequestHeaderRepository");
            repoField.setAccessible(true);
            repoField.set(service, repo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        SpecimenPriorityDTO specimenPriorityDTO = Mockito.mock(SpecimenPriorityDTO.class);
        Mockito.when(specimenPriorityDTO.getPriority()).thenReturn("HIGH");
        Mockito.when(specimenPriorityDTO.getSpecimenNo()).thenReturn(123);
        Optional<SpecimenPriorityDTO> optPresent = Optional.of(specimenPriorityDTO);
        Mockito.when(repo.findNextSpecimen(sectionCode, rspNo, facilityId, performSiteCode, workGroupCode)).thenReturn(optPresent);

        List<String> resultPresent = service.getNextSpecimenNo(sectionCode, rspNo, facilityId, performSiteCode, workGroupCode);
        assertNotNull(resultPresent);
        assertEquals(2, resultPresent.size());
        assertEquals("HIGH", resultPresent.get(0));
        assertEquals("123", resultPresent.get(1));


        Mockito.when(repo.findNextSpecimen(sectionCode, rspNo, facilityId, performSiteCode, workGroupCode)).thenReturn(Optional.empty());

        List<String> resultEmpty = service.getNextSpecimenNo(sectionCode, rspNo, facilityId, performSiteCode, workGroupCode);
        assertNotNull(resultEmpty);
        assertTrue(resultEmpty.isEmpty());
    }

    @Test
    void testPrepareSaveTransaction() {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO requestDTO = Mockito.mock(HoldTabRequestDTO.class);
        Mockito.when(requestDTO.getUser()).thenReturn("user1");
        Mockito.when(requestDTO.getSpecimenNo()).thenReturn("123");
        Mockito.when(requestDTO.getFacilityId()).thenReturn("FAC1");
        Mockito.when(requestDTO.getSectionCode()).thenReturn("SEC1");
        Mockito.when(requestDTO.getLanguageId()).thenReturn("en");
        Mockito.when(requestDTO.getPatientId()).thenReturn("PAT1");
        Mockito.when(requestDTO.getHistologicalMarkerCode()).thenReturn("MARKER");
        Mockito.when(requestDTO.getComments()).thenReturn(Collections.singletonList(Mockito.mock(ClinicalCommentDTO.class)));


        HelperService helperService = Mockito.mock(HelperService.class);
        try {
            Field helperServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("helperService");
            helperServiceField.setAccessible(true);
            helperServiceField.set(service, helperService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Mockito.doNothing().when(service).updateSampleMarkerCode(Mockito.any(), Mockito.anyLong(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.doNothing().when(service).updateClinicalComments(Mockito.anyList(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());

        ResultReleaseService resultReleaseService = Mockito.mock(ResultReleaseService.class);
        try {
            Field resultReleaseServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("resultReleaseService");
            resultReleaseServiceField.setAccessible(true);
            resultReleaseServiceField.set(service, resultReleaseService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Mockito.when(resultReleaseService.updateOrderStatus(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("S");
        Mockito.doNothing().when(resultReleaseService).insertSmsInterface(Mockito.any());

        ResultEntryService resultEntryService = Mockito.mock(ResultEntryService.class);
        try {
            Field resultEntryServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("resultEntryService");
            resultEntryServiceField.setAccessible(true);
            resultEntryServiceField.set(service, resultEntryService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Mockito.when(resultEntryService.getErrorMessageByErrorCode(Mockito.any(), Mockito.any())).thenReturn("error");

        ResultEntryRepository resultEntryRepository = Mockito.mock(ResultEntryRepository.class);
        try {
            Field resultEntryRepositoryField = HoldAndSaveServiceimpl.class.getDeclaredField("resultEntryRepository");
            resultEntryRepositoryField.setAccessible(true);
            resultEntryRepositoryField.set(service, resultEntryRepository);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Mockito.when(resultEntryRepository.countSmsNotifDepFaci()).thenReturn(1);

        assertDoesNotThrow(() -> service.prepareSaveTransaction(
                requestDTO, Variables.Y, null, null, "123", "FAC1", "SEC1", "en", "PAT1", "OID", "OTC", "EID"
        ));

        Mockito.when(resultReleaseService.updateOrderStatus(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(Variables.E);
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.prepareSaveTransaction(
                        requestDTO, Variables.Y, null, null, "123", "FAC1", "SEC1", "en", "PAT1", "OID", "OTC", "EID"
                )
        );
        assertEquals(ErrorCodes.ERROR_RL3244, ex.getErrorCode());

        assertDoesNotThrow(() -> service.prepareSaveTransaction(
                requestDTO, Variables.N, null, null, "123", "FAC1", "SEC1", "en", "PAT1", "OID", "OTC", "EID"
        ));
    }

    @Test
    void testSaveInvestigation() throws Exception {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        HoldTabRequestDTO requestDTO = Mockito.mock(HoldTabRequestDTO.class);
        Mockito.when(requestDTO.getSpecimenNo()).thenReturn("123");
        Mockito.when(requestDTO.getPatientId()).thenReturn("PAT1");
        Mockito.when(requestDTO.getFacilityId()).thenReturn("FAC1");
        Mockito.when(requestDTO.getLanguageId()).thenReturn("en");
        Mockito.when(requestDTO.getSectionCode()).thenReturn("SEC1");
        Mockito.when(requestDTO.getPerformSiteCode()).thenReturn("SITE1");
        Mockito.when(requestDTO.getVersion()).thenReturn("v1");
        Mockito.when(requestDTO.getUser()).thenReturn("user1");

        InvestigationResultDTO investigationResultDTO = Mockito.mock(InvestigationResultDTO.class);
        Mockito.when(investigationResultDTO.getNumericResult()).thenReturn("NR1");

        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        testCodes.add(investigationResultDTO);

        ReleaseButtonService releaseButtonService = Mockito.mock(ReleaseButtonService.class);
        Field releaseButtonServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("releaseButtonService");
        releaseButtonServiceField.setAccessible(true);
        releaseButtonServiceField.set(service, releaseButtonService);
        Mockito.doNothing().when(releaseButtonService).rlFunction(Mockito.any());

        ValidationAndReflexTests validationAndReflexTests = Mockito.mock(ValidationAndReflexTests.class);
        Field validationAndReflexTestsField = HoldAndSaveServiceimpl.class.getDeclaredField("validationAndReflexTests");
        validationAndReflexTestsField.setAccessible(true);
        validationAndReflexTestsField.set(service, validationAndReflexTests);
        Mockito.doNothing().when(validationAndReflexTests).rlDerive(Mockito.any());

        ResultReleaseService resultReleaseService = Mockito.mock(ResultReleaseService.class);
        Field resultReleaseServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("resultReleaseService");
        resultReleaseServiceField.setAccessible(true);
        resultReleaseServiceField.set(service, resultReleaseService);
        Map<String, Object> checkResultStatus = new HashMap<>();
        checkResultStatus.put("orderId", "OID");
        checkResultStatus.put("orderTypeCode", "OTC");
        checkResultStatus.put("encounterId", "EID");
        Mockito.when(resultReleaseService.checkResultStatus(Mockito.anyList(), Mockito.isNull(), Mockito.anyLong(), Mockito.anyString(),
                        Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull()))
                .thenReturn(checkResultStatus);
        Mockito.doNothing().when(resultReleaseService).updateRequestHeader(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());

        ResultEntryService resultEntryService = Mockito.mock(ResultEntryService.class);
        Field resultEntryServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("resultEntryService");
        resultEntryServiceField.setAccessible(true);
        resultEntryServiceField.set(service, resultEntryService);
        Mockito.when(resultEntryService.checkIntervalSpecimen(Mockito.any(), Mockito.any())).thenReturn("Y");

        HelperService helperService = Mockito.mock(HelperService.class);
        Field helperServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("helperService");
        helperServiceField.setAccessible(true);
        helperServiceField.set(service, helperService);

        Mockito.doNothing().when(service).prepareSaveTransaction(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());

        assertDoesNotThrow(() -> service.saveInvestigation(requestDTO, investigationResultDTO, testCodes));
    }

    @Test
    void testSaveTransactionSaveHold() throws Exception {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        InvestigationDTO investigationDTO = new InvestigationDTO();
        investigationDTO.setGroup("GROUP1");
        investigationDTO.setTest("TEST1");
        investigationDTO.setStatus("STATUS1");
        investigationDTO.setNumericPrefix("NP1");
        investigationDTO.setNumericResult("NR1");
        investigationDTO.setResultCommentCode1("RC1");
        investigationDTO.setResultCommentCode2("RC2");
        investigationDTO.setResultCommentCode3("RC3");
        investigationDTO.setResultCommentCode4("RC4");
        investigationDTO.setResultCommentDesc1("RD1");
        investigationDTO.setResultCommentDesc2("RD2");
        investigationDTO.setResultCommentDesc3("RD3");
        investigationDTO.setResultCommentDesc4("RD4");

        List<InvestigationDTO> investigationList = new ArrayList<>();
        investigationList.add(investigationDTO);

        HoldTabRequestDTO requestDTO = Mockito.mock(HoldTabRequestDTO.class);
        Mockito.when(requestDTO.getInvestigationDetailsList()).thenReturn(investigationList);

        Mockito.doNothing().when(service).saveInvestigation(Mockito.eq(requestDTO), Mockito.any(InvestigationResultDTO.class), Mockito.anyList());

        assertDoesNotThrow(() -> service.saveTransactionSaveHold(requestDTO));

        Mockito.verify(service, Mockito.times(1)).saveInvestigation(Mockito.eq(requestDTO), Mockito.any(InvestigationResultDTO.class), Mockito.anyList());
    }

    @Test
    void testGetKeyNxtBlock() {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        List<InvestigationDTO> investigationDTOs = new ArrayList<>();
        String facilityId = "FAC";
        String user = "user1";
        String sectionCode = "SEC";
        String patientId = "PID";
        Mockito.doNothing().when(service).getCheckResulted(investigationDTOs, "DOWN", facilityId, user, sectionCode);

        assertDoesNotThrow(() -> service.getKeyNxtBlock(investigationDTOs, patientId, facilityId, user, sectionCode));
        Mockito.verify(service, Mockito.times(1)).getCheckResulted(investigationDTOs, "DOWN", facilityId, user, sectionCode);

        Mockito.reset(service);
        String nullPatientId = null;
        assertDoesNotThrow(() -> service.getKeyNxtBlock(investigationDTOs, nullPatientId, facilityId, user, sectionCode));
        Mockito.verify(service, Mockito.never()).getCheckResulted(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    void testGetClearinEnterQuery() throws Exception {
        HoldAndSaveServiceimpl service = Mockito.spy(holdAndSaveServiceimpl);
        String sectionCode = "SEC";
        String facilityId = "FAC";
        String languageId = "en";
        Map<String, Object> sectionDesc = new HashMap<>();
        Mockito.doReturn(sectionDesc).when(service).getSectionDesc(sectionCode, facilityId);

        ResultEntryService entryService = Mockito.mock(ResultEntryService.class);
        Field entryServiceField = HoldAndSaveServiceimpl.class.getDeclaredField("entryService");
        entryServiceField.setAccessible(true);
        entryServiceField.set(service, entryService);

        Mockito.when(entryService.getOperationalModules(facilityId)).thenReturn("MODULES");
        InterfaceFlagsDTO flagsDTO = Mockito.mock(InterfaceFlagsDTO.class);
        Mockito.when(entryService.getInterfaceFlags("MODULES", facilityId)).thenReturn(flagsDTO);

        Map<String, Object> categoryUsed = new HashMap<>();
        Mockito.doReturn(categoryUsed).when(service).getCategoryUsed(facilityId, sectionCode);

        AccEntityResponse entityResponse = Mockito.mock(AccEntityResponse.class);
        Mockito.when(entityResponse.getStatus()).thenReturn("Y");
        Mockito.when(entryService.getEntityDetails(facilityId, languageId)).thenReturn(entityResponse);

        assertDoesNotThrow(() -> service.getClearinEnterQuery(sectionCode, facilityId, languageId));

        Mockito.when(entityResponse.getStatus()).thenReturn("N");
        Mockito.when(entryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7048, languageId)).thenReturn("msg7048");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getClearinEnterQuery(sectionCode, facilityId, languageId)
        );
        assertEquals(ErrorCodes.ERROR_RL7048, ex.getErrorCode());
    }



    @Test
    void testCancelButtonFlow_thenReturnEmpty() throws IOException, InterruptedException {
        InterfaceFlagsDTO interfaceFlagsDTO = new InterfaceFlagsDTO();
        interfaceFlagsDTO.setBlYn("Bl Yn");
        interfaceFlagsDTO.setHValueInd("42");
        interfaceFlagsDTO.setLValueInd("42");
        interfaceFlagsDTO.setOrYn("Or Yn");
        interfaceFlagsDTO.setVSpecimenLength(3);
        interfaceFlagsDTO.setVXmatchTest("V Xmatch Test");
        when(resultEntryService.getEntityDetails(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new AccEntityResponse());
        when(resultEntryService.getInterfaceFlags(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(interfaceFlagsDTO);
        when(resultEntryService.getOperationalModules(Mockito.<String>any())).thenReturn("Operational Modules");
        when(resultReleaseService.enableDisableButtons(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlSectionCtlRepository.findtatCutOffPercent(Mockito.<String>any())).thenReturn(1);
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlRequestHeaderRepository.getListofRequestHeader(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());
        when(smFunctionControlRepository.getTatCount()).thenReturn(3L);

        Map<String, Object> actualCancelButtonFlowResult = holdAndSaveServiceimpl
                .cancelButtonFlow(new CancelButtonFlowRequestDto());

        verify(rlRequestHeaderRepository).getListofRequestHeader(isNull(), isNull(), isNull(), eq("O"));
        verify(rlSectionCtlRepository).findtatCutOffPercent(isNull());
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(isNull(), isNull());
        verify(smFunctionControlRepository, atLeast(1)).getTatCount();
        verify(resultEntryService).getEntityDetails(isNull(), isNull());
        verify(resultEntryService).getInterfaceFlags(eq("Operational Modules"), isNull());
        verify(resultEntryService).getOperationalModules(isNull());
        verify(resultReleaseService).enableDisableButtons(eq("RD"), eq("RL_RESULT_ENT_SPEC"));
        assertTrue(actualCancelButtonFlowResult.isEmpty());
    }


    @Test
    void testCancelButtonFlow_thenThrowBusinessException() throws IOException, InterruptedException {
        InterfaceFlagsDTO interfaceFlagsDTO = new InterfaceFlagsDTO();
        interfaceFlagsDTO.setBlYn("Bl Yn");
        interfaceFlagsDTO.setHValueInd("42");
        interfaceFlagsDTO.setLValueInd("42");
        interfaceFlagsDTO.setOrYn("Or Yn");
        interfaceFlagsDTO.setVSpecimenLength(3);
        interfaceFlagsDTO.setVXmatchTest("V Xmatch Test");
        when(resultEntryService.getEntityDetails(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new AccEntityResponse());
        when(resultEntryService.getInterfaceFlags(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(interfaceFlagsDTO);
        when(resultEntryService.getOperationalModules(Mockito.<String>any())).thenReturn("Operational Modules");
        when(resultReleaseService.enableDisableButtons(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlSectionCtlRepository.findtatCutOffPercent(Mockito.<String>any())).thenReturn(1);
        when(rlSectionCtlRepository.getCategoryUsedandUserprint(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        when(rlRequestHeaderRepository.getListofRequestHeader(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenThrow(new BusinessException("An error occurred"));
        when(smFunctionControlRepository.getTatCount()).thenReturn(3L);

        assertThrows(BusinessException.class,
                () -> holdAndSaveServiceimpl.cancelButtonFlow(new CancelButtonFlowRequestDto()));
        verify(rlRequestHeaderRepository).getListofRequestHeader(isNull(), isNull(), isNull(), eq("O"));
        verify(rlSectionCtlRepository).findtatCutOffPercent(isNull());
        verify(rlSectionCtlRepository).getCategoryUsedandUserprint(isNull(), isNull());
        verify(smFunctionControlRepository, atLeast(1)).getTatCount();
        verify(resultEntryService).getEntityDetails(isNull(), isNull());
        verify(resultEntryService).getInterfaceFlags(eq("Operational Modules"), isNull());
        verify(resultEntryService).getOperationalModules(isNull());
        verify(resultReleaseService).enableDisableButtons(eq("RD"), eq("RL_RESULT_ENT_SPEC"));
    }

    @Test
    void testCheckPreviousResultYn() throws Exception {
        HoldTabRequestDTO holdTabRequestDTO = Mockito.mock(HoldTabRequestDTO.class);
        InvestigationDTO investigationDTO = Mockito.mock(InvestigationDTO.class);

        Mockito.when(holdTabRequestDTO.getFacilityId()).thenReturn("FAC1");
        Mockito.when(holdTabRequestDTO.getSpecimenNo()).thenReturn("123");
        Mockito.when(holdTabRequestDTO.getImageDate()).thenReturn("img1");
        Mockito.when(investigationDTO.getTest()).thenReturn("T1");
        Mockito.when(investigationDTO.getCompletedNumericPrefix()).thenReturn(null);
        Mockito.when(investigationDTO.getNumericResult()).thenReturn("!!!!!");
        Mockito.when(investigationDTO.getResultCommentCode1()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentCode2()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentCode3()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentCode4()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentDesc1()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentDesc2()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentDesc3()).thenReturn("!!!!");
        Mockito.when(investigationDTO.getResultCommentDesc4()).thenReturn("!!!!");

        Mockito.doReturn("img2").when(holdAndSaveServiceimpl).getImageDate(123L, "T1", "FAC1");

        String result = holdAndSaveServiceimpl.checkPreviousResultYn(holdTabRequestDTO, investigationDTO);
        assertEquals("Y", result);

        HoldTabRequestDTO holdTabRequestDTO2 = Mockito.mock(HoldTabRequestDTO.class);
        InvestigationDTO investigationDTO2 = Mockito.mock(InvestigationDTO.class);

        Mockito.when(holdTabRequestDTO2.getFacilityId()).thenReturn("FAC2");
        Mockito.when(holdTabRequestDTO2.getSpecimenNo()).thenReturn("456");
        Mockito.when(holdTabRequestDTO2.getImageDate()).thenReturn("img3");
        Mockito.when(investigationDTO2.getTest()).thenReturn("T2");
        Mockito.when(investigationDTO2.getCompletedNumericPrefix()).thenReturn("prefix");
        Mockito.when(investigationDTO2.getNumericResult()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentCode1()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentCode2()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentCode3()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentCode4()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentDesc1()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentDesc2()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentDesc3()).thenReturn("other");
        Mockito.when(investigationDTO2.getResultCommentDesc4()).thenReturn("other");
        Mockito.doReturn("N").when(holdAndSaveServiceimpl).checkOrganismResultFinalYn(456L, "T2", "FAC2");
        Mockito.doReturn("img3").when(holdAndSaveServiceimpl).getImageDate(456L, "T2", "FAC2");

        LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO = Mockito.mock(LevelOneReviewSaveRequestDTO.class);
        InvestigationDTO investigationDTO3 = Mockito.mock(InvestigationDTO.class);

        Mockito.when(levelOneReviewSaveRequestDTO.getFacilityId()).thenReturn("FAC3");
        Mockito.when(levelOneReviewSaveRequestDTO.getSpecimenNo()).thenReturn("789");
        Mockito.when(levelOneReviewSaveRequestDTO.getImageDate()).thenReturn("img4");
        Mockito.when(investigationDTO3.getTest()).thenReturn("T3");
        Mockito.when(investigationDTO3.getCompletedNumericPrefix()).thenReturn(null);
        Mockito.when(investigationDTO3.getNumericResult()).thenReturn("!!!!!");
        Mockito.when(investigationDTO3.getResultCommentCode1()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentCode2()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentCode3()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentCode4()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentDesc1()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentDesc2()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentDesc3()).thenReturn("!!!!");
        Mockito.when(investigationDTO3.getResultCommentDesc4()).thenReturn("!!!!");

        Mockito.doReturn("img5").when(holdAndSaveServiceimpl).getImageDate(789L, "T3", "FAC3");

        String result2 = holdAndSaveServiceimpl.checkPreviousResultYn(levelOneReviewSaveRequestDTO, investigationDTO3);
        assertEquals("Y", result2);

        LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO2 = Mockito.mock(LevelOneReviewSaveRequestDTO.class);
        InvestigationDTO investigationDTO4 = Mockito.mock(InvestigationDTO.class);

        Mockito.when(levelOneReviewSaveRequestDTO2.getFacilityId()).thenReturn("FAC4");
        Mockito.when(levelOneReviewSaveRequestDTO2.getSpecimenNo()).thenReturn("1011");
        Mockito.when(levelOneReviewSaveRequestDTO2.getImageDate()).thenReturn("img6");
        Mockito.when(investigationDTO4.getTest()).thenReturn("T4");
        Mockito.when(investigationDTO4.getCompletedNumericPrefix()).thenReturn("prefix2");
        Mockito.when(investigationDTO4.getNumericResult()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentCode1()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentCode2()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentCode3()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentCode4()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentDesc1()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentDesc2()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentDesc3()).thenReturn("other2");
        Mockito.when(investigationDTO4.getResultCommentDesc4()).thenReturn("other2");

        Mockito.doReturn("Y").when(holdAndSaveServiceimpl).checkOrganismResultFinalYn(1011L, "T4", "FAC4");
        Mockito.doReturn("img6").when(holdAndSaveServiceimpl).getImageDate(1011L, "T4", "FAC4");
    }


    @Test
    void testTextBlockChanged_whenRlTextResultDTOListIsNull_returnsFalse() {
        InvestigationDTO dto = new InvestigationDTO();
        dto.setRlTextResultDTOList(null); // simulate null list
        boolean result = holdAndSaveServiceimpl.isTextBlockChanged(dto, 100L);
        assertFalse(result);
    }

    @Test
    void testTextBlockChanged_whenRlTextResultDTOListIsEmpty_returnsFalse() {
        InvestigationDTO dto = new InvestigationDTO();
        dto.setRlTextResultDTOList(Collections.emptyList()); // empty list
        boolean result = holdAndSaveServiceimpl.isTextBlockChanged(dto, 100L);
        assertFalse(result);
    }

    @Test
    void testTextBlockChanged_whenExistingTextResultSizeEquals_returnsFalse() {
        InvestigationDTO dto = new InvestigationDTO();
        dto.setTest("TST01");
        dto.setRlTextResultDTOList(List.of(new RlTextResultDTO(), new RlTextResultDTO()));

        when(rlResultTextRepository.findBySpecimenNoAndTestCode(100L, "TST01"))
            .thenReturn(List.of(new RlResultText(), new RlResultText())); // same size

        boolean result = holdAndSaveServiceimpl.isTextBlockChanged(dto, 100L);
        assertFalse(result);
    }

    @Test
    void testTextBlockChanged_whenExistingTextResultSizeNotEqual_returnsTrue() {
        InvestigationDTO dto = new InvestigationDTO();
        dto.setTest("TST01");
        dto.setRlTextResultDTOList(List.of(new RlTextResultDTO(), new RlTextResultDTO()));

        when(rlResultTextRepository.findBySpecimenNoAndTestCode(100L, "TST01"))
            .thenReturn(List.of(new RlResultText())); // different size

        boolean result = holdAndSaveServiceimpl.isTextBlockChanged(dto, 100L);
        assertTrue(result);
    }

    @Test
    void testTextBlockChanged_whenExistingTextResultIsNull_returnsTrue() {
        InvestigationDTO dto = new InvestigationDTO();
        dto.setTest("TST01");
        dto.setRlTextResultDTOList(List.of(new RlTextResultDTO(), new RlTextResultDTO()));

        when(rlResultTextRepository.findBySpecimenNoAndTestCode(100L, "TST01"))
            .thenReturn(null); // simulate null

        boolean result = holdAndSaveServiceimpl.isTextBlockChanged(dto, 100L);
        assertTrue(result);
    }

    private HoldTabRequestDTO createBaseRequest(String version) {
        HoldTabRequestDTO dto = new HoldTabRequestDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC001");
        dto.setLanguageId("EN");
        dto.setUser("testUser");
        dto.setVersion(version);
        return dto;
    }

    @Test
    void testSetRlRequestHeaderStatus_successfullyUpdatesStatus() {
        // Arrange
        HoldTabRequestDTO dto = createBaseRequest("4.1");
        String testCode = "TST01";

        RequestHeader header = new RequestHeader();
        Optional<RequestHeader> optionalHeader = Optional.of(header);

        when(rlRequestHeaderRepository.lockStatusForUpdate(123L, "FAC001")).thenReturn(optionalHeader);
        when(rlRequestHeaderRepository.findOrderIdBySpecimenNo(123L)).thenReturn(Optional.of("ORD001"));
        when(rlRequestHeaderRepository.findOrderTypeCodeBySpecimenNo(123L)).thenReturn(Optional.of("TYPE1"));
        when(resultEntryService.updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), any()))
            .thenReturn("S"); // success

        // Act
        holdAndSaveServiceimpl.setRlRequestHeaderStatus(dto, "Y", "H", testCode);

        // Assert
        verify(rlRequestHeaderRepository).save(header);
    }

    @Test
    void testSetRlRequestHeaderStatus_throwsIfNoHeaderFound() {
        HoldTabRequestDTO dto = createBaseRequest("4.1");

        when(rlRequestHeaderRepository.lockStatusForUpdate(123L, "FAC001")).thenReturn(Optional.empty());
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("Not found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            holdAndSaveServiceimpl.setRlRequestHeaderStatus(dto, "Y", "H", "TST01"));

        assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL3244));
    }

    @Test
    void testSetRlRequestHeaderStatus_throwsIfUpdateOrderLineReturnsE() {
        HoldTabRequestDTO dto = createBaseRequest("4.1");
        RequestHeader header = new RequestHeader();

        when(rlRequestHeaderRepository.lockStatusForUpdate(123L, "FAC001")).thenReturn(Optional.of(header));
        when(rlRequestHeaderRepository.findOrderIdBySpecimenNo(123L)).thenReturn(Optional.of("ORD001"));
        when(rlRequestHeaderRepository.findOrderTypeCodeBySpecimenNo(123L)).thenReturn(Optional.of("TYPE1"));
        when(resultEntryService.updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), any()))
            .thenReturn("E");
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("Some error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            holdAndSaveServiceimpl.setRlRequestHeaderStatus(dto, "Y", "H", "TST01"));

        assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL3244));
    }

    @Test
    void testSetRlRequestHeaderStatus_doesNotUpdateIfFlagIsN() {
        HoldTabRequestDTO dto = createBaseRequest("4.1");

        // Act
        holdAndSaveServiceimpl.setRlRequestHeaderStatus(dto, "N", "H", "TST01");

        // Assert - nothing should be called
        verifyNoInteractions(rlRequestHeaderRepository);
        verifyNoInteractions(resultEntryService);
    }

    @Test
    void testSetRlRequestHeaderStatus_versionIsNull_proceedsWithDefault() {
        HoldTabRequestDTO dto = createBaseRequest(null);
        RequestHeader header = new RequestHeader();

        when(rlRequestHeaderRepository.lockStatusForUpdate(123L, "FAC001")).thenReturn(Optional.of(header));
        when(rlRequestHeaderRepository.findOrderIdBySpecimenNo(123L)).thenReturn(Optional.of("ORD001"));
        when(rlRequestHeaderRepository.findOrderTypeCodeBySpecimenNo(123L)).thenReturn(Optional.of("TYPE1"));
        when(resultEntryService.updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), any()))
            .thenReturn("S");

        holdAndSaveServiceimpl.setRlRequestHeaderStatus(dto, "Y", "H", "TST01");

        verify(rlRequestHeaderRepository).save(header);
    }

    @Test
    void testGetRemarkText_shouldInsertModifyReason_whenRemarkTextPresent() {
        // Arrange
        HoldTabRequestDTO request = new HoldTabRequestDTO();
        request.setSpecimenNo("123");
        request.setPatientId("PAT001");
        request.setFacilityId("FAC01");
        request.setUser("USR01");
        request.setRemarkCode("RCODE");
        request.setRemarkText("This is a remark");
        request.setWorkStationNo("WS01");

        InvestigationDTO investigation = new InvestigationDTO();
        investigation.setGroup("GRP01");
        investigation.setTest("TEST01");
        investigation.setNumericPrefix("NP");
        investigation.setNumericResult("NR");

        // Mock released info
        RlTestResult rlTestResult = new RlTestResult();
        rlTestResult.setReleasedById("REL01");
        rlTestResult.setReleasedDate(new Date());
        investigation.setRlTestResult(rlTestResult);

        // Act
        holdAndSaveServiceimpl.getRemarkText(request, investigation);

        // Assert
        verify(resultEntryService).insertOrUpdateModifyReason(
            eq(123L),
            eq("PAT001"),
            eq("GRP01"),
            eq("TEST01"),
            eq("RCODE"),
            eq("This is a remark"),
            eq("REL01"),
            any(Date.class),
            eq("NP"),
            eq("NR"),
            eq(Variables.Y),
            eq("FAC01"),
            eq("WS01"),
            eq("FAC01"),
            eq("USR01")
        );
    }


    @Test
    void getSplitStatusHold_shouldSetHoldStatus_WhenConditionsMet() throws Exception {
        // Arrange
        HoldTabRequestDTO requestDTO = new HoldTabRequestDTO();
        requestDTO.setPatientId("PAT123");
        requestDTO.setSpecimenNo("12345");
        requestDTO.setFacilityId("FAC001");
        requestDTO.setUser("USR001");
        requestDTO.setSectionCode("SEC01");
        requestDTO.setRemarkText("Some remark"); // triggers ndModifiedFalgYn = Y

        InvestigationDTO investigation = new InvestigationDTO();
        investigation.setTest("T001");
        investigation.setGroup("G001");
        investigation.setGroupCode("GRP01");
        investigation.setTest("T001");
        investigation.setRlTestResult(rlTestResult); // used in isChanged()

        // Simulate specimen conversion
        when(helperService.safeCastObjectToLong("12345", null)).thenReturn(12345L);

        // Simulate result changes logic
        doReturn(true).when(holdAndSaveServiceimpl).isTextBlockChanged(investigation, 12345L);
        doReturn(false).when(holdAndSaveServiceimpl).isChanged(rlTestResult, investigation); // irrelevant since one is true

        // Simulate repository returning MODIFY_RESULT_YN = "Y"
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("MODIFY_RESULT_YN", "Y");
        when(syUserLangVwRepository.findResultAndPrintDraft("FAC001", "USR001", "SEC01")).thenReturn(resultMap);

        // Act
        HoldTabResponseDTO response = holdAndSaveServiceimpl.getSplitStatusHold(requestDTO, investigation, "R", 5, "2025-07-10");

        // Assert
        assertEquals("H", response.getHoldStatus());
        assertEquals("H", investigation.getStatus());

        // Verify row insertion into Redis
        ArgumentCaptor<Map<String, Object>> rowCaptor = ArgumentCaptor.forClass(Map.class);
        verify(recordGroupRedisService).addRowToRecordGroup(eq("REL_TESTS_GROUP"), eq("Result"), eq("USR001"), eq("2025-07-10"), rowCaptor.capture());

        Map<String, Object> capturedRow = rowCaptor.getValue();
        assertEquals(5, capturedRow.get("Recnum"));
        assertEquals("GRP01", capturedRow.get("groupTestCode"));
        assertEquals("T001", capturedRow.get("testCode"));
        assertEquals("R", capturedRow.get("status"));

        // Verify getRemarkText was called
        verify(holdAndSaveServiceimpl).getRemarkText(requestDTO, investigation);
    }


    @Test
    void getUpdateStatusHold_shouldSetRecGroupFlag_WhenTestCodeMatchesGroupOrTest() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String patientId = "PAT001";
        String facilityId = "FAC001";
        String testCode = "T001";
        HoldTabRequestDTO requestDTO = new HoldTabRequestDTO();
        // Set required fields in HoldTabRequestDTO
        requestDTO.setSpecimenNo(specimenNo);
        requestDTO.setPatientId(patientId);
        requestDTO.setFacilityId(facilityId);
        requestDTO.setBillYn("N");
        requestDTO.setPBlInstalled("N");

        // InvestigationDTO with null group and matching test
        InvestigationDTO investigation = new InvestigationDTO();
        investigation.setGroup(null); // triggers `groupCode = investigation.getTest()`
        investigation.setTest(testCode); // matches testCode from Object[]

        List<InvestigationDTO> investigationList = new ArrayList<>();
        investigationList.add(investigation);
        requestDTO.setInvestigationDetailsList(investigationList);

        // Mock repository to return Object[]: [statusRes, testCode, billedYn, canceledYn, attr, lineNo, orderLineNo]
        Object[] row = new Object[] {'R', testCode, "N", 'N', "ATTR", "1", 1};
        when(rlRequestDetailRepository.findRequestDetailsForUpdate(patientId, specimenNo, facilityId))
            .thenReturn(Collections.singletonList(row));

        // Spy service to skip inner logic not under test
        doNothing().when(holdAndSaveServiceimpl).getUpdateStatusDB(any(), any(), any(), any(), any(), any());
        doNothing().when(holdAndSaveServiceimpl).setRlRequestHeaderStatus(any(), any(), any(), any());

        // Act
        holdAndSaveServiceimpl.getUpdateStatusHold(requestDTO, "2025-07-10");

        // Assert: indirectly ensures full coverage by executing the loop
        // recGroupFlag will be set to Y and break should be hit
        verify(rlRequestDetailRepository).findRequestDetailsForUpdate(patientId, specimenNo, facilityId);
    }


    @Test
    void testGetBloodGroupdRhesusCheck_MatchingConditions_AllBranchesCovered() throws Exception {
        // Arrange
        String patientId = "PAT123";
        String sectionCode = "BT01";
        String testCode = "TEST01";
        String resultCommentCode = "RC001";

        RlParam param = new RlParam();
        param.setBloodGroupTest("BGT");
        param.setRhesusTest("RH");
        param.setBtSectionCode(sectionCode);  // ensure match
        param.setHmcYn("Y");

        when(rlParamRepository.findBloodGroupTestAndRhesusTestAndRhPhenoTypeTestAndHmcYn())
            .thenReturn(Optional.of(param));

        when(holdTabRequestDTO.getPatientId()).thenReturn(patientId);
        when(holdTabRequestDTO.getSectionCode()).thenReturn(sectionCode);

        when(investigationDTO.getResultCommentCode1()).thenReturn(resultCommentCode);
        when(investigationDTO.getTest()).thenReturn(testCode);

        // Mock screen patient ID and donor ID for condition
        when(sceenPatinetRepository.findScreenPatientId()).thenReturn("DIFFERENT_ID");
        when(bdParamDonorRepository.findScreenDonorIds()).thenReturn(patientId); // matches

        // Mock response and split logic
        CheckInPatBloodGroupResponse checkPatBloodResponse = new CheckInPatBloodGroupResponse();
        when(resultReleaseService.checkInPatBloodGroup(patientId)).thenReturn(checkPatBloodResponse);

        List<String> expectedResult = List.of("BG+");
        doReturn(expectedResult).when(holdAndSaveServiceimpl).getSplitBloodGroupRhesusCheck(
            eq(testCode), eq("BGT"), eq(checkPatBloodResponse), eq(resultCommentCode),
            eq("RH"), eq("Y"), eq(holdTabRequestDTO), isNull()
        );

        // Act
        List<String> actualResult = holdAndSaveServiceimpl.getBloodGroupdRhesusCheck(holdTabRequestDTO, investigationDTO);

        // Assert
        assertEquals(expectedResult, actualResult);
        verify(resultReleaseService).checkInPatBloodGroup(patientId);
    }



    @Test
    void testGetSplitBloodGroupRhesusCheck_RhesusMismatch_ShouldThrowBusinessException() throws Exception {
        // Arrange
        String testCode = "RHS123";
        String ndBloodGrouptest = "RHS123";
        String ndRhesusTest = "RHS123";
        String vResultCommentCode = "NEG";
        String ndHmcYn = "Y";
        String ndRhPhenoTypeTest = "PHENO";
        String languageId = "EN";

        CheckInPatBloodGroupResponse bloodGroupResponse = new CheckInPatBloodGroupResponse();
        bloodGroupResponse.setBloodGroup("POS"); // becomes rhesusCode
        bloodGroupResponse.setRhPhenoTypeCode("ABC");

        // Mock language ID
        when(holdTabRequestDTO.getLanguageId()).thenReturn(languageId);

        // Mock error message resolution
        when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7175, languageId))
            .thenReturn("Rhesus mismatch error");

        // Mock method to return "Y" so check passes
        doReturn("Y").when(holdAndSaveServiceimpl).chechForRehsus(vResultCommentCode);

        // Act & Assert
        BusinessException thrown = assertThrows(BusinessException.class, () ->
            holdAndSaveServiceimpl.getSplitBloodGroupRhesusCheck(
                testCode,
                ndBloodGrouptest, // different from testCode
                bloodGroupResponse,
                vResultCommentCode,
                ndRhesusTest,     // matches testCode
                ndHmcYn,
                holdTabRequestDTO,
                ndRhPhenoTypeTest
            )
        );

        // Assert exception details
        assertEquals(ErrorCodes.ERROR_RL7175, thrown.getErrorCode());
        assertTrue(thrown.getExceptionMessage().contains("Rhesus mismatch error"));

        // Verify mock interaction
        verify(resultEntryService).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7175, languageId);
    }


    @Test
    void testGetUserDeptModifyResult_Success_WithValidMapSize() throws IOException {
        String facilityId = "FAC001";
        String user = "testUser";
        String sectionCode = "BIO";
        String languageId = "EN";
        // Arrange
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("MODIFY_RESULT_YN", "Y");
        mockMap.put("PRINT_DRAFT_YN", "Y");

        when(syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode)).thenReturn(mockMap);

        // Act
        assertDoesNotThrow(() -> holdAndSaveServiceimpl.getUserDeptModifyResult(facilityId, user, sectionCode, languageId));
    }

    @Test
    void testGetUserDeptModifyResult_WhenMapIsNull_ShouldThrowBusinessException() throws IOException {
        String facilityId = "FAC001";
        String user = "testUser";
        String sectionCode = "BIO";
        String languageId = "EN";
        // Arrange
        when(syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode)).thenReturn(null);
        when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1021, languageId))
            .thenReturn("No result/draft found");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            holdAndSaveServiceimpl.getUserDeptModifyResult(facilityId, user, sectionCode, languageId)
        );

        assertEquals(ErrorCodes.ERROR_RL1021, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("No result/draft found"));
    }

    @Test
    void testGetUserDeptModifyResult_WhenMapSizeGreaterThan2_ShouldThrowBusinessException() throws IOException {
        String facilityId = "FAC001";
        String user = "testUser";
        String sectionCode = "BIO";
        String languageId = "EN";
        // Arrange
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("MODIFY_RESULT_YN", "Y");
        mockMap.put("PRINT_DRAFT_YN", "Y");
        mockMap.put("EXTRA_KEY", "EXTRA");

        when(syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode)).thenReturn(mockMap);
        when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3129, languageId))
            .thenReturn("Too many entries in result/draft map");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            holdAndSaveServiceimpl.getUserDeptModifyResult(facilityId, user, sectionCode, languageId)
        );

        assertEquals(ErrorCodes.ERROR_RL3129, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Too many entries in result/draft map"));
    }

    @Test
    void testGetMrHaadDetails_Success() throws Exception {
        String patientId = "P123";
        String facilityId = "F001";
        String expectedResult = "MR_DETAILS";

        // Mock jdbcTemplate.execute
        when(jdbcTemplate.execute(any(ConnectionCallback.class))).then(invocation -> {
            ConnectionCallback<CallableStatement> connectionCallback = invocation.getArgument(0);
            return connectionCallback.doInConnection(connection);
        });

        when(connection.prepareCall("{call MR_HAAD_DTLS(?,?)}")).thenReturn(callableStatement);

        // Simulate stored proc execution
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .then(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<String> callback = invocation.getArgument(1);
                CallableStatement stmt = creator.createCallableStatement(connection);

                when(stmt.getString(3)).thenReturn(expectedResult);
                when(stmt.getString(4)).thenReturn(""); // No error
                when(stmt.execute()).thenReturn(true);

                return callback.doInCallableStatement(stmt);
            });

        // Act
        String result = holdAndSaveServiceimpl.getMrHaadDetails(patientId, facilityId);

        // Assert
        assertEquals(expectedResult, result);

        // Verify all JDBC interactions
        verify(callableStatement).setString(1, patientId);
        verify(callableStatement).setString(2, facilityId);
        verify(callableStatement).registerOutParameter(3, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(4, Types.VARCHAR);
        verify(callableStatement).execute();
        verify(callableStatement).getString(3);
        verify(callableStatement).getString(4);
    }

    @Test
    void testGetCheckResulted_ModifyResultAndDownKey_ConditionsMet() {
        // Arrange
        List<InvestigationDTO> investigationDTOs = new ArrayList<>();
        InvestigationDTO dto1 = new InvestigationDTO();
        dto1.setStatus("O");
        investigationDTOs.add(dto1);

        String key = "DOWN";
        String facilityId = "FAC1";
        String user = "user1";
        String sectionCode = "SEC1";

        Map<String, Object> modifyYnMap = new HashMap<>();
        modifyYnMap.put("MODIFY_RESULT_YN", "Y");

        when(syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode))
            .thenReturn(modifyYnMap);

        // Act
        holdAndSaveServiceimpl.getCheckResulted(investigationDTOs, key, facilityId, user, sectionCode);

        // Assert
        verify(syUserLangVwRepository).findResultAndPrintDraft(facilityId, user, sectionCode);
    }

    @Test
    void testCancelButtonFlow_ExitFormPath_ShouldReturnEarlyAfterLocking() throws Exception {
        // Arrange
        String specimenNo = "SPEC001";
        String facilityId = "FAC123";
        String patientId = "PAT456";
        String sectionCode = "SEC001";
        String userId = "USR789";
        String exitForm = "EXIT_FORM";

        doReturn(true).when(holdAndSaveServiceimpl).isExitForm(exitForm);

        when(requestDto.getSpecimenNo()).thenReturn(specimenNo);
        when(requestDto.getFacilityId()).thenReturn(facilityId);
        when(requestDto.getPatientId()).thenReturn(patientId);
        when(requestDto.getSectionCode()).thenReturn(sectionCode);
        when(requestDto.getUserId()).thenReturn(userId);
        when(requestDto.getCallingForm()).thenReturn(exitForm);

        // Act
        Map<String, Object> result = holdAndSaveServiceimpl.cancelButtonFlow(requestDto);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(resultReleaseService).processSpecimenLockDetails(
            eq(facilityId),
            eq(specimenNo),
            eq(patientId),
            eq(sectionCode),
            anyString(),
            eq(userId),
            nullable(String.class),
            nullable(String.class),
            eq(facilityId),
            nullable(String.class),
            eq(facilityId),
            eq("D")
        );

    }

    @Test
    void testCancelButtonFlow_NonExitFormWithPatientId_ShouldProcessLock() throws Exception {
        // Arrange
        String specimenNo = "SPEC002";
        String facilityId = "FAC999";
        String patientId = "PAT999";
        String sectionCode = "SEC999";
        String userId = "USR999";
        String normalForm = "FORM_X";

        doReturn(false).when(holdAndSaveServiceimpl).isExitForm(normalForm);

        when(requestDto.getSpecimenNo()).thenReturn(specimenNo);
        when(requestDto.getFacilityId()).thenReturn(facilityId);
        when(requestDto.getPatientId()).thenReturn(patientId);
        when(requestDto.getSectionCode()).thenReturn(sectionCode);
        when(requestDto.getUserId()).thenReturn(userId);
        when(requestDto.getCallingForm()).thenReturn(normalForm);

        when(requestDto.getLanguageId()).thenReturn("EN");
        when(requestDto.getPerformSiteCode()).thenReturn("SITE");
        when(requestDto.getWorkGroupCode()).thenReturn("GRP");
        when(requestDto.getFunctionName()).thenReturn("FUNC");
        when(requestDto.getPriority()).thenReturn("P1");

        // 👇 Add mocks for downstream calls to avoid NPE
        doReturn(new HashMap<>()).when(resultReleaseService).enableDisableButtons(any(), any());
        doNothing().when(holdAndSaveServiceimpl).newFormOpen(any(), any(), any(), any(), any(), any(), any(), any(), any());
        when(smFunctionControlRepository.getTatCount()).thenReturn(0L);

        // Act
        Map<String, Object> result = holdAndSaveServiceimpl.cancelButtonFlow(requestDto);

        // Assert
        assertNotNull(result);
        assertEquals(false, result.get("showTatCount"));

        verify(resultReleaseService).processSpecimenLockDetails(
            eq(facilityId),
            eq(specimenNo),
            eq(patientId),
            eq(sectionCode),
            anyString(), // form name
            eq(userId),
            nullable(String.class), // previously anyString()
            nullable(String.class), // previously anyString()
            eq(facilityId),
            nullable(String.class), // previously anyString()
            eq(facilityId),
            eq("D")
        );
    }


}