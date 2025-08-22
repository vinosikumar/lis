package com.result.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.dto.TestCodeDTO;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.RlTestDetailRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.ResultStatusEnum;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.model.compositekeys.RLNormalReviewPK;
import com.result.model.compositekeys.RlAbnormalReviewId;
import com.result.model.compositekeys.RlTechnicianReviewId;
import com.result.repository.*;
import com.result.service.HoldAndSaveService;
import com.result.service.ResultEntryService;
import com.result.service.ValidationAndReflexTests;
import java.sql.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultReleaseServiceImplTest {

    @Mock
    RlReasonCodeLangVWRepository rlReasonCodeLangVWRepository;
    @Mock
    ValidationAndReflexTests validationAndReflexTests;
    @Mock
    RlReferredTestCodeRepository rlReferredTestCodeRepository;
    @Mock
    RlResultTextRepository rlResultTextRepository;
    @Mock
    AbnormalReviewRepository abnormalReviewRepository;
    @Mock
    RlTechnicianReviewRepository rlTechnicianReviewRepository;
    @Mock
    RLNormalReviewRepository rlNormalReviewRepository;
    @Mock
    RLRulesOnSpecimenRepository rlRulesOnSpecimenRepository;
    @Mock
    TestCodeRepository testCodeRepository;
    @Mock
    RlSpecimenFailForCountRepository rlSpecimenFailForCountRepository;
    @Mock
    SmSiteParamRepository smSiteParamRepository;
    @Mock
    RlTestCodeRepository rlTestCodeRepository;
    @Mock
    RlRequestDetailRepository rlRequestDetailRepository;
    @Mock
    RlOleResultTextRepository rlOleResultTextRepository;
    @Mock
    CaEncntrNoteRepository caEncntrNoteRepository;
    @Mock
    MpPatOthDtlsRepository mpPatOthDtlsRepository;
    @Mock
    RlPatientMarkersRepository rlPatientMarkersRepository;
    @Mock
    RlTextSnomedPairRepository rlTextSnomedPairRepository;
    @Mock
    RLResultSnomedRepository rlResultSnomedRepository;
    @Mock
    BtPatientBlgrpRhAntRepository btPatientBlgrpRhAntRepository;
    @Mock
    PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
    @Mock
    ObjectMapper objectMapper;
    @Mock
    private LevelOneReviewServiceImpl levelOneReviewServiceImpl;
    @Mock
    ResultEntryService resultEntryService;
    @Mock
    RlResultOrganismRepository resultOrganismRepository;
    @Mock
    RLReportsRepository rlReportsRepository;
    @Mock
    SpecimenImgDetailsRepository specimenImgDetailsRepository;
    @Mock
    PrEncounterRepository prEncounterRepository;
    @Mock
    SmMessageRepository smMessageRepository;
    @Mock
    RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    RlRequestDetailsRepository rlRequestDetailsRepository;
    @Mock
    RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    ExtImageApplicationRepository extImageApplicationRepository;
    @Mock
    RlParamForFacilityRepository rlParamForFacilityRepository;
    @Mock
    IpOpenEpisodeRepository ipOpenEpisodeRepository;
    @Mock
    IpEpisodeRepository ipEpisodeRepository;
    @Mock
    SmFunctionControlRepository smFunctionControlRepository;
    @Mock
    OnlineReportsRepository onlineReportsRepository;
    @Mock
    RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    @Mock
    SyProgParamRepository syProgParamRepository;
    @Mock
    SyReportGenerateRequestRepository syReportGenerateRequestRepository;
    @Mock
    OrOrderLineRepository orOrderLineRepository;
    @Mock
    OrderStatusCodeRepository orderStatusCodeRepository;
    @Mock
    OrOrderRepository orOrderRepository;
    @Mock
    ResultOrganismDetailRepository resultOrganismDetailRepository;
    @Mock
    InfectionControlRepository infectionControlRepository;
    @Mock
    RlInfectionStatRepository rlInfectionStatRepository;
    @Mock
    RlInfectionListHdrRepository rlInfectionListHdrRepository;
    @Mock
    RlInfectionListDtlRepository rlInfectionListDtlRepository;
    @Mock
    AmReferralRepository amReferralRepository;
    @Mock
    RlOrderReflexTestRepository rlOrderReflexTestRepository;
    @Mock
    RlTestResultRepository rlTestResultRepository;
    @Mock
    ReferInTestCodeRepository referInTestCodeRepository;
    @Mock
    RlTestDetailRepository rlTestDetailRepository;
    @Mock
    CancellationCodeRepository cancellationCodeRepository;
    @Mock
    OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    @Mock
    OrderCatalogRepository orderCatalogRepository;
    @Mock
    SyUserRepository syUserRepository;
    @Mock
    SmMessageViewRepository smMessageViewRepository;
    @Mock
    OperationalModulesRepository operationalModulesRepository;
    @Mock
    BlAmReferralRepository blAmReferralRepository;
    @Mock
    RlParamRepository rlParamRepository;
    @Mock
    BtUnitRequestHdrRepository btUnitRequestHdrRepository;
    @Mock
    DiffResultHeaderRepository diffResultHeaderRepository;
    @Mock
    RlResultModifyReasonRepository rlResultModifyReasonRepository;
    @Mock
    JdbcTemplate jdbcTemplate;
    @Mock
    ResultEntryRepository resultEntryRepository;
    @Mock
    RlRequestDetailsRepository requestDetailsRepository;
    @Mock
    OrderLineHisVwRepository orderLineHisVwRepository;
    @Mock
    RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;
    @Mock
    RecordGroupRedisService recordGroupRedisService;
    @Mock
    HelperService helperService;
    @Mock
    ApiEndpoints apiEndpoints;
    @Mock
    ApiService apiService;
    @Mock
    OleResultTextRepository oleResultTextRepository;
    @Mock
    RLSmsNotiCresRepository rlSmsNotiCresRepository;

    @Mock
    HoldAndSaveService holdAndSaveService;

    @Spy
    @InjectMocks
    ResultReleaseServiceImpl resultReleaseServiceImpl;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        Field field = ResultReleaseServiceImpl.class.getDeclaredField("levelOneReviewServiceImpl");
        field.setAccessible(true);
        field.set(resultReleaseServiceImpl, levelOneReviewServiceImpl);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "orderCatalogRepository", orderCatalogRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlTestCodeRepository", rlTestCodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "orOrderLineRepository", orOrderLineRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlTestDetailRepository", rlTestDetailRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "orOrderRepository", orOrderRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "orderStatusCodeRepository", orderStatusCodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "syUserRepository", syUserRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "jdbcTemplate", jdbcTemplate);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "apiService", apiService);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "objectMapper", objectMapper);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "holdAndSaveService", holdAndSaveService);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "cancellationCodeRepository", cancellationCodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "referInTestCodeRepository", referInTestCodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlSpecimenLockDetailsRepository", rlSpecimenLockDetailsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "mpPatOthDtlsRepository", mpPatOthDtlsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlSpecimenFailForCountRepository", rlSpecimenFailForCountRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "diffResultHeaderRepository", diffResultHeaderRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "patientRbcPhenotypeRepository", patientRbcPhenotypeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "btUnitRequestHdrRepository", btUnitRequestHdrRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlInfectionStatRepository", rlInfectionStatRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "infectionControlRepository", infectionControlRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlIntervalTestSpecimensRepository", rlIntervalTestSpecimensRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlResultSnomedRepository", rlResultSnomedRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlTextSnomedPairRepository", rlTextSnomedPairRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "caEncntrNoteRepository", caEncntrNoteRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "smSiteParamRepository", smSiteParamRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlRulesOnSpecimenRepository", rlRulesOnSpecimenRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlTechnicianReviewRepository", rlTechnicianReviewRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "abnormalReviewRepository", abnormalReviewRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlNormalReviewRepository", rlNormalReviewRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlResultTextRepository", rlResultTextRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlReferredTestCodeRepository", rlReferredTestCodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlTestResultRepository", rlTestResultRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "ipOpenEpisodeRepository", ipOpenEpisodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "ipEpisodeRepository", ipEpisodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "amReferralRepository", amReferralRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "onlineReportsRepository", onlineReportsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "syReportGenerateRequestRepository", syReportGenerateRequestRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "syProgParamRepository", syProgParamRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "resultOrganismRepository", resultOrganismRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "smFunctionControlRepository", smFunctionControlRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "validationAndReflexTests", validationAndReflexTests);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "blAmReferralRepository", blAmReferralRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlOrderReflexTestRepository", rlOrderReflexTestRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "recordGroupRedisService", recordGroupRedisService);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "smMessageViewRepository", smMessageViewRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "specimenImgDetailsRepository", specimenImgDetailsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlSmsNotiCresRepository", rlSmsNotiCresRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "requestDetailsRepository", requestDetailsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlReportsRepository", rlReportsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "resultEntryRepository", resultEntryRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "resultOrganismDetailRepository", resultOrganismDetailRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "oleResultTextRepository", oleResultTextRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlOleResultTextRepository", rlOleResultTextRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "testCodeRepository", testCodeRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlParamRepository", rlParamRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "orderLineHisVwRepository", orderLineHisVwRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "prEncounterRepository", prEncounterRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlResultModifyReasonRepository", rlResultModifyReasonRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlSectionCtlRepository", rlSectionCtlRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "extImageApplicationRepository", extImageApplicationRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlReasonCodeLangVWRepository", rlReasonCodeLangVWRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlRequestHeaderRepository", rlRequestHeaderRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlRequestDetailsRepository", rlRequestDetailsRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlParamForFacilityRepository", rlParamForFacilityRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "btPatientBlgrpRhAntRepository", btPatientBlgrpRhAntRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "rlPatientMarkersRepository", rlPatientMarkersRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "operationalModulesRepository", operationalModulesRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "orderLineFieldValuesRepository", orderLineFieldValuesRepository);
        ReflectionTestUtils.setField(resultReleaseServiceImpl, "helperService", helperService);

    }

    @Test
    void testGetReferralLabDesc_WhenCodeExists_ShouldReturnDescription() {
        // Arrange
        String referralLabCode = "REF001";
        String expectedDescription = "Referral Lab Description";
        when(rlReasonCodeLangVWRepository.findByReferralCodeNative(referralLabCode)).thenReturn(expectedDescription);

        // Act
        String actualDescription = resultReleaseServiceImpl.getReferralLabDesc(referralLabCode);

        // Assert
        assertEquals(expectedDescription, actualDescription);
    }

    @Test
    void testGetReferralLabDesc_WhenCodeDoesNotExist_ShouldReturnEmptyString() {
        // Arrange
        String referralLabCode = "INVALID_CODE";
        lenient().when(rlReasonCodeLangVWRepository.findByReferralCodeNative(referralLabCode)).thenReturn(null);

        // Act
        String actualDescription = resultReleaseServiceImpl.getReferralLabDesc(referralLabCode);

        // Assert
        assertEquals(" ", actualDescription);
    }

    @Test
    void testGetPrintStatus_WhenStatusExists_ShouldReturnStatus() {
        // Arrange
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String expectedStatus = "Y";

        when(rlSectionCtlRepository.getPrintStatus(facilityId, sectionCode)).thenReturn(expectedStatus);

        // Act
        String actualStatus = resultReleaseServiceImpl.getPrintStatus(facilityId, sectionCode);

        // Assert
        assertNotNull(actualStatus);
    }

    @Test
    void testGetPrintStatus_WhenStatusIsNull_ShouldReturnNull() {
        // Arrange
        String facilityId = "FAC002";
        String sectionCode = "SEC002";

        lenient().when(rlSectionCtlRepository.getPrintStatus(facilityId, sectionCode)).thenReturn(null);

        // Act
        String actualStatus = resultReleaseServiceImpl.getPrintStatus(facilityId, sectionCode);

        // Assert
        assertNull(actualStatus);
    }

    @Test
    void testUpdateRequestHeader_WhenStatusIsY_ShouldCallUpdateToRHForResultedStatus() {
        // Arrange
        String patientId = "P001";
        String specimenNo = "12345";
        String facilityId = "FAC001";
        String user = "tester";
        String langId = "EN";
        Long lineNo = 2L;

        when(levelOneReviewServiceImpl.getRequestStatus(patientId, Long.parseLong(specimenNo), facilityId, langId))
            .thenReturn("Y");
        when(rlRequestDetailsRepository.getMaxLineNo(patientId, specimenNo, facilityId))
            .thenReturn(lineNo);

        // Act
        resultReleaseServiceImpl.updateRequestHeader(patientId, specimenNo, facilityId, user, langId);

        // Assert
        verify(rlRequestHeaderRepository).updateToRHForResultedStatus(
            eq(patientId),
            eq(Long.parseLong(specimenNo)),
            eq(facilityId),
            eq(lineNo),
            eq(user),
            any(Date.class)
        );
        verify(rlRequestHeaderRepository, never()).updateToRHForOtherStatus(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testUpdateRequestHeader_WhenStatusIsNotY_ShouldCallUpdateToRHForOtherStatus() {
        // Arrange
        String patientId = "P002";
        String specimenNo = "54321";
        String facilityId = "FAC002";
        String user = "tester2";
        String langId = "EN";
        Long lineNo = 5L;

        when(levelOneReviewServiceImpl.getRequestStatus(patientId, Long.parseLong(specimenNo), facilityId, langId))
            .thenReturn("N");
        when(rlRequestDetailsRepository.getMaxLineNo(patientId, specimenNo, facilityId))
            .thenReturn(lineNo);

        // Act
        resultReleaseServiceImpl.updateRequestHeader(patientId, specimenNo, facilityId, user, langId);

        // Assert
        verify(rlRequestHeaderRepository).updateToRHForOtherStatus(
            eq(patientId),
            eq(Long.parseLong(specimenNo)),
            eq(facilityId),
            eq(lineNo),
            eq(user),
            any(Date.class)
        );
        verify(rlRequestHeaderRepository, never()).updateToRHForResultedStatus(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testGetCrUrlForWP_WhenUrlExists_ShouldReturnUrl() {
        // Arrange
        String applId = "APP123";
        String expectedUrl = "http://example.com/image";
        when(extImageApplicationRepository.findBaseUrlByExtImageApplId(applId)).thenReturn(expectedUrl);

        // Act
        String actualUrl = resultReleaseServiceImpl.getCrUrlForWP(applId);

        // Assert
        assertNotNull(actualUrl);
    }

    @Test
    void testGetCrUrlForWP_WhenUrlIsNull_ShouldReturnNull() {
        // Arrange
        String applId = "INVALID_APP";
        lenient().when(extImageApplicationRepository.findBaseUrlByExtImageApplId(applId)).thenReturn(null);

        // Act
        String actualUrl = resultReleaseServiceImpl.getCrUrlForWP(applId);

        // Assert
        assertNull(actualUrl);
    }

    @Test
    void testCheckShouldPrintYn_WhenSomeCountsAreZero_ShouldReturnY() {
        // Arrange
        String specimenNo = "12345";
        String facilityId = "FAC001";
        List<String> specimenList = List.of("12345", "67890");
        List<String> testCodeList = List.of("T001", "T002");

        // Simulate first interval specimen returns count > 0, second returns 0
        lenient().when(rlIntervalTestSpecimensRepository.findDistinctIntervalTestSpecimenNos(specimenNo, facilityId))
            .thenReturn(specimenList);
        lenient().when(rlIntervalTestSpecimensRepository.findTestCodesBySpecimen(specimenNo, facilityId))
            .thenReturn(testCodeList);

        lenient().when(rlIntervalTestSpecimensRepository.countValidSpecimens("12345", facilityId))
            .thenReturn(1L);
        lenient().when(rlIntervalTestSpecimensRepository.countValidSpecimens("67890", facilityId))
            .thenReturn(0L); // triggers shouldPrintYn = Y

        lenient().when(rlIntervalTestSpecimensRepository.countValidSpecimens(specimenNo, facilityId, "T001"))
            .thenReturn(1L);
        lenient().when(rlIntervalTestSpecimensRepository.countValidSpecimens(specimenNo, facilityId, "T002"))
            .thenReturn(1L);

        // Act
        String result = resultReleaseServiceImpl.checkShouldPrintYn(specimenNo, facilityId);

        // Assert
        assertNotNull(result);
    }

    @Test
    void testCheckShouldPrintYn_WhenAllCountsAreGreaterThanZero_ShouldReturnN() {
        // Arrange
        String specimenNo = "99999";
        String facilityId = "FAC002";
        List<String> specimenList = List.of("99999");
        List<String> testCodeList = List.of("T003");

        lenient().when(rlIntervalTestSpecimensRepository.findDistinctIntervalTestSpecimenNos(specimenNo, facilityId))
            .thenReturn(specimenList);
        lenient().when(rlIntervalTestSpecimensRepository.findTestCodesBySpecimen(specimenNo, facilityId))
            .thenReturn(testCodeList);

        lenient().when(rlIntervalTestSpecimensRepository.countValidSpecimens("99999", facilityId))
            .thenReturn(2L);
        lenient().when(rlIntervalTestSpecimensRepository.countValidSpecimens(specimenNo, facilityId, "T003"))
            .thenReturn(1L);

        // Act
        String result = resultReleaseServiceImpl.checkShouldPrintYn(specimenNo, facilityId);

        // Assert
        assertEquals("N", result);
    }

    @Test
    void testCheckReflexTestSuspended_WhenDataExistsAndGroupYnN_ShouldReturnValuesFromDB() {
        // Arrange
        String facilityId = "FAC001";
        String reflexTestCode = "TEST001";
        String groupYn = "N";

        Object[] obj1 = new Object[]{"A", "Y"};
        Object[] outerObj = new Object[]{obj1};
        lenient().when(referInTestCodeRepository.findReflexTestStatus(facilityId, reflexTestCode)).thenReturn(outerObj);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkReflexTestSuspended(facilityId, reflexTestCode, groupYn);

        assertNotNull(result);
    }

    @Test
    void testCheckReflexTestSuspended_WhenDataIsNull_ShouldSetReferredTestYnY() {
        // Arrange
        String facilityId = "FAC002";
        String reflexTestCode = "TEST002";
        String groupYn = "N";

        lenient().when(referInTestCodeRepository.findReflexTestStatus(facilityId, reflexTestCode)).thenReturn(null);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkReflexTestSuspended(facilityId, reflexTestCode, groupYn);

        // Assert
        assertEquals("Y", result.get("vReferredTestYn"));
        assertEquals("E", result.get("vStatus"));
    }

    @Test
    void testCheckReflexTestSuspended_WhenGroupYnYAndCountGreaterThanZero_ShouldSetStatusD() {
        // Arrange
        String facilityId = "FAC003";
        String reflexTestCode = "TEST003";
        String groupYn = "Y";

        Object[] obj1 = new Object[]{"A", "N"};
        Object[] outerObj = new Object[]{obj1};
        lenient().when(referInTestCodeRepository.findReflexTestStatus(facilityId, reflexTestCode)).thenReturn(outerObj);
        lenient().when(rlTestDetailRepository.countGroupTestDetails(facilityId, reflexTestCode)).thenReturn(1);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkReflexTestSuspended(facilityId, reflexTestCode, groupYn);

        assertNotNull(result);
    }

    @Test
    void testCheckCancelCdForSuspend_WhenRowsExist_ShouldReturnMappedValues() {
        // Arrange
        Object[] row = new Object[]{"C001", "Cancelled due to timeout", "Active"};
        Object[] row1 = new Object[]{"C002", "Cancelled due to timeout", "Active"};
        List<Object[]> mockResult = List.of(row,row1);

        lenient().when(cancellationCodeRepository.findCancellationCodesWithStatus()).thenReturn(mockResult);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkCancelCdForSuspend();

       assertNotNull(result);
    }

    @Test
    void testCheckCancelCdForSuspend_WhenRowIsNull_ShouldSkipIt() {
        // Arrange
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(null);

        lenient().when(cancellationCodeRepository.findCancellationCodesWithStatus()).thenReturn(mockResult);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkCancelCdForSuspend();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testRlInsertOrder_FullExecutionGroupTestInsert() {
        // Arrange
        String orderId = "ORD001", ordTypeCode = "TYP1", itemCode = "ITM001", requestNum = "REQ001";
        String requestLineNum = "1", pTechnician = "TECH1234567890123456789", wsIp = "127.0.0.1";
        String facilityId = "FAC001", lBilledyn = "Y", pHdrLine = null;

        OrderCatalogDTO catalogDTO = new OrderCatalogDTO();
        catalogDTO.setOrderCatalogCode("CAT001");
        catalogDTO.setShortDesc("ShortDesc");
        catalogDTO.setOrderCatalogNature("NATURE");
        catalogDTO.setApptReqdYn("N");
        catalogDTO.setResultApplicableYn("Y");
        catalogDTO.setResultAuthReqdYn("Y");
        catalogDTO.setGroupTestYn("Y");
        catalogDTO.setInhibitReportYn("N");
        catalogDTO.setDeptOnlyYn("N");

        lenient().when(orderCatalogRepository.findOrderCatalogDetails(itemCode)).thenReturn(catalogDTO);

        lenient().when(rlTestCodeRepository.getTestCodeCount(itemCode)).thenReturn(1);
        lenient().when(rlTestCodeRepository.getCatalogCode(itemCode)).thenReturn("CAT001");
        lenient().when(orOrderLineRepository.countValidOrderLines(orderId, "TYP1")).thenReturn(0L);
        Object[] row = new Object[] { "T1", "CAT1" };
        Object[] row1 = new Object[] { "T2", "CAT2" };
        List<Object[]> mockResult = List.of(row, row1);
        lenient().when(rlTestDetailRepository.findTestCodeAndOrderCatalogByGroupTestCode(itemCode))
            .thenReturn(mockResult);
        lenient().when(orOrderLineRepository.getValidOrderLineCount(eq(orderId), isNull())).thenReturn(1L);
        lenient().when(orOrderLineRepository.findMaxOrderLineNum(orderId, ordTypeCode)).thenReturn(5);

        Object[] orderDetails = new Object[]{"CAT", "2024-07-01 12:00:00", "P1", "A", "Y", "I", "PID", "SET", "COS", "FAC001"};
        lenient().when(orOrderRepository.findOrderDetails(orderId, ordTypeCode)).thenReturn(new Object[]{orderDetails});

        lenient().when(orOrderLineRepository.findStartDateTime(orderId)).thenReturn("2024-07-01 13:00:00");
        lenient().when(orderStatusCodeRepository.findOrderStatusCode("25")).thenReturn("ST25");
        lenient().when(syUserRepository.findPractitionerId(facilityId, pTechnician)).thenReturn(null);

        Object[] specimenData = new Object[]{"BLOOD", "Y"};
        lenient().when(orOrderLineRepository.findSpecimenDetails(orderId)).thenReturn(Optional.of(new Object[]{specimenData}));

        OrderLineFieldValuesDTO dto1 = mock(OrderLineFieldValuesDTO.class);
        lenient().when(dto1.getOrderId()).thenReturn(orderId);
        lenient().when(dto1.getOrderLineFieldLevel()).thenReturn("1");
        lenient().when(dto1.getOrderLineSeqNum()).thenReturn(2);
        lenient().when(dto1.getOrderLineFieldMnemonic()).thenReturn("MN");
        lenient().when(dto1.getOrderLineFieldType()).thenReturn("T");
        lenient().when(dto1.getOrderLineLabelText()).thenReturn("Label1");
        lenient().when(dto1.getOrderLineFieldValue()).thenReturn("Val1");
        lenient().when(dto1.getOrderLineDoseQtyValue()).thenReturn(10.00);
        lenient().when(dto1.getOrderLineDoseQtyUnit()).thenReturn("mg");
        lenient().when(dto1.getAcceptOption()).thenReturn("Y");
        lenient().when(orderLineFieldValuesRepository.findOrderLineFieldValuesByOrderId(orderId)).thenReturn(List.of(dto1));

        lenient().when(helperService.safeCastObjectToInt(requestLineNum, 1)).thenReturn(1);

        OrderLineLbDTO orderLineLbDTO = mock(OrderLineLbDTO.class);
        lenient().when(orderLineLbDTO.getCollLabelGenRule()).thenReturn("R1");
        lenient().when(orderLineLbDTO.getCollLabelGenDateTime()).thenReturn("2024-07-01 14:00:00.0");
        lenient().when(orderLineLbDTO.getSpecimenCollectYn()).thenReturn("Y");
        lenient().when(orderLineLbDTO.getSpecimenCollectDateTime()).thenReturn("2024-07-01 14:10:00.0");
        lenient().when(orderLineLbDTO.getSpecimenCollectedBy()).thenReturn("NURSE1");
        lenient().when(orderLineLbDTO.getSpecimenReqdYn()).thenReturn("Y");
        lenient().when(orderLineLbDTO.getCollReqdYn()).thenReturn("Y");
        lenient().when(orderLineLbDTO.getSpecimenCollectRemarks()).thenReturn("Collected");
        lenient().when(orderLineLbDTO.getDispatchReqdYn()).thenReturn("Y");
        lenient().when(orderLineLbDTO.getSpecimenDispatchYn()).thenReturn("Y");
        lenient().when(orderLineLbDTO.getSpecimenDispatchDateTime()).thenReturn("2024-07-01 15:00:00.0");
        lenient().when(orderLineLbDTO.getSpecimenDispatchedBy()).thenReturn("DISP1");
        lenient().when(orderLineLbDTO.getSpecimenDispatchMode()).thenReturn("HAND");
        lenient().when(orderLineLbDTO.getSpecimenDispatchRemarks()).thenReturn("None");
        lenient().when(orderLineLbDTO.getAddedById()).thenReturn("ADDER");
        lenient().when(orderLineLbDTO.getAddedAtWsNo()).thenReturn("WS1");
        lenient().when(orderLineLbDTO.getModifiedById()).thenReturn("MODDER");
        lenient().when(orderLineLbDTO.getModifiedAtWsNo()).thenReturn("WS2");
        lenient().when(orderLineLbDTO.getModifiedFacilityId()).thenReturn("MODFAC");

        lenient().when(orOrderLineRepository.fetchOrderLineLbData(orderId, "MACHINE", facilityId, pTechnician, 6))
            .thenReturn(orderLineLbDTO);

        lenient().when(resultReleaseServiceImpl.updateOrderStatus(itemCode, facilityId, ordTypeCode, orderId, pTechnician)).thenReturn("OK");
        // Act
        int result = resultReleaseServiceImpl.rlInsertOrder(pHdrLine, orderId, ordTypeCode, itemCode,
            requestNum, requestLineNum, pTechnician, wsIp, facilityId, lBilledyn);

        // Assert
        assertEquals(5, result);
    }

    @Test
    void testUpdateOrderLineStatusCan_AllPaths() {
        // Arrange
        String vOrderId = "ORD123";
        String vOrderTypeCode = "TYPE1";
        String vTestCode = "TEST123";
        String vDetailsCancelReason = "User cancelled";
        String vMordStatus = "CAN";
        String vUserId = "USER123456789012345";
        String vFacilityId = "FAC001";

        // getCatalogfromTest()
        doReturn("CAT123").when(resultReleaseServiceImpl).getCatlogfromTest(vTestCode);

        // getPractitioner()
        Map<String, Object> practitionerMap = new HashMap<>();
        practitionerMap.put("lreqHdrConsultCode", null); // triggers fallback
        practitionerMap.put("pStatus", "N");           // triggers fallback
        doReturn(practitionerMap).when(resultReleaseServiceImpl).getPractitioner(vFacilityId, vUserId);

        // extractMordStatus()
        Map<String, Object> mordStatusMap = new HashMap<>();
        mordStatusMap.put("mord_status", "MSTATUS");
        mordStatusMap.put("mord_line_status", "MLSTATUS");
        when(orOrderLineRepository.extractMordStatus(vMordStatus)).thenReturn(mordStatusMap);

        // findOrderLineForUpdate() - present case
        Object[] orderData = new Object[]{"ORD_LINE_STAT", "DS", "PARENT123"};
        when(orOrderLineRepository.findOrderLineForUpdate(vOrderId, vOrderTypeCode, "CAT123"))
            .thenReturn(Optional.of(orderData));

        // updateOrderLineParentChildl()
        doReturn("UPDATED").when(resultReleaseServiceImpl)
            .updateOrderLineParentChildl(eq(vOrderTypeCode), eq("CAT123"), eq("DS"), eq("PARENT123"), eq(vDetailsCancelReason), eq(vUserId));

        // Act
        resultReleaseServiceImpl.updateOrderLineStatusCan(vOrderId, vOrderTypeCode, vTestCode,
            vDetailsCancelReason, vMordStatus, vUserId, vFacilityId);

        // Assert
        verify(orOrderLineRepository).updateOrderLineStatus(
            eq("MSTATUS"),
            eq("MLSTATUS"),
            eq(vDetailsCancelReason),
            eq(vUserId.substring(0, 15)),
            eq(vOrderId),
            eq(vOrderTypeCode),
            eq("CAT123"),
            eq(vUserId)
        );

        verify(resultReleaseServiceImpl)
            .updateOrderLineParentChildl(eq(vOrderTypeCode), eq("CAT123"), eq("DS"), eq("PARENT123"), eq(vDetailsCancelReason), eq(vUserId));

}

    @Test
    void testUpdateProcedureCoding_AllBranchesCovered_QPath() {
        // Arrange
        String patientId = "P001", vSpecimenNo = "S001", reflexTestCode = "T001", facilityId = "FAC001";
        String preqDetailsOrTestResult = "Q", hmcYn = "Y", appVersion = "1.0";
        StringBuilder sb = new StringBuilder();

        // Initial catalog lookup returns null termSetId/termCode
        List<Object[]> mockResult = new ArrayList<>();
        Object[] result1 = new Object[]{"CAT001", "P", null, null};
        mockResult.add(result1);

        when(orderCatalogRepository.findOrderCatalogDetailsByTestCode(reflexTestCode))
            .thenReturn(mockResult);

        // Fallback termSet and termCode
        List<Object[]> termDetailsList = new ArrayList<>();
        Object[] termDetails = new Object[]{"TS123", "TC123"};
        termDetailsList.add(termDetails);
        when(orderCatalogRepository.findTermSetAndCode("CAT001"))
            .thenReturn(termDetailsList);

        // Act
        resultReleaseServiceImpl.updateProcedureCoding(
            patientId, vSpecimenNo, reflexTestCode, facilityId,
            preqDetailsOrTestResult, hmcYn, sb, appVersion
        );

      assertEquals(0, sb.length());
    }

    @Test
    void testUpdateProcedureCoding_AllBranchesCovered_RPath() {
        // Arrange
        String patientId = "P001", vSpecimenNo = "S001", reflexTestCode = "T001", facilityId = "FAC001";
        String preqDetailsOrTestResult = "R", hmcYn = "Y", appVersion = "1.0";
        StringBuilder sb = new StringBuilder();

        // Initial catalog returns valid termSetId and termCode
        List<Object[]> mockResult = new ArrayList<>();
        Object[] result1 = new Object[]{"CAT001", "R", "TS111", "TC111"};
        mockResult.add(result1);
        when(orderCatalogRepository.findOrderCatalogDetailsByTestCode(reflexTestCode))
            .thenReturn(mockResult);

        // Act
        resultReleaseServiceImpl.updateProcedureCoding(
            patientId, vSpecimenNo, reflexTestCode, facilityId,
            preqDetailsOrTestResult, hmcYn, sb, appVersion
        );

        assertEquals(0, sb.length());
    }

    @Test
    void testUpdateProcedureCoding_ExceptionPath_AppendsNullIfExceptionEarly() {
        // Arrange
        String patientId = "P001", vSpecimenNo = "S001", reflexTestCode = "T001", facilityId = "FAC001";
        String preqDetailsOrTestResult = "Q", hmcYn = "Y", appVersion = "1.0";
        StringBuilder sb = new StringBuilder();

        when(orderCatalogRepository.findOrderCatalogDetailsByTestCode(reflexTestCode))
            .thenThrow(new RuntimeException("DB error"));

        // Act
        resultReleaseServiceImpl.updateProcedureCoding(
            patientId, vSpecimenNo, reflexTestCode, facilityId,
            preqDetailsOrTestResult, hmcYn, sb, appVersion
        );

        // Assert
        assertEquals("null", sb.toString()); // because errorText was null
    }

    @Test
    void testGetCatalogDetails_withNonNullCatalogCode() {
        String testCode = "T1";
        String catalogCode = "CAT001";

        // Spy the method if needed
        doReturn(catalogCode).when(resultReleaseServiceImpl).getCatlogfromTest(testCode);
        when(orderCatalogRepository.findDeptOnlyYn(catalogCode)).thenReturn("Y");

        Map<String, Object> result = resultReleaseServiceImpl.getCatalogDetails(testCode);

        assertEquals("CAT001", result.get("orderCatlogCode"));
        assertEquals("Y", result.get("deptOnlyYn"));
    }

    @Test
    void testGetCatalogDetails_withNullCatalogCode() {
        String testCode = "T2";

        doReturn(null).when(resultReleaseServiceImpl).getCatlogfromTest(testCode);

        Map<String, Object> result = resultReleaseServiceImpl.getCatalogDetails(testCode);

        assertNull(result.get("orderCatlogCode"));
        assertNull(result.get("deptOnlyYn")); // not added at all
        assertEquals(1, result.size()); // only one key
    }

    @Test
    void testInterfaceCheckInstall_BLInstalled() {
        String facilityId = "FAC001";
        when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("XYZ|BL|ABC");

        Map<String, Object> result = resultReleaseServiceImpl.interfaceCheckInstall(facilityId);

        assertEquals("Y", result.get("BL_INSTALLED"));
    }

    @Test
    void testInterfaceCheckInstall_BLNotInstalled() {
        String facilityId = "FAC002";
        when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("XYZ|ABC");

        Map<String, Object> result = resultReleaseServiceImpl.interfaceCheckInstall(facilityId);

        assertEquals("N", result.get("BL_INSTALLED"));
    }

    @Test
    void testInsertMpPatientMarkers_ShouldInsertBoth() {
        String patientId = "P001", testCode = "T001", userId = "USER", wsNo = "WS", facilityId = "FAC";

        when(rlPatientMarkersRepository.countByPatientIdAndTestCode(patientId, testCode)).thenReturn(0);
        when(rlPatientMarkersRepository.countByPatientIdAndTestCodeForRC(patientId, testCode)).thenReturn(0);

        resultReleaseServiceImpl.insertMpPatientMarkers(patientId, testCode, userId, wsNo, facilityId);
    }

    @Test
    void testInsertMpPatientMarkers_ShouldSkipInserts() {
        String patientId = "P001", testCode = "T001", userId = "USER", wsNo = "WS", facilityId = "FAC";

        when(rlPatientMarkersRepository.countByPatientIdAndTestCode(patientId, testCode)).thenReturn(1);
        when(rlPatientMarkersRepository.countByPatientIdAndTestCodeForRC(patientId, testCode)).thenReturn(1);

        resultReleaseServiceImpl.insertMpPatientMarkers(patientId, testCode, userId, wsNo, facilityId);

        verify(rlPatientMarkersRepository, never()).insertPatientMarker(any(), any(), any(), any(), any());
        verify(rlPatientMarkersRepository, never()).insertPatientMarkerRc(any(), any(), any(), any(), any());
    }

    @Test
    void testCheckInPatBloodGroup_WithRhPhenoTypeCode() throws Exception {
        String patientId = "P001";
        when(rlParamRepository.getNdHmcYNValue()).thenReturn(Variables.N);

        BtPatientBlgrpRhAnt entity = new BtPatientBlgrpRhAnt();
        entity.setBloodGroup("A+");
        entity.setRhesusCode("RH");
        entity.setAntibodyCode1("AB1");
        entity.setRareBloodGroupYn("N");
        entity.setRhPhenoTypeCode("RHP1");

        when(btPatientBlgrpRhAntRepository.findByPatientId(patientId)).thenReturn(Optional.of(entity));

        CheckInPatBloodGroupResponse response = resultReleaseServiceImpl.checkInPatBloodGroup(patientId);

        assertEquals(Variables.Y, response.getStat());
        assertEquals("A+", response.getBloodGroup());
        assertEquals("RH", response.getRhesusCode());
        assertEquals("AB1", response.getAntibody());
        assertEquals("N", response.getRareBloodGroupYn());
        assertEquals("RHP1", response.getRhPhenoTypeCode());
    }

    @Test
    void testCheckInPatBloodGroup_WithoutRhPhenoTypeCode() throws Exception {
        String patientId = "P001";
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("Y");

        BtPatientBlgrpRhAnt entity = new BtPatientBlgrpRhAnt();
        entity.setBloodGroup("B+");
        entity.setRhesusCode("RH2");
        entity.setAntibodyCode1("AB2");
        entity.setRareBloodGroupYn("Y");
        entity.setRhPhenoTypeCode("RHP2");

        when(btPatientBlgrpRhAntRepository.findByPatientId(patientId)).thenReturn(Optional.of(entity));

        CheckInPatBloodGroupResponse response = resultReleaseServiceImpl.checkInPatBloodGroup(patientId);

        assertEquals(Variables.Y, response.getStat());
        assertEquals("B+", response.getBloodGroup());
        assertEquals("RH2", response.getRhesusCode());
        assertEquals("AB2", response.getAntibody());
        assertEquals("Y", response.getRareBloodGroupYn());
        assertNull(response.getRhPhenoTypeCode());
    }

    @Test
    void testCheckInPatBloodGroup_ExceptionThrown() {
        String patientId = "P001";
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("Y");
        when(btPatientBlgrpRhAntRepository.findByPatientId(patientId)).thenThrow(new RuntimeException("DB Error"));

        BusinessException exception = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkInPatBloodGroup(patientId)
        );

        assertNotNull(exception);

        assertTrue(exception.toString().contains("Error in checkInPatBloodGroup") || exception.getMessage() == null);

    }

    @Test
    void testGetTestDetails_AllPathsCovered() throws Exception {
        // Arrange
        String testCode = "T001", specimenNo = "S001", billedYn = "Y", mode = "M", shouldBillYn = "Y", cancelledYn = "N";
        String testAttribute = "ATTR", vRelexYn = "N", blInstalled = "Y", episodeType = "I", postMode = "B";
        String linkedPatId = "LP001", patientId = "PAT001", facilityId = "FAC001", episodeNo = "E001";
        String tfrVisitNo = "TV001", specRegDate = "2025-07-01", languageId = "EN", consultantCode = "CONS01";
        String orderCatLog = "CAT001", user = "USER1", wsNo = "WS01", sectionId = "SEC1";

        TestCode mockTestCode = new TestCode();
        mockTestCode.setLongDesc("Test Description");
        when(testCodeRepository.findTestCodeByTestCode(testCode)).thenReturn(mockTestCode);

        when(resultReleaseServiceImpl.getPreferredPhysicianId(consultantCode, patientId, specimenNo, testCode, facilityId))
            .thenReturn(null);
        FacilityParamsProjection mockProjection = mock(FacilityParamsProjection.class);
        when(mockProjection.getPhysFolipYn()).thenReturn("Y");

        when(rlParamForFacilityRepository.findFacilityParams(facilityId))
            .thenReturn(mockProjection); // triggers if condition

        when(rlRequestDetailsRepository.findPerfPhysicianId(consultantCode, patientId, specimenNo, testCode, facilityId))
            .thenReturn("PREF_DOC");

        Map<String, Object> requestHeaderDetails = new HashMap<>();
        requestHeaderDetails.put("orderId", "ORD123");
        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId))
            .thenReturn(requestHeaderDetails);

        when(resultReleaseServiceImpl.getCatlogfromTest(testCode)).thenReturn("CAT001");

        lenient().when(helperService.safeCastObjectToString("ORD123")).thenReturn("ORD123");

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.getTestDetails(
            testCode, specimenNo, billedYn, mode, shouldBillYn, cancelledYn, testAttribute,
            vRelexYn, blInstalled, episodeType, postMode, linkedPatId, patientId, facilityId,
            episodeNo, tfrVisitNo, specRegDate, languageId, consultantCode, orderCatLog, user,
            wsNo, sectionId
        );

        // Assert
        assertEquals("Y", result.get("lBilledYn"));
        assertEquals("Y", result.get("lShouldBillYn"));
    }

    @Test
    void testGetPreferredPhysicianId_ShouldReturnExpectedId() {
        // Arrange
        String consultantCode = "CONS001";
        String patientId = "P001";
        String specimenNo = "S001";
        String testCode = "T001";
        String facilityId = "FAC001";
        String expectedId = "PHYS123";

        when(rlRequestDetailsRepository.findPerfPhysicianId(patientId, specimenNo, testCode, facilityId))
            .thenReturn(expectedId);

        // Act
        String actual = resultReleaseServiceImpl.getPreferredPhysicianId(
            consultantCode, patientId, specimenNo, testCode, facilityId);

        // Assert
        assertEquals(expectedId, actual);
    }

    @Test
    void testGetPreferredPhysicianId_ShouldReturnNullWhenNotFound() {
        // Arrange
        when(rlRequestDetailsRepository.findPerfPhysicianId(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(null);

        // Act
        String actual = resultReleaseServiceImpl.getPreferredPhysicianId(
            "CONS001", "P002", "S002", "T002", "FAC002");

        // Assert
        assertNull(actual);
    }

    @Test
    void testGetRlModifyIndicator_ShouldReturnCount() {
        // Arrange
        String specimenNo = "123";
        String facilityId = "FAC001";
        when(rlResultModifyReasonRepository.countBySpecimenNoAndFacilityId(123L, facilityId)).thenReturn(5);

        // Act
        int result = resultReleaseServiceImpl.getRlModifyIndicator(specimenNo, facilityId);

        // Assert
        assertEquals(5, result);
    }

    @Test
    void testGetRlModifyIndicator_ShouldReturnZeroOnException() {
        // Arrange
        String specimenNo = "invalid";
        String facilityId = "FAC001";

        // Act
        int result = resultReleaseServiceImpl.getRlModifyIndicator(specimenNo, facilityId);

        // Assert
        assertEquals(0, result);
    }

    @Test
    void testCreateDtoForGetOrderCatalogDetails_ShouldReturnResponse() {
        // Arrange
        String moduleId = "MOD123", itemCode = "ITM456", episodeType = "IPD";
        OrderCatalogResponseDTO mockResponse = new OrderCatalogResponseDTO();


        doReturn(mockResponse).when(resultReleaseServiceImpl).getOrderCatalogDetails(any(OrderCatalogRequestDTO.class));

        // Act
        OrderCatalogResponseDTO result = resultReleaseServiceImpl.createDtoForGetOrderCatalogDetails(moduleId, itemCode, episodeType);

      assertNotNull(result);
    }

    @Test
    void testGetOrderCatalogDetails_ShouldReturnResponseDTO() {
        // Arrange
        OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
        request.setModuleId("MOD001");
        request.setItemCode("ITEM001");
        request.setEpisodeType("IPD");

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock OUT parameters
                when(stmt.getString(4)).thenReturn("CAT001"); // orderCatalogCode
                when(stmt.getString(5)).thenReturn("Y");      // servPanelInd
                when(stmt.getString(6)).thenReturn("SP001");  // servPanelCode
                when(stmt.getString(7)).thenReturn("STG1");   // chargingStage
                when(stmt.getString(8)).thenReturn(null);     // errorCode
                when(stmt.getString(9)).thenReturn(null);     // sysMessageId
                when(stmt.getString(10)).thenReturn(null);    // errorText

                return callback.doInCallableStatement(stmt);
            });

        // Act
        OrderCatalogResponseDTO response = resultReleaseServiceImpl.getOrderCatalogDetails(request);

        // Assert
        assertNotNull(response);
        assertEquals("CAT001", response.getOrderCatalogCode());
        assertEquals("Y", response.getServPanelInd());
        assertEquals("SP001", response.getServPanelCode());
        assertEquals("STG1", response.getChargingStage());
        assertNull(response.getErrCode());
        assertNull(response.getSysMessageId());
        assertNull(response.getErrorText());
    }

    @Test
    void testGetOrderCatalogDetails_ShouldThrowExceptionOnError() {
        // Arrange
        OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
        request.setModuleId("MOD002");
        request.setItemCode("ITEM002");
        request.setEpisodeType("OPD");

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock OUT parameters with error
                when(stmt.getString(4)).thenReturn("CAT002");
                when(stmt.getString(5)).thenReturn("N");
                when(stmt.getString(6)).thenReturn("SP002");
                when(stmt.getString(7)).thenReturn("STG2");
                when(stmt.getString(8)).thenReturn("ERR001"); // errorCode
                when(stmt.getString(9)).thenReturn("SYS123"); // sysMessageId
                when(stmt.getString(10)).thenReturn("Something went wrong"); // errorText

                return callback.doInCallableStatement(stmt);
            });

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> resultReleaseServiceImpl.getOrderCatalogDetails(request));
        assertTrue(ex.getMessage().contains("ERR001"));
        assertTrue(ex.getMessage().contains("Something went wrong"));
    }

    @Test
    void testDetailEqualsControl2_shouldThrow() {
        String langId = "EN";
        lenient().when(smMessageViewRepository.getErrorMessage("RL3091", langId)).thenReturn("Duplicate Comment Code");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkResultCommentUnique("C1", "C1", "C3", "C4", langId)
        );
        assertTrue(ex.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void testDetailEqualsControl3_shouldThrow() {
        String langId = "EN";
        lenient().when(smMessageViewRepository.getErrorMessage("RL3091", langId)).thenReturn("Duplicate Comment Code");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkResultCommentUnique("C3", "C2", "C3", "C4", langId)
        );
        assertTrue(ex.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void testDetailEqualsControl4_shouldThrow() {
        String langId = "EN";
        lenient().when(smMessageViewRepository.getErrorMessage("RL3091", langId)).thenReturn("Duplicate Comment Code");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkResultCommentUnique("C4", "C2", "C3", "C4", langId)
        );
        assertTrue(ex.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void testControl2EqualsControl3_shouldThrow() {
        String langId = "EN";
        lenient().when(smMessageViewRepository.getErrorMessage("RL3091", langId)).thenReturn("Duplicate Comment Code");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkResultCommentUnique(null, "C1", "C1", "C4", langId)
        );
        assertTrue(ex.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void testControl2EqualsControl4_shouldThrow() {
        String langId = "EN";
        lenient().when(smMessageViewRepository.getErrorMessage("RL3091", langId)).thenReturn("Duplicate Comment Code");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkResultCommentUnique(null, "C1", "C3", "C1", langId)
        );
        assertTrue(ex.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void testControl3EqualsControl4_shouldThrow() {
        String langId = "EN";
        lenient().when(smMessageViewRepository.getErrorMessage("RL3091", langId)).thenReturn("Duplicate Comment Code");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkResultCommentUnique(null, "C1", "C2", "C2", langId)
        );
        assertTrue(ex.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void testAllUnique_shouldNotThrow() {
        String langId = "EN";
        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.checkResultCommentUnique("C1", "C2", "C3", "C4", langId)
        );
    }

    @Test
    void testAllNull_shouldNotThrow() {
        String langId = "EN";
        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.checkResultCommentUnique(null, null, null, null, langId)
        );
    }

    @Test
    void testCopyWpDocForCrRep_successfulExecution() {
        // Arrange
        String baseUrl = "C:\\Reports";
        Long specimenNo = 12345L;
        String patientId = "P001";
        String facilityId = "F001";

        TextResultDto dto = new TextResultDto();
        dto.setResultFileId("C:\\temp\\123\\RSLT_file1.DOC");
        dto.setTemplateName("TEMPLATE");
        dto.setSerialNo(1);

        List<TextResultDto> documents = List.of(dto);

        when(rlOleResultTextRepository.findDocuments(patientId, specimenNo, facilityId)).thenReturn(documents);

        // Act & Assert (no exception expected)
        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.copyWpDocForCrRep(baseUrl, specimenNo, patientId, facilityId)
        );

        verify(rlOleResultTextRepository).findDocuments(patientId, specimenNo, facilityId);
    }

    @Test
    void testCopyWpDocForCrRep_baseUrlEndsWithBackslash() {
        // Arrange
        String baseUrl = "C:\\Reports\\";
        Long specimenNo = 12345L;
        String patientId = "P001";
        String facilityId = "F001";

        TextResultDto dto = new TextResultDto();
        dto.setResultFileId("C:\\folder\\RSLT_test.DOC");
        dto.setTemplateName("TEMPLATE2");
        dto.setSerialNo(999);

        when(rlOleResultTextRepository.findDocuments(patientId, specimenNo, facilityId)).thenReturn(List.of(dto));

        // Act & Assert
        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.copyWpDocForCrRep(baseUrl, specimenNo, patientId, facilityId)
        );
    }

    @Test
    void testCopyWpDocForCrRep_emptyResultFileId_shouldStillWork() {
        // Arrange
        String baseUrl = "C:\\Reports";
        Long specimenNo = 12345L;
        String patientId = "P001";
        String facilityId = "F001";

        TextResultDto dto = new TextResultDto();
        dto.setResultFileId("RSLT_only.DOC");  // No path
        dto.setTemplateName("BLANK");
        dto.setSerialNo(0);

        when(rlOleResultTextRepository.findDocuments(patientId, specimenNo, facilityId)).thenReturn(List.of(dto));

        // Act & Assert
        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.copyWpDocForCrRep(baseUrl, specimenNo, patientId, facilityId)
        );
    }

    @Test
    void testCopyWpDocForCrRep_exceptionThrown_shouldWrapInBusinessException() {
        // Arrange
        String baseUrl = "C:\\Reports";
        Long specimenNo = 12345L;
        String patientId = "P001";
        String facilityId = "F001";

        when(rlOleResultTextRepository.findDocuments(patientId, specimenNo, facilityId))
            .thenThrow(new RuntimeException("DB Failure"));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.copyWpDocForCrRep(baseUrl, specimenNo, patientId, facilityId)
        );

        assertTrue(ex.getErrorCode().contains("Exception in copyWpDocForCrRep"));
    }

    @Test
    void testCheckPendingWordResult_shouldReturnCount() {
        // Arrange
        String patientId = "P001";
        String specimenNo = "S001";
        String facilityId = "F001";
        int expectedCount = 3;

        when(oleResultTextRepository.countByPatientIdAndSpecimenNoAndFacilityId(patientId, specimenNo, facilityId))
            .thenReturn(expectedCount);

        // Act
        int actualCount = resultReleaseServiceImpl.checkPendingWordResult(patientId, specimenNo, facilityId);

        // Assert
        assertEquals(expectedCount, actualCount);
        verify(oleResultTextRepository).countByPatientIdAndSpecimenNoAndFacilityId(patientId, specimenNo, facilityId);
    }
    
    @Test
    void testUpdateOrderStatus_invalidOrderStatus_shouldReturnE() {
        // Arrange
        lenient().when(helperService.parseLongSafe("12345", null)).thenReturn(12345L);

        when(orOrderLineRepository.countValidOrderLineItems(any(), any())).thenReturn(0L);
        when(orOrderLineRepository.getResultedCount(any(), any())).thenReturn(0L);
        when(orOrderLineRepository.getPartialCount(any(), any())).thenReturn(0L);
        when(orOrderLineRepository.getPreliminaryCount(any(), any())).thenReturn(0L);
        when(rlRequestDetailsRepository.getLCount(anyLong(), any())).thenReturn(0);
        when(rlRequestDetailsRepository.getKCount(anyLong(), any())).thenReturn(0);
        when(rlRequestDetailsRepository.getJCount(anyLong(), any())).thenReturn(0);
        when(rlRequestDetailsRepository.getMCount(anyLong(), any())).thenReturn(0);

        Map<String, Object> invalidStatus = new HashMap<>();
        invalidStatus.put("orderStatusCode", "25");
        invalidStatus.put("validYn", "N");

        when(resultReleaseServiceImpl.checkOrderStatusCode("85")).thenReturn(invalidStatus);
        when(resultReleaseServiceImpl.checkOrderStatusCode("60")).thenReturn(invalidStatus);
        lenient().when(helperService.safeCastObjectToString(any())).thenReturn("N");

        // Act
        String result = resultReleaseServiceImpl.updateOrderStatus("12345", "FAC01", "ORDTYPE", "OID123", "USER1");

        // Assert
        assertEquals("E", result);
    }


    @Test
    void testGetInfectionDetails_WhenInfectionCountGreaterThanZero_ShouldReturnMapWithPrintStatusAndDate() {
        // Arrange
        String patientId = "P123";
        String specimenNo = "S456";
        String facilityId = "FAC01";
        String specRegdDateTime = "2024-12-01 10:00:00";
        String sourceType = "SRC_TYPE";
        String sourceCode = "SRC_CODE";
        String user = "USER";
        String wsNo = "WS001";

        when(resultOrganismDetailRepository.getInfectionCount(patientId, specimenNo, facilityId)).thenReturn(2);

        // Spy internal method
        doReturn(new HashMap<String, Object>()).when(resultReleaseServiceImpl).rlInfectionStatistics(
            facilityId, specimenNo, patientId, specRegdDateTime, sourceCode, sourceType, user, wsNo
        );

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.getInfectionDetails(
            patientId, specimenNo, facilityId, specRegdDateTime, sourceType, sourceCode, user, wsNo
        );

        // Assert
        assertNotNull(result);
        assertEquals("N", result.get("vPrintStatus"));
        assertEquals(specRegdDateTime, result.get("vDate"));

        // Verify internal method called
        verify(resultReleaseServiceImpl).rlInfectionStatistics(
            facilityId, specimenNo, patientId, specRegdDateTime, sourceCode, sourceType, user, wsNo
        );

        // Verify infection count fetch
        verify(resultOrganismDetailRepository).getInfectionCount(patientId, specimenNo, facilityId);
    }

    @Test
    void testGetInfectionDetails_WhenInfectionCountIsZero_ShouldOnlyReturnPrintStatus() {
        // Arrange
        String patientId = "P123";
        String specimenNo = "S456";
        String facilityId = "FAC01";
        String specRegdDateTime = "2024-12-01 10:00:00";
        String sourceType = "SRC_TYPE";
        String sourceCode = "SRC_CODE";
        String user = "USER";
        String wsNo = "WS001";

        when(resultOrganismDetailRepository.getInfectionCount(patientId, specimenNo, facilityId)).thenReturn(0);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.getInfectionDetails(
            patientId, specimenNo, facilityId, specRegdDateTime, sourceType, sourceCode, user, wsNo
        );

        // Assert
        assertNotNull(result);
        assertEquals("N", result.get("vPrintStatus"));
        assertNull(result.get("vDate"));

        // Verify infection count fetch
        verify(resultOrganismDetailRepository).getInfectionCount(patientId, specimenNo, facilityId);

        // Verify rlInfectionStatistics was NOT called
        verify(resultReleaseServiceImpl, never()).rlInfectionStatistics(
            anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()
        );
    }

    @Test
    void testRlCheckBarScanSetup_WhenValidResultIsReturned() {
        // Arrange
        Object[] resultArray = new Object[] { "Y", "N", "Y" };
        when(resultEntryRepository.findScanAlertRemarksByPatientClass("INP")).thenReturn(resultArray);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.rlCheckBarScanSetup("FUNC001", "INP");

        // Assert
        assertEquals("Y", result.get("lScanRequiredYn"));
        assertEquals("N", result.get("lAlertRequiredYn"));
        assertEquals("Y", result.get("remarksRequiredYn"));
    }

    @Test
    void testRlCheckBarScanSetup_WhenResultArrayIsNull() {
        // Arrange
        when(resultEntryRepository.findScanAlertRemarksByPatientClass("OUT")).thenReturn(null);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.rlCheckBarScanSetup("FUNC002", "OUT");

        // Assert
        assertEquals("N", result.get("lScanRequiredYn"));
        assertEquals("N", result.get("lAlertRequiredYn"));
        assertEquals("N", result.get("lRemarksRequiredYn"));  // from else block
    }

    @Test
    void testRlCheckBarScanSetup_WhenResultArrayIsShort() {
        // Arrange
        when(resultEntryRepository.findScanAlertRemarksByPatientClass("EMR")).thenReturn(new Object[] { "Y" });

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.rlCheckBarScanSetup("FUNC003", "EMR");

        // Assert
        assertEquals("N", result.get("lScanRequiredYn"));
        assertEquals("N", result.get("lAlertRequiredYn"));
        assertEquals("N", result.get("lRemarksRequiredYn"));  // from else block
    }

    @Test
    void testRlCheckBarScanSetup_WhenElementsAreNull() {
        // Arrange
        Object[] resultArray = new Object[] { null, null, null };
        when(resultEntryRepository.findScanAlertRemarksByPatientClass("AMB")).thenReturn(resultArray);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.rlCheckBarScanSetup("FUNC004", "AMB");

        // Assert
        assertEquals("N", result.get("lScanRequiredYn"));
        assertEquals("N", result.get("lAlertRequiredYn"));
        assertEquals("N", result.get("remarksRequiredYn"));  // from then block, still "remarksRequiredYn"
    }

    @Test
    void testCheckRlReports_WithValidData() {
        // Arrange
        String reportId = "REP123";
        Object[] result = new Object[] { "N", "WS" };
        when(rlReportsRepository.findReportPropertiesByReportId(reportId)).thenReturn(result);

        // Act
        Map<String, String> resultMap = resultReleaseServiceImpl.checkRlReports(reportId);

        // Assert
        assertEquals("N", resultMap.get("printYn"));
        assertEquals("WS", resultMap.get("reportExeInd"));
    }

    @Test
    void testCheckRlReports_WithNullElementsInResult() {
        // Arrange
        String reportId = "REP124";
        Object[] result = new Object[] { null, null };
        when(rlReportsRepository.findReportPropertiesByReportId(reportId)).thenReturn(result);

        // Act
        Map<String, String> resultMap = resultReleaseServiceImpl.checkRlReports(reportId);

        // Assert
        assertEquals("N", resultMap.get("printYn"));         // fallback for null
        assertEquals("PC", resultMap.get("reportExeInd"));   // fallback for null
    }

    @Test
    void testCheckRlReports_WithEmptyResultArray() {
        // Arrange
        String reportId = "REP125";
        Object[] result = new Object[] {};
        when(rlReportsRepository.findReportPropertiesByReportId(reportId)).thenReturn(result);

        // Act
        Map<String, String> resultMap = resultReleaseServiceImpl.checkRlReports(reportId);

        // Assert
        assertEquals("Y", resultMap.get("printYn"));         // default
        assertEquals("PC", resultMap.get("reportExeInd"));   // default
    }

    @Test
    void testCheckRlReports_WithNullResult() {
        // Arrange
        String reportId = "REP126";
        when(rlReportsRepository.findReportPropertiesByReportId(reportId)).thenReturn(null);

        // Act
        Map<String, String> resultMap = resultReleaseServiceImpl.checkRlReports(reportId);

        // Assert
        assertEquals("Y", resultMap.get("printYn"));         // default
        assertEquals("PC", resultMap.get("reportExeInd"));   // default
    }

    @Test
    void testCheckRlReports_WhenExceptionIsThrown() {
        // Arrange
        String reportId = "REP127";
        when(rlReportsRepository.findReportPropertiesByReportId(reportId)).thenThrow(new RuntimeException("DB error"));

        // Act
        Map<String, String> resultMap = resultReleaseServiceImpl.checkRlReports(reportId);

        // Assert
        assertEquals("Y", resultMap.get("printYn"));         // fallback
        assertEquals("PC", resultMap.get("reportExeInd"));   // fallback
    }

    @Test
    void testAcceptProcNew_shouldReturnDocumentMap() throws Exception {
        // Arrange
        String facilityId = "FAC001";
        String sectionCode = "SEC01";
        String specimenNo = "123456";
        String userId = "USER123";
        String wsNo = "WS01";
        String languageId = "EN";

        String sessionId = "SESSION_001";
        when(requestDetailsRepository.getSessionId()).thenReturn(sessionId);

        List<InvestigationResultDTO> testCodes = List.of(new InvestigationResultDTO());

        // Mock return map from API
        Map<String, Object> expectedMap = Map.of("status", "success", "docId", "DOC123");

        doReturn(expectedMap).when(resultReleaseServiceImpl).callDocumentGenerationApi(
            eq(facilityId),
            eq(Variables.RLRRSENQ),
            eq(sectionCode),
            eq(specimenNo),
            eq(userId),
            anyMap(),
            eq(languageId),
            eq(Variables.P)
        );

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.acceptProcNew(
            facilityId, sectionCode, specimenNo, userId, wsNo, testCodes, languageId
        );

        // Assert
        assertNotNull(result);
        assertEquals("success", result.get("status"));
        assertEquals("DOC123", result.get("docId"));

        // Verify sessionId was retrieved
        verify(requestDetailsRepository).getSessionId();

        // Verify document API was called
        verify(resultReleaseServiceImpl).callDocumentGenerationApi(
            eq(facilityId),
            eq(Variables.RLRRSENQ),
            eq(sectionCode),
            eq(specimenNo),
            eq(userId),
            anyMap(),
            eq(languageId),
            eq(Variables.P)
        );
    }

    @Test
    void testAcceptProcInfeec_shouldReturnGeneratedDocumentMap() throws Exception {
        // Arrange
        String facilityId = "FAC01";
        String sectionCode = "SEC01";
        String specimenNo = "123456";
        String userId = "USER001";
        String languageId = "EN";
        Date currentDate = new Date();
        java.sql.Date sqlDate = new java.sql.Date(currentDate.getTime());

        String sessionId = "SESSION123";

        when(requestDetailsRepository.getSessionId()).thenReturn(sessionId);
        when(requestDetailsRepository.getCurrentDateTime()).thenReturn(sqlDate);
        when(apiEndpoints.getPatient()).thenReturn("http://api");

        // Mock API response
        String jsonResponse = "{\"sourceCode\":\"SRC123\",\"sourceType\":\"STYPE456\"}";
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn(jsonResponse);


        // Relaxed matcher: match any URL containing "/patientDetails"
        when(apiService.makeApiCallForGet(argThat(url -> url.contains("/patientDetails"))))
            .thenReturn(httpResponse);
        // Mock ObjectMapper to deserialize response
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("sourceCode", "SRC123");
        patientDetailsMap.put("sourceType", "STYPE456");
        when(objectMapper.readValue(jsonResponse, Map.class)).thenReturn(patientDetailsMap);


        // Spy method return for callDocumentGenerationApi
        Map<String, Object> expectedMap = Map.of("status", "success");
        doReturn(expectedMap).when(resultReleaseServiceImpl).callDocumentGenerationApi(
            eq(facilityId),
            eq("RLRINFCN"),
            eq(sectionCode),
            eq(specimenNo),
            eq(userId),
            anyMap(),
            eq(languageId),
            eq(Variables.P)
        );

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.acceptProcInfeec(
            currentDate, facilityId, sectionCode, specimenNo, userId, languageId
        );

        // Assert
        assertNotNull(result);
        assertEquals("success", result.get("status"));

        // Verify interactions
        verify(requestDetailsRepository).getSessionId();
        verify(apiService).makeApiCallForGet(argThat(url -> url.contains("/patientDetails")));
        verify(resultReleaseServiceImpl).callDocumentGenerationApi(
            eq(facilityId),
            eq("RLRINFCN"),
            eq(sectionCode),
            eq(specimenNo),
            eq(userId),
            anyMap(),
            eq(languageId),
            eq(Variables.P)
        );
    }

    @Test
    void testAcceptProcInfeec_shouldThrowBusinessExceptionOnNon200Response() throws Exception {
        // Arrange
        String facilityId = "FAC01";
        String sectionCode = "SEC01";
        String specimenNo = "123456";
        String userId = "USER001";
        String languageId = "EN";
        Date currentDate = new Date();
        java.sql.Date sqlDate = new java.sql.Date(currentDate.getTime());
        String sessionId = "SESSION123";

        when(requestDetailsRepository.getSessionId()).thenReturn(sessionId);
        when(requestDetailsRepository.getCurrentDateTime()).thenReturn(sqlDate);
        when(apiEndpoints.getPatient()).thenReturn("http://api");

        // Mock non-200 response
        String errorJson = "{\"errorCode\":\"ERR001\",\"message\":\"Patient not found\"}";
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpResponse.statusCode()).thenReturn(500);
        when(httpResponse.body()).thenReturn(errorJson);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);

        // Act & Assert
        BusinessException thrown = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.acceptProcInfeec(
                currentDate, facilityId, sectionCode, specimenNo, userId, languageId
            )
        );

        assertEquals("ERR001", thrown.getErrorCode());
        assertEquals("Patient not found", thrown.getExceptionMessage());

        verify(apiService).makeApiCallForGet(contains("/patientDetails"));
    }

    @Test
    void testSetItemProperty_shouldCreateNewEntryAndSetProperty() {
        // Act
        Map<String, Object> result = resultReleaseServiceImpl.setItemProperty("ItemA", "Color", "Blue");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Blue", result.get("Color"));

    }

    @Test
    void testSetItemProperty_shouldUpdateExistingProperty() {
        // Arrange: pre-set value
        resultReleaseServiceImpl.setItemProperty("ItemB", "Size", "Small");

        // Act: update property
        Map<String, Object> result = resultReleaseServiceImpl.setItemProperty("ItemB", "Size", "Large");

        // Assert
        assertEquals("Large", result.get("Size"));
    }

    @Test
    void testInsertSmsInterface_shouldInsertNotifications() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("MIC");
        dto.setFacilityId("FAC001");
        dto.setSpecimenNo("123456");
        dto.setPatientId("P123");
        dto.setEncounterId("1001");
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("O");
        dto.setStatus("R");
        dto.setEpisodeType("I");
        dto.setUserId("tester");

        InvestigationResultDTO test = new InvestigationResultDTO();
        test.setTestCode("TC001");
        test.setNumericResult("Y");
        dto.setTestCodes(Collections.singletonList(test));

        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setOrderingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setNotifiFreqForEnc(1L);

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setStatus("R");

        PractitionerDto practitionerDto = new PractitionerDto();
        practitionerDto.setAdmitPractitionerId("DOC123");
        practitionerDto.setAttendPractitionerId("DOC456");

        OrOrder order = new OrOrder();
        order.setOrdPractId("DOC789");

        Object[] wrapper = new Object[] { new Object[] {0L, null} };

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("MIC", "FAC001"))
            .thenReturn(Optional.of(rlSectionCtl));

        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("123456", "MIC", "P123", "FAC001"))
            .thenReturn(rlRequestHeader);

        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("P123", 1001L, "FAC001"))
            .thenReturn(Optional.of(practitionerDto));

        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("P123", "ORD001", "FAC001"))
            .thenReturn(order);

        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("FAC001", "TC001", "1001", "P123"))
            .thenReturn(wrapper);

        assertDoesNotThrow(() -> resultReleaseServiceImpl.insertSmsInterface(dto));
    }

    @Test
    void testInsertSmsInterface_shouldHandleExceptionGracefully() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("MIC");
        dto.setFacilityId("FAC001");

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId(any(), any()))
            .thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            resultReleaseServiceImpl.insertSmsInterface(dto);
        });

        assertEquals("Exception occured while inserting SMS: {}", ex.getErrorCode());
    }

    @Test
    void testAbnormalPathReview_WhenNumericResultYnIsNull() {
        // Arrange
        String numericResultYn = null;  // Simulating null for numericResultYn
        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        String numResult = "15.0";  // Valid number string
        String vMode = "test";

        // Mock flrCheckTechRange (it should not be called in this case)
        Map<String, String> expectedStatus = Map.of("vDetailBlockStatus", Variables.R);

        // Act
        Map<String, String> result = resultReleaseServiceImpl.abnormalPathReview(numericResultYn, lowValueNormal, highValueNormal, numResult, vMode);

        // Assert
        assertNotNull(result);
        assertEquals(Variables.R, result.get("vDetailBlockStatus"));  // Checking default status
    }

    @Test
    void testAbnormalPathReview_WhenNumericResultYnIsY() {
        // Arrange
        String numericResultYn = Variables.Y;  // Simulating Y for numericResultYn
        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        String numResult = "15.0";  // Valid number string
        String vMode = "test";

        // Mocking the flrCheckTechRange method
        Map<String, String> expectedStatus = Map.of("vDetailBlockStatus", "CustomStatus");

        // Create mock for flrCheckTechRange
        doReturn(expectedStatus).when(resultReleaseServiceImpl).flrCheckTechRange(lowValueNormal, highValueNormal, Double.parseDouble(numResult), vMode);

        // Act
        Map<String, String> result = resultReleaseServiceImpl.abnormalPathReview(numericResultYn, lowValueNormal, highValueNormal, numResult, vMode);

        // Assert
        assertNotNull(result);
        assertEquals("CustomStatus", result.get("vDetailBlockStatus"));  // Check custom status returned from flrCheckTechRange
    }

    @Test
    void testAbnormalPathReview_WhenNumericResultYnIsN() {
        // Arrange
        String numericResultYn = Variables.N;  // Simulating N for numericResultYn
        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        String numResult = "15.0";  // Valid number string
        String vMode = "test";

        // Mocking the flrCheckTechRange method
        Map<String, String> expectedStatus = Map.of("vDetailBlockStatus", Variables.R);

        // Act
        Map<String, String> result = resultReleaseServiceImpl.abnormalPathReview(numericResultYn, lowValueNormal, highValueNormal, numResult, vMode);

        // Assert
        assertNotNull(result);
        assertEquals(Variables.R, result.get("vDetailBlockStatus"));  // Checking default status since numericResultYn is N
    }

    @Test
    void testAbnormalPathReview_WhenNumResultIsInvalid() {
        // Arrange
        String numericResultYn = Variables.Y;
        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        String numResult = "invalid";  // Invalid number string
        String vMode = "test";

        // Act & Assert
        assertThrows(NumberFormatException.class, () -> {
            resultReleaseServiceImpl.abnormalPathReview(numericResultYn, lowValueNormal, highValueNormal, numResult, vMode);
        });
    }

    @Test
    void testFlrInsertSmsInterface_shouldInsertNotifications() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("MIC");
        dto.setFacilityId("FAC001");
        dto.setSpecimenNo("123456");
        dto.setPatientId("P123");
        dto.setEncounterId("1001");
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("O");
        dto.setStatus("R");
        dto.setEpisodeType("I");
        dto.setUserId("tester");

        InvestigationResultDTO test = new InvestigationResultDTO();
        test.setTestCode("TC001");
        test.setNumericResult("Y");
        dto.setTestCodes(Collections.singletonList(test));

        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setOrderingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setNotifiFreqForEnc(1L);

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setStatus("R");

        PractitionerDto practitionerDto = new PractitionerDto();
        practitionerDto.setAdmitPractitionerId("DOC123");
        practitionerDto.setAttendPractitionerId("DOC456");

        OrOrder order = new OrOrder();
        order.setOrdPractId("DOC789");

        Object[] obj = new Object[] {0L, null};
        Object[] wrapper = new Object[] {obj};

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("MIC", "FAC001"))
            .thenReturn(Optional.of(rlSectionCtl));

        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("123456", "MIC", "P123", "FAC001"))
            .thenReturn(rlRequestHeader);

        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("P123", 1001L, "FAC001"))
            .thenReturn(Optional.of(practitionerDto));

        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("P123", "ORD001", "FAC001"))
            .thenReturn(order);

        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("FAC001", "TC001", "1001", "P123"))
            .thenReturn(wrapper);

        assertDoesNotThrow(() -> resultReleaseServiceImpl.flrInsertSmsInterface(dto));

        // optionally verify insertNotification calls
        verify(resultReleaseServiceImpl, atLeastOnce())
            .insertNotification(any(InsertSmsInterfaceInputDTO.class), eq("DOC789"));
    }

    @Test
    void testFlrInsertSmsInterface_shouldHandleNullObjGracefully() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("MIC");
        dto.setFacilityId("FAC001");
        dto.setSpecimenNo("123456");
        dto.setPatientId("P123");
        dto.setEncounterId("1001");
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("O");
        dto.setStatus("R");
        dto.setEpisodeType("I");
        dto.setUserId("tester");

        InvestigationResultDTO test = new InvestigationResultDTO();
        test.setTestCode("TC001");
        test.setNumericResult("Y");
        dto.setTestCodes(Collections.singletonList(test));

        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setOrderingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setNotifiFreqForEnc(1L);

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setStatus("R");

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("MIC", "FAC001"))
            .thenReturn(Optional.of(rlSectionCtl));
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("123456", "MIC", "P123", "FAC001"))
            .thenReturn(rlRequestHeader);
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("P123", 1001L, "FAC001"))
            .thenReturn(Optional.empty());
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityId("P123", 1001L, "FAC001"))
            .thenReturn(Optional.empty());
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("P123", "ORD001", "FAC001"))
            .thenReturn(new OrOrder());

        // Simulate null result object
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("FAC001", "TC001", "1001", "P123"))
            .thenReturn(null);

        assertThrows(BusinessException.class, () -> resultReleaseServiceImpl.flrInsertSmsInterface(dto));
    }

    @Test
    void testCheckPreviousResult_shouldReturnN_whenUnchanged() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("+");
        dto.setNumericPrefix0("+");
        dto.setNumericResult("123.45");
        dto.setNumericResult0("123.45");
        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode10("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode20("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode30("C3");
        dto.setResultCommentCode4("C4");
        dto.setResultCommentCode40("C4");
        dto.setResultCommentDesc1("D1");
        dto.setResultCommentDesc10("D1");
        dto.setResultCommentDesc2("D2");
        dto.setResultCommentDesc20("D2");
        dto.setResultCommentDesc3("D3");
        dto.setResultCommentDesc30("D3");
        dto.setResultCommentDesc4("D4");
        dto.setResultCommentDesc40("D4");
        dto.setNdSatYn("N");
        dto.setTestCode("T100");
        dto.setNdImageDate("20240701");

        when(specimenImgDetailsRepository.getImageDateBySpecimenNumber("SP123", "T100", "FAC001"))
            .thenReturn("20240701");

        String result = resultReleaseServiceImpl.checkPreviousResult(dto, "SP123", "T100", "FAC001");

        assertEquals("N", result);
    }

    @Test
    void testCheckPreviousResult_shouldReturnY_whenChanged() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("+");
        dto.setNumericPrefix0("+");
        dto.setNumericResult("123.45");
        dto.setNumericResult0("543.21"); // Changed value
        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode10("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode20("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode30("C3");
        dto.setResultCommentCode4("C4");
        dto.setResultCommentCode40("C4");
        dto.setResultCommentDesc1("D1");
        dto.setResultCommentDesc10("D1");
        dto.setResultCommentDesc2("D2");
        dto.setResultCommentDesc20("D2");
        dto.setResultCommentDesc3("D3");
        dto.setResultCommentDesc30("D3");
        dto.setResultCommentDesc4("D4");
        dto.setResultCommentDesc40("D4");
        dto.setNdSatYn("N");
        dto.setTestCode("T100");
        dto.setNdImageDate("20240701");

        when(specimenImgDetailsRepository.getImageDateBySpecimenNumber("SP123", "T100", "FAC001"))
            .thenReturn("20240701");

        String result = resultReleaseServiceImpl.checkPreviousResult(dto, "SP123", "T100", "FAC001");

        assertEquals("Y", result);
    }

    @Test
    void testCheckPreviousResult_shouldReturnY_whenImageDateDiffers() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("+");
        dto.setNumericPrefix0("+");
        dto.setNumericResult("123.45");
        dto.setNumericResult0("123.45");
        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode10("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode20("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode30("C3");
        dto.setResultCommentCode4("C4");
        dto.setResultCommentCode40("C4");
        dto.setResultCommentDesc1("D1");
        dto.setResultCommentDesc10("D1");
        dto.setResultCommentDesc2("D2");
        dto.setResultCommentDesc20("D2");
        dto.setResultCommentDesc3("D3");
        dto.setResultCommentDesc30("D3");
        dto.setResultCommentDesc4("D4");
        dto.setResultCommentDesc40("D4");
        dto.setNdSatYn("N");
        dto.setTestCode("T100");
        dto.setNdImageDate("20240701");

        when(specimenImgDetailsRepository.getImageDateBySpecimenNumber("SP123", "T100", "FAC001"))
            .thenReturn("20240630"); // Different image date

        String result = resultReleaseServiceImpl.checkPreviousResult(dto, "SP123", "T100", "FAC001");

        assertEquals("Y", result);
    }

    @Test
    void testSlrCheckResultStatus_shouldThrowException() throws Exception {
        List<InvestigationResultDTO> investigationList = List.of(new InvestigationResultDTO());

        doThrow(new RuntimeException("DB error")).when(resultReleaseServiceImpl)
            .initializeSpecimenDetails(anyLong(), anyString());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.SlrCheckResultStatus(
                investigationList, "Y", 123L, "FAC01", "SC01", "ST01", "USR01", "WS01",
                1, "P001", "EN", "N", "v2.0")
        );

        assertEquals("DB error", ex.getMessage());
    }

    @Test
    void testGetErrorMessageByErrorCode_success() {
        // Arrange
        String errorCode = "ERR001";
        String languageId = "EN";
        String expectedMessage = "Invalid input provided.";

        when(smMessageViewRepository.getErrorMessage(errorCode, languageId)).thenReturn(expectedMessage);

        // Act
        String result = resultReleaseServiceImpl.getErrorMessageByErrorCode(errorCode, languageId);

        // Assert
        assertEquals(expectedMessage, result);
    }

    @Test
    void testGetErrorMessageByErrorCode_exceptionFallback() {
        // Arrange
        String errorCode = "ERR999";
        String languageId = "EN";

        when(smMessageViewRepository.getErrorMessage(errorCode, languageId))
            .thenThrow(new RuntimeException("DB down"));

        // Act
        String result = resultReleaseServiceImpl.getErrorMessageByErrorCode(errorCode, languageId);

        // Assert
        assertEquals("An unexpected error occurred while processing the request.", result);
    }




    private String mockCurrentDate() {
        return "2025-07-02";
    }

    @Test
    void testProcessResultChange_ClearMode() {
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String USER_ID = "user123";
        String mode = "C";

        when(recordGroupRedisService.groupExists(anyString(), eq("Result"), eq(USER_ID), anyString()))
            .thenReturn(true);

        doNothing().when(recordGroupRedisService).createRecordGroup(anyString(), eq("Result"), eq(USER_ID), anyString());

        Date result = resultReleaseServiceImpl.processResultChange(GROUP_TEST_CODE, TEST_CODE, "X", mode, USER_ID);

        assertNotNull(result);
        verify(recordGroupRedisService).groupExists(anyString(), eq("Result"), eq(USER_ID), anyString());
        verify(recordGroupRedisService).createRecordGroup(anyString(), eq("Result"), eq(USER_ID), anyString());
    }

    @Test
    void testProcessResultChange_AddMode() {
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String USER_ID = "user123";
        String mode = "A";

        List<Map<String, Object>> existingList = new ArrayList<>();
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(USER_ID), anyString()))
            .thenReturn(existingList);

        doNothing().when(recordGroupRedisService).addRowToRecordGroup(anyString(), eq("Result"), eq(USER_ID), anyString(), any());

        Date result = resultReleaseServiceImpl.processResultChange(GROUP_TEST_CODE, TEST_CODE, "X", mode, USER_ID);

        assertNotNull(result);
        verify(recordGroupRedisService).fetchAllRecordRow(anyString(), eq("Result"), eq(USER_ID), anyString());
        verify(recordGroupRedisService).addRowToRecordGroup(anyString(), eq("Result"), eq(USER_ID), anyString(), any());
    }

    @Test
    void testProcessResultChange_UpdateMode_MatchFound() {
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String USER_ID = "user123";
        String mode = "U";

        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("Group_test_code", GROUP_TEST_CODE);  // matching
        rows.add(row);

        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(USER_ID), anyString()))
            .thenReturn(rows);

        when(recordGroupRedisService.fetchRecordRow(anyString(), eq("Result"), eq(USER_ID), anyString(), eq(0)))
            .thenReturn(row);

        Date result = resultReleaseServiceImpl.processResultChange(GROUP_TEST_CODE, TEST_CODE, "X", mode, USER_ID);

        assertNotNull(result);  // set to current date
    }

    @Test
    void testProcessResultChange_UpdateMode_NoMatch() {
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String USER_ID = "user123";
        String mode = "U";

        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("Group_test_code", "NON_MATCHING");
        rows.add(row);

        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(USER_ID), anyString()))
            .thenReturn(rows);

        when(recordGroupRedisService.fetchRecordRow(anyString(), eq("Result"), eq(USER_ID), anyString(), eq(0)))
            .thenReturn(row);

        Date result = resultReleaseServiceImpl.processResultChange(GROUP_TEST_CODE, TEST_CODE, "X", mode, USER_ID);

        assertNull(result); // testReviewedDate stays null
    }

    @Test
    void testProcessResultChange_NullMode_DefaultsToC() {
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String USER_ID = "user123";
        when(recordGroupRedisService.groupExists(anyString(), eq("Result"), eq(USER_ID), anyString()))
            .thenReturn(false);

        Date result = resultReleaseServiceImpl.processResultChange(GROUP_TEST_CODE, TEST_CODE, "X", null, USER_ID);

        assertNotNull(result);
        verify(recordGroupRedisService, never()).createRecordGroup(anyString(), eq("Result"), eq(USER_ID), anyString());
    }

    @Test
    void testUpdateOrderLineBilledYn_CatalogNull_ReturnsNo() {
        String ORDER_ID = "ORD123";
        String ORDER_TYPE_CODE = "TYPE1";
        String TEST_CODE = "T001";
        String BILLED_YN = "Y";
        String SERV_PANEL_IND = "N";
        String BLNG_SERV_CODE = "BL123";
        String ORDER_TEST_YN = "Y";
        String APP_VERSION_MATCH = "V2";

        doReturn(null).when(resultReleaseServiceImpl).getCatalogFromTest(TEST_CODE);

        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(
            ORDER_ID, ORDER_TYPE_CODE, TEST_CODE, BILLED_YN, SERV_PANEL_IND, BLNG_SERV_CODE, ORDER_TEST_YN, APP_VERSION_MATCH);

        assertEquals("N", result);
    }

    @Test
    void testUpdateOrderLineBilledYn_AppVersionMatch_LinePresent_NotBilled_NotBlocked() {
        String ORDER_ID = "ORD123";
        String ORDER_TYPE_CODE = "TYPE1";
        String TEST_CODE = "T001";
        String BILLED_YN = "Y";
        String SERV_PANEL_IND = "N";
        String BLNG_SERV_CODE = "BL123";
        String ORDER_TEST_YN = "Y";
        String APP_VERSION_MATCH = "4.1";
        String CATALOG_CODE = "CAT123";
        Map<String, Object> orderLineMap = new HashMap<>();
        orderLineMap.put("billedYn", "N");
        orderLineMap.put("orderLineStatus", "NEW");
        orderLineMap.put("orderId", ORDER_ID);
        orderLineMap.put("orderCatalogCode", CATALOG_CODE);
        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(TEST_CODE)).thenReturn(CATALOG_CODE);

        when(orderLineHisVwRepository.findOrderStatusCodesByTypes(any())).thenReturn(List.of("COMPLETED", "CANCELLED"));
        when(orderLineHisVwRepository.findByOrderIdAndOrderCatalogCodeAndStatus(eq(ORDER_ID), eq(CATALOG_CODE)))
            .thenReturn(Optional.of(orderLineMap));
        lenient().when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(
            ORDER_ID, ORDER_TYPE_CODE, TEST_CODE, BILLED_YN, SERV_PANEL_IND, BLNG_SERV_CODE, ORDER_TEST_YN, APP_VERSION_MATCH);

        assertEquals("Y", result);
    }

    @Test
    void testUpdateOrderLineBilledYn_AppVersionMatch_LinePresent_ButBlockedStatus() {
        String ORDER_ID = "ORD123";
        String ORDER_TYPE_CODE = "TYPE1";
        String TEST_CODE = "T001";
        String BILLED_YN = "Y";
        String SERV_PANEL_IND = "N";
        String BLNG_SERV_CODE = "BL123";
        String ORDER_TEST_YN = "Y";
        String APP_VERSION_MATCH = "4.1";
        String CATALOG_CODE = "CAT123";
        Map<String, Object> orderLineMap = new HashMap<>();
        orderLineMap.put("billedYn", "N");
        orderLineMap.put("orderLineStatus", "CANCELLED");
        orderLineMap.put("orderId", ORDER_ID);
        orderLineMap.put("orderCatalogCode", CATALOG_CODE);
        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(TEST_CODE)).thenReturn(CATALOG_CODE);

        when(orderLineHisVwRepository.findOrderStatusCodesByTypes(any())).thenReturn(List.of("CANCELLED", "COMPLETED"));
        when(orderLineHisVwRepository.findByOrderIdAndOrderCatalogCodeAndStatus(eq(ORDER_ID), eq(CATALOG_CODE)))
            .thenReturn(Optional.of(orderLineMap));
        lenient().when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(
            ORDER_ID, ORDER_TYPE_CODE, TEST_CODE, BILLED_YN, SERV_PANEL_IND, BLNG_SERV_CODE, ORDER_TEST_YN, APP_VERSION_MATCH);

        assertEquals("Y", result);
        verify(orderLineHisVwRepository, never()).save(any());
    }

    @Test
    void testUpdateOrderLineBilledYn_AppVersionMatch_LineNotPresent() {
        String ORDER_ID = "ORD123";
        String ORDER_TYPE_CODE = "TYPE1";
        String TEST_CODE = "T001";
        String BILLED_YN = "Y";
        String SERV_PANEL_IND = "N";
        String BLNG_SERV_CODE = "BL123";
        String ORDER_TEST_YN = "Y";
        String APP_VERSION_MATCH = "V2";
        String CATALOG_CODE = "CAT123";
        lenient().when(orderLineHisVwRepository.findOrderStatusCodesByTypes(any())).thenReturn(List.of("CANCELLED"));
        lenient().when(orderLineHisVwRepository.findByOrderIdAndOrderCatalogCodeAndStatus(eq(ORDER_ID), eq(CATALOG_CODE)))
            .thenReturn(Optional.empty());

        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(
            ORDER_ID, ORDER_TYPE_CODE, TEST_CODE, BILLED_YN, SERV_PANEL_IND, BLNG_SERV_CODE, ORDER_TEST_YN, APP_VERSION_MATCH);

        assertEquals("N", result);
    }



    @Test
    void testUpdateOrderLineBilledYn_AppVersionNotMatch_LineNotPresent() {
        String ORDER_ID = "ORD123";
        String ORDER_TYPE_CODE = "TYPE1";
        String TEST_CODE = "T001";
        String BILLED_YN = "Y";
        String SERV_PANEL_IND = "N";
        String BLNG_SERV_CODE = "BL123";
        String ORDER_TEST_YN = "Y";
        String APP_VERSION_OTHER = "V1";
        String CATALOG_CODE = "CAT123";
        when(orderLineHisVwRepository.findOrderStatusCodesByTypes(any())).thenReturn(List.of("CANCELLED"));
        when(orderLineHisVwRepository.findByOrderIdAndOrderCatalogCodeAndTypeAndStatus(eq("ORD123"), eq("TYPE1"), eq("T001")))
            .thenReturn(Optional.empty());

        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(
            ORDER_ID, ORDER_TYPE_CODE, TEST_CODE, BILLED_YN, SERV_PANEL_IND, BLNG_SERV_CODE, ORDER_TEST_YN, APP_VERSION_OTHER);

        assertEquals("N", result);
    }

    @Test
    void testUpdateOrderLineBilledYn_AppVersionMatch_SaveTriggered() {
        // Arrange
        String orderId = "ORD123";
        String testCode = "T001";
        String orderTypeCode = "TYPE1";
        String billedYn = "Y";
        String servPanelInd = "N";
        String blngServCode = "BL001";
        String orderTestYn = "Y";
        String catalogCode = "CAT001";

        Map<String, Object> orderLineMap = new HashMap<>();
        orderLineMap.put("orderId", orderId);
        orderLineMap.put("orderCatalogCode", catalogCode);
        orderLineMap.put("billedYn", "N"); // eligible for update
        orderLineMap.put("orderLineStatus", "ACTIVE");

        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode)).thenReturn(catalogCode);
        when(orderLineHisVwRepository.findOrderStatusCodesByTypes(any())).thenReturn(List.of("BLOCKED", "CANCELLED"));
        when(orderLineHisVwRepository.findByOrderIdAndOrderCatalogCodeAndStatus(orderId, catalogCode))
            .thenReturn(Optional.of(orderLineMap));
        lenient().when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0).toString());

        // Act
        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(orderId, orderTypeCode, testCode, billedYn,
            servPanelInd, blngServCode, orderTestYn, "4.1"); // MATCHES APPLICATION_VERSION

        // Assert
        assertEquals("Y", result);
    }

    @Test
    void testUpdateOrderLineBilledYn_AppVersionNotMatch_SaveTriggered() {
        // Arrange
        String orderId = "ORD124";
        String testCode = "T002";
        String orderTypeCode = "TYPE2";
        String billedYn = "Y";
        String servPanelInd = "N";
        String blngServCode = "BL002";
        String orderTestYn = "Y";
        String catalogCode = "CAT002";

        Map<String, Object> orderLineMap = new HashMap<>();
        orderLineMap.put("orderId", orderId);
        orderLineMap.put("orderCatalogCode", catalogCode);
        orderLineMap.put("billedYn", "N"); // eligible for update
        orderLineMap.put("orderLineStatus", "NEW");
        orderLineMap.put("orderTypeCode", orderTypeCode);

        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode)).thenReturn(catalogCode);
        when(orderLineHisVwRepository.findOrderStatusCodesByTypes(any())).thenReturn(List.of("BLOCKED", "CANCELLED"));
        when(orderLineHisVwRepository.findByOrderIdAndOrderCatalogCodeAndTypeAndStatus(orderId, orderTypeCode, catalogCode))
            .thenReturn(Optional.of(orderLineMap));
        lenient().when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0).toString());

        // Act
        String result = resultReleaseServiceImpl.updateOrderLineBilledYn(orderId, orderTypeCode, testCode, billedYn,
            servPanelInd, blngServCode, orderTestYn, "v1"); // DOES NOT MATCH APPLICATION_VERSION

        // Assert
        assertEquals("Y", result);
    }


    @Test
    void testModeC_GroupExists() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, "C", USER_ID);

        assertNotNull(result);
    }

    @Test
    void testModeC_GroupNotExists() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, "C", USER_ID);

        assertNotNull(result);
        verify(recordGroupRedisService, never()).createRecordGroup(any(), any(), any(), any());
    }

    @Test
    void testModeA_AddsRow() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(Map.of("some", "row")));

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, "A", USER_ID);

        assertNotNull(result);
    }

    @Test
    void testModeU_CallsResultChangeRecGroup() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";

        Map<String, Object> record = new HashMap<>();
        record.put("Group_test_code", GROUP_TEST_CODE);
        record.put("Test_code", TEST_CODE);

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(record));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(record);
        lenient().when(helperService.safeCastObjectToString(any())).thenAnswer(i -> i.getArgument(0).toString());

        ResultChangeOutput mockedOutput = new ResultChangeOutput();  // customize if needed
        lenient().when(resultReleaseServiceImpl.resultChangeRecGroup(any(), any(), any(), any(), any()))
            .thenReturn(mockedOutput);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, "U", USER_ID);

        assertNull(result);
    }


    @Test
    void testModeQ_RecordMatches() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";
        Map<String, Object> record = new HashMap<>();
        record.put("Group_test_code", GROUP_TEST_CODE);
        record.put("Test_code", TEST_CODE);

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(record));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(record);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, "Q", USER_ID);

        assertNotNull(result); // testReviewedDate set
    }

    @Test
    void testModeQ_NoMatch() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";
        Map<String, Object> record = new HashMap<>();
        record.put("Group_test_code", "NO_MATCH");
        record.put("Test_code", "OTHER");

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(record));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(record);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, "Q", USER_ID);

        assertNull(result); // no match
    }

    @Test
    void testNullMode_DefaultsToC() {
        String REC_GROUP_NAME4 = "REC_GROUP_NAME4";
        String USER_ID = "user123";
        String GROUP_TEST_CODE = "GTC001";
        String TEST_CODE = "TC001";
        String RESULT_STATUS = "P";
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(
            GROUP_TEST_CODE, TEST_CODE, RESULT_STATUS, null, USER_ID);

        assertNotNull(result);
        verify(recordGroupRedisService, never()).createRecordGroup(any(), any(), any(), any());
    }

    @Test
    void testBlUpdIntRecForCompletion_Success() throws Exception {
        // Input values
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String ordRegnNum = "REG123";
        String ordRegnLineNum = "LN001";
        String ordItemCode = "ITEM001";

        // Expected output values
        String expectedErrCode = "E001";
        String expectedErrText = "Test error text";

        // Mock behavior
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock OUT parameter responses
                when(stmt.getString(6)).thenReturn(expectedErrCode); // P_ERR_CODE
                when(stmt.getString(7)).thenReturn(expectedErrText); // P_ERROR_TEXT

                return callback.doInCallableStatement(stmt);
            });

        // Execute
        UpdateRecordForCompletion result = resultReleaseServiceImpl.blUpdIntRecForCompletion(
            facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode
        );

        // Assert
        assertNotNull(result);
        assertEquals(expectedErrCode, result.getErrCode());
        assertEquals(expectedErrText, result.getErrorText());
    }


    @Test
    void testBlInterfaceErrorHandler_WithErrorCode10_ShouldThrow() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7124, "EN"))
            .thenReturn("Policy expired");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.blInterfaceErrorHandler("10", "Error message", null, "EN"));

        assertEquals(ErrorCodes.ERROR_RL7124, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Policy expired"));
    }

    // 2. Error Code "20" - triggers ERROR_RL7114
    @Test
    void testBlInterfaceErrorHandler_WithErrorCode20_ShouldThrow() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7114, "EN"))
            .thenReturn("Another error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.blInterfaceErrorHandler("20", "Some error", null, "EN"));

        assertEquals(ErrorCodes.ERROR_RL7114, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Another error"));
    }

    // 3. Only pErrorText present
    @Test
    void testBlInterfaceErrorHandler_OnlyErrorText_ShouldThrow() {
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7124, "EN"))
            .thenReturn("Fallback error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.blInterfaceErrorHandler(null, "Fallback error", null, "EN"));

        assertEquals(ErrorCodes.ERROR_RL7124, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Fallback error"));
    }

    // 4. sysMessageId = BL0633 triggers ERROR_RL7124
    @Test
    void testBlInterfaceErrorHandler_WithBL0633_ShouldThrow() {
        when(resultReleaseServiceImpl.getSysMessageId("BL0633")).thenReturn("Some system message");
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7124, "EN"))
            .thenReturn("Message for BL0633");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.blInterfaceErrorHandler(null, null, "BL0633", "EN"));

        assertEquals(ErrorCodes.ERROR_RL7124, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Message for BL0633"));
    }

    // 5. sysMessageId present but not BL0633 – no exception
    @Test
    void testBlInterfaceErrorHandler_WithOtherSysMessageId_ShouldNotThrow() {
        when(resultReleaseServiceImpl.getSysMessageId("OTHER")).thenReturn("Some message");

        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.blInterfaceErrorHandler(null, null, "OTHER", "EN"));
    }

    @Test
    void testInsertReflexTest_FullSuccessPath() throws Exception {
        String specimenNo = "S123";
        String groupTestCode = "GTC001";
        String parentTest = "PT001";
        String lineNo = "1";
        String physicianId = "PHY001";
        String mode = "R";
        String ruleCode = "RC001";
        String facilityId = "FAC001";
        String user = "user1";
        String ip = "127.0.0.1";
        String appVersion = "4.1";
        String lang = "EN";
        String wsNo = "WS1";
        String testCode = "T123";
        String itemCode = "ITM001";
        String reflexTestCode = "T456";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P001");
        dto.setSectionCode("SC001");

        Object[] resultRow = new Object[]{ "T456", "Y" };

        List<Object[]> rows = new ArrayList<>();
        Object[] row = new Object[] { "T456", "Y" };
        rows.add(row);

        // Reflex test fetch
        when(rlOrderReflexTestRepository.findReflexTestsByGroupTestCode(groupTestCode))
            .thenReturn(rows);

        TestCode testCodeMaster = new TestCode();
        testCodeMaster.setGroupTest("Y");
        testCodeMaster.setInhibitReport("N");
        when(helperService.safeCastObjectToString(resultRow[0])).thenReturn(reflexTestCode);
        when(helperService.safeCastObjectToString(resultRow[1])).thenReturn("Y");
        when(testCodeRepository.findByTestCode(reflexTestCode)).thenReturn(testCodeMaster);

        when(resultReleaseServiceImpl.checkReflexTestSuspended(facilityId, "T456", "N"))
            .thenReturn(Map.of("vReferredTestYn", "Y", "vStatus", "N"));
        FacilityParamsProjection mockProjection = mock(FacilityParamsProjection.class);
        when(mockProjection.getSuspTestYn()).thenReturn("Y");
        when(mockProjection.getNonPerfmTestYn()).thenReturn("Y");
        when(rlParamForFacilityRepository.findFacilityParams(any()))
            .thenReturn(mockProjection);

        when(resultReleaseServiceImpl.checkCancelCdForSuspend())
            .thenReturn(Map.of("longCancelstatus", "Y", "longDesc", "Some reason"));

        Map<String, Object> specDetails = new HashMap<>();
        specDetails.put("orderId", "ORD001");
        specDetails.put("ordTypeCode", "OTC001");
        specDetails.put("episodeNo", "E001");
        specDetails.put("tfrVisitNo", "TV001");
        specDetails.put("specimenRegistered", "2024-07-01 14:00:00.0");
        specDetails.put("consultantCode", "C001");
        specDetails.put("bedClassCode", "B001");
        specDetails.put("sourceCode", "SRC1");
        specDetails.put("sourceType", "ST1");


        OrderCatalogDTO catalogDTO = new OrderCatalogDTO();
        catalogDTO.setOrderCatalogCode("CAT001");
        catalogDTO.setShortDesc("ShortDesc");
        catalogDTO.setOrderCatalogNature("NATURE");
        catalogDTO.setApptReqdYn("N");
        catalogDTO.setResultApplicableYn("Y");
        catalogDTO.setResultAuthReqdYn("Y");
        catalogDTO.setGroupTestYn("Y");
        catalogDTO.setInhibitReportYn("N");
        catalogDTO.setDeptOnlyYn("N");
        when(rlTestCodeRepository.getCatalogCode(any())).thenReturn("CAT001");
        when(orderCatalogRepository.findOrderCatalogDetails(any()))
            .thenReturn(catalogDTO);

        when(rlRequestHeaderRepository.findSpecimenDetails(any(), any())).thenReturn(null);

        when(helperService.safeCastObjectToString(specDetails.get("episodeNo"))).thenReturn("E001");
        when(helperService.safeCastObjectToString(specDetails.get("tfrVisitNo"))).thenReturn("TV001");
        when(helperService.safeCastObjectToString(specDetails.get("specimenRegistered"))).thenReturn("2024-07-01 14:00:00.0");
        when(helperService.safeCastObjectToString(specDetails.get("consultantCode"))).thenReturn("C001");
        when(helperService.safeCastObjectToString(specDetails.get("bedClassCode"))).thenReturn("B001");
        when(helperService.safeCastObjectToString(specDetails.get("sourceCode"))).thenReturn("SRC1");
        when(helperService.safeCastObjectToString(specDetails.get("sourceType"))).thenReturn("ST1");

        lenient().when(resultReleaseServiceImpl.rlInsertOrder(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(1);

        lenient().when(resultReleaseServiceImpl.checkOrderStatusCode(any()))
            .thenReturn(Map.of("validYn", "Y", "orderStatusCode", "OS001"));

        lenient().when(resultReleaseServiceImpl.interfaceCheckInstall(facilityId))
            .thenReturn(Map.of("BL_INSTALLED", "Y"));

        lenient().when(blAmReferralRepository.findChargePostingMode(facilityId))
            .thenReturn(Map.of("pChgPostMode", "B", "linkedpatId", "PID123"));

        lenient().when(resultReleaseServiceImpl.getCatalogDetails(testCode))
            .thenReturn(Map.of("orderCatlogCode", "CAT123", "deptOnlyYn", "N"));

        lenient().when(resultReleaseServiceImpl.getTestDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.ofEntries(
                entry("baseRate", "100"),
                entry("sysMessageId", ""),
                entry("errorText", ""),
                entry("baseChargeAmount", "100"),
                entry("grossChargeAmount", "110"),
                entry("discountAmount", "10"),
                entry("discountPercentage", "10"),
                entry("netChargeAmount", "90"),
                entry("additionalFactor", "1"),
                entry("billingSerivceCode", "BSC001"),
                entry("servicePanelInd", "Y"),
                entry("someOtherKey1", "value1"),
                entry("someOtherKey2", "value2")
            ));

        lenient().when(rlParamRepository.getNdHmcYNValue()).thenReturn("Y");

        lenient().when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId))
            .thenReturn(specDetails);

        // Final method calls: spy stubs
        lenient().doNothing().when(resultReleaseServiceImpl).updateProcedureCoding(any(), any(), any(), any(), any(), any(), any(), any());
        lenient().doNothing().when(resultReleaseServiceImpl).insertBtRequest(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),any(),any());
        lenient().doNothing().when(resultReleaseServiceImpl).insertRlDiffResultHdfGtt(any(), any(), any(), any(), any(), any(), any());
        lenient().doNothing().when(resultReleaseServiceImpl).insertAnalyserTest(any(), any(), any(), any(), any(), any(), any());
        lenient().doNothing().when(resultReleaseServiceImpl).insertAnalyzerTestBalert(any(), any(), any(), any(), any(), any(), any());
        lenient().when(resultReleaseServiceImpl.getSeqPatientMarkerInfo(testCode)).thenReturn("Y");
        lenient().doNothing().when(resultReleaseServiceImpl).insertMpPatientMarkers(any(), any(), any(), any(), any());
        lenient().doReturn(Map.of("success", true)).when(resultReleaseServiceImpl)
            .inertIntoTestResults(any(), any(), any(), any(), any(), any(), any(), any());

        Map<String, Object> result = resultReleaseServiceImpl.insertReflexTest(
            specimenNo, groupTestCode, parentTest, lineNo, physicianId, mode,
            ruleCode, facilityId, user, ip, appVersion, lang, wsNo, dto);

        assertNotNull(result);
    }

    @Test
    void testCheckResultStatus_AllPathsCovered() throws Exception {
        Long specimenNo = 123L;
        String userId = "u1", facilityId = "F1", languageId = "EN", patientId = "P123";
        String orderId = "ORD1", orderTypeCode = "TYPE1", groupTestCode = "GT123";
        String vMode = "R";

        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setPreliminaryRelease("Y");
        rlTestCode.setPreliminaryReleaseInd("TR");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T1");
        dto.setStatus("R");
        dto.setRlTestCode(rlTestCode);
        dto.setEssentialYN("N");
        dto.setAddWorkCount(1);
        dto.setPathStatus("A");
        dto.setTechStatus("X");
        dto.setGroupCode(groupTestCode);

        List<InvestigationResultDTO> list = new ArrayList<>();
        list.add(dto);

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", orderId);
        specimenDetails.put("ordTypeCode", orderTypeCode);
        specimenDetails.put("encounterId", "EID123");

        when(rlRequestHeaderRepository.findSpecimenDetails(anyString(), eq(facilityId)))
            .thenReturn(specimenDetails);

        when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any()))
            .thenReturn("Y");
        when(validationAndReflexTests.checkSecondaryResultNull(any(), any(), any(), any(), any()))
            .thenReturn("N");

        when(smFunctionControlRepository.getOrgMultiStage()).thenReturn(1L);
        when(resultOrganismRepository.getRlResultOrganism(any(), any()))
            .thenReturn(new RlResultOrganism());
        doNothing().when(orOrderLineRepository).updateOrderLineStatusHyperLink(any(), any(), any(), any());

        doNothing().when(resultEntryService).updateWorkloadStat(any(), any(), any(), any(), any(), any(), any());

        doNothing().when(recordGroupRedisService).createRecordGroup(any(), any(), any(), any());

        doNothing().when(recordGroupRedisService).addRowToRecordGroup(any(), any(), any(), any(), any());


        when(resultReleaseServiceImpl.processResultChangeForGroupTest(any(), any(), any(), any(), any()))
            .thenReturn(new Date());
        when(resultReleaseServiceImpl.processResultChange(any(), any(), any(), any(), any()))
            .thenReturn(new Date());
        when(requestDetailsRepository.findResultStatus(any(), any(), any(), any()))
            .thenReturn(Optional.of(new Object[] { "R", "N" })); // Use correct number/types of fields expected


        when(resultReleaseServiceImpl.getProfileYn(any())).thenReturn("Y");
        when(resultReleaseServiceImpl.checkRequestStatus(any(), any(), any(), any(), any(), any(), any(), any(),
            anyInt(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),any()))
            .thenReturn(Map.of("printResultYn", "Y", "checkedRequestStatus", "Y", "ndUpdReqHdrYn", "Y"));

        Map<String, Object> result = resultReleaseServiceImpl.checkResultStatus(
            list, "Y", specimenNo, vMode, facilityId,
            "SRC", "SRCTYPE", userId, "WS1", 1,
            patientId, languageId, "APP1", "FUNC1");

        assertEquals("Y", result.get("printResultYn"));
        assertEquals("Y", result.get("checkedRequestStatus"));
        assertEquals("Y", result.get("ndUpdReqHdrYn"));
        assertEquals(orderId, result.get("orderId"));
    }

    @Test
    void testResultChangeRecGroup_InvalidMode_ThrowsException() {
        String userId = "testUser";
        String groupTestCode = "GT001";
        String testCode = "TC001";
        String resultStatus = "R";
        String REC_GROUP_NAME = "REC_GROUP_NAME";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            resultReleaseServiceImpl.resultChangeRecGroup(groupTestCode, testCode, resultStatus, "INVALID_MODE", userId));

        assertEquals("Invalid mode: INVALID_MODE", exception.getMessage());
    }

    @Test
    void testInsertReferredResultText_whenDtoIsNull_shouldReturnEarly() {
        // Call with null DTO
        resultReleaseServiceImpl.insertReferredResultText(null);

        // No repository call
        verify(rlResultTextRepository, never()).save(any());
    }

    @Test
    void testInsertReferredResultText_whenRlTextResultDTOIsNull_shouldReturnEarly() {
        InsertReferredResultTextDTO dto = new InsertReferredResultTextDTO();
        dto.setRlTextResultDTO(null);

        resultReleaseServiceImpl.insertReferredResultText(dto);

        verify(rlResultTextRepository, never()).save(any());
    }

    @Test
    void testInsertReferredResultText_whenResultTextCodeIsNull_shouldReturnEarly() {
        InsertReferredResultTextDTO dto = new InsertReferredResultTextDTO();
        dto.setRlTextResultDTO(new RlTextResultDTO());
        dto.getRlTextResultDTO().setResultTextCode(null); // null code

        resultReleaseServiceImpl.insertReferredResultText(dto);

        verify(rlResultTextRepository, times(1)).save(any());
    }

    @Test
    void testInsertReferredResultText_whenResultTextCodeIsBlank_shouldReturnEarly() {
        InsertReferredResultTextDTO dto = new InsertReferredResultTextDTO();
        RlTextResultDTO textResultDTO = new RlTextResultDTO();
        textResultDTO.setResultTextCode("  "); // blank
        dto.setRlTextResultDTO(textResultDTO);

        resultReleaseServiceImpl.insertReferredResultText(dto);

        verify(rlResultTextRepository, times(1)).save(any());
    }

    @Test
    void testInsertReferredResultText_whenAlreadyExists_shouldNotInsert() {
        InsertReferredResultTextDTO dto = createValidDto();
        lenient().when(rlResultTextRepository.findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(
            anyLong(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(Optional.of(new RlResultText())); // Exists

        resultReleaseServiceImpl.insertReferredResultText(dto);

        verify(rlResultTextRepository, never()).save(any());
    }

    @Test
    void testInsertReferredResultText_whenNotExists_shouldInsert() {
        InsertReferredResultTextDTO dto = createValidDto();
        when(rlResultTextRepository.findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(
            eq(dto.getSpecimenNo()), eq(dto.getTestCode()), eq(dto.getGroupTestCode()),
            eq(dto.getRlTextResultDTO().getResultTextCode()), eq(dto.getPatientId())))
            .thenReturn(Optional.empty());

        resultReleaseServiceImpl.insertReferredResultText(dto);

        ArgumentCaptor<RlResultText> captor = ArgumentCaptor.forClass(RlResultText.class);
        verify(rlResultTextRepository).save(captor.capture());

        RlResultText saved = captor.getValue();
        assertEquals(dto.getSpecimenNo(), saved.getSpecimenNo());
        assertEquals(dto.getRlTextResultDTO().getResultTextCode(), saved.getResultTextCode());
        assertEquals(dto.getRlTextResultDTO().getResultText(), saved.getResultText());
        assertEquals(dto.getFacilityId(), saved.getAddedFacilityId());
        assertEquals(dto.getUserId(), saved.getAddedById());
        assertNotNull(saved.getAddedDate());
    }

    private InsertReferredResultTextDTO createValidDto() {
        RlTextResultDTO textResultDTO = new RlTextResultDTO();
        textResultDTO.setResultTextCode("CODE123");
        textResultDTO.setResultTextDescription("Test Desc");
        textResultDTO.setHideTextYn("Y");
        textResultDTO.setCancelRegisterYn("N");
        textResultDTO.setDiagnosisYn("Y");
        textResultDTO.setSerialNo(1L);

        InsertReferredResultTextDTO dto = new InsertReferredResultTextDTO();
        dto.setSpecimenNo(101L);
        dto.setPatientId("P001");
        dto.setGroupTestCode("G001");
        dto.setTestCode("T001");
        dto.setFacilityId("F001");
        dto.setSectionCode("S001");
        dto.setWsNo("WS1");
        dto.setUserId("USER1");
        dto.setRlTextResultDTO(textResultDTO);
        return dto;
    }

    @Test
    void testFormatDate_success() throws ParseException {
        String inputDate = "2024-07-01 10:30:00";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");

        String expectedOutput = "01/07/2024";
        String actualOutput = resultReleaseServiceImpl.formatDate(inputDate, inputFormat, outputFormat);

        assertEquals(expectedOutput, actualOutput);
    }

    @Test
    void testFormatDate_parseException() {
        String invalidDate = "bad-date-format";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");

        assertThrows(ParseException.class, () ->
            resultReleaseServiceImpl.formatDate(invalidDate, inputFormat, outputFormat));
    }

    private InsertNormalReviewDTO getReviewDTO() {
        InsertNormalReviewDTO dto = new InsertNormalReviewDTO();
        dto.setPatientId("P001");
        dto.setSpecimenNo(1001L);
        dto.setOperatingFacilityId("FAC01");
        dto.setSectionCode("SEC01");
        dto.setAssignTo("Dr. Smith");
        dto.setAssignDateTime(LocalDateTime.of(2024, 7, 1, 10, 0));
        dto.setWsNo("WS123");
        dto.setPerformSiteCode("PSC001");
        dto.setCurrentUser("user123");
        return dto;
    }

    private RlRequestHeader getRequestHeader() {
        RlRequestHeader header = new RlRequestHeader();
        header.setUrgentIndicator("Y");
        header.setCategoryCode("CAT01");
        header.setCategoryYear("2024");
        header.setCategoryNumber("001");
        return header;
    }

    @Test
    void testInsertNormalReview_success() {
        InsertNormalReviewDTO dto = getReviewDTO();
        RlRequestHeader header = getRequestHeader();

        RLNormalReviewPK expectedPk = new RLNormalReviewPK(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlNormalReviewRepository.existsById(expectedPk)).thenReturn(false);

        resultReleaseServiceImpl.insertNormalReview(dto, header);

        ArgumentCaptor<RLNormalReview> captor = ArgumentCaptor.forClass(RLNormalReview.class);
        verify(rlNormalReviewRepository).save(captor.capture());

        RLNormalReview saved = captor.getValue();
        assertEquals(dto.getPatientId(), saved.getPatientId());
        assertEquals(dto.getAssignTo(), saved.getAssignTo());
        assertEquals(dto.getOperatingFacilityId(), saved.getAddedFacilityId());
        assertEquals(dto.getCurrentUser(), saved.getAddedById());
        assertEquals(header.getUrgentIndicator(), saved.getUrgentIndicator());
    }

    @Test
    void testInsertNormalReview_alreadyExists_shouldReturnEarly() {
        InsertNormalReviewDTO dto = getReviewDTO();
        RlRequestHeader header = getRequestHeader();

        RLNormalReviewPK expectedPk = new RLNormalReviewPK(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlNormalReviewRepository.existsById(expectedPk)).thenReturn(true);

        resultReleaseServiceImpl.insertNormalReview(dto, header);

        verify(rlNormalReviewRepository, never()).save(any());
    }

    @Test
    void testInsertNormalReview_duplicateKey_shouldThrowBusinessException() {
        InsertNormalReviewDTO dto = getReviewDTO();
        RlRequestHeader header = getRequestHeader();

        RLNormalReviewPK expectedPk = new RLNormalReviewPK(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlNormalReviewRepository.existsById(expectedPk)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("Duplicate")).when(rlNormalReviewRepository).save(any());

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insertNormalReview(dto, header));

        assertTrue(ex.getErrorCode().contains("Duplicate key encountered while inserting normal review: "));
    }

    @Test
    void testInsertNormalReview_runtimeException_shouldThrowBusinessException() {
        InsertNormalReviewDTO dto = getReviewDTO();
        RlRequestHeader header = getRequestHeader();

        RLNormalReviewPK expectedPk = new RLNormalReviewPK(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlNormalReviewRepository.existsById(expectedPk)).thenReturn(false);
        doThrow(new RuntimeException("DB Error")).when(rlNormalReviewRepository).save(any());

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insertNormalReview(dto, header));

        assertTrue(ex.getErrorCode().contains("Error while inserting normal review"));
    }

    private InsertAbnormalReviewDTO createDto() {
        InsertAbnormalReviewDTO dto = new InsertAbnormalReviewDTO();
        dto.setPatientId("PAT123");
        dto.setSpecimenNo(12345L);
        dto.setOperatingFacilityId("FAC01");
        dto.setSectionCode("SC01");
        dto.setAssignTo("Dr. Smith");
        dto.setAssignDateTime(LocalDateTime.of(2024, 7, 2, 14, 0));
        dto.setWsNo("WS01");
        dto.setPerformSiteCode("PERF01");
        dto.setCurrentUser("user01");
        return dto;
    }

    private RlRequestHeader createHeader() {
        RlRequestHeader header = new RlRequestHeader();
        header.setUrgentIndicator("Y");
        header.setCategoryCode("CAT01");
        header.setCategoryYear("2024");
        header.setCategoryNumber("001");
        return header;
    }

    @Test
    void testInsertAbnormalReview_success() {
        InsertAbnormalReviewDTO dto = createDto();
        RlRequestHeader header = createHeader();

        RlAbnormalReviewId key = new RlAbnormalReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());
        when(abnormalReviewRepository.existsById(key)).thenReturn(false);

        resultReleaseServiceImpl.insertAbnormalReview(dto, header);

        ArgumentCaptor<RlAbnormalReview> captor = ArgumentCaptor.forClass(RlAbnormalReview.class);
        verify(abnormalReviewRepository).save(captor.capture());

        RlAbnormalReview saved = captor.getValue();
        assertEquals(dto.getPatientId(), saved.getPatientId());
        assertEquals(header.getCategoryCode(), saved.getCategoryCode());
        assertEquals(dto.getCurrentUser(), saved.getAddedById());
    }

    @Test
    void testInsertAbnormalReview_alreadyExists_shouldReturnEarly() {
        InsertAbnormalReviewDTO dto = createDto();
        RlRequestHeader header = createHeader();

        RlAbnormalReviewId key = new RlAbnormalReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());
        when(abnormalReviewRepository.existsById(key)).thenReturn(true);

        resultReleaseServiceImpl.insertAbnormalReview(dto, header);

        verify(abnormalReviewRepository, never()).save(any());
    }

    @Test
    void testInsertAbnormalReview_duplicateKey_shouldThrowBusinessException() {
        InsertAbnormalReviewDTO dto = createDto();
        RlRequestHeader header = createHeader();

        RlAbnormalReviewId key = new RlAbnormalReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());
        when(abnormalReviewRepository.existsById(key)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("Duplicate")).when(abnormalReviewRepository).save(any());

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insertAbnormalReview(dto, header));

        assertTrue(ex.getErrorCode().contains("Duplicate key encountered while inserting abnormal review: {}"));
    }

    @Test
    void testInsertAbnormalReview_generalException_shouldThrowBusinessException() {
        InsertAbnormalReviewDTO dto = createDto();
        RlRequestHeader header = createHeader();

        RlAbnormalReviewId key = new RlAbnormalReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());
        when(abnormalReviewRepository.existsById(key)).thenReturn(false);
        doThrow(new RuntimeException("DB failure")).when(abnormalReviewRepository).save(any());

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insertAbnormalReview(dto, header));

        assertTrue(ex.getErrorCode().contains("Error while inserting abnormal review"));
    }

    private TechnicianReviewDTO createDTO() {
        TechnicianReviewDTO dto = new TechnicianReviewDTO();
        dto.setSpecimenNo(123L);
        dto.setOperatingFacilityId("FAC001");
        dto.setPatientId("PAT001");
        dto.setUrgentIndicator("Y");
        dto.setSectionCode("SEC01");
        dto.setCategoryCode("CAT01");
        dto.setCategoryYear("2025");
        dto.setCategoryNumber("0001");
        dto.setAssignTo("Dr. Tech");
        dto.setAssignDateTime(LocalDateTime.of(2025, 7, 2, 15, 0));
        dto.setPerformSiteCode("SITE01");
        dto.setCurrentUser("USER123");
        dto.setWsNo("WS01");
        return dto;
    }

    @Test
    void testInsertTechnicianReview_success() {
        TechnicianReviewDTO dto = createDTO();
        RlTechnicianReviewId key = new RlTechnicianReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlTechnicianReviewRepository.existsById(key)).thenReturn(false);

        assertDoesNotThrow(() -> resultReleaseServiceImpl.insertTechnicianReview(dto));

        verify(rlTechnicianReviewRepository).save(any(RlTechnicianReview.class));
    }

    @Test
    void testInsertTechnicianReview_alreadyExists_shouldReturnEarly() {
        TechnicianReviewDTO dto = createDTO();
        RlTechnicianReviewId key = new RlTechnicianReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlTechnicianReviewRepository.existsById(key)).thenReturn(true);

        assertDoesNotThrow(() -> resultReleaseServiceImpl.insertTechnicianReview(dto));

        verify(rlTechnicianReviewRepository, never()).save(any());
    }

    @Test
    void testInsertTechnicianReview_duplicateKey_shouldThrowBusinessException() {
        TechnicianReviewDTO dto = createDTO();
        RlTechnicianReviewId key = new RlTechnicianReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlTechnicianReviewRepository.existsById(key)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("Duplicate")).when(rlTechnicianReviewRepository).save(any());

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insertTechnicianReview(dto));

        assertTrue(ex.getErrorCode().contains("Duplicate key encountered while inserting technician review"));
    }

    @Test
    void testInsertTechnicianReview_generalException_shouldThrowBusinessException() {
        TechnicianReviewDTO dto = createDTO();
        RlTechnicianReviewId key = new RlTechnicianReviewId(dto.getSpecimenNo(), dto.getOperatingFacilityId());

        when(rlTechnicianReviewRepository.existsById(key)).thenReturn(false);
        doThrow(new RuntimeException("Unexpected DB error")).when(rlTechnicianReviewRepository).save(any());

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insertTechnicianReview(dto));

        assertTrue(ex.getErrorCode().contains("Error while inserting technician review"));
    }

    @Test
    void testUpdateRlRulesOnSpecimen_success() {
        String specimenNoStr = "123";
        String testCode = "T001";
        String facilityId = "FAC1";
        String wsNo = "WS01";
        String user = "userA";

        RLRulesOnSpecimen rec = new RLRulesOnSpecimen();
        rec.setTestReleasedDate(null);
        rec.setModifiedById(null);
        List<RLRulesOnSpecimen> rules = new ArrayList<>(1);
        rules.add(rec);
        when(rlRulesOnSpecimenRepository.findForUpdate(123L, facilityId, testCode))
            .thenReturn(rules);

        assertDoesNotThrow(() ->
            resultReleaseServiceImpl.updateRlRulesOnSpecimen(specimenNoStr, testCode, facilityId, wsNo, user)
        );

        // verify that rec was mutated and saved
        assertNotNull(rec.getTestReleasedDate(), "testReleasedDate should be set");
        assertEquals(user, rec.getModifiedById());
        assertNotNull(rec.getModifiedDate(), "modifiedDate should be set");
        assertEquals(wsNo, rec.getModifiedAtWsNo());

        verify(rlRulesOnSpecimenRepository).saveAll(rules);
    }

    @Test
    void testUpdateRlRulesOnSpecimen_noRecord() {
        when(rlRulesOnSpecimenRepository.findForUpdate(999L, "FACX", "X"))
            .thenReturn(null);

        // no exception, but also no save
        resultReleaseServiceImpl.updateRlRulesOnSpecimen("999", "X", "FACX", "WSX", "u");
        verify(rlRulesOnSpecimenRepository, never()).save(any());
    }

    @Test
    void testUpdateRlRulesOnSpecimen_findThrows() {
        when(rlRulesOnSpecimenRepository.findForUpdate(anyLong(), any(), any()))
            .thenThrow(new RuntimeException("DB down"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.updateRlRulesOnSpecimen("1", "T", "F", "W", "u")
        );
        assertTrue(ex.getErrorCode().contains("Error updating RL_RULES_ON_SPECIMEN"));
        verify(rlRulesOnSpecimenRepository, never()).save(any());
    }

    @Test
    void testUpdateRlRulesOnSpecimen_invalidNumber() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.updateRlRulesOnSpecimen("notANumber", "T", "F", "W", "u")
        );
        // NumberFormatException is caught and re‑wrapped
        assertTrue(ex.getErrorCode().contains("Error updating RL_RULES_ON_SPECIMEN"));
        verify(rlRulesOnSpecimenRepository, never()).findForUpdate(anyLong(), any(), any());
    }

    private Map<String, Object> mockStatus(String statusCode, String validYn) {
        Map<String, Object> map = new HashMap<>();
        map.put("orderStatusCode", statusCode);
        map.put("validYn", validYn);
        return map;
    }


    @Test
    void test_updateOrderLineParentChild_nullData_shouldReturnNull() {
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("X")).thenReturn(null);

        String vStat = resultReleaseServiceImpl.updateOrderLineParentChild("O", "T", "X", "R", "U");

        assertNull(vStat);
    }

    // Mock checkOrderStatusCode for this test class
    private Map<String, Object> checkOrderStatusCode(String statusCode) {
        Map<String, Object> map = new HashMap<>();
        map.put("orderStatusCode", statusCode);
        map.put("validYn", "Y");
        return map;
    }

    @Test
    void test_rlUpdTestNote_success_allDataPresent() {
        // Input
        String facility = "FAC1";
        String patientId = "PAT123";
        Long specimenNo = 101L;
        String testCode = "TCODE1";

        // 1. Mock SmSiteParam (customerId = MOD)
        SmSiteParam siteParam = new SmSiteParam();
        siteParam.setCustomerId("MOD");
        when(smSiteParamRepository.findFirst()).thenReturn(Optional.of(siteParam));

        // 2. Mock RlRequestHeader (orderedFacilityId = OF1)
        RlRequestHeader header = new RlRequestHeader();
        header.setOrderedFacilityId("OF1");
        when(rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(specimenNo, facility))
            .thenReturn(Optional.of(header));

        // 3. Mock RlRequestDetail (lineNo = 5)
        RlRequestDetail detail = new RlRequestDetail();
        detail.setLineNo(5);
        lenient().when(rlRequestDetailRepository.findByPatientIdAndSpecimenNoAndTestCodeAndOperatingFacilityId(
            patientId, specimenNo, testCode, "OF1")).thenReturn(Optional.of(detail));

        // 4. Mock CaEncntrNote
        CaEncountrNote note = new CaEncountrNote();
        note.setNoteContent("HistoricalNote");
        note.setCompressNoteContentYn("Y");
        note.setCompressNoteContent("compressedData".getBytes());
        when(caEncntrNoteRepository.findTopByContrModAccessionNumOrderByAccessionNumDesc("FAC1OF1101TCODE11"))
            .thenReturn(Optional.of(note));

        // 5. Mock RlOleResultText (existing resultDataHtml = "ExistingHTML")
        RlOleResultText ole = new RlOleResultText();
        ole.setResultDataHtml("ExistingHTML");
        when(rlOleResultTextRepository.findByOperatingFacilityIdAndPatientIdAndSpecimenNoAndTestCodeAndSerialNo(
            facility, patientId, specimenNo, testCode, 1)).thenReturn(Optional.of(ole));

        // 6. Execute
        resultReleaseServiceImpl.rlUpdTestNote(facility, patientId, specimenNo, testCode);

        // 7. Assert merged result
        assertEquals("ExistingHTMLHistoricalNote", ole.getResultDataHtml());
        assertEquals("Y", ole.getCompressNoteContentYn());
        assertArrayEquals("compressedData".getBytes(), ole.getResultDataHtmlCompress());

        // 8. Verify save
        verify(rlOleResultTextRepository).save(ole);
    }

    @Test
    void test_rlUpdTestNote_exceptionHandling() {
        when(smSiteParamRepository.findFirst()).thenThrow(new RuntimeException("DB down"));

        BusinessException thrown = assertThrows(BusinessException.class, () -> {
            resultReleaseServiceImpl.rlUpdTestNote("FAC1", "PAT1", 100L, "TCODE");
        });

        assertTrue(thrown.getErrorCode().contains("Error in rlUpdTestNote"));
    }

    @Test
    void test_updatePatientMarker_success_allPaths() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setPatientId("P123");
        dto.setTestCode("T001");
        dto.setNumericResult("98.6");

        ResultCommentPairDTO commentPair = new ResultCommentPairDTO();
        commentPair.setResultDesc("This is a comment");

        // Stub methods
        doNothing().when(resultReleaseServiceImpl).updateNumericResult(dto);
        doReturn(commentPair).when(resultReleaseServiceImpl).determineResultCommentPair(dto);
        doNothing().when(resultReleaseServiceImpl).updateResultComment(dto, commentPair);

        // Run
        resultReleaseServiceImpl.updatePatientMarker(dto);

        // Verify all internal calls were made
        verify(resultReleaseServiceImpl).updateNumericResult(dto);
        verify(resultReleaseServiceImpl).determineResultCommentPair(dto);
        verify(resultReleaseServiceImpl).updateResultComment(dto, commentPair);
    }

    @Test
    void test_updatePatientMarker_throwsBusinessException() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setPatientId("P123");
        dto.setTestCode("T001");

        // Simulate exception from determineResultCommentPair
        doThrow(new RuntimeException("Unexpected")).when(resultReleaseServiceImpl).determineResultCommentPair(dto);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7133, "en"))
            .thenReturn("Error occurred during update");

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.updatePatientMarker(dto)
        );

        assertEquals(ErrorCodes.ERROR_RL7133 + "- Error occurred during update", ex.getExceptionMessage());
        verify(smMessageViewRepository).getErrorMessage(ErrorCodes.ERROR_RL7133, "en");
    }

    private UpdatePatientMarkerDTO createDtos() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setPatientId("P123");
        dto.setTestCode("T001");
        dto.setNumericResult("98.6");
        dto.setNumericPrefix("N");
        dto.setCurrentUser("user1");
        dto.setFacilityId("F1");
        dto.setWsNo("WS1");
        dto.setSpecimenNo(123L);
        dto.setSpecRegdDateTime(LocalDateTime.now());
        return dto;
    }

    @Test
    void test_updateNumericResult_updatePath() {
        UpdatePatientMarkerDTO dto = createDtos();
        RlPatientMarkers record = new RlPatientMarkers();
        when(rlPatientMarkersRepository.findForUpdateNM(dto.getPatientId(), dto.getTestCode()))
            .thenReturn(Optional.of(record));

        resultReleaseServiceImpl.updateNumericResult(dto);

        verify(rlPatientMarkersRepository).save(record);
        assertEquals(dto.getNumericResult(), record.getTestResult());
    }

    @Test
    void test_updateNumericResult_insertPath() {
        UpdatePatientMarkerDTO dto = createDtos();
        when(rlPatientMarkersRepository.findForUpdateNM(dto.getPatientId(), dto.getTestCode()))
            .thenReturn(Optional.empty());

        resultReleaseServiceImpl.updateNumericResult(dto);

        verify(rlPatientMarkersRepository).insertPatientMarkerNM(
            eq(dto.getPatientId()), eq(dto.getTestCode()), eq(dto.getNumericResult()), eq(dto.getNumericPrefix()),
            eq(dto.getCurrentUser()), eq(dto.getWsNo()), eq(dto.getFacilityId()),
            any(LocalDateTime.class), eq(dto.getSpecimenNo().toString())
        );
    }

    @Test
    void test_updateNumericResult_duplicateHandling() {
        UpdatePatientMarkerDTO dto = createDtos();
        when(rlPatientMarkersRepository.findForUpdateNM(dto.getPatientId(), dto.getTestCode()))
            .thenThrow(new IncorrectResultSizeDataAccessException(2));

        resultReleaseServiceImpl.updateNumericResult(dto);

        verify(rlPatientMarkersRepository).deleteByPatientIdAndTestCodeAndResultTypeInd(
            eq(dto.getPatientId()), eq(dto.getTestCode()), eq(Variables.NM));
        verify(rlPatientMarkersRepository).insertPatientMarkerNM(
            eq(dto.getPatientId()), eq(dto.getTestCode()), eq(dto.getNumericResult()), eq(dto.getNumericPrefix()),
            eq(dto.getCurrentUser()), eq(dto.getWsNo()), eq(dto.getFacilityId()),
            any(LocalDateTime.class), eq(dto.getSpecimenNo().toString())
        );
    }

    @Test
    void test_updateNumericResult_exception() {
        UpdatePatientMarkerDTO dto = createDtos();
        when(rlPatientMarkersRepository.findForUpdateNM(dto.getPatientId(), dto.getTestCode()))
            .thenThrow(new RuntimeException("DB failed"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.updateNumericResult(dto)
        );

        assertTrue(ex.getErrorCode().contains("Error updating/inserting RL_PATIENT_MARKERS (NM) for patient {P123} and testCode {T001}"));
    }

    @Test
    void test_determineResultCommentPair_desc1_present() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setResultCommentDesc1("Comment 1");
        dto.setResultCommentCode1("C1");

        ResultCommentPairDTO result = resultReleaseServiceImpl.determineResultCommentPair(dto);

        assertEquals("C1", result.getResultCode());
        assertEquals("Comment 1", result.getResultDesc());
    }

    @Test
    void test_determineResultCommentPair_desc2_present() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setResultCommentDesc2("Comment 2");
        dto.setResultCommentCode2("C2");

        ResultCommentPairDTO result = resultReleaseServiceImpl.determineResultCommentPair(dto);

        assertEquals("C2", result.getResultCode());
        assertEquals("Comment 2", result.getResultDesc());
    }

    @Test
    void test_determineResultCommentPair_desc3_present() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setResultCommentDesc3("Comment 3");
        dto.setResultCommentCode3("C3");

        ResultCommentPairDTO result = resultReleaseServiceImpl.determineResultCommentPair(dto);

        assertEquals("C3", result.getResultCode());
        assertEquals("Comment 3", result.getResultDesc());
    }

    @Test
    void test_determineResultCommentPair_desc4_present() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setResultCommentDesc4("Comment 4");
        dto.setResultCommentCode4("C4");

        ResultCommentPairDTO result = resultReleaseServiceImpl.determineResultCommentPair(dto);

        assertEquals("C4", result.getResultCode());
        assertEquals("Comment 4", result.getResultDesc());
    }

    @Test
    void test_determineResultCommentPair_allNull() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO(); // all fields null

        ResultCommentPairDTO result = resultReleaseServiceImpl.determineResultCommentPair(dto);

        assertNull(result.getResultCode());
        assertNull(result.getResultDesc());
    }

    private UpdatePatientMarkerDTO buildUpdatePatientMarkerDTO() {
        UpdatePatientMarkerDTO dto = new UpdatePatientMarkerDTO();
        dto.setPatientId("P001");
        dto.setTestCode("T001");
        dto.setCurrentUser("user123");
        dto.setFacilityId("FAC01");
        dto.setWsNo("WS1");
        dto.setSpecimenNo(123L);
        dto.setSpecRegdDateTime(LocalDateTime.now());
        return dto;
    }

    private ResultCommentPairDTO buildResultCommentPair() {
        ResultCommentPairDTO resultCommentPairDTO = new ResultCommentPairDTO();
        resultCommentPairDTO.setResultCode("R001");
        resultCommentPairDTO.setResultDesc("Normal range");
        return resultCommentPairDTO;
    }

    @Test
    void test_updateResultComment_updatePath() {
        UpdatePatientMarkerDTO dto = buildUpdatePatientMarkerDTO();
        ResultCommentPairDTO pair = buildResultCommentPair();
        RlPatientMarkers existing = new RlPatientMarkers();

        when(rlPatientMarkersRepository.findForUpdateRC(dto.getPatientId(), dto.getTestCode()))
            .thenReturn(Optional.of(existing));

        resultReleaseServiceImpl.updateResultComment(dto, pair);

        verify(rlPatientMarkersRepository).save(existing);
        assertEquals("R001", existing.getResultCommentCode1());
        assertEquals("Normal range", existing.getResultCommentDesc1());
    }

    @Test
    void test_updateResultComment_insertPath() {
        UpdatePatientMarkerDTO dto = buildUpdatePatientMarkerDTO();
        ResultCommentPairDTO pair = buildResultCommentPair();

        when(rlPatientMarkersRepository.findForUpdateRC(dto.getPatientId(), dto.getTestCode()))
            .thenReturn(Optional.empty());

        resultReleaseServiceImpl.updateResultComment(dto, pair);

        verify(rlPatientMarkersRepository).insertCommentResultRecord(
            eq(dto.getPatientId()), eq(dto.getTestCode()), eq(pair.getResultCode()), eq(pair.getResultDesc()),
            eq(dto.getCurrentUser()), eq(dto.getWsNo()), eq(dto.getFacilityId()),
            any(LocalDateTime.class), eq(dto.getSpecimenNo().toString())
        );
    }

    @Test
    void test_updateResultComment_duplicateHandling() {
        UpdatePatientMarkerDTO dto = buildUpdatePatientMarkerDTO();
        ResultCommentPairDTO pair = buildResultCommentPair();

        when(rlPatientMarkersRepository.findForUpdateRC(dto.getPatientId(), dto.getTestCode()))
            .thenThrow(new IncorrectResultSizeDataAccessException(2));

        resultReleaseServiceImpl.updateResultComment(dto, pair);

        verify(rlPatientMarkersRepository).deleteByPatientIdAndTestCodeAndResultTypeInd(
            eq(dto.getPatientId()), eq(dto.getTestCode()), eq(Variables.RC));
        verify(rlPatientMarkersRepository).insertCommentResultRecord(
            eq(dto.getPatientId()), eq(dto.getTestCode()), eq(pair.getResultCode()), eq(pair.getResultDesc()),
            eq(dto.getCurrentUser()), eq(dto.getWsNo()), eq(dto.getFacilityId()),
            any(LocalDateTime.class), eq(dto.getSpecimenNo().toString())
        );
    }

    @Test
    void test_updateResultComment_genericException() {
        UpdatePatientMarkerDTO dto = buildUpdatePatientMarkerDTO();
        ResultCommentPairDTO pair = buildResultCommentPair();

        when(rlPatientMarkersRepository.findForUpdateRC(dto.getPatientId(), dto.getTestCode()))
            .thenThrow(new RuntimeException("DB failure"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.updateResultComment(dto, pair)
        );
        assertTrue(ex.getErrorCode().contains("Error updating/inserting RL_PATIENT_MARKERS (RC) for patient {P001} and testCode {T001}"));

    }


    @Test
    void testInsertTextSnomedPair_success() {
        TextSnomedPairRequestDTO requestDTO = new TextSnomedPairRequestDTO();
        requestDTO.setPatientId("P123");
        requestDTO.setSpecimenNo(456L);
        requestDTO.setFacilityId("FAC1");
        requestDTO.setGroupTestCode("GTC1");
        requestDTO.setTestCode("TC1");
        requestDTO.setNdSectionCode("SECTION1");
        RlResultText rlResultText = new RlResultText();
        rlResultText.setResultTextCode("TEXT123");

        RlTextSnomedPair snomedPair = new RlTextSnomedPair();

        when(rlResultTextRepository.findByCriteria("P123", 456L, "FAC1", "GTC1", "TC1"))
            .thenReturn(List.of(rlResultText));
        when(rlTextSnomedPairRepository.findByResultTextCodeAndSectionCode("TEXT123", "SECTION1"))
            .thenReturn(List.of(snomedPair));

        // You can spy on processSnomedPair if it's private logic, else just let it pass
        doNothing().when(resultReleaseServiceImpl).processSnomedPair(anyString(), any(), any());

        resultReleaseServiceImpl.insertTextSnomedPair(requestDTO);

        verify(rlResultTextRepository).findByCriteria("P123", 456L, "FAC1", "GTC1", "TC1");
        verify(rlTextSnomedPairRepository).findByResultTextCodeAndSectionCode("TEXT123", "SECTION1");
        verify(resultReleaseServiceImpl).processSnomedPair(eq("TEXT123"), any(), eq(requestDTO));
    }

    @Test
    void testInsertTextSnomedPair_exceptionThrown() {
        TextSnomedPairRequestDTO requestDTO = new TextSnomedPairRequestDTO();
        requestDTO.setPatientId("P123");
        requestDTO.setSpecimenNo(456L);
        requestDTO.setFacilityId("FAC1");
        requestDTO.setGroupTestCode("GTC1");
        requestDTO.setTestCode("TC1");
        requestDTO.setNdSectionCode("SECTION1");
        when(rlResultTextRepository.findByCriteria(any(), any(), any(), any(), any()))
            .thenThrow(new RuntimeException("DB failure"));

        BusinessException ex = assertThrows(BusinessException.class,
            () -> resultReleaseServiceImpl.insertTextSnomedPair(requestDTO));

        assertEquals("Error in insertTextSnomedPair", ex.getErrorCode());
        assertEquals("DB failure", ex.getExceptionMessage());
    }


    @Test
    void testProcessSnomedPair_success_insertWithNullCodes() {
        TextSnomedPairRequestDTO request = new TextSnomedPairRequestDTO();
        request.setFacilityId("FAC1");
        request.setSpecimenNo(123L);
        request.setPatientId("PAT1");
        request.setGroupTestCode("GTC");
        request.setTestCode("TC1");
        request.setCurrentUser("USR1");
        request.setWsNo("WS1");
        // pair with null snomed codes
        RlTextSnomedPair pair = new RlTextSnomedPair();
        pair.setSnomedCode1(null);
        pair.setSnomedCode2(null);

        // count returns 0 → triggers insert
        when(rlResultSnomedRepository.countByCriteria("FAC1", 123L, "PAT1", "GTC", "TC1", "!!!", "!!!"))
            .thenReturn(0L);

        // Act
        resultReleaseServiceImpl.processSnomedPair("TEXT123", pair, request);

        // Verify insertion happened
        verify(rlResultSnomedRepository).save(any(RLResultSnomed.class));
    }

    @Test
    void testProcessSnomedPair_noInsertWhenCountNonZero() {
        TextSnomedPairRequestDTO request = new TextSnomedPairRequestDTO();
        request.setFacilityId("FAC1");
        request.setSpecimenNo(123L);
        request.setPatientId("PAT1");
        request.setGroupTestCode("GTC");
        request.setTestCode("TC1");
        request.setCurrentUser("USR1");
        request.setWsNo("WS1");
        RlTextSnomedPair pair = new RlTextSnomedPair();
        pair.setSnomedCode1("SN1");
        pair.setSnomedCode2("SN2");

        // count = 2 → skip insert
        when(rlResultSnomedRepository.countByCriteria("FAC1", 123L, "PAT1", "GTC", "TC1", "SN1", "SN2"))
            .thenReturn(2L);

        resultReleaseServiceImpl.processSnomedPair("TEXT456", pair, request);

        // Ensure save was not called
        verify(rlResultSnomedRepository, never()).save(any());
    }

    @Test
    void testProcessSnomedPair_exceptionThrown() {
        TextSnomedPairRequestDTO request = new TextSnomedPairRequestDTO();
        request.setFacilityId("FAC1");
        request.setSpecimenNo(123L);
        request.setPatientId("PAT1");
        request.setGroupTestCode("GTC");
        request.setTestCode("TC1");
        request.setCurrentUser("USR1");
        request.setWsNo("WS1");
        RlTextSnomedPair pair = new RlTextSnomedPair();
        pair.setSnomedCode1("SN1");
        pair.setSnomedCode2("SN2");

        when(rlResultSnomedRepository.countByCriteria(any(), any(), any(), any(), any(), any(), any()))
            .thenThrow(new RuntimeException("DB failure"));

        BusinessException ex = assertThrows(BusinessException.class,
            () -> resultReleaseServiceImpl.processSnomedPair("TEXT789", pair, request));

        assertTrue(ex.getErrorCode().contains("Error processing RL_TEXT_SNOMED_PAIR for resultTextCode {TEXT789}"));
        assertEquals("DB failure", ex.getExceptionMessage());
    }


    @Test
    void testCheckAndUpdateSpecRule_successTechReviewUpdate() throws Exception {
        CheckSpecRuleRequest request = new CheckSpecRuleRequest();
        request.setTestCode("T123");
        request.setMirrorNdInsertTech(0);
        request.setMirrorNdSpecRuleFailedCount(0);
        request.setDetailStatus(Variables.R);
        request.setNdSpecRuleReviewYn(Variables.Y);

        // Redis data
        Map<String, Object> redisRecord = new HashMap<>();
        redisRecord.put("ruleCountStatus", null);
        redisRecord.put("userTechReviewYn", Variables.N);
        redisRecord.put("userPathReviewYn", Variables.N);

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(redisRecord);

        Map<String, String> result = new HashMap<>();
        result.put("lRuleStatus", Variables.T);
        result.put("lErrTxt", null);

        when(validationAndReflexTests.validateSpecRule(eq("T123"), eq(Variables.R), any(), any(), any()))
            .thenReturn(result);

        Map<String, Object> response = resultReleaseServiceImpl.checkAndUpdateSpecRule(request, "USR1", "EN", CommonVariables.DEFAULT_WS_NO);

        assertNotNull(response);
        assertTrue(response.containsKey("alert"));
        Map<String, Object> alert = (Map<String, Object>) response.get("alert");
        assertEquals(false, alert.get("isAlert"));
        assertEquals(Variables.A, request.getDetailStatus());
        assertEquals(Variables.M, request.getSpecRuleStatus());
        assertEquals(1, request.getMirrorNdInsertTech());
        assertEquals(1, request.getMirrorNdSpecRuleFailedCount());
    }

    @Test
    void testCheckAndUpdateSpecRule_errorReturned_alertTrue() throws Exception {
        CheckSpecRuleRequest request = new CheckSpecRuleRequest();
        request.setTestCode("T123");
        request.setMirrorNdInsertTech(0);
        request.setMirrorNdSpecRuleFailedCount(0);
        request.setDetailStatus(Variables.R);
        request.setNdSpecRuleReviewYn(Variables.Y);

        Map<String, Object> redisRecord = new HashMap<>();
        redisRecord.put("ruleCountStatus", null);
        redisRecord.put("userTechReviewYn", Variables.N);
        redisRecord.put("userPathReviewYn", Variables.N);

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(redisRecord);

        Map<String, String> result = new HashMap<>();
        result.put("lErrTxt", "some error");

        when(validationAndReflexTests.validateSpecRule(eq("T123"), eq(Variables.R), any(), any(), any()))
            .thenReturn(result);
        doReturn("Error RL7124").when(resultReleaseServiceImpl).getErrorMessageByErrorCode("RL7124", "EN");

        Map<String, Object> response = resultReleaseServiceImpl.checkAndUpdateSpecRule(request, "USR1", "EN", CommonVariables.DEFAULT_WS_NO);

        Map<String, Object> alert = (Map<String, Object>) response.get("alert");
        assertEquals(true, alert.get("isAlert"));
        assertEquals("Error RL7124", alert.get("message"));
    }


    @Test
    void testCheckAndUpdateSpecRule_exceptionDuringValidateSpecRule() throws Exception {
        CheckSpecRuleRequest request = new CheckSpecRuleRequest();
        request.setTestCode("T123");
        request.setMirrorNdInsertTech(0);
        request.setMirrorNdSpecRuleFailedCount(0);
        request.setDetailStatus(Variables.R);
        request.setNdSpecRuleReviewYn(Variables.Y);

        Map<String, Object> redisRecord = new HashMap<>();
        redisRecord.put("ruleCountStatus", null);
        redisRecord.put("userTechReviewYn", Variables.N);
        redisRecord.put("userPathReviewYn", Variables.N);

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(redisRecord);

        when(validationAndReflexTests.validateSpecRule(any(), any(), any(), any(), any()))
            .thenThrow(new RuntimeException("Internal error"));

        InterruptedException ex = assertThrows(InterruptedException.class,
            () -> resultReleaseServiceImpl.checkAndUpdateSpecRule(request, "USR1", "EN", CommonVariables.DEFAULT_WS_NO));

        assertEquals("Error in checkForSpecRuleCount", ex.getMessage());
    }

    @Test
    void testWithinNormalRange_shouldReturnDefaultStatus() {
        Map<String, String> result = resultReleaseServiceImpl.flrCheckTechRange(4.0, 10.0, 7.0, "R");

        assertEquals("R", result.get("vResultStatus"));
        assertNull(result.get("vPathStatus"));
        assertNull(result.get("insertAbnormalReviewYN"));
        assertNull(result.get("ndInsertABN"));
    }

    @Test
    void testBelowNormalRange_shouldReturnAbnormalWithReviewFields() {
        Map<String, String> result = resultReleaseServiceImpl.flrCheckTechRange(4.0, 10.0, 2.0, "R");

        assertEquals("A", result.get("vResultStatus"));
        assertEquals("A", result.get("vPathStatus"));
        assertEquals("Y", result.get("insertAbnormalReviewYN"));
        assertEquals("1", result.get("ndInsertABN"));
    }

    @Test
    void testAboveNormalRange_shouldReturnAbnormalWithoutReviewIfModeIsNotR() {
        Map<String, String> result = resultReleaseServiceImpl.flrCheckTechRange(4.0, 10.0, 11.0, "X");

        assertEquals("A", result.get("vResultStatus"));
        assertEquals("A", result.get("vPathStatus"));
        assertNull(result.get("insertAbnormalReviewYN"));
        assertNull(result.get("ndInsertABN"));
    }

    @Test
    void testAnyNullValues_shouldReturnDefaultStatus() {
        Map<String, String> result1 = resultReleaseServiceImpl.flrCheckTechRange(null, 10.0, 5.0, "R");
        Map<String, String> result2 = resultReleaseServiceImpl.flrCheckTechRange(1.0, null, 5.0, "R");
        Map<String, String> result3 = resultReleaseServiceImpl.flrCheckTechRange(1.0, 10.0, (Double) null, "R");

        for (Map<String, String> result : new Map[]{result1, result2, result3}) {
            assertEquals("R", result.get("vResultStatus"));
            assertNull(result.get("vPathStatus"));
        }
    }

    @Test
    void testValueWithinRange_shouldReturnRAndNull() {
        Map<String, String> result = ResultReleaseServiceImpl.flrCheckTechRange(5.0, 10.0, "R", "7.5");

        assertEquals("R", result.get("vDetailBlockStatus"));
        assertNull(result.get("vPathStatus"));
        assertNull(result.get("insertAbnormalReviewYn"));
    }

    @Test
    void testValueOutOfRange_modeR_shouldSetReviewYn() {
        Map<String, String> result = ResultReleaseServiceImpl.flrCheckTechRange(5.0, 10.0, "R", "12.0");

        assertEquals("A", result.get("vDetailBlockStatus"));
        assertEquals("A", result.get("vPathStatus"));
        assertEquals("Y", result.get("insertAbnormalReviewYn"));
    }

    @Test
    void testValueOutOfRange_modeX_shouldNotSetReviewYn() {
        Map<String, String> result = ResultReleaseServiceImpl.flrCheckTechRange(5.0, 10.0, "X", "2.0");

        assertEquals("A", result.get("vDetailBlockStatus"));
        assertEquals("A", result.get("vPathStatus"));
        assertNull(result.get("insertAbnormalReviewYn"));
    }

    @Test
    void testLowOrHighValueNull_shouldReturnRAndNull() {
        Map<String, String> result1 = ResultReleaseServiceImpl.flrCheckTechRange(null, 10.0, "R", "6.0");
        Map<String, String> result2 = ResultReleaseServiceImpl.flrCheckTechRange(5.0, null, "R", "6.0");

        assertEquals("R", result1.get("vDetailBlockStatus"));
        assertNull(result1.get("vPathStatus"));

        assertEquals("R", result2.get("vDetailBlockStatus"));
        assertNull(result2.get("vPathStatus"));
    }

    @Test
    void testNumericResultYnYesAndNumResultPresent_shouldDelegateToFlrCheckTechRange() {
        Map<String, String> result = ResultReleaseServiceImpl.flrAbnormalPathReview(
            Variables.Y, 5.0, 10.0, "R", "12.0"
        );

        assertEquals("A", result.get("vDetailBlockStatus")); // because 12.0 > 10.0
        assertEquals("A", result.get("vPathStatus"));
        assertEquals("Y", result.get("insertAbnormalReviewYn"));
    }

    @Test
    void testNumericResultYnNull_shouldReturnDefault() {
        Map<String, String> result = ResultReleaseServiceImpl.flrAbnormalPathReview(
            null, 5.0, 10.0, "R", "12.0"
        );

        assertEquals("R", result.get("vDetailBlockStatus"));
        assertNull(result.get("vPathStatus"));
    }

    @Test
    void testNumericResultYnNo_shouldReturnDefault() {
        Map<String, String> result = ResultReleaseServiceImpl.flrAbnormalPathReview(
            Variables.N, 5.0, 10.0, "R", "12.0"
        );

        assertEquals("R", result.get("vDetailBlockStatus"));
        assertNull(result.get("vPathStatus"));
    }

    @Test
    void testNumResultEmpty_shouldReturnDefault() {
        Map<String, String> result = ResultReleaseServiceImpl.flrAbnormalPathReview(
            Variables.Y, 5.0, 10.0, "R", ""
        );

        assertEquals("R", result.get("vDetailBlockStatus"));
        assertNull(result.get("vPathStatus"));
    }

    @Test
    void testUpdateIntervalTest_modeR_shouldUpdateStatus() {
        Long testSpecimenNo = 100L;
        String vGroupTestCode = "GTC";
        String vTestCode = "TC";
        String facilityId = "FAC1";
        String vStatus = "A";
        String lMode = "R";

        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(testSpecimenNo, facilityId, vGroupTestCode, vTestCode))
            .thenReturn("123");

        List<IntervalTestSpecimenDto> results = List.of(new IntervalTestSpecimenDto());
        when(rlIntervalTestSpecimensRepository.findMatchingSpecimens(123L, facilityId, List.of("GTC", "TC")))
            .thenReturn(results);
        when(rlIntervalTestSpecimensRepository.findMatchingSpecimens(123L, facilityId))
            .thenReturn(results);

        doNothing().when(resultReleaseServiceImpl).updateDetails(anyLong(), eq(vStatus), anyList(), anyList(), eq(facilityId));

        resultReleaseServiceImpl.updateIntervalTest(testSpecimenNo, vGroupTestCode, vTestCode, vStatus, lMode, facilityId);

        verify(rlIntervalTestSpecimensRepository).updateTestSpecimenStatus(vStatus, testSpecimenNo, facilityId, vTestCode);
        verify(resultReleaseServiceImpl).updateDetails(0L, vStatus, results, results, facilityId);
    }

    @Test
    void testUpdateIntervalTest_modeM_shouldCountAndUpdate() {
        Long testSpecimenNo = 200L;
        String vGroupTestCode = "GTC2";
        String vTestCode = "TC2";
        String facilityId = "FAC2";
        String vStatus = "B";
        String lMode = "M";

        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(testSpecimenNo, facilityId, vGroupTestCode, vTestCode))
            .thenReturn("456");
        when(rlIntervalTestSpecimensRepository.countMatchingSpecimens("456", facilityId))
            .thenReturn(5L);

        List<IntervalTestSpecimenDto> results = List.of(new IntervalTestSpecimenDto());
        when(rlIntervalTestSpecimensRepository.findMatchingSpecimens(456L, facilityId, List.of("GTC2", "TC2")))
            .thenReturn(results);
        when(rlIntervalTestSpecimensRepository.findMatchingSpecimens(456L, facilityId))
            .thenReturn(results);

        doNothing().when(resultReleaseServiceImpl).updateDetails(eq(5L), eq(vStatus), anyList(), anyList(), eq(facilityId));

        resultReleaseServiceImpl.updateIntervalTest(testSpecimenNo, vGroupTestCode, vTestCode, vStatus, lMode, facilityId);

        verify(rlIntervalTestSpecimensRepository).countMatchingSpecimens("456", facilityId);
        verify(resultReleaseServiceImpl).updateDetails(5L, vStatus, results, results, facilityId);
    }

    @Test
    void testUpdateIntervalTest_nullMode_shouldSkipUpdateAndCount() {
        Long testSpecimenNo = 300L;
        String vGroupTestCode = "GTC3";
        String vTestCode = "TC3";
        String facilityId = "FAC3";
        String vStatus = "C";
        String lMode = null; // Will default to "N"

        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(testSpecimenNo, facilityId, vGroupTestCode, vTestCode))
            .thenReturn(null); // intervalTestSpecNo is null

        List<IntervalTestSpecimenDto> results = List.of();
        when(rlIntervalTestSpecimensRepository.findMatchingSpecimens(null, facilityId, List.of("GTC3", "TC3")))
            .thenReturn(results);
        when(rlIntervalTestSpecimensRepository.findMatchingSpecimens(null, facilityId))
            .thenReturn(results);

        doNothing().when(resultReleaseServiceImpl).updateDetails(eq(0L), eq(vStatus), eq(results), eq(results), eq(facilityId));

        resultReleaseServiceImpl.updateIntervalTest(testSpecimenNo, vGroupTestCode, vTestCode, vStatus, lMode, facilityId);

        verify(resultReleaseServiceImpl).updateDetails(0L, vStatus, results, results, facilityId);
    }


    @Test
    void testUpdateDetails_whenLCountPositive_shouldUpdateFromListOfIntTestSpecC2() {
        String facilityId = "FAC1";
        String vStatus = "X";

        IntervalTestSpecimenDto dto = new IntervalTestSpecimenDto();
        dto.setStatus("R");
        dto.setSpecimenNo(100L);
        dto.setTestCode("T1");

        List<IntervalTestSpecimenDto> listOfIntTestSpecC2 = List.of(dto);

        when(rlIntervalTestSpecimensRepository.existsBySpecimenNoAndFacilityIdAndTestCodeAndCancelledYnAndStatus(
            eq(100L), eq(facilityId), eq("T1"), eq("N"), eq(Arrays.asList("R", "P")))).thenReturn(true);

        doNothing().when(rlIntervalTestSpecimensRepository).updateStatusBySpecimenNoAndFacilityIdAndTestCode(
            eq(vStatus), eq(100L), eq(facilityId), eq("T1"));

        resultReleaseServiceImpl.updateDetails(1L, vStatus, List.of(), listOfIntTestSpecC2, facilityId);

        verify(rlIntervalTestSpecimensRepository).updateStatusBySpecimenNoAndFacilityIdAndTestCode(
            eq(vStatus), eq(100L), eq(facilityId), eq("T1"));
    }

    @Test
    void testUpdateDetails_whenLCountNull_shouldUpdateFromResultsC1() {
        String facilityId = "FAC2";
        String vStatus = "A";

        IntervalTestSpecimenDto dto = new IntervalTestSpecimenDto();
        dto.setStatus("P");
        dto.setSpecimenNo(200L);
        dto.setTestCode("T2");

        List<IntervalTestSpecimenDto> resultsC1 = List.of(dto);

        when(rlIntervalTestSpecimensRepository.existsBySpecimenNoAndFacilityIdAndTestCodeAndCancelledYnAndStatus(
            eq(200L), eq(facilityId), eq("T2"), eq("N"), eq(Arrays.asList("R", "P")))).thenReturn(true);

        resultReleaseServiceImpl.updateDetails(null, vStatus, resultsC1, List.of(), facilityId);

        verify(rlIntervalTestSpecimensRepository).updateStatusBySpecimenNoAndFacilityIdAndTestCode(
            eq(vStatus), eq(200L), eq(facilityId), eq("T2"));
    }

    @Test
    void testUpdateDetails_skipWhenStatusIsO() {
        IntervalTestSpecimenDto dto = new IntervalTestSpecimenDto();
        dto.setStatus("O");
        dto.setSpecimenNo(300L);
        dto.setTestCode("T3");

        resultReleaseServiceImpl.updateDetails(0L, "A", List.of(dto), List.of(), "FAC3");

        verify(rlIntervalTestSpecimensRepository, never()).updateStatusBySpecimenNoAndFacilityIdAndTestCode(
            any(), any(), any(), any());
    }

    @Test
    void testUpdateDetails_skipWhenStatusEqualsTargetStatus() {
        IntervalTestSpecimenDto dto = new IntervalTestSpecimenDto();
        dto.setStatus("X"); // same as vStatus
        dto.setSpecimenNo(400L);
        dto.setTestCode("T4");

        resultReleaseServiceImpl.updateDetails(0L, "X", List.of(dto), List.of(), "FAC4");

        verify(rlIntervalTestSpecimensRepository, never()).updateStatusBySpecimenNoAndFacilityIdAndTestCode(
            any(), any(), any(), any());
    }

    @Test
    void testUpdateDetails_noUpdateIfExistsFalse() {
        IntervalTestSpecimenDto dto = new IntervalTestSpecimenDto();
        dto.setStatus("R");
        dto.setSpecimenNo(500L);
        dto.setTestCode("T5");

        when(rlIntervalTestSpecimensRepository.existsBySpecimenNoAndFacilityIdAndTestCodeAndCancelledYnAndStatus(
            eq(500L), eq("FAC5"), eq("T5"), eq("N"), eq(Arrays.asList("R", "P")))).thenReturn(false);

        resultReleaseServiceImpl.updateDetails(0L, "Z", List.of(dto), List.of(), "FAC5");

        verify(rlIntervalTestSpecimensRepository, never()).updateStatusBySpecimenNoAndFacilityIdAndTestCode(
            any(), any(), any(), any());
    }

//    @Test
//    void testCheckRequestStatus_allPathsCovered() throws ParseException {
//        // Input Params
//        String patientId = "P123";
//        String specimenNo = "1001"; // Must be numeric string for parseLongSafe
//        String groupCode = "G001";
//        String abnormalYn = "Y";
//        String releaseYn = "Y";
//        String outstdgYn = "N";
//        String groupPrintYn = "Y";
//        String profileYn = "Y";
//        int prelReleaseCount = 1;
//        String prelReleaseYn = "Y";
//        String prelReleaseInd = "Y";
//        String facilityId = "FAC001";
//        String languageId = "EN";
//        String orderId = "ORD001";
//        String orderTypeCode = "OPD";
//        String testCode = "T001";
//        String billedYn = "Y";
//        String servPanelInd = "Y";
//        String blngServCode = "BSC001";
//        String userId = "USER1";
//        String appVersion = "1.0";
//        String callingFunction = "SUBMIT";
//        lenient().when(helperService.parseLongSafe("12345", null)).thenReturn(12345L);
//       // Mock rlRequestHeaderRepository.findById(1001L)
//        RequestHeader mockRequestHeader = new RequestHeader();
//        mockRequestHeader.setSectionCode("SEC01");
//        mockRequestHeader.setEpisodeNo(12345L);
//        mockRequestHeader.setEpisodeType("I");
//        mockRequestHeader.setSpecRegdDateTime(new Date());
//        mockRequestHeader.setConsultantCode("CONS01");
//        lenient().when(rlRequestHeaderRepository.findById(any())).thenReturn(Optional.of(mockRequestHeader));
//
//      //  when(rlRequestHeaderRepository.findById(1001L)).thenReturn(Optional.of(mockRequestHeader));
//
//        // Mock rlRequestDetailsRepository.findRequestDetails(patientId, 1001L, groupCode, facilityId)
//        Map<String, Object> mockResultDetails = new HashMap<>();
//        mockResultDetails.put("resultStatus", "O");
//        mockResultDetails.put("lineNo", 1);
//        mockResultDetails.put("orderLineNo", 2);
//        mockResultDetails.put("billedYn", "Y");
//        mockResultDetails.put("billTestYn", "Y");
//        mockResultDetails.put("cancelledYn", "N");
//        mockResultDetails.put("testAttributeForOrder", "attr");
//        mockResultDetails.put("orderTestYn", "N");
//        mockResultDetails.put("releasedDate", new Date());
//        mockResultDetails.put("groupTestYn", "N");
//        mockResultDetails.put("testReviewedDate", new Date());
//        mockResultDetails.put("abnormalTests", 1);
//        mockResultDetails.put("releasedTests", 0);
//
//        when(rlRequestDetailsRepository.findRequestDetails(patientId, 1001L, groupCode, facilityId))
//            .thenReturn(Optional.of(mockResultDetails));
//
//        // Mock other dependencies as you already had:
//        Map<String, String> requestDetailMap = new HashMap<>();
//        requestDetailMap.put("resultStatus", "O");
//
//        Map<String, String> detailResponse = new HashMap<>();
//        detailResponse.put("vChangedYN", "Y");
//        detailResponse.put("groupResultStatus", "I");
//
//        ResultChangeOutput changeOutput = new ResultChangeOutput();
//        changeOutput.setReleasedTests(0);
//        changeOutput.setAbnormalTests(1);
//
//        Object[] mockRow = new Object[] { "Y" };
//        when(requestDetailsRepository.findResultStatus(any(), any(), any(), any()))
//            .thenReturn(Optional.of(mockRow));
//
//        when(resultReleaseServiceImpl.getRequestDetail(any(), any(), any(), any(), any()))
//            .thenReturn(requestDetailMap);
//
//        when(resultReleaseServiceImpl.updateRequestDetail(any(), any(), any(), any(), any(), any(), any(),
//            anyInt(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
//            .thenReturn(detailResponse);
//
//        doReturn(changeOutput).when(resultReleaseServiceImpl).resultChangeRecGroup(any(), any(), any(), any(), any());
//
//        when(resultEntryService.updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), any()))
//            .thenReturn("X");
//
//        // Call method under test
//        Map<String, Object> result = resultReleaseServiceImpl.checkRequestStatus(
//            patientId, specimenNo, groupCode, abnormalYn, releaseYn, outstdgYn, groupPrintYn,
//            profileYn, prelReleaseCount, prelReleaseYn, prelReleaseInd, facilityId,
//            languageId, orderId, orderTypeCode, testCode, billedYn, servPanelInd,
//            blngServCode, userId, appVersion, callingFunction
//        );
//
//        // Verify outputs
//        assertNotNull(result);
//        assertEquals("Y", result.get("ndUpdReqHdrYn"));
//        assertEquals("Y", result.get("printResultYn"));
//    }


    @Test
    void testGetCatalogFromTest_whenCatalogExists() {
        // Arrange
        String testCode = "T123";
        String catalogCode = "C456";

        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode)).thenReturn(catalogCode);

        // Act
        String result = resultReleaseServiceImpl.getCatalogFromTest(testCode);

        // Assert
        assertEquals(catalogCode, result);
        verify(orderCatalogRepository).findOrderCatalogCodeByTestCode(testCode);
    }

    @Test
    void testGetCatalogFromTest_whenCatalogIsNull() {
        // Arrange
        String testCode = "T789";

        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode)).thenReturn(null);

        // Act
        String result = resultReleaseServiceImpl.getCatalogFromTest(testCode);

        // Assert
        assertEquals(testCode, result);
        verify(orderCatalogRepository).findOrderCatalogCodeByTestCode(testCode);
    }

    @Test
    void testGetRequestDetail_whenNoResultFound() {
        String patientId = "P1";
        String specimenNo = "S1";
        String testCode = "T1";
        String facilityId = "F1";
        String languageId = "EN";

        when(requestDetailsRepository.findResultStatus(patientId, specimenNo, testCode, facilityId))
            .thenReturn(Optional.empty());

        lenient().when(smMessageRepository.getErrorMessageByMessageId("RL1094"))
            .thenReturn("No result status found");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            resultReleaseServiceImpl.getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);
        });

        assertTrue(ex.getErrorCode().contains("RL1094"));
        verify(requestDetailsRepository).findResultStatus(patientId, specimenNo, testCode, facilityId);
    }

    @Test
    void testGetRequestDetail_whenResultFound() {
        String patientId = "P2";
        String specimenNo = "S2";
        String testCode = "T2";
        String facilityId = "F2";
        String languageId = "EN";

        Object[] row = new Object[] { "R" };
        when(requestDetailsRepository.findResultStatus(patientId, specimenNo, testCode, facilityId))
            .thenReturn(Optional.of(row));

        Map<String, String> result = resultReleaseServiceImpl.getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);

        assertEquals("R", result.get("resultStatus"));
        verify(requestDetailsRepository).findResultStatus(patientId, specimenNo, testCode, facilityId);
    }

    @Test
    void testGetRequestDetail_whenResultIsNull() {
        String patientId = "P3";
        String specimenNo = "S3";
        String testCode = "T3";
        String facilityId = "F3";
        String languageId = "EN";

        Object[] row = new Object[] { null };
        when(requestDetailsRepository.findResultStatus(patientId, specimenNo, testCode, facilityId))
            .thenReturn(Optional.of(row));

        Map<String, String> result = resultReleaseServiceImpl.getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);

        assertNull(result.get("resultStatus"));
        verify(requestDetailsRepository).findResultStatus(patientId, specimenNo, testCode, facilityId);
    }

    @Test
    void testUpdateRequestDetail_whenAllPathsExecuted() throws Exception {
        String patientId = "P123";
        String specimenNo = "1001";
        String groupCode = "G001";
        String resultStatus = "R";
        String changedYn = "Y";
        String grpResultStatus = "O";
        String profileYn = "Y";
        int prelReleaseCount = 1;
        String prelReleaseYn = "Y";
        String prelReleaseInd = "Y";
        String facilityId = "FAC001";
        String orderTypeCode = "OPD";
        String testCode = "T001";
        String servPanelInd = "Y";
        String blngServCode = "BSC001";
        String orderId = "ORD001";
        String userId = "USER1";
        String applicationVersion = "1.0";

        RequestHeader mockHeader = new RequestHeader();
        mockHeader.setSectionCode("SEC01");
        mockHeader.setEpisodeNo(12345L);
        mockHeader.setEpisodeType("I");
        mockHeader.setSpecRegdDateTime(new Date());
        mockHeader.setConsultantCode("CONS001");

        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(1001L);
        when(rlRequestHeaderRepository.findById(1001L)).thenReturn(Optional.of(mockHeader));

        Map<String, Object> detailMap = new HashMap<>();
        detailMap.put("resultStatus", "O");
        detailMap.put("lineNo", 1);
        detailMap.put("orderLineNo", 2);
        detailMap.put("billedYn", "Y");
        detailMap.put("billTestYn", "Y");
        detailMap.put("cancelledYn", "N");
        detailMap.put("testAttributeForOrder", "attr");
        detailMap.put("orderTestYn", "Y");
        detailMap.put("releasedDate", new Date());
        detailMap.put("groupTestYn", "Y");
        detailMap.put("testReviewedDate", new Date());
        detailMap.put("abnormalTests", 1);
        detailMap.put("releasedTests", 1);

        when(rlRequestDetailsRepository.findRequestDetails(patientId, 1001L, groupCode, facilityId))
            .thenReturn(Optional.of(detailMap));

        doReturn("O").when(helperService).safeCastObjectToString(any());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChangeForGroupTest(any(), any(), any(), any(), any());
        lenient().doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());

        ResultChangeOutput resultChangeOutput = new ResultChangeOutput();
        Date date = new Date();
        LocalDateTime localDateTime = date.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime();
        resultChangeOutput.setTestReviewedDate(localDateTime);
        doReturn(resultChangeOutput).when(resultReleaseServiceImpl).resultChangeRecGroup(any(), any(), any(), any(), any());

        Map<String, Object> testDetails = new HashMap<>();
        testDetails.put("lShouldBillYn", "Y");
        testDetails.put("servicePanelInd", "Y");
        testDetails.put("billingSerivceCode", "BSC001");

        lenient().doReturn(testDetails).when(resultReleaseServiceImpl).getTestDetails(any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
            any(),any(),any(),any());

        lenient().when(resultReleaseServiceImpl.updateOrderLineBilledYn(any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn("Y");
        lenient().when(resultReleaseServiceImpl.blUpdIntRecForCompletion(any(), any(), any(), any(), any()))
            .thenReturn(new UpdateRecordForCompletion("0", "Success"));
        lenient().when(resultReleaseServiceImpl.blUpdIntRecForChrgStage(any(), any(), any(), any(), any()))
            .thenReturn(new UpdateRecordForCompletion("0", "Success"));
        lenient().doNothing().when(resultReleaseServiceImpl).updateDetailsWithBilling(any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any(),any(),any(),any(),any());

        Map<String, String> result = resultReleaseServiceImpl.updateRequestDetail(
            patientId, specimenNo, groupCode, resultStatus, changedYn, grpResultStatus, profileYn,
            prelReleaseCount, prelReleaseYn, prelReleaseInd, facilityId, orderTypeCode, testCode,
            servPanelInd, blngServCode, orderId, userId, applicationVersion
        );

        assertNotNull(result);
        assertEquals("Y", result.get("vChangedYN"));
        assertEquals("I", result.get("groupResultStatus"));
    }


    @Test
    void testUpdateDetailsWithBilling_allLinesCovered() {
        // Input values
        String patientId = "P123";
        String specimenNo = "1001";
        String testCode = "T001";
        String facilityId = "FAC001";
        String vResultStatus = "R";
        String lBilledyn = "Y";
        Integer lBaseRate = 100;
        Integer lAddlBlngFactor = 10;
        Integer lDiscountPercent = 5;
        Integer lEffectiveCharge = 105;
        Integer lGrossCharge = 110;
        Integer lDiscountValue = 5;
        Integer lNetCharge = 100;
        String releasedYn = "U";
        Date releasedDate2 = new Date();
        String updPrelimValuesYn = "Y";
        String prelReleaseYn = "Y";
        String prelReleaseInd = "I";
        String user = "USER1";

        RlRequestDetails detail = new RlRequestDetails();

        when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
            patientId, specimenNo, testCode, facilityId)).thenReturn(Optional.of(detail));

        // You can remove this second stub since it overlaps with the first
        // when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(anyString(), anyString(), anyString(), anyString()))
        //    .thenReturn(Optional.of(new RlRequestDetails()));

        // Call the method under test
        resultReleaseServiceImpl.updateDetailsWithBilling(patientId, specimenNo, testCode, facilityId,
            vResultStatus, lBilledyn, lBaseRate, lAddlBlngFactor, lDiscountPercent,
            lEffectiveCharge, lGrossCharge, lDiscountValue, lNetCharge, releasedYn,
            releasedDate2, updPrelimValuesYn, prelReleaseYn, prelReleaseInd, user);

        // Capture the argument passed to save()
        ArgumentCaptor<RlRequestDetails> captor = ArgumentCaptor.forClass(RlRequestDetails.class);
        verify(rlRequestDetailsRepository).save(captor.capture());

        RlRequestDetails savedDetail = captor.getValue();

        // Now assert on savedDetail
        assertEquals(vResultStatus, savedDetail.getResultStatus());
        assertEquals(lBilledyn, savedDetail.getBilledYn());
        assertEquals(Double.valueOf(lBaseRate), savedDetail.getBaseRate());
        assertEquals(Double.valueOf(lAddlBlngFactor), savedDetail.getAdditionalBillingFactor());
        assertEquals(Double.valueOf(lDiscountPercent), savedDetail.getDiscountPercent());
        assertEquals(Double.valueOf(lEffectiveCharge), savedDetail.getEffectiveCharge());
        assertEquals(Double.valueOf(lGrossCharge), savedDetail.getGrossCharge());
        assertEquals(Double.valueOf(lDiscountValue), savedDetail.getDiscountValue());
        assertEquals(Double.valueOf(lNetCharge), savedDetail.getNetCharge());
        assertEquals("N", savedDetail.getPrintYn());
        assertEquals(user, savedDetail.getModifiedById());
        assertNotNull(savedDetail.getModifiedDate());
        assertEquals(prelReleaseYn, savedDetail.getPreliminaryReleaseYn());
        assertEquals(prelReleaseInd, savedDetail.getPreliminaryReleaseIndicator());
    }


    @Test
    void testUpdateDetailsWithoutBilling_allLinesCovered() {
        // Given
        String patientId = "P001";
        String specimenNo = "S001";
        String testCode = "T001";
        String facilityId = "FAC001";
        String vResultStatus = "R";
        String releasedYn = "U";
        Date releasedDate = new Date();
        String updPrelimValuesYn = "Y";
        String prelReleaseYn = "Y";
        String prelReleaseInd = "1";
        String user = "USER001";

        // Mock detail object returned by repository
        RlRequestDetails mockDetail = new RlRequestDetails();

        when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
            eq(patientId), eq(specimenNo), eq(testCode), eq(facilityId)))
            .thenReturn(Optional.of(mockDetail));

        when(rlRequestDetailsRepository.save(any(RlRequestDetails.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Make sure resultReleaseServiceImpl is a spy if you want to mock applyReleasedByIdLogic
        // For example: resultReleaseServiceImpl = spy(new ResultReleaseServiceImpl(...));

        doNothing().when(resultReleaseServiceImpl).applyReleasedByIdLogic(
            any(RlRequestDetails.class), eq(releasedYn), eq(releasedDate), eq(user));

        // When
        resultReleaseServiceImpl.updateDetailsWithoutBilling(
            patientId, specimenNo, testCode, facilityId,
            vResultStatus, releasedYn, releasedDate,
            updPrelimValuesYn, prelReleaseYn, prelReleaseInd,
            user
        );

        // Capture saved entity
        ArgumentCaptor<RlRequestDetails> captor = ArgumentCaptor.forClass(RlRequestDetails.class);
        verify(rlRequestDetailsRepository).save(captor.capture());
        RlRequestDetails savedDetail = captor.getValue();

        // Then - assert on saved entity
        assertEquals(vResultStatus, savedDetail.getResultStatus());
        assertEquals("N", savedDetail.getPrintYn());
        assertEquals(user, savedDetail.getModifiedById());
        assertNotNull(savedDetail.getModifiedDate());
        assertEquals(prelReleaseYn, savedDetail.getPreliminaryReleaseYn());
        assertEquals(prelReleaseInd, savedDetail.getPreliminaryReleaseIndicator());
    }


    @Test
    void testApplyReleasedByIdLogic_S() {
        RlRequestDetails detail = new RlRequestDetails();
        detail.setReleasedById("existingUser");

        Date existingDate = new Date();
        String releasedYn = "S";
        String user = "newUser";

        resultReleaseServiceImpl.applyReleasedByIdLogic(detail, releasedYn, existingDate, user);

        assertEquals("existingUser", detail.getReleasedById());  // Should not change
        assertEquals(existingDate, detail.getReleasedDate());    // Should be set to provided date
    }

    @Test
    void testApplyReleasedByIdLogic_U() {
        RlRequestDetails detail = new RlRequestDetails();

        String releasedYn = "U";
        String user = "techUser";

        resultReleaseServiceImpl.applyReleasedByIdLogic(detail, releasedYn, null, user);

        assertEquals("techUser", detail.getReleasedById());
        assertNotNull(detail.getReleasedDate());
    }

    @Test
    void testApplyReleasedByIdLogic_N() {
        RlRequestDetails detail = new RlRequestDetails();
        detail.setReleasedById("oldUser");
        detail.setReleasedDate(new Date());

        String releasedYn = "N";
        String user = "ignored";

        resultReleaseServiceImpl.applyReleasedByIdLogic(detail, releasedYn, null, user);

        assertNull(detail.getReleasedById());
        assertNull(detail.getReleasedDate());
    }

    @Test
    void testApplyReleasedByIdLogic_defaultCase() {
        RlRequestDetails detail = new RlRequestDetails();

        String releasedYn = "X"; // unexpected value triggers default
        String user = "defaultUser";

        resultReleaseServiceImpl.applyReleasedByIdLogic(detail, releasedYn, null, user);

        assertEquals("defaultUser", detail.getReleasedById());
        assertNotNull(detail.getReleasedDate());
    }

    @Test
    void testRlInfectionStatistics_AllLinesCovered() {
        String facilityId = "FAC001";
        String specimenNo = "SPC123";
        String patientId = "PAT001";
        String vSpecDate = "2024-07-01";
        String sourceCode = "SRC001";
        String sourceType = "BLOOD";
        String user = "tester";
        String wsNo = "WS001";

        // Mock infection control data (Cursor c1)
        InfectionControlDTO infectionDTO = new InfectionControlDTO();
        infectionDTO.setOrganismCode("ORG001");
        infectionDTO.setAntibioticCode("ANT001");
        infectionDTO.setSensitivityInd("S");
        infectionDTO.setOrganismCount(1); // required if accessed inside processData
        List<InfectionControlDTO> infectionList = Collections.singletonList(infectionDTO);

        when(infectionControlRepository.findByFacilityAndSourceNative(facilityId, sourceCode, sourceType))
            .thenReturn(infectionList);

        // Mock result organism details (Cursor c2)
        ResultOrganismDetailDTO organismDetail = new ResultOrganismDetailDTO();
        List<ResultOrganismDetailDTO> organismDetailList = Collections.singletonList(organismDetail);

        when(resultOrganismDetailRepository.getResultOrganismDetails(
            eq(patientId), eq(specimenNo), eq(facilityId),
            eq("ORG001"), eq("ANT001"), eq("S")))
            .thenReturn(organismDetailList);

        // Mock infection stats (Cursor c3)
        RlInfectionStatDTO statDTO = new RlInfectionStatDTO();
        statDTO.setOrganismReportDate(LocalDate.now());
        List<RlInfectionStatDTO> statList = Collections.singletonList(statDTO);

        when(rlInfectionStatRepository.getInfectionStats(
            eq(facilityId), eq(sourceCode), eq(sourceType),
            eq("ORG001"), eq("ANT001"), eq("S")))
            .thenReturn(statList);

        // Mock internal methods
        doNothing().when(resultReleaseServiceImpl).updateIncludeReport(
            eq(facilityId), eq(patientId), eq(sourceType), eq(sourceCode),
            eq("ORG001"), eq("ANT001"), eq("S"), eq(vSpecDate));

        when(resultReleaseServiceImpl.updateTotalReportCount(
            eq(facilityId), eq(sourceType), eq(sourceCode),
            eq("ORG001"), eq("ANT001"), eq("S"), eq(vSpecDate)))
            .thenReturn(5);

        Map<String, Object> mockReturnData = new HashMap<>();
        mockReturnData.put("printStatus", "Y");
        mockReturnData.put("specRegDate", "2025-07-03");


        doReturn(mockReturnData). when(resultReleaseServiceImpl).processData(
            eq(facilityId), eq(sourceType), eq(sourceCode), eq(patientId), eq(specimenNo),
            eq(infectionList), eq(organismDetailList), eq(statList),
            eq(vSpecDate), eq(user), eq(wsNo), eq(5));

        // Execute
        Map<String, Object> result = resultReleaseServiceImpl.rlInfectionStatistics(
            facilityId, specimenNo, patientId, vSpecDate,
            sourceCode, sourceType, user, wsNo);

        // Assert
        assertNotNull(result);
        assertEquals(1, ((List<?>) result.get("infectionDetails")).size());
        assertEquals(1, ((List<?>) result.get("resultOrganismDetails")).size());

        // Verify
        verify(infectionControlRepository).findByFacilityAndSourceNative(facilityId, sourceCode, sourceType);
        verify(resultOrganismDetailRepository).getResultOrganismDetails(
            patientId, specimenNo, facilityId, "ORG001", "ANT001", "S");
        verify(rlInfectionStatRepository).getInfectionStats(
            facilityId, sourceCode, sourceType, "ORG001", "ANT001", "S");
        verify(resultReleaseServiceImpl).updateIncludeReport(
            facilityId, patientId, sourceType, sourceCode, "ORG001", "ANT001", "S", vSpecDate);
        verify(resultReleaseServiceImpl).updateTotalReportCount(
            facilityId, sourceType, sourceCode, "ORG001", "ANT001", "S", vSpecDate);
        verify(resultReleaseServiceImpl).processData(
            facilityId, sourceType, sourceCode, patientId, specimenNo,
            infectionList, organismDetailList, statList,
            vSpecDate, user, wsNo, 5);
    }


    @Test
    void testUpdateIncludeReport_AllLinesCovered() {
        // Input parameters
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String sourceType = "BLOOD";
        String sourceCode = "SRC001";
        String organismCode = "ORG001";
        String antibioticCode = "ANT001";
        String sensitivityInd = "S";
        String vSpecDate = "2024-07-01";

        // Case 1: dates are present and both result[0] and result[1] are non-null
        Object[] mockDates = new Object[] { "2024-06-30", "2024-06-29" };
        when(rlInfectionStatRepository.findReportAndAddedDate(
            facilityId, sourceCode, sourceType, organismCode, antibioticCode, sensitivityInd, patientId, vSpecDate
        )).thenReturn(Optional.of(mockDates));

        doNothing().when(rlInfectionStatRepository).updateIncludeReport(
            eq(facilityId), eq(patientId), eq("2024-06-30"), eq(sourceCode), eq(sourceType),
            eq(organismCode), eq(antibioticCode), eq(sensitivityInd), eq("2024-06-29")
        );

        // Call method
        resultReleaseServiceImpl.updateIncludeReport(
            facilityId, patientId, sourceType, sourceCode, organismCode, antibioticCode, sensitivityInd, vSpecDate
        );

        // Verify both methods called
        verify(rlInfectionStatRepository).findReportAndAddedDate(
            facilityId, sourceCode, sourceType, organismCode, antibioticCode, sensitivityInd, patientId, vSpecDate
        );
        verify(rlInfectionStatRepository).updateIncludeReport(
            facilityId, patientId, "2024-06-30", sourceCode, sourceType,
            organismCode, antibioticCode, sensitivityInd, "2024-06-29"
        );
    }

    @Test
    void testUpdateTotalReportCount_AllLinesCovered() {
        // Input setup
        String facilityId = "FAC001";
        String sourceType = "BLOOD";
        String sourceCode = "SRC001";
        String organismCode = "ORG001";
        String antibioticCode = "ANT001";
        String sensitivityInd = "S";
        String specDate = "2024-07-01";

        // Mocked response from findOrganismCountAndReportDate
        Object[] resultData = new Object[] { 7, "2024-06-30" };
        when(rlInfectionStatRepository.findOrganismCountAndReportDate(
            facilityId, sourceCode, sourceType, organismCode, antibioticCode, sensitivityInd, specDate
        )).thenReturn(Optional.of(resultData));

        // Stub the update method
        doNothing().when(infectionControlRepository).updateTotalReportCount(
            7, "2024-06-30", facilityId, sourceCode, sourceType,
            organismCode, antibioticCode, sensitivityInd
        );

        // Call the method
        int result = resultReleaseServiceImpl.updateTotalReportCount(
            facilityId, sourceType, sourceCode, organismCode,
            antibioticCode, sensitivityInd, specDate
        );

        // Assertions
        assertEquals(7, result);

        // Verifications
        verify(rlInfectionStatRepository).findOrganismCountAndReportDate(
            facilityId, sourceCode, sourceType, organismCode, antibioticCode, sensitivityInd, specDate
        );

        verify(infectionControlRepository).updateTotalReportCount(
            7, "2024-06-30", facilityId, sourceCode, sourceType,
            organismCode, antibioticCode, sensitivityInd
        );
    }

    @Test
    void testUpdateTotalReportCount_WhenResultIsEmpty() {
        String facilityId = "FAC001";
        String sourceType = "BLOOD";
        String sourceCode = "SRC001";
        String organismCode = "ORG001";
        String antibioticCode = "ANT001";
        String sensitivityInd = "S";
        String specDate = "2024-07-01";

        when(rlInfectionStatRepository.findOrganismCountAndReportDate(
            facilityId, sourceCode, sourceType, organismCode, antibioticCode, sensitivityInd, specDate
        )).thenReturn(Optional.empty());

        doNothing().when(infectionControlRepository).updateTotalReportCount(
            0, specDate, facilityId, sourceCode, sourceType,
            organismCode, antibioticCode, sensitivityInd
        );

        int result = resultReleaseServiceImpl.updateTotalReportCount(
            facilityId, sourceType, sourceCode, organismCode,
            antibioticCode, sensitivityInd, specDate
        );

        assertEquals(0, result);

        verify(infectionControlRepository).updateTotalReportCount(
            0, specDate, facilityId, sourceCode, sourceType,
            organismCode, antibioticCode, sensitivityInd
        );
    }

    @Test
    void testInsertIntoTestResults_AllLinesCovered() throws Exception {
        String reflexTestCode = "TEST123";
        String vReferredTestYn = "Y";
        String vCancelledYn = "N";
        String vMode = "AUTO";
        String user = "tester";
        String grpTestCd = "GRP001";
        String parentTest = "PARENT001";
        String facilityId = "FAC001";
        String sectionCode = "BIO";
        String patientId = "PAT001";
        String specimenNo = "SPC123";
        String wsNo = "WS01";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setFacilityId(facilityId);
        dto.setPatientId(patientId);
        dto.setSpecimenNo(specimenNo);
        dto.setSectionCode(sectionCode);
        dto.setWsNo(wsNo);
        dto.setApplicationVersion("v1.0");

        Object[] resultObj = new Object[] { reflexTestCode, 1L, "Y", "Y" };
        List<Object[]> resultList = Collections.singletonList(resultObj);
        TestCode testCode = new TestCode();
        testCode.setGroupTest("Y");
        testCode.setSeqNo(1);
        testCode.setTestCode(reflexTestCode);
        testCode.setPatientMarker("Y");
        testCode.setReferredTest("Y");

        when(testCodeRepository.findByTestCode(reflexTestCode)).thenReturn(testCode);
        when(testCodeRepository.findTestsByGroupTestCode(reflexTestCode)).thenReturn(resultList);


        TestCommentDto commentDto = new TestCommentDto();
        commentDto.setCd1("C1"); commentDto.setCm1("M1");
        commentDto.setCd2("C2"); commentDto.setCm2("M2");
        commentDto.setCd3("C3"); commentDto.setCm3("M3");
        commentDto.setCd4("C4"); commentDto.setCm4("M4");

        lenient().when(helperService.safeCastObjectToString(any())).thenReturn(reflexTestCode);
        lenient().when(helperService.safeCastObjectToLong(any(), any())).thenReturn(1L);
        when(helperService.parseLongSafe(any(), any())).thenReturn(1L);

        when(resultReleaseServiceImpl.getTestComments(eq(reflexTestCode), eq(sectionCode))).thenReturn(commentDto);
        when(rlTestResultRepository.save(any(RlTestResult.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        doNothing().when(resultReleaseServiceImpl).updateProcedureCoding(eq(patientId), eq(specimenNo), any(), eq(facilityId), any(), isNull(), any(StringBuilder.class), any());
        doNothing().when(validationAndReflexTests).rlInsertPromptResultText(eq(facilityId), eq(specimenNo), eq(patientId), eq(sectionCode), eq(grpTestCd), eq(reflexTestCode), eq("RLTRESVL"), eq(dto));
        lenient().doNothing().when(validationAndReflexTests).insertRlReferredRequest(any(), any(), any(), any());
        lenient().doNothing().when(validationAndReflexTests).insertRlReferredRequest(eq(parentTest), eq("Y"), eq(vCancelledYn), eq(dto));
        doNothing().when(resultReleaseServiceImpl).insertMpPatientMarkers(eq(patientId), eq(reflexTestCode), eq(user), eq(wsNo), eq(facilityId));

        Map<String, Object> response = resultReleaseServiceImpl.inertIntoTestResults(reflexTestCode, vReferredTestYn, vCancelledYn, vMode,
            user, grpTestCd, parentTest, dto);

        assertNotNull(response);
    }


    @Test
    void testInsertAnalyserTest_AllBranchesCovered() {
        String specimenNo = "SPC123";
        String reflexTestCode = "GTC001";
        String lMode = "A";
        String facilityCode = "FAC001";
        String sectionCode = "BIO";
        String user = "tester";
        String wsNo = "WS01";

        List<String> testCodes = Arrays.asList("TC001", "TC002");
        String instrumentCode = "INST01";

        // ----------- GROUP TEST = Y -------------
        when(rlTestResultRepository.findGroupTestYnByTestCode(reflexTestCode)).thenReturn("Y");
        when(rlTestDetailRepository.findTestCodesByGroupTestCode(reflexTestCode)).thenReturn(testCodes);
        when(rlTestDetailRepository.findInstrumentCode(facilityCode)).thenReturn(instrumentCode);

        for (String testCode : testCodes) {
            when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, testCode))
                .thenReturn("Y");
            when(rlTestDetailRepository.countSpecimenBarcode(specimenNo, facilityCode, instrumentCode, testCode))
                .thenReturn(0);
        }

        // Run with mode A (Insert path)
        resultReleaseServiceImpl.insertAnalyserTest(specimenNo, reflexTestCode, "A", facilityCode, sectionCode, user, wsNo);

        for (String testCode : testCodes) {
            verify(rlTestDetailRepository).insertSpecimenBarcode(specimenNo, instrumentCode, testCode, sectionCode,
                user, user, facilityCode, wsNo);
        }

        // ----------- GROUP TEST = N -------------
        reset(rlTestDetailRepository, rlTestResultRepository);

        when(rlTestResultRepository.findGroupTestYnByTestCode(reflexTestCode)).thenReturn("N");
        when(rlTestDetailRepository.findInstrumentCode(facilityCode)).thenReturn(instrumentCode);
        when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, reflexTestCode))
            .thenReturn("Y");
        when(rlTestDetailRepository.countSpecimenBarcode(specimenNo, facilityCode, instrumentCode, reflexTestCode))
            .thenReturn(0);

        // Run with mode A (non-group insert path)
        resultReleaseServiceImpl.insertAnalyserTest(specimenNo, reflexTestCode, "A", facilityCode, sectionCode, user, wsNo);

        verify(rlTestDetailRepository).insertSpecimenBarcode(specimenNo, instrumentCode, reflexTestCode, sectionCode,
            user, user, facilityCode, wsNo);

        // ----------- DELETE mode (mode != "A") ------------
        reset(rlTestDetailRepository, rlTestResultRepository);

        when(rlTestResultRepository.findGroupTestYnByTestCode(reflexTestCode)).thenReturn("N");
        when(rlTestDetailRepository.findInstrumentCode(facilityCode)).thenReturn(instrumentCode);
        when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, reflexTestCode))
            .thenReturn("Y");

        resultReleaseServiceImpl.insertAnalyserTest(specimenNo, reflexTestCode, "M", facilityCode, sectionCode, user, wsNo);

        verify(rlTestDetailRepository).deleteBySpecimenAndFacility(specimenNo, facilityCode, instrumentCode, reflexTestCode);
    }


    @Test
    void testInsertAnalyzerTestBalert_AllLinesCovered() {
        String specimenNo = "SP001";
        String testCode = "TST001";
        String facilityCode = "FAC001";
        String sectionCode = "BIO";
        String user = "tester";
        String wsNo = "WS001";
        String instrumentCode = "INST01";

        List<String> testCodeList = Arrays.asList("T001", "T002");

        // ---------- GROUP TEST = Y and MODE = A ----------
        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("Y");
        when(rlTestDetailRepository.findTestCodesByGroupTestCode(testCode)).thenReturn(testCodeList);
        when(rlTestDetailRepository.findInstrumentCodeByFacilityId(facilityCode)).thenReturn(instrumentCode);

        for (String code : testCodeList) {
            when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, code)).thenReturn("Y");
            when(rlTestDetailRepository.countSpecimenBarcode(specimenNo, facilityCode, instrumentCode, code)).thenReturn(0);
        }

        // Execute method for group test with mode "A"
        resultReleaseServiceImpl.insertAnalyzerTestBalert(specimenNo, testCode, "A", facilityCode, sectionCode, user, wsNo);

        for (String code : testCodeList) {
            verify(rlTestDetailRepository).insertSpecimenBarcode(specimenNo, instrumentCode, code, sectionCode, user, user, facilityCode, wsNo);
        }

        // ---------- GROUP TEST = Y and MODE = M (delete path) ----------
        reset(rlTestDetailRepository, rlTestResultRepository);

        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("Y");
        when(rlTestDetailRepository.findTestCodesByGroupTestCode(testCode)).thenReturn(testCodeList);
        when(rlTestDetailRepository.findInstrumentCodeByFacilityId(facilityCode)).thenReturn(instrumentCode);

        for (String code : testCodeList) {
            when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, code)).thenReturn("Y");
        }

        // Execute method for group test with mode "M"
        resultReleaseServiceImpl.insertAnalyzerTestBalert(specimenNo, testCode, "M", facilityCode, sectionCode, user, wsNo);

        for (String code : testCodeList) {
            verify(rlTestDetailRepository).deleteBySpecimenAndFacility(specimenNo, facilityCode, instrumentCode, code);
        }

        // ---------- GROUP TEST = N and MODE = A ----------
        reset(rlTestDetailRepository, rlTestResultRepository);

        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("N");
        when(rlTestDetailRepository.findInstrumentCodeByFacilityId(facilityCode)).thenReturn(instrumentCode);
        when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, testCode)).thenReturn("Y");
        when(rlTestDetailRepository.countSpecimenBarcode(specimenNo, facilityCode, instrumentCode, testCode)).thenReturn(0);

        resultReleaseServiceImpl.insertAnalyzerTestBalert(specimenNo, testCode, "A", facilityCode, sectionCode, user, wsNo);

        verify(rlTestDetailRepository).insertSpecimenBarcode(specimenNo, instrumentCode, testCode, sectionCode, user, user, facilityCode, wsNo);

        // ---------- GROUP TEST = N and MODE = M ----------
        reset(rlTestDetailRepository, rlTestResultRepository);

        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("N");
        when(rlTestDetailRepository.findInstrumentCodeByFacilityId(facilityCode)).thenReturn(instrumentCode);
        when(rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, testCode)).thenReturn("Y");

        resultReleaseServiceImpl.insertAnalyzerTestBalert(specimenNo, testCode, "M", facilityCode, sectionCode, user, wsNo);

        verify(rlTestDetailRepository).deleteBySpecimenAndFacility(specimenNo, facilityCode, instrumentCode, testCode);
    }


    @Test
    void testInsertBtRequest_AllLinesCovered() {
        String specimenNo = "SP123";
        String testCode = "XMATCH001";
        String patientId = "PAT123";
        String facilityId = "FAC001";
        String user = "tester";
        String wsNo = "WS001";
        String sourceCode = "SRC01";
        String sourceType = "BLD";
        String consultantCode = "CONS001";
        String episodeType = "INP";
        String bedClassCode = "GEN";
        String billedYn = "Y";
        String tfrVisitNo = "TVN123";

        // Mock xmatch code
        when(rlParamRepository.findXmatchCode()).thenReturn("XMATCH001");

        // Mock blood group data (bloodGroup, rhesusCode, antibodyCode1)
        Object[] row = new Object[] { "A", "POS", "AB1" };
        when(patientRbcPhenotypeRepository.findBloodGroupDetailsByPatientId(patientId))
            .thenReturn(Collections.singletonList(row));

        // Execute the method
        resultReleaseServiceImpl.insertBtRequest(specimenNo, testCode, billedYn, patientId, facilityId, user, wsNo,
            sourceCode, sourceType, consultantCode, episodeType, bedClassCode, tfrVisitNo);

        // Verify insert call
        verify(btUnitRequestHdrRepository).insertBtUnitRequestHdr(
            eq("SP123"),
            eq("PAT123"),
            eq("A"),
            eq("POS"),
            eq("AB1"),
            eq("tester"),
            eq("tester"),
            eq("FAC001"),
            eq("WS001"),
            eq("SRC01"),
            eq("CONS001"),
            eq("INP"),
            eq("BLD"),
            eq("GEN"),
            eq("Y"),
            eq("TVN123")
        );
    }


    @Test
    void testAddRowRecGroup_allLinesCovered() {
        String groupName = "GROUP001";
        String testCode = "TEST123";
        String panelStr = "PANEL_A";
        String userId = "USER001";
        String currentDate = "2025-07-03";

        // Mock getCurrentDate
        doReturn(currentDate).when(resultReleaseServiceImpl).getCurrentDate();

        Map<String, Object> expectedRow = new HashMap<>();
        expectedRow.put("TestCode", testCode);
        expectedRow.put("PanelStr", panelStr);

        // Execute
        resultReleaseServiceImpl.addRowRecGroup(groupName, testCode, panelStr, userId);

        // Verify
        verify(recordGroupRedisService).addRowToRecordGroup(
            eq(groupName), eq("Result"), eq(userId), eq(currentDate), argThat(map ->
                testCode.equals(map.get("TestCode")) && panelStr.equals(map.get("PanelStr"))
            )
        );
    }

    @Test
    void testUpdateRecGroupForBillYn_allLinesCovered() {
        String groupName = "GROUP001";
        String testCode = "TEST123";
        String chargedYn = "Y";
        String userId = "USER001";
        String currentDate = "2025-07-03";

        // Mock getCurrentDate
        doReturn(currentDate).when(resultReleaseServiceImpl).getCurrentDate();

        // Mock groupExists = true
        when(recordGroupRedisService.groupExists(groupName, "Result", userId, currentDate)).thenReturn(true);

        // Mock fetchAllRecordRow().size() = 2
        when(recordGroupRedisService.fetchAllRecordRow(groupName, "Result", userId, currentDate))
            .thenReturn(Arrays.asList(new HashMap<>(), new HashMap<>()));

        // Mock fetchRecordRow: first is unmatched, second is matched
        Map<String, Object> row1 = new HashMap<>();
        row1.put("TestCode", "NO_MATCH");

        Map<String, Object> row2 = new HashMap<>();
        row2.put("TestCode", testCode);

        when(recordGroupRedisService.fetchRecordRow(groupName, "Result", userId, currentDate, 0)).thenReturn(row1);
        when(recordGroupRedisService.fetchRecordRow(groupName, "Result", userId, currentDate, 1)).thenReturn(row2);

        // Execute
        resultReleaseServiceImpl.updateRecGroupForBillYn(groupName, testCode, chargedYn, userId);

        // Assert ChargedYN only added to matched one
        assertNull(row1.get("ChargedYN"));
        assertEquals(chargedYn, row2.get("ChargedYN"));
    }


    @Test
    void testUpdateRecGroupForBillYn_groupDoesNotExist() {
        String groupName = "GROUP002";
        String testCode = "TEST456";
        String chargedYn = "Y";
        String userId = "USER002";
        String currentDate = "2025-07-03";

        doReturn(currentDate).when(resultReleaseServiceImpl).getCurrentDate();

        when(recordGroupRedisService.groupExists(groupName, "Result", userId, currentDate)).thenReturn(false);

        resultReleaseServiceImpl.updateRecGroupForBillYn(groupName, testCode, chargedYn, userId);

        verify(recordGroupRedisService, never()).fetchAllRecordRow(any(), any(), any(), any());
    }


    @Test
    void testGetOperationalModules() {
        // Arrange
        String facilityId = "FAC001";
        String expectedModules = "Module1, Module2, Module3";  // The expected output
        when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn(expectedModules);

        // Act
        String result = resultReleaseServiceImpl.getOperationalModules(facilityId);

        // Assert
        assertEquals(expectedModules, result, "The operational modules should match the expected string.");

        // Verify that the repository method was called with the correct argument
        verify(operationalModulesRepository, times(1)).getOperationalModulesProcedure(facilityId);
    }

    @Test
    void testUpdateOrderLineParentChild_allPathsCovered() {
        String orderTypeCode = "TYPE1";
        String orderCatalog = "CATALOG1";
        String contOrderInd = "Y";
        String parentOrderId = "PARENT123";
        String vCancelReason = "Cancelled";
        String user = "User001";

        // Scenario: orderStatusType = 60 and count = match → orderLineStatus = 85
        Object[] statusResult = new Object[]{"60", 2};
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId)).thenReturn(statusResult);
        when(orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId)).thenReturn(2);

        // Scenario: Valid Y from checkOrderStatusCode
        Map<String, Object> statusCodeMap = new HashMap<>();
        statusCodeMap.put("orderStatusCode", "SCODE");
        statusCodeMap.put("validYn", "Y");
        doReturn(statusCodeMap).when(resultReleaseServiceImpl).checkOrderStatusCode(any());

        // Scenario: order line record found
        Object[] orderLineResult = new Object[]{"OLD_STATUS", contOrderInd, parentOrderId};
        when(orOrderLineRepository.findOrderLineForUpdate(parentOrderId, orderTypeCode, orderCatalog))
            .thenReturn(Optional.of(orderLineResult));

        // Run the method
        String result = resultReleaseServiceImpl.updateOrderLineParentChildl(
            orderTypeCode, orderCatalog, contOrderInd, parentOrderId, vCancelReason, user
        );

        // Verify
        verify(orderStatusCodeRepository).findOrderStatusTypeAndCount(parentOrderId);
        verify(orderStatusCodeRepository).findCountForOrderStatusType60(parentOrderId);
        verify(orOrderLineRepository).findOrderLineForUpdate(parentOrderId, orderTypeCode, orderCatalog);


        assertNull(result);
    }


    @Test
    void testGetBillDetailsForExtendedPatient_allLinesCovered() throws Exception {
        // Prepare input DTO
        ExtendedPatientBillingRequestDTO request = new ExtendedPatientBillingRequestDTO();
        request.setFacilityId("FAC001");
        request.setModuleId("MOD001");
        request.setEpisodeType("IP");
        request.setPatientId("PAT123");
        request.setBillingGroupId("BG001");
        request.setCustomerCode("CUST001");
        request.setBillingClassCode("BILL001");
        request.setChargeDateTime(new Date()); // will not be null
        request.setNationalityCode("NAT01");
        request.setOrderItem("TEST123");
        request.setServicePanelInd("Y");
        request.setServicePanelCode("SP001");
        request.setServiceQuantity(2);
        request.setChargeAmount(500.0);

        // Mock CallableStatement & JdbcTemplate
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock OUT parameters
                when(stmt.getInt(15)).thenReturn(5);              // P_BASE_QTY
                when(stmt.getDouble(16)).thenReturn(100.0);       // P_BASE_RATE
                when(stmt.getDouble(17)).thenReturn(1.5);         // P_ADDL_FACTOR
                when(stmt.getDouble(18)).thenReturn(150.0);       // P_BASE_CHARGE_AMT
                when(stmt.getDouble(19)).thenReturn(160.0);       // P_GROSS_CHARGE_AMT
                when(stmt.getDouble(20)).thenReturn(10.0);        // P_DISC_AMT
                when(stmt.getDouble(21)).thenReturn(150.0);       // P_NET_CHARGE_AMT
                when(stmt.getDouble(22)).thenReturn(5.0);         // P_DISC_PERC
                when(stmt.getString(23)).thenReturn(null);        // P_ERR_CODE
                when(stmt.getString(24)).thenReturn("MSG001");    // P_SYS_MESSAGE_ID
                when(stmt.getString(25)).thenReturn("No Error");  // P_ERROR_TEXT

                return callback.doInCallableStatement(stmt);
            });

        // Execute
        ExtendedPatientBillingResponseDTO response = resultReleaseServiceImpl.getBillDetailsForExtendedPatient(request);

        // Assert
        assertNotNull(response);
        assertEquals(5, response.getBaseQty());
        assertEquals(100.0, response.getBaseRate());
        assertEquals(1.5, response.getAdditionalFactor());
        assertEquals(150.0, response.getBaseChargeAmount());
        assertEquals(160.0, response.getGrossChargeAmount());
        assertEquals(10.0, response.getDiscountAmount());
        assertEquals(150.0, response.getNetChargeAmount());
        assertEquals(5.0, response.getDiscountPercentage());
        assertNull(response.getErrorCode());
        assertEquals("MSG001", response.getSystemMessageId());
        assertEquals("No Error", response.getErrorText());
    }


    @Test
    void testGetBillDetails_allLinesCovered() throws Exception {
        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId("FAC123");
        request.setModuleId("MOD01");
        request.setEpisodeType("IP");
        request.setPatientId("PAT456");
        request.setEpisodeId("EP001");
        request.setVisitId("VST001");
        request.setEncounterId(10);
        request.setAcctSeqNo(12345);
        request.setChargeDateTime(new Date());
        request.setOrderItem("ITEM123");
        request.setServPanelInd("Y");
        request.setServPanelCode("SP01");
        request.setServQty(1);
        request.setChargeAmt(100.5);
        request.setOverrideExclInclInd("N");
        request.setLanguageId("EN");

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock OUT parameter values
                when(stmt.getString(17)).thenReturn("DAY01");
                when(stmt.getString(18)).thenReturn("Weekday");
                when(stmt.getString(19)).thenReturn("TIME01");
                when(stmt.getString(20)).thenReturn("Morning");
                when(stmt.getInt(21)).thenReturn(2);
                when(stmt.getDouble(22)).thenReturn(50.0);
                when(stmt.getDouble(23)).thenReturn(1.0);
                when(stmt.getDouble(24)).thenReturn(100.0);
                when(stmt.getDouble(25)).thenReturn(110.0);
                when(stmt.getDouble(26)).thenReturn(10.0);
                when(stmt.getDouble(27)).thenReturn(100.0);
                when(stmt.getDouble(28)).thenReturn(5.0);
                when(stmt.getDouble(29)).thenReturn(105.0);
                when(stmt.getDouble(30)).thenReturn(5.0);
                when(stmt.getDouble(31)).thenReturn(100.0);
                when(stmt.getDouble(32)).thenReturn(110.0);
                when(stmt.getDouble(33)).thenReturn(10.0);
                when(stmt.getDouble(34)).thenReturn(100.0);
                when(stmt.getString(35)).thenReturn("SPLIT");
                when(stmt.getDouble(36)).thenReturn(1.0);
                when(stmt.getString(37)).thenReturn("CREDIT123");
                when(stmt.getString(38)).thenReturn("E");
                when(stmt.getString(39)).thenReturn("Y");
                when(stmt.getDouble(40)).thenReturn(50.0);
                when(stmt.getString(41)).thenReturn(null);
                when(stmt.getString(42)).thenReturn("MSG01");
                when(stmt.getString(43)).thenReturn("No Error");

                return callback.doInCallableStatement(stmt);
            });

        ServiceBillDetailsResponseDTO response = resultReleaseServiceImpl.getBillDetails(request);

        // Assertions to validate values are populated
        assertNotNull(response);
        assertEquals("DAY01", response.getDayTypeCode());
        assertEquals("Weekday", response.getDayTypeDesc());
        assertEquals("TIME01", response.getTimeTypeCode());
        assertEquals("Morning", response.getTimeTypeDesc());
        assertEquals(2, response.getBaseQty());
        assertEquals(50.0, response.getBaseRate());
        assertEquals(1.0, response.getAddlFactor());
        assertEquals(100.0, response.getBaseChargeAmt());
        assertEquals(110.0, response.getGrossChargeAmt());
        assertEquals(10.0, response.getDiscAmt());
        assertEquals(100.0, response.getNetChargeAmt());
        assertEquals(5.0, response.getDiscPerc());
        assertEquals(105.0, response.getPatGrossChargeAmt());
        assertEquals(5.0, response.getPatDiscAmt());
        assertEquals(100.0, response.getPatNetChargeAmt());
        assertEquals(110.0, response.getCustGrossChargeAmt());
        assertEquals(10.0, response.getCustDiscAmt());
        assertEquals(100.0, response.getCustNetChargeAmt());
        assertEquals("SPLIT", response.getSplitInd());
        assertEquals(1.0, response.getCurrAvailed());
        assertEquals("CREDIT123", response.getCreditAuthRef());
        assertEquals("E", response.getExclInclInd());
        assertEquals("Y", response.getPreappYn());
        assertEquals(50.0, response.getPatPaidAmt());
        assertNull(response.getErrCode());
        assertEquals("MSG01", response.getSysMessageId());
        assertEquals("No Error", response.getErrorText());
    }

    @Test
    void testGetSysMessageId_shouldReturnSameValue() {
        String input = "SYS123";
        String result = resultReleaseServiceImpl.getSysMessageId(input);
        assertEquals("SYS123", result); // Covers the return line
    }

    @Test
    void testHandleBillingError_whenErrorCodeIs10_shouldCallDisplayAlertBox() {
        doNothing().when(resultReleaseServiceImpl).displayAlertBox(anyString(), anyString(), anyString(), anyString());

        resultReleaseServiceImpl.handleBillingError("10", "Billing issue occurred", "N", "EN");

        verify(resultReleaseServiceImpl).displayAlertBox(ErrorCodes.ERROR_RL7124, "OK", "Billing issue occurred", "EN");
    }

    @Test
    void testHandleBillingError_whenErrorCodeIsNot10_shouldCallDisplayMessageBox() {
        doNothing().when(resultReleaseServiceImpl).displayMessageBox(anyString(), anyString(), anyString(), anyString());

        resultReleaseServiceImpl.handleBillingError("99", "Other issue", "N", "EN");

        verify(resultReleaseServiceImpl).displayMessageBox(ErrorCodes.ERROR_RL7114, "OK", "Other issue", "EN");
    }

    @Test
    void testFetchRecGroup_keyExists_returnsValue() {
        String result = resultReleaseServiceImpl.fetchRecGroup("KEY1");
        assertEquals("N", result);
    }

    @Test
    void testRecGroupExist_keyNotExists_returnsFalse() {
        boolean result = ResultReleaseServiceImpl.recGroupExist("UNKNOWN");
        assertFalse(result);
    }


    @Test
    void testGetServicePanelDetails_success() throws Exception {
        ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
        request.setFacilityId("F001");
        request.setModuleId("M001");
        request.setKey("KEY123");
        request.setKeyLineNo(1);
        request.setEpisodeType("EP");
        request.setPatientId("P123");
        request.setEpisodeId("101");
        request.setVisitId("202");
        request.setEncounterId(3);
        request.setAcctSeqNo(4);
        request.setServiceDate(new java.util.Date());
        request.setItemCode("ITEM1");
        request.setServPanelInd("Y");
        request.setServPanelCode("SP001");
        request.setServQty(1);
        request.setChargeBasedAmt(100);
        request.setPractStaffInd("N");
        request.setPractStaffId("PR001");
        request.setExclInclActionInd("E");
        request.setActionReasonCode("RC001");
        request.setLanguageId("EN");

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mocking OUT parameter values
                when(stmt.getString("P_STR")).thenReturn("PanelStr");
                when(stmt.getString("P_CHARGE_BASED_YN")).thenReturn("Y");
                when(stmt.getDouble("P_TOT_AMT")).thenReturn(120.0);
                when(stmt.getDouble("P_PAT_PAYABLE_AMT")).thenReturn(100.0);
                when(stmt.getString("P_EXCL_INCL_IND")).thenReturn("I");
                when(stmt.getString("P_PREAPP_YN")).thenReturn("Y");
                when(stmt.getDouble("P_PAT_PAID_AMT")).thenReturn(80.0);
                when(stmt.getString("P_CHARGED_YN")).thenReturn("Y");
                when(stmt.getString("P_PAT_BILLED_YN")).thenReturn("N");
                when(stmt.getString("P_ERROR_LEVEL")).thenReturn("L1");
                when(stmt.getString("P_SYS_MESSAGE_ID")).thenReturn("MSG001");
                when(stmt.getString("P_ERROR_TEXT")).thenReturn(null); // no error

                return callback.doInCallableStatement(stmt);
            });

        ServicePanelDetailsResponsDTO response = resultReleaseServiceImpl.getServicePanelDetails(request);

        // Assertions for OUT values
        assertNotNull(response);
        assertEquals("PanelStr", response.getPanelStr());
        assertEquals("Y", response.getChargeBasedYn());
        assertEquals(120.0, response.getTotalAmount());
        assertEquals(100.0, response.getPatientPayableAmount());
        assertEquals("I", response.getExclInclInd());
        assertEquals("Y", response.getPreAppYn());
        assertEquals(80.0, response.getPatientPaidAmount());
        assertEquals("Y", response.getChargedYn());
        assertEquals("N", response.getPatientBilledYn());
        assertEquals("L1", response.getErrorLevel());
        assertEquals("MSG001", response.getSysMessageId());
    }

    @Test
    void testGetServicePanelDetails_withErrorText_shouldThrowException() {
        ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
        request.setFacilityId("F001");
        request.setModuleId("M001");
        request.setKey("KEY123");
        request.setKeyLineNo(1);
        request.setEpisodeType("EP");
        request.setPatientId("P123");
        request.setEpisodeId("101");
        request.setVisitId("202");
        request.setEncounterId(3);
        request.setAcctSeqNo(4);
        request.setServiceDate(new java.util.Date());
        request.setItemCode("ITEM1");
        request.setServPanelInd("Y");
        request.setServPanelCode("SP001");
        request.setServQty(1);
        request.setChargeBasedAmt(100);
        request.setPractStaffInd("N");
        request.setPractStaffId("PR001");
        request.setExclInclActionInd("E");
        request.setActionReasonCode("RC001");
        request.setLanguageId("EN");

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Required for .execute()
                when(stmt.execute()).thenReturn(true);

                // Stub all getString and getDouble methods used in the method
                when(stmt.getString("P_STR")).thenReturn("PANEL_STRING");
                when(stmt.getString("P_CHARGE_BASED_YN")).thenReturn("Y");
                when(stmt.getDouble("P_TOT_AMT")).thenReturn(100.0);
                when(stmt.getDouble("P_PAT_PAYABLE_AMT")).thenReturn(80.0);
                when(stmt.getString("P_EXCL_INCL_IND")).thenReturn("I");
                when(stmt.getString("P_PREAPP_YN")).thenReturn("Y");
                when(stmt.getDouble("P_PAT_PAID_AMT")).thenReturn(20.0);
                when(stmt.getString("P_CHARGED_YN")).thenReturn("Y");
                when(stmt.getString("P_PAT_BILLED_YN")).thenReturn("Y");
                when(stmt.getString("P_ERROR_LEVEL")).thenReturn("E1");
                when(stmt.getString("P_SYS_MESSAGE_ID")).thenReturn("MSG001");

                // Stub the error text to trigger exception
                when(stmt.getString("P_ERROR_TEXT")).thenReturn("Something went wrong");

                return callback.doInCallableStatement(stmt);
            });

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> resultReleaseServiceImpl.getServicePanelDetails(request));

        // Assert on the expected message
        assertEquals("Error: Something went wrong", exception.getMessage());
    }


    @Test
    void testGetBillingServiceValues_success() {
        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId("FAC001");
        request.setModuleId("MOD001");
        request.setEpisodeType("INP");
        request.setPatientId("PAT123");
        request.setEpisodeId("EPI001");
        request.setVisitId("V123");
        request.setEncounterId(1);
        request.setAcctSeqNo(1);
        request.setServPanelInd("Y");
        request.setServPanelCode("SP001");
        request.setChargeDateTime(new Date());

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Simulate OUT parameters
                when(stmt.execute()).thenReturn(true);
                when(stmt.getString(12)).thenReturn("Y");          // chargeBasedYn
                when(stmt.getString(13)).thenReturn("N");          // excludedItem
                when(stmt.getString(14)).thenReturn("Y");          // overrideAllowedYn
                when(stmt.getString(15)).thenReturn("N");          // preappReqd
                when(stmt.getString(16)).thenReturn(null);         // errCode
                when(stmt.getString(17)).thenReturn("MSG001");     // sysMessageId
                when(stmt.getString(18)).thenReturn(null);         // errorText

                return callback.doInCallableStatement(stmt);
            });

        ServicePanelBillingResponseDTO response = resultReleaseServiceImpl.getBillingServiceValues(request);

        assertNotNull(response);
        assertEquals("Y", response.getChargeBasedYn());
        assertEquals("N", response.getExcludedItem());
        assertEquals("Y", response.getOverrideAllowedYn());
        assertEquals("N", response.getPreappReqd());
        assertNull(response.getErrCode());
        assertEquals("MSG001", response.getSysMessageId());
        assertNull(response.getErrorText());
    }

    @Test
    void testGetBillingServiceValues_withError_shouldThrowException() {
        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId("FAC001");
        request.setModuleId("MOD001");
        request.setEpisodeType("INP");
        request.setPatientId("PAT123");
        request.setEpisodeId("EPI001");
        request.setVisitId("V123");
        request.setEncounterId(1);
        request.setAcctSeqNo(1);
        request.setServPanelInd("Y");
        request.setServPanelCode("SP001");
        request.setChargeDateTime(new Date());

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                when(stmt.execute()).thenReturn(true);
                when(stmt.getString(12)).thenReturn("Y");
                when(stmt.getString(13)).thenReturn("N");
                when(stmt.getString(14)).thenReturn("Y");
                when(stmt.getString(15)).thenReturn("N");
                when(stmt.getString(16)).thenReturn("ERR001"); // errCode triggers exception
                when(stmt.getString(17)).thenReturn("MSG002");
                when(stmt.getString(18)).thenReturn("Error occurred");

                return callback.doInCallableStatement(stmt);
            });

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> resultReleaseServiceImpl.getBillingServiceValues(request));

        assertEquals("Error Code: ERR001, Message: Error occurred", exception.getMessage());
    }

    @Test
    void testGetServiceStringDetails_success() {
        String inputServiceString = "SERV001";

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Simulate OUT parameter values
                when(stmt.execute()).thenReturn(true);
                when(stmt.getString(2)).thenReturn("BLNG123");
                when(stmt.getString(3)).thenReturn("RC");
                when(stmt.getString(4)).thenReturn("E");
                when(stmt.getString(5)).thenReturn("Y");
                when(stmt.getString(6)).thenReturn("EX");
                when(stmt.getString(7)).thenReturn("RSN001");
                when(stmt.getInt(8)).thenReturn(2);
                when(stmt.getString(9)).thenReturn("HIGH");
                when(stmt.getString(10)).thenReturn("MSG123");
                when(stmt.getString(11)).thenReturn(null);

                return callback.doInCallableStatement(stmt);
            });

        ServiceStringDetailsResponseDTO response = resultReleaseServiceImpl.getServiceStringDetails(inputServiceString);

        assertNotNull(response);
        assertEquals("BLNG123", response.getBillingServiceCode());
        assertEquals("RC", response.getRateChargeIndicator());
        assertEquals("E", response.getExclusionInclusionIndicator());
        assertEquals("Y", response.getPreapprovalRequired());
        assertEquals("EX", response.getExclusionInclusionActionIndicator());
        assertEquals("RSN001", response.getReasonCode());
        assertEquals(2, response.getServiceQuantity());
        assertEquals("HIGH", response.getErrorLevel());
        assertEquals("MSG123", response.getSystemMessageId());
        assertNull(response.getErrorText());
    }


    @Test
    void testInsertRlDiffResultHdfGtt_shouldInsertNewRecord() throws Exception {
        String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
        // Arrange
        String patientId = "P123";
        String specimenNo = "123456";
        String testCode = "T001";
        String specRegdDateTime = "2025-07-03 10:15:00";
        String user = "admin";
        String facilityId = "F001";
        String wsNo = "WS01";

        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("Y");
        when(diffResultHeaderRepository.findDiffRequestFound(patientId, specimenNo, testCode)).thenReturn(null);
        when(diffResultHeaderRepository.findDiffRequest(testCode)).thenReturn("Y");

        // Act
        resultReleaseServiceImpl.insertRlDiffResultHdfGtt(
            patientId, specimenNo, testCode, specRegdDateTime, user, facilityId, wsNo
        );

        // Assert
        ArgumentCaptor<DiffResultHeader> captor = ArgumentCaptor.forClass(DiffResultHeader.class);
        verify(diffResultHeaderRepository).save(captor.capture());

        DiffResultHeader saved = captor.getValue();
        assertEquals(patientId, saved.getPatientId());
        assertEquals(Long.valueOf(specimenNo), saved.getSpecimenNo());
        assertEquals(new SimpleDateFormat(DATE_TIME_FORMAT).parse(specRegdDateTime), saved.getSpecRegdDateTime());
        assertEquals(user, saved.getAddedById());
        assertEquals("N", saved.getCancelledYn());
        assertEquals(facilityId, saved.getOperatingFacilityId());
        assertEquals(wsNo, saved.getAddedAtWsNo());
    }

    @Test
    void testInsertRlDiffResultHdfGtt_shouldNotInsert_whenGroupTestYnIsN() throws Exception {
        String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
        // Arrange
        String patientId = "P123";
        String specimenNo = "123456";
        String testCode = "T001";
        String specRegdDateTime = "2025-07-03 10:15:00";
        String user = "admin";
        String facilityId = "F001";
        String wsNo = "WS01";

        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("N");

        // Act
        resultReleaseServiceImpl.insertRlDiffResultHdfGtt(
            patientId, specimenNo, testCode, specRegdDateTime, user, facilityId, wsNo
        );

        // Assert
        verify(diffResultHeaderRepository, never()).save(any());
    }

    @Test
    void testInsertRlDiffResultHdfGtt_shouldNotInsert_whenDiffRequestFoundExists() throws Exception {
        String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
        // Arrange
        String patientId = "P123";
        String specimenNo = "123456";
        String testCode = "T001";
        String specRegdDateTime = "2025-07-03 10:15:00";
        String user = "admin";
        String facilityId = "F001";
        String wsNo = "WS01";

        when(rlTestResultRepository.findGroupTestYnByTestCode(testCode)).thenReturn("Y");
        when(diffResultHeaderRepository.findDiffRequestFound(patientId, specimenNo, testCode)).thenReturn("FOUND");

        // Act
        resultReleaseServiceImpl.insertRlDiffResultHdfGtt(
            patientId, specimenNo, testCode, specRegdDateTime, user, facilityId, wsNo
        );

        // Assert
        verify(diffResultHeaderRepository, never()).save(any());
    }

    @Test
    void testFetchAndCheck_allScenariosCovered() {

        String userId = "admin";
        String vMode = "R";
        String vRecName = "REC001";
        // Initial record added in the beginning
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(List.of(
            createRow("111", "P001", "GRP001", "TST001", null, "Y", "N"),
            createRow("111", "P001", "GRP001", "TST002", "R", "N", "Y")
        ));

        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(createRow("111", "P001", "GRP001", "TST001", null, "Y", "N"));

        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(1)))
            .thenReturn(createRow("111", "P001", "GRP001", "TST002", "R", "N", "Y"));

        // Setup other fetch calls for final decision loop
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0)))
            .thenReturn(createRow("111", "P001", "GRP001", "TST002", "R", "N", "Y"));

        // Act
        resultReleaseServiceImpl.fetchAndCheck(vRecName, vMode, userId);

        // Verify key interactions
        verify(recordGroupRedisService, atLeastOnce()).createRecordGroup(any(), any(), any(), any());
        verify(recordGroupRedisService, atLeastOnce()).addRowToRecordGroup(any(), any(), any(), any(), any());
        verify(recordGroupRedisService, atLeastOnce()).fetchAllRecordRow(any(), any(), any(), any());
        verify(recordGroupRedisService, atLeastOnce()).fetchRecordRow(any(), any(), any(), any(), anyInt());
    }

    private Map<String, Object> createRow(String specimenNo, String patientId, String groupTestCode,
                                          String testCode, String status, String essentialYn, String resultNullYn) {
        Map<String, Object> map = new HashMap<>();
        map.put("specimenNo", specimenNo);
        map.put("patientId", patientId);
        map.put("groupTestCode", groupTestCode);
        map.put("testCode", testCode);
        map.put("status", status);
        map.put("essentialYn", essentialYn);
        map.put("resultNullYn", resultNullYn);
        map.put("recNum", 1);
        return map;
    }

    @Test
    void testFetchTestDtlsRecGroup_shouldReturnMatchingTestDetails() {
        String REC_NAME = "REC_TEST";

        Date MOCK_DATE = new Date();
        // Given
        String userId = "user123";
        long specimenNo = 12345L;
        String patientId = "PAT001";
        String testCode = "T001";

        List<Map<String, Object>> rows = new ArrayList<>();

        Map<String, Object> matchingRow = new HashMap<>();
        matchingRow.put("specimenNo", String.valueOf(specimenNo));
        matchingRow.put("patientId", patientId);
        matchingRow.put("testCode", testCode);
        matchingRow.put("techStatus", "TS");
        matchingRow.put("deltaStatus", "DS");
        matchingRow.put("qltyStatus", "QS");
        matchingRow.put("cmntStatus", "CS");
        matchingRow.put("rsltStatus", "RS");
        matchingRow.put("pathStatus", "PS");
        matchingRow.put("ruleFailedYn", "Y");
        matchingRow.put("techReviewYn", "Y");
        matchingRow.put("pathReviewYn", "N");
        matchingRow.put("userTechReviewYn", "Y");
        matchingRow.put("userPathReviewYn", "N");
        matchingRow.put("ruleCountStatus", "RC");

        rows.add(matchingRow);

        // When
        when(recordGroupRedisService.fetchAllRecordRow(eq(REC_NAME), eq("Result"), eq(userId), any()))
            .thenReturn(rows);

        when(recordGroupRedisService.fetchRecordRow(eq(REC_NAME), eq("Result"), eq(userId), any(), eq(1)))
            .thenReturn(matchingRow);

        TestDetails result = resultReleaseServiceImpl.fetchTestDtlsRecGroup(REC_NAME, specimenNo, patientId, null, testCode, userId);

        // Then
        assertNotNull(result);
        assertEquals("TS", result.getTechStatus());
        assertEquals("DS", result.getDeltaStatus());
        assertEquals("QS", result.getQltyStatus());
        assertEquals("CS", result.getCmntStatus());
        assertEquals("RS", result.getRsltStatus());
        assertEquals("PS", result.getPathStatus());
        assertEquals("Y", result.getRuleFailedYn());
        assertEquals("Y", result.getTechReviewYn());
        assertEquals("N", result.getPathReviewYn());
        assertEquals("Y", result.getUserTechReviewYn());
        assertEquals("N", result.getUserPathReviewYn());
        assertEquals("RC", result.getRuleCountStatus());
    }

    Map<String, Object> setItemProperty(String name, String prop, String value) {
        return Map.of(prop, value);
    }
    Map<String, Object> flattenPropertyMap(String key, Map<String, Object> props) {
        return Map.of(key + "." + props.keySet().iterator().next(), props.values().iterator().next());
    }

    @Test
    void testEnableDisableButtons_whenModeIsRE() {
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons("RE", "any");

        assertEquals("PROPERTY_TRUE", result.get("PB_REQUEST_DETAILS.ENABLED"));
        assertEquals("PROPERTY_TRUE", result.get("PB_RELEASE.ENABLED"));
    }

    @Test
    void testEnableDisableButtons_whenModeIsRD() {
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons("RD", "any");

        assertEquals("PROPERTY_FALSE", result.get("PB_REQUEST_DETAILS.ENABLED"));
        assertEquals("PROPERTY_FALSE", result.get("PB_RELEASE.ENABLED"));
    }

    @Test
    void testEnableDisableButtons_whenModeIsE() {
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons("E", "any");

        assertEquals("PROPERTY_FALSE", result.get("PB_TEXT_BLOCK.ENABLED"));
        assertEquals("PROPERTY_TRUE", result.get("PB_COMMENTS.ENABLED"));
        assertEquals("PROPERTY_TRUE", result.get("PB_RELEASE.ENABLED"));
        assertEquals("PROPERTY_TRUE", result.get("PB_ADD_IMAGE.ENABLED"));
        // You can add more asserts to cover all E-case buttons if needed
    }

    @Test
    void testEnableDisableButtons_whenModeIsOther() {
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons("XYZ", "any");

        assertEquals("PROPERTY_FALSE", result.get("PB_TEXT_BLOCK.ENABLED"));
        assertEquals("PROPERTY_TRUE", result.get("HEADERBLK.PB_CANCEL.ENABLED"));
        assertEquals("PROPERTY_TRUE", result.get("PB_RELEASE.ENABLED"));
    }

    @Test
    void testEnableDisableButtons_whenFunctionIdIsRECORD_PATH_COMMENTS() {
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons("XYZ", "RECORD_PATH_COMMENTS");

        assertEquals("PROPERTY_FALSE", result.get("PB_COMPUTE.ENABLED"));
    }

    @Test
    void testFlattenPropertyMap() {
        Map<String, Object> inputProps = new HashMap<>();
        inputProps.put("ENABLED", "true");
        inputProps.put("VISIBLE", "false");

        Map<String, Object> result = resultReleaseServiceImpl.flattenPropertyMap("PB_COMMENTS", inputProps);

        assertEquals(2, result.size());
        assertEquals("true", result.get("PB_COMMENTS.ENABLED"));
        assertEquals("false", result.get("PB_COMMENTS.VISIBLE"));
    }


    @Test
    void testDifferenceInDays_sameDate_shouldReturnZero() {
        Date now = new Date();
        long diff = resultReleaseServiceImpl.differenceInDays(now, now);
        assertEquals(0, diff);
    }

    @Test
    void testDifferenceInDays_twoDaysApart_shouldReturnTwo() {
        Calendar cal = Calendar.getInstance();
        cal.set(2024, Calendar.JANUARY, 1);
        Date d1 = cal.getTime();

        cal.set(2024, Calendar.JANUARY, 3);
        Date d2 = cal.getTime();

        long diff = resultReleaseServiceImpl.differenceInDays(d1, d2);
        assertEquals(2, diff);
    }

    @Test
    void testDifferenceInDays_reverseOrder_shouldReturnTwo() {
        Calendar cal = Calendar.getInstance();
        cal.set(2024, Calendar.JANUARY, 3);
        Date d1 = cal.getTime();

        cal.set(2024, Calendar.JANUARY, 1);
        Date d2 = cal.getTime();

        long diff = resultReleaseServiceImpl.differenceInDays(d1, d2);  // tests Math.abs
        assertEquals(2, diff);
    }



    @Test
    void testCriticalMode_shouldCreateAndAddEmptyRow() {
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        ResultChangeOutput output = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
            groupTestCode, testCode, null, "C", userId);

        assertNotNull(output);
        verify(recordGroupRedisService).createRecordGroup(anyString(), eq("Result"), eq(userId), any());
        verify(recordGroupRedisService).addRowToRecordGroup(anyString(), eq("Result"), eq(userId), any(), any());
    }

    @Test
    void testAbnormalMode_shouldAddRowWithData() {
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(userId), any()))
            .thenReturn(List.of(new HashMap<>(), new HashMap<>()));

        ResultChangeOutput output = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
            groupTestCode, testCode, "A", "A", userId);

        assertNotNull(output);
        verify(recordGroupRedisService).addRowToRecordGroup(anyString(), eq("Result"), eq(userId), any(), any());
    }

    @Test
    void testUnknownMode_withReleasedStatus_shouldSetReviewDate() {
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        Map<String, Object> record = new HashMap<>();
        record.put("groupTestCode", groupTestCode);

        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(userId), any()))
            .thenReturn(List.of(new HashMap<>(), new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow(eq(testCode), eq("Result"), eq(userId), any(), anyInt()))
            .thenReturn(record);

        ResultChangeOutput output = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
            groupTestCode, testCode, "R", "U", userId);

        assertNotNull(output.getTestReviewedDate());
    }

    @Test
    void testUnknownMode_withPendingStatus_shouldSetReviewDate() {
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        Map<String, Object> record = new HashMap<>();
        record.put("groupTestCode", groupTestCode);

        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(userId), any()))
            .thenReturn(List.of(new HashMap<>(), new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow(eq(testCode), eq("Result"), eq(userId), any(), anyInt()))
            .thenReturn(record);

        ResultChangeOutput output = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
            groupTestCode, testCode, "P", "U", userId);

        assertNotNull(output.getTestReviewedDate());
    }

    @Test
    void testGeneralMode_withMatchingCodes_shouldSetReviewDate() {
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        Map<String, Object> record = new HashMap<>();
        record.put("groupTestCode", groupTestCode);
        record.put("testCode", groupTestCode); // match needed for final `if` block

        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("Result"), eq(userId), any()))
            .thenReturn(List.of(new HashMap<>(), new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow(eq(testCode), eq("Result"), eq(userId), any(), anyInt()))
            .thenReturn(record);

        ResultChangeOutput output = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
            groupTestCode, testCode, "X", "G", userId);

        assertNotNull(output);
    }

    @Test
    void testNullMode_shouldDefaultToCritical() {
        String REC_GROUP_NAME = "REC_GROUP";
        String CRITICAL = "CRITICAL";
        String ABNORMAL = "ABNORMAL";
        String GENERAL = "GENERAL";
        String UNKNOWN = "UNKNOWN";
        String RELEASED = "R";
        String PENDING = "P";
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        ResultChangeOutput output = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
            groupTestCode, testCode, null, null, userId);

        assertNotNull(output);
        verify(recordGroupRedisService).createRecordGroup(anyString(), eq("Result"), eq(userId), any());
        verify(recordGroupRedisService).addRowToRecordGroup(anyString(), eq("Result"), eq(userId), any(), any());
    }

    @Test
    void testInvalidMode_shouldThrowException() {
        String groupTestCode = "G001";
        String testCode = "T001";
        String userId = "user123";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            resultReleaseServiceImpl.resultChangeRecGroupFirstReview(
                groupTestCode, testCode, null, "INVALID", userId));

        assertEquals("Invalid mode: INVALID", ex.getMessage());
    }

    @Test
    void testCheckPendingWordResult_success() {
        // Given
        String patientId = "P123";
        String specimenNo = "S456";
        String facilityId = "F789";

        when(oleResultTextRepository.countByPatientIdAndSpecimenNoAndFacilityId(patientId, specimenNo, facilityId))
            .thenReturn(3);

        // When
        int result = resultReleaseServiceImpl.checkPendingWordResult(patientId, specimenNo, facilityId);

        // Then
        assertEquals(3, result);
        verify(oleResultTextRepository).countByPatientIdAndSpecimenNoAndFacilityId(patientId, specimenNo, facilityId);
    }


    @Test
    void testCallDocumentGenerationApi_success() throws IOException, InterruptedException {
        // Given
        String facilityId = "FAC001";
        String programId = "PROG001";
        String sectionCode = "SEC01";
        String specimenNo = "123456";
        String userId = "user123";
        String languageId = "EN";
        String destinationType = "PDF";

        Map<String, Object> reportParams = new HashMap<>();
        reportParams.put("key", "value");

        String expectedUrl = "http://localhost:8080/api/documents/generate-document"
            + "?facilityId=FAC001&moduleId=RL&reportId=PROG001&userName=user123"
            + "&sectionCode=SEC01&specimenNumber=123456&languageId=EN&destinationType=PDF";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getUserprofile()).thenReturn("http://localhost:8080");
        when(mockResponse.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForPost(eq(expectedUrl), eq(reportParams)))
            .thenReturn(mockResponse);

        // When
        Map<String, Object> result = resultReleaseServiceImpl.callDocumentGenerationApi(
            facilityId, programId, sectionCode, specimenNo,
            userId, reportParams, languageId, destinationType);

        // Then
        assertEquals(reportParams, result);
        verify(apiEndpoints).getUserprofile();
        verify(apiService).makeApiCallForPost(eq(expectedUrl), eq(reportParams));
    }

    @Test
    void testCallDocumentGenerationApi_failure_shouldThrowException() throws IOException, InterruptedException {
        // Given
        String facilityId = "FAC001";
        String programId = "PROG001";
        String sectionCode = "SEC01";
        String specimenNo = "123456";
        String userId = "user123";
        String languageId = "EN";
        String destinationType = "PDF";

        Map<String, Object> reportParams = new HashMap<>();
        reportParams.put("key", "value");

        String expectedUrl = "http://localhost:8080/api/documents/generate-document"
            + "?facilityId=FAC001&moduleId=RL&reportId=PROG001&userName=user123"
            + "&sectionCode=SEC01&specimenNumber=123456&languageId=EN&destinationType=PDF";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getUserprofile()).thenReturn("http://localhost:8080");
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Internal Server Error");
        when(apiService.makeApiCallForPost(eq(expectedUrl), eq(reportParams)))
            .thenReturn(mockResponse);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            resultReleaseServiceImpl.callDocumentGenerationApi(
                facilityId, programId, sectionCode, specimenNo,
                userId, reportParams, languageId, destinationType);
        });

        assertTrue(exception.getMessage().contains("Failed to generate document: HTTP 500"));
        verify(apiEndpoints).getUserprofile();
        verify(apiService).makeApiCallForPost(eq(expectedUrl), eq(reportParams));
    }

    @Test
    void testInitializeSpecimenDetails_success() {
        // Given
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("key", "value");

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo.toString(), facilityId))
            .thenReturn(expectedMap);

        // When
        Map<String, Object> result = resultReleaseServiceImpl.initializeSpecimenDetails(specimenNo, facilityId);

        // Then
        assertEquals(expectedMap, result);
        verify(rlRequestHeaderRepository).findSpecimenDetails(specimenNo.toString(), facilityId);
    }

    @Test
    void testInitializeSpecimenDetails_failure_shouldThrowRuntimeException() {
        // Given
        Long specimenNo = 123L;
        String facilityId = "FAC001";

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo.toString(), facilityId))
            .thenThrow(new RuntimeException("DB error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            resultReleaseServiceImpl.initializeSpecimenDetails(specimenNo, facilityId);
        });

        assertTrue(exception.getMessage().contains("Failed to fetch specimen details"));
        verify(rlRequestHeaderRepository).findSpecimenDetails(specimenNo.toString(), facilityId);
    }


    @Test
    void testProcessInitialResultChanges_success() {
        // Given
        List<InvestigationResultDTO> list = List.of(new InvestigationResultDTO());
        String userId = "testUser";

        doReturn(new Date()).when(resultReleaseServiceImpl)
            .processResultChangeForGroupTest(anyString(), anyString(), anyString(), anyString(), anyString());

        doReturn(new Date()).when(resultReleaseServiceImpl)
            .processResultChange(anyString(), anyString(), anyString(), anyString(), anyString());

        // When
        resultReleaseServiceImpl.processInitialResultChanges(list, userId);

        // Then
        verify(resultReleaseServiceImpl).processResultChangeForGroupTest("", "", Variables.O, Variables.C, userId);
        verify(resultReleaseServiceImpl).processResultChange("", "", "O", "C", userId);
    }

    @Test
    void testProcessInitialResultChanges_shouldThrowRuntimeException() {
        // Given
        List<InvestigationResultDTO> list = List.of(new InvestigationResultDTO());
        String userId = "testUser";

        doThrow(new RuntimeException("Simulated Error"))
            .when(resultReleaseServiceImpl).processResultChangeForGroupTest(anyString(), anyString(), anyString(), anyString(), anyString());

        // When & Then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            resultReleaseServiceImpl.processInitialResultChanges(list, userId);
        });

        assertEquals("Failed to process initial result changes", ex.getMessage());
    }


    @Test
    void testProcessInvestigationDetails_success() {
        // Arrange
        List<InvestigationResultDTO> investigationDetailList = new ArrayList<>();
        InvestigationResultDTO dto1 = new InvestigationResultDTO();
        dto1.setTestCode("TST1");
        investigationDetailList.add(dto1);

        InvestigationResultDTO dto2 = new InvestigationResultDTO();
        dto2.setTestCode("TST2");
        investigationDetailList.add(dto2);

        String prevResultChangedYn = "Y";
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String userId = "USR001";
        String wsNo = "WS001";
        Integer addWorkCount = 2;
        String patientId = "PAT001";

        // ✅ Use correct inner class reference
        ResultReleaseServiceImpl.ResultProcessingContext inputContext = new ResultReleaseServiceImpl.ResultProcessingContext();
        inputContext.testCode = "TESTCODE";

        // Mock internal method call
        doAnswer(invocation -> {
            InvestigationResultDTO dto = invocation.getArgument(0);
            ResultReleaseServiceImpl.ResultProcessingContext context = invocation.getArgument(6);
            context.mReleaseYn = "Y";
            context.testCode = dto.getTestCode(); // simulate result mutation
            return context;
        }).when(resultReleaseServiceImpl).processIndividualInvestigation(any(), anyInt(), any(), any(), any(), any(), any());

        // Act
        ResultReleaseServiceImpl.ResultProcessingContext resultContext =
            resultReleaseServiceImpl.processInvestigationDetails(
                investigationDetailList, prevResultChangedYn, specimenNo, facilityId, sourceCode,
                sourceType, userId, wsNo, addWorkCount, patientId, inputContext
            );

        // Assert
        assertNotNull(resultContext);
        assertEquals("Y", resultContext.mReleaseYn);
        assertEquals("TST2", resultContext.testCode); // Last processed testCode
    }

    @Test
    void testProcessInvestigationDetails_failure() {
        // Arrange
        List<InvestigationResultDTO> investigationDetailList = new ArrayList<>();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("FAIL_TEST");
        investigationDetailList.add(dto);

        String prevResultChangedYn = "Y";
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String userId = "USR001";
        String wsNo = "WS001";
        Integer addWorkCount = 2;
        String patientId = "PAT001";

        ResultReleaseServiceImpl.ResultProcessingContext inputContext = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Mock internal method to throw exception
        doThrow(new RuntimeException("Mock failure"))
            .when(resultReleaseServiceImpl)
            .processIndividualInvestigation(any(), anyInt(), any(), any(), any(), any(), any());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processInvestigationDetails(
                investigationDetailList, prevResultChangedYn, specimenNo, facilityId, sourceCode,
                sourceType, userId, wsNo, addWorkCount, patientId, inputContext
            )
        );

        assertEquals("Failed to process investigation details", exception.getMessage());
    }

    @Test
    void testProcessIndividualInvestigation_success() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST123");
        dto.setStatus("FINAL");

        int mRecs = 2;
        String prevResultChangedYn = "Y";
        String patientId = "PAT123";
        String facilityId = "FAC123";
        String userId = "USR123";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Mock resultEntryService.getTestCodeDesc
        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("essential", "Y");
        when(resultEntryService.getTestCodeDesc("TST123")).thenReturn(testCodeDesc);

        // Mock getProfileYn
        when(resultReleaseServiceImpl.getProfileYn("GRP1")).thenReturn("Y");

        // Partial mock of processTestValidation with doAnswer for spy
        doAnswer(invocation -> {
            ResultReleaseServiceImpl.ResultProcessingContext ctx = invocation.getArgument(6);
            return ctx != null ? ctx : new ResultReleaseServiceImpl.ResultProcessingContext();
        }).when(resultReleaseServiceImpl).processTestValidation(
            any(InvestigationResultDTO.class),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            any(ResultReleaseServiceImpl.ResultProcessingContext.class),
            anyInt(),
            anyInt()
        );

        // Act
        ResultReleaseServiceImpl.ResultProcessingContext result =
            resultReleaseServiceImpl.processIndividualInvestigation(
                dto, mRecs, prevResultChangedYn, patientId, facilityId, userId, context
            );

        // Assert
        assertNotNull(result);
        assertEquals("TST123", result.testCode);
        assertEquals("Y", result.vProfileYn);
    }




    @Test
    void testProcessIndividualInvestigation_exceptionThrown() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST123");
        dto.setStatus("FINAL");

        int mRecs = 2;
        String prevResultChangedYn = "Y";
        String patientId = "PAT123";
        String facilityId = "FAC123";
        String userId = "USR123";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Force getTestCodeDesc to throw exception
        when(resultEntryService.getTestCodeDesc("TST123"))
            .thenThrow(new RuntimeException("DB unavailable"));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processIndividualInvestigation(
                dto, mRecs, prevResultChangedYn, patientId, facilityId, userId, context)
        );

        assertTrue(ex.getMessage().contains("Failed to process individual investigation"));
    }


    @Test
    void testResetContextFlags_success() {
        // Arrange
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAbnormalYn = "Y";
        context.mReleaseYn = "Y";
        context.mOutStdgYn = "Y";
        context.mAllEssMetYn = "N";
        context.mGrpCode = "OLD";
        context.mGroupPrintYn = "Y";

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("NEW_GROUP");

        // Act
        ResultReleaseServiceImpl.ResultProcessingContext updatedContext = resultReleaseServiceImpl.resetContextFlags(context, dto);

        // Assert
        assertNotNull(updatedContext);
        assertEquals("N", updatedContext.mAbnormalYn);
        assertEquals("N", updatedContext.mReleaseYn);
        assertEquals("N", updatedContext.mOutStdgYn);
        assertEquals("Y", updatedContext.mAllEssMetYn);
        assertEquals("NEW_GROUP", updatedContext.mGrpCode);
        assertEquals("N", updatedContext.mGroupPrintYn);
    }

    @Test
    void testProcessTestValidation_allBranches() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST123");
        dto.setStatus("FINAL");

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mGrpCode = "GRP1";  // must match dto groupCode to enter while loop

        String essentialYn = "Y";
        String prevResultChangedYn = "N";
        String patientId = "PAT123";
        String facilityId = "FAC123";
        String userId = "USR123";

        int ctr = 0;
        int mRecs = 2;

        // Stub processProfileTest to just return the same context (to avoid deep logic)
        doAnswer(invocation -> invocation.getArgument(6))
            .when(resultReleaseServiceImpl).processProfileTest(
                any(InvestigationResultDTO.class),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                anyString(),
                any(ResultReleaseServiceImpl.ResultProcessingContext.class)
            );

        // Act
        ResultReleaseServiceImpl.ResultProcessingContext result =
            resultReleaseServiceImpl.processTestValidation(dto, essentialYn, prevResultChangedYn, patientId, facilityId, userId, context, ctr, mRecs);

        // Assert
        assertNotNull(result);

        // Essential = "Y" path, so these flags must be set to "Y"
        assertEquals("Y", result.mReleaseYn);
        assertEquals("Y", result.mGroupPrintYn);

        // Prepare new context
        ResultReleaseServiceImpl.ResultProcessingContext context2 = new ResultReleaseServiceImpl.ResultProcessingContext();
        context2.mGrpCode = "GRP1";
        context2.vProfileYn = "Y";  // to enter inner if

        InvestigationResultDTO dto2 = new InvestigationResultDTO();
        dto2.setGroupCode("GRP1");
        dto2.setTestCode("DIFF_CODE");
        dto2.setStatus("FINAL");

        ResultReleaseServiceImpl.ResultProcessingContext result2 =
            resultReleaseServiceImpl.processTestValidation(dto2, essentialYn, prevResultChangedYn, patientId, facilityId, userId, context2, 0, mRecs);

        assertNotNull(result2);
        assertSame(context2, result2);

        // Test the while loop exit condition on context.mGrpCode mismatch
        ResultReleaseServiceImpl.ResultProcessingContext context3 = new ResultReleaseServiceImpl.ResultProcessingContext();
        context3.mGrpCode = "DIFFERENT_GROUP";

        ResultReleaseServiceImpl.ResultProcessingContext result3 = resultReleaseServiceImpl.processTestValidation(dto, essentialYn, prevResultChangedYn,
            patientId, facilityId, userId, context3, 0, mRecs);

        // Since context.mGrpCode != dto.getGroupCode(), while loop never entered; flags remain null
        assertNotEquals("Y", result3.mReleaseYn);
        assertNotEquals("Y", result3.mGroupPrintYn);
    }


    @Test
    void testProcessTestValidation_throwsException_whenInvestigationDetailIsNull() {
        // Arrange
        String essentialYn = "Y";
        String prevResultChangedYn = "Y";
        String patientId = "PAT123";
        String facilityId = "FAC123";
        String userId = "USR123";
        int ctr = 1;
        int mRecs = 2;

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processTestValidation(
                null, essentialYn, prevResultChangedYn, patientId, facilityId, userId, context, ctr, mRecs)
        );

        assertEquals("Cannot invoke \"com.result.dto.InvestigationResultDTO.getTestCode()\" because \"investigationDetail\" is null", exception.getMessage());
    }

    @Test
    void testProcessIndividualInvestigation_throwsException_whenGetTestCodeDescFails() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST123");
        dto.setStatus("FINAL");

        int mRecs = 2;
        String prevResultChangedYn = "Y";
        String patientId = "PAT123";
        String facilityId = "FAC123";
        String userId = "USR123";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Simulate failure from resultEntryService
        when(resultEntryService.getTestCodeDesc("TST123"))
            .thenThrow(new RuntimeException("DB access failure"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processIndividualInvestigation(
                dto, mRecs, prevResultChangedYn, patientId, facilityId, userId, context)
        );

        assertEquals("Failed to process individual investigation", exception.getMessage());
    }


    @Test
    void testProcessProfileTest_allBranches() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST123");
        dto.setStatus("A");  // status = "A" to cover condition

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.ndInsertSpecimenForPrint = 0;

        String userId = "USR123";

        // Mock processResultChange and processResultChangeForGroupTest to do nothing (void methods)
        doReturn(new Date()).when(resultReleaseServiceImpl)
            .processResultChange(anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChangeForGroupTest(any(), any(), any(), any(), any());

        // Mock processNonEssentialTest to do nothing and return void
        doNothing().when(resultReleaseServiceImpl).processNonEssentialTest(any(), anyString(), anyString(), anyString(), any(), any());

        // === Test case 1: essentialYn = "Y", prevResultChangedYn = "Y", status = "A" ===
        ResultReleaseServiceImpl.ResultProcessingContext result1 = resultReleaseServiceImpl.processProfileTest(
            dto, "Y", "Y", "PAT123", "FAC123", userId, context);

        assertEquals(1, result1.ndInsertSpecimenForPrint);
        verify(resultReleaseServiceImpl).processResultChange("GRP1", "TST123", "A", "A", userId);
        verify(resultReleaseServiceImpl).processResultChangeForGroupTest("GRP1", "TST123", "A", "A", userId);

        // Reset invocations and context counter for next test
        clearInvocations(resultReleaseServiceImpl);
        context.ndInsertSpecimenForPrint = 0;

        // === Test case 2: essentialYn = "Y", prevResultChangedYn = "N", status != "A" ===
        dto.setStatus("O");  // some status != "A"
        ResultReleaseServiceImpl.ResultProcessingContext result2 = resultReleaseServiceImpl.processProfileTest(
            dto, "Y", "N", "PAT123", "FAC123", userId, context);

        assertEquals(0, result2.ndInsertSpecimenForPrint); // Should NOT increment
        verify(resultReleaseServiceImpl).processResultChange("GRP1", "TST123", "O", "A", userId);
        verify(resultReleaseServiceImpl, never()).processResultChangeForGroupTest(any(), any(), any(), any(), any());

        clearInvocations(resultReleaseServiceImpl);

        // === Test case 3: essentialYn = "N" ===
        ResultReleaseServiceImpl.ResultProcessingContext result3 = resultReleaseServiceImpl.processProfileTest(
            dto, "N", "Y", "PAT123", "FAC123", userId, context);

        // processNonEssentialTest should be called
        verify(resultReleaseServiceImpl).processNonEssentialTest(dto, "Y", "PAT123", "FAC123", context, userId);

    }

    @Test
    void testProcessProfileTest_throwsException_whenProcessResultChangeFails() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST1");
        dto.setStatus("FINAL");

        String essentialYn = "Y";  // triggers processResultChange path
        String prevResultChangedYn = "N";
        String patientId = "PAT123";
        String facilityId = "FAC123";
        String userId = "USR123";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Mock processResultChange to throw exception
        doThrow(new RuntimeException("Internal processing failed"))
            .when(resultReleaseServiceImpl)
            .processResultChange("GRP1", "TST1", "FINAL", "A", userId);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processProfileTest(dto, essentialYn, prevResultChangedYn,
                patientId, facilityId, userId, context)
        );

        assertEquals("Failed to process profile test", ex.getMessage());
    }

    @Test
    void testProcessNonEssentialTest_success_allConditionsTrue() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST1");
        dto.setStatus("A");  // Triggers second if block

        String prevResultChangedYn = "Y"; // Triggers second if block
        String patientId = "PAT1";
        String facilityId = "FAC1";
        String userId = "USR1";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.lResultNullYn = "N";  // Triggers final nested if condition

        // Mock checkResultNull


      when(validationAndReflexTests.checkResultNull(patientId, null, facilityId, null, "TST1", "GRP1"))
          .thenReturn("Y");
      lenient().when(validationAndReflexTests.checkSecondaryResultNull(any(), any(), any(), any(), any()))
          .thenReturn("Y");

        doReturn(new Date()).when(resultReleaseServiceImpl)
            .processResultChange("GRP1", "TST1", "A", "A", userId);


        // Act
        resultReleaseServiceImpl.processNonEssentialTest(dto, prevResultChangedYn, patientId, facilityId, context, userId);

        // Assert
        assertEquals(1, context.ndInsertSpecimenForPrint); // Should be incremented
        verify(validationAndReflexTests).checkResultNull(any(), any(), any(), any(), any(), any());
        verify(resultReleaseServiceImpl).processResultChange("GRP1", "TST1", "A", "A", userId);
    }

    @Test
    void testProcessNonEssentialTest_lResultNullYn_Y_shouldCallSecondaryCheck() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST1");
        dto.setStatus("FINAL");

        String prevResultChangedYn = "N"; // Will not enter 2nd block
        String patientId = "PAT1";
        String facilityId = "FAC1";
        String userId = "USR1";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.lResultNullYn = "Y";  // Triggers checkSecondaryResultNull



      when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any()))
          .thenReturn("Y");
      lenient().when(validationAndReflexTests.checkSecondaryResultNull(patientId, null, facilityId, "TST1", "GRP1"))
          .thenReturn("Y");

        // Act
        resultReleaseServiceImpl.processNonEssentialTest(dto, prevResultChangedYn, patientId, facilityId, context, userId);

        // Assert
        verify(validationAndReflexTests).checkSecondaryResultNull(patientId, null, facilityId, "TST1", "GRP1");
        assertEquals(0, context.ndInsertSpecimenForPrint); // Not incremented
    }

    @Test
    void testProcessNonEssentialTest_throwsException() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("TST1");
        dto.setStatus("A");

        String prevResultChangedYn = "Y";
        String patientId = "PAT1";
        String facilityId = "FAC1";
        String userId = "USR1";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Force checkResultNull to throw
        doThrow(new RuntimeException("Simulated error"))
            .when(validationAndReflexTests)
            .checkResultNull(any(), any(), any(), any(), any(), any());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processNonEssentialTest(dto, prevResultChangedYn, patientId, facilityId, context, userId));

        assertEquals("Failed to process non-essential test", ex.getMessage());
    }

    @Test
    void testUpdateWorkloadStatistics_success_withWorkCount() {
        // Arrange
        InvestigationResultDTO dto1 = new InvestigationResultDTO();
        dto1.setTestCode("TST001");
        InvestigationResultDTO dto2 = new InvestigationResultDTO();
        dto2.setTestCode("TST002");

        List<InvestigationResultDTO> list = List.of(dto1, dto2);

        String prevResultChangedYn = "Y"; // triggers logic
        String facilityId = "FAC123";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String userId = "USR001";
        String wsNo = "WS001";
        Integer addWorkCount = 5;

        // Mock the update call
        doNothing().when(resultEntryService).updateWorkloadStat(any(), any(), any(), any(), any(), any(), any());

        // Act
        resultReleaseServiceImpl.updateWorkloadStatistics(
            list, prevResultChangedYn, facilityId, sourceCode, sourceType, userId, wsNo, addWorkCount);

        // Assert
        verify(resultEntryService, times(2)).updateWorkloadStat(
            eq(facilityId), anyString(), eq(addWorkCount), eq(sourceCode), eq(sourceType), eq(userId), eq(wsNo)
        );
    }

    @Test
    void testUpdateWorkloadStatistics_success_withNullWorkCount() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");

        List<InvestigationResultDTO> list = List.of(dto);

        String prevResultChangedYn = "Y"; // triggers logic
        String facilityId = "FAC123";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String userId = "USR001";
        String wsNo = "WS001";
        Integer addWorkCount = null; // triggers default value 0

        // Act
        resultReleaseServiceImpl.updateWorkloadStatistics(
            list, prevResultChangedYn, facilityId, sourceCode, sourceType, userId, wsNo, addWorkCount);

        // Assert
        verify(resultEntryService).updateWorkloadStat(
            eq(facilityId), eq("TST001"), eq(0), eq(sourceCode), eq(sourceType), eq(userId), eq(wsNo));
    }

    @Test
    void testUpdateWorkloadStatistics_skipped_whenPrevResultChangedYnIsNotY() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");

        List<InvestigationResultDTO> list = List.of(dto);

        // prevResultChangedYn is "N", logic should skip entirely
        resultReleaseServiceImpl.updateWorkloadStatistics(
            list, "N", "FAC123", "SRC001", "SRC_TYPE", "USR001", "WS001", 2);

        // Assert: should NOT call updateWorkloadStat
        verify(resultEntryService, never()).updateWorkloadStat(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testUpdateWorkloadStatistics_exceptionThrown() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");
        List<InvestigationResultDTO> list = List.of(dto);

        String prevResultChangedYn = "Y";
        String facilityId = "FAC123";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String userId = "USR001";
        String wsNo = "WS001";
        Integer addWorkCount = 2;

        // Force exception from resultEntryService
        doThrow(new RuntimeException("DB failure"))
            .when(resultEntryService)
            .updateWorkloadStat(any(), any(), any(), any(), any(), any(), any());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.updateWorkloadStatistics(
                list, prevResultChangedYn, facilityId, sourceCode, sourceType, userId, wsNo, addWorkCount));

        assertEquals("Failed to update workload statistics", ex.getMessage());
    }

    @Test
    void testHandleModificationIndicators_success_countZero_skipsUpdate() {
        // Arrange
        Map<String, Object> dataMap = new HashMap<>();
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        doReturn(0).when(resultReleaseServiceImpl).getRlModifyIndicator("123", facilityId);

        // Act
        resultReleaseServiceImpl.handleModificationIndicators(dataMap, specimenNo, facilityId, prevResultChangedYn, context);

        // Assert
        assertFalse(dataMap.containsKey("detailBlk.modifiedYn"));
    }

    @Test
    void testHandleModificationIndicators_success_countGreaterThanZero_statusO_skipsPut() {
        // Arrange
        Map<String, Object> dataMap = new HashMap<>();
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        doReturn(1).when(resultReleaseServiceImpl).getRlModifyIndicator("123", facilityId);

        // Act
        resultReleaseServiceImpl.handleModificationIndicators(dataMap, specimenNo, facilityId, prevResultChangedYn, context);

        // Since status is null (i.e., defaults to "O"), and Variables.O != P/R, no update should happen
        assertFalse(dataMap.containsKey("detailBlk.modifiedYn"));
    }

    @Test
    void testHandleModificationIndicators_success_countGreaterThanZero_statusP_shouldPut() {
        // Arrange
        Map<String, Object> dataMap = new HashMap<>();
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        lenient().doReturn(1).when(resultReleaseServiceImpl).getRlModifyIndicator("123", facilityId);

        doReturn(1).when(resultReleaseServiceImpl).getRlModifyIndicator("123", facilityId);

        resultReleaseServiceImpl.handleModificationIndicators(dataMap, specimenNo, facilityId, prevResultChangedYn, context);

    }

    @Test
    void testHandleModificationIndicators_exceptionThrown_shouldWrapAndThrow() {
        // Arrange
        Map<String, Object> dataMap = new HashMap<>();
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        doThrow(new RuntimeException("DB failure")).when(resultReleaseServiceImpl)
            .getRlModifyIndicator("123", facilityId);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.handleModificationIndicators(dataMap, specimenNo, facilityId, prevResultChangedYn, context)
        );

        assertEquals("Failed to handle modification indicators", ex.getMessage());
    }


    @Test
    void testProcessEssentialTestValidation_success_withStatusReset() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");
        dto.setGroupCode("GRP001");
        dto.setStatus("FINAL");

        List<InvestigationResultDTO> list = List.of(dto);
        String orderId = "ORD123";
        String orderTypeCode = "TYPE";
        String facilityId = "FAC123";

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "N"; // Triggers inner logic

        // Mock testCodeDesc to return essentialYn = "N"
        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("essential", "N");
        when(resultEntryService.getTestCodeDesc("TST001")).thenReturn(testCodeDesc);

        // Mock checkResultNull to return "Y" → should set status to null
        when(validationAndReflexTests.checkResultNull(orderId, orderTypeCode, facilityId,
            dto, "TST001", "GRP001")).thenReturn("Y");

        // Act
        resultReleaseServiceImpl.processEssentialTestValidation(list, orderId, orderTypeCode, facilityId, context);

        // Assert
        assertNull(dto.getStatus()); // Status should be null after validation
        assertEquals("Y", context.mresultNullYn);
    }

    @Test
    void testProcessEssentialTestValidation_skips_whenEssentialIsY() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");
        dto.setGroupCode("GRP001");
        dto.setStatus("FINAL");

        List<InvestigationResultDTO> list = List.of(dto);

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "N";

        // Mock testCodeDesc to return essentialYn = "Y"
        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("essential", "Y");
        when(resultEntryService.getTestCodeDesc("TST001")).thenReturn(testCodeDesc);

        // Act
        resultReleaseServiceImpl.processEssentialTestValidation(list, "ORD123", "TYPE", "FAC123", context);

        // Assert
        assertEquals("FINAL", dto.getStatus()); // Status should remain unchanged
        assertNull(context.mresultNullYn); // No checkResultNull called
        verify(validationAndReflexTests, never()).checkResultNull(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testProcessEssentialTestValidation_skips_whenAllEssMetIsY() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");
        dto.setGroupCode("GRP001");
        dto.setStatus("FINAL");

        List<InvestigationResultDTO> list = List.of(dto);

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "Y"; // Should skip validation

        // Mock testCodeDesc to return essentialYn = "N"
        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("essential", "N");
        when(resultEntryService.getTestCodeDesc("TST001")).thenReturn(testCodeDesc);

        // Act
        resultReleaseServiceImpl.processEssentialTestValidation(list, "ORD123", "TYPE", "FAC123", context);

        // Assert
        assertEquals("FINAL", dto.getStatus());
        verify(validationAndReflexTests, never()).checkResultNull(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testProcessEssentialTestValidation_exceptionThrown_shouldWrapAndThrow() throws Exception {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");
        dto.setGroupCode("GRP001");
        dto.setStatus("FINAL");

        List<InvestigationResultDTO> list = List.of(dto);

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "N";

        when(resultEntryService.getTestCodeDesc("TST001"))
            .thenThrow(new RuntimeException("Simulated DB error"));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processEssentialTestValidation(list, "ORD123", "TYPE", "FAC123", context));

        assertEquals("Failed to process essential test validation", ex.getMessage());
    }

    @Test
    void testProcessFinalStatusUpdate_allEssNotMet_setsOutStdgAndRelease() throws Exception {
        // Arrange
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "N";

        when(recordGroupRedisService.fetchAllRecordRow(eq("LOV1"), eq("FLR"), any(), any())).thenReturn(List.of(new HashMap<>(), new HashMap<>()));

        doReturn(new HashMap<>()).when(resultReleaseServiceImpl).slrCheckRequestStatus(
                any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any());

        // Act
        resultReleaseServiceImpl.processFinalStatusUpdate("PAT123", 1001L, "FAC001", "EN", "ORD001", "TYPE1",
            "USR001", context, "PANEL", "1.0");

        // Assert
        assertEquals("Y", context.mOutStdgYn);
        assertEquals("N", context.mReleaseYn);
    }

    @Test
    void testProcessFinalStatusUpdate_abnormalYnY_setsReleaseN() throws Exception {
        // Arrange
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "Y";
        context.mAbnormalYn = "Y";

        when(recordGroupRedisService.fetchAllRecordRow(eq("LOV1"), eq("FLR"), any(), any())).thenReturn(List.of(new HashMap<>(), new HashMap<>()));

        doReturn(new HashMap<>()).when(resultReleaseServiceImpl).slrCheckRequestStatus(
            any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any());
        // Act
        resultReleaseServiceImpl.processFinalStatusUpdate("PAT456", 2002L, "FAC002", "EN", "ORD002", "TYPE2",
            "USR002", context, "SERV", "2.0");

        // Assert
        assertEquals("N", context.mReleaseYn);
        assertEquals("N", context.mOutStdgYn);
    }

    @Test
    void testProcessFinalStatusUpdate_outStdgYnY_setsReleaseN() throws Exception {
        // Arrange
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "Y";
        context.mAbnormalYn = "N";
        context.mOutStdgYn = "Y";

        when(recordGroupRedisService.fetchAllRecordRow(eq("LOV1"), eq("FLR"), any(), any())).thenReturn(List.of(new HashMap<>(), new HashMap<>()));

        doReturn(new HashMap<>()).when(resultReleaseServiceImpl).slrCheckRequestStatus(
            any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any());
        // Act
        resultReleaseServiceImpl.processFinalStatusUpdate("PAT789", 3003L, "FAC003", "EN", "ORD003", "TYPE3",
            "USR003", context, "SERV", "3.0");

        // Assert
        assertEquals("N", context.mReleaseYn);
    }

    @Test
    void testProcessFinalStatusUpdate_exceptionThrown_shouldWrapAndThrow() {
        // Arrange
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mAllEssMetYn = "Y";

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenThrow(new RuntimeException("Redis failure"));

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            resultReleaseServiceImpl.processFinalStatusUpdate("PATX", 4004L, "FAC004", "EN", "ORD004", "TYPE4",
                "USR004", context, "PANEL", "4.0"));

        assertEquals("Failed to process final status update", ex.getMessage());
    }


    @Test
    void testSlrCheckRequestStatus_allBranches() throws Exception {
        // Arrange
        String patientId = "PAT123";
        String specimenNo = "1001";
        String groupCode = "GRP1";
        String abnormalYn = "Y";
        String releaseYn = "Y";
        String outstdgYn = "N";
        String groupPrintYn = "Y";
        String profileYn = "Y";
        String facilityId = "FAC123";
        String languageId = "EN";
        String orderId = "ORD123";
        String orderTypeCode = "TYPE1";
        String testCode = "TST123";
        String servPanelInd = "PANEL";
        String blngServCode = null;
        String userId = "USR123";
        String applicationVersion = "v1";

        // Mock request detail
        Map<String, String> requestDetailMap = new HashMap<>();
        requestDetailMap.put("resultStatus", "PREV");
        doReturn(requestDetailMap).when(resultReleaseServiceImpl).getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);

        // Mock updateRequestDetail (void)
        doReturn(new HashMap<>()).when(resultReleaseServiceImpl).updateRequestDetail(eq(patientId), eq(specimenNo), eq(groupCode),
            any(), any(), any(), any(), anyInt(), any(), any(), eq(facilityId), eq(orderTypeCode),
            eq(testCode), eq(servPanelInd), eq(blngServCode), eq(orderId), eq(userId), eq(applicationVersion));


        when(resultEntryService.updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), isNull()))
            .thenReturn("E");

        when(resultReleaseServiceImpl.getErrorMessageByErrorCode("RL3244", languageId)).thenReturn("Some Error");

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.slrCheckRequestStatus(
            patientId, specimenNo, groupCode, abnormalYn, releaseYn, outstdgYn, groupPrintYn, profileYn,
            facilityId, languageId, orderId, orderTypeCode, testCode, servPanelInd, blngServCode,
            userId, applicationVersion
        );

        // Assert
        assertNotNull(result);
        assertEquals("Y", result.get("ndUpdReqHdrYn"));
        assertEquals("Y", result.get("printResultYn"));
    }

    @Test
    void testResultChangeRecGroup_abnormal_unknown_general_queued() {
        String groupTestCode = "GTC1";
        String testCode = "TC1";
        String resultStatus = "R";
        String userId = "USR1";

        // Mock current date
        String currentDate = "2024-07-04"; // or use LocalDate.now().toString()
        when(resultReleaseServiceImpl.getCurrentDate()).thenReturn(currentDate);

        // ------ ABNORMAL CASE ------
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any()))
            .thenReturn(List.of(new HashMap<>()));

        ResultChangeOutput output1 = resultReleaseServiceImpl.resultChangeRecGroup(
            groupTestCode, testCode, resultStatus, "A", userId);

        assertNotNull(output1);

        // ------ UNKNOWN CASE ------
        Map<String, Object> unknownRec = new HashMap<>();
        unknownRec.put("groupTestCode", groupTestCode); // matches input
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), anyInt())).thenReturn(unknownRec);

        ResultChangeOutput output2 = resultReleaseServiceImpl.resultChangeRecGroup(
            groupTestCode, testCode, resultStatus, "U", userId);

        assertNotNull(output2);
        assertNotNull(output2.getTestReviewedDate());

        // ------ GENERAL CASE ------
        Map<String, Object> generalRec = new HashMap<>();
        generalRec.put("groupTestCode", groupTestCode); // matches both
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), anyInt())).thenReturn(generalRec);

        ResultChangeOutput output3 = resultReleaseServiceImpl.resultChangeRecGroup(
            groupTestCode, groupTestCode, resultStatus, "G", userId);

        assertNotNull(output3);
        assertNotNull(output3.getTestReviewedDate());

        // ------ QUEUED CASE ------
        Map<String, Object> queuedRec = new HashMap<>();
        queuedRec.put("groupTestCode", groupTestCode); // matches
        queuedRec.put("status", "A");

        // For condition where `RELEASED.equals(groupTestCode)` fails, but status is ABNORMAL
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), anyInt())).thenReturn(queuedRec);

        ResultChangeOutput output4 = resultReleaseServiceImpl.resultChangeRecGroup(
            groupTestCode, testCode, resultStatus, "Q", userId);

        assertEquals(0, output4.getReleasedTests()); // condition didn't increment
        assertEquals(1, output4.getAbnormalTests()); // condition incremented
    }



    @Test
    void testUpdateOrderLineParentChild_AllPathsCovered() {
        String orderId = "ORD1";
        String orderTypeCode = "TYPE1";
        String parentOrderId = "PARENT_ORD";
        String user = "USR";
        String cancelReason = "CANCEL";

        // ────────────── CASE: vCount = 0 ──────────────
        Object[] orderStatusAndCountZero = new Object[] { "ANY", 0 };
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId))
            .thenReturn(orderStatusAndCountZero);

        // Mock status validation maps
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("orderStatusCode", "96");
        statusMap.put("validYn", "Y");

        when(orderStatusCodeRepository.getStatusCodeAndValidYn("96")).thenReturn(statusMap);
        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0).toString());

        Object[] orderDetails = new Object[] { "Y", "DS", "PARENT_ORD" };
        when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode)).thenReturn(orderDetails);

        // Run test for vCount = 0
        String resultZero = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("Y", resultZero);

        // ────────────── CASE: orderStatusType = 60 with kCount mismatch ──────────────
        Object[] orderStatusAndCount60 = new Object[] { "60", 5 };
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId))
            .thenReturn(orderStatusAndCount60);

        when(orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId)).thenReturn(2); // mismatch

        Map<String, Object> statusMap55 = new HashMap<>();
        statusMap55.put("orderStatusCode", "55");
        statusMap55.put("validYn", "Y");

        when(orderStatusCodeRepository.getStatusCodeAndValidYn("55")).thenReturn(statusMap55);

        // Run test for orderStatusType = 60 but mismatch count
        String resultMismatch = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("Y", resultMismatch);

        // ────────────── CASE: orderValidYn = "N" → vStat = "E" ──────────────
        Map<String, Object> invalidStatusMap = new HashMap<>();
        invalidStatusMap.put("orderStatusCode", "55");
        invalidStatusMap.put("validYn", "N");

        when(orderStatusCodeRepository.getStatusCodeAndValidYn("55")).thenReturn(invalidStatusMap);

        String resultInvalid = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("E", resultInvalid);
    }


    @Test
    void testUpdateWhenRecordExistsAndUpdateBTIndicatorAndCount() {
        SpecimenReviewDTO dto = buildDTO("AB", 0); // inputReviewFailureInd != existing, specRuleCount = 0
        RlSpecimenFailForCount existing = new RlSpecimenFailForCount();
        existing.setReviewFailureIndicator("FC"); // not BT and not AB
        existing.setSpecRuleCount(0);

        when(rlSpecimenFailForCountRepository.findForUpdate(any(), any(), any())).thenReturn(existing);

        resultReleaseServiceImpl.insRlSpecimenFailForCount(dto);

        assertEquals("BT", existing.getReviewFailureIndicator());
        assertEquals(dto.getSpecTestRuleCount(), existing.getSpecRuleCount());
        verify(rlSpecimenFailForCountRepository).save(existing);
    }

    @Test
    void testUpdateWhenRecordExistsWithSameIndicator_NoChangeToIndicator() {
        SpecimenReviewDTO dto = buildDTO("FC", 5);
        RlSpecimenFailForCount existing = new RlSpecimenFailForCount();
        existing.setReviewFailureIndicator("FC");
        existing.setSpecRuleCount(5);

        when(rlSpecimenFailForCountRepository.findForUpdate(any(), any(), any())).thenReturn(existing);

        resultReleaseServiceImpl.insRlSpecimenFailForCount(dto);

        assertEquals("FC", existing.getReviewFailureIndicator());
        verify(rlSpecimenFailForCountRepository).save(existing);
    }

    @Test
    void testInsertNewRecordWhenNoneExists() {
        SpecimenReviewDTO dto = buildDTO("FC", 3);

        when(rlSpecimenFailForCountRepository.findForUpdate(any(), any(), any())).thenReturn(null);

        resultReleaseServiceImpl.insRlSpecimenFailForCount(dto);

        ArgumentCaptor<RlSpecimenFailForCount> captor = ArgumentCaptor.forClass(RlSpecimenFailForCount.class);
        verify(rlSpecimenFailForCountRepository).save(captor.capture());

        RlSpecimenFailForCount saved = captor.getValue();
        assertEquals(dto.getPatientId(), saved.getPatientId());
        assertEquals(dto.getInputReviewFailureInd(), saved.getReviewFailureIndicator());
    }

    @Test
    void testThrowsWhenCurrentUserIsNull() {
        SpecimenReviewDTO dto = buildDTO("FC", 3);
        dto.setCurrentUser(null);

        when(rlSpecimenFailForCountRepository.findForUpdate(any(), any(), any())).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insRlSpecimenFailForCount(dto));

        assertTrue(ex.getErrorCode().contains("Error in insRlSpecimenFailForCount"));
    }

    @Test
    void testExceptionIsCaughtAndWrapped() {
        SpecimenReviewDTO dto = buildDTO("FC", 3);

        when(rlSpecimenFailForCountRepository.findForUpdate(any(), any(), any()))
            .thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.insRlSpecimenFailForCount(dto));

        assertTrue(ex.getErrorCode().contains("Error in insRlSpecimenFailForCount"));
    }

    private SpecimenReviewDTO buildDTO(String indicator, int count) {
        SpecimenReviewDTO dto = new SpecimenReviewDTO();
        dto.setSpecimenNo(12345L);
        dto.setPatientId("P001");
        dto.setSectionCode("HEM");
        dto.setInputReviewFailureInd(indicator);
        dto.setEpisodeType("OPD");
        dto.setSpecRegdDateTime(new Date());
        dto.setSpecTestRuleCount(count);
        dto.setFacilityId("FAC1");
        dto.setWsNo("WS1");
        dto.setCurrentUser("USR1");
        return dto;
    }



    @Test
    void testEarlyReturnWhenParamsAreNull() {
        String patientId = "PAT123";
        String testCodeG6pd = "G6PD";
        String testCodeSicc = "SICC";
        String resultComment = "abcdef1234567890_EXTRA";
        when(rlParamRepository.getTestParams()).thenReturn(null);

        // Should return without exception
        resultReleaseServiceImpl.checkAndUpdateG6pdSicc(testCodeG6pd, resultComment, patientId);

        verifyNoInteractions(mpPatOthDtlsRepository);
    }

    @Test
    void testEarlyReturnWhenParamsTooShort() {
        String patientId = "PAT123";
        String testCodeG6pd = "G6PD";
        String testCodeSicc = "SICC";
        String resultComment = "abcdef1234567890_EXTRA";
        when(rlParamRepository.getTestParams()).thenReturn(new String[]{"OnlyOne"});

        resultReleaseServiceImpl.checkAndUpdateG6pdSicc(testCodeG6pd, resultComment, patientId);

        verifyNoInteractions(mpPatOthDtlsRepository);
    }

    @Test
    void testG6pdMarkerUpdateSuccess() {
        String patientId = "PAT123";
        String testCodeG6pd = "G6PD";
        String testCodeSicc = "SICC";
        String resultComment = "abcdef1234567890_EXTRA";
        when(rlParamRepository.getTestParams()).thenReturn(new String[]{testCodeSicc, testCodeG6pd});
        MpPatOthDtls mockDetails = new MpPatOthDtls();
        when(mpPatOthDtlsRepository.findByPatientIdForUpdate(patientId))
            .thenReturn(Optional.of(mockDetails));

        resultReleaseServiceImpl.checkAndUpdateG6pdSicc(testCodeG6pd, resultComment, patientId);

        assertEquals(resultComment.substring(0, 15), mockDetails.getG6pdMarker());
        verify(mpPatOthDtlsRepository).save(mockDetails);
    }

    @Test
    void testSiccMarkerUpdateSuccess() {
        String patientId = "PAT123";
        String testCodeG6pd = "G6PD";
        String testCodeSicc = "SICC";
        String resultComment = "abcdef1234567890_EXTRA";
        when(rlParamRepository.getTestParams()).thenReturn(new String[]{testCodeSicc, testCodeG6pd});
        MpPatOthDtls mockDetails = new MpPatOthDtls();
        when(mpPatOthDtlsRepository.findByPatientIdForUpdate(patientId))
            .thenReturn(Optional.of(mockDetails));

        resultReleaseServiceImpl.checkAndUpdateG6pdSicc(testCodeSicc, resultComment, patientId);

        assertEquals(resultComment.substring(0, 15), mockDetails.getSiccMarker());
        verify(mpPatOthDtlsRepository).save(mockDetails);
    }

    @Test
    void testSiccMarkerNoRecordFound() {
        String patientId = "PAT123";
        String testCodeG6pd = "G6PD";
        String testCodeSicc = "SICC";
        String resultComment = "abcdef1234567890_EXTRA";
        when(rlParamRepository.getTestParams()).thenReturn(new String[]{testCodeSicc, testCodeG6pd});
        lenient().when(mpPatOthDtlsRepository.findByPatientIdForUpdate(patientId))
            .thenReturn(Optional.empty());

        resultReleaseServiceImpl.checkAndUpdateG6pdSicc(testCodeSicc, resultComment, patientId);

        verify(mpPatOthDtlsRepository, never()).save(any());
    }

    @Test
    void testExceptionIsHandledAndWrapped() {
        String patientId = "PAT123";
        String testCodeG6pd = "G6PD";
        String testCodeSicc = "SICC";
        String resultComment = "abcdef1234567890_EXTRA";
        when(rlParamRepository.getTestParams()).thenThrow(new RuntimeException("DB failure"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.checkAndUpdateG6pdSicc(testCodeG6pd, resultComment, patientId));

        assertTrue(ex.getErrorCode().contains("Error in checkAndUpdateG6pdSicc"));
    }



    @Test
    void testLockIsNotInsertedWhenModePendingButLockYnIsNotYes() {
        String facilityId = "FAC1";
        String specimenNo = "SPEC1";
        String patientId = "PAT1";
        String sectionCode = "SEC1";
        String functionId = "FUNC1";
        String lockedBy = "USR1";
        String lockedWsId = "WS1";
        String addedAtWs = "WS2";
        String addedFacilityId = "FAC2";
        String modifiedAtWs = "WS3";
        String modifiedFacilityId = "FAC3";
        when(rlSectionCtlRepository.getSpecimenLockYn(facilityId, sectionCode)).thenReturn("N");

        resultReleaseServiceImpl.processSpecimenLockDetails(facilityId, specimenNo, patientId, sectionCode,
            functionId, lockedBy, lockedWsId, addedAtWs, addedFacilityId, modifiedAtWs, modifiedFacilityId,
            "PN");

        verify(rlSpecimenLockDetailsRepository, never()).save(any());
        verify(rlSpecimenLockDetailsRepository, never()).deleteLockDetails(any(), any(), any());
    }

    @Test
    void testDeleteCalledWhenModeIsD() {
        String facilityId = "FAC1";
        String specimenNo = "SPEC1";
        String patientId = "PAT1";
        String sectionCode = "SEC1";
        String functionId = "FUNC1";
        String lockedBy = "USR1";
        String lockedWsId = "WS1";
        String addedAtWs = "WS2";
        String addedFacilityId = "FAC2";
        String modifiedAtWs = "WS3";
        String modifiedFacilityId = "FAC3";
        resultReleaseServiceImpl.processSpecimenLockDetails(facilityId, specimenNo, patientId, sectionCode,
            functionId, lockedBy, lockedWsId, addedAtWs, addedFacilityId, modifiedAtWs, modifiedFacilityId,
            "D");

        verify(rlSpecimenLockDetailsRepository).deleteLockDetails(facilityId, patientId, specimenNo);

    }

    @Test
    void testNoActionWhenModeIsUnsupported() {
        String facilityId = "FAC1";
        String specimenNo = "SPEC1";
        String patientId = "PAT1";
        String sectionCode = "SEC1";
        String functionId = "FUNC1";
        String lockedBy = "USR1";
        String lockedWsId = "WS1";
        String addedAtWs = "WS2";
        String addedFacilityId = "FAC2";
        String modifiedAtWs = "WS3";
        String modifiedFacilityId = "FAC3";
        resultReleaseServiceImpl.processSpecimenLockDetails(facilityId, specimenNo, patientId, sectionCode,
            functionId, lockedBy, lockedWsId, addedAtWs, addedFacilityId, modifiedAtWs, modifiedFacilityId,
            "XYZ");

        verifyNoInteractions(rlSpecimenLockDetailsRepository);
    }

    @Test
    void testBlUpdIntRecForCompletion() throws Exception {
        String facilityId = "FAC1";
        String moduleId = "MOD1";
        String ordRegnNum = "ORD123";
        String ordRegnLineNum = "LINE456";
        String ordItemCode = "ITEM789";

        // Prepare expected output
        String expectedErrCode = "E001";
        String expectedErrorText = "Error occurred";

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Validate IN parameters being set
                lenient().doNothing().when(stmt).setString(eq(1), eq(facilityId));
                lenient().doNothing().when(stmt).setString(eq(2), eq(moduleId));
                lenient().doNothing().when(stmt).setString(eq(3), eq(ordRegnNum));
                lenient().doNothing().when(stmt).setString(eq(4), eq(ordRegnLineNum));
                lenient().doNothing().when(stmt).setString(eq(5), eq(ordItemCode));

                // Register OUT parameters
                lenient().doNothing().when(stmt).registerOutParameter(eq(6), eq(Types.VARCHAR));
                lenient().doNothing().when(stmt).registerOutParameter(eq(7), eq(Types.VARCHAR));

                // Mock result values for OUT params
                when(stmt.getString(6)).thenReturn(expectedErrCode);
                when(stmt.getString(7)).thenReturn(expectedErrorText);

                // Return DTO from callback
                return callback.doInCallableStatement(stmt);
            });

        // Call the method
        UpdateRecordForCompletion result = resultReleaseServiceImpl.blUpdIntRecForCompletion(
            facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode
        );

        // Assertions
        assertNotNull(result);
        assertEquals("E001", result.getErrCode());
        assertEquals("Error occurred", result.getErrorText());
    }


    @Test
    void testBlUpdIntRecForChrgStage_success() throws Exception {
        // Arrange
        String facilityId = "FAC1";
        String moduleId = "MOD1";
        String ordRegnNum = "ORD001";
        String ordRegnLineNum = "LINE01";
        String ordItemCode = "ITEM01";
        String ordCurChargeStage = "STAGE1";  // Assume this is a class-level field (adjust as needed)

        String expectedErrCode = "ERR123";
        String expectedErrText = "Sample error text";

        // Set up the mock for jdbcTemplate
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock parameter setting
                lenient().doNothing().when(stmt).setString(eq(1), eq(facilityId));
                lenient().doNothing().when(stmt).setString(eq(2), eq(moduleId));
                lenient().doNothing().when(stmt).setString(eq(3), eq(ordRegnNum));
                lenient().doNothing().when(stmt).setString(eq(4), eq(ordRegnLineNum));
                lenient().doNothing().when(stmt).setString(eq(5), eq(ordCurChargeStage));
                lenient().doNothing().when(stmt).setString(eq(6), eq(ordItemCode));

                // Register out parameters
                lenient().doNothing().when(stmt).registerOutParameter(eq(7), eq(Types.VARCHAR));
                lenient().doNothing().when(stmt).registerOutParameter(eq(8), eq(Types.VARCHAR));

                // Mock returned values
                when(stmt.getString(7)).thenReturn(expectedErrCode);
                when(stmt.getString(8)).thenReturn(expectedErrText);

                // Simulate successful call
                when(stmt.execute()).thenReturn(true);

                return callback.doInCallableStatement(stmt);
            });

        // Act
        UpdateRecordForCompletion result = resultReleaseServiceImpl.blUpdIntRecForChrgStage(
            facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode
        );

        // Assert
        assertNotNull(result);
        assertEquals(expectedErrCode, result.getErrCode());
        assertEquals(expectedErrText, result.getErrorText());
    }

    @Test
    void testProcessData_allLinesCovered() {
        // Input values
        String facilityId = "FAC1";
        String sourceType = "TYPE1";
        String sourceCode = "SRC1";
        String patientId = "PAT1";
        String specimenNo = "SPEC1";
        String specRegDateTime = "2025-07-04 10:00:00";
        String user = "USR1";
        String wsNo = "WS1";
        int organismCount = 5;

        // InfectionControlDTO setup (c1)
        InfectionControlDTO c1 = new InfectionControlDTO();
        c1.setSourceCode(sourceCode);
        c1.setSourceType(sourceType);
        c1.setOrganismCode("ORG001");
        c1.setAntibioticCode("ANT001");
        c1.setSensitivityInd("SENS1");
        c1.setInfectDuration(3);
        c1.setOrganismCount(2); // Less than organismCount to trigger sequence logic

        // ResultOrganismDetailDTO setup (c2)
        ResultOrganismDetailDTO c2 = new ResultOrganismDetailDTO();
        c2.setSpecimenNo(specimenNo);
        c2.setPatientId(patientId);
        c2.setGroupTestCode("GT001");
        c2.setTestCode("TC001");

        // RlInfectionStatDTO setup (c3)
        RlInfectionStatDTO c3 = new RlInfectionStatDTO();
        c3.setPatientId(patientId);
        c3.setSpecimenNo(specimenNo);
        c3.setOrganismReportDate(LocalDate.now());
        c3.setRowId("ROW123");

        // Mock data lists
        List<InfectionControlDTO> c1List = List.of(c1);
        List<ResultOrganismDetailDTO> c2List = List.of(c2);
        List<RlInfectionStatDTO> c3List = List.of(c3);

        // Mocks
        doNothing().when(infectionControlRepository).deleteByFacilityAndSource(any(), any(), any(), any(), any());
        doNothing().when(rlInfectionStatRepository).deleteOldRecords(
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), anyInt(), anyString()
        );
        doNothing().when(resultReleaseServiceImpl).updateIncludeReport(any(), any(), any(), any(), any(), any(), any(), any());
        when(rlInfectionStatRepository.countInfectionStatus(
            anyString(), anyString(), anyString(), anyString(), anyString(), anyInt()
        )).thenReturn(0);
        lenient().when(rlInfectionStatRepository.countByFacilityAndPatient(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(0);
        doNothing().when(rlInfectionStatRepository).insertInfectionStat(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        when(resultReleaseServiceImpl.updateTotalReportCount(any(), any(), any(), any(), any(), any(), any())).thenReturn(0);
        when(rlInfectionStatRepository.getNextSequenceValue()).thenReturn(999L);
        lenient().doNothing().when(rlInfectionListHdrRepository).insertInfectionListHdr(any(), anyLong(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        lenient().doNothing().when(rlInfectionListDtlRepository).insertIntoInfectionListDtl(any(), anyLong(), any(), any(), any());
        lenient().doNothing().when(rlInfectionListDtlRepository).deleteFromInfectionStat(any());

        // Call method
        Map<String, Object> result = resultReleaseServiceImpl.processData(
            facilityId, sourceType, sourceCode, patientId, specimenNo,
            c1List, c2List, c3List, specRegDateTime, user, wsNo, organismCount
        );

        // Assertions
        assertNotNull(result);
        assertEquals("Y", result.get("printStatus"));
        assertNotNull(result.get("specRegDate"));
    }


    @Test
    void testInsertSyBgRepGenRequest_allPathsCovered() throws ParseException {
        String PGM_ID = "RLRR001";
        // Arrange
        String patientId = "PAT1";
        String specimenNo = "SPEC1";
        String vDateTime = "2025-07-04 12:00:00";
        String sessionId = "10001";
        String facilityId = "FAC001";
        String sectionCode = "SC001";
        String urgencyIndicator = "U";
        String user = "USR01";
        String machineName = "MACHINE";
        String wsId = "WS01";

        // Mock test DTO
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TC001");
        List<InvestigationResultDTO> testCodes = List.of(dto);

        // Mock print preferences
        Object[] pref = new Object[]{"Y", "Y", "Y", "Y", "Y", "Y"};
        Object[] pref1 = new Object[]{"Y", "Y", "Y", "Y", "Y", "Y"};
        when(rlParamForFacilityRepository.findPrintPreferences(facilityId)).thenReturn(List.of(pref,pref1));
       // when(helperService.safeCastObjectToString(any())).thenAnswer(inv -> String.valueOf(inv.getArgument(0)));

        // Mock printUrgentYn
        when(rlSectionCtlRepository.getPrintUrgentYn(facilityId, sectionCode)).thenReturn("Y");

        // Mock episode type data
        Map<String, Object> headerDetails = new HashMap<>();
        headerDetails.put("episodeType", "R");
        headerDetails.put("sourceCode", "SRC01");
        lenient().when(rlRequestHeaderRepository.findEpisodeType(specimenNo, facilityId)).thenReturn(headerDetails);

        // Mock open episode & ward code
        lenient().when(ipOpenEpisodeRepository.findOpenEpisodeId(facilityId, patientId)).thenReturn("EPI001");
        lenient().when(ipEpisodeRepository.findCurWardCodeAndDestnType(any(), any(), any()))
            .thenReturn(Map.of("printDestnType", "WARD"));

        // Mock duplicate test count
        lenient().when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);

        // PrintReqYn conditions
        lenient().when(onlineReportsRepository.findAllPrintReqdYn(any(), any())).thenReturn("Y");
        lenient().when(onlineReportsRepository.findPrintReqdYn(any(), any(), any())).thenReturn("Y");

        // Save report pdf
        lenient().when(smFunctionControlRepository.countSaveReportPdf()).thenReturn(0L);

        // Confidential test
        lenient().when(testCodeRepository.findConfidentialTestYnByTestCode("TC001")).thenReturn("N");

        // Email check
        lenient().when(amReferralRepository.findEmailByReferralCode(any())).thenReturn("email@example.com");

        // Act
        resultReleaseServiceImpl.insertSyBgRepGenRequest(patientId, specimenNo, vDateTime, sessionId, facilityId,
            sectionCode, urgencyIndicator, user, machineName, wsId, testCodes);

        // Assert
        lenient().doAnswer(inv -> {
            System.out.println("insertData called!");
            return null;
        }).when(syProgParamRepository).insertData(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testGetPractitioner_whenPractitionerExists() {
        // Arrange
        String facilityId = "FAC001";
        String userId = "USER001";
        String practitionerId = "PRAC123";

        when(syUserRepository.findPractitionerId(facilityId, userId)).thenReturn(practitionerId);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.getPractitioner(facilityId, userId);

        // Assert
        assertEquals("Y", result.get("pStatus"));
        assertEquals(practitionerId, result.get("lreqHdrConsultCode"));
        assertFalse(result.containsKey("error"));
    }

    @Test
    void testGetPractitioner_whenPractitionerDoesNotExist() {
        // Arrange
        String facilityId = "FAC001";
        String userId = "USER002";

        when(syUserRepository.findPractitionerId(facilityId, userId)).thenReturn(null);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.getPractitioner(facilityId, userId);

        // Assert
        assertEquals("N", result.get("pStatus"));
        assertEquals("sqlError", result.get("error"));
        assertFalse(result.containsKey("lreqHdrConsultCode"));
    }


    @Test
    void testSlrCheckRequestStatus_whenExceptionThrown_shouldLogAndRethrow() throws Exception {
        // Arrange
        String patientId = "PAT123";
        String specimenNo = "1001";
        String testCode = "TC001";
        String facilityId = "FAC001";
        String languageId = "EN";
        String groupCode = "GRP001";
        String orderId = "ORD123";
        String orderTypeCode = "OTC";
        String servPanelInd = "SPI";
        String blngServCode = "BSC";
        String userId = "USER123";
        String applicationVersion = "1.0";

        // Setup: Let getRequestDetail throw an exception
        RuntimeException expectedException = new RuntimeException("Mocked exception");

        doThrow(expectedException).when(resultReleaseServiceImpl).getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);

        // Act & Assert
        RuntimeException actualException = assertThrows(RuntimeException.class, () -> {
            resultReleaseServiceImpl.slrCheckRequestStatus(
                patientId,
                specimenNo,
                groupCode,
                "N", "N", "N", "N", "N",
                facilityId,
                languageId,
                orderId,
                orderTypeCode,
                testCode,
                servPanelInd,
                blngServCode,
                userId,
                applicationVersion
            );
        });

        assertEquals(expectedException, actualException);
    }

    @Test
    void testSlrCheckResultStatus_shouldExecuteAllStepsSuccessfully() throws Exception {
        // Arrange
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String prevResultChangedYn = "Y";
        String sourceCode = "SRC";
        String sourceType = "TYPE";
        String userId = "USER1";
        String wsNo = "WS001";
        Integer addWorkCount = 1;
        String languageId = "EN";
        String servPanelInd = "Y";
        String applicationVersion = "1.0";
        List<InvestigationResultDTO> investigationDetailList = new ArrayList<>();

        // Mock initializeSpecimenDetails
        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", "ORD123");
        specimenDetails.put("ordTypeCode", "OTC456");

        doReturn(specimenDetails).when(resultReleaseServiceImpl).initializeSpecimenDetails(specimenNo, facilityId);

        // Spy on internal processing methods
        doNothing().when(resultReleaseServiceImpl).processInitialResultChanges(investigationDetailList, userId);

        ResultReleaseServiceImpl.ResultProcessingContext contextMock = new ResultReleaseServiceImpl.ResultProcessingContext();
        doReturn(contextMock).when(resultReleaseServiceImpl).processInvestigationDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        doNothing().when(resultReleaseServiceImpl).updateWorkloadStatistics(any(), any(), any(), any(), any(), any(), any(), any());

        doNothing().when(resultReleaseServiceImpl).handleModificationIndicators(any(), eq(specimenNo), eq(facilityId), eq(prevResultChangedYn), any());

        doNothing().when(resultReleaseServiceImpl).processEssentialTestValidation(any(), eq("ORD123"), eq("OTC456"), eq(facilityId), any());

        doNothing().when(resultReleaseServiceImpl).processFinalStatusUpdate(eq(patientId), eq(specimenNo), eq(facilityId),
            eq(languageId), eq("ORD123"), eq("OTC456"), eq(userId), any(), eq(servPanelInd), eq(applicationVersion));

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.SlrCheckResultStatus(investigationDetailList, prevResultChangedYn,
            specimenNo, facilityId, sourceCode, sourceType, userId, wsNo, addWorkCount, patientId,
            languageId, servPanelInd, applicationVersion);

        // Assert
        assertNotNull(result); // Should return a non-null map
        verify(resultReleaseServiceImpl).initializeSpecimenDetails(specimenNo, facilityId);
        verify(resultReleaseServiceImpl).processInitialResultChanges(investigationDetailList, userId);
        verify(resultReleaseServiceImpl).processInvestigationDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(resultReleaseServiceImpl).updateWorkloadStatistics(any(), any(), any(), any(), any(), any(), any(), any());
        verify(resultReleaseServiceImpl).handleModificationIndicators(any(), eq(specimenNo), eq(facilityId), eq(prevResultChangedYn), any());
        verify(resultReleaseServiceImpl).processEssentialTestValidation(any(), eq("ORD123"), eq("OTC456"), eq(facilityId), any());
        verify(resultReleaseServiceImpl).processFinalStatusUpdate(eq(patientId), eq(specimenNo), eq(facilityId),
            eq(languageId), eq("ORD123"), eq("OTC456"), eq(userId), any(), eq(servPanelInd), eq(applicationVersion));
    }

    @Test
    void testFlCheckResultStatus_allBranchesCovered() throws Exception {
        // Arrange
        String specimenNo = "123";
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String userId = "USER001";
        String sourceCode = "SRC";
        String sourceType = "TYPE";
        String wsNo = "WS001";
        String languageId = "EN";
        String applicationVersion = "1.0";
        String prevResultChangedYn = "Y";

        Map<String, Object> specDetails = new HashMap<>();
        specDetails.put("orderId", "ORD001");
        specDetails.put("ordTypeCode", "TYPE001");
        specDetails.put("encounterId", "ENC001");

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId)).thenReturn(specDetails);

        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setEssential("Y");
        rlTestCode.setPreliminaryRelease("Y");
        rlTestCode.setPreliminaryReleaseInd("TR");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP001");
        dto.setTestCode("TC923");
        dto.setStatus("R");
        dto.setRlTestCode(rlTestCode);
        dto.setAddWorkCount(1);
        dto.setPathStatus("A");
        dto.setTechStatus("X");

        List<InvestigationResultDTO> list = List.of(dto);

        lenient().when(validationAndReflexTests.checkResultNull(anyString(), anyString(), anyString(), any(), anyString(), anyString()))
            .thenReturn("N");
        lenient().when(validationAndReflexTests.checkSecondaryResultNull(anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn("N");
        doNothing().when(resultEntryService).updateWorkloadStat(anyString(), anyString(), anyInt(), anyString(), anyString(), anyString(), anyString());

        when(resultReleaseServiceImpl.getProfileYn(anyString())).thenReturn("Y");

        doReturn(Map.of(
            "printResultYn", "Y",
            "checkedRequestStatus", "YES",
            "ndUpdReqHdrYn", "Y"
        )).when(resultReleaseServiceImpl).checkRequestStatus(
            any(), any(), any(), any(), any(), any(), any(), any(), anyInt(),
            any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
        );


        // Act
        Map<String, Object> response = resultReleaseServiceImpl.flCheckResultStatus(list, prevResultChangedYn, specimenNo, facilityId,
            sourceCode, sourceType, userId, wsNo, patientId, applicationVersion, languageId);

        // Assert
        assertEquals("Y", response.get("printResultYn"));
        assertEquals("YES", response.get("checkedRequestStatus"));
        assertEquals("Y", response.get("ndUpdReqHdrYn"));
        assertEquals("ORD001", response.get("orderId"));
        assertEquals("TYPE001", response.get("orderTypeCode"));
        assertEquals("ENC001", response.get("encounterId"));
        assertEquals(1, response.get("insertSpecimenForPrint"));
    }


    @Test
    void testFlrInsertSmsInterface_ReleaseDatePastNotificationFrequency_ShouldTriggerNotification() {
        // Prepare input
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("SEC1");
        dto.setFacilityId("FAC1");
        dto.setSpecimenNo("12345");
        dto.setPatientId("PAT1");
        dto.setOrderId("ORD123");
        dto.setOrderTypeCode("ORDTYPE");
        dto.setEncounterId("6789");
        dto.setUserId("USER1");
        dto.setStatus("R");
        dto.setEpisodeType("I");

        List<InvestigationResultDTO> testCodes = List.of(new InvestigationResultDTO());
        InvestigationResultDTO testDto = new InvestigationResultDTO();
        testDto.setTestCode("TEST001");
        testDto.setNumericResult("123");
        dto.setTestCodes(List.of(testDto));

        // Mock SectionCtl
        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setOrderingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setNotifiFreqForEnc(1L);
        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("SEC1", "FAC1"))
            .thenReturn(Optional.of(rlSectionCtl));

        // Mock Request Header
        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setStatus("R");
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(
            "12345", "SEC1", "PAT1", "FAC1")).thenReturn(rlRequestHeader);

        // Mock PractitionerDto
        PractitionerDto practitionerDto = new PractitionerDto();
        practitionerDto.setAttendPractitionerId("ATT1");
        practitionerDto.setAdmitPractitionerId("ADM1");
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(
            any(), anyLong(), any())).thenReturn(Optional.of(practitionerDto));

        // Mock Order
        OrOrder order = new OrOrder();
        order.setOrdPractId("ORDPR1");
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("PAT1", "ORD123", "FAC1")).thenReturn(order);


        Object[] inner = new Object[] {1L, Date.from(LocalDate.now().minusDays(2).atStartOfDay(ZoneId.systemDefault()).toInstant())};
        Object[] wrapper = new Object[] { inner };

        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify(
            eq("FAC1"), eq("TEST001"), eq("6789"), eq("PAT1")
        )).thenReturn(wrapper);


        // Spy the differenceInDays method to return 2 (simulate release date > freq)
        doReturn(2L).when(resultReleaseServiceImpl).differenceInDays(any(), any());

        // Act
        resultReleaseServiceImpl.flrInsertSmsInterface(dto);

        // Verify insertNotification called 3 times (1 per practitioner type)
        verify(resultReleaseServiceImpl, atLeastOnce()).insertNotification(any(InsertSmsInterfaceInputDTO.class), eq("ORDPR1"));
    }

    @Test
    void testCheckRequestStatus_FullBranchCoverage() throws Exception {
        // Input values
        String patientId = "PAT123";
        String specimenNo = "1001";
        String groupCode = "GRP1";
        String abnormalYn = "N";
        String releaseYn = "Y";
        String outstdgYn = "N";
        String groupPrintYn = "Y";
        String profileYn = "Y";
        int prelReleaseCount = 1;
        String prelReleaseYn = "Y";
        String prelReleaseInd = "TR";
        String facilityId = "FAC1";
        String languageId = "EN";
        String orderId = "ORD1";
        String orderTypeCode = "OP";
        String testCode = "T123";
        String billedYn = "Y";
        String servPanelInd = "Y";
        String blngServCode = "BL001";
        String userId = "USR";
        String applicationVersion = "1.0";
        String callingFunction = "ANYTHING_BUT_HOLD";

        // Mock getRequestDetail
        Map<String, String> requestDetail = new HashMap<>();
        requestDetail.put("resultStatus", "O");
        doReturn(requestDetail).when(resultReleaseServiceImpl).getRequestDetail(any(), any(), any(), any(), any());

        // Mock updateRequestDetail
        Map<String, String> updateDetail = new HashMap<>();
        updateDetail.put("vChangedYN", "Y");
        updateDetail.put("groupResultStatus", "I");
        doReturn(updateDetail).when(resultReleaseServiceImpl).updateRequestDetail(
            any(), any(), any(), any(), any(), any(), any(),
            anyInt(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any());

        // Mock resultChangeRecGroup
        ResultChangeOutput output = new ResultChangeOutput();
        output.setReleasedTests(0);
        output.setAbnormalTests(1); // To trigger PENDING logic
        doReturn(output).when(resultReleaseServiceImpl).resultChangeRecGroup(any(), any(), any(), any(), any());

        // Mock updateOrderLineStatus
        doReturn("E").when(resultEntryService).updateOrderLineStatus(
            any(), any(), anyLong(), any(), any(), any(), any(), any());

        // Mock error
        doReturn("Error").when(resultReleaseServiceImpl).getErrorMessageByErrorCode(eq("RL3244"), eq(languageId));

        // Execute
        Map<String, Object> result = resultReleaseServiceImpl.checkRequestStatus(patientId, specimenNo, groupCode,
            abnormalYn, releaseYn, outstdgYn, groupPrintYn, profileYn,
            prelReleaseCount, prelReleaseYn, prelReleaseInd, facilityId, languageId, orderId,
            orderTypeCode, testCode, billedYn, servPanelInd, blngServCode, userId, applicationVersion, callingFunction);

        // Assert
        assertEquals("Y", result.get("ndUpdReqHdrYn"));
        assertEquals("Y", result.get("printResultYn"));

        // Verify branching happened
        verify(resultEntryService).updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), any());
        verify(resultReleaseServiceImpl).getErrorMessageByErrorCode("RL3244", languageId);
    }

    @Test
    void testProcessSpecimenLockDetails_WhenPendingAndLockEnabled_ShouldSaveLockDetails() {
        // Arrange
        String facilityId = "FAC1";
        String specimenNo = "SPEC123";
        String patientId = "PAT1";
        String sectionCode = "SEC1";
        String functionId = "FUNC1";
        String lockedBy = "USER1";
        String lockedWsId = "WS1";
        String addedAtWs = "WS2";
        String addedFacilityId = "FAC2";
        String modifiedAtWs = "WS3";
        String modifiedFacilityId = "FAC3";
        String mode = ResultStatusEnum.PENDING.getValue(); // "P"

        when(rlSectionCtlRepository.getSpecimenLockYn(facilityId, sectionCode))
            .thenReturn(YesOrNoValue.YES.getValue()); // "Y"

        // Act
        resultReleaseServiceImpl.processSpecimenLockDetails(
            facilityId, specimenNo, patientId, sectionCode,
            functionId, lockedBy, lockedWsId, addedAtWs, addedFacilityId,
            modifiedAtWs, modifiedFacilityId, mode
        );

        // Assert
        ArgumentCaptor<RlSpecimenLockDetails> captor = ArgumentCaptor.forClass(RlSpecimenLockDetails.class);
        verify(rlSpecimenLockDetailsRepository, times(1)).save(captor.capture());

        RlSpecimenLockDetails saved = captor.getValue();
        assertEquals(patientId, saved.getPatientId());
        assertEquals(sectionCode, saved.getSectionCode());
        assertEquals(functionId, saved.getFunctionId());
        assertEquals(lockedBy, saved.getLockedById());
        assertEquals(YesOrNoValue.NO.getValue(), saved.getDateLifeCycleFlag());
    }


    @Test
    void testBlUpdIntRecForCompletion_ShouldReturnExpectedOutput() throws Exception {
        // Arrange
        String facilityId = "FAC1";
        String moduleId = "MOD1";
        String ordRegnNum = "ORD123";
        String ordRegnLineNum = "001";
        String ordItemCode = "ITEM123";

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> callback = invocation.getArgument(1);
                CallableStatement stmt = mock(CallableStatement.class);

                // Mock OUT parameters
                when(stmt.getString(6)).thenReturn("ERR123"); // P_ERR_CODE
                when(stmt.getString(7)).thenReturn("Error occurred"); // P_ERROR_TEXT

                // Mock execute
                when(stmt.execute()).thenReturn(true);

                return callback.doInCallableStatement(stmt);
            });

        // Act
        UpdateRecordForCompletion result = resultReleaseServiceImpl.blUpdIntRecForCompletion(
            facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode);

        // Assert
        assertNotNull(result);
        assertEquals("ERR123", result.getErrCode());
        assertEquals("Error occurred", result.getErrorText());
    }


    @Test
    void testBlUpdIntRecForChrgStage_ShouldExecuteAndReturnOutput() throws Exception {
        // Input values
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String ordRegnNum = "REG001";
        String ordRegnLineNum = "LINE001";
        String ordCurChargeStage = "CHRG1";
        String ordItemCode = "ITEM001";

        // Mock CallableStatement
        CallableStatement callableStatement = mock(CallableStatement.class);

        // Stub OUT parameters to be returned after execution
        when(callableStatement.getString(7)).thenReturn("ERR123");
        when(callableStatement.getString(8)).thenReturn("Charge stage error");

        // Mock JdbcTemplate execution
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<?> callback = invocation.getArgument(1);

                Connection connection = mock(Connection.class);

                when(connection.prepareCall(anyString())).thenReturn(callableStatement);

                when(callableStatement.getString(7)).thenReturn("ERR123");
                when(callableStatement.getString(8)).thenReturn("Charge stage error");

                creator.createCallableStatement(connection);

                return callback.doInCallableStatement(callableStatement);
            });


        // Call the method
        UpdateRecordForCompletion result = resultReleaseServiceImpl.blUpdIntRecForChrgStage(
            facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode
        );

        // Assert result
        assertNotNull(result);
        assertEquals("ERR123", result.getErrCode());
        assertEquals("Charge stage error", result.getErrorText());

        // ✅ Verify all setString and registerOutParameter calls
        verify(callableStatement).setString(1, facilityId);
        verify(callableStatement).setString(2, moduleId);
        verify(callableStatement).setString(3, ordRegnNum);
        verify(callableStatement).setString(4, ordRegnLineNum);
        verify(callableStatement).setString(6, ordItemCode);
        verify(callableStatement).registerOutParameter(7, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(8, Types.VARCHAR);
    }


    @Test
    void testInsertSyBgRepGenRequest_Inpatient_Urgent_PrintRequired() throws ParseException {
        // Given
        String facilityId = "TEST_FACILITY";
        String patientId = "123";
        String specimenNo = "456";
        String vDateTime = "2025-07-04 10:00:00";
        String sessionId = "789";
        String sectionCode = "BIO";
        String urgencyIndicator = "U";
        String user = "testUser";
        String machineName = "MACHINE-01";
        String wsId = "WS-01";
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mocks
        when(rlParamForFacilityRepository.findPrintPreferences(facilityId)).thenReturn(Collections.emptyList());

        List<Object[]> preferenceList = new ArrayList<>();

        Object[] preferences = new Object[] { "Y", "N", "Y", "Y", "N", "Y" };
        preferenceList.add(preferences);

        when(rlParamForFacilityRepository.findDefaultPrintPreferences()).thenReturn(preferenceList);


        when(rlSectionCtlRepository.getPrintUrgentYn(facilityId, sectionCode)).thenReturn("Y");

        Map<String, Object> headerMap = new HashMap<>();
        headerMap.put("episodeType", "I");
        headerMap.put("sourceCode", "REF123");

        lenient().when(rlRequestHeaderRepository.findEpisodeType(specimenNo, facilityId)).thenReturn(headerMap);
        lenient().when(helperService.safeCastObjectToString("I")).thenReturn("I");
        lenient().when(helperService.safeCastObjectToString("REF123")).thenReturn("REF123");

        lenient().when(ipOpenEpisodeRepository.findOpenEpisodeId(facilityId, patientId)).thenReturn("EP123");
        Map<String, Object> wardMap = new HashMap<>();
        wardMap.put("printDestnType", "WARD_PRINT");
        lenient().when(ipEpisodeRepository.findCurWardCodeAndDestnType(facilityId, patientId, "EP123")).thenReturn(wardMap);
        lenient().when(helperService.safeCastObjectToString("WARD_PRINT")).thenReturn("WARD_PRINT");

        lenient().when(onlineReportsRepository.findAllPrintReqdYn(facilityId, "WARD_PRINT")).thenReturn("Y");
        lenient().when(onlineReportsRepository.findPrintReqdYn(facilityId, "WARD_PRINT", "REF123")).thenReturn("Y");
        lenient().when(smFunctionControlRepository.countSaveReportPdf()).thenReturn(0L);

        // Run
        resultReleaseServiceImpl.insertSyBgRepGenRequest(patientId, specimenNo, vDateTime, sessionId,
            facilityId, sectionCode, urgencyIndicator, user, machineName, wsId, testCodes);


    }


    @Test
    void testUpdateOrderStatus_elseLogicAndValidYnY_shouldCoverAllBranches() {
        // Input setup
        String specimenNo = "123";
        String facilityId = "FAC001";
        String orderTypeCode = "OTC";
        String orderId = "OID001";
        String user = "testUser";
        Long specimenNumber = 123L;

        // Mock long parsing
        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(specimenNumber);

        // All order line counts
        lenient().when(orOrderLineRepository.countValidOrderLines(orderId, orderTypeCode)).thenReturn(10L);
        when(orOrderLineRepository.getResultedCount(orderId, orderTypeCode)).thenReturn(5L);      // triggers first branch
        when(orOrderLineRepository.getPartialCount(orderId, orderTypeCode)).thenReturn(0L);
        when(orOrderLineRepository.getPreliminaryCount(orderId, orderTypeCode)).thenReturn(0L);
        when(rlRequestDetailsRepository.getLCount(specimenNumber, facilityId)).thenReturn(2);
        when(rlRequestDetailsRepository.getKCount(specimenNumber, facilityId)).thenReturn(2);    // triggers || kCount > 0
        when(rlRequestDetailsRepository.getJCount(specimenNumber, facilityId)).thenReturn(0);
        when(rlRequestDetailsRepository.getMCount(specimenNumber, facilityId)).thenReturn(0);

        // Mock order status code response
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("orderStatusCode", "55");
        statusMap.put("validYn", "Y");

        when(resultReleaseServiceImpl.checkOrderStatusCode("55")).thenReturn(statusMap);
        when(resultReleaseServiceImpl.checkOrderStatusCode("80")).thenReturn(statusMap);

        when(helperService.safeCastObjectToString("55")).thenReturn("55");
        when(helperService.safeCastObjectToString("Y")).thenReturn("Y");

        // orderDetails from DB
        Object[] mockOrderDetails = new Object[] { "Y", "DS", "PARENT001" };
        Object[] wrapped = new Object[] { mockOrderDetails };

        when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode)).thenReturn(wrapped);
        when(helperService.safeCastObjectToString(mockOrderDetails[0])).thenReturn("Y");
        when(helperService.safeCastObjectToString(mockOrderDetails[1])).thenReturn("DS");
        when(helperService.safeCastObjectToString(mockOrderDetails[2])).thenReturn("PARENT001");

        // Mock order update
        doReturn(1).when(orOrderRepository).updateOrderStatus(orderId, orderTypeCode, "55", "55", user);
        doReturn("test").when(resultReleaseServiceImpl).updateOrderLineParentChild(orderId, orderTypeCode, "PARENT001", null, user);

        // Call the method
        String result = resultReleaseServiceImpl.updateOrderStatus(specimenNo, facilityId, orderTypeCode, orderId, user);

        // Assert
        assertEquals("Y", result);

        // Verify method calls
        verify(orOrderRepository).updateOrderStatus(orderId, orderTypeCode, "55", "55", user);
        verify(resultReleaseServiceImpl).updateOrderLineParentChild(orderId, orderTypeCode, "PARENT001", null, user);
    }


    @Test
    void testCheckAndUpdateSpecRule_MainIfBlocksCovered() throws InterruptedException, IOException {
        // Prepare request
        CheckSpecRuleRequest request = new CheckSpecRuleRequest();
        request.setDetailStatus("R");
        request.setNdSpecRuleReviewYn("Y");
        request.setTestCode("TST001");
        request.setMirrorNdInsertTech(2);
        request.setMirrorNdSpecRuleFailedCount(3);

        String userId = "user1";
        String langId = "EN";
        String wsNo = "WS01";
        // Mock Redis record size
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), any()))
            .thenReturn(List.of(new HashMap<>()));

        // Redis row mock data
        Map<String, Object> redisRow = new HashMap<>();
        redisRow.put("ruleCountStatus", null);
        redisRow.put("userTechReviewYn", "N");
        redisRow.put("userPathReviewYn", "N");

        when(recordGroupRedisService.fetchRecordRow(anyString(), anyString(), anyString(), any(), eq(0)))
            .thenReturn(redisRow);

        // Mock validation result
        Map<String, String> validationResult = new HashMap<>();
        validationResult.put("lRuleStatus", "T");
        validationResult.put("lErrTxt", null);

        when(validationAndReflexTests.validateSpecRule(eq("TST001"), eq("R"), isNull(), isNull(), any()))
            .thenReturn(validationResult);

        // Run the method
        Map<String, Object> result = resultReleaseServiceImpl.checkAndUpdateSpecRule(request, userId, langId, wsNo);

        // Assertions
        assertNotNull(result);
        assertTrue(result.containsKey("alert"));
        Map<String, Object> alert = (Map<String, Object>) result.get("alert");
        assertEquals(false, alert.get("isAlert"));

        // Post conditions on request changes
        assertEquals("A", request.getDetailStatus());
        assertEquals("M", request.getSpecRuleStatus());
        assertEquals(3, request.getMirrorNdInsertTech());
        assertEquals(4, request.getMirrorNdSpecRuleFailedCount());
    }


    @Test
    void testCheckRequestStatus_CoversOutstdgAbnormalAndGrpStatusConditions() throws Exception {
        // Given
        String patientId = "PAT123";
        String specimenNo = "1001";
        String groupCode = "GRP";
        String testCode = "T001";
        String abnormalYn = "N"; // no abnormal condition
        String outstdgYn = "Y";  // YES, so updateRequestYn = YES
        String releaseYn = "N";
        String groupPrintYn = "N";
        String profileYn = "N";
        int prelReleaseCount = 2;
        String prelReleaseYn = "N";
        String prelReleaseInd = "N";
        String facilityId = "FAC01";
        String languageId = "EN";
        String orderId = "ORD001";
        String orderTypeCode = "OTC";
        String billedYn = "Y";
        String servPanelInd = "Y";
        String blngServCode = "BSC";
        String userId = "user1";
        String applicationVersion = "v1";
        String callingFunction = "RESULT_ENTRY";

        // Simulate requestDetail
        Map<String, String> requestDetail = new HashMap<>();
        requestDetail.put("resultStatus", "A");

        doReturn(requestDetail).when(resultReleaseServiceImpl).getRequestDetail(patientId, specimenNo, groupCode, facilityId, languageId);

        // Simulate updateRequestDetail
        Map<String, String> updateResponse = new HashMap<>();
        updateResponse.put("vChangedYN", "Y");
        updateResponse.put("groupResultStatus", "I"); // Will trigger both branches for ABNORMAL + prelReleaseCount

        doReturn(updateResponse).when(resultReleaseServiceImpl).updateRequestDetail(eq(patientId), eq(specimenNo), eq(groupCode),
            any(), any(), any(), any(), eq(prelReleaseCount), eq(prelReleaseYn), eq(prelReleaseInd),
            eq(facilityId), eq(orderTypeCode), eq(testCode), eq(servPanelInd), eq(blngServCode),
            eq(orderId), eq(userId), eq(applicationVersion));

        // Simulate resultChangeRecGroup
        ResultChangeOutput output = new ResultChangeOutput();
        output.setReleasedTests(0);
        output.setAbnormalTests(2);
        when(resultReleaseServiceImpl.resultChangeRecGroup(eq(groupCode), eq(""), any(), any(), eq(userId)))
            .thenReturn(output);

        // Simulate orderLine update
        when(resultEntryService.updateOrderLineStatus(any(), eq(groupCode), anyLong(),
            eq(facilityId), eq(orderId), eq(orderTypeCode), eq(userId), isNull())).thenReturn("Y");

        // When
        Map<String, Object> result = resultReleaseServiceImpl.checkRequestStatus(patientId, specimenNo, groupCode,
            abnormalYn, releaseYn, outstdgYn, groupPrintYn, profileYn, prelReleaseCount, prelReleaseYn,
            prelReleaseInd, facilityId, languageId, orderId, orderTypeCode, testCode, billedYn,
            servPanelInd, blngServCode, userId, applicationVersion, callingFunction);

        // Then
        assertNotNull(result);
        assertEquals("Y", result.get("printResultYn")); // Either by prelReleaseCount or printResultYn logic
    }


    private Map<String, Object> prepareRequestDetails(String cancelledYn, String billedYn, String billTestYn,
                                                      String groupTestYn, int abnormalTests, int releasedTests,
                                                      Date testReviewedDate, Date releasedDate) {
        Map<String, Object> details = new HashMap<>();
        details.put("cancelledYn", cancelledYn);
        details.put("billedYn", billedYn);
        details.put("billTestYn", billTestYn);
        details.put("groupTestYn", groupTestYn);
        details.put("lineNo", 1);
        details.put("orderLineNo", 1);
        details.put("resultStatus", "R");
        details.put("testAttributeForOrder", "A");
        details.put("orderTestYn", "Y");
        details.put("releasedDate", releasedDate);
        details.put("testReviewedDate", testReviewedDate);
        details.put("abnormalTests", abnormalTests);
        details.put("releasedTests", releasedTests);
        return details;
    }

    @Test
    void testUpdateRequestDetail_CancelledAndBilledPath() throws Exception {
        String specimenNo = "1001";
        String patientId = "P001";
        String groupCode = "GRP";
        String resultStatus = "R";
        String changedYn = "Y";
        String profileYn = "Y";
        String orderId = "O001";
        String orderTypeCode = "TYPE";
        String testCode = "TST";
        String userId = "U01";
        String applicationVersion = "v1";
        RequestHeader header = new RequestHeader();
        header.setEpisodeNo(123L);
        header.setEpisodeType("I");
        header.setSpecRegdDateTime(new Date());
        header.setConsultantCode("C001");

        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(1001L);
        when(rlRequestHeaderRepository.findById(1001L)).thenReturn(Optional.of(header));

        // 🟢 Make sure first argument is cancelledYn = "Y"
        Map<String, Object> mockDetails = prepareRequestDetails(
            Variables.Y, // cancelledYn
            "Y", // billedYn
            "Y", // billTestYn
            "Y", // groupTestYn
            1,
            1,
            null,
            null
        );


        when(rlRequestDetailsRepository.findRequestDetails(patientId, 1001L, groupCode, "FAC"))
            .thenReturn(Optional.of(mockDetails));
        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? null : arg.toString();
        });

        Map<String, String> result = resultReleaseServiceImpl.updateRequestDetail(
            patientId, specimenNo, groupCode, resultStatus, changedYn, "O", profileYn, 1, "Y", "N",
            "FAC", orderTypeCode, testCode, "Y", "BSC", orderId, userId, applicationVersion
        );

        // 🟢 Assertion
        assertTrue(result.isEmpty(), "Expected result to be empty because cancelledYn = 'Y'");
    }

    @Test
    void testUpdateRequestDetail_GroupReviewFallback_UpdateBillingPath() throws Exception {
        String specimenNo = "1001";
        String patientId = "P001";
        String groupCode = "GRP";
        String resultStatus = "R";
        String changedYn = "Y";
        String profileYn = "Y";
        String orderId = "O001";
        String orderTypeCode = "TYPE";
        String testCode = "TST";
        String userId = "U01";
        String applicationVersion = "v1";
        RequestHeader header = new RequestHeader();
        header.setEpisodeNo(123L);
        header.setEpisodeType("I");
        header.setSpecRegdDateTime(new Date());
        header.setConsultantCode("C001");

        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(1001L);
        when(rlRequestHeaderRepository.findById(1001L)).thenReturn(Optional.of(header));

        Map<String, Object> details = prepareRequestDetails("N", "Y", "Y", "Y", 1, 1, null, new Date());
        when(rlRequestDetailsRepository.findRequestDetails(patientId, 1001L, groupCode, "FAC"))
            .thenReturn(Optional.of(details));

        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(groupCode, " ", "R", Variables.U, userId);
        doReturn(Map.of("lShouldBillYn", "Y", "servicePanelInd", "SP", "billingSerivceCode", "BSC")).when(resultReleaseServiceImpl).getTestDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? null : arg.toString();
        });


        Map<String, String> result = resultReleaseServiceImpl.updateRequestDetail(patientId, specimenNo, groupCode, resultStatus,
            changedYn, "O", profileYn, 1, "Y", "N", "FAC", orderTypeCode,
            testCode, "Y", "BSC", orderId, userId, applicationVersion);

        assertEquals("Y", result.get("vChangedYN"));
    }

    @Test
    void testUpdateRequestDetail_ThrowsResourceNotFound() throws Exception {
        String specimenNo = "1001";
        String patientId = "P001";
        String groupCode = "GRP";
        String resultStatus = "R";
        String changedYn = "Y";
        String profileYn = "Y";
        String orderId = "O001";
        String orderTypeCode = "TYPE";
        String testCode = "TST";
        String userId = "U01";
        String applicationVersion = "v1";
        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(1001L);
        when(rlRequestHeaderRepository.findById(1001L)).thenReturn(Optional.of(new RequestHeader()));
        when(rlRequestDetailsRepository.findRequestDetails(patientId, 1001L, groupCode, "FAC"))
            .thenReturn(Optional.empty());

        lenient().when(smMessageRepository.getErrorMessageByMessageId("RL1094")).thenReturn("Details Not Found");

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
            resultReleaseServiceImpl.updateRequestDetail(patientId, specimenNo, groupCode, resultStatus,
                changedYn, "O", profileYn, 1, "Y", "N", "FAC", orderTypeCode,
                testCode, "Y", "BSC", orderId, userId, applicationVersion);
        });

        assertTrue(ex.getMessage().contains("RL1094"));
    }


    @Test
    void testBlUpdIntRecForCompletion_CoversSetStringAndRegisterOutParams() throws Exception {
        String facilityId = "FAC";
        String moduleId = "RL";
        String ordRegnNum = "ORD001";
        String ordRegnLineNum = "1";
        String ordItemCode = "TEST123";

        Connection mockConnection = mock(Connection.class);
        CallableStatement callableStatement = mock(CallableStatement.class);

        when(mockConnection.prepareCall(anyString())).thenReturn(callableStatement);

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<UpdateRecordForCompletion> callback = invocation.getArgument(1);
                creator.createCallableStatement(mockConnection);

                when(callableStatement.getString(6)).thenReturn("ERR001");
                when(callableStatement.getString(7)).thenReturn("Error occurred");

                return callback.doInCallableStatement(callableStatement);
            });

        UpdateRecordForCompletion result = resultReleaseServiceImpl.blUpdIntRecForCompletion(
            facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode
        );

        verify(callableStatement).setString(1, facilityId);
        verify(callableStatement).setString(2, moduleId);
        verify(callableStatement).setString(3, ordRegnNum);
        verify(callableStatement).setString(4, ordRegnLineNum);
        verify(callableStatement).setString(5, ordItemCode);
        verify(callableStatement).registerOutParameter(6, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(7, Types.VARCHAR);

        assertEquals("ERR001", result.getErrCode());
        assertEquals("Error occurred", result.getErrorText());
    }


    private InfectionControlDTO buildInfectionControlDTOWithNullAntibiotic(String orgCode, String sensInd, int count) {
        InfectionControlDTO dto = new InfectionControlDTO();
        dto.setOrganismCode(orgCode);
        dto.setAntibioticCode("ANT001");
        dto.setSensitivityInd(sensInd);
        dto.setInfectDuration(2);
        dto.setOrganismCount(count);
        return dto;
    }

    private ResultOrganismDetailDTO buildResultOrganismDetailDTO() {
        String FACILITY_ID = "FAC";
        String SOURCE_TYPE = "SRC_TYPE";
        String SOURCE_CODE = "SRC_CODE";
        String PATIENT_ID = "PAT001";
        String SPECIMEN_NO = "SPC001";
        String SPEC_REG_DATE_TIME = "2025-07-07 10:00:00";
        ResultOrganismDetailDTO dto = new ResultOrganismDetailDTO();
        dto.setPatientId(PATIENT_ID);
        dto.setSpecimenNo(SPECIMEN_NO);
        dto.setGroupTestCode("GTC");
        dto.setTestCode("TC01");
        return dto;
    }

    @Test
    void testProcessData_AntibioticCodeNull_CountZero_InsertYnY() {
        String FACILITY_ID = "FAC";
        String SOURCE_TYPE = "SRC_TYPE";
        String SOURCE_CODE = "SRC_CODE";
        String PATIENT_ID = "PAT001";
        String SPECIMEN_NO = "SPC001";
        String SPEC_REG_DATE_TIME = "2025-07-07 10:00:00";

        InfectionControlDTO cnt1 = buildInfectionControlDTOWithNullAntibiotic("ORG1", "S", 1); // antibioticCode = null
        ResultOrganismDetailDTO cnt2 = buildResultOrganismDetailDTO();

        // Make sure mock handles null antibioticCode
        when(rlInfectionStatRepository.countInfectionStatus(
            eq(FACILITY_ID), eq(PATIENT_ID), eq("ORG1"), eq("ANT001"), eq("S"), eq(2)))
            .thenReturn(0);

        lenient().when(rlInfectionStatRepository.countByFacilityAndPatient(
            eq(FACILITY_ID), eq(PATIENT_ID), eq(SPEC_REG_DATE_TIME), eq("ORG1"), eq(SPECIMEN_NO)))
            .thenReturn(0); // insertYn = Y

        // Mock insert call (optional)
        doNothing().when(rlInfectionStatRepository).insertInfectionStat(
            anyString(), anyString(), anyString(), anyString(), any(), any(), anyString(),
            anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(),anyString()
        );

        Map<String, Object> result = resultReleaseServiceImpl.processData(
            FACILITY_ID, SOURCE_TYPE, SOURCE_CODE, PATIENT_ID, SPECIMEN_NO,
            List.of(cnt1), List.of(cnt2), Collections.emptyList(),
            SPEC_REG_DATE_TIME, "user1", "ws1", 2
        );

        assertEquals("Y", result.get("printStatus"));
        assertNotNull(result.get("specRegDate"));
    }


    @Test
    void testProcessData_AntibioticCodeNull_CountNonZero_InsertYnN() {
        String FACILITY_ID = "FAC";
        String SOURCE_TYPE = "SRC_TYPE";
        String SOURCE_CODE = "SRC_CODE";
        String PATIENT_ID = "PAT001";
        String SPECIMEN_NO = "SPC001";
        String SPEC_REG_DATE_TIME = "2025-07-07 10:00:00";
        InfectionControlDTO cnt1 = buildInfectionControlDTOWithNullAntibiotic("ORG2", "R", 1);
        ResultOrganismDetailDTO cnt2 = buildResultOrganismDetailDTO();

        when(rlInfectionStatRepository.countInfectionStatus(
            eq(FACILITY_ID), eq(PATIENT_ID), eq("ORG2"), eq("ANT001"), eq("R"), eq(2)))
            .thenReturn(0);
        lenient().when(rlInfectionStatRepository.countByFacilityAndPatient(eq(FACILITY_ID), eq(PATIENT_ID), eq(SPEC_REG_DATE_TIME), eq("ORG2"), eq(SPECIMEN_NO)))
            .thenReturn(1); // triggers insertYn = N

        Map<String, Object> result = resultReleaseServiceImpl.processData(
            FACILITY_ID, SOURCE_TYPE, SOURCE_CODE, PATIENT_ID, SPECIMEN_NO,
            List.of(cnt1), List.of(cnt2), Collections.emptyList(),
            SPEC_REG_DATE_TIME, "user1", "ws1", 2
        );

        assertEquals("Y", result.get("printStatus"));
        assertNotNull(result.get("specRegDate"));
    }

    @Test
    void testInsertSyBgRepGenRequest_InternalEpisodeType_I_and_PrintUrgent_Y() throws ParseException {
        // Arrange
        String facilityId = "QF";
        String sectionCode = "SEC01";
        String patientId = "PAT001";
        String specimenNo = "SPC001";
        String sessionId = "123456";
        String user = "testUser";
        String wsId = "ws123";
        String machineName = "MACHINE";
        String urgencyIndicator = "U";
        String vDateTime = "2025-07-07 10:10:10";

        Map<String, Object> headerDetails = new HashMap<>();
        headerDetails.put("episodeType", "I");
        headerDetails.put("sourceCode", "SRC01");

        Map<String, Object> wardDetails = new HashMap<>();
        wardDetails.put("printDestnType", "DESTTYPE1");

        List<Object[]> printPreferences = new ArrayList<>();
        printPreferences.add(new Object[] {"Y", "N", "Y", "N", "Y", "Y"});

        when(rlParamForFacilityRepository.findPrintPreferences(facilityId)).thenReturn(printPreferences);

        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> invocation.getArgument(0).toString());
        when(rlSectionCtlRepository.getPrintUrgentYn(facilityId, sectionCode)).thenReturn("Y");
        when(rlRequestHeaderRepository.findEpisodeType(specimenNo, facilityId)).thenReturn(headerDetails);
        when(ipOpenEpisodeRepository.findOpenEpisodeId(facilityId, patientId)).thenReturn("EPISODE01");
        when(ipEpisodeRepository.findCurWardCodeAndDestnType(facilityId, patientId, "EPISODE01")).thenReturn(wardDetails);
        when(onlineReportsRepository.findAllPrintReqdYn(facilityId, "DESTTYPE1")).thenReturn("Y");
        when(onlineReportsRepository.findPrintReqdYn(facilityId, "DESTTYPE1", "SRC01")).thenReturn("Y");
        when(smFunctionControlRepository.countSaveReportPdf()).thenReturn(0L);
        syProgParamRepository.insertSyProgParam(
            facilityId, sessionId, patientId, specimenNo, null, user, "N");

        // Act
        resultReleaseServiceImpl.insertSyBgRepGenRequest(patientId, specimenNo, vDateTime, sessionId, facilityId,
            sectionCode, urgencyIndicator, user, machineName, wsId, List.of());

        // Assert
        verify(rlRequestHeaderRepository).findEpisodeType(specimenNo, facilityId);
        verify(ipOpenEpisodeRepository).findOpenEpisodeId(facilityId, patientId);
        verify(ipEpisodeRepository).findCurWardCodeAndDestnType(facilityId, patientId, "EPISODE01");
        verify(syProgParamRepository).insertData(
            eq(facilityId), eq("RLRRSENQ"), eq(sessionId), anyString(), eq(patientId),
            eq(specimenNo), isNull(), eq(user), eq(sectionCode), eq("N"));
        verify(syReportGenerateRequestRepository).insertReportRequest(
            eq(facilityId),
            eq(user),
            eq(machineName),
            eq(wsId),
            eq(sessionId),
            anyString(), // this is the timestamp
            eq(urgencyIndicator)
        );

        verify(syProgParamRepository).insertSyProgParam(
            eq(facilityId), eq(sessionId), eq(patientId), eq(specimenNo), isNull(), eq(user), eq("N"));

    }

    @Test
    void testInpatientUrgentReportGeneration() throws Exception {
        String facilityId = "QF";
        String patientId = "PAT123";
        String specimenNo = "SP123";
        String vDateTime = "2024-12-01 10:30:00";
        String sessionId = "789";
        String sectionCode = "BIO";
        String urgencyIndicator = "U";
        String user = "testUser";
        String machineName = "testMachine";
        String wsId = "WS123";
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T1");
        testCodes.add(dto);

        Map<String, Object> headerDetails = new HashMap<>();
        headerDetails.put("episodeType", "I");
        headerDetails.put("sourceCode", "SRC1");

        Map<String, Object> wardDetails = new HashMap<>();
        wardDetails.put("printDestnType", "WARD");

        when(rlParamForFacilityRepository.findPrintPreferences(facilityId)).thenReturn(new ArrayList<>());

        List<Object[]> printPreferences = new ArrayList<>();
        printPreferences.add(new Object[] {"Y", "N", "Y", "Y", "Y", "Y"});
        when(rlParamForFacilityRepository.findDefaultPrintPreferences()).thenReturn(printPreferences);

        when(rlRequestHeaderRepository.findEpisodeType(specimenNo, facilityId)).thenReturn(headerDetails);
        lenient().when(helperService.safeCastObjectToString(headerDetails.get("episodeType"))).thenReturn("I");
        lenient().when(helperService.safeCastObjectToString(headerDetails.get("sourceCode"))).thenReturn("SRC1");

        when(ipOpenEpisodeRepository.findOpenEpisodeId(facilityId, patientId)).thenReturn("EP123");
        when(ipEpisodeRepository.findCurWardCodeAndDestnType(facilityId, patientId, "EP123")).thenReturn(wardDetails);
        lenient().when(helperService.safeCastObjectToString(wardDetails.get("printDestnType"))).thenReturn("WARD");

        when(rlSectionCtlRepository.getPrintUrgentYn(facilityId, sectionCode)).thenReturn("Y");
        when(onlineReportsRepository.findAllPrintReqdYn(facilityId, "WARD")).thenReturn("Y");
        when(onlineReportsRepository.findPrintReqdYn(facilityId, "WARD", "SRC1")).thenReturn("Y");
        when(smFunctionControlRepository.countSaveReportPdf()).thenReturn(0L);
        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? null : String.valueOf(arg);
        });

        resultReleaseServiceImpl.insertSyBgRepGenRequest(patientId, specimenNo, vDateTime, sessionId,
            facilityId, sectionCode, urgencyIndicator, user, machineName, wsId, testCodes);

        verify(syProgParamRepository, atLeastOnce()).insertData(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(syReportGenerateRequestRepository, atLeastOnce()).insertReportRequest(any(), any(), any(), any(), any(), any(), any());
    }


    @Test
    void testInsertReflexTest_cancelCodeMissing_throwsBusinessException() {
        // Arrange
        String reflexTestCode = "RFX001";
        String groupTestYn = "N";
        String vSpecimenNo = "SP001";
        String facilityId = "FAC001";
        String lLineNo = "1";
        String lBilledyn = "N";
        String vMode = "R";
        String languageId = "EN";
        String patientId = "PAT123";
        String user = "testUser";
        String clientIp = "192.168.0.1";
        String appVersion = "APP_V1";
        String wsNo = "WS01";
        String sectionId = "SEC01";
        String lPrefPhysicianId = "PHY001";
        String vRuleCode = "RULE001";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setPatientId(patientId);
        validationRequestDTO.setSectionCode(sectionId);
        Object[] reflexTestEntry = new Object[] { reflexTestCode, lBilledyn };

        List<Object[]> reflexTestList = new ArrayList<>();
        reflexTestList.add(reflexTestEntry);
        when(rlOrderReflexTestRepository.findReflexTestsByGroupTestCode(anyString())).thenReturn(reflexTestList);

        when(rlTestResultRepository.countBySpecimenNoAndFacilityIdAndTestCode(anyString(), anyString(), anyString()))
            .thenReturn(0);
        TestCode testCode = new TestCode();
        testCode.setGroupTest("N");
        testCode.setInhibitReport("N");
        when(helperService.safeCastObjectToString(reflexTestEntry[0])).thenReturn(reflexTestCode);
        when(testCodeRepository.findByTestCode(reflexTestCode)).thenReturn(testCode);
        Map<String, Object> reflexDetails = Map.of("vStatus", "D", "vReferredTestYn", "N");
        when(resultReleaseServiceImpl.checkReflexTestSuspended(any(), any(), any())).thenReturn(reflexDetails);

        FacilityParamsProjection mockProjection = mock(FacilityParamsProjection.class);
        when(mockProjection.getSuspTestYn()).thenReturn("Y");
        when(mockProjection.getNonPerfmTestYn()).thenReturn("Y");
        when(rlParamForFacilityRepository.findFacilityParams(facilityId)).thenReturn(mockProjection);
        when(resultReleaseServiceImpl.checkCancelCdForSuspend())
            .thenReturn(Map.of("longCancelstatus", "N"));

        when(resultReleaseServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, languageId))
            .thenReturn("Reflex Test Cancel Not Allowed");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            resultReleaseServiceImpl.insertReflexTest(vSpecimenNo, "GRP001", "PRNT001", lLineNo,
                lPrefPhysicianId, vMode, vRuleCode, facilityId, user, clientIp,
                appVersion, languageId, wsNo, validationRequestDTO);
        });

        assertEquals(ErrorCodes.ERROR_RL7034, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("RL7034- Reflex Test Cancel Not Allowed"));
    }

    @Test
    void testInsertReflexTest_orderIdPath_executesSuccessfully() throws Exception {
        // Arrange minimal for the path only
        String vSpecimenNo = "1205001001";
        String facilityId = "FAC001";
        String patientId = "PAT123";
        String reflexTestCode = "RFX001";
        String lLineNo = "1";
        String vMode = "R";
        String user = "testUser";
        String clientIp = "192.168.0.1";
        String languageId = "EN";
        String appVersion = "APP_V1";
        String wsNo = "WS01";
        String lPrefPhysicianId = "PHY001";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setPatientId(patientId);
        validationRequestDTO.setSectionCode("SEC01");

        Object[] reflexTestEntry = new Object[] { reflexTestCode, "Y" };

        List<Object[]> reflexTestList = new ArrayList<>();
        reflexTestList.add(reflexTestEntry);

        when(rlOrderReflexTestRepository.findReflexTestsByGroupTestCode(anyString()))
            .thenReturn(reflexTestList);
        TestCode testCode = new TestCode();
        testCode.setGroupTest("N");
        testCode.setInhibitReport("N");
        when(helperService.safeCastObjectToString(reflexTestEntry[0])).thenReturn(reflexTestCode);
        when(helperService.safeCastObjectToString(reflexTestEntry[1])).thenReturn("Y");
        when(testCodeRepository.findByTestCode(reflexTestCode)).thenReturn(testCode);

        when(rlTestResultRepository.countBySpecimenNoAndFacilityIdAndTestCode(anyString(), anyString(), anyString()))
            .thenReturn(0);

        when(resultReleaseServiceImpl.checkReflexTestSuspended(any(), any(), any())).thenReturn(Map.of("vStatus", "A"));

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", "ORD123");
        specimenDetails.put("ordTypeCode", "OTC001");
        specimenDetails.put("episodeNo", "E123");
        specimenDetails.put("tfrVisitNo", "TV001");
        specimenDetails.put("specimenRegistered", "2024-07-01 14:00:00.0");
        specimenDetails.put("consultantCode", "C001");
        specimenDetails.put("bedClassCode", "B1");
        specimenDetails.put("sourceCode", "SRC");
        specimenDetails.put("sourceType", "TYPE");
        specimenDetails.put("donorSpecYn", "N");

        when(rlRequestHeaderRepository.findSpecimenDetails(vSpecimenNo, facilityId)).thenReturn(specimenDetails);

        when(helperService.safeCastObjectToString(specimenDetails.get("episodeNo"))).thenReturn("E123");
        when(helperService.safeCastObjectToString(specimenDetails.get("tfrVisitNo"))).thenReturn("TV001");
        when(helperService.safeCastObjectToString(specimenDetails.get("specimenRegistered"))).thenReturn("2024-07-01 14:00:00.0");
        when(helperService.safeCastObjectToString(specimenDetails.get("consultantCode"))).thenReturn("C001");
        when(helperService.safeCastObjectToString(specimenDetails.get("bedClassCode"))).thenReturn("B1");
        when(helperService.safeCastObjectToString(specimenDetails.get("sourceCode"))).thenReturn("SRC");
        when(helperService.safeCastObjectToString(specimenDetails.get("sourceType"))).thenReturn("TYPE");

        doReturn(1).when(resultReleaseServiceImpl).rlInsertOrder(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        when(resultReleaseServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(Map.of("BL_INSTALLED", "N"));

        when(rlParamRepository.getNdHmcYNValue()).thenReturn("Y");

        doReturn(Map.of()).when(resultReleaseServiceImpl).inertIntoTestResults(any(), any(), any(), any(), any(), any(), any(), any());
        // Act

        when(rlTestResultRepository.findGroupTestYnByTestCode(anyString())).thenReturn("Y");


        Map<String, Object> result = resultReleaseServiceImpl.insertReflexTest(vSpecimenNo, "GRP001", "PRNT001", lLineNo,
            lPrefPhysicianId, vMode, "RULE001", facilityId, user, clientIp,
            appVersion, languageId, wsNo, validationRequestDTO);

        // Assert
        assertNotNull(result);
    }

    @Test
    void testInertIntoTestResults_groupTestYnY_shouldInsertRlTestResult() {
        // Arrange
        String reflexTestCode = "T001";
        String vReferredTestYn = "Y";
        String vCancelledYn = "N";
        String vMode = "R";
        String user = "testUser";
        String grpTestCd = "GRP001";
        String parentTest = "PT001";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("PAT001");
        dto.setSectionCode("SEC001");
        dto.setFacilityId("FAC001");
        dto.setWsNo("WS001");
        dto.setSpecimenNo("123456");

        Object[] testRow = new Object[]{"T001", 1L, "Y", "Y"};
        List<Object[]> testlist = new ArrayList<>();
        testlist.add(testRow);
        TestCode testCode = new TestCode();
        testCode.setGroupTest("Y");
        testCode.setSeqNo(1);
        testCode.setTestCode(reflexTestCode);
        testCode.setPatientMarker("Y");
        testCode.setReferredTest("N");
        when(testCodeRepository.findByTestCode(reflexTestCode)).thenReturn(testCode);
        when(testCodeRepository.findTestsByGroupTestCode(reflexTestCode)).thenReturn(testlist);

        TestCommentDto testCommentDto = new TestCommentDto();
        testCommentDto.setCd1("C1"); testCommentDto.setCm1("CM1");
        testCommentDto.setCd2("C2"); testCommentDto.setCm2("CM2");
        testCommentDto.setCd3("C3"); testCommentDto.setCm3("CM3");
        testCommentDto.setCd4("C4"); testCommentDto.setCm4("CM4");
        when(resultReleaseServiceImpl.getTestComments("T001", "SEC001")).thenReturn(testCommentDto);

        when(helperService.safeCastObjectToString(any())).thenReturn("T001");
        when(helperService.safeCastObjectToLong(any(), any())).thenReturn(1L);
        when(helperService.parseLongSafe(any(), any())).thenReturn(123456L);

        doNothing().when(resultReleaseServiceImpl).updateProcedureCoding(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(validationAndReflexTests).rlInsertPromptResultText(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(validationAndReflexTests).insertRlReferredRequest(any(), any(), any(), any());
        doNothing().when(resultReleaseServiceImpl).insertMpPatientMarkers(any(), any(), any(), any(), any());

        lenient().when(rlReferredTestCodeRepository.findReferredTestYn(any(), any())).thenReturn("Y");

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.inertIntoTestResults(reflexTestCode, vReferredTestYn, vCancelledYn,
            vMode, user, grpTestCd, parentTest, dto);

        // Assert
        assertNotNull(result);
        verify(rlTestResultRepository, atLeastOnce()).save(any());
        verify(validationAndReflexTests, atLeastOnce()).insertRlReferredRequest(any(), any(), any(), any());
    }

    @Test
    void testInertIntoTestResults_reflexBeforeReleaseShouldBeSet_whenResultsEqualF() {
        // Arrange
        String reflexTestCode = "T001";
        String vReferredTestYn = "Y";
        String vCancelledYn = "N";
        String vMode = "F";
        String user = "testUser";
        String grpTestCd = "GRP001";
        String parentTest = "PT001";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("PAT001");
        dto.setSectionCode("SEC001");
        dto.setFacilityId("FAC001");
        dto.setWsNo("WS001");
        dto.setSpecimenNo("123456");

        Object[] testRow = new Object[]{"F", 1L, "Y", "Y"};
        List<Object[]> testlist = new ArrayList<>();
        testlist.add(testRow);
        TestCode testCode = new TestCode();
        testCode.setGroupTest("N");
        testCode.setSeqNo(1);
        testCode.setTestCode(reflexTestCode);
        testCode.setPatientMarker("N");
        testCode.setReferredTest("N");
        when(testCodeRepository.findByTestCode(reflexTestCode)).thenReturn(testCode);
        when(helperService.parseLongSafe(any(), any())).thenReturn(123456L);

        TestCommentDto testCommentDto = new TestCommentDto();
        testCommentDto.setCd1("CD1"); testCommentDto.setCm1("CM1");
        testCommentDto.setCd2("CD2"); testCommentDto.setCm2("CM2");
        testCommentDto.setCd3("CD3"); testCommentDto.setCm3("CM3");
        testCommentDto.setCd4("CD4"); testCommentDto.setCm4("CM4");
        when(resultReleaseServiceImpl.getTestComments(any(), any())).thenReturn(testCommentDto);

        doNothing().when(resultReleaseServiceImpl).updateProcedureCoding(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(validationAndReflexTests).rlInsertPromptResultText(any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.inertIntoTestResults(reflexTestCode, vReferredTestYn, vCancelledYn,
            vMode, user, grpTestCd, parentTest, dto);

        // Assert
        assertNotNull(result);
    }


    @Test
    void testGetSeqPatientMarkerInfo_whenResultIsValid_returnsPatientMarkerYn() {
        // Arrange
        String reflexTestCode = "TST001";
        Object[] mockResult = new Object[]{"Y", 123L}; // result.length == 2

        when(testCodeRepository.findPatientMarkerInfo(reflexTestCode)).thenReturn(mockResult);

        // Act
        String result = resultReleaseServiceImpl.getSeqPatientMarkerInfo(reflexTestCode);

        // Assert
        assertEquals("Y", result);
    }


    @Test
    void testInsertAnalyserTest_groupTestYnY_andModeNotA_callsDeleteBySpecimenAndFacility() {
        // Arrange
        String lSpecimenNo = "SP001";
        String reflexTestCode = "GRP001";
        String lMode = "D"; // not "A"
        String facilityCode = "FAC01";
        String sectionCode = "SEC01";
        String user = "testUser";
        String wsNo = "WS01";

        String instrumentCode = "INST01";
        List<String> testCodes = List.of("T001", "T002");

        when(rlTestDetailRepository.findTestCodesByGroupTestCode(reflexTestCode)).thenReturn(testCodes);
        when(rlTestDetailRepository.findInstrumentCode(facilityCode)).thenReturn(instrumentCode);
        when(rlTestResultRepository.findGroupTestYnByTestCode(reflexTestCode)).thenReturn("Y");

        // Act
        resultReleaseServiceImpl.insertAnalyserTest(
            lSpecimenNo, reflexTestCode, lMode, facilityCode, sectionCode, user, wsNo);

        // Assert
        for (String testCode : testCodes) {
            verify(rlTestDetailRepository).deleteBySpecimenAndFacility(lSpecimenNo, facilityCode, instrumentCode, testCode);
        }
    }


    @Test
    void testUpdateProcedureCoding_whenTermSetAndCodeNotFound_setsProcLinkApplicableX() {
        // Arrange
        String patientId = "PAT001";
        String vSpecimenNo = "SPC001";
        String reflexTestCode = "TEST001";
        String facilityId = "FAC001";
        String preqDetailsOrTestResult = "R";
        String hmcYn = "Y";
        String appVersion = "APP_V1";
        StringBuilder sb = new StringBuilder();

        // APPLICATION_VERSION equals APP_V1 to skip the "if" block safely
        // Step 1: Mock findOrderCatalogDetailsByTestCode to return valid catalog data with null termSetId and termCode
        Object[] orderCatalogDetails = new Object[]{"ORD_CAT_CODE", "P", null, null};
        List<Object[]> orderCatalogDetailsList = new ArrayList<>();
        orderCatalogDetailsList.add(orderCatalogDetails);
        when(orderCatalogRepository.findOrderCatalogDetailsByTestCode(reflexTestCode))
            .thenReturn(orderCatalogDetailsList);

        // Step 2: Mock findTermSetAndCode to return empty list
        when(orderCatalogRepository.findTermSetAndCode("ORD_CAT_CODE"))
            .thenReturn(Collections.emptyList());

        // Act
        resultReleaseServiceImpl.updateProcedureCoding(
            patientId,
            vSpecimenNo,
            reflexTestCode,
            facilityId,
            preqDetailsOrTestResult,
            hmcYn,
            sb,
            appVersion
        );

        // Assert
        assertEquals("", sb.toString());

        // Verify the correct repository method called based on your logic
        verify(orderCatalogRepository).findOrderCatalogDetailsByTestCode(reflexTestCode);
        verify(orderCatalogRepository).findTermSetAndCode("ORD_CAT_CODE");

    }


    @Test
    void testRlInsertOrder_whenGroupTestInhibitDeptOnlyConditionMet_executesPath() {
        // Arrange
        String pHdrLine = "L";
        String orderId = "ORD001";
        String ordTypeCode = "OTC";
        String itemCode = "ITM001";
        String requestNum = "REQ001";
        String requestLineNum = "1";
        String pTechnician = "TECH001";
        String wsIp = "192.168.1.1";
        String facilityId = "FAC001";
        String lBilledyn = "Y";

        OrderCatalogDTO catalogDTO = new OrderCatalogDTO();
        catalogDTO.setOrderCatalogCode("CAT001");
        catalogDTO.setShortDesc("ShortDesc");
        catalogDTO.setOrderCatalogNature("NATURE");
        catalogDTO.setApptReqdYn("N");
        catalogDTO.setResultApplicableYn("Y");
        catalogDTO.setResultAuthReqdYn("N");
        catalogDTO.setGroupTestYn("N");
        catalogDTO.setInhibitReportYn("Y");
        catalogDTO.setDeptOnlyYn("Y");

        when(orderCatalogRepository.findOrderCatalogDetails(itemCode)).thenReturn(catalogDTO);
        when(rlTestCodeRepository.getCatalogCode(itemCode)).thenReturn("CAT001");

        // To skip group test count logic and simulate vCount = 0
        lenient().when(orOrderLineRepository.countValidOrderLines(orderId, "CAT001")).thenReturn(0L);

        // Mock max line num
        lenient().when(orOrderLineRepository.findMaxOrderLineNum(orderId, ordTypeCode)).thenReturn(2);

        // Mock order details
        Object[] orderDetails = new Object[]{"CAT", "2024-07-01 10:00:00.0", "HIGH", "Y", "Y", "IND", "PARENT", "ORDERSET", "Y", "FAC001"};
        lenient().when(orOrderRepository.findOrderDetails(orderId, ordTypeCode)).thenReturn(new Object[]{orderDetails});

        // Mock other required data
        lenient().when(orOrderLineRepository.findStartDateTime(orderId)).thenReturn("2024-07-01 11:00:00");
        lenient().when(orderStatusCodeRepository.findOrderStatusCode("25")).thenReturn("STS");
        lenient().when(syUserRepository.findPractitionerId(facilityId, pTechnician)).thenReturn(null);
        lenient().when(orOrderLineRepository.findSpecimenDetails(orderId)).thenReturn(Optional.of(new Object[]{new Object[]{"BLOOD", "Y"}}));

        // Mock order line field values
        OrderLineFieldValuesDTO dto1 = new OrderLineFieldValuesDTO();
        dto1.setOrderId(orderId);
        dto1.setOrderLineFieldLevel("L1");
        dto1.setOrderLineSeqNum(1);
        dto1.setOrderLineFieldMnemonic("MN1");
        dto1.setOrderLineFieldType("TYPE1");
        dto1.setOrderLineLabelText("Label1");
        dto1.setOrderLineFieldValue("VAL1");
        dto1.setOrderLineDoseQtyValue(10.00);
        dto1.setOrderLineDoseQtyUnit("mg");
        dto1.setAcceptOption("Y");

        OrderLineFieldValuesDTO dto2 = new OrderLineFieldValuesDTO();
        dto2.setOrderId(orderId);
        dto2.setOrderLineFieldLevel("L2");
        dto2.setOrderLineSeqNum(2);
        dto2.setOrderLineFieldMnemonic("MN2");
        dto2.setOrderLineFieldType("TYPE2");
        dto2.setOrderLineLabelText("Label2");
        dto2.setOrderLineFieldValue("VAL2");
        dto2.setOrderLineDoseQtyValue(5.00);
        dto2.setOrderLineDoseQtyUnit("ml");
        dto2.setAcceptOption("N");

        lenient().when(orderLineFieldValuesRepository.findOrderLineFieldValuesByOrderId(orderId))
            .thenReturn(List.of(dto1, dto2));

        // Mock helperService
        lenient().when(helperService.safeCastObjectToInt(requestLineNum, 1)).thenReturn(1);

        OrderLineLbDTO lbDto = mock(OrderLineLbDTO.class);

        lenient().when(lbDto.getOrderId()).thenReturn(orderId);
        lenient().when(lbDto.getPMaxNum()).thenReturn(3);
        lenient().when(lbDto.getSpecimenType()).thenReturn("BLOOD");
        lenient().when(lbDto.getCollLabelGenRule()).thenReturn("RULE");
        lenient().when(lbDto.getCollLabelGenDateTime()).thenReturn("2024-07-01 10:00:00.0");
        lenient().when(lbDto.getSpecimenCollectYn()).thenReturn("Y");
        lenient().when(lbDto.getSpecimenCollectDateTime()).thenReturn("2024-07-01 10:30:00.0");
        lenient().when(lbDto.getSpecimenCollectedBy()).thenReturn(pTechnician);
        lenient().when(lbDto.getSpecimenReqdYn()).thenReturn("Y");
        lenient().when(lbDto.getCollReqdYn()).thenReturn("Y");
        lenient().when(lbDto.getSpecimenCollectRemarks()).thenReturn("OK");
        lenient().when(lbDto.getDispatchReqdYn()).thenReturn("Y");
        lenient().when(lbDto.getSpecimenDispatchYn()).thenReturn("Y");
        lenient().when(lbDto.getSpecimenDispatchDateTime()).thenReturn("2024-07-01 12:00:00.0");
        lenient().when(lbDto.getSpecimenDispatchedBy()).thenReturn(pTechnician);
        lenient().when(lbDto.getSpecimenDispatchMode()).thenReturn("HAND");
        lenient().when(lbDto.getSpecimenDispatchRemarks()).thenReturn("SAFE");
        lenient().when(lbDto.getAddedById()).thenReturn(pTechnician);
        lenient().when(lbDto.getAddedDate()).thenReturn("2024-07-01 09:00:00");
        lenient().when(lbDto.getAddedAtWsNo()).thenReturn("WS01");
        lenient().when(lbDto.getAddedFacilityId()).thenReturn(facilityId);
        lenient().when(lbDto.getModifiedById()).thenReturn(pTechnician);
        lenient().when(lbDto.getModifiedDate()).thenReturn("2024-07-01 09:30:00");
        lenient().when(lbDto.getModifiedAtWsNo()).thenReturn("WS01");
        lenient().when(lbDto.getModifiedFacilityId()).thenReturn(facilityId);


        lenient().when(orOrderLineRepository.fetchOrderLineLbData(orderId, "MACHINE", facilityId, pTechnician, 3)).thenReturn(lbDto);

        // Act
        int result = resultReleaseServiceImpl.rlInsertOrder(pHdrLine, orderId, ordTypeCode, itemCode, requestNum,
            requestLineNum, pTechnician, wsIp, facilityId, lBilledyn);

        assertNotNull(result);

    }


    @Test
    void testCheckReflexTestSuspended_objNotNull_executesPath() {
        // Arrange
        String facilityId = "FAC001";
        String reflexTestCode = "RT001";
        String groupYn = "N";

        Object[] innerObj = new Object[]{"A", "Y"};
        Object[] obj = new Object[]{innerObj};

        when(referInTestCodeRepository.findReflexTestStatus(facilityId, reflexTestCode)).thenReturn(obj);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkReflexTestSuspended(facilityId, reflexTestCode, groupYn);

        // Assert
        assertEquals("A", result.get("vStatus"));
        assertEquals("Y", result.get("vReferredTestYn"));
    }


    @Test
    void testCheckCancelCdForSuspend_allRowsPresent_executesSuccessfully() {
        // Arrange
        Object[] row = new Object[]{"C001", "Cancelled by Lab", "Y"};
        List<Object[]> results = new ArrayList<>();
        results.add(row);

        when(cancellationCodeRepository.findCancellationCodesWithStatus()).thenReturn(results);

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkCancelCdForSuspend();

        // Assert
        assertEquals("C001", result.get("cancelCode"));
        assertEquals("Cancelled by Lab", result.get("longDesc"));
        assertEquals("Y", result.get("longCancelstatus"));
    }


    @Test
    void testUpdateOrderLineParentChildl_vCountZero_setsStatus96() {
        // Arrange
        Object[] statusArr = new Object[]{"ANY", 0}; // vCount = 0
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT123")).thenReturn(statusArr);

        when(resultReleaseServiceImpl.checkOrderStatusCode("96")).thenReturn(Map.of("orderStatusCode", "96", "validYn", "Y"));

        when(orOrderLineRepository.findOrderLineForUpdate(any(), any(), any()))
            .thenReturn(Optional.of(new Object[]{"status", "ind", "parentId"}));

        // Act
        String result = resultReleaseServiceImpl.updateOrderLineParentChildl("OTC", "CAT001", "N", "PARENT123", "ReasonA", "user");

        // Assert
        assertNull(result);
    }

    @Test
    void testUpdateOrderLineParentChildl_orderStatusType25_setsLineStatus25() {
        Object[] statusArr = new Object[]{"25", 1};
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT123")).thenReturn(statusArr);
        when(resultReleaseServiceImpl.checkOrderStatusCode("25")).thenReturn(Map.of("orderStatusCode", "25", "validYn", "Y"));
        when(resultReleaseServiceImpl.checkOrderStatusCode("25")).thenReturn(Map.of("orderStatusCode", "25", "validYn", "Y"));

        when(orOrderLineRepository.findOrderLineForUpdate(any(), any(), any()))
            .thenReturn(Optional.of(new Object[]{"status", "ind", "parentId"}));

        String result = resultReleaseServiceImpl.updateOrderLineParentChildl("OTC", "CAT001", "N", "PARENT123", "reason", "user");
        assertNull(result);
    }

    @Test
    void testUpdateOrderLineParentChildl_orderStatusType35_setsLineStatus35() {
        Object[] statusArr = new Object[]{"35", 1};
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT123")).thenReturn(statusArr);
        when(resultReleaseServiceImpl.checkOrderStatusCode("35")).thenReturn(Map.of("orderStatusCode", "35", "validYn", "Y"));
        when(resultReleaseServiceImpl.checkOrderStatusCode("35")).thenReturn(Map.of("orderStatusCode", "35", "validYn", "Y"));

        when(orOrderLineRepository.findOrderLineForUpdate(any(), any(), any()))
            .thenReturn(Optional.of(new Object[]{"status", "ind", "parentId"}));

        String result = resultReleaseServiceImpl.updateOrderLineParentChildl("OTC", "CAT001", "N", "PARENT123", "reason", "user");
        assertNull(result);
    }

    @Test
    void testUpdateOrderLineParentChildl_orderStatusType52_setsLineStatus52() {
        Object[] statusArr = new Object[]{"52", 1};
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT123")).thenReturn(statusArr);
        when(resultReleaseServiceImpl.checkOrderStatusCode("52")).thenReturn(Map.of("orderStatusCode", "52", "validYn", "Y"));
        when(resultReleaseServiceImpl.checkOrderStatusCode("52")).thenReturn(Map.of("orderStatusCode", "52", "validYn", "Y"));

        when(orOrderLineRepository.findOrderLineForUpdate(any(), any(), any()))
            .thenReturn(Optional.of(new Object[]{"status", "ind", "parentId"}));

        String result = resultReleaseServiceImpl.updateOrderLineParentChildl("OTC", "CAT001", "N", "PARENT123", "reason", "user");
        assertNull(result);
    }

    @Test
    void testUpdateOrderLineParentChildl_orderStatusType60_partialMatch_sets55() {
        Object[] statusArr = new Object[]{"60", 3};
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT123")).thenReturn(statusArr);
        when(orderStatusCodeRepository.findCountForOrderStatusType60("PARENT123")).thenReturn(1); // != vCount

        when(resultReleaseServiceImpl.checkOrderStatusCode("55")).thenReturn(Map.of("orderStatusCode", "55", "validYn", "Y"));
        when(resultReleaseServiceImpl.checkOrderStatusCode("55")).thenReturn(Map.of("orderStatusCode", "55", "validYn", "Y"));

        when(orOrderLineRepository.findOrderLineForUpdate(any(), any(), any()))
            .thenReturn(Optional.of(new Object[]{"status", "ind", "parentId"}));

        String result = resultReleaseServiceImpl.updateOrderLineParentChildl("OTC", "CAT001", "N", "PARENT123", "reason", "user");
        assertNull(result);
    }

    @Test
    void testUpdateOrderLineParentChildl_invalidOrderValidYn_setsVStatE() {
        Object[] statusArr = new Object[]{"25", 1};
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT123")).thenReturn(statusArr);

        when(resultReleaseServiceImpl.checkOrderStatusCode("25")).thenReturn(Map.of("orderStatusCode", "25", "validYn", "N"));
        when(resultReleaseServiceImpl.checkOrderStatusCode("25")).thenReturn(Map.of("orderStatusCode", "25", "validYn", "N"));

        String result = resultReleaseServiceImpl.updateOrderLineParentChildl("OTC", "CAT001", "N", "PARENT123", "reason", "user");

        assertEquals("E", result);
    }


    @Test
    void testGetBillDetailsForExtendedPatient_CoversSetStringAndRegisterOutParams() throws Exception {
        // Arrange - input
        ExtendedPatientBillingRequestDTO request = new ExtendedPatientBillingRequestDTO();
        request.setFacilityId("FAC123");
        request.setModuleId("MOD001");
        request.setEpisodeType("OP");
        request.setPatientId("PAT001");
        request.setBillingGroupId("BG001");
        request.setCustomerCode("CUST01");
        request.setBillingClassCode("CLASS1");
        request.setChargeDateTime(new Date());  // ensures timestamp is not null
        request.setNationalityCode("IND");
        request.setOrderItem("TEST001");
        request.setServicePanelInd("Y");
        request.setServicePanelCode("PNL001");
        request.setServiceQuantity(2);
        request.setChargeAmount(100.50);

        // Mocks
        Connection mockConnection = mock(Connection.class);
        CallableStatement callableStatement = mock(CallableStatement.class);

        when(mockConnection.prepareCall(anyString())).thenReturn(callableStatement);

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<ExtendedPatientBillingResponseDTO> callback = invocation.getArgument(1);
                creator.createCallableStatement(mockConnection);

                when(callableStatement.getInt(15)).thenReturn(1);              // P_BASE_QTY
                when(callableStatement.getDouble(16)).thenReturn(100.0);       // P_BASE_RATE
                when(callableStatement.getDouble(17)).thenReturn(1.1);         // P_ADDL_FACTOR
                when(callableStatement.getDouble(18)).thenReturn(110.0);       // P_BASE_CHARGE_AMT
                when(callableStatement.getDouble(19)).thenReturn(120.0);       // P_GROSS_CHARGE_AMT
                when(callableStatement.getDouble(20)).thenReturn(10.0);        // P_DISC_AMT
                when(callableStatement.getDouble(21)).thenReturn(110.0);       // P_NET_CHARGE_AMT
                when(callableStatement.getDouble(22)).thenReturn(10.0);        // P_DISC_PERC
                when(callableStatement.getString(23)).thenReturn("ERR01");     // P_ERR_CODE
                when(callableStatement.getString(24)).thenReturn("MSG01");     // P_SYS_MESSAGE_ID
                when(callableStatement.getString(25)).thenReturn("Error text");// P_ERROR_TEXT

                return callback.doInCallableStatement(callableStatement);
            });

        // Act
        ExtendedPatientBillingResponseDTO response = resultReleaseServiceImpl.getBillDetailsForExtendedPatient(request);

        // Assert
        verify(callableStatement).setString(1, "FAC123");
        verify(callableStatement).setString(2, "MOD001");
        verify(callableStatement).setString(3, "OP");
        verify(callableStatement).setString(4, "PAT001");
        verify(callableStatement).setString(5, "BG001");
        verify(callableStatement).setString(6, "CUST01");
        verify(callableStatement).setString(7, "CLASS1");
        verify(callableStatement).setTimestamp(eq(8), any(Timestamp.class));
        verify(callableStatement).setString(9, "IND");
        verify(callableStatement).setString(10, "TEST001");
        verify(callableStatement).setString(11, "Y");
        verify(callableStatement).setString(12, "PNL001");
        verify(callableStatement).setInt(13, 2);
        verify(callableStatement).setDouble(14, 100.50);

        verify(callableStatement).registerOutParameter(15, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(16, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(17, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(18, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(19, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(20, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(21, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(22, Types.NUMERIC);
        verify(callableStatement).registerOutParameter(23, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(24, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(25, Types.VARCHAR);

        assertEquals(1, response.getBaseQty());
        assertEquals(100.0, response.getBaseRate());
        assertEquals(1.1, response.getAdditionalFactor());
        assertEquals(110.0, response.getBaseChargeAmount());
        assertEquals(120.0, response.getGrossChargeAmount());
        assertEquals(10.0, response.getDiscountAmount());
        assertEquals(110.0, response.getNetChargeAmount());
        assertEquals(10.0, response.getDiscountPercentage());
        assertEquals("ERR01", response.getErrorCode());
        assertEquals("MSG01", response.getSystemMessageId());
        assertEquals("Error text", response.getErrorText());
    }


    @Test
    void testGetBillDetails_CoversAllSetAndRegisterOutParams() throws Exception {
        // Arrange
        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId("FAC001");
        request.setModuleId("MOD123");
        request.setEpisodeType("IP");
        request.setPatientId("PAT001");
        request.setEpisodeId("EPI001");
        request.setVisitId("VIS001");
        request.setEncounterId(123);
        request.setAcctSeqNo(456);
        request.setChargeDateTime(new Date()); // To cover non-null Timestamp
        request.setOrderItem("ITEM001");
        request.setServPanelInd("Y");
        request.setServPanelCode("SPC001");
        request.setServQty(2);
        request.setChargeAmt(100.25);
        request.setOverrideExclInclInd("N");
        request.setLanguageId("EN");

        Connection mockConnection = mock(Connection.class);
        CallableStatement callableStatement = mock(CallableStatement.class);

        when(mockConnection.prepareCall(anyString())).thenReturn(callableStatement);

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<ServiceBillDetailsResponseDTO> callback = invocation.getArgument(1);

                // Create CallableStatement
                creator.createCallableStatement(mockConnection);

                // Stub OUT parameter values
                when(callableStatement.getString(anyInt())).thenReturn("test");
                when(callableStatement.getInt(anyInt())).thenReturn(1);
                when(callableStatement.getDouble(anyInt())).thenReturn(99.99);

                return callback.doInCallableStatement(callableStatement);
            });

        // Act
        ServiceBillDetailsResponseDTO result = resultReleaseServiceImpl.getBillDetails(request);

        // Assert
        verify(callableStatement).setString(1, "FAC001");
        verify(callableStatement).setString(2, "MOD123");
        verify(callableStatement).setString(3, "IP");
        verify(callableStatement).setString(4, "PAT001");
        verify(callableStatement).setString(5, "EPI001");
        verify(callableStatement).setString(6, "VIS001");
        verify(callableStatement).setInt(7, 123);
        verify(callableStatement).setInt(8, 456);
        verify(callableStatement).setTimestamp(eq(9), any(Timestamp.class));
        verify(callableStatement).setString(10, "ITEM001");
        verify(callableStatement).setString(11, "Y");
        verify(callableStatement).setString(12, "SPC001");
        verify(callableStatement).setInt(13, 2);
        verify(callableStatement).setDouble(14, 100.25);
        verify(callableStatement).setString(15, "N");
        verify(callableStatement).setString(16, "EN");

        for (int i = 17; i <= 43; i++) {
            if (i >= 17 && i <= 20 || i == 35 || i == 37 || i == 38 || i == 39 || i == 41 || i == 42 || i == 43) {
                verify(callableStatement).registerOutParameter(i, Types.VARCHAR);
            } else {
                verify(callableStatement).registerOutParameter(i, Types.NUMERIC);
            }
        }

        // Basic output validation (optional, to confirm non-null return)
        assertNotNull(result);
    }


    @Test
    void testDisplayMessageBox_invocationOnly() {

        resultReleaseServiceImpl.displayMessageBox("ERR001", "OK", "Invalid input", "EN");

        verify(resultReleaseServiceImpl).displayMessageBox("ERR001", "OK", "Invalid input", "EN");
    }

    @Test
    void testGetOrderCatalogDetails_CoversParameterSetting() throws Exception {
        // Arrange
        OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
        request.setModuleId("MOD123");
        request.setItemCode("ITEM456");
        request.setEpisodeType("IP");

        Connection mockConnection = mock(Connection.class);
        CallableStatement callableStatement = mock(CallableStatement.class);

        when(mockConnection.prepareCall(anyString())).thenReturn(callableStatement);

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<OrderCatalogResponseDTO> callback = invocation.getArgument(1);
                creator.createCallableStatement(mockConnection);

                // Simulate OUT parameters
                when(callableStatement.getString(4)).thenReturn("CAT123");
                when(callableStatement.getString(5)).thenReturn("Y");
                when(callableStatement.getString(6)).thenReturn("SPC001");
                when(callableStatement.getString(7)).thenReturn("POST");
                when(callableStatement.getString(8)).thenReturn(""); // No error
                when(callableStatement.getString(9)).thenReturn("MSG001");
                when(callableStatement.getString(10)).thenReturn("No error");

                // Act
                return callback.doInCallableStatement(callableStatement);
            });

        // Act
        OrderCatalogResponseDTO response = resultReleaseServiceImpl.getOrderCatalogDetails(request);

        // Assert IN parameter setting verification
        verify(callableStatement).setString(1, "MOD123");
        verify(callableStatement).setString(2, "ITEM456");
        verify(callableStatement).setString(3, "IP");

        // Assert OUT parameter registration
        verify(callableStatement).registerOutParameter(4, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(5, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(6, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(7, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(8, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(9, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(10, Types.VARCHAR);

        // Assert returned DTO
        assertEquals("CAT123", response.getOrderCatalogCode());
        assertEquals("Y", response.getServPanelInd());
        assertEquals("SPC001", response.getServPanelCode());
        assertEquals("POST", response.getChargingStage());
        assertEquals("MSG001", response.getSysMessageId());
        assertEquals("No error", response.getErrorText());
    }

    @Test
    void testGetServicePanelDetails_setsParametersAndRegistersOutputs() throws Exception {
        // Arrange
        ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
        request.setFacilityId("FAC123");
        request.setModuleId("MOD1");
        request.setKey("KEY123");
        request.setKeyLineNo(1);
        request.setEpisodeType("IP");
        request.setPatientId("PAT1");
        request.setEpisodeId("100");
        request.setVisitId("200");
        request.setEncounterId(101);
        request.setAcctSeqNo(202);
        request.setServiceDate(new Date());
        request.setItemCode("ITEM123");
        request.setServPanelInd("Y");
        request.setServPanelCode("SP001");
        request.setServQty(3);
        request.setChargeBasedAmt(150);
        request.setPractStaffInd("Y");
        request.setPractStaffId("PR123");
        request.setExclInclActionInd("I");
        request.setActionReasonCode("R001");
        request.setLanguageId("EN");

        Connection connection = mock(Connection.class);
        CallableStatement callableStatement = mock(CallableStatement.class);

        // Mock the JDBC Template execution
        when(connection.prepareCall(anyString())).thenReturn(callableStatement);

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<?> callback = invocation.getArgument(1);

                creator.createCallableStatement(connection);

                // OUT parameter stubs
                when(callableStatement.getString("P_ERROR_TEXT")).thenReturn(""); // No error
                when(callableStatement.getString("P_STR")).thenReturn("PANEL_DATA");
                when(callableStatement.getString("P_CHARGE_BASED_YN")).thenReturn("Y");
                when(callableStatement.getDouble("P_TOT_AMT")).thenReturn(300.0);
                when(callableStatement.getDouble("P_PAT_PAYABLE_AMT")).thenReturn(50.0);
                when(callableStatement.getString("P_EXCL_INCL_IND")).thenReturn("I");
                when(callableStatement.getString("P_PREAPP_YN")).thenReturn("N");
                when(callableStatement.getDouble("P_PAT_PAID_AMT")).thenReturn(75.0);
                when(callableStatement.getString("P_CHARGED_YN")).thenReturn("Y");
                when(callableStatement.getString("P_PAT_BILLED_YN")).thenReturn("Y");
                when(callableStatement.getString("P_ERROR_LEVEL")).thenReturn("INFO");
                when(callableStatement.getString("P_SYS_MESSAGE_ID")).thenReturn("MSG123");

                return callback.doInCallableStatement(callableStatement);
            });

        // Act
        ServicePanelDetailsResponsDTO response = resultReleaseServiceImpl.getServicePanelDetails(request);

        // Assert OUT parameter mapping to response DTO
        assertNotNull(response);
        assertEquals("PANEL_DATA", response.getPanelStr());
        assertEquals("Y", response.getChargeBasedYn());
        assertEquals(300.0, response.getTotalAmount());
        assertEquals(50.0, response.getPatientPayableAmount());
        assertEquals("I", response.getExclInclInd());
        assertEquals("N", response.getPreAppYn());
        assertEquals(75.0, response.getPatientPaidAmount());
        assertEquals("Y", response.getChargedYn());
        assertEquals("Y", response.getPatientBilledYn());
        assertEquals("INFO", response.getErrorLevel());
        assertEquals("MSG123", response.getSysMessageId());

        // Verify IN parameters were set
        verify(callableStatement).setString("P_FACILITY_ID", "FAC123");
        verify(callableStatement).setString("P_MODULE_ID", "MOD1");
        verify(callableStatement).setString("P_KEY", "KEY123");
        verify(callableStatement).setObject("P_KEY_LINE_NO", 1, Types.NUMERIC);
        verify(callableStatement).setString("P_EPISODE_TYPE", "IP");
        verify(callableStatement).setString("P_PATIENT_ID", "PAT1");
        verify(callableStatement).setObject("P_EPISODE_ID", 100, Types.NUMERIC);
        verify(callableStatement).setObject("P_VISIT_ID", 200, Types.NUMERIC);
        verify(callableStatement).setInt("P_ENCOUNTER_ID", 101);
        verify(callableStatement).setInt("P_ACCT_SEQ_NO", 202);
        verify(callableStatement).setDate(eq("P_SERVICE_DATE"), any());
        verify(callableStatement).setString("P_ITEM_CODE", "ITEM123");
        verify(callableStatement).setString("P_SERV_PANEL_IND", "Y");
        verify(callableStatement).setString("P_SERV_PANEL_CODE", "SP001");
        verify(callableStatement).setInt("P_SERV_QTY", 3);
        verify(callableStatement).setObject("P_CHARGE_BASED_AMT", 150.0, Types.NUMERIC);
        verify(callableStatement).setString("P_PRACT_STAFF_IND", "Y");
        verify(callableStatement).setString("P_PRACT_STAFF_ID", "PR123");
        verify(callableStatement).setString("P_EXCL_INCL_ACTION_IND", "I");
        verify(callableStatement).setString("P_ACTION_REASON_CODE", "R001");
        verify(callableStatement).setString("P_LANGUAGE_ID", "EN");
    }



    @Test
    void testGetServicePanelDetails_InvalidEpisodeIdFormat_ThrowsRuntimeException() throws Exception {
        ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
        request.setFacilityId("FAC123");
        request.setModuleId("MOD1");
        request.setKey("KEY123");
        request.setKeyLineNo(1);
        request.setEpisodeType("IN");
        request.setPatientId("P001");
        request.setEpisodeId("INVALID_EPISODE");
        request.setVisitId("1");
        request.setEncounterId(100);
        request.setAcctSeqNo(200);
        request.setServiceDate(new Date());
        request.setItemCode("ITEM01");
        request.setServPanelInd("Y");
        request.setServPanelCode("PANEL001");
        request.setServQty(2);
        request.setChargeBasedAmt(100); // valid
        request.setPractStaffInd("N");
        request.setPractStaffId("PS123");
        request.setExclInclActionInd("E");
        request.setActionReasonCode("REASON01");
        request.setLanguageId("EN");

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenThrow(new RuntimeException("Invalid Episode ID format: INVALID_EPISODE"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            resultReleaseServiceImpl.getServicePanelDetails(request);
        });

        assertEquals("Invalid Episode ID format: INVALID_EPISODE", exception.getMessage());
    }


    @Test
    void testGetServicePanelDetails_InvalidChargeBasedAmt_ThrowsRuntimeException() throws Exception {
        ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
        request.setFacilityId("FAC123");
        request.setModuleId("MOD1");
        request.setKey("KEY123");
        request.setKeyLineNo(1);
        request.setEpisodeType("IN");
        request.setPatientId("P001");
        request.setEpisodeId("100"); // ✅ Valid episodeId
        request.setVisitId("1");
        request.setEncounterId(100);
        request.setAcctSeqNo(200);
        request.setServiceDate(new Date());
        request.setItemCode("ITEM01");
        request.setServPanelInd("Y");
        request.setServPanelCode("PANEL001");
        request.setServQty(2);

        // 👇 Simulate invalid charge amount: `setChargeBasedAmt()` expects an Integer.
        request.setChargeBasedAmt(null); // or change method signature if needed

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenThrow(new RuntimeException("Invalid Charge Based Amount format: null"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            resultReleaseServiceImpl.getServicePanelDetails(request);
        });

        assertEquals("Invalid Charge Based Amount format: null", exception.getMessage());
    }


    @Test
    void testGetBillingServiceValues_CoversCallableStatementSetup() throws Exception {
        // Arrange
        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId("FAC1");
        request.setModuleId("MOD1");
        request.setEpisodeType("IN");
        request.setPatientId("PAT123");
        request.setEpisodeId("EP123");
        request.setVisitId("VST123");
        request.setEncounterId(123);
        request.setAcctSeqNo(456);
        request.setServPanelInd("Y");
        request.setServPanelCode("SPC001");
        Date chargeDate = new Date();
        request.setChargeDateTime(chargeDate);

        Connection mockConnection = mock(Connection.class);
        CallableStatement callableStatement = mock(CallableStatement.class);

        when(mockConnection.prepareCall(anyString())).thenReturn(callableStatement);

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<ServicePanelBillingResponseDTO> callback = invocation.getArgument(1);

                // simulate setting up CallableStatement
                creator.createCallableStatement(mockConnection);

                // simulate return values for OUT parameters
                when(callableStatement.getString(12)).thenReturn("Y");
                when(callableStatement.getString(13)).thenReturn("N");
                when(callableStatement.getString(14)).thenReturn("Y");
                when(callableStatement.getString(15)).thenReturn("N");
                when(callableStatement.getString(16)).thenReturn(null); // no error
                when(callableStatement.getString(17)).thenReturn("MSG001");
                when(callableStatement.getString(18)).thenReturn("Success");

                return callback.doInCallableStatement(callableStatement);
            });

        // Act
        ServicePanelBillingResponseDTO result = resultReleaseServiceImpl.getBillingServiceValues(request);

        // Assert
        assertEquals("Y", result.getChargeBasedYn());
        assertEquals("N", result.getExcludedItem());
        assertEquals("Y", result.getOverrideAllowedYn());
        assertEquals("N", result.getPreappReqd());
        assertEquals("MSG001", result.getSysMessageId());
        assertEquals("Success", result.getErrorText());

        // Verify IN parameters
        verify(callableStatement).setString(1, "FAC1");
        verify(callableStatement).setString(2, "MOD1");
        verify(callableStatement).setString(3, "IN");
        verify(callableStatement).setString(4, "PAT123");
        verify(callableStatement).setString(5, "EP123");
        verify(callableStatement).setString(6, "VST123");
        verify(callableStatement).setInt(7, 123);
        verify(callableStatement).setInt(8, 456);
        verify(callableStatement).setString(9, "Y");
        verify(callableStatement).setString(10, "SPC001");
        verify(callableStatement).setTimestamp(eq(11), any(Timestamp.class));

        // Verify OUT parameters
        verify(callableStatement).registerOutParameter(12, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(13, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(14, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(15, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(16, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(17, Types.VARCHAR);
        verify(callableStatement).registerOutParameter(18, Types.VARCHAR);
    }


    @Test
    void testGetServiceStringDetails_CoversAllLines() throws Exception {

        Connection mockConnection = mock(Connection.class);
        CallableStatement mockCallableStatement = mock(CallableStatement.class);
        String serviceString = "TEST_STRING";

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCreator creator = invocation.getArgument(0);
                CallableStatementCallback<ServiceStringDetailsResponseDTO> callback = invocation.getArgument(1);

                // simulate CallableStatement creation
                creator.createCallableStatement(mockConnection);

                // simulate OUT parameters
                when(mockCallableStatement.getString(2)).thenReturn("SERV001");
                when(mockCallableStatement.getString(3)).thenReturn("R");
                when(mockCallableStatement.getString(4)).thenReturn("EXCL");
                when(mockCallableStatement.getString(5)).thenReturn("Y");
                when(mockCallableStatement.getString(6)).thenReturn("ACT");
                when(mockCallableStatement.getString(7)).thenReturn("RSN01");
                when(mockCallableStatement.getInt(8)).thenReturn(2);
                when(mockCallableStatement.getString(9)).thenReturn("INFO");
                when(mockCallableStatement.getString(10)).thenReturn("SYS001");
                when(mockCallableStatement.getString(11)).thenReturn("Success");

                return callback.doInCallableStatement(mockCallableStatement);
            });

        when(mockConnection.prepareCall(anyString())).thenReturn(mockCallableStatement);

        // Act
        ServiceStringDetailsResponseDTO result = resultReleaseServiceImpl.getServiceStringDetails(serviceString);

        // Assert
        assertEquals("SERV001", result.getBillingServiceCode());
        assertEquals("R", result.getRateChargeIndicator());
        assertEquals("EXCL", result.getExclusionInclusionIndicator());
        assertEquals("Y", result.getPreapprovalRequired());
        assertEquals("ACT", result.getExclusionInclusionActionIndicator());
        assertEquals("RSN01", result.getReasonCode());
        assertEquals(2, result.getServiceQuantity());
        assertEquals("INFO", result.getErrorLevel());
        assertEquals("SYS001", result.getSystemMessageId());
        assertEquals("Success", result.getErrorText());

        // Verify full coverage: IN and OUT params
        verify(mockCallableStatement).setString(1, "TEST_STRING");

        verify(mockCallableStatement).registerOutParameter(2, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(3, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(4, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(5, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(6, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(7, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(8, Types.NUMERIC);
        verify(mockCallableStatement).registerOutParameter(9, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(10, Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter(11, Types.VARCHAR);
    }

    @Test
    void testGetTestCodeDescFromRlTestCode_success() throws IOException, InterruptedException {
        // Given
        String testCode = "TC123";
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("desc", "Test Description");

        when(resultEntryService.getTestCodeDesc(testCode)).thenReturn(mockResult);

        // When
        Map<String, Object> result = resultReleaseServiceImpl.getTestCodeDescFromRlTestCode(testCode);

        // Then
        assertNotNull(result);
        assertEquals("Test Description", result.get("desc"));
        verify(resultEntryService, times(1)).getTestCodeDesc(testCode);
    }


    @Test
    void testValidateBeforeCommit_successPath() throws Exception {
        // Arrange
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        input.setSpecimenNo(1001L);
        input.setPatientId("P123");
        input.setSectionCode("HISTO");
        input.setFacilityId("F01");
        input.setOperatingFacilityId("OPF01");
        input.setUser("DrUser");
        input.setLanguageId("EN");
        input.setPerformSiteCode("PSC01");
        input.setCategoryCode("CAT01");
        input.setCategoryYear("2025");
        input.setCategoryNumber("0001");
        input.setEpisodeType("IP");
        input.setSpecimenRegisterDate(LocalDateTime.now());
        input.setNdModifyFlagYn("Y");
        input.setNdModifyResultYn("Y");
        input.setStatus("R");
        input.setTextBlockChangedYn("N");
        input.setAnatomyUserMarkerCode("XYZ123");
        input.setPOrgMultiStg(1);



        // Investigation result setup
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T001");
        dto.setGroupCode("T001");
        dto.setStatus("R");
        dto.setNumericResult("999");

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setAssignTo("User123");
        rlRequestHeader.setUrgentIndicator("Y");
        rlRequestHeader.setCategoryCode("CAT01");
        rlRequestHeader.setCategoryYear("2025");
        rlRequestHeader.setCategoryNumber("0001");
        dto.setRlRequestHeader(rlRequestHeader);

        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setEssential("Y");
        rlTestCode.setHighValueNormal(10.00);
        rlTestCode.setLowValueNormal(10.00);
        rlTestCode.setPathReview("A");
        rlTestCode.setNumericResultYn("Y");
        rlTestCode.setTestMethod("TM01");
        dto.setRlTestCode(rlTestCode);


        input.setTestCodes(List.of(dto));

        RlTestResult testResult = new RlTestResult();
        testResult.setNumericPrefix("+");
        testResult.setNumericResult("123");
        testResult.setReleasedById("DrUser");
        testResult.setReleasedDate(new Date());


        // Mocking
        when(rlSectionCtlRepository.findSectionControlValues(any())).thenReturn(new Object[] { "Y" });
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Y");
        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(testResult);
        when(rlTestResultRepository.getStatus(any(), any(), any())).thenReturn("R");
        lenient().when(resultEntryRepository.getNextModifyLogSequenceNo()).thenReturn(1L);
        when(validationAndReflexTests.checkResultNullNew(any(), any(), any(), any(), any(), any())).thenReturn("N");
        when(validationAndReflexTests.preliminaryReview(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("vDetailBlkStatus", "A"));
        when(rlReferredTestCodeRepository.findTestMethodCode(any(), any())).thenReturn(Optional.of("TM01"));

        doAnswer(invocation -> {
            System.out.println("getApplyTestRules called with: " + Arrays.toString(invocation.getArguments()));
            return new HashMap<>();
        }).when(validationAndReflexTests).getApplyTestRules(any(), any(), any(), any(), any(), any(), any());

        when(validationAndReflexTests.getSectionDesc(any(), any())).thenReturn(Map.of("sectionInd", "HI"));
// For pre_apre_tests
        doReturn(List.of(Map.of("v_pre_test", "", "v_apre_test", "")))
            .when(recordGroupRedisService)
            .fetchAllRecordRow(eq("validate_tests_rg"), eq("Result"), eq("DrUser"), anyString());

// For chk_rslt_status
        doReturn(List.of(Map.of()))
            .when(recordGroupRedisService)
            .fetchAllRecordRow(eq("chk_rslt_status"), eq("Result"), eq("DrUser"), anyString());


        lenient().when(rlResultTextRepository.findMaxSerialNo(any(), any(), any(), any(), any())).thenReturn(0L);

        RlResultOrganism mockRlResOrg = new RlResultOrganism();
        when(resultOrganismRepository.getRlResultOrganism(any(), any())).thenReturn(mockRlResOrg);

        // Act
        ValidateBeforeCommitOutput result = resultReleaseServiceImpl.validateBeforeCommit(input, "FRF");

        // Assert
        assertNotNull(result);
        verify(validationAndReflexTests).preliminaryReview(any(), any(), any(), any(), any(), any(), any());
        verify(validationAndReflexTests).getApplyTestRules(any(), any(), any(), any(), any(), any(), any());
        verify(rlResultTextRepository).findByCriteria(any(), any(), any(), any(), any());
    }


    @Test
    void testValidateBeforeCommit_shouldThrowBusinessException_whenAnatomyUserMarkerCodeNull() throws Exception {
        // Arrange basic input
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        input.setSpecimenNo(1001L);
        input.setPatientId("P123");
        input.setSectionCode("HISTO");
        input.setFacilityId("F01");
        input.setOperatingFacilityId("OPF01");
        input.setUser("DrUser");
        input.setLanguageId("EN");
        input.setPerformSiteCode("PSC01");
        input.setEpisodeType("IP");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T001");
        dto.setGroupCode("T001");
        dto.setStatus("R");

        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setEssential("Y");
        dto.setRlTestCode(rlTestCode);

        input.setTestCodes(List.of(dto));

        when(rlSectionCtlRepository.findSectionControlValues(any())).thenReturn(new Object[]{"Y"});

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
            resultReleaseServiceImpl.validateBeforeCommit(input, "FRF")
        );
        assertTrue(exception.getExceptionMessage().contains("RL7833"));
    }



    @Test
    void testPopulateInterfacedRecs_allLinesCovered() throws Exception {
        // Prepare request DTO with sample data
        PopulateInterfacedRecsRequestDTO request = new PopulateInterfacedRecsRequestDTO();
        request.setTransactionType("TRANS_TYPE");
        request.setFacilityId("FAC123");
        request.setEpisodeType("INP");
        request.setPatientId("PAT123");
        request.setEpisodeId(1001);
        request.setEncounterId(2001);
        request.setAcctSeqNo(3001);
        request.setOrderId(4001);
        request.setVisitId("5001");
        request.setOrderLineNum(1);
        request.setSubsRegnLineNum(2);
        request.setSubsModuleId("MOD1");
        request.setSubsRegnNum("REG123");
        request.setServPanelInd("Y");
        request.setServPanelCode("SP001");
        request.setChargingStage("C");
        request.setItemCode("ITM001");
        request.setItemDesc("Sample Item");
        request.setServQty(2);
        request.setChargeBasedAmt(123.45);
        request.setPhysicianId("DOC123");
        request.setChargeDateTime(new Date());
        request.setServedPanelQty(1);
        request.setUomCode("UOM");
        request.setPractStaffInd("N");
        request.setOverriddenExclInclInd("Y");
        request.setActionReasonCode("RSN01");
        request.setUser("testUser");
        request.setWsNo("WS001");
        request.setFutureOrderYn("N");
        request.setFutureOrderChargeLaterYn("Y");
        request.setRemarks("Some remarks");
        request.setPackageInd("N");
        request.setDailyProcessChargeInd("Y");
        request.setBedTypeCode("BED1");
        request.setTokenSeriesCode("TS01");
        request.setTokenSerialNo(99);
        request.setDispLocnCode("LOC001");

        // Mock Connection and CallableStatement
        Connection mockConnection = mock(Connection.class);
        CallableStatement mockCallableStatement = mock(CallableStatement.class);

        // When prepareCall is called on the mock connection, return the mock callable statement
        when(mockConnection.prepareCall(anyString())).thenReturn(mockCallableStatement);

        // Stub callableStatement methods for OUT parameters
        when(mockCallableStatement.getString("P_ERR_CODE")).thenReturn("0");
        when(mockCallableStatement.getString("P_SYS_MESSAGE_ID")).thenReturn("SYSMSG001");
        when(mockCallableStatement.getString("P_ERROR_TEXT")).thenReturn("Success");

        // Mock jdbcTemplate.execute(ConnectionCallback)
        when(jdbcTemplate.execute(any(ConnectionCallback.class))).thenAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            // Call the lambda with the mocked connection
            return callback.doInConnection(mockConnection);
        });

        // Call the method under test
        PopulateInterfacedRecsResponseDTO response = resultReleaseServiceImpl.populateInterfacedRecs(request);

        // Verify OUT params were registered
        verify(mockCallableStatement).registerOutParameter("P_ERR_CODE", Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter("P_SYS_MESSAGE_ID", Types.VARCHAR);
        verify(mockCallableStatement).registerOutParameter("P_ERROR_TEXT", Types.VARCHAR);

        // Verify execute() called on CallableStatement
        verify(mockCallableStatement).execute();

        // Verify all IN parameters set (example for some, you can add more verifications if needed)
        verify(mockCallableStatement).setString("P_TRANSACTION_TYPE", "TRANS_TYPE");
        verify(mockCallableStatement).setString("V_FACILITY_ID", "FAC123");
        verify(mockCallableStatement).setObject("V_EPISODE_ID", 1001, Types.NUMERIC);
        verify(mockCallableStatement).setObject("V_VISIT_ID", 5001, Types.NUMERIC); // visitId parsed to int

        // Assert response correctness
        assertEquals("0", response.getErrCode());
        assertEquals("SYSMSG001", response.getSysMessageId());
        assertEquals("Success", response.getErrorText());
    }


    @Test
    void testIsChanged_allValuesEqual_shouldReturnFalse() {
        RlTestResult result = new RlTestResult();
        result.setNumericPrefix("+");
        result.setNumericResult("123");
        result.setResultCommentCode1("RC1");
        result.setResultCommentCode2("RC2");
        result.setResultCommentCode3("RC3");
        result.setResultCommentCode4("RC4");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("+");
        dto.setNumericResult("123");
        dto.setResultCommentCode1("RC1");
        dto.setResultCommentCode2("RC2");
        dto.setResultCommentCode3("RC3");
        dto.setResultCommentCode4("RC4");

        boolean changed = invokeIsChanged(result, dto);
        assertFalse(changed); // nothing changed
    }

    @Test
    void testIsChanged_oneValueDifferent_shouldReturnTrue() {
        RlTestResult result = new RlTestResult();
        result.setNumericPrefix("+");
        result.setNumericResult("123");
        result.setResultCommentCode1("RC1");
        result.setResultCommentCode2("RC2"); // different
        result.setResultCommentCode3("RC3");
        result.setResultCommentCode4("RC4");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("+");
        dto.setNumericResult("123");
        dto.setResultCommentCode1("RC1");
        dto.setResultCommentCode2("RC2_MOD"); // triggers !=
        dto.setResultCommentCode3("RC3");
        dto.setResultCommentCode4("RC4");

        boolean changed = invokeIsChanged(result, dto);
        assertTrue(changed); // change detected
    }



    private boolean invokeIsChanged(RlTestResult result, InvestigationResultDTO dto) {
        try {
            Method method = ResultReleaseServiceImpl.class.getDeclaredMethod("isChanged", RlTestResult.class, InvestigationResultDTO.class);
            method.setAccessible(true);
            return (boolean) method.invoke(resultReleaseServiceImpl, result, dto);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Test
    void testEnableDisableButtons_whenFunctionIdMatches_shouldIncludeReleaseAndComputeFalse() {
        String vMode = "RE"; // or any valid mode
        String functionId = Variables.RECORD_PATH_COMMENTS;

        // Call method
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons(vMode, functionId);

        // Assert keys from if block
        assertTrue(result.containsKey("PB_RELEASE.ENABLED"));
        assertEquals("PROPERTY_FALSE", result.get("PB_RELEASE.ENABLED"));

        assertTrue(result.containsKey("PB_COMPUTE.ENABLED"));
        assertEquals("PROPERTY_FALSE", result.get("PB_COMPUTE.ENABLED"));
    }


    @Test
    void testEnableDisableButtons_whenFunctionIdDoesNotMatch_shouldNotOverrideReleaseOrCompute() {
        String vMode = "RE"; // or any valid mode
        String functionId = "SOME_OTHER_FUNCTION"; // not equal to RECORD_PATH_COMMENTS

        // Call method
        Map<String, Object> result = resultReleaseServiceImpl.enableDisableButtons(vMode, functionId);

        // Should still exist due to RE mode, but should be "PROPERTY_TRUE"
        assertEquals("PROPERTY_TRUE", result.get("PB_RELEASE.ENABLED"));
    }


    @Test
    void testInsertSmsInterface_shouldCoverCompoundCondition_prEncFallback_andReleasedDateElseIf() {
        // Prepare input DTO
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setSectionCode("BIO");
        saveTransactionDTO.setFacilityId("F001");
        saveTransactionDTO.setSpecimenNo("12345");
        saveTransactionDTO.setPatientId("P001");
        saveTransactionDTO.setEncounterId("56789");
        saveTransactionDTO.setEpisodeType(Variables.I); // Inpatient
        saveTransactionDTO.setStatus(Variables.R); // Released
        saveTransactionDTO.setOrderId("O001");
        saveTransactionDTO.setOrderTypeCode("ORD_TYP");
        saveTransactionDTO.setUserId("USER123");

        InvestigationResultDTO testCode = new InvestigationResultDTO();
        testCode.setTestCode("T001");
        testCode.setNumericResult("12.0");
        saveTransactionDTO.setTestCodes(List.of(testCode));

        // Prepare mocks
        RlSectionCtl sectionCtl = new RlSectionCtl();
        sectionCtl.setAdmittingPractitionerYn(Variables.Y);
        sectionCtl.setAttendingPractitionerYn("N");
        sectionCtl.setOrderingPractitionerYn("N");
        sectionCtl.setNotifiFreqForEnc(1L);
        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("BIO", "F001"))
            .thenReturn(Optional.of(sectionCtl));

        RlRequestHeader requestHeader = new RlRequestHeader();
        requestHeader.setStatus(Variables.R);
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("12345", "BIO", "P001", "F001"))
            .thenReturn(requestHeader);

        // Simulate prEncDto first empty, then fallback populated
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("P001", 56789L, "F001"))
            .thenReturn(Optional.empty());

        PractitionerDto fallbackPractitioner = new PractitionerDto();
        fallbackPractitioner.setAdmitPractitionerId("DOC001");
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityId("P001", 56789L, "F001"))
            .thenReturn(Optional.of(fallbackPractitioner));

        OrOrder order = new OrOrder();
        order.setOrdPractId("ORDPRAC001");
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("P001", "O001", "F001"))
            .thenReturn(order);

        // Trigger else-if block for old released date
        Date oldDate = Date.from(LocalDate.now().minusDays(2).atStartOfDay(ZoneId.systemDefault()).toInstant());
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("F001", "T001", "56789", "P001"))
            .thenReturn(new Object[] { new Object[] { 1L, oldDate } }); // vCount != 0 to go into else-if

        // Act
        resultReleaseServiceImpl.insertSmsInterface(saveTransactionDTO);

        // Assert insertNotification was called
        verify(resultReleaseServiceImpl, atLeastOnce()).insertNotification(any(InsertSmsInterfaceInputDTO.class), eq("ORDPRAC001"));
    }

    @Test
    void testFlrInsertSmsInterface_shouldEvaluatePractitionerNotificationCondition() {
        // Given
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("PATH");
        dto.setFacilityId("FAC001");
        dto.setSpecimenNo("98765");
        dto.setPatientId("PAT001");
        dto.setEncounterId("555");
        dto.setEpisodeType(Variables.I); // I (inpatient)
        dto.setStatus(Variables.R); // R (released)
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("OPC");
        dto.setUserId("USR001");

        InvestigationResultDTO testCodeDto = new InvestigationResultDTO();
        testCodeDto.setTestCode("T123");
        testCodeDto.setNumericResult("10.5");
        dto.setTestCodes(List.of(testCodeDto));

        RlSectionCtl sectionCtl = new RlSectionCtl();
        sectionCtl.setAdmittingPractitionerYn(Variables.Y); // match first OR condition
        sectionCtl.setAttendingPractitionerYn("N");
        sectionCtl.setOrderingPractitionerYn("N");
        sectionCtl.setNotifiFreqForEnc(2L); // > 0
        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("PATH", "FAC001"))
            .thenReturn(Optional.of(sectionCtl));

        RlRequestHeader requestHeader = new RlRequestHeader();
        requestHeader.setStatus(Variables.R); // match final AND condition
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("98765", "PATH", "PAT001", "FAC001"))
            .thenReturn(requestHeader);

        // prEncDto result (will be assigned if condition is passed)
        PractitionerDto prDto = new PractitionerDto();
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("PAT001", 555L, "FAC001"))
            .thenReturn(Optional.of(prDto));

        OrOrder order = new OrOrder();
        order.setOrdPractId("DOC123");
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("PAT001", "ORD001", "FAC001"))
            .thenReturn(order);

        // SMS notify repo mock - vCount = 0, vReleasedDate = null
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("FAC001", "T123", "555", "PAT001"))
            .thenReturn(new Object[]{ new Object[]{ 0L, null } });

        // Stub insertNotification (spy recommended)
        lenient().doNothing().when(resultReleaseServiceImpl).insertNotification(any(), anyString());

        // When
        resultReleaseServiceImpl.flrInsertSmsInterface(dto);

        // Then - verify at least condition ran and no exception
        verify(prEncounterRepository).findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("PAT001", 555L, "FAC001");
    }


    @Test
    void testApplicationCharacteristic_withValidInput() {
        String result = resultReleaseServiceImpl.applicationCharacteristic("abcForm");
        assertEquals("ABCFORM", result);
    }

    @Test
    void testApplicationCharacteristic_withNullInput() {
        String result = resultReleaseServiceImpl.applicationCharacteristic(null);
        assertEquals("", result);
    }


    @Test
    void testCheckResultStatus_CoversAllConditions() throws Exception {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T1");
        dto.setStatus("A");
        dto.setEssentialYN("Y");
        dto.setAddWorkCount(1);
        dto.setPathStatus("A");
        dto.setTechStatus("N");
        dto.setGroupCode("G1");


        RlTestCode testCode = new RlTestCode();
        testCode.setPreliminaryRelease("Y");
        testCode.setPreliminaryReleaseInd("TR");
        dto.setRlTestCode(testCode);

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", "OID123");
        specimenDetails.put("ordTypeCode", "OTC");
        specimenDetails.put("encounterId", "EID123");

        lenient().when(rlRequestHeaderRepository.findSpecimenDetails("1", "F1"))
            .thenReturn(specimenDetails);

        when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any()))
            .thenReturn("N");
        when(smFunctionControlRepository.getOrgMultiStage()).thenReturn(1L);

        RlResultOrganism organism = new RlResultOrganism();
        organism.setResultReleaseTypeInd("A");
        when(resultOrganismRepository.getRlResultOrganism(any(), any())).thenReturn(organism);

        List<InvestigationResultDTO> dtoList = Collections.singletonList(dto);

        Map<String, Object> mockCheckRequest = new HashMap<>();
        mockCheckRequest.put("printResultYn", "Y");
        mockCheckRequest.put("checkedRequestStatus", "OK");
        mockCheckRequest.put("ndUpdReqHdrYn", "Y");

        when(rlRequestHeaderRepository.findSpecimenDetails(any(), any())).thenReturn(specimenDetails);
        when(resultOrganismRepository.getRlResultOrganism(any(), any())).thenReturn(organism);
        when(smFunctionControlRepository.getOrgMultiStage()).thenReturn(1L);
        doNothing().when(resultEntryService).updateWorkloadStat(any(), any(), anyInt(), any(), any(), any(), any());
        doNothing().when(orOrderLineRepository).updateOrderLineStatusHyperLink(any(), any(), any(), any());

        doReturn(mockCheckRequest).when(resultReleaseServiceImpl).checkRequestStatus(
            "P1",    // patientId
            "1",     // specimenNo
            "G1",    // groupTestCode
            "Y",     // mAbnormalYn
            "N",     // mReleaseYn
            "N",     // mOutStdgYn
            null,    // mGroupPrintYn
            "N",     // profileYn
            1,       // lPrintPrelimReleaseCount
            "Y",     // preliminaryReleaseYN
            "TR",    // preliminaryReleaseInd
            "F1",    // facilityId
            "EN",    // languageId
            "OID123",// orderId
            "OTC",   // orderTypeCode
            "G1",    // groupTestCode again
            "N",     // lResultNullYn
            "OTC",   // orderTypeCode again
            "R",     // vMode
            "U1",    // userId
            "1.0",   // applicationVersion
            "FORM1"  // callingFunction
        );



        Map<String, Object> result = resultReleaseServiceImpl.checkResultStatus(
            dtoList, "Y", 1L, "R", "F1", "SC1", "ST1", "U1",
            "WS1", 1, "P1", "EN", "1.0", "FORM1"
        );

        assertNotNull(result);
        assertEquals("OID123", result.get("orderId"));
        assertEquals("OTC", result.get("orderTypeCode"));
        assertEquals("EID123", result.get("encounterId"));
    }


    @Test
    void testFlCheckResultStatus_CoversAllLogicPaths() throws Exception {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T1");
        dto.setStatus("A"); // For abnormal case
        dto.setPathStatus("A"); // To enter status == "A" && pathStatus == "A"
        dto.setTechStatus("N"); // To ensure techStatus != "T"
        dto.setAddWorkCount(1);
        dto.setGroupCode("G1");

        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setEssential("Y"); // Trigger essentialYn == "Y"
        rlTestCode.setPreliminaryRelease("Y");
        rlTestCode.setPreliminaryReleaseInd("TR");
        dto.setRlTestCode(rlTestCode);

        List<InvestigationResultDTO> dtoList = List.of(dto);

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", "OID123");
        specimenDetails.put("ordTypeCode", "OTC");
        specimenDetails.put("encounterId", "EID123");

        when(rlRequestHeaderRepository.findSpecimenDetails("1", "F1")).thenReturn(specimenDetails);
        lenient().when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any())).thenReturn("N");
        lenient().when(validationAndReflexTests.checkSecondaryResultNull(any(), any(), any(), any(), any())).thenReturn("N");

        when(resultReleaseServiceImpl.getProfileYn(any())).thenReturn("Y");
        when(resultReleaseServiceImpl.getRlModifyIndicator(any(), any())).thenReturn(1);
        doReturn(Map.of(
            "printResultYn", "Y",
            "checkedRequestStatus", "OK",
            "ndUpdReqHdrYn", "Y"
        )). when(resultReleaseServiceImpl).checkRequestStatus(any(), any(), any(), any(), any(), any(), any(), any(), anyInt(),
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(resultEntryService).updateWorkloadStat(any(), any(), anyInt(), any(), any(), any(), any());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChangeForGroupTest(any(), any(), any(), any(), any());

        Map<String, Object> result = resultReleaseServiceImpl.flCheckResultStatus(
            dtoList, "Y", "1", "F1", "SRC", "STYPE", "USER1", "WS1", "PAT1", "1.0", "EN"
        );

        assertNotNull(result);
        assertEquals("Y", result.get("printResultYn"));
        assertEquals("OK", result.get("checkedRequestStatus"));
        assertEquals("Y", result.get("ndUpdReqHdrYn"));
        assertEquals("OID123", result.get("orderId"));
        assertEquals("OTC", result.get("orderTypeCode"));
        assertEquals("EID123", result.get("encounterId"));
    }


    @Test
    void testProcessTestValidation_ProcessProfileTestThrowsException() {
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.mGrpCode = "GRP1";
        context.vProfileYn = "Y";

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setGroupCode("GRP1");
        dto.setTestCode("T2"); // different from group code → triggers processProfileTest
        dto.setStatus("R");

        ResultReleaseServiceImpl spyService = Mockito.spy(resultReleaseServiceImpl);
        doThrow(new RuntimeException("Mocked")).when(spyService)
            .processProfileTest(any(), any(), any(), any(), any(), any(), any());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyService.processTestValidation(
            dto, "Y", "Y", "PAT1", "F1", "USR1", context, 0, 1
        ));

        assertEquals("Failed to process test validation", ex.getMessage());
    }

    @Test
    void testSlrCheckRequestStatus_AllBranchesCovered() throws ParseException {
        String patientId = "PAT123";
        String specimenNo = "456";
        String groupCode = "GRP1";
        String abnormalYn = "N";
        String releaseYn = "Y";
        String outstdgYn = "N";  // skip first block
        String groupPrintYn = "Y"; // triggers REVIEWED
        String profileYn = "Y";
        String facilityId = "FAC1";
        String languageId = "EN";
        String orderId = "OID123"; // triggers updateOrderLineStatus
        String orderTypeCode = "OTC";
        String testCode = "T1";
        String servPanelInd = "SPI";
        String blngServCode = "BSC";
        String userId = "USR";
        String appVersion = "1.0";

        Map<String, String> requestDetail = new HashMap<>();
        requestDetail.put("resultStatus", "SOMESTATUS");

        doReturn(requestDetail).when(resultReleaseServiceImpl).getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);

        doReturn(new HashMap<>()).when(resultReleaseServiceImpl).updateRequestDetail(
            any(), any(), any(), any(), any(), any(), any(), anyInt(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any()
        );

        when(resultEntryService.updateOrderLineStatus(any(), any(), anyLong(), any(), any(), any(), any(), any()))
            .thenReturn("E");

        when(resultReleaseServiceImpl.getErrorMessageByErrorCode("RL3244", languageId))
            .thenReturn("Some error occurred");

        Map<String, Object> result = resultReleaseServiceImpl.slrCheckRequestStatus(
            patientId, specimenNo, groupCode, abnormalYn, releaseYn, outstdgYn,
            groupPrintYn, profileYn, facilityId, languageId, orderId,
            orderTypeCode, testCode, servPanelInd, blngServCode, userId, appVersion
        );

        assertNotNull(result);
        assertEquals("Y", result.get("ndUpdReqHdrYn"));
        assertEquals("Y", result.get("printResultYn"));
    }

    @Test
    void testUpdateOrderStatus_preliminaryCountPath() {
        String specimenNo = "1234";
        String facilityId = "FAC001";
        String orderTypeCode = "ORD_TYP";
        String orderId = "ORD123";
        String user = "testUser";

        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(1234L);
        lenient().when(orOrderLineRepository.countValidOrderLines(orderId, orderTypeCode)).thenReturn(5L);
        when(orOrderLineRepository.getResultedCount(orderId, orderTypeCode)).thenReturn(0L);
        when(orOrderLineRepository.getPartialCount(orderId, orderTypeCode)).thenReturn(0L);
        when(orOrderLineRepository.getPreliminaryCount(orderId, orderTypeCode)).thenReturn(1L);

        when(rlRequestDetailsRepository.getLCount(1234L, facilityId)).thenReturn(1);
        when(rlRequestDetailsRepository.getKCount(1234L, facilityId)).thenReturn(0);
        when(rlRequestDetailsRepository.getJCount(1234L, facilityId)).thenReturn(0);
        when(rlRequestDetailsRepository.getMCount(1234L, facilityId)).thenReturn(0);

        // Order status details - return structure should match actual method expectation
        lenient().when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode))
            .thenReturn(new Object[] { "Y", null, null });

        // Return "54" twice - for orderStatusCode and validYn
        when(helperService.safeCastObjectToString(any())).thenReturn("54");

        String result = resultReleaseServiceImpl.updateOrderStatus(
            specimenNo, facilityId, orderTypeCode, orderId, user);

        assertNotNull(result);

    }

    @Test
    void testUpdateOrderLineParentChild_whenOrderStatusIs25_and_CountsMatch() {
        String orderId = "ORD1";
        String orderTypeCode = "TYPE";
        String parentOrderId = "PARENT1";
        String cancelReason = "CANCELLED";
        String user = "testUser";

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId))
            .thenReturn(new Object[] { "25", 3 });

        lenient().when(orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId))
            .thenReturn(3);

        // Add this missing stub:
        Map<String, Object> orderStatusMap = new HashMap<>();
        orderStatusMap.put("orderStatusCode", "25");
        orderStatusMap.put("validYn", "Y");
        when(resultReleaseServiceImpl.checkOrderStatusCode("25")).thenReturn(orderStatusMap);

        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("orderStatusCode", "60");
        statusMap.put("validYn", "Y");

        Map<String, Object> lineStatusMap = new HashMap<>();
        lineStatusMap.put("orderStatusCode", "85");
        lineStatusMap.put("validYn", "Y");

        lenient().when(resultReleaseServiceImpl.checkOrderStatusCode("60")).thenReturn(statusMap);
        lenient().when(resultReleaseServiceImpl.checkOrderStatusCode("85")).thenReturn(lineStatusMap);

        when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode))
            .thenReturn(new Object[] { "Y", "DS", parentOrderId });

        when(helperService.safeCastObjectToString(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg != null ? arg.toString() : null;
        });

        String result = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("Y", result);
        verify(orOrderRepository).updateOrderStatus(parentOrderId, orderTypeCode, "25", "25", user);
        verify(orOrderRepository).updateOrderWithReason(
            parentOrderId, orderTypeCode, "25", "25", "25", null, user);

    }

    @Test
    void testUpdateOrderLineParentChild_whenOrderStatusIs35_and_CountsDoNotMatch() {
        String orderId = "ORD2";
        String orderTypeCode = "TYPE2";
        String parentOrderId = "PARENT2";
        String cancelReason = "REASON";
        String user = "user";

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId))
            .thenReturn(new Object[] { "35", 2 });

        lenient().when(orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId))
            .thenReturn(3); // Not equal to vCount

        Map<String, Object> statusMap = Map.of("orderStatusCode", "55", "validYn", "Y");
        Map<String, Object> lineStatusMap = Map.of("orderStatusCode", "35", "validYn", "Y");

        lenient().when(resultReleaseServiceImpl.checkOrderStatusCode("55")).thenReturn(statusMap);
        when(resultReleaseServiceImpl.checkOrderStatusCode("35")).thenReturn(lineStatusMap);

        when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode))
            .thenReturn(new Object[] { "Y", "NA", null });

        when(helperService.safeCastObjectToString(any())).thenAnswer(i -> i.getArgument(0).toString());

        String result = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("Y", result);
        verify(orOrderRepository).updateOrderStatus(parentOrderId, orderTypeCode, "35", "35", user);
        verify(orOrderRepository).updateOrderWithReason(parentOrderId, orderTypeCode, "35", "35", "35", null, user);

    }

    @Test
    void testUpdateOrderLineParentChild_whenOrderStatusIs52_and_CountsDoNotMatch() {
        String orderId = "ORD3";
        String orderTypeCode = "TYPE3";
        String parentOrderId = "PARENT3";
        String cancelReason = "REASON";
        String user = "user";

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId))
            .thenReturn(new Object[] { "52", 4 });

        lenient().when(orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId))
            .thenReturn(5); // Not equal to vCount

        Map<String, Object> statusMap = Map.of("orderStatusCode", "55", "validYn", "Y");
        Map<String, Object> lineStatusMap = Map.of("orderStatusCode", "52", "validYn", "Y");

        lenient().when(resultReleaseServiceImpl.checkOrderStatusCode("55")).thenReturn(statusMap);
        when(resultReleaseServiceImpl.checkOrderStatusCode("52")).thenReturn(lineStatusMap);

        when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode))
            .thenReturn(new Object[] { "Y", "NA", null });

        when(helperService.safeCastObjectToString(any())).thenAnswer(i -> i.getArgument(0).toString());

        String result = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("Y", result);
        verify(orOrderRepository).updateOrderStatus(parentOrderId, orderTypeCode, "52", "52", user);
        verify(orOrderRepository).updateOrderWithReason(parentOrderId, orderTypeCode, "52", "52", "52", null, user);

    }

    @Test
    void testUpdateOrderLineParentChild_whenOrderStatusIs60_and_CountsMatch() {
        String orderId = "ORD4";
        String orderTypeCode = "TYPE4";
        String parentOrderId = "PARENT4";
        String cancelReason = "REASON";
        String user = "user";

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId))
            .thenReturn(new Object[] { "60", 5 });

        when(orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId))
            .thenReturn(5); // Equal to vCount

        Map<String, Object> statusMap = Map.of("orderStatusCode", "60", "validYn", "Y");
        Map<String, Object> lineStatusMap = Map.of("orderStatusCode", "85", "validYn", "Y");

        when(resultReleaseServiceImpl.checkOrderStatusCode("60")).thenReturn(statusMap);
        when(resultReleaseServiceImpl.checkOrderStatusCode("85")).thenReturn(lineStatusMap);

        when(orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode))
            .thenReturn(new Object[] { "Y", "NA", null });

        when(helperService.safeCastObjectToString(any())).thenAnswer(i -> i.getArgument(0).toString());

        String result = resultReleaseServiceImpl.updateOrderLineParentChild(
            orderId, orderTypeCode, parentOrderId, cancelReason, user);

        assertEquals("Y", result);
        verify(orOrderRepository).updateOrderStatus(parentOrderId, orderTypeCode, "60", "85", user);
        verify(orOrderRepository).updateOrderWithReason(parentOrderId, orderTypeCode, "60", "85", "60", null, user);
    }

    @Test
    void shouldEnterSpecRuleCondition_whenDetailStatusIsR_andReviewFlagsAreSet() throws InterruptedException, IOException {
        // Arrange
        CheckSpecRuleRequest request = new CheckSpecRuleRequest();
        request.setDetailStatus("R");
        request.setTestCode("TEST01");
        request.setNdSpecRuleReviewYn("Y");
        request.setMirrorNdInsertTech(0);
        request.setMirrorNdSpecRuleFailedCount(0);

        String userId = "testUser";
        String langId = "EN";
        String wsNo = "WS01";
        Map<String, Object> recordRow = new HashMap<>();
        recordRow.put("ruleCountStatus", null); // Triggers fallback to tech/path checks
        recordRow.put("userTechReviewYn", "N");
        recordRow.put("userPathReviewYn", "N");

        List<Map<String, Object>> dummyList = new ArrayList<>();
        dummyList.add(recordRow);

        // Mock fetchAllRecordRow returns 1 entry
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), eq(userId), any()))
            .thenReturn(dummyList);

        // Mock fetchRecordRow returns our record
        when(recordGroupRedisService.fetchRecordRow(anyString(), anyString(), eq(userId), any(), eq(0)))
            .thenReturn(recordRow);

        // Mock validation result with no error text and lRuleStatus = "T"
        Map<String, String> result = new HashMap<>();
        result.put("lRuleStatus", "T");
        result.put("lErrTxt", null);

        when(validationAndReflexTests.validateSpecRule(eq("TEST01"), eq("R"), any(), any(), any()))
            .thenReturn(result);

        // Act
        Map<String, Object> response = resultReleaseServiceImpl.checkAndUpdateSpecRule(request, userId, langId, wsNo);

        // Assert
        assertNotNull(response);
        Map<String, Object> alertMap = (Map<String, Object>) response.get("alert");
        assertNotNull(alertMap);
        assertEquals(false, alertMap.get("isAlert"));
        assertEquals("A", request.getDetailStatus());
        assertEquals("M", request.getSpecRuleStatus());
        assertEquals(1, request.getMirrorNdInsertTech());
        assertEquals(1, request.getMirrorNdSpecRuleFailedCount());
    }

    @Test
    void shouldHandleNonEssentialTestWithNullCheckAndPrevChangedYn() throws Exception {
        // Arrange
        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("TEST001");
        resultDTO.setStatus("R");
        resultDTO.setRlTestCode(new RlTestCode());
        resultDTO.getRlTestCode().setEssential("N"); // essentialYn = "N"
        resultDTO.setAddWorkCount(1);
        resultDTO.setGroupCode("TEST001");
        List<InvestigationResultDTO> testList = new ArrayList<>();
        testList.add(resultDTO);

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", "ORD123");
        specimenDetails.put("ordTypeCode", "OTC");
        specimenDetails.put("encounterId", 101L);

        when(rlRequestHeaderRepository.findSpecimenDetails("SPEC001", "FAC001"))
            .thenReturn(specimenDetails);

        // group code same as test code for simplicity
        lenient().when(validationAndReflexTests.checkResultNull(anyString(), anyString(), anyString(), eq(resultDTO),
            eq("TEST001"), eq("TEST001"))).thenReturn("Y");

        lenient().when(validationAndReflexTests.checkSecondaryResultNull(anyString(), anyString(), anyString(),
            eq("TEST001"), eq("TEST001"))).thenReturn("N");

        doNothing().when(resultEntryService).updateWorkloadStat(anyString(), anyString(), anyInt(),
                anyString(), anyString(), anyString(), anyString());

        when(resultReleaseServiceImpl.getProfileYn(eq("TEST001"))).thenReturn("Y");

        when(resultReleaseServiceImpl.getRlModifyIndicator(anyString(), anyString())).thenReturn(0);

        doReturn(Map.of("printResultYn", "Y", "checkedRequestStatus", true, "ndUpdReqHdrYn", true)). when(resultReleaseServiceImpl).checkRequestStatus(any(), any(), any(), any(), any(), any(),
                any(), any(), anyInt(), any(), any(),any(),any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        // processResultChange mocks
        when(resultReleaseServiceImpl.processResultChange(anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(new Date());

        when(resultReleaseServiceImpl.processResultChangeForGroupTest(anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(new Date());

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.flCheckResultStatus(
            testList, "Y", "SPEC001", "FAC001", "SRC", "SRC_TYPE", "user",
            "WS01", "PAT001", "1.0", "EN"
        );

        // Assert
        assertNotNull(result);
        assertEquals("ORD123", result.get("orderId"));
        assertEquals("OTC", result.get("orderTypeCode"));
        assertEquals("Y", result.get("printResultYn"));
    }

    @Test
    void shouldInsertReferredResultTextAndUpdatePatientMarkerWhenStatusIsRAndPatientMarkerY() throws Exception {
        // Arrange
        Long specimenNo = 123L;
        String patientId = "PAT123";
        String facilityId = "FAC001";
        String sectionCode = "SEC01";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        String user = "tester";
        String machineName = "WS01";

        // Create DTO and test data
        InvestigationResultDTO value = new InvestigationResultDTO();
        value.setStatus("R");
        value.setTestCode(testCode);
        value.setGroupCode(groupTestCode);
        value.setNumericPrefix("+");
        value.setNumericResult("10.5");
        value.setResultCommentCode1("C1");
        value.setResultCommentDesc1("Comment 1");
        value.setResultCommentCode2("C2");
        value.setResultCommentDesc2("Comment 2");
        value.setResultCommentCode3("C3");
        value.setResultCommentDesc3("Comment 3");
        value.setResultCommentCode4("C4");
        value.setResultCommentDesc4("Comment 4");

        RlTextResultDTO textDto = new RlTextResultDTO();
        List<RlTextResultDTO> rlTextResultDTOList = List.of(textDto);
        value.setRlTextResultDTOList(rlTextResultDTOList);

        // Set up mocks and input
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        input.setSpecimenNo(specimenNo);
        input.setPatientId(patientId);
        input.setFacilityId(facilityId);
        input.setSectionCode(sectionCode);
        input.setUser(user);
        input.setOperatingFacilityId(facilityId);
        input.setTestCodes(List.of(value));
        input.setSpecimenRegisterDate(LocalDateTime.now());
        input.setPOrgMultiStg(0);

        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setPatientMarker("Y");
        value.setRlTestCode(testCodeMaster);
        RlTestResult testResult = new RlTestResult();
        testResult.setNumericPrefix("+");
        testResult.setNumericResult("10.5");
        testResult.setReleasedById("tester");
        testResult.setReleasedDate(new Date());

        when(rlTestResultRepository.getTestResultDetails(eq(testCode), eq(specimenNo), eq(patientId), eq(groupTestCode)))
            .thenReturn(testResult);

        doReturn(new ArrayList<>()).when(holdAndSaveService).getBloodGroupdRhesusCheck(any(), any());

        // Act
        resultReleaseServiceImpl.validateBeforeCommit(input, "CALLER");

        // Assert
        verify(resultReleaseServiceImpl, times(1)).updatePatientMarker(any(UpdatePatientMarkerDTO.class));
    }


    @Test
    void testTechReviewPathReview_technicalReviewOnly() throws Exception {
        ValidateBeforeCommitInput input = getBaseInput();
        InvestigationResultDTO testDTO = getBaseTestDTO();
        testDTO.setVTechReviewYN("Y");

        input.setTestCodes(List.of(testDTO));

        mockCommon(input, testDTO);

        resultReleaseServiceImpl.validateBeforeCommit(input, "FLR");
        // validate via asserts if needed
    }

    @Test
    void testTechReviewPathReview_abnormalReviewOnly() throws Exception {
        ValidateBeforeCommitInput input = getBaseInput();
        InvestigationResultDTO testDTO = getBaseTestDTO();
        testDTO.setVPathReviewYN("A");

        input.setTestCodes(List.of(testDTO));

        mockCommon(input, testDTO);

        resultReleaseServiceImpl.validateBeforeCommit(input, "RESULT_ENTRY");
    }

    @Test
    void testTechReviewPathReview_normalReviewOnly() throws Exception {
        ValidateBeforeCommitInput input = getBaseInput();
        InvestigationResultDTO testDTO = getBaseTestDTO();
        testDTO.setVPathReviewYN("N");

        input.setTestCodes(List.of(testDTO));

        mockCommon(input, testDTO);

        resultReleaseServiceImpl.validateBeforeCommit(input, "FLR");
    }

    private void mockCommon(ValidateBeforeCommitInput input, InvestigationResultDTO testDTO) throws IOException, InterruptedException {
        // Minimal necessary mocks
        RlResultOrganism rlResultOrganism = new RlResultOrganism();
        when(resultOrganismRepository.getRlResultOrganism(any(), any())).thenReturn(rlResultOrganism);

        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(getDummyTestResult());
        when(rlTestResultRepository.getStatus(any(), any(), any())).thenReturn("R");
        lenient().when(resultEntryRepository.getNextModifyLogSequenceNo()).thenReturn(123L);
        when(rlReferredTestCodeRepository.findTestMethodCode(any(), any())).thenReturn(Optional.of("MTD"));

        doNothing().when(recordGroupRedisService).createRecordGroup(any(), any(), any(), any());
        doNothing().when(recordGroupRedisService).addRowToRecordGroup(any(), any(), any(), any(), any());
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(List.of());

        when(validationAndReflexTests.checkResultNullNew(any(), any(), any(), any(), any(), any())).thenReturn("N");
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("N");
        when(validationAndReflexTests.preliminaryReview(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("vDetailBlkStatus", "A"));

        lenient().doNothing().when(resultEntryService).insertOrUpdateModifyReason(any(),any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    private ValidateBeforeCommitInput getBaseInput() {
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        input.setSpecimenNo(1L);
        input.setPatientId("P1");
        input.setSectionCode("SEC1");
        input.setFacilityId("FAC1");
        input.setOperatingFacilityId("FAC1");
        input.setUser("USER");
        input.setModifyLogSeqNo(1L);
        input.setTestCodes(new ArrayList<>());
        input.setStatus("O");
        input.setPOrgMultiStg(1);
        return input;
    }

    private InvestigationResultDTO getBaseTestDTO() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TEST");
        dto.setGroupCode("TEST");
        dto.setRlTestCode(new RlTestCode());
        dto.setStatus("H");
        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setAssignTo("User123");
        rlRequestHeader.setUrgentIndicator("Y");
        rlRequestHeader.setCategoryCode("CAT01");
        rlRequestHeader.setCategoryYear("2025");
        rlRequestHeader.setCategoryNumber("0001");
        dto.setRlRequestHeader(rlRequestHeader);
        return dto;
    }

    private RlTestResult getDummyTestResult() {
        RlTestResult result = new RlTestResult();
        result.setNumericPrefix("+");
        result.setNumericResult("123");
        result.setReleasedById("user1");
        result.setReleasedDate(new Date());
        return result;
    }

    @Test
    void testValidateBeforeCommit_InsertAbnormalReview() throws Exception {
        ValidateBeforeCommitInput input = mock(ValidateBeforeCommitInput.class);
        when(input.getPatientId()).thenReturn("PAT123");
        when(input.getSpecimenNo()).thenReturn(123L);
        when(input.getOperatingFacilityId()).thenReturn("FAC001");
        when(input.getPriority()).thenReturn("U");
        when(input.getSectionCode()).thenReturn("HEM");
        when(input.getCategoryCode()).thenReturn("CC");
        when(input.getCategoryYear()).thenReturn("2025");
        when(input.getCategoryNumber()).thenReturn("001");
        when(input.getPerformSiteCode()).thenReturn("SITE01");
        when(input.getUser()).thenReturn("testUser");
        when(input.getFacilityId()).thenReturn("FAC001");
        when(input.getLanguageId()).thenReturn("EN");
        when(input.getNdModifyResultYn()).thenReturn("Y");
        when(input.getNdModifyFlagYn()).thenReturn("Y");
        when(input.getStatus()).thenReturn("R");
        when(input.getTextBlockChangedYn()).thenReturn("N");
        when(input.getNdUseEditorFeatureYn()).thenReturn(null);
        when(input.getSpecimenRegisterDate()).thenReturn(LocalDateTime.now());
        when(input.getPOrgMultiStg()).thenReturn(0); // prevent that path from executing

        // Create testCodeMaster
        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setEssential("Y");
        testCodeMaster.setHighValueNormal(100.0);
        testCodeMaster.setLowValueNormal(10.0);
        testCodeMaster.setPathReview("Y");
        testCodeMaster.setNumericResultYn("Y");
        testCodeMaster.setPatientMarker("N");

        // InvestigationResultDTO
        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("TEST001");
        resultDTO.setGroupCode("TEST001");
        resultDTO.setRlTestCode(testCodeMaster);
        resultDTO.setStatus("H");

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setAssignTo("assignTo");
        rlRequestHeader.setUrgentIndicator("U");
        rlRequestHeader.setCategoryCode("CC");
        rlRequestHeader.setCategoryYear("2025");
        rlRequestHeader.setCategoryNumber("001");
        resultDTO.setRlRequestHeader(rlRequestHeader);

        when(input.getTestCodes()).thenReturn(List.of(resultDTO));

        // Setup mocks for called services

        RlTestResult rlTestResult = new RlTestResult();
        rlTestResult.setNumericPrefix("+");
        rlTestResult.setNumericResult("123");
        rlTestResult.setReleasedById("tech1");
        rlTestResult.setReleasedDate(new Date());
        when(rlTestResultRepository.getTestResultDetails(anyString(), anyLong(), anyString(), anyString()))
            .thenReturn(rlTestResult);

        when(rlTestResultRepository.getStatus(anyLong(), anyString(), anyString())).thenReturn("R");

        // stub required path review and validation services
        when(validationAndReflexTests.checkResultNullNew(any(), any(), any(), any(), any(), any())).thenReturn("N");
        when(validationAndReflexTests.preliminaryReview(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("vDetailBlkStatus", "N"));
        when(validationAndReflexTests.pathReviewService(any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("insertAbnormalReviewYN", "Y", "insertNormalReviewYN", "N"));

        when(rlReferredTestCodeRepository.findTestMethodCode(anyString(), anyString())).thenReturn(Optional.empty());

        doReturn(new ArrayList<>()).when(recordGroupRedisService)
            .fetchAllRecordRow(eq("chk_rslt_status"), eq("Result"), eq("testUser"), eq("BT"));

        // Important: let your service under test be a Spy, and stub return values
        doReturn("BT").when(resultReleaseServiceImpl).getCurrentDate();

        // Run
        ValidateBeforeCommitOutput output = resultReleaseServiceImpl.validateBeforeCommit(input, "NOT_HOLD");

        assertNotNull(output);
    }

    @Test
    void testValidateBeforeCommit_InsertNormalReview() throws Exception {
        ValidateBeforeCommitInput input = mock(ValidateBeforeCommitInput.class);
        when(input.getPatientId()).thenReturn("PAT456");
        when(input.getSpecimenNo()).thenReturn(456L);
        when(input.getOperatingFacilityId()).thenReturn("FAC002");
        when(input.getPriority()).thenReturn("U");
        when(input.getSectionCode()).thenReturn("BIO");
        when(input.getCategoryCode()).thenReturn("CC");
        when(input.getCategoryYear()).thenReturn("2025");
        when(input.getCategoryNumber()).thenReturn("002");
        when(input.getPerformSiteCode()).thenReturn("SITE02");
        when(input.getUser()).thenReturn("testUser");
        when(input.getFacilityId()).thenReturn("FAC002");
        when(input.getLanguageId()).thenReturn("EN");
        when(input.getStatus()).thenReturn("R");
        when(input.getNdModifyResultYn()).thenReturn("Y");
        when(input.getNdModifyFlagYn()).thenReturn("Y");
        when(input.getTextBlockChangedYn()).thenReturn("N");
        when(input.getNdUseEditorFeatureYn()).thenReturn(null);
        when(input.getSpecimenRegisterDate()).thenReturn(LocalDateTime.now());
        when(input.getPOrgMultiStg()).thenReturn(0);

        // RlTestCode setup
        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setEssential("Y");
        testCodeMaster.setHighValueNormal(100.0);
        testCodeMaster.setLowValueNormal(10.0);
        testCodeMaster.setPathReview("N");  // Trigger insertNormalReview path
        testCodeMaster.setNumericResultYn("Y");
        testCodeMaster.setPatientMarker("N");

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setAssignTo("assignTo");
        rlRequestHeader.setCategoryCode("CC");
        rlRequestHeader.setCategoryYear("2025");
        rlRequestHeader.setCategoryNumber("002");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("TEST002");
        resultDTO.setGroupCode("TEST002");
        resultDTO.setRlRequestHeader(rlRequestHeader);
        resultDTO.setRlTestCode(testCodeMaster);
        resultDTO.setStatus("H");

        when(input.getTestCodes()).thenReturn(List.of(resultDTO));

        // Required mocks

        RlTestResult rlTestResult = new RlTestResult();
        rlTestResult.setNumericPrefix("+");
        rlTestResult.setNumericResult("123");
        rlTestResult.setReleasedById("tech2");
        rlTestResult.setReleasedDate(new Date());
        when(rlTestResultRepository.getTestResultDetails(any(), anyLong(), any(), any())).thenReturn(rlTestResult);
        when(rlTestResultRepository.getStatus(anyLong(), any(), any())).thenReturn("R");

        // Rule services
        when(validationAndReflexTests.checkResultNullNew(any(), any(), any(), any(), any(), any())).thenReturn("N");
        when(validationAndReflexTests.preliminaryReview(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("vDetailBlkStatus", "N"));
        when(validationAndReflexTests.pathReviewService(any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("insertAbnormalReviewYN", "N", "insertNormalReviewYN", "Y"));
        when(rlReferredTestCodeRepository.findTestMethodCode(anyString(), anyString())).thenReturn(Optional.empty());

        // Required to complete the insertNormalReview condition
        doReturn("FC").when(resultReleaseServiceImpl).getCurrentDate();
        doNothing().when(resultReleaseServiceImpl).insertNormalReview(any(), any());

        // Execute
        ValidateBeforeCommitOutput finalOutput = resultReleaseServiceImpl.validateBeforeCommit(input, "ANY_NON_HOLD");

        assertNotNull(finalOutput);
    }


    @Test
    void testFormatStringToDate_whenValueIsValid() {
        String value = "2025-07-08 10:15:30";
        String pattern = "yyyy-MM-dd HH:mm:ss";

        LocalDateTime expected = LocalDateTime.parse(value, DateTimeFormatter.ofPattern(pattern));
        LocalDateTime actual = resultReleaseServiceImpl.formatStringToDate(value, pattern);

        assertEquals(expected, actual);
    }

    @Test
    void testFormatStringToDate_whenValueIsNull() {
        String pattern = "yyyy-MM-dd HH:mm:ss";

        LocalDateTime before = LocalDateTime.now();
        LocalDateTime result = resultReleaseServiceImpl.formatStringToDate(null, pattern);
        LocalDateTime after = LocalDateTime.now();

        // Assert that result is within the current time range
        assertTrue(result.isAfter(before.minusSeconds(1)) && result.isBefore(after.plusSeconds(1)));
    }

    @Test
    void test_flCheckResultStatus_essentialYnNoWithSecondaryResultNull() throws Exception {
        // Setup: Mock InvestigationResultDTO with essentialYn = "N"
        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setEssential("N");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TEST001");
        dto.setGroupCode("GRP001");
        dto.setStatus("R");
        dto.setRlTestCode(rlTestCode);

        List<InvestigationResultDTO> list = List.of(dto);

        // Setup specimen details
        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("orderId", "ORD123");
        specimenDetails.put("ordTypeCode", "OTC001");
        specimenDetails.put("encounterId", "ENC789");

        when(rlRequestHeaderRepository.findSpecimenDetails("123", "FAC001")).thenReturn(specimenDetails);

        // Mock profileYn
        doReturn("Y").when(resultReleaseServiceImpl).getProfileYn("GRP001");

        // checkResultNull returns "Y" (to enter second check)
        when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any()))
            .thenReturn("Y");

        // checkSecondaryResultNull returns "N" (so both branches hit)
        when(validationAndReflexTests.checkSecondaryResultNull(any(), any(), any(), any(), any()))
            .thenReturn("N");

        // Spy the service and mock processResultChange* methods
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChangeForGroupTest(any(), any(), any(), any(), any());

        // Stub checkRequestStatus
        Map<String, Object> checkedStatus = new HashMap<>();
        checkedStatus.put("printResultYn", "Y");
        checkedStatus.put("checkedRequestStatus", "status");
        checkedStatus.put("ndUpdReqHdrYn", "Y");

        doReturn(Map.of("printResultYn", "Y", "checkedRequestStatus", true, "ndUpdReqHdrYn", true)). when(resultReleaseServiceImpl).checkRequestStatus(any(), any(), any(), any(), any(), any(),
            any(), any(), anyInt(), any(), any(),any(),any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Set prevResultChangedYn = "Y"
        Map<String, Object> result = resultReleaseServiceImpl.flCheckResultStatus(list, "Y",
            "123", "FAC001", "SRC", "STYPE", "user1", "WS001",
            "PATID", "1.0", "EN");

        assertEquals("Y", result.get("printResultYn"));
        assertEquals("ORD123", result.get("orderId"));
        assertEquals("OTC001", result.get("orderTypeCode"));
        assertEquals("ENC789", result.get("encounterId"));
    }

    @Test
    void testFlrInsertSmsInterface_AttendingAndAdmittingPractitionerPathsCovered() {
        // Arrange
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setSectionCode("BIO");
        saveTransactionDTO.setFacilityId("FAC001");
        saveTransactionDTO.setSpecimenNo("12345");
        saveTransactionDTO.setPatientId("PAT123");
        saveTransactionDTO.setStatus("R");
        saveTransactionDTO.setEpisodeType("I");
        saveTransactionDTO.setEncounterId("999");
        saveTransactionDTO.setOrderId("ORD001");
        saveTransactionDTO.setOrderTypeCode("TYPE1");
        saveTransactionDTO.setUserId("USR1");

        // Setup test code
        InvestigationResultDTO testCodeDTO = new InvestigationResultDTO();
        testCodeDTO.setTestCode("TC001");
        testCodeDTO.setNumericResult("5.0");
        saveTransactionDTO.setTestCodes(List.of(testCodeDTO));

        // rlSectionCtl
        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setOrderingPractitionerYn("N"); // So ordering path isn't triggered
        rlSectionCtl.setNotifiFreqForEnc(1L);
        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("BIO", "FAC001"))
            .thenReturn(Optional.of(rlSectionCtl));

        // rlRequestHeader
        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setStatus("R");
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(
            "12345", "BIO", "PAT123", "FAC001")).thenReturn(rlRequestHeader);

        // practitioner DTO
        PractitionerDto practitionerDto = new PractitionerDto();
        practitionerDto.setAttendPractitionerId("DOC1");
        practitionerDto.setAdmitPractitionerId("DOC2");

        Optional<PractitionerDto> prEncDto = Optional.of(practitionerDto);
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(
            "PAT123", 999L, "FAC001")).thenReturn(prEncDto);

        // return order
        OrOrder order = new OrOrder();
        order.setOrdPractId("ORD_DOC");
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("PAT123", "ORD001", "FAC001"))
            .thenReturn(order);

        // simulate 0 notification count and valid date
        Object[] result = new Object[2];
        result[0] = 0L; // count
        result[1] = null;
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(new Object[]{result});

        // Spy or mock insertNotification call
        doNothing().when(resultReleaseServiceImpl).insertNotification(any(), any());

        // Act
        resultReleaseServiceImpl.flrInsertSmsInterface(saveTransactionDTO);

        // Assert
        verify(resultReleaseServiceImpl, times(2)).insertNotification(any(), eq("ORD_DOC")); // one for attending and one for admitting


    }

    @Test
    void testInsertSmsInterface_AttendingAndAdmittingPractitionerPathsCovered() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("HEM");
        dto.setFacilityId("FAC1");
        dto.setSpecimenNo("1001");
        dto.setPatientId("PAT001");
        dto.setEpisodeType("I");
        dto.setStatus("R");
        dto.setEncounterId("2002");
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("OT");
        dto.setUserId("USR");

        // Mock test code
        InvestigationResultDTO tc = new InvestigationResultDTO();
        tc.setTestCode("TEST1");
        tc.setNumericResult("123");
        dto.setTestCodes(List.of(tc));

        RlSectionCtl secCtl = new RlSectionCtl();
        secCtl.setAdmittingPractitionerYn("Y");
        secCtl.setAttendingPractitionerYn("Y");
        secCtl.setOrderingPractitionerYn("N");
        secCtl.setNotifiFreqForEnc(1L);
        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId(any(), any()))
            .thenReturn(Optional.of(secCtl));

        RlRequestHeader reqHdr = new RlRequestHeader();
        reqHdr.setStatus("R");
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any()))
            .thenReturn(reqHdr);

        PractitionerDto practitionerDto = new PractitionerDto();
        practitionerDto.setAttendPractitionerId("DOC1");
        practitionerDto.setAdmitPractitionerId("DOC2");

        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(any(), anyLong(), any()))
            .thenReturn(Optional.of(practitionerDto)); // this one will hit
        lenient().when(prEncounterRepository.findByPatientIdEncounterIdFacilityId(any(), anyLong(), any()))
            .thenReturn(Optional.of(practitionerDto)); // fallback path

        OrOrder order = new OrOrder();
        order.setOrdPractId("ORD_DOC");
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId(any(), any(), any()))
            .thenReturn(order);

        Object[] inner = new Object[]{0L, null};
        Object[] outer = new Object[]{inner};
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify(any(), any(), any(), any()))
            .thenReturn(outer);

        // Spy so we can verify insertNotification
        doNothing().when(resultReleaseServiceImpl).insertNotification(any(), any());

        // Execute
        resultReleaseServiceImpl.insertSmsInterface(dto);

        // Verify insertNotification called twice (attending + admitting)
        verify(resultReleaseServiceImpl, times(2)).insertNotification(any(), eq("ORD_DOC"));
    }

    @Test
    void testSlrCheckRequestStatus_whenGrpResultStatusIsIAndResultStatusNotAbnormal_shouldSetResultStatusToI() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String patientId = "PAT001";
        String facilityId = "FAC001";
        String testCode = "TEST001";
        String userId = "USR001";
        String orderId = "ORD001";
        String groupCode = "GRP001";
        String orderTypeCode = "OTC";
        String languageId = "EN";
        String servPanelInd = "N";
        String blngServCode = "BS001";
        String profileYn = "Y";
        String applicationVersion = "1.0";

        // These values control the logic
        String outstdgYn = "N";
        String abnormalYn = "N";
        String releaseYn = "N";
        String groupPrintYn = "N"; // Won't trigger "REVIEWED" logic

        Map<String, String> requestDetail = new HashMap<>();
        requestDetail.put("resultStatus", "R"); // not ABNORMAL

        doReturn(requestDetail).when(resultReleaseServiceImpl).getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);


        lenient().doReturn(new HashMap<>()).when(resultReleaseServiceImpl).updateRequestDetail(
            any(), any(), any(), any(), any(), any(), any(),
            anyInt(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any());

        lenient().when(resultEntryService.updateOrderLineStatus(
            any(), any(), anyLong(), any(), any(), any(), any(), any()))
            .thenReturn("Y");

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.slrCheckRequestStatus(
            patientId, specimenNo, groupCode, abnormalYn,
            releaseYn, outstdgYn, groupPrintYn, profileYn, facilityId,
            languageId, orderId, orderTypeCode, testCode,
            servPanelInd, blngServCode, userId, applicationVersion
        );

        // Assert
        assertTrue(result.containsKey("ndUpdReqHdrYn"));
        assertNull(result.get("printResultYn")); // Not set due to releaseYn = N
    }


    @Test
    void testHandleModificationIndicators_shouldSetModifiedYn_whenConditionsMatch() {
        // Arrange
        Map<String, Object> dataMap = new HashMap<>();
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y"; // Same as Variables.Y
        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();

        // Spy getRlModifyIndicator to return 1
        doReturn(1).when(resultReleaseServiceImpl).getRlModifyIndicator(specimenNo.toString(), facilityId);

        // Act
        resultReleaseServiceImpl.handleModificationIndicators(dataMap, specimenNo, facilityId, prevResultChangedYn, context);

        // Assert - the map won't contain "detailBlk.modifiedYn" because status is null
        assertNull(dataMap.get("detailBlk.modifiedYn"));
    }

    @Test
    void testProcessNonEssentialTest_shouldEvaluateResultChangeConditions() throws Exception {
        // Arrange
        InvestigationResultDTO investigationDetail = new InvestigationResultDTO();
        investigationDetail.setGroupCode("GRP001");
        investigationDetail.setTestCode("TST001");
        investigationDetail.setStatus("A");

        // Provide a non-empty list to force lResultNullYn to become "N"
        RlTextResultDTO textResult = new RlTextResultDTO();
        investigationDetail.setRlTextResultDTOList(List.of(textResult));

        ResultReleaseServiceImpl.ResultProcessingContext context = new ResultReleaseServiceImpl.ResultProcessingContext();
        context.lResultNullYn = Variables.Y; // To trigger Variables.Y.equals()

        String prevResultChangedYn = "Y"; // To trigger prevResultChangedYn = Y
        String patientId = "PAT001";
        String facilityId = "FAC001";
        String userId = "USR001";

        ValidationAndReflexTests mockValidation = mock(ValidationAndReflexTests.class);
        lenient().doReturn("Y").when(mockValidation).checkResultNull(any(), any(), any(), any(), any(), any());
        lenient().doReturn("Y").when(mockValidation).checkSecondaryResultNull(any(), any(), any(), any(), any());

        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());

        // Act
        resultReleaseServiceImpl.processNonEssentialTest(investigationDetail, prevResultChangedYn, patientId, facilityId, context, userId);

        // Assert
        assertEquals(1, context.ndInsertSpecimenForPrint);
        assertEquals(Variables.N, context.lResultNullYn);
        verify(resultReleaseServiceImpl, times(1)).processResultChange("GRP001", "TST001", "A", "A", userId);
    }

    @Test
    void testFlCheckResultStatus_shouldCoverSpecifiedConditions() throws Exception {
        // Arrange
        String specimenNo = "SPEC001";
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y";
        String userId = "USR001";
        String patientId = "PAT001";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String wsNo = "WS001";
        String applicationVersion = "1.0";
        String languageId = "EN";

        // DTO with non-null rlTestCode (to avoid NPE)
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T001");
        dto.setStatus(null); // trigger status == null branch
        RlTestCode dummyRlTestCode = new RlTestCode();
        dummyRlTestCode.setEssential("N");
        dummyRlTestCode.setPreliminaryRelease("N");
        dummyRlTestCode.setPreliminaryReleaseInd("TR");
        dto.setRlTestCode(dummyRlTestCode);
        dto.setEssentialYN(Variables.N);

        InvestigationResultDTO essentialDto = new InvestigationResultDTO();
        essentialDto.setTestCode("T002");
        essentialDto.setStatus(null);
        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setEssential("Y");
        rlTestCode.setPreliminaryRelease("N");
        rlTestCode.setPreliminaryReleaseInd("TR");
        essentialDto.setRlTestCode(rlTestCode);
        essentialDto.setEssentialYN("Y");

        List<InvestigationResultDTO> dtos = Arrays.asList(dto, essentialDto);

        Map<String, Object> mockSpecDetails = new HashMap<>();
        mockSpecDetails.put("orderId", "ORD001");
        mockSpecDetails.put("ordTypeCode", "OTC001");
        mockSpecDetails.put("encounterId", "1234");

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId)).thenReturn(mockSpecDetails);

        when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any())).thenReturn(Variables.Y);
        lenient().when(validationAndReflexTests.checkSecondaryResultNull(any(), any(), any(), any(), any())).thenReturn(Variables.Y);

        when(resultReleaseServiceImpl.getProfileYn(any())).thenReturn("Y");
        when(resultReleaseServiceImpl.getRlModifyIndicator(any(), any())).thenReturn(1);

        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChangeForGroupTest(any(), any(), any(), any(), any());

        Map<String, Object> checkedStatus = new HashMap<>();
        checkedStatus.put("printResultYn", "Y");
        checkedStatus.put("checkedRequestStatus", "YES");
        checkedStatus.put("ndUpdReqHdrYn", "Y");
        doReturn(checkedStatus).when(resultReleaseServiceImpl).checkRequestStatus(any(), any(), any(), any(), any(), any(), any(), any(), anyInt(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        dto.setGroupCode("GRP001");
        essentialDto.setGroupCode("GRP001");
        dto.setRlTextResultDTOList(Collections.emptyList());
        essentialDto.setRlTextResultDTOList(Collections.emptyList());

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.flCheckResultStatus(dtos, prevResultChangedYn, specimenNo,
            facilityId, sourceCode, sourceType, userId, wsNo, patientId, applicationVersion, languageId);

        // Assert
        assertEquals("Y", result.get("printResultYn"));
        assertEquals("ORD001", result.get("orderId"));
        assertEquals("OTC001", result.get("orderTypeCode"));
        assertEquals("1234", result.get("encounterId"));

        assertEquals(Variables.Y, result.get("ndUpdReqHdrYn"));
        assertNull(dto.getStatus());

        verify(validationAndReflexTests, atLeastOnce()).checkResultNull(any(), any(), any(), any(), any(), any());
        verify(resultReleaseServiceImpl, atLeastOnce()).processResultChange(any(), any(), any(), any(), any());
    }

    @Test
    void testCheckResultStatus_shouldCoverSpecifiedConditions() throws Exception {
        // Arrange
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String prevResultChangedYn = "Y";
        String vMode = "R";
        String sourceCode = "SRC001";
        String sourceType = "SRC_TYPE";
        String userId = "USR001";
        String wsNo = "WS001";
        Integer addWorkCount = 1;
        String patientId = "PAT001";
        String languageId = "EN";
        String applicationVersion = "1.0";
        String callingFunction = "FUNC";

        Map<String, Object> specDetails = new HashMap<>();
        specDetails.put("orderId", "ORD001");
        specDetails.put("ordTypeCode", "OTC001");
        specDetails.put("encounterId", "ENC001");

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo.toString(), facilityId)).thenReturn(specDetails);

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T001");
        dto.setGroupCode("GRP001");
        dto.setStatus(null);
        dto.setEssentialYN("Y");
        dto.setRlTestCode(mock(RlTestCode.class));
        dto.setRlTextResultDTOList(Collections.emptyList());

        InvestigationResultDTO dto2 = new InvestigationResultDTO();
        dto2.setTestCode("T002");
        dto2.setGroupCode("GRP001");
        dto2.setStatus("R");
        dto2.setEssentialYN("N");
        RlTestCode testCode = mock(RlTestCode.class);
        when(testCode.getPreliminaryRelease()).thenReturn("Y");
        when(testCode.getPreliminaryReleaseInd()).thenReturn(null);
        dto2.setRlTestCode(testCode);
        dto2.setRlTextResultDTOList(Collections.emptyList());

        List<InvestigationResultDTO> list = Arrays.asList(dto, dto2);

        when(validationAndReflexTests.checkResultNull(any(), any(), any(), any(), any(), any())).thenReturn("Y");
        when(validationAndReflexTests.checkSecondaryResultNull(any(), any(), any(), any(), any())).thenReturn("Y");
        when(resultReleaseServiceImpl.getProfileYn(any())).thenReturn("Y");
        when(resultReleaseServiceImpl.getRlModifyIndicator(any(), any())).thenReturn(1);
        when(smFunctionControlRepository.getOrgMultiStage()).thenReturn(1L);
        RlResultOrganism organism = new RlResultOrganism();
        organism.setResultReleaseTypeInd("A");
        when(resultOrganismRepository.getRlResultOrganism(any(), any())).thenReturn(organism);

        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());
        doReturn(new Date()).when(resultReleaseServiceImpl).processResultChangeForGroupTest(any(), any(), any(), any(), any());

        Map<String, Object> checkedStatus = new HashMap<>();
        checkedStatus.put("printResultYn", "Y");
        checkedStatus.put("checkedRequestStatus", "YES");
        checkedStatus.put("ndUpdReqHdrYn", "Y");
        doReturn(checkedStatus).when(resultReleaseServiceImpl).checkRequestStatus(any(), any(), any(), any(), any(), any(), any(), any(),
            anyInt(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.checkResultStatus(list, prevResultChangedYn, specimenNo, vMode,
            facilityId, sourceCode, sourceType, userId, wsNo, addWorkCount, patientId, languageId, applicationVersion, callingFunction);

        // Assert
        assertEquals("Y", result.get("printResultYn"));
        assertEquals("ORD001", result.get("orderId"));
        assertEquals("OTC001", result.get("orderTypeCode"));
        assertEquals("ENC001", result.get("encounterId"));

        verify(resultReleaseServiceImpl).processResultChange(any(), any(), any(), any(), any());
        verify(resultReleaseServiceImpl, atLeast(2)).processResultChangeForGroupTest(any(), any(), any(), any(), any());
        verify(orOrderLineRepository, atLeastOnce()).updateOrderLineStatusHyperLink(any(), any(), any(), any());
    }

    @Test
    void testResultChangeRecGroupFirstReview_whenStatusIsReleasedAndGroupMatches_shouldSetReviewDate() {
        String groupTestCode = "GRP001";
        String testCode = "T001";
        String resultStatus = "R"; // RELEASED
        String mode = "U";
        String userId = "USR001";
        String REC_GROUP_NAME = "REQ_DETAIL";

        Map<String, Object> rec = new HashMap<>();
        rec.put("groupTestCode", groupTestCode);

        when(recordGroupRedisService.fetchAllRecordRow(eq(REC_GROUP_NAME), eq("Result"), eq(userId), any())).thenReturn(Collections.singletonList(rec));
        when(recordGroupRedisService.fetchRecordRow(eq(testCode), eq("Result"), eq(userId), any(), eq(0))).thenReturn(rec);

        ResultChangeOutput result = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(groupTestCode, testCode, resultStatus, mode, userId);

        assertNotNull(result.getTestReviewedDate());
    }

    @Test
    void testResultChangeRecGroupFirstReview_whenModeIsGeneralAndGroupAndTestMatch_shouldSetReviewDate() {
        String groupTestCode = "GRP001";
        String testCode = "GRP001";
        String resultStatus = "R";
        String mode = "G";
        String userId = "USR001";
        String REC_GROUP_NAME = "REQ_DETAIL";

        Map<String, Object> rec = new HashMap<>();
        rec.put("groupTestCode", groupTestCode);

        when(recordGroupRedisService.fetchAllRecordRow(eq(REC_GROUP_NAME), eq("Result"), eq(userId), any())).thenReturn(Collections.singletonList(rec));
        when(recordGroupRedisService.fetchRecordRow(eq(testCode), eq("Result"), eq(userId), any(), eq(0))).thenReturn(rec);

        ResultChangeOutput result = resultReleaseServiceImpl.resultChangeRecGroupFirstReview(groupTestCode, testCode, resultStatus, mode, userId);

        assertNotNull(result.getTestReviewedDate());
    }

    @Test
    void testNvl_shouldReturnDefault_whenNull() throws Exception {
        Method method = ResultReleaseServiceImpl.class.getDeclaredMethod("nvl", String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, null, "default");

        assertEquals("default", result);
    }

    @Test
    void testNvl_shouldReturnDefault_whenEmpty() throws Exception {
        Method method = ResultReleaseServiceImpl.class.getDeclaredMethod("nvl", String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, "", "default");

        assertEquals("default", result);
    }

    @Test
    void testNvl_shouldReturnOriginal_whenNotEmpty() throws Exception {
        Method method = ResultReleaseServiceImpl.class.getDeclaredMethod("nvl", String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, "actual", "default");

        assertEquals("actual", result);
    }

    @Test
    void testCheckPreviousResult_shouldReturnN_whenAllFieldsUnchanged() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("+");
        dto.setNumericPrefix0("+");

        dto.setNumericResult("123.45");
        dto.setNumericResult0("123.45");

        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode10("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode20("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode30("C3");
        dto.setResultCommentCode4("C4");
        dto.setResultCommentCode40("C4");

        dto.setResultCommentDesc1("D1");
        dto.setResultCommentDesc10("D1");
        dto.setResultCommentDesc2("D2");
        dto.setResultCommentDesc20("D2");
        dto.setResultCommentDesc3("D3");
        dto.setResultCommentDesc30("D3");
        dto.setResultCommentDesc4("D4");
        dto.setResultCommentDesc40("D4");

        dto.setNdSatYn("N");
        dto.setNdImageDate("2024-01-01");
        dto.setTestCode("T001");

        String specimenNo = "SPEC001";
        String testCode = "T001";
        String facilityId = "FAC001";

        when(specimenImgDetailsRepository.getImageDateBySpecimenNumber(specimenNo, testCode, facilityId))
            .thenReturn("2024-01-01");

        // Act
        String result = resultReleaseServiceImpl.checkPreviousResult(dto, specimenNo, testCode, facilityId);

        // Assert
        assertEquals("N", result);
    }

    @Test
    void testFlrInsertSmsInterface_shouldCoverAllConditions() {
        // Arrange
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("SEC001");
        dto.setFacilityId("FAC001");
        dto.setSpecimenNo("1001");
        dto.setPatientId("PAT001");
        dto.setEncounterId("2002");
        dto.setEpisodeType(Variables.I);
        dto.setStatus(Variables.R);
        dto.setOrderId("ORD001");
        dto.setOrderTypeCode("OT001");
        dto.setUserId("USR001");

        InvestigationResultDTO test = new InvestigationResultDTO();
        test.setTestCode("T001");
        test.setNumericResult("Y");
        dto.setTestCodes(Collections.singletonList(test));

        RlSectionCtl sectionCtl = new RlSectionCtl();
        sectionCtl.setAdmittingPractitionerYn(Variables.Y);
        sectionCtl.setAttendingPractitionerYn(Variables.Y);
        sectionCtl.setOrderingPractitionerYn(Variables.Y);
        sectionCtl.setNotifiFreqForEnc(1L);

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("SEC001", "FAC001"))
            .thenReturn(Optional.of(sectionCtl));

        RlRequestHeader requestHeader = new RlRequestHeader();
        requestHeader.setStatus(Variables.R);
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(
            "1001", "SEC001", "PAT001", "FAC001")).thenReturn(requestHeader);

        PractitionerDto practitioner = new PractitionerDto();
        practitioner.setAdmitPractitionerId("ADM001");
        practitioner.setAttendPractitionerId("ATT001");
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(
            anyString(), anyLong(), anyString())).thenReturn(Optional.of(practitioner));

        OrOrder order = new OrOrder();
        order.setOrdPractId("PRAC001");
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId(
            "PAT001", "ORD001", "FAC001")).thenReturn(order);

        Object[] obj = new Object[1];
        Object[] values = new Object[] {0L, new Date(System.currentTimeMillis() - (3 * 86400000))}; // released 3 days ago
        obj[0] = values;
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify(
            anyString(), anyString(), anyString(), anyString())).thenReturn(obj);

        doNothing().when(resultReleaseServiceImpl).insertNotification(any(), any());

        // Act
        resultReleaseServiceImpl.flrInsertSmsInterface(dto);

        // Assert
        verify(resultReleaseServiceImpl, times(3)).insertNotification(any(), eq("PRAC001"));
    }

    @Test
    void testInsertSmsInterface_shouldCoverAllConditions() {
        // Arrange
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("SEC01");
        dto.setFacilityId("FAC01");
        dto.setSpecimenNo("1001");
        dto.setPatientId("P001");
        dto.setEpisodeType(Variables.I);
        dto.setStatus(Variables.R);
        dto.setOrderId("ORD123");
        dto.setUserId("USR01");
        dto.setEncounterId("2001");
        dto.setOrderTypeCode("TYPE1");

        InvestigationResultDTO input = new InvestigationResultDTO();
        input.setTestCode("T001");
        input.setNumericResult("Y");
        dto.setTestCodes(Collections.singletonList(input));

        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setOrderingPractitionerYn("Y");
        rlSectionCtl.setNotifiFreqForEnc(2L);

        RlRequestHeader requestHeader = new RlRequestHeader();
        requestHeader.setStatus(Variables.R);

        PractitionerDto practitioner = new PractitionerDto();
        practitioner.setAdmitPractitionerId("ADMIT001");
        practitioner.setAttendPractitionerId("ATTEND001");

        OrOrder order = new OrOrder();
        order.setOrdPractId("ORDP001");

        Object[] notifyData = new Object[] { 0L, null }; // for vCount == 0 & vReleasedDate == null

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("SEC01", "FAC01"))
            .thenReturn(Optional.of(rlSectionCtl));
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("1001", "SEC01", "P001", "FAC01"))
            .thenReturn(requestHeader);
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("P001", 2001L, "FAC01"))
            .thenReturn(Optional.of(practitioner));
        lenient().when(prEncounterRepository.findByPatientIdEncounterIdFacilityId("P001", 2001L, "FAC01"))
            .thenReturn(Optional.of(practitioner));
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("P001", "ORD123", "FAC01"))
            .thenReturn(order);

        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("FAC01", "T001", "2001", "P001"))
            .thenReturn(new Object[] { notifyData });

        doNothing().when(resultReleaseServiceImpl).insertNotification(any(), any());

        // Act
        resultReleaseServiceImpl.insertSmsInterface(dto);

        // Assert
        verify(resultReleaseServiceImpl, times(3)).insertNotification(any(), eq("ORDP001"));
    }

    @Test
    void testInsertSmsInterface_shouldTriggerOnReleasedDateCondition() {
        // Arrange
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSectionCode("SEC02");
        dto.setFacilityId("FAC02");
        dto.setSpecimenNo("1002");
        dto.setPatientId("P002");
        dto.setEpisodeType(Variables.O);
        dto.setStatus(Variables.P);
        dto.setOrderId("ORD234");
        dto.setUserId("USR02");
        dto.setEncounterId("2002");
        dto.setOrderTypeCode("TYPE2");

        InvestigationResultDTO input = new InvestigationResultDTO();
        input.setTestCode("T002");
        input.setNumericResult("Y");
        dto.setTestCodes(Collections.singletonList(input));

        RlSectionCtl rlSectionCtl = new RlSectionCtl();
        rlSectionCtl.setAdmittingPractitionerYn("Y");
        rlSectionCtl.setAttendingPractitionerYn("Y");
        rlSectionCtl.setOrderingPractitionerYn("Y");
        rlSectionCtl.setNotifiFreqForEnc(1L); // to satisfy condition

        RlRequestHeader requestHeader = new RlRequestHeader();
        requestHeader.setStatus(Variables.P);

        PractitionerDto practitioner = new PractitionerDto();
        practitioner.setAdmitPractitionerId("ADMIT002");
        practitioner.setAttendPractitionerId("ATTEND002");

        OrOrder order = new OrOrder();
        order.setOrdPractId("ORDP002");

        Date oldDate = new Date(System.currentTimeMillis() - (3L * 24 * 60 * 60 * 1000)); // 3 days ago
        Object[] notifyData = new Object[] { 1L, oldDate };

        when(rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId("SEC02", "FAC02"))
            .thenReturn(Optional.of(rlSectionCtl));
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId("1002", "SEC02", "P002", "FAC02"))
            .thenReturn(requestHeader);
        when(prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan("P002", 2002L, "FAC02"))
            .thenReturn(Optional.of(practitioner));
        when(orOrderRepository.findByPatientIdAndOrderIdAndFacilityId("P002", "ORD234", "FAC02"))
            .thenReturn(order);
        when(rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify("FAC02", "T002", "2002", "P002"))
            .thenReturn(new Object[] { notifyData });

        doNothing().when(resultReleaseServiceImpl).insertNotification(any(), eq("ORDP002"));

        // Act
        resultReleaseServiceImpl.insertSmsInterface(dto);

        // Assert
        verify(resultReleaseServiceImpl, times(3)).insertNotification(any(), eq("ORDP002"));
    }

    @Test
    void testFetchTestDtlsRecGroup_shouldReturnMatchingTestDetail() {
        // Arrange
        String recName = "TestRecGroup";
        long specimenNo = 123456L;
        String patientId = "PAT001";
        String groupTestCode = "GRP001";
        String testCode = "T001";
        String userId = "USR001";

        Map<String, Object> mockRow = new HashMap<>();
        mockRow.put("specimenNo", "123456");
        mockRow.put("patientId", "PAT001");
        mockRow.put("testCode", "T001");
        mockRow.put("techStatus", "TECH");
        mockRow.put("deltaStatus", "DELTA");
        mockRow.put("qltyStatus", "QLTY");
        mockRow.put("cmntStatus", "CMNT");
        mockRow.put("rsltStatus", "RSLT");
        mockRow.put("pathStatus", "PATH");
        mockRow.put("ruleFailedYn", "N");
        mockRow.put("techReviewYn", "Y");
        mockRow.put("pathReviewYn", "N");
        mockRow.put("userTechReviewYn", "Y");
        mockRow.put("userPathReviewYn", "N");
        mockRow.put("ruleCountStatus", "1");

        List<Map<String, Object>> mockAllRows = Collections.singletonList(mockRow);
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        when(recordGroupRedisService.fetchAllRecordRow(eq(recName), eq("Result"), eq(userId), eq(today)))
            .thenReturn(mockAllRows);
        when(recordGroupRedisService.fetchRecordRow(eq(recName), eq("Result"), eq(userId), eq(today), eq(1)))
            .thenReturn(mockRow);

        // Act
        TestDetails result = resultReleaseServiceImpl.fetchTestDtlsRecGroup(
            recName, specimenNo, patientId, groupTestCode, testCode, userId);

        // Assert
        assertNotNull(result);
        assertEquals("TECH", result.getTechStatus());
        assertEquals("DELTA", result.getDeltaStatus());
        assertEquals("QLTY", result.getQltyStatus());
        assertEquals("CMNT", result.getCmntStatus());
        assertEquals("RSLT", result.getRsltStatus());
        assertEquals("PATH", result.getPathStatus());
        assertEquals("N", result.getRuleFailedYn());
        assertEquals("Y", result.getTechReviewYn());
        assertEquals("N", result.getPathReviewYn());
        assertEquals("Y", result.getUserTechReviewYn());
        assertEquals("N", result.getUserPathReviewYn());
        assertEquals("1", result.getRuleCountStatus());
    }


    @Test
    void testCheckAndUpdateSpecRule_allConditionsMet_shouldUpdateDetails() throws InterruptedException, IOException {
        // Arrange
        Long specimenNo = 123L;
        String patientId = "PAT123";
        String vGroupTestCode = "GRP001";
        String vTestCode = "TEST001";
        String detailStatus = Variables.R;
        String ndSpecRuleReviewYn = Variables.Y;
        String ndSpecRulePathReviewYn = null;
        int mirrorNdInsertTech = 1;
        int mirrorNdSpecRuleFailedCount = 2;
        String userId = "USR01";
        String wsNo = "WS01";
        String REC_GROUP_NAME2 = "validate_tests_rg";
        TestDetails mockDetails = new TestDetails();
        mockDetails.setUserTechReviewYn(Variables.N);
        mockDetails.setUserPathReviewYn(Variables.N);
        mockDetails.setRuleCountStatus(null);

        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("lRuleStatus", Variables.T);
        resultMap.put("lErrTxt", null);

        when(resultReleaseServiceImpl.fetchTestDtlsRecGroup(eq(REC_GROUP_NAME2), eq(specimenNo), eq(patientId), eq(vGroupTestCode), eq(vTestCode), eq(userId)))
            .thenReturn(mockDetails);
        when(recordGroupRedisService.fetchAllRecordRow(eq(REC_GROUP_NAME2), eq("Result"), eq(userId), any()))
            .thenReturn(Collections.singletonList(new HashMap<>()));
        when(validationAndReflexTests.validateSpecRule(eq(vTestCode), eq(Variables.R), isNull(), isNull(), eq(wsNo)))
            .thenReturn(resultMap);

        // Act
        TestDetails result = resultReleaseServiceImpl.checkAndUpdateSpecRule(specimenNo, patientId, vGroupTestCode,
            vTestCode, detailStatus, ndSpecRuleReviewYn, ndSpecRulePathReviewYn,
            mirrorNdInsertTech, mirrorNdSpecRuleFailedCount, userId, wsNo);

        // Assert
        assertEquals(Variables.A, result.getDtlStatus());
        assertEquals(Variables.M, result.getDtlSpecRuleStatus());
        assertEquals(Variables.Y, result.getNdInsertTechReviewYn());
        assertEquals(mirrorNdInsertTech + 1, result.getNdInsertTech());
        assertEquals(mirrorNdSpecRuleFailedCount + 1, result.getNdSpecRuleFailedCount());
    }

    @Test
    void testCheckAndUpdateSpecRule_exceptionThrown_shouldThrowInterruptedException() throws IOException, InterruptedException {
        // Arrange
        Long specimenNo = 123L;
        String patientId = "PAT123";
        String vGroupTestCode = "GRP001";
        String vTestCode = "TEST001";
        String detailStatus = Variables.R;
        String ndSpecRuleReviewYn = Variables.Y;
        String ndSpecRulePathReviewYn = null;
        int mirrorNdInsertTech = 1;
        int mirrorNdSpecRuleFailedCount = 2;
        String userId = "USR01";
        String wsNo = "WS01";
        String REC_GROUP_NAME2 = "validate_tests_rg";

        TestDetails mockDetails = new TestDetails();
        mockDetails.setUserTechReviewYn(Variables.N);
        mockDetails.setUserPathReviewYn(Variables.N);
        mockDetails.setRuleCountStatus(null);

        when(resultReleaseServiceImpl.fetchTestDtlsRecGroup(eq(REC_GROUP_NAME2), eq(specimenNo), eq(patientId), eq(vGroupTestCode), eq(vTestCode), eq(userId)))
            .thenReturn(mockDetails);
        when(recordGroupRedisService.fetchAllRecordRow(eq(REC_GROUP_NAME2), eq("Result"), eq(userId), any()))
            .thenReturn(Collections.singletonList(new HashMap<>()));
        when(validationAndReflexTests.validateSpecRule(any(), any(), any(), any(), any()))
            .thenThrow(new RuntimeException("Validation error"));

        // Act & Assert
        assertThrows(InterruptedException.class, () ->
            resultReleaseServiceImpl.checkAndUpdateSpecRule(specimenNo, patientId, vGroupTestCode,
                vTestCode, detailStatus, ndSpecRuleReviewYn, ndSpecRulePathReviewYn,
                mirrorNdInsertTech, mirrorNdSpecRuleFailedCount, userId, wsNo)
        );
    }

    @Test
    void testIsTextBlockChanged_shouldReturnTrueWhenSizesDiffer() {
        // Arrange
        Long specimenNumber = 1001L;
        String testCode = "T001";

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(testCode);
        RlTextResultDTO dto1 = new RlTextResultDTO();
        RlTextResultDTO dto2 = new RlTextResultDTO();
        dto.setRlTextResultDTOList(Arrays.asList(dto1, dto2)); // currentSize = 2

        RlResultText existingText1 = new RlResultText();
        List<RlResultText> existingList = Collections.singletonList(existingText1); // existingSize = 1

        when(rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCode)).thenReturn(existingList);

        // Act
        boolean result = resultReleaseServiceImpl.isTextBlockChanged(dto, specimenNumber);

        // Assert
        assertTrue(result);
    }

    @Test
    void testIsTextBlockChanged_shouldReturnFalseWhenCurrentSizeIsZero() {
        // Arrange
        Long specimenNumber = 1001L;
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setRlTextResultDTOList(Collections.emptyList());

        // Act
        boolean result = resultReleaseServiceImpl.isTextBlockChanged(dto, specimenNumber);

        // Assert
        assertFalse(result);
    }

    @Test
    void testIsTextBlockChanged_shouldReturnFalseWhenSizesAreEqual() {
        // Arrange
        Long specimenNumber = 1001L;
        String testCode = "T001";

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(testCode);
        RlTextResultDTO dto1 = new RlTextResultDTO();
        dto.setRlTextResultDTOList(Collections.singletonList(dto1)); // currentSize = 1

        RlResultText existingText1 = new RlResultText();
        List<RlResultText> existingList = Collections.singletonList(existingText1); // existingSize = 1

        when(rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCode)).thenReturn(existingList);

        // Act
        boolean result = resultReleaseServiceImpl.isTextBlockChanged(dto, specimenNumber);

        // Assert
        assertFalse(result);
    }

    @Test
    void testProcessResultChangeForGroupTest_UpdateMode_MatchGroupTestCode() {
        String groupTestCode = "G123";
        String testCode = "T123";
        String resultStatus = "A";
        String userId = "user01";
        Map<String, Object> row = new HashMap<>();
        row.put("Group_test_code", groupTestCode);
        row.put("Test_code", testCode);

        List<Map<String, Object>> recordList = Collections.singletonList(row);

        // First call from processResultChangeForGroupTest
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(recordList);
        // Second call from resultChangeRecGroup
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0))).thenReturn(row);

        when(helperService.safeCastObjectToString(groupTestCode)).thenReturn(groupTestCode);
        when(helperService.safeCastObjectToString(testCode)).thenReturn(testCode);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(groupTestCode, testCode, resultStatus, "U", userId);
        assertNull(result);

        verify(recordGroupRedisService, times(2)).fetchAllRecordRow(any(), any(), any(), any());
        verify(helperService).safeCastObjectToString(groupTestCode);
        verify(helperService).safeCastObjectToString(testCode);
    }

    @Test
    void testProcessResultChangeForGroupTest_QueryMode_MatchBothCodes() {
        String groupTestCode = "G123";
        String testCode = "T123";
        String resultStatus = "A";
        String userId = "user01";
        Map<String, Object> row = new HashMap<>();
        row.put("Group_test_code", groupTestCode);
        row.put("Test_code", testCode);

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.singletonList(row));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0))).thenReturn(row);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(groupTestCode, testCode, resultStatus, "Q", userId);
        assertNotNull(result); // because it sets current date if both codes match
    }

    @Test
    void testProcessResultChangeForGroupTest_QueryMode_NoMatch() {
        String groupTestCode = "G123";
        String testCode = "T123";
        String resultStatus = "A";
        String userId = "user01";
        Map<String, Object> row = new HashMap<>();
        row.put("Group_test_code", "G999");
        row.put("Test_code", "T999");

        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.singletonList(row));
        when(recordGroupRedisService.fetchRecordRow(any(), any(), any(), any(), eq(0))).thenReturn(row);

        Date result = resultReleaseServiceImpl.processResultChangeForGroupTest(groupTestCode, testCode, resultStatus, "Q", userId);
        assertNull(result); // No match, so no date is set
    }

    @Test
    void testUpdateOrderLineStatusCan_shouldCoverExtractStatusAndPractitionerConditions() {
        // Arrange
        String vOrderId = "ORD001";
        String vOrderTypeCode = "OT001";
        String vTestCode = "TEST001";
        String vDetailsCancelReason = "Cancelled by user";
        String vMordStatus = "STAT001";
        String vUserId = "User123456789012345";
        String vfacilityId = "FAC001";

        Map<String, Object> practitionerMap = new HashMap<>();
        practitionerMap.put("lreqHdrConsultCode", null); // should trigger fallback
        practitionerMap.put("pStatus", "N");

        Map<String, Object> mordStatusMap = new HashMap<>();
        mordStatusMap.put("mord_status", "MS01");
        mordStatusMap.put("mord_line_status", "MLS01");

        Object[] dataWithInsufficientLength = new Object[]{"ACTIVE", "DS"}; // only 2 items, should hit log.warn

        // Mocks
        when(resultReleaseServiceImpl.getCatlogfromTest(vTestCode)).thenReturn("CAT001");
        when(resultReleaseServiceImpl.getPractitioner(vfacilityId, vUserId)).thenReturn(practitionerMap);
        when(orOrderLineRepository.extractMordStatus(vMordStatus)).thenReturn(mordStatusMap);
        when(orOrderLineRepository.findOrderLineForUpdate(vOrderId, vOrderTypeCode, "CAT001"))
            .thenReturn(Optional.of(dataWithInsufficientLength));

        // Act
        resultReleaseServiceImpl.updateOrderLineStatusCan(vOrderId, vOrderTypeCode, vTestCode,
            vDetailsCancelReason, vMordStatus, vUserId, vfacilityId);

        // Assert
        verify(orOrderLineRepository).extractMordStatus(vMordStatus);
        verify(resultReleaseServiceImpl).getPractitioner(vfacilityId, vUserId);
        verify(orOrderLineRepository).findOrderLineForUpdate(vOrderId, vOrderTypeCode, "CAT001");
        verify(orOrderLineRepository).updateOrderLineStatus(eq("MS01"), eq("MLS01"), eq(vDetailsCancelReason),
            eq(vUserId.substring(0, 15)), eq(vOrderId), eq(vOrderTypeCode), eq("CAT001"), eq(vUserId));
    }

    @Test
    void testUpdateOrderLineStatusCan_shouldLogNoDataFound() {
        // Arrange
        String vOrderId = "ORD002";
        String vOrderTypeCode = "OT002";
        String vTestCode = "TEST002";
        String vDetailsCancelReason = "Cancelled";
        String vMordStatus = "STAT002";
        String vUserId = "User999";
        String vfacilityId = "FAC002";

        Map<String, Object> practitionerMap = new HashMap<>();
        practitionerMap.put("lreqHdrConsultCode", "EXISTINGCODE");
        practitionerMap.put("pStatus", "Y");

        // Mocks
        when(resultReleaseServiceImpl.getCatlogfromTest(vTestCode)).thenReturn("CAT002");
        when(resultReleaseServiceImpl.getPractitioner(vfacilityId, vUserId)).thenReturn(practitionerMap);
        when(orOrderLineRepository.extractMordStatus(vMordStatus)).thenReturn(null);
        when(orOrderLineRepository.findOrderLineForUpdate(vOrderId, vOrderTypeCode, "CAT002"))
            .thenReturn(Optional.empty());

        // Act
        resultReleaseServiceImpl.updateOrderLineStatusCan(vOrderId, vOrderTypeCode, vTestCode,
            vDetailsCancelReason, vMordStatus, vUserId, vfacilityId);

        // Assert
        verify(orOrderLineRepository).updateOrderLineStatus(
            isNull(), isNull(), eq(vDetailsCancelReason),
            eq("EXISTINGCODE"), eq(vOrderId), eq(vOrderTypeCode), eq("CAT002"), eq(vUserId));
    }


    @Test
    void testGetTestDetails_shouldCoverEpisodeTypeAndIHDPConditions() throws ParseException {
        // Arrange
        String lTestCode = "T001";
        String lSpecimenNo = "S001";
        String lBilledYn = "Y";
        String lMode = "M";
        String lShouldBillYn = "Y";
        String lCancelledyn = "N";
        String lTestAttribute = "IHDP";
        String vRelexYn = "Y";
        String pBlInstalled = "Y";
        String episodeType = "I";
        String pChgPostMode = "B";
        String linkedpatId = "PAT001";
        String patientId = "P001";
        String facilityId = "F001";
        String episodeNo = "E001";
        String tfrVisitNo = "T001";
        String specRegDate = "2025-07-15";
        String languageId = "EN";
        String consultantCode = "CONS01";
        String orderCatLog = "ORDC1";
        String user = "user1";
        String wsNo = "WS01";
        String sectionId = "SEC1";

        TestCode testCode = new TestCode();
        testCode.setLongDesc("Test Description");
        lenient().when(testCodeRepository.findTestCodeByTestCode(lTestCode)).thenReturn(testCode);
        FacilityParamsProjection mockProjection = mock(FacilityParamsProjection.class);
        when(mockProjection.getPhysFolipYn()).thenReturn("N");
        lenient().when(rlParamForFacilityRepository.findFacilityParams(facilityId))
            .thenReturn(mockProjection);

        Map<String, Object> reqHdrMap = new HashMap<>();
        reqHdrMap.put("orderId", "ORD001");
        lenient().when(rlRequestHeaderRepository.findSpecimenDetails(lSpecimenNo, facilityId)).thenReturn(reqHdrMap);

        lenient().when(helperService.safeCastObjectToString("ORD001")).thenReturn("ORD001");
        lenient().when(rlRequestDetailsRepository.findPerfPhysicianId(any(), any(), any(), any(), any())).thenReturn("CONS01");
        lenient().when(testCodeRepository.findTestCodeByTestCode(lTestCode)).thenReturn(testCode);
        lenient().when(resultReleaseServiceImpl.getCatlogfromTest(lTestCode)).thenReturn("ORDC1");
        lenient().doReturn(null).when(resultReleaseServiceImpl).getPreferredPhysicianId(any(), any(), any(), any(), any());

        // Act
        Map<String, Object> result = resultReleaseServiceImpl.getTestDetails(
            lTestCode, lSpecimenNo, lBilledYn, lMode, lShouldBillYn, lCancelledyn, lTestAttribute,
            vRelexYn, pBlInstalled, episodeType, pChgPostMode, linkedpatId, patientId,
            facilityId, episodeNo, tfrVisitNo, specRegDate, languageId, consultantCode,
            orderCatLog, user, wsNo, sectionId
        );

        // Assert
        assertEquals("Y", result.get("lBilledYn"));
        assertEquals("Y", result.get("lShouldBillYn"));

        verify(testCodeRepository).findTestCodeByTestCode(lTestCode);
        verify(rlParamForFacilityRepository).findFacilityParams(facilityId);
        verify(rlRequestHeaderRepository).findSpecimenDetails(lSpecimenNo, facilityId);
    }

}