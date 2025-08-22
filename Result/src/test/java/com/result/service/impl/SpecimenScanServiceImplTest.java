package com.result.service.impl;

import com.emlis.common.dto.OrderDetailsDTO;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.EpisodeDto;
import com.result.dto.HistoImageButtonDto;
import com.result.dto.SectionControlDTO;
import com.result.dto.SpecimenDetailDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.BtPatientBlgrpRhAnt;
import com.result.model.RequestHeader;
import com.result.model.RlTechnicianReview;
import com.result.repository.*;
import com.result.service.ResultEntryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import com.emlis.common.repository.OrderHistoryRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.net.http.HttpResponse;
import java.util.*;


@ExtendWith(MockitoExtension.class)
class SpecimenScanServiceImplTest {

    @Spy
    @InjectMocks
    private SpecimenScanServiceImpl service;

    @Mock
    private RlCategoryCodeRepository rlCategoryCodeRepository;
    @Mock
    private RlTechnicianReviewRepository rlTechnicianReviewRepository;
    @Mock
    private RLNormalReviewRepository rlNormalReviewRepository;
    @Mock
    private AbnormalReviewRepository abnormalReviewRepository;
    @Mock
    private BlAmReferralRepository blAmReferralRepository;
    @Mock
    private RlTestResultRepository rlTestResultRepository;
    @Mock
    private BtPatientBlgrpRhAntRepository btPatientBlgrpRhAntRepository;
    @Mock
    private UserDeptViewResultsRepository userDeptViewResultsRepository;
    @Mock
    private SmMessageViewRepository smMessageViewRepository;
    @Mock
    private UserDepartmentRepository userDepartmentRepository;
    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private OrderHistoryRepository orderHistoryRepository;
    @Mock
    private OrderStatusCodeRepository orderStatusCodeRepository;
    @Mock
    private BtLabScreenGroupDtlRepository btLabScreenGroupDtlRepository;
    @Mock
    private BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    private RlSampleDetailsRepository rlSampleDetailsRepository;
    @Mock
    private MpEpisodeTypeVwRepository mpEpisodeTypeVwRepository;
    @Mock
    private HelperService helperService;
    @Mock
    private ApiService apiService;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private ResultEntryService resultEntryService;
    @Mock
    private RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "resultEntryService", resultEntryService);
    }


    @Test
    void GIVEN_validCategory_WHEN_getCategoryDesc_THEN_returnStatus() {
        // GIVEN
        String facilityId = "F001", categoryCode = "CAT01", sectionCode = "S001";
        when(rlCategoryCodeRepository.findStatusByFacilityAndCategoryAndSection(facilityId, categoryCode, sectionCode)).thenReturn("Y");

        // WHEN
        String result = service.getCategoryDesc(facilityId, categoryCode, sectionCode);

        // THEN
        assertEquals("Y", result);
    }

    @Test
    void GIVEN_nullCategory_WHEN_getCategoryDesc_THEN_returnN() {
        // GIVEN
        when(rlCategoryCodeRepository.findStatusByFacilityAndCategoryAndSection(any(), any(), any())).thenReturn(null);

        // WHEN
        String result = service.getCategoryDesc("F001", "CAT01", "S001");

        // THEN
        assertEquals("N", result);
    }

    @Test
    void GIVEN_specimenInTecReview_WHEN_getSpecimenInTecRev_THEN_returnY() {
        // GIVEN
        when(rlTechnicianReviewRepository.existsBySpecimenNoAndFacilityId(1L, "F001")).thenReturn(1);

        // WHEN
        String result = service.getSpecimenInTecRev(1L, "F001");

        // THEN
        assertEquals("Y", result);
    }

    @Test
    void GIVEN_specimenNotInTecReview_WHEN_getSpecimenInTecRev_THEN_returnN() {
        // GIVEN
        when(rlTechnicianReviewRepository.existsBySpecimenNoAndFacilityId(1L, "F001")).thenReturn(0);

        // WHEN
        String result = service.getSpecimenInTecRev(1L, "F001");

        // THEN
        assertEquals("N", result);
    }

    @Test
    void GIVEN_specimenInAllReviews_WHEN_getSpecimenFoundInRev_THEN_returnA() {
        // GIVEN
        doReturn("Y").when(service).getSpecimenInAbnRev(1L, "F001");

        // WHEN
        String result = service.getSpecimenFoundInRev(1L, "F001");

        // THEN
        assertEquals("A", result);
    }

    @Test
    void GIVEN_specimenInNormalOnly_WHEN_getSpecimenFoundInRev_THEN_returnN() {
        // GIVEN
        doReturn("N").when(service).getSpecimenInAbnRev(1L, "F001");
        doReturn("Y").when(service).getSpecimenInNormalRev(1L, "F001");

        // WHEN
        String result = service.getSpecimenFoundInRev(1L, "F001");

        // THEN
        assertEquals("N", result);
    }

    @Test
    void GIVEN_specimenInTechOnly_WHEN_getSpecimenFoundInRev_THEN_returnT() {
        // GIVEN
        doReturn("N").when(service).getSpecimenInAbnRev(1L, "F001");
        doReturn("N").when(service).getSpecimenInNormalRev(1L, "F001");
        doReturn("Y").when(service).getSpecimenInTecRev(1L, "F001");

        // WHEN
        String result = service.getSpecimenFoundInRev(1L, "F001");

        // THEN
        assertEquals("T", result);
    }

    @Test
    void GIVEN_specimenInNoReview_WHEN_getSpecimenFoundInRev_THEN_returnR() {
        // GIVEN
        doReturn("N").when(service).getSpecimenInAbnRev(1L, "F001");
        doReturn("N").when(service).getSpecimenInNormalRev(1L, "F001");
        doReturn("N").when(service).getSpecimenInTecRev(1L, "F001");

        // WHEN
        String result = service.getSpecimenFoundInRev(1L, "F001");

        // THEN
        assertEquals("R", result);
    }

    @Test
    void GIVEN_testStatusP_WHEN_checkRhPhenotypeTypeTestStat_THEN_returnY() {
        // GIVEN
        when(rlTestResultRepository.findStatusBySpecimenAndFacilityAndTestCode(1L, "F001", "T01")).thenReturn("P");

        // WHEN
        String result = service.checkRhPhenotypeTypeTestStat("T01", 1L, "F001");

        // THEN
        assertEquals("Y", result);
    }

    @Test
    void GIVEN_nullTestStatus_WHEN_checkRhPhenotypeTypeTestStat_THEN_returnN() {
        // GIVEN
        when(rlTestResultRepository.findStatusBySpecimenAndFacilityAndTestCode(1L, "F001", "T01")).thenReturn(null);

        // WHEN
        String result = service.checkRhPhenotypeTypeTestStat("T01", 1L, "F001");

        // THEN
        assertEquals("N", result);
    }

    @Test
    void GIVEN_validStatusCode_WHEN_checkOrderStatusType_THEN_returnTypeAndY() {
        // GIVEN
        when(orderStatusCodeRepository.findOrderStatusTypeByCode("55")).thenReturn("55");

        // WHEN
        String[] result = service.checkOrderStatusType("55");

        // THEN
        assertArrayEquals(new String[]{"55", "Y"}, result);
    }

    @Test
    void GIVEN_nullStatusCode_WHEN_checkOrderStatusType_THEN_returnNullAndN() {
        // GIVEN
        when(orderStatusCodeRepository.findOrderStatusTypeByCode("XX")).thenReturn(null);

        // WHEN
        String[] result = service.checkOrderStatusType("XX");

        // THEN
        assertArrayEquals(new String[]{null, "N"}, result);
    }

    @Test
    void GIVEN_confidentialAccessAllowed_WHEN_checkConfidentialAccess_THEN_noException() throws Exception {
        // GIVEN
        List<Object[]> testData = Arrays.asList(new Object[][] { { "T01", "S01" } });
        when(rlTestResultRepository.findTestCodeAndSectionCodeBySpecimenAndFacility(1L, "F001")).thenReturn(testData);
        when(rlTestResultRepository.findConfidentialYnByTestCodeAndSectionCode("T01", "S01")).thenReturn("Y");
        when(userDeptViewResultsRepository.findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId("S01", "F001", "U01"))
                .thenReturn(Optional.of("Y"));

        // WHEN - THEN
        assertDoesNotThrow(() -> service.checkConfidentialAccess(1L, "F001", "U01", "EN"));
    }

    @Test
    void GIVEN_confidentialAccessDenied_WHEN_checkConfidentialAccess_THEN_throwBusinessException() throws Exception {
        // GIVEN
        List<Object[]> testData = Arrays.asList(new Object[][] { { "T01", "S01" } });
        when(rlTestResultRepository.findTestCodeAndSectionCodeBySpecimenAndFacility(1L, "F001")).thenReturn(testData);
        when(rlTestResultRepository.findConfidentialYnByTestCodeAndSectionCode("T01", "S01")).thenReturn("Y");
        when(userDeptViewResultsRepository.findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId("S01", "F001", "U01"))
                .thenReturn(Optional.of("N"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7797, "EN")).thenReturn("Confidential access denied");

        // WHEN - THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.checkConfidentialAccess(1L, "F001", "U01", "EN"));
        assertEquals("404 NOT_FOUND", ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7797));
        assertTrue(ex.getExceptionMessage().contains("Confidential access denied"));

    }

    @Test
    void GIVEN_validOrder_WHEN_getOrderDetails_THEN_returnOrderDTOWithStatus() throws Exception {
        // GIVEN
        SpecimenDetailDTO dto = new SpecimenDetailDTO();
        dto.setOrderId("O01");
        dto.setOrderTypeCode("T01");
        when(orderHistoryRepository.findOrderStatus("O01", "T01")).thenReturn("Completed");

        // WHEN
        OrderDetailsDTO result = service.getOrderDetails(dto);

        // THEN
        assertEquals("Completed", result.getOrderStatus());
        assertEquals("Y", result.getOrderExistsYn());
    }

    @Test
    void GIVEN_invalidOrder_WHEN_getOrderDetails_THEN_returnOrderDTOWithNotExist() throws Exception {
        // GIVEN
        SpecimenDetailDTO dto = new SpecimenDetailDTO();
        dto.setOrderId("O99");
        dto.setOrderTypeCode("T99");
        when(orderHistoryRepository.findOrderStatus("O99", "T99")).thenReturn(null);

        // WHEN
        OrderDetailsDTO result = service.getOrderDetails(dto);

        // THEN
        assertEquals("N", result.getOrderExistsYn());
        assertNull(result.getOrderStatus());
    }

    @Test
    void GIVEN_specimenLockFails_WHEN_checkSpecimenLock_THEN_returnL() {
        // GIVEN
        when(rlTestResultRepository.findAndLockWithNowait("S01", "F001")).thenThrow(new RuntimeException("Lock failed"));

        // WHEN
        String result = service.checkSpecimenLock("F001", "S01");

        // THEN
        assertEquals("L", result);
    }

    @Test
    void GIVEN_specimenLockSuccess_WHEN_checkSpecimenLock_THEN_returnN() {
        // GIVEN
        when(rlTestResultRepository.findAndLockWithNowait("S01", "F001")).thenReturn(List.of("LOCKED"));

        // WHEN
        String result = service.checkSpecimenLock("F001", "S01");

        // THEN
        assertEquals("N", result);
    }

    @Test
    void GIVEN_specimenExists_WHEN_checkSampleExist_THEN_returnY() {
        // GIVEN
        when(rlSampleDetailsRepository.existsValidSample(1L, "F001")).thenReturn(true);

        // WHEN
        String result = service.checkSampleExist(1L, "F001");

        // THEN
        assertEquals("Y", result);
    }

    @Test
    void GIVEN_specimenDoesNotExist_WHEN_checkSampleExist_THEN_returnN() {
        // GIVEN
        when(rlSampleDetailsRepository.existsValidSample(1L, "F001")).thenReturn(false);

        // WHEN
        String result = service.checkSampleExist(1L, "F001");

        // THEN
        assertEquals("N", result);
    }

    @Test
    void GIVEN_existingPatientWithNullFields_WHEN_updateRhPhenotypeTest_THEN_updateAndSavePatient() {
        // GIVEN
        String rhPhenoTypeCode = "RH01", testCode = "T01", facilityId = "F001", patientId = "P001", userId = "U001", wsNo = "WS01";
        Long specimenNo = 123L;

        BtPatientBlgrpRhAnt existing = new BtPatientBlgrpRhAnt();
        existing.setPatientId(patientId);
        existing.setRhPhenoTypeCode(null);
        existing.setPhenoTypeReportedDate(null);
        when(btPatientBlgrpRhAntRepository.findByPatientId(patientId)).thenReturn(Optional.of(existing));

        // WHEN
        service.updateRhPhenotypeTest(rhPhenoTypeCode, testCode, specimenNo, facilityId, patientId, userId, wsNo);

        // THEN
        verify(btPatientBlgrpRhAntRepository).save(argThat(p ->
                p.getPatientId().equals(patientId) &&
                        rhPhenoTypeCode.equals(p.getRhPhenoTypeCode()) &&
                        p.getPhenoTypeReportedDate() != null
        ));
    }

    @Test
    void GIVEN_patientDoesNotExist_WHEN_updateRhPhenotypeTest_THEN_createNewPatientAndSave() {
        // GIVEN
        String rhPhenoTypeCode = "RH01", testCode = "T01", facilityId = "F001", patientId = "P001", userId = "U001", wsNo = "WS01";
        Long specimenNo = 123L;

        when(btPatientBlgrpRhAntRepository.findByPatientId(patientId)).thenReturn(Optional.empty());

        // WHEN
        service.updateRhPhenotypeTest(rhPhenoTypeCode, testCode, specimenNo, facilityId, patientId, userId, wsNo);

        // THEN
        verify(btPatientBlgrpRhAntRepository).save(argThat(p ->
                p.getPatientId().equals(patientId) &&
                        p.getRhPhenoTypeCode().equals(rhPhenoTypeCode) &&
                        p.getAddedFacilityId().equals(facilityId) &&
                        p.getAddedById().equals(userId) &&
                        p.getAddedAtWsNo().equals(wsNo) &&
                        p.getPhenoTypeReportedDate() != null
        ));
    }

    @Test
    void GIVEN_nullRhPhenoTypeCode_WHEN_updateRhPhenotypeTest_THEN_doNothing() {
        // WHEN
        service.updateRhPhenotypeTest(null, "T01", 123L, "F001", "P001", "U001", "WS01");

        // THEN
        verifyNoInteractions(btPatientBlgrpRhAntRepository);
    }

