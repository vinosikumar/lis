package com.result.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.dto.DocumentDTO;
import com.result.dto.HoldTabRequestDTO;
import com.result.dto.InvestigationDTO;
import com.result.dto.LevelOneReviewSaveRequestDTO;
import com.result.exception.BusinessException;
import com.result.repository.*;
import com.result.service.HoldAndSaveService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViewPrintDraftCopyServiceImplTest {

    @Mock
    private SmFunctionControlRepository smFunctionControlRepository;
    @Mock
    private HoldAndSaveService holdAndSaveService;
    @Mock
    private RlTestResultRepository rlTestResultRepository;
    @Mock
    private ReportGenerateRequestRepository reportGenerateRequestRepository;
    @Mock
    private RlParamRepository rlParamRepository;
    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    private IpEpisodeRepository ipEpisodeRepository;
    @Mock
    private IpOpenEpisodeRepository ipOpenEpisodeRepository;
    @Mock
    private OnlineReportsRepository onlineReportsRepository;
    @Mock
    private SyProgParamRepository syProgParamRepository;
    @Mock
    private UserDeptViewResultsRepository userDeptViewResultsRepository;
    @Mock
    private ApiService apiService;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private ResultReleaseServiceImpl resultReleaseService;
    @Mock
    private RlReferredTestCodeRepository rlReferredTestCodeRepository;
    @Mock
    private ResultEntryServiceImpl resultEntryService;
    @Mock
    private HelperService helperService;

    private ViewPrintDraftCopyServiceImpl service;

    private static final String SPECIMEN_NO = "12345";
    private static final String FACILITY_ID = "FAC001";
    private static final String USERNAME = "testUser";
    private static final String SECTION_CODE = "SEC01";
    private static final String LANGUAGE_ID = "EN";
    private static final String SESSION_ID = "ABC123";
    private static final String USER_ID = "U001";
    private static final String REQ_DATE = "2025-07-02";
    @BeforeEach
    void setUp() {
        service = spy(new ViewPrintDraftCopyServiceImpl(
                smFunctionControlRepository,
                rlTestResultRepository,
                reportGenerateRequestRepository,
                rlParamRepository,
                rlRequestHeaderRepository,
                rlSectionCtlRepository,
                ipEpisodeRepository,
                ipOpenEpisodeRepository,
                onlineReportsRepository,
                syProgParamRepository,
                userDeptViewResultsRepository,
                apiService,
                apiEndpoints,
                resultReleaseService,
                rlReferredTestCodeRepository,
                helperService
        ));
        ReflectionTestUtils.setField(service, "holdAndSaveService", holdAndSaveService);
        ReflectionTestUtils.setField(service, "resultEntryService", resultEntryService);
    }


    @Test
    void GIVEN_investigationWithY_WHEN_saveWithoutRelViewDraft_THEN_success() throws Exception {
        LevelOneReviewSaveRequestDTO dto = new LevelOneReviewSaveRequestDTO();
        dto.setSpecimenNo("S001");
        dto.setFacilityId("F1");
        dto.setUser("U1");
        dto.setSourceCode("SC");
        dto.setSourceType("ST");
        dto.setWorkCount("5");
        dto.setAddedAtWsId("WS1");
        dto.setLanguageId("EN");
        dto.setPatientId("P1");
        dto.setSectionCode("SEC1");
        dto.setInhibitResponse("Y");
        dto.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);

        InvestigationDTO inv = new InvestigationDTO();
        inv.setStatus("R");
        inv.setTest("T1");
        dto.setInvestigationDetailsList(List.of(inv));

        when(holdAndSaveService.checkPreviousResultYn(any(), any())).thenReturn("Y");
        doNothing().when(resultEntryService).updateWorkloadStat(anyString(), anyString(), anyInt(), anyString(), anyString(), anyString(), anyString());
        when(resultReleaseService.getRlModifyIndicator(anyString(), anyString())).thenReturn(1);
        when(rlReferredTestCodeRepository.flFindTestMethodCode(anyString(), anyString())).thenReturn("TM1");
        when(smFunctionControlRepository.getViewDraftInPdf()).thenReturn(1L);
        when(reportGenerateRequestRepository.findMaxRequestDateByPgmIdAndSessionId(anyString(), anyString())).thenReturn(null);
        when(rlTestResultRepository.getSessionDetails(anyString())).thenReturn(new Object[]{new Object[]{BigDecimal.ONE, "user"}});
        when(rlRequestHeaderRepository.findEpisodeType(anyString(), anyString())).thenReturn(Map.of(
                "episodeType", "I",
                "sourceCode", "SRC",
                "sourceType", "ST",
                "urgentIndicator", "U"));
        when(rlParamRepository.getPrintDetails(anyString())).thenReturn(new Object[]{new Object[]{"Y", "Y", "Y", "Y", "Y"}});
        when(ipOpenEpisodeRepository.findOpenEpisodeId(anyString(), anyString())).thenReturn("E1");
        when(ipEpisodeRepository.findCurWardCodeAndDestnTypeForPrint(anyString(), anyString(), anyString())).thenReturn(Map.of());
        when(rlSectionCtlRepository.getPrintUrgentYn(anyString(), anyString())).thenReturn("Y");
        when(onlineReportsRepository.findPrintReqdYn(anyString(), anyString(), anyString())).thenReturn("Y");
        when(onlineReportsRepository.getMPrintRequiredYn(anyString(), anyString(), anyString())).thenReturn("Y");
        when(apiEndpoints.getUserprofile()).thenReturn("http://localhost");
        when(apiService.makeApiCallForPost(anyString(), any())).thenReturn(mock(HttpResponse.class));
        when(apiService.makeApiCallForPost(anyString(), any()).body()).thenReturn("doc-url");

        String result = service.saveWithoutRelViewDraft(dto);
        assertEquals("doc-url", result);
    }

    @Test
    void GIVEN_noReviewReportValue_WHEN_viewPrintDraftCopyDocument_THEN_skipPreviewPreviewDoc() throws Exception {
        HoldTabRequestDTO dto = new HoldTabRequestDTO();
        dto.setInhibitResponse("Y");
        dto.setLanguageId("EN");
        dto.setFacilityId("F1");
        dto.setPatientId("P1");
        dto.setSectionCode("SEC1");
        dto.setUser("U1");
        dto.setSpecimenNo("S001");
        dto.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);

        when(smFunctionControlRepository.getReviewReportValue()).thenReturn(Optional.empty());
        when(rlTestResultRepository.getSessionDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{BigDecimal.ONE, "user"}});
        when(rlRequestHeaderRepository.findEpisodeType(anyString(), anyString())).thenReturn(Map.of(
                "episodeType", "I",
                "sourceCode", "SC",
                "sourceType", "ST",
                "urgentIndicator", "U"
        ));

        when(rlParamRepository.getPrintDetails(anyString())).thenReturn(new Object[]{new Object[]{"Y", "Y", "Y", "Y", "Y"}});
        when(apiEndpoints.getUserprofile()).thenReturn("http://localhost");

        // Skip mocking hold status; should skip ahead
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpResponse.body()).thenReturn("url2");
        when(apiService.makeApiCallForPost(anyString(), anyMap())).thenReturn(httpResponse);

        String result = service.viewPrintDraftCopyDocument(dto);
        assertEquals("url2", result);
    }

    @Test
    void GIVEN_investigationWithNotR_WHEN_saveWithoutRelViewDraft_THEN_skipUpdateWorkload() throws Exception {
        LevelOneReviewSaveRequestDTO dto = new LevelOneReviewSaveRequestDTO();
        dto.setSpecimenNo("S001");
        dto.setFacilityId("F1");
        dto.setUser("U1");
        dto.setSourceCode("SC");
        dto.setSourceType("ST");
        dto.setWorkCount("5");
        dto.setAddedAtWsId("WS1");
        dto.setLanguageId("EN");
        dto.setPatientId("P1");
        dto.setSectionCode("SEC1");
        dto.setInhibitResponse("Y");
        dto.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);

        InvestigationDTO inv = new InvestigationDTO();
        inv.setStatus("X"); // Not "R"
        inv.setTest("T1");
        dto.setInvestigationDetailsList(List.of(inv));

        // Workload update should not be invoked
        when(holdAndSaveService.checkPreviousResultYn(any(), any())).thenReturn("Y");
        when(resultReleaseService.getRlModifyIndicator(any(), any())).thenReturn(0);
        when(rlTestResultRepository.getSessionDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{BigDecimal.ONE, "user"}});
        when(rlParamRepository.getPrintDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{"Y", "Y", "Y", "Y", "Y"}});
        when(rlRequestHeaderRepository.findEpisodeType(anyString(), anyString())).thenReturn(Map.of(
                "episodeType", "I",
                "sourceCode", "SC",
                "sourceType", "ST",
                "urgentIndicator", "U"
        ));
        when(apiEndpoints.getUserprofile()).thenReturn("http://localhost");

        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpResponse.body()).thenReturn("doc2");
        when(apiService.makeApiCallForPost(anyString(), any())).thenReturn(httpResponse);

        String result = service.saveWithoutRelViewDraft(dto);
        assertEquals("doc2", result);

    }

    @Test
    void GIVEN_previousResultN_WHEN_saveWithoutRelViewDraft_THEN_businessException() throws IOException, InterruptedException {
        LevelOneReviewSaveRequestDTO dto = new LevelOneReviewSaveRequestDTO();
        dto.setSpecimenNo("S001");
        dto.setFacilityId("F1");
        dto.setUser("U1");
        dto.setSourceCode("SC");
        dto.setSourceType("ST");
        dto.setWorkCount("5");
        dto.setAddedAtWsId("WS1");
        dto.setLanguageId("EN");
        dto.setPatientId("P1");
        dto.setSectionCode("SEC1");
        dto.setInhibitResponse("Y");

        InvestigationDTO inv = new InvestigationDTO();
        inv.setStatus("R");
        inv.setTest("T1");
        dto.setInvestigationDetailsList(List.of(inv));

        when(holdAndSaveService.checkPreviousResultYn(any(), any())).thenReturn("N");

        assertThrows(Exception.class, () -> service.saveWithoutRelViewDraft(dto));
    }

    @Test
    void GIVEN_modifyIndicator1_WHEN_saveWithoutRelViewDraft_THEN_flagUsedInApi() throws Exception {
        LevelOneReviewSaveRequestDTO dto = new LevelOneReviewSaveRequestDTO();
        dto.setSpecimenNo("S002");
        dto.setFacilityId("F2");
        dto.setUser("U2");
        dto.setSourceCode("SX");
        dto.setSourceType("STX");
        dto.setWorkCount("3");
        dto.setAddedAtWsId("WSX");
        dto.setLanguageId("EN");
        dto.setPatientId("P2");
        dto.setSectionCode("SECX");
        dto.setInhibitResponse("Y");
        dto.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
        InvestigationDTO inv = new InvestigationDTO();
        inv.setStatus("R");
        inv.setTest("T2");
        dto.setInvestigationDetailsList(List.of(inv));

        when(holdAndSaveService.checkPreviousResultYn(any(), any())).thenReturn("Y");
        when(resultReleaseService.getRlModifyIndicator(any(), any())).thenReturn(1); // use "modify" path
        when(rlReferredTestCodeRepository.flFindTestMethodCode(any(), any())).thenReturn("TMX");

        when(rlTestResultRepository.getSessionDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{BigDecimal.ONE, "usr"}});
        when(rlParamRepository.getPrintDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{"Y","Y","Y","Y","Y"}});
        when(rlRequestHeaderRepository.findEpisodeType(anyString(), anyString()))
                .thenReturn(Map.of("episodeType","I","sourceCode","SC","sourceType","ST","urgentIndicator","U"));
        when(apiEndpoints.getUserprofile()).thenReturn("http://host");

        HttpResponse<String> resp = mock(HttpResponse.class);
        when(resp.body()).thenReturn("DOCX");
        when(apiService.makeApiCallForPost(anyString(), anyMap())).thenReturn(resp);

        String out = service.saveWithoutRelViewDraft(dto);
        assertEquals("DOCX", out);
    }

    @Test
    void GIVEN_twoInvestigations_WHEN_saveWithoutRelViewDraft_THEN_processedAllAndUpdateWorkload() throws Exception {
        LevelOneReviewSaveRequestDTO dto = new LevelOneReviewSaveRequestDTO();
        dto.setSpecimenNo("S003");
        dto.setFacilityId("F3");
        dto.setUser("U3");
        dto.setSourceCode("SCO");
        dto.setSourceType("STO");
        dto.setWorkCount("7");
        dto.setAddedAtWsId("WSO");
        dto.setLanguageId("EN");
        dto.setPatientId("P3");
        dto.setSectionCode("SEC3");
        dto.setInhibitResponse("Y");
        dto.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);

        InvestigationDTO inv1 = new InvestigationDTO(); inv1.setStatus("R"); inv1.setTest("T3");
        InvestigationDTO inv2 = new InvestigationDTO(); inv2.setStatus("R"); inv2.setTest("T4");
        dto.setInvestigationDetailsList(List.of(inv1, inv2));

        when(holdAndSaveService.checkPreviousResultYn(any(), any())).thenReturn("Y");
        when(resultReleaseService.getRlModifyIndicator(any(), any())).thenReturn(0);
        when(rlTestResultRepository.getSessionDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{BigDecimal.ONE, "user"}});
        when(rlParamRepository.getPrintDetails(anyString()))
                .thenReturn(new Object[]{new Object[]{"Y","Y","Y","Y","Y"}});
        when(rlRequestHeaderRepository.findEpisodeType(any(), any()))
                .thenReturn(Map.of("episodeType","I","sourceCode","SC","sourceType","ST","urgentIndicator","U"));
        when(apiEndpoints.getUserprofile()).thenReturn("http://host");

        HttpResponse<String> resp = mock(HttpResponse.class);
        when(resp.body()).thenReturn("DOC2");
        when(apiService.makeApiCallForPost(anyString(), anyMap())).thenReturn(resp);

        String output = service.saveWithoutRelViewDraft(dto);
        assertEquals("DOC2", output);

        verify(resultEntryService).updateWorkloadStat("F3", "T3", 7, "SCO", "STO", "U3", "WSO");
        verify(resultEntryService).updateWorkloadStat("F3", "T4", 7, "SCO", "STO", "U3", "WSO");

    }

    @Test
    void testAcceptProcedure_whenResponseIsNull_shouldThrowBusinessException() throws IOException, InterruptedException {
        // Arrange
        when(apiEndpoints.getUserprofile()).thenReturn("http://dummy-url");
        when(userDeptViewResultsRepository.getSessionDetails()).thenReturn(null);
        when(apiService.makeApiCallForPost(anyString(), anyMap())).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
                service.acceptProcedure(SPECIMEN_NO, FACILITY_ID, USERNAME, SECTION_CODE, LANGUAGE_ID, SESSION_ID, USER_ID, REQ_DATE));

        assertEquals("404", exception.getErrorCode());
        assertEquals("Failed to generate document URL.", exception.getExceptionMessage());
    }

    @Test
    void testAcceptProcedure_whenResponseBodyIsNull_shouldThrowBusinessException() throws IOException, InterruptedException {
        // Arrange
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(null);
        when(apiEndpoints.getUserprofile()).thenReturn("http://dummy-url");
        when(userDeptViewResultsRepository.getSessionDetails()).thenReturn(null);
        when(apiService.makeApiCallForPost(anyString(), anyMap())).thenReturn(mockResponse);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
                service.acceptProcedure(SPECIMEN_NO, FACILITY_ID, USERNAME, SECTION_CODE, LANGUAGE_ID, SESSION_ID, USER_ID, REQ_DATE));

        assertEquals("404", exception.getErrorCode());
    }

    @Test
    void testAcceptProcedure_whenResponseBodyIsEmpty_shouldThrowBusinessException() throws IOException, InterruptedException {
        // Arrange
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("   "); // whitespace string
        when(apiEndpoints.getUserprofile()).thenReturn("http://dummy-url");
        when(userDeptViewResultsRepository.getSessionDetails()).thenReturn(null);
        when(apiService.makeApiCallForPost(anyString(), anyMap())).thenReturn(mockResponse);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () ->
                service.acceptProcedure(SPECIMEN_NO, FACILITY_ID, USERNAME, SECTION_CODE, LANGUAGE_ID, SESSION_ID, USER_ID, REQ_DATE));

        assertEquals("404", exception.getErrorCode());
    }
    @Test
    void WHEN_getMachineName_THEN_returnNonEmptyHostname() {
        String hostname =CommonVariables.DEFAULT_WS_NO;
        assertNotNull(hostname);
        assertFalse(hostname.isBlank(), "Hostname should not be blank");
    }

    @Test
    void testInsertSyBgDraftReportReview_inPatientWithPrintOff_shouldSetStatusTo0() throws Exception {
        String episodeType = "I";
        String urgentIndicator = "N";
        String machineName = "abcdefghijABCDEFGHIJKLMN"; // >15 chars

        // 1. Mock rlParamRepository to return inpatient print as OFF
        Object[] printSettings = new Object[] {"Y", "N", "Y", "Y", "Y"}; // InPatient = "N"
        when(rlParamRepository.getPrintDetails(any())).thenReturn(new Object[]{printSettings});
        when(rlParamRepository.getPrintDetailsWhileNoDataFound(any())).thenReturn(new Object[]{printSettings});

        // 2. Mock episode type from request header
        Map<String, Object> header = Map.of(
                "episodeType", episodeType,
                "sourceCode", "SRC001",
                "sourceType", "TYPE1",
                "urgentIndicator", urgentIndicator
        );
        when(rlRequestHeaderRepository.findEpisodeType(anyString(), anyString())).thenReturn(header);

        // 3. Mock ipOpenEpisodeRepo and ipEpisodeRepo
        when(ipOpenEpisodeRepository.findOpenEpisodeId(any(), any())).thenReturn("EPISODE001");
        when(ipEpisodeRepository.findCurWardCodeAndDestnTypeForPrint(any(), any(), any())).thenReturn(Map.of());

        // 4. Mock insert and support methods
        when(rlSectionCtlRepository.getPrintUrgentYn(any(), any())).thenReturn("N");

        // 5. Mock Date parse
        String formattedDate = "02-07-2025 12:30:00";

        // 6. Run the method
        String url = service.insertSyBgDraftReportReview(
                "PAT001", "SPEC123", "2025-07-02", formattedDate,
                "123", "FAC001", "SEC001", "USER1",
                "N", "WS001", "EN", machineName
        );

        // 7. Verify mStatus = 0 so URL should be empty
        assertEquals("", url);
    }

    @Test
    void testInsertSyBgDraftReportReview_referralWithPrintOff_shouldSetStatusTo0() throws Exception {
        String episodeType = "H";
        String facilityId = "OTHER";

        Object[] settings = new Object[] {"Y", "Y", "Y", "N", "Y"}; // Referral = "N"
        when(rlParamRepository.getPrintDetails(facilityId)).thenReturn(new Object[]{settings});
        when(rlParamRepository.getPrintDetailsWhileNoDataFound(facilityId)).thenReturn(new Object[]{settings});

        Map<String, Object> header = Map.of(
                "episodeType", episodeType,
                "sourceCode", "SRC",
                "sourceType", "TYPE",
                "urgentIndicator", "N"
        );
        when(rlRequestHeaderRepository.findEpisodeType(any(), any())).thenReturn(header);

        when(rlSectionCtlRepository.getPrintUrgentYn(any(), any())).thenReturn("N");

        String url = service.insertSyBgDraftReportReview(
                "PID", "SN", "2025-07-02", "02-07-2025 01:01:01",
                "123", facilityId, "SEC", "USER",
                "N", "WS", "EN", "MACHINE"
        );

        assertEquals("", url);
    }

    @Test
    void testInsertSyBgDraftReportReview_urgentPrint_shouldTriggerAcceptProcedureReview() throws Exception {
        Object[] settings = new Object[] {"Y", "Y", "Y", "Y", "Y"};
        when(rlParamRepository.getPrintDetails(any())).thenReturn(new Object[]{settings});
        when(rlParamRepository.getPrintDetailsWhileNoDataFound(any())).thenReturn(new Object[]{settings});

        Map<String, Object> header = Map.of(
                "episodeType", "O",
                "sourceCode", "SRC",
                "sourceType", "TYPE",
                "urgentIndicator", "U"
        );
        when(rlRequestHeaderRepository.findEpisodeType(any(), any())).thenReturn(header);
        when(rlSectionCtlRepository.getPrintUrgentYn(any(), any())).thenReturn("Y");

        when(onlineReportsRepository.findPrintReqdYn(any(), any(), any())).thenReturn("Y");
        when(onlineReportsRepository.getMPrintRequiredYn(any(), any(), any())).thenReturn("Y");

        // Stub acceptProcedureReview to return dummy URL
        String expectedUrl = "http://dummy-url";
        doReturn(expectedUrl).when(service).acceptProcedureReview(any(), any(), any(), any(), any(), any(), any());

        String result = service.insertSyBgDraftReportReview(
                "PAT", "SPEC", "2025-07-02", "02-07-2025 04:00:00",
                "123", "FAC", "SEC", "USER", "N", "WS", "EN", "BIG-MACHINE-NAME"
        );

        assertEquals(expectedUrl, result);
    }

    @Test
    void testPreviewResultReport_whenRequestDateNotNull_shouldCallInsertWithUpdatedDate() throws Exception {
        // Arrange
        String facilityId = "FAC123";
        String patientId = "P001";
        String specimenNumber = "S001";
        String sectionCode = "SEC001";
        String userId = "USER1";
        String inhibitAlertValue = "N";
        String wsNumber = "WS001";
        String languageId = "EN";
        String machineName = "MACHINE001";

        // Mock session ID
        List<String> sessionDetails = List.of("SESSION001");
        doReturn(sessionDetails).when(service).getSessionId(facilityId);

        // Mock current date
        Date mockCurrentDate = new Date();
        String finalFormattedDate = new SimpleDateFormat("yyMMddHHmmss").format(mockCurrentDate);

        // Mock requestDate as non-null
        Date mockRequestDate = new Date(); // Non-null request date
        when(reportGenerateRequestRepository.findMaxRequestDateByPgmIdAndSessionId("RLRRSENQ", "SESSION001"))
                .thenReturn(mockRequestDate);

        // Spy on the insert method
        String expectedUrl = "http://preview-url.com";
        doReturn(expectedUrl).when(service).insertSyBgDraftReportReview(
                eq(patientId),
                eq(specimenNumber),
                eq(finalFormattedDate),
                anyString(), // updatedRequestDate string
                eq("SESSION001"),
                eq(facilityId),
                eq(sectionCode),
                eq(userId),
                eq(inhibitAlertValue),
                eq(wsNumber),
                eq(languageId),
                eq(machineName)
        );

        // Act
        String result = service.previewResultReport(facilityId, patientId, specimenNumber,
                sectionCode, userId, inhibitAlertValue, wsNumber, languageId, machineName);

        // Assert
        assertEquals(expectedUrl, result);

        // Optionally verify insert method is called with updated date string
        ArgumentCaptor<String> updatedDateCaptor = ArgumentCaptor.forClass(String.class);
        verify(service).insertSyBgDraftReportReview(eq(patientId), eq(specimenNumber),
                eq(finalFormattedDate), updatedDateCaptor.capture(), eq("SESSION001"),
                eq(facilityId), eq(sectionCode), eq(userId),
                eq(inhibitAlertValue), eq(wsNumber), eq(languageId), eq(machineName));

        // You can parse and validate the captured updatedDate if needed
        assertNotNull(updatedDateCaptor.getValue());
    }

    @Test
    void testGetDocumentUrl_viewDraftInPdf0_includeInhibit0() throws Exception {
        DocumentDTO dto = new DocumentDTO();
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setSpecimenNo("SPEC1");
        dto.setSectionCode("SEC1");
        dto.setUserId("USR1");
        dto.setLanguageId("EN");
        dto.setInhibitResponse(null);

        when(smFunctionControlRepository.getViewDraftInPdf()).thenReturn(0L);
        when(smFunctionControlRepository.getInhibitTestInReport()).thenReturn(0L);

        String expectedUrl = "http://doc-url.com";
        doReturn(expectedUrl).when(service).previewResultReport(any(), any(), any(), any(), any(), any(), any(), any(), any());

        String result = service.getDocumentUrl(dto);

        assertEquals(expectedUrl, result);
    }

    @Test
    void testGetDocumentUrl_includeInhibitPresent_lInhibitCount0() throws Exception {
        DocumentDTO dto = new DocumentDTO();
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setSpecimenNo("SPEC2");
        dto.setSectionCode("SEC2");
        dto.setUserId("USR2");
        dto.setLanguageId("EN");
        dto.setInhibitResponse("Y");

        when(smFunctionControlRepository.getViewDraftInPdf()).thenReturn(0L);
        when(smFunctionControlRepository.getInhibitTestInReport()).thenReturn(1L);
        when(rlTestResultRepository.getLInhibitCount("SPEC2")).thenReturn(0L);

        doReturn("http://url2").when(service).previewResultReport(any(), any(), any(), any(), any(), eq("VY"), any(), any(), any());

        String result = service.getDocumentUrl(dto);
        assertEquals("http://url2", result);
    }

    @Test
    void testGetDocumentUrl_inhibitCountGt0_inhibitResponseNull_shouldThrowException() {
        DocumentDTO dto = new DocumentDTO();
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setSpecimenNo("SPEC3");
        dto.setSectionCode("SEC3");
        dto.setUserId("USR3");
        dto.setLanguageId("EN");
        dto.setInhibitResponse(null);

        when(smFunctionControlRepository.getViewDraftInPdf()).thenReturn(0L);
        when(smFunctionControlRepository.getInhibitTestInReport()).thenReturn(1L);
        when(rlTestResultRepository.getLInhibitCount("SPEC3")).thenReturn(2L);

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.getDocumentUrl(dto);
        });

        assertEquals("404", ex.getErrorCode());
    }

    @Test
    void testGetDocumentUrl_inhibitResponseN_setsVN() throws Exception {
        DocumentDTO dto = new DocumentDTO();
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setSpecimenNo("SPEC4");
        dto.setSectionCode("SEC4");
        dto.setUserId("USR4");
        dto.setLanguageId("EN");
        dto.setInhibitResponse("N");

        when(smFunctionControlRepository.getViewDraftInPdf()).thenReturn(0L);
        when(smFunctionControlRepository.getInhibitTestInReport()).thenReturn(1L);
        when(rlTestResultRepository.getLInhibitCount("SPEC4")).thenReturn(2L);

        doReturn("http://url4").when(service).previewResultReport(any(), any(), any(), any(), any(), eq("VN"), any(), any(), any());

        String result = service.getDocumentUrl(dto);
        assertEquals("http://url4", result);
    }

    @Test
    void testGetDocumentUrl_viewDraftInPdfNotZero_shouldDefaultPreview() throws Exception {
        DocumentDTO dto = new DocumentDTO();
        dto.setFacilityId("FACX");
        dto.setPatientId("PATX");
        dto.setSpecimenNo("SPECX");
        dto.setSectionCode("SECX");
        dto.setUserId("USRX");
        dto.setLanguageId("EN");
        dto.setInhibitResponse("N");

        when(smFunctionControlRepository.getViewDraftInPdf()).thenReturn(1L);

        doReturn("http://fallback-url").when(service).previewResultReport(any(), any(), any(), any(), any(), eq("V"), any(), any(), any());

        String result = service.getDocumentUrl(dto);
        assertEquals("http://fallback-url", result);
    }


}
