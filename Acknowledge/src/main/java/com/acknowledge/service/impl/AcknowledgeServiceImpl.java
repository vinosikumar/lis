package com.acknowledge.service.impl;

import com.acknowledge.client.ApiService;
import com.acknowledge.config.ApiEndpoints;
import com.acknowledge.constant.Variables;
import com.acknowledge.dto.*;
import com.acknowledge.enums.LocationAccessTypes;
import com.acknowledge.enums.YesOrNoValue;
import com.acknowledge.exception.BusinessException;
import com.acknowledge.exception.ErrorCodes;
import com.acknowledge.exception.InvalidSpecimenException;
import com.acknowledge.exception.SpecimenNotFoundException;
import com.acknowledge.exception.ErrorKeyWord;
import com.acknowledge.model.*;
import com.acknowledge.model.compositekeys.RlTestResultId;
import com.acknowledge.repository.*;
import com.acknowledge.service.AcknowledgeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.weaver.ast.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AcknowledgeServiceImpl implements AcknowledgeService {

  private final RlReticRefHdrRepository rlReticRefHdrRepository;
  private final RlReticResultHdrRepository rlReticResultHdrRepository;
  private final RlDiffRefHdrRepository rlDiffRefHdrRepository;
  private final RlDiffResultHdrRepository rlDiffResultHdrRepository;
  private final SectionDetailRepository sectionDetailRepository;
  private final SmMessageRepository smMessageRepository;
  private final RlSectionCtlRepository rlSectionCtlRepository;
  private final ApiService apiService;
  private final ObjectMapper objectMapper;
  private final RlRequestHeaderRepository rlRequestHeaderRepository;
  private final SmFunctionControlRepository smFunctionControlRepository;
  private final OrderHistoryRepository orderHistoryRepository;
  private final RlRequestDetailRepository rlRequestDetailRepository;
  private final TestCodeRepository testCodeRepository;
  private final RlTestDetailRepository rlTestDetailRepository;
  private final RlDuplicateTestInsertRepository rlDuplicateTestInsertRepository;
  private final RlTestResultRepository rlTestResultRepository;
  private final RlAllowableCommentCodeRepository rlAllowableCommentCodeRepository;
  private final RlResultTextRepository rlResultTextRepository;
  private final RlResultCodeRepository rlResultCodeRepository;
  private final RlTextSnomedPairRepository rlTextSnomedPairRepository;
  private final RlResultSnomedRepository rlResultSnomedRepository;
  private final RlSnomedCodeRepository rlSnomedCodeRepository;
  private final RlPatientMarkersRepository rlPatientMarkersRepository;
  private final RlReferredTestCodeRepository rlReferredTestCodeRepository;
  private final ReferredSpecimenRepository referredSpecimenRepository;
  private final  RlParamRepository rlParamRepository;
  private final OrderCatalogRepository orderCatalogRepository;
  private final OrOrderCatalogProcLinkRepository orOrderCatalogProcLinkRepository;
  private final RlAnalyzerRequestRepository rlAnalyzerRequestRepository;
  private final OrOrderLineRepository orOrderLineRepository;
  private final OrderStatusCodeRepository orderStatusCodeRepository;
  private final RlSpecimensForVerifyRepository rlSpecimensForVerifyRepository;
  private final SmMessageViewRepository smMessageViewRepository;
  private final RlSectionCodeLangVwRepository rlSectionCodeLangVwRepository;
  private final  RlSectionCtlDtlRepository  rlSectionCtlDtlRepository;
  private final RlAssignToUsersRepository rlAssignToUsersRepository;
  private final SyUserLangVwRepository syUserLangVwRepository;
  private final UserDepartmentRepository userDepartmentRepository;
  private final SmDbInfoRepository smDbInfoRepository;
  private final InstrumentLabelPrintRepository instrumentLabelPrintRepository;
  private final SmListItemLangRepository smListItemLangRepository;
  private final AcknowledgeVerifyButtonServiceImpl acknowledgeVerifyButtonServiceImpl;
  private final CustomAcknowledgeVerifyRepository customAcknowledgeVerifyRepository;
  private final PerformSiteLanguageViewRepository performSiteLanguageViewRepository;
  private final SectionCodeRepository sectionCodeRepository;
  public static final String VAR_Z = "Z";
  public static final String VAR_S = "S";
  public static final String VAR_N = "N";
//  private final DocumentService documentService;
private static final DateTimeFormatter DB_DATE_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

  private static final Pattern AGE_PATTERN = Pattern.compile("(\\d+)([YMD])");

  private final SyOnlinePrintIdRepository syOnlinePrintIdRepository;
  private final RlReportsRepository rlReportsRepository;
  private final ApiEndpoints apiEndpoints;

  /**
   * Initializes the form verification process by retrieving section control details
   * for the given facility and section code.
   * This method delegates the data retrieval to {@code getSectionDesc}, which fetches
   * section control details and returns them in a map format.
   *
   * @param facilityId  the unique identifier of the operating facility.
   * @param sectionCode the code representing the specific section.
   * @return a map containing the section control details with descriptive keys.
   * @see #getSectionDesc(String, String)
   */
  public Map<String, Object> verifyFormInit(String facilityId, String sectionCode){
    log.info("Calling getSectionDesc for facilityId={} and sectionCode={}", facilityId, sectionCode);

    Map<String, Object> sectionDesc = getSectionDesc(facilityId, sectionCode);

    if (sectionDesc.isEmpty()) {
      log.warn("No section description returned for facilityId={} and sectionCode={}", facilityId, sectionCode);
    } else {
      log.debug("Received section description for facilityId={} and sectionCode={}: {}", facilityId, sectionCode, sectionDesc);
    }

    return sectionDesc;
  }

  /**
   * Retrieves section control details for a given facility and section code,
   * returning the data in a map format.
   * This method queries the `SectionDetailRepository` to fetch section control data,
   * encapsulates the relevant information in a map, and returns it to the caller.
   * @param facilityId  the unique identifier of the operating facility.
   * @param sectionCode the code representing the specific section.
   * @return a map containing the section control details with descriptive keys.
   */
  public Map<String, Object> getSectionDesc(String facilityId, String sectionCode){
    log.info("Starting to fetch section control data for facilityId={} and sectionCode={}", facilityId, sectionCode);
    SectionControlDTO sectionControlData = rlSectionCtlRepository.findSectionControlData(facilityId, sectionCode);
    if (sectionControlData == null) {
      log.error("No section control data found for facilityId={} and sectionCode={}", facilityId, sectionCode);
      return Collections.emptyMap(); // Return empty map to handle the case gracefully.
    }

    log.debug("Section control data retrieved for facilityId={} and sectionCode={}: MaxRequests={}, CurrentRequests={}, AutoGenCategoryYn={}, SpecGenYn={}",
            facilityId, sectionCode,
            sectionControlData.getMaxRequests(), sectionControlData.getCurrentRequests(),
            sectionControlData.getAutoGenCategoryYn(), sectionControlData.getSpecGenYn());
    log.info("Returning section description for facilityId={} and sectionCode={}", facilityId, sectionCode);

    return new HashMap<>(){{
      put("vMaxRequests", sectionControlData.getMaxRequests());
      put("vCurRequests", sectionControlData.getCurrentRequests());
      put("autoGenCategoryYn", sectionControlData.getAutoGenCategoryYn());
      put("specGenYn", sectionControlData.getSpecGenYn());
      put("allowDuplicateTestsInRegn", sectionControlData.getAllowDuplicateTestsInRegn());
      put("vCategoryUsedYn", sectionControlData.getCategoryUsedYn());

    }};
  }

  /**
   * Processes the form commit operation for a given verification request.
   * This method corresponds to the `COMMIT_FORM_PROC` procedure
   * under the `APP_CUSTOMIZE` package body in the Oracle database.
   * The procedure is invoked to handle business logic for committing
   * form data related to a verification request. It processes input
   * parameters encapsulated in the {@code VerifyRequestDTO} object.
   * PROCEDURE COMMIT_FORM_PROC(P_VERIFICATION_REQUEST IN VERIFY_REQUEST_TYPE)
   * IS
   * BEGIN
   *     -- Business logic to commit form
   * END COMMIT_FORM_PROC;
   *
   */
  @SneakyThrows
  public String commitFormProc(VerifyRequestDTO verifyRequest) {
    List<Map<String, String>> investigationListMap = verifyRequest.getInvestigationListMap();
    String facilityId = verifyRequest.getFacilityId();
    String patientId = verifyRequest.getPatientId();
    String specimenNo = verifyRequest.getSpecimenNo();
    LocalDateTime specimenRegDateTime = verifyRequest.getSpecimenRegDateTime();
    String categoryCode = verifyRequest.getCategoryCode();
    String categoryYear = verifyRequest.getCategoryYear();
    String userId = verifyRequest.getUserId();
    String workStationNo = verifyRequest.getWorkStationNo();
    String sectionCode = verifyRequest.getSectionCode();
    String languageId = verifyRequest.getLanguageId();
    boolean smInstallationTabCheck = verifyRequest.getSmInstallationTabCheck();
    String requestCheck = "";
    String orderId = verifyRequest.getOrderId();
    String orderTypeCode = verifyRequest.getOrderTypeCode();
    LocalDateTime specCollnDateTime = verifyRequest.getSpecCollnDateTime();
    HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
    String ndHmcYn = ndHmcYnResponse.body();
    String ndCategoryUsedYn = verifyFormInit(facilityId, sectionCode).get("vCategoryUsedYn").toString();
    String ndAutoGenCategoryYn = verifyFormInit(facilityId, sectionCode).get("autoGenCategoryYn").toString();
    String ndSpecGenYn = verifyFormInit(facilityId, sectionCode).get("specGenYn").toString();
    String generatedCategoryNumber = null;
    Map<String, Object> specimenDetails = getSpecimenDetailsForAckAndVerify(specimenNo, sectionCode, facilityId, languageId,  null, userId, workStationNo);
    String ndCategoryCode = (String) specimenDetails.get("categoryCode");
    String ndCategoryYear = (String) specimenDetails.get("categoryYear");
    String oldRequestCheck =  (String) specimenDetails.get("requestCheck");
    String ndGroupTestYn = (String) specimenDetails.get("groupTestYn");
    String assignTo = verifyRequest.getAssignTo() != null ? verifyRequest.getAssignTo().toUpperCase() : null;
    log.info("Processing commit form: facilityId={}, patientId={}, specimenNo={}", facilityId, patientId, specimenNo);
    if (specimenNo != null) {
      whenValidateItemForAssignTo(assignTo, specimenNo, sectionCode, facilityId, languageId, verifyRequest.getApplicationVersion());
      if (ndCategoryUsedYn.equals("Y")) {
        if (categoryCode == null) {
          if (smInstallationTabCheck && !ndHmcYn.equals("Y")) {
            String errorMessage = ErrorCodes.ERROR_RL7092  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7092,languageId);
            log.error(ErrorCodes.ERROR_RL7092 + errorMessage);
            throw new BusinessException(ErrorCodes.ERROR_RL7092, errorMessage);
          }
        }
      }
      requestCheck ="R";
      if ("V".equals(Optional.ofNullable(oldRequestCheck).orElse("*")) &&
              "R".equals(Optional.ofNullable(requestCheck).orElse("*"))) {
        log.debug("Inserting header for Retic Investigation: facilityId={}, specimenNo={}", facilityId, specimenNo);
        insertRlReticHdr(investigationListMap, facilityId, patientId, specimenNo, specimenRegDateTime, ndGroupTestYn);
        log.debug("Inserting header for Diff Result Investigation: facilityId={}, specimenNo={}", facilityId, specimenNo);
        insertRlDiffResultHdr(investigationListMap, facilityId, patientId, specimenNo, specimenRegDateTime, ndGroupTestYn, userId, workStationNo);
      }
      if (categoryCode != null) {
        validateCategoryCode(categoryCode, sectionCode, languageId, facilityId);
        boolean categoryGenerated = false;
        // Check if category code or year has changed
        if (!Objects.equals(categoryCode, ndCategoryCode) || !Objects.equals(categoryYear, ndCategoryYear)) {
          log.debug("Category code or year has changed. categoryCode: {}, newCategoryCode: {}, categoryYear: {}, newCategoryYear: {}",categoryCode, ndCategoryCode, verifyRequest.getCategoryYear(), ndCategoryYear);
          if ("Y".equals(ndCategoryUsedYn) && "Y".equals(ndAutoGenCategoryYn)) {
            if (categoryCode != null && verifyRequest.getCategoryNumber() == null) {
              if ("Y".equals(smFunctionControlRepository.getPCategoryNumber())) {
                log.info("Calling generateCategoryNumber with auto-generation logic.");
                generatedCategoryNumber = generateCategoryNumber(categoryCode, facilityId, languageId, sectionCode, categoryYear,verifyRequest.getUserId(), verifyRequest.getWorkStationNo());
                verifyRequest.setCategoryNumber(generatedCategoryNumber);
                log.info("Generated Category Number: {}", generatedCategoryNumber);
              } else {
                log.info("Calling generateCategorySeries for manual series generation.");
                generatedCategoryNumber = generateCategorySeries(categoryCode, facilityId, sectionCode, categoryYear, userId, verifyRequest.getWorkStationNo());
                verifyRequest.setCategoryNumber(generatedCategoryNumber);
                log.info("Generated Category Series: {}", generatedCategoryNumber);
              }
              categoryGenerated = true;

              // Print Specimen Label
              if ("Y".equalsIgnoreCase(ndSpecGenYn)) {
                log.info("Printing specimen label for specimenNo={}", specimenNo);
                RunCRequestDTO runCRequestDTO = createRunCDTO(verifyRequest, ndSpecGenYn, ndCategoryUsedYn);
                printSpecimenLabel(runCRequestDTO);
              }
            }
          } else if ("Y".equalsIgnoreCase(ndCategoryUsedYn) && "N".equalsIgnoreCase(ndAutoGenCategoryYn)) {
            if (categoryCode != null && verifyRequest.getCategoryNumber() != null) {
              log.info("Updating next category number for categoryCode={}, facilityId={}, sectionCode={}",
                      categoryCode, facilityId, sectionCode);
              updateNextCategoryNumber(Long.valueOf(verifyRequest.getCategoryNumber()), categoryCode, facilityId, sectionCode, verifyRequest.getUserId(), verifyRequest.getWorkStationNo());              // Print Specimen Label
              if ("Y".equals(ndSpecGenYn)) {
                log.info("Calling PRINT_SPECIMEN_LABEL logic.");
                RunCRequestDTO runCRequestDTO = createRunCDTO(verifyRequest, ndSpecGenYn, ndCategoryUsedYn);
                printSpecimenLabel(runCRequestDTO);
              }
            }
          }
        }
        log.info("Category generation process completed for specimenNo: {}. Category Generated: {}", specimenNo, categoryGenerated);
      }
      log.info("Fetching pending requests for facilityId={} and sectionCode={}", facilityId, sectionCode);
      Long pendingRequests = getRequestsCount(facilityId, sectionCode);
      log.info("Pending Requests Count: {}", pendingRequests);

      if(verifyRequest.getCategoryNumber() != null) {
    	  verifyRequest.setCategoryNumber(verifyRequest.getCategoryNumber());
    	  updateCategoryDetails(verifyRequest, requestCheck, verifyRequest.getWorkStationNo());
      }
      else {
    	  verifyRequest.setCategoryNumber(generatedCategoryNumber);
    	  updateCategoryDetails(verifyRequest, requestCheck, verifyRequest.getWorkStationNo());
      }
      processOrderStatus(oldRequestCheck, requestCheck, facilityId, sectionCode, specimenNo, orderId, orderTypeCode, specCollnDateTime, userId,
              categoryCode, verifyRequest.getCategoryYear(), verifyRequest.getCategoryNumber(), smInstallationTabCheck, ndHmcYn, patientId , languageId, specimenRegDateTime, workStationNo, "");
    }
    removeSpecimen(specimenNo);
    return verifyRequest.getCategoryNumber();
  }

  /**
   * Procedure : PRINT_SPECIMEN_LABEL
   * Initiates the specimen label printing process based on the given {@link RunCRequestDTO}.
   * This method sets up the necessary properties for the label generation (program name, number of labels, type),
   * and performs checks to determine if label printing should proceed. If the category number is present and both
   * `ndPrintSpecLabelForCatgYn` and `ndSpecGenYn` flags are set to "Y", it calls the {@code runC} method to
   * handle the label printing and report generation.
   *
   * @param runCRequestDTO the DTO containing the specimen and configuration information required for label printing
   * @throws IOException if an error occurs during I/O operations
   * @throws InterruptedException if the process is interrupted while executing
   */
  public void printSpecimenLabel(RunCRequestDTO runCRequestDTO) throws IOException, InterruptedException {
    runCRequestDTO.setProgName(Variables.VAR_RLRSPCLB);
    runCRequestDTO.setNoReprintLabels(1);
    runCRequestDTO.setType("P");
    if (runCRequestDTO.getCategoryNumber() != null
            && "Y".equalsIgnoreCase(Optional.ofNullable(runCRequestDTO.getNdPrintSpecLabelForCatgYn()).orElse("N"))
            && "Y".equalsIgnoreCase(Optional.ofNullable(runCRequestDTO.getNdSpecGenYn()).orElse("N"))) {
      runC(runCRequestDTO);
    }
  }
  /**
   * Inserts a record into the `RL_RETIC_RESULT_HDR` table based on the provided input parameters.
   * This method corresponds to the procedure `INSERT_RL_RETIC_RESULT_HDR` and is responsible for
   * saving reticulocyte-related data in the database.
   * <p>The procedure is designed to handle the business logic for inserting a new reticulocyte
   * result header into the database, encapsulating details about investigations, facility,
   * patient, and specimen data.
   * PROCEDURE : INSERT_RL_RETIC_RESULT_HDR
   * @param investigationListMap a list of maps, each containing key-value pairs
   *                             representing investigation details (e.g., test codes, results).
   * @param facilityId           the unique identifier of the facility where the data originates.
   * @param patientId            the unique identifier of the patient associated with the specimen.
   * @param specimenNo           the specimen number associated with the investigation.
   * @param specimenRegDateTime  the registration date and time of the specimen.
   * @param ndGroupTestYn        a flag indicating whether the specimen is part of a group test
   *                             ('Y' for yes, 'N' for no).
   */
  void insertRlReticHdr(List<Map<String, String>> investigationListMap, String facilityId, String patientId, String specimenNo, LocalDateTime specimenRegDateTime, String ndGroupTestYn) {
    String retiRequest;
    String retiRequestFound;
    String testCode;
    String testCodeDescription;
    log.info("Starting to insert Retic headers for patientId={} and specimenNo={}", patientId, specimenNo);

    for (Map<String, String> investigation : investigationListMap) {
      testCode = investigation.get("testCode");
      testCodeDescription = investigation.get("testCodeDescription");
      log.debug("Processing investigation with testCode={} and testCodeDescription={}", testCode, testCodeDescription);

      if (Variables.VAR_N.equals(ndGroupTestYn)) {
        log.debug("Performing lookup for individual test with testCode={}", testCode);
        retiRequest = rlReticRefHdrRepository.findReticRequest(testCode);
      } else {
        log.debug("Performing lookup for group test with testCode={}", testCode);
        retiRequest = rlReticRefHdrRepository.findReticRequestFromGroupTest(testCode);
      }
      retiRequestFound = rlReticResultHdrRepository.findRetiRequestFound(patientId, specimenNo);
      if (retiRequestFound == null) {
        log.info("No existing Retic result found for patientId={} and specimenNo={}. Inserting new record.", patientId, specimenNo);
        rlReticResultHdrRepository.insertRecord(facilityId, patientId, Long.parseLong(specimenNo), specimenRegDateTime);
        log.debug("Inserted new Retic result header record for patientId={} and specimenNo={}", patientId, specimenNo);
      } else {
        log.debug("Retic result header already exists for patientId={} and specimenNo={}. Skipping insert.", patientId, specimenNo);
      }
    }
    log.info("Completed processing Retic headers for patientId={} and specimenNo={}", patientId, specimenNo);
  }

  /**
   * Inserts a record into the `RL_DIFF_RESULT_HDR` table based on the provided input parameters.
   * This method corresponds to the `INSERT_RL_DIFF_RESULT_HDR` procedure and is responsible for
   * storing differential result header data in the database.
   * PROCEDURE INSERT_RL_DIFF_RESULT_HDR
   * @param investigationListMap a list of maps, each containing key-value pairs representing
   *                             investigation details (e.g., test codes, results).
   * @param facilityId           the unique identifier of the facility where the data originates.
   * @param patientId            the unique identifier of the patient associated with the specimen.
   * @param specimenNo           the specimen number associated with the investigation.
   * @param specimenRegDateTime  the registration date and time of the specimen.
   * @param ndGroupTestYn        a flag indicating whether the specimen is part of a group test
   *                             ('Y' for yes, 'N' for no).
   * @param userId               the identifier of the user performing the operation.
   * @param workStationNo        the workstation number where the operation is performed.
   */
  void insertRlDiffResultHdr(List<Map<String, String>> investigationListMap, String facilityId, String patientId, String specimenNo, LocalDateTime specimenRegDateTime, String ndGroupTestYn, String userId, String workStationNo) {
    String diffRequest;
    String diffRequestFound;
    String testCode;
    String testCodeDescription;
    log.info("Starting to insert Diff Result headers for patientId={} and specimenNo={}", patientId, specimenNo);
    for (Map<String, String> investigation : investigationListMap) {
      testCode = investigation.get("testCode");
      testCodeDescription = investigation.get("testCodeDescription");
      log.debug("Processing investigation with testCode={} and testCodeDescription={}", testCode, testCodeDescription);
      if (Variables.VAR_Y.equals(ndGroupTestYn)) {
        log.debug("Performing lookup for Diff Ref Request with testCode={}", testCode);
        diffRequest = rlDiffRefHdrRepository.findDiffRefRequest(testCode);
        diffRequestFound = rlDiffResultHdrRepository.checkDiffRequestFound(patientId, specimenNo, facilityId);
        if (diffRequestFound == null) {
          log.info("No existing Diff Result header found for patientId={}, specimenNo={}. Inserting new record.", patientId, specimenNo);
          rlDiffResultHdrRepository.insertDiffResultHdr(facilityId, patientId, specimenNo, specimenRegDateTime, workStationNo, userId, LocalDateTime.now());
          log.debug("Inserted new Diff Result header record for patientId={}, specimenNo={}", patientId, specimenNo);
        } else {
          log.debug("Diff Result header already exists for patientId={} and specimenNo={}. Skipping insert.", patientId, specimenNo);
        }
      }
    }
    log.info("Completed processing Diff Result headers for patientId={} and specimenNo={}", patientId, specimenNo);
  }


  /**
   * Update next category number.
   * PROCEDURE : UPDATE_NEXT_CATEGORY_NO
   * @param currentCategoryNo the current category no
   * @param categoryCode      the category code
   * @param facilityId        the facility id
   * @param sectionCode       the section code
   */
  public void updateNextCategoryNumber(Long currentCategoryNo, String categoryCode, String facilityId, String sectionCode, String userId, String workStationNo) {
    log.info("Starting updateNextCategoryNumber: facilityId={}, categoryCode={}, sectionCode={}, currentCategoryNo={}",
            facilityId, categoryCode, sectionCode, currentCategoryNo);

    Long nextCategoryNo = currentCategoryNo + 1;

    // Lock the category record
    log.debug("Locking category record for update: facilityId={}, categoryCode={}, sectionCode={}",
            facilityId, categoryCode, sectionCode);
    sectionDetailRepository.lockCategoryRecord(facilityId, categoryCode, sectionCode);

    // Update the next category number
    log.debug("Updating next category number to: nextCategoryNo={}, facilityId={}, categoryCode={}, sectionCode={}",
            nextCategoryNo, facilityId, categoryCode, sectionCode);
    sectionDetailRepository.updateNextCategoryNumber(nextCategoryNo, facilityId, categoryCode, sectionCode, workStationNo, userId);

    log.info("Successfully updated next category number to {} for facilityId={}, categoryCode={}, sectionCode={}",
            nextCategoryNo, facilityId, categoryCode, sectionCode);
  }


  /**
   * Generate category number string.
   * PROCEDURE : gen_category_series_mod
   *
   * @param categoryCode the category code
   * @param facilityId   the facility id
   * @param languageId   the language id
   * @param sectionCode  the section code
   * @param categoryYear the category year
   * @return the string
   */
  @Transactional
  public String generateCategoryNumber(String categoryCode, String facilityId, String languageId, String sectionCode, String categoryYear, String userId, String workStationNo) {
    log.info("Generating category number for facilityId={}, languageId={}, categoryCode={}, sectionCode={}",
            facilityId, languageId, categoryCode, sectionCode);

    Object[] result = sectionDetailRepository.getCategoryDetails(facilityId, languageId, categoryCode, sectionCode);

    if (result == null || result.length == 0 || !(result[0] instanceof Object[])) {
      log.error("Insufficient data or invalid result structure for facilityId={}, categoryCode={}, sectionCode={}", facilityId, categoryCode, sectionCode);
      throw new IllegalStateException("Category details are missing or have an invalid structure");
    }

    Object[] innerResult = (Object[]) result[0];

    if (innerResult.length < 3) {
      log.error("Inner result array has insufficient data for facilityId={}, categoryCode={}, sectionCode={}", facilityId, categoryCode, sectionCode);
      throw new IllegalStateException("Category details are incomplete");
    }

    String nextCategoryNo = innerResult[0] != null ? innerResult[0].toString() : null;
    String defaultCategoryNo = innerResult[1] != null ? innerResult[1].toString() : "1";
    String resetInterval = innerResult[2] != null ? innerResult[2].toString() : null;

    log.debug("Fetched category details: nextCategoryNo={}, defaultCategoryNo={}, resetInterval={}",
            nextCategoryNo, defaultCategoryNo, resetInterval);

    String categoryNumber;

    if (nextCategoryNo != null) {
      categoryNumber = nextCategoryNo;
    } else if (defaultCategoryNo != null) {
      categoryNumber = defaultCategoryNo;
      nextCategoryNo = defaultCategoryNo;
    } else {
      log.error("Unable to determine category number for facilityId={}, categoryCode={}, sectionCode={}", facilityId, categoryCode, sectionCode);
      throw new IllegalStateException("Unable to determine category number");
    }

    if (resetInterval != null) {
      int count = sectionDetailRepository.getCategoryCount(categoryCode, resetInterval);
      log.debug("Category count for resetInterval={}: count={}", resetInterval, count);

      if (count != 0) {
        categoryNumber = padCategoryNumber(categoryNumber);
        if ("DD".equals(resetInterval)) {
          categoryNumber = LocalDate.now().format(DateTimeFormatter.ofPattern("dd")) + categoryNumber;
        }
        nextCategoryNo = categoryNumber.substring(2);
      } else {
        categoryNumber = "DD".equals(resetInterval)
                ? LocalDate.now().format(DateTimeFormatter.ofPattern("dd")) + "0001"
                : "0001";
        nextCategoryNo = categoryNumber.substring(2);
      }
      log.debug("Category number after reset logic: {}", categoryNumber);
    }

    // Check for duplicate
    int duplicateCount = sectionDetailRepository.checkDuplicateCategoryNumber(categoryNumber, categoryYear, categoryCode, facilityId);
    if (duplicateCount > 0) {
      log.error("Duplicate category number detected: {} for facilityId={}, categoryCode={}", categoryNumber, facilityId, categoryCode);
      //throw new IllegalStateException("Duplicate category number found");
    }

    // Update next category number
    log.info("Updating next category number to {} for facilityId={}, categoryCode={}, sectionCode={}",
            nextCategoryNo, facilityId, categoryCode, sectionCode);
    updateNextCategoryNumber(Long.parseLong(nextCategoryNo), categoryCode, facilityId, sectionCode,userId, workStationNo);

    log.info("Generated Category Number: "+categoryNumber);
    return categoryNumber;
  }


  /**
   * Generate category series string.
   * PROCEDURE : gen_category_series
   *
   * @param categoryCode the category code
   * @param facilityId   the facility id
   * @param sectionCode  the section code
   * @param categoryYear the category year
   * @return the string
   */
  @Transactional
  public String generateCategorySeries(String categoryCode, String facilityId, String sectionCode, String categoryYear, String userId, String workStationNo) {
    log.info("Generating category series for facilityId={}, categoryCode={}, sectionCode={}", facilityId, categoryCode, sectionCode);

    // Fetch category series details
    Object[] result = sectionDetailRepository.getCategorySeriesDetails(facilityId, categoryCode, sectionCode);
    if (result == null || result.length == 0 || !(result[0] instanceof Object[])) {
      log.error("No category series details found for facilityId={}, categoryCode={}, sectionCode={}", facilityId, categoryCode, sectionCode);
      throw new IllegalStateException("No category series details found");
    }

    Object[] innerResult = (Object[]) result[0];

    if (innerResult.length < 2) {
      log.error("Inner result array has insufficient data for facilityId={}, categoryCode={}, sectionCode={}", facilityId, categoryCode, sectionCode);
      throw new IllegalStateException("Category details are incomplete");
    }

    // Extract details
    String nextCategoryNo = innerResult[0] != null ? innerResult[0].toString() : null;
    String resetInterval = innerResult[1] != null ? innerResult[1].toString() : null;

    log.debug("Fetched category details: nextCategoryNo={}, resetInterval={}",
            nextCategoryNo, resetInterval);

    String categoryNumber;

    if (nextCategoryNo != null) {
      categoryNumber = nextCategoryNo;
    } else {
      categoryNumber = "0001";
      nextCategoryNo = categoryNumber;
    }

    // Reset logic
    if (resetInterval != null) {
      int count = sectionDetailRepository.getCategorySeriesCount(categoryCode, resetInterval, facilityId);
      log.debug("Category series count for resetInterval={}: count={}", resetInterval, count);

      if (count > 0) {
        categoryNumber = padCategoryNumber(categoryNumber);
        if ("DD".equals(resetInterval)) {
          categoryNumber = LocalDate.now().format(DateTimeFormatter.ofPattern("dd")) + categoryNumber;
        }
        nextCategoryNo = categoryNumber.substring(2);
      } else {
        categoryNumber = "DD".equals(resetInterval)
                ? LocalDate.now().format(DateTimeFormatter.ofPattern("dd")) + "0001"
                : "0001";
        nextCategoryNo = categoryNumber.substring(2);
      }
    }

    // Check for duplicates
    int duplicateCount = sectionDetailRepository.checkDuplicateCategoryNumber(categoryNumber, categoryYear, categoryCode, facilityId);
    if (duplicateCount > 0) {
      log.error("Duplicate category series detected: {} for facilityId={}, categoryCode={}", categoryNumber, facilityId, categoryCode);
      throw new IllegalStateException("Duplicate category series found");
    }

    // Update next category series number
    log.info("Updating next category series number to {} for facilityId={}, categoryCode={}, sectionCode={}",
            nextCategoryNo, facilityId, categoryCode, sectionCode);
    updateNextCategoryNumber(Long.parseLong(nextCategoryNo), categoryCode, facilityId, sectionCode, userId, workStationNo);

    log.info("Generated Category Series: "+categoryNumber);
    return categoryNumber;
  }

  /**
   * Pads the given category number to a 4-digit string, adding leading zeros if necessary.
   *
   * This method converts the provided number into a 4-digit string by formatting it with leading zeros.
   * If the number is less than 4 digits, it will be padded with zeros to the left to ensure the final
   * string has exactly 4 digits.
   *
   * @param number The category number to be padded.
   * @return A 4-digit string representing the padded category number.
   */
  private String padCategoryNumber(String number) {
    return String.format("%04d", Long.parseLong(number));
  }


  /**
   * Processes the order status based on the provided parameters and updates relevant information.
   * PROCEDURE: POST UPDATE FOR CATEGORY NUMBER GENERATION
   *
   * This method performs several operations including updating the section request count, checking valid tests,
   * updating dependent records, inserting analyzer requests, and updating order statuses. It also handles the
   * CATEGORY_NUMBER update logic and ensures proper conditions are met for further processing.
   *
   * @param oldRequestCheck The status of the previous request (e.g., "V").
   * @param requestCheck The status of the current request (e.g., "R").
   * @param facilityId The ID of the facility where the order is processed.
   * @param sectionCode The code of the section handling the order.
   * @param specimenNo The specimen number associated with the order.
   * @param orderId The ID of the order being processed.
   * @param orderTypeCode The type code of the order.
   * @param specCollnDateTime The datetime when the specimen was collected.
   * @param userId The ID of the user performing the operation.
   * @param categoryCode The category code associated with the order.
   * @param categoryYear The year associated with the category.
   * @param categoryNumber The number associated with the category.
   * @param smInstallationTabCheck A flag indicating whether to check the installation tab.
   * @param ndHmcYn A flag for a specific condition related to the order (e.g., whether HMC is needed).
   * @param patientId The ID of the patient associated with the order.
   * @param languageId The language ID used for processing the order.
   * @param specimenRegDateTime The registration datetime of the specimen.
   * @param wsNo The workstation number associated with the order.
   * @param cancelReason The cancelReason of the order.
   */

  @Override
  public void processOrderStatus(String oldRequestCheck, String requestCheck,
                                 String facilityId, String sectionCode,
                                 String specimenNo, String orderId, String orderTypeCode,
                                 LocalDateTime specCollnDateTime, String userId,
                                 String categoryCode, String categoryYear, String categoryNumber, boolean smInstallationTabCheck, String ndHmcYn,
                                 String patientId , String languageId, LocalDateTime specimenRegDateTime, String wsNo , String cancelReason) {
    log.info("Starting order status processing...");

    if ("V".equals(Optional.ofNullable(oldRequestCheck).orElse("*")) &&
            "R".equals(Optional.ofNullable(requestCheck).orElse("*"))) {

      log.debug("Request check status is valid, proceeding with further steps.");
      updateSectionRequestCount(facilityId, sectionCode);
      log.info("Section request count updated for facilityId={} and sectionCode={}.", facilityId, sectionCode);

      log.debug("Validating and retrieving tests.");
      checkAndGetValidTests();

      log.debug("Updating dependents for specimenNo={} and patientId={}.", specimenNo, patientId);
      updateDependents(specimenNo,patientId, facilityId, sectionCode,languageId, userId, specimenRegDateTime, orderId, orderTypeCode, smInstallationTabCheck, wsNo);

      log.debug("Inserting analyzer request for specimenNo={} and sectionCode={}.", specimenNo, sectionCode);
      insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);

      if (smInstallationTabCheck && !"Y".equalsIgnoreCase(Optional.ofNullable(ndHmcYn).orElse("N"))) {
        if (orderId != null) {
          String orderStatusType = "35";

          Map<String, Object> statusCodeForUpdate = checkOrderStatusCodeForUpdate(orderStatusType);
          String validYn = statusCodeForUpdate.get("status")!=null?statusCodeForUpdate.get("status").toString():null;
          String statusCode = statusCodeForUpdate.get("statusCode")!=null?statusCodeForUpdate.get("statusCode").toString():null;

          if ("Y".equals(validYn)) {
            log.info("Updating order status to '{}' for orderId={}.", orderStatusType, orderId);

            updateOrderStatusReq(orderId, orderTypeCode, statusCode,
                    statusCode, specCollnDateTime, userId, cancelReason);
          } else {
            throw new BusinessException(ErrorCodes.ERROR_RL3244 ,ErrorCodes.ERROR_RL3244 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244,languageId));
          }
        }
      }
    }

    StringBuilder categoryNumberBuilder = new StringBuilder();

    if (categoryCode != null) {
      categoryNumberBuilder.append(categoryCode).append("/");
    }

    if (categoryYear != null) {
      categoryNumberBuilder.append(categoryYear).append("/");
    }

    if (categoryNumber != null) {
      categoryNumberBuilder.append(categoryNumber);
    }

    String finalCategoryNumber = categoryNumberBuilder.toString();
    log.info("Final Category Number: {}",finalCategoryNumber);

    if (orderId != null) {
      log.info("Updating CATEGORY_NUMBER in the order table for orderId={}", orderId);
      orderHistoryRepository.updateCategoryNumber(finalCategoryNumber,orderId);
    }

    log.info("Order status processing completed successfully.");
  }

  /**
   * Retrieves the count of pending requests for a specific section in a given facility.
   *
   * This method queries the database to fetch the request count for the specified facility and section.
   * If no pending requests are found, it returns 0.
   *
   * @param facilityId The ID of the facility for which the request count is being retrieved.
   * @param sectionCode The code of the section for which the request count is being retrieved.
   * @return The count of pending requests for the specified facility and section. Returns 0 if no requests are found.
   */

  public Long getRequestsCount(String facilityId, String sectionCode) {
    Long pendingRequests = sectionDetailRepository.getRequestCount(facilityId, sectionCode);
    return pendingRequests == null ? 0 : pendingRequests;
  }

  /**
   * Updates the request count for a specific section in a given facility.
   * PROCEDURE : UPDATE_SECTION_REQUEST_COUNT
   * This method fetches the current request count for the given facility and section, then updates the corresponding
   * entry in the RL_SECTION_CTL repository with the fetched request count.
   *
   * @param facilityId The ID of the facility for which the request count is being updated.
   * @param sectionCode The code of the section for which the request count is being updated.
   */

  @Override
  public void updateSectionRequestCount(String facilityId, String sectionCode) {

    // Get the request count
    log.info("Fetching request count for facilityId={} and sectionCode={}", facilityId, sectionCode);
    Long requestCount = getRequestsCount(facilityId, sectionCode);
    log.info("Request count fetched: {}", requestCount);

  }

  /**
   * Inserts a new analyzer request for the given facility, specimen, section, and workstation.
   * PROCEDURE : INSERT_RL_ANALYZER_REQUESTS
   * This method checks if there are existing analyzer requests for the given facility, section, and specimen number.
   * If no matching request exists, it inserts a new analyzer request. If a matching request is found, the insertion is skipped.
   *
   * @param facilityId The ID of the facility where the analyzer request is being made.
   * @param specimenNo The specimen number associated with the analyzer request.
   * @param sectionCode The section code in which the analyzer request is being made.
   * @param wsNo The workstation number where the request is being made.
   */

  public void insertAnalyzerRequest(String facilityId, String specimenNo, String sectionCode, String wsNo) {
    log.info("Inserting Analyzer Request: facilityId={}, specimenNo={}, sectionCode={}, wsNo={}",
            facilityId, specimenNo, sectionCode, wsNo);

    Long count = rlAnalyzerRequestRepository.countAnalyzerRequests(facilityId, sectionCode, specimenNo);
    log.info("Count of Analyzer Requests matching criteria: {}", count);

    if (count > 0) {
      List<String> foundSpecimenNo = rlAnalyzerRequestRepository.findSpecimenNo(facilityId, specimenNo);
      if (foundSpecimenNo != null) {
        log.info("Specimen No already exists, skipping insertion.");
        return;
      }
    }

    log.info("Proceeding to insert a new Analyzer Request.");
    rlAnalyzerRequestRepository.insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);
    log.info("Analyzer Request inserted successfully.");
  }

  /**
   * Updates the order status and related details based on the provided order information.
   * PROCEDURE : RLORDUPD.UPDATE_ORDER_STATUS_REQ
   * This method performs the following operations:
   * <ul>
   *   <li>Fetches the order details for the specified order ID and type code.</li>
   *   <li>Updates the order status with the provided status and other details.</li>
   *   <li>Checks and updates the order line details if necessary (e.g., specimen collection required).</li>
   *   <li>If the order is a continuous order, it updates the parent-child relationship between orders.</li>
   * </ul>
   *
   * @param orderId The ID of the order to update.
   * @param orderTypeCode The type code of the order.
   * @param mordStatus The new order status to set for the order.
   * @param orderStatusType The status type for the order.
   * @param specCollnDateTime The specimen collection date and time.
   * @param userId The ID of the user performing the update.
   * @param cancelReason The reason for canceling the order (if applicable).
   *
   * @throws IllegalArgumentException If the order details cannot be found for the provided order ID.
   * @throws IllegalStateException If the fetched order details are incomplete or invalid.
   */

  public void updateOrderStatusReq(String orderId, String orderTypeCode, String mordStatus,
                                   String orderStatusType, LocalDateTime specCollnDateTime, String userId ,String cancelReason) {
    log.info("Updating order status for orderId: {}, orderTypeCode: {}", orderId, orderTypeCode);

    // Fetch order details
    if (orderTypeCode != null) {
      Object[] result = orderHistoryRepository.findOrderStatusDetails(orderId, orderTypeCode);

      if (result == null) {
        throw new IllegalArgumentException("Order not found for orderId: " + orderId);
      }
      Object[] innerResult = (result != null && result.length > 0 && result[0] != null)
              ? (Object[]) result[0]
              : null;

      if (innerResult == null || innerResult.length < 3) {
        log.error("Inner result array has insufficient data. Expected at least 3 elements but found: {}",
                (innerResult == null ? "null" : innerResult.length));
        throw new IllegalStateException("Order details are incomplete");
      }
      String currentOrderStatus = innerResult[0] != null ? innerResult[0].toString() : null;
      String contOrderInd = innerResult[1] != null ? innerResult[1].toString() : null;
      String parentOrderId = innerResult[2] != null ? innerResult[2].toString() : null;

      log.info("Fetched currentOrderStatus: {}, contOrderInd: {}, parentOrderId: {}", currentOrderStatus, contOrderInd, parentOrderId);

      // Update order status
      orderHistoryRepository.updateOrder(mordStatus, mordStatus, userId, LocalDateTime.now(), orderId, orderTypeCode);

      // Fetch and update order line details
      List<Object[]> orderLineDetails = orderHistoryRepository.findOrderLineDetails(orderId);
      for (Object[] lineDetail : orderLineDetails) {
        String specimenCollectYn = lineDetail[2] != null ? lineDetail[2].toString() : null;
        String collReqdYn = lineDetail[3] != null ? lineDetail[3].toString() : null;

        if ("Y".equals(collReqdYn) && ("N".equals(specimenCollectYn) || lineDetail[1] == null)) {
          orderHistoryRepository.updateOrderLine(orderId, specCollnDateTime);
        }
      }

      // Update parent/child orders if valid
      if ("DS".equals(contOrderInd)) {
        log.info("Updating parent/child order relationships for orderId: {}", orderId);
        updateOrderLineParentChild(orderId, orderTypeCode, contOrderInd, parentOrderId, cancelReason, userId);
      }

      log.info("Order status update completed for orderId: {}", orderId);
    }
  }

  /**
   * Checks if a valid order status code exists for the given status type.
   * PROCEDURE : RLORDUPD.check_order_status_code
   * This method queries the repository to find the order status code for the specified
   * status type and returns a flag indicating whether the status code is valid or not.
   * If a valid status code is found, the method returns "Y". Otherwise, it returns "N".
   *
   * @param statusType The status type to check for a corresponding status code.
   * @return A string indicating whether the status code is valid ("Y" for valid, "N" for invalid).
   */

  public String checkOrderStatusCode(String statusType) {
    log.info("Checking order status code for statusType: {}", statusType);

    String statusCode = null;
    String validYn = "N";

    statusCode = orderStatusCodeRepository.findOrderStatusCodeByType(statusType);
    log.info("Fetched statusCode: {}", statusCode);

    if (statusCode != null) {
      validYn = "Y";
    } else {
      log.warn("No data found for statusType: {}, setting validYn to 'N'",  statusType);
      validYn = "N";
    }

    log.info("Returning response with statusCode: {}, validYn: {}", statusCode, validYn);
    return validYn;
  }
  /**
   * Updates the order line parent-child relationship in the system based on the provided order details.
   * This method checks the order status type and the count of related orders to determine the appropriate status updates.
   * It also validates the status codes before performing the update. If the status codes are invalid, a warning is logged.
   * If the update operation is successful, the order's status and line status are updated in the repository.
   *
   * PROCEDURE : RLORDUPD.upd_order_line_parent_child_h
   *
   * @param orderId The ID of the order to update.
   * @param orderTypeCode The type code of the order.
   * @param contOrderInd An indicator for continuous orders.
   * @param parentOrderId The ID of the parent order that the current order is related to.
   * @param cancelReason The reason for canceling the order (if applicable).
   * @param userId The ID of the user performing the update.
   *
   */

  public void updateOrderLineParentChild(String orderId,
                                         String orderTypeCode,
                                         String contOrderInd,
                                         String parentOrderId,
                                         String cancelReason,
                                         String userId) {
    log.info("Updating Order Line Parent Child for orderId: {}, parentOrderId: {}", orderId, parentOrderId);

    Object[] result = orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId);



    if (result == null || result.length == 0 || !(result[0] instanceof Object[])) {
      log.error("Insufficient data or invalid result structure for ordStatusType");
      throw new IllegalStateException("Order details are missing or have an invalid structure");
    }

    Object[] innerResult = (Object[]) result[0];

    if (innerResult.length < 2) {
      log.error("Inner result array has insufficient data");
      throw new IllegalStateException("Category details are incomplete");
    }

    String ordStatusType = innerResult[0] != null ? innerResult[0].toString() : null;
    int count = innerResult[1] != null ? ((Number) innerResult[1]).intValue() : 0;
    log.info("Fetched orderStatusType: {}, count: {}", ordStatusType, count);

    String ordLineStatusType;
    String cancelReasonResult = cancelReason;

    if (count == 0) {
      ordLineStatusType = "96";
      ordStatusType = "96";
    } else {
      switch (ordStatusType) {
        case "25" -> ordLineStatusType = "25";
        case "35" -> ordLineStatusType = "35";
        case "52" -> ordLineStatusType = "52";
        case "60" -> {
          int kCount = orderStatusCodeRepository.findCountForOrderStatusType60(parentOrderId);
          ordLineStatusType = (count == kCount) ? "85" : "55";
          ordStatusType = (count == kCount) ? "60" : "55";
        }
        default -> throw new IllegalArgumentException("Unexpected Order Status Type: " + ordStatusType);
      }
    }

    String validYn = checkOrderStatusCode(ordStatusType);
    String validLineYn = checkOrderStatusCode(ordLineStatusType);

    String ordStatusCode = orderStatusCodeRepository.findOrderStatusCodeByType(ordStatusType);
    String ordLineStatusCode = orderStatusCodeRepository.findOrderStatusCodeByType(ordLineStatusType);
    if (ordStatusCode != null && ordLineStatusCode != null) {
      log.info("Valid Status Codes found: ordStatusCode={}, ordLineStatusCode={}", ordStatusCode, ordLineStatusCode);
    }

    if ("Y".equals(validYn) && "Y".equals(validLineYn)) {
      String currentStatus = orderHistoryRepository.findOrderStatusForUpdate(orderId, orderTypeCode);
      orderHistoryRepository.updateOrderStatus(
              ordStatusCode,
              ordLineStatusCode,
              cancelReasonResult,
              ordStatusType,
              orderId,
              orderTypeCode,
              userId,
              LocalDateTime.now()
      );
      log.info("Current Status: {}", currentStatus);
      log.info("Order updated successfully with statusCode: {}, lineStatusCode: {}", ordStatusCode, ordLineStatusCode);
    } else {
      log.warn("Validation failed for ordStatusCode: {}, ordLineStatusCode: {}", ordStatusCode, ordLineStatusCode);
    }
  }


  /**
   * PROCEDURE: CHECK_ORDER_STATUS_CODE
   * Checks the order status code for a given status type from the database.
   * It returns a map containing the status code and a validity flag ("Y" or "N").
   *
   * @param statusType the type of the order status to be checked
   * @return a map containing "statusCode" and "status" keys
   * @throws DataAccessException if there is an error accessing the database
   */
  public Map<String, Object> checkOrderStatusCodeForUpdate(String statusType) throws DataAccessException {
    log.debug("Entering checkOrderStatusCodeForUpdate with statusType: {}", statusType);

    Map<String, Object> statusDetails = new HashMap<>();

    Object[] statusCodeActualRow = orderStatusCodeRepository.findOrderStatusCodeByTypeForOrderUpdate(statusType);
    Object[] statusCodeRow = (statusCodeActualRow != null && statusCodeActualRow.length > 0)
            ? (Object[]) statusCodeActualRow[0]
            : null;

    if (statusCodeRow != null && statusCodeRow.length >= 2) {
      String statusCode = statusCodeRow[0] != null ? statusCodeRow[0].toString() : null;
      String validYn = statusCodeRow[1] != null ? statusCodeRow[1].toString() : null;

      statusDetails.put("statusCode", statusCode);
      statusDetails.put("status", validYn != null ? validYn : YesOrNoValue.NO.getValue());

      if (statusCode == null) {
        log.debug("Status code is null, setting status to NO");
        statusDetails.put("status", YesOrNoValue.NO.getValue());
      }

      log.debug("Fetched statusCode: {}, status: {}", statusCode, validYn);
    } else {
      log.debug("No result found for statusType: {}", statusType);
      statusDetails.put("status", YesOrNoValue.NO.getValue());
    }

    return statusDetails;
  }

  /**
   * Fetches a list of specimens for acknowledge and verify based on various location access types.
   *
   * @param facilityId      the ID of the facility where specimens are processed.
   * @param userId          the ID of the user requesting the data.
   * @param sectionCode     the code representing the section of the specimens.
   * @param performSiteCode the code of the site performing the process.
   * @param languageId      the ID of the language for localization.
   * @param pageable        the Pageable object for pagination and sorting.
   * @return a list of specimens with associated details (patient name, specimen number, etc.).
   * @throws IOException          if an I/O error occurs while fetching data.
   * @throws InterruptedException if the request is interrupted.
   * @throws RuntimeException     if an unexpected error occurs during processing.
   */

  @Override
  public Map<String, Object> getAllSpecimensForAcknowledgeAndVerify(
          String facilityId, String userId, String sectionCode,
          String performSiteCode, String languageId, Pageable pageable
  ) throws IOException, InterruptedException {
    String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);
    // Handling "null" string for performSiteCode
    if (performSiteCode.equalsIgnoreCase("null")) {
      performSiteCode = null;
    }
    Page<Object[]> allSpecimensForAcknowledgeAndVerifyPage = null;
    if (locationAccessType.equalsIgnoreCase(LocationAccessTypes.AA.getValue())) {
      log.info("Fetching specimens for AA location access type.");
      allSpecimensForAcknowledgeAndVerifyPage = customAcknowledgeVerifyRepository.fetchRequestHeadersCustom(
              sectionCode, facilityId, locationAccessType, performSiteCode, pageable
      );
    } else if (locationAccessType.equalsIgnoreCase("SA") || locationAccessType.equalsIgnoreCase(LocationAccessTypes.SS.getValue())) {
      log.info("Fetching specimens for SA or SS location access type.");
      allSpecimensForAcknowledgeAndVerifyPage = customAcknowledgeVerifyRepository.fetchSpecimenListForSAAndSS(facilityId, sectionCode, locationAccessType, performSiteCode, pageable);
    } else if (locationAccessType.equalsIgnoreCase("AS")) {
      log.info("Fetching specimens for AS location access type.");
		allSpecimensForAcknowledgeAndVerifyPage = customAcknowledgeVerifyRepository.fetchSpecimenListForAS(facilityId,
				sectionCode, locationAccessType, performSiteCode, userId, pageable);
    }

    Long totalRecords = allSpecimensForAcknowledgeAndVerifyPage.getTotalElements();
    List<Object[]> allSpecimensForAcknowledgeAndVerify = allSpecimensForAcknowledgeAndVerifyPage.getContent();
    List<Map<String, Object>> specimenListMap = new ArrayList<>();
    for (Object[] specimenList : allSpecimensForAcknowledgeAndVerify) {
      // Create a new map for each specimen and populate it
      Map<String, Object> specimenMap = new HashMap<>();
      if(specimenList.length>0) {
        specimenMap.put("specimenNumber", specimenList[0] != null ? specimenList[0] : "");
        specimenMap.put("patientId", specimenList[1] != null ? specimenList[1] : "");
        specimenMap.put("specimenRegisteredDateTime", specimenList[2] != null ? specimenList[2] : "");
        specimenMap.put("episodeType", specimenList[3] != null ? specimenList[3] : "");
        specimenMap.put("collectionDateTime", specimenList[4] != null ? specimenList[4] : "");
        specimenMap.put("patientName", specimenList[5] != null ? specimenList[5] : "");
      }

      // Add the specimen map to the result list
      specimenListMap.add(specimenMap);
    }
    int pageSize = (int) Math.min(totalRecords, pageable.getPageSize());
    int start = (int) pageable.getOffset();
    int end = (int) Math.min(start + pageSize, totalRecords);
    if (start >= totalRecords) {
      specimenListMap = new ArrayList<>();
    }
    whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, performSiteCode, locationAccessType, userId);
    Map<String, Object> specimenMap = new HashMap<>();
    specimenMap.put("content", specimenListMap);
    specimenMap.put("totalElements", totalRecords);
    specimenMap.put("pageNumber", pageable.getPageNumber());
    specimenMap.put("pageSize", pageable.getPageSize());
    specimenMap.put("totalPages", (int) Math.ceil((double) totalRecords / pageable.getPageSize()));
    log.info("Successfully fetched {} specimens.", specimenListMap.size());
    return specimenMap;
  }

  /**
   * Fetches the location access type for a given facility, section, and user.
   *
   * @param facilityId  the ID of the facility.
   * @param sectionCode the section code within the facility.
   * @param userId      the ID of the user.
   * @return the location access type as a string (e.g., "AA", "SA", "SS", "AS").
   * @throws IOException          if an I/O error occurs while making the API call.
   * @throws InterruptedException if the request is interrupted.
   */

  String getLocationAccessType(String facilityId, String sectionCode, String userId) throws IOException, InterruptedException {

    HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/getNdLocation/" + facilityId + "/" + sectionCode + "/" + userId);
    if (response.statusCode() != HttpStatus.OK.value()) {
      Map<String, String> exceptionMessage = getExceptionMessage(response.body());
      throw new BusinessException(
              exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
              exceptionMessage.get(ErrorKeyWord.ERROR_CODE) + "- "+ exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)
      );
    }
    String locationAccessType = response.body();

    // Log the received location access type
    log.debug("Received location access type: {}", locationAccessType);
    return locationAccessType;

  }

   Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
    return objectMapper.readValue(responseBody, new TypeReference<>() {});
  }

  /**
   * Fetches order test acknowledgment data from the remote order service.
   *
   * This method builds a URI with the provided query parameters and sends a GET request to the
   * "populate-tests-ack" endpoint. If the response is successful (HTTP 200), it parses and returns
   * the JSON response as a list of maps. Otherwise, it returns an empty list.
   *
   * @param specimenNo the specimen number to query
   * @param sectionCode the section code used in the request
   * @param languageId the language identifier for localization
   * @param orderId the unique identifier of the order
   * @return a list of maps containing the response data, or an empty list if the response is not successful
   * @throws IOException if there is an error during JSON parsing
   * @throws InterruptedException if the HTTP request is interrupted
   */
  private List<Map<String, Object>> fetchOrderDateTime(String specimenNo, String sectionCode, String languageId, String orderId) throws IOException, InterruptedException {
    String url = UriComponentsBuilder.fromHttpUrl(apiEndpoints.getOrder())
            .pathSegment("api", "order", "fetch-order-date")
            .queryParam("specimenNo", specimenNo)
            .queryParam("sectionCode", sectionCode)
            .queryParam("languageId", languageId)
            .queryParam("orderId", orderId)
            .toUriString();
    log.debug("Constructed URL for fetchOrderDateTime: {}", url);
    HttpResponse<String> response = apiService.makeApiCallForGet(url);
    log.info("Received response with status code: {}", response.statusCode());
    if (response.statusCode() == HttpStatus.OK.value()) {
      log.debug("Parsing response body to List<Map<String, Object>>");
      return objectMapper.readValue(response.body(), new TypeReference<List<Map<String, Object>>>() {});
    }
    log.error("Failed to fetch order date time. Status code: {}, Message: {}", response.statusCode(), response.body());
    return Collections.emptyList();
  }

  /**
   * Retrieves specimen details for acknowledgment and verification purposes.
   * This method fetches various information related to the specimen, patient, source, and perform site
   * by making multiple API calls and querying the database. The data is then returned in the form of a map.
   *
   * @param specimenNumber The specimen number for which details are required.
   * @param facilityId The facility ID where the specimen was processed.
   * @param languageId The language ID for language-specific information.
   * @param performSiteCode The code for the site where the specimen was processed, if applicable.
   * @return A map containing specimen details, patient information, source descriptions, perform site descriptions, etc.
   * @throws IOException If an error occurs while reading the API response.
   * @throws InterruptedException If the API call is interrupted.
   */

  public Map<String, Object> getSpecimenDetailsForAckAndVerify(String specimenNumber, String sectionCode, String facilityId,
                                                               String languageId, String performSiteCode,
                                                                String userId, String workStationNumber)
          throws IOException, InterruptedException {

    // Check if the specimen number exists in the rlRequestHeader table
    if (!specimenNumber.matches("\\d+")) {
      throw new InvalidSpecimenException(
              HttpStatus.NOT_FOUND.value(),
              "Specimen Number must contain only numbers: " + specimenNumber
      );
    } else if (specimenNumber.length() > 10) {
        String errorMessage = ErrorCodes.ERROR_RL1078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, languageId);
        log.error(ErrorCodes.ERROR_RL1078 + "- " + errorMessage);
        throw new BusinessException(ErrorCodes.ERROR_RL1078, errorMessage);
    } else {
      boolean specimenExists = rlRequestHeaderRepository.existsBySpecimenNo(specimenNumber);
      if (!specimenExists) {
          String errorMessage = ErrorCodes.ERROR_RL1078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, languageId);
          log.error(ErrorCodes.ERROR_RL1078 + "- " + errorMessage);
          throw new BusinessException(ErrorCodes.ERROR_RL1078, errorMessage);
      }
    }
    String episodeType = null;
    String sourceCode = null;;
    Map<String, Object> specimenDetails = new HashMap<>();

    if ("null".equalsIgnoreCase(performSiteCode)) {
      performSiteCode = null;
    }

    // Fetch the list of DetailHeaderDto
    List<DetailHeaderDTO> specimenDetailsForAckAndVerify = rlRequestHeaderRepository.findSpecimenDetailsForAckAndVerify(facilityId, sectionCode);

    // Filter the list to find the specific specimenNumber
    DetailHeaderDTO specimenDetailsList = specimenDetailsForAckAndVerify.stream()
            .filter(dto -> specimenNumber != null && specimenNumber.equalsIgnoreCase(String.valueOf(dto.getSpecimenNo())))
            .findFirst()
            .orElseThrow(() -> new SpecimenNotFoundException(HttpStatus.NOT_FOUND.value(), "Specimen number already verified: " + specimenNumber));

    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    String registeredDateTimeStr = null;
    if(specimenDetailsList.getSpecRegdDateTime() != null) {
     registeredDateTimeStr = String.valueOf(sdf.format(specimenDetailsList.getSpecRegdDateTime()));
    }
    String registeredDateTime = null;
    String priority = rlRequestHeaderRepository.findPriorityBySpecimenNo(Long.valueOf(specimenNumber));
    if (priority == null) {
      priority = "N";
    }

    if (registeredDateTimeStr != null && !registeredDateTimeStr.isEmpty()) {
      registeredDateTime = registeredDateTimeStr;
    }

    String specimenNo = String.valueOf(specimenDetailsList.getSpecimenNo());
    String orderId = specimenDetailsList.getOrderId();
    List<Map<String, Object>> fetchOrderDateTime = fetchOrderDateTime(specimenNo, sectionCode, languageId, orderId);
    String orderDateTime = null;
    if(!fetchOrderDateTime.isEmpty() ){
      Map<String, Object> orderDateTimeMap = fetchOrderDateTime.get(0); //One record for the OrderID
      orderDateTime = orderDateTimeMap.get("orderDateTime") != null ? orderDateTimeMap.get("orderDateTime").toString() : null;
    }

    String urgentIndicator = smListItemLangRepository.findUrgentIndicatorLabel(specimenDetailsList.getUrgentIndicator());
    String ndSourceType = smListItemLangRepository.findNdSourceTypeLabel(specimenDetailsList.getSourceType());

    specimenDetails.put("specimenNumber", specimenDetailsList.getSpecimenNo());
    specimenDetails.put("RegisteredDate", registeredDateTime);
	String formatedTime = null;
	if (orderDateTime != null && !orderDateTime.isEmpty()) {
		OffsetDateTime dateTime = OffsetDateTime.parse(orderDateTime);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
		formatedTime = dateTime.format(formatter);
	}
    specimenDetails.put("orderDateTime", formatedTime);
    specimenDetails.put("orderId", specimenDetailsList.getOrderId());
    specimenDetails.put("patientId", specimenDetailsList.getPatientId());
    specimenDetails.put("priority", urgentIndicator);
    specimenDetails.put("sourceType", ndSourceType);
    specimenDetails.put("requestCheck", specimenDetailsList.getRequestCheck());
    specimenDetails.put("prioritySpecimen", priority);
    String categoryNumber = specimenDetailsList.getCategoryNumber();
    specimenDetails.put("categoryCode", specimenDetailsList.getCategoryCode()!=null? specimenDetailsList.getCategoryCode():null);
    specimenDetails.put("categoryYear", specimenDetailsList.getCategoryYear()!=null?specimenDetailsList.getCategoryYear():null);
    specimenDetails.put("categoryNumber", specimenDetailsList.getCategoryNumber()!=null?specimenDetailsList.getCategoryNumber():null);
	Object[] perSiteObj = performSiteLanguageViewRepository.getPerformSiteData(Long.parseLong(specimenNo), languageId);
	Object[] obj = perSiteObj != null && perSiteObj.length > 0 ? (Object[]) perSiteObj[0] : null;
	String performSiteDescription = null;
	if ((perSiteObj != null && perSiteObj.length > 0) && (obj != null && obj.length > 0)) {
		performSiteCode = obj[0] == null ? "" : obj[0].toString();
		performSiteDescription = obj[1] == null ? "" : obj[1].toString();
	}
    specimenDetails.put("performSiteCode", performSiteCode);
    specimenDetails.put("performSiteDescription", performSiteDescription);
    specimenDetails.put("sourceCode",specimenDetailsList.getSourceCode());
    specimenDetails.put("orderTypeCode", specimenDetailsList.getOrderTypeCode());
    Optional<String> assignToOpt = rlRequestHeaderRepository.getAssignTo(specimenNumber);
    specimenDetails.put("assignTo", assignToOpt.orElse(""));
    specimenDetails.put("wsNo",workStationNumber);
    specimenDetails.put("groupTestYn", specimenDetailsList.getGroupTestYn());
    episodeType = rlRequestHeaderRepository.getEpisodeType(specimenNumber);
    sourceCode = specimenDetailsList.getSourceCode();

    if(episodeType.equalsIgnoreCase("Inpatient")){
      episodeType = "I";
    } else if (episodeType.equalsIgnoreCase("Outpatient")) {
      episodeType = "O";
    } else if (episodeType.equalsIgnoreCase("External")) {
      episodeType = "R";
    }

    if ("I".equalsIgnoreCase(episodeType) || "O".equalsIgnoreCase(episodeType) || "H".equalsIgnoreCase(episodeType)) {
      HttpResponse<String> response = apiService.makeApiCallForGet(
              apiEndpoints.getPatient() + "api/patient/inOutPatientDetails/" +
                      specimenDetailsList.getPatientId() + "/" + languageId
      );

      Map<String, Object> patientDetails = objectMapper.readValue(response.body(), Map.class);
      specimenDetails.putAll(patientDetails);
      String dateOfBirth = String.valueOf(patientDetails.get("patientDOB"));
      specimenDetails.put("dateOfBirth",convertAgeToDob(dateOfBirth));

    } else if ("R".equalsIgnoreCase(episodeType)) {
      HttpResponse<String> response = apiService.makeApiCallForGet(
              apiEndpoints.getPatient() + "api/patient/referralPatientDetailsForAckAndVerify/" +
                      specimenDetailsList.getPatientId() + "/" + languageId
      );

      Map<String, Object> patientDetails = objectMapper.readValue(response.body(), Map.class);
      specimenDetails.putAll(patientDetails);
    } else {
      specimenDetails.put("patientName", null);
    }

    HttpResponse<String> response = apiService.makeApiCallForGet(
            apiEndpoints.getPatient() + "api/patient/sourceDescriptionForAckandVerify/" +
                    episodeType + "/" + sourceCode + "/" + facilityId + "/" + languageId
    );
    Map<String, Object> sourceDescriptionMap = objectMapper.readValue(response.body(), Map.class);
    specimenDetails.put("sourceDescription", sourceDescriptionMap.get("sourceDescription"));

    if (performSiteCode != null) {
      HttpResponse<String> response1 = apiService.makeApiCallForGet(
              apiEndpoints.getPatient() + "api/patient/performSiteDescriptionForAckAndVerify/" +
                      performSiteCode + "/" +sectionCode+"/"+facilityId+"/"+ languageId+"/"+userId
      );
      Map<String, Object> performSiteDescriptionMap = objectMapper.readValue(response1.body(), Map.class);
      specimenDetails.put("performSiteDescription", performSiteDescriptionMap.get("performSiteDescription"));
    }

    String cancelledYn = specimenDetailsList.getCancelled()!=null?specimenDetailsList.getCancelled():null;

    if(YesOrNoValue.YES.getValue().equalsIgnoreCase(cancelledYn)){
      throw new BusinessException(ErrorCodes.ERROR_RL3235, ErrorCodes.ERROR_RL3235 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3235, languageId));
    }

    String getAssignTo = getAssignToValue();
    if ("Y".equalsIgnoreCase(getAssignTo)) {
      if(categoryNumber!=null) {
        specimenDetails.put("categoryCode", specimenDetailsList.getCategoryCode());
        specimenDetails.put("categoryYear", specimenDetailsList.getCategoryYear());
        specimenDetails.put("categoryNumber", specimenDetailsList.getCategoryNumber());
      }
    }

    if (specimenDetailsList.getOrderId() != null) {
      specimenDetails.put("totalDays", getOrderTotalDays(specimenDetailsList.getOrderId(), specimenDetailsList.getOrderTypeCode()));
    }

    Map<String, Object> testDetails = getTestDetails(specimenNumber, specimenDetailsList.getPatientId(), facilityId);
    List<Map<String, String>> testArray = new ArrayList<>();

    // Process test data keys in numeric order to preserve the original sequence
    List<String> testDataKeys = testDetails.keySet().stream()
        .filter(key -> key.startsWith("testData"))
        .sorted((k1, k2) -> {
            try {
                int num1 = Integer.parseInt(k1.substring(8)); // Extract number after "testData"
                int num2 = Integer.parseInt(k2.substring(8));
                return Integer.compare(num1, num2);
            } catch (NumberFormatException e) {
                return k1.compareTo(k2);
            }
        })
        .collect(Collectors.toList());

    for (String key : testDataKeys) {
        Object value = testDetails.get(key);
        if (value == null) continue;

        String data = value.toString().trim();
        if (data.isEmpty()) continue;

        // Split by the custom delimiter instead of comma
        String[] parts = data.split("\\|\\|");

        Map<String, String> testObject = new HashMap<>();
        for (String part : parts) {
            // Check if part is null or blank
            if (part == null || part.trim().isEmpty()) {
                continue;
            }
            
            // Find the first colon to split key and value
            int colonIndex = part.indexOf(':');
			if (colonIndex != -1 && colonIndex > 0) {
				String k = part.substring(0, colonIndex).trim();
				String v = part.substring(colonIndex + 1).trim();
				if ((k.equals("ProcessDate")) && (v != null) && (!v.isEmpty())) {
					SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
					SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
					Date date = null;
					try {
						if (v != null && !v.isEmpty()) {
							date = inputFormat.parse(v);
							v = outputFormat.format(date);
						}
					} catch (ParseException e) {
						log.error("Date parsing exception");
					}
				}
				testObject.put(k, v);
			}
        }

        // Only add if at least one key-value pair was found
        if (!testObject.isEmpty()) {
            testArray.add(testObject);
        }
    }

    specimenDetails.put("testArray", testArray);


    return specimenDetails;
  }

  /**
   * Converts an age string (e.g. "35Y 3M 16D") into a formatted date of birth string (yyyy-MM-dd HH:mm:ss)
   * @param age age string in format like "35Y 3M 16D"
   * @return formatted DOB string for DB, or null if input is invalid
   */
  private static String convertAgeToDob(String age) {
    if (age == null || age.trim().isEmpty()) {
      return null;
    }

    int years = 0, months = 0, days = 0;
    Matcher matcher = AGE_PATTERN.matcher(age.replaceAll("\\s+", ""));

    while (matcher.find()) {
      int value = Integer.parseInt(matcher.group(1));
      String unit = matcher.group(2);
      switch (unit) {
        case "Y": years = value; break;
        case "M": months = value; break;
        case "D": days = value; break;
      }
    }

    LocalDateTime dob = LocalDate.now()
            .minusYears(years)
            .minusMonths(months)
            .minusDays(days)
            .atStartOfDay();

    return dob.format(DB_DATE_FORMATTER);
  }

  /**
   * Retrieves the value for the "Assign To" setting from the repository.
   * If the value is null or the string "null", it returns a default value of "N".
   *
   * @return A string representing the "Assign To" value. Returns "N" if the value is null or "null".
   */

   String getAssignToValue() {
    String assignToValue = smFunctionControlRepository.getAssignToValue();
    if (assignToValue == null || assignToValue.equalsIgnoreCase("null")) {
      assignToValue = "N";
    }
    return assignToValue;
  }

  /**
   * Retrieves the total days associated with a specific order.
   * This method first fetches the order date based on the order ID and order type code,
   * then calculates the total days using the order date.
   *
   * @param orderId The ID of the order for which the total days need to be calculated.
   * @param orderTypeCode The type code of the order.
   * @return A string representing the total days associated with the order.
   */

  private String getOrderTotalDays(String orderId, String orderTypeCode) {

    String orderDate = null;
    String totalDays = null;
    orderDate = orderHistoryRepository.getOrderDate(orderId, orderTypeCode);
    totalDays = orderHistoryRepository.getTotalDays(orderDate);

    return totalDays;
  }

  /**
   * Retrieves detailed information for tests associated with a specific specimen.
   * This method fetches the test codes based on the specimen number, patient ID, and facility ID,
   * and then retrieves their descriptions and group test indicators. If a test description is not found,
   * it throws a runtime exception.
   *
   * @param specimenNumber The specimen number for which the test details are required.
   * @param patientId The ID of the patient associated with the specimen.
   * @param facilityId The ID of the facility where the specimen was processed.
   * @return A map containing test codes as keys and their corresponding descriptions and group test indicators as values.
   * @throws RuntimeException If a test description is not found for any test code.
   */

   Map<String, Object> getTestDetails(String specimenNumber, String patientId, String facilityId) {

    Map<String, Object> testDetails = new LinkedHashMap<>(); // Changed to LinkedHashMap to preserve order
    List<String> testCodes = rlRequestDetailRepository.getTestCodes(specimenNumber, patientId, facilityId);
    Optional<TestCode> testDescription;

    String vStatus;
    int i = 1;

    for (String testCode : testCodes) {
        String processdate=null;
      testDescription = testCodeRepository.getTestDescriptions(testCode);
      processdate = rlRequestDetailRepository.getProcessDate(specimenNumber, patientId, facilityId,testCode);
      if (testDescription.isPresent()) {
        // Format with a special delimiter that won't appear in the data
        testDetails.put("testData"+i, "testCode: " + testCode + "||" + "description: "+testDescription.get().getLongDesc()+"||ProcessDate:"+processdate);
        testDetails.put("groupTestYN", testDescription.get().getGroupTestYn());
        i++;

      } else {
        throw new RuntimeException("Test description not found for test code: (RL1019)" + testCode);
      }

    }
    return testDetails;
  }

  /**
   * Retrieves specimen details for registration when the specimen button is clicked.
   * This method makes an API call to fetch the form initialization details for a specific specimen
   * based on the specimen number, facility ID, language ID, and application version.
   * If the API call is successful, the returned details are added to the specimen registration details.
   *
   * @param specimenNumber The number associated with the specimen.
   * @param facilityId The ID of the facility where the specimen is processed.
   * @param languageId The language ID for language-specific details.
   * @param applicationVersion The version of the application making the request.
   * @return A map containing the specimen details for registration, or the response data if the API call fails.
   * @throws IOException If an error occurs while reading the API response.
   * @throws InterruptedException If the API call is interrupted.
   */

 public Map<String, Object> specimenButtonClick(String specimenNumber, String facilityId, String languageId, String applicationVersion) throws IOException, InterruptedException{

    Map<String, Object> specimenDetailsForRegistration = new HashMap<>();
   HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/form-init/" + specimenNumber + "/" + facilityId + "/" + languageId + "/"+ applicationVersion);
   Map<String, Object> formInitMap =  objectMapper.readValue(response.body(), Map.class);
   if (response.statusCode() != 200){
     return formInitMap;
   }
   specimenDetailsForRegistration.putAll(formInitMap);
  return specimenDetailsForRegistration;
  }


  /**
   * Updates the dependents for a given specimen in the laboratory system.
   * PROCEDURE : UPDATE_DEPENDENTS
   * This method updates the test results, handles referred tests, and manages test comments based on the provided specimen number,
   * patient ID, facility ID, section code, and other related details.
   *
   * @param specimenNo the specimen number
   * @param patientId the patient ID
   * @param facilityId the facility ID
   * @param sectionCode the section code where the test belongs
   * @param languageId the language ID for comments
   * @param userId the ID of the user making the update
   * @param specimenRegdDateTime the date and time when the specimen was registered
   * @param orderId the order ID associated with the specimen
   * @param orderTypeCode the order type code for the test
   * @throws BusinessException if an error occurs during the update process
   */


  @Transactional
  public void updateDependents( String specimenNo, String patientId, String facilityId, String sectionCode, String languageId, String userId, LocalDateTime specimenRegdDateTime, String orderId, String orderTypeCode,boolean smInstallationTabCheck, String workStationNumber) throws DataAccessException{

    List<DetailTestDTO> entireDetailTests = detailTestsCursor(patientId, specimenNo, facilityId);
    Map<String, Object> specimenDetailsMap = rlRequestHeaderRepository.findSelectedFieldsBySpecimenNo(Long.valueOf(specimenNo));
    RlTestResult rlTestResult = new RlTestResult();
    RlTestResultId id = new RlTestResultId();
    for (DetailTestDTO eachTest : entireDetailTests) {
      String groupTestCodeNew = eachTest.getTestCode() != null ? eachTest.getTestCode().toString() : null;
      List<TestCode> tests = testCodeRepository.findTestsByGroupTestCode(groupTestCodeNew);
      String vSubSection;
      String vSubSectionIND;
      Map<String, Object> testCommentsResult = new HashMap<>();
      Integer duplicateTestCountFromRegistration;
      String lExistYN;
      Integer sequenceNumber = 0;
      String allowDuplicateTestsInRegistration;
      String addedById;
      String modifiedById;
      LocalDateTime addedDate, modifiedDate;
      String code1, code2, code3, code4, comment1, comment2, comment3, comment4, numResult = "", numPrefix = "";


      String ndHmcYn = rlParamRepository.getNdHmcYNValue();
      String lHideTestYN = "N";
      Integer groupSequenceNumber = 0;
      String testCodeForSubSection = eachTest.getTestCode() != null ? eachTest.getTestCode() : null;
      addedById = specimenDetailsMap.get("addedById")!=null? specimenDetailsMap.get("addedById").toString():null;
      modifiedById = specimenDetailsMap.get("modifiedById")!=null? specimenDetailsMap.get("modifiedById").toString():null;
      Date addedDateNew = specimenDetailsMap.get("addedDate") != null ?(Date) specimenDetailsMap.get("addedDate"):null;
      Date modifiedDateNew = specimenDetailsMap.get("modifiedDate")!=null?(Date) specimenDetailsMap.get("modifiedDate"):null;
      String cancelledYN = eachTest.getCancelledYn() != null ? eachTest.getCancelledYn() : null;
      String donorSpecimenYN = specimenDetailsMap.get("donorSpecimenYn")!=null?specimenDetailsMap.get("donorSpecimenYn").toString():null;
      String patientMarker = "";
      String systemDefinedYN = eachTest.getSystemDefinedYn() != null ? eachTest.getSystemDefinedYn() : null;
      String systemDefinedIND = eachTest.getSystemDefinedInd() != null ? eachTest.getSystemDefinedInd() : null;
      String groupTestYN = eachTest.getGroupTestYn() != null ? eachTest.getGroupTestYn() : null;
      String testCode = eachTest.getTestCode() != null ? eachTest.getTestCode() : null;

      duplicateTestCountFromRegistration = smFunctionControlRepository.getDuplicateTestCount() != null ? smFunctionControlRepository.getDuplicateTestCount() : 0;
      allowDuplicateTestsInRegistration = rlSectionCtlRepository.allowDuplicateTests(facilityId, sectionCode) != null ? rlSectionCtlRepository.allowDuplicateTests(facilityId, sectionCode) : "N";

      if (systemDefinedYN != null && systemDefinedIND != null) {

        if (systemDefinedYN.equals("Y") || systemDefinedIND.equals("BTS_UNIT")) {
          lHideTestYN = "Y";
        } else {
          lHideTestYN = "N";
        }
      }

      if (groupTestYN.equals("Y")) {

        groupSequenceNumber = testCodeRepository.getSequenceNumber(testCode);


        Map<String, Object> promptedTestResults = checkForPromptedTests(testCode, facilityId);

        String groupTestFromCheckPromptTests = promptedTestResults.get("promptGroupTest") != null ? promptedTestResults.get("promptGroupTest").toString() : null;

        for (TestCode test : tests) {

          String testCodeNew = test.getTestCode();
          patientMarker = test.getPatientMarkerYn() != null ? test.getPatientMarkerYn() : "N";
          sequenceNumber = test.getSeqNo();

          if (allowDuplicateTestsInRegistration.equalsIgnoreCase("Y")) {
            lExistYN = checkTestsInRG2(testCode, groupTestCodeNew, patientId, specimenNo, facilityId);
          } else {
            lExistYN = "Y";
          }


          if ("Y".equalsIgnoreCase(lExistYN == null ? "N" : lExistYN)) {

            code1 = null;
            code2 = null;
            code3 = null;
            code4 = null;
            comment1 = null;
            comment2 = null;
            comment3 = null;
            comment4 = null;
            testCommentsResult = fetchTestComments(testCodeNew, sectionCode, languageId);


            if (!testCommentsResult.isEmpty() && testCommentsResult.size() > 0 && testCommentsResult != null) {
              code1 = (String) testCommentsResult.get("code1");
              code2 = testCommentsResult.get("code2") != null ? testCommentsResult.get("code2").toString() : null;
              code3 = testCommentsResult.get("code3") != null ? testCommentsResult.get("code3").toString() : null;
              code4 = testCommentsResult.get("code4") != null ? testCommentsResult.get("code4").toString() : null;

              comment1 = testCommentsResult.get("comment1") != null ? testCommentsResult.get("comment1").toString() : null;
              comment2 = testCommentsResult.get("comment2") != null ? testCommentsResult.get("comment2").toString() : null;
              comment3 = testCommentsResult.get("comment3") != null ? testCommentsResult.get("comment3").toString() : null;
              comment4 = testCommentsResult.get("comment4") != null ? testCommentsResult.get("comment4").toString() : null;

            }

            if (groupTestFromCheckPromptTests != null && groupTestFromCheckPromptTests.equals(testCode)) {
              numResult = eachTest.getNumericResult();
              numPrefix = eachTest.getNumericPrefix() != null ? eachTest.getNumericPrefix() : null;
            }

            vSubSectionIND = getSubSection(sectionCode, test.getTestCode());
            vSubSection = getSubSection(sectionCode, testCodeForSubSection);

            Long duplicateCount = rlDuplicateTestInsertRepository.countDuplicateTests(
                    groupTestCodeNew, specimenNo, test.getTestCode(), patientId, facilityId);


            if (duplicateTestCountFromRegistration > 0) {

              if (duplicateCount == 0) {

                id.setPatientId(patientId);
                id.setSpecimenNo(Long.valueOf(specimenNo));
                id.setTestCode(testCodeNew);
                id.setOperatingFacilityId(facilityId);
                id.setGroupTestCode(groupTestCodeNew);

                rlTestResult.setId(id);
                rlTestResult.setSectionCode(sectionCode);
                rlTestResult.setGroupSeqNo(Long.valueOf(groupSequenceNumber));
                rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setResultCommentCode1(code1);
                rlTestResult.setResultCommentDesc1(comment1);
                rlTestResult.setResultCommentCode2(code2);
                rlTestResult.setResultCommentDesc2(comment2);
                rlTestResult.setResultCommentCode3(code3);
                rlTestResult.setResultCommentDesc3(comment3);
                rlTestResult.setResultCommentCode4(code4);
                rlTestResult.setResultCommentDesc4(comment4);
                rlTestResult.setNumericResult(numResult);
                rlTestResult.setNumericPrefix(numPrefix);
                rlTestResult.setAddedById(addedById);
                rlTestResult.setModifiedById(modifiedById);
                rlTestResult.setAddedDate(addedDateNew);
                rlTestResult.setModifiedDate(modifiedDateNew);
                rlTestResult.setStatus(null);
                rlTestResult.setCancelled(cancelledYN);
                rlTestResult.setHideTest(lHideTestYN);
                rlTestResult.setAddedAtWsNo(workStationNumber);
                rlTestResult.setAddedFacilityId(facilityId);
                rlTestResult.setModifiedAtWsNo(workStationNumber);
                rlTestResult.setModifiedFacilityId(facilityId);
                rlTestResult.setDonorSpecimen(donorSpecimenYN);
                rlTestResult.setSubSectionCode(vSubSection);
                rlTestResult.setSubSectionCodeInd(vSubSectionIND);

                rlTestResultRepository.save(rlTestResult);

              }
            } else {
              id.setPatientId(patientId);
              id.setSpecimenNo(Long.valueOf(specimenNo));
              id.setTestCode(testCodeNew);
              id.setOperatingFacilityId(facilityId);
              id.setGroupTestCode(groupTestCodeNew);

              rlTestResult.setId(id);
              rlTestResult.setSectionCode(sectionCode);
              rlTestResult.setGroupSeqNo(Long.valueOf(groupSequenceNumber));
              rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
              rlTestResult.setResultCommentCode1(code1);
              rlTestResult.setResultCommentDesc1(comment1);
              rlTestResult.setResultCommentCode2(code2);
              rlTestResult.setResultCommentDesc2(comment2);
              rlTestResult.setResultCommentCode3(code3);
              rlTestResult.setResultCommentDesc3(comment3);
              rlTestResult.setResultCommentCode4(code4);
              rlTestResult.setResultCommentDesc4(comment4);
              rlTestResult.setNumericResult(numResult);
              rlTestResult.setNumericPrefix(numPrefix);
              rlTestResult.setAddedById(addedById);
              rlTestResult.setModifiedById(modifiedById);
              rlTestResult.setAddedDate(addedDateNew);
              rlTestResult.setModifiedDate(modifiedDateNew);
              rlTestResult.setStatus(null);
              rlTestResult.setCancelled(cancelledYN);
              rlTestResult.setHideTest(lHideTestYN);
              rlTestResult.setAddedAtWsNo(workStationNumber);
              rlTestResult.setAddedFacilityId(facilityId);
              rlTestResult.setModifiedAtWsNo(workStationNumber);
              rlTestResult.setModifiedFacilityId(facilityId);
              rlTestResult.setDonorSpecimen(donorSpecimenYN);
              rlTestResult.setSubSectionCode(vSubSection);
              rlTestResult.setSubSectionCodeInd(vSubSectionIND);

              rlTestResultRepository.save(rlTestResult);
            }
          }

          if (patientMarker.equalsIgnoreCase("Y")) {
            insertMpPatientMarkers(patientId, testCodeNew, facilityId, userId, workStationNumber);
          }
          handleReferredTestInsertion(testCodeNew, testCode, facilityId, specimenRegdDateTime, specimenNo, patientId, sectionCode, workStationNumber, userId, languageId);
        }
      } else {
        sequenceNumber = testCodeRepository.getSequenceNumber(eachTest.getTestCode());
        Long duplicateCount2 = rlDuplicateTestInsertRepository.countDuplicateTests(
                groupTestCodeNew, specimenNo, eachTest.getTestCode(), patientId, facilityId);
        if (allowDuplicateTestsInRegn()) {
          lExistYN = checkTestsInRG2(eachTest.getTestCode(), eachTest.getTestCode(), patientId, specimenNo, facilityId);

        } else {
          lExistYN = "Y";
        }
        if (lExistYN.equalsIgnoreCase("Y")) {
          String testCodeFromDetailTests = eachTest.getTestCode();
          String referredTestYN;
          referredTestYN = referredTestYn(testCodeFromDetailTests, facilityId);
          if (referredTestYN.equalsIgnoreCase("Y")) {
            insertReferredRequest(testCodeFromDetailTests, "N", facilityId, specimenRegdDateTime, Long.parseLong(specimenNo), patientId, sectionCode, workStationNumber, userId, languageId);
          }
          if (patientMarker.equalsIgnoreCase("Y")) {
            insertMpPatientMarkers(patientId, eachTest.getTestCode(), facilityId, userId, workStationNumber);
          }
          String referredTestYN2 = referredTestYn(eachTest.getTestCode(), facilityId);
          if (referredTestYN2.equalsIgnoreCase("Y")) {
            insertReferredRequest(eachTest.getTestCode().toString(), "N", facilityId, specimenRegdDateTime, Long.parseLong(specimenNo), patientId, sectionCode, workStationNumber, userId, languageId);
          }
          code1 = null;
          code2 = null;
          code3 = null;
          code4 = null;
          comment1 = null;
          comment2 = null;
          comment3 = null;
          comment4 = null;
          testCommentsResult = fetchTestComments(eachTest.getTestCode(), sectionCode, languageId);

          if (testCommentsResult != null && !testCommentsResult.isEmpty()) {
            code1 = testCommentsResult.get("code1") != null ? testCommentsResult.get("code1").toString() : null;
            code2 = testCommentsResult.get("code2") != null ? testCommentsResult.get("code2").toString() : null;
            code3 = testCommentsResult.get("code3") != null ? testCommentsResult.get("code3").toString() : null;
            code4 = testCommentsResult.get("code4") != null ? testCommentsResult.get("code4").toString() : null;

            comment1 = testCommentsResult.get("comment1") != null ? testCommentsResult.get("comment1").toString() : null;
            comment2 = testCommentsResult.get("comment2") != null ? testCommentsResult.get("comment2").toString() : null;
            comment3 = testCommentsResult.get("comment3") != null ? testCommentsResult.get("comment3").toString() : null;
            comment4 = testCommentsResult.get("comment4") != null ? testCommentsResult.get("comment4").toString() : null;
          }

          vSubSection = getSubSection(sectionCode, eachTest.getTestCode());
          vSubSectionIND = getSubSection(sectionCode, testCode);

          if (eachTest.getNumericResult() == null) {
            if (duplicateTestCountFromRegistration > 0) {
              if (duplicateCount2 == 0) {

                id.setPatientId(patientId);
                id.setSpecimenNo(Long.valueOf(specimenNo));
                id.setTestCode(testCode);
                id.setOperatingFacilityId(facilityId);
                id.setGroupTestCode(groupTestCodeNew);

                rlTestResult.setId(id);
                rlTestResult.setSectionCode(sectionCode);
                rlTestResult.setGroupSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setResultCommentCode1(code1);
                rlTestResult.setResultCommentDesc1(comment1);
                rlTestResult.setResultCommentCode2(code2);
                rlTestResult.setResultCommentDesc2(comment2);
                rlTestResult.setResultCommentCode3(code3);
                rlTestResult.setResultCommentDesc3(comment3);
                rlTestResult.setResultCommentCode4(code4);
                rlTestResult.setResultCommentDesc4(comment4);
                rlTestResult.setNumericResult(numResult);
                rlTestResult.setNumericPrefix(numPrefix);
                rlTestResult.setAddedById(addedById);
                rlTestResult.setModifiedById(modifiedById);
                rlTestResult.setAddedDate(addedDateNew);
                rlTestResult.setModifiedDate(modifiedDateNew);
                rlTestResult.setStatus(null);
                rlTestResult.setCancelled(cancelledYN);
                rlTestResult.setHideTest(lHideTestYN);
                rlTestResult.setAddedAtWsNo(workStationNumber);
                rlTestResult.setAddedFacilityId(facilityId);
                rlTestResult.setModifiedAtWsNo(workStationNumber);
                rlTestResult.setModifiedFacilityId(facilityId);
                rlTestResult.setDonorSpecimen(donorSpecimenYN);
                rlTestResult.setSubSectionCode(vSubSection);
                rlTestResult.setSubSectionCodeInd(vSubSection);

                rlTestResultRepository.save(rlTestResult);
              } else {
                id.setPatientId(patientId);
                id.setSpecimenNo(Long.valueOf(specimenNo));
                id.setTestCode(testCode);
                id.setOperatingFacilityId(facilityId);
                id.setGroupTestCode(groupTestCodeNew);

                rlTestResult.setId(id);
                rlTestResult.setSectionCode(sectionCode);
                rlTestResult.setGroupSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setResultCommentCode1(code1);
                rlTestResult.setResultCommentDesc1(comment1);
                rlTestResult.setResultCommentCode2(code2);
                rlTestResult.setResultCommentDesc2(comment2);
                rlTestResult.setResultCommentCode3(code3);
                rlTestResult.setResultCommentDesc3(comment3);
                rlTestResult.setResultCommentCode4(code4);
                rlTestResult.setResultCommentDesc4(comment4);
                rlTestResult.setNumericResult(eachTest.getNumericResult());
                rlTestResult.setNumericPrefix(eachTest.getNumericPrefix());
                rlTestResult.setAddedById(addedById);
                rlTestResult.setModifiedById(modifiedById);
                rlTestResult.setAddedDate(addedDateNew);
                rlTestResult.setModifiedDate(modifiedDateNew);
                rlTestResult.setStatus(null);
                rlTestResult.setCancelled(cancelledYN);
                rlTestResult.setHideTest(lHideTestYN);
                rlTestResult.setAddedAtWsNo(workStationNumber);
                rlTestResult.setAddedFacilityId(facilityId);
                rlTestResult.setModifiedAtWsNo(workStationNumber);
                rlTestResult.setModifiedFacilityId(facilityId);
                rlTestResult.setDonorSpecimen(donorSpecimenYN);
                rlTestResult.setSubSectionCode(vSubSection);
                rlTestResult.setSubSectionCodeInd(vSubSection);

                rlTestResultRepository.save(rlTestResult);

              }
            } else {
              id.setPatientId(patientId);
              id.setSpecimenNo(Long.valueOf(specimenNo));
              id.setTestCode(testCode);
              id.setOperatingFacilityId(facilityId);
              id.setGroupTestCode(groupTestCodeNew);


              rlTestResult.setId(id);
              rlTestResult.setSectionCode(sectionCode);
              rlTestResult.setGroupSeqNo(Long.valueOf(sequenceNumber));
              rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
              rlTestResult.setResultCommentCode1(code1);
              rlTestResult.setResultCommentDesc1(comment1);
              rlTestResult.setResultCommentCode2(code2);
              rlTestResult.setResultCommentDesc2(comment2);
              rlTestResult.setResultCommentCode3(code3);
              rlTestResult.setResultCommentDesc3(comment3);
              rlTestResult.setResultCommentCode4(code4);
              rlTestResult.setResultCommentDesc4(comment4);
              rlTestResult.setNumericResult(eachTest.getNumericResult());
              rlTestResult.setNumericPrefix(eachTest.getNumericPrefix());
              rlTestResult.setAddedById(addedById);
              rlTestResult.setModifiedById(modifiedById);
              rlTestResult.setAddedDate(addedDateNew);
              rlTestResult.setModifiedDate(modifiedDateNew);
              rlTestResult.setStatus(null);
              rlTestResult.setCancelled(cancelledYN);
              rlTestResult.setHideTest(lHideTestYN);
              rlTestResult.setAddedAtWsNo(workStationNumber);
              rlTestResult.setAddedFacilityId(facilityId);
              rlTestResult.setModifiedAtWsNo(workStationNumber);
              rlTestResult.setModifiedFacilityId(facilityId);
              rlTestResult.setDonorSpecimen(donorSpecimenYN);
              rlTestResult.setSubSectionCode(vSubSection);
              rlTestResult.setSubSectionCodeInd(vSubSection);

              rlTestResultRepository.save(rlTestResult);

            }
          } else {
            if (duplicateTestCountFromRegistration > 0) {
              if (duplicateCount2 == 0) {

                id.setPatientId(patientId);
                id.setSpecimenNo(Long.valueOf(specimenNo));
                id.setTestCode(testCode);
                id.setOperatingFacilityId(facilityId);
                id.setGroupTestCode(groupTestCodeNew);

                rlTestResult.setId(id);
                rlTestResult.setSectionCode(sectionCode);
                rlTestResult.setGroupSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
                rlTestResult.setResultCommentCode1(code1);
                rlTestResult.setResultCommentDesc1(comment1);
                rlTestResult.setResultCommentCode2(code2);
                rlTestResult.setResultCommentDesc2(comment2);
                rlTestResult.setResultCommentCode3(code3);
                rlTestResult.setResultCommentDesc3(comment3);
                rlTestResult.setResultCommentCode4(code4);
                rlTestResult.setResultCommentDesc4(comment4);
                rlTestResult.setNumericResult(eachTest.getNumericResult());
                rlTestResult.setNumericPrefix(eachTest.getNumericPrefix());
                rlTestResult.setAddedById(addedById);
                rlTestResult.setModifiedById(modifiedById);
                rlTestResult.setAddedDate(addedDateNew);
                rlTestResult.setModifiedDate(modifiedDateNew);
                rlTestResult.setStatus(null);
                rlTestResult.setCancelled(cancelledYN);
                rlTestResult.setHideTest(lHideTestYN);
                rlTestResult.setAddedAtWsNo(workStationNumber);
                rlTestResult.setAddedFacilityId(facilityId);
                rlTestResult.setModifiedAtWsNo(workStationNumber);
                rlTestResult.setModifiedFacilityId(facilityId);
                rlTestResult.setDonorSpecimen(donorSpecimenYN);
                rlTestResult.setSubSectionCode(vSubSection);
                rlTestResult.setSubSectionCodeInd(vSubSectionIND);

                rlTestResultRepository.save(rlTestResult);
              }
            } else {

              id.setPatientId(patientId);
              id.setSpecimenNo(Long.valueOf(specimenNo));
              id.setTestCode(testCode);
              id.setOperatingFacilityId(facilityId);
              id.setGroupTestCode(groupTestCodeNew);

              rlTestResult.setId(id);
              rlTestResult.setSectionCode(sectionCode);
              rlTestResult.setGroupSeqNo(Long.valueOf(sequenceNumber));
              rlTestResult.setTestSeqNo(Long.valueOf(sequenceNumber));
              rlTestResult.setResultCommentCode1(code1);
              rlTestResult.setResultCommentDesc1(comment1);
              rlTestResult.setResultCommentCode2(code2);
              rlTestResult.setResultCommentDesc2(comment2);
              rlTestResult.setResultCommentCode3(code3);
              rlTestResult.setResultCommentDesc3(comment3);
              rlTestResult.setResultCommentCode4(code4);
              rlTestResult.setResultCommentDesc4(comment4);
              rlTestResult.setNumericResult(eachTest.getNumericResult());
              rlTestResult.setNumericPrefix(eachTest.getNumericPrefix());
              rlTestResult.setAddedById(addedById);
              rlTestResult.setModifiedById(modifiedById);
              rlTestResult.setAddedDate(addedDateNew);
              rlTestResult.setModifiedDate(modifiedDateNew);
              rlTestResult.setStatus(null);
              rlTestResult.setCancelled(cancelledYN);
              rlTestResult.setHideTest(lHideTestYN);
              rlTestResult.setAddedAtWsNo(workStationNumber);
              rlTestResult.setAddedFacilityId(facilityId);
              rlTestResult.setModifiedAtWsNo(workStationNumber);
              rlTestResult.setModifiedFacilityId(facilityId);
              rlTestResult.setDonorSpecimen(donorSpecimenYN);
              rlTestResult.setSubSectionCode(vSubSection);
              rlTestResult.setSubSectionCodeInd(vSubSectionIND);

              rlTestResultRepository.save(rlTestResult);
            }
          }

          updateProcedureCoding(patientId, Long.valueOf(specimenNo), testCode, facilityId, "R", ndHmcYn, languageId);
          insertPromptResultText(facilityId, specimenNo, patientId, sectionCode, groupTestCodeNew, testCode, "RLTVEREQ", userId);
        }
      }

      String systemDefinedYn = eachTest.getSystemDefinedYn() == null ? Variables.VAR_N :  eachTest.getSystemDefinedYn();
      String systemDefinedInd = eachTest.getSystemDefinedInd() == null ? "!!!!" : eachTest.getSystemDefinedInd();
      if (smInstallationTabCheck && !ndHmcYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
          if (!systemDefinedYn.equals(YesOrNoValue.YES.getValue()) && !systemDefinedInd.equals("BTS_UNIT")) {
            handleSuspendTestUpdate(orderId, specimenNo, orderTypeCode, testCode, userId, languageId, eachTest.getIncludeSuspendTestYn());
          }
      }
    }
  }


   void handleSuspendTestUpdate(String orderId, String specimenNo, String orderTypeCode,
                                       String testCode, String userId, String languageId, String includeSuspendTest) throws DataAccessException{

      includeSuspendTest = includeSuspendTest == null ? Variables.VAR_N : includeSuspendTest;
      if (orderId != null && includeSuspendTest.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
        String vOrderStatusType = "35";
        String vValidYn = checkOrderStatusCode(vOrderStatusType);
        String orderStatusCode = orderStatusCodeRepository.getOrderStatusCode(vOrderStatusType);

        if ("Y".equalsIgnoreCase(vValidYn)) {
          updateOrderLineStatusRequest(specimenNo, orderId, orderTypeCode, testCode, orderStatusCode, userId);
        } else {
          throw new BusinessException(
                  ErrorCodes.ERROR_RL3244,
                  ErrorCodes.ERROR_RL3244 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId)
          );
        }

    }
  }

  private void handleReferredTestInsertion(String testCodeNew, String testCode, String facilityId,
                                           LocalDateTime specimenRegdDateTime, String specimenNo,
                                           String patientId, String sectionCode, String workStationNumber,
                                           String userId, String languageId) {

    String referredTestYn;
    log.debug("Processing referred test for testCode: {}", testCode);
    referredTestYn = referredTestYn(testCode, facilityId);
    if ("Y".equalsIgnoreCase(referredTestYn)) {
      log.debug("ReferredTestYn is YES. Inserting referred request directly.");
      insertReferredRequest(testCode, "Y", facilityId, specimenRegdDateTime, Long.parseLong(specimenNo), patientId, sectionCode, workStationNumber, userId, languageId);
    } else {
      log.debug("ReferredTestYn not explicitly YES. Fetching referredTestYn from service.");
      referredTestYn = referredTestYn(testCodeNew, facilityId);
      if ("Y".equalsIgnoreCase(referredTestYn)) {
        log.debug("Fetched referredTestYn is YES. Inserting referred request.");
        insertReferredRequest(testCodeNew, "N",facilityId, specimenRegdDateTime, Long.parseLong(specimenNo), patientId, sectionCode, workStationNumber, userId, languageId);
      } else {
        log.debug("Fetched referredTestYn is not YES. No action taken.");
      }
    }
  }

  private static LocalDateTime convertToLocalDateTime(Date date) {
    return date != null ? new java.sql.Timestamp(date.getTime()).toLocalDateTime() : null;
  }




   String checkTestsInRG2(String testCode, String groupTestCode, String patientId, String specimenNumber, String facilityId) throws DataAccessException {
    // Fetch the results from the repository
    List<Object[]> checkRG2Values = rlRequestDetailRepository.getValuesCheckRG2(patientId, specimenNumber, facilityId);
    String existYN = "N";

    // Iterate over the rows in the result set
    for (Object[] eachRGValues : checkRG2Values) {
      // Extract values from the Object[] row
      String fetchedTestCode = eachRGValues[0] != null ? eachRGValues[0].toString() : null;
      String fetchedGroupTestCode = eachRGValues[1] != null ? eachRGValues[1].toString() : null;

      // Compare the extracted values
      if (groupTestCode.equals(fetchedGroupTestCode)) {
        if (testCode.equals(fetchedTestCode)) {
          existYN = "Y";
        }
      }
    }

    return existYN;
  }


  /**
   * Retrieves detailed test information for a specific specimen.
   * This method fetches the details of a test associated with a patient and specimen number from the repository.
   * If the specimen details are found, it returns a map with the test attributes; otherwise, it returns a map with null values for each attribute.
   *
   * @param patientId The ID of the patient associated with the specimen.
   * @param specimenNumber The number associated with the specimen.
   * @param facilityId The ID of the facility where the specimen was processed.
   * @return A map containing test details such as test code, group test indicator, system-defined status, and other relevant test information.
   */

   List<DetailTestDTO> detailTestsCursor(String patientId, String specimenNumber, String facilityId) {
    return rlRequestDetailRepository.getDetailTests(facilityId, patientId, Long.valueOf(specimenNumber));
  }

  /**
   * Checks for prompted tests based on the group test code and language ID.
   *
   * @param groupTestCode the group test code
   * @param languageId the language ID for fetching the test details
   * @return a Map containing:
   *         - "promptGroupYn" (Y/N) indicating whether the test group is prompted
   *         - "promptGroupTest" the test code if prompted, otherwise null
   *         - "promptText" the text of the prompt, otherwise null
   */

  private Map<String, Object> checkForPromptedTests(String groupTestCode, String languageId) {
    Map<String, Object> result = new HashMap<>();


    List<RlTestDetailDTO> testDetails = rlTestDetailRepository.findTestDetailsByGroupTestCodeAndLanguageId(groupTestCode, languageId);

    for (RlTestDetailDTO testDetail : testDetails) {
      if ("Y".equals(testDetail.getPromptResultYn())) {
        result.put("promptGroupYn", "Y");
        result.put("promptGroupTest", testDetail.getTestCode());
        result.put("promptText", testDetail.getResultNameText());
        break;
      }
    }
    return result;
  }

  /**
   * Updates the order line status based on various parameters such as specimen number, order ID, and test code.
   *
   * @param specimenNumber the specimen number for the order line
   * @param orderId the unique identifier for the order
   * @param orderTypeCode the type code of the order
   * @param testCode the test code associated with the order
   * @param orderStatusCode the status code to be set for the order line
   * @param userId the user performing the update action
   */

  private void updateOrderLineStatusRequest(String specimenNumber, String orderId, String orderTypeCode, String testCode, String orderStatusCode, String userId) {
      // Fetch the order catalog based on the test code
    String orderCatalog = orderCatalogRepository.getOrderCatalogCode(testCode);

    if (orderCatalog == null) {
      orderCatalog = testCode;
    }

    // Fetch order line values from the repository
    OrOrderLine orderLineValues = orOrderLineRepository.getOrderLineValues(orderTypeCode, orderCatalog, orderId);

    // Log if the order line was found
    if (orderLineValues != null) {
      log.info("Order line values found for orderId: {} and orderCatalog: {}", orderId, orderCatalog);
    } else {
      log.warn("No order line values found for orderId: {} and orderCatalog: {}", orderId, orderCatalog);
    }

    String accessionNumber = orderLineValues != null ? orderLineValues.getAccessionNum() : null;
    String contOrderInd = orderLineValues != null ? orderLineValues.getContOrderInd() : null;
    String parentOrderId = orderLineValues != null ? orderLineValues.getParentOrderId() : null;
    String cancelReason = "";

    if (accessionNumber == null) {
      // Update order line when accession number is not present
      orOrderLineRepository.updateOrderLine(specimenNumber, orderStatusCode, orderId, orderTypeCode, orderCatalog, userId,LocalDateTime.now());
      log.info("Order line updated with specimen number: {} for orderId: {}", specimenNumber, orderId);
    } else {
      // Update order line status when accession number exists
      orOrderLineRepository.updateOrderLineStatus(orderStatusCode, orderId, orderTypeCode, orderCatalog, userId, LocalDateTime.now());
      log.info("Order line status updated for orderId: {} and orderCatalog: {}", orderId, orderCatalog);
    }

    // If continuing order indicator is "DS", update parent-child relationship for the order line
    if ("DS".equalsIgnoreCase(contOrderInd)) {
      updateOrderLineParentChild(orderId, orderTypeCode, contOrderInd, parentOrderId, cancelReason, userId);
      log.info("Parent-child relationship updated for orderId: {} with parentOrderId: {}", orderId, parentOrderId);
    }

  }

  /**
     * Procedure name : INSERT_RL_REFERRED_REQUEST
     * Inserts a new referred specimen request into the system.
     *
     * @param tCode the test code associated with the referred request
     * @param groupTestYn indicates whether the test is part of a group
     * @param facilityId the ID of the operating facility
     * @param specRegdDateTime the registration date and time of the specimen
     * @param specimenNo the specimen number
     * @param patientId the ID of the patient
     * @param sectionCode the section code related to the specimen
     * @param wsNo the workstation number where the request is being processed
     * @param userId the ID of the user performing the operation
 */

  @Transactional
  void insertReferredRequest(String tCode, String groupTestYn, String facilityId,
                                     LocalDateTime specRegdDateTime, Long specimenNo,
                                     String patientId, String sectionCode, String wsNo, String userId, String languageId) {
    String labCode = null;
    String unit = null;
    int leadTime = 0;
    LocalDateTime mDate = null;
    String cancelledYn = "N";
    Integer lCount;

    try {
      List<RlReferredTestCode> testCodeDetails = rlReferredTestCodeRepository.getReferredTestCodes(facilityId, tCode);

      if (!testCodeDetails.isEmpty()) {
        RlReferredTestCode details = testCodeDetails.get(0);
        labCode = details.getReferredLabCode();
        unit = details.getUnits();
        leadTime = details.getLeadTime();
        lCount = 1;

        // Calculate mDate based on the unit
        switch (unit) {
          case "MON":
            mDate = specRegdDateTime.plusMonths(leadTime);
            break;
          case "WKS":
            mDate = specRegdDateTime.plusWeeks(leadTime);
            break;
          case "DAY":
            mDate = specRegdDateTime.plusDays(leadTime);
            break;
          case "HRS":
            mDate = specRegdDateTime.plusHours(leadTime);
            break;
          case "MIN":
            mDate = specRegdDateTime.plusMinutes(leadTime);
            break;
          default:
            throw new IllegalArgumentException("Unsupported unit: " + unit);
        }
      } else if (testCodeDetails.isEmpty()) {
        lCount=0;
      } else if (testCodeDetails.size()>1) {
        lCount=2;

      }

    } catch (RuntimeException e) {
      // Handle exceptions
      throw  new BusinessException(ErrorCodes.ERROR_SY0127, ErrorCodes.ERROR_SY0127 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId ));
    }

    // Check if specimen already exists
    long specimenCount = referredSpecimenRepository.countByFacilitySpecimenTestSection(
            facilityId, specimenNo, tCode, sectionCode);

    if (specimenCount == 0) {
      // Check if request is cancelled

      Optional<String> cancelled = rlRequestDetailRepository
              .findCancelledYn( patientId, specimenNo, facilityId, tCode);
      cancelledYn = cancelled.orElse("N");


      ReferredSpecimen newSpecimen = new ReferredSpecimen();
      newSpecimen.setOperatingFacilityId(facilityId);
      newSpecimen.setReferredLabCode(labCode);
      newSpecimen.setTestCode(tCode);
      newSpecimen.setSectionCode(sectionCode);
      newSpecimen.setSpecimenNo(specimenNo);
      newSpecimen.setPatientId(patientId);
      newSpecimen.setGroupTestYn(groupTestYn);
      newSpecimen.setCancelledYn(cancelledYn);
      newSpecimen.setAddedById(userId);
      newSpecimen.setModifiedById(userId);
      newSpecimen.setAddedDate(LocalDateTime.now());
      newSpecimen.setModifiedDate(LocalDateTime.now());
      newSpecimen.setAddedFacilityId(facilityId);
      newSpecimen.setModifiedFacilityId(facilityId);
      newSpecimen.setAddedAtWsNo(wsNo);
      newSpecimen.setModifiedAtWsNo(wsNo);

      referredSpecimenRepository.save(newSpecimen);
    }
  }


  /**
   * Inserts patient marker records into the system for a specified test code and patient ID.
   * The method performs the following actions:
   * 1. Checks if a marker exists for the patient and test code. If not, it inserts a new marker.
   * 2. Checks if a result with the type "RC" exists for the given patient and test code. If not, it inserts a new "RC" result.
   *
   * @param patientId the ID of the patient for whom the markers are being inserted
   * @param testCode the test code associated with the patient markers
   * @param facilityId the ID of the facility where the patient markers are being inserted
   * @param userId the ID of the user performing the operation
   */


   void insertMpPatientMarkers(String patientId, String testCode, String facilityId, String userId, String workStationNumber) {
    log.info("Attempting to insert patient markers for patientId: {}, testCode: {}, facilityId: {}", patientId, testCode, facilityId);

    long countNM = rlPatientMarkersRepository.insertMpPatientMarkers(patientId, testCode);
    log.debug("Count of existing NM markers for patientId: {}, testCode: {} is {}", patientId, testCode, countNM);

    String addedById = null;
    String modifiedById = null;
    LocalDateTime addedDate = null;
    LocalDateTime modifiedDate = null;

    if (countNM == 0) {
      log.info("No NM markers found for patientId: {}, testCode: {}. Inserting a new patient marker.", patientId, testCode);
      rlPatientMarkersRepository.insertPatientMarker(
              patientId,
              testCode,
              addedById,
              modifiedById,
              addedDate,
              modifiedDate,
              workStationNumber,
              facilityId,
              workStationNumber,
              facilityId
      );
      log.debug("Inserted NM marker for patientId: {}, testCode: {}", patientId, testCode);
    }

    long countRC = rlPatientMarkersRepository.countByPatientIdAndTestCodeAndResultTypeIndRC(patientId, testCode);
    log.debug("Count of existing RC markers for patientId: {}, testCode: {} is {}", patientId, testCode, countRC);

    if (countRC == 0) {
      log.info("No RC markers found for patientId: {}, testCode: {}. Inserting a new patient marker with result type RC.", patientId, testCode);
      rlPatientMarkersRepository.insertPatientMarkerWithResultTypeInd(
              patientId,
              testCode,
              "RC",
              userId,
              userId,
              LocalDateTime.now(),
              LocalDateTime.now(),
              workStationNumber,
              facilityId,
              workStationNumber,
              facilityId
      );
      log.debug("Inserted RC marker for patientId: {}, testCode: {}", patientId, testCode);
    }

    log.info("Completed processing for patientId: {}, testCode: {}, facilityId: {}", patientId, testCode, facilityId);

  }

  /**
   * Checks if a test code is referred for a given operating facility.
   *
   * This method queries the `RlReferredTestCode` repository to determine if a test code
   * is referred for the specified operating facility. If the test is referred, it returns "Y";
   * otherwise, it returns "N". In case of an exception, it logs the error and returns "N".
   *
   * @param testCode the test code to check
   * @param operatingFacilityId the ID of the operating facility
   * @return "Y" if the test code is referred, "N" otherwise
   */

  String referredTestYn(String testCode, String operatingFacilityId) {
    String lReferredTestYn = "N";

    Optional<RlReferredTestCode> referredTest = rlReferredTestCodeRepository.findByOperatingFacilityIdAndTestCode(operatingFacilityId, testCode);
    if (referredTest.isPresent()) {
      lReferredTestYn = "Y";
    }

    // Log the case where no result was found or if there's any issue during the check
    if (referredTest.isEmpty()) {
      log.warn("No referred test found for testCode: {} and operatingFacilityId: {}", testCode, operatingFacilityId);
    }

    return lReferredTestYn;
  }



  /**
   * Updates the procedure coding for a given patient, specimen, and test based on order catalog and procedure link.
   *
   * This method updates the procedure code in either the request details or test results based on the values of
   * various parameters such as test code, patient ID, specimen number, and procedure link applicability.
   * It also checks for alternative order catalog details if required.
   *
   * @param patientId the ID of the patient
   * @param specimenNumber the specimen number
   * @param testCode the test code
   * @param facilityId the ID of the facility
   * @param reqDetOrTestReult determines if the update is for request details or test results ("Q" or "R")
   * @param pHmcYn indicates whether the procedure is PHMC (not used in the current method logic)
   */

  private void updateProcedureCoding(String patientId, Long specimenNumber, String testCode, String facilityId, String reqDetOrTestReult, String pHmcYn, String languageId) {

    String orderCatalogCode;
    String procedureLinkApplicable;
    String termSetId = null;
    String termSetCode = null;

    try {

      Object[] orderCatalogValues = orderCatalogRepository.getOrderCatalogValues(testCode);

      // Fetch order catalog values
      if (orderCatalogValues != null) {
        orderCatalogCode = orderCatalogValues.length > 0 && orderCatalogValues[0] != null ? orderCatalogValues[0].toString() : null;
        procedureLinkApplicable = orderCatalogValues.length > 1 && orderCatalogValues[1] != null ? orderCatalogValues[1].toString() : null;
        termSetId = orderCatalogValues.length > 2 && orderCatalogValues[2] != null ? orderCatalogValues[2].toString() : null;
        termSetCode = orderCatalogValues.length > 3 && orderCatalogValues[3] != null ? orderCatalogValues[3].toString() : null;
      } else {
        orderCatalogCode = null;
        procedureLinkApplicable = null;
      }

      // Fetch alternative catalog values if necessary
      if (termSetId == null && termSetCode == null && orderCatalogCode != null) {
        Object[] catalogValues = orOrderCatalogProcLinkRepository.getalernativeOrderCatalogDetails(orderCatalogCode);
        if(catalogValues!=null) {
          termSetId = catalogValues.length > 0 && catalogValues[0] != null ? catalogValues[0].toString() : null;
          termSetCode = catalogValues.length > 1 && catalogValues[1] != null ? catalogValues[1].toString() : null;
        }
      }

      // Update procedure code if applicable
      if ("P".equalsIgnoreCase(procedureLinkApplicable) || "R".equalsIgnoreCase(procedureLinkApplicable)) {
        if (termSetId != null && termSetCode != null) {
          if ("Q".equalsIgnoreCase(reqDetOrTestReult)) {
            rlRequestDetailRepository.updateProcedureCode(termSetId, termSetCode, patientId, String.valueOf(specimenNumber), testCode, facilityId);
          } else if ("R".equalsIgnoreCase(reqDetOrTestReult)) {
            rlTestResultRepository.updateProcCode(termSetId, termSetCode, String.valueOf(specimenNumber), facilityId, testCode);
          }
        }
      }

    } catch (Exception e) {
      log.error("Error occurred while updating procedure coding for patientId: {}, specimenNumber: {}, testCode: {}: {}", patientId, specimenNumber, testCode, e.getMessage());
      throw new BusinessException(ErrorCodes.ERROR_RL7124, ErrorCodes.ERROR_RL7124 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7124, languageId));
    }
  }


  private boolean allowDuplicateTestsInRegn() {
    return true;
  }



  /**
   * Retrieves the subsection code for a given section code and test code.
   *
   * This method queries the test code repository to find the sub-section code that corresponds
   * to the given section code and test code. If no sub-section is found, it returns null.
   *
   * @param sectionCode the section code associated with the test
   * @param testCode the test code for which the sub-section is being fetched
   * @return the sub-section code if found, otherwise null
   */
  private String getSubSection(String sectionCode, String testCode) {

    String subSection = null;

    // Query the repository to fetch the sub-section code
    subSection = testCodeRepository.getSubSectionCode(sectionCode, testCode);

    return subSection;
  }

  /**
   * Fetches allowable test comments based on test code, section code, and language ID.
   *
   * This method retrieves the allowable comment codes and associated comments for a given
   * test code, section code, and language ID. The results are stored in a map with keys
   * representing comment codes and values representing the respective comments.
   *
   * @param testCode the test code associated with the comments
   * @param sectionCode the section code related to the test
   * @param languageId the language ID to fetch localized comments
   * @return a map containing the allowable comment codes and their corresponding comments
   */
   Map<String, Object> fetchTestComments(String testCode, String sectionCode, String languageId) {

    Map<String, Object> commentMap = new HashMap<>();
    int count = 0;

    List<Object[]> records = rlAllowableCommentCodeRepository.findAllowableCommentCodes(testCode, sectionCode, languageId);

    for (Object[] record : records) {
      String allowableCommentCode = record[0] != null ? record[0].toString() : null;
      String resultComment = record[1] != null ? record[1].toString() : null;
      count++;

      // Map the allowable comment codes and comments based on count
      switch (count) {
        case 1:
          commentMap.put("code1", allowableCommentCode);
          commentMap.put("comment1", resultComment);
          break;
        case 2:
          commentMap.put("code2", allowableCommentCode);
          commentMap.put("comment2", resultComment);
          break;
        case 3:
          commentMap.put("code3", allowableCommentCode);
          commentMap.put("comment3", resultComment);
          break;
        case 4:
          commentMap.put("code4", allowableCommentCode);
          commentMap.put("comment4", resultComment);
          break;
        default:
          break;
      }
    }

    return commentMap;
  }

  /**
   * Inserts prompt result text and SNOMED codes for a given test based on test and specimen details.
   * procedure : RL_INSERT_PROMPT_RESULT_TEXT
   * This method processes and inserts result text and SNOMED codes for a given patient, specimen,
   * and test code. It checks for existing records in the database and avoids duplicates. If no duplicates
   * are found, it creates and saves new `RlResultText` and `RlResultSnomed` entities.
   *
   * The method also handles the retrieval of additional information such as SNOMED marker codes and
   * serial numbers, and updates the database with the new result texts and SNOMED codes.
   *
   * @param operatingFacilityId the ID of the operating facility where the procedure is performed
   * @param specimenNo the specimen number for the test
   * @param patientId the patient ID associated with the specimen
   * @param sectionCode the section code for the test
   * @param groupTestCode the group test code associated with the test
   * @param testCode the test code for the procedure
   * @param functionId the function ID to indicate the role or action in the system
   * @param userId the ID of the user performing the action
   */

   void insertPromptResultText(
          String operatingFacilityId,
          String specimenNo,
          String patientId,
          String sectionCode,
          String groupTestCode,
          String testCode,
          String functionId,
          String userId) {

    String textBlockYn = "N";
    String snomedYn = "N";
    Long nextSerialNo = 0L;
    String snomedMarkerCode1 = null;
    String snomedMarkerCode2 = null;
    boolean lvDuplicateExistsYN = false;


    Optional<Object[]> getTextBlockYN = testCodeRepository.getTextBlockYN(testCode);
    if (getTextBlockYN.isPresent()) {
      Object[] data = getTextBlockYN.get();
      if (data != null && data.length >= 2) {
        snomedYn = data[1] != null ? (String) data[1] : "N";
      } else {
        textBlockYn = "N";
        snomedYn = "N";
      }


      List<RlResultTextCode> promptResultTexts = rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode(testCode, sectionCode);

      for (RlResultTextCode resultTextCode : promptResultTexts) {

        List<RlResultTextCode> resultTextCodes = rlResultCodeRepository.findRlResultTextCodeByTestCodeAndSectionCode(testCode, sectionCode);

        List<RlResultText> specResultTexts = rlResultTextRepository.getCSpecimenResultCursor(patientId, specimenNo, operatingFacilityId, groupTestCode, testCode); // Define this in your repository

        for (RlResultTextCode resultText : resultTextCodes) {

          for (RlResultText specResultText : specResultTexts) {
            if (specResultText.getResultTextCode().equals(resultText.getResultTextCode())) {
              lvDuplicateExistsYN = true;
            }
            nextSerialNo = specResultText.getSerialNo();
          }


          nextSerialNo = nextSerialNo + 1;
          if (lvDuplicateExistsYN) {

            RlResultText newResultText = new RlResultText();
            newResultText.setOperatingFacilityId(operatingFacilityId);
            newResultText.setSpecimenNo(specimenNo);
            newResultText.setPatientId(patientId);
            newResultText.setGroupTestCode(groupTestCode);
            newResultText.setTestCode(testCode);
            newResultText.setResultTextCode(resultText.getResultTextCode());
            newResultText.setResultText(resultText.getResultText());
            newResultText.setHideTextYn(null);
            newResultText.setUserMarkerCode(null);
            newResultText.setCancerRegisterYn(resultText.getCancerRegisterYn());
            newResultText.setDiagnosisYn(resultText.getDiagnosisYn());
            newResultText.setSerialNo(nextSerialNo);
            newResultText.setAddedById(userId);
            newResultText.setModifiedById(userId);
            newResultText.setAddedDate(LocalDateTime.now());
            newResultText.setModifiedDate(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
            newResultText.setAddedAtWsNo(null);
            newResultText.setAddedFacilityId(operatingFacilityId);
            newResultText.setModifiedAtWsNo(null);
            newResultText.setModifiedFacilityId(operatingFacilityId);

            rlResultTextRepository.save(newResultText);
          }

          if (!"N".equalsIgnoreCase(snomedYn)) {
            List<Object[]> snomedPairs = rlTextSnomedPairRepository.cursorRlTextSnomedPair(resultText.getResultTextCode(), sectionCode);

            for (Object[] snomedPair : snomedPairs) {
              String snomedCode1 = (String) snomedPair[0];
              String snomedCode2 = (String) snomedPair[1];

              lvDuplicateExistsYN = false;

              List<RlResultSnomed> resultSnomeds = rlResultSnomedRepository.findSnomedCodeByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
                      patientId, specimenNo, operatingFacilityId, groupTestCode, testCode);

              for (RlResultSnomed resultSnomed : resultSnomeds) {
                String specSnomedCode1 = resultSnomed.getSnomedCode();
                String specSnomedCode2 = resultSnomed.getSnomedCode2();

                if ((specSnomedCode1.equals(snomedCode1) && specSnomedCode2.equals(snomedCode2)) ||
                        (specSnomedCode1.equals(snomedCode2) && specSnomedCode2.equals(snomedCode1))) {
                  lvDuplicateExistsYN = true; // Duplicate exists
                }

                nextSerialNo = resultSnomed.getSerialNo();
              }

              nextSerialNo++;

              if (!lvDuplicateExistsYN) {
                snomedMarkerCode1 = getSnomedMarkerCode(snomedCode1);
                snomedMarkerCode2 = getSnomedMarkerCode(snomedCode2);

                // Create a new RlResultSnomed entity
                RlResultSnomed newResultSnomed = new RlResultSnomed();
                newResultSnomed.setOperatingFacilityId(operatingFacilityId);
                newResultSnomed.setSpecimenNo(specimenNo);
                newResultSnomed.setPatientId(patientId);
                newResultSnomed.setGroupTestCode(groupTestCode);
                newResultSnomed.setTestCode(testCode);
                newResultSnomed.setSnomedCode(snomedCode1);
                newResultSnomed.setSnomedMarkerCode1(snomedMarkerCode1);
                newResultSnomed.setUserMarkerCode1(null);
                newResultSnomed.setSnomedCode2(snomedCode2);
                newResultSnomed.setSnomedMarkerCode2(snomedMarkerCode2);
                newResultSnomed.setUserMarkerCode2(null);
                newResultSnomed.setSerialNo(nextSerialNo);
                newResultSnomed.setAddedById(userId);
                newResultSnomed.setModifiedById(userId);
                newResultSnomed.setAddedDate(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
                newResultSnomed.setModifiedDate(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
                newResultSnomed.setAddedAtWsNo(null);
                newResultSnomed.setAddedFacilityId(operatingFacilityId);
                newResultSnomed.setModifiedAtWsNo(null);
                newResultSnomed.setModifiedFacilityId(operatingFacilityId);

                rlResultSnomedRepository.save(newResultSnomed);
              }
            }
          }
        }
      }
    }
  }

  /**
   * Retrieves the SNOMED marker code for the provided SNOMED code from the repository.
   *
   * This method interacts with the `rlSnomedCodeRepository` to fetch the corresponding
   * SNOMED marker code for a given SNOMED code. If the SNOMED code is not found in the repository,
   * or if an error occurs during the process, it returns {@code null}.
   *
   * @param snomedCode the SNOMED code for which the marker code needs to be fetched
   * @return the SNOMED marker code associated with the provided SNOMED code, or {@code null} if not found or an error occurs
   */

   String getSnomedMarkerCode(String snomedCode) {

      return rlSnomedCodeRepository.getSnomedMarkerCode(snomedCode);
  }

  void checkAndGetValidTests(){
  }

  /**
   * Removes a specimen entry from the RL_SPECIMENS_FOR_VERIFY table based on the given specimen number.
   *
   * <p>This method deletes the specimen with the provided specimen number from the repository.
   * It logs the deletion event for debugging purposes. If the specimen number is invalid or
   * the deletion fails, an exception will be thrown to propagate the error.
   *
   * @param specimenNo the specimen number to be deleted (must be a valid numeric string)
   * @throws NumberFormatException if the provided specimen number cannot be converted to a Long
   * @throws IllegalArgumentException if the repository fails to delete the specimen
   */

   void removeSpecimen(String specimenNo) {
    if (specimenNo == null || specimenNo.trim().isEmpty()) {
      log.error("Failed to remove specimen: Specimen number is null or empty");
      throw new IllegalArgumentException("Specimen number cannot be null or empty");
    }

    log.info("Attempting to delete specimen with specimen number: {}", specimenNo);

    rlSpecimensForVerifyRepository.deleteBySpecimenNo(Long.valueOf(specimenNo));

    log.info("Specimen with specimen number {} deleted successfully from RL_SPECIMENS_FOR_VERIFY table", specimenNo);
  }

  public String getErrorMessageByErrorCode(String errorCode,String languageId) {
    String errorMessage;
    try {
      errorMessage = smMessageViewRepository.getErrorMessage(errorCode,languageId);
    } catch (Exception e) {
      log.error(
              "Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e
      );
      errorMessage = "An unexpected error occurred while processing the request.";
    }
    return errorMessage;
  }


  /**
   * Retrieves the category year based on the category code, section code, language ID, and facility ID.
   *
   * <p>This method calculates the year based on the reset interval retrieved from the category details.
   * If the status of the category is invalid, a {@link BusinessException} is thrown with an appropriate error code.</p>
   *
   * @param categoryCode the code representing the category
   * @param sectionCode  the code representing the section
   * @param languageId   the ID of the language
   * @param facilityId   the ID of the facility
   * @return the calculated category year as a {@link String}, based on the reset interval
   * @throws BusinessException if the category status is invalid (e.g., "S" or "N")
   */

  public Map<String, String> getCategoryYear(String categoryCode, String sectionCode, String languageId, String facilityId) {

      if (categoryCode == null || categoryCode.equalsIgnoreCase("null")) {
          log.error("Category code is null");
          throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "Category code cannot be null");
      }

      categoryCode = categoryCode.toUpperCase();

      Map<String, Object> categoryDetails = getCateGoryDescription(categoryCode, sectionCode, languageId, facilityId);

      if (categoryDetails == null) {
          log.error("Invalid category status 'N' for categoryCode={}", categoryCode);
          throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL6007 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, languageId));
      }

      String status = categoryDetails.get("status") != null ? categoryDetails.get("status").toString() : "N";

      if ("S".equalsIgnoreCase(status)) {
          log.error("Invalid category status 'S' for categoryCode={}", categoryCode);
          throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL6008 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6008, languageId));
      } else if ("N".equalsIgnoreCase(status)) {
          log.error("Invalid category status 'N' for categoryCode={}", categoryCode);
          throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL6007 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, languageId));
      }

      String resetInterval = categoryDetails.get("resetNumInterval") != null
          ? categoryDetails.get("resetNumInterval").toString()
          : null;

      String categoryYear = null;
      String categoryNo;
      String isCategoryYearUpdate = Variables.VAR_N;
      LocalDateTime currentDate = instrumentLabelPrintRepository.getCurrentDateFromDB();

      if(resetInterval == null && categoryYear == null) {
        categoryYear = currentDate.format(DateTimeFormatter.ofPattern("yyyy"));
        isCategoryYearUpdate = Variables.VAR_Y;
      } else if(resetInterval != null && categoryYear == null){
        categoryNo = instrumentLabelPrintRepository.getCategoryNo() != null ? instrumentLabelPrintRepository.getCategoryNo() : "N";
        if("Y".equalsIgnoreCase(categoryNo) && "YY".equalsIgnoreCase(resetInterval)){
          categoryYear = currentDate.format(DateTimeFormatter.ofPattern("yy"));
        } else {
          categoryYear = currentDate.format(DateTimeFormatter.ofPattern("MMyy"));
        }
      }

      String autoGenCategoryYn = rlSectionCtlRepository.findAutoGenCategoryYn(facilityId, sectionCode);
      log.debug("AutoGenCategoryYn flag: {}", autoGenCategoryYn);

      Map<String, String> responseMap = new HashMap<>();
      responseMap.put("CategoryYear", categoryYear);
      responseMap.put("isCategoryYearUpdate", String.valueOf(isCategoryYearUpdate));
      responseMap.put("autoGenCategoryYn", autoGenCategoryYn);
      return responseMap;
  }


    /**
   * Retrieves category description details for the given category, section, language, and facility.
   *
   * Referred procedure - GET_CATEGORY_DESC
   *
   * @param categoryCode the code representing the category
   * @param sectionCode  the code representing the section
   * @param languageId   the ID of the language
   * @param facilityId   the ID of the facility
   * @return a map containing category details such as description, status, printSpecimenLabelForCategoryYN,
   *        and resetNumInterval, or {@code null} if no details are found.
   * @throws BusinessException if there is an issue retrieving category details or if the data is invalid.
   */
    Map<String, Object> getCateGoryDescription(String categoryCode, String sectionCode, String languageId, String facilityId) {


    // Retrieve category details from the repository
    Object[] categoryDetailsAll = sectionDetailRepository.getCategoryDetailsForCategoryYear(categoryCode, sectionCode, languageId, facilityId);

    // Check if any data is retrieved
    if (categoryDetailsAll == null || categoryDetailsAll.length == 0) {
      log.warn("No category details found for categoryCode={}, sectionCode={}, languageId={}, facilityId={}",
              categoryCode, sectionCode, languageId, facilityId);
      return null;
    }
    // Extract details from the first element
    Object[] categoryDetailsEach = (Object[]) categoryDetailsAll[0];
    if (categoryDetailsEach != null) {
      Map<String, Object> categoryDetails = new HashMap<>();
      categoryDetails.put("description", categoryDetailsEach[0] != null ? categoryDetailsEach[0].toString() : "");
      categoryDetails.put("status", categoryDetailsEach[1] != null ? categoryDetailsEach[1].toString() : "N");
      categoryDetails.put("printSpecimenLabelForCategoryYN", categoryDetailsEach[2] != null ? categoryDetailsEach[2].toString() : "");
      categoryDetails.put("resetNumInterval", categoryDetailsEach[3] != null ? categoryDetailsEach[3].toString() : "");

      log.info("Successfully fetched category details: {}", categoryDetails);
      return categoryDetails;
    } else {
      log.warn("Category details are null for categoryCode={}, sectionCode={}, languageId={}, facilityId={}",
              categoryCode, sectionCode, languageId, facilityId);
      return null;
    }
  }

  /**
   * Retrieves the location access type for a given section, facility, and user, and determines
   * whether the site should be enabled or disabled based on the access type.
   * procedures: GET_LOC_ACCESS_TYPE
   *
   * @param sectionCode The section code within the facility.
   * @param facilityId  The ID of the facility.
   * @param user        The username or identifier of the user requesting access.
   * @return A map containing the location access type and the enable/disable status for the site.
   */
  @Override
  public Map<String, Object> getLocAccessType(String sectionCode, String facilityId, String user) {
    Map<String, Object> result;
    String ndLocAccessType = rlRequestHeaderRepository.findLocationAccessBySectionCodeAndUser(facilityId, user,
            sectionCode);
    if (Variables.VAR_SA.equals(ndLocAccessType) || Variables.VAR_SS.equals(ndLocAccessType)) {
      result = setEnableDisableSite(Variables.VAR_Y);
    } else {
      result = setEnableDisableSite(Variables.VAR_N);
    }
    result.put("ndLocAccessType", ndLocAccessType);
    return result;
  }

  /**
   * Sets the enable/disable status for the site based on the given key.
   *
   * @param key The key determining whether the site should be enabled or disabled.
   *            If the key is "Y", the site is enabled; otherwise, it is disabled.
   * @return A map containing the site code and the corresponding properties indicating whether the site is enabled or not.
   */
  private Map<String, Object> setEnableDisableSite(String key) {
    Map<String, Object> result = new HashMap<>();
    if (Variables.VAR_Y.equals(key)) {
      result.put("performSiteCode", new ItemPropertyDTO(true, true, true, true));
    } else {
      result.put("performSiteCode", new ItemPropertyDTO(false, false, false, false));
    }
    return result;
  }//PRINT_ALIQUOT_LABEL
  /**
   * Prints aliquot labels for a specified test code and specimen.
   *
   * This method checks if there are any tests with aliquot_label_yn='Y' for the given
   * test code and specimen number, retrieves printer configuration, and submits the
   * print request to the report server if appropriate.
   *
   * @param testCode the test code for which to print aliquot labels
   * @param noOfLabels the number of labels to print
   * @param specimenNo the specimen number
   * @param facilityId the facility ID
   * @param userId the user ID
   * @param workstationNo the workstation number
   * @param sectionCode the section code
   * @throws IllegalArgumentException if any required parameter is invalid
   * @throws DataAccessException if there is an error accessing the database
   * @throws Exception if any other error occurs during processing
   */
  public void printAliquotLabel(String testCode, int noOfLabels, String specimenNo,
                                String facilityId, String userId, String workstationNo,
                                String sectionCode) throws DataAccessException, IOException, InterruptedException {
    log.debug("Starting aliquot label printing for testCode={}, specimenNo={}, facilityId={}",
            testCode, specimenNo, facilityId);

    // Validate required fields
    validateRequiredField(testCode, "testCode");
    validateRequiredField(specimenNo, "specimenNo");
    validateRequiredField(facilityId, "facilityId");
    validateRequiredField(userId, "userId");
    validateRequiredField(sectionCode, "sectionCode");

    if (noOfLabels <= 0) {
      log.error("Invalid number of labels: {}", noOfLabels);
      throw new IllegalArgumentException("Number of labels must be greater than zero");
    }

    int count = rlRequestDetailRepository.getAliquotLabelCount(testCode, specimenNo, facilityId);
    log.debug("Found {} tests with aliquot_label_yn='Y'", count);

    if (count > 0) {
      String printerType = "3";
      List<SyOnlinePrintId> printerIds = syOnlinePrintIdRepository.findByPrinterType(printerType);

      if (printerIds != null && !printerIds.isEmpty()) {
        printerType = printerIds.get(0).getOnlinePrintName();
        log.debug("Retrieved printerType from DB: {}", printerType);
      } else {
        log.warn("No printer found for printerType: {}", printerType);
      }

      String reportExecInd = "PC";
      String toPrintYn = "Y";
      String programId = "RLRALILB";

      Map<String, Object> flags = rlReportsRepository.getReportPrintFlags();
      if (flags != null) {
        if (flags.get("printYn") != null) {
          toPrintYn = (String) flags.get("printYn");
        }
        if (flags.get("reportExecInd") != null) {
          reportExecInd = (String) flags.get("reportExecInd");
        }
      }
      log.debug("Using report settings: toPrintYn={}, reportExecInd={}", toPrintYn, reportExecInd);

      if ("RC".equalsIgnoreCase(reportExecInd) || "RS".equalsIgnoreCase(reportExecInd)) {
        log.info("Submitting to report server for programId={}", programId);
        submitToReportServer(programId, noOfLabels, sectionCode, facilityId,
                specimenNo, userId, workstationNo, testCode);
      } else {
        log.debug("Not submitting to report server, reportExecInd={} not in (RC, RS)",
                reportExecInd);
      }
    } else {
      log.info("No tests with aliquot_label_yn='Y' found, skipping label printing");
    }

    log.debug("Completed aliquot label printing for testCode={}, specimenNo={}",
            testCode, specimenNo);
  }

  /**
   * Procedure : WHEN_VALIDATE_ITEM(Assign to user)
   * Validates whether a specimen item can be assigned to a specific user or role.
   *
   * @param assignTo            The identifier of the user or role to whom the item is being assigned.
   * @param specimenNo          The unique identifier of the specimen to be assigned.
   * @param sectionCode         The code representing the section or department involved.
   * @param facilityId          The identifier of the facility where the assignment is taking place.
   * @param languageId          The language identifier used for localization purposes.
   * @param applicationVersion  The version of the application making the request.
   * @throws DataAccessException  if a data access error occurs while retrieving or validating information
   * @return A map containing the validation results, including any relevant status, messages, or error details.
   */
  public Map<String, Object> whenValidateItemForAssignTo(String assignTo, String specimenNo, String sectionCode, String facilityId, String languageId, String applicationVersion) throws DataAccessException {
    log.debug("Start method whenValidateItemForAssignTo with assignTo={}, specimenNo={}, sectionCode={}, facilityId={}, languageId={}, applicationVersion={}", assignTo, specimenNo, sectionCode, facilityId, languageId, applicationVersion);
    boolean alertMessageExist = false;
    String alertMessage = null;
    String pAssignTo = getPAssignTo() != null ? getPAssignTo() : Variables.VAR_N;
    log.debug("Retrieved pAssignTo={}", pAssignTo);
    if (assignTo != null) {
      if (Variables.VAR_N.equals(pAssignTo)) {
        log.debug("pAssignTo is VAR_N, proceeding to processAssignTo");
        processAssignTo(assignTo, sectionCode, facilityId, languageId, applicationVersion);
      } else {
        String mUserId = getMUserId(specimenNo, sectionCode, facilityId);
        log.debug("Retrieved mUserId={}", mUserId);
        if (mUserId != null) {
          if (!assignTo.equals(mUserId)) {
            log.debug("assignTo ({}) does not match mUserId ({}), setting alert", assignTo, mUserId);
            alertMessageExist = true;
            /*
            This is the message we receive for error code RL7765: The display user entered is %1.
            Please select from LOV to change. Will be replaced %1 with mUserId to display the correct alert message.
             */
            String getAlertErrorMessage = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7765, languageId);
            alertMessage = getAlertErrorMessage.replace("%1", mUserId);
            log.debug("Alert message: {}", alertMessage);
          }
        } else {
          String errorMsg = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7764, languageId);
          log.error("Error Message RL7764: {}", errorMsg);
          throw new BusinessException(
                  String.valueOf(HttpStatus.NOT_FOUND.value()),
                  ErrorCodes.ERROR_RL7764 + "- " + errorMsg
          );
        }
      }
    }
    Map<String, Object> alertMessageMap = new HashMap<>();
    alertMessageMap.put("isAlert", alertMessageExist);
    if (alertMessageExist) {
      alertMessageMap.put("message", alertMessage);
    }
    log.debug("Returning alertMessageMap: {}", alertMessageMap);
    return alertMessageMap;
  }

  /**
   * Retrieves the default user ID (mUserId) associated with a given specimen number,
   * section code, and facility ID.
   * This method queries the {@code rlAssignToUsersRepository} to find any default user
   * IDs that match the provided criteria. If a list is returned and not empty,
   * the first user ID in the list is returned. Otherwise, {@code null} is returned.
   *
   * @param specimenNo  the specimen number for which the default user ID is being retrieved
   * @param sectionCode the section code representing the department or section
   * @param facilityId  the ID of the facility in which the search is scoped
   * @throws DataAccessException  if a data access error occurs while retrieving or validating information
   * @return the first matching default user ID if available, otherwise {@code null}
   */
   String getMUserId(String specimenNo, String sectionCode, String facilityId) throws DataAccessException {
    log.debug("Fetching default user ID for specimenNo={}, sectionCode={}, facilityId={}", specimenNo, sectionCode, facilityId);
    List<String> defaultUserId = rlAssignToUsersRepository.findDefaultUserId(specimenNo, sectionCode, facilityId);
    String userId = !defaultUserId.isEmpty() ? defaultUserId.get(0) : null;
    log.debug("Returning mUserId={}", userId);
    return userId;
  }

  /**
   * Validates if the given user (assignTo) is eligible to be assigned to a specific section
   * within a facility, based on language, department, and application version constraints.
   * If any of these validations fail, a {@link BusinessException} is thrown with a specific error code and message.
   *
   * @param assignTo           the user ID being assigned
   * @param sectionCode        the code representing the section or department
   * @param facilityId         the ID of the facility
   * @param languageId         the language ID used for localized error messages
   * @param applicationVersion the version of the application, used for specific validation rules
   * @throws BusinessException if any of the validations fail
   * @throws DataAccessException  if a data access error occurs while retrieving or validating information
   */
   void processAssignTo(String assignTo, String sectionCode, String facilityId, String languageId, String applicationVersion) throws DataAccessException {
    log.debug("Start method processAssignTo with assignTo={}, sectionCode={}, facilityId={}, languageId={}, applicationVersion={}", assignTo, sectionCode, facilityId, languageId, applicationVersion);
    int mExist = syUserLangVwRepository.countValidUserLang(facilityId, languageId, assignTo);
    int vCount = userDepartmentRepository.countValidUserDept(facilityId, assignTo, sectionCode);
    int lCount = userDepartmentRepository.countValidAssignedUser(facilityId, assignTo, sectionCode, applicationVersion);
    if (mExist == 0) {
      String errorMsg = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0229, languageId);
      log.error("Error Message SY0229: {}", errorMsg);
      throw new BusinessException(
              String.valueOf(HttpStatus.NOT_FOUND.value()),
              ErrorCodes.ERROR_SY0229 + "- " + errorMsg
      );
    } else {
      if (lCount == 0) {
        String errorMsg = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1021, languageId);
        log.error("Error Message RL1021: {}", errorMsg);
        throw new BusinessException(
                String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_RL1021 + "- " + errorMsg
        );
      }
      if (vCount == 0) {
        String errorMsg = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL0000, languageId);
        log.error("Error Message RL0000: {}", errorMsg);
        throw new BusinessException(
                String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_RL0000 + "- " + errorMsg
        );
      }
    }
    log.debug("processAssignTo completed successfully for assignTo={}", assignTo);
  }

  /**
   * Retrieves the value of the "AssignTo" parameter from the system function control repository.
   *
   * @throws DataAccessException  if a data access error occurs while retrieving or validating information
   * @return A string representing the current value of the "AssignTo" parameter.
   */
  String getPAssignTo() throws DataAccessException {
    return smFunctionControlRepository.getAssignToParameter();
  }

  /**
   * Validates the category year, category code, and category number based on the provided inputs.
   * WHEN-VALIDATE-ITEM -> CATEGORY_YEAR
   *
   * @param categoryYear   The year of the category.
   * @param categoryCode   The code of the category.
   * @param categoryNumber The number of the category.
   * @param languageId     The language ID used to retrieve error messages.
   * @throws BusinessException If category year is provided but category code is missing, or
   *                           if category year is not provided but category code or category number is provided.
   */
  @Override
  public Map<String, Object> whenValidateCategoryYear(String categoryYear, String categoryCode, String categoryNumber, String languageId)
          throws DataAccessException{
    Map<String, Object> response = new HashMap<>();
    log.info("Validating category year: categoryYear={}, categoryCode={}, categoryNumber={}, languageId={}",
            categoryYear, categoryCode, categoryNumber, languageId);

    if (categoryYear == null || categoryYear.isEmpty()) {
      if (StringUtils.isNotEmpty(categoryCode) || StringUtils.isNotEmpty(categoryNumber)) {
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);
        log.error("Validation failed - Missing categoryYear but categoryCode or categoryNumber is provided. ErrorCode={}, ErrorMessage={}",
                ErrorCodes.ERROR_009150, errorMessage);
        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_009150 + "- " + errorMessage);
      }
    } else if (categoryCode == null || categoryCode.isEmpty()) {
      String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7092, languageId);
      log.error("Validation failed - categoryYear is provided but categoryCode is missing. ErrorCode={}, ErrorMessage={}",
              ErrorCodes.ERROR_RL7092, errorMessage);
      throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
              ErrorCodes.ERROR_RL7092 + "- " + errorMessage);
    }
    log.info("Validation successful for categoryYear={}, categoryCode={}, categoryNumber={}",
            categoryYear, categoryCode, categoryNumber);

    response.put("message", "Validation successful");
    return response;
  }

  /**
   * Validates the category number, category code, and category year based on the provided inputs,
   * and ensures that the constraints are met according to the allowed duplicate test settings.
   * WHEN-VALIDATE-ITEM -> CATEGORY_NUMBER
   *
   * @param facilityId     The facility ID where the category is associated.
   * @param sectionCode    The section code within the facility.
   * @param categoryNumber The category number.
   * @param categoryCode   The category code.
   * @param categoryYear   The category year.
   * @param languageId     The language ID used to retrieve error messages.
   * @throws BusinessException If any of the validation checks fail, a BusinessException is thrown with an appropriate error code.
   */
  @Override
  public Map<String, Object> whenValidateCategoryNumber(String facilityId, String sectionCode, String categoryNumber,
                                                        String categoryCode, String categoryYear, String languageId) throws DataAccessException {
    Map<String, Object> response = new HashMap<>();
    log.info("Validating categoryNumber: facilityId={}, sectionCode={}, categoryNumber={}, categoryCode={}, categoryYear={}, languageId={}",
            facilityId, sectionCode, categoryNumber, categoryCode, categoryYear, languageId);

    int lCount = 0;
    Long lNumber = 0L;

    String autoGenCategoryYn = rlSectionCtlRepository.findAllowDuplicateTests(facilityId, sectionCode);
    if (Variables.VAR_N.equals(autoGenCategoryYn) && categoryNumber != null && !categoryNumber.isEmpty()) {
      if (categoryCode.isEmpty() || categoryYear.isEmpty()) {
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7187, languageId);
        log.error("Validation failed - categoryNumber is provided but categoryCode or categoryYear is missing. ErrorCode={}, ErrorMessage={}",
                ErrorCodes.ERROR_RL7187, errorMessage);
        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_RL7187 + "- " + errorMessage);
      }
      try {
        lNumber = rlSectionCtlRepository.convertToNumber(categoryNumber);
      } catch (Exception e) {
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7093, languageId);
        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_RL7093 + "- " + errorMessage);
      }
    }


    if (Variables.VAR_N.equals(autoGenCategoryYn) && (categoryNumber == null || categoryNumber.isEmpty()) && (categoryYear != null && !categoryYear.isEmpty() || categoryCode != null && !categoryCode.isEmpty())) {
      String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);
      log.error("Validation failed - Missing categoryNumber but categoryCode or categoryYear is provided. ErrorCode={}, ErrorMessage={}",
              ErrorCodes.ERROR_009150, errorMessage);
      throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
              ErrorCodes.ERROR_009150 + "- " + errorMessage);
    }

    if (categoryNumber != null && !categoryNumber.isEmpty()) {
      lCount = rlRequestHeaderRepository.countByCategoryAndFacility(categoryNumber, categoryCode, facilityId);
      if (lCount > 0) {
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_009160, languageId);
        log.error("Validation failed - categoryNumber already exists. ErrorCode={}, ErrorMessage={}",
                ErrorCodes.ERROR_009160, errorMessage);
        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_009160 + "- " + errorMessage);
      }
    }
    log.info("Validation successful for categoryNumber={}, categoryCode={}, categoryYear={}", categoryNumber, categoryCode, categoryYear);
    response.put("message", "Validation successful");
    return response;
  }

  /**
   * Retrieves the default site code and its description based on the provided location access type,
   * facility ID, section code, and language ID.
   * PROCEDURE NAME: DEFAULT_IF_ONE_SITE_CODE
   *
   * @param locAccessType The location access type, which determines whether to fetch the site details.
   * @param facilityId    The facility ID associated with the section.
   * @param sectionCode   The section code within the facility.
   * @param languageId    The language ID used to fetch the site description.
   * @return A map containing the site code (`performSite`) and its description (`performSiteDesc`).
   */
   Map<String, Object> defaultOneSiteCode(String locAccessType, String facilityId, String sectionCode,
                                                 String languageId) {
    log.info("Fetching default site code: locAccessType={}, facilityId={}, sectionCode={}, languageId={}",
            locAccessType, facilityId, sectionCode, languageId);

    Map<String, Object> result = new HashMap<>();
    String performSite = null;
    String performSiteDesc = null;

    if (Variables.VAR_SS.equals(locAccessType)) {
      List<SiteDescriptionDTO> siteDescriptionAndCode = rlRequestHeaderRepository.findSiteDescriptionAndCode(facilityId, languageId, sectionCode);
      if (siteDescriptionAndCode != null && !siteDescriptionAndCode.isEmpty()) {
        SiteDescriptionDTO siteDescriptionDTO = siteDescriptionAndCode.get(0);
        performSiteDesc = siteDescriptionDTO.getSiteDescription();
        performSite = siteDescriptionDTO.getSiteCode();
      }
    }
    result.put("performSiteDesc", performSiteDesc);
    result.put("performSite", performSite);
    log.info("Default site code fetched: performSiteDesc={}, performSite={}", performSiteDesc, performSite);
    return result;
  }

  /**
   * Creates a new record instance with the necessary properties based on the provided section, facility, and user details.
   * WHEN-NEW-RECORD-INSTANCE (HEADERBLK)
   *
   * @param sectionCode the section code for the new record instance
   * @param facilityId  the facility identifier
   * @param languageId  the language identifier
   * @param userId      the user identifier
   * @return a map containing the generated properties for the new record instance
   */
  @Override
  public Map<String, Object> whenNewRecordInstance(String sectionCode, String facilityId, String
          languageId, String userId) throws DataAccessException {
    log.info("Processing new record instance for sectionCode: {}, facilityId: {}, languageId: {}, userId: {}",
            sectionCode, facilityId, languageId, userId);

    Map<String, Object> result = new HashMap<>();
    Map<String, Object> objectMap = getLocAccessType(sectionCode, facilityId, userId);
    String ndLocAccessType = objectMap != null ? (String) objectMap.get("ndLocAccessType") : null;
    log.info("Retrieved ndLocAccessType: {}", ndLocAccessType);

    Map<String, Object> oneSiteCode = defaultOneSiteCode(ndLocAccessType, facilityId, sectionCode, languageId);

    String categoryUsedYn = rlSectionCtlRepository.findCategoryUsedYn(facilityId, sectionCode);
    boolean isCategoryUsed = Variables.VAR_Y.equals(categoryUsedYn);
    log.info("Category used: {}", isCategoryUsed);

    ItemPropertyDTO itemPropertyDTO = new ItemPropertyDTO(isCategoryUsed, isCategoryUsed, isCategoryUsed, isCategoryUsed);

    result.put("categoryCode", itemPropertyDTO);
    result.put("categoryYear", itemPropertyDTO);
    result.put("categoryNumber", itemPropertyDTO);
    result.put("categoryLegend", itemPropertyDTO);

    //temp
    String autoGenCategoryYn = rlSectionCtlRepository.findAutoGenCategoryYn(facilityId, sectionCode);
    log.debug("AutoGenCategoryYn: {}", autoGenCategoryYn);
    result.put("autoGenCategoryYn", autoGenCategoryYn);

    log.info("New record instance created successfully with properties: {}", result);
    return result;
  }
  public Map<String, Object> whenListChanged(String sectionCode, String languageId, String userId, String facilityId, String performSiteCode) throws IOException, InterruptedException {

    Map<String, Object> sectionData = new HashMap<>();
    Map<String, Object> itemProperties = new HashMap<>();
    Map<String, Object> setItemValues = new HashMap<>();
    String verifyStatus = null;

    if(sectionCode!=null){
      sectionData = getUserSectionDescription(sectionCode, languageId, userId, facilityId );
      String vStatus = sectionData.get("status")!=null?sectionData.get("status").toString():null;

      if ("V".equalsIgnoreCase(vStatus)) {
        throw new BusinessException(ErrorCodes.ERROR_RL1000, ErrorCodes.ERROR_RL1000 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1000, languageId));
      } else if ("N".equalsIgnoreCase(vStatus)) {
        throw new BusinessException(ErrorCodes.ERROR_RL1075, ErrorCodes.ERROR_RL1075 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1075, languageId));
      }

        else{
          if(!sectionCode.equalsIgnoreCase("B")){
            getSectionDescription(sectionCode, facilityId);

             verifyStatus = getUserDepartmentVerifyStatus(facilityId, sectionCode, userId, languageId);

             if(verifyStatus.equalsIgnoreCase(YesOrNoValue.NO.getValue())){
               throw new BusinessException(ErrorCodes.ERROR_RL3171, ErrorCodes.ERROR_RL3171 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3171, languageId));
             }

             getSectionVerifyRequest(facilityId,sectionCode, languageId);
             Long pendingRequests =  getPendingRequests(facilityId,sectionCode);
             if(pendingRequests == 0L){
               throw new BusinessException(ErrorCodes.ERROR_RL3172, ErrorCodes.ERROR_RL3172 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3172, languageId));
             }

             String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);
             if(locationAccessType.equalsIgnoreCase(LocationAccessTypes.SA.getValue())||locationAccessType.equalsIgnoreCase(LocationAccessTypes.SS.getValue())){
               itemProperties = enableDisableSite(YesOrNoValue.YES.getValue());
               setItemValues.put("enabled", itemProperties.get("enabled"));
             }else {
               itemProperties =  enableDisableSite(YesOrNoValue.NO.getValue());
               setItemValues.put("enabled", itemProperties.get("enabled"));

             }
             if(performSiteCode==null){
               defaultIfOneSiteCode(facilityId, userId, sectionCode, languageId);
             }

          }
        }

    }
    return setItemValues;


  }



  /**
   *  Procedure used: GET_USER_SECTION_DESC
   * Retrieves the section description for a user based on section code, language, user ID, and facility ID.
   * <p>
   * This method first attempts to fetch the default section description from the repository based on
   * section code and language ID. Then, it tries to override that description with a user-specific
   * section description based on facility, user, section code, and language ID.
   * <p>
   * The status is determined as follows:
   * - "Y" (default): Section found successfully
   * - "L": User-specific description fetch failed (fallback to default)
   * - "N": Default section description fetch failed
   *
   * @param sectionCode the code of the section
   * @param languageId  the language ID
   * @param userId      the ID of the user
   * @param facilityId  the ID of the facility
   * @return a map containing:
   *         - "status": the status of the fetch operation ("Y", "L", or "N")
   *         - "description": the section description (if available)
   * @throws DataAccessException if any database access error occurs
   */
   Map<String, Object> getUserSectionDescription(String sectionCode, String languageId, String userId, String facilityId) throws DataAccessException {
    validateRequiredParams("sectionCode", sectionCode,
            "languageId", languageId,
            "userId", userId,
            "facilityId", facilityId);


    String vStatus = "Y";
    Map<String, Object> sectionData = new HashMap<>();
    sectionData.put("status", vStatus);
    String description;

    try {
      description = rlSectionCodeLangVwRepository.findShortNameBySectionCodeAndLanguageId(sectionCode, languageId);
      sectionData.put("description", description);

      try {
        description = rlSectionCodeLangVwRepository.findShortNameForUserSection(facilityId, userId, sectionCode, languageId);
        sectionData.put("description", description);
      } catch (Exception e) {
        vStatus = "L";
        sectionData.put("status", vStatus);
      }

    } catch (Exception e) {
      vStatus = "N";
      sectionData.put("status", vStatus);
    }

    return sectionData;
  }



  /**
   *  Procedure used: GET_SECTION_DESC
   * Retrieves the section description and control settings for a given section and facility.
   *
   * <p>This method performs the following operations:
   * <ol>
   *   <li>Fetches unique specimen flag.</li>
   *   <li>Fetches section details based on section code and sets status in the map.</li>
   *   <li>Fetches section control settings using facility and section code.</li>
   *   <li>If unique specimen flag is 'Y', fetches specimen prefix and label generation settings.</li>
   *   <li>Retrieves facility-specific parameters (via {@code getFacilityParam}).</li>
   * </ol>
   *
   * @param sectionCode the section code for which description is to be retrieved
   * @param facilityId the ID of the facility
   * @return a map containing section status, control settings, and specimen-related data
   * @throws DataAccessException if any repository call fails
   */
   Map<String, Object> getSectionDescription(String sectionCode, String facilityId) throws DataAccessException {

    log.debug("Fetching section description for sectionCode: {}, facilityId: {}", sectionCode, facilityId);
    validateRequiredParams(
            "sectionCode", sectionCode,
            "facilityId", facilityId
    );
    String uniqueSpecimenYn = rlSectionCtlRepository.getUniqueSpecicmen();
    log.debug("Unique Specimen Flag: {}", uniqueSpecimenYn);

    Map<String, Object> sectionDescriptionMap = new HashMap<>();

    Map<String, Object> sectionDetailsMap = sectionDetailRepository.findSectionDetailsBySectionCode(sectionCode);
    if (sectionDetailsMap != null) {
      String status = sectionDetailsMap.get("status") != null
              ? sectionDetailsMap.get("status").toString()
              : null;
      sectionDescriptionMap.put("status", status);
    } else {
      log.warn("No section details found for sectionCode: {}", sectionCode);
      sectionDescriptionMap.put("status", YesOrNoValue.NO.getValue());
    }

    Map<String, Object> sectionControlMap = rlSectionCtlRepository.findSectionControlSettings(facilityId, sectionCode);
    log.debug("Section control settings: {}", sectionControlMap);

    if ("Y".equalsIgnoreCase(uniqueSpecimenYn)) {
      Map<String, Object> specimenDetails = rlSectionCtlDtlRepository.findSpecimenPrefixAndLabelGenYn(facilityId, sectionCode);
      sectionDescriptionMap.putAll(specimenDetails);
      log.debug("Specimen details added: {}", specimenDetails);
    }

    getFacilityParam(facilityId);
    log.debug("Facility parameters loaded for facilityId: {}", facilityId);

    return sectionDescriptionMap;
  }


  /**
   * PROCEDURE NAME: GET_FACILITY_PARAM
   * Retrieves the label print foreground setting (Y/N) for a given facility.
   *
   * @param facilityId the ID of the facility
   * @return "Y" or "N" based on whether label printing in the foreground is enabled
   * @throws DataAccessException if the repository access fails
   */
  public String getFacilityParam(String facilityId) throws DataAccessException {
    log.debug("Fetching label print foreground setting for facilityId: {}", facilityId);
    return rlParamRepository.getLabelPrintForegroundYn(facilityId);
  }



  /**
   * PROCEDURE: GET_USER_DEPT_VERIFY_STATUS
   * Retrieves the department verification status for a given user in a facility and section.
   *
   * <p>If the verify status is not found, a {@link BusinessException} is thrown with the corresponding
   * error code and localized message.
   *
   * @param facilityId the ID of the facility
   * @param sectionCode the code of the section
   * @param userId the ID of the user
   * @param languageId the language ID for error message localization
   * @return the verification status string
   * @throws DataAccessException if repository access fails
   * @throws BusinessException if no verify status is found for the user
   */
  String getUserDepartmentVerifyStatus(String facilityId, String sectionCode, String userId, String languageId) throws DataAccessException {
    log.debug("Fetching verify status for facilityId: {}, sectionCode: {}, userId: {}", facilityId, sectionCode, userId);

    String verifyStatus = rlSectionCodeLangVwRepository.getVerifyStatus(facilityId, userId, sectionCode);

    if (verifyStatus == null) {
      String errorMessage = ErrorCodes.ERROR_SY0127 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId);
      log.warn("Verify status not found for userId: {}, throwing BusinessException with code: {}", userId, ErrorCodes.ERROR_SY0127);
      throw new BusinessException(ErrorCodes.ERROR_SY0127, errorMessage);
    }

    log.debug("Verify status for userId {} is '{}'", userId, verifyStatus);
    return verifyStatus;
  }



  /**
   *  PROCEDURE: GET_SECTION_VERIFY_REQUEST
   * Retrieves the verify request flag (Y/N) for a given section and facility.
   *
   * <p>If the verify request is not found, a {@link BusinessException} is thrown with
   * an appropriate error code and localized message.
   *
   * @param facilityId the ID of the facility
   * @param sectionCode the code of the section
   * @param languageId the language ID for error message localization
   * @return the verify request flag ("Y" or "N")
   * @throws DataAccessException if repository access fails
   * @throws BusinessException if the verify request flag is not found
   */
   void getSectionVerifyRequest(String facilityId, String sectionCode, String languageId) throws DataAccessException {
    log.debug("Fetching verify request flag for facilityId: {}, sectionCode: {}", facilityId, sectionCode);

    String verifyRequest = rlSectionCtlRepository.findVerifyRequestYnByFacilityIdAndSectionCode(facilityId, sectionCode);

    if (verifyRequest == null) {
      String errorMessage = ErrorCodes.ERROR_SY0127 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId);
      log.warn("Verify request not found for facilityId: {}, sectionCode: {}. Throwing BusinessException.", facilityId, sectionCode);
      throw new BusinessException(ErrorCodes.ERROR_SY0127, errorMessage);
    }

    log.debug("Verify request flag for sectionCode {} is '{}'", sectionCode, verifyRequest);
  }

  /**
   * PROCEDURE: DEFAULT_IF_ONE_SITE_CODE
   * Retrieves default performing site details (long description and site code)
   * for a user and section in a facility if only one site exists.
   *
   * @param facilityId the ID of the facility
   * @param user the ID of the user
   * @param sectionCode the section code
   * @param languageId the language ID for localization
   * @return a map containing "longDesc" and "siteCode" keys, or an empty map if no results found
   * @throws DataAccessException if repository access fails
   */
   Map<String, Object> defaultIfOneSiteCode(String facilityId, String user, String sectionCode, String languageId) throws DataAccessException {
    log.debug("Fetching default site code for facilityId: {}, user: {}, sectionCode: {}", facilityId, user, sectionCode);

    List<Object[]> results = sectionDetailRepository.findPerfSiteDetails(facilityId, languageId, sectionCode, user);

    if (results.isEmpty()) {
      log.debug("No site details found. Returning empty map.");
      return Collections.emptyMap();
    }

    Object[] row = results.get(0);
    Map<String, Object> map = new HashMap<>();

    if (row != null && row.length >= 2) {
      map.put("longDesc", row[0] != null ? row[0].toString() : null); // B.LONG_DESC
      map.put("siteCode", row[1] != null ? row[1].toString() : null); // B.SITE_CODE
      log.debug("Default site details - longDesc: {}, siteCode: {}", map.get("longDesc"), map.get("siteCode"));
    } else {
      log.warn("Result row does not contain expected number of columns. Returning partial/empty map.");
    }

    return map;
  }



  /**
   * ENABLE_DESABLE_SITE
   * Determines site enablement properties based on the given flag.
   *
   * <p>If {@code enableYn} is "Y" (case-insensitive), both "enabled" and "insertAllowed" are set to "Y".
   * Otherwise, only "enabled" is set to "N".
   *
   * @param enableYn the enable flag, expected to be "Y" or "N"
   * @return a map containing the enable/insert properties
   * @throws DataAccessException if repository access fails (declared for consistency, though not used)
   */
   Map<String, Object> enableDisableSite(String enableYn) throws DataAccessException {
    log.debug("Setting enable/disable properties with enableYn: {}", enableYn);

    Map<String, Object> itemProperties = new HashMap<>();

    if (enableYn != null && "Y".equalsIgnoreCase(enableYn)) {
      itemProperties.put("enabled", YesOrNoValue.YES.getValue());
      itemProperties.put("insertAllowed", YesOrNoValue.YES.getValue());
      log.debug("Site is enabled with insert allowed.");
    } else {
      itemProperties.put("enabled", YesOrNoValue.NO.getValue());
      log.debug("Site is disabled.");
    }

    return itemProperties;
  }


  /**
   * WHEN_VALIDATE_IEM -- SECTION_CODE
   * Validates whether a user is allowed to perform actions based on section verification status.
   *
   * <p>Fetches the user's department verification status for the given section and facility.
   * If the status is "N", a {@link BusinessException} is thrown.
   *
   * @param sectionCode the code of the section
   * @param facilityId the ID of the facility
   * @param user the user ID
   * @param languageId the language ID for localized error messages
   * @throws DataAccessException if repository access fails
   * @throws BusinessException if verification status is "N"
   */
  public void whenValidateItem(String sectionCode, String facilityId, String user, String languageId) throws DataAccessException {
    log.debug("Validating item for sectionCode: {}, facilityId: {}, user: {}", sectionCode, facilityId, user);

    if (sectionCode != null && !sectionCode.isBlank()) {
      String verifyStatus = getUserDepartmentVerifyStatus(facilityId, sectionCode, user, languageId);

      if ("N".equalsIgnoreCase(verifyStatus)) {
        String errorMsg = ErrorCodes.ERROR_RL3171 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3171, languageId);
        log.warn("Verification not allowed for sectionCode: {}. Throwing BusinessException.", sectionCode);
        throw new BusinessException(ErrorCodes.ERROR_RL3171, errorMsg);
      }
    } else {
      log.debug("Section code is null or blank. Skipping validation.");
    }
  }

  public static void validateRequiredParams(String... keyValuePairs) {
    if (keyValuePairs.length % 2 != 0) {
      throw new IllegalArgumentException("Validation parameters should be in key-value pairs.");
    }

    for (int i = 0; i < keyValuePairs.length; i += 2) {
      String paramName = keyValuePairs[i];
      String paramValue = keyValuePairs[i + 1];

      if (paramValue == null || paramValue.trim().isEmpty()) {
        throw new IllegalArgumentException(paramName + " must not be null or empty");
      }
    }
  }


  //GET_PENDING_REQUESTS
  public long getPendingRequests(String facilityId, String sectionCode) throws DataAccessException {
    log.debug("Fetching pending requests for facilityId: {} and sectionCode: {}", facilityId, sectionCode);

    Long count = rlSpecimensForVerifyRepository.countByFacilityAndSection(facilityId, sectionCode);
    return (count != null) ? count : 0L;
  }

  /**///SUBMIT_TO_REPORT_SERVER
  public Map<String, Object> submitToReportServer(String programId, Integer numberOfCopies, String facilityId,
                                                  String sectionCode, String specimenNo, String userId,
                                                  String workstationNo, String testCode)
          throws DataAccessException, IOException, InterruptedException {
    log.debug("Start method submitToReportServer with programId={}, facilityId={}, specimenNo={}, sectionCode={}",
            programId, facilityId, specimenNo, sectionCode);

    // Validate required fields
    validateRequiredField(programId, "programId");
    validateRequiredField(facilityId, "facilityId");
    validateRequiredField(sectionCode, "sectionCode");
    validateRequiredField(specimenNo, "specimenNo");
    validateRequiredField(userId, "userId");

    // Numeric validations
    if (numberOfCopies != null && numberOfCopies <= 0) {
      log.error("Invalid number of copies: {}", numberOfCopies);
      throw new IllegalArgumentException("Number of copies must be greater than zero");
    }

    // Get session ID and format current date
    Long sessionId = orderHistoryRepository.getCurrentSessionId();
    log.debug("Retrieved session ID: {}", sessionId);

    String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyHHmmss"));
    log.debug("Formatted date: {}", formattedDate);

    // Create parameter map for report generation
    Map<String, Object> reportParams = new HashMap<>();
    reportParams.put("P_SESSION_ID", sessionId);
    reportParams.put("P_PGM_ID", programId);
    reportParams.put("PGM_DATE", formattedDate);
    reportParams.put("P_FACILITY", facilityId);
    reportParams.put("P_SPEC_TYPE_CODE", sectionCode);
    reportParams.put("P_USER_ID", userId);
    reportParams.put("P_SPECIMEN_NO", specimenNo);

    // Handle special program types with appropriate test code
    String finalTestCode = isSpecialProgram(programId) ? Variables.VAR_A_STAR : testCode;
    reportParams.put("P_TEST_CODE", finalTestCode);
    reportParams.put("P_WS_NO", workstationNo);
    reportParams.put("P_COPIES", numberOfCopies != null ? numberOfCopies : 1);

    log.debug("Calling document generation API with parameters: {}", reportParams);

    // Call the document generation API
    Map<String, Object> result = callDocumentGenerationApi(facilityId, programId, sectionCode, specimenNo, userId, reportParams);

    log.debug("Completed report server submission for programId={}, specimenNo={}", programId, specimenNo);
    return result;
  }

  /**
   * Calls the external document generation API using Java HttpClient.
   *
   * @param facilityId   The facility ID.
   * @param programId    The report/program ID.
   * @param sectionCode  The section code.
   * @param specimenNo   The specimen number.
   * @param userId       The user ID requesting the document.
   * @param reportParams The map of parameters to be sent as JSON in the request body.
   * @return
   * @throws Exception if the HTTP request fails or the response is invalid.
   */
  private Map<String, Object> callDocumentGenerationApi(String facilityId, String programId, String sectionCode,
                                                        String specimenNo, String userId, Map<String, Object> reportParams) throws IOException, InterruptedException {

    String url = UriComponentsBuilder
            .fromHttpUrl(apiEndpoints.getUserprofile() + "/api/documents/generate-document")
            .queryParam("facilityId", facilityId)
            .queryParam("moduleId", "MOD123")
            .queryParam("reportId", programId)
            .queryParam("userName", userId)
            .queryParam("sectionCode", sectionCode)
            .queryParam("specimenNumber", specimenNo)
            .queryParam("languageId", "EN")
            .queryParam("destinationType", "F")
            .queryParam("lNoOfCopies", 1)
            .toUriString();

    HttpResponse<String> response = apiService.makeApiCallForPost(url, reportParams);

    if (response.statusCode() != 200) {
      throw new RuntimeException("Failed to generate document: HTTP " + response.statusCode() + "- " + response.body());
    }
    return reportParams;
  }


  /**
   * Validates that a required field is not null or empty.
   *
   * @param value the field value to validate
   * @param fieldName the name of the field for error messaging
   * @throws IllegalArgumentException if the field is null or empty
   */
  private void validateRequiredField(String value, String fieldName) {
    if (value == null || value.trim().isEmpty()) {
      log.error("Required field {} is missing or empty", fieldName);
      throw new IllegalArgumentException("Required field " + fieldName + " cannot be null or empty");
    }
  }
  /**
   * Checks if the given program ID is one of the special report types.
   *
   * @param programId the program/report ID.
   * @return true if it's a special report, false otherwise.
   */
  private boolean isSpecialProgram(String programId) {
    return Variables.VAR_RLRALILB.equals(programId) || Variables.VAR_RLRSLILB.equals(programId);
  }

  /**
   * Procedure name : WHEN-VALIDATE-ITEM AND KEY-NEXT-ITEM for Perform Site Code
   * Validates the perform site code for a specific user and facility context.
   * <p>
   * This method emulates the logic of a PL/SQL procedure that checks:
   * <ul>
   *   <li>If the perform site code is present and valid, it calls an external service to get the site description and handles any vStat errors.</li>
   *   <li>If the perform site code is absent and the user's location access type is 'SA' or 'SS', it throws a {@link BusinessException} with error code RL009150.</li>
   * </ul>
   *
   * @param facilityId      the ID of the facility.
   * @param languageId      the language ID for error message localization.
   * @param sectionCode     the section code relevant to the current operation.
   * @param performSiteCode the perform site code to be validated (can be null).
   * @param userId          the ID of the current user.
   * @throws IOException                if an error occurs during the API call.
   * @throws InterruptedException       if the API call is interrupted.
   * @throws BusinessException          if the perform site code is invalid or required but missing for the user's access type.
   */

  public void whenValidateItemPerformSiteCode(String facilityId, String languageId, String sectionCode, String performSiteCode, String ndLocAccessType, String userId) throws IOException, InterruptedException {

    if (StringUtils.isNotBlank(performSiteCode) && !"null".equalsIgnoreCase(performSiteCode.trim())) {
      //Procedure : get_site_desc
      String getPerformSiteDescriptionUrl = UriComponentsBuilder
              .fromUriString(apiEndpoints.getFacility())
              .pathSegment("api", "facility", facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId)
              .toUriString();

      HttpResponse<String> getSiteDescription = apiService.makeApiCallForGet(getPerformSiteDescriptionUrl);
      Map<String, Object> getSiteDescriptionResponse = objectMapper.readValue(getSiteDescription.body(), Map.class);
      String vStat = (String) getSiteDescriptionResponse.get("vStat");
      handleVStatErrors(vStat, languageId);
    } else if (("SA".equals(ndLocAccessType) || "SS".equals(ndLocAccessType)) && (performSiteCode == null)) {
      throw new BusinessException(ErrorCodes.ERROR_009150,
              ErrorCodes.ERROR_009150 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
    }
  }

  private void handleVStatErrors(String vStat, String languageId) {
    String checkedVStat = (vStat != null) ? vStat : VAR_N;
    String errorCode = switch (checkedVStat) {
      case VAR_N -> ErrorCodes.ERROR_RL6028;
      case VAR_S -> ErrorCodes.ERROR_RL6029;
      case VAR_Z -> ErrorCodes.ERROR_RL6033;
      default -> null;
    };
    if (errorCode != null) {
      String errorMessage = errorCode + "- " + getErrorMessageByErrorCode(errorCode, languageId);
      throw new BusinessException(HttpStatus.NOT_FOUND.toString(), errorMessage);
    }
  }

  /**
   * Procedure : RUN_C
   * Executes the RunC process for printing labels and submitting report requests
   * based on the specified {@link RunCRequestDTO}.
   *
   * @param runCRequestDTO the DTO containing parameters needed to run the label/report generation process.
   * @throws IOException if an I/O error occurs while submitting to the report server
   * @throws InterruptedException if the thread is interrupted while executing external processes
   */
  @Transactional
  public void runC(RunCRequestDTO runCRequestDTO) throws DataAccessException, IOException, InterruptedException {
    String sessionId = instrumentLabelPrintRepository.getSessionId();
    String vTerminal = runCRequestDTO.getWsNo();
    String lPrinterType = instrumentLabelPrintRepository.findPrinterTypeWithDefault();
    int lHistoLabelNo = instrumentLabelPrintRepository.countByFunctionalityId(Variables.VAR_HISTOLABEL_PRT);
    Object[] result = instrumentLabelPrintRepository.getReportSettings(Variables.VAR_RLRSPCLB, Variables.VAR_RL);
    Object[] res = (result != null && result.length > 0 && result[0] != null) ? (Object[]) result[0] : new Object[]{};
    String lToPrintYn = res.length == 2 && res[0] != null ? res[0].toString() : Variables.VAR_Y;
    String lReportExecInd = res.length == 2 &&  res[1] != null ? res[1].toString() : Variables.VAR_PC;
    SmDbInfo smDbInfo = smDbInfoRepository.findTopByOrderByUserIdAsc();
    String connectString = smDbInfo.getConnectString();
    String password = smDbInfo.getPassword();
    log.debug(" Database credential lHistoLabelNo: {}, lToPrintYn : {}", lHistoLabelNo, lToPrintYn);
    String hostCommand = runCRequestDTO.getProgName() + " " +
            runCRequestDTO.getUserId() + "/" + password + "@" + connectString + " " +
            sessionId + " " +
            sessionId + " " +
            runCRequestDTO.getFacilityId() + " " +
            runCRequestDTO.getSpecimenNo() + " " +
            runCRequestDTO.getSectionCode() + " " +
            (runCRequestDTO.getNoReprintLabels() > 0 ? runCRequestDTO.getNoReprintLabels() : 1) + " " +
            lPrinterType + " " +
            (runCRequestDTO.getWsNo() != null ? runCRequestDTO.getWsNo() : "0");
    String ndSectionCode = instrumentLabelPrintRepository.getNdSectionIndBySectionCode(runCRequestDTO.getSectionCode());
    if (lReportExecInd.equals(Variables.VAR_PC)) {
      instrumentLabelPrintRepository.insertReportRequest(runCRequestDTO.getFacilityId(), vTerminal, runCRequestDTO.getWsNo(), hostCommand);
    } else if (Variables.VAR_RC.equals(lReportExecInd) || Variables.VAR_RS.equals(lReportExecInd) && Variables.VAR_HI.equals(ndSectionCode) && lHistoLabelNo >= 1) {
      submitToReportServer(Variables.VAR_RLRSPCHS, 1, runCRequestDTO.getFacilityId(), runCRequestDTO.getSectionCode(), runCRequestDTO.getSpecimenNo(), runCRequestDTO.getUserId(), runCRequestDTO.getWsNo(), Variables.VAR_A);
    } else {
      submitToReportServer(Variables.VAR_RLRSPCHS, 1, runCRequestDTO.getFacilityId(), runCRequestDTO.getSectionCode(), runCRequestDTO.getSpecimenNo(), runCRequestDTO.getUserId(), runCRequestDTO.getWsNo(), Variables.VAR_A);
    }
    printAliquotLabel(Variables.VAR_A, 1, runCRequestDTO.getSpecimenNo(), runCRequestDTO.getFacilityId(), runCRequestDTO.getUserId(), runCRequestDTO.getWsNo(), runCRequestDTO.getSectionCode());
    printSlideLabel(Variables.VAR_A, 1, runCRequestDTO.getSpecimenNo(), runCRequestDTO.getFacilityId(), runCRequestDTO.getSectionCode(), runCRequestDTO.getUserId(), runCRequestDTO.getWsNo());
  }

  /**
   * Procedure : PRINT_SLIDE_LABEL
   * Prints slide labels for a given test code and specimen, if eligible.
   * Label printing is performed only if eligible label count is greater than 0.
   *
   * @param testCode   the test code used to identify the label type to print
   * @param noOfLabels the number of labels to print
   * @param specimenNo the specimen number associated with the labels
   * @param facilityId the facility identifier where the request is made
   * @param sectionCode the section code of the laboratory or department
   * @param userId     the ID of the user initiating the print
   * @throws IOException if an I/O error occurs while interacting with the report server
   * @throws InterruptedException if the operation is interrupted during execution
   */
  @Transactional
  public void printSlideLabel(String testCode, Integer noOfLabels, String specimenNo, String facilityId, String sectionCode, String userId, String workStationNumber) throws DataAccessException, IOException, InterruptedException {
    log.info("Printing slide label for testCode: {}, noOfLabels: {}, specimenNo: {}", testCode, noOfLabels, specimenNo);
    String reportExecInd = Variables.VAR_PC;
    long labelCount = rlRequestDetailRepository.countByCriteria(specimenNo, facilityId, testCode);
    log.debug("Found {} eligible labels for test code: {}", labelCount, testCode);
    if (labelCount > 0) {
      String printerType = syOnlinePrintIdRepository.findPrinterTypeByModuleAndName(Variables.VAR_RL, Variables.VAR_RLRSLILB).orElse("3");
      log.debug("Using printer type: {}", printerType);
      Optional<Object[]> reportSettingsOpt = rlReportsRepository.findPrintSettingsByReportIdAndModuleId(Variables.VAR_RLRSLILB, Variables.VAR_RL);
      if (reportSettingsOpt.isPresent()) {
        Object[] reportSettings = reportSettingsOpt.get();
        Object[] reportSettingsValue = (reportSettings.length > 0 && reportSettings[0] != null) ? (Object[]) reportSettings[0] : new Object[]{};
        String toPrintYn = reportSettingsValue.length == 2 && reportSettingsValue[0] != null ? reportSettingsValue[0].toString() : null;
        reportExecInd = reportSettingsValue.length == 2 && reportSettingsValue[1] != null ? reportSettingsValue[1].toString() : null;
        log.debug("Report settings - printYn: {}, reportExecInd: {}", toPrintYn, reportExecInd);
      }
      if (Variables.VAR_RC.equals(reportExecInd) || Variables.VAR_RS.equals(reportExecInd)) {
        log.info("Submitting to report server: RLRSLILB with {} labels", noOfLabels);
        submitToReportServer(Variables.VAR_RLRSLILB, 1, facilityId, sectionCode, specimenNo, userId, workStationNumber, testCode);
      }
    } else {
      log.info("No slide labels to print for test code: {}", testCode);
    }
  }

  /**
   * Creates and populates a {@link RunCRequestDTO} object using values from the given {@link VerifyRequestDTO}
   * and additional flags for specimen label generation and category usage.
   * This DTO is used to initiate label printing or related operations, and is populated with
   * user ID, specimen information, facility and section codes, machine name, and other category-specific details.
   *
   * @param verifyRequest    the request object containing primary data like user ID, specimen number, etc.
   * @param ndSpecGenYn      flag indicating whether specimen label generation is enabled ("Y" or "N")
   * @param ndCategoryUsedYn flag indicating whether the category has been used ("Y" or "N")
   * @return a fully populated {@link RunCRequestDTO} ready for use in downstream processes like label printing
   */
   RunCRequestDTO createRunCDTO(VerifyRequestDTO verifyRequest, String ndSpecGenYn, String ndCategoryUsedYn){
    RunCRequestDTO runCRequestDTO = new RunCRequestDTO();
    runCRequestDTO.setUserId(verifyRequest.getUserId() != null ? verifyRequest.getUserId() : null);
    runCRequestDTO.setSpecimenNo(verifyRequest.getSpecimenNo() != null ? verifyRequest.getSpecimenNo() : null);
    runCRequestDTO.setSectionCode(verifyRequest.getSectionCode() != null ? verifyRequest.getSectionCode() : null);
    runCRequestDTO.setWsNo(verifyRequest.getWorkStationNo());
    runCRequestDTO.setFacilityId(verifyRequest.getFacilityId() != null ? verifyRequest.getFacilityId() : null);
    runCRequestDTO.setLanguageId(verifyRequest.getLanguageId() != null ? verifyRequest.getLanguageId() : null);
    runCRequestDTO.setCategoryNumber(verifyRequest.getCategoryNumber() != null ? verifyRequest.getCategoryNumber() : null);
    runCRequestDTO.setNdPrintSpecLabelForCatgYn(Variables.VAR_Y);
    runCRequestDTO.setNdSpecGenYn(ndSpecGenYn);
    runCRequestDTO.setNdCategoryUsedYn(ndCategoryUsedYn);
    runCRequestDTO.setCategoryCode(verifyRequest.getCategoryCode() != null ? verifyRequest.getCategoryCode() : null);
    return runCRequestDTO;
  }

  /**
   * Procedure name : GET_XM_TEST_CODE
   * Retrieves the XMATCH test code and associated flags from the RL_PARAM table.
   * <p>
   * This method calls the repository to fetch the XMATCH_TEST_CODE, HMC_YN, and
   * SPECNO_UNIQUE_IN_ENTPR_YN values, then maps them to a response map.
   * </p>
   *
   * @return a map containing the following keys:
   *         - "xmTestCode": the XMATCH test code
   *         - "hmcYn": flag indicating HMC status (default 'N' if null)
   *         - "specnoUniqueInEntprYn": flag indicating unique specimen number at enterprise level (default 'N' if null)
   *
   * @throws BusinessException if any error occurs while fetching data from the database
   */

  public Map<String, String> getXmTestCode() {
    try {
      Map<String, Object> result = rlParamRepository.findXmTestCodeAndFlags();

      Map<String, String> response = new HashMap<>();
      response.put("xmTestCode", (String) result.get("XMATCH_TEST_CODE"));
      response.put("hmcYn", (String) result.get("hmc_yn"));
      response.put("specnoUniqueInEntprYn", (String) result.get("specno_unique_in_entpr_yn"));

      return response;
    } catch (Exception e) {
      log.error("Error occurred while fetching data from RL_PARAM: {}", e.getMessage(), e);
      throw new BusinessException("error",
              "Error occurred while fetching data from RL_PARAM: " + e.getMessage());
    }
  }

  /**
   * Procedure name : GET_CATEGORY
   * Retrieves and constructs the category string for the given specimen number and facility.
   * <p>
   * The category string is built using the category code, year, and number.
   * If any of these parts are missing, they are skipped in the final format.
   * Format example: CODE/YEAR/NUMBER
   * </p>
   *
   * @param specimenNo the specimen number for which the category details are to be fetched
   * @param facilityId the facility identifier
   * @param languageId the language identifier (used for error message translation)
   * @return the constructed category string or a blank space if not found
   *
   * @throws BusinessException if any error occurs while fetching the category details
   */

  public String getCategory(Long specimenNo, String facilityId, String languageId) {
    try {
      Optional<Map<String, String>> result = rlRequestHeaderRepository.findCategoryDetails(specimenNo, facilityId);

      if (result.isEmpty()) {
        return " ";
      }

      Map<String, String> details = result.get();
      String categoryCode = details.get("categoryCode");
      String categoryYear = details.get("categoryYear");
      String categoryNumber = details.get("categoryNumber");

      // Build the category string
      StringBuilder category = new StringBuilder();

      if (categoryCode != null) {
        category.append(categoryCode);
      }

      if (categoryYear != null) {
        if (!category.isEmpty()) {
          category.append("/");
        }
        category.append(categoryYear);
      }

      if (categoryNumber != null) {
        if (!category.isEmpty()) {
          category.append("/");
        }
        category.append(categoryNumber);
      }

      return !category.isEmpty() ? category.toString() : " ";

    } catch (Exception e) {
        log.error("Exception while fetching category details for specimenNo: {}, facilityId: {}. Error: {}", specimenNo, facilityId, e.getMessage(), e);
        throw new BusinessException(ErrorCodes.ERROR_SY0127,
              ErrorCodes.ERROR_SY0127 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
    }
  }

  public void updateCategoryDetails(VerifyRequestDTO verifyRequest, String requestCheck, String workStationNo) {

    if (verifyRequest != null) {
      RequestHeader existingHeader = rlRequestHeaderRepository
              .findBySpecimenNo(Long.valueOf(verifyRequest.getSpecimenNo()));
      if (existingHeader != null) {
        existingHeader.setCategoryCode(verifyRequest.getCategoryCode());
        existingHeader.setCategoryYear(verifyRequest.getCategoryYear());
        existingHeader.setCategoryNumber(verifyRequest.getCategoryNumber());
        existingHeader.setVerifiedById(verifyRequest.getUserId());
        existingHeader.setVerifiedDate(java.sql.Timestamp.valueOf(LocalDateTime.now()));
        existingHeader.setAssignTo(verifyRequest.getAssignTo());
        existingHeader.setModifiedDate(java.sql.Timestamp.valueOf(LocalDateTime.now()));
        existingHeader.setModifiedById(verifyRequest.getUserId());
        existingHeader.setModifiedAtWsNo(workStationNo);
        existingHeader.setRequestCheck(requestCheck);
        existingHeader.setPriority(verifyRequest.isPrioritySpecimen() ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue());
        rlRequestHeaderRepository.save(existingHeader);
      }
    }
  }

  public void validateCategoryCode(String categoryCode, String sectionCode, String languageId, String facilityId) {
    log.info("Validating categoryCode={} for sectionCode={}, facilityId={}", categoryCode, sectionCode, facilityId);
    if (categoryCode == null || categoryCode.equalsIgnoreCase("null")) {
      log.error("Category code is null");
      throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "Category code cannot be null");
    }

    categoryCode = categoryCode.toUpperCase();
    Map<String, Object> categoryDetails = getCateGoryDescription(categoryCode, sectionCode, languageId, facilityId);

    if (categoryDetails == null) {
      log.error("Invalid categoryCode={}", categoryCode);
      throw new BusinessException(ErrorCodes.ERROR_RL6007,
              ErrorCodes.ERROR_RL6007 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, languageId));
    }

    String status = categoryDetails.get("status") != null
            ? categoryDetails.get("status").toString()
            : "N";

    if ("S".equalsIgnoreCase(status)) {
      log.error("Category status is 'S' (suspended) for categoryCode={}", categoryCode);
      throw new BusinessException(ErrorCodes.ERROR_RL6008,
              ErrorCodes.ERROR_RL6008 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6008, languageId));
    } else if ("N".equalsIgnoreCase(status)) {
      log.error("Category status is 'N' (not active) for categoryCode={}", categoryCode);
      throw new BusinessException(ErrorCodes.ERROR_RL6007,
              ErrorCodes.ERROR_RL6007 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6007, languageId));
    }
    log.info("Category code '{}' is valid with status='{}'", categoryCode, status);
  }

	@Override
	public Map<String, Object> getAllSpecimensForAcknowledgeAndVerifyBySpecimen(String facilityId, String userId,
			String performSiteCode, String languageId, String specimenNo) throws IOException, InterruptedException {

		if (!specimenNo.matches(Variables.VAR_SPCHR)) {
			throw new InvalidSpecimenException(HttpStatus.NOT_FOUND.value(),
					"Specimen Number must contain only numbers: " + specimenNo);
		} else if (specimenNo.length() > Variables.CHECK_LNGTH_INT) {
			String errorMessage = ErrorCodes.ERROR_RL1078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, languageId);
			log.error(ErrorCodes.ERROR_RL1078 + "- " + errorMessage);
			throw new BusinessException(ErrorCodes.ERROR_RL1078, errorMessage);
		} else {
			boolean specimenExists = rlRequestHeaderRepository.existsBySpecimenNo(specimenNo);
			if (!specimenExists) {
				String errorMessage = ErrorCodes.ERROR_RL1078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, languageId);
				log.error(ErrorCodes.ERROR_RL1078 + "- " + errorMessage);
				throw new BusinessException(ErrorCodes.ERROR_RL1078, errorMessage);
			}
		}

		String sectionCode = getSectionCodeBySpecimen(Long.parseLong(specimenNo));

		String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);
		List<Object[]> allSpecimensForAcknowledgeAndVerifyPage = null;
		if (locationAccessType.equalsIgnoreCase(LocationAccessTypes.AA.getValue())) {
			log.info("Fetching specimens for AA location access type.");
			allSpecimensForAcknowledgeAndVerifyPage = rlRequestHeaderRepository.fetchRequestHeaders(sectionCode,
					facilityId, specimenNo);
		} else if (locationAccessType.equalsIgnoreCase(Variables.VAR_SA)
				|| locationAccessType.equalsIgnoreCase(LocationAccessTypes.SS.getValue())) {
			log.info("Fetching specimens for SA or SS location access type.");
			allSpecimensForAcknowledgeAndVerifyPage = rlRequestHeaderRepository.fetchSpecimenListForSAAndSS(facilityId,
					sectionCode, locationAccessType, performSiteCode, specimenNo);
		} else if (locationAccessType.equalsIgnoreCase(Variables.VAR_AS)) {
			log.info("Fetching specimens for AS location access type.");
			allSpecimensForAcknowledgeAndVerifyPage = rlRequestHeaderRepository.fetchSpecimenListForAS(facilityId,
					sectionCode, specimenNo);
		}
		Map<String, Object> specimenMap = new HashMap<>();
		if ((allSpecimensForAcknowledgeAndVerifyPage != null) && (!allSpecimensForAcknowledgeAndVerifyPage.isEmpty())) {
			// Create a new map for each specimen and populate it
			Object[] specimenList = allSpecimensForAcknowledgeAndVerifyPage.get(0);
			if (specimenList != null && specimenList.length > 0) {
				specimenMap.put("specimenNumber", specimenList[0] != null ? specimenList[0] : "");
				specimenMap.put("patientId", specimenList[1] != null ? specimenList[1] : "");
				specimenMap.put("specimenRegisteredDateTime", specimenList[2] != null ? specimenList[2] : "");
				specimenMap.put("episodeType", specimenList[3] != null ? specimenList[3] : "");
				specimenMap.put("collectionDateTime", specimenList[4] != null ? specimenList[4] : "");
				specimenMap.put("patientName", specimenList[5] != null ? specimenList[5] : "");
				specimenMap.put("sectionCode", sectionCode);
			}
		}
		if(specimenMap.isEmpty()) {
			throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "No record found for this specimen number");
		}
		return specimenMap;
	}

	public String getSectionCodeBySpecimen(Long specimenNo) {

		log.info("Fetching section code for specimenNo: {}", specimenNo);
		String sectionCode = null;

		String specimenPrefix = Long.toString(specimenNo).substring(0, 2);
		log.debug("Extracted specimen prefix: {}", specimenPrefix);

		sectionCode = sectionCodeRepository.getSectionCode(specimenPrefix);

		if (sectionCode == null) {
			log.warn("Section code not found for specimen prefix: {}", specimenPrefix);
			throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
					"Section code not found for specimen prefix: " + specimenPrefix);
		}

		log.info("Section code successfully fetched and mapped for specimenNo: {}", specimenNo);
		return sectionCode;
	}

  /**
   * Validates the category number by comparing the values from the database
   * with the values provided in the {@link VerifyRequestDTO}. If any of the
   * category fields (code, year, or number) differ, it triggers a validation
   * method {@code whenValidateCategoryNumber}.
   *
   * @param verifyRequestDTO the request DTO containing specimen number, facility ID,
   *                         and category details to validate against the database.
   */
  public void categoryNumberValidation(VerifyRequestDTO verifyRequestDTO) throws DataAccessException{

    Optional<Map<String, String>> categoryDetailsOpt =
            rlRequestHeaderRepository.findCategoryDetails(
                    Long.valueOf(verifyRequestDTO.getSpecimenNo()),
                    verifyRequestDTO.getFacilityId());

    String autoGenCategoryYn = rlSectionCtlRepository.findAllowDuplicateTests(verifyRequestDTO.getFacilityId(), verifyRequestDTO.getSectionCode());

    String categoryCodeFromDb = "!!";
    String categoryYearFromDb = "!!";
    String categoryNumberFromDb = "!!";
    String newCategoryYear = verifyRequestDTO.getCategoryYear() == null || verifyRequestDTO.getCategoryYear().isEmpty()  ? "!!" : verifyRequestDTO.getCategoryYear();
    String newCategoryCode = verifyRequestDTO.getCategoryCode() == null || verifyRequestDTO.getCategoryCode().isEmpty()  ? "!!" : verifyRequestDTO.getCategoryCode();
    String newCategoryNumber = verifyRequestDTO.getCategoryNumber() == null || verifyRequestDTO.getCategoryNumber().isEmpty()  ? "!!" : verifyRequestDTO.getCategoryNumber();


    if (categoryDetailsOpt.isPresent()) {
      Map<String, String> categoryDetails = categoryDetailsOpt.get();
      categoryCodeFromDb = categoryDetails.get("categoryCode")!=null?categoryDetails.get("categoryCode"):"!!";
      categoryYearFromDb = categoryDetails.get("categoryYear")!=null?categoryDetails.get("categoryYear"):"!!";
      categoryNumberFromDb = categoryDetails.get("categoryNumber")!=null?categoryDetails.get("categoryNumber"):"!!";
    } else {
      log.error("No category details found for specimenNo: {} and facilityId: {}",
              verifyRequestDTO.getSpecimenNo(), verifyRequestDTO.getFacilityId());
    }

    boolean isMismatch =
            !categoryCodeFromDb.equalsIgnoreCase(newCategoryCode) ||
                    !categoryYearFromDb.equalsIgnoreCase(newCategoryYear) ||
                    !categoryNumberFromDb.equalsIgnoreCase(newCategoryNumber);

      if (isMismatch) {
          if (autoGenCategoryYn.equalsIgnoreCase(YesOrNoValue.NO.getValue()) && verifyRequestDTO.getCategoryNumber() == null) {
              log.debug("no category number entered from user");
          } else {
              whenValidateCategoryNumber(
                      verifyRequestDTO.getFacilityId(),
                      verifyRequestDTO.getSectionCode(),
                      verifyRequestDTO.getCategoryNumber(),
                      verifyRequestDTO.getCategoryCode(),
                      verifyRequestDTO.getCategoryYear(),
                      verifyRequestDTO.getLanguageId());
          }
      } else {
          log.debug("Category details match. No validation required.");
      }
  }
  
}