//    @Test
//    void GIVEN_chargeModeBAndLinkedPatientIdNull_WHEN_getBlRefferalDtls_THEN_returnErrorRL7110() {
//        // GIVEN
//        Map<String, Object> dbResult = new HashMap<>();
//        dbResult.put("CHARGE_POSTING_MODE", "B");
//
//        when(blAmReferralRepository.getBlReferalDtls("REF001")).thenReturn(dbResult);
//
//        // WHEN
//        Map<String, String> result = service.getBlRefferalDtls("REF001");
//
//        // THEN
//        assertEquals("10", result.get("ERR_CODE"));
//        assertEquals("RL7110", result.get("ERR_TEXT"));
//    }

//    @Test
//    void GIVEN_chargeModeAAndAnyValueNull_WHEN_getBlRefferalDtls_THEN_returnErrorRL7111() {
//        // GIVEN
//        Map<String, Object> dbResult = new HashMap<>();
//        dbResult.put("CHARGE_POSTING_MODE", "A");
//        dbResult.put("BLNG_GRP_ID", null); // Missing required value
//
//        when(blAmReferralRepository.getBlReferalDtls("REF002")).thenReturn(dbResult);
//
//        // WHEN
//        Map<String, String> result = service.getBlRefferalDtls("REF002");
//
//        // THEN
//        assertEquals("10", result.get("ERR_CODE"));
//        assertEquals("RL7111", result.get("ERR_TEXT"));
//    }

    @Test
    void GIVEN_emptyResult_WHEN_getBlRefferalDtls_THEN_returnErrorRL7112() {
        // GIVEN
        Map<String, Object> dbResult = new HashMap<>();

        when(blAmReferralRepository.getBlReferalDtls("REF003")).thenReturn(dbResult);

        // WHEN
        Map<String, String> result = service.getBlRefferalDtls("REF003");

        // THEN
        assertEquals("10", result.get("ERR_CODE"));
        assertEquals("RL7112", result.get("ERR_TEXT"));
    }

    @Test
    void GIVEN_validPerformSiteCode_WHEN_getSiteDescription_THEN_returnDescriptionAndStatus() throws Exception {
        // GIVEN
        String facilityId = "F001";
        String languageId = "EN";
        String sectionCode = "SC01";
        String performSiteCode = "PS01";
        String userId = "U001";
        String ndLocAccessType = "internal";
        String performSiteDescBody = "{\"vStat\":\"OK\",\"performSiteDescription\":\"Main Lab\"}";

        // Construct exact URLs as used in the service
        String locationUrl = "http://order/api/order/getNdLocation/F001/SC01/U001";
        String descUrl = "http://facility/api/facility/F001/EN/SC01/PS01/internal/U001";

        HttpResponse<String> mockLocationResponse = mock(HttpResponse.class);
        HttpResponse<String> mockDescResponse = mock(HttpResponse.class);

        // Mock endpoint base URLs
        when(apiEndpoints.getOrder()).thenReturn("http://order");
        when(apiEndpoints.getFacility()).thenReturn("http://facility");

        // Mock HTTP responses
        when(mockLocationResponse.body()).thenReturn(ndLocAccessType);
        when(mockDescResponse.body()).thenReturn(performSiteDescBody);

        // Apply exact URL-based stubbing
        when(apiService.makeApiCallForGet(locationUrl)).thenReturn(mockLocationResponse);
        when(apiService.makeApiCallForGet(descUrl)).thenReturn(mockDescResponse);

        // Mock ObjectMapper response
        when(objectMapper.readValue(eq(performSiteDescBody), eq(Map.class)))
                .thenReturn(Map.of("vStat", "OK", "performSiteDescription", "Main Lab"));

        // WHEN
        Map<String, Object> result = service.getSiteDescription(facilityId, languageId, sectionCode, performSiteCode, userId);

        // THEN
        assertEquals("Main Lab", result.get("performSiteDescription"));
        assertEquals("OK", result.get("vStat"));
    }


    @Test
    void GIVEN_blankPerformSiteCode_WHEN_getSiteDescription_THEN_returnNulls() throws Exception {
        // GIVEN
        String facilityId = "F001", languageId = "EN", sectionCode = "SC01", performSiteCode = " ", userId = "U001";

        // WHEN
        Map<String, Object> result = service.getSiteDescription(facilityId, languageId, sectionCode, performSiteCode, userId);

        // THEN
        assertNull(result.get("performSiteDescription"));
        assertNull(result.get("vStat"));
    }

    @Test
    void GIVEN_performSiteCodeIsLiteralNull_WHEN_getSiteDescription_THEN_returnNulls() throws Exception {
        // GIVEN
        String facilityId = "F001", languageId = "EN", sectionCode = "SC01", performSiteCode = "null", userId = "U001";

        // WHEN
        Map<String, Object> result = service.getSiteDescription(facilityId, languageId, sectionCode, performSiteCode, userId);

        // THEN
        assertNull(result.get("performSiteDescription"));
        assertNull(result.get("vStat"));
    }

    @Test
    void GIVEN_validSpecimenData_WHEN_getSpecimenNo_THEN_returnPopulatedDTO() throws Exception {
        // GIVEN
        Long specimenNo = 1001L;
        String facilityId = "F001";
        String userId = "U001";
        String sectionCode = "SC01";
        String performSiteCode = "PS01";
        String locAccessType = "ACCESS";

        Object[] specimenData = new Object[19];
        specimenData[0] = "SRC01";
        specimenData[1] = new Date();
        specimenData[2] = "PID123";
        specimenData[3] = "ACTIVE";
        specimenData[4] = "ET01";
        specimenData[6] = "RC1";
        specimenData[7] = "RC2";
        specimenData[8] = "RC3";
        specimenData[9] = "RD1";
        specimenData[10] = "RD2";
        specimenData[11] = "RD3";
        specimenData[12] = "ORD123";
        specimenData[13] = "TYPE1";
        specimenData[14] = "NO";
        specimenData[15] = "CAT01";
        specimenData[16] = "123";
        specimenData[17] = "2024";
        specimenData[18] = "HIST01";

        when(userDepartmentRepository.findSectionLocAccessType(facilityId, userId, sectionCode))
                .thenReturn(locAccessType);
        when(rlRequestHeaderRepository.getSpecimenDetails(specimenNo, facilityId, sectionCode, locAccessType, performSiteCode))
                .thenReturn(Arrays.asList(new Object[][] { specimenData }));

        when(helperService.getArrayIndexSafely(any(), anyInt())).thenAnswer(invocation -> {
            Object[] array = invocation.getArgument(0);
            int index = invocation.getArgument(1);
            return array[index];
        });

        // WHEN
        SpecimenDetailDTO dto = service.getSpecimenNo(specimenNo, facilityId, userId, sectionCode, performSiteCode);

        // THEN
        assertEquals("SRC01", dto.getSourceCode());
        assertEquals("PID123", dto.getPatientId());
        assertEquals("ACTIVE", dto.getStatus());
        assertEquals("RC1", dto.getReqCommCode1());
        assertEquals("RD1", dto.getReqCommDesc1());
        assertEquals("ORD123", dto.getOrderId());
        assertEquals("CAT01", dto.getCategoryCode());
        assertEquals("HIST01", dto.getHistologicalMarkerCode());
    }

    @Test
    void GIVEN_noSpecimenData_WHEN_getSpecimenNo_THEN_returnDTOWithStatusN() throws Exception {
        // GIVEN
        Long specimenNo = 2002L;
        String facilityId = "F002";
        String userId = "U002";
        String sectionCode = "SC02";
        String performSiteCode = "PS02";
        String locAccessType = "ACCESS";

        when(userDepartmentRepository.findSectionLocAccessType(facilityId, userId, sectionCode))
                .thenReturn(locAccessType);
        when(rlRequestHeaderRepository.getSpecimenDetails(specimenNo, facilityId, sectionCode, locAccessType, performSiteCode))
                .thenReturn(Collections.emptyList());

        // WHEN
        SpecimenDetailDTO dto = service.getSpecimenNo(specimenNo, facilityId, userId, sectionCode, performSiteCode);

        // THEN
        assertEquals("N", dto.getStatus());
    }

    @Test
    void GIVEN_noRequestHeader_WHEN_flGetSpecimenNo_THEN_returnDTOWithStatusN() {
        // GIVEN
        when(rlRequestHeaderRepository.findRequestHeaderByCustomFilter(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(userDepartmentRepository.findSectionLocAccessType(anyString(), anyString(), anyString()))
                .thenReturn("ACCESS");

        // WHEN
        SpecimenDetailDTO result = service.flGetSpecimenNo(1L, "F001", "U001", "SC01", "PS01", "EN");

        // THEN
        assertEquals("N", result.getStatus());
    }

    @Test
    void GIVEN_specimenInNormalReview_WHEN_getSpecimenInNormalRev_THEN_returnY() {
        when(rlNormalReviewRepository.existsBySpecimenNoAndFacilityId(1L, "F001")).thenReturn(1);

        String result = service.getSpecimenInNormalRev(1L, "F001");

        assertEquals("Y", result);
    }

    @Test
    void GIVEN_specimenNotInNormalReview_WHEN_getSpecimenInNormalRev_THEN_returnN() {
        when(rlNormalReviewRepository.existsBySpecimenNoAndFacilityId(1L, "F001")).thenReturn(0);

        String result = service.getSpecimenInNormalRev(1L, "F001");

        assertEquals("N", result);
    }

    @Test
    void GIVEN_specimenInAbnormalReview_WHEN_getSpecimenInAbnRev_THEN_returnY() {
        when(abnormalReviewRepository.existsBySpecimenNoAndFacilityId(1L, "F001")).thenReturn(1);

        String result = service.getSpecimenInAbnRev(1L, "F001");

        assertEquals("Y", result);
    }

    @Test
    void GIVEN_specimenNotInAbnormalReview_WHEN_getSpecimenInAbnRev_THEN_returnN() {
        when(abnormalReviewRepository.existsBySpecimenNoAndFacilityId(1L, "F001")).thenReturn(0);

        String result = service.getSpecimenInAbnRev(1L, "F001");

        assertEquals("N", result);
    }

    @Test
    void GIVEN_specimenWithResults_WHEN_checkSpecimenToBeVerified_THEN_returnCount() {
        when(rlTestResultRepository.countBySpecimenNoAndFacility(1L, "F001")).thenReturn(5);

        int result = service.checkSpecimenToBeVerified(1L, "F001");

        assertEquals(5, result);
    }

    @Test
    void GIVEN_specimenWithNoResults_WHEN_checkSpecimenToBeVerified_THEN_returnZero() {
        when(rlTestResultRepository.countBySpecimenNoAndFacility(1L, "F001")).thenReturn(0);

        int result = service.checkSpecimenToBeVerified(1L, "F001");

        assertEquals(0, result);
    }

    @Test
    void GIVEN_validPatientClass_WHEN_getEpisodeTypeFromClass_THEN_returnEpisodeDto() {
        EpisodeDto dto = EpisodeDto.builder().foundYn("Y").build();

        when(mpEpisodeTypeVwRepository.findEpisodeDetailsByPatientClass("INP")).thenReturn(dto);

        EpisodeDto result = service.getEpisodeTypeFromClass("INP");

        assertEquals("Y", result.getFoundYn());
    }

    @Test
    void GIVEN_exceptionThrown_WHEN_getEpisodeTypeFromClass_THEN_returnDtoWithFoundYnN() {
        when(mpEpisodeTypeVwRepository.findEpisodeDetailsByPatientClass("INP")).thenThrow(new RuntimeException("DB Error"));

        EpisodeDto result = service.getEpisodeTypeFromClass("INP");

        assertEquals("N", result.getFoundYn());
    }

    @Test
    void GIVEN_modeE_WHEN_enableDisableButtons_THEN_allEditableButtonsEnabled() {
        // WHEN
        Map<String, Boolean> result = service.enableDisableButtons("E");

        // THEN
        assertTrue(result.get("CLINICAL_HISTORY"));
        assertFalse(result.get("TEXT_BLOCK"));
        assertFalse(result.get("ORGANISM"));
        assertFalse(result.get("SNOMED"));
        assertTrue(result.get("COMMENTS"));
        assertTrue(result.get("MODIFY_RESULT"));
        assertTrue(result.get("REQUEST"));
        assertTrue(result.get("RELEASE")); // always true
        assertTrue(result.get("COMPUTE"));
        assertTrue(result.get("SAVE"));
        assertTrue(result.get("CANCEL")); // always true
        assertFalse(result.get("MEDIA_TYPE")); // always false
        assertTrue(result.get("UPLOAD"));
        assertTrue(result.get("NOTIFY"));
    }

    @Test
    void GIVEN_modeV_WHEN_enableDisableButtons_THEN_allEditableButtonsDisabled() {
        // WHEN
        Map<String, Boolean> result = service.enableDisableButtons("V");

        // THEN
        assertFalse(result.get("CLINICAL_HISTORY"));
        assertFalse(result.get("TEXT_BLOCK"));
        assertFalse(result.get("ORGANISM"));
        assertFalse(result.get("SNOMED"));
        assertFalse(result.get("COMMENTS"));
        assertFalse(result.get("MODIFY_RESULT"));
        assertFalse(result.get("REQUEST"));
        assertTrue(result.get("RELEASE")); // always true
        assertFalse(result.get("COMPUTE"));
        assertFalse(result.get("SAVE"));
        assertTrue(result.get("CANCEL")); // always true
        assertFalse(result.get("MEDIA_TYPE")); // always false
        assertFalse(result.get("UPLOAD"));
        assertFalse(result.get("NOTIFY"));
    }

    @Test
    void GIVEN_status60_WHEN_getOrderCodesHdr_THEN_returnC() {
        assertEquals("C", service.getOrderCodesHdr("60"));
    }

    @Test
    void GIVEN_status55_WHEN_getOrderCodesHdr_THEN_returnA() {
        assertEquals("A", service.getOrderCodesHdr("55"));
    }

    @Test
    void GIVEN_statusInRange_WHEN_getOrderCodesHdr_THEN_returnX() {
        assertEquals("X", service.getOrderCodesHdr("93"));
        assertEquals("X", service.getOrderCodesHdr("95"));
        assertEquals("X", service.getOrderCodesHdr("96"));
        assertEquals("X", service.getOrderCodesHdr("97"));
        assertEquals("X", service.getOrderCodesHdr("99"));
    }

    @Test
    void GIVEN_status25_WHEN_getOrderCodesHdr_THEN_returnR() {
        assertEquals("R", service.getOrderCodesHdr("25"));
    }

    @Test
    void GIVEN_unknownStatus_WHEN_getOrderCodesHdr_THEN_returnNull() {
        assertNull(service.getOrderCodesHdr("00"));
    }

    @Test
    void GIVEN_nullStatus_WHEN_getOrderCodesHdr_THEN_returnNull() {
        assertNull(service.getOrderCodesHdr(null));
    }

    @Test
    void GIVEN_existingSectionControl_WHEN_getAutoGrossSample_THEN_returnDTO() {
        // GIVEN
        String sectionId = "SC01";
        String facilityId = "F001";
        SectionControlDTO expectedDto = new SectionControlDTO();

        when(rlSectionCtlRepository.findSectionControlDTOBySectionCode(sectionId, facilityId))
                .thenReturn(Optional.of(expectedDto));

        // WHEN
        SectionControlDTO result = service.getAutoGrossSample(sectionId, facilityId);

        // THEN
        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    @Test
    void GIVEN_missingSectionControl_WHEN_getAutoGrossSample_THEN_returnNull() {
        // GIVEN
        when(rlSectionCtlRepository.findSectionControlDTOBySectionCode("SC01", "F001"))
                .thenReturn(Optional.empty());

        // WHEN
        SectionControlDTO result = service.getAutoGrossSample("SC01", "F001");

        // THEN
        assertNull(result);
    }

    @Test
    void GIVEN_validInput_WHEN_getLocAccessType_THEN_returnLocAccessType() throws Exception {
        when(userDepartmentRepository.findSectionLocAccessType("F001", "U001", "SC01")).thenReturn("ACCESS");

        Method method = SpecimenScanServiceImpl.class.getDeclaredMethod("getLocAccessType", String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "F001", "U001", "SC01");

        assertEquals("ACCESS", result);
    }

    @Test
    void GIVEN_enableSlideImgYnY_WHEN_enableDisableHistoImgButton_THEN_returnDtoWithTrue() throws Exception {
        when(rlSectionCtlRepository.getEnableDisableHistoImgButton("SC01")).thenReturn("Y");

        Method method = SpecimenScanServiceImpl.class.getDeclaredMethod("enableDisableHistoImgButton", String.class);
        method.setAccessible(true);

        HistoImageButtonDto result = (HistoImageButtonDto) method.invoke(service, "SC01");

        assertTrue(result.getDigitalPathImageEnable());
        assertTrue(result.getDigitalPathImageVisible());
    }

    @Test
    void GIVEN_enableSlideImgYnN_WHEN_enableDisableHistoImgButton_THEN_returnDtoWithFalse() throws Exception {
        when(rlSectionCtlRepository.getEnableDisableHistoImgButton("SC01")).thenReturn("N");

        Method method = SpecimenScanServiceImpl.class.getDeclaredMethod("enableDisableHistoImgButton", String.class);
        method.setAccessible(true);

        HistoImageButtonDto result = (HistoImageButtonDto) method.invoke(service, "SC01");

        assertFalse(result.getDigitalPathImageEnable());
        assertFalse(result.getDigitalPathImageVisible());
    }

    @Test
    void GIVEN_validInputs_WHEN_checkUnitTechRevBd_THEN_returnSectionCode() throws Exception {
        List<Long> specimenNos = List.of(101L);
        List<String> sectionCodes = List.of("SC01");
        RlTechnicianReview review = new RlTechnicianReview();
        review.setSectionCode("SC01");

        when(btLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId("U100", "F001")).thenReturn(specimenNos);
        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId("F001", "U001")).thenReturn(sectionCodes);
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(specimenNos, "F001", sectionCodes)).thenReturn(review);

        Method method = SpecimenScanServiceImpl.class.getDeclaredMethod("checkUnitTechRevBd", String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "U100", "F001", "U001");

        assertEquals("SC01", result);
    }

    @Test
    void GIVEN_validInputs_WHEN_checkUnitTechRevBt_THEN_returnSectionCode() throws Exception {
        List<Long> specimenNos = List.of(202L);
        List<String> sectionCodes = List.of("SC02");
        RlTechnicianReview review = new RlTechnicianReview();
        review.setSectionCode("SC02");

        when(bdLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId("U200", "F002")).thenReturn(specimenNos);
        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId("F002", "U002")).thenReturn(sectionCodes);
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(specimenNos, "F002", sectionCodes)).thenReturn(review);

        Method method = SpecimenScanServiceImpl.class.getDeclaredMethod("checkUnitTechRevBt", String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "U200", "F002", "U002");

        assertEquals("SC02", result);
    }

    @Test
    void testGetBlRefferalDtls_whenChargeModeBAndLinkedPatientNull_shouldReturnRL7110() {
        // Arrange
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("CHARGE_POSTING_MODE", "B");
        resultMap.put("LINKED_PATIENT_ID", null); // explicitly null

        when(blAmReferralRepository.getBlReferalDtls("REF123")).thenReturn(resultMap);
        when(helperService.safeCastObjectToString("B")).thenReturn("B");

        // Act
        Map<String, String> result = service.getBlRefferalDtls("REF123");

        // Assert
        assertEquals("RL7110", result.get("ERR_TEXT"));
        assertEquals("10", result.get("ERR_CODE"));
    }

    @Test
    void testGetBlRefferalDtls_whenChargeModeAWithMissingFields_shouldReturnRL7111() {
        // Arrange
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("CHARGE_POSTING_MODE", "A");
        resultMap.put("BLNG_GRP_ID", null);
        resultMap.put("BLNG_CLASS_CODE", null);
        resultMap.put("CUST_CODE", null);

        when(blAmReferralRepository.getBlReferalDtls("REF124")).thenReturn(resultMap);
        when(helperService.safeCastObjectToString("A")).thenReturn("A");

        // Act
        Map<String, String> result = service.getBlRefferalDtls("REF124");

        // Assert
        assertEquals("RL7111", result.get("ERR_TEXT"));
        assertEquals("10", result.get("ERR_CODE"));
    }

    @Test
    void testGetSpecimenNo_whenSpecimenDetailsExist_shouldSetAllFields() throws Exception {
        // Arrange
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String userId = "USR001";
        String sectionCode = "SEC001";
        String performSiteCode = "SITE001";
        String locAccessType = "A";

        when(userDepartmentRepository.findSectionLocAccessType(facilityId, userId, sectionCode))
            .thenReturn(locAccessType);

        Object[] details = new Object[19];
        for (int i = 0; i < details.length; i++) {
            details[i] = i == 1 ? new Date() : "VAL" + i; // index 1 is date
            lenient().when(helperService.getArrayIndexSafely(details, i)).thenReturn(details[i]);
        }

        List<Object[]> specimenDetails = Collections.singletonList(details);

        when(rlRequestHeaderRepository.getSpecimenDetails(
            specimenNo, facilityId, sectionCode, locAccessType, performSiteCode))
            .thenReturn(specimenDetails);

        // Act
        SpecimenDetailDTO dto = service.getSpecimenNo(specimenNo, facilityId, userId, sectionCode, performSiteCode);

        // Assert
        assertEquals("VAL0", dto.getSourceCode());
        assertEquals(details[1], dto.getRegDateTime());
        assertEquals("VAL2", dto.getPatientId());
        assertEquals("VAL3", dto.getStatus());
        assertEquals("VAL4", dto.getEpisodeType());
        assertEquals("VAL6", dto.getReqCommCode1());
        assertEquals("VAL7", dto.getReqCommCode2());
        assertEquals("VAL8", dto.getReqCommCode3());
        assertEquals("VAL9", dto.getReqCommDesc1());
        assertEquals("VAL10", dto.getReqCommDesc2());
        assertEquals("VAL11", dto.getReqCommDesc3());
        assertEquals("VAL12", dto.getOrderId());
        assertEquals("VAL13", dto.getOrderTypeCode());
        assertEquals("VAL14", dto.getCancelled());
        assertEquals("VAL15", dto.getCategoryCode());
        assertEquals("VAL16", dto.getCategoryNumber());
        assertEquals("VAL17", dto.getCategoryYear());
        assertEquals("VAL18", dto.getHistologicalMarkerCode());
    }


    @Test
    void testGetOrderCodesHdr_shouldCatchExceptionAndReturnNull() {
        // Arrange: Pass null to cause NullPointerException on orderStatusType.matches()
        String orderStatusType = null;

        // Act
        String result = service.getOrderCodesHdr(orderStatusType);

        // Assert
        assertNull(result);
    }

    @Test
    void testFlGetSpecimenNo_whenFoundYnIsN_shouldThrowBusinessException() {
        // Arrange
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String userId = "USR001";
        String sectionCode = "SEC001";
        String performSiteCode = "SITE001";
        String languageId = "EN";

        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setAnatomyUserMarkerCode("MARK001");

        SpecimenDetailDTO mappedDto = new SpecimenDetailDTO();
        mappedDto.setPatientClass("PCLASS");

        EpisodeDto episodeDto = mock(EpisodeDto.class);
        when(episodeDto.getFoundYn()).thenReturn(Variables.N);

        when(rlRequestHeaderRepository.findRequestHeaderByCustomFilter(
            specimenNo, facilityId, sectionCode, "LOC_ACCESS", performSiteCode))
            .thenReturn(Optional.of(requestHeader));

        when(objectMapper.convertValue(requestHeader, SpecimenDetailDTO.class))
            .thenReturn(mappedDto);

        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(
            facilityId, "MARK001", languageId)).thenReturn("desc");

        doReturn("LOC_ACCESS").when(service).getLocAccessType(facilityId, userId, sectionCode);
        doReturn(episodeDto).when(service).getEpisodeTypeFromClass("PCLASS");

        when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7059, languageId))
            .thenReturn("Resolved error");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            service.flGetSpecimenNo(specimenNo, facilityId, userId, sectionCode, performSiteCode, languageId)
        );

        assertEquals(ErrorCodes.ERROR_RL7059 + "- Resolved error", ex.getExceptionMessage());
    }

    @Test
    void testFlGetSpecimenNo_whenFoundYnIsY_shouldReturnSpecimenDetailDTO() {
        // Arrange
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String userId = "USR001";
        String sectionCode = "SEC001";
        String performSiteCode = "SITE001";
        String languageId = "EN";

        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setAnatomyUserMarkerCode("MARK001");

        SpecimenDetailDTO mappedDto = new SpecimenDetailDTO();
        mappedDto.setPatientClass("PCLASS");

        EpisodeDto episodeDto = mock(EpisodeDto.class);
        when(episodeDto.getFoundYn()).thenReturn(Variables.Y);

        when(service.getLocAccessType(facilityId, userId, sectionCode)).thenReturn("LOC_ACCESS");
        when(rlRequestHeaderRepository.findRequestHeaderByCustomFilter(specimenNo, facilityId, sectionCode, "LOC_ACCESS", performSiteCode))
            .thenReturn(Optional.of(requestHeader));
        when(objectMapper.convertValue(requestHeader, SpecimenDetailDTO.class)).thenReturn(mappedDto);
        when(rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(facilityId, "MARK001", languageId))
            .thenReturn("DESC");
        when(service.getEpisodeTypeFromClass("PCLASS")).thenReturn(episodeDto);

        // Act
        SpecimenDetailDTO result = service.flGetSpecimenNo(specimenNo, facilityId, userId, sectionCode, performSiteCode, languageId);

        // Assert
        assertNotNull(result);
        assertEquals("DESC", result.getHistologicalMarkerDesc());
    }

    @Test
    void testGetSpecimenNo_whenSomeFieldsAreNull_shouldHandleGracefully() throws Exception {
        // Arrange
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String userId = "USR001";
        String sectionCode = "SEC001";
        String performSiteCode = "SITE001";
        String locAccessType = "A";

        when(userDepartmentRepository.findSectionLocAccessType(facilityId, userId, sectionCode))
            .thenReturn(locAccessType);

        Object[] details = new Object[19];
        // Simulate some fields as null to cover the "else" of ternary
        details[0] = null;  // SourceCode
        details[1] = null;  // RegDateTime
        details[2] = null;  // PatientId
        details[3] = "VAL3"; // Valid
        details[17] = null; // CategoryYear
        details[18] = "VAL18";

        for (int i = 0; i < details.length; i++) {
            lenient().when(helperService.getArrayIndexSafely(details, i)).thenReturn(details[i]);
        }

        List<Object[]> specimenDetails = Collections.singletonList(details);

        when(rlRequestHeaderRepository.getSpecimenDetails(
            specimenNo, facilityId, sectionCode, locAccessType, performSiteCode))
            .thenReturn(specimenDetails);

        // Act
        SpecimenDetailDTO dto = service.getSpecimenNo(specimenNo, facilityId, userId, sectionCode, performSiteCode);

        // Assert
        assertNull(dto.getSourceCode());
        assertNull(dto.getRegDateTime());
        assertNull(dto.getPatientId());
        assertEquals("VAL3", dto.getStatus()); // Only this is non-null
        assertNull(dto.getCategoryYear());     // explicitly null
        assertEquals("VAL18", dto.getHistologicalMarkerCode());
    }

    @Test
    void testCheckConfidentialAccess_shouldAssignPSectionCodeAndBreakLoop() throws Exception {
        // Arrange
        Long specimenNo = 1L;
        String facilityId = "FAC001";
        String userId = "USR001";
        String languageId = "EN";
        String confidentialYn = "Y";
        String expectedSectionCode = "SEC001";

        Object[] testCodeAndSection = new Object[]{"TEST001", expectedSectionCode};
        List<Object[]> testCodeAndSectionList = Collections.singletonList(testCodeAndSection);

        when(rlTestResultRepository.findTestCodeAndSectionCodeBySpecimenAndFacility(specimenNo, facilityId))
            .thenReturn(testCodeAndSectionList);

        when(rlTestResultRepository.findConfidentialYnByTestCodeAndSectionCode("TEST001", expectedSectionCode))
            .thenReturn(confidentialYn);

        when(userDeptViewResultsRepository.findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(
            expectedSectionCode, facilityId, userId))
            .thenReturn(Optional.of("Y"));

        // Act
        service.checkConfidentialAccess(specimenNo, facilityId, userId, languageId);

        // Assert
        verify(rlTestResultRepository).findConfidentialYnByTestCodeAndSectionCode("TEST001", expectedSectionCode);
        verify(userDeptViewResultsRepository).findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(
            expectedSectionCode, facilityId, userId);
    }

    @Test
    void testGetBlReferralDtls_whenErrorCodeAndTextAreNull_shouldSetNullInResultReturn() {
        // Arrange
        String referalCode = "REF123";
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("CHARGE_POSTING_MODE", "B");
        resultMap.put("LINKED_PATIENT_ID", "P123");
        resultMap.put("BLNG_GRP_ID", "GRP001");
        resultMap.put("BLNG_CLASS_CODE", "CLS001");
        resultMap.put("CUST_CODE", "CUST001");
        resultMap.put("ERR_CODE", null);  // covers null case
        resultMap.put("ERR_TEXT", null);  // covers null case

        when(blAmReferralRepository.getBlReferalDtls(referalCode)).thenReturn(resultMap);
        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0)); // dynamic stub

        // Act
        Map<String, String> result = service.getBlRefferalDtls(referalCode);

        // Assert
        assertEquals("B", result.get("CHARGE_POSTING_MODE"));
        assertEquals("P123", result.get("LINKED_PATIENT_ID"));
        assertEquals("GRP001", result.get("BLNG_GRP_ID"));
        assertEquals("CLS001", result.get("BLNG_CLASS_CODE"));
        assertEquals("CUST001", result.get("CUST_CODE"));
        assertNull(result.get("ERR_CODE")); // <== Covers null case
        assertNull(result.get("ERR_TEXT")); // <== Covers null case
    }





}

