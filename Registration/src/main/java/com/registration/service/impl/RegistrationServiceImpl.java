package com.registration.service.impl;

import static com.registration.constant.Defaultvalues.APPLICATION_VERSION;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.Date;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.emlis.common.service.HelperService;
import com.registration.dto.*;
import com.registration.model.*;
import com.registration.constant.NumberConstants;
import com.registration.constant.*;
import com.registration.repository.*;
import com.registration.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.enums.EpisodeType;
import com.registration.enums.Status;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.exception.InvalidInputException;
import com.registration.exception.ResourceNotFoundException;
import com.registration.model.compositekeys.RlRequestDetailId;
import com.registration.model.compositekeys.SyReportGenerateRequestId;
import com.registration.util.DateUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import io.micrometer.common.util.StringUtils;
import java.sql.CallableStatement;
import java.sql.Types;
import java.time.*;
import java.time.temporal.ChronoUnit;
import com.emlis.common.service.RecordGroupRedisService;

/**
 * Implementation of the RegistrationService interface.
 * Handles business logic related to registration and retrieving details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final ApiService apiService;
    final ObjectMapper objectMapper;
    private final SpecimenTypeCodeLangRepository specimenTypeCodeLangRepository;
    final RlIntervalTestTempRepository rlIntervalTestTempRepository;
    final RlIntervalTestSpecimenRepository rlIntervalTestSpecimenRepository;
    private final RlRequestDetailRepository rlRequestDetailRepository;
    final TestCodeRepository testCodeRepository;
    private final OrOrderCatalogRepository orOrderCatalogRepository;
    private final OrOrderCatalogProcLinkRepository orderCatalogProcLinkRepository;
    private final MrTermCodeRepository mrTermCodeRepository;
    private final SpecimensForVerifyRepository specimensForVerifyRepository;
    private final SmMessageRepository smMessageRepository;
    private final JdbcTemplate jdbcTemplate;
    private final SectionCtlDtlRepository sectionCtlDtlRepository;
    private final NeonateMotherSpecimenRepository neonateMotherSpecimenRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    final RLReportsRepository rlReportsRepository;
    private final SectionDetailRepository sectionDetailRepository;
    final InstrumentLabelPrintRepository instrumentLabelPrintRepository;
    private final AnalyzerRequestRepository analyzerRequestRepository;
    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;
    private final RlOrderReflexTestRepository rlOrderReflexTestRepository;
    private final SectionCodeRepository sectionCodeRepository;
    private final OROrderRepository orOrderRepository;
    final OROrderLineLBRepository orOrderLineLBRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    final SmMessageViewRepository smMessageViewRepository;
    private final OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    private final ApiEndpoints apiEndpoints;
    private final ErrorCodeHandlingService errorCodeHandlingService;
    private final InsertReflexTestService insertReflexTest;
    private final RLParamRepository rLParamRepository;
    private final ReferralLanguageRepository referralRepository;
    private final OpClinicLangRepository opClinicLangRepository;
    private final IpNursingUnitLangRepository ipNursingUnitLangRepository;
    private final PatientCountryAndLanguageRepository patientCountryAndLanguageRepository;
    private final BlAmReferralRepository blAmReferralRepository;
    private final RlReferralRepository rlReferralRepository;
    private final RlCategoryCodeRepository rlCategoryCodeRepository;
    private final CategoryCodeLangVwRepository categoryCodeLangVwRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final HelperService helperService;
    @Lazy
    @Autowired
    private PreInsertDetailBlock preInsertDetailBlock;
    @Lazy
    @Autowired
    private PreInsertHeaderBlkServiceImpl preInsertHeaderBlkServiceImpl;
    @Lazy
    @Autowired
    private PostInsertDetailBlkService postInsertDetailBlkService;
    @Lazy
    @Autowired
    private PostInsertHeaderBlkService postInsertHeaderBlkService;
    @PersistenceContext
    private final EntityManager entityManager;
    private final OperationalModulesRepository operationalModulesRepository;
    private final PatientMasterRepository patientMasterRepository;
    private final RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    public static final String ERROR_BL0633 = "BL0633";
    public static final String ERROR_TEXT = "errorText";
    public static final String SYS_MESSAGE_ID = "systemMessageId";
    public static final String MRSTAT = "MRSTAT";
	public static final String ERROR_CODE = "errorCode";
	public static final String DATEFORMAT = "dd/MM/yyyy HH:mm";
    public static final String CHANGE_DATE = "CHANGE_DATE";
    public static final String PERROR = "PERROR";
    public static final String SECTION_IND = "CC";
    private final RlOnlineInstrumentRepository rlOnlineInstrumentRepository;
    private final RlOnlineInstrumentTestRepository rlOnlineInstrumentTestRepository;
    private final RLParamRepository rlParamRepository;
    private final RlSpecimenBarcodeRepository rlSpecimenBarcodeRepository;
    private final RlSpecimenTypeForTestRepository rlSpecimenTypeForTestRepository;
    final SyReportGenerateRequestRepository syReportGenerateRequestRepository;
    final GenerateDocumentService generateDocumentService;
    private final SampleDetailsRepository sampleDetailsRepository;
    public static final String ALERT = "isAlert";
    public static final String MESSAGE = "message";
    public static final String ERROR_MESG = "ERROR_MESG";
    public static final String ERROR_FLAG = "ERROR_FLAG";
    private static final String COLLECTION_DATE_TIME = "collectionDateTime";
    private static final String EPISODE_ID = "episodeId";
    private static final String PATIENT_ID = "patientId";
    private static final String LK_BD_INDICATOR = " lkBtBdIndicator";
    private static final String REF_SOURCE_CODE = " refSourceCode";
    private static final String ENCOUNTER_ID = "encounterId";
    private static final String TRANS_TYPE = "transactionType";
    private static final String EXT_PATIENT_STATUS = "pExtPatStatus";
    private static final String DATE_OF_BIRTH = "dateOfBirth";
    private static final String ACTUAL_DOB_YN = "actualDobYn";
    private static final String SOURCE_DESCRIPTION = "sourceDesciption";
    private static final String COUNT = "count";
    private static final String PROMPT_RESULT = "promptResult";
    private static final String PROCESS_DATE = "processDate";
    private static final String ENABLE = "enable";
    private static final String DISABLE = "disable";
    private static final String GROUP_TEST_YN="group_test_yn";
    public static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String RESULT_CALLING_FUNCTION = "RESULT";
    public static final String FIRST_LEVEL_CALLING_FUNCTION = "FRF";
    public static final String SECOND_LEVEL_CALLING_FUNCTION = "SRF";
    private static final String DURATION_UNIT_MINUTES = "MTS";
    private static final String DURATION_UNIT_HOURS = "HRS";
    private static final String DURATION_UNIT_DAYS = "DYS";



    public static final String DB_ERROR_CODE ="errorCode";
    private final GroupService groupService;
    private final RecordGroupRedisService recordGroupRedisService;
    private final OrderStatusCodeRepository orderStatusCodeRepository;


    /**
     * Retrieves registration details, including order and patient information.
     *
     * @param facilityId         The ID of the facility associated with the request.
     * @param specimenNo         The unique identifier for the specimen.
     * @param languageId         The language ID for localization.
     * @param applicationVersion The application version of the client making the request.
     * @return A map containing combined order and patient details.
     * @throws IOException          If an I/O error occurs during API calls.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    @Override
    public Map<String, Object> getRegistrationDetails(
            String facilityId,
            String specimenNo,
            String languageId,
            String applicationVersion,
            String userId,
            String callingForm,
            String workStationNo
    ) throws IOException, InterruptedException {
        log.info("Fetching registration details for Facility ID: {}, Specimen No: {}, Language ID: {}, App Version: {}",
                facilityId, specimenNo, languageId, applicationVersion);

        if (specimenNo.matches("\\d+")) {
            List<Integer> specimenPrefixList = sectionCodeRepository.findSpecimenPrefixForSectionInd(SECTION_IND);
            int specimenPrefix = Integer.parseInt(specimenNo.substring(0, 2));
            if(!specimenPrefixList.contains(specimenPrefix)){
                throw new ResourceNotFoundException(ErrorCodes.ERROR_RL1078, ErrorCodes.ERROR_RL1078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, languageId));
            }
        }
        Map<String ,Object> ordercommentsMap = new HashMap<>();
        Map<String, Object> registrationDetails = new HashMap<>();
        Map<String, Object> specimenDetailMap = new HashMap<>();

        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/form-init/" + specimenNo + "/" + facilityId + "/" + languageId + "/"+ applicationVersion +"/"+callingForm+"?workStationNo="+workStationNo);
        Map<String, Object> formInitMap;
        if (response.statusCode() != HttpStatus.OK.value()){
            Map<String, Object>  errorMap= objectMapper.readValue(response.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("message").toString();
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);        }
        else {
            formInitMap = objectMapper.readValue(response.body(), new TypeReference<>() {});
        }
        registrationDetails.putAll(formInitMap);

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "specimen-unit-logon-validation")
                .queryParam("specimenNo", specimenNo)
                .queryParam("facilityId", facilityId)
                .queryParam("calledFromSpecimenNoOrClose", "ND_SPECIMEN_NO")
                .queryParam("languageId", languageId)
                .queryParam("applicationVersion", applicationVersion)
                .queryParam("workStationNo", workStationNo)
                .queryParam("callingForm", callingForm);
        String url = uriBuilder.toUriString();
        HttpResponse<String> specimenDetailMapResponse = apiService.makeApiCallForGet(url);

        if (specimenDetailMapResponse.statusCode() != HttpStatus.OK.value()){
            Map<String, Object>  errorMap= objectMapper.readValue(specimenDetailMapResponse.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("message").toString();
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);        }
        else {
            specimenDetailMap = objectMapper.readValue(specimenDetailMapResponse.body(), new TypeReference<>() {});
        }
        registrationDetails.putAll(specimenDetailMap);

        String orderTypeCode = (String) specimenDetailMap.get("orderTypeCode");
        // Fetch order details via API
        String orderDetailUrl = apiEndpoints.getOrder() + "api/order/validate-orderId/"
            + facilityId + "/"
            + specimenNo + "/"
            + languageId + "/"
            + applicationVersion + "/"
            + specimenDetailMap.get("orderId").toString()+"/"
            + specimenDetailMap.get("orderTypeCode").toString() + "/"
            + workStationNo   ;
        HttpResponse<String> orderDetailResponse = apiService.makeApiCallForGet(orderDetailUrl);
        Map<String, Object> orderDetails;
        if (response.statusCode() != HttpStatus.OK.value()){
            Map<String, Object>  errorMap= objectMapper.readValue(response.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("message").toString();
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        else {
            orderDetails = objectMapper.readValue(orderDetailResponse.body(), new TypeReference<>() {});
            errorCodeHandlingService.handleErrorCodeRL3209(orderDetails.get("patientId").toString(),
					orderDetails.get("episodeType").toString(), languageId);
        }
        String patientId = orderDetails.get("patientId").toString();
        String orderId = specimenDetailMap.get("orderId").toString();
        String sourceCode = specimenDetailMap.get("sourceCode").toString();
        String consultantCode = specimenDetailMap.get("consultantCode") != null ? specimenDetailMap.get("consultantCode").toString() : null;
        String episodeType = orderDetails.get("episodeType").toString();
        String episodeId = episodeType.equals("Inpatient") ? EpisodeType.I.getValue() : EpisodeType.O.getValue();
        String sourceType = specimenDetailMap.get("sourceTypeShort").toString();
        String orderStatus = orderDetails.get("orderStatus").toString();
        String orderStatusType = orOrderLineRepository.findOrderStatusTypeByStatusCode(orderStatus);
        String performSiteCode = specimenDetailMap.get("performSiteCode") != null ? specimenDetailMap.get("performSiteCode").toString() : null;
        String sectionCode = specimenDetailMap.get("sectionCode") != null ? specimenDetailMap.get("sectionCode").toString() : null;

        UriComponentsBuilder uriBuilderComments = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "ordercomments")
                .queryParam("orderId", orderId)
                .queryParam("specimenNo", specimenNo)
                .queryParam("patientId", patientId)
                .queryParam("sectionId", sectionCode)
                .queryParam("orderTypeCode", orderTypeCode)
                .queryParam("languageId", languageId);
        String Orderurl = uriBuilderComments.toUriString();
        HttpResponse<String> orderCommentsMapResponse = apiService.makeApiCallForGet(Orderurl);

        if (orderCommentsMapResponse.statusCode() != HttpStatus.OK.value()){
            Map<String, Object>  errorMap= objectMapper.readValue(orderCommentsMapResponse.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("message").toString();
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);        }
        else {
            ordercommentsMap = objectMapper.readValue(orderCommentsMapResponse.body(), new TypeReference<>() {});
        }
        registrationDetails.putAll(ordercommentsMap);
        whenValidateItemSourceCode(sourceCode, specimenNo, sourceType, episodeType, facilityId, applicationVersion, null, languageId);
        whenValidateItem(orderId, sourceCode, consultantCode, episodeId, facilityId, languageId);
        whenValidateItemForTestCode(orderStatusType,languageId);
        whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, performSiteCode, userId);
        registrationDetails.putAll(orderDetails);
        String specimenTypeCode = String.valueOf(orderDetails.get("specType"));
        whenValidateItemBySpecTypeCode(specimenTypeCode,languageId );
        String specTypeDesc = getSpecimenDescription(specimenTypeCode, languageId);
        registrationDetails.put("specTypeDesc", specTypeDesc);
       return registrationDetails;
    }

    /**
     * Retrieves registration details, including order and patient information, tailored for acknowledgment scenarios.
     *
     * This method fetches registration details with additional processing specific to acknowledgment actions.
     * It makes API calls to initialize the form and validate order details using acknowledgment-specific endpoints.
     *
     * @param facilityId         The ID of the facility associated with the request.
     * @param specimenNo         The unique identifier for the specimen.
     * @param languageId         The language ID for localization.
     * @param applicationVersion The application version of the client making the request.
     * @return A map containing combined order and patient details, including the specimen type description.
     * @throws IOException          If an I/O error occurs during API calls.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    @Override
    public Map<String, Object> getRegistrationDetailsAck(
            String facilityId,
            String specimenNo,
            String languageId,
            String applicationVersion,
            String callingForm
    ) throws IOException, InterruptedException {
        log.info("Fetching registration details for Facility ID: {}, Specimen No: {}, Language ID: {}, App Version: {}",
                facilityId, specimenNo, languageId, applicationVersion);

        if (specimenNo.matches("\\d+")) {
            List<Integer> specimenPrefixList = sectionCodeRepository.findSpecimenPrefixForSectionInd(SECTION_IND);
            int specimenPrefix = Integer.parseInt(specimenNo.substring(0, 2));
            if(!specimenPrefixList.contains(specimenPrefix)){
                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "Given SpecimenNo is not from Chemistry Department");
            }
        }

        Map<String, Object> registrationDetails = new HashMap<>();

        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/form-init-ack/" + specimenNo + "/" + facilityId + "/" + languageId + "/"+ applicationVersion);
        Map<String, Object> formInitMap;
        if (response.statusCode() != HttpStatus.OK.value()){
            Map<String, Object>  errorMap= objectMapper.readValue(response.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("message").toString();
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);        }
        else {
            formInitMap = objectMapper.readValue(response.body(), new TypeReference<>() {});
        }
        registrationDetails.putAll(formInitMap);
        String registerDateTime = formInitMap.get("registerDateTime").toString();
        // Fetch order details via API
        String orderDetailUrl = apiEndpoints.getOrder() + "api/order/validate-orderId-ack/"
                + facilityId + "/"
                + specimenNo + "/"
                + languageId + "/"
                + applicationVersion + "/"
                + formInitMap.get("orderId").toString()+"/"
                + formInitMap.get("orderTypeCode").toString();
        HttpResponse<String> orderDetailResponse = apiService.makeApiCallForGet(orderDetailUrl);
        Map<String, Object> orderDetails;
        if (response.statusCode() != HttpStatus.OK.value()){
            Map<String, Object>  errorMap= objectMapper.readValue(response.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("message").toString();
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        else {
            orderDetails = objectMapper.readValue(orderDetailResponse.body(), new TypeReference<>() {});
        }
        registrationDetails.putAll(orderDetails);
        String specimenTypeCode = String.valueOf(orderDetails.get("specType"));
        String specTypeDesc = getSpecimenDescription(specimenTypeCode, languageId);
        registrationDetails.put("specTypeDesc", specTypeDesc);

        return registrationDetails;
    }

    /**
     * Retrieves the description of a specimen type based on its type code and language ID.
     *
     * <p>This method fetches the specimen description from the repository using the specified
     * specimen type code and language ID.</p>
     *
     * <p>Referred procedure: GET-SPECIMEN_TYPE_DESC</p>
     *
     * @param specimenTypeCode the code representing the specimen type.
     * @param languageId       the ID representing the language for the description.
     * @return the description of the specimen type, or {@code null} if no matching record is found.
     */
    @Override
    public String getSpecimenDescription(String specimenTypeCode, String languageId) {
        log.info("Fetching specimen description for Specimen Type Code: {} and Language ID: {}", specimenTypeCode, languageId);

        String specimenDescription = specimenTypeCodeLangRepository.findSpecimenDescriptionByTypeCodeAndLanguageId(specimenTypeCode, languageId);

        if (specimenDescription == null || specimenDescription.isEmpty()) {
            log.warn("No specimen description found for Specimen Type Code: {} and Language ID: {}", specimenTypeCode, languageId);
            //throw new ResourceNotFoundException("Specimen description not found for the given Specimen Type Code and Language ID.");
        }

        log.info("Specimen description fetched successfully for Specimen Type Code: {}", specimenTypeCode);
        return specimenDescription;

    }


     /**
     * Procedure : INSERT_SPECIMENS_INTO_REQUEST
     * Inserts specimens into a request.
     *
     * @throws IOException        if an I/O error occurs
     * @throws InterruptedException if the operation is interrupted
     */
    public Map<String, Object> insertSpecimensIntoRequest(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException {
        log.info("Starting specimen insertion");
        Map<String, Object> insertSpecimensIntoRequestMap = new HashMap<>();
        String vCancelCode = "";
        String vLongDesc = "";
        String vStat = "";
        String lCancelledYn = null;
        String lCancelCode;
        String lCancelledReason;
        String lStatus;
        String ndSpecGenYN = "Y";
        String pVersion = "4.1";
        String ndHmcYN = "N";
        String ndSpecNoUniqueInEntPrYN = "N";

        String patientMarkerYn;
        String billedYn = null;
        String referredTestYn = null;
        String referredLabCode = null;
        LocalDateTime dateSent = null;
        LocalDateTime dateReceived = null;
        String addedById = null;
        String modifiedById = null;
        LocalDateTime addedDate = null;
        LocalDateTime modifiedDate = null;
        String releasedById = null;
        LocalDateTime releasedDate = null;
        Integer numTests = null;
        Integer numEssential = null;
        String numericResult = null;
        String numericPrefix =  null;
        LocalDateTime resultPrintedDate = null;
        String performingPhysicianId = null;
        Integer orderLineNo = null;
        String mirrorNdPhysFolipYn = "N";
        String perfPhysicianId = null;
        String blngServCode = null;
        String blngServPanelInd = null;
        String lReflexTestYn = null;
        String vErrCode;
        int count = 1;
        int lCounter = 0;
        String userId = registrationRequest.getUser();
        String sessionId = null;
        String addedAtWsNumber = registrationRequest.getWorkStationNo();
        String modifiedAtWsNumber = registrationRequest.getWorkStationNo();

        List<RlIntervalTestTemp> intervalTestList = rlIntervalTestTempRepository.getIntervalTest(registrationRequest.getOperatingFacilityId() != null ? registrationRequest.getOperatingFacilityId() : null, userId);
        log.debug("Retrieved {} interval tests for specimenNo: {}", intervalTestList.size());

        for (RlIntervalTestTemp intervalTest : intervalTestList) {
            if (ndSpecGenYN.equals("Y")) {
//                if (APPLICATION_VERSION.equals(pVersion) || ndHmcYN.equals("N") || ndSpecNoUniqueInEntPrYN.equals("N")) {
//                    HttpResponse<String> response = apiService.makeApiCallForPut(apiEndpoints.getOrder() + "api/order/updateNexSpecimen" + "/" + intervalTest.getSpecimenNo() + "/" + intervalTest.getOperatingFacilityId() + "/" + registrationRequest.getSectionCode() + "/" + true,
//                            null
//                    );
//                    log.info(response.body());
//                } else {
//                    HttpResponse<String> response = apiService.makeApiCallForPut(apiEndpoints.getOrder() + "api/order/updateNexSpecimen" + "/" + intervalTest.getSpecimenNo() + "/" + intervalTest.getOperatingFacilityId() + "/" + registrationRequest.getSectionCode() + "/" + false,
//                            null
//                    );
//                    log.info(response.body());
//                }
            }
            checkCancelCodeForSuspend(vCancelCode, vLongDesc, vStat);
            String toBeCancelledYn = intervalTest.getToBeCancelledYn() == null ? "N" : intervalTest.getToBeCancelledYn();
            if (toBeCancelledYn.equals("Y")) {
                lCancelledYn = "Y";
                lCancelCode = vCancelCode;
                lCancelledReason = vLongDesc;
                lStatus = "R";

            } else {
                lCancelledYn = "N";
                lCancelCode = null;
                lCancelledReason = null;
                lStatus = null;
            }

            List<ClinicalCommentDTO> clinicalComments = new ArrayList<>();
            ClinicalCommentDTO comment1 = new ClinicalCommentDTO();

            comment1.getClinicalTextCode();
            comment1.getClinicalText();
            comment1.getClinicalDescription();
            clinicalComments.add(comment1);
            String verifyRequest = getSectionVerifyRequest(registrationRequest.getOperatingFacilityId(), registrationRequest.getSectionCode(), languageId,
                    registrationRequest.getRequestCheckFlag());
            String requestCheck;
            if (YesOrNoValue.YES.getValue().equalsIgnoreCase(verifyRequest)) {
                requestCheck = "V";
            } else if(YesOrNoValue.NO.getValue().equalsIgnoreCase(verifyRequest)) {
                requestCheck = "R";
            } else{
                requestCheck = "V";
            }
            registrationRequest.setRequestCheck(requestCheck);
            RequestHeader requestHeader = createRequestHeader((String) registrationRequest.getOperatingFacilityId(),
                    intervalTest.getSpecimenNo(),
                    (String) registrationRequest.getPatientId(),
                    (String) registrationRequest.getSectionCode(),
                    (Long) registrationRequest.getEncounterId(),
                    (String) registrationRequest.getPatientClass(),
                    (String) registrationRequest.getEpisodeType(),
                    (Integer) registrationRequest.getEpisodeNo(),
                    (Integer) registrationRequest.getTfrVisitNo(),
                    (String) registrationRequest.getSourceType(),
                    (String) registrationRequest.getSourceCode(),
                    (String) registrationRequest.getConsultantCode(),
                    (String) registrationRequest.getWardCode(),
                    (String) registrationRequest.getRoomNum(),
                    (String) registrationRequest.getBedNum(),
                    intervalTest.getCollectionDateTime(),
                    intervalTest.getCollectionDateTime(),
                    intervalTest.getCollectionDateTime(),
                    (String) registrationRequest.getSpecimenTypeCode(),
                    (String) registrationRequest.getUrgentIndicator(),
                    (String) registrationRequest.getRequestCommentCode1(),
                    (String) registrationRequest.getRequestCommentDesc1(),
                    (String) registrationRequest.getRequestCommentCode2(),
                    (String) registrationRequest.getRequestCommentDesc2(),
                    (String) registrationRequest.getRequestCommentCode3(),
                    (String) registrationRequest.getRequestCommentDesc3(),
                    (String) registrationRequest.getTelNum(),
                    (String) registrationRequest.getExtraCopiesTo(),
                    (Integer) registrationRequest.getNoOfSlides(),
                    (String) registrationRequest.getRequestCheck(),
                    (Integer) registrationRequest.getRefSpecimenNo(),
                    (String) registrationRequest.getOrderTypeCode(),
                    (String) registrationRequest.getOrderId(),
                    (String) registrationRequest.getOrderedFacilityId(),
                    1,
                    (String) registrationRequest.getBedClassCode(),
                    (String) registrationRequest.getBill(),
                    (String) registrationRequest.getChrgPatOrExtl(),
                    null,null,null,
                    (String) registrationRequest.getInvoiced(),
                    (String) registrationRequest.getDocTypeCode(),
                    (Integer) registrationRequest.getDocNum(),
                    (Integer) registrationRequest.getAmountPaid(),
                    (String) registrationRequest.getVerifiedId(),
                    parseLocalDateTime(registrationRequest.getVerifiedDate()).orElse(null),
                    (String) registrationRequest.getAddedById(),
                    parseLocalDateTime(registrationRequest.getAddedDate()).orElse(null),
                    (String) registrationRequest.getModifiedById(),
                    parseLocalDateTime(registrationRequest.getModifiedDate()).orElse(null),
                    (String) registrationRequest.getStatus(),
                    (String) registrationRequest.getResultSentYn(),
                    (String) registrationRequest.getReleasedById(),
                    parseLocalDateTime(registrationRequest.getReleasedDate()).orElse(null),
                    parseLocalDateTime(registrationRequest.getResultPrintedDate()).orElse(null),
                    addedAtWsNumber,
                    (String) registrationRequest.getAddedFacilityId(),
                    modifiedAtWsNumber,
                    (String) registrationRequest.getModifiedFacilityId(),
                    (String) registrationRequest.getNumberOFSample(),
                    (String) registrationRequest.getCopy(),
                    (String) registrationRequest.getNumericPrefix(),
                    (String) registrationRequest.getNumericResult(),
                    clinicalComments,
                    registrationRequest.isPrioritySpecimen() ? "Y" : "N",
                    (String) registrationRequest.getRequestCheck()
                    );

            rlRequestHeaderRepository.save(requestHeader);

            if(lCancelledYn.equals("Y") && registrationRequest.getOrderId() != null){

            }

            if(lCounter == 0){
                String groupTestCode = rlIntervalTestSpecimenRepository.findGroupTestCodeBySpecimenAndFacilityAndTestCode(registrationRequest.getSpecimenNo() != null ? Integer.valueOf(registrationRequest.getSpecimenNo()) : null, intervalTest.getOperatingFacilityId(), intervalTest.getTestCode());
                Object[] result = rlRequestDetailRepository.findRequestDetailsByCriteria(registrationRequest.getSpecimenNo() != null ? Long.valueOf(registrationRequest.getSpecimenNo()) : null, intervalTest.getOperatingFacilityId(), intervalTest.getTestCode());
                RlRequestDetailDto rlRequestDetailDto = null;
                if (result != null && result.length >= 66) {  // Ensure array has enough elements
                    rlRequestDetailDto = new RlRequestDetailDto();
                    rlRequestDetailDto.setPatientId((String) (result[2] != null ? result[2] : null)); // Patient ID
                    rlRequestDetailDto.setBilledYn((String) (result[13] != null ? result[13] : null)); // Billed YN
                    rlRequestDetailDto.setSectionCode((String) (result[24] != null ? result[24] : null)); // Section Code
                    rlRequestDetailDto.setNumTests((Integer) (result[5] != null ? result[5] : null)); // Num Tests
                    rlRequestDetailDto.setNumEssential((Integer) (result[6] != null ? result[6] : null)); // Num Essential
                    rlRequestDetailDto.setNumericResult((String) (result[9] != null ? result[9] : null)); // Numeric Result
                    rlRequestDetailDto.setNumericPrefix((String) (result[10] != null ? result[10] : null)); // Numeric Prefix
                    rlRequestDetailDto.setReferredTestYn((String) (result[30] != null ? result[30] : null)); // Referred Test YN
                    rlRequestDetailDto.setReferredLabCode((String) (result[31] != null ? result[31] : null)); // Referred Lab Code
                    rlRequestDetailDto.setDateSent((LocalDateTime) (result[32] != null ? result[32] : null));
                    rlRequestDetailDto.setDateReceived((LocalDateTime) (result[33] != null ? result[33] : null));
                    rlRequestDetailDto.setReleasedById((String) (result[34] != null ? result[34] : null)); // Released By ID
                    rlRequestDetailDto.setReleasedDate((LocalDateTime) (result[35] != null ? result[35] : null));
                    rlRequestDetailDto.setResultPrintedDate((LocalDateTime) (result[36] != null ? result[36] : null));
                    rlRequestDetailDto.setAddedById((String) (result[61] != null ? result[61] : null)); // Added By ID
                    rlRequestDetailDto.setModifiedById((String) (result[63] != null ? result[63] : null)); // Modified By ID
                    rlRequestDetailDto.setAddedDate((LocalDateTime) (result[64] != null ? result[64] : null));
                    rlRequestDetailDto.setModifiedDate((LocalDateTime) (result[65] != null ? result[65] : null));
                    rlRequestDetailDto.setPerformingPhysicianId((String) (result[23] != null ? result[23] : null)); // Performing Physician ID
                    rlRequestDetailDto.setOrderLineNo((Integer) (result[12] != null ? result[12] : null)); // Order Line No
                }
                if(rlRequestDetailDto != null) {
                    String patientId = rlRequestDetailDto.getPatientId();
                    billedYn = rlRequestDetailDto.getBilledYn();
                    String sectionCode = rlRequestDetailDto.getSectionCode();
                    numTests = rlRequestDetailDto.getNumTests();
                    numEssential = rlRequestDetailDto.getNumEssential();
                    numericResult = rlRequestDetailDto.getNumericResult();
                    numericPrefix = rlRequestDetailDto.getNumericPrefix();
                    referredTestYn = rlRequestDetailDto.getReferredTestYn();
                    referredLabCode = rlRequestDetailDto.getReferredLabCode();
                    dateSent = rlRequestDetailDto.getDateSent();
                    dateReceived = rlRequestDetailDto.getDateReceived();
                    releasedById = rlRequestDetailDto.getReleasedById();
                    releasedDate = rlRequestDetailDto.getReleasedDate();
                    resultPrintedDate = rlRequestDetailDto.getResultPrintedDate();
                    addedById = rlRequestDetailDto.getAddedById();
                    modifiedById = rlRequestDetailDto.getModifiedById();
                    addedDate = rlRequestDetailDto.getAddedDate();
                    modifiedDate = rlRequestDetailDto.getModifiedDate();
                    performingPhysicianId = rlRequestDetailDto.getPerformingPhysicianId();
                    orderLineNo = rlRequestDetailDto.getOrderLineNo();

                }
                lCounter++;

            }
            if (YesOrNoValue.YES.getValue().equals(mirrorNdPhysFolipYn)) {
                perfPhysicianId = performingPhysicianId != null ? performingPhysicianId : registrationRequest.getConsultantCode();
            } else {
                perfPhysicianId = registrationRequest.getConsultantCode();
            }

            if(registrationRequest.getOrderId() == null){
                insertIntervalTest(intervalTest.getSpecimenNo(), registrationRequest.getSpecimenNo() != null ? Integer.valueOf(registrationRequest.getSpecimenNo()) : null, intervalTest.getTestCode(), intervalTest.getSeqNo());
            }else{
                updateIntervalTest(intervalTest.getSpecimenNo(), registrationRequest.getSpecimenNo() != null ? Integer.valueOf(registrationRequest.getSpecimenNo()) : null, intervalTest.getTestCode(), intervalTest.getSeqNo());

            }

            RlRequestDetail rlRequestDetail = createRlRequestDetail(registrationRequest.getPatientId(), registrationRequest.getBill(), registrationRequest.getSectionCode(), registrationRequest.getNumTests(), registrationRequest.getNumEssential(), null,
                    null, null, null, null,
                    null, null, registrationRequest.getUser(), registrationRequest.getUser(),
                    addedAtWsNumber, modifiedAtWsNumber, registrationRequest.getAddedFacilityId(),
                    registrationRequest.getModifiedFacilityId(), registrationRequest.getAddedFacilityId(), null, null,
                    null,
                  registrationRequest.getConsultantCode(),  registrationRequest.getOrderLineNo(), registrationRequest.getOperatingFacilityId(),  intervalTest.getSpecimenNo(), intervalTest.getGroupTestCode(), "N", "O", "N", null, null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,null,null, registrationRequest.getNumberOFSample(), registrationRequest.getCopy(),registrationRequest.getNumericPrefix(), registrationRequest.getNumericResult());
            rlRequestDetailRepository.save(rlRequestDetail);

            updateProcedureCoding(registrationRequest.getPatientId(), intervalTest.getSpecimenNo(), intervalTest.getTestCode(), registrationRequest.getOperatingFacilityId(), "Q", ndHmcYN);

            lReflexTestYn = testCodeRepository.findReflexTestYnByTestCode(intervalTest.getTestCode());
            if(YesOrNoValue.YES.getValue().equals(lReflexTestYn) && !YesOrNoValue.YES.getValue().equals(intervalTest.getToBeCancelledYn())) {
//               TODO: Due to GTT flow fails - Saravanan & Nethaji (20-06-2025)
//                Map<String, Object> insertReflexTestAlertMap = insertReflexTest.insertReflexTest(registrationRequest.getSpecimenNo(), intervalTest.getTestCode(),  registrationRequest, "I", perfPhysicianId, registrationRequest.getOperatingFacilityId(), languageId);
//                insertSpecimensIntoRequestMap.putAll(insertReflexTestAlertMap);
            }

            rlIntervalTestTempRepository.deleteIntervalTestTemp(intervalTest.getOperatingFacilityId(), userId, intervalTest.getTestCode());
        }
        return insertSpecimensIntoRequestMap;
    }

    /**
     * procedure used : UPDATE_PROCEDURE_CODING
     * Service method to update procedure coding in the database.
     *
     * <p>This method updates the procedure coding for test results or request details based on the
     * provided parameters. It involves fetching necessary metadata from related tables, applying
     * business rules, and updating either the `rl_request_detail` or `rl_test_result` tables.</p>
     *
     * @param patientId             the ID of the patient
     * @param specimenNo            the specimen number associated with the test
     * @param testCode              the test code
     * @param facilityId            the ID of the operating facility
     * @param reqDetOrTestResult    flag indicating whether to update request detail ('Q') or test result ('R')
     * @param hmcYn                 a flag to bypass specific conditions if set to 'Y'
     */
    @Transactional
    public void updateProcedureCoding(String patientId, Long specimenNo, String testCode, String facilityId, String reqDetOrTestResult, String hmcYn) {
        log.info("Starting updateProcedureCoding with patientId: {}, specimenNo: {}, testCode: {}, facilityId: {}, reqDetOrTestResult: {}, hmcYn: {}",
                patientId, specimenNo, testCode, facilityId, reqDetOrTestResult, hmcYn);

        if (!"Y".equalsIgnoreCase(hmcYn)) {
            log.debug("Product version is 4.1 and hmcYn is not 'Y'.");

            Optional<OrOrderCatalog> catalog = orOrderCatalogRepository.findByContrModIdAndContrMsrPanelIdAndOrderCategory("RL", testCode, "LB");
            log.debug("Retrieved catalog for testCode: {}. Catalog present: {}", testCode, catalog.isPresent());

            String procLinkApplicable = null;
            String termSetId = null;
            String termCode = null;

            if (catalog.isPresent()) {
                OrOrderCatalog catalogData = catalog.get();
                procLinkApplicable = catalogData.getProcLinkApplicable();
                termSetId = catalogData.getTermSetId();
                termCode = catalogData.getTermCode();

                log.debug("Catalog data retrieved: procLinkApplicable: {}, termSetId: {}, termCode: {}", procLinkApplicable, termSetId, termCode);
            }

            if (termSetId == null || termCode == null) {
                log.debug("termSetId or termCode is null. Attempting to retrieve from proc links.");

                List<OrOrderCatalogProcLink> procLinks = orderCatalogProcLinkRepository.findByOrderCatalogCodeAndDefaultYnNot(testCode, "N");
                log.debug("Retrieved {} proc links for testCode: {}", procLinks.size(), testCode);

                for (OrOrderCatalogProcLink link : procLinks) {
                    log.debug("Processing proc link with scheme: {} and code: {}", link.getProcCodingScheme(), link.getProcCode());

                    Optional<MrTermCode> termCodeData = mrTermCodeRepository.findByTermSetIdAndTermCode(link.getProcCodingScheme(), link.getProcCode());
                    if (termCodeData.isPresent()) {
                        termSetId = link.getProcCodingScheme();
                        termCode = link.getProcCode();

                        log.debug("Found termCodeData. Updated termSetId: {}, termCode: {}", termSetId, termCode);
                        break;
                    }
                }
            }

            if ("P".equals(procLinkApplicable) || "R".equals(procLinkApplicable)) {
                log.debug("procLinkApplicable is '{}'. Proceeding to update procedure code.", procLinkApplicable);

                if ("Q".equalsIgnoreCase(reqDetOrTestResult)) {
                    log.debug("reqDetOrTestResult is 'Q'. Updating procedure code for patientId: {}, specimenNo: {}, testCode: {}, facilityId: {}.",
                            patientId, specimenNo, testCode, facilityId);

                    rlRequestDetailRepository.updateProcCodeForRequestDetail(termSetId, termCode, patientId, specimenNo, testCode, facilityId);
                    log.info("Procedure code updated with termSetId: {}, termCode: {}", termSetId, termCode);
                }
            } else {
                log.debug("procLinkApplicable is not 'P' or 'R'. Skipping procedure code update.");
            }
        } else {
            log.debug("Product version is not 4.1 or hmcYn is 'Y'. Skipping procedure code update.");
        }

        log.info("Completed updateProcedureCoding for patientId: {}, specimenNo: {}, testCode: {}", patientId, specimenNo, testCode);
    }


    /**
     * Updates the interval test in the database.
     *
     * Procedure:
     * update_interval_test(cnt.specimen_no, :headerblk.specimen_no, cnt.test_code, cnt.seq_no)
     *
     * @param specimenNo the specimen number from the current interval
     * @param intervalNo the specimen number from the header block
     * @param testCode   the test code of the interval test
     * @param seqNo      the sequence number of the interval test
     */
    private void updateIntervalTest(Long specimenNo, Integer intervalNo, String testCode, Integer seqNo) {
        // Implementation here- TODO
    }



    /**
     * Inserts an interval test into the database.
     *
     * Procedure:
     * insert_interval_test(cnt.specimen_no, :headerblk.specimen_no, cnt.test_code, cnt.seq_no)
     *
     * @param specimenNo the specimen number from the current interval
     * @param intervalNo the specimen number from the header block
     * @param testCode   the test code of the interval test
     * @param seqNo      the sequence number of the interval test
     */
    private void insertIntervalTest(Long specimenNo, Integer intervalNo, String testCode, Integer seqNo) {
        // List<String> testCodeList = testCodeRepository.findTestCodesByGroupTestCode();
    }


    /**
     * Creates an instance of {@link RlRequestDetail} and populates it with the provided details.
     *
     * @param patientId           The ID of the patient.
     * @param billedYn            The indicator whether the request is billed.
     * @param sectionCode         The section code associated with the request.
     * @param numTests            The number of tests associated with the request.
     * @param numEssential        The number of essential tests associated with the request.
     * @param referredTestYn      The indicator whether the test was referred.
     * @param referredLabCode     The lab code for the referred lab.
     * @param dateSent            The date and time when the sample was sent.
     * @param dateRecd            The date and time when the sample was received.
     * @param releasedById        The ID of the user who released the request.
     * @param releasedDate        The date and time when the request was released.
     * @param resultPrintedDate   The date and time when the result was printed.
     * @param addedById           The ID of the user who added the request.
     * @param modifiedById        The ID of the user who last modified the request.
     * @param addedAtWsNo         The workstation number where the request was added.
     * @param modifiedAtWsNo      The workstation number where the request was last modified.
     * @param addedFacilityId     The facility ID where the request was added.
     * @param modifiedFacilityId  The facility ID where the request was last modified.
     * @param facilityId
     * @param id
     * @param addedDate           The date and time when the request was added.
     * @param modifiedDate        The date and time when the request was last modified.
     * @param perfPhysicianId     The ID of the performing physician.
     * @param orderLineNo         The order line number for the request.
     * @param operatingFacilityId The facility ID where the test is operated.
     * @param specimenNo          The specimen number associated with the request.
     * @param numericPrefix       The numeric prefix associated with the result.
     * @param numericResult       The numeric result of the tests.
     * @return RlRequestDetail    A newly created and populated RlRequestDetail object.
     */
    private RlRequestDetail createRlRequestDetail(String patientId, String billedYn, String sectionCode, Integer numTests,
                                                  Integer numEssential,
                                                  String referredTestYn, String referredLabCode, LocalDateTime dateSent,
                                                  LocalDateTime dateRecd, String releasedById, LocalDateTime releasedDate,
                                                  LocalDateTime resultPrintedDate, String addedById, String modifiedById,
                                                  String addedAtWsNo, String modifiedAtWsNo, String addedFacilityId, String modifiedFacilityId,
                                                  String facilityId, String id, LocalDateTime addedDate, LocalDateTime modifiedDate, String perfPhysicianId,
                                                  Integer orderLineNo, String operatingFacilityId, Long specimenNo, String testCode, String groupTestYn, String resultStatus, String printYn,
                                                  Integer lineNo, Integer baseRate, Integer additionalBillingFactor, Integer discountPercent,
                                                  Integer effectiveCharge, Integer grossCharge, Integer discountValue, Integer netCharge,
                                                  String billingServiceCode, String cancelledYn, String cancelledReason, String cancelCode, String parentReflexTest,
                                                  String billTestYn, String servicePanelIndicator, String includeSuspendTestYn, LocalDateTime processDate, String numberOfSample, String copy, String numericPrefix, String numericResult) {

        log.debug("Creating RlRequestDetail with specimenNo: {}", specimenNo);

        // Create the RlRequestDetail object
        RlRequestDetail requestDetail = new RlRequestDetail();
        RlRequestDetailId rlRequestDetailId = new RlRequestDetailId();
        rlRequestDetailId.setSpecimenNo(specimenNo);
        rlRequestDetailId.setTestCode(testCode);
        rlRequestDetailId.setOperatingFacilityId(operatingFacilityId);
        rlRequestDetailId.setPatientId(patientId);
        requestDetail.setId(rlRequestDetailId);

        requestDetail.setGroupTestYn(groupTestYn);
        requestDetail.setNumTests(numTests);
        requestDetail.setNumEssential(numEssential);
        requestDetail.setResultStatus(resultStatus);
        requestDetail.setPrintYn(printYn);
        requestDetail.setNumericResult(numericResult);
        requestDetail.setNumericPrefix(numericPrefix);
        requestDetail.setLineNo(lineNo);
        requestDetail.setOrderLineNo(orderLineNo);
        requestDetail.setBilledYn(billedYn);
        requestDetail.setBaseRate(baseRate);
        requestDetail.setAdditionalBillingFactor(additionalBillingFactor);
        requestDetail.setDiscountPercent(discountPercent);
        requestDetail.setEffectiveCharge(effectiveCharge);
        requestDetail.setGrossCharge(grossCharge);
        requestDetail.setDiscountValue(discountValue);
        requestDetail.setNetCharge(netCharge);
        requestDetail.setBillingServiceCode(billingServiceCode);
        requestDetail.setSectionCode(sectionCode);
        requestDetail.setCancelledYn(cancelledYn);
        requestDetail.setCancelledReason(cancelledReason);
        requestDetail.setCancelCode(cancelCode);
        requestDetail.setReferredTestYn(referredTestYn);
        requestDetail.setReferredLabCode(referredLabCode);
        requestDetail.setDateSent(dateSent);
        requestDetail.setDateReceived(dateRecd);
        requestDetail.setAddedById(addedById);
        requestDetail.setModifiedById(modifiedById);
        requestDetail.setAddedDate(addedDate);
        requestDetail.setModifiedDate(modifiedDate);
        requestDetail.setReleasedById(releasedById);
        requestDetail.setReleasedDate(releasedDate);
        requestDetail.setResultPrintedDate(resultPrintedDate);
        requestDetail.setAddedAtWsNo(addedAtWsNo);
        requestDetail.setModifiedAtWsNo(modifiedAtWsNo);
        requestDetail.setAddedFacilityId(addedFacilityId);
        requestDetail.setModifiedFacilityId(modifiedFacilityId);
        requestDetail.setPerformingPhysicianId(perfPhysicianId);
        requestDetail.setParentReflexTest(parentReflexTest);
        requestDetail.setBillTestYn(billTestYn);
        requestDetail.setServicePanelIndicator(servicePanelIndicator);
        requestDetail.setIncludeSuspendTestYn(includeSuspendTestYn);
        requestDetail.setProcessDate(processDate);

        log.info("Successfully created RlRequestDetail for specimenNo: {}", specimenNo);

        return requestDetail;
    }

    /**
     * Checks and updates the cancellation code and status based on a remote API response.
     *
     * Procedure: CHECK_CANCEL_CD_FOR_SUSPEND_YN
     *
     * @param vCancelCode a placeholder for the cancellation code to be updated
     * @param vLongDesc   a placeholder for the long description to be updated
     * @param vStat       a placeholder for the status to be updated ("Y"/"N")
     * @throws IOException          if an error occurs while processing the API response
     * @throws InterruptedException if the API call is interrupted
     */
    public Map<String, Object> checkCancelCodeForSuspend(String vCancelCode, String vLongDesc, String vStat) throws IOException, InterruptedException {
        String url = apiEndpoints.getOrder()+"api/order/"+"checkCancelCode";
        log.debug("Initiating API call to check cancellation code with URL: {}", url);

        Map<String, Object> cancelData = new HashMap<>();

        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        log.debug("Received API response with status code: {}", response.statusCode());

        if (response.statusCode() != 200) {
            log.error("Failed to retrieve cancellation code. Status code: {}, Response body: {}", response.statusCode(), response.body());
            throw new IOException("API call failed with status code: " + response.statusCode());
        }

        Map<String, Object> responseMap = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Successfully parsed API response: {}", responseMap);

        vStat = "N";
        cancelData.put("status", vStat);

        vCancelCode = responseMap.get("cancelCode") != null ? responseMap.get("cancelCode").toString() : null;
        vLongDesc = responseMap.get("longDesc") != null ? responseMap.get("longDesc").toString() : null;

        cancelData.put("vCancelCode", vCancelCode);
        cancelData.put("vLongDesc", vLongDesc);


        log.info("Updated values - vCancelCode: {}, vLongDesc: {}, vStat: {}", vCancelCode, vLongDesc, vStat);
        Map<String, Object> checkCancelCodeForSuspend = new HashMap<>();
        checkCancelCodeForSuspend.put("vStat", vStat);
        checkCancelCodeForSuspend.put("vCancelCode", vCancelCode);
        checkCancelCodeForSuspend.put("vLongDesc", vLongDesc);
        return checkCancelCodeForSuspend;
    }

    /**
     * Creates a new instance of {@link RequestHeader} and populates it with the provided details.
     * This method is used to initialize the RequestHeader object with various patient and request-specific data.
     *
     * @param operatingFacilityId    The ID of the operating facility.
     * @param specimenNo             The specimen number associated with the request.
     * @param patientId              The ID of the patient.
     * @param sectionCode            The section code associated with the request.
     * @param encounterId            The encounter ID.
     * @param patientClass           The class of the patient (e.g., inpatient, outpatient).
     * @param episodeType            The type of episode (e.g., initial, follow-up).
     * @param episodeNo              The episode number.
     * @param tfrVisitNo            The transfer visit number.
     * @param sourceType             The source type of the request.
     * @param sourceCode             The source code of the request.
     * @param consultantCode         The code of the consultant.
     * @param wardCode               The ward code where the patient is located.
     * @param roomNum                The room number of the patient.
     * @param bedNum                 The bed number assigned to the patient.
     * @param specColltdDateTime     The date and time when the specimen was collected.
     * @param specRecdDateTime       The date and time when the specimen was received.
     * @param specRegdDateTime       The date and time when the specimen was registered.
     * @param specimenTypeCode       The type code of the specimen.
     * @param urgentIndicator        The indicator showing if the request is urgent.
     * @param requestCommentCode1    The comment code for the first request comment.
     * @param requestCommentDesc1    The description of the first request comment.
     * @param requestCommentCode2    The comment code for the second request comment.
     * @param requestCommentDesc2    The description of the second request comment.
     * @param requestCommentCode3    The comment code for the third request comment.
     * @param requestCommentDesc3    The description of the third request comment.
     * @param telNum                 The telephone number associated with the request.
     * @param extraCopiesTo          Additional copies to be sent to.
     * @param noOfSlides             The number of slides associated with the request.
     * @param requestCheck           The check indicator for the request.
     * @param refSpecimenNo          The reference specimen number.
     * @param orderTypeCode          The order type code.
     * @param orderId                The order ID for the request.
     * @param orderedFacilityId      The facility ID where the order is placed.
     * @param maxDtlLineNo           The maximum detail line number for the request.
     * @param bedClassCode           The bed class code.
     * @param bill                   The billing status of the request.
     * @param cancelled              The cancellation status of the request.
     * @param cancelledReason        The reason for cancellation.
     * @param cancelCode             The cancel code associated with the request.
     * @param status                 The current status of the request.
     * @param addedFacilityId        The facility ID where the request was added.
     * @param modifiedFacilityId     The facility ID where the request was modified.
     * @return RequestHeader         A newly created RequestHeader object populated with the provided details.
     */
    public RequestHeader createRequestHeader(
            String operatingFacilityId,
            Long specimenNo,
            String patientId,
            String sectionCode,
            Long encounterId,
            String patientClass,
            String episodeType,
            Integer episodeNo,
            Integer tfrVisitNo,
            String sourceType,
            String sourceCode,
            String consultantCode,
            String wardCode,
            String roomNum,
            String bedNum,
            LocalDateTime specColltdDateTime,
            LocalDateTime specRecdDateTime,
            LocalDateTime specRegdDateTime,
            String specimenTypeCode,
            String urgentIndicator,
            String requestCommentCode1,
            String requestCommentDesc1,
            String requestCommentCode2,
            String requestCommentDesc2,
            String requestCommentCode3,
            String requestCommentDesc3,
            String telNum,
            String extraCopiesTo,
            Integer noOfSlides,
            String requestCheck,
            Integer refSpecimenNo,
            String orderTypeCode,
            String orderId,
            String orderedFacilityId,
            Integer maxDtlLineNo,
            String bedClassCode,
            String bill,
            String chrgPatOrExtl,
            String cancelled,
            String cancelledReason,
            String cancelCode,
            String invoiced,
            String docTypeCode,
            Integer docNum,
            Integer amountPaid,
            String verifiedById,
            LocalDateTime verifieDate,
            String addedById,
            LocalDateTime addedDate,
            String modifiedById,
            LocalDateTime modifiedDate,
            String status,
            String resultSentYn,
            String releasedById,
            LocalDateTime releasedDate,
            LocalDateTime resultPrintedDate,
            String addedAtWsNo,
            String addedFacilityId,
            String modifiedAtWsNo,
            String modifiedFacilityId,
            String numberOFSample,
            String copy,
            String numericPrefix,
            String numericResult,
            List<ClinicalCommentDTO> comments,
            String prioritySpecimen,
            String requestCheck1
    ) {

        log.debug("Creating RequestHeader for patientId: {}", patientId);

        // Initialize RequestHeader object
        RequestHeader requestHeader = new RequestHeader();

        // Set values directly from method arguments
        requestHeader.setOperatingFacilityId(operatingFacilityId);
        requestHeader.setSpecimenNo(specimenNo);
        requestHeader.setPatientId(patientId);
        requestHeader.setSectionCode(sectionCode);
        requestHeader.setEpisodeType(episodeType);
        requestHeader.setEpisodeNo(episodeNo);
        requestHeader.setTfrVisitNo(tfrVisitNo);
        requestHeader.setSourceType(sourceType);
        requestHeader.setSourceCode(sourceCode);
        requestHeader.setConsultantCode(consultantCode);
        requestHeader.setWardCode(wardCode);
        requestHeader.setRoomNum(roomNum);
        requestHeader.setBedNum(bedNum);
        requestHeader.setSpecColltdDateTime(specColltdDateTime);
        requestHeader.setSpecRecdDateTime(specRecdDateTime);
        requestHeader.setSpecRegdDateTime(specRegdDateTime);
        requestHeader.setSpecimenTypeCode(specimenTypeCode);
        requestHeader.setUrgentIndicator(urgentIndicator);
        requestHeader.setRequestCommentCode1(requestCommentCode1);
        requestHeader.setRequestCommentDesc1(requestCommentDesc1);
        requestHeader.setRequestCommentCode2(requestCommentCode2);
        requestHeader.setRequestCommentDesc2(requestCommentDesc2);
        requestHeader.setRequestCommentCode3(requestCommentCode3);
        requestHeader.setRequestCommentDesc3(requestCommentDesc3);
        requestHeader.setTelNum(telNum);
        requestHeader.setExtraCopiesTo(extraCopiesTo);
        requestHeader.setNoOfSlides(noOfSlides);
        requestHeader.setRequestCheck(requestCheck);
        requestHeader.setRefSpecimenNo(refSpecimenNo);
        requestHeader.setOrderTypeCode(orderTypeCode);
        requestHeader.setOrderId(orderId);
        requestHeader.setMaxDtlLineNo(maxDtlLineNo);
        requestHeader.setBedClassCode(bedClassCode);
        requestHeader.setBill(bill);
        requestHeader.setChrgPatOrExtl(chrgPatOrExtl);
        requestHeader.setCancelled(cancelled);
        requestHeader.setCancelledReason(cancelledReason);
        requestHeader.setCancelCode(cancelCode);
        requestHeader.setInvoiced(invoiced);
        requestHeader.setDocTypeCode(docTypeCode);
        requestHeader.setDocNum(docNum);
        requestHeader.setAmountPaid(amountPaid);
        requestHeader.setVerifiedById(verifiedById);
        requestHeader.setVerifiedDate(verifieDate);
        requestHeader.setAddedById(addedById);
        requestHeader.setAddedDate(addedDate);
        requestHeader.setModifiedById(modifiedById);
        requestHeader.setModifiedDate(modifiedDate);
        requestHeader.setStatus(status);
        requestHeader.setResultsSent(resultSentYn);
        requestHeader.setReleasedById(releasedById);
        requestHeader.setReleasedDate(releasedDate);
        requestHeader.setResultPrintedDate(resultPrintedDate);
        requestHeader.setAddedAtWsNo(addedAtWsNo);
        requestHeader.setAddedFacilityId(addedFacilityId);
        requestHeader.setModifiedAtWsNo(modifiedAtWsNo);
        requestHeader.setModifiedFacilityId(modifiedFacilityId);
        requestHeader.setPatientClass(patientClass);
        requestHeader.setEncounterId(encounterId);
        requestHeader.setOrderedFacilityId(orderedFacilityId);
        requestHeader.setPriority(prioritySpecimen);
        requestHeader.setRequestCheck(requestCheck1);

        // Log the successful creation of the RequestHeader object
        log.info("Successfully created RequestHeader for patientId: {}", patientId);

        return requestHeader;
    }



    /**
     * Handles the submission of a registration by creating necessary {@link RequestHeader} and {@link SpecimensForVerify}
     * objects, saving them to their respective repositories, and logging the process for traceability.
     * This method performs the following tasks:
     * <ul>
     *   <li>Validates the registration request input.</li>
     *   <li>Creates a {@link RequestHeader} object and saves it to the repository.</li>
     *   <li>Creates a {@link SpecimensForVerify} object and saves it to the repository.</li>
     * </ul>
     *
     * @param registrationRequest The map containing the necessary data for registration. It should contain all required fields
     *                            such as user, patientId, specimenNo, and other registration-specific parameters.
     * @throws IllegalArgumentException if the registrationRequest is null or contains invalid data.
     */
    @Override
    public void submitRegistration(SubmitRegistrationRequestDTO registrationRequest,String languageId) throws IOException, InterruptedException, ParseException {
        String orderStatusType = null;
        String addedAtWsNumber = registrationRequest.getWorkStationNo();
        String modifiedAtWsNumber = registrationRequest.getWorkStationNo();
        String userId = registrationRequest.getUser();

        Integer noOfSample = registrationRequest.getNumberOFSample() != null ? Integer.valueOf(registrationRequest.getNumberOFSample()) : null;
        whenValidateItem(noOfSample, languageId);
        whenValidateSpecimenRegisteredDateAndTime(registrationRequest.getPatientId(),
                registrationRequest.getSpecRegdDateTime(), registrationRequest.getSpecColltdDateTime(),
                registrationRequest.getOrderDate(), registrationRequest.getCurrentTime(), languageId);

        // Log the start of the registration submission process
        log.info("Starting registration submission process for user: {}", registrationRequest.getUser());

        // Validate input parameters
        if (registrationRequest == null) {
            log.error("RegistrationRequest is null.");
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "RegistrationRequest cannot be null.");
        }
        
        //errorCodeHandlingService.handleErrorCodeRL7690(registrationRequest.getPatientId(), languageId);

        String specimenNo = registrationRequest.getSpecimenNo();
        int countSpecimenFromRlRequestHeader = rlRequestHeaderRepository.countSpecimen(specimenNo);
        //This commented-out code block should be removed after ensuring that the new logic is working as expected.
        //This comment is need to ensure the data added in next row, after ensure the team will remove that
//        if(countSpecimenFromRlRequestHeader == 0){
            // Insert RequestHeader and log the action
            log.debug("Inserting RequestHeader for patientId: {}", registrationRequest.getPatientId());
            if (registrationRequest.getComments() == null) {
                registrationRequest.setComments(new ArrayList<>());
            }
            List<ClinicalCommentDTO> clinicalComments = new ArrayList<>();
            ClinicalCommentDTO comment1 = new ClinicalCommentDTO();

            comment1.getClinicalTextCode();
            comment1.getClinicalText();
            comment1.getClinicalDescription();
            clinicalComments.add(comment1);

            String getLocAccessTypeUrl = UriComponentsBuilder
                    .fromUriString(apiEndpoints.getAcknowledge()+"api/acknowledge/get-access-type")
                    .queryParam("sectionCode", registrationRequest.getSectionCode())
                    .queryParam("facilityId", registrationRequest.getOperatingFacilityId())
                    .queryParam("user", registrationRequest.getUser())
                    .toUriString();

            HttpResponse<String> getLocAccessTypeResponse = apiService.makeApiCallForGet(getLocAccessTypeUrl);
            Map<String, Object> getLocAccessTypeResponseMap = objectMapper.readValue(getLocAccessTypeResponse.body(), Map.class);
            registrationRequest.setNdLocAccessType((String) getLocAccessTypeResponseMap.get("ndLocAccessType"));

            PreInsertHeaderBlkRequestDto preInsertHeaderBlkRequestDto = PreInsertHeaderBlkRequestDto.builder()
                    .appVersion(registrationRequest.getApplicationVersion())
                    .specimenNo(registrationRequest.getSpecimenNo())
                    .facilityId(registrationRequest.getOperatingFacilityId())
                    .orderId(registrationRequest.getOrderId())
                    .episodeType(registrationRequest.getEpisodeType())
                    .referralCode(null) // No direct mapping found, set as null or map accordingly
                    .specTypeCode(registrationRequest.getSpecimenTypeCode())
                    .languageId(languageId)
                    .userId(registrationRequest.getUser())
                    .orderTypeCode(registrationRequest.getOrderTypeCode())
                    .urgencyIndicator(registrationRequest.getUrgentIndicator())
                    .consultantCode(registrationRequest.getConsultantCode())
                    .assignTo(registrationRequest.getAssignTo())
                    .wsNo(registrationRequest.getWorkStationNo()) // No field found in SubmitRegistrationRequestDTO
                    .patientId(registrationRequest.getPatientId())
                    .performSiteCode(registrationRequest.getPerformSiteCode()) // No field found in source DTO
                    .sectionCode(registrationRequest.getSectionCode())
                    .ndLocAccessType(registrationRequest.getNdLocAccessType()) // No mapping found
                    .wsNo(modifiedAtWsNumber)
                    .orderComment(
                    	    registrationRequest.getComments().stream()
                    	        .map(ClinicalCommentDTO::getClinicalText)
                    	        .filter(Objects::nonNull)
                    	        .collect(Collectors.joining("; ")) // joins like: "Comment1; Comment2"
                    	)
                    .pNextTransSeqNo(0) // Default or computed value
                    .ndSpecNoNullYn(registrationRequest.getNdSpecNoNullYn()) // No mapping found
                    .build();
            PreInsertHeaderBlkResponseDto preInsertHeaderBlkResponseDto = preInsertHeaderBlkServiceImpl.preInsertHeaderBlk(preInsertHeaderBlkRequestDto, registrationRequest);
            Long specimenNumber = Long.valueOf(preInsertHeaderBlkResponseDto.getSpecimenNo());
            LocalDateTime collectedDateTime = LocalDateTime.parse(registrationRequest.getSpecColltdDateTime());
            LocalDateTime specRecdDateTime = null;
            String specRecdDateTimeStr = registrationRequest.getSpecRecdDateTime();
            if (specRecdDateTimeStr != null && !specRecdDateTimeStr.trim().isEmpty()) {
                specRecdDateTime = LocalDateTime.parse(specRecdDateTimeStr);
            } 
            else {
            	specRecdDateTime = LocalDateTime.now();
            }
            LocalDateTime specRegDateTime = null;
            String specRegDateTimeStr = registrationRequest.getSpecRegdDateTime();

            if (specRegDateTimeStr != null && !specRegDateTimeStr.trim().isEmpty()) {
            	specRegDateTime = LocalDateTime.parse(registrationRequest.getSpecRegdDateTime());
            }else {
            	specRegDateTime = LocalDateTime.now();
            }
            RequestHeader existingHeaderOpt = rlRequestHeaderRepository.findBySpecimenNo(specimenNumber);
            LocalDateTime now = LocalDateTime.now();
            if (existingHeaderOpt != null) {
                Long encounterId = orOrderCatalogRepository.findEncounterIdByOrderId(registrationRequest.getOrderId());           
            	String numberOfSampleStr = registrationRequest.getNumberOFSample();
            	Integer numberOfSample = numberOfSampleStr != null ? Integer.valueOf(numberOfSampleStr) : null;
                registrationRequest.setEncounterId(encounterId);
            	existingHeaderOpt = RequestHeader.builder().specimenNo(specimenNumber)
                        .orderTypeCode(registrationRequest.getOrderTypeCode())
                        .customerCode(preInsertHeaderBlkResponseDto.getCustomerCode())
                        .encounterId(registrationRequest.getEncounterId())
                        .patientClass(registrationRequest.getPatientClass())
                        .nextTransSeqNo(preInsertHeaderBlkResponseDto.getPNextTransSeqNo())
                        .customerTypeInd(preInsertHeaderBlkResponseDto.getCustomerTypeInd())
                        .bill(preInsertHeaderBlkResponseDto.getBillYn())
                        .cancelled(preInsertHeaderBlkResponseDto.getCancelledYn())
                        .status("")
                        //status column is updated as empty as checked in team viewer its saving as empty while we are facing error in this preInsertHeaderBlkResponseDto.getStatusCode().
                        .extraCopiesTo(registrationRequest.getCopy())
                        .specRegdDateTime(specRegDateTime)
                        .addedDate(existingHeaderOpt.getAddedDate())
                        .modifiedDate(now)
                        .operatingFacilityId(registrationRequest.getOperatingFacilityId())
                        .patientId(registrationRequest.getPatientId())
                        .addedFacilityId(registrationRequest.getOperatingFacilityId())
                        .modifiedFacilityId(registrationRequest.getOperatingFacilityId())
                        .addedAtWsNo(existingHeaderOpt.getAddedAtWsNo())
                        .modifiedAtWsNo(modifiedAtWsNumber).sectionCode(registrationRequest.getSectionCode())
                        .episodeType(registrationRequest.getEpisodeType()).episodeNo(registrationRequest.getEpisodeNo())
                        .tfrVisitNo(registrationRequest.getTfrVisitNo()).sourceType(registrationRequest.getSourceType())
                        .sourceCode(registrationRequest.getSourceCode())
                        .consultantCode(registrationRequest.getConsultantCode())
                        .specColltdDateTime(collectedDateTime)
                        .specRecdDateTime(specRecdDateTime).specimenTypeCode(registrationRequest.getSpecimenTypeCode())
                        .urgentIndicator(registrationRequest.getUrgentIndicator())
                        .requestCommentCode1(registrationRequest.getRequestCommentCode1())
                        .requestCommentDesc1(registrationRequest.getRequestCommentDesc1())
                        .requestCommentCode2(registrationRequest.getRequestCommentCode2())
                        .requestCommentDesc2(registrationRequest.getRequestCommentDesc2())
                        .requestCommentCode3(registrationRequest.getRequestCommentCode3())
                        .requestCommentDesc3(registrationRequest.getRequestCommentDesc3())
                        .bedClassCode(registrationRequest.getBedClassCode())
                        .cancelledReason(registrationRequest.getCancelledReason())
                        .cancelCode(registrationRequest.getCancelCode())
                        .encounterId(registrationRequest.getEncounterId())
                        .categoryCode(registrationRequest.getCategoryCode())
                        .categoryYear(registrationRequest.getCategoryYear())
                        .categoryNumber(registrationRequest.getCategoryNumber())
                        .performSiteCode(registrationRequest.getPerformSiteCode()).telNum(null)
                        .noOfSlides(numberOfSample)
                        .requestCheck(preInsertHeaderBlkResponseDto.getRequestCheck())
                        .refSpecimenNo(registrationRequest.getRefSpecimenNo()).orderId(registrationRequest.getOrderId())
                        .orderedFacilityId(registrationRequest.getOrderedFacilityId())
                        .maxDtlLineNo(registrationRequest.getNumTests()).chrgPatOrExtl(null)
                        .invoiced(YesOrNoValue.NO.getValue()).docTypeCode(null).docNum(null).amountPaid(null)
                        .verifiedById(null).verifiedDate(null).resultsSent(null).releasedById(null).releasedDate(null)
                        .resultPrintedDate(null).assignTo(registrationRequest.getAssignTo()).assignDateTime(null)
                        .orderingDoctorName(null).donorSpecimen(preInsertHeaderBlkResponseDto.getDonorSpecNo())
                        .canDateTime(null).cancelledById(null).disposed(null).disposedBy(null).disposedDate(null)
                        .extOrder(null).extOrderId(null).extOrderTypeCode(null).assignById(existingHeaderOpt.getAssignById())
                        .modifiedById(registrationRequest.getUser()).anatomyUserMarkerCode(null).categoryLink(null)
                        .priority(registrationRequest.isPrioritySpecimen() ? Variables.VAR_Y : Variables.VAR_N).reportingFacilityId(null)
                        .reportingPathologistId(null).assignPathoRemarks(null)
                        .priority(registrationRequest.isPrioritySpecimen() ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue())
                        .assignDate(null).assignById(null).dataLifeCycleFlag(null).build();
                rlRequestHeaderRepository.save(existingHeaderOpt);
            } else {
            	RequestHeader requestHeader;
            	String numberOfSampleStr = registrationRequest.getNumberOFSample();
            	Integer numberOfSample = numberOfSampleStr != null ? Integer.valueOf(numberOfSampleStr) : null;
                Long encounterId = orOrderCatalogRepository.findEncounterIdByOrderId(registrationRequest.getOrderId());           
                registrationRequest.setEncounterId(encounterId);
                requestHeader = RequestHeader.builder().specimenNo(specimenNumber)
                        .orderTypeCode(registrationRequest.getOrderTypeCode())
                        .customerCode(preInsertHeaderBlkResponseDto.getCustomerCode())
                        .encounterId(registrationRequest.getEncounterId()).patientClass(registrationRequest.getPatientClass())
                        .nextTransSeqNo(preInsertHeaderBlkResponseDto.getPNextTransSeqNo())
                        .customerTypeInd(preInsertHeaderBlkResponseDto.getCustomerTypeInd())
                        .bill(preInsertHeaderBlkResponseDto.getBillYn())
                        .cancelled(preInsertHeaderBlkResponseDto.getCancelledYn())
                        .status("")
                      //status column is updated as empty as checked in team viewer its saving as empty while we are facing error in this preInsertHeaderBlkResponseDto.getStatusCode().
                        .extraCopiesTo(registrationRequest.getCopy())
                        .specRegdDateTime(specRegDateTime)
                        .addedDate(now).modifiedDate(now)
                        .operatingFacilityId(registrationRequest.getOperatingFacilityId())
                        .patientId(registrationRequest.getPatientId())
                        .addedFacilityId(registrationRequest.getOperatingFacilityId())
                        .modifiedFacilityId(registrationRequest.getOperatingFacilityId()).addedAtWsNo(addedAtWsNumber)
                        .modifiedAtWsNo(modifiedAtWsNumber).sectionCode(registrationRequest.getSectionCode())
                        .episodeType(registrationRequest.getEpisodeType()).episodeNo(registrationRequest.getEpisodeNo())
                        .tfrVisitNo(registrationRequest.getTfrVisitNo()).sourceType(registrationRequest.getSourceType())
                        .sourceCode(registrationRequest.getSourceCode())
                        .consultantCode(registrationRequest.getConsultantCode())
                        .specColltdDateTime(collectedDateTime)
                        .specRecdDateTime(specRecdDateTime).specimenTypeCode(registrationRequest.getSpecimenTypeCode())
                        .urgentIndicator(registrationRequest.getUrgentIndicator())
                        .requestCommentCode1(registrationRequest.getRequestCommentCode1())
                        .requestCommentDesc1(registrationRequest.getRequestCommentDesc1())
                        .requestCommentCode2(registrationRequest.getRequestCommentCode2())
                        .requestCommentDesc2(registrationRequest.getRequestCommentDesc2())
                        .requestCommentCode3(registrationRequest.getRequestCommentCode3())
                        .requestCommentDesc3(registrationRequest.getRequestCommentDesc3())
                        .bedClassCode(registrationRequest.getBedClassCode())
                        .cancelledReason(registrationRequest.getCancelledReason())
                        .cancelCode(registrationRequest.getCancelCode())
                        .encounterId(registrationRequest.getEncounterId())
                        .categoryCode(registrationRequest.getCategoryCode())
                        .categoryYear(registrationRequest.getCategoryYear())
                        .categoryNumber(registrationRequest.getCategoryNumber())
                        .performSiteCode(registrationRequest.getPerformSiteCode()).telNum(null)
                        .noOfSlides(numberOfSample)
                        .requestCheck(preInsertHeaderBlkResponseDto.getRequestCheck())
                        .refSpecimenNo(registrationRequest.getRefSpecimenNo()).orderId(registrationRequest.getOrderId())
                        .orderedFacilityId(registrationRequest.getOrderedFacilityId())
                        .maxDtlLineNo(registrationRequest.getNumTests())
                        .invoiced(YesOrNoValue.NO.getValue()).docTypeCode(null).docNum(null).amountPaid(null)
                        .verifiedById(null).verifiedDate(null).resultsSent(null).releasedById(null).releasedDate(null)
                        .resultPrintedDate(null).assignTo(registrationRequest.getAssignTo()).assignDateTime(null)
                        .orderingDoctorName(null).donorSpecimen(preInsertHeaderBlkResponseDto.getDonorSpecNo())
                        .canDateTime(null).cancelledById(null).disposed(null).disposedBy(null).disposedDate(null)
                        .extOrder(null).extOrderId(null).extOrderTypeCode(null).addedById(registrationRequest.getUser())
                        .modifiedById(registrationRequest.getUser()).anatomyUserMarkerCode(null).categoryLink(null)
                        .priority(registrationRequest.isPrioritySpecimen() ? Variables.VAR_Y : Variables.VAR_N)
                        .reportingFacilityId(null).reportingPathologistId(null).assignPathoRemarks(null)
                        .assignDate(null).assignById(null).dataLifeCycleFlag(null).build();
                rlRequestHeaderRepository.save(requestHeader);
            }

            postInsertHeaderBlkService.handlePostInsert(registrationRequest);
            log.debug("RequestHeader inserted successfully");

            String requestCheckFlag = registrationRequest.getRequestCheckFlag();

            String verifyRequestYn = getSectionVerifyRequest(
                    registrationRequest.getOperatingFacilityId(),
                    registrationRequest.getSectionCode(),registrationRequest.getLanguageId(),registrationRequest.getRequestCheckFlag()
            );
            if ("Y".equalsIgnoreCase(verifyRequestYn)) {
            // Insert SpecimensForVerify and log the action
            log.debug("Inserting SpecimensForVerify");
            SpecimensForVerify specimensForVerify = null;
            try {
                specimensForVerify = insertSpecimensForVerify(
                (String) registrationRequest.getOperatingFacilityId(),
                        Long.parseLong(registrationRequest.getSpecimenNo()),
                (String) registrationRequest.getPatientId(),
                (String) registrationRequest.getUser(),
                (String) registrationRequest.getSectionCode(),
                        (String) registrationRequest.getCurrentTime(),languageId);
            } catch (NumberFormatException e) {
                log.error("Error parsing specimen number: {}", e.getMessage());
            }
            log.debug("SpecimensForVerify inserted successfully");
            // Save the SpecimensForVerify to the repository
           saveForAcknowledgeAndVerify(specimensForVerify);
            log.info("Saving SpecimensForVerify: {}",specimensForVerify);
            }
//        }
        List<TestCodesDTO> testCodeList = registrationRequest.getTestCode();
        int lineNo = 0;
        for (TestCodesDTO testCode : testCodeList) {
        	lineNo++;
            int countSpecimenFromRlRequestDetail = rlRequestDetailRepository.countBySpecimenNoAndTestCode(specimenNo, testCode.getTestCode());
//            if (countSpecimenFromRlRequestDetail == 0){
                // Insert RequestDetail and log the action
                log.debug("Inserting RlRequestDetail");
//                RlRequestDetail rlRequestDetail = createRlRequestDetail(registrationRequest.getPatientId(), registrationRequest.getBill(), registrationRequest.getSectionCode(), registrationRequest.getNumTests(), registrationRequest.getNumEssential(), null,
//                    null, null, null, null,
//                    null, null,null, null,
//                    userId, userId, addedAtWsNumber, modifiedAtWsNumber, registrationRequest.getAddedFacilityId(), registrationRequest.getModifiedFacilityId(), null, null, null,
//                    registrationRequest.getOrderLineNo(), registrationRequest.getOperatingFacilityId(), (long) Long.valueOf(registrationRequest.getSpecimenNo()).intValue(), testCode.getTestCode(), "N", "O", "N", null, null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,
//                    null,null,null, registrationRequest.getNumberOFSample(), registrationRequest.getCopy());   
                PreInsertDetailBlockDTO preInsertDetailBlockDTO = preInsertDetailBlock.processPreInsert(registrationRequest, testCode, languageId,lineNo);
                RlRequestDetailId id = new RlRequestDetailId();
                id.setSpecimenNo(Long.valueOf(registrationRequest.getSpecimenNo()));
                id.setPatientId(registrationRequest.getPatientId());
                id.setTestCode(testCode.getTestCode());
                id.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
                Optional<RlRequestDetail> optionalDetail = rlRequestDetailRepository.findById(id);
            if (optionalDetail.isPresent()) {
                    RlRequestDetail rlRequestDetail = optionalDetail.get();
                    String numericPrefix = testCode.getNumericPrefix();
                    String numericResult = testCode.getNumericResult();
                    String isoDate = testCode.getProcessDate();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT);
                    LocalDateTime processDate = LocalDateTime.parse(isoDate, formatter);
                    
                    rlRequestDetail = RlRequestDetail.builder()
                            .processDate(processDate.withHour(0).withMinute(0).withSecond(0).withNano(0))
                    		.cancelledYn(preInsertDetailBlockDTO.getCancelledYn())
                            .cancelCode(preInsertDetailBlockDTO.getCancelCode())
                            .cancelledReason(preInsertDetailBlockDTO.getCancelledReason())
                            .id(RlRequestDetailId.builder()
                                    .specimenNo(Long.valueOf(preInsertDetailBlockDTO.getSpecimenNo()))
                                    .testCode(testCode.getTestCode())
                                    .operatingFacilityId(registrationRequest.getOperatingFacilityId())
                                    .patientId(preInsertDetailBlockDTO.getPatientId()).build())
                            .numTests(preInsertDetailBlockDTO.getNumOrderedTests())
                            .groupTestYn(preInsertDetailBlockDTO.getGroupTestYn())
                            .includeSuspendTestYn(preInsertDetailBlockDTO.getIncludeSuspendTestYn())
                            .referredTestYn(preInsertDetailBlockDTO.getReferredTestYn())
                            .numEssential(preInsertDetailBlockDTO.getNumValidTests())
                            .sectionCode(preInsertDetailBlockDTO.getSectionCode())
                            .printYn(preInsertDetailBlockDTO.getPrintYn())
                            .orderTestYn(preInsertDetailBlockDTO.getOrderTestYn())
                            .lineNo(preInsertDetailBlockDTO.getLineNo())
                            .orderLineNo(preInsertDetailBlockDTO.getOrderLineNo())
                            .testAttributeForOrder(preInsertDetailBlockDTO.getTestAttributeForOrder())
                            .billTestYn(preInsertDetailBlockDTO.getBillTestYn())
                            .numericPrefix(numericPrefix)
                            .numericResult(numericResult)
                            .billingServiceCode(preInsertDetailBlockDTO.getBlngServCode())
                            .servicePanelIndicator(preInsertDetailBlockDTO.getServPanelInd())
                            .billedYn(preInsertDetailBlockDTO.getBilledYn())
                            .performingPhysicianId(registrationRequest.getConsultantCode())
                            .addedAtWsNo(rlRequestDetail.getAddedAtWsNo())
                            .addedDate(rlRequestDetail.getAddedDate()).modifiedDate(now)
                            .modifiedAtWsNo(rlRequestDetail.getAddedAtWsNo()).addedAtWsNo(rlRequestDetail.getAddedAtWsNo()).modifiedDate(now)
                            .addedById(rlRequestDetail.getAddedById()).modifiedById(registrationRequest.getUser())
                            .addedFacilityId(registrationRequest.getOperatingFacilityId())
                            .modifiedFacilityId(registrationRequest.getOperatingFacilityId()).build();
                    rlRequestDetailRepository.save(rlRequestDetail);
                } else {
                    String isoDate = testCode.getProcessDate();
                    String numericPrefix = testCode.getNumericPrefix();
                    String numericResult = testCode.getNumericResult();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT);
                    LocalDateTime processDate = LocalDateTime.parse(isoDate, formatter);
                    RlRequestDetail rlRequestDetail;
                    rlRequestDetail = RlRequestDetail.builder()
                            .processDate(processDate.withHour(0).withMinute(0).withSecond(0).withNano(0))
                            .cancelledYn(preInsertDetailBlockDTO.getCancelledYn())
                            .cancelCode(preInsertDetailBlockDTO.getCancelCode())
                            .cancelledReason(preInsertDetailBlockDTO.getCancelledReason())
                            .id(RlRequestDetailId.builder()
                                    .specimenNo(Long.valueOf(preInsertDetailBlockDTO.getSpecimenNo()))
                                    .testCode(testCode.getTestCode())
                                    .operatingFacilityId(registrationRequest.getOperatingFacilityId())
                                    .patientId(preInsertDetailBlockDTO.getPatientId()).build())
                            .numTests(preInsertDetailBlockDTO.getNumOrderedTests())
                            .groupTestYn(preInsertDetailBlockDTO.getGroupTestYn())
                            .includeSuspendTestYn(preInsertDetailBlockDTO.getIncludeSuspendTestYn())
                            .referredTestYn(preInsertDetailBlockDTO.getReferredTestYn())
                            .numEssential(preInsertDetailBlockDTO.getNumValidTests())
                            .sectionCode(preInsertDetailBlockDTO.getSectionCode())
                            .printYn(preInsertDetailBlockDTO.getPrintYn())
                            .orderTestYn(preInsertDetailBlockDTO.getOrderTestYn())
                            .lineNo(preInsertDetailBlockDTO.getLineNo())
                            .orderLineNo(preInsertDetailBlockDTO.getOrderLineNo())
                            .testAttributeForOrder(preInsertDetailBlockDTO.getTestAttributeForOrder())
                            .billTestYn(preInsertDetailBlockDTO.getBillTestYn())
                            .billedYn(preInsertDetailBlockDTO.getBilledYn())
                            .performingPhysicianId(registrationRequest.getConsultantCode()).addedAtWsNo(addedAtWsNumber)
                            .modifiedAtWsNo(modifiedAtWsNumber)
                            .addedDate(now)
                            .modifiedDate(now)
                            .numericPrefix(numericPrefix)
                            .numericResult(numericResult)
                            .billingServiceCode(preInsertDetailBlockDTO.getBlngServCode())
                            .servicePanelIndicator(preInsertDetailBlockDTO.getServPanelInd())
                            .addedById(registrationRequest.getUser())
                            .modifiedById(registrationRequest.getUser())
                            .addedFacilityId(registrationRequest.getOperatingFacilityId())
                            .modifiedFacilityId(registrationRequest.getOperatingFacilityId()).build();
                    rlRequestDetailRepository.save(rlRequestDetail);
                }

                //Commented for unwanted data insertion in table. "OR_ORDER_LINE"
                /*orOrderLineRepository.UpdateOrderId(
                        registrationRequest.getSpecimenNo(),
                        registrationRequest.getOrderId(),
                        registrationRequest.getOrderTypeCode()
                );*/
                postInsertDetailBlkService.postinsertDetailBlock(registrationRequest.getPatientId(), registrationRequest.getSpecimenNo(),
                        testCode.getTestCode(), registrationRequest.getOperatingFacilityId(), registrationRequest.getUser(), registrationRequest.getSectionCode(), registrationRequest.getWorkStationNo());
                // Log successful submission of registration
                log.info("Registration submission process completed successfully for specimenNo: {}", registrationRequest.getSpecimenNo());
//            }
                //This commented-out code block should be removed after ensuring that the new logic is working as expected
        }

        if (registrationRequest.getOrderId() != null) {
            if (registrationRequest.getApplicationVersion().equals(APPLICATION_VERSION)) {
                orderStatusType = Defaultvalues.APPL_ORDER_STATUS_TYPE;
            } else {
                orderStatusType = Defaultvalues.ORDER_STATUS_TYPE;
            }
            Map<String, String> orderStatusMap = checkOrderStatusCode(orderStatusType);
            if (orderStatusMap.get("validYn").equals("Y")) {
                updateOrderStatusReq(registrationRequest.getOrderId(), registrationRequest.getOrderTypeCode(), orderStatusMap.get("statusCode"), registrationRequest.getWorkStationNo(), parseLocalDateTime(registrationRequest.getSpecColltdDateTime()).orElse(null), registrationRequest.getUser());
            } else {
                throw new ResourceNotFoundException(ErrorCodes.ERROR_RL3244, ErrorCodes.ERROR_RL3244+"- " +smMessageRepository.getErrorMessageByMessageId(ErrorCodes.ERROR_RL3244));
            }
        }

    }

    private static LocalDateTime convertToLocalDateTime(Date date) {
        return date != null ? new java.sql.Timestamp(date.getTime()).toLocalDateTime() : null;
    }

    @Transactional
    public void saveForAcknowledgeAndVerify(SpecimensForVerify specimensForVerify) {
        log.info("Saving specimensForVerify: {}", specimensForVerify);

        boolean exists = specimensForVerifyRepository
                .existsByOperatingFacilityIdAndSectionCodeAndSpecimenNo(
                        specimensForVerify.getOperatingFacilityId(),
                        specimensForVerify.getSectionCode(),
                        specimensForVerify.getSpecimenNo()
                );

        if (exists) {
            specimensForVerifyRepository.updateFields(specimensForVerify.getAddedById(), specimensForVerify.getSpecimenNo());
            log.info("Specimen already exists for facilityId={}, sectionCode={}, specimenNo={}",
                    specimensForVerify.getOperatingFacilityId(),
                    specimensForVerify.getSectionCode(),
                    specimensForVerify.getSpecimenNo());
            return;
        }

        specimensForVerifyRepository.save(specimensForVerify);
    }

  @Transactional
  public void saveVerifyData(SubmitRegistrationRequestDTO registrationRequest, String languageId)
      throws IOException, InterruptedException {

    String verifyRequestYn =
        getSectionVerifyRequest(
            registrationRequest.getOperatingFacilityId(), registrationRequest.getSectionCode(),registrationRequest.getLanguageId(),registrationRequest.getRequestCheckFlag());

    if (Variables.VAR_Y.equalsIgnoreCase(verifyRequestYn)) {
      // Check if the specimen already exists
      boolean exists =
          specimensForVerifyRepository.existsBySpecimenNo(
              Long.parseLong(registrationRequest.getSpecimenNo()));

      if (!exists) { // If specimen does not exist, insert it
        log.debug("Inserting SpecimensForVerify");
        SpecimensForVerify specimensForVerify =
            insertSpecimensForVerify(
                registrationRequest.getOperatingFacilityId(),
                Long.parseLong(registrationRequest.getSpecimenNo()),
                registrationRequest.getPatientId(),
                registrationRequest.getUser(),
                registrationRequest.getSectionCode(),
                registrationRequest.getCurrentTime(),
                languageId
                );
        log.debug("SpecimensForVerify inserted successfully");

        // Save the new specimen record
        specimensForVerifyRepository.save(specimensForVerify);
      } else {
        log.debug("Specimen already exists. Skipping insertion.");
      }
    }
  }

    /**
     * Retrieves the verification request flag from the database.
     *
     * @param facilityId The facility ID to query against.
     * @param sectionCode The section code to query against.
     * @return The verification request flag ("Y" or "N").
     */
    /**
     * Retrieves the verify request flag for a given facility and section code.
     *
     * @param facilityId The facility ID.
     * @param sectionCode The section code.
     * @return The verify request flag ('Y' or 'N').
     */
    public String getSectionVerifyRequest(String facilityId, String sectionCode,String languageId, String requestCheckFlag) {
        log.info("Fetching Verify Request Flag - Facility ID- {}, Section Code: {}", facilityId, sectionCode);

        if ("Y".equalsIgnoreCase(requestCheckFlag)) {
            log.info("Request check flag is Y, returning 'N' directly");
            return "N";
        }

        Optional<String> verifyRequestYn = rlSectionCtlRepository.findVerifyRequestYn(facilityId, sectionCode);

        if (verifyRequestYn.isPresent()) {
            String vValidYn = verifyRequestYn.get();
            if ("Y".equalsIgnoreCase(vValidYn)) {
                return "Y";
            } else {
                return "N";
            }
        } else {
            String errorMessage = ErrorCodes.ERROR_SY0127 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);

        }
    }

    /**
     * Converts a string into a {@link LocalDateTime} object if the string is not null.
     * If the string is null, it returns an empty {@link Optional}.
     *
     * @param dateTimeStr The string representing the date-time to parse.
     * @return An {@link Optional} containing the parsed {@link LocalDateTime} or an empty {@link Optional} if the string is null.
     */
    public Optional<LocalDateTime> parseLocalDateTime(String dateTimeStr) {

        return Optional.ofNullable(dateTimeStr)
                .filter(s -> s != null)
                .map(LocalDateTime::parse);
    }

    /**
     * procedure: WHEN-VALIDATE-ITEM for Specimen Registered Date and Time
     * 
     * @param specRegdDateTime
     * @param languageId
     */
    void whenValidateSpecimenRegisteredDateAndTime(String patientId, String specRegdDateTime,
                                                   String collectionDate, String orderRecordDate, String currentDateTime, String languageId) {

        if (StringUtils.isBlank(collectionDate)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_009150 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
        }

        // Convert collection date to locale format and validate
        String collectionDateStr = DateUtil.convertToLocaleDate(collectionDate, languageId);
        if (collectionDateStr == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    "collectionDate ,"+getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
        }
        
        // Parse collection date and convert to UTC
        Date parsedCollectionDate = DateUtil.parseDate(collectionDateStr,DATEFORMAT);
        if (parsedCollectionDate == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), 
                    "Invalid collection date format");
        }
         
        String orderDateStr = DateUtil.convertToLocaleDate(orderRecordDate, languageId);
        if (orderDateStr == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                   "orderDate, "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
        }
        currentDateTime = DateUtil.convertToLocaleDate(currentDateTime, languageId);
        if (currentDateTime == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    "currentDate,"+ getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
        }
        Date parsedOrderDate = DateUtil.parseDate(orderDateStr,DATEFORMAT);
        if (parsedOrderDate == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid order date format");
        }
        
        Date currentUtcDateTime=DateUtil.parseDate(currentDateTime, DATEFORMAT);
        if (parsedCollectionDate.after(currentUtcDateTime)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    ErrorCodes.ERROR_RL1040 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1040, languageId));
        }

        // Check collection date is not before order date
        log.trace("Patient ID: {}, Order Date: {}, Collection Date: {}", patientId, parsedOrderDate, parsedCollectionDate);
        if (parsedCollectionDate.before(parsedOrderDate)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    ErrorCodes.ERROR_RL7651 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7651, languageId));
        }

        Optional<PatientMast> getPatient = patientMasterRepository.findById(patientId);
        if (getPatient.isPresent()) {
            Date dateOfBirth = getPatient.get().getDateOfBirth();
            
            if (parsedCollectionDate.before(dateOfBirth)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                        ErrorCodes.ERROR_RL7091 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7091, languageId));
            }
        }
    }
    /**
     * Procedure: CHECK_DATE_TIME
     * 
     * @param dateStr
     */
    void checkDateTime(String dateStr) {
		if (null != dateStr) {
			try {
				DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
				LocalDateTime inputDate = LocalDateTime.parse(dateStr, inputFormatter);

				String yearPrefix = dateStr.substring(0, 2);
				String firstYearDigit = dateStr.substring(0, 1);

				String currentYearPrefix = String.valueOf(LocalDateTime.now().getYear()).substring(0, 2);

				if ("00".equals(yearPrefix)) {
					yearPrefix = currentYearPrefix;
				} else {
					if (firstYearDigit.equals("0")) {
						throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                                ErrorCodes.SY0219 + "- " + getErrorMessageByErrorCode(ErrorCodes.SY0219, currentYearPrefix));
					}
				}
				String year = String.format("%02d", inputDate.getYear() % 100); // Last 2 digits of year
				String month = String.format("%02d", inputDate.getMonthValue());
				String day = String.format("%02d", inputDate.getDayOfMonth());
				String hour = String.format("%02d", inputDate.getHour());
				String minute = String.format("%02d", inputDate.getMinute());
				String formattedDate = String.format("%s/%s/%s%s %s:%s", day, month, yearPrefix, year, hour, minute);
				DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
				LocalDateTime.parse(formattedDate, outputFormatter);

			} catch (DateTimeParseException e) {
				throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Invalid date format");
			}
		}
    }

  /**
   * Inserts a new `SpecimensForVerify` object with the given details.
   *
   * <p>This method validates the provided input values and creates a `SpecimensForVerify` object by
   * setting the appropriate fields. If any required values (user or currentTime) are null or empty,
   * an exception is thrown. The created object is then returned to the caller.
   *
   * @param operatingFacilityId The ID of the operating facility where the specimen is handled.
   * @param specimenNo The specimen number to be associated with the verification request.
   * @param patientId The ID of the patient associated with the specimen.
   * @param user The user who is performing the insertion. This value cannot be null or empty.
   * @param sectionCode The section code where the specimen is categorized.
   * @param currentTime The current timestamp when the specimen is being added. This value cannot be
   *     null.
   * @return A new `SpecimensForVerify` object populated with the provided details.
   * @throws IllegalArgumentException If the user is null or empty, or if currentTime is null.
   */
  SpecimensForVerify insertSpecimensForVerify(
          String operatingFacilityId,
          Long specimenNo,
          String patientId,
          String user,
          String sectionCode,
          String currentTime, String languageId) {

    // Validate user input
    if (user == null || user.isEmpty()) {
      throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "User cannot be null or empty.");
    }

    // Validate currentTime input
    if (currentTime == null) {
      throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Current time cannot be null.");
    }

    // Create SpecimensForVerify and set values
    SpecimensForVerify specimensForVerify = new SpecimensForVerify();
    specimensForVerify.setOperatingFacilityId(operatingFacilityId);
    specimensForVerify.setSpecimenNo(specimenNo);
    specimensForVerify.setPatientId(patientId);
    specimensForVerify.setSectionCode(sectionCode);
    specimensForVerify.setAddedById(user);
    try {
      currentTime=DateUtil.convertToLocaleDate(currentTime, languageId);
      Date date = DateUtil.parseDate(currentTime, DATEFORMAT);
      specimensForVerify.setAddedDate(date);
      log.info("date set to addedDate: {}",date);
    } catch (Exception e) {
      // Fallback to current date if parsing fails
      specimensForVerify.setAddedDate(null);
      log.warn("Failed to parse date string: {}, using current date instead", currentTime);
    }

    // Log successful creation of SpecimensForVerify
    log.info("SpecimensForVerify created successfully");

    return specimensForVerify;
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
     * @throws IOException if an I/O error occurs while fetching data.
     * @throws InterruptedException if the request is interrupted.
     * @throws ParseException 
     * @throws RuntimeException if an unexpected error occurs during processing.
     */

    @Override
    public List<Map<String, Object>> getAllSpecimensForAcknowledgeAndVerify(
            String facilityId, String userId, String sectionCode,
            String performSiteCode, String languageId, Pageable pageable
    ) throws IOException, InterruptedException, ParseException {
        List<Object[]> allSpecimensForAcknowledgeAndVerify = new ArrayList<>();
        String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);

        // Handling "null" string for performSiteCode
        if (performSiteCode.equalsIgnoreCase("null")) {
            performSiteCode = null;
        }

        if (locationAccessType.equalsIgnoreCase("AA")) {
            log.info("Fetching specimens for AA location access type.");
            allSpecimensForAcknowledgeAndVerify = rlRequestHeaderRepository.fetchRequestHeaders(
                    sectionCode, facilityId, locationAccessType, performSiteCode, pageable
            );
        } else if (locationAccessType.equalsIgnoreCase("SA") || locationAccessType.equalsIgnoreCase("SS")) {
            log.info("Fetching specimens for SA or SS location access type.");
            allSpecimensForAcknowledgeAndVerify = rlRequestHeaderRepository.fetchSpecimenListForSAAndSS(facilityId, sectionCode, locationAccessType, performSiteCode);
        } else if (locationAccessType.equalsIgnoreCase("AS")) {
            log.info("Fetching specimens for AS location access type.");
            allSpecimensForAcknowledgeAndVerify = rlRequestHeaderRepository.fetchSpecimenListForAS(facilityId, sectionCode, locationAccessType, performSiteCode, userId);
        }

        List<Map<String, Object>> specimenListMap = new ArrayList<>();
        for (Object[] specimenList : allSpecimensForAcknowledgeAndVerify) {
            // Create a new map for each specimen and populate it
            Map<String, Object> specimenMap = new HashMap<>();
            specimenMap.put("specimenNumber", specimenList[0]);
            specimenMap.put("patientId", specimenList[1]);
            specimenMap.put("specimenRegisteredDateTime", specimenList[2]);
            specimenMap.put("episodeType", specimenList[3]);

            // Fetch patient name from external API
            HttpResponse<String> response = apiService.makeApiCallForGet(
                    apiEndpoints.getPatient() + "api/patient/patientName/" +
                            specimenList[1] + "/" + languageId + "/" + specimenList[3]
            );
            String patientName = response.body();
            specimenMap.put("patientName", patientName);

            // Add the specimen map to the result list
            specimenListMap.add(specimenMap);
        }

        log.info("Successfully fetched {} specimens.", specimenListMap.size());
        return specimenListMap;

    }

    /**
     * Fetches and sorts specimens by patient name based on the provided sorting order.
     *
     * @param facilityId      the ID of the facility where specimens are processed.
     * @param userId          the ID of the user requesting the data.
     * @param sectionCode     the code representing the section of the specimens.
     * @param performSiteCode the code of the site performing the process.
     * @param languageId      the ID of the language for localization.
     * @param pageable        the Pageable object for pagination and sorting.
     * @param sortOrder       the sorting order ("asc" or "desc") for sorting by patient name.
     * @return a list of specimens sorted by patient name in the specified order.
     * @throws IOException if an I/O error occurs while fetching data.
     * @throws InterruptedException if the request is interrupted.
     * @throws ParseException 
     */

    @Override
    public List<Map<String, Object>> getAllSpecimensSortedByPatientName(
            String facilityId, String userId, String sectionCode,
            String performSiteCode, String languageId, Pageable pageable, String sortOrder
    ) throws IOException, InterruptedException, ParseException {

        log.info("Fetching all specimens for acknowledge and verify sorting by patient name.");

        // Fetch the specimens using the existing method
        List<Map<String, Object>> specimens = getAllSpecimensForAcknowledgeAndVerify(
                facilityId, userId, sectionCode, performSiteCode, languageId, pageable
        );

        // Log the total number of specimens fetched
        log.info("Fetched {} specimens before sorting.", specimens.size());

        // Create a new sorted list based on the sortOrder
        List<Map<String, Object>> sortedSpecimens = specimens.stream()
                .sorted((specimen1, specimen2) -> {
                    String name1 = (String) specimen1.get("patientName");
                    String name2 = (String) specimen2.get("patientName");

                    if ("asc".equalsIgnoreCase(sortOrder)) {
                        return name1.compareTo(name2);
                    } else if ("desc".equalsIgnoreCase(sortOrder)) {
                        return name2.compareTo(name1);
                    }
                    return 0; // No sorting if invalid sortOrder is provided
                })
                .collect(Collectors.toList()); // Collect sorted data into a new list

        // Log the total number of specimens after sorting
        log.info("Sorted {} specimens by patient name in {} order.", sortedSpecimens.size(), sortOrder);

        return sortedSpecimens;
    }

    /**
     * Fetches the location access type for a given facility, section, and user.
     *
     * @param facilityId  the ID of the facility.
     * @param sectionCode the section code within the facility.
     * @param userId      the ID of the user.
     * @return the location access type as a string (e.g., "AA", "SA", "SS", "AS").
     * @throws IOException           if an I/O error occurs while making the API call.
     * @throws InterruptedException if the request is interrupted.
     */

    String getLocationAccessType(String facilityId, String sectionCode, String userId) throws IOException, InterruptedException {

        log.info("Entering getLocationAccessType() with parameters: facilityId={}, sectionCode={}, userId={}",
                facilityId, sectionCode, userId);
        HttpResponse<String> response = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/getNdLocation/" + facilityId + "/" + sectionCode + "/" + userId);
        String locationAccessType = response.body();
        if (locationAccessType != null) {
            log.debug("Retrieved location access type: {}", locationAccessType);
        } else {
            log.warn("No location access type found for facilityId={}, sectionCode={}, userId={}",
                    facilityId, sectionCode, userId);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "No location access type found for the provided parameters.");
        }

        // Log the received location access type
        log.debug("Received location access type: {}", locationAccessType);
        log.info("Exiting getLocationAccessType()");
        return locationAccessType;

    }


    @Override
    public Map<String, Object> postCommitValidation(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException {
        List<TestCodesDTO> testCodes = registrationRequest.getTestCode();
        String orderId = registrationRequest.getOrderId();
        String specRegdDateTime = registrationRequest.getSpecRegdDateTime();
        String patientId = registrationRequest.getPatientId();
        Long encounterId = registrationRequest.getEncounterId();
        String specimenTypeCode = registrationRequest.getSpecimenTypeCode();
        String parameterSourceExt = registrationRequest.getParameterSourceExt();
        String sectionCode = registrationRequest.getSectionCode();
        String episodeType = registrationRequest.getEpisodeType();
        String numericPrefix = registrationRequest.getNumericPrefix();
        String numericResult = registrationRequest.getNumericResult();
        String parameterConfidential = registrationRequest.getParameterConfidential();

        if (parameterConfidential != null && "I".equals(episodeType) || "O".equals(episodeType)) {
            testCodes.forEach(testCode -> {
                log.info("TestCodes loop: {}", testCode);
                processDrugInteraction(testCode.getTestCode(), orderId, specRegdDateTime, patientId, encounterId,languageId);
                processDrugReflexTest(testCode.getTestCode(), orderId, specRegdDateTime, patientId, encounterId,languageId);
            });
            if (parameterSourceExt != null && "Y".equals(parameterSourceExt) && specimenTypeCode == null && orderId == null) {
                String specimenRequiredYn = checkSpecimenForTest(testCodes, sectionCode);
                log.info("specimen Required value {}", specimenRequiredYn);
                if ("Y".equals(specimenRequiredYn)) {
                    String errorMessage = ErrorCodes.ERROR_RL7800+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7800,languageId);
                    log.error(ErrorCodes.ERROR_RL7800, errorMessage);
                    throw new BusinessException(
                            HttpStatus.NOT_FOUND.toString(), errorMessage
                    );
                }
            }
            if (patientId != null) {
                if ("Y".equals(parameterConfidential)) {
                    String errorMessage = ErrorCodes.ERROR_RL7798+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7798,languageId);
                    log.error(ErrorCodes.ERROR_RL7798, errorMessage);
                    throw new BusinessException(
                            HttpStatus.NOT_FOUND.toString(), errorMessage
                    );
                }
                log.info("Specimen Registered Successfully!!");
            }
            log.info("Specimen processing successful");
        }
        return insertSpecimensIntoRequest(registrationRequest, languageId);
    }

    public List<Map<String, Object>> processDrugInteraction(String testCode, String orderId, String ndSpecRegdDateTime, String patientId, Long encounterId,String languageId) {
        List<Map<String, Object>> responseList = new ArrayList<>();
        Map<String, Object> responseMap = new HashMap<>();
        String orderCatalogCode = getCatalogFromTest(testCode);
        String drugInteractionResult = checkDrugInteraction(orderCatalogCode);
        String orderDateTime = processDrugInteractionResult(drugInteractionResult, orderId, ndSpecRegdDateTime);
        int drugInteractionCount = Integer.parseInt(getDrugInteractionCount(orderId, orderCatalogCode));
        int drugCount = getDrugCount(orderCatalogCode, patientId, encounterId, orderDateTime);
        if (drugCount > 0 && drugInteractionCount == 0) {
            boolean remarksAvailable = checkDrugRemarks(orderId, drugCount);
            if (!remarksAvailable) {
                throw new BusinessException(
                    HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL7804+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7804,languageId)
                );
            }
        }
        responseMap.put("orderCatalogCode", orderCatalogCode);
        responseMap.put("drugInteractionResult", drugInteractionResult);
        responseMap.put("orderDate", orderDateTime);
        responseMap.put("drugInteractionCount", drugInteractionCount);
        responseMap.put("drugCount", drugCount);
        responseList.add(responseMap);
        return responseList;
    }

    public void processDrugReflexTest(String groupTestCode, String orderId, String ndSpecRegdDateTime, String patientId, Long encounterId,String languageId) {
        List<String> reflexTestCodes = fetchReflexTestCodes(groupTestCode);
        reflexTestCodes.forEach(testCode ->
            handleDrugInteraction(testCode, orderId, ndSpecRegdDateTime, patientId, encounterId,languageId)
        );
    }
    void handleDrugInteraction(String testCode, String orderId, String ndSpecRegdDateTime, String patientId, Long encounterId, String languageId){
        List<Map<String, Object>> result = processDrugInteraction(testCode, orderId, ndSpecRegdDateTime, patientId, encounterId,languageId);
        if (!result.isEmpty()) {
            log.info("Processed testCode: {}", (testCode + " -> " + result));
        }
    }

    List<String> fetchReflexTestCodes(String groupTestCode) {
        String groupTestCodeUrl = apiEndpoints.getOrder() + "/codes?groupTestCode=" + groupTestCode;
        try {
            HttpResponse<String> response = apiService.makeApiCallForGet(groupTestCodeUrl);
            if (response.statusCode() == 200) {
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(response.body(), new TypeReference<List<String>>() {
                });
            } else {
                log.warn("Failed to fetch reflex test codes. Status code: {}", response.statusCode());
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("Error fetching reflex test codes: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public String getCatalogFromTest(String testCode) {
        String testCodeUrl = apiEndpoints.getOrder() + "catalog-code/" + testCode;
        try {
            HttpResponse<String> testCodeResponse = apiService.makeApiCallForGet(testCodeUrl);
            if (testCodeResponse.statusCode() == 200) {
                log.info("API call successful. Response body: {}", testCodeResponse.body());
                return testCodeResponse.body();
            } else {
                log.warn("API call failed with status code: {}", testCodeResponse.statusCode());
                return "N";
            }
        } catch (InterruptedException | IOException e) {
            log.error("Exception occurred during API call to {}: {}", testCodeUrl, e.getMessage(), e);
            Thread.currentThread().interrupt();
            return "N";
        }
    }

    public String checkDrugInteraction(String orderCatalogCode) {
        String procedureCall = "{? = call PH_DRUG_INTERACTION_YN(?, ?)}";
        return jdbcTemplate.execute(
            connection -> {
                CallableStatement callableStatement = connection.prepareCall(procedureCall);
                callableStatement.registerOutParameter(1, Types.VARCHAR);
                callableStatement.setString(2, "L");
                callableStatement.setString(3, orderCatalogCode);
                return callableStatement;
            },
            (CallableStatement callableStatement) -> {
                callableStatement.execute();
                return callableStatement.getString(1);
            }
        );
    }

    public String processDrugInteractionResult(String drugInteractionResult, String orderId, String ndSpecRegdDateTime) {
        String lOrderDate = null;
        if ("Y".equals(drugInteractionResult)) {
            try {
                String orderIdUrl = apiEndpoints.getOrder() + "/order-date/" + orderId;
                HttpResponse<String> orderIdResponse = apiService.makeApiCallForGet(orderIdUrl);
                if (orderIdResponse.statusCode() == 200) {
                    lOrderDate = orderIdResponse.body();
                }
            } catch (Exception e) {
                log.error("Error fetching order date for orderId: {} from external service", orderId, e);
            }
        }
        if (lOrderDate == null) {
            lOrderDate = formatDateTime(ndSpecRegdDateTime);
        }
        return lOrderDate;
    }

    String formatDateTime(String dateTime) {
        log.info("Formatting dateTime: {}", dateTime);
        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            OffsetDateTime parsedDateTime = OffsetDateTime.parse(dateTime, inputFormatter);
            return parsedDateTime.format(outputFormatter);
        } catch (DateTimeParseException e) {
            log.error("Error formatting date: {}", dateTime, e);
            return null;
        }
    }

    public String getDrugInteractionCount(String orderId, String orderCatalogCode) {
        String orderCatalogCodeUrl = apiEndpoints.getOrder() + "drug-count/" + orderId + "/" + orderCatalogCode;
        try {
            HttpResponse<String> orderCatalogCodeResponse = apiService.makeApiCallForGet(orderCatalogCodeUrl);
            if (orderCatalogCodeResponse.statusCode() == 200) {
                log.info("API call successful. Response body: {}", orderCatalogCodeResponse.body());
                return orderCatalogCodeResponse.body();
            } else {
                log.warn("API call failed with status code: {}", orderCatalogCodeResponse.statusCode());
                return "1";
            }
        } catch (InterruptedException | IOException e) {
            log.error("Exception occurred during API call to {}: {}", orderCatalogCodeUrl, e.getMessage(), e);
            Thread.currentThread().interrupt();
            return "1";
        }
    }

    int getDrugCount(String orderCatalogCode, String patientId, Long encounterId, String ordDateTime) {
        String phDrugCountUrl = apiEndpoints.getOrder() + "/ph-drug-count";
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("orderCatalogCode", orderCatalogCode);
        requestBody.put("patientId", patientId);
        requestBody.put("encounterId", encounterId);
        requestBody.put("ordDateTime", ordDateTime);
        try {
            HttpResponse<String> phDrugCountResponse = apiService.makeApiCallForPost(phDrugCountUrl, requestBody.toString());
            return phDrugCountResponse.statusCode() == 200 ? Integer.parseInt(phDrugCountResponse.body()) : 0;
        } catch (Exception e) {
            log.error("Error fetching PH_DRUG_COUNT: {}", e.getMessage());
            return 0;
        }
    }

    boolean checkDrugRemarks(String orderId, int drugCount) {
        return drugCount > 0;
    }

    String checkSpecimenForTest(List<TestCodesDTO> testCodes, String sectionCode) {
        String url = apiEndpoints.getTestbase() + "check-specimen";
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("testCode", testCodes);
        requestBody.put("sectionCode", sectionCode);
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonRequestBody = objectMapper.writeValueAsString(requestBody);
            HttpResponse<String> response = apiService.makeApiCallForPost(url, jsonRequestBody);
            if (response.statusCode() == 200) {
                log.info("API call successful. Response body: {}", response.body());
                return response.body();
            } else {
                log.warn("API call returned a business error: {}", response.body());
                throw new RuntimeException();
            }
        } catch (InterruptedException | IOException e) {
            log.error("Exception occurred during API call to {}: {}", url, e.getMessage(), e);
            Thread.currentThread().interrupt();
            return "1";
        }
    }

    List<Map<String, Object>> getIntervalTestListForGtt(Long specimenNo) {
        List<String> specimenNos = rlIntervalTestSpecimenRepository
                .fetchSpecimensForIntervalSpecimen(specimenNo)
                .stream()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        String[] testCodes = {"1H", "2H", "3H"};

        for (int i = 0; i < testCodes.length && i < specimenNos.size(); i++) {
            Map<String, Object> map = new HashMap<>();
            map.put("specimenNo", specimenNos.get(i));
            map.put("collectionDate", LocalDateTime.now().plusHours(i));
            map.put("dontCheckYn", "Y");
            map.put("groupTestCode", "GTT");
            map.put("seqNum", i + 1);
            map.put("testCode", testCodes[i]);
            result.add(map);
        }
        return result;
    }

    List<Map<String, Object>> getIntervalTestListForAmikacin() {
        return List.of(
            new HashMap<>() {{
                put("specimenNo", null);
                put("collectionDate", LocalDateTime.now());
                put("dontCheckYn", "Y");
                put("groupTestCode", "AMIKACIN");
                put("testCode", "1h");
            }}
        );
    }

    void assignSpecimenOrderGtt(String vSpecimenNo, String genSpecNoYn, String orderId, String orderTypeCode, String facilityId, String userId, String sessionId, String sectionCode, String languageId) throws IOException, InterruptedException {
        Long specimenNo = Long.valueOf(vSpecimenNo);
        Long lSpecimenNo = null;
        Long kSpecimenNo = null;
        int lCount = 1;
        String lTemp = null;
        String orderFacilityId = facilityId;
        List<IntervalTestTempDTO> intervalTestTempList = rlIntervalTestTempRepository.findIntervalTestTempRecords(facilityId, userId);
        List<NeonateMotherSpecimenDTO> customSpecimensList = neonateMotherSpecimenRepository.findCustomSpecimens(orderId, orderTypeCode, facilityId);
        for (IntervalTestTempDTO intervalTestTemp : intervalTestTempList) {
            if(lCount > 1){
                 lSpecimenNo = genSpecimenSeries(lSpecimenNo, orderFacilityId, facilityId, orderTypeCode, userId,languageId);
            }
            else{
                lCount = 100;
                lSpecimenNo = specimenNo;
                if(genSpecNoYn.equals("Y")){
                    lSpecimenNo = rlSectionCtlRepository.findNextSpecimenNoForUpdate(facilityId, sectionCode);
                    kSpecimenNo = lSpecimenNo;
                    genSpecimenSeries(kSpecimenNo, orderFacilityId, facilityId, orderTypeCode, userId,languageId);
                }
            }
            rlIntervalTestTempRepository.updateSpecimenNo(lSpecimenNo, intervalTestTemp.getCollectionDateTime());
            lSpecimenNo = 0L;
        }
        for (NeonateMotherSpecimenDTO customSpecimen : customSpecimensList) {
            lSpecimenNo = specimenNo;
            if(genSpecNoYn.equals("Y")){
                lSpecimenNo = rlSectionCtlRepository.findNextSpecimenNoForUpdate(facilityId, sectionCode);
                kSpecimenNo = lSpecimenNo;
                genSpecimenSeries(kSpecimenNo, orderFacilityId, facilityId, orderTypeCode, userId,languageId);
            }
            //lTemp = rlIntervalTestTempRepository.findAndLockByRowId(customSpecimen.getRowId());
            //rlIntervalTestTempRepository.updateSpecimenNo(lSpecimenNo, customSpecimen.getRowId());
        }
    }

    /*
    Proceudre : gen_specimen_series
     */
    public Long genSpecimenSeries(Long lSpecimenNo, String orderedFacilityId, String facilityId, String orderTypeCode, String userId,String languageId) throws IOException, InterruptedException {
        String lCollLabelGenRule = null;
        String vReportExecInd = null;
        String lErrorText = null;
        String vErrorCode = null;
        Map<String, Object> getSpecimenNoMap = getSpecimenNo("RL", orderedFacilityId, facilityId, orderTypeCode, lCollLabelGenRule, lSpecimenNo, vReportExecInd, vErrorCode, null, userId);
        lCollLabelGenRule = getSpecimenNoMap.get("vCollLabelGenRule") != null ? getSpecimenNoMap.get("vCollLabelGenRule").toString() : null;
        lSpecimenNo = (Long) getSpecimenNoMap.get("vSpecimenNo");
        vReportExecInd = getSpecimenNoMap.get("vReportExecInd") != null ? getSpecimenNoMap.get("vReportExecInd").toString() : null;
        vErrorCode = getSpecimenNoMap.get("vErrorCode") != null ? getSpecimenNoMap.get("vErrorCode").toString() : null;
        if(vErrorCode != null){
            if(vErrorCode.startsWith("RL")){
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), vErrorCode+"- "+getErrorMessageByErrorCode(vErrorCode,languageId));
            }
            else{
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), vErrorCode+"- "+getErrorMessageByErrorCode(vErrorCode,languageId));
            }
        }
        else if(lSpecimenNo == null || lSpecimenNo == '0'){
            lErrorText = "Error Occurred while getting the next Specimen number..try again";
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), vErrorCode+"- "+getErrorMessageByErrorCode(vErrorCode,languageId));
        }
        return lSpecimenNo;
    }

    /*
    Procedure : GET_SPECIMEN_NO
     */
    public Map<String, Object> getSpecimenNo(String vModuleId, String orderedFacilityId, String vPerformFacilityId, String orderTypeCode, String lCollLabelGenRule, Long specimenNo, String vReportExecInd, String vErrorCode, String vWsNo, String userId) throws IOException, InterruptedException {
        String lFacilityId = null;
        String lParentFacilityId;
        String lParentFacilityIdExists;
        String lSectionCode = null;
        Long lSpecimenNo = 0L;
        String lSpecNoUniqueInEntPrYnUrl = apiEndpoints.getPatient() + "api/external-patient/specNoUniqueLength";
        HttpResponse<String> lSpecNoUniqueInEntPrYnResponse = apiService.makeApiCallForGet(lSpecNoUniqueInEntPrYnUrl);
        Map<String, String> lSpecnoUniqueInEntprYnMap = objectMapper.readValue(lSpecNoUniqueInEntPrYnResponse.body(), new TypeReference<>() {});
        String lSpecNoUniqueInEntPrYn = lSpecnoUniqueInEntprYnMap.get("specnoUniqueInEntprYn") != null ? lSpecnoUniqueInEntprYnMap.get("specnoUniqueInEntprYn") : null;
        Long lSpecimenNoLen = validateAndParseSpecimenNo(lSpecnoUniqueInEntprYnMap.get("specimenLength"));
        List<String> instrumentCodesList = instrumentLabelPrintRepository.findInstrumentCodes(lFacilityId, vWsNo, lSectionCode, vModuleId);
        String lWsNo = vWsNo;
        if(lSpecNoUniqueInEntPrYn.equals("Y")){
            String paramsUrl = apiEndpoints.getFacility() + "/params/"
                + orderedFacilityId + "/"
                + lSpecimenNoLen;
            HttpResponse<String> paramsUrlResponse = apiService.makeApiCallForGet(paramsUrl);
            Map<String, String> paramsUrlResponseMap = objectMapper.readValue(paramsUrlResponse.body(), new TypeReference<>() {});
            lParentFacilityId = paramsUrlResponseMap.get("parentFacilityId");
            lSpecimenNoLen = Long.valueOf(lSpecnoUniqueInEntprYnMap.get("specimenLength"));
            if (lParentFacilityId != null) {
                String parentFacilityIdUrl = apiEndpoints.getFacility() + "/check-parent-facility/" + orderedFacilityId;
                HttpResponse<String> parentFacilityIdResponse = apiService.makeApiCallForGet(parentFacilityIdUrl);
                lParentFacilityIdExists = parentFacilityIdResponse.body();
                if(lParentFacilityIdExists == null){
                    lParentFacilityId = orderedFacilityId;
                }
            }
            if(vModuleId.equals("OR")){
                lFacilityId = lParentFacilityId;
            }
            else if(vModuleId.equals("RL")){
                lFacilityId = vPerformFacilityId;
            }
            Map<String, Object> genSpecimenUniqueMap = genSpecimenUnique(lFacilityId, orderTypeCode, lSpecimenNoLen, lCollLabelGenRule, specimenNo, vErrorCode, lWsNo, userId);
            lCollLabelGenRule = genSpecimenUniqueMap.get("vCollLabelGenRule").toString();
            specimenNo = (Long) genSpecimenUniqueMap.get("vSpecimenNo");
            vErrorCode = genSpecimenUniqueMap.get("vErrorCode").toString();
        }
        else if(lSpecNoUniqueInEntPrYn.equals("N")){
            lFacilityId = vPerformFacilityId;
            Map<String, Object> specimenNonUnique = genSpecimenNonUnique(vPerformFacilityId, orderTypeCode, lSpecimenNoLen, lCollLabelGenRule, specimenNo, vErrorCode, lWsNo, userId);
            lSpecimenNo = (Long) specimenNonUnique.get("vSpecimenNo");
        }
        if(vModuleId.equals("OR")){
            vReportExecInd = rlReportsRepository.findReportExecInd(lFacilityId);
            if(vReportExecInd == null){
                vReportExecInd = "PC";
            }
        }
        else if(vModuleId.equals("RL")){
            vReportExecInd = rlReportsRepository.findSpecialReportExecInd(lFacilityId);
            if(vReportExecInd == null){
                vReportExecInd = "PC";
            }
        }
        if(vWsNo != null && vErrorCode == null){
            lSectionCode = sectionDetailRepository.findSectionCodeByOrderTypeCode(orderTypeCode);
            for (String instrumentCodes : instrumentCodesList) {
                analyzerRequestRepository.insertAnalyzerRequest(lFacilityId, instrumentCodes, specimenNo, lSectionCode, vWsNo);
                vReportExecInd = "!-";
            }
        }
        String finalVReportExecInd = vReportExecInd;
        String finalLCollLabelGenRule = lCollLabelGenRule;
        Long finalSpecimenNo = lSpecimenNo;
        String finalVErrorCode = vErrorCode;
        return new HashMap<>() {{
            put("vCollLabelGenRule", finalLCollLabelGenRule);
            put("vSpecimenNo", finalSpecimenNo);
            put("vReportExecInd", finalVReportExecInd);
            put("vErrorCode", finalVErrorCode);
        }};
    }

    /*
    Procedure: GEN_SPECIMEN_SERIES_UNIQUE
     */
    Map<String, Object> genSpecimenUnique(String vPerformFacilityId, String vOrderTypeCode, Long vSpecimenNoLen, String vCollLabGenRule, Long vSpecimenNo, String vErrorCode, String lWsNo, String userId) throws IOException, InterruptedException {
        String mFound;
        vErrorCode = null;
        SpecimenDetailsDTO specimenDetails = sectionCtlDtlRepository.findSpecimenDetailsForUnique(vSpecimenNoLen, vPerformFacilityId, vOrderTypeCode);
        vSpecimenNo = validateAndParseSpecimenNo(String.valueOf(specimenDetails.getNextSpecimenNo()));
        String lLbSpecimenGenerateYn = specimenDetails.getLabelGenDirectRegn();
        String vSectionCode = specimenDetails.getSectionCode();
        Long lSpecimenPrefix = Long.valueOf(specimenDetails.getSpecimenPrefix());
        Long lDfltSpecimenNo = Long.valueOf(specimenDetails.getSpecimenPrefix());
        if (lLbSpecimenGenerateYn.equals("Y")) {
            if (vSpecimenNo == 0 || !String.valueOf(LocalDate.now().getYear()).substring(2, 4).equals(String.valueOf(vSpecimenNo).substring(String.valueOf(lSpecimenPrefix).length(), String.valueOf(lSpecimenPrefix).length() + 2))) {
                vSpecimenNo = lDfltSpecimenNo;
                mFound = rlRequestHeaderRepository.findIfSpecimenExists(vPerformFacilityId, vSpecimenNo);
                if(mFound == null){
                    mFound = "N";
                    String mFoundUrl = apiEndpoints.getOrder() + "/check-accession/" + vSpecimenNo;
                    HttpResponse<String> mFoundUrlResponse = apiService.makeApiCallForGet(mFoundUrl);
                    if (mFoundUrlResponse.body().equals("Y")){
                        mFound = mFoundUrlResponse.body();
                    }
                }
            }
            Map<String, Object> updateNextSpecimenMap = updateNextSpecimenUnique(vSpecimenNo, vSpecimenNoLen, vSectionCode, vPerformFacilityId, vCollLabGenRule, vErrorCode, lWsNo, userId);
            vErrorCode = updateNextSpecimenMap.get("vErrorCode").toString();
            vCollLabGenRule = updateNextSpecimenMap.get("vCollLabelGenRule").toString();
        }
        else {
            vCollLabGenRule = "X";
        }
        String finalVCollLabGenRule = vCollLabGenRule;
        Long finalVSpecimenNo = vSpecimenNo;
        String finalVErrorCode = vErrorCode;
        return new HashMap<>() {{
            put("vCollLabelGenRule", finalVCollLabGenRule);
            put("vSpecimenNo", finalVSpecimenNo);
            put("vErrorCode", finalVErrorCode);
        }};
    }

    /*
    Procedure: GEN_SPECIMEN_SERIES_NON_UNIQUE
     */
    Map<String, Object> genSpecimenNonUnique(String vPerformFacilityId, String vOrderTypeCode, Long vSpecimenNoLen, String vCollLabGenRule, Long vSpecimenNo, String vErrorCode, String lWsNo, String userId) throws IOException, InterruptedException {
        String lErrorText;
        String lChar;
        Long lNextSpecimenNo;
        Long lSpecimenNo = 0L;
        vErrorCode = null;
        SpecimenDetailsDTO specimenDetails = rlSectionCtlRepository.findSpecimenDetailsForNonUnique(vPerformFacilityId, vOrderTypeCode).get();
        vSpecimenNo = Long.valueOf(specimenDetails.getNextSpecimenNo());
        String lLbSpecimenGenerateYn = specimenDetails.getLabelGenDirectRegn() == null ? "N" : specimenDetails.getLabelGenDirectRegn();
        String vSectionCode = specimenDetails.getSectionCode();
        Long lSpecimenPrefix = Long.valueOf(specimenDetails.getSpecimenPrefix());
        if(lLbSpecimenGenerateYn.equals("Y")){
            if (vSpecimenNo == 0 || !String.valueOf(LocalDate.now().getYear()).substring(2, 4).equals(String.valueOf(vSpecimenNo).substring(String.valueOf(lSpecimenPrefix).length(), String.valueOf(lSpecimenPrefix).length() + 2))){
                vSpecimenNo = sectionDetailRepository.findSpecimenNo(vSpecimenNoLen, vSectionCode);
            }
            Map<String, Object> updateNextSpecimenMap = updateNextSpecimenNonUnique(vSpecimenNo, vSpecimenNoLen, vSectionCode, vPerformFacilityId, vCollLabGenRule, vErrorCode, lWsNo, userId);
            vErrorCode = updateNextSpecimenMap.get("vErrorCode").toString();
            vCollLabGenRule = updateNextSpecimenMap.get("vCollLabelGenRule").toString();
            lSpecimenNo = (Long) updateNextSpecimenMap.get("lSpecimenNo");

        }
        String finalVCollLabGenRule = vCollLabGenRule;
        Long finalSpecimenNo = lSpecimenNo;
        String finalVErrorCode = vErrorCode;
        return new HashMap<>() {{
            put("vCollLabelGenRule", finalVCollLabGenRule);
            put("vSpecimenNo", finalSpecimenNo);
            put("vErrorCode", finalVErrorCode);

        }};
    }

    /*
    Procedure: UPDATE_NEXT_SPECIMEN_UNIQUE
     */
    Map<String, Object> updateNextSpecimenUnique(Long vSpecimenNo, Long vSpecimenNoLength, String vSectionCode, String vFacilityId, String vCollLabelGenRule, String vErrorCode, String lWsNo, String userId) {
        vErrorCode = null;
        Long lSpecimenNo = vSpecimenNo + 1;
        Long specimenPrefix = sectionCtlDtlRepository.findSpecimenPrefix(vFacilityId, vSectionCode);
        if (specimenPrefix == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Specimen prefix not found");
        }
        Optional<String> specimenNoOpt = sectionCtlDtlRepository.findSpecimenNo(vFacilityId, vSectionCode, vSpecimenNoLength);
        if (specimenNoOpt.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Specimen number not found");
        }
        String specimenNo = specimenNoOpt.get();
        Long lSpecimenPrefix = specimenPrefix;
        Long cSpecimenNo = validateAndParseSpecimenNo(specimenNo);
        String currentYearSuffix = String.valueOf(LocalDate.now().getYear()).substring(2, 4);

        // Validate substring indices before performing substring operation
        String lSpecimenPrefixStr = String.valueOf(lSpecimenPrefix);
        String lSpecimenNoStr = String.valueOf(lSpecimenNo);

        int prefixLength = lSpecimenPrefixStr.length();
        int requiredIndex = (int) (lSpecimenNo - prefixLength + 2);

        if (prefixLength > 0 && requiredIndex <= lSpecimenPrefixStr.length()) {
            String specimenYearSuffix = lSpecimenPrefixStr.substring(prefixLength - requiredIndex);
            if (!currentYearSuffix.equals(specimenYearSuffix)) {
                lSpecimenPrefix = cSpecimenNo;
            }
        } else {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Invalid specimen prefix length");
        }
        if (lSpecimenPrefixStr.length() <= lSpecimenNoStr.length()) {
            String lSpecimenPrefixSub = lSpecimenNoStr.substring(0, prefixLength);
            if (!lSpecimenPrefixStr.equals(lSpecimenPrefixSub)) {
                vErrorCode = ErrorCodes.ERROR_RL7033;
                vCollLabelGenRule = "X";
            }
        } else {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Mismatch in specimen number prefix length");
        }
        String lChar = sectionCtlDtlRepository.findCharForFacilityAndSection(vFacilityId, vSectionCode);
        sectionCtlDtlRepository.updateSpecimenDetails(vSpecimenNo, lWsNo, vFacilityId, vSectionCode, userId, LocalDateTime.now());
        if (vErrorCode  == null){
            vCollLabelGenRule = "G";
        }
        String finalVCollLabelGenRule = vCollLabelGenRule;
        String finalVErrorCode = vErrorCode;
        return new HashMap<>() {{
            put("vCollLabelGenRule", finalVCollLabelGenRule);
            put("vErrorCode", finalVErrorCode);
        }};
    }

    /*
    Procedure: UPDATE_NEXT_SPECIMEN_NON_UNIQ
     */
    Map<String, Object> updateNextSpecimenNonUnique(Long vSpecimenNo, Long vSpecimenNoLength, String vSectionCode, String vFacilityId, String vCollLabelGenRule, String vErrorCode, String lWsNo, String userId){
        vErrorCode = null;
        Long lSpecimenNo = vSpecimenNo + 1;
        Long specimenPrefix = sectionCodeRepository.findSpecimenPrefix(vSectionCode).get();
        String specimenNo = sectionCodeRepository.findSpecimenNo(vSpecimenNoLength, vSectionCode).get();
        Long lSpecimenPrefix = specimenPrefix;
        Long cSpecimenNo = validateAndParseSpecimenNo(specimenNo);
        String currentYearSuffix = String.valueOf(LocalDate.now().getYear()).substring(2, 4);
        String specimenYearSuffix = String.valueOf(vSpecimenNo).substring(String.valueOf(lSpecimenPrefix).length(), String.valueOf(lSpecimenPrefix).length() + 2);
        if (!currentYearSuffix.equals(specimenYearSuffix)) {
            lSpecimenPrefix = cSpecimenNo;
        }
        if (!lSpecimenPrefix.equals(String.valueOf(lSpecimenNo).substring(0, String.valueOf(lSpecimenPrefix).length()))) {
            vErrorCode = ErrorCodes.ERROR_RL7033;
            vCollLabelGenRule = "X";
        }
        String lChar = rlSectionCtlRepository.findCharForFacilityAndSection(vFacilityId, vSectionCode);
        rlSectionCtlRepository.updateSpecimenDetails(lSpecimenNo, vFacilityId, vSectionCode, userId, LocalDateTime.now());
        if (vErrorCode  == null){
            vCollLabelGenRule = "G";
        }
        String finalVCollLabelGenRule = vCollLabelGenRule;
        String finalVErrorCode = vErrorCode;
        return new HashMap<>() {{
            put("vCollLabelGenRule", finalVCollLabelGenRule);
            put("vErrorCode", finalVErrorCode);
            put("lSpecimenNo", vSpecimenNo);
        }};
    }

    /**
     * Validates the provided list of test codes to ensure it is not empty.
     * If the list is empty, a {@link BusinessException} is thrown with a localized error message.
     *
     * @param testCodeLists the list of test codes to validate
     * @param languageId the language ID used to fetch a localized error message
     * @throws BusinessException if the test code list is empty
     */
    @Override
    public void whenValidateItemTestCode(List<TestCodesDTO> testCodeLists, String languageId) {
        if (testCodeLists.isEmpty()) {
            throw new BusinessException(
                    String.valueOf(HttpStatus.NOT_FOUND.value()),
                    ErrorCodes.ERROR_009150 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId)
            );
        }
    }

    /**
     * Populates interval blocks for test codes marked as interval tests.
     *
     * <p>Iterates through the provided test code DTO list and processes each one
     * if it is marked as an interval test based on the database configuration.</p>
     *
     * @param testCodesDTOList List of test code DTOs to be processed
     * @param registrationRequest The full registration request object containing specimen and order information
     * @throws IOException If an input/output error occurs during processing
     * @throws InterruptedException If the thread is interrupted during processing
     */
    @Transactional
    public void populateIntervalBlock(List<TestCodesDTO> testCodesDTOList, SubmitRegistrationRequestDTO registrationRequest) throws IOException, InterruptedException {

        for (TestCodesDTO res : testCodesDTOList) {
            String testCode = res.getTestCode();
            log.debug("Processing testCode: {}", testCode);
            String intervalTestYn =  testCodeRepository.getIntervalTest(res.getTestCode());

            if (YesOrNoValue.YES.getValue().equals(intervalTestYn)){
               intervalTestsButtonPressed(res, registrationRequest.getSpecimenNo(),
                        registrationRequest.getSpecColltdDateTime(), registrationRequest.getOperatingFacilityId(),
                        registrationRequest.getSectionCode(), registrationRequest.getApplicationVersion(),
                        registrationRequest.getUser(), registrationRequest.getLanguageId(), registrationRequest.getOrderId(), registrationRequest.getOrderTypeCode());
            }
            else {
                log.debug("TestCode {} is not marked as an interval test.", res.getTestCode());
            }
        }
    }

    /**
     * Handles the logic for processing interval tests when the interval test button is pressed.
     *
     * @param testCodeLists         DTO containing the test code.
     * @param specimenNo            The specimen number associated with the test.
     * @param specCollDateTime      The specimen collection date and time in String format.
     * @param facilityId            The facility identifier.
     * @param sectionCode           The section code.
     * @param applicationVersion    The version of the application.
     * @param userId                The ID of the user performing the operation.
     * @param languageId            The ID representing the language preference.
     * @param orderId               The order identifier.
     * @param orderTypeCode         The order type code.
     * @throws IOException          If there is an issue during HTTP communication or JSON parsing.
     * @throws InterruptedException If the API call is interrupted.
     */
        @Override
        public void intervalTestsButtonPressed(TestCodesDTO testCodeLists, String specimenNo, String specCollDateTime, String facilityId, String sectionCode, String applicationVersion, String userId, String languageId, String orderId, String orderTypeCode) throws IOException, InterruptedException {

            String lErrorText = null;
            String vStat = YesOrNoValue.YES.getValue();
            LocalDateTime lPrevCollectionTime = parseLocalDateTime(specCollDateTime).orElse(null);
            String lPrevSpecimenNo = specimenNo;

            List<IntervalTestDetailsDTO> intervalTestLists = rlIntervalTestSpecimenRepository.findIntervalTestDetails(facilityId, testCodeLists.getTestCode(), orderId, orderTypeCode, languageId);
            String specimenGenYnUrl = apiEndpoints.getOrder() + "api/order/generateYn/"
                    + facilityId + "/"
                    + sectionCode + "/"
                    + applicationVersion;

            HttpResponse<String> specimenGenYnResponse = apiService.makeApiCallForGet(specimenGenYnUrl);
            Map<String, Object> specimenGenYnMap = objectMapper.readValue(specimenGenYnResponse.body(), new TypeReference<>() {
            });
            String ndSpecimenGenYn = specimenGenYnMap.get("specimenGenerateYn") != null ? specimenGenYnMap.get("specimenGenerateYn").toString() : YesOrNoValue.NO.getValue();
            log.debug("Specimen generateYn response: {}", ndSpecimenGenYn);
            Long parentSpecimenNo = helperService.convertStringToLong(specimenNo);
            Map<String, Object> paramsMap = getParams(facilityId);
            String specimenUniqueEntPrYn = paramsMap.get("ndSpecNoUniqueInEntprYn") != null ? paramsMap.get("ndSpecNoUniqueInEntprYn").toString() : YesOrNoValue.NO.getValue();

            for (IntervalTestDetailsDTO intervalTests : intervalTestLists) {
                if (intervalTests.getSpecimenNo() == null || intervalTests.getSpecimenCollectDateTime() == null) {
                    if (!ndSpecimenGenYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
                        vStat = YesOrNoValue.YES.getValue();
                    }
                } else {
                    if (intervalTests.getSpecimenCollectDateTime().isBefore(lPrevCollectionTime)) {
                        vStat = Variables.VAR_L;
                    }
                    if (intervalTests.getSpecimenNo() < Long.valueOf(lPrevSpecimenNo)) {
                        vStat = Variables.VAR_L;
                    }

                    if (!parentSpecimenNo.equals(intervalTests.getSpecimenNo())) {
                        log.debug("Validating interval specimenNo: {}", intervalTests.getSpecimenNo());
                        Map<String, Object> vStatAndErrorTextValue = validateIntervalSpecimenNo(specimenNo, facilityId, sectionCode, vStat, specimenUniqueEntPrYn, ndSpecimenGenYn, orderId, languageId);
                        vStat = vStatAndErrorTextValue.get("vStat") != null ? vStatAndErrorTextValue.get("vStat").toString() : null;
                        lErrorText = vStatAndErrorTextValue.get("lErrorText") != null ? vStatAndErrorTextValue.get("lErrorText").toString() : null;
                    }
                }

            }
            LocalDateTime collectionDateTime = parseLocalDateTime(specCollDateTime).orElse(null);
            handleFinalStatus(vStat, lErrorText, intervalTestLists, testCodeLists.getTestCode(), facilityId, ndSpecimenGenYn, userId, languageId, collectionDateTime);

        }

    private LocalDateTime calculateSpecimenCollectDateTimeCalc(IntervalTestDetailsDTO dto, LocalDateTime inputDate) {
        LocalDateTime base = dto.getSpecimenCollectDateTime() != null
                ? dto.getSpecimenCollectDateTime()
                : inputDate;

        if (dto.getDurationUnit() != null && dto.getDurationForNextSpecs() != null) {
            return switch (dto.getDurationUnit()) {
                case DURATION_UNIT_MINUTES -> base.plusMinutes(dto.getDurationForNextSpecs());
                case DURATION_UNIT_HOURS -> base.plusHours(dto.getDurationForNextSpecs());
                case DURATION_UNIT_DAYS -> base.plusDays(dto.getDurationForNextSpecs());
                default -> base;
            };
        }
        return base;
    }


    /**
     * Handles the final status after evaluating interval test logic.
     * Based on the status (`vStat`), either throws a specific BusinessException or proceeds with inserting test data.
     *
     * @param vStat              The final status value.
     * @param lErrorText         The error text if applicable.
     * @param intervalTestList   The list of interval test details.
     * @param testCode           The test code involved.
     * @param facilityId         The facility identifier.
     * @param ndSpecimenGenYn    Flag indicating if specimen generation is enabled.
     * @param userId             The user performing the action.
     * @param languageId         The language ID for localized messages.
     */
    void handleFinalStatus(
            String vStat,
            String lErrorText,
            List<IntervalTestDetailsDTO> intervalTestList,
            String testCode,
            String facilityId,
            String ndSpecimenGenYn,
            String userId,
            String languageId,
            LocalDateTime specimenCollectDateTime
    ) {
        switch (vStat) {
            case "N" -> throw new BusinessException(
                HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7096+"- "+getErrorMessageByErrorCode( ErrorCodes.ERROR_RL7096,languageId)
            );
            case "L" -> throw new BusinessException(
                HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7097+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7097,languageId)
            );
            case "E" -> throw new BusinessException(
               HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7098+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7098,languageId)
            );
            case "D" -> throw new BusinessException(
                HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7099+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7099,languageId)
            );
            case "F" -> throw new BusinessException(
                HttpStatus.NOT_FOUND.toString(),
                    lErrorText+"- "+getErrorMessageByErrorCode(lErrorText,languageId)
            );
            default ->
                insertDeleteTestTemp(intervalTestList, testCode, "I", ndSpecimenGenYn, facilityId, userId, specimenCollectDateTime);
        }
    }


    /**
     * Validates a specimen number based on format, prefix, duplication, and year consistency.
     *
     * @param specimenNo               The specimen number to validate.
     * @param facilityId               The facility ID.
     * @param sectionCode              The section code.
     * @param vStat                    The validation status flag.
     * @param specimenUniqueInEntPrYn  Indicates if specimen numbers are unique across enterprise.
     * @param ndSpecimenGenYn          Indicates if specimen generation is handled by the system.
     * @param orderId                  The order ID (can be null).
     * @param languageId               The language for error messages.
     * @return A map containing `vStat` and `lErrorText` if validation fails.
     * @throws BusinessException       If a database or system-level error occurs.
     */
    public Map<String, Object> validateIntervalSpecimenNo(
            String specimenNo,
            String facilityId,
            String sectionCode,
            String vStat,
            String specimenUniqueInEntPrYn,
            String ndSpecimenGenYn,
            String orderId,
            String languageId
            ) throws DataAccessException{

        String okay = "N";
        Long lSpecimenPrefix = 0L;
        String lErrorText = null;

        Map<String, Object> data = new HashMap<>();
        log.debug("Starting validation for specimenNo: {}", specimenNo);

        // 1. Check for negative specimen number
        if (specimenNo != null && Long.parseLong(specimenNo) < 0) {
            lErrorText = ErrorCodes.ERROR_RL3300;
            vStat = "F";
            log.error("Negative specimen number detected: {}", specimenNo);
            data.put("vStat", vStat);
            data.put("lErrorText", lErrorText);
            return data;
        }

        // 2. Check length
        if (specimenNo != null && specimenNo.length() != 10) {
            lErrorText = ErrorCodes.ERROR_RL6022;
            vStat = "F";
            log.error("Invalid specimen number length: {}", specimenNo);
            data.put("vStat", vStat);
            data.put("lErrorText", lErrorText);
            return data;
        }

        // 3. Fetch Specimen Prefix from RL_SECTION_CTL_DTL
        if (YesOrNoValue.YES.getValue().equalsIgnoreCase(specimenUniqueInEntPrYn)) {
            if (orderId != null) {
                lSpecimenPrefix = sectionCtlDtlRepository.findSpecimenPrefix(
                        Optional.ofNullable(facilityId).orElse(""), sectionCode
                );
            } else {
                lSpecimenPrefix = sectionCtlDtlRepository.findSpecimenPrefixOnlyWithParameterFacilityId(
                        facilityId, sectionCode
                );
            }
            log.debug("Fetched specimen prefix: {}", lSpecimenPrefix);
        }

        // 4. Check prefix match
        int prefixLength = String.valueOf(lSpecimenPrefix).length();
        String actualPrefix = specimenNo.substring(0, prefixLength);

        if (!actualPrefix.equals(String.valueOf(lSpecimenPrefix))) {
            if (YesOrNoValue.YES.getValue().equalsIgnoreCase(ndSpecimenGenYn) &&
                    YesOrNoValue.YES.getValue().equalsIgnoreCase(specimenUniqueInEntPrYn) &&
                    orderId != null) {
                // allow mismatch
                log.debug("Specimen prefix mismatch allowed due to flags.");
            } else {
                lErrorText = ErrorCodes.ERROR_RL1068;
                vStat = "F";
                log.error("Specimen prefix mismatch: expected {}, found {}", lSpecimenPrefix, actualPrefix);
                data.put("vStat", vStat);
                data.put("lErrorText", lErrorText);
                return data;
            }
        }

        // 5. Check if specimen year portion matches current year
        String specimenYear = specimenNo.substring(prefixLength, prefixLength + 2);
        String currentYear = LocalDate.now().format(DateTimeFormatter.ofPattern("yy"));
        if (!specimenYear.equals(currentYear)) {
            lErrorText = ErrorCodes.ERROR_RL7031;
            vStat = "E";
            log.error("Specimen year does not match current year: {} vs {}", specimenYear, currentYear);
            data.put("vStat", vStat);
            data.put("lErrorText", lErrorText);
            return data;
        }

        // 6. Check for duplicate specimen in DB
        Long count = rlRequestHeaderRepository.countBySpecimenNoAndFacilityId(specimenNo, facilityId);
        okay = (count > 0) ? YesOrNoValue.NO.getValue() : YesOrNoValue.YES.getValue();
        log.debug("Duplicate check for specimenNo {} in facility {}: count={}", specimenNo, facilityId, count);

        // 7. If duplicate found
        if (YesOrNoValue.NO.getValue().equals(okay)) {
            lErrorText = ErrorCodes.ERROR_RL3181;
            vStat = "E";
            log.error("Duplicate specimen found: {}", specimenNo);
            data.put("vStat", vStat);
            data.put("lErrorText", lErrorText);
            return data;
        }

        // If all checks passed
        data.put("vStat", vStat);
        data.put("lErrorText", null);
        log.debug("Specimen number {} validated successfully.", specimenNo);
        return data;
    }

    void insertDeleteTestTemp(List<IntervalTestDetailsDTO> intervalTestList, String testCode, String lMode, String ndSpecimenGenYn, String facilityId, String userId, LocalDateTime specCollectionDateTime) {
        if ("I".equalsIgnoreCase(lMode)) {
            for (IntervalTestDetailsDTO dto : intervalTestList) {
                if (specCollectionDateTime != null) {
                    dto.setSpecimenCollectDateTime(calculateSpecimenCollectDateTimeCalc(dto, specCollectionDateTime));
                }
                if (!"Y".equalsIgnoreCase(ndSpecimenGenYn) && dto.getSpecimenNo() != null) {
                    rlIntervalTestTempRepository.insertIntervalTestTemp(
                            facilityId,
                            userId,
                            dto.getGroupTestCode(),
                            dto.getTestCode(),
                            dto.getSpecimenNo().toString(),
                            dto.getSpecimenCollectDateTime(),
                            dto.getSeqNo(),
                            "N"
                    );
                } else {
                    rlIntervalTestTempRepository.insertIntervalTestTemp(
                            facilityId,
                            userId,
                            dto.getGroupTestCode(),
                            dto.getTestCode(),
                            dto.getSpecimenNo() != null ? dto.getSpecimenNo().toString() : null,
                            dto.getSpecimenCollectDateTime(),
                            dto.getSeqNo(),
                            "N"
                    );
                }
            }
        } else {
            rlIntervalTestTempRepository.deleteIntervalTestTemp(facilityId, userId, testCode);
        }
    }

    /**
     * procedure : COMMIT_FORM_PROC
     * @param registrationRequest, languageId
     */
    @Override
	public SubmitRegistrationRequestDTO commitFormProc(SubmitRegistrationRequestDTO registrationRequest, String languageId)
			throws IOException, InterruptedException, ParseException {
		String facilityId = registrationRequest.getOperatingFacilityId();
		String sectionCode = registrationRequest.getSectionCode();
		String patientId = registrationRequest.getPatientId();
		String orderId = registrationRequest.getOrderId() != null ? registrationRequest.getOrderId() : null;
		Long specimenNo = validateAndParseSpecimenNo(registrationRequest.getSpecimenNo());
		String version = registrationRequest.getApplicationVersion();
		String categoryCode = registrationRequest.getCategoryCode();
		String categoryNumber = registrationRequest.getCategoryNumber();
		String assignTo =  registrationRequest.getAssignTo();
		String categoryNo = registrationRequest.getCategoryNo();
		String orderTypeCode = registrationRequest.getOrderTypeCode();
		String ndCategoryUsedYn = registrationRequest.getNdCategoryUsedYn();
		String ndAutoGenCategoryYn = registrationRequest.getNdAutoGenCategoryYn();
		String specGenYn = registrationRequest.getSpecGenYn();
		String user = registrationRequest.getUser();
		String episodeType = registrationRequest.getEpisodeType();
		Integer episodeNo = registrationRequest.getEpisodeNo();
		String sourceCode = registrationRequest.getSourceCode();
		String consultantCode = registrationRequest.getConsultantCode();
		String orderFacilityId = registrationRequest.getOrderedFacilityId();
        String applicationVersion = registrationRequest.getApplicationVersion();
        String sourceType = registrationRequest.getSourceType();
        List<String> requestCommentCodes = Arrays.asList(registrationRequest.getRequestCommentCode1(), registrationRequest.getRequestCommentCode2(), registrationRequest.getRequestCommentCode3());
        List<ClinicalCommentDTO> comments = registrationRequest.getComments();
        checkIfPatientComesUnderInPatientOrOutPatient(patientId, languageId, episodeType);
        validateMandatoryFields(episodeType, episodeNo, patientId, sourceCode, consultantCode, orderFacilityId, languageId);

        validateAssignment(assignTo, facilityId, sectionCode, languageId, applicationVersion);

        validateCategoryYear(categoryCode, sectionCode, languageId, facilityId);

        validateRequestCommentCodes(requestCommentCodes, sectionCode, languageId);

        requestCommentCodes = Stream.of(
                        registrationRequest.getRequestCommentCode1(),
                        registrationRequest.getRequestCommentCode2(),
                        registrationRequest.getRequestCommentCode3()
                )
                .filter(code -> code != null && !code.isBlank())
                .toList();

        List<String> requestCommentDescs = Stream.of(
                registrationRequest.getRequestCommentDesc1(),
                registrationRequest.getRequestCommentDesc2(),
                registrationRequest.getRequestCommentDesc3()
        ).filter(desc -> desc != null && !desc.isEmpty()).toList();

        validateDuplicateCommentCodes(requestCommentCodes, requestCommentDescs, orderId, sectionCode, languageId);

        if(specimenNo != null) {
            insertIntoTemp(specimenNo, facilityId, LocalDateTime.parse(registrationRequest.getSpecColltdDateTime()), user);
        }

		String ndIntervaltest = checkIntervalTestRules(orderId, specimenNo, orderFacilityId);

        if (orderId == null || specimenNo == null || orderId != null) {
            validateSpecimenEntry(registrationRequest, ndIntervaltest, languageId);
        }
		Map<String, String> responseMap = checkAndGetValidTest("Y", facilityId, sectionCode, patientId, orderId, specimenNo, version, categoryCode,
				categoryNumber, assignTo, categoryNo, ndCategoryUsedYn, ndAutoGenCategoryYn, specGenYn, orderTypeCode,
				user, languageId, registrationRequest.getTestCode(),sourceCode,sourceType, registrationRequest);

        String generatedSpecimenNo = responseMap.get("generatedSpecimenNo") != null ? responseMap.get("generatedSpecimenNo") : null;
        String categoryYear = responseMap.get("categoryYear") != null ? responseMap.get("categoryYear") : null;
        categoryCode = responseMap.get("categoryCode") != null ? responseMap.get("categoryCode") : null;
        categoryNumber = responseMap.get("categoryNumber") != null ? responseMap.get("categoryNumber") : null;

        registrationRequest.setSpecimenNo(generatedSpecimenNo);
        registrationRequest.setCategoryCode(categoryCode);
        registrationRequest.setCategoryNumber(categoryNumber);
        registrationRequest.setCategoryYear(categoryYear);
        registrationRequest.setPrintLabelUrl(responseMap.get("printLabelUrl") != null ? responseMap.get("printLabelUrl") : null);
        registrationRequest.setPrintRequestSlipUrl(responseMap.get("printRequestSlipUrl") != null ? responseMap.get("printRequestSlipUrl") : null);
        return registrationRequest;
	}

    Long validateAndParseSpecimenNo(String specimenNoStr) {
        if (specimenNoStr == null) {
            return null;
        }
        try {
            Long specimenNo = Long.valueOf(specimenNoStr);
            if (specimenNo <= 0) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Specimen number must be greater than zero.");
            }
            return specimenNo;
        } catch (NumberFormatException e) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), "Invalid specimen number format.");
        }
    }

    void validateMandatoryFields(String episodeType, Integer episodeNo, String patientId, String sourceCode,
                                 String consultantCode, String orderFacilityId, String languageId) {
        if (StringUtils.isBlank(episodeType)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7049 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7049, languageId));
        }

        if (episodeType.equals(EpisodeType.I.toString()) || episodeType.equals(EpisodeType.O.toString())) {
            if (episodeNo == null) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                        ErrorCodes.ERROR_RL7050 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7050, languageId));
            }
        }

        if (StringUtils.isBlank(patientId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7051 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7051, languageId));
        }

        if (StringUtils.isBlank(sourceCode)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7052 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7052, languageId));
        }

        if (StringUtils.isBlank(consultantCode)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7053 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7053, languageId));
        }

        if (StringUtils.isBlank(orderFacilityId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7054 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7054, languageId));
        }
    }

    void validateAssignment(String assignTo, String facilityId, String sectionCode, String languageId, String applicationVersion) throws IOException, InterruptedException {

        if (StringUtils.isNotBlank(assignTo)) {
            String assignToUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                    .pathSegment("api", "user", "checkAssignment")
                    .queryParam("userId", assignTo)
                    .queryParam("facilityId", facilityId)
                    .queryParam("sectionCode", sectionCode)
                    .queryParam("languageId", languageId)
                    .queryParam("applicationVersion", applicationVersion)
                    .toUriString();
            HttpResponse<String> assignToResponse = apiService.makeApiCallForGet(assignToUrl);
            if(assignToResponse.statusCode() != HttpStatus.OK.value()){
                Map<String, String> exceptionMessage = getExceptionMessage(assignToResponse.body());
                String errorCode = exceptionMessage.get("errorCode");
                String errorMessage = exceptionMessage.get("message");
                throw new BusinessException(errorCode, errorMessage);
            }

        }
    }

    void validateCategoryYear(String categoryCode, String sectionCode, String languageId, String facilityId) throws IOException, InterruptedException {

        if (StringUtils.isNotBlank(categoryCode)) {
            String categoryCodeUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getAcknowledge())
                    .pathSegment("api", "acknowledge", "getCategoryYear")
                    .queryParam("categoryCode", categoryCode)
                    .queryParam("sectionCode", sectionCode)
                    .queryParam("languageId", languageId)
                    .queryParam("facilityId", facilityId)
                    .toUriString();
            HttpResponse<String> categoryCodeResponse = apiService.makeApiCallForGet(categoryCodeUrl);
            if (categoryCodeResponse.statusCode() != HttpStatus.OK.value()) {
                Map<String, String> exceptionMessage = getExceptionMessage(categoryCodeResponse.body());
                String errorCode = exceptionMessage.get("code");
                String errorMessage = exceptionMessage.get("message");
                throw new BusinessException(errorCode, errorMessage);
            }

        }
    }

    void validateRequestCommentCodes(List<String> requestCommentCodes, String sectionCode, String languageId) throws IOException, InterruptedException {

        for (String requestCommentCode : requestCommentCodes) {

            if (StringUtils.isNotBlank(requestCommentCode)) {
                String requestCommentUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                        .pathSegment("api", "order", "processcomment")
                        .queryParam("requestCommentCode", requestCommentCode)
                        .queryParam("sectionCode", sectionCode)
                        .queryParam("languageId", languageId)
                        .toUriString();

                HttpResponse<String> requestCommentResponse = apiService.makeApiCallForGet(requestCommentUrl);
                if (requestCommentResponse.statusCode() != HttpStatus.OK.value()) {
                    Map<String, String> exceptionMessage = getExceptionMessage(requestCommentResponse.body());
                    String errorCode = exceptionMessage.get("errorCode");
                    String errorMessage = exceptionMessage.get("message");
                    throw new BusinessException(errorCode, errorMessage);
                }
            }
        }
    }


    void validateClinicalComments(List<ClinicalCommentDTO> comments, String sectionCode, String languageId) throws IOException, InterruptedException {
        if (comments == null || comments.isEmpty()) {
            return;
        }

        for (ClinicalCommentDTO comment : comments) {
            if (StringUtils.isNotBlank(comment.getClinicalTextCode())) {
                String clinicalDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                        .pathSegment("api", "order", "processClinicalDesc")
                        .queryParam("clinicalTextCode", comment.getClinicalTextCode())
                        .queryParam("sectionCode", sectionCode)
                        .queryParam("languageId", languageId)
                        .toUriString();

                HttpResponse<String> clinicalDescResponse = apiService.makeApiCallForGet(clinicalDescUrl);
                if (clinicalDescResponse.statusCode() != HttpStatus.OK.value()) {
                    Map<String, String> exceptionMessage = getExceptionMessage(clinicalDescResponse.body());
                    String errorCode = exceptionMessage.get("errorCode");
                    String errorMessage = exceptionMessage.get("message");
                    throw new BusinessException(errorCode, errorMessage);
                }
            }
        }
    }

    void validateDuplicateCommentCodes(List<String> requestCommentCodes, List<String> requestCommentDescs, String orderId, String sectionCode, String languageId) throws IOException, InterruptedException {

        if (!requestCommentCodes.isEmpty()) {

            List<Map<String, String>> formattedComments = new ArrayList<>();

            for (int i = 0; i < requestCommentCodes.size(); i++) {
                Map<String, String> mappedComment = new HashMap<>();
                mappedComment.put("code" + (i + 1), requestCommentCodes.get(i));
                if (i < requestCommentDescs.size()) {
                    mappedComment.put("desc" + (i + 1), requestCommentDescs.get(i));
                } else {
                    mappedComment.put("desc" + (i + 1), null);
                }

                formattedComments.add(mappedComment);
            }

            String url = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                    .pathSegment("api", "order", "validate-comment-code")
                    .queryParam("orderId", orderId)
                    .queryParam("sectionCode", sectionCode)
                    .queryParam("languageId", languageId)
                    .toUriString();
            String requestBody = objectMapper.writeValueAsString(formattedComments);

            HttpResponse<String> response = apiService.makeApiCallForPost(url, requestBody);

            if (response.statusCode() != HttpStatus.OK.value()) {
                Map<String, String> exceptionMessage = getExceptionMessage(response.body());
                String errorCode = exceptionMessage.get("errorCode");
                String errorMessage = exceptionMessage.get("message");
                throw new BusinessException(errorCode, errorMessage);
            }
        }

    }

    void validateDuplicateClinicalTextCodes(List<ClinicalCommentDTO> comments, String orderId, String sectionCode, String languageId) throws IOException, InterruptedException {

        if (comments != null && !comments.isEmpty()) {
            List<Map<String, String>> formattedComments = new ArrayList<>();

            int index = 1;
            for (ClinicalCommentDTO comment : comments) {
                Map<String, String> mappedComment = new HashMap<>();
                mappedComment.put("code" + index, comment.getClinicalTextCode());
                mappedComment.put("desc" + index, comment.getClinicalDescription());
                formattedComments.add(mappedComment);
                index++;
            }

            String url = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                    .pathSegment("api", "order", "validate-clinical-text-code")
                    .queryParam("orderId", orderId)
                    .queryParam("sectionCode", sectionCode)
                    .queryParam("languageId", languageId)
                    .toUriString();

            String requestBody = objectMapper.writeValueAsString(formattedComments);

            HttpResponse<String> response = apiService.makeApiCallForPost(url, requestBody);

            if (response.statusCode() != HttpStatus.OK.value()) {
                Map<String, String> exceptionMessage = getExceptionMessage(response.body());
                String errorCode = exceptionMessage.get("errorCode");
                String errorMessage = exceptionMessage.get("message");
                throw new BusinessException(errorCode, errorMessage);
            }
        }
    }
    String checkIntervalTestRules(String orderId, Long specimenNo, String orderFacilityId) {
        String ndIntervaltest = "N";
        if (!StringUtils.isBlank(orderId) && specimenNo != null) {
            Map<String, Object> ans = getCollLabelGenRule(orderId, specimenNo, orderFacilityId);
            String vgenRule = (ans.get("V_GEN_RULE")!=null)? ans.get("V_GEN_RULE").toString() : null;
            Long vCount = (Long) ans.get("V_INT_CNT");
            if ("G".equals(vgenRule) && vCount > 0) {
                ndIntervaltest = "Y";
            }
        }
        return ndIntervaltest;
    }

    void validateSpecimenEntry(SubmitRegistrationRequestDTO registrationRequest, String ndIntervaltest,
                               String languageId) {
        Map<String, String> result = checkGettSpecEntered(registrationRequest, ndIntervaltest);
        String lStat = result.get("VSTAT");
        String errorCode = result.get("lErrorText");
        String testCodes = result.get("testCode");
        if (!"Y".equals(lStat)) {
            displayCustomAlert(errorCode, "OK", lStat,testCodes, languageId);
        }
        if(errorCode!=null && errorCode.equals(ErrorCodes.ERROR_RL7109)) {
        	log.error("Interval specimens not entered for test {}", ErrorCodes.ERROR_RL7109);
			String errorMessage =getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7109,
					languageId);
			errorMessage = ErrorCodes.ERROR_RL7109 + "- " + errorMessage;
			throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
    }

    //procedure : CHECK_AND_GET_VALID_TESTS
	public Map<String, String> checkAndGetValidTest(String ndCalledFromKeyCommitYn, String facilityId, String sectionCode,
			String patientId, String orderId, Long specimenNo, String version, String categoryCode,
			String categoryNumber, String assignTo, String categoryNo, String ndCategoryUsedYn,
			String ndAutoGenCategoryYn, String specGenYn, String orderTypeCode, String user, String languageId,
			List<TestCodesDTO> testCodes,String sourceCode,String sourceType, SubmitRegistrationRequestDTO registrationRequest) throws IOException, InterruptedException, ParseException {
        Map<String, String> responseMap = new HashMap<>();
		if ("Y".equals(ndCalledFromKeyCommitYn)){
            responseMap = saveTransaction(facilityId, sectionCode, registrationRequest.getWorkStationNo(), orderId, specimenNo, version, categoryCode, categoryNumber, assignTo, categoryNo, ndCategoryUsedYn, ndAutoGenCategoryYn, specGenYn, orderTypeCode, user,languageId,testCodes,sourceCode,sourceType, registrationRequest);
        }
        else if("N".equals(ndCalledFromKeyCommitYn)) {
            //TODO: saveTransactionBtAndHisto();
        }
        return responseMap;

    }

    /**
     * Validates whether at least one test is ordered or if the catalog is associated with a "BT" product.
     * This method checks for each test code in the provided list if it has been ordered (based on a flag)
     * or if it belongs to a specific catalog type ("BT"). If neither condition is met for all test codes,
     * a {@link BusinessException} is thrown with a localized error message.
     *
     * @param orderId the ID of the order to be validated; if null, validation is skipped
     * @param testCodes the list of test codes to be checked
     * @param catalogCode the catalog code used to fetch catalog details
     * @param applicationVersion the application version used during test order validation
     * @param languageId the language ID used to fetch localized error messages
     * @throws BusinessException if no test is marked as ordered and the catalog is not of type "BT"
     */
    public void checkNdAtLeastOneTestYn(String orderId, List<TestCodesDTO> testCodes, String catalogCode, String applicationVersion, String languageId) {
        String mirrorNdAtleastOneTestYn = YesOrNoValue.NO.getValue();
        String btProductOrderedYn = YesOrNoValue.NO.getValue();
        String vOrderYn;
        Map<String, String> catalogDetails = insertReflexTest.getCatalogDetails(catalogCode);
        if (orderId != null) {
            for (TestCodesDTO value : testCodes) {
                Map<String, Object> checkTestOrdered = preInsertDetailBlock.checkTestOrdered(value.getTestCode(), applicationVersion);
                vOrderYn = checkTestOrdered.get("orderedYn") != null ? checkTestOrdered.get("orderedYn").toString() : null;
                if (YesOrNoValue.YES.getValue().equals(vOrderYn)) {
                    mirrorNdAtleastOneTestYn = YesOrNoValue.YES.getValue();
                }
                String vModId = catalogDetails.get("contrModId");
                if (Variables.VAR_BT.equals(vModId)) {
                    btProductOrderedYn = YesOrNoValue.YES.getValue();
                }
                if (!YesOrNoValue.YES.getValue().equals(mirrorNdAtleastOneTestYn) && !YesOrNoValue.YES.getValue().equals(btProductOrderedYn)) {
                    throw new BusinessException(
                            String.valueOf(HttpStatus.NOT_FOUND.value()),
                            ErrorCodes.ERROR_RL7046 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7046, languageId)
                    );
                }
            }
        }
    }

    /*
    Procedure : SAVE_TRANSACTION
     */
	public Map<String, String> saveTransaction(String facilityId, String sectionCode, String workStationNumber, String orderId,
			Long specimenNo, String version, String categoryCode, String categoryNumber, String assignTo,
			String categoryNo, String ndCategoryUsedYn, String ndAutoGenCategoryYn, String specGenYn,
			String orderTypeCode, String user, String languageId, List<TestCodesDTO> testCodes,String sourceCode,String sourceType, SubmitRegistrationRequestDTO registrationRequest)
			throws IOException, InterruptedException, ParseException {
        String vSpecimenGenerateYn;
        String vSpecimenPrintYn;
        String lErrorText;
        String vStat = null;
        String iStat;
        int lCount;
        int lSpecimenNo;
        String lCategoryGeneratedYn;
        String lMessageTxt;
        String lRecordNo;
        String lMatchedYn = null;
        String lErrTxt;
        int xAlertButton;
        String lSpecilityCode;
        String lEntryType;
        String lScanRequiredYn;
        String lAlertRequiredYn;
        String lRemarksRequiredYn;
        String lPatientClass;
        String ndAtLeastOneTestYn = "Y";
        String pBtProductOrderedYn = "N"; //This value will be update in the populate order test procedure
        String ndQueriedYn = YesOrNoValue.NO.getValue(); //This value has been set as "N" in the SAVE_TRANSACTION Procedure.
        int pDuplicateTest = 0; // need to add query in facility
        String pCategoryNo = null; // need // need to add query in facility
        String numberOFSample = null;
        String copy = null;
        String generatedSpecimenNo = null;
        ServPanelDetailsRequestDTO requestDTO = new ServPanelDetailsRequestDTO();
        checkNdAtLeastOneTestYn(orderId, testCodes, categoryCode, version, languageId);
        String specimenGenYnUrl = apiEndpoints.getOrder() + "api/order/generateYn/"
                + facilityId + "/"
                + sectionCode + "/"
                + version;
        HttpResponse<String> specimenGenYnResponse = apiService.makeApiCallForGet(specimenGenYnUrl);
        Map<String, Object> specimenGenYnMap = objectMapper.readValue(specimenGenYnResponse.body(), new TypeReference<>() {});
        String ndSpecimenGenYn = specimenGenYnMap.get("specimenGenerateYn").toString();
        String ndSpecNoNullyn = null;
        String allowDuplicateTestInRegistered = rlSectionCtlRepository.getAllowDuplicateTestInRegistered(facilityId, sectionCode);
        String checkUniqueSpecimenTypeInRegisteredYn = rlSectionCtlRepository.checkUniqueSpecimenTypeInRegisteredYn(facilityId, sectionCode);
        HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndHmcYn = ndHmcYnResponse.body();

        String lSpecNoUniqueInEntPrYnUrl = apiEndpoints.getPatient() + "api/external-patient/specNoUniqueLength";
        HttpResponse<String> lSpecNoUniqueInEntPrYnResponse = apiService.makeApiCallForGet(lSpecNoUniqueInEntPrYnUrl);
        Map<String, String> lSpecnoUniqueInEntprYnMap = objectMapper.readValue(lSpecNoUniqueInEntPrYnResponse.body(), new TypeReference<>() {});
        String ndSpecimenUniqueInEnterYn = lSpecnoUniqueInEntprYnMap.get("specnoUniqueInEntprYn");

        if("N".equals(allowDuplicateTestInRegistered == null ? "N" : allowDuplicateTestInRegistered)){
            //checkValidTests();
        }
        //TODO DELETE_TEST_TEMP
        //deleteTestTemp();
        if(orderId != null){
            //TODO
//            if(!"Y".equals(allowDuplicateTestInRegistered == null ? "N" : allowDuplicateTestInRegistered) && !"Y".equals((pBtProductOrderedYn == null ? "N" : pBtProductOrderedYn))){
//                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL7046+":"+smMessageRepository.getErrorMessageByMessageId("RL7046"));
//            }
        }
        String currentDate = getCurrentDate(registrationRequest.getCurrentTime());
        String functionName = registrationRequest.getCallingForm();
        String userId = registrationRequest.getUser();
        if("N".equals(allowDuplicateTestInRegistered == null ? "N" : allowDuplicateTestInRegistered)){
            if(YesOrNoValue.YES.getValue().equals(ndQueriedYn)) {
                vStat = createRegGroup2(testCodes, String.valueOf(specimenNo), facilityId, sectionCode, languageId, null, userId, functionName, currentDate); //Passing Reflex Type as null
            }
            else{
                vStat = createRegGroup1(testCodes, sectionCode, languageId, null, userId, functionName, currentDate); //Passing Reflex Type as null
            }
            if("Y".equals(vStat == null ? "N" : vStat)){
                if(pDuplicateTest == 0){
                    throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL3096+"- "+smMessageRepository.getErrorMessageByMessageId("RL3096"));
                }
            }
        }
        reflexOrderTest();
        if("Y".equals(checkUniqueSpecimenTypeInRegisteredYn == null ? "N" : checkUniqueSpecimenTypeInRegisteredYn)){
            lMatchedYn = checkSpecimenTypeUnique(registrationRequest);
            if (YesOrNoValue.YES.getValue().equals(lMatchedYn)) {
                for (TestCodesDTO testCode : testCodes) {
                    String testCodeType = testCodeRepository.findSpecimenTypeCodeByTestCode(testCode.getTestCode());
                    if (!testCodeType.equals(registrationRequest.getSpecimenTypeCode())) {
                        lMatchedYn = YesOrNoValue.NO.getValue();
                        break;
                    }
                }
            }
            if(YesOrNoValue.NO.getValue().equals(lMatchedYn)){
                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL7071+"- "+smMessageRepository.getErrorMessageByMessageId("RL7071"));
            }
        }
        //TODO: CHECK_XM_TEST(:XM_TEST_EXISTS_YN)
        String XM_TEST_EXISTS_YN = "N";
        if (XM_TEST_EXISTS_YN == "Y") {
            if (orderId != null) {
                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL3256+"- "+smMessageRepository.getErrorMessageByMessageId("RL3256"));
            }
        }
        if (orderId != null) {
            if (specimenNo == null) {
                ndSpecNoNullyn = "Y";
            } else {
                ndSpecNoNullyn = "N";
            }
        } else {
            ndSpecNoNullyn = "N";
        }
        if(orderId == null && "Y".equals(ndSpecimenGenYn == null ? "N" : ndSpecimenGenYn)){
            if(specimenNo == null){
                if("2.1".equals(version == null ? "4.1" : version) || ("N".equals(ndHmcYn == null ? "N" : ndHmcYn) && "N".equals(ndSpecimenUniqueInEnterYn))){
                    Long newSpecimenNo = genSpecimenSeries(specimenNo, facilityId, facilityId, orderTypeCode, orderId,languageId);
                    generatedSpecimenNo = newSpecimenNo.toString();
                    assignSpecimenOrderGtt(generatedSpecimenNo, "N", orderId, orderTypeCode, facilityId, user, null, sectionCode,languageId);
                }
                else{
                    //genSpecimenSeriesEh(specimenNo, facilityId, facilityId, orderTypeCode, orderId);
                    //assignSpecimenOrderGttEh(specimenNo, "N", orderId, orderTypeCode, facilityId, user, null, sectionCode);
                }
            }
            else{
                if("2.1".equals(version == null ? "4.1" : version) || ("N".equals(ndHmcYn == null ? "N" : ndHmcYn) && "N".equals(ndSpecimenUniqueInEnterYn))){
                    assignSpecimenOrderGtt("0", "Y", orderId, orderTypeCode, facilityId, user, null, sectionCode,languageId);
                }
                else{
                    assignSpecimenOrderGtt("0", "Y", orderId, orderTypeCode, facilityId, user, null, sectionCode,languageId);
                }
            }
        }
        else if(orderId != null && "Y".equals(ndSpecimenGenYn == null ? "N" : ndSpecimenGenYn)){
            if(specimenNo == null){
                if("2.1".equals(version == null ? "4.1" : version) || ("N".equals(ndHmcYn == null ? "N" : ndHmcYn) && "N".equals(ndSpecimenUniqueInEnterYn))){
                    Long newSpecimenNo = genSpecimenSeries(specimenNo, facilityId, facilityId, orderTypeCode, orderId,languageId);
                    generatedSpecimenNo = newSpecimenNo.toString();
                    assignSpecimenOrderGtt(generatedSpecimenNo, "N", orderId, orderTypeCode, facilityId, user, null, sectionCode,languageId);
                }
                else{
                    //genSpecimenSeriesEh(specimenNo);
                    //assignSpecimenOrderGttEh(specimenNo, "N", orderId, orderTypeCode, facilityId, user, null, sectionCode);
                }
            }
            else {
                if("2.1".equals(version == null ? "4.1" : version) || ("N".equals(ndHmcYn == null ? "N" : ndHmcYn) && "N".equals(ndSpecimenUniqueInEnterYn))){
                    assignSpecimenOrderGtt("0", "Y", orderId, orderTypeCode, facilityId, user, null, sectionCode,languageId);
                }
                else{
                    //assignSpecimenOrderGttEh("0", "Y", orderId, orderTypeCode, facilityId, user, null, sectionCode);
                }
            }
        }
        String categoryYear = registrationRequest.getCategoryYear() != null ? registrationRequest.getCategoryYear() : null;
        lCategoryGeneratedYn = "N";
        if("Y".equals(ndCategoryUsedYn == null ? "N" : ndCategoryUsedYn) && "Y".equals(ndAutoGenCategoryYn == null ? "N" : ndAutoGenCategoryYn)){
            if(categoryCode != null && categoryNumber == null){
                categoryNo = instrumentLabelPrintRepository.getCategoryNo() != null ? instrumentLabelPrintRepository.getCategoryNo() : "N";
                if(categoryNo.equals("Y")){
                    categoryNumber = genCategorySeriesMod(categoryCode, categoryNumber, categoryYear, facilityId, languageId, sectionCode);
                    log.debug("Generated Category Number in genCategorySeriesMod: {}", categoryNumber);
                }
                else {
                    categoryNumber = genCategorySeries(categoryCode, categoryNumber, facilityId, languageId, sectionCode);
                    log.debug("Generated Category Number in genCategorySeries: {}", categoryNumber);
                }
                lCategoryGeneratedYn = "Y";
            }
        }
        else if("Y".equals(ndCategoryUsedYn == null ? "N" : ndCategoryUsedYn) && "N".equals(ndAutoGenCategoryYn == null ? "N" : ndAutoGenCategoryYn)){
            if(categoryCode != null && categoryNumber != null) {
                updateNextCategoryNo(categoryNumber, categoryCode,facilityId,sectionCode, languageId);
            }
        }

        checkGttSpecimen(vStat);
        blInterfaceErrorHandler2();            
        String printSpecimenLabelYn = null;
        String printLabelUrl = null;
        Map<String, Object> getSectionFlags = rlSectionCtlRepository.findSectionControlFlags(facilityId, sectionCode);
        if (null != getSectionFlags) {
            printSpecimenLabelYn = getSectionFlags.get("PRINT_LABEL_YN") != null ? String.valueOf(getSectionFlags.get("PRINT_LABEL_YN")) : null;
        }
        String wsNo= workStationNumber;
        if ("Y".equals(ndSpecimenGenYn) && "Y".equals(printSpecimenLabelYn)) {
            // PRINT_SPECIMEN_LABEL
            printLabelUrl=printSpecimenLabel(orderId, ndSpecimenGenYn, categoryCode, sectionCode, languageId, facilityId,
					wsNo, specGenYn, ndQueriedYn, specimenNo != null ? String.valueOf(specimenNo)
							: generatedSpecimenNo, ndSpecNoNullyn, specimenNo != null ? specimenNo.toString() : null, user,sourceCode,sourceType,testCodes);
        }
        String printRequestSlipUrl = null;
        if ("Y".equals(registrationRequest.getPrintRequestSlip())) {
            printRequestSlipUrl = runCNewOnline(wsNo, "RLRREQSP",
                    specimenNo != null ? String.valueOf(specimenNo) : generatedSpecimenNo, facilityId, sectionCode,
                    sourceType, sourceCode, userId, languageId);
        }

        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("generatedSpecimenNo", specimenNo != null ? String.valueOf(specimenNo) : generatedSpecimenNo);
        responseMap.put("categoryNumber", categoryNumber);
        responseMap.put("categoryYear", categoryYear);
        responseMap.put("categoryCode", categoryCode);
        responseMap.put("printRequestSlipUrl", printRequestSlipUrl);
        responseMap.put("printLabelUrl", printLabelUrl);
        return responseMap;
    }
    /**
     * procedure : run_c_new_online
     * Handles the logic for running the c_new_online procedure
     * @param programId
     */
    public String runCNewOnline(String wsNo,String programId, String generatedSpecimenNo, String facilityId, String sectionCode,
            String sourceType, String sourceCode, String userId, String languageId) throws IOException, InterruptedException {
        String url = generateDocumentService.submitToReportServerReqSlip("RLRREQSP", wsNo, facilityId, sectionCode,
                languageId, userId,
                generatedSpecimenNo);
        return url;

    }
    public String getCurrentDate(String currentTime) {
        log.debug("Getting Current Date");
        LocalDateTime dateTime = LocalDateTime.parse(currentTime);
        log.debug("Current DateTime: {}", dateTime);
        LocalDate currentDate = dateTime.toLocalDate();
        log.debug("Current Date: {}", currentDate);
        return currentDate.toString();
    }

    /**
     * Procedure : PRINT_SPECIMEN_LABEL
     * Handles printing of specimen labels based on various conditions
     */
    String printSpecimenLabel(String orderId, String ndSpecimenGenYn, String categoryCode, String sectionCode,
                              String languageId, String facilityId, String wsNo, String ndSpecGenYn, String ndQueriedYn,
                              String newSpecimenNo, String ndSpecNoNullyn, String specimenNo, String userId, String sourceCode, String sourceType, List<TestCodesDTO> testCodes) throws IOException, InterruptedException {
        
        // Get section flags
        String printLabelUrl=null;
        Map<String, Object> sectionFlags = rlSectionCtlRepository.findSectionControlFlags(facilityId, sectionCode);
        String printSpecimenLabelYn = (sectionFlags != null && sectionFlags.get("PRINT_LABEL_YN") != null) ? String.valueOf(sectionFlags.get("PRINT_LABEL_YN")) : null;
    
        // Get category details if needed
        String ndPrintspecCatYn = null;
        if (categoryCode != null) {
            Map<String, Object> catDetails = rlSectionCtlRepository.getCategoryDetailsForCategoryYear(
                categoryCode, sectionCode, languageId, facilityId);
            Object printSpecimenLabelForCategoryYN = catDetails.get("printSpecimenLabelForCategoryYN");
            ndPrintspecCatYn = printSpecimenLabelForCategoryYN != null ? String.valueOf(printSpecimenLabelForCategoryYN) : null;

        }

        // Handle main specimen label printing
        if (shouldPrintMainLabel(orderId, ndSpecimenGenYn, categoryCode, ndPrintspecCatYn, ndSpecNoNullyn, ndSpecGenYn, ndQueriedYn)) {
            String mode = determineRunMode(orderId, ndSpecimenGenYn, ndSpecNoNullyn, ndQueriedYn);
            String testCode = (testCodes != null && !testCodes.isEmpty()) ? testCodes.get(0).getTestCode() : null;
            printLabelUrl = runC("rlrspclb", mode, 0, testCode, facilityId, sectionCode, sourceType, sourceCode, userId, newSpecimenNo, languageId, wsNo);
            return printLabelUrl;
        }


        // Handle additional label printing
        Map<String, String> printFlags = checkPrintLabelsYn(facilityId, wsNo);
        printLabelUrl = handleAdditionalLabels(printFlags, specimenNo, facilityId, ndSpecimenGenYn,
                printSpecimenLabelYn,
                userId, wsNo, sectionCode, languageId, orderId);
        return printLabelUrl;
    }

    boolean shouldPrintMainLabel(String orderId, String ndSpecimenGenYn, String categoryCode,
                                 String ndPrintspecCatYn, String ndSpecNoNullyn, String ndSpecGenYn, String ndQueriedYn) {
        return (orderId != null && "Y".equals(ndSpecimenGenYn)) ||
               (orderId != null && categoryCode != null && "Y".equals(ndPrintspecCatYn)) ||
               ("Y".equals(ndSpecNoNullyn) || ("Y".equals(ndSpecGenYn) && "N".equals(ndQueriedYn)));
    }

    String determineRunMode(String orderId, String ndSpecimenGenYn, String ndSpecNoNullyn, String ndQueriedYn) {
        if (orderId != null && "Y".equals(ndSpecimenGenYn)) {
            return "P";
        }
        return "R";
    }

    String handleAdditionalLabels(Map<String, String> printFlags, String specimenNo, String facilityId,
                                  String ndSpecimenGenYn, String printSpecimenLabelYn, String userId, String wsNo,
                                  String sectionCode, String languageId, String orderId) throws IOException, InterruptedException {
        
        String pRegisterYn = "Y";
        String printLabelUrl = null;
        // Handle aliquot labels
        if ("Y".equals(printFlags.get("aliquotYn")) && "Y".equals(pRegisterYn)) {
            printLabelUrl = printAliquotLabel("A*", 1, ndSpecimenGenYn, printSpecimenLabelYn, userId, facilityId, wsNo, specimenNo, sectionCode, languageId);
        } else {
            Long aliquotCount = instrumentLabelPrintRepository.countTestCodesWithAliquotLabel(specimenNo, facilityId);
            if (aliquotCount > 0 && "Y".equals(pRegisterYn)) {
                printLabelUrl = printAliquotLabel("A*", 1, ndSpecimenGenYn, printSpecimenLabelYn, userId, facilityId, wsNo, specimenNo, sectionCode, languageId);
            }
        }

        // Handle specimen labels
        if ("Y".equals(printFlags.get("specLabelYn")) && "Y".equals(pRegisterYn)) {
            printLabelUrl = printAliquotLabel("A*", 1, ndSpecimenGenYn, printFlags.get("specLabelYn"), orderId, facilityId, wsNo, ndSpecimenGenYn, sectionCode, languageId);
        } else {
            Long slideCount = instrumentLabelPrintRepository.countTestCodesWithSlideLabel(specimenNo, facilityId);
            if (slideCount > 0 && "Y".equals(pRegisterYn)) {
                printLabelUrl = printAliquotLabel("A*", 1, ndSpecimenGenYn, printFlags.get("specLabelYn"), orderId, facilityId, wsNo, ndSpecimenGenYn, sectionCode, languageId);
            }
        }
        return printLabelUrl;
    }

//    private void checkValidTests() {
//        int vCount;
//        int ctr = 0;
//        int currRecNo = 0;
//        int recs = 0;
//        int sCount = 0;
//        int oCount = 0;
//        String mStat;
//        String mFound;
//        String mSpecimenType;
//        String mTableName = "RL_REQUEST_DETAIL";
//        String vOrderedYn;
//        String vOrdLineStatus;
//        String lErrorText;
//        String lSessionId;
//        String lAvlGrpCode;
//        Date lSysDate;
//        //List<String> testCodesLists = rlRequestDetailRepository.findTestCodes("patientId", "specimenNo", "facilityId");
//        //List<String> testsUnderAGroupLists = rlGroupTestDetailRepository.getTestsUnderAGroup("");
//    }

    private void deleteTestTemp(){
        String lValue = null;
        String lValue2 = null;
        String lValue3 = null;
        int lRowCount1 = getGroupRowCount("rg_temp_list");
        for (int i = 0; i < lRowCount1; i++) {
            lValue = getGroupCharCell("rg_temp_list.VALID_YN", i);
            lValue2 = getGroupCharCell("rg_temp_list.TESTCD", i);
            lValue3 = getGroupCharCell("rg_temp_list.INCLUDED_YN", i);
            if(lValue3.equals("N")){
                rlIntervalTestTempRepository.updateTestTempTable("", "");
            }
            if(lValue.equals("N")){
                rlIntervalTestTempRepository.deleteTestTempTable("", "");
            }
        }
    }
    int getGroupRowCount(String value){
        return 0;
    }

    String getGroupCharCell(String value, int count){
        return null;
    }

    /**
     * Retrieves the test code details for a given test code, section code, and language ID.
     *
     * <p>This method queries the repository to fetch details about a test code. If no matching record is found,
     * it returns a new instance of {@code TestCodeLangDTO} to avoid null values.</p>
     *
     * @param testCode    the test code for which details are to be retrieved
     * @param sectionCode the section code associated with the test
     * @param languageId  the language ID for localization of test descriptions
     * @return a {@code TestCodeLangDTO} containing test code details, or an empty instance if not found
     */
    TestCodeLangDTO testCodeDesc(String testCode, String sectionCode, String languageId){
        Optional<TestCodeLangDTO> testCodeDetails = rlTestCodeLangVWRepository.findTestCodeDetails(testCode, sectionCode, languageId);
        return testCodeDetails.orElseGet(TestCodeLangDTO::new);
    }

    /**
     * Creates a record row for the specified record group name and adds columns to it.
     *
     * <p>This method initializes a {@code RecordRow} object, adds two columns ("GTest" and "Test")
     * of type {@code CHAR} with a length of 10, and then calls the {@code groupService}
     * to create a record group with the given name.</p>
     *
     * @param rgName the name of the record group to be created
     */
    void createRecordRowForLOV1(String rgName, String functionName, String userId, String currentDate){
        recordGroupRedisService.createRecordGroup(rgName, functionName, userId, currentDate);
    }

    /**
     * Sets values for a record row and adds it to the specified record group.
     *
     * <p>This method initializes a {@code RecordRow} object, sets values for
     * the columns "GTest" and "Test" using the provided parameters, and then
     * calls the {@code groupService} to add the row to the given record group.</p>
     *
     * @param rgName the name of the record group to which the row will be added
     * @param columnValueOne the value to be set for the "GTest" column
     * @param columnValueTwo the value to be set for the "Test" column
     */
    void setRecordRowForLOV1(String rgName, String functionName, String userId, String currentDate, String columnValueOne, String columnValueTwo){
        Map<String, Object> setRow = new HashMap<>();
        setRow.put("GTest", columnValueOne);
        setRow.put("Test", columnValueTwo);
        recordGroupRedisService.addRowToRecordGroup(rgName, functionName, userId, currentDate, setRow);
    }

    /**
     * Procedure : CREATE_REC_GROUP1
     * Creates a record group and populates it with test codes based on specific conditions.
     *
     * <p>This method processes a list of test codes, checking for reflex tests and group tests,
     * and adds corresponding entries to a record group. If the record group already exists,
     * it is cleared before new records are added. The method also verifies whether duplicate
     * test values exist in the record group.</p>
     *
     * <p>If multiple interval tests are found, a {@code BusinessException} is thrown with an
     * error message.</p>
     *
     * @param testCodes the list of {@code TestCodesDTO} objects containing test code data
     * @param sectionCode the section code associated with the test codes
     * @param languageId the language ID for localization
     * @param reflexType an optional reflex type to determine how reflex tests are handled
     * @return {@code "YES"} if duplicate test values are found in the record group, otherwise {@code "NO"}
     * @throws BusinessException if multiple interval tests are found
     */
    String createRegGroup1(List<TestCodesDTO> testCodes, String sectionCode, String languageId, String reflexType, String userId, String functionName, String currentDate){
        String vStat;
        String rgName = Variables.VAR_LOV1;
        int lCount = 0;
        int lRowCount1;
        String lValue;
        String lValue2;
        String lGroupTestYn;
        int lGttCnt = 0;
        boolean groupDeleted = false;
        boolean groupExists = recordGroupRedisService.groupExists(rgName, functionName, userId, currentDate);
        if(groupExists){
            groupDeleted = recordGroupRedisService.deleteAllRecordRow(rgName, functionName, userId, currentDate);
        }
        createRecordRowForLOV1(rgName, functionName, userId, currentDate);
        for (TestCodesDTO testValue : testCodes) {
            String ndIntervalTestYn = testCodeDesc(testValue.getTestCode(), sectionCode, languageId).getIntervalTestYn();
            if (YesOrNoValue.YES.getValue().equals(ndIntervalTestYn)) {
                lGttCnt++;
            }
            if (reflexType == null) {
                String reflexTestYn = testCodeDesc(testValue.getTestCode(), sectionCode, languageId).getReflexTestYn();
                if (YesOrNoValue.YES.getValue().equals(reflexTestYn)) {
                    List<String> reflexTestCodeByTestCode = rlOrderReflexTestRepository.findReflexTestCodeByTestCode(testValue.getTestCode());
                    for (String reflexText : reflexTestCodeByTestCode) {
                        lGroupTestYn = testCodeRepository.findGroupTestYnByTestCode(reflexText);
                        if (YesOrNoValue.YES.getValue().equals(lGroupTestYn)) {
                            List<String> testsUnderAGroup = rlGroupTestDetailRepository.getTestsUnderAGroup(reflexText);
                            for (String tests : testsUnderAGroup) {
                                lCount++;
                                setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, tests);
                            }
                        } else {
                            lCount++;
                            setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, reflexText);
                        }
                    }
                }
                List<String> testsUnderAGroup = rlGroupTestDetailRepository.getTestsUnderAGroup(testValue.getTestCode());
                for (String tests : testsUnderAGroup) {
                    lCount++;
                    setRecordRowForLOV1(rgName, functionName, userId, currentDate, testValue.getTestCode(), tests);
                }
            } else {
                String reflexTestYn = testCodeDesc(testValue.getTestCode(), sectionCode, languageId).getReflexTestYn();
                if (YesOrNoValue.YES.getValue().equals(reflexTestYn)) {
                    List<String> reflexTestCodeByTestCode = rlOrderReflexTestRepository.findReflexTestCodeByTestCode(testValue.getTestCode());
                    for (String reflexText : reflexTestCodeByTestCode) {
                        lGroupTestYn = testCodeRepository.findGroupTestYnByTestCode(reflexText);
                        if (YesOrNoValue.YES.getValue().equals(lGroupTestYn)) {
                            List<String> testsUnderAGroup = rlGroupTestDetailRepository.getTestsUnderAGroup(reflexText);
                            for (String tests : testsUnderAGroup) {
                                lCount++;
                                setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, tests);
                            }
                        } else {
                            lCount++;
                            setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, reflexText);
                        }
                    }
                }
                lCount++;
                setRecordRowForLOV1(rgName, functionName, userId, currentDate, testValue.getTestCode(), testValue.getTestCode());
            }
        }
        vStat = YesOrNoValue.NO.getValue();
        lRowCount1 = recordGroupRedisService.fetchAllRecordRow(rgName, functionName, userId, currentDate).size();
        for (int i = 0; i < lRowCount1; i++) {
            Map<String, Object> recordRow1 = recordGroupRedisService.fetchRecordRow(rgName, functionName, userId, currentDate, i);
            lValue = recordRow1.get("Test") != null ? recordRow1.get("Test").toString() : null;

            for (int j = i + 1; j < lRowCount1; j++) {
                Map<String, Object> recordRow2 = recordGroupRedisService.fetchRecordRow(rgName, functionName, userId, currentDate, j);
                lValue2 = recordRow2.get("Test") != null ? recordRow2.get("Test").toString() : null;

                if (lValue != null && lValue.equals(lValue2)) {
                    vStat = YesOrNoValue.YES.getValue();
                    break;
                }
            }
            if (YesOrNoValue.YES.getValue().equals(vStat)) {
                break;
            }
        }
        if(lGttCnt > 1){
            String errorMessage = ErrorCodes.ERROR_RL7045 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7045, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        return vStat;
    }

    /**
     * Procedure : CREATE_REC_GROUP2
     * Creates a record group and processes test codes based on reflex conditions and group tests.
     *
     * <p>This method verifies whether a test has already been requested using the specimen number and facility ID.
     * It then processes the test codes, handling reflex tests and group tests accordingly, and adds them to the
     * record group. If the record group already exists, it is cleared before new records are added.</p>
     *
     * <p>The method also checks for duplicate test values in the record group and throws an exception if multiple
     * interval tests are found.</p>
     *
     * @param testCodes   the list of {@code TestCodesDTO} objects containing test code data
     * @param specimenNo  the specimen number used to verify if a test is already requested
     * @param facilityId  the facility ID associated with the test request
     * @param sectionCode the section code related to the test codes
     * @param languageId  the language ID for localization
     * @param reflexType  an optional reflex type to determine reflex test handling
     * @return {@code "YES"} if duplicate test values are found in the record group, otherwise {@code "NO"}
     * @throws BusinessException if multiple interval tests are found
     */
    String createRegGroup2(List<TestCodesDTO> testCodes, String specimenNo, String facilityId, String sectionCode, String languageId, String reflexType, String userId, String functionName, String currentDate){
        String vStat = null;
        String rgName = Variables.VAR_LOV1;
        int lRowCount1;
        String lValue;
        String lValue2;
        String lGroupTestYn;
        int lGttCnt = 0;
        boolean groupDeleted = false;
        boolean groupExists = recordGroupRedisService.groupExists(rgName, functionName, userId, currentDate);
        if(groupExists){
            groupDeleted = recordGroupRedisService.deleteAllRecordRow(rgName, functionName, userId, currentDate);
        }
        createRecordRowForLOV1(rgName, functionName, userId, currentDate);
        int lCount = 0;
        for (TestCodesDTO testValue : testCodes) {
            String lVerifyReflexYn = YesOrNoValue.YES.getValue();
            int lCount1 = rlRequestDetailRepository.getCount(specimenNo, facilityId, testValue.getTestCode());
            if (lCount1 > 0) {
                lVerifyReflexYn = YesOrNoValue.NO.getValue();
            }
            String ndIntervalTestYn = testCodeDesc(testValue.getTestCode(), sectionCode, languageId).getIntervalTestYn();
            if (YesOrNoValue.YES.getValue().equals(ndIntervalTestYn)) {
                lGttCnt++;
            }
            if (reflexType == null) {
                String reflexTestYn = testCodeDesc(testValue.getTestCode(), sectionCode, languageId).getReflexTestYn();
                if (YesOrNoValue.YES.getValue().equals(reflexTestYn) && YesOrNoValue.YES.getValue().equals(lVerifyReflexYn)) {
                    List<String> reflexTestCodeByTestCode = rlOrderReflexTestRepository.findReflexTestCodeByTestCode(testValue.getTestCode());
                    for (String reflexText : reflexTestCodeByTestCode) {
                        lGroupTestYn = testCodeRepository.findGroupTestYnByTestCode(reflexText);
                        if (YesOrNoValue.YES.getValue().equals(lGroupTestYn)) {
                            List<String> testsUnderAGroup = rlGroupTestDetailRepository.getTestsUnderAGroup(reflexText);
                            for (String tests : testsUnderAGroup) {
                                lCount++;
                                setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, tests);
                            }
                        } else {
                            lCount++;
                            setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, reflexText);
                        }
                    }
                }
                List<String> testsUnderAGroup = rlGroupTestDetailRepository.getTestsUnderAGroup(testValue.getTestCode());
                for (String tests : testsUnderAGroup) {
                    lCount++;
                    setRecordRowForLOV1(rgName, functionName, userId, currentDate, testValue.getTestCode(), tests);
                }
            } else {
                String reflexTestYn = testCodeDesc(testValue.getTestCode(), sectionCode, languageId).getReflexTestYn();
                if (YesOrNoValue.YES.getValue().equals(reflexTestYn) && YesOrNoValue.YES.getValue().equals(lVerifyReflexYn)) {
                    List<String> reflexTestCodeByTestCode = rlOrderReflexTestRepository.findReflexTestCodeByTestCode(testValue.getTestCode());
                    for (String reflexText : reflexTestCodeByTestCode) {
                        lGroupTestYn = testCodeRepository.findGroupTestYnByTestCode(reflexText);
                        if (YesOrNoValue.YES.getValue().equals(lGroupTestYn)) {
                            List<String> testsUnderAGroup = rlGroupTestDetailRepository.getTestsUnderAGroup(reflexText);
                            for (String tests : testsUnderAGroup) {
                                lCount++;
                                setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, tests);
                            }
                        } else {
                            lCount++;
                            setRecordRowForLOV1(rgName, functionName, userId, currentDate, reflexText, reflexText);
                        }
                    }
                }
                lCount++;
                setRecordRowForLOV1(rgName, functionName, userId, currentDate, testValue.getTestCode(), testValue.getTestCode());
            }
            vStat = YesOrNoValue.NO.getValue();
            lRowCount1 = recordGroupRedisService.fetchAllRecordRow(rgName, functionName, userId, currentDate).size();
            for (int i = 0; i < lRowCount1; i++) {
                Map<String, Object> recordRow1 = recordGroupRedisService.fetchRecordRow(rgName, functionName, userId, currentDate, i);
                if (recordRow1 == null) {
                    continue;
                }
                lValue = recordRow1.get("Test") != null ? recordRow1.get("Test").toString() : null;
                lCount = i + 1;
                for (int j = lCount; j < lRowCount1; j++) {
                    Map<String, Object> recordRow2 = recordGroupRedisService.fetchRecordRow(rgName, functionName, userId, currentDate, j);
                    if (recordRow2 == null) {
                        continue;
                    }
                    lValue2 = recordRow2.get("Test") != null ? recordRow2.get("Test").toString() : null;
                    if (lValue != null && lValue.equals(lValue2)) {
                        vStat = YesOrNoValue.YES.getValue();
                        break;
                    }
                }
                if (YesOrNoValue.YES.getValue().equals(vStat)) {
                    break;
                }
            }
        }
        if(lGttCnt > 1){
            String errorMessage = ErrorCodes.ERROR_RL7045 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7045, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        return vStat;
    }

    void reflexOrderTest(){


    }

    private String checkSpecimenTypeUnique(SubmitRegistrationRequestDTO submitRegistrationRequestDTO){
        int lCount;
        int lTotalCount=0;
        String lMatchedYn;
        int lSpecTypeExists;
        int lSPecTypeExists1=0;
        String date=String.valueOf(helperService.getCurrentDate());
        String user=  submitRegistrationRequestDTO.getUser();
        List<Object[]> C3 = rlRequestDetailRepository.findRequestDetails(submitRegistrationRequestDTO.getSpecimenNo(), submitRegistrationRequestDTO.getOperatingFacilityId());
        recordGroupRedisService.createRecordGroup("validate_spec_type_rg", "Registration", user, date);
        for (Object[] row : C3) {
            Map<String, Object> data = Map.of(
                    "specimenNo", String.valueOf(row[0]),
                    "testCode", row[1],
                    "specType", "!",
                    "groupTestYn", row[2]
            );
            recordGroupRedisService.addRowToRecordGroup("validate_spec_type_rg", "Registration", user, date, data);
        }
            lCount=0;
            lTotalCount=recordGroupRedisService.countRecordGroup("validate_spec_type_rg","Registration",user,date);
            lMatchedYn = "Y";

            if(submitRegistrationRequestDTO.getSpecimenTypeCode()!=null){
                for (int m = 0; m < lTotalCount; m++) {
                    Map<String, Object> val1= recordGroupRedisService.fetchRecordRow("validate_spec_type_rg", "Registration",user,date,m);
                    lSpecTypeExists = 0;
                    List<Object[]> C1 = testCodeRepository.findTestCodesAndSpecimenTypes(helperService.safeCastObjectToString(val1.get("testCode")));
                    for (Object[] row2 : C1) {
                        lSpecTypeExists=1;
                                if(row2[1].equals(submitRegistrationRequestDTO.getSpecimenTypeCode())){
                                    lCount+=1;
                                }
                                if(lCount>0){
                                    break;
                                }
                    }
                    if(lCount==0&&lSpecTypeExists==1){
                        lMatchedYn="N";
                        break;
                    }
                    lCount=0;
                }
                lCount=0;
            }
            else{
                for (int i = 1; i <= lTotalCount; i++) {
                    Map<String, Object> val1= recordGroupRedisService.fetchRecordRow("validate_spec_type_rg", "Registration",user,date,i);
                    for(int j=i+1;j<=lTotalCount;j++){
                        Map<String, Object> val2= recordGroupRedisService.fetchRecordRow("validate_spec_type_rg", "Registration",user,date,j);
                        lSpecTypeExists=0;
                        List<Object[]> C1 = testCodeRepository.findTestCodesAndSpecimenTypes(helperService.safeCastObjectToString(val1.get("testCode")));
                        for (Object[] row1 : C1){
                            lSpecTypeExists=1;
                            lSPecTypeExists1=0;
                            List<Object[]> C2 = testCodeRepository.findTestCodesAndSpecimenTypesCode(helperService.safeCastObjectToString(val2.get("testCode")));
                            for(Object[] row2:C2){
                                lSPecTypeExists1=1;
                                if(row1[1].equals(row2[1])){
                                    lCount+=1;
                                }
                            }
                            if(lCount>0){
                                break;
                            }
                            lCount=0;
                        }
                        if(lCount==0&&lSpecTypeExists==1&&lSPecTypeExists1==1){
                            lMatchedYn="N";
                            break;
                        }
                    }
                }
            }
        return lMatchedYn;
    }

    /**
     * Generates a modified category number based on facility, section, reset interval, and year.
     * It considers the next available category number, reset interval rules (e.g., daily reset),
     * and ensures that the generated category number is not a duplicate. If it is, a
     * {@link BusinessException} is thrown.
     * procedure name : GEN_CATEGORY_MOD
     * @param categoryCode    the category code
     * @param categoryNumber  the starting category number (may be overridden)
     * @param categoryYear    the year part of the category series
     * @param facilityId      the facility identifier
     * @param languageId      the language identifier for error messages
     * @param sectionCode     the section code
     * @return the generated unique category number
     * @throws BusinessException if a duplicate category number exists
     */
    @Transactional
    String genCategorySeriesMod(String categoryCode, String categoryNumber, String categoryYear, String facilityId, String languageId, String sectionCode) {
        log.debug("Start: genCategorySeriesMod - categoryCode={}, categoryNumber={}, categoryYear={}, facilityId={}, sectionCode={}, languageId={}",
                categoryCode, categoryNumber, categoryYear, facilityId, sectionCode, languageId);

        Long lCnt;
        Integer vLengthCategory;
        boolean dupValue = false;

        CategoryCodeInfoDTO categoryCodeInfoForUpdate =
                categoryCodeLangVwRepository.findCategoryCodeInfoForUpdate(facilityId, languageId, categoryCode, sectionCode);

        Long nextCategoryNumber = categoryCodeInfoForUpdate.getNextCategoryNumber();
        Long defaultCategoryNumber = categoryCodeInfoForUpdate.getDefaultCategoryNumber();
        String resetNumInterval = categoryCodeInfoForUpdate.getResetNumInterval();

        log.debug("Fetched CategoryCodeInfo: nextCategoryNumber={}, defaultCategoryNumber={}, resetNumInterval={}",
                nextCategoryNumber, defaultCategoryNumber, resetNumInterval);

        if (nextCategoryNumber != null) {
            categoryNumber = String.valueOf(nextCategoryNumber);
        } else if (defaultCategoryNumber != null && nextCategoryNumber == null) {
            categoryNumber = String.valueOf(defaultCategoryNumber);
            nextCategoryNumber = defaultCategoryNumber;
        }

        if (resetNumInterval != null) {
            LocalDate today = LocalDate.now();
            DateTimeFormatter mmyyFormatter = DateTimeFormatter.ofPattern("MMyy");
            DateTimeFormatter yyFormatter = DateTimeFormatter.ofPattern("yy");
            DateTimeFormatter ddFormatter = DateTimeFormatter.ofPattern("dd");
            String todayMMYY = today.format(mmyyFormatter);
            String todayYY = today.format(yyFormatter);
            String todayDD = today.format(ddFormatter);
            lCnt = categoryCodeLangVwRepository.countCategoryRequests(categoryCode, resetNumInterval, todayMMYY, todayYY, todayDD);
            if(lCnt != 0){
                if(nextCategoryNumber != null){
                    vLengthCategory =  categoryNumber.length();
                    if(vLengthCategory < 4 || vLengthCategory == 0 || vLengthCategory == null){
                        categoryNumber = String.format("%04d", Integer.parseInt(categoryNumber));
                    }
                    if ("DD".equals(resetNumInterval)) {
                        String dayOfMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
                        categoryNumber = dayOfMonth + categoryNumber;
                    } else {
                        categoryNumber = categoryNumber;
                    }
                    if (categoryNumber != null && categoryNumber.length() >= 2) {
                        int startIndex = 2;
                        int endIndex = Math.min(categoryNumber.length(), startIndex + 15);
                        nextCategoryNumber = Long.valueOf(categoryNumber.substring(startIndex, endIndex));
                    }
                }
                else if (defaultCategoryNumber != null && categoryNumber == null){
                    vLengthCategory =  categoryNumber.length();
                    if(vLengthCategory < 4 || vLengthCategory == 0 || vLengthCategory == null){
                        categoryNumber = String.format("%04d", Integer.parseInt(categoryNumber));
                    }
                    if ("DD".equals(resetNumInterval)) {
                        String dayOfMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
                        categoryNumber = dayOfMonth + categoryNumber;
                    } else {
                        categoryNumber = categoryNumber;
                    }
                    if (categoryNumber != null && categoryNumber.length() >= 2) {
                        int startIndex = 2;
                        int endIndex = Math.min(categoryNumber.length(), startIndex + 15);
                        nextCategoryNumber = Long.valueOf(categoryNumber.substring(startIndex, endIndex));
                    }
                }
            }
            else {
                if ("DD".equals(resetNumInterval)) {
                    String dayOfMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
                    categoryNumber = dayOfMonth + "0001";
                } else {
                    categoryNumber = "0001";
                }
                if (categoryNumber != null && categoryNumber.length() >= 2) {
                    int startIndex = 2;
                    int endIndex = Math.min(categoryNumber.length(), startIndex + 15);
                    nextCategoryNumber = Long.valueOf(categoryNumber.substring(startIndex, endIndex));
                }
            }
        }
        if(categoryNumber != null){
            lCnt = rlRequestHeaderRepository.countByCategoryAndFacility(categoryNumber, categoryYear, categoryCode, facilityId);
            log.debug("Duplicate check count: {}", lCnt);

            if (lCnt == 0) {
                updateNextCategoryNo(String.valueOf(nextCategoryNumber), categoryCode, facilityId, sectionCode, languageId);
                log.info("Updated next category number: {}", nextCategoryNumber);
            } else {
                dupValue = true;
            }
        }

        if (dupValue) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_009160, languageId);
            log.error("Duplicate category number found: {}", categoryNumber);
            throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_009160 + ": " + errorMessage
            );
        }

        log.debug("End: genCategorySeriesMod - Final categoryNumber={}", categoryNumber);
        return categoryNumber;
    }


    /**
     * Generates the next category series number based on the current category settings and reset rules.
     * <p>
     * This method retrieves category metadata such as the next number to use, default values, and reset interval.
     * It conditionally formats and constructs the next category number based on whether the series should reset,
     * and then updates the stored next number in the database.
     * </p>
     * procedure: gen_category_series
     * @param categoryCode the category code identifier
     * @param categoryNumber the current category number (may be null or outdated)
     * @param facilityId the facility ID in which the category is being generated
     * @param languageId the language ID for error localization
     * @param sectionCode the section code for contextual category management
     * @return the generated category series number
     */
    @Transactional
    String genCategorySeries(String categoryCode, String categoryNumber, String facilityId, String languageId, String sectionCode) {
        log.debug("Start: genCategorySeries - categoryCode={}, categoryNumber={}, facilityId={}, sectionCode={}, languageId={}",
                categoryCode, categoryNumber, facilityId, sectionCode, languageId);

        Long lCnt = null;
        Integer vLengthCategory = null;
        Long defaultCategoryNo;
        Long nextCategoryNo = 0L;
        String resetNumInterval = null;
        String vCategoryNumber = categoryNumber;

        List<Object[]> results = testCodeRepository.findCategoryInfoForUpdate(facilityId, categoryCode, sectionCode);
        if (results != null && !results.isEmpty()) {
            Object[] result = results.get(0);
            log.debug("Category info fetched: {}", Arrays.toString(result));

            nextCategoryNo = result[0] != null ? Long.parseLong(String.valueOf(result[0])) : 0;
            defaultCategoryNo = result[1] != null ? Long.parseLong(String.valueOf(result[1])) : 0;
            resetNumInterval = (String) result[2];

            if (nextCategoryNo != null && nextCategoryNo != 0) {
                vCategoryNumber = String.valueOf(nextCategoryNo);
            } else if (defaultCategoryNo != null) {
                vCategoryNumber = String.valueOf(defaultCategoryNo);
                nextCategoryNo = defaultCategoryNo;
            }

            log.debug("Resolved vCategoryNumber={}, nextCategoryNo={}, resetNumInterval={}", vCategoryNumber, nextCategoryNo, resetNumInterval);

            if (resetNumInterval != null) {
                lCnt = testCodeRepository.countRequestHeaderWithReset(categoryCode, resetNumInterval, facilityId);
                log.debug("Count of matching request headers for reset interval: {}", lCnt);
                if (lCnt != 0) {
                    // continue with series
                    if (nextCategoryNo != null) {
                        vLengthCategory = vCategoryNumber.length();
                        if (vLengthCategory < 4 || vLengthCategory == 0 || vLengthCategory == null) {
                            vCategoryNumber = String.format("%04d", Integer.parseInt(vCategoryNumber));
                        }
                        String day = String.format("%02d", java.time.LocalDate.now().getDayOfMonth());
                        vCategoryNumber = day + vCategoryNumber;
                        nextCategoryNo = Long.valueOf(vCategoryNumber.substring(2, Math.min(vCategoryNumber.length(), 17)));
                    } else if (defaultCategoryNo != null && nextCategoryNo == null) {
                        vLengthCategory = vCategoryNumber.length();
                        if (vLengthCategory < 4 || vLengthCategory == 0 || vLengthCategory == null) {
                            vCategoryNumber = String.format("%04d", Integer.parseInt(vCategoryNumber));
                        }
                        String day = String.format("%02d", java.time.LocalDate.now().getDayOfMonth());
                        vCategoryNumber = day + vCategoryNumber;
                        nextCategoryNo = Long.valueOf(vCategoryNumber.substring(2, Math.min(vCategoryNumber.length(), 17)));
                    }
                } else {
                    // Reset the series
                    String day = String.format("%02d", java.time.LocalDate.now().getDayOfMonth());
                    vCategoryNumber = day + "0001";
                    nextCategoryNo = Long.valueOf(vCategoryNumber.substring(2, Math.min(vCategoryNumber.length(), 17)));
                    log.debug("Series reset. New vCategoryNumber={}, nextCategoryNo={}", vCategoryNumber, nextCategoryNo);
                }
            }

            updateNextCategoryNo(String.valueOf(nextCategoryNo), categoryCode, facilityId, sectionCode, languageId);
            log.info("Next category number updated in DB: {}", nextCategoryNo);
        } else {
            log.warn("No category info found for categoryCode={}, facilityId={}, sectionCode={}", categoryCode, facilityId, sectionCode);
        }

        log.debug("End: genCategorySeries - Final vCategoryNumber={}", vCategoryNumber);
        return vCategoryNumber;
    }


    /**
     * Updates the next category number for a given category code in the system.
     * <p>
     * This method attempts to increment the provided category number and update the corresponding
     * record in the database. If a lock conflict or database access issue occurs, it throws a
     * {@link BusinessException} with an appropriate error message and code.
     * </p>
     * procedure: UPDATE_NEXT_CATEGORY_NO
     * @param categoryNumber the current category number as a String
     * @param categoryCode   the code representing the category
     * @param facilityId     the facility identifier
     * @param sectionCode    the section code associated with the category
     * @param languageId     the language identifier for localized error messages
     * @throws BusinessException if a database error or lock issue occurs
     */
    void updateNextCategoryNo(String categoryNumber, String categoryCode, String facilityId, String sectionCode, String languageId) {
        log.debug("updateNextCategoryNo: categoryNumber={}, categoryCode={}, facilityId={}, sectionCode={}, languageId={}", categoryNumber, categoryCode, facilityId, sectionCode, languageId);
        long l_category_no = 0L;
        String lChar = null;
        try {
            l_category_no = Long.parseLong(categoryNumber) + 1;
            log.debug("Parsed and incremented category number: {}", l_category_no);

            lChar = rlCategoryCodeRepository.lockCategoryCode(facilityId, categoryCode, sectionCode);
            log.debug("Lock acquired on category code: {}", lChar);

            rlCategoryCodeRepository.updateNextCategoryNumber(l_category_no, facilityId, categoryCode, sectionCode);
            log.info("Successfully updated next category number to {} for categoryCode={}, facilityId={}, sectionCode={}",
                    l_category_no, categoryCode, facilityId, sectionCode);

        } catch (DataAccessException e) {
            // Handle database access exceptions
            if (e.getCause() instanceof SQLException) {
                SQLException sqlEx = (SQLException) e.getCause();
                if (sqlEx.getErrorCode() == -54) { // Lock error code
                    // Log lock error
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0128, languageId);
                    log.warn("Lock conflict detected (Error -54): {}", errorMessage);
                    throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                    ErrorCodes.ERROR_SY0128 + "- " + errorMessage);
                }
            }
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId);
            log.error("Unhandled DataAccessException: {}", errorMessage);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                ErrorCodes.ERROR_SY0127 + "- " + errorMessage);
        }
    }

    private void checkGttSpecimen(String vStat){

    }

//    private void updateNextSpecimenNo(String specimenNo){
//
//    }
//
//    private void updateNextSpecimenNoEh(String specimenNo){
//
//    }

    void blInterfaceErrorHandler2() {

    }

    /* PROCEUDRE NAME : BL_INTERFACE_ERROR_HANDLER */
    public Map<String, Object> blInterfaceErrorHandler(ServPanelDetailsRequestDTO requestDTO) {
        String errorCode = null;
        String errorText = null;
        Map<String, Object> returnMap = new HashMap<>();
        Map<String, Object> result = getServPanelDetails(requestDTO);
        errorCode = result != null ? (String) result.get("errorLevel") : null;
        errorText = result != null ? (String) result.get(ERROR_TEXT) : null;
        String preApprovalYN = result != null ? (String) result.get("preApprovalYN") : null;
        String sysMessageId = result != null ? (String) result.get(SYS_MESSAGE_ID) : null;
        String lMessageText = errorText;
        String lErrorCode = errorCode;
        if (errorCode != null) {
            handleBusinessErrors(errorCode, errorText, sysMessageId, requestDTO, lErrorCode,lMessageText);
            if ("Y".equals(preApprovalYN)) {
                String errorMessage = ErrorCodes.ERROR_RL7154 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7154,
                    requestDTO.getLanguageId());
                returnMap.put("YN_ConfirmAlert", errorMessage);
                return returnMap;
            }
            if (ERROR_BL0633.equals(sysMessageId)) {
                String errorMessage = ErrorCodes.ERROR_BL0633 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_BL0633,
                    requestDTO.getLanguageId());
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
            } else {
                String errorMessage = ErrorCodes.ERROR_BL0633 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_BL0633,
                    requestDTO.getLanguageId());
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
            }
        }
        returnMap.put("lMessageText", lMessageText);
        returnMap.put("sysMessageId", sysMessageId);
        return returnMap;
    }

	void handleBusinessErrors(String errorCode, String errorText, String sysMessageId,
                              ServPanelDetailsRequestDTO requestDTO, String lErrorCode, String lMessageText) {
		if ("10".equals(errorCode) || "20".equals(errorCode) && errorText != null) {
			if ("10".equals(lErrorCode)) {
				throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), lMessageText);
			} else {
				throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), lMessageText);
			}
		}
	}

	public Map<String, Object> getServPanelDetails(ServPanelDetailsRequestDTO requestDTO) {
        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate)
            .withCatalogName("BL_PROC_FOR_EXT_SERVICE_MP") // Package name
            .withProcedureName("GET_SERV_PANEL_DTLS") // Procedure name
            .withoutProcedureColumnMetaDataAccess() // Prevent auto-detection errors
            .declareParameters(
                // IN parameters - match the exact procedure signature
                new SqlParameter("P_FACILITY_ID", Types.VARCHAR),
                new SqlParameter("P_MODULE_ID", Types.VARCHAR),
                new SqlParameter("P_KEY", Types.VARCHAR),
                new SqlParameter("P_KEY_LINE_NO", Types.NUMERIC),
                new SqlParameter("P_EPISODE_TYPE", Types.VARCHAR),
                new SqlParameter("P_PATIENT_ID", Types.VARCHAR),
                new SqlParameter("P_EPISODE_ID", Types.NUMERIC),
                new SqlParameter("P_VISIT_ID", Types.NUMERIC),
                new SqlParameter("P_ENCOUNTER_ID", Types.NUMERIC),
                new SqlParameter("P_ACCT_SEQ_NO", Types.NUMERIC),
                new SqlParameter("P_SERVICE_DATE", Types.DATE),
                new SqlParameter("P_ITEM_CODE", Types.VARCHAR),
                new SqlParameter("P_SERV_PANEL_IND", Types.VARCHAR),
                new SqlParameter("P_SERV_PANEL_CODE", Types.VARCHAR),
                new SqlParameter("P_SERV_QTY", Types.NUMERIC),
                new SqlParameter("P_CHARGE_BASED_AMT", Types.NUMERIC),
                new SqlParameter("P_PRACT_STAFF_IND", Types.VARCHAR),
                new SqlParameter("P_PRACT_STAFF_ID", Types.VARCHAR),
                // OUT parameters
                new SqlOutParameter("P_STR", Types.VARCHAR),
                new SqlOutParameter("P_CHARGE_BASED_YN", Types.VARCHAR),
                new SqlOutParameter("P_TOT_AMT", Types.NUMERIC),
                new SqlOutParameter("P_PAT_PAYABLE_AMT", Types.NUMERIC),
                new SqlOutParameter("P_EXCL_INCL_IND", Types.VARCHAR),
                new SqlOutParameter("P_PREAPP_YN", Types.VARCHAR),
                // IN parameters that come after some OUT parameters
                new SqlParameter("P_EXCL_INCL_ACTION_IND", Types.VARCHAR),
                new SqlParameter("P_ACTION_REASON_CODE", Types.VARCHAR),
                // More OUT parameters
                new SqlOutParameter("P_PAT_PAID_AMT", Types.NUMERIC),
                new SqlOutParameter("P_CHARGED_YN", Types.VARCHAR),
                new SqlOutParameter("P_PAT_BILLED_YN", Types.VARCHAR),
                // Final IN parameter
                new SqlParameter("P_LANGUAGE_ID", Types.VARCHAR),
                // Final OUT parameters
                new SqlOutParameter("P_ERROR_LEVEL", Types.VARCHAR),
                new SqlOutParameter("P_SYS_MESSAGE_ID", Types.VARCHAR),
                new SqlOutParameter("P_ERROR_TEXT", Types.VARCHAR)
            );

        // Prepare input parameters as a Map - match the exact procedure signature
        Map<String, Object> inParams = new HashMap<>();
        inParams.put("P_FACILITY_ID", requestDTO.getFacilityId());
        inParams.put("P_MODULE_ID", requestDTO.getModuleId());
        inParams.put("P_KEY", requestDTO.getKey()); // SPECIMEN_NO
        inParams.put("P_KEY_LINE_NO", requestDTO.getKeyLineNo()); // LINE_NO
        inParams.put("P_EPISODE_TYPE", requestDTO.getEpisodeType());
        inParams.put("P_PATIENT_ID", requestDTO.getPatientId());
        inParams.put("P_EPISODE_ID", requestDTO.getEpisodeId());
        inParams.put("P_VISIT_ID", requestDTO.getVisitId());
        inParams.put("P_ENCOUNTER_ID", requestDTO.getEncounterId());
        inParams.put("P_ACCT_SEQ_NO", requestDTO.getAcctSeqNo());
        inParams.put("P_SERVICE_DATE", requestDTO.getServiceDate() != null ? new java.sql.Date(
            requestDTO.getServiceDate().getTime()) : null);
        inParams.put("P_ITEM_CODE", requestDTO.getItemCode()); // V_CATALOG_CODE
        inParams.put("P_SERV_PANEL_IND", requestDTO.getServPanelInd());
        inParams.put("P_SERV_PANEL_CODE", requestDTO.getServPanelCode()); // V_BLNG_SRVC_CODE
        inParams.put("P_SERV_QTY",
            requestDTO.getServQty() != null ? requestDTO.getServQty() : 1); // Default to 1
        inParams.put("P_CHARGE_BASED_AMT", requestDTO.getChargeBasedAmt());
        inParams.put("P_PRACT_STAFF_IND",
            requestDTO.getPractStaffInd() != null ? requestDTO.getPractStaffInd()
                : "P"); // Default to 'P'
        inParams.put("P_PRACT_STAFF_ID", requestDTO.getPractStaffId()); // CONSULTANT_CODE
        inParams.put("P_EXCL_INCL_ACTION_IND", requestDTO.getExclInclActionInd());
        inParams.put("P_ACTION_REASON_CODE", requestDTO.getActionReasonCode());
        inParams.put("P_LANGUAGE_ID", requestDTO.getLanguageId());

        try {
            // Execute stored procedure
            Map<String, Object> outParams = jdbcCall.execute(inParams);

            // Extract output parameters
            Map<String, Object> response = new HashMap<>();
            response.put("str", outParams.get("P_STR"));
            response.put("chargeBasedYN", outParams.get("P_CHARGE_BASED_YN"));
            response.put("totalAmount", outParams.get("P_TOT_AMT"));
            response.put("patientPayableAmount", outParams.get("P_PAT_PAYABLE_AMT"));
            response.put("exclInclIndicator", outParams.get("P_EXCL_INCL_IND"));
            response.put("preApprovalYN", outParams.get("P_PREAPP_YN"));
            response.put("patientPaidAmount", outParams.get("P_PAT_PAID_AMT"));
            response.put("chargedYN", outParams.get("P_CHARGED_YN"));
            response.put("patientBilledYN", outParams.get("P_PAT_BILLED_YN"));
            response.put("errorLevel", outParams.get("P_ERROR_LEVEL"));
            response.put(SYS_MESSAGE_ID, outParams.get("P_SYS_MESSAGE_ID"));
            response.put(ERROR_TEXT, outParams.get("P_ERROR_TEXT"));

            return response;
        } catch (Exception e) {
            log.error("Error calling GET_SERV_PANEL_DTLS procedure: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put(ERROR_TEXT, "Error calling stored procedure: " + e.getMessage());
            errorResponse.put(SYS_MESSAGE_ID, "ERROR");
            return errorResponse;
        }
    }

//    private void printSpecimenLabel() {
//
//    }
//
//    private void insertAnatomyDtls() {
//
//    }
//
//    private void insertRlAssignUsers(String pOperation) {
//    }
//
//    private void rlCheckBarScanSetup(String functionId, String lPatientClass, String lScanRequiredYn, String lAlertRequiredYn, String lRemarksRequiredYn){
//
//    }
//
//    private void insertOrDrugInteraction() {
//    }
//
//    private void insertDrugInteraction() {
//    }
//
//    private void printPreviousResult() {
//    }

    /**
     * procedure used : RLORDUPD.check_order_status_code
     * Checks the order status code for a given status type.
     * @param vStatusType The status type for which the status code is being checked.
     *                    This parameter determines which order status code will be fetched.
     * @return A Map with two key-value pairs:
     *         - "statusCode": The status code for the given status type (or null if not found).
     *         - "validYn": A flag indicating the validity of the status code. "Y" if valid, "N" otherwise.
     *
     * @throws NullPointerException if any of the values in the repository response are unexpectedly null.
     * @throws IllegalArgumentException if the input status type is invalid or null.
     */
    public Map<String, String> checkOrderStatusCode(String vStatusType) {
        if(vStatusType == null || vStatusType.trim().isEmpty()){
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "order status type cannot be null or empty");
        }
        String vValidYn;
        String vStatusCode = null;
        List<Object[]> objects = orOrderLineRepository.checkOrderStatusCode(vStatusType);
        log.debug("Fetched {} objects from checkOrderStatusCode for vStatusType: {}", objects.size(), vStatusType);
        if (!objects.isEmpty()) {
            Object[] values = objects.get(0);
            vStatusCode = values[0].toString();
            vValidYn = values[1].toString();
        } else {
            vValidYn = "N";
        }
        if (vStatusCode == null) {
            vValidYn = "N";
        }
        String statusCode = vStatusCode;
        String validYn = vValidYn;
        log.info("Final vValidYn value: {}", vValidYn);
        return new HashMap<>(){{
            put("statusCode", statusCode);
            put("validYn", validYn);
        }};

    }

    /**
     * procedure used : RLORDUPD.UPDATE_ORDER_STATUS_REQ
     * Updates the order status and handles associated specimen collection details.
     *
     * @param orderId           The unique identifier for the order to be updated.
     * @param orderTypeCode     The type of the order (e.g., "X" for a specific order type).
     * @param mordStatus        The new status to be applied to the order.
     * @param specCollnDatetime The datetime when the specimen collection should occur, used to update the `SPECIMEN_COLLECT_DATE_TIME` field.
     * @param user              The identifier of the user performing the update.
     * @throws InvalidInputException if the order with the specified `orderId` and `orderTypeCode` is not found.
     * @throws Exception             if there is an error during the database update process.
     * @implNote This method performs the order status update using the repository method `updateOrderStatus`
     * and updates specimen collection details using the repository method `updateSpecimenCollection`.
     */
    public void updateOrderStatusReq(String orderId, String orderTypeCode, String mordStatus, String workStationNumber, LocalDateTime specCollnDatetime, String user) {
      
    	String machineName = workStationNumber;
    	if (orderId == null || orderId.trim().isEmpty()) {
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Order ID cannot be null or empty");
        }

        if (orderTypeCode == null || orderTypeCode.trim().isEmpty()) {
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Order Type Code cannot be null or empty");
        }

        OrOrder order = orOrderRepository.findByOrderIdAndOrderTypeCode(orderId, orderTypeCode)
                .orElseThrow(() -> new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Order not found"));

        orOrderRepository.updateOrderStatus(orderId, orderTypeCode, mordStatus, user, machineName);

        List<OrOrderLineLb> orderLineLBList = orOrderLineLBRepository.findByOrderId(orderId);

        for (OrOrderLineLb line : orderLineLBList) {
            if (YesOrNoValue.YES.getValue().equals(line.getCollReqd()) && (YesOrNoValue.YES.getValue().equals(line.getSpecimenCollect()) || line.getSpecimenCollectDateTime() == null)) {
                // Update specimen collection date and flag
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Variables.DATE_FORMAT);
                String formattedDate = specCollnDatetime.format(formatter);
                orOrderLineLBRepository.updateSpecimenCollection(orderId, formattedDate);
            }
        }

        if (Defaultvalues.CONT_ORDER_IND.equals(order.getContOrderInd())) {
            updateParentChildOrder(orderId, orderTypeCode, order.getContOrderInd(), order.getParentOrderId(), null, null);
        }
    }

    // procedure used : RLORDUPD.upd_order_line_parent_child_h
    public void updateParentChildOrder(String orderId, String orderTypeCode, String contOrderInd, String parentOrderId, String cancelReason, String status) {
        // TODO : Implement the logic for updating parent/child order in another repository or service
    }


    public String getErrorMessageByErrorCode(String errorCode, String languageId) {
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

    @Override
    public List<Map<String, String>> getPreviousDateForPatient(String patientId,
                                                               String specimenNo,
                                                               String facilityId,
                                                               String sectionCode,
                                                               LocalDateTime specRegdDateTime){
        List<Map<String, String>> previousDatesList = new ArrayList<>();
        List<RequestHeader> previousDates = rlRequestHeaderRepository.findPreviousResults(patientId, Long.valueOf(specimenNo), facilityId, sectionCode, specRegdDateTime);
        previousDates.forEach(values -> {
            Map<String, String> valuesMap = new HashMap<>();
            valuesMap.put(values.getSpecimenNo().toString(), convertDateFormat(values.getSpecRegdDateTime()));
            previousDatesList.add(valuesMap);
        });
        return previousDatesList;
    }

    private String convertDateFormat(LocalDateTime specimenRegisteredDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTimeFormat.dateTimeFormat);
        return specimenRegisteredDate.format(formatter);
    }

    @Override
    public Map<String, String> getSpecimenDetailsForResultEntry(Long specimenNo){
        RequestHeader bySpecimenNo = rlRequestHeaderRepository.findBySpecimenNo(specimenNo);
        Map<String, String> specimenDetails = new HashMap<>();
        specimenDetails.put("patientId", bySpecimenNo.getPatientId());
        specimenDetails.put("facilityId", bySpecimenNo.getOperatingFacilityId());
        specimenDetails.put("sectionCode", bySpecimenNo.getSectionCode());
        specimenDetails.put("specimenRegisteredTime", convertDateFormatWithSeconds(bySpecimenNo.getSpecRegdDateTime()));
        return specimenDetails;
    }

    String convertDateFormatWithSeconds(LocalDateTime specimenRegisteredDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTimeFormat.dateTimeFormatWithSeconds);
        return specimenRegisteredDate.format(formatter);
    }

    /**
     * Retrieves the request detail status based on the provided parameters.
     * Procedure: GET_REQUEST_DETAIL_STATUS
     * @param specimenNo The specimen number for the request.
     * @param patientId The patient ID associated with the request.
     * @param testCode The test code associated with the request.
     * @param facilityId The facility ID associated with the request.
     * @return A map containing the status (vStat) and test attribute for order.
     * @throws ResourceNotFoundException If no values are found for the provided parameters.
     */
    @Override
    public Map<String, String> getRequestDetailStatus(String specimenNo, String patientId, String testCode, String facilityId){
        log.debug("Fetching request detail status for SpecimenNo: {}, PatientId: {}, TestCode: {}, FacilityId: {}", specimenNo, patientId, testCode, facilityId);
        String vStat = null;
        String testAttributeForOrder = null;
        List<Object[]> requestDetailStatus = rlRequestDetailRepository.requestDetailStatus(specimenNo, patientId, testCode, facilityId);
        for(Object[] value : requestDetailStatus){
            vStat = value[0].toString();
            testAttributeForOrder =  value[1].toString();
        }
        if(vStat == null && testAttributeForOrder == null){
            log.error("Failed to retrieve values for SpecimenNo: {}, PatientId: {}, TestCode: {}, FacilityId: {}", specimenNo, patientId, testCode, facilityId);
            throw new ResourceNotFoundException(
                    String.valueOf(HttpStatus.NOT_FOUND.value()),
                    "Failed to get values for SpecimenNo: " + specimenNo +
                            ", PatientId: " + patientId +
                            ", TestCode: " + testCode +
                            ", and FacilityId: " + facilityId
            );
        }
        log.debug("Successfully retrieved request detail status for SpecimenNo: {}, PatientId: {}, TestCode: {}", specimenNo, patientId, testCode);
        Map<String, String> requestDetailStatusMap = new HashMap<>();
        requestDetailStatusMap.put("resStat", vStat);
        requestDetailStatusMap.put("testAttributeForOrder", testAttributeForOrder);
        return requestDetailStatusMap;
    }

    public void validateAndCompareDates(String specRegdDateTime, String specRecdDateTime, String languageId) throws DateTimeParseException{
    	
        final String DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
        log.info("Date time format: {}, Formatter: {}, Input specRegdDateTime: {}, Input specRecdDateTime: {}", 
                DATE_TIME_FORMAT, formatter, specRegdDateTime, specRecdDateTime);

        LocalDateTime regdDateTime = LocalDateTime.parse(specRegdDateTime, formatter);
        LocalDateTime recdDateTime = LocalDateTime.parse(specRecdDateTime, formatter);
        log.info("Parsed regdDateTime: {}, Parsed recdDateTime: {}", regdDateTime, recdDateTime);
        LocalDateTime currentDateTime = testCodeRepository.getServerDate();
        log.info("currentTime: {}", currentDateTime);
        String formattedDateTime = currentDateTime.format(formatter);
        LocalDateTime currentTime = LocalDateTime.parse(formattedDateTime, formatter);
        log.info("currentTime: {}, regdDateTime: {}, recdDateTime: {}",
                currentTime, regdDateTime.isAfter(currentTime), recdDateTime.isBefore(regdDateTime));

        // Check if registration date is after current date
        if (regdDateTime.isAfter(currentTime)) {
            log.error("Registration date {} is after current date {}", regdDateTime, currentTime);
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    formatErrorMessage(ErrorCodes.ERROR_RL1040, languageId));
        }

        // Check if registration date is before received date
        if (regdDateTime.isBefore(recdDateTime)) {
            log.error("Received date {} is before registration date {}", recdDateTime, regdDateTime); 
            throw new BusinessException(
                    HttpStatus.NOT_FOUND.toString(),
                    formatErrorMessage(ErrorCodes.ERROR_RL1066, languageId)
            );
        }
    }

    @Override
    public void validatespecRecDates(String specRecdDateTime, String specColltdDateTime, String languageId) {
        final String DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm";
        DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
        log.info("Starting validation for Specimen Received Date: {} and Collected Date: {}", specRecdDateTime, specColltdDateTime);
        LocalDateTime receivedDateTime = LocalDateTime.parse(specRecdDateTime, DATE_TIME_FORMATTER);
        LocalDateTime collectedDateTime = LocalDateTime.parse(specColltdDateTime, DATE_TIME_FORMATTER);
        LocalDateTime currentDateTime = testCodeRepository.getServerDate();
        log.debug("Parsed Received DateTime: {}", receivedDateTime);
        log.debug("Parsed Collected DateTime: {}", collectedDateTime);
        log.debug("Current Server DateTime: {}", currentDateTime);
        if (receivedDateTime.isAfter(currentDateTime)) {
            log.error("Received DateTime {} is after Current Server DateTime {}", receivedDateTime, currentDateTime);
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    formatErrorMessage(ErrorCodes.ERROR_RL1040, languageId));
        }

        if (receivedDateTime.isBefore(collectedDateTime)) {
            log.error("Received DateTime {} is before Collected DateTime {}", receivedDateTime, collectedDateTime);
            throw new BusinessException(
                HttpStatus.NOT_FOUND.toString(),
                    formatErrorMessage(ErrorCodes.ERROR_RL1065,languageId)
            );
        }
        log.info("Validation passed for Received and Collected Dates.");
    }

    private String formatErrorMessage(String errorCode, String languageId) {
        String errorMessage = getErrorMessageByErrorCode(errorCode, languageId);
        return String.format("%s- %s", errorCode, errorMessage);
    }

    public void validateTestCodes(List<TestCodesDTO> testCodes,String languageId) {
        Set<String> uniqueTestCodes = new HashSet<>();

        for (TestCodesDTO testCode : testCodes) {
            int countGroupTest = rlGroupTestDetailRepository.countByGroupTestCode(testCode.getTestCode());

            if (countGroupTest > 0) {
                List<String> internalTestCodes = rlGroupTestDetailRepository.findVGroupTestCode(testCode.getTestCode());

                for (String internalTestCode : internalTestCodes) {
                    if (uniqueTestCodes.contains(internalTestCode)) {
                        throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                                ErrorCodes.ERROR_RL3096+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3096,languageId));
                    }
                }
                uniqueTestCodes.addAll(internalTestCodes);

            } else {
                if (uniqueTestCodes.contains(testCode.getTestCode())) {
                    throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                            ErrorCodes.ERROR_RL3096+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3096,languageId));
                }
                uniqueTestCodes.add(testCode.getTestCode());
            }
        }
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
     * Trigger: WHEN-VALIDATE-ITEM
     */
        /**
     * Trigger: WHEN-VALIDATE-ITEM
     */
    public void whenValidateItemSourceCode(String sourceCode, String specimenNo, String sourceType, String episodeType, String facilityId, String version, String lRegForExtSrc, String languageId) {
        validateSourceCode(sourceCode, languageId);
        
        RequestHeader specimenDetails = getSpecimenDetails(specimenNo, facilityId);
        String donorSpecimenYn = getDonorSpecimenStatus(specimenDetails);
        String patientId = getPatientId(specimenDetails);

        if (isExternalSource(sourceType, episodeType)) {
            handleExternalSource(sourceCode, facilityId, episodeType, languageId, donorSpecimenYn, patientId, version, lRegForExtSrc);
        } else {
            handleInternalSource(sourceCode, sourceType, episodeType, facilityId, languageId);
        }
    }

    private void validateSourceCode(String sourceCode, String languageId) {
        if (StringUtils.isBlank(sourceCode)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_009150 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
        }
    }

    private RequestHeader getSpecimenDetails(String specimenNo, String facilityId) {
        return rlRequestHeaderRepository.findSpecimenDetails(Long.parseLong(specimenNo), facilityId);
    }

    private String getDonorSpecimenStatus(RequestHeader specimenDetails) {
        return specimenDetails != null ? specimenDetails.getDonorSpecimen() : null;
    }

    private String getPatientId(RequestHeader specimenDetails) {
        return specimenDetails != null ? specimenDetails.getPatientId() : null;
    }

    private boolean isExternalSource(String sourceType, String episodeType) {
        return "E".equals(sourceType) || "H".equals(episodeType);
    }

    private void handleExternalSource(String sourceCode, String facilityId, String episodeType, String languageId, 
            String donorSpecimenYn, String patientId, String version, String lRegForExtSrc) {
        Map<String, String> referral = getReferral(sourceCode, facilityId, episodeType, languageId);
        validateReferralStatus(referral, languageId);
        validateSourcePrefix(referral,languageId);
        
        Map<String, String> blInterfaceStatus = checkBlInterfaceInstalled(facilityId);
        if (isBlInterfaceEnabled(blInterfaceStatus)) {
            handleBlInterfaceEnabled(sourceCode, episodeType, referral, version, lRegForExtSrc, languageId);
        }
        
        if (shouldValidateRfFin(blInterfaceStatus, donorSpecimenYn, episodeType)) {
            validateRfFinDetails(patientId, episodeType, referral, languageId);
        }
    }

    void validateReferralStatus(Map<String, String> referral, String languageId) {
        String mrStat = referral.get(MRSTAT);
        if ("S".equals(mrStat)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL1006 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1006, languageId));
        }
    }

    void validateSourcePrefix(Map<String, String> referral, String languageId) {
        String ndSourcePrefix = referral.get("V_SOURCE_PREFIX");
        if (!ndSourcePrefix.equals(ndSourcePrefix)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL3201 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3201, languageId));
        }
    }

    boolean isBlInterfaceEnabled(Map<String, String> blInterfaceStatus) {
        return blInterfaceStatus != null && 
               "Y".equals(blInterfaceStatus.get("P_BL_INTERFACED")) && 
               "Y".equals(blInterfaceStatus.get("P_BL_INSTALLED"));
    }

    void handleBlInterfaceEnabled(String sourceCode, String episodeType, Map<String, String> referral,
                                  String version, String lRegForExtSrc, String languageId) {
        if ("R".equals(episodeType)) {
            handleReferralEpisode(sourceCode, referral, version, lRegForExtSrc, languageId);
        }
    }

    void handleReferralEpisode(String sourceCode, Map<String, String> referral,
                               String version, String lRegForExtSrc, String languageId) {
        Map<String, String> blReferral = getBlReferralDetails(sourceCode);
        if (blReferral != null) {
            validateBlReferralDetails(blReferral, referral, version, lRegForExtSrc, languageId);
        }
    }

    void validateBlReferralDetails(Map<String, String> blReferral, Map<String, String> referral,
                                   String version, String lRegForExtSrc, String languageId) {
        String errorCode = blReferral.get("ErrorCode");
        String errorText = blReferral.get("ErrorText");
        String changeMode = blReferral.get("ChangeMode");
        String blIndicator = referral.get("blIndicator");

        if ("10".equals(errorCode) && errorText != null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    errorText + "- " + getErrorMessageByErrorCode(errorText, languageId));
        }

        if ("X".equals(changeMode)) {
            validateChangeMode(blIndicator, version, lRegForExtSrc, languageId);
        }
    }

    void validateChangeMode(String blIndicator, String version, String lRegForExtSrc, String languageId) {
        String indicator = blIndicator == null ? "!" : blIndicator;
        if ("BD".equals(indicator) || "BT".equals(indicator)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7113 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7113, languageId));
        }

        if ("2.1".equals(version != null ? version : "4.1") && "N".equals(lRegForExtSrc)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                    ErrorCodes.ERROR_RL7090 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7090, languageId));
        }
    }

    boolean shouldValidateRfFin(Map<String, String> blInterfaceStatus, String donorSpecimenYn,
                                String episodeType) {
        return isBlInterfaceEnabled(blInterfaceStatus) && 
               "N".equals(donorSpecimenYn == null ? "N" : donorSpecimenYn) &&
               ("H".equals(episodeType) || "R".equals(episodeType));
    }

    void validateRfFinDetails(String patientId, String episodeType, Map<String, String> referral,
                              String languageId) {
        String lPatientId = getLPatientId(patientId, episodeType, referral);
        Map<String, Object> rfFinDetails = getRfFinDetails(lPatientId, languageId);
        
        if (rfFinDetails != null) {
            validateRfFinResponse(rfFinDetails, languageId);
        }
    }

    String getLPatientId(String patientId, String episodeType, Map<String, String> referral) {
        if ("H".equals(episodeType)) {
            return patientId;
        } else if ("R".equals(episodeType) && "B".equals(referral.get("ChangeMode"))) {
            return referral.get("LinkedPatientID");
        }
        return null;
    }

    void validateRfFinResponse(Map<String, Object> rfFinDetails, String languageId) {
        String pMessageId = (String) rfFinDetails.get("sysMessageId");
        String pErrorCode = (String) rfFinDetails.get(ERROR_CODE);
        String pErrorText = (String) rfFinDetails.get(ERROR_TEXT);

        if (pMessageId != null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), 
                getErrorMessageByErrorCode(pMessageId, languageId));
        }

        if ("10".equals(pErrorCode) && pErrorText != null) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), 
                getErrorMessageByErrorCode(pErrorText, languageId));
        }
    }

    private void handleInternalSource(String sourceCode, String sourceType, String episodeType, 
            String facilityId, String languageId) {
        Map<String, Object> sourceDetails = getSourceDesc(sourceCode, sourceType, episodeType, facilityId, languageId);
        if (sourceDetails != null) {
            String vStat = (String) sourceDetails.get("STATUS");
            if ("S".equals(vStat)) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), 
                    getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1006, languageId));
            }
        }
    }

    /**
     * Procedures : GET_RF_FIN_DTLS
     * @param patientId patient id of the patient
     * @return map values
     */
    Map<String, Object> getRfFinDetails(String patientId, String languageId) {
        String procedureCall = "{call GET_RF_FIN_DTLS(?, ?, ?, ?)}";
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
            response.put(ERROR_CODE, callableStatement.getString(2));
            String sysMessageId = callableStatement.getString(3);
            response.put("sysMessageId", callableStatement.getString(3));
            response.put(ERROR_TEXT, callableStatement.getString(4));

            if (sysMessageId != null && !sysMessageId.isEmpty()) {
                String errorMessage = sysMessageId + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_BL1103, languageId);
                response.put("errorMessage", errorMessage);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
            }
            return response;
        });
    }
    public Map<String,String> getBlReferralDetails(String sourceCode) {
        Map<String,String> result=new HashMap<>();
        Map<String, Object> getPostMode = rlReportsRepository.getPostModeAndLinkedPatId(sourceCode);
        String postMode = null;
        String errorText = null;
        String linkPadId = null;
        String errorCode = null;
        String blingGroupId = null;
        String blingClassCode = null;
        String customerCode = null;
        String blIndicator = null;
        if (null != getPostMode) {
            postMode = (String) getPostMode.get("CHARGE_POSTING_MODE");
            linkPadId = (String) getPostMode.get("LinkedPatientID");
            blingGroupId = (String) getPostMode.get("BlingGroupId");
            blingClassCode = (String) getPostMode.get("BlingClassCode");
            customerCode = (String) getPostMode.get("customerCode");
        }
        if ("B".equals(postMode) && null == linkPadId) {
            errorCode = "10";
            errorText = "RL7110";
        }
        if ("A".equals(postMode) && (null == blingGroupId || null == blingClassCode || null == customerCode)) {
            errorCode="10";
            errorText="RL7111";
        }
        if (null != getPostMode && getPostMode.isEmpty()) {
            if ("BD".equals(blIndicator == null ? "!" : blIndicator) ||
                    "BT".equals(blIndicator == null ? "!" : blIndicator)) {
                postMode = "X";
            } else {
                errorCode = "10";
                errorText = "RL7112";
            }
        }
        result.put("ErrorCode",errorCode);
        result.put("ErrorText",errorText);
        result.put("ChangeMode",postMode);
        result.put("LinkedPatientID",linkPadId);
        return result;
    }
    /**
     * Procedure: BL_INTERFACE_CHECK_INSTALL
     * @param facilityId Enter facility id
     * @return interface and installed
     */
    public Map<String, String> checkBlInterfaceInstalled(String facilityId) {
        Map<String, String> result = new HashMap<>();
        String pBlInterfaced = null;
        String optionalModules = getOperationalModules(facilityId);
        boolean isBlInstalled = isSubstringPresent(optionalModules, "BL|");
        String pBlInstalled = isBlInstalled ? "Y" : "N";
        if ("Y".equals(pBlInstalled)) {
            pBlInterfaced = "N";
            Map<String, Object> getPblInterface = rlReportsRepository.getPBLInterfaced(facilityId);
            if (null != getPblInterface) {
                pBlInterfaced = getPblInterface.get("BL_INTERFACE_YN").toString();
            }
        }
        result.put("P_BL_INSTALLED", pBlInstalled);
        result.put("P_BL_INTERFACED", pBlInterfaced);
        return result;
    }

    public static boolean isSubstringPresent(String inputString, String substring) {
        return inputString != null && inputString.indexOf(substring) > -1;
    }

    /**
     * Procedure: GET_SOURCE_DESC
     * @param sourceCode
     * @param sourceType
     * @param episodeType
     * @param facilityId
     * @param languageId
     * @return
     */
    public Map<String, Object> getSourceDesc(String sourceCode, String sourceType, String episodeType, String facilityId, String languageId) {
        Map<String, Object> result = getSourceDescriptionByType(sourceCode, sourceType, episodeType, facilityId, languageId);
        validateResult(result, languageId);
        return result;
    }

    Map<String, Object> getSourceDescriptionByType(String sourceCode, String sourceType, String episodeType, String facilityId, String languageId) {
        if ("E".equals(sourceType)) {
            return getExternalSourceDescription(sourceCode, episodeType, facilityId, languageId);
        }
        
        return getInternalSourceDescription(sourceCode, sourceType, facilityId, languageId);
    }

    private Map<String, Object> getExternalSourceDescription(String sourceCode, String episodeType, String facilityId, String languageId) {
        Map<String, Object> result;
        if ("H".equals(episodeType)) {
            result = testCodeRepository.getDescAndStatus(sourceCode, facilityId, languageId);
            if (!result.isEmpty()) {
                result = testCodeRepository.getDescAndReferralAndStatus(sourceCode, languageId);
            }
        } else {
            result = testCodeRepository.getDescAndReferralPrefixAndStatus(sourceCode, languageId);
        }
        return result;
    }

    private Map<String, Object> getInternalSourceDescription(String sourceCode, String sourceType, String facilityId, String languageId) {
        if ("C".equals(sourceType)) {
            return testCodeRepository.getClinicalCodeAndStatus(facilityId, sourceCode, languageId);
        }
        
        if ("W".equals(sourceType)) {
            return testCodeRepository.getNursingUnitCodeAndDept(facilityId, sourceCode, languageId);
        }
        
        return new HashMap<>();
    }

    private void validateResult(Map<String, Object> result, String languageId) {
        if (result.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId));
        }
    }
    /**
     * Gets operational modules.
     * DB PROCEDURE NAME : get_operational_modules
     *
     * @param facilityId
     * @return string value
     */
    public String getOperationalModules(String facilityId) {
        return operationalModulesRepository.getOperationalModulesProcedure(facilityId);
    }
    /**
     * Procedure: GET_REFERRAL
     * @param sourceCode
     * @param facilityId
     * @param episodeType
     * @param languageId
     * @return
     */
    Map<String, String> getReferral(String sourceCode, String facilityId, String episodeType, String languageId) {
        Map<String, String> res = new HashMap<>();
        Map<String, Object> result = new HashMap<>();
        if ("H".equals(episodeType)) {
            result = testCodeRepository.getDescAndStatus(sourceCode, facilityId, languageId);
        } else if ("R".equals(episodeType)) {
            result = testCodeRepository.getDescAndReferralPrefixAndStatus(episodeType, languageId);
        }
        if (result.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005, languageId));
        } else {
            if ("H".equals(episodeType)) {
                result = testCodeRepository.getDescAndReferralAndStatus(sourceCode, languageId);
                res.put(MRSTAT, (String) result.get("STATUS"));
                res.put("DESC", (String) result.get("LONG_DESC"));
                res.put("V_SOURCE_PREFIX",(String) result.get("REFERRAL_PREFIX"));
            }
        }
        return res;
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
    HttpResponse<String> getConsultDesc(String consultantCode, String sourceCode, String episodeType, String facilityId, String languageId)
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


    //WHEN_VALIDATE_ITEM
    void whenValidateItem(Integer noOfSlides, String languageId){
        if(noOfSlides != null && noOfSlides < 0){
            String errorMessage = ErrorCodes.ERROR_RL3090  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3090, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
    }/*


    /**
    * Procedure: check_gtt_spec_entered
     * 
     */
	Map<String, String> checkGettSpecEntered(SubmitRegistrationRequestDTO submitRegistrationRequestDTO,
                                             String ndIntervalTest) {
		Map<String, String> res = new HashMap<>();
		String vStat = "Y";
		String lErrorText = null;
		String intervalTestEnteredYn;
        String intertestCode= null;
		List<TestCodesDTO> getTestCode = submitRegistrationRequestDTO.getTestCode();
		String orderId = submitRegistrationRequestDTO.getOrderId();
		String specimenNo = submitRegistrationRequestDTO.getSpecimenNo();
		String facilityId = submitRegistrationRequestDTO.getOperatingFacilityId();
		String includeSuspendTest = Variables.VAR_Y;
		for (TestCodesDTO test : getTestCode) {
			String testCode = test.getTestCode();
			if (null != orderId) {
				intervalTestEnteredYn = ndIntervalTest;
			} else {
				intervalTestEnteredYn = "Y";
			}
            Map<String, String> intervalTests = checkForIntervalTests(testCode);
            if (!"Y".equals(intervalTestEnteredYn)) {
				if ("Y".equals(intervalTests.get("vStat"))) {
                    intertestCode= intervalTests.get("testCode").toString();
					lErrorText = "RL7109";
					vStat = "N";
					break;
				}
			}
			if ("N".equals(includeSuspendTest)) {
				if ("Y".equals(intervalTestEnteredYn)) {
					if ("Y".equals(intervalTests.get("vStat"))) {
						rlIntervalTestSpecimenRepository.updateCancelledYN(Long.parseLong(specimenNo), facilityId);
					}
				}
			}
		}
		res.put("lErrorText", lErrorText);
		res.put("VSTAT", vStat);
        res.put("testCode",intertestCode );
		return res;
	}
	/**
	 * procedure: CHECK_FOR_INTERVAL_TESTS
	 */
	public Map<String,String> checkForIntervalTests(String testCode) {
        Map<String,String> result = new HashMap<>();
        result.put("vStat","N");
        String groupTest=null;
        String intervalTest=null;
        Map<String, Object> getIntervalTest = testCodeRepository.findGroupTestAndIntervalTestYn(testCode);
        if (null != getIntervalTest) {
            Object groupTestObj = getIntervalTest.get(GROUP_TEST_YN);
            groupTest = groupTestObj != null ? groupTestObj.toString() : null;

            Object intervalTestObj = getIntervalTest.get("interval_test_yn");
            intervalTest = intervalTestObj != null ? intervalTestObj.toString() : null;
        }
        if ("N".equals(groupTest)) {
			if ("Y".equals(intervalTest)) {
                result.put("vStat","Y");
                result.put("testCode", testCode);
			}
		} else {
			Long lCount = testCodeRepository.getCountOfTestCode(testCode);
			if (lCount > 0) {
                result.put("testCode", testCode);
                result.put("vStat","Y");
			}
		}
		return result;
	}
	void displayCustomAlert(String errorCode, String button, String message, String testCodes, String languageId) {

        String errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
        errorMessage = errorMessage != null ? errorCode +"- "+ errorMessage.replace("%1",testCodes) : null;
        throw new BusinessException((HttpStatus.NOT_FOUND.toString()), errorMessage);
	}

    void displayAlertBox(String errorCode, String button, String message, String languageId) {
        throw new BusinessException(errorCode, errorCode + "- " + smMessageViewRepository.getErrorMessage(errorCode, languageId));
    }
	/**
	 * procedure: GET_COLL_LABEL_GEN_RULE
	 * 
	 */
    Map<String, Object> getCollLabelGenRule(String orderId, Long specimenNo, String facilityId) {
		Map<String, Object> ans = new HashMap<>();
		String genRule = null;
		genRule = orOrderLineLBRepository.getGenRuleByOrderId(orderId);
		Long count = rlIntervalTestSpecimenRepository.getCountOfIntervalTest(specimenNo, facilityId);
		ans.put("V_GEN_RULE", genRule);
		ans.put("V_INT_CNT", count);
		return ans;
	}

    /**
     * Procedure: APP_VALIDATE_DATE
     * Validates a date string and returns both the formatted date and any error
     * message
     * 
     * @param dateStr    The date string to validate
     * @param languageId The language ID for locale
     * @return Map containing CHANGE_DATE (formatted date) and PERROR (error message
     *         if any)
     */
    public Map<String, Object> isValidDateFormat(String dateStr, String languageId) {
        Map<String, Object> result = new HashMap<>();
        try {
            SimpleDateFormat sdf;
            if ("th".equalsIgnoreCase(languageId)) {
                sdf = new SimpleDateFormat(DATEFORMAT, new Locale("th", "TH"));
            } else {
                sdf = new SimpleDateFormat(DATEFORMAT);
            }
            sdf.setLenient(false); // Strict parsing
            Date date = sdf.parse(dateStr);
            result.put(CHANGE_DATE, sdf.format(date));
            result.put(PERROR, null);
        } catch (Exception e) {
            result.put(CHANGE_DATE, null);
            result.put(PERROR, e.getMessage());
        }
        return result;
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
     * Validates the numeric result for a given test code.
     * <p>
     *     Trigger : WHEN-VALIDATE-ITEM : DETAILBLK -> NUMERIC_RESULT
     * This method ensures that if a non-digital result exists, the numeric result must also be present and correctly formatted.
     * If the numeric result is missing or contains invalid numeric data, appropriate errors are thrown.
     * </p>
     *
     * @param testCodesDTOS   The test code for which the validation is performed.
     * @param languageId The language ID used for retrieving localized error messages.
     * @throws BusinessException If the numeric result is missing or invalid.
     */
    public void validateNumericResult(List<TestCodesDTO> testCodesDTOS, String sectionCode, String languageId) {
        for (TestCodesDTO dto : testCodesDTOS) {
            String testCode = dto.getTestCode();
            String numericResult = dto.getNumericResult();

            Optional<RLTestCodeLangVW> testCodeData = rlTestCodeLangVWRepository
                    .findByTestCodeAndSectionCodeAndLanguageId(testCode, sectionCode, languageId);

            String ndResultText = testCodeData.map(RLTestCodeLangVW::getPromptResultYn).orElse(null);

            if (ndResultText != null && !"N".equalsIgnoreCase(ndResultText) && (numericResult == null || numericResult.isEmpty())) {
                throw new BusinessException(
                        ErrorCodes.ERROR_RL1071,
                        ErrorCodes.ERROR_RL1071 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1071, languageId)
                );
            }

            if (numericResult != null && !numericResult.isEmpty()) {
                validateAndConvertNumericValue(numericResult, languageId);
            }
        }
    }

    /**
     * Validates and converts the given numeric result.
     *
     * @param value      The numeric result to validate.
     * @param languageId The language ID for fetching error messages.
     * @return The converted BigDecimal numeric value.
     * @throws BusinessException If the value is not a valid numeric format.
     */
    private BigDecimal validateAndConvertNumericValue(String value, String languageId) {

        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCodes.ERROR_RL1093,
                    ErrorCodes.ERROR_RL1093 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1093, languageId));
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

            String ndLocAccessType =  getLocationAccessType(facilityId, sectionCode, userId);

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

    private void handleVStatErrors(String vStat, String languageId) {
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

    @Override
    public Map<String, String> checkPromtResultAndDateStatus(String testCode, String languageId,
                                                             String numericResult) {
        Map<String, String> returnMap = new HashMap<>();
        String promptResultYn = null;
        String processDateYn = null;
        // Validate if numericResult is actually a number
        if (!numericResult.matches("\\d+")) {
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL1093 + "- " + smMessageViewRepository.getErrorMessage(
                            ErrorCodes.ERROR_RL1093, languageId));
        }
        // Fetch TestCode entity based on condition
        if (testCode != null) {
            TestCode checkResultDetails = testCodeRepository.findByPromptResultYnAndProcessDateYn(
                    testCode);
            if (checkResultDetails != null) {
                promptResultYn = checkResultDetails.getPromptResultYn();
                processDateYn = checkResultDetails.getProcessDateYn();
            }
            if (YesOrNoValue.YES.getValue().equals(promptResultYn)) {
                returnMap.put(PROMPT_RESULT, ENABLE);
            } else {
                returnMap.put(PROMPT_RESULT, DISABLE);
            }
            if (YesOrNoValue.YES.getValue().equals(processDateYn)) {
                returnMap.put(PROCESS_DATE, ENABLE);
            } else {
                returnMap.put(PROCESS_DATE, DISABLE);
            }
        }
        return returnMap;
    }
    
    /**
     * procedure : PRINT_ALIQUOT_LABEL
     * This method prints aliquot labels based on the given parameters
     * 
     * @param testCode The test code for which the aliquot label is printed
     * @param noOfLabels The number of aliquot labels to print
     * @param ndSpecimenGenYn Indicates if specimen generation is enabled
     * @param printSpecLabelAlwaysYn Indicates if the specimen label should be printed always
     * @param userId The user ID for the print operation
     */

    String printAliquotLabel(String testCode, Integer noOfLabels, String ndSpecimenGenYn,
                             String printSpecLabelAlwaysYn, String userId, String facilityId, String wsNo, String specimenNo,
                             String sectionCode, String languageId) throws IOException, InterruptedException {
        String printerType = null;
        String printLabelUrl = null;
        String lToPrintSlide = null;
        String lModuleId = null;
        int lCount = 0;
        String machineName = null;
        Integer ndAlquotLabelCnt = 0;
        String ndBtBdIndicator = null;
        if (ndAlquotLabelCnt > 0) {
            printerType = "3";
            if ("Y".equals(ndSpecimenGenYn) || "Y".equals(printSpecLabelAlwaysYn)) {
                printerType = instrumentLabelPrintRepository.findPrinterType("RLRALILB");
                log.info("printerType: {}", printerType);
            }
            String[] commandParams = {
                    "RLRALILB", // Program name
                    userId, // User ID
                    facilityId, // Facility ID
                    specimenNo.toString(), // Specimen number
                    sectionCode, // Section code
                    noOfLabels.toString(), // Number of labels
                    printerType, // Printer type
                    wsNo != null ? wsNo : "0", // Workstation number
                    testCode // Test code
            };
            List<Object[]> facilityParameters = instrumentLabelPrintRepository.findFacilityParameters(facilityId);
            String labelPrintForegroundYn = facilityParameters != null && !facilityParameters.isEmpty()
                    ? (String) facilityParameters.get(0)[0]
                    : "N";
            if ("Y".equals(labelPrintForegroundYn))    {
                ProcessBuilder processBuilder = new ProcessBuilder(commandParams);
                log.info("processBuilder: {}", processBuilder);
            }
            else {
                lToPrintSlide = Variables.VAR_Y;
                lModuleId = "RL";
                if ("BD".equals(ndBtBdIndicator == null ? "!" : ndBtBdIndicator)) {
                    lModuleId = "BD";
                } else {
                    lModuleId = "RL";
                }
                Map<String, String> result = rlReportsRepository.findPrintYnAndReportExecInd(lModuleId,"RLRALILB");
                String printYn = result != null ? result.get("printYn") : "Y";
                String reportExecInd = result != null ? result.get("reportExecInd") : "PC";
                if ("Y".equals(printYn) && "PC".equals(reportExecInd)) {
                    if ("PC".equals(reportExecInd)) {
                        if (null == machineName) {
                            machineName = wsNo;
                        }
                        SyReportGenerateRequest syReportGenerateRequest = new SyReportGenerateRequest();
                        syReportGenerateRequest.setId(new SyReportGenerateRequestId("RLRALILB", 0L));
                        syReportGenerateRequest.setOperatingFacilityId(facilityId);
                        syReportGenerateRequest.setUserId(userId);
                        syReportGenerateRequest.setMachineName(machineName);
                        syReportGenerateRequest.setWsNo(wsNo);
                        syReportGenerateRequest.setRequestDate(new Date());
                        syReportGenerateRequest.setUrgentIndicator("U");
                        syReportGenerateRequest.setCmdLineArg(commandParams.toString());
                        syReportGenerateRequest.setPgmType("C");
                        syReportGenerateRequestRepository.save(syReportGenerateRequest);

                    } else if ("RC".equals(reportExecInd)) {
                        log.debug("submitToReportServer: {}", "RLRALILB");
                    	printLabelUrl = generateDocumentService.submitToReportServer("RLRALILB", ndAlquotLabelCnt,
                        		lModuleId,testCode, wsNo, facilityId, sectionCode, printYn, reportExecInd, userId, specimenNo,languageId);
                    } else if ("RS".equals(reportExecInd)) {
                        log.info("submitToReportServer: {}", "RLRALILB");
                    	printLabelUrl = generateDocumentService.submitToReportServer("RLRALILB", ndAlquotLabelCnt,
                                lModuleId,
                                testCode, wsNo, facilityId, sectionCode, printYn, reportExecInd, userId, specimenNo,
                                languageId);
                    }
                }
            }
        }
        return printLabelUrl;
    }
    
    /**
     * procedure: RUN_C
     * This method runs a C program with the given parameters
     * 
     * @param programName The name of the program to run
     * @param lType The type of label to print
     * @param noReprintLabels The number of reprint labels
     * @param testCode The test code
     * @param facilityId The facility ID
     * @param sectionCode The section code
     * @param sourceType The source type
     * @param sourceCode The source code
     * @param userId The user ID
     * @param specimenNo The specimen number
     * @param languageId The language ID
     * @return The result of the program execution
     */
    @Override
    public String runC(String programName, String lType, Integer noReprintLabels, String testCode, String facilityId,
            String sectionCode, String sourceType, String sourceCode, String userId, String specimenNo,
            String languageId, String wsNo) throws IOException, InterruptedException {
        log.debug("Running program: {}, type: {}, labels: {}", programName, lType, noReprintLabels);
        String printerType = null;
        String printLabelUrl = null;
        String pLabelPrinter = "N";
        int ndNoOfLabels = 0;
        String ndExtraLabels = null;
        String lToPrintSlide = null;
        String ndBtBdIndicator = null;
        String lModuleId = null;
        Integer histoLabelCount = 0;
        String machineName = null;
        String[] commandParams = {
                "RLRALILB", // Program name
                userId, // User ID
                facilityId, // Facility ID
                specimenNo, // Specimen number
                sectionCode, // Section code
                String.valueOf(ndNoOfLabels), // Number of labels
                printerType, // Printer type
                wsNo != null ? wsNo : "0", // Workstation number
                testCode // Test code
        };
        if (!"Y".equals(pLabelPrinter)) {
            printerType = instrumentLabelPrintRepository.findPrinterType("RLRSPCLB");
            if ("P".equals(lType)) {
                ndNoOfLabels = noReprintLabels + (ndExtraLabels == null ? 0 : Integer.valueOf(ndExtraLabels));
            } else {
                ndNoOfLabels = (ndNoOfLabels == 0 ? 0 : ndNoOfLabels)
                        + (ndExtraLabels == null ? 0 : Integer.valueOf(ndExtraLabels));
            }
            pLabelPrinter = "Y";
            Map<String, String> result = checkPrintLabelsYn(facilityId, wsNo);
            String specLabelYn = result.get("specLabelYn");
            String aliquotYn = result.get("aliquotYn");
            String slideLabelYn = result.get("slideLabelYn");
            if ("Y".equals(slideLabelYn)) {
                List<Object[]> facilityParameters = instrumentLabelPrintRepository.findFacilityParameters(facilityId);
                String labelPrintForegroundYn = facilityParameters != null && !facilityParameters.isEmpty()
                        ? (String) facilityParameters.get(0)[3]
                        : "N";
                if ("Y".equals(labelPrintForegroundYn)) {
                	//
                	log.info("lable print for gound Yn");
                } else {
                    lToPrintSlide = Variables.VAR_Y;
                    lModuleId = "RL";
                    if ("BD".equals(ndBtBdIndicator == null ? "!" : ndBtBdIndicator)) {
                        lModuleId = "BD";
                    } else {
                        lModuleId = "RL";
                    }
                    histoLabelCount = instrumentLabelPrintRepository.findHistoLabelCount();
                    Map<String, String> result1 = rlReportsRepository.findPrintYnAndReportExecInd(lModuleId,
                            "RLRSPCLB");
                    String printYn = result1 != null ? result1.get("printYn") : "Y";
                    String reportExecInd = result1 != null ? result1.get("reportExecInd") : "PC";
                    Optional<Map<String, Object>> sectionCodeDetails = sectionCodeRepository
                            .findSectionCodeDetails(sectionCode);
                    String sectionInd = sectionCodeDetails.isPresent()
                            && sectionCodeDetails.get().get("sectionInd") != null
                                    ? (String) sectionCodeDetails.get().get("sectionInd")
                                    : null;
                    if ("Y".equals(lToPrintSlide)) {
                        if ("PC".equals(reportExecInd)) {
                            if (null == machineName) {
                                machineName = wsNo;
                            }
                            SyReportGenerateRequest syReportGenerateRequest = new SyReportGenerateRequest();
                            syReportGenerateRequest.setId(new SyReportGenerateRequestId("RLRALILB", 0L));
                            syReportGenerateRequest.setOperatingFacilityId(facilityId);
                            syReportGenerateRequest.setUserId(userId);
                            syReportGenerateRequest.setMachineName(machineName);
                            syReportGenerateRequest.setWsNo(wsNo);
                            syReportGenerateRequest.setRequestDate(new Date());
                            syReportGenerateRequest.setUrgentIndicator("U");
                            syReportGenerateRequest.setCmdLineArg(commandParams.toString());
                            syReportGenerateRequest.setPgmType("C");
                            syReportGenerateRequestRepository.save(syReportGenerateRequest);

                        } else if ("RC".equals(reportExecInd) && "HI".equals(sectionInd == null ? "!!!!" : sectionInd)
                                && histoLabelCount >= 1) {
                            printLabelUrl = generateDocumentService.submitToReportServer("RLRSPCHS", noReprintLabels,lModuleId, testCode, wsNo,
                                    facilityId, sectionCode, sourceType, sourceCode, userId, specimenNo, languageId);
                        } else if ("RC".equals(reportExecInd)
                                || !"HI".equals(sectionInd == null ? "!!!!" : sectionInd)) {
                            printLabelUrl = generateDocumentService.submitToReportServer("RLRSPCLB", noReprintLabels,lModuleId, testCode, wsNo,
                                    facilityId, sectionCode, sourceType, sourceCode, userId, specimenNo, languageId);
                        } else if ("RS".equals(reportExecInd) && "HI".equals(sectionInd == null ? "!!!!" : sectionInd)
                                && histoLabelCount >= 1) {
                            printLabelUrl = generateDocumentService.submitToReportServer("RLRSPCHS", noReprintLabels,lModuleId, testCode, wsNo,
                                    facilityId, sectionCode, sourceType, sourceCode, userId, specimenNo, languageId);
                        }
                    }
                }
            }
        }
        return printLabelUrl;
    }
    /**
     * procedure used : check_print_labels_yn
     * This method checks the print labels Yn for a given facility and workstation number
     * It returns a map of the print labels Yn values for each label type (specimen, aliquot, slide)
     * 
     * @param lFacilityId The facility ID to check
     * @param vWsNo The workstation number to check
     * @return A map of the print labels Yn values for each label type
     */
    Map<String, String> checkPrintLabelsYn(String lFacilityId, String vWsNo) {
        String vSpecLabelYn = "Y";
        String vAliquotYn = "Y";
        String vSlideLabelYn = "Y";
        List<Object[]> instrumentCodesList = instrumentLabelPrintRepository.findInstrumentLabelDetails(lFacilityId,
                vWsNo);
        for (Object[] instrumentCode : instrumentCodesList) {
            String specLabelYn = (String) instrumentCode[1];
            String aliquotLabelYn = (String) instrumentCode[2];
            String slideLabelYn = (String) instrumentCode[3];

            if ("Y".equals(specLabelYn)) {
                vSpecLabelYn = "N";
            }

            if ("Y".equals(aliquotLabelYn)) {
                vAliquotYn = "N";
            }

            if ("Y".equals(slideLabelYn)) {
                vSlideLabelYn = "N";
            }
        }
        Map<String, String> result = new HashMap<>();
        result.put("specLabelYn", vSpecLabelYn);
        result.put("aliquotYn", vAliquotYn);
        result.put("slideLabelYn", vSlideLabelYn);
        return result;
    }

    /* PROCEDURE NAME : BL_INTERFACE_CHECK_INSTALL */
    public Map<String, Object> interfaceCheckInstall(String facilityId) {
        Map<String, Object> headerDet = new HashMap<>();
        String pBlInstalled = "N";
        String pBlInterfaced = "N";
        String pErrorFlag = "N";
        String pErrCode = null;
        String pErrorMesg = null;

        try {
            // Check if Billing Module is installed
            String pOperationModules = operationalModulesRepository.getOperationalModulesProcedure(
                facilityId);
            if (pOperationModules != null && pOperationModules.contains("BL|")) {
                pBlInstalled = "Y";
            }

            // If BL is installed, check if it's interfaced
            if ("Y".equals(pBlInstalled)) {
                try {
                    pBlInterfaced = rLParamRepository.findBlInterfaced(facilityId, facilityId);
                } catch (Exception e) {
                    pBlInterfaced = "N";
                    pErrorFlag = "Y";
                    pErrorMesg = e.getMessage();
                }
            }

            // Set the return values
            headerDet.put("BL_INSTALLED", pBlInstalled);
            headerDet.put("BL_INTERFACED", pBlInterfaced);
            headerDet.put(ERROR_FLAG, pErrorFlag);
            headerDet.put("ERR_CODE", pErrCode);
            headerDet.put(ERROR_MESG, pErrorMesg);

            // If both installed and interfaced, get BL version
            if ("Y".equals(pBlInstalled) && "Y".equals(pBlInterfaced)) {
                String blVersion = getBlVersion();
                headerDet.put("BL_VERSION", blVersion);
            }
        } catch (Exception e) {
            pErrorFlag = "Y";
            pErrorMesg = e.getMessage();
            headerDet.put(ERROR_FLAG, pErrorFlag);
            headerDet.put(ERROR_MESG, pErrorMesg);
        }
        return headerDet;
    }

    public String getBlVersion() {
        // Using SELECT to call the function since it's a function, not a procedure
        String blVersion = null;
        blVersion = jdbcTemplate.queryForObject(
            "SELECT IBAEHIS.BL_PROC_FOR_GEN_INFO.GET_BL_VERSION FROM DUAL",
            String.class
        );
        return blVersion;
    }

    public String checkPolicyExpiry() {
        try {
            return jdbcTemplate.execute((Connection con) -> {
                try (CallableStatement cs = con.prepareCall(
                    "{CALL BL_PROC_ITEM_VALIDATIONS_MP.CHECK_POLICY_EXPIRY(?)}")) {
                    // Register the output parameter
                    cs.registerOutParameter(1, Types.VARCHAR);
                    // Execute the stored procedure
                    cs.execute();
                    // Retrieve the output parameter value
                    return cs.getString(1);
                }
            });
        } catch (Exception e) {
            log.error("Unexpected error while calling CHECK_POLICY_EXPIRY", e);
        }
        return "";
    }

    /* PROCEDURE NAME : LKUP_EXTERNAL_PATIENT_DETAILS */
    public String lookUpExternaPatientDetails(PatientLookupRequestDTO requestDto)
        throws IOException, InterruptedException {
        String patientId = requestDto.getPatientId();
        String facilityId = requestDto.getFacilityId();
        String performSiteCode = requestDto.getPerformSiteCode();
        String specimenNumber = requestDto.getSpecimenNumber();
        String languageId = requestDto.getLanguageId();
        String applicationVersion = requestDto.getApplicationVersion();
        String countryCode = requestDto.getCountryCode();
        String recordStatus = null;
        String transactionType = null;
        Map<String, Object> patientDetailMap = paramValueOut(patientId, facilityId, performSiteCode,
            specimenNumber,
            languageId, applicationVersion);
        if(patientDetailMap != null) {
            transactionType = patientDetailMap.get(TRANS_TYPE) != null
                ? patientDetailMap.get(TRANS_TYPE).toString()
                : null;
        }
        if (transactionType == null || transactionType.isEmpty()) {
            log.warn("Transaction type is missing in API response for specimenNumber: {}",
                specimenNumber);
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.value() + "",
                "Transaction type not found in API response.");
        }
        log.info("Extracted transactionType: {}", transactionType);
        // Additional logic based on transaction type
        if (transactionType.equals("EXT") || transactionType.equals("EXR")) {
            if (patientId != null) {
                referralPatientValidation(patientId,languageId,countryCode,recordStatus,facilityId);
            }
        } else if (transactionType.equals("NEW")) {
            if (facilityId != null) {
                externalPatientValidation(patientId,languageId,countryCode,recordStatus,facilityId);
            }
        }
        return transactionType;
    }

    public void referralPatientValidation(String patientId, String languageId, String countryCode,
        String recordStatus, String facilityId) {
        log.info("Processing external patient details for patientId: {}", patientId);
        String pExternalPatStatus = null;
        Map<String, Object> patientDetailsMap = fetchReferralPatientDetails(recordStatus,
            patientId, languageId,
            countryCode, facilityId);
        pExternalPatStatus = (String) patientDetailsMap.get(EXT_PATIENT_STATUS) != null
            ? (String) patientDetailsMap.get(EXT_PATIENT_STATUS) : "!";
        if (pExternalPatStatus.equals("S")) {
            String errorMessage = ErrorCodes.ERROR_RL7063 + "- "
                + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7063, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                errorMessage);
        }
    }

    public void externalPatientValidation(String patientId, String languageId, String countryCode,
        String recordStatus, String facilityId) {
        String pExternalPatStatus = null;
        Map<String, Object> patientDetailsMap = fetchReferralPatientDetails(recordStatus,
            patientId, languageId,
            countryCode, facilityId);
        pExternalPatStatus =
            (String) patientDetailsMap.get(EXT_PATIENT_STATUS) != null
                    ? (String) patientDetailsMap.get(EXT_PATIENT_STATUS)
                    : "!";
        if (pExternalPatStatus != null) {
            if (pExternalPatStatus.equals("S")) {
                String errorMessage = ErrorCodes.ERROR_RL7063 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7063, languageId);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                    errorMessage);
            }
        }

    }

    /* PROCEDURE NAME : FETCH_REFERRAL_PATIENT_DTL */
    Map<String, Object> fetchReferralPatientDetails(String recordStatus, String patientId,
                                                    String languageId,
                                                    String countryCode, String facilityId) {

        log.debug("countryCode : {}, facilityId : {}",countryCode, facilityId);
        String sourceType = null;
        String pExtPatStatus = null;
        String dateOfBirth = null;
        String actualDobYn = null;
        Map<String, Object> patientDetails = new HashMap<>();
        Map<String, Object> returnMap = new HashMap<>();

        try {
            if (recordStatus.equals("NEW") || recordStatus.equals("INSERT") || recordStatus.equals(
                "CHANGED")) {
                patientDetails = patientMasterRepository.findPatientDetailsByR(patientId,
                    languageId);
                if(patientDetails != null) {
                    pExtPatStatus = (String) patientDetails.get(EXT_PATIENT_STATUS);
                    dateOfBirth = (String) patientDetails.get(DATE_OF_BIRTH);
                    actualDobYn = (String) patientDetails.get(ACTUAL_DOB_YN);
                    sourceType = "E";
                }
            } else {
                patientDetails = patientMasterRepository.findPatientDetails(patientId, languageId);
                if(patientDetails != null) {
                    pExtPatStatus = (String) patientDetails.get(EXT_PATIENT_STATUS);
                    dateOfBirth = (String) patientDetails.get(DATE_OF_BIRTH);
                    actualDobYn = (String) patientDetails.get(ACTUAL_DOB_YN);
                }
            }
            Map<String, Object> sourceDesc = getSourceDescription(sourceType, null,
                    null, languageId,
                facilityId);

            if (sourceDesc != null) {
                String mStatus = (String) sourceDesc.get("status");
                if (mStatus.equals("S")) {
                    if (!"QUERY".equals(recordStatus)) {
                        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1006,
                            languageId);
                        errorMessage = ErrorCodes.ERROR_RL1006 + "- " + errorMessage;
                        throw new BusinessException(
                            String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                            errorMessage);
                    }
                }
            }
        } catch (EmptyResultDataAccessException e) { // Equivalent to NO_DATA_FOUND
            log.error("No data found for patientId: {}", patientId, e);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), "No patient data found for given ID");
        } catch (IncorrectResultSizeDataAccessException e) { // Equivalent to TOO_MANY_ROWS
            log.error("Too many rows returned for patientId: {}", patientId, e);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), "Multiple patient records found for given ID");
        }
        returnMap.put(EXT_PATIENT_STATUS, pExtPatStatus);
        returnMap.put(DATE_OF_BIRTH, dateOfBirth);
        returnMap.put(ACTUAL_DOB_YN, actualDobYn);
        return returnMap;
    }

    /**
     * Retrieves the source description and related details based on the source type, source code,
     * episode type, language, and facility. Procedure : GET_SOURCE_DESC
     *
     * @param sourceType  the type of source (e.g., "E" for episode, "C" for clinical, "W" for
     *                    nursing unit).
     * @param sourceCode  the code associated with the source.
     * @param episodeType the episode type, which could be "H" (Hospital) or "R" (Referral).
     * @param languageId  the language ID for the description.
     * @param facilityId  the ID of the facility where the source is located.
     * @return a map containing source description and related details, such as status, clinical
     * code, and department code.
     */
    public Map<String, Object> getSourceDescription(String sourceType, String sourceCode,
        String episodeType, String languageId, String facilityId) {
        log.info(
            "Entering into getSourceDescription() Method with parameters: sourceType={}, sourceCode={}, episodeType={}, languageId={}, facilityId={}",
            sourceType, sourceCode, episodeType, languageId, facilityId);
        if (EpisodeType.R.name().equals(episodeType) || EpisodeType.E.name().equals(episodeType)) {
            String errorMessage =
                ErrorCodes.ERROR_RL7089 + "-" + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7089,
                    languageId);
            log.error(ErrorCodes.ERROR_RL7089 + errorMessage);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }
        Map<String, Object> valueMap = new HashMap<>();
        if (sourceType.equals(EpisodeType.E.name())) {
            log.debug("Processing sourceType 'E' for episodeType={}", episodeType);
            if (episodeType.equals(EpisodeType.H.name())) {
                valueMap = validateEpisodeType(facilityId,sourceCode,languageId);
            } else if (Objects.equals(EpisodeType.R.name(), episodeType)) {
                valueMap = validateWhenEpisodeType(facilityId,sourceCode,languageId);
            }
        } else if (sourceType.equals("C")) {
            log.debug("Processing sourceType 'C'");
            OpClinicLang opClinicalWhenSourceEqualsC = opClinicLangRepository.getOpClinicalWhenSourceEqualsC(
                    facilityId, sourceCode, languageId);
            if (opClinicalWhenSourceEqualsC.getClinicCode() == null) {
                log.warn(
                        "No clinical data found for sourceType=C, sourceCode={}, facilityId={}, languageId={}",
                        sourceCode, facilityId, languageId);
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005,
                        languageId);
                errorMessage = ErrorCodes.ERROR_RL3116 + "- " + errorMessage;
                throw new BusinessException(String.valueOf(HttpStatus.BAD_REQUEST.value()),
                        errorMessage);
            }
            if (opClinicalWhenSourceEqualsC.getLongDesc() == null) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005,
                        languageId);
                errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                throw new BusinessException(
                        String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
            }
            valueMap = Map.of(
                    "clinicalCode", opClinicalWhenSourceEqualsC.getClinicCode(),
                    SOURCE_DESCRIPTION, opClinicalWhenSourceEqualsC.getLongDesc(),
                    "effStatus", opClinicalWhenSourceEqualsC.getEffectiveStatus(),
                    "deptCode", opClinicalWhenSourceEqualsC.getDeptCode()
            );
        } else if (sourceType.equals("W")) {
            valueMap = validateNursingUnitLang(facilityId,sourceCode,languageId);
        } else {
            log.warn("Unsupported sourceType={}", sourceType);
            throw new IllegalArgumentException("Invalid source type: " + sourceType);
        }
        log.info("Returning source description map with size: {} and values: {}", valueMap.size(),
            valueMap);
        return valueMap;
    }

    public Map<String, Object>validateWhenEpisodeType(String facilityId, String sourceCode, String languageId){
       Map<String, Object> valueMap;
       log.debug("facility id : {}", facilityId);
        Referral referralWhenEpisodeTypeEqualsR = referralRepository.getReferralWhenEpisodeTypeEqualsR(
            sourceCode, languageId);
        if (referralWhenEpisodeTypeEqualsR.getLongDesc() == null) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005,
                languageId);
            errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
            throw new BusinessException(
                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
        } else {
            valueMap = Map.of(
                SOURCE_DESCRIPTION, referralWhenEpisodeTypeEqualsR.getLongDesc(),
                "status", referralWhenEpisodeTypeEqualsR.getStatus()
            );
        }
        return valueMap;
    }

    public Map<String, Object> validateEpisodeType(String facilityId, String sourceCode, String languageId){
        Referral referralWhenEpisodeTypeEqualsH = referralRepository.getReferralWhenEpisodeTypeEqualsH(
            sourceCode, facilityId, languageId);
        Map<String, Object> valueMap = new HashMap<>();
        if(referralWhenEpisodeTypeEqualsH != null) {
            if (referralWhenEpisodeTypeEqualsH.getLongDesc() == null) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005,
                    languageId);
                errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
            }
        }
        if(referralWhenEpisodeTypeEqualsH != null) {
            valueMap = Map.of(
                SOURCE_DESCRIPTION, referralWhenEpisodeTypeEqualsH.getLongDesc(),
                "status", referralWhenEpisodeTypeEqualsH.getStatus()
            );
        }
        return valueMap;
    }

    public Map<String, Object> validateNursingUnitLang(String facilityId, String sourceCode, String languageId) {
        log.debug("Processing sourceType 'W'");
        Map<String, Object> valueMap = new HashMap<>();
        IpNursingUnitLang ipNursingUnitLangWhenSourceEqualsW = ipNursingUnitLangRepository.ipNursingUnitLangWhenSourceEqualsW(
            facilityId, sourceCode, languageId);
        if (ipNursingUnitLangWhenSourceEqualsW == null) {
            log.warn(
                "No nursing unit data found for sourceType=W, sourceCode={}, facilityId={}, languageId={}",
                sourceCode, facilityId, languageId);
        }
        if(ipNursingUnitLangWhenSourceEqualsW != null) {
            if (ipNursingUnitLangWhenSourceEqualsW.getLongDesc() == null) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1005,
                        languageId);
                errorMessage = ErrorCodes.ERROR_RL1005 + "- " + errorMessage;
                throw new BusinessException(
                        String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
            }
        }
        if (ipNursingUnitLangWhenSourceEqualsW != null) {
            valueMap = Map.of(
                    "nursingUnitCode", ipNursingUnitLangWhenSourceEqualsW.getNursingUnitCode(),
                    SOURCE_DESCRIPTION, ipNursingUnitLangWhenSourceEqualsW.getLongDesc(),
                    "effStatus", ipNursingUnitLangWhenSourceEqualsW.getEffStatus(),
                    "deptCode", ipNursingUnitLangWhenSourceEqualsW.getDeptCode()
            );
        }
        return valueMap;
    }

    public String getNationality(String countryCode, String languageId) {
        // Validate inputs
        if (countryCode == null || countryCode.isEmpty()) {
            log.warn("Country code is null or empty");
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }

        if (languageId == null || languageId.isEmpty()) {
            log.warn("Language ID is null or empty");
            throw new IllegalArgumentException("Language ID cannot be null or empty");
        }

        log.info("Fetching nationality for countryCode: {} and languageId: {}", countryCode,
            languageId);

        // Fetch the nationality description
        String nationality = patientCountryAndLanguageRepository.findLongDescriptionByCountryCodeAndLanguageId(
            countryCode, languageId);

        log.debug("Successfully fetched nationality: {} for countryCode: {} and languageId: {}",
            nationality, countryCode, languageId);
        return nationality;
    }

    /**
     * This method makes an API call to fetch form-init data and returns a map of referral fields
     * with relevant patient and episode information.
     *
     * @param patientId          the patient ID
     * @param facilityId         the facility ID
     * @param performSiteCode    the perform site code
     * @param specimenNumber     the specimen number
     * @param languageId         the language ID
     * @param applicationVersion the application version
     * @return a map containing referral fields
     * @throws IOException          if an I/O error occurs while reading the response
     * @throws InterruptedException if the thread is interrupted during execution
     */
    public Map<String, Object> paramValueOut(String patientId, String facilityId,
        String performSiteCode, String specimenNumber, String languageId, String applicationVersion)
        throws IOException, InterruptedException {

        // Initialize the referral fields map
        Map<String, Object> referralFields = new HashMap<>();

        try {
            // Log the start of the API call
            log.debug(
                "Making API call to fetch form-init data for specimenNumber: {}, facilityId: {}, languageId: {}, applicationVersion: {}",
                specimenNumber, facilityId, languageId, applicationVersion);

            // Make the API call to retrieve form-init data
            HttpResponse<String> orderURL = apiService.makeApiCallForGet(
                apiEndpoints.getOrder() + "api/order/form-init/" + specimenNumber + "/" + facilityId
                    + "/" + languageId + "/" + applicationVersion);

            // Parse the API response
            Map<String, Object> dateCollection = objectMapper.readValue(orderURL.body(), Map.class);

            // Log the retrieved data
            log.debug("Form-init data retrieved: {}", dateCollection);

            // Prepare the referral fields map
            String transactionType = "ENC"; // Assuming "ENC" is a fixed value for transaction type
            referralFields.put(TRANS_TYPE, transactionType);
            referralFields.put(PATIENT_ID, patientId);
            // Set episodeId and visitId to null as per the method logic
            referralFields.put(EPISODE_ID, null);
            referralFields.put("visitId", null);
            referralFields.put("facilityId", facilityId);
            referralFields.put("performSiteCode", performSiteCode);

            // Populate the referral fields with data from the API response or default to empty string
            referralFields.put(COLLECTION_DATE_TIME,
                dateCollection.getOrDefault(COLLECTION_DATE_TIME, " "));
            referralFields.put("receivedDateTime",
                dateCollection.getOrDefault("receivedDateTime", " "));
            referralFields.put("registerDateTime",
                dateCollection.getOrDefault("registerDateTime", " "));

            log.debug("Referral fields populated: {}", referralFields);
        } catch (IOException | InterruptedException e) {
            log.error("Error occurred while making API call or parsing the response: ", e);
            throw e;
        }

        return referralFields;
    }

    /* PROCEUDRE NAME : DISP_AGE */
    public Map<String, Object> displayAge(String recordStatus, LocalDate specRegDate,
        LocalDate dob) {
        LocalDate today;

        // Determine today's date based on record status
        if ("NEW".equals(recordStatus) || "INSERT".equals(recordStatus)) {
            today = patientMasterRepository.getServerDate()
                .toLocalDate(); // Convert SQL Date to LocalDate
        } else {
            today = specRegDate;
        }

        // Calculate months between DOB and today
        long monthsBetween = ChronoUnit.MONTHS.between(dob, today);
        long years = monthsBetween / 12;
        long months = monthsBetween % 12;

        long days;
        if (months == 0 && years == 0) {
            days = ChronoUnit.DAYS.between(dob, today);
        } else {
            days = ChronoUnit.DAYS.between(dob.plusMonths(monthsBetween), today);
        }

        // Store results in a Map
        Map<String, Object> ageMap = new HashMap<>();
        ageMap.put("ndAgeYears", years);
        ageMap.put("ndAgeMonths", months);
        ageMap.put("ndAgeDays", days);

        return ageMap;
    }

    /* PROCEDURE NAME : COUNT_PATIENT_MARKERS */
    public Integer getCountOfPatientMarkers(String patientId) {
        Integer patientMarkerCount = patientMasterRepository.countPatientMarkers(patientId);
        if (patientMarkerCount == null) {
            patientMarkerCount = 0; // Ensures no null values
        }
        return patientMarkerCount;
    }

    /**
     * Checks if a previous specimen request exists for a given patient, specimen number, facility,
     * and section code.
     *
     * @param patientId      the ID of the patient.
     * @param specimenNumber the unique number of the specimen.
     * @param facilityId     the ID of the facility where the request was made.
     * @param sectionCode    the code of the section associated with the specimen.
     * @return a string indicating whether a previous specimen request is present.
     */
    public String checkPreviousSpecimen(String patientId, String specimenNumber, String facilityId,
        String sectionCode) {
        log.info(
            "Checking for previous specimen request for patientId: {}, specimenNumber: {}, facilityId: {}, sectionCode: {}",
            patientId, specimenNumber, facilityId, sectionCode);

        Integer previousSpecimenPresentCount;
        try {
            previousSpecimenPresentCount = rlRequestHeaderRepository.previousSpecimen(patientId,
                specimenNumber, facilityId, sectionCode);
            log.debug("Fetched previous specimen count: {}", previousSpecimenPresentCount);
        } catch (Exception e) {
            log.error(
                "Error checking for previous specimen for patientId: {}, specimenNumber: {}, facilityId: {}, sectionCode: {}",
                patientId, specimenNumber, facilityId, sectionCode, e);
            throw new IllegalStateException("Error checking previous specimen", e);
        }

        String previousSpecimenPresent = "";
        if (previousSpecimenPresentCount > 0) {
            previousSpecimenPresent = "OLD REQUEST PRESENT";
        } else {
            log.info(
                "No previous specimen request found for patientId: {}, specimenNumber: {}, facilityId: {}, sectionCode: {}",
                patientId, specimenNumber, facilityId, sectionCode);
        }
        return previousSpecimenPresent;
    }

    /* WHEN_VALIDATE_ITEM -> PATIENT_ID (HEADERBLK) */
    public Map<String, Object> whenValidateItemByPatientId(
        ValidateItemRequestDto requestDto) {

        String orderTypeCode = requestDto.getOrderTypeCode();
        String facilityId = requestDto.getFacilityId();
        String specimenNo = requestDto.getSpecimenNo();
        String languageId = requestDto.getLanguageId();
        String episodeType = requestDto.getEpisodeType();
        String patientId = requestDto.getPatientId();
        String episodeId = requestDto.getEpisodeId();
        String pBlInterfaced = "N";
        String pBlInstalled = "N";
        String ndHmcYn = "N";
        String ndRefdUpYn = "N";
        int count = 0;
        Map<String, Object> response = new HashMap<>();

        Map<String, Object> interfaceCheckDetMap = interfaceCheckInstall(facilityId);
        if (interfaceCheckDetMap != null) {
            pBlInstalled = (String) interfaceCheckDetMap.get("BL_INSTALLED");
            pBlInterfaced = (String) interfaceCheckDetMap.get("BL_INTERFACED");
        }
        String checkInterfacedYn = patientMasterRepository.checkInterfacedYn("IBARL", "LB",
            orderTypeCode, "*ALL",
            facilityId);
        Map<String, Object> screenUnitDet = getScreenUnitDetails(specimenNo, facilityId);
        String ndBtBdIndicator =
            screenUnitDet != null && (String) screenUnitDet.get(LK_BD_INDICATOR) != null
                ? (String) screenUnitDet.get(LK_BD_INDICATOR)
                : "BD";
        if (checkInterfacedYn.equals("N")) {
            if (ndBtBdIndicator != null && !"BD".equals(ndBtBdIndicator) && (!"BT".equals(ndBtBdIndicator))) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7295,
                    languageId);
                errorMessage = ErrorCodes.ERROR_RL7295 + "- " + errorMessage;
                throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
            }
        }
        if (episodeType == null) {
            episodeType = "R";
        }
        if (patientId == null) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);
            errorMessage = ErrorCodes.ERROR_009150 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                errorMessage);
        }
        AlertBoxRequestDTO requestDTO = new AlertBoxRequestDTO();
        requestDTO.setPatientId(patientId);
        requestDTO.setEpisodeType(episodeType);
        requestDTO.setFacilityId(facilityId);
        requestDTO.setLanguageId(languageId);
        requestDTO.setEpisodeId(episodeId);
        requestDTO.setPBlInstalled(pBlInstalled);
        requestDTO.setPBlInterfaced(pBlInterfaced);
        if (episodeType.equals("R")) {
            requestDto.setNdBtBdIndicator(ndBtBdIndicator);
            requestDto.setNdRefdUpYn(ndRefdUpYn);
            requestDto.setCount(count);
            requestDto.setNdHmcYn(ndHmcYn);
            requestDto.setPatientId(patientId);
            response = alertBoxTrigger(requestDto);
        }
        return response;
    }

    public Map<String, Object> alertBoxTrigger(ValidateItemRequestDto requestDto) {
        String ndHmcYn = requestDto.getNdHmcYn();
        String ndBtBdIndicator = requestDto.getNdBtBdIndicator();
        String languageId = requestDto.getLanguageId();
        String patientId = requestDto.getPatientId();
        String countryCode = requestDto.getCountryCode();
        String facilityId = requestDto.getFacilityId();
        Map<String, Object> response = new HashMap<>();
        if (patientId != null) {
            if (countryCode.equals(APPLICATION_VERSION) && ndHmcYn.equals("N")) {
                if (ndBtBdIndicator.equals("BT")) {
                    response = referralDetails(patientId, facilityId, languageId, countryCode);
                }
            }
        }
        return response;
    }

    public Map<String, Object> referralDetails(String patientId, String facilityId,
        String languageId, String countryCode) {
        Map<String, Object> alert = new HashMap<>();
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> referralPatDetials = fetchReferralPatientDetails(
            null, patientId,
            languageId, countryCode, facilityId);
        log.debug("Retrived details : {}", referralPatDetials);
        String errorMessage = getErrorMessageByErrorCode(
            ErrorCodes.ERROR_RL7063, languageId);
        errorMessage = ErrorCodes.ERROR_RL7063 + "- " + errorMessage;
        alert.put("message", errorMessage);
        alert.put(ALERT, true);
        response.put("alertOk", alert);
        return response;
    }

    /**
     * Checks whether the given patient falls under In-Patient or Out-Patient category
     * based on the provided episode type.
     *
     * @param patientId   the unique identifier of the patient
     * @param languageId  the language ID for localization or messages, if applicable
     * @param episodeType the type of episode (e.g., "IP" for In-Patient, "OP" for Out-Patient)
     */
    public void checkIfPatientComesUnderInPatientOrOutPatient(String patientId, String languageId, String episodeType) {
        String encounterId;
        String errorText;
        if(Variables.VAR_I.equals(episodeType)){
            Map<String, String> encounterOpenIp = checkEncounterOpenIp(patientId);
            if (encounterOpenIp != null) {
                encounterId = encounterOpenIp.get(ENCOUNTER_ID);
                errorText = encounterOpenIp.get(ERROR_TEXT);
                if (errorText != null) {
                    throw new BusinessException(
                            String.valueOf(HttpStatus.NOT_FOUND.value()),
                            errorText);
                } else if (encounterId == null) {
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7690,
                            languageId);
                    errorMessage = ErrorCodes.ERROR_RL7690 + ": " + errorMessage;
                    throw new BusinessException(
                            String.valueOf(HttpStatus.NOT_FOUND.value()),
                            errorMessage);
                }
            }
        }
        if(Variables.VAR_O.equals(episodeType)){
            Map<String, String> encounterOpenIp = checkEncounterOpenOp(patientId);
            if (encounterOpenIp != null) {
                encounterId = encounterOpenIp.get(ENCOUNTER_ID);
                errorText = encounterOpenIp.get(ERROR_TEXT);
                if (errorText != null) {
                    throw new BusinessException(
                            String.valueOf(HttpStatus.NOT_FOUND.value()),
                            errorText);
                } else if (encounterId == null) {
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7690,
                            languageId);
                    errorMessage = ErrorCodes.ERROR_RL7690 + ": " + errorMessage;
                    throw new BusinessException(
                            String.valueOf(HttpStatus.NOT_FOUND.value()),
                            errorMessage);
                }
            }
        }
    }

    public Map<String, String> facilityDetails(String facilityId, String episodeType, String episodeId,
        String dischargeYn,
        String patientId, String languageId, String pBlInterfaced) {
        Map<String, String> encounterOpenIp;
        String encounterId = null;
        String errorText = null;
        Map<String, Object> facilityDet = patientMasterRepository.findFacilityParams(
            facilityId);
        String ndAllowRegnBillGenerated = null;
        if (facilityDet != null) {
            ndAllowRegnBillGenerated = (String) facilityDet.get(
                "allowRegnIfDischBillGentd");
        }
        if (ndAllowRegnBillGenerated != null) {
            checkDischargeDetails(pBlInterfaced,
                ndAllowRegnBillGenerated, facilityId, episodeType, episodeId, dischargeYn,
                languageId);
        }
        encounterOpenIp = checkEncounterOpenIp(patientId);
        if (encounterOpenIp != null) {
            encounterId = encounterOpenIp.get("encounterId");
            errorText = encounterOpenIp.get(ERROR_TEXT);
            if (errorText != null) {
                throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    errorText);
            } else if (encounterId == null) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7690,
                    languageId);
                errorMessage = ErrorCodes.ERROR_RL7690 + "- " + errorMessage;
                throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    errorMessage);
            }
        }
        return encounterOpenIp;
    }

    public void checkDischargeDetails(String pBlInterfaced, String ndAllowRegnBillGenerated,
        String facilityId,
        String episodeType, String episodeId, String dischargeYn, String languageId) {
        String dischargeBillGenId = null;
        String assigendDischargeYn =dischargeYn;
        if (pBlInterfaced.equals("Y") && ndAllowRegnBillGenerated.equals("N")) {
            Map<String, Object> dischargeDetails = patientMasterRepository.findDischargeDetails(
                facilityId,
                facilityId, episodeType, episodeId);
            if (dischargeDetails != null) {
                dischargeBillGenId = (String) dischargeDetails.get("dischargeBillGenInd");
                assigendDischargeYn = (String) dischargeDetails.get("dischargedYn");
                if (episodeType.equals("I")) {
                    if (dischargeBillGenId.equals("Y") && assigendDischargeYn.equals("N")) {
                        String errorMessage = getErrorMessageByErrorCode(
                            ErrorCodes.ERROR_BL2330, languageId);
                        errorMessage = ErrorCodes.ERROR_BL2330 + "- " + errorMessage;
                        throw new BusinessException(
                            String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                            errorMessage);
                    }
                }
            }
        }
    }

    /* PROCEDURE NAME :SET_PATIENT_ATTRIBUTE */
    public String setPatientAttribute(String patientId) {
        int patientHighRiskCount = 0;

        try {
            // Check PR_HIGH_RISK_CONDITION table
            patientHighRiskCount = patientMasterRepository.countHighRiskConditions(patientId);

            // If no records found, check RL_EXT_PAT_HIGH_RISK_CONDITION table
            if (patientHighRiskCount <= 0) {
                patientHighRiskCount = patientMasterRepository.countExtHighRiskConditions(
                    patientId);
            }
        } catch (Exception e) {
            patientHighRiskCount = 0;
        }

        // Determine visual attribute based on risk count
        if (patientHighRiskCount >= 1 && patientId != null) {
            return "HIGH_RISK_VA"; // Equivalent to setting visual attribute in Oracle Forms
        } else {
            return "ENTERABLE_VA";
        }
    }

    public String getReferralCode(String referralPrefix) {
        return rlReferralRepository.findReferralCodeByPrefix(referralPrefix).orElse(null);
    }

    /* PROCEDURE NAME : CHECK_REFERRAL_DUPLICATES */
    public Map<String, Object> checkReferralDuplicates(String patientId, String referralSeries) {
        Map<String, Object> resultMap = new HashMap<>();
        int count = 0;
        String refPatIdFiltered = null;
        String refSourceCode = null;
        if (referralSeries.equals(patientId.substring(0, 2))) {
            Optional<Object[]> patientDetails = patientMasterRepository.findPatientDetails(
                patientId);
            if (patientDetails.isPresent()) {
                Object[] details = patientDetails.get();
                refPatIdFiltered = (String) details[0];
                refSourceCode = (String) details[2];
            } else {
                resultMap.put(COUNT, 0);
            }
        } else {
            count = patientReferralCount(patientId);
        }
        resultMap.put(COUNT, count);
        resultMap.put("refPatIdFiltered", refPatIdFiltered);
        resultMap.put("refSourceCode", refSourceCode);
        return resultMap;
    }

    public int patientReferralCount(String patientId) {
        String refPatIdFiltered = null;
        String actualPatientId = null;
        int count = 0;
        String referralPrefix = patientId.substring(0, 2);
        String refIdSubstring = patientId.substring(2);
        Optional<Object[]> patientDetails = patientMasterRepository.findPatientDetails(
            patientId);
        if (patientDetails.isPresent()) {
            Object[] details = patientDetails.get();
            refPatIdFiltered = (String) details[0];
            actualPatientId = (String) details[1];
            if (actualPatientId != null) {
                if (refIdSubstring.length() >= 6) {
                    count = patientMasterRepository.countReferralPatients(refIdSubstring,
                        referralPrefix);
                } else {
                    count = patientMasterRepository.countExactReferralPatients(refPatIdFiltered,
                        referralPrefix);
                }
                count = (count == 0) ? 1 : count;
            } else {
                count = 1;
            }
        }
        return count;
    }
//no usage found
//    /* PROCEDURE NAME : COUNT_REFERRAL_PREFIX */
//    public int getReferralPrefixCount(String referralPrefix) {
//        try {
//            return blAmReferralRepository.countByReferralPrefix(referralPrefix);
//        } catch (Exception e) {
//            return 0; // Handle exceptions and return default value
//        }
//    }

    /**
     * PROCEDURE NAME: GET_REFERRAL_PAT_SERIES Retrieves the referral patient series from RL_PARAM
     * table.
     *
     * @return String - Referral Patient Series (or null if an exception occurs)
     */
    public String getReferralPatSeries() {
        try {
            return patientMasterRepository.getReferralPatSeries();
        } catch (Exception e) {
            return null;
        }
    }

    /* PROCEDURE NAME : CHECK_LINKED_PATIENT_YN */
    public Map<String, Object> checkLinkedPatientYn(String patientId) {

        String vFoundYn;
        String vSourceCode = null;
        Map<String, Object> returnMap = new HashMap<>();
        Map<String, Object> referralDet = blAmReferralRepository.findReferralDetailsByLinkedPatientId(
            patientId);
        if (referralDet != null) {
            vFoundYn = (String) referralDet.get("foundYn");
            vSourceCode = (String) referralDet.get("referralCode");
        } else {
            vFoundYn = "N";
        }
        returnMap.put("vFoundYn", vFoundYn);
        returnMap.put("vSourceCode", vSourceCode);
        return returnMap;
    }

    /* PROCEDURE NAME : GET_PARAMS */
    public Map<String, Object> getParams(String facilityId) {
        Map<String, Object> params = new HashMap<>();
        // Fetch main parameters from RL_PARAM
        Map<String, Object> result = rLParamRepository.getParams();
        if (result != null) {
           params.putAll(result);
        }
        // Fetch specimen length for the facility (fallback to existing value if
        // exception occurs)
        try {
            if (result != null) {
                int specimenLength = helperService.safeCastObjectToInt(params.get("ndSpecimenLength"), 10);
                Optional<Integer> specimenLengthOpt = rLParamRepository.getSpecimenLengthForFacility(
                    facilityId,
                    specimenLength);
                params.put("ndSpecimenLength", specimenLengthOpt.orElse(specimenLength));
            }
        } catch (Exception e) {
            log.error("Error occuring : {}" , e.getMessage());
        }
        return params;
    }

    public Map<String, Object> getScreenUnitDetails(String specimenNo, String facilityId) {
        List<Object[]> results = patientMasterRepository.findScreenUnitDetails(specimenNo,
            facilityId);
        Map<String, Object> unitDetails = new HashMap<>();

        for (Object[] row : results) {
            unitDetails.put("btBdIndicator", row[4]);
            unitDetails.put("lkBtBdIndicator", row[4]);
            unitDetails.put("lkDonorId", row[3]);
            unitDetails.put("unitNumber", row[1]);
            unitDetails.put("productCode", row[2] );
            unitDetails.put("sampleType",row[5] );
        }
        return unitDetails;
    }

    /**
     * Checks whether there is an open IP (In-Patient) encounter for the given patient.
     *
     * @param patientId the unique identifier of the patient
     * @return a map containing encounter-related details if an open IP encounter exists,
     *         or an empty map if no open encounter is found
     */
    public Map<String, String> checkEncounterOpenIp(String patientId) {
        Map<String, String> response = new HashMap<>();
        String encounterId = null;
        String errorText = null;
        try {
            List<String> results = rLParamRepository.checkEncounterOpenIp(patientId);
            if (results != null && !results.isEmpty()) {
                if (results.size() > 1) {
                    encounterId = "2"; // Equivalent to TOO_MANY_ROWS case
                } else {
                    encounterId = results.get(0);
                }
            }
        } catch (Exception e) {
            errorText = e.getMessage(); // Capture SQL error message
        }
        response.put(ENCOUNTER_ID, encounterId);
        response.put(ERROR_TEXT, errorText);
        return response;
    }

    /**
     * Checks whether there is an open OP (Out-Patient) encounter for the given patient.
     *
     * @param patientId the unique identifier of the patient
     * @return a map containing encounter-related details if an open OP encounter exists,
     *         or an empty map if no open encounter is found
     */
    public Map<String, String> checkEncounterOpenOp(String patientId) {
        Map<String, String> response = new HashMap<>();
        String encounterId = null;
        String errorText = null;
        try {
            List<String> results = rLParamRepository.findEncounterIdForOutPatient(patientId);
            if (results != null && !results.isEmpty()) {
                if (results.size() > 1) {
                    encounterId = "2"; // Equivalent to TOO_MANY_ROWS case
                } else {
                    encounterId = results.get(0);
                }
            }
        } catch (Exception e) {
            errorText = e.getMessage(); // Capture SQL error message
        }
        response.put(ENCOUNTER_ID, encounterId);
        response.put(ERROR_TEXT, errorText);
        return response;
    }

    /* WHEN-BUTTON-PRESSED - PB_NEW_PATIENT */
    public void whenButtonPressedNewPatient(String patientId, String languageId,
        String countryCode, String facilityId) {
        String vRPSeries = null;
        Map<String, Object> patientDetailsMap;
        String pExternalPatStatus = null;
        if (patientId != null) {
            vRPSeries = getReferralPatSeries();
            Map<String, Object> referralDuplicates = checkReferralDuplicates(patientId, vRPSeries);
            if (referralDuplicates != null) {
                patientDetailsMap = fetchReferralPatientDetails("",
                    patientId, languageId,
                    countryCode, facilityId);
                pExternalPatStatus = (String) patientDetailsMap.get(EXT_PATIENT_STATUS) != null
                    ? (String) patientDetailsMap.get(EXT_PATIENT_STATUS) : "!";
                if (pExternalPatStatus.equals("S")) {
                    String errorMessage = getErrorMessageByErrorCode(
                        ErrorCodes.ERROR_RL7063, languageId);
                    errorMessage = ErrorCodes.ERROR_RL7063 + "- " + errorMessage;
                    throw new BusinessException(
                        String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                        errorMessage);
                }
            }
        }
    }

    /* WHEN-BUTTON-PRESSED - PB_NEW_PATIENT */
    public void whenButtonPressedExtPatient(String patientId, String languageId,
        String countryCode,
        String facilityId, String episodeType) {
        if (episodeType != null) {
            if (episodeType.equals("R")) {
                fetchRefferalPatientDet(patientId, languageId, countryCode, facilityId);
            }
        }
    }

    public void fetchRefferalPatientDet(String patientId, String languageId, String countryCode,
        String facilityId) {
        String pExternalPatStatus = null;

        if (patientId != null) {
            Map<String, Object> patientDetailsMap = fetchReferralPatientDetails("",
                patientId, languageId,
                countryCode, facilityId);
            pExternalPatStatus = (String) patientDetailsMap.get(EXT_PATIENT_STATUS) != null
                ? (String) patientDetailsMap.get(EXT_PATIENT_STATUS)
                : "!";
            if (pExternalPatStatus.equals("S")) {
                String errorMessage = getErrorMessageByErrorCode(
                    ErrorCodes.ERROR_RL7063, languageId);
                errorMessage = ErrorCodes.ERROR_RL7063 + "- " + errorMessage;
                throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    errorMessage);
            }
        }
    }

    /**
     * Gets the next sequence number for sample details.
     * Migrated from Forms procedure: GET_SAMPLE_SEQ_NO
     *
     * @param specimenNo The specimen number
     * @param facilityId The facility ID
     * @return The next sequence number (defaults to 1 if any error occurs)
     */
    public Integer getSampleSeqNo(Long specimenNo, String facilityId) {
        log.debug("Getting next sample sequence number for specimenNo: {} and facilityId: {}", specimenNo, facilityId);

        // Sanity checks for input parameters
        if (specimenNo == null || specimenNo <= 0) {
            log.warn("Sanity check failed: specimenNo is null or invalid");
            return 1; // Default sequence number as per Forms handling
        }

        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.warn("Sanity check failed: facilityId is null or empty");
            return 1; // Default sequence number as per Forms handling
        }

        try {
            // Get max sequence number + 1 from repository
            return sampleDetailsRepository.findNextSeqNo(specimenNo, facilityId)
                    .map(currentSeq -> currentSeq + 1)
                    .orElse(1);

        } catch (Exception e) {
            log.error("Error getting next sample sequence number: {}", e.getMessage());
            return 1;
        }
    }

    /**
     * Procedure name : INSERT_INTO_TEMP
     * Inserts interval test specimen records into a temporary table if not already present.
     *
     * @param specimenNo           the specimen number
     * @param facilityId           the ID of the facility
     * @param specColltdDateTime   the specimen collected date and time
     * @param userId               the ID of the user performing the operation
     */

    public void insertIntoTemp(Long specimenNo, String facilityId, LocalDateTime specColltdDateTime, String userId) {
        log.info("Starting insertIntoTemp with specimenNo={}, facilityId={}, specColltdDateTime={}, userId={}",
                specimenNo, facilityId, specColltdDateTime, userId);
        List<Object[]> rawRecords = rlIntervalTestTempRepository.findIntervalTestSpecimensRaw(
                specimenNo, facilityId, specColltdDateTime);

        for (Object[] row : rawRecords) {
            if (row.length < 6) {
                log.warn("Skipping row due to insufficient data: expected 6 elements, found {}", row.length);
                continue;
            }
            IntervalTestSpecimenDTO record = new IntervalTestSpecimenDTO(
                    row[0] != null ? ((Number) row[0]).longValue() : null,
                    row[1] != null ? ((Number) row[1]).longValue() : null,
                    row[2] != null ? row[2].toString() : null,
                    row[3] != null ? row[3].toString() : null,
                    row[4] != null ? ((java.sql.Timestamp) row[4]).toLocalDateTime() : null,
                    row[5] != null ? ((Number) row[5]).intValue() : null
            );
            log.debug("Processing record: {}", record);

            int count = rlIntervalTestTempRepository.countTempRecords(facilityId, record.getSpecimenNo(), userId);

            if (count == 0) {
                log.info("Inserting new record into temp for specimenNo={}, testCode={}",
                        record.getSpecimenNo(), record.getTestCode());
                rlIntervalTestTempRepository.insertIntoTemp(
                        facilityId,
                        userId,
                        record.getTestCode(),
                        record.getGroupTestCode(),
                        record.getSpecimenNo(),
                        record.getSpecimenCollectDateTime(),
                        record.getSeqNo()
                );
            } else {
                log.debug("Record already exists for specimenNo={}, skipping insert", record.getSpecimenNo());
            }
        }
    }

    /**
     * Service method to retrieve previously registered specimen dates for a patient.
     *
     * @param patientId       The ID of the patient.
     * @param specimenNo      The current specimen number.
     * @param sectionCode     The section code related to the test.
     * @param specRegDate     The registration date of the current specimen.
     * @return A list of maps where each map contains a specimen number and its corresponding formatted registration date.
     * @throws IllegalArgumentException if patientId, specimenNo, sectionCode, or specRegDate is null.
     */
    public List<Map<String, String>> previousDate(String patientId, String specimenNo, String sectionCode, LocalDateTime specRegDate) throws DataAccessException {
        List<Map<String, String>> formattedResults = new ArrayList<>();

        log.debug("Fetching previous specimen dates for patientId: {}, specimenNo: {}, sectionCode: {}, specRegDate: {}",
                patientId, specimenNo, sectionCode, specRegDate);

        List<Map<String, Object>> requestHeadersWithTestResults = rlRequestHeaderRepository
                .findRequestHeadersWithTestResults(patientId, specimenNo, sectionCode, specRegDate);

        if (requestHeadersWithTestResults == null || requestHeadersWithTestResults.isEmpty()) {
            log.info("No previous specimen results found for patientId: {}", patientId);
            return formattedResults;
        }

        if (requestHeadersWithTestResults != null && !requestHeadersWithTestResults.isEmpty()) {
            for (Map<String, Object> record : requestHeadersWithTestResults) {
                Map<String, String> map = new LinkedHashMap<>();

                Object specimenNoObj = record.get("SPECIMEN_NO");
                Object specRegDateTimeObj = record.get("SPEC_REGD_DATE_TIME");

                String specimenNoStr = specimenNoObj != null ? specimenNoObj.toString() : "";

                String formattedDate = "";
                if (specRegDateTimeObj instanceof java.sql.Timestamp) {
                    formattedDate = convertDateFormat(((java.sql.Timestamp) specRegDateTimeObj).toLocalDateTime());
                } else if (specRegDateTimeObj instanceof java.util.Date) {
                    formattedDate = convertDateFormat(
                            ((java.util.Date) specRegDateTimeObj).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                    );
                } else if (specRegDateTimeObj != null) {
                    formattedDate = specRegDateTimeObj.toString();
                }

                map.put(specimenNoStr, formattedDate);
                formattedResults.add(map);
            }
        }
        return formattedResults;
    }

    @Override
    public void removeReleasedTestCodesFromRegistration(SubmitRegistrationRequestDTO registrationRequestDTO) {
            if(registrationRequestDTO.getSpecimenNo() == null) return;
            List<TestCodesDTO> unReleasedTestCodes = new ArrayList<>();
            String specimenNo = registrationRequestDTO.getSpecimenNo();
            registrationRequestDTO.getTestCode().forEach(test -> {
              boolean  testCodeExist =  rlTestResultRepository.existsBySpecimenNoAndGroupOrTest(specimenNo, test.getTestCode(),test.getTestCode());
               if(!testCodeExist) {
                   unReleasedTestCodes.add(test);
               }
            });
            registrationRequestDTO.setTestCode(unReleasedTestCodes);

    }

    /**
     * Validates the numeric prefix for each {@link TestCodesDTO} in the provided list.
     * <p>
     * A numeric prefix is considered invalid if it is non-empty and not one of the allowed symbols: '+', '<', '>', or '-',
     * while the corresponding test code supports numeric result entry.
     *
     * @param testCodesDTO the list of test code DTOs to validate
     * @param sectionCode the section code used to retrieve test code metadata
     * @param languageId the language ID used for fetching localized error messages
     * @throws BusinessException if an invalid numeric prefix is found for a test that supports numeric results
     */
    @Override
    public void validateNumericPrefix(List<TestCodesDTO> testCodesDTO, String sectionCode, String languageId) throws BusinessException  {
        for (TestCodesDTO dto : testCodesDTO) {
            log.debug("Validating numeric prefix for testCode: {}", dto.getTestCode());
            TestCodeDto testCodeDto = getTestCodeDto(dto.getTestCode(), sectionCode, languageId);
            String resultText = testCodeDto.getNumericResultYn();
            if (resultText != null && org.apache.commons.lang3.StringUtils.isNotBlank(dto.getNumericPrefix()) && !Arrays.asList("+", "<", ">", "-").contains(dto.getNumericPrefix())) {
                String errorMessage = ErrorCodes.ERROR_RL1070 + " - " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1070, languageId);
                log.error("Invalid numeric prefix '{}' found for testCode: {}. Error: {}", dto.getNumericPrefix(), dto.getTestCode(), errorMessage);
                throw new BusinessException(ErrorCodes.ERROR_RL1070, errorMessage);
            }
        }
    }

    /**
     * Retrieves test code details from the repository based on the provided test code,
     * section code, and language ID.
     *
     * @param testCode the test code to look up
     * @param sectionCode the section code to filter the test details
     * @param languageId the language ID to fetch localized test information
     * @return the {@link TestCodeDto} containing test details
     * @throws BusinessException if no test details are found for the given parameters
     */
    TestCodeDto getTestCodeDto(String testCode, String sectionCode, String languageId) throws DataAccessException {
        log.info("Fetching test details for testCode: {}, sectionCode: {}, languageId: {}", testCode, sectionCode, languageId);
        TestCodeDto testCodeDto = rlTestCodeLangVWRepository.findTestDetails(testCode, sectionCode, languageId);
        if (testCodeDto == null) {
            log.error("Invalid Test Code: {} for sectionCode: {} and languageId: {}", testCode, sectionCode, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), "Invalid Test Code");
        }
        log.info("Successfully retrieved test details for testCode: {}", testCode);
        return testCodeDto;
    }

    /**
     * Checks whether a user is allowed to access confidential test results.
     *
     * @param callingForm the source form making the request (RESULT, FRF, or SRF)
     * @param userId the user identifier
     * @param testCode the test code being accessed
     * @param sectionCode the section code
     * @param facilityId the facility identifier
     * @param languageId the language used for error messages
     * @throws DataAccessException if a database access issue occurs
     * @throws BusinessException if the test is confidential and the user lacks access
     */
    public void checkConfidentialAccess(String callingForm, String userId, String testCode,
                                        String sectionCode, String facilityId, String languageId) throws DataAccessException {

        log.debug("Checking confidential access for userId={}, testCode={}, callingForm={}", userId, testCode, callingForm);

        if (callingForm.equalsIgnoreCase(RESULT_CALLING_FUNCTION)
                || callingForm.equalsIgnoreCase(FIRST_LEVEL_CALLING_FUNCTION)
                || callingForm.equalsIgnoreCase(SECOND_LEVEL_CALLING_FUNCTION)) {

            Map<String, Object> groupTestCheck = testCodeRepository.getConfidentialTestDetails(testCode);

            String groupTestYn = groupTestCheck.get("groupTestYn") != null
                    ? groupTestCheck.get("groupTestYn").toString()
                    : null;

            String confidentialYn = groupTestCheck.get("confidentialTestYn") != null
                    ? groupTestCheck.get("confidentialTestYn").toString()
                    : null;

            if (groupTestYn == null && confidentialYn == null) {
                log.error("Invalid test code: {}", testCode);
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Invalid test code");
            }

            if (YesOrNoValue.YES.getValue().equalsIgnoreCase(groupTestYn)) {
                List<String> subTests = rlGroupTestDetailRepository.getSubTests(testCode);
                for (String eachTest : subTests) {
                    confidentialYn = testCodeRepository.checkConfidential(eachTest);
                    if (YesOrNoValue.YES.getValue().equalsIgnoreCase(confidentialYn)) {
                        break; // at least one subtest is confidential
                    }
                }
            }

            if (YesOrNoValue.YES.getValue().equalsIgnoreCase(confidentialYn)) {
                String viewConfidentialResult = userDepartmentRepository.viewConfidentialTestValue(
                        sectionCode, facilityId, userId
                );

                if (!YesOrNoValue.YES.getValue().equalsIgnoreCase(viewConfidentialResult)) {
                    log.error("User {} not authorized to view confidential result for test {}", userId, testCode);
                    String errorMessage = ErrorCodes.ERROR_RL7798+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7798,languageId);
                    log.error(ErrorCodes.ERROR_RL7798, errorMessage);
                    throw new BusinessException(ErrorCodes.ERROR_RL7798, errorMessage);
                }
            }
        }

        log.debug("Confidential access check passed for testCode={} and userId={}", testCode, userId);
    }
}

