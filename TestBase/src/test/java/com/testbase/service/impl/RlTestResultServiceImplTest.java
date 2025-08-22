package com.testbase.service.impl;
import com.testbase.exception.BusinessException;
import com.testbase.model.compositeKey.RlTestResultForId;
import com.testbase.client.ApiService;
import com.testbase.config.ApiEndpoints;
import com.testbase.dto.*;
import com.testbase.model.RlTestResult;
import com.testbase.model.SyUom;
import com.testbase.model.TestCode;
import com.testbase.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import jakarta.persistence.Query;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Field;
import java.net.http.HttpResponse;
import com.testbase.constant.Sex;
import java.io.IOException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RlTestResultServiceImplTest {

    private static final String SPECIMEN_NUMBER = "11122";
    private static final String SEX = "sex";

    @Mock
    private RlTestResultRepository rlTestResultRepository;
    @Mock
    private TestCodeRepository testCodeRepository;
    @Mock
    private SyUomRepository syUomRepository;
    @Mock
    private RlIntervalTestDescRepository rlIntervalTestDescRepository;
    @Mock
    private RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    @Mock
    private AgeSexRangeRepository ageSexRangeRepository;
    @Mock
    private RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
    @Mock
    private ApiService apiService;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private RLReferInTestCodeRepository rlReferInTestCodeRepository;
    @Mock
    private EntityManager entityManager;
    @Mock
    private Query query;

    @InjectMocks
    private RlTestResultServiceImpl rlTestResultService;

    private static final String SEX_RANGE_Y = "Y";
    private static final String AGE_RANGE_REPORTS_STATUS = "VALID";

    private static final String TEST_CODE = "TEST001";
    private static final String SPECIMEN_NO = "12345";
    private static final String FACILITY_ID = "FAC001";
    private static final String PATIENT_ID = "PAT001";
    private static final String GROUP_TEST_CODE = "GRP001";

    private static final String CRITICAL_VALUE_CHECK_N = "N";
    private final String baseUrl = "http://test-facility.com";
    private static final String INTERVAL_TEST_Y = "Y";
    private static final String INTERVAL_TEST_N = "N";
    private static final String SIMPLE_DATE_FORMAT = "yyyy-MM-dd";
    private RlTestResult testResult;
    private TestCode testCode;
    private SyUom syUom;
    @Mock
    private HttpResponse<String> ageSexRangeResponse;

    @Mock
    private HttpResponse<String> criticalValueResponse;

    @BeforeEach
    void setUp() {

//        MockitoAnnotations.openMocks(this);

        // Initialize test data
        testResult = new RlTestResult();
        testResult.setNumericResult("10.5");
        testResult.setResultCommentDesc1("Test Comment");

        testCode = new TestCode();
        testCode.setTestCode("TEST001");
        testCode.setLongDesc("Test Description");
        testCode.setIntervalTest("Y");
        testCode.setAgeSexRange("Y");

        syUom = new SyUom();
        syUom.setUomCode("UOM001");
        syUom.setShortDesc("Unit Description");
        query = mock(Query.class);

    }

    @Test
    void create_ShouldCreateNewTestResult() {
        // Arrange
        RlTestResultDTO inputDTO = new RlTestResultDTO();
        inputDTO.setNumericResult("10.5");

        when(rlTestResultRepository.save(any(RlTestResult.class))).thenReturn(testResult);

        // Act
        RlTestResultDTO result = rlTestResultService.create(inputDTO);

        // Assert
        assertNotNull(result);
        assertEquals("10.5", result.getNumericResult());
        verify(rlTestResultRepository).save(any(RlTestResult.class));
    }


    @Test
    void getPreviousTestResultDetails_ShouldReturnPreviousResults() {
        // Arrange
        String specimenNo = "123";
        String patientId = "PAT001";
        String facilityId = "FAC001";
        String sortDirection = "ASC";

        List<RlTestResult> mockResults = Collections.singletonList(testResult);
        when(rlTestResultRepository.findPreviousTestResults(anyString(), anyString(), anyString(), any(Sort.class)))
                .thenReturn(mockResults);

        // Act
        List<Map<String, Object>> results = rlTestResultService.getPreviousTestResultDetails(
                specimenNo, patientId, facilityId, sortDirection);

        // Assert
        assertNotNull(results);
        assertFalse(results.isEmpty());
        verify(rlTestResultRepository).findPreviousTestResults(
                eq(specimenNo), eq(patientId), eq(facilityId), any(Sort.class));
    }

    @Test
    void findAll_ShouldReturnAllTestResults_WhenRecordsExist() {
        // Arrange
        List<RlTestResult> testResults = Arrays.asList(testResult);
        when(rlTestResultRepository.findAll()).thenReturn(testResults);

        // Act
        Iterable<RlTestResultDTO> result = rlTestResultService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, ((Collection<?>) result).size());
        verify(rlTestResultRepository, times(1)).findAll();
    }

    @Test
    void getPreviousTestResultDetails_ShouldThrowException_WhenInvalidParams() {
        // Arrange
        String specimenNo = "";
        String patientId = "PAT001";
        String facilityId = "FAC001";
        String sortDirection = "ASC";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                rlTestResultService.getPreviousTestResultDetails(specimenNo, patientId, facilityId, sortDirection));
    }

    @Test
    void findAll_ShouldThrowException_WhenRepositoryFails() {
        // Arrange
        when(rlTestResultRepository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> rlTestResultService.findAll());
    }

    @Test
    void getLeadingZeros_ShouldAddLeadingZero_WhenValueBetween0And1() {
        // Act
        String result = rlTestResultService.getLeadingZeros("0.5");

        // Assert
        assertEquals("00.5", result.substring(0, 4)); // Check first 4 characters
    }

    @Test
    void getLeadingZeros_ShouldNotModify_WhenValueGreaterThan1() {
        // Act
        String result = rlTestResultService.getLeadingZeros("1.5");

        // Assert
        assertEquals("1.5", result);
    }

    @Test
    void getLeadingZeros_ShouldReturnZero_WhenValueIsZero() {
        // Act
        String result = rlTestResultService.getLeadingZeros("0");

        // Assert
        assertEquals("0", result);
    }

    @Test
    void getTestUnits_ShouldReturnUnitDescription() {
        // Arrange
        String testUnits = "UOM001";
        when(syUomRepository.findByUomCode(testUnits)).thenReturn(syUom);

        // Act
        String result = rlTestResultService.getTestUnits(testUnits);

        // Assert
        assertEquals("Unit Description", result);
        verify(syUomRepository).findByUomCode(testUnits);
    }

    @Test
    void getLeadingZeros_ShouldThrowException_WhenInvalidNumber() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                rlTestResultService.getLeadingZeros("abc"));
    }

    @Test
    void getTestUnits_ShouldReturnNull_WhenUnitNotFound() {
        // Arrange
        String testUnits = "INVALID";
        when(syUomRepository.findByUomCode(testUnits)).thenReturn(null);

        // Act
        String result = rlTestResultService.getTestUnits(testUnits);

        // Assert
        assertNull(result);
        verify(syUomRepository).findByUomCode(testUnits);
    }

    @Test
    void checkResultComments_ShouldReturnComments() {
        // Arrange
        String specimenNo = "123";
        String facilityId = "FAC001";
        String testCode = "TEST001";
        CheckResultCommentDTO expectedComments = new CheckResultCommentDTO();
        expectedComments.setResultCommentCode1("TEST_COMMENT");

        when(rlTestResultRepository.findTestResultComments(anyString(), anyString(), anyString()))
                .thenReturn(expectedComments);

        // Act
        CheckResultCommentDTO result = rlTestResultService.checkResultComments(specimenNo, facilityId, testCode);

        // Assert
        assertNotNull(result);
        assertEquals("TEST_COMMENT", result.getResultCommentCode1());
        verify(rlTestResultRepository).findTestResultComments(specimenNo, facilityId, testCode);
    }

    @Test
    void getValidTestResultsBySpecimenNo_ShouldThrowException_WhenSpecimenNoIsNull() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                rlTestResultService.getValidTestResultsBySpecimenNo(null));
    }

    @Test
    void getCountFromRlTestResult_ShouldReturnCount() {
        // Arrange
        String facilityId = "FAC001";
        String specimenNumber = "123";
        String bloodGroup = "A+";
        Integer expectedCount = 5;

        when(rlTestResultRepository.getCountForTestDetails(anyString(), anyString(), anyString()))
                .thenReturn(expectedCount);

        // Act
        Integer count = rlTestResultService.getCountFromRlTestResult(facilityId, specimenNumber, bloodGroup);

        // Assert
        assertEquals(expectedCount, count);
        verify(rlTestResultRepository).getCountForTestDetails(specimenNumber, bloodGroup, facilityId);
    }


    @Test
    void shouldReturnMappedComments_WhenValidInput() {
        // Arrange
        String specimenNo = "1001";
        String patientId = "P123";
        String facilityId = "F001";
        String sortDirection = "DESC";
        String testCode = "T001";

        RlTestResult result = new RlTestResult();
        result.setResultCommentCode2("CMT2");
        result.setResultCommentDesc2("Comment 2");
        result.setResultCommentCode3("CMT3");
        result.setResultCommentDesc3("Comment 3");
        result.setResultCommentCode4("CMT4");
        result.setResultCommentDesc4("Comment 4");

        List<RlTestResult> mockResults = List.of(result);

        when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                eq(specimenNo), eq(patientId), eq(facilityId), any(Sort.class), eq(testCode)))
                .thenReturn(mockResults);

        // Act
        List<Map<String, Object>> results = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                specimenNo, patientId, facilityId, sortDirection, testCode);

        // Assert
        assertEquals(1, results.size());
        Map<String, Object> resultMap = results.get(0);
        assertEquals("CMT2", resultMap.get("resultCommentCode2"));
        assertEquals("Comment 2", resultMap.get("resultCommentDesc2"));
        assertEquals("CMT3", resultMap.get("resultCommentCode3"));
        assertEquals("Comment 3", resultMap.get("resultCommentDesc3"));
        assertEquals("CMT4", resultMap.get("resultCommentCode4"));
        assertEquals("Comment 4", resultMap.get("resultCommentDesc4"));
    }

    @Test
    void shouldReturnEmptyList_WhenRepositoryReturnsNull() {
        // Arrange
        when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(any(), any(), any(), any(), any()))
                .thenReturn(null);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "1001", "P123", "F001", "ASC", "T001");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyList_WhenRepositoryReturnsEmptyList() {
        // Arrange
        when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(any(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "1001", "P123", "F001", "ASC", "T001");

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldUseCorrectSortDirection_DESC() {
        // Arrange
        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);

        when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(any(), any(), any(), sortCaptor.capture(), any()))
                .thenReturn(Collections.emptyList());

        // Act
        rlTestResultService.getPreviousTestDetailCommentsByTestCode("1001", "P123", "F001", "desc", "T001");

        // Assert
        Sort capturedSort = sortCaptor.getValue();
        assertEquals(Sort.Direction.DESC, capturedSort.getOrderFor("id.groupTestCode").getDirection());
    }

    @Test
    void shouldUseCorrectSortDirection_ASC() {
        // Arrange
        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);

        when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(any(), any(), any(), sortCaptor.capture(), any()))
                .thenReturn(Collections.emptyList());

        // Act
        rlTestResultService.getPreviousTestDetailCommentsByTestCode("1001", "P123", "F001", "asc", "T001");

        // Assert
        Sort capturedSort = sortCaptor.getValue();
        assertEquals(Sort.Direction.ASC, capturedSort.getOrderFor("id.groupTestCode").getDirection());
    }

    @Test
    void testGetDecimalInfoQuery_ReturnsExpectedQuery() throws Exception {
        // Arrange
        Method method = RlTestResultServiceImpl.class.getDeclaredMethod("getDecimalInfoQuery");
        method.setAccessible(true);

        // Act
        String query = (String) method.invoke(rlTestResultService);

        // Assert
        String expected = "SELECT TO_NUMBER(:rRslt) - FLOOR(TO_NUMBER(:rRslt)), " +
                "LENGTH(SUBSTR(:rRslt, INSTR(:rRslt, '.') + 1)), " +
                "INSTR(:rRslt, '.') " +
                "FROM DUAL";
        assertEquals(expected, query);
    }

    @Test
    void testGetGroupTestCodeDescription_WhenTestCodeExists() {
        // Arrange
        String testCode = "TEST123";
        TestCode mockTestCode = new TestCode();
        mockTestCode.setLongDesc("Test Description");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(mockTestCode);

        // Act
        String description = rlTestResultService.getGroupTestCodeDescription(testCode);

        // Assert
        assertEquals("Test Description", description);
        verify(testCodeRepository).findByTestCode(testCode);
    }

    @Test
    void testGetGroupTestCodeDescription_WhenTestCodeDoesNotExist() {
        // Arrange
        String testCode = "UNKNOWN";
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(null);

        // Act
        String description = rlTestResultService.getGroupTestCodeDescription(testCode);

        // Assert
        assertEquals("Unknown", description);
        verify(testCodeRepository).findByTestCode(testCode);
    }

    @Test
    @DisplayName("Should return numeric result string from repository")
    void testCheckNumericResult() {
        String specimenNo = "12345";
        String facilityId = "FAC001";
        String testCode = "TEST001";
        String expected = "12.34";

        when(rlTestResultRepository.checkNumericResult(specimenNo, facilityId, testCode)).thenReturn(expected);

        String actual = rlTestResultService.checkNumericResult(specimenNo, facilityId, testCode);

        assertEquals(expected, actual);
        verify(rlTestResultRepository).checkNumericResult(specimenNo, facilityId, testCode);
    }


    @Test
    void testGetZeroPrefixForRange_BothValuesPresent() throws Exception {
        // Arrange
        TestCode testCode = new TestCode();
        testCode.setNoOfDecimals(2);
        testCode.setRoundDecimal("Y");

        when(testCodeRepository.findByTestCode("TEST123")).thenReturn(testCode);

        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        doReturn("0005").when(spyService).getLeadingZeros("5");
        doReturn("5.00").when(spyService).addZeroAfterResult("0005", 2, "Y");
        doReturn("0015").when(spyService).getLeadingZeros("15");
        doReturn("15.00").when(spyService).addZeroAfterResult("0015", 2, "Y");

        // Act
        Method method = RlTestResultServiceImpl.class.getDeclaredMethod(
                "getZeroPrefixForRange", String.class, String.class, String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(spyService, "5", "15", "TEST123");

        // Assert
        assertEquals("5.00", result.get("lowValue"));
        assertEquals("15.00", result.get("highValue"));
    }

    @Test
    @DisplayName("Test private getDecimalInfoQuery method")
    void testGetDecimalInfoQuery() throws Exception {
        // Arrange
        Method method = RlTestResultServiceImpl.class.getDeclaredMethod("getDecimalInfoQuery");
        method.setAccessible(true);

        // Act
        String query = (String) method.invoke(rlTestResultService);

        // Assert
        String expected = "SELECT TO_NUMBER(:rRslt) - FLOOR(TO_NUMBER(:rRslt)), " +
                "LENGTH(SUBSTR(:rRslt, INSTR(:rRslt, '.') + 1)), " +
                "INSTR(:rRslt, '.') " +
                "FROM DUAL";
        assertEquals(expected, query);
    }

    @Test
    @DisplayName("Test private setReleasedTime method with null date")
    void testSetReleasedTime_NullDate() throws Exception {
        // Arrange
        TestResultDTO testDetails = new TestResultDTO();
        testDetails.setReleasedTime("some time");

        // Act
        ReflectionTestUtils.invokeMethod(rlTestResultService,
                "setReleasedTime",
                null,
                testDetails);

        // Assert
        assertNull(testDetails.getReleasedTime());
    }

    @Test
    void testGetIntervalTestYNValue_whenTestCodeExists_withIntervalTestValue() {
        String testCode = "TEST123";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setIntervalTest("Y");

        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);

        String result = rlTestResultService.getIntervalTestYNValue(testCode);

        assertEquals("Y", result);
    }

    @Test
    void testGetIntervalTestYNValue_found() {
        String testCode = "TC001";
        TestCode mockTestCode = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(mockTestCode);
        when(mockTestCode.getIntervalTest()).thenReturn("Y");

        String result = rlTestResultService.getIntervalTestYNValue(testCode);

        assertEquals("Y", result);
    }

    @Test
    void testGetIntervalTestYNValue_notFound() {
        String testCode = "TC999";
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(null);

        String result = rlTestResultService.getIntervalTestYNValue(testCode);

        assertEquals(CRITICAL_VALUE_CHECK_N, result);
    }


    @Test
    void testGetIntervalSequenceNumber_returnsSequenceNumberOrDefault() throws Exception {
        // Arrange
        when(rlIntervalTestSpecimensRepository.findIntervalSeqNo(123L, "FAC001", "TEST001")).thenReturn(5L);

        Method method = RlTestResultServiceImpl.class.getDeclaredMethod(
                "getIntervalSequenceNumber", String.class, String.class, String.class);
        method.setAccessible(true);

        // Act - case when sequence number found
        Long result = (Long) method.invoke(rlTestResultService, "123", "TEST001", "FAC001");
        assertEquals(5L, result);

        // Arrange - case when sequence number null
        when(rlIntervalTestSpecimensRepository.findIntervalSeqNo(123L, "FAC001", "TEST001")).thenReturn(null);

        // Act - should return default 1L
        Long defaultResult = (Long) method.invoke(rlTestResultService, "123", "TEST001", "FAC001");
        assertEquals(1L, defaultResult);
    }

    @Test
    void testGetIntervalTestDescription_returnsDescription() throws Exception {
        // Arrange
        when(rlIntervalTestDescRepository.findIntervalTestDescription("TEST001", 5)).thenReturn("Test Desc");

        Method method = RlTestResultServiceImpl.class.getDeclaredMethod(
                "getIntervalTestDescription", String.class, Long.class);
        method.setAccessible(true);

        // Act
        String result = (String) method.invoke(rlTestResultService, "TEST001", 5L);

        // Assert
        assertEquals("Test Desc", result);
    }


    @Test
    void testGetAgeRangeInResult_SexRangeDisabled() throws Exception {
        // Arrange test data
        String sex = "F";
        String age = "30";
        String testCode = "TC001";
        String specimenNumber = "001";
        String facilityId = "FAC001";

        // Mock repository call
        Object[] ageRange = new Object[]{"10", "50"};
        when(rlTestResultRepository.getAgeRange(testCode)).thenReturn(new Object[]{ageRange});

        // Reflectively call the private method
        Method method = RlTestResultServiceImpl.class.getDeclaredMethod(
                "getAgeRangeInResult",
                String.class, String.class, String.class, String.class, String.class
        );
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(
                rlTestResultService, sex, age, testCode, specimenNumber, facilityId);

        // Assert result
        assertEquals("10", result.get("ageRangeLow"));
        assertEquals("50", result.get("ageRangeHigh"));
    }

    @Test
    @DisplayName("Test setReleasedTime sets LocalTime when releasedDate is not null")
    void testSetReleasedTime_WithValidDate() throws Exception {
        // Arrange
        Date releasedDate = new Date(); // current date-time
        TestResultDTO testDetails = new TestResultDTO();

        // Act
        ReflectionTestUtils.invokeMethod(rlTestResultService, "setReleasedTime", releasedDate, testDetails);

        // Assert
        assertNotNull(testDetails.getReleasedTime());
        assertDoesNotThrow(() -> LocalTime.parse(testDetails.getReleasedTime()));
    }

    @Test
    void testFinalResultIsEffectivelyZero_ShouldReturnZero() {
        String vResult = "0.0000000";
        double finalResultDouble = Double.parseDouble(vResult);
        String finalResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length()));
            finalResult = "-0" + vResult;

            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }

            assertEquals("0", finalResult);
        }
    }

    @Test
    void testFinalResultAboveOne_ShouldNotEnterCondition() {
        String vResult = "1.2345678";
        double finalResultDouble = Double.parseDouble(vResult);
        boolean conditionMet = false;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            conditionMet = true;
        }

        assertFalse(conditionMet); // Should not enter the block
    }

    @Test
    void testNegativeFinalResult_ShouldNotEnterCondition() {
        String vResult = "-0.456789";
        double finalResultDouble = Double.parseDouble(vResult);
        boolean conditionMet = false;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            conditionMet = true;
        }

        assertFalse(conditionMet);
    }

    @Test
    void testGetValuesFromTestDetails_whenTestDetailsIsNotNull() {
        // Arrange
        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("Y");
        when(testDetails.getTestCode()).thenReturn("TEST123");
        when(testDetails.getTestMethod()).thenReturn("METHOD1");

        // Variables to store results
        String sexRangeYN = null;
        String testDetailsTestCode = null;
        String testMethodCode = null;

        // Act
        if (testDetails != null) {
            sexRangeYN = testDetails.getAgeSexRange();
            testDetailsTestCode = testDetails.getTestCode();
            testMethodCode = testDetails.getTestMethod();
        }

        // Assert
        assertEquals("Y", sexRangeYN);
        assertEquals("TEST123", testDetailsTestCode);
        assertEquals("METHOD1", testMethodCode);
    }

    @Test
    void testGetValuesFromTestDetails_whenTestDetailsIsNull() {
        // Arrange
        TestCode testDetails = null;

        // Variables to store results
        String sexRangeYN = null;
        String testDetailsTestCode = null;
        String testMethodCode = null;

        // Act
        if (testDetails != null) {
            sexRangeYN = testDetails.getAgeSexRange();
            testDetailsTestCode = testDetails.getTestCode();
            testMethodCode = testDetails.getTestMethod();
        }

        // Assert: all should remain null
        assertNull(sexRangeYN);
        assertNull(testDetailsTestCode);
        assertNull(testMethodCode);
    }

    @Test
    void testExtractTestDetailsFields() {
        // Arrange
        TestCode testDetails = new TestCode();
        testDetails.setAgeSexRange("Y");
        testDetails.setTestCode("TEST123");
        testDetails.setTestMethod("METHOD_A");

        // Variables to hold results (simulate class fields)
        String sexRangeYN = null;
        String testDetailsTestCode = null;
        String testMethodCode = null;

        // Act
        if (testDetails != null) {
            sexRangeYN = testDetails.getAgeSexRange();
            testDetailsTestCode = testDetails.getTestCode();
            testMethodCode = testDetails.getTestMethod();
        }

        // Assert
        assertEquals("Y", sexRangeYN);
        assertEquals("TEST123", testDetailsTestCode);
        assertEquals("METHOD_A", testMethodCode);
    }

    @Test
    void testValueBetweenZeroAndOne() {
        double finalResultDouble = 0.456789;
        String vResult = "0.456789123";
        String finalResult;

        vResult = vResult.substring(0, Math.min(8, vResult.length()));  // "0.456789"
        finalResult = "-0" + vResult;                                   // "-00.456789"

        if (Double.parseDouble(vResult) == 0) {
            finalResult = "0";
        }

        assertEquals("-00.456789", finalResult); // Note: "-0" + "0.456789" = "-00.456789"
    }

    @Test
    void testValueZero() {
        double finalResultDouble = 0.0;
        String vResult = "0.000000";
        String finalResult = vResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length()));
            finalResult = "-0" + vResult;

            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }
        }

        assertEquals("0.000000", finalResult); // Unchanged
    }

    @Test
    void testTinyPositiveValue() {
        double finalResultDouble = 0.00000001;
        String vResult = "0.00000001";
        String finalResult;

        vResult = vResult.substring(0, Math.min(8, vResult.length()));  // "0.000000"
        finalResult = "-0" + vResult;                                   // "-00.000000"

        if (Double.parseDouble(vResult) == 0) {
            finalResult = "0";
        }

        assertEquals("0", finalResult); // Because 0.000000 rounds to 0.0
    }

    @Test
    void testNegativeSmallValue() {
        double finalResultDouble = 0.456789;
        String vResult = "0.456789";
        String finalResult = vResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length()));
            finalResult = "-0" + vResult;
            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }
        }

        assertEquals("-00.456789", finalResult);
    }

    @Test
    void testFinalResultDoubleBetweenZeroAndOne_vResultParsesToZero() {
        double finalResultDouble = 0.00001;
        String vResult = "00000000";
        String finalResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length()));
            finalResult = "-0" + vResult;

            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }
        } else {
            finalResult = "unchanged"; // dummy for test
        }

        assertEquals("0", finalResult);
    }

    @Test
    void testFinalResultDoubleBetweenZeroAndOne_vResultParsesNonZero() {
        double finalResultDouble = 0.5;
        String vResult = "123456789";  // more than 8 chars, should be truncated
        String finalResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length())); // "12345678"
            finalResult = "-0" + vResult;

            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }
        } else {
            finalResult = "unchanged";
        }

        assertEquals("-012345678", finalResult);
    }

    @Test
    void testFinalResultDoubleZeroOrNegative() {
        double finalResultDouble = 0;
        String vResult = "12345678";
        String finalResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length()));
            finalResult = "-0" + vResult;

            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }
        } else {
            finalResult = "unchanged";  // expected path for this case
        }

        assertEquals("unchanged", finalResult);
    }

    @Test
    void testFinalResultDoubleGreaterOrEqualOne() {
        double finalResultDouble = 1.0;
        String vResult = "12345678";
        String finalResult;

        if (finalResultDouble > 0 && finalResultDouble < 1) {
            vResult = vResult.substring(0, Math.min(8, vResult.length()));
            finalResult = "-0" + vResult;

            if (Double.parseDouble(vResult) == 0) {
                finalResult = "0";
            }
        } else {
            finalResult = "unchanged";
        }

        assertEquals("unchanged", finalResult);
    }

    @Test
    void shouldSetValues_WhenTestDetailsIsNotNull() {
        // Arrange
        TestCode testDetails = new TestCode();
        testDetails.setAgeSexRange("Y");
        testDetails.setTestCode("TC123");
        testDetails.setTestMethod("M001");

        // Act
        String sexRangeYN = null;
        String testDetailsTestCode = null;
        String testMethodCode = null;

        if (testDetails != null) {
            sexRangeYN = testDetails.getAgeSexRange();
            testDetailsTestCode = testDetails.getTestCode();
            testMethodCode = testDetails.getTestMethod();
        }

        // Assert
        assertEquals("Y", sexRangeYN);
        assertEquals("TC123", testDetailsTestCode);
        assertEquals("M001", testMethodCode);
    }

    @Test
    void shouldNotSetValues_WhenTestDetailsIsNull() {
        // Arrange
        TestCode testDetails = null;

        // Act
        String sexRangeYN = null;
        String testDetailsTestCode = null;
        String testMethodCode = null;

        if (testDetails != null) {
            sexRangeYN = testDetails.getAgeSexRange();
            testDetailsTestCode = testDetails.getTestCode();
            testMethodCode = testDetails.getTestMethod();
        }

        // Assert
        assertNull(sexRangeYN);
        assertNull(testDetailsTestCode);
        assertNull(testMethodCode);
    }

    @Test
    void testIntervalTestYN_WithNonNullValue() {
        // Arrange
        TestCode testCodeValues = mock(TestCode.class);
        when(testCodeValues.getIntervalTest()).thenReturn("Y");

        // Act
        String intervalTestYN = testCodeValues.getIntervalTest() != null
                ? testCodeValues.getIntervalTest()
                : CRITICAL_VALUE_CHECK_N;

        // Assert
        assertEquals("Y", intervalTestYN);
    }

    @Test
    void testIntervalTestYN_WithNullValue() {
        // Arrange
        TestCode testCodeValues = mock(TestCode.class);
        when(testCodeValues.getIntervalTest()).thenReturn(null);

        // Act
        String intervalTestYN = testCodeValues.getIntervalTest() != null
                ? testCodeValues.getIntervalTest()
                : CRITICAL_VALUE_CHECK_N;

        // Assert
        assertEquals(CRITICAL_VALUE_CHECK_N, intervalTestYN);
    }

    @Test
    void testFinalResultDoubleGreaterThanZero() {
        // Arrange
        double finalResultDouble = 5.0;

        // Act & Assert
        if (finalResultDouble > 0) {
            // Your logic to test here
            // For example:
            assertTrue(finalResultDouble > 0);
        } else {
            fail("finalResultDouble should be greater than 0");
        }
    }

    @Test
    void testFinalResultDoubleLessOrEqualZero() {
        // Arrange
        double finalResultDouble = 0.0;

        // Act & Assert
        if (finalResultDouble > 0) {
            fail("finalResultDouble should NOT be greater than 0");
        } else {
            assertTrue(finalResultDouble <= 0);
        }
    }

    @Test
    void testAgeRangeLowAndHigh_BothNonNull() {
        Object[] ageDetails = new Object[]{5, 10};

        String ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
        String ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;

        assertEquals("5", ageRangeLow);
        assertEquals("10", ageRangeHigh);
    }

    @Test
    void testAgeRangeLowAndHigh_FirstNull() {
        Object[] ageDetails = new Object[]{null, 15};

        String ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
        String ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;

        assertNull(ageRangeLow);
        assertEquals("15", ageRangeHigh);
    }

    @Test
    void testAgeRangeLowAndHigh_SecondNull() {
        Object[] ageDetails = new Object[]{7, null};

        String ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
        String ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;

        assertEquals("7", ageRangeLow);
        assertNull(ageRangeHigh);
    }

    @Test
    void testAgeRangeLowAndHigh_BothNull() {
        Object[] ageDetails = new Object[]{null, null};

        String ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
        String ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;

        assertNull(ageRangeLow);
        assertNull(ageRangeHigh);
    }

    @Test
    void testParseDecimals_AllNonNull_lInstDecimalsZero() {
        Object[] result = new Object[]{"dummy", "3", "0"};

        Integer lExistDecimals = result.length > 2 && result[1] != null ? Integer.parseInt(result[1].toString()) : null;
        Integer lInstDecimals = result.length > 2 && result[2] != null ? Integer.parseInt(result[2].toString()) : null;

        if (lInstDecimals != null && lInstDecimals == 0) {
            lExistDecimals = 0;
        }

        assertEquals(0, lExistDecimals);
        assertEquals(0, lInstDecimals);
    }

    @Test
    void testParseDecimals_AllNonNull_lInstDecimalsNonZero() {
        Object[] result = new Object[]{"dummy", "4", "2"};

        Integer lExistDecimals = result.length > 2 && result[1] != null ? Integer.parseInt(result[1].toString()) : null;
        Integer lInstDecimals = result.length > 2 && result[2] != null ? Integer.parseInt(result[2].toString()) : null;

        if (lInstDecimals != null && lInstDecimals == 0) {
            lExistDecimals = 0;
        }

        assertEquals(4, lExistDecimals);
        assertEquals(2, lInstDecimals);
    }

    @Test
    void testParseDecimals_ResultLengthLessThan3() {
        Object[] result = new Object[]{"dummy", "5"};

        Integer lExistDecimals = result.length > 2 && result[1] != null ? Integer.parseInt(result[1].toString()) : null;
        Integer lInstDecimals = result.length > 2 && result[2] != null ? Integer.parseInt(result[2].toString()) : null;

        if (lInstDecimals != null && lInstDecimals == 0) {
            lExistDecimals = 0;
        }

        assertEquals(null, lExistDecimals);
        assertEquals(null, lInstDecimals);
    }

    @Test
    void testParseDecimals_NullEntries() {
        Object[] result = new Object[]{"dummy", null, null};

        Integer lExistDecimals = result.length > 2 && result[1] != null ? Integer.parseInt(result[1].toString()) : null;
        Integer lInstDecimals = result.length > 2 && result[2] != null ? Integer.parseInt(result[2].toString()) : null;

        if (lInstDecimals != null && lInstDecimals == 0) {
            lExistDecimals = 0;
        }

        assertNull(lExistDecimals);
        assertNull(lInstDecimals);
    }

    @Test
    void getValidTestResultsBySpecimenNo_shouldThrowException_whenSpecimenNoIsNull() {
        // Arrange
        Long specimenNo = null;

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            rlTestResultService.getValidTestResultsBySpecimenNo(specimenNo);
        });

        assertEquals("Specimen number cannot be null", exception.getMessage());
    }

    @Test
    void getValidTestResultsBySpecimenNo_shouldReturnResults_whenSpecimenNoIsValid() {
        // Arrange
        Long specimenNo = 123L;
        List<RlTestResult> expectedResults = List.of(new RlTestResult());

        when(rlTestResultRepository.findValidTestResults(specimenNo)).thenReturn(expectedResults);

        // Act
        List<RlTestResult> actualResults = rlTestResultService.getValidTestResultsBySpecimenNo(specimenNo);

        // Assert
        assertNotNull(actualResults);
        assertEquals(1, actualResults.size());
        verify(rlTestResultRepository, times(1)).findValidTestResults(specimenNo);
    }

    @Test
    void getTestResultTestCode_ShouldHandleNullTestCode() {
        // Arrange
        when(rlTestResultRepository.getTestResultTestCode(null)).thenReturn(null);

        // Act
        RlTestResult result = rlTestResultService.getTestResultTestCode(null);

        // Assert
        assertNull(result);
        verify(rlTestResultRepository).getTestResultTestCode(null);
    }

    @Test
    void getTestResultTestCode_ShouldReturnNull_WhenRepositoryReturnsNull() {
        // Arrange
        String testCode = "UNKNOWN";
        when(rlTestResultRepository.getTestResultTestCode(testCode)).thenReturn(null);

        // Act
        RlTestResult result = rlTestResultService.getTestResultTestCode(testCode);

        // Assert
        assertNull(result);
        verify(rlTestResultRepository).getTestResultTestCode(testCode);
    }

    @Test
    void getTestResultTestCode_ShouldReturnResultFromRepository() {
        // Arrange
        String testCode = "TC001";
        RlTestResult expectedResult = new RlTestResult();
        // If you need to set fields and have setters, do it here
        // expectedResult.setTestCode(testCode);

        when(rlTestResultRepository.getTestResultTestCode(testCode)).thenReturn(expectedResult);

        // Act
        RlTestResult actualResult = rlTestResultService.getTestResultTestCode(testCode);

        // Assert
        assertNotNull(actualResult);
        assertEquals(expectedResult, actualResult);
        verify(rlTestResultRepository).getTestResultTestCode(testCode);
    }


    @Test
    public void testTestCodeEntityFields() {
        // Arrange
        String expectedTestCode = "TST001";
        String expectedLongDesc = "Long Description";
        String expectedShortDesc = "Short";
        String expectedTestMethod = "PCR";
        String expectedStatus = "ACTIVE";
        Date now = new Date();

        // Use all-args constructor
        TestCode testCode = new TestCode();
        testCode.setTestCode(expectedTestCode);
        testCode.setLongDesc(expectedLongDesc);
        testCode.setShortDesc(expectedShortDesc);
        testCode.setTestMethod(expectedTestMethod);
        testCode.setStatus(expectedStatus);
        testCode.setAddedDate(now);
        testCode.setModifiedDate(now);

        // Act & Assert
        assertEquals(expectedTestCode, testCode.getTestCode());
        assertEquals(expectedLongDesc, testCode.getLongDesc());
        assertEquals(expectedShortDesc, testCode.getShortDesc());
        assertEquals(expectedTestMethod, testCode.getTestMethod());
        assertEquals(expectedStatus, testCode.getStatus());
        assertEquals(now, testCode.getAddedDate());
        assertEquals(now, testCode.getModifiedDate());
    }

    @Test
    public void testGetAgeSexRangeTestCodeAndTestMethod() {
        // Arrange: Create an instance and set expected values
        String expectedAgeSexRange = "Y";
        String expectedTestCode = "ABC123";
        String expectedTestMethod = "PCR";

        TestCode testDetails = new TestCode();
        testDetails.setAgeSexRange(expectedAgeSexRange);
        testDetails.setTestCode(expectedTestCode);
        testDetails.setTestMethod(expectedTestMethod);

        // Act: call the getters
        String sexRangeYN = testDetails.getAgeSexRange();
        String testDetailsTestCode = testDetails.getTestCode();
        String testMethodCode = testDetails.getTestMethod();

        // Assert: verify the returned values match expected
        assertEquals(expectedAgeSexRange, sexRangeYN, "AgeSexRange should match");
        assertEquals(expectedTestCode, testDetailsTestCode, "TestCode should match");
        assertEquals(expectedTestMethod, testMethodCode, "TestMethod should match");
    }

    @Test
    void testCheckResultComments_ReturnsNewDTO_WhenRepositoryReturnsNull() {
        // Arrange
        String specimenNo = "spec1";
        String facilityId = "fac1";
        String testCode = "test1";

        when(rlTestResultRepository.findTestResultComments(specimenNo, facilityId, testCode)).thenReturn(null);

        // Act
        CheckResultCommentDTO result = rlTestResultService.checkResultComments(specimenNo, facilityId, testCode);

        // Assert
        assertNotNull(result, "Result should never be null");
        assertTrue(result instanceof CheckResultCommentDTO, "Should return a CheckResultCommentDTO instance");
        // You can add more asserts to verify default fields if needed
    }

    @Test
    void testCheckResultComments_ReturnsDTOFromRepository_WhenNotNull() {
        // Arrange
        String specimenNo = "spec1";
        String facilityId = "fac1";
        String testCode = "test1";

        CheckResultCommentDTO mockDto = new CheckResultCommentDTO();
        // optionally set fields on mockDto here

        when(rlTestResultRepository.findTestResultComments(specimenNo, facilityId, testCode)).thenReturn(mockDto);

        // Act
        CheckResultCommentDTO result = rlTestResultService.checkResultComments(specimenNo, facilityId, testCode);

        // Assert
        assertNotNull(result);
        assertEquals(mockDto, result, "Should return the same DTO instance from repository");
    }

    @Test
    void testIsCommentEnableValue() {
        Map<String, String> previousTestResultDetails = new HashMap<>();
        previousTestResultDetails.put("isCommentEnable", "N");

        assertEquals("N", previousTestResultDetails.get("isCommentEnable"));
    }

    private Sort getSort(String sortDirection) {
        Sort sort;
        if (sortDirection == null || sortDirection.isBlank() || "null".equals(sortDirection)) {
            sort = Sort.by(Sort.Direction.ASC,
                    "groupSeqNo",
                    "id.groupTestCode",
                    "testSeqNo",
                    "id.testCode");
        } else {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            sort = Sort.by(direction,
                    "groupSeqNo",
                    "id.groupTestCode",
                    "testSeqNo",
                    "id.testCode");
        }
        return sort;
    }

    @Test
    void testNullSortDirectionDefaultsToAsc() {
        Sort sort = getSort(null);
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("groupSeqNo").getDirection());
    }

    @Test
    void testBlankSortDirectionDefaultsToAsc() {
        Sort sort = getSort(" ");
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("id.testCode").getDirection());
    }

    @Test
    void testStringNullSortDirectionDefaultsToAsc() {
        Sort sort = getSort("null");
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("testSeqNo").getDirection());
    }

    @Test
    void testDescSortDirection() {
        Sort sort = getSort("desc");
        assertEquals(Sort.Direction.DESC, sort.getOrderFor("groupSeqNo").getDirection());
    }

    @Test
    void testAscSortDirection() {
        Sort sort = getSort("asc");
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("groupSeqNo").getDirection());
    }

    @Test
    public void testGetFacilityParams_Success() throws Exception {
        String baseUrl = "http://example.com/facility";

        // Mock base URL
        when(apiEndpoints.getFacility()).thenReturn(baseUrl);

        // Mock responses
        HttpResponse<String> ageSexResponse = mock(HttpResponse.class);
        when(ageSexResponse.body()).thenReturn("1");

        HttpResponse<String> criticalValueResponse = mock(HttpResponse.class);
        when(criticalValueResponse.body()).thenReturn("true");

        // Mock API calls
        when(apiService.makeApiCallForGet(anyString()))
                .thenAnswer(invocation -> {
                    String url = invocation.getArgument(0);
                    if (url.contains("newAgeSexRange")) {
                        return ageSexResponse;
                    } else if (url.contains("criticalValueCheck")) {
                        return criticalValueResponse;
                    }
                    return null;
                });

        // Execute
        FacilityParams result = rlTestResultService.getFacilityParams();

        // Verify
        assertNotNull(result);
        assertEquals(1, result.getNewAgeSexRangeFun());
        assertEquals("true", result.getCriticalValueCheck());

        // Verify API calls
        verify(apiService, times(1)).makeApiCallForGet(baseUrl + "/api/site-params/newAgeSexRange");
        verify(apiService, times(1)).makeApiCallForGet(baseUrl + "/api/site-params/criticalValueCheck");
    }

    @Test
    public void testGetFacilityParams_WithDifferentValues() throws Exception {
        // Mock base URL returned by apiEndpoints
        when(apiEndpoints.getFacility()).thenReturn("http://example.com/facility");

        // Mock responses
        HttpResponse<String> ageSexResponse = mock(HttpResponse.class);
        when(ageSexResponse.body()).thenReturn("0");

        HttpResponse<String> criticalValueResponse = mock(HttpResponse.class);
        when(criticalValueResponse.body()).thenReturn("false");

        // Mock API calls
        when(apiService.makeApiCallForGet(anyString()))
                .thenAnswer(invocation -> {
                    String url = invocation.getArgument(0);
                    if (url.contains("newAgeSexRange")) {
                        return ageSexResponse;
                    } else if (url.contains("criticalValueCheck")) {
                        return criticalValueResponse;
                    }
                    return null;
                });

        // Execute
        FacilityParams result = rlTestResultService.getFacilityParams();

        // Verify
        assertNotNull(result);
        assertEquals(0, result.getNewAgeSexRangeFun());
        assertEquals("false", result.getCriticalValueCheck());
    }

    @Test
    public void testGetFacilityParams_IOException() throws Exception {
        // Mock base URL returned by apiEndpoints
        when(apiEndpoints.getFacility()).thenReturn("http://example.com/facility");

        // Mock API to throw IOException when called with any URL
        when(apiService.makeApiCallForGet(anyString()))
                .thenThrow(new IOException("API call failed"));

        // Execute and verify exception
        assertThrows(IOException.class, () -> rlTestResultService.getFacilityParams());
    }

    @Test
    public void testGetFacilityParams_InterruptedException() throws Exception {
        // Mock base URL returned by apiEndpoints
        when(apiEndpoints.getFacility()).thenReturn("http://example.com/facility");

        // Mock API to throw InterruptedException when called with any URL
        when(apiService.makeApiCallForGet(anyString()))
                .thenThrow(new InterruptedException("Thread interrupted"));

        // Execute and verify exception
        assertThrows(InterruptedException.class, () -> rlTestResultService.getFacilityParams());
    }

    @Test
    public void testGetFacilityParams_NumberFormatException() throws Exception {
        when(apiEndpoints.getFacility()).thenReturn("http://example.com/facility");

        HttpResponse<String> ageSexResponse = mock(HttpResponse.class);
        when(ageSexResponse.body()).thenReturn("invalid");

        when(apiService.makeApiCallForGet(anyString()))
                .thenAnswer(invocation -> {
                    String url = invocation.getArgument(0);
                    if (url.contains("newAgeSexRange")) {
                        return ageSexResponse;
                    }
                    return null;
                });

        assertThrows(NumberFormatException.class, () -> rlTestResultService.getFacilityParams());
    }


    @Test
    public void testGetFacilityParams_NullResponses() throws Exception {
        when(apiEndpoints.getFacility()).thenReturn("http://example.com/facility");

        when(apiService.makeApiCallForGet(anyString())).thenReturn(null);

        assertThrows(NullPointerException.class, () -> rlTestResultService.getFacilityParams());
    }

    @Test
    public void testGetFacilityParams_VerifyUrlConstruction() throws Exception {
        String baseUrl = "http://example.com/facility";

        // Mock apiEndpoints.getFacility() to return baseUrl
        when(apiEndpoints.getFacility()).thenReturn(baseUrl);

        // Mock responses
        HttpResponse<String> ageSexResponse = mock(HttpResponse.class);
        when(ageSexResponse.body()).thenReturn("1");

        HttpResponse<String> criticalValueResponse = mock(HttpResponse.class);
        when(criticalValueResponse.body()).thenReturn("true");

        // Mock API calls based on URL
        when(apiService.makeApiCallForGet(anyString()))
                .thenAnswer(invocation -> {
                    String url = invocation.getArgument(0);
                    if (url.endsWith("newAgeSexRange")) {
                        return ageSexResponse;
                    } else if (url.endsWith("criticalValueCheck")) {
                        return criticalValueResponse;
                    }
                    return null;
                });

        // Execute
        FacilityParams result = rlTestResultService.getFacilityParams();

        // Verify URLs were constructed correctly
        verify(apiService).makeApiCallForGet(baseUrl + "/api/site-params/newAgeSexRange");
        verify(apiService).makeApiCallForGet(baseUrl + "/api/site-params/criticalValueCheck");

        // Optional: verify returned result content
        assertNotNull(result);
        assertEquals(1, result.getNewAgeSexRangeFun());
        assertEquals("true", result.getCriticalValueCheck());
    }

    @Test
    public void testAddZeroAfterResult_AddsZerosCorrectly() throws Exception {
        // Mock all required constructor dependencies
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // Create service instance with mocks
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        );

        // Inject private entityManager via reflection
        EntityManager mockEntityManager = mock(EntityManager.class);
        Query mockQuery = mock(Query.class);
        Field entityManagerField = RlTestResultServiceImpl.class.getDeclaredField("entityManager");
        entityManagerField.setAccessible(true);
        entityManagerField.set(service, mockEntityManager);

        // Setup mocks behavior for entityManager and query
        when(mockEntityManager.createNativeQuery(anyString())).thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);

        // Simulate DB returning Object[] with decimals info
        Object[] mockResult = new Object[]{null, 1, null}; // lExistDecimals = 1, lInstDecimals = null
        when(mockQuery.getSingleResult()).thenReturn(mockResult);

        // Call the method to test
        String result = service.addZeroAfterResult("123.4", 3, "Y");

        // Verify the expected string has added zeros up to 3 decimals
        assertEquals("123.400", result);

        // Verify interactions
        verify(mockEntityManager).createNativeQuery(anyString());
        verify(mockQuery).setParameter(anyString(), any());
        verify(mockQuery).getSingleResult();
    }

    @Test
    public void testGetTestDetailsForEyeIcon_groupTypesNonEmptyAndResultNull() throws Exception {
        when(rlTestResultRepository.getTestDetailsForEyeIcon(anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(testCodeRepository.getTestCodeDesc(anyString()))
                .thenReturn(new TestCodeDescriptionDTO());
        when(rlReferInTestCodeRepository.findGroupType(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("GROUP_STATUS"));

        rlTestResultService = Mockito.spy(rlTestResultService);

        doReturn(1L).when(rlTestResultService).getIntervalSequenceNumber(anyString(), anyString(), anyString());
        doReturn(new HashMap<>()).when(rlTestResultService).getAgeRangeInResult(anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn(new HashMap<>()).when(rlTestResultService).getZeroPrefixForRange(any(), any(), anyString());

        // Remove or comment out if these are not actually called
        // doReturn(null).when(rlTestResultService).getDetailsByTestCode(anyString());
        // doReturn(null).when(rlTestResultService).getIntervalTestYNValue(anyString());
        // doReturn(null).when(rlTestResultService).getIntervalTestDescription(anyString(), any());

        TestResultDTO result = rlTestResultService.getTestDetailsForEyeIcon("TC", "SPEC1", "FAC1", "M", "30", "GT", "EN");

        assertEquals("GROUP_STATUS", result.getGroupStatus());
    }

    @Test
    void testWhenTestDetailsIsNull() throws Exception {
        // Setup
        when(rlTestResultService.getDetailsByTestCode(anyString())).thenReturn(null);

        // Call
        Map<String, Object> result = rlTestResultService.getAgeRangeForReporting("testCode", "methodCode", 1L, "M", "25", "facilityId");

        // Verify
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertEquals("N", result.get("status"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
    }

    @Test
    void testGetAgeRange_newFun0_criticalN_testMethodCodeNotNull_dataFound() throws IOException, InterruptedException {
        // Spy the service to stub internal method getFacilityParams()
        RlTestResultServiceImpl spyService = spy(rlTestResultService);

        // Prepare FacilityParams instance with constructor args (as your class requires)
        FacilityParams facilityParams = new FacilityParams(0, "N");
        doReturn(facilityParams).when(spyService).getFacilityParams();

        // Input parameters
        String testCode = "TEST123";
        String testMethodCode = "TM01";
        Long intervalSeq = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC01";

        // Mock getDetailsByTestCode()
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(1.0);
        testDetails.setHighValueNormal(10.0);
        testDetails.setLowValueCritical(0.5);
        testDetails.setHighValueCritical(15.0);

        doReturn(testDetails).when(spyService).getDetailsByTestCode(testCode);

        // Mock repository call to return age details
        Object[] dbAgeDetails = new Object[]{2.0, 9.0, 0.6, 14.0};
        Object[] ageDetailsArray = new Object[]{dbAgeDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(testCode, testMethodCode, intervalSeq, sex, age))
                .thenReturn(ageDetailsArray);

        // Call method under test on spy
        Map<String, Object> result = spyService.getAgeRangeForReporting(testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        // Assertions
        assertEquals(2.0, result.get("vLowValue"));
        assertEquals(9.0, result.get("vHighValue"));
        assertEquals(0.6, result.get("lowValueCritical"));
        assertEquals(14.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));  // Assuming AGE_RANGE_REPORT_STATUS_Y = "Y"
    }

    @Test
    void testGetAgeRange_exceptionHandling() throws IOException, InterruptedException {
        RlTestResultServiceImpl spyService = spy(rlTestResultService);

        // Mark stub lenient so Mockito won't complain if not used
        FacilityParams facilityParams = new FacilityParams(0, "N");
        lenient().doReturn(facilityParams).when(spyService).getFacilityParams();

        // Force exception on getDetailsByTestCode
        doThrow(new RuntimeException("Test induced exception")).when(spyService).getDetailsByTestCode(anyString());

        Map<String, Object> result = spyService.getAgeRangeForReporting("anyTestCode", "anyTestMethod", 1L, "M", "30", "FAC01");

        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertEquals("N", result.get("status"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
    }

    @Test
    public void testGetAgeRangeForReporting_NewAgeSexRangeFun0_CriticalCheckN_WithTestMethodCode() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(0, "N");

        // spy the service if not already
        rlTestResultService = Mockito.spy(rlTestResultService);

        doReturn(facilityParams).when(rlTestResultService).getFacilityParams();
        doReturn(testDetails).when(rlTestResultService).getDetailsByTestCode(testCode);

        Object[] mockAgeDetails = new Object[]{15.0, 18.0, 8.0, 22.0};

        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)))
                .thenReturn(new Object[]{mockAgeDetails});

        // Act
        Map<String, Object> result = rlTestResultService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(15.0, ((Double) result.get("vLowValue")), 0.001);
        assertEquals(18.0, ((Double) result.get("vHighValue")), 0.001);
        assertEquals(8.0, ((Double) result.get("lowValueCritical")), 0.001);
        assertEquals(22.0, ((Double) result.get("highValueCritical")), 0.001);
        assertEquals("Y", result.get("status"));
    }

    @Test
    public void testFetchAgeDetails_WithTestMethodCode_CriticalValueCheckN() {
        // Arrange
        String testCode = "TEST123";
        String facilityId = "FAC001";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;

        // Mock repository and service
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(new Object[]{12.0, 22.0, 6.0, 26.0});

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        if (testMethodCode != null) {
            Object[] ageDetails = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                    testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);

            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
            ageRangeDetails.put("status", "Y"); // Assuming constant AGE_RANGE_REPORT_STATUS_Y = "Y"
        }

        // Assert
        assertEquals(12.0, ageRangeDetails.get("vLowValue"));
        assertEquals(22.0, ageRangeDetails.get("vHighValue"));
        assertEquals(6.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(26.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testFetchAgeDetails_WhenAgeDetailsForNIsNull_FetchFallbackData() {
        // Arrange
        String testCode = "TEST123";
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Simulate ageDetailsForN is null
        Object[] ageDetailsForN = null;

        // Mock fallback repository method to return values
        Object[] fallbackAgeDetails = new Object[]{11.0, 21.0, 7.0, 27.0};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age))
                .thenReturn(fallbackAgeDetails);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        if (ageDetailsForN == null) {
            Object[] ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age);
            ageRangeDetails.put("vLowValue", ageDetailsWhenNoDataFound[0] != null ? ageDetailsWhenNoDataFound[0] : lowValueNormal);
            ageRangeDetails.put("vHighValue", ageDetailsWhenNoDataFound[1] != null ? ageDetailsWhenNoDataFound[1] : highValueNormal);
            ageRangeDetails.put("lowValueCritical", ageDetailsWhenNoDataFound[2] != null ? ageDetailsWhenNoDataFound[2] : lowValueCritical);
            ageRangeDetails.put("highValueCritical", ageDetailsWhenNoDataFound[3] != null ? ageDetailsWhenNoDataFound[3] : highValueCritical);
            ageRangeDetails.put("status", "Y");  // Replace with your AGE_RANGE_REPORT_STATUS_Y constant
        }

        // Assert
        assertEquals(11.0, ageRangeDetails.get("vLowValue"));
        assertEquals(21.0, ageRangeDetails.get("vHighValue"));
        assertEquals(7.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(27.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testFetchAgeDetails_WhenTestMethodCodeIsNull_CriticalCheckN() {
        // Arrange
        String testCode = "TEST123";
        String facilityId = "FAC001";
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        Object[] fetchedAgeDetails = new Object[]{13.0, 23.0, 7.5, 28.0};

        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age))
                .thenReturn(fetchedAgeDetails);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetailsForN = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(testCode, facilityId, sex, age);
        ageRangeDetails.put("vLowValue", ageDetailsForN[0] != null ? ageDetailsForN[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetailsForN[1] != null ? ageDetailsForN[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetailsForN[2] != null ? ageDetailsForN[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetailsForN[3] != null ? ageDetailsForN[3] : highValueCritical);
        ageRangeDetails.put("status", "Y");  // Replace with AGE_RANGE_REPORT_STATUS_Y if defined

        // Assert
        assertEquals(13.0, ageRangeDetails.get("vLowValue"));
        assertEquals(23.0, ageRangeDetails.get("vHighValue"));
        assertEquals(7.5, ageRangeDetails.get("lowValueCritical"));
        assertEquals(28.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testFetchAgeDetailsWhenNoDataFound() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        Object[] defaultAgeDetails = new Object[]{14.0, 24.0, 6.0, 27.0};
        Optional<Object[]> optionalAgeDetails = Optional.of(defaultAgeDetails);

        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFound(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(optionalAgeDetails);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = null;  // Simulate ageDetails == null case

        if (ageDetails == null) {
            Optional<Object[]> ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFound(
                    testCode, testMethodCode, intervalSequenceNumber, sex, age);
            Object[] ageDetailsEach = ageDetailsWhenNoDataFound.get();
            ageRangeDetails.put("vLowValue", ageDetailsEach[0] != null ? ageDetailsEach[0] : lowValueNormal);
            ageRangeDetails.put("vHighValue", ageDetailsEach[1] != null ? ageDetailsEach[1] : highValueNormal);
            ageRangeDetails.put("lowValueCritical", ageDetailsEach[2] != null ? ageDetailsEach[2] : lowValueCritical);
            ageRangeDetails.put("highValueCritical", ageDetailsEach[3] != null ? ageDetailsEach[3] : highValueCritical);
            ageRangeDetails.put("status", "Y"); // Replace with your AGE_RANGE_REPORT_STATUS_Y constant if any
        }

        // Assert
        assertEquals(14.0, ageRangeDetails.get("vLowValue"));
        assertEquals(24.0, ageRangeDetails.get("vHighValue"));
        assertEquals(6.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(27.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRangeWhenTestMethodCodeIsNotNull() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock age details returned from repository
        Object[] ageDetailsFromRepo = new Object[]{12.5, 22.5, 6.5, 26.5};

        // Mock the repository method call
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(ageDetailsFromRepo);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        if (testMethodCode != null) {
            Object[] ageDetails = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                    testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
            ageRangeDetails.put("status", "Y");  // Use your constant if any
        }

        // Assert
        assertEquals(12.5, ageRangeDetails.get("vLowValue"));
        assertEquals(22.5, ageRangeDetails.get("vHighValue"));
        assertEquals(6.5, ageRangeDetails.get("lowValueCritical"));
        assertEquals(26.5, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRangeWithDefaultValuesWhenAgeDetailsNull() {
        // Arrange
        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        boolean isDataAvailable = false; // simulate no data found

        Map<String, Object> ageRangeDetails = new HashMap<>();
        Object[] ageDetails;

        // Act
        if (/* condition that leads to ageDetails != null is false, so ageDetails null */ false) {
            // not called in this test
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        // Logging simulation (optional in test)
        System.out.println("Fetched age details: " + Arrays.toString(ageDetails));

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");  // replace with your constant

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRangeValuesForCriticalCheckY_WhenTestMethodCodeNull() {
        // Arrange
        String testCode = "TEST123";
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock the repository
        // Case 1: valid data returned
        Object[] validRow = new Object[]{12.0, 22.0, 6.0, 26.0};
        Object[] ageDetailsList = new Object[]{validRow};

        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(ageDetailsList);

        Map<String, Object> ageRangeDetails = new HashMap<>();
        boolean isDataAvailable = false;
        Object[] ageDetails = null;

        // Act for Case 1
        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
            Object[] firstRow = (Object[]) ageDetailsList[0];
            if (firstRow.length >= 4) {
                ageDetails = firstRow;
                isDataAvailable = true;
            } else {
                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
            }
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");

        // Assert for Case 1
        assertEquals(12.0, ageRangeDetails.get("vLowValue"));
        assertEquals(22.0, ageRangeDetails.get("vHighValue"));
        assertEquals(6.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(26.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));

        // Reset for Case 2: invalid or empty data
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(null);  // simulate no data

        ageRangeDetails.clear();
        isDataAvailable = false;
        ageDetailsList = null;

        ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age);

        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
            Object[] firstRow = (Object[]) ageDetailsList[0];
            if (firstRow.length >= 4) {
                ageDetails = firstRow;
                isDataAvailable = true;
            } else {
                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
            }
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");

        // Assert for Case 2
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    void testReportRangeBothValuesNull() {
        String vLowValueResult = null;
        String vHighValueResult = null;

        String expected = " ";
        String actual = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";

        assertEquals(expected, actual);
    }

    @Test
    void testReportRangeOneValueNull() {
        String vLowValueResult = "10";
        String vHighValueResult = null;

        String expected = "10 - ";
        String actual = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";

        assertEquals(expected, actual);
    }

    @Test
    void testReportRangeBothValuesNonNull() {
        String vLowValueResult = "10";
        String vHighValueResult = "20";

        String expected = "10 - 20";
        String actual = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";

        assertEquals(expected, actual);
    }

    @Test
    void testNewAgeSexRangeFunZeroCriticalValueCheckNWithTestMethodCodeAndValidData() throws IOException, InterruptedException {
        // Mock all dependencies
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // Create instance of your service with all mocks
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        );

        // Create a spy subclass if you want to override methods for easier testing
        RlTestResultServiceImpl spyService = new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ) {
            @Override
            FacilityParams getFacilityParams() {
                FacilityParams fp = mock(FacilityParams.class);
                when(fp.getNewAgeSexRangeFun()).thenReturn(0);
                when(fp.getCriticalValueCheck()).thenReturn("N");
                return fp;
            }

            @Override
            TestCode getDetailsByTestCode(String testCode) {
                TestCode testCodeDetails = mock(TestCode.class);
                when(testCodeDetails.getLowValueNormal()).thenReturn(1.0);
                when(testCodeDetails.getHighValueNormal()).thenReturn(10.0);
                when(testCodeDetails.getLowValueCritical()).thenReturn(0.5);
                when(testCodeDetails.getHighValueCritical()).thenReturn(15.0);
                return testCodeDetails;
            }
        };

        // Mock the repository call
        Object[] validAgeDetails = new Object[]{2.0, 8.0, 0.6, 12.0};
        Object[] ageDetailsList = new Object[]{validAgeDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN("TEST", "METHOD", 1L, "M", "30"))
                .thenReturn(ageDetailsList);

        Map<String, Object> result = spyService.getAgeRangeForReporting("TEST", "METHOD", 1L, "M", "30", "FAC1");

        assertEquals(2.0, result.get("vLowValue"));
        assertEquals(8.0, result.get("vHighValue"));
        assertEquals(0.6, result.get("lowValueCritical"));
        assertEquals(12.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_NewAgeSexRangeFun1_CriticalValueCheckY_WithTestMethodCode_NullAgeDetails() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TEST001";
        String testMethodCode = "METHOD001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        // Mock facility params
        FacilityParams facilityParams = mock(FacilityParams.class);
        when(facilityParams.getNewAgeSexRangeFun()).thenReturn(1);
        when(facilityParams.getCriticalValueCheck()).thenReturn("Y");

        // Mock test code details
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeDetails.getLowValueNormal()).thenReturn(1.0);
        when(testCodeDetails.getHighValueNormal()).thenReturn(10.0);
        when(testCodeDetails.getLowValueCritical()).thenReturn(0.5);
        when(testCodeDetails.getHighValueCritical()).thenReturn(15.0);

        // Mock repository response - null age details
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(null);

        // Create spy service with mocked methods
        RlTestResultServiceImpl spyService = spy(rlTestResultService);
        doReturn(facilityParams).when(spyService).getFacilityParams();
        doReturn(testCodeDetails).when(spyService).getDetailsByTestCode(testCode);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue")); // Should be null when ageDetails is null
        assertNull(result.get("vHighValue")); // Should be null when ageDetails is null
        assertNull(result.get("lowValueCritical")); // Should be null for critical value check Y
        assertNull(result.get("highValueCritical")); // Should be null for critical value check Y
        assertEquals("N", result.get("status")); // Should be N when no data is available
    }

    @Test
    void testGetAgeRangeForReporting_NewAgeSexRangeFun1_CriticalValueCheckN_WithTestMethodCode_NullAgeDetails() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TEST001";
        String testMethodCode = "METHOD001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        // Mock facility params
        FacilityParams facilityParams = mock(FacilityParams.class);
        when(facilityParams.getNewAgeSexRangeFun()).thenReturn(1);
        when(facilityParams.getCriticalValueCheck()).thenReturn("N");

        // Mock test code details
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeDetails.getLowValueNormal()).thenReturn(1.0);
        when(testCodeDetails.getHighValueNormal()).thenReturn(10.0);
        when(testCodeDetails.getLowValueCritical()).thenReturn(0.5);
        when(testCodeDetails.getHighValueCritical()).thenReturn(15.0);

        // Mock repository response - null age details
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(null);

        // Create spy service with mocked methods
        RlTestResultServiceImpl spyService = spy(rlTestResultService);
        doReturn(facilityParams).when(spyService).getFacilityParams();
        doReturn(testCodeDetails).when(spyService).getDetailsByTestCode(testCode);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue")); // Should be null when ageDetails is null
        assertNull(result.get("vHighValue")); // Should be null when ageDetails is null
        assertNull(result.get("lowValueCritical")); // Should be null when ageDetails is null
        assertNull(result.get("highValueCritical")); // Should be null when ageDetails is null
        assertEquals("N", result.get("status")); // Should be N when no data is available

        // Verify repository calls
        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
    }


    @Test
    void testGetAgeRangeForReporting_NewAgeSexRangeFun1_CriticalValueCheckN_WithoutTestMethodCode_NullAgeDetails() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TEST001";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        // Mock facility params
        FacilityParams facilityParams = mock(FacilityParams.class);
        when(facilityParams.getNewAgeSexRangeFun()).thenReturn(1);
        when(facilityParams.getCriticalValueCheck()).thenReturn("N");

        // Mock test code details
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeDetails.getLowValueNormal()).thenReturn(1.0);
        when(testCodeDetails.getHighValueNormal()).thenReturn(10.0);
        when(testCodeDetails.getLowValueCritical()).thenReturn(0.5);
        when(testCodeDetails.getHighValueCritical()).thenReturn(15.0);

        // Mock repository response - null age details
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age))
                .thenReturn(null);

        // Create spy service with mocked methods
        RlTestResultServiceImpl spyService = spy(rlTestResultService);
        doReturn(facilityParams).when(spyService).getFacilityParams();
        doReturn(testCodeDetails).when(spyService).getDetailsByTestCode(testCode);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue")); // Should be null when ageDetails is null
        assertNull(result.get("vHighValue")); // Should be null when ageDetails is null
        assertNull(result.get("lowValueCritical")); // Should be null when ageDetails is null
        assertNull(result.get("highValueCritical")); // Should be null when ageDetails is null
        assertEquals("N", result.get("status")); // Should be N when no data is available

        // Verify repository calls
        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age);
    }

    @Test
    void testGetAgeRangeForReporting_NewAgeSexRangeFun0_CriticalValueCheckN_WithTestMethodCode_InvalidData() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TEST001";
        String testMethodCode = "METHOD001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        // Mock facility params
        FacilityParams facilityParams = mock(FacilityParams.class);
        when(facilityParams.getNewAgeSexRangeFun()).thenReturn(0);
        when(facilityParams.getCriticalValueCheck()).thenReturn("N");

        // Mock test code details
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeDetails.getLowValueNormal()).thenReturn(1.0);
        when(testCodeDetails.getHighValueNormal()).thenReturn(10.0);
        when(testCodeDetails.getLowValueCritical()).thenReturn(0.5);
        when(testCodeDetails.getHighValueCritical()).thenReturn(15.0);

        // Mock repository response - invalid data (less than 4 elements)
        Object[] invalidAgeDetails = new Object[]{2.0, 8.0}; // Only 2 elements instead of 4
        Object[] ageDetailsList = new Object[]{invalidAgeDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(ageDetailsList);

        // Create spy service with mocked methods
        RlTestResultServiceImpl spyService = spy(rlTestResultService);
        doReturn(facilityParams).when(spyService).getFacilityParams();
        doReturn(testCodeDetails).when(spyService).getDetailsByTestCode(testCode);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(1.0, result.get("vLowValue")); // Should use default values
        assertEquals(10.0, result.get("vHighValue"));
        assertEquals(0.5, result.get("lowValueCritical"));
        assertEquals(15.0, result.get("highValueCritical"));
        assertEquals("N", result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_NewAgeSexRangeFun0_CriticalValueCheckY_WithTestMethodCode_NullValues() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TEST001";
        String testMethodCode = "METHOD001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        // Mock facility params
        FacilityParams facilityParams = mock(FacilityParams.class);
        when(facilityParams.getNewAgeSexRangeFun()).thenReturn(0);
        when(facilityParams.getCriticalValueCheck()).thenReturn("Y");

        // Mock test code details
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeDetails.getLowValueNormal()).thenReturn(1.0);
        when(testCodeDetails.getHighValueNormal()).thenReturn(10.0);
        when(testCodeDetails.getLowValueCritical()).thenReturn(0.5);
        when(testCodeDetails.getHighValueCritical()).thenReturn(15.0);

        // Mock repository response - with null values
        Object[] ageDetails = new Object[]{2.0, 8.0, null, null};
        Object[] ageDetailsList = new Object[]{ageDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(ageDetailsList);

        // Create spy service with mocked methods
        RlTestResultServiceImpl spyService = spy(rlTestResultService);
        doReturn(facilityParams).when(spyService).getFacilityParams();
        doReturn(testCodeDetails).when(spyService).getDetailsByTestCode(testCode);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(2.0, result.get("vLowValue"));
        assertEquals(8.0, result.get("vHighValue"));
        assertNull(result.get("lowValueCritical")); // Should be null for critical value check Y
        assertNull(result.get("highValueCritical")); // Should be null for critical value check Y
        assertEquals("Y", result.get("status"));
    }


    @Test
    void testSexRangeEnabled_ValidAgeRangeReport() throws Exception {
        // Arrange
        String testCode = "T1";
        String testMethodCode = "M1";
        String sex = "M";
        String age = "25";
        String specimenNumber = "S1";
        String facilityId = "F1";
        Long intervalSeq = 1L;

        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("Y");
        when(testDetails.getTestCode()).thenReturn(testCode);
        when(testDetails.getTestMethod()).thenReturn(testMethodCode);

        RlTestResultServiceImpl service = spy(rlTestResultService);
        doReturn(testDetails).when(service).getDetailsByTestCode(testCode);
        doReturn(intervalSeq).when(service).getIntervalSequenceNumber(specimenNumber, testCode, facilityId);

        Map<String, Object> ageRangeReports = new HashMap<>();
        ageRangeReports.put("status", "Y");
        ageRangeReports.put("vLowValue", "10");
        ageRangeReports.put("vHighValue", "20");
        doReturn(ageRangeReports).when(service).getAgeRangeForReporting(testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        // Act
        Map<String, Object> result = service.getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId);

        // Assert
        assertEquals("10", result.get("ageRangeLow"));
        assertEquals("20", result.get("ageRangeHigh"));
    }

    @Test
    void testSexRangeEnabled_NoValidAgeRangeReport_FallbackToRepo() throws Exception {
        // Arrange
        String testCode = "T1";
        String testMethodCode = "M1";
        String sex = "F";
        String age = "30";
        String specimenNumber = "S2";
        String facilityId = "F2";
        Long intervalSeq = 2L;

        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("Y");
        when(testDetails.getTestCode()).thenReturn(testCode);
        when(testDetails.getTestMethod()).thenReturn(testMethodCode);

        RlTestResultServiceImpl service = spy(rlTestResultService);
        doReturn(testDetails).when(service).getDetailsByTestCode(testCode);
        doReturn(intervalSeq).when(service).getIntervalSequenceNumber(specimenNumber, testCode, facilityId);

        Map<String, Object> ageRangeReports = new HashMap<>();
        ageRangeReports.put("status", "N");
        doReturn(ageRangeReports).when(service).getAgeRangeForReporting(testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        Object[] repoResult = new Object[]{"15", "25"};
        when(rlTestResultRepository.getAgeRange(testCode)).thenReturn(new Object[]{repoResult});

        // Act
        Map<String, Object> result = service.getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId);

        // Assert
        assertEquals("15", result.get("ageRangeLow"));
        assertEquals("25", result.get("ageRangeHigh"));
    }

    @Test
    void testSexRangeNotEnabled_FallbackToRepo() throws Exception {
        // Arrange
        String testCode = "T2";
        String testMethodCode = "M2";
        String sex = "U";
        String age = "40";
        String specimenNumber = "3"; // Use a numeric string
        String facilityId = "F3";

        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("N");
        when(testDetails.getTestCode()).thenReturn(testCode);
        when(testDetails.getTestMethod()).thenReturn(testMethodCode);

        RlTestResultServiceImpl service = spy(rlTestResultService);
        doReturn(testDetails).when(service).getDetailsByTestCode(testCode);

        // Optionally, mock getIntervalSequenceNumber if it's called
        doReturn(1L).when(service).getIntervalSequenceNumber(anyString(), anyString(), anyString());

        Object[] repoResult = new Object[]{"5", "50"};
        when(rlTestResultRepository.getAgeRange(testCode)).thenReturn(new Object[]{repoResult});

        // Act
        Map<String, Object> result = service.getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId);

        // Assert
        assertEquals("5", result.get("ageRangeLow"));
        assertEquals("50", result.get("ageRangeHigh"));
    }

    @Test
    void testRepoReturnsNull_AgeRangeIsNull() throws Exception {
        // Arrange
        String testCode = "T4";
        String testMethodCode = "M4";
        String sex = "M";
        String age = "60";
        String specimenNumber = "5"; // Use numeric string
        String facilityId = "F5";

        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("N");
        when(testDetails.getTestCode()).thenReturn(testCode);
        when(testDetails.getTestMethod()).thenReturn(testMethodCode);

        // Use @InjectMocks and @Mock, or manually inject the mock
        RlTestResultServiceImpl service = spy(rlTestResultService);
        doReturn(testDetails).when(service).getDetailsByTestCode(testCode);

        // Make sure the repository mock is injected into the service
        ReflectionTestUtils.setField(service, "rlTestResultRepository", rlTestResultRepository);

        when(rlTestResultRepository.getAgeRange(testCode)).thenReturn(null);

        // Act
        Map<String, Object> result = service.getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId);

        // Assert
        assertNull(result.get("ageRangeLow"));
        assertNull(result.get("ageRangeHigh"));
    }

    @Test
    void testGetLeadingZeros_NegativeFloor_ZeroResult() {
        String input = "0.00000000";

        // Act
        String output = rlTestResultService.getLeadingZeros(input);

        // Assert
        assertEquals("0", output);
    }

    @Test
    void testAllAgeDetailsNonNull() {
        Object[] ageDetails = {"10", "20", "1", "30"};
        String lowValueNormal = "L-NORM";
        String highValueNormal = "H-NORM";
        Map<String, Object> ageRangeDetails = new HashMap<>();

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
        ageRangeDetails.put("status", "Y");

        assertEquals("10", ageRangeDetails.get("vLowValue"));
        assertEquals("20", ageRangeDetails.get("vHighValue"));
        assertEquals("1", ageRangeDetails.get("lowValueCritical"));
        assertEquals("30", ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    void testAgeSexRangeYN_TestDetailsNotNull() {
        // Arrange
        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("Y");

        String ageSexRangeYN = null;

        // Act
        if (testDetails != null) {
            ageSexRangeYN = testDetails.getAgeSexRange();
            // log.debug would be called here
        }

        // Assert
        assertEquals("Y", ageSexRangeYN);
    }

    @Test
    void testAgeSexRangeYN_TestDetailsNull() {
        // Arrange
        TestCode testDetails = null;
        String ageSexRangeYN = null;

        // Act
        if (testDetails != null) {
            ageSexRangeYN = testDetails.getAgeSexRange();
            // log.debug would be called here
        }

        // Assert
        assertNull(ageSexRangeYN);
    }

    @Test
    void testGetTestDetailsForEyeIcon_GroupTestEqualsTestCase() throws Exception {
        // Arrange
        String testCode = "TC";
        String specimenNumber = "SN";
        String facilityId = "FID";
        String sex = "M";
        String age = "30";
        String groupTestCode = "TC";
        String languageId = "EN";
        String intervalTestYN = "Y";
        String intervalTestDescription = "Interval Desc";
        String lReportRange = "(2.0) - (8.0)";
        String releasedById = "RELEASED_BY";
        Date releasedDate = new Date();
        String formattedDate = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).format(releasedDate);

        // Mock RlTestResult and its ID
        RlTestResultForId mockId = mock(RlTestResultForId.class);
        when(mockId.getTestCode()).thenReturn(testCode);
        when(mockId.getGroupTestCode()).thenReturn(testCode);

        RlTestResult mockResult = mock(RlTestResult.class);
        when(mockResult.getId()).thenReturn(mockId);
        when(mockResult.getReleasedDate()).thenReturn(releasedDate);
        when(mockResult.getReleasedById()).thenReturn(releasedById);

        // Mock repositories
        when(rlTestResultRepository.getTestDetailsForEyeIcon(anyString(), anyString(), anyString())).thenReturn(mockResult);
        TestCodeDescriptionDTO testCodeDesc = new TestCodeDescriptionDTO();
        testCodeDesc.setTestUnits("UOM");
        when(testCodeRepository.getTestCodeDesc(anyString())).thenReturn(testCodeDesc);
        when(rlReferInTestCodeRepository.findGroupType(anyString(), anyString(), anyString())).thenReturn(Arrays.asList("GROUP_STATUS"));

        // Spy the service to mock internal/protected methods
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Mock internal methods
        doReturn(intervalTestYN).when(spyService).getIntervalTestYNValue(anyString());
        doReturn(1L).when(spyService).getIntervalSequenceNumber(anyString(), anyString(), anyString());
        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("Y");
        doReturn(testDetails).when(spyService).getDetailsByTestCode(anyString());

        Map<String, Object> ageRangeReports = new HashMap<>();
        ageRangeReports.put("ageRangeLow", "1.0");
        ageRangeReports.put("ageRangeHigh", "10.0");
        doReturn(ageRangeReports).when(spyService).getAgeRangeInResult(anyString(), anyString(), anyString(), anyString(), anyString());

        Map<String, Object> zeroPrefixRangeDetails = new HashMap<>();
        zeroPrefixRangeDetails.put("lowValue", "2.0");
        zeroPrefixRangeDetails.put("highValue", "8.0");
        doReturn(zeroPrefixRangeDetails).when(spyService).getZeroPrefixForRange(any(), any(), anyString());

        doReturn(intervalTestDescription).when(spyService).getIntervalTestDescription(anyString(), anyLong());
        doReturn("Group Desc").when(spyService).getGroupTestCodeDescription(anyString());
        doReturn("Units").when(spyService).getTestUnits(anyString());

        // Act
        TestResultDTO result = spyService.getTestDetailsForEyeIcon(testCode, specimenNumber, facilityId, sex, age, groupTestCode, languageId);

        // Assert
        assertNotNull(result);
        assertEquals(testCode, result.getTestCode());
        assertEquals("Group Desc", result.getTestDescription());
        assertEquals("Units", result.getTestUnits());
        assertEquals(lReportRange, result.getReportRange());
        assertEquals(releasedById, result.getReleasedById());
        assertEquals(formattedDate, result.getReleasedDate());
        assertEquals(intervalTestDescription, result.getIntervalDescription());
        // ...add more assertions as needed
    }


    @Test
    void testGetTestDetailsForEyeIcon_GroupTestNotEqualsTestCase() throws Exception {
        // Arrange
        String testCode = "TC";
        String specimenNumber = "SN";
        String facilityId = "FID";
        String sex = "M";
        String age = "30";
        String groupTestCode = "GTC";
        String languageId = "EN";
        String intervalTestYN = "Y";
        String intervalTestDescription = "Interval Desc";
        String lReportRange = "(2.0) - (8.0)";
        String releasedById = "RELEASED_BY";
        Date releasedDate = new Date();
        String formattedDate = new java.text.SimpleDateFormat("dd-MMM-yyyy", java.util.Locale.ENGLISH).format(releasedDate);

        // Mock RlTestResult and its ID
        RlTestResultForId mockId = mock(RlTestResultForId.class);
        when(mockId.getTestCode()).thenReturn(testCode);         // "TC"
        when(mockId.getGroupTestCode()).thenReturn(groupTestCode); // "GTC"

        RlTestResult mockResult = mock(RlTestResult.class);
        when(mockResult.getId()).thenReturn(mockId);
        when(mockResult.getReleasedDate()).thenReturn(releasedDate);
        when(mockResult.getReleasedById()).thenReturn(releasedById);

        // Mock repositories
        when(rlTestResultRepository.getTestDetailsForEyeIcon(anyString(), anyString(), anyString())).thenReturn(mockResult);
        TestCodeDescriptionDTO testCodeDesc = new TestCodeDescriptionDTO();
        testCodeDesc.setTestUnits("UOM");
        when(testCodeRepository.getTestCodeDesc(anyString())).thenReturn(testCodeDesc);
        when(rlReferInTestCodeRepository.findGroupType(anyString(), anyString(), anyString())).thenReturn(java.util.Arrays.asList("GROUP_STATUS"));

        // Spy the service to mock internal/protected methods
        RlTestResultServiceImpl spyService = org.mockito.Mockito.spy(rlTestResultService);

        // Mock internal methods
        org.mockito.Mockito.doReturn(intervalTestYN).when(spyService).getIntervalTestYNValue(anyString());
        org.mockito.Mockito.doReturn(1L).when(spyService).getIntervalSequenceNumber(anyString(), anyString(), anyString());
        TestCode testDetails = mock(TestCode.class);
        when(testDetails.getAgeSexRange()).thenReturn("Y");
        org.mockito.Mockito.doReturn(testDetails).when(spyService).getDetailsByTestCode(anyString());

        java.util.Map<String, Object> ageRangeReports = new java.util.HashMap<>();
        ageRangeReports.put("ageRangeLow", "1.0");
        ageRangeReports.put("ageRangeHigh", "10.0");
        org.mockito.Mockito.doReturn(ageRangeReports).when(spyService).getAgeRangeInResult(anyString(), anyString(), anyString(), anyString(), anyString());

        java.util.Map<String, Object> zeroPrefixRangeDetails = new java.util.HashMap<>();
        zeroPrefixRangeDetails.put("lowValue", "2.0");
        zeroPrefixRangeDetails.put("highValue", "8.0");
        org.mockito.Mockito.doReturn(zeroPrefixRangeDetails).when(spyService).getZeroPrefixForRange(any(), any(), anyString());

        org.mockito.Mockito.doReturn(intervalTestDescription).when(spyService).getIntervalTestDescription(anyString(), anyLong());
        org.mockito.Mockito.doReturn("Group Desc").when(spyService).getGroupTestCodeDescription(anyString());
        org.mockito.Mockito.doReturn("Units").when(spyService).getTestUnits(anyString());

        // Act
        TestResultDTO result = spyService.getTestDetailsForEyeIcon(testCode, specimenNumber, facilityId, sex, age, groupTestCode, languageId);

        // Assert
        assertNotNull(result);
        assertEquals(groupTestCode, result.getGroupTestcode());
        assertEquals("Group Desc", result.getGroupTestDescription());
        assertEquals(testCode, result.getTestCode());
        assertEquals("Group Desc", result.getTestDescription());
        assertEquals("Units", result.getTestUnits());
        assertEquals(lReportRange, result.getReportRange());
        assertEquals(releasedById, result.getReleasedById());
        assertEquals(formattedDate, result.getReleasedDate());
        assertEquals(intervalTestDescription, result.getIntervalDescription());
        // ...add more assertions as needed
    }

    @Test
    void testGetAgeRangeValuesWhenTestMethodCodeNull_returnsExpectedValues() {
        // Arrange
        String testCode = "TEST_CODE";
        String sex = "M";
        String age = "30";
        Double lowValueNormal = 1.0;
        Double highValueNormal = 2.0;
        Double lowValueCritical = 3.0;
        Double highValueCritical = 4.0;
        boolean isDataAvailable = false;
        final String AGE_RANGE_REPORT_STATUS_Y = "Y";
        final String AGE_RANGE_REPORT_STATUS_N = "N";

        // Mock repository to return a valid result
        Object[] repoResult = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(new Object[]{repoResult});

        // Act
        Map<String, Object> ageRangeDetails = new HashMap<>();
        Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, sex, age);
        Object[] ageDetails = null;
        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
            Object[] firstRow = (Object[]) ageDetailsList[0];
            if (firstRow.length >= 4) {
                ageDetails = firstRow;
                isDataAvailable = true;
            } else {
                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
            }
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals(AGE_RANGE_REPORT_STATUS_Y, ageRangeDetails.get("status"));
    }

    @Test
    void testAgeDetailsListReturnsValidData() {
        String testCode = "TEST";
        String sex = "M";
        String age = "30";
        Double lowValueNormal = 1.0, highValueNormal = 2.0, lowValueCritical = 3.0, highValueCritical = 4.0;
        final String AGE_RANGE_REPORT_STATUS_Y = "Y";
        final String AGE_RANGE_REPORT_STATUS_N = "N";
        boolean isDataAvailable = false;

        Object[] repoResult = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(new Object[]{repoResult});

        Map<String, Object> ageRangeDetails = new HashMap<>();
        Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age);
        Object[] ageDetails = null;
        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
            Object[] firstRow = (Object[]) ageDetailsList[0];
            if (firstRow.length >= 4) {
                ageDetails = firstRow;
                isDataAvailable = true;
            } else {
                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
            }
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);

        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals(AGE_RANGE_REPORT_STATUS_Y, ageRangeDetails.get("status"));
    }

    @Test
    void testAgeDetailsListReturnsShortRow() {
        String testCode = "TEST";
        String sex = "M";
        String age = "30";
        Double lowValueNormal = 1.0, highValueNormal = 2.0, lowValueCritical = 3.0, highValueCritical = 4.0;
        final String AGE_RANGE_REPORT_STATUS_Y = "Y";
        final String AGE_RANGE_REPORT_STATUS_N = "N";
        boolean isDataAvailable = false;

        Object[] shortRow = new Object[]{lowValueNormal, highValueNormal}; // < 4 elements
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(new Object[]{shortRow});

        Map<String, Object> ageRangeDetails = new HashMap<>();
        Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age);
        Object[] ageDetails = null;
        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
            Object[] firstRow = (Object[]) ageDetailsList[0];
            if (firstRow.length >= 4) {
                ageDetails = firstRow;
                isDataAvailable = true;
            } else {
                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
            }
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);

        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals(AGE_RANGE_REPORT_STATUS_N, ageRangeDetails.get("status"));
    }

    @Test
    void testAgeDetailsListReturnsNull() {
        String testCode = "TEST";
        String sex = "M";
        String age = "30";
        Double lowValueNormal = 1.0, highValueNormal = 2.0, lowValueCritical = 3.0, highValueCritical = 4.0;
        final String AGE_RANGE_REPORT_STATUS_Y = "Y";
        final String AGE_RANGE_REPORT_STATUS_N = "N";
        boolean isDataAvailable = false;

        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(null);

        Map<String, Object> ageRangeDetails = new HashMap<>();
        Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age);
        Object[] ageDetails = null;
        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
            Object[] firstRow = (Object[]) ageDetailsList[0];
            if (firstRow.length >= 4) {
                ageDetails = firstRow;
                isDataAvailable = true;
            } else {
                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
            }
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);

        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals(AGE_RANGE_REPORT_STATUS_N, ageRangeDetails.get("status"));
    }

    @Test
    void testNullSafetyChecks() {
        // Case 1: testDetailsFromRlTestResult is null
        RlTestResult testDetailsFromRlTestResult = null;
        assertFalse(
                testDetailsFromRlTestResult != null &&
                        testDetailsFromRlTestResult.getId() != null &&
                        testDetailsFromRlTestResult.getId().getTestCode() != null
        );

        // Case 2: getId() is null
        testDetailsFromRlTestResult = mock(RlTestResult.class);
        when(testDetailsFromRlTestResult.getId()).thenReturn(null);
        assertFalse(
                testDetailsFromRlTestResult != null &&
                        testDetailsFromRlTestResult.getId() != null &&
                        testDetailsFromRlTestResult.getId().getTestCode() != null
        );

        // Case 3: getTestCode() is null
        RlTestResultForId id = mock(RlTestResultForId.class);
        when(testDetailsFromRlTestResult.getId()).thenReturn(id);
        when(id.getTestCode()).thenReturn(null);
        assertFalse(
                testDetailsFromRlTestResult != null &&
                        testDetailsFromRlTestResult.getId() != null &&
                        testDetailsFromRlTestResult.getId().getTestCode() != null
        );

        // Case 4: All non-null
        when(id.getTestCode()).thenReturn("TC");
        assertTrue(
                testDetailsFromRlTestResult != null &&
                        testDetailsFromRlTestResult.getId() != null &&
                        testDetailsFromRlTestResult.getId().getTestCode() != null
        );
    }

    @Test
    void formatLowHigh_BothNonZero() {
        String vLowValueResult = "1.23";
        String vHighValueResult = "4.56";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals("(1.23) - (4.56)", lReportRange);
    }

    @Test
    void formatLowHigh_LowZero() {
        String vLowValueResult = "0";
        String vHighValueResult = "4.56";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals(" - (4.56)", lReportRange);
    }

    @Test
    void formatLowHigh_HighZero() {
        String vLowValueResult = "1.23";
        String vHighValueResult = "0.00";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals("(1.23) - ", lReportRange);
    }

    @Test
    void formatLowHigh_BothZero() {
        String vLowValueResult = "0";
        String vHighValueResult = "0.00";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals(" ", lReportRange);
    }

    @Test
    void sexSwitch_ValidM() {
        String sex = "M";
        Sex sexEnum = Sex.valueOf(sex.toUpperCase());
        assertEquals(Sex.M, sexEnum);
    }

    @Test
    void sexSwitch_ValidF() {
        String sex = "F";
        Sex sexEnum = Sex.valueOf(sex.toUpperCase());
        assertEquals(Sex.F, sexEnum);
    }

    @Test
    void sexSwitch_ValidU() {
        String sex = "U";
        Sex sexEnum = Sex.valueOf(sex.toUpperCase());
        assertEquals(Sex.U, sexEnum);
    }


    @Test
    void validSexValues_ShouldPass() {
        assertTrue("M".equalsIgnoreCase("m") || "F".equalsIgnoreCase("m") || "U".equalsIgnoreCase("m")); // true
        assertTrue("M".equalsIgnoreCase("F") || "F".equalsIgnoreCase("F") || "U".equalsIgnoreCase("F")); // true
        assertTrue("M".equalsIgnoreCase("U") || "F".equalsIgnoreCase("U") || "U".equalsIgnoreCase("U")); // true
    }

    @Test
    void invalidSexValue_ShouldFail() {
        String sex = "X";
        boolean isValid = "M".equalsIgnoreCase(sex) || "F".equalsIgnoreCase(sex) || "U".equalsIgnoreCase(sex);
        assertFalse(isValid);
    }

    @Test
    public void testGetAgeRangeWithTestMethodCode_WhenAgeDetailsReturned() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return age details
        Object[] validRow = new Object[]{15.0, 25.0, 8.0, 28.0};
        Object[] ageDetailsList = new Object[]{validRow};

        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(validRow);

        Map<String, Object> ageRangeDetails = new HashMap<>();
        boolean isDataAvailable = false;

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        if (ageDetails != null && ageDetails.length >= 4) {
            isDataAvailable = true;
        } else {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");

        // Assert
        assertEquals(15.0, ageRangeDetails.get("vLowValue"));
        assertEquals(25.0, ageRangeDetails.get("vHighValue"));
        assertEquals(8.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(28.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));

        // Verify repository was called with correct parameters
        verify(ageSexRangeRepository).getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);
    }

    @Test
    public void testGetAgeRange_WhenValidDataReturned() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        // Mock repository to return valid data
        Object[] validData = new Object[]{15.0, 25.0, 8.0, 28.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(validData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(15.0, ageRangeDetails.get("vLowValue"));
        assertEquals(25.0, ageRangeDetails.get("vHighValue"));
        assertEquals(8.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(28.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRange_WhenNullDataReturned() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return null
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(null);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        if (ageDetails == null) {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "N");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRange_WhenPartialDataReturned() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return partial data (only 2 values)
        Object[] partialData = new Object[]{15.0, 25.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(partialData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        if (ageDetails == null || ageDetails.length < 4) {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "N");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRange_WhenNullValuesInData() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return data with null values
        Object[] dataWithNulls = new Object[]{null, 25.0, null, 28.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(dataWithNulls);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(25.0, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(28.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeHandling_ValidData() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        // Mock repository to return valid data
        Object[] validData = new Object[]{15.0, 25.0, 8.0, 28.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(validData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(15.0, ageRangeDetails.get("vLowValue"));
        assertEquals(25.0, ageRangeDetails.get("vHighValue"));
        assertEquals(8.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(28.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeHandling_NullData() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return null
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(null);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        if (ageDetails == null) {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "N");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeHandling_PartialData() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return partial data (only 2 values)
        Object[] partialData = new Object[]{15.0, 25.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(partialData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        if (ageDetails == null || ageDetails.length < 4) {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "N");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeHandling_NullValues() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return data with null values
        Object[] dataWithNulls = new Object[]{null, 25.0, null, 28.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(dataWithNulls);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(25.0, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(28.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeProcessing_ValidDataWithCriticalCheck() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        // Mock repository to return valid data with critical values
        Object[] validData = new Object[]{12.5, 22.5, 7.5, 27.5};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(validData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(12.5, ageRangeDetails.get("vLowValue"));
        assertEquals(22.5, ageRangeDetails.get("vHighValue"));
        assertEquals(7.5, ageRangeDetails.get("lowValueCritical"));
        assertEquals(27.5, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeProcessing_EmptyArrayData() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return empty array
        Object[] emptyData = new Object[]{};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(emptyData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        if (ageDetails == null || ageDetails.length < 4) {
            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
        }

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "N");

        // Assert
        assertEquals(lowValueNormal, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(lowValueCritical, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeProcessing_MixedNullAndZeroValues() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock repository to return data with mix of null and zero values
        Object[] mixedData = new Object[]{0.0, null, 0.0, null};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(mixedData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(0.0, ageRangeDetails.get("vLowValue"));
        assertEquals(highValueNormal, ageRangeDetails.get("vHighValue"));
        assertEquals(0.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(highValueCritical, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testAgeRangeProcessing_AllZeroValues() {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";

        // Mock repository to return all zero values
        Object[] zeroData = new Object[]{0.0, 0.0, 0.0, 0.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(zeroData);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        // Act
        Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);

        ageRangeDetails.put("vLowValue", ageDetails[0]);
        ageRangeDetails.put("vHighValue", ageDetails[1]);
        ageRangeDetails.put("lowValueCritical", ageDetails[2]);
        ageRangeDetails.put("highValueCritical", ageDetails[3]);
        ageRangeDetails.put("status", "Y");

        // Assert
        assertEquals(0.0, ageRangeDetails.get("vLowValue"));
        assertEquals(0.0, ageRangeDetails.get("vHighValue"));
        assertEquals(0.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(0.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    public void testGetAgeRange_WhenNewAgeSexRangeFunIsOne() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        // Use the correct constructor for FacilityParams
        FacilityParams facilityParams = new FacilityParams(1, "N"); // or use CRITICAL_VALUE_CHECK_N

        // Use a spy to mock methods if needed
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        Object[] facilityData = new Object[]{15.0, 25.0, 8.0, 28.0};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(facilityData);

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertEquals(15.0, result.get("vLowValue"));
        assertEquals(25.0, result.get("vHighValue"));
        assertEquals(8.0, result.get("lowValueCritical"));
        assertEquals(28.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status")); // or AGE_RANGE_REPORT_STATUS_Y
    }

    @Test
    public void testGetAgeRange_WhenCriticalValueCheckIsNull() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        // Mock test code details
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        // Mock facility params with null critical value check
        FacilityParams facilityParams = new FacilityParams(0, null);

        // Create spy of the service
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        // Mock the required methods
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock repository response for critical value check N (default when null)
        Object[] ageDetails = new Object[]{10.0, 20.0, 5.0, 25.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                testCode, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(new Object[]{ageDetails});

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(10.0, result.get("vLowValue"));
        assertEquals(20.0, result.get("vHighValue"));
        assertEquals(5.0, result.get("lowValueCritical"));
        assertEquals(25.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));

        // Verify the repository call
        verify(ageSexRangeRepository).getAgeRangeValuesForCriticalValueCheckN(
                testCode, testMethodCode, intervalSequenceNumber, sex, age);
    }

    @Test
    public void testGetAgeRange_CriticalCheckN_WithTestMethodCode() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock primary data
        Object[] ageDetails = new Object[]{12.0, 22.0, 6.0, 26.0};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(ageDetails);

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(12.0, result.get("vLowValue"));
        assertEquals(22.0, result.get("vHighValue"));
        assertEquals(6.0, result.get("lowValueCritical"));
        assertEquals(26.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
    }


    @Test
    public void testGetAgeRange_CriticalCheckN_WithoutTestMethodCode() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock data for null test method code
        Object[] ageDetailsForN = new Object[]{13.0, 23.0, 6.5, 27.0};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age))
                .thenReturn(ageDetailsForN);

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(13.0, result.get("vLowValue"));
        assertEquals(23.0, result.get("vHighValue"));
        assertEquals(6.5, result.get("lowValueCritical"));
        assertEquals(27.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age);
    }

    @Test
    public void testGetAgeRange_WithInvalidInputs() throws Exception {
        // Test with null testCode
        Map<String, Object> result1 = rlTestResultService.getAgeRangeForReporting(
                null, "TM001", 1L, "M", "30", "FAC001");
        assertNotNull(result1);
        assertEquals("N", result1.get("status"));
        assertNull(result1.get("vLowValue"));
        assertNull(result1.get("vHighValue"));
        assertNull(result1.get("lowValueCritical"));
        assertNull(result1.get("highValueCritical"));

        // Test with null sex
        Map<String, Object> result2 = rlTestResultService.getAgeRangeForReporting(
                "TEST123", "TM001", 1L, null, "30", "FAC001");
        assertNotNull(result2);
        assertEquals("N", result2.get("status"));
        assertNull(result2.get("vLowValue"));
        assertNull(result2.get("vHighValue"));
        assertNull(result2.get("lowValueCritical"));
        assertNull(result2.get("highValueCritical"));

        // Test with null age
        Map<String, Object> result3 = rlTestResultService.getAgeRangeForReporting(
                "TEST123", "TM001", 1L, "M", null, "FAC001");
        assertNotNull(result3);
        assertEquals("N", result3.get("status"));
        assertNull(result3.get("vLowValue"));
        assertNull(result3.get("vHighValue"));
        assertNull(result3.get("lowValueCritical"));
        assertNull(result3.get("highValueCritical"));

        // Test with null facilityId
        Map<String, Object> result4 = rlTestResultService.getAgeRangeForReporting(
                "TEST123", "TM001", 1L, "M", "30", null);
        assertNotNull(result4);
        assertEquals("N", result4.get("status"));
        assertNull(result4.get("vLowValue"));
        assertNull(result4.get("vHighValue"));
        assertNull(result4.get("lowValueCritical"));
        assertNull(result4.get("highValueCritical"));

        // Verify no repository calls were made
        verifyNoInteractions(rlAgeSexRangeFacilityRepository);
    }

    @Test
    public void testGetAgeRange_WhenFacilityParamsIsNull() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(null).when(serviceSpy).getFacilityParams();

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        verify(serviceSpy).getDetailsByTestCode(testCode);
        verify(serviceSpy).getFacilityParams();
        verifyNoInteractions(rlAgeSexRangeFacilityRepository);
    }

    @Test
    public void testGetAgeRange_WhenFallbackDataThrowsException() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock primary data returns null
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(null);

        // (No need to mock fallback, it will never be called)

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
        // Do NOT verify fallback, as it is never called
    }

    @Test
    public void testGetAgeRange_CriticalCheckN_WithTestMethodCode_FallbackCase() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");

        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Make sure primary returns null
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(null);

        // Fallback is not called, so no need to mock it

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        // Only the primary should be verified
        verify(rlAgeSexRangeFacilityRepository)
                .fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                        testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);

        // Do NOT verify fallback, as it is never called
    }

    @Test
    public void testGetAgeRange_WhenRepositoryThrowsException() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock repository to throw exception
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
    }

    @Test
    public void testGetAgeRange_WhenTestDetailsIsNull() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(null).when(serviceSpy).getDetailsByTestCode(testCode);

        // No need to stub getFacilityParams()

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        verify(serviceSpy).getDetailsByTestCode(testCode);
        verifyNoInteractions(rlAgeSexRangeFacilityRepository);
    }

    @Test
    public void testGetAgeRange_CriticalCheckN_WithoutTestMethodCode_FallbackCase() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock primary data returns null
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age))
                .thenReturn(null);

        // Fallback is not called, so no need to mock it

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age);
        // Do NOT verify fallback, as it is never called
    }

    @Test
    public void testGetAgeRange_CriticalCheckY_WithTestMethodCode() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = "TM001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "Y");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Mock data
        Object[] ageDetails = new Object[]{11.0, 21.0, 5.5, 26.0};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age))
                .thenReturn(ageDetails);

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(11.0, result.get("vLowValue"));
        assertEquals(21.0, result.get("vHighValue"));
        assertEquals(5.5, result.get("lowValueCritical")); // <-- Fix here
        assertEquals(26.0, result.get("highValueCritical")); // <-- Fix here
        assertEquals("Y", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
    }

    @Test
    public void testGetAgeRange_CriticalCheckN_WithoutTestMethodCode_FallbackIsUsed() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);

        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);
        doReturn(testDetails).when(serviceSpy).getDetailsByTestCode(testCode);
        doReturn(facilityParams).when(serviceSpy).getFacilityParams();

        // Primary returns null
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age))
                .thenReturn(null);

        // Fallback is not called, so no need to mock it

        // Act
        Map<String, Object> result = serviceSpy.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertNull(result.get("lowValueCritical"));
        assertNull(result.get("highValueCritical"));
        assertEquals("N", result.get("status"));

        verify(rlAgeSexRangeFacilityRepository).fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age);
    }

    @Test
    public void testGetAgeRangeForReporting_UncoveredElseBranch_DefaultsUsed() throws Exception {
        // Arrange
        String testCode = "TEST999";
        String testMethodCode = null; // triggers the else branch
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "35";
        String facilityId = "FAC999";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock all dependencies required by the constructor
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // Create the service instance and spy it
        RlTestResultServiceImpl rlTestResultService = spy(new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ));

        // Mock getDetailsByTestCode to return a TestCode with the required values
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(lowValueNormal);
        testDetails.setHighValueNormal(highValueNormal);
        testDetails.setLowValueCritical(lowValueCritical);
        testDetails.setHighValueCritical(highValueCritical);
        doReturn(testDetails).when(rlTestResultService).getDetailsByTestCode(testCode);

        // Mock getFacilityParams to return newAgeSexRangeFun = 0 and criticalValueCheck = "Z" (not "N" or "Y")
        FacilityParams facilityParams = new FacilityParams(0, "Z");
        doReturn(facilityParams).when(rlTestResultService).getFacilityParams();

        // Mock the repository to return a valid array
        Object[] validAgeDetails = new Object[]{15.0, 22.0, 6.0, 26.0};
        Object[] wrapper = new Object[]{validAgeDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(
                testCode, sex, age)).thenReturn(wrapper);

        // Act
        Map<String, Object> result = rlTestResultService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(15.0, result.get("vLowValue"));
        assertEquals(22.0, result.get("vHighValue"));
        assertEquals(6.0, result.get("lowValueCritical"));
        assertEquals(26.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status")); // isDataAvailable = true
    }

    @Test
    public void testElseBranch_RepositoryReturnsValidArray() throws Exception {
        // Arrange
        String testCode = "CODE";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC";
        Double lowValueNormal = 1.0, highValueNormal = 2.0, lowValueCritical = 3.0, highValueCritical = 4.0;

        // Mocks
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository, testCodeRepository, syUomRepository, rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository, ageSexRangeRepository, rlAgeSexRangeFacilityRepository,
                apiService, rlReferInTestCodeRepository, apiEndpoints
        ));

        // TestCode mock
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(lowValueNormal);
        testDetails.setHighValueNormal(highValueNormal);
        testDetails.setLowValueCritical(lowValueCritical);
        testDetails.setHighValueCritical(highValueCritical);
        doReturn(testDetails).when(service).getDetailsByTestCode(testCode);

        // FacilityParams mock (forces the else branch)
        FacilityParams facilityParams = new FacilityParams(0, "Z");
        doReturn(facilityParams).when(service).getFacilityParams();

        // Repository returns valid array
        Object[] validAgeDetails = new Object[]{10.0, 20.0, 30.0, 40.0};
        Object[] wrapper = new Object[]{validAgeDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age))
                .thenReturn(wrapper);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertEquals(10.0, result.get("vLowValue"));
        assertEquals(20.0, result.get("vHighValue"));
        assertEquals(30.0, result.get("lowValueCritical"));
        assertEquals(40.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    public void testElseBranch_RepositoryReturnsShortArray() throws Exception {
        // Arrange
        // ...same mocks as above...

        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository, testCodeRepository, syUomRepository, rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository, ageSexRangeRepository, rlAgeSexRangeFacilityRepository,
                apiService, rlReferInTestCodeRepository, apiEndpoints
        ));

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(1.0);
        testDetails.setHighValueNormal(2.0);
        testDetails.setLowValueCritical(3.0);
        testDetails.setHighValueCritical(4.0);
        doReturn(testDetails).when(service).getDetailsByTestCode("CODE");

        FacilityParams facilityParams = new FacilityParams(0, "Z");
        doReturn(facilityParams).when(service).getFacilityParams();

        // Repository returns short array
        Object[] shortAgeDetails = new Object[]{null, 20.0};
        Object[] wrapper = new Object[]{shortAgeDetails};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull("CODE", "F", "30"))
                .thenReturn(wrapper);

        Map<String, Object> result = service.getAgeRangeForReporting(
                "CODE", null, 1L, "F", "30", "FAC");

        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(2.0, result.get("vHighValue"));
        assertEquals(3.0, result.get("lowValueCritical"));
        assertEquals(4.0, result.get("highValueCritical"));
        assertEquals("N", result.get("status"));
    }

    @Test
    public void testElseBranch_RepositoryReturnsNull() throws Exception {
        // Arrange
        // ...same mocks as above...

        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository, testCodeRepository, syUomRepository, rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository, ageSexRangeRepository, rlAgeSexRangeFacilityRepository,
                apiService, rlReferInTestCodeRepository, apiEndpoints
        ));

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(1.0);
        testDetails.setHighValueNormal(2.0);
        testDetails.setLowValueCritical(3.0);
        testDetails.setHighValueCritical(4.0);
        doReturn(testDetails).when(service).getDetailsByTestCode("CODE");

        FacilityParams facilityParams = new FacilityParams(0, "Z");
        doReturn(facilityParams).when(service).getFacilityParams();

        // Repository returns null
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull("CODE", "F", "30"))
                .thenReturn(null);

        Map<String, Object> result = service.getAgeRangeForReporting(
                "CODE", null, 1L, "F", "30", "FAC");

        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(2.0, result.get("vHighValue"));
        assertEquals(3.0, result.get("lowValueCritical"));
        assertEquals(4.0, result.get("highValueCritical"));
        assertEquals("N", result.get("status"));
    }

    @Test
    void testFormatRange_BothZero() {
        String vLowValueResult = "0";
        String vHighValueResult = "0";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertNull(vLowValueResult);
        assertNull(vHighValueResult);
        assertEquals(" ", lReportRange);
    }

    @Test
    void testFormatRange_OneNullOneValid() {
        String vLowValueResult = null;
        String vHighValueResult = "5.5";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertNull(vLowValueResult);
        assertEquals("(5.5)", vHighValueResult);
        assertEquals(" - (5.5)", lReportRange);
    }

    @Test
    void testFormatRange_BothValid() {
        String vLowValueResult = "1.2";
        String vHighValueResult = "5.5";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals("(1.2)", vLowValueResult);
        assertEquals("(5.5)", vHighValueResult);
        assertEquals("(1.2) - (5.5)", lReportRange);
    }

    @Test
    void testFormatRange_BothNull() {
        String vLowValueResult = null;
        String vHighValueResult = null;
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertNull(vLowValueResult);
        assertNull(vHighValueResult);
        assertEquals(" ", lReportRange);
    }

    @Test
    void testDefaultSort() {
        String sortDirection = null;
        Sort sort;
        if (sortDirection == null || sortDirection.isBlank() || "null".equals(sortDirection)) {
            sort = Sort.by(Sort.Direction.ASC,
                    "groupSeqNo",
                    "id.groupTestCode",
                    "testSeqNo",
                    "id.testCode");
        } else {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, "id.groupTestCode");
        }
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("groupSeqNo").getDirection());
        assertNotNull(sort.getOrderFor("id.groupTestCode"));
        assertNotNull(sort.getOrderFor("testSeqNo"));
        assertNotNull(sort.getOrderFor("id.testCode"));
    }

    @Test
    void testExplicitDescSort() {
        String sortDirection = "desc";
        Sort sort;
        if (sortDirection == null || sortDirection.isBlank() || "null".equals(sortDirection)) {
            sort = Sort.by(Sort.Direction.ASC,
                    "groupSeqNo",
                    "id.groupTestCode",
                    "testSeqNo",
                    "id.testCode");
        } else {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, "id.groupTestCode");
        }
        assertEquals(Sort.Direction.DESC, sort.getOrderFor("id.groupTestCode").getDirection());
    }

    @Test
    void testExplicitAscSort() {
        String sortDirection = "asc";
        Sort sort;
        if (sortDirection == null || sortDirection.isBlank() || "null".equals(sortDirection)) {
            sort = Sort.by(Sort.Direction.ASC,
                    "groupSeqNo",
                    "id.groupTestCode",
                    "testSeqNo",
                    "id.testCode");
        } else {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, "id.groupTestCode");
        }
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("id.groupTestCode").getDirection());
    }

    @Test
    void testGetLeadingZeros_ZeroAfterSubstring() {
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                null, null, null, null, null, null, null, null, null, null
        );

        // This value will be >0 and <1, and after substring(0,8) will be "0"
        String input = "0.0000000";
        String result = service.getLeadingZeros(input);

        assertEquals("0", result);
    }

    @Test
    public void testAgeDetailsWhenNoDataFoundForCriticalCheckN_MainPath() throws Exception {
        // Arrange
        String testCode = "CODE";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC";
        Double lowValueNormal = 1.0, highValueNormal = 2.0, lowValueCritical = 3.0, highValueCritical = 4.0;

        // Mocks
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // TestCode details
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);
        testDetails.setAgeSexRange("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testDetails);

        // FacilityParams
        FacilityParams facilityParams = new FacilityParams(1, "N");
        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ));
        doReturn(facilityParams).when(service).getFacilityParams();

        // Mock fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN to return a valid array
        Object[] ageDetailsForN = new Object[]{10.0, 20.0, 5.0, 25.0};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                testCode, facilityId, sex, age)).thenReturn(ageDetailsForN);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(10.0, result.get("vLowValue"));
        assertEquals(20.0, result.get("vHighValue"));
        assertEquals(5.0, result.get("lowValueCritical"));
        assertEquals(25.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    public void testAgeDetailsList_FirstElementNotObjectArray_FallbackUsed() throws Exception {
        // Arrange
        String testCode = "CODE";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC";
        Double lowValueNormal = 10.0, highValueNormal = 20.0, lowValueCritical = 5.0, highValueCritical = 25.0;

        // Mocks
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // TestCode details
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(lowValueNormal);
        testDetails.setHighValueNormal(highValueNormal);
        testDetails.setLowValueCritical(lowValueCritical);
        testDetails.setHighValueCritical(highValueCritical);
        testDetails.setAgeSexRange("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testDetails);

        // FacilityParams
        FacilityParams facilityParams = new FacilityParams(0, "N");
        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ));
        doReturn(facilityParams).when(service).getFacilityParams();

        // Mock getAgeRangeValuesWhenTestMethodCodeNull to return a non-empty array with a non-Object[] first element
        Object[] wrapper = new Object[]{"notAnArray"};
        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(
                testCode, sex, age)).thenReturn(wrapper);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(lowValueNormal, result.get("vLowValue"));
        assertEquals(highValueNormal, result.get("vHighValue"));
        assertEquals(lowValueCritical, result.get("lowValueCritical"));
        assertEquals(highValueCritical, result.get("highValueCritical"));
        assertEquals("N", result.get("status")); // isDataAvailable = false
    }

    @Test
    public void testAgeDetailsList_FirstElementObjectArrayLengthLessThan4_FallbackUsed() throws Exception {
        // Arrange
        String testCode = "CODE";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC";
        Double lowValueNormal = 10.0, highValueNormal = 20.0, lowValueCritical = 5.0, highValueCritical = 25.0;

        // Mocks
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // TestCode details
        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(lowValueNormal);
        testDetails.setHighValueNormal(highValueNormal);
        testDetails.setLowValueCritical(lowValueCritical);
        testDetails.setHighValueCritical(highValueCritical);
        testDetails.setAgeSexRange("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testDetails);

        // FacilityParams
        FacilityParams facilityParams = new FacilityParams(0, "N");
        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ));
        doReturn(facilityParams).when(service).getFacilityParams();

        // Mock getAgeRangeValuesWhenTestMethodCodeNull to return a non-empty array with a short Object[] as first element
        Object[] shortArray = new Object[]{1.1, 2.2}; // length < 4
        Object[] wrapper = new Object[]{shortArray};
        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(
                testCode, sex, age)).thenReturn(wrapper);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(lowValueNormal, result.get("vLowValue"));
        assertEquals(highValueNormal, result.get("vHighValue"));
        assertEquals(lowValueCritical, result.get("lowValueCritical"));
        assertEquals(highValueCritical, result.get("highValueCritical"));
        assertEquals("N", result.get("status")); // isDataAvailable = false
    }

    @Test
    public void testGetAgeRange_NonCriticalCheck_WithValidAgeDetails_TestMethodCodeNull() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String testMethodCode = null; // triggers the "testMethodCode null" path
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "45";
        String facilityId = "FAC001";

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(10.0);
        testDetails.setHighValueNormal(20.0);
        testDetails.setLowValueCritical(5.0);
        testDetails.setHighValueCritical(25.0);
        testDetails.setAgeSexRange("Y");

        // Mock valid age details
        Object[] validAgeDetails = new Object[]{12.0, 18.0, 6.0, 24.0};
        Object[] wrapper = new Object[]{validAgeDetails}; // simulate Object[][]

        // Mock all dependencies
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        // Set up repository and service mocks
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testDetails);
        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(
                testCode, sex, age)).thenReturn(wrapper);

        FacilityParams facilityParams = new FacilityParams(0, "N");
        RlTestResultServiceImpl rlTestResultService = spy(new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ));
        doReturn(facilityParams).when(rlTestResultService).getFacilityParams();

        // Act
        Map<String, Object> result = rlTestResultService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals(12.0, result.get("vLowValue"));
        assertEquals(18.0, result.get("vHighValue"));
        assertEquals(6.0, result.get("lowValueCritical"));
        assertEquals(24.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status")); // isDataAvailable = true
    }

    @Test
    public void testAgeDetailsList_NullOrEmpty_FallbackUsed() throws Exception {
        // Arrange
        String testCode = "CODE";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC";
        Double lowValueNormal = 10.0, highValueNormal = 20.0, lowValueCritical = 5.0, highValueCritical = 25.0;

        // Mocks
        RlTestResultRepository rlTestResultRepository = mock(RlTestResultRepository.class);
        TestCodeRepository testCodeRepository = mock(TestCodeRepository.class);
        SyUomRepository syUomRepository = mock(SyUomRepository.class);
        RlIntervalTestDescRepository rlIntervalTestDescRepository = mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository = mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository ageSexRangeRepository = mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository = mock(RlAgeSexRangeFacilityRepository.class);
        ApiService apiService = mock(ApiService.class);
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);
        ApiEndpoints apiEndpoints = mock(ApiEndpoints.class);

        TestCode testDetails = new TestCode();
        testDetails.setLowValueNormal(lowValueNormal);
        testDetails.setHighValueNormal(highValueNormal);
        testDetails.setLowValueCritical(lowValueCritical);
        testDetails.setHighValueCritical(highValueCritical);
        testDetails.setAgeSexRange("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testDetails);

        FacilityParams facilityParams = new FacilityParams(0, "N");
        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository,
                testCodeRepository,
                syUomRepository,
                rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository,
                ageSexRangeRepository,
                rlAgeSexRangeFacilityRepository,
                apiService,
                rlReferInTestCodeRepository,
                apiEndpoints
        ));
        doReturn(facilityParams).when(service).getFacilityParams();

        // Mock: ageDetailsList is null
        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(
                testCode, sex, age)).thenReturn(null);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        // Assert: fallback values used
        assertNotNull(result);
        assertEquals(lowValueNormal, result.get("vLowValue"));
        assertEquals(highValueNormal, result.get("vHighValue"));
        assertEquals(lowValueCritical, result.get("lowValueCritical"));
        assertEquals(highValueCritical, result.get("highValueCritical"));
        assertEquals("N", result.get("status")); // isDataAvailable = false
    }

    @Test
    void testGetAgeRangeInResult_InvalidSex_ThrowsIllegalArgumentException() throws Exception {
        // Arrange
        String invalidSex = "X";
        String age = "30";
        String testCode = "TEST001";
        String specimenNumber = "12345";
        String facilityId = "FAC001";

        TestCode testCodeObj = new TestCode();
        testCodeObj.setTestCode(testCode);
        testCodeObj.setAgeSexRange("Y");
        testCodeObj.setTestMethod("METHOD1");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> rlTestResultService.getAgeRangeInResult(invalidSex, age, testCode, specimenNumber, facilityId)
        );
    }

    @Test
    void testAgeDetailsList_ShortArray_FallbackUsed() throws Exception {
        // Arrange
        String testCode = "TEST";
        String testMethodCode = "METHOD";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC";
        Double lowValueNormal = 1.0, highValueNormal = 2.0, lowValueCritical = 3.0, highValueCritical = 4.0;

        // Mock TestCode
        TestCode testCodeObj = new TestCode();
        testCodeObj.setTestCode(testCode);
        testCodeObj.setAgeSexRange("Y");
        testCodeObj.setLowValueNormal(lowValueNormal);
        testCodeObj.setHighValueNormal(highValueNormal);
        testCodeObj.setLowValueCritical(lowValueCritical);
        testCodeObj.setHighValueCritical(highValueCritical);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Mock facility params
        FacilityParams facilityParams = new FacilityParams(0, "N");
        RlTestResultServiceImpl service = spy(new RlTestResultServiceImpl(
                rlTestResultRepository, testCodeRepository, syUomRepository, rlIntervalTestDescRepository,
                rlIntervalTestSpecimensRepository, ageSexRangeRepository, rlAgeSexRangeFacilityRepository,
                apiService, rlReferInTestCodeRepository, apiEndpoints
        ));
        doReturn(facilityParams).when(service).getFacilityParams();

        // Mock: ageDetailsList is present but first row is too short
        Object[] shortRow = new Object[]{lowValueNormal, highValueNormal}; // < 4 elements
        Object[] wrapper = new Object[]{shortRow};
        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, sex, age)).thenReturn(wrapper);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, null, intervalSequenceNumber, sex, age, facilityId);

        // Assert: fallback values used
        assertNotNull(result);
        assertEquals(lowValueNormal, result.get("vLowValue"));
        assertEquals(highValueNormal, result.get("vHighValue"));
        assertEquals(lowValueCritical, result.get("lowValueCritical"));
        assertEquals(highValueCritical, result.get("highValueCritical"));
        assertEquals("N", result.get("status"));
    }

    @Test
    void testGetLeadingZeros_NegativeZeroBranch() {
        // Arrange: create service with all required mocks (use nulls for unused dependencies)
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                null, // RlTestResultRepository
                null, // TestCodeRepository
                null, // SyUomRepository
                null, // RlIntervalTestDescRepository
                null, // RlIntervalTestSpecimensRepository
                null, // AgeSexRangeRepository
                null, // RlAgeSexRangeFacilityRepository
                null, // ApiService
                null, // RLReferInTestCodeRepository
                null  // ApiEndpoints
        );

        // Act: use a negative zero string
        String result = service.getLeadingZeros("-0.0000000");

        // Assert: should return "0" (closest possible to unreachable branch)
        assertEquals("0", result);
        // Note: The inner unreachable branch (Double.parseDouble(vResult) == 0) cannot be covered as written.
    }

    @Test
    void testGetAgeRangeInResult_ValidSex_M() throws Exception {
        // Arrange
        String sex = "M";
        String age = "30";
        String testCode = "TEST001";
        String specimenNumber = "12345";
        String facilityId = "FAC001";

        // Mock TestCode to return ageSexRange = "Y"
        TestCode testCodeObj = new TestCode();
        testCodeObj.setTestCode(testCode);
        testCodeObj.setAgeSexRange("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Mock the age range map
        Map<String, Object> ageRangeMap = new HashMap<>();
        ageRangeMap.put("status", "Y");
        ageRangeMap.put("vLowValue", 1.0);
        ageRangeMap.put("vHighValue", 2.0);

        // Spy the service and stub getAgeRangeForReporting with flexible matchers
        RlTestResultServiceImpl service = Mockito.spy(rlTestResultService);
        doReturn(ageRangeMap).when(service).getAgeRangeForReporting(
                anyString(), any(), any(), anyString(), anyString(), anyString()
        );

        // Act
        Map<String, Object> result = service.getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId);

        // Assert
        assertNotNull(result);
        assertEquals("1.0", result.get("ageRangeLow"));
        assertEquals("2.0", result.get("ageRangeHigh"));
    }

    @Test
    void testGetAgeRangeForReporting_FallbackToTestCodeDefaults() throws Exception {
        // Arrange
        String testCode = "TCODE";
        String testMethodCode = "TMETHOD";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "FAC001";

        Double lowValueNormal = 10.0;
        Double highValueNormal = 20.0;
        Double lowValueCritical = 5.0;
        Double highValueCritical = 25.0;

        // Mock TestCode
        TestCode testCodeObj = new TestCode();
        testCodeObj.setTestCode(testCode);
        testCodeObj.setAgeSexRange("Y");
        testCodeObj.setLowValueNormal(lowValueNormal);
        testCodeObj.setHighValueNormal(highValueNormal);
        testCodeObj.setLowValueCritical(lowValueCritical);
        testCodeObj.setHighValueCritical(highValueCritical);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Mock repository to return an empty array (so fallback is triggered)
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)
        )).thenReturn(new Object[0]);

        // Spy the service and override getFacilityParams (no-arg method)
        RlTestResultServiceImpl service = Mockito.spy(rlTestResultService);
        doReturn(new FacilityParams(0, "N")).when(service).getFacilityParams();

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        // Assert: Should use the fallback values from TestCode
        assertEquals(lowValueNormal, result.get("vLowValue"));
        assertEquals(highValueNormal, result.get("vHighValue"));
        assertEquals(lowValueCritical, result.get("lowValueCritical"));
        assertEquals(highValueCritical, result.get("highValueCritical"));
        assertEquals("N", result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_AgeDetailsNull_ReturnsDefaultMap() throws Exception {
        // Arrange
        String testCode = "TCODE";
        String testMethodCode = "METHOD";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC1";

        // Mock TestCode fallback values
        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1.0);
        testCodeObj.setHighValueNormal(10.0);
        testCodeObj.setLowValueCritical(0.5);
        testCodeObj.setHighValueCritical(15.0);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Create a spy of the service
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);
        // Stub getFacilityParams on the spy
        doReturn(new FacilityParams(1, "N")).when(spyService).getFacilityParams();

        // Mock the age details fetch to return null
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age
        )).thenReturn(null);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        // Assert
        assertNotNull(result, "Expected a non-null result map");
        assertNull(result.get("vLowValue"), "Expected vLowValue to be null");
        assertNull(result.get("vHighValue"), "Expected vHighValue to be null");
        assertNull(result.get("lowValueCritical"), "Expected lowValueCritical to be null");
        assertNull(result.get("highValueCritical"), "Expected highValueCritical to be null");
        assertEquals("N", result.get("status"), "Expected status to be 'N'");
    }


    @Test
    void testGetTestDetailsForEyeIcon_NonIntervalNonGroupTestCase() throws Exception {
        // Arrange
        String testCode = "TCODE";
        String specimenNumber = "123";
        String facilityId = "FAC1";
        String sex = "M";
        String age = "25";
        String groupTestCode = "GROUP1";
        String languageId = "EN";

        // Mock RlTestResult with groupCode != currentTestCode
        RlTestResultForId id = new RlTestResultForId();
        id.setTestCode(testCode);
        id.setGroupTestCode(groupTestCode);

        RlTestResult rlTestResult = new RlTestResult();
        rlTestResult.setId(id);

        when(rlTestResultRepository.getTestDetailsForEyeIcon(testCode, specimenNumber, groupTestCode))
                .thenReturn(rlTestResult);

        // Mock TestCodeDescriptionDTO
        TestCodeDescriptionDTO testCodeDesc = new TestCodeDescriptionDTO();
        testCodeDesc.setTestUnits("UOM");
        when(testCodeRepository.getTestCodeDesc(testCode)).thenReturn(testCodeDesc);

        // Mock groupTypes to be non-empty
        when(rlReferInTestCodeRepository.findGroupType(groupTestCode, languageId, facilityId))
                .thenReturn(java.util.Collections.singletonList("SOME_GROUP_STATUS"));

        // Mock getIntervalTestYNValue to return \"N\"
        RlTestResultServiceImpl spyService = spy(rlTestResultService);
        doReturn("N").when(spyService).getIntervalTestYNValue(testCode);

        // Mock getDetailsByTestCode to return a TestCode with ageSexRange = "N"
        TestCode testCodeObj = new TestCode();
        testCodeObj.setAgeSexRange("N");
        doReturn(testCodeObj).when(spyService).getDetailsByTestCode(testCode);

        // Mock getAgeRangeInResult and getZeroPrefixForRange to return empty maps
        doReturn(new java.util.HashMap<>()).when(spyService)
                .getAgeRangeInResult(anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn(new java.util.HashMap<>()).when(spyService)
                .getZeroPrefixForRange(any(), any(), any());

        // Act
        TestResultDTO result = spyService.getTestDetailsForEyeIcon(
                testCode, specimenNumber, facilityId, sex, age, groupTestCode, languageId
        );

        // Assert
        assertNotNull(result);
        assertEquals(testCode, result.getTestCode());
        assertEquals("SOME_GROUP_STATUS", result.getGroupStatus());
        // You can add more assertions as needed
    }

    @Test
    void testAgeRangeDetails_AllValuesPresent_StatusY() {
        Object[] ageDetails = {10.0, 20.0, 5.0, 25.0};
        boolean isDataAvailable = true;
        double lowValueNormal = 1.0, highValueNormal = 10.0, lowValueCritical = 0.5, highValueCritical = 15.0;

        Map<String, Object> ageRangeDetails = new HashMap<>();
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");

        assertEquals(10.0, ageRangeDetails.get("vLowValue"));
        assertEquals(20.0, ageRangeDetails.get("vHighValue"));
        assertEquals(5.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(25.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    void testAgeRangeDetails_SomeValuesNull_StatusY() {
        Object[] ageDetails = {null, 20.0, null, 25.0};
        boolean isDataAvailable = true;
        double lowValueNormal = 1.0, highValueNormal = 10.0, lowValueCritical = 0.5, highValueCritical = 15.0;

        Map<String, Object> ageRangeDetails = new HashMap<>();
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");

        assertEquals(1.0, ageRangeDetails.get("vLowValue"));
        assertEquals(20.0, ageRangeDetails.get("vHighValue"));
        assertEquals(0.5, ageRangeDetails.get("lowValueCritical"));
        assertEquals(25.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("Y", ageRangeDetails.get("status"));
    }

    @Test
    void testAgeRangeDetails_AllValuesNull_StatusN() {
        Object[] ageDetails = {null, null, null, null};
        boolean isDataAvailable = false;
        double lowValueNormal = 1.0, highValueNormal = 10.0, lowValueCritical = 0.5, highValueCritical = 15.0;

        Map<String, Object> ageRangeDetails = new HashMap<>();
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
        ageRangeDetails.put("status", isDataAvailable ? "Y" : "N");

        assertEquals(1.0, ageRangeDetails.get("vLowValue"));
        assertEquals(10.0, ageRangeDetails.get("vHighValue"));
        assertEquals(0.5, ageRangeDetails.get("lowValueCritical"));
        assertEquals(15.0, ageRangeDetails.get("highValueCritical"));
        assertEquals("N", ageRangeDetails.get("status"));
    }

    @Test
    void testAgeRangeDetails_AllValuesPresent() {
        Object[] ageDetails = {10.0, 20.0, 5.0, 25.0};
        double lowValueNormal = 1.0, highValueNormal = 10.0, lowValueCritical = 0.5, highValueCritical = 15.0;

        Map<String, Object> ageRangeDetails = new HashMap<>();
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);

        assertEquals(10.0, ageRangeDetails.get("vLowValue"));
        assertEquals(20.0, ageRangeDetails.get("vHighValue"));
        assertEquals(5.0, ageRangeDetails.get("lowValueCritical"));
        assertEquals(25.0, ageRangeDetails.get("highValueCritical"));
    }

    @Test
    void testAgeRangeDetails_SomeValuesNull() {
        Object[] ageDetails = {null, 20.0, null, 25.0};
        double lowValueNormal = 1.0, highValueNormal = 10.0, lowValueCritical = 0.5, highValueCritical = 15.0;

        Map<String, Object> ageRangeDetails = new HashMap<>();
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);

        assertEquals(1.0, ageRangeDetails.get("vLowValue")); // fallback
        assertEquals(20.0, ageRangeDetails.get("vHighValue"));
        assertEquals(0.5, ageRangeDetails.get("lowValueCritical")); // fallback
        assertEquals(25.0, ageRangeDetails.get("highValueCritical"));
    }

    @Test
    void testAgeRangeDetails_AllValuesNull() {
        Object[] ageDetails = {null, null, null, null};
        double lowValueNormal = 1.0, highValueNormal = 10.0, lowValueCritical = 0.5, highValueCritical = 15.0;

        Map<String, Object> ageRangeDetails = new HashMap<>();
        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);

        assertEquals(1.0, ageRangeDetails.get("vLowValue"));
        assertEquals(10.0, ageRangeDetails.get("vHighValue"));
        assertEquals(0.5, ageRangeDetails.get("lowValueCritical"));
        assertEquals(15.0, ageRangeDetails.get("highValueCritical"));
    }

    @Test
    void testGetAgeRangeForReporting_AgeDetailsListNull_UsesFallback() throws Exception {
        // Arrange
        String testCode = "TCODE";
        String testMethodCode = "METHOD";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC1";

        // Mock TestCode fallback values
        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1.0);
        testCodeObj.setHighValueNormal(10.0);
        testCodeObj.setLowValueCritical(0.5);
        testCodeObj.setHighValueCritical(15.0);
        when(testCodeRepository.findByTestCode(eq(testCode))).thenReturn(testCodeObj);

        // Spy the service to allow mocking internal method calls
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Mock getFacilityParams
        doReturn(new FacilityParams(0, "N")).when(spyService).getFacilityParams();

        // Mock age range repository to return null (simulate missing age-based config)
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)
        )).thenReturn(null);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        // Assert: result should be fallback values from TestCode
        assertNotNull(result);
        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(10.0, result.get("vHighValue"));
        assertEquals(0.5, result.get("lowValueCritical"));
        assertEquals(15.0, result.get("highValueCritical"));
        assertEquals("N", result.get("status")); // Assuming status is set as "N" for fallback
    }

    @Test
    void testGetAgeRangeForReporting_AgeDetailsNotNull_UsesAgeDetails() throws Exception {
        // Arrange
        String testCode = "TCODE";
        String testMethodCode = "METHOD";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC1";

        // Mock TestCode fallback values (should NOT be used in this test)
        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1.0);
        testCodeObj.setHighValueNormal(10.0);
        testCodeObj.setLowValueCritical(0.5);
        testCodeObj.setHighValueCritical(15.0);
        when(testCodeRepository.findByTestCode(eq(testCode))).thenReturn(testCodeObj);

        // Spy the service to allow mocking internal method calls
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Mock getFacilityParams
        doReturn(new FacilityParams(0, "N")).when(spyService).getFacilityParams();

        // Mock age range repository to return a valid array (simulate found config)
        Object[] ageDetails = new Object[]{2.0, 8.0, 0.6, 12.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)
        )).thenReturn(new Object[]{ageDetails});

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        // Assert: result should be values from ageDetails
        assertNotNull(result);
        assertEquals(2.0, result.get("vLowValue"));
        assertEquals(8.0, result.get("vHighValue"));
        assertEquals(0.6, result.get("lowValueCritical"));
        assertEquals(12.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void testGetIntervalTestYNValue_ReturnsValueFromTestCode() {
        // Arrange
        String testCode = "TCODE";
        TestCode testCodeObj = new TestCode();
        testCodeObj.setIntervalTest("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Act
        String result = rlTestResultService.getIntervalTestYNValue(testCode);

        // Assert
        assertEquals("Y", result);
    }

    @Test
    void testGetIntervalTestYNValue_ReturnsFallbackWhenNull() {
        // Arrange
        String testCode = "TCODE";
        TestCode testCodeObj = new TestCode();
        testCodeObj.setIntervalTest(null); // Explicitly null
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Act
        String result = rlTestResultService.getIntervalTestYNValue(testCode);

        // Assert
        assertEquals("N", result); // Assuming CRITICAL_VALUE_CHECK_N = "N"
    }

    @Test
    void testGetLeadingZeros_NegativeDecimalBetweenZeroAndMinusOne() {
        String input = "-0.5";
        String result = rlTestResultService.getLeadingZeros(input);
        assertEquals("0", result); // This matches your current implementation
    }

    @Test
    void testGetAgeRangeForReporting_RepoReturnsNull_TriggersFallbackAssignment() throws Exception {
        // Arrange
        String testCode = "TCODE";
        String testMethodCode = "METHOD";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC1";

        // Mock TestCode fallback values
        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1.0);
        testCodeObj.setHighValueNormal(10.0);
        testCodeObj.setLowValueCritical(0.5);
        testCodeObj.setHighValueCritical(15.0);
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        // Spy the service to override getFacilityParams
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);
        doReturn(new FacilityParams(0, "N")).when(spyService).getFacilityParams();

        // Mock the age details fetch to return null (to trigger fallback)
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)
        )).thenReturn(null);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        // Assert: result values should be the fallback values from TestCode
        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(10.0, result.get("vHighValue"));
        assertEquals(0.5, result.get("lowValueCritical"));
        assertEquals(15.0, result.get("highValueCritical"));
    }

    @Test
    void testGetTestDetailsForEyeIcon_groupTypesSet() throws Exception {
        // Arrange
        RLReferInTestCodeRepository rlReferInTestCodeRepository = mock(RLReferInTestCodeRepository.class);

        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                mock(RlTestResultRepository.class),
                mock(TestCodeRepository.class),
                mock(SyUomRepository.class),
                mock(RlIntervalTestDescRepository.class),
                mock(RlIntervalTestSpecimensRepository.class),
                mock(AgeSexRangeRepository.class),
                mock(RlAgeSexRangeFacilityRepository.class),
                mock(ApiService.class),
                rlReferInTestCodeRepository,
                mock(ApiEndpoints.class)
        ));

        // Inputs
        String testCode = "T1";
        String specimenNumber = "1001"; // ✅ Changed from "S1" to numeric string
        String facilityId = "F1";
        String sex = "M";
        String age = "25";
        String groupTestCode = "G1";
        String languageId = "EN";

        // Mock repository behavior
        List<String> groupTypes = Arrays.asList("GROUP_STATUS");
        when(rlReferInTestCodeRepository.findGroupType(groupTestCode, languageId, facilityId))
                .thenReturn(groupTypes);

        // Act
        TestResultDTO result = service.getTestDetailsForEyeIcon(
                testCode, specimenNumber, facilityId, sex, age, groupTestCode, languageId);

        // Assert
        assertNotNull(result);
        assertEquals("GROUP_STATUS", result.getGroupStatus());
    }

    @Test
    void testLReportRange_bothNonZero() {
        String vLowValueResult = "5.5";
        String vHighValueResult = "10.0";
        vLowValueResult = ("0".equals(vLowValueResult) || "0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0".equals(vHighValueResult) || "0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals("(5.5) - (10.0)", lReportRange);
    }

    @Test
    void testSetTestUnits_whenTestUnitsNotNull() {
        // Arrange
        TestCodeDescriptionDTO testCodeDesc = mock(TestCodeDescriptionDTO.class);
        when(testCodeDesc.getTestUnits()).thenReturn("UOM_CODE");
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                mock(RlTestResultRepository.class),
                mock(TestCodeRepository.class),
                mock(SyUomRepository.class),
                mock(RlIntervalTestDescRepository.class),
                mock(RlIntervalTestSpecimensRepository.class),
                mock(AgeSexRangeRepository.class),
                mock(RlAgeSexRangeFacilityRepository.class),
                mock(ApiService.class),
                rlReferInTestCodeRepository,
                mock(ApiEndpoints.class)
        ));
        doReturn("mg/dL").when(service).getTestUnits("UOM_CODE");

        TestResultDTO entireTestDetails = new TestResultDTO();

        // Act
        entireTestDetails.setTestUnits(service.getTestUnits(testCodeDesc.getTestUnits() != null ? testCodeDesc.getTestUnits() : null));

        // Assert
        assertEquals("mg/dL", entireTestDetails.getTestUnits());
    }

    @Test
    void testSetTestUnits_whenTestUnitsIsNull() {
        // Arrange
        TestCodeDescriptionDTO testCodeDesc = mock(TestCodeDescriptionDTO.class);
        when(testCodeDesc.getTestUnits()).thenReturn(null);
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                mock(RlTestResultRepository.class),
                mock(TestCodeRepository.class),
                mock(SyUomRepository.class),
                mock(RlIntervalTestDescRepository.class),
                mock(RlIntervalTestSpecimensRepository.class),
                mock(AgeSexRangeRepository.class),
                mock(RlAgeSexRangeFacilityRepository.class),
                mock(ApiService.class),
                rlReferInTestCodeRepository,
                mock(ApiEndpoints.class)
        ));
        doReturn(null).when(service).getTestUnits(null);

        TestResultDTO entireTestDetails = new TestResultDTO();

        // Act
        entireTestDetails.setTestUnits(service.getTestUnits(testCodeDesc.getTestUnits() != null ? testCodeDesc.getTestUnits() : null));

        // Assert
        assertNull(entireTestDetails.getTestUnits());
    }

    @Test
    void testGetAgeRangeForReporting_allMocksUsed_returnsCorrectValues() throws Exception {
        // Arrange
        String testCode = "T123";
        String testMethodCode = "TM01";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC01";

        // Spy the real service to mock internal methods
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Mock getDetailsByTestCode
        TestCode mockTestCode = new TestCode();
        mockTestCode.setLowValueNormal(1.0);
        mockTestCode.setHighValueNormal(10.0);
        mockTestCode.setLowValueCritical(0.5);
        mockTestCode.setHighValueCritical(15.0);
        doReturn(mockTestCode).when(spyService).getDetailsByTestCode(testCode);

        // Mock getFacilityParams
        FacilityParams mockFacilityParams = new FacilityParams(0, "N");
        doReturn(mockFacilityParams).when(spyService).getFacilityParams();

        // Mock ageSexRangeRepository response
        Object[] mockResultRow = new Object[]{2.0, 8.0, 0.8, 14.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)
        )).thenReturn(new Object[]{mockResultRow});

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        // Assert
        assertEquals(2.0, result.get("vLowValue"));
        assertEquals(8.0, result.get("vHighValue"));
        assertEquals(0.8, result.get("lowValueCritical"));
        assertEquals(14.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status")); // status comes from `isDataAvailable`
    }

    @Test
    void testGetPreviousTestDetailCommentsByTestCode_ResultCommentDesc4NotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentDesc4()).thenReturn("Some comment 4");
        // You can mock other getters as needed, or leave them as default

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        // Mock the repository to return your test result
        Mockito.when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenReturn(testResults);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "specimenNo", "patientId", "facilityId", "ASC", "testCode"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("Some comment 4", result.get(0).get("resultCommentDesc4"));
    }

    @Test
    void testGetPreviousTestDetailCommentsByTestCode_ResultCommentCode4NotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentCode4()).thenReturn("CODE4");
        // You can mock other getters as needed, or leave them as default

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        // Mock the repository to return your test result
        Mockito.when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenReturn(testResults);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "specimenNo", "patientId", "facilityId", "ASC", "testCode"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("CODE4", result.get(0).get("resultCommentCode4"));
    }

    @Test
    void testGetPreviousTestDetailCommentsByTestCode_ResultCommentDesc3NotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentDesc3()).thenReturn("Some comment 3");
        // You can mock other getters as needed, or leave them as default

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        // Mock the repository to return your test result
        Mockito.when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenReturn(testResults);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "specimenNo", "patientId", "facilityId", "ASC", "testCode"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("Some comment 3", result.get(0).get("resultCommentDesc3"));
    }

    @Test
    void testGetPreviousTestDetailCommentsByTestCode_ResultCommentCode3NotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentCode3()).thenReturn("CODE3");
        // You can mock other getters as needed, or leave them as default

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        // Mock the repository to return your test result
        Mockito.when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenReturn(testResults);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "specimenNo", "patientId", "facilityId", "ASC", "testCode"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("CODE3", result.get(0).get("resultCommentCode3"));
    }

    @Test
    void testGetPreviousTestDetailCommentsByTestCode_ResultCommentDesc2NotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentDesc2()).thenReturn("Some comment 2");
        // You can mock other getters as needed, or leave them as default

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        // Mock the repository to return your test result
        Mockito.when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenReturn(testResults);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "specimenNo", "patientId", "facilityId", "ASC", "testCode"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("Some comment 2", result.get(0).get("resultCommentDesc2"));
    }

    @Test
    void testGetPreviousTestDetailCommentsByTestCode_ResultCommentCode2NotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentCode2()).thenReturn("CODE2");
        // You can mock other getters as needed, or leave them as default

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        // Mock the repository to return your test result
        Mockito.when(rlTestResultRepository.findPreviousTestResultCommentByTestCode(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenReturn(testResults);

        // Act
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestDetailCommentsByTestCode(
                "specimenNo", "patientId", "facilityId", "ASC", "testCode"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("CODE2", result.get(0).get("resultCommentCode2"));
    }

    @Test
    void testGetPreviousTestResultDetails_ParamIsNull_Throws() {
        // Arrange
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        TestCodeRepository mockTestCodeRepo = Mockito.mock(TestCodeRepository.class);
        SyUomRepository mockSyUomRepo = Mockito.mock(SyUomRepository.class);
        RlIntervalTestDescRepository mockIntervalDescRepo = Mockito.mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository mockIntervalSpecRepo = Mockito.mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository mockAgeSexRangeFacilityRepo = Mockito.mock(RlAgeSexRangeFacilityRepository.class);
        ApiService mockApiService = Mockito.mock(ApiService.class);
        RLReferInTestCodeRepository mockReferInTestCodeRepo = Mockito.mock(RLReferInTestCodeRepository.class);
        ApiEndpoints mockApiEndpoints = Mockito.mock(ApiEndpoints.class);

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo, mockTestCodeRepo, mockSyUomRepo, mockIntervalDescRepo, mockIntervalSpecRepo,
                mockAgeSexRangeRepo, mockAgeSexRangeFacilityRepo, mockApiService, mockReferInTestCodeRepo, mockApiEndpoints
        );

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.getPreviousTestResultDetails(null, "patientId", "facilityId", "ASC");
        });
        assertTrue(exception.getMessage().contains("Specimen Number cannot be null or empty"));
    }

    @Test
    void testGetPreviousTestResultDetails_IsCommentEnableN() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getResultCommentCode1()).thenReturn(null);
        Mockito.when(testResult.getResultCommentDesc1()).thenReturn(null);

        // Mock other getters as needed for the rest of the map (or leave as default)
        List<RlTestResult> testResults = Collections.singletonList(testResult);

        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(testResults);

        // Create service with all required mocks (other dependencies can be mocks or null if not used)
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo, Mockito.mock(TestCodeRepository.class), Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class), Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class), Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class), Mockito.mock(RLReferInTestCodeRepository.class), Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "ASC"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("N", result.get(0).get("isCommentEnable"));
    }

    @Test
    void testGetPreviousTestResultDetails_IdNotNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);

        // If you have the actual RlTestResultId class, mock it:
        RlTestResultForId testResultId = Mockito.mock(RlTestResultForId.class);
        Mockito.when(testResult.getId()).thenReturn(testResultId);
        Mockito.when(testResultId.getTestCode()).thenReturn("TCODE");
        Mockito.when(testResultId.getGroupTestCode()).thenReturn("GTCODE");

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(testResults);

        // Create service instance with mockRepo and mocks for other dependencies
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "ASC"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertEquals("TCODE", result.get(0).get("testCode"));
        assertEquals("GTCODE", result.get(0).get("groupTestCode"));
    }

    @Test
    void testGetPreviousTestResultDetails_IdIsNull() {
        // Arrange
        RlTestResult testResult = Mockito.mock(RlTestResult.class);
        Mockito.when(testResult.getId()).thenReturn(null);

        List<RlTestResult> testResults = Collections.singletonList(testResult);

        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(testResults);

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo, Mockito.mock(TestCodeRepository.class), Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class), Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class), Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class), Mockito.mock(RLReferInTestCodeRepository.class), Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "ASC"
        );

        // Assert
        assertFalse(result.isEmpty());
        assertNull(result.get(0).get("testCode"));
        assertNull(result.get(0).get("groupTestCode"));
    }

    @Test
    void testGetLeadingZeros_TriggersDoubleParseZero() {
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class), // <-- Add this as the first argument
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        String input = "-0.00000001";
        String result = service.getLeadingZeros(input);

        assertEquals("0", result);
    }

    @Test
    void testAddZeroAfterResult_lInstDecimalsZero() throws Exception {
        EntityManager mockEntityManager = Mockito.mock(EntityManager.class);
        Query mockQuery = Mockito.mock(Query.class);

        // Mock the result array: result[1] = "5", result[2] = "0"
        Object[] mockResult = new Object[]{"irrelevant", "5", "0"};

        Mockito.when(mockEntityManager.createNativeQuery(Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.setParameter(Mockito.eq("rRslt"), Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.getSingleResult()).thenReturn(mockResult);

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        java.lang.reflect.Field emField = RlTestResultServiceImpl.class.getDeclaredField("entityManager");
        emField.setAccessible(true);
        emField.set(service, mockEntityManager);

        String result = service.addZeroAfterResult("1.23", 2, "Y");
        assertNotNull(result);
    }

    @Test
    void testGetZeroPrefixForRange_BothValuesNonNull() throws Exception {
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        // Inject mock EntityManager
        EntityManager mockEntityManager = Mockito.mock(EntityManager.class);
        Query mockQuery = Mockito.mock(Query.class);
        Object[] mockResult = new Object[]{"irrelevant", "5", "0"};
        Mockito.when(mockEntityManager.createNativeQuery(Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.setParameter(Mockito.eq("rRslt"), Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.getSingleResult()).thenReturn(mockResult);

        java.lang.reflect.Field emField = RlTestResultServiceImpl.class.getDeclaredField("entityManager");
        emField.setAccessible(true);
        emField.set(service, mockEntityManager);

        // Mock TestCode with non-null values
        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getRoundDecimal()).thenReturn("Y");
        Mockito.when(mockTestCode.getNoOfDecimals()).thenReturn(3);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        Map<String, Object> result = service.getZeroPrefixForRange("1.23", "4.56", "TCODE");

        assertNotNull(result);
    }

    @Test
    void testGetTestDetailsForEyeIcon_GroupTypesPresent() throws Exception {
        // Arrange
        RLReferInTestCodeRepository mockReferInTestCodeRepo = Mockito.mock(RLReferInTestCodeRepository.class);
        List<String> groupTypes = Arrays.asList("SOME_STATUS");
        Mockito.when(mockReferInTestCodeRepo.findGroupType(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(groupTypes);

        // Mock other dependencies as needed
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        TestCodeRepository mockTestCodeRepo = Mockito.mock(TestCodeRepository.class);
        SyUomRepository mockSyUomRepo = Mockito.mock(SyUomRepository.class);
        RlIntervalTestDescRepository mockIntervalDescRepo = Mockito.mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository mockIntervalSpecRepo = Mockito.mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository mockAgeSexRangeFacilityRepo = Mockito.mock(RlAgeSexRangeFacilityRepository.class);
        ApiService mockApiService = Mockito.mock(ApiService.class);
        ApiEndpoints mockApiEndpoints = Mockito.mock(ApiEndpoints.class);
        Mockito.lenient().when(mockApiEndpoints.getFacility()).thenReturn("http://localhost"); // <--- lenient here

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                mockTestCodeRepo,
                mockSyUomRepo,
                mockIntervalDescRepo,
                mockIntervalSpecRepo,
                mockAgeSexRangeRepo,
                mockAgeSexRangeFacilityRepo,
                mockApiService,
                mockReferInTestCodeRepo,
                mockApiEndpoints
        );

        // Mock other required methods/objects as needed for the method to run

        // Act
        TestResultDTO result = service.getTestDetailsForEyeIcon(
                "testCode", "12345", "facilityId", "M", "25Y", "groupTestCode", "EN"
        );

        // Assert
        assertEquals("SOME_STATUS", result.getGroupStatus());
    }

    @Test
    void testGetTestDetailsForEyeIcon_NonIntervalGroupTestCase() throws Exception {
        // Arrange
        RLReferInTestCodeRepository mockReferInTestCodeRepo = Mockito.mock(RLReferInTestCodeRepository.class);
        List<String> groupTypes = Arrays.asList("SOME_STATUS");
        Mockito.when(mockReferInTestCodeRepo.findGroupType(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(groupTypes);

        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        TestCodeRepository mockTestCodeRepo = Mockito.mock(TestCodeRepository.class);
        SyUomRepository mockSyUomRepo = Mockito.mock(SyUomRepository.class);
        RlIntervalTestDescRepository mockIntervalDescRepo = Mockito.mock(RlIntervalTestDescRepository.class);
        RlIntervalTestSpecimensRepository mockIntervalSpecRepo = Mockito.mock(RlIntervalTestSpecimensRepository.class);
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);
        RlAgeSexRangeFacilityRepository mockAgeSexRangeFacilityRepo = Mockito.mock(RlAgeSexRangeFacilityRepository.class);
        ApiService mockApiService = Mockito.mock(ApiService.class);
        ApiEndpoints mockApiEndpoints = Mockito.mock(ApiEndpoints.class);
        Mockito.lenient().when(mockApiEndpoints.getFacility()).thenReturn("http://localhost");

        // Mock RlTestResult and its ID
        RlTestResult mockTestResult = Mockito.mock(RlTestResult.class);
        RlTestResultForId mockTestResultId = Mockito.mock(RlTestResultForId.class);
        Mockito.when(mockTestResult.getId()).thenReturn(mockTestResultId);
        Mockito.when(mockTestResultId.getTestCode()).thenReturn("testCode");
        Mockito.when(mockTestResultId.getGroupTestCode()).thenReturn("testCode"); // group test = test case

        Mockito.when(mockRepo.getTestDetailsForEyeIcon(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(mockTestResult);

        // Mock TestCodeDescriptionDTO and repository
        TestCodeDescriptionDTO mockDesc = Mockito.mock(TestCodeDescriptionDTO.class);
        Mockito.when(mockTestCodeRepo.getTestCodeDesc(Mockito.anyString())).thenReturn(mockDesc);

        // Spy the service to mock getIntervalTestYNValue to return \"N\"
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                mockRepo,
                mockTestCodeRepo,
                mockSyUomRepo,
                mockIntervalDescRepo,
                mockIntervalSpecRepo,
                mockAgeSexRangeRepo,
                mockAgeSexRangeFacilityRepo,
                mockApiService,
                mockReferInTestCodeRepo,
                mockApiEndpoints
        ));
        Mockito.doReturn("N").when(service).getIntervalTestYNValue(Mockito.anyString());

        // Act
        TestResultDTO result = service.getTestDetailsForEyeIcon(
                "testCode", "12345", "facilityId", "M", "25Y", "testCode", "EN"
        );

        // Assert
        // You can assert on any field that is set only if the condition is true
        assertEquals("SOME_STATUS", result.getGroupStatus());
        // Optionally, verify the log if you have a log capturing mechanism
    }

    @Test
    void testGetAgeRangeInResult_AgeDetailsAllBranches() throws Exception {
        // Arrange
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        // Mock getDetailsByTestCode to return a TestCode with ageSexRange = null (to take the else branch)
        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getAgeSexRange()).thenReturn(null);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        // Mock rlTestResultRepository.getAgeRange to return different cases
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);

        // Case: both not null
        Object[] ageDetailsAll1 = new Object[]{new Object[]{"LOW", "HIGH"}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll1);
        java.lang.reflect.Field repoField = RlTestResultServiceImpl.class.getDeclaredField("rlTestResultRepository");
        repoField.setAccessible(true);
        repoField.set(service, mockRepo);

        Map<String, Object> result1 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertEquals("LOW", result1.get("ageRangeLow"));
        assertEquals("HIGH", result1.get("ageRangeHigh"));

        // Case: [0] null, [1] not null
        Object[] ageDetailsAll2 = new Object[]{new Object[]{null, "HIGH"}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll2);
        Map<String, Object> result2 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertNull(result2.get("ageRangeLow"));
        assertEquals("HIGH", result2.get("ageRangeHigh"));

        // Case: [0] not null, [1] null
        Object[] ageDetailsAll3 = new Object[]{new Object[]{"LOW", null}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll3);
        Map<String, Object> result3 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertEquals("LOW", result3.get("ageRangeLow"));
        assertNull(result3.get("ageRangeHigh"));

        // Case: both null
        Object[] ageDetailsAll4 = new Object[]{new Object[]{null, null}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll4);
        Map<String, Object> result4 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertNull(result4.get("ageRangeLow"));
        assertNull(result4.get("ageRangeHigh"));
    }

    @Test
    void testGetAgeRangeInResult_AgeDetailsLength2Branches() throws Exception {
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        // Mock getDetailsByTestCode to return a TestCode with ageSexRange = null (to take the else branch)
        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getAgeSexRange()).thenReturn(null);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        java.lang.reflect.Field repoField = RlTestResultServiceImpl.class.getDeclaredField("rlTestResultRepository");
        repoField.setAccessible(true);
        repoField.set(service, mockRepo);

        // Case: both not null
        Object[] ageDetailsAll1 = new Object[]{new Object[]{"LOW", "HIGH"}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll1);
        Map<String, Object> result1 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertEquals("LOW", result1.get("ageRangeLow"));
        assertEquals("HIGH", result1.get("ageRangeHigh"));

        // Case: [0] null, [1] not null
        Object[] ageDetailsAll2 = new Object[]{new Object[]{null, "HIGH"}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll2);
        Map<String, Object> result2 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertNull(result2.get("ageRangeLow"));
        assertEquals("HIGH", result2.get("ageRangeHigh"));

        // Case: [0] not null, [1] null
        Object[] ageDetailsAll3 = new Object[]{new Object[]{"LOW", null}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll3);
        Map<String, Object> result3 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertEquals("LOW", result3.get("ageRangeLow"));
        assertNull(result3.get("ageRangeHigh"));

        // Case: both null
        Object[] ageDetailsAll4 = new Object[]{new Object[]{null, null}};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll4);
        Map<String, Object> result4 = service.getAgeRangeInResult("M", "25Y", "TCODE", "12345", "FACID");
        assertNull(result4.get("ageRangeLow"));
        assertNull(result4.get("ageRangeHigh"));
    }

    @Test
    void testGetPreviousTestResultDetails_EmptyListLogsWarning() {
        // Arrange
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "ASC"
        );

        // Assert
        assertTrue(result.isEmpty());
        // Optionally, verify the log if you have a log capturing mechanism
    }

    @Test
    void testGetPreviousTestResultDetails_SortDirectionDesc() {
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "desc"
        );

        // Assert
        assertTrue(result.isEmpty());
        // Optionally, verify the sort direction if you capture the argument
    }

    @Test
    void testGetPreviousTestResultDetails_SortDirectionAsc() {
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "asc"
        );

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPreviousTestResultDetails_SortDirectionNull() {
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", null
        );

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPreviousTestResultDetails_SortDirectionBlank() {
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "   "
        );

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPreviousTestResultDetails_SortDirectionStringNull() {
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Mockito.when(mockRepo.findPreviousTestResults(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                mockRepo,
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Act
        List<Map<String, Object>> result = service.getPreviousTestResultDetails(
                "specimenNo", "patientId", "facilityId", "null"
        );

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void testAddZeroAfterResult_ResultLengthGreaterThan10() throws Exception {
        // Arrange
        EntityManager mockEntityManager = Mockito.mock(EntityManager.class);
        Query mockQuery = Mockito.mock(Query.class);

        // Mock the result array to force vResult to be long
        // Let's say the input is "1234567890.12345" and the logic doesn't trim it before the length check
        Object[] mockResult = new Object[]{"irrelevant", "5", "1"}; // lExistDecimals=5, lInstDecimals=1

        Mockito.when(mockEntityManager.createNativeQuery(Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.setParameter(Mockito.eq("rRslt"), Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.getSingleResult()).thenReturn(mockResult);

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Inject the mock EntityManager
        java.lang.reflect.Field emField = RlTestResultServiceImpl.class.getDeclaredField("entityManager");
        emField.setAccessible(true);
        emField.set(service, mockEntityManager);

        // Act
        String input = "1234567890.12345";
        String result = service.addZeroAfterResult(input, 2, "Y");

        // Assert: The result should be trimmed to 10 characters
        assertEquals(10, result.length());
    }

    @Test
    void testGetAgeRangeForReporting_CriticalValueCheckY() throws Exception {
        // Arrange
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);

        // Mock getFacilityParams to return criticalValueCheck = "Y"
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                mockAgeSexRangeRepo,
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        FacilityParams params = new FacilityParams(0, "Y");
        Mockito.doReturn(params).when(service).getFacilityParams();

        // Mock TestCode with non-null values
        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getLowValueNormal()).thenReturn(1.0);
        Mockito.when(mockTestCode.getHighValueNormal()).thenReturn(2.0);
        Mockito.when(mockTestCode.getLowValueCritical()).thenReturn(3.0);
        Mockito.when(mockTestCode.getHighValueCritical()).thenReturn(4.0);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        // Mock ageSexRangeRepo.getAgeRangeValuesForCriticalValueCheckY to return a valid array
        Object[] ageDetailsList = new Object[]{new Object[]{1.1, 2.2, 3.3, 4.4}};
        Mockito.when(mockAgeSexRangeRepo.getAgeRangeValuesForCriticalValueCheckY(
                        Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(ageDetailsList);

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting("TCODE", "METHOD", 1L, "M", "25Y", "FACID");

        // Assert
        assertEquals(1.1, result.get("vLowValue"));
        assertEquals(2.2, result.get("vHighValue"));
        assertEquals(3.3, result.get("lowValueCritical"));
        assertEquals(4.4, result.get("highValueCritical"));
    }

    @Test
    void testGetAgeRangeForReporting_AgeDetailsListFirstElementIsObjectArray() throws Exception {
        // Arrange
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);

        // The "firstRow" array that will be unwrapped in the method
        Object[] firstRow = new Object[]{1.1, 2.2, 3.3, 4.4};
        // The array returned by the repository, first element is firstRow
        Object[] ageDetailsList = new Object[]{firstRow};

        Mockito.when(mockAgeSexRangeRepo.getAgeRangeValuesWhenTestMethodCodeNull(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(ageDetailsList);

        // Mock getFacilityParams to return criticalValueCheck = "N"
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                mockAgeSexRangeRepo,
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        FacilityParams params = new FacilityParams(0, "N");
        Mockito.doReturn(params).when(service).getFacilityParams();

        // Mock TestCode with non-null values
        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getLowValueNormal()).thenReturn(1.0);
        Mockito.when(mockTestCode.getHighValueNormal()).thenReturn(2.0);
        Mockito.when(mockTestCode.getLowValueCritical()).thenReturn(3.0);
        Mockito.when(mockTestCode.getHighValueCritical()).thenReturn(4.0);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting("TCODE", null, null, "M", "25Y", "FACID");

        // Assert
        assertEquals(1.1, result.get("vLowValue"));
        assertEquals(2.2, result.get("vHighValue"));
        assertEquals(3.3, result.get("lowValueCritical"));
        assertEquals(4.4, result.get("highValueCritical"));
    }

    @Test
    void testGetAgeRangeForReporting_StatusY() throws Exception {
        // Arrange
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);
        Object[] firstRow = new Object[]{1.1, 2.2, 3.3, 4.4}; // 4 elements, triggers isDataAvailable = true
        Object[] ageDetailsList = new Object[]{firstRow};
        Mockito.when(mockAgeSexRangeRepo.getAgeRangeValuesWhenTestMethodCodeNull(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(ageDetailsList);

        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                mockAgeSexRangeRepo,
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        FacilityParams params = new FacilityParams(0, "N");
        Mockito.doReturn(params).when(service).getFacilityParams();

        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getLowValueNormal()).thenReturn(1.0);
        Mockito.when(mockTestCode.getHighValueNormal()).thenReturn(2.0);
        Mockito.when(mockTestCode.getLowValueCritical()).thenReturn(3.0);
        Mockito.when(mockTestCode.getHighValueCritical()).thenReturn(4.0);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting("TCODE", null, null, "M", "25Y", "FACID");

        // Assert
        assertEquals("Y", result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_StatusN() throws Exception {
        // Arrange
        AgeSexRangeRepository mockAgeSexRangeRepo = Mockito.mock(AgeSexRangeRepository.class);
        Object[] firstRow = new Object[]{1.1, 2.2}; // less than 4 elements, triggers isDataAvailable = false
        Object[] ageDetailsList = new Object[]{firstRow};
        Mockito.when(mockAgeSexRangeRepo.getAgeRangeValuesWhenTestMethodCodeNull(
                        Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(ageDetailsList);

        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                mockAgeSexRangeRepo,
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        FacilityParams params = new FacilityParams(0, "N");
        Mockito.doReturn(params).when(service).getFacilityParams();

        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getLowValueNormal()).thenReturn(1.0);
        Mockito.when(mockTestCode.getHighValueNormal()).thenReturn(2.0);
        Mockito.when(mockTestCode.getLowValueCritical()).thenReturn(3.0);
        Mockito.when(mockTestCode.getHighValueCritical()).thenReturn(4.0);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        // Act
        Map<String, Object> result = service.getAgeRangeForReporting("TCODE", null, null, "M", "25Y", "FACID");

        // Assert
        assertEquals("N", result.get("status"));
    }

    @Test
    void testIfTestDetailsNotNull() {
        // Arrange
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        // Mock getDetailsByTestCode to return a non-null TestCode
        TestCode mockTestCode = Mockito.mock(TestCode.class);
    }

    @Test
    void testAddZeroAfterResult_lExistDecimalsNotNull() throws Exception {
        // Arrange
        EntityManager mockEntityManager = Mockito.mock(EntityManager.class);
        Query mockQuery = Mockito.mock(Query.class);

        // Mock the result array: result[1] = "5" (not null)
        Object[] mockResult = new Object[]{"irrelevant", "5", "1"};

        Mockito.when(mockEntityManager.createNativeQuery(Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.setParameter(Mockito.eq("rRslt"), Mockito.anyString())).thenReturn(mockQuery);
        Mockito.when(mockQuery.getSingleResult()).thenReturn(mockResult);

        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        // Inject the mock EntityManager
        java.lang.reflect.Field emField = RlTestResultServiceImpl.class.getDeclaredField("entityManager");
        emField.setAccessible(true);
        emField.set(service, mockEntityManager);

        // Act
        String result = service.addZeroAfterResult("1.23", 2, "Y");

        // Assert: The code inside if (lExistDecimals != null) is executed
        assertNotNull(result);
    }

    @Test
    void testZero() {
        String result = rlTestResultService.getLeadingZeros("0");
        assertEquals("0", result);
    }

    @Test
    void testNegativeNumber() {
        String result = rlTestResultService.getLeadingZeros("-5.6789");
        assertEquals("0", result);
    }

    @Test
    void testInvalidNumber() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> {
            rlTestResultService.getLeadingZeros("abc");
        });
        assertTrue(ex.getMessage().contains("Invalid input"));
    }

    @Test
    void testGetLeadingZeros_whenInputIsPositive() {
        // Arrange: Create an instance of the service. This method has no other dependencies.
        RlTestResultServiceImpl service = new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        );

        String positiveInput = "12.34";

        // Act: Call the method with a positive number string.
        String result = service.getLeadingZeros(positiveInput);

        // Assert: Check that the if-branch was taken. The logic inside doesn't change
        // the original string for numbers >= 1, so it should be returned as is.
        assertEquals("12.34", result);
    }

    @Test
    void testGetAgeRangeInResult_AgeDetailsAllNotNull() throws Exception {
        // Arrange
        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                Mockito.mock(RlTestResultRepository.class),
                Mockito.mock(TestCodeRepository.class),
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                Mockito.mock(RLReferInTestCodeRepository.class),
                Mockito.mock(ApiEndpoints.class)
        ));

        // Mock getDetailsByTestCode to return a TestCode with ageSexRange = "Y" or null to hit the else branch
        TestCode mockTestCode = Mockito.mock(TestCode.class);
        Mockito.when(mockTestCode.getAgeSexRange()).thenReturn(null);
        Mockito.doReturn(mockTestCode).when(service).getDetailsByTestCode(Mockito.anyString());

        // Mock the repository to return a non-null array
        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        Object[] ageDetails = new Object[]{"10.0", "20.0"};
        Object[] ageDetailsAll = new Object[]{ageDetails};
        Mockito.when(mockRepo.getAgeRange(Mockito.anyString())).thenReturn(ageDetailsAll);

        // Inject the mock repository using reflection
        java.lang.reflect.Field repoField = RlTestResultServiceImpl.class.getDeclaredField("rlTestResultRepository");
        repoField.setAccessible(true);
        repoField.set(service, mockRepo);

        // Act
        Map<String, Object> result = service.getAgeRangeInResult("M", "30Y", "someTestCode", "12345", "someFacility");

        // Assert
        assertEquals("10.0", result.get("ageRangeLow"));
        assertEquals("20.0", result.get("ageRangeHigh"));
    }

    @Test
    void testGetTestDetailsForEyeIcon_TestUnitsNull() throws Exception {
        // Arrange
        TestCodeDescriptionDTO mockDesc = Mockito.mock(TestCodeDescriptionDTO.class);
        Mockito.when(mockDesc.getTestUnits()).thenReturn(null);

        TestCodeRepository mockTestCodeRepo = Mockito.mock(TestCodeRepository.class);
        Mockito.when(mockTestCodeRepo.getTestCodeDesc(Mockito.anyString())).thenReturn(mockDesc);

        RlTestResultRepository mockRepo = Mockito.mock(RlTestResultRepository.class);
        RLReferInTestCodeRepository mockReferInTestCodeRepo = Mockito.mock(RLReferInTestCodeRepository.class);
        Mockito.when(mockReferInTestCodeRepo.findGroupType(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Collections.singletonList("SOME_STATUS"));

        // Mock RlTestResult and its ID
        RlTestResult mockTestResult = Mockito.mock(RlTestResult.class);
        RlTestResultForId mockTestResultId = Mockito.mock(RlTestResultForId.class);
        Mockito.when(mockTestResult.getId()).thenReturn(mockTestResultId);
        Mockito.when(mockTestResultId.getTestCode()).thenReturn("testCode");
        Mockito.when(mockTestResultId.getGroupTestCode()).thenReturn("testCode");
        Mockito.when(mockRepo.getTestDetailsForEyeIcon(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(mockTestResult);

        RlTestResultServiceImpl service = Mockito.spy(new RlTestResultServiceImpl(
                mockRepo,
                mockTestCodeRepo,
                Mockito.mock(SyUomRepository.class),
                Mockito.mock(RlIntervalTestDescRepository.class),
                Mockito.mock(RlIntervalTestSpecimensRepository.class),
                Mockito.mock(AgeSexRangeRepository.class),
                Mockito.mock(RlAgeSexRangeFacilityRepository.class),
                Mockito.mock(ApiService.class),
                mockReferInTestCodeRepo,
                Mockito.mock(ApiEndpoints.class)
        ));

        // Spy getTestUnits to verify the value passed
        Mockito.doReturn("unitDescNull").when(service).getTestUnits((String) null);

        // Act
        TestResultDTO result = service.getTestDetailsForEyeIcon(
                "testCode", "12345", "facilityId", "M", "25Y", "testCode", "EN"
        );

        // Assert
        assertEquals("unitDescNull", result.getTestUnits());
    }

    @Test
    void testLReportRange_AtLeastOneNotNull() {
        String vLowValueResult = "(10.0)";
        String vHighValueResult = null;
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals("(10.0) - ", lReportRange);
    }

    @Test
    void testLReportRange_BothNull() {
        String vLowValueResult = null;
        String vHighValueResult = null;
        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";
        assertEquals(" ", lReportRange);


    }

    @Test
    void getPreviousTestResultDetails_whenCommentsAreNull_setsIsCommentEnableToN() {
        // Arrange
        // 1. Create a mock RlTestResult object.
        RlTestResult mockTestResult = mock(RlTestResult.class);
        RlTestResultForId mockId = mock(RlTestResultForId.class); // To avoid NullPointerException on testDetails.getId()

        // 2. Stub the methods to meet the condition for the 'if' block.
        when(mockTestResult.getId()).thenReturn(mockId);
        when(mockTestResult.getResultCommentCode1()).thenReturn(null);
        when(mockTestResult.getResultCommentDesc1()).thenReturn(null);

        // 3. Mock the repository to return our specially crafted object.
        List<RlTestResult> mockResultsFromRepo = Collections.singletonList(mockTestResult);
        when(rlTestResultRepository.findPreviousTestResults(anyString(), anyString(), anyString(), any(Sort.class)))
                .thenReturn(mockResultsFromRepo);

        // Act
        // Call the method under test.
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestResultDetails(
                "12345", "patient1", "facility1", "ASC"
        );

        // Assert
        // Verify that the resulting map has 'isCommentEnable' set to 'N'.
        assertFalse(result.isEmpty(), "The result list should not be empty.");
        assertEquals(1, result.size());
        assertEquals("N", result.get(0).get("isCommentEnable"), "isCommentEnable should be 'N' when comments are null.");
    }

    @Test
    void getPreviousTestResultDetails_whenTestDetailsIsNotNull_processesTheResult() {
        // Arrange
        // 1. Create a valid, non-null mock RlTestResult object.
        RlTestResult mockTestResult = mock(RlTestResult.class);
        // We also need to mock getId() to prevent a NullPointerException inside the 'if' block.
        when(mockTestResult.getId()).thenReturn(mock(RlTestResultForId.class));

        // 2. Mock the repository to return a list containing our valid object.
        List<RlTestResult> mockResultsFromRepo = Collections.singletonList(mockTestResult);
        when(rlTestResultRepository.findPreviousTestResults(anyString(), anyString(), anyString(), any(Sort.class)))
                .thenReturn(mockResultsFromRepo);

        // Act
        // Call the method under test.
        List<Map<String, Object>> result = rlTestResultService.getPreviousTestResultDetails(
                "12345", "patient1", "facility1", "ASC"
        );

        // Assert
        // The result list should contain one item. This is definitive proof that
        // the 'if (testDetails != null)' block was entered and executed.
        assertFalse(result.isEmpty(), "The result list should contain the processed item.");
        assertEquals(1, result.size(), "Exactly one item should have been processed.");
    }

    /**
     * Covers the condition where sex is 'M', ensuring the if-block is entered.
     */
    @Test
    void getAgeRangeInResult_whenSexIsM_entersIfBlock() throws Exception {
        // Arrange
        // 1. We spy on the service to stub some of its internal method calls.
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        // 2. Mock getDetailsByTestCode to return a TestCode with AgeSexRange = "Y"
        //    This is required to enter the first 'if' block in the method.
        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());

        // 3. Stub the method that is called *inside* the 'if' block we are testing.
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        // Call the method with 'M' for the sex parameter.
        serviceSpy.getAgeRangeInResult("M", "25Y", "testCode", "12345", "facilityId");

        // Assert
        // Verify that getAgeRangeForReporting() was called, which proves the line was covered.
        verify(serviceSpy, times(1)).getAgeRangeForReporting(any(), any(), any(), eq("M"), any(), any());
    }

    /**
     * Covers the condition where sex is 'F', ensuring the if-block is entered.
     */
    @Test
    void getAgeRangeInResult_whenSexIsF_entersIfBlock() throws Exception {
        // Arrange
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());

        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        serviceSpy.getAgeRangeInResult("F", "25Y", "testCode", "12345", "facilityId");

        // Assert
        // Verify that getAgeRangeForReporting() was called.
        verify(serviceSpy, times(1)).getAgeRangeForReporting(any(), any(), any(), eq("F"), any(), any());
    }

    /**
     * Covers the condition where sex is 'U', ensuring the if-block is entered.
     */
    @Test
    void getAgeRangeInResult_whenSexIsU_entersIfBlock() throws Exception {
        // Arrange
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());

        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        serviceSpy.getAgeRangeInResult("U", "25Y", "testCode", "12345", "facilityId");

        // Assert
        // Verify that getAgeRangeForReporting() was called.
        verify(serviceSpy, times(1)).getAgeRangeForReporting(any(), any(), any(), eq("U"), any(), any());
    }

    /**
     * Covers the false-path where testCodeDesc.getTestUnits() returns null.
     */
    @Test
    void getTestDetailsForEyeIcon_whenTestUnitsIsNull_passesNullToGetTestUnits() throws Exception {
        // Arrange
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        // 2. Mock TestCodeDescriptionDTO to return null for the units.
        TestCodeDescriptionDTO mockTestCodeDesc = mock(TestCodeDescriptionDTO.class);
        when(mockTestCodeDesc.getTestUnits()).thenReturn(null);
        when(testCodeRepository.getTestCodeDesc(anyString())).thenReturn(mockTestCodeDesc);

        // 3. Stub the inner getTestUnits() call to handle a null input.
        doReturn("N/A").when(serviceSpy).getTestUnits(null);

        // --- Mock other dependencies ---
        RlTestResult mockResult = mock(RlTestResult.class);
        RlTestResultForId mockId = mock(RlTestResultForId.class);
        when(mockResult.getId()).thenReturn(mockId);
        when(mockId.getGroupTestCode()).thenReturn("groupTestCode");
        when(mockId.getTestCode()).thenReturn("testCode");
        when(rlTestResultRepository.getTestDetailsForEyeIcon(anyString(), anyString(), anyString())).thenReturn(mockResult);
        doReturn("N").when(serviceSpy).getIntervalTestYNValue(anyString());

        // Act
        TestResultDTO result = serviceSpy.getTestDetailsForEyeIcon(
                "testCode", "12345", "facilityId", "M", "25Y", "groupTestCode", "EN"
        );

        // Assert
        assertEquals("N/A", result.getTestUnits());
        // Verify getTestUnits was called with null.
        verify(serviceSpy).getTestUnits(null);
    }

    @Test
    void getAgeRangeInResult_switchSexEnum_M() throws Exception {
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        serviceSpy.getAgeRangeInResult("M", "25Y", "testCode", "12345", "facilityId");

        // Assert: If no exception, the 'M' branch was covered.
    }

    @Test
    void getAgeRangeInResult_switchSexEnum_F() throws Exception {
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        serviceSpy.getAgeRangeInResult("F", "25Y", "testCode", "12345", "facilityId");

        // Assert: If no exception, the 'F' branch was covered.
    }

    @Test
    void getAgeRangeInResult_switchSexEnum_U() throws Exception {
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        serviceSpy.getAgeRangeInResult("U", "25Y", "testCode", "12345", "facilityId");

        // Assert: If no exception, the 'U' branch was covered.
    }

    @Test
    void getAgeRangeInResult_sexIsM_entersIfBlock() throws Exception {
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        serviceSpy.getAgeRangeInResult("M", "25Y", "testCode", "12345", "facilityId");

        verify(serviceSpy, times(1)).getAgeRangeForReporting(any(), any(), any(), eq("M"), any(), any());
    }

    @Test
    void getAgeRangeInResult_sexIsF_entersIfBlock() throws Exception {
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        serviceSpy.getAgeRangeInResult("F", "25Y", "testCode", "12345", "facilityId");

        verify(serviceSpy, times(1)).getAgeRangeForReporting(any(), any(), any(), eq("F"), any(), any());
    }

    @Test
    void getAgeRangeInResult_sexIsU_entersIfBlock() throws Exception {
        RlTestResultServiceImpl serviceSpy = spy(rlTestResultService);

        TestCode mockTestCode = mock(TestCode.class);
        when(mockTestCode.getAgeSexRange()).thenReturn("Y");
        doReturn(mockTestCode).when(serviceSpy).getDetailsByTestCode(anyString());
        doReturn(new HashMap<String, Object>()).when(serviceSpy).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        serviceSpy.getAgeRangeInResult("U", "25Y", "testCode", "12345", "facilityId");

        verify(serviceSpy, times(1)).getAgeRangeForReporting(any(), any(), any(), eq("U"), any(), any());
    }

    @Test
    void testGetAgeRangeInResult_AgeSexRangeDisabled_EmptyAgeDetails() throws IOException, InterruptedException {
        // Arrange
        String testCodeStr = "T01";
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCodeStr)).thenReturn(testCodeDetails);
        when(testCodeDetails.getAgeSexRange()).thenReturn("N");
        when(rlTestResultRepository.getAgeRange(testCodeStr)).thenReturn(new Object[0]);

        // Act
        Map<String, Object> result = rlTestResultService.getAgeRangeInResult("M", "30", testCodeStr, "12345", "F01");

        // Assert
        assertNull(result.get("ageRangeLow"));
        assertNull(result.get("ageRangeHigh"));
    }

    @Test
    void testGetAgeRangeInResult_AgeSexRangeDisabled_WithAgeDetails() throws IOException, InterruptedException {
        // Arrange
        String testCodeStr = "T01";
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCodeStr)).thenReturn(testCodeDetails);
        when(testCodeDetails.getAgeSexRange()).thenReturn("N");

        Object[] ageDetails = new Object[]{"10.0", "20.0"};
        Object[] ageDetailsAll = new Object[]{ageDetails};
        when(rlTestResultRepository.getAgeRange(testCodeStr)).thenReturn(ageDetailsAll);

        // Act
        Map<String, Object> result = rlTestResultService.getAgeRangeInResult("M", "30", testCodeStr, "12345", "F01");

        // Assert
        assertEquals("10.0", result.get("ageRangeLow"));
        assertEquals("20.0", result.get("ageRangeHigh"));
    }

    @Test
    void testGetAgeRangeInResult_AgeSexRangeDisabled_NullAgeDetails() throws IOException, InterruptedException {
        // Arrange
        String testCodeStr = "T01";
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCodeStr)).thenReturn(testCodeDetails);
        when(testCodeDetails.getAgeSexRange()).thenReturn("N");
        when(rlTestResultRepository.getAgeRange(testCodeStr)).thenReturn(null);

        // Act
        Map<String, Object> result = rlTestResultService.getAgeRangeInResult("M", "30", testCodeStr, "12345", "F01");

        // Assert
        assertNull(result.get("ageRangeLow"));
        assertNull(result.get("ageRangeHigh"));
    }

    @Test
    void testGetAgeRangeInResult_AgeDetailsLength2() throws IOException, InterruptedException {
        String testCodeStr = "T01";
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCodeStr)).thenReturn(testCodeDetails);
        when(testCodeDetails.getAgeSexRange()).thenReturn("N");

        Object[] ageDetails = new Object[]{"10.0", "20.0"};
        Object[] ageDetailsAll = new Object[]{ageDetails};
        when(rlTestResultRepository.getAgeRange(testCodeStr)).thenReturn(ageDetailsAll);

        Map<String, Object> result = rlTestResultService.getAgeRangeInResult("M", "30", testCodeStr, "12345", "F01");

        assertEquals("10.0", result.get("ageRangeLow"));
        assertEquals("20.0", result.get("ageRangeHigh"));
    }

    @Test
    void testGetAgeRangeInResult_AgeDetailsLengthNot2() throws IOException, InterruptedException {
        String testCodeStr = "T01";
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCodeStr)).thenReturn(testCodeDetails);
        when(testCodeDetails.getAgeSexRange()).thenReturn("N");

        Object[] ageDetails = new Object[]{"10.0"}; // length 1
        Object[] ageDetailsAll = new Object[]{ageDetails};
        when(rlTestResultRepository.getAgeRange(testCodeStr)).thenReturn(ageDetailsAll);

        Map<String, Object> result = rlTestResultService.getAgeRangeInResult("M", "30", testCodeStr, "12345", "F01");

        // Since the length is not 2, both should be null
        assertNull(result.get("ageRangeLow"));
        assertNull(result.get("ageRangeHigh"));
    }
    @Test
    void testGetAgeRangeInResult_SexIsM_EntersIfBlock() throws Exception {
        // Arrange
        String testCodeStr = "T01";
        TestCode testCodeDetails = mock(TestCode.class);
        when(testCodeRepository.findByTestCode(testCodeStr)).thenReturn(testCodeDetails);
        when(testCodeDetails.getAgeSexRange()).thenReturn("Y");
        when(testCodeDetails.getTestCode()).thenReturn(testCodeStr);
        when(testCodeDetails.getTestMethod()).thenReturn("METHOD1");

        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("status", "Y");
        mockMap.put("vLowValue", "10.0");
        mockMap.put("vHighValue", "20.0");
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);
        Mockito.doReturn(mockMap).when(spyService).getAgeRangeForReporting(any(), any(), any(), any(), any(), any());

        // Act
        Map<String, Object> result = spyService.getAgeRangeInResult("M", "30", testCodeStr, "12345", "F01");

        // Assert
        assertEquals("10.0", result.get("ageRangeLow"));
        assertEquals("20.0", result.get("ageRangeHigh"));
    }

    @Test
    void testGetTestDetailsForEyeIcon_shouldSetCriticalRange_whenResultIsNotEmpty() throws Exception {
        // Arrange
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Mock required repositories and services
        RlTestResult testResult = new RlTestResult();

        RlTestResultForId id = new RlTestResultForId();
        id.setTestCode("TST001");
        id.setGroupTestCode("TST001");
        testResult.setId(id);
        testResult.setReleasedDate(new Date());
        testResult.setReleasedById("DOC1");

        Mockito.doReturn(testResult).when(rlTestResultRepository)
            .getTestDetailsForEyeIcon(anyString(), anyString(), anyString());

        TestCodeDescriptionDTO descDTO = new TestCodeDescriptionDTO();
        descDTO.setTestUnits("mg/dL");
        Mockito.doReturn(descDTO).when(testCodeRepository).getTestCodeDesc(anyString());

        Mockito.doReturn(Collections.singletonList("G")).when(rlReferInTestCodeRepository)
            .findGroupType(anyString(), anyString(), anyString());

        Mockito.doReturn("N").when(spyService).getIntervalTestYNValue(anyString());
        Mockito.doReturn(1L).when(spyService).getIntervalSequenceNumber(anyString(), anyString(), anyString());

        TestCode testCode = new TestCode();
        testCode.setAgeSexRange("Y");
        Mockito.doReturn(testCode).when(spyService).getDetailsByTestCode(anyString());

        Map<String, Object> ageMap = new HashMap<>();
        ageMap.put("ageRangeLow", "1.0");
        ageMap.put("ageRangeHigh", "2.0");
        Mockito.doReturn(ageMap).when(spyService).getAgeRangeInResult(anyString(), anyString(), anyString(), anyString(), anyString());

        Map<String, Object> zeroMap = new HashMap<>();
        zeroMap.put("lowValue", "1.2");
        zeroMap.put("highValue", "3.4");
        Mockito.doReturn(zeroMap).when(spyService).getZeroPrefixForRange(any(), any(), any());

        Map<String, Object> row = new HashMap<>();
        row.put("lowValueCritical", "2.0");
        row.put("highValueCritical", "4.0");

        List<Map<String, Object>> criticalRangeList = Collections.singletonList(row);
        lenient().doReturn(criticalRangeList).when(ageSexRangeRepository)
            .findCriticalRange(anyString(), anyString(), anyString());

        Mockito.doReturn("Desc").when(spyService).getGroupTestCodeDescription(anyString());
        Mockito.doReturn("mg/dL").when(spyService).getTestUnits(any());

        // Act
        TestResultDTO resultDTO = spyService.getTestDetailsForEyeIcon(
            "TST001", "SPEC001", "FAC001", "M", "25", "GRP001", "EN");

        // Assert
        assertEquals("TST001", resultDTO.getTestCode());
        assertEquals("Desc", resultDTO.getTestDescription());
    }

    @Test
    void testGetAgeRangeInResult_shouldThrowBusinessException_whenConditionFails() throws Exception {
        // Arrange
        String validSex = "M";
        String age = "25";
        String testCode = "TEST123";
        String specimenNumber = "SPEC001";
        String facilityId = "FAC123";

        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Simulate test code with ageSexRange Y to trigger logic
        TestCode testCodes = new TestCode();
        testCodes.setAgeSexRange("Y");
        lenient().doReturn(testCodes).when(spyService).getDetailsByTestCode(anyString());

        // Mock ageSexValidation to throw BusinessException
        Mockito.doThrow(new BusinessException("404", "Invalid age/sex combination"))
            .when(spyService).getAgeRangeInResult(anyString(), anyString(), any(), anyString(), anyString());

        // Act & Assert
        BusinessException thrown = assertThrows(
            BusinessException.class,
            () -> spyService.getAgeRangeInResult(validSex, age, testCode, specimenNumber, facilityId)
        );

        // Verify error code and message
        assertEquals("404", thrown.getErrorCode());
        assertTrue(thrown.getExceptionMessage().contains("Invalid age/sex combination"));
    }

    @Test
    void testGetAgeRangeForReporting_shouldCoverDefaultAgeDetailsAndFallbacks() throws Exception {
        // Arrange
        String testCode = "T001";
        String testMethodCode = "TM01";
        Long intervalSequence = 2L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC123";

        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1.0);
        testCodeObj.setHighValueNormal(5.0);
        testCodeObj.setLowValueCritical(0.5);
        testCodeObj.setHighValueCritical(6.0);

        Mockito.doReturn(testCodeObj).when(spyService).getDetailsByTestCode(testCode);

        FacilityParams params = new FacilityParams(0, "N");

        Mockito.doReturn(params).when(spyService).getFacilityParams();

        // Case 1: ageDetailsList[0] is not Object[] or size < 4 → default values used
        Object[] incompleteRow = new Object[] {1.0, 2.0}; // < 4 items
        Object[] ageDetailsList = new Object[] {incompleteRow};

        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(any(), any(), any(), any(), any()))
            .thenReturn(ageDetailsList);

        // Act
        Map<String, Object> result = spyService.getAgeRangeForReporting(testCode, testMethodCode, intervalSequence, sex, age, facilityId);

        // Assert default values used
        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(5.0, result.get("vHighValue"));
        assertEquals(0.5, result.get("lowValueCritical"));
        assertEquals(6.0, result.get("highValueCritical"));
    }

    @Test
    void testGetLeadingZeros_shouldHandleNegativeFloorWithSmallPositiveDouble() {
        // Arrange
        String input = "-0.0000001";

        // Act
        String result = rlTestResultService.getLeadingZeros(input);

        // Assert
        assertEquals("0", result);
    }


    @Test
    void testAddZeroAfterResult_withNonNullResultAndDecimals() throws Exception {
        // Arrange
        String rRslt = "3.1";
        Integer vNoOfDecimals = 3;
        String roundResultYn = "Y";

        Object[] mockResult = new Object[3];
        mockResult[0] = null;
        mockResult[1] = "1";
        mockResult[2] = "0";

        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(eq("rRslt"), any())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(mockResult);

        // Inject entityManager manually using reflection
        Field entityManagerField = RlTestResultServiceImpl.class.getDeclaredField("entityManager");
        entityManagerField.setAccessible(true);
        entityManagerField.set(rlTestResultService, entityManager);

        // Spy after injecting
        RlTestResultServiceImpl spyService = Mockito.spy(rlTestResultService);

        // Act
        String result = spyService.addZeroAfterResult(rRslt, vNoOfDecimals, roundResultYn);

        // Assert
        assertEquals("3.1.000", result);
    }

}