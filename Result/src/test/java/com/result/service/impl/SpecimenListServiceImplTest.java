package com.result.service.impl;

import com.emlis.common.model.SmListItemLang;
import com.result.constant.Variables;
import com.result.dto.SpecimenListRequestDto;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.RedisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.emlis.common.repository.RlSectionDetailRepository;
import com.emlis.common.repository.SmListItemLangRepository;
import com.emlis.common.service.FormPropertyHandlerService;
import com.result.repository.ResultEntryRepository;
import com.result.repository.RlRequestHeaderRepository;
import com.result.repository.SmMessageViewRepository;
import com.result.service.ResultEntryService;


import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SpecimenListServiceImplTest {

    @Mock private RlSectionDetailRepository rlSectionDetailRepository;
    @Mock private ResultEntryService resultEntryService;
    @Mock private SmListItemLangRepository smListItemLangRepository;
    @Mock private FormPropertyHandlerService formPropertyHandlerService;
    @Mock private SmMessageViewRepository smMessageViewRepository;
    @Mock private ResultEntryRepository resultEntryRepository;
    @Mock private RlRequestHeaderRepository rlRequestHeaderRepository;

    @InjectMocks
    private SpecimenListServiceImpl service;
    private SpecimenListRequestDto dto;

    @BeforeEach
    void init() {
        ReflectionTestUtils.setField(service, "resultEntryService", resultEntryService);
    }

    @BeforeEach
    void setup() {
        dto = new SpecimenListRequestDto();
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setLocationAccess("SA");
        dto.setUserId("USER001");
        dto.setPerformSiteCode("SITE001");
        dto.setPriority("R");
        dto.setWorkGroupCode("WG01");
    }


    @Test
    void GIVEN_validRequest_WHEN_appCustomize_THEN_shouldCallNewFormInit() throws Exception {
        // GIVEN
        var dto = new SpecimenListRequestDto();
        dto.setFacilityId("F001");
        dto.setSectionCode("S001");
        dto.setUserId("U001");
        dto.setCallingFunction("RES");
        dto.setLanguageId("EN");

        given(rlSectionDetailRepository.findSectionIndOrDefault(anyString())).willReturn("X");
        given(resultEntryService.getLocationAccessType(any(), any(), any())).willReturn("SA");

        // WHEN
        service.appCustomize(dto);

        // THEN
        verify(rlSectionDetailRepository).findSectionIndOrDefault(any());
        verify(resultEntryService).getLocationAccessType(any(), any(), any());
    }

    @Test
    void GIVEN_performSiteWithSpecialChars_WHEN_getSiteDetails_THEN_throwBusinessException() throws IOException, InterruptedException {
        // GIVEN
        String invalidSite = "abc$#";
        given(resultEntryService.getLocationAccessType(any(), any(), any())).willReturn("SA");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.getSiteDetails(invalidSite, "SEC1", "FAC1", "USER1", "EN"));
        assertEquals(ErrorCodes.ERROR_RL6028, ex.getErrorCode());

    }

    @Test
    void GIVEN_validDto_WHEN_preQueryHeaderBlk_THEN_shouldInvokeCorrectMethod() {
        // GIVEN
        var dto = new SpecimenListRequestDto();
        dto.setCallingFunction("RES");

        // WHEN
        service.preQueryHeaderBlk(dto);

        // THEN
        // logic indirectly tested, should not throw
    }

    @Test
    void GIVEN_errorCode_WHEN_getErrorMessageByErrorCode_THEN_shouldReturnMessage() {
        // GIVEN
        given(smMessageViewRepository.getErrorMessage(anyString(), anyString())).willReturn("Error Message");

        // WHEN
        String message = service.getErrorMessageByErrorCode("ERROR1", "EN");

        // THEN
        assertEquals("Error Message", message);
    }

    @Test
    void GIVEN_siteStatusInactive_WHEN_getSiteDetails_THEN_throwBusinessException() throws IOException, InterruptedException {
        // GIVEN
        given(resultEntryService.getLocationAccessType(any(), any(), any())).willReturn("SA");
        given(resultEntryService.getSiteDescForResultEntry(any(), any(), any(), any(), any(), any()))
                .willReturn(Map.of("vStatus", "N"));

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getSiteDetails("SITE1", "SEC1", "FAC1", "USER1", "EN"));
        assertEquals(ErrorCodes.ERROR_RL6028, ex.getErrorCode());

    }

    @Test
    void GIVEN_functionId_WHEN_populateListsInCurrFunction_THEN_returnMap() {
        // GIVEN
        SmListItemLang item1 = new SmListItemLang();
        item1.setListRef("FUNC1");
        item1.setItem("ITEM1");
        item1.setListElmtLabel("Label1");
        item1.setListElmtValue("Value1");

        SmListItemLang item2 = new SmListItemLang();
        item2.setListRef("FUNC1");
        item2.setItem("ITEM1");
        item2.setListElmtLabel("Label2");
        item2.setListElmtValue("Value2");

        List<SmListItemLang> mockItems = List.of(item1, item2);

        given(smListItemLangRepository.findByListRefLikeAndLanguageId(anyString(), anyString()))
                .willReturn(mockItems);

        // WHEN
        Map<String, Object> result = service.populateListsInCurrFunction("FUNC1", "EN");

        // THEN
        assertFalse(result.isEmpty());
    }

    @Test
    void GIVEN_validDto_WHEN_buildDiffQuery_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildDiffQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), eq("USER001"), anyString(), contains("specimen_no in"));

    }

    @Test
    void GIVEN_validDto_WHEN_buildResQuery_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildResQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_outstanding_work"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildTechReviewQuery_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildTechReviewQuery(dto);

        // THEN

        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_technician_review"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildAbnrReviewWhereClause_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildAbnrReviewWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_abnormal_review"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildNormReviewWhereClause_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildNormReviewWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_normal_review"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildHistoReqTaskWhereClause_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildHistoReqTaskWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_outstanding_work"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildHistoSampleDetailsWhereClause_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildHistoSampleDetailsWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_sample_details"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildHistoPerTaskWhereClause_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildHistoPerTaskWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_sample_task_dtl"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildHistoGrossWhereClause_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildHistoGrossWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("sample_indicator"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildMalariaWhereClause_THEN_shouldSetQueryInRedis() {
        // GIVEN
        dto.setMalariaTestCode("MAL");
        dto.setMpcTestCode("MPC");

        // WHEN
        service.buildMalariaWhereClause(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("RL_TEST_RESULT"))

        );
    }

    @Test
    void GIVEN_validDto_WHEN_buildReticQuery_THEN_shouldSetQueryInRedis() {
        // WHEN
        service.buildReticQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq("LIS"),
                eq("ResultEntry"),
                eq("USER001"),
                eq("DEFAULT_WHERE"),
                argThat(arg -> arg.toString().contains("rl_retic_result_hdr"))

        );

    }

    @Test
    void GIVEN_validDto_WHEN_buildProcessSheetQuery_THEN_shouldSetQueryInRedis() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setLocationAccess("SA");
        dto.setSectionCode("SEC001");
        dto.setPerformSiteCode("SITE001");
        dto.setPriority("U");
        dto.setUserId("USER001");

        // WHEN
        service.buildProcessSheetQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(arg -> arg.toString().contains("rl_request_header") &&
                        arg.toString().contains("rl_outstanding_work") &&
                        arg.toString().contains("URGENT_INDICATOR = 'U'"))
        );
    }

    @Test
    void GIVEN_priorityAll_WHEN_buildProcessSheetQuery_THEN_shouldNotAddUrgentClause() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setLocationAccess("AS");
        dto.setSectionCode("SEC001");
        dto.setPerformSiteCode("SITE001");
        dto.setPriority(Variables.A);
        dto.setUserId("USER001");

        // WHEN
        service.buildProcessSheetQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(arg -> !arg.toString().contains("URGENT_INDICATOR"))
        );
    }

    @Test
    void GIVEN_redisFails_WHEN_buildProcessSheetQuery_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setLocationAccess("AA");
        dto.setSectionCode("SEC001");
        dto.setPerformSiteCode("SITE001");
        dto.setPriority("R");
        dto.setUserId("USER001");

        doThrow(new RuntimeException("Redis down")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildProcessSheetQuery(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_RES_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildResQuery() {
        // GIVEN
        dto.setCallingFunction(Variables.RES);

        // WHEN
        service.preQueryHeaderBlk(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME), eq(Variables.BLOCK_NAME), eq(dto.getUserId()), eq(Variables.ITEM_NAME), any()
        );
    }

    @Test
    void GIVEN_DIF_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildDiffQuery() {
        dto.setCallingFunction(Variables.DIF);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_MAL_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildMalariaWhereClause() {
        dto.setCallingFunction(Variables.MAL);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_RET_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildReticQuery() {
        dto.setCallingFunction(Variables.RET);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_FRF_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildTechReviewQuery() {
        dto.setCallingFunction(Variables.FRF);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_SECOND_LEVEL_REVIEW_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildNormReviewWhereClause() {
        dto.setCallingFunction(Variables.SECOND_LEVEL_REVIEW);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_ABN_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildAbnrReviewWhereClause() {
        dto.setCallingFunction(Variables.ABN);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_HSD_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildHistoReqTaskWhereClause() {
        dto.setCallingFunction(Variables.HSD);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_HGS_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildHistoGrossWhereClause() {
        dto.setCallingFunction(Variables.HGS);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_HPT_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildHistoPerTaskWhereClause() {
        dto.setCallingFunction(Variables.HPT);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_PSH_function_WHEN_preQueryHeaderBlk_THEN_shouldInvokeBuildProcessSheetQuery() {
        dto.setCallingFunction(Variables.PSH);
        service.preQueryHeaderBlk(dto);
        verify(formPropertyHandlerService).setBlockProperty(any(), any(), eq(dto.getUserId()), any(), any());
    }

    @Test
    void GIVEN_invalidFunction_WHEN_preQueryHeaderBlk_THEN_throwIllegalArgumentException() {
        dto.setCallingFunction("UNKNOWN");

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.preQueryHeaderBlk(dto));
        assertTrue(ex.getMessage().contains("Unsupported query type"));
    }

    @Test
    void GIVEN_validErrorCode_WHEN_getErrorMessageByErrorCode_THEN_returnMessage() {
        given(smMessageViewRepository.getErrorMessage("ERR001", "EN")).willReturn("Some error");
        String msg = service.getErrorMessageByErrorCode("ERR001", "EN");
        assertEquals("Some error", msg);
    }

    @Test
    void GIVEN_repoThrows_WHEN_getErrorMessageByErrorCode_THEN_returnFallback() {
        given(smMessageViewRepository.getErrorMessage("ERR001", "EN")).willThrow(new RuntimeException("fail"));
        String msg = service.getErrorMessageByErrorCode("ERR001", "EN");
        assertEquals("An unexpected error occurred while processing the request.", msg);
    }

    @Test
    void GIVEN_statusS_WHEN_getSiteDetails_THEN_throwBusinessException_RL6029() throws IOException, InterruptedException {
        // GIVEN
        given(resultEntryService.getLocationAccessType(any(), any(), any())).willReturn("SA");
        Map<String, Object> siteMap = Map.of("vStatus", Variables.S);
        given(resultEntryService.getSiteDescForResultEntry(any(), any(), any(), any(), any(), any())).willReturn(siteMap);
        given(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6029, "EN")).willReturn("Suspended site");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getSiteDetails("SITE01", "SEC01", "FAC01", "USER01", "EN"));
        assertEquals(ErrorCodes.ERROR_RL6029, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("RL6029- Suspended site"));
    }

    @Test
    void GIVEN_statusZ_WHEN_getSiteDetails_THEN_throwBusinessException_RL6033() throws IOException, InterruptedException {
        // GIVEN
        given(resultEntryService.getLocationAccessType(any(), any(), any())).willReturn("SA");
        Map<String, Object> siteMap = Map.of("vStatus", Variables.Z);
        given(resultEntryService.getSiteDescForResultEntry(any(), any(), any(), any(), any(), any())).willReturn(siteMap);
        given(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6033, "EN")).willReturn("Terminated site");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getSiteDetails("SITE01", "SEC01", "FAC01", "USER01", "EN"));
        assertEquals(ErrorCodes.ERROR_RL6033, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("RL6033- Terminated site"));
    }

    @Test
    void GIVEN_nullPerformSite_WHEN_getSiteDetails_THEN_shouldNotThrowException() {
        // WHEN + THEN
        assertDoesNotThrow(() -> service.getSiteDetails(null, "SEC01", "FAC01", "USER01", "EN"));
    }

    @Test
    void GIVEN_episodeType_O_WHEN_postQueryHeaderBlk_THEN_shouldCallFetchInOutPatientDetails() throws Exception {
        // GIVEN
        dto.setEpisodeType(Variables.O);
        dto.setPatientId("PID001");
        dto.setLanguageId("EN");

        // WHEN
        service.postQueryHeaderBlk(dto);

        // THEN
        verify(resultEntryRepository).fetchInOutPatientDetails("PID001", "EN");
    }

    @Test
    void GIVEN_episodeType_R_WHEN_postQueryHeaderBlk_THEN_shouldCallFetchReferralPatientDetails() throws Exception {
        // GIVEN
        dto.setEpisodeType(Variables.R);
        dto.setPatientId("PID002");

        // WHEN
        service.postQueryHeaderBlk(dto);

        // THEN
        verify(resultEntryRepository).fetchReferralPatientDetails("PID002");
    }

    @Test
    void GIVEN_specRegDatePresent_WHEN_postQueryHeaderBlk_THEN_shouldConvertDate() throws Exception {
        // GIVEN
        dto.setSpecRegDate(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").parse("2024-07-08T12:00:00"));

        // WHEN
        service.postQueryHeaderBlk(dto);

        // THEN
        verify(resultEntryService).convertToLocalDateTime(
                argThat(arg -> arg.contains("Jul 08 12:00:00"))
        );
    }

    @Test
    void GIVEN_urgIndicator_S_WHEN_postQueryHeaderBlk_THEN_shouldSetStatIndicator() throws Exception {
        // GIVEN
        dto.setUrgIndicator(Variables.S);

        // WHEN
        service.postQueryHeaderBlk(dto);

        // THEN
        // No exception expected, side effect verified by log if needed
    }

    @Test
    void GIVEN_urgIndicator_R_WHEN_postQueryHeaderBlk_THEN_shouldSetRoutineIndicator() throws Exception {
        dto.setUrgIndicator(Variables.R);
        service.postQueryHeaderBlk(dto);
    }

    @Test
    void GIVEN_urgIndicator_U_WHEN_postQueryHeaderBlk_THEN_shouldSetUrgentIndicator() throws Exception {
        dto.setUrgIndicator(Variables.U);
        service.postQueryHeaderBlk(dto);
    }

    @Test
    void GIVEN_donorSpecimenY_withBDAndBT_WHEN_postQueryHeaderBlk_THEN_shouldCallGetUnitNumberTwice() throws Exception {
        // GIVEN
        dto.setSpecimenNo("SP001");
        dto.setFacilityId("FAC001");

        given(rlRequestHeaderRepository.findDonorSpecimenBySpecimenNo("SP001")).willReturn(Variables.Y);
        given(resultEntryService.getOperationalModules("FAC001")).willReturn(Variables.BD + "," + Variables.BT);
        given(resultEntryService.getUnitNumber("SP001", "FAC001")).willReturn(null).willReturn("U123");

        // WHEN
        service.postQueryHeaderBlk(dto);

        // THEN
        verify(resultEntryService, times(2)).getUnitNumber("SP001", "FAC001");
    }

    @Test
    void GIVEN_donorSpecimenY_withOnlyBD_WHEN_postQueryHeaderBlk_THEN_shouldCallGetUnitNumberOnce() throws Exception {
        dto.setSpecimenNo("SP002");
        dto.setFacilityId("FAC001");

        given(rlRequestHeaderRepository.findDonorSpecimenBySpecimenNo("SP002")).willReturn(Variables.Y);
        given(resultEntryService.getOperationalModules("FAC001")).willReturn(Variables.BD);
        given(resultEntryService.getUnitNumber("SP002", "FAC001")).willReturn("UNIT_X");

        service.postQueryHeaderBlk(dto);

        verify(resultEntryService, times(1)).getUnitNumber("SP002", "FAC001");
    }

    @Test
    void GIVEN_exceptionOnSectionIndLookup_WHEN_newFormInit_THEN_shouldUseDefaultXAndContinue() throws Exception {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setCallingFunction("RES");
        dto.setLanguageId("EN");

        // Force exception when section indicator is retrieved
        given(rlSectionDetailRepository.findSectionIndOrDefault("SEC001")).willThrow(new RuntimeException("DB down"));
        given(resultEntryService.getLocationAccessType("FAC001", "SEC001", "USER001")).willReturn("SA");

        // Stub downstream calls to avoid side effects
        given(smListItemLangRepository.findByListRefLikeAndLanguageId(any(), any())).willReturn(List.of());

        given(rlRequestHeaderRepository.findDonorSpecimenBySpecimenNo(any())).willReturn("N");

        // WHEN
        service.newFormInit(dto);

        // THEN
        verify(rlSectionDetailRepository).findSectionIndOrDefault("SEC001");
        verify(resultEntryService).getLocationAccessType("FAC001", "SEC001", "USER001");
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildDiffQuery_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SA");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis down")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildDiffQuery(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildResQuery_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SA");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis failure")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildResQuery(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildAbnrReviewWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SA");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis error")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildAbnrReviewWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildNormReviewWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SA");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis unavailable")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildNormReviewWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildHistoReqTaskWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis write error")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildHistoReqTaskWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildHistoSampleDetailsWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis unavailable")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildHistoSampleDetailsWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildHistoPerTaskWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis down")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildHistoPerTaskWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildHistoGrossWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis failure")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildHistoGrossWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildMalariaWhereClause_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setUserId("USER001");
        dto.setMalariaTestCode("MT01");
        dto.setMpcTestCode("MPC01");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis failure")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildMalariaWhereClause(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildReticQuery_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SA");
        dto.setPerformSiteCode("SITE001");
        dto.setPriority("R");
        dto.setWorkGroupCode("WG01");

        doThrow(new RuntimeException("Redis write failed")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildReticQuery(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_redisFailure_WHEN_buildTechReviewQuery_THEN_shouldThrowRedisException() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SA");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        doThrow(new RuntimeException("Redis error")).when(formPropertyHandlerService).setBlockProperty(
                anyString(), anyString(), anyString(), anyString(), any());

        // WHEN + THEN
        RedisException ex = assertThrows(RedisException.class, () -> service.buildTechReviewQuery(dto));
        assertTrue(ex.getExceptionMessage().contains("Failed to store query in Redis for userId: USER001"));
    }

    @Test
    void GIVEN_unknownUrgentIndicator_WHEN_postQueryHeaderBlk_THEN_shouldLogWarningAndNotThrow() throws Exception {
        // GIVEN
        dto.setUrgIndicator("Z");
        dto.setSpecimenNo("SP001");
        given(rlRequestHeaderRepository.findDonorSpecimenBySpecimenNo("SP001")).willReturn("N");

        // WHEN
        service.postQueryHeaderBlk(dto);

        // THEN
        verify(rlRequestHeaderRepository).findDonorSpecimenBySpecimenNo("SP001");
    }

    @Test
    void GIVEN_allInputs_WHEN_buildResQuery_THEN_shouldCoverAllBranches() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess(Variables.SA);
        dto.setPerformSiteCode(null);
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        // WHEN
        service.buildResQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(query -> query.toString().contains("b.outst_work_group_code = 'WG01'")
                        && query.toString().contains("URGENT_INDICATOR = 'R'")
                        && query.toString().contains("nvl(perform_site_code,'!!!!') = '!!!!'")
                )
        );
    }

    @Test
    void GIVEN_allInputs_WHEN_buildResQuery_THEN_shouldCoverBranches() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess(Variables.SS);
        dto.setPerformSiteCode(null);
        dto.setWorkGroupCode("WG01");
        dto.setPriority("R");

        // WHEN
        service.buildResQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(query -> query.toString().contains("b.outst_work_group_code = 'WG01'")
                        && query.toString().contains("URGENT_INDICATOR = 'R'")
                        && query.toString().contains("nvl(perform_site_code,'!!!!') = '!!!!'")
                )
        );
    }

    @Test
    void GIVEN_blankPerformSite_WHEN_getSiteDetails_THEN_shouldSkipStatusCheck() throws Exception {
        // GIVEN
        String performSite = " ";
        String sectionCode = "SEC001";
        String facilityId = "FAC001";
        String userId = "USER001";
        String languageId = "EN";

        given(resultEntryService.getLocationAccessType(facilityId, sectionCode, userId)).willReturn("SA");

        // WHEN
        service.getSiteDetails(performSite, sectionCode, facilityId, userId, languageId);

        // THEN
        verify(resultEntryService).getLocationAccessType(facilityId, sectionCode, userId);
        verify(resultEntryService, never()).getSiteDescForResultEntry(any(), any(), any(), any(), any(), any());
    }


    @Test
    void GIVEN_vStatIsZ_WHEN_getSiteDetails_THEN_shouldThrowTerminatedException() throws Exception {
        // GIVEN
        given(resultEntryService.getLocationAccessType(any(), any(), any())).willReturn("SA");
        Map<String, Object> mockSiteDesc = Map.of("vStatus", Variables.Z);
        given(resultEntryService.getSiteDescForResultEntry(any(), any(), any(), any(), any(), any()))
                .willReturn(mockSiteDesc);
        given(service.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6033, "EN")).willReturn("Terminated");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.getSiteDetails("SITE001", "SEC001", "FAC001", "USER001", "EN"));
        assertTrue(ex.getErrorCode().contains("RL6033"));
    }

    @Test
    void GIVEN_nullPerformSite_WHEN_getSiteDetails_THEN_shouldSkipLookup() throws Exception {
        // WHEN
        service.getSiteDetails(null, "SEC001", "FAC001", "USER001", "EN");

        // THEN
        verifyNoInteractions(resultEntryService);
    }

    @Test
    void GIVEN_nullInput_WHEN_containsSpecialCharacters_THEN_shouldReturnFalse() {
        // WHEN
        boolean result = service.containsSpecialCharacters(null);

        // THEN
        assertFalse(result);
    }

    @Test
    void GIVEN_validDtoWithWorkgroupAndPriority_WHEN_buildDiffQuery_THEN_shouldIncludeBothFilters() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SS");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG01"); // covers workgroup code
        dto.setPriority("R");         // covers non-default priority

        // WHEN
        service.buildDiffQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(clause -> clause.toString().contains("b.outst_work_group_code = 'WG01'")
                        && clause.toString().contains("URGENT_INDICATOR = 'R'")
                )
        );
    }

    @Test
    void GIVEN_saLocationAccessAndNullPerformSite_WHEN_buildResQuery_THEN_shouldUseDefaultPerformSite() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SS");
        dto.setPerformSiteCode(null);
        dto.setWorkGroupCode(null);
        dto.setPriority("A");

        // WHEN
        service.buildResQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(clause -> clause.toString().contains("nvl(perform_site_code,'!!!!') = '!!!!'"))
        );
    }

    @Test
    void GIVEN_allInputs_WHEN_buildResQuery_THEN_shouldCoverAllConditions() {
        // GIVEN
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USER001");
        dto.setLocationAccess("SS");
        dto.setPerformSiteCode(null);
        dto.setWorkGroupCode("WG001");
        dto.setPriority("U");

        // WHEN
        service.buildResQuery(dto);

        // THEN
        verify(formPropertyHandlerService).setBlockProperty(
                eq(Variables.FORM_NAME),
                eq(Variables.BLOCK_NAME),
                eq("USER001"),
                eq(Variables.ITEM_NAME),
                argThat(clause ->
                        clause.toString().contains("nvl(perform_site_code,'!!!!') = '!!!!'")
                                && clause.toString().contains("b.outst_work_group_code = 'WG001'")
                                && clause.toString().contains("URGENT_INDICATOR = 'U'")
                )
        );
    }


}
