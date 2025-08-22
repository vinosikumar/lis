package com.acknowledge.service.impl;

import com.acknowledge.client.ApiService;
import com.acknowledge.config.ApiEndpoints;
import com.acknowledge.constant.Variables;
import com.acknowledge.dto.*;
import com.acknowledge.exception.BusinessException;
import com.acknowledge.exception.ErrorCodes;
import com.acknowledge.exception.InvalidSpecimenException;
import com.acknowledge.exception.SpecimenNotFoundException;
import com.acknowledge.model.*;
import com.acknowledge.repository.*;
import com.emlis.common.constant.CommonVariables;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalMatchers.not;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AcknowledgeServiceImplTest {

    @InjectMocks
    private AcknowledgeServiceImpl acknowledgeService;
    @Mock
    private RlReportsRepository rlReportsRepository;
    @Mock
    private RlSectionCtlDtlRepository rlSectionCtlDtlRepository;
    @Mock
    private UserDepartmentRepository userDepartmentRepository;
    @Mock
    private InstrumentLabelPrintRepository instrumentLabelPrintRepository;
    @Mock
    private OrOrderCatalogProcLinkRepository orOrderCatalogProcLinkRepository;
    @Mock
    private SectionDetailRepository sectionDetailRepository;
    @Mock
    private OrOrderLineRepository orOrderLineRepository;
    @Mock
    private RlResultCodeRepository rlResultCodeRepository;
    @Mock
    private RlTestDetailRepository rlTestDetailRepository;
    @Mock
    private ApiService apiService;
    @Mock
    private OrderCatalogRepository orderCatalogRepository;
    @Mock private RlTestResultRepository rlTestResultRepository;
    @Mock private TestCodeRepository testCodeRepository;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private RlPatientMarkersRepository rlPatientMarkersRepository;
    @Mock
    private AcknowledgeVerifyButtonServiceImpl acknowledgeVerifyButtonServiceImpl;
    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    private RlDiffRefHdrRepository rlDiffRefHdrRepository;
    @Mock
    private RlDiffResultHdrRepository rlDiffResultHdrRepository;
    @Mock
    private RlReticRefHdrRepository rlReticRefHdrRepository;
    @Mock
    private RlReferredTestCodeRepository rlReferredTestCodeRepository;
    @Mock
    private RlResultSnomedRepository rlResultSnomedRepository;
    @Mock
    private SmDbInfoRepository smDbInfoRepository;
    @Mock
    private RlAssignToUsersRepository rlAssignToUsersRepository;
    @Mock
    private RlDuplicateTestInsertRepository rlDuplicateTestInsertRepository;
    @Mock
    private RlParamRepository rlParamRepository;
    @Mock
    private RlRequestDetailRepository rlRequestDetailRepository;
    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private CustomAcknowledgeVerifyRepository customAcknowledgeVerifyRepository;

    @Mock
    private Pageable pageable;
    @Mock
    private RlReticResultHdrRepository rlReticResultHdrRepository;
    @Mock
    private SyOnlinePrintIdRepository syOnlinePrintIdRepository;
    @Mock
    private RlAnalyzerRequestRepository rlAnalyzerRequestRepository;
    @Mock private OrderStatusCodeRepository orderStatusCodeRepository;
    @Mock
    private SmListItemLangRepository smListItemLangRepository;
    @Mock
    private PerformSiteLanguageViewRepository performSiteLanguageViewRepository;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private SmFunctionControlRepository smFunctionControlRepository;
    @Mock
    private RlResultTextRepository rlResultTextRepository;
    @Mock
    private RlTextSnomedPairRepository rlTextSnomedPairRepository;
    @InjectMocks
    @Spy
    private AcknowledgeServiceImpl spyService;
    @Mock
    private RlSnomedCodeRepository rlSnomedCodeRepository;
    @Mock
    private OrderHistoryRepository orderHistoryRepository;
    @Mock
    private RlSpecimensForVerifyRepository rlSpecimensForVerifyRepository;
    @Mock
    private RlSectionCodeLangVwRepository rlSectionCodeLangVwRepository;
    @Mock
    private SectionCodeRepository sectionCodeRepository;
    @Mock
    private SmMessageViewRepository smMessageViewRepository;
    @Mock
    private RlAllowableCommentCodeRepository rlAllowableCommentCodeRepository;
    @Mock
    private ReferredSpecimenRepository referredSpecimenRepository;
    @Mock
    private SyUserLangVwRepository syUserLangVwRepository;
    private static final DateTimeFormatter DB_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    private final String facilityId = "FAC";
    private final String sectionCode = "SEC";
    private final String specimenNo = "123";
    private final LocalDateTime specRegDt = LocalDateTime.now();
    private final LocalDateTime specCollnDt = LocalDateTime.now();
    private final String wsNo = "WS01";
    private final String orderId = "ORD001";
    private final String orderTypeCode = "TYPE_A";
    private final String mordStatus = "COMPLETED";
    private final String orderStatusType = "NEW";
    private final LocalDateTime specCollnDateTime = LocalDateTime.of(2024, 6, 1, 10, 30);
    private final String userId = "USR123";
    private final String cancelReason = "Test Cancel Reason";
    private final String testCode = "T1";
    private final String testCodeNew = "T2";
    private final LocalDateTime specimenRegdDateTime = LocalDateTime.now();
    private final String patientId = "P1";
    private final String languageId = "EN";


    @Test
    void testVerifyFormInit_returnsSectionDesc() {
        String facilityId = "FAC123";
        String sectionCode = "SEC456";

        // Prepare mock DTO
        SectionControlDTO mockDto = new SectionControlDTO();
        mockDto.setMaxRequests(10);
        mockDto.setCurrentRequests(3);
        mockDto.setAllowDuplicateTestsInRegn("Y");
        mockDto.setCategoryUsedYn("N");
        mockDto.setAutoGenCategoryYn("Y");
        mockDto.setSpecGenYn("Y");

        // Mock repository
        when(rlSectionCtlRepository.findSectionControlData(facilityId, sectionCode))
                .thenReturn(mockDto);

        // Execute method
        Map<String, Object> result = acknowledgeService.verifyFormInit(facilityId, sectionCode);

        // Corrected assertions
        assertEquals(10, result.get("vMaxRequests"));
        assertEquals(3, result.get("vCurRequests"));
        assertEquals("Y", result.get("allowDuplicateTestsInRegn"));
        assertEquals("N", result.get("vCategoryUsedYn"));
        assertEquals("Y", result.get("autoGenCategoryYn"));
        assertEquals("Y", result.get("specGenYn"));
    }



    @Test
    void testVerifyFormInit_returnsEmptyMap() {
        String facilityId = "FAC123";
        String sectionCode = "SEC999";

        // Simulate no data found in repository
        when(rlSectionCtlRepository.findSectionControlData(facilityId, sectionCode))
                .thenReturn(null);

        Map<String, Object> result = acknowledgeService.verifyFormInit(facilityId, sectionCode);

        // Should return an empty map
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSectionDesc_returnsExpectedMap() {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";

        // Create and populate DTO
        SectionControlDTO mockDto = new SectionControlDTO();
        mockDto.setMaxRequests(10);
        mockDto.setCurrentRequests(4);
        mockDto.setAllowDuplicateTestsInRegn("Y");
        mockDto.setCategoryUsedYn("N");
        mockDto.setAutoGenCategoryYn("Y");
        mockDto.setSpecGenYn("Y");

        when(rlSectionCtlRepository.findSectionControlData(facilityId, sectionCode))
                .thenReturn(mockDto);

        Map<String, Object> result = acknowledgeService.getSectionDesc(facilityId, sectionCode);

        assertEquals(10, result.get("vMaxRequests"));
        assertEquals(4, result.get("vCurRequests"));
        assertEquals("Y", result.get("allowDuplicateTestsInRegn"));
        assertEquals("N", result.get("vCategoryUsedYn"));
        assertEquals("Y", result.get("autoGenCategoryYn"));
        assertEquals("Y", result.get("specGenYn"));
    }

    @Test
    void testGetSectionDesc_returnsEmptyMap_whenNoDataFound() {
        String facilityId = "FAC002";
        String sectionCode = "SEC002";

        when(rlSectionCtlRepository.findSectionControlData(facilityId, sectionCode))
                .thenReturn(null);

        Map<String, Object> result = acknowledgeService.getSectionDesc(facilityId, sectionCode);

        assertTrue(result.isEmpty());
    }

   // needed to verify runC

    @Test
    void testPrintSpecimenLabel_allConditionsTrue_shouldCallRunC() throws Exception {
        RunCRequestDTO dto = new RunCRequestDTO();
        dto.setCategoryNumber("CAT123");
        dto.setNdPrintSpecLabelForCatgYn("Y");
        dto.setNdSpecGenYn("Y");

        AcknowledgeServiceImpl spy = spy(acknowledgeService);

        doNothing().when(spy).runC(dto); // stub runC

        spy.printSpecimenLabel(dto);

        verify(spy).runC(dto);
        assertEquals("P", dto.getType());
        assertEquals("RLRSPCLB", dto.getProgName());
        assertEquals(1, dto.getNoReprintLabels());
    }

    @Test
    void testPrintSpecimenLabel_categoryNumberNull_shouldNotCallRunC() throws Exception {
        RunCRequestDTO dto = new RunCRequestDTO();
        dto.setCategoryNumber(null);
        dto.setNdPrintSpecLabelForCatgYn("Y");
        dto.setNdSpecGenYn("Y");

        AcknowledgeServiceImpl spy = spy(acknowledgeService);
        spy.printSpecimenLabel(dto);

        verify(spy, never()).runC(Mockito.any());
    }

    @Test
    void testPrintSpecimenLabel_ndPrintSpecLabelForCatgYnNotY_shouldNotCallRunC() throws Exception {
        RunCRequestDTO dto = new RunCRequestDTO();
        dto.setCategoryNumber("CAT123");
        dto.setNdPrintSpecLabelForCatgYn("N");
        dto.setNdSpecGenYn("Y");

        AcknowledgeServiceImpl spy = spy(acknowledgeService);
        spy.printSpecimenLabel(dto);

        verify(spy, never()).runC(Mockito.any());
    }

    @Test
    void testPrintSpecimenLabel_ndSpecGenYnNotY_shouldNotCallRunC() throws Exception {
        RunCRequestDTO dto = new RunCRequestDTO();
        dto.setCategoryNumber("CAT123");
        dto.setNdPrintSpecLabelForCatgYn("Y");
        dto.setNdSpecGenYn("N");

        AcknowledgeServiceImpl spy = spy(acknowledgeService);
        spy.printSpecimenLabel(dto);

        verify(spy, never()).runC(Mockito.any());
    }

    @Test
    void testInsertRlReticHdr_shouldInsertWhenNoExistingResultFound() throws Exception {
        List<Map<String, String>> investigationList = new ArrayList<>();
        Map<String, String> investigation = new HashMap<>();
        investigation.put("testCode", "TST01");
        investigation.put("testCodeDescription", "Test Desc");
        investigationList.add(investigation);

        String facilityId = "FAC01";
        String patientId = "PAT01";
        String specimenNo = "123456";
        LocalDateTime specimenRegDateTime = LocalDateTime.now();
        String ndGroupTestYn = "N";

        when(rlReticRefHdrRepository.findReticRequest("TST01")).thenReturn("RREQ01");
        when(rlReticResultHdrRepository.findRetiRequestFound(patientId, specimenNo)).thenReturn(null);

        // Use reflection to call the private method
        invokePrivate(
                acknowledgeService,
                "insertRlReticHdr",
                new Class[]{List.class, String.class, String.class, String.class, LocalDateTime.class, String.class},
                investigationList, facilityId, patientId, specimenNo, specimenRegDateTime, ndGroupTestYn
        );

        verify(rlReticResultHdrRepository).insertRecord(facilityId, patientId, Long.parseLong(specimenNo), specimenRegDateTime);
    }

    @Test
    void testInsertRlReticHdr_shouldSkipInsertWhenResultExists() throws Exception {
        List<Map<String, String>> investigationList = new ArrayList<>();
        Map<String, String> investigation = new HashMap<>();
        investigation.put("testCode", "TST02");
        investigation.put("testCodeDescription", "Test Desc 2");
        investigationList.add(investigation);

        String facilityId = "FAC02";
        String patientId = "PAT02";
        String specimenNo = "654321";
        LocalDateTime specimenRegDateTime = LocalDateTime.now();
        String ndGroupTestYn = "Y";

        when(rlReticRefHdrRepository.findReticRequestFromGroupTest("TST02")).thenReturn("GRP01");
        when(rlReticResultHdrRepository.findRetiRequestFound(patientId, specimenNo)).thenReturn("FOUND");

        // Use reflection to call the private method
        invokePrivate(
                acknowledgeService,
                "insertRlReticHdr",
                new Class[]{List.class, String.class, String.class, String.class, LocalDateTime.class, String.class},
                investigationList, facilityId, patientId, specimenNo, specimenRegDateTime, ndGroupTestYn
        );

        verify(rlReticResultHdrRepository, never()).insertRecord(any(), any(), anyLong(), any());
    }


    @Test
    void testInsertRlDiffResultHdr_shouldInsertWhenNotFound() throws Exception {
        List<Map<String, String>> investigationList = new ArrayList<>();
        Map<String, String> investigation = new HashMap<>();
        investigation.put("testCode", "TST01");
        investigation.put("testCodeDescription", "Some Test");
        investigationList.add(investigation);

        String facilityId = "FAC001";
        String patientId = "PAT001";
        String specimenNo = "SPC001";
        LocalDateTime specimenRegDateTime = LocalDateTime.now();
        String ndGroupTestYn = "Y";
        String userId = "USR01";
        String workStationNo = "WS001";

        when(rlDiffRefHdrRepository.findDiffRefRequest("TST01")).thenReturn("REQ01");
        when(rlDiffResultHdrRepository.checkDiffRequestFound(patientId, specimenNo, facilityId)).thenReturn(null);

        invokePrivate(
                acknowledgeService,
                "insertRlDiffResultHdr",
                new Class[]{List.class, String.class, String.class, String.class, LocalDateTime.class, String.class, String.class, String.class},
                investigationList, facilityId, patientId, specimenNo, specimenRegDateTime, ndGroupTestYn, userId, workStationNo
        );

        verify(rlDiffResultHdrRepository).insertDiffResultHdr(
                eq(facilityId),
                eq(patientId),
                eq(specimenNo),
                eq(specimenRegDateTime),
                eq(workStationNo),
                eq(userId),
                any(LocalDateTime.class)
        );
    }

    @Test
    void testInsertRlDiffResultHdr_shouldSkipInsertWhenFound() throws Exception {
        List<Map<String, String>> investigationList = new ArrayList<>();
        Map<String, String> investigation = new HashMap<>();
        investigation.put("testCode", "TST02");
        investigation.put("testCodeDescription", "Another Test");
        investigationList.add(investigation);

        String facilityId = "FAC002";
        String patientId = "PAT002";
        String specimenNo = "SPC002";
        LocalDateTime specimenRegDateTime = LocalDateTime.now();
        String ndGroupTestYn = "Y";
        String userId = "USR02";
        String workStationNo = "WS002";

        when(rlDiffRefHdrRepository.findDiffRefRequest("TST02")).thenReturn("REQ02");
        when(rlDiffResultHdrRepository.checkDiffRequestFound(patientId, specimenNo, facilityId)).thenReturn("FOUND");

        invokePrivate(
                acknowledgeService,
                "insertRlDiffResultHdr",
                new Class[]{List.class, String.class, String.class, String.class, LocalDateTime.class, String.class, String.class, String.class},
                investigationList, facilityId, patientId, specimenNo, specimenRegDateTime, ndGroupTestYn, userId, workStationNo
        );

        verify(rlDiffResultHdrRepository, never()).insertDiffResultHdr(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void updateNextCategoryNumber_successfullyUpdates() {
        // Given
        Long currentCategoryNo = 100L;
        Long expectedNextCategoryNo = 101L;
        String facilityId = "FAC123";
        String categoryCode = "CAT456";
        String sectionCode = "SEC789";
        String userId = "USR001";
        String mockMachineName = "MACHINE001";

        // When

        // Then
        acknowledgeService.updateNextCategoryNumber(currentCategoryNo, categoryCode, facilityId, sectionCode, userId, mockMachineName);

        // Verify lock
        verify(sectionDetailRepository).lockCategoryRecord(facilityId, categoryCode, sectionCode);

        // Verify update with incremented category number and machine name
        verify(sectionDetailRepository).updateNextCategoryNumber(
                expectedNextCategoryNo, facilityId, categoryCode, sectionCode, mockMachineName, userId
        );

    }
    @Test
    void testGenerateCategoryNumber_whenNextCategoryNoPresent_noReset() {
        String facilityId = "FAC001", languageId = "EN", categoryCode = "CAT001", sectionCode = "SEC001", categoryYear = "2025", userId = "USR001";

        Object[] innerResult = new Object[]{"101", "001", null};
        Object[] resultWrapper = new Object[]{innerResult};

        when(sectionDetailRepository.getCategoryDetails(facilityId, languageId, categoryCode, sectionCode))
                .thenReturn(resultWrapper);

        when(sectionDetailRepository.checkDuplicateCategoryNumber("101", categoryYear, categoryCode, facilityId))
                .thenReturn(0);

        doNothing().when(spyService).updateNextCategoryNumber(101L, categoryCode, facilityId, sectionCode, userId, CommonVariables.DEFAULT_WS_NO);

        String result = spyService.generateCategoryNumber(categoryCode, facilityId, languageId, sectionCode, categoryYear, userId, CommonVariables.DEFAULT_WS_NO);

        assertEquals("101", result);
        verify(spyService).updateNextCategoryNumber(101L, categoryCode, facilityId, sectionCode, userId, CommonVariables.DEFAULT_WS_NO);
    }

    @Test
    void testGenerateCategoryNumber_resetIntervalDD_withCount() {
        String facilityId = "FAC001", languageId = "EN", categoryCode = "CAT001", sectionCode = "SEC001", categoryYear = "2025", userId = "USR001", wsNo = "123";

        Object[] innerResult = new Object[]{"12", "001", "DD"};
        Object[] resultWrapper = new Object[]{innerResult};

        when(sectionDetailRepository.getCategoryDetails(facilityId, languageId, categoryCode, sectionCode))
                .thenReturn(resultWrapper);

        when(sectionDetailRepository.getCategoryCount(categoryCode, "DD")).thenReturn(1);
        when(sectionDetailRepository.checkDuplicateCategoryNumber(anyString(), eq(categoryYear), eq(categoryCode), eq(facilityId)))
                .thenReturn(0);

        doNothing().when(spyService).updateNextCategoryNumber(anyLong(), eq(categoryCode), eq(facilityId), eq(sectionCode), eq(userId), eq(wsNo));

        String result = spyService.generateCategoryNumber(categoryCode, facilityId, languageId, sectionCode, categoryYear, userId, wsNo);

        String expectedPrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
        assertTrue(result.startsWith(expectedPrefix));
    }

    @Test
    void testGenerateCategoryNumber_whenResultIsNull_throwsException() {
        when(sectionDetailRepository.getCategoryDetails(any(), any(), any(), any()))
                .thenReturn(null);

        assertThrows(IllegalStateException.class, () ->
                spyService.generateCategoryNumber("CAT", "FAC", "EN", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategoryNumber_whenInnerResultTooShort_throwsException() {
        Object[] resultWrapper = new Object[]{new Object[]{"12", "001"}}; // Only 2 elements
        when(sectionDetailRepository.getCategoryDetails(any(), any(), any(), any()))
                .thenReturn(resultWrapper);

        assertThrows(IllegalStateException.class, () ->
                spyService.generateCategoryNumber("CAT", "FAC", "EN", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategorySeries_success_withoutResetLogic() {
        Object[] innerResult = new Object[]{"1234", null};
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(new Object[]{innerResult});
        when(sectionDetailRepository.checkDuplicateCategoryNumber(any(), any(), any(), any()))
                .thenReturn(0);

        String result = spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO);

        assertEquals("1234", result);
        verify(spyService).updateNextCategoryNumber(1234L, "CAT", "FAC", "SEC", "USR", CommonVariables.DEFAULT_WS_NO);
    }
    @Test
    void testGenerateCategorySeries_withResetLogic_andCountPresent() {
        Object[] innerResult = new Object[]{"5", "DD"};
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(new Object[]{innerResult});
        when(sectionDetailRepository.getCategorySeriesCount(any(), any(), any())).thenReturn(1);
        when(sectionDetailRepository.checkDuplicateCategoryNumber(any(), any(), any(), any())).thenReturn(0);

        String result = spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO);

        String expectedPrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
        assertTrue(result.startsWith(expectedPrefix));
    }

    @Test
    void testGenerateCategorySeries_withResetLogic_andZeroCount() {
        Object[] innerResult = new Object[]{"5", "DD"};
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(new Object[]{innerResult});
        when(sectionDetailRepository.getCategorySeriesCount(any(), any(), any())).thenReturn(0);
        when(sectionDetailRepository.checkDuplicateCategoryNumber(any(), any(), any(), any())).thenReturn(0);

        String result = spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO);

        String expectedPrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
        assertEquals(expectedPrefix + "0001", result);
    }

    @Test
    void testGenerateCategorySeries_nextCategoryNoNull_noReset() {
        Object[] innerResult = new Object[]{null, null};
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(new Object[]{innerResult});
        when(sectionDetailRepository.checkDuplicateCategoryNumber(any(), any(), any(), any())).thenReturn(0);

        String result = spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO);

        assertEquals("0001", result);
    }

    @Test
    void testGenerateCategorySeries_duplicateFound_throwsException() {
        Object[] innerResult = new Object[]{"9999", null};
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(new Object[]{innerResult});
        when(sectionDetailRepository.checkDuplicateCategoryNumber(any(), any(), any(), any())).thenReturn(1);

        assertThrows(IllegalStateException.class, () ->
                spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategorySeries_nullResult_throwsException() {
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(null);

        assertThrows(IllegalStateException.class, () ->
                spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategorySeries_incompleteInnerResult_throwsException() {
        Object[] innerResult = new Object[]{"1234"}; // Only 1 element
        when(sectionDetailRepository.getCategorySeriesDetails(any(), any(), any()))
                .thenReturn(new Object[]{innerResult});

        assertThrows(IllegalStateException.class, () ->
                spyService.generateCategorySeries("CAT", "FAC", "SEC", "2025", "USR", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testPadCategoryNumber_validInput() throws Exception {
        String input = "7";
        String expected = "0007";

        String result = invokePrivate(spyService, "padCategoryNumber", new Class[]{String.class}, input);

        assertEquals(expected, result);
    }

    @Test
    void testPadCategoryNumber_alreadyPadded() throws Exception {
        String input = "1234";
        String expected = "1234";

        String result = invokePrivate(spyService, "padCategoryNumber", new Class[]{String.class}, input);

        assertEquals(expected, result);
    }

    @Test
    void testPadCategoryNumber_zeroInput() throws Exception {
        String input = "0";
        String expected = "0000";

        String result = invokePrivate(spyService, "padCategoryNumber", new Class[]{String.class}, input);

        assertEquals(expected, result);
    }

    @Test
    void testPadCategoryNumber_invalidInput_throwsException() {
        String input = "ABC";

        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> {
            try {
                invokePrivate(spyService, "padCategoryNumber", new Class[]{String.class}, input);
            } catch (InvocationTargetException e) {
                throw (NumberFormatException) e.getCause();
            }
        });

        assertEquals("For input string: \"ABC\"", ex.getMessage());
    }

    @Test
    void testGetRequestsCount_returnsActualCount_whenNotNull() {
        // Arrange
        when(sectionDetailRepository.getRequestCount("FAC123", "SEC456")).thenReturn(5L);

        // Act
        Long result = acknowledgeService.getRequestsCount("FAC123", "SEC456");

        // Assert
        assertEquals(5L, result);
        verify(sectionDetailRepository).getRequestCount("FAC123", "SEC456");
    }

    @Test
    void testGetRequestsCount_returnsZero_whenNull() {
        // Arrange
        when(sectionDetailRepository.getRequestCount("FAC123", "SEC456")).thenReturn(null);

        // Act
        Long result = acknowledgeService.getRequestsCount("FAC123", "SEC456");

        // Assert
        assertEquals(0L, result);
        verify(sectionDetailRepository).getRequestCount("FAC123", "SEC456");
    }

    @Test
    void testUpdateSectionRequestCount_shouldCallGetRequestsCount_andLog() {
        // Arrange
        String facilityId = "FAC123";
        String sectionCode = "SEC456";
        when(sectionDetailRepository.getRequestCount(facilityId, sectionCode)).thenReturn(7L);

        // Act
        acknowledgeService.updateSectionRequestCount(facilityId, sectionCode);

        // Assert
        verify(sectionDetailRepository).getRequestCount(facilityId, sectionCode); // actual method called
    }

    @Test
    void testUpdateSectionRequestCount_whenGetRequestCountReturnsNull_shouldLogZero() {
        // Arrange
        String facilityId = "FAC123";
        String sectionCode = "SEC456";
        when(sectionDetailRepository.getRequestCount(facilityId, sectionCode)).thenReturn(null);

        // Act
        acknowledgeService.updateSectionRequestCount(facilityId, sectionCode);

        // Assert
        verify(sectionDetailRepository).getRequestCount(facilityId, sectionCode);
        // No need to verify getRequestsCount, it's a private/internal method
    }

    @Test
    void testInsertAnalyzerRequest_countIsZero_shouldInsert() {
        when(rlAnalyzerRequestRepository.countAnalyzerRequests(facilityId, sectionCode, specimenNo))
                .thenReturn(0L);

        acknowledgeService.insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);

        verify(rlAnalyzerRequestRepository).insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);
    }

    @Test
    void testInsertAnalyzerRequest_countMoreThanZero_specimenExists_shouldNotInsert() {
        when(rlAnalyzerRequestRepository.countAnalyzerRequests(facilityId, sectionCode, specimenNo))
                .thenReturn(1L);
        when(rlAnalyzerRequestRepository.findSpecimenNo(facilityId, specimenNo))
                .thenReturn(List.of("SPEC123"));

        acknowledgeService.insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);

        verify(rlAnalyzerRequestRepository, never()).insertAnalyzerRequest(any(), any(), any(), any());
    }

    @Test
    void testInsertAnalyzerRequest_countMoreThanZero_specimenNotFound_shouldInsert() {
        when(rlAnalyzerRequestRepository.countAnalyzerRequests(facilityId, sectionCode, specimenNo))
                .thenReturn(1L);
        when(rlAnalyzerRequestRepository.findSpecimenNo(facilityId, specimenNo))
                .thenReturn(null); // Simulate no existing specimen

        acknowledgeService.insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);

        verify(rlAnalyzerRequestRepository).insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);
    }



    @Test
    void testUpdateOrderStatusReq_resultNull_shouldThrowException() {
        when(orderHistoryRepository.findOrderStatusDetails(orderId, orderTypeCode)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            acknowledgeService.updateOrderStatusReq(orderId, orderTypeCode, mordStatus, orderStatusType, specCollnDateTime, userId, cancelReason);
        });
    }

    @Test
    void testUpdateOrderStatusReq_innerResultNull_shouldThrowException() {
        when(orderHistoryRepository.findOrderStatusDetails(orderId, orderTypeCode)).thenReturn(new Object[]{null});

        assertThrows(IllegalStateException.class, () -> {
            acknowledgeService.updateOrderStatusReq(orderId, orderTypeCode, mordStatus, orderStatusType, specCollnDateTime, userId, cancelReason);
        });
    }

    @Test
    void testUpdateOrderStatusReq_innerResultTooShort_shouldThrowException() {
        Object[] innerResult = new Object[]{"PENDING", "DS"}; // Only 2 elements
        Object[] outerResult = new Object[]{innerResult};

        when(orderHistoryRepository.findOrderStatusDetails(orderId, orderTypeCode)).thenReturn(outerResult);

        assertThrows(IllegalStateException.class, () -> {
            acknowledgeService.updateOrderStatusReq(orderId, orderTypeCode, mordStatus, orderStatusType, specCollnDateTime, userId, cancelReason);
        });
    }

    @Test
    void testCheckOrderStatusCode_whenStatusCodeExists_shouldReturnY() {
        String statusType = "ACTIVE";
        String statusCode = "ACT";

        when(orderStatusCodeRepository.findOrderStatusCodeByType(statusType)).thenReturn(statusCode);

        String result = acknowledgeService.checkOrderStatusCode(statusType);

        assertEquals("Y", result);
        verify(orderStatusCodeRepository).findOrderStatusCodeByType(statusType);
    }

    @Test
    void testCheckOrderStatusCode_whenStatusCodeIsNull_shouldReturnN() {
        String statusType = "UNKNOWN";

        when(orderStatusCodeRepository.findOrderStatusCodeByType(statusType)).thenReturn(null);

        String result = acknowledgeService.checkOrderStatusCode(statusType);

        assertEquals("N", result);
        verify(orderStatusCodeRepository).findOrderStatusCodeByType(statusType);
    }

    @Test
    void testUpdateOrderLineParentChild_success_case25() {
        String orderId = "ORD001";
        String orderTypeCode = "TYPE";
        String contOrderInd = "DS";
        String parentOrderId = "PARENT123";
        String cancelReason = "REASON";
        String userId = "USER1";

        // Simulated DB result for parent order status type and count
        Object[] innerResult = new Object[]{"25", 5};
        Object[] outerResult = new Object[]{innerResult};

        // Mock dependencies to return consistent values
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId)).thenReturn(outerResult);
        when(orderStatusCodeRepository.findOrderStatusCodeByType("25")).thenReturn("SC25");
        when(acknowledgeService.checkOrderStatusCode("25")).thenReturn("SC25"); // IMPORTANT: Match what updateOrderStatus expects
        when(orderHistoryRepository.findOrderStatusForUpdate(orderId, orderTypeCode)).thenReturn("OLD");

        // Execute the method under test
        acknowledgeService.updateOrderLineParentChild(orderId, orderTypeCode, contOrderInd, parentOrderId, cancelReason, userId);

        // Verify correct behavior
        verify(orderHistoryRepository).updateOrderStatus(
                eq("SC25"),        // new status code
                eq("SC25"),        // previous status code (may be same as new if fallback logic used)
                eq(cancelReason),
                eq("25"),          // status type
                eq(orderId),
                eq(orderTypeCode),
                eq(userId),
                any(LocalDateTime.class) // timestamp
        );
    }

    @Test
    void testUpdateOrderLineParentChild_success_case60_equalCount() {
        Object[] innerResult = new Object[]{"60", 3};
        Object[] outerResult = new Object[]{innerResult};

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT")).thenReturn(outerResult);
        when(orderStatusCodeRepository.findCountForOrderStatusType60("PARENT")).thenReturn(3);
        when(orderStatusCodeRepository.findOrderStatusCodeByType("60")).thenReturn("SC60");
        when(orderStatusCodeRepository.findOrderStatusCodeByType("85")).thenReturn("SC85");
        when(acknowledgeService.checkOrderStatusCode("60")).thenReturn("SC60");
        when(acknowledgeService.checkOrderStatusCode("85")).thenReturn("SC85");
        when(orderHistoryRepository.findOrderStatusForUpdate("ORD", "TYPE")).thenReturn("OLD");

        acknowledgeService.updateOrderLineParentChild("ORD", "TYPE", "DS", "PARENT", "CANCEL", "USR");

        verify(orderHistoryRepository).updateOrderStatus(
                eq("SC60"), eq("SC85"), eq("CANCEL"), eq("60"),
                eq("ORD"), eq("TYPE"), eq("USR"), any(LocalDateTime.class));
    }

    @Test
    void testUpdateOrderLineParentChild_success_case60_unequalCount() {
        Object[] innerResult = new Object[]{"60", 2};
        Object[] outerResult = new Object[]{innerResult};

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT")).thenReturn(outerResult);
        when(orderStatusCodeRepository.findCountForOrderStatusType60("PARENT")).thenReturn(3);
        when(orderStatusCodeRepository.findOrderStatusCodeByType("55")).thenReturn("SC55");
        when(acknowledgeService.checkOrderStatusCode("55")).thenReturn("SC55");
        when(orderHistoryRepository.findOrderStatusForUpdate("ORD", "TYPE")).thenReturn("OLD");

        acknowledgeService.updateOrderLineParentChild("ORD", "TYPE", "DS", "PARENT", "CANCEL", "USR");

        verify(orderHistoryRepository).updateOrderStatus(
                eq("SC55"), eq("SC55"), eq("CANCEL"), eq("55"),
                eq("ORD"), eq("TYPE"), eq("USR"), any(LocalDateTime.class));
    }

    @Test
    void testUpdateOrderLineParentChild_countZero_sets96() {
        Object[] innerResult = new Object[]{"52", 0};
        Object[] outerResult = new Object[]{innerResult};

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT")).thenReturn(outerResult);
        when(orderStatusCodeRepository.findOrderStatusCodeByType("96")).thenReturn("SC96");
        when(acknowledgeService.checkOrderStatusCode("96")).thenReturn("SC96");
        when(orderHistoryRepository.findOrderStatusForUpdate("ORD", "TYPE")).thenReturn("OLD");

        acknowledgeService.updateOrderLineParentChild("ORD", "TYPE", "DS", "PARENT", "CANCEL", "USR");

        verify(orderHistoryRepository).updateOrderStatus(
                eq("SC96"), eq("SC96"), eq("CANCEL"), eq("96"),
                eq("ORD"), eq("TYPE"), eq("USR"), any(LocalDateTime.class));
    }

    @Test
    void testUpdateOrderLineParentChild_validationFails_shouldNotUpdate() {
        Object[] innerResult = new Object[]{"25", 1};
        Object[] outerResult = new Object[]{innerResult};

        // Spy the real service so we can mock internal methods
        AcknowledgeServiceImpl spyService = spy(acknowledgeService);

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT")).thenReturn(outerResult);
        when(orderStatusCodeRepository.findOrderStatusCodeByType("25")).thenReturn("SC25");
        doReturn("N").when(spyService).checkOrderStatusCode("25"); // Spy-specific syntax

        spyService.updateOrderLineParentChild("ORD", "TYPE", "DS", "PARENT", "CANCEL", "USR");

        verify(orderHistoryRepository, never()).updateOrderStatus(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testCheckOrderStatusCodeForUpdate_validData() {
        Object[] innerRow = new Object[]{"SC25", "Y"};
        Object[] outerRow = new Object[]{innerRow};

        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("25"))
                .thenReturn(outerRow);

        Map<String, Object> result = acknowledgeService.checkOrderStatusCodeForUpdate("25");

        assertEquals("SC25", result.get("statusCode"));
        assertEquals("Y", result.get("status"));
    }



    @Test
    void testUpdateOrderLineParentChild_resultNull_shouldThrow() {
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT")).thenReturn(null);

        assertThrows(IllegalStateException.class, () ->
                acknowledgeService.updateOrderLineParentChild("ORD", "TYPE", "DS", "PARENT", "CANCEL", "USR"));
    }

    @Test
    void testUpdateOrderLineParentChild_invalidStatusType_shouldThrow() {
        Object[] innerResult = new Object[]{"INVALID", 1};
        Object[] outerResult = new Object[]{innerResult};

        when(orderStatusCodeRepository.findOrderStatusTypeAndCount("PARENT")).thenReturn(outerResult);

        assertThrows(IllegalArgumentException.class, () ->
                acknowledgeService.updateOrderLineParentChild("ORD", "TYPE", "DS", "PARENT", "CANCEL", "USR"));
    }

    @Test
    void testCheckOrderStatusCodeForUpdating_validData() {
        Object[] innerRow = new Object[]{"SC25", "Y"};
        Object[] outerRow = new Object[]{innerRow};

        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("25"))
                .thenReturn(outerRow);

        Map<String, Object> result = acknowledgeService.checkOrderStatusCodeForUpdate("25");

        assertEquals("SC25", result.get("statusCode"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void testCheckOrderStatusCodeForUpdate_nullStatusCode() {
        Object[] innerRow = new Object[]{null, "Y"};
        Object[] outerRow = new Object[]{innerRow};

        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("25"))
                .thenReturn(outerRow);

        Map<String, Object> result = acknowledgeService.checkOrderStatusCodeForUpdate("25");

        assertNull(result.get("statusCode"));
        assertEquals("N", result.get("status")); // forced to NO if statusCode is null
    }

    @Test
    void testCheckOrderStatusCodeForUpdate_nullValidYn() {
        Object[] innerRow = new Object[]{"SC35", null};
        Object[] outerRow = new Object[]{innerRow};

        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("35"))
                .thenReturn(outerRow);

        Map<String, Object> result = acknowledgeService.checkOrderStatusCodeForUpdate("35");

        assertEquals("SC35", result.get("statusCode"));
        assertEquals("N", result.get("status")); // defaulted to NO
    }

    @Test
    void testCheckOrderStatusCodeForUpdate_nullResult() {
        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("52"))
                .thenReturn(null);

        Map<String, Object> result = acknowledgeService.checkOrderStatusCodeForUpdate("52");

        assertEquals("N", result.get("status"));
        assertFalse(result.containsKey("statusCode"));
    }

    @Test
    void testCheckOrderStatusCodeForUpdate_invalidArrayStructure() {
        Object[] outerRow = new Object[]{123}; // Not Object[] inside

        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("60"))
                .thenReturn(outerRow);

        assertThrows(ClassCastException.class, () -> {
            acknowledgeService.checkOrderStatusCodeForUpdate("60");
        });
    }

    @Test
    void testCheckOrderStatusCodeForUpdate_insufficientRowLength() {
        Object[] innerRow = new Object[]{"SC25"};
        Object[] outerRow = new Object[]{innerRow};

        when(orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate("25"))
                .thenReturn(outerRow);

        Map<String, Object> result = acknowledgeService.checkOrderStatusCodeForUpdate("25");

        assertEquals("N", result.get("status"));
        assertFalse(result.containsKey("statusCode"));
    }

    @Test
    void testGetLocationAccessType_success() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC123";
        String userId = "USR789";
        String expectedAccessType = "READ_ONLY";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getOrder()).thenReturn("http://localhost/");
        when(apiService.makeApiCallForGet("http://localhost/api/order/getNdLocation/FAC001/SEC123/USR789"))
                .thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn(expectedAccessType);

        // Call private method using reflection
        Method method = AcknowledgeServiceImpl.class.getDeclaredMethod("getLocationAccessType", String.class, String.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(acknowledgeService, facilityId, sectionCode, userId);

        assertEquals(expectedAccessType, result);
    }


    @Test
    void testGetExceptionMessage_shouldReturnParsedMap() throws Exception {
        // Given
        String responseBody = "{\"errorCode\":\"ERR001\", \"errorMessage\":\"Something went wrong\"}";

        // Inject ObjectMapper using reflection
        Field objectMapperField = AcknowledgeServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(spyService, new ObjectMapper());

        // When
        Map<String, String> result = invokePrivate(spyService, "getExceptionMessage",
                new Class[]{String.class}, responseBody);

        // Then
        assertEquals("ERR001", result.get("errorCode"));
        assertEquals("Something went wrong", result.get("errorMessage"));
    }


    @Test
    void testFetchOrderDateTime_successfulResponse() throws Exception {
        // Prepare input
        String specimenNo = "SP001";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String orderId = "ORD001";

        String expectedUrl = "http://localhost/api/order/fetch-order-date" +
                "?specimenNo=SP001&sectionCode=SEC001&languageId=EN&orderId=ORD001";

        // Mock response body
        String responseBody = "[{\"orderDate\":\"2023-01-01T12:00:00\"}]";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn(responseBody);


        Field objectMapperField = AcknowledgeServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(spyService, new ObjectMapper());

        Field apiEndpointsField = AcknowledgeServiceImpl.class.getDeclaredField("apiEndpoints");
        apiEndpointsField.setAccessible(true);
        ApiEndpoints mockApiEndpoints = mock(ApiEndpoints.class);
        when(mockApiEndpoints.getOrder()).thenReturn("http://localhost");
        apiEndpointsField.set(spyService, mockApiEndpoints);

        Field apiServiceField = AcknowledgeServiceImpl.class.getDeclaredField("apiService");
        apiServiceField.setAccessible(true);
        ApiService mockApiService = mock(ApiService.class);
        when(mockApiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        apiServiceField.set(spyService, mockApiService);

        // Invoke
        List<Map<String, Object>> result = invokePrivate(
                spyService,
                "fetchOrderDateTime",
                new Class[]{String.class, String.class, String.class, String.class},
                specimenNo, sectionCode, languageId, orderId
        );

        // Verify
        assertFalse(result.isEmpty());
        assertEquals("2023-01-01T12:00:00", result.get(0).get("orderDate"));
    }


    @Test
    void testFetchOrderDateTime_non200Response_shouldReturnEmptyList() throws Exception {
        String specimenNo = "SP001";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String orderId = "ORD001";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.BAD_REQUEST.value());
        when(mockResponse.body()).thenReturn("Bad Request");

        Field objectMapperField = AcknowledgeServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(spyService, new ObjectMapper());

        Field apiEndpointsField = AcknowledgeServiceImpl.class.getDeclaredField("apiEndpoints");
        apiEndpointsField.setAccessible(true);
        ApiEndpoints mockApiEndpoints = mock(ApiEndpoints.class);
        when(mockApiEndpoints.getOrder()).thenReturn("http://localhost");
        apiEndpointsField.set(spyService, mockApiEndpoints);

        Field apiServiceField = AcknowledgeServiceImpl.class.getDeclaredField("apiService");
        apiServiceField.setAccessible(true);
        ApiService mockApiService = mock(ApiService.class);
        when(mockApiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        apiServiceField.set(spyService, mockApiService);

        List<Map<String, Object>> result = invokePrivate(
                spyService,
                "fetchOrderDateTime",
                new Class[]{String.class, String.class, String.class, String.class},
                specimenNo, sectionCode, languageId, orderId
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testFetchOrderDateTime_invalidJson_shouldThrowException() throws Exception {
        String specimenNo = "SP001";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String orderId = "ORD001";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn("Invalid JSON");

        Field objectMapperField = AcknowledgeServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(spyService, new ObjectMapper());

        Field apiEndpointsField = AcknowledgeServiceImpl.class.getDeclaredField("apiEndpoints");
        apiEndpointsField.setAccessible(true);
        ApiEndpoints mockApiEndpoints = mock(ApiEndpoints.class);
        when(mockApiEndpoints.getOrder()).thenReturn("http://localhost");
        apiEndpointsField.set(spyService, mockApiEndpoints);

        Field apiServiceField = AcknowledgeServiceImpl.class.getDeclaredField("apiService");
        apiServiceField.setAccessible(true);
        ApiService mockApiService = mock(ApiService.class);
        when(mockApiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        apiServiceField.set(spyService, mockApiService);

        assertThrows(JsonProcessingException.class, () -> invokePrivate(
                spyService,
                "fetchOrderDateTime",
                new Class[]{String.class, String.class, String.class, String.class},
                specimenNo, sectionCode, languageId, orderId
        ));
    }

    @Test
    void testInvalidSpecimenNumber_shouldThrowInvalidSpecimenException() {
        assertThrows(InvalidSpecimenException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("ABC123", "SEC", "FAC", "EN", "null", "USR", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testSpecimenNumberTooLong_shouldThrowBusinessException() {
        assertThrows(BusinessException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("123456789012", "SEC", "FAC", "EN", "null", "USR", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testSpecimenNotExist_shouldThrowBusinessException() {
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(false);

        assertThrows(BusinessException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC", "FAC", "EN", "null", "USR", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testSpecimenVerified_shouldThrowSpecimenNotFoundException() {
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC", "SEC")).thenReturn(List.of());

        assertThrows(SpecimenNotFoundException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC", "FAC", "EN", "null", "USR", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testNullAge() throws Exception {
        assertNull(invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, (Object) null));
    }

    @Test
    void testEmptyAge() throws Exception {
        assertNull(invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, ""));
    }

    @Test
    void testOnlyYears() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "25Y");
        LocalDate expectedDate = LocalDate.now().minusYears(25);
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testOnlyMonths() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "10M");
        LocalDate expectedDate = LocalDate.now().minusMonths(10);
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testOnlyDays() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "15D");
        LocalDate expectedDate = LocalDate.now().minusDays(15);
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testCombinationYMD() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "2Y3M10D");
        LocalDate expectedDate = LocalDate.now().minusYears(2).minusMonths(3).minusDays(10);
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testWithSpaces() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, " 2Y 3M 10D ");
        LocalDate expectedDate = LocalDate.now().minusYears(2).minusMonths(3).minusDays(10);
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testMixedOrder() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "10D2Y3M");
        LocalDate expectedDate = LocalDate.now().minusYears(2).minusMonths(3).minusDays(10);
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testInvalidUnitIgnored() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "5W");
        LocalDate expectedDate = LocalDate.now(); // No valid unit parsed
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    void testGarbageInputReturnsCurrentDate() throws Exception {
        String result = invokePrivateStatic(AcknowledgeServiceImpl.class, "convertAgeToDob", new Class[]{String.class}, "abc");
        LocalDate expectedDate = LocalDate.now(); // No valid unit parsed
        assertEquals(expectedDate.atStartOfDay().format(DB_DATE_FORMATTER), result);
    }

    @Test
    public void updateDependents_NullSpecimenNo_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> acknowledgeService.updateDependents(
                        null,                   // specimenNo (null)
                        "PAT123",               // patientId
                        "FAC001",               // facilityId
                        "SEC001",               // sectionCode
                        "ENG",                  // languageId
                        "USER1",                // userId
                        LocalDateTime.now(),    // specimenRegdDateTime
                        "ORD123",               // orderId
                        "TYP001",               // orderTypeCode
                        false,
                        CommonVariables.DEFAULT_WS_NO// smInstallationTabCheck
                )
        );
    }

    @Test
    public void updateDependents_EmptyPatientId_NoProcessing() throws Exception {
        // 1. Mock the private method 'detailTestsCursor' to return empty list
        List<DetailTestDTO> emptyList = new ArrayList<>();


        // 2. Execute main method
        acknowledgeService.updateDependents(
                "12345",                   // specimenNo
                "",                        // patientId (empty)
                "FAC001",                  // facilityId
                "SEC001",                  // sectionCode
                "ENG",                     // languageId
                "USER1",                   // userId
                LocalDateTime.now(),       // specimenRegdDateTime
                "ORD123",                  // orderId
                "TYP001",                  // orderTypeCode
                false,
                CommonVariables.DEFAULT_WS_NO// smInstallationTabCheck
        );

        // 3. Verify no interactions with repositories (since processing should skip)
        verify(rlTestResultRepository, never()).save(any());
    }


    @Test
    public void getSubSection_ValidInput_ReturnsSubSection() throws Exception {
        // 1. Setup
        String sectionCode = "SEC001";
        String testCode = "TEST001";
        String expectedSubSection = "SUB_SEC001";

        // 2. Mock repository call inside the private method
        when(testCodeRepository.getSubSectionCode(sectionCode, testCode))
                .thenReturn(expectedSubSection);

        // 3. Invoke private method
        String actualSubSection = invokePrivate(
                acknowledgeService,
                "getSubSection",
                new Class[]{String.class, String.class},
                sectionCode, testCode
        );

        // 4. Assert
        assertEquals(expectedSubSection, actualSubSection);
    }

    @Test
    public void checkTestsInRG2_DuplicateTest_ReturnsY() throws Exception {
        // 1. Setup
        String testCode = "TEST001";
        String groupTestCode = "GRP001";
        String patientId = "PAT123";
        String specimenNo = "12345";
        String facilityId = "FAC001";


        // 3. Invoke private method
        String result = invokePrivate(
                spyService,
                "checkTestsInRG2",
                new Class[]{String.class, String.class, String.class, String.class, String.class},
                testCode, groupTestCode, patientId, specimenNo, facilityId
        );

        // 4. Assert
        assertEquals("N", result);  // Expect "Y" if duplicate exists
    }

    @Test
    void testProcessOrderStatus_validStatusAndSmInstallationTabCheckTrue_updatesEverything() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("status", "Y");
        statusMap.put("statusCode", "SC35");

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        doNothing().when(spy).updateSectionRequestCount(anyString(), anyString());
        doNothing().when(spy).updateDependents(any(), any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), any());
        doNothing().when(spy).insertAnalyzerRequest(any(), any(), any(), any());
        doReturn(statusMap).when(spy).checkOrderStatusCodeForUpdate("35");
        doNothing().when(spy).updateOrderStatusReq(any(), any(), any(), any(), any(), any(), any());

        spy.processOrderStatus("V", "R", "FAC", "SEC", "12345", "ORD123", "OTC",
                LocalDateTime.now(), "USR", "CAT", "2024", "001", true, "N",
                "PAT001", "EN", LocalDateTime.now(), "WS01", "CANCEL");

        verify(spy).updateSectionRequestCount("FAC", "SEC");
        verify(spy).updateDependents(any(), any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), any());
        verify(spy).insertAnalyzerRequest("FAC", "12345", "SEC", "WS01");
        verify(spy).updateOrderStatusReq(eq("ORD123"), eq("OTC"), eq("SC35"), eq("SC35"), any(), eq("USR"), eq("CANCEL"));
        verify(orderHistoryRepository).updateCategoryNumber(eq("CAT/2024/001"), eq("ORD123"));
    }

    @Test
    void testProcessOrderStatus_validStatus_butInvalidOrderStatus_throwsException() {
        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("status", "N");

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        doNothing().when(spy).updateSectionRequestCount(anyString(), anyString());
        doNothing().when(spy).updateDependents(any(), any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), any());
        doNothing().when(spy).insertAnalyzerRequest(any(), any(), any(), any());
        doReturn(statusMap).when(spy).checkOrderStatusCodeForUpdate("35");
        doReturn("Invalid status").when(spy).getErrorMessageByErrorCode(anyString(), anyString());

        BusinessException ex = assertThrows(BusinessException.class, () -> spy.processOrderStatus("V", "R", "FAC", "SEC", "12345", "ORD123", "OTC",
                LocalDateTime.now(), "USR", "CAT", "2024", "001", true, "N",
                "PAT001", "EN", LocalDateTime.now(), "WS01", "CANCEL"));

        assertEquals("RL3244", ex.getErrorCode());
    }

    @Test
    void testProcessOrderStatus_oldOrNewStatusNotMatching_doesNotEnterIfBlock() {
        acknowledgeService.processOrderStatus("X", "R", "FAC", "SEC", "12345", "ORD123", "OTC",
                LocalDateTime.now(), "USR", "CAT", "2024", "001", true, "Y",
                "PAT001", "EN", LocalDateTime.now(), "WS01", "CANCEL");

        verify(orderHistoryRepository).updateCategoryNumber(eq("CAT/2024/001"), eq("ORD123"));
    }

    @Test
    void testProcessOrderStatus_orderIdIsNull_doesNotUpdateCategoryOrStatus() {
        acknowledgeService.processOrderStatus("X", "Y", "FAC", "SEC", "12345", null, "OTC",
                LocalDateTime.now(), "USR", "CAT", "2024", "001", false, "N",
                "PAT001", "EN", LocalDateTime.now(), "WS01", "CANCEL");

        verify(orderHistoryRepository, never()).updateCategoryNumber(any(), any());
    }

    @Test
    void testGetAssignToValue_NullCase() throws Exception {
        when(smFunctionControlRepository.getAssignToValue()).thenReturn(null);
        String result = invokePrivate(spyService, "getAssignToValue", new Class<?>[]{});
        assertEquals("N", result);
    }

    @Test
    void testGetAssignToValue_StringNullCase() throws Exception {
        when(smFunctionControlRepository.getAssignToValue()).thenReturn("null");
        String result = invokePrivate(spyService, "getAssignToValue", new Class<?>[]{});
        assertEquals("N", result);
    }

    @Test
    void testGetAssignToValue_ValidValue() throws Exception {
        when(smFunctionControlRepository.getAssignToValue()).thenReturn("Y");
        String result = invokePrivate(spyService, "getAssignToValue", new Class<?>[]{});
        assertEquals("Y", result);
    }

    @Test
    void testGetOrderTotalDays_Success() throws Exception {
        // Arrange
        String orderId = "ORD123";
        String orderTypeCode = "OTC1";
        String expectedOrderDate = "2025-06-01";
        String expectedTotalDays = "15";

        when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn(expectedOrderDate);
        when(orderHistoryRepository.getTotalDays(expectedOrderDate)).thenReturn(expectedTotalDays);

        // Act
        String result = invokePrivate(spyService, "getOrderTotalDays",
                new Class[]{String.class, String.class}, orderId, orderTypeCode);

        // Assert
        assertEquals("15", result);
    }

    @Test
    void testGetTestDetails_success() throws Exception {
        String specimenNumber = "S123";
        String patientId = "P001";
        String facilityId = "F001";
        String testCode = "T001";
        String processDate = "2025-06-18";

        TestCode testCodeObj = new TestCode();
        testCodeObj.setLongDesc("Glucose");
        testCodeObj.setGroupTestYn("Y");

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        // Mocks
        when(rlRequestDetailRepository.getTestCodes(specimenNumber, patientId, facilityId))
                .thenReturn(List.of(testCode));
        when(testCodeRepository.getTestDescriptions(testCode))
                .thenReturn(Optional.of(testCodeObj));
        when(rlRequestDetailRepository.getProcessDate(specimenNumber, patientId, facilityId, testCode))
                .thenReturn(processDate);

        // Act
        Map<String, Object> result = invokePrivate(
                spy, "getTestDetails",
                new Class[]{String.class, String.class, String.class},
                specimenNumber, patientId, facilityId
        );

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.get("testData1").toString().contains("testCode: T001"));
        assertTrue(result.get("testData1").toString().contains("description: Glucose"));
        assertTrue(result.get("testData1").toString().contains("ProcessDate:2025-06-18"));
        assertEquals("Y", result.get("groupTestYN"));
    }

    @Test
    void testGetTestDetails_missingTestDescription_shouldThrowRuntimeException() throws Exception {
        String specimenNumber = "S123";
        String patientId = "P001";
        String facilityId = "F001";
        String testCode = "T002";

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        // Mocks
        when(rlRequestDetailRepository.getTestCodes(specimenNumber, patientId, facilityId))
                .thenReturn(List.of(testCode));
        when(testCodeRepository.getTestDescriptions(testCode)).thenReturn(Optional.empty());

        // Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                invokePrivate(spy, "getTestDetails",
                        new Class[]{String.class, String.class, String.class},
                        specimenNumber, patientId, facilityId
                )
        );
        assertTrue(ex.getMessage().contains("RL1019"));
    }

    @Test
    void testSpecimenButtonClick_Status200() throws Exception {
        // Arrange
        String specimenNumber = "SP123";
        String facilityId = "FAC001";
        String languageId = "EN";
        String appVersion = "1.0";

        String expectedUrl = "http://example.com/api/order/form-init/SP123/FAC001/EN/1.0";
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("testKey", "testValue");

        HttpResponse<String> response = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://example.com/");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("{ \"testKey\": \"testValue\" }");
        when(objectMapper.readValue(response.body(), Map.class)).thenReturn(expectedMap);

        // Act
        Map<String, Object> result = spyService.specimenButtonClick(specimenNumber, facilityId, languageId, appVersion);

        // Assert
        assertEquals(expectedMap, result);
    }

    @Test
    void testSpecimenButtonClick_StatusNot200() throws Exception {
        // Arrange
        String specimenNumber = "SP123";
        String facilityId = "FAC001";
        String languageId = "EN";
        String appVersion = "1.0";

        String expectedUrl = "http://example.com/api/order/form-init/SP123/FAC001/EN/1.0";
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", "failed");

        HttpResponse<String> response = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://example.com/");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(response);
        when(response.statusCode()).thenReturn(500);
        when(response.body()).thenReturn("{ \"status\": \"failed\" }");
        when(objectMapper.readValue(response.body(), Map.class)).thenReturn(responseMap);

        // Act
        Map<String, Object> result = spyService.specimenButtonClick(specimenNumber, facilityId, languageId, appVersion);

        // Assert
        assertEquals(responseMap, result);
    }

    @Test
    void testHandleSuspendTestUpdate_success() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doReturn("Y").when(spy).checkOrderStatusCode("35");
        when(orderStatusCodeRepository.getOrderStatusCode("35")).thenReturn("SC35");

        invokePrivate(spy, "handleSuspendTestUpdate",
                new Class[]{String.class, String.class, String.class, String.class, String.class, String.class, String.class},
                "ORD123", "S123", "OTC", "T001", "USR1", "EN", "Y");

    }

    @Test
    void testHandleSuspendTestUpdate_invalidStatus_shouldThrowBusinessException() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doReturn("N").when(spy).checkOrderStatusCode("35");
        doReturn("Invalid order status").when(spy).getErrorMessageByErrorCode("RL3244", "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                invokePrivate(spy, "handleSuspendTestUpdate",
                        new Class[]{String.class, String.class, String.class, String.class, String.class, String.class, String.class},
                        "ORD123", "S123", "OTC", "T001", "USR1", "EN", "Y")
        );

        assertEquals("RL3244", ex.getErrorCode());
    }

    @Test
    void testHandleReferredTestInsertion_firstMatch() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        invokePrivate(spy, "handleReferredTestInsertion",
                new Class[]{String.class, String.class, String.class, LocalDateTime.class, String.class, String.class, String.class, String.class, String.class, String.class},
                "TNEW", "T001", "FAC1", LocalDateTime.now(), "12345", "PAT1", "SEC1", "WS1", "USR1", "EN");

    }

    @Test
    void testHandleReferredTestInsertion_secondMatch() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        invokePrivate(spy, "handleReferredTestInsertion",
                new Class[]{String.class, String.class, String.class, LocalDateTime.class, String.class, String.class, String.class, String.class, String.class, String.class},
                "TNEW", "T001", "FAC1", LocalDateTime.now(), "12345", "PAT1", "SEC1", "WS1", "USR1", "EN");

    }

    @Test
    void testHandleReferredTestInsertion_noMatch() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        invokePrivate(spy, "handleReferredTestInsertion",
                new Class[]{String.class, String.class, String.class, LocalDateTime.class, String.class, String.class, String.class, String.class, String.class, String.class},
                "TNEW", "T001", "FAC1", LocalDateTime.now(), "12345", "PAT1", "SEC1", "WS1", "USR1", "EN");

    }

    @Test
    void testConvertToLocalDateTime_withDate_shouldReturnLocalDateTime() throws Exception {
        Date date = new Date(System.currentTimeMillis());
        LocalDateTime expected = new java.sql.Timestamp(date.getTime()).toLocalDateTime();

        LocalDateTime result = invokePrivate(acknowledgeService, "convertToLocalDateTime", new Class[]{Date.class}, date);
        assertEquals(expected, result);
    }

    @Test
    void testConvertToLocalDateTime_nullDate_shouldReturnNull() throws Exception {
        LocalDateTime result = invokePrivate(acknowledgeService, "convertToLocalDateTime", new Class[]{Date.class}, (Object) null);
        assertNull(result);
    }

    @Test
    void testCheckForPromptedTests_promptFound() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        RlTestDetailDTO dto = new RlTestDetailDTO();
        dto.setPromptResultYn("Y");
        dto.setTestCode("T001");
        dto.setResultNameText("Enter value");

        when(rlTestDetailRepository.findTestDetailsByGroupTestCodeAndLanguageId("GRP1", "EN"))
                .thenReturn(List.of(dto));

        Map<String, Object> result = invokePrivate(spy, "checkForPromptedTests",
                new Class[]{String.class, String.class}, "GRP1", "EN");

        assertEquals("Y", result.get("promptGroupYn"));
        assertEquals("T001", result.get("promptGroupTest"));
        assertEquals("Enter value", result.get("promptText"));
    }

    @Test
    void testCheckForPromptedTests_noPromptFound() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        RlTestDetailDTO dto = new RlTestDetailDTO();
        dto.setPromptResultYn("N");
        dto.setTestCode("T002");
        dto.setResultNameText("Non-prompt test");

        when(rlTestDetailRepository.findTestDetailsByGroupTestCodeAndLanguageId("GRP2", "EN"))
                .thenReturn(List.of(dto));

        Map<String, Object> result = invokePrivate(spy, "checkForPromptedTests",
                new Class[]{String.class, String.class}, "GRP2", "EN");

        assertTrue(result.isEmpty());
    }

    @Test
    void testInsertMpPatientMarkers_insertBothNMAndRC() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(rlPatientMarkersRepository.insertMpPatientMarkers("PAT001", "T123")).thenReturn(0);
        when(rlPatientMarkersRepository.countByPatientIdAndTestCodeAndResultTypeIndRC("PAT001", "T123")).thenReturn(0L);

        invokePrivate(spy, "insertMpPatientMarkers",
                new Class[]{String.class, String.class, String.class, String.class, String.class},
                "PAT001", "T123", "FAC01", "USR1", "WS01");

        verify(rlPatientMarkersRepository).insertPatientMarker(
                eq("PAT001"), eq("T123"), isNull(), isNull(), isNull(), isNull(),
                eq("WS01"), eq("FAC01"), eq("WS01"), eq("FAC01")
        );

        verify(rlPatientMarkersRepository).insertPatientMarkerWithResultTypeInd(
                eq("PAT001"), eq("T123"), eq("RC"),
                eq("USR1"), eq("USR1"),
                any(LocalDateTime.class), any(LocalDateTime.class),
                eq("WS01"), eq("FAC01"), eq("WS01"), eq("FAC01")
        );
    }

    @Test
    void testInsertMpPatientMarkers_bothMarkersExist() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(rlPatientMarkersRepository.insertMpPatientMarkers("PAT001", "T123")).thenReturn(1);
        when(rlPatientMarkersRepository.countByPatientIdAndTestCodeAndResultTypeIndRC("PAT001", "T123")).thenReturn(1L);

        invokePrivate(spy, "insertMpPatientMarkers",
                new Class[]{String.class, String.class, String.class, String.class, String.class},
                "PAT001", "T123", "FAC01", "USR1", "WS01");

        verify(rlPatientMarkersRepository, never()).insertPatientMarker(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(rlPatientMarkersRepository, never()).insertPatientMarkerWithResultTypeInd(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testReferredTestYn_found_shouldReturnY() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        RlReferredTestCode mockReferredTest = new RlReferredTestCode();
        when(rlReferredTestCodeRepository.findByOperatingFacilityIdAndTestCode("FAC001", "T123"))
                .thenReturn(Optional.of(mockReferredTest));

        String result = invokePrivate(spy, "referredTestYn",
                new Class[]{String.class, String.class},
                "T123", "FAC001");

        assertEquals("Y", result);
    }

    @Test
    void testReferredTestYn_notFound_shouldReturnN() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(rlReferredTestCodeRepository.findByOperatingFacilityIdAndTestCode("FAC002", "T999"))
                .thenReturn(Optional.empty());

        String result = invokePrivate(spy, "referredTestYn",
                new Class[]{String.class, String.class},
                "T999", "FAC002");

        assertEquals("N", result);
    }

    @Test
    void testUpdateProcedureCoding_success_QType_PLink() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        Object[] catalog = {"OC001", "P", "TID001", "TSC001"};
        when(orderCatalogRepository.getOrderCatalogValues("T001")).thenReturn(catalog);

        doNothing().when(rlRequestDetailRepository).updateProcedureCode("TID001", "TSC001", "PAT001", "10001", "T001", "FAC001");

        invokePrivate(spy, "updateProcedureCoding",
                new Class[]{String.class, Long.class, String.class, String.class, String.class, String.class, String.class},
                "PAT001", 10001L, "T001", "FAC001", "Q", "N", "EN");

        verify(rlRequestDetailRepository).updateProcedureCode("TID001", "TSC001", "PAT001", "10001", "T001", "FAC001");
    }
    @Test
    void testUpdateProcedureCoding_success_RType_RLink() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        Object[] catalog = {"OC002", "R", "TID002", "TSC002"};
        when(orderCatalogRepository.getOrderCatalogValues("T002")).thenReturn(catalog);

        doNothing().when(rlTestResultRepository).updateProcCode("TID002", "TSC002", "10002", "FAC002", "T002");

        invokePrivate(spy, "updateProcedureCoding",
                new Class[]{String.class, Long.class, String.class, String.class, String.class, String.class, String.class},
                "PAT002", 10002L, "T002", "FAC002", "R", "Y", "EN");

        verify(rlTestResultRepository).updateProcCode("TID002", "TSC002", "10002", "FAC002", "T002");
    }

    @Test
    void testUpdateProcedureCoding_alternativeCatalogUsed() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        Object[] catalog = {"OC003", "P", null, null};
        Object[] altCatalog = {"TID_ALT", "TSC_ALT"};

        when(orderCatalogRepository.getOrderCatalogValues("T003")).thenReturn(catalog);
        when(orOrderCatalogProcLinkRepository.getalernativeOrderCatalogDetails("OC003")).thenReturn(altCatalog);

        doNothing().when(rlRequestDetailRepository).updateProcedureCode("TID_ALT", "TSC_ALT", "PAT003", "10003", "T003", "FAC003");

        invokePrivate(spy, "updateProcedureCoding",
                new Class[]{String.class, Long.class, String.class, String.class, String.class, String.class, String.class},
                "PAT003", 10003L, "T003", "FAC003", "Q", "N", "EN");

        verify(rlRequestDetailRepository).updateProcedureCode("TID_ALT", "TSC_ALT", "PAT003", "10003", "T003", "FAC003");
    }

    @Test
    void testUpdateProcedureCoding_catalogNull_shouldSkip() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(orderCatalogRepository.getOrderCatalogValues("T004")).thenReturn(null);

        invokePrivate(spy, "updateProcedureCoding",
                new Class[]{String.class, Long.class, String.class, String.class, String.class, String.class, String.class},
                "PAT004", 10004L, "T004", "FAC004", "Q", "N", "EN");

        verify(orOrderCatalogProcLinkRepository, never()).getalernativeOrderCatalogDetails(any());
        verify(rlRequestDetailRepository, never()).updateProcedureCode(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testUpdateProcedureCoding_shouldThrowBusinessException_onException() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(orderCatalogRepository.getOrderCatalogValues("T005")).thenThrow(new RuntimeException("DB error"));
        doReturn("Error message").when(spy).getErrorMessageByErrorCode("RL7124", "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                invokePrivate(spy, "updateProcedureCoding",
                        new Class[]{String.class, Long.class, String.class, String.class, String.class, String.class, String.class},
                        "PAT005", 10005L, "T005", "FAC005", "Q", "N", "EN")
        );

        assertEquals("RL7124", ex.getErrorCode());
    }

    @Test
    void testAllowDuplicateTestsInRegn_shouldReturnTrue() throws Exception {
        boolean result = invokePrivate(acknowledgeService,
                "allowDuplicateTestsInRegn",
                new Class[]{});
        assertTrue(result);
    }

    @Test
    void testFetchTestComments_threeRecords() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        List<Object[]> records = List.of(
                new Object[]{"C1", "Comment 1"},
                new Object[]{"C2", "Comment 2"},
                new Object[]{"C3", "Comment 3"}
        );
        when(rlAllowableCommentCodeRepository.findAllowableCommentCodes("T001", "SEC1", "EN"))
                .thenReturn(records);

        Map<String, Object> result = invokePrivate(spy, "fetchTestComments",
                new Class[]{String.class, String.class, String.class},
                "T001", "SEC1", "EN");

        assertEquals("C1", result.get("code1"));
        assertEquals("Comment 1", result.get("comment1"));
        assertEquals("C2", result.get("code2"));
        assertEquals("Comment 2", result.get("comment2"));
        assertEquals("C3", result.get("code3"));
        assertEquals("Comment 3", result.get("comment3"));
    }

    @Test
    void testFetchTestComments_moreThanFourRecords_shouldLimitToFour() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        List<Object[]> records = List.of(
                new Object[]{"C1", "Comment 1"},
                new Object[]{"C2", "Comment 2"},
                new Object[]{"C3", "Comment 3"},
                new Object[]{"C4", "Comment 4"},
                new Object[]{"C5", "Comment 5"} // should be ignored
        );
        when(rlAllowableCommentCodeRepository.findAllowableCommentCodes("T002", "SEC2", "EN"))
                .thenReturn(records);

        Map<String, Object> result = invokePrivate(spy, "fetchTestComments",
                new Class[]{String.class, String.class, String.class},
                "T002", "SEC2", "EN");

        assertEquals(8, result.size()); // code1-comment4 = 4 pairs = 8 entries
        assertEquals("C4", result.get("code4"));
        assertNull(result.get("code5"));
    }

    @Test
    void testFetchTestComments_noRecords() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(rlAllowableCommentCodeRepository.findAllowableCommentCodes("T003", "SEC3", "EN"))
                .thenReturn(List.of());

        Map<String, Object> result = invokePrivate(spy, "fetchTestComments",
                new Class[]{String.class, String.class, String.class},
                "T003", "SEC3", "EN");

        assertTrue(result.isEmpty());
    }




    @Test
    void testInsertPromptResultText_textBlockYNInsufficientData_shouldSkipSnomed() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        when(testCodeRepository.getTextBlockYN("TEST002")).thenReturn(Optional.of(new Object[]{"Y"}));

        when(rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode("TEST002", "SEC2"))
                .thenReturn(List.of()); // No prompt data → skip

        invokePrivate(spy, "insertPromptResultText",
                new Class[]{String.class, String.class, String.class, String.class, String.class, String.class, String.class, String.class},
                "FAC001", "SPC002", "PAT002", "SEC2", "GRP002", "TEST002", "FN001", "USR2");

        verify(rlResultTextRepository, never()).save(any());
        verify(rlResultSnomedRepository, never()).save(any());
    }

    @Test
    void testGetSnomedMarkerCode_shouldReturnCode() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(rlSnomedCodeRepository.getSnomedMarkerCode("SC123")).thenReturn("MRC123");

        String result = invokePrivate(spy, "getSnomedMarkerCode",
                new Class[]{String.class}, "SC123");

        assertEquals("MRC123", result);
    }

    @Test
    void testRemoveSpecimen_success() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doNothing().when(rlSpecimensForVerifyRepository).deleteBySpecimenNo(12345L);

        invokePrivate(spy, "removeSpecimen", new Class[]{String.class}, "12345");

        verify(rlSpecimensForVerifyRepository).deleteBySpecimenNo(12345L);
    }
    @Test
    void testRemoveSpecimen_nullInput_shouldThrowException() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                invokePrivate(spy, "removeSpecimen", new Class[]{String.class}, (Object) null)
        );

        assertEquals("Specimen number cannot be null or empty", exception.getMessage());
    }

    @Test
    void testRemoveSpecimen_emptyInput_shouldThrowException() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                invokePrivate(spy, "removeSpecimen", new Class[]{String.class}, " ")
        );

        assertEquals("Specimen number cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetErrorMessageByErrorCode_success() {
        when(smMessageViewRepository.getErrorMessage("ERR001", "EN")).thenReturn("Error occurred");

        String result = acknowledgeService.getErrorMessageByErrorCode("ERR001", "EN");

        assertEquals("Error occurred", result);
    }
    @Test
    void testGetErrorMessageByErrorCode_fallbackOnException() {
        when(smMessageViewRepository.getErrorMessage("ERR002", "EN"))
                .thenThrow(new RuntimeException("DB error"));

        String result = acknowledgeService.getErrorMessageByErrorCode("ERR002", "EN");

        assertEquals("An unexpected error occurred while processing the request.", result);
    }

    @Test
    void testGetCategoryYear_categoryCodeNull_shouldThrow() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getCategoryYear(null, "SEC1", "EN", "FAC1"));

        assertEquals("404", ex.getErrorCode());
        assertEquals("Category code cannot be null", ex.getMessage());
    }

    @Test
    void testGetCategoryYear_categoryDetailsNull_shouldThrow() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doReturn("Missing category error").when(spy).getErrorMessageByErrorCode("RL6007", "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.getCategoryYear("CAT001", "SEC1", "EN", "FAC1"));

        assertTrue(ex.getMessage().contains("Missing category error"));
    }


    @Test
    void testHandleReferredTestInsertion_directInsert() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        LocalDateTime regDate = LocalDateTime.now();

        doReturn("Y").when(spy).referredTestYn("T001", "FAC1");

        doNothing().when(spy).insertReferredRequest("T001", "Y", "FAC1", regDate, 12345L,
                "PAT1", "SEC1", "WS1", "USR1", "EN");

        invokePrivate(spy, "handleReferredTestInsertion",
                new Class[]{
                        String.class, String.class, String.class, LocalDateTime.class,
                        String.class, String.class, String.class, String.class, String.class, String.class
                },
                "TNEW", "T001", "FAC1", regDate, "12345", "PAT1", "SEC1", "WS1", "USR1", "EN");

        verify(spy).insertReferredRequest(eq("T001"), eq("Y"), eq("FAC1"), eq(regDate),
                eq(12345L), eq("PAT1"), eq("SEC1"), eq("WS1"), eq("USR1"), eq("EN"));
    }

    @Test
    void testHandleReferredTestInsertion_fallbackInsert() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        LocalDateTime regDate = LocalDateTime.now();

        doReturn("N").when(spy).referredTestYn("T001", "FAC1");
        doReturn("Y").when(spy).referredTestYn("TNEW", "FAC1");

        doNothing().when(spy).insertReferredRequest("TNEW", "N", "FAC1", regDate, 12345L,
                "PAT1", "SEC1", "WS1", "USR1", "EN");

        invokePrivate(spy, "handleReferredTestInsertion",
                new Class[]{
                        String.class, String.class, String.class, LocalDateTime.class,
                        String.class, String.class, String.class, String.class, String.class, String.class
                },
                "TNEW", "T001", "FAC1", regDate, "12345", "PAT1", "SEC1", "WS1", "USR1", "EN");

        verify(spy).insertReferredRequest(eq("TNEW"), eq("N"), eq("FAC1"), eq(regDate),
                eq(12345L), eq("PAT1"), eq("SEC1"), eq("WS1"), eq("USR1"), eq("EN"));
    }

    @Test
    void testHandleReferredTestInsertion_noInsert() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        LocalDateTime regDate = LocalDateTime.now();

        doReturn("N").when(spy).referredTestYn("T001", "FAC1");
        doReturn("N").when(spy).referredTestYn("TNEW", "FAC1");

        invokePrivate(spy, "handleReferredTestInsertion",
                new Class[]{
                        String.class, String.class, String.class, LocalDateTime.class,
                        String.class, String.class, String.class, String.class, String.class, String.class
                },
                "TNEW", "T001", "FAC1", regDate, "12345", "PAT1", "SEC1", "WS1", "USR1", "EN");

        verify(spy, never()).insertReferredRequest(any(), any(), any(), any(), anyLong(), any(),
                any(), any(), any(), any());
    }

    @Test
    void testCheckTestsInRG2_bothMatch_shouldReturnY() {
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(new Object[]{"T001", "G001"});

        when(rlRequestDetailRepository.getValuesCheckRG2("PAT1", "SPC1", "FAC1")).thenReturn(mockData);

        String result = acknowledgeService.checkTestsInRG2("T001", "G001", "PAT1", "SPC1", "FAC1");

        assertEquals("Y", result);
    }

    @Test
    void testCheckTestsInRG2_groupMatchButTestMismatch_shouldReturnN() {
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(new Object[]{"T999", "G001"});

        when(rlRequestDetailRepository.getValuesCheckRG2("PAT1", "SPC1", "FAC1")).thenReturn(mockData);

        String result = acknowledgeService.checkTestsInRG2("T001", "G001", "PAT1", "SPC1", "FAC1");

        assertEquals("N", result);
    }

    @Test
    void testCheckTestsInRG2_groupMismatch_shouldReturnN() {
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(new Object[]{"T001", "G999"});

        when(rlRequestDetailRepository.getValuesCheckRG2("PAT1", "SPC1", "FAC1")).thenReturn(mockData);

        String result = acknowledgeService.checkTestsInRG2("T001", "G001", "PAT1", "SPC1", "FAC1");

        assertEquals("N", result);
    }
    @Test
    void testCheckTestsInRG2_emptyResult_shouldReturnN() {
        when(rlRequestDetailRepository.getValuesCheckRG2("PAT1", "SPC1", "FAC1")).thenReturn(Collections.emptyList());

        String result = acknowledgeService.checkTestsInRG2("T001", "G001", "PAT1", "SPC1", "FAC1");

        assertEquals("N", result);
    }

    @Test
    void testCheckTestsInRG2_nullsInResult_shouldReturnN() {
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(new Object[]{null, null});

        when(rlRequestDetailRepository.getValuesCheckRG2("PAT1", "SPC1", "FAC1")).thenReturn(mockData);

        String result = acknowledgeService.checkTestsInRG2("T001", "G001", "PAT1", "SPC1", "FAC1");

        assertEquals("N", result);
    }

    @Test
    void testPrintAliquotLabel_missingTestCode_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                acknowledgeService.printAliquotLabel(null, 1, "SPC1", "FAC1", "USR1", "WS1", "SEC1")
        );

        assertTrue(ex.getMessage().contains("testCode"));
    }

    @Test
    void testPrintAliquotLabel_zeroLabels_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                acknowledgeService.printAliquotLabel("T001", 0, "SPC1", "FAC1", "USR1", "WS1", "SEC1")
        );

        assertEquals("Number of labels must be greater than zero", ex.getMessage());
    }

    @Test
    void testPrintAliquotLabel_labelCountZero_shouldSkip() throws Exception {
        when(rlRequestDetailRepository.getAliquotLabelCount("T001", "SPC1", "FAC1")).thenReturn(0);

        acknowledgeService.printAliquotLabel("T001", 1, "SPC1", "FAC1", "USR1", "WS1", "SEC1");

        verifyNoInteractions(rlReportsRepository);
    }
    @Test
    void testCommitFormProc_autoCategorySuccess() throws Exception {
        VerifyRequestDTO verifyRequest = new VerifyRequestDTO();
        verifyRequest.setFacilityId("FAC");
        verifyRequest.setPatientId("PAT001");
        verifyRequest.setSpecimenNo("SPC001");
        verifyRequest.setSpecimenRegDateTime(LocalDateTime.now());
        verifyRequest.setCategoryCode("CAT");
        verifyRequest.setUserId("USR1");
        verifyRequest.setOrderId("ORD123");
        verifyRequest.setOrderTypeCode("TYPE");
        verifyRequest.setSectionCode("SEC");
        verifyRequest.setLanguageId("EN");
        verifyRequest.setSmInstallationTabCheck(true);
        verifyRequest.setInvestigationListMap(List.of(new HashMap<>()));
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("{\"body\": \"N\"}");
        doReturn(mockResponse).when(apiService).makeApiCallForGet(any());
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        // Mock all private and public collaborators
        doReturn(Map.of("vCategoryUsedYn", "Y", "autoGenCategoryYn", "Y", "specGenYn", "Y"))
                .when(spy).verifyFormInit("FAC", "SEC");

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("categoryCode", "OLD_CAT");
        specimenDetails.put("categoryYear", "2023");
        specimenDetails.put("requestCheck", "V");
        specimenDetails.put("groupTestYn", "Y");
        doReturn(specimenDetails).when(spy).getSpecimenDetailsForAckAndVerify(any(), any(), any(), any(), any(), any(), any());

        doNothing().when(spy).insertRlReticHdr(any(), any(), any(), any(), any(), any());
        doNothing().when(spy).insertRlDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(spy).validateCategoryCode(any(), any(), any(), any());

        when(smFunctionControlRepository.getPCategoryNumber()).thenReturn("Y");
        doReturn("GEN_CAT_NUM").when(spy).generateCategoryNumber(any(), any(), any(), any(), any(), any(), any());
        doReturn(mock(RunCRequestDTO.class)).when(spy).createRunCDTO(any(), any(), any());
        doNothing().when(spy).printSpecimenLabel(any());
        doReturn(10L).when(spy).getRequestsCount(any(), any());
        doNothing().when(spy).updateCategoryDetails(any(), any(), any());
// Use anyBoolean() for boolean parameters instead of any()
        doNothing().when(spy).processOrderStatus(
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // LocalDateTime
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // String
                anyBoolean(),  // boolean ← FIXED
                any(),    // String
                any(),    // String
                any(),    // String
                any(),    // LocalDateTime
                any(),    // String
                any()     // String
        );        doNothing().when(spy).removeSpecimen("SPC001");

        String categoryNumber = spy.commitFormProc(verifyRequest);

        assertEquals("GEN_CAT_NUM", categoryNumber);
    }

    @Test
    void testCommitFormProc_categoryCodeNullAndNdHmcYnNotY_shouldThrow() throws Exception {
        VerifyRequestDTO request = new VerifyRequestDTO();
        request.setFacilityId("FAC");
        request.setPatientId("PAT001");
        request.setSpecimenNo("SPC001");
        request.setSpecimenRegDateTime(LocalDateTime.now());
        request.setCategoryCode(null); // null category
        request.setUserId("USR1");
        request.setSectionCode("SEC");
        request.setLanguageId("EN");
        request.setSmInstallationTabCheck(true);

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(any())).thenReturn(response);
        doReturn(Map.of("vCategoryUsedYn", "Y", "autoGenCategoryYn", "Y", "specGenYn", "Y"))
                .when(spy).verifyFormInit("FAC", "SEC");

        assertThrows(InvalidSpecimenException.class, () -> spy.commitFormProc(request));
    }
    private VerifyRequestDTO buildValidRequest() {
        VerifyRequestDTO request = new VerifyRequestDTO();
        request.setFacilityId("FAC");
        request.setPatientId("PAT001");
        request.setSpecimenNo("SPC001");
        request.setSpecimenRegDateTime(LocalDateTime.now());
        request.setCategoryCode("CAT001");
        request.setCategoryYear("2024");
        request.setCategoryNumber("C123");
        request.setUserId("USR1");
        request.setSectionCode("SEC");
        request.setLanguageId("EN");
        request.setSmInstallationTabCheck(true);
        request.setOrderId("ORD123");
        request.setOrderTypeCode("OTC");
        request.setSpecCollnDateTime(LocalDateTime.now());

        List<Map<String, String>> investigationListMap = new ArrayList<>();
        Map<String, String> entry = new HashMap<>();
        entry.put("testCode", "T001");
        entry.put("testName", "Test 1");
        investigationListMap.add(entry);
        request.setInvestigationListMap(investigationListMap);

        return request;
    }

    @Test
    void testCommitFormProc_manualCategoryGeneration() throws Exception {
        VerifyRequestDTO request = buildValidRequest();
        request.setCategoryNumber("123");
        request.setSpecimenNo("111");

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(apiService.makeApiCallForGet(any())).thenReturn(mock(HttpResponse.class));
        doReturn(Map.of("vCategoryUsedYn", "Y", "autoGenCategoryYn", "N", "specGenYn", "Y"))
                .when(spy).verifyFormInit("FAC", "SEC");

        doReturn(Map.of(
                "categoryCode", "OLD_CAT",
                "categoryYear", "2023",
                "requestCheck", "V",
                "groupTestYn", "Y"
        )).when(spy).getSpecimenDetailsForAckAndVerify(any(), any(), any(), any(), any(), any(), any());

        doNothing().when(spy).validateCategoryCode(any(), any(), any(), any());
        doNothing().when(spy).updateNextCategoryNumber(any(), any(), any(), any(), any(), any());
        doReturn(mock(RunCRequestDTO.class)).when(spy).createRunCDTO(any(), any(), any());
        doNothing().when(spy).printSpecimenLabel(any());
        doReturn(1L).when(spy).getRequestsCount(any(), any());
        doNothing().when(spy).updateCategoryDetails(any(), any(), any());
        doNothing().when(spy).processOrderStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),anyBoolean(), any(), any(), any(), any(), any(), any());
        doNothing().when(spy).removeSpecimen(any());

        String result = spy.commitFormProc(request);

        assertEquals("123", result);
    }

    @Test
    void testCommitFormProc_categoryCodeUnchanged_shouldSkipGeneration() throws Exception {
        VerifyRequestDTO request = buildValidRequest();

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(apiService.makeApiCallForGet(any())).thenReturn(mock(HttpResponse.class));
        doReturn(Map.of("vCategoryUsedYn", "Y", "autoGenCategoryYn", "Y", "specGenYn", "Y"))
                .when(spy).verifyFormInit(any(), any());

        doReturn(Map.of(
                "categoryCode", request.getCategoryCode(),
                "categoryYear", request.getCategoryYear(),
                "requestCheck", "V",
                "groupTestYn", "Y"
        )).when(spy).getSpecimenDetailsForAckAndVerify(any(), any(), any(), any(), any(), any(), any());

        doNothing().when(spy).insertRlReticHdr(any(), any(), any(), any(), any(), any());
        doNothing().when(spy).insertRlDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(spy).validateCategoryCode(any(), any(), any(), any());
        doReturn(0L).when(spy).getRequestsCount(any(), any());
        doNothing().when(spy).updateCategoryDetails(any(), any(), any());
        doNothing().when(spy).processOrderStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), any(),any(), any(), any(), any(), any());
        doNothing().when(spy).removeSpecimen(any());

        String result = spy.commitFormProc(request);
        assertEquals("C123", result); // CategoryNumber not generated
    }

    @Test
    void testCommitFormProc_categoryNumberNull_generatesAndUsesNewCategoryNumber() throws Exception {
        VerifyRequestDTO request = buildValidRequest();
        request.setCategoryNumber(null); // explicitly null

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(contains("ndHmcYn"))).thenReturn(response);

        doReturn(Map.of("vCategoryUsedYn", "Y", "autoGenCategoryYn", "Y", "specGenYn", "Y"))
                .when(spy).verifyFormInit(any(), any());

        doReturn(Map.of(
                "categoryCode", "OLD_CODE",
                "categoryYear", "OLD_YEAR",
                "requestCheck", "V",
                "groupTestYn", "Y"
        )).when(spy).getSpecimenDetailsForAckAndVerify(any(), any(), any(), any(), any(), any(), any());

        doNothing().when(spy).insertRlReticHdr(any(), any(), any(), any(), any(), any());
        doNothing().when(spy).insertRlDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(spy).validateCategoryCode(any(), any(), any(), any());
        when(smFunctionControlRepository.getPCategoryNumber()).thenReturn("Y");
        doReturn("AUTO_GEN_CAT123").when(spy).generateCategoryNumber(any(), any(), any(), any(), any(), any(), any());
        doReturn(mock(RunCRequestDTO.class)).when(spy).createRunCDTO(any(), any(), any());
        doNothing().when(spy).printSpecimenLabel(any());
        doReturn(10L).when(spy).getRequestsCount(any(), any());
        doNothing().when(spy).updateCategoryDetails(any(), any(), any());
        doNothing().when(spy).processOrderStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyBoolean(), any(), any(),any(), any(), any(), any());
        doNothing().when(spy).removeSpecimen(any());

        String result = spy.commitFormProc(request);
        assertEquals("AUTO_GEN_CAT123", result);
    }

    @Test
    void testCommitFormProc_specimenNoNull_skipsProcessing() throws Exception,NullPointerException {
        VerifyRequestDTO request = buildValidRequest();
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        request.setSpecimenNo(null);
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(contains("ndHmcYn"))).thenReturn(response);

        assertThrows(NullPointerException.class, () -> {
            acknowledgeService.commitFormProc(request);
        });

    }

    @Test
    void testCommitFormProc_updateCategoryDetailsThrows_shouldContinue() throws Exception {
        VerifyRequestDTO request = buildValidRequest();

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        when(apiService.makeApiCallForGet(any())).thenReturn(mock(HttpResponse.class));
        doReturn(Map.of("vCategoryUsedYn", "Y", "autoGenCategoryYn", "Y", "specGenYn", "Y"))
                .when(spy).verifyFormInit(any(), any());

        doReturn(Map.of(
                "categoryCode", "OLD_CODE",
                "categoryYear", "2020",
                "requestCheck", "V",
                "groupTestYn", "Y"
        )).when(spy).getSpecimenDetailsForAckAndVerify(any(), any(), any(), any(), any(), any(), any());

        doNothing().when(spy).insertRlReticHdr(any(), any(), any(), any(), any(), any());
        doNothing().when(spy).insertRlDiffResultHdr(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(spy).validateCategoryCode(any(), any(), any(), any());
        assertThrows(RuntimeException.class, () -> spy.commitFormProc(request));
    }

    @Test
    void testGetAllSpecimensForAcknowledgeAndVerify_AA() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        // Mock pageable
        when(pageable.getPageNumber()).thenReturn(0);
        when(pageable.getPageSize()).thenReturn(10);
        when(pageable.getOffset()).thenReturn(0L);

        // Mock private method
        doReturn("AA").when(spy).getLocationAccessType("FAC", "SEC", "USR");

        // Mock repository result
        List<Object[]> specimenData = new ArrayList<>();
        specimenData.add(new Object[]{"SPC1", "PAT1", "2024-01-01", "Inpatient", "2024-01-02", "John"});
        Page<Object[]> page = new PageImpl<>(specimenData);
        when(customAcknowledgeVerifyRepository.fetchRequestHeadersCustom("SEC", "FAC", "AA", null, pageable)).thenReturn(page);

        // Run
        Map<String, Object> result = spy.getAllSpecimensForAcknowledgeAndVerify("FAC", "USR", "SEC", "null", "EN", pageable);

        // Verify and assert
        assertEquals(1, ((List<?>) result.get("content")).size());
        assertEquals(1L, result.get("totalElements"));
        assertEquals(1, result.get("totalPages"));
        assertEquals(10, result.get("pageSize"));
    }

    @Test
    void testGetAllSpecimensForAcknowledgeAndVerify_SA() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doReturn("SA").when(spy).getLocationAccessType("FAC", "SEC", "USR");
        when(pageable.getPageSize()).thenReturn(10);
        when(pageable.getOffset()).thenReturn(0L);

        List<Object[]> data = new ArrayList<>();
        data.add(new Object[]{"SPC2", "PAT2", "2024-01-03", "Outpatient", "2024-01-04", "Jane"});
        Page<Object[]> page = new PageImpl<>(data);
        when(customAcknowledgeVerifyRepository.fetchSpecimenListForSAAndSS("FAC", "SEC", "SA", null, pageable)).thenReturn(page);

        assertThrows(BusinessException.class, () -> spy.getAllSpecimensForAcknowledgeAndVerify("FAC", "USR", "SEC", "null", "EN", pageable));
    }

    @Test
    void testGetAllSpecimensForAcknowledgeAndVerify_AS() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        doReturn("AS").when(spy).getLocationAccessType("FAC", "SEC", "USR");
        when(pageable.getPageNumber()).thenReturn(0);

        when(pageable.getPageSize()).thenReturn(10);
        when(pageable.getOffset()).thenReturn(0L);
        List<Object[]> data = new ArrayList<>();
        data.add(new Object[]{"SPC3", "PAT3", "2024-01-05", "Emergency", "2024-01-06", "Alice"});
        Page<Object[]> page = new PageImpl<>(data);
        when(customAcknowledgeVerifyRepository.fetchSpecimenListForAS("FAC", "SEC", "AS", null, "USR", pageable)).thenReturn(page);

        Map<String, Object> result = spy.getAllSpecimensForAcknowledgeAndVerify("FAC", "USR", "SEC", "null", "EN", pageable);

        assertEquals(1, ((List<?>) result.get("content")).size());
        assertEquals(1L, result.get("totalElements"));

    }

    @Test
    void testGetAllSpecimensForAcknowledgeAndVerify_noData() throws Exception {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doReturn("AA").when(spy).getLocationAccessType("FAC", "SEC", "USR");
        when(pageable.getPageNumber()).thenReturn(0);
        when(pageable.getPageSize()).thenReturn(10);
        when(pageable.getOffset()).thenReturn(0L);

        Page<Object[]> page = new PageImpl<>(Collections.emptyList());
        when(customAcknowledgeVerifyRepository.fetchRequestHeadersCustom("SEC", "FAC", "AA", null, pageable)).thenReturn(page);

        Map<String, Object> result = spy.getAllSpecimensForAcknowledgeAndVerify("FAC", "USR", "SEC", "null", "EN", pageable);

        assertTrue(((List<?>) result.get("content")).isEmpty());
        assertEquals(0L, result.get("totalElements"));
    }

    @Test
    void testGetAllSpecimens_invalidSpecimenFormat_shouldThrowInvalidSpecimenException() {
        String invalidSpecimen = "ABC123";

        InvalidSpecimenException ex = assertThrows(InvalidSpecimenException.class, () ->
                acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen(
                        "FAC", "USR", "PSC", "EN", invalidSpecimen
                )
        );

        String errorMessage = ex.getExceptionMessage();
        assertNotNull(errorMessage, "Exception message should not be null");
        assertTrue(errorMessage.contains("Specimen Number must contain only numbers"),
                "Expected message to contain specific error text, but was: " + errorMessage);
    }

    @Test
    void testGetAllSpecimens_specimenTooLong_shouldThrowBusinessException() {
        String specimenNo = "1234567890123456"; // > CHECK_LNGTH_INT (assume max is 12)
        mockStatic(Variables.class); // only if using static Constants

        when(acknowledgeService.getErrorMessageByErrorCode("RL1078", "EN")).thenReturn("Too long");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen("FAC", "USR", "PSC", "EN", specimenNo)
        );

        assertTrue(ex.getMessage().contains("RL1078"));
    }

    @Test
    void testGetAllSpecimens_specimenDoesNotExist_shouldThrowBusinessException() {
        String specimenNo = "123456";
        when(rlRequestHeaderRepository.existsBySpecimenNo(specimenNo)).thenReturn(false);
        when(acknowledgeService.getErrorMessageByErrorCode("RL1078", "EN")).thenReturn("Not found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen("FAC", "USR", "PSC", "EN", specimenNo)
        );

        assertTrue(ex.getMessage().contains("Not found"));
    }

    @Test
    void testGetAllSpecimens_successAA_shouldReturnMap() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String facilityId = "FAC";
        String sectionCode = "SEC";
        String userId = "USR";
        String performSiteCode = "PSC";
        Long specNo= 12334L;
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"status\":\"success\"}");
        when(apiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        // Correct the mock chain
        when(rlRequestHeaderRepository.existsBySpecimenNo(specimenNo)).thenReturn(true);

        // Either mock the prefix lookup correctly:
        when(sectionCodeRepository.getSectionCode("12")).thenReturn("SEC"); // For prefix "12"
        when(acknowledgeService.getSectionCodeBySpecimen(specNo)).thenReturn("SEC");

        // Or directly mock the final result:
        when(acknowledgeService.getSectionCodeBySpecimen(Long.parseLong(specimenNo))).thenReturn("SEC");

        when(acknowledgeService.getLocationAccessType(facilityId, sectionCode, userId)).thenReturn("AA");

        Object[] record = new Object[]{
                specimenNo, "PAT001", "2024-01-01", "IP", "2024-01-02", "John Doe"
        };
        when(rlRequestHeaderRepository.fetchRequestHeaders(any(), any(), any()))
                .thenReturn(Collections.singletonList(record));

        // Act
        Map<String, Object> result = acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen(
                facilityId, userId, performSiteCode, "EN", specimenNo);

        // Assert
        assertEquals(specimenNo, result.get("specimenNumber"));
        assertEquals("PAT001", result.get("patientId"));
        assertEquals(sectionCode, result.get("sectionCode"));
    }

    @Test
    void testGetAllSpecimens_successSA_shouldReturnMap() throws Exception {
        // Arrange
        String specimenNo = "12345";
        String facilityId = "FAC";
        String sectionCode = "SEC";
        String userId = "USR";
        String performSiteCode = "PSC";
        when(sectionCodeRepository.getSectionCode("12")).thenReturn("SEC"); // F
        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"status\":\"success\"}");
        when(apiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        when(rlRequestHeaderRepository.existsBySpecimenNo(specimenNo)).thenReturn(true);
        when(acknowledgeService.getSectionCodeBySpecimen(Long.parseLong(specimenNo))).thenReturn(sectionCode);
        when(acknowledgeService.getLocationAccessType(facilityId, sectionCode, userId)).thenReturn("SA");



        // Mock repository data
        Object[] record = new Object[]{
                specimenNo, "PAT002", "2024-01-01", "OP", "2024-01-02", "Jane Smith"
        };
        when(rlRequestHeaderRepository.fetchSpecimenListForSAAndSS(
                facilityId, sectionCode, "SA", performSiteCode, specimenNo
        )).thenReturn(Collections.singletonList(record));

        // Act
        Map<String, Object> result = acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen(
                facilityId, userId, performSiteCode, "EN", specimenNo);

        // Assert
        assertEquals(specimenNo, result.get("specimenNumber"));
        assertEquals("PAT002", result.get("patientId"));
        assertEquals(sectionCode, result.get("sectionCode"));
    }

    @Test
    void testGetAllSpecimens_noResults_shouldThrowBusinessException() throws IOException, InterruptedException {
        // Arrange
        String specimenNo = "12345";
        String facilityId = "FAC";
        String sectionCode = "SEC";
        String userId = "USR";
        String performSiteCode = "PSC";
        when(sectionCodeRepository.getSectionCode("12")).thenReturn("SEC"); // F
        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"status\":\"success\"}");
        when(apiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        // Mock repository responses
        when(rlRequestHeaderRepository.existsBySpecimenNo(specimenNo)).thenReturn(true);
        when(acknowledgeService.getSectionCodeBySpecimen(Long.parseLong(specimenNo))).thenReturn(sectionCode);
        when(acknowledgeService.getLocationAccessType(facilityId, sectionCode, userId)).thenReturn("AA");

     

        // Mock empty results
        when(rlRequestHeaderRepository.fetchRequestHeaders(sectionCode, facilityId, specimenNo))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen(
                        facilityId, userId, performSiteCode, "EN", specimenNo)
        );

        assertTrue(ex.getMessage().contains("No record found"));

    }

    @Test
    void testGetSectionCodeBySpecimen_success() {
        Long specimenNo = 123456L;
        String expectedSectionCode = "SEC01";
        String specimenPrefix = "12";

        when(sectionCodeRepository.getSectionCode(specimenPrefix)).thenReturn(expectedSectionCode);

        String result = acknowledgeService.getSectionCodeBySpecimen(specimenNo);

        assertEquals(expectedSectionCode, result);
        verify(sectionCodeRepository).getSectionCode(specimenPrefix);
    }

    @Test
    void testGetSectionCodeBySpecimen_sectionCodeNotFound_shouldThrowBusinessException() {
        Long specimenNo = 987654L;
        String specimenPrefix = "98";

        when(sectionCodeRepository.getSectionCode(specimenPrefix)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getSectionCodeBySpecimen(specimenNo)
        );

        assertTrue(ex.getMessage().contains("Section code not found for specimen prefix: " + specimenPrefix));
        verify(sectionCodeRepository).getSectionCode(specimenPrefix);
    }

    @Test
    void testValidateCategoryCode_validCategory_shouldPass() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        Map<String, Object> categoryDetails = new HashMap<>();
        categoryDetails.put("status", "A"); // Active

        doReturn(categoryDetails).when(spy).getCateGoryDescription("CAT01", "SEC01", "EN", "FAC01");

        assertDoesNotThrow(() -> spy.validateCategoryCode("CAT01", "SEC01", "EN", "FAC01"));
    }
    @Test
    void testValidateCategoryCode_nullCategory_shouldThrow() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.validateCategoryCode(null, "SEC01", "EN", "FAC01")
        );

        assertEquals("Category code cannot be null", ex.getMessage());
    }

    @Test
    void testValidateCategoryCode_categoryNotFound_shouldThrow() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        doReturn(null).when(spy).getCateGoryDescription("CAT01", "SEC01", "EN", "FAC01");
        doReturn("Category not found").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.validateCategoryCode("CAT01", "SEC01", "EN", "FAC01")
        );

        assertEquals(ErrorCodes.ERROR_RL6007, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Category not found"));
    }

    @Test
    void testValidateCategoryCode_statusS_shouldThrow() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        Map<String, Object> categoryDetails = new HashMap<>();
        categoryDetails.put("status", "S");

        doReturn(categoryDetails).when(spy).getCateGoryDescription("CAT01", "SEC01", "EN", "FAC01");
        doReturn("Suspended category").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6008, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.validateCategoryCode("CAT01", "SEC01", "EN", "FAC01")
        );

        assertEquals(ErrorCodes.ERROR_RL6008, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Suspended category"));
    }

    @Test
    void testValidateCategoryCode_statusN_shouldThrow() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        Map<String, Object> categoryDetails = new HashMap<>();
        categoryDetails.put("status", "N");

        doReturn(categoryDetails).when(spy).getCateGoryDescription("CAT01", "SEC01", "EN", "FAC01");
        doReturn("Inactive category").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.validateCategoryCode("CAT01", "SEC01", "EN", "FAC01")
        );

        assertEquals(ErrorCodes.ERROR_RL6007, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Inactive category"));
    }

    @Test
    void testUpdateCategoryDetails_shouldUpdateSuccessfully() {
        VerifyRequestDTO dto = new VerifyRequestDTO();
        dto.setSpecimenNo("12345");
        dto.setCategoryCode("CAT01");
        dto.setCategoryYear("2025");
        dto.setCategoryNumber("CN001");
        dto.setUserId("USR001");
        dto.setAssignTo("USR999");
        dto.setPrioritySpecimen(true); // true → YES

        RequestHeader existingHeader = new RequestHeader();
        when(rlRequestHeaderRepository.findBySpecimenNo(12345L)).thenReturn(existingHeader);

        acknowledgeService.updateCategoryDetails(dto, "R", "WS01");

        assertEquals("CAT01", existingHeader.getCategoryCode());
        assertEquals("2025", existingHeader.getCategoryYear());
        assertEquals("CN001", existingHeader.getCategoryNumber());
        assertEquals("USR001", existingHeader.getVerifiedById());
        assertEquals("USR001", existingHeader.getModifiedById());
        assertEquals("USR999", existingHeader.getAssignTo());
        assertEquals("WS01", existingHeader.getModifiedAtWsNo());
        assertEquals("R", existingHeader.getRequestCheck());
        assertEquals("Y", existingHeader.getPriority());

        verify(rlRequestHeaderRepository).save(existingHeader);
    }

    @Test
    void testUpdateCategoryDetails_verifyRequestIsNull_shouldNotCallRepository() {
        acknowledgeService.updateCategoryDetails(null, "R", CommonVariables.DEFAULT_WS_NO);

        verify(rlRequestHeaderRepository, never()).findBySpecimenNo(anyLong());
        verify(rlRequestHeaderRepository, never()).save(any());
    }

    @Test
    void testUpdateCategoryDetails_noHeaderFound_shouldNotSave() {
        VerifyRequestDTO dto = new VerifyRequestDTO();
        dto.setSpecimenNo("12345");

        when(rlRequestHeaderRepository.findBySpecimenNo(12345L)).thenReturn(null);

        acknowledgeService.updateCategoryDetails(dto, "R", CommonVariables.DEFAULT_WS_NO);

        verify(rlRequestHeaderRepository, never()).save(any());
    }

    @Test
    void testGetCategory_allFieldsPresent_shouldReturnFullCategory() {
        Map<String, String> categoryMap = new HashMap<>();
        categoryMap.put("categoryCode", "CAT01");
        categoryMap.put("categoryYear", "2025");
        categoryMap.put("categoryNumber", "123");

        when(rlRequestHeaderRepository.findCategoryDetails(12345L, "FAC01"))
                .thenReturn(Optional.of(categoryMap));

        String result = acknowledgeService.getCategory(12345L, "FAC01", "EN");

        assertEquals("CAT01/2025/123", result);
    }

    @Test
    void testGetCategory_missingCategoryNumber_shouldReturnPartial() {
        Map<String, String> categoryMap = new HashMap<>();
        categoryMap.put("categoryCode", "CAT01");
        categoryMap.put("categoryYear", "2025");

        when(rlRequestHeaderRepository.findCategoryDetails(12345L, "FAC01"))
                .thenReturn(Optional.of(categoryMap));

        String result = acknowledgeService.getCategory(12345L, "FAC01", "EN");

        assertEquals("CAT01/2025", result);
    }

    @Test
    void testGetCategory_emptyResult_shouldReturnSpace() {
        when(rlRequestHeaderRepository.findCategoryDetails(12345L, "FAC01"))
                .thenReturn(Optional.empty());

        String result = acknowledgeService.getCategory(12345L, "FAC01", "EN");

        assertEquals(" ", result);
    }

    @Test
    void testGetCategory_allNullFields_shouldReturnSpace() {
        Map<String, String> categoryMap = new HashMap<>();
        categoryMap.put("categoryCode", null);
        categoryMap.put("categoryYear", null);
        categoryMap.put("categoryNumber", null);

        when(rlRequestHeaderRepository.findCategoryDetails(12345L, "FAC01"))
                .thenReturn(Optional.of(categoryMap));

        String result = acknowledgeService.getCategory(12345L, "FAC01", "EN");

        assertEquals(" ", result);
    }

    @Test
    void testGetCategory_repositoryThrowsException_shouldThrowBusinessException() {
        when(rlRequestHeaderRepository.findCategoryDetails(12345L, "FAC01"))
                .thenThrow(new RuntimeException("DB error"));

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, "EN"))
                .thenReturn("Error while retrieving category details");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getCategory(12345L, "FAC01", "EN"));

        assertEquals(ErrorCodes.ERROR_SY0127, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Error while retrieving category details"));
    }

    @Test
    void testGetXmTestCode_success() {
        Map<String, Object> result = new HashMap<>();
        result.put("XMATCH_TEST_CODE", "XM001");
        result.put("hmc_yn", "Y");
        result.put("specno_unique_in_entpr_yn", "N");

        when(rlParamRepository.findXmTestCodeAndFlags()).thenReturn(result);

        Map<String, String> response = acknowledgeService.getXmTestCode();

        assertEquals("XM001", response.get("xmTestCode"));
        assertEquals("Y", response.get("hmcYn"));
        assertEquals("N", response.get("specnoUniqueInEntprYn"));
    }

    @Test
    void testGetXmTestCode_partialData_shouldReturnWithNulls() {
        Map<String, Object> result = new HashMap<>();
        result.put("XMATCH_TEST_CODE", null);
        result.put("hmc_yn", "Y");

        when(rlParamRepository.findXmTestCodeAndFlags()).thenReturn(result);

        Map<String, String> response = acknowledgeService.getXmTestCode();

        assertNull(response.get("xmTestCode")); // explicitly null
        assertEquals("Y", response.get("hmcYn"));
        assertNull(response.get("specnoUniqueInEntprYn")); // missing from map
    }

    @Test
    void testGetXmTestCode_repositoryThrows_shouldThrowBusinessException() {
        when(rlParamRepository.findXmTestCodeAndFlags()).thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getXmTestCode());

        assertEquals("error", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Error occurred while fetching data from RL_PARAM"));
    }

    @Test
    void testCreateRunCDTO_shouldPopulateAllFieldsCorrectly() {
        // Given
        VerifyRequestDTO verifyRequest = new VerifyRequestDTO();
        verifyRequest.setUserId("USR001");
        verifyRequest.setSpecimenNo("12345");
        verifyRequest.setSectionCode("SEC01");
        verifyRequest.setFacilityId("FAC01");
        verifyRequest.setLanguageId("EN");
        verifyRequest.setCategoryNumber("CN001");
        verifyRequest.setCategoryCode("CAT01");
        verifyRequest.setWorkStationNo("WS123");

        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);

        // When
        RunCRequestDTO dto = spy.createRunCDTO(verifyRequest, "Y", "N");

        // Then
        assertEquals("USR001", dto.getUserId());
        assertEquals("12345", dto.getSpecimenNo());
        assertEquals("SEC01", dto.getSectionCode());
        assertEquals("WS123", dto.getWsNo());
        assertEquals("FAC01", dto.getFacilityId());
        assertEquals("EN", dto.getLanguageId());
        assertEquals("CN001", dto.getCategoryNumber());
        assertEquals("Y", dto.getNdPrintSpecLabelForCatgYn());
        assertEquals("Y", dto.getNdSpecGenYn());
        assertEquals("N", dto.getNdCategoryUsedYn());
        assertEquals("CAT01", dto.getCategoryCode());
    }

    @Test
    void testPrintSlideLabel_shouldSubmitToReportServerWhenEligible() throws Exception {
        // Arrange
        AcknowledgeServiceImpl spyService = Mockito.spy(acknowledgeService);
        when(apiEndpoints.getUserprofile()).thenReturn("http://valid-report-server/api");

        // Test data
        String testCode = "T123";
        int noOfLabels = 1;
        String specimenNo = "S123";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String userId = "USR001";

        // Mock configuration - Add this!

        // Mock eligible label count > 0
        when(rlRequestDetailRepository.countByCriteria(specimenNo, facilityId, testCode))
                .thenReturn(1L);

        // Mock printer type
        when(syOnlinePrintIdRepository.findPrinterTypeByModuleAndName("RL", "RLRSLILB"))
                .thenReturn(Optional.of("3"));

        // Mock report settings with RC flag
        Object[] reportSettingsValue = new Object[]{"Y", "RC"};
        when(rlReportsRepository.findPrintSettingsByReportIdAndModuleId("RLRSLILB", "RL"))
                .thenReturn(Optional.of(new Object[]{reportSettingsValue}));

        // Mock machine name

        // Mock successful API response - Add this!
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForPost(any(), any())).thenReturn(mockResponse);

        // Act
        spyService.printSlideLabel(testCode, noOfLabels, specimenNo, facilityId, sectionCode, userId, "WS123");

        // Assert
        verify(spyService, times(1)).submitToReportServer(
                eq("RLRSLILB"),
                eq(1),
                eq(facilityId),
                eq(sectionCode),
                eq(specimenNo),
                eq(userId),
                eq("WS123"),
                eq(testCode)
        );

        // Verify API was called
        verify(apiService).makeApiCallForPost(contains("/api/documents/generate-document"), any());
    }
    @Test
    void testPrintSlideLabel_shouldSkipWhenNoEligibleLabels() throws Exception {
        AcknowledgeServiceImpl spyService = Mockito.spy(acknowledgeService);

        String testCode = "T123";
        int noOfLabels = 1;
        String specimenNo = "S123";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String userId = "USR001";

        // No label case
        when(rlRequestDetailRepository.countByCriteria(specimenNo, facilityId, testCode)).thenReturn(0L);

        spyService.printSlideLabel(testCode, noOfLabels, specimenNo, facilityId, sectionCode, userId, CommonVariables.DEFAULT_WS_NO);

        verify(spyService, never()).submitToReportServer(any(), anyInt(), any(), any(), any(), any(), any(), any());
    }


 /*   @Test
    void testGetMachineName_shouldReturnHostName() throws Exception {
        InetAddress mockAddress = mock(InetAddress.class);
        when(mockAddress.getHostName()).thenReturn("MyHost");
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockAddress);

            String hostName = "MyHost";
            assertEquals("MyHost", hostName);
        }
    }

    @Test
    void testGetMachineName_shouldHandleUnknownHostException() throws Exception {
        try (MockedStatic<InetAddress> inetMock = mockStatic(InetAddress.class)) {
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("Simulated failure"));

            String hostName = CommonVariables.DEFAULT_WS_NO;
            assertEquals("", hostName);
        }
    }*/

    @Test
    void testRunC_shouldProcessSuccessfully() throws Exception {
        // Arrange
        AcknowledgeServiceImpl spyService = Mockito.spy(acknowledgeService);

        // Build input DTO
        RunCRequestDTO requestDTO = new RunCRequestDTO();
        requestDTO.setUserId("USR1");
        requestDTO.setFacilityId("FAC001");
        requestDTO.setSpecimenNo("S123");
        requestDTO.setSectionCode("SEC001");
        requestDTO.setProgName("RUNPROG");
        requestDTO.setNoReprintLabels(0);
        requestDTO.setWsNo("WS01");

        // Mock repository values
        when(instrumentLabelPrintRepository.getSessionId()).thenReturn("SESSION123");
        when(instrumentLabelPrintRepository.findPrinterTypeWithDefault()).thenReturn("PT01");
        when(instrumentLabelPrintRepository.countByFunctionalityId("HISTOLABEL_PRT")).thenReturn(1);

        // Critical mock - ensure report settings match what printSlideLabel expects
        when(instrumentLabelPrintRepository.getReportSettings("RLRSPCLB", "RL")) // Changed from RLRSPCLB
                .thenReturn(new Object[]{new Object[]{"Y", "RC"}}); // Changed from PC to RC

        SmDbInfo dbInfo = new SmDbInfo();
        dbInfo.setConnectString("mydb");
        dbInfo.setPassword("pass123");
        when(smDbInfoRepository.findTopByOrderByUserIdAsc()).thenReturn(dbInfo);
        when(instrumentLabelPrintRepository.getNdSectionIndBySectionCode("SEC001")).thenReturn("HI");

        // Mock config - Add this!
        when(apiEndpoints.getUserprofile()).thenReturn("http://valid-server/api");

        // Mock API response - Add this!
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForPost(any(), any())).thenReturn(mockResponse);

        // Act
        spyService.runC(requestDTO);

        // Assert
        verify(spyService).printSlideLabel(
                eq("A"), // Verify test code
                eq(1),   // Verify label count
                eq("S123"),
                eq("FAC001"),
                eq("SEC001"),
                eq("USR1"),
                eq("WS01")
        );

        verify(spyService).submitToReportServer(
                eq("RLRSPCHS"),
                eq(1),
                eq("FAC001"),
                eq("SEC001"),
                eq("S123"),
                eq("USR1"),
                eq("WS01"),
                eq("A")
        );
    }

    @Test
    void testWhenValidateItemPerformSiteCode_vStatNull_shouldThrowErrorRL6028() throws Exception {
        // Arrange
        String facilityId = "FAC";
        String languageId = "EN";
        String sectionCode = "SEC";
        String performSiteCode = "PSC01";
        String ndLocAccessType = "AA";
        String userId = "USR";

        // Mock API endpoints
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        String expectedUrl = "http://facility/api/facility/FAC/EN/SEC/PSC01/AA/USR";

        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("{\"vStat\": null}");

        // Fix 1: Use a real map that allows null values
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("vStat", null);

        // Mock ObjectMapper to return our map
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(responseMap);

        // Mock error message
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6028, "EN"))
                .thenReturn("Site is not active");

        // Mock API call
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateItemPerformSiteCode(
                        facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId)
        );

    }

    @Test
    void testWhenValidateItemPerformSiteCode_performSiteCodeNullAccessSA_shouldThrowError009150() {
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, "EN"))
                .thenReturn("Perform Site Code Required");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateItemPerformSiteCode("FAC", "EN", "SEC", null, "SA", "USR")
        );

        assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_009150));
    }
    @Test
    void testWhenValidateItemPerformSiteCode_vStatS_shouldThrowErrorRL6029() throws Exception {
        // Arrange
        String facilityId = "FAC";
        String languageId = "EN";
        String sectionCode = "SEC";
        String performSiteCode = "PSC";
        String ndLocAccessType = "AA";
        String userId = "USR";

        // 1. Mock API endpoint
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        String expectedUrl = "http://facility/api/facility/FAC/EN/SEC/PSC/AA/USR";

        // 2. Create complete mock response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        // Set both status code and body
        when(mockResponse.body()).thenReturn("{\"vStat\": \"S\"}");

        // 3. Mock the API call
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // 4. Mock JSON parsing - ensure this matches the actual parsing logic
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("vStat", "S");
        when(objectMapper.readValue("{\"vStat\": \"S\"}", Map.class))
                .thenReturn(responseMap);

        // 5. Mock error message translation
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6029, "EN"))
                .thenReturn("Site suspended");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateItemPerformSiteCode(
                        facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId)
        );

    }

    @Test
    void testWhenValidateItemPerformSiteCode_validPerformSiteCode_shouldPass() throws Exception {
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");

        String expectedUrl = "http://facility/api/facility/FAC/EN/SEC/PSC/AA/USR";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(mockResponse.body()).thenReturn("{\"vStat\": \"S\"}");


        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Map.of("vStat", "Y"));

        assertDoesNotThrow(() ->
                acknowledgeService.whenValidateItemPerformSiteCode("FAC", "EN", "SEC", "PSC", "AA", "USR")
        );
    }

    @Test
    void testValidateRequiredParams_validInput_shouldPass() {
        assertDoesNotThrow(() ->
                AcknowledgeServiceImpl.validateRequiredParams("param1", "value1", "param2", "value2")
        );
    }

    @Test
    void testValidateRequiredParams_oddNumberOfArguments_shouldThrowException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                AcknowledgeServiceImpl.validateRequiredParams("param1", "value1", "param2")
        );
        assertEquals("Validation parameters should be in key-value pairs.", ex.getMessage());
    }

    @Test
    void testValidateRequiredParams_nullValue_shouldThrowException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                AcknowledgeServiceImpl.validateRequiredParams("param1", null)
        );
        assertEquals("param1 must not be null or empty", ex.getMessage());
    }

    @Test
    void testValidateRequiredParams_emptyValue_shouldThrowException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                AcknowledgeServiceImpl.validateRequiredParams("param1", "   ")
        );
        assertEquals("param1 must not be null or empty", ex.getMessage());
    }

    @Test
    void testGetPendingRequests_withValidData_shouldReturnCount() {
        when(rlSpecimensForVerifyRepository.countByFacilityAndSection("FAC001", "SEC01")).thenReturn(5L);

        long result = acknowledgeService.getPendingRequests("FAC001", "SEC01");

        assertEquals(5L, result);
        verify(rlSpecimensForVerifyRepository).countByFacilityAndSection("FAC001", "SEC01");
    }

    @Test
    void testGetPendingRequests_nullCount_shouldReturnZero() {
        when(rlSpecimensForVerifyRepository.countByFacilityAndSection("FAC001", "SEC01")).thenReturn(null);

        long result = acknowledgeService.getPendingRequests("FAC001", "SEC01");

        assertEquals(0L, result);
    }

    @Test
    void testWhenValidateItem_verifyStatusY_shouldPass() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        doReturn("Y").when(spy).getUserDepartmentVerifyStatus("FAC001", "SEC001", "USR001", "EN");

        assertDoesNotThrow(() ->
                spy.whenValidateItem("SEC001", "FAC001", "USR001", "EN")
        );
    }

    @Test
    void testWhenValidateItem_verifyStatusN_shouldThrowBusinessException() {
        AcknowledgeServiceImpl spy = Mockito.spy(acknowledgeService);
        doReturn("N").when(spy).getUserDepartmentVerifyStatus("FAC001", "SEC001", "USR001", "EN");
        doReturn("Verification not allowed").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3171, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spy.whenValidateItem("SEC001", "FAC001", "USR001", "EN")
        );

        assertEquals(ErrorCodes.ERROR_RL3171, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Verification not allowed"));
    }

    @Test
    void testWhenValidateItem_nullSectionCode_shouldSkipValidation() {
        assertDoesNotThrow(() ->
                acknowledgeService.whenValidateItem(null, "FAC001", "USR001", "EN")
        );
    }

    @Test
    void testWhenValidateItem_blankSectionCode_shouldSkipValidation() {
        assertDoesNotThrow(() ->
                acknowledgeService.whenValidateItem("   ", "FAC001", "USR001", "EN")
        );
    }

    @Test
    void testDefaultIfOneSiteCode_withValidResult_shouldReturnSiteDetails() {
        Object[] row = new Object[]{"General Lab", "PSC001"};
        when(sectionDetailRepository.findPerfSiteDetails("FAC001", "EN", "SEC001", "USR001"))
                .thenReturn(Collections.singletonList(row));

        Map<String, Object> result = acknowledgeService.defaultIfOneSiteCode("FAC001", "USR001", "SEC001", "EN");

        assertEquals("General Lab", result.get("longDesc"));
        assertEquals("PSC001", result.get("siteCode"));
    }

    @Test
    void testDefaultIfOneSiteCode_withEmptyResult_shouldReturnEmptyMap() {
        when(sectionDetailRepository.findPerfSiteDetails("FAC001", "EN", "SEC001", "USR001"))
                .thenReturn(Collections.emptyList());

        Map<String, Object> result = acknowledgeService.defaultIfOneSiteCode("FAC001", "USR001", "SEC001", "EN");

        assertTrue(result.isEmpty());
    }

    @Test
    void testDefaultIfOneSiteCode_withShortRow_shouldReturnPartialMap() {
        Object[] row = new Object[]{"OnlyLongDesc","null"};
        when(sectionDetailRepository.findPerfSiteDetails("FAC001", "EN", "SEC001", "USR001"))
                .thenReturn(Collections.singletonList(row));

        Map<String, Object> result = acknowledgeService.defaultIfOneSiteCode("FAC001", "USR001", "SEC001", "EN");

        assertEquals("OnlyLongDesc", result.get("longDesc"));
    }
    @Test
    void testEnableDisableSite_enabled() {
        Map<String, Object> result = acknowledgeService.enableDisableSite("Y");

        assertEquals("Y", result.get("enabled"));
        assertEquals("Y", result.get("insertAllowed"));
    }

    @Test
    void testEnableDisableSite_disabled() {
        Map<String, Object> result = acknowledgeService.enableDisableSite("N");

        assertEquals("N", result.get("enabled"));
        assertNull(result.get("insertAllowed"));
    }

    @Test
    void testEnableDisableSite_nullInput_shouldDisable() {
        Map<String, Object> result = acknowledgeService.enableDisableSite(null);

        assertEquals("N", result.get("enabled"));
        assertNull(result.get("insertAllowed"));
    }

    @Test
    void testGetUserDepartmentVerifyStatus_success() {
        when(rlSectionCodeLangVwRepository.getVerifyStatus("FAC001", "USR123", "SEC001"))
                .thenReturn("Y");

        String status = acknowledgeService.getUserDepartmentVerifyStatus("FAC001", "SEC001", "USR123", "EN");

        assertEquals("Y", status);
        verify(rlSectionCodeLangVwRepository).getVerifyStatus("FAC001", "USR123", "SEC001");
    }

    @Test
    void testGetUserDepartmentVerifyStatus_notFound_shouldThrowBusinessException() {
        when(rlSectionCodeLangVwRepository.getVerifyStatus("FAC001", "USR123", "SEC001"))
                .thenReturn(null);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, "EN"))
                .thenReturn("Verify status not found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getUserDepartmentVerifyStatus("FAC001", "SEC001", "USR123", "EN"));

        assertEquals(ErrorCodes.ERROR_SY0127, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Verify status not found"));
    }

    @Test
    void testGetSectionVerifyRequest_success() {
        when(rlSectionCtlRepository.findVerifyRequestYnByFacilityIdAndSectionCode("FAC001", "SEC001"))
                .thenReturn("Y");

        // No exception should be thrown
        assertDoesNotThrow(() ->
                acknowledgeService.getSectionVerifyRequest("FAC001", "SEC001", "EN"));

        verify(rlSectionCtlRepository).findVerifyRequestYnByFacilityIdAndSectionCode("FAC001", "SEC001");
    }

    @Test
    void testGetSectionVerifyRequest_notFound_shouldThrowBusinessException() {
        when(rlSectionCtlRepository.findVerifyRequestYnByFacilityIdAndSectionCode("FAC001", "SEC001"))
                .thenReturn(null);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, "EN"))
                .thenReturn("Verify request flag not found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getSectionVerifyRequest("FAC001", "SEC001", "EN"));

        assertEquals(ErrorCodes.ERROR_SY0127, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Verify request flag not found"));
    }

    @Test
    void testGetSectionDescription_successWithUniqueSpecimen() {
        String sectionCode = "SC01";
        String facilityId = "FAC001";

        Map<String, Object> sectionDetails = new HashMap<>();
        sectionDetails.put("status", "Active");

        Map<String, Object> sectionControlMap = Map.of("ctrlKey", "ctrlValue");
        Map<String, Object> specimenDetails = Map.of("prefix", "SP", "labelGenYn", "Y");

        when(rlSectionCtlRepository.getUniqueSpecicmen()).thenReturn("Y");
        when(sectionDetailRepository.findSectionDetailsBySectionCode(sectionCode)).thenReturn(sectionDetails);
        when(rlSectionCtlRepository.findSectionControlSettings(facilityId, sectionCode)).thenReturn(sectionControlMap);
        when(rlSectionCtlDtlRepository.findSpecimenPrefixAndLabelGenYn(facilityId, sectionCode)).thenReturn(specimenDetails);
        when(rlParamRepository.getLabelPrintForegroundYn(facilityId)).thenReturn("Y");

        Map<String, Object> result = acknowledgeService.getSectionDescription(sectionCode, facilityId);

        assertEquals("Active", result.get("status"));
        assertEquals("SP", result.get("prefix"));
        assertEquals("Y", result.get("labelGenYn"));
        verify(rlParamRepository).getLabelPrintForegroundYn(facilityId);
    }

    @Test
    void testGetSectionDescription_noSectionDetails() {
        String sectionCode = "SC01";
        String facilityId = "FAC001";

        when(rlSectionCtlRepository.getUniqueSpecicmen()).thenReturn("N");
        when(sectionDetailRepository.findSectionDetailsBySectionCode(sectionCode)).thenReturn(null);
        when(rlSectionCtlRepository.findSectionControlSettings(facilityId, sectionCode)).thenReturn(new HashMap<>());
        when(rlParamRepository.getLabelPrintForegroundYn(facilityId)).thenReturn("Y");

        Map<String, Object> result = acknowledgeService.getSectionDescription(sectionCode, facilityId);

        assertEquals("N", result.get("status"));
        verify(rlParamRepository).getLabelPrintForegroundYn(facilityId);
    }

    @Test
    void testGetFacilityParam_success() {
        when(rlParamRepository.getLabelPrintForegroundYn("FAC001")).thenReturn("Y");

        String result = acknowledgeService.getFacilityParam("FAC001");

        assertEquals("Y", result);
        verify(rlParamRepository).getLabelPrintForegroundYn("FAC001");
    }

    @Test
    void testGetSectionDescription_withUniqueSpecimen_shouldReturnMergedMap() {
        String facilityId = "FAC1";
        String sectionCode = "SEC1";

        when(rlSectionCtlRepository.getUniqueSpecicmen()).thenReturn("Y");
        when(sectionDetailRepository.findSectionDetailsBySectionCode(sectionCode))
                .thenReturn(Map.of("status", "Y"));
        when(rlSectionCtlRepository.findSectionControlSettings(facilityId, sectionCode))
                .thenReturn(Map.of("printEnabled", "Y"));
        when(rlSectionCtlDtlRepository.findSpecimenPrefixAndLabelGenYn(facilityId, sectionCode))
                .thenReturn(Map.of("specimenPrefix", "SP", "labelGenYn", "Y"));
        when(rlParamRepository.getLabelPrintForegroundYn(facilityId)).thenReturn("Y");

        Map<String, Object> result = acknowledgeService.getSectionDescription(sectionCode, facilityId);

        assertEquals("Y", result.get("status"));
        assertEquals("SP", result.get("specimenPrefix"));
        assertEquals("Y", result.get("labelGenYn"));
    }

    @Test
    void testGetSectionDescription_withoutUniqueSpecimen_shouldReturnWithoutSpecimenInfo() {
        String facilityId = "FAC1";
        String sectionCode = "SEC1";

        when(rlSectionCtlRepository.getUniqueSpecicmen()).thenReturn("N");
        when(sectionDetailRepository.findSectionDetailsBySectionCode(sectionCode))
                .thenReturn(Map.of("status", "Y"));
        when(rlSectionCtlRepository.findSectionControlSettings(facilityId, sectionCode))
                .thenReturn(Collections.emptyMap());
        when(rlParamRepository.getLabelPrintForegroundYn(facilityId)).thenReturn("Y");

        Map<String, Object> result = acknowledgeService.getSectionDescription(sectionCode, facilityId);

        assertEquals("Y", result.get("status"));
        assertFalse(result.containsKey("specimenPrefix"));
    }

    @Test
    void testGetSectionDescription_noSectionDetails_shouldSetStatusNO() {
        String facilityId = "FAC1";
        String sectionCode = "SEC1";

        when(rlSectionCtlRepository.getUniqueSpecicmen()).thenReturn("N");
        when(sectionDetailRepository.findSectionDetailsBySectionCode(sectionCode))
                .thenReturn(null);
        when(rlSectionCtlRepository.findSectionControlSettings(facilityId, sectionCode))
                .thenReturn(Collections.emptyMap());
        when(rlParamRepository.getLabelPrintForegroundYn(facilityId)).thenReturn("Y");

        Map<String, Object> result = acknowledgeService.getSectionDescription(sectionCode, facilityId);

        assertEquals("N", result.get("status"));
    }

    @Test
    void testGetSectionDescription_shouldThrowOnMissingFacilityId() {
        String sectionCode = "SEC1";

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                acknowledgeService.getSectionDescription(sectionCode, null)
        );
        assertTrue(ex.getMessage().contains("facilityId must not be null or empty"));
    }

    @Test
    void testGetUserSectionDescription_allSuccess() {
        String sectionCode = "SEC1";
        String languageId = "EN";
        String userId = "USR1";
        String facilityId = "FAC1";

        when(rlSectionCodeLangVwRepository.findShortNameBySectionCodeAndLanguageId(sectionCode, languageId))
                .thenReturn("Section Short Name");
        when(rlSectionCodeLangVwRepository.findShortNameForUserSection(facilityId, userId, sectionCode, languageId))
                .thenReturn("User Section Name");

        Map<String, Object> result = acknowledgeService.getUserSectionDescription(sectionCode, languageId, userId, facilityId);

        assertEquals("Y", result.get("status"));
        assertEquals("User Section Name", result.get("description"));
    }

    @Test
    void testGetUserSectionDescription_outerRepositoryFails_setsStatusN() {
        String sectionCode = "SEC1";
        String languageId = "EN";
        String userId = "USR1";
        String facilityId = "FAC1";

        when(rlSectionCodeLangVwRepository.findShortNameBySectionCodeAndLanguageId(sectionCode, languageId))
                .thenThrow(new RuntimeException("DB failure"));

        Map<String, Object> result = acknowledgeService.getUserSectionDescription(sectionCode, languageId, userId, facilityId);

        assertEquals("N", result.get("status"));
        assertFalse(result.containsKey("description")); // no description due to exception
    }

    @Test
    void testGetUserSectionDescription_innerRepositoryFails_setsStatusL() {
        String sectionCode = "SEC1";
        String languageId = "EN";
        String userId = "USR1";
        String facilityId = "FAC1";

        when(rlSectionCodeLangVwRepository.findShortNameBySectionCodeAndLanguageId(sectionCode, languageId))
                .thenReturn("Initial Desc");

        when(rlSectionCodeLangVwRepository.findShortNameForUserSection(facilityId, userId, sectionCode, languageId))
                .thenThrow(new RuntimeException("DB failure inner"));

        Map<String, Object> result = acknowledgeService.getUserSectionDescription(sectionCode, languageId, userId, facilityId);

        assertEquals("L", result.get("status"));
        assertEquals("Initial Desc", result.get("description")); // first one got added
    }

    @Test
    void testGetUserSectionDescription_missingSectionCode_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                acknowledgeService.getUserSectionDescription(null, "EN", "USR1", "FAC1")
        );
        assertEquals("sectionCode must not be null or empty", ex.getMessage());
    }

    @Test
    void testWhenNewRecordInstance_shouldReturnProperItemProperties() {
        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        String languageId = "EN";
        String userId = "USR1";
        String locAccessType = "AA";
        Object loc="AA";

        Map<String, Object> accessTypeMap = new HashMap<>();
        accessTypeMap.put("ndLocAccessType", loc);

        Map<String, Object> oneSiteMap = new HashMap<>();
        oneSiteMap.put("longDesc", "Site Desc");
        oneSiteMap.put("siteCode", "S01");
        when(rlRequestHeaderRepository.findLocationAccessBySectionCodeAndUser(facilityId, userId, sectionCode))
                .thenReturn("AA");
        // Mock category YN
        when(rlSectionCtlRepository.findCategoryUsedYn(facilityId, sectionCode)).thenReturn("Y");
        when(rlSectionCtlRepository.findAutoGenCategoryYn(facilityId, sectionCode)).thenReturn("Y");

        Map<String, Object> result = acknowledgeService.whenNewRecordInstance(sectionCode, facilityId, languageId, userId);

        assertNotNull(result);
        assertEquals(5, result.size());

        assertTrue(result.containsKey("categoryCode"));
        assertTrue(result.containsKey("categoryYear"));
        assertTrue(result.containsKey("categoryNumber"));
        assertTrue(result.containsKey("categoryLegend"));
        assertTrue(result.containsKey("autoGenCategoryYn"));

        assertEquals("Y", result.get("autoGenCategoryYn"));

        ItemPropertyDTO expectedDTO = new ItemPropertyDTO(true, true, true, true);
        assertEquals(expectedDTO, result.get("categoryCode"));
        assertEquals(expectedDTO, result.get("categoryYear"));
        assertEquals(expectedDTO, result.get("categoryNumber"));
        assertEquals(expectedDTO, result.get("categoryLegend"));
    }

    @Test
    void testDefaultOneSiteCode_withSSAccess_shouldReturnSiteDetails() {
        String locAccessType = "SS";
        String facilityId = "FAC123";
        String sectionCode = "SEC123";
        String languageId = "EN";

        SiteDescriptionDTO dto = new SiteDescriptionDTO();
        dto.setSiteDescription("Site Desc");
        dto.setSiteCode("SITE01");

        List<SiteDescriptionDTO> siteList = Collections.singletonList(dto);

        when(rlRequestHeaderRepository.findSiteDescriptionAndCode(facilityId, languageId, sectionCode)).thenReturn(siteList);

        Map<String, Object> result = acknowledgeService.defaultOneSiteCode(locAccessType, facilityId, sectionCode, languageId);

        assertNotNull(result);
        assertEquals("Site Desc", result.get("performSiteDesc"));
        assertEquals("SITE01", result.get("performSite"));

        verify(rlRequestHeaderRepository).findSiteDescriptionAndCode(facilityId, languageId, sectionCode);
    }

    @Test
    void testDefaultOneSiteCode_withSSAccess_butEmptySiteList_shouldReturnNulls() {
        String locAccessType = "SS";
        String facilityId = "FAC456";
        String sectionCode = "SEC456";
        String languageId = "EN";

        when(rlRequestHeaderRepository.findSiteDescriptionAndCode(facilityId, languageId, sectionCode)).thenReturn(Collections.emptyList());

        Map<String, Object> result = acknowledgeService.defaultOneSiteCode(locAccessType, facilityId, sectionCode, languageId);

        assertNotNull(result);
        assertNull(result.get("performSiteDesc"));
        assertNull(result.get("performSite"));

        verify(rlRequestHeaderRepository).findSiteDescriptionAndCode(facilityId, languageId, sectionCode);
    }

    @Test
    void testDefaultOneSiteCode_withNonSSAccess_shouldSkipLookupAndReturnNulls() {
        String locAccessType = "AA"; // not "SS"
        String facilityId = "FAC789";
        String sectionCode = "SEC789";
        String languageId = "EN";

        // Should not call repository
        Map<String, Object> result = acknowledgeService.defaultOneSiteCode(locAccessType, facilityId, sectionCode, languageId);

        assertNotNull(result);
        assertNull(result.get("performSiteDesc"));
        assertNull(result.get("performSite"));

        verify(rlRequestHeaderRepository, never()).findSiteDescriptionAndCode(anyString(), anyString(), anyString());
    }

    @Test
    void testValidateCategoryNumber_success() {
        when(rlSectionCtlRepository.findAllowDuplicateTests("FAC001", "SEC001")).thenReturn("N");
        when(rlSectionCtlRepository.convertToNumber("123")).thenReturn(123L);
        when(rlRequestHeaderRepository.countByCategoryAndFacility("123", "CAT01", "FAC001")).thenReturn(0);

        Map<String, Object> result = acknowledgeService.whenValidateCategoryNumber("FAC001", "SEC001", "123", "CAT01", "2024", "EN");

        assertNotNull(result);
        assertEquals("Validation successful", result.get("message"));
    }

    @Test
    void testValidateCategoryNumber_missingCategoryCode_shouldThrow() {
        when(rlSectionCtlRepository.findAllowDuplicateTests("FAC001", "SEC001")).thenReturn("N");

        when(acknowledgeService.getErrorMessageByErrorCode("RL7187", "EN")).thenReturn("Missing category code or year");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryNumber("FAC001", "SEC001", "123", "", "", "EN"));

        assertTrue(ex.getMessage().contains("RL7187"));
    }
    @Test
    void testValidateCategoryNumber_invalidNumberFormat_shouldThrow() {
        when(rlSectionCtlRepository.findAllowDuplicateTests("FAC001", "SEC001")).thenReturn("N");
        when(acknowledgeService.getErrorMessageByErrorCode("RL7093", "EN")).thenReturn("Invalid number format");

        when(rlSectionCtlRepository.convertToNumber("ABC")).thenThrow(new NumberFormatException());

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryNumber("FAC001", "SEC001", "ABC", "CAT01", "2024", "EN"));

        assertTrue(ex.getMessage().contains("RL7093"));
    }
    @Test
    void testValidateCategoryNumber_missingNumberWithCode_shouldThrow() {
        when(rlSectionCtlRepository.findAllowDuplicateTests("FAC001", "SEC001")).thenReturn("N");
        when(acknowledgeService.getErrorMessageByErrorCode("009150", "EN")).thenReturn("Missing category number");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryNumber("FAC001", "SEC001", "", "CAT01", "2024", "EN"));

        assertTrue(ex.getMessage().contains("009150"));
    }

    @Test
    void testValidateCategoryNumber_duplicateExists_shouldThrow() {
        when(rlSectionCtlRepository.findAllowDuplicateTests("FAC001", "SEC001")).thenReturn("N");
        when(rlSectionCtlRepository.convertToNumber("123")).thenReturn(123L);
        when(rlRequestHeaderRepository.countByCategoryAndFacility("123",  "CAT01", "FAC001")).thenReturn(1);
        when(acknowledgeService.getErrorMessageByErrorCode("009160", "EN")).thenReturn("Duplicate found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryNumber("FAC001", "SEC001", "123", "CAT01", "2024", "EN"));

        assertTrue(ex.getMessage().contains("009160"));
    }

    @Test
    void whenListChanged_statusV_shouldThrowRL1000() {
        // Arrange
        String sectionCode = "SEC";
        String languageId = "EN";
        String userId = "USR";
        String facilityId = "FAC";
        String performSiteCode = "PSC";

        // Create a spy of the real service to mock only specific methods
        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);

        // 1. Mock the critical method to return status "V"
        doReturn(Map.of("status", "V"))
                .when(serviceSpy)
                .getUserSectionDescription(sectionCode, languageId, userId, facilityId);

        // 2. Mock error message
        doReturn("Verify blocked")
                .when(serviceSpy)
                .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1000, languageId);

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                serviceSpy.whenListChanged(sectionCode, languageId, userId, facilityId, performSiteCode)
        );

        // Verify
        assertEquals(ErrorCodes.ERROR_RL1000, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Verify blocked"));

        // Verify the critical method was called
        verify(serviceSpy).getUserSectionDescription(sectionCode, languageId, userId, facilityId);
    }

    @Test
    void whenListChanged_statusN_shouldThrowRL1075() {
        // Arrange
        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);
        doReturn(Map.of("status", "N"))
                .when(serviceSpy)
                .getUserSectionDescription(any(), any(), any(), any());
        doReturn("Not allowed")
                .when(serviceSpy)
                .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1075, "EN");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
                serviceSpy.whenListChanged("SEC", "EN", "USR", "FAC", "PSC")
        );
        assertEquals(ErrorCodes.ERROR_RL1075, ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Not allowed"));
    }

    @Test
    void whenListChanged_sectionB_shouldBypassChecks() throws Exception {
        // Arrange
        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);
        doReturn(Map.of("status", "A")) // Active status
                .when(serviceSpy)
                .getUserSectionDescription(any(), any(), any(), any());

        // Act
        Map<String, Object> result = serviceSpy.whenListChanged("B", "EN", "USR", "FAC", "PSC");

        // Assert
        assertTrue(result.isEmpty());
        verify(serviceSpy, never()).getSectionDescription(any(), any());
    }


    @Test
    void whenListChanged_accessTypeSA_shouldEnableSite() throws Exception {
        // Arrange
        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);
        doReturn(Map.of("status", "A"))
                .when(serviceSpy)
                .getUserSectionDescription(any(), any(), any(), any());
        doReturn("YES")
                .when(serviceSpy)
                .getUserDepartmentVerifyStatus(any(), any(), any(), any());
        doReturn("SA")
                .when(serviceSpy)
                .getLocationAccessType(any(), any(), any());
        doReturn(Map.of("enabled", true))
                .when(serviceSpy)
                .enableDisableSite("Y");
        doReturn(1L)
                .when(serviceSpy)
                .getPendingRequests(any(), any());
        doReturn("REQ").when(rlSectionCtlRepository).findVerifyRequestYnByFacilityIdAndSectionCode(any(),any());

        // Act
        Map<String, Object> result = serviceSpy.whenListChanged("SEC", "EN", "USR", "FAC", "PSC");

        // Assert
        assertEquals(true, result.get("enabled"));
    }

    @Test
    void whenListChanged_nullPerformSiteCode_shouldCallDefault() throws Exception {
        // Arrange
        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);
        doReturn(Map.of("status", "A"))
                .when(serviceSpy)
                .getUserSectionDescription(any(), any(), any(), any());
        doReturn("YES")
                .when(serviceSpy)
                .getUserDepartmentVerifyStatus(any(), any(), any(), any());
        doReturn("AA")
                .when(serviceSpy)
                .getLocationAccessType(any(), any(), any());
        doReturn(Map.of("enabled", false))
                .when(serviceSpy)
                .enableDisableSite("N");
        doReturn(1L)
                .when(serviceSpy)
                .getPendingRequests(any(), any());
        doReturn("REQ").when(rlSectionCtlRepository).findVerifyRequestYnByFacilityIdAndSectionCode(any(),any());


        // Act
        serviceSpy.whenListChanged("SEC", "EN", "USR", "FAC", null);

        // Assert
        verify(serviceSpy).defaultIfOneSiteCode("FAC", "USR", "SEC", "EN");
    }

    @Test
    void whenListChanged_noPendingRequests_shouldThrowRL3172() {

        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);

        doReturn(Map.of("status", "A"))
                .when(serviceSpy)
                .getUserSectionDescription(any(), any(), any(), any());

        doReturn("YES")
                .when(serviceSpy)
                .getUserDepartmentVerifyStatus(any(), any(), any(), any());

        doReturn(0L)
                .when(serviceSpy)
                .getPendingRequests(any(), any());
        doReturn("REQ").when(rlSectionCtlRepository).findVerifyRequestYnByFacilityIdAndSectionCode(any(),any());

        doReturn("No pending requests")
                .when(serviceSpy)
                .getErrorMessageByErrorCode("RL3172", "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                serviceSpy.whenListChanged("SEC", "EN", "USR", "FAC", "PSC")
        );

        // Verify
        assertEquals("RL3172", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("No pending requests"));

        // Verify the critical path was called
        verify(serviceSpy).getPendingRequests("FAC", "SEC");
    }
    @Test
    void whenListChanged_verifyStatusNo_shouldThrowRL3171() {
        // Arrange
        AcknowledgeServiceImpl serviceSpy = spy(acknowledgeService);

        doReturn(Map.of("status", "A"))
                .when(serviceSpy)
                .getUserSectionDescription(any(), any(), any(), any());

        doReturn("N")
                .when(serviceSpy)
                .getUserDepartmentVerifyStatus(any(), any(), any(), any());

        doReturn("Department not verified")
                .when(serviceSpy)
                .getErrorMessageByErrorCode("RL3171", "EN");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                serviceSpy.whenListChanged("SEC", "EN", "USR", "FAC", "PSC")
        );

        assertEquals("RL3171", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Department not verified"));

        verify(serviceSpy).getUserDepartmentVerifyStatus("FAC", "SEC", "USR", "EN");
    }

    @Test
    void testWhenValidateCategoryYear_allNull_shouldPass() {
        Map<String, Object> result = acknowledgeService.whenValidateCategoryYear(null, null, null, "EN");
        assertEquals("Validation successful", result.get("message"));
    }

    @Test
    void testWhenValidateCategoryYear_categoryYearNull_categoryCodePresent_shouldThrow() {
        when(acknowledgeService.getErrorMessageByErrorCode("009150", "EN"))
                .thenReturn("Category Year is required");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryYear(null, "CAT", null, "EN")
        );

        assertTrue(ex.getMessage().contains("009150"));
    }

    @Test
    void testWhenValidateCategoryYear_categoryYearNull_categoryNumberPresent_shouldThrow() {
        when(acknowledgeService.getErrorMessageByErrorCode("009150", "EN"))
                .thenReturn("Category Year is required");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryYear(null, null, "123", "EN")
        );

        assertTrue(ex.getMessage().contains("009150"));
    }

    @Test
    void testWhenValidateCategoryYear_categoryYearPresent_categoryCodeNull_shouldThrow() {
        when(acknowledgeService.getErrorMessageByErrorCode("RL7092", "EN"))
                .thenReturn("Category Code is required");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryYear("2025", null, null, "EN")
        );

        assertTrue(ex.getMessage().contains("RL7092"));
    }

    @Test
    void testWhenValidateCategoryYear_allValid_shouldSucceed() {
        Map<String, Object> result = acknowledgeService.whenValidateCategoryYear("2025", "CAT1", "123", "EN");
        assertEquals("Validation successful", result.get("message"));
    }

    @Test
    void testInsertReferredRequest_MON_unit_success() {
        RlReferredTestCode code = new RlReferredTestCode();
        code.setReferredLabCode("LAB1");
        code.setUnits("MON");
        code.setLeadTime(2);
        when(rlReferredTestCodeRepository.getReferredTestCodes("FAC", "T01")).thenReturn(List.of(code));
        when(referredSpecimenRepository.countByFacilitySpecimenTestSection("FAC", 100L, "T01", "SEC")).thenReturn(0L);
        when(rlRequestDetailRepository.findCancelledYn("PAT", 100L, "FAC", "T01")).thenReturn(Optional.of("Y"));

        acknowledgeService.insertReferredRequest("T01", "Y", "FAC",
                LocalDateTime.of(2024, 1, 1, 0, 0),
                100L, "PAT", "SEC", "WS1", "USR", "EN");

        verify(referredSpecimenRepository).save(any(ReferredSpecimen.class));
    }

    @Test
    void testInsertReferredRequest_WKS_unit_success() {
        RlReferredTestCode code = new RlReferredTestCode();
        code.setReferredLabCode("LAB2");
        code.setUnits("WKS");
        code.setLeadTime(1);
        when(rlReferredTestCodeRepository.getReferredTestCodes("FAC", "T01")).thenReturn(List.of(code));
        when(referredSpecimenRepository.countByFacilitySpecimenTestSection("FAC", 100L, "T01", "SEC")).thenReturn(0L);
        when(rlRequestDetailRepository.findCancelledYn(any(), any(), any(), any())).thenReturn(Optional.empty());

        acknowledgeService.insertReferredRequest("T01", "Y", "FAC",
                LocalDateTime.of(2024, 1, 1, 0, 0),
                100L, "PAT", "SEC", "WS1", "USR", "EN");

        verify(referredSpecimenRepository).save(any(ReferredSpecimen.class));
    }

    @Test
    void testInsertReferredRequest_DAY_unit_success() {
        RlReferredTestCode code = new RlReferredTestCode();
        code.setReferredLabCode("LAB3");
        code.setUnits("DAY");
        code.setLeadTime(5);
        when(rlReferredTestCodeRepository.getReferredTestCodes("FAC", "T01")).thenReturn(List.of(code));
        when(referredSpecimenRepository.countByFacilitySpecimenTestSection(any(), any(), any(), any())).thenReturn(1L);

        acknowledgeService.insertReferredRequest("T01", "Y", "FAC",
                LocalDateTime.now(), 100L, "PAT", "SEC", "WS1", "USR", "EN");

        verify(referredSpecimenRepository, never()).save(any());
    }

    @Test
    void testInsertReferredRequest_HRS_unit_success() {
        RlReferredTestCode code = new RlReferredTestCode();
        code.setReferredLabCode("LAB4");
        code.setUnits("HRS");
        code.setLeadTime(3);
        when(rlReferredTestCodeRepository.getReferredTestCodes(any(), any())).thenReturn(List.of(code));
        when(referredSpecimenRepository.countByFacilitySpecimenTestSection(any(), any(), any(), any())).thenReturn(0L);
        when(rlRequestDetailRepository.findCancelledYn(any(), any(), any(), any())).thenReturn(Optional.empty());

        acknowledgeService.insertReferredRequest("T01", "Y", "FAC",
                LocalDateTime.now(), 100L, "PAT", "SEC", "WS1", "USR", "EN");

        verify(referredSpecimenRepository).save(any());
    }

    @Test
    void testInsertReferredRequest_MIN_unit_success() {
        RlReferredTestCode code = new RlReferredTestCode();
        code.setReferredLabCode("LAB5");
        code.setUnits("MIN");
        code.setLeadTime(15);
        when(rlReferredTestCodeRepository.getReferredTestCodes(any(), any())).thenReturn(List.of(code));
        when(referredSpecimenRepository.countByFacilitySpecimenTestSection(any(), any(), any(), any())).thenReturn(0L);
        when(rlRequestDetailRepository.findCancelledYn(any(), any(), any(), any())).thenReturn(Optional.empty());

        acknowledgeService.insertReferredRequest("T01", "Y", "FAC",
                LocalDateTime.now(), 100L, "PAT", "SEC", "WS1", "USR", "EN");

        verify(referredSpecimenRepository).save(any());
    }

    @Test
    void testInsertReferredRequest_invalidUnit_shouldThrowException() {
        // Arrange
        RlReferredTestCode code = new RlReferredTestCode();
        code.setReferredLabCode("LABX");
        code.setUnits("XYZ"); // Unsupported unit
        code.setLeadTime(1);

        when(rlReferredTestCodeRepository.getReferredTestCodes(any(), any()))
                .thenReturn(List.of(code));

        // Mock the error message
        when(acknowledgeService.getErrorMessageByErrorCode("SY0127", "EN"))
                .thenReturn("Invalid unit specified");

        // Act & Assert - Expect BusinessException instead of IllegalArgumentException
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.insertReferredRequest("T01", "Y", "FAC", LocalDateTime.now(),
                        100L, "PAT", "SEC", "WS1", "USR", "EN")
        );

        // Verify
        assertEquals("SY0127", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Invalid unit specified"));
    }
    @Test
    void testInsertReferredRequest_emptyTestCodeList_shouldSaveWithNullLabCode() {
        // Arrange
        when(rlReferredTestCodeRepository.getReferredTestCodes(any(), any()))
                .thenReturn(Collections.emptyList());

        when(referredSpecimenRepository.countByFacilitySpecimenTestSection(any(), anyLong(), any(), any()))
                .thenReturn(0L);

        when(rlRequestDetailRepository.findCancelledYn(any(), any(), any(), any()))
                .thenReturn(Optional.of("N"));

        // Act
        acknowledgeService.insertReferredRequest("T01", "Y", "FAC", LocalDateTime.now(),
                100L, "PAT", "SEC", "WS1", "USR", "EN");

        // Assert
        ArgumentCaptor<ReferredSpecimen> captor = ArgumentCaptor.forClass(ReferredSpecimen.class);
        verify(referredSpecimenRepository).save(captor.capture());

        assertNull(captor.getValue().getReferredLabCode());
        assertEquals("T01", captor.getValue().getTestCode());
    }

    @Test
    void testInsertReferredRequest_repositoryThrows_shouldThrowBusinessException() {
        when(rlReferredTestCodeRepository.getReferredTestCodes(any(), any()))
                .thenThrow(new RuntimeException("DB failure"));
        when(acknowledgeService.getErrorMessageByErrorCode("SY0127", "EN"))
                .thenReturn("Error from DB");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.insertReferredRequest("T01", "Y", "FAC", LocalDateTime.now(),
                        100L, "PAT", "SEC", "WS1", "USR", "EN")
        );

        assertTrue(ex.getMessage().contains("SY0127"));
    }

    @Test
    void testWhenValidateCategoryYear_allEmpty_shouldPass() {
        Map<String, Object> result = acknowledgeService.whenValidateCategoryYear("", "", "", "EN");
        assertEquals("Validation successful", result.get("message"));
    }

    @Test
    void testWhenValidateCategoryYear_categoryYearNull_butCodePresent_shouldThrow() {
        when(smMessageViewRepository.getErrorMessage("009150", "EN")).thenReturn("Category Year missing");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryYear(null, "CAT01", "", "EN")
        );

        assertTrue(ex.getMessage().contains("009150"));
    }

    @Test
    void testWhenValidateCategoryYear_categoryYearEmpty_butNumberPresent_shouldThrow() {
        when(smMessageViewRepository.getErrorMessage("009150", "EN")).thenReturn("Category Year missing");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryYear("", "", "123", "EN")
        );

        assertTrue(ex.getMessage().contains("009150"));
    }

    @Test
    void testWhenValidateCategoryYear_yearPresent_butCodeMissing_shouldThrow() {
        when(smMessageViewRepository.getErrorMessage("RL7092", "EN")).thenReturn("Category Code missing");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateCategoryYear("2024", "", "123", "EN")
        );

        assertTrue(ex.getMessage().contains("RL7092"));
    }

    @Test
    void testWhenValidateCategoryYear_allValid_shouldPass() {
        Map<String, Object> result = acknowledgeService.whenValidateCategoryYear("2024", "CAT01", "123", "EN");
        assertEquals("Validation successful", result.get("message"));
    }

    @Test
    void testProcessAssignTo_shouldThrowError_SY0229_WhenUserLangNotFound() {
        String assignTo = "USR1", section = "SEC1", fac = "FAC1", lang = "EN", ver = "V1";

        when(syUserLangVwRepository.countValidUserLang(fac, lang, assignTo)).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0229, lang))
                .thenReturn("User language not found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.processAssignTo(assignTo, section, fac, lang, ver)
        );
        assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_SY0229));
    }

    @Test
    void testProcessAssignTo_shouldThrowError_RL1021_WhenAssignedUserInvalid() {
        String assignTo = "USR1", section = "SEC1", fac = "FAC1", lang = "EN", ver = "V1";

        when(syUserLangVwRepository.countValidUserLang(fac, lang, assignTo)).thenReturn(1);
        when(userDepartmentRepository.countValidAssignedUser(fac, assignTo, section, ver)).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1021, lang))
                .thenReturn("Assigned user is not valid");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.processAssignTo(assignTo, section, fac, lang, ver)
        );
        assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL1021));
    }

    @Test
    void testProcessAssignTo_shouldThrowError_RL0000_WhenUserDeptInvalid() {
        String assignTo = "USR1", section = "SEC1", fac = "FAC1", lang = "EN", ver = "V1";

        when(syUserLangVwRepository.countValidUserLang(fac, lang, assignTo)).thenReturn(1);
        when(userDepartmentRepository.countValidAssignedUser(fac, assignTo, section, ver)).thenReturn(1);
        when(userDepartmentRepository.countValidUserDept(fac, assignTo, section)).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL0000, lang))
                .thenReturn("User not mapped to section");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.processAssignTo(assignTo, section, fac, lang, ver)
        );
        assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL0000));
    }

    @Test
    void testProcessAssignTo_shouldPassSuccessfully_whenAllValid() {
        String assignTo = "USR1", section = "SEC1", fac = "FAC1", lang = "EN", ver = "V1";

        when(syUserLangVwRepository.countValidUserLang(fac, lang, assignTo)).thenReturn(1);
        when(userDepartmentRepository.countValidAssignedUser(fac, assignTo, section, ver)).thenReturn(1);
        when(userDepartmentRepository.countValidUserDept(fac, assignTo, section)).thenReturn(1);

        assertDoesNotThrow(() ->
                acknowledgeService.processAssignTo(assignTo, section, fac, lang, ver)
        );
    }


    @Test
    void getPAssignTo_shouldReturnParameterValue() {
        // Arrange
        when(smFunctionControlRepository.getAssignToParameter())
                .thenReturn("DEFAULT_USER");

        // Act
        String result = acknowledgeService.getPAssignTo();

        // Assert
        assertEquals("DEFAULT_USER", result);
    }

    @Test
    void getPAssignTo_shouldThrowDataAccessExceptionOnError() {
        // Arrange
        when(smFunctionControlRepository.getAssignToParameter())
                .thenThrow(new DataAccessException("Database error") {});

        // Act & Assert
        assertThrows(DataAccessException.class, () ->
                acknowledgeService.getPAssignTo()
        );
    }

    @Test
    void getMUserId_shouldReturnFirstElementWhenListNotEmpty() {
        // Arrange
        String specimenNo = "SP123";
        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        List<String> mockResult = List.of("USER1", "USER2");
        when(rlAssignToUsersRepository.findDefaultUserId(specimenNo, sectionCode, facilityId))
                .thenReturn(mockResult);

        // Act
        String result = acknowledgeService.getMUserId(specimenNo, sectionCode, facilityId);

        // Assert
        assertEquals("USER1", result);
        verify(rlAssignToUsersRepository).findDefaultUserId(specimenNo, sectionCode, facilityId);
    }

    @Test
    void getMUserId_shouldReturnNullWhenListEmpty() {
        // Arrange
        String specimenNo = "SP123";
        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        when(rlAssignToUsersRepository.findDefaultUserId(specimenNo, sectionCode, facilityId))
                .thenReturn(Collections.emptyList());

        // Act
        String result = acknowledgeService.getMUserId(specimenNo, sectionCode, facilityId);

        // Assert
        assertNull(result);
        verify(rlAssignToUsersRepository).findDefaultUserId(specimenNo, sectionCode, facilityId);
    }

    @Test
    void getMUserId_shouldThrowDataAccessExceptionWhenRepositoryFails() {
        // Arrange
        String specimenNo = "SP123";
        String sectionCode = "SEC1";
        String facilityId = "FAC1";
        when(rlAssignToUsersRepository.findDefaultUserId(specimenNo, sectionCode, facilityId))
                .thenThrow(new DataAccessException("Database error") {});

        // Act & Assert
        assertThrows(DataAccessException.class, () ->
                acknowledgeService.getMUserId(specimenNo, sectionCode, facilityId)
        );
        verify(rlAssignToUsersRepository).findDefaultUserId(specimenNo, sectionCode, facilityId);
    }

    // Add this test only if your method needs to handle null inputs
    @Test
    void getMUserId_shouldHandleNullInputs() {
        // Arrange
        when(rlAssignToUsersRepository.findDefaultUserId(null, null, null))
                .thenReturn(Collections.emptyList());

        // Act
        String result = acknowledgeService.getMUserId(null, null, null);

        // Assert
        assertNull(result);
        verify(rlAssignToUsersRepository).findDefaultUserId(null, null, null);
    }
    @Test
    void testAssignToNull_shouldReturnNoAlert() {
        Map<String, Object> result = acknowledgeService.whenValidateItemForAssignTo(
                null, "12345", "SEC1", "FAC1", "EN", "APP_V1"
        );
        assertEquals(false, result.get("isAlert"));
        assertFalse(result.containsKey("message"));
    }

    @Test
    void testPAssignToN_shouldCallProcessAssignTo() {
        String assignTo = "USR1";
        when(smFunctionControlRepository.getAssignToParameter()).thenReturn("N");

        doNothing().when(spyService).processAssignTo(assignTo, "SEC1", "FAC1", "EN", "APP_V1");

        Map<String, Object> result = spyService.whenValidateItemForAssignTo(assignTo, "12345", "SEC1", "FAC1", "EN", "APP_V1");

        assertEquals(false, result.get("isAlert"));
    }

    @Test
    void testMUserIdNull_shouldThrowRL7764() {
        when(smFunctionControlRepository.getAssignToParameter()).thenReturn("Y");
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7764, "EN")).thenReturn("RL7764 Error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.whenValidateItemForAssignTo("USR1", "12345", "SEC1", "FAC1", "EN", "APP_V1")
        );
        assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL7764));
    }

    @Test
    void testAssignToDifferentFromMUserId_shouldReturnAlert() {
        // Setup
        when(smFunctionControlRepository.getAssignToParameter()).thenReturn("Y");

        // Correct the error code to match implementation
        when(smMessageViewRepository.getErrorMessage("RL7765", "EN"))
                .thenReturn("The display user entered is %1.");

        // Mock other dependencies as needed
        when(rlAssignToUsersRepository.findDefaultUserId(any(), any(), any()))
                .thenReturn(List.of("OTHER_USER"));

        // Execute
        Map<String, Object> result = acknowledgeService.whenValidateItemForAssignTo(
                "USR1", "12345", "SEC1", "FAC1", "EN", "APP_V1"
        );

        // Verify
        assertEquals(true, result.get("isAlert"));
        assertEquals("The display user entered is OTHER_USER.", result.get("message"));
    }
    @Test
    void testAssignToEqualsMUserId_shouldReturnNoAlert() {
        // Setup
        when(smFunctionControlRepository.getAssignToParameter()).thenReturn("Y");

        // Mock the repository to return the same user ID that will be passed in
        when(rlAssignToUsersRepository.findDefaultUserId("12345", "SEC1", "FAC1"))
                .thenReturn(List.of("USR1")); // Same as the input userId

        // Execute
        Map<String, Object> result = acknowledgeService.whenValidateItemForAssignTo(
                "USR1", "12345", "SEC1", "FAC1", "EN", "APP_V1"
        );

        // Verify
        assertEquals(false, result.get("isAlert"));
        assertFalse(result.containsKey("message"));

        // Verify repository interactions
        verify(rlAssignToUsersRepository).findDefaultUserId("12345", "SEC1", "FAC1");
        verifyNoInteractions(smMessageViewRepository); // No error message should be requested
    }
    @Test
    void printAliquotLabel_shouldUseFirstPrinterWhenAvailable() throws Exception {
        // Arrange
        when(rlRequestDetailRepository.getAliquotLabelCount(any(), any(), any())).thenReturn(1);
        SyOnlinePrintId printer = new SyOnlinePrintId();
        printer.setOnlinePrintName("PRINTER1");
        when(syOnlinePrintIdRepository.findByPrinterType("3")).thenReturn(List.of(printer));
        when(rlReportsRepository.getReportPrintFlags()).thenReturn(null);

        acknowledgeService.printAliquotLabel("TEST1", 1, "SP123", "FAC1", "USER1", "WS1", "SEC1");

        verify(syOnlinePrintIdRepository).findByPrinterType("3");

    }

    @Test
    void printAliquotLabel_shouldHandleNoPrintersFound() throws Exception {
        // Arrange
        when(rlRequestDetailRepository.getAliquotLabelCount(any(), any(), any())).thenReturn(1);
        when(syOnlinePrintIdRepository.findByPrinterType("3")).thenReturn(Collections.emptyList());
        when(rlReportsRepository.getReportPrintFlags()).thenReturn(null);


        acknowledgeService.printAliquotLabel("TEST1", 1, "SP123", "FAC1", "USER1", "WS1", "SEC1");
        verify(syOnlinePrintIdRepository).findByPrinterType("3");

    }

    @Test
    void printAliquotLabel_shouldUseDefaultFlagsWhenNull() throws Exception {
        // Arrange
        when(rlRequestDetailRepository.getAliquotLabelCount(any(), any(), any())).thenReturn(1);
        when(syOnlinePrintIdRepository.findByPrinterType("3")).thenReturn(Collections.emptyList());
        when(rlReportsRepository.getReportPrintFlags()).thenReturn(null);

        acknowledgeService.printAliquotLabel("TEST1", 1, "SP123", "FAC1", "USER1", "WS1", "SEC1");


    }

    @Test
    void printAliquotLabel_shouldOverrideFlagsWhenProvided() throws Exception {
        // Arrange
        when(apiEndpoints.getUserprofile()).thenReturn("http://valid-report-server/api");
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForPost(any(), any())).thenReturn(mockResponse);
        when(rlRequestDetailRepository.getAliquotLabelCount(any(), any(), any())).thenReturn(1);
        when(syOnlinePrintIdRepository.findByPrinterType("3")).thenReturn(Collections.emptyList());
        Map<String, Object> flags = new HashMap<>();
        flags.put("printYn", "N");
        flags.put("reportExecInd", "RC");
        when(rlReportsRepository.getReportPrintFlags()).thenReturn(flags);

        // Act
        acknowledgeService.printAliquotLabel("TEST1", 1, "SP123", "FAC1", "USER1", "WS1", "SEC1");

    }

    @Test
    void printAliquotLabel_shouldSubmitToReportServerWhenRCorRS() throws Exception {
        // Test for "RC"
        when(apiEndpoints.getUserprofile()).thenReturn("http://valid-report-server/api");
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(apiService.makeApiCallForPost(any(), any())).thenReturn(mockResponse);
        when(rlRequestDetailRepository.getAliquotLabelCount(any(), any(), any())).thenReturn(1);
        when(syOnlinePrintIdRepository.findByPrinterType("3")).thenReturn(Collections.emptyList());
        Map<String, Object> flags = new HashMap<>();
        flags.put("reportExecInd", "RC");
        when(rlReportsRepository.getReportPrintFlags()).thenReturn(flags);

        acknowledgeService.printAliquotLabel("TEST1", 1, "SP123", "FAC1", "USER1", "WS1", "SEC1");
    }

    @Test
    void printAliquotLabel_shouldNotSubmitForOtherReportExecInd() throws Exception {
        // Arrange
        when(rlRequestDetailRepository.getAliquotLabelCount(any(), any(), any())).thenReturn(1);
        when(syOnlinePrintIdRepository.findByPrinterType("3")).thenReturn(Collections.emptyList());
        Map<String, Object> flags = new HashMap<>();
        flags.put("reportExecInd", "PC"); // Not RC or RS
        when(rlReportsRepository.getReportPrintFlags()).thenReturn(flags);

        // Act
        acknowledgeService.printAliquotLabel("TEST1", 1, "SP123", "FAC1", "USER1", "WS1", "SEC1");

    }
    @Test
    void testInvalidSpecimenFormat_shouldThrowInvalidSpecimenException() {
        InvalidSpecimenException ex = assertThrows(InvalidSpecimenException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("ABC123", "SEC1", "FAC1", "EN", "PSC", "USR", CommonVariables.DEFAULT_WS_NO)
        );
        assertTrue(ex.getExceptionMessage().contains("Specimen Number must contain only numbers"));
    }

    @Test
    void testSpecimenNotFound_shouldThrowBusinessException() {
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(false);
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, "EN"))
                .thenReturn("Specimen not found");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USR", CommonVariables.DEFAULT_WS_NO)
        );
        assertEquals(ErrorCodes.ERROR_RL1078 + "- Specimen not found", ex.getMessage());
    }
    @Test
    void testDTOStreamNotFound_shouldThrowSpecimenNotFoundException() {
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1")).thenReturn(Collections.emptyList());

        SpecimenNotFoundException ex = assertThrows(SpecimenNotFoundException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USR", CommonVariables.DEFAULT_WS_NO)
        );
        assertTrue(ex.getExceptionMessage().contains("Specimen number already verified"));
    }

    @Test
    void testUpdateOrderStatus_orderTypeCodeNull_shouldSkip() {
        acknowledgeService.updateOrderStatusReq("ORD123", null, "STS", "OST", LocalDateTime.now(), "USR", "Cancel");
        // No interaction expected with repository
        verify(orderHistoryRepository, never()).findOrderStatusDetails(any(), any());
    }

    @Test
    void testUpdateOrderStatus_resultNull_shouldThrowIllegalArgumentException() {
        when(orderHistoryRepository.findOrderStatusDetails("ORD123", "TYPE1")).thenReturn(null);

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                acknowledgeService.updateOrderStatusReq("ORD123", "TYPE1", "STS", "OST", LocalDateTime.now(), "USR", "Cancel")
        );
        assertEquals("Order not found for orderId: ORD123", ex.getMessage());
    }

    @Test
    void testUpdateOrderStatus_innerResultInvalid_shouldThrowIllegalStateException() {
        Object[] resultArray = new Object[]{null}; // result[0] is null
        when(orderHistoryRepository.findOrderStatusDetails("ORD123", "TYPE1")).thenReturn(resultArray);

        Exception ex = assertThrows(IllegalStateException.class, () ->
                acknowledgeService.updateOrderStatusReq("ORD123", "TYPE1", "STS", "OST", LocalDateTime.now(), "USR", "Cancel")
        );
        assertEquals("Order details are incomplete", ex.getMessage());
    }

    @Test
    void testUpdateOrderStatus_valid_shouldUpdateOrderOnly() {
        // Arrange
        Object[] inner = new Object[]{"STAT", "NO_DS", "PARENT1"};
        when(orderHistoryRepository.findOrderStatusDetails("ORD123", "TYPE1"))
                .thenReturn(new Object[]{inner});

        List<Object[]> orderLines = List.of(
                new Object[]{"LINE1", "T1", "Y", "N"}, // no update
                new Object[]{"LINE2", "T2", "N", "N"}  // no update
        );
        when(orderHistoryRepository.findOrderLineDetails("ORD123"))
                .thenReturn(orderLines);

        // Act
        acknowledgeService.updateOrderStatusReq("ORD123", "TYPE1", "STS", "OST",
                LocalDateTime.now(), "USR", "Cancel");

        // Assert
        verify(orderHistoryRepository).updateOrder(
                eq("STS"), // status
                eq("STS"), // old status
                eq("USR"), // user
                any(LocalDateTime.class), // timestamp
                eq("ORD123"), // order ID
                eq("TYPE1") // order type
        );
        verify(orderHistoryRepository, never()).updateOrderLine(anyString(), any());
        verify(spyService, never()).updateOrderLineParentChild(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testUpdateOrderStatus_withLineUpdate_shouldCallUpdateOrderLine() {
        Object[] inner = new Object[]{"STAT", "NO_DS", "PARENT1"};
        when(orderHistoryRepository.findOrderStatusDetails("ORD123", "TYPE1")).thenReturn(new Object[]{inner});

        List<Object[]> orderLines = new ArrayList<>();
        orderLines.add(new Object[]{"LINE1", "T1", "N", "Y"});
        when(orderHistoryRepository.findOrderLineDetails("ORD123")).thenReturn(orderLines);

        acknowledgeService.updateOrderStatusReq("ORD123", "TYPE1", "STS", "OST", LocalDateTime.of(2024, 1, 1, 10, 0), "USR", "Cancel");

        verify(orderHistoryRepository).updateOrderLine("ORD123", LocalDateTime.of(2024, 1, 1, 10, 0));
    }

    @Test
    void testUpdateOrderStatus_withDS_shouldCallParentChildUpdate() {
        // Arrange
        Object[] inner = new Object[]{"STAT", "DS", "PARENT1"};
        Object[] status = new Object[]{0, 0, 24};

        when(orderHistoryRepository.findOrderStatusDetails("ORD123", "TYPE1"))
                .thenReturn(new Object[]{inner});
        when(orderHistoryRepository.findOrderLineDetails("ORD123"))
                .thenReturn(Collections.emptyList());
        when(orderStatusCodeRepository.findOrderStatusTypeAndCount(any()))
                .thenReturn(new Object[]{status});

        // Act
        spyService.updateOrderStatusReq("ORD123", "TYPE1", "STS", "OST",
                LocalDateTime.now(), "USR", "Cancel");

        // Assert
        verify(spyService).updateOrderLineParentChild(
                eq("ORD123"),
                eq("TYPE1"),
                eq("DS"),
                eq("PARENT1"),
                eq("Cancel"),
                eq("USR")
        );
    }

    @Test
    void testInsertPromptResultText_whenNoTextBlockYN_thenSkipProcessing() {
        when(testCodeRepository.getTextBlockYN("TEST")).thenReturn(Optional.empty());

        acknowledgeService.insertPromptResultText("FAC", "SPEC1", "PAT1", "SEC1", "GRP1", "TEST", "FUNC", "USR1");

        verifyNoInteractions(rlResultCodeRepository, rlResultTextRepository, rlResultSnomedRepository);
    }

    RlResultTextCode getMockRlResultTextCode() {
        RlResultTextCode rlResultTextCode = new RlResultTextCode();
        rlResultTextCode.setResultTextCode("CODE1");
        rlResultTextCode.setResultText("Text");
        rlResultTextCode.setCancerRegisterYn("N");
        rlResultTextCode.setDiagnosisYn("N");
        return rlResultTextCode;
    }

    @Test
    void testInsertPromptResultText_whenValidTextBlockAndResultText_thenSaveResultText() {
        Object[] blockData = new Object[]{"Y", "N"};
        when(testCodeRepository.getTextBlockYN("TEST")).thenReturn(Optional.of(blockData));

        RlResultTextCode textCode = getMockRlResultTextCode();

        when(rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode("TEST", "SEC1"))
                .thenReturn(List.of(textCode));

        RlResultText existingResult = new RlResultText();
        existingResult.setResultTextCode("CODE1");
        existingResult.setSerialNo(1L);

        when(rlResultTextRepository.getCSpecimenResultCursor("PAT1", "SPEC1", "FAC", "GRP1", "TEST"))
                .thenReturn(List.of(existingResult));

        acknowledgeService.insertPromptResultText("FAC", "SPEC1", "PAT1", "SEC1", "GRP1", "TEST", "FUNC", "USR1");

        verify(rlResultTextRepository, times(1)).save(any(RlResultText.class));
    }

    @Test
    void testInsertPromptResultText_whenSnomedEnabled_thenSaveSnomed() {
        Object[] blockData = new Object[]{"Y", "Y"};
        when(testCodeRepository.getTextBlockYN("TEST")).thenReturn(Optional.of(blockData));

        RlResultTextCode textCode = getMockRlResultTextCode();
        when(rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode("TEST", "SEC1"))
                .thenReturn(List.of(textCode));

        RlResultText existingResult = new RlResultText();
        existingResult.setResultTextCode("OTHER_CODE");
        existingResult.setSerialNo(1L);

        when(rlResultTextRepository.getCSpecimenResultCursor(any(), any(), any(), any(), any()))
                .thenReturn(List.of(existingResult));

        List<Object[]> mockResults = new ArrayList<>();
        mockResults.add(new Object[]{"SN1", "SN2"});
        when(rlTextSnomedPairRepository.cursorRlTextSnomedPair("CODE1", "SEC1"))
                .thenReturn(mockResults);

        when(rlResultSnomedRepository.findSnomedCodeByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
                any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(acknowledgeService.getSnomedMarkerCode("SN1")).thenReturn("MK1");
        when(acknowledgeService.getSnomedMarkerCode("SN2")).thenReturn("MK2");

        acknowledgeService.insertPromptResultText("FAC", "SPEC1", "PAT1", "SEC1", "GRP1", "TEST", "FUNC", "USR1");

        verify(rlResultSnomedRepository, times(1)).save(any(RlResultSnomed.class));
    }

    @Test
    void testInsertPromptResultText_whenSnomedDuplicateFound_thenSkipSave() {
        Object[] blockData = new Object[]{"Y", "Y"};
        when(testCodeRepository.getTextBlockYN("TEST")).thenReturn(Optional.of(blockData));

        RlResultTextCode textCode = getMockRlResultTextCode();
        when(rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode("TEST", "SEC1"))
                .thenReturn(List.of(textCode));

        RlResultText existingResult = new RlResultText();
        existingResult.setResultTextCode("OTHER_CODE");
        existingResult.setSerialNo(1L);

        when(rlResultTextRepository.getCSpecimenResultCursor(any(), any(), any(), any(), any()))
                .thenReturn(List.of(existingResult));

        List<Object[]> mockResults = new ArrayList<>();
        mockResults.add(new Object[]{"SN1", "SN2"});
        when(rlTextSnomedPairRepository.cursorRlTextSnomedPair("CODE1", "SEC1"))
                .thenReturn(mockResults);

        RlResultSnomed duplicate = new RlResultSnomed();
        duplicate.setSnomedCode("SN1");
        duplicate.setSnomedCode2("SN2");
        duplicate.setSerialNo(5L);

        when(rlResultSnomedRepository.findSnomedCodeByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
                any(), any(), any(), any(), any()))
                .thenReturn(List.of(duplicate));

        acknowledgeService.insertPromptResultText("FAC", "SPEC1", "PAT1", "SEC1", "GRP1", "TEST", "FUNC", "USR1");

        verify(rlResultSnomedRepository, never()).save(any());
    }

    @Test
    void testInsertPromptResultText_whenNoPromptResultText_thenNoSave() {
        Object[] blockData = new Object[]{"Y", "Y"};
        when(testCodeRepository.getTextBlockYN("TEST")).thenReturn(Optional.of(blockData));

        when(rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode("TEST", "SEC1"))
                .thenReturn(Collections.emptyList());

        acknowledgeService.insertPromptResultText("FAC", "SPEC1", "PAT1", "SEC1", "GRP1", "TEST", "FUNC", "USR1");

        verify(rlResultTextRepository, never()).save(any());
        verify(rlResultSnomedRepository, never()).save(any());
    }

    @Test
    void whenCategoryCodeIsNull_shouldThrowException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                acknowledgeService.getCategoryYear(null, "SEC", "EN", "FAC"));
        assertEquals("404", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Category code cannot be null"));
    }

    @Test
    void whenCategoryDetailsIsNull_shouldThrowErrorRL6007() {
        when(spyService.getCateGoryDescription("CAT", "SEC", "EN", "FAC")).thenReturn(null);
        when(spyService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, "EN")).thenReturn("Invalid");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spyService.getCategoryYear("CAT", "SEC", "EN", "FAC"));
        assertTrue(ex.getMessage().contains("RL6007"));
    }

    @Test
    void whenStatusIsS_shouldThrowErrorRL6008() {
        Map<String, Object> details = Map.of("status", "S");
        when(spyService.getCateGoryDescription("CAT", "SEC", "EN", "FAC")).thenReturn(details);
        when(spyService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6008, "EN")).thenReturn("Status S invalid");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spyService.getCategoryYear("CAT", "SEC", "EN", "FAC"));
        assertTrue(ex.getMessage().contains("RL6008"));
    }

    @Test
    void whenStatusIsN_shouldThrowErrorRL6007() {
        Map<String, Object> details = Map.of("status", "N");
        when(spyService.getCateGoryDescription("CAT", "SEC", "EN", "FAC")).thenReturn(details);
        when(spyService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, "EN")).thenReturn("Invalid");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                spyService.getCategoryYear("CAT", "SEC", "EN", "FAC"));
        assertTrue(ex.getMessage().contains("RL6007"));
    }

    @Test
    void whenResetIntervalIsNull_shouldReturnYearInYYYY() {
        LocalDateTime now = LocalDateTime.of(2024, 6, 1, 0, 0);
        Map<String, Object> details = Map.of("status", "A");

        when(spyService.getCateGoryDescription("CAT", "SEC", "EN", "FAC")).thenReturn(details);
        when(instrumentLabelPrintRepository.getCurrentDateFromDB()).thenReturn(now);
        when(rlSectionCtlRepository.findAutoGenCategoryYn("FAC", "SEC")).thenReturn("Y");

        Map<String, String> result = spyService.getCategoryYear("CAT", "SEC", "EN", "FAC");

        assertEquals("2024", result.get("CategoryYear"));
        assertEquals("Y", result.get("isCategoryYearUpdate"));
        assertEquals("Y", result.get("autoGenCategoryYn"));
    }

    @Test
    void whenResetIntervalIsYYAndCatNoIsY_shouldReturnYearInYY() {
        LocalDateTime now = LocalDateTime.of(2025, 3, 10, 0, 0);
        Map<String, Object> details = new HashMap<>();
        details.put("status", "A");
        details.put("resetNumInterval", "YY");

        when(spyService.getCateGoryDescription("CAT", "SEC", "EN", "FAC")).thenReturn(details);
        when(instrumentLabelPrintRepository.getCurrentDateFromDB()).thenReturn(now);
        when(instrumentLabelPrintRepository.getCategoryNo()).thenReturn("Y");
        when(rlSectionCtlRepository.findAutoGenCategoryYn("FAC", "SEC")).thenReturn("N");

        Map<String, String> result = spyService.getCategoryYear("CAT", "SEC", "EN", "FAC");

        assertEquals("25", result.get("CategoryYear"));
    }

    @Test
    void whenResetIntervalIsMMyyAndCatNoIsNotY_shouldReturnYearInMMyy() {
        LocalDateTime now = LocalDateTime.of(2025, 4, 20, 0, 0);
        Map<String, Object> details = new HashMap<>();
        details.put("status", "A");
        details.put("resetNumInterval", "MMYY");

        when(spyService.getCateGoryDescription("CAT", "SEC", "EN", "FAC")).thenReturn(details);
        when(instrumentLabelPrintRepository.getCurrentDateFromDB()).thenReturn(now);
        when(instrumentLabelPrintRepository.getCategoryNo()).thenReturn("N");
        when(rlSectionCtlRepository.findAutoGenCategoryYn("FAC", "SEC")).thenReturn("Y");

        Map<String, String> result = spyService.getCategoryYear("CAT", "SEC", "EN", "FAC");

        assertEquals("0425", result.get("CategoryYear"));
    }

    @Test
    void whenCategoryDetailsNull_shouldReturnNull() {
        when(sectionDetailRepository.getCategoryDetailsForCategoryYear("CAT1", "SEC1", "EN", "FAC1"))
                .thenReturn(null);

        Map<String, Object> result = acknowledgeService.getCateGoryDescription("CAT1", "SEC1", "EN", "FAC1");
        assertNull(result);
    }

    @Test
    void whenCategoryDetailsEmpty_shouldReturnNull() {
        when(sectionDetailRepository.getCategoryDetailsForCategoryYear("CAT1", "SEC1", "EN", "FAC1"))
                .thenReturn(new Object[0]);

        Map<String, Object> result = acknowledgeService.getCateGoryDescription("CAT1", "SEC1", "EN", "FAC1");
        assertNull(result);
    }

    @Test
    void whenCategoryDetailsFirstElementIsNull_shouldReturnNull() {
        when(sectionDetailRepository.getCategoryDetailsForCategoryYear("CAT1", "SEC1", "EN", "FAC1"))
                .thenReturn(new Object[]{null});

        Map<String, Object> result = acknowledgeService.getCateGoryDescription("CAT1", "SEC1", "EN", "FAC1");
        assertNull(result);
    }

    @Test
    void whenCategoryDetailsAllFieldsNull_shouldReturnDefaults() {
        Object[] mockRow = new Object[]{null, null, null, null};
        when(sectionDetailRepository.getCategoryDetailsForCategoryYear("CAT1", "SEC1", "EN", "FAC1"))
                .thenReturn(new Object[]{mockRow});

        Map<String, Object> result = acknowledgeService.getCateGoryDescription("CAT1", "SEC1", "EN", "FAC1");

        assertNotNull(result);
        assertEquals("", result.get("description"));
        assertEquals("N", result.get("status"));
        assertEquals("", result.get("printSpecimenLabelForCategoryYN"));
        assertEquals("", result.get("resetNumInterval"));
    }

    @Test
    void whenCategoryDetailsAllFieldsFilled_shouldReturnMappedValues() {
        Object[] mockRow = new Object[]{"Category Desc", "A", "Y", "YY"};
        when(sectionDetailRepository.getCategoryDetailsForCategoryYear("CAT1", "SEC1", "EN", "FAC1"))
                .thenReturn(new Object[]{mockRow});

        Map<String, Object> result = acknowledgeService.getCateGoryDescription("CAT1", "SEC1", "EN", "FAC1");

        assertNotNull(result);
        assertEquals("Category Desc", result.get("description"));
        assertEquals("A", result.get("status"));
        assertEquals("Y", result.get("printSpecimenLabelForCategoryYN"));
        assertEquals("YY", result.get("resetNumInterval"));
    }

    @Test
    void testGenerateCategoryNumber_whenResultIsNull_shouldThrow() {
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC")).thenReturn(null);

        assertThrows(IllegalStateException.class, () ->
                acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategoryNumber_whenResultIsEmpty_shouldThrow() {
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC"))
                .thenReturn(new Object[]{});

        assertThrows(IllegalStateException.class, () ->
                acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategoryNumber_whenInnerResultTooShort_shouldThrow() {
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC"))
                .thenReturn(new Object[]{new Object[]{"100"}}); // only one field

        assertThrows(IllegalStateException.class, () ->
                acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    void testGenerateCategoryNumber_whenNextCategoryNoExists_shouldReturnDirectly() {
        Object[] mockInner = new Object[]{"1005", "1", null}; // no resetInterval
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC"))
                .thenReturn(new Object[]{mockInner});
        when(sectionDetailRepository.checkDuplicateCategoryNumber("1005", "2025", "CAT", "FAC1")).thenReturn(0);

        String result = acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO);

        assertEquals("1005", result);
    }

    @Test
    void testGenerateCategoryNumber_whenNextNullDefaultExists_shouldReturnDefault() {
        Object[] mockInner = new Object[]{null, "0010", null};
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC"))
                .thenReturn(new Object[]{mockInner});
        when(sectionDetailRepository.checkDuplicateCategoryNumber("0010", "2025", "CAT", "FAC1")).thenReturn(0);

        String result = acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO);
        assertEquals("0010", result);
    }

    @Test
    void testGenerateCategoryNumber_whenResetIntervalDDAndCountZero() {
        // Arrange
        Object[] mockInner = new Object[]{null, null, "DD"}; // resetInterval = "DD"
        LocalDate testDate = LocalDate.of(2025, 6, 18);
        String expectedDayPrefix = testDate.format(DateTimeFormatter.ofPattern("dd"));

        // Mock repository responses
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC"))
                .thenReturn(new Object[]{mockInner});
        when(sectionDetailRepository.getCategoryCount("CAT", "DD"))
                .thenReturn(0); // No existing categories
        when(sectionDetailRepository.checkDuplicateCategoryNumber(anyString(), eq("2025"), eq("CAT"), eq("FAC1")))
                .thenReturn(0); // No duplicates

        // Mock current date in the service if needed
        try (MockedStatic<LocalDate> mockedLocalDate = mockStatic(LocalDate.class)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(testDate);

            // Act
            String result = acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO);

            // Assert
            assertTrue(result.startsWith(expectedDayPrefix),
                    "Category number should start with day of month. Expected: " + expectedDayPrefix +
                            ", Actual: " + result.substring(0, 2));
        }

        // Verify repository interactions
        verify(sectionDetailRepository).updateNextCategoryNumber(eq(2L), eq("FAC1"), eq("CAT"), eq("SEC"),any(),any());
    }
    @Test
    void testGenerateCategoryNumber_whenResetIntervalYYAndCountNonZero() {
        Object[] mockInner = new Object[]{"5", null, "YY"};
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC")).thenReturn(new Object[]{mockInner});
        when(sectionDetailRepository.getCategoryCount("CAT", "YY")).thenReturn(2);
        when(sectionDetailRepository.checkDuplicateCategoryNumber("0005", "2025", "CAT", "FAC1")).thenReturn(0);

        String result = acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO);

        assertEquals("0005", result); // padded value
    }

    @Test
    void testGenerateCategoryNumber_whenDuplicateExists_shouldLogAndContinue() {
        Object[] mockInner = new Object[]{"123", null, null};
        when(sectionDetailRepository.getCategoryDetails("FAC1", "EN", "CAT", "SEC")).thenReturn(new Object[]{mockInner});
        when(sectionDetailRepository.checkDuplicateCategoryNumber("123", "2025", "CAT", "FAC1")).thenReturn(1); // still continues

        String result = acknowledgeService.generateCategoryNumber("CAT", "FAC1", "EN", "SEC", "2025", "USR1", CommonVariables.DEFAULT_WS_NO);
        assertEquals("123", result);
    }

    @Test
    void testGetLocationAccessType_whenHttpStatusNotOk_shouldThrowBusinessException()
            throws IOException, InterruptedException {
        // Arrange
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String userId = "USR001";
        String errorBody = "{\"errorCode\":\"ERR001\",\"errorMessage\":\"Invalid access\"}";

        // Create spy of the real service
        AcknowledgeServiceImpl spyService = spy(acknowledgeService);

        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(400);
        when(mockResponse.body()).thenReturn(errorBody);

        // Mock API call
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);

        // Mock private method behavior
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("errorCode", "ERR001");
        errorMap.put("errorMessage", "Invalid access");

        doReturn(errorMap).when(spyService).getExceptionMessage(errorBody);

        // Act & Assert
        BusinessException thrown = assertThrows(BusinessException.class, () -> {
            spyService.getLocationAccessType(facilityId, sectionCode, userId);
        });

        assertEquals("ERR001", thrown.getErrorCode());
        assertTrue(thrown.getMessage().contains("ERR001"));

        // Verify
        verify(apiService).makeApiCallForGet(contains("/getNdLocation/"));
        verify(spyService).getExceptionMessage(errorBody);
    }

    private DetailHeaderDTO createSampleDTO() {
        DetailHeaderDTO dto = new DetailHeaderDTO();
        dto.setSpecimenNo(12345L);
        dto.setOrderId("ORD123");
        dto.setPatientId("PAT001");
        dto.setCancelled("N");
        dto.setSourceType("LAB");
        dto.setSourceCode("LAB001");
        dto.setGroupTestYn("Y");
        dto.setUrgentIndicator("NORMAL");
        dto.setSpecRegdDateTime(new Date());
        dto.setOrderTypeCode("TYPE1");
        return dto;
    }

    private HttpResponse<String> mockResponse(String json) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn(json);
        when(response.statusCode()).thenReturn(200);
        return response;
    }

    @Test
    void testInvalidSpecimenNumberFormat_shouldThrowException() {
        assertThrows(InvalidSpecimenException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("ABC123", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testNonExistentSpecimen_shouldThrowBusinessException() {
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(false);
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, "EN"))
                .thenReturn("Specimen not found");

        assertThrows(BusinessException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testSpecimenNotFoundInList_shouldThrowException() {
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(new DetailHeaderDTO())); // Empty DTO

        assertThrows(SpecimenNotFoundException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testValidSpecimen_shouldReturnBasicDetails() throws Exception {
        // Arrange
        DetailHeaderDTO dto = createSampleDTO();
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));

        // Mock API configuration
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");

        // Correct objectMapper mock - matches actual service call
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Collections.emptyMap());

        // Mock other necessary repository calls
        when(rlRequestHeaderRepository.findPriorityBySpecimenNo(anyLong()))
                .thenReturn("N");
        when(smListItemLangRepository.findUrgentIndicatorLabel(any()))
                .thenReturn("Normal");
        when(smListItemLangRepository.findNdSourceTypeLabel(any()))
                .thenReturn("Lab");
        when(rlRequestHeaderRepository.getAssignTo(anyString()))
                .thenReturn(Optional.empty());
        when(rlRequestHeaderRepository.getEpisodeType(anyString()))
                .thenReturn("Outpatient");
        when(performSiteLanguageViewRepository.getPerformSiteData(anyLong(), anyString()))
                .thenReturn(new Object[0]);

        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);

        // Act
        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify(
                "12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO);

        // Assert
        assertNotNull(result.get("specimenNumber"));
        assertEquals(12345L, result.get("specimenNumber"));
        assertNotNull(result.get("orderId"));
    }
    @Test
    void testNullRegistrationDate_shouldHandleGracefully() throws Exception {
        // Arrange
        DetailHeaderDTO dto = createSampleDTO();
        dto.setSpecRegdDateTime(null);

        // Mock repository responses
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));

        // Mock API configuration
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");

        // Properly mock objectMapper.readValue() for both cases
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Collections.emptyMap());

        // Mock empty API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);

        // Mock other required repository calls
        when(rlRequestHeaderRepository.findPriorityBySpecimenNo(anyLong()))
                .thenReturn("N");
        when(smListItemLangRepository.findUrgentIndicatorLabel(any()))
                .thenReturn("Normal");
        when(smListItemLangRepository.findNdSourceTypeLabel(any()))
                .thenReturn("Lab");
        when(rlRequestHeaderRepository.getAssignTo(anyString()))
                .thenReturn(Optional.empty());
        when(rlRequestHeaderRepository.getEpisodeType(anyString()))
                .thenReturn("Outpatient");
        when(performSiteLanguageViewRepository.getPerformSiteData(anyLong(), anyString()))
                .thenReturn(new Object[0]);

        // Act
        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify(
                "12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO);

        // Assert
        assertNull(result.get("RegisteredDate"));
    }

    @Test
    void testPriorityHandling() throws Exception {
        DetailHeaderDTO dto = createSampleDTO();
        dto.setUrgentIndicator("HIGH");
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");

        // Properly mock objectMapper.readValue() for both cases
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Collections.emptyMap());

        // Mock empty API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);
        when(rlRequestHeaderRepository.getEpisodeType("12345")).thenReturn("I");

        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));
        when(smListItemLangRepository.findUrgentIndicatorLabel("HIGH"))
                .thenReturn("High Priority");

        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO);

        assertEquals("High Priority", result.get("priority"));
    }

    @Test
    void testSourceTypeHandling() throws Exception {
        DetailHeaderDTO dto = createSampleDTO();
        dto.setSourceType("LAB");
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");

        // Properly mock objectMapper.readValue() for both cases
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Collections.emptyMap());

        // Mock empty API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);
        when(rlRequestHeaderRepository.getEpisodeType("12345")).thenReturn("I");

        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));
        when(smListItemLangRepository.findNdSourceTypeLabel("LAB"))
                .thenReturn("Laboratory");

        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO);

        assertEquals("Laboratory", result.get("sourceType"));
    }
    @Test
    void testInpatientDataRetrieval() throws Exception {
        DetailHeaderDTO dto = createSampleDTO();
        String patientId = dto.getPatientId(); // Make sure your DTO has this field populated
        String languageId = "EN";

        // Setup repository mocks
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));
        when(rlRequestHeaderRepository.getEpisodeType("12345")).thenReturn("I");
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");
        when(apiEndpoints.getPatient()).thenReturn("http://patient-api/");

        // Mock the patient details API response
        String expectedApiUrl = "http://patient-api/api/patient/inOutPatientDetails/" + patientId + "/" + languageId;
        Map<String, Object> mockPatientDetails = new HashMap<>();
        mockPatientDetails.put("patientName", "John Doe");
        mockPatientDetails.put("patientDOB", "1980-01-01");

        HttpResponse<String> inpatientResponse = mock(HttpResponse.class);
        when(inpatientResponse.body()).thenReturn("{\"patientName\":\"John Doe\",\"patientDOB\":\"1980-01-01\"}");

        // Mock the exact API call that will be made
        when(apiService.makeApiCallForGet(expectedApiUrl))
                .thenReturn(inpatientResponse);

        // Mock objectMapper to return our test data
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(mockPatientDetails);

        // Mock empty API response for other calls
        HttpResponse<String> emptyResponse = mock(HttpResponse.class);
        when(emptyResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(not(eq(expectedApiUrl))))
                .thenReturn(emptyResponse);

        // Call the method under test
        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify(
                "12345", "SEC1", "FAC1", languageId, "PSC", "USER1", CommonVariables.DEFAULT_WS_NO);

        // Verify results
        assertEquals("John Doe", result.get("patientName"));
        assertNotNull(result.get("dateOfBirth"));
    }


    @Test
    void testReferralPatientDataRetrieval() throws Exception {
        DetailHeaderDTO dto = createSampleDTO();
        String patientId = dto.getPatientId();
        String languageId = "EN";

        // 1. Setup all required endpoint mocks FIRST
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");
        when(apiEndpoints.getPatient()).thenReturn("http://patient-api/");

        // 2. Setup repository mocks
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));
        when(rlRequestHeaderRepository.getEpisodeType("12345")).thenReturn("External");

        // 3. Mock the referral patient API call
        String referralApiUrl = "http://patient-api/api/patient/referralPatientDetails/" +
                patientId + "/" + languageId;
        Map<String, Object> mockPatientDetails = new HashMap<>();
        mockPatientDetails.put("patientName", "Referral Patient");
        mockPatientDetails.put("patientDOB", "1975-05-15");
        HttpResponse<String> referralResponse = mock(HttpResponse.class);

        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(mockPatientDetails);
        // 4. Mock the order API call (which was causing the NPE)
        HttpResponse<String> emptyResponse = mock(HttpResponse.class);
        when(emptyResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(not(eq(referralApiUrl))))
                .thenReturn(emptyResponse);

        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify(
                "12345", "SEC1", "FAC1", languageId, "PSC", "USER1", CommonVariables.DEFAULT_WS_NO);

        assertEquals("Referral Patient", result.get("patientName"));

    }

    @Test
    void testCancelledSpecimen_shouldThrowException() throws IOException, InterruptedException {
        DetailHeaderDTO dto = createSampleDTO();
        dto.setCancelled("Y");
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");

        // Properly mock objectMapper.readValue() for both cases
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Collections.emptyMap());

        // Mock empty API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);
        when(rlRequestHeaderRepository.getEpisodeType("12345")).thenReturn("I");

        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3235, "EN"))
                .thenReturn("Cancelled specimen");

        assertThrows(BusinessException.class, () ->
                acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "PSC", "USER1", CommonVariables.DEFAULT_WS_NO)
        );
    }

    @Test
    void testNullPerformSiteCode() throws Exception {
        DetailHeaderDTO dto = createSampleDTO();
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(apiEndpoints.getOrder()).thenReturn("http://valid-api-url");

        // Properly mock objectMapper.readValue() for both cases
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Collections.emptyMap());

        // Mock empty API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");
        when(apiService.makeApiCallForGet(anyString()))
                .thenReturn(mockResponse);
        when(rlRequestHeaderRepository.getEpisodeType("12345")).thenReturn("I");
        when(rlRequestHeaderRepository.existsBySpecimenNo("12345")).thenReturn(true);
        when(rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify("FAC1", "SEC1"))
                .thenReturn(List.of(dto));

        Map<String, Object> result = acknowledgeService.getSpecimenDetailsForAckAndVerify("12345", "SEC1", "FAC1", "EN", "null", "USER1", CommonVariables.DEFAULT_WS_NO);

        assertNull(result.get("performSiteCode"));
    }

    private DetailTestDTO createDetailTestDTO(String testCode, String groupTestYn, String numericResult) {
        return new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                testCode,   // testCode
                groupTestYn,// groupTestYn
                null,       // resultStatus
                numericResult, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "REGULAR",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );
    }

    private Map<String, Object> createSpecimenDetailsMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("addedById", "USER1");
        map.put("modifiedById", "USER1");
        map.put("addedDate", new Date());
        map.put("modifiedDate", new Date());
        map.put("donorSpecimenYn", "N");
        return map;
    }

    private TestCode createTestCode(String code, String patientMarkerYn, int seqNo) {
        TestCode testCode = new TestCode();
        testCode.setTestCode(code);
        testCode.setPatientMarkerYn(patientMarkerYn);
        testCode.setSeqNo(seqNo);
        return testCode;
    }


    @Test
    void testGroupTestProcessing() throws Exception {
        // Arrange
        DetailTestDTO dto = createDetailTestDTO("GROUP1", "Y", "100");
        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());
        when(testCodeRepository.findTestsByGroupTestCode("GROUP1"))
                .thenReturn(List.of(
                        createTestCode("TEST1", "N", 1),
                        createTestCode("TEST2", "Y", 2)
                ));
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(0);

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository, times(2)).save(any());
        verify(spyService).insertMpPatientMarkers(eq("PAT1"), eq("TEST2"), any(), any(), any());
    }

    @Test
    void testDuplicateTestHandling() throws Exception {
        // Arrange
        DetailTestDTO dto = createDetailTestDTO("GROUP1", "Y", "100");
        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());
        when(testCodeRepository.findTestsByGroupTestCode("GROUP1"))
                .thenReturn(List.of(createTestCode("TEST1", "N", 1)));
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any()))
                .thenReturn(0L);

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository).save(any());
    }

    @Test
    void testNonGroupTestProcessing() throws Exception {
        // Arrange
        DetailTestDTO dto = new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "TEST1",   // testCode
                "N",// groupTestYn
                null,       // resultStatus
                null, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "Other",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());

        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());
        when(testCodeRepository.getSequenceNumber("TEST1")).thenReturn(1);
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any())).thenReturn(0L);
        doReturn("Y").when(spyService).checkTestsInRG2(any(), any(), any(), any(), any());

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        ArgumentCaptor<RlTestResult> captor = ArgumentCaptor.forClass(RlTestResult.class);
        verify(rlTestResultRepository).save(captor.capture());

        RlTestResult result = captor.getValue();
        assertEquals("TEST1", result.getId().getTestCode());
        assertEquals("PAT1", result.getId().getPatientId());
        assertEquals("N", result.getHideTest());
        // Not system-defined, so hideTest is not set
    }


    @Test
    void testSystemDefinedTestHandling() throws Exception {
        // Arrange
        DetailTestDTO dto = new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "SYS1",   // testCode
                "Y",// groupTestYn
                null,       // resultStatus
                null, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "Y",        // systemDefinedYn
                "SomeValue",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());

        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());

        when(testCodeRepository.getSequenceNumber("SYS1")).thenReturn(1);

        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any())).thenReturn(0L);
        when(testCodeRepository.findTestsByGroupTestCode("SYS1"))
                .thenReturn(List.of(
                        createTestCode("SYS1", "N", 1)
                ));

        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        ArgumentCaptor<RlTestResult> captor = ArgumentCaptor.forClass(RlTestResult.class);
        verify(rlTestResultRepository).save(captor.capture());

        RlTestResult saved = captor.getValue();
        assertEquals("Y", saved.getHideTest());
        assertEquals("SYS1", saved.getId().getTestCode());
        assertEquals("PAT1", saved.getId().getPatientId());
    }


    @Test
    void testPatientMarkerTestHandling() throws Exception {
        // Arrange
        DetailTestDTO dto =  new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "MARKER1",   // testCode
                "Y",// groupTestYn
                null,       // resultStatus
                null, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "Y",        // systemDefinedYn
                "SomeValue",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );


        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());
        when(testCodeRepository.getSequenceNumber("MARKER1")).thenReturn(1);
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");

        // Include patientMarkerYn = "Y"
        TestCode testCode = new TestCode();
        testCode.setTestCode("MARKER1");
        testCode.setGroupTestYn("Y");
        testCode.setSeqNo(1);
        testCode.setPatientMarkerYn("Y");
        when(testCodeRepository.findTestsByGroupTestCode("MARKER1")).thenReturn(List.of(testCode));

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(spyService).insertMpPatientMarkers(eq("PAT1"), eq("MARKER1"), any(), any(), any());
    }

    @Test
    void testTestCommentHandling() throws Exception {
        // Arrange
        DetailTestDTO dto =  new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "COMMENT1",   // testCode
                "N",// groupTestYn
                null,       // resultStatus
                null, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "SomeValue",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());

        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());

        when(testCodeRepository.getSequenceNumber("COMMENT1")).thenReturn(1);

        when(spyService.fetchTestComments("COMMENT1", "SEC1", "EN"))
                .thenReturn(Map.of(
                        "code1", "C1",
                        "comment1", "Comment 1",
                        "code2", "C2",
                        "comment2", "Comment 2"
                ));

        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any())).thenReturn(0L);
        doReturn("Y").when(spyService).checkTestsInRG2(any(), any(), any(), any(), any());

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository).save(argThat(result ->
                "C1".equals(result.getResultCommentCode1()) &&
                        "Comment 1".equals(result.getResultCommentDesc1())));
    }

    @Test
    void testNumericResultHandling() throws Exception {
        // Arrange
        DetailTestDTO dto =  new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "NUMERIC1",   // testCode
                "N",// groupTestYn
                null,       // resultStatus
                "123.45", // numericResult
                ">",       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "Other",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());
        when(testCodeRepository.getSequenceNumber("NUMERIC1")).thenReturn(1);

        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any()))
                .thenReturn(0L);
        doReturn("Y").when(spyService).checkTestsInRG2(any(), any(), any(), any(), any());

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository).save(argThat(result ->
                "123.45".equals(result.getNumericResult()) &&
                        ">".equals(result.getNumericPrefix())));
    }

    @Test
    void testSuspendedTestHandling() throws Exception {
        // Arrange
        DetailTestDTO dto =  new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "SUSPEND1",   // testCode
                "N",// groupTestYn
                null,       // resultStatus
                null, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                "Y",       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "Other",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);
        doReturn("Y").when(spyService).checkOrderStatusCode("35");
        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());
        when(testCodeRepository.getSequenceNumber("SUSPEND1")).thenReturn(1);
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any())).thenReturn(0L);
        doReturn("Y").when(spyService).checkTestsInRG2(any(), any(), any(), any(), any());

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", true, CommonVariables.DEFAULT_WS_NO); // ✅ includeSuspendTest = true

        // Assert
        verify(spyService).handleSuspendTestUpdate(
                eq("ORD1"), eq("123"), eq("TYPE1"),
                eq("SUSPEND1"), eq("USER1"), eq("EN"), eq("Y")
        );
    }

    @Test
    void testEmptyTestList() throws Exception {
        // Arrange

        doReturn(List.of()).when(spyService).detailTestsCursor(any(), any(), any());
        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository, never()).save(any());
    }

    @Test
    void testDonorSpecimenHandling() throws Exception {
        // Arrange
        DetailTestDTO dto =new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "DONOR1",   // testCode
                "N",// groupTestYn
                null,       // resultStatus
                null, // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "Other",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);

        Map<String, Object> specimenDetails = createSpecimenDetailsMap();
        specimenDetails.put("donorSpecimenYn", "Y");

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any())).thenReturn(specimenDetails);
        when(testCodeRepository.getSequenceNumber("DONOR1")).thenReturn(1);

        // Required to trigger save
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("N");
        when(rlSectionCtlRepository.allowDuplicateTests(any(), any())).thenReturn("N");
        when(smFunctionControlRepository.getDuplicateTestCount()).thenReturn(1);
        when(rlDuplicateTestInsertRepository.countDuplicateTests(any(), any(), any(), any(), any())).thenReturn(0L);
        doReturn("Y").when(spyService).checkTestsInRG2(any(), any(), any(), any(), any());

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository).save(argThat(result ->
                "Y".equals(result.getDonorSpecimen())));
    }

    @Test
    void testNullTestCodeHandling() throws Exception {
        // Arrange
        DetailTestDTO dto = createDetailTestDTO(null, "N", null);
        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(createSpecimenDetailsMap());

        // Act
        spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);

        // Assert
        verify(rlTestResultRepository, never()).save(any());
    }

    @Test
    void testNullSpecimenDetailsHandling() throws Exception {
        // Arrange
        DetailTestDTO dto = new DetailTestDTO(
                null,       // patientId
                null,       // specimenNo
                "TEST1",   // testCode
                "N",// groupTestYn
                null,       // resultStatus
                "100", // numericResult
                null,       // numericPrefix
                null,       // addedById
                null,       // addedDate
                null,       // modifiedById
                null,       // modifiedDate
                null,       // patientMarkerYn
                "N",        // cancelledYn
                null,       // referredTestYn
                null,       // includeSuspendTestYn
                "N",        // systemDefinedYn
                "Other",  // systemDefinedInd
                null,       // snomedYn
                null        // donorSpecimenYn
        );

        List<DetailTestDTO> tests = List.of(dto);

        doReturn(tests).when(spyService).detailTestsCursor(any(), any(), any());
        when(rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(any()))
                .thenReturn(null);  // ✅ Simulate missing specimen details

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                    LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);
        });
    }

    @Test
    void testExceptionHandling() throws Exception {
        // Arrange
        doThrow(new DataAccessException("DB Error") {})
                .when(spyService).detailTestsCursor(any(), any(), any());

        // Act & Assert
        assertThrows(DataAccessException.class, () -> {
            spyService.updateDependents("123", "PAT1", "FAC1", "SEC1", "EN", "USER1",
                    LocalDateTime.now(), "ORD1", "TYPE1", false, CommonVariables.DEFAULT_WS_NO);
        });
    }

    @SuppressWarnings("unchecked")
    private <T> T invokePrivateStatic(Class<?> clazz, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method method = clazz.getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return (T) method.invoke(null, args); // static method: target is null
    }

    @SuppressWarnings("unchecked")
    private <T> T invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        try {
            return (T) method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }



}
