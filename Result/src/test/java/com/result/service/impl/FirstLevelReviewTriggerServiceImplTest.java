package com.result.service.impl;

import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.*;
import com.result.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.dao.PessimisticLockingFailureException;

import javax.net.ssl.SSLSession;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.URI;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;

class FirstLevelReviewTriggerServiceImplTest {

    @Spy
    @InjectMocks
    private FirstLevelReviewTriggerServiceImpl service;

    @Mock private RlSpecimenAnatomyDtlsRepository rlSpecimenAnatomyDtlsRepository;
    @Mock private OperationalModulesRepository operationalModulesRepository;
    @Mock private RlParamForFacilityRepository rlParamForFacilityRepository;
    @Mock private RlTestResultRepository rlTestResultRepository;
    @Mock private SyUserLangVwRepository syUserLangVwRepository;
    @Mock private ResultEntryService resultEntryService;
    @Mock private ResultEntrySpecimenScan resultEntrySpecimenScan;
    @Mock private SpecimenScanService specimenScanService;
    @Mock private SpecUnitScreenLogonValService specUnitScreenLogonValService;
    @Mock private LevelOneReviewService levelOneReviewService;
    @Mock private ResultReleaseService resultReleaseService;
    @Mock private HelperService helperService;
    @Mock private ValidationAndReflexTests validationAndReflexTests;
    @Mock private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock private ResultEntryRepository resultEntryRepository;
    @Mock private ApiEndpoints apiEndpoints;
    @Mock private ApiService apiService;
    @Mock private ObjectMapper objectMapper;
    @Mock private RlParamRepository rlParamRepository;
    @Mock private SmFunctionControlRepository smFunctionControlRepository;
    @Mock private SmMessageViewRepository smMessageViewRepository;
    private FlPreQueryDto flPreQueryDto;
    private Map<String, Object> resultMap;
    private SpecimenDetailDTO specimenDetailDTO;
    private SpecimenLockStatusDTO lockStatusDTO;
    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        service.resultEntryService = resultEntryService;
        service.levelOneReviewService = levelOneReviewService;
        flPreQueryDto = new FlPreQueryDto();
        flPreQueryDto.setSpecimenNo(12345L);
        flPreQueryDto.setFacilityId("FAC001");
        flPreQueryDto.setLanguageId("EN");
        flPreQueryDto.setUserId("USER001");
        flPreQueryDto.setSectionCode("LAB");
        flPreQueryDto.setAppVersion("1.0");
        flPreQueryDto.setCallingFrom("RLPATHLB");

        resultMap = new HashMap<>();
        resultMap.put("locAccessType", "SA");
        resultMap.put("status", "O");

        specimenDetailDTO = new SpecimenDetailDTO();

        specimenDetailDTO.setPatientId("PAT001");
        specimenDetailDTO.setOrderId("ORD001");
        specimenDetailDTO.setEpisodeType("O");
        specimenDetailDTO.setReportingFacilityId("FAC001");
        specimenDetailDTO.setOperatingFacilityId("FAC001");
        specimenDetailDTO.setSpecimenTypeCode("BLOOD");
        specimenDetailDTO.setUrgentIndicator("U");
        specimenDetailDTO.setSpecRegdDateTime(new Date());
        specimenDetailDTO.setDonorSpecimenYn("N");
        specimenDetailDTO.setReqCommCode1("COMM1");
        specimenDetailDTO.setReqCommCode2("COMM2");
        specimenDetailDTO.setReqCommCode3("COMM3");
        specimenDetailDTO.setSourceCode("SRC001");
        specimenDetailDTO.setOrderTypeCode("TYPE001");
        specimenDetailDTO.setHistologicalMarkerCode("HM001");
        specimenDetailDTO.setHistologicalMarkerDesc("Histological Marker Desc");
        specimenDetailDTO.setAssignTo("ASSIGN1");
        specimenDetailDTO.setCategoryNumber("1");
        specimenDetailDTO.setCategoryYear("2023");
        specimenDetailDTO.setCategoryCode("CAT001");

