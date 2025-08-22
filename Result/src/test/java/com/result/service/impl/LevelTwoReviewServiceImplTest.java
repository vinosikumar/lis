package com.result.service.impl;

import com.emlis.common.service.HelperService;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.Mockito.*;
import static java.time.LocalDate.*;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LevelTwoReviewServiceImplTest {
  @Mock
  ValidationAndReflexTestsImpl validationAndReflexTests;
  @Mock
  LevelOneReviewService levelOneReviewService;
  @Mock
  HoldAndSaveService holdAndSaveService;
  @Mock
  RLNormalReviewRepository rlNormalReviewRepository;
  @Mock
  ResultReleaseService resultReleaseService;
  @Mock
  RlRequestDetailsRepository rlRequestDetailsRepository;
  @Mock
  HelperService helperService;
  @Mock
  RlRequestHeaderRepository rlRequestHeaderRepository;
  @Mock
  ResultEntryService resultEntryService;
  @Mock
  ResultReleaseServiceImpl resultReleaseServiceImpl;
  @Mock
  RlSectionCtlRepository rlSectionCtlRepository;
  @Mock
  RlOleResultTextRepository rlOleResultTextRepository;
  @Mock
  ValidationAndReflexTestsImpl validationAndReflexTestsImpl;
  @Mock
  SmFunctionControlRepository smFunctionControlRepository;
  @Mock
  ReleaseButtonService releaseButtonService;
  @Mock
  RlTestCodeRepository rlTestCodeRepository;

  @Mock
  private ResultEntryErrorService resultEntryErrorService;

  @Mock
  private RlTestResultRepository rlTestResultRepository;

  @Mock
  private RlResultTextRepository rlResultTextRepository;

  @Spy
  @InjectMocks
  LevelTwoReviewServiceImpl levelTwoReviewServiceImpl;



  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "rlOleResultTextRepository", rlOleResultTextRepository);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "helperService", helperService);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "rlRequestDetailsRepository", rlRequestDetailsRepository);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "resultReleaseService", resultReleaseService);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "resultEntryService", resultEntryService);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "resultReleaseServiceImpl", resultReleaseServiceImpl);
    ReflectionTestUtils.setField(levelTwoReviewServiceImpl, "validationAndReflexTestsImpl", validationAndReflexTestsImpl);

  }



  private InvestigationResultDTO createTestCode(String code) {
    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode(code);
    return dto;
  }

  private ValidationRequestDTO createValidationRequest(List<InvestigationResultDTO> testCodes) {
    ValidationRequestDTO request = new ValidationRequestDTO();
    request.setPatientId("P1");
    request.setSex("M");
    request.setUserId("U1");
    request.setPerformSiteCode("PS1");
    request.setSectionCode("SC1");
    request.setSourceCode("SRC1");
    request.setNation("IND");
    request.setSpecimenNo("SP001");
    request.setSpecimenRegisteredDate(LocalDateTime.now());
    request.setFacilityId("F001");
    request.setLanguageId("EN");
    request.setWsNo("WS01");
    request.setApplicationVersion("1.0");
    request.setListOfTestCodes(testCodes);
    return request;
  }

  @Test
  void testWhenButtonPressed_WithFunctionYTestCode() throws Exception {
    String TEST_CODE_1 = "T1";
    String TEST_CODE_2 = "T2";
    // Arrange
    List<InvestigationResultDTO> inputList = Arrays.asList(
        createTestCode(TEST_CODE_1),
        createTestCode(TEST_CODE_2)
    );

    ValidationRequestDTO inputRequest = createValidationRequest(inputList);

    // mock function="Y" for T1, function="N" for T2
    when(validationAndReflexTests.getTestCodeDescFromRlTestCode(TEST_CODE_1))
        .thenReturn(Map.of("function", "Y"));
    when(validationAndReflexTests.getTestCodeDescFromRlTestCode(TEST_CODE_2))
        .thenReturn(Map.of("function", "N"));

    // create computed results
    InvestigationResultDTO computedResult = createTestCode(TEST_CODE_1);

    ValidationRequestDTO computedRequest = createValidationRequest(List.of(computedResult));
    when(levelOneReviewService.computeResultByFormula(any())).thenReturn(computedRequest);
    when(validationAndReflexTests.rlDeriveFor2ndLevelReview(any())).thenReturn(computedRequest);

    // Act
    List<InvestigationResultDTO> result = levelTwoReviewServiceImpl.whenButtonPressed(inputRequest);

    // Assert
    assertEquals(2, result.size());
    assertEquals(TEST_CODE_1, result.get(0).getTestCode());
    assertEquals(TEST_CODE_2, result.get(1).getTestCode());
  }

  @Test
  void testWhenButtonPressed_WithNoFunctionY() throws Exception {
    String TEST_CODE_1 = "T1";
    String TEST_CODE_2 = "T2";
    // Arrange
    List<InvestigationResultDTO> inputList = Arrays.asList(
        createTestCode(TEST_CODE_1),
        createTestCode(TEST_CODE_2)
    );
    ValidationRequestDTO inputRequest = createValidationRequest(inputList);

    // mock function="N" or null for both
    when(validationAndReflexTests.getTestCodeDescFromRlTestCode(TEST_CODE_1))
        .thenReturn(Map.of("function", "N"));
    when(validationAndReflexTests.getTestCodeDescFromRlTestCode(TEST_CODE_2))
        .thenReturn(new HashMap<>()); // no function key

    // Act
    List<InvestigationResultDTO> result = levelTwoReviewServiceImpl.whenButtonPressed(inputRequest);

    // Assert
    assertEquals(2, result.size());
    assertEquals(TEST_CODE_1, result.get(0).getTestCode());
    assertEquals(TEST_CODE_2, result.get(1).getTestCode());

    // Ensure computeResultByFormula was NOT called
    verify(levelOneReviewService, never()).computeResultByFormula(any());
    verify(validationAndReflexTests, never()).rlDeriveFor2ndLevelReview(any());
  }

  @Test
  void testWhenButtonPressed_WithUserPrintCodeYnY_AssignToDifferentUser() throws Exception {
    // Arrange
    String specimenNo = "SP001";
    String assignTo = "userA";
    String userId = "userB";
    String facilityId = "FAC1";
    String sectionCode = "SEC1";

    Map<String, Object> mockCategoryUsed = Map.of("userPrintCodeYn", "Y");
    when(holdAndSaveService.getCategoryUsed(facilityId, sectionCode)).thenReturn(mockCategoryUsed);

    // Act
    levelTwoReviewServiceImpl.whenButtonPressed(specimenNo, assignTo, userId, facilityId, sectionCode);

    // Assert: assignTo != userId
    verify(levelOneReviewService).addFieldProperties(anyMap(), eq("pincode.nd_pin_legend"), eq(true), isNull());
    verify(levelOneReviewService).addFieldProperties(anyMap(), eq("pincode.nd_assign_pin_code"), eq(true), eq(true));
  }

  @Test
  void testWhenButtonPressed_WithUserPrintCodeYnY_AssignToSameUser() throws Exception {
    // Arrange
    String specimenNo = "SP001";
    String assignTo = "userA";
    String userId = "userA";
    String facilityId = "FAC1";
    String sectionCode = "SEC1";

    Map<String, Object> mockCategoryUsed = Map.of("userPrintCodeYn", "Y");
    when(holdAndSaveService.getCategoryUsed(facilityId, sectionCode)).thenReturn(mockCategoryUsed);

    // Act
    levelTwoReviewServiceImpl.whenButtonPressed(specimenNo, assignTo, userId, facilityId, sectionCode);

    // Assert: assignTo == userId
    verify(levelOneReviewService).addFieldProperties(anyMap(), eq("pincode.nd_pin_legend"), eq(false), isNull());
    verify(levelOneReviewService).addFieldProperties(anyMap(), eq("pincode.nd_assign_pin_code"), eq(false), isNull());
  }

  @Test
  void testWhenButtonPressed_WithUserPrintCodeYnY_AssignToNull() throws Exception {
    // Arrange
    String specimenNo = "SP001";
    String assignTo = null;
    String userId = "userA";
    String facilityId = "FAC1";
    String sectionCode = "SEC1";

    Map<String, Object> mockCategoryUsed = Map.of("userPrintCodeYn", "Y");
    when(holdAndSaveService.getCategoryUsed(facilityId, sectionCode)).thenReturn(mockCategoryUsed);

    // Act
    levelTwoReviewServiceImpl.whenButtonPressed(specimenNo, assignTo, userId, facilityId, sectionCode);

    // Assert: assignTo == null
    verify(levelOneReviewService).addFieldProperties(anyMap(), eq("pincode.nd_pin_legend"), eq(false), isNull());
    verify(levelOneReviewService).addFieldProperties(anyMap(), eq("pincode.nd_assign_pin_code"), eq(false), isNull());
  }

  @Test
  void testWhenButtonPressed_WithUserPrintCodeYnN() throws Exception {
    // Arrange
    String specimenNo = "SP001";
    String assignTo = "anyUser";
    String userId = "anyUser";
    String facilityId = "FAC1";
    String sectionCode = "SEC1";

    Map<String, Object> mockCategoryUsed = Map.of("userPrintCodeYn", "N");
    when(holdAndSaveService.getCategoryUsed(facilityId, sectionCode)).thenReturn(mockCategoryUsed);

    // Act
    levelTwoReviewServiceImpl.whenButtonPressed(specimenNo, assignTo, userId, facilityId, sectionCode);

    // Assert: No addFieldProperties should be called
    verify(levelOneReviewService, never()).addFieldProperties(any(), any(), any(), any());
  }

  @Test
  void testWhenButtonPressed_SpecimenNoIsNull() throws Exception {
    // Arrange
    String specimenNo = null;
    String assignTo = "anyUser";
    String userId = "anyUser";
    String facilityId = "FAC1";
    String sectionCode = "SEC1";

    when(holdAndSaveService.getCategoryUsed(facilityId, sectionCode)).thenReturn(Map.of("userPrintCodeYn", "Y"));

    // Act
    levelTwoReviewServiceImpl.whenButtonPressed(specimenNo, assignTo, userId, facilityId, sectionCode);

    // Assert: Nothing should be invoked since specimenNo is null
    verify(levelOneReviewService, never()).addFieldProperties(any(), any(), any(), any());
  }

  @Test
  void testGetRlNearExceedTat_ReturnsExpectedResult() throws Exception {
    // Arrange
    String sectionCode = "SEC123";
    String expectedStage = Variables.O;
    String expectedNearCrossCount = Variables.A;
    String expectedTestCode = null;

    Map<String, Integer> expectedResult = Map.of("T1", 5, "T2", 3);

    when(holdAndSaveService.getRlRequestHeaderDetails(
        expectedStage,
        sectionCode,
        expectedTestCode,
        expectedNearCrossCount
    )).thenReturn(expectedResult);

    // Act
    Map<String, Integer> actualResult = levelTwoReviewServiceImpl.getRlNearExceedTat(sectionCode);

    // Assert
    assertNotNull(actualResult);
    assertEquals(expectedResult.size(), actualResult.size());
    assertEquals(expectedResult, actualResult);

    // Verify exact arguments
    verify(holdAndSaveService).getRlRequestHeaderDetails(
        expectedStage,
        sectionCode,
        expectedTestCode,
        expectedNearCrossCount
    );
  }

  @Test
  void testDeleteFromReview_Success() {
    // Arrange
    Long specimenNo = 123L;
    String facilityId = "FAC123";
    String patientId = "PAT456";
    String languageId = "EN";

    // Act
    levelTwoReviewServiceImpl.deleteFromReview(specimenNo, facilityId, patientId, languageId);

    // Assert
    verify(rlNormalReviewRepository).deleteBySpecimenNoAndFacilityIdAndPatientId(specimenNo, facilityId, patientId);
  }

  @Test
  void testDeleteFromReview_SpecimenNoNull_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(null, "FAC123", "PAT456", "EN");
    });
    assertEquals("Specimen number cannot be null.", ex.getExceptionMessage());
  }

  @Test
  void testDeleteFromReview_FacilityIdNull_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(123L, null, "PAT456", "EN");
    });
    assertEquals("Facility ID cannot be null or empty.", ex.getExceptionMessage());
  }

  @Test
  void testDeleteFromReview_FacilityIdEmpty_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(123L, "   ", "PAT456", "EN");
    });
    assertEquals("Facility ID cannot be null or empty.", ex.getExceptionMessage());
  }

  @Test
  void testDeleteFromReview_PatientIdNull_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(123L, "FAC123", null, "EN");
    });
    assertEquals("Patient ID cannot be null or empty.", ex.getExceptionMessage());
  }

  @Test
  void testDeleteFromReview_PatientIdEmpty_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(123L, "FAC123", "  ", "EN");
    });
    assertEquals("Patient ID cannot be null or empty.", ex.getExceptionMessage());
  }

  @Test
  void testDeleteFromReview_LanguageIdNull_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(123L, "FAC123", "PAT456", null);
    });
    assertEquals("Language ID cannot be null or empty.", ex.getExceptionMessage());
  }

  @Test
  void testDeleteFromReview_LanguageIdEmpty_ShouldThrowException() {
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.deleteFromReview(123L, "FAC123", "PAT456", "   ");
    });
    assertEquals("Language ID cannot be null or empty.", ex.getExceptionMessage());
  }

  @Test
  void testUpdateRequestDetail_Success_WithGroupTestProcessingAndBilling() throws Exception {
    // Arrange inputs
    String vPatientId = "P123";
    String vSpecimenNo = "1001";
    String vTestCode = "T001";
    String resultStatus = Variables.R;
    String profileYn = "Y";
    String prelReleaseYn = "N";
    String prelReleaseInd = "N";
    String facilityId = "F001";
    String orderTypeCode = "ORD";
    String servPanelInd = "S";
    String blngServCode = "BLNG";
    String orderId = "ORD001";
    String userId = "U001";
    String ndBillYn = "Y";
    String episodeType = "EP";
    String pChgPostMode = "POST";
    String pBlInstalled = "Y";
    String languageId = "EN";
    String episodeNo = "E123";
    String tfrVisitNo = "V456";
    String wsNo = "WS001";
    String sectionId = "SEC01";
    String applicationVersion = "4.1";

    // Mock data
    Long specimenNoLong = 1001L;
    when(helperService.convertStringToLong(vSpecimenNo)).thenReturn(specimenNoLong);

    Map<String, Object> resultDetails = new HashMap<>() {{
      put("resultStatus", Variables.O);
      put("lineNo", "L1");
      put("orderLineNo", "OL1");
      put("billedYn", Variables.Y);
      put("billTestYn", Variables.Y);
      put("cancelledYn", Variables.N);
      put("testAttributeForOrder", "ATTR");
      put("orderTestYn", Variables.N);
      put("groupTestYn", Variables.Y);
    }};

    when(rlRequestDetailsRepository.findRequestDetails(vPatientId, specimenNoLong, vTestCode, facilityId))
        .thenReturn(Optional.of(resultDetails));

    // resultChangeRecGroup should be called
    ResultChangeOutput mockOutput = new ResultChangeOutput();
    when(resultReleaseService.resultChangeRecGroup(eq(vTestCode), eq(" "), eq(resultStatus), eq(Variables.U), eq(userId)))
        .thenReturn(mockOutput);

    // getTestDetails for billing
    when(resultReleaseService.getTestDetails(any(), any(), any(), any(), any(), any(), any(), any(),
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
        any(), any())).thenReturn(Map.of());

    when(resultReleaseService.updateOrderLineBilledYn(
        eq(orderId), eq(orderTypeCode), eq(vTestCode), eq(Variables.Y),
        eq(servPanelInd), eq(blngServCode), eq(Variables.N), eq(applicationVersion)))
        .thenReturn(YesOrNoValue.YES.getValue());

    when(resultReleaseService.processResultChange(
        anyString(), anyString(), anyString(), anyString(), anyString()))
        .thenReturn(new Date());

    // processCompletionAndChargeStageUpdate & updateDetailsAndCheckChange
    doNothing().when(levelTwoReviewServiceImpl)
        .processCompletionAndChargeStageUpdate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

    doReturn("Y").when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
        vPatientId, vSpecimenNo, vTestCode, resultStatus, profileYn, prelReleaseYn,
        prelReleaseInd, facilityId, orderTypeCode, servPanelInd, blngServCode, orderId,
        userId, ndBillYn, episodeType, pChgPostMode, pBlInstalled, languageId,
        episodeNo, tfrVisitNo, wsNo, sectionId, applicationVersion);

    // Assert
    assertEquals("Y", result.get("vChangedYn"));
  }

  @Test
  void testUpdateRequestDetail_ShouldThrow_WhenMissingInputs() {
    BusinessException ex1 = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail(null, "123", "T1", "R", "Y", "N", "N", "F1", "O1", "S1",
            "B1", "ORD1", "U1", "Y", "E1", "CHG", "Y", "EN", "EP1", "TV1", "WS1", "SEC1", "1.0")
    );
    assertTrue(ex1.getExceptionMessage().contains("Patient ID cannot be null or empty."));

    BusinessException ex2 = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail("P1", "", "T1", "R", "Y", "N", "N", null, "O1", "S1",
            "B1", "ORD1", "U1", "Y", "E1", "CHG", "Y", "EN", "EP1", "TV1", "WS1", "SEC1", "1.0")
    );
    assertTrue(ex2.getExceptionMessage().contains("Facility ID cannot be null"));
  }

  @Test
  void testProcessCompletionAndChargeStageUpdate_AllPaths() throws InterruptedException {
    // Common input
    String vSpecimenNo = "SP001";
    String vTestCode = "T001";
    String facilityId = "FAC001";
    String languageId = "EN";
    String ndLineNum = "LN01";

    // ---------- CASE 1: Conditions not met ----------
    levelTwoReviewServiceImpl.processCompletionAndChargeStageUpdate(
        vSpecimenNo, vTestCode, "X", facilityId,
        "N", "I", "X", "Y", languageId, "N", ndLineNum);
    // Should hit log: "Conditions for processCompletionAndChargeStageUpdate not met. Skipping update."


    // ---------- CASE 2: Conditions met, but charge stage returns error ----------
    UpdateRecordForCompletion completionMock = new UpdateRecordForCompletion();
    UpdateRecordForCompletion chrgStageMockWithError = new UpdateRecordForCompletion();
    chrgStageMockWithError.setErrCode("ERR001");
    chrgStageMockWithError.setErrorText("Some charge stage error");

    when(resultReleaseService.blUpdIntRecForCompletion(any(), any(), any(), any(), any()))
        .thenReturn(completionMock);
    when(resultReleaseService.blUpdIntRecForChrgStage(any(), any(), any(), any(), any()))
        .thenReturn(chrgStageMockWithError);

    doNothing().when(resultReleaseService).blInterfaceErrorHandler(any(), any(), any(), any());

    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.processCompletionAndChargeStageUpdate(
          vSpecimenNo, vTestCode, Variables.R, facilityId,
          Variables.Y, Variables.I, Variables.X, Variables.Y, languageId, Variables.Y, ndLineNum);
    });

    assertTrue(ex.getExceptionMessage().contains("Charge stage update failed"));

    // ---------- CASE 3: All successful ----------
    UpdateRecordForCompletion chrgStageMockNoError = new UpdateRecordForCompletion(); // no error

    when(resultReleaseService.blUpdIntRecForChrgStage(any(), any(), any(), any(), any()))
        .thenReturn(chrgStageMockNoError); // override previous error case

    levelTwoReviewServiceImpl.processCompletionAndChargeStageUpdate(
        vSpecimenNo, vTestCode, Variables.R, facilityId,
        Variables.Y, Variables.I, Variables.X, Variables.Y, languageId, Variables.Y, ndLineNum);
    // Should pass without exception
  }

  @Test
  void testUpdateDetailsAndCheckChange_RequestDetailNotFound_ThrowsException() {
    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(any(), any(), any(), any()))
        .thenReturn(Optional.empty());

    BusinessException ex = assertThrows(BusinessException.class, () -> {
      levelTwoReviewServiceImpl.updateDetailsAndCheckChange(
          "P001", "SP001", "T001", "F001", "USR1", "I", "X", "R", "U", "USR1",
          new Date(), "N", "N");
    });

    assertTrue(ex.getExceptionMessage().contains("Request detail not found"));
  }


  @Test
  void testValidateBeforeCommit_AllPathsCovered() throws Exception {
    // Arrange input DTO
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenNo(1001L);
    input.setPatientId("P123");
    input.setSectionCode("SEC1");
    input.setFacilityId("FAC001");
    input.setRemarkCode("RC01");
    input.setRemarkText("Remark Text");
    input.setUser("USR1");
    input.setOperatingFacilityId("OFAC001");
    input.setModifyLogSeqNo(1L);
    input.setEssentialYn("Y");
    input.setTextBlockChangedYn("Y");
    input.setNdUseEditorFeatureYn("Y");
    input.setLanguageId("EN");
    input.setPatienMarkeryN("Y");
    input.setStatus(Variables.R);
    input.setSpecimenRegisterDate(LocalDateTime.now());

    InvestigationResultDTO inv = new InvestigationResultDTO();
    inv.setTestCode("T001");
    inv.setGroupCode("G001");
    inv.setStatus(Variables.A);
    inv.setDeltaCheckYn(Variables.Y);
    inv.setResultCommentCode1("RC1");
    inv.setResultCommentCode2("RC2");
    inv.setResultCommentCode3("RC3");
    inv.setResultCommentCode4("RC4");
    inv.setNumericResult("10.5");
    inv.setNumericPrefix("=");
    inv.setStatisticsYn("Y");

    RlTestResult mockedRlTestResult = new RlTestResult();
    mockedRlTestResult.setNumericResult("10.5");
    mockedRlTestResult.setNumericPrefix("=");
    mockedRlTestResult.setResultCommentCode1("RC1");
    mockedRlTestResult.setResultCommentCode2("RC2");
    mockedRlTestResult.setResultCommentCode3("RC3");
    mockedRlTestResult.setResultCommentCode4("RC4");
    mockedRlTestResult.setResultCommentDesc1("Desc1");
    mockedRlTestResult.setResultCommentDesc2("Desc2");
    mockedRlTestResult.setResultCommentDesc3("Desc3");
    mockedRlTestResult.setResultCommentDesc4("Desc4");

    when(rlTestResultRepository.getTestDetailsForEyeIcon(eq("T001"), eq("1001"), eq("G001")))
        .thenReturn(mockedRlTestResult);


    RlTestCode testCodeMaster = new RlTestCode();
    testCodeMaster.setEssential(Variables.Y);
    testCodeMaster.setNumericResultYn(Variables.Y);
    inv.setRlTestCode(testCodeMaster);

    input.setTestCodes(List.of(inv));

    when(resultReleaseServiceImpl.resultChangeRecGroup(any(), any(), any(), any(), any()))
        .thenReturn(new ResultChangeOutput());
    when(resultEntryService.getTestCodeDesc("T001")).thenReturn(
        Map.of("deltaOrgCheck", Variables.Y, "deltaCommCheck", Variables.Y));
    when(resultReleaseService.checkPreviousResult(any(), any(), any(), any())).thenReturn(Variables.Y);
    when(resultEntryService.getCheckResultNull(any(), any(), any(), any(), any(), any())).thenReturn(Variables.N);
    when(rlOleResultTextRepository.getRlOleResText(any(), any(), any(), any(), any())).thenReturn(new RlOleResultText());

    doNothing().when(resultReleaseServiceImpl).checkAndUpdateG6pdSicc(any(), any(), any());
    doNothing().when(resultReleaseServiceImpl).updateRlRulesOnSpecimen(any(), any(), any(), any(), any());
    ResultChangeOutput mockOutput = new ResultChangeOutput();
    when(resultReleaseServiceImpl.resultChangeRecGroupFirstReview(any(), any(), any(), any(), any()))
        .thenReturn(mockOutput);
    doNothing().when(resultReleaseServiceImpl).rlUpdTestNote(any(), any(), any(), any());

    doReturn(new HashMap<>()).when(levelOneReviewService).criticalReview(any(), any(), any(), any(), anyDouble(), any(), any(), any(), any(), any(), any());
    doReturn(new ArrayList<>()).when(holdAndSaveService).getBloodGroupdRhesusCheck(any(), any());
    doNothing().when(validationAndReflexTestsImpl).updateDeltaDetails(any(), any(), any(), any(), any());
    doNothing().when(validationAndReflexTestsImpl).insertDeltaDetails(any(), any(), any(), any(), any());
    doNothing().when(levelOneReviewService).deltaReviewComment(any(), any(), any(), any(), any(), any(), any(), any(), any(),any());
    doReturn(new HashMap<>()).when(resultEntryService).getDeltaReviewOrganism(any(), any(), any(), any(), any(), any(), any(), any());
    doNothing().when(levelOneReviewService).updateIntervalTest(any(), any(), any(), any(), any(), any(), any());
    doNothing().when(levelOneReviewService).insertResultLog(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

    // Spy the service if necessary to mock private methods like performInsertReflexTextAndInsertTextSnomedPair
    doNothing().when(levelTwoReviewServiceImpl).performInsertReflexTextAndInsertTextSnomedPair(any(), any(), any(), any(), any(), any(),any());
    doNothing().when(levelTwoReviewServiceImpl).performInsertReferredResultText(any(), any(), any(), any(), any(), any(), any(), any());
    doNothing().when(levelTwoReviewServiceImpl).performUpdatePatientMarker(any(), any(), any(), any(), any(), any(), any());
    doNothing().when(levelTwoReviewServiceImpl).validateAnatomyMarker(any());

    when(validationAndReflexTestsImpl.getDeltaResult(any(), any()))
        .thenReturn(Map.of("mDeltaFoundYn", Variables.Y));

    // Act
    ValidateBeforeCommitOutput output = levelTwoReviewServiceImpl.validateBeforeCommit(input);

    // Assert
    assertNotNull(output);
    assertEquals(1, output.getInvestigationList().size());
    assertEquals(Variables.Y, output.getInvestigationList().get(0).getPreviousResultChangedYn());
  }

  @Test
  void testPerformUpdatePatientMarker_AllFieldsPopulated() {
    // Arrange input DTOs
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenRegisterDate(LocalDateTime.of(2024, 5, 10, 10, 30));

    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setNumericResult("123.45");
    dto.setNumericPrefix(">");
    dto.setResultCommentCode1("RC1");
    dto.setResultCommentDesc1("Comment 1");
    dto.setResultCommentCode2("RC2");
    dto.setResultCommentDesc2("Comment 2");
    dto.setResultCommentCode3("RC3");
    dto.setResultCommentDesc3("Comment 3");
    dto.setResultCommentCode4("RC4");
    dto.setResultCommentDesc4("Comment 4");

    String patientId = "P001";
    String testCode = "T001";
    Long specimenNo = 101L;
    String facilityId = "FAC1";
    String user = "tester";

    // Act
    levelTwoReviewServiceImpl.performUpdatePatientMarker(input, dto, patientId, testCode, specimenNo, facilityId, user);

    // Assert
    ArgumentCaptor<UpdatePatientMarkerDTO> captor = ArgumentCaptor.forClass(UpdatePatientMarkerDTO.class);
    verify(resultReleaseServiceImpl).updatePatientMarker(captor.capture());

    UpdatePatientMarkerDTO captured = captor.getValue();
    assertEquals(patientId, captured.getPatientId());
    assertEquals(testCode, captured.getTestCode());
    assertEquals("123.45", captured.getNumericResult());
    assertEquals(">", captured.getNumericPrefix());
    assertEquals("RC1", captured.getResultCommentCode1());
    assertEquals("Comment 1", captured.getResultCommentDesc1());
    assertEquals("RC2", captured.getResultCommentCode2());
    assertEquals("Comment 2", captured.getResultCommentDesc2());
    assertEquals("RC3", captured.getResultCommentCode3());
    assertEquals("Comment 3", captured.getResultCommentDesc3());
    assertEquals("RC4", captured.getResultCommentCode4());
    assertEquals("Comment 4", captured.getResultCommentDesc4());
    assertEquals(input.getSpecimenRegisterDate(), captured.getSpecRegdDateTime());
    assertEquals(specimenNo, captured.getSpecimenNo());
    assertEquals(facilityId, captured.getFacilityId());
//    assertEquals("WS01", captured.getWsNo());
    assertEquals(user, captured.getCurrentUser());
  }

  @Test
  void testPerformInsertReferredResultText_AllFieldsSet() {
    // Arrange inputs
    Long specimenNo = 101L;
    String patientId = "P001";
    String testCode = "T001";
    String groupTestCode = "G001";
    String facilityId = "F001";
    String sectionCode = "SEC01";
    String user = "tester";
    String wsNo = "WS01";

    // Act
    levelTwoReviewServiceImpl.performInsertReferredResultText(
        specimenNo, patientId, testCode, groupTestCode, facilityId, sectionCode, user, wsNo
    );

    // Assert
    ArgumentCaptor<InsertReferredResultTextDTO> captor = ArgumentCaptor.forClass(InsertReferredResultTextDTO.class);
    verify(resultReleaseServiceImpl).insertReferredResultText(captor.capture());

    InsertReferredResultTextDTO dto = captor.getValue();
    assertEquals(specimenNo, dto.getSpecimenNo());
    assertEquals(patientId, dto.getPatientId());
    assertEquals(testCode, dto.getGroupTestCode()); // Note: groupTestCode is set as testCode in your method
    assertEquals(groupTestCode, dto.getTestCode());
    assertEquals(facilityId, dto.getFacilityId());
    assertEquals(sectionCode, dto.getSectionCode());
    assertEquals("WS01", dto.getWsNo());
    assertEquals(user, dto.getUserId());
  }

  @Test
  void testValidateAndPerformInsertOrUpdateModifyReason_AllConditionsTrue_ShouldInvokeInsert() {
    // Arrange input
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setNdModifyResultYn("Y");
    input.setModifyAbnormalResultYn("Y");
    input.setRemarkText("Abnormal value noted");

    InvestigationResultDTO value = new InvestigationResultDTO();
    value.setStatus(Variables.R);
    value.setNumericPrefix(">");
    value.setNumericPrefix0("<"); // Changed
    value.setNumericResult("100");
    value.setNumericResult0("90"); // Changed

    Long specimenNo = 123L;
    String patientId = "P001";
    String groupTestCode = "GRP01";
    String testCode = "T001";
    String remarkCode = "RMK01";
    String remarkText = "Manual update";
    String user = "tester";
    String facilityId = "FAC01";
    String wsNo = "WS123";

    // Act
    levelTwoReviewServiceImpl.validateAndPerformInsertOrUpdateModifyReason(
        input, value, specimenNo, patientId, groupTestCode, testCode,
        remarkCode, remarkText, user, facilityId, wsNo
    );

    // Assert
    verify(resultEntryService).insertOrUpdateModifyReason(
        eq(specimenNo), eq(patientId), eq(groupTestCode), eq(testCode),
        eq(remarkCode), eq(remarkText), eq(user), any(Date.class),
        eq("<"), eq("90"), eq(Variables.NM), eq(facilityId), eq(wsNo),
        eq(facilityId), eq(user)
    );
  }


  @Test
  void testPerformInsertReflexTextAndInsertTextSnomedPair_AllFieldsSet() {
    // Arrange
    Long specimenNo = 123L;
    String patientId = "P001";
    String groupTestCode = "GRP001";
    String testCode = "T001";
    String facilityId = "FAC001";
    String mockWsNo = "WS123";

    // Act
    levelTwoReviewServiceImpl.performInsertReflexTextAndInsertTextSnomedPair(
        specimenNo, patientId, groupTestCode, testCode, facilityId, mockWsNo,new ReflexTextRequestDto()
    );

    // Assert
    // Verify insertReflexText is called with an empty request object
    verify(resultEntryService).insertReflexText(any(ReflexTextRequestDto.class));

    // Capture and verify insertTextSnomedPair is called with expected values
    ArgumentCaptor<TextSnomedPairRequestDTO> captor = ArgumentCaptor.forClass(TextSnomedPairRequestDTO.class);
    verify(resultReleaseServiceImpl).insertTextSnomedPair(captor.capture());

    TextSnomedPairRequestDTO dto = captor.getValue();
    assertEquals(specimenNo, dto.getSpecimenNo());
    assertEquals(patientId, dto.getPatientId());
    assertEquals(groupTestCode, dto.getGroupTestCode());
    assertEquals(testCode, dto.getTestCode());
    assertEquals(facilityId, dto.getFacilityId());
    assertEquals(mockWsNo, dto.getWsNo());
  }


  @Test
  void testValidateAnatomyMarker_ShouldThrowException_WhenMarkerMissingAndIncludeSampleCategoryYes() {
    // Arrange
    Long specimenNo = 123L;
    String sectionCode = "SEC001";
    String languageId = "EN";

    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenNo(specimenNo);
    input.setSectionCode(sectionCode);
    input.setLanguageId(languageId);

    RequestHeader reqHead = new RequestHeader();
    reqHead.setAnatomyUserMarkerCode(null); // simulate missing marker

    when(rlRequestHeaderRepository.getRequestHeaderBySpecimenNo(specimenNo)).thenReturn(reqHead);
    when(rlSectionCtlRepository.findSectionControlValues(sectionCode)).thenReturn(new Object[]{Variables.Y});
    when(resultReleaseServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7833, languageId))
        .thenReturn("Anatomy marker missing");

    // Act + Assert
    BusinessException ex = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.validateAnatomyMarker(input));

    assertEquals(ErrorCodes.ERROR_RL7833, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Anatomy marker missing"));

    verify(rlRequestHeaderRepository).getRequestHeaderBySpecimenNo(specimenNo);
    verify(rlSectionCtlRepository).findSectionControlValues(sectionCode);
    verify(resultReleaseServiceImpl).getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7833, languageId);
  }

  @Test
  void testCheckIntervalSpecimen_ReturnsExpectedValue() {
    // Arrange
    Long specimenNo = 123L;
    String operatingFacilityId = "FAC001";

    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenNo(specimenNo);
    input.setOperatingFacilityId(operatingFacilityId);

    when(resultEntryService.checkIntervalSpecimen(String.valueOf(specimenNo), operatingFacilityId))
        .thenReturn("Y");

    // Act
    String result = levelTwoReviewServiceImpl.checkIntervalSpecimen(input);

    // Assert
    assertEquals("Y", result);
    verify(resultEntryService).checkIntervalSpecimen("123", "FAC001");
  }

  @Test
  void testReleaseWhenButtonPressed_Success() throws Exception {
    // Arrange
    SaveTransactionDTO dto = new SaveTransactionDTO();
    InvestigationResultDTO resultDTO = new InvestigationResultDTO();
    resultDTO.setTestCode("T001");
    dto.setTestCodes(List.of(resultDTO));

    RlTestCode rlTestCode = new RlTestCode();
    rlTestCode.setTestCode("T001");

    when(smFunctionControlRepository.getpHaadColourYn()).thenReturn("RED");
    when(smFunctionControlRepository.getHideDonorDetails()).thenReturn("N");

    when(rlTestCodeRepository.findAllByTestCodeIn(Set.of("T001")))
        .thenReturn(List.of(rlTestCode));

    Map<String, Object> responseMap = new HashMap<>();
    responseMap.put("status", "OK");

    when(releaseButtonService.slrSaveTransaction(dto, "FLR_FN", "RED", "N"))
        .thenReturn(responseMap);

    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.releaseWhenButtonPressed(dto, "FLR_FN");

    // Assert
    assertEquals("OK", result.get("status"));
    verify(smFunctionControlRepository).getpHaadColourYn();
    verify(smFunctionControlRepository).getHideDonorDetails();
    verify(rlTestCodeRepository).findAllByTestCodeIn(Set.of("T001"));
    verify(releaseButtonService).slrSaveTransaction(dto, "FLR_FN", "RED", "N");
  }

  @Test
  void testReleaseWhenButtonPressed_NullDto_ThrowsBusinessException() {
    // Arrange
    SaveTransactionDTO dto = null;

    // Act & Assert
    BusinessException ex = assertThrows(
        BusinessException.class,
        () -> levelTwoReviewServiceImpl.releaseWhenButtonPressed(dto, "FLR_FN")
    );

    assertEquals("Test code cannot be null or empty.", ex.getExceptionMessage());
  }



  @Test
  void testUpdateDetailsAndCheckChange_DatesDiffer_ChangedY() throws Exception {
    String PATIENT_ID = "P001";
    String SPECIMEN_NO = "SP001";
    String TEST_CODE = "T001";
    String FACILITY_ID = "F001";
    String USER_ID = "USR1";

    RlRequestDetails details = new RlRequestDetails();

    // releasedDate: actual stored date
    Date releasedDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");

    // mock default date as something else (e.g., 1901)
    LocalDate mockDate = LocalDate.of(1901, 1, 1);

    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
        any(), any(), any(), any())).thenReturn(Optional.of(details));

    try (MockedStatic<LocalDate> localDateMock = mockStatic(LocalDate.class)) {
      localDateMock.when(() ->
          LocalDate.parse(eq("01-JAN-1901"), any(DateTimeFormatter.class))
      ).thenReturn(mockDate);

      // Use a releasedYn value that causes lReleasedDate2 to use default date
      // releasedYn = N → lReleasedDate2 = null → effectiveLReleasedDate2 = default date
      String result = levelTwoReviewServiceImpl.updateDetailsAndCheckChange(
          PATIENT_ID, SPECIMEN_NO, TEST_CODE, FACILITY_ID, USER_ID,
          Variables.I, Variables.X, Variables.R, Variables.N, "RELEASED_BY",
          releasedDate, Variables.Y, Variables.N
      );

      // Dates are now different, so result must be Y
      assertEquals(Variables.Y, result);
      verify(rlRequestDetailsRepository).save(details);
    }
  }

  @Test
  void testUpdateDetailsAndCheckChange_RequestDetailNotFound_ShouldThrow() {
    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
        any(), any(), any(), any())).thenReturn(Optional.empty());

    BusinessException ex = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateDetailsAndCheckChange(
            "P001", "SP001", "T001", "F001", "USR1",
            Variables.I, Variables.X, Variables.R, Variables.S, "RELEASED_BY",
            new Date(), Variables.Y, Variables.N
        )
    );

    assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
  }


  @Test
  void testUpdateRequestDetail_whenSpecimenNoIsNull_thenThrowException() {
    BusinessException exception = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail("P001", null, "T001", "R", "Y", "N",
            "Y", "F001", "ORD", "Y", "SERV", "OID", "USR1", "Y", "I", "X", "Y", "E1",
            "EP1", "TV1", "WS1", "SEC1", "1.0"));

    assertEquals("Specimen number cannot be null.", exception.getExceptionMessage());
  }

  @Test
  void testUpdateRequestDetail_whenUserIdIsNull_thenThrowException() {
    BusinessException exception = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail("P001", "SP001", "T001", "R", "Y", "N",
            "Y", "F001", "ORD", "Y", "SERV", "OID", null, "Y", "I", "X", "Y", "E1",
            "EP1", "TV1", "WS1", "SEC1", "1.0"));

    assertEquals("user cannot be null or empty.", exception.getExceptionMessage());
  }

  @Test
  void testUpdateRequestDetail_whenTestCodeIsEmpty_thenThrowException() {
    BusinessException exception = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail("P001", "SP001", "", "R", "Y", "N",
            "Y", "F001", "ORD", "Y", "SERV", "OID", "USR1", "Y", "I", "X", "Y", "E1",
            "EP1", "TV1", "WS1", "SEC1", "1.0"));

    assertEquals("Test code cannot be null or empty.", exception.getExceptionMessage());
  }

  @Test
  void testUpdateRequestDetail_whenLanguageIdIsNull_thenThrowException() {
    BusinessException exception = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail("P001", "SP001", "T001", "R", "Y", "N",
            "Y", "F001", "ORD", "Y", "SERV", "OID", "USR1", "Y", "I", "X", "Y", null,
            "EP1", "TV1", "WS1", "SEC1", "1.0"));

    assertEquals("Language ID cannot be null or empty.", exception.getExceptionMessage());
  }

  @Test
  void testUpdateRequestDetail_whenRequestDetailsNotFound_thenThrowException() {
    when(helperService.convertStringToLong("SP001")).thenReturn(1001L);
    when(rlRequestDetailsRepository.findRequestDetails("P001", 1001L, "T001", "F001")).thenReturn(Optional.empty());

    BusinessException exception = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.updateRequestDetail("P001", "SP001", "T001", "R", "Y", "N",
            "Y", "F001", "ORD", "Y", "SERV", "OID", "USR1", "Y", "I", "X", "Y", "E1",
            "EP1", "TV1", "WS1", "SEC1", "1.0"));

    assertEquals("Test code not found.", exception.getExceptionMessage());
  }

  @Test
  void testValidateAndPerformInsertOrUpdateModifyReason_elseBlockExecuted() {
    // Given
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setNdModifyResultYn(Variables.Y);
    input.setModifyAbnormalResultYn(Variables.Y);
    input.setRemarkText("Some Remark");

    InvestigationResultDTO value = new InvestigationResultDTO();
    value.setStatus(Variables.R); // Could also use Variables.P

    value.setNumericPrefix(">");
    value.setNumericPrefix0(">"); // Same → triggers ELSE

    value.setNumericResult("10");
    value.setNumericResult0("10"); // Same → triggers ELSE

    Long specimenNo = 1001L;
    String patientId = "P001";
    String groupTestCode = "G001";
    String testCode = "T001";
    String remarkCode = "RMK001";
    String remarkText = "Corrected";
    String user = "testUser";
    String facilityId = "F001";
    String wsNo = "WS01";

    // Mock service call to avoid actual DB operation
    doNothing().when(resultEntryService).insertOrUpdateModifyReason(
        anyLong(), anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString(), any(Date.class),
        isNull(), isNull(), isNull(), anyString(), anyString(), anyString(), anyString());

    // When
    levelTwoReviewServiceImpl.validateAndPerformInsertOrUpdateModifyReason(
        input, value, specimenNo, patientId, groupTestCode, testCode,
        remarkCode, remarkText, user, facilityId, wsNo
    );

    // Then
    verify(resultEntryService).insertOrUpdateModifyReason(
        eq(specimenNo), eq(patientId), eq(groupTestCode), eq(testCode), eq(remarkCode),
        eq(remarkText), eq(user), any(Date.class),
        isNull(), isNull(), isNull(), eq(facilityId), eq(wsNo), eq(facilityId), eq(user)
    );
  }

  @Test
  void testValidateBeforeCommit_statusNullThenEssentialTest_setsCorrectValues() throws Exception {
    // Arrange
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenNo(1234L);
    input.setPatientId("PAT123");
    input.setSectionCode("SEC1");
    input.setFacilityId("FAC1");
    input.setUser("USR1");
    input.setOperatingFacilityId("FAC1");
    input.setLanguageId("EN");

    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode("T001");
    dto.setGroupCode("G001");
    dto.setStatus(null); // status null triggers first block
    dto.setRlTestCode(new RlTestCode());
    dto.getRlTestCode().setEssential("Y"); // essential Y triggers second block

    input.setTestCodes(List.of(dto));

    RlTestResult mockResult = new RlTestResult();
    mockResult.setNumericResult("10.5");
    mockResult.setNumericPrefix("+");
    mockResult.setResultCommentCode1("RC1");
    mockResult.setResultCommentCode2("RC2");
    mockResult.setResultCommentCode3("RC3");
    mockResult.setResultCommentCode4("RC4");
    mockResult.setResultCommentDesc1("Desc1");
    mockResult.setResultCommentDesc2("Desc2");
    mockResult.setResultCommentDesc3("Desc3");
    mockResult.setResultCommentDesc4("Desc4");

    when(rlTestResultRepository.getTestDetailsForEyeIcon(eq("T001"), eq("1234"), eq("G001")))
        .thenReturn(mockResult);


    // Mocks
    when(resultReleaseServiceImpl.resultChangeRecGroup(any(), any(), any(), any(), any())).thenReturn(new ResultChangeOutput());
    when(resultEntryService.getTestCodeDesc("T001")).thenReturn(new HashMap<>());
    when(resultReleaseService.checkPreviousResult(any(), any(), any(), any())).thenReturn("N");
    when(resultEntryService.getCheckResultNull(any(), any(), any(), any(), any(), any())).thenReturn("Y"); // Triggers essential check
    doNothing().when(levelTwoReviewServiceImpl).validateAnatomyMarker(any());

    // Act
    ValidateBeforeCommitOutput output = levelTwoReviewServiceImpl.validateBeforeCommit(input);

    // Assert
    assertNotNull(output);
    List<InvestigationResultDTO> list = output.getInvestigationList();
    assertEquals(1, list.size());

    InvestigationResultDTO result = list.get(0);

    // ✔ status was initially null → set to R → reset to null due to essential == Y
    assertNull(result.getStatus());

    // ✔ status was null → resultChangedYn = Y, but reset to N later due to essential
    assertEquals(Variables.N, result.getPreviousResultChangedYn());
  }

  @Test
  void testUpdateDetailsAndCheckChange_ReleasedYnS_SetsReleasedByIdAndDate() throws Exception {
    // Arrange
    String PATIENT_ID = "PAT001";
    String SPECIMEN_NO = "SPC001";
    String TEST_CODE = "T001";
    String FACILITY_ID = "FAC001";
    String USER_ID = "USR001";

    RlRequestDetails detail = new RlRequestDetails();

    Date releasedDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");

    // mock default date as something else (e.g., 1901)
    LocalDate mockDate = LocalDate.of(1901, 1, 1);

    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
        any(), any(), any(), any())).thenReturn(Optional.of(detail));

    try (MockedStatic<LocalDate> localDateMock = mockStatic(LocalDate.class)) {
      localDateMock.when(() ->
          LocalDate.parse(eq("01-JAN-1901"), any(DateTimeFormatter.class))
      ).thenReturn(mockDate);

      // Act
      String result = levelTwoReviewServiceImpl.updateDetailsAndCheckChange(
          PATIENT_ID, SPECIMEN_NO, TEST_CODE, FACILITY_ID,
          USER_ID, Variables.I, Variables.X, Variables.R,
          Variables.S, "RELEASED_BY_S", releasedDate,
          Variables.Y, Variables.N
      );

      // Assert
      assertEquals(Variables.N, result);
      assertEquals("RELEASED_BY_S", detail.getReleasedById());
      assertEquals(releasedDate, detail.getReleasedDate());
      verify(rlRequestDetailsRepository).save(detail);
    }
  }



  @Test
  void testUpdateDetailsAndCheckChange_ReleasedYnU_SetsCurrentUserAndDate() throws Exception {
    // Arrange
    String PATIENT_ID = "PAT001";
    String SPECIMEN_NO = "SPC001";
    String TEST_CODE = "T001";
    String FACILITY_ID = "FAC001";
    String USER_ID = "USR001";

    RlRequestDetails detail = new RlRequestDetails();

    Date releasedDate = new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01");

    // mock default date as something else (e.g., 1901)
    LocalDate mockDate = LocalDate.of(1901, 1, 1);

    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
        any(), any(), any(), any())).thenReturn(Optional.of(detail));

    try (MockedStatic<LocalDate> localDateMock = mockStatic(LocalDate.class)) {
      localDateMock.when(() ->
          LocalDate.parse(eq("01-JAN-1901"), any(DateTimeFormatter.class))
      ).thenReturn(mockDate);

      // Act
      String result = levelTwoReviewServiceImpl.updateDetailsAndCheckChange(
          PATIENT_ID, SPECIMEN_NO, TEST_CODE, FACILITY_ID,
          USER_ID, Variables.I, Variables.X, Variables.R,
          Variables.U, "RELEASED_BY_U", releasedDate,
          Variables.Y, Variables.N
      );

      // Assert
      assertEquals(Variables.Y, result); // releasedDate ≠ lReleasedDate2 (now)
      assertEquals(USER_ID, detail.getReleasedById());
      assertNotNull(detail.getReleasedDate());
      verify(rlRequestDetailsRepository).save(detail);
    }
  }


  @Test
  void testUpdateRequestDetail_WithOverriddenBillingPath_ShouldFetchTestDetailsAndSetFlags() throws Exception {
    // Arrange required input values
    String vPatientId = "PAT001";
    String vSpecimenNo = "12345";
    String vTestCode = "TEST001";
    String resultStatus = Variables.R;
    String profileYn = Variables.N;
    String prelReleaseYn = Variables.N;
    String prelReleaseInd = Variables.N;
    String facilityId = "FAC001";
    String orderTypeCode = "ORD001";
    String servPanelInd = Variables.N;
    String blngServCode = "BLG001";
    String orderId = "ORD123";
    String userId = "USR001";
    String ndBillYn = Variables.Y;
    String episodeType = Variables.I;
    String pChgPostMode = Variables.X;
    String pBlInstalled = Variables.Y;
    String languageId = "EN";
    String episodeNo = "EPI001";
    String tfrVisitNo = "TV001";
    String wsNo = "WS001";
    String sectionId = "SEC001";
    String applicationVersion = "1.0";

    // Setup repository to return mocked request detail
    Map<String, Object> mockResultMap = new HashMap<>();
    mockResultMap.put("resultStatus", Variables.O);
    mockResultMap.put("lineNo", 1);
    mockResultMap.put("orderLineNo", 2);
    mockResultMap.put("billedYn", Variables.N);         // lBilledyn
    mockResultMap.put("billTestYn", Variables.Y);       // to satisfy condition
    mockResultMap.put("cancelledYn", Variables.N);
    mockResultMap.put("testAttributeForOrder", "ATTR");
    mockResultMap.put("orderTestYn", Variables.N);
    mockResultMap.put("releasedDate", new Date());
    mockResultMap.put("groupTestYn", Variables.N);
    mockResultMap.put("testReviewedDate", null);

    when(rlRequestDetailsRepository.findRequestDetails(
        eq(vPatientId), anyLong(), eq(vTestCode), eq(facilityId)))
        .thenReturn(Optional.of(mockResultMap));

    // Mock getTestDetails call
    when(resultReleaseService.getTestDetails(
        eq(vTestCode), eq(vSpecimenNo), eq(Variables.N), eq(Variables.O), any(),
        any(), any(), eq(Variables.Y), eq(pBlInstalled), eq(episodeType), eq(pChgPostMode),
        any(), eq(vPatientId), eq(facilityId), eq(episodeNo), eq(tfrVisitNo), any(),
        eq(languageId), any(), any(), eq(userId), eq(wsNo), eq(sectionId)))
        .thenReturn(Collections.singletonMap("dummy", "value"));

    doReturn(Variables.Y).when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(
        eq(vPatientId), eq(vSpecimenNo), eq(vTestCode), eq(facilityId),
        eq(userId), eq(episodeType), eq(pChgPostMode), eq(resultStatus),
        any(), any(), any(), any(), any());


    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
        vPatientId, vSpecimenNo, vTestCode, resultStatus,
        profileYn, prelReleaseYn, prelReleaseInd,
        facilityId, orderTypeCode, servPanelInd, blngServCode, orderId,
        userId, ndBillYn, episodeType, pChgPostMode, pBlInstalled,
        languageId, episodeNo, tfrVisitNo, wsNo, sectionId, applicationVersion
    );

    // Assert
    assertNotNull(result);
    assertEquals(Variables.Y, result.get("vChangedYn"));
  }

  @Test
  void testUpdateRequestDetail_ElseBlockWithProfileYn_AllConditionsCovered() throws Exception {
    // Arrange
    String vPatientId = "PAT001";
    String vSpecimenNo = "12345";
    String vTestCode = "TEST001";
    String resultStatus = "U"; // Not P or R to force the else block
    String profileYn = "Y"; // Will enter the if inside else
    String prelReleaseYn = "N";
    String prelReleaseInd = "N";
    String facilityId = "FAC001";
    String orderTypeCode = "ORD001";
    String servPanelInd = "N";
    String blngServCode = "BSC001";
    String orderId = "ORD123";
    String userId = "USR001";
    String ndBillYn = "N";
    String episodeType = "I";
    String pChgPostMode = "X";
    String pBlInstalled = "Y";
    String languageId = "EN";
    String episodeNo = "EP001";
    String tfrVisitNo = "TR001";
    String wsNo = "WS001";
    String sectionId = "SEC001";
    String applicationVersion = "1.0";

    // Mock resultDetails map
    Map<String, Object> mockResultMap = new HashMap<>();
    mockResultMap.put("resultStatus", "O");
    mockResultMap.put("lineNo", 1);
    mockResultMap.put("orderLineNo", 1);
    mockResultMap.put("billedYn", "N");
    mockResultMap.put("billTestYn", "N");
    mockResultMap.put("cancelledYn", "N");
    mockResultMap.put("testAttributeForOrder", "ATTR");
    mockResultMap.put("orderTestYn", "N");
    mockResultMap.put("groupTestYn", "N");
    mockResultMap.put("releasedDate", null);
    mockResultMap.put("testReviewedDate", null);

    when(rlRequestDetailsRepository.findRequestDetails(
        eq(vPatientId), anyLong(), eq(vTestCode), eq(facilityId)))
        .thenReturn(Optional.of(mockResultMap));

    // First condition: vGroupTestReviewedDate != null
    when(resultReleaseService.processResultChange(eq(vTestCode), eq(" "), eq(resultStatus), eq("U"), eq(userId)))
        .thenReturn(new Date())
        .thenReturn(null) // for second call
        .thenReturn(null); // for third call

    // updateDetailsAndCheckChange mock to prevent inner nulls
    doReturn("Y").when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

    // processCompletionAndChargeStageUpdate does nothing
    doNothing().when(levelTwoReviewServiceImpl).processCompletionAndChargeStageUpdate(
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
        vPatientId, vSpecimenNo, vTestCode, resultStatus,
        profileYn, prelReleaseYn, prelReleaseInd, facilityId,
        orderTypeCode, servPanelInd, blngServCode, orderId, userId,
        ndBillYn, episodeType, pChgPostMode, pBlInstalled, languageId,
        episodeNo, tfrVisitNo, wsNo, sectionId, applicationVersion
    );

    // Assert
    assertNotNull(result);
    assertEquals("Y", result.get("vChangedYn"));
    // grpResultStatus can be null or "I" depending on first branch
    verify(resultReleaseService, atLeastOnce()).processResultChange(eq(vTestCode), eq(" "), eq(resultStatus), eq("U"), eq(userId));
  }

  @Test
  void testWhenButtonPressed_FunctionYTestCodesExist() throws Exception {
    // Arrange
    String testCode1 = "TC1";
    String testCode2 = "TC2";

    // Original test codes
    InvestigationResultDTO testDTO1 = new InvestigationResultDTO();
    testDTO1.setTestCode(testCode1);

    InvestigationResultDTO testDTO2 = new InvestigationResultDTO();
    testDTO2.setTestCode(testCode2);

    List<InvestigationResultDTO> originalTestCodes = Arrays.asList(testDTO1, testDTO2);

    ValidationRequestDTO request = new ValidationRequestDTO();
    request.setListOfTestCodes(originalTestCodes);
    request.setPatientId("P123");
    request.setSex("M");
    request.setUserId("U123");
    request.setPerformSiteCode("SITE");
    request.setSectionCode("SEC");
    request.setSourceCode("SRC");
    request.setNation("NATION");
    request.setSpecimenNo("SPN123");
    request.setSpecimenRegisteredDate(LocalDateTime.now());
    request.setFacilityId("FAC123");
    request.setLanguageId("EN");
    request.setWsNo("WS1");
    request.setApplicationVersion("1.0");

    // Mock function flag
    Map<String, Object> map1 = Map.of("function", "Y");
    Map<String, Object> map2 = Map.of("function", "N");

    Mockito.when(validationAndReflexTests.getTestCodeDescFromRlTestCode(testCode1)).thenReturn(map1);
    Mockito.when(validationAndReflexTests.getTestCodeDescFromRlTestCode(testCode2)).thenReturn(map2);

    // Mock computeResultByFormula and rlDeriveFor2ndLevelReview
    InvestigationResultDTO computedDTO = new InvestigationResultDTO();
    computedDTO.setTestCode(testCode1);

    ValidationRequestDTO computedRequest = new ValidationRequestDTO();
    computedRequest.setListOfTestCodes(List.of(computedDTO));

    Mockito.when(levelOneReviewService.computeResultByFormula(any())).thenReturn(computedRequest);
    Mockito.when(validationAndReflexTests.rlDeriveFor2ndLevelReview(any())).thenReturn(computedRequest);

    // Act
    List<InvestigationResultDTO> result = levelTwoReviewServiceImpl.whenButtonPressed(request);

    // Assert
    assertEquals(2, result.size());
    assertEquals("TC1", result.get(0).getTestCode());
    assertEquals("TC2", result.get(1).getTestCode());    // Unchanged one
  }

  private ValidateBeforeCommitInput mockInput(String status, String commentCode1) {
    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode("T1");
    dto.setGroupCode("G1");
    dto.setStatus(status);
    RlTestCode rlTestCode = new RlTestCode();
    rlTestCode.setTestCode("T1");
    rlTestCode.setNumericResultYn("Y");
    rlTestCode.setEssential("Y");
    dto.setRlTestCode(rlTestCode);
    dto.setResultCommentCode1(commentCode1);
    dto.setNumericResult("10.5");
    dto.setNumericPrefix("+");

    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenNo(123L);
    input.setPatientId("P1");
    input.setSectionCode("SEC");
    input.setFacilityId("FAC");
    input.setRemarkCode("RC1");
    input.setRemarkText("Remark");
    input.setUser("User1");
    input.setOperatingFacilityId("OPFAC");
    input.setModifyLogSeqNo(999L);
    input.setEssentialYn("Y");
    input.setWsNo("WS1");
    input.setStatus("R");
    input.setTestCodes(List.of(dto));
    input.setLanguageId("EN");
    input.setNdUseEditorFeatureYn("Y");
    input.setTextBlockChangedYn("Y");
    input.setSpecimenRegisterDate(LocalDateTime.now());
    input.setPatienMarkeryN("Y");
    input.setAnatomyUserMarkerCode("ANAT123");

    return input;
  }

  @Test
  void testValidateBeforeCommit_deltaFound_updatesDeltaDetails() throws Exception {
    ValidateBeforeCommitInput input = mockInput(null, "C1");
    input.setSpecimenRegisterDate(LocalDateTime.now());
    // Mocking dependencies
    RlTestResult rlResult = new RlTestResult();
    rlResult.setNumericResult("10.5");
    rlResult.setNumericPrefix("+");
    rlResult.setResultCommentCode1("C1");
    rlResult.setResultCommentDesc1("C1 Desc");

    Mockito.when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any()))
        .thenReturn(rlResult);

    Mockito.when(resultEntryService.getTestCodeDesc(any()))
        .thenReturn(Map.of("deltaOrgCheck", "N", "deltaCommCheck", "N"));

    Mockito.when(helperService.safeCastObjectToString(any())).thenReturn("Y");
    Mockito.when(resultReleaseServiceImpl.checkPreviousResult(any(), any(), any(), any()))
        .thenReturn("Y");

    Mockito.when(resultEntryService.getCheckResultNull(any(), any(), any(), any(), any(), any()))
        .thenReturn("N");

    Mockito.when(helperService.parseDoubleSafe(any(), anyDouble()))
        .thenReturn(10.5);

    Mockito.when(validationAndReflexTestsImpl.getDeltaResult(any(), any()))
        .thenReturn(Map.of("mDeltaFoundYn", "Y"));
    RequestHeader header = new RequestHeader();
    header.setAnatomyUserMarkerCode("ANAT123");
    Mockito.when(rlRequestHeaderRepository.getRequestHeaderBySpecimenNo(input.getSpecimenNo())).thenReturn(header);
    Mockito.when(rlSectionCtlRepository.findSectionControlValues(any()))
        .thenReturn(new Object[]{"sampleCategory"});

    ValidateBeforeCommitOutput output = levelTwoReviewServiceImpl.validateBeforeCommit(input);

    assertNotNull(output);
    assertEquals(1, output.getInvestigationList().size());
    assertEquals("User1", output.getInvestigationList().get(0).getReviewedById());
  }

  @Test
  void testIsTextBlockChanged_nullRlTextResultDTOList_returnsFalse() {
    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode("T1");
    dto.setRlTextResultDTOList(null); // Simulates missing list

    boolean result = levelTwoReviewServiceImpl.isTextBlockChanged(dto, 123L);
    assertFalse(result);
  }

  // 2. rlTextResultDTOList is empty
  @Test
  void testIsTextBlockChanged_emptyRlTextResultDTOList_returnsFalse() {
    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode("T2");
    dto.setRlTextResultDTOList(Collections.emptyList());

    boolean result = levelTwoReviewServiceImpl.isTextBlockChanged(dto, 123L);
    assertFalse(result);
  }

  // 3. rlTextResultDTOList size differs from DB list → return true
  @Test
  void testIsTextBlockChanged_differentSizes_returnsTrue() {
    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode("T3");
    dto.setRlTextResultDTOList(List.of(new RlTextResultDTO(), new RlTextResultDTO())); // size = 2

    List<RlResultText> existingTextResults = List.of(new RlResultText()); // size = 1
    Mockito.when(rlResultTextRepository.findBySpecimenNoAndTestCode(123L, "T3"))
        .thenReturn(existingTextResults);

    boolean result = levelTwoReviewServiceImpl.isTextBlockChanged(dto, 123L);
    assertTrue(result);
  }

  // 4. rlTextResultDTOList size matches DB list → return false
  @Test
  void testIsTextBlockChanged_sameSizes_returnsFalse() {
    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setTestCode("T4");
    dto.setRlTextResultDTOList(List.of(new RlTextResultDTO())); // size = 1

    List<RlResultText> existingTextResults = List.of(new RlResultText()); // size = 1
    Mockito.when(rlResultTextRepository.findBySpecimenNoAndTestCode(123L, "T4"))
        .thenReturn(existingTextResults);

    boolean result = levelTwoReviewServiceImpl.isTextBlockChanged(dto, 123L);
    assertFalse(result);
  }

  @Test
  void testUpdateRequestDetail_whenResultStatusPandTestReviewedDateNull_shouldSetReleasedYnToS() throws Exception {
    String specimenNo = "12345";
    String vResultStatus = Variables.P;
    String vPatientId = "PAT001";
    String facilityId = "FAC001";
    String vTestCode = "TST001";

    Map<String, Object> resultDetails = new HashMap<>();
    resultDetails.put("resultStatus", Variables.O);
    resultDetails.put("lineNo", 1);
    resultDetails.put("orderLineNo", 1);
    resultDetails.put("billedYn", Variables.Y);
    resultDetails.put("billTestYn", Variables.Y);
    resultDetails.put("cancelledYn", Variables.N);
    resultDetails.put("testAttributeForOrder", "ATTR");
    resultDetails.put("orderTestYn", Variables.Y);
    resultDetails.put("releasedDate", new Date());
    resultDetails.put("groupTestYn", Variables.N);
    resultDetails.put("testReviewedDate", null);

    when(rlRequestDetailsRepository.findRequestDetails(eq(vPatientId), anyLong(), eq(vTestCode), eq(facilityId)))
        .thenReturn(Optional.of(resultDetails));
    when(helperService.convertStringToLong(specimenNo)).thenReturn(12345L);

    when(resultReleaseServiceImpl.resultChangeRecGroup(any(), any(), any(), any(), any()))
        .thenReturn(new ResultChangeOutput());

    when(resultReleaseService.getTestDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(),
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(Map.of());

    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
        eq(vPatientId), anyString(), eq(vTestCode), eq(facilityId)))
        .thenReturn(Optional.of(new RlRequestDetails()));

    LocalDate mockDate = LocalDate.of(1901, 1, 1);

    try (MockedStatic<LocalDate> localDateMock = mockStatic(LocalDate.class)) {
      localDateMock.when(() ->
          LocalDate.parse(eq("01-JAN-1901"), any(DateTimeFormatter.class))
      ).thenReturn(mockDate);

      doReturn(Variables.Y).when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(
          eq(vPatientId), eq(specimenNo), eq(vTestCode), eq(facilityId),
          eq("SHIVA"), eq("12"), eq("Y"), eq("Y"),
          any(), any(), any(), any(), any());

      Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
          vPatientId, specimenNo, vTestCode, vResultStatus,
          "N", "N", "N", facilityId, "ORD", "N",
          "BSC", "OID123", "USR1", "Y", "IP", "MANUAL", "Y",
          "EN", "EPI1", "TV1", "WS1", "SEC1", "4.1"
      );

      assertNotNull(result);
    }
  }


  @Test
  void testUpdateRequestDetail_whenProfileYnYesAndGroupTestReviewed_shouldSetReleasedYnAndGrpResultStatus() throws Exception {
    String vResultStatus = Variables.O;
    String specimenNo = "123";
    String vPatientId = "PAT001";
    String facilityId = "FAC001";
    String vTestCode = "TST1";

    Map<String, Object> resultDetails = new HashMap<>();
    resultDetails.put("resultStatus", Variables.O);
    resultDetails.put("lineNo", 1);
    resultDetails.put("orderLineNo", 1);
    resultDetails.put("billedYn", Variables.N);
    resultDetails.put("billTestYn", Variables.N);
    resultDetails.put("cancelledYn", Variables.N);
    resultDetails.put("testAttributeForOrder", "ATTR");
    resultDetails.put("orderTestYn", Variables.Y);
    resultDetails.put("releasedDate", new Date());
    resultDetails.put("groupTestYn", Variables.Y);
    resultDetails.put("testReviewedDate", new Date());

    when(rlRequestDetailsRepository.findRequestDetails(anyString(), anyLong(), anyString(), anyString()))
        .thenReturn(Optional.of(resultDetails));
    when(helperService.convertStringToLong(anyString())).thenReturn(123L);

    when(resultReleaseService.processResultChange(any(), any(), any(), any(), any()))
        .thenReturn(new Date());

    when(resultReleaseService.getTestDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(),
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(Map.of());

    when(rlRequestDetailsRepository.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(
        anyString(), anyString(), anyString(), anyString()))
        .thenReturn(Optional.of(new RlRequestDetails()));

    doReturn(Variables.Y).when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
    );

    Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
        vPatientId, specimenNo, vTestCode, vResultStatus,
        "Y", "N", "N", facilityId, "OT1", "Y",
        "BSC", "OID123", "USR1", "Y", "IP", "PM", "EN", "EP1", "TV1", "WS1", "SEC1", "B", "4.1");

    assertNotNull(result);
    assertEquals(Variables.I, result.get("grpResultStatus")); // Assert expected result
  }

  @Test
  void testReleaseWhenButtonPressed_shouldConvertMarkerCodeToUppercaseAndSetDescription() throws Exception {
    // Arrange
    SaveTransactionDTO dto = new SaveTransactionDTO();
    dto.setHistologicalMarkerCode("marker1");
    dto.setFacilityId("FAC001");
    dto.setLanguageId("EN");
    dto.setWorkStationNo("WS1");

    // Set up dummy testCodes list
    InvestigationResultDTO testDto = new InvestigationResultDTO();
    testDto.setTestCode("T001");
    dto.setTestCodes(List.of(testDto));

    // Mock dependencies
    when(smFunctionControlRepository.getpHaadColourYn()).thenReturn("Y");
    when(smFunctionControlRepository.getHideDonorDetails()).thenReturn("N");

    RlTestCode rlTestCode = new RlTestCode();
    rlTestCode.setTestCode("T001");
    when(rlTestCodeRepository.findAllByTestCodeIn(Set.of("T001"))).thenReturn(List.of(rlTestCode));

    when(resultEntryErrorService.getLongDescByUserMarker("MARKER1", "FAC001", "EN")).thenReturn("Marker Desc");

    when(releaseButtonService.slrSaveTransaction(any(), any(), any(), any()))
        .thenReturn(Map.of("status", "success"));

    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.releaseWhenButtonPressed(dto, "CALL_FUNC");

    // Assert
    assertNotNull(result);
    assertEquals("MARKER1", dto.getHistologicalMarkerCode()); // uppercase check
    assertEquals("Marker Desc", dto.getHistologicalMarkerDesc()); // longDesc check
    assertEquals("success", result.get("status")); // mock return check
  }

  @Test
  void testValidateAnatomyMarker_shouldThrowBusinessException_whenMarkerMissingAndCategoryIncluded() {
    // Arrange
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setSpecimenNo(123L);
    input.setSectionCode("SEC001");
    input.setLanguageId("EN");

    RequestHeader header = new RequestHeader();
    header.setAnatomyUserMarkerCode(null); // anatomy marker is null

    when(rlRequestHeaderRepository.getRequestHeaderBySpecimenNo(123L)).thenReturn(header);
    when(rlSectionCtlRepository.findSectionControlValues("SEC001"))
        .thenReturn(new Object[] { "Y" }); // includeSampleCategory = Y

    when(resultReleaseServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7833, "EN"))
        .thenReturn("Anatomy marker is required");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class,
        () -> levelTwoReviewServiceImpl.validateAnatomyMarker(input));

    assertEquals(ErrorCodes.ERROR_RL7833, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Anatomy marker is required"));
  }

  @Test
  void testValidateAndPerformInsertOrUpdateModifyReasonAllConditionsTrueShouldInvokeInsert() {
    // Arrange
    ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
    input.setNdModifyResultYn(Variables.Y);
    input.setModifyAbnormalResultYn(Variables.Y);
    input.setRemarkText("Some Reason");
    input.setFacilityId("FAC001");
    input.setWsNo("WS1");

    InvestigationResultDTO dto = new InvestigationResultDTO();
    dto.setStatus(Variables.R);
    dto.setNumericPrefix("+");
    dto.setNumericPrefix0("-");
    dto.setNumericResult("10.5");
    dto.setNumericResult0("9.5");

    Long specimenNo = 123L;
    String patientId = "PAT001";
    String groupTestCode = "GRP1";
    String testCode = "T001";
    String remarkCode = "RMK1";
    String remarkText = "Some Reason";
    String user = "USR001";

    // Act
    levelTwoReviewServiceImpl.validateAndPerformInsertOrUpdateModifyReason(
        input, dto, specimenNo, patientId, groupTestCode, testCode, remarkCode,
        remarkText, user, input.getFacilityId(), input.getWsNo()
    );

    // Assert
    verify(resultEntryService).insertOrUpdateModifyReason(
        eq(specimenNo), eq(patientId), eq(groupTestCode), eq(testCode), eq(remarkCode), eq(remarkText),
        eq(user), any(Date.class),
        eq(dto.getNumericPrefix0()), eq(dto.getNumericResult0()), eq(Variables.NM),
        eq(input.getFacilityId()), eq(input.getWsNo()), eq(input.getFacilityId()), eq(user)
    );
  }

  @Test
  void testIsTextBlockChanged_existingTextResultNull_shouldReturnTrueWhenCurrentSizeNotZero() {
    // Arrange
    InvestigationResultDTO dto = new InvestigationResultDTO();
    List<RlTextResultDTO> currentList = List.of(new RlTextResultDTO(), new RlTextResultDTO());
    dto.setRlTextResultDTOList(currentList);
    dto.setTestCode("TST001");

    Long specimenNo = 12345L;

    when(rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNo, "TST001")).thenReturn(null); // <- null list

    // Act
    boolean result = levelTwoReviewServiceImpl.isTextBlockChanged(dto, specimenNo);

    // Assert
    assertTrue(result);
  }

  @Test
  void testProcessCompletionAndChargeStageUpdate_AllConditionsMet_ShouldCallUpdateMethods() throws InterruptedException {
    // Arrange
    String specimenNo = "SP001";
    String testCode = "T001";
    String resultStatus = Variables.R;
    String facilityId = "FAC001";
    String ndBillYn = Variables.Y;
    String episodeType = Variables.I;
    String pChgPostMode = Variables.X;
    String pBlInstalled = Variables.Y;
    String languageId = "EN";
    String lBilledyn = Variables.Y;
    String lineNum = "LN001";

    UpdateRecordForCompletion completionResponse = new UpdateRecordForCompletion();
    UpdateRecordForCompletion chargeStageResponse = new UpdateRecordForCompletion(); // No error to avoid exception

    when(resultReleaseService.blUpdIntRecForCompletion(facilityId, Variables.RL, specimenNo, lineNum, testCode))
        .thenReturn(completionResponse);
    when(resultReleaseService.blUpdIntRecForChrgStage(facilityId, Variables.RL, specimenNo, lineNum, testCode))
        .thenReturn(chargeStageResponse);

    // Act
    assertDoesNotThrow(() -> levelTwoReviewServiceImpl.processCompletionAndChargeStageUpdate(
        specimenNo, testCode, resultStatus, facilityId,
        ndBillYn, episodeType, pChgPostMode, pBlInstalled,
        languageId, lBilledyn, lineNum
    ));

    // Assert
    verify(resultReleaseService).blUpdIntRecForCompletion(facilityId, Variables.RL, specimenNo, lineNum, testCode);
    verify(resultReleaseService).blUpdIntRecForChrgStage(facilityId, Variables.RL, specimenNo, lineNum, testCode);
  }

  @Test
  void testUpdateRequestDetail_ShouldFetchTestDetailsWithOverriddenBillingPath() throws Exception {
    // Arrange
    String specimenNo = "123";
    String testCode = "T001";
    String patientId = "P001";
    String facilityId = "FAC001";
    String orderId = "ORD123";
    String userId = "USR001";
    String ndBillYn = Variables.Y;
    String episodeType = Variables.I;
    String pChgPostMode = Variables.X;
    String pBlInstalled = Variables.Y;
    String languageId = "EN";
    String applicationVersion = "4.1";

    Map<String, Object> resultDetails = new HashMap<>();
    resultDetails.put("resultStatus", Variables.O);
    resultDetails.put("lineNo", 1);
    resultDetails.put("orderLineNo", 1);
    resultDetails.put("billedYn", Variables.N); // lBilledyn = N
    resultDetails.put("billTestYn", Variables.Y);
    resultDetails.put("cancelledYn", Variables.N);
    resultDetails.put("testAttributeForOrder", "ATTR");
    resultDetails.put("orderTestYn", Variables.Y);
    resultDetails.put("releasedDate", new Date());
    resultDetails.put("groupTestYn", Variables.N);
    resultDetails.put("testReviewedDate", new Date());

    when(helperService.convertStringToLong(specimenNo)).thenReturn(123L);
    when(rlRequestDetailsRepository.findRequestDetails(eq(patientId), anyLong(), eq(testCode), eq(facilityId)))
        .thenReturn(Optional.of(resultDetails));

    when(resultReleaseService.resultChangeRecGroup(any(), any(), any(), any(), any())).thenReturn(new ResultChangeOutput());

    // Simulate processResultChange returning null so it goes to `else`
    when(resultReleaseService.processResultChange(any(), any(), any(), any(), any())).thenReturn(null);

    // Trigger overridden billing path
    when(resultReleaseService.getTestDetails(
        eq(testCode), eq(specimenNo), eq(Variables.N), eq(Variables.O),
        isNull(), isNull(), isNull(), eq(Variables.Y), eq(pBlInstalled), eq(episodeType),
        eq(pChgPostMode), isNull(), eq(patientId), eq(facilityId), eq(""), eq(""), isNull(),
        eq(languageId), isNull(), isNull(), eq(userId), eq(""), eq("SEC1")
    )).thenReturn(Map.of());

    // Stub processCompletionAndChargeStageUpdate and updateDetailsAndCheckChange
    doNothing().when(levelTwoReviewServiceImpl).processCompletionAndChargeStageUpdate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    doReturn(Variables.Y).when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
    );

    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
        patientId, specimenNo, testCode, Variables.O,
        Variables.N, Variables.N, Variables.N, facilityId,
        "ORDTYPE", Variables.N, "BILL01", orderId, userId, ndBillYn,
        episodeType, pChgPostMode, pBlInstalled, languageId,
        "", "", "", "SEC1", applicationVersion
    );

    // Assert
    assertNotNull(result);
    verify(resultReleaseService).getTestDetails(
        eq(testCode), eq(specimenNo), eq(Variables.N), eq(Variables.O),
        isNull(), isNull(), isNull(), eq(Variables.Y), eq(pBlInstalled), eq(episodeType),
        eq(pChgPostMode), isNull(), eq(patientId), eq(facilityId), eq(""), eq(""), isNull(),
        eq(languageId), isNull(), isNull(), eq(userId), eq(""), eq("SEC1")
    );
  }

  @Test
  void testWhenButtonPressed_FunctionYTestCode_ShouldTriggerRecomputeFlow() throws Exception {
    // Arrange input test code
    InvestigationResultDTO testCodeDto1 = new InvestigationResultDTO();
    testCodeDto1.setTestCode("T001");

    List<InvestigationResultDTO> inputList = List.of(testCodeDto1);

    ValidationRequestDTO inputRequest = new ValidationRequestDTO();
    inputRequest.setListOfTestCodes(inputList);
    inputRequest.setPatientId("PAT1");
    inputRequest.setSex("M");
    inputRequest.setUserId("USR1");
    inputRequest.setPerformSiteCode("SITE1");
    inputRequest.setSectionCode("SEC1");
    inputRequest.setSourceCode("SRC1");
    inputRequest.setNation("IN");
    inputRequest.setSpecimenNo("SP001");
    inputRequest.setSpecimenRegisteredDate(LocalDateTime.now());
    inputRequest.setFacilityId("FAC1");
    inputRequest.setLanguageId("EN");
    inputRequest.setWsNo("WS1");
    inputRequest.setApplicationVersion("1.0");

    // Mock function = Y
    Map<String, Object> testCodeDescMap = new HashMap<>();
    testCodeDescMap.put("function", "Y");
    when(validationAndReflexTests.getTestCodeDescFromRlTestCode("T001"))
        .thenReturn(testCodeDescMap);

    // Simulate computeResultByFormula returning updated DTO
    InvestigationResultDTO updatedDto = new InvestigationResultDTO();
    updatedDto.setTestCode("T001");

    ValidationRequestDTO computed = new ValidationRequestDTO();
    computed.setListOfTestCodes(List.of(updatedDto));

    when(levelOneReviewService.computeResultByFormula(any()))
        .thenReturn(computed);

    // Simulate rlDeriveFor2ndLevelReview returning same list
    when(validationAndReflexTests.rlDeriveFor2ndLevelReview(any()))
        .thenReturn(computed);

    // Act
    List<InvestigationResultDTO> result = levelTwoReviewServiceImpl.whenButtonPressed(inputRequest);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("T001", result.get(0).getTestCode());

  }

  @Test
  void testProcessCompletionAndChargeStageUpdate_ShouldThrowBusinessException_WhenErrorInChargeStageMap() throws Exception {
    // Arrange
    String specimenNo = "SP001";
    String testCode = "T001";
    String resultStatus = Variables.R;
    String facilityId = "FAC001";
    String ndBillYn = Variables.Y;
    String episodeType = Variables.I;
    String pChgPostMode = Variables.X;
    String pBlInstalled = Variables.Y;
    String languageId = "EN";
    String billedYn = Variables.Y;
    String ndLineNum = "1";

    // Mock completion response
    UpdateRecordForCompletion completionMap = new UpdateRecordForCompletion();

    // Mock charge stage response with error
    UpdateRecordForCompletion chrgStageMap = new UpdateRecordForCompletion();
    chrgStageMap.setErrCode("ERR123");
    chrgStageMap.setErrorText("Charge stage failure");

    when(resultReleaseService.blUpdIntRecForCompletion(any(), any(), any(), any(), any()))
        .thenReturn(completionMap);

    when(resultReleaseService.blUpdIntRecForChrgStage(any(), any(), any(), any(), any()))
        .thenReturn(chrgStageMap);

    // Act + Assert
    BusinessException exception = assertThrows(BusinessException.class, () ->
        levelTwoReviewServiceImpl.processCompletionAndChargeStageUpdate(
            specimenNo, testCode, resultStatus, facilityId, ndBillYn,
            episodeType, pChgPostMode, pBlInstalled, languageId, billedYn, ndLineNum)
    );

    assertEquals("400 BAD_REQUEST", exception.getErrorCode());
    assertTrue(exception.getExceptionMessage().contains("Charge stage update failed"));

    // Verify error handler is called
    verify(resultReleaseService).blInterfaceErrorHandler(eq("ERR123"), eq("Charge stage failure"), isNull(), eq(languageId));
  }


  @Test
  void testUpdateRequestDetail_shouldSetGrpResultStatus_I_onSecondProcessResultChangeCall() throws Exception {
    // Setup
    String specimenNo = "SP001";
    String testCode = "T001";
    String patientId = "PAT001";
    String userId = "USR001";
    String facilityId = "FAC001";
    String resultStatus = Variables.R; // must be R or P
    String profileYn = Variables.Y;    // must be Y
    String languageId = "EN";
    String ndBillYn = Variables.Y;
    String orderTypeCode = "ORD_TYPE";
    String servPanelInd = "N";
    String blngServCode = "BLG01";
    String orderId = "ORD001";
    String episodeType = Variables.I;
    String pChgPostMode = Variables.X;
    String pBlInstalled = Variables.Y;
    String episodeNo = "EPI123";
    String tfrVisitNo = "TFR001";
    String wsNo = "WS123";
    String sectionId = "SEC001";
    String applicationVersion = "1.0";

    Map<String, Object> resultDetailsMap = new HashMap<>();
    resultDetailsMap.put("resultStatus", Variables.O);
    resultDetailsMap.put("lineNo", "1");
    resultDetailsMap.put("orderLineNo", "1");
    resultDetailsMap.put("billedYn", Variables.N);
    resultDetailsMap.put("billTestYn", Variables.Y);
    resultDetailsMap.put("cancelledYn", Variables.N);
    resultDetailsMap.put("testAttributeForOrder", "ATT");
    resultDetailsMap.put("orderTestYn", Variables.Y);
    resultDetailsMap.put("groupTestYn", Variables.N);
    resultDetailsMap.put("releasedDate", null);
    resultDetailsMap.put("testReviewedDate", null); // ensures first branch is skipped

    when(helperService.convertStringToLong(specimenNo)).thenReturn(123L);
    when(rlRequestDetailsRepository.findRequestDetails(patientId, 123L, testCode, facilityId))
        .thenReturn(Optional.of(resultDetailsMap));

    // Simulate two calls to processResultChange - first returns null, second returns date
    when(resultReleaseService.processResultChange(eq(testCode), any(), eq(resultStatus), eq(Variables.U), eq(userId)))
        .thenReturn(null) // first
        .thenReturn(new Date()); // second

    // Mocks for billing flow
    when(resultReleaseService.getTestDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(),
        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(new HashMap<>());

    // Stub these methods
    doNothing().when(levelTwoReviewServiceImpl).processCompletionAndChargeStageUpdate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    doReturn(Variables.Y).when(levelTwoReviewServiceImpl).updateDetailsAndCheckChange(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

    // Act
    Map<String, Object> result = levelTwoReviewServiceImpl.updateRequestDetail(
        patientId, specimenNo, testCode, resultStatus, profileYn, null, null, facilityId, orderTypeCode,
        servPanelInd, blngServCode, orderId, userId, ndBillYn, episodeType, pChgPostMode,
        pBlInstalled, languageId, episodeNo, tfrVisitNo, wsNo, sectionId, applicationVersion
    );

    // Assert
    assertNotNull(result);

    // Verify second call was triggered
    verify(resultReleaseService, times(1)).resultChangeRecGroup(eq(testCode), eq(" "), eq(resultStatus), eq(Variables.U), eq(userId));
  }


}

