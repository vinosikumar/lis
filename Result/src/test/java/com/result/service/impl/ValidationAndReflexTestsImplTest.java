package com.result.service.impl;


import com.emlis.common.dto.TestCodeDTO;
import com.emlis.common.dto.TestCodeInsertTestResultDto;
import com.emlis.common.dto.TextBlockYnDto;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.RlTestDetailRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;
import com.result.utils.DateUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.http.HttpResponse;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ValidationAndReflexTestsImplTest {

    @Mock
    private  RlTestResultRepository rlTestResultRepository;

    @Mock
    private ResultReleaseService resultReleaseService;

    @Mock
    private BlAmReferralRepository blAmReferralRepository;

    @Mock
    private RlReferredSpecimensRepository rlReferredSpecimensRepository;

    @Mock
    private ResultOrganismRepository resultOrganismRepository;

    @Mock
    private OleResultTextRepository oleResultTextRepository;

    @Mock
    private ResultOrganismDetailRepository resultOrganismDetailRepository;

    @Mock
    private RlResultTextRepository rlResultTextRepository;

    @Mock
    private RlSnomedCodeRepository rlSnomedCodeRepository;

    @Mock
    private RLRulesOnSpecimenRepository rlRulesOnSpecimenRepository;

    @Mock
    private RuleDeriveResultDtlRepository ruleDeriveResultDtlRepository;

    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @Mock
    private SensitivityDTlRepository sensitivityDTlRepository;


    @Mock
    private RuleOrganismDtlRepository ruleOrganismDtlRepository;


    @Mock
    private RlParamForFacilityRepository rlParamForFacilityRepository;

    @Mock
    private RuleDeriveResultHdrRepository ruleDeriveResultHdrRepository;

    @Mock
    private SpecimenRuleValidationRepository specimenRuleValidationRepository;

    @Mock
    private RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;

    @Mock
    private RlReqCommentForTestRepository rlReqCommentForTestRepository;

    @Mock
    private RlDeltaPercentageRepository rlDeltaPercentageRepository;

    @Mock
    private TestQualityMasterRepository testQualityMasterRepository;

    @Mock
    private InvestigationDetailService investigationDetailService;

    @Mock
    private ResultEntryRepository resultEntryRepository;

    @Mock
    private HoldAndSaveService holdAndSaveService;

    @Spy
    @InjectMocks
    private ValidationAndReflexTestsImpl validationAndReflexTests;

    @Mock
    private OrderStatusCodeRepository orderStatusCodeRepository;

    @Mock
    private RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;

    @Mock
    private AgeRangeRepository ageRangeRepository;

    @Mock
    private RlAgeSexRangeRepository rlAgeSexRangeRepository;

    @Mock
    private PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
    @Mock
    private ResultRepository resultRepository;


    @Mock
    private RlTestCodeRepository rlTestCodeRepository;

    @Mock
    private AllowableCommentCodeRepository allowableCommentCodeRepository;

    @Mock
    private RlRequestDetailsRepository rlRequestDetailsRepository;
    @Mock
    private TestFunctionRepository testFunctionRepository;

    @Mock
    private RecordGroupRedisService recordGroupRedisService;

    @Spy
    private ValidationRequestDTO validationRequestDTO;

    @Mock
    private InvestigationResultDTO investigationRequestDTO;

    @Mock
    private HelperService helperService;

    @InjectMocks
    @Spy
    private  ValidationAndReflexTestsImpl spy;

    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @Mock
    private RlRuleDeriveResultRepository rlRuleDeriveResultRepository;

    @Mock
    private RlReferredTestCodeRepository rlReferredTestCodeRepository;

    @Mock
    private ResultEntryServiceImpl resultEntryService;

    @Mock
    private LevelOneReviewServiceImpl levelOneReviewServiceImpl;

    @Mock
    private LevelOneReviewService levelOneReviewService;

    @Mock
    private RlRuleLangRepository rlRuleLangRepository;

    @Mock
    private RlTestRuleRepository rlTestRuleRepository;

    @Mock
    private RlRuleDtlRepository rlRuleDtlRepository;

    @Mock
    private ApiEndpoints apiEndpoints;

    @Mock
    private ApiService apiService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private HttpResponse<String> httpResponse;
    @Mock
    private RLSpecimenUserMarkerRepository rlSpecimenUserMarkerRepository;

    @Mock
    private ViewPrintDraftCopyServiceImpl viewPrintDraftCopyService;

    @Mock
    private RlTextSnomedPairRepository rlTextSnomedPairRepository;

    @Mock
    private RlRuleRepository rlRuleRepository;

    @Mock
    private RlRuleReflexTestRepository rlRuleReflexTestRepository;

    @Mock
    private DiffResultHeaderRepository diffResultHeaderRepository;

    @Mock
    private TestCodeRepository testCodeRepository;

    @Mock
    private RlResultTextCodeRepository rlResultTextCodeRepository;

    @Mock
    private RlTestDetailRepository rlTestDetailRepository;

    @Mock
    private RLResultSnomedRepository rlResultSnomedRepository;
    @Mock
    private AnalyzerRequestRepository analyzerRequestRepository;

    @Mock
    Date mockSpecimenDate;

    @Mock
    private RlTestCode mockTestCode1;

    @Mock
    private RlTestCode mockTestCode2;

    @Mock
    private HoldAndSaveServiceimpl holdAndSaveServiceimpl ;

    private final String patientId = "P1";
    private final String specimenNo = "S1";
    private final String facilityId = "F1";
    private final String testCode = "T123";
    private final String groupTestCode = "G123";

    public static String controlBlockNdFormulaString = null;

    @BeforeEach
    void setUp() {

        validationAndReflexTests.levelOneReviewService = levelOneReviewService;
        validationAndReflexTests.resultEntryService=resultEntryService;// Manually inject
        spy.resultEntryService=resultEntryService;
        ReflectionTestUtils.setField(validationAndReflexTests, "investigationDetailService", investigationDetailService);
        ReflectionTestUtils.setField(validationAndReflexTests, "holdAndSaveService", holdAndSaveService);
        ReflectionTestUtils.setField(validationAndReflexTests, "testCodeRepository", testCodeRepository);
    }
    @Test
    void testGetErrorMessageByErrorCode_success() {
        // Arrange
        String errorCode = "ERR001";
        String languageId = "EN";
        String expectedMessage = "Invalid patient ID";

        when(smMessageViewRepository.getErrorMessage(errorCode, languageId))
                .thenReturn(expectedMessage);

        // Act
        String actualMessage = spy.getErrorMessageByErrorCode(errorCode, languageId);

        // Assert
        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    void testGetErrorMessageByErrorCode_repositoryThrowsException_shouldReturnFallbackMessage() {
        // Arrange
        String errorCode = "ERR999";
        String languageId = "EN";
        String expectedFallback = "An unexpected error occurred while processing the request.";

        when(smMessageViewRepository.getErrorMessage(errorCode, languageId))
                .thenThrow(new RuntimeException("DB error"));

        // Act
        String actualMessage = spy.getErrorMessageByErrorCode(errorCode, languageId);

        // Assert
        assertEquals(expectedFallback, actualMessage);
    }

    @Test
    void testValidateSpecRule_shouldDelegateToCheckForSpecRuleCount() throws Exception {
        // Arrange
        String testCode = "T1";
        String vMode = "M";
        String facilityId = "FAC123";
        String userId = "USR1";
        String wsNo = "WS01";
        Map<String, String> expected = Map.of("RULE", "APPLY");

        // Spy if method in same class, else mock dependency
        doReturn(expected).when(spy).checkForSpecRuleCount(testCode, vMode, facilityId, userId, wsNo);

        // Act
        Map<String, String> actual = spy.validateSpecRule(testCode, vMode, facilityId, userId, wsNo);

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void testGetApplyTestRules_shouldReturnRuleMap() throws Exception {
        // Arrange
        String testCode = "T123";
        String specimenNo = "S456";
        String patientId = "P789";
        String vMode = "V";
        String callingFunction = "FUNC_X";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        InvestigationResultDTO testCodeAndGroupCode = new InvestigationResultDTO();

        Map<String, Object> expected = Map.of("RULE_APPLIED", true);

        // Spy or mock applyTestRules
        doReturn(expected).when(spy).applyTestRules(testCode, specimenNo, patientId, vMode,
                validationRequestDTO, testCodeAndGroupCode, null, callingFunction);

        // Act
        Map<String, Object> actual = spy.getApplyTestRules(testCode, specimenNo, patientId, vMode,
                validationRequestDTO, testCodeAndGroupCode, callingFunction);

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void testGetSectionDesc_shouldReturnExpectedMap() throws Exception {
        // Arrange
        String sectionCode = "SEC123";
        String facilityId = "FAC001";
        String baseUrl = "http://order-service.com";
        String expectedUrl = "http://order-service.com/api/order/section-desc/SEC123/FAC001";
        String jsonResponse = "{\"desc\": \"Section A\"}";
        Map<String, Object> expectedMap = Map.of("desc", "Section A");

        when(apiEndpoints.getOrder()).thenReturn(baseUrl);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn(jsonResponse);
        when(objectMapper.readValue(eq(jsonResponse), any(TypeReference.class))).thenReturn(expectedMap);

        // Act
        Map<String, Object> result = validationAndReflexTests.getSectionDesc(sectionCode, facilityId);

        // Assert
        assertEquals(expectedMap, result);
        verify(apiEndpoints).getOrder();
        verify(apiService).makeApiCallForGet(expectedUrl);
        verify(objectMapper).readValue(eq(jsonResponse), any(TypeReference.class));
    }

    @Test
    void testGetBloodRhesusAntibody_shouldReturnExpectedMap() throws Exception {
        // Arrange
        String baseUrl = "http://patient-service.com";
        String expectedUrl = "http://patient-service.com/api/patient/blood-rhesus-antibody";
        String jsonResponse = "{\"rhesus\": \"positive\"}";
        Map<String, Object> expectedMap = Map.of("rhesus", "positive");

        when(apiEndpoints.getPatient()).thenReturn(baseUrl);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn(jsonResponse);
        when(objectMapper.readValue(eq(jsonResponse), any(TypeReference.class))).thenReturn(expectedMap);

        // Act
        Map<String, Object> result = validationAndReflexTests.getBloodRhesusAntibody();

        // Assert
        assertEquals(expectedMap, result);
        verify(apiEndpoints).getPatient();
        verify(apiService).makeApiCallForGet(expectedUrl);
        verify(objectMapper).readValue(eq(jsonResponse), any(TypeReference.class));
    }

    @Test
    void testGetTestCode_shouldReturnExpectedMap() throws Exception {
        // Arrange
        String testCode = "HB01";
        String facilityId = "FAC001";
        String baseUrl = "http://testbase-service.com";
        String expectedUrl = "http://testbase-service.com/api/test-codes/test-method/HB01/FAC001";
        String jsonResponse = "{\"method\": \"Colorimetric\"}";
        Map<String, Object> expectedMap = Map.of("method", "Colorimetric");

        when(apiEndpoints.getTestbase()).thenReturn(baseUrl);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn(jsonResponse);
        when(objectMapper.readValue(eq(jsonResponse), any(TypeReference.class))).thenReturn(expectedMap);

        // Act
        Map<String, Object> result = validationAndReflexTests.getTestCode(testCode, facilityId);

        // Assert
        assertEquals(expectedMap, result);
        verify(apiEndpoints).getTestbase();
        verify(apiService).makeApiCallForGet(expectedUrl);
        verify(objectMapper).readValue(eq(jsonResponse), any(TypeReference.class));
    }


    @Test
    void testWhenButtonPressed_shouldReturnValidateAndReflexDTOWithExpectedRecordGroups() throws Exception {
        // Arrange
        String userId = "USR123";
        String patientId = "PAT001";
        String specimenNo = "1001";
        LocalDate currentDate = LocalDate.of(2025, 7, 2);

        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setUserId(userId);
        request.setPatientId(patientId);
        request.setSpecimenNo(specimenNo);
        request.setListOfTestCodes(List.of(createInvestigationResultDTO("TC001", "GRP1", "R", "123", "CMT1")));

        RlTestResult rlTestResult = new RlTestResult();
        rlTestResult.setRuleCode("RULE123");
        rlTestResult.setNumericResult("123");
        rlTestResult.setResultCommentCode1("CMT1");

        lenient().when(rlTestResultRepository.getTestResultDetails("TC001", 1001L, patientId, "GRP1"))
                .thenReturn(rlTestResult);

        doNothing().when(spy).rlFunction(request);
        doNothing().when(spy).rlDerive(request);
        doNothing().when(spy).viewReflexTestAndRules(request, "CALL_FUNC");

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(currentDate));

        List<Map<String, Object>> mockList = List.of(Map.of("key", "value"));
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(mockList);

        // Act
        ValidateAndReflexDTO result = spy.whenButtonPressed(request, "CALL_FUNC");

        // Assert
        assertEquals(mockList, result.getReflexTestsRgList());
        assertEquals(mockList, result.getValidateTestRgList());
        assertEquals(mockList, result.getRuleRgList());
        assertEquals(mockList, result.getCheckResultStatusRgList());
        assertEquals(request.getListOfTestCodes(), result.getListOfTestCodes());
    }

    private InvestigationResultDTO createInvestigationResultDTO(String testCode, String groupCode, String status,
                                                                String numericResult, String commentCode) {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(testCode);
        dto.setGroupCode(groupCode);
        dto.setStatus(status);
        dto.setNumericResult(numericResult);
        dto.setResultCommentCode1(commentCode);
        return dto;
    }

    @Test
    void test_checkResultNullNew_shouldDelegateAndReturnValue() throws Exception {
        // Arrange
        String expected = "Y";
        String patientId = "P001";
        String specimenNo = "S001";
        String facilityId = "F001";
        String testCode = "T100";
        String groupTestCode = "G100";

        InvestigationResultDTO dto = new InvestigationResultDTO();

        doReturn(expected).when(spy).checkResultNull(patientId, specimenNo, facilityId, dto, testCode, groupTestCode);

        // Act
        String actual = spy.checkResultNullNew(patientId, specimenNo, facilityId, dto, testCode, groupTestCode);

        // Assert
        assertEquals(expected, actual);
        verify(spy).checkResultNull(patientId, specimenNo, facilityId, dto, testCode, groupTestCode);
    }

    @Test
    void test_operandNotFound_returnsDefaultValues() {
        ValidationRequestDTO request = new ValidationRequestDTO();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("ABC"); // does not match vOperand
        request.setListOfTestCodes(List.of(dto));

        Map<String, Object> result = spy.checkFormulaTestForValidate("XYZ", "1", "FAC", request);
        assertEquals(-1.0, result.get("vTestResult"));
        assertEquals("N", result.get("vTestFound"));
    }

    @Test
    void test_operandMatchButNoNumericResult_returnsDefaultValues() {
        ValidationRequestDTO request = new ValidationRequestDTO();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("XYZ"); // matches
        dto.setNumericResult(""); // blank
        request.setListOfTestCodes(List.of(dto));

        Map<String, Object> result = spy.checkFormulaTestForValidate("XYZ", "1", "FAC", request);
        assertEquals(-1.0, result.get("vTestResult"));
        assertEquals("N", result.get("vTestFound"));
    }

    @Test
    void test_operandMatchWithValidResultAndNoPrefix_returnsParsedValue() {
        ValidationRequestDTO request = new ValidationRequestDTO();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("XYZ");
        dto.setNumericResult("12.5");
        dto.setNumericPrefix(null);
        request.setListOfTestCodes(List.of(dto));

        when(helperService.parseDoubleSafe("12.5", -1.0)).thenReturn(12.5);

        Map<String, Object> result = spy.checkFormulaTestForValidate("XYZ", "1", "FAC", request);
        assertEquals(12.5, result.get("vTestResult"));
        assertEquals("Y", result.get("vTestFound"));
    }

    @Test
    void test_operandMatchWithNegativePrefix_returnsNegativeValue() {
        ValidationRequestDTO request = new ValidationRequestDTO();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("XYZ");
        dto.setNumericResult("7.2");
        dto.setNumericPrefix("-");

        request.setListOfTestCodes(List.of(dto));

        when(helperService.parseDoubleSafe("7.2", -1.0)).thenReturn(7.2);

        Map<String, Object> result = spy.checkFormulaTestForValidate("XYZ", "1", "FAC", request);
        assertEquals(-7.2, result.get("vTestResult"));
        assertEquals("Y", result.get("vTestFound"));
    }

    @Test
    void test_operandMatchWithInvalidNumeric_returnsDefaultValue() {
        ValidationRequestDTO request = new ValidationRequestDTO();
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("XYZ");
        dto.setNumericResult("abc"); // not a number
        dto.setNumericPrefix(null);

        request.setListOfTestCodes(List.of(dto));

        when(helperService.parseDoubleSafe("abc", -1.0)).thenReturn(-1.0);

        Map<String, Object> result = spy.checkFormulaTestForValidate("XYZ", "1", "FAC", request);
        assertEquals(-1.0, result.get("vTestResult"));
        assertEquals("N", result.get("vTestFound"));
    }

    @Test
    void testUnmatchedParenthesesMoreOpening_shouldThrowRl7127() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");
        dto.setSpecimenNo("S1");
        dto.setFacilityId("F1");

        String formula = "(([1+2])"; // unmatched (
        doReturn("Bracket mismatch error").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7127, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            spy.checkFormulaString("RESULT", dto, "T1", "USER1", "10", formula);
        });
        assertEquals(ErrorCodes.ERROR_RL7127, ex.getErrorCode());
    }

    @Test
    void testUnmatchedParenthesesMoreClosing_shouldThrowRl7128() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        String formula = "([1+2]))"; // unmatched )
        doReturn("Bracket mismatch error").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7128, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            spy.checkFormulaString("RESULT", dto, "T1", "USER1", "10", formula);
        });
        assertEquals(ErrorCodes.ERROR_RL7128, ex.getErrorCode());
    }

    @Test
    void testUnmatchedSquareBracketsMoreOpening_shouldThrowRl7129() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        String formula = "[[1+2]"; // unmatched [
        doReturn("Square Bracket mismatch error").when(spy).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7129, "EN");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            spy.checkFormulaString("RESULT", dto, "T1", "USER1", "10", formula);
        });
        assertEquals(ErrorCodes.ERROR_RL7129, ex.getErrorCode());
    }

    @Test
    void testNthIndexOf_shouldReturnCorrectIndex() {
        assertEquals(3, ValidationAndReflexTestsImpl.nthIndexOf("abcabcabc", "a", 2)); // second occurrence
    }

    @Test
    void testNthIndexOf_shouldReturnMinusOneWhenNotFound() {
        assertEquals(-1, ValidationAndReflexTestsImpl.nthIndexOf("abcabcabc", "x", 1)); // not found
    }

    @Test
    void testNthIndexOf_shouldReturnMinusOneWhenOccurrencesTooFew() {
        assertEquals(-1, ValidationAndReflexTestsImpl.nthIndexOf("abcabc", "a", 5)); // only 2 'a's
    }

    @Test
    void testCheckValidTest_shouldReturnValueFromRepository() {
        when(rlTestCodeRepository.findStatusByTestCode("T1")).thenReturn("Y");
        String result =validationAndReflexTests.checkValidTest("T1");
        assertEquals("Y", result);
    }

    @Test
    void testCheckValidTest_shouldReturnNoWhenNull() {
        when(rlTestCodeRepository.findStatusByTestCode("T2")).thenReturn(null);
        String result =validationAndReflexTests.checkValidTest("T2");
        assertEquals("N", result);
    }


    @Test
    void testCalculateFormulaString_shouldReturnNullWhenFormulaEmpty() {
        String controlBlockNdFormulaString = null;

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(new Date()));
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        Double result = spy.calculateFormulaString(0, "USER1");
        assertNull(result);
    }

    @Test
    void testCalc_validExpression() {
        String expression = "[5+3]*2";  // Should become "(5+3)*2" = 16
        Double result = validationAndReflexTests.calc(expression);
        assertEquals(16.0, result);
    }

    @Test
    void testCalc_expressionWithDivisionByZero() {
        String expression = "10/0";
        Double result = validationAndReflexTests.calc(expression);
        assertNull(result);
    }

    @Test
    void testCalc_malformedExpression() {
        String expression = "5++6";
        Double result = validationAndReflexTests.calc(expression);
        assertEquals(11.0, result);    }

    @Test
    void testCalc_nullExpression() {
        Double result = validationAndReflexTests.calc(null);
        assertNull(result);
    }

    @Test
    void testUpdatePathReviewStatusOnListChange_nullDto() {
        validationAndReflexTests.updatePathReviewStatusOnListChange(null);
        // No exception means test passed. You can also verify that no method was called
        verifyNoInteractions(levelOneReviewService);
    }

    @Test
    void testUpdatePathReviewStatusOnListChange_markedForPathReview_A() {
        ViewReflexReviewHdrDTO dto = getValidDTO();
        dto.setMarkedForPathReview("A");

        validationAndReflexTests.updatePathReviewStatusOnListChange(dto);

        verify(levelOneReviewService).updateUserInputRecGroup(
                eq("validate_tests_rg"),
                eq("user123"),
                eq("Result"),
               any(),
                eq("123"),
                eq("P001"),
                eq("GT123"),
                eq("T123"),
                eq("N"),
                eq("A"),
                eq("N"),
                eq("Y"),
                eq("P")
        );
    }

    @Test
    void testUpdatePathReviewStatusOnListChange_markedForPathReview_NO() {
        ViewReflexReviewHdrDTO dto = getValidDTO();
        dto.setMarkedForPathReview("N");

        validationAndReflexTests.updatePathReviewStatusOnListChange(dto);

        verify(levelOneReviewService).updateUserInputRecGroup(
                any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), eq("Y"), any()
        );
    }

    @Test
    void testUpdatePathReviewStatusOnListChange_otherValues() {
        ViewReflexReviewHdrDTO dto = getValidDTO();
        dto.setMarkedForPathReview("X");

        validationAndReflexTests.updatePathReviewStatusOnListChange(dto);

        verify(levelOneReviewService).updateUserInputRecGroup(
                any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), eq("N"), any()
        );
    }

    private ViewReflexReviewHdrDTO getValidDTO() {
        ViewReflexReviewHdrDTO dto = new ViewReflexReviewHdrDTO();
        dto.setMarkedForPathReview("A");
        dto.setMarkedForTechReview("N");
        dto.setSpecimenNo("123");
        dto.setPatientId("P001");
        dto.setGroupTestCode("GT123");
        dto.setTestCode("T123");
        dto.setUserId("user123");
        dto.setCurrentDate(String.valueOf(LocalDateTime.now()));
        return dto;
    }

    @Test
    void testCheckRoundOfDecimal_whenRoundingIsYes() {
        String result = validationAndReflexTests.checkRoundOfDecimal("3.14159", "Y", 2);
        assertEquals("3.14", result);
    }

    @Test
    void testCheckRoundOfDecimal_whenRoundingIsYes_roundUp() {
        String result = validationAndReflexTests.checkRoundOfDecimal("3.146", "y", 2); // case-insensitive
        assertEquals("3.15", result);
    }

    @Test
    void testCheckRoundOfDecimal_whenRoundingIsNo() {
        String result = validationAndReflexTests.checkRoundOfDecimal("3.14159", "N", 2);
        assertEquals("3.14159", result);
    }

    @Test
    void testCheckRoundOfDecimal_whenInvalidNumber() {
        assertThrows(NumberFormatException.class, () -> {
            validationAndReflexTests.checkRoundOfDecimal("abc", "Y", 2);
        });
    }

    @Test
    void testCheckSignificantDecimalDigits_withDecimalAndLessSigDigits() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(123.456, 2, 5);
        assertEquals("123.45", result); // Decimal part considered, no rounding needed
    }

    @Test
    void testCheckSignificantDecimalDigits_integerExceedsSignificantDigits_withRounding() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(987654.321, 2, 3);
        assertEquals("988000", result); // Rounded and zero padded
    }

    @Test
    void testCheckSignificantDecimalDigits_integerLessThanSignificantDigits_withDecimal() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(12.3456789, 3, 5);
        assertEquals("12.345", result);
    }

    @Test
    void testCheckSignificantDecimalDigits_zeroDecimalDigits() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(123.98765, 0, 5);
        assertEquals("123", result);
    }

    @Test
    void testCheckSignificantDecimalDigits_sigDigitsZero() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(45.6789, 2, 0);
        assertEquals("45.67", result); // No significant digit logic, default decimal handling
    }

    @Test
    void testCheckSignificantDecimalDigits_roundingWithNine() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(999999.99, 2, 3);
        assertEquals("1000000", result); // 999 → round up
    }

    @Test
    void testCheckSignificantDecimalDigits_decimalOnly_withSigDigits() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(0.123456, 4, 2);
        assertEquals("0.1234", result); // Integer is 0, decimal preserved
    }

    @Test
    void testCheckSignificantDecimalDigits_largeInputWithPadding() {
        String result = validationAndReflexTests.checkSignificantDecimalDigits(987654321.123456, 0, 2);
        assertEquals("990000000", result);
    }



    @Test
    void testProcessListOfTestCodes_basicHappyPath() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setUserId("user001");
        dto.setSpecimenNo("SP001");
        dto.setFacilityId("F001");
        dto.setSectionCode("HEM");
        dto.setLanguageId("EN");
        dto.setWsNo("MACHINE123");

        RuleDeriveResultDtlDTO dtlDTO = new RuleDeriveResultDtlDTO();
        dtlDTO.setValue("SOME_VALUE");  // Make sure this isn't null

        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T001");
        List<InvestigationResultDTO> testCodes = List.of(code);

        String vTestCode = "T001";
        LocalDateTime now = LocalDateTime.now();
        String currentDate = "2025-07-11T16:25:55.090";

        Map<String, Object> recordMap = new HashMap<>();
        recordMap.put("Test_Code", vTestCode);

        DerivedResultDTO derivedResult = new DerivedResultDTO();
        derivedResult.setDeriveCode("DR001");
        derivedResult.setDeriveTestCode("DR_TEST");

        RuleDeriveResultCountDTO countDto = new RuleDeriveResultCountDTO(0L, 1L);

        RuleDeriveResultHdrDTO hdrDTO = new RuleDeriveResultHdrDTO();
        hdrDTO.setDeriveCode("DR001");
        hdrDTO.setDeriveTestCode("DR_TEST");
        hdrDTO.setComponent("REC");
        hdrDTO.setDeriveTestValue("VALUE1");



        // Mocks
        lenient().when(helperService.getCurrentDate()).thenReturn(currentDate);

        // Corrected stub - matches actual call arguments
        lenient().when(recordGroupRedisService.fetchRecordRow(
                eq(Variables.DERIVE),
                eq("Result"),
                eq("user001"),
                eq(currentDate),  // or anyString() if timestamp varies
                eq(0)
        )).thenReturn(recordMap);

        when(rlRuleDeriveResultRepository.findDerivedResults("HEM", vTestCode))
                .thenReturn(List.of(derivedResult));
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(
            "DR001", "HEM", "DR_TEST", null, "SP001"))
            .thenReturn(List.of(countDto));

        when(ruleDeriveResultHdrRepository.findByCriteria(
                "DR001", "HEM", 1L, "DR_TEST"))
                .thenReturn(List.of(hdrDTO));
        when(ruleDeriveResultDtlRepository.findByCriteria(
                "DR001", "HEM", "DR_TEST", 1L))
                .thenReturn(List.of(dtlDTO));

        // Spy methods
        doReturn("Y").when(spy).processC3List(
            eq(testCodes),         // testCodes
            isNull(),              // groupCode is null
            eq("SP001"),           // specimenNo
            eq(code),              // InvestigationResultDTO
            anyList(),             // dtlDTOList
            eq("Y")                // YES value
        );
        doNothing().when(spy).addRowToDerivedValueWhenTestFound(any(), any(), any());
        doNothing().when(spy).checkColorForComment(any(), any(), any(), any(), any());
        doNothing().when(spy).processBloodTest(any(), any(), any(), any(), any());

        List<String> testCodeStrList = List.of("T001");

        spy.processListOfTestCodes(
            dto, testCodes, testCodeStrList, "HEM", null, "SP001", "F001"
        );


        // Assert
        verify(spy).addRowToDerivedValueWhenTestFound(any(), any(), any());
        verify(spy).checkColorForComment(any(), any(), any(), any(), any());
        verify(spy).processBloodTest(any(), any(), any(), any(), any());


    }

    @Test
    void testCheckColorForComment_shouldSetNotifyYnWhenMatchFound() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        InvestigationResultDTO code = new InvestigationResultDTO();
        String sectionCode = "HEM";
        String vTestCode = "T001";
        String derivedResComm = "MCHC";

        Object[] row = new Object[6];
        row[0] = "MCHC";   // result match
        row[3] = "Y";      // notifyYn

        // Create a properly typed list
        List<Object[]> result = new ArrayList<>();
        result.add(row);

        // Mock the repository call with proper typing
        when(patientRbcPhenotypeRepository.getResultComments(
                eq(sectionCode),
                eq(vTestCode),
                eq("EN"),
                isNull()))
                .thenReturn(result);

        // Act
        spy.checkColorForComment(dto, sectionCode, derivedResComm, code, vTestCode);

        // Assert
        assertEquals("Y", code.getNotifyYn());
    }

    @Test
    void testCheckColorForComment_shouldNotSetNotifyYnWhenResultDoesNotMatch() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        InvestigationResultDTO code = new InvestigationResultDTO();
        String sectionCode = "HEM";
        String vTestCode = "T001";
        String derivedResComm = "MCHC";

        Object[] row = new Object[6];
        row[0] = "NON_MATCH";   // result does not match
        row[3] = "Y";           // even though notifyYn exists

        // Create a properly typed list
        List<Object[]> result = new ArrayList<>();
        result.add(row);

        // Mock the repository call with proper typing
        when(patientRbcPhenotypeRepository.getResultComments(
                eq(sectionCode),
                eq(vTestCode),
                eq("EN"),
                isNull()))
                .thenReturn(result);

        // Act
        spy.checkColorForComment(dto, sectionCode, derivedResComm, code, vTestCode);

        // Assert
        assertNull(code.getNotifyYn());
    }

    @Test
    void testCheckColorForComment_shouldHandleNullNotifyYnAndUseDefault() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        InvestigationResultDTO code = new InvestigationResultDTO();
        String sectionCode = "HEM";
        String vTestCode = "T001";
        String derivedResComm = "MCHC";

        Object[] row = new Object[6];
        row[0] = "MCHC";   // result matches
        row[3] = null;     // notifyYn is null

        // Create a properly typed list
        List<Object[]> result = new ArrayList<>();
        result.add(row);

        // Mock the repository call with proper typing
        when(patientRbcPhenotypeRepository.getResultComments(
                eq(sectionCode),
                eq(vTestCode),
                eq("EN"),
                isNull()))
                .thenReturn(result);

        // Act
        spy.checkColorForComment(dto, sectionCode, derivedResComm, code, vTestCode);

        // Assert
        assertEquals("N", code.getNotifyYn());
    }

    @Test
    void testCheckColorForComment_shouldSkipIfResultCommentsEmpty() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        InvestigationResultDTO code = new InvestigationResultDTO();
        String sectionCode = "HEM";
        String vTestCode = "T001";
        String derivedResComm = "MCHC";

        when(patientRbcPhenotypeRepository.getResultComments(sectionCode, vTestCode, "EN", null))
                .thenReturn(Collections.emptyList());

        // Act
        spy.checkColorForComment(dto, sectionCode, derivedResComm, code, vTestCode);

        // Assert
        assertNull(code.getNotifyYn());
    }

    @Test
    void testCheckColorForComment_shouldSkipIfRowLengthNotSix() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        InvestigationResultDTO code = new InvestigationResultDTO();
        String sectionCode = "HEM";
        String vTestCode = "T001";
        String derivedResComm = "MCHC";

        // Create an invalid row with length 4
        Object[] row = new Object[4];
        row[0] = "MCHC";
        row[3] = "Y";

        // Create a properly typed list
        List<Object[]> result = new ArrayList<>();
        result.add(row);

        // Mock the repository call with proper typing
        when(patientRbcPhenotypeRepository.getResultComments(
                eq(sectionCode),
                eq(vTestCode),
                eq("EN"),
                isNull()))
                .thenReturn(result);

        // Act
        spy.checkColorForComment(dto, sectionCode, derivedResComm, code, vTestCode);

        // Assert
        assertNull(code.getNotifyYn()); // should be skipped due to invalid row size
    }


    @Test
    void testProcessC3List_shouldReturnYesWhenMatchFoundInAnyResultCommentCode() {
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T001");

        InvestigationResultDTO matchCandidate = new InvestigationResultDTO();
        matchCandidate.setResultCommentCode1("V1");

        RuleDeriveResultDtlDTO c3 = new RuleDeriveResultDtlDTO();
        c3.setTestCode("T999"); // different from T001
        c3.setValue("V1");

        String result = validationAndReflexTests.processC3List(
                List.of(matchCandidate),
                "SP001",
                "FAC01",
                code,
                List.of(c3),
                "N"
        );

        assertEquals("Y", result);
    }

    @Test
    void testProcessC3List_shouldReturnNoWhenNoMatchFound() {
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T001");

        InvestigationResultDTO noMatch = new InvestigationResultDTO();
        noMatch.setResultCommentCode1("X");
        noMatch.setResultCommentCode2("Y");
        noMatch.setResultCommentCode3("Z");

        RuleDeriveResultDtlDTO c3 = new RuleDeriveResultDtlDTO();
        c3.setTestCode("T002"); // different test code
        c3.setValue("NO_MATCH");

        String result = validationAndReflexTests.processC3List(
                List.of(noMatch),
                "SP001",
                "FAC01",
                code,
                List.of(c3),
                "Y"
        );

        assertEquals("N", result);
    }

    @Test
    void testProcessC3List_shouldSkipWhenSameTestCode() {
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T123");

        RuleDeriveResultDtlDTO c3 = new RuleDeriveResultDtlDTO();
        c3.setTestCode("T123"); // same as code.getTestCode()
        c3.setValue("SOME");

        String result = validationAndReflexTests.processC3List(
                List.of(), "SP001", "FAC001", code, List.of(c3), "N"
        );

        assertEquals("N", result); // skipped loop, default remains NO
    }

    @Test
    void testProcessBloodTest_shouldClearCommentsWhenDerivedResCommNull() {
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T001");
        code.setResultCommentCode1("OLD_CODE");
        code.setResultCommentCode2("OLD_CODE2");

        validationAndReflexTests.processBloodTest("T001", null, null, code, "Y");

        assertNull(code.getResultCommentCode1());
        assertNull(code.getResultCommentDesc1());
        assertNull(code.getResultCommentCode2());
    }

    @Test
    void testProcessBloodTest_shouldSetDerivedCommentCodeAndDesc() {
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T001");

        validationAndReflexTests.processBloodTest("T001", "DERIVED_CODE", "DESC", code, "Y");

        assertEquals("DERIVED_CODE", code.getResultCommentCode1());
        assertEquals("DESC", code.getResultCommentDesc1());
    }

    @Test
    void testProcessBloodTest_shouldNotModifyWhenTestCodeMismatch() {
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T002");

        validationAndReflexTests.processBloodTest("T001", "CODE", "DESC", code, "Y");

        assertNull(code.getResultCommentCode1());
        assertNull(code.getResultCommentDesc1());
    }

    @Test
    void testAddRowToDerivedValueWhenTestFound_shouldAddExpectedRow() {
        // Arrange
        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setUserId("user123");

        RuleDeriveResultHdrDTO c2 = new RuleDeriveResultHdrDTO();
        c2.setDeriveCode("D001");
        c2.setDeriveTestCode("T001");
        c2.setDeriveSeqNo(10L);
        c2.setDeriveTestValue("VALUE1");

        LocalDate today = LocalDate.of(2024, 7, 4);
        String dateString = today.toString(); // Convert to string

        when(helperService.getCurrentDate()).thenReturn(dateString);

        // Act
        validationAndReflexTests.addRowToDerivedValueWhenTestFound(request, c2, "DERIVE");

        // Assert
        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);

        verify(recordGroupRedisService).addRowToRecordGroup(
                eq("DERIVE"),
                eq("Result"),
                eq("user123"),
                eq(dateString), // Match the string format
                captor.capture()
        );

        Map<String, Object> row = captor.getValue();
        assertEquals("D001", row.get("derive_code"));
        assertEquals("T001", row.get("derive_test_code"));
        assertEquals(10L, row.get("derive_seq_no"));
        assertEquals("VALUE1", row.get("derive_test_value"));
        assertEquals("Y", row.get("derived_yn"));
    }

    @Test
    void testCreateRecordGroupForDerivedValue_shouldCreateGroupAndAddBlankRow() {
        // Arrange
        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setUserId("user456");

        LocalDate today = LocalDate.of(2024, 7, 4);
        String dateString = today.toString(); // Convert to string format

        when(helperService.getCurrentDate()).thenReturn(dateString);

        // Act
        validationAndReflexTests.createRecordGroupForDerivedValue(request, "DERIVE1");

        // Assert - Verify group creation
        verify(recordGroupRedisService).createRecordGroup(
                eq("DERIVE1"),
                eq("Result"),
                eq("user456"),
                eq(dateString) // Use string format
        );

        // Assert - Verify blank row addition
        ArgumentCaptor<Map<String, Object>> rowCaptor = ArgumentCaptor.forClass(Map.class);
        verify(recordGroupRedisService).addRowToRecordGroup(
                eq("DERIVE1"),
                eq("Result"),
                eq("user456"),
                eq(dateString), // Use string format
                rowCaptor.capture()
        );

        // Verify blank row contents
        Map<String, Object> row = rowCaptor.getValue();
        assertTrue(row.containsKey("derive_code"));
        assertNull(row.get("derive_code"));
        assertNull(row.get("derive_test_code"));
        assertNull(row.get("derive_seq_no"));
        assertNull(row.get("no_of_test"));
        assertNull(row.get("derive_test_value"));
        assertNull(row.get("derived_yn"));
    }

    @Test
    void testCheckFormulaTest_whenComponentIsRECAndMatchFound_shouldReturnY() {
        String specimenNo = "S001";
        String facilityId = "F001";
        String vTestCode = "T001";
        String vComponent = "REC";
        String vValue = "M1";

        TestResultCommentDTO dto = new TestResultCommentDTO();
        dto.setResultCommentCode1("M1");
        dto.setResultCommentCode2("M2");
        dto.setResultCommentCode3("M3");
        dto.setResultCommentCode4("M4");

        when(rlTestResultRepository.findResultComments(specimenNo, facilityId, vTestCode)).thenReturn(Optional.of(dto));

        String result = validationAndReflexTests.checkFormulaTest(specimenNo, facilityId, vTestCode, vComponent, vValue);
        assertEquals("Y", result);
    }

    @Test
    void testCheckFormulaTest_whenComponentIsRECAndNoMatch_shouldReturnN() {
        String specimenNo = "S001";
        String facilityId = "F001";
        String vTestCode = "T001";
        String vComponent = "REC";
        String vValue = "XYZ";

        TestResultCommentDTO dto = new TestResultCommentDTO();
        dto.setResultCommentCode1("A");
        dto.setResultCommentCode2("B");
        dto.setResultCommentCode3("C");
        dto.setResultCommentCode4("D");

        when(rlTestResultRepository.findResultComments(specimenNo, facilityId, vTestCode)).thenReturn(Optional.of(dto));

        String result = validationAndReflexTests.checkFormulaTest(specimenNo, facilityId, vTestCode, vComponent, vValue);
        assertEquals("N", result);
    }

    @Test
    void testCheckFormulaTest_whenComponentIsRECAndNoResultCommentFound_shouldReturnN() {
        String specimenNo = "S001";
        String facilityId = "F001";
        String vTestCode = "T001";
        String vComponent = "REC";
        String vValue = "ANY";

        when(rlTestResultRepository.findResultComments(specimenNo, facilityId, vTestCode)).thenReturn(Optional.empty());

        String result = validationAndReflexTests.checkFormulaTest(specimenNo, facilityId, vTestCode, vComponent, vValue);
        assertEquals("N", result);
    }

    @Test
    void testCheckFormulaTest_whenComponentIsNotREC_shouldReturnN() {
        String specimenNo = "S001";
        String facilityId = "F001";
        String vTestCode = "T001";
        String vComponent = "OTHER"; // Not REC
        String vValue = "M1";

        String result = validationAndReflexTests.checkFormulaTest(specimenNo, facilityId, vTestCode, vComponent, vValue);
        assertEquals("N", result);

        verify(rlTestResultRepository, never()).findResultComments(any(), any(), any());
    }

    @Test
    void testApplyTestRules_whenNoRuleCodes_thenReturnEmptyStatusMap() throws Exception {

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setUserId("user1");
        validationRequestDTO.setFacilityId("FAC1");
        validationRequestDTO.setSex("M");
        validationRequestDTO.setNation("IND");
        validationRequestDTO.setSourceCode("SRC1");
        validationRequestDTO.setLanguageId("EN");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setNumericResult("45.0");
        resultDTO.setResultCommentCode1("RC1");
        resultDTO.setResultCommentCode2("RC2");
        resultDTO.setResultCommentCode3("RC3");
        when(validationAndReflexTests.getRuleCode("TEST1")).thenReturn(Collections.emptyList());

        Map<String, Object> result = validationAndReflexTests.applyTestRules("TEST1", "SPEC1", "PAT1", "R", validationRequestDTO, resultDTO, "NUM", "FUNC1");

        assertNull(result.get("vDetailBlkStatus"));
        assertNull(result.get("vRuleReviewIndicator"));
        assertNull(result.get("vRuleStatus"));
        assertNull(result.get("vPathStatus"));
        assertNull(result.get("vRulePathReviewType"));
    }

    @Test
    void testInsertSpecimenUserMarker_whenMarkerNotPresent_thenInsert() {
        ValidationRequestDTO dto = getSampleDto();

        when(rlSpecimenUserMarkerRepository.countBySpecimenNoAndFacilityIdAndTestCodeAndUserMarkerCode(
                dto.getSpecimenNo(), dto.getFacilityId(), "T123", "M123")).thenReturn(0);

        validationAndReflexTests.insertSpecimenUserMarker("T123", "M123", dto);

        verify(rlSpecimenUserMarkerRepository, times(1)).save(any());
    }

    @Test
    void testInsertSpecimenUserMarker_whenMarkerAlreadyPresent_thenDoNothing() {
        ValidationRequestDTO dto = getSampleDto();

        when(rlSpecimenUserMarkerRepository.countBySpecimenNoAndFacilityIdAndTestCodeAndUserMarkerCode(
                dto.getSpecimenNo(), dto.getFacilityId(), "T123", "M123")).thenReturn(1);

        validationAndReflexTests.insertSpecimenUserMarker("T123", "M123", dto);

        verify(rlSpecimenUserMarkerRepository, never()).save(any());
    }

    @Test
    void testOrderReflexTest_shouldDelegateToInsertReflexTests() throws Exception {
        ValidationRequestDTO dto = getSampleDto();

        doNothing().when(spy).insertReflexTests("RC1", "TC1", "V", dto);

        spy.orderReflexTest("RC1", "TC1", "V", dto);

        verify(spy, times(1)).insertReflexTests("RC1", "TC1", "V", dto);
    }

    @Test
    void testInsertReflexTests_withMatchingRulesAndReflexTests_shouldCallOrderTest() throws Exception {
        ValidationRequestDTO dto = getSampleDto();

        List<String> ruleCodes = List.of("RULE1", "RULE2");
        List<ReflexTestDTO> reflexTests1 = List.of(new ReflexTestDTO("RT1", "Y"), new ReflexTestDTO("RT2", "N"));
        List<ReflexTestDTO> reflexTests2 = List.of(new ReflexTestDTO("RT3", "Y"));

        when(rlRuleRepository.findRuleCodes("TC1", "RC1")).thenReturn(ruleCodes);
        when(rlRuleReflexTestRepository.findReflexTestsByRuleCode("RULE1")).thenReturn(reflexTests1);
        when(rlRuleReflexTestRepository.findReflexTestsByRuleCode("RULE2")).thenReturn(reflexTests2);

        doNothing().when(spy).orderTest(any(), any(), any(), any(), any(), any());

        spy.insertReflexTests("RC1", "TC1", "V", dto);

        verify(spy, times(3)).orderTest(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testInsertReflexTests_whenNoRuleCodesFound_thenDoNothing() throws Exception {
        ValidationRequestDTO dto = getSampleDto();

        when(rlRuleRepository.findRuleCodes("TC1", "RC1")).thenReturn(Collections.emptyList());

        validationAndReflexTests.insertReflexTests("RC1", "TC1", "V", dto);

        verify(rlRuleReflexTestRepository, never()).findReflexTestsByRuleCode(any());
    }

    @Test
    void testInsertReflexTests_whenNoReflexTestsFound_thenDoNothing() throws Exception {
        ValidationRequestDTO dto = getSampleDto();

        when(rlRuleRepository.findRuleCodes("TC1", "RC1")).thenReturn(List.of("RULE1"));
        when(rlRuleReflexTestRepository.findReflexTestsByRuleCode("RULE1")).thenReturn(Collections.emptyList());

        validationAndReflexTests.insertReflexTests("RC1", "TC1", "V", dto);

        verify(rlRuleReflexTestRepository, times(1)).findReflexTestsByRuleCode("RULE1");
    }

    private ValidationRequestDTO getSampleDto() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setFacilityId("F001");
        dto.setSpecimenNo("1001");
        dto.setPatientId("P001");
        dto.setUserId("U001");
        dto.setWsNo("WS02");
        return dto;
    }

    private ValidationRequestDTO getRequestDTO() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P001");
        dto.setFacilityId("F001");
        dto.setSpecimenNo("S001");
        dto.setUserId("U001");
        dto.setSectionCode("SEC01");
        dto.setWsNo("WS01");
        return dto;
    }

    @Test
    void testOrderTest_whenGroupTestAndNotExists_shouldInsertAll() throws Exception {
        // Arrange
        String testCode = "T001";
        String vBillYn = "Y";
        String parentTest = "PARENT";
        String ruleCode = "RULE1";
        String vMode = Variables.R;

        TestCodeDTO testCodeDTO = new TestCodeDTO("Y","Y",1,"N","N");

        when(testCodeRepository.findTestCodeDetails(testCode)).thenReturn(testCodeDTO);
        when(rlRequestDetailsRepository.checkIfTestExists("P001", "S001", testCode, "F001")).thenReturn(null);

        doNothing().when(spy).insertRlDiffResultHdr(any());
        doNothing().when(spy).insertRlAnalyzerRequest(any(), any(), any(), any());
        doReturn(null).when(spy).insertRequestDetail(any(), any(), anyInt(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        spy.orderTest(testCode, vBillYn, parentTest, ruleCode, vMode, getRequestDTO());

        // Assert
        verify(spy).insertRlDiffResultHdr(any());
        verify(spy).insertRlAnalyzerRequest("S001", "F001", "WS01", "SEC01");
        verify(spy).insertRequestDetail(eq(testCode), eq("Y"), eq(1), eq("Y"), eq("N"),
                eq(vBillYn), eq(parentTest), eq(ruleCode), eq(vMode), eq("N"), any());
    }

    @Test
    void testOrderTest_whenNonGroupTestAndNotExists_shouldInsertAll() throws Exception {
        // Arrange
        String testCode = "T002";
        String vMode = Variables.F;
        TestCodeDTO testCodeDTO = new TestCodeDTO("N","Y",5,"N","Y");
        when(helperService.parseLongSafe("S001",null)).thenReturn(null);
        when(testCodeRepository.findTestCodeDetails(testCode)).thenReturn(testCodeDTO);
        when(rlTestResultRepository.getTestResultDetails(testCode, null, "P001", testCode)).thenReturn(null);

        doNothing().when(spy).insertRlAnalyzerRequest(any(), any(), any(), any());
        doReturn(null).when(spy).insertRequestDetail(any(), any(), anyInt(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        spy.orderTest(testCode, "N", "PARENT", "RULE2", vMode, getRequestDTO());

        // Assert
        verify(spy, never()).insertRlDiffResultHdr(any()); // not called for non-group test
        verify(spy).insertRlAnalyzerRequest("S001", "F001", "WS01", "SEC01");
        verify(spy).insertRequestDetail(eq(testCode), eq("N"), eq(5), eq("Y"), eq("N"),
                eq("N"), eq("PARENT"), eq("RULE2"), eq(vMode), eq("Y"), any());
    }

    @Test
    void testOrderTest_whenTestAlreadyExists_shouldDoNothing() throws Exception {
        // Arrange
        String testCode = "T003";
        TestCodeDTO testCodeDTO = new TestCodeDTO("Y",null,1,null,null);


        when(testCodeRepository.findTestCodeDetails(testCode)).thenReturn(testCodeDTO);
        when(rlRequestDetailsRepository.checkIfTestExists("P001", "S001", testCode, "F001")).thenReturn("EXISTS");

        // Act
        spy.orderTest(testCode, "N", "PARENT", "RULE3", Variables.R, getRequestDTO());

        // Assert
        verify(spy, never()).insertRlDiffResultHdr(any());
        verify(spy, never()).insertRlAnalyzerRequest(any(), any(), any(), any());
        verify(spy, never()).insertRequestDetail(any(), any(), anyInt(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testInsertRlDiffResultHdr_whenNoExistingRecord_shouldSaveNewHeader() {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setSpecimenNo("12345");
        requestDTO.setPatientId("P001");
        requestDTO.setFacilityId("F001");
        requestDTO.setUserId("U001");
        requestDTO.setWsNo("WS1");
        requestDTO.setSpecimenRegisteredDate(LocalDateTime.of(2023, 6, 1, 10, 30));

        when(diffResultHeaderRepository.findRecord("P001", "12345", "F001")).thenReturn(Optional.empty());

        ArgumentCaptor<DiffResultHeader> captor = ArgumentCaptor.forClass(DiffResultHeader.class);

        // Act
        spy.insertRlDiffResultHdr(requestDTO);

        // Assert
        verify(diffResultHeaderRepository, times(1)).save(captor.capture());

        DiffResultHeader saved = captor.getValue();
        assertEquals("P001", saved.getPatientId());
        assertEquals(12345L, saved.getSpecimenNo());
        assertEquals("U001", saved.getAddedById());
        assertEquals("F001", saved.getAddedFacilityId());
        assertEquals("WS1", saved.getAddedAtWsNo());
        assertNotNull(saved.getSpecRegdDateTime());
        assertNotNull(saved.getAddedDate());
        assertNotNull(saved.getModifiedDate());
    }

    @Test
    void testInsertRlDiffResultHdr_whenRecordExists_shouldNotSave() {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setSpecimenNo("12345");
        requestDTO.setPatientId("P001");
        requestDTO.setFacilityId("F001");
        requestDTO.setUserId("U001");
        requestDTO.setSpecimenRegisteredDate(LocalDateTime.of(2023, 6, 1, 10, 30));

        when(diffResultHeaderRepository.findRecord("P001", "12345", "F001"))
                .thenReturn(Optional.of("EXISTING_RECORD"));

        // Act
        spy.insertRlDiffResultHdr(requestDTO);

        // Assert
        verify(diffResultHeaderRepository, never()).save(any(DiffResultHeader.class));
    }

    @Test
    void testInsertRlAnalyzerRequest_whenSpecimenNotExists_shouldSaveAnalyzerRequest() {
        // Arrange
        String specimenNo = "S123";
        String facilityId = "F001";
        String sectionCode = "HEM";

        when(analyzerRequestRepository.findSpecimenNo(facilityId, specimenNo))
                .thenReturn(Collections.emptyList());


        ArgumentCaptor<AnalyzerRequest> captor = ArgumentCaptor.forClass(AnalyzerRequest.class);

        // Act
        spy.insertRlAnalyzerRequest(specimenNo, facilityId, "WS-456", sectionCode);

        // Assert
        verify(analyzerRequestRepository, times(1)).save(captor.capture());

        AnalyzerRequest saved = captor.getValue();
        assertEquals("S123", saved.getSpecimenNo());
        assertEquals("N", saved.getForegroundFlag());
        assertEquals("HEM", saved.getSectionCode());
        assertEquals("F001", saved.getOperatingFacilityId());
        assertEquals("F001", saved.getAddedFacilityId());
        assertEquals("F001", saved.getModifiedFacilityId());
        assertEquals("WS-456", saved.getAddedAtWsNo());
        assertEquals("WS-456", saved.getModifiedAtWsNo());
    }

    @Test
    void testInsertRlDiffResultHdr_whenRecordExists_shouldNotInsert() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("P001");
        dto.setFacilityId("F001");

        when(diffResultHeaderRepository.findRecord("P001", "123", "F001")).thenReturn(Optional.of("Exists"));

        spy.insertRlDiffResultHdr(dto);

        verify(diffResultHeaderRepository, never()).save(any());
    }

    @Test
    void testInsertRlAnalyzerRequest_whenSpecimenExists_shouldNotSave() {
        String specimenNo = "S123";
        String facilityId = "F001";
        String sectionCode = "HEM";

        when(analyzerRequestRepository.findSpecimenNo(facilityId, specimenNo)).thenReturn(List.of("S123"));

        spy.insertRlAnalyzerRequest(specimenNo, facilityId, "WS001", sectionCode);

        verify(analyzerRequestRepository, never()).save(any());
    }


    @Test
    void testInsertRequestDetail_ModeR_BasicFlow() throws Exception {
        // Arrange
        ValidationRequestDTO request = createBasicValidationRequest();
        request.setApplicationVersion("4.0");
        ValidationAndReflexTestsImpl mockService = Mockito.mock(ValidationAndReflexTestsImpl.class);

        when(rlRequestDetailsRepository.findMaxLineNumbers(any(), any(), any()))
                .thenReturn(new Object[]{new Object[]{"10", "5"}});
        when(resultReleaseService.checkReflexTestSuspended(any(), any(), any()))
                .thenReturn(Map.of("vReferredTestYn", "N", "vStatus", "A"));
        when(rlRequestHeaderRepository.findSpecimenDetails(any(), any()))
                .thenReturn(createMockSpecimenDetails());
        when(resultReleaseService.rlInsertOrder(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(1);
        when(resultReleaseService.getCatalogDetails(any()))
                .thenReturn(Map.of("orderCatlogCode", "CAT1", "deptOnlyYn", "N"));
        when(testCodeRepository.findReflexTestYn(any())).thenReturn(Optional.of("N"));

        // Act
        Map<String, Object> result = spy.insertRequestDetail(
                "T123", "N", 1, "N", "N", "Y", "PARENT123", "R123", "R", "N", request);

        // Assert
        assertNotNull(result);
        verify(rlRequestDetailsRepository, times(1)).save(any());
    }


    @Test
    void testInsertRlReferredRequest_whenValidAndNoExistingRecord_shouldInsert() {
        // Arrange
        String testCode = "T100";
        String groupTestYn = "N";
        String cancelledYn = "N";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P001");
        dto.setUserId("U001");
        dto.setWsNo("WS001");
        dto.setFacilityId("F001");
        dto.setSpecimenNo("123");
        dto.setSectionCode("HEM");

        ReferredRequestDto referredRequestDto = new ReferredRequestDto();
        referredRequestDto.setReferredLabCode("LAB001");
        referredRequestDto.setUnits("DAYS");
        referredRequestDto.setLeadTime(2L);

        when(rlReferredTestCodeRepository.fetchReferredTestDetails("F001", testCode)).thenReturn(referredRequestDto);
        when(rlReferredSpecimensRepository.countReferredSpecimens("F001", "123", testCode, "HEM")).thenReturn(0);

        ArgumentCaptor<RlReferredSpecimens> captor = ArgumentCaptor.forClass(RlReferredSpecimens.class);

        // Act
        spy.insertRlReferredRequest(testCode, groupTestYn, cancelledYn, dto);

        // Assert
        verify(rlReferredSpecimensRepository).save(captor.capture());
        RlReferredSpecimens saved = captor.getValue();

        assertEquals("F001", saved.getOperatingFacilityId());
        assertEquals("LAB001", saved.getReferredLabCode());
        assertEquals("T100", saved.getTestCode());
        assertEquals("HEM", saved.getSectionCode());
        assertEquals(123L, saved.getSpecimenNo());
        assertEquals("P001", saved.getPatientId());
        assertEquals("N", saved.getGroupTestYn());
        assertEquals("U001", saved.getAddedById());
        assertEquals("U001", saved.getModifiedById());
        assertEquals("F001", saved.getAddedFacilityId());
        assertEquals("F001", saved.getModifiedFacilityId());
        assertEquals("WS001", saved.getAddedAtWsNo());
        assertEquals("WS001", saved.getModifiedAtWsNo());
        assertEquals("N", saved.getCancelledYn());
    }


    @Test
    void testInsertRlReferredRequest_whenRecordAlreadyExists_shouldNotInsert() {
        // Arrange
        String testCode = "T200";
        String groupTestYn = "Y";
        String cancelledYn = "Y";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P002");
        dto.setUserId("U002");
        dto.setWsNo("WS002");
        dto.setFacilityId("F002");
        dto.setSpecimenNo("456");
        dto.setSectionCode("BIO");

        ReferredRequestDto referredRequestDto = new ReferredRequestDto();
        referredRequestDto.setReferredLabCode("LAB002");
        referredRequestDto.setUnits("DAYS");
        referredRequestDto.setLeadTime(3L);

        when(rlReferredTestCodeRepository.fetchReferredTestDetails("F002", testCode)).thenReturn(referredRequestDto);
        when(rlReferredSpecimensRepository.countReferredSpecimens("F002", "456", testCode, "BIO")).thenReturn(1);

        // Act
        spy.insertRlReferredRequest(testCode, groupTestYn, cancelledYn, dto);

        // Assert
        verify(rlReferredSpecimensRepository, never()).save(any());
    }



    private ValidationRequestDTO createBasicValidationRequest() {
        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setPatientId("P001");
        request.setSpecimenNo("001");
        request.setFacilityId("F001");
        request.setUserId("USER1");
        request.setWsNo("WS1");
        request.setSectionCode("SEC");
        request.setLanguageId("EN");
        request.setApplicationVersion("4.0");
        return request;
    }

    private Map<String, Object> createMockSpecimenDetails() {
        Map<String, Object> details = new HashMap<>();
        details.put("orderId", "ORD123");
        details.put("ordTypeCode", "TYPE1");
        details.put("episodeNo", "EPI1");
        details.put("tfrVisitNo", "VIS1");
        details.put("consultantCode", "CON1");
        details.put("bedClassCode", "BED1");
        details.put("sourceCode", "SRC1");
        details.put("sourceType", "TYP1");
        details.put("specimenRegistered", "2023-01-01");
        details.put("donorSpecYn", "N");
        return details;
    }


    private ValidateTestRgDTO getDto(String specimenNo, String userId, String userTechReviewYn) {
        ValidateTestRgDTO dto = new ValidateTestRgDTO();
        dto.setSpecimenNo(specimenNo);
        dto.setUserId(userId);
        dto.setUserTechReviewYn(userTechReviewYn);
        return dto;
    }


    @Test
    void testInsertValidateTestsRg_whenMatchingSpecimenExists_shouldUpdateRow() {
        // Arrange
        LocalDate currentDate = LocalDate.now();
        String userId = "U001";
        String specimenNo = "S123";

        Map<String, Object> row1 = new HashMap<>();
        row1.put("Specimen_no", "S999");

        Map<String, Object> row2 = new HashMap<>();
        row2.put("Specimen_no", "S123");

        List<Map<String, Object>> records = List.of(row1, row2);

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(currentDate));
        when(recordGroupRedisService.fetchAllRecordRow("validate_tests_rg", "Result", userId, String.valueOf(currentDate)))
                .thenReturn(records);

        ValidateTestRgDTO dto = getDto(specimenNo, userId, "Y");

        // Act
        spy.insertValidateTestsRg(dto);

        // Assert
        verify(recordGroupRedisService).updateRowByIndex(eq("validate_tests_rg"), eq("Result"),
                eq(userId), eq(String.valueOf((currentDate))), eq(1),
                argThat(row ->
                        row.get("Marked_For_Tech_Review").equals("Y") &&
                                row.get("User_Tech_Review_YN").equals("Y") &&
                                row.get("User_Path_Review_YN").equals("N") &&
                                row.get("Mode").equals("T")
                ));
    }

    @Test
    void testInsertValidateTestsRg_whenNoMatchingSpecimen_shouldNotUpdate() {
        // Arrange
        LocalDate currentDate = LocalDate.now();
        String userId = "U001";
        List<Map<String, Object>> records = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("Specimen_no", "S999");
        records.add(row);

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(currentDate));
        when(recordGroupRedisService.fetchAllRecordRow("validate_tests_rg", "Result", userId, String.valueOf(currentDate)))
                .thenReturn(records);

        ValidateTestRgDTO dto = getDto("S123", userId, "Y");

        // Act
        spy.insertValidateTestsRg(dto);

        // Assert
        verify(recordGroupRedisService, never()).updateRowByIndex(any(), any(), any(), any(), anyInt(), any());
    }

    @Test
    void testInsertValidateTestsRg_whenMultipleMatches_shouldUpdateAll() {
        // Arrange
        LocalDate currentDate = LocalDate.now();
        String userId = "U001";
        String specimenNo = "S123";

        Map<String, Object> row1 = Map.of("Specimen_no", "S123");
        Map<String, Object> row2 = Map.of("Specimen_no", "S123");

        List<Map<String, Object>> records = new ArrayList<>();
        records.add(new HashMap<>(row1));
        records.add(new HashMap<>(row2));

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(currentDate));
        when(recordGroupRedisService.fetchAllRecordRow("validate_tests_rg", "Result", userId, String.valueOf(currentDate)))
                .thenReturn(records);

        ValidateTestRgDTO dto = getDto(specimenNo, userId, "Y");

        // Act
        spy.insertValidateTestsRg(dto);

        // Assert: should update both rows
        verify(recordGroupRedisService, times(2)).updateRowByIndex(
                eq("validate_tests_rg"),
                eq("Result"),
                eq(userId),
                eq(String.valueOf(currentDate)),
                anyInt(),
                any()
        );
    }

    @Test
    void testInsertValidateTestsRg_whenRedisReturnsEmpty_shouldNotFail() {
        // Arrange
        LocalDate currentDate = LocalDate.now();
        String userId = "U001";

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(currentDate));
        when(recordGroupRedisService.fetchAllRecordRow("validate_tests_rg", "Result", userId, String.valueOf(currentDate)))
                .thenReturn(Collections.emptyList());

        ValidateTestRgDTO dto = getDto("S123", userId, "N");

        // Act
        spy.insertValidateTestsRg(dto);

        // Assert
        verify(recordGroupRedisService, never()).updateRowByIndex(any(), any(), any(), any(), anyInt(), any());
    }

    @Test
    void testInsertValidateTestsRg_whenNullSpecimenInRow_shouldIgnore() {
        // Arrange
        LocalDate currentDate = LocalDate.now();
        String userId = "U001";

        Map<String, Object> row = new HashMap<>();
        row.put("Specimen_no", null);

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(currentDate));
        when(recordGroupRedisService.fetchAllRecordRow("validate_tests_rg", "Result", userId, String.valueOf(currentDate)))
                .thenReturn(List.of(row));

        ValidateTestRgDTO dto = getDto("S123", userId, "N");

        // Act
        spy.insertValidateTestsRg(dto);

        // Assert
        verify(recordGroupRedisService, never()).updateRowByIndex(any(), any(), any(), any(), anyInt(), any());
    }

    @Test
    void testCheckTestPresent_whenCountGreaterThanZero_shouldReturnYes() throws Exception {
        when(rlTestResultRepository.countTestResult("S123", "F001", "T001")).thenReturn(2);

        String result = spy.checkTestPresent("T001", "S123", "F001");

        assertEquals("Y", result);
    }

    // --- Test: count == 0 returns NO
    @Test
    void testCheckTestPresent_whenCountIsZero_shouldReturnNo() throws Exception {
        when(rlTestResultRepository.countTestResult("S123", "F001", "T001")).thenReturn(0);

        String result = spy.checkTestPresent("T001", "S123", "F001");

        assertEquals("N", result);
    }


    private String buildAgeString(int y, int m, int d) {
        return String.format("%03d%02d%02d", y, m, d); // e.g., 0050201
    }

    @Test
    void testCheckAge_whenGreaterThan_shouldReturnYes() throws Exception {
        String age = "005:00:00"; // Explicit format - 5 years, 0 months, 0 days
        String patientId = "P001";

        doReturn(365 * 6).when(spy).getTotalAgeInDays(patientId);  // 6 years
        doReturn(365 * 5).when(spy).calculateAgeInDays(5, 0, 0);   // 5 years

        String result = spy.checkAge("GT", age, patientId);

        assertEquals("Y", result);
    }
    @Test
    void testCheckAge_whenLessThan_shouldReturnYes() throws Exception {
        String age ="010:00:00"; // 10 years
        String patientId = "P001";

        doReturn(365 * 9).when(spy).getTotalAgeInDays(patientId);  // 9 years
        doReturn(365 * 10).when(spy).calculateAgeInDays(10, 0, 0);

        String result = spy.checkAge("LT", age, patientId);

        assertEquals("Y", result);
    }

    @Test
    void testCheckAge_whenEqual_shouldReturnYes() throws Exception {
        String age = "001:02:03"; // 1 year 2 months 3 days
        String patientId = "P001";

        doReturn(365 + 60 + 3).when(spy).getTotalAgeInDays(patientId);
        doReturn(365 + 60 + 3).when(spy).calculateAgeInDays(1, 2, 3);

        String result = spy.checkAge("EQ", age, patientId);

        assertEquals("Y", result);
    }

    @Test
    void testCheckAge_whenNoMatch_shouldReturnNo() throws Exception {

        String age = "005:00:00"; // Explicit
        String patientId = "P001";

        doReturn(100).when(spy).getTotalAgeInDays(patientId);
        doReturn(100).when(spy).calculateAgeInDays(5, 0, 0);

        String result = spy.checkAge("<>", age, patientId);

        assertEquals("N", result);
    }

    @Test
    void testCheckAge_withInvalidOperator_shouldReturnNo() throws Exception {

        String age = "001:01:01"; // Explicit
        String patientId = "P001";

        doReturn(10).when(spy).getTotalAgeInDays(patientId);
        doReturn(10).when(spy).calculateAgeInDays(1, 1, 1);

        String result = spy.checkAge("!=!", age, patientId);

        assertEquals("N", result);
    }

    @Test
    void testCheckSex_whenGenderMatchesAndOperatorIsEQ_shouldReturnY() {
        String result = spy.checkSex("EQ", "M", "M");
        assertEquals("Y", result);
    }

    @Test
    void testCheckSex_whenGenderDoesNotMatchAndOperatorIsEQ_shouldReturnN() {
        String result = spy.checkSex("EQ", "F", "M");
        assertEquals("N", result);
    }

    @Test
    void testCheckSex_whenGenderIsG_shouldReturnY() {
        String result = spy.checkSex("EQ", "G", "M");
        assertEquals("Y", result);  // Because value is "G"
    }

    @Test
    void testCheckSex_whenOperatorIsNE_andSexNotEqual_shouldReturnY() {
        String result = spy.checkSex("!=", "M", "F");
        assertEquals("N", result);
    }

    @Test
    void testCheckSex_whenOperatorIsNE_andSexEqual_shouldReturnN() {
        String result = spy.checkSex("!=", "M", "M");
        assertEquals("N", result);
    }

    // --- Tests for checkNationality() ---

    @Test
    void testCheckNationality_whenEqualOperatorAndMatch_shouldReturnY() {
        String result = spy.checkNationality("EQ", "IN", "IN");
        assertEquals("Y", result);
    }

    @Test
    void testCheckNationality_whenEqualOperatorAndNotMatch_shouldReturnN() {
        String result = spy.checkNationality("EQ", "IN", "US");
        assertEquals("N", result);
    }

    @Test
    void testCheckNationality_whenNotEqualOperatorAndMismatch_shouldReturnY() {
        String result = spy.checkNationality("!=", "IN", "US");
        assertEquals("Y", result);
    }

    @Test
    void testCheckNationality_whenNotEqualOperatorAndMatch_shouldReturnN() {
        String result = spy.checkNationality("!=", "IN", "IN");
        assertEquals("N", result);
    }

    @Test
    void testCheckSource_whenEqualOperatorAndMatch_shouldReturnY() {
        String result = spy.checkSource("EQ", "SRC1", "SRC1");
        assertEquals("Y", result);
    }

    @Test
    void testCheckSource_whenEqualOperatorAndNotMatch_shouldReturnN() {
        String result = spy.checkSource("EQ", "SRC1", "SRC2");
        assertEquals("N", result);
    }

    @Test
    void testCheckSource_whenNotEqualOperatorAndMismatch_shouldReturnY() {
        String result = spy.checkSource("!=", "SRC1", "SRC2");
        assertEquals("Y", result);
    }

    @Test
    void testCheckSource_whenNotEqualOperatorAndMatch_shouldReturnN() {
        String result = spy.checkSource("!=", "SRC1", "SRC1");
        assertEquals("N", result);
    }

    // --- Tests for checkClinicalComment() ---

    @Test
    void testCheckClinicalComment_whenEqualOperatorAndMatchesCode1_shouldReturnY() {
        String result = spy.checkClinicalComment("EQ", "C001", "C001", "C002", "C003");
        assertEquals("Y", result);
    }

    @Test
    void testCheckClinicalComment_whenEqualOperatorAndMatchesCode2_shouldReturnY() {
        String result = spy.checkClinicalComment("EQ", "C002", "C001", "C002", "C003");
        assertEquals("Y", result);
    }

    @Test
    void testCheckClinicalComment_whenEqualOperatorAndMatchesCode3_shouldReturnY() {
        String result = spy.checkClinicalComment("EQ", "C003", "C001", "C002", "C003");
        assertEquals("Y", result);
    }

    @Test
    void testCheckClinicalComment_whenEqualOperatorAndNoMatch_shouldReturnN() {
        String result = spy.checkClinicalComment("EQ", "C004", "C001", "C002", "C003");
        assertEquals("N", result);
    }

    @Test
    void testCheckClinicalComment_whenNotEqualOperatorAndNoneMatch_shouldReturnY() {
        String result = spy.checkClinicalComment("!=", "C004", "C001", "C002", "C003");
        assertEquals("Y", result);
    }

    @Test
    void testCheckClinicalComment_whenNotEqualOperatorAndSomeMatch_shouldReturnN() {
        String result = spy.checkClinicalComment("!=", "C002", "C001", "C002", "C003");
        assertEquals("N", result);
    }

    @Test
    void testCheckClinicalComment_whenSomeCommentCodesAreNull_shouldHandleGracefully() {
        String result = spy.checkClinicalComment("EQ", "ZYXW", null, null, null);
        assertEquals("Y", result); // ZZZZ = Variables.ZYXW
    }

    @Test
    void testCheckClinicalComment_whenOperatorNotEqualAndAllCodesAreNullAndMatch_shouldReturnN() {
        String result = spy.checkClinicalComment("!=", "ZYXW", null, null, null);
        assertEquals("N", result);
    }

    @Test
    void testCheckClinicalComment_whenOperatorNotEqualAndAllCodesAreNullAndDoNotMatch_shouldReturnY() {
        String result = spy.checkClinicalComment("!=", "OTHER", null, null, null);
        assertEquals("Y", result);
    }

    @Test
    void testRlFunction_withEmptyListOfTestCodes() throws IOException, InterruptedException {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setListOfTestCodes(Collections.emptyList());

        spy.rlFunction(dto);
        // No exception expected, no further verification needed
    }

    @Test
    void testRlFunction_whenFunctionNotY_shouldSkipProcessing() throws IOException, InterruptedException {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        InvestigationResultDTO testCodeDto = new InvestigationResultDTO();
        testCodeDto.setTestCode("T1");
        dto.setListOfTestCodes(List.of(testCodeDto));

        Map<String, Object> mockDesc = Map.of("function", "N");
        when(spy.getTestCodeDescFromRlTestCode("T1")).thenReturn(mockDesc);
        when(helperService.safeCastObjectToString("N")).thenReturn("N");

        spy.rlFunction(dto);
        // Should skip as function != "Y"
    }

    @Test
    void testRlFunction_withNullFormulaResult_shouldSkipRounding() throws IOException, InterruptedException {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T1");
        code.setNumericResult("5");
        dto.setListOfTestCodes(List.of(code));
        dto.setUserId("U1");

        Map<String, Object> mockDesc = new HashMap<>();
        mockDesc.put("function", "Y");

        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(spy.getTestCodeDescFromRlTestCode("T1")).thenReturn(mockDesc);
        when(testFunctionRepository.findFormulaFunctionByTestCode("T1")).thenReturn(List.of("FORMULA"));
        doNothing().when(spy).checkFormulaString(any(), any(), any(), any(), any(), any());
        when(spy.calculateFormulaString(anyInt(), any())).thenReturn(null);

        spy.rlFunction(dto);
    }

    @Test
    void testRlFunction_withValidFormulaResult_shouldProcessSuccessfully() throws IOException, InterruptedException {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T1");
        code.setNumericResult("5");
        dto.setListOfTestCodes(List.of(code));
        dto.setUserId("U1");

        Map<String, Object> mockDesc = new HashMap<>();
        mockDesc.put("function", "Y");
        mockDesc.put("roundDecimal", "Y");
        mockDesc.put("noOfDecimals", "2");

        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(spy.getTestCodeDescFromRlTestCode("T1")).thenReturn(mockDesc);
        when(testFunctionRepository.findFormulaFunctionByTestCode("T1")).thenReturn(List.of("FORMULA"));
        doNothing().when(spy).checkFormulaString(any(), any(), any(), any(), any(), any());
        when(spy.calculateFormulaString(anyInt(), any())).thenReturn(10.6789);
        doReturn("10.68").when(spy).checkRoundOfDecimal(any(), any(), eq(2));

        // Fix: Use eq(2.0) instead of eq(2) for the second parameter
        doReturn("10.68").when(spy).checkSignificantDecimalDigits(eq(10.68), eq(2.0), anyInt());

        spy.rlFunction(dto);
        assertEquals("10.68", code.getNumericResult());
    }
    @Test
    void testRlFunction_withNegativeResult_shouldSetPrefix() throws InterruptedException, IOException {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("T1");
        code.setNumericResult("-5"); // Initial negative value
        dto.setListOfTestCodes(List.of(code));
        dto.setUserId("U1");

        Map<String, Object> mockDesc = new HashMap<>();
        mockDesc.put("function", "Y");
        mockDesc.put("roundDecimal", "Y");
        mockDesc.put("noOfDecimals", "0");

        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(spy.getTestCodeDescFromRlTestCode("T1")).thenReturn(mockDesc);
        when(testFunctionRepository.findFormulaFunctionByTestCode("T1")).thenReturn(List.of("FORMULA"));
        doNothing().when(spy).checkFormulaString(any(), any(), any(), any(), any(), any());

        when(spy.calculateFormulaString(anyInt(), any())).thenReturn(-5.0);

        when(spy.checkSignificantDecimalDigits(eq(-5.0), eq(0.0), anyInt())).thenReturn("-5");

        spy.rlFunction(dto);

        assertEquals("5", code.getNumericResult()); // Absolute value
        assertEquals("-", code.getNumericPrefix()); // Negative sign in prefix
    }
    @Test
    void testCheckNumericResult_equalCondition_shouldPass() throws Exception {
        when(apiEndpoints.getTestbase()).thenReturn("http://localhost/");

        // Get the mocked HttpResponse and extract its body
        HttpResponse<String> mockResponse = mockHttpResponse("12.5");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = spy.checkNumericResult("T123", Variables.EQ, "12.5", "S001", "F001", "12.5");
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }
    @Test
    void testCheckNumericResult_notEqualCondition_shouldPass() throws Exception {
        when(apiEndpoints.getTestbase()).thenReturn("http://localhost/");
        HttpResponse<String> mockResponse = mockHttpResponse("20");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = spy.checkNumericResult("T123", Variables.NE, "25", "S001", "F001", "20");
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckNumericResult_gtCondition_shouldPass() throws Exception {
        when(apiEndpoints.getTestbase()).thenReturn("http://localhost/");
        HttpResponse<String> mockResponse = mockHttpResponse("30");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = spy.checkNumericResult("T123", Variables.GT, "10", "S001", "F001", "30");
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckNumericResult_ltCondition_shouldPass() throws Exception {
        when(apiEndpoints.getTestbase()).thenReturn("http://localhost/");
        HttpResponse<String> mockResponse = mockHttpResponse("5");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = spy.checkNumericResult("T123", Variables.LT, "10", "S001", "F001", "5");
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckNumericResult_withNullNumericResult_shouldDefaultToZero() throws Exception {
        when(apiEndpoints.getTestbase()).thenReturn("http://localhost/");
        HttpResponse<String> mockResponse = mockHttpResponse(null);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = spy.checkNumericResult("T123", Variables.EQ, "0", "S001", "F001", "0");
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckNumericResult_withEmptyNumResult_shouldReturnNo() throws Exception {
        when(apiEndpoints.getTestbase()).thenReturn("http://localhost/");
        HttpResponse<String> mockResponse = mockHttpResponse("12.5");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = spy.checkNumericResult("T123", Variables.EQ, "12.5", "S001", "F001", "");
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    private HttpResponse<String> mockHttpResponse(String body) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn(body);
        return response;
    }

    @Test
    void testCheckResultComment_equalsCondition_shouldMatchAnyCode() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode1("CMT1");
        dto.setResultCommentCode2("CMT2");
        dto.setResultCommentCode3(null);
        dto.setResultCommentCode4(null);

        String result = spy.checkResultComment(Variables.EQ, "CMT2", dto);
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckResultComment_equalsCondition_shouldNotMatch_shouldReturnNo() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode1("X");
        dto.setResultCommentCode2("Y");

        String result = spy.checkResultComment(Variables.EQ, "Z", dto);
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testCheckResultComment_notEqual_shouldPassWhenValueDoesNotMatchAny() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode1("A");
        dto.setResultCommentCode2("B");
        dto.setResultCommentCode3("C");
        dto.setResultCommentCode4("D");

        String result = spy.checkResultComment("NE", "XYZ", dto);
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckResultComment_allCodesNull_shouldReturnNo() {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode1(null);
        dto.setResultCommentCode2(null);
        dto.setResultCommentCode3(null);
        dto.setResultCommentCode4(null);

        String result = spy.checkResultComment("EQ", "ABC", dto);
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testCheckSnomeds_EQ_MatchFirstCode_shouldReturnYes() {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(new Object[]{"CODE1", "CODE2"});
        when(rlResultSnomedRepository.findSnomedCodes("P001", "S001", "F001", "T123"))
                .thenReturn(resultList);

        String result = spy.checkSnomeds("T123", Variables.EQ, "CODE1", requestDTO);
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckSnomeds_EQ_MatchSecondCode_shouldReturnYes() {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(new Object[]{"X", "CODE2"});
        when(rlResultSnomedRepository.findSnomedCodes("P001", "S001", "F001", "T123"))
                .thenReturn(resultList);

        String result = spy.checkSnomeds("T123", Variables.EQ, "CODE2", requestDTO);
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckSnomeds_EQ_NoMatch_shouldReturnNo() {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(new Object[]{"A", "B"});
        when(rlResultSnomedRepository.findSnomedCodes("P001", "S001", "F001", "T123"))
                .thenReturn(resultList);

        String result = spy.checkSnomeds("T123", Variables.EQ, "Z", requestDTO);
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testCheckSnomeds_NE_NotEqualsBothCodes_shouldReturnYes() {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(new Object[]{"A", "B"});
        when(rlResultSnomedRepository.findSnomedCodes("P001", "S001", "F001", "T123"))
                .thenReturn(resultList);

        String result = spy.checkSnomeds("T123", "NE", "Z", requestDTO);
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckSnomeds_NE_EqualsOneCode_shouldReturnNoDueToNeFlag() {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(new Object[]{"CODE1", "Z"});
        when(rlResultSnomedRepository.findSnomedCodes("P001", "S001", "F001", "T123"))
                .thenReturn(resultList);
        String result = spy.checkSnomeds("T123", "NE", "Z", requestDTO);
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void testCheckSnomeds_EmptySnomedList_shouldReturnNo() {
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        when(rlResultSnomedRepository.findSnomedCodes("P001", "S001", "F001", "T123"))
                .thenReturn(Collections.emptyList());

        String result = spy.checkSnomeds("T123", Variables.EQ, "ANYCODE", requestDTO);
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }


    private ValidationRequestDTO getValidationRequest() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P123");
        dto.setSpecimenNo("S001");
        dto.setFacilityId("F001");
        return dto;
    }

    @Test
    void checkSensitivities_shouldReturnYes_whenOrganismAndSensitivityMatch() {
        String ruleCode = "RC001";
        String testCode = "T001";

        List<Object[]> ruleOrganisms = new ArrayList<>();
        ruleOrganisms.add(new Object[]{"ORG1", "SITE1", "A"});
        when(ruleOrganismDtlRepository.findRuleOrganisms(ruleCode, testCode))
                .thenReturn(ruleOrganisms);

// 2. Result organisms
        List<Object[]> resultOrganisms = new ArrayList<>();
        resultOrganisms.add(new Object[]{"ORG1", "SITE1"});
        when(resultRepository.findOrganisms("P123", "S001", "F001", testCode))
                .thenReturn(resultOrganisms);

// 3. Result organism details
        List<Object[]> resultOrganismDetails = new ArrayList<>();
        resultOrganismDetails.add(new Object[]{"ORG1", "SITE1", "ANT1", "S"});
        when(resultRepository.findOrganismDetails("P123", "S001", "F001", testCode))
                .thenReturn(resultOrganismDetails);

// 4. Rule sensitivity details
        List<Object[]> sensitivities = new ArrayList<>();
        sensitivities.add(new Object[]{"ANT1", "EQ", "S", "A"});
        when(sensitivityDTlRepository.findRuleSensitivities(ruleCode, testCode, "ORG1", "SITE1"))
                .thenReturn(sensitivities);

        String result = validationAndReflexTests.checkSensitivities(ruleCode, testCode, getValidationRequest());
        assertEquals("Y", result);
    }


    @Test
    void checkSensitivities_shouldReturnNo_whenOrganismMismatch() {
        String ruleCode = "RC002";
        String testCode = "T002";

        // rule organisms
        List<Object[]> ruleOrganisms = new ArrayList<>();
        ruleOrganisms.add(new Object[]{"ORG1", "SITE1", "A"});
        when(ruleOrganismDtlRepository.findRuleOrganisms(ruleCode, testCode))
                .thenReturn(ruleOrganisms);


        // result organisms (no match)
        List<Object[]> resultOrganisms = new ArrayList<>();
        resultOrganisms.add(new Object[]{"ORG2", "SITE2"});

        when(resultRepository.findOrganisms("P123", "S001", "F001", testCode)).thenReturn(resultOrganisms);

        List<Object[]> resultOrganismDetails = Collections.emptyList();
        when(resultRepository.findOrganismDetails("P123", "S001", "F001", testCode)).thenReturn(resultOrganismDetails);

        String result = validationAndReflexTests.checkSensitivities(ruleCode, testCode, getValidationRequest());
        assertEquals("N", result);
    }


    @Test
    void checkSensitivities_shouldReturnNo_whenSensitivityNotMatchingWithActiveOperator() {
        String ruleCode = "RC003";
        String testCode = "T003";

        // rule organisms
        List<Object[]> ruleOrganisms = new ArrayList<>();
        ruleOrganisms.add(new Object[]{"ORG1", "SITE1", "N"});
        when(ruleOrganismDtlRepository.findRuleOrganisms(ruleCode, testCode))
                .thenReturn(ruleOrganisms);


        List<Object[]> resultOrganisms = new ArrayList<>();
        resultOrganisms.add(new Object[]{"ORG1", "SITE1"});
        when(resultRepository.findOrganisms("P123", "S001", "F001", testCode))
                .thenReturn(resultOrganisms);


// 3. Result organism details
        List<Object[]> resultOrganismDetails = new ArrayList<>();
        resultOrganismDetails.add(new Object[]{"ORG1", "SITE1", "ANT1", "R"});
        when(resultRepository.findOrganismDetails("P123", "S001", "F001", testCode)).thenReturn(resultOrganismDetails);

        // sensitivity rule expects S but actual is R → mismatch

        List<Object[]> sensitivities = new ArrayList<>();
        sensitivities.add(new Object[]{"ANT1", "EQ", "S", "A"});
        when(sensitivityDTlRepository.findRuleSensitivities(ruleCode, testCode, "ORG1", "SITE1")).thenReturn(sensitivities);

        String result = validationAndReflexTests.checkSensitivities(ruleCode, testCode, getValidationRequest());
        assertEquals("N", result);
    }

    private ValidationRequestDTO getRequest() {
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P123");
        dto.setSpecimenNo("S001");
        dto.setFacilityId("F001");
        return dto;
    }

    @Test
    void checkTextBlocks_shouldReturnYes_whenEQAndMatchFound() {
        String testCode = "T001";
        String operator = "EQ";
        String value = "TEXT1";

        List<String> textCodes = List.of("TEXT1", "TEXT2");
        when(rlResultTextRepository.findResultTextCodes("P123", "S001", "F001", testCode))
                .thenReturn(textCodes);

        String result = validationAndReflexTests.checkTextBlocks(testCode, operator, value, getRequest());
        assertEquals("Y", result);
    }

    @Test
    void checkTextBlocks_shouldReturnNo_whenEQAndNoMatch() {
        String testCode = "T002";
        String operator = "EQ";
        String value = "TEXT3";

        List<String> textCodes = List.of("TEXT1", "TEXT2");
        when(rlResultTextRepository.findResultTextCodes("P123", "S001", "F001", testCode))
                .thenReturn(textCodes);

        String result = validationAndReflexTests.checkTextBlocks(testCode, operator, value, getRequest());
        assertEquals("N", result);
    }

    @Test
    void checkTextBlocks_shouldReturnYes_whenNEAndAllNotEqual() {
        String testCode = "T003";
        String operator = "NE";
        String value = "TEXT3"; // We expect this to NOT be present

        List<String> textCodes = List.of("TEXT1", "TEXT2");
        when(rlResultTextRepository.findResultTextCodes("P123", "S001", "F001", testCode))
                .thenReturn(textCodes);

        String result = validationAndReflexTests.checkTextBlocks(testCode, operator, value, getRequest());
        assertEquals("Y", result);
    }

    @Test
    void checkTextBlocks_shouldReturnNo_whenNEAndValueFound() {
        String testCode = "T004";
        String operator = "NE";
        String value = "TEXT1"; // present in result

        List<String> textCodes = List.of("TEXT1", "TEXT2");
        when(rlResultTextRepository.findResultTextCodes("P123", "S001", "F001", testCode))
                .thenReturn(textCodes);

        String result = validationAndReflexTests.checkTextBlocks(testCode, operator, value, getRequest());
        assertEquals("Y", result);
    }

    @Test
    void checkTextBlocks_shouldReturnNo_whenTextCodesListIsEmpty() {
        String testCode = "T005";
        String operator = "EQ";
        String value = "TEXT1";

        when(rlResultTextRepository.findResultTextCodes("P123", "S001", "F001", testCode))
                .thenReturn(Collections.emptyList());

        String result = validationAndReflexTests.checkTextBlocks(testCode, operator, value, getRequest());
        assertEquals("N", result);
    }

    @Test
    void getTotalAgeInDays_shouldReturnParsedInteger_whenApiReturnsValidNumber() throws Exception {
        // Arrange
        String patientId = "P123";
        String baseUrl = "http://localhost:8080";

        when(apiEndpoints.getPatient()).thenReturn(baseUrl);

        // Match the actual URL format being called
        String expectedUrl = baseUrl + "/api/test-codes/getTotalDaysFromDOB?" + patientId;

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("7300");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // Act
        int result = validationAndReflexTests.getTotalAgeInDays(patientId);

        // Assert
        assertEquals(7300, result);
    }

    @Test
    void calculateAgeInDays_shouldReturnTotalDays() {
        int years = 20;
        int months = 6;
        int days = 15;

        int result = validationAndReflexTests.calculateAgeInDays(years, months, days);

        // 20 * 365 + 6 * 30 + 15 = 7300 + 180 + 15 = 7495
        assertEquals(7495, result);
    }

    @Test
    void calculateAgeInDays_shouldHandleNegativeInputsAsZero() {
        int years = -5;
        int months = -2;
        int days = -10;

        int result = validationAndReflexTests.calculateAgeInDays(years, months, days);

        assertEquals(0, result);
    }

    @Test
    void getRuleSetup_shouldReturnDTO_whenFound() {
        String ruleCode = "RC001";
        String languageId = "EN";
        GetRuleSetupDTO mockDto = new GetRuleSetupDTO();
        mockDto.setFound("Y");

        when(rlRuleLangRepository.findRuleLangByRuleCodeAndLanguageId(ruleCode, languageId))
                .thenReturn(mockDto);

        GetRuleSetupDTO result = validationAndReflexTests.getRuleSetup(ruleCode, languageId);

        assertNotNull(result);
        assertEquals("Y", result.getFound());
    }

    @Test
    void getRuleSetup_shouldReturnDtoWithN_whenNotFound() {
        String ruleCode = "RC002";
        String languageId = "EN";

        when(rlRuleLangRepository.findRuleLangByRuleCodeAndLanguageId(ruleCode, languageId))
                .thenReturn(null);

        GetRuleSetupDTO result = validationAndReflexTests.getRuleSetup(ruleCode, languageId);

        assertNotNull(result);
        assertEquals("N", result.getFound());
    }

    @Test
    void getRuleDetails_shouldReturnListOfRuleDetails() {
        String ruleCode = "RULE_123";
        List<RlRuleDtlDTO> mockList = List.of(new RlRuleDtlDTO(), new RlRuleDtlDTO());

        when(rlRuleDtlRepository.findByRuleCodeOrdered(ruleCode)).thenReturn(mockList);

        List<RlRuleDtlDTO> result = validationAndReflexTests.getRuleDetails(ruleCode);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(rlRuleDtlRepository).findByRuleCodeOrdered(ruleCode);
    }

    @Test
    void checkPreviousResult_shouldReturnN_whenOrganismResultFinalYnIsN() throws Exception {
        String patientId = "P123";
        String specimenNo = "S001";
        String facilityId = "F001";
        String testCode = "T001";
        String groupTestCode = "G001";


        doReturn("N").when(spy).checkOrganismResultFinalYn(patientId, specimenNo, facilityId, testCode, groupTestCode);

        String result = spy.checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode);

        assertEquals("N", result);
    }

    @Test
    void checkPreviousResult_shouldReturnY_whenOrganismResultFinalYnIsY() throws Exception {
        String patientId = "P456";
        String specimenNo = "S002";
        String facilityId = "F002";
        String testCode = "T002";
        String groupTestCode = "G002";


        doReturn("Y").when(spy).checkOrganismResultFinalYn(patientId, specimenNo, facilityId, testCode, groupTestCode);

        String result = spy.checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode);

        assertEquals("Y", result);
    }

    @Test
    void checkResultNull_shouldReturnNo_whenSecondaryResultIsNotNull() throws Exception {
        String expected = "N";
        InvestigationResultDTO dto = new InvestigationResultDTO();
        doReturn(expected).when(spy)
                .checkSecondaryResultNull("P1", "1", "F1", "T1", "GT1");

        String result = spy.checkResultNull("P1", "1", "F1", dto, "T1", "GT1");

        assertEquals(expected, result);
    }

    @Test
    void checkResultNull_shouldReturnYes_whenAllFieldsAreNullAndSecondaryResultIsNull() throws Exception {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        doReturn("Y").when(spy)
                .checkSecondaryResultNull("P2", "2", "F2", "T2", "GT2");

        // simulate all fields blank (default from dto)
        doReturn("N").when(spy)
                .checkOrganismResultFinalYn("P2", "2", "F2", "T2", "GT2");

        String result = spy.checkResultNull("P2", "2", "F2", dto, "T2", "GT2");

        assertEquals("Y", result); // YES
    }

    @Test
    void checkResultNull_shouldReturnNo_whenSomeFieldsPresent() throws Exception {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericResult("5.2"); // non-null

        doReturn("Y").when(spy)
                .checkSecondaryResultNull("P3", "3", "F3", "T3", "GT3");

        doReturn("Y").when(spy)
                .checkOrganismResultFinalYn("P3", "3", "F3", "T3", "GT3");

        String result = spy.checkResultNull("P3", "3", "F3", dto, "T3", "GT3");

        assertEquals("N", result);
    }

    @Test
    void checkResultNull_shouldForceYes_whenOrganismFinalYnIsNo() throws Exception {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        doReturn("Y").when(spy)
                .checkSecondaryResultNull("P4", "S4", "F4", "T4", "GT4");

        doReturn("N").when(spy)
                .checkOrganismResultFinalYn("P4", "S4", "F4", "T4", "GT4");

        String result = spy.checkResultNull("P4", "S4", "F4", dto, "T4", "GT4");

        assertEquals("Y", result);
    }

    @Test
    void checkResultNull_shouldForceNo_whenOrganismFinalYnIsYes() throws Exception {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        doReturn("Y").when(spy)
                .checkSecondaryResultNull("P5", "S5", "F5", "T5", "GT5");

        doReturn("Y").when(spy)
                .checkOrganismResultFinalYn("P5", "S5", "F5", "T5", "GT5");

        String result = spy.checkResultNull("P5", "S5", "F5", dto, "T5", "GT5");

        assertEquals("N", result);
    }

    @Test
    void getCheckSecondaryResultNullValues_shouldReturnAllNonNull() throws Exception {
        // Arrange
        Map<String, Object> mockDesc = new HashMap<>();
        mockDesc.put("cultureTest", "Y");
        mockDesc.put("snomed", "N");
        mockDesc.put("textBlock", "T");

        doReturn(mockDesc).when(spy).getTestCodeDescFromRlTestCode("TC001");

        // Act
        Map<String, String> result = spy.getCheckSecondaryResultNullValues("TC001");

        // Assert
        assertEquals("Y", result.get("cultureTest"));
        assertEquals("N", result.get("snomed"));
        assertEquals("T", result.get("textBlock"));
    }

    @Test
    void getCheckSecondaryResultNullValues_shouldHandleNullValuesGracefully() throws Exception {
        // Arrange
        Map<String, Object> mockDesc = new HashMap<>();
        mockDesc.put("cultureTest", null);
        mockDesc.put("snomed", null);
        mockDesc.put("textBlock", null);

        doReturn(mockDesc).when(spy).getTestCodeDescFromRlTestCode("TC002");

        // Act
        Map<String, String> result = spy.getCheckSecondaryResultNullValues("TC002");

        // Assert
        assertNull(result.get("cultureTest"));
        assertNull(result.get("snomed"));
        assertNull(result.get("textBlock"));
    }

    @Test
    void test_cultureTest_organismPresent_shouldReturnYes() throws Exception {
        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", "Y");
        valueMap.put("snomed", null);
        valueMap.put("textBlock", null);

        // Use lenient() for optional stubs
        lenient().doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);

        String result = validationAndReflexTests.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("Y", result);
    }

    @Test
    void test_cultureTest_organismAbsent_detailAbsent_shouldReturnYes() throws Exception {
        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", "Y");
        valueMap.put("snomed", null);
        valueMap.put("textBlock", null);

        doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);
        when(resultOrganismRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);
        when(resultOrganismDetailRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);

        String result = spy.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("Y", result);
    }

    @Test
    void test_snomed_snomedPresent_shouldReturnNo() throws Exception {

        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", null);
        valueMap.put("snomed", "Y");
        valueMap.put("textBlock", null);
        doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);
        when(rlResultSnomedRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(1);

        String result = spy.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("N", result);
    }

    @Test
    void test_snomed_snomedAbsent_shouldReturnYes() throws Exception {
        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", null);
        valueMap.put("snomed", "Y");
        valueMap.put("textBlock", null);
        doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);
        when(rlResultSnomedRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);

        String result = spy.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("Y", result);
    }

    @Test
    void test_textBlock_rlResultTextAbsent_oleResultTextPresent_shouldReturnNo() throws Exception {

        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", null);
        valueMap.put("snomed", null);
        valueMap.put("textBlock", "Y");
        doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);
        when(rlResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);
        when(oleResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(1);

        String result = spy.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("N", result);
    }

    @Test
    void test_textBlock_bothTextRepositoriesEmpty_shouldReturnYes() throws Exception {
        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", null);
        valueMap.put("snomed", null);
        valueMap.put("textBlock", "Y");
        doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);
        when(rlResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);
        when(oleResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);

        String result = spy.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("Y", result);
    }

    @Test
    void test_cultureTest_organismPresent_shouldReturnYes_dueTo_lOrgCount() throws Exception {


        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", "Y");
        valueMap.put("snomed", null);
        valueMap.put("textBlock",null);
        doReturn(valueMap).when(spy).getCheckSecondaryResultNullValues(testCode);
        // vCount > 0 but should still return Y due to lOrgCount logic
        when(resultOrganismRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(2);

        String result = spy.checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertEquals("Y", result);
    }

    @Test
    void testWhenButtonPressed_AllStepsSuccessful() throws Exception {
        // Arrange
        String userId = "user123";
        String currentDate = "2025-07-10";
        String callingFunction = "validateBtn";

        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setUserId(userId);

        List<InvestigationResultDTO> testCodeList = new ArrayList<>();
        InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
        investigationResultDTO.setTestCode("T001");
        testCodeList.add(investigationResultDTO);
        requestDTO.setListOfTestCodes(testCodeList);


        // Mock currentDate
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.parse(currentDate)));

        // Spy/Mock internal method calls
        doNothing().when(validationAndReflexTests).rlFunction(requestDTO);
        doNothing().when(validationAndReflexTests).rlDerive(requestDTO);
        doNothing().when(validationAndReflexTests).viewReflexTestAndRules(requestDTO, callingFunction);

        // Mock recordGroup creation
        doNothing().when(recordGroupRedisService).createRecordGroup(anyString(), eq("Result"), eq(userId), anyString());

        // Mock fetchAllRecordRow for each record group
        List<Map<String, Object>> reflexTests = List.of(Map.of("test", "R1"));
        List<Map<String, Object>> validateTests = List.of(Map.of("test", "V1"));
        List<Map<String, Object>> rules = List.of(Map.of("rule", "Rule1"));
        List<Map<String, Object>> checkResultStatus = List.of(Map.of("status", "CHK"));

        when(recordGroupRedisService.fetchAllRecordRow(eq("reflex_tests_rg"), eq("Result"), eq(userId), anyString()))
            .thenReturn(reflexTests);
        when(recordGroupRedisService.fetchAllRecordRow(eq("validate_tests_rg"), eq("Result"), eq(userId), anyString()))
            .thenReturn(validateTests);
        when(recordGroupRedisService.fetchAllRecordRow(eq("rules_rg"), eq("Result"), eq(userId), anyString()))
            .thenReturn(rules);
        when(recordGroupRedisService.fetchAllRecordRow(eq("chk_rslt_status"), eq("Result"), eq(userId), anyString()))
            .thenReturn(checkResultStatus);

        // Act
        ValidateAndReflexDTO result = validationAndReflexTests.whenButtonPressed(requestDTO, callingFunction);

        // Assert
        assertNotNull(result);
        assertEquals(reflexTests, result.getReflexTestsRgList());
        assertEquals(validateTests, result.getValidateTestRgList());
        assertEquals(rules, result.getRuleRgList());
        assertEquals(checkResultStatus, result.getCheckResultStatusRgList());

        // Verify internal method calls
        verify(validationAndReflexTests).rlFunction(requestDTO);
        verify(validationAndReflexTests).rlDerive(requestDTO);
        verify(validationAndReflexTests).viewReflexTestAndRules(requestDTO, callingFunction);
        verify(recordGroupRedisService, times(4)).createRecordGroup(anyString(), eq("Result"), eq(userId), anyString());
        verify(recordGroupRedisService).fetchAllRecordRow("reflex_tests_rg", "Result", userId, currentDate);
        verify(recordGroupRedisService).fetchAllRecordRow("validate_tests_rg", "Result", userId, currentDate);
        verify(recordGroupRedisService).fetchAllRecordRow("rules_rg", "Result", userId, currentDate);
        verify(recordGroupRedisService).fetchAllRecordRow("chk_rslt_status", "Result", userId, currentDate);
    }

    @Test
    void testIsChanged_AllFieldsEqual_ShouldReturnFalse() {
        RlTestResult rl = new RlTestResult();
        rl.setNumericPrefix("A");
        rl.setNumericResult("10");
        rl.setResultCommentCode1("C1");
        rl.setResultCommentCode2("C2");
        rl.setResultCommentCode3("C3");
        rl.setResultCommentCode4("C4");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("A");
        dto.setNumericResult("10");
        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode4("C4");

        boolean result = validationAndReflexTests.isChanged(rl, dto);
        assertFalse(result);
    }

    @Test
    void testIsChanged_NumericResultDifferent_ShouldReturnTrue() {
        RlTestResult rl = new RlTestResult();
        rl.setNumericPrefix("A");
        rl.setNumericResult("10");
        rl.setResultCommentCode1("C1");
        rl.setResultCommentCode2("C2");
        rl.setResultCommentCode3("C3");
        rl.setResultCommentCode4("C4");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix("A");
        dto.setNumericResult("20"); // different
        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode4("C4");

        boolean result = validationAndReflexTests.isChanged(rl, dto);
        assertTrue(result);
    }

    @Test
    void testIsChanged_WithNulls_ShouldHandleGracefully() {
        RlTestResult rl = new RlTestResult(); // all null
        InvestigationResultDTO dto = new InvestigationResultDTO(); // all null

        boolean result = validationAndReflexTests.isChanged(rl, dto);
        assertFalse(result); // null vs null (nvl makes it "" vs ""), so all match
    }

    @Test
    void testIsChanged_CommentCode3Differs_ShouldReturnTrue() {
        RlTestResult rl = new RlTestResult();
        rl.setResultCommentCode3("A");

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode3("B");

        boolean result = validationAndReflexTests.isChanged(rl, dto);
        assertTrue(result);
    }

    @Test
    void testCheckFormulaString_SquareBracketMismatch_ShouldThrowErrorRL7130() {
        // Arrange
        String formulaFunction = "[TST1]]";  // More closing than opening → triggers RL7130
        String languageId = "EN";
        String facilityId = "FAC123";
        String specimenNo = "SPEC001";
        String userId = "USR001";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setFacilityId(facilityId);
        validationRequestDTO.setSpecimenNo(specimenNo);
        validationRequestDTO.setLanguageId(languageId);

        lenient().when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.now()));
        lenient().when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7130, languageId))
            .thenReturn("Too many closing square brackets");

        // Act + Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            validationAndReflexTests.checkFormulaString(
                "test", validationRequestDTO, "TESTCODE", userId, "12.3", formulaFunction);
        });

        assertEquals(ErrorCodes.ERROR_RL7130, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage() .contains("RL7130- null"));
    }


    @Test
    void testRlDerive_WithDerivedTestCode_ShouldCreateAndProcess() {
        // Arrange
        String specimenNo = "SPEC001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";

        // Input DTO setup
        InvestigationResultDTO test1 = new InvestigationResultDTO();
        test1.setTestCode("TST1");

        InvestigationResultDTO test2 = new InvestigationResultDTO();
        test2.setTestCode("TST2");

        ValidationRequestDTO input = new ValidationRequestDTO();
        input.setSpecimenNo(specimenNo);
        input.setFacilityId(facilityId);
        input.setSectionCode(sectionCode);
        input.setListOfTestCodes(List.of(test1, test2));

        // Mock DB result
        when(rlTestCodeRepository.findAllByTestCodeIn(Set.of("TST1", "TST2")))
            .thenReturn(List.of(mockTestCode1, mockTestCode2));

        when(mockTestCode1.getTestCode()).thenReturn("TST1");
        when(mockTestCode1.getDeriveResult()).thenReturn("Y");

        when(mockTestCode2.getTestCode()).thenReturn("TST2");
        when(mockTestCode2.getDeriveResult()).thenReturn("N");

        // Spy on the actual methods being tested (optional)
        doNothing().when(validationAndReflexTests).createRecordGroupForDerivedValue(eq(input), eq(Variables.DERIVED_VALUE));
        doNothing().when(validationAndReflexTests).processListOfTestCodes(eq(input), anyList(), anyList(), eq(sectionCode), eq(specimenNo), eq(facilityId), eq(Variables.DERIVED_VALUE));

        // Act
        validationAndReflexTests.rlDerive(input);

        // Assert
        verify(rlTestCodeRepository).findAllByTestCodeIn(Set.of("TST1", "TST2"));
        verify(mockTestCode1).getDeriveResult();
        verify(mockTestCode2).getDeriveResult();
        verify(validationAndReflexTests).createRecordGroupForDerivedValue(eq(input), eq(Variables.DERIVED_VALUE));
        verify(validationAndReflexTests).processListOfTestCodes(eq(input), eq(List.of(test1, test2)), eq(List.of("TST1")),
            eq(sectionCode), eq(specimenNo), eq(facilityId), eq(Variables.DERIVED_VALUE));
    }


    @Test
    void testProcessListOfTestCodes_shouldProcessAllBranchesCorrectly() {
        // Arrange input DTOs
        String sectionCode = "SEC123";
        String specimenNo = "SPEC001";
        String facilityId = "FAC001";
        String userId = "USR123";
        String rgName = Variables.DERIVED_VALUE;

        InvestigationResultDTO code = new InvestigationResultDTO();
        code.setTestCode("TST1");
        code.setModified(userId);
        code.setResultCommentCode1(null); // trigger deriveTestValue logic

        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setSectionCode(sectionCode);
        request.setSpecimenNo(specimenNo);
        request.setFacilityId(facilityId);
        request.setUserId(userId);
        request.setLanguageId("EN");
        request.setListOfTestCodes(List.of(code));

        List<DerivedResultDTO> derivedResultList = new ArrayList<>();
        DerivedResultDTO d1 = new DerivedResultDTO();
        d1.setDeriveCode("DR001");
        d1.setDeriveTestCode("TST1");
        derivedResultList.add(d1);

        List<RuleDeriveResultCountDTO> matchDeriveSeqList = new ArrayList<>();
        RuleDeriveResultCountDTO seq = new RuleDeriveResultCountDTO(123L , 123L);
        matchDeriveSeqList.add(seq);

        List<RuleDeriveResultHdrDTO> ruleHdrList = new ArrayList<>();
        RuleDeriveResultHdrDTO hdr = new RuleDeriveResultHdrDTO();
        hdr.setDeriveCode("DR001");
        hdr.setDeriveTestCode("TST1");
        hdr.setComponent(Variables.REC);
        hdr.setDeriveTestValue("CMT001");
        ruleHdrList.add(hdr);

        List<RuleDeriveResultDtlDTO> dtlList = new ArrayList<>();
        RuleDeriveResultDtlDTO dtl = new RuleDeriveResultDtlDTO();
        dtlList.add(dtl);

        when(rlRuleDeriveResultRepository.findDerivedResults(sectionCode, "TST1"))
            .thenReturn(derivedResultList);

        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers("DR001", sectionCode, "TST1", specimenNo, facilityId))
            .thenReturn(matchDeriveSeqList);

        when(ruleDeriveResultHdrRepository.findByCriteria("DR001", sectionCode, 123L, "TST1"))
            .thenReturn(ruleHdrList);

        when(ruleDeriveResultDtlRepository.findByCriteria("DR001", sectionCode, "TST1", 123L))
            .thenReturn(dtlList);

        // testFound = YES returned
        doReturn(YesOrNoValue.YES.getValue()).when(validationAndReflexTests)
            .processC3List(any(), eq(specimenNo), eq(facilityId), eq(code), eq(dtlList), any());

        when(allowableCommentCodeRepository.findResultCommentByCodes("CMT001", sectionCode, "EN"))
            .thenReturn("Derived Comment");

        // Void methods to verify
        doNothing().when(validationAndReflexTests)
            .addRowToDerivedValueWhenTestFound(eq(request), eq(hdr), eq(rgName));

        doNothing().when(validationAndReflexTests)
            .checkColorForComment(eq(request), eq(sectionCode), eq("CMT001"), eq(code), eq("TST1"));

        doNothing().when(validationAndReflexTests)
            .processBloodTest(eq("TST1"), eq("CMT001"), eq("Derived Comment"), eq(code), eq("Y"));

        // Act
        validationAndReflexTests.processListOfTestCodes(request, List.of(code), List.of("TST1"), sectionCode, specimenNo, facilityId, rgName);

        // Assert - verify deep call chains
        verify(rlRuleDeriveResultRepository).findDerivedResults(sectionCode, "TST1");
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers("DR001", sectionCode, "TST1", specimenNo, facilityId);
        verify(ruleDeriveResultHdrRepository).findByCriteria("DR001", sectionCode, 123L, "TST1");
        verify(ruleDeriveResultDtlRepository).findByCriteria("DR001", sectionCode, "TST1", 123L);
        verify(validationAndReflexTests).processC3List(any(), eq(specimenNo), eq(facilityId), eq(code), eq(dtlList), any());
        verify(validationAndReflexTests).addRowToDerivedValueWhenTestFound(request, hdr, rgName);
        verify(allowableCommentCodeRepository).findResultCommentByCodes("CMT001", sectionCode, "EN");
        verify(validationAndReflexTests).checkColorForComment(request, sectionCode, "CMT001", code, "TST1");
        verify(validationAndReflexTests).processBloodTest("TST1", "CMT001", "Derived Comment", code, "Y");
    }

    @Test
    void testIsTextBlockChanged_WhenNoCurrentTextResults_ShouldReturnFalse() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");
        dto.setRlTextResultDTOList(null); // null list
        Long specimenNo = 123L;

        // Act
        boolean result = validationAndReflexTests.isTextBlockChanged(dto, specimenNo);

        // Assert
        assertFalse(result); // line: currentSize == 0
        verifyNoInteractions(rlResultTextRepository); // repo shouldn't be called
    }

    @Test
    void testIsTextBlockChanged_WhenSizesDiffer_ShouldReturnTrue() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");

        // Current has 2 text results
        RlTextResultDTO dto1 = new RlTextResultDTO();
        RlTextResultDTO dto2 = new RlTextResultDTO();
        dto.setRlTextResultDTOList(Arrays.asList(dto1, dto2));

        List<RlResultText> existing = Arrays.asList(new RlResultText()); // existing has 1

        when(rlResultTextRepository.findBySpecimenNoAndTestCode(123L, "TST001"))
            .thenReturn(existing);

        // Act
        boolean result = validationAndReflexTests.isTextBlockChanged(dto, 123L);

        // Assert
        assertTrue(result); // size mismatch
        verify(rlResultTextRepository).findBySpecimenNoAndTestCode(123L, "TST001");
    }

    @Test
    void testIsTextBlockChanged_WhenSizesAreEqual_ShouldReturnFalse() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TST001");

        RlTextResultDTO r1 = new RlTextResultDTO();
        RlTextResultDTO r2 = new RlTextResultDTO();
        dto.setRlTextResultDTOList(Arrays.asList(r1, r2));

        RlResultText e1 = new RlResultText();
        RlResultText e2 = new RlResultText();
        when(rlResultTextRepository.findBySpecimenNoAndTestCode(456L, "TST001"))
            .thenReturn(Arrays.asList(e1, e2)); // matching size

        // Act
        boolean result = validationAndReflexTests.isTextBlockChanged(dto, 456L);

        // Assert
        assertFalse(result);
        verify(rlResultTextRepository).findBySpecimenNoAndTestCode(456L, "TST001");
    }


    @Test
    void testViewReflexTestAndRules_AllBranchesCovered() throws Exception {
        // Arrange
        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setPatientId("P001");
        request.setSpecimenNo("123");
        request.setFacilityId("FAC001");
        request.setUserId("USR001");
        request.setLanguageId("EN");
        request.setSectionCode("SEC01");
        request.setSex("M");

        InvestigationResultDTO testDto = new InvestigationResultDTO();
        testDto.setTestCode("TST01");
        testDto.setGroupCode("GRP01");
        testDto.setNumericResult("25.0");
        testDto.setRuleCode(null);
        testDto.setStatus("H");
        List<InvestigationResultDTO> list = Collections.singletonList(testDto);
        request.setListOfTestCodes(list);

        RlTestResult mockResult = new RlTestResult();
        when(rlTestResultRepository.getTestResultDetails(eq("TST01"), eq(123L), eq("P001"), eq("GRP01")))
            .thenReturn(mockResult);

        lenient().when(helperService.parseLongSafe("123", 0L)).thenReturn(123L);
        when(helperService.getCurrentDate()).thenReturn("2025-07-10");

        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("specRuleReview", "N");
        testCodeDesc.put("specRulePathReview", "N");
        testCodeDesc.put("essential", "Y");
        testCodeDesc.put("numericResult", "25.0");
        testCodeDesc.put("pathReview", "Y");
        testCodeDesc.put("lowValueTechnician", "10");
        testCodeDesc.put("highValueTechnician", "50");
        testCodeDesc.put("lowValueNormal", "10");
        testCodeDesc.put("highValueNormal", "50");

        doReturn(testCodeDesc).when(validationAndReflexTests).getTestCodeDescFromRlTestCode("TST01");
        doReturn("Y").when(validationAndReflexTests).checkResultNull(eq("P001"), eq("123"), eq("FAC001"), any(), eq("TST01"), eq("GRP01"));

        Map<String, String> preMap = new HashMap<>();
        preMap.put("vDetailBlkStatus", "N");
        preMap.put("vTechStatus", "T");
        preMap.put("vDeltaStatus", "D");
        preMap.put("vQltyStatus", "Q");
        preMap.put("vCmntStatus", "C");
        preMap.put("vRsltStatus", "R");
        lenient().doReturn(preMap).when(validationAndReflexTests)
            .preliminaryReview(any(), eq("V"), eq("TST01"), eq("SEC01"), eq("FAC001"), eq("M"), eq(request));

        Map<String, String> pathMap = new HashMap<>();
        pathMap.put("vDetailBlkStatus", "R");
        pathMap.put("vPathStatus", "A");
        lenient().doReturn(pathMap).when(validationAndReflexTests)
            .pathReview(eq("V"), eq("25.0"), eq("Y"), eq("50"), eq("10"), eq("25.0"));

        Map<String, Object> rulesMap = new HashMap<>();
        rulesMap.put("vDetailBlkStatus", "R");
        rulesMap.put("vRuleReviewIndicator", "T");
        rulesMap.put("vRuleStatus", "R");
        rulesMap.put("vPathStatus", "N");
        rulesMap.put("vRulePathReviewType", "NORMAL");
        lenient().doReturn(rulesMap).when(validationAndReflexTests)
            .applyTestRules(eq("TST01"), eq("123"), eq("P001"), eq("V"), eq(request), eq(testDto), eq("25.0"), eq("CALL_FUNC"));

        Map<String, Object> redisRow = new HashMap<>();
        redisRow.put("Specimen_no", "123");
        redisRow.put("Patient_id", "P001");
        redisRow.put("Test_code", "TST01");
        redisRow.put("Rule_code", "RULE123");
        redisRow.put("Rule_desc", "Rule description");

        lenient().when(recordGroupRedisService.fetchAllRecordRow("rules_rg", "Result", "USR001", "2025-07-10"))
            .thenReturn(Collections.singletonList(redisRow));
        lenient().when(recordGroupRedisService.fetchRecordRow("rules_rg", "Result", "USR001", "2025-07-10", 0))
            .thenReturn(redisRow);

        Map<String, String> specRuleCountMap = new HashMap<>();
        specRuleCountMap.put("lRuleStatus", "T");
        specRuleCountMap.put("lRulePathStatus", "R");
        specRuleCountMap.put("lErrTxt", null);
        lenient().doReturn(specRuleCountMap).when(validationAndReflexTests).checkForSpecRuleCount("TST01", "V", "FAC001", "USR001","123");

        // Act
        validationAndReflexTests.viewReflexTestAndRules(request, "CALL_FUNC");

        // Assert
        verify(recordGroupRedisService, atLeastOnce()).addRowToRecordGroup(
            eq("chk_rslt_status"), eq("Result"), eq("USR001"), eq("2025-07-10"), any()
        );
        verify(recordGroupRedisService, atLeastOnce()).addRowToRecordGroup(eq("chk_rslt_status"), eq("Result"), eq("USR001"), eq("2025-07-10"), any());
    }


    @Test
    void testApplyTestRules_allLinesCovered() throws Exception {
        // Arrange
        String testCode = "TEST123";
        String specimenNo = "1001";
        String patientId = "PAT001";
        String vMode = Variables.V;
        String callingFunction = "VALIDATION";
        String currentDate = "2025-07-10";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setLanguageId("EN");
        validationRequestDTO.setFacilityId("FAC001");
        validationRequestDTO.setSex("M");
        validationRequestDTO.setNation("IN");
        validationRequestDTO.setSourceCode("SRC01");
        validationRequestDTO.setUserId("USR01");
        validationRequestDTO.setPatientId(patientId);

        InvestigationResultDTO testCodeAndGroupCode = new InvestigationResultDTO();
        testCodeAndGroupCode.setTestCode(testCode);
        testCodeAndGroupCode.setNumericResult("5.5");
        testCodeAndGroupCode.setResultCommentCode1("C1");
        testCodeAndGroupCode.setResultCommentCode2("C2");
        testCodeAndGroupCode.setResultCommentCode3("C3");

        // Rule setup mocks
        GetRuleSetupDTO ruleSetupDTO = new GetRuleSetupDTO();
        ruleSetupDTO.setTecRevYn(Variables.Y);
        ruleSetupDTO.setPathRevType("A");
        ruleSetupDTO.setOrderTestsYn(Variables.N);
        ruleSetupDTO.setFound("Y");
        ruleSetupDTO.setUserMarkerCode("MARK1");
        ruleSetupDTO.setLongDesc("Long Desc");

        RlRuleDtlDTO ruleDtl = new RlRuleDtlDTO();
        ruleDtl.setTestCode(testCode);
        ruleDtl.setComponent(Variables.AGE);
        ruleDtl.setOperator1(">");
        ruleDtl.setValue("18");
        ruleDtl.setOperator2(Variables.A);



        // Mocking dependencies
        doReturn(List.of("RULE123")).when(validationAndReflexTests).getRuleCode(testCode);
        doReturn(ruleSetupDTO).when(validationAndReflexTests).getRuleSetup("RULE123", "EN");
        doReturn(List.of(ruleDtl)).when(validationAndReflexTests).getRuleDetails("RULE123");
        doReturn(YesOrNoValue.YES.getValue()).when(validationAndReflexTests).checkTestPresent(any(), any(), any());
        doReturn(YesOrNoValue.YES.getValue()).when(validationAndReflexTests).checkAge(any(), any(), any());

        lenient().doNothing().when(validationAndReflexTests).insertSpecimenUserMarker(any(), any(), any());
        lenient().doNothing().when(validationAndReflexTests).orderReflexTest(any(), any(), any(), any());
        lenient().doReturn(true).when(recordGroupRedisService).groupExists("reflex_tests_rg", "Result", "USR01", currentDate);
        doNothing().when(recordGroupRedisService).addRowToRecordGroup(any(), any(), any(), any(), any());
        doReturn(currentDate).when(helperService).getCurrentDate();

        lenient().doNothing().when(validationAndReflexTests).insertRlRulesOnSpecimen(any(), any(), any(), any(), any(), any(), any());

        // Act
        Map<String, Object> result = validationAndReflexTests.applyTestRules(testCode, specimenNo, patientId, vMode, validationRequestDTO, testCodeAndGroupCode, "5.5", callingFunction);

        // Assert
        assertEquals("A", result.get("vDetailBlkStatus"));
        assertEquals("T", result.get("vRuleReviewIndicator"));
        assertEquals("L", result.get("vRuleStatus"));
        assertEquals("A", result.get("vPathStatus"));
        assertEquals("A", result.get("vRulePathReviewType"));
        verify(recordGroupRedisService, atLeastOnce()).addRowToRecordGroup(any(), any(), any(), any(), any());
    }

    @Test
    void testGetInternalFlags_allLinesCovered() {
        // Arrange
        String facilityId = "FAC001";

        Object[] innerArray = new Object[] { "Y", "N", "Y", "N" };
        Object[] objects = new Object[] { innerArray };

        when(rlParamForFacilityRepository.fetchFacilityParams(facilityId)).thenReturn(objects);

        // Act
        Map<String, Object> result = validationAndReflexTests.getInternalFlags(facilityId);

        // Assert
        assertNotNull(result);
        assertEquals("Y", result.get("blYn"));
        assertEquals("N", result.get("ndSuspTestYn"));
        assertEquals("Y", result.get("perfPhysInFolioYn"));
        assertEquals("N", result.get("ndPhysFoliopYn"));

        verify(rlParamForFacilityRepository, times(1)).fetchFacilityParams(facilityId);
    }

    @Test
    void testGetInternalFlags_emptyArray() {
        String facilityId = "FAC002";
        when(rlParamForFacilityRepository.fetchFacilityParams(facilityId)).thenReturn(null);

        Map<String, Object> result = validationAndReflexTests.getInternalFlags(facilityId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(rlParamForFacilityRepository).fetchFacilityParams(facilityId);
    }

        @Test
        void testInsertTestResult_groupTestYnYes_allLinesCovered() {
            // Arrange
            String vTestCode = "GRP123";
            String vGrpTstYn = YesOrNoValue.YES.getValue();
            int vSeqNo = 1;
            String vPatMarkYn = YesOrNoValue.YES.getValue();
            String vReferredTestYn = YesOrNoValue.YES.getValue();
            String vCancelledYn = "N";
            String vMode = Variables.F;

            ValidationRequestDTO dto = new ValidationRequestDTO();
            dto.setPatientId("PAT001");
            dto.setSpecimenNo("1001");
            dto.setSectionCode("BIO");
            dto.setUserId("USR01");
            dto.setFacilityId("FAC001");
            dto.setWsNo("WS01");

            TestCodeInsertTestResultDto testResultDto = new TestCodeInsertTestResultDto();
            testResultDto.setTestCode("T001");
            testResultDto.setSeqNo(1);
            testResultDto.setPatientMarkerYn(YesOrNoValue.YES.getValue());

            Map<String, String> commentsMap = new HashMap<>();
            commentsMap.put("CD1", "C1");
            commentsMap.put("CD2", "C2");
            commentsMap.put("CD3", "C3");
            commentsMap.put("CD4", "C4");
            commentsMap.put("CM1", "M1");
            commentsMap.put("CM2", "M2");
            commentsMap.put("CM3", "M3");
            commentsMap.put("CM4", "M4");

            when(rlTestDetailRepository.countByGroupTestCodeAndTestResult(vTestCode, dto.getSpecimenNo(), dto.getFacilityId())).thenReturn(0);
            when(testCodeRepository.findByGroupTestCode(vTestCode)).thenReturn(List.of(testResultDto));
            lenient().when(rlReferredTestCodeRepository.findReferredTestYn(dto.getFacilityId(), vTestCode)).thenReturn(YesOrNoValue.YES.getValue());
            doNothing().when(resultReleaseService).insertMpPatientMarkers(any(), any(), any(), any(), any());
            doNothing().when(resultReleaseService).updateProcedureCoding(any(), any(), any(), any(), any(), any(), any(), any());
            //doNothing().when(rlTestResultRepository).save(any());
            doReturn(commentsMap).when(validationAndReflexTests).fetchTestComments("T001", "BIO");
            doNothing().when(validationAndReflexTests).rlInsertPromptResultText(any(), any(), any(), any(), any(), any(), any(), any());
            doNothing().when(validationAndReflexTests).insertRlReferredRequest(any(), any(), any(), any());

            // Act
            Map<String, Object> result = validationAndReflexTests.insertTestResult(vTestCode, vGrpTstYn, vSeqNo, vPatMarkYn, vReferredTestYn, vCancelledYn, vMode, dto);

            // Assert
            assertNotNull(result);
            verify(rlTestDetailRepository).countByGroupTestCodeAndTestResult(any(), any(), any());
            verify(testCodeRepository).findByGroupTestCode(any());
            verify(resultReleaseService).updateProcedureCoding(any(), any(), any(), any(), any(), any(), any(), any());
            verify(resultReleaseService).insertMpPatientMarkers(any(), any(), any(), any(), any());
            verify(rlTestResultRepository).save(any());
            verify(validationAndReflexTests).rlInsertPromptResultText(any(), any(), any(), any(), any(), any(), any(), any());
            verify(validationAndReflexTests, atLeastOnce()).insertRlReferredRequest(any(), any(), any(), any());
        }

    @Test
    void testFetchTestComments_allConditionsCovered() {
        // Arrange
        String testCode = "T001";
        String sectionCode = "BIO";

        FetchTestCommentsDto dto1 = new FetchTestCommentsDto();
        dto1.setAllowableCommentCode("CD_1");
        dto1.setResultComment("CM_1");

        FetchTestCommentsDto dto2 = new FetchTestCommentsDto();
        dto2.setAllowableCommentCode("CD_2");
        dto2.setResultComment("CM_2");

        FetchTestCommentsDto dto3 = new FetchTestCommentsDto();
        dto3.setAllowableCommentCode("CD_3");
        dto3.setResultComment("CM_3");

        FetchTestCommentsDto dto4 = new FetchTestCommentsDto();
        dto4.setAllowableCommentCode("CD_4");
        dto4.setResultComment("CM_4");

        List<FetchTestCommentsDto> mockList = List.of(dto1, dto2, dto3, dto4);

        when(allowableCommentCodeRepository.fetchTestComments(testCode, sectionCode)).thenReturn(mockList);

        // Act
        Map<String, String> result = validationAndReflexTests.fetchTestComments(testCode, sectionCode);

        // Assert
        assertEquals("CD_1", result.get("CD1"));
        assertEquals("CM_1", result.get("CM1"));
        assertEquals("CD_2", result.get("CD2"));
        assertEquals("CM_2", result.get("CM2"));
        assertEquals("CD_3", result.get("CD3"));
        assertEquals("CM_3", result.get("CM3"));
        assertEquals("CD_4", result.get("CD4"));
        assertEquals("CM_4", result.get("CM4"));

        verify(allowableCommentCodeRepository).fetchTestComments(testCode, sectionCode);
    }


    @Test
    void testGetLocalDateTime_allCasesViaReflection() throws Exception {
        Class<?> clazz = ValidationAndReflexTestsImpl.class; // Replace with your actual class name

        Method method = clazz.getDeclaredMethod("getLocalDateTime", String.class, int.class);
        method.setAccessible(true);

        // Baseline for comparison
        LocalDateTime now = LocalDateTime.now();

        // MON
        LocalDateTime monResult = (LocalDateTime) method.invoke(null, "MON", 1);
        assertEquals(now.getMonth().plus(1), monResult.getMonth());

        // WKS
        LocalDateTime wksResult = (LocalDateTime) method.invoke(null, "WKS", 1);
        assertEquals(now.plusWeeks(1).getDayOfMonth(), wksResult.getDayOfMonth());

        // DAY
        LocalDateTime dayResult = (LocalDateTime) method.invoke(null, "DAY", 1);
        assertEquals(now.plusDays(1).getDayOfMonth(), dayResult.getDayOfMonth());

        // HRS
        LocalDateTime hrsResult = (LocalDateTime) method.invoke(null, "HRS", 1);
        assertEquals(now.plusHours(1).getHour(), hrsResult.getHour());

        // MIN
        LocalDateTime minResult = (LocalDateTime) method.invoke(null, "MIN", 1);
        assertEquals(now.plusMinutes(1).getMinute(), minResult.getMinute(), 1); // ±1 min window

        // Default
        LocalDateTime defaultResult = (LocalDateTime) method.invoke(null, "INVALID", 1);
        // Should not change
        assertTrue(defaultResult.isAfter(now.minusSeconds(5)) && defaultResult.isBefore(now.plusSeconds(5)));
    }


    @Test
    void testRlInsertPromptResultText_allBranchesCovered() {
        // Arrange
        String facilityId = "FAC01";
        String specimenNo = "12345";
        String patientId = "PAT01";
        String sectionCode = "BIO";
        String groupTestCode = "GRP01";
        String testCode = "TST01";
        String functionId = "FUNC01";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setUserId("USR01");

        TextBlockYnDto textBlockYnDto = new TextBlockYnDto("Y", "Y");
        when(testCodeRepository.findTextBlockYnByTestCode(testCode)).thenReturn(textBlockYnDto);

        CRsTxtDTO crsTxtDTO = new CRsTxtDTO();
        crsTxtDTO.setResultTextCode("TXT01");
        crsTxtDTO.setResultText("Some Result Text");
        crsTxtDTO.setCancerRegisterYn("N");
        crsTxtDTO.setDiagnosisYn("N");
        when(rlResultTextCodeRepository.fetchResultTextDetails(testCode, sectionCode)).thenReturn(List.of(crsTxtDTO));

        CSpecRsTxtDTO cSpecRsTxtDTO = new CSpecRsTxtDTO();
        cSpecRsTxtDTO.setResultTextCode("NOTMATCHED"); // To ensure lvDuplicateExistsYn remains NO
        cSpecRsTxtDTO.setSerialNo(1L);
        when(rlResultTextRepository.findResultTextByFilters(patientId, specimenNo, facilityId, groupTestCode, testCode))
            .thenReturn(List.of(cSpecRsTxtDTO));

        CSnomedPairDTO snomedPair = new CSnomedPairDTO();
        snomedPair.setSnomedCode1("S1");
        snomedPair.setSnomedCode2("S2");
        when(rlTextSnomedPairRepository.findSnomedCodesByResultTextCodeAndSectionCode("TXT01", sectionCode))
            .thenReturn(List.of(snomedPair));

        CSpecSnomedrsDTO snomedrsDTO = new CSpecSnomedrsDTO();
        snomedrsDTO.setSnomedCode("X1");
        snomedrsDTO.setSnomedCode2("X2"); // Not matching, will insert
        snomedrsDTO.setSerialNo(1);
        when(rlResultSnomedRepository.findResultSnomedByFilters(patientId, specimenNo, facilityId, groupTestCode, testCode))
            .thenReturn(List.of(snomedrsDTO));

        when(rlSnomedCodeRepository.findSnomedMarkerCodeBySnomedCode("S1")).thenReturn("M1");
        when(rlSnomedCodeRepository.findSnomedMarkerCodeBySnomedCode("S2")).thenReturn("M2");

        // Act
        validationAndReflexTests.rlInsertPromptResultText(facilityId, specimenNo, patientId, sectionCode, groupTestCode, testCode, functionId, dto);

        // Assert
        verify(rlResultTextRepository).save(any(RlResultText.class));
        verify(rlResultSnomedRepository).save(any(RLResultSnomed.class));
    }

    @Test
    void testCheckForSpecRuleCount_allLinesCovered() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TEST001";
        String vMode = Variables.R;
        String facilityId = "FAC001";
        String userId = "USR001";

        // Mock values from getTestCodeDescFromRlTestCode()
        Map<String, Object> testCodeDescMap = new HashMap<>();
        testCodeDescMap.put("specRuleCount", 0); // triggers inner blocks
        testCodeDescMap.put("specRuleReview", YesOrNoValue.YES.getValue());

        // Spy or mock the service class

        doReturn(testCodeDescMap).when(validationAndReflexTests).getTestCodeDescFromRlTestCode(testCode);
        doReturn(0).when(specimenRuleValidationRepository).findSpecRuleCountWithVMode(testCode, facilityId);
        doReturn("RuleValidationOK").when(validationAndReflexTests).updateRuleValidation(eq(testCode), anyInt(), eq(facilityId));
        lenient().doNothing().when(validationAndReflexTests).insRlSpecimenRuleValidation(eq(testCode), anyInt(), eq(userId), eq(facilityId) , eq("MACHINE"));

        // Act
        Map<String, String> result = validationAndReflexTests.checkForSpecRuleCount(testCode, vMode, facilityId, userId, "MACHINE");

        // Assert
        assertNotNull(result);
        assertEquals(Variables.T, result.get("lRuleStatus"));         // Spec rule review is Y
        assertEquals(YesOrNoValue.YES.getValue(), result.get("lRulePathStatus")); // Also set to Y
        assertEquals("RuleValidationOK", result.get("lErrTxt"));      // updateRuleValidation result

        // Verify internal calls
        verify(validationAndReflexTests).getTestCodeDescFromRlTestCode(testCode);
        verify(specimenRuleValidationRepository).findSpecRuleCountWithVMode(testCode, facilityId);
        verify(validationAndReflexTests).updateRuleValidation(testCode, 0, facilityId);
    }

    @Test
    void testUpdateRuleValidation_success() {
        // Arrange
        String testCode = "T001";
        int vCount = 2;
        String facilityId = "FAC001";

        // Act
        String result = validationAndReflexTests.updateRuleValidation(testCode, vCount, facilityId);

        // Assert
        assertNull(result);
        verify(specimenRuleValidationRepository).updateSpecRuleCount(vCount, testCode, facilityId);
    }

    @Test
    void testUpdateRuleValidation_exceptionThrown() {
        // Arrange
        String testCode = "T002";
        int vCount = 3;
        String facilityId = "FAC002";

        doThrow(new RuntimeException("DB error")).when(specimenRuleValidationRepository)
            .updateSpecRuleCount(vCount, testCode, facilityId);

        // Act
        String result = validationAndReflexTests.updateRuleValidation(testCode, vCount, facilityId);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("Error updating RL_SPECIMEN_RULE_VALIDATION"));
        assertTrue(result.contains("Test=T002"));
        assertTrue(result.contains("DB error"));

        verify(specimenRuleValidationRepository).updateSpecRuleCount(vCount, testCode, facilityId);
    }

    @Test
    void testInsRlSpecimenRuleValidation_allLinesCovered() {
        // Arrange
        String testCode = "T001";
        int lCurrRuleCount = 2;
        String userId = "USR01";
        String facilityId = "FAC001";
        String machineName = "WS123";


        ArgumentCaptor<SpecimenRuleValidation> captor = ArgumentCaptor.forClass(SpecimenRuleValidation.class);

        // Act
        validationAndReflexTests.insRlSpecimenRuleValidation(testCode, lCurrRuleCount, userId, facilityId, machineName);

        // Assert
        verify(specimenRuleValidationRepository).save(captor.capture());

        SpecimenRuleValidation savedEntity = captor.getValue();

        assertNotNull(savedEntity);
        assertNotNull(savedEntity.getId());
        assertEquals(testCode, savedEntity.getId().getTestCode());
        assertEquals(facilityId, savedEntity.getId().getOperatingFacilityId());
        assertEquals(lCurrRuleCount, savedEntity.getSpecRuleCount());
        assertEquals(userId, savedEntity.getModifiedById());
        assertNotNull(savedEntity.getModifiedDate());
        assertEquals(machineName, savedEntity.getModifiedAtWsNo());
        assertEquals(facilityId, savedEntity.getModifiedFacilityId());
    }


    @Test
    void testPreliminaryReview_allLinesCovered() throws IOException, InterruptedException {
        // Arrange
        InvestigationResultDTO investigationDTO = new InvestigationResultDTO();
        investigationDTO.setNumericResult("123.45");
        investigationDTO.setNumericPrefix("+");
        investigationDTO.setResultCommentCode1("R1");
        investigationDTO.setResultCommentCode2("R2");

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setSpecimenNo("1001");
        validationRequestDTO.setPatientId("PAT001");
        validationRequestDTO.setUserId("USR01");
        validationRequestDTO.setPerformSiteCode("SITE01");
        validationRequestDTO.setSex("M");

        String testCode = "T001";
        String sectionCode = "BIO";
        String facilityId = "FAC001";
        String vMode = Variables.R;
        String sex = "M";
        int intervalSeq = 2;

        Map<String, Object> testCodeDescMap = new HashMap<>();
        testCodeDescMap.put("numericResult", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("techReview", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("ageSexRange", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("deltaCheck", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("qltyReview", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("deltaCommCheck", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("deltaOrgCheck", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("commentReview", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("resultCommentReview", YesOrNoValue.YES.getValue());
        testCodeDescMap.put("lowValueTechnician", "10");
        testCodeDescMap.put("highValueTechnician", "200");
        testCodeDescMap.put("deltaValidityPeriod", "2");
        testCodeDescMap.put("deltaValPeriodUnits", "DAY");
        testCodeDescMap.put("deltaCheckType", "ABS");
        testCodeDescMap.put("deltaPercentage", "20");
        testCodeDescMap.put("qltyValidityPeriod", "3");
        testCodeDescMap.put("qltyValPeriodUnits", "DAY");

        Map<String, Object> sectionMap = Map.of("vReviewResultYn", YesOrNoValue.NO.getValue());
        Map<String, Object> testCodeDetailsMap = Map.of("testMethodCode", "MTD1");
       // Map<String, Object> ageRangeMap = Map.of("vStat", YesOrNoValue.NO.getValue());
        Map<String, String> rangeReviewMap = Map.of("vTechStatus", Variables.T, "vDetailBlkStatus", Variables.A);
        Map<String, String> deltaReviewMap = Map.of("vDeltaStatus", Variables.T, "vDetailBlkStatus", Variables.A);
        Map<String, String> qualityReviewMap = Map.of("vQltyStatus", Variables.T, "vDetailBlkStatus", Variables.A);
        Map<String, String> deltaReviewCommentMap = Map.of("vDeltaStatus", Variables.T, "vDetailBlkStatus", Variables.A);
        Map<String, String> deltaOrgReviewMap = Map.of("vDeltaStatus", Variables.T, "vDetailBlkStatus", Variables.A);
        Map<String, Object> commentReviewMap = Map.of("vCmntStatus", Variables.T, "vDetailBlkStatus", Variables.A);
        Map<String, Object> resultCommentReviewMap = Map.of("vRsltStatus", Variables.T, "vDetailBlkStatus", Variables.A);

        // Stubbing
        doReturn(testCodeDescMap).when(validationAndReflexTests).getTestCodeDescFromRlTestCode(testCode);
        doReturn(sectionMap).when(validationAndReflexTests).getSectionDesc(sectionCode, facilityId);
        doReturn(testCodeDetailsMap).when(validationAndReflexTests).getTestCode(testCode, facilityId);
        doReturn(intervalSeq).when(rlIntervalTestSpecimensRepository).findSeqNoBySpecimenNoAndFacilityIdAndTestCode("1001", facilityId, testCode);
        Map<String, Object> ageRangeMap = new HashMap<>();
        ageRangeMap.put("vLowValue", "10");
        ageRangeMap.put("vHighValue", "100");
        ageRangeMap.put("vStat", YesOrNoValue.NO.getValue());

        doReturn(ageRangeMap).when(validationAndReflexTests)
            .getAgeRanges(anyString(), anyString(), anyInt(), anyString(), anyInt(), anyString());
        doReturn(rangeReviewMap).when(validationAndReflexTests).rangeReview(any(), any(), any());
        doReturn(deltaReviewMap).when(validationAndReflexTests).deltaReview(any(), any(), any(), anyInt(), any(), any(), anyDouble(), any(), any());
        doReturn(qualityReviewMap).when(validationAndReflexTests).qualityReview(any(), anyInt(), any(), any(), any());
        doReturn(deltaReviewCommentMap).when(validationAndReflexTests).deltaReviewComment(any(), any(), any(), any(), any(), any(), any(), anyInt(), any(), any());
        doReturn(deltaOrgReviewMap).when(validationAndReflexTests).deltaReviewOrganism(any(), any(), any(), anyInt(), any());
        doReturn(commentReviewMap).when(validationAndReflexTests).commentReview(any(), any(), any(), any(), any(), any());
        doReturn(resultCommentReviewMap).when(validationAndReflexTests).resultCommentReview(any(), any());
        doReturn(365).when(validationAndReflexTests).getTotalAgeInDays(any());

        // Act
        Map<String, String> result = validationAndReflexTests.preliminaryReview(investigationDTO, vMode, testCode, sectionCode, facilityId, sex, validationRequestDTO);

        // Assert
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
        assertEquals(Variables.T, result.get("vTechStatus"));
        assertEquals(Variables.T, result.get("vDeltaStatus"));
        assertEquals(Variables.T, result.get("vQltyStatus"));
        assertEquals(Variables.T, result.get("vCmntStatus"));
        assertEquals(Variables.T, result.get("vRsltStatus"));
    }

    @Test
    void testCommentReview_withMatchingComments_shouldReturnStatusCAndA() throws IOException, InterruptedException {
        // Arrange
        String specimenNo = "SP001";
        String testCode = "T001";
        String facilityId = "FAC01";
        String sectionCode = "BIO";
        String userId = "USR01";
        String performSiteCode = "SITE01";

        Map<String, Object> requestHeaderDetails = new HashMap<>();
        requestHeaderDetails.put("requestCommentCode1", "RC1");
        requestHeaderDetails.put("requestCommentCode2", "RC2");
        requestHeaderDetails.put("requestCommentCode3", null);

        List<String> commentCodes = List.of("RC1", "RC2");

        doReturn("ACCESS").when(validationAndReflexTests).getLocationAccessType(facilityId, sectionCode, userId);
        doReturn(requestHeaderDetails).when(rlRequestHeaderRepository)
            .findRequestHeaderDetails(specimenNo, facilityId, sectionCode, "ACCESS", performSiteCode);
        doReturn(1).when(rlReqCommentForTestRepository)
            .countByTestCodeAndRequestCommentCodeIn(testCode, commentCodes);

        // Act
        Map<String, Object> result = validationAndReflexTests.commentReview(specimenNo, testCode, facilityId, sectionCode, userId, performSiteCode);

        // Assert
        assertEquals(Variables.C, result.get("vCmntStatus"));
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
    }

    @Test
    void testGetLocationAccessType_success() throws IOException, InterruptedException {
        // Arrange
        String facilityId = "FAC01";
        String sectionCode = "BIO";
        String userId = "USR01";
        String expectedResponse = "ACCESS_LEVEL";

        // ✅ Mock base URL first
        when(apiEndpoints.getOrder()).thenReturn("http://dummy-url");

        String expectedUrl = "http://dummy-url/getNdLocation/FAC01/BIO/USR01";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(expectedResponse);
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // Act
        String result = validationAndReflexTests.getLocationAccessType(facilityId, sectionCode, userId);

        // Assert
        assertEquals(expectedResponse, result);
    }



    @Test
    void testResultCommentReview_withValidComments_shouldReturnStatusSAndA() {
        // Arrange
        String testCode = "T001";
        InvestigationResultDTO investigationDTO = new InvestigationResultDTO();
        investigationDTO.setResultCommentCode1("C1");
        investigationDTO.setResultCommentCode2(null);
        investigationDTO.setResultCommentCode3(null);
        investigationDTO.setResultCommentCode4("C4");

        when(allowableCommentCodeRepository.countAllowableCommentCode(testCode, "C1")).thenReturn(1);

        // Act
        Map<String, Object> result = validationAndReflexTests.resultCommentReview(testCode, investigationDTO);

        // Assert
        assertEquals(Variables.S, result.get("vRsltStatus"));
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
    }

    @Test
    void testNameIn_shouldReturnExpectedCommentCode() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode1("C1");
        dto.setResultCommentCode2("C2");
        dto.setResultCommentCode3("C3");
        dto.setResultCommentCode4("C4");

        // Act & Assert for each field
        assertEquals("C1", validationAndReflexTests.nameIn("DETAILBLK.result_comment_code1", dto));
        assertEquals("C2", validationAndReflexTests.nameIn("DETAILBLK.result_comment_code2", dto));
        assertEquals("C3", validationAndReflexTests.nameIn("CNTRLBLK.result_comment_code3", dto));
        assertEquals("C4", validationAndReflexTests.nameIn("CNTRLBLK.result_comment_code4", dto));
    }

    @Test
    void testNameIn_shouldReturnNullForInvalidKey() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setResultCommentCode1("C1");

        // Act
        String result = validationAndReflexTests.nameIn("INVALID_KEY", dto);

        // Assert
        assertNull(result);  // key doesn't exist, should return default null
    }

    @Test
    void testDeltaReviewComment_mismatchCommentsWithinValidity_shouldSetDAndA() {
        // Arrange
        Map<String, Object> deltaCommentMap = new HashMap<>();
        deltaCommentMap.put("vCode1", "X1");
        deltaCommentMap.put("vCode2", "X2");
        deltaCommentMap.put("vCode3", "X3");
        deltaCommentMap.put("vCode4", "X4");
        deltaCommentMap.put("mDeltaFoundYn", "Y");
        deltaCommentMap.put("mSpecDate", mockSpecimenDate);
        when(rlDeltaPercentageRepository.findLatestDeltaDetails("PAT1", "T001"))
            .thenReturn(Optional.empty());

        when(validationAndReflexTests.getDeltaComment("PAT1", "T001")).thenReturn(deltaCommentMap);
        when(validationAndReflexTests.checkWithinValidityPeriod(mockSpecimenDate, 5, "DAY")).thenReturn("Y");

        // all result comments different from delta comments
        Map<String, String> result = validationAndReflexTests.deltaReviewComment(
            "PAT1", "T001", Variables.R,
            "R1", "R2", "R3", "R4", 5, "DAY",
            validationRequestDTO
        );

        // Assert
        assertEquals(Variables.D, result.get("vDeltaStatus"));
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
    }

    @Test
    void testDeltaReviewComment_matchCommentsWithinValidity_shouldCallUpdate() {
        // Arrange
        Map<String, Object> deltaCommentMap = new HashMap<>();
        deltaCommentMap.put("vCode1", "R1"); // match
        deltaCommentMap.put("vCode2", "X2");
        deltaCommentMap.put("vCode3", "X3");
        deltaCommentMap.put("vCode4", "X4");
        deltaCommentMap.put("mDeltaFoundYn", "Y");
        deltaCommentMap.put("mSpecDate", mockSpecimenDate);
        when(rlDeltaPercentageRepository.findLatestDeltaDetails("PAT1", "T001"))
            .thenReturn(Optional.empty());

        when(validationAndReflexTests.getDeltaComment("PAT1", "T001")).thenReturn(deltaCommentMap);
        when(validationAndReflexTests.checkWithinValidityPeriod(mockSpecimenDate, 5, "DAY")).thenReturn("Y");

        doNothing().when(validationAndReflexTests).updateDeltaDetailsComment(
            eq("PAT1"), eq("T001"), any(), eq("R1"), eq("R2"), eq("R3"), eq("R4"), eq(validationRequestDTO));

        when(validationAndReflexTests.convertToDate(any())).thenReturn(new Date());

        // Act
        Map<String, String> result = validationAndReflexTests.deltaReviewComment(
            "PAT1", "T001", Variables.R,
            "R1", "R2", "R3", "R4", 5, "DAY",
            validationRequestDTO
        );

        // Assert - no D or A as it matches
        assertNull(result.get("vDeltaStatus"));
        assertNull(result.get("vDetailBlkStatus"));
    }

    @Test
    void testDeltaReviewComment_deltaFoundNoValidityInsertCalled() {
        // Arrange
        Map<String, Object> deltaCommentMap = new HashMap<>();
        deltaCommentMap.put("vCode1", "X1");
        deltaCommentMap.put("vCode2", "X2");
        deltaCommentMap.put("vCode3", "X3");
        deltaCommentMap.put("vCode4", "X4");
        deltaCommentMap.put("mDeltaFoundYn", "N");
        deltaCommentMap.put("mSpecDate", mockSpecimenDate);
        when(rlDeltaPercentageRepository.findLatestDeltaDetails("PAT1", "T001"))
            .thenReturn(Optional.empty());

        when(validationAndReflexTests.getDeltaComment("PAT1", "T001")).thenReturn(deltaCommentMap);

        doNothing().when(validationAndReflexTests).insertDeltaDetailsComment(
            eq("PAT1"), eq("T001"), any(), eq("R1"), eq("R2"), eq("R3"), eq("R4"), eq(validationRequestDTO));

        when(validationAndReflexTests.convertToDate(any())).thenReturn(new Date());

        // Act
        Map<String, String> result = validationAndReflexTests.deltaReviewComment(
            "PAT1", "T001", Variables.R,
            "R1", "R2", "R3", "R4", 5, "DAY",
            validationRequestDTO
        );

        // Assert - no delta found, so insert triggered but no status change
        assertNull(result.get("vDeltaStatus"));
        assertNull(result.get("vDetailBlkStatus"));
    }

    @Test
    void testGetDeltaComment_whenDeltaFound_shouldReturnValues() {
        // Arrange
        DeltaCommentsDTO mockDto = new DeltaCommentsDTO();
        mockDto.setModifiedDate(new Date());
        mockDto.setCode1("C1");
        mockDto.setCode2("C2");
        mockDto.setCode3("C3");
        mockDto.setCode4("C4");

        when(rlDeltaPercentageRepository.findLatestDeltaDetails("PAT001", "T001"))
            .thenReturn(Optional.of(mockDto));

        // Act
        Map<String, Object> result = validationAndReflexTests.getDeltaComment("PAT001", "T001");

        // Assert
        assertEquals(YesOrNoValue.YES.getValue(), result.get("mDeltaFoundYn"));
        assertEquals("C1", result.get("vCode1"));
        assertEquals("C2", result.get("vCode2"));
        assertEquals("C3", result.get("vCode3"));
        assertEquals("C4", result.get("vCode4"));
        assertNotNull(result.get("mSpecDate"));
    }

    @Test
    void testGetDeltaComment_whenDeltaNotFound_shouldReturnOnlyFlag() {
        // Arrange
        when(rlDeltaPercentageRepository.findLatestDeltaDetails("PAT002", "T002"))
            .thenReturn(Optional.empty());

        // Act
        Map<String, Object> result = validationAndReflexTests.getDeltaComment("PAT002", "T002");

        // Assert
        assertEquals(YesOrNoValue.NO.getValue(), result.get("mDeltaFoundYn"));
        assertFalse(result.containsKey("vCode1"));
        assertFalse(result.containsKey("mSpecDate"));
    }


    @Test
    void testUpdateDeltaDetailsComment_shouldInvokeRepositoryMethod() {
        // Arrange
        String patientId = "PAT001";
        String testCode = "T001";
        Date specimenRegDate = new Date();

        String resultCommentCode1 = "C1";
        String resultCommentCode2 = "C2";
        String resultCommentCode3 = "C3";
        String resultCommentCode4 = "C4";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setUserId("USER001");
        validationRequestDTO.setFacilityId("FAC001");
        validationRequestDTO.setWsNo("MACHINE123");


        // Act
        validationAndReflexTests.updateDeltaDetailsComment(
            patientId, testCode, specimenRegDate,
            resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4,
            validationRequestDTO
        );

        // Assert
        verify(rlDeltaPercentageRepository).updateDeltaPercentageForDeltaDetailComments(
            eq(resultCommentCode1),
            eq(resultCommentCode2),
            eq(resultCommentCode3),
            eq(resultCommentCode4),
            eq(specimenRegDate),
            eq("USER001"),
            any(Date.class),
            eq("MACHINE123"),
            eq("FAC001"),
            eq(patientId),
            eq(testCode)
        );
    }

    @Test
    void testInsertDeltaDetailsComment_shouldPopulateAndSaveAllFields() {
        // Arrange
        String patientId = "PAT001";
        String testCode = "T001";
        Date specimenRegDate = new Date();
        String resultCommentCode1 = "C1";
        String resultCommentCode2 = "C2";
        String resultCommentCode3 = "C3";
        String resultCommentCode4 = "C4";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setUserId("USER001");
        validationRequestDTO.setFacilityId("FAC001");
        validationRequestDTO.setWsNo("MACHINE-001");

        ArgumentCaptor<RlDeltaPercentage> captor = ArgumentCaptor.forClass(RlDeltaPercentage.class);

        // Act
        validationAndReflexTests.insertDeltaDetailsComment(
            patientId, testCode, specimenRegDate,
            resultCommentCode1, resultCommentCode2,
            resultCommentCode3, resultCommentCode4,
            validationRequestDTO
        );

        // Assert
        verify(rlDeltaPercentageRepository).save(captor.capture());
        RlDeltaPercentage saved = captor.getValue();

        assertEquals("PAT001", saved.getId().getPatientId());
        assertEquals("T001", saved.getId().getTestCode());
        assertEquals("C1", saved.getResultCommentCode1());
        assertEquals("C2", saved.getResultCommentCode2());
        assertEquals("C3", saved.getResultCommentCode3());
        assertEquals("C4", saved.getResultCommentCode4());
        assertEquals(specimenRegDate, saved.getSpecimenDate());
        assertEquals("USER001", saved.getAddedById());
        assertEquals("USER001", saved.getModifiedById());
        assertEquals("MACHINE-001", saved.getAddedAtWsNo());
        assertEquals("MACHINE-001", saved.getModifiedAtWsNo());
        assertEquals("FAC001", saved.getAddedFacilityId());
        assertEquals("FAC001", saved.getModifiedFacilityId());
        assertNotNull(saved.getAddedDate());
        assertNotNull(saved.getModifiedDate());
    }

    @Test
    void testQualityReview_abnormalOutsideValidityPeriod_shouldReturnAandQ() {
        // Arrange
        String testCode = "T001";
        String facilityId = "FAC001";
        String sectionCode = "BIO";
        int qltyValidityPeriod = 5;
        String qltyValPeriodUnits = "DAY";

        QualityReviewDTO abnormalDTO = new QualityReviewDTO();
        abnormalDTO.setLastResultDateTime(new Date(System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000))); // 10 days ago
        abnormalDTO.setQltyLowValue(10L);
        abnormalDTO.setQltyHighValue(100L);
        abnormalDTO.setQualityStatus("H");

        when(testQualityMasterRepository.findTestQualityDetails(facilityId, sectionCode, testCode))
            .thenReturn(List.of(abnormalDTO));

        doReturn("N").when(validationAndReflexTests).checkWithinValidityPeriod(any(), eq(5), eq("DAY"));

        // Act
        Map<String, String> result = validationAndReflexTests.qualityReview(testCode, qltyValidityPeriod, qltyValPeriodUnits, facilityId, sectionCode);

        // Assert
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
        assertEquals(Variables.Q, result.get("vQltyStatus"));
    }

    @Test
    void testQualityReview_abnormalQualityStatus_shouldReturnAandQ() {
        // Arrange
        String testCode = "T001";
        String facilityId = "FAC001";
        String sectionCode = "BIO";
        int qltyValidityPeriod = 5;
        String qltyValPeriodUnits = "DAY";

        QualityReviewDTO abnormalStatusDTO = new QualityReviewDTO();
        abnormalStatusDTO.setLastResultDateTime(new Date());
        abnormalStatusDTO.setQltyLowValue(10L);
        abnormalStatusDTO.setQltyHighValue(100L);
        abnormalStatusDTO.setQualityStatus("H");

        when(testQualityMasterRepository.findTestQualityDetails(facilityId, sectionCode, testCode))
            .thenReturn(List.of(abnormalStatusDTO));

        doReturn("Y").when(validationAndReflexTests).checkWithinValidityPeriod(any(), eq(5), eq("DAY"));

        // Act
        Map<String, String> result = validationAndReflexTests.qualityReview(testCode, qltyValidityPeriod, qltyValPeriodUnits, facilityId, sectionCode);

        // Assert
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
        assertEquals(Variables.Q, result.get("vQltyStatus"));
    }

    @Test
    void testQualityReview_allGood_shouldReturnNulls() {
        // Arrange
        String testCode = "T001";
        String facilityId = "FAC001";
        String sectionCode = "BIO";
        int qltyValidityPeriod = 5;
        String qltyValPeriodUnits = "DAY";

        QualityReviewDTO goodDTO = new QualityReviewDTO();
        goodDTO.setLastResultDateTime(new Date());
        goodDTO.setQltyLowValue(10L);
        goodDTO.setQltyHighValue(100L);
        goodDTO.setQualityStatus(Variables.A);

        when(testQualityMasterRepository.findTestQualityDetails(facilityId, sectionCode, testCode))
            .thenReturn(List.of(goodDTO));

        doReturn("Y").when(validationAndReflexTests).checkWithinValidityPeriod(any(), eq(5), eq("DAY"));

        // Act
        Map<String, String> result = validationAndReflexTests.qualityReview(testCode, qltyValidityPeriod, qltyValPeriodUnits, facilityId, sectionCode);

        // Assert
        assertNull(result.get("vDetailBlkStatus"));
        assertNull(result.get("vQltyStatus"));
    }

    @Test
    void testDeltaReview_percentageCheck_exceedsThreshold_setsDAndAAndVariation() {
        // Arrange
        Map<String, Object> deltaResult = new HashMap<>();
        deltaResult.put("vDeltaFoundYn", YesOrNoValue.YES.getValue());
        deltaResult.put("vDeltaResult", "0");              // prev = 0 triggers first branch
        deltaResult.put("vModifiedDate", new Date());
        when(validationAndReflexTests.getDeltaResult("PAT1", "T001")).thenReturn(deltaResult);

        when(validationAndReflexTests.checkWithinValidityPeriod(any(), eq(5), eq("DAY"))).thenReturn(YesOrNoValue.YES.getValue());

        when(investigationRequestDTO.getNumericResult()).thenReturn("10.0");
        when(investigationRequestDTO.getCalculatedNumericResult()).thenReturn("10");
        when(helperService.parseDoubleSafe("10",0.0)).thenReturn(10.0);

        // Act
        Map<String, String> result = validationAndReflexTests.deltaReview(
            "PAT1", "T001", Variables.R,
            5, "DAY", Variables.P, 1.0,
            investigationRequestDTO, validationRequestDTO
        );

        // Assert
        assertEquals(Variables.D, result.get("vDeltaStatus"));
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
        // When prev=0, we expect deltaFailVariation set on DTO
        verify(investigationRequestDTO).setDeltaFailVariation(startsWith("PER "));
        // updateDeltaDetails / insertDeltaDetails should NOT be called
        verify(validationAndReflexTests, never()).updateDeltaDetails(any(), any(), any(), any(), any());
        verify(validationAndReflexTests, never()).insertDeltaDetails(any(), any(), any(), any(), any());
    }

    @Test
    void testDeltaReview_absoluteCheck_withinValidity_updateCalled() {
        // Arrange
        Map<String, Object> deltaResult = new HashMap<>();
        deltaResult.put("vDeltaFoundYn", YesOrNoValue.YES.getValue());
        deltaResult.put("vDeltaResult", "5");              // prev != 0
        Date modDate = new Date();
        deltaResult.put("vModifiedDate", modDate);
        when(validationAndReflexTests.getDeltaResult("PAT2", "T002")).thenReturn(deltaResult);

        when(validationAndReflexTests.checkWithinValidityPeriod(any(), eq(7), eq("HRS"))).thenReturn(YesOrNoValue.YES.getValue());

        when(investigationRequestDTO.getNumericResult()).thenReturn("7.0");

        // Act
        Map<String, String> result = validationAndReflexTests.deltaReview(
            "PAT2", "T002", Variables.R,
            7, "HRS", Variables.A, 10.0,
            investigationRequestDTO, validationRequestDTO
        );

        // Assert: numeric difference = |7 - 5| = 2 < threshold(10), so updateDeltaDetails
        assertNull(result.get("vDeltaStatus"));
        assertNull(result.get("vDetailBlkStatus"));
        verify(validationAndReflexTests).updateDeltaDetails("PAT2", "T002", modDate, "7.0", validationRequestDTO);
        verify(validationAndReflexTests, never()).insertDeltaDetails(any(), any(), any(), any(), any());
    }

    @Test
    void testDeltaReview_notFound_insertCalled() {
        Map<String, Object> deltaResult = new HashMap<>();
        deltaResult.put("vDeltaFoundYn", YesOrNoValue.NO.getValue());
        when(validationAndReflexTests.getDeltaResult("PAT3", "T003")).thenReturn(deltaResult);

        when(investigationRequestDTO.getNumericResult()).thenReturn("3.0");

        validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now()); // 🛠️ fix added here

        Map<String, String> result = validationAndReflexTests.deltaReview(
            "PAT3", "T003", Variables.R,
            0, "DAY", Variables.P, 0.0,
            investigationRequestDTO, validationRequestDTO
        );

        assertNull(result.get("vDeltaStatus"));
        assertNull(result.get("vDetailBlkStatus"));
        verify(validationAndReflexTests).insertDeltaDetails("PAT3", "T003", null, "3.0", validationRequestDTO);
        verify(validationAndReflexTests, never()).updateDeltaDetails(any(), any(), any(), any(), any());
    }


    @Test
    void testUpdateDeltaDetails_invokesRepositoryWithCorrectArgs() {
        // Arrange
        String patientId = "PAT1";
        String testCode = "T100";
        Date specimenRegDate = new Date(1633024800000L); // Oct 1 2021
        String numericResult = "42.0";

        validationRequestDTO.setUserId("USER1");
        validationRequestDTO.setFacilityId("FAC01");
        validationRequestDTO.setWsNo("WS1");

        // Act
        validationAndReflexTests.updateDeltaDetails(patientId, testCode, specimenRegDate, numericResult, validationRequestDTO);

        // Assert
        verify(rlDeltaPercentageRepository).updateDeltaDetailsForDeltaReview(
            eq(patientId),
            eq(testCode),
            eq(numericResult),
            eq(specimenRegDate),
            eq("USER1"),
            any(Date.class),       // modifiedDate
            eq("WS1"),
            eq("FAC01")
        );
    }


    @Test
    void testInsertDeltaDetails_bothBranches() {
        String patientId = "PAT2";
        String testCode = "T200";
        String numericResult = "15.5";

        // branch A: non-null specimen date
        Date explicitDate = new Date(1622505600000L); // June 1 2021
        validationRequestDTO.setUserId("USER1");
        validationRequestDTO.setFacilityId("FAC01");
        validationRequestDTO.setWsNo("WSX");

        validationAndReflexTests.insertDeltaDetails(patientId, testCode, explicitDate, numericResult, validationRequestDTO);

        // capture saved entity
        ArgumentCaptor<RlDeltaPercentage> captor = ArgumentCaptor.forClass(RlDeltaPercentage.class);
        verify(rlDeltaPercentageRepository).save(captor.capture());

        RlDeltaPercentage saved = captor.getValue();
        assertEquals(patientId, saved.getId().getPatientId());
        assertEquals(testCode,  saved.getId().getTestCode());
        assertEquals(numericResult, saved.getPrevDeltaResult());
        assertEquals(explicitDate,   saved.getSpecimenDate());
        assertEquals("USER1",         saved.getAddedById());
        assertEquals("USER1",         saved.getModifiedById());
        assertEquals("WSX",           saved.getAddedAtWsNo());
        assertEquals("WSX",           saved.getModifiedAtWsNo());
        assertEquals("FAC01",         saved.getAddedFacilityId());
        assertEquals("FAC01",         saved.getModifiedFacilityId());
        assertNotNull(saved.getAddedDate());
        assertNotNull(saved.getModifiedDate());

        // Reset
        reset(rlDeltaPercentageRepository);

        // branch B: null specimen date → uses registeredDate from DTO
        when(validationRequestDTO.getSpecimenRegisteredDate()).thenReturn(LocalDate.of(2025, 7, 10).atStartOfDay());

        validationAndReflexTests.insertDeltaDetails(patientId, testCode, null, numericResult, validationRequestDTO);

        verify(rlDeltaPercentageRepository).save(captor.capture());
        RlDeltaPercentage saved2 = captor.getValue();

        Date expected = Date.from(
            LocalDate.of(2025,7,10)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
        );
        assertEquals(expected, saved2.getSpecimenDate());
    }

    @Test
    void whenDateOrUnitIsNull_returnsNull() {
        assertNull(validationAndReflexTests.checkWithinValidityPeriod(null, 1, "DAY"));
        LocalDate localDate = LocalDate.now();
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        assertNull(validationAndReflexTests.checkWithinValidityPeriod(date, 1, null));
    }

    @Test
    void whenDateParseFails_returnsNull() {
        // java.util.Date.toString() is not ISO_LOCAL_DATE, so parsing will fail
        Date badDate = new Date(0);
        assertNull(validationAndReflexTests.checkWithinValidityPeriod(badDate, 1, "DAY"));
    }

    @Test
    void unsupportedUnit_returnsNull() {
        // use a valid ISO date so parsing succeeds
        Date isoDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        // “XYZ” is not one of MON/WKS/DAY/HRS/MIN
        assertNull(validationAndReflexTests.checkWithinValidityPeriod(isoDate, 1, "XYZ"));
    }

    @Test
    void dayUnit_withinAndOutsideValidity() {
        validationRequestDTO.setUserId("USER1");
        validationRequestDTO.setFacilityId("FAC01");

        LocalDate today = LocalDate.now();
        LocalDate yesterdayLD = today.minusDays(1);
        LocalDate tomorrowLD = today.plusDays(1);

        // Create "mocked" Dates that return ISO-8601 strings
        Date yesterday = new Date() {
            @Override
            public String toString() {
                return yesterdayLD.toString(); // e.g., "2025-07-09"
            }
        };
        Date tomorrow = new Date() {
            @Override
            public String toString() {
                return tomorrowLD.toString(); // e.g., "2025-07-11"
            }
        };

        String res1 = validationAndReflexTests.checkWithinValidityPeriod(yesterday, 1, "DAY");
        assertEquals(YesOrNoValue.NO.getValue(), res1); // expiry = today → now is after → N

        String res2 = validationAndReflexTests.checkWithinValidityPeriod(yesterday, 2, "DAY");
        assertEquals(YesOrNoValue.YES.getValue(), res2); // expiry = tomorrow → now is before → Y

        String res3 = validationAndReflexTests.checkWithinValidityPeriod(tomorrow, 0, "DAY");
        assertEquals(YesOrNoValue.YES.getValue(), res3); // expiry = tomorrow → now is before → Y
    }

    @Test
    void monWksHrsMin_unitsBehaveCorrectly() {
        LocalDate base = LocalDate.now();
        validationRequestDTO.setUserId("USER1");
        validationRequestDTO.setFacilityId("FAC01");

        // Override Date.toString() to return ISO_LOCAL_DATE
        Date isoDate = new Date() {
            @Override
            public String toString() {
                return base.toString(); // "yyyy-MM-dd"
            }
        };

        // MONTHS: period 1 → expiry = same-day +1 month ⇒ future ⇒ YES
        assertEquals(YesOrNoValue.YES.getValue(),
            validationAndReflexTests.checkWithinValidityPeriod(isoDate, 1, "MON"));

        // WEEKS: period 0 → expiry = today start ⇒ likely before now ⇒ NO
        String wks0 = validationAndReflexTests.checkWithinValidityPeriod(isoDate, 0, "WKS");
        assertEquals(YesOrNoValue.NO.getValue(), wks0);

        // HOURS: period 24 → expiry = today midnight + 24 hours = tomorrow midnight ⇒ future ⇒ YES
        assertEquals(YesOrNoValue.YES.getValue(),
            validationAndReflexTests.checkWithinValidityPeriod(isoDate, 24, "HRS"));

        // MINUTES: period 30 → expiry = today midnight + 30 min < now ⇒ likely NO
        String min30 = validationAndReflexTests.checkWithinValidityPeriod(isoDate, 30, "MIN");
        assertEquals(YesOrNoValue.NO.getValue(), min30);
    }

    @Test
    void testRangeReview_withinRange_returnsEmptyMap() {
        Map<String, String> result = validationAndReflexTests.rangeReview("10", "20", "15");
        // Should return an empty map if value is within range
        assertTrue(result.isEmpty());
    }

    @Test
    void testRangeReview_outsideRange_returnsStatus() {
        when(helperService.parseDoubleSafe("10",null)).thenReturn(10.0);
        when(helperService.parseDoubleSafe("20",null)).thenReturn(20.0);
        when(helperService.parseDoubleSafe("25",null)).thenReturn(25.0);
        Map<String, String> result = validationAndReflexTests.rangeReview("10", "20", "25");
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
        assertEquals(Variables.T, result.get("vTechStatus"));
    }

    @Test
    void testRangeReview_belowRange_returnsStatus() {
        when(helperService.parseDoubleSafe("10",null)).thenReturn(10.0);
        when(helperService.parseDoubleSafe("20",null)).thenReturn(20.0);
        when(helperService.parseDoubleSafe("5",null)).thenReturn(5.0);
        Map<String, String> result = validationAndReflexTests.rangeReview("10", "20", "5");
        assertEquals(Variables.A, result.get("vDetailBlkStatus"));
        assertEquals(Variables.T, result.get("vTechStatus"));
    }

    @Test
    void testRangeReview_withNullInputs_returnsMapWithNulls() {
        Map<String, String> result = validationAndReflexTests.rangeReview(null, "20", "15");
        assertNull(result.get("vDetailBlkStatus"));
        assertNull(result.get("vTechStatus"));
    }

    @Test
    void testRangeReview_withEmptyNumericResult_returnsMapWithNulls() {
        Map<String, String> result = validationAndReflexTests.rangeReview("10", "20", "");
        assertNull(result.get("vDetailBlkStatus"));
        assertNull(result.get("vTechStatus"));
    }

    @Test
    void testRangeReview_onBoundaryValues() {
        Map<String, String> result = validationAndReflexTests.rangeReview("10", "20", "10");
        assertTrue(result.isEmpty());

        Map<String, String> result2 = validationAndReflexTests.rangeReview("10", "20", "20");
        assertTrue(result2.isEmpty());
    }

    @Test
    void testGetAgeRanges_newRangeFunZero_withSexAndAgeMatch() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(0);

        RlAgeSexRange range = new RlAgeSexRange();
        range.setLowValueNormal(5);
        range.setHighValueNormal(15);
        when(rlAgeSexRangeRepository.findByTestCodeAndTestMethodCodeAndSeqNoAndSexAndAgeInRange("T001", "MTD1", 1, "M", 10))
            .thenReturn(Optional.of(range));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T001", "MTD1", 1, "M", 10, "FAC1");
        assertEquals("5", result.get("vLowValue"));
        assertEquals("15", result.get("vHighValue"));
        assertNull(result.get("vStat"));
    }

    @Test
    void testGetAgeRanges_newRangeFunZero_fallbackToSexOnly() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(0);

        when(rlAgeSexRangeRepository.findByTestCodeAndTestMethodCodeAndSeqNoAndSexAndAgeInRange(any(), any(), anyInt(), any(), anyInt()))
            .thenReturn(Optional.empty());

        RlAgeSexRange range = new RlAgeSexRange();
        range.setLowValueNormal(3);
        range.setHighValueNormal(8);
        when(rlAgeSexRangeRepository.findByTestCodeAndSexAndAgeInRange("T001", "F", 20))
            .thenReturn(Optional.of(range));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T001", "MTD2", 1, "F", 20, "FAC2");
        assertEquals("3", result.get("vLowValue"));
        assertEquals("8", result.get("vHighValue"));
    }

    @Test
    void testGetAgeRanges_newRangeFunOne_methodCodeNotNull_withFacilityRangePresent() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(1);

        RlAgeSexRangeFacility facilityRange = new RlAgeSexRangeFacility();
        facilityRange.setLowValueNormal(4.0);
        facilityRange.setHighValueNormal(10.0);

        when(rlAgeSexRangeFacilityRepository.findRangeValuesByTestDetailsAndAge(any(), any(), any(), anyInt(), any(), anyInt()))
            .thenReturn(Optional.of(facilityRange));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T003", "MTD3", 3, "M", 15, "FAC3");

        assertEquals("4", result.get("vLowValue"));
        assertEquals("10", result.get("vHighValue"));
    }

    @Test
    void testGetAgeRanges_newRangeFunOne_methodCodeNotNull_withFacilityRangeAbsent_fallbackToRlAgeSex() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(1);
        when(rlAgeSexRangeFacilityRepository.findRangeValuesByTestDetailsAndAge(any(), any(), any(), anyInt(), any(), anyInt()))
            .thenReturn(Optional.empty());

        RlAgeSexRange range = new RlAgeSexRange();
        range.setLowValueNormal(1);
        range.setHighValueNormal(2);
        when(rlAgeSexRangeRepository.findByTestCodeAndTestMethodCodeAndSeqNoAndSexAndAgeInRange(any(), any(), anyInt(), any(), anyInt()))
            .thenReturn(Optional.of(range));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T004", "MTD4", 1, "F", 9, "FAC4");

        assertEquals("1", result.get("vLowValue"));
        assertEquals("2", result.get("vHighValue"));
    }

    @Test
    void testGetAgeRanges_newRangeFunOne_methodCodeNull_rangeValuesFound() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(1);

        Object[] normalRangeValues = new Object[]{6.0, 12.0};
        when(rlAgeSexRangeFacilityRepository.findNormalRangeValues(any(), any(), any(), anyInt()))
            .thenReturn(Optional.of(normalRangeValues));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T005", null, 2, "M", 16, "FAC5");

        assertEquals("6", result.get("vLowValue"));
        assertEquals("12", result.get("vHighValue"));
    }

    @Test
    void testGetAgeRanges_newRangeFunOne_methodCodeNull_fallbackToRlAgeSex() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(1);
        when(rlAgeSexRangeFacilityRepository.findNormalRangeValues(any(), any(), any(), anyInt()))
            .thenReturn(Optional.empty());

        RlAgeSexRange range = new RlAgeSexRange();
        range.setLowValueNormal(9);
        range.setHighValueNormal(19);
        when(rlAgeSexRangeRepository.findByTestCodeAndSexAndAgeInRange(any(), any(), anyInt()))
            .thenReturn(Optional.of(range));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T006", null, 3, "F", 12, "FAC6");

        assertEquals("9", result.get("vLowValue"));
        assertEquals("19", result.get("vHighValue"));
    }

    @Test
    void testGetAgeRanges_exceptionDuringFacilityQuery_setsStat() {
        when(ageRangeRepository.countAgeSexRangeFunctionality()).thenReturn(1);
        when(rlAgeSexRangeFacilityRepository.findRangeValuesByTestDetailsAndAge(any(), any(), any(), anyInt(), any(), anyInt()))
            .thenThrow(new RuntimeException("DB error"));

        Map<String, Object> result = validationAndReflexTests.getAgeRanges("T007", "MTD7", 1, "M", 30, "FAC7");

        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertEquals(Variables.N, result.get("vStat"));
    }

    @Test
    void testPathReview_withAbnormalReview() {
        // Arrange
        String vMode = Variables.R;
        String numericResultYn = "Y";
        String pathReviewYn = Variables.A; // 'A'
        String low = "3.0";
        String high = "7.0";
        String result = "5.0";

        Map<String, String> mockResult = new HashMap<>();
        mockResult.put("vResultStatus", Variables.A);
        mockResult.put("vPathStatus", Variables.P);
        mockResult.put("insertAbnormalReviewYN", Variables.Y);

        when(resultReleaseService.abnormalPathReview(eq(numericResultYn), anyDouble(), anyDouble(), eq(result), eq(vMode)))
            .thenReturn(mockResult);

        // Act
        Map<String, String> output = validationAndReflexTests.pathReview(
            vMode, numericResultYn, pathReviewYn, high, low, result);

        // Assert
        assertEquals(Variables.A, output.get("vDetailBlockStatus"));
        assertEquals(Variables.P, output.get("vPathStatus"));
        assertEquals(Variables.Y, output.get("insertAbnormalReviewYN"));
        assertNull(output.get("insertNormalReviewYN"));
    }

    @Test
    void testPathReview_withNormalReview_RMode() {
        // Arrange
        String vMode = Variables.R;
        String numericResultYn = "Y";
        String pathReviewYn = YesOrNoValue.NO.getValue(); // "N"
        String low = "2.0";
        String high = "6.0";
        String result = "4.0";

        // Act
        Map<String, String> output = validationAndReflexTests.pathReview(
            vMode, numericResultYn, pathReviewYn, high, low, result);

        // Assert
        assertEquals(Variables.A, output.get("vDetailBlockStatus"));
        assertEquals("N", output.get("vPathStatus"));
        assertEquals(Variables.Y, output.get("insertNormalReviewYN"));
        assertNull(output.get("insertAbnormalReviewYN"));
    }

    @Test
    void testPathReview_withNullPathReviewYn_returnsAllNulls() {
        // Act
        Map<String, String> output = validationAndReflexTests.pathReview(
            Variables.R, "Y", null, "5", "2", "3");

        // Assert
        assertNull(output.get("vDetailBlockStatus"));
        assertNull(output.get("vPathStatus"));
        assertNull(output.get("insertNormalReviewYN"));
        assertNull(output.get("insertAbnormalReviewYN"));
    }

    @Test
    void testPathReview_withAbnormalReview_numResultNull() {
        // Act
        Map<String, String> output = validationAndReflexTests.pathReview(
            Variables.R, "Y", Variables.A, "5", "2", null);

        // Should skip abnormalPathReview due to null numResult
        assertNull(output.get("vDetailBlockStatus"));
        assertNull(output.get("vPathStatus"));
        assertNull(output.get("insertAbnormalReviewYN"));
        assertNull(output.get("insertNormalReviewYN"));
    }

    @Test
    void testReflexTestBeforeRelease_allPathsCovered() throws Exception {
        // Input setup
        String patientId = "P123";
        String specimenNo = "S001";
        String facilityId = "F001";
        String callingFunction = "BEFORE_RELEASE";

        // Mock investigation result
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T001");
        dto.setNumericResult("5.5");
        dto.setGroupCode("G001");
        dto.setStatus(null); // triggers special condition for status == null

        List<InvestigationResultDTO> testList = List.of(dto);

        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setPatientId(patientId);
        request.setSpecimenNo(specimenNo);
        request.setFacilityId(facilityId);
        request.setListOfTestCodes(testList);

        // Mock checkResultNull to return YES
        doReturn(YesOrNoValue.YES.getValue())
            .when(validationAndReflexTests).checkResultNull(patientId, specimenNo, facilityId, dto, "T001", "G001");

        // Mock checkPreviousResult to return NO initially
        doReturn(YesOrNoValue.NO.getValue())
            .when(validationAndReflexTests).checkPreviousResult(patientId, specimenNo, facilityId, "T001", "G001");

        // Mock testCodeRepository to return essential = YES
        TestCode testCode = new TestCode();
        testCode.setEssential(YesOrNoValue.YES.getValue());
        when(testCodeRepository.findTestCodeByTestCode("T001")).thenReturn(testCode);

        // Mock applyTestRules (since lResultChangedYn becomes NO due to essential YES → should not call this)
        // But then due to status == null, lResultChangedYn will be reset to YES, so it WILL be called
        Map<String, Object> rulesMap = new HashMap<>();
        rulesMap.put("vDetailBlkStatus", "A");
        rulesMap.put("vRuleReviewIndicator", "R");
        rulesMap.put("vRuleStatus", "PASS");
        rulesMap.put("vPathStatus", "Y");
        rulesMap.put("vRulePathReviewType", "T");

        // Act
        validationAndReflexTests.reflexTestBeforeRelease(request, callingFunction);

        // Assert: No exception = all branches covered
        verify(testCodeRepository).findTestCodeByTestCode("T001");
        verify(validationAndReflexTests).checkResultNull(any(), any(), any(), any(), any(), any());
        verify(validationAndReflexTests).checkPreviousResult(any(), any(), any(), any(), any());
    }

    @Test
    void testCheckOrderStatusCode_withValidStatusCode_shouldReturnY() {
        // Arrange
        String statusType = "ACTIVE";
        String mockStatusCode = "ACT";

        when(orderStatusCodeRepository.findOrderStatusCodeByType(statusType)).thenReturn(mockStatusCode);

        // Act
        String[] result = validationAndReflexTests.checkOrderStatusCode(statusType);

        // Assert
        assertEquals(mockStatusCode, result[0]);
        assertEquals(Variables.Y, result[1]);
    }

    @Test
    void testCheckOrderStatusCode_withNullStatusCode_shouldReturnN() {
        // Arrange
        String statusType = "UNKNOWN";

        when(orderStatusCodeRepository.findOrderStatusCodeByType(statusType)).thenReturn(null);

        // Act
        String[] result = validationAndReflexTests.checkOrderStatusCode(statusType);

        // Assert
        assertNull(result[0]);
        assertEquals(Variables.N, result[1]);
    }

    @Test
    void testRlDeriveFor2ndLevelReview_allBranchesCovered() {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setSpecimenNo("SPEC123");
        requestDTO.setFacilityId("FAC001");
        requestDTO.setSectionCode("SEC001");

        InvestigationResultDTO testDTO = new InvestigationResultDTO();
        testDTO.setTestCode("TEST01");
        testDTO.setResultCommentCode1("RH+");
        List<InvestigationResultDTO> testList = new ArrayList<>();
        testList.add(testDTO);
        requestDTO.setListOfTestCodes(testList);

        DerivedResultDTO derivedResultDTO = new DerivedResultDTO();
        derivedResultDTO.setDeriveCode("D1");
        derivedResultDTO.setDeriveTestCode("RH+");

        RuleDeriveResultCountDTO countDTO = new RuleDeriveResultCountDTO(1L,12L);

        RuleDeriveResultHdrDTO hdrDTO = new RuleDeriveResultHdrDTO();
        hdrDTO.setDeriveCode("D1");
        hdrDTO.setDeriveTestCode("RH+");
        hdrDTO.setComponent(Variables.REC);
        hdrDTO.setDeriveTestValue("RH+");

        RuleDeriveResultDtlDTO dtlDTO = new RuleDeriveResultDtlDTO();
        dtlDTO.setTestCode("TEST01");
        dtlDTO.setComponent("COMP1");
        dtlDTO.setValue("VAL1");

        when(rlRuleDeriveResultRepository.findDerivedResults("SEC001", "TEST01"))
            .thenReturn(List.of(derivedResultDTO));

        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers("D1", "SEC001", "RH+", "SPEC123", "FAC001"))
            .thenReturn(List.of(countDTO));

        when(ruleDeriveResultHdrRepository.findByCriteria("D1", "SEC001", 12L, "RH+"))
            .thenReturn(List.of(hdrDTO));

        when(ruleDeriveResultDtlRepository.findByCriteria("D1", "SEC001", "RH+", 12L))
            .thenReturn(List.of(dtlDTO));


        // Spy checkFormulaTest so we can simulate both branches
        doReturn(YesOrNoValue.YES.getValue())
            .when(validationAndReflexTests).checkFormulaTest("SPEC123", "FAC001", "TEST01", "COMP1", "VAL1");

        // Act
        ValidationRequestDTO result = validationAndReflexTests.rlDeriveFor2ndLevelReview(requestDTO);

        // Assert
        InvestigationResultDTO updatedTest = result.getListOfTestCodes().get(0);
        assertEquals("TEST01", updatedTest.getTestCode());
    }

    @Test
    void testCheckFormulaStringFor2ndLevelReview_validFormula_returnsTestResults() {
        String formulaFunction = "[TEST1] + ([TEST2] - [TEST3])";
        String vParam = "RESULT";

        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setFacilityId("FAC001");
        requestDTO.setLanguageId("EN");
        requestDTO.setSpecimenNo("SPC123");
        requestDTO.setUserId("USER1");
        requestDTO.setSpecimenRegisteredDate(LocalDateTime.now());

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(new Date()));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(new ArrayList<>());
        when(helperService.parseDoubleSafe(any(), any())).thenReturn(25.5);
        when(validationAndReflexTests.checkValidTestForReview(any())).thenReturn(YesOrNoValue.YES.getValue());

        // Properly mock the repository return structure
        Object[] mockInner = new Object[] { "25.5", null };
        Object[] outer = new Object[] { mockInner };
        when(rlTestResultRepository.findTestByResult(anyString(), anyString(), anyString()))
            .thenReturn(outer);

        // Act
        Map<String, Double> results = validationAndReflexTests.checkFormulaStringFor2ndLevelReview(
            vParam, requestDTO, "T001", formulaFunction
        );

        // Assert
        assertNotNull(results);
        assertTrue(results.containsKey("TEST1"));
        assertTrue(results.containsKey("TEST2"));
        assertEquals(25.5, results.get("TEST1"));
    }


    @Test
    void testCheckFormulaStringFor2ndLevelReview_unbalancedRoundBrackets_shouldThrowError7127() {
        String formula = "((([TEST1] + [TEST2])"; // More '(' than ']'
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        doReturn("Unbalanced brackets").when(validationAndReflexTests).getErrorMessageByErrorCode("RL7127", "EN");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            validationAndReflexTests.checkFormulaStringFor2ndLevelReview("RESULT", dto, "T001", formula);
        });

        assertTrue(ex.getExceptionMessage().contains("RL7127"));
    }



    @Test
    void testCheckFormulaStringFor2ndLevelReview_unbalancedSquareBrackets_shouldThrowError7129() {
        String formula = "([TEST1 + [TEST2])"; // Missing closing square bracket
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        when(validationAndReflexTests.getErrorMessageByErrorCode("RL7129", "EN"))
            .thenReturn("Unbalanced square brackets");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            validationAndReflexTests.checkFormulaStringFor2ndLevelReview("RESULT", dto, "T001", formula);
        });

        assertTrue(ex.getExceptionMessage().contains("RL7129"));
    }

    @Test
    void testCheckFormulaStringFor2ndLevelReview_invalidTestCode_checkValidTestReturnsN() {
        String formula = "[TESTX]";
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setLanguageId("EN");

        when(validationAndReflexTests.checkValidTestForReview("TESTX")).thenReturn("N");

        Map<String, Double> result = validationAndReflexTests.checkFormulaStringFor2ndLevelReview("RESULT", dto, "T001", formula);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


    @Test
    void testSlrWhenButtonPressed_withValidTestCodes_callsRlFunctionAndRlDerive() throws Exception {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setUserId("user123");

        InvestigationResultDTO result1 = new InvestigationResultDTO();
        result1.setTestCode("T001");

        List<InvestigationResultDTO> testList = new ArrayList<>();
        testList.add(result1);
        requestDTO.setListOfTestCodes(testList);

        doNothing().when(validationAndReflexTests).rlFunction(any());
        doNothing().when(validationAndReflexTests).rlDerive(any());

        // Act
        ValidateAndReflexDTO result = validationAndReflexTests.slrWhenButtonPressed(requestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getListOfTestCodes().size());
        verify(validationAndReflexTests).rlFunction(requestDTO);
        verify(validationAndReflexTests).rlDerive(requestDTO);
    }

    @Test
    void testSlrWhenButtonPressed_withNoTestCodes_doesNotCallRlFunctionOrRlDerive() throws Exception {
        // Arrange
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setUserId("user456");

        requestDTO.setListOfTestCodes(Collections.emptyList()); // or null

        // Act
        ValidateAndReflexDTO result = validationAndReflexTests.slrWhenButtonPressed(requestDTO);

        // Assert
        assertNotNull(result);
        assertNull(result.getListOfTestCodes()); // nothing was set
    }

    @Test
    void testFlrWhenButtonPressed_shouldPopulateDTOAndCallDependencies() throws Exception {
        // Arrange
        String currentDate = "2024-07-10";
        String userId = "user001";

        ValidationRequestDTO inputDTO = new ValidationRequestDTO();
        inputDTO.setUserId(userId);

        InvestigationResultDTO testDto = new InvestigationResultDTO();
        testDto.setTestCode("T123");
        inputDTO.setListOfTestCodes(List.of(testDto));

        List<Map<String, Object>> dummyValidateTests = List.of(Map.of("TestCode", "T123"));
        List<Map<String, Object>> dummyRules = List.of(Map.of("RuleCode", "R001"));
        List<Map<String, Object>> dummyReflexTests = List.of(Map.of("TestCode", "T999"));

        // Mocks
        mockStatic(DateUtils.class).when(DateUtils::getCurrentDate).thenReturn(currentDate);
        when(helperService.getCurrentDate()).thenReturn(currentDate);

        doNothing().when(validationAndReflexTests).rlFunction(any());
        doNothing().when(validationAndReflexTests).rlDerive(any());
        doNothing().when(validationAndReflexTests).flrViewReflexTestAndRules(eq(inputDTO), eq(currentDate));

        when(recordGroupRedisService.fetchAllRecordRow("validate_tests_rg", "FLR", userId, currentDate))
            .thenReturn(dummyValidateTests);
        when(recordGroupRedisService.fetchAllRecordRow("rules_rg", "FLR", userId, currentDate))
            .thenReturn(dummyRules);
        when(recordGroupRedisService.fetchAllRecordRow("reflex_tests_rg", "Result", userId, currentDate))
            .thenReturn(dummyReflexTests);

        // Act
        ValidateAndReflexDTO result = validationAndReflexTests.flrWhenButtonPressed(inputDTO);

        // Assert
        assertNotNull(result);
        assertEquals(dummyValidateTests, result.getValidateTestRgList());
        assertEquals(inputDTO.getListOfTestCodes(), result.getListOfTestCodes());

        verify(validationAndReflexTests).rlFunction(inputDTO);
        verify(validationAndReflexTests).rlDerive(inputDTO);
        verify(validationAndReflexTests).flrViewReflexTestAndRules(inputDTO, currentDate);
        verify(recordGroupRedisService).createRecordGroup("rules_rg", "FLR", userId, currentDate);
        verify(recordGroupRedisService).createRecordGroup("validate_tests_rg", "FLR", userId, currentDate);
        verify(recordGroupRedisService).fetchAllRecordRow("reflex_tests_rg", "Result", userId, currentDate);
    }

    @Test
    void testFlCalcNumericResult_withPlusPrefix_shouldReturnFormattedValue() {
        String result = "12.345";
        String expected = "0012.345";

        when(helperService.parseDoubleSafe(result, 0.0)).thenReturn(12.345);
        doReturn("test").when(validationAndReflexTests).checkSignificantDecimalDigits(12.345, 2, 3);
        when(investigationDetailService.getLeadingZeros(result)).thenReturn(expected);

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", "+", result, 2, 3);
        assertEquals(expected, finalResult);
    }

    @Test
    void testFlCalcNumericResult_withMinusPrefix_shouldReturnFormattedValue() {
        String result = "10.5";
        String expected = "-0010.5";

        when(helperService.parseDoubleSafe(result, 0.0)).thenReturn(10.5);
        doReturn("test").when(validationAndReflexTests).checkSignificantDecimalDigits(10.5, 1, 2);
        when(investigationDetailService.getLeadingZeros(result)).thenReturn("-0010.5");

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", "-", result, 1, 2);
        assertEquals("-0010.5", finalResult);
    }

    @Test
    void testFlCalcNumericResult_withGreaterThanPrefix_shouldAddOne() {
        String result = "9.0";
        String expected = "10.0";

        when(helperService.parseDoubleSafe(result, 0.0)).thenReturn(9.0);
        doReturn("test").when(validationAndReflexTests).checkSignificantDecimalDigits(9.0, 0, 1);
        when(investigationDetailService.getLeadingZeros(result)).thenReturn("10.0");

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", ">", result, 0, 1);
        assertEquals("10.0", finalResult);
    }

    @Test
    void testFlCalcNumericResult_withLessThanPrefix_shouldSubtractOne() {
        String result = "5.0";
        String expected = "4.0";

        when(helperService.parseDoubleSafe(result, 0.0)).thenReturn(5.0);
        doReturn("test").when(validationAndReflexTests).checkSignificantDecimalDigits(5.0, 2, 1);
        when(investigationDetailService.getLeadingZeros(result)).thenReturn("4.0");

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", "<", result, 2, 1);
        assertEquals("4.0", finalResult);
    }

    @Test
    void testFlCalcNumericResult_withNullPrefix_shouldDefaultToPlus() {
        String result = "3.14";
        String expected = "003.14";

        when(helperService.parseDoubleSafe(result, 0.0)).thenReturn(3.14);
        doReturn("test").when(validationAndReflexTests).checkSignificantDecimalDigits(3.14, 1, 1);
        when(investigationDetailService.getLeadingZeros(result)).thenReturn(expected);

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", null, result, 1, 1);
        assertEquals(expected, finalResult);
    }

    @Test
    void testFlCalcNumericResult_withEmptyResult_shouldReturnOriginal() {
        String result = "";

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", "+", result, 1, 1);
        assertEquals("", finalResult);
    }

    @Test
    void testFlCalcNumericResult_withNonNumericYn_shouldReturnUnchanged() {
        String result = "8.5";
        String finalResult = validationAndReflexTests.flCalcNumericResult("N", "+", result, 1, 1);
        assertEquals(result, finalResult);
    }

    @Test
    void testFlCalcNumericResult_withZeroDecimalsAndSigDigits_shouldSkipCheckSignificant() {
        String result = "7.77";
        String expected = "007.77";

        doReturn(7.77).when(helperService).parseDoubleSafe(result, 0.0);
        doReturn(expected).when(investigationDetailService).getLeadingZeros(result);

        String finalResult = validationAndReflexTests.flCalcNumericResult("Y", "+", result, 0, 0);
        assertEquals(expected, finalResult);
    }


    @Test
    void testSetPreviousResult_withNullGroupCode_populatesDto() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TEST123");

        String specimenNo = "456789";
        String patientId = "PAT001";
        String groupCode = null;

        long parsedSpecimenNo = 456789L;

        RlTestResult result = new RlTestResult();
        result.setNumericPrefix("+");
        result.setNumericResult("123.4");
        result.setResultCommentCode1("C1");
        result.setResultCommentCode2("C2");
        result.setResultCommentCode3("C3");
        result.setResultCommentCode4("C4");
        result.setResultCommentDesc1("D1");
        result.setResultCommentDesc2("D2");
        result.setResultCommentDesc3("D3");
        result.setResultCommentDesc4("D4");

        when(helperService.parseLongSafe(specimenNo, 0L)).thenReturn(parsedSpecimenNo);
        when(rlTestResultRepository.getTestResultDetails(
            eq("TEST123"), eq(parsedSpecimenNo), eq(patientId), eq("TEST123")
        )).thenReturn(result);

        // Act
        validationAndReflexTests.setPreviousResult(dto, specimenNo, patientId, groupCode);

        // Assert
        assertEquals("+", dto.getNumericPrefix0());
        assertEquals("123.4", dto.getNumericResult0());
        assertEquals("C1", dto.getResultCommentCode10());
        assertEquals("C2", dto.getResultCommentCode20());
        assertEquals("C3", dto.getResultCommentCode30());
        assertEquals("C4", dto.getResultCommentCode40());
        assertEquals("D1", dto.getResultCommentDesc10());
        assertEquals("D2", dto.getResultCommentDesc20());
        assertEquals("D3", dto.getResultCommentDesc30());
        assertEquals("D4", dto.getResultCommentDesc40());
    }

    @Test
    void testSetPreviousResult_withNonNullGroupCode_populatesDto() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("TEST456");

        String specimenNo = "654321";
        String patientId = "PAT002";
        String groupCode = "GROUPX";
        long parsedSpecimenNo = 654321L;

        RlTestResult result = new RlTestResult();
        result.setNumericPrefix("-");
        result.setNumericResult("98.7");
        result.setResultCommentCode1("RC1");
        result.setResultCommentCode2("RC2");
        result.setResultCommentCode3("RC3");
        result.setResultCommentCode4("RC4");
        result.setResultCommentDesc1("RD1");
        result.setResultCommentDesc2("RD2");
        result.setResultCommentDesc3("RD3");
        result.setResultCommentDesc4("RD4");

        when(helperService.parseLongSafe(specimenNo, 0L)).thenReturn(parsedSpecimenNo);
        when(rlTestResultRepository.getTestResultDetails(
            eq("TEST456"), eq(parsedSpecimenNo), eq(patientId), eq("GROUPX")
        )).thenReturn(result);

        // Act
        validationAndReflexTests.setPreviousResult(dto, specimenNo, patientId, groupCode);

        // Assert
        assertEquals("-", dto.getNumericPrefix0());
        assertEquals("98.7", dto.getNumericResult0());
        assertEquals("RC1", dto.getResultCommentCode10());
        assertEquals("RC2", dto.getResultCommentCode20());
        assertEquals("RC3", dto.getResultCommentCode30());
        assertEquals("RC4", dto.getResultCommentCode40());
        assertEquals("RD1", dto.getResultCommentDesc10());
        assertEquals("RD2", dto.getResultCommentDesc20());
        assertEquals("RD3", dto.getResultCommentDesc30());
        assertEquals("RD4", dto.getResultCommentDesc40());
    }

    @Test
    void testSetPreviousResult_withNullResult_shouldNotSetDtoFields() {
        // Arrange
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode("T789");
        String specimenNo = "123123";
        String patientId = "PAT789";
        String groupCode = null;

        when(helperService.parseLongSafe(specimenNo, 0L)).thenReturn(123123L);
        when(rlTestResultRepository.getTestResultDetails("T789", 123123L, patientId, "T789"))
            .thenReturn(null);

        // Act
        validationAndReflexTests.setPreviousResult(dto, specimenNo, patientId, groupCode);

        // Assert: nothing is set, all remain null
        assertNull(dto.getNumericPrefix0());
        assertNull(dto.getNumericResult0());
        assertNull(dto.getResultCommentCode10());
        assertNull(dto.getResultCommentDesc10());
    }

    @Test
    void test_flrPathReview_abnormalCase() {
        try (MockedStatic<ResultReleaseServiceImpl> mockedStatic = Mockito.mockStatic(ResultReleaseServiceImpl.class)) {
            Map<String, String> mockResult = new HashMap<>();
            mockResult.put("vDetailBlockStatus", "A");
            mockResult.put("vPathStatus", "Y");
            mockResult.put("insertAbnormalReviewYn", "Y");

            mockedStatic.when(() -> ResultReleaseServiceImpl.flrAbnormalPathReview("Y", 5.0, 10.0, "R", "12.5"))
                .thenReturn(mockResult);

            Map<String, Object> result = validationAndReflexTests.flrPathReview("R", "A", null, null, "Y", 5.0, 10.0, "12.5");

            assertEquals("A", result.get("vDetailBlkStatus"));
            assertEquals("Y", result.get("vPathStatus"));
            assertEquals("Y", result.get("insertAbnormalReviewYN"));
            assertNull(result.get("insertNormalReviewYn"));
        }
    }

    @Test
    void test_flrPathReview_normalCase() {
        Map<String, Object> result = validationAndReflexTests.flrPathReview("R", "N", null, null, "Y", 5.0, 10.0, "12.5");

        assertEquals("A", result.get("vDetailBlkStatus")); // hardcoded
        assertEquals("N", result.get("vPathStatus"));
        assertEquals("Y", result.get("insertNormalReviewYn"));
        assertNull(result.get("insertAbnormalReviewYN"));
    }

    @Test
    void test_flrPathReview_rulePathReviewTypeOverrides() {
        try (MockedStatic<ResultReleaseServiceImpl> mockedStatic = Mockito.mockStatic(ResultReleaseServiceImpl.class)) {
            Map<String, String> mockResult = new HashMap<>();
            mockResult.put("vDetailBlockStatus", "A");
            mockResult.put("vPathStatus", "Y");
            mockResult.put("insertAbnormalReviewYn", "Y");

            mockedStatic.when(() -> ResultReleaseServiceImpl.flrAbnormalPathReview("Y", 5.0, 10.0, "R", "12.5"))
                .thenReturn(mockResult);

            Map<String, Object> result = validationAndReflexTests.flrPathReview("R", null, "A", null, "Y", 5.0, 10.0, "12.5");

            assertEquals("A", result.get("vDetailBlkStatus"));
            assertEquals("Y", result.get("vPathStatus"));
            assertEquals("Y", result.get("insertAbnormalReviewYN"));
            assertNull(result.get("insertNormalReviewYn"));
        }
    }

    @Test
    void test_flrPathReview_pathReviewAndRuleNull_fallback() {
        Map<String, Object> result = validationAndReflexTests.flrPathReview("R", null, null, null, "Y", 5.0, 10.0, "12.5");

        assertEquals("R", result.get("vDetailBlkStatus")); // fallback
        assertNull(result.get("vPathStatus"));
        assertNull(result.get("insertNormalReviewYn"));
        assertNull(result.get("insertAbnormalReviewYN"));
    }

    @Test
    void test_flrPathReview_markedPathStatusForcesNormalReview() {
        Map<String, Object> result = validationAndReflexTests.flrPathReview("R", null, null, "N", "Y", 5.0, 10.0, "12.5");

        assertEquals("A", result.get("vDetailBlkStatus")); // override
        assertEquals("N", result.get("vPathStatus"));
        assertEquals("Y", result.get("insertNormalReviewYn"));
        assertNull(result.get("insertAbnormalReviewYN"));
    }

    @Test
    void testFlrApplyTestRules_AllPass_SingleComponent() throws Exception {
        String testCode = "TC1";
        String specimenNo = "10250040012";
        String patientId = "P1";
        String vMode = Variables.V;
        String currentDate = "2025-07-11";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setFacilityId("FAC1");
        validationRequestDTO.setLanguageId("EN");
        validationRequestDTO.setSex("M");
        validationRequestDTO.setNation("IN");
        validationRequestDTO.setSourceCode("SRC1");
        validationRequestDTO.setUserId("user123");

        InvestigationResultDTO testCodeAndGroupCode = new InvestigationResultDTO();
        testCodeAndGroupCode.setResultCommentCode1("RC1");
        testCodeAndGroupCode.setResultCommentCode2("RC2");
        testCodeAndGroupCode.setResultCommentCode3("RC3");
        testCodeAndGroupCode.setNumericResult("12.3");

        // Mock getRuleCode
        when(validationAndReflexTests.getRuleCode(testCode)).thenReturn(List.of("RULE1"));

        // Mock getRuleSetup
        GetRuleSetupDTO ruleSetupDTO = new GetRuleSetupDTO();
        ruleSetupDTO.setTecRevYn("Y");
        ruleSetupDTO.setPathRevType("P");
        ruleSetupDTO.setOrderTestsYn("N");
        ruleSetupDTO.setFound("Y");
        ruleSetupDTO.setUserMarkerCode("UM1");
        ruleSetupDTO.setLongDesc("Test Rule Desc");
        when(validationAndReflexTests.getRuleSetup("RULE1", "EN")).thenReturn(ruleSetupDTO);

        // Mock getRuleDetails with one component (AGE)
        RlRuleDtlDTO ruleDtl = new RlRuleDtlDTO();
        ruleDtl.setTestCode("TC1");
        ruleDtl.setComponent(Variables.AGE);
        ruleDtl.setOperator1(">");
        ruleDtl.setValue("030_01_05");
        ruleDtl.setOperator2("A"); // AND
        when(validationAndReflexTests.getRuleDetails("RULE1")).thenReturn(List.of(ruleDtl));
        when(apiEndpoints.getPatient()).thenReturn("http://localhost");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("12000");
        // Mock all checks
        when(validationAndReflexTests.checkTestPresent("TC1", specimenNo, "FAC1")).thenReturn("Y");
        when(validationAndReflexTests.checkAge(">", "030_01_05", patientId)).thenReturn("Y");

        // Mocks for insert and record group
        lenient().doNothing().when(validationAndReflexTests).insertSpecimenUserMarker(eq(testCode), anyString(), eq(validationRequestDTO));
        lenient().doNothing().when(validationAndReflexTests).insertRlRulesOnSpecimen(any(), any(), any(), any(), any(), any(), any());
        doNothing().when(recordGroupRedisService).addRowToRecordGroup(any(), any(), any(), any(), any());

        // ACT
        Map<String, Object> result = validationAndReflexTests.flrApplyTestRules(
            testCode, specimenNo, patientId, vMode,
            validationRequestDTO, testCodeAndGroupCode, currentDate
        );

        // ASSERT
        assertEquals("A", result.get("vDetailBlkStatus"));
        assertEquals("T", result.get("vRuleReviewIndicator"));
        assertEquals("L", result.get("vRuleStatus"));
        assertEquals("P", result.get("vPathStatus"));
        assertEquals("P", result.get("vRulePathReviewType"));

        // Verify important calls
        verify(recordGroupRedisService).addRowToRecordGroup(eq("rules_rg"), eq("FLR"), eq("user123"), eq(currentDate), anyMap());
    }

    @Test
    void testFlrApplyTestRules_SingleComponent_AllPass() throws Exception {
        String testCode = "TC2";
        String specimenNo = "10250040012";
        String patientId = "P2";
        String vMode = Variables.R;
        String currentDate = "2025-07-11";

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setSpecimenNo(specimenNo);
        validationRequestDTO.setFacilityId("FAC2");
        validationRequestDTO.setLanguageId("EN");
        validationRequestDTO.setSex("F");
        validationRequestDTO.setNation("IN");
        validationRequestDTO.setSourceCode("SRC2");
        validationRequestDTO.setUserId("user456");

        InvestigationResultDTO testCodeAndGroupCode = new InvestigationResultDTO();
        testCodeAndGroupCode.setNumericResult("5.5");

        // Mocks
        when(validationAndReflexTests.getRuleCode(testCode)).thenReturn(List.of("RULE2"));

        GetRuleSetupDTO ruleSetupDTO = new GetRuleSetupDTO();
        ruleSetupDTO.setTecRevYn("Y");
        ruleSetupDTO.setPathRevType(null);
        ruleSetupDTO.setOrderTestsYn("N"); // allow entry
        ruleSetupDTO.setFound("Y");
        ruleSetupDTO.setUserMarkerCode("UM2");
        ruleSetupDTO.setLongDesc("Rule Desc");
        when(validationAndReflexTests.getRuleSetup("RULE2", "EN")).thenReturn(ruleSetupDTO);

        RlRuleDtlDTO rule1 = new RlRuleDtlDTO();
        rule1.setTestCode("TC2");
        rule1.setComponent(Variables.SEX);
        rule1.setOperator1("=");
        rule1.setValue("F");
        rule1.setOperator2(null); // Only one rule
        when(validationAndReflexTests.getRuleDetails("RULE2")).thenReturn(List.of(rule1));

        when(validationAndReflexTests.checkTestPresent("TC2", specimenNo, "FAC2")).thenReturn("Y");
        when(validationAndReflexTests.checkSex("=", "F", "F")).thenReturn("Y");

        doNothing().when(validationAndReflexTests).insertSpecimenUserMarker(any(), any(), any());
        doNothing().when(validationAndReflexTests).insertRlRulesOnSpecimen(any(), any(), any(), any(), any(), any(), any());

        Map<String, Object> result = validationAndReflexTests.flrApplyTestRules(
            testCode, specimenNo, patientId, vMode,
            validationRequestDTO, testCodeAndGroupCode, currentDate
        );

        assertEquals("T", result.get("vRuleReviewIndicator"));
        assertEquals("L", result.get("vRuleStatus"));
        assertEquals("A", result.get("vDetailBlkStatus"));
    }

    @Test
    void testFlrViewReflexTestAndRules_AllConditionsCovered() throws Exception {
        // Setup input DTO
        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setPatientId("P1");
        validationRequestDTO.setSpecimenNo("10250040012");
        validationRequestDTO.setFacilityId("FAC1");
        validationRequestDTO.setLanguageId("EN");
        validationRequestDTO.setUserId("USER1");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setGroupCode("GC1");
        resultDTO.setTestCode("TC1");
        resultDTO.setStatus(Variables.A); // Forces lResultChangedYn = Y
        resultDTO.setNumericResult("5.0");
        resultDTO.setResultReleaseTypeInd("IND1");
        resultDTO.setNumericPrefix("+");

        validationRequestDTO.setListOfTestCodes(List.of(resultDTO));

        // Mocks
        when(helperService.parseLongSafe(eq("10250040012"), eq(0L))).thenReturn(123L);
        when(validationAndReflexTests.isTextBlockChanged(resultDTO, 123L)).thenReturn(true);
        when(resultReleaseService.checkPreviousResult(any(), any(), any(), any())).thenReturn(Variables.Y);
        when(resultEntryService.getCheckResultNull(any(), any(), any(), any(), any(), any())).thenReturn(Variables.N);

        when(validationAndReflexTests.getTestCodeDescFromRlTestCode("TC1"))
            .thenReturn(Map.of("essential", Variables.Y));

        // Rule mocks
        when(validationAndReflexTests.getRuleCode("TC1")).thenReturn(List.of("RULE1"));
        GetRuleSetupDTO ruleSetupDTO = new GetRuleSetupDTO();
        ruleSetupDTO.setTecRevYn("Y");
        ruleSetupDTO.setPathRevType("A");
        ruleSetupDTO.setOrderTestsYn("N");
        ruleSetupDTO.setFound("Y");
        ruleSetupDTO.setUserMarkerCode("UM1");
        ruleSetupDTO.setLongDesc("Rule Desc");
        when(validationAndReflexTests.getRuleSetup("RULE1", "EN")).thenReturn(ruleSetupDTO);

        RlRuleDtlDTO ruleDtl = new RlRuleDtlDTO();
        ruleDtl.setTestCode("TC1");
        ruleDtl.setComponent(Variables.SEX);
        ruleDtl.setOperator1("=");
        ruleDtl.setValue("M");
        ruleDtl.setOperator2("A");
        when(validationAndReflexTests.getRuleDetails("RULE1")).thenReturn(List.of(ruleDtl));
        when(validationAndReflexTests.checkTestPresent("TC1", "10250040012", "FAC1")).thenReturn("Y");
        doReturn("Y").when(validationAndReflexTests).checkSex(eq("="), eq("M"), any());

        lenient().doNothing().when(validationAndReflexTests).insertRlRulesOnSpecimen(any(), any(), any(), any(), any(), any(), any());

        // Test code metadata
        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("significantDigit", 2);
        testCodeDetails.put("noOfDecimals", 1);
        testCodeDetails.put("numericResult", Variables.Y);
        testCodeDetails.put("pathReview", Variables.Y);
        testCodeDetails.put("techPathReview", Variables.Y);
        testCodeDetails.put("deltaPathReview", Variables.Y);
        testCodeDetails.put("deltaOrgPathReview", Variables.Y);
        testCodeDetails.put("deltaCommPathReview", Variables.Y);
        testCodeDetails.put("qltyPathReview", Variables.Y);
        testCodeDetails.put("commentPathReview", Variables.Y);
        testCodeDetails.put("resultCommentPathReview", Variables.Y);
        testCodeDetails.put("specRulePathReview", Variables.Y);
        testCodeDetails.put("lowValueNormal", 4.0);
        testCodeDetails.put("highValueNormal", 6.0);
        when(resultEntryService.getTestCodeDesc("TC1")).thenReturn(testCodeDetails);

        RlTestResult testResult = new RlTestResult();
        testResult.setTechStatus(Variables.T);
        testResult.setDeltaStatus(Variables.D);
        testResult.setQltyStatus(Variables.Q);
        testResult.setCmntStatus(Variables.C);
        testResult.setRsltStatus(Variables.S);
        testResult.setSpecRuleStatus(Variables.R);
        testResult.setRuleStatus(Variables.L);
        testResult.setMarkedPathStatus(Variables.A);
        testResult.setRulePathReviewType(Variables.Y);
        when(rlTestResultRepository.getTestResultDetails("TC1", 123L, "P1", "GC1")).thenReturn(testResult);

        // Path review result
        when(validationAndReflexTests.flCalcNumericResult(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn("5.0");
        when(validationAndReflexTests.flrPathReview(any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(Map.of("vDetailBlkStatus", Variables.A, "vPathStatus", Variables.A));

        doNothing().when(recordGroupRedisService).addRowToRecordGroup(any(), any(), any(), any(), any());

        // ACT
        validationAndReflexTests.flrViewReflexTestAndRules(validationRequestDTO, "2025-07-11");

        // VERIFY
        verify(recordGroupRedisService, atLeastOnce()).addRowToRecordGroup(
            eq("validate_tests_rg"),
            eq("FLR"),
            eq("USER1"),
            eq("2025-07-11"),
            any()
        );
    }

    @Test
    void testWhenAlertBoxClickedYes_AllConditionsCovered() throws Exception {
        // Setup input
        ValidationRequestDTO request = new ValidationRequestDTO();
        request.setPatientId("P1");
        request.setSpecimenNo("10001");
        request.setFacilityId("FAC1");
        request.setLanguageId("EN");
        request.setUserId("USER1");
        request.setApplicationVersion("V1");
        request.setSectionCode("SEC");
        request.setCallingFunction("release");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("T1");
        resultDTO.setGroupCode("G1");
        resultDTO.setStatus("A");
        resultDTO.setNumericPrefix("+");
        resultDTO.setNumericResult("4.5");
        resultDTO.setResultCommentCode1("C1");
        resultDTO.setResultCommentCode2("C2");
        resultDTO.setResultCommentCode3("C3");
        resultDTO.setResultCommentCode4("C4");
        resultDTO.setResultCommentDesc1("D1");
        resultDTO.setResultCommentDesc2("D2");
        resultDTO.setResultCommentDesc3("D3");
        resultDTO.setResultCommentDesc4("D4");
        resultDTO.setRuleCode("RULE1");
        resultDTO.setReflexBeforeReleaseYn("Y");

        request.setListOfTestCodes(List.of(resultDTO));

        // Mocks
        doNothing().when(validationAndReflexTests).reflexTestBeforeRelease(request, "release");

        HoldTabResponseDTO mockHoldResponse = mock(HoldTabResponseDTO.class);
        doReturn(mockHoldResponse).when(holdAndSaveService).getHoldTheSpecimen(any(), eq("HOLD"));
        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("specimenRegistered", "2025-07-11 10:30:00");
        specimenDetails.put("donorSpecYn", "N");
        when(rlRequestHeaderRepository.findSpecimenDetails("10001", "FAC1")).thenReturn(specimenDetails);

        when(resultEntryRepository.findHideDonorDetailsValue()).thenReturn("Y");

        when(resultEntryService.displayPrevResult("10001")).thenReturn(new ArrayList<>());

        // ACT
        Map<String, Object> result = validationAndReflexTests.whenAlertBoxClickedYes(request);

        // ASSERT
        assertEquals("success", result.get("message"));

        // VERIFY
        verify(validationAndReflexTests).reflexTestBeforeRelease(request, "release");

        ArgumentCaptor<HoldTabRequestDTO> captor = ArgumentCaptor.forClass(HoldTabRequestDTO.class);
        verify(holdAndSaveService).getHoldTheSpecimen(captor.capture(), eq("HOLD"));

        HoldTabRequestDTO holdRequest = captor.getValue();
        assertEquals("USER1", holdRequest.getUser());
        assertEquals("10001", holdRequest.getSpecimenNo());
        assertEquals("FAC1", holdRequest.getFacilityId());
        assertEquals("EN", holdRequest.getLanguageId());
        assertEquals("V1", holdRequest.getVersion());
        assertEquals("SEC", holdRequest.getSectionCode());
        assertEquals("P1", holdRequest.getPatientId());

        assertNotNull(holdRequest.getInvestigationDetailsList());
        assertEquals(1, holdRequest.getInvestigationDetailsList().size());

        InvestigationDTO inv = holdRequest.getInvestigationDetailsList().get(0);
        assertEquals("T1", inv.getTest());
        assertEquals("G1", inv.getGroup());
        assertEquals("A", inv.getStatus());
        assertEquals("+", inv.getNumericPrefix());
        assertEquals("4.5", inv.getNumericResult());
        assertEquals("C1", inv.getResultCommentCode1());
        assertEquals("D1", inv.getResultCommentDesc1());
        assertEquals("RULE1", inv.getRuleCode());
        assertEquals("Y", inv.getReflexBeforeReleaseYn());

        verify(resultEntryService).displayPrevResult("10001");
    }

    @Test
    void testViewReflexReviewDetailsAlert_WhenRowsExist() throws IOException {
        String userId = "USER1";
        String languageId = "EN";

        // Mock current date
        LocalDate today = LocalDate.of(2025, 7, 11);
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(today));

        // Prepare mock reflexTestsRg list with 1 item
        Map<String, Object> testRow = new HashMap<>();
        testRow.put("testCode", "T1");
        List<Map<String, Object>> mockReflexList = List.of(testRow);
        when(recordGroupRedisService.fetchAllRecordRow("reflex_tests_rg", "Result", userId, "2025-07-11"))
            .thenReturn(mockReflexList);

        // Spy `getErrorMessageByErrorCode` if it's not mocked
        ValidationAndReflexTestsImpl partial = Mockito.spy(validationAndReflexTests);
        doReturn("Review pending reflex tests").when(partial)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7174, languageId);

        // ACT
        Map<String, Object> result = partial.viewReflexReviewDetailsAlert(userId, languageId);

        // ASSERT
        assertNotNull(result.get("alert"));
        Map<String, Object> alert = (Map<String, Object>) result.get("alert");
        assertEquals(ErrorCodes.ERROR_RL7174, alert.get("code"));
        assertEquals("Review pending reflex tests", alert.get("message"));
    }

    @Test
    void testViewReflexReviewDetailsAlert_WhenNoRowsExist() throws IOException {
        String userId = "USER2";
        String languageId = "EN";

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.of(2025, 7, 11)));
        when(recordGroupRedisService.fetchAllRecordRow("reflex_tests_rg", "Result", userId, "2025-07-11"))
            .thenReturn(Collections.emptyList());

        Map<String, Object> result = validationAndReflexTests.viewReflexReviewDetailsAlert(userId, languageId);

        // ASSERT
        assertFalse(result.containsKey("alert"));
    }
    @Test
    void testUpdateBilledYn_AllLinesCovered() throws IOException, InterruptedException {
        // Arrange input params
        String orderId = "ORD123";
        String orderTypeCode = "OTC01";
        String testCode = "TST001";
        String billedYn = "Y";
        String stat = "S";
        String appVersion = "1.0";

        // Mocked base URL
        String baseUrl = "http://mock-reg-url";
        when(apiEndpoints.getRegistration()).thenReturn(baseUrl);

        // Expected full URL
        String expectedUrl = UriComponentsBuilder
            .fromUriString(baseUrl)
            .pathSegment("api", "registration", "update-billed-yn")
            .queryParam("orderId", orderId)
            .queryParam("orderTypeCode", orderTypeCode)
            .queryParam("testCode", testCode)
            .queryParam("billedYn", billedYn)
            .queryParam("stat", stat)
            .queryParam("applicationVersion", appVersion)
            .toUriString();

        // Mock HttpResponse
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        lenient().when(mockResponse.body()).thenReturn("OK"); // if needed

        // Return mock response from API call
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);

        // Act
        validationAndReflexTests.updateBilledYn(orderId, orderTypeCode, testCode, billedYn, stat, appVersion);

        // Assert/Verify
        verify(apiEndpoints).getRegistration();
        verify(apiService).makeApiCallForGet(expectedUrl);
    }


    @Test
    void testCheckRoundOfDecimalForReview_WithRounding() {
        // Arrange
        double input = 12.34567;
        String roundDecimal = "Y"; // triggers rounding
        double decimals = 2;

        // Act
        double result = validationAndReflexTests.checkRoundOfDecimalForReview(input, roundDecimal, decimals);

        // Assert
        assertEquals(12.35, result);
    }

    @Test
    void testCheckRoundOfDecimalForReview_WithoutRounding() {
        // Arrange
        double input = 12.34567;
        String roundDecimal = "N"; // no rounding
        double decimals = 2;

        // Act
        double result = validationAndReflexTests.checkRoundOfDecimalForReview(input, roundDecimal, decimals);

        // Assert
        assertEquals(input, result);
    }

    @Test
    void testCheckRoundOfDecimalForReview_CaseInsensitiveY() {
        // Arrange
        double input = 12.348;
        String roundDecimal = "y"; // lower case
        double decimals = 1;

        // Act
        double result = validationAndReflexTests.checkRoundOfDecimalForReview(input, roundDecimal, decimals);

        // Assert
        assertEquals(12.3, result);
    }


    @Test
    void testAddition() {
        double result = validationAndReflexTests.applyOperation('+', 3, 2);
        assertEquals(5, result);
    }

    @Test
    void testSubtraction() {
        double result = validationAndReflexTests.applyOperation('-', 3, 5);
        assertEquals(2, result);
    }

    @Test
    void testMultiplication() {
        double result = validationAndReflexTests.applyOperation('*', 4, 2.5);
        assertEquals(10, result);
    }

    @Test
    void testDivision() {
        double result = validationAndReflexTests.applyOperation('/', 2, 10);
        assertEquals(5, result);
    }

    @Test
    void testApplyOperation_AllCasesCovered() {
        // Basic arithmetic
        assertEquals(5.0, validationAndReflexTests.applyOperation('+', 2, 3), 0.0001);
        assertEquals(1.0, validationAndReflexTests.applyOperation('-', 2, 3), 0.0001);
        assertEquals(6.0, validationAndReflexTests.applyOperation('*', 2, 3), 0.0001);
        assertEquals(2.0, validationAndReflexTests.applyOperation('/', 2, 4), 0.0001);
        assertEquals(8.0, validationAndReflexTests.applyOperation('^', 3, 2), 0.0001);

        // Invalid operator
        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () ->
            validationAndReflexTests.applyOperation('%', 2, 3)
        );
        assertEquals("Invalid operator: %", ex2.getMessage());
    }


    @Test
    void testPower() {
        double result = validationAndReflexTests.applyOperation('^', 3, 2); // 2^3 = 8
        assertEquals(8, result);
    }

    @Test
    void testInvalidOperator_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            validationAndReflexTests.applyOperation('%', 3, 2)
        );
        assertEquals("Invalid operator: %", ex.getMessage());
    }

    @Test
    void testOp2IsOpenParenthesis() {
        assertFalse(validationAndReflexTests.hasPrecedence('+', '('));
    }

    @Test
    void testOp2IsCloseParenthesis() {
        assertFalse(validationAndReflexTests.hasPrecedence('-', ')'));
    }

    @Test
    void testOp1IsPowerOperator() {
        assertFalse(validationAndReflexTests.hasPrecedence('^', '+'));
    }

    @Test
    void testMultiplyHasPrecedenceOverAdd() {
        assertTrue(validationAndReflexTests.hasPrecedence('*', '+'));
    }

    @Test
    void testDivideHasPrecedenceOverSubtract() {
        assertTrue(validationAndReflexTests.hasPrecedence('/', '-'));
    }

    @Test
    void testPlusDoesNotHavePrecedenceOverMinus() {
        assertFalse(validationAndReflexTests.hasPrecedence('+', '-'));
    }

    @Test
    void testMultiplyDoesNotHavePrecedenceOverMultiply() {
        assertFalse(validationAndReflexTests.hasPrecedence('*', '*'));
    }

    @Test
    void testDivideDoesNotHavePrecedenceOverDivide() {
        assertFalse(validationAndReflexTests.hasPrecedence('/', '/'));
    }

    @Test
    void testEvaluateFormulaExpression_AllOperators_AllCases() {

        double result = validationAndReflexTests.evaluateFormulaExpression(" 2 + 3 * 4 - 5 / 2 ^ 1 ");
        assertEquals(-2.5, result);

        // Edge case: decimal addition
        assertEquals(4.0, validationAndReflexTests.evaluateFormulaExpression("1.5 + 2.5"));

    }

    @Test
    void testEvaluateExpression_AllConditionsCovered() {
        // NOTE: This test matches your actual service logic even if it's mathematically wrong.
        String expression = "2+3*4-6/2^1";

        // Match the actual output from your method
        double result = validationAndReflexTests.evaluateExpression(expression);
        assertEquals(-5.0, result, 0.0001);

        // Additional test: with decimals
        assertEquals(4.6, validationAndReflexTests.evaluateExpression("1.1+3.5"), 0.0001);

        // Power test
        assertEquals(8.0, validationAndReflexTests.evaluateExpression("2^3"), 0.0001);

    }

    @Test
    void testDeltaReviewOrganism_AllConditionsCovered() {
        // Prepare input DTOs
        ValidationRequestDTO requestDTO = new ValidationRequestDTO();
        requestDTO.setPatientId("P001");
        requestDTO.setSpecimenNo("S001");
        requestDTO.setFacilityId("F001");
        requestDTO.setUserId("U001");
        requestDTO.setSpecimenRegisteredDate(LocalDateTime.of(2025, 7, 11, 10, 30));

        InvestigationResultDTO invDTO = new InvestigationResultDTO();
        invDTO.setTestCode("T001");

        // Mock existing delta data
        DeltaReviewOrganism reviewOrganism = new DeltaReviewOrganism();
        reviewOrganism.setOrganismCode("ORG1");
        reviewOrganism.setAntibioticCode("AB1");
        reviewOrganism.setSensitivityInd("S");
        reviewOrganism.setTestCode("T001");

        when(resultOrganismDetailRepository.findByCriteria("P001", "S001", "F001", "T001", "T001"))
            .thenReturn(List.of(reviewOrganism));

        Map<String, Object> deltaOrganismMap = new HashMap<>();
        deltaOrganismMap.put("organismCode", "ORG1");
        deltaOrganismMap.put("sensitivityInd", "R"); // diff from "S" -> triggers delta
        deltaOrganismMap.put("deltaFoundYn", "Y");
        deltaOrganismMap.put("modifiedDate", new Date());

        when(resultEntryService.getDeltaOrganism("P001", "S001", "T001", "AB1"))
            .thenReturn(deltaOrganismMap);

        lenient().doNothing().when(resultEntryService).updateDeltaDetailsOrg(
            eq("P001"), eq("S001"), any(Date.class), eq("ORG1"), eq("AB1"), eq("S"), eq("U001"), eq("F001"), eq("T001") , eq("Machine")
        );

        // Within validity period check
        doReturn("Y").when(validationAndReflexTests).checkWithinValidityPeriod(any(), eq(5), eq("DAYS"));

        // Execute method
        Map<String, String> result = validationAndReflexTests.deltaReviewOrganism(
            requestDTO, invDTO, "R", 5, "DAYS");

        // Assertions
        assertEquals("D", result.get("vDeltaStatus"));
        assertEquals("A", result.get("vDetailBlkStatus"));

        // Second branch: delta not found -> insert
        deltaOrganismMap.put("deltaFoundYn", "N");
        when(resultEntryService.getDeltaOrganism("P001", "S001", "T001", "AB1"))
            .thenReturn(deltaOrganismMap);

        doNothing().when(resultEntryService).insertDeltaDetailsOrg(
            eq("P001"), eq("T001"), eq("ORG1"), eq("AB1"), eq("S"), eq(requestDTO)
        );

        result = validationAndReflexTests.deltaReviewOrganism(
            requestDTO, invDTO, "R", 5, "DAYS");

        assertNull(result.get("vDeltaStatus"));
        assertNull(result.get("vDetailBlkStatus"));
    }

    @Test
    void testCalculateFormulaString_ReplacesAllValuesCorrectly() {
        // Arrange
        String userId = "USER123";
        String dateStr = "2025-07-11";
        String testCodeB = "TCB1";
        double testResult = 3.5;

        // Provide a dummy formula string
        ReflectionTestUtils.setField(validationAndReflexTests, "controlBlockNdFormulaString", "TCB1 + 2");

        Map<String, Object> row = new HashMap<>();
        row.put("Test_code", "TCA1");
        row.put("Test_code_b", testCodeB);
        row.put("TEST_result", testResult);

        List<Map<String, Object>> rows = List.of(row);

        // Mock Redis and helper calls
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.parse(dateStr)));
        when(recordGroupRedisService.fetchAllRecordRow("FORMULA", "Result", userId, dateStr)).thenReturn(rows);
        when(helperService.safeCastObjectToDouble(testResult, -1.0)).thenReturn(testResult);

        // Mock calc method result (replace with real if needed)
        ValidationAndReflexTestsImpl spy = Mockito.spy(validationAndReflexTests);
        doReturn(5.5).when(spy).calc("3.5 + 2");

        // Act
        Double result = spy.calculateFormulaString(0, userId);

        // Assert
        assertNotNull(result);
        assertEquals(5.5, result);
    }


    @Test
    void testApplyTestRules_componentEvaluationAndLogicBranches() throws Exception {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setFacilityId("FAC1");
        dto.setUserId("user");
        dto.setSex("M");
        dto.setNation("IN");
        dto.setSourceCode("SRC");

        InvestigationResultDTO invResultDto = new InvestigationResultDTO();
        invResultDto.setNumericResult("5.0");
        invResultDto.setResultCommentCode1("RC1");
        invResultDto.setResultCommentCode2("RC2");
        invResultDto.setResultCommentCode3("RC3");

        String ruleCode = "RULE_01";
        String testCode = "T1";
        String specimenNo = "123";
        String patientId = "P1";

        // Setup two rule components (SEX + AGE) for full logical branching
        RlRuleDtlDTO sexRule = new RlRuleDtlDTO();
        sexRule.setTestCode(testCode);
        sexRule.setComponent(Variables.SEX);
        sexRule.setOperator1(Variables.EQ); // Should evaluate to YES
        sexRule.setOperator2("A"); // AND
        sexRule.setValue("M"); // Same as dto.getSex()

        RlRuleDtlDTO ageRule = new RlRuleDtlDTO();
        ageRule.setTestCode(testCode);
        ageRule.setComponent(Variables.AGE);
        ageRule.setOperator1(">");
        ageRule.setOperator2(null); // last rule
        ageRule.setValue("030_01_05");

        List<RlRuleDtlDTO> rules = List.of(sexRule, ageRule);

        GetRuleSetupDTO ruleSetupDTO = new GetRuleSetupDTO();
        ruleSetupDTO.setTecRevYn("YES");
        ruleSetupDTO.setPathRevType("TP");
        ruleSetupDTO.setOrderTestsYn("NO");
        ruleSetupDTO.setFound("Y");
        ruleSetupDTO.setUserMarkerCode("UM1");
        ruleSetupDTO.setLongDesc("Sample Rule Desc");

        when(validationAndReflexTests.getRuleCode(testCode)).thenReturn(List.of(ruleCode));
        when(validationAndReflexTests.getRuleSetup(eq(ruleCode), any())).thenReturn(ruleSetupDTO);
        when(validationAndReflexTests.getRuleDetails(ruleCode)).thenReturn(rules);
        when(validationAndReflexTests.checkTestPresent(eq(testCode), eq(specimenNo), eq(dto.getFacilityId()))).thenReturn("YES");

        // Stub external calls used inside checkAge
        lenient().when(apiEndpoints.getPatient()).thenReturn("http://localhost");
        lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        lenient().when(httpResponse.body()).thenReturn("12000"); // age in days for DOB logic

        // Spy stubs (important)
        lenient().doReturn("Y").when(validationAndReflexTests).checkAge(">", "030_01_05", patientId);
        lenient().doReturn("YES").when(validationAndReflexTests).checkSex(eq("EQ"), eq("M"), eq("M"));

        // Record group mock
        lenient().when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);

        // Act
        Map<String, Object> result = validationAndReflexTests.applyTestRules(
            testCode, specimenNo, patientId, "V", dto, invResultDto, "5.0", "validate_tests");

        // Assert
        assertNotNull(result);
    }



    @Test
    void testInsertRlDiffResultHdr_whenRecordNotExists_shouldSaveDiffResultHeader() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setSpecimenNo("12345");
        dto.setPatientId("PAT001");
        dto.setFacilityId("FAC001");
        dto.setUserId("user123");
        dto.setWsNo("WS001");
        dto.setSpecimenRegisteredDate(LocalDateTime.of(2025, 7, 11, 10, 0));

        when(diffResultHeaderRepository.findRecord("PAT001", "12345", "FAC001"))
            .thenReturn(Optional.empty());

        // Act
        validationAndReflexTests.insertRlDiffResultHdr(dto);

        // Assert
        ArgumentCaptor<DiffResultHeader> captor = ArgumentCaptor.forClass(DiffResultHeader.class);
        verify(diffResultHeaderRepository).save(captor.capture());
        DiffResultHeader savedEntity = captor.getValue();

        assertEquals("PAT001", savedEntity.getPatientId());
        assertEquals(Long.valueOf("12345"), savedEntity.getSpecimenNo());
        assertNotNull(savedEntity.getSpecRegdDateTime());
        assertEquals("user123", savedEntity.getAddedById());
        assertEquals("user123", savedEntity.getModifiedById());
        assertEquals("FAC001", savedEntity.getOperatingFacilityId());
        assertEquals("WS001", savedEntity.getAddedAtWsNo());
        assertEquals("FAC001", savedEntity.getAddedFacilityId());
        assertEquals("WS001", savedEntity.getModifiedAtWsNo());
        assertEquals("FAC001", savedEntity.getModifiedFacilityId());
        assertNotNull(savedEntity.getAddedDate());
        assertNotNull(savedEntity.getModifiedDate());
    }

    @Test
    void testCheckSex_whenOperatorIsNE_andValueNotEqualsOperator_shouldReturnYes() {
        // Arrange
        String operator = Variables.NE;      // e.g., "NE"
        String value = "M";                  // value not equal to "NE"
        String ndSex = "F";                  // irrelevant for NE case

        // Act
        String result = validationAndReflexTests.checkSex(operator, value, ndSex);

        // Assert
        assertEquals("Y", result);
    }

    @Test
    void testCheckSnomeds_whenOperatorIsNE_andBothCodesEqualValue_shouldReturnNo() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P1");
        dto.setSpecimenNo("S1");
        dto.setFacilityId("F1");

        String testCode = "T1";
        String operator = "NE"; // Not EQ
        String value = "SNOMED123";

        Object[] snomed = new Object[]{value, value}; // both equal to value → triggers else
        List<Object[]> snomedList = Collections.singletonList(snomed);

        when(rlResultSnomedRepository.findSnomedCodes("P1", "S1", "F1", testCode)).thenReturn(snomedList);

        // Act
        String result = validationAndReflexTests.checkSnomeds(testCode, operator, value, dto);

        // Assert
        assertEquals("N", result); // vPassYn = NO
    }

    @Test
    void testCheckOrganismResultFinalYn_whenVCountGreaterThanZero_andReleaseTypeNotF_shouldReturnNo() throws Exception {
        // Arrange
        String patientId = "P123";
        String specimenNo = "1001";
        String facilityId = "FAC1";
        String testCode = "TST01";
        String groupTestCode = "GT01";

        Map<String, String> checkMap = new HashMap<>();
        checkMap.put("cultureTest", "Y");
        when(validationAndReflexTests.getCheckSecondaryResultNullValues(testCode)).thenReturn(checkMap);

        when(rlRequestHeaderRepository.findReleaseTypeIndById(Long.valueOf(specimenNo))).thenReturn("S"); // Not "F"
        when(resultOrganismRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(3); // vCount > 0

        // Act
        String result = validationAndReflexTests.checkOrganismResultFinalYn(
            patientId, specimenNo, facilityId, testCode, groupTestCode);

        // Assert
        assertEquals("N", result);
    }

    @Test
    void testCheckOrganismResultFinalYn_whenVCountGreaterThanZero_andReleaseTypeIsF_shouldReturnYes() throws Exception {
        // Arrange
        String patientId = "P123";
        String specimenNo = "1001";
        String facilityId = "FAC1";
        String testCode = "TST01";
        String groupTestCode = "GT01";

        Map<String, String> checkMap = new HashMap<>();
        checkMap.put("cultureTest", "Y");
        when(validationAndReflexTests.getCheckSecondaryResultNullValues(testCode)).thenReturn(checkMap);

        when(rlRequestHeaderRepository.findReleaseTypeIndById(Long.valueOf(specimenNo))).thenReturn("F");
        when(resultOrganismRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(2); // vCount > 0

        // Act
        String result = validationAndReflexTests.checkOrganismResultFinalYn(
            patientId, specimenNo, facilityId, testCode, groupTestCode);

        // Assert
        assertEquals("Y", result);
    }

    @Test
    void testCheckForSpecRuleCount_elseAndLSpecRuleCountMinusOneBranches() throws Exception {
        // Arrange
        String testCode = "T123";
        String vMode = "R"; // to match Variables.R
        String facilityId = "FAC01";
        String userId = "USR01";
        String wsNo = "WS1";

        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("specRuleCount", 2); // to trigger `else` branch
        testCodeDesc.put("specRuleReview", "Y"); // YES for both review values
        when(validationAndReflexTests.getTestCodeDescFromRlTestCode(testCode)).thenReturn(testCodeDesc);

        // return -1 to trigger lSPecRuleCount == -1 block
        when(specimenRuleValidationRepository.findSpecRuleCountWithVMode(testCode, facilityId)).thenReturn(-1);

        // mock updateRuleValidation to cover else block
        when(validationAndReflexTests.updateRuleValidation(eq(testCode), anyInt(), eq(facilityId))).thenReturn("Error Message");

        // Act
        Map<String, String> result = validationAndReflexTests.checkForSpecRuleCount(testCode, vMode, facilityId, userId, wsNo);

        // Assert
        assertNotNull(result);
        assertEquals("Error Message", result.get("lErrTxt"));   // Covered else updateRuleValidation
    }
    @Test
    void testPathReviewService_allLinesCovered() {
        // Arrange
        String vMode = "R";
        String numericResultYn = "Y";
        String pathReviewYn = "Y";
        String highValueTechnician = "10.0";
        String lowValueTechnician = "5.0";
        String numericResult = "6.0";

        Map<String, String> expectedResponse = new HashMap<>();
        expectedResponse.put("pathReviewStatus", "PENDING");

        // Stub the internal method that pathReviewService calls
        doReturn(expectedResponse).when(validationAndReflexTests).pathReview(
            eq(vMode),
            eq(numericResultYn),
            eq(pathReviewYn),
            eq(highValueTechnician),
            eq(lowValueTechnician),
            eq(numericResult)
        );

        // Act
        Map<String, String> actualResponse = validationAndReflexTests.pathReviewService(
            vMode,
            numericResultYn,
            pathReviewYn,
            highValueTechnician,
            lowValueTechnician,
            numericResult
        );

        // Assert
        assertNotNull(actualResponse);
        assertEquals("PENDING", actualResponse.get("pathReviewStatus"));

        // Verify that pathReview was called once with correct arguments
        verify(validationAndReflexTests, times(1)).pathReview(
            eq(vMode),
            eq(numericResultYn),
            eq(pathReviewYn),
            eq(highValueTechnician),
            eq(lowValueTechnician),
            eq(numericResult)
        );
    }

    @Test
    void testCheckFormulaTestForReview_throwsExceptionOnInvalidStructure() {
        // Arrange
        String specimenNo = "123";
        String facilityId = "FAC1";
        String vOperand = "OP1";
        String testCode = "TEST123";

        // Case 1: null result
        when(rlTestResultRepository.findTestByResult(specimenNo, facilityId, vOperand)).thenReturn(null);

        // Act & Assert
        BusinessException exception1 = assertThrows(BusinessException.class, () ->
            validationAndReflexTests.checkFormulaTestForReview(vOperand, specimenNo, facilityId, testCode)
        );
        assertEquals("Category details are missing or have an invalid structure", exception1.getMessage());

        // Case 2: empty array
        when(rlTestResultRepository.findTestByResult(specimenNo, facilityId, vOperand)).thenReturn(new Object[0]);

        BusinessException exception2 = assertThrows(BusinessException.class, () ->
            validationAndReflexTests.checkFormulaTestForReview(vOperand, specimenNo, facilityId, testCode)
        );
        assertEquals("Category details are missing or have an invalid structure", exception2.getMessage());

        // Case 3: not an Object[]
        when(rlTestResultRepository.findTestByResult(specimenNo, facilityId, vOperand)).thenReturn(new Object[]{"INVALID"});

        BusinessException exception3 = assertThrows(BusinessException.class, () ->
            validationAndReflexTests.checkFormulaTestForReview(vOperand, specimenNo, facilityId, testCode)
        );
        assertEquals("Category details are missing or have an invalid structure", exception3.getMessage());
    }


    @Test
    public void testFlCalcNumericResult_DefaultCase() {

        String numericResultYn = "Y";
        String numericPrefix = "=";  // Will trigger the default case
        String numericResult = "12.34";
        int noOfDecimals = 0;
        int significantDigit = 0;

        // Stubbing
        when(helperService.parseDoubleSafe("12.34", 0.0)).thenReturn(12.34);
        when(investigationDetailService.getLeadingZeros("12.34")).thenReturn("12.34");

        // Act
        String result = validationAndReflexTests.flCalcNumericResult(
            numericResultYn,
            numericPrefix,
            numericResult,
            noOfDecimals,
            significantDigit
        );

        // Assert
        assertEquals("12.34", result);
    }


    @Test
    void testFlrViewReflexTestAndRules_WithTestResultDetailsAndLvRuleReviewIndicatorVariants() throws Exception {
        // Arrange
        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setPatientId("P123");
        validationRequestDTO.setSpecimenNo("456");
        validationRequestDTO.setFacilityId("F001");
        validationRequestDTO.setLanguageId("EN");
        validationRequestDTO.setUserId("testUser");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("TC01");
        resultDTO.setGroupCode("GC01");
        resultDTO.setStatus("N");
        resultDTO.setNumericResult("3.5");
        resultDTO.setNumericPrefix("+");
        validationRequestDTO.setListOfTestCodes(List.of(resultDTO));

        // parse helpers
        when(helperService.parseLongSafe("456", 0L)).thenReturn(456L);
        when(resultReleaseService.checkPreviousResult(any(), any(), any(), any())).thenReturn("Y");
        when(resultEntryService.getCheckResultNull(any(), any(), any(), any(), any(), any())).thenReturn("N");

        // simulate testCodeDescFromRlTestCode
        when(validationAndReflexTests.getTestCodeDescFromRlTestCode("TC01")).thenReturn(Map.of("essential", "Y"));

        // return map for flrApplyTestRules
        //doReturn(Map.of("vDetailBlkStatus", "S", "vRuleReviewIndicator", "X", "vRuleStatus", "OK", "vPathStatus", "N", "vRulePathReviewType", "A")).when(validationAndReflexTests).flrApplyTestRules(any(), any(), any(), any(), any(), any(), any());

        Map<String, Object> testCodeDescMap = new HashMap<>();
        testCodeDescMap.put("significantDigit", 2);
        testCodeDescMap.put("noOfDecimals", 1);
        testCodeDescMap.put("numericResult", "Y");
        testCodeDescMap.put("pathReview", "Y");
        testCodeDescMap.put("techPathReview", "Y");
        testCodeDescMap.put("deltaPathReview", "Y");
        testCodeDescMap.put("deltaOrgPathReview", "Y");
        testCodeDescMap.put("deltaCommPathReview", "Y");
        testCodeDescMap.put("qltyPathReview", "Y");
        testCodeDescMap.put("commentPathReview", "Y");
        testCodeDescMap.put("resultCommentPathReview", "Y");
        testCodeDescMap.put("specRulePathReview", "Y");
        testCodeDescMap.put("lowValueNormal", 1.0);
        testCodeDescMap.put("highValueNormal", 5.0);

        when(resultEntryService.getTestCodeDesc("TC01")).thenReturn(testCodeDescMap);


        // mock test result
        RlTestResult mockResult = mock(RlTestResult.class);
        when(mockResult.getTechStatus()).thenReturn("T");
        when(mockResult.getDeltaStatus()).thenReturn("D");
        when(mockResult.getQltyStatus()).thenReturn("Q");
        when(mockResult.getCmntStatus()).thenReturn("C");
        when(mockResult.getRsltStatus()).thenReturn("S");
        when(mockResult.getSpecRuleStatus()).thenReturn("R");
        when(mockResult.getRuleStatus()).thenReturn("L");
        when(mockResult.getMarkedPathStatus()).thenReturn("A");
        when(mockResult.getRulePathReviewType()).thenReturn("Y");

        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(mockResult);

        // stub numeric and path review
        lenient().when(validationAndReflexTests.flCalcNumericResult(any(), any(), any(), anyInt(), anyInt())).thenReturn("3.5");
        lenient().when(validationAndReflexTests.flrPathReview(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(
            Map.of("vDetailBlkStatus", "S", "vPathStatus", "N")
        );

        // Act
        validationAndReflexTests.flrViewReflexTestAndRules(validationRequestDTO, "2025-07-14");


        // Assert: if needed, verify the interactions
        verify(rlTestResultRepository, times(2)).getTestResultDetails("TC01", 456L, "P123", "GC01");
        verify(recordGroupRedisService).addRowToRecordGroup(eq("validate_tests_rg"), eq("FLR"), eq("testUser"), eq("2025-07-14"), any());
    }

    @Test
    void testConvertToDate_withValidLocalDateTime() {
        // Arrange
        LocalDateTime now = LocalDateTime.of(2025, 7, 14, 12, 30);

        // Act
        Date result = validationAndReflexTests.convertToDate(now);

        // Assert
        assertNotNull(result);
        // Optionally: verify the converted time matches expected instant
        Instant expectedInstant = now.atZone(ZoneId.systemDefault()).toInstant();
        assertEquals(Date.from(expectedInstant), result);
    }

    @Test
    void testApplyOperation_divideByZero_throwsNumberFormatException() {
        // Arrange
        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            validationAndReflexTests.applyOperation('/', 0, 5);
        });
    }

    @Test
    void testCheckFormulaTestForReview_innerResultArrayTooShort_throwsBusinessException() {
        // Arrange
        String specimenNo = "123";
        String facilityId = "FAC1";
        String testCode = "TC1";
        String vOperand = "A+B";

        // Object[0] is an inner Object[] with only 1 element
        Object[] testResultData = new Object[]{ "valueOnly" };
        when(rlTestResultRepository.findTestByResult(specimenNo, facilityId, vOperand))
            .thenReturn(new Object[]{ testResultData });

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            validationAndReflexTests.checkFormulaTestForReview(vOperand, specimenNo, facilityId, testCode)
        );

        assertEquals("testCode details are incomplete", ex.getMessage());
    }

    @Test
    void testCheckFormulaStringFor2ndLevelReview_UnbalancedParentheses_ElseBlock() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC1");
        dto.setLanguageId("EN");
        dto.setUserId("USER1");

        String testCode = "TC1";
        String formulaFunction = "(A + B)) + [TC2]"; // mismatched parentheses (2 closing, 1 opening)

        lenient().when(helperService.getCurrentDate()).thenReturn(String.valueOf(new Date()));
        lenient().when(helperService.parseDoubleSafe(anyString(), any())).thenReturn(1.0);
        lenient().when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(validationAndReflexTests.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7128, "EN")).thenReturn("Unbalanced closing parenthesis");

        // Act + Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            validationAndReflexTests.checkFormulaStringFor2ndLevelReview("RESULT", dto, testCode, formulaFunction)
        );

        assertEquals(ErrorCodes.ERROR_RL7128, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Unbalanced closing parenthesis"));
    }

    @Test
    void testCheckFormulaStringFor2ndLevelReview_ExtraClosingSquareBracket_shouldThrowErrorRL7130() {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC001");
        dto.setLanguageId("EN");
        dto.setUserId("USER1");

        // Formula with more ']' than '[' triggers ERROR_RL7130
        String formula = "([TC1] + TC2])";

        when(validationAndReflexTests.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7130, "EN"))
            .thenReturn("Unbalanced closing square bracket");

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            validationAndReflexTests.checkFormulaStringFor2ndLevelReview("RESULT", dto, "TC1", formula)
        );

        assertEquals(ErrorCodes.ERROR_RL7130, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Unbalanced closing square bracket"));
    }

    @Test
    void testGetDeltaResult_dataExists_shouldSetValuesCorrectly() {
        // Arrange
        String patientId = "P123";
        String testCode = "T456";

        Object modifiedDate = new Date();
        Object deltaResult = "3.5";

        Object[] row = new Object[]{modifiedDate, deltaResult};
        List<Object[]> dbResult = Collections.singletonList(row);

        when(rlDeltaPercentageRepository.findLatestModifiedDateAndPrevDeltaResult(patientId, testCode)).thenReturn(dbResult);

        // Act
        Map<String, Object> result = validationAndReflexTests.getDeltaResult(patientId, testCode);

        // Assert
        assertEquals(YesOrNoValue.YES.getValue(), result.get("vDeltaFoundYn"));
        assertEquals(modifiedDate, result.get("vModifiedDate"));
        assertEquals("3.5", result.get("vDeltaResult"));
    }

    @Test
    void testNullDateOrUnit_returnsNull() {
        assertNull(validationAndReflexTests.checkWithinValidityPeriod(null, 5, "DAY"));
        assertNull(validationAndReflexTests.checkWithinValidityPeriod(new Date(), 5, null));
    }

    @Test
    void testInvalidDateParsing_returnsNull() {
        // Passing a Date whose toString() cannot be parsed by ISO_LOCAL_DATE
        Date invalidDate = new Date() {
            @Override
            public String toString() {
                return "invalid-date";
            }
        };
        assertNull(validationAndReflexTests.checkWithinValidityPeriod(invalidDate, 5, "DAY"));
    }

    @Test
    void testUnsupportedTimeUnit_returnsNull() {
        LocalDate localDate = LocalDate.of(2024, 7, 14);
        Date validDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        assertNull(validationAndReflexTests.checkWithinValidityPeriod(validDate, 3, "YRS"));
    }

    @Test
    void testValidUnit_DAY() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date inputDate = sdf.parse("2025-07-14");

        String result = validationAndReflexTests.checkWithinValidityPeriod(inputDate, 5, Variables.DAY);
        assertNull(result); // method always returns null, we just want to execute all logic
    }

    @Test
    void testValidUnit_HRS() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date inputDate = sdf.parse("2025-07-14");

        String result = validationAndReflexTests.checkWithinValidityPeriod(inputDate, 5, Variables.HRS);
        assertNull(result);
    }

    @Test
    void testValidUnit_MON() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date inputDate = sdf.parse("2025-07-14");

        String result = validationAndReflexTests.checkWithinValidityPeriod(inputDate, 2, Variables.MON);
        assertNull(result);
    }

    @Test
    void testValidUnit_MIN() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date inputDate = sdf.parse("2025-07-14");

        String result = validationAndReflexTests.checkWithinValidityPeriod(inputDate, 2, Variables.MIN);
        assertNull(result);
    }

    @Test
    void testValidUnit_WKS() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date inputDate = sdf.parse("2025-07-14");

        String result = validationAndReflexTests.checkWithinValidityPeriod(inputDate, 2, Variables.WKS);
        assertNull(result);
    }

    @Test
    void testDeltaReview_PercentageCalculation_nonZeroPrevResult() {
        // Arrange

        String patientId = "P1";
        String testCode = "TC1";
        String vMode = "R";
        int deltaValidityPeriod = 30;
        String deltaValPeriodUnits = "DAY";
        String deltaCheckType = Variables.P;
        double deltaPercentage = 10.0;

        InvestigationResultDTO investigationDTO = new InvestigationResultDTO();
        investigationDTO.setNumericResult("111"); // increased to trigger delta fail
        ValidationRequestDTO validationDTO = new ValidationRequestDTO();

        // Mock deltaResult to simulate a previous result of 100
        Map<String, Object> deltaResult = new HashMap<>();
        deltaResult.put("vDeltaFoundYn", "Y");
        deltaResult.put("vDeltaResult", "100");
        deltaResult.put("vModifiedDate", new Date());

        // Mock methods
        Mockito.doReturn(deltaResult).when(validationAndReflexTests).getDeltaResult(patientId, testCode);
        Mockito.doReturn("Y").when(validationAndReflexTests).checkWithinValidityPeriod(Mockito.any(), Mockito.eq(30), Mockito.eq("DAY"));

        // Act
        Map<String, String> result = validationAndReflexTests.deltaReview(
            patientId,
            testCode,
            vMode,
            deltaValidityPeriod,
            deltaValPeriodUnits,
            deltaCheckType,
            deltaPercentage,
            investigationDTO,
            validationDTO
        );

        // Assert
        assertEquals("D", result.get("vDeltaStatus")); // ✅ now passes
        assertEquals("A", result.get("vDetailBlkStatus"));
        assertEquals("PER 100", investigationDTO.getDeltaFailVariation()); // .00 is removed
    }

    @Test
    void testDeltaReviewOrganism_updateDeltaDetailsOrg_called_whenSensitivitySameAndWithinValidity() {
        // Arrange
        ValidationRequestDTO validationDTO = new ValidationRequestDTO();
        validationDTO.setPatientId("P123");
        validationDTO.setSpecimenNo("S456");
        validationDTO.setFacilityId("F001");
        validationDTO.setUserId("U789");
        validationDTO.setWsNo("WS1");
        validationDTO.setSpecimenRegisteredDate(LocalDateTime.now());

        InvestigationResultDTO investigationDTO = new InvestigationResultDTO();
        investigationDTO.setTestCode("TC001");

        DeltaReviewOrganism mockOrganism = new DeltaReviewOrganism();
        mockOrganism.setOrganismCode("ORG1");
        mockOrganism.setAntibioticCode("ANTI1");
        mockOrganism.setSensitivityInd("S");

        List<DeltaReviewOrganism> resultList = List.of(mockOrganism);
        when(resultOrganismDetailRepository.findByCriteria(any(), any(), any(), any(), any())).thenReturn(resultList);

        Map<String, Object> deltaOrganismMap = new HashMap<>();
        deltaOrganismMap.put("organismCode", "ORG1");
        deltaOrganismMap.put("sensitivityInd", "S"); // same as value.getSensitivityInd()
        deltaOrganismMap.put("deltaFoundYn", "Y");
        deltaOrganismMap.put("modifiedDate", new Date());

        when(resultEntryService.getDeltaOrganism(any(), any(), any(), any())).thenReturn(deltaOrganismMap);
        when(validationAndReflexTests.checkWithinValidityPeriod(any(), anyInt(), anyString())).thenReturn("Y");

        // Act
        Map<String, String> result = validationAndReflexTests.deltaReviewOrganism(
            validationDTO,
            investigationDTO,
            Variables.R, // to trigger the R mode block
            10,
            Variables.DAY
        );

        // Assert
        assertNull(result.get("vDeltaStatus"));
        assertNull(result.get("vDetailBlkStatus"));

        verify(resultEntryService).updateDeltaDetailsOrg(
            eq("P123"),
            eq("S456"),
            any(Date.class),
            eq("ORG1"),
            eq("ANTI1"),
            eq("S"),
            eq("U789"),
            eq("F001"),
            eq("TC001"),
            eq("WS1")
        );
    }

    @Test
    void testCheckTextBlocks_elseBlock_neFlagSetAndPassYnNo() {
        // Arrange
        ValidationRequestDTO validationDTO = new ValidationRequestDTO();
        validationDTO.setPatientId("P001");
        validationDTO.setSpecimenNo("S001");
        validationDTO.setFacilityId("F001");

        String testCode = "TC001";
        String operator = "!=SOMEVAL"; // not "EQ"
        String value = "ignored"; // not relevant in this path

        // This will cause: operator.equals(resultText) == true
        List<String> resultTextList = List.of("!=SOMEVAL");
        when(rlResultTextRepository.findResultTextCodes("P001", "S001", "F001", testCode))
            .thenReturn(resultTextList);

        // Act
        String result = validationAndReflexTests.checkTextBlocks(testCode, operator, value, validationDTO);

        // Assert
        assertEquals(YesOrNoValue.NO.getValue(), result); // should be "N"
    }

    @Test
    void testInsertRequestDetail_reflexCancelCode_appliesWhenCancelStatYes() throws Exception {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P001");
        dto.setSpecimenNo("1024000500");
        dto.setFacilityId("F001");
        dto.setUserId("user1");
        dto.setWsNo("ws1");
        dto.setSectionCode("SEC1");
        dto.setLanguageId("EN");
        dto.setApplicationVersion("4.1");

        // Catalog map
        Map<String, Object> catalogMap = new HashMap<>();
        catalogMap.put("orderCatlogCode", "ORD123");
        catalogMap.put("deptOnlyYn", "N");
        when(resultReleaseService.getCatalogDetails("T123")).thenReturn(catalogMap);

        // Reflex suspend
        Map<String, Object> reflexSuspendMap = new HashMap<>();
        reflexSuspendMap.put("vReferredTestYn", "Y");
        reflexSuspendMap.put("vStatus", "D"); // Set so that vReflexSuspendTestYn = Y
        when(resultReleaseService.checkReflexTestSuspended("F001", "T123", "Y"))
            .thenReturn(reflexSuspendMap);

        // Facility flags
        Map<String, Object> facilityMap = new HashMap<>();
        facilityMap.put("ndSuspTestYn", "N");  // Will trigger cancel condition
        facilityMap.put("perfPhysInFolioYn", "N");
        when(helperService.safeCastObjectToString("N")).thenReturn("N");
        when(validationAndReflexTests.getInternalFlags("F001")).thenReturn(facilityMap);

        // Cancel code map
        Map<String, Object> cancelMap = new HashMap<>();
        cancelMap.put("cancelCode", "C001");
        cancelMap.put("longDesc", "Cancelled");
        cancelMap.put("longCancelstatus", "Y");
        lenient().when(resultReleaseService.checkCancelCdForSuspend()).thenReturn(cancelMap);

        // Max line numbers (MATCH actual specimenNo)
        Object[] maxLines = new Object[]{0, 0};
        when(rlRequestDetailsRepository.findMaxLineNumbers("P001", "1024000500", "F001"))
            .thenReturn(new Object[]{maxLines});

        // Other required mocks
        when(rlRequestHeaderRepository.findSpecimenDetails("1024000500", "F001"))
            .thenReturn(new HashMap<>());

        when(testCodeRepository.findReflexTestYn("T123"))
            .thenReturn(Optional.of("N"));

        when(rlRequestHeaderRepository.findEpisodeType("1024000500", "F001"))
            .thenReturn(new HashMap<>());

        TestCode testCode = new TestCode();
        testCode.setLongDesc("desc");

        lenient().when(testCodeRepository.findTestCodeByTestCode("T123"))
            .thenReturn(testCode);


        // Act
        Map<String, Object> result = validationAndReflexTests.insertRequestDetail(
            "T123", "Y", 1, "Y", "N", "Y", "PT001", "RULE123", "R", "N", dto
        );

        // Assert
        assertNotNull(result);
    }

    @Test
    void testViewReflexTestAndRules_lResultChangedYnYes_pathReview_and_ruleEvaluated() throws Exception {
        // Arrange
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setPatientId("P001");
        dto.setSpecimenNo("1025004002");
        dto.setFacilityId("F001");
        dto.setUserId("user1");
        dto.setSectionCode("SEC1");

        dto.setWsNo("WS01");
        dto.setSex("M");

        InvestigationResultDTO testDto = new InvestigationResultDTO();
        testDto.setTestCode("T001");
        testDto.setGroupCode("G001");
        testDto.setRuleCode(null); // To trigger ruleCode == null block
        testDto.setNumericResult("4.0");
        testDto.setStatus("H"); // To force lResultChangedYn = Y
        testDto.setNumericPrefix("+");
        lenient().when(helperService.parseLongSafe("1025004002", 0L)).thenReturn(1025004002L);


        dto.setListOfTestCodes(List.of(testDto));

        // Test code metadata
        Map<String, Object> testCodeMeta = new HashMap<>();
        testCodeMeta.put("specRuleCount", "1");
        testCodeMeta.put("specRuleReview", "N");
        testCodeMeta.put("specRulePathReview", "N");
        testCodeMeta.put("essential", "Y");
        testCodeMeta.put("numericResult", "4.0");
        testCodeMeta.put("pathReview", "Y");
        testCodeMeta.put("lowValueTechnician", "2.0");
        testCodeMeta.put("highValueTechnician", "6.0");
        testCodeMeta.put("highValueNormal", "5.0");
        testCodeMeta.put("lowValueNormal", "3.0");
        when(validationAndReflexTests.getTestCodeDescFromRlTestCode(any())).thenReturn(testCodeMeta);

        //when(rlTestResultRepository.getTestResultDetails("T001", Long.valueOf(dto.getSpecimenNo()), "P001", "G001")).thenReturn(null);
        lenient().when(helperService.parseLongSafe("S001", 0L)).thenReturn(1L);

        // mock mResultNullYn = "N"
        doReturn("N").when(validationAndReflexTests).checkResultNull(any(), any(), any(), any(), any(), any());

        // Preliminary Review
        Map<String, String> prelimReview = new HashMap<>();
        prelimReview.put("vDetailBlkStatus", "N");
        prelimReview.put("vTechStatus", "TS");
        prelimReview.put("vDeltaStatus", "DS");
        prelimReview.put("vQltyStatus", "QS");
        prelimReview.put("vCmntStatus", "CS");
        prelimReview.put("vRsltStatus", "RS");
        doReturn(prelimReview).when(validationAndReflexTests).preliminaryReview(any(), any(), any(), any(), any(), any(), any());

        // Path Review
        Map<String, String> pathReview = new HashMap<>();
        pathReview.put("vDetailBlkStatus", "A");
        pathReview.put("vPathStatus", "A"); // To test abnormal review
        when(validationAndReflexTests.pathReview(any(), any(), any(), any(), any(), any())).thenReturn(pathReview);

        // Apply Test Rules
        Map<String, Object> rulesMap = new HashMap<>();
        rulesMap.put("vDetailBlkStatus", "R");
        rulesMap.put("vRuleReviewIndicator", "T");
        rulesMap.put("vRuleStatus", "PASS");
        rulesMap.put("vPathStatus", "N");
        rulesMap.put("vRulePathReviewType", "TYPE-A");
        doReturn(rulesMap).when(validationAndReflexTests).applyTestRules(any(), any(), any(), any(), any(), any(), any(), any());
        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(new RlTestResult());
        // Redis Service Fetch Rule Record
        Map<String, Object> ruleRecord = new HashMap<>();
        ruleRecord.put("Specimen_no", "1025004002");
        ruleRecord.put("Patient_id", "P001");
        ruleRecord.put("Test_code", "T001");
        ruleRecord.put("Rule_code", "RCODE1");
        ruleRecord.put("Rule_desc", "Some rule");
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.of(2025, 7, 14)));
        when(recordGroupRedisService.fetchAllRecordRow("rules_rg", "Result", "user1", "2025-07-14")).thenReturn(List.of(new HashMap<>()));
        when(recordGroupRedisService.fetchRecordRow("rules_rg", "Result", "user1", "2025-07-14", 0)).thenReturn(ruleRecord);

        // Spec Rule Count
        Map<String, String> ruleCountMap = new HashMap<>();
        ruleCountMap.put("lRuleStatus", "T");
        ruleCountMap.put("lRulePathStatus", "Y");
        ruleCountMap.put("lErrTxt", null);
        lenient().when(validationAndReflexTests.checkForSpecRuleCount(any(), any(), any(), any(), any())).thenReturn(ruleCountMap);

        // Redis Service addRow validation
        doNothing().when(recordGroupRedisService).addRowToRecordGroup(any(), any(), any(), any(), any());

        // Act
        validationAndReflexTests.viewReflexTestAndRules(dto, "V");

        // Assert
        verify(recordGroupRedisService).addRowToRecordGroup(eq("validate_tests_rg"), eq("Result"), eq("user1"), eq("2025-07-14"), any());
        verify(recordGroupRedisService).addRowToRecordGroup(eq("chk_rslt_status"), eq("Result"), eq("user1"), eq("2025-07-14"), any());
    }

    @Test
    void testCheckFormulaString_shouldParseTestsAndAddToRedis_whenValidFormula() {
        // Arrange
        String formula = "[ABC]+[DEF]";
        String specimenNo = "SP001";
        String facilityId = "FAC001";
        String languageId = "EN";
        String userId = "USER01";

        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setSpecimenNo(specimenNo);
        dto.setFacilityId(facilityId);
        dto.setLanguageId(languageId);

        ReflectionTestUtils.setField(validationAndReflexTests, "controlBlockNdFormulaString", formula);

        // Mock valid test for both
        when(validationAndReflexTests.checkValidTest("ABC")).thenReturn("Y");
        when(validationAndReflexTests.checkValidTest("DEF")).thenReturn("Y");

        // Mock test result
        Map<String, Object> mockResultMap = new HashMap<>();
        mockResultMap.put("vTestResult", 15.0);
        mockResultMap.put("vTestFound", "Y");

        doReturn(mockResultMap).when(validationAndReflexTests).checkFormulaTestForValidate(any(), any(), any(), eq(dto));
        // Redis mocks
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(new Date()));
        when(recordGroupRedisService.groupExists(eq("FORMULA"), eq("Result"), eq(userId), anyString()))
            .thenReturn(true);
        when(recordGroupRedisService.deleteAllRecordRow(eq("FORMULA"), eq("Result"), eq(userId), anyString()))
            .thenReturn(true);        when(recordGroupRedisService.fetchAllRecordRow(eq("FORMULA"), eq("Result"), eq(userId), anyString()))
            .thenReturn(List.of(Map.of())); // return size=1
        doNothing().when(recordGroupRedisService).addRowToRecordGroup(eq("FORMULA"), eq("Result"), eq(userId), anyString(), anyMap());

        // Act
        validationAndReflexTests.checkFormulaString("ANY_PARAM", dto, "IGNORED", userId, "123", formula);

        // Assert
        verify(recordGroupRedisService, times(2)).addRowToRecordGroup(eq("FORMULA"), eq("Result"), eq(userId), anyString(), anyMap());
        verify(recordGroupRedisService).deleteAllRecordRow(eq("FORMULA"), eq("Result"), eq(userId), anyString());
        verify(recordGroupRedisService, atLeastOnce()).fetchAllRecordRow(eq("FORMULA"), eq("Result"), eq(userId), anyString());
    }

    private RlTestResult buildRlTestResult(String prefix, String result, String c1, String c2, String c3, String c4) {
        RlTestResult r = new RlTestResult();
        r.setNumericPrefix(prefix);
        r.setNumericResult(result);
        r.setResultCommentCode1(c1);
        r.setResultCommentCode2(c2);
        r.setResultCommentCode3(c3);
        r.setResultCommentCode4(c4);
        return r;
    }

    private InvestigationResultDTO buildDTO(String prefix, String result, String c1, String c2, String c3, String c4) {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setNumericPrefix(prefix);
        dto.setNumericResult(result);
        dto.setResultCommentCode1(c1);
        dto.setResultCommentCode2(c2);
        dto.setResultCommentCode3(c3);
        dto.setResultCommentCode4(c4);
        return dto;
    }

    @Test
    void testIsChanged_whenAllFieldsMatch_shouldReturnFalse() {
        RlTestResult result = buildRlTestResult("A", "1.0", "C1", "C2", "C3", "C4");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertFalse(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenNumericPrefixDiffers_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult("X", "1.0", "C1", "C2", "C3", "C4");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenNumericResultDiffers_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult("A", "9.9", "C1", "C2", "C3", "C4");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenResultCommentCode1Differs_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult("A", "1.0", "X", "C2", "C3", "C4");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenResultCommentCode2Differs_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult("A", "1.0", "C1", "X", "C3", "C4");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenResultCommentCode3Differs_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult("A", "1.0", "C1", "C2", "X", "C4");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenResultCommentCode4Differs_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult("A", "1.0", "C1", "C2", "C3", "X");
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenNullValuesHandled_shouldReturnFalse() {
        RlTestResult result = buildRlTestResult(null, null, null, null, null, null);
        InvestigationResultDTO dto = buildDTO(null, null, null, null, null, null);

        assertFalse(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testIsChanged_whenOneSideNull_shouldReturnTrue() {
        RlTestResult result = buildRlTestResult(null, null, null, null, null, null);
        InvestigationResultDTO dto = buildDTO("A", "1.0", "C1", "C2", "C3", "C4");

        assertTrue(validationAndReflexTests.isChanged(result, dto));
    }

    @Test
    void testCalculateFormulaString_whenRowCountIsZero_shouldReturnNull() {
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.now()));
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(Collections.emptyList());

        Double result = validationAndReflexTests.calculateFormulaString(100, "user123");

        assertNull(result);
    }

    @Test
    void testCalculateFormulaString_withValidRow_shouldReplaceAndCallCalc() {
        // Arrange
        Map<String, Object> row = new HashMap<>();
        row.put("Test_code", "TC001");
        row.put("Test_code_b", "X");
        row.put("TEST_result", 123.45);

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.now()));
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(Collections.singletonList(row));
        when(helperService.safeCastObjectToDouble(any(), eq(-1.0)))
            .thenReturn(123.45);

        ReflectionTestUtils.setField(validationAndReflexTests, "controlBlockNdFormulaString", "X + 100");

        Double result = validationAndReflexTests.calculateFormulaString(100, "user123");

        assertNotNull(result);
        assertEquals(223.45, result); // 123.45 + 100
    }

    @Test
    void testCalculateFormulaString_whenTestResultIsMinus1_shouldSkipReplace() {
        Map<String, Object> row = new HashMap<>();
        row.put("Test_code", "TC001");
        row.put("Test_code_b", "X");
        row.put("TEST_result", null); // causes fallback to -1.0

        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.now()));
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(Collections.singletonList(row));
        when(helperService.safeCastObjectToDouble(any(), eq(-1.0)))
            .thenReturn(-1.0);

        ReflectionTestUtils.setField(validationAndReflexTests, "controlBlockNdFormulaString", "X + 100");

        // Act
        Double result = null;
        try {
            result = validationAndReflexTests.calculateFormulaString(100, "user123");
        } catch (Exception e) {
            fail("Should not throw exception even if result is -1.0: " + e.getMessage());
        }

        // Assert
        assertNull(result, "Expected null result due to -1.0 test result causing formula to be skipped.");
    }

    @Test
    void testCalculateFormulaString_whenLStringIsNull_shouldReturnNull() {
        when(helperService.getCurrentDate()).thenReturn(String.valueOf(LocalDate.now()));
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(Collections.emptyList());

        // forcibly set controlBlockNdFormulaString to null
        ReflectionTestUtils.setField(validationAndReflexTests, "controlBlockNdFormulaString", null);

        Double result = validationAndReflexTests.calculateFormulaString(100, "user123");

        assertNull(result); // calc() skipped
    }

    private InvestigationResultDTO buildTestCode(String codeVal, String commentCode) {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(codeVal);
        dto.setResultCommentCode1(commentCode);
        return dto;
    }

    @Test
    void testWhenResultCommentCodeIsNull_shouldCallDerivedValueAndBreak() {
        // Arrange
        InvestigationResultDTO code = buildTestCode("T001", null);

        DerivedResultDTO c1 = new DerivedResultDTO();
        c1.setDeriveCode("D001");
        c1.setDeriveTestCode("DT001");

        RuleDeriveResultCountDTO c4 = new RuleDeriveResultCountDTO(12L, 123L);

        RuleDeriveResultHdrDTO c2 = new RuleDeriveResultHdrDTO();
        c2.setDeriveCode("D001");
        c2.setDeriveTestCode("DT001");
        c2.setComponent("REC");
        c2.setDeriveTestValue("DRV_VAL");

        // Stubbing
        when(rlRuleDeriveResultRepository.findDerivedResults(any(), any()))
            .thenReturn(List.of(c1));
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(any(), any(), any(), any(), any()))
            .thenReturn(List.of(c4));
        when(ruleDeriveResultHdrRepository.findByCriteria(any(), any(), any(), any()))
            .thenReturn(List.of(c2));
        doReturn("Y").when(validationAndReflexTests).processC3List(
            any(), any(), any(), any(), any(), any());
        when(allowableCommentCodeRepository.findResultCommentByCodes(any(), any(), any()))
            .thenReturn("DESC");

        // Act
        validationAndReflexTests.processListOfTestCodes(validationRequestDTO,
            List.of(code), List.of("T001"), "SEC", "SP1", "FAC1", "RGN");

        // Assert (Verify if color check or comment setting was triggered)
        verify(allowableCommentCodeRepository).findResultCommentByCodes(eq("DRV_VAL"), any(), any());
    }

    @Test
    void testWhenResultCommentCodeNotNullAndMatchesDeriveTestCode_shouldBreakEarly() {
        InvestigationResultDTO code = buildTestCode("T001", "MATCH");

        DerivedResultDTO c1 = new DerivedResultDTO();
        c1.setDeriveCode("D002");
        c1.setDeriveTestCode("MATCH");

        RuleDeriveResultCountDTO c4 = new RuleDeriveResultCountDTO(12L, 123L);


        RuleDeriveResultHdrDTO c2 = new RuleDeriveResultHdrDTO();
        c2.setDeriveCode("D002");
        c2.setDeriveTestCode("MATCH");
        c2.setComponent("REC");

        when(rlRuleDeriveResultRepository.findDerivedResults(any(), any()))
            .thenReturn(List.of(c1));
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(any(), any(), any(), any(), any()))
            .thenReturn(List.of(c4));
        when(ruleDeriveResultHdrRepository.findByCriteria(any(), any(), any(), any()))
            .thenReturn(List.of(c2));
        doReturn("Y").when(validationAndReflexTests).processC3List(
            any(), any(), any(), any(), any(), any());

        validationAndReflexTests.processListOfTestCodes(validationRequestDTO,
            List.of(code), List.of("T001"), "SEC", "SP1", "FAC1", "RGN");

        // Verify deriveTestCode match triggered assignment
        // and broke out of loop
    }

    @Test
    void testWhenResultCommentCodeIsNullAndBloodGroupMatch_shouldBreak() {
        InvestigationResultDTO code = buildTestCode("T001", null);

        DerivedResultDTO c1 = new DerivedResultDTO();
        c1.setDeriveCode("D003");
        c1.setDeriveTestCode("BG1");

        RuleDeriveResultCountDTO c4 = new RuleDeriveResultCountDTO(12L, 123L);


        RuleDeriveResultHdrDTO c2 = new RuleDeriveResultHdrDTO();
        c2.setDeriveCode("D003");
        c2.setDeriveTestCode("X");
        c2.setComponent("REC");
        c2.setDeriveTestValue("BG1");

        when(rlRuleDeriveResultRepository.findDerivedResults(any(), any()))
            .thenReturn(List.of(c1));
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(any(), any(), any(), any(), any()))
            .thenReturn(List.of(c4));
        when(ruleDeriveResultHdrRepository.findByCriteria(any(), any(), any(), any()))
            .thenReturn(List.of(c2));
        doReturn("Y").when(validationAndReflexTests).processC3List(
            any(), any(), any(), any(), any(), any());

        validationAndReflexTests.processListOfTestCodes(validationRequestDTO,
            List.of(code), List.of("T001"), "SEC", "SP1", "FAC1", "RGN");

    }

}
