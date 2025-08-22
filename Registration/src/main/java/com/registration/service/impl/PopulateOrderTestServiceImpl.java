package com.registration.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.dto.*;
import com.registration.repository.*;
import com.registration.service.InsertReflexTestService;
import com.registration.service.PopulateOrderTestService;
import com.registration.service.PostFormsCommitService;
import com.registration.service.RegistrationService;
//import jakarta.transaction.Transactional;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import com.registration.model.*;
import jakarta.validation.constraints.Null;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.registration.constant.*;
import com.registration.enums.*;
import com.registration.exception.*;
import com.registration.exception.ErrorCodes;
import org.springframework.transaction.annotation.Transactional;

import static com.registration.constant.Variables.VAR_DS;

import static com.registration.constant.Variables.VAR_AT;
import static com.registration.constant.Variables.VAR_SA;


@Slf4j
@Service
@RequiredArgsConstructor
public class PopulateOrderTestServiceImpl implements PopulateOrderTestService {

  private final OperationalModulesRepository operationalModulesRepository;
  private final OrderLineHistoryRepository orderLineHistoryRepository;
  private final RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
  private final ReferralTestCodeRepository referralTestCodeRepository;
  private final ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
  private final RegistrationServiceImpl registrationServiceImpl;
  private final TestCodeRepository testCodeRepository;
  private final OrOrderCatalogRepository orOrderCatalogRepository;
  private final OrOrderCatalogProcLinkRepository orderCatalogProcLinkRepository;
  private final RlRequestHeaderRepository rlRequestHeaderRepository;
  private final ApiService apiService;
  private final ObjectMapper objectMapper;
  private final ApiEndpoints apiEndpoints;
  private final UserDepartmentRepository userDepartmentRepository;
  private final RLReportsRepository rLReportsRepository;
  private final SyProcMsgRepository syProcMsgRepository;
  private final OrOrderLineRepository orOrderLineRepository;
  private final InsertReflexTestService insertReflexTestService;
  private final RegistrationService registrationService;
  private final PostFormsCommitService postFormsCommitService;
  private final OrderStatusCodeRepository orderStatusCodeRepository;

  public static final String ERROR_BL0633 = "BL0633";
  public static final String ERROR_TEXT = "errorText";
  public static final String SYS_MESSAGE_ID = "systemMessageId";
  public static final String MRSTAT = "MRSTAT";
  public static final String ERROR_CODE = "errorCode";
  public static final String ORDER_DATE_ITEM = "orderDateTime";
  public static final String STATUS_REG = "REG";
  public static final String VSTAT = "vStat";
  public static final String LONG_DESC = "longDesc";
  private static final String SCAN_REQUIRED = "scanRequiredYn";
  private static final String ALERT_REQUIRED = "alertRequiredYn";
  private static final String REMARKS_REQUIRED = "remarksRequiredYn";
  private static final String DEFAULT_VALUE = "N";