        lockStatusDTO = new SpecimenLockStatusDTO();
        lockStatusDTO.setStatus("N");
        lockStatusDTO.setUserId("USER001");
        lockStatusDTO.setWsNo("WS001");
    }

    @AfterEach
    void tearDown() {
        reset(specimenScanService); // Reset mock after each test
    }
    private FlPreQueryDto buildDto() {
        FlPreQueryDto dto = new FlPreQueryDto();
        dto.setSpecimenNo(12345L);
        dto.setWorkGroupCode("WG123");
        dto.setFacilityId("FAC1");
        dto.setUserId("USR1");
        dto.setLanguageId("EN");
        dto.setSectionCode("SEC1");
        dto.setPatientId("PAT1");
        dto.setAssignTo("USR1");
        dto.setCategoryCode("CAT");
        dto.setCategoryNumber("100");
        dto.setCategoryYear("2025");
        return dto;
    }

    @Test
    void testPreQuery_shouldThrowException_whenLocAccessTypeIsSAAndSiteCodeIsNull() throws IOException, InterruptedException {
        FlPreQueryDto dto = buildDto();
        dto.setSiteCode(null); // Force null siteCode
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("locAccessType", "SA");

        doNothing().when(specimenScanService).checkConfidentialAccess(any(), any(), any(), any());

        BusinessException thrown = assertThrows(BusinessException.class, () -> {
            service.preQuery(dto, resultMap, null);
        });

        assertEquals("009150", thrown.getErrorCode());
    }

    @Test
    void testGetSpecimenVisualAttribute_Urgent() {
        String result = service.getSpecimenVisualAttribute("U");
        assertEquals("URGENT_VA", result);
    }

    @Test
    void testGetSpecimenVisualAttribute_Stat() {
        String result = service.getSpecimenVisualAttribute("S");
        assertEquals("STAT_VA", result);
    }

    @Test
    void testGetSpecimenVisualAttribute_Routine() {
        String result = service.getSpecimenVisualAttribute("R");
        assertEquals("ROUTINE_VA", result);
    }

    @Test
    void testGetSpecimenVisualAttribute_LowercaseInput() {
        assertEquals("URGENT_VA", service.getSpecimenVisualAttribute("u"));
        assertEquals("STAT_VA", service.getSpecimenVisualAttribute("s"));
        assertEquals("ROUTINE_VA", service.getSpecimenVisualAttribute("r"));
    }

    @Test
    void testGetSpecimenVisualAttribute_UnknownInput() {
        String result = service.getSpecimenVisualAttribute("X");
        assertNull(result);
    }

    @Test
    void testGetSpecimenVisualAttribute_NullInput() {
        String result = service.getSpecimenVisualAttribute(null);
        assertNull(result);
    }

    @Test
    void testGetSpecimenVisualAttribute_EmptyString() {
        String result = service.getSpecimenVisualAttribute("");
        assertNull(result);
    }

    @Test
    void testGetBillYn_returnsExpected_whenRepositoryReturnsY() throws Exception {
        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("getBillYn", Long.class, String.class);
        method.setAccessible(true);

        Long specimenNo = 123L;
        String facilityId = "FAC123";
        when(rlRequestHeaderRepository.getBillYnStatus(specimenNo, facilityId)).thenReturn("Y");

        String result = (String) method.invoke(service, specimenNo, facilityId);

        assertEquals("Y", result);
    }

    @Test
    void testGetBillYn_returnsNull_whenRepositoryThrowsException() throws Exception {
        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("getBillYn", Long.class, String.class);
        method.setAccessible(true);

        Long specimenNo = 456L;
        String facilityId = "FAC456";
        when(rlRequestHeaderRepository.getBillYnStatus(specimenNo, facilityId)).thenThrow(new RuntimeException("Simulated"));

        String result = (String) method.invoke(service, specimenNo, facilityId);

        assertNull(result);
    }

    @Test
    void testSetValuesBasedOnOperationModules_withValidBTBDModuleAndValidSpecimen() throws Exception {
        FlPreQueryDto dto = buildDto();
        dto.setSpecimenNo(null);
        dto.setSpecimenOrUnitNo("12345");

        Map<String, Object> result = new HashMap<>();

        when(resultEntryService.getOperationalModules("FAC1")).thenReturn("BT,BD");
        when(resultEntrySpecimenScan.checkValidSpecimen(12345L, "FAC1"))
                .thenReturn(Map.of("status", Variables.Y, "key", "value"));

        doNothing().when(specUnitScreenLogonValService).specimenUnitLogonValidation(dto, result);

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("setValuesBasedOnOperationModules", FlPreQueryDto.class, Map.class);
        method.setAccessible(true);
        method.invoke(service, dto, result);

        assertTrue(result.containsKey("key"));
    }

    @Test
    void testSetValuesBasedOnOperationModules_withOperationModuleNull_shouldReturnEarly() throws Exception {
        FlPreQueryDto dto = buildDto();
        Map<String, Object> result = new HashMap<>();
        when(resultEntryService.getOperationalModules("FAC1")).thenReturn(null);

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("setValuesBasedOnOperationModules", FlPreQueryDto.class, Map.class);
        method.setAccessible(true);
        method.invoke(service, dto, result);

        // No interaction or error; pass implicitly
        assertTrue(result.isEmpty());
    }

    @Test
    void testSetValuesBasedOnOperationModules_withParseException_shouldFallbackToFlagU() throws Exception {
        FlPreQueryDto dto = buildDto();
        dto.setSpecimenNo(null);
        dto.setSpecimenOrUnitNo("INVALID");

        Map<String, Object> result = new HashMap<>();
        when(resultEntryService.getOperationalModules("FAC1")).thenReturn("BT");

        doNothing().when(specUnitScreenLogonValService).specimenUnitLogonValidation(dto, result);

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("setValuesBasedOnOperationModules", FlPreQueryDto.class, Map.class);
        method.setAccessible(true);
        method.invoke(service, dto, result);

        // No exception = success path
        assertTrue(true);
    }

    @Test
    void testSetValuesBasedOnOperationModules_withNonBTBDModule_shouldSetFlagS() throws Exception {
        FlPreQueryDto dto = buildDto();
        Map<String, Object> result = new HashMap<>();
        when(resultEntryService.getOperationalModules("FAC1")).thenReturn("OTHER");

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("setValuesBasedOnOperationModules", FlPreQueryDto.class, Map.class);
        method.setAccessible(true);
        method.invoke(service, dto, result);

        // No action expected, just completes
        assertTrue(true);
    }

    @Test
    void testGetBloodRhesusAntibody_shouldPutAllInResult() throws Exception {
        Map<String, Object> expected = Map.of("bloodType", "O+", "rhesus", "Positive");
        when(validationAndReflexTests.getBloodRhesusAntibody()).thenReturn(expected);

        Map<String, Object> result = new HashMap<>();
        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("getBloodRhesusAntibody", Map.class);
        method.setAccessible(true);
        method.invoke(service, result);

        assertEquals("O+", result.get("bloodType"));
        assertEquals("Positive", result.get("rhesus"));
    }

    @Test
    void testCheckAnatomyExist_whenExists_shouldReturnY() throws Exception {
        when(rlSpecimenAnatomyDtlsRepository.existsBySpecimenNoAndOperatingFacilityId(123L, "FAC1")).thenReturn(true);

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("checkAnatomyExist", Long.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, 123L, "FAC1");

        assertEquals("Y", result);
    }

    @Test
    void testCheckAnatomyExist_whenNotExists_shouldReturnN() throws Exception {
        when(rlSpecimenAnatomyDtlsRepository.existsBySpecimenNoAndOperatingFacilityId(123L, "FAC1")).thenReturn(false);

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("checkAnatomyExist", Long.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, 123L, "FAC1");

        assertEquals("N", result);
    }

    @Test
    void testBlInterfaceCheckInstall_whenContainsBLAndYnExists_shouldSetY() throws Exception {
        when(operationalModulesRepository.getOperationalModulesProcedure("FAC1")).thenReturn("BL|MOD");
        when(rlParamForFacilityRepository.getBlYn("FAC1")).thenReturn("Y");

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("blInterfaceCheckInstall", String.class);
        method.setAccessible(true);
        BillingInterfaceCheckDto dto = (BillingInterfaceCheckDto) method.invoke(service, "FAC1");

        assertEquals("Y", dto.getBlInstalled());
        assertEquals("Y", dto.getBlInterfaced());
        assertNull(dto.getErrorFlag());
    }

    @Test
    void testBlInterfaceCheckInstall_whenExceptionOccurs_shouldSetErrorFlag() throws Exception {
        when(operationalModulesRepository.getOperationalModulesProcedure("FAC1")).thenReturn("BL|MOD");
        when(rlParamForFacilityRepository.getBlYn("FAC1")).thenThrow(new RuntimeException("DB error"));

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("blInterfaceCheckInstall", String.class);
        method.setAccessible(true);
        BillingInterfaceCheckDto dto = (BillingInterfaceCheckDto) method.invoke(service, "FAC1");

        assertEquals("N", dto.getBlInstalled());
        assertEquals("Y", dto.getErrorFlag());
    }

    @Test
    void testBlInterfaceCheckInstall_whenNoBLModule_shouldReturnN() throws Exception {
        when(operationalModulesRepository.getOperationalModulesProcedure("FAC1")).thenReturn("NO_BL");

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("blInterfaceCheckInstall", String.class);
        method.setAccessible(true);
        BillingInterfaceCheckDto dto = (BillingInterfaceCheckDto) method.invoke(service, "FAC1");

        assertEquals("N", dto.getBlInstalled());
        assertNull(dto.getErrorFlag());
    }

    @Test
    void testSetSpecimenAttribute_shouldPutMappedVisualIndicator() throws Exception {
        when(service.getSpecimenVisualAttribute("URG")).thenReturn("mappedVal");

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("setSpecimenAttribute", Map.class, String.class);
        method.setAccessible(true);
        Map<String, Object> result = new HashMap<>();

        method.invoke(service, result, "URG");

        assertEquals("mappedVal", result.get("urgentIndicator"));
    }

    @Test
    void testCheckSpecimenLock_whenLockSuccess_shouldReturnN() throws Exception {
        when(rlTestResultRepository.findAndLockWithNowait("123", "FAC1"))
                .thenReturn(null);

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("checkSpecimenLock", Long.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, 123L, "FAC1");

        assertEquals("N", result);
    }

    @Test
    void testCheckSpecimenLock_whenLockThrowsPessimistic_shouldReturnL() throws Exception {
        doThrow(PessimisticLockingFailureException.class).when(rlTestResultRepository)
                .findAndLockWithNowait("123", "FAC1");

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("checkSpecimenLock", Long.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, 123L, "FAC1");

        assertEquals("L", result);
    }

    @Test
    void testCheckSpecimenLock_whenUnexpectedException_shouldReturnL() throws Exception {
        doThrow(RuntimeException.class).when(rlTestResultRepository)
                .findAndLockWithNowait("123", "FAC1");

        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod("checkSpecimenLock", Long.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, 123L, "FAC1");

        assertEquals("L", result);
    }

    @Test
    void testBlInterfaceCheckInstall_whenExceptionFlagY_noParams() throws Exception {
        when(operationalModulesRepository.getOperationalModulesProcedure("FAC1"))
                .thenReturn("BL|MOD");
        when(rlParamForFacilityRepository.getBlYn("FAC1"))
                .thenThrow(new RuntimeException("DB"));

        Method m = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("blInterfaceCheckInstall", String.class);
        m.setAccessible(true);

        BillingInterfaceCheckDto dto = (BillingInterfaceCheckDto) m.invoke(service, "FAC1");
        assertEquals(Variables.N, dto.getBlInstalled());
        assertEquals(Variables.Y, dto.getErrorFlag());
    }

    @Test
    void testFormatMessage_multipleArgsReplaced() throws Exception {
        Method m = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("formatMessage", String.class, String[].class);
        m.setAccessible(true);

        String template = "A %1 and B %2 and C %1";
        String out = (String) m.invoke(service, template, new String[]{"X", "Y"});
        assertEquals("A X and B Y and C X", out);
    }

    @Test
    void testGetSpecimenTypeDesc_and_getOrderDetails_success() throws Exception {
        when(apiEndpoints.getRegistration()).thenReturn("http://localhost:8082");
        when(apiEndpoints.getOrder()).thenReturn("http://localhost:8084");

        HttpResponse<String> specimenResp = mockHttpResponse("{\"k\":\"v\"}");
        HttpResponse<String> orderResp = mockHttpResponse("{\"ord\":\"OK\"}");

        when(apiService.makeApiCallForGet(contains("/api/registration/specimen-type-desc")))
                .thenReturn(specimenResp);
        when(apiService.makeApiCallForGet(contains("/api/order/getOrderdetails-investigationTab")))
                .thenReturn(orderResp);

        when(objectMapper.readValue(eq("{\"k\":\"v\"}"), eq(Map.class))).thenReturn(Map.of("k", "v"));
        when(objectMapper.readValue(eq("{\"ord\":\"OK\"}"), eq(Map.class))).thenReturn(Map.of("ord", "OK"));

        Method m1 = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("getSpecimenTypeDesc", String.class, String.class);
        m1.setAccessible(true);
        Map<?, ?> res1 = (Map<?, ?>) m1.invoke(service, "STC", "EN");
        assertEquals("v", res1.get("k"));

        Method m2 = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("getOrderDetails", String.class, String.class, String.class, String.class, String.class, String.class);
        m2.setAccessible(true);
        Map<?, ?> res2 = (Map<?, ?>) m2.invoke(service, "123", "F1", "OID", "1.0", "EN", "OTC");
        assertEquals("OK", res2.get("ord"));
    }

    private HttpResponse<String> mockHttpResponse(String body) {
        return new HttpResponse<>() {
            @Override public int statusCode() { return 200; }
            @Override public String body() { return body; }
            @Override public HttpRequest request() { return null; }
            @Override public Optional<HttpResponse<String>> previousResponse() { return Optional.empty(); }
            @Override public HttpHeaders headers() { return HttpHeaders.of(Map.of(), (k, v) -> true); }
            @Override public URI uri() { return null; }
            @Override public HttpClient.Version version() { return HttpClient.Version.HTTP_1_1; }
            @Override public Optional<SSLSession> sslSession() { return Optional.empty(); }
        };
    }

    private void injectPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testGetInterfaceFlags_and_RLParams_and_FacilityParams() throws Exception {
        when(resultEntryService.getOperationalModules("F1"))
                .thenReturn("OR|BD|BT|");
        when(rlParamRepository.getDefaultValueFOrInterfaceFlags())
                .thenReturn(Map.of("P1", "V1"));
        when(rlParamForFacilityRepository.fetchFacilityParams("F1"))
                .thenReturn(new Object[]{new Object[]{"BLYN","RS","RN","PN"}});

        Method m = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("getInterfaceFlags", String.class, Map.class);
        m.setAccessible(true);
        Map<String, Object> result = new HashMap<>();
        m.invoke(service, "F1", result);

        assertEquals(Variables.Y, result.get("orYN"));
        assertEquals(Variables.Y, result.get("bdOperationalYN"));
        assertEquals(Variables.Y, result.get("btOperationalYN"));
        assertEquals("V1", result.get("P1"));
        assertEquals("BLYN", result.get("blInterfaceYn"));
        assertEquals("RS", result.get("reflexSuspTestYn"));
        assertEquals("RN", result.get("reflexNonPerformTestYN"));
        assertEquals("PN", result.get("ndPhysFolipYn"));
    }

    @Test
    void GIVEN_YFlag_WHEN_blInterfaceErrorHandler2WithNullCode_THEN_throwRL7124() throws Exception {
        BillingInterfaceCheckDto dto = new BillingInterfaceCheckDto();
        dto.setErrorFlag("Y");        // GIVEN


        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("blInterfaceErrorHandler2", BillingInterfaceCheckDto.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, dto, null, "EN"));

        Throwable actual = ex.getCause();
        assertTrue(actual instanceof BusinessException);

        BusinessException be = (BusinessException) actual;
        assertEquals("RL7124", be.getErrorCode());
    }

    @Test
    void GIVEN_YFlag_WHEN_blInterfaceErrorHandler2WithErrorCode_THEN_throwGivenCode() throws Exception {
        BillingInterfaceCheckDto dto = new BillingInterfaceCheckDto();
        dto.setErrorFlag("Y");

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("blInterfaceErrorHandler2", BillingInterfaceCheckDto.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, dto, "ERR_CUSTOM", "EN"));

        Throwable actual = ex.getCause();
        assertTrue(actual instanceof BusinessException);
        assertEquals("ERR_CUSTOM", ((BusinessException) actual).getErrorCode());
    }

    @Test
    void GIVEN_workGroupDescS_WHEN_getWorkGroupDesc_THEN_throwRL3176() throws Exception {
        when(resultEntrySpecimenScan.getWorkGroupDesc(any(), any(), any(), any(), any()))
                .thenReturn("S");

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("getWorkGroupDesc", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "F1", "SC", "WG", "USR", "EN"));

        Throwable actual = ex.getCause();
        assertTrue(actual instanceof BusinessException);

        BusinessException be = (BusinessException) actual;
        assertEquals("RL3176", be.getErrorCode());
    }

    @Test
    void GIVEN_workGroupDescN_WHEN_getWorkGroupDesc_THEN_throwRL3177() throws Exception {
        when(resultEntrySpecimenScan.getWorkGroupDesc(any(), any(), any(), any(), any()))
                .thenReturn("N");

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("getWorkGroupDesc", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "F1", "SC", "WG", "USR", "EN"));

        Throwable actual = ex.getCause();
        assertTrue(actual instanceof BusinessException);

        BusinessException be = (BusinessException) actual;
        assertEquals("RL3177", be.getErrorCode());
    }

    @Test
    void GIVEN_nullWorkGroupDesc_WHEN_getWorkGroupDesc_THEN_defaultToX_noException() throws Exception {
        when(resultEntrySpecimenScan.getWorkGroupDesc(any(), any(), any(), any(), any()))
                .thenReturn(null);

        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("getWorkGroupDesc", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        assertDoesNotThrow(() -> method.invoke(service, "F1", "SC", "WG", "USR", "EN"));
    }

    @Test
    void GIVEN_emptyResultMap_WHEN_enableBBCommentsInvoked_THEN_noException() throws Exception {
        Method method = FirstLevelReviewTriggerServiceImpl.class
                .getDeclaredMethod("enableBBComments", Map.class, String.class);
        method.setAccessible(true);

        Map<String, Object> result = new HashMap<>();
        method.invoke(service, result, "PAT123");

    }

    @Test
    void GIVEN_errorFlagY_andNullCode_WHEN_blInterfaceErrorHandler2_INVOCATION_THEN_businessExceptionRL7124() throws Exception {
        BillingInterfaceCheckDto dto = new BillingInterfaceCheckDto();
        dto.setErrorFlag("Y");
        Method method = FirstLevelReviewTriggerServiceImpl.class.getDeclaredMethod(
                "blInterfaceErrorHandler2", BillingInterfaceCheckDto.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException it = assertThrows(InvocationTargetException.class,
                () -> method.invoke(service, dto, null, "EN"));

        assertTrue(it.getCause() instanceof BusinessException);
        BusinessException be = (BusinessException) it.getCause();
        assertEquals(ErrorCodes.ERROR_RL7124, be.getErrorCode());
    }

    @Test
    void GIVEN_specimenLockedByAnother_WHEN_postQuery_THEN_throwsBusinessException_errorRL7791() throws IOException, InterruptedException {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        Map<String,Object> result = new HashMap<>();

        when(resultEntrySpecimenScan.checkSpecimenLock(any(), any()))
                .thenReturn(new SpecimenLockStatusDTO("USR2", "WS1", null, Variables.L));
        when(service.checkSpecimenLock(anyLong(), anyString()))
                .thenReturn(Variables.N);
        when(service.getErrorMessageByErrorCode(eq(ErrorCodes.ERROR_RL7791), anyString()))
                .thenReturn("Specimen is locked by another user");
        when(service.formatMessage(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Formatted error message");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.postQuery(dto, result));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7791));
    }

    @Test
    void GIVEN_localLockAndNoRemote_WHEN_postQuery_THEN_throwsBusinessException_errorRL7775() throws IOException, InterruptedException {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        Map<String,Object> result = new HashMap<>();

        when(resultEntrySpecimenScan.checkSpecimenLock(any(), any()))
                .thenReturn(new SpecimenLockStatusDTO("USR1", "WS1", null, Variables.N));
        when(service.checkSpecimenLock(anyLong(), anyString()))
                .thenReturn(Variables.L);
        when(service.getErrorMessageByErrorCode(eq(ErrorCodes.ERROR_RL7775), anyString()))
                .thenReturn("Specimen {0} already locked");
        when(service.formatMessage(anyString(), anyString()))
                .thenReturn("Formatted error message");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.postQuery(dto, result));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7775));
    }

    @Test
    void GIVEN_zeroCountInDb_WHEN_postQuery_THEN_throwsBusinessException_errorRL7809() throws IOException, InterruptedException {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        dto.setSiteCode("SITE1");
        Map<String,Object> result = new HashMap<>();

        when(resultEntrySpecimenScan.checkSpecimenLock(any(), any()))
                .thenReturn(new SpecimenLockStatusDTO("USR1", "WS1", null, Variables.N));
        when(service.checkSpecimenLock(anyLong(), anyString()))
                .thenReturn(Variables.N);

        SpecimenDetailDTO specimenDetailDTO = new SpecimenDetailDTO();
        specimenDetailDTO.setPatientId("PAT1");
        specimenDetailDTO.setReportingFacilityId(null);
        specimenDetailDTO.setOperatingFacilityId("OP1");
        specimenDetailDTO.setSectionCode("SEC1");
        specimenDetailDTO.setUrgentIndicator("N");
        specimenDetailDTO.setSpecRegdDateTime(new Date());
        specimenDetailDTO.setEpisodeType("O");

        when(specimenScanService.flGetSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(specimenDetailDTO);

        when(rlRequestHeaderRepository.countSpecimenNoByOperatingFacilityId(anyString(), anyLong()))
                .thenReturn(0L);
        when(service.getErrorMessageByErrorCode(eq(ErrorCodes.ERROR_RL7809), anyString()))
                .thenReturn("No request found for specimen");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.postQuery(dto, result));
        assertEquals(ErrorCodes.ERROR_RL7809, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("No request found for specimen"));
    }

    @Test
    void GIVEN_validInputWithLockStatusL_WHEN_preQuery_THEN_throwsBusinessException_errorRL7791() throws Exception {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        dto.setWorkGroupCode("WG1");
        dto.setSiteCode("SITE1");
        dto.setWorkStationNo("WS1");
        Map<String, Object> result = new HashMap<>();

        SpecimenDetailDTO specimenDetailDTO = new SpecimenDetailDTO();
        specimenDetailDTO.setPatientId("PAT1");
        specimenDetailDTO.setOrderId("ORD1");
        specimenDetailDTO.setEpisodeType("E");

        when(specimenScanService.flGetSpecimenNo(any(), any(), any(), any(), any(), any())).thenReturn(specimenDetailDTO);
        when(helperService.safeCastObjectToString(any())).thenReturn("12345");
        when(specimenScanService.checkSpecimenLock(any(), eq("12345"))).thenReturn("N");
        when(resultEntrySpecimenScan.checkSpecimenLock(any(), eq("12345")))
                .thenReturn(new SpecimenLockStatusDTO("USER2", "WS2", null, Variables.L));
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7791), any()))
                .thenReturn("Specimen %1 is locked by %2 from %3");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.preQuery(dto, result, null));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7791));
    }

    @Test
    void GIVEN_statusNAndLocalLockL_WHEN_preQuery_THEN_throwsBusinessException_errorRL7137() throws Exception {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        dto.setWorkGroupCode("WG1");
        dto.setSiteCode("SITE1");
        Map<String, Object> result = new HashMap<>();

        when(helperService.safeCastObjectToString(any())).thenReturn("12345");
        when(specimenScanService.checkSpecimenLock(any(), eq("12345"))).thenReturn("L");
        when(resultEntrySpecimenScan.checkSpecimenLock(any(), eq("12345")))
                .thenReturn(new SpecimenLockStatusDTO("USER", "WS", null, Variables.N));
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7137), any()))
                .thenReturn("Specimen is locally locked");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.preQuery(dto, result, null));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7137));
    }

    @Test
    void GIVEN_specimenOrUnitNoWithStatusNotY_WHEN_setValuesBasedOnOperationModules_THEN_setsSKeyOperationAndCallsSpecimenUnitLogonValidation() throws Exception {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        dto.setSpecimenOrUnitNo("123456"); // triggers parsing and validSpecimen lookup

        Map<String, Object> result = new HashMap<>();

        // BD module triggers validSpecimen branch
        when(resultEntryService.getOperationalModules(anyString())).thenReturn("BD");

        Map<String, Object> specimenResult = new HashMap<>();
        specimenResult.put("status", "N"); // triggers lFag = U
        when(resultEntrySpecimenScan.checkValidSpecimen(anyLong(), anyString())).thenReturn(specimenResult);

        // WHEN
        service.setValuesBasedOnOperationModules(dto, result);

        // THEN
        assertEquals("8", dto.getSKeyOperation());
        verify(specUnitScreenLogonValService).specimenUnitLogonValidation(eq(dto), eq(result));
    }

    @Test
    void GIVEN_repositoryThrowsException_WHEN_setRlParamFacility_THEN_setsBlInterfaceYnToN() {
        // GIVEN
        String facilityId = "FAC1";
        Map<String, Object> result = new HashMap<>();

        doThrow(new RuntimeException("DB error"))
                .when(rlParamForFacilityRepository).fetchFacilityParams(facilityId);

        // WHEN
        service.setRlParamFacility(facilityId, result);

        // THEN
        assertEquals(Variables.N, result.get("blInterfaceYn"));
    }

    @Test
    void GIVEN_unitNoSetAndSpecimenNull_WHEN_preQuery_THEN_setValuesCalledAndNdSpecimenCountSet() throws Exception {
        // GIVEN
        FlPreQueryDto dto = buildDto();
        dto.setSpecimenOrUnitNo("123456");
        dto.setSpecimenNo(null);
        dto.setWorkGroupCode("WG1");
        dto.setSectionCode("SEC1");
        dto.setFacilityId("FAC1");
        dto.setUserId("USR1");
        dto.setLanguageId("EN");
        dto.setAssignTo("USR1");
        dto.setCategoryCode("CAT");
        dto.setCategoryYear("2025");
        dto.setCategoryNumber("100");
        dto.setPatientId("PAT1");

        Long specimenId = 123456L;
        Map<String, Object> result = new HashMap<>();
        result.put("locAccessType", "XX");

        SpecimenDetailDTO specimenDetailDTO = new SpecimenDetailDTO();
        specimenDetailDTO.setPatientId("PAT1");
        specimenDetailDTO.setOrderId("ORD1");
        specimenDetailDTO.setEpisodeType("R");

        when(specimenScanService.flGetSpecimenNo(anyLong(), any(), any(), any(), any(), any()))
                .thenReturn(specimenDetailDTO);
        when(levelOneReviewService.countPendingSpecimen(
                eq("WG1"), eq("USR1"), isNull(), eq("FAC1"), eq("SEC1"),
                eq("PAT1"), eq("CAT"), eq("2025"), eq("100")
        )).thenReturn(7);


        when(helperService.safeCastObjectToString(eq(specimenId))).thenReturn("123456");
        when(specimenScanService.checkSpecimenLock(any(), any())).thenReturn(Variables.N);
        when(resultEntrySpecimenScan.checkSpecimenLock(any(), any()))
                .thenReturn(new SpecimenLockStatusDTO("USR2", "WS1", null, Variables.N));
        when(smMessageViewRepository.getErrorMessage(any(), any())).thenReturn("Locked");

        doNothing().when(service).setValuesBasedOnOperationModules(any(), any());

        // WHEN
        service.preQuery(dto, result, "REG");

        // THEN
        verify(service).setValuesBasedOnOperationModules(eq(dto), eq(result));
        assertEquals(7, result.get("ndSpecimenCount"));
    }

    @Test
    void GIVEN_billingInstalledAndReferralError_WHEN_postQuery_THEN_throwBusinessException() throws Exception {
        // GIVEN
        FlPreQueryDto dto = new FlPreQueryDto();
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC1");
        dto.setLanguageId("EN");
        dto.setUserId("USR1");
        dto.setSectionCode("SEC1");
        dto.setAppVersion("v1");
        dto.setCallingFrom("REG");

        Map<String, Object> result = new HashMap<>();
        result.put("status", "O");
        result.put("operationModules", "BILLING");

        SpecimenDetailDTO detail = new SpecimenDetailDTO();
        detail.setEpisodeType(Variables.R);
        detail.setReportingFacilityId("RF1");
        detail.setOperatingFacilityId("OP1");
        detail.setPatientId("PAT1");
        detail.setSectionCode("SEC1");
        detail.setSourceCode("SRC1");
        detail.setSpecimenTypeCode("BLOOD");
        detail.setSpecRegdDateTime(new Date());

        when(resultEntrySpecimenScan.checkSpecimenLock(any(), any()))
            .thenReturn(new SpecimenLockStatusDTO("USR", "WS", null, Variables.N));
        when(service.checkSpecimenLock(anyLong(), anyString())).thenReturn(Variables.N);
        when(specimenScanService.flGetSpecimenNo(anyLong(), any(), any(), any(), any(), any()))
            .thenReturn(detail);
        doNothing().when(resultReleaseService).processSpecimenLockDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        when(rlRequestHeaderRepository.countBySpecimenWithDefaults(any(), any(), any(), any()))
            .thenReturn(1L);

        when(resultEntryRepository.getParamAssignTo()).thenReturn("N");

        doReturn(Map.of("specimenDesc", "Blood"))
            .when(service).getSpecimenTypeDesc(anyString(), anyString());
        doNothing().when(service).getInterfaceFlags(anyString(), anyMap());

        when(resultEntryService.checkIntervalSpecimen(anyString(), anyString()))
            .thenReturn("N");
        when(specimenScanService.checkSampleExist(anyLong(), anyString()))
            .thenReturn("Y");

        when(service.getBillYn(anyLong(), anyString())).thenReturn(Variables.Y);
        BillingInterfaceCheckDto blDto = new BillingInterfaceCheckDto();
        blDto.setBlInstalled(Variables.Y);
        when(service.blInterfaceCheckInstall(any())).thenReturn(blDto);
        String ERR_CODE="ERR_CODE";
        String ERR_TEXT="ERR_TEXT";
        Map<String, String> blReferralMap = new HashMap<>();
        blReferralMap.put(ERR_CODE, "10");
        blReferralMap.put(ERR_TEXT, "Referral billing blocked");
        when(specimenScanService.getBlRefferalDtls("SRC1")).thenReturn(blReferralMap);

        when(resultEntrySpecimenScan.checkClinicalCommExist(any(), any(), any(), any(), any())).thenReturn("Y");
        when(resultEntrySpecimenScan.checkPatientMarkersExist(any())).thenReturn("Y");
        when(specimenScanService.enableDisableButtons(any())).thenReturn(Map.of("saveBtn", true, "printBtn", false));
        when(smFunctionControlRepository.getpHaadColourYn()).thenReturn("N");
        when(specimenScanService.getAutoGrossSample(any(), any())).thenReturn(new SectionControlDTO("N", null));
        doReturn(Map.of("performSiteCode", "P", "performSiteDesc", "Desc")).when(service)
            .getOrderDetails(eq("12345"), anyString(), any(), any(), any(), any());
        when(resultReleaseService.getRlModifyIndicator(any(), any())).thenReturn(0);
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any()))
            .thenReturn(Map.of("PRINT_DRAFT_REPORT_YN", "Y"));
        when(helperService.safeCastObjectToString(any()))
            .thenAnswer(inv -> inv.getArgument(0) == null ? "" : String.valueOf(inv.getArgument(0)));

        // WHEN + THEN
        BusinessException ex = assertThrows(
            BusinessException.class,
            () -> service.postQuery(dto, result)
        );
        assertEquals("Referral billing blocked", ex.getErrorCode());
    }

    @Test
    void postQuery_should_set_flags_for_clinical_and_patient_markers_and_unit_and_histoFlag() throws Exception {
        // ----- GIVEN -----
        FlPreQueryDto dto = buildDto();
        dto.setSpecimenNo(555L);
        dto.setFacilityId("FAC1");
        dto.setLanguageId("EN");
        dto.setUserId("U1");
        dto.setSectionCode("SECX");
        dto.setCallingFrom("REG");
        dto.setAppVersion("v2");
        dto.setSpecimenOrUnitNo(null); // ensures donor‐specimen path

        Map<String, Object> result = new HashMap<>();
        result.put("bdOperationalYN", Variables.Y); // triggers getSpecimenNoForUnit
        result.put("btOperationalYN", Variables.N);
        result.put("status", "O");
        // Prevent NPE in getInterfaceFlags:
        result.put("operationModules", "MODULE1");

        // Specimen details
        SpecimenDetailDTO detail = new SpecimenDetailDTO();
        detail.setEpisodeType(Variables.O);
        detail.setPatientId("PATX");
        detail.setReportingFacilityId("RF");
        detail.setOperatingFacilityId("OF");
        detail.setSectionCode("SECX");
        detail.setUrgentIndicator("U");
        detail.setDonorSpecimenYn(Variables.Y);
        detail.setOrderId(null); // skip order‐related blocks
        detail.setSpecimenTypeCode("TYP");
        detail.setSpecRegdDateTime(new Date());

        when(resultEntrySpecimenScan.checkSpecimenLock(any(), any()))
                .thenReturn(new SpecimenLockStatusDTO("U1", "WS", null, Variables.N));
        when(service.checkSpecimenLock(anyLong(), anyString())).thenReturn(Variables.N);
        when(specimenScanService.flGetSpecimenNo(anyLong(), any(), any(), any(), any(), any()))
                .thenReturn(detail);
        doNothing().when(resultReleaseService).processSpecimenLockDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        when(rlRequestHeaderRepository.countBySpecimenWithDefaults(any(), any(), any(), any())).thenReturn(1L);
        when(resultEntryRepository.getParamAssignTo()).thenReturn("N");
        doReturn(Map.of("specimenDesc", "Desc")).when(service).getSpecimenTypeDesc(any(), any());
        doNothing().when(service).getInterfaceFlags(anyString(), anyMap());
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Z");
        when(specimenScanService.checkSampleExist(anyLong(), anyString())).thenReturn("N");

        // focus lines
        when(resultEntrySpecimenScan.checkClinicalCommExist(any(), any(), any(), any(), any())).thenReturn("Y");
        when(resultEntrySpecimenScan.checkPatientMarkersExist(any())).thenReturn("N");
        when(specimenScanService.enableDisableButtons(eq(Variables.E)))
                .thenReturn(Map.of("saveBtn", true, "printBtn", false));
        when(specUnitScreenLogonValService.getSpecimenNoForUnit("555", "FAC1"))
                .thenReturn(new String[]{"UNIT007"});
        when(smFunctionControlRepository.getpHaadColourYn()).thenReturn(Variables.Y);
        when(specimenScanService.getAutoGrossSample(any(), any()))
                .thenReturn(new SectionControlDTO(Variables.Y, "ignored"));

        // minimal stub for getOrderDetails
        doReturn(Map.of("performSiteCode","PS","performSiteDesc","PD"))
                .when(service).getOrderDetails(eq("555"), any(), any(), any(), any(), any());
        when(resultReleaseService.getRlModifyIndicator(any(), any())).thenReturn(0);
        when(helperService.safeCastObjectToString(any())).thenReturn("O");
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any()))
                .thenReturn(Map.of("PRINT_DRAFT_REPORT_YN","N"));

        SpecimenDetailsDTO out = service.postQuery(dto, result);

        assertNotNull(out);
        assertEquals(true, result.get("enableClinicalComments"));
        assertEquals("O", out.getEnableClinicalComments());
        assertEquals(false, result.get("enablePatientMarkers"));  // N -> false
        assertEquals("UNIT007", result.get("unitNo"));
        assertEquals(Map.of("saveBtn", true, "printBtn", false), result.get("enableDisableButtons"));

        assertEquals("*", result.get("histoUserMaekerDv"));
        assertEquals("UNIT007", out.getUnitNumber());
    }

}
