package com.result.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.dto.OrderDetailsDTO;
import com.emlis.common.repository.SectionCodeRepository;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.AlertBoxDTO;
import com.result.dto.SpecimenDetailDTO;
import com.result.dto.SpecimenLockStatusDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.*;
import com.result.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TriggerServiceImplTest {

    @Spy
    @InjectMocks
    private TriggerServiceImpl service;

    @Mock
    private SpecimenScanService specimenScanService;
    @Mock
    private SmMessageViewRepository smMessageViewRepository;
    @Mock
    private SectionCodeRepository sectionCodeRepository;
    @Mock
    private ResultEntrySpecimenScan resultEntrySpecimenScan;
    @Mock
    private OperationalModulesRepository operationalModulesRepository;
    @Mock
    private RlParamRepository rlParamRepository;
    @Mock
    private ViewPrintDraftCopyService viewPrintDraftCopyService;
    @Mock
    private RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
    @Mock
    private ApiService apiService;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private HelperService helperService;
    @Mock
    private ResultReleaseService resultReleaseService;
    private static final String FID="F001", UID="U001", PSC="P001", LANG="EN", SPEC="1234", sectionCode="SC01";
    private final String facilityId = "F1", userId = "U1", languageId = "EN", specimenNo = "123";
    String patientId = "PAT123";
    String encounterId = "ENC456";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TriggerServiceImpl(
                specimenScanService, smMessageViewRepository, sectionCodeRepository, resultEntrySpecimenScan,
                operationalModulesRepository, viewPrintDraftCopyService, rlResultNotifyCodeLangVwRepository,
                apiService, new ObjectMapper(), apiEndpoints, helperService, resultReleaseService
        );
    }
    @Test
    void GIVEN_validSpecimenNo_WHEN_getSectionCodeBySpecimen_THEN_returnSectionCode() {
        when(sectionCodeRepository.getSectionCode("12")).thenReturn("SC01");
        String result = service.getSectionCodeBySpecimen(1234L, "EN");
        assertEquals("SC01", result);
    }

    @Test
    void GIVEN_shortSpecimenNo_WHEN_getSectionCodeBySpecimen_THEN_throwBusinessException() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, "EN")).thenReturn("Invalid specimen");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.getSectionCodeBySpecimen(4L, "EN");
        });

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1078));
    }

    @Test
    void GIVEN_unknownPrefix_WHEN_getSectionCodeBySpecimen_THEN_throwBusinessException() {
        when(sectionCodeRepository.getSectionCode("99")).thenReturn(null);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, "EN")).thenReturn("Not found");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.getSectionCodeBySpecimen(99L, "EN");
        });

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1078));
    }

    @Test
    void GIVEN_statusZ_WHEN_postQuery_THEN_throwBusinessException() throws Exception {
        // GIVEN
        String specimenNo = "1234";
        String facilityId = "F001";
        String userId = "U001";
        String languageId = "EN";
        String sectionCode = "SC01";
        String performSiteCode = "PS01";

        when(sectionCodeRepository.getSectionCode("12")).thenReturn(sectionCode);
        when(service.getSectionCodeBySpecimen(Long.parseLong(specimenNo), languageId)).thenReturn(sectionCode);
        when(specimenScanService.getSiteDescription(any(), any(), any(), any(), any()))
                .thenReturn(Map.of("vStat", "Z"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6033, languageId))
                .thenReturn("Invalid Site");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.postQuery(facilityId, userId, performSiteCode, languageId, specimenNo, CommonVariables.DEFAULT_WS_NO));
        assertTrue(ex.getExceptionMessage().contains("Invalid Site"));
    }

    private void setupCommonMocks(String ndLocType, Consumer<SpecimenDetailDTO> dtoUpdater) throws Exception {
        when(sectionCodeRepository.getSectionCode("12")).thenReturn(sectionCode);
        doNothing().when(specimenScanService).checkConfidentialAccess(anyLong(),eq(FID),eq(UID),eq(LANG));
        when(operationalModulesRepository.getOperationalModulesProcedure(FID)).thenReturn("BD");
        Map<String,Object> valid = Map.of("status","Y");
        when(resultEntrySpecimenScan.checkValidSpecimen(Long.parseLong(SPEC),FID)).thenReturn(valid);
        when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> resp = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(any())).thenReturn(resp);
        when(resp.body()).thenReturn(ndLocType);
        SpecimenDetailDTO dto = new SpecimenDetailDTO();
        dtoUpdater.accept(dto);
        when(specimenScanService.getSpecimenNo(any(),eq(FID),eq(UID),eq(sectionCode),eq(PSC))).thenReturn(dto);
    }

    @SuppressWarnings("unchecked")
    private List<String> getAlertCodes(Map<String, Object> result) {
        return ((List<AlertBoxDTO>) result.get("alertBox"))
                .stream()
                .map(AlertBoxDTO::getCode)
                .toList();
    }

    @Test
    void GIVEN_siteStatusNotZ_WHEN_postQuery_THEN_success() throws Exception {
        String specimenNo = "1234";
        String facilityId = "F001";
        String userId = "U001";
        String languageId = "EN";
        String sectionCode = "SC01";
        String performSiteCode = "PS01";

        when(sectionCodeRepository.getSectionCode("12")).thenReturn(sectionCode);
        when(service.getSectionCodeBySpecimen(1234L, languageId)).thenReturn(sectionCode);

        when(specimenScanService.getSiteDescription(eq(facilityId), eq(languageId), eq(sectionCode), eq(performSiteCode), eq(userId)))
                .thenReturn(Map.of("vStat", "Y"));

        SpecimenDetailDTO dto = new SpecimenDetailDTO();
        dto.setStatus("Y");
        dto.setRegDateTime(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse("2025-06-19T10:00:00"));
        dto.setPatientId("PID001");
        when(specimenScanService.getSpecimenNo(1234L, facilityId, userId, sectionCode, performSiteCode))
                .thenReturn(dto);

        when(resultEntrySpecimenScan.blInterfaceErrorHandler2(facilityId, languageId))
                .thenReturn(Map.of("err", "none"));
        when(resultEntrySpecimenScan.checkClinicalCommExist(1234L, facilityId, "", "", ""))
                .thenReturn("N");
        when(resultEntrySpecimenScan.checkPatientMarkersExist("patientId"))
                .thenReturn("N");

        String patientId = "PID001";
        doNothing().when(resultReleaseService).processSpecimenLockDetails(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString()
        );


        Map<String, Object> result = service.postQuery(facilityId, userId, performSiteCode, languageId, specimenNo, CommonVariables.DEFAULT_WS_NO);

        assertEquals(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse("2025-06-19T10:00:00"), result.get("registaredDate"));
        assertEquals(sectionCode, result.get("sectionCode"));
    }

    @Test
    void GIVEN_specimenStatusN_WHEN_postQuery_THEN_throwRL1078() throws Exception {
        // GIVEN
        String specimenNo = "5678";
        String facilityId = "F002";
        String userId = "U002";
        String languageId = "EN";
        String sectionCode = "SC02";
        String performSiteCode = "PS02";

        when(sectionCodeRepository.getSectionCode("56")).thenReturn(sectionCode);
        when(service.getSectionCodeBySpecimen(5678L, languageId)).thenReturn(sectionCode);

        when(specimenScanService.getSiteDescription(any(), any(), any(), any(), any()))
                .thenReturn(Map.of("vStat", "Y")); // bypass Z check

        SpecimenDetailDTO dto = new SpecimenDetailDTO();
        dto.setStatus("N"); // should trigger exception
        when(specimenScanService.getSpecimenNo(5678L, facilityId, userId, sectionCode, performSiteCode))
                .thenReturn(dto);

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId))
                .thenReturn("Invalid specimen");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.postQuery(facilityId, userId, performSiteCode, languageId, specimenNo, CommonVariables.DEFAULT_WS_NO));
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1078));
    }

    @Test
    void testPreQuery_SuccessfulFlow() throws Exception {
        // Arrange
        String facilityId = "1";
        String userId = "user";
        String performSiteCode = "site";
        String languageId = "en";
        String specimenNo = "12345";
        String workGroupCode = "wg";
        String requestFlag = "flag";
        String sectionCode = "SC";
        String operationalModules = "BD";
        String ndLocAccessType = "NA";
        String histologicalMarkerCode = "HMC";
        String histologicalMarkerDesc = "desc";
        String failedStatus = "R";
        int specimenToBeVerified = 1;
        String statusLock = "N";
        String lStat = "X";

        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("error");
        lenient().when(operationalModulesRepository.getOperationalModulesProcedure(anyString())).thenReturn(operationalModules);
        lenient().when(resultEntrySpecimenScan.checkValidSpecimen(anyLong(), anyString())).thenReturn(Map.of("status", Variables.Y));
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn(ndLocAccessType);
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        lenient().when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        lenient().when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        lenient().when(specimenDetailDTO.getCancelled()).thenReturn("N");
        lenient().when(specimenDetailDTO.getOrderId()).thenReturn("OID");
        OrderDetailsDTO orderDetailsDTO = mock(OrderDetailsDTO.class);
        lenient().when(specimenScanService.getOrderDetails(any())).thenReturn(orderDetailsDTO);
        lenient().when(orderDetailsDTO.getOrderStatus()).thenReturn("OS");
        lenient().when(specimenScanService.checkOrderStatusType(anyString())).thenReturn(new String[]{"A", "Y"});
        lenient().when(specimenScanService.getOrderCodesHdr(anyString())).thenReturn("A");
        lenient().when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn(histologicalMarkerCode);
        lenient().when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn(histologicalMarkerDesc);
        lenient().when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        lenient().when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        lenient().when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn(failedStatus);
        lenient().when(specimenScanService.checkSpecimenToBeVerified(anyLong(), anyString())).thenReturn(specimenToBeVerified);
        lenient().when(specimenScanService.checkSpecimenLock(anyString(), anyString())).thenReturn(statusLock);
        SpecimenLockStatusDTO lockStatusDTO = mock(SpecimenLockStatusDTO.class);
        lenient().when(lockStatusDTO.getStatus()).thenReturn("N");
        lenient().when(resultEntrySpecimenScan.checkSpecimenLock(anyString(), anyString())).thenReturn(lockStatusDTO);
        lenient().when(resultEntrySpecimenScan.getWorkGroupDesc(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(lStat);

        // Act
        Map<String, Object> result = service.preQuery(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, requestFlag, "WS01");

        // Assert
        assertNotNull(result);
        assertEquals(specimenNo, result.get("specimenNo"));
        assertEquals(facilityId, result.get("facilityId"));
        assertEquals(userId, result.get("userId"));
        assertEquals(sectionCode, result.get("sectionCode"));
        assertEquals(performSiteCode, result.get("performSiteCode"));
        assertEquals(languageId, result.get("languageId"));
        assertEquals("PID", result.get("patientId"));
        assertEquals("OID", result.get("orderId"));
        assertEquals("EPI", result.get("episodeType"));
        assertEquals(histologicalMarkerCode, result.get("histologicalMarkerCode"));
        assertEquals(histologicalMarkerDesc, result.get("histologicalMarkerDesc"));
    }


    @Test
    void testPreQuery_InvalidSpecimenNo_ThrowsException() {
        // Arrange
        String specimenNo = "abc";
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", "en", specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }

    @Test
    void testPreQuery_NullPerformSiteCode_ThrowsException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("error");
        when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("SA");
        // Remove the unnecessary stubbing below:
        // when(specimenScanService.getSpecimenNo(...)).thenReturn(...);

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", null, "en", specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }


    @Test
    void testPreQuery_OrderCodesHdr_X_AddsAlertBox() throws Exception {
        // Arrange
        String facilityId = "1";
        String userId = "user";
        String performSiteCode = "site";
        String languageId = "en";
        String specimenNo = "12345";
        String workGroupCode = "wg";
        String requestFlag = "flag";
        String sectionCode = "SC";
        String operationalModules = "BD";
        String ndLocAccessType = "NA";
        String failedStatus = "R";
        int specimenToBeVerified = 1;
        String statusLock = "N";
        String lStat = "X";

        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("error");
        lenient().when(operationalModulesRepository.getOperationalModulesProcedure(anyString())).thenReturn(operationalModules);
        lenient().when(resultEntrySpecimenScan.checkValidSpecimen(anyLong(), anyString())).thenReturn(Map.of("status", Variables.Y));
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn(ndLocAccessType);
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        lenient().when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        lenient().when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        lenient().when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn("OID");
        OrderDetailsDTO orderDetailsDTO = mock(OrderDetailsDTO.class);
        when(specimenScanService.getOrderDetails(any())).thenReturn(orderDetailsDTO);
        when(orderDetailsDTO.getOrderStatus()).thenReturn("OS");
        when(specimenScanService.checkOrderStatusType(anyString())).thenReturn(new String[]{"A", "Y"});
        when(specimenScanService.getOrderCodesHdr(anyString())).thenReturn("X"); // <--- This triggers the "X" branch
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn(failedStatus);
        when(specimenScanService.checkSpecimenToBeVerified(anyLong(), anyString())).thenReturn(specimenToBeVerified);
        when(specimenScanService.checkSpecimenLock(anyString(), anyString())).thenReturn(statusLock);
        SpecimenLockStatusDTO lockStatusDTO = mock(SpecimenLockStatusDTO.class);
        when(lockStatusDTO.getStatus()).thenReturn("N");
        when(resultEntrySpecimenScan.checkSpecimenLock(anyString(), anyString())).thenReturn(lockStatusDTO);
        when(resultEntrySpecimenScan.getWorkGroupDesc(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(lStat);

        // Act
        Map<String, Object> result = service.preQuery(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, requestFlag, "WS01");

        // Assert
        assertNotNull(result);
        assertTrue(result.containsKey("orderCancelledAlert"));
        AlertBoxDTO alertBox = (AlertBoxDTO) result.get("orderCancelledAlert");
        assertEquals(ErrorCodes.ERROR_RL7161, alertBox.getCode());

    }

    @Test
    void testPreQuery_OrderCodesHdr_C_AddsTwoAlertBoxes() throws Exception {
        // Arrange
        String facilityId = "1";
        String userId = "user";
        String performSiteCode = "site";
        String languageId = "en";
        String specimenNo = "12345";
        String workGroupCode = "wg";
        String requestFlag = "flag";
        String sectionCode = "SC";
        String operationalModules = "BD";
        String ndLocAccessType = "NA";
        String failedStatus = "R";
        int specimenToBeVerified = 1;
        String statusLock = "N";
        String lStat = "X";

        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("error");
        lenient().when(operationalModulesRepository.getOperationalModulesProcedure(anyString())).thenReturn(operationalModules);
        lenient().when(resultEntrySpecimenScan.checkValidSpecimen(anyLong(), anyString())).thenReturn(Map.of("status", Variables.Y));
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn(ndLocAccessType);
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        lenient().when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        lenient().when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        lenient().when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn("OID");
        OrderDetailsDTO orderDetailsDTO = mock(OrderDetailsDTO.class);
        when(specimenScanService.getOrderDetails(any())).thenReturn(orderDetailsDTO);
        when(orderDetailsDTO.getOrderStatus()).thenReturn("OS");
        when(specimenScanService.checkOrderStatusType(anyString())).thenReturn(new String[]{"A", "Y"});
        when(specimenScanService.getOrderCodesHdr(anyString())).thenReturn("C"); // <--- This triggers the "C" branch
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn(failedStatus);
        when(specimenScanService.checkSpecimenToBeVerified(anyLong(), anyString())).thenReturn(specimenToBeVerified);
        when(specimenScanService.checkSpecimenLock(anyString(), anyString())).thenReturn(statusLock);
        SpecimenLockStatusDTO lockStatusDTO = mock(SpecimenLockStatusDTO.class);
        when(lockStatusDTO.getStatus()).thenReturn("N");
        when(resultEntrySpecimenScan.checkSpecimenLock(anyString(), anyString())).thenReturn(lockStatusDTO);
        when(resultEntrySpecimenScan.getWorkGroupDesc(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(lStat);

        // Act
        Map<String, Object> result = service.preQuery(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, requestFlag, "WS01");

        // Assert
        assertNotNull(result);
        assertTrue(result.containsKey("orderCompletedAlert"));
        AlertBoxDTO completeAlertBox = (AlertBoxDTO) result.get("orderCompletedAlert");
        assertEquals(ErrorCodes.ERROR_RL7173, completeAlertBox.getCode());

        // Second alert box
        assertTrue(result.containsKey("alert"));
        AlertBoxDTO releaseAlertBox = (AlertBoxDTO) result.get("alert");
        assertEquals("true", releaseAlertBox.getCode());
    }

    @Test
    void testPreQuery_SpecimenLockedAndRequestFlagNull_ThrowsBusinessException() throws Exception {
        // Arrange
        String facilityId = "1";
        String userId = "user";
        String performSiteCode = "site";
        String languageId = "en";
        String specimenNo = "12345";
        String workGroupCode = "wg";
        String requestFlag = null;
        String sectionCode = "SC";
        String ndLocAccessType = "NA";
        String failedStatus = "R";
        int specimenToBeVerified = 1;
        String statusLock = "N";

        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn(ndLocAccessType);
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        lenient().when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        lenient().when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        lenient().when(specimenDetailDTO.getCancelled()).thenReturn("N");
        lenient().when(specimenDetailDTO.getOrderId()).thenReturn("OID");
        lenient().when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        lenient().when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        lenient().when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        lenient().when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        lenient().when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn(failedStatus);
        lenient().when(specimenScanService.checkSpecimenToBeVerified(anyLong(), anyString())).thenReturn(specimenToBeVerified);
        lenient().when(specimenScanService.checkSpecimenLock(anyString(), anyString())).thenReturn(statusLock);

        // Set up the lockCheckNew to return Variables.L and a userId
        SpecimenLockStatusDTO lockStatusDTO = mock(SpecimenLockStatusDTO.class);
        when(lockStatusDTO.getStatus()).thenReturn(Variables.L);
        when(lockStatusDTO.getUserId()).thenReturn("lockedUser");
        when(resultEntrySpecimenScan.checkSpecimenLock(anyString(), anyString())).thenReturn(lockStatusDTO);

        // For the error message and machine name
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7791), anyString())).thenReturn("error %1 %2 %3");

        // Fix for NPE: stub getOrderDetails and related calls
        OrderDetailsDTO orderDetailsDTO = mock(OrderDetailsDTO.class);
        when(specimenScanService.getOrderDetails(any())).thenReturn(orderDetailsDTO);
        when(orderDetailsDTO.getOrderStatus()).thenReturn("OS");
        when(specimenScanService.checkOrderStatusType(anyString())).thenReturn(new String[]{"A", "Y"});
        when(specimenScanService.getOrderCodesHdr(anyString())).thenReturn("A");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, requestFlag, "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
        assertTrue(ex.getExceptionMessage().contains(specimenNo));
        assertTrue(ex.getExceptionMessage().contains("lockedUser"));
    }


    //========================
    @Test
    void testPreQuery_SpecimenStatusN_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.N);
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL1078), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }

    @Test
    void testPreQuery_SpecimenCancelledY_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn(Variables.Y);
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3235), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }


    @Test
    void testPreQuery_OrderStatusTypeN_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn("OID");
        OrderDetailsDTO orderDetailsDTO = mock(OrderDetailsDTO.class);
        when(specimenScanService.getOrderDetails(any())).thenReturn(orderDetailsDTO);
        when(orderDetailsDTO.getOrderStatus()).thenReturn("OS");
        when(specimenScanService.checkOrderStatusType(anyString())).thenReturn(new String[]{"A", "N"});
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3244), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }

    @Test
    void testPreQuery_FailedStatusT_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn(null);
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn("T");
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3186), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }

    @Test
    void testPreQuery_FailedStatusA_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn(null);
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn("A");
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3187), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }

    @Test
    void testPreQuery_FailedStatusN_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn(null);
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn("N");
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3188), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }


    @Test
    void testPreQuery_SpecimenToBeVerifiedZero_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn(null);
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn("R");
        when(specimenScanService.checkSpecimenToBeVerified(anyLong(), anyString())).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3173), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }

    @Test
    void testPreQuery_LockCheckNewN_StatusLockL_ThrowsBusinessException() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String sectionCode = "SC";
        String languageId = "en";
        lenient().when(sectionCodeRepository.getSectionCode(anyString())).thenReturn(sectionCode);
        lenient().when(apiEndpoints.getOrder()).thenReturn("http://order");
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("NA");
        SpecimenDetailDTO specimenDetailDTO = mock(SpecimenDetailDTO.class);
        when(specimenScanService.getSpecimenNo(anyLong(), anyString(), anyString(), anyString(), anyString())).thenReturn(specimenDetailDTO);
        when(specimenDetailDTO.getStatus()).thenReturn(Variables.Y);
        when(specimenDetailDTO.getCancelled()).thenReturn("N");
        when(specimenDetailDTO.getOrderId()).thenReturn(null);
        when(specimenDetailDTO.getHistologicalMarkerCode()).thenReturn("HMC");
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(anyString(), anyString(), anyString())).thenReturn("desc");
        when(specimenDetailDTO.getPatientId()).thenReturn("PID");
        when(specimenDetailDTO.getEpisodeType()).thenReturn("EPI");
        when(specimenScanService.getSpecimenFoundInRev(anyLong(), anyString())).thenReturn("R");
        when(specimenScanService.checkSpecimenToBeVerified(anyLong(), anyString())).thenReturn(1);
        when(specimenScanService.checkSpecimenLock(anyString(), anyString())).thenReturn(Variables.L);
        SpecimenLockStatusDTO lockStatusDTO = mock(SpecimenLockStatusDTO.class);
        when(lockStatusDTO.getStatus()).thenReturn(Variables.N);
        when(resultEntrySpecimenScan.checkSpecimenLock(anyString(), anyString())).thenReturn(lockStatusDTO);
        when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7137), anyString())).thenReturn("error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.preQuery("1", "user", "site", languageId, specimenNo, "wg", "flag", "WS01")
        );
        assertTrue(ex.getExceptionMessage().contains("error"));
    }
}