  /**
   * Populates order tests based on the order status code. Java implementation of the PL/SQL
   * procedure POPULATE_ORDER_TESTS.
   */
  public List<Map<String, Object>> populateOrderTests(String orderId, String orderTypeCode,
      String sectionCode, String languageId, String facilityId, String applicationVersion,
      String testCode)
      throws IOException, InterruptedException {
    log.info(
        "Starting populateOrderTests for orderId: {}, orderTypeCode: {}, sectionCode: {}, languageId: {}",
        orderId, orderTypeCode, sectionCode, languageId);
    List<Map<String, Object>> responseList = new ArrayList<>();

    // Get Order Status Types
    List<String> orderStatusTypes = getOrderStatusTypes("REG", applicationVersion);
    log.debug("Fetched order status types: {}", orderStatusTypes);

    // Fetch Order Lines
    List<Object[]> orderLines = orderLineHistoryRepository.findOrderLineHistory(orderId,
        orderTypeCode, orderStatusTypes);
    log.debug("Fetched {} order lines for orderId: {} and orderTypeCode: {}", orderLines.size(),
        orderId, orderTypeCode);
    String mStat = null;
    String pBtProductOrderedYn = YesOrNoValue.NO.getValue();
    String vModId;
    String vStat = "";
    for (Object[] orderLine : orderLines) {
      Map<String, Object> responseMap = new HashMap<>();
      vStat = (registrationServiceImpl.checkForIntervalTests(testCode) != null) ? registrationServiceImpl.checkForIntervalTests(testCode).toString() : null;
      String testCatalogDetails = getTestFromCatalog(testCode);
      log.debug("testCatalogDetails: {}", testCatalogDetails);
      OrderCatalogDTO orderCatalogDTO = getCatalogDetails(testCode);
      vModId =
          orderCatalogDTO.getContrModId() != null ? orderCatalogDTO.getContrModId() : "!";
      String orderLineNumber = orderLine[0] != null ? (orderLine[0]).toString() : null;
      if ("BT".equals(vModId)) {
        pBtProductOrderedYn = YesOrNoValue.YES.getValue();
      } else {
        responseMap.put("orderLineNumber", orderLine[0]);
        responseMap.put("testCode", testCode);
        responseMap.put("testCatalogDetails", testCatalogDetails);
        responseMap.put("catalogDetails", getCatalogDetails(testCode));
        Map<String, Object> testCodeDescription = getTestCodeDescription(testCatalogDetails,
            sectionCode, languageId, null, facilityId, applicationVersion);
        mStat =
            testCodeDescription.get(VSTAT) != null ? testCodeDescription.get(VSTAT)
                .toString() : null;
        if (YesOrNoValue.NO.getValue().equals(mStat)) {
          if (orderId != null) {
            Map<String, String> cancelCodeForSuspend = getCancelCodeForSuspend();
            if (cancelCodeForSuspend != null) {
              vStat =
                  cancelCodeForSuspend.get(VSTAT) != null
                      ? cancelCodeForSuspend.get(
                      VSTAT) : null;
            }
            if (YesOrNoValue.NO.getValue().equals(vStat)) {
              String errorMessage =
                  ErrorCodes.ERROR_RL7034 + "- "
                      + registrationServiceImpl.getErrorMessageByErrorCode(
                      ErrorCodes.ERROR_RL7034, languageId);
              throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
            }
          } else {
            String errorMessage =
                ErrorCodes.ERROR_RL1019 + "- " + registrationServiceImpl.getErrorMessageByErrorCode(
                    ErrorCodes.ERROR_RL1019, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
          }
        }

        if (Variables.VAR_S.equals(mStat) || orderId == null) {
          String errorMessage =
              ErrorCodes.ERROR_RL1020 + "- " + registrationServiceImpl.getErrorMessageByErrorCode(
                  ErrorCodes.ERROR_RL1020, languageId);
          throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
        }
        // Fetch LONG_DESC and ADDED_DATE from the repository
        Map<String, Object> additionalFields = fetchLongDescAndAddedDate(testCatalogDetails,
            sectionCode, languageId, orderId, orderLineNumber);
          responseMap.put(LONG_DESC, additionalFields.getOrDefault(LONG_DESC,""));
          responseMap.put("addedDate", additionalFields.getOrDefault("addedDate",""));
          responseMap.put(ORDER_DATE_ITEM, additionalFields.getOrDefault(ORDER_DATE_ITEM,""));
          responseMap.put("catalogDetails", getCatalogDetails(String.valueOf(orderLine[1])));
        responseList.add(responseMap);
      }
    }
    if (YesOrNoValue.YES.getValue().equals(pBtProductOrderedYn)) {
      insertCrossMatchTest(testCode, orderId, sectionCode, languageId, facilityId,
          applicationVersion);
    }
    log.info("populateOrderTests completed successfully for orderId: {}", orderId);
    return responseList;
  }

  public List<String> getOrderStatusTypes(String vMode, String appVersion) {
    List<String> statusList = new ArrayList<>();
    String l1 = "";
    String l2 = "";
    String l3 = "";
    String l4 = "";
    if ("REG".equalsIgnoreCase(vMode)) {
      if (Defaultvalues.APPLICATION_VERSION.equals(appVersion)) {
        l1 = "10";
        l2 = "15";
        l3 = "20";
        l4 = "23";
      } else {
        l1 = "10";
        l2 = "15";
        l3 = "10";
        l4 = "15";
      }
    } else if ("CAN".equalsIgnoreCase(vMode)) {
      if (Defaultvalues.APPLICATION_VERSION.equals(appVersion)) {
        l1 = "93";
        l2 = "96";
        l3 = "99";
        l4 = "99";
      } else {
        l1 = "96";
        l2 = "96";
        l3 = "99";
        l4 = "99";
      }
    } else {
      log.info("Invalid mode: {}", vMode);
    }
    statusList.add(l1);
    statusList.add(l2);
    statusList.add(l3);
    statusList.add(l4);
    return statusList;
  }

  OrderCatalogDTO getCatalogDetails(String catalogCode) {
    log.info("Fetching catalog details for catalogCode: {}", catalogCode);
    OrOrderCatalog orderCatalog = orOrderCatalogRepository.findByOrderCatalogCode(catalogCode);
    log.debug("Query executed for catalogCode: {} ", catalogCode);
    OrderCatalogDTO orderCatalogDTO = new OrderCatalogDTO();
    if (orderCatalog == null) {
      log.warn("No catalog details found for catalogCode: {}", catalogCode);
      orderCatalogDTO.setOrderCatalogCode(catalogCode);
      orderCatalogDTO.setOrderCategory(null);
      orderCatalogDTO.setContrModId(null);
      return orderCatalogDTO;
    }
    log.info("Successfully fetched catalog details for catalogCode: {}", catalogCode);

    orderCatalogDTO.setOrderCatalogCode(orderCatalog.getOrderCatalogCode());
    orderCatalogDTO.setOrderCategory(orderCatalog.getOrderCategory());
    orderCatalogDTO.setContrModId(orderCatalog.getContrModId());
    return orderCatalogDTO;
  }

  String getTestFromCatalog(String catalogCode) {
    log.info("Fetching test code from catalog for catalogCode: {}", catalogCode);
    String testCode = null;
    if (catalogCode != null) {
      testCode = orOrderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
          catalogCode, "LB", "RL");
    }
    if (testCode == null && catalogCode != null) {
      log.warn(
          "No test code found for catalogCode: {}. Returning first 10 characters of the catalogCode.",
          catalogCode);
      return catalogCode.substring(0, Math.min(catalogCode.length(), 10));
    }
    log.info("Successfully fetched test code: {} for catalogCode: {}", testCode, catalogCode);
    return testCode;
  }

