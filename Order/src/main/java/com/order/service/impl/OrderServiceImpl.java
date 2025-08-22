package com.order.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.client.ApiService;
import com.order.config.ApiEndpoints;
import com.order.constant.*;
import com.order.dto.*;
import com.order.enums.Episode;
import com.order.enums.EpisodeType;
import com.order.enums.YesOrNoValue;
import com.order.exception.*;
import com.order.model.*;
import com.order.repository.*;
import com.order.service.*;
import com.order.enums.Status;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The type Order service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Value("${section.indicator.default}")
    private String defaultSectionIndicator;

    private static final String CUSTOMER_ALMO = "ALMO";
    private static final String YES = "Y";
    private static final String NO = "N";
    private static final Pattern PHYSICIAN_ID_PATTERN = Pattern.compile("^[\\d_\\-/.]+$");
    private final OrderHistoryService orderHistoryService;
    private final OrderHistoryRepository orderHistoryRepository;
    private final OrderLineHistoryService orderLineHistoryService;
    private final OrOrderLineLbService orOrderLineLbService;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    private final OrderLineHisVwRepository orderLineHisVwRepository;
    private final OrderCatalogRepository orderCatalogRepository;
    private final TestCodeRepository testCodeRepository;
    private final OrderCommentRepository orderCommentRepository;
    private final PatientMasterRepository patientMasterRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final CategoryCodeLangVwRepository categoryCodeLangVwRepository;
    private final CategoryCodeRepository categoryCodeRepository;
    private final RequestCommentCodeLanguageVwRepository requestCommentCodeLanguageVwRepository;
    private final ClinicalRecordRepository clinicalRecordRepository;
    private final ClinicalSectionRepository clinicalSectionRepository;
    private final SectionCodeRepository sectionCodeRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final SectionDetailRepository sectionDetailRepository;
    private final ReferralRepository referralRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final CancellationCodeRepository cancellationCodeRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    private final RlRequestDetailsRepository rlRequestDetailsRepository;
    private final SmMessageRepository smMessageRepository;
    private final RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    private final OrderLineHistoryRepository orderLineHistoryRepository;
    private final ReferralTestCodeRepository referralTestCodeRepository;
    private final ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
    private final SmListItemLangRepository smListItemLangRepository;
    private final OpClinicLangRepository opClinicLangRepository;
    private final IpNursingUnitLangRepository ipNursingUnitLangRepository;
    private final IpWardRepository ipWardRepository;
    private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    private final OrOrderFieldValuesRepository orOrderFieldValuesRepository;
    private final OrderStatusCodeRepository orderStatusCodeRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final EpisodeRepository episodeRepository;
    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;
    private final RlAnatomySiteCodeLangVwRepository rlAnatomySiteCodeLangVwRepository;
    private final TransferSerialNumberRepository transferSerialNumberRepository;
    private final IpOpenEpisodeRepository ipOpenEpisodeRepository;
    private final OpEpisodeRepository opEpisodeRepository;
    private final OpVisitRepository opVisitRepository;
    private final OperationalModulesRepository operationalModulesRepository;
    private final BdDonorMastRepository bdDonorMastRepository;
    private final RlParamRepository rlParamRepository;
    private final RlReferralRepository rlReferralRepository;
    private final BdParamRepository bdParamRepository;
    private final JdbcTemplate jdbcTemplate;
    private final RlScreenUnitsOutstandRepository rlScreenUnitsOutstandRepository;
    private final BtParamRepository btParamRepository;
    private final GroupService groupService;
    private final SiteParamRepository siteParamRepository;
    private final MpEpisodeTypeVwRepository mpEpisodeTypeVwRepository;
    private final BlAmReferralRepository blAmReferralRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private ApiEndpoints apiEndpoints;
    private static final String APPLICATION_VERSION = "4.1";
    private static final String DEFAULT_VSTAT = "N";
    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String NATIONALITY_CODE = "nationalityCode";
    private static final String DEFAULT_BT_BD_INDICATOR = "BD";
    private static final int departmentInstructionsLength = 4000;
    private static final Map<String, Object> billingPanelMap = new HashMap<>();
    private static final String ERROR_MSG = "errorMsg";
    private static final String ERROR_TEXT = "errorText";
    private static final String P_SYS_MESSAGE_ID = "pSysMessageId";
    private static final String DISPLAY_ERROR = "dispError";
    private static final String ALERT = "alert";
    private static final String TEST_CODE_ALERT = "testCodeAlert";
    /**
     * Retrieves detailed order data based on the given facility ID, specimen number, language ID, and application version.
     * This method fetches and processes multiple data points, including facility details, order details, comments, and clinical history.
     *
     * @param facilityId         the identifier of the facility.
     * @param specimenNo         the specimen number associated with the order.
     * @param languageId         the identifier of the language for localization.
     * @param applicationVersion the version of the application in use.
     * @return a {@link Map} containing all relevant order data, including order details, comments, clinical history, and tests.
     * @throws IOException          if an error occurs while making API calls or reading responses.
     * @throws InterruptedException if the thread executing the method is interrupted.
     */
    @Override
    public Map<String, Object> populateSpecimenDetails(String facilityId, Long specimenNo, String languageId, String applicationVersion,String workStationNo) throws IOException, InterruptedException,RuntimeException {
        log.info("Entering populateSpecimenDetails with Facility ID: {}, Specimen No: {}, Language ID: {}, Application Version: {}",
            facilityId, specimenNo, languageId, applicationVersion);
        Map<String, Object> orderDataMap = new HashMap<>();
        String vStat = null;
        String lErrorText = null;
        String orderExistsYn = null;
        log.debug("Making API call to fetch facility data for Facility ID: {}", facilityId);
        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
        Map<String, Object> paramForFacilityMap = objectMapper.readValue(response.body(), Map.class);
        Optional<String> orderIdOptional = orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString());
        String vStatValue = checkSpecimenRegistered(specimenNo.toString(), facilityId, vStat);
        String lErrorTextValue = null;
        if (vStatValue.equals("Y")) {
            lErrorTextValue = orderRegisteredYn(facilityId, null, null, 1, specimenNo, lErrorText);
        }
        if (lErrorTextValue != null) {
            String errorMessage = lErrorTextValue + "- " + getErrorMessageByErrorCode(lErrorTextValue, languageId);
            log.error(lErrorTextValue + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        String orderId = orderIdOptional.get();
        Map<String, Object> checkAndChangeDepartment = checkAndChangeDepartment(specimenNo);
        String orderTypeCode = checkAndChangeDepartment.get("orderTypeCode").toString();
        Map<String, Object> orderDetaillMap = getOrderDetails(paramForFacilityMap, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, orderExistsYn);
        if (orderDetaillMap.isEmpty()) {
            String errorMessage = ErrorCodes.ERROR_RL7297 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7297, languageId);
            log.error(ErrorCodes.ERROR_RL7297 + errorMessage);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }

        Map<String, Object> alertMap = getOrDetail(orderId, specimenNo, facilityId, languageId, orderTypeCode, applicationVersion, workStationNo);
        String sectionCode = checkAndChangeDepartment.get("sectionCode").toString();
        List<Map<String, Object>> maps = populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);
        List<Object> displayError = new ArrayList<>();
        List<Object> alerts = new ArrayList<>();
        Set<String> mandatoryTestCodes = new HashSet<>();
        maps.forEach(test -> {
            if (test.get(DISPLAY_ERROR) != null) {
                displayError.add(test.get(DISPLAY_ERROR));
                Object catalogDetails = test.get("testCatalogDetails");
                if (catalogDetails != null) {
                    mandatoryTestCodes.add(catalogDetails.toString());
                }
            }
            if (test.get(TEST_CODE_ALERT) != null) {
                alerts.add(test.get(TEST_CODE_ALERT));
            }
        });
        if(!mandatoryTestCodes.isEmpty()) {
            orderDataMap.put("mandatoryTestCodes", mandatoryTestCodes);
        }
        orderDataMap.put(DISPLAY_ERROR, displayError);
        orderDataMap.put(TEST_CODE_ALERT, alerts);

        Map<String, Object> orderCommentMap = getOrderComments(orderId, orderTypeCode, sectionCode);
        Object patientId = orderDetaillMap.get("patientId");
        Map<String, Object> orderClinicalHistory = populateClinicalHistory(patientId.toString(), specimenNo, facilityId, languageId, sectionCode);
        orderDataMap.putAll(orderDetaillMap);
        orderDataMap.putAll(orderCommentMap);
        orderDataMap.putAll(orderClinicalHistory);
        orderDataMap.putAll(checkAndChangeDepartment);
        orderDataMap.put("orderTests", maps);

        Map<String, Object> requestSlipData = enableDisableRequestSlip(facilityId, sectionCode);
        orderDataMap.put("enabled", requestSlipData.get("enabled"));
        orderDataMap.put("printRequestSlip", requestSlipData.get("printRequestSlip"));
        log.info("Successfully populated specimen details for Specimen No: {}", specimenNo);
        return orderDataMap;
    }

    /**
     * Validates the order details and retrieves additional information about the patient, source description,
     * ordering facility, and performing site based on the provided parameters.
     *
     * @param facilityId         the identifier of the facility.
     * @param specimenNo         the specimen number associated with the order.
     * @param orderId            the identifier of the order.
     * @param languageId         the identifier of the language for localization.
     * @param orderTypeCode      the code representing the type of the order.
     * @param applicationVersion the version of the application in use.
     * @return a {@link Map} containing validated order data and additional details about the patient,
     * source, facility, and performing site.
     * @throws IOException          if an error occurs during API calls or response parsing.
     * @throws InterruptedException if the thread executing the method is interrupted.
     */
    @Override
    public Map<String, Object> validateOrderId(String facilityId, Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, Boolean ack, String workStationNo) throws IOException, InterruptedException {
        Map<String, Object> validateOrderMap = new HashMap<>();
        String orderExistsYn = null;
        String vValidYn = null;
        log.debug("Fetching facility data for facilityId: {}", facilityId);
        HttpResponse<String> paramForFacilityResponse = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
        Map<String, Object> paramForFacilityMap = objectMapper.readValue(paramForFacilityResponse.body(), Map.class);

        log.debug("Fetching order details for orderId: {}, specimenNo: {}", orderId, specimenNo);
        Map<String, Object> orderDetaillMap = null;
        orderDetaillMap = getOrderDetails(paramForFacilityMap, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, orderExistsYn);
        Object performSiteCodeOrderDetailMap = null;

        if (orderDetaillMap != null ){
        orderExistsYn = (String) orderDetaillMap.get("orderExistsYn");
        String orderDate = orderHistoryRepository.getOrderDate(orderId, orderTypeCode);
        log.debug("Fetch orderDate: {}", orderDate);
        validateOrderMap.put("orderDate", convertToIsoDateTime(orderDate));
        validateOrderMap.putAll(orderDetaillMap);
        performSiteCodeOrderDetailMap = orderDetaillMap.get("performSiteCode");
        }
        if (performSiteCodeOrderDetailMap != null) {
            String getPerformSiteDescUrl = apiEndpoints.getFacility() + "api/facility/getPerformSiteDesc/"
                + facilityId + "/"
                + orderDetaillMap.get("performSiteCode").toString() + "/"
                + languageId;
            HttpResponse<String> getPerformSiteDescResponse = apiService.makeApiCallForGet(getPerformSiteDescUrl);
            String performSiteDesc = getPerformSiteDescResponse.body();
            validateOrderMap.put("performSiteDesc", performSiteDesc);
        }
        log.info("Validating order existence for orderExistsYn: {}", orderExistsYn);
        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
        Map<String, Object> regPossBeforeCollYnValue = objectMapper.readValue(response.body(), Map.class);
        String regPossBeforeCollYn = regPossBeforeCollYnValue.get("regPossibleBeforeCollYn") == null ? "N" : regPossBeforeCollYnValue.get("regPossibleBeforeCollYn").toString();
        String orderStatus = Objects.toString(orderDetaillMap.get("orderStatus"), "XX");
        String patientId = String.valueOf(orderDetaillMap.get("patientId"));
        String patientClass = String.valueOf(orderDetaillMap.get("patientClass"));
        String consultantCode = String.valueOf(orderDetaillMap.get("consultantCode"));
        Long episodeNo = Optional.ofNullable(orderDetaillMap.get("episodeNo"))
            .filter(obj -> obj instanceof Long || obj instanceof String) // Ensure valid types
            .map(obj -> {
                try {
                    return obj instanceof Long ? (Long) obj : Long.parseLong(obj.toString());
                } catch (NumberFormatException e) {
                    log.error("Invalid episodeNo format: {}", obj, e);
                    return null;
                }
            })
            .orElse(null);
        if ("C".equals(orderExistsYn)) {
            String errorMessage = ErrorCodes.ERROR_RL7039 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7039, languageId);
            log.error(ErrorCodes.ERROR_RL7039 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);

        } else if ("N".equals(orderExistsYn)) {
            String lErrorText = null;
            String vStatInd = null;
            orderRegisteredYn(facilityId, orderId, orderTypeCode, 1, null, lErrorText);
            if (lErrorText != null) {
                log.error("Error in order registration: {}", lErrorText);
            }
        } else if ("R".equals(orderExistsYn)) {
            String errorMessage = ErrorCodes.ERROR_RL7083 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7083, languageId);
            log.error(ErrorCodes.ERROR_RL7083 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if (("N".equals(regPossBeforeCollYn)) && (orderDetaillMap.get("collectionDateTime") == null)) {
            String errorMessage = ErrorCodes.ERROR_RL7040 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040, languageId);
            log.error(ErrorCodes.ERROR_RL7040 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        else if (orderDetaillMap.containsKey("startDateTime")) {
            Timestamp timestamp = (Timestamp) orderDetaillMap.get("startDateTime");
            LocalDateTime startDateTime = timestamp.toLocalDateTime();
            LocalDateTime tomorrow = LocalDate.now().plusDays(1).atStartOfDay();
 			log.info("startDateTime : {},tomorrow Date :{}", startDateTime, tomorrow);
            if (startDateTime.isAfter(tomorrow)) {
                String errorMessage = ErrorCodes.ERROR_RL7041 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, languageId);
                log.error(ErrorCodes.ERROR_RL7041 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        } else {
            String vStatusType = null;
            vValidYn = checkOrderStatusType(orderStatus, vStatusType, vValidYn);
            if (vValidYn.equals("N")) {
                String errorMessage = ErrorCodes.ERROR_RL3244 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
                log.error(ErrorCodes.ERROR_RL3244 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        }
        if (orderId != null) {
            Map<String, String> checkGttOrderMap = checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId);
            String vStat = checkGttOrderMap.get("vStat");
            String errorText = checkGttOrderMap.get("errorText");
            Map<String, Object> alert = new HashMap<>();
            alert.put("isInterval", false);

            if ((vStat != null ? vStat : "N").equals("Y")) {
                String errorCode = (errorText != null && errorText.contains("|"))
                        ? ErrorCodes.ERROR_RL7117
                        : ErrorCodes.ERROR_RL7118;

                String intervalAlertMessage = getErrorMessageByErrorCode(errorCode, languageId);

                if (intervalAlertMessage != null && !intervalAlertMessage.isBlank()) {
                    intervalAlertMessage = intervalAlertMessage.replace("%1", orderId != null ? orderId : "");

                    if (errorCode.equals(ErrorCodes.ERROR_RL7117)) {
                        intervalAlertMessage = intervalAlertMessage.replace("%2", specimenNo != null ? String.valueOf(specimenNo) : "");
                    }

                    alert.put("isInterval", true);
                    alert.put("intervalAlertMessage", errorCode + "- " + intervalAlertMessage);
                }
            }
            validateOrderMap.put("alert", alert);
        }
// procedure used : VALIDATE_EPISODE_NO
        Map<String, Object> episodeDetailMap = validateEpisodeNo(orderId, patientClass, episodeNo, facilityId,patientId, languageId, workStationNo);
        validateOrderMap.putAll(episodeDetailMap);

        // Fetch patient details via API using patientId from order details
        //procedure : fetch_in_out_patient_dtl
        log.debug("Fetching patient details for patientId: {}", orderDetaillMap.get("patientId"));
        String patientDetailUrl = String.format("%sapi/patient/patient-details/%s/%s/%s/%s/%s/%s", apiEndpoints.getPatient(), patientId, patientClass, orderId, facilityId, consultantCode, languageId);
        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map<String, Object> patientDetailMap = objectMapper.readValue(patientDetailResponse.body(), Map.class);
        validateOrderMap.putAll(patientDetailMap);

        //procedure : GET_SOURCE_DESC
        String sourceType = Optional.ofNullable(orderDetaillMap.get("sourceTypeShort")).map(Object::toString).orElse(null);
        String sourceCode = Optional.ofNullable(orderDetaillMap.get("sourceCode")).map(Object::toString).orElse(null);
        String episodeType = Optional.ofNullable(patientDetailMap.get("episodeTypeShort")).map(Object::toString).orElse(null);
        if(sourceType != null) {
            Map<String, Object> sourceDescMap = getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId);
            validateOrderMap.putAll(sourceDescMap);
        }

        //procedure used : get_ordered_facility_name
        if (orderId != null) {
            log.debug("Fetching facility name for facilityId: {}", facilityId);
            HttpResponse<String> operatingFacilityNameResponse = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/facility-name/" + facilityId);
            String operatingFacilityName = operatingFacilityNameResponse.body();
            validateOrderMap.put("orderingFacilityName", operatingFacilityName);
        }
        if(episodeType != null) {
            Map<String, String> policyAlert = whenValidateItemEpisodeNo(patientId, applicationVersion, episodeType, episodeNo, facilityId, languageId);
            validateOrderMap.put("policyAlert", policyAlert);
        }
        //procedure used : get_site_desc
        String performSiteCode = Optional.ofNullable(orderDetaillMap.get("performSiteCode")).map(Object::toString).orElse(null);
        log.debug("Checking perform site code: {}", performSiteCode);
        log.debug("Calculating total days for orderId: {}", orderId);
        if (!ObjectUtils.isEmpty(orderId)) {
            String orderDateTime = orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode);
            int rlGetDayInYear = rlGetDayInYear(orderDateTime, true);
            validateOrderMap.put("totDays", rlGetDayInYear);
        } else if (!ObjectUtils.isEmpty(paramForFacilityMap.get("registerDateTime").toString())) {
            int rlGetDayInYear = rlGetDayInYear(paramForFacilityMap.get("registerDateTime").toString(), false);
            validateOrderMap.put("totDays", rlGetDayInYear);
        }
        return validateOrderMap;
    }

    public Map<String, String> checkGttOrder(String orderTypeCode, Long specimenNo, String orderId, String facilityId) {
        Map<String, String> result = new HashMap<>();
        result.put("vStat", "N");

        Long orderCount = rlIntervalTestSpecimensRepository.getOrderCount(orderId, orderTypeCode, facilityId);
        if (orderCount > 0) {
            if (specimenNo != null && specimenNo != 0) {
                result.put("errorText", orderId + "|" + specimenNo);
            } else {
                result.put("errorText", orderId);
            }
            result.put("vStat", "Y");
        }
        return result;
    }

    /**
     * Calculates the day of the year for the given date string.
     * The format of the date depends on the provided flag:
     * - If the flag is true, the date format is "dd/MM/yyyy".
     * - If the flag is false, the date format is "dd/MM/yyyy HH:mm".
     *
     * @param orderDateTime the date string to be parsed and calculated.
     * @param flag          a boolean indicating the date format to use for parsing.
     * @return the day of the year as an integer, or 0 if an exception occurs during parsing.
     */
    private int rlGetDayInYear(String orderDateTime, boolean flag) {
        try {
            if (flag) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate date = LocalDate.parse(orderDateTime, formatter);
                int year = date.getYear();
                LocalDate firstDayOfYear = LocalDate.of(year, 1, 1);
                return (int) (date.toEpochDay() - firstDayOfYear.toEpochDay() + 1);
            } else {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                LocalDate date = LocalDate.parse(orderDateTime, formatter);
                int year = date.getYear();
                LocalDate firstDayOfYear = LocalDate.of(year, 1, 1);
                return (int) (date.toEpochDay() - firstDayOfYear.toEpochDay() + 1);
            }
        } catch (Exception e) {
            log.error("Failed to parse date: {} with flag: {}. Error: {}", orderDateTime, flag, e.getMessage());
            return 0;
        }
    }

    /**
     * Retrieves order details for a given orderId and related parameters.
     *
     * @param paramForFacility   a map containing facility-related parameters.
     * @param orderId            the order ID.
     * @param languageId         the language ID.
     * @param orderTypeCode      the order type code.
     * @param applicationVersion the application version.
     * @return a map containing the order details such as patient ID, episode number, priority, and more.
     */
    @Override
    public Map<String, Object> getOrderDetails(Map<String, Object> paramForFacility, Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, String orderExistsYn) {
        log.info("Fetching order details for Order ID: {}", orderId);
        OrderHistoryEntity orderHistoryData = null;
        OrderLineHistoryEntity orderLineHistory = null;
        OrOrderLineLb orderLine = null;
        orderExistsYn = "Y";
        Map<String, Object> orderDetailsMap = new HashMap<>();
        String[] orderStatusTypeArray = new String[4];
        String regossibleBeforeDispYn = paramForFacility.get("regossibleBeforeDispYn") == null ? "N" : paramForFacility.get("regossibleBeforeDispYn").toString();
        String regPossibleBeforeCollYn = paramForFacility.get("regPossibleBeforeCollYn") == null ? "N" : paramForFacility.get("regPossibleBeforeCollYn").toString();
        getOrderStatusType(applicationVersion, "REG", orderStatusTypeArray);
        orderHistoryData = orderHistoryService.findOrderHistory(orderId, orderTypeCode, applicationVersion, orderStatusTypeArray[0], orderStatusTypeArray[1], orderStatusTypeArray[2], orderStatusTypeArray[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
        orderLineHistory = orderLineHistoryService.findByOrderId(orderId, orderTypeCode, applicationVersion, orderStatusTypeArray[0], orderStatusTypeArray[1], orderStatusTypeArray[2], orderStatusTypeArray[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
        orderLine = orOrderLineLbService.findByOrderId(orderId, orderTypeCode, applicationVersion, orderStatusTypeArray[0], orderStatusTypeArray[1], orderStatusTypeArray[2], orderStatusTypeArray[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);

        if (orderHistoryData == null || orderLineHistory == null || orderLine == null) {
            log.warn("Order not found or incomplete data for Order ID: {}", orderId);
            orderExistsYn = "N";
            orderExistsYn = checkOrderCancelled(orderId, orderExistsYn, orderStatusTypeArray);
            if (!"C".equals(orderExistsYn)) {
                orderExistsYn = checkOrderRegistered(orderId, orderExistsYn, orderStatusTypeArray);
                if ("R".equals(orderExistsYn)) {
                    orderExistsYn = "R";
                }
            } else {
                orderExistsYn = "C";
            }
            orderDetailsMap.put("orderExistsYn", orderExistsYn);
        } else {
            orderDetailsMap.put("orderId", orderId);
            orderDetailsMap.put("episodeNo", orderHistoryData.getEpisodeId() != null ? orderHistoryData.getEpisodeId() : null);
            orderDetailsMap.put("patientId", orderHistoryData.getPatientId() != null ? orderHistoryData.getPatientId() : null);
            orderDetailsMap.put("tfrVisitNo", orderHistoryData.getEpisodeVisitNum() != null ? orderHistoryData.getEpisodeVisitNum() : null);
            orderDetailsMap.put("consultantCode", orderHistoryData.getOrdPractId() != null ? orderHistoryData.getOrdPractId() : null);
            orderDetailsMap.put("sourceCode", orderHistoryData.getSourceCode() != null ? orderHistoryData.getSourceCode() : null);
            String sourceType = switch (orderHistoryData.getSourceType()) {
                case "N" -> "W";
                case "R" -> "E";
                default -> orderHistoryData.getSourceType();
            };
            //orderDetailsMap.put("sourceType", sourceType);
            orderDetailsMap.put("specType", orderLine.getSpecimenType());
            String urgencyIndr = switch (orderLineHistory.getPriority()) {
                case "S" -> "S";
                case "Y" -> "U";
                case "N" -> "R";
                default -> orderHistoryData.getPriority();
            };
            if (urgencyIndr == null || !Set.of(Variables.VAR_U, Variables.VAR_R, Variables.VAR_S).contains(urgencyIndr)) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1069, languageId);
                errorMessage = ErrorCodes.ERROR_RL1069 + "- " + errorMessage;
                throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
            }
            orderDetailsMap.put("urgencyIndr", urgencyIndr);
            orderDetailsMap.put("specimenNo", orderLineHistory.getAccessionNum());
            orderDetailsMap.put("orderingFacilityId",
                orderHistoryData.getOrderingFacilityId() != null ? orderHistoryData.getOrderingFacilityId() : orderHistoryData.getPerformingFacilityId()
            );
            String specimenCollectDateTime = Optional.ofNullable(orderLine.getSpecimenCollectDateTime()).map(Object::toString).orElse(null);
            orderDetailsMap.put("collectionDateTime", convertToLocaleDate(specimenCollectDateTime, languageId));
            orderDetailsMap.put("performSiteCode", orderHistoryData.getPerformingDeptlocCode());
            orderDetailsMap.put("patientClass", orderHistoryData.getPatientClass());
            orderDetailsMap.put("startDateTime", orderLineHistory.getStartDateTime());
            orderDetailsMap.put("orderStatus", orderHistoryData.getOrderStatus());
            orderDetailsMap.put("sourceCode", orderHistoryData.getSourceCode());
            orderDetailsMap.put("sourceTypeShort", sourceType);
            orderDetailsMap.put("sourceType", populateFromSMListItemLang("RL_SPEC_REG", languageId, sourceType, "SOURCE_TYPE"));
            orderDetailsMap.put("orderExistsYn", orderExistsYn);
            log.info("Order details populated for Order ID: {}", orderId);
        }
        return orderDetailsMap;
    }

    /**
     * Retrieves the patient class and associated episode type for a given order.
     *
     * @param orderId              the ID of the order
     * @param orderTypeCode        the type code of the order
     * @param applicationVersion   the application version
     * @param facilityId           the ID of the facility
     * @return a map containing the patient class and blEpisodeType, or an empty map if no data is found
     * @throws IOException          if there is an error during API communication
     * @throws InterruptedException if the API call is interrupted
     */
    public Map<String, Object> getPatientClass(String orderId, String orderTypeCode, String applicationVersion, String facilityId)
            throws IOException, InterruptedException {


        Map<String, Object> response = new HashMap<>();
        String[] orderStatusTypeArray = new String[4];

        HttpResponse<String> paramForFacilityResponse = apiService.makeApiCallForGet(
                apiEndpoints.getFacility() + "api/facility/" + facilityId);

        Map<String, Object> paramForFacilityMap = objectMapper.readValue(paramForFacilityResponse.body(), Map.class);
        String regossibleBeforeDispYn = paramForFacilityMap.get("regossibleBeforeDispYn") == null
                ? "N"
                : paramForFacilityMap.get("regossibleBeforeDispYn").toString();
        String regPossibleBeforeCollYn = paramForFacilityMap.get("regPossibleBeforeCollYn") == null
                ? "N"
                : paramForFacilityMap.get("regPossibleBeforeCollYn").toString();

        getOrderStatusType(applicationVersion, "REG", orderStatusTypeArray);

        OrderHistoryEntity orderHistoryData = orderHistoryService.findOrderHistory(
                orderId,
                orderTypeCode,
                applicationVersion,
                orderStatusTypeArray[0],
                orderStatusTypeArray[1],
                orderStatusTypeArray[2],
                orderStatusTypeArray[3],
                regPossibleBeforeCollYn,
                regossibleBeforeDispYn
        );

        if (orderHistoryData != null) {
            String patientClass = orderHistoryData.getPatientClass();
            response.put("patientClass", patientClass);
            log.debug("Patient class retrieved: {}", patientClass);

            String blEpisodeType = mpEpisodeTypeVwRepository.getBlEpisodeType(patientClass);
            response.put("blEpisodeType", blEpisodeType);
            log.debug("BL episode type retrieved: {}", blEpisodeType);
        } else {
            log.debug("No order history data found for orderId: {}", orderId);
        }

        return response;
    }
    /**
     * Checks if the given order has been cancelled by checking its order status.
     *
     * @param orderId       The unique identifier for the order.
     * @param orderExistsYn A flag that indicates whether the order exists. This flag is updated to
     *                      "C" if the order is cancelled.
     * @param l             An array of four strings used for order status type.
     */

     String checkOrderCancelled(String orderId, String orderExistsYn, String[] l) {
        log.info("Checking if order is cancelled for Order ID: {}", orderId);

        getOrderStatusType("4.1", "CAN", l);
        orderExistsYn = "N";
        String lOrderStatus = orderHistoryRepository.getLOrderStatus(orderId, l[0], l[1], l[2], l[3]);
        if (lOrderStatus != null) {
            log.info("Order ID: {} is cancelled. Status: {}", orderId, lOrderStatus);
            orderExistsYn = "C";
        } else {
            log.debug("Order ID: {} is not cancelled.", orderId);
        }
        return orderExistsYn;
    }

    /**
     * Checks if the given order is registered by querying its order status.
     *
     * @param orderId       The unique identifier for the order.
     * @param orderExistsYn A flag that indicates whether the order exists. This flag is updated to
     *                      "R" if the order is registered.
     * @param l             An array of four strings used for order status type.
     */

    String checkOrderRegistered(String orderId, String orderExistsYn, String[] l) {
        log.info("Checking if order is registered for Order ID: {}", orderId);
        orderExistsYn = "N";
        try {
            String lOrderStatus = orderHistoryRepository.getLOrderStatus(orderId, l[0], l[1], l[2], l[3]);
            orderExistsYn = "R";
        } catch (DataAccessException e) {
            log.error("Exception occured while fetching lOrderStatus: {}", e.getMessage());
            orderExistsYn = "N";
        }
        return orderExistsYn;
    }

    /**
     * Sets the order status types based on the application version and mode.
     * <p>
     * Updates the provided array `l` with appropriate status codes for regular or cancellation orders.
     * </p>
     * <p>
     * Referred procedure: GET_ORDER_STATUS_TYPES.
     *
     * @param applicationVersion the version of the application (e.g., "4.1")
     * @param mode               the mode indicating the order type ("REG" for regular, "CAN" for cancellation)
     * @param l                  the array to store the status type codes
     */

    public void getOrderStatusType(String applicationVersion, String mode, String[] l) {
        log.debug("Entering into getOrderStatusType - Application Version: {}, Mode: {}", applicationVersion, mode);

        if ("REG".equals(mode)) {
            if ("4.1".equals(applicationVersion)) {
                l[0] = "10";
                l[1] = "15";
                l[2] = "20";
                l[3] = "23";
                log.debug("Set registration-related status types for version 4.1: [{}]", String.join(", ", l));
            } else {
                l[0] = "10";
                l[1] = "15";
                l[2] = "10";
                l[3] = "15";
                log.debug("Set registration-related status types for other versions: [{}]", String.join(", ", l));
            }
        } else if ("CAN".equals(mode)) {
            if ("4.1".equals(applicationVersion)) {
                l[0] = "93";
                l[1] = "96";
                l[2] = "99";
                l[3] = "99";
                log.debug("Set cancellation-related status types for version 4.1: [{}]", String.join(", ", l));
            } else {
                l[0] = "96";
                l[1] = "96";
                l[2] = "99";
                l[3] = "99";
                log.debug("Set cancellation-related status types for other versions: [{}]", String.join(", ", l));
            }
        } else {
            log.warn("Unknown mode '{}'. Status types not set.", mode);
        }
        log.debug("Exiting getOrderStatusType with updated status types: [{}]", String.join(", ", l));
    }

    /**
     * Retrieves the order comments for a given order based on the order ID and order type code.
     * If catalog data exists for the given order, it fetches the comments from the catalog repository.
     * Otherwise, it fetches the comments directly from the order comments repository.
     * referred procedure - RL_BUILD_OR_QUESTN_TEXT_REGN
     *
     * @param orderId       the unique identifier of the order
     * @param orderTypeCode the type code of the order
     * @return a map containing the order comments with the key "orderComments"
     */
    @Override
    public Map<String, Object> getOrderComments(String orderId, String orderTypeCode, String sectionCode) {
        log.info("Fetching order comments for orderId: {}, orderTypeCode: {}, sectionCode: {}", orderId, orderTypeCode, sectionCode);

        Map<String, Object> orderCommentMap = new HashMap<>();
        String orderComments = null;
        String clinicalCommentPrefix = "Clinical Comments :";

        Long catalogExist = orderLineFieldValuesRepository.getTotalCount(orderId);
        log.debug("Catalog existence check returned: {}", catalogExist);

        if (catalogExist == 0L) {
            List<Object> catalogCode = orderLineHisVwRepository.findOrderLines(orderId, orderTypeCode);

            if (catalogCode != null && !catalogCode.isEmpty()) {
				String catalogCode1 = catalogCode.get(0) != null ? catalogCode.get(0).toString() : "";
				String itemNarration = catalogCode.get(1) !=null ? catalogCode.get(1).toString() : "";
                log.debug("CatalogCode1: {}, ItemNarration: {}", catalogCode1, itemNarration);
                String testCode = orderCatalogRepository.findTestCodeByOrderCatalogCodeAndCategory(catalogCode1);
                if (testCode != null)   {
                    String longDescription = testCodeRepository.findLongDescriptionByTestCodeAndSection(testCode, sectionCode);
                    String descContent = (longDescription != null ? longDescription.trim() : "");
                    String narrationContent = (itemNarration != null ? itemNarration.trim() : "");
                    String combinedComment = descContent + narrationContent;
                    if (!combinedComment.isEmpty()) {
                        orderComments = clinicalCommentPrefix + combinedComment;
                    }
                } else {
                    log.warn("No test code found for catalogCode: {}", catalogCode1);
                }

            }
        } else {
            String fetchedOrderComments = orderCommentRepository.getOrderComments(orderId);
            if (fetchedOrderComments != null && !fetchedOrderComments.trim().isEmpty()) {
                orderComments = clinicalCommentPrefix + fetchedOrderComments.trim();
            }
        }
        orderCommentMap.put("orderComments", orderComments);
        return orderCommentMap;
    }


    /**
     * Retrieves the actual patient ID from the database. If the actual patient ID is not found,
     * the method returns the input patient ID. In case of any exceptions during execution,
     * it also defaults to returning the input patient ID.
     * <p>
     * Referred procedure for this method: GET_ACTUAL_PATIENT_ID
     *
     * @param patientId The input patient ID to be used for querying the database.
     * @return A map containing the key "ReferralId" and the actual or fallback patient ID as the value.
     */


    @Override
    public Map<String, Object> getActualPatientId(String patientId) {
        log.info("Fetching actual patient ID for patientId: {}", patientId);
        Map<String, Object> actualPatientIdMap = new HashMap<>();
        String actualPatientId = patientMasterRepository.findActualPatientIdByPatientId(patientId);
        if (actualPatientId == null || actualPatientId.isEmpty()) {
            log.warn("No actual patient ID found for patientId: {}", patientId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "Actual patient ID not found for patientId: " + patientId);
        }
        actualPatientIdMap.put("ReferralId", actualPatientId);
        log.info("Successfully fetched actual patient ID {} for patientId: {}", actualPatientId, patientId);
        return actualPatientIdMap;
    }

    /**
     * Referred Trigger for this method: CATEGORY_CODE - WHEN_VALIDATE_ITEM
     * Referred LOV - CATEGORY_CODE_LOV
     * Retrieves a list of filtered categories based on the provided facility ID, section code, and language ID.
     * <p>
     * This method fetches category codes from the repository and determines the category year based on the reset number interval.
     * If the category code is null, it throws a {@link ErrorCodeException}.
     * </p>
     *
     * @param facilityId  the ID of the facility
     * @param sectionCode the code for the section
     * @param languageId  the ID for the language
     * @return a list of filtered categories with the category year appended
     * @throws ErrorCodeException if the category code is null and category year is not available
     */


    @Override
    public List<Map<String, String>> getFilteredCategories(String facilityId, String sectionCode, String languageId) {
        log.info("Entering into getFilteredCategories from Order Service - Facility ID: {}, Section Code: {}, Language ID: {}", facilityId, sectionCode, languageId);

        List<Object[]> results = categoryCodeLangVwRepository.findFilteredCategories(facilityId, sectionCode, languageId);
        if (results == null) {
            log.error("No data found for Facility ID: {}, Section Code: {}, Language ID: {}", facilityId, sectionCode, languageId);
            String errorMessage = ErrorCodes.ERROR_RL6008 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6008, languageId);
            log.error(ErrorCodes.ERROR_RL6008 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        // Convert List<Object[]> to List<Map<String, String>>
        List<Map<String, String>> mappedResults = results.stream()
            .map(row -> {
                Map<String, String> map = new HashMap<>();
                map.put("categoryCode", row[0].toString());
                map.put("categoryDesc", row[1].toString());
                return map;
            })
            .toList();

        log.info("Exiting from getFilteredCategories from Order Service");
        return mappedResults;
    }


    /**
     * Referred LOV - HEADERBLK_REQUEST_COM_LOV4
     * <p>
     * Retrieves clinical comments based on the provided section code and language ID.
     * <p>
     * This method fetches the clinical comments from the repository and returns them as a map with code as the key and description as the value.
     * </p>
     *
     * @param sectionCode the code for the section
     * @param languageId  the ID for the language
     * @return a map containing clinical comment codes as keys and their descriptions as values
     */


    @Override
    public Map<String, String> getClinicalComments(String sectionCode, String languageId) {
        log.info("Entering into getClinicalComments from Order Service - Section Code: {}, Language ID: {}", sectionCode, languageId);

        List<Object[]> resultList = requestCommentCodeLanguageVwRepository.getCommentsBySectionAndLanguage(sectionCode, languageId);
        if (resultList.isEmpty()) {
            log.warn("No clinical comments found for Section Code: {} and Language ID: {}", sectionCode, languageId);
            throw new NoContentException("No clinical comments found for given Section Code and Language Id");
        } else {
            log.info("Fetched {} clinical comments code and description records from repository for Section Code: {}, Language ID: {}", resultList.size(), sectionCode, languageId);
        }

        Map<String, String> resultMap = new LinkedHashMap<>();
        for (Object[] row : resultList) {
            String key = (String) row[0];
            String value = (String) row[1];
            resultMap.put(key, value);
        }
        log.info("Exiting from getClinicalComments from Order Service with {} entries.", resultMap.size());
        return resultMap;

    }

    /**
     * Retrieves clinical history for a specific order based on specimen, facility, patient, and language details.
     *
     * @param specimenId the ID of the specimen.
     * @param patientId  the ID of the patient.
     * @param languageId the ID of the language.
     * @return a map containing the clinical text code as the key and its long description as the value.
     */
    @Override
    public List<Map<String, Object>> getOrderClinicalHistory(Long specimenId, String patientId, String languageId, String sectionCode) {
        log.info("Fetching clinical history for specimenId: {}, patientId: {}, languageId: {}, sectionCode: {}", specimenId, patientId, languageId, sectionCode);
        List<Map<String, Object>> clinicalHistoryListMap = new ArrayList<>();
        List<ClinicalTextDto> commentsForPatient = clinicalRecordRepository.getCommentsForPatient(specimenId, patientId);
        for (ClinicalTextDto clinicalText : commentsForPatient) {
            Map<String, Object> clinicalHistoryMap = new HashMap<>();
            String clinicalTextCode =  clinicalText.getClinicalTextCode()!=null?clinicalText.getClinicalTextCode():null;
            Map<String, Object> clinicalDescriptionMap = getClinicalDescription(sectionCode, languageId,clinicalTextCode);
            String clinicalDescription = clinicalDescriptionMap.get("longDesc")!=null?clinicalDescriptionMap.get("longDesc").toString():null;
            clinicalHistoryMap.put("clinicalTextCode", clinicalText.getClinicalTextCode());
            clinicalHistoryMap.put("clinicalDescription", clinicalDescription);
            clinicalHistoryMap.put("clinicalText", clinicalText.getClinicalText());
            clinicalHistoryListMap.add(clinicalHistoryMap);
        }
        log.info("Successfully fetched clinical history for specimenId: {}, patientId: {}", specimenId, patientId);
        return clinicalHistoryListMap;
    }

    /**
     *
     * GET_CLINICAL_DESC
     * Fetches the clinical description details from the database
     * based on section code, language ID, and clinical text code.
     *
     * @param sectionCode       the section code
     * @param languageId        the language ID
     * @param clinicalTextCode  the clinical text code
     * @return a map containing 'long_desc', 'clinical_text', and 'status'
     * @throws DataAccessException if any database access error occurs
     */
    private Map<String, Object> getClinicalDescription(String sectionCode, String languageId, String clinicalTextCode) throws DataAccessException {
        return clinicalSectionRepository.findClinicalText(sectionCode, clinicalTextCode, languageId);
    }

    /**
     * Retrieves section details and updates the department information based on the specimen number.
     * <p>
     * Referred procedure : CHECK_AND_CHANGE_DEPT
     *
     * @param specimenNo the number of the specimen.
     * @return a map containing section description, prefix, order type code, and section code.
     */
    public Map<String, Object> checkAndChangeDepartment(Long specimenNo) {

        log.info("Fetching section code for specimenNo: {}", specimenNo);
        String sectionCode = null;

        String specimenPrefix = Long.toString(specimenNo).substring(0, 2);
        log.debug("Extracted specimen prefix: {}", specimenPrefix);

        sectionCode = Optional.ofNullable(
            sectionCodeRepository.getSectionCode(specimenPrefix)
        ).orElseGet(() -> sectionDetailRepository.getSectionCode(specimenPrefix));

        if (sectionCode == null) {
            log.warn("Section code not found for specimen prefix: {}", specimenPrefix);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "Section code not found for specimen prefix: " + specimenPrefix);
        }

        Map<String, Object> sectionDescriptionMap = new HashMap<>(getSectionDescription(sectionCode));
        sectionDescriptionMap.put("sectionCode", sectionCode);
        log.info("Section code successfully fetched and mapped for specimenNo: {}", specimenNo);
        return sectionDescriptionMap;
    }

    /**
     * Retrieves a detailed description of a section based on the section code.
     * <p>
     * Referred Procedure : GET_USER_SECTION_DESC
     *
     * @param sectionCode the code of the section.
     * @return a map containing section description, specimen prefix, and order type code.
     */
     Map<String, Object> getSectionDescription(String sectionCode) {
        log.info("Fetching section description for sectionCode: {}", sectionCode);
        SectionDetail bySectionCode = sectionDetailRepository.findBySectionCode(sectionCode);
        if (bySectionCode == null) {
            log.warn("No section details found for sectionCode: {}", sectionCode);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No section details found for section code: " + sectionCode);
        }
        Map<String, Object> sectionDescriptionMap = Map.of(
            "sectionDescription", bySectionCode.getShortName(), // Both sectionDescription and shortName are the same
            "specimenPrefix", bySectionCode.getSpecimenPrefix(),
            "orderTypeCode", bySectionCode.getOrderTypeCode()
        );

        log.info("Successfully fetched section description for sectionCode: {}", sectionCode);
        return sectionDescriptionMap;
    }

    /**
     * Retrieves clinical text codes and their descriptions based on the section code and language ID.
     * Referred Procedure: GET_CLINICAL_DESC
     *
     * @param sectionCode the code of the clinical section.
     * @param languageId  the ID of the language.
     * @return a map containing clinical text codes as keys and their corresponding descriptions as values.
     */
    @Override
    public Map<String, List<String>> getClinicalTextCodeAndDescription(String sectionCode, String languageId) {
        log.info("Entering into getClinicalTextCodeAndDescription from Order Service - Section Code: {}, Language ID: {}", sectionCode, languageId);

        List<Object[]> clinicalData = clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId);
        if (clinicalData == null || clinicalData.isEmpty()) {
            log.warn("No clinical text codes and descriptions found for Section Code: {}, Language ID: {}", sectionCode, languageId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No clinical text codes and descriptions found for the given section code and language ID.");
        }

        Map<String, List<String>> clinicalTextCodeMap = new LinkedHashMap<>();
        for (Object[] formattedData : clinicalData) {
            String key = (String) formattedData[0];
            String value1 = (String) formattedData[1];
            String value2 = (String) formattedData[2];

            clinicalTextCodeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(value1);
            clinicalTextCodeMap.get(key).add(value2);
        }
        log.info("Returning clinical text codes and descriptions map with size: {}", clinicalTextCodeMap.size());
        return clinicalTextCodeMap;
    }

    /**
     * Retrieves a list of user IDs assigned to a specific facility, section, and application version.
     * <p>
     * Referred Procedure (LOV) - ASSIGN_TO_LOV
     *
     * @param facilityId         the ID of the facility
     * @param sectionCode        the code of the section
     * @param applicationVersion the version of the application
     * @return a list of user IDs matching the specified criteria
     */
    @Override
    public List<String> getAssignToUsers(String facilityId, String sectionCode, String applicationVersion) {
        log.info("Fetching assigned users - Facility ID: {}, Section Code: {}, Application Version: {}",
            facilityId, sectionCode, applicationVersion);
        List<String> usersList = userDepartmentRepository.getUserIds(facilityId, sectionCode, applicationVersion);
        if (usersList == null || usersList.isEmpty()) {
            log.warn("No users found for Facility ID: {}, Section Code: {}, Application Version: {}",
                facilityId, sectionCode, applicationVersion);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No assigned users found for the given facility, section, and application version.");
        }

        log.info("Number of assigned users fetched: {}", usersList.size());
        return usersList;
    }

    /**
     * Updates the next specimen number for a given facility and section.
     * Procedure : UPDATE_NEXT_SPECIMEN_NO (Oracle Procedure)
     * This method calculates the next specimen number by incrementing the provided specimen number.
     * It validates the prefix and year suffix against the current year and updates the relevant
     * section control based on the specified flag.
     *
     * @param specimenNo  the current specimen number to be incremented.
     * @param facilityId  the ID of the facility for which the specimen number is updated.
     * @param sectionCode the section code associated with the specimen number.
     * @param flag        a boolean indicating which repository to use for updating:
     *                    - {@code true}: updates via {@code rlSectionCtlRepository}.
     *                    - {@code false}: updates via {@code sectionCodeRepository}.
     * @throws RuntimeException if the specimen prefix does not match the expected prefix.
     */
    @Override
    public void updateNextSpecimenNo(String specimenNo, String facilityId, String sectionCode, boolean flag) {
        log.info("Updating next specimen number - SpecimenNo: {}, Facility ID: {}, Section Code: {}, Flag: {}",
            specimenNo, facilityId, sectionCode, flag);
        String lSpecimenNo = String.valueOf(Integer.parseInt(specimenNo) + 1);
        CustomSectionDetailDTO specimenPrefixAndNumber = sectionDetailRepository.getSpecimenPrefixAndNumber(null, null);
        String lSpecimenPrefix = specimenPrefixAndNumber.getLSpecimenPrefix();
        String cSpecimenPrefix = specimenPrefixAndNumber.getCSpecimenPrefix();
        String currentYearSuffix = String.valueOf(LocalDate.now().getYear()).substring(2);
        String specimenYearSuffix = lSpecimenNo.substring(lSpecimenPrefix.length(), lSpecimenPrefix.length() + 2);
        if (!currentYearSuffix.equals(specimenYearSuffix)) {
            lSpecimenNo = cSpecimenPrefix;
        }
        if (!lSpecimenNo.startsWith(lSpecimenPrefix)) {
            throw new RuntimeException("Specimen prefix mismatch: RL7033");
        }
        if (flag) {
            rlSectionCtlRepository.updateSectionControl(lSpecimenNo, facilityId, sectionCode);
            log.info("Section control updated via rlSectionCtlRepository");
        } else {
            rlSectionCtlRepository.updateSectionControl(lSpecimenNo, facilityId, sectionCode);
        }
        String vCollLabelGenRule = "G";
        log.info("Specimen number successfully updated with collection label generation rule: {}", vCollLabelGenRule);
    }

    /**
     * Retrieves cancellation codes for suspension and checks if at least two codes are available.
     * <p>
     * If at least two cancellation codes are found, the method returns a map containing the first code
     * and its description. Otherwise, it returns a map with null values.
     *
     * @return a {@link Map} containing:
     * - "cancelCode": the first cancellation code or null if no codes are available.
     * - "longDesc": the long description of the second cancellation code or null if less than two codes are available.
     */
    @Override
    public Map<String, Object> checkCancelCodeForSuspend() {
        log.info("Checking cancellation codes for suspend operation.");
        List<Object[]> cancellationCodes = cancellationCodeRepository.findCancellationCodes();
        if (!cancellationCodes.isEmpty() && cancellationCodes.size() >= 2) {
            log.info("Found cancellation codes. Returning cancelCode and longDesc.");
            Map<String, Object> result = new HashMap<>();
            result.put("cancelCode", cancellationCodes.get(0));
            result.put("longDesc", cancellationCodes.get(1));
            result.put("vStat", YesOrNoValue.YES.getValue());
            return result;

        } else {
            log.warn("Cancellation codes not found or insufficient data. Returning null values.");
            Map<String, Object> result = new HashMap<>();
            result.put("cancelCode", null);
            result.put("longDesc", null);
            result.put("vStat", YesOrNoValue.NO.getValue());
            return result;

        }
    }

    public void updateOrderStatusCan(String specimenNo, String orderId, String orderTypeCode, String cancelledReason, String vErrCode) {
        String vOrdStatusType;
        String vOrdLineStatusType;
        String vOrdLineStatusCode = null;
        String vOrdStatusCode = null;
        String vValidYn = null;
        int vCount;
        String mStatus;
        String vContOrderInd;
        String vParentOrderId;
        String vStat = null;
        int vItemCount = orOrderLineRepository.countItem(orderId, orderTypeCode);
        int vResultedCount = orOrderLineRepository.countResult(orderId, orderTypeCode);
        int vProcessedCount = orOrderLineRepository.countProcessed(orderId, orderTypeCode);
        int lCount = rlRequestDetailsRepository.countValidRequestsForLCount(specimenNo);
        int kCount = rlRequestDetailsRepository.countValidRequestsForKCount(specimenNo);
        if (vResultedCount == vItemCount && lCount == 0) {
            if (vItemCount == 0) {
                vOrdStatusType = "96";
                vOrdLineStatusType = "96";
            } else {
                vOrdStatusType = "60";
                vOrdLineStatusType = "85";
            }
        } else if (vProcessedCount > 0) {
            vOrdStatusType = "52";
            vOrdLineStatusType = "52";
        } else if (vResultedCount > 0 || kCount > 0) {
            vOrdStatusType = "55";
            vOrdLineStatusType = "80";
        } else {
            vOrdStatusType = "25";
            vOrdLineStatusType = "25";
        }
        checkOrderStatusCode(vOrdStatusType, vOrdStatusCode, vValidYn);
        checkOrderStatusCode(vOrdLineStatusType, vOrdLineStatusCode, vValidYn);
        if (vValidYn == "Y") {

        }
    }

     String checkOrderStatusCode(String vStatusType, String vStatusCode, String vValidYn) {
        log.info("Checking order status code for vStatusType: {}", vStatusType);
        List<Object[]> objects = orOrderLineRepository.checkOrderStatusCode(vStatusType);
        log.debug("Fetched {} objects from checkOrderStatusCode for vStatusType: {}", objects.size(), vStatusType);
        if (!objects.isEmpty()) {
            Object[] values = objects.get(0);
            vStatusCode = values[0].toString();
            vValidYn = values[1].toString();
            log.info("Order status code and valid flag set: vStatusCode={}, vValidYn={}", vStatusCode, vValidYn);
        } else {
            vValidYn = "N";
            log.warn("No valid order status code found for vStatusType: {}", vStatusType);
        }
        if (vStatusCode == null) {
            vValidYn = "N";
            log.warn("vStatusCode is null, setting vValidYn to 'N'");
        }
        log.info("Final vValidYn value: {}", vValidYn);
        return vValidYn;
    }

    /**
     * Populates a list of order tests based on the provided order details.
     *
     * <p>This method retrieves order status types, order lines, and for each order line, it fetches the associated test
     * catalog details, interval test status, and additional fields such as long description and added date. The method
     * then compiles this data into a list of maps for further processing or return.</p>
     *
     * <p>Referred procedure: POPULATE_ORDER_TESTS</p>
     *
     * @param orderId       the ID of the order to populate tests for.
     * @param orderTypeCode the type code of the order.
     * @param sectionCode   the section code related to the order.
     * @param languageId    the language ID used for fetching localized details.
     * @return a list of maps, where each map contains the details for an order line, including test code,
     * catalog details, interval test status, long description, and added date.
     */

    public List<Map<String, Object>> populateOrderTests(String orderId, String orderTypeCode, String sectionCode, String languageId, String facilityId, String applicationVersion) throws IOException, InterruptedException {
        log.info("Starting populateOrderTests for orderId: {}, orderTypeCode: {}, sectionCode: {}, languageId: {}", orderId, orderTypeCode, sectionCode, languageId);
        List<Map<String, Object>> responseList = new ArrayList<>();

        // Get Order Status Types
        List<String> orderStatusTypes = getOrderStatusTypes("REG");
        log.debug("Fetched order status types: {}", orderStatusTypes);

        // Fetch Order Lines
        List<Object[]> orderLines = orderLineHistoryRepository.findOrderLineHistory(orderId, orderTypeCode, orderStatusTypes);
        log.debug("Fetched {} order lines for orderId: {} and orderTypeCode: {}", orderLines.size(), orderId, orderTypeCode);
        String mStat = null;
        String pBtProductOrderedYn = YesOrNoValue.NO.getValue();
        String vModId;
        String vStat;
        int i =0;
        String lastTestCodeRecord = null;
        for (Object[] orderLine : orderLines) {
            Map<String, Object> responseMap = new HashMap<>();
            vStat = checkForIntervalTests(String.valueOf(orderLine[1]));
            String testCatalogDetails = getTestFromCatalog(String.valueOf(orderLine[1]));
            lastTestCodeRecord = testCatalogDetails;
            log.debug("testCatalogDetails: {}", testCatalogDetails);
            String orderLineNumber = orderLine[0] != null ? (orderLine[0]).toString() : null;

            OrderCatalogDTO orderCatalogDTO = getCatalogDetails(String.valueOf(orderLine[1]));
            vModId = orderCatalogDTO.getContrModId();
            if(Variables.VAR_BT.equals(vModId)){
                pBtProductOrderedYn = YesOrNoValue.YES.getValue();
            }
            else{
                i++;
                responseMap.put("orderLineNumber", orderLine[0]);
                responseMap.put("testCode", String.valueOf(orderLine[1]));
                responseMap.put("testCatalogDetails", testCatalogDetails);
                responseMap.put("billedYn", orderLine[2]);

                Map<String, Object> testCodeDescription = getTestCodeDescription(testCatalogDetails, sectionCode, languageId, null,  facilityId, applicationVersion);
                mStat = testCodeDescription.get("vStat") != null ? testCodeDescription.get("vStat").toString() : null;
                if(YesOrNoValue.NO.getValue().equals(mStat)){
                    if(orderId != null){
                        Map<String, Object> cancelCodeForSuspend = checkCancelCodeForSuspend();
                        vStat = cancelCodeForSuspend.get("vStat") != null ? cancelCodeForSuspend.get("vStat").toString() : null;
                        if(YesOrNoValue.NO.getValue().equals(vStat)){
                            String errorMessage = ErrorCodes.ERROR_RL7034  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, languageId);
                            throw new BusinessException(ErrorCodes.ERROR_RL7034, errorMessage);
                        }
                    } else {
                        String errorMessage = ErrorCodes.ERROR_RL1019  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1019, languageId);
                        throw new BusinessException(ErrorCodes.ERROR_RL1019, errorMessage);
                    }
                }

                if(Variables.VAR_S.equals(mStat) || orderId == null) {
                    String errorMessage = ErrorCodes.ERROR_RL1020  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, languageId);
                    throw new BusinessException(ErrorCodes.ERROR_RL1020, errorMessage);
                }

                // Fetch LONG_DESC and ADDED_DATE from the repository
                Map<String, Object> additionalFields = fetchLongDescAndAddedDate(testCatalogDetails, sectionCode, languageId, orderId, orderLineNumber);

                // Add fetched fields to the response map
                responseMap.put("longDesc", additionalFields.get("longDesc"));
                responseMap.put("addedDate", additionalFields.get("addedDate"));
                responseMap.put("ispromptText", (testCodeDescription != null) ? testCodeDescription.getOrDefault("vPromptTextYn", false) : false);
                // Fetch orderDateTime from the fetched additionalFields
                responseMap.put("orderDateTime", additionalFields.get("orderDateTime"));

                // Check for Interval Test Logic
                String intervalTestStatus = checkForIntervalTests(String.valueOf(orderLine[1]));
                responseMap.put("intervalTestStatus", intervalTestStatus);
                validateTestCodeForRegistration(testCatalogDetails, null, sectionCode, languageId, responseMap, "Details");

                // Handle Catalog Details
                OrderCatalogDTO catalogDetails = getCatalogDetails(String.valueOf(orderLine[1]));
                responseMap.put("catalogDetails", catalogDetails);
				if (testCatalogDetails != null)
                    responseMap.put("processDate", getProcessDateYn(testCatalogDetails));
                responseList.add(responseMap);
            }
        }
        if(YesOrNoValue.YES.getValue().equals(pBtProductOrderedYn)) {
            insertCrossMatchTest(lastTestCodeRecord, orderId, sectionCode, languageId, facilityId, applicationVersion);
        }
        log.info("populateOrderTests completed successfully for orderId: {}", orderId);

        return responseList;
    }

    /**
     * Populates a list of order tests based on the provided specimen number and section code for acknowledgment scenarios.
     *
     * <p>This method retrieves the test codes associated with the provided specimen number, and for each test code,
     * it fetches the associated long description from the catalog. The result is returned as a list of maps.</p>
     *
     * @param specimenNo  The specimen number for which the tests are populated.
     * @param sectionCode The section code related to the order.
     * @param languageId  The language ID used for fetching localized details.
     * @return A list of maps, where each map contains the details for a test, including:
     * - `testCode`: the test code
     * - `processDate`: the process date for the test
     * - `longDesc`: long description from the catalog
     */
    @Override
    public List<Map<String, Object>> populateOrderTestsAck(Long specimenNo, String sectionCode, String languageId, String orderId) {
        validateInputParams(new Object[][] { { "Specimen number", specimenNo }, { "Section Code", sectionCode }, { "LanguageId", languageId }, { "Order Id", orderId } });
        log.info("Starting populateOrderTests for specimenNo: {}", specimenNo);
        List<Map<String, Object>> responseList = new ArrayList<>();

        List<Object[]> orderLines = rlRequestDetailsRepository.findTestCodesBySpecimenNo(specimenNo);
        log.debug("orderLines: {}", orderLines.size());
        if(orderLines.size() > 0) {
        for (Object[] orderLine : orderLines) {
            Map<String, Object> responseMap = new HashMap<>();
            String testCode = orderLine[0] != null ? String.valueOf(orderLine[0]) : null;
            responseMap.put("testCatalogDetails", testCode);

            // Check if processDate is null
            String processDate = orderLine[1] != null ? String.valueOf(orderLine[1]) : "";
            processDate = convertToIsoDateTime(processDate);

            String numericPrefix = orderLine[3] != null ? String.valueOf(orderLine[3]) : "";
            responseMap.put("numericPrefix", numericPrefix);

            String numericResult = (orderLine.length > 4 && orderLine[4] != null)
                    ? String.valueOf(orderLine[4])
                    : "";
            responseMap.put("numericResult", numericResult);

            String processDateYn = testCodeRepository.findProcessDateYnByTestCode(testCode);
            if("Y".equals(processDateYn)) {
                responseMap.put("processDate", processDate);
            } else {
                responseMap.put("processDate", null);
            }

            // Fetch LONG_DESC and ADDED_DATE from the repository
            final String DEFAULT_ORDER_LINE_NUMBER = "1";
            String orderLineNumber = (orderLine[2] != null && !orderLine[2].toString().isEmpty())
                ? orderLine[2].toString()
                : DEFAULT_ORDER_LINE_NUMBER;
            Map<String, Object> additionalFields = fetchLongDescAndAddedDate(testCode, sectionCode, languageId, orderId, orderLineNumber);
            responseMap.put("orderLineNumber", orderLineNumber);
            // Add fetched fields to the response map
            responseMap.put("longDesc", additionalFields.get("longDesc"));
            responseMap.put("orderDateTime", additionalFields.get("orderDateTime"));
            responseList.add(responseMap);
        }
        }
        return responseList;
    }
    

    /**
     * Retrieves the list of order status types based on the specified mode.
     *
     * <p>This method simulates retrieving order status types for a given mode. For the mode "REG",
     * it returns a predefined list of status types. For other modes, it returns an empty list.</p>
     *
     * <p>Referred procedure: GET_ORDER_STATUS_TYPES</p>
     *
     * @param mode the mode for which order status types are to be fetched. For example, "REG" for registration.
     * @return a list of order status types corresponding to the specified mode;
     * returns an empty list if no status types are found for the given mode.
     */

    private List<String> getOrderStatusTypes(String mode) {
        log.info("Fetching order status types for mode: {}", mode);
        // Simulate getting Order Status Types based on mode
        if (mode.equals("REG")) {
            List<String> statusTypes = new ArrayList<>();
            statusTypes.add("10");
            statusTypes.add("15");
            statusTypes.add("20");
            statusTypes.add("23");
            log.info("Completed fetching order status types for mode: {}", mode);
            return statusTypes;
        } else {
            log.warn("No order status types found for mode: {}", mode);
        }
        return new ArrayList<>();
    }

    /**
     * Checks for interval tests by making an API call to an external service using the provided test code.
     *
     * <p>This method constructs the API URL using the given test code and calls an external service to check
     * for interval tests. If the API call is successful (status code 200), it returns the response body.
     * In case of failure or exception, it logs the status code or error and returns a default value ("N").</p>
     *
     * <p>Referred procedure: CHECK_FOR_INTERVAL_TESTS</p>
     *
     * @param testCode the code of the test to check for interval tests.
     * @return the response body from the API call if successful, or a default value ("N") if the call fails or an exception occurs.
     */

    private String checkForIntervalTests(String testCode) throws IOException, InterruptedException {
        String url = apiEndpoints.getTestbase() + "api/test-codes" + "/check-interval/" + testCode;
        log.info("Making API call to check interval tests with URL: {}", url);

        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        log.debug("Received API response with status code: {}", response.statusCode());

        if (response.statusCode() == 200) {
            log.info("API call successful for testCode: {}", testCode);
            return response.body();
        } else {
            log.warn("API call failed with status code: {} for testCode: {}", response.statusCode(), testCode);
            return "N";
        }
    }

    /**
     * Retrieves the catalog details for the provided catalog code.
     *
     * <p>This method attempts to fetch the order catalog information from the repository using the provided catalog code.
     * If the catalog is found, it returns the catalog details encapsulated in an `OrderCatalogDTO`.
     * If the catalog is not found or an exception occurs, it returns a default `OrderCatalogDTO` with the catalog code
     * set and the order category and control modifier ID set to null.</p>
     *
     * <p>Referred procedure: GET_CATALOG_DTLS</p>
     *
     * @param catalogCode the code of the catalog for which details are to be fetched.
     * @return an `OrderCatalogDTO` containing the catalog details, or a default `OrderCatalogDTO` if the catalog is not found or an error occurs.
     */

    private OrderCatalogDTO getCatalogDetails(String catalogCode) {
        log.info("Fetching catalog details for catalogCode: {}", catalogCode);

        OrderCatalog orderCatalog = orderCatalogRepository.findByOrderCatalogCode(catalogCode);
        log.debug("Query executed for catalogCode: {} ", catalogCode);

        if (orderCatalog == null) {
            log.warn("No catalog details found for catalogCode: {}", catalogCode);
            return new OrderCatalogDTO() {{
                setOrderCatalogCode(catalogCode);
                setOrderCategory(null);
                setContrModId(null);
            }};
        }
        log.info("Successfully fetched catalog details for catalogCode: {}", catalogCode);

        return new OrderCatalogDTO() {{
            setOrderCatalogCode(orderCatalog.getOrderCatalogCode());
            setOrderCategory(orderCatalog.getOrderCategory());
            setContrModId(orderCatalog.getContrModId());
        }};

    }


    /**
     * Retrieves the test code associated with the given catalog code.
     *
     * <p>This method attempts to fetch the test code for a catalog using the catalog code, a fixed category "LB",
     * and a fixed modifier ID "RL". If no test code is found, it returns the first 10 characters of the catalog code.
     * In case of an exception, it also returns the first 10 characters of the catalog code.</p>
     *
     * <p>Referred procedure: GET_TEST_FROM_CATALOG</p>
     *
     * @param catalogCode the catalog code used to fetch the associated test code.
     * @return the test code if found; otherwise, the first 10 characters of the catalog code.
     */


    public String getTestFromCatalog(String catalogCode) {
        log.info("Fetching test code from catalog for catalogCode: {}", catalogCode);

        String testCode = null;
        if(catalogCode != null)
        testCode = orderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
            catalogCode, "LB", "RL");
        log.debug("Query executed for catalogCode: {}", catalogCode);

        if (testCode == null && catalogCode != null) {
            log.warn("No test code found for catalogCode: {}. Returning first 10 characters of the catalogCode.", catalogCode);
            return catalogCode.substring(0, Math.min(catalogCode.length(), 10));
        }
        log.info("Successfully fetched test code: {} for catalogCode: {}", testCode, catalogCode);
        return testCode;
    }


    /**
     * Fetches the long description and added date for a given test code, section code, and language ID.
     * Referred Procedure - GET_TEST_CODE_DESC
     *
     * @param testCode    the test code to search for
     * @param sectionCode the section code to filter by
     * @param languageId  the language ID to retrieve data for
     */

    private Map<String, Object> fetchLongDescAndAddedDate(String testCode, String sectionCode, String languageId, String orderId, String orderLineNumber) {
        log.info("Fetching longDesc and orderDateTime for testCode: {}, sectionCode: {}, languageId: {}, orderId: {}",
            testCode, sectionCode, languageId, orderId);

        Map<String, Object> result = new HashMap<>();

        // Fetch longDesc from RLTestCodeLangVW repository
        Optional<RLTestCodeLangVW> queryResult = rlTestCodeLangVWRepository.findLongDescAndAddedDate(testCode, sectionCode, languageId);
        if (queryResult.isPresent()) {
            RLTestCodeLangVW dto = queryResult.get();
            result.put("longDesc", dto.getLongDesc());
            log.debug("Fetched longDesc: {} for testCode: {}", dto.getLongDesc(), testCode);
        } else {
            log.warn("No data found for testCode: {}, sectionCode: {}, languageId: {}. Returning null for longDesc.",
                testCode, sectionCode, languageId);
            result.put("longDesc", null);
        }
        // Fetch orderDateTime from the OrderLineHisVw repository
        Optional<Date> orderDateTime = Optional
                .ofNullable(orderLineHisVwRepository.findOrderDateTimeByOrderId(orderId));
        if (orderDateTime.isPresent()) {
            result.put("orderDateTime", orderDateTime.get());
            log.debug("Fetched orderDateTime: {} for orderId: {}", orderDateTime.get(), orderId);
        } else {
            log.warn("No orderDateTime found for orderId: {}. Returning null.", orderId);
            result.put("orderDateTime", null);
        }

        log.info("Completed fetching longDesc and orderDateTime for testCode: {}", testCode);
        return result;
    }

    /**
     * Retrieves the current date in the specified locale and format.
     *
     * @param locale     the locale code (e.g., "en" for English, "th" for Thai).
     * @param dateFormat the desired date format (e.g., "dd/MM/yyyy HH:mm"). Defaults to "dd/MM/yyyy HH:mm" if not provided.
     * @return a string representing the current date formatted according to the specified locale and date format.
     * @throws IllegalArgumentException if the specified locale is not supported.
     */
    private String getCurrentDate(String locale, String dateFormat) {
        log.info("Entering into getCurrentDate() Method with parameters: locale={}, dateFormat={}", locale, dateFormat);
        dateFormat = ObjectUtils.isEmpty(dateFormat) ? "dd/MM/yyyy HH:mm" : dateFormat;
        log.debug("Using dateFormat: {}", dateFormat);
        TimeZone istTimeZone = TimeZone.getTimeZone("Asia/Kolkata");
        Calendar calendar = Calendar.getInstance(istTimeZone);
        Locale targetLocale = switch (locale.toLowerCase()) {
            case "en" -> Locale.ENGLISH;
            case "th" -> {
                calendar.add(Calendar.YEAR, 543);
                log.debug("Locale set to THAI with Buddhist calendar adjustment");
                yield new Locale("th", "TH", "TH");
            }
            default -> {
                log.error("Unsupported locale: {}", locale);
                throw new IllegalArgumentException("Unsupported locale: " + locale);
            }
        };
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat, targetLocale);
        formatter.setTimeZone(istTimeZone);
        String formattedDate = formatter.format(calendar.getTime());
        log.info("Exiting getCurrentDate() with formattedDate: {}", formattedDate);
        return formattedDate;
    }

    /**
     * Converts a given date string to a formatted date based on the specified locale.
     *
     * @param pDate   the input date string in the format "yyyy-MM-dd HH:mm:ss.S".
     * @param pLocale the locale code (e.g., "th" for Thai, default is UTC if not specified).
     * @return a string representing the formatted date according to the specified locale.
     * @throws IllegalArgumentException if an error occurs during date parsing or formatting.
     */
    String convertToLocaleDate(String pDate, String pLocale) {
        log.info("Entering into convertToLocaleDate() Method with parameters: pDate={}, pLocale={}", pDate, pLocale);
        String pDateFormat = "dd/MM/yyyy HH:mm";
        DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
        String formattedDate = null;

        if (pDate != null) {
            LocalDateTime localDateTime = LocalDateTime.parse(pDate, customFormatter);
            Date date = Timestamp.valueOf(localDateTime);
            SimpleDateFormat sdf;
            if ("th".equalsIgnoreCase(pLocale)) {
                log.debug("Locale is 'th'. Using Thai locale for date formatting.");
                sdf = new SimpleDateFormat(pDateFormat, new Locale("th", "TH"));
            } else {
                log.debug("Locale is not 'th'. Using default UTC timezone for date formatting.");
                sdf = new SimpleDateFormat(pDateFormat);
            }
            formattedDate = sdf.format(date);
        } else {
            log.warn("Parameter pDate is null. Returning null.");
        }

        log.info("Exiting convertToLocaleDate() with formattedDate={}", formattedDate);
        return formattedDate;
    }

    private static String convertToIsoDateTime(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            Date date = inputFormat.parse(dateStr);
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * Initializes a form with current date and time values for collection, received, and register date-times.
     *
     * @return a Map containing the form's date-time fields with the current date and time in the format "dd/MM/yyyy HH:mm".
     */
    @Override
    public Map<String, Object> formInit(String specimenNo, String facilityId, String languageId, String applicationVersion, Boolean ack, String callingForm,String workStationNo) throws IOException, InterruptedException {
        Map<String, Object> specimenUnitLogonValidationMap = new HashMap<>();
                log.info("Entering into formInit() Method");
        String calledFromSpecimenNoOrClose = "ND_SPECIMEN_NO";
        InstallFlagsDTO getInstallFlags = getInstallFlags(facilityId, languageId);
        if(Variables.VAR_BDTUNTRS.equals(callingForm)){
            specimenUnitLogonValidationMap = specimenUnitLogonValidation(specimenNo, facilityId, calledFromSpecimenNoOrClose, languageId, applicationVersion, callingForm,workStationNo);
        }
        log.debug("Specimen unit logon validation map retrieved successfully: {}", specimenUnitLogonValidationMap);
        LocalDateTime date = orderStatusCodeRepository.getServerDate();
        String formattedDate = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        log.debug("Current date retrieved: {}", formattedDate);
        Map<String, Object> formInitMap = new HashMap<>(specimenUnitLogonValidationMap);
        formInitMap.put("collectionDateTime", formattedDate);
        formInitMap.put("receivedDateTime", formattedDate);
        formInitMap.put("registerDateTime", formattedDate);
        log.info("Exiting formInit() with result: {}", formInitMap);
        return formInitMap;
    }

    /**
     * Retrieves a list of test codes based on the provided facility ID, section code, language ID, and perform site code.
     *
     * @param facilityId      the ID of the facility.
     * @param sectionCode     the code representing the section for which test codes are to be fetched.
     * @param languageId      the ID representing the language in which the test codes are to be retrieved.
     * @param performSiteCode the code of the perform site (can be null).
     * @return a list of maps containing test codes and related information.
     * @throws RuntimeException if an error occurs while fetching the test codes.
     */
//    public List<Map<String, Object>> getTestCodes(String facilityId, String sectionCode, String languageId, String performSiteCode) {
//        log.info("Entering getTestCodes() with parameters: facilityId={}, sectionCode={}, languageId={}, performSiteCode={}",
//                facilityId, sectionCode, languageId, performSiteCode);
//        List<Map<String, Object>> referralTestCodes = new ArrayList<>();
//        if (performSiteCode == null) {
//            log.debug("performSiteCode is null. Fetching test codes from referralTestCodeRepository.");
//            referralTestCodes = referralTestCodeRepository.findTestCodes(facilityId, sectionCode, languageId);
//        } else {
//            log.debug("performSiteCode is provided. Fetching test codes from referredTestCodeAndDescriptionRepository.");
//            referralTestCodes = referredTestCodeAndDescriptionRepository.findTestCodes(facilityId, sectionCode, languageId, performSiteCode);
//        }
//        log.info("Exiting getTestCodes() with {} test codes retrieved.", referralTestCodes.size());
//        return referralTestCodes;
//
//    }
    public List<Map<String, Object>> getTestCodes(String facilityId, String sectionCode, String languageId, String performSiteCode) {
        log.info("Entering getTestCodesWithProcessDate() with parameters: facilityId={}, sectionCode={}, languageId={}, performSiteCode={}",
            facilityId, sectionCode, languageId, performSiteCode);

        List<Map<String, Object>> referralTestCodes = new ArrayList<>();

        if (performSiteCode == null) {
            log.debug("performSiteCode is null. Fetching test codes from referralTestCodeRepository.");
            referralTestCodes = referralTestCodeRepository.findTestCodes(facilityId, sectionCode, languageId);
        } else {
            log.debug("performSiteCode is provided. Fetching test codes from referredTestCodeAndDescriptionRepository.");
            referralTestCodes = referredTestCodeAndDescriptionRepository.findTestCodes(facilityId, sectionCode, languageId, performSiteCode);
        }

        List<Map<String, Object>> updatedTestCodes = new ArrayList<>();

        for (Map<String, Object> testCodeMap : referralTestCodes) {
            String testCode = (String) testCodeMap.get("TESTCODE");

            Map<String, Object> modifiableTestCodeMap = new HashMap<>(testCodeMap);

            try {
                String processDate = getProcessDateYn(testCode);

                modifiableTestCodeMap.put("processDate", processDate);
            } catch (Exception e) {
                log.error("Error fetching process date for testCode {}: {}", testCode, e.getMessage());
                modifiableTestCodeMap.put("processDate", null);
            }

            updatedTestCodes.add(modifiableTestCodeMap);
        }

        log.info("Exiting getTestCodesWithProcessDate() with {} test codes retrieved.", updatedTestCodes.size());
        return updatedTestCodes;
    }


    /**
     * This class provides functionality to process department instructions for specific orders.
     * The main method retrieves order line details, computes their length, and formats them into a readable string.
     * Handles scenarios where the total length exceeds 4000 characters by creating new blocks.
     * <p>
     * Referred Procedure - DEPT_INSTRUCTIONS_FROM_ORDER
     * <p>
     * Key Methods:
     * - `processDeptInstructions`: Main method to process and format department instructions.
     * - `computeLineLength`: Calculates the total length of a line including additional descriptions.
     * - `formatLine`: Formats a single order line into a readable string with optional block headers.
     */
    @Override
    public Map<String, Object> processDeptInstructions(String orderId, String testCode, String sectionCd, int orderLineNo) {
        Map<String, Object> deptInstructionsMap = new HashMap<>();
        String orderTestComments = "";
        int clinicalTextCode = 0;
        int lOrderLineNumber = 0;
        String lTestDescription, lTestHead;
        Integer lTestHeadLength;
        String lItemComments;
        int lTestDescriptionLength;
        int lItemCommentsLength;
        String lOrderLabelText = "";
        String lLabelTextHead = "";
        String lLabelTextChange = "";
        int lSerialNumber = 0;
        Integer lHeadLength;
        int lTotalLength = departmentInstructionsLength;

        Map<String, Object> orderTypeMap = getOrderTypeCode(sectionCd);
        String orderTypeCode = orderTypeMap.get("orderTypeCode").toString();

        if (orderId != null && testCode != null) {
            List<DepartmentInstructionsDTO> orderLines = orderLineFieldValuesRepository.findOrderLineFieldValues(orderId, orderLineNo);
            log.debug("Fetched {} order lines for orderId={} and orderLineNo={}", orderLines.size(), orderId, orderLineNo);

            for (DepartmentInstructionsDTO line : orderLines) {
                log.debug("Processing order line number: {}", line.getOrderLineNum());

                String catalogCode = orderLineHisVwRepository.findOrderCatalogCode(orderId, orderTypeCode, line.getOrderLineNum());
                log.debug("Found catalog code: {} for orderLineNum={}", catalogCode, line.getOrderLineNum());

                String testLongDesc = testCodeRepository.findTestLongDesc(getTestFromCatalog(catalogCode), sectionCd);
                log.debug("Retrieved test long description: {} for catalogCode={} and sectionCd={}", testLongDesc, catalogCode, sectionCd);

                // Handle test description formatting
                if (lOrderLineNumber != line.getOrderLineNum()) {
                    lOrderLineNumber = line.getOrderLineNum();
                    lTestDescription = testLongDesc + System.lineSeparator();
                    lTestHead = "----------------------------------------" + System.lineSeparator();
                    lTestHeadLength = 40;
                    lTestDescriptionLength = testLongDesc.length();
                } else {
                    lTestDescription = "";
                    lTestHead = "";
                    lItemComments = "";
                    lTestHeadLength = 0;
                    lTestDescriptionLength = 0;
                    lItemCommentsLength = 0;
                }

                // Handle label text changes
                if (lOrderLabelText == null || lOrderLabelText.trim().isEmpty()) {
                    lOrderLabelText = "x";
                }

                String orderLineLabelText = line.getORDER_LINE_LABEL_TEXT()!=null?line.getORDER_LINE_LABEL_TEXT():null;

                if (!lOrderLabelText.trim().equals(orderLineLabelText.trim())) {
                    lOrderLabelText = line.getORDER_LINE_LABEL_TEXT();
                    lLabelTextHead = ":";
                    lLabelTextChange = System.lineSeparator();
                    lHeadLength = 3;
                } else {
                    lLabelTextHead = "";
                    lHeadLength = 0;
                    lLabelTextChange = "";
                }

                // Handle numeric calculations
                int l_3 = Optional.ofNullable(line.getL_3()).orElse(0);
                int l_2 = Optional.ofNullable(line.getL_2()).orElse(0);

                lTotalLength += l_2 + l_3 + (lHeadLength + 2) + lTestDescriptionLength + lTestHeadLength;

                // Manage orderTestComments length
                if (lTotalLength > departmentInstructionsLength) {
                    clinicalTextCode++;
                    orderTestComments = lTestDescription + lTestHead + line.getORDER_LINE_LABEL_TEXT() + lLabelTextHead + line.getORDER_LINE_FIELD_VALUE();
                    lTotalLength = 0;
                    lSerialNumber++;
                } else {
                    orderTestComments += System.lineSeparator() + lLabelTextChange + lTestDescription + lTestHead +
                            line.getORDER_LINE_LABEL_TEXT() + lLabelTextHead + line.getORDER_LINE_FIELD_VALUE();
                }
            }
        }
        deptInstructionsMap.put("deptInstructions", orderTestComments);
        return deptInstructionsMap;
    }



    /**
     * Retrieves the label for a specific list element based on the function ID, language ID, and item.
     *
     * @param functionId       the function ID to identify the context for the list element.
     * @param languageId       the language ID used to fetch the appropriate label.
     * @param listElementValue the value of the list element whose label is to be fetched.
     * @param item             the item identifier used to fetch the label for the list element.
     * @return the label for the specified list element in the given language.
     */
    @Override
    public String populateFromSMListItemLang(String functionId, String languageId, String listElementValue, String item) {
        log.info("Entering populateFromSMListItemLang() with parameters: functionId={}, languageId={}, listElementValue={}, item={}",
            functionId, languageId, listElementValue, item);

        String result = smListItemLangRepository.getListElementLabel(functionId, languageId, item, listElementValue);
        if (result == null || result.isEmpty()) {
            log.warn("No label found for functionId={}, languageId={}, listElementValue={}, item={}",
                functionId, languageId, listElementValue, item);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No label found for the provided parameters.");
        }

        log.debug("Retrieved value from smListItemLangRepository: {}", result);
        log.info("Exiting populateFromSMListItemLang()");

        return result;
    }

    /**
     * Retrieves the location access type for a given user in a specific facility and section.
     *
     * @param facilityId  the ID of the facility where the user's access needs to be determined.
     * @param sectionCode the section code within the facility for which the user's access type is to be retrieved.
     * @param userId      the ID of the user whose location access type is to be fetched.
     * @return the location access type for the user in the specified facility and section.
     */
    @Override
    public String getLocationAccessType(String facilityId, String sectionCode, String userId) {
        log.info("Entering getLocationAccessType() with parameters: facilityId={}, sectionCode={}, userId={}",
            facilityId, sectionCode, userId);

        String locationAccessType = userDepartmentRepository.findLocationAccessType(facilityId, userId, sectionCode);

        if (locationAccessType != null) {
            log.debug("Retrieved location access type: {}", locationAccessType);
        } else {
            log.warn("No location access type found for facilityId={}, sectionCode={}, userId={}", facilityId, sectionCode, userId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No location access type found for the provided parameters.");
        }

        log.info("Exiting getLocationAccessType()");
        return locationAccessType;
    }

    /**
     * Retrieves the source description and related details based on the source type, source code, episode type,
     * language, and facility.
     * Procedure : GET_SOURCE_DESC
     *
     * @param sourceType  the type of source (e.g., "E" for episode, "C" for clinical, "W" for nursing unit).
     * @param sourceCode  the code associated with the source.
     * @param episodeType the episode type, which could be "H" (Hospital) or "R" (Referral).
     * @param languageId  the language ID for the description.
     * @param facilityId  the ID of the facility where the source is located.
     * @return a map containing source description and related details, such as status, clinical code, and department code.
     */
    public Map<String, Object> getSourceDescription(String sourceType, String sourceCode, String episodeType, String languageId, String facilityId) {
        log.info("Entering into getSourceDescription() Method with parameters: sourceType={}, sourceCode={}, episodeType={}, languageId={}, facilityId={}",
            sourceType, sourceCode, episodeType, languageId, facilityId);
        if (Episode.R.name().equals(episodeType) || Episode.E.name().equals(episodeType)) {
            String errorMessage = ErrorCodes.ERROR_RL7089 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7089, languageId);
            log.error(ErrorCodes.ERROR_RL7089 + errorMessage);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        Map<String, Object> valueMap = new HashMap<>();
        if (Episode.E.name().equals(sourceType)) {
            log.debug("Processing sourceType 'E' for episodeType={}", episodeType);
            if (episodeType.equals(Episode.H.name())) {
                Referral referralWhenEpisodeTypeEqualsH = referralRepository.getReferralWhenEpisodeTypeEqualsH(sourceCode, facilityId, languageId);
                if (referralWhenEpisodeTypeEqualsH == null) {
                    log.warn("No referral found for sourceType=E, episodeType=H, sourceCode={}, facilityId={}, languageId={}", sourceCode, facilityId, languageId);
                }
                if (referralWhenEpisodeTypeEqualsH.getLongDesc() == null) {
            	   String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId);
                   errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                   throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
			}
                valueMap = Map.of(
                    "sourceDesciption", referralWhenEpisodeTypeEqualsH.getLongDesc(),
                    "status", referralWhenEpisodeTypeEqualsH.getStatus()
                );
            } else if (episodeType.equals(Episode.R.name())) {
                Referral referralWhenEpisodeTypeEqualsR = referralRepository.getReferralWhenEpisodeTypeEqualsR(sourceCode, languageId);
                if (referralWhenEpisodeTypeEqualsR == null) {
                    log.debug("No referral found for episodeType=R, falling back to episodeType=H.");
                    Referral referralWhenEpisodeTypeEqualsH = referralRepository.getReferralWhenEpisodeTypeEqualsH(sourceCode, languageId);
                    if (referralWhenEpisodeTypeEqualsH == null) {
                        log.warn("No referral found for sourceType=E, episodeType=H, sourceCode={}, facilityId={}, languageId={}",
                            sourceCode, facilityId, languageId);
                    }
                    valueMap = Map.of(
                        "sourceDesciption", referralWhenEpisodeTypeEqualsH.getLongDesc(),
                        "status", referralWhenEpisodeTypeEqualsH.getStatus()
                    );
                } if(referralWhenEpisodeTypeEqualsR.getLongDesc() == null) {
            	   String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId);
                   errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                   throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
			}
                else {
                    valueMap = Map.of(
                        "sourceDesciption", referralWhenEpisodeTypeEqualsR.getLongDesc(),
                        "status", referralWhenEpisodeTypeEqualsR.getStatus()
                    );
                }
            }
        } else if ("C".equals(sourceType)) {
            log.debug("Processing sourceType 'C'");
            OpClinicLang opClinicalWhenSourceEqualsC = opClinicLangRepository.getOpClinicalWhenSourceEqualsC(facilityId, sourceCode, languageId);
            if (opClinicalWhenSourceEqualsC.getClinicCode() == null) {
                log.warn("No clinical data found for sourceType=C, sourceCode={}, facilityId={}, languageId={}",
                    sourceCode, facilityId, languageId);
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId);
                errorMessage = ErrorCodes.ERROR_RL3116 + "- " + errorMessage;
                throw new BusinessException(String.valueOf(HttpStatus.BAD_REQUEST.value()), errorMessage);
            }
            if(opClinicalWhenSourceEqualsC.getLongDesc() == null) {
            	  String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId);
                  errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                  throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
			}
            valueMap = Map.of(
                "clinicalCode", opClinicalWhenSourceEqualsC.getClinicCode(),
                "sourceDesciption", opClinicalWhenSourceEqualsC.getLongDesc(),
                "effStatus", opClinicalWhenSourceEqualsC.getEffectiveStatus(),
                "deptCode", opClinicalWhenSourceEqualsC.getDeptCode()
            );
        } else if ("W".equals(sourceType)) {
            log.debug("Processing sourceType 'W'");
            IpNursingUnitLang ipNursingUnitLangWhenSourceEqualsW = ipNursingUnitLangRepository.ipNursingUnitLangWhenSourceEqualsW(facilityId, sourceCode, languageId);
            if (ipNursingUnitLangWhenSourceEqualsW == null) {
                log.warn("No nursing unit data found for sourceType=W, sourceCode={}, facilityId={}, languageId={}",
                    sourceCode, facilityId, languageId);
            }
            if(ipNursingUnitLangWhenSourceEqualsW.getLongDesc() == null) {
            	   String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId);
                   errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                   throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
			}
            valueMap = Map.of(
                "nursingUnitCode", ipNursingUnitLangWhenSourceEqualsW.getNursingUnitCode(),
                "sourceDesciption", ipNursingUnitLangWhenSourceEqualsW.getLongDesc(),
                "effStatus", ipNursingUnitLangWhenSourceEqualsW.getEffStatus(),
                "deptCode", ipNursingUnitLangWhenSourceEqualsW.getDeptCode()
            );
        } else {
            log.warn("Unsupported sourceType={}", sourceType);
            throw new IllegalArgumentException("Invalid source type: " + sourceType);
        }
        log.info("Returning source description map with size: {} and values: {}", valueMap.size(), valueMap);
        return valueMap;
    }

    /**
     * Fetches the list of hospital orders by calling external APIs and querying the database.
     *
     * @param orderTypeCode      the order type code
     * @param facilityId         the facility ID
     * @param applicationVersion the application version
     * @return a list of OrderHistoryEntity containing the hospital orders
     * @throws IOException          if an error occurs while making API calls or reading the response
     * @throws InterruptedException if the thread is interrupted during API calls
     */
    @Override
    public Map<String, Object> hospitalOrders(String orderTypeCode, String facilityId, String applicationVersion, String sectionCode, String userId, String performSiteCode, String searchKeyword, String priorityValue, Pageable pageable, String languageId) throws IOException, InterruptedException {
        log.info("Making API call to fetch facility details for facilityId: {}", facilityId);

        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
        Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);

        String regPossBeforeCollYn = responseMap.get("regPossibleBeforeCollYn") == null ? "N" : responseMap.get("regPossibleBeforeCollYn").toString();
        String regPossBeforeDispYn = responseMap.get("regossibleBeforeDispYn") == null ? "N" : responseMap.get("regossibleBeforeDispYn").toString();
        log.debug("Fetched values from API - regPossBeforeCollYn: {}, regPossBeforeDispYn: {}", regPossBeforeCollYn, regPossBeforeDispYn);

        String priority = priorityValue != null ? priorityValue : "A";
        String[] orderStatusTypes = new String[4];
        getOrderStatusType(applicationVersion, "REG", orderStatusTypes);

        log.info("Preparing to fetch hospital orders from the database");

        return hospitalOrdersPreQuery(orderTypeCode, facilityId, applicationVersion, regPossBeforeCollYn, regPossBeforeDispYn, priority, orderStatusTypes, sectionCode, userId, performSiteCode, pageable, searchKeyword, languageId);
    }

    /**
     * Queries the database for hospital orders based on the given parameters.
     * <p>
     * Referred Procedure -  pre query trigger from headerblk from RLIOSORD form
     *
     * @param orderTypeCode       the order type code
     * @param facilityId          the facility ID
     * @param applicationVersion  the application version
     * @param regPossBeforeCollYn the registration possibility before collection
     * @param regPossBeforeDispYn the registration possibility before dispatch
     * @param priority            the priority
     * @param orderStatusTypes    the array of order status types
     * @return a list of OrderHistoryEntity containing the hospital orders
     */
     Map<String, Object> hospitalOrdersPreQuery(
        String orderTypeCode,
        String facilityId,
        String applicationVersion,
        String regPossBeforeCollYn,
        String regPossBeforeDispYn,
        String priority,
        String[] orderStatusTypes,
        String sectionCode,
        String userId,
        String performSiteCode,
        Pageable pageable,
        String searchKeyword,
        String languageId) throws IOException, InterruptedException {

        Map<String, Object> hospitalOrdersMap = new HashMap<>();
        SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        int totalPages = 0;
        log.info("Fetching hospital orders with parameters - orderTypeCode: {}, facilityId: {}, applicationVersion: {}",
            orderTypeCode, facilityId, applicationVersion);

        // Fetch location access type
        String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);
        log.debug("Location access type for facilityId {}: {}", facilityId, locationAccessType);
        long totalRecordsCount = 0;
        // Query hospital orders based on access type and application version
        Page<OrderHistoryEntity> listOfHospitalOrders = null;
        if (APPLICATION_VERSION.equalsIgnoreCase(applicationVersion)) {
            if ("SA".equals(locationAccessType) || "SS".equals(locationAccessType)) {
                listOfHospitalOrders = orderHistoryRepository.getHospitalOrdersForSAandSS(orderTypeCode, facilityId,
                    regPossBeforeCollYn, applicationVersion, regPossBeforeDispYn, priority, orderStatusTypes,
                    performSiteCode, searchKeyword, pageable);
                totalRecordsCount = listOfHospitalOrders.getTotalElements();
            } else if ("AS".equals(locationAccessType)) {
                listOfHospitalOrders = orderHistoryRepository.getHospitalOrdersAS(orderTypeCode, facilityId,
                    regPossBeforeCollYn, applicationVersion, regPossBeforeDispYn, priority, orderStatusTypes,
                    sectionCode, performSiteCode, searchKeyword, pageable);
                totalRecordsCount = listOfHospitalOrders.getTotalElements();
            } else if ("AA".equals(locationAccessType)) {
                // Use the new custom repository method for dynamic sorting and pagination
                listOfHospitalOrders = orderHistoryRepository.getHospitalOrdersWithDynamicSort(
                    orderTypeCode, facilityId, regPossBeforeCollYn, applicationVersion,
                    regPossBeforeDispYn, priority, orderStatusTypes, performSiteCode,
                    searchKeyword, pageable);

                totalRecordsCount = listOfHospitalOrders.getTotalElements();
                totalPages = listOfHospitalOrders.getTotalPages();

                log.info("Using custom dynamic sorting repository for AA access type. Total records: {}, Total pages: {}",
                    totalRecordsCount, totalPages);
            }
        } else {
            log.warn("Unsupported application version: {}", applicationVersion);
            listOfHospitalOrders = new PageImpl<>(Collections.emptyList());
            totalRecordsCount = 0;
        }
        log.info("Fetched {} hospital orders for facilityId: {}", totalRecordsCount, facilityId);
        List<OrderHistoryEntity> paginatedOrders = listOfHospitalOrders.getContent();


        Map<String, String> sourceTypeMap = Map.of(
            "W", "Ward",
            "C", "Clinic",
            "D", "Department",
            "N", "Ward"
        );
        List<Map<String, Object>> paginatedResult = new ArrayList<>();

        // Transform data to the required map structure
        for (OrderHistoryEntity order : paginatedOrders) {
                Map<String, Object> selectedFields = new HashMap<>();

                selectedFields.put("orderId", order.getOrderId());

                OrderHistoryEntity orderHistoryData = orderHistoryService.findOrderHistory(order.getOrderId(), orderTypeCode, applicationVersion, orderStatusTypes[0], orderStatusTypes[1], orderStatusTypes[2], orderStatusTypes[3], regPossBeforeCollYn, regPossBeforeDispYn);
                OrderLineHistoryEntity orderLineHistory = orderLineHistoryService.findByOrderId(order.getOrderId(), orderTypeCode, applicationVersion, orderStatusTypes[0], orderStatusTypes[1], orderStatusTypes[2], orderStatusTypes[3], regPossBeforeCollYn, regPossBeforeDispYn);
                String urgencyIndr = null;
                if(orderLineHistory != null) {
                     urgencyIndr = switch (orderLineHistory.getPriority()) {
                        case "S" -> "S";
                        case "Y" -> "U";
                        case "N" -> "R";
                        default -> orderHistoryData.getPriority();
                    };
                }
                selectedFields.put("urgencyIndicator", urgencyIndr);

                selectedFields.put("patientId", order.getPatientId());
                selectedFields.put("episodeId", order.getEpisodeId());
                selectedFields.put("ordDateTime", order.getOrdDateTime() != null
                    ? dateFormatter.format(order.getOrdDateTime())
                    : "N/A");
                selectedFields.put("orderingFacilityId", order.getOrderingFacilityId());
                selectedFields.put("orderTypeCode", order.getOrderTypeCode());
                selectedFields.put("sourceType", sourceTypeMap.getOrDefault(order.getSourceType(), "Referral"));
                selectedFields.put("sourceCode", order.getSourceCode());
                String ordPractId = order.getOrdPractId();
                String doctorName = "";
            if (ordPractId != null && PHYSICIAN_ID_PATTERN.matcher(ordPractId).matches()) {
                String consultantName = orderHistoryRepository.fetchPhysicianName(ordPractId, languageId);
                if (consultantName != null) {
                    selectedFields.put("doctorName", consultantName);
                } else {
                    selectedFields.put("doctorName", doctorName);
                }
            } else if (ordPractId == null) {
                selectedFields.put("doctorName", doctorName);
            } else {
                selectedFields.put("doctorName", order.getOrdPractId());
            }
                selectedFields.put("episodeType", EpisodeType.getDescriptionByCode(order.getPatientClass()));
                selectedFields.put("performSiteCode", order.getPerformingDeptlocCode());
                selectedFields.put("specimenNumber", orderLineHistory != null ? orderLineHistory.getAccessionNum() : null);

            // Add test details per order
            List<Map<String, Object>> testDetails = new ArrayList<>();
            List<Map<String, Object>> entireTestDetails  = populateOrderTests(
                order.getOrderId(), orderTypeCode, sectionCode, languageId, facilityId, applicationVersion
            );

            for (Map<String, Object> testDetail : entireTestDetails ) {
                Map<String, Object> filteredTestDetails = new HashMap<>();
                filteredTestDetails.put("testCode",
                    StringUtils.isBlank((String) testDetail.get("testCatalogDetails"))
                        ? null
                        : testDetail.get("testCatalogDetails"));

                filteredTestDetails.put("testDescription",
                    StringUtils.isBlank((String) testDetail.get("longDesc"))
                        ? null
                        : testDetail.get("longDesc"));

                filteredTestDetails.put("orderDateTime",
                    Objects.isNull(testDetail.get("orderDateTime"))
                        ? null
                        : convertToLocaleDate(testDetail.get("orderDateTime").toString(),
                        DATE_TIME_FORMAT));
                testDetails.add(filteredTestDetails);
            }
            selectedFields.put("testDetails", testDetails);
            paginatedResult.add(selectedFields);
        }

        // If we don't have a total count from the repository, use the page information
        if (totalRecordsCount == 0 && "AA".equals(locationAccessType) == false) {
            totalRecordsCount = listOfHospitalOrders.getTotalElements();
            totalPages = listOfHospitalOrders.getTotalPages();
        }

        if (StringUtils.isNotBlank(performSiteCode)) {
            whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, performSiteCode, userId);
        }
        hospitalOrdersMap.put("content", paginatedResult);
        hospitalOrdersMap.put("totalElements", totalRecordsCount);
        hospitalOrdersMap.put("pageNumber", pageable.getPageNumber());
        hospitalOrdersMap.put("pageSize", pageable.getPageSize());
        hospitalOrdersMap.put("totalPages", totalPages);

        log.info("Successfully processed hospital orders for facilityId: {}", facilityId);

        return hospitalOrdersMap;
    }

    /**
     * Retrieves a map of specimen numbers for the given list of order IDs and order type code.
     * <p>
     * Referred Procedure - GET_REQUEST_NUM
     *
     * <p>This method queries the repository to fetch the specimen number associated with
     * each order ID and order type code. If a specimen number is not found or an exception
     * occurs during processing, a default value or an error message is used.</p>
     *
     * @param orderIds      A list of order IDs for which specimen numbers are to be fetched.
     * @param orderTypeCode The type of order for which specimens are being retrieved.
     * @return A map where each key is an order ID and the value is the corresponding specimen number
     * or an error message if retrieval fails.
     */

    @Override
    public Map<String, String> listOfSpecimens(List<String> orderIds, String orderTypeCode) {
        Map<String, String> specimenMap = new HashMap<>();

        for (String orderId : orderIds) {

            log.debug("Fetching specimen number for orderId: {} and orderTypeCode: {}", orderId, orderTypeCode);

            // Fetch specimen number using the repository method
            String specimenNumber = orderLineHisVwRepository.findSpecimenNumberByOrderIdAndType(orderId, orderTypeCode);

            if (specimenNumber != null) {
                specimenMap.put(orderId, specimenNumber);
                log.info("Specimen number found for orderId: {} is {}", orderId, specimenNumber);
            } else {
                specimenMap.put(orderId, " ");
                log.warn("No specimen number found for orderId: {}", orderId);
            }

        }

        log.info("Specimen map creation completed for orderTypeCode: {}", orderTypeCode);
        return specimenMap;
    }

    /**
     * Fetches and filters test details based on the given parameters.
     * This method processes a list of test details and returns a map containing specific fields,
     * ensuring null or empty values are handled appropriately.
     *
     * @param orderId       the ID of the order for which test details are fetched.
     * @param orderTypeCode the type of order (e.g., inpatient, outpatient, etc.).
     * @param sectionCode   the section code related to the tests.
     * @param languageId    the language identifier for descriptions.
     * @return a map containing the filtered test details.
     */

    public List<Map<String, Object>> fetchTestDetails(String orderId, String orderTypeCode, String sectionCode, String languageId, String facilityId, String applicationVersion)
        throws IOException, InterruptedException {

        List<Map<String, Object>> allTestDetails = new ArrayList<>();

        log.info("Fetching test details for orderId: {}, orderTypeCode: {}, sectionCode: {}, languageId: {}",
            orderId, orderTypeCode, sectionCode, languageId);

        List<Map<String, Object>> entireTestDetails = populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

        log.info("Retrieved {} test details for processing.", entireTestDetails.size());

        for (Map<String, Object> testDetail : entireTestDetails) {
            log.debug("Processing test detail: {}", testDetail);

            // Create a new map instance for each test detail
            Map<String, Object> filteredTestDetails = new HashMap<>();

            filteredTestDetails.put("testCode",
                testDetail.get("testCatalogDetails") == null || testDetail.get("testCatalogDetails").toString().trim().isEmpty()
                    ? null
                    : testDetail.get("testCatalogDetails"));

            filteredTestDetails.put("testDescription",
                testDetail.get("longDesc") == null || testDetail.get("longDesc").toString().trim().isEmpty()
                    ? null
                    : testDetail.get("longDesc"));

            filteredTestDetails.put("orderDateTime",
                    testDetail.get("orderDateTime") == null
                            || testDetail.get("orderDateTime").toString().trim().isEmpty()
                                    ? null
                                    : convertToLocaleDate(testDetail.get("orderDateTime").toString(),
                                            DATE_TIME_FORMAT));

            log.debug("Processed test detail: {}", filteredTestDetails);
            allTestDetails.add(filteredTestDetails);
        }

        log.info("Completed fetching test details for orderId: {}", orderId);
        return allTestDetails;
    }

    /**
     * Trigger : WHEN_BUTTON_PRESSED FOR PB_OS_ORDERS
     * Fetches the registration details for a hospital order based on the provided inputs.
     * This method interacts with multiple services and repositories to gather data about an order,
     * patient, ward, clinic, and consulting descriptions and compiles them into a single response map.
     *
     * @param orderId            the unique identifier of the order
     * @param languageId         the language ID for localized data
     * @param orderTypeCode      the type code of the order
     * @param applicationVersion the application version making the request
     * @param facilityId         the unique identifier of the facility
     * @return a map containing the aggregated registration details for the hospital order
     * @throws IOException          if there is an issue with API communication or data parsing
     * @throws InterruptedException if the thread is interrupted during API calls
     */
    @Override
    public Map<String, Object> fetchRegistrationDetailsThroughHospitalOrder(Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, String facilityId, String sectionCode, Boolean ack, String userId, String workStationNo) throws IOException, InterruptedException {
        log.info("Starting fetchRegistrationDetailsThroughHospitalOrder for orderId: {}, specimenNo: {}, facilityId: {}",
            orderId, specimenNo, facilityId);
        String orderExistsYn = "Y";
        String vStat = null;
        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
        Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);
        String regPossBeforeCollYn = responseMap.get("regPossibleBeforeCollYn") == null ? "N" : responseMap.get("regPossibleBeforeCollYn").toString();
        String regPossBeforeDispYn = responseMap.get("regossibleBeforeDispYn") == null ? "N" : responseMap.get("regossibleBeforeDispYn").toString();
        Map<String, Object> orderDetailsMap = validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, workStationNo);
        if (orderDetailsMap.isEmpty()) {
            String errorMessage = ErrorCodes.ERROR_RL7297 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7297, languageId);
            log.error(ErrorCodes.ERROR_RL7297 + errorMessage);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        String orderStatus = Objects.toString(orderDetailsMap.get("orderStatus"), "xx");
        String orderStatusType = orderStatusCodeRepository.findOrderStatusTypeByStatusCode(orderStatus);
        if ("N".equals(orderExistsYn)) {
            log.info("Order not registered for orderId: {}. Initiating registration process.", orderId);
            String lErrorText = null;
            String vStatInd = null;
            orderRegisteredYn(facilityId, orderId, orderTypeCode, 1, null, lErrorText);
            if (lErrorText != null) {
                log.error(lErrorText);
            }
        } else if (("N".equals(regPossBeforeCollYn)) && (orderDetailsMap.get("collectionDateTime") == null)) {
            String errorMessage = ErrorCodes.ERROR_RL7040 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040, languageId);
            log.error(ErrorCodes.ERROR_RL7040 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if (orderDetailsMap.containsKey("startDateTime")) {
            Timestamp timestamp = (Timestamp) orderDetailsMap.get("startDateTime");
            LocalDateTime startDateTime = timestamp.toLocalDateTime();
            LocalDateTime tomorrow = LocalDate.now().plusDays(1).atStartOfDay();
            log.info("startDateTime : {},tomorrow Date :{}", startDateTime, tomorrow);
            if (startDateTime.isAfter(tomorrow)) {
                String errorMessage = ErrorCodes.ERROR_RL7041 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, languageId);
                log.error(ErrorCodes.ERROR_RL7041 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        } else {
            if (orderStatus.equals("80")) {
                String errorMessage = ErrorCodes.ERROR_RL3245 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3245, languageId);
                log.error(ErrorCodes.ERROR_RL3245 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);

            } else {
                if (orderStatus.equals("96") || orderStatus.equals("99")) {
                    String errorMessage = ErrorCodes.ERROR_RL7161 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7161, languageId);
                    log.error(ErrorCodes.ERROR_RL7161 + errorMessage);
                    throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
                }
            }
        }
        //fetch_in_out_patient(patientId) sourceCode
        String patientId = orderDetailsMap.get("patientId")!=null?orderDetailsMap.get("patientId").toString():null;
        String patientClass = orderDetailsMap.get("patientClass") != null ? orderDetailsMap.get("patientClass").toString() : null;
        if (patientId == null || patientClass == null) {
            log.error("Missing patient details for orderId: {}", orderId);
            throw new DataIntegrityViolationException("Patient details missing for orderId: " + orderId);
        }
        String patientDetailUrl = apiEndpoints.getPatient() + "api/patient/patient-details/"
            + patientId + "/"
            + patientClass + "/"
            + orderId + "/"
            + facilityId + "/"
            + orderDetailsMap.get("consultantCode").toString() + "/"
            + languageId;
        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map<String, Object> patientDetails = objectMapper.readValue(patientDetailResponse.body(), Map.class);
        String episodeTypeData = (String) patientDetails.get("episodeType");
        Map<String, String> wardDetailsMap = new HashMap<>();
        Map<String, String> clinicalDetailsMap = new HashMap<>();
        if (orderDetailsMap.get("sourceType").toString().equals("W")) {
            wardDetailsMap = getWard(orderDetailsMap.get("sourceCode").toString(), facilityId);
        } else if (orderDetailsMap.get("sourceType").toString().equals("C")) {
            clinicalDetailsMap = getClinic(facilityId, orderDetailsMap.get("sourceCode").toString(), languageId);
        }
        /*
        Procedure : GET_CONSULT_DESC
         */
        String consultantCode = orderDetailsMap.get("consultantCode").toString();
        String episodeTypeUrl = apiEndpoints.getPatient() + "api/patient/episode-type/"
            + patientClass + "/"
            + orderId;
        HttpResponse<String> episodeTypeUrlResponse = apiService.makeApiCallForGet(episodeTypeUrl);
        String episodeType = episodeTypeUrlResponse.body();
        String consultingDescriptionUrl = apiEndpoints.getPatient() + "api/patient/consult-description/"
            + facilityId + "/"
            + consultantCode + "/"
            + languageId + "/"
            + episodeType;
        HttpResponse<String> consultingDescriptionResponse = apiService.makeApiCallForGet(consultingDescriptionUrl);
        Map<String, Object> consultingDescriptionMap = objectMapper.readValue(consultingDescriptionResponse.body(), Map.class);
        checkMneumonicExist(orderId, orderTypeCode, vStat);
        Map<String, Object> sectionDescriptionMap = getSectionDescription(sectionCode);
        Object specType = orderDetailsMap.get("specType");
        whenValidateItemBySpecTypeCode((String) specType,languageId);
        String specTypeDesc = null;
        if (specType != null) {
            String getSpecimenDescriptionUrl = apiEndpoints.getRegistration() + "api/registration/getSpecimenDescription/"
                + specType + "/"
                + languageId;
            HttpResponse<String> getSpecimenDescriptionResponse = apiService.makeApiCallForGet(getSpecimenDescriptionUrl);
            specTypeDesc = getSpecimenDescriptionResponse.body();
        }
        Map<String, Object> validateOrderMap = new HashMap<>();
       List<Map<String, Object>> populateOrderTestsMap = keyNextItemOrderId(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion, ack);
        boolean containsGtt = populateOrderTestsMap.stream()
                .anyMatch(testMap -> "GTT".equals(testMap.get("testCatalogDetails")));
        if (containsGtt && episodeTypeData.equals("Outpatient")) {
            if (orderId != null) {
            Map<String, String> checkGttOrderMap = checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId);
            vStat = checkGttOrderMap.get("vStat");
            String errorText = checkGttOrderMap.get("errorText");
            Map<String, Object> alert = new HashMap<>();
            alert.put("isInterval", false);

            if ((vStat != null ? vStat : "N").equals("Y")) {
                String errorCode = (errorText != null && errorText.contains("|"))
                        ? ErrorCodes.ERROR_RL7117
                        : ErrorCodes.ERROR_RL7118;

                String intervalAlertMessage = getErrorMessageByErrorCode(errorCode, languageId);

                if (intervalAlertMessage != null && !intervalAlertMessage.isBlank()) {
                    intervalAlertMessage = intervalAlertMessage.replace("%1", orderId != null ? orderId : "");
                    alert.put("isInterval", true);
                    alert.put("order",1);
                    alert.put("intervalAlertMessage", errorCode + " - " + intervalAlertMessage);
                }
            }
            validateOrderMap.put("alert", alert);
        }
        }
        String sourceCode = orderDetailsMap.get("sourceCode") != null ? orderDetailsMap.get("sourceCode").toString() : null;
        whenValidateItem(orderId, sourceCode, consultantCode, episodeType, facilityId, languageId);
        if(orderStatusType != null) {
            whenValidateItemForTestCode(orderStatusType, languageId);
        }
        String performSiteCode = orderDetailsMap.get("performSiteCode") != null ? orderDetailsMap.get("performSiteCode").toString() : null;
        whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, performSiteCode, userId);
        Map<String, Object> orderCommentMap = getOrderComments(orderId, orderTypeCode, sectionCode);
        Map<String, Object> orderClinicalHistory = populateClinicalHistory(patientId, specimenNo, facilityId, languageId, sectionCode);
        Map<String, Object> result = rlBuildOrQuestnTextRegn(orderId, String.valueOf(specimenNo), patientId, sectionCode, orderTypeCode, languageId);
        Map<String, Object> fetchRegistrationDetailsThroughHospitalOrderMap = new HashMap<>();
        List<Object> displayError = new LinkedList<>();
        List<Object> alerts = new LinkedList<>();
        Set<String> mandatoryTestCodes = new HashSet<>();
        populateOrderTestsMap.forEach(test -> {
            if(test.getOrDefault(DISPLAY_ERROR, null) != null ) {
                displayError.add(test.get(DISPLAY_ERROR));
                mandatoryTestCodes.add(String.valueOf(test.get("testCatalogDetails")));
            }
            if(test.getOrDefault(TEST_CODE_ALERT, null) != null) {
                alerts.add(test.get(TEST_CODE_ALERT));
            }
        });
        if(!mandatoryTestCodes.isEmpty()) {
            fetchRegistrationDetailsThroughHospitalOrderMap.put("mandatoryTestCodes", mandatoryTestCodes);
        }
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(result);
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(orderCommentMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.put("orderTests", populateOrderTestsMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.put("specTypeDesc", specTypeDesc);
        fetchRegistrationDetailsThroughHospitalOrderMap.put(ALERT, validateOrderMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.put(DISPLAY_ERROR, displayError);
        fetchRegistrationDetailsThroughHospitalOrderMap.put(TEST_CODE_ALERT, alerts);
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(orderDetailsMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.put("registerDateTime", orderDetailsMap.get("registerDateTime"));
        fetchRegistrationDetailsThroughHospitalOrderMap.put("receiveDateTime", orderDetailsMap.get("receiveDateTime"));
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(sectionDescriptionMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(patientDetails);
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(orderClinicalHistory);
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(wardDetailsMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(clinicalDetailsMap);
        Map<String, Object> requestSlipData = enableDisableRequestSlip(facilityId, sectionCode);
        fetchRegistrationDetailsThroughHospitalOrderMap.put("enabled", requestSlipData.get("enabled"));
        fetchRegistrationDetailsThroughHospitalOrderMap.put("printRequestSlip", requestSlipData.get("printRequestSlip"));
        fetchRegistrationDetailsThroughHospitalOrderMap.putAll(consultingDescriptionMap);
        fetchRegistrationDetailsThroughHospitalOrderMap.put("regPossBeforeCollYn", regPossBeforeCollYn);
        log.debug("Successfully fetched registration details for orderId: {}", orderId);
        log.debug("Serialized Response: {}", new ObjectMapper().writeValueAsString(fetchRegistrationDetailsThroughHospitalOrderMap));
        return fetchRegistrationDetailsThroughHospitalOrderMap;
    }

    /**
     * procedure : WHEN_VALIDATE_ITEM episodeNo
     */
     Map<String, String> whenValidateItemEpisodeNo(String patientId,String applicationVersion, String episodeType,Long episodeNo, String facilityId, String languageId) {
        Map<String, String> alert = new HashMap<>();
        if("I".equals(episodeType) || "O".equals(episodeType))
        {
            if(null == episodeNo)
            {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_009150 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
            }
            else
            {
                alert = blCheckPolicyExpireds(patientId,applicationVersion, episodeType, episodeNo, facilityId, languageId);
            }
        } 
        return alert;
  }

  /** procedure : bl_check_policy_expireds */
   Map<String, String> blCheckPolicyExpireds(
      String patientId,
      String applicationVersion,
      String episodeType,
      Long episodeNo,
      String facilityId,
      String languageId) {
    Map<String, String> alert = new HashMap<>();
    if ("4.1".equals(applicationVersion) && Episode.O.name().equals(episodeType)) {
      String tfrVisitNo = getTransferSerialNumber(episodeNo, patientId, facilityId);
      Map<String, String> trfVisitFinId =
          getVisitFinDeatal(episodeNo, facilityId, patientId, tfrVisitNo);
      String errorCode = trfVisitFinId != null ? trfVisitFinId.get(ERROR_MSG) : null;
      String errorText = trfVisitFinId != null ? trfVisitFinId.get(ERROR_TEXT) : null;
      String pSysMessageId = trfVisitFinId != null ? trfVisitFinId.get(P_SYS_MESSAGE_ID) : null;
      if (pSysMessageId != null && !pSysMessageId.isEmpty()) {
        throw new BusinessException(
            HttpStatus.NOT_FOUND.toString(), pSysMessageId + "- " + getErrorMessageByErrorCode(pSysMessageId, languageId));
      }
      if ("10".equals(errorCode) && !errorText.isEmpty()) {
        throw new BusinessException(
            HttpStatus.NOT_FOUND.toString(), errorText + "- " + getErrorMessageByErrorCode(errorText, languageId));
      }

      if (null == errorCode && null == pSysMessageId) {
        pSysMessageId = getPolicyExpiry(episodeNo, facilityId, languageId);
        if (pSysMessageId != null && !pSysMessageId.isEmpty()) {
          // return as alert
          alert.put("errorCode", ErrorCodes.ERROR_RL7160);
          alert.put("errorText", getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, languageId));
        }
      }
    }
    if ("4.1".equals(applicationVersion) && Episode.I.name().equals(episodeType)) {

        Map<String, String> trfVisitFinId = getEpisodeAndFinDetails(episodeNo, facilityId);
        String errorCode = trfVisitFinId != null ? trfVisitFinId.get(ERROR_MSG) : null;
        String errorText = trfVisitFinId != null ? trfVisitFinId.get(ERROR_TEXT) : null;
        String pSysMessageId = trfVisitFinId != null ? trfVisitFinId.get(P_SYS_MESSAGE_ID) : null;
      if (pSysMessageId != null && !pSysMessageId.isEmpty()) {
        throw new BusinessException(
            HttpStatus.NOT_FOUND.toString(), pSysMessageId + "- " + getErrorMessageByErrorCode(pSysMessageId, languageId));
      }
      if ("10".equals(errorCode) && !errorText.isEmpty()) {
        throw new BusinessException(
            HttpStatus.NOT_FOUND.toString(), errorText + "- " + getErrorMessageByErrorCode(errorText, languageId));
      }

      if (null == errorCode && null == pSysMessageId) {
        pSysMessageId = getPolicyExpiry(episodeNo, facilityId, languageId);
        if (pSysMessageId != null && !pSysMessageId.isEmpty()) {
          // return as alert
          alert.put("errorCode", ErrorCodes.ERROR_RL7160);
          alert.put("errorText", getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, languageId));
        }
      }
    }
    return alert;
  }

  /** procedure : BL_PROC_ITEM_VALIDATIONS_MP.GET_EPISODE_FIN_DTLS (DB Procedure)
   * 
   * @param episodeNo
   * @param facilityId
   * @return
   */
   Map<String, String> getEpisodeAndFinDetails(Long episodeNo, String facilityId) {

    String procedureCall =
        "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_EPISODE_FIN_DTLS(?, ?, ?, ?, ?) }";
    return jdbcTemplate.execute(
        connection -> {
          CallableStatement callableStatement = connection.prepareCall(procedureCall);
          // Set IN parameters
          callableStatement.setString(1, facilityId);

          callableStatement.setString(2, episodeNo.toString());

          // Register OUT parameters
          callableStatement.registerOutParameter(3, Types.VARCHAR);
          callableStatement.registerOutParameter(4, Types.VARCHAR);
          callableStatement.registerOutParameter(5, Types.VARCHAR);

          return callableStatement;
        },
        (CallableStatement callableStatement) -> {
          callableStatement.execute();
          // Handle OUT parameters
          Map<String, String> returnResult = new HashMap<>();
          String errorCode = callableStatement.getString(3);
          String pSysMessageId = callableStatement.getString(4);
          String errorText = callableStatement.getString(5);

          returnResult.put("errorMsg", errorCode);
          returnResult.put("errorText", errorText);
          returnResult.put("pSysMessageId", pSysMessageId);
          return returnResult;
        });
  }

    /**
     * procedure: BL_PROC_ITEM_VALIDATIONS_MP.CHECK_POLICY_EXPIRY (DB Procedure)
     * 
     * @param episodeNo
     * @param facilityId
     * @param languageId
     * @return
     */
    public String getPolicyExpiry(Long episodeNo, String facilityId, String languageId) {
        String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.CHECK_POLICY_EXPIRY(?) }";
        return jdbcTemplate.execute(
                connection -> {
                    CallableStatement callableStatement = connection.prepareCall(procedureCall);
                    // Set IN parameters

                    // Register OUT parameters
                    callableStatement.registerOutParameter(1, Types.VARCHAR);

                    return callableStatement;
                },
                (CallableStatement callableStatement) -> {
                    callableStatement.execute();
                    // Handle OUT parameters

                    String pSysMessageId = callableStatement.getString(1);
                    

                    return pSysMessageId;
                });
    }


    /**
     * Procedure : BL_PROC_ITEM_VALIDATIONS_MP.GET_VISIT_FIN_DTLS (DB Procedure)
     * 
     * @param episodeNo
     * @param facilityId
     * @param patientId
     * @param trfVisitFinId
     * @return
     */
    public Map<String, String> getVisitFinDeatal(Long episodeNo, String facilityId, String patientId,String trfVisitFinId) {
		String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_VISIT_FIN_DTLS(?, ?, ?, ?, ?, ?, ?) }";
		 return jdbcTemplate.execute(
                connection -> {
                    CallableStatement callableStatement = connection.prepareCall(procedureCall);
                    // Set IN parameters
                    callableStatement.setString(1, facilityId);
                    callableStatement.setString(7, patientId);
                    callableStatement.setString(2, episodeNo.toString());
                    callableStatement.setString(3, trfVisitFinId);

                    // Register OUT parameters
                    callableStatement.registerOutParameter(4, Types.VARCHAR);
                    callableStatement.registerOutParameter(5, Types.VARCHAR);
                    callableStatement.registerOutParameter(6, Types.VARCHAR);

                    return callableStatement;
                },
                (CallableStatement callableStatement) -> {
                    callableStatement.execute();
                    // Handle OUT parameters
                    Map<String, String> returnResult = new HashMap<>();
                    String pSysMessageId = callableStatement.getString(5);
                    String errorMsg = callableStatement.getString(4);
                    String errorText = callableStatement.getString(6);
                    return returnResult;
                });
    }

	  @Override
    public Map<String, Object> searchOrders(String patientId, String doctorName, String priority, String specimenNumber, Pageable pageable) {
        log.info("Starting searchOrders with patientId: {}, doctorName: {}, priority: {}, specimenNumber: {}",
            patientId, doctorName, priority, specimenNumber);
        Page<Object[]> results = orderHistoryRepository.searchOrders(patientId, doctorName, priority, specimenNumber, pageable);
        log.debug("Fetched {} orders.", results.getTotalElements());

        Map<String, Object> response = new HashMap<>();

        List<Map<String, Object>> paginatedResult = new ArrayList<>();

        results.getContent().forEach(record -> {
            Map<String, Object> selectedFields = new HashMap<>();

            selectedFields.put("orderId", record[0]);
            selectedFields.put("patientId", record[2]);
            selectedFields.put("orderingFacilityId", record[14]);
            selectedFields.put("episodeId", record[3]);
            selectedFields.put("sourceType", record[4]);
            selectedFields.put("sourceCode", record[5]);
            selectedFields.put("doctorName", record[9]);
            selectedFields.put("episodeType", record[12]);
            selectedFields.put("performSiteCode", record[8]);
            selectedFields.put("specimenNumber", record[31]);
            selectedFields.put("ordDateTime", record[6]);

            paginatedResult.add(selectedFields);
        });

        response.put("content", paginatedResult);
        response.put("totalElements", results.getTotalElements());
        response.put("pageNumber", pageable.getPageNumber());
        response.put("pageSize", pageable.getPageSize());
        response.put("totalPages", results.getTotalPages());

        log.info("Successfully processed searchOrders request for patientId: {}", patientId);
        return response;
    }

    /**
     * Procedure: GET_WARD
     * Retrieves ward details based on the provided source code and facility ID.
     * The method fetches ward information and returns a map containing the ward's description, status, department code,
     * and a flag indicating whether the ward was found.
     *
     * @param sourceCode the source code for identifying the ward
     * @param facilityId the ID of the facility
     * @return a map containing the ward's details:
     * - "sourceDescription": the long description of the ward
     * - "vStat": the status of the ward
     * - "deptCode": the department code of the ward
     * - "mwWardFound": a flag indicating the ward was found ("Y")
     */
    private Map<String, String> getWard(String sourceCode, String facilityId) {
        log.info("Fetching ward details for sourceCode: {}, facilityId: {}", sourceCode, facilityId);
        WardDetailsDTO wardDetails = ipWardRepository.findWardDetails(sourceCode, facilityId);
        if (wardDetails == null) {
            log.warn("No ward details found for sourceCode: {}, facilityId: {}", sourceCode, facilityId);
        }
        log.debug("Ward details retrieved successfully for sourceCode: {}, facilityId: {}", sourceCode, facilityId);

        return Map.of(
            "sourceDescription", wardDetails.getLongDesc(),
            "vStat", wardDetails.getStatus(),
            "deptCode", wardDetails.getDeptCode(),
            "mwWardFound", "Y"
        );
    }

    /**
     * Procedure: GET_CLINIC
     * Retrieves clinic details based on the provided facility ID, source code, and language ID.
     * The method fetches clinic information and returns a map containing the clinic's description, status, department code,
     * and a flag indicating whether the clinic was found.
     *
     * @param facilityId the ID of the facility
     * @param sourceCode the source code for identifying the clinic
     * @param languageId the language ID for retrieving localized clinic details
     * @return a map containing the clinic's details:
     * - "sourceDescription": the long description of the clinic
     * - "vStat": the status of the clinic
     * - "deptCode": the department code of the clinic
     * - "mwClinicFound": a flag indicating the clinic was found ("Y")
     */
     Map<String, String> getClinic(String facilityId, String sourceCode, String languageId) {
        log.info("Fetching clinic details for facilityId: {}, sourceCode: {}, languageId: {}", facilityId, sourceCode, languageId);
        ClinicDetailsDTO clinicDetails = opClinicLangRepository.getClinicDetails(facilityId, sourceCode, languageId);
        if (clinicDetails == null) {
            log.warn("No clinic details found for facilityId: {}, sourceCode: {}, languageId: {}",
                facilityId, sourceCode, languageId);
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3116, languageId);
            errorMessage = ErrorCodes.ERROR_RL3116 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.BAD_REQUEST.value()), errorMessage);

        }
        log.debug("Clinic details retrieved successfully for facilityId: {}, sourceCode: {}, languageId: {}",
            facilityId, sourceCode, languageId);
        return Map.of(
            "sourceDescription", clinicDetails.getLongDesc(),
            "vStat", clinicDetails.getStatus(),
            "deptCode", clinicDetails.getDeptCode(),
            "mwClinicFound", "Y"
        );
    }

    /**
     * Procedure: ORDER_REGISTERED_YN
     * This method verifies whether an order is registered based on the provided facility ID, order details, and specimen information.
     * It performs the following checks:
     * - Retrieves the accession number associated with the order.
     * - Checks if the specimen is registered using the `checkSpecimenRegistered` method.
     * - Determines the status of the order and sets the appropriate error code or status message in `lErrorText`.
     * - Counts interval test specimens associated with the accession number and updates `lErrorText` accordingly.
     *
     * @param facilityId     the ID of the facility
     * @param vOrderId       the ID of the order
     * @param vOrderTypeCode the type code of the order
     * @param vOrderLineNum  the line number of the order
     * @param vAccessionNum  the accession number, if available
     * @param lErrorText     the variable to hold the error text or status message
     */
    public String orderRegisteredYn(String facilityId, String vOrderId, String vOrderTypeCode, Integer vOrderLineNum, Long vAccessionNum, String lErrorText) {
        log.info("Checking if order is registered. facilityId: {}, vOrderId: {}, vOrderTypeCode: {}, vOrderLineNum: {}, vAccessionNum: {}",
            facilityId, vOrderId, vOrderTypeCode, vOrderLineNum, vAccessionNum);
        String lIntervalSpecimenYn = null;
        String lAccessionNum = null;
        Integer lCount = null;
        String vStat = "N";
        lErrorText = "Invalid Order ID";
        String vStatInd = "!!";
        if (vAccessionNum == null) {
            lAccessionNum = orderLineHistoryRepository.getAccessionNumber(vOrderId, vOrderLineNum);
        } else {
            lAccessionNum = String.valueOf(vAccessionNum);
        }
        log.debug("Accession number resolved: {}", lAccessionNum);
        if (lAccessionNum != null) {
            vStatInd = "RG";
            String vStatValue = checkSpecimenRegistered(lAccessionNum, facilityId, vStat);
            if (vStatValue.equals("Y")) {
                log.warn("Specimen already registered. ErrorCode: {}", ErrorCodes.ERROR_RL7296);
                lErrorText = ErrorCodes.ERROR_RL7296;
            } else if (vStatValue.equals("N")) {
                log.warn("Specimen not registered. ErrorCode: {}", ErrorCodes.ERROR_RL7297);
                lErrorText = ErrorCodes.ERROR_RL7297;
            }
            lCount = Integer.valueOf(rlIntervalTestSpecimensRepository.getCount(lAccessionNum, facilityId));
            log.debug("Interval specimen count: {}", lCount);
            if (lCount > 0) {
                log.warn("Interval test specimen limit exceeded. ErrorCode: {}", ErrorCodes.ERROR_RL7108);
                lErrorText = ErrorCodes.ERROR_RL7108;
            }
        }
        if (lAccessionNum == null) {
            log.warn("Accession number is null. ErrorCode: {}", ErrorCodes.ERROR_RL7297);
            lErrorText = ErrorCodes.ERROR_RL7297;
        }
        log.info("Order registration check completed successfully for orderId: {}", vOrderId);
        return lErrorText;
    }

    /**
     * Procedure : CHECK_SPECIMEN_REGISTERED_YN
     * Checks if a specimen is registered based on the given accession number and facility ID.
     * The method retrieves the status (`vStat`) from the repository and sets it to "Y" if the specimen is registered,
     * or "N" otherwise.
     *
     * @param lAccessionNum the accession number of the specimen
     * @param facilityId    the ID of the facility where the specimen is registered
     * @param vStat         a variable to hold the status of the specimen ("Y" if registered, "N" otherwise)
     */
    public String checkSpecimenRegistered(String lAccessionNum, String facilityId, String vStat) {
        log.info("Checking specimen registration status. AccessionNum: {}, FacilityId: {}", lAccessionNum, facilityId);
        vStat = rlTestCodeLangVWRepository.getVStatus(lAccessionNum, facilityId);
        log.debug("Retrieved specimen registration status: {}", vStat);
        if (!"Y".equals(vStat)) {
            log.warn("Specimen is not registered. AccessionNum: {}, FacilityId: {}", lAccessionNum, facilityId);
            vStat = "N";
        }
        log.info("Specimen Registration Status: {}", vStat);
        return vStat;
    }

    /**
     * Procedure : CHECK_MNEUMONIC_EXIST
     * Checks if a mnemonic exists for the given order based on various counts from repositories.
     * This procedure evaluates the presence of mnemonics associated with the order and determines the status.
     *
     * @param orderId       the unique identifier of the order
     * @param orderTypeCode the type code of the order
     * @param vStat         a reference variable to indicate the existence of mnemonics ("Y" if exists, otherwise "N")
     */
    public String checkMneumonicExist(String orderId, String orderTypeCode, String vStat) {
        log.info("Checking mnemonic existence for OrderId: {}, OrderTypeCode: {}", orderId, orderTypeCode);

        Integer lOrHdrCount = orOrderFieldValuesRepository.getLOrHdrCount(orderId);
        Integer lOrDtlCount = orderLineFieldValuesRepository.getLOrDtlCount(orderId);
        Integer lOrDtlCount1 = orderLineHistoryRepository.getLOrDtlCount1(orderId);
        lOrDtlCount = (lOrDtlCount == null ? 0 : lOrDtlCount);
        lOrDtlCount1 = (lOrDtlCount1 == null ? 0 : lOrDtlCount1);
        lOrDtlCount += lOrDtlCount1;
        lOrDtlCount1 = orderLineHisVwRepository.getLOrDtlCount1(orderId, orderTypeCode);
        log.debug("Order Header Count: {}, Order Detail Count: {}, Order Detail Count 1: {}", lOrHdrCount, lOrDtlCount, lOrDtlCount1);
        if (lOrHdrCount > 0 || lOrDtlCount > 0 || lOrDtlCount1 > 0) {
            vStat = "Y";
            log.info("Mnemonic exists for OrderId: {}, OrderTypeCode: {}", orderId, orderTypeCode);
        } else {
            vStat = "N";
            log.warn("Mnemonic does not exist for OrderId: {}, OrderTypeCode: {}", orderId, orderTypeCode);
        }
        return vStat;
    }

     String checkOrderStatusType(String vStatusCode, String vStatusType, String vValidYn) {
        log.info("Checking order status type for vStatusCode: {}", vStatusCode);
        Optional<StatusTypeProjectionDTO> statusType = orderStatusCodeRepository.getStatusType(vStatusCode);
        if (statusType.isPresent() && statusType.get().getStatusType() != null && statusType.get().getValidYn() != null) {
            StatusTypeProjectionDTO statusTypeProjectionDTO = statusType.get();
            vStatusType = statusTypeProjectionDTO.getStatusType();
            vValidYn = statusTypeProjectionDTO.getValidYn();
            log.debug("Found status type: {}, ValidYn: {}", vStatusType, vValidYn);
        } else {
            vValidYn = "N";
            log.warn("No status type found for vStatusCode: {}", vStatusCode);
        }
        return vValidYn;
    }

    /**
     * Retrieves the specimen number associated with a specific order ID and order type code.
     *
     * @param orderId       the unique identifier of the order
     * @param orderTypeCode the type code of the order
     * @return the specimen number corresponding to the given order ID and order type code
     */
    public String getSpecimenNoByOrderId(String orderId, String orderTypeCode) {
        log.info("Fetching specimen number for orderId: {} and orderTypeCode: {}", orderId, orderTypeCode);
        String specimenNumber = orderLineHisVwRepository.findSpecimenNumberByOrderIdAndType(orderId, orderTypeCode);

        // Log the result
        if (specimenNumber != null) {
            log.info("Found specimen number: {}", specimenNumber);
        } else {
            log.warn("No specimen number found for orderId: {} and orderTypeCode: {}", orderId, orderTypeCode);
        }
        return specimenNumber;
    }

    public Map<String, Object> specimenUnitLogonValidation(String specimenNo, String facilityId, String calledFromSpecimenNoOrClose, String languageId, String applicationVersion, String callingForm,String workStationNo) throws IOException, InterruptedException {
        log.info("Starting specimenUnitLogonValidation with specimenNo: {}, facilityId: {}, languageId: {}, applicationVersion: {}", specimenNo, facilityId, languageId, applicationVersion);
        String lFlag;
        String lValidOrderYn = null;
        Map<String, Object> populateScreenUnitsDetailsMap = new HashMap<>();
        Map<String, Object> populateSpecimenDetailsMap = new HashMap<>();
        if (specimenNo != null) {
            log.info("Validating operational modules for facilityId: {}", facilityId);
            String operationalModules = getOperationalModules(facilityId);
            if (operationalModules.contains("BD") || operationalModules.contains("BT")) {
                try {
                    long lNum = Long.parseLong(specimenNo);
                    lFlag = "B";
                    log.info("SpecimenNo is numeric, setting lFlag to 'B'");
                } catch (Exception e) {
                    lFlag = "U";
                    log.info("SpecimenNo is not numeric, setting lFlag to 'U'");
                }
            } else {
                lFlag = "S";
                log.info("No BD or BT modules found, setting lFlag to 'S'");
            }
            if (lFlag.equals("S")) {
                log.info("Checking for valid order for specimenNo: {} and facilityId: {}", specimenNo, facilityId);

                lValidOrderYn = checkForValidOrder(specimenNo, facilityId);
                if (lValidOrderYn.equals("Y")) {
                    log.info("Valid order found for specimenNo: {}", specimenNo);
                    populateSpecimenDetailsMap = populateSpecimenDetails(facilityId, Long.valueOf(specimenNo), languageId, applicationVersion,workStationNo);
                } else {
                    String errorMessage = ErrorCodes.ERROR_RL7078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7078, languageId);
                    log.error(ErrorCodes.ERROR_RL7078 + errorMessage);
                    throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
                }
            } else if (lFlag.equals("B")) {
                log.info("Checking for valid order for specimenNo: {} and facilityId: {}", specimenNo, facilityId);
                lValidOrderYn = checkForValidOrder(specimenNo, facilityId);
                if (lValidOrderYn.equals("Y")) {
                    log.info("Valid order found for specimenNo: {}", specimenNo);
                    populateSpecimenDetailsMap = populateSpecimenDetails(facilityId, Long.valueOf(specimenNo), languageId, applicationVersion,workStationNo);
                } else {
                    populateScreenUnitsDetailsMap = populateScreenUnitsDetails(YesOrNoValue.YES.getValue(), lFlag, specimenNo, facilityId, languageId, applicationVersion);
                }
            } else if (lFlag.equals("U")) {
                log.info("Handling unknown module, populating screen units details");
                populateScreenUnitsDetailsMap = populateScreenUnitsDetails(YesOrNoValue.YES.getValue(), lFlag, specimenNo, facilityId, languageId, applicationVersion);
            }
        } else {
            log.warn("SpecimenNo is null, skipping validation and processing.");
        }
        populateSpecimenDetailsMap.putAll(populateScreenUnitsDetailsMap);
        log.info("Returning specimen details map");
        return populateSpecimenDetailsMap;
    }




    public Map<String, Object> populateSpecimenDetailsExternal(String facilityId, Long specimenNo, String languageId, String applicationVersion) throws IOException, InterruptedException {
        log.info("Entering populateSpecimenDetailsForRequest with Facility ID: {}, Specimen No: {}, Language ID: {}, Application Version: {}",
            facilityId, specimenNo, languageId, applicationVersion);

        Map<String, Object> orderDataMap = new HashMap<>();
        final String DEFAULT_NULL = "null";

        // Fetch request header
        Optional<RequestHeader> requestHeaderOpt = rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId);
        RequestHeader requestHeader = requestHeaderOpt.orElseThrow(() -> new NoSuchElementException("RequestHeader not found for Specimen No: " + specimenNo));

        String orderId = requestHeader.getOrderId();
        Map<String, Object> departmentDetails = checkAndChangeDepartment(specimenNo);

        String orderTypeCode = departmentDetails.get("orderTypeCode").toString();
        String sectionCode = departmentDetails.get("sectionCode").toString();
        String performSiteCode = requestHeader.getPerformSiteCode();

        List<Map<String, Object>> orderTests = populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId);
        Map<String, Object> orderCommentMap = getOrderComments(orderId, orderTypeCode, sectionCode);

        String specimenCollectDateTime = Optional.ofNullable(requestHeader.getSpecColltdDateTime()).map(Object::toString).orElse(null);

        // Populate order details
        orderDataMap.put("orderId", orderId);
        orderDataMap.put("episodeNo", Optional.ofNullable(requestHeader.getEpisodeNo()).orElse(null));
        orderDataMap.put("specimenNo", Optional.ofNullable(requestHeader.getSpecimenNo()).orElse(null));
        orderDataMap.put("tfrVisitNo", Optional.ofNullable(requestHeader.getTfrVisitNo()).orElse(null));
        orderDataMap.put("consultantCode", Optional.ofNullable(requestHeader.getConsultantCode()).orElse(null));
        orderDataMap.put("orderingFacilityId", facilityId);
        orderDataMap.put("collectionDateTime", convertToLocaleDate(specimenCollectDateTime, languageId));
        orderDataMap.put("patientClass", Optional.ofNullable(requestHeader.getPatientClass()).orElse(DEFAULT_NULL));
        orderDataMap.put("urgencyIndr", requestHeader.getUrgentIndicator());
        orderDataMap.put("sourceCode", Optional.ofNullable(requestHeader.getSourceCode()).orElse(DEFAULT_NULL));
        orderDataMap.put("sourceTypeShort", Optional.ofNullable(requestHeader.getSourceType()).orElse(DEFAULT_NULL));
        orderDataMap.put("episodeTypeShort", Optional.ofNullable(requestHeader.getEpisodeType()).orElse(DEFAULT_NULL));
        orderDataMap.put("episodeType", EpisodeType.getDescriptionByCode(requestHeader.getPatientClass()));

        // API Calls
        orderDataMap.putAll(fetchConsultingDescription(facilityId, requestHeader.getConsultantCode(), languageId, requestHeader.getEpisodeType()));
        orderDataMap.put("orderingFacilityName", fetchFacilityName(facilityId));
        orderDataMap.put("specTypeDesc", fetchSpecimenDescription(requestHeader.getSpecimenTypeCode(), languageId));
        orderDataMap.put("performSiteDesc", fetchPerformSiteDescription(facilityId, performSiteCode, languageId));
        orderDataMap.putAll(getSourceDescription(requestHeader.getSourceType(), requestHeader.getSourceCode(), requestHeader.getEpisodeType(), languageId, facilityId));
        orderDataMap.putAll(fetchPatientDetails(requestHeader.getPatientId(), languageId, requestHeader.getEpisodeType()));
        orderDataMap.putAll(populateClinicalHistory(requestHeader.getPatientId(), specimenNo, facilityId, languageId, sectionCode));

        // Calculate total days
        orderDataMap.put("totDays", calculateTotalDays(orderId, orderTypeCode, requestHeader.getSpecRegdDateTime()));

        orderDataMap.put("orderTests", orderTests);
        orderDataMap.putAll(orderCommentMap);
        orderDataMap.putAll(departmentDetails);

        Map<String, Object> requestSlipData = enableDisableRequestSlip(facilityId, sectionCode);
        orderDataMap.put("enabled", requestSlipData.get("enabled"));
        orderDataMap.put("printRequestSlip", requestSlipData.get("printRequestSlip"));

        log.debug("Successfully populated specimen details for Specimen No: {}", specimenNo);
        return orderDataMap;
    }

    // Extracted methods for API calls and calculations
     Map<String, Object> fetchConsultingDescription(String facilityId, String consultantCode, String languageId, String episodeType) throws IOException, InterruptedException {
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
            .pathSegment("api", "patient", "consult-description", facilityId, consultantCode, languageId, episodeType)
            .toUriString();
        return objectMapper.readValue(apiService.makeApiCallForGet(url).body(), Map.class);
    }

     String fetchFacilityName(String facilityId) throws IOException, InterruptedException {
        String url = apiEndpoints.getFacility() + "api/facility/facility-name/" + facilityId;
        return apiService.makeApiCallForGet(url).body();
    }

     String fetchSpecimenDescription(String specType, String languageId) throws IOException, InterruptedException {
        if (specType == null) return "null";
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
            .pathSegment("api", "registration", "getSpecimenDescription", specType, languageId)
            .toUriString();
        return apiService.makeApiCallForGet(url).body();
    }

     String fetchPerformSiteDescription(String facilityId, String performSiteCode, String languageId) throws IOException, InterruptedException {
        if (performSiteCode == null) return null;
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
            .pathSegment("api", "facility", "getPerformSiteDesc", facilityId, performSiteCode, languageId)
            .toUriString();
        return apiService.makeApiCallForGet(url).body();
    }

     Map<String, Object> fetchPatientDetails(String patientId, String languageId, String episodeType) throws IOException, InterruptedException {
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
            .pathSegment("api", "patient", "get-patient-details")
            .queryParam("patientId", patientId)
            .queryParam("languageId", languageId)
            .queryParam("episodeType", episodeType)
            .toUriString();
        return objectMapper.readValue(apiService.makeApiCallForGet(url).body(), Map.class);
    }

     int calculateTotalDays(String orderId, String orderTypeCode, Date specRegdDateTime) {
        if (!ObjectUtils.isEmpty(orderId)) {
            String orderDateTime = orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode);
            return rlGetDayInYear(orderDateTime, true);
        } else if (specRegdDateTime != null) {
            return rlGetDayInYear(specRegdDateTime.toString(), false);
        }
        return 0;
    }

    /*
    Procedure: GET_OPERATIONAL_MODULES
     */
    private String getOperationalModules(String facilityId) {
        return operationalModulesRepository.getOperationalModulesProcedure(facilityId);
    }

    /*
    Procedure: CHECK_FOR_VALID_ORDER
     */
     String checkForValidOrder(String specimenNo, String facilityId) {
        log.debug("Checking Valid Order with specimenNo: {}, facilityId: {}", specimenNo, facilityId);
        String vOrderIdPkg = orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId);
        return vOrderIdPkg != null ? "Y" : "N";
    }

    /**
     *
     * Procedure: POPULATE_SCREEN_UNITS_DETAILS
     * Populates screen unit details based on specimen and facility information.
     *
     * @param oCalledFrSpecLogonScrnYn Indicator whether the function is called from a specific login screen.
     * @param iSpecUnitFlag Flag indicating specimen unit details.
     * @param specimenNo The specimen number.
     * @param facilityId The facility ID.
     * @param languageId The language ID for localization.
     * @param applicationVersion The application version for validation.
     * @return A map containing screen unit details, including validation indicators and alerts.
     * @throws IOException If an I/O exception occurs.
     * @throws InterruptedException If the thread is interrupted.
     * @throws BusinessException If a validation error occurs related to department changes.
     */
     Map<String, Object> populateScreenUnitsDetails(String oCalledFrSpecLogonScrnYn, String iSpecUnitFlag, String specimenNo, String facilityId, String languageId, String applicationVersion) throws IOException, InterruptedException {
        String lValidUnitPkg = null;
        int lSectionCountPkg = 0;
        String vBdBtIndicator = null;
        String ndUnitSectionCode = "B"; //TODO : Need to find this value
        String orderId = null;
        String episodeType = "X";
        Map<String, Object> populateScreenUnitsDetailsMap = new HashMap<>();
        Map<String, Object> populateSectionForSelectionMap = new HashMap<>();
        if(orderId == null && Arrays.asList(Variables.VAR_X, Variables.VAR_I, Variables.VAR_O).contains(episodeType)){
            if(YesOrNoValue.NO.getValue().equals(oCalledFrSpecLogonScrnYn)){
                lValidUnitPkg = YesOrNoValue.YES.getValue();
                lSectionCountPkg = 1;
            }
            else {
                Map<String, String> checkGetValidUnitDetailsMap = checkGetValidUnitDetails(specimenNo, facilityId);
                lValidUnitPkg = checkGetValidUnitDetailsMap.get("lValidUnitPkg");
                vBdBtIndicator = checkGetValidUnitDetailsMap.get("vBdBtIndicator");
                String globalLkProductCode = checkGetValidUnitDetailsMap.get("globalLkProductCode");
                if(lSectionCountPkg == 0){
                    populateSectionForSelectionMap = populateSectionForSelection(iSpecUnitFlag, specimenNo, facilityId, vBdBtIndicator, globalLkProductCode, languageId);
                    lSectionCountPkg = populateSectionForSelectionMap.get("lSectionCountPkg") != null ? Integer.parseInt(populateSectionForSelectionMap.get("lSectionCountPkg").toString()) : 0;
                    if(lSectionCountPkg == 1){
                        if(ndUnitSectionCode != null){
                            checkAndChangeDepartment(Long.valueOf(specimenNo));
                            lSectionCountPkg = 1;
                        } else {
                            String errorMessage = ErrorCodes.ERROR_RL7073  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7073, languageId);
                            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
                        }
                    }
                } else if (lSectionCountPkg == 1) {
                    checkAndChangeDepartment(Long.valueOf(specimenNo));
                    if(ndUnitSectionCode == null){
                        String errorMessage = ErrorCodes.ERROR_RL7073  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7073, languageId);
                        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
                    }
                } else if (lSectionCountPkg > 1) {
                    if(ndUnitSectionCode != null){
                        checkAndChangeDepartment(Long.valueOf(specimenNo));
                        lSectionCountPkg = 1;
                    }
                    else{
                        String errorMessage = ErrorCodes.ERROR_RL7073  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7073, languageId);
                        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
                    }
                }
            }
            if(lSectionCountPkg == 1){
                validationForPatientId(applicationVersion, languageId, specimenNo, facilityId);
            }
        }
        populateScreenUnitsDetailsMap.put("vBdBtIndicator", vBdBtIndicator);
        populateScreenUnitsDetailsMap.put("alert", populateSectionForSelectionMap.get("alert"));
        return populateScreenUnitsDetailsMap;
    }


    /**
     * Procedure : Check_Get_Valid_Unit_Details
     * Populates screen unit details based on the given parameters.
     *
     * @param specimenNo The specimen number.
     * @param facilityId The facility ID.
     * @return A map containing screen unit details.
     */
     Map<String, String> checkGetValidUnitDetails(String specimenNo, String facilityId){
        String vBdBtIndicator = null;
        String globalLkUnitNo = null;
        String lValidUnitPkg = null;
        String globalLkSourceCode = null;
        String globalLkConsultantCode = null;
        String globalLkProductCode = null;
        List<RlScreenUnitsOutstand> unitsOutstandsList = rlScreenUnitsOutstandRepository.findByUnitNoAndFacilityId(specimenNo, facilityId);
        for(RlScreenUnitsOutstand outStandValue : unitsOutstandsList){
            globalLkProductCode = outStandValue.getId().getProductCode();
            globalLkUnitNo = outStandValue.getId().getUnitNo();
            vBdBtIndicator = outStandValue.getBtBdIndicator();
            if(Variables.VAR_BT.equals(outStandValue.getBtBdIndicator())){
                BtParamDTO sourceAndConsultantCode = btParamRepository.findSourceAndConsultantCode();
                globalLkSourceCode = sourceAndConsultantCode.getSourceCode();
                globalLkConsultantCode = sourceAndConsultantCode.getConsultantCode();
            }
            else if(Variables.VAR_BD.equals(outStandValue.getBtBdIndicator())) {
                BdParamDTO defaultConsultantAndSourceCode = bdParamRepository.findDefaultConsultantAndSourceCode();
                globalLkSourceCode = defaultConsultantAndSourceCode.getDefaultSourceCode();
                globalLkConsultantCode = defaultConsultantAndSourceCode.getDefaultConsultantCode();
            }
            break;
        }
        if(globalLkUnitNo != null){
            lValidUnitPkg = YesOrNoValue.YES.getValue();
        }
        else{
            lValidUnitPkg = YesOrNoValue.NO.getValue();
        }
        Map<String, String> checkGetValidUnitDetailsMap = new HashMap<>();
        checkGetValidUnitDetailsMap.put("vBdBtIndicator", vBdBtIndicator);
        checkGetValidUnitDetailsMap.put("globalLkUnitNo", globalLkUnitNo);
        checkGetValidUnitDetailsMap.put("lValidUnitPkg", lValidUnitPkg);
        checkGetValidUnitDetailsMap.put("globalLkSourceCode", globalLkSourceCode);
        checkGetValidUnitDetailsMap.put("globalLkConsultantCode",globalLkConsultantCode);
        checkGetValidUnitDetailsMap.put("globalLkProductCode",globalLkProductCode);
        return checkGetValidUnitDetailsMap;
    }


     List<Map<String, Object>> keyNextItemOrderId(String orderId, String orderTypeCode, String sectionCode, String languageId, String facilityId, String applicationVersion, Boolean ack) throws IOException, InterruptedException {
        log.info("Starting keyNextItemOrderId with orderId: {}, orderTypeCode: {}, sectionCode: {}, languageId: {}",
            orderId, orderTypeCode, sectionCode, languageId);
        String vOrderStatusType = "10";
        String vOrderStatusCode = null;
        String vValidYn = null;
        vValidYn = checkOrderStatusCode(vOrderStatusType, vOrderStatusCode, vValidYn);
        if (vValidYn.equals("N")) {
            String errorMessage = ErrorCodes.ERROR_RL3244 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
            log.error(ErrorCodes.ERROR_RL3244 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        log.info("Successfully Forwarding to populate order tests for orderId: {}", orderId);
        return populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    }

    /**
     * Populates the clinical history for a given patient and specimen by retrieving previous specimen details,
     * registered date, and other clinical history information.
     *
     * Referred Procedure : POPULATE_CLINICAL_HISTORY
     *
     * @param patientId   the ID of the patient
     * @param specimenId  the ID of the current specimen
     * @param facilityId  the ID of the operating facility
     * @param languageId  the ID of the language for localization
     * @param sectionCode the section code for clinical text categorization
     * @return a map containing clinical history details, including previous specimen ID and registered date
     */
    public Map<String, Object> populateClinicalHistory(String patientId, Long specimenId, String facilityId, String languageId, String sectionCode) {
        List<String> specimenIdLists = clinicalRecordRepository.populateClinicalHistory(patientId, specimenId, facilityId);
        Map<String, Object> clinicalMap = new HashMap<>();
        String specimenRegisteredDate = null;
        if (!specimenIdLists.isEmpty()) {
            String previousSpecimen = specimenIdLists.get(0); //last specimen
            log.debug("Found previous specimen: {}", previousSpecimen);
            Date specRegdDateTime = rlRequestHeaderRepository
                    .findSpecRegdDateTimeBySpecimenNoAndFacilityId(previousSpecimen, facilityId);
            specimenRegisteredDate = specRegdDateTime != null ? convertToLocaleDate(specRegdDateTime.toString(), languageId) : null;
            List<Map<String, Object>> clinicalHistoryMap = getOrderClinicalHistory(Long.parseLong(previousSpecimen),
                    patientId, languageId, sectionCode);
            clinicalMap.put("previousSpecimenId", previousSpecimen);
            clinicalMap.put("registeredDate", specimenRegisteredDate);
            clinicalMap.put("comments", clinicalHistoryMap);
            log.debug("Successfully populated clinical history for previousSpecimen: {}", previousSpecimen);

        } else {
            log.info("No previous specimen IDs found for patientId: {} and specimenId: {}", patientId, specimenId);
        }
        return clinicalMap;
    }

    /**
     * Retrieves a paginated list of orders based on encounter details.
     *
     * @param patientId           the ID of the patient
     * @param facilityId          the ID of the facility
     * @param regPossBeforeCollYn registration possible before collection (Yes/No)
     * @param regPossBeforeDispYn registration possible before dispatch (Yes/No)
     * @param applicationVersion  the application version
     * @param orderTypeCode       the type of the order
     * @param pageable            the pagination details
     * @return a list of maps containing order details
     */
    public Map<String, Object> getOrderListByEncounter(
        String patientId,
        String facilityId,
        String regPossBeforeCollYn,
        String regPossBeforeDispYn,
        String applicationVersion,
        String orderTypeCode,
        Pageable pageable
    ) {
        Map<String, Object> responseMap = new HashMap<>();
        List<Map<String, Object>> resultList = new ArrayList<>();

        log.info("Fetching order list for patientId: {}, facilityId: {}, applicationVersion: {}",
            patientId, facilityId, applicationVersion);

        String[] l = new String[4];
        getOrderStatusType(applicationVersion, "REG", l);

        // Fetch paginated list and total count from repository
        Page<OrderHistoryEntity> orderHistoryEntities = orderHistoryRepository.getOrderListByEncounter(
            patientId,
            facilityId,
            regPossBeforeCollYn,
            applicationVersion,
            l[0], l[1], l[2], l[3],
            orderTypeCode,
            pageable
        );

        // Extract total count
        long totalRecords = orderHistoryEntities.getTotalElements();

        // Map each OrderHistoryEntity to Map<String, Object>
        for (OrderHistoryEntity entity : orderHistoryEntities) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("orderId", entity.getOrderId());
            resultMap.put("ordDateTime", entity.getOrdDateTime());
            resultMap.put("patientId", entity.getPatientId());
            resultMap.put("orderingFacilityId", entity.getOrderingFacilityId());
            resultMap.put("doctorName", entity.getOrdPractId());
            resultMap.put("sourceCode", entity.getSourceCode());
            resultMap.put("performSiteCode", entity.getPerformingDeptlocCode());
            resultMap.put("sourceType", entity.getSourceType());
            resultMap.put("patientClass", entity.getPatientClass());
            resultMap.put("episodeId", entity.getEpisodeId());
            resultMap.put("priority", entity.getPriority());
            resultMap.put("orderTypeCode", entity.getOrderTypeCode());
            resultMap.put("specimenNumber", getSpecimenNoByOrderId(entity.getOrderId(), orderTypeCode));

            String urgencyIndicator = switch (entity.getPriority()) {
                case "S" -> "S";
                case "Y" -> "U";
                case "N" -> "R";
                default -> (entity.getPriority());
            };

            resultMap.put("urgencyIndicator", urgencyIndicator);

            resultList.add(resultMap);

        }

        log.info("Successfully fetched {} orders for patientId: {}", resultList.size(), patientId);

        // Add data to response map
        responseMap.put("totalRecords", totalRecords);
        responseMap.put("content", resultList);

        return responseMap;
    }


    private Map<String, Object> filterData(List<Object[]> results) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> paginatedResult = new ArrayList<>();

        results.forEach(record -> {
            Map<String, Object> selectedFields = new HashMap<>();

            selectedFields.put("orderId", record[0]);
            selectedFields.put("patientId", record[2]);
            selectedFields.put("orderingFacilityId", record[14]);
            selectedFields.put("episodeId", record[3]);
            selectedFields.put("sourceType", record[4]);
            selectedFields.put("sourceCode", record[5]);
            selectedFields.put("doctorName", record[9]);
            selectedFields.put("episodeType", record[12]);
            selectedFields.put("performSiteCode", record[8]);
            selectedFields.put("specimenNumber", record[31]);
            selectedFields.put("ordDateTime", record[6]);
            paginatedResult.add(selectedFields);
        });
        response.put("content", paginatedResult);
        return response;
    }

    @Override
    public Map<String, Object> getSpecimenGenerateYn(String facilityId, String sectionCode, String applicationVersion) throws IOException, InterruptedException {
        SpecimenGenerateDTO specimenGenerateYn = rlSectionCtlRepository.getSpecimenGenerateYn(facilityId, sectionCode).get();
        HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndHmcYn = ndHmcYnResponse.body();
        HttpResponse<String> ndSpecimenUniqueInEnterYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndSpecimenUniqueInEnterYn = ndSpecimenUniqueInEnterYnResponse.body();
        String vSpecimenPrintYn;
        String specimenGenerate = specimenGenerateYn.getSpecimenGenerateYn();
        if (applicationVersion.equals("4.1") && ndHmcYn.equals("Y") && ndSpecimenUniqueInEnterYn.equals("Y")) {
            specimenGenerate = sectionCodeRepository.findSpecimenGenerateYn(facilityId, sectionCode);
        }
        if (specimenGenerate.equals("Y")) {
            vSpecimenPrintYn = "Y";
        } else {
            vSpecimenPrintYn = "N";
        }
        return Map.of(
            "specimenGenerateYn", specimenGenerateYn.getSpecimenGenerateYn(),
            "categoryUsedYn", specimenGenerateYn.getCategoryUsedYn(),
            "printReqSlipYn", specimenGenerateYn.getPrintReqSlipYn(),
            "printPrevResultYn", specimenGenerateYn.getPrintPrevResultYn(),
            "autoGenCategoryYn", specimenGenerateYn.getAutoGenCategoryYn(),
            "printSpecLabelAlways", specimenGenerateYn.getPrintSpecLabelAlways(),
            "vSpecimenPrintYn", vSpecimenPrintYn
        );
    }


    @Override
    public String checkIfAccessionExists(String specimenNo) {
        return orOrderLineRepository.findIfAccessionExists(specimenNo);
    }

    @Override
    public Map<String, Object> getOrderTypeCode(String sectionCode) {
        SectionDetail bySectionCode = sectionDetailRepository.findBySectionCode(sectionCode);
        if (bySectionCode == null) {
            throw new ResourceNotFoundException("The provided Section Code {} not Found", sectionCode);
        }
        return new HashMap<>() {{
            put("orderTypeCode", bySectionCode.getOrderTypeCode());
            put("description", bySectionCode.getShortName());
        }};
    }

    @Override
    public String getSectionInd(String sectionCode) {
        try {
            String sectionIndicator = sectionDetailRepository.getSectionIndBySectionCode(sectionCode);
            log.debug("Successfully fetched section indicator for section code {}: {}", sectionCode, sectionIndicator);
            return sectionIndicator;
        } catch (Exception e) {
            // Handle unexpected exceptions with logging and return default value
            log.error("Failed to retrieve section indicator for section code {}. Returning default value 'X'.", sectionCode, e);
            return defaultSectionIndicator;
        }
    }

    @Override
    public List<Map<String, Object>> getListOfSpecimenResults(String facilityId, String sectionCode, String languageId) {
        log.info("Entering getListOfSpecimenResults method with parameters: facilityId={}, sectionCode={}, languageId={}",
            facilityId, sectionCode, languageId);
        List<Map<String, Object>> resultList = new ArrayList<>();
        try {
            List<Object[]> results = rlRequestHeaderRepository.getListOfSpecimenResults(facilityId, sectionCode, languageId);
            if (results == null || results.isEmpty()) {
                log.warn("No specimen results found for facilityId: {}, sectionCode: {}, languageId: {}", facilityId, sectionCode, languageId);
                return resultList;
            }
            resultList = results.stream()
                .map(this::mapRowToResult)
                .collect(Collectors.toList());
            log.debug("Successfully fetched and mapped specimen results for facilityId: {}, sectionCode: {}, languageId: {}",
                facilityId, sectionCode, languageId);
        } catch (Exception e) {
            log.error("Failed to fetch or map specimen results for facilityId: {}, sectionCode: {}, languageId: {}",
                facilityId, sectionCode, languageId, e);
        }
        return resultList;
    }

    private Map<String, Object> mapRowToResult(Object[] row) {
        String[] columns = {
            "specimenNo",
            "specRegdDateTime",
            "patientId",
            "episodeType",
            "sourceCode",
            "urgentIndicator",
            "categoryCode",
            "categoryYear",
            "categoryNumber",
            "longName",
            "sex",
            "unitNo"
        };
        // Map row data to column names
        Map<String, Object> rowMap = new HashMap<>();
        for (int i = 0; i < row.length; i++) {
            if (i < columns.length) {
                rowMap.put(columns[i], row[i]);
            }
        }
        return rowMap;
    }

    @Override
    public Map<String, Object> formInitForInvestigation(String specimenNo, String facilityId, String languageId, String applicationVersion, Boolean ack) throws IOException, InterruptedException {
        log.info("Entering into formInit() Method");
        String calledFromSpecimenNoOrClose = "ND_SPECIMEN_NO";
        Map<String, Object> specimenUnitLogonValidationMap = specimenUnitLogonValidationForInvestigation(specimenNo, facilityId, calledFromSpecimenNoOrClose, languageId, applicationVersion, ack);
        log.debug("Specimen unit logon validation map retrieved successfully: {}", specimenUnitLogonValidationMap);
        String date = getCurrentDate("en", "dd/MM/yyyy HH:mm");
        log.debug("Current date retrieved: {}", date);
        log.info("Exiting formInit() with result: {}", specimenUnitLogonValidationMap);
        return specimenUnitLogonValidationMap;
    }

     Map<String, Object> specimenUnitLogonValidationForInvestigation(String specimenNo, String facilityId, String calledFromSpecimenNoOrClose, String languageId, String applicationVersion, Boolean ack) throws IOException, InterruptedException {
        log.info("Starting specimenUnitLogonValidation with specimenNo: {}, facilityId: {}, languageId: {}, applicationVersion: {}", specimenNo, facilityId, languageId, applicationVersion);
        String lFlag;
        String lValidOrderYn = null;
        Map<String, Object> populateSpecimenDetailsMap = new HashMap<>();
        if (specimenNo != null && !specimenNo.matches("\\d+")) {
            String errorMessage = ErrorCodes.ERROR_RL7056 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7056, languageId);
            log.error(ErrorCodes.ERROR_RL7056 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if (specimenNo != null && specimenNo.length() != 10) {
            String errorMessage = ErrorCodes.ERROR_RL7297 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7297, languageId);
            log.error(ErrorCodes.ERROR_RL7297 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        if (specimenNo != null) {
            log.info("Validating operational modules for facilityId: {}", facilityId);
            String operationalModules = getOperationalModules(facilityId);
            if (operationalModules.contains("BD") || operationalModules.contains("BT")) {
                try {
                    int number = Integer.parseInt(specimenNo);
                    lFlag = "B";
                    log.info("SpecimenNo is numeric, setting lFlag to 'B'");
                } catch (Exception e) {
                    lFlag = "U";
                    log.info("SpecimenNo is not numeric, setting lFlag to 'U'");
                }
            } else {
                lFlag = "S";
                log.info("No BD or BT modules found, setting lFlag to 'S'");
            }
            if (lFlag.equals("S")) {
                log.info("Checking for valid order for specimenNo: {} and facilityId: {}", specimenNo, facilityId);
                lValidOrderYn = checkForValidOrder(specimenNo, facilityId);
                if (lValidOrderYn.equals("Y")) {
                    log.info("Valid order found for specimenNo: {}", specimenNo);
                    populateSpecimenDetailsMap = populateSpecimenDetailsForInvestigation(facilityId, Long.valueOf(specimenNo), languageId, applicationVersion, ack);
                } else {
                    String errorMessage = ErrorCodes.ERROR_RL7078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7078, languageId);
                    log.error(ErrorCodes.ERROR_RL7078 + errorMessage);
                    throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
                }
            } else if (lFlag.equals("B")) {
                log.info("Checking for valid order for specimenNo: {} and facilityId: {}", specimenNo, facilityId);
                lValidOrderYn = checkForValidOrder(specimenNo, facilityId);
                if (lValidOrderYn.equals("Y")) {
                    log.info("Valid order found for specimenNo: {}", specimenNo);
                    populateSpecimenDetailsMap = populateSpecimenDetailsForInvestigation(facilityId, Long.valueOf(specimenNo), languageId, applicationVersion, ack);
                } else {
                    populateScreenUnitsDetails(YesOrNoValue.YES.getValue(), lFlag, specimenNo, facilityId, languageId, applicationVersion);
                }
            } else if (lFlag.equals("U")) {
                log.info("Handling unknown module, populating screen units details");
                populateScreenUnitsDetails(YesOrNoValue.YES.getValue(), lFlag, specimenNo, facilityId, languageId, applicationVersion);
            }
        } else {
            log.warn("SpecimenNo is null, skipping validation and processing.");
        }
        log.info("Returning specimen details map");
        return populateSpecimenDetailsMap;
    }

    @Override
    public Map<String, Object> populateSpecimenDetailsForInvestigation(String facilityId, Long specimenNo, String languageId, String applicationVersion, Boolean ack) throws IOException, InterruptedException {
        log.info("Entering populateSpecimenDetails with Facility ID: {}, Specimen No: {}, Language ID: {}, Application Version: {}",
            facilityId, specimenNo, languageId, applicationVersion);
        Map<String, Object> orderDataMap = new HashMap<>();
        String vStat = null;
        String lErrorText = null;
        String orderExistsYn = null;
        log.debug("Making API call to fetch facility data for Facility ID: {}", facilityId);
        String facilityUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility() + "api/facility/{facilityId}")
            .buildAndExpand(facilityId).toUriString();

        HttpResponse<String> response = apiService.makeApiCallForGet(facilityUrl);
        Map<String, Object> paramForFacilityMap = objectMapper.readValue(response.body(), Map.class);

        Optional<String> orderIdOptional = orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString());
        String vStatValue = checkSpecimenRegistered(specimenNo.toString(), facilityId, vStat);
        if (!ack) {
            String lErrorTextValue = null;
            if (vStatValue.equals("Y")) {
                lErrorTextValue = orderRegisteredYn(facilityId, null, null, 1, specimenNo, lErrorText);
            }
            if (lErrorTextValue != null) {
                String errorMessage = getErrorMessageByErrorCode(lErrorTextValue, languageId);
                log.error(lErrorTextValue + errorMessage);
                throw new ErrorCodeException(lErrorTextValue, errorMessage);
            }
        }
        String orderId = orderIdOptional.get();
        Map<String, Object> checkAndChangeDepartment = checkAndChangeDepartment(specimenNo);
        String orderTypeCode = checkAndChangeDepartment.get("orderTypeCode").toString();
        Map<String, Object> orderDetaillMap = getOrderDetailsForInvestigation(paramForFacilityMap, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, orderExistsYn, ack);
        orderDetaillMap.put("vStat", vStatValue);
        if (orderDetaillMap.isEmpty()) {
            String errorMessage = ErrorCodes.ERROR_RL7297 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7297, languageId);
            log.error(ErrorCodes.ERROR_RL7297 + errorMessage);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        String sectionCode = checkAndChangeDepartment.get("sectionCode").toString();

        Object patientId = orderDetaillMap.get("patientId");
        Map<String, Object> orderClinicalHistory = populateClinicalHistoryForInvestigation(patientId.toString(), specimenNo, facilityId, languageId, sectionCode);
        orderDataMap.putAll(orderDetaillMap);
        orderDataMap.putAll(orderClinicalHistory);
        orderDataMap.putAll(checkAndChangeDepartment);
        log.info("Successfully populated specimen details for Specimen No: {}", specimenNo);
        return orderDataMap;
    }

    @Override
    public Map<String, Object> getOrderDetailsForInvestigation(Map<String, Object> paramForFacility, Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, String orderExistsYn, Boolean ack) {
        log.info("Fetching order details for Order ID: {}", orderId);
        OrderHistoryEntity orderHistoryData = null;
        OrderLineHistoryEntity orderLineHistory = null;
        OrOrderLineLb orderLine = null;
        orderExistsYn = "Y";
        Map<String, Object> orderDetailsMap = new HashMap<>();
        String[] l = new String[4];
        String regossibleBeforeDispYn = paramForFacility.get("regossibleBeforeDispYn") == null ? "N" : paramForFacility.get("regossibleBeforeDispYn").toString();
        String regPossibleBeforeCollYn = paramForFacility.get("regPossibleBeforeCollYn") == null ? "N" : paramForFacility.get("regPossibleBeforeCollYn").toString();
        getOrderStatusType(applicationVersion, "REG", l);
        if (ack) {
            orderHistoryData = orderHistoryService.findOrderHistoryAck(orderId, orderTypeCode, applicationVersion, regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLineHistory = orderLineHistoryService.findByOrderIdAck(orderId, orderTypeCode, applicationVersion, regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLine = orOrderLineLbService.findByOrderIdAck(orderId, orderTypeCode, applicationVersion, regPossibleBeforeCollYn, regossibleBeforeDispYn);
        } else {
            orderHistoryData = orderHistoryService.findOrderHistory(orderId, orderTypeCode, applicationVersion, l[0], l[1], l[2], l[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLineHistory = orderLineHistoryService.findByOrderId(orderId, orderTypeCode, applicationVersion, l[0], l[1], l[2], l[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLine = orOrderLineLbService.findByOrderId(orderId, orderTypeCode, applicationVersion, l[0], l[1], l[2], l[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
        }
        if (orderHistoryData == null || orderLineHistory == null || orderLine == null) {
            log.warn("Order not found or incomplete data for Order ID: {}", orderId);
            orderExistsYn = "N";
            orderExistsYn = checkOrderCancelled(orderId, orderExistsYn, l);
            if (!"C".equals(orderExistsYn)) {
                orderExistsYn = checkOrderRegistered(orderId, orderExistsYn, l);
                if ("R".equals(orderExistsYn)) {
                    orderExistsYn = "R";
                }
            } else {
                orderExistsYn = "C";
            }
        } else {
            orderDetailsMap.put("orderId", orderId);
            orderDetailsMap.put("episodeNo", orderHistoryData.getEpisodeId() != null ? orderHistoryData.getEpisodeId() : "null");
            orderDetailsMap.put("patientId", orderHistoryData.getPatientId() != null ? orderHistoryData.getPatientId() : "null");
            orderDetailsMap.put("tfrVisitNo", orderHistoryData.getEpisodeVisitNum() != null ? orderHistoryData.getEpisodeVisitNum() : "null");
            orderDetailsMap.put("consultantCode", orderHistoryData.getOrdPractId() != null ? orderHistoryData.getOrdPractId() : "null");
            orderDetailsMap.put("sourceCode", orderHistoryData.getSourceCode() != null ? orderHistoryData.getSourceCode() : "null");
            String sourceType = SourceType.fromValue(orderHistoryData.getSourceType());
            orderDetailsMap.put("specType", orderLine.getSpecimenType());
            String urgencyIndr = UrgencyIndicator.fromValue(orderLineHistory.getPriority());
            orderDetailsMap.put("urgencyIndr", urgencyIndr);
            orderDetailsMap.put("specimenNo", orderLineHistory.getAccessionNum());
            orderDetailsMap.put("orderingFacilityId",
                orderHistoryData.getOrderingFacilityId() != null ? orderHistoryData.getOrderingFacilityId() : orderHistoryData.getPerformingFacilityId()
            );
            String specimenCollectDateTime = Optional.ofNullable(orderLine.getSpecimenCollectDateTime()).map(Object::toString).orElse(null);
            orderDetailsMap.put("performSiteCode", orderHistoryData.getPerformingDeptlocCode());
            orderDetailsMap.put("patientClass", orderHistoryData.getPatientClass());
            orderDetailsMap.put("startDateTime", orderLineHistory.getStartDateTime());
            orderDetailsMap.put("orderStatus", orderHistoryData.getOrderStatus());
            orderDetailsMap.put("sourceCode", orderHistoryData.getSourceCode());
            orderDetailsMap.put("sourceTypeShort", sourceType);
            orderDetailsMap.put("sourceType", populateFromSMListItemLang("RL_SPEC_REG", languageId, sourceType, "SOURCE_TYPE"));
            orderDetailsMap.put("orderExistsYn", orderExistsYn);
            log.info("Order details populated for Order ID: {}", orderId);
        }
        return orderDetailsMap;
    }

     Map<String, Object> populateClinicalHistoryForInvestigation(String patientId, Long specimenId, String facilityId, String languageId, String sectionCode) {
        List<String> specimenIdLists = clinicalRecordRepository.populateClinicalHistory(patientId, specimenId, facilityId);
        Map<String, Object> clinicalMap = new HashMap<>();
        if (!specimenIdLists.isEmpty()) {
            String previousSpecimen = specimenIdLists.get(0); //last specimen
            log.debug("Found previous specimen: {}", previousSpecimen);
            Date specRegdDateTime = rlRequestHeaderRepository.findSpecRegdDateTimeBySpecimenNoAndFacilityId(previousSpecimen, facilityId);
            Map<String, Object> result = rlRequestHeaderRepository.findAssignToBySpecimenNoAndFacilityId(previousSpecimen, facilityId);

            String specimenRegisteredDate = convertToLocaleDate(specRegdDateTime.toString(), languageId);
            clinicalMap.put("registeredDate", specimenRegisteredDate);
            clinicalMap.put("assignTo", result.get("assignTo"));
            clinicalMap.put("categoryNumber", result.get("categoryNumber"));
            log.debug("Successfully populated clinical history for previousSpecimen: {}", previousSpecimen);
        } else {
            log.info("No previous specimen IDs found for patientId: {} and specimenId: {}", patientId, specimenId);
        }
        return clinicalMap;
    }

    @Override
    public Map<String, Object> validateOrderIdInvestigation(String facilityId, Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, Boolean ack) throws IOException, InterruptedException {
        Map<String, Object> validateOrderMap = new HashMap<>();
        String orderExistsYn = null;
        String vValidYn = null;
        String orderExistN = "N";
        String orderExistC = "C";
        String orderExistR = "R";
        log.debug("Fetching facility data for facilityId: {}", facilityId);
        String facilityUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility() + "api/facility/{facilityId}")
            .buildAndExpand(facilityId)
            .toUriString();
        HttpResponse<String> paramForFacilityResponse = apiService.makeApiCallForGet(facilityUrl);
        Map<String, Object> paramForFacilityMap = objectMapper.readValue(paramForFacilityResponse.body(), Map.class);

        log.debug("Fetching order details for orderId: {}, specimenNo: {}", orderId, specimenNo);
        Map<String, Object> orderDetaillMap = getOrderDetails(paramForFacilityMap, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, orderExistsYn);
        orderExistsYn = orderDetaillMap.get("orderExistsYn").toString();
        validateOrderMap.putAll(orderDetaillMap);
        Object performSiteCodeOrderDetailMap = orderDetaillMap.get("performSiteCode");
        if (performSiteCodeOrderDetailMap != null) {
            String getPerformSiteDescUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getFacility()
                    + "api/facility/getPerformSiteDesc/{facilityId}/{performSiteCode}/{languageId}")
                .buildAndExpand(facilityId, orderDetaillMap.get("performSiteCode").toString(), languageId)
                .toUriString();
            HttpResponse<String> getPerformSiteDescResponse = apiService.makeApiCallForGet(getPerformSiteDescUrl);
            String performSiteDesc = getPerformSiteDescResponse.body();
            validateOrderMap.put("performSiteDesc", performSiteDesc);
        }
        log.info("Validating order existence for orderExistsYn: {}", orderExistsYn);
        String constraintFacilityUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility() + "api/facility/{facilityId}")
            .buildAndExpand(facilityId)
            .toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(constraintFacilityUrl);
        Map<String, Object> regPossBeforeCollYnValue = objectMapper.readValue(response.body(), Map.class);

        String regPossBeforeCollYn = regPossBeforeCollYnValue.get("regPossibleBeforeCollYn") == null ? orderExistN : regPossBeforeCollYnValue.get("regPossibleBeforeCollYn").toString();
        String orderStatus = Objects.toString(orderDetaillMap.get("orderStatus"), "xx");
        if (orderExistC.equals(orderExistsYn)) {
            String errorMessage = ErrorCodes.ERROR_RL7039 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7039, languageId);
            log.error(ErrorCodes.ERROR_RL7039 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);

        } else if (orderExistN.equals(orderExistsYn)) {
            String lErrorText = null;
            String vStatInd = null;
            orderRegisteredYn(facilityId, orderId, orderTypeCode, 1, null, lErrorText);
            if (lErrorText != null) {
                log.error("Error in order registration: {}", lErrorText);
            }
        } else if (orderExistR.equals(orderExistsYn)) {
            String errorMessage = ErrorCodes.ERROR_RL7083 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7083, languageId);
            log.error(ErrorCodes.ERROR_RL7083 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if ((orderExistN.equals(regPossBeforeCollYn)) && (orderDetaillMap.get("collectionDateTime") == null)) {
            String errorMessage = ErrorCodes.ERROR_RL7040 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040, languageId);
            log.error(ErrorCodes.ERROR_RL7040 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if (orderDetaillMap.containsKey("startDateTime")) {
            Timestamp timestamp = (Timestamp) orderDetaillMap.get("startDateTime");
            LocalDateTime startDateTime = timestamp.toLocalDateTime();
            LocalDateTime tomorrow = LocalDate.now().plusDays(1).atStartOfDay();
            log.info("startDateTime : {},tomorrow Date :{}", startDateTime, tomorrow);
            if (startDateTime.isAfter(tomorrow)) {
                String errorMessage = ErrorCodes.ERROR_RL7041 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, languageId);
                log.error(ErrorCodes.ERROR_RL7041 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        } else {
            String vStatusType = null;
            vValidYn = checkOrderStatusType(orderStatus, vStatusType, vValidYn);
            if (vValidYn.equals(orderExistN)) {
                String errorMessage = ErrorCodes.ERROR_RL3244 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
                log.error(ErrorCodes.ERROR_RL3244 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        }

        // Fetch patient details via API using patientId from order details
        //procedure : fetch_in_out_patient_dtl
        log.debug("Fetching patient details for patientId: {}", orderDetaillMap.get("patientId"));
        String patientId = String.valueOf(orderDetaillMap.get("patientId"));
        String patientClass = String.valueOf(orderDetaillMap.get("patientClass"));
        String consultantCode = String.valueOf(orderDetaillMap.get("consultantCode"));
        String patientDetailUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient()
                + "api/patient/patient-details/{patientId}/{patientClass}/{orderId}/{facilityId}/{consultantCode}/{languageId}")
            .buildAndExpand(patientId, patientClass, orderId, facilityId, consultantCode, languageId)
            .toUriString();
        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map<String, Object> patientDetailMap = objectMapper.readValue(patientDetailResponse.body(), Map.class);
        validateOrderMap.putAll(patientDetailMap);

        Map<String, Object> sourceDescMap = getSourceDescMap(orderDetaillMap, patientDetailMap, languageId, facilityId);
        validateOrderMap.putAll(sourceDescMap);

        // procedure used : get_ordered_facility_name
        if (orderId != null) {
            log.debug("Fetching facility name for facilityId: {}", facilityId);
            String facilityNameUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getFacility() + "api/facility/facility-name/{facilityId}")
                .buildAndExpand(facilityId).toUriString();
            HttpResponse<String> operatingFacilityNameResponse = apiService.makeApiCallForGet(facilityNameUrl);
            String operatingFacilityName = operatingFacilityNameResponse.body();
            validateOrderMap.put("orderingFacilityName", operatingFacilityName);
        }

        //procedure used : get_site_desc
        String performSiteCode = Optional.ofNullable(orderDetaillMap.get("performSiteCode")).map(Object::toString).orElse(null);
        log.debug("Checking perform site code: {}", performSiteCode);
        log.debug("Calculating total days for orderId: {}", orderId);
        if (!ObjectUtils.isEmpty(orderId)) {
            String orderDateTime = orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode);
            int rlGetDayInYear = rlGetDayInYear(orderDateTime, true);
            validateOrderMap.put("totDays", rlGetDayInYear);
        } else if (!ObjectUtils.isEmpty(paramForFacilityMap.get("registerDateTime").toString())) {
            int rlGetDayInYear = rlGetDayInYear(paramForFacilityMap.get("registerDateTime").toString(), false);
            validateOrderMap.put("totDays", rlGetDayInYear);
        }
        return validateOrderMap;
    }

    //procedure : GET_SOURCE_DESC
     Map<String, Object> getSourceDescMap(Map<String, Object> orderDetaillMap,
                                                 Map<String, Object> patientDetailMap, String languageId, String facilityId) {
        String sourceType = Optional.ofNullable(orderDetaillMap.get("sourceTypeShort")).map(Object::toString)
            .orElse(null);
        String sourceCode = Optional.ofNullable(orderDetaillMap.get("sourceCode")).map(Object::toString)
            .orElse(null);
        String episodeType = Optional.ofNullable(patientDetailMap.get("episodeTypeShort")).map(Object::toString)
            .orElse(null);

        return getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId);
    }

     String getErrorMessageByErrorCode(String errorCode, String languageId) {
        String errorMessage;
        try {
            errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
        } catch (Exception e) {
            log.error(
                "Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e
            );
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }


    /**
     * Retrieves the clinical history code and description for a specific specimen and patient from the database.
     * <p>
     * This method queries the `clinicalRecordRepository` to fetch clinical comments associated with the provided
     * `specimenNo` and `patientId`. If no clinical history is found, it throws a `NoContentException`. If clinical history
     * is found, it constructs a list of maps containing the clinical text code and description.
     *
     * @param specimenNo The specimen number associated with the request.
     * @param patientId  The ID of the patient.
     * @return A list of maps, each containing a clinical history entry with the following key-value pairs:
     * - "clinicalTextCode": The clinical text code.
     * - "clinicalText": The clinical text description.
     */

    public List<Map<String, Object>> getClinicalHistoryCodeAndDescription(String specimenNo, String patientId) {
        List<Map<String, Object>> clinicalHistoryListMap = new ArrayList<>();
        List<ClinicalTextDto> commentsForPatient = clinicalRecordRepository.getCommentsForPatient(Long.valueOf(specimenNo), patientId);
        log.debug("Fetched {} clinical history records from repository for specimenNo: {}, patientId: {}",
                commentsForPatient.size(), specimenNo, patientId);
        if (commentsForPatient.isEmpty()) {
            log.warn("No clinical history found for specimenNo: {}, patientId: {}", specimenNo, patientId);
            Map<String, Object> clinicalHistoryMap = new HashMap<>();
            clinicalHistoryMap.put("clinicalTextCode", null);
            clinicalHistoryMap.put("clinicalText", null);
            clinicalHistoryListMap.add(clinicalHistoryMap);
            return clinicalHistoryListMap;
        }

        for (ClinicalTextDto clinicalText : commentsForPatient) {
            Map<String, Object> clinicalHistoryMap = new HashMap<>();
            clinicalHistoryMap.put("clinicalTextCode", clinicalText.getClinicalTextCode());
            clinicalHistoryMap.put("clinicalText", clinicalText.getClinicalText());
            clinicalHistoryListMap.add(clinicalHistoryMap);
        }
        log.info("Successfully fetched clinical history for specimenNo: {}, patientId: {}", specimenNo, patientId);
        return clinicalHistoryListMap;
    }

    /**
     * Retrieves the clinical section description for a given section code, clinical text code, and language ID.
     * If no description is found, a default ClinicalDescDTO with null values and "N" for clinical text is returned.
     *
     * @param sectionCode      The code representing the clinical section.
     * @param clinicalTextCode The clinical text code to retrieve the description for.
     * @param languageId       The language ID in which the clinical text should be retrieved.
     * @return A ClinicalDescDTO containing the clinical description details, or a default ClinicalDescDTO if no description is found.
     */

    public ClinicalDescDTO getClinicalSectionDescription(String sectionCode, String clinicalTextCode, String languageId) {
        return clinicalSectionRepository.findByClinicalTextCode(sectionCode, clinicalTextCode, languageId)
            .orElse(new ClinicalDescDTO(null, null, "N"));
    }

    /**
     * Retrieves a list of clinical text codes, their descriptions, and the associated clinical text
     * for a given section code and language ID.
     *
     * @param sectionCode The code representing the clinical section.
     * @param languageId  The language ID for which the clinical text should be retrieved.
     * @return A list of maps, each containing a clinical text code, its description, and the associated clinical text.
     * @throws ResourceNotFoundException if no clinical text codes and descriptions are found for the given section code and language ID.
     */

    public List<Map<String, String>> getClinicalTextCodeDescAndText(String sectionCode, String languageId) {
        log.info("Entering into getClinicalTextCodeDescAndText from Order Service - Section Code: {}, Language ID: {}", sectionCode, languageId);

        List<Object[]> clinicalData = clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId);
        if (clinicalData == null || clinicalData.isEmpty()) {
            log.warn("No Clinical text codes and Descriptions found for Section Code: {}, Language ID: {}", sectionCode, languageId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No clinical text codes and descriptions found for the given section code and language ID.");
        }

        List<Map<String, String>> clinicalTextCodeList = new ArrayList<>();

        for (Object[] formattedData : clinicalData) {
            String clinicalTextCode = (String) formattedData[0];
            String description = (String) formattedData[1];

            ClinicalDescDTO clinicalDesc = getClinicalSectionDescription(sectionCode, clinicalTextCode, languageId);
            String clinicalText = clinicalDesc.getClinicalText();

            Map<String, String> clinicalTextMap = new HashMap<>();
            clinicalTextMap.put("clinicalTextCode", clinicalTextCode);
            clinicalTextMap.put("description", description);
            clinicalTextMap.put("clinicalText", clinicalText);

            clinicalTextCodeList.add(clinicalTextMap);
        }

        log.info("Returning clinical text codes list with size: {}", clinicalTextCodeList.size());
        return clinicalTextCodeList;
    }

    @Override
    public Map<String, Object> getOrderDetailsToInvestionTab(Long specimenNo, String facilityId, String orderId,
                                                             String languageId, String orderTypeCode, String applicationVersion, Boolean ack)
        throws IOException, InterruptedException {
        log.info("Fetching order details for Order ID: {}", orderId);
        OrderHistoryEntity orderHistoryData = null;
        OrderLineHistoryEntity orderLineHistory = null;
        OrOrderLineLb orderLine = null;
        Map<String, Object> orderDetailsMap = new HashMap<>();

        log.debug("Fetching facility data for facilityId: {}", facilityId);
        String facilityUrl = UriComponentsBuilder
            .fromUriString(apiEndpoints.getFacility() + "api/facility/{facilityId}").buildAndExpand(facilityId)
            .toUriString();
        HttpResponse<String> paramForFacilityResponse = apiService.makeApiCallForGet(facilityUrl);
        Map<String, Object> paramForFacilityMap = objectMapper.readValue(paramForFacilityResponse.body(), Map.class);
        String[] l = new String[4];
        String regossibleBeforeDispYn = paramForFacilityMap.get("regossibleBeforeDispYn") == null ? "N"
            : paramForFacilityMap.get("regossibleBeforeDispYn").toString();
        String regPossibleBeforeCollYn = paramForFacilityMap.get("regPossibleBeforeCollYn") == null ? "N"
            : paramForFacilityMap.get("regPossibleBeforeCollYn").toString();
        getOrderStatusType(applicationVersion, "REG", l);
        if (ack) {
            orderHistoryData = orderHistoryService.findOrderHistoryAck(orderId, orderTypeCode, applicationVersion,
                regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLineHistory = orderLineHistoryService.findByOrderIdAck(orderId, orderTypeCode, applicationVersion,
                regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLine = orOrderLineLbService.findByOrderIdAck(orderId, orderTypeCode, applicationVersion,
                regPossibleBeforeCollYn, regossibleBeforeDispYn);
        } else {
            orderHistoryData = orderHistoryService.findOrderHistory(orderId, orderTypeCode, applicationVersion, l[0],
                l[1], l[2], l[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLineHistory = orderLineHistoryService.findByOrderId(orderId, orderTypeCode, applicationVersion, l[0],
                l[1], l[2], l[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
            orderLine = orOrderLineLbService.findByOrderId(orderId, orderTypeCode, applicationVersion, l[0], l[1], l[2],
                l[3], regPossibleBeforeCollYn, regossibleBeforeDispYn);
        }

        if (orderLineHistory != null && orderHistoryData != null && orderHistoryData != null) {
            String urgencyIndr = switch (orderLineHistory.getPriority()) {
                case "S" -> "S";
                case "Y" -> "U";
                case "N" -> "R";
                default -> orderHistoryData.getPriority();
            };
            orderDetailsMap.put("urgencyIndr", urgencyIndr != null ? urgencyIndr : null);
            orderDetailsMap.put("specimenNo", orderLineHistory.getAccessionNum());
            orderDetailsMap.put("orderingFacilityId",
                orderHistoryData.getOrderingFacilityId() != null ? orderHistoryData.getOrderingFacilityId()
                    : orderHistoryData.getPerformingFacilityId());
            String specimenCollectDateTime = Optional.ofNullable(orderLine.getSpecimenCollectDateTime())
                .map(Object::toString).orElse(null);
            orderDetailsMap.put("collectionDateTime", convertToLocaleDate(specimenCollectDateTime, languageId));
            orderDetailsMap.put("performSiteCode",
            orderHistoryData.getPerformingDeptlocCode() != null ? orderHistoryData.getPerformingDeptlocCode() : null);
        } else {
            orderDetailsMap.put("urgencyIndr", null);
            orderDetailsMap.put("performSiteCode", null);
        }

        log.debug("Fetching order details for orderId: {}, specimenNo: {}", orderId, specimenNo);
        String orderExistsYn = null;
        Map<String, Object> orderDetaillMap = getOrderDetails(paramForFacilityMap, specimenNo, orderId, languageId,
            orderTypeCode, applicationVersion, orderExistsYn);
        Object performSiteCodeOrderDetailMap = Optional.ofNullable(orderHistoryData)
            .map(OrderHistoryEntity::getPerformingDeptlocCode)
            .orElse(null);

        if (performSiteCodeOrderDetailMap != null) {
            String getPerformSiteDescUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getFacility()
                    + "api/facility/getPerformSiteDesc/{facilityId}/{performSiteCode}/{languageId}")
                .buildAndExpand(facilityId, orderHistoryData.getPerformingDeptlocCode(), languageId).toUriString();
            HttpResponse<String> getPerformSiteDescResponse = apiService.makeApiCallForGet(getPerformSiteDescUrl);
            String performSiteDesc = getPerformSiteDescResponse.body();
            orderDetailsMap.put("performSiteDesc", performSiteDesc);
        } else {
            orderDetailsMap.put("performSiteDesc", null);
        }
        return orderDetailsMap;
    }

    //GET_SECTION_DESC
    @Override
    public Map<String, Object> getSectionDesc(String sectionCode, String facilityId) throws IOException, InterruptedException {
        SectionDetail bySectionCode = sectionDetailRepository.findBySectionCode(sectionCode);
        String vShortName = bySectionCode.getShortName();
        String vStat = bySectionCode.getStatus();
        int specimenPrefix = bySectionCode.getSpecimenPrefix();
        String sectionInd = bySectionCode.getSectionInd();
        String btSectionCodeUrl = UriComponentsBuilder
            .fromUriString(apiEndpoints.getPatient())
            .pathSegment("api", "patient", "bt-section-code")
            .toUriString();
        HttpResponse<String> btSectionCodeResponse = apiService.makeApiCallForGet(btSectionCodeUrl);
        String btSectionCode = btSectionCodeResponse.body();
        RlSectionCtl byOperatingFacilityIdAndSectionCode = rlSectionCtlRepository.findByOperatingFacilityIdAndSectionCode(facilityId, sectionCode);
        String vReviewResultYn = byOperatingFacilityIdAndSectionCode.getReviewResultYn();
        String vSectionWordYn = byOperatingFacilityIdAndSectionCode.getEditorTextualResultYn();
        String reportEntireSpecYn = byOperatingFacilityIdAndSectionCode.getReportEntireSpecYn();
        Map<String, Object> getSectionCodeMap = new HashMap<>();
        getSectionCodeMap.put("vShortName", vShortName);
        getSectionCodeMap.put("vStat", vStat);
        getSectionCodeMap.put("specimenPrefix", specimenPrefix);
        getSectionCodeMap.put("sectionInd", sectionInd);
        getSectionCodeMap.put("btSectionCode", btSectionCode);
        getSectionCodeMap.put("vReviewResultYn", vReviewResultYn);
        getSectionCodeMap.put("vSectionWordYn", vSectionWordYn);
        getSectionCodeMap.put("reportEntireSpecYn", reportEntireSpecYn);
        return getSectionCodeMap;
    }

    public String getProcessDateYn(String testCode) {
        log.debug("Entering into getProcessDateYn from Order Service - Test Code: {}", testCode);
        final String DATE_FORMAT = "dd-MM-yyyy";
        try {
            String processDateYn = testCodeRepository.findProcessDateYnByTestCode(testCode);


            if (processDateYn == null || processDateYn.equalsIgnoreCase("N")) {
                return null;
            }

            if (processDateYn.equalsIgnoreCase("Y")) {
                LocalDateTime processDate = orderStatusCodeRepository.getServerDate();
                log.debug("Process Date: {}", processDate);
                return processDate != null ? String.valueOf(processDate) : null;
            }

            return "N";

        } catch (Exception e) {
            log.error("Error fetching processDateYn for testCode: {} - {}", testCode, e.getMessage());
            throw new BusinessException("FETCH_ERROR", "Failed to fetch processDateYn for testCode: " + testCode);

        }
    }

    @Override
    public String getSpecimenLockYn(String faclityId, String sectionCode) throws IOException {

        return rlSectionCtlRepository.getSpecimenLockYn(faclityId, sectionCode);
    }

    public Map<String, Object> populateSpecimenDetailsForRequest(String facilityId, Long specimenNo, String languageId, String applicationVersion) throws IOException, InterruptedException {
        log.info("Entering populateSpecimenDetailsForResult with Facility ID: {}, Specimen No: {}, Language ID: {}, Application Version: {}",
            facilityId, specimenNo, languageId, applicationVersion);
        Map<String, Object> orderDataMap = new HashMap<>();
        // TODO: Refactor the API calls
        Optional<RequestHeader> requestHeader = rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId);
        String orderId = requestHeader.get().getOrderId();
        Map<String, Object> checkAndChangeDepartment = checkAndChangeDepartment(specimenNo);
        String orderTypeCode = checkAndChangeDepartment.get("orderTypeCode").toString();
        String performSiteCode = requestHeader.get().getPerformSiteCode();
        String sectionCode = checkAndChangeDepartment.get("sectionCode").toString();
        List<Map<String, Object>> maps;
        maps = populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId);
        Map<String, Object> orderCommentMap = getOrderComments(orderId, orderTypeCode, sectionCode);
        String patientId = requestHeader.get().getPatientId();
        String sourceType = requestHeader.get().getSourceType();
        String specType = requestHeader.get().getSpecimenTypeCode();
        String patientClass = requestHeader.get().getPatientClass();
        String consultantCode = requestHeader.get().getConsultantCode();
        String sourceCode = requestHeader.get().getSourceCode();
        String episodeType = requestHeader.get().getEpisodeType();
        String assignTo = requestHeader.get().getAssignTo();
        String requestCommentCode1 = requestHeader.get().getRequestCommentCode1();
        String requestCommentCode2 = requestHeader.get().getRequestCommentCode2();
        String requestCommentCode3 = requestHeader.get().getRequestCommentCode3();
        String requestCommentDesc1 = requestHeader.get().getRequestCommentDesc1();
        String requestCommentDesc2 = requestHeader.get().getRequestCommentDesc2();
        String requestCommentDesc3 = requestHeader.get().getRequestCommentDesc3();
        String specTypeDesc = null;
        String performSiteDesc = null;
        String specimenCollectDateTime = Optional.ofNullable(requestHeader.get().getSpecColltdDateTime()).map(Object::toString).orElse(null);
        String recievedDateTime = Optional.ofNullable(requestHeader.get().getSpecRecdDateTime()).map(Object::toString)
                .orElse(null);
        String registeredDate = Optional.ofNullable(requestHeader.get().getSpecRegdDateTime()).map(Object::toString)
                .orElse(null);
        orderDataMap.put("orderId", orderId);
        orderDataMap.put("episodeNo", requestHeader.get().getEpisodeNo() != null ? requestHeader.get().getEpisodeNo() : "null");
        orderDataMap.put("specimenNo", requestHeader.get().getSpecimenNo() != null ? requestHeader.get().getSpecimenNo() : "null");
        orderDataMap.put("tfrVisitNo", requestHeader.get().getTfrVisitNo() != null ? requestHeader.get().getTfrVisitNo() : "null");
        orderDataMap.put("consultantCode", consultantCode != null ? consultantCode : "null");
        orderDataMap.put("assignTo", assignTo != null ? assignTo : null);
        orderDataMap.put("requestCommentCode1", requestCommentCode1);
        orderDataMap.put("requestCommentCode2", requestCommentCode2);
        orderDataMap.put("requestCommentCode3", requestCommentCode3);
        orderDataMap.put("requestCommentDesc1", requestCommentDesc1);
        orderDataMap.put("requestCommentDesc2", requestCommentDesc2);
        orderDataMap.put("requestCommentDesc3", requestCommentDesc3);
        Map<String, Object> result = rlBuildOrQuestnTextRegn(orderId, String.valueOf(specimenNo), patientId, sectionCode, orderTypeCode, languageId);
        orderDataMap.putAll(result);
        String consultingDescriptionUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
            .pathSegment("api", "patient", "consult-description", facilityId, consultantCode, languageId, episodeType)
            .toUriString();
        HttpResponse<String> consultingDescriptionResponse = apiService.makeApiCallForGet(consultingDescriptionUrl);
        Map<String, Object> consultingDescriptionMap = objectMapper.readValue(consultingDescriptionResponse.body(), Map.class);
        orderDataMap.putAll(consultingDescriptionMap);
        orderDataMap.put("orderingFacilityId", facilityId);
        HttpResponse<String> operatingFacilityNameResponse = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/facility-name/" + facilityId);
        String operatingFacilityName = operatingFacilityNameResponse.body();
        orderDataMap.put("orderingFacilityName", operatingFacilityName);
        orderDataMap.put("collectionDateTime", convertToLocaleDate(specimenCollectDateTime, languageId));
        orderDataMap.put("receiveDateTime",
                recievedDateTime != null ? convertToLocaleDate(recievedDateTime, languageId) : null);
        orderDataMap.put("registerDateTime",
                registeredDate != null ? convertToLocaleDate(registeredDate, languageId) : null);
        orderDataMap.put("patientClass", patientClass != null ? patientClass : "null");
        orderDataMap.put("urgencyIndr", requestHeader.get().getUrgentIndicator());
        orderDataMap.put("specType", specType != null ? specType : "null");
        if (specType != null) {
            String getSpecimenDescriptionUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
                .pathSegment("api", "registration", "getSpecimenDescription", specType, languageId)
                .toUriString();
            HttpResponse<String> getSpecimenDescriptionResponse = apiService.makeApiCallForGet(getSpecimenDescriptionUrl);
            specTypeDesc = getSpecimenDescriptionResponse.body();
        }
        orderDataMap.put("specTypeDesc", specTypeDesc != null ? specTypeDesc : null);
        orderDataMap.put("sourceCode", sourceCode != null ? sourceCode : null);
        orderDataMap.put("sourceTypeShort", sourceType != null ? sourceType : null);
        orderDataMap.put("sourceType", populateFromSMListItemLang("RL_SPEC_REG", languageId, sourceType, "SOURCE_TYPE"));
        orderDataMap.put("performSiteCode", performSiteCode != null ? performSiteCode : null);
        orderDataMap.put("episodeTypeShort", episodeType != null ? episodeType : null);
        orderDataMap.put("episodeType", EpisodeType.getDescriptionByCode(patientClass));
        if (performSiteCode != null) {
            String getPerformSiteDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
                .pathSegment("api", "facility", "getPerformSiteDesc", facilityId, performSiteCode, languageId)
                .toUriString();
            HttpResponse<String> getPerformSiteDescResponse = apiService.makeApiCallForGet(getPerformSiteDescUrl);
            performSiteDesc = getPerformSiteDescResponse.body();
        }
        orderDataMap.put("performSiteDesc", performSiteDesc != null ? performSiteDesc : null);
        Map<String, Object> sourceDescMap = getSourceDescription(sourceType, sourceCode, requestHeader.get().getEpisodeType(), languageId, facilityId);
        orderDataMap.putAll(sourceDescMap);
        String patientDetailUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
            .pathSegment("api", "patient", "get-patient-details")
            .queryParam("patientId", patientId)
            .queryParam("languageId", languageId)
            .queryParam("episodeType", episodeType)
            .toUriString();
        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map<String, Object> patientDetails = objectMapper.readValue(patientDetailResponse.body(), Map.class);
        orderDataMap.putAll(patientDetails);
        Map<String, Object> orderClinicalHistory = populateClinicalHistory(patientId, specimenNo, facilityId, languageId, sectionCode);
        orderDataMap.putAll(orderCommentMap);
        if (orderClinicalHistory != null) {
            orderDataMap.put("comments", orderClinicalHistory.get("comments"));
            orderDataMap.put("previousSpecimenId", orderClinicalHistory.get("previousSpecimenId"));
            orderDataMap.put("previousRegisteredDate", orderClinicalHistory.get("registeredDate"));
        }
        orderDataMap.putAll(checkAndChangeDepartment);
        orderDataMap.put("orderTests", maps);
        if (!ObjectUtils.isEmpty(orderId)) {
            String orderDateTime = orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode);
            int rlGetDayInYear = rlGetDayInYear(orderDateTime, true);
            orderDataMap.put("totDays", rlGetDayInYear);
        } else if ((requestHeader.isPresent() && requestHeader.get().getSpecRegdDateTime() != null)) {
            int rlGetDayInYear = rlGetDayInYear(requestHeader.get().getSpecRegdDateTime().toString(), false);
            orderDataMap.put("totDays", rlGetDayInYear);
        }

        String vStat = null;

        boolean containsGtt = maps.stream()
                .anyMatch(testMap -> "GTT".equals(testMap.get("testCatalogDetails")));
        if (containsGtt && Objects.requireNonNull(episodeType).equals("O")) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("isInterval", false);
            if (orderId != null) {
                Map<String, String> checkGttOrderMap = checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId);
                vStat = checkGttOrderMap.get("vStat");
                String errorText = checkGttOrderMap.get("errorText");

                if ((vStat != null ? vStat : "N").equals("Y")) {
                    String errorCode = (errorText != null && errorText.contains("|"))
                            ? ErrorCodes.ERROR_RL7117
                            : ErrorCodes.ERROR_RL7118;

                    String intervalAlertMessage = getErrorMessageByErrorCode(errorCode, languageId);

                    if (intervalAlertMessage != null && !intervalAlertMessage.isBlank()) {
                        intervalAlertMessage = intervalAlertMessage.replace("%1", orderId != null ? orderId : "");
                        alert.put("isInterval", true);
                        alert.put("intervalAlertMessage", errorCode + " - " + intervalAlertMessage);
                    }
                }
            }
            orderDataMap.put("alert", alert);
        }
        Long episodeNo = requestHeader.get().getEpisodeNo() != null ? requestHeader.get().getEpisodeNo() : null;
        if(episodeType != null) {
            Map<String, String> policyAlert = whenValidateItemEpisodeNo(patientId, applicationVersion, episodeType, episodeNo, facilityId, languageId);
            orderDataMap.put("policyAlert", policyAlert);
        }

        Map<String, Object> requestSlipData = enableDisableRequestSlip(facilityId, sectionCode);
        orderDataMap.put("enabled", requestSlipData.get("enabled"));
        orderDataMap.put("printRequestSlip", requestSlipData.get("printRequestSlip"));

        List<Map<String, Object>> currentSpecimen = getOrderClinicalHistory(specimenNo, patientId, languageId, sectionCode);
        if (currentSpecimen != null) {
            orderDataMap.put("currentSpecimen", currentSpecimen);
        } else {
            orderDataMap.put("currentSpecimen", Collections.emptyList());
        }

        String priority = requestHeader.get().getPriority() != null ? requestHeader.get().getPriority() : null;

        boolean priorityYn = false;
        if(priority == null || "N".equals(priority)) {
            priorityYn = false;
        }  else {
            priorityYn = true;
        }

        orderDataMap.put("prioritySpecimen", priorityYn);

        log.debug("Successfully populated specimen details for Specimen No: {}", specimenNo);
        return orderDataMap;
    }

    public String getRequestCommentDesc(String requestCommentCode, String sectionCode, String languageId) {
        String requestComment = requestCommentCodeLanguageVwRepository.findRequestCommentAndStatus(sectionCode, requestCommentCode, languageId);

        return requestComment;
    }


    public String processRequestComment(String requestCommentCode, String sectionCode, String languageId) {
        String vStat = getRequestCommentDesc(requestCommentCode, sectionCode, languageId);

        if (Variables.VAR_N.equals(vStat) || vStat == null) {
            String errorMessage = ErrorCodes.ERROR_RL1011 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1011, languageId);
            log.error(ErrorCodes.ERROR_RL1011 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }

        if (Variables.VAR_S.equals(vStat)){
            String errorMessage = ErrorCodes.ERROR_RL1012 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1012, languageId);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }

        return "message: " + vStat;
    }

    public ClinicalDescriptionDTO getClinicalDesc(String clinicalTextCode, String sectionCode, String languageId) {
        ClinicalDescriptionDTO clinicalDescriptionDTO = null;
        return clinicalSectionRepository.getClinicalDescAsString(clinicalTextCode, sectionCode, languageId)
            .orElse(new ClinicalDescriptionDTO("N", ""));
    }


    public ClinicalDescriptionDTO checkClinicalDescAndHandleError(String clinicalTextCode, String sectionCode, String languageId) {
        ClinicalDescriptionDTO dto = getClinicalDesc(clinicalTextCode, sectionCode, languageId);
        String status = clinicalSectionRepository.findStatusByClinicalTextCodeAndSectionCodeAndLanguageId(clinicalTextCode, sectionCode, languageId);
        if ("N".equals(dto.getClinicalDescription())) {
            String errorMessage = ErrorCodes.ERROR_RL6015 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6015, languageId);
            log.error(errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if ("S".equalsIgnoreCase(String.valueOf(status))) {
            String errorMessage = ErrorCodes.ERROR_RL6016 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6016, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }
        return dto;
    }


@Override
public String processOrder(String orderId, String testCode, String orderTestYn, String specimenNo, String patientId, String ndSectionCode, Integer orderLineNo, String orderTypeCode) {
    String vOrderCatalog = null;
    String result = "Order not processed";

    if (orderId != null) {
        if (testCode != null) {
            if ("Y".equalsIgnoreCase(orderTestYn)) {
                vOrderCatalog = getCatalogFromTest(testCode);

                String itemNarration = orOrderLineRepository.findItemNarration(orderId, orderTypeCode, vOrderCatalog);

                if (itemNarration != null) {
                    System.out.println("Order Test Comments: " + itemNarration);
                }
            }
            result = deptInstructionsFromOrder(orderId, specimenNo, patientId, ndSectionCode, orderLineNo, orderTypeCode);
        }
    }

    return result;
}

     /*PROCEDURE NAME : get_order_catalog_from_test*/
    public String getCatalogFromTest(String testCode) {
        String vOrderCatalogCode;

        try {
            vOrderCatalogCode = orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode);
        } catch (Exception e) {
            vOrderCatalogCode = testCode;
        }

        return vOrderCatalogCode;
    }

    public String deptInstructionsFromOrder(String orderId, String specimenNo, String patientId, String sectionCode, Integer orderLineNo, String orderTypeCode) {
        StringBuilder orderComments = new StringBuilder();
        String firstTime = "Y";
        String orderLabelText = "";
        Integer totalLength = 4000;
        int serialNo = 0;
        Long clinicalTextCode = 0L;
        StringBuilder orderTestComments = new StringBuilder();

        List<Object[]> orderLineFieldValuesList = orderLineFieldValuesRepository.findByOrderIdAndOrderLineNum(orderId, orderLineNo);

        Long currentOrderLineNum = 0L;

        for (Object[] cnt : orderLineFieldValuesList) {
            String orderCatalogCode;
            String testLongDesc;
            String testDesc = "";
            String testHead = "";
            Integer testHeadLength = 0;
            Integer testDescLength = 0;
            String labeltextchng;
            String dept=(String) cnt[2];
            Integer ordlinen=(Integer) cnt[6];
            String ordfldval=(String) cnt[1];

            Integer orderLineNum = ordlinen;

            try {
                orderCatalogCode = orderLineHisVwRepository.findOrderCatalogCode(orderId, orderTypeCode, orderLineNum);
                String testCode = getTestFromCatalog(orderCatalogCode);
                testLongDesc = testCodeRepository.findLongDescByTestCode(testCode, sectionCode);
            } catch (Exception e) {
                testLongDesc = "";
            }

            if (!Objects.equals(currentOrderLineNum, orderLineNum)) {
                currentOrderLineNum = Long.valueOf(orderLineNum);
                testDesc = testLongDesc + "\n";
                testHead = "----------------------------------------\n";
                testHeadLength = Integer.valueOf(NumberConstants.NUM_40);
                testDescLength = testLongDesc.length();
            } else {
                testDesc = "";
                testHead = "";
                testHeadLength = 0;
                testDescLength = 0;
            }

            if (!(orderLabelText == null ? Variables.VAR_X : orderLabelText.trim()).equals(dept.trim())) {
                orderLabelText = dept;
                testHead = " : ";
                labeltextchng = "\n";
                testHeadLength = 3;
            } else {
                testHead = "";
                testHeadLength = 0;
                labeltextchng = "";
            }

            totalLength = (totalLength != null ? totalLength : 0)
                + (ordfldval != null ? ordfldval.length() : 0)
                + (dept != null ? dept.length() : 0)
                + (testHead != null ? testHead.length() : 0)
                + 2
                + (testHeadLength != null ? testHeadLength : 0)
                + (testDescLength != null ? testDescLength : 0);


            if (totalLength > 4000) {
                clinicalTextCode++;
                orderTestComments.append(testDesc)
                    .append(testHead)
                    .append(dept)
                    .append(" : ")
                    .append(ordfldval);

                totalLength = 0;
                serialNo++;
            } else {
                orderTestComments.append("\n")
                    .append(testDesc)
                    .append(testHead)
                    .append(dept)
                    .append(" : ")
                    .append(ordfldval);
            }
        }

        return orderTestComments.toString();
    }


    public String checkSpecimenRegisteredYN(Long specimenNo, String facilityId) {
        String status = rlRequestHeaderRepository.checkSpecimenRegisteredYN(specimenNo, facilityId);

        return status != null ? status : "N";
    }

    public String checkSpecimenStatus(Long specimenNo, String facilityId, String languageId) {
        String vStat = checkSpecimenRegisteredYN(specimenNo, facilityId);
        String errorMessage = null;

        String specimenNoStr = specimenNo.toString();

        if (specimenNoStr.length() != 10 || !specimenNoStr.matches("\\d+")) {
            errorMessage = ErrorCodes.ERROR_RL7297 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7297, languageId);
            log.error(ErrorCodes.ERROR_RL7297 + errorMessage);
            throw new ErrorCodeException(ErrorCodes.ERROR_RL7297, errorMessage);
        }

        if ("Y".equals(vStat)) {
            errorMessage = ErrorCodes.ERROR_RL7296 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7296, languageId);
            log.error(ErrorCodes.ERROR_RL7296 + errorMessage);
            throw new ErrorCodeException(ErrorCodes.ERROR_RL7296, errorMessage);
        }
        else if ("N".equals(vStat)) {
            String successMessage = "Specimen number " + specimenNo + " is valid and not yet registered.";
            log.info(successMessage);
            return successMessage;
        }
        else {
            log.warn("Unknown specimen status for specimenNo: " + specimenNo);
        }

        return errorMessage;
    }

    @Override
    public Map<String, Object> validateIntervalTestCode(String testCode, String orderId, String orderTypeCode, String languageId, String numericResult, String numericPrefix, String sectionCode) throws IOException, InterruptedException {
        Map<String, Object> responseMap = new HashMap<>();
        Map<String, Object> alert = new HashMap<>();
        alert.put("isInterval", false);
        if (testCode != null) {
            String vStat = checkIntervalTest(testCode);
            if (vStat.equals("Y")) {
                String orderCatalog = getCatalogFromTests(testCode);
                int count = orderLineHisVwRepository.countByOrderDetails(orderId, orderTypeCode, orderCatalog);
                if (count == 0) {
                    alert.put("isInterval", true);
                    alert.put("intervalAlertMessage", String.format("%s- %s", ErrorCodes.ERROR_RL7065,
                            getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7065, languageId)));
                }
            }
        }
        responseMap.put("alert", alert);
        Map<String, Object> validateNumResult = validateNumResult(testCode, numericPrefix, numericResult, sectionCode, languageId, null, null);
        responseMap.putAll(validateNumResult);
        return responseMap;
    }

    /* PROCEDURE NAME : GET_CATALOG_FROM_TEST */
    public String getCatalogFromTests(String vTestCode) {
        String orderCatalogCode = orderCatalogRepository.findOrderCatalogCode(vTestCode);
        return orderCatalogCode;
    }

    public String checkIntervalTest(String testCode) {
        log.debug(">> Entering checkIntervalTest for testCode={}", testCode);

        String status = YesOrNoValue.NO.getValue();
        log.debug("Initial status set to NO");

        TestCode rlTestCode = testCodeRepository.findByTestCode(testCode);
        log.debug("Repository lookup returned {}", (rlTestCode != null ? "a TestCode object" : "null"));

        if (rlTestCode != null) {
            String groupTestYn = rlTestCode.getGroupTestYn() != null
                ? rlTestCode.getGroupTestYn()
                : YesOrNoValue.NO.getValue();
            log.debug("groupTestYn for {} = {}", testCode, groupTestYn);

            String intervalTestYn = rlTestCode.getIntervalTestYn() != null
                ? rlTestCode.getIntervalTestYn()
                : YesOrNoValue.NO.getValue();
            log.debug("intervalTestYn for {} = {}", testCode, intervalTestYn);

            if (YesOrNoValue.NO.getValue().equals(groupTestYn)) {
                log.debug("Group test is NO, checking intervalTestYn");
                if (YesOrNoValue.YES.getValue().equals(intervalTestYn)) {
                    status = YesOrNoValue.YES.getValue();
                    log.debug("intervalTestYn is YES → setting status=YES");
                } else {
                    log.debug("intervalTestYn is NO → leaving status=NO");
                }
            } else {
                log.debug("Group test is YES → counting group test details");
                long count = rlGroupTestDetailRepository.countByGroupTestCode(testCode);
                log.debug("Found {} group test detail record(s) for {}", count, testCode);
                if (count > 0) {
                    status = YesOrNoValue.YES.getValue();
                    log.debug("count>0 → setting status=YES");
                } else {
                    log.debug("count=0 → leaving status=NO");
                }
            }
        } else {
            log.debug("No TestCode found → leaving status=NO");
        }

        log.debug("<< Exiting checkIntervalTest for testCode={} with status={}", testCode, status);
        return status;
    }


    //procedure used : VALIDATE_EPISODE_NO
    public Map<String, Object> validateEpisodeNo(String orderId, String patientClass, Long episodeNo, String facilityId,String patientId, String languageId, String workStationNo) throws IOException, InterruptedException {
        Map<String, Object> episodeDetailMap = new HashMap<>();
        String episodeTypeUrl = apiEndpoints.getPatient() + "api/patient/episode-type/"
                + patientClass + "/"
                + orderId;
        HttpResponse<String> episodeTypeUrlResponse = apiService.makeApiCallForGet(episodeTypeUrl);
        String episodeType = episodeTypeUrlResponse.body();
        String tfrVisitNo = getTransferSerialNumber(episodeNo, patientId, facilityId);
        if (episodeNo!=null && Integer.valueOf(episodeNo.intValue()) != null) {
            if ("I".equals(episodeType)) {
                episodeDetailMap = getIpEpisodeDetails(facilityId, episodeNo,tfrVisitNo, languageId, workStationNo);
            }
        }
        return episodeDetailMap;
    }

    //procedure used : GET_IP_EPISODE_DTLS
    public Map<String, Object> getIpEpisodeDetails(String facilityId, Long episodeNo,String tfrVisitNo, String languageId, String workStationNo) {
        IpEpisode ipEpisode = episodeRepository.findEpisodeDetails(facilityId, episodeNo)
                .orElseThrow(() -> {
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3246, languageId);
                    errorMessage = ErrorCodes.ERROR_RL3246 + "- " + errorMessage;
                    return new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
                });
        String wardNum = ipEpisode.getCurWardCode();
        String bedNum = ipEpisode.getCurBedNum();
        String roomNum = ipEpisode.getCurRoomNum();
        Long encounterId = ipEpisode.getId().getEncounterId();
        return Map.of("wardNum", wardNum, "bedNum", bedNum, "roomNum", roomNum,"encounterId",encounterId,"addedAtWsNo",workStationNo,"modifiedAtWsNo",workStationNo,"tfrVisitNo",tfrVisitNo);
    }



    /* TRIGGER NAME : WHEN VALIDATE ITEM - SPECIMEN_TYPE_CODE */
    public String whenValidateItemBySpecTypeCode(String specTypeCode, String languageId) {
        String status = null;
        String specimenDesc = null;
        String specimenTypeDesc = null;
        Map<String, Object> results = new HashMap<>();
        if (specTypeCode != null) {
            results = getSpecimenTypeDesc(specTypeCode, languageId);
            if (results != null) {
                specimenDesc = (String) results.get("specDesc");
                status = (String) results.get("status");
                if (Status.N.equals(status)) {
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1009,
                        languageId);
                    errorMessage = ErrorCodes.ERROR_RL1009 + "- " + errorMessage;
                    throw new BusinessException(
                        String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
                }
                if (Status.S.equals(status)) {
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1010,
                        languageId);
                    errorMessage = ErrorCodes.ERROR_RL1010 + "- " + errorMessage;
                    throw new BusinessException(
                        String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
                }
            } else {
                specimenTypeDesc = null;
            }
        }
        return specimenTypeDesc;
    }

    /* PROCEDURE NAME : GET_SPECIMEN_TYPE_DESC */
    public Map<String, Object> getSpecimenTypeDesc(String specimenTypeCode, String languageId) {
        Map<String, Object> result = new HashMap<String, Object>();
        Map<String, Object> returnData = new HashMap<String, Object>();

        String specimenDesc = null;
        String status = "N"; // Default status if no data is found

        try {
            if (specimenTypeCode != null) {
                // Fetch data from repository
                Optional<Map<String, Object>> optionalResult = Optional
                    .ofNullable(orderLineFieldValuesRepository.findSpecimenDetails(specimenTypeCode,
                        languageId));

                if (optionalResult.isPresent()) {
                    result = optionalResult.get();
                    specimenDesc = (String) result.get("specDesc");
                    status = (String) result.get("status");

                    returnData.put("specimenDesc", specimenDesc);
                    returnData.put("status", status);
                } else {
                    returnData.put("status", "N"); // No data found, default status
                }
            }
        } catch (Exception e) {
            // Handle exceptions similar to DISP_SQLERR in PL/SQL
            log.error("Error fetching specimen details: {}", e.getMessage(), e);
            returnData.put("error", "Database error occurred");
        }
        return returnData;
    }

    @Override
    public Map<String, Object> validateCommentsCode(String orderId,
        List<Map<String, Object>> orderClinicalComments,
        String sectionCode, String languageId) {

        String reqCommentDesc1 = "";
        String reqCommentCode1 = null;
        String reqCommentCode2 = null;
        String reqCommentCode3 = null;

        for (Map<String, Object> entry : orderClinicalComments) {
            if (entry.containsKey("code1")) {
                reqCommentCode1 = (String) entry.get("code1");
                reqCommentDesc1 = (String) entry.get("desc1");
            }
            if (entry.containsKey("code2")) {
                reqCommentCode2 = (String) entry.get("code2");
            }
            if (entry.containsKey("code3")) {
                reqCommentCode3 = (String) entry.get("code3");
            }
        }
        String mStatus = "";
        Map<String, Object> returnMap = new HashMap<>();

        if (reqCommentCode1 != null) {
            Map<String, Object> result = getRequestCommentDescDetails(reqCommentCode1,
                reqCommentDesc1, sectionCode,
                languageId);
            mStatus = (String) result.get("status");
            if ("N".equals(mStatus)) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1011,
                    languageId);
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL1011 + "- " + errorMessage);
            }
            if ("S".equals(mStatus)) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1012,
                    languageId);
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL1012 + "- " + errorMessage);
            }
            returnMap.put("reqCommentDesc1Enable", false);
        } else {
            returnMap.put("reqCommentDesc1Enable", true);
            returnMap.put("reqCommentDesc1Navigable", true);
            returnMap.put("reqCommentDesc1Updateable", true);
        }
        Map<String, Object> uniqueDetails = checkReqComCodeUnique(reqCommentCode1, reqCommentCode2,
            reqCommentCode3, languageId);
        returnMap.put("status", uniqueDetails.get("status"));
        returnMap.put("message", uniqueDetails.get("message"));
        return returnMap;
    }

    /* PROCEDURE NAME : CHECK_REQ_COM_CODE_UNIQUE */
    public Map<String, Object> checkReqComCodeUnique(String reqCommentCode1, String reqCommentCode2,
        String reqCommentCode3, String languageId) {
        log.info("Checking uniqueness of Request Comment Codes: {}, {}, {}", reqCommentCode1,
            reqCommentCode2,
            reqCommentCode3);

        // Create a set to store non-null unique codes
        Set<String> uniqueCodes = new HashSet<>();

        // Add only non-null and non-empty codes to the set
        if (reqCommentCode1 != null && !reqCommentCode1.isBlank()) {
            uniqueCodes.add(reqCommentCode1);
        }
        if (reqCommentCode2 != null && !reqCommentCode2.isBlank()) {
            uniqueCodes.add(reqCommentCode2);
        }
        if (reqCommentCode3 != null && !reqCommentCode3.isBlank()) {
            uniqueCodes.add(reqCommentCode3);
        }

        // If duplicate non-null values exist (set size < actual non-null count), throw an error
        long nonNullCount = Stream.of(reqCommentCode1, reqCommentCode2, reqCommentCode3)
            .filter(code -> code != null && !code.isBlank()).count();

        if (uniqueCodes.size() < nonNullCount) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3091, languageId);
            errorMessage = ErrorCodes.ERROR_RL3091 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                errorMessage);
        }

        // Return success if all provided non-null values are unique
        Map<String, Object> response = new HashMap<>();
        response.put("status", "Unique");
        response.put("message", "Request Comment Codes are unique.");
        return response;
    }

    /* PROCEDURE NAME : GET_REQUEST_COMMENT_DESC */
    public Map<String, Object> getRequestCommentDescDetails(
        String reqCommentCode1, String reqCommentDesc1, String sectionCode, String languageId) {

        log.info("Fetching request comment for Code: {}, Section: {}, Language: {}",
            reqCommentCode1, sectionCode, languageId);

        Map<String, Object> response = new HashMap<>();

        if (reqCommentCode1 != null) {
            List<Object[]> results = requestCommentCodeLanguageVwRepository.findRequestCommentDesc(
                sectionCode, reqCommentCode1, languageId);

            // Check if results is null or empty before accessing
            if (results == null || results.isEmpty()) {
                log.warn("No data found for RequestCommentCode: {}", reqCommentCode1);
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244,
                    languageId);
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL3244 + "- " + errorMessage);
            }

            // Extract first row safely
            Object[] innerArray = results.get(0);

            if (innerArray != null && innerArray.length >= 2) {
                String description = (String) innerArray[0];
                String status = (String) innerArray[1];
                response.put("requestDescription", description);
                response.put("status", status);
                return response;
            }
        }

        // No matching records
        log.warn("No data found for RequestCommentCode: {}", reqCommentCode1);
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
        throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
            ErrorCodes.ERROR_RL3244 + "- " + errorMessage);
    }

    public List<OrderFieldValueDTO> getFilteredOrderFieldValues(String orderId) {
        List<Object[]> results = orOrderFieldValuesRepository.findFilteredOrderFieldValuesNative(
            orderId);

        return results.stream().map(obj ->
            new OrderFieldValueDTO(
                (String) obj[0],  // orderFieldMnemonic
                (String) obj[1],  // orderFieldValue
                (String) obj[2],  // orderLabelText
                ((Number) obj[3]).intValue(), // l1 (length of orderFieldMnemonic)
                ((Number) obj[4]).intValue(), // l2 (length of orderFieldValue)
                ((Number) obj[5]).intValue(), // l3 (length of orderLabelText)
                ((Number) obj[6]).intValue()  // orderSeqNum
                , null
            )
        ).toList();
    }

    public List<OrderFieldValueDTO> getFilteredOrderLineFieldValues(String orderId) {
        List<Object[]> results = orOrderFieldValuesRepository.findFilteredOrderLineFieldValuesNative(
            orderId);

        return results.stream().map(obj ->
            new OrderFieldValueDTO(
                (String) obj[0],  // orderFieldMnemonic
                (String) obj[1],  // orderFieldValue
                (String) obj[2],  // orderLabelText
                ((Number) obj[3]).intValue(), // l1 (length of orderFieldMnemonic)
                ((Number) obj[4]).intValue(), // l2 (length of orderFieldValue)
                ((Number) obj[5]).intValue(), // l3 (length of orderLabelText)
                ((Number) obj[6]).intValue(), // orderLineNum
                ((Number) obj[7]).intValue()  // orderLineSeqNum
            )
        ).toList();
    }

    public List<OrderCatalogDetailsDTO> getFilteredOrderCatalogDetails(String orderId,
        String orderTypeCode) {
        List<Object[]> results = orderLineHistoryRepository.findFilteredOrderCatalogDetailsNative(
            orderId, orderTypeCode);

        return results.stream().map(obj ->
            new OrderCatalogDetailsDTO(
                (String) obj[0],  // orderCatalogCode
                (String) obj[1],  // itemNarration
                ((Number) obj[2]).intValue()  // orderLineNum
            )
        ).toList();
    }

    public Map<String, Object> rlBuildOrQuestnTextRegn(String orderId, String specimenNo,
        String patientId, String sectionId,
        String orderTypeCode, String languageId) {

        Map<String, Object> returnMap = new HashMap<>(processOrderFieldValues(orderId));
        returnMap.putAll(
            processOrderLineFieldValues(orderId, orderTypeCode, sectionId, languageId));
        int countOfCatalogExist = orderLineFieldValuesRepository.checkIfCatalogExists(orderId);
        if (countOfCatalogExist == 0) {
            returnMap.putAll(processOrderCatalogDetails(orderId, orderTypeCode, sectionId));
        }
        return returnMap;
    }

     Map<String, Object> processOrderFieldValues(String orderId) {
        StringBuilder lOrderComments = new StringBuilder();
        String lLabelTextHead = "";
        int lOrderCommentsLength = 0;
        StringBuilder lOrderLabelText = new StringBuilder();
        int lHeadLength = 0;
        String lFirstTime = "Y";
        int lTotalLength = 4001;
        StringBuilder ndQuestionnaireText;
        Map<String, Object> returnMap = new HashMap<>();

        List<OrderFieldValueDTO> filteredOrderValuesC1 = getFilteredOrderFieldValues(orderId);
    	  for (OrderFieldValueDTO objCnt : filteredOrderValuesC1) {
              lOrderComments.setLength(0);
              if (!normalizeString(String.valueOf(lOrderLabelText)).equals(
                  normalizeString(objCnt.getOrderLabelText()))) {
                  lOrderLabelText = new StringBuilder(objCnt.getOrderLabelText());
                  lHeadLength = 3;
                  if ("Y".equals(lFirstTime)) {
                      lOrderComments = new StringBuilder(
                          orOrderFieldValuesRepository.findOrderCommentByOrderId(
                              orderId));
                      if (lOrderComments.length() > 3200) {
                          lOrderComments = new StringBuilder(lOrderComments.substring(0, 3200));
                      }

                    try {
                      lOrderComments = new StringBuilder(
                          "Clinical Comments : " + lOrderComments);
                      if (lOrderComments.length() > 3200) {
                        lOrderComments = new StringBuilder(
                            lOrderComments.substring(0, 3200));
                      }
                    } catch (Exception e) {
                      lOrderComments = new StringBuilder("Clinical Comments : "
                          + (lOrderComments.length() > 3200 ? lOrderComments.substring(0,
                          3200)
                          : lOrderComments));
                    }
                    lOrderComments.append("\n"); // Equivalent to CHR(10) in PL/SQL
                    lFirstTime = "N";
                  }
              } else {
                  lLabelTextHead = "";
                  lHeadLength = 0;
                  lOrderComments = new StringBuilder();
              }

              lTotalLength = lTotalLength
                  + (objCnt.getL2() != null ? objCnt.getL2() : 0) + (objCnt.getL3() != null
                  ? objCnt.getL3() : 0)
                  + lHeadLength + 2
                  + lOrderCommentsLength;

              if (lTotalLength > 4000) {
                  ndQuestionnaireText = new StringBuilder(
                      lOrderComments + objCnt.getOrderLabelText() + lLabelTextHead
                          + objCnt.getOrderFieldValue());
                  lTotalLength = 0;
                  returnMap.put("comments1", ndQuestionnaireText);
              }

          }
		return returnMap;
    }

     Map<String, Object> processOrderCatalogDetails(String orderId, String orderTypeCode,
        String sectionId) {

        Map<String, Object> returnMap = new HashMap<>();
        StringBuilder ndQuestionnaireText = new StringBuilder();
        int lTotalLength = 4001;
        String lTestDesc = "";
        String lTestLongDesc = "";
        String lTestHead = "";
        int lTestheadLength = 0;
        int lTestDescLength = 0;
        StringBuilder lItemComments = new StringBuilder();
        int lItemCommentsLength = 0;
        int lHeadLength = 0;
        List<OrderCatalogDetailsDTO> filteredOrderCatalogDetailsC3 = getFilteredOrderCatalogDetails(
            orderId, orderTypeCode);
        for (OrderCatalogDetailsDTO objC3 : filteredOrderCatalogDetailsC3) {
            String testCode = getTestFromCatalog(objC3.getOrderCatalogCode());
            lTestLongDesc = testCodeRepository.findLongDescriptionByTestCodeAndSection(testCode,
                sectionId);

            lTotalLength = lTotalLength
                + lHeadLength + 2
                + lTestDescLength
                + lTestheadLength
                + lItemCommentsLength;
            if (lTotalLength > 4000) {
                lTotalLength = 0;
                ndQuestionnaireText = new StringBuilder(lTestDesc + lTestHead + lItemComments);
            } else {
                ndQuestionnaireText =
                    new StringBuilder(
                        ndQuestionnaireText + "\n" + lTestDesc + lTestHead + lItemComments);
            }
            returnMap.put("comments3", ndQuestionnaireText);
            returnMap.put("lTestLongDesc", lTestLongDesc);
        }
        return returnMap;
    }

     Map<String, Object> processOrderLineFieldValues(String orderId, String orderTypeCode,
        String sectionId, String languageId) {
        Map<String, Object> returnMap = new HashMap<>();
        StringBuilder ndQuestionnaireText = new StringBuilder();
        StringBuilder lOrderLabelText = new StringBuilder();
        int lTotalLength = 4001;
        Integer lOrderLineNum = 0;
        String lOrderCatalogCode = "";
        String lTestDesc = "";
        String itemNarration = "";
        String lTestLongDesc = "";
        String lTestHead = "";
        int lTestheadLength = 0;
        int lTestDescLength = 0;
        StringBuilder lItemComments = new StringBuilder();
        int lItemCommentsLength = 0;
        int lvOrderLineFieldValueLength = 0;
        String lLabelTextHead = "";
        StringBuilder lLabelTextChange = new StringBuilder();
        int lHeadLength = 0;

        List<OrderFieldValueDTO> filteredOrderLineFieldValuesC2 = getFilteredOrderLineFieldValues(
            orderId);

        for (OrderFieldValueDTO objC2 : filteredOrderLineFieldValuesC2) {
            Map<String, Object> result = orderLineHistoryRepository.findOrderCatalogAndNarration(
                orderId, orderTypeCode,
                objC2.getOrderLineNumber());

            if (result != null) {
                lOrderCatalogCode = result.get("orderCatalogCode") != null ? result.get("orderCatalogCode").toString() : null;
                itemNarration = result.get("itemNarration") != null ? result.get("itemNarration").toString() : null;
                String testCode = getTestFromCatalog(lOrderCatalogCode);
                lTestLongDesc = testCodeRepository.findLongDescriptionByTestCodeAndSection(testCode,
                    sectionId);
            }

            if (!lOrderLineNum.equals(objC2.getOrderLineNumber()) && itemNarration != null
                && !itemNarration.isEmpty()) {
                lOrderLineNum = objC2.getOrderLineNumber();
                lTestDesc = lTestLongDesc + System.lineSeparator() ;
                if (lTestLongDesc != null) {
                    lTestHead = "----------------------------------------" + System.lineSeparator();
                    lTestDescLength = lTestLongDesc.length();
                }
                lTestheadLength = 40;
                lItemComments.setLength(0);
                lItemComments.append("Test Comments :").append(itemNarration);
                lItemCommentsLength = lItemComments.length();

            } else {
                lTestDesc = "";
                lTestHead = "";
                lItemComments.setLength(0); // Clears the StringBuilder
                lTestheadLength = 0;
                lTestDescLength = 0;
                lItemCommentsLength = 0;
            }

            if (!Objects.equals(
                lOrderLabelText.isEmpty() ? "x" : lOrderLabelText.toString().trim(),
                (objC2.getOrderLabelText() == null || objC2.getOrderLabelText().trim().isEmpty())
                    ? "xx"
                    : objC2.getOrderLabelText().trim())) {
                String orderLabelText = objC2.getOrderLabelText(); // Store in a variable for reusability

                if (orderLabelText != null) {
                    lLabelTextHead = " : ";
                } else {
                    lLabelTextHead = "";
                    lOrderLabelText.setLength(0);
                }
                lLabelTextChange.append(System.lineSeparator());
                lHeadLength = 3;

            } else {
                lLabelTextHead = "";
                lHeadLength = 0;
                lLabelTextChange.setLength(0);  // Clears the StringBuilder
            }
            String lvOrderLineFieldValue = objC2.getOrderFieldValue();
            if ("ANATOMY_SITE".equals(objC2.getOrderFieldMnemonic())) {
                lvOrderLineFieldValue = getAnatomySiteDesc(objC2.getOrderFieldValue(), languageId);
            } else if ("TISSUE_DESC".equals(objC2.getOrderFieldMnemonic())) {
                Map<String, Object> tissueDesc = getTissueDesc(objC2.getOrderFieldValue(),
                    languageId);
                lvOrderLineFieldValue = (String) tissueDesc.get("description");
            } else if ("FIXATIVE".equals(objC2.getOrderFieldMnemonic())) {
                lvOrderLineFieldValue = getFixativeDescription(objC2.getOrderFieldValue());
            }
            if(lvOrderLineFieldValue != null && lvOrderLineFieldValue.isEmpty()){
                lvOrderLineFieldValue = objC2.getOrderFieldValue();
            }
            lvOrderLineFieldValueLength = lvOrderLineFieldValue != null ? lvOrderLineFieldValue.length() : 0;
            lTotalLength = lTotalLength
                + lvOrderLineFieldValueLength
                + (objC2.getL3() != null ? objC2.getL3() : 0) + lHeadLength + 2
                + lTestDescLength
                + lTestheadLength
                + lItemCommentsLength;

            if (lTotalLength > 4000) {
                ndQuestionnaireText =
                    new StringBuilder(lTestDesc + lTestHead
                        + lItemComments
                        + (objC2.getOrderLabelText() != null ? objC2.getOrderLabelText() : "")
                        + lLabelTextHead
                        + (lvOrderLineFieldValue != null ? lvOrderLineFieldValue : ""));
                lTotalLength = 0;
            } else {
                ndQuestionnaireText.append(System.lineSeparator())
                    .append(lLabelTextChange)
                    .append(lTestDesc)
                    .append(lTestHead)
                    .append(lItemComments)
                    .append(objC2.getOrderLabelText() != null ? objC2.getOrderLabelText() : "")
                    .append(lLabelTextHead)
                    .append(lvOrderLineFieldValue != null ? lvOrderLineFieldValue : "");

                ndQuestionnaireText = new StringBuilder(
                    ndQuestionnaireText.toString()); // Convert StringBuilder back to String
            }
            String finalText = ndQuestionnaireText.toString().replaceFirst("^(\\n)+", "");
            returnMap.put("comments2", finalText);
        }
        return returnMap;
    }

    /* PROCEDURE NAME : Get_Fixative_Desc */
    public String getFixativeDescription(String fixativeCode) {
        Optional<String> description = null;
        if (fixativeCode != null) {
            description = rlAnatomySiteCodeLangVwRepository.findFixativeDescription(fixativeCode);
        }
        return description.orElse(null);
    }

    /* PROCEDURE NAME : Get_Tissue_Desc */
    public Map<String, Object> getTissueDesc(String orderFieldValue, String languageId) {

        Map<String, Object> returnData = new HashMap<>();
        String vStatus = "N";
        Optional<String> description = null;
        if (orderFieldValue != null) {
            description = rlAnatomySiteCodeLangVwRepository.findTissueDescription(
                orderFieldValue,
                languageId);
        }
        if (description != null && description.isPresent()) {
            vStatus = "Y";
            returnData.put("status", vStatus);
            returnData.put("description", description);
        } else {
            returnData.put("status", vStatus);
        }
        return returnData;
    }

    /* PROCEDURE NAME : Get_Anatomy_Site_Desc */
    public String getAnatomySiteDesc(String orderFieldValue, String languageId) {
        Optional<String> description = rlAnatomySiteCodeLangVwRepository.findAnatomySiteDescription(
            orderFieldValue,
            languageId);
        return description.orElse(null);
    }

     String normalizeString(String value) {
        return (value == null || value.trim().isEmpty()) ? "x" : value.trim();
    }

    @Override
    public Map<String, Object> validateClinicalTextCode(
            String orderId, List<Map<String, Object>> orderClinicalComments,
            String sectionCode, String languageId) {

        Set<String> uniqueCodes = new HashSet<>();
        Map<String, Object> returnMap = new HashMap<>();

        for (Map<String, Object> comment : orderClinicalComments) {
            for (Map.Entry<String, Object> entry : comment.entrySet()) {
                if (entry.getKey().startsWith("code")) {
                    String codeValue = entry.getValue() != null ? entry.getValue().toString().trim() : "";
                    // Ignore empty or null values in validation
                    if (!codeValue.isEmpty()) {
                        if (!uniqueCodes.add(codeValue)) {
                            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7100, languageId);
                            throw new BusinessException(
                                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                                    ErrorCodes.ERROR_RL7100 + "- " + errorMessage
                            );
                        }
                    }
                }
            }
        }

        // If no duplicates found, return success message
        returnMap.put("status", "unique");
        returnMap.put("message", "All codes are unique");
        return returnMap;
    }

    /**
     * Parses the response body and converts it into a Map of exception messages.
     *
     * @param responseBody the response body in JSON format.
     * @return a Map containing key-value pairs of exception messages.
     * @throws JsonProcessingException if there is an error processing the JSON response.
     */
     Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
        return objectMapper.readValue(responseBody, new TypeReference<>() {});
    }

    /**
     * Procedure : WHEN_VALIDATE_ITEM
     * Validates the item based on the provided parameters. It checks if the consultant code exists,
     * fetches consultant description, and validates the status based on the response.
     * If any validation fails, it throws a BusinessException with the corresponding error code and message.
     *
     * @param orderId the ID of the order.
     * @param sourceCode the source code of the request.
     * @param consultantCode the consultant code to be validated.
     * @param episodeType the type of episode.
     * @param facilityId the ID of the facility.
     * @param languageId the language ID for error messages.
     * @throws IOException if there is an error while processing the HTTP response.
     * @throws InterruptedException if the HTTP call is interrupted.
     * @throws BusinessException if any validation fails with a specific error code.
     */
    public void whenValidateItem(String orderId, String sourceCode, String consultantCode, String episodeType, String facilityId, String languageId) throws IOException, InterruptedException {
        String mStat;
        if(sourceCode != null){
            if (consultantCode == null){
                String errorMessage = ErrorCodes.ERROR_009150  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);
                throw new BusinessException(ErrorCodes.ERROR_009150, errorMessage);
            }
            HttpResponse<String> consultDescResponse = getConsultDesc(consultantCode, sourceCode, episodeType, facilityId, languageId);
            if(consultDescResponse.statusCode() != HttpStatus.OK.value()){
                Map<String, String> exceptionMessage = getExceptionMessage(consultDescResponse.body());
                String errorCode = exceptionMessage.get("errorCode");
                String errorMessage = exceptionMessage.get("message");
                throw new BusinessException(errorCode, errorMessage);
            }
            else {
                Map<String, Object> consultDesc = objectMapper.readValue(consultDescResponse.body(), new TypeReference<>() {});
                mStat = consultDesc.get("vStat") != null ? consultDesc.get("vStat").toString() : null;
            }
            if (YesOrNoValue.NO.getValue().equals(mStat)) {
                String errorMessage = ErrorCodes.ERROR_RL1007  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1007, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL1007, errorMessage);
            }
            if (Variables.VAR_S.equals(mStat) && orderId == null) {
                String errorMessage = ErrorCodes.ERROR_RL1008  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1008, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL1008, errorMessage);
            }
        }
    }

    /**
     * Makes an API call to fetch the consultant description based on the provided parameters.
     * Constructs the URL dynamically using UriComponentsBuilder and sends a GET request
     * to retrieve the consultant description.
     *
     * @param consultantCode the consultant code to be fetched.
     * @param sourceCode the source code of the request.
     * @param episodeType the type of episode.
     * @param facilityId the ID of the facility.
     * @param languageId the language ID for localization.
     * @return HttpResponse containing the response body as a String.
     * @throws IOException if an I/O error occurs during the API call.
     * @throws InterruptedException if the API call is interrupted.
     */
    private HttpResponse<String> getConsultDesc(String consultantCode, String sourceCode, String episodeType, String facilityId, String languageId)
            throws IOException, InterruptedException {
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                .pathSegment("api", "patient", "get-consultant-description")
                .queryParam("consultantCode", consultantCode)
                .queryParam("sourceCode", sourceCode)
                .queryParam("episodeType", episodeType)
                .queryParam("facilityId", facilityId)
                .queryParam("languageId", languageId)
                .toUriString();
        return apiService.makeApiCallForGet(url);
    }

    public String getTransferSerialNumber(Long episodeNo, String patientId, String facilityId) {

        String parameterFacilityId = facilityId != null ? facilityId : "";
        String errorCode = "0";
        String maxTransferSerialNum = transferSerialNumberRepository.findMaxTrnSrlNum(facilityId, parameterFacilityId, episodeNo, patientId);

        if (maxTransferSerialNum == null) {
            errorCode = Variables.ER_LB0090;
            return null;
        }

        return maxTransferSerialNum;
    }



    //PROCEDURE NAME: GET_PATIENT_ID
    public Map<String, Object> getPatientId(String episodeType, String episodeNumber, String patientId, String facilityId, String languageId) {
        Map<String, Object> result = new HashMap<>();
		String retrievedPatientId = null;
		if ((episodeNumber == null || episodeNumber.isEmpty()) && List.of("I", "O").contains(episodeType)) {
            episodeNumber = ipOpenEpisodeRepository.findByFacilityIdAndPatientId(facilityId, patientId);
        }

		if (episodeType != null && !List.of(Variables.VAR_I, Variables.VAR_O).contains(episodeType)) {
		    throw new IllegalArgumentException("Invalid episode type: " + episodeType);
        }
		if (episodeType != null)
			retrievedPatientId = findPatientIdByEpisodeType(episodeType, facilityId, episodeNumber);

        if (retrievedPatientId == null || retrievedPatientId.isEmpty()) {
            String errorCode = Variables.VAR_I.equals(episodeType) ? ErrorCodes.ERROR_RL3246 : ErrorCodes.ERROR_RL7038;
            String errorMessage = errorCode + "- " + getErrorMessageByErrorCode(errorCode, languageId);
            throw new BusinessException(errorCode, errorMessage);
        }

        result.put("episodeNumber", episodeNumber);
        result.put("patientId", retrievedPatientId);
        return result;
    }

     String findPatientIdByEpisodeType(String episodeType, String facilityId, String episodeNumber) {
        return switch (episodeType) {
            case Variables.VAR_I -> episodeRepository.findPatientIdByFacilityAndEpisode(facilityId, episodeNumber);
            case Variables.VAR_O -> opEpisodeRepository.findPatientIdByFacilityAndEpisode(facilityId, episodeNumber);
            default -> null;
        };
    }

    // PROCEDURE NAME: GET_OP_EPISODE_DTLS
    public void getOpEpisodeDetails(String facilityId, String episodeId, String orderId, String consultCode,
                                    String sourceCode, String languageId) {

        LocalDateTime sysDate = LocalDateTime.now();

        Object[] result = opEpisodeRepository.findPatientIdAndLastVisitId(facilityId, episodeId);
        if (result == null || result.length < 2 || result[0] == null || result[1] == null) {
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                    ErrorCodes.ERROR_RL3246 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3246, languageId));
        }

        String patientId = (String) result[0];
        String lastVisitId = (String) result[1];

        OpVisitDetailsDTO visitDetails = opVisitRepository.findVisitDetails(facilityId, patientId, episodeId, lastVisitId)
                .orElseThrow(() -> new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                        ErrorCodes.ERROR_RL3246 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3246, languageId)));

        consultCode = visitDetails.getPhysicianId();
        sourceCode = visitDetails.getClinicCode();
        Long encounterId = Optional.ofNullable(visitDetails.getEncounterId()).orElse(0L);
        String patientClass = visitDetails.getPatientClass();
        Date visitRegnDateTime = visitDetails.getVisitRegnDateTime();
        String aeVisitYn = visitDetails.getAeVisitYn();

        if (visitRegnDateTime != null) {
            int maxOpVisitTimeLimit = Optional.ofNullable(opVisitRepository.findMaxPeriodAheadRegnOp(facilityId)).orElse(0);
            int maxAeVisitTimeLimit = Optional.ofNullable(opVisitRepository.findMaxPeriodAheadRegnAe(facilityId)).orElse(0);

            LocalDateTime visitDateTime = visitRegnDateTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            long hoursDifference = ChronoUnit.HOURS.between(visitDateTime, sysDate);

            if (YesOrNoValue.NO.equals(aeVisitYn) && maxOpVisitTimeLimit > 0 && hoursDifference > maxOpVisitTimeLimit) {
                throwVisitTimeExceededException(languageId);
            }

            if (YesOrNoValue.YES.equals(aeVisitYn) && maxAeVisitTimeLimit > 0 && hoursDifference > maxAeVisitTimeLimit) {
                throwVisitTimeExceededException(languageId);
            }
        }
    }

    private void throwVisitTimeExceededException(String languageId) {
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3246, languageId);
        throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                ErrorCodes.ERROR_RL3246 + "- " + errorMessage);
    }


    /* PROCEDURE NAME : BL_INTERFACE_CHECK_INSTALL */
    public Map<String, Object> interfaceCheckInstall(String facilityId) {
        String pOperationModules = operationalModulesRepository.getOperationalModulesProcedure(
            facilityId);
        Map<String, Object> headerDet = null;
        pOperationModules =
            (pOperationModules != null && pOperationModules.contains("BL|")) ? "Y" : "N";
        headerDet.put("BL_INSTALLED", pOperationModules);
        return headerDet;
    }

//procedure GET_ENTITY_ID
    public Map<String, String> getEntityDetails(String facilityId, String languageId) {
        String vStat = "N";

        try {
            Map<String, String> entityDetails = operationalModulesRepository.getEntityDetails(facilityId, languageId);

            if (entityDetails == null || entityDetails.isEmpty()) {
                log.warn("No entity data found for facilityId={} and languageId={}", facilityId, languageId);
                vStat = "N";
            } else {
                vStat = "Y";
                return entityDetails;
            }

        } catch (Exception e) {
            log.error("No data found for facilityId={} and languageId={}", facilityId, languageId);
            vStat = "N";
        }

        if ("N".equals(vStat)) {
            String errorMessage = ErrorCodes.ERROR_RL7048 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7048, languageId);
            log.error("{}: {}", ErrorCodes.ERROR_RL7048, errorMessage);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.getReasonPhrase(), errorMessage);
        }

        return Map.of();
    }
    /**
     * Helper method to check if a test code exists in refer out. Procedure name : check_in_refer_out
     *
     * @param testCode   the test code
     * @param facilityId the facility id
     * @return true if the test code exists in refer out, false otherwise
     */
    public String checkInReferOut(String testCode, String facilityId) {
        try {
            List<String> results = referralTestCodeRepository.getStatusFromReferredTestCode(
                testCode, facilityId);

            if (results == null || results.isEmpty()) {
                return "N";
            } else if (results.size() > 1) {
                return "Y";
            } else {
                return "E";
            }
        } catch (Exception e) {
            return "N";
        }
    }

    /**
     * Get visit billing details for the given episode and visit. This method implements the PL/SQL
     * procedure GET_VISIT_BLNG_DTLS.
     *
     * @param episodeId  the episode ID
     * @param visitNo    the visit number
     * @param facilityId the facility ID
     * @return a map containing the billing details
     */
    public Map<String, String> getVisitBillingDetails(Long episodeId, Long visitNo,
        String facilityId,
        String languageId) {

        Map<String, String> billingDetails = new HashMap<>();

        List<Object[]> results = orOrderFieldValuesRepository.findBillingDetails(facilityId,
            episodeId, visitNo);
        if (results == null || results.isEmpty()) {
            String errorMessage = ErrorCodes.ERROR_RL3249 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3249, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }
        for (Object[] row : results) {
            if (row != null && row.length >= 4) { // Ensure row has enough columns

                String billingGroupId = (String) row[0];
                String billingClassCode = (String) row[1];
                String billTypeCode = (String) row[2];
                String departmentCode = (String) row[3];

                billingDetails.put("blngGrpId", billingGroupId);
                billingDetails.put("blngClassCode", billingClassCode);
                billingDetails.put("billTypeCode", billTypeCode);
                billingDetails.put("deptCode", departmentCode);
            } else {
                log.error("Query returned a row with insufficient columns.");
            }
        }
        return billingDetails;
    }

    /* When validate item : CLINICAL_TEXT_CODE , Object : DETAILBLK3 */
	public void validateClinicalText(String clinicalTextCode, String specimenNo, String facilityId, String sectionCode,
			String languageId) {
		if (clinicalTextCode == null || clinicalTextCode.isEmpty()) {
			String errorMessage = ErrorCodes.ERROR_009150 + "- "
					+ getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);
			throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
		}

        if (specimenNo != null && !specimenNo.isEmpty()) {
            int count = clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
                specimenNo,
                facilityId, clinicalTextCode);

            if (count > 0) {
                String errorMessage = ErrorCodes.ERROR_009160 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_009160, languageId);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
            }
        }

        Map<String, Object> clinicalDetails = getClinicalDesc(clinicalTextCode, specimenNo,
            facilityId, sectionCode,
            languageId);
        String status = (String) clinicalDetails.get("status");
        if ("N".equalsIgnoreCase(Optional.ofNullable(status).orElse("N"))) {
            String errorMessage = ErrorCodes.ERROR_RL6015 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6015, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        } else if ("S".equalsIgnoreCase(status)) {
            String errorMessage = ErrorCodes.ERROR_RL6016 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6016, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }
    }

    /* PROCEDURE NAME : GET_CLINICAL_DESC */
    Map<String, Object> getClinicalDesc(String clinicalTextCode, String specimenNo,
        String facilityId,
        String sectionCode, String languageId) {

        String shortDesc = null;
        String clinicalText = null;
        String vStat = null;
        Map<String, Object> returnData = new HashMap<>();
        Object[] clinicalTextDesc = clinicalRecordRepository.findClinicalDescription(sectionCode,
            clinicalTextCode,
            languageId);
        if (clinicalTextDesc != null && clinicalTextDesc.length != 0) {
            if (clinicalTextDesc[0] instanceof String) {
                shortDesc = (String) clinicalTextDesc[0]; // Safe casting
            }
            if (clinicalTextDesc.length > 1 && clinicalTextDesc[1] instanceof String) {
                clinicalText = (String) clinicalTextDesc[1]; // Only access if it exists
            } else {
                clinicalText = ""; // Or handle missing value appropriately
            }
            if (clinicalTextDesc.length > 2 && clinicalTextDesc[2] instanceof String) {
                vStat = (String) clinicalTextDesc[2]; // Safe casting
            } else {
                vStat = DEFAULT_VSTAT; // Default value if missing
            }
            returnData.put("status", vStat);
            returnData.put("shortDesc", shortDesc);
            returnData.put("clinicalText", clinicalText);
        } else {
            returnData.put("status", "N");
        }
        return returnData;
    }

     Map<String, Object> getTestCodeDescription(String vTestCode, String sectionCode, String languageId, String performSiteCode, String facilityId, String applicationVersion) throws IOException, InterruptedException {
        String vOrderCatalog;
        Map<String, Object> getTestCodeDescriptionMap = new HashMap<>();
        TestCodeDto testDetails = rlTestCodeLangVWRepository.findTestDetails(vTestCode, sectionCode, languageId);
        String vShortName = testDetails.getLongDesc();
        String vGroupTest = testDetails.getGroupTestYn();
        String vPromptTextYn = testDetails.getPromptResultYn();
        String vPromptText = testDetails.getResultNameText();
        String vErrorWarningFlag = testDetails.getErrorWarningFlag();
        String vReferredTestYn = testDetails.getReferredTestYn();
        int vSeqNo = testDetails.getSeqNo();
        String vSpecimenTypeCode = testDetails.getSpecimenTypeCode();
        String vNumericResultYn = testDetails.getNumericResultYn();
        String vPatientMarkerYn = testDetails.getPatientMarkerYn();
        String vStat = testDetails.getStatus();
        String vReflexTestYn = testDetails.getReflexTestYn();
        String detailblkNdStatus = testDetails.getDetailblkNdStatus();
        String vSystemDefinedYn = testDetails.getSystemDefinedYn();
        String vIntervalTestYn = testDetails.getIntervalTestYn();
        String vSystemDefinedInd = testDetails.getSystemDefinedInd();
        String vAliquotYn = testDetails.getAliquotLabelYn();
        int vNoOfAliquots = testDetails.getNoOfAliquotLabels();
        String vSlideYn = testDetails.getSlideLabelYn();
        int vNoOfSlides = testDetails.getNoOfSlideLabels();
        String vInhibitYn = testDetails.getInhibitReportYn();
        int vRoPeriod = 0;
        String vRoUnits = null;
        String vAction = null;
        String vDeptOnlyYn = null;
        HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndHmcYn = ndHmcYnResponse.body();
        if(!YesOrNoValue.YES.getValue().equals(vSystemDefinedYn) && Variables.VAR_BTS_UNIT.equals(vSystemDefinedInd)){
            if (performSiteCode == null) {
                vStat = referralTestCodeRepository.getEffStatus(facilityId, vTestCode);
                if(vStat == null){
                    Map<String, String> checkInReferOut = checkInReferOutForVStat(vTestCode, facilityId);
                    vStat = checkInReferOut.get("vStat");
                }
            } else {
                vStat = referralTestCodeRepository.getEffStatus(facilityId, vTestCode, performSiteCode);
                if(vStat == null) {
                    Map<String, String> checkInReferOut = checkInReferOutForVStat(vTestCode, facilityId);
                    vStat = checkInReferOut.get("vStat");
                }
            }
            if(Variables.VAR_APPLICATION_VERSION.equals(applicationVersion) && YesOrNoValue.YES.getValue().equals(ndHmcYn)){
                vOrderCatalog = getOrderCatalogFromTest(vTestCode);
            }
            else{
                vOrderCatalog = getCatalogFromTests(vTestCode);
            }
            if(vOrderCatalog != null){
                if(Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)){
                    OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode = orderCatalogRepository.findOrderCatalogByCode(vOrderCatalog);
                    vRoPeriod = orderCatalogByCode.getRoPeriod();
                    vRoUnits = orderCatalogByCode.getRoUnits();
                    vAction = orderCatalogByCode.getAction();
                    vDeptOnlyYn = orderCatalogByCode.getDeptOnlyYn();
                }
                else{
                    OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode = orderCatalogRepository.findOrderCatalogByCodeWithoutBillYn(vOrderCatalog);
                    vRoPeriod = orderCatalogByCode.getRoPeriod();
                    vRoUnits = orderCatalogByCode.getRoUnits();
                    vAction = orderCatalogByCode.getAction();
                    vDeptOnlyYn = orderCatalogByCode.getDeptOnlyYn();
                }
            }
        }
        getTestCodeDescriptionMap.put("vShortName", vShortName);
        getTestCodeDescriptionMap.put("vGroupTest", vGroupTest);
        getTestCodeDescriptionMap.put("vPromptTextYn", vPromptTextYn);
        getTestCodeDescriptionMap.put("vPromptText", vPromptText);
        getTestCodeDescriptionMap.put("vErrorWarningFlag", vErrorWarningFlag);
        getTestCodeDescriptionMap.put("vReferredTestYn", vReferredTestYn);
        getTestCodeDescriptionMap.put("vSeqNo", vSeqNo);
        getTestCodeDescriptionMap.put("vSpecimenTypeCode", vSpecimenTypeCode);
        getTestCodeDescriptionMap.put("vNumericResultYn", vNumericResultYn);
        getTestCodeDescriptionMap.put("vPatientMarkerYn", vPatientMarkerYn);
        getTestCodeDescriptionMap.put("vStat", vStat);
        getTestCodeDescriptionMap.put("vReflexTestYn", vReflexTestYn);
        getTestCodeDescriptionMap.put("detailblkNdStatus", detailblkNdStatus);
        getTestCodeDescriptionMap.put("vSystemDefinedYn", vSystemDefinedYn);
        getTestCodeDescriptionMap.put("vIntervalTestYn", vIntervalTestYn);
        getTestCodeDescriptionMap.put("vSystemDefinedInd", vSystemDefinedInd);
        getTestCodeDescriptionMap.put("vAliquotYn", vAliquotYn);
        getTestCodeDescriptionMap.put("vNoOfAliquots", vNoOfAliquots);
        getTestCodeDescriptionMap.put("vSlideYn", vSlideYn);
        getTestCodeDescriptionMap.put("vNoOfSlides", vNoOfSlides);
        getTestCodeDescriptionMap.put("vInhibitYn", vInhibitYn);
        getTestCodeDescriptionMap.put("vRoPeriod", vRoPeriod);
        getTestCodeDescriptionMap.put("vRoUnits", vRoUnits);
        getTestCodeDescriptionMap.put("vAction", vAction);
        getTestCodeDescriptionMap.put("vDeptOnlyYn", vDeptOnlyYn);
        return getTestCodeDescriptionMap;
    }

    private String getOrderCatalogFromTest(String vTestCode) {
        return orderCatalogRepository.findOrderCatalog(vTestCode);
    }

    //check_in_refer_out
     Map<String, String> checkInReferOutForVStat(String vTestCode, String facilityId) {
        Map<String, String > checkInReferOutMap = new HashMap<>();
        String vStat = referredTestCodeAndDescriptionRepository.getVStat(facilityId, vTestCode);
        checkInReferOutMap.put("vStat", vStat);
        return checkInReferOutMap;
    }

    //INSERT_CROSSMATCH_TEST
     void insertCrossMatchTest(String lastTestCodeRecord, String orderId, String sectionCode, String languageId, String facilityId, String applicationVersion) throws IOException, InterruptedException {
        String vStat;
        Map<String, Object> testCodeDescription = getTestCodeDescription(lastTestCodeRecord, sectionCode, languageId, null,  facilityId, applicationVersion);
        String mStat = testCodeDescription.get("vStat") != null ? testCodeDescription.get("vStat").toString() : null;

        if(YesOrNoValue.NO.getValue().equals(mStat)){
            if(orderId != null){
                Map<String, Object> cancelCodeForSuspend = checkCancelCodeForSuspend();
                vStat = cancelCodeForSuspend.get("vStat") != null ? cancelCodeForSuspend.get("vStat").toString() : null;
                if(YesOrNoValue.NO.getValue().equals(vStat)){
                    String errorMessage = ErrorCodes.ERROR_RL7066  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7066, languageId);
                    throw new BusinessException(ErrorCodes.ERROR_RL7066, errorMessage);
                }
            } else {
                String errorMessage = ErrorCodes.ERROR_RL1019  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1019, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL1019, errorMessage);
            }
        }

        if(Variables.VAR_S.equals(mStat) && orderId == null) {
            String errorMessage = ErrorCodes.ERROR_RL1020  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, languageId);
            throw new BusinessException(ErrorCodes.ERROR_RL1020, errorMessage);
        }
    }

//GET_OR_DETAIL
    public Map<String, Object> getOrDetail( String orderId,Long specimenNo,String facilityId,String languageId,String orderTypeCode,String applicationVersion,String workStationNo) throws IOException,InterruptedException {
        String orderExistsYn = null;
        String lErrorText = null;
        String ndSectionCode=null;
        String resultMap = null;
        String vValidYn= null;

        Map<String, Object> alertButtonMap = new HashMap<>();
        alertButtonMap.put("message", null);
        alertButtonMap.put("alert", "false");

        String facilityUrl = UriComponentsBuilder
            .fromUriString(apiEndpoints.getFacility() + "api/facility/{facilityId}").buildAndExpand(facilityId)
            .toUriString();
        HttpResponse<String> paramForFacilityResponse = apiService.makeApiCallForGet(facilityUrl);
        Map<String, Object> paramForFacilityMap = objectMapper.readValue(paramForFacilityResponse.body(), Map.class);
        String regPossibleBeforeCollYn = paramForFacilityMap.get("regPossibleBeforeCollYn") == null ? "N"
            : paramForFacilityMap.get("regPossibleBeforeCollYn").toString();

        Map<String, Object> orderDetails = getOrderDetails(paramForFacilityMap, specimenNo, String.valueOf(orderId), languageId, orderTypeCode, applicationVersion, orderExistsYn);
        orderExistsYn = orderDetails.get("orderExistsYn").toString();
        String orderStatus = Objects.toString(orderDetails.get("orderStatus"), "xx");
        String orderedFacilityId = (String) orderDetails.get("orderDetails");
        String patientClass = String.valueOf(orderDetails.get("patientClass"));
        String patientId = String.valueOf(orderDetails.get("patientId"));
        String episodeNo = orderDetails.get("episodeNo") != null ? String.valueOf(orderDetails.get("episodeNo")) : null;
        String consultantCode=String.valueOf(orderDetails.get("consultantCode"));

        if ("C".equals(orderExistsYn)) {
            String errorMessage = ErrorCodes.ERROR_RL7039 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7039, languageId);
            log.error(ErrorCodes.ERROR_RL7039 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if ("N".equals(orderExistsYn)) {
            String vStatInd = null;
            orderRegisteredYn(facilityId, orderId, orderTypeCode, 1, null, lErrorText);
            if (lErrorText != null) {
                log.error("Error in order registration: {}", lErrorText);
            }
        } else if (("N".equals(regPossibleBeforeCollYn)) && (orderDetails.get("collectionDateTime") == null)) {
            String errorMessage = ErrorCodes.ERROR_RL7040 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040, languageId);
            log.error(ErrorCodes.ERROR_RL7040 + errorMessage);
            throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        } else if (orderDetails.containsKey("startDateTime")) {
            Timestamp timestamp = (Timestamp) orderDetails.get("startDateTime");
            LocalDateTime startDateTime = timestamp.toLocalDateTime();
            LocalDateTime tomorrow = LocalDate.now().plusDays(1).atStartOfDay();
            log.info("startDateTime : {},tomorrow Date :{}", startDateTime, tomorrow);
            if (startDateTime.isAfter(tomorrow)) {
                String errorMessage = ErrorCodes.ERROR_RL7041 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, languageId);
                log.error(ErrorCodes.ERROR_RL7041 + errorMessage);
                throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        }
        resultMap = checkOrderStatusType(orderStatus);
        String vOrderStatusType = resultMap;
        String episodeType = null;
        String patientDetailUrl = String.format("%sapi/patient/patient-details/%s/%s/%s/%s/%s/%s", apiEndpoints.getPatient(), patientId, patientClass, orderId, facilityId, consultantCode, languageId);
        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map<String, Object> patientDetailMap = objectMapper.readValue(patientDetailResponse.body(), Map.class);
        if (patientDetailResponse.statusCode() == HttpStatus.OK.value()) {
            episodeType = Optional.ofNullable(patientDetailMap.get("episodeTypeShort")).map(Object::toString)
                    .orElse(null);
        } else {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), patientDetailMap.get("message").toString());
        }

        if (orderId != null) {

            OrderDetailsDTO orderDetailsDTO = new OrderDetailsDTO();
            orderDetailsDTO.setOrderExistsYn(orderExistsYn);
            orderDetailsDTO.setOrderExistsYn(orderExistsYn);
            orderDetailsDTO.setOrderedFacilityId(orderedFacilityId);
            orderDetailsDTO.setLanguageId(languageId);
            orderDetailsDTO.setPatientId(patientId);
            orderDetailsDTO.setFacilityId(facilityId);
            orderDetailsDTO.setOrderTypeCode(orderTypeCode);
            orderDetailsDTO.setOrderId(orderId);
            orderDetailsDTO.setLErrorText(lErrorText);
            orderDetailsDTO.setOrderStatus(orderStatus);
            orderDetailsDTO.setVValidYn(vValidYn);
            orderDetailsDTO.setVOrderStatusType(vOrderStatusType);
            orderDetailsDTO.setAlertButtonMap(alertButtonMap);
            orderDetailsDTO.setRegPossibleBeforeCollYn(regPossibleBeforeCollYn);
            orderDetailsDTO.setOrderDetails(orderDetails);
            orderDetailsDTO.setEpisodeType(episodeType);
            orderDetailsDTO.setPatientClass(patientClass);
            orderDetailsDTO.setEpisodeNo((episodeNo != null && !episodeNo.equals("null")) ? Long.valueOf(episodeNo) : null);
            orderDetailsDTO.setSpecimenNo(specimenNo);
            orderDetailsDTO.setNdSectionCode(ndSectionCode);
            orderDetailsDTO.setWsNo(workStationNo);


            alertButtonMap =  getAlertDetails(orderDetailsDTO);
        }
//        else {
//            setNonOrderItemsOn(paramForFacilityMap, specimenNo, orderId,
//                    languageId, orderTypeCode, applicationVersion,
//                    orderExistsYn, ack);
//        }

        return alertButtonMap;
    }

    public Map<String, Object> getAlertDetails(OrderDetailsDTO orderDetailsDTO) throws IOException, InterruptedException {

        String orderExistsYn = orderDetailsDTO.getOrderExistsYn();
        String orderedFacilityId = orderDetailsDTO.getOrderedFacilityId();
        String languageId = orderDetailsDTO.getLanguageId();
        String patientId = orderDetailsDTO.getPatientId();
        String facilityId = orderDetailsDTO.getFacilityId();
        String orderTypeCode = orderDetailsDTO.getOrderTypeCode();
        String orderId = orderDetailsDTO.getOrderId();
        String lErrorText = orderDetailsDTO.getLErrorText();
        String orderStatus = orderDetailsDTO.getOrderStatus();
        String vOrderStatusType = orderDetailsDTO.getVOrderStatusType();
        Map<String, Object> alertButtonMap = orderDetailsDTO.getAlertButtonMap();
        String regPossibleBeforeCollYn = orderDetailsDTO.getRegPossibleBeforeCollYn();
        Map<String, Object> orderDetails = orderDetailsDTO.getOrderDetails();
        String episodeType = orderDetailsDTO.getEpisodeType();
        String patientClass = orderDetailsDTO.getPatientClass();
        Long episodeNo = orderDetailsDTO.getEpisodeNo();
        Long specimenNo = orderDetailsDTO.getSpecimenNo();
        String ndSectionCode = orderDetailsDTO.getNdSectionCode();

        
        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
        Map<String, Object> regPossBeforeCollYnValue = objectMapper.readValue(response.body(), Map.class);
        String regPossBeforeCollYn = regPossBeforeCollYnValue.get("regPossibleBeforeCollYn") == null ? "N" : regPossBeforeCollYnValue.get("regPossibleBeforeCollYn").toString();

        
        String orFacilityId = null;
        if (orderedFacilityId != null) {
            orFacilityId = orderedFacilityId;
        }

        if ("C".equals(orderExistsYn)) {
            String errorMessage = ErrorCodes.ERROR_RL7039 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7039, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        } else if ("N".equals(orderExistsYn)) {
            orderRegisteredYn(facilityId, orderId, orderTypeCode, 1, null, lErrorText);
            if (lErrorText != null) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND),lErrorText);
            }
        } else if (("N".equals(regPossBeforeCollYn) && orderDetails.get("collectionDateTime")  == null)) {
            String errorMessage = ErrorCodes.ERROR_RL7040 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        } else if (((Date) orderDetails.get("startDateTime")).after(new Date(System.currentTimeMillis() + 86400000))) {
			log.info("startDateTime : {},tomorrow Date :{}", (Date) orderDetails.get("startDateTime"),
					new Date(System.currentTimeMillis() + 86400000));
            String errorMessage = ErrorCodes.ERROR_RL7041 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        } else {
            checkValidYn(orderStatus,vOrderStatusType,languageId);
            String vType = getOrderCodesHdr(vOrderStatusType);
            if ("X".equals(vType)) {
                String altermessage= getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7161, languageId);
                alertButtonMap.put("message", altermessage);
                alertButtonMap.put("alert", "true");
            } else if ("R".equals(vType)) {
                String errorMessage = ErrorCodes.ERROR_RL7042 + "- "
                        + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7042, languageId);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
            } else if ("C".equals(vType)) {
                String errorMessage = ErrorCodes.ERROR_RL3245 + "- "
                        + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3245, languageId);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
            }
        }

        getPatientId(episodeType, String.valueOf(episodeNo), patientId, facilityId, languageId);
        validateEpisodeNo(orderId, patientClass,episodeNo, facilityId, patientId,languageId, orderDetailsDTO.getWsNo() );
        checkPreviousSpecimen(patientId, String.valueOf(specimenNo), facilityId, ndSectionCode);;
        return alertButtonMap;
    }
    public void checkValidYn(String orderStatus, String vOrderStatusType, String languageId){
        String vValidYn = null;
        if (orderStatus != null) {
            vValidYn = vOrderStatusType;
            if ("N".equals(vValidYn)) {
                String errorMessage = ErrorCodes.ERROR_RL3244 + "- "
                        + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
            }
        }
    }
    public List<ItemPropertyDTO> setNonOrderItemsOn(Map<String, Object> paramForFacility, Long specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, String orderExistsYn, Boolean ack) {
        List<ItemPropertyDTO> items = new ArrayList<>();
        Map<String,Object>  itemproperties = new HashMap<>();
        itemproperties.put("EPISODE_NO", new ItemPropertyDTO(true,true,true,true));
        // Initialize item properties Map
        Map<String, ItemPropertyDTO> itemProperties = new HashMap<>();

// Populate the itemProperties map
        itemProperties.put("EPISODE_NO", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("EPISODE_TYPE", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("TFR_VISIT_NO", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("HEADERBLK.PATIENT_ID", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("SOURCE_CODE", new ItemPropertyDTO(true, true, true, true));

        itemProperties.put("CONSULTANT_CODE", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("REF_SPECIMEN_NO", new ItemPropertyDTO(true, true, true, true));

        itemProperties.put("SPECIMEN_TYPE_CODE", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("URGENT_INDICATOR", new ItemPropertyDTO(true, true, true, true));

        itemProperties.put("REQUEST_COMMENT_DESC1", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("REQUEST_COMMENT_DESC2", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("REQUEST_COMMENT_DESC3", new ItemPropertyDTO(true, true, true, true));

        itemProperties.put("REQUEST_COMMENT_CODE1", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("REQUEST_COMMENT_CODE2", new ItemPropertyDTO(true, true, true, true));
        itemProperties.put("REQUEST_COMMENT_CODE3", new ItemPropertyDTO(true, true, true, true));

        itemProperties.put("headerblk.perform_site_code", new ItemPropertyDTO(true, true, true, true));


        Map<String, Object> orderDetaillMap = getOrderDetails(paramForFacility, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, orderExistsYn);

        String ndSpecColltdDateTimeStatus = (String) orderDetaillMap.get("collectionDateTime");
        if ("FALSE".equals(ndSpecColltdDateTimeStatus)) {
            itemProperties.put("HEADERBLK.ND_SPEC_COLLTD_DATE_TIME", new ItemPropertyDTO(true, true, true, true));
        }

        return items;
    }

    //get_order_codes_hdr
    public String getOrderCodesHdr(String orderStatusType) {
        String type = null;

        try {
            if ("60".equals(orderStatusType)) {
                type = "C";
            } else if ("55".equals(orderStatusType)) {
                type = "A";
            } else if (orderStatusType != null && orderStatusType.matches("99|93|95|96|97")) {
                type = "X";
            } else if ("25".equals(orderStatusType)) {
                type = "R";
            }
        } catch (Exception e) {
            log.error("Error occurred in getOrderCodesHdr");
        }

        return type;
    }

    //check_order_status_type
    public String checkOrderStatusType(String statusCode) {
        log.info("Checking order status Type for statusCode: {}", statusCode);

        String statusType = null;
        String validYn = "N";

        statusType = orderStatusCodeRepository.findOrderStatusTypeByStatusCode(statusCode);
        log.info("Fetched statusCode: {}", statusType);

        if (statusType == null) {
            validYn = "N";
        } else {
            log.warn("No data found for statusCOde: {}, setting validYn to 'N'",  statusCode);
            validYn = "Y";
        }

        log.info("Returning response with statusType: {}, validYn: {}", statusType, validYn);
        return validYn;
    }

    //CHECK_PREVIOUS_SPECIMEN
    public String checkPreviousSpecimen(String patientId, String specimenNo, String facilityId, String ndSectionCode) {

        int count = rlRequestHeaderRepository.countPreviousSpecimens(patientId, specimenNo, facilityId, ndSectionCode);

        if (count > 0) {
            return "OLD REQUEST(S) PRESENT";
        }
        return null;
    }

    public Map<String, String> validationForPatientId(String appVersion, String languageId,
        String specimenNo,
        String facilityId) throws IOException, InterruptedException {
        String patientId = null;
        String sex = null;
        Map<String, String> returnMap = new HashMap<>();
        Map<String, Object> screenUnitDet = getScreenUnitDetails(specimenNo, facilityId);
        String ndBtBdIndicator =
            screenUnitDet != null && (String) screenUnitDet.get("lkBtBdIndicator") != null
                ? (String) screenUnitDet.get("lkBtBdIndicator") : "BD";
        HttpResponse<String> ndHmcYnResponse = apiService
            .makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndHmcYn = ndHmcYnResponse.body();
        try {
            if ("BD".equals(ndBtBdIndicator)) {
                boolean isVersionMatch =
                    APPLICATION_VERSION.equals(appVersion);
                boolean isNdHmcYnN = "N".equals(ndHmcYn);
                if (isVersionMatch && isNdHmcYnN) {
                    patientId = smMessageRepository.findScreenDonorId();
                    Map<String, String> patientIdDet = fetchPatientIdForBDCase(patientId,
                        languageId);
                    sex = patientIdDet != null ? (String) patientIdDet.get("sex") : null;
                }
            } else {
                Optional<String> patientIdOpt = patientMasterRepository.findScreenPatientId();
                if (patientIdOpt.isEmpty()) {
                    String errorMessage = ErrorCodes.ERROR_RL7076 + "- "
                        + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7076, languageId);
                    throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
                }
            }
            returnMap.put("sex", sex);
            return returnMap;
        } catch (Exception e) {
            log.error("Error occurred while validating patient ID: {}", e.getMessage(), e);
            String errorMessage = ErrorCodes.ERROR_RL7077 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7077, languageId);
            returnMap.put("patientIdNullAlert", errorMessage);
            return returnMap;
        }
    }

    public Map<String, String> fetchPatientIdForBDCase(String patientId, String languageId) {
        String sex = null;
        String nationalityCode = null;
        Map<String, String> returnMap = new HashMap<>();

        if (patientId == null) {
            String errorMessage = ErrorCodes.ERROR_RL7074 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7074, languageId);
            returnMap.put("patientIdNullAlert", errorMessage);
        }
        if (patientId == null) {
            String errorMessage = ErrorCodes.ERROR_RL7075 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7075, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }
        Map<String, Object> data = patientMasterRepository.findPatientDetailsById(patientId);
        if (data != null) {
            sex = (String) data.get("sex");
            nationalityCode = (String) data.get(NATIONALITY_CODE);
        }
        returnMap.put("sex", sex);
        returnMap.put(NATIONALITY_CODE, nationalityCode);
        return returnMap;
    }

    public Map<String, Object> getScreenUnitDetails(String specimenNo, String facilityId) {
        List<Object[]> results = patientMasterRepository.findScreenUnitDetails(specimenNo,
            facilityId);
        Map<String, Object> unitDetails = new HashMap<>();

        for (Object[] row : results) {
            unitDetails.put("patDonorId", row[3]);
            unitDetails.put("btBdIndicator", row[4]);
            unitDetails.put("lkBtBdIndicator", row[4]);
            unitDetails.put("lkDonorId", row[3]);
        }
        return unitDetails;
    }

    // Trigger Name: KeyNextItem
    public void keyNextItem(String episodeType, String languageId){
        String messageText = null;
        if (List.of(Variables.VAR_I, Variables.VAR_O).contains(episodeType)) {
            episodeType = Variables.VAR_R;
            String errorMessage = ErrorCodes.ERROR_RL7085 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7085, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }

        if (List.of(Variables.VAR_H,Variables.VAR_R).contains(episodeType)){
            //go item -> headerblk.patient_id
            String prevSpecPresent = null;
        }
    }

    // Procedure Name: When-List-Changed
    @Override
    public Map<String, Object> whenListChanged(WhenListChangedDTO request) throws IOException, InterruptedException {
        String episodeType = Optional.ofNullable(request.getEpisodeType()).orElse(Variables.VAR_R);
        String orderId = request.getOrderId();
        String sourceType = switch (episodeType) {
            case Variables.VAR_I -> Variables.VAR_W;
            case Variables.VAR_O -> Variables.VAR_C;
            case Variables.VAR_H, Variables.VAR_R -> Variables.VAR_E;
            default -> request.getSourceType();
        };

        if (List.of(Variables.VAR_I, Variables.VAR_O).contains(request.getEpisodeType())) {
            String errorMessage = ErrorCodes.ERROR_RL7085 + "- " +
                    getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7085, request.getLanguageId());
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }

        Map<String, Object> itemProperties = new HashMap<>();

        if (List.of(Variables.VAR_I, Variables.VAR_O).contains(episodeType)) {
            itemProperties.put(Variables.VAR_PATIENT_ID, new ItemPropertyDTO(true, false, true, true));
            if (orderId != null) {
                itemProperties.put(Variables.VAR_EPISODE_NO, new ItemPropertyDTO(true, true, true, true));
                itemProperties.put(Variables.VAR_TRF_VISIT_NO, new ItemPropertyDTO(true, true, true, true));
            }
            if (request.getFacilityId().isBlank()) {
                Map<String, Object> patientEncOrdDetails = patientEncOrdDetails(request);
                itemProperties.put("facilityId", patientEncOrdDetails);
            }
            itemProperties.put(Variables.VAR_REF_SPECIMEN_NO, new ItemPropertyDTO(false, false, false, false));
        } else {
            boolean orderNotNull = orderId != null;
            itemProperties.put(Variables.VAR_EPISODE_NO, new ItemPropertyDTO(orderNotNull, orderNotNull, orderNotNull, false));
            itemProperties.put(Variables.VAR_TRF_VISIT_NO, new ItemPropertyDTO(false, false, false, false));
            if (orderNotNull && episodeType.equals(Variables.VAR_R)) {
                itemProperties.put(Variables.VAR_REF_SPECIMEN_NO, new ItemPropertyDTO(true, true, true, false));
            }
        }
        return itemProperties;
    }


    // PATIENT_ENC_ORD_DETAILS
     Map<String, Object> patientEncOrdDetails(WhenListChangedDTO request) throws IOException, InterruptedException {
        Map<String, Object> itemProperties = new HashMap<>();

        String patientId = request.getPatientId();
        String episodeType = request.getEpisodeType();
        String episodeId = request.getEpisodeId();
        String visitId = request.getVisitId();
        String performSiteCode = null;

        Map<String, Object> referralResponse = fetchReferralDetails(request);

        String tranType = (String) referralResponse.get("TrainingType");
        String globalLkSelected = (String) referralResponse.get("lkSelected");

        if (!Variables.VAR_ENC.equals(tranType)) {
            handleGetOrderTypeCode(request, tranType);
            return itemProperties;
        }

        if (Variables.VAR_Y.equals(globalLkSelected)) {
            performSiteCode = (String) referralResponse.get("performSiteCode");
            patientId = getOrDefault(referralResponse.get("patientId"), patientId);
            episodeId = getOrDefault(referralResponse.get("episodeId"), episodeId);
            visitId = getOrDefault(referralResponse.get("visitId"), visitId);

            // go item & do_key
            keyNextItem(episodeType, request.getLanguageId());
        }

        if (performSiteCode != null) {
            String performSiteDescription = fetchPerformSiteDescription(request, performSiteCode);
            String vStat = getVStat(request, performSiteCode);

            handleVStatErrors(vStat, request);

            boolean isGlobalLkSelected = Variables.VAR_Y.equals(globalLkSelected);
            itemProperties.put(Variables.VAR_FACILITY_ID, new ItemPropertyDTO(!isGlobalLkSelected, !isGlobalLkSelected, false, false));
            itemProperties.putAll(enableDisableEncounterType(isGlobalLkSelected ? Variables.VAR_D : Variables.VAR_E));
            if (!isGlobalLkSelected) episodeType = null;
        }

        return itemProperties;
    }

    // Utility method to avoid repetitive null checks
    private String getOrDefault(Object value, String defaultValue) {
        return value != null ? value.toString() : defaultValue;
    }


    // Helper method to fetch referral details
     Map<String, Object> fetchReferralDetails(WhenListChangedDTO request) throws IOException, InterruptedException {
        String getSelectReferralUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getPatient()
                        + "api/patient/selectReferral/{patientId}/{episodeType}/{episodeId}/{visitId}/{facilityId}/{performSiteCode}/{languageId}/{specimenNumber}/{applicationVersion}/{sectionCode}")
                .buildAndExpand(
                        request.getPatientId(), request.getEpisodeType(), request.getEpisodeId(),
                        request.getVisitId(), request.getFacilityId(), null,
                        request.getLanguageId(), request.getSpecimenNo(),
                        request.getApplicationVersion(), request.getSectionCode()
                ).toUriString();

        HttpResponse<String> getSelectReferralResponse = apiService.makeApiCallForGet(getSelectReferralUrl);
        return objectMapper.readValue(getSelectReferralResponse.body(), Map.class);
    }

    // Helper method to fetch perform site description
     String fetchPerformSiteDescription(WhenListChangedDTO request, String performSiteCode) throws IOException, InterruptedException {
        String getPerformSiteDescriptionUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getFacility()
                        + "/{facilityId}/{languageId}/{sectionCode}/{performSiteCode}/{ndLocAccessType}/{userId}")
                .buildAndExpand(
                        request.getFacilityId(),
                        request.getLanguageId(),
                        request.getSectionCode(),
                        performSiteCode,
                        request.getNdLocAccessType(),
                        request.getUserId()
                ).toUriString();

        HttpResponse<String> getSiteDescription = apiService.makeApiCallForGet(getPerformSiteDescriptionUrl);
        Map<String, Object> getSiteDescriptionResponse = objectMapper.readValue(getSiteDescription.body(), Map.class);
        return (String) getSiteDescriptionResponse.get("performSiteDescription");
    }

    // Helper method to handle vStat errors
     void handleVStatErrors(String vStat, WhenListChangedDTO request) {
        if (Variables.VAR_N.equals(vStat) || Variables.VAR_S.equals(vStat) || Variables.VAR_Z.equals(vStat)) {
            String errorCode = switch (vStat) {
                case Variables.VAR_N -> ErrorCodes.ERROR_RL6028;
                case Variables.VAR_S -> ErrorCodes.ERROR_RL6029;
                case Variables.VAR_Z -> ErrorCodes.ERROR_RL6033;
                default -> Variables.VAR_UNKNOWN_ERROR;
            };
            String errorMessage = errorCode + "- " + getErrorMessageByErrorCode(errorCode, request.getLanguageId());
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
        }
    }

    // Helper method to handle other transaction types
     void handleGetOrderTypeCode(WhenListChangedDTO request, String tranType) throws IOException, InterruptedException {
        if (tranType.equals(Variables.VAR_ORD)) {
            Map<String, Object> orderType = getOrderTypeCode(request.getSectionCode());
            String orderTypeCode = (String) orderType.get("orderTypeCode");

            fetchRegistrationDetailsThroughHospitalOrder(
                    Long.valueOf(request.getSpecimenNo()), request.getOrderId(), request.getLanguageId(),
                    orderTypeCode, request.getApplicationVersion(), request.getFacilityId(),
                    request.getSectionCode(), false, request.getUserId(), request.getWorkStationNo()
            );
        } else if (tranType.equals(Variables.VAR_EXT) || tranType.equals(Variables.VAR_EXR) || tranType.equals(Variables.VAR_NEW)) {
            // LKUP_EXTERNAL_PATIENT_DETAILS (POUN KUMAR WORKING ON IT)
        }
    }

    // Helper method to get vStat
     String getVStat(WhenListChangedDTO request, String performSiteCode) throws IOException, InterruptedException {
        String getPerformSiteDescriptionUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getFacility()
                        + "/{facilityId}/{languageId}/{sectionCode}/{performSiteCode}/{ndLocAccessType}/{userId}")
                .buildAndExpand(
                        request.getFacilityId(),
                        request.getLanguageId(),
                        request.getSectionCode(),
                        performSiteCode,
                        request.getNdLocAccessType(),
                        request.getUserId()
                ).toUriString();

        HttpResponse<String> getSiteDescription = apiService.makeApiCallForGet(getPerformSiteDescriptionUrl);
        Map<String, Object> getSiteDescriptionResponse = objectMapper.readValue(getSiteDescription.body(), Map.class);
        return (String) getSiteDescriptionResponse.get("vStat");
    }


    //enable_dable_encounter_type_no
    public Map<String, Object> enableDisableEncounterType(String vMode) {
        Map<String, Object> itemProperties = new HashMap<>();
        if (!vMode.equals(Variables.VAR_D)) {
            itemProperties.put(Variables.VAR_EPISODE_TYPE, new ItemPropertyDTO(false, false, false, false));
            itemProperties.put(Variables.VAR_EPISODE_NO, new ItemPropertyDTO(false, false, false, false));
            itemProperties.put(Variables.VAR_TRF_VISIT_NO, new ItemPropertyDTO(false, false, false, false));
        }
        else {
            itemProperties.put(Variables.VAR_EPISODE_TYPE, new ItemPropertyDTO(true, true, true, true));
            itemProperties.put(Variables.VAR_EPISODE_NO, new ItemPropertyDTO(true, true, true, true));
            itemProperties.put(Variables.VAR_TRF_VISIT_NO, new ItemPropertyDTO(true, true, true, true));
        }
        return itemProperties;
    }

    //Procedure Name : GET_PATIENT_NUMBER
    @Transactional
    public String getPatientNumber(String sourceCode, String languageId) {
        String donorId = null;
        Optional<BdDonorMast> donorOptional = bdDonorMastRepository.findByDonorId(donorId);
        String patientNo = donorOptional.map(BdDonorMast::getPatientId).orElse(null);

        if (patientNo.isEmpty() || patientNo.isBlank()) {
            Object[] values = rlParamRepository.findRlParamValues();
            String genReflPatIdYn = values[0] instanceof String genReflPatId ? genReflPatId : "";
            Integer nextReferralPatId = values[1] instanceof Integer nextRefPatId ? nextRefPatId : 1;
            String refrlPatSeries = values[2] instanceof String refPatSeries ? refPatSeries : "";
            String patientIdLength = values[3] instanceof String patIdLength ? patIdLength : "0";

            if (Variables.VAR_Y.equals(genReflPatIdYn)) {
                patientNo = refrlPatSeries + String.format(Variables.FORMAT_ZERO_PADDING + (Integer.parseInt(patientIdLength) - refrlPatSeries.length()) +
                        Variables.VAR_D_LOWERCASE, nextReferralPatId != null ? nextReferralPatId : 1);
                rlParamRepository.updateNextReferralPatId(nextReferralPatId != null ? nextReferralPatId + 1 : 2);
            } else {
                RlReferral refPrefix = rlReferralRepository.findByReferralCode(sourceCode)
                        .orElseThrow(() -> {
                            String errorMessage = ErrorCodes.ERROR_RL7037 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7037, languageId);
                            return new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
                        });
                String referralNextNumStr = String.valueOf(bdParamRepository.findTopByOrderByReferralNextNumAsc());
                Integer referralNextNum = Integer.parseInt(referralNextNumStr);
                String lRefPrefix = refPrefix.getReferralPrefix();

                int paddingLength = Math.max(9 - lRefPrefix.length(), 0);
                patientNo = lRefPrefix + Variables.VAR_D_UPPERCASE + String.format(Variables.FORMAT_ZERO_PADDING +
                        paddingLength + Variables.VAR_D_LOWERCASE, referralNextNum);

                bdParamRepository.updateReferralNextNum(referralNextNum != null ? referralNextNum + 1 : 2);
            }
        }
        return patientNo;
    }


    // Procedure Name: BL_PROC_ITEM_VALIDATIONS_MP.GET_RF_FIN_DTLS
    private Map<String, Object> getRfFinDetails(String patientId) {
        String procedureCall = "{call BL_PROC_ITEM_VALIDATIONS_MP.GET_RF_FIN_DTLS(?, ?, ?, ?)}";
        return jdbcTemplate.execute(connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setString(1, patientId);

            callableStatement.registerOutParameter(2, Types.VARCHAR);
            callableStatement.registerOutParameter(3, Types.VARCHAR);
            callableStatement.registerOutParameter(4, Types.VARCHAR);
            return callableStatement;

        }, (CallableStatement callableStatement) -> {
            callableStatement.execute();
            Map<String, Object> response = new HashMap<>();
            response.put("errorCode", callableStatement.getString(2));
            response.put("sysMessageId", callableStatement.getString(3));
            response.put("errorText", callableStatement.getString(4));

            return response;
        });
    }



    /**
     * Procedure : Populate_Section_For_Selection
     * Populates section details for selection based on given parameters.
     *
     * @param iSpecUnitFlag    Indicator for specimen unit.
     * @param specimenNo       Specimen number.
     * @param facilityId       Facility identifier.
     * @param vBdBtIndicator   Indicator for BT or BD processing.
     * @param globalLkProductCode Global product code.
     * @param languageId       Language identifier for error messages.
     * @return A map containing section count and possible alert messages.
     * @throws BusinessException If validation or record processing fails.
     */
     Map<String, Object> populateSectionForSelection(String iSpecUnitFlag, String specimenNo, String facilityId,
                                                            String vBdBtIndicator, String globalLkProductCode, String languageId) {
        Map<String, Object> result = new HashMap<>();
        String rgName = "Unit_Sect_Rg";

        if (Variables.VAR_BT.equals(vBdBtIndicator) || Variables.VAR_BD.equals(vBdBtIndicator)) {
            int sectionCount = processRecordGroup(rgName, specimenNo, globalLkProductCode, facilityId, languageId);
            result.put("lSectionCountPkg", sectionCount);
        }

        if (Variables.VAR_B.equals(iSpecUnitFlag) || Variables.VAR_U.equals(iSpecUnitFlag)) {
            String errorText = processOrderValidation(iSpecUnitFlag, specimenNo, facilityId, languageId);
            if (errorText != null) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                        errorText + "- " + getErrorMessageByErrorCode(errorText, languageId));
            }
        }

        return result;
    }

    /**
     * Processes and manages the record group for a given section.
     *
     * @param rgName               Name of the record group.
     * @param specimenNo           Specimen number.
     * @param globalLkProductCode  Global product code.
     * @param facilityId           Facility identifier.
     * @param languageId           Language identifier for error messages.
     * @return The total count of records in the section.
     * @throws BusinessException If record processing fails.
     */
     int processRecordGroup(String rgName, String specimenNo, String globalLkProductCode, String facilityId, String languageId) {
        boolean groupExists = groupService.recordGroupExists(rgName);
        if (groupExists) {
            groupService.deleteAllRecordRow(rgName);
        } else {
            List<Object[]> recordGroupData = sectionDetailRepository.createRecordGroupForUnitSectRg(specimenNo, globalLkProductCode, facilityId);
            for (Object[] value : recordGroupData) {
                RecordRow recordRow = new RecordRow();
                recordRow.addColumn(value[0].toString(), ColumnType.STRING, 10);
                recordRow.addColumn(value[1].toString(), ColumnType.STRING, 10);
                groupService.createRecordGroup(rgName, recordRow);
            }
        }
        int rowCount = groupService.getTotalRowCount(rgName);
        if (rowCount != 0 && rowCount != 1403) {
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                    ErrorCodes.ERROR_RL7072 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7072, languageId));
        }
        return rowCount;
    }

    /**
     * Validates order details based on specimen and facility identifiers.
     *
     * @param iSpecUnitFlag  Indicator for specimen unit.
     * @param specimenNo     Specimen number.
     * @param facilityId     Facility identifier.
     * @param languageId     Language identifier for error messages.
     * @return The error code if validation fails, otherwise null.
     */
     String processOrderValidation(String iSpecUnitFlag, String specimenNo, String facilityId, String languageId) {
        if (Variables.VAR_B.equals(iSpecUnitFlag)) {
            String[] orderStatus = new String[4];
            getOrderStatusType(Variables.VAR_APPLICATION_VERSION, Variables.VAR_REG, orderStatus);

            String orderId = orderHistoryRepository.findOrderIdBySpecimenNoAndFacilityId(specimenNo, facilityId);
            String orderExistStatus = (orderId == null) ? YesOrNoValue.NO.getValue() : checkOrderCancelled(orderId, YesOrNoValue.YES.getValue(), orderStatus);

            if (Variables.VAR_C.equals(orderExistStatus)) {
                return ErrorCodes.ERROR_RL7039;
            }
            return orderRegisteredYn(facilityId, null, null, 1, Long.parseLong(specimenNo), null);
        } else if (Variables.VAR_U.equals(iSpecUnitFlag)) {
            return ErrorCodes.ERROR_RL7056;
        }
        return null;
    }

    /* PROCEDURE NAME : BL_INTERFACE_DETAIL_INSERT */
    /**
     * Inserts BL Interface Details for the provided {@link BlInterfaceDetailsDTO}.
     * This method performs the following steps:
     * <ul>
     *     <li>Retrieves referral details using the source code.</li>
     *     <li>Checks if BL is installed and fetches episode type and order catalog information.</li>
     *     <li>Processes service panel and service string details based on catalog indicator.</li>
     *     <li>Determines test catalog code and processes interfaced records.</li>
     * </ul>
     *
     * @param blInterfaceDetailsDto the DTO containing BL interface details
     * @throws ParseException if there is an issue while parsing date or related information
     */
    @Override
    public void blInterfaceDetailsInsert(BlInterfaceDetailsDTO blInterfaceDetailsDto) throws ParseException, DataAccessException {
        log.info("Starting BL interface details insertion for specimenNo: {}, facilityId: {}",
                blInterfaceDetailsDto.getSpecimenNo(), blInterfaceDetailsDto.getFacilityId());

        Map<String, Object> blReferralData = getBlReferralDetails(blInterfaceDetailsDto.getSourceCode());
        blInterfaceDetailsDto.setVRelexYn(YesOrNoValue.NO.getValue());

        String ndPanelStr = null;
        String chgPostMode = blReferralData.get("chargePostingMode") != null
                ? blReferralData.get("chargePostingMode").toString()
                : null;
        String linkedPatientId = blReferralData.get("linkedPatientId") != null
                ? blReferralData.get("linkedPatientId").toString()
                : null;

        if (blInterfaceDetailsDto.getPBlInstalled().equalsIgnoreCase("Y")) {

            String blEpisodeType = orderHistoryRepository.findEpisodeTypeBySpecimenAndFacility(
                    blInterfaceDetailsDto.getSpecimenNo(),
                    blInterfaceDetailsDto.getFacilityId());
            blInterfaceDetailsDto.setBlEpisodeType(blEpisodeType);

            OrderCatalogResponseDTO catalogResponse = processOrderCatalog(blInterfaceDetailsDto);

            if (catalogResponse.getServPanelInd().equalsIgnoreCase("S")
                    || catalogResponse.getServPanelInd().equalsIgnoreCase("L")) {

                log.debug("Service panel indicator: {}", catalogResponse.getServPanelInd());

                if (blInterfaceDetailsDto.getNdOrderId() == null) {
                    blInterfaceDetailsDto.setLTestCatalogCode(blInterfaceDetailsDto.getTestCode());
                } else {
                    blInterfaceDetailsDto.setLTestCatalogCode(blInterfaceDetailsDto.getCatalogCode());
                }

                if (blInterfaceDetailsDto.getEpisodeType().equalsIgnoreCase("R")
                        && "B".equalsIgnoreCase(chgPostMode)) {
                    blInterfaceDetailsDto.setPatientId(linkedPatientId);
                    blInterfaceDetailsDto.setEpisodeNo(0);
                    blInterfaceDetailsDto.setTfrVisitNo(0);
                    log.debug("Charge post mode is B and episode type is R. Setting patientId, episodeNo and tfrVisitNo.");
                }

                ServicePanelDetailsResponsDTO servicePanelResponse = null;
                String vPanelStr = null;

                servicePanelResponse = processServicePanel(blInterfaceDetailsDto, catalogResponse);

                if (Variables.VAR_S.equalsIgnoreCase(catalogResponse.getServPanelInd())) {
                    if (blInterfaceDetailsDto.getVRelexYn().equalsIgnoreCase(YesOrNoValue.NO.getValue())) {
                        if (ndPanelStr == null) {
                            ndPanelStr = servicePanelResponse.getPanelStr();
                        }
                    } else {
                        ndPanelStr = servicePanelResponse.getPanelStr();
                    }
                    servicePanelResponse = getServiceStringDetailsNew(ndPanelStr);
                    log.debug("Processed service string details for panelStr: {}", ndPanelStr);
                }

                String testCatalogCode = determineTestCatalogCode(blInterfaceDetailsDto, catalogResponse);
                processInterfacedRecords(blInterfaceDetailsDto, catalogResponse, vPanelStr, testCatalogCode, servicePanelResponse);
            }
        }

        log.debug("Completed BL interface details insertion for specimenNo: {}", blInterfaceDetailsDto.getSpecimenNo());
    }


    /**
     * Retrieves billing referral details based on the provided referral code and performs validation
     * checks to determine if any error conditions are met.
     *
     * <p>This method fetches billing-related information such as charge posting mode, linked patient ID,
     * billing group ID, billing class code, and customer code from the repository using the referral code.
     * Based on the charge posting mode and the presence or absence of required fields, specific error
     * conditions are evaluated and added to the response map if necessary.</p>
     *
     * @param referralCode the unique code identifying the referral record
     * @return a {@link Map} containing billing details; if any validation fails, it includes
     *         "errorCode" and "errorText" entries to indicate the specific error
     */
    Map<String, Object> getBlReferralDetails(String referralCode){

        Map<String, Object> billingDetails = blAmReferralRepository.findChargePostingMode(referralCode);
        String pChgPostMode = billingDetails.get("chargePostingMode")!= null?  billingDetails.get("chargePostingMode").toString():null;
        String linkedPatientId = billingDetails.get("linkedPatientId")!= null?  billingDetails.get("linkedPatientId").toString():null;
        String billingGroupId =  billingDetails.get("billingGroupId")!= null?  billingDetails.get("billingGroupId").toString():null;
        String billingClassCode =  billingDetails.get("billingClassCode")!= null?  billingDetails.get("billingClassCode").toString():null;
        String customerCode =  billingDetails.get("custCode")!= null?  billingDetails.get("custCode").toString():null;

        String btBdIndicator = "BD"; // NEED TO FIND VALUE OF THIS VARIABLE IN FORMS


        Map<String, Object> errorMap  = new HashMap<>();

        if(Variables.VAR_B.equalsIgnoreCase(pChgPostMode) && linkedPatientId == null){
            errorMap.put("errorCode", 10);
            errorMap.put("errorText", "RL7110");
        }

        if(Variables.VAR_A.equalsIgnoreCase(pChgPostMode) && (billingGroupId == null || billingClassCode == null || customerCode == null)){
            errorMap.put("errorCode", 10);
            errorMap.put("errorText", "RL7111");
        }

        if(billingDetails == null || billingDetails.isEmpty()){
                if(btBdIndicator.equalsIgnoreCase("BD") || btBdIndicator.equalsIgnoreCase("BT")){
                    billingDetails.put("chargePostingMode", "X");
                }else{
                    errorMap.put("errorCode", 10);
                    errorMap.put("errorText", "RL7112");
                }
        }
        return billingDetails;
    }

    OrderCatalogResponseDTO processOrderCatalog(BlInterfaceDetailsDTO blInterfaceDetailsDto) {
        OrderCatalogRequestDTO requestDto = OrderCatalogRequestDTO.builder()
                .moduleId(Variables.VAR_RL)
                .itemCode(blInterfaceDetailsDto.getTestCode())
                .episodeType(blInterfaceDetailsDto.getBlEpisodeType()==null?blInterfaceDetailsDto.getEpisodeType():blInterfaceDetailsDto.getBlEpisodeType())
                .languageId(blInterfaceDetailsDto.getLanguageId())
                .build();

        OrderCatalogResponseDTO response = getOrderCatalogDetailsNew(requestDto);
        if (response.getErrorText() != null || response.getErrCode() != null || response.getSysMessageId() != null) {
            log.error("Failed to fetch order catalog details");
        }
        return response;
    }

    ServicePanelDetailsResponsDTO processServicePanel(BlInterfaceDetailsDTO blInterfaceDetailsDto, OrderCatalogResponseDTO catalogResponseDto) throws ParseException, DataAccessException {

        ServicePanelDetailsResponsDTO servicePanelDetailsResponsDTO = new ServicePanelDetailsResponsDTO();

        servicePanelDetailsResponsDTO = getServicePanelDetailsNew(buildServicePanelRequest(blInterfaceDetailsDto, catalogResponseDto));

        if(blInterfaceDetailsDto.getVRelexYn().equalsIgnoreCase(YesOrNoValue.YES.getValue())){
            servicePanelDetailsResponsDTO =  getServicePanelDetails(buildServicePanelRequest(blInterfaceDetailsDto, catalogResponseDto));
        }
        return  servicePanelDetailsResponsDTO;
    }

     ServicePanelDetailsRequestDTO buildServicePanelRequest(BlInterfaceDetailsDTO dto, OrderCatalogResponseDTO catalogResponse) throws ParseException {
        String reasonCode = rlRequestDetailsRepository.findReasonCodeBySpecimenNo(dto.getSpecimenNo());

        return ServicePanelDetailsRequestDTO.builder()
                .facilityId(dto.getFacilityId())
                .moduleId(Variables.VAR_RL)
                .key(dto.getSpecimenNo())
                .keyLineNo(dto.getVNdLineNum())
                .episodeType(dto.getEpisodeType())
                .patientId(dto.getPatientId())
                .episodeId(String.valueOf(dto.getEpisodeNo()))
                .visitId(String.valueOf(dto.getTfrVisitNo()))
                .encounterId(null)
                .acctSeqNo(null)
                .serviceDate(new Date())
                .itemCode(catalogResponse.getOrderCatalogCode())
                .servPanelInd(catalogResponse.getServPanelInd())
                .servPanelCode(catalogResponse.getServPanelCode())
                .servQty(1)
                .chargeBasedAmt(null)
                .practStaffInd(Variables.VAR_P)
                .practStaffId(dto.getConsultantCode())
                .actionReasonCode(reasonCode)
                .languageId(dto.getLanguageId())
                .build();
    }

    private String processBillingPanel() {
        String vStat = recGroupExist("BILLING_PANEL") ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
        return YesOrNoValue.YES.getValue().equals(vStat) ? fetchRecGroup("BILLING_PANEL") : null;
    }

    String determineTestCatalogCode(BlInterfaceDetailsDTO blInterfaceDetailsDto, OrderCatalogResponseDTO catalogResponse) {
        String pOrderId = rlRequestHeaderRepository.findOrderId(blInterfaceDetailsDto.getSpecimenNo(), blInterfaceDetailsDto.getFacilityId(), blInterfaceDetailsDto.getSectionCode());
        return (pOrderId != null) ? catalogResponse.getOrderCatalogCode() : blInterfaceDetailsDto.getTestCode();
    }

    /**
     * Processes the interfaced records by building a request from input details and
     * invoking the external population logic. Logs error information if the response
     * contains any error-related fields.
     *
     * @param blInterfaceDetailsDto DTO containing interface details from the billing system.
     * @param catalogResponse       Response DTO containing order catalog information.
     * @param vPanelStr             Panel string used for processing the order.
     * @param testCatalogCode       Code of the test in the catalog.
     * @param servicePanelResponse  Service panel details used to enrich the request.
     * @return PopulateInterfacedRecsResponseDTO containing the result of interfaced record processing.
     * @throws ParseException if there is a date parsing issue during request construction.
     */
    PopulateInterfacedRecsResponseDTO processInterfacedRecords(
            BlInterfaceDetailsDTO blInterfaceDetailsDto,
            OrderCatalogResponseDTO catalogResponse,
            String vPanelStr,
            String testCatalogCode,
            ServicePanelDetailsResponsDTO servicePanelResponse
    ) throws ParseException, DataAccessException {

        Integer lineNumber = blInterfaceDetailsDto.getVNdLineNum();
        log.debug("Processing interfaced records for line number: {}", lineNumber);

        PopulateInterfacedRecsRequestDTO request = buildInterfacedRecsRequest(
                blInterfaceDetailsDto, catalogResponse, vPanelStr, testCatalogCode, servicePanelResponse, lineNumber);

        PopulateInterfacedRecsResponseDTO response = populateInterfacedRecsNew(request);
        log.debug("Received PopulateInterfacedRecsResponseDTO: {}", response);

        if (response.getErrorText() != null || response.getErrCode() != null || response.getSysMessageId() != null) {
            log.error("Failed to fetch order catalog details. ErrorText: {}, ErrorCode: {}, SysMessageId: {}",
                    response.getErrorText(), response.getErrCode(), response.getSysMessageId());
        }

        return response;
    }

    /**
     * Builds the request object for populating interfaced records using details from various sources.
     *
     * @param blInterfaceDetailsDto The interface details DTO containing base data like specimen number, patient ID, etc.
     * @param catalogResponse The response DTO from the order catalog lookup.
     * @param vPanelStr The service panel string used in request population.
     * @param testCatalogCode The test catalog item code.
     * @param servicePanelResponse The panel details which may contain inclusion/exclusion rules.
     * @param lineNum The line number to associate with the transaction.
     * @return A fully populated {@link PopulateInterfacedRecsRequestDTO} object.
     * @throws ParseException If date parsing fails during date-time formatting.
     */
    PopulateInterfacedRecsRequestDTO buildInterfacedRecsRequest(
            BlInterfaceDetailsDTO blInterfaceDetailsDto,
            OrderCatalogResponseDTO catalogResponse,
            String vPanelStr,
            String testCatalogCode,
            ServicePanelDetailsResponsDTO servicePanelResponse,
            Integer lineNum) throws ParseException {

        String reasonCode = rlRequestDetailsRepository.findReasonCodeBySpecimenNo(blInterfaceDetailsDto.getSpecimenNo());
        log.debug("Fetched reasonCode: {}", reasonCode);

        // Fetch and format the specimen registration date
        Date specimenRegisteredDate = rlRequestHeaderRepository.getSpecRegisterDate(blInterfaceDetailsDto.getSpecimenNo());
        log.debug("Specimen registered date (raw): {}", specimenRegisteredDate);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss", Locale.ENGLISH);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss", Locale.ENGLISH);
        String formattedDate = sdf.format(specimenRegisteredDate);
        LocalDateTime ldt = LocalDateTime.parse(formattedDate, formatter);
        log.debug("Formatted specimen registered date: {}", formattedDate);

        PopulateInterfacedRecsRequestDTO requestDTO = PopulateInterfacedRecsRequestDTO.builder()
                .transactionType(blInterfaceDetailsDto.getVBillingTxn())
                .facilityId(blInterfaceDetailsDto.getFacilityId())
                .episodeType(blInterfaceDetailsDto.getEpisodeType())
                .episodeId(blInterfaceDetailsDto.getEpisodeNo() != null ? blInterfaceDetailsDto.getEpisodeNo() : null)
                .visitId(blInterfaceDetailsDto.getTfrVisitNo())
                .encounterId(0)
                .acctSeqNo(0)
                .orderId(blInterfaceDetailsDto.getNdOrderId())
                .orderLineNum(lineNum)
                .subsModuleId(Variables.VAR_RL)
                .subsRegnNum(blInterfaceDetailsDto.getSpecimenNo())
                .subsRegnLineNum(lineNum)
                .servPanelInd(catalogResponse != null ? catalogResponse.getServPanelInd() : null)
                .servPanelCode(vPanelStr)
                .itemCode(testCatalogCode)
                .itemDesc(blInterfaceDetailsDto.getLongDesc())
                .servQty(1)
                .physicianId(blInterfaceDetailsDto.getVPrefPhysicianId())
                .chargeDateTime(ldt)
                .servedPanelQty(1)
                .practStaffInd(Variables.VAR_P)
                .overriddenExclInclInd(servicePanelResponse != null ? servicePanelResponse.getExclInclInd() : null)
                .actionReasonCode(reasonCode)
                .user(blInterfaceDetailsDto.getUser())
                .wsNo(blInterfaceDetailsDto.getWsNo())
                .dailyProcessChargeInd(Variables.VAR_S)
                .bedTypeCode("9")
                .languageId(blInterfaceDetailsDto.getLanguageId())
                .patientId(blInterfaceDetailsDto.getPatientId())
                .chargingStage(catalogResponse != null ? catalogResponse.getChargingStage() : null)
                .date(formattedDate)
                .build();

        log.debug("Successfully built PopulateInterfacedRecsRequestDTO for specimenNo: {}", blInterfaceDetailsDto.getSpecimenNo());
        return requestDTO;
    }


    public OrderCatalogResponseDTO getOrderCatalogDetails(OrderCatalogRequestDTO orderCatalogRequestDto) {
        String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        return jdbcTemplate.execute(connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);

            // Set IN parameters
            callableStatement.setString(1, orderCatalogRequestDto.getModuleId());
            callableStatement.setString(2, orderCatalogRequestDto.getItemCode());
            callableStatement.setString(3, orderCatalogRequestDto.getEpisodeType());

            // Register OUT parameters
            callableStatement.registerOutParameter(4, Types.VARCHAR); // P_ORDER_CATALOG_CODE
            callableStatement.registerOutParameter(5, Types.VARCHAR); // P_SERV_PANEL_IND
            callableStatement.registerOutParameter(6, Types.VARCHAR); // P_SERV_PANEL_CODE
            callableStatement.registerOutParameter(7, Types.VARCHAR); // P_CHARGING_STAGE
            callableStatement.registerOutParameter(8, Types.VARCHAR); // P_ERR_CODE
            callableStatement.registerOutParameter(9, Types.VARCHAR); // P_SYS_MESSAGE_ID
            callableStatement.registerOutParameter(10, Types.VARCHAR); // P_ERROR_TEXT

            return callableStatement;
        }, (CallableStatement callableStatement) -> {
            callableStatement.execute();

            // Handle OUT parameters
            String orderCatalogCode = callableStatement.getString(4);
            String servPanelInd = callableStatement.getString(5);
            String servPanelCode = callableStatement.getString(6);
            String chargingStage = callableStatement.getString(7);
            String errorCode = callableStatement.getString(8);
            String sysMessageId = callableStatement.getString(9);
            String errorText = callableStatement.getString(10);

            Set<String> errorCodes = Set.of(
                    ErrorCodes.ERROR_BL0731,
                    ErrorCodes.ERROR_BL0897,
                    ErrorCodes.ERROR_BL0903,
                    ErrorCodes.ERROR_BL0904,
                    ErrorCodes.ERROR_BL0905,
                    ErrorCodes.ERROR_BL1180

            );

            // Check sysMessageId and throw BusinessException
            if (errorCodes.contains(sysMessageId)) {
                String errorMessage = sysMessageId + "- " + getErrorMessageByErrorCode(sysMessageId, orderCatalogRequestDto.getLanguageId());
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
            }

            return new OrderCatalogResponseDTO(orderCatalogCode, servPanelInd, servPanelCode, chargingStage, errorCode,
                    sysMessageId, errorText);
        });
    }

    /**
     * Retrieves order catalog details by executing the stored procedure
     * BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS with the provided input parameters.
     *
     * @param orderCatalogRequestDto DTO containing module ID, item code, and episode type
     * @return OrderCatalogResponseDTO with catalog code, service panel indicators, error details, etc.
     * @throws DataAccessException if the procedure execution or database interaction fails
     */
    public OrderCatalogResponseDTO getOrderCatalogDetailsNew(OrderCatalogRequestDTO orderCatalogRequestDto) throws DataAccessException {
        log.debug("Executing stored procedure GET_ORDER_CATALOG_DTLS with request: {}", orderCatalogRequestDto);

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS");

        // Register input and output parameters
        query.registerStoredProcedureParameter("P_MODULE_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ITEM_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_EPISODE_TYPE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ORDER_CATALOG_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SERV_PANEL_IND", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SERV_PANEL_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_CHARGING_STAGE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERR_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SYS_MESSAGE_ID", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        // Set input parameters
        query.setParameter("P_MODULE_ID", orderCatalogRequestDto.getModuleId());
        query.setParameter("P_ITEM_CODE", orderCatalogRequestDto.getItemCode());
        query.setParameter("P_EPISODE_TYPE", orderCatalogRequestDto.getEpisodeType());

        // Execute stored procedure
        query.execute();

        OrderCatalogResponseDTO orderCatalogResponseDTO = new OrderCatalogResponseDTO();
        orderCatalogResponseDTO.setOrderCatalogCode(getStringOutput(query, "P_ORDER_CATALOG_CODE"));
        orderCatalogResponseDTO.setServPanelInd(getStringOutput(query, "P_SERV_PANEL_IND"));
        orderCatalogResponseDTO.setServPanelCode(getStringOutput(query, "P_SERV_PANEL_CODE"));
        orderCatalogResponseDTO.setChargingStage(getStringOutput(query, "P_CHARGING_STAGE"));
        orderCatalogResponseDTO.setErrCode(query.getOutputParameterValue("P_ERR_CODE") != null
                ? query.getOutputParameterValue("P_ERR_CODE").toString()
                : null);
        orderCatalogResponseDTO.setSysMessageId(query.getOutputParameterValue("P_SYS_MESSAGE_ID") != null
                ? query.getOutputParameterValue("P_SYS_MESSAGE_ID").toString()
                : null);
        orderCatalogResponseDTO.setErrorText(query.getOutputParameterValue("P_ERROR_TEXT") != null
                ? query.getOutputParameterValue("P_ERROR_TEXT").toString()
                : null);

        if (orderCatalogResponseDTO.getErrCode() != null || orderCatalogResponseDTO.getErrorText() != null) {
            log.error("Stored procedure returned an error: code={}, message={}",
                    orderCatalogResponseDTO.getErrCode(), orderCatalogResponseDTO.getErrorText());
        } else {
            log.info("Stored procedure executed successfully with response: {}", orderCatalogResponseDTO);
        }

        return orderCatalogResponseDTO;
    }


    public ServicePanelDetailsResponsDTO getServicePanelDetails(ServicePanelDetailsRequestDTO servicePanelDetailsRequestDto) {
        String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_PANEL_DTLS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        return jdbcTemplate.execute(connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);

            // Set IN parameters using field names
            callableStatement.setString("P_FACILITY_ID", servicePanelDetailsRequestDto.getFacilityId());
            callableStatement.setString("P_MODULE_ID", servicePanelDetailsRequestDto.getModuleId());
            callableStatement.setString("P_KEY", servicePanelDetailsRequestDto.getKey());
            callableStatement.setObject("P_KEY_LINE_NO", servicePanelDetailsRequestDto.getKeyLineNo(), Types.NUMERIC);
            callableStatement.setString("P_EPISODE_TYPE", servicePanelDetailsRequestDto.getEpisodeType());
            callableStatement.setString("P_PATIENT_ID", servicePanelDetailsRequestDto.getPatientId());

            Integer episodeId = null;
            episodeId = Optional.of(servicePanelDetailsRequestDto)
                    .map(ServicePanelDetailsRequestDTO::getEpisodeId)
                    .filter(id -> id.matches("\\d+"))
                    .map(Integer::parseInt)
                    .orElse(null);

            callableStatement.setObject("P_EPISODE_ID", episodeId, Types.NUMERIC);
            callableStatement.setObject("P_VISIT_ID",
                    servicePanelDetailsRequestDto.getVisitId() != null ? Integer.parseInt(servicePanelDetailsRequestDto.getVisitId()) : null, Types.NUMERIC);
            callableStatement.setInt("P_ENCOUNTER_ID", servicePanelDetailsRequestDto.getEncounterId());
            callableStatement.setInt("P_ACCT_SEQ_NO", servicePanelDetailsRequestDto.getAcctSeqNo());

            // Convert java.util.Date to java.sql.Date
            Date sqlServiceDate = (servicePanelDetailsRequestDto.getServiceDate() != null)
                    ? new java.sql.Date(servicePanelDetailsRequestDto.getServiceDate().getTime())
                    : null;
            callableStatement.setDate("P_SERVICE_DATE", (java.sql.Date) sqlServiceDate);

            callableStatement.setString("P_ITEM_CODE", servicePanelDetailsRequestDto.getItemCode());
            callableStatement.setString("P_SERV_PANEL_IND", servicePanelDetailsRequestDto.getServPanelInd());
            callableStatement.setString("P_SERV_PANEL_CODE", servicePanelDetailsRequestDto.getServPanelCode());
            callableStatement.setInt("P_SERV_QTY", servicePanelDetailsRequestDto.getServQty());

            Double chargeBasedAmt = null;
            try {
                Integer chargeAmtStr = servicePanelDetailsRequestDto.getChargeBasedAmt();
                if (chargeAmtStr != null) {
                    chargeBasedAmt = Double.valueOf(chargeAmtStr);
                }
            } catch (NumberFormatException e) {
                chargeBasedAmt = null;
            }
            callableStatement.setObject("P_CHARGE_BASED_AMT", chargeBasedAmt, Types.NUMERIC);
            callableStatement.setString("P_PRACT_STAFF_IND", servicePanelDetailsRequestDto.getPractStaffInd());
            callableStatement.setString("P_PRACT_STAFF_ID", servicePanelDetailsRequestDto.getPractStaffId());
            callableStatement.setString("P_EXCL_INCL_ACTION_IND", servicePanelDetailsRequestDto.getExclInclActionInd());
            callableStatement.setString("P_ACTION_REASON_CODE", servicePanelDetailsRequestDto.getActionReasonCode());
            callableStatement.setString("P_LANGUAGE_ID", servicePanelDetailsRequestDto.getLanguageId());

            // Register OUT parameters using field names
            callableStatement.registerOutParameter("P_STR", Types.VARCHAR);
            callableStatement.registerOutParameter("P_CHARGE_BASED_YN", Types.VARCHAR);
            callableStatement.registerOutParameter("P_TOT_AMT", Types.NUMERIC);
            callableStatement.registerOutParameter("P_PAT_PAYABLE_AMT", Types.NUMERIC);
            callableStatement.registerOutParameter("P_EXCL_INCL_IND", Types.VARCHAR);
            callableStatement.registerOutParameter("P_PREAPP_YN", Types.VARCHAR);
            callableStatement.registerOutParameter("P_PAT_PAID_AMT", Types.NUMERIC);
            callableStatement.registerOutParameter("P_CHARGED_YN", Types.VARCHAR);
            callableStatement.registerOutParameter("P_PAT_BILLED_YN", Types.VARCHAR);
            callableStatement.registerOutParameter("P_ERROR_LEVEL", Types.VARCHAR);
            callableStatement.registerOutParameter(Variables.VAR_SYS_MESSAGE_ID, Types.VARCHAR);
            callableStatement.registerOutParameter(Variables.VAR_ERROR_TEXT, Types.VARCHAR);

            return callableStatement;
        }, (CallableStatement callableStatement) -> {
            callableStatement.execute();

            // Handle OUT parameters
            String panelStr = callableStatement.getString("P_STR");
            String chargeBasedYn = callableStatement.getString("P_CHARGE_BASED_YN");
            Double totalAmount = callableStatement.getDouble("P_TOT_AMT");
            Double patientPayableAmount = callableStatement.getDouble("P_PAT_PAYABLE_AMT");
            String exclInclInd = callableStatement.getString("P_EXCL_INCL_IND");
            String preAppYn = callableStatement.getString("P_PREAPP_YN");
            Double patientPaidAmount = callableStatement.getDouble("P_PAT_PAID_AMT");
            String chargedYn = callableStatement.getString("P_CHARGED_YN");
            String patientBilledYn = callableStatement.getString("P_PAT_BILLED_YN");
            String errorLevel = callableStatement.getString("P_ERROR_LEVEL");
            String sysMessageId = callableStatement.getString(Variables.VAR_SYS_MESSAGE_ID);
            String errorText = callableStatement.getString(Variables.VAR_ERROR_TEXT);


            return new ServicePanelDetailsResponsDTO(panelStr, chargeBasedYn, totalAmount, patientPayableAmount,
                    exclInclInd, preAppYn, patientPaidAmount, chargedYn, patientBilledYn, errorLevel, sysMessageId, null, null, null, null, null, null, null, null, null);
        });
    }


    /**
     * Fetches service panel details by executing the stored procedure
     * BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_PANEL_DTLS with provided request data.
     *
     * @param servicePanelDetailsRequestDto DTO containing all necessary input parameters
     * @return ServicePanelDetailsResponsDTO populated with the response from the stored procedure
     */
    public ServicePanelDetailsResponsDTO getServicePanelDetailsNew(ServicePanelDetailsRequestDTO servicePanelDetailsRequestDto) {
        log.info("Calling stored procedure GET_SERV_PANEL_DTLS with request: {}", servicePanelDetailsRequestDto);

        ServicePanelDetailsResponsDTO panelDetailsResponseDTO = new ServicePanelDetailsResponsDTO();

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_PANEL_DTLS");

        // Register input parameters
        query.registerStoredProcedureParameter("P_FACILITY_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_MODULE_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_KEY", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_KEY_LINE_NO", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_EPISODE_TYPE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PATIENT_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_EPISODE_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_VISIT_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ENCOUNTER_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ACCT_SEQ_NO", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERVICE_DATE", Date.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ITEM_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERV_PANEL_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERV_PANEL_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERV_QTY", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_CHARGE_BASED_AMT", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PRACT_STAFF_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PRACT_STAFF_ID", String.class, ParameterMode.IN);

        // Register output parameters
        query.registerStoredProcedureParameter("P_EXCL_INCL_ACTION_IND", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ACTION_REASON_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_LANGUAGE_ID", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_STR", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_CHARGE_BASED_YN", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_TOT_AMT", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_PAT_PAYABLE_AMT", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_EXCL_INCL_IND", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_PREAPP_YN", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_PAT_PAID_AMT", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_CHARGED_YN", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_PAT_BILLED_YN", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_LEVEL", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SYS_MESSAGE_ID", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        // Set input parameters
        query.setParameter("P_FACILITY_ID", servicePanelDetailsRequestDto.getFacilityId());
        query.setParameter("P_MODULE_ID", servicePanelDetailsRequestDto.getModuleId());
        query.setParameter("P_KEY", null);
        query.setParameter("P_KEY_LINE_NO", null);
        query.setParameter("P_EPISODE_TYPE", servicePanelDetailsRequestDto.getEpisodeType());
        query.setParameter("P_PATIENT_ID", servicePanelDetailsRequestDto.getPatientId());
        query.setParameter("P_EPISODE_ID", servicePanelDetailsRequestDto.getEpisodeId());
        query.setParameter("P_VISIT_ID", servicePanelDetailsRequestDto.getVisitId());
        query.setParameter("P_ENCOUNTER_ID", servicePanelDetailsRequestDto.getEncounterId());
        query.setParameter("P_ACCT_SEQ_NO", servicePanelDetailsRequestDto.getAcctSeqNo());
        query.setParameter("P_SERVICE_DATE", servicePanelDetailsRequestDto.getServiceDate());
        query.setParameter("P_ITEM_CODE", servicePanelDetailsRequestDto.getItemCode());
        query.setParameter("P_SERV_PANEL_IND", servicePanelDetailsRequestDto.getServPanelInd());
        query.setParameter("P_SERV_PANEL_CODE", servicePanelDetailsRequestDto.getServPanelCode());
        query.setParameter("P_CHARGE_BASED_AMT", servicePanelDetailsRequestDto.getChargeBasedAmt());
        query.setParameter("P_SERV_QTY", servicePanelDetailsRequestDto.getServQty());
        query.setParameter("P_PRACT_STAFF_IND", servicePanelDetailsRequestDto.getPractStaffInd());
        query.setParameter("P_PRACT_STAFF_ID", servicePanelDetailsRequestDto.getPractStaffId());

        // Execute the procedure
        query.execute();

        // Populate the response DTO
        panelDetailsResponseDTO.setPanelStr(getStringOutput(query, "P_STR"));
        panelDetailsResponseDTO.setChargeBasedYn(getStringOutput(query, "P_CHARGE_BASED_YN"));
        panelDetailsResponseDTO.setPatientPayableAmount(getDoubleOutput(query, "P_PAT_PAYABLE_AMT"));
        panelDetailsResponseDTO.setExclusionInclusionIndicator(getStringOutput(query, "P_EXCL_INCL_IND"));
        panelDetailsResponseDTO.setPreAppYn(getStringOutput(query, "P_PREAPP_YN"));
        panelDetailsResponseDTO.setChargedYn(getStringOutput(query, "P_CHARGED_YN"));
        panelDetailsResponseDTO.setPatientBilledYn(getStringOutput(query, "P_PAT_BILLED_YN"));
        panelDetailsResponseDTO.setErrorLevel(getStringOutput(query, "P_ERROR_LEVEL"));
        panelDetailsResponseDTO.setSystemMessageId(getStringOutput(query, "P_SYS_MESSAGE_ID"));
        panelDetailsResponseDTO.setErrorText(getStringOutput(query, "P_ERROR_TEXT"));

        if (panelDetailsResponseDTO.getErrorText() != null || panelDetailsResponseDTO.getErrorLevel() != null) {
            log.error("Stored procedure returned an error: level={}, message={}",
                    panelDetailsResponseDTO.getErrorLevel(), panelDetailsResponseDTO.getErrorText());
        } else {
            log.info("Stored procedure executed successfully, response: {}", panelDetailsResponseDTO);
        }

        return panelDetailsResponseDTO;
    }

    /**
     * Utility to safely extract a string output parameter.
     */
    private String getStringOutput(StoredProcedureQuery query, String paramName) {
        Object value = query.getOutputParameterValue(paramName);
        return value != null ? value.toString() : null;
    }

    /**
     * Utility to safely extract a double output parameter.
     */
    private Double getDoubleOutput(StoredProcedureQuery query, String paramName) {
        Object value = query.getOutputParameterValue(paramName);
        return value instanceof Double ? (Double) value : null;
    }


    public String fetchRecGroup(String key) {
        return billingPanelMap.containsKey(key) ? (String) billingPanelMap.get(key) : Variables.VAR_N;
    }

    public static boolean recGroupExist(String key) {
        return billingPanelMap.containsKey(key);
    }

    /* PROCEDURE NAME : BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS */
    public ServiceStringDetailsResponseDTO getServiceStringDetails(String serviceString) {
        String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        return jdbcTemplate.execute(connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);

            // Set IN parameter
            callableStatement.setString(1, serviceString);

            // Register OUT parameters
            callableStatement.registerOutParameter(2, Types.VARCHAR); // P_BLNG_SERV_CODE
            callableStatement.registerOutParameter(3, Types.VARCHAR); // P_RATE_CHARGE_IND
            callableStatement.registerOutParameter(4, Types.VARCHAR); // P_EXCL_INCL_IND
            callableStatement.registerOutParameter(5, Types.VARCHAR); // P_PREAPP_YN
            callableStatement.registerOutParameter(6, Types.VARCHAR); // P_EXCL_INCL_ACTION_IND
            callableStatement.registerOutParameter(7, Types.VARCHAR); // P_REASON_CODE
            callableStatement.registerOutParameter(8, Types.NUMERIC); // P_SERV_QTY
            callableStatement.registerOutParameter(9, Types.VARCHAR); // P_ERROR_LEVEL
            callableStatement.registerOutParameter(10, Types.VARCHAR); // P_SYS_MESSAGE_ID
            callableStatement.registerOutParameter(11, Types.VARCHAR); // P_ERROR_TEXT

            return callableStatement;
        }, (CallableStatement callableStatement) -> {
            callableStatement.execute();

            // Map OUT parameters to DTO
            return new ServiceStringDetailsResponseDTO(callableStatement.getString(2), // P_BLNG_SERV_CODE
                    callableStatement.getString(3), // P_RATE_CHARGE_IND
                    callableStatement.getString(4), // P_EXCL_INCL_IND
                    callableStatement.getString(5), // P_PREAPP_YN
                    callableStatement.getString(6), // P_EXCL_INCL_ACTION_IND
                    callableStatement.getString(7), // P_REASON_CODE
                    callableStatement.getInt(8), // P_SERV_QTY
                    callableStatement.getString(9), // P_ERROR_LEVEL
                    callableStatement.getString(10), // P_SYS_MESSAGE_ID
                    callableStatement.getString(11) // P_ERROR_TEXT
            );
        });
    }

    /**
     * Fetches service panel details by executing the stored procedure
     * BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_PANEL_DTLS with provided request data.
     *
     * @param servicePanelDetailsRequestDto DTO containing all necessary input parameters
     * @return ServicePanelDetailsResponsDTO populated with the response from the stored procedure
     */
    public ServicePanelDetailsResponsDTO getServiceStringDetailsNew(String serviceString) throws DataAccessException{

        ServicePanelDetailsResponsDTO panelDetailsResponseDTO = new ServicePanelDetailsResponsDTO();
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS");

        query.registerStoredProcedureParameter("P_SERV_STR", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_BLNG_SERV_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_RATE_CHARGE_IND", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_EXCL_INCL_IND", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_PREAPP_YN", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_EXCL_INCL_ACTION_IND", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_REASON_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SERV_QTY", Integer.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_LEVEL", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SYS_MESSAGE_ID", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        query.setParameter("P_SERV_STR", serviceString);
        query.execute();

        panelDetailsResponseDTO.setBillingServiceCode(getStringOutput(query, "P_BLNG_SERV_CODE"));
        panelDetailsResponseDTO.setRateChargeIndicator(getStringOutput(query, "P_RATE_CHARGE_IND"));
        panelDetailsResponseDTO.setExclusionInclusionIndicator(getStringOutput(query, "P_EXCL_INCL_IND"));
        panelDetailsResponseDTO.setPreapprovalRequired(getStringOutput(query, "P_PREAPP_YN"));
        panelDetailsResponseDTO.setExclusionInclusionActionIndicator(getStringOutput(query, "P_EXCL_INCL_ACTION_IND"));
        panelDetailsResponseDTO.setReasonCode(getStringOutput(query, "P_REASON_CODE"));
        panelDetailsResponseDTO.setServiceQuantity(getStringOutput(query, "P_SERV_QTY"));
        panelDetailsResponseDTO.setErrorLevel(getStringOutput(query, "P_ERROR_LEVEL"));
        panelDetailsResponseDTO.setSystemMessageId(getStringOutput(query, "P_SYS_MESSAGE_ID"));
        panelDetailsResponseDTO.setErrorText(getStringOutput(query, "P_ERROR_TEXT"));

        return panelDetailsResponseDTO;
    }




    /**
     * Populates the interfaced records using the stored procedure
     * `BL_PROC_FOR_EXT_SERVICE_MP.POPULATE_INTERFACED_RECS`.
     *
     * @param populateInterfacedRecDto DTO containing all required input data for stored procedure execution.
     * @return A DTO with the results of the procedure including error code, message ID, and error text.
     */
    public PopulateInterfacedRecsResponseDTO populateInterfacedRecsNew(PopulateInterfacedRecsRequestDTO populateInterfacedRecDto) {

        PopulateInterfacedRecsResponseDTO responseDTO = new PopulateInterfacedRecsResponseDTO();

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.POPULATE_INTERFACED_RECS");
        Timestamp chargeDate = null;

        if(populateInterfacedRecDto.getChargeDateTime() != null) {
            chargeDate = Timestamp.valueOf(populateInterfacedRecDto.getChargeDateTime());
        }

        // Register input and output parameters
        query.registerStoredProcedureParameter("P_TRANSACTION_TYPE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_FACILITY_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_EPISODE_TYPE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PATIENT_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_EPISODE_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_VISIT_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_ENCOUNTER_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ACCT_SEQ_NO", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_ORDER_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_ORDER_LINE_NUM", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_SUBS_MODULE_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_SUBS_REGN_NUM", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_SUBS_REGN_LINE_NUM", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERV_PANEL_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERV_PANEL_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_CHARGING_STAGE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ITEM_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ITEM_DESC", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERV_QTY", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_CHARGE_BASED_AMT", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PHYSICIAN_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_CHARGE_DATE_TIME", Date.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_SERVED_PANEL_QTY", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_UOM_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PRACT_STAFF_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("POVERRIDDEN_EXCL_INCL_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ACTION_REASON_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_USER", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_WS_NO", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_FUTURE_ORDER_YN", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_FUTURE_ORDER_CHARGE_LATER_YN", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_REMARKS", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PACKAGE_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_DAILY_PROCESS_CHARGE_IND", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_BED_TYPE_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_TOKEN_SERIES_CODE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_TOKEN_SERIAL_NO", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_DISP_LOCN_CODE", String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter("P_ERR_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SYS_MESSAGE_ID", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        // Set parameters
        query.setParameter("P_TRANSACTION_TYPE", "REG");
        query.setParameter("V_FACILITY_ID", populateInterfacedRecDto.getFacilityId());
        query.setParameter("V_EPISODE_TYPE", populateInterfacedRecDto.getEpisodeType());
        query.setParameter("P_PATIENT_ID", populateInterfacedRecDto.getPatientId());
        query.setParameter("V_EPISODE_ID", populateInterfacedRecDto.getEpisodeId());
        query.setParameter("V_VISIT_ID", populateInterfacedRecDto.getVisitId());
        query.setParameter("V_ENCOUNTER_ID", null);
        query.setParameter("P_ACCT_SEQ_NO", null);
        query.setParameter("V_ORDER_ID", populateInterfacedRecDto.getOrderId());
        query.setParameter("V_ORDER_LINE_NUM", populateInterfacedRecDto.getOrderLineNum());
        query.setParameter("V_SUBS_MODULE_ID", populateInterfacedRecDto.getSubsModuleId());
        query.setParameter("V_SUBS_REGN_NUM", populateInterfacedRecDto.getSubsRegnNum());
        query.setParameter("V_SUBS_REGN_LINE_NUM", populateInterfacedRecDto.getSubsRegnLineNum());
        query.setParameter("P_SERV_PANEL_IND", populateInterfacedRecDto.getServPanelInd());
        query.setParameter("P_SERV_PANEL_CODE", populateInterfacedRecDto.getItemCode());
        query.setParameter("P_CHARGING_STAGE", populateInterfacedRecDto.getChargingStage());
        query.setParameter("P_ITEM_CODE", populateInterfacedRecDto.getItemCode());
        query.setParameter("P_ITEM_DESC", populateInterfacedRecDto.getItemDesc());
        query.setParameter("P_SERV_QTY", populateInterfacedRecDto.getServQty());
        query.setParameter("P_CHARGE_BASED_AMT", null);
        query.setParameter("P_PHYSICIAN_ID", populateInterfacedRecDto.getPhysicianId());
        query.setParameter("P_CHARGE_DATE_TIME", chargeDate);
        query.setParameter("P_SERVED_PANEL_QTY", populateInterfacedRecDto.getServedPanelQty());
        query.setParameter("P_UOM_CODE", null);
        query.setParameter("P_PRACT_STAFF_IND", populateInterfacedRecDto.getPractStaffInd());
        query.setParameter("POVERRIDDEN_EXCL_INCL_IND", null);
        query.setParameter("P_ACTION_REASON_CODE", populateInterfacedRecDto.getActionReasonCode());
        query.setParameter("P_USER", populateInterfacedRecDto.getUser());
        query.setParameter("P_WS_NO", populateInterfacedRecDto.getWsNo());
        query.setParameter("P_FUTURE_ORDER_YN", null);
        query.setParameter("P_FUTURE_ORDER_CHARGE_LATER_YN", null);
        query.setParameter("P_REMARKS", null);
        query.setParameter("P_PACKAGE_IND", "S");
        query.setParameter("P_DAILY_PROCESS_CHARGE_IND", "9");
        query.setParameter("P_BED_TYPE_CODE", null);
        query.setParameter("P_TOKEN_SERIES_CODE", null);
        query.setParameter("P_TOKEN_SERIAL_NO", null);
        query.setParameter("P_DISP_LOCN_CODE", null);

        // Execute
        query.execute();

        String errorCode = getStringOutput(query, "P_ERR_CODE");
        String sysMessageId = getStringOutput(query, "P_SYS_MESSAGE_ID");
        String errorText = getStringOutput(query, "P_ERROR_TEXT");

        log.debug("Stored procedure executed. ErrorCode: {}, SysMessageId: {}, ErrorText: {}", errorCode, sysMessageId, errorText);

        if (errorCode != null) {
            log.error("Stored procedure error. Code: {}, MessageId: {}, Text: {}", errorCode, sysMessageId, errorText);
        }

        responseDTO.setErrCode(errorCode);
        responseDTO.setErrorText(errorText);
        responseDTO.setSysMessageId(sysMessageId);

        return responseDTO;
    }
    /**
     * Determines if request slip should be enabled or disabled based on facility and section.
     * This replaces the PL/SQL procedure 'enable_disable_request_slip'
     *
     * @param facilityId the facility ID
     * @param sectionCode the section code
     * @return Map containing print request slip status and enabled property
     */
    @Override
    public Map<String, Object> enableDisableRequestSlip(String facilityId, String sectionCode) throws IOException, InterruptedException {
        Map<String, Object> result = new HashMap<>();
        String printRequestSlip = NO;

        if (facilityId == null || sectionCode == null) {
            log.error("Invalid facilityId: {}", facilityId);
            result.put("printRequestSlip", printRequestSlip);
            result.put("enabled", false);
            return result;
        }
        // Get customer ID from API call
        HttpResponse<String> facilityResponse = apiService.makeApiCallForGet(
                apiEndpoints.getFacility() + "api/facility/" + facilityId
        );

        if (facilityResponse == null || facilityResponse.statusCode() != 200) {
            log.error("Failed to fetch facility data for facilityId: {}", facilityId);
            result.put("printRequestSlip", printRequestSlip);
            result.put("enabled", false);
            return result;
        }

        String customerId = rlSectionCtlRepository.findCustomerId();

        // Get request_slip_yn from rl_section_ctl using existing repository
        String requestSlipYn = rlSectionCtlRepository.findRequestSlipYn(facilityId, sectionCode);

        // Check conditions and set print request slip value
        boolean isEnabled = YES.equals(requestSlipYn) && CUSTOMER_ALMO.equals(customerId);
        printRequestSlip = isEnabled ? YES : NO;

        result.put("enabled", isEnabled);
        result.put("printRequestSlip", printRequestSlip);

        log.debug("Request slip status for facility: {}, section: {} is: {}",
                facilityId, sectionCode, printRequestSlip);

        return result;
    }

    /**
     * Validates and processes the BL_INTERFACE_TEST_VALIDATIONS test details.
     *
     * <p>This method performs the following actions:
     * <ul>
     *     <li>Handles the BL interface for the given facility, order, and episode type.</li>
     *     <li>Retrieves and populates order catalog details.</li>
     *     <li>Determines charge posting mode and patient ID.</li>
     *     <li>Fetches visit number and specimen registration date/time.</li>
     *     <li>Constructs a ServicePanelDetailsDto with the collected data.</li>
     *     <li>Handles service panel and billing service values.</li>
     * </ul>
     *
     * @param testCode   The test code for the order catalog details retrieval.
     * @param facilityId The ID of the facility where the order is processed.
     * @param orderId    The ID of the order being processed.
     * @param episodeType The type of episode associated with the order.
     * @param languageId The ID of the language for localized responses.
     * @param specimenNo The specimen number used for fetching visit details and registration date.
     * @return A map containing processed data, including order catalog details, service panel, and billing service values.
     */
    @Override
    public Map<String, Object> blInterfaceTestValidations(String testCode, String facilityId, String orderId,
                                                          String episodeType, String languageId, String specimenNo) {
        Map<String, Object> objectMap = new HashMap<>();

        if (Stream.of(facilityId, orderId, episodeType, specimenNo, testCode, languageId)
                .anyMatch(field -> field == null || field.isBlank())) {
            throw new IllegalArgumentException("Invalid input: Required fields must not be null or blank.");
        }
        String vEpisodeType = handleBlInterface(facilityId, orderId, episodeType);
        OrderCatalogResponseDTO orderCatalogDetails = getOrderCatalogDetails(createOrderCatalogRequest(testCode, languageId));
        populateOrderCatalogDetails(objectMap, orderCatalogDetails);

        String chgPostMode = getChargePostingMode(facilityId);
        String vPatientId = getVPatientId(episodeType, chgPostMode, facilityId);
        String visitNo = getVisitNo(specimenNo, facilityId);
        Date specRegdDateTime = rlRequestHeaderRepository.findSpecRegdDateTimeBySpecimenNoAndFacilityId(specimenNo, facilityId);

        ServicePanelDetailsDto servicePanelDetailsDto = new ServicePanelDetailsDto();
        servicePanelDetailsDto.setFacilityId(facilityId);
        servicePanelDetailsDto.setOrderId(orderId);
        servicePanelDetailsDto.setEpisodeType(vEpisodeType);
        servicePanelDetailsDto.setVisitNo(visitNo);
        servicePanelDetailsDto.setSpecRegdDateTime(specRegdDateTime);
        servicePanelDetailsDto.setOrderCatalogDetails(orderCatalogDetails);
        servicePanelDetailsDto.setLanguageId(languageId);
        servicePanelDetailsDto.setPatientId(vPatientId);

        handleServicePanelDetails(objectMap, servicePanelDetailsDto);
        handleBillingServiceValues(objectMap, servicePanelDetailsDto);

        return objectMap;
    }

    private String handleBlInterface(String facilityId, String orderId, String episodeType) {
        Optional<String> blInterfaceYn = orderCatalogRepository.findBlInterfaceYn(facilityId);
        if (blInterfaceYn.isEmpty() || !Variables.VAR_Y.equals(blInterfaceYn.get())) {
            return episodeType;
        }
        String patientClass = getPatientClass(episodeType);
        if (patientClass != null && isEpisodeTypeNotFound(patientClass, orderId)) {
            return null;
        }
        return Variables.VAR_H.equals(episodeType) ? Variables.VAR_R : episodeType;
    }

    private String getPatientClass(String episodeType) {
        return List.of(Variables.VAR_R, Variables.VAR_H).contains(episodeType) ? Variables.VAR_XT : null;
    }

     boolean isEpisodeTypeNotFound(String patientClass, String orderId) {
        String ndBlEpisodeType = mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass(patientClass);
        if (ndBlEpisodeType == null || ndBlEpisodeType.isBlank()) {
            Map<String, Object> episodeTypeFromClass = getEpisodeTypeFromClass(patientClass, orderId);
            return Variables.VAR_N.equals(episodeTypeFromClass.get(Variables.VAR_FOUND_YN));
        }
        return false;
    }


    private OrderCatalogRequestDTO createOrderCatalogRequest(String testCode, String languageId) {
        OrderCatalogRequestDTO orderCatalogRequestDTO = new OrderCatalogRequestDTO();
        orderCatalogRequestDTO.setItemCode(testCode);
        orderCatalogRequestDTO.setLanguageId(languageId);
        orderCatalogRequestDTO.setModuleId(Variables.VAR_RL);
        return orderCatalogRequestDTO;
    }

    private void populateOrderCatalogDetails(Map<String, Object> objectMap, OrderCatalogResponseDTO orderCatalogDetails) {
        objectMap.put("catalogCode", orderCatalogDetails.getOrderCatalogCode());
        objectMap.put("blngSrvcCode", orderCatalogDetails.getServPanelCode());
        objectMap.put("chargeStage", orderCatalogDetails.getChargingStage());
    }

    private String getChargePostingMode(String facilityId) {
        Map<String, Object> blAmReferralDetails = blAmReferralRepository.findChargePostingMode(facilityId);
        return (String) blAmReferralDetails.get("pChgPostMode");
    }

     String getVPatientId(String episodeType, String chgPostMode, String facilityId) {
        if (Variables.VAR_R.equals(episodeType) && Variables.VAR_B.equals(chgPostMode)) {
            Map<String, Object> blAmReferralDetails = blAmReferralRepository.findChargePostingMode(facilityId);
            return (String) blAmReferralDetails.get("linkedpatId");
        }
        return null;
    }

    private String getVisitNo(String specimenNo, String facilityId) {
        Optional<RequestHeader> specimenDetails = rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(specimenNo, facilityId);
        return String.valueOf(specimenDetails.map(RequestHeader::getTfrVisitNo).orElse(null));
    }

     void handleServicePanelDetails(Map<String, Object> objectMap, ServicePanelDetailsDto servicePanelDetailsDto) {
        if (servicePanelDetailsDto.getOrderCatalogDetails().getServPanelInd() != null) {
            ServicePanelDetailsRequestDTO servicePanelDetails = new ServicePanelDetailsRequestDTO();
            servicePanelDetails.setFacilityId(servicePanelDetailsDto.getFacilityId());
            servicePanelDetails.setModuleId(servicePanelDetailsDto.getOrderId() != null ? Variables.VAR_OR : Variables.VAR_RL);
            servicePanelDetails.setKey(servicePanelDetailsDto.getOrderId());
            servicePanelDetails.setKeyLineNo(servicePanelDetailsDto.getOrderId() != null ? 1 : null);
            servicePanelDetails.setEpisodeType(servicePanelDetailsDto.getEpisodeType());
            servicePanelDetails.setVisitId(servicePanelDetailsDto.getVisitNo());
            servicePanelDetails.setServiceDate(servicePanelDetailsDto.getSpecRegdDateTime());
            servicePanelDetails.setServPanelInd(servicePanelDetailsDto.getOrderCatalogDetails().getServPanelInd());
            servicePanelDetails.setLanguageId(servicePanelDetailsDto.getLanguageId());

            ServicePanelDetailsResponsDTO servicePanelDetail = getServicePanelDetails(servicePanelDetails);
            objectMap.put("vServPanelInd", servicePanelDetail.getPanelStr());
        }
    }

     void handleBillingServiceValues(Map<String, Object> objectMap, ServicePanelDetailsDto servicePanelDetailsDto) {
        if (!Variables.VAR_R.equals(servicePanelDetailsDto.getEpisodeType()) && Variables.VAR_S.equals(servicePanelDetailsDto.getOrderCatalogDetails().getServPanelInd())) {
            ServicePanelBillingRequestDTO billingRequestDTO = new ServicePanelBillingRequestDTO();
            billingRequestDTO.setFacilityId(servicePanelDetailsDto.getFacilityId());
            billingRequestDTO.setModuleId(Variables.VAR_RL);
            billingRequestDTO.setEpisodeType(servicePanelDetailsDto.getEpisodeType());
            billingRequestDTO.setPatientId(servicePanelDetailsDto.getPatientId());
            billingRequestDTO.setVisitId(servicePanelDetailsDto.getVisitNo());
            billingRequestDTO.setServPanelInd(servicePanelDetailsDto.getOrderCatalogDetails().getServPanelInd());
            billingRequestDTO.setChargeDateTime(servicePanelDetailsDto.getSpecRegdDateTime());

            ServicePanelBillingDTO serviceValues = getBillingServiceValues(billingRequestDTO);
            objectMap.put("preAppYn", serviceValues.getPreappReqd());
            objectMap.put("oerRideAllowedYn", serviceValues.getOverrideAllowedYn());
            objectMap.put("chargeBasedYn", serviceValues.getChargeBasedYn());
            objectMap.put("exclInclInd", serviceValues.getExcludedItem());
        }
    }


    // Procedure Name: get_episode_type_from_class
    public Map<String, Object> getEpisodeTypeFromClass (String patientClass, String orderId){

        String vEpisodeType = null;
        String foundYn;
        String blEpisodeType = null;

        Map<String, Object> episodeDetails = mpEpisodeTypeVwRepository.findEpisodeDetailsByPatientClass(patientClass);
        vEpisodeType = (String) episodeDetails.get("episodeType");
        foundYn = (String) episodeDetails.get(Variables.VAR_FOUND_YN);
        blEpisodeType = (String) episodeDetails.get("blEpisodeType");

        if (orderId != null && vEpisodeType.equals(Variables.VAR_R)){
            vEpisodeType = Variables.VAR_H;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("vEpisodeType", vEpisodeType);
        result.put(Variables.VAR_FOUND_YN, foundYn);
        result.put("blEpisodeType", blEpisodeType);
        return result;
    }

    // Procedure Name: BL_PROC_ITEM_VALIDATIONS_MP.GET_BLNG_SERV_VALS
    public ServicePanelBillingDTO getBillingServiceValues(ServicePanelBillingRequestDTO request) {
        String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_BLNG_SERV_VALS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

        return jdbcTemplate.execute((Connection connection) -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);

            // Set IN parameters
            callableStatement.setString(1, request.getFacilityId());
            callableStatement.setString(2, request.getModuleId());
            callableStatement.setString(3, request.getEpisodeType());
            callableStatement.setString(4, request.getPatientId());
            callableStatement.setString(5, request.getEpisodeId());
            callableStatement.setString(6, request.getVisitId());
            callableStatement.setInt(7, request.getEncounterId());
            callableStatement.setInt(8, request.getAcctSeqNo());
            callableStatement.setString(9, request.getServPanelInd());
            callableStatement.setString(10, request.getServPanelCode());

            Timestamp sqlChargeDateTime = request.getChargeDateTime() != null
                    ? new Timestamp(request.getChargeDateTime().getTime())
                    : null;
            callableStatement.setTimestamp(11, sqlChargeDateTime);

            // Register OUT parameters
            callableStatement.registerOutParameter(12, Types.VARCHAR); // P_CHARGE_BASED_YN
            callableStatement.registerOutParameter(13, Types.VARCHAR); // P_EXCLUDED_ITEM
            callableStatement.registerOutParameter(14, Types.VARCHAR); // P_OVERRIDE_ALLOWED_YN
            callableStatement.registerOutParameter(15, Types.VARCHAR); // P_PREAPP_REQD
            callableStatement.registerOutParameter(16, Types.VARCHAR); // P_ERR_CODE
            callableStatement.registerOutParameter(17, Types.VARCHAR); // P_SYS_MESSAGE_ID
            callableStatement.registerOutParameter(18, Types.VARCHAR); // P_ERROR_TEXT

            return callableStatement;
        }, (CallableStatement callableStatement) -> {
            callableStatement.execute();

            // Handle OUT parameters
            String chargeBasedYn = callableStatement.getString(12);
            String excludedItem = callableStatement.getString(13);
            String overrideAllowedYn = callableStatement.getString(14);
            String preappReqd = callableStatement.getString(15);
            String errCode = callableStatement.getString(16);
            String sysMessageId = callableStatement.getString(17);
            String errorText = callableStatement.getString(18);


            return new ServicePanelBillingDTO(chargeBasedYn, excludedItem, overrideAllowedYn, preappReqd,
                    errCode, sysMessageId, errorText);
        });
    }

    /**
 * Retrieves IP financial details by executing a stored procedure.
 * <p>
 * This method calls the stored procedure {@code BL_PROC_ITEM_VALIDATIONS_MP.GET_IP_FINANCIAL_DTLS}
 * using JDBC and retrieves financial details based on the given {@code languageId}.
 * The stored procedure returns three output parameters:
 * <ul>
 *     <li>{@code errorCode} - The error code returned by the procedure.</li>
 *     <li>{@code sysMessageId} - The system message ID related to the error.</li>
 *     <li>{@code errorText} - The error message text.</li>
 * </ul>
 * <p>
 * If the {@code sysMessageId} matches a known error code (e.g., {@code ERROR_BL7279}, {@code ERROR_BL4157}),
 * a {@link BusinessException} is thrown with a corresponding HTTP status code:
 * <ul>
 *     <li>{@code ERROR_BL7279} - Results in a {@code 404 NOT FOUND} exception.</li>
 *     <li>{@code ERROR_BL4157} - Results in a {@code 400 BAD REQUEST} exception.</li>
 * </ul>
 * If the {@code sysMessageId} is not recognized but is non-blank, an {@code INTERNAL_SERVER_ERROR (500)}
 * exception is thrown.
 *
 * @param languageId The language identifier used to fetch the localized error message.
 * @return A {@code Map<String, Object>} containing the response with keys:
 *         {@code errorCode}, {@code sysMessageId}, and {@code errorText}.
 * @throws BusinessException If the retrieved {@code sysMessageId} matches a known error code,
 *                           an exception is thrown with a formatted error message and the appropriate HTTP status.
 */
    private Map<String, Object> getIpFinancialDetails(String languageId) {
        String procedureCall = "{call BL_PROC_ITEM_VALIDATIONS_MP.GET_IP_FINANCIAL_DTLS(?, ?, ?)}";
        log.info("Executing stored procedure: {}", procedureCall);
        return jdbcTemplate.execute(connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.registerOutParameter(1, Types.VARCHAR);
            callableStatement.registerOutParameter(2, Types.VARCHAR);
            callableStatement.registerOutParameter(3, Types.VARCHAR);
            return callableStatement;
        }, (CallableStatement callableStatement) -> {
            callableStatement.execute();
            Map<String, Object> response = new HashMap<>();
            response.put("errorCode", callableStatement.getString(1));
            response.put("sysMessageId", callableStatement.getString(2));
            response.put("errorText", callableStatement.getString(3));
            log.info("Retrieved response: {}", response);
            String sysMessageId = (String) response.get("sysMessageId");
            if (sysMessageId.equals(ErrorCodes.ERROR_BL7279)){
                String errorMessage = sysMessageId + "- " + getErrorMessageByErrorCode(sysMessageId, languageId);
                log.error("Business exception occurred: {}", errorMessage);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
            } else if (sysMessageId.equals(ErrorCodes.ERROR_BL4157)) {
                String errorMessage = sysMessageId + "- " + getErrorMessageByErrorCode(sysMessageId, languageId);
                log.error("Business exception occurred: {}", errorMessage);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
            } else if (!sysMessageId.isBlank()) {
                log.error("Unexpected system message ID received: {}", sysMessageId);
                throw new BusinessException(
                        String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                        "Unexpected system message ID: " + sysMessageId);
            }
            return response;
        });
    }
    //Procedure name : RLORDUPD.get_order_codes_dtl

    public String getOrderCodesDetail(String orderStatusType) {
        String v_type = null;

        switch (orderStatusType) {
            case NumberConstants.NUM_60:
                v_type = Variables.VAR_C;
                break;
            case NumberConstants.NUM_55:
                v_type = Variables.VAR_A;
                break;
            case NumberConstants.NUM_99 , NumberConstants.NUM_93, NumberConstants.NUM_95 , NumberConstants.NUM_96, NumberConstants.NUM_97:
                v_type = Variables.VAR_X;
                break;
            case NumberConstants.NUM_25:
                v_type = Variables.VAR_R;
                break;
            default:
                break;
        }

        return v_type;
    }


    /**
     * WHEN-VALIDATE-ITEM TRIGGER : TestCode
     * Validates the test code based on the provided order status type and language ID.
     *
     * This method checks the order type corresponding to the provided `orderStatusType`, then performs validation
     * by displaying an alert box or throwing a business exception based on the order type.
     *
     * @param orderStatusType The order status type used to retrieve the associated order code.
     * @param languageId The language ID used to fetch the error message in the appropriate language.
     *
     * @throws BusinessException If the order type corresponds to an error condition (VAR_C).
     */

    public void whenValidateItemForTestCode(String orderStatusType,String languageId) {
        String v_type = getOrderCodesDetail(orderStatusType);
        v_type = v_type != null ? v_type : Variables.TILT;
        if (Variables.VAR_X.equals(v_type)) {
            displayAlertBox(ErrorCodes.ERROR_RL7164, Variables.YES, v_type, languageId);
        } else if (Variables.VAR_C.equals(v_type)) {
            throw new BusinessException(ErrorCodes.ERROR_RL3248,  ErrorCodes.ERROR_RL3248 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3248, languageId));
        }
    }

    /**
     * WHEN-VALIDATE-ITEM TRIGGER : PERFORM-SITE-CODE
     * Validates the perform site code by making an API call to retrieve its description and handling any associated status errors.
     *
     * This method constructs a URL using the provided parameters and makes a GET request to retrieve the site description from the API.
     * It then processes the response, extracting the status (`vStat`) and invoking error handling if necessary.
     *
     * @param facilityId The ID of the facility to which the perform site code is related.
     * @param languageId The language ID to be used in the API call.
     * @param sectionCode The section code related to the request.
     * @param performSiteCode The perform site code that needs validation.
     * @param userId The user ID to be used for validation and access.
     *
     * @throws IOException If an error occurs while making the API call or processing the response.
     * @throws InterruptedException If the thread is interrupted during the execution of the API call.
     */

    public void whenValidateItemPerformSiteCode(String facilityId, String languageId, String sectionCode, String performSiteCode, String userId) throws IOException, InterruptedException {

        if (performSiteCode != null) {

            String ndLocAccessType = getLocationAccessType(facilityId, sectionCode, userId);

            //Procedure : get_site_desc
            String getPerformSiteDescriptionUrl = UriComponentsBuilder
                    .fromUriString(apiEndpoints.getFacility())
                    .pathSegment("api", "facility", facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId)
                    .toUriString();

            HttpResponse<String> getSiteDescription = apiService.makeApiCallForGet(getPerformSiteDescriptionUrl);
            Map<String, Object> getSiteDescriptionResponse = objectMapper.readValue(getSiteDescription.body(), Map.class);
            String vStat = (String) getSiteDescriptionResponse.get("vStat");
            handleVStatErrors(vStat, languageId);
        }
    }

     void handleVStatErrors(String vStat, String languageId) {
        String checkedVStat = (vStat != null) ? vStat : Variables.VAR_N;
        String errorCode = switch (checkedVStat) {
            case Variables.VAR_N -> ErrorCodes.ERROR_RL6028;
            case Variables.VAR_S -> ErrorCodes.ERROR_RL6029;
            case Variables.VAR_Z -> ErrorCodes.ERROR_RL6033;
            default -> null;
        };
        if (errorCode != null) {
            String errorMessage = errorCode + "- " + getErrorMessageByErrorCode(errorCode, languageId);
            throw new BusinessException(errorCode, errorMessage);
        }
    }

     void displayAlertBox(String errorCode, String button, String message, String languageId) {
        throw new BusinessException(errorCode, errorCode + "- " + smMessageViewRepository.getErrorMessage(errorCode, languageId));
    }

    //Procedure name : GET_INSTALL_FLAGS

    public InstallFlagsDTO getInstallFlags(String facilityId, String languageId) {

        InstallFlagsDTO installFlagsDTO = new InstallFlagsDTO();
        installFlagsDTO.setOR_YN(Variables.VAR_Y);

        try {
            int lcount =  smMessageRepository.getBillingInstallCount();
            String operationalModules = getOperationalModules(facilityId);
            installFlagsDTO.setBL_YN(operationalModules.contains(Variables.VAR_BL) ? Variables.VAR_Y :  Variables.VAR_N);
        } catch (Exception e) {
            displayAlertBox(ErrorCodes.ERROR_RL7043, Variables.YES, null, languageId);
        }
        return installFlagsDTO;
    }

    /*
     * TRIGGER NAME : WHEN-VALIDATE-ITEM
     * FIELD  : CLINICAL_TEXT_CODE
     * OBJECT : DETAILBLK3
     */
    public String validateClinicalTextCodeSuspended(String specimenNo, String clinicalTextCode, String facilityId,
                                                    String languageId, String sectionCode) {
        String vStatus = null;
        String clinicalInfoChanged = "";
        if (clinicalTextCode != null) {
            if (specimenNo != null) {
                int count = referralTestCodeRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(specimenNo,
                        facilityId, clinicalTextCode);
                if (count > 0) {
                    String errorMessage = ErrorCodes.ERROR_009160 + "- "
                            + getErrorMessageByErrorCode(ErrorCodes.ERROR_009160, languageId);
                    throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
                }
            }
            Map<String, Object> clinicalDesc = getClinicalDesc(clinicalTextCode, specimenNo, facilityId, sectionCode,
                    languageId);
            if (clinicalDesc != null) {
                vStatus = (String) clinicalDesc.get("status");
                if ((vStatus == null ? "N" : vStatus).equals("N")) {
                    String errorMessage = ErrorCodes.ERROR_RL6015 + "- "
                            + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6015, languageId);
                    throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
                } else if ((vStatus == null ? "N" : vStatus).equals("S")) {
                    String errorMessage = ErrorCodes.ERROR_RL6016 + "- "
                            + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6016, languageId);
                    throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
                }
            }
        } else {
            String errorMessage = ErrorCodes.ERROR_009150 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
        }
        clinicalInfoChanged = "Y";
        return clinicalInfoChanged;
    }

    /**
     * Generic Method to validates input parameters to ensure none are null.
     *
     * @param inputValues A 2D array where each element is a pair containing: - The
     *                    parameter name (String) - The parameter value (Object)
     * @throws ResourceNotFoundException if any parameter value is null, specifying
     *                                   which parameter is missing.
     */
    private void validateInputParams(Object[][] inputValues) {
        Arrays.stream(inputValues).forEach(input -> {
            String paramName = (String) input[0];
            Object paramValue = input[1];
            if (paramValue == null) {
                throw new ResourceNotFoundException(
                        String.valueOf(HttpStatus.NOT_FOUND.value()),
                        paramName + " cannot be null or empty"
                );
            }
        });
    }
    public Map<String, Object> populateSpecimenDetailsForAck(String facilityId, Long specimenNo, String languageId, String applicationVersion, String orderId) throws IOException, InterruptedException {
        log.info("Entering populateSpecimenDetailsForResult with Facility ID: {}, Specimen No: {}, Language ID: {}, Application Version: {}",
                facilityId, specimenNo, languageId, applicationVersion);
        Map<String, Object> orderDataMap = new HashMap<>();
        // TODO: Refactor the API calls
        Optional<RequestHeader> requestHeader = rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId);
        if(orderId == null) {
            orderId = requestHeader.get().getOrderId();
        }
        Map<String, Object> checkAndChangeDepartment = checkAndChangeDepartment(specimenNo);
        String orderTypeCode = checkAndChangeDepartment.get("orderTypeCode").toString();
        String performSiteCode = requestHeader.get().getPerformSiteCode();
        String sectionCode = checkAndChangeDepartment.get("sectionCode").toString();
        List<Map<String, Object>> maps;
        maps = populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId);
        Map<String, Object> orderCommentMap = getOrderComments(orderId, orderTypeCode, sectionCode);
        String patientId = requestHeader.get().getPatientId();
        String sourceType = requestHeader.get().getSourceType();
        String specType = requestHeader.get().getSpecimenTypeCode();
        String patientClass = requestHeader.get().getPatientClass();
        String consultantCode = requestHeader.get().getConsultantCode();
        String sourceCode = requestHeader.get().getSourceCode();
        String episodeType = requestHeader.get().getEpisodeType();
        String assignTo = requestHeader.get().getAssignTo();
        String requestCommentCode1 = requestHeader.get().getRequestCommentCode1();
        String requestCommentCode2 = requestHeader.get().getRequestCommentCode2();
        String requestCommentCode3 = requestHeader.get().getRequestCommentCode3();
        String requestCommentDesc1 = requestHeader.get().getRequestCommentDesc1();
        String requestCommentDesc2 = requestHeader.get().getRequestCommentDesc2();
        String requestCommentDesc3 = requestHeader.get().getRequestCommentDesc3();
        String categoryCode = requestHeader.get().getCategoryCode();
        String categoryNumber = requestHeader.get().getCategoryNumber();
        String categoryYear = requestHeader.get().getCategoryYear();
        Long noOfSlides = requestHeader.get().getNoOfSlides();
        String extraCopiesTo = requestHeader.get().getExtraCopiesTo();
        String specTypeDesc = null;
        String performSiteDesc = null;
        String specimenCollectDateTime = Optional.ofNullable(requestHeader.get().getSpecColltdDateTime()).map(Object::toString).orElse(null);
        String specimenRegdDateTime = Optional.ofNullable(requestHeader.get().getSpecRegdDateTime()).map(Object::toString).orElse(null);
        String specimenRecdDateTime = Optional.ofNullable(requestHeader.get().getSpecRecdDateTime()).map(Object::toString).orElse(null);
        orderDataMap.put("orderId", orderId);
        orderDataMap.put("episodeNo", requestHeader.get().getEpisodeNo() != null ? requestHeader.get().getEpisodeNo() : "null");
        orderDataMap.put("specimenNo", requestHeader.get().getSpecimenNo() != null ? requestHeader.get().getSpecimenNo() : "null");
        orderDataMap.put("tfrVisitNo", requestHeader.get().getTfrVisitNo() != null ? requestHeader.get().getTfrVisitNo() : "null");
        orderDataMap.put("consultantCode", consultantCode != null ? consultantCode : "null");
        String consultingDescriptionUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                .pathSegment("api", "patient", "consult-description", facilityId, consultantCode, languageId, episodeType)
                .toUriString();
        HttpResponse<String> consultingDescriptionResponse = apiService.makeApiCallForGet(consultingDescriptionUrl);
        Map<String, Object> consultingDescriptionMap = objectMapper.readValue(consultingDescriptionResponse.body(), Map.class);
        orderDataMap.putAll(consultingDescriptionMap);
        orderDataMap.put("orderingFacilityId", facilityId);
        HttpResponse<String> operatingFacilityNameResponse = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/facility-name/" + facilityId);
        String operatingFacilityName = operatingFacilityNameResponse.body();
        orderDataMap.put("orderingFacilityName", operatingFacilityName);
        orderDataMap.put("collectionDateTime", convertToLocaleDate(specimenCollectDateTime, languageId));
        orderDataMap.put("registerDateTime", convertToLocaleDate(specimenRegdDateTime, languageId));
        orderDataMap.put("receiveDateTime", convertToLocaleDate(specimenRecdDateTime, languageId));
        orderDataMap.put("patientClass", patientClass != null ? patientClass : "null");
        orderDataMap.put("urgencyIndr", requestHeader.get().getUrgentIndicator());
        orderDataMap.put("specType", specType != null ? specType : "null");
        orderDataMap.put("noOfSamples", noOfSlides != null ? noOfSlides : null);
        orderDataMap.put("extraCopiesTo", extraCopiesTo != null ? extraCopiesTo : null);


        if (specType != null) {
            String getSpecimenDescriptionUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
                    .pathSegment("api", "registration", "getSpecimenDescription", specType, languageId)
                    .toUriString();
            HttpResponse<String> getSpecimenDescriptionResponse = apiService.makeApiCallForGet(getSpecimenDescriptionUrl);
            specTypeDesc = getSpecimenDescriptionResponse.body();
        }
        orderDataMap.put("specTypeDesc", specTypeDesc != null ? specTypeDesc : null);
        orderDataMap.put("assignTo", assignTo != null ? assignTo : null);
        orderDataMap.put("requestCommentCode1", requestCommentCode1 != null ? requestCommentCode1 : null);
        orderDataMap.put("requestCommentCode2", requestCommentCode2 != null ? requestCommentCode2 : null);
        orderDataMap.put("requestCommentCode3", requestCommentCode3 != null ? requestCommentCode3 : null);
        orderDataMap.put("requestCommentDesc1", requestCommentDesc1 != null ? requestCommentDesc1 : null);
        orderDataMap.put("requestCommentDesc2", requestCommentDesc2 != null ? requestCommentDesc2 : null);
        orderDataMap.put("requestCommentDesc3", requestCommentDesc3 != null ? requestCommentDesc3 : null);
        orderDataMap.put("categoryCode", categoryCode != null ? categoryCode : null);
        orderDataMap.put("categoryNumber", categoryNumber != null ? categoryNumber : null);
        orderDataMap.put("categoryYear", categoryYear != null ? categoryYear : null);
        orderDataMap.put("sourceCode", sourceCode != null ? sourceCode : null);
        orderDataMap.put("sourceTypeShort", sourceType != null ? sourceType : null);
        orderDataMap.put("sourceType", populateFromSMListItemLang("RL_SPEC_REG", languageId, sourceType, "SOURCE_TYPE"));
        orderDataMap.put("performSiteCode", performSiteCode != null ? performSiteCode : null);
        orderDataMap.put("episodeTypeShort", episodeType != null ? episodeType : null);
        orderDataMap.put("episodeType", EpisodeType.getDescriptionByCode(patientClass));
        if (performSiteCode != null) {
            String getPerformSiteDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
                    .pathSegment("api", "facility", "getPerformSiteDesc", facilityId, performSiteCode, languageId)
                    .toUriString();
            HttpResponse<String> getPerformSiteDescResponse = apiService.makeApiCallForGet(getPerformSiteDescUrl);
            performSiteDesc = getPerformSiteDescResponse.body();
        }
        orderDataMap.put("performSiteDesc", performSiteDesc != null ? performSiteDesc : null);
        Map<String, Object> sourceDescMap = getSourceDescription(sourceType, sourceCode, requestHeader.get().getEpisodeType(), languageId, facilityId);
        orderDataMap.putAll(sourceDescMap);
        String patientDetailUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                .pathSegment("api", "patient", "get-patient-details")
                .queryParam("patientId", patientId)
                .queryParam("languageId", languageId)
                .queryParam("episodeType", episodeType)
                .toUriString();
        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map<String, Object> patientDetails = objectMapper.readValue(patientDetailResponse.body(), Map.class);
        orderDataMap.putAll(patientDetails);
        Map<String, Object> orderClinicalHistory = populateClinicalHistory(patientId, specimenNo, facilityId, languageId, sectionCode);
        Map<String, Object> result = rlBuildOrQuestnTextRegn(orderId, String.valueOf(specimenNo), patientId, sectionCode, orderTypeCode, languageId);
        if(result!=null)
        {
            orderDataMap.putAll(result);
        }
        else
        {
            orderDataMap.put("comments2",null);
        }
        orderDataMap.putAll(orderCommentMap);
        orderDataMap.putAll(orderClinicalHistory);
        orderDataMap.putAll(checkAndChangeDepartment);
        orderDataMap.put("orderTests", maps);
        if (!ObjectUtils.isEmpty(orderId)) {
            String orderDateTime = orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode);
            int rlGetDayInYear = rlGetDayInYear(orderDateTime, true);
            orderDataMap.put("totDays", rlGetDayInYear);
        } else if ((requestHeader.isPresent() && requestHeader.get().getSpecRegdDateTime() != null)) {
            int rlGetDayInYear = rlGetDayInYear(requestHeader.get().getSpecRegdDateTime().toString(), false);
            orderDataMap.put("totDays", rlGetDayInYear);
        }

        String vStat = null;
        boolean containsGtt = maps.stream()
                .anyMatch(testMap -> "GTT".equals(testMap.get("testCatalogDetails")));
        if (containsGtt && Objects.requireNonNull(episodeType).equals("O")) {
            Map<String, Object> alert = new HashMap<>();
            alert.put("isInterval", false);
            if (orderId != null) {
                Map<String, String> checkGttOrderMap = checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId);
                vStat = checkGttOrderMap.get("vStat");
                String errorText = checkGttOrderMap.get("errorText");

                if ((vStat != null ? vStat : "N").equals("Y")) {
                    String errorCode = (errorText != null && errorText.contains("|"))
                            ? ErrorCodes.ERROR_RL7117
                            : ErrorCodes.ERROR_RL7118;

                    String intervalAlertMessage = getErrorMessageByErrorCode(errorCode, languageId);

                    if (intervalAlertMessage != null && !intervalAlertMessage.isBlank()) {
                        intervalAlertMessage = intervalAlertMessage.replace("%1", orderId != null ? orderId : "");
                        alert.put("isInterval", true);
                        alert.put("intervalAlertMessage", errorCode + "- " + intervalAlertMessage);
                    }
                }
            }
            orderDataMap.put("alert", alert);
        }
        Long episodeNo = requestHeader.get().getEpisodeNo() != null ? requestHeader.get().getEpisodeNo() : null;
        if(episodeType != null) {
            Map<String, String> policyAlert = whenValidateItemEpisodeNo(patientId, applicationVersion, episodeType, episodeNo, facilityId, languageId);
            orderDataMap.put("policyAlert", policyAlert);
        }
        Map<String, Object> requestSlipData = enableDisableRequestSlip(facilityId, sectionCode);
        orderDataMap.put("enabled", requestSlipData.get("enabled"));
        orderDataMap.put("printRequestSlip", requestSlipData.get("printRequestSlip"));
        List<Map<String, Object>> currentSpecimen = getOrderClinicalHistory(specimenNo, patientId, languageId, sectionCode);
        if (currentSpecimen != null) {
            orderDataMap.put("currentSpecimen", currentSpecimen);
        } else {
            orderDataMap.put("currentSpecimen", Collections.emptyList()); // or null, based on your use case
        }

        String priority = requestHeader.get().getPriority() != null ? requestHeader.get().getPriority() : null;

        boolean priorityYn = false;
        if(priority == null || "N".equals(priority)) {
            priorityYn = false;
        }  else {
            priorityYn = true;
        }

        orderDataMap.put("prioritySpecimen", priorityYn);

        log.debug("Successfully populated clinical history for currentSpecimen: {}", currentSpecimen);

        log.debug("Successfully populated specimen details for Specimen No: {}", specimenNo);
        return orderDataMap;
    }

    /**
     * Validates a clinical text item for a given specimen number, facility, and section.
     *
     * <p>This method performs the following validations:
     * <ul>
     *   <li>Checks if the combination of specimen number, facility ID, and clinical text code already exists.</li>
     *   <li>Retrieves the status and description of the clinical text.</li>
     *   <li>Throws appropriate business exceptions if status is not valid for further processing.</li>
     * </ul>
     *
     * @param clinicalTextCode The clinical text code to validate.
     * @param specimenNo       The specimen number.
     * @param facilityId       The ID of the facility.
     * @param languageId       The language identifier for error messages.
     * @param sectionCode      The section code related to the clinical text.
     * @return A map containing the status and description of the clinical text.
     * @throws DataAccessException if a database access error occurs.
     * @throws BusinessException if any business rule validation fails.
     */
    public Map<String, Object> whenValidateItemForClinicalText(
            String clinicalTextCode,
            String specimenNo,
            String facilityId,
            String languageId,
            String sectionCode
    ) throws DataAccessException {


        Map<String, Object> clinicalDescriptionMap = new HashMap<>();

        if (specimenNo != null && clinicalTextCode != null) {
            int count = clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
                    specimenNo, facilityId, clinicalTextCode);
            log.debug("Count of existing records for validation: {}", count);

            if (count > 0) {
                String errorMessage = ErrorCodes.ERROR_009160 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_009160, languageId);
                log.error("Duplicate clinical text found for specimen: {}. Throwing exception: {}", specimenNo, errorMessage);
                throw new BusinessException(ErrorCodes.ERROR_009160, errorMessage);
            }
        }

        Map<String, Object> clinicalDescriptionStatusMap =
                getClinicalDescription(sectionCode, languageId, clinicalTextCode);

        String status = clinicalDescriptionStatusMap.get("status") != null
                ? clinicalDescriptionStatusMap.get("status").toString()
                : YesOrNoValue.NO.getValue();

        String description = clinicalDescriptionStatusMap.get("longDesc") != null
                ? clinicalDescriptionStatusMap.get("longDesc").toString()
                : null;

        String clinicalText = clinicalDescriptionStatusMap.get("clinical_text") != null
                ? clinicalDescriptionStatusMap.get("clinical_text").toString()
                : null;

        log.debug("Clinical description status: {}, description: {}", status, description);

        clinicalDescriptionMap.put("status", status);
        clinicalDescriptionMap.put("description", description);
        clinicalDescriptionMap.put("clinicalText", clinicalText);

        if (YesOrNoValue.NO.getValue().equalsIgnoreCase(status)) {
            String errorMessage = ErrorCodes.ERROR_RL6015 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6015, languageId);
            log.error("Status is NO for clinical text. Throwing exception: {}", errorMessage);
            throw new BusinessException(ErrorCodes.ERROR_RL6015, errorMessage);
        } else if ("S".equalsIgnoreCase(status)) {
            String errorMessage = ErrorCodes.ERROR_RL6016 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6016, languageId);
            log.error("Status is S (Suspended or special case) for clinical text. Throwing exception: {}", errorMessage);
            throw new BusinessException(ErrorCodes.ERROR_RL6016, errorMessage);
        }

        return clinicalDescriptionMap;
    }

    /**
     * Procudeure WHEN-VALIDATE-ITEM-RLTREQST
     * This procedure is to validate numeric result in Resgistration Form
     * DETAILBLK - NUMERIC_RESULT
     * @param testCode
     * @param numericResult
     * @param sectionCode
     * @param languageId
     * @return
     */
    private Map<String,Object> validateTestCodeForRegistration(String testCode, String numericResult,
                                                               String sectionCode, String languageId,
                                                               Map<String,Object> response, String callingFrom) throws DataAccessException {
        TestCodeDto testCodeDto = getTestCodeDto(testCode, sectionCode, languageId);
        if(response == null) {
            response = new HashMap<>(1);
        }

        String groupTestYn = testCodeDto.getGroupTestYn() != null ? testCodeDto.getGroupTestYn() : YesOrNoValue.NO.getValue();

        if (groupTestYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
            List<RlGroupTestDetail> groupTestDetails = rlGroupTestDetailRepository.getTestDetailsGroup(testCode);

            // Collect all testCodes in group
            List<String> testCodes = groupTestDetails.stream()
                    .map(detail -> detail.getId().getTestCode())
                    .collect(Collectors.toList());

            List<TestCodeDto> testCodeDtoList = rlTestCodeLangVWRepository.findTestDetailsForCodesIn(testCodes, sectionCode, languageId);

            Map<String, TestCodeDto> dtoMap = new HashMap<>();
            for (TestCodeDto dto : testCodeDtoList) {
                dtoMap.put(dto.getTestCode(), dto);
            }

            for (RlGroupTestDetail groupTest : groupTestDetails) {
                String innerTestCode = groupTest.getId().getTestCode();
                TestCodeDto groupDto = dtoMap.get(innerTestCode);
                if (groupDto != null) {
                    checkErrorFlagBasedOnNumericResult(groupDto.getResultNameText(), numericResult,
                            languageId, groupDto.getErrorWarningFlag(), response, callingFrom);
                }
            }
        } else {
            checkErrorFlagBasedOnNumericResult(testCodeDto.getResultNameText(), numericResult,
                    languageId, testCodeDto.getErrorWarningFlag(), response, callingFrom);
        }

        return response;
    }


    /**
     *This procedure validate numeric prefix and num result
     * @param testCode
     * @param numericPrefix
     * @param numericResult
     * @param sectionCode
     * @param languageId
     * @param response
     * @param callingFrom
     * @return
     */
    @Override
    public Map<String,Object> validateNumResult(String testCode,String numericPrefix, String numericResult, String sectionCode, String languageId,Map<String,Object> response, String callingFrom) throws DataAccessException {
        log.debug("Validate Num Result param field testCode : {} numericPrefix: {} numericResult: {}",  testCode, numericPrefix, numericResult);
        TestCodeDto testCodeDto = getTestCodeDto(testCode, sectionCode, languageId);
        String resultText = testCodeDto.getNumericResultYn();
        if(resultText != null && StringUtils.isNotBlank(numericPrefix) && !Arrays.asList("+","<",">","-").contains(numericPrefix)) {
            String errorMessage = ErrorCodes.ERROR_RL1070  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1070,languageId);
            throw new BusinessException(ErrorCodes.ERROR_RL1070, errorMessage);
        }
        return validateTestCodeForRegistration(testCode,numericResult,sectionCode,languageId,null,null);
    }

    /**
     * Validates and detects duplicate comment codes in the request payload.
     * Throws ERROR_RL3091 if any duplicate code is found.
     *
     * @param requestCommentCode List of maps containing comment code entries.
     * @param orderId            Order ID (currently unused but reserved for traceability/logging).
     * @param sectionCode        Section code (currently unused but reserved for traceability/logging).
     * @param languageId         Language ID used for localized error messages.
     * @throws BusinessException if duplicate codes are found.
     */
    @Override
    public void checkDuplicateCommentCodes(List<Map<String, Object>> requestCommentCode, String orderId, String sectionCode, String languageId) {
        validateInputParams(new Object[][]{
                {"Request Comment Code", requestCommentCode},
                {"LanguageId", languageId}
        });

        Set<String> uniqueCodes = new HashSet<>();

        for (Map<String, Object> comment : requestCommentCode) {
            for (Map.Entry<String, Object> entry : comment.entrySet()) {
                if (entry != null && entry.getKey() != null && entry.getKey().startsWith("code")) {
                    String codeValue = entry.getValue() != null ? entry.getValue().toString().trim() : "";
                    if (!codeValue.isEmpty()) {
                        String normalizedCode = codeValue.toLowerCase();
                        if (!uniqueCodes.add(normalizedCode)) {
                            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3091, languageId);
                            throw new BusinessException(
                                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                                    ErrorCodes.ERROR_RL3091 + " - " + errorMessage
                            );
                        }
                    }
                }
            }
        }
    }

    /**
     * Validates the status of comment codes. For each code:
     * - Throws ERROR_RL1012 if status is 'S' (Suppressed or inactive).
     * - Throws ERROR_RL1011 if status is 'N' (Not valid or not found).
     *
     * @param requestCommentCode List of maps containing comment code entries.
     * @param orderId            Order ID (for traceability/logging).
     * @param sectionCode        Section code used for querying status.
     * @param languageId         Language ID used for localized error messages.
     * @throws BusinessException if the comment code is not valid or suppressed.
     */
    @Override
    public void checkCommentCodeStatus(List<Map<String, Object>> requestCommentCode, String orderId, String sectionCode, String languageId) {
        validateInputParams(new Object[][]{
                {"Request Comment Code", requestCommentCode},
                {"Section Code", sectionCode},
                {"LanguageId", languageId}
        });

        for (Map<String, Object> comment : requestCommentCode) {
            for (Map.Entry<String, Object> entry : comment.entrySet()) {
                if (entry != null && entry.getKey() != null && entry.getKey().startsWith("code")) {
                    String codeValue = entry.getValue() != null ? entry.getValue().toString().trim() : "";
                    if (!codeValue.isEmpty()) {
                        List<String> requestCodeStatus = requestCommentCodeLanguageVwRepository
                                .getRequestCodeStatus(codeValue, sectionCode, languageId);

                        if (requestCodeStatus == null || requestCodeStatus.isEmpty()) {
                            requestCodeStatus = List.of(Variables.VAR_N);
                        }

                        for (String status : requestCodeStatus) {
                            if (Variables.VAR_S.equals(status)) {
                                String errorMessage = ErrorCodes.ERROR_RL1012 + "- " +
                                        getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1012, languageId);
                                throw new BusinessException(
                                        String.valueOf(HttpStatus.NOT_FOUND.value()),
                                        errorMessage
                                );
                            } else if (Variables.VAR_N.equals(status)) {
                                String errorMessage = ErrorCodes.ERROR_RL1011 + "- " +
                                        getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1011, languageId);
                                throw new BusinessException(
                                        String.valueOf(HttpStatus.NOT_FOUND.value()),
                                        errorMessage
                                );
                            }
                        }
                    }
                }
            }
        }
    }

    private TestCodeDto getTestCodeDto (String testCode, String sectionCode, String languageId) {
        TestCodeDto testCodeDto =rlTestCodeLangVWRepository.findTestDetails(testCode, sectionCode, languageId);
        if(testCodeDto == null) {
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), "Invalid Test Code");
        }
        return  testCodeDto;
    }

    /**
     * Validates and processes the numeric result based on input flags and values.
     * <p>
     * This method performs the following logic:
     * <ul>
     *   <li>If {@code resultText} is not {@code null} and {@code numericResult} is {@code null},
     *       it checks the {@code warningFlag}:
     *     <ul>
     *       <li>If {@code warningFlag} is "E" and {@code callingFrom} is {@code null}, it throws a {@link BusinessException}
     *           with error code {@code RL1071}.</li>
     *       <li>If {@code warningFlag} is "E" and {@code callingFrom} is not {@code null}, it adds an error response to the map.</li>
     *       <li>If {@code warningFlag} is not "E", it adds a test code alert to the response.</li>
     *     </ul>
     *   </li>
     *   <li>If {@code numericResult} is not {@code null}, it attempts to parse it into a {@code Double}.
     *       If parsing fails, a {@link BusinessException} with error code {@code RL1093} is thrown.</li>
     * </ul>
     *
     * @param resultText   the result text string (may be {@code null})
     * @param numericResult the numeric result as a string to be parsed (may be {@code null})
     * @param languageId   the language ID for localized error messages
     * @param warningFlag  the warning flag that determines how to respond (e.g., "E" for error)
     * @param response     the response map that will be updated with either error details or the parsed result
     * @param callingFrom  optional context string to differentiate caller source
     *
     * @throws BusinessException if a required numeric value is missing or not parsable
     */
    private void checkErrorFlagBasedOnNumericResult(String resultText, String numericResult,String languageId,String warningFlag,Map<String,Object> response,String callingFrom) {
        log.debug("method checkErrorFlagBasedOnNumericResult resultText : {}, numericResult: {}",resultText, numericResult);
        if(resultText != null && StringUtils.isBlank(numericResult)) {
            String message = ErrorCodes.ERROR_RL1071 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1071,languageId);
            if(Variables.VAR_E.equals(warningFlag)) {
                if(callingFrom == null) {
                    throw new BusinessException(ErrorCodes.ERROR_RL1071, message);
                } else {
                    response.put(DISPLAY_ERROR, Map.of("testCode", response.get("testCatalogDetails"),"message", message, "code", ErrorCodes.ERROR_RL1071));
                }
            } else {
                response.put(TEST_CODE_ALERT, Map.of("errorText", message, "errorCode", ErrorCodes.ERROR_RL1071));
            }
        }
        if (StringUtils.isNotBlank(numericResult)) {
            try{
                response.put("numericResult",Double.parseDouble(numericResult.trim()));
            } catch (NumberFormatException e) {
                String errorMessage = ErrorCodes.ERROR_RL1093  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1093,languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL1093, errorMessage);
            }
        }
    }



}