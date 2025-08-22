package com.result.service.impl;

import com.emlis.common.repository.OrderHistoryRepository;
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
import com.result.enums.StatusType;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;
import jakarta.persistence.NoResultException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.result.service.impl.ResultEntryServiceImpl.DEFAULT_DATE_FORMAT;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResultReleaseUnusedMethod {

  public static final String RELEASED = "R";
  public static final String PENDING = "P";
  public static final String ABNORMAL = "A";
  public static final String CRITICAL = "C";
  public static final String UNKNOWN = "U";
  public static final String GENERAL = "G";
  public static final String QUEUED = "Q";
  public static final String ORD = "ORD";
  public static final String CMP = "CMP";
  public static final String IHDP = "IHDP";
  private static final String FILE_UPLOAD_DATE_FORMAT = "ddMMMyyyy";
  private static final String REC_GROUP_NAME = "REQ_DETAIL";
  private static final String REC_GROUP_NAME2 = "validate_tests_rg";
  private static final long MAX_FILE_SIZE = 3 * 1024 * 1024;
  private static final List<String> ALLOWED_FILE_TYPES = Arrays.asList("image/jpg","image/jpeg", "image/png", "image/svg+xml");
  @Value("${storage.local.path}") // Get local path from properties
  private String localStoragePath;

  private final Map<String, Map<String, Object>> itemProperties = new HashMap<>();

  @Lazy
  @Autowired
  private ValidationAndReflexTests validationAndReflexTests;

  @Autowired
  @Lazy
  private ResultEntryService resultEntryService;

  private static final String VSTAT = "vStat";
  private final RlTestResultRepository rlTestResultRepository;
  private final UserDepartmentRepository userDepartmentRepository;
  private final RlRequestDetailsRepository rlRequestDetailsRepository;
  private final RlRequestHeaderRepository rlRequestHeaderRepository;
  private final IpEpisodeRepository ipEpisodeRepository;
  private final PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
  private final RLReticResultHdrJpaRepository rLReticResultHdrJpaRepository;
  private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
  private final RecordGroupRedisService recordGroupRedisService;
  private final RlUserWorkGroupsRepository rlUserWorkGroupsRepository;
  private final RlParamRepository rlParamRepository;
  private final RlParamForFacilityRepository rlParamForFacilityRepository;
  private final SmApplUserLangVwRepository smApplUserLangVwRepository;
  private final RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
  private final SyUserLangVwRepository syUserLangVwRepository;
  private ResultEntryRepository resultEntryRepository;
  private final AllowableCommentCodeRepository allowableCommentCodeRepository;
  private final RlReferredTestCodeRepository rlReferredTestCodeRepository;
  private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
  private final SmMessageViewRepository smMessageViewRepository;
  private final ObjectMapper objectMapper;
  @Autowired
  private ResultReleaseServiceImpl resultReleaseService;

  private final RlTestRuleRepository rlTestRuleRepository;
  private final RlRuleDtlRepository rlRuleDtlRepository;
  private final RlRuleLangRepository rlRuleLangRepository;
  private final RLResultSnomedRepository rlResultSnomedRepository;
  private final RlResultTextRepository rlResultTextRepository;
  private final RLSpecimenUserMarkerRepository rlSpecimenUserMarkerRepository;
  private final RLRulesOnSpecimenRepository rlRulesOnSpecimenRepository;
  private final SpecimenRuleValidationRepository specimenRuleValidationRepository;
  private final RlDeltaPercentageRepository rlDeltaPercentageRepository;
  private final TestQualityMasterRepository testQualityMasterRepository;
  private final ResultOrganismDetailRepository resultOrganismDetailRepository;
  private final RlDeltaOrganismRepository rlDeltaOrganismRepository;
  private final ResultOrganismRepository resultOrganismRepository;
  private final OleResultTextRepository oleResultTextRepository;
  private final AgeRangeRepository ageRangeRepository;
  private final ResultRepository resultRepository;
  private final SensitivityDTlRepository sensitivityDTlRepository;
  private final RuleOrganismDtlRepository ruleOrganismDtlRepository;
  private final RlReqCommentForTestRepository rlReqCommentForTestRepository;
  private final RlRuleDeriveResultRepository rlRuleDeriveResultRepository;
  private final RuleDeriveResultHdrRepository ruleDeriveResultHdrRepository;
  private final RuleDeriveResultDtlRepository ruleDeriveResultDtlRepository;
  private final TestFunctionRepository testFunctionRepository;
  private final RlRuleRepository rlRuleRepository;
  private final RlRuleReflexTestRepository rlRuleReflexTestRepository;
  private final TestCodeRepository testCodeRepository;
  private final DiffResultHeaderRepository diffResultHeaderRepository;
  private final AnalyzerRequestRepository analyzerRequestRepository;
  private final BlAmReferralRepository blAmReferralRepository;
  private final RlTestDetailRepository rlTestDetailRepository;
  private final RlSnomedCodeRepository rlSnomedCodeRepository;
  private final RlTextSnomedPairRepository rlTextSnomedPairRepository;
  private final RlResultTextCodeRepository rlResultTextCodeRepository;
  private final RlReferredSpecimensRepository rlReferredSpecimensRepository;
  private final HelperService helperService;
  private final RlAgeSexRangeRepository rlAgeSexRangeRepository;
  private final RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
  private static final String RECORD_GROUP_NAME = "validate_tests_rg";
  private static final String FUNCTION_NAME = "Result";
  private static final String DEFAULT_USER_TECH_REVIEW_YN = "N";
  private static final String MODE_PATH_REVIEW = "P";

  @Autowired
  @Lazy
  LevelOneReviewService levelOneReviewService;

  @Lazy
  @Autowired
  private InvestigationDetailService investigationDetailService;

  @Autowired
  private ValidationAndReflexTestsImpl validationAndReflexTestsImpl;

  @Lazy
  @Autowired
  private HoldAndSaveService holdAndSaveService;
  private final OrderStatusCodeRepository orderStatusCodeRepository;
  private final RlTestCodeRepository rlTestCodeRepository;
  private final ViewPrintDraftCopyServiceImpl viewPrintDraftCopyService;
  public static String controlBlockNdFormulaString = null;


  // Mode "G": Update reviewed date by matching both groupTestCode and testCode.
  public LocalDateTime updateReviewedDateByGroupAndTest(String groupTestCode, String testCode, String userId) {
    LocalDateTime reviewedDate = null;
    int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, resultReleaseService.getCurrentDate()).size();
    Map<String, Object> rec = null;
    for (int i = 0; i < sizeOfRec; i++) {
      rec = recordGroupRedisService.fetchRecordRow(testCode, "Result", userId, resultReleaseService.getCurrentDate(), i);
    }
    if (groupTestCode.equals(rec.get("groupTestCode")) && testCode.equals(rec.get("testC"))) {
      reviewedDate = LocalDateTime.now();
      log.info("Mode G: Updated reviewed date for groupTestCode " + groupTestCode + " and testCode " + testCode);
    }

    return reviewedDate;
  }


  // Mode "Q": Count released and abnormal tests for a given groupTestCode.
  public ResultChangeOutput countTests(String groupTestCode, String userId) {
    ResultChangeOutput output = new ResultChangeOutput();
    int recSize = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, resultReleaseService.getCurrentDate()).size();
    Map<String, Object> rec = null;
    for (int i = 0; i < recSize; i++) {
      rec = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME, "Result", userId, resultReleaseService.getCurrentDate(), i);
    }
    if(rec != null){
      if (groupTestCode.equals(rec.get("groupTestCode"))) {
        if (RELEASED.equals(rec.get("status")) || PENDING.equals(rec.get("status"))) {
          output.setReleasedTests(output.getReleasedTests() + 1);
        } else if (ABNORMAL.equals(rec.get("status"))) {
          output.setAbnormalTests(output.getAbnormalTests() + 1);
        }
      }
    }
    log.info("Mode Q: For groupTestCode " + groupTestCode + " -> Released: " + output.getReleasedTests()
        + ", Abnormal: " + output.getAbnormalTests());
    return output;
  }


  /* PROCEDURE NAME : GET_REQUEST_STATUS */
  public String getReqeustStatus(String patientId, String specimenNo, String facilityId, String langId) {
    String status;
    int recordCount = rlRequestDetailsRepository.getPendingResultCount(patientId, specimenNo, facilityId);
    if (recordCount == 0) {
      status = "Y";
    } else {
      status = "N";
    }
    return status;
  }


  /**
   * procedure used : CHECK_RESULT_STATUS for Second-Level-Review(normal)
   * Performs the Second-Level Review check of investigation test results and manages the result status accordingly.
   * <p>
   * It checks if all essential tests are reviewed, determines abnormal or outstanding results,
   * updates workload statistics, modifies results if needed, and prepares specimen data for printing
   * based on result status and test metadata.
   * </p>
   *
   * @param investigationDetailList the list of investigation/test details to be reviewed
   * @param prevResultChangedYn     flag indicating if the result has been changed ("Y" or "N")
   * @param specimenNo              the unique identifier of the specimen
   * @param facilityId              the facility where the test was conducted
   * @param sourceCode              source code representing the system or context invoking this method
   * @param sourceType              type of the source triggering the result check
   * @param userId                  the ID of the user performing the review
   * @param wsNo                    the workstation number from which the review is triggered
   * @param patientId               the unique identifier of the patient for whom the test was ordered
   * @throws IOException          if an I/O error occurs during data retrieval or processing
   * @throws InterruptedException if any processing thread is interrupted
   * @throws ParseException       if there is a date parsing or formatting error
   */
  public Map<String, Object> slCheckResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
                                                 String specimenNo, String facilityId, String sourceCode, String sourceType, String userId,
                                                 String wsNo, String patientId, String applicationVersion, String languageId)
      throws IOException, InterruptedException, ParseException {
    Map<String, Object> dataMap = new HashMap<>();
    String mAbnormalYn = null;
    String mReleaseYn = null;
    String mOutStdgYn = null;
    String mAllEssMetYn = null;
    String mGrpCode = null;
    String mGroupPrintYn = null;
    String lResultNullYn = null;
    String mresultNullYn = null;
    int ndInsertSpecimenForPrint = 0;
    int lPrintPrelimReleaseCount = 0;

    Map<String, Object> specDetails = rlRequestHeaderRepository.findSpecimenDetails(specimenNo,
        facilityId);
    String orderId = (String) specDetails.get("orderId");
    String orderTypeCode = (String) specDetails.get("ordTypeCode");
    String encounterId = specDetails.get("encounterId") != null ? specDetails.get("encounterId").toString() : null;

    Date vTestReviewedDate = resultReleaseService.processResultChangeForGroupTest("", "", Variables.O, Variables.C, userId);
    vTestReviewedDate = resultReleaseService.processResultChange("", "", Variables.O, Variables.C, userId);
    Map<String, List<InvestigationResultDTO>> groupByTestCodes = investigationDetailList.stream().collect(Collectors.groupingBy(InvestigationResultDTO::getGroupCode));
    for (Map.Entry<String, List<InvestigationResultDTO>> entry : groupByTestCodes.entrySet()) {
      String groupTestCode = entry.getKey();
      mGrpCode = groupTestCode;
      mAbnormalYn = "N";
      mReleaseYn = "N";
      mOutStdgYn = "N";
      mAllEssMetYn = "Y";
      String preliminaryReleaseYN = null;
      String preliminaryReleaseInd = null;
      String vProfileYn = resultReleaseService.getProfileYn(groupTestCode);
      List<InvestigationResultDTO> investigationResultDTOS = entry.getValue();
      for (InvestigationResultDTO investigationDetail : investigationResultDTOS) {
        String testCode = investigationDetail.getTestCode();
        String status = investigationDetail.getStatus();
        RlTestCode rlTestCode = investigationDetail.getRlTestCode();
        String essentialYn = null;
        if(rlTestCode == null) {
          log.debug("rl test code is null so essentialYn will be null");
        } else {
          essentialYn = rlTestCode.getEssential();
        }
        investigationDetail.setEssentialYN(essentialYn);
        if ("Y".equals(essentialYn)) {
          if (status == null) {
            mAllEssMetYn = "N";
          }
        }
        if (status == null) {
          mOutStdgYn = "Y";
        } else {
          if ("A".equals(status)) {
            mAbnormalYn = "Y";

          } else {
            if ("R".equals(status) || "P".equals(status)) {
              if ("R".equals(status)) {
                mReleaseYn = "Y";
                mGroupPrintYn = "Y";
              }
              if (groupTestCode != null && !groupTestCode.equals(testCode)
                  && "Y".equals((vProfileYn == null) ? "N" : vProfileYn)) {
                if ("Y".equals(essentialYn != null ? essentialYn : "N")) {
                  vTestReviewedDate = resultReleaseService.processResultChange(groupTestCode, testCode, status, "A", userId);
                  if ("Y".equals(prevResultChangedYn == null ? "N" : prevResultChangedYn)) {
                    ndInsertSpecimenForPrint = ndInsertSpecimenForPrint + 1;
                    vTestReviewedDate = resultReleaseService.processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
                  }
                } else if ("N".equals(essentialYn != null ? essentialYn : "N")) {
                  lResultNullYn = validationAndReflexTests.checkResultNull(patientId, specimenNo.toString(), facilityId,
                      investigationDetail, testCode, groupTestCode);
                  if ("Y".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
                    lResultNullYn = validationAndReflexTests.checkSecondaryResultNull(patientId, specimenNo.toString(),
                        facilityId, testCode, groupTestCode);
                  }
                  if (Variables.N.equals(lResultNullYn == null ? "N" : lResultNullYn)) {
                    resultReleaseService.processResultChange(groupTestCode, testCode, status, Variables.A, userId);
                  }
                  if ("Y".equals(prevResultChangedYn == null ? "N" : prevResultChangedYn)) {
                    if ("N".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
                      ndInsertSpecimenForPrint = ndInsertSpecimenForPrint + 1;
                      vTestReviewedDate = resultReleaseService.processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
                    }
                  }
                }
              }
            }
          }
        }
        if (Variables.Y.equals(prevResultChangedYn)) {
          resultEntryService.updateWorkloadStat(facilityId, testCode, investigationDetail.getAddWorkCount(), sourceCode,
              sourceType, userId, wsNo);
        }
        int lCount = resultReleaseService.getRlModifyIndicator(specimenNo, facilityId);

        if (lCount > 0 && ("Y".equals(prevResultChangedYn))
            && ("P".equals(status == null ? "O" : status)
            || "R".equals(status == null ? "O" : status))) {
          investigationDetail.setModified(Variables.Y);
        }
        String prilimanryReleaseYn = rlTestCode.getPreliminaryRelease() == null ? Variables.N : rlTestCode.getPreliminaryRelease();
        String prilimanryReleaseInd = rlTestCode.getPreliminaryReleaseInd();
        if ("Y".equals(prilimanryReleaseYn)) {
          if ("Y".equals(prevResultChangedYn)) {
            if ("TR".equals(prilimanryReleaseInd)) {
              if ("R".equals(status) || "P".equals(status)) {
                lPrintPrelimReleaseCount++;
                preliminaryReleaseYN = prilimanryReleaseYn;
                preliminaryReleaseInd = prilimanryReleaseInd;
                investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
                investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
                resultReleaseService.processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
              }
              if ("A".equals(status) && "A".equals(investigationDetail.getPathStatus()) && !"T".equals(investigationDetail.getTechStatus())) {
                lPrintPrelimReleaseCount++;
                preliminaryReleaseYN = prilimanryReleaseYn;
                preliminaryReleaseInd = prilimanryReleaseInd;
                investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
                investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
                resultReleaseService.processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
              }
            }
          }
        }

      }
      for (InvestigationResultDTO investigationDetail : investigationResultDTOS) {
        if(Variables.N.equals(investigationDetail.getEssentialYN())) {
          if(Variables.N.equals(mAllEssMetYn)) {
            String mResultNullYn = validationAndReflexTests.checkResultNull(patientId,specimenNo,facilityId,investigationDetail,investigationDetail.getTestCode(),groupTestCode);
            if(Variables.Y.equals(mResultNullYn)) {
              investigationDetail.setStatus(null);
            }
          }
        }
      }


      if ("N".equals(mAllEssMetYn)) {
        mOutStdgYn = "Y";
        mReleaseYn = "N";
      } else {
        if ("Y".equals(mAbnormalYn)) {
          mReleaseYn = "N";
          mOutStdgYn = "N";
        } else {
          if ("Y".equals(mOutStdgYn)) {
            mReleaseYn = "N";
          }
        }
      }
      String profileYn = resultReleaseService.getProfileYn(mGrpCode);

      Map<String, Object> checkedRequestStatus = resultReleaseService.slrCheckRequestStatus(patientId, specimenNo,
          mGrpCode, mAbnormalYn, mReleaseYn, mOutStdgYn,
          mGroupPrintYn, profileYn, facilityId, languageId, orderId, orderTypeCode, groupTestCode, null, Variables.R, userId, applicationVersion);

      dataMap.put("printResultYn", checkedRequestStatus.get("printResultYn"));
      dataMap.put("checkedRequestStatus", checkedRequestStatus.getOrDefault("checkedRequestStatus", null));
      dataMap.put("ndUpdReqHdrYn", checkedRequestStatus.getOrDefault("ndUpdReqHdrYn", null));
    }
    dataMap.put("insertSpecimenForPrint", ndInsertSpecimenForPrint);
    dataMap.put("orderId", orderId);
    dataMap.put("orderTypeCode", orderTypeCode);
    dataMap.put("encounterId", encounterId);
    return dataMap;
  }

  private String calculateChangedYn(String releasedYn, Date releasedDate, Date releasedDate2, String vResultStatus) {
    Date lReleasedDate2 = switch (releasedYn) {
      case Variables.S -> releasedDate;
      case Variables.U -> new Date();
      case Variables.N -> null;
      default -> new Date();
    };

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    LocalDate defaultLocalDate = LocalDate.parse("01-JAN-1901", formatter);
    Date defaultDate = Date.from(defaultLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

    Date effectiveReleasedDate = releasedDate != null ? releasedDate : defaultDate;
    Date effectiveLReleasedDate2 = lReleasedDate2 != null ? lReleasedDate2 : defaultDate;

    String changedYn = Objects.equals(effectiveReleasedDate, effectiveLReleasedDate2) ? Variables.N : Variables.Y;

    if (Variables.A.equalsIgnoreCase(vResultStatus)) {
      changedYn = Variables.Y;
    }
    return changedYn;
  }

  // CHECK_RESULT_STATUS -> UPDATE_RESULT_WORKLOAD
  public void updateResultWorkLoad(String facilityId, LocalDateTime transDate, String testCode, Long workCount,
                                   String sourceCode, String sourceType, String userId, String wsNo) {
    resultEntryService.updateWorkloadStat(facilityId, testCode, workCount.intValue(), sourceCode, sourceType,
        userId, wsNo);
  }

  /* PROCEDURE NAME : insert_rl_retic_result_hdr_gtt */
  public void insertRLReticResultHdrGtt(String patientId, String specimenNo, String testCode, Date specRegdDateTime,
                                        String facilityId) {

    // Check if RETIC_TEST_CODE exists in RL_RETIC_REF_HDR
    Optional<String> reticRequest = rLReticResultHdrJpaRepository.findReticRequest(testCode);
    if (reticRequest.isEmpty()) {
      return; // Equivalent to PL/SQL NO_DATA_FOUND
    }

    // Check if record already exists in RL_RETIC_RESULT_HDR
    Optional<String> reticRequestFound = rLReticResultHdrJpaRepository.findReticRequestFound(patientId,
        Long.valueOf(specimenNo), facilityId);
    if (reticRequestFound.isEmpty()) {
      // Insert new record
      RLReticResultHdr newRecord = new RLReticResultHdr();
      newRecord.setPatientId(patientId);
      newRecord.setSpecimenNo(Long.valueOf(specimenNo));
      newRecord.setSpecRegdDateTime(specRegdDateTime);
      newRecord.setCancelledYn("N");
      newRecord.setOperatingFacilityId(facilityId);

      rLReticResultHdrJpaRepository.save(newRecord);
    }
  }

  /* PROCEDURE NAME : BL_INTERFACE_TEST_VALIDATIONS */
  public BlInterfaceTestValidationDTO blInterfaceTestValidations(String testCode, String pBlInstalled,
                                                                 String episodeType, String pChgPostMode, String linkedpatId, String patientId, String facilityId,
                                                                 String episodeNo, String tfrVisitNo, String specRegDate, String languageId, String consultantCode,
                                                                 String orderCatLog, String specimenNo, String userId) throws ParseException {

    String vPatientId = null;
    OrderCatalogRequestDTO requestDto = new OrderCatalogRequestDTO();
    BlInterfaceTestValidationDTO returnData = new BlInterfaceTestValidationDTO();
    ServicePanelBillingResponseDTO servicePanelData = new ServicePanelBillingResponseDTO();
    ServicePanelDetailsResponsDTO catalogDet = new ServicePanelDetailsResponsDTO();
    OrderCatalogResponseDTO responseDto = new OrderCatalogResponseDTO();

    String reasonCode = rlRequestDetailsRepository.findReasonCodeBySpecimenNo(specimenNo);
    if ("Y".equals(pBlInstalled)) {
      requestDto.setModuleId("RL");
      requestDto.setItemCode(testCode);
      requestDto.setEpisodeType(episodeType);

      responseDto = resultReleaseService.getOrderCatalogDetails(requestDto);// Working
      if (responseDto.getErrorText() != null || responseDto.getErrCode() != null || responseDto.getSysMessageId() != null) {
        log.error("Failed to fetch order catalog details");
        throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), responseDto.getErrCode() + " - " + responseDto.getErrorText());
      }
      if ("R".equals(episodeType) && "B".equals(pChgPostMode)) {
        vPatientId = linkedpatId;
      } else {
        vPatientId = patientId;
      }
      // Need to implement the record group concept here
      String vStat = resultReleaseService.recGroupExist("BILLING_PANEL") ? "Y" : "N";
      String vPanelStr = null;
      if ("Y".equals(vStat)) {
        vPanelStr = resultReleaseService.fetchRecGroup("BILLING_PANEL");
      }

      // Need to check record group
      if (vPanelStr == null) {
        ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
        request.setFacilityId(facilityId);
        request.setModuleId("RL");
        request.setEpisodeType(episodeType);
        request.setPatientId(vPatientId);
        request.setEpisodeId(episodeNo);
        request.setVisitId(tfrVisitNo);

//				request.setKey(null);
        request.setKeyLineNo(0);
        request.setEncounterId(0);
        request.setAcctSeqNo(0);

        SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);
        Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
        request.setServiceDate(parsedDate); // Set the converted Date in DTO
        request.setItemCode(responseDto.getOrderCatalogCode());
        request.setServPanelInd(responseDto.getServPanelInd());
        request.setServPanelCode(responseDto.getServPanelCode());
        request.setServQty(1);
        request.setChargeBasedAmt(0);
        request.setPractStaffInd("P");
        request.setPractStaffId(consultantCode);
        request.setActionReasonCode(reasonCode);
        request.setLanguageId(languageId);

        catalogDet = resultReleaseService.getServicePanelDetails(request); // Test Status : Completed its working
        // Record group issue
        vStat = resultReleaseService.recGroupExist("BILLING_PANEL") ? "Y" : "N";
        if ("Y".equals(vStat)) {
          resultReleaseService.addRowRecGroup("BILLING_PANEL", testCode, catalogDet.getPanelStr(), userId);
          resultReleaseService.updateRecGroupForBillYn("BILLING_PANEL", testCode, catalogDet.getChargedYn(), userId);
        }
      }

    }
    if ("R".equals(episodeType)) {
      if ("S".equals(responseDto.getServPanelInd())) {
        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId(facilityId);
        request.setModuleId("RL");
        request.setEpisodeType(episodeType);
        request.setPatientId(vPatientId);
        request.setEpisodeId(episodeNo);
        request.setVisitId(tfrVisitNo);
        request.setEncounterId(0);
        request.setAcctSeqNo(0);
        request.setServPanelInd(responseDto.getServPanelInd());
        request.setServPanelCode(responseDto.getServPanelCode());
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);

        Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
        request.setChargeDateTime(parsedDate);

        servicePanelData = resultReleaseService.getBillingServiceValues(request); // Test Status : Compeleted working fine
        if (servicePanelData.getErrCode() != null || servicePanelData.getErrorText() != null
            || servicePanelData.getSysMessageId() != null) {
          String errorMsg = "Service Panel Error: " + servicePanelData.getErrorText();
          log.error("Service Panel Error: {}", errorMsg);
          throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), servicePanelData.getErrCode() + " - " + servicePanelData.getErrorText());
        }

      }

    }

    returnData.setChargeBasedYn(servicePanelData.getChargeBasedYn());
    returnData.setOverrideAllowedYn(servicePanelData.getOverrideAllowedYn());
    returnData.setPreappYn(servicePanelData.getPreappReqd());
    returnData.setCatalogCode(orderCatLog);
    returnData.setBlngSrvcCode(responseDto.getServPanelCode());
    returnData.setServPanelInd(responseDto.getServPanelInd());
    returnData.setExclInclInd(catalogDet.getExclInclInd());
    returnData.setChargeStage(responseDto.getChargingStage());
    returnData.setSysMessageId(servicePanelData.getSysMessageId());
    returnData.setErrorCode(servicePanelData.getErrCode());
    returnData.setErrorText(servicePanelData.getErrorText());
    returnData.setSysMessageId(servicePanelData.getSysMessageId());
    return returnData;
  }

  // Testing status : Completed
  /* PROCEDURE NAME : BL_INTERFACE_DETAIL_INSERT */
  public void blInterfaceDetailsInsert(String longDesc, String vPrefPhysicianId, String vBillingTxn,
                                       Integer vNdLineNum, Integer ndOrderId, String vRelexYn, String episodeType, String pBlInstalled,
                                       String testCode, String chgMode, String linkedpatId, String patientId, String episodeNo, String tfrVisitNo,
                                       String facilityId, String specRegDate, String languageId, String consultantCode, String orderCatLog,
                                       String specimenNo, String sectionCode, String catalogCode, String user, String wsNo) throws ParseException {

    String lEpisodeType = episodeType;
    Integer vOrderId = null;
    Integer pOrderLineNum = null;
    String testCatalogCode = null;
    String vVisitId = null;
    String vEpisodeNo = null;
    OrderCatalogRequestDTO requestDto = new OrderCatalogRequestDTO();
    OrderCatalogResponseDTO responseDto = new OrderCatalogResponseDTO();
    ServiceStringDetailsResponseDTO servicStringDetails = new ServiceStringDetailsResponseDTO();
    ServicePanelDetailsResponsDTO catalogDet = new ServicePanelDetailsResponsDTO();
    requestDto.setModuleId("RL");
    requestDto.setItemCode(testCode);
    requestDto.setEpisodeType(lEpisodeType);
    String reasonCode = rlRequestDetailsRepository.findReasonCodeBySpecimenNo(specimenNo);


    if ("Y".equals(pBlInstalled)) {
      responseDto = resultReleaseService.getOrderCatalogDetails(requestDto);
      if (responseDto.getErrorText() != null || responseDto.getErrCode() != null
          || responseDto.getSysMessageId() != null) {
        log.error("Failed to fetch order catalog details");
      }
      String pChangeStage = responseDto.getChargingStage();
      if ("RST".equals(pChangeStage)) {
        pChangeStage = "CMP";
      }
      if ("S".equals(responseDto.getServPanelInd()) || "L".equals(responseDto.getServPanelInd())) {
        if (Arrays.asList("CMP", "RST", "ORD", "REG").contains(vBillingTxn)) {
          if (ndOrderId != null) {
            vOrderId = ndOrderId;
            pOrderLineNum = vNdLineNum;
            testCatalogCode = responseDto.getOrderCatalogCode();
          } else {
            testCatalogCode = testCode;
          }
        } else if (Arrays.asList("REG", "CAN").contains(vBillingTxn)) {
          if (ndOrderId != null) {
            vOrderId = ndOrderId;
            pOrderLineNum = vNdLineNum;
            testCatalogCode = responseDto.getOrderCatalogCode();
          } else {
            testCatalogCode = testCode;
          }
        }

        if ("R".equals(lEpisodeType) && "B".equals(chgMode)) {
          patientId = linkedpatId;
          episodeNo = "0";
          vVisitId = "0";
        } else {
          patientId = patientId;
          vEpisodeNo = episodeNo;
          vVisitId = tfrVisitNo;
        }

        if ("Y".equals(vRelexYn != null ? vRelexYn : Variables.N)) {
          ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
          request.setFacilityId(facilityId);
          request.setModuleId("RL");
          request.setEpisodeType(episodeType);
          request.setPatientId(patientId);
          request.setEpisodeId(episodeNo);
          request.setVisitId(tfrVisitNo);

          request.setKey(null);
          request.setKeyLineNo(0);
          request.setEncounterId(0);
          request.setAcctSeqNo(0);
          SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);
          Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
          request.setServiceDate(parsedDate); // Set the converted Date in DTO
          request.setItemCode(responseDto.getOrderCatalogCode());
          request.setServPanelInd(responseDto.getServPanelInd());
          request.setServPanelCode(responseDto.getServPanelCode());
          request.setServQty(1);
          request.setChargeBasedAmt(0);
          request.setPractStaffInd("P");
          request.setPractStaffId(consultantCode);
          request.setActionReasonCode(reasonCode);
          request.setLanguageId(languageId);

          catalogDet = resultReleaseService.getServicePanelDetails(request); // Test Status : Completed tested working
        }

        String vStat = resultReleaseService.recGroupExist("BILLING_PANEL") ? "Y" : "N";
        String vPanelStr = null;
        if ("Y".equals(vStat)) {
          vPanelStr = resultReleaseService.fetchRecGroup("BILLING_PANEL");
          System.out.println("Panel String: " + vPanelStr);
        }
      }
    }

    String vStat = resultReleaseService.recGroupExist("BILLING_PANEL") ? "Y" : "N";
    String vPanelStr = null;
    if ("Y".equals(vStat)) {
      vPanelStr = resultReleaseService.fetchRecGroup("BILLING_PANEL");
      System.out.println("Panel String: " + vPanelStr);
    }
    if ("S".equals(catalogDet.getPanelStr())) { // Test Status : Completed

      String serviceString = vPanelStr;
      servicStringDetails = resultReleaseService.getServiceStringDetails(serviceString);
    }

    String pOrderId01 = rlRequestHeaderRepository.findOrderId(specimenNo, facilityId, sectionCode);
    if (pOrderId01 != null) {
      testCatalogCode = responseDto.getOrderCatalogCode();
    } else {
      testCatalogCode = testCode;
    }

    PopulateInterfacedRecsRequestDTO request = new PopulateInterfacedRecsRequestDTO();
    request.setTransactionType(vBillingTxn);
    request.setFacilityId(facilityId);
    request.setEpisodeType(episodeType);
    request.setEpisodeId(Integer.parseInt(episodeNo));
    request.setVisitId(tfrVisitNo);
    request.setEncounterId(0);
    request.setPatientId(patientId);
    request.setAcctSeqNo(0);
    request.setOrderId(vOrderId);
    request.setOrderLineNum(pOrderLineNum);
    request.setSubsModuleId("RL");
    request.setSubsRegnNum(specimenNo);
    request.setSubsRegnLineNum(vNdLineNum);
    request.setServPanelInd(responseDto.getServPanelInd());
    request.setServPanelCode(vPanelStr);
    request.setChargingStage(null);
    request.setItemCode(testCatalogCode);
    request.setItemDesc(longDesc);
    request.setServQty(1);
    request.setPhysicianId(vPrefPhysicianId);
    SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);
    Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
    request.setChargeDateTime(parsedDate);
    request.setServedPanelQty(1);
    request.setUomCode(null);
    request.setPractStaffInd("P");
    request.setOverriddenExclInclInd(catalogDet.getExclInclInd());
    request.setActionReasonCode(reasonCode);
    request.setUser(user);
    request.setWsNo(wsNo);
    request.setFutureOrderYn(null);
    request.setDailyProcessChargeInd("S");
    request.setBedTypeCode("9");
    PopulateInterfacedRecsResponseDTO populateInterfaceResponse = resultReleaseService.populateInterfacedRecs(request); // Test Status :
    // Completed
    // Tested
    // working
    if (populateInterfaceResponse.getErrorText() != null || populateInterfaceResponse.getErrCode() != null
        || populateInterfaceResponse.getSysMessageId() != null) {
      log.error("Failed to fetch order catalog details");
      throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), populateInterfaceResponse.getErrCode() + " - " + populateInterfaceResponse.getErrorText());
    }
  }

  /* PROCEDURE NAME : BL_INTERFACE_BILLAMT_CALC */
  // Testing Status : Completed its working
  private Map<String, Object> blInterfaceBillamtCalc(String lTestCode, String lSpecimenNo, String servPanelInd,
                                                     String blngSrvcCode, String episodeType, String pBlInstalled, String facilityId, String patientId,
                                                     String episodeNo, String tfrVisitNo, String specRegDate, String pChgPostMode, String languageId,
                                                     String ndExclInclInd) throws ParseException {

    String lEpisodeType = episodeType;
    String billingClassCode = null;
    String billingGroupId = null;
    String billTypeCode = null;
    ServiceBillDetailsResponseDTO obj = new ServiceBillDetailsResponseDTO();
    ExtendedPatientBillingResponseDTO extendedPatientBillingDet = new ExtendedPatientBillingResponseDTO();
    Map<String, Object> returnMap = new HashMap<>();
    if ("Y".equals(pBlInstalled)) {
      if (lEpisodeType != "R") {

        ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
        request.setFacilityId(facilityId);
        request.setModuleId("RL");
        request.setEpisodeType(episodeType);
        request.setPatientId(patientId);
        request.setEpisodeId(episodeNo);
        request.setVisitId(tfrVisitNo);
        request.setEncounterId(0);
        request.setAcctSeqNo(0);

        SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);
        Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
        request.setChargeDateTime(parsedDate);
        request.setOrderItem(lTestCode);
        request.setServPanelCode(blngSrvcCode);
        request.setServPanelInd(servPanelInd);
        request.setServQty(1);
        request.setChargeAmt(0d);
        request.setOverrideExclInclInd(ndExclInclInd);
        request.setLanguageId(languageId);

        obj = resultReleaseService.getBillDetails(request);
        returnMap.put("errorCode", obj.getErrCode());
        returnMap.put("errorText", obj.getErrorText());
        returnMap.put("baseRate", obj.getBaseRate());
        returnMap.put("baseChargeAmount", obj.getBaseChargeAmt());
        returnMap.put("grossChargeAmount", obj.getGrossChargeAmt());
        returnMap.put("discountAmount", obj.getDiscAmt());
        returnMap.put("discountPercentage", obj.getDiscPerc());
        returnMap.put("netChargeAmount", obj.getNetChargeAmt());
        returnMap.put("additionalFactor", obj.getAddlFactor());

        if (obj.getErrorText() != null || obj.getErrCode() != null || obj.getSysMessageId() != null) {
          log.error("Failed to fetch bill amount details");
          throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), obj.getErrCode() +" - "+ obj.getErrorText());
        }
      } else if ("R".equals(episodeType)) {
        if ("A".equals(pChgPostMode)) {

          Object[] billingDetails = ipEpisodeRepository.findBillingDetails(facilityId, episodeNo, tfrVisitNo);
          if (billingDetails != null && billingDetails.length != 0) {
            billingGroupId = (String) billingDetails[0];
            billingClassCode = (String) billingDetails[1];
            billTypeCode = (String) billingDetails[2];
          }
          ExtendedPatientBillingRequestDTO requestDto = new ExtendedPatientBillingRequestDTO();
          requestDto.setFacilityId(facilityId);
          requestDto.setModuleId("RL");
          requestDto.setEpisodeType(episodeType);
          requestDto.setPatientId(patientId);
          requestDto.setBillingGroupId(billingGroupId);
          requestDto.setCustomerCode(null);// todo need to find
          requestDto.setBillingClassCode(billingClassCode);

          SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);

          Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
          requestDto.setChargeDateTime(parsedDate);

          requestDto.setNationalityCode(null);
          requestDto.setOrderItem(lTestCode);
          requestDto.setServicePanelInd(servPanelInd);
          requestDto.setServicePanelCode(blngSrvcCode);
          requestDto.setServiceQuantity(1);
          requestDto.setChargeAmount(0d);
          extendedPatientBillingDet = resultReleaseService.getBillDetailsForExtendedPatient(requestDto);
          returnMap.put("errorCode", extendedPatientBillingDet.getErrorCode());
          returnMap.put("errorText", extendedPatientBillingDet.getErrorText());
          returnMap.put("baseRate", extendedPatientBillingDet.getBaseRate());
          returnMap.put("baseChargeAmount", extendedPatientBillingDet.getBaseChargeAmount());
          returnMap.put("grossChargeAmount", extendedPatientBillingDet.getGrossChargeAmount());
          returnMap.put("discountAmount", extendedPatientBillingDet.getDiscountAmount());
          returnMap.put("discountPercentage", extendedPatientBillingDet.getDiscountPercentage());
          returnMap.put("netChargeAmount", extendedPatientBillingDet.getNetChargeAmount());
          returnMap.put("additionalFactor", extendedPatientBillingDet.getAdditionalFactor());
          if (extendedPatientBillingDet.getErrorText() != null
              || extendedPatientBillingDet.getErrorCode() != null
              || extendedPatientBillingDet.getSystemMessageId() != null) {
            log.error("Failed to fetch bill amount details");
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                extendedPatientBillingDet.getErrorCode() + " - "+ extendedPatientBillingDet.getErrorText());
          }
        }
      }
    }
    return returnMap;
  }

  public TestDetails checkAndUpdateSpecRule(Long specimenNo, String patientId, String vGroupTestCode,
                                            String vTestCode, String detailStatus, String ndSpecRuleReviewYn, String ndSpecRulePathReviewYn,
                                            int mirrorNdInsertTech, int mirrorNdSpecRuleFailedCount, String userId) throws InterruptedException {

    TestDetails dtls = resultReleaseService.fetchTestDtlsRecGroup(REC_GROUP_NAME2, specimenNo, patientId, vGroupTestCode, vTestCode, userId);

    // Default detail status to "O" if null.
    detailStatus = (detailStatus != null) ? detailStatus : Variables.O;

    int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME2, "Result", userId, resultReleaseService.getCurrentDate()).size();

    // Check the main condition:
    if (Variables.R.equals(detailStatus) && (dtls.getRuleCountStatus() != null || (dtls.getRuleCountStatus() == null
        && ((dtls.getUserTechReviewYn() != null ? dtls.getUserTechReviewYn() : Variables.N).equals(Variables.N))
        && ((dtls.getUserPathReviewYn() != null ? dtls.getUserPathReviewYn() : Variables.N)
        .equals(Variables.N))))) {
      if ((ndSpecRuleReviewYn != null ? ndSpecRuleReviewYn : Variables.N).equals(Variables.Y)
          || (ndSpecRulePathReviewYn != null ? ndSpecRulePathReviewYn : Variables.N).equals(Variables.Y)) {
        try {
          Map<String, String> result = validationAndReflexTests.validateSpecRule(vTestCode, Variables.R,null,null, null);
          String lRuleStatus = result.get("lRuleStatus");
          String lErrTxt = result.get("lErrTxt");

          if (lErrTxt == null) {
            // Use NVL-like logic: if lRuleStatus is null, default it to "!!"
            String effectiveRuleStatus = (lRuleStatus != null) ? lRuleStatus : "!!";
            if (Variables.T.equals(effectiveRuleStatus)) {
              // Update the detail values:
              dtls.setDtlStatus(Variables.A);
              dtls.setDtlSpecRuleStatus(Variables.M);
              dtls.setNdInsertTechReviewYn(Variables.Y);
              dtls.setNdInsertTech(mirrorNdInsertTech + 1);
              dtls.setNdSpecRuleFailedCount(mirrorNdSpecRuleFailedCount + 1);
            }
          }
        } catch (Exception ex) {
          log.error("Error in checkForSpecRuleCount", ex);
          throw new InterruptedException("Error in checkForSpecRuleCount");
        }
      }
    }
    return dtls;
  }

  public Object getItemProperty(String itemName, String property) {
    Map<String, Object> properties = itemProperties.get(itemName);
    return (properties != null) ? properties.get(property) : null;
  }


  private void rlFunction(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException {
    validationAndReflexTests.rlFunction(validationRequestDTO);
  }

  private void rlDerive(ValidationRequestDTO validationRequestDTO){
    validationAndReflexTests.rlDerive(validationRequestDTO);
  }

  private String updateOrderStatus(String specimenNo, String facilityId, String orderId, String orderTypeCode) {
    // Update order status and return status value (l_stat)
    return "Y"; // stub (return "E" for error scenario)
  }

  // A helper class to hold infection details
  private static class InfectionDetails {
    private String printYn;
    private Date date;

    public String getPrintYn() {
      return printYn;
    }

    public Date getDate() {
      return date;
    }
  }

  private InfectionDetails getInfectionDetails() {
    // Simulate a call that returns infection details
    InfectionDetails details = new InfectionDetails();
    // (Set values as per your simulation logic)
    // For example, assume no infection printing needed:
    details.printYn = "N";
    details.date = new Date();
    return details;
  }

  // For the MMS-DM-CRF-0157 block, assume these getters simulate DB-derived
  // values.
  private String getLScanRequiredYn() {
    return "Y"; // stub
  }

  private String getLAlertRequiredYn() {
    return "Y"; // stub
  }

  private String getLRemarksRequiredYn() {
    return "N"; // stub
  }

  private long getEncounterId(String patientId, String specimenNo, String facilityId) {
    // Simulate a DB call that returns encounter id
    return 123456L; // stub
  }

  private Map<String, String> getEncounterDetails(String patientId, long encounterId, String facilityId) {
    // Simulate a DB call returning specialty code and patient class.
    Map<String, String> map = new HashMap<>();
    map.put("specialty_code", "SPEC01");
    map.put("patient_class", "CLS1");
    return map;
  }

  private void insertPRBarcodeScanDetails(String facilityId, String moduleId, String functionId, Object subFunctionId,
                                          String patientId, long encounterId, String specialtyCode, String patientClass, String orderId,
                                          Object orderLineNo, Object itemCode, Object batchId, Object unitNo, String specimenNo, String entryType,
                                          Date entryDateTime, String reasonCode, String remarks, String wsNo1, String facilityId1, String wsNo2,
                                          String facilityId2) {
    // Insert a record into PR_BARCODE_SCAN_DETAILS
  }

  private void commitForm() {
    // Commit transaction
  }

  private void insertSMSInterface() {
    // Call the method to insert SMS interface records
  }

  private String checkRLReports(String reportCode, String toPrintYn) {
    // Simulate checking RL reports and return report execution indicator.
    return "RS"; // stub (could return other values)
  }

  private void setAlertProperty(String alertType, String property, String message) {
    // Set alert properties (for example, update UI or log messages)
  }

  private int getAlButton() {
    // Return the button id or number for displaying message box
    return 0; // stub
  }

  private void erase(String fieldName) {
    // Erase a global field value
  }

  private void clearForm(String mode) {
    // Clear the form without validation (NO_VALIDATE)
  }

  private void doKey(String key) {
    // Simulate a key action (e.g., EXIT_FORM)
  }


  private void RL_SPEC_LOCK_DETAILS(String facilityId, String specimenNo, String patientId, Object someValue,
                                    String functionId, String user, String wsNo1, String wsNo2, String facilityId1, String wsNo3,
                                    String facilityId2, String mode) {
    // Handle specimen lock details update.
  }

  private void synchronize() {
    // Synchronize data (simulate the SYNCHRONIZE call)
  }

  private void executeTrigger(String triggerName) {
    // Execute a trigger by name.
  }

  private String getUser() {
    // Return the current user
    return "CURRENT_USER"; // stub
  }

  // Constant placeholders
  private static final String NO_HIDE = "NO_HIDE";
  private static final String ALERT_MESSAGE_TEXT = "ALERT_MESSAGE_TEXT";
  private static final String VISIBLE = "VISIBLE";
  private static final Object PROPERTY_FALSE = Boolean.FALSE;

  // Assume APP_CORE is a utility class already available in your project.
  private static class APP_CORE {
    public static void invokeFunction(String functionName, String mode, String parameterString, String callMode) {
      // Your implementation here
    }

    public static void displayMessageBox(int alButton, String messageRefId, String buttonText, Object arg1,
                                         Object arg2) {
      // Your implementation here
    }

  }


  /**
   *
   * PROCEDURE : GEN_CLINICAL_TEXT_SEQ_NUM
   * Assigns sequential serial numbers to each DetailBlk3DTO
   * if clinicalText and clinicalTextCode are not null.
   *
   * @param detailList the list of DetailBlk3DTO to process
   */
  public void generateClinicalTextSerialNumbers(List<ClinicalHistoryTabDTO> detailList) {
    log.debug("Entering generateClinicalTextSerialNumbers with {} records.", detailList != null ? detailList.size() : 0);

    if (detailList == null || detailList.isEmpty()) {
      log.error("Input detailList is null or empty in generateClinicalTextSerialNumbers.");
      throw new IllegalArgumentException("Detail list cannot be null or empty");
    }

    int serialNo = 1;

    for (ClinicalHistoryTabDTO dto : detailList) {
      if (dto.getClinicalText() != null && dto.getClinicalTextCode() != null) {
        dto.setSerialNo(serialNo);
        serialNo++;
      }
    }

    log.debug("Exiting generateClinicalTextSerialNumbers after assigning serial numbers.");
  }

  //	GET_RESULT_COMMENT_DESC
  public Map<String, String> getResultCommentDesc(String testCode, String resultCommentCode, String ndSectionCode,
                                                  String languageId) {
    Map<String, String> response = new HashMap<>();
    response.put("stat", Variables.N);

    try {
      List<Object[]> resultOpt = patientRbcPhenotypeRepository.getResultCommentDesc(testCode, resultCommentCode,
          ndSectionCode, languageId);
      if (!resultOpt.isEmpty()) {
        for (Object[] object : resultOpt) {
          String resultComment = object[0] != null ? object[0].toString() : null;
          String stat = object[1] != null ? object[1].toString() : Variables.N;
          response.put("resultComment", resultComment);
          response.put("stat", stat);
        }
      }
    } catch (NoResultException nre) {
      response.put("stat", Variables.N);
      log.info("No result found for testCode={}, resultCommentCode={}", testCode, resultCommentCode);
      throw new BusinessException(
          "No result found for testCode={" + testCode + "}, resultCommentCode={" + resultCommentCode + "}",
          testCode);
    } catch (Exception e) {
      log.error("Error in getResultCommentDesc", e);
      throw new BusinessException("SY0127", e.getMessage());
    }
    return response;
  }

  //ValidationAndReflexTestUnused methods

  private Map<String, String> abnormalPathReview(String vMode) {
    return null;
  }

  public void whenCheckboxChanged(String TechReview) {
    String lUserTechReviewYn;
    if (TechReview != null &&
        TechReview.equals(YesOrNoValue.YES.getValue())) {
      lUserTechReviewYn = YesOrNoValue.YES.getValue();
    } else {
      lUserTechReviewYn = YesOrNoValue.NO.getValue();
    }
        /*
        updateUserInputRecGroup("validate_tests_rg",
            viewReflexReviewHdr.getSpecimenNo(),
            viewReflexReviewHdr.getPatientId(),
            viewReflexReviewHdr.getGroupTestCode(),
            viewReflexReviewHdr.getTestCode(),
            viewReflexReviewHdr.getMarkedForTechReview(),
            viewReflexReviewHdr.getMarkedForPathReview(),
            lUserTechReviewYn,
            "N",
            "T");
         */
  }

  public void whenListChanged(String PathReview) {
    String lUserPathReviewYn;

    if (PathReview != null &&
        (PathReview.equals(Variables.A) ||
            PathReview.equals(YesOrNoValue.NO.getValue()))) {
      lUserPathReviewYn = YesOrNoValue.YES.getValue();
    } else {
      lUserPathReviewYn = YesOrNoValue.NO.getValue();
    }
        /*
        updateUserInputRecGroup("validate_tests_rg",
            viewReflexReviewHdr.getSpecimenNo(),
            viewReflexReviewHdr.getPatientId(),
            viewReflexReviewHdr.getGroupTestCode(),
            viewReflexReviewHdr.getTestCode(),
            viewReflexReviewHdr.getMarkedForTechReview(),
            viewReflexReviewHdr.getMarkedForPathReview(),
            "N",
            lUserPathReviewYn,
            "P");
         */
  }

  //UPDATE_RULE_VALIDATION_COUNT
  public void updateSpecimenRuleCount(String testCode, Integer specRuleCount, String facilityId) {
    log.info("Updating SPEC_RULE_COUNT for TestCode: {}, FacilityId: {}", testCode, facilityId);
    int updatedRows = specimenRuleValidationRepository.updateSpecimenRuleCount(testCode, specRuleCount, facilityId);

    if (updatedRows > 0) {
      log.info("Update successful for TestCode: {}, FacilityId: {}", testCode, facilityId);
    } else {
      log.warn("No records updated for TestCode: {}, FacilityId: {}", testCode, facilityId);
    }
  }

  public void whenButtonPressedForCloseButton(ValidationRequestDTO validationRequestDTO, List<ReflexTestsRgDTO> reflexTestsRgList, boolean alertBox, String callingFrom) throws IOException, InterruptedException, ParseException {
    int oldMsgLvl = 0;
    int vTotalCount = reflexTestsRgList.size();
    int lAlert = 0;
    if(vTotalCount > 0){
      if(alertBox){
        validationAndReflexTestsImpl.reflexTestBeforeRelease(validationRequestDTO, callingFrom);
        //setStatusHold();
        //commitForm();
      }
    }
  }

  //Procedure name: CALCULATE_FORMULA_STRING for 2nd level review
  public double calculateFormulaStringForReview(Map<String, Integer> testResultsMap, String formulaFunction, String userId) {
    String lString = formulaFunction;
    String lTestCode = null;
    int lTestResult = -1;
    String vRecName = "FORMULA";
    String lTestCodeB = null;
    int totalRowCount = recordGroupRedisService.fetchAllRecordRow(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate())).size();
    List<Map<String, Object>> formula = recordGroupRedisService.fetchAllRecordRow(vRecName, "Result",
        userId, String.valueOf(helperService.getCurrentDate()));
    if (totalRowCount != 0) {
      for (Map<String, Object> row : formula) {
        lTestCode = row.get("Test_code").toString();
        lTestCodeB = row.get("Test_code_b").toString();
        lTestResult = Integer.parseInt(row.get("Test_result").toString());
        if (lTestResult != -1) {
          lString = lString.replace(lTestCodeB, String.valueOf(lTestResult));
        }
      }
    }
    for (Map.Entry<String, Integer> entry : testResultsMap.entrySet()) {
      String keyWithBrackets = "[" + entry.getKey() + "]";
      formulaFunction = formulaFunction.replace(keyWithBrackets, String.valueOf(entry.getValue()));
    }
    return validationAndReflexTestsImpl.evaluateFormulaExpression(formulaFunction);
  }

  /**
   * Procedure : GET_TEST_DESC
   * Retrieves the long description and status for a given test code and language ID.
   * This method queries the repository to find the long description and status
   * corresponding to the provided test code and language ID. If the data is found,
   * it is returned in a map; otherwise, the map will contain null values.</p>
   *
   * @param vTestCode  the test code for which the description and status are to be retrieved
   * @param languageId the language identifier used to fetch the localized description
   * @return a map
   * @throws DataAccessException if an error occurs during database access
   */
  private Map<String, Object> getTestDesc(String vTestCode, String languageId) throws DataAccessException {
    log.debug("Entering getTestDesc with vTestCode: {} and languageId: {}", vTestCode, languageId);
    String vLongDesc = null;
    String vStat = null;
    Optional<Object[]> longDescAndStatus = rlTestCodeRepository.findLongDescAndStatus(vTestCode, languageId);
    if (longDescAndStatus.isPresent()) {
      Object[] result = longDescAndStatus.get();
      vLongDesc = result[0] != null ? result[0].toString() : null;
      vStat = result[1] != null ? result[1].toString() : null;
      log.debug("Fetched values from repository - vLongDesc: {}, vStat: {}", vLongDesc, vStat);
    }
    Map<String, Object> getTestDescMap = new HashMap<>();
    getTestDescMap.put("vLongDesc", vLongDesc);
    getTestDescMap.put("vStat", vStat);
    log.debug("Returning getTestDescMap: {}", getTestDescMap);
    return getTestDescMap;
  }

  /**
   * Updates numeric results for a list of investigation result DTOs in the RL_TEST_RESULT table.
   *
   * @param investigationResults List of investigation results to update.
   * @param specimenNo             The specimen number to match.
   * @param facilityId             The facility ID to match.
   */
  @Transactional
  public void updateNumericResultForValidate(List<InvestigationResultDTO> investigationResults, Long specimenNo, String facilityId) {
    if (investigationResults == null || investigationResults.isEmpty()) {
      log.debug("No investigation results provided for specimenNo: {} and facilityId: {}", specimenNo, facilityId);
      return;
    }

    for (InvestigationResultDTO dto : investigationResults) {
      log.debug("Updating result for testCode: {}, specimenNo: {}, facilityId: {}", dto.getTestCode(), specimenNo, facilityId);

      rlTestResultRepository.updateNumericResultForValidate(
          dto.getNumericResult(),
          dto.getNumericPrefix(),
          specimenNo,
          facilityId,
          dto.getTestCode(),
          dto.getResultCommentCode1(),
          dto.getResultCommentDesc1()
      );
    }
  }


  /**
   * PRE-QUERY Detail blk
   */
  private void preQueryDetailBlk_reflextTests(String userId) {
    recordGroupRedisService.createRecordGroup("FUNCTION", "Result_reflex_tests", userId,
        String.valueOf(helperService.getCurrentDate()));
    recordGroupRedisService.createRecordGroup("FUN1", "Result_reflex_tests", userId,
        String.valueOf(helperService.getCurrentDate()));
    recordGroupRedisService.createRecordGroup("DERIVE", "Result_reflex_tests", userId,
        String.valueOf(helperService.getCurrentDate()));
    recordGroupRedisService.createRecordGroup("DERIVE1", "Result_reflex_tests", userId,
        String.valueOf(helperService.getCurrentDate()));
  }

  /**
   * Procedure Used GET_RULE_DESC for First Level Review
   * <p>
   * by querying the {@code RL_RULE_LANG_VW} view using the provided rule code and language ID.
   * If no result is found or an exception occurs, the method sets the status to {@code "N"} and the description to {@code null}.
   * </p>
   *
   * @param vRuleCode  the rule code to look up
   * @param languageId the language ID for localization
   * @return a map containing:
   * <ul>
   *     <li>{@code "vRuleDesc"} – the localized rule description (nullable)</li>
   *     <li>{@code "vStat"} – the status value, or {@code "N"} if not found or in case of an error</li>
   * </ul>
   */
  public Map<String, String> flGetRuleDesc(String vRuleCode, String languageId) {
    String vRuleDesc = null;
    String vStat = null;

    Map<String, String> ruleDescAndStatus = new HashMap<>();

    Object[] result = rlRuleLangRepository.getLongDescAndStatusByRuleCodeAndLanguageId(vRuleCode, languageId);
    if (result != null && result.length == 2) {
      vRuleDesc = (String) result[0];
      vStat = (String) result[1];
    } else {
      vStat = Variables.N;
    }
    ruleDescAndStatus.put("vRuleDesc", vRuleDesc);
    ruleDescAndStatus.put("vStat", vStat);
    return ruleDescAndStatus;
  }


  //ResultEntryServiceImpl
  /**
   * Retrieves and checks the status of a user's work group for a specific section in a facility.
   *
   * PROCEDURE NAME: CHECK_WORKGROUP (RLKUPSPC)
   * <p>
   * This method queries the repository to get the {@link WorkGroupStatusDto} containing the
   * work group code and its status. If the result is {@code null} or the work group code is missing,
   * it returns {@code Variables.N} to indicate that the work group is not found.
   * Otherwise, it returns the status of the work group (e.g., "A", "S", etc.).
   * </p>
   *
   * @param facilityId     the ID of the operating facility
   * @param userId         the ID of the user
   * @param workGroupCode  the code of the work group to validate
   * @param sectionCode    the section code to which the work group belongs
   * @return the status of the work group, or {@code Variables.N} if not found
   */
  private String checkWorkGroup(String facilityId, String userId, String workGroupCode, String sectionCode) {
    WorkGroupStatusDto workGroupStatus = rlUserWorkGroupsRepository.findWorkGroupStatus(facilityId, userId, workGroupCode, sectionCode);

    if (workGroupStatus == null || workGroupStatus.getOutstWorkGroupCode() == null) {
      return Variables.N;
    }
    return workGroupStatus.getStatus();
  }

  //ResultEntryServiceImpl
  /**
   * Procedure GET_INTERFACE_FLAGS
   * Retrieves and sets the interface flags and related parameters for a given facility ID.
   * The method fetches operational module data, retrieves configuration parameters from
   * the repository, and returns an updated {@link InterfaceFlagsDTO} with various flags and values.
   *
   * @param inputDTO The input {@link InterfaceFlagsDTO} object. If null, a new object is created.
   * @param facilityId The facility ID for which the interface flags and parameters are to be retrieved.
   * @return The updated {@link InterfaceFlagsDTO} containing interface flags and configuration parameters.
   * @throws RuntimeException If required configuration parameters (RL_PARAM) are not set up or there is a failure during retrieval.
   */
  public InterfaceFlagsDTO getInterfaceFlags(InterfaceFlagsDTO inputDTO, String facilityId) {
    InterfaceFlagsDTO flags;
    if (inputDTO != null) {
      flags = inputDTO;
    } else {
      flags = new InterfaceFlagsDTO();
    }
    String operationalModules = resultEntryService.getOperationalModules(facilityId);
    String bdOperationalYn = null;
    String btOperationalYn = null;

    flags.setOrYn((operationalModules != null && operationalModules.contains("OR|")) ? "Y" : "N");
    bdOperationalYn = (operationalModules != null && operationalModules.contains("BD|")) ? "Y" : "N";
    btOperationalYn = (operationalModules != null && operationalModules.contains("BT|")) ? "Y" : "N";

    Map<String, Object> rlParamData = rlParamRepository.getRlParamData();
    if (rlParamData == null || rlParamData.isEmpty()) {
      throw new RuntimeException("RL_PARAM is not set up.");
    }
    flags.setLValueInd((String) rlParamData.getOrDefault("low_value_ind", null));
    flags.setHValueInd((String) rlParamData.getOrDefault("high_value_ind", null));
    flags.setVXmatchTest((String) rlParamData.getOrDefault("xmatch_test_code", null));
    flags.setVSpecimenLength((Integer) rlParamData.get("specimenLength"));

    try {
      RlParamForFacility facilityParams = rlParamForFacilityRepository.getParamsByFacilityId(facilityId);
      if (facilityParams != null) {
        flags.setBlYn(facilityParams.getBlInterfaceYn());
        // Set mirror values for suspension and non-performance tests
        String ndSuspTestYn = facilityParams.getReflexSuspTestYn();
        String ndNonPerformTestYn = facilityParams.getReflexNonPerfmTestYn();
        String perfPhysInFolioYn = facilityParams.getPerfPhysInFolioYn();
      } else {
        flags.setBlYn("N");
      }
    } catch (Exception e) {
      flags.setBlYn("N");
    }
    return flags;
  }

  //ResultEntryServiceImpl
  /**
   * procedure GET_SPECIMEN_FROM_CATEGORY
   * Retrieves the specimen number based on category parameters.
   *
   * @param categoryNumber the category number (required, not blank)
   * @param categoryYear   the category year (required, not blank)
   * @param categoryCode   the category code (required, not blank)
   * @param facilityId     the facility ID (required, not blank)
   * @return the specimen number if found, otherwise null
   * @throws Exception if any required parameter is invalid
   */
  public Long getSpecimenFromCategory(String categoryNumber,
                                      String categoryYear,
                                      String categoryCode,
                                      String facilityId) {
    try {
      if (!isValid(categoryNumber) || !isValid(categoryYear) || !isValid(categoryCode) || !isValid(facilityId)) {
        throw new BusinessException("400", "All category fields and facility ID must be provided");
      }
      return rlRequestHeaderRepository
              .findSpecimenNoByCategory(categoryNumber, categoryYear, categoryCode, facilityId)
              .orElseThrow(() -> new BusinessException("404", "Specimen not found for given inputs"));

    } catch (BusinessException ex) {
      log.warn("BusinessException in getSpecimenFromCategory: {}", ex.getExceptionMessage());
      throw ex;
    } catch (Exception ex) {
      log.error("Unexpected error while retrieving specimen number", ex);
      throw new BusinessException("500", "Internal server error while fetching specimen number");
    }
  }

  private boolean isValid(String value) {
    return value != null && !value.trim().isEmpty();
  }

  /**
   *
   *Procedure GET_CATEGORY
   * Retrieves the category information based on the provided specimen number and facility ID.
   *
   * This method constructs a category string composed of category code, year, and number
   * based on the result of a query to the repository.
   *
   * @param specimenNo The specimen number for which the category information is to be fetched.
   * @param facilityId The facility ID where the specimen belongs.
   * @return A string representing the category in the format "categoryCode/categoryYear/categoryNumber" or empty space if not found or an error occurs.
   * @throws BusinessException If an error occurs while fetching category details.
   */
  //ResultEntryServiceImpl
  public String getCategory(String specimenNo, String facilityId) {
    String category = " ";  // Default to empty space as per the PL/SQL procedure behavior
    String categoryCode = null;
    String categoryYear = null;
    String categoryNumber = null;

    if(!isValid(specimenNo) && !isValid(facilityId)){
      throw new BusinessException("400","field cannot be null or empty.");
    }

    try {
      Object[] result = rlRequestHeaderRepository.findCategoryBySpecimenNo(specimenNo, facilityId);

      if (result != null && result.length > 0) {
        categoryCode = (String) result[0];
        categoryYear = (String) result[1];
        categoryNumber = (String) result[2];
      }

      if (categoryCode != null) {
        category = categoryCode;
      }
      if (category != null && categoryYear != null) {
        category = category + "/" + categoryYear;
      } else if (categoryYear != null) {
        category = categoryYear;
      }

      if (category != null && categoryNumber != null) {
        category = category + "/" + categoryNumber;
      } else if (categoryNumber != null) {
        category = categoryNumber;
      }

    } catch (Exception e) {
      category = " ";
      log.error("Error occurred while retrieving category for specimenNo: {} and facilityId: {}", specimenNo, facilityId, e);
      throw new BusinessException("400","An error occurred while retrieving the category details.");  // Re-throw as BusinessException
    }
    return category;
  }

  //ResultEntryServiceImpl
  /**
   * Checks if the given user (notifyTo) is eligible to be notified in the specified language.
   *
   * <p>This method checks for the existence of a user in the {@code SmApplUserLangVw} view with
   * the effective status 'E'. If the user is found and has status 'E', returns 'Y'. Otherwise,
   * returns the actual effective status or 'N' if not found.</p>
   * procedure name : CHECK_NOTIFY_INFORM_TO
   * @param notifyTo   the user ID to notify
   * @param languageId the language ID to check for the user
   * @return 'Y' if the user is active and eligible for notification, otherwise 'N' or actual status
   * @throws DataAccessException if a data access error occurs
   */
  public String checkNotifyInformTo(String notifyTo, String languageId) throws DataAccessException {
    log.debug("Checking notification eligibility for userId: {}, languageId: {}", notifyTo, languageId);

    String mstat = Variables.N;

    Optional<SmApplUserLangVw> userOpt = smApplUserLangVwRepository
            .findByApplUserIdAndLanguageId(notifyTo, languageId);

    if (userOpt.isPresent()) {
      String effStatus = userOpt.get().getEffStatus();
      log.debug("User found with effStatus: {}", effStatus);

      if (Variables.E.equalsIgnoreCase(effStatus)) {
        mstat = Variables.Y;
        log.info("User {} is eligible for notification.", notifyTo);
      } else {
        mstat = effStatus;
        log.info("User {} is not eligible (status: {}).", notifyTo, effStatus);
      }
    } else {
      log.warn("User {} not found for language {}", notifyTo, languageId);
      mstat = Variables.N;
    }

    log.debug("Final notification status for user {}: {}", notifyTo, mstat);
    return mstat;
  }

  //ResultEntryServiceImpl
  /**
   * Retrieves the notification text, short description, and status for the given notify code, section code, and language.
   *
   * <p>This method queries the `RlResultNotifyCodeLangVw` view to fetch the matching record based on the inputs.
   * If a matching record is found, its details are returned in a map. If not found, a map with status 'N' is returned.</p>
   * procedure name : GET_NOTIFY_TEXT
   * @param notifyTextCode the result notification code
   * @param sectionCode    the section code
   * @param languageId     the language ID
   * @return a map containing keys: "notifyText", "shortDesc", "status" or "STATUS"='N' if no match found
   * @throws DataAccessException in case of database access issues
   */
  public Map<String, Object> getNotifyText(String notifyTextCode, String sectionCode, String languageId)
          throws DataAccessException {

    log.debug("Fetching notify text for notifyTextCode: {}, sectionCode: {}, languageId: {}",
            notifyTextCode, sectionCode, languageId);

    Map<String, Object> result = new HashMap<>();

    Optional<RlResultNotifyCodeLangVw> optional = rlResultNotifyCodeLangVwRepository
            .findBySectionCodeAndResultNotifyCodeAndLanguageId(sectionCode, notifyTextCode, languageId);

    if (optional.isPresent()) {
      RlResultNotifyCodeLangVw notifyRecord = optional.get();
      result.put("notifyText", notifyRecord.getNotifyText());
      result.put("shortDesc", notifyRecord.getShortDesc());
      result.put("status", notifyRecord.getStatus());

      log.debug("Notify record found: notifyText={}, shortDesc={}, status={}",
              notifyRecord.getNotifyText(), notifyRecord.getShortDesc(), notifyRecord.getStatus());
    } else {
      result.put("STATUS", Variables.N);
      log.debug("No notify record found. Returning status=N");
    }

    return result;
  }

  //ResultEntryServiceImpl
  /**
   * Checks whether a user is eligible to receive notifications based on their user ID, facility ID, and language ID.
   *
   * <p>This method queries the SY_USER_LANG_VW view through the repository. If a valid user record exists
   * (i.e., count > 0), it returns 'Y' (Yes); otherwise, it returns 'N' (No).</p>
   * procedure name : CHECK_NOTIFY_USER
   * @param notifyTo   the user ID to check
   * @param facilityId the facility ID to filter the user
   * @param languageId the language ID to filter the user
   * @return "Y" if a valid user exists for notification, "N" otherwise
   */
  public String checkNotifyUser(String notifyTo, String facilityId, String languageId) {
    log.debug("Checking notify eligibility for notifyTo: {}, facilityId: {}, languageId: {}",
            notifyTo, facilityId, languageId);

    int count = syUserLangVwRepository.countValidNotifyUsers(notifyTo, facilityId, languageId);

    String result = count > 0 ? Variables.Y : Variables.N;
    log.debug("Notify check result for user {}: {}", notifyTo, result);

    return result;
  }

  //ResultEntryServiceImpl
  /**
   * Check if the given antibody code exists.
   * CHECK_FOR_ANTIBIDY
   * @param resultCommentCode the antibody code to check
   * @return 'Y' if exists, 'N' otherwise
   */
  public String checkForAntibody(String resultCommentCode) {
    long count = resultEntryRepository.countByAntibodyCode(resultCommentCode);

    if (count == 0) {
      return "N";
    } else {
      return "Y";
    }
  }

  //ResultEntryServiceImpl
  private double calcNumericResult(String numericResultYn, String numericPrefix, Double numericResult, int noOfDecimals, int significantDigit) {
    double finalResult = 0.0;
    if ("Y".equalsIgnoreCase(numericResultYn)) {
      if (numericPrefix != null && numericResult != null) {

        double nNumericResult = 0.0;
        double cNumericResult = 0.0;

        switch (numericPrefix) {
          case "+":
            nNumericResult = numericResult * 1;
            cNumericResult = nNumericResult;
            break;
          case "-":
            nNumericResult = numericResult;
            cNumericResult = numericResult * -1;
            break;
          case ">":
            nNumericResult = numericResult;
            cNumericResult = numericResult + 1;
            break;
          case "<":
            nNumericResult = numericResult;
            cNumericResult = numericResult - 1;
            break;
          default:
            nNumericResult = numericResult; // Default case
            cNumericResult = numericResult;
            break;
        }
        finalResult = nNumericResult;
        // Handling decimal precision & significant digits
        if (noOfDecimals != 0 || significantDigit != 0) {
          Map<String, Object> significantDecimalDigits = resultEntryService.checkSignificantDecimalDigits(nNumericResult,
                  noOfDecimals, significantDigit);

          Object finalResultObj = significantDecimalDigits.get("finalResult");
          if (finalResultObj instanceof Number) {
            finalResult = ((Number) finalResultObj).doubleValue();
          } else if (finalResultObj instanceof String) {
            finalResult = Double.parseDouble((String) finalResultObj);
          }
          boolean significantDigitsApplied = Boolean.parseBoolean(
                  String.valueOf(significantDecimalDigits.get("significantDigitsApplied")));

        }
        String getLeadingZeros = resultEntryService.getLeadingZeros(numericResult);
      }
    }
    return finalResult;
  }

  //ResultEntryServiceImpl
  /**
   * Determines and sets the MDRO (Multi-Drug Resistant Organism) indicator flags for up to four result comment codes.
   * <p>
   * For each non-null result comment code in the {@link RlTestResultDTO}, this method queries the
   * {@code allowableCommentCodeRepository} to find whether the code corresponds to an MDRO.
   * If a match is found, the corresponding `NdMdroYn` field in the DTO is set to the returned value.
   * If no match is found, the field is set to {@code "N"} by default.
   * </p>
   *
   * @param dto The {@link RlTestResultDTO} object that contains result comment codes and will be updated
   *            with MDRO indicators (`NdMdroYn1` to `NdMdroYn4`).
   */

  private void getMdroYn(RlTestResultDTO dto) {
    if (dto.getResultCommentCode1() != null) {
      String mdroYn = allowableCommentCodeRepository
              .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode1(), dto.getTestCode());
      dto.setNdMdroYn1(mdroYn != null ? mdroYn : "N");
    }
    if (dto.getResultCommentCode2() != null) {
      String mdroYn = allowableCommentCodeRepository
              .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode2(), dto.getTestCode());
      dto.setNdMdroYn2(mdroYn != null ? mdroYn : "N");
    }
    if (dto.getResultCommentCode3() != null) {
      String mdroYn = allowableCommentCodeRepository
              .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode3(), dto.getTestCode());
      dto.setNdMdroYn3(mdroYn != null ? mdroYn : "N");
    }
    if (dto.getResultCommentCode4() != null) {
      String mdroYn = allowableCommentCodeRepository
              .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode4(), dto.getTestCode());
      dto.setNdMdroYn4(mdroYn != null ? mdroYn : "N");
    }
  }

  //ResultEntryServiceImpl
  /**
   * Procedure : GET_TEST_CODE_DESC
   * Retrieves and processes test code details for a given test code, specimen, language, and facility.
   *
   * @param testCode    The test code to look up
   * @param specimenNo  The specimen number associated with the test
   * @param languageId  The language identifier for localization
   * @param facilityId  The facility identifier
   * @return "Y" if the operation is successful, "N" if an error occurs
   * @throws IOException              If an I/O error occurs during the operation
   * @throws InterruptedException     If the operation is interrupted
   * @throws BusinessException        If no data is found for the given parameters
   */
  private Map<String,Object> flGetTestCodeDesc(String testCode,String specimenNo, String languageId,String facilityId)throws IOException, InterruptedException{
    String mtableName = "RL_TEST_CODE";
    String testUnits=null;
    String vStat = "Y";
    Map<String, Object> testCodeDetails;
    try {
      String longDesc= rlTestCodeRepository.findLongDescByTestCodeAndLanguage(testCode,languageId);
      testCodeDetails= new HashMap<>(rlTestCodeRepository.findTestCodeDetails(testCode));
      if (testCodeDetails != null) {
        testUnits = testCodeDetails.get("TESTUNITS")!=null?testCodeDetails.get("TESTUNITS").toString():null;
        String shortDesc = resultEntryRepository.findShortDescByUomCode(testUnits);
        if (shortDesc != null) {
          testUnits = testCodeDetails.get("TESTUNITS")!=null?testCodeDetails.get("TESTUNITS").toString():null;
        }
      }
      int intervalSeqNo = 1;
      String testMethodCode = rlReferredTestCodeRepository.flFindTestMethodCode(testCode, facilityId);
      String intervalTestYn = rlIntervalTestSpecimensRepository.checkIntervalSpecimen(specimenNo, facilityId,testCode);
      testCodeDetails.put("testMethodCode", testMethodCode);
    } catch (EmptyResultDataAccessException e) {
      log.error("No data found for patientId: {}", specimenNo, e);
      vStat = "N";
      throw new BusinessException(ErrorCodes.ERROR_SY0127, ErrorCodes.ERROR_SY0127 + "- "
              + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
    }

    return testCodeDetails;
  }

  // ResultEntryServiceImpl
  /**
   * Procedure : GET_GROUP_TEST_DESC
   * Retrieves the description and status for a given group test code and language ID.
   * @param groupTestCode The test code to look up. Must not be null or empty.
   * @param languageId The language identifier for the description. Must not be null or empty.
   *
   * @return A Map containing two entries:
   *         - "vStat": Status of the operation ("Y" for success, "N" for failure)
   *         - "vLongDesc": The long description of the test code, or null if not found
   *
   * @throws ResourceNotFoundException If no test is found for the given group test code
   */
  private Map<String, String> flGetGroupTestDesc(String groupTestCode,String languageId) {
    log.debug("Retrieving test description for group test code: {}, languageId: {}", groupTestCode, languageId);


    Map<String, String> result = new HashMap<>();
    result.put("vStat", "N");
    result.put("vLongDesc", null);

    if (groupTestCode == null || groupTestCode.trim().isEmpty()||languageId == null || languageId.trim().isEmpty()) {
      log.warn("Invalid group test code provided");
      return result;
    }
    Object[] data = rlTestCodeRepository.findGroupTestDescription(groupTestCode,languageId);
    if (data == null || data.length < 2) {
      throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"No test found for group test code: ");
    }
    else{
      result.put("vLongDesc", (String) data[0]);
      result.put("vStat", "Y");
    }
    return result;
  }

  /**
   * PROCEDURE GET_ORD_FACILITY_FOR_PRVRSLT
   * Retrieves the name of the ordered facility for a given patient's previous result.
   * <p>
   * This method queries the {@code RL_REQUEST_HEADER} table to determine the facility ID
   * using the NVL logic (ordered facility ID or fallback to operating facility ID),
   * and then fetches the facility name from {@code SY_ACC_ENTITY_LANG_VW} based on language.
   * </p>
   *
   * @param patientId            the ID of the patient
   * @param specimenNo           the specimen number associated with the request
   * @param operatingFacilityId  the operating facility ID used as fallback
   * @param languageId           the language ID used to localize the facility name
   * @return the name of the facility from which the previous result was ordered
   * @throws BusinessException if no facility ID or facility name is found
   */
  public String getOrderedFacilityNameForPreviousResult(String patientId, String specimenNo,
                                                        String operatingFacilityId, String languageId) {

    String facilityId = resultEntryRepository.findOrderedOrOperatingFacilityId(
            patientId, specimenNo, operatingFacilityId
    );

    if (facilityId == null || facilityId.isBlank()) {
      log.error("Facility ID not found for patientId: {}, specimenNo: {}, operatingFacilityId: {}",
              patientId, specimenNo, operatingFacilityId);
      throw new BusinessException(
              ErrorCodes.ERROR_RL7125,
              ErrorCodes.ERROR_RL7125 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7125, languageId)
      );
    }

    String orderingFacility = resultEntryRepository.findAccEntityNameByIdAndLanguage(facilityId, languageId);

    if (orderingFacility == null || orderingFacility.isBlank()) {
      log.error("Ordering facility name not found for facilityId: {}", facilityId);
      throw new BusinessException(
              ErrorCodes.ERROR_RL7125,
              ErrorCodes.ERROR_RL7125 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7125, languageId)
      );
    }

    return orderingFacility;
  }

  //service -- ResultEntryServiceImpl
  public String uploadImage(String specimenNo, String languageId, String testCode, String userId, MultipartFile file)
          throws IOException {
    log.info("Starting image upload process for userId: {}, specimenNo: {}", userId, specimenNo);

    try {
      String fileExtension = getFileExtension(file);
      log.info("File extension: {}", fileExtension);

      validateFile(fileExtension, file);

      String formattedDate = new SimpleDateFormat(FILE_UPLOAD_DATE_FORMAT).format(new Date());
      String storagePath = localStoragePath;

      log.info("Storage path from properties: {}", storagePath);

      // Create storage directory if it doesn't exist
      File storageDir = new File(storagePath);
      if (!storageDir.exists()) {
        log.info("Storage directory does not exist, attempting to create it: {}", storagePath);
        boolean created = storageDir.mkdirs();
        if (!created) {
          log.error("Failed to create directory: {}", storagePath);
          throw new IOException("Failed to create directory: " + storagePath);
        }
        log.info("Successfully created storage directory: {}", storagePath);
      } else {
        log.info("Storage directory exists: {}", storagePath);
      }

      // Check if storage directory is writable
      if (!storageDir.canWrite()) {
        log.error("Storage directory is not writable: {}", storagePath);
        throw new IOException("Storage directory is not writable: " + storagePath);
      }

      StringBuilder baseFileName = new StringBuilder();
      baseFileName.append(storagePath).append(File.separator).append(userId).append("_").append(specimenNo).append("_")
              .append(languageId).append("_").append(formattedDate).append("_").append(testCode).append("_")
              .append(file.getOriginalFilename());
      String finalFileName = baseFileName.toString();
      log.info("Base file name constructed: {}", finalFileName);

      int version = getNextVersionNumber(finalFileName, fileExtension);
      log.info("Version number for file: {}", version);

      StringBuilder filePath = new StringBuilder();
      filePath.append(baseFileName).append("_v").append(version).append(".").append(fileExtension);

      String finalFilePath = filePath.toString();
      log.info("Final file path: {}", finalFilePath);

      File destinationFile = new File(finalFilePath);

      // Ensure parent directory exists
      File parentDir = destinationFile.getParentFile();
      if (!parentDir.exists()) {
        log.info("Parent directory does not exist, creating: {}", parentDir.getAbsolutePath());
        boolean created = parentDir.mkdirs();
        if (!created) {
          log.error("Failed to create parent directory: {}", parentDir.getAbsolutePath());
          throw new IOException("Failed to create parent directory: " + parentDir.getAbsolutePath());
        }
      }

      try {
        log.info("Attempting to transfer file to: {}", destinationFile.getAbsolutePath());
        file.transferTo(destinationFile);
        log.info("File transfer successful");
      } catch (IOException e) {
        log.error("IOException during file transfer: {}", e.getMessage(), e);
        throw new IOException("Failed to transfer file: " + e.getMessage(), e);
      } catch (IllegalStateException e) {
        log.error("IllegalStateException during file transfer: {}", e.getMessage(), e);
        throw new IOException("MultipartFile has already been moved: " + e.getMessage(), e);
      } catch (Exception e) {
        log.error("Unexpected error during file transfer: {}", e.getMessage(), e);
        throw new IOException("Unexpected error during file upload: " + e.getMessage(), e);
      }

      log.info("Image upload process completed successfully");
      return "Image uploaded successfully at: " + filePath;
    } catch (Exception e) {
      log.error("Error in uploadImage method: {}", e.getMessage(), e);
      throw new IOException("Failed to upload image: " + e.getMessage(), e);
    }
  }

  private void validateFile(String contentType, MultipartFile file) {
    contentType = "image" + "/" + contentType;
    if (contentType == null || !ALLOWED_FILE_TYPES.contains(contentType)) {
      throw new IllegalArgumentException("Allowed file formats are '.JPG', '.JPEG', '.PNG', '.SVG'");
    }

    // Check file size
    if (file.getSize() > MAX_FILE_SIZE) {
      throw new IllegalArgumentException("Maximum size allowed is 3MB");
    }
  }

  private String getFileExtension(MultipartFile file) {
    String fileName = file.getOriginalFilename();
    return (fileName != null && fileName.contains(".")) ? fileName.substring(fileName.lastIndexOf(".") + 1) : "";
  }

  private int getNextVersionNumber(String baseFileName, String fileExtension) {
    int version = 1;
    File file;

    do {
      file = new File(String.format("%s_v%d.%s", baseFileName, version, fileExtension));
      version++;
    } while (file.exists());

    return version - 1;
  }

  //ResultEntryServiceImpl

  public List<FileMetadata> getImages(String userId, String specimenNo, String languageId) throws IOException {

    List<File> matchingFilesList = new ArrayList<>();
    String testCode = null;
    String extractedImage = null;
    File folder = new File(localStoragePath);
    File[] files = folder.listFiles();
    if (files != null) {
      for (File file : files) {
        String fileName = file.getName();
        String[] parts = fileName.split("_");

        if (parts.length > 4) {
          String fileUserId = parts[0];
          String fileSpecimenNo = parts[1];
          String fileLanguageId = parts[2];

          if (fileUserId.equals(userId) && fileSpecimenNo.equals(specimenNo)
                  && fileLanguageId.equals(languageId)) {
            matchingFilesList.add(file);
          }
        }
      }
    }
    if (matchingFilesList.isEmpty()) {
      throw new IOException("No files found for the specified test code.");
    }
    List<FileMetadata> fileMetadataList = new ArrayList<>();
    for (File file : matchingFilesList) {
      String fileName = file.getName();
      Pattern pattern = Pattern.compile("_([a-zA-Z0-9]+)_([a-zA-Z0-9]+\\.(png|jpg|jpeg|svg))");
      Matcher matcher = pattern.matcher(fileName);

      if (matcher.find()) {

        testCode = matcher.group(1);
        extractedImage = matcher.group(2);
      } else {
        return fileMetadataList;
      }
      String contentType = determineContentType(file);
      String fileUrl = localStoragePath + "/" + fileName;

      FileMetadata metadata = new FileMetadata(extractedImage, fileUrl, contentType, testCode);
      fileMetadataList.add(metadata);
    }
    return fileMetadataList;
  }

  public String determineContentType(File file) throws IOException {
    String fileName = file.getName();
    String fileExtension = fileName != null ? fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase() : "";

    switch (fileExtension) {
      case "jpg":
        return "image/jpg";
      case "jpeg":
        return "image/jpeg";
      case "png":
        return "image/png";
      case "svg":
        return "image/svg+xml";
      default:
        throw new IOException("Unsupported file type: " + fileExtension);
    }
  }

  //ResultEntryServiceImpl
  public String deleteImage(String userId, String imageName) throws IOException {
    Path filePath = Path.of(localStoragePath, imageName);
    File file = filePath.toFile();
    if (!file.exists()) {
      throw new IOException("File not found: " + imageName);
    }

    if (!imageName.startsWith(userId + "_")) {
      throw new SecurityException("Unauthorized deletion attempt: The file does not belong to the user.");
    }
    Files.delete(filePath);
    log.info("Deleted file: {}", imageName);
    return "File deleted successfully: " + imageName;
  }

  //ResultEntryServiceImpl
  private static LocalDate convertToGregDate(String inputDate, String locale, String dateFormat)
          throws DateTimeParseException {
    dateFormat = ObjectUtils.isEmpty(dateFormat) ? DEFAULT_DATE_FORMAT : dateFormat;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);

    if ("th".equalsIgnoreCase(locale)) {
      LocalDate thaiDate = LocalDate.parse(inputDate, formatter);
      int buddhaYear = thaiDate.getYear();
      int gregorianYear = buddhaYear - 543;
      return LocalDate.of(gregorianYear, thaiDate.getMonth(), thaiDate.getDayOfMonth());
    } else {
      return LocalDate.parse(inputDate, formatter);
    }
  }

  //ResultEntryServiceImpl
  private Map<String, Map<String, String>> processPreviousSpecimens(String patientId, String specimenNo,
                                                                    String facilityId, String sectionCode, LocalDateTime specimenRegisteredDate,
                                                                    List<PreviousSpecimenDetailsDTO> previousSpecimenDetailsList) throws IOException, InterruptedException {

    List<Map<String, String>> previousDate = resultEntryService.getPreviousSpecimenDates(patientId, specimenNo, facilityId,
            sectionCode, specimenRegisteredDate);
    Map<String, Map<String, String>> previousResultsMap = new LinkedHashMap<>();
    String firstKey;
    String firstKeyDate;
    if (!previousDate.isEmpty()) {
      firstKey = previousDate.get(0).keySet().iterator().next();
      firstKeyDate = previousDate.get(0).get(firstKey);

      List<Map<String, Object>> displayPrevResult = resultEntryService.displayPrevResult(firstKey);
      displayPrevResult.forEach(previousResult -> previousResult.forEach(
              (key, value) -> previousResultsMap.put(key, objectMapper.convertValue(value, new TypeReference<>() {
              }))));

      for (int i = 1; i < previousDate.size(); i++) {
        Map<String, String> dates = previousDate.get(i);
        PreviousSpecimenDetailsDTO previousDetails = new PreviousSpecimenDetailsDTO();
        String prevSpec = dates.keySet().iterator().next();
        Object prevSpecDate = dates.get(prevSpec);
        previousDetails.setPreviousSpecimen(prevSpec);
        previousDetails.setPreviousSpecimenRegisteredDate(prevSpecDate);
        previousSpecimenDetailsList.add(previousDetails);
      }
    }else {
      firstKey = null;
      firstKeyDate = null;
    }
    return previousResultsMap;
  }

  //ResultEntryServiceImpl
  private Map<String, String> getTestResultStatuses() {
    List<Object[]> statuses = rlTestResultRepository.fetchTestResultStatuses();
    Map<String, String> statusMap = new HashMap<>();
    if (!statuses.isEmpty()) {
      Object[] statusRow = statuses.get(0);
      int index = 0;
      for (StatusType status : StatusType.values()) {
        statusMap.put(status.name(), String.valueOf(statusRow[index++]));
      }
    }
    return statusMap;
  }

  public UserDeptResponse getUserDeptModifyResult(String facilityId, String userId, String sectionCode) {
    Optional<UserDepartment> userDept = userDepartmentRepository
            .findById_OperatingFacilityIdAndId_UserIdAndId_SectionCode(facilityId, userId, sectionCode);

    UserDeptResponse response = new UserDeptResponse();
    if (userDept.isPresent()) {
      response.setModifyResultYn(
              userDept.get().getModifyResultYn() != null ? userDept.get().getModifyResultYn() : "N");
      response.setPrintDraftReportYn(
              userDept.get().getPrintDraftReportYn() != null ? userDept.get().getPrintDraftReportYn() : "N");
    } else {
      response.setModifyResultYn("N");
      response.setPrintDraftReportYn("N");
    }
    return response;
  }

  /**
   * procedures: CHECK_SAT_BLOCK_STATUS_NULL Need some clarification
   */
  private String checkStatBlockStatusNull(String matSatNullYn, String facilityId, String languageId,
                                          String testCode) {
    String vStat = resultEntryService.postQuerySnomdBlock(matSatNullYn, matSatNullYn, matSatNullYn, matSatNullYn, facilityId,
            languageId);
    if ("Y".equals(vStat)) {
      matSatNullYn = "N";
    }
    Map<String, String> result = resultEntryService.postQueryTextBlock(vStat, testCode, languageId, vStat, facilityId);
    vStat = result.get(VSTAT);
    if ("Y".equals(vStat)) {
      matSatNullYn = "N";
    }
    vStat = resultEntryService.postQueryForOgsmBlock(facilityId, vStat, languageId);
    if ("Y".equals(vStat)) {
      matSatNullYn = "N";
    }
    return matSatNullYn;
  }


}