  public TestCodesDTO mapToTestCodesDTO(Object[] row) {
    return new TestCodesDTO(
        null, // testCode (not retrieved in the query, set manually)
        null, // processDate (not retrieved in the query, set manually)
        String.valueOf(row[0]),  // longDesc
        String.valueOf(row[1]),  // groupTestYn
        String.valueOf(row[2]),  // promptResultYn
        String.valueOf(row[3]),  // resultNameText
        String.valueOf(row[4]),  // errorWarningFlag
        String.valueOf(row[5]),  // referredTestYn
        (row[6] != null) ? ((Number) row[6]).intValue() : null, // seqNo
        String.valueOf(row[7]),  // specimenTypeCode
        String.valueOf(row[8]),  // numericResultYn
        String.valueOf(row[9]),  // patientMarkerYn
        String.valueOf(row[10]), // status
        String.valueOf(row[11]), // reflexTestYn
        String.valueOf(row[12]), // detailblkNdStatus (same as status)
        String.valueOf(row[13]), // systemDefinedYn
        String.valueOf(row[14]), // intervalTestYn
        String.valueOf(row[15]), // systemDefinedInd
        String.valueOf(row[16]), // aliquotLabelYn
        (row[17] != null) ? ((Number) row[17]).intValue() : 0, // noOfAliquotLabels
        String.valueOf(row[18]), // slideLabelYn
        (row[19] != null) ? ((Number) row[19]).intValue() : 0, // noOfSlideLabels
        String.valueOf(row[20]), null,null,null // inhibitReportYn
    );
  }

  Map<String, Object> getTestCodeDescription(String vTestCode, String sectionCode,
                                             String languageId, String performSiteCode, String facilityId, String applicationVersion)
      throws IOException, InterruptedException {
    Map<String, Object> getTestCodeDescriptionMap = new HashMap<>();
    List<Object[]> results = rlTestCodeLangVWRepository.findTestDetailsNative(vTestCode,
        sectionCode, languageId);
    if (!results.isEmpty()) {
      TestCodesDTO testDetails = mapToTestCodesDTO(results.get(0));
      String vStat = testDetails.getStatus();
      String vSystemDefinedYn = testDetails.getSystemDefinedYn();
      String vSystemDefinedInd = testDetails.getSystemDefinedInd();
      int vRoPeriod = 0;
      HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(
          apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
      String ndHmcYn = ndHmcYnResponse.body();
      if (!YesOrNoValue.YES.getValue().equals(vSystemDefinedYn)
          && !Variables.VAR_BTS_UNIT.equals(vSystemDefinedInd)) {
        getTestCodeDescriptionMap.putAll(validateReferInOutStatus(performSiteCode,
            facilityId, vTestCode,
            vStat, applicationVersion, ndHmcYn));
      } else {
        getTestCodeDescriptionMap.put("vRoPeriod", vRoPeriod);
        getTestCodeDescriptionMap.put("vRoUnits", null);
        getTestCodeDescriptionMap.put("vAction", null);
        getTestCodeDescriptionMap.put("vDeptOnlyYn", null);
      }
    }
    return getTestCodeDescriptionMap;
  }

  public Map<String, Object> validateReferInOutStatus(String performSiteCode,
      String facilityId, String vTestCode,
      String vStat, String applicationVersion, String ndHmcYn) {
    Map<String, Object> returnMap = new HashMap<>();
    String vOrderCatalog;
    Integer vRoPeriod = 0;
    String vRoUnits = null;
    String vAction = null;
    String vDeptOnlyYn = null;
    String status = vStat;
    Map<String,Object> resultMap = new HashMap<>();
    if (performSiteCode == null) {
     resultMap =  referralTestCodeRepository.getEffStatus(facilityId, vTestCode);
     if(resultMap != null){
       status = (String) resultMap.get(VSTAT);
     }
      if (status == null) {
        Map<String, String> checkInReferOut = checkInReferOutForVStat(vTestCode,
            facilityId);
        status = checkInReferOut.get(VSTAT);
      }
    } else {
      status = referralTestCodeRepository.getEffStatus(facilityId, vTestCode,
          performSiteCode);
      if (status == null) {
        Map<String, String> checkInReferOut = checkInReferOutForVStat(vTestCode,
            facilityId);
        status = checkInReferOut.get(VSTAT);
      }
    }
    if (Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)
        && YesOrNoValue.YES.getValue().equals(ndHmcYn)) {
      vOrderCatalog = getOrderCatalogFromTest(vTestCode);
    } else {
      vOrderCatalog = getCatalogFromTests(vTestCode);
    }
    if (vOrderCatalog != null) {
      if (Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)) {
        OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode = orOrderCatalogRepository.findOrderCatalogByCode(
            vOrderCatalog);
        vRoPeriod = orderCatalogByCode.getChkForDuplBehindPeriod();
        vRoUnits = orderCatalogByCode.getChkForDuplBehindUnit();
        vAction = orderCatalogByCode.getChkForDuplBehindAction();
        vDeptOnlyYn = orderCatalogByCode.getDeptOnly();
      } else {
        OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode = orOrderCatalogRepository.findOrderCatalogByCodeWithoutBillYn(
            vOrderCatalog);
        vRoPeriod = orderCatalogByCode.getChkForDuplBehindPeriod();
        vRoUnits = orderCatalogByCode.getChkForDuplBehindUnit();
        vAction = orderCatalogByCode.getChkForDuplBehindAction();
        vDeptOnlyYn = orderCatalogByCode.getDeptOnly();
      }

    }
    returnMap.put(VSTAT, status);
    returnMap.put("vRoPeriod", vRoPeriod);
    returnMap.put("vRoUnits", vRoUnits);
    returnMap.put("vAction", vAction);
    returnMap.put("vDeptOnlyYn", vDeptOnlyYn);
    return returnMap;
  }

  //check_in_refer_out
  public Map<String, String> checkInReferOutForVStat(String vTestCode, String facilityId) {
    Map<String, String> checkInReferOutMap = new HashMap<>();
    String vStat = referredTestCodeAndDescriptionRepository.getVStat(facilityId, vTestCode);
    checkInReferOutMap.put(VSTAT, vStat);
    return checkInReferOutMap;
  }

  //INSERT_CROSSMATCH_TEST
  private void insertCrossMatchTest(String lastTestCodeRecord, String orderId, String sectionCode,
      String languageId, String facilityId, String applicationVersion)
      throws IOException, InterruptedException {
    Map<String, Object> testCodeDescription = getTestCodeDescription(lastTestCodeRecord,
        sectionCode, languageId, null, facilityId, applicationVersion);
    String mStat =
        testCodeDescription.get(VSTAT) != null ? testCodeDescription.get(VSTAT).toString()
            : null;

    if (YesOrNoValue.NO.getValue().equals(mStat)) {
      validateCancelCode(orderId, languageId);
    }
    if (Variables.VAR_S.equals(mStat) && orderId == null) {
      String errorMessage =
          ErrorCodes.ERROR_RL1020 + "- " + registrationServiceImpl.getErrorMessageByErrorCode(
              ErrorCodes.ERROR_RL1020, languageId);
      throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
    }
  }

  public void validateCancelCode(String orderId, String languageId) {
    String vStat = null;
    if (orderId != null) {
      Map<String, String> cancelCodeForSuspend = getCancelCodeForSuspend();
      if (cancelCodeForSuspend != null) {
        vStat = cancelCodeForSuspend.get(VSTAT) != null ? cancelCodeForSuspend.get(
            VSTAT) : null;
      }
      if (YesOrNoValue.NO.getValue().equals(vStat)) {
        String errorMessage =
            ErrorCodes.ERROR_RL7066 + "- " + registrationServiceImpl.getErrorMessageByErrorCode(
                ErrorCodes.ERROR_RL7066, languageId);
        throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
      }
    } else {
      String errorMessage =
          ErrorCodes.ERROR_RL1019 + "- " + registrationServiceImpl.getErrorMessageByErrorCode(
              ErrorCodes.ERROR_RL1019, languageId);
      throw new BusinessException(ErrorCodes.ERROR_RL1019, errorMessage);
    }
  }

  public String getOrderCatalogFromTest(String vTestCode) {
    return orOrderCatalogRepository.findOrderCatalog(vTestCode);
  }

  /* PROCEDURE NAME : GET_CATALOG_FROM_TEST */
  public String getCatalogFromTests(String vTestCode) {
    String orderCatalogCode = null;
    orderCatalogCode = orOrderCatalogRepository.findOrderCatalogCode(vTestCode);
    return orderCatalogCode;
  }

  Map<String, Object> fetchLongDescAndAddedDate(String testCode, String sectionCode,
                                                String languageId, String orderId, String orderLineNumber) {
    log.info(
        "Fetching longDesc and orderDateTime for testCode: {}, sectionCode: {}, languageId: {}, orderId: {}",
        testCode, sectionCode, languageId, orderId);

    Map<String, Object> result = new HashMap<>();

    // Fetch longDesc from RLTestCodeLangVW repository
    Optional<RLTestCodeLangVW> queryResult = rlTestCodeLangVWRepository.findLongDescAndAddedDate(
        testCode, sectionCode, languageId);
    if (queryResult.isPresent()) {
      RLTestCodeLangVW dto = queryResult.get();
      result.put(LONG_DESC, dto.getLongDesc());
      log.debug("Fetched longDesc: {} for testCode: {}", dto.getLongDesc(), testCode);
    } else {
      log.warn(
          "No data found for testCode: {}, sectionCode: {}, languageId: {}. Returning null for longDesc.",
          testCode, sectionCode, languageId);
      result.put(LONG_DESC, null);
    }
    // Fetch orderDateTime from the OrderLineHisVw repository
    Optional<Date> orderDateTime = Optional.ofNullable(
        orderLineHistoryRepository.findOrderDateTimeByOrderId(orderId,
            Integer.valueOf(orderLineNumber)));
    if (orderDateTime.isPresent()) {
      result.put(ORDER_DATE_ITEM, orderDateTime.get());
      log.debug("Fetched orderDateTime: {} for orderId: {}", orderDateTime.get(), orderId);
    } else {
      log.warn("No orderDateTime found for orderId: {}. Returning null.", orderId);
      result.put(ORDER_DATE_ITEM, null);
    }
    log.info("Completed fetching longDesc and orderDateTime for testCode: {}", testCode);
    return result;
  }

  /* PROCEDURE NAME : CHECK_CANCEL_CD_FOR_SUSPEND_YN*/
  public Map<String, String> getCancelCodeForSuspend() {
    Map<String, String> result = new HashMap<>();
    List<Object[]> records = orOrderCatalogRepository.findCancelCodeForSuspend();
    if (records.isEmpty()) {
      result.put("status", "N");
      return result;
    }
    for (Object[] recordObj : records) {
      String cancelCode = recordObj[0] != null ? recordObj[0].toString() : "";
      String longDesc = recordObj[1] != null ? recordObj[1].toString() : "";
      result.put("cancelCode", cancelCode);
      result.put(LONG_DESC, longDesc);
    }
    result.put("status", "Y");
    return result;
  }
  
  /* PROCEDURE NAME : RL_PAT_CHART_ACCESS */
  public String checkPatientChartAccess(String sectionCode, String userId, String facilityId) {
      String result = userDepartmentRepository.getPatientChartAccess(sectionCode, userId, facilityId);
      return result != null ? result : "N"; // Ensure it returns 'N' if no data is found
  }
  
  /* PROCEDURE NAME : RL_CHECK_BAR_SCAN_SETUPS */
  public Map<String, Object> getScanSetup(String functionId, String patientClass) {
      Map<String, Object> result = userDepartmentRepository.findScanSetup(functionId, patientClass);
      
      if (result == null) {
          result = new HashMap<>();
          result.put(SCAN_REQUIRED, DEFAULT_VALUE);
          result.put(ALERT_REQUIRED, DEFAULT_VALUE);
          result.put(REMARKS_REQUIRED, DEFAULT_VALUE);
      }
      return result;
  }
  
  /* PROCEDURE NAME : RL_UPDATE_SHIFT_STAT */
  public void rlUpdateShiftStat(String facilityId, String specimenNo, String sectionCode) {
      Map<String, Object> shiftTimes = rLReportsRepository.findShiftTimesForFacility(facilityId);
      if (shiftTimes == null || shiftTimes.isEmpty()) {
          shiftTimes = rLReportsRepository.findDefaultShiftTimes();
      }
      if (shiftTimes == null || shiftTimes.isEmpty()) {
          shiftTimes = Collections.emptyMap();
      }
      
      int instrumentTestCount = rLReportsRepository.countInstrumentTests(facilityId, specimenNo);
      log.debug("Instrument Test Count: {}, {}", instrumentTestCount, shiftTimes);
      String todayDate = LocalDate.now().toString(); // Convert current date to YYYY-MM-DD
      int shiftStatCount = rLReportsRepository.countShiftWiseStatHdr(facilityId, todayDate, sectionCode);
      log.debug("Shift Wise Stat Count: {}", shiftStatCount);
      if (shiftStatCount == 0) {
          log.debug("No record found, inserting into RL_SHIFT_WISE_STAT_HDR...");
          rLReportsRepository.insertShiftWiseStatHdr(facilityId, todayDate, sectionCode);
      } else {
          log.debug("Record already exists, no insert needed.");
      }
      rLReportsRepository.insertShiftWiseStatDtl(facilityId, todayDate, sectionCode, shiftStatCount);
  }

  /**
   * Registers an error by inserting a new record into the SY_PROC_MSG table.
   * This method logs error details related to a process execution failure.
   * PROCEDURE NAME : SYGENPRC.REGISTER_ERROR
   *
   * @param facilityId   The ID of the operating facility (required, cannot be null).
   * @param procId       The process ID associated with the error (required, cannot be null).
   * @param failedProcId The ID of the failed process, if applicable (optional).
   * @param appMsg       The application message describing the error (optional).
   * @param errMsg       The detailed error message (optional).
   * @param appErrKey    The application error key for reference (optional).
   * @throws IllegalArgumentException if {@code facilityId} or {@code procId} is null.
   */
  @Transactional
  public void registerError(Integer facilityId, String procId, String failedProcId, String appMsg, String errMsg, String appErrKey) {
    SyProcMsg syProcMsg = new SyProcMsg();
    syProcMsg.setOperatingFacilityId(facilityId.toString());  // Convert Integer to String
    syProcMsg.setProcId(procId.length() > 30 ? procId.substring(0, 30) : procId);
    syProcMsg.setFailedProcId(failedProcId != null && failedProcId.length() > 30 ? failedProcId.substring(0, 30) : failedProcId);
    syProcMsg.setAppMsg(appMsg != null && appMsg.length() > 4000 ? appMsg.substring(0, 4000) : appMsg);
    syProcMsg.setErrMsg(errMsg != null && errMsg.length() > 4000 ? errMsg.substring(0, 4000) : errMsg);
    syProcMsg.setMsgDateTime(new Date());  // SYSDATE equivalent in Java
    syProcMsg.setAppKey(appErrKey != null && appErrKey.length() > 4000 ? appErrKey.substring(0, 4000) : appErrKey);
    syProcMsgRepository.save(syProcMsg);
  }

  @Transactional
  public void updateOrderLineStatusReq(
          String specimenNo,
          String orderId,
          String orderTypeCode,
          String testCode,
          String mordStatus,
          String cancelReason,
          String userId,
          String workStationNumber) {

    try {
      String orderCatalog = insertReflexTestService.getCatalogFromTests(testCode);
      if (orderCatalog == null || orderCatalog.isEmpty()) {
        log.error("Order catalog not found for test code: {}", testCode);
        return;
      }
      String modifiedAtWsNo = workStationNumber;
      Optional<Object[]> orderLineOpt = orOrderLineRepository.findOrderLine(orderId, orderTypeCode, orderCatalog);
      String ordStatus = null;
      String accessionNum = null;
      String contOrderInd = null;
      String parentOrderId = null;
      if (orderLineOpt.isPresent()) {
        Object[] row = orderLineOpt.get();
        if (row.length > 0) {
          Object[] values = (Object[]) row[0];

          ordStatus = values[0] != null ? values[0].toString() : null;
          log.info("row[0] {}", row[0]);
          accessionNum = values[1] != null ? values[1].toString() : null;
          contOrderInd = values[2] != null ? values[2].toString() : null;
          parentOrderId = values.length > 3 && values[3] != null ? values[3].toString() : null;
          log.info("ordStatus: {}, accessionNum: {}, contOrderInd: {}, parentOrderId: {}",
                  ordStatus, accessionNum, contOrderInd, parentOrderId);
        }

      }

      if (accessionNum == null) {
        orOrderLineRepository.updateOrderLinesWithSpecimen(specimenNo, mordStatus, userId, orderId, orderTypeCode, orderCatalog);
      } else {
        orOrderLineRepository.updateOrderLinesWithoutSpecimen(mordStatus, userId, orderId, orderTypeCode, orderCatalog);
      }

      if (VAR_DS.equals(contOrderInd)) {
        insertReflexTestService.updateOrderLineParentChildL(orderTypeCode, orderCatalog, parentOrderId, cancelReason, userId);
      }

    } catch (Exception e) {
      log.error("Error updating order line status: {}", e.getMessage());
      throw new RuntimeException("Error updating order line status: " + e.getMessage(), e);
    }
  }
}
