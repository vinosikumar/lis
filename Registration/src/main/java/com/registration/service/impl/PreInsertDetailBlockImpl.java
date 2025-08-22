package com.registration.service.impl;

import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.BlInterfaceDetailsDTO;
import com.registration.dto.ListOfTestCodeDTO;
import com.registration.dto.OrderCatalogForTestCodeDescriptionDTO;
import com.registration.dto.PreInsertDetailBlockDTO;
import com.registration.dto.ReferredRequestDto;
import com.registration.dto.RlRequestDetailDto;
import com.registration.dto.ServPanelDetailsRequestDTO;
import com.registration.dto.SubmitRegistrationRequestDTO;
import com.registration.dto.TestCodeLangDTO;
import com.registration.dto.TestCodesDTO;
import com.registration.dto.UpdateIntervalDTO;
import com.registration.dto.UpdateRecordForCompletion;
import com.registration.enums.EpisodeType;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.exception.InvalidInputException;
import com.registration.model.*;
import com.registration.model.compositekeys.RlDiffResultHdrId;
import com.registration.model.compositekeys.RlReferredSpecimensId;
import com.registration.model.compositekeys.RlReticResultHdrId;
import com.registration.model.compositekeys.RlTestResultId;
import com.registration.repository.*;
import com.registration.service.InsertReflexTestService;
import com.registration.service.PopulateOrderTestService;
import com.registration.service.PostFormsCommitService;
import com.registration.service.PreInsertDetailBlock;
import com.registration.service.PreInsertHeaderService;
import com.registration.service.RegistrationService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;


import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;

import static com.registration.constant.NumberConstants.*;

/**
 * Implementation of the PreInsertDetailBlock interface that handles pre-insertion processing
 * for test registration details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PreInsertDetailBlockImpl implements PreInsertDetailBlock {

    private final BdUnitTestDtlRepository bdUnitTestDtlRepository;
    private final InsertReflexTestService insertReflexTestService;
    private final PostFormsCommitService postFormsCommitService;
    private final ApiEndpoints apiEndpoints;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final RegistrationService registrationService;
    private final OrOrderLineRepository orderLineRepository;
    private final InstrumentLabelPrintRepository instrumentLabelPrintRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final JdbcTemplate jdbcTemplate;
    private final OrderLineHistoryRepository orderLineHistoryRepository;
    private final OrOrderCatalogRepository orOrderCatalogRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;
    private final OperationalModulesRepository operationalModulesRepository;
    private final BdLabScreenTestDtlRepository bdLabScreenTestDtlRepository;
    private final BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    private final BtLabScreenGroupDtlRepository btLabScreenGroupDtlRepository;
    private final BtLabScreenTestDtlRepository btLabScreenTestDtlRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    private final TestCodeRepository testCodeRepository;
    private final RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    private final RlRequestDetailRepository rlRequestDetailRepository;
    private final RlDiffResultHdrRepository rlDiffResultHdrRepository;
    private final RlDiffRefHdrRepository rlDiffRefHdrRepository;
    private final RlReticResultHdrRepository rlReticResultHdrRepository;
    private final RlReticRefHdrRepository rlReticRefHdrRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final RlIntervalTestSpecimenRepository rlIntervalTestSpecimenRepository;
    private final PopulateOrderTestService populateOrderTestService;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final PreInsertHeaderService preInsertHeaderService;
    private final RlDupTestInsertRepository rlDupTestInsertRepository;
    private final ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
    private final RlReferredSpecimensRepository rlReferredSpecimensRepository;
    private  final EntityManager entityManager;
    private final ReferInTestCodeRepository referInTestCodeRepository;
    private final TissueDescTypeRepository tissueDescTypeRepository;
    private final HelperService helperService;



    public static final String CHARGE_STAGE_ORD = "ORD";
    public static final String CHARGE_STAGE_REG = "REG";
    public static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String APPLICATION_VERSION = "4.1";
    private final HttpServletRequest request;


    /**
     * Retrieves an error message based on the error code and language ID.
     *
     * @param errorCode The error code to look up
     * @param languageId The language ID for the error message
     * @return The error message text, or a default message if lookup fails
     */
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
     * Counts the number of valid components for a group test.
     *
     * @param groupTestCode The group test code to check
     * @return The count of valid group test components
     */
    int countValidGroupTestComponents(String groupTestCode) {
        return rlGroupTestDetailRepository.countValidGroupTestComponents(groupTestCode);
    }

    /**
     * Procedure : PRE-INSERT DETAILBLK
     * Processes the pre-insertion details for test registration.
     * This method handles various aspects of test registration including order validation,
     * test status checks, and database updates.
     *
     * @param registrationRequestDTO The registration request containing test details
     * @param value The test code information
     * @param languageId The language ID for messages
     * @return PreInsertDetailBlockDTO containing processed registration details
     * @throws IOException If there are issues with API calls
     * @throws InterruptedException If the process is interrupted
     * @throws ParseException If there are date parsing issues
     */
    @Transactional
    public PreInsertDetailBlockDTO processPreInsert(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, int lineNo) throws IOException, InterruptedException, ParseException {
        PreInsertDetailBlockDTO preInsertDetailBlockDTO = new PreInsertDetailBlockDTO();
        String vOrderedYn = YesOrNoValue.NO.getValue();
        String chargeStage = null;
        String bdOrderTestYn = YesOrNoValue.YES.getValue();
        String includeSuspendTestYn = YesOrNoValue.YES.getValue();
        String orderTestYn;
        RequestHeader requestHeaderDetail = rlRequestHeaderRepository.findBySpecimenNo(Long.valueOf(registrationRequestDTO.getSpecimenNo()));
        String billYnFromRequestHeaderTable = requestHeaderDetail.getBill();
        String allowDuplicateTestInRgn = rlSectionCtlRepository.getAllowDuplicateTestInRegistered(registrationRequestDTO.getOperatingFacilityId(), registrationRequestDTO.getSectionCode());
        ServPanelDetailsRequestDTO requestDTO = new ServPanelDetailsRequestDTO();
        HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndHmcYn = ndHmcYnResponse.body();
        Map<String, Object> screeenUnitsMap = registrationService.getScreenUnitDetails(registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getOperatingFacilityId());
        String unitNumber = screeenUnitsMap.get("unitNumber") != null ? screeenUnitsMap.get("unitNumber").toString() : null;
        String productCode = screeenUnitsMap.get("productCode") != null ? screeenUnitsMap.get("productCode").toString() : null;
        vOrderedYn = checkIfTestIsBDTest(registrationRequestDTO, value, bdOrderTestYn, vOrderedYn, unitNumber, productCode, preInsertDetailBlockDTO);
        orderTestYn = setOrderTestFlag(registrationRequestDTO, vOrderedYn);
        String donorSpecimenYn = YesOrNoValue.NO.getValue();
        String processDateYn = testCodeRepository.findProcessDateYnByTestCode(value.getTestCode());

        if (!YesOrNoValue.YES.getValue().equals(processDateYn)) {
            ZonedDateTime localZonedDateTime = ZonedDateTime.now();
//			ZonedDateTime utcZonedDateTime = localZonedDateTime.withZoneSameInstant(ZoneId.of("UTC"));
            LocalDateTime utcDateTime = localZonedDateTime.toLocalDateTime();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT);
            String formattedString = utcDateTime.format(formatter);
            LocalDateTime finalDateTime = LocalDateTime.parse(formattedString, formatter);
//			LocalDateTime finalDateTime2 = finalDateTime.truncatedTo(ChronoUnit.SECONDS);
            preInsertDetailBlockDTO.setProcessDate(finalDateTime);
        }

        String groupTestYn = testCodeRepository.findGroupTestYnByTestCode(value.getTestCode());
        preInsertDetailBlockDTO.setGroupTestYn(groupTestYn);

        String referredTestYn = referredTestCodeAndDescriptionRepository.getReferredTest(registrationRequestDTO.getOrderedFacilityId(), value.getTestCode());
        if(referredTestYn == null){
            referredTestYn = "N";
        }
        preInsertDetailBlockDTO.setReferredTestYn(referredTestYn);

        Map<String, Object> interfaceCheckInstallMap = registrationService.interfaceCheckInstall(registrationRequestDTO.getOperatingFacilityId());
        String BL_INSTALLED = interfaceCheckInstallMap.get("BL_INSTALLED")!=null?interfaceCheckInstallMap.get("BL_INSTALLED").toString():"N";
        String BL_INTERFACED = interfaceCheckInstallMap.get("BL_INTERFACED")!=null?interfaceCheckInstallMap.get("BL_INTERFACED").toString():"N";
        String shouldBillYn = "N";
        preInsertDetailBlockDTO.setBillYn(YesOrNoValue.NO.getValue());

        preInsertDetailBlockDTO.setCancelledYn(YesOrNoValue.NO.getValue());
        Optional<TestCodeLangDTO> testCodeLangDTO = rlTestCodeLangVWRepository.findTestCodeDetails(value.getTestCode(), registrationRequestDTO.getSectionCode(), languageId);
        String ndStatus = testCodeLangDTO.map(TestCodeLangDTO::getNdStatus).orElse(null);
        getNdStatus(languageId, ndStatus, preInsertDetailBlockDTO);
        String systemDefinedYn = testCodeLangDTO.map(TestCodeLangDTO::getSystemDefinedYn).orElse(YesOrNoValue.NO.getValue());
        String systemDefinedInd = testCodeLangDTO.map(TestCodeLangDTO::getSystemDefinedInd).orElse("!!!");

        String mStat =  getTestCodeDesc(value.getTestCode(), systemDefinedInd, systemDefinedYn, registrationRequestDTO.getAddedFacilityId(), registrationRequestDTO.getPerformSiteCode() );

        if (YesOrNoValue.NO.getValue().equals(mStat) && registrationRequestDTO.getOrderId() != null) {
            includeSuspendTestYn = YesOrNoValue.NO.getValue();
        }
        preInsertDetailBlockDTO.setIncludeSuspendTestYn(includeSuspendTestYn);
        preInsertDetailBlockDTO.setSpecimenNo(registrationRequestDTO.getSpecimenNo());
        preInsertDetailBlockDTO.setSectionCode(registrationRequestDTO.getSectionCode());
        preInsertDetailBlockDTO.setPatientId(registrationRequestDTO.getPatientId());
        String ndGroupTestYn = testCodeLangDTO.map(TestCodeLangDTO::getGroupTestYn).orElse(null);
        int orderLineNo = value.getOrderLineNo() != null ? value.getOrderLineNo() : 0;
        if (orderLineNo == 0) {
            preInsertDetailBlockDTO.setMaxDtlLineNo(orderLineNo + 1);
            preInsertDetailBlockDTO.setLineNo(lineNo);
            log.info("Line No: {}", lineNo);
        }
        HttpSession session = request.getSession();
        insertBtRequest(registrationRequestDTO, languageId, value.getTestCode());
        String vOrderCatalog = getOrderCatalogFromTest(value.getTestCode());
        OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode = orOrderCatalogRepository.findOrderCatalogByCode(vOrderCatalog);
        Integer ndReOrderPeriod = Optional.ofNullable(orderCatalogByCode)
                .map(OrderCatalogForTestCodeDescriptionDTO::getChkForDuplBehindPeriod)
                .orElse(0);

        updatePatientReOrderTest(value.getTestCode(), ndReOrderPeriod, ndGroupTestYn, registrationRequestDTO.getPatientId(), registrationRequestDTO.getUser(), registrationRequestDTO.getOperatingFacilityId(), registrationRequestDTO.getWorkStationNo());
        Long duplicateTestCount = instrumentLabelPrintRepository.getDuplicateTests();

        insertDuplicateTestResult(registrationRequestDTO, value, languageId, testCodeLangDTO, allowDuplicateTestInRgn, systemDefinedYn, systemDefinedInd, includeSuspendTestYn, ndGroupTestYn, ndStatus, ndHmcYn, donorSpecimenYn, duplicateTestCount);
        processOperationModule(registrationRequestDTO, value, ndHmcYn, preInsertDetailBlockDTO);
        insertAnalyserRequest(registrationRequestDTO, value);
        insertReferredTestCode(registrationRequestDTO, value, testCodeLangDTO, orderCatalogByCode, preInsertDetailBlockDTO, orderTestYn, includeSuspendTestYn);
        String billedYn = (String) session.getAttribute("billedYn");
        billedYn = billedYn != null ? billedYn : "N";
        String orderCatalog = insertReflexTestService.getCatalogFromTests(value.getTestCode());
        String billed_yn = orOrderLineRepository.getBilledStatusByOrderId(registrationRequestDTO.getOrderId(), orderCatalog);
        preInsertDetailBlockDTO.setBilledYn(billed_yn);
        log.info("billedYn from session: {}", billed_yn);
        if (billed_yn != null) {
            if (billed_yn.equals("Y")) {
                preInsertDetailBlockDTO.setOrderLineNo(lineNo);
            }
        }

        Map<String, Object> billDetailsMap = orderLineHistoryRepository.getBillDetails(registrationRequestDTO.getOrderId(), registrationRequestDTO.getOrderTypeCode(), orderCatalog);
        String bill = billDetailsMap.get("bill")!=null? billDetailsMap.get("bill").toString():null;
        billedYn = billDetailsMap.get("billed")!=null?billDetailsMap.get("billed").toString():null;
        chargeStage = handleBlInterfaceErrorHandlerFororderCatalogBillYnYes(registrationRequestDTO, value, languageId, systemDefinedYn, systemDefinedInd, preInsertDetailBlockDTO, orderCatalogByCode, requestDTO, includeSuspendTestYn, ndStatus, bill, billYnFromRequestHeaderTable, lineNo);

        if(chargeStage!=null) {
            if (chargeStage.equalsIgnoreCase(CHARGE_STAGE_ORD) || chargeStage.equalsIgnoreCase(CHARGE_STAGE_REG)) {
                shouldBillYn = "Y";
            }
        }
        if(chargeStage == null){
            preInsertDetailBlockDTO.setBillTestYn(YesOrNoValue.NO.getValue());
        }else{
            preInsertDetailBlockDTO.setBillTestYn(YesOrNoValue.YES.getValue());
        }

        preInsertDetailBlockDTO.setBilledYn(billedYn);
        if (interfaceCheckInstallMap.containsKey("BL_INSTALLED") && interfaceCheckInstallMap.containsKey("BL_INTERFACED"))
        {
            if (BL_INSTALLED.equalsIgnoreCase(YesOrNoValue.YES.getValue()) && BL_INTERFACED.equalsIgnoreCase(YesOrNoValue.YES.getValue()) && shouldBillYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
                preInsertDetailBlockDTO.setBilledYn(YesOrNoValue.YES.getValue());
            }
        }
        updateOrderLineStatus(registrationRequestDTO, value, languageId, systemDefinedYn, systemDefinedInd, includeSuspendTestYn, preInsertDetailBlockDTO);
        handleIntervalTestInsertionOrUpdate(registrationRequestDTO, value);
        Map<String, Object> serviceDetails = getTestCodeDescForServDetails(value.getTestCode(), registrationRequestDTO.getSectionCode(), languageId, registrationRequestDTO, ndHmcYn);
        String billingServCode = serviceDetails.get("blngServCode")!=null?serviceDetails.get("blngServCode").toString():null;
        String servPanelInd =  serviceDetails.get("servPanelInd")!=null?serviceDetails.get("servPanelInd").toString():null;
        preInsertDetailBlockDTO.setServPanelInd(servPanelInd);
        preInsertDetailBlockDTO.setBlngServCode(billingServCode);

        return preInsertDetailBlockDTO;
    }

    /**
     * Returns the test status (vStat) based on test code and facility details.
     * Checks test status from appropriate repository or fallback service based on flags.
     *
     * @param testCode the test code
     * @param systemDefinedInd system indicator (e.g., "BTS_UNIT")
     * @param systemDefinedYn "Y" if system-defined, otherwise "N"
     * @param facilityId the facility ID
     * @param performSiteCode optional site code where test is performed
     * @return the test status (vStat) or "N" if not found
     */
    String getTestCodeDesc(String testCode, String systemDefinedInd, String systemDefinedYn, String facilityId, String performSiteCode) {
        Map<String, Object> testMap = new HashMap<>();
        Map<String, String> referMap = new HashMap<>();
        String status = YesOrNoValue.NO.getValue();

        if(systemDefinedYn!=null && systemDefinedInd!=null) {
            if (!systemDefinedYn.equalsIgnoreCase(YesOrNoValue.YES.getValue()) &&
                    !systemDefinedInd.equalsIgnoreCase(Variables.VAR_BTS_UNIT)) {

                if (performSiteCode == null) {
                    log.debug("Fetching test details for testCode: {}, facilityId: {}", testCode, facilityId);
                    testMap = referInTestCodeRepository.getTestDetails(facilityId, testCode);
                    status = testMap.get("vStat") != null ? testMap.get("vStat").toString() : null;

                    if (status == null) {
                        log.debug("vStat not found in getTestDetails, checking referOut service...");
                        referMap = populateOrderTestService.checkInReferOutForVStat(testCode, facilityId);
                        status = referMap.get("vStat") != null ? referMap.get("vStat").toString() : null;
                    }

                } else {
                    log.debug("Fetching test data with performSiteCode for testCode: {}, facilityId: {}, performSiteCode: {}",
                            testCode, facilityId, performSiteCode);
                    testMap = referInTestCodeRepository.getTestDataWhilePerformSiteNotNull(facilityId, testCode, performSiteCode);
                    status = testMap.get("vStat") != null ? testMap.get("vStat").toString() : null;

                    if (testMap == null || status == null) {
                        log.debug("vStat not found in site-specific test data, checking referOut service...");
                        referMap = populateOrderTestService.checkInReferOutForVStat(testCode, facilityId);
                        status = referMap.get("vStat") != null ? referMap.get("vStat").toString() : null;
                    }
                }
            }
        }

        return status;
    }




    /**
     * Handles the insertion or update of interval tests based on whether an order ID or specimen number is present.
     *
     * <p>
     * If {@code orderId} is null, a new interval test is inserted.<br>
     * If {@code orderId} is not null and {@code specimenNo} is null, an interval test is updated.
     * </p>
     *
     * @param registrationRequestDTO DTO containing registration details
     * @param value                  DTO containing the test code
     */
    void handleIntervalTestInsertionOrUpdate(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value) {
        log.info("Handling interval test for testCode: {}, orderId: {}, specimenNo: {}",
                value.getTestCode(), registrationRequestDTO.getOrderId(), registrationRequestDTO.getSpecimenNo());

        if (registrationRequestDTO.getOrderId() == null) {
            log.info("Inserting interval test for testCode: {}", value.getTestCode());
            insertIntervalTest(
                    registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null,
                    registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null,
                    value.getTestCode(),
                    1,
                    registrationRequestDTO.getOperatingFacilityId()
            );
        } else {
            String specimenNoNull;
            if (registrationRequestDTO.getSpecimenNo() == null) {
                specimenNoNull = YesOrNoValue.YES.getValue();
            } else {
                specimenNoNull = YesOrNoValue.NO.getValue();
            }

            if (YesOrNoValue.YES.getValue().equals(specimenNoNull)) {
                log.info("Updating interval test for testCode: {}", value.getTestCode());
                updateIntervalTest(
                        registrationRequestDTO.getSpecimenNo(),
                        registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null,
                        value.getTestCode(),
                        1L,
                        registrationRequestDTO.getOperatingFacilityId(),
                        registrationRequestDTO.getOrderId(),
                        registrationRequestDTO.getOrderTypeCode());
            }
        }

        log.info("Finished handling interval test for testCode: {}", value.getTestCode());
    }


    /**
     * Retrieves and sets cancellation status for a test based on the provided {@code ndStatus}.
     *
     * <p>
     * If the status is either 'S' (Suspended) or 'N' (Not performed), this method checks the cancellation code
     * using {@code checkCancelCodeForSuspend()} and updates the {@link PreInsertDetailBlockDTO} accordingly.
     * If the cancellation status is invalid or not found, a {@link BusinessException} is thrown.
     * </p>
     *
     * @param languageId             the language identifier for error messages
     * @param ndStatus               the ND status to evaluate (e.g., "S" or "N")
     * @param preInsertDetailBlockDTO the DTO to update with cancellation info
     * @throws IOException           if an I/O error occurs
     * @throws InterruptedException  if the thread is interrupted
     */
    void getNdStatus(String languageId, String ndStatus, PreInsertDetailBlockDTO preInsertDetailBlockDTO) throws IOException, InterruptedException {
        log.info("Checking ND status: {}", ndStatus);

        String status;
        String longDesc;
        String vCancelCode;

        if (Arrays.asList(Variables.VAR_S, Variables.VAR_N).contains(ndStatus)) {
            Map<String, Object> cancelResult = checkCancelCodeForSuspend();
            status = cancelResult.get("vStat") != null ? cancelResult.get("vStat").toString() : null;
            vCancelCode = cancelResult.get("vCancelCode") != null ? cancelResult.get("vCancelCode").toString() : null;
            longDesc = cancelResult.get("vLongDesc") != null ? cancelResult.get("vLongDesc").toString() : null;

            if (YesOrNoValue.YES.getValue().equals(status)) {
                log.info("ND status is cancellable. Setting cancellation info for test.");
                preInsertDetailBlockDTO.setCancelledYn(YesOrNoValue.YES.getValue());
                preInsertDetailBlockDTO.setCancelCode(vCancelCode);
                preInsertDetailBlockDTO.setCancelledReason(longDesc);
            } else {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, languageId);
                log.error("ND status check failed. Throwing exception with error code: {}", ErrorCodes.ERROR_RL7034);
                throw new BusinessException(ErrorCodes.ERROR_RL7034,
                        ErrorCodes.ERROR_RL7034 + "- " + errorMessage);
            }
        }
    }


    /**
     * Handles insertion of duplicate test results based on request check and duplicate test count.
     *
     * <p>
     * If the request check equals 'R', the test is inserted along with associated headers.
     * Otherwise, if duplicate test count is greater than 0, it inserts results for duplicate tests.
     * </p>
     *
     * @param registrationRequestDTO     the registration request data
     * @param value                      the test code information
     * @param languageId                 the language ID for error messages
     * @param testCodeLangDTO            optional test code language DTO for retrieving additional info
     * @param allowDuplicateTestInRgn    whether duplicate tests are allowed
     * @param systemDefinedYn            system-defined flag
     * @param systemDefinedInd           system-defined indicator
     * @param includeSuspendTestYn       whether to include suspended tests
     * @param ndGroupTestYn              group test flag
     * @param ndStatus                   ND status
     * @param ndHmcYn                    ND HMC flag
     * @param donorSpecimenYn            donor specimen flag
     * @param duplicateTestCount         the count of duplicate tests
     * @throws ParseException if parsing fails during test insertion
     */
    void insertDuplicateTestResult(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, Optional<TestCodeLangDTO> testCodeLangDTO, String allowDuplicateTestInRgn, String systemDefinedYn, String systemDefinedInd, String includeSuspendTestYn, String ndGroupTestYn, String ndStatus, String ndHmcYn, String donorSpecimenYn, Long duplicateTestCount) throws ParseException {
        log.info("Inserting duplicate test result for testCode: {}, specimenNo: {}", value.getTestCode(), registrationRequestDTO.getSpecimenNo());
        RequestHeader requestDetails = rlRequestHeaderRepository.findBySpecimenNo(Long.valueOf(registrationRequestDTO.getSpecimenNo()));
        String requestCheck = requestDetails != null ? requestDetails.getRequestCheck() : null;
        if (Variables.VAR_R.equals(requestCheck)) {
            log.info("Request check is 'R'. Proceeding with reflex test result insertion and headers.");
            Integer seqNo = testCodeLangDTO.map(TestCodeLangDTO::getSeqNo).orElse(null);
            String patientMarker = testCodeLangDTO.map(TestCodeLangDTO::getPatientMarkerYn).orElse(null);
            insertRlTestResult(allowDuplicateTestInRgn, systemDefinedYn, systemDefinedInd, includeSuspendTestYn, registrationRequestDTO, value.getTestCode(), ndGroupTestYn, ndStatus, ndHmcYn, donorSpecimenYn, duplicateTestCount, seqNo != null ? Long.valueOf(seqNo) : null, patientMarker);
            insertRLDiffResultHdr(value.getGroupTestYn(), value.getTestCode(), registrationRequestDTO.getPatientId(), registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getOperatingFacilityId(), registrationRequestDTO.getWorkStationNo(), registrationRequestDTO.getSpecRegdDateTime(), registrationRequestDTO.getUser());
            insertRlReticResultHdr(registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null, value.getTestCode(), registrationRequestDTO.getPatientId(), registrationRequestDTO.getOperatingFacilityId(), registrationRequestDTO.getSpecimenNo());
        } else if (duplicateTestCount > 0) {
            log.info("Duplicate test count is greater than 0. Inserting duplicate test results.");
            insRlTestResForDupTest(registrationRequestDTO.getPatientId(), registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getSectionCode(), List.of(value.getTestCode()), registrationRequestDTO.getOperatingFacilityId(), languageId);
        }
    }

    /**
     * Updates the order line status based on system-defined flags and suspension conditions.
     *
     * @param registrationRequestDTO  DTO containing registration request details
     * @param value                   Test code details
     * @param languageId              Language ID for localized messages
     * @param systemDefinedYn         Indicates if the test is system-defined
     * @param includeSuspendTestYn    Flag to determine if suspended tests should be included
     * @param preInsertDetailBlockDTO DTO containing cancellation-related details
     * @throws IOException            If an I/O error occurs
     * @throws InterruptedException   If the operation is interrupted
     */
    void updateOrderLineStatus(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, String systemDefinedYn, String systemDefinedInd, String includeSuspendTestYn, PreInsertDetailBlockDTO preInsertDetailBlockDTO) throws IOException, InterruptedException {
        log.info("Updating order line status for testCode: {}", value.getTestCode());
        if(!YesOrNoValue.YES.getValue().equals(systemDefinedYn) && !Variables.VAR_BTS_UNIT.equals(systemDefinedInd)) {
            if (registrationRequestDTO.getOrderId() != null) {
                if (YesOrNoValue.YES.getValue().equals(includeSuspendTestYn)) {
                    log.info("includeSuspendTestYn is YES. Proceeding with updateOrderLineStatusRequest.");
                    updateOrderLineStatusRequest(registrationRequestDTO, value, languageId, preInsertDetailBlockDTO);
                } else {
                    log.info("includeSuspendTestYn is not YES. Proceeding with updateOrderLineStatusCan.");
                    updateOrderLineStatusCan(registrationRequestDTO, value, languageId);
                }
            }
        }
    }

    /**
     * Updates the order line status to 'cancelled' if the order status is valid.
     *
     * @param registrationRequestDTO DTO containing registration and order information
     * @param value                  Test code information
     * @param languageId             Language ID for fetching localized error messages
     * @throws IOException           If an I/O error occurs during processing
     * @throws InterruptedException  If the operation is interrupted
     */
    void updateOrderLineStatusCan(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId) throws IOException, InterruptedException {
        log.info("Attempting to update order line status (cancel) for testCode: {}, orderId: {}", value.getTestCode(), registrationRequestDTO.getOrderId());
        String validYn;
        String vOrderStatusType = Variables.VAR_APPLICATION_VERSION.equals(registrationRequestDTO.getApplicationVersion()) ? NUM_96 : NUM_99;
        log.info("Determining order status type: {}", vOrderStatusType);
        Map<String, String> statusCheck = checkOrderStatusCode(vOrderStatusType);
        validYn = statusCheck.get("validYn");
        String orderStatusCode = statusCheck.get("statusCode");
        log.info("Order status validation result: validYn = {}", validYn);
        if (YesOrNoValue.YES.getValue().equals(validYn)) {
            updateOrderLineStatusCan(registrationRequestDTO.getOrderId(), registrationRequestDTO.getOrderTypeCode(), value.getTestCode(), registrationRequestDTO.getCancelledReason(), orderStatusCode, registrationRequestDTO.getUser(), registrationRequestDTO.getOperatingFacilityId());
        } else {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
            log.error("Invalid order status. Cannot cancel. Error: {}", errorMessage);
            throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL3244 + "- " + errorMessage
            );
        }
    }

    /**
     * Updates the order line status to the specified status code when valid for suspended tests.
     *
     * @param registrationRequestDTO DTO containing registration and order details
     * @param value                  Test code information
     * @param languageId             Language ID used to retrieve localized error messages
     * @param preInsertDetailBlockDTO DTO containing cancellation details if applicable
     * @throws BusinessException if the order status is not valid for update
     */
    void updateOrderLineStatusRequest(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, PreInsertDetailBlockDTO preInsertDetailBlockDTO) {
        log.info("Initiating updateOrderLineStatusRequest for testCode: {}, orderId: {}", value.getTestCode(), registrationRequestDTO.getOrderId());

        String validYn;
        String vOrderStatusType = Variables.VAR_APPLICATION_VERSION.equals(registrationRequestDTO.getApplicationVersion()) ? NUM_25 : NUM_20;
        log.info("Determined order status type: {}", vOrderStatusType);

        Map<String, String> statusCheck = checkOrderStatusCode(vOrderStatusType);
        validYn = statusCheck.get("validYn");
        String mordStatus = statusCheck.get("statusCode");
        log.info("Order status validation result: validYn = {}, statusCode = {}", validYn, mordStatus);


        if (YesOrNoValue.YES.getValue().equals(validYn)) {
            log.info("Valid status. Proceeding with order line status update.");
            updateOrderLineStatusRequest(
                    registrationRequestDTO.getSpecimenNo(),
                    registrationRequestDTO.getOrderId(),
                    registrationRequestDTO.getOrderTypeCode(),
                    value.getTestCode(),
                    mordStatus,
                    preInsertDetailBlockDTO.getCancelledReason(),
                    registrationRequestDTO.getUser(),
                    registrationRequestDTO.getWorkStationNo()
            );
        } else {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
            log.error("Invalid order status. Cannot update. Error: {}", errorMessage);
            throw new BusinessException(
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL3244 + "- " + errorMessage
            );
        }
    }

    /**
     * Handles the billing interface error processing when the order catalog billing flag is set to YES.
     * Retrieves billing interface installation details and delegates to billing stage validation and processing.
     *
     * @param registrationRequestDTO DTO containing registration and order information
     * @param value                  DTO containing test code details
     * @param languageId             Language identifier for localized messages
     * @param systemDefinedYn        Indicator if the test is system-defined
     * @param systemDefinedInd       Additional system-defined indicator
     * @param preInsertDetailBlockDTO DTO holding pre-insert detail block information
     * @param orderCatalogByCode     DTO with order catalog description for the test
     * @param requestDTO             DTO for service/panel details
     * @param includeSuspendTestYn   Flag indicating whether suspended tests are included
     * @param ndStatus               Status of the test (e.g., suspended, normal)
     * @throws IOException           If an I/O error occurs
     * @throws InterruptedException  If the thread is interrupted during execution
     */
    private String handleBlInterfaceErrorHandlerFororderCatalogBillYnYes(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, String systemDefinedYn, String systemDefinedInd, PreInsertDetailBlockDTO preInsertDetailBlockDTO, OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode, ServPanelDetailsRequestDTO requestDTO, String includeSuspendTestYn, String ndStatus, String billYn, String headerBlkBill, Integer lineNo) throws IOException, InterruptedException {
        log.info("Handling BL interface error for patientId: {}, testCode: {}", registrationRequestDTO.getPatientId(), value.getTestCode());
        Map<String, Object> interfaceCheckInstallMap = registrationService.interfaceCheckInstall(registrationRequestDTO.getOperatingFacilityId());
        String blInstalled = interfaceCheckInstallMap.get("BL_INSTALLED") != null ? interfaceCheckInstallMap.get("BL_INSTALLED").toString() : null;
        String blInterface = interfaceCheckInstallMap.get("BL_INTERFACED") != null ? interfaceCheckInstallMap.get("BL_INSTALLED").toString() : null;
        log.info("BL Interface check result - BL_INSTALLED: {}, BL_INTERFACED: {}", blInstalled, blInterface);
        String chargeStage = validateAndProcessBillingStage(registrationRequestDTO, value, languageId, systemDefinedYn, systemDefinedInd, preInsertDetailBlockDTO, orderCatalogByCode, requestDTO, includeSuspendTestYn, ndStatus, blInstalled, blInterface, billYn, headerBlkBill, lineNo);
        log.info("Completed BL interface error handling for testCode: {}", value.getTestCode());
        return  chargeStage;
    }

    /**
     * Validates billing prerequisites and processes billing stage for the given test code and registration data.
     * This includes checks for BL interface, system-defined flags, and order-level test flags.
     * If all conditions are satisfied, it processes billing and charge stage details.
     *
     * @param registrationRequestDTO DTO containing registration and order information
     * @param value                  DTO containing test code details
     * @param languageId             Language identifier for localized messages
     * @param systemDefinedYn        Indicator if the test is system-defined
     * @param systemDefinedInd       Additional system-defined indicator
     * @param preInsertDetailBlockDTO DTO holding pre-insert detail block information
     * @param orderCatalogByCode     DTO with order catalog description for the test
     * @param requestDTO             DTO for service/panel details
     * @param includeSuspendTestYn   Flag indicating whether suspended tests are included
     * @param ndStatus               Status of the test (e.g., suspended, normal)
     * @param blInstalled            Indicator whether the BL system is installed
     * @param blInterface            Indicator whether the BL system is interfaced
     * @throws IOException           If an I/O error occurs
     * @throws InterruptedException  If the thread is interrupted during execution
     */
    String validateAndProcessBillingStage(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, String systemDefinedYn, String systemDefinedInd, PreInsertDetailBlockDTO preInsertDetailBlockDTO, OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode, ServPanelDetailsRequestDTO requestDTO, String includeSuspendTestYn, String ndStatus, String blInstalled, String blInterface, String billYn, String headerBlkBill, Integer lineNo) throws IOException, InterruptedException {
        log.info("Validating billing stage for patientId: {}, testCode: {}", registrationRequestDTO.getPatientId(), value.getTestCode());
        String chargeStage = null;
        if (YesOrNoValue.YES.getValue().equals(blInstalled) &&
                YesOrNoValue.YES.getValue().equals(blInterface) &&
                YesOrNoValue.YES.getValue().equals(headerBlkBill) &&
                !YesOrNoValue.YES.getValue().equals(systemDefinedYn) &&
                !Variables.VAR_BTS_UNIT.equals(systemDefinedInd) &&
                (registrationRequestDTO.getOrderId() != null &&
                        YesOrNoValue.YES.getValue().equals(preInsertDetailBlockDTO.getOrderTestYn()) &&
                        (YesOrNoValue.YES.getValue().equals(billYn)))) {
            log.info("BL installation and interface are active. Proceeding with billing logic.");
            String orderCatalogBillYn = orderCatalogByCode.getBill();
            if (YesOrNoValue.YES.getValue().equals(orderCatalogBillYn)) {
                chargeStage = fetchAndValidateOrderCatalogDetails(registrationRequestDTO, value, requestDTO);
                log.info("Fetched and validated order catalog details. Charge stage updated to: {}", chargeStage);
            }
            processBillingAndChargeStageDetails(registrationRequestDTO, value, languageId, preInsertDetailBlockDTO, chargeStage, requestDTO, includeSuspendTestYn, ndStatus, lineNo);
            log.info("Billing and charge stage processing completed for testCode: {}", value.getTestCode());
        }
        return  chargeStage;
    }

    /**
     * Fetches and validates order catalog details for a given test code and episode number.
     * If an error code or error text is returned in the catalog details, the BL interface error handler is triggered.
     *
     * @param registrationRequestDTO DTO containing registration and episode information
     * @param value                  DTO containing the test code
     * @param requestDTO             DTO for service/panel details used in error handling
     * @return                       The charge stage retrieved from catalog details
     * @throws IOException           If an I/O error occurs
     * @throws InterruptedException  If the thread is interrupted
     */
    String fetchAndValidateOrderCatalogDetails(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, ServPanelDetailsRequestDTO requestDTO) throws IOException, InterruptedException {
        log.info("Fetching order catalog details for testCode: {}, episodeNo: {}", value.getTestCode(), registrationRequestDTO.getEpisodeNo());
        String chargeStage;
        Map<String, Object> catalogDetails = getOrderCatalogDtls(value.getTestCode(), registrationRequestDTO.getEpisodeType());
        chargeStage = catalogDetails.get("chargingStage") != null ? catalogDetails.get("chargingStage").toString() : null;
        String errorCode = catalogDetails.get("errorCode") != null ? catalogDetails.get("errorCode").toString() : null;
        String errorText = catalogDetails.get("errorText") != null ? catalogDetails.get("errorText").toString() : null;
        if (errorCode != null || errorText != null) {
            log.error("Catalog details returned errorCode: {}, errorText: {}. Triggering BL interface error handler.", errorCode, errorText);
            blInterfaceErrorHandler(requestDTO);
        }
        log.info("Charge stage fetched for testCode {}: {}", value.getTestCode(), chargeStage);
        return chargeStage;
    }

    /**
     * Processes billing and charge stage details for a test code in a registration request.
     * Determines if the test should be billed based on charge stage and episode type.
     * Handles billing interface processing and triggers error handler if necessary.
     *
     * @param registrationRequestDTO DTO containing registration request details
     * @param value                  DTO containing test code information
     * @param languageId             Language identifier for error messages
     * @param preInsertDetailBlockDTO DTO for setting billing-related flags
     * @param chargeStage            Charge stage for billing logic
     * @param requestDTO             Request DTO for panel/service details
     * @param includeSuspendTestYn   Flag indicating if suspended tests should be included
     * @param ndStatus               ND status of the test
     * @throws IOException           If an I/O error occurs
     * @throws InterruptedException  If the thread is interrupted
     */
    void processBillingAndChargeStageDetails(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, PreInsertDetailBlockDTO preInsertDetailBlockDTO, String chargeStage, ServPanelDetailsRequestDTO requestDTO, String includeSuspendTestYn, String ndStatus, Integer lineNo) throws IOException, InterruptedException {
        log.info("Processing billing and charge stage details for testCode: {}, specimenNo: {}", value.getTestCode(), registrationRequestDTO.getSpecimenNo());
        String shouldBillYn = "N";
        String perfPhysicianId;
        shouldBillYn = YesOrNoValue.NO.getValue();
        if (Variables.VAR_ORD.equals(chargeStage) || Variables.VAR_REG.equals(chargeStage)) {
            shouldBillYn = YesOrNoValue.YES.getValue();
        }
        if (chargeStage == null) {
            preInsertDetailBlockDTO.setBillTestYn(YesOrNoValue.NO.getValue());
        } else {
            preInsertDetailBlockDTO.setBillTestYn(YesOrNoValue.YES.getValue());
        }


        if ((Variables.VAR_I.equals(registrationRequestDTO.getEpisodeType()) || Variables.VAR_O.equals(registrationRequestDTO.getEpisodeType()) || Variables.VAR_H.equals(registrationRequestDTO.getEpisodeType()) || (Variables.VAR_R.equals(registrationRequestDTO.getEpisodeType())))) {
            log.info("Fetching request details for billing processing...");
            Object[] details = rlRequestDetailRepository.findRequestDetailsByCriteria(registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null, registrationRequestDTO.getOperatingFacilityId(), value.getTestCode());
            perfPhysicianId = rlRequestHeaderRepository.getPerfPhysicianId(registrationRequestDTO.getSpecimenNo());
            log.info("Performing billing interface processing for physicianId: {}", perfPhysicianId);
            HttpSession session = request.getSession();
            Long specimenNo = registrationRequestDTO.getSpecimenNo()!=null? Long.valueOf(registrationRequestDTO.getSpecimenNo()) :null;
            processBillingInterfaceDetails(registrationRequestDTO, value, languageId, preInsertDetailBlockDTO, chargeStage, requestDTO, includeSuspendTestYn, ndStatus, perfPhysicianId, shouldBillYn,session, lineNo);

            if (chargeStage != null) {
                log.info("Updating record for charge stage...");
                Map<String, Object> responseMap = blUpdInt(registrationRequestDTO.getOperatingFacilityId(), Variables.VAR_RL, specimenNo, String.valueOf(value.getOrderLineNo()), value.getTestCode());
                String errCode = responseMap.get("errorCode")!=null?responseMap.get("errorCode").toString():null;
                String errText = responseMap.get("errorText")!=null?responseMap.get("errorText").toString():null;
                if (errCode != null || errText != null) {
                    log.error("Error from BL update record: errCode={}, errText={}", errCode, errText);
                    blInterfaceErrorHandler(requestDTO);
                }
            }
        }
    }

    /**
     * Processes billing interface details for a test based on charge stage, billing conditions, and ND status.
     * Inserts interface details and triggers billing logic or error handling based on the conditions.
     *
     * @param registrationRequestDTO  DTO containing registration request data
     * @param value                   DTO containing test code and description
     * @param languageId              Language identifier for error messages
     * @param preInsertDetailBlockDTO DTO to hold physician and billing info
     * @param chargeStage             The current charge stage
     * @param requestDTO              DTO for billing interface error handler
     * @param includeSuspendTestYn    Flag to include suspended tests
     * @param ndStatus                ND status indicator
     * @param perfPhysicianId         Performing physician ID
     * @param shouldBillYn            Flag to indicate whether billing is required
     * @throws IOException            If an I/O error occurs
     * @throws InterruptedException   If the thread is interrupted
     */
    void processBillingInterfaceDetails(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, PreInsertDetailBlockDTO preInsertDetailBlockDTO, String chargeStage, ServPanelDetailsRequestDTO requestDTO, String includeSuspendTestYn, String ndStatus, String perfPhysicianId, String shouldBillYn, HttpSession session, Integer lineNo) throws IOException, InterruptedException {
        log.info("Entering billing interface processing for testCode: {}", value.getTestCode());
        int i =1;
        String billedYn = "";
        if (perfPhysicianId == null) {
            perfPhysicianId = registrationRequestDTO.getConsultantCode();
            preInsertDetailBlockDTO.setPerfPhysicianId(perfPhysicianId);
            log.info("Physician ID was null, set to consultantCode: {}", perfPhysicianId);
        }
        if (YesOrNoValue.YES.getValue().equals(shouldBillYn)) {
            log.info("Billing applicable, preparing to insert BL interface details for testCode: {}", value.getTestCode());
            BlInterfaceDetailsDTO blInterfaceDetailsDTO = buildBlInterfaceDetailsDTO(registrationRequestDTO, value.getLongDesc(), perfPhysicianId, chargeStage != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue(), value.getTestCode(), languageId, registrationRequestDTO.getOperatingFacilityId(), lineNo);
            blInterfaceDetailsInsert(blInterfaceDetailsDTO);
            log.info("BL interface details inserted successfully.");
            blInterfaceErrorHandler(requestDTO);
            billedYn = "Y";
            session.setAttribute("billedYn", billedYn);
            postInsertBillLogic(Variables.VAR_A, registrationRequestDTO, value.getTestCode(), includeSuspendTestYn);
            log.info("Post-insert billing logic executed for testCode: {}", value.getTestCode());
        } else if (Variables.VAR_CMP.equals(chargeStage) || Variables.VAR_RST.equals(chargeStage)) {
            log.info("Charge stage is CMP or RST, evaluating ND status: {}", ndStatus);
            if (!Arrays.asList(Variables.VAR_S, Variables.VAR_N).contains(ndStatus)) {
                log.info("ND status not in S or N, inserting BL interface details for testCode: {}", value.getTestCode());
                BlInterfaceDetailsDTO blInterfaceDetailsDTO = buildBlInterfaceDetailsDTO(registrationRequestDTO, value.getLongDesc(), perfPhysicianId, chargeStage != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue(), value.getTestCode(), languageId, registrationRequestDTO.getOperatingFacilityId(), lineNo);
                blInterfaceDetailsInsert(blInterfaceDetailsDTO);
                log.info("BL interface details inserted successfully.");
            }
            blInterfaceErrorHandler(requestDTO);
        }
        i++;
        log.info("Completed billing interface processing for testCode: {}", value.getTestCode());
    }

    /**
     * Inserts referred test code and updates the test attribute for order based on specific flags.
     * Also triggers billing logic if an order ID is present.
     *
     * @param registrationRequestDTO   DTO containing registration request data
     * @param value                    DTO containing test code details
     * @param testCodeLangDTO          Optional DTO for test code language-specific attributes
     * @param orderCatalogByCode       DTO containing order catalog information
     * @param preInsertDetailBlockDTO  DTO used for collecting pre-insert block details
     * @param orderTestYn              Flag indicating if the order test is active
     * @param includeSuspendTestYn     Flag indicating if suspended tests should be included
     */
    void insertReferredTestCode(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, Optional<TestCodeLangDTO> testCodeLangDTO, OrderCatalogForTestCodeDescriptionDTO orderCatalogByCode, PreInsertDetailBlockDTO preInsertDetailBlockDTO, String orderTestYn, String includeSuspendTestYn) throws IOException, InterruptedException {
        log.info("Starting insertReferredTestCode for testCode: {}", value.getTestCode());
        String inHibityn = testCodeLangDTO.map(TestCodeLangDTO::getInhibitReportYn).orElse(null);
        String deptOnlyYn = (orderCatalogByCode != null && orderCatalogByCode.getDeptOnly() != null)
                ? orderCatalogByCode.getDeptOnly()
                : "N";

        if (!YesOrNoValue.YES.getValue().equals(preInsertDetailBlockDTO.getOrderTestYn()) && YesOrNoValue.YES.getValue().equals(inHibityn) && YesOrNoValue.YES.getValue().equals(deptOnlyYn)
        ) {
            preInsertDetailBlockDTO.setTestAttributeForOrder(Variables.VAR_IHDP);
            preInsertDetailBlockDTO.setOrderLineNo(null);
            log.info("Test attribute for order set to IHDP for testCode: {}", value.getTestCode());
        } else {
            preInsertDetailBlockDTO.setOrderLineNo(1);
        }
        if (registrationRequestDTO.getOrderId() != null) {
            log.info("Order ID found, triggering postInsertBillLogic for testCode: {}", value.getTestCode());
            postInsertBillLogic(Variables.VAR_B, registrationRequestDTO, value.getTestCode(), includeSuspendTestYn);
        }
        log.info("Completed insertReferredTestCode for testCode: {}", value.getTestCode());
    }

    /**
     * Inserts an analyser request based on the calling form and also logs analyser test alerts.
     *
     * @param registrationRequestDTO DTO containing registration details
     * @param value                  DTO containing test code details
     * @throws IOException           if an I/O error occurs
     * @throws InterruptedException  if the thread is interrupted
     */
    void insertAnalyserRequest(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value) throws IOException, InterruptedException {
        log.info("insertAnalyserRequest started for testCode: {}", value.getTestCode());
        String callingForm = registrationRequestDTO.getCallingForm();

        if (callingForm != null &&
                (callingForm.equalsIgnoreCase(Variables.VAR_RLTTECRV) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTABNRV) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTNORRV) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTDIFRS) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTRESVL) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTRETRS) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTWKRST) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLTMLRIA) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLIDSBRD) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_BTTREQXM) ||
                        callingForm.equalsIgnoreCase(Variables.VAR_RLBVEREQ))) {
            log.info("Calling form matched for analyser insert. Form: {}", callingForm);
            insertAnalyerRequest(registrationRequestDTO.getOperatingFacilityId(), registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getSectionCode(), registrationRequestDTO.getWorkStationNo());
        }

        log.info("Inserting analyser test B-alert for specimenNo: {}, testCode: {}", registrationRequestDTO.getSpecimenNo(), value.getTestCode());
        insertAnalyerTestBalert(registrationRequestDTO.getSpecimenNo(), value.getTestCode(), Variables.VAR_A, registrationRequestDTO.getAddedFacilityId(), registrationRequestDTO.getUser(), registrationRequestDTO.getWorkStationNo());
        log.info("insertAnalyserRequest completed for testCode: {}", value.getTestCode());
    }

    /**
     * Processes the operation module based on the configured operational modules for the facility.
     * It updates BD and BT related tables for the specimen if conditions are met.
     *
     * @param registrationRequestDTO DTO containing registration request details
     * @param value                  DTO containing test code information
     * @param ndHmcYn                Indicator for ND HMC flag
     * @param preInsertDetailBlockDTO DTO containing pre-insert detail block information
     */
    void processOperationModule(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String ndHmcYn, PreInsertDetailBlockDTO preInsertDetailBlockDTO) {
        log.info("processOperationModule started for specimenNo: {}, testCode: {}", registrationRequestDTO.getSpecimenNo(), value.getTestCode());
        String operationModule = operationalModulesRepository.getOperationalModulesProcedure(registrationRequestDTO.getOperatingFacilityId());

        if (operationModule.contains(Variables.VAR_BD_PREFIX)) {
            log.info("BD module detected. Updating BD tables for specimenNo: {}", registrationRequestDTO.getSpecimenNo());
            updateBdTablesForSpecimen(registrationRequestDTO, value.getTestCode(), ndHmcYn, preInsertDetailBlockDTO.getCancelledYn(), registrationRequestDTO.getOperatingFacilityId());
        }

        if (operationModule.contains(Variables.VAR_BT_PREFIX) && !YesOrNoValue.YES.getValue().equals(ndHmcYn)) {
            log.info("BT module detected and ndHmcYn is not YES. Updating BT tables for specimenNo: {}", registrationRequestDTO.getSpecimenNo());
            updateBtTablesForSpecimen(registrationRequestDTO, value.getTestCode(), preInsertDetailBlockDTO.getCancelledYn());
        }
        log.info("processOperationModule completed for specimenNo: {}, testCode: {}", registrationRequestDTO.getSpecimenNo(), value.getTestCode());
    }

    /**
     * Determines the order test flag based on whether the order ID exists and the ordered flag is set to YES.
     *
     * @param registrationRequestDTO DTO containing registration request details
     * @param vOrderedYn             Indicator whether the test was ordered (YES/NO)
     * @return                       Returns YES if ordered and orderId is not null; otherwise NO
     */
    static String setOrderTestFlag(SubmitRegistrationRequestDTO registrationRequestDTO, String vOrderedYn) {
        log.info("setOrderTestFlag started for specimenNo: {}, orderedYn: {}", registrationRequestDTO.getSpecimenNo(), vOrderedYn);
        String orderTestYn;
        if (registrationRequestDTO.getOrderId() != null && YesOrNoValue.YES.getValue().equals(vOrderedYn)) {
            orderTestYn = YesOrNoValue.YES.getValue();
        } else {
            orderTestYn = YesOrNoValue.NO.getValue();
        }
        log.info("Order test flag set to: {}", orderTestYn);
        return orderTestYn;
    }

    /**
     * Checks if the test is a BD test and updates the relevant flags and counters.
     *
     * @param registrationRequestDTO DTO containing registration request details
     * @param value                  DTO containing test code details
     * @param bdOrderTestYn          Indicates if the test is a BD order test
     * @param vOrderedYn             Indicator if the test was ordered
     * @param unitNumber             Unit number associated with the test
     * @param productCode            Product code associated with the test
     * @param preInsertDetailBlockDTO DTO to hold and update flags and test counts
     * @return                       Updated orderedYn flag after validation
     */
    String checkIfTestIsBDTest(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String bdOrderTestYn, String vOrderedYn, String unitNumber, String productCode, PreInsertDetailBlockDTO preInsertDetailBlockDTO) {
        log.info("checkIfTestIsBDTest started for testCode: {}, specimenNo: {}", value.getTestCode(), registrationRequestDTO.getSpecimenNo());
        if (registrationRequestDTO.getOrderId() != null || (registrationRequestDTO.getOrderId() == null && bdOrderTestYn.equals(YesOrNoValue.YES.getValue()))) {
            if (registrationRequestDTO.getOrderId() != null) {
                Map<String, Object> orderedTestResult = checkTestOrdered(value.getTestCode(), registrationRequestDTO.getApplicationVersion());
                vOrderedYn = (String) orderedTestResult.get("orderedYn");
                log.info("OrderedYn from checkTestOrdered: {}", vOrderedYn);
            } else {
                vOrderedYn = checkBdTestOrdered(unitNumber, productCode, value.getTestCode());
                log.info("OrderedYn from checkBdTestOrdered: {}", vOrderedYn);
            }
            if (YesOrNoValue.YES.getValue().equals(vOrderedYn) && registrationRequestDTO.getOrderId() != null) {
                preInsertDetailBlockDTO.setOrderTestYn(YesOrNoValue.YES.getValue());
                log.info("OrderTestYn set to YES for testCode: {}", value.getTestCode());
            } else {
                preInsertDetailBlockDTO.setOrderTestYn(YesOrNoValue.NO.getValue());
                log.info("OrderTestYn set to NO for testCode: {}", value.getTestCode());
            }
            if (YesOrNoValue.YES.getValue().equals(vOrderedYn)) {
                updateOrderedAndValidTestCounts(registrationRequestDTO, value, preInsertDetailBlockDTO);
                log.info("Updated ordered and valid test counts.");
            }
        } else {
            preInsertDetailBlockDTO.setNumValidTests(preInsertDetailBlockDTO.getNumValidTests() + 1);
            log.info("Incremented valid test count for non-ordered test.");
        }
        log.info("checkIfTestIsBDTest completed with orderedYn: {}", vOrderedYn);
        return vOrderedYn;
    }

    /**
     * Updates the counts of ordered and valid tests based on the test code and registration status.
     *
     * @param registrationRequestDTO     DTO containing registration request information
     * @param value                      DTO containing test code details
     * @param preInsertDetailBlockDTO    DTO used to update and store test count information
     */
    void updateOrderedAndValidTestCounts(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, PreInsertDetailBlockDTO preInsertDetailBlockDTO) {
        log.info("updateOrderedAndValidTestCounts started for testCode: {}, specimenNo: {}", value.getTestCode(), registrationRequestDTO.getSpecimenNo());
        int lCount;
        preInsertDetailBlockDTO.setNumOrderedTests(preInsertDetailBlockDTO.getNumOrderedTests() + 1);
        log.info("Incremented numOrderedTests: {}", preInsertDetailBlockDTO.getNumOrderedTests());

        if (!YesOrNoValue.NO.getValue().equals(registrationRequestDTO.getStatus())) {
            if (YesOrNoValue.YES.getValue().equals(value.getGroupTestYn())) {
                lCount = countValidGroupTestComponents(value.getTestCode());
                log.info("Group test detected. Valid group test component count: {}", lCount);
                if (lCount > 0) {
                    preInsertDetailBlockDTO.setNumValidTests(preInsertDetailBlockDTO.getNumValidTests() + 1);
                    log.info("Incremented numValidTests (group test): {}", preInsertDetailBlockDTO.getNumValidTests());
                }
            } else {
                preInsertDetailBlockDTO.setNumValidTests(preInsertDetailBlockDTO.getNumValidTests() + 1);
                log.info("Incremented numValidTests (non-group test): {}", preInsertDetailBlockDTO.getNumValidTests());
            }
        }
        log.info("updateOrderedAndValidTestCounts completed for testCode: {}", value.getTestCode());
    }


    /**
     * Procedure : GET_SUB_SECTION_CODE
     * Gets the subsection code for a given test code and section code.
     *
     * @param testCode The test code to look up
     * @param sectionCode The section code to look up
     * @return The subsection code, or null if not found
     */
    String getSubSectionCode(String testCode, String sectionCode) {
        return testCodeRepository.findSubSectionCodeByTestCodeAndSectionCode(testCode, sectionCode)
                .orElse(null);
    }

    /**
     * Procedure : INSERT_RL_TEST_RESULT
     * Inserts test results into the database for a given test registration.
     * Handles both individual and group tests, including special cases for prompt tests.
     *
     * @param allowDuplicateTestsInRegn Whether duplicate tests are allowed
     * @param systemDefinedYn System-defined flag
     * @param systemDefinedInd System-defined indicator
     * @param includeSuspendTestYn Whether to include suspended tests
     * @param registrationRequest The registration request details
     * @param testCode The test code
     * @param ndGroupTestYn Group test flag
     * @param ndStatus Test status
     * @param ndHmcYn HMC flag
     * @param donorSpecimen Donor specimen flag
     * @param duplicateTest Duplicate test count
     * @param groupSeqNo Group sequence number
     * @param ndPatientMarkerYn Patient marker flag
     * @throws ParseException If there are date parsing issues
     */
    public void insertRlTestResult(String allowDuplicateTestsInRegn, String systemDefinedYn, String systemDefinedInd, String includeSuspendTestYn, SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndGroupTestYn, String ndStatus, String ndHmcYn, String donorSpecimen, Long duplicateTest, Long groupSeqNo, String ndPatientMarkerYn) throws ParseException {
        log.debug("Starting insertRlTestResult for testCode: {}, patientId: {}, specimenNo: {}", testCode, registrationRequest.getPatientId(), registrationRequest.getSpecimenNo());
        String hideTestYn = Variables.VAR_N;
        Map<String, Object> checkForPromptTests = checkForPromptTests(testCode);
        String ndPromptGroupYn = checkForPromptTests.get("promptGroupYn") != null ? checkForPromptTests.get("promptGroupYn").toString() : null;
        String ndPromptGroupTest = checkForPromptTests.get("promptGroupTest") != null ? checkForPromptTests.get("promptGroupTest").toString() : null;
        log.debug("Prompt group info for testCode {}: ndPromptGroupYn = {}, ndPromptGroupTest = {}", testCode, ndPromptGroupYn, ndPromptGroupTest);
        String cancelledYn = (ndStatus != null
                && (ndStatus.equals(Variables.VAR_S) || ndStatus.equals(YesOrNoValue.NO.getValue()))
                && (includeSuspendTestYn == null || includeSuspendTestYn.equals(Variables.VAR_N)))
                ? Variables.VAR_Y
                : Variables.VAR_N;
        log.debug("CancelledYn computed as: {}", cancelledYn);
        hideTestYn = getHideTestYn(systemDefinedYn, systemDefinedInd, hideTestYn);
        processNdGroupTest(allowDuplicateTestsInRegn, registrationRequest, testCode, ndGroupTestYn, ndHmcYn, donorSpecimen, duplicateTest, groupSeqNo, ndPatientMarkerYn, ndPromptGroupYn, ndPromptGroupTest, cancelledYn, hideTestYn);
        log.debug("Completed insertRlTestResult for testCode: {}", testCode);
    }

    /**
     * Processes ND group tests based on various conditions and inserts necessary test results and markers.
     *
     * @param allowDuplicateTestsInRegn flag indicating if duplicate tests are allowed
     * @param registrationRequest        the registration request DTO
     * @param testCode                   the test code
     * @param ndGroupTestYn              flag for ND group test
     * @param ndHmcYn                    flag for ND HMC
     * @param donorSpecimen             the donor specimen identifier
     * @param duplicateTest              duplicate test value
     * @param groupSeqNo                group sequence number
     * @param ndPatientMarkerYn         flag for ND patient marker
     * @param ndPromptGroupYn           flag for ND prompt group
     * @param ndPromptGroupTest         the prompt group test code
     * @param cancelledYn               flag indicating if test is cancelled
     * @param hideTestYn                flag indicating if test should be hidden
     */
    void processNdGroupTest(String allowDuplicateTestsInRegn, SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndGroupTestYn, String ndHmcYn, String donorSpecimen, Long duplicateTest, Long groupSeqNo, String ndPatientMarkerYn, String ndPromptGroupYn, String ndPromptGroupTest, String cancelledYn, String hideTestYn) {
        String testExistsYn;
        if (YesOrNoValue.YES.getValue().equals(ndGroupTestYn)) {
            log.debug("Processing ND Group Test for testCode: {}", testCode);
            List<Object[]> testCodeResults = testCodeRepository.getTestsForGroupTest(testCode);
            List<ListOfTestCodeDTO> testCodes = new ArrayList<>();
            for (Object[] result : testCodeResults) {
                ListOfTestCodeDTO dto = new ListOfTestCodeDTO();
                if (result != null && result.length > 0) {
                    dto.setTestCode(result[0] != null ? String.valueOf(result[0]) : null);
                    Integer seqNo = null;
                    if (result.length > 1 && result[1] != null) {
                        seqNo = convertToInteger(result[1]);
                    }
                    dto.setSeqNo(seqNo);
                    dto.setPatientMarkerYn(result.length > 2 && result[2] != null ? String.valueOf(result[2]) : null);
                    dto.setReferredTestYn(result.length > 3 && result[3] != null ? String.valueOf(result[3]) : null);
                    dto.setSnomedYn(result.length > 4 && result[4] != null ? String.valueOf(result[4]) : null);
                    testCodes.add(dto);
                }
            }
            for (ListOfTestCodeDTO tRec : testCodes) {
                log.debug("Evaluating group test component: {}", tRec.getTestCode());
                testExistsYn = YesOrNoValue.YES.getValue().equals(allowDuplicateTestsInRegn)
                        ? insertReflexTestService.checkTestsInRg(Variables.VAR_NORMAL, Variables.VAR_N, testCode, testCode, tRec.getTestCode(), registrationRequest)
                        : YesOrNoValue.YES.getValue();
                checkTestExistsIsYn(registrationRequest, testCode, ndGroupTestYn, ndHmcYn, donorSpecimen, duplicateTest, groupSeqNo, tRec, testExistsYn, ndPromptGroupYn, ndPromptGroupTest, cancelledYn, hideTestYn);
            }
        } else {
            log.debug("ND Group Test is not YES for testCode: {}. Processing as individual test.", testCode);
            testExistsYn = rlSectionCtlRepository.getAllowDuplicateTestsValue(registrationRequest.getOrderedFacilityId(), registrationRequest.getSectionCode()).equalsIgnoreCase(YesOrNoValue.YES.getValue())
                    ? insertReflexTestService.checkTestsInRg(Variables.VAR_NORMAL, Variables.VAR_N, testCode, testCode, testCode, registrationRequest)
                    : YesOrNoValue.YES.getValue();
            checkTestExistYnWhenGropTestIsNotYes(registrationRequest, testCode, ndGroupTestYn, ndHmcYn, donorSpecimen, groupSeqNo, ndPatientMarkerYn, testExistsYn, cancelledYn, hideTestYn);
        }
    }
    /**
     * Converts an object to an integer.
     *
     * @param value the object to convert
     * @return the integer value, or null if conversion fails
     */
    Integer convertToInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            try {
                return Integer.valueOf(String.valueOf(value));
            } catch (NumberFormatException e) {
                log.warn("Could not convert value to Integer: {}", value, e);
            }
        }
        return null;
    }
    /**
     * Determines whether to hide the test based on system-defined indicators.
     *
     * @param systemDefinedYn flag indicating if system-defined
     * @param systemDefinedInd the system-defined indicator
     * @param hideTestYn       the hide test flag
     * @return updated hideTestYn
     */
    static String getHideTestYn(String systemDefinedYn, String systemDefinedInd, String hideTestYn) {
        if (systemDefinedYn != null && systemDefinedYn.equals(Variables.VAR_Y) && systemDefinedInd != null && systemDefinedInd.equals(Variables.VAR_BTS_UNIT)) {
            hideTestYn = Variables.VAR_Y;
        }
        return hideTestYn;
    }

    /**
     * Handles test processing when ND group test is not marked as "Yes".
     *
     * @param registrationRequest the registration request
     * @param testCode            the test code
     * @param ndGroupTestYn       flag for ND group test
     * @param ndHmcYn             flag for ND HMC
     * @param donorSpecimen       donor specimen
     * @param groupSeqNo          group sequence number
     * @param ndPatientMarkerYn   flag for ND patient marker
     * @param testExistsYn        flag indicating if test exists
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     */
    void checkTestExistYnWhenGropTestIsNotYes(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndGroupTestYn, String ndHmcYn, String donorSpecimen, Long groupSeqNo, String ndPatientMarkerYn, String testExistsYn, String cancelledYn, String hideTestYn) {
        log.debug("Test exists for testCode: {}, processing further...", testCode);
        String referredTestYn;
        String subSection;
        if (YesOrNoValue.YES.getValue().equals(testExistsYn)) {
            log.debug("Referred test found for testCode: {}, inserting referred request", testCode);
            insertPatientMarkerForNdPatientMarkerYn(registrationRequest, testCode, ndPatientMarkerYn);
            referredTestYn = preInsertHeaderService.referredTestYn(registrationRequest.getOrderedFacilityId(), testCode);
            if (YesOrNoValue.YES.getValue().equals(referredTestYn)) {
                insertRlReferredRequest(testCode, "N", cancelledYn, registrationRequest);
            }
            subSection = getSubSectionCode(testCode, registrationRequest.getSectionCode());
            String numericResult = rlTestResultRepository.findNumericResult(registrationRequest.getPatientId(), registrationRequest.getSpecimenNo(), registrationRequest.getOperatingFacilityId(), testCode);
            log.debug("Numeric result for testCode {} is: {}", testCode, numericResult);
            processValueBasedOnNumericResult(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo, numericResult, cancelledYn, hideTestYn, subSection);
            insertRlPromptResultText(registrationRequest, testCode, testCode);
            insertValue(registrationRequest, testCode, testCode);
        }
    }

    /**
     * Inserts patient marker if ND patient marker flag is "Yes".
     *
     * @param registrationRequest the registration request
     * @param testCode            the test code
     * @param ndPatientMarkerYn   ND patient marker flag
     */
    void insertPatientMarkerForNdPatientMarkerYn(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndPatientMarkerYn) {
        if (YesOrNoValue.YES.getValue().equals(ndPatientMarkerYn)) {
            log.debug("Inserting patient marker for testCode: {} and patientId: {}", testCode, registrationRequest.getPatientId());
            insertReflexTestService.insertMpPatientMarker(registrationRequest.getPatientId(),
                    testCode,
                    registrationRequest.getOrderedFacilityId(), registrationRequest.getWorkStationNo());
        }
    }

    /**
     * Checks and processes a test record when testExistsYn is "Yes".
     *
     * @param registrationRequest the registration request
     * @param testCode            main test code
     * @param ndGroupTestYn       ND group test flag
     * @param ndHmcYn             ND HMC flag
     * @param donorSpecimen       donor specimen
     * @param duplicateTest       duplicate test flag
     * @param groupSeqNo          group sequence number
     * @param tRec                the test record object
     * @param testExistsYn        flag indicating if test exists
     * @param ndPromptGroupYn     prompt group flag
     * @param ndPromptGroupTest   prompt group test code
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     */
    void checkTestExistsIsYn(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndGroupTestYn, String ndHmcYn, String donorSpecimen, Long duplicateTest, Long groupSeqNo, ListOfTestCodeDTO tRec, String testExistsYn, String ndPromptGroupYn, String ndPromptGroupTest, String cancelledYn, String hideTestYn) {
        String subSection;
        String referredTestYn;
        String subSectionInd;
        log.debug("Test exists for testCode: {}", testCode);
        if (YesOrNoValue.YES.getValue().equals(testExistsYn)) {
            Map<String, String> testComments = insertReflexTestService.fetchTestComments(tRec.getTestCode(), registrationRequest.getSectionCode());
            subSection = getSubSectionCode(testCode, registrationRequest.getSectionCode());
            subSectionInd = getSubSectionCode(tRec.getTestCode(), registrationRequest.getSectionCode());
            log.debug("Processing RlTestResult for testCode: {}, subsection: {}, subsectionInd: {}", testCode, subSection, subSectionInd);
            processRlTestResult(registrationRequest, testCode, ndHmcYn, donorSpecimen, duplicateTest, groupSeqNo, tRec, ndPromptGroupYn, ndPromptGroupTest, testComments, cancelledYn, hideTestYn, subSection, subSectionInd);
            insertPatientMarkerWhenY(registrationRequest, tRec);
            processValueBasedOnReferredTestYn(registrationRequest, testCode, ndGroupTestYn, tRec, cancelledYn);
            insertRlPromptResultText(registrationRequest, tRec.getTestCode(), testCode);
            insertValue(registrationRequest, testCode, tRec.getTestCode());
        }
    }

    /**
     * Inserts patient marker if test record has patientMarkerYn set to "Yes".
     *
     * @param registrationRequest the registration request
     * @param tRec                the test record
     */
    void insertPatientMarkerWhenY(SubmitRegistrationRequestDTO registrationRequest, ListOfTestCodeDTO tRec) {
        log.debug("Checking if patient marker needs to be inserted for testCode: {}", tRec.getTestCode());
        if (YesOrNoValue.YES.getValue().equals(tRec.getPatientMarkerYn())) {
            log.debug("PatientMarkerYn is YES. Inserting patient marker.");
            insertReflexTestService.insertMpPatientMarker(registrationRequest.getPatientId(),
                    tRec.getTestCode(),
                    registrationRequest.getOrderedFacilityId(), registrationRequest.getWorkStationNo());
        }
    }

    /**
     * Processes insertion of referred request based on the referred test flag.
     *
     * @param registrationRequest the registration request
     * @param testCode            test code
     * @param ndGroupTestYn       group test flag
     * @param tRec                test record
     * @param cancelledYn         cancelled flag
     */
    void processValueBasedOnReferredTestYn(SubmitRegistrationRequestDTO registrationRequest,
                                           String testCode,
                                           String ndGroupTestYn,
                                           ListOfTestCodeDTO tRec,
                                           String cancelledYn) {
        String referredTestYn;
        log.debug("Processing referred test for testCode: {}", testCode);
        referredTestYn = preInsertHeaderService.referredTestYn(registrationRequest.getOrderedFacilityId(), testCode);
        if (YesOrNoValue.YES.getValue().equals(referredTestYn)) {
            log.debug("ReferredTestYn is YES. Inserting referred request directly.");
            insertRlReferredRequest(testCode, "Y", cancelledYn, registrationRequest);
        } else {
            log.debug("ReferredTestYn not explicitly YES. Fetching referredTestYn from service.");
            referredTestYn = preInsertHeaderService.referredTestYn(registrationRequest.getOrderedFacilityId(), tRec.getTestCode());
            if (YesOrNoValue.YES.getValue().equals(referredTestYn)) {
                log.debug("Fetched referredTestYn is YES. Inserting referred request.");
                insertRlReferredRequest(tRec.getTestCode(), "N", cancelledYn, registrationRequest);
            } else {
                log.debug("Fetched referredTestYn is not YES. No action taken.");
            }
        }
        log.debug("Completed processing referred test for testCode: {}", testCode);
    }

    /**
     * Processes test result based on whether numeric result is present or not.
     *
     * @param registrationRequest the registration request
     * @param testCode            test code
     * @param ndHmcYn             ND HMC flag
     * @param donorSpecimen       donor specimen
     * @param groupSeqNo          group sequence number
     * @param numericResult       numeric result string
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     * @param subSection          subsection code
     */
    void processValueBasedOnNumericResult(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndHmcYn, String donorSpecimen, Long groupSeqNo, String numericResult, String cancelledYn, String hideTestYn, String subSection) {
        log.debug("Processing value based on numeric result for testCode: {}, groupSeqNo: {}", testCode, groupSeqNo);
        Map<String, String> testComments = insertReflexTestService.fetchTestComments(testCode, registrationRequest.getSectionCode());
        if (numericResult == null) {
            log.debug("Numeric result is null. Inserting test result with null numeric value.");
            insertRlTestResultWhenNumericIsNull(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo, testComments, cancelledYn, hideTestYn, subSection);
        } else {
            log.debug("Numeric result is present. Inserting test result with numeric value.");
            insertRlTestResultWhenNumericIsNotNull(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo, testComments, cancelledYn, hideTestYn, subSection);
        }
        log.debug("Completed processing value for testCode: {}", testCode);
    }

    /**
     * Main logic for inserting reflex test result, handling duplicates, prompt group conditions, etc.
     *
     * @param registrationRequest the registration request
     * @param testCode            main test code
     * @param ndHmcYn             ND HMC flag
     * @param donorSpecimen       donor specimen
     * @param duplicateTest       duplicate test flag
     * @param groupSeqNo          group sequence number
     * @param tRec                the test record object
     * @param ndPromptGroupYn     prompt group flag
     * @param ndPromptGroupTest   prompt group test code
     * @param testComments        map of test comments
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     * @param subSection          subsection code
     * @param subSectionInd       subsection indicator
     */
    void processRlTestResult(SubmitRegistrationRequestDTO registrationRequest,
                             String testCode,
                             String ndHmcYn,
                             String donorSpecimen,
                             Long duplicateTest,
                             Long groupSeqNo,
                             ListOfTestCodeDTO tRec,
                             String ndPromptGroupYn,
                             String ndPromptGroupTest,
                             Map<String, String> testComments,
                             String cancelledYn,
                             String hideTestYn,
                             String subSection,
                             String subSectionInd) {
        log.debug("Processing RL test result for testCode: {}, groupSeqNo: {}, duplicateTest: {}", testCode, groupSeqNo, duplicateTest);
        if (YesOrNoValue.YES.getValue().equals(ndPromptGroupYn) && tRec.getTestCode().equals(ndPromptGroupTest)) {
            log.debug("ndPromptGroupYn is YES and matches ndPromptGroupTest: {}. Inserting test result.", ndPromptGroupTest);
            insertRlTestResult(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo, tRec, testComments, cancelledYn, hideTestYn, subSection, subSectionInd);
        } else {
            if (duplicateTest > 0) {
                String sessionId = rlDupTestInsertRepository.getSessionId();
                log.debug("Checking duplicate count for sessionId: {}, testCode: {}, tRecCode: {}", sessionId, testCode, tRec.getTestCode());
                long duplicateCount = rlDupTestInsertRepository.countBySessionIdAndGroupTestCodeAndTestCodeAndPatientIdAndOperatingFacilityId(
                        sessionId, testCode, tRec.getTestCode(), registrationRequest.getPatientId(),
                        registrationRequest.getModifiedFacilityId());
                if (duplicateCount > 0) {
                    log.debug("Duplicate count > 0. Updating specimen info for duplicate test.");
                    rlDupTestInsertRepository.updateSpecimenInfoForDuplicate(
                            registrationRequest.getSpecimenNo(),
                            registrationRequest.getSectionCode(), Math.toIntExact(groupSeqNo),
                            tRec.getSeqNo(),
                            sessionId,
                            testCode,
                            tRec.getTestCode(),
                            registrationRequest.getPatientId(),
                            registrationRequest.getOperatingFacilityId());
                }
                if (duplicateCount == 0) {
                    log.debug("Duplicate count is 0. Inserting test result.");
                    insertRlTestResult(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo, tRec, testComments, cancelledYn, hideTestYn, subSection, subSectionInd);
                }
            } else {
                log.debug("duplicateTest is 0. Inserting test result.");
                insertRlTestResult(registrationRequest, testCode, ndHmcYn, donorSpecimen, groupSeqNo, tRec, testComments, cancelledYn, hideTestYn, subSection, subSectionInd);
            }
        }
        log.debug("Completed processing RL test result for testCode: {}", testCode);
    }

    /**
     * Inserts SNOMED value mapping if the test is SNOMED-coded.
     *
     * @param registrationRequest the registration request
     * @param testCode            main test code
     * @param tRec                test record (used as value test code)
     */
    void insertValue(SubmitRegistrationRequestDTO registrationRequest, String testCode, String tRec) {
        log.debug("Entering insertValue for testCode: {}, tRec: {}", testCode, tRec);
        TestCode testCodeEntity = testCodeRepository.findByTestCode(testCode);
        if (testCodeEntity != null && YesOrNoValue.YES.getValue().equals(testCodeEntity.getSnomedYn())) {
            log.debug("SnomedYn is YES for testCode: {}. Inserting SNOMED local data.", testCode);
            insertReflexTestService.rlInsertSnomedLocal(registrationRequest, testCode, tRec, Variables.VAR_RL_SPEC_REG);
        }
        log.debug("Exiting insertValue for testCode: {}, tRec: {}", testCode, tRec);
    }

    /**
     * Inserts test result when numeric result is NOT null.
     *
     * @param registrationRequest the registration request
     * @param testCode            test code
     * @param ndHmcYn             ND HMC flag
     * @param donorSpecimen       donor specimen
     * @param groupSeqNo          group sequence number
     * @param testComments        map of test comments
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     * @param subSection          subsection code
     */
    void insertRlTestResultWhenNumericIsNotNull(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndHmcYn, String donorSpecimen, Long groupSeqNo, Map<String, String> testComments, String cancelledYn, String hideTestYn, String subSection) {
        log.debug("Inserting result (numeric exists) for testCode: {}, patientId: {}", testCode, registrationRequest.getPatientId());
        RlTestResult testResult = createTestResult(registrationRequest, testCode, testCode,
                registrationRequest.getSectionCode(),
                groupSeqNo,
                groupSeqNo,
                testComments, cancelledYn, hideTestYn,
                subSection, subSection, donorSpecimen);
        rlTestResultRepository.save(testResult);
        insertReflexTestService.updateProcedureCoding(registrationRequest.getPatientId(),
                Long.parseLong(registrationRequest.getSpecimenNo()),
                testCode,
                registrationRequest.getOrderedFacilityId(),
                Variables.VAR_R, ndHmcYn);
    }

    /**
     * Inserts test result when numeric result is null.
     *
     * @param registrationRequest the registration request
     * @param testCode            test code
     * @param ndHmcYn             ND HMC flag
     * @param donorSpecimen       donor specimen
     * @param groupSeqNo          group sequence number
     * @param testComments        map of test comments
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     * @param subSection          subsection code
     */
    void insertRlTestResultWhenNumericIsNull(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndHmcYn, String donorSpecimen, Long groupSeqNo, Map<String, String> testComments, String cancelledYn, String hideTestYn, String subSection) {
        log.debug("Inserting result (no numeric) for testCode: {}, patientId: {}", testCode, registrationRequest.getPatientId());
        RlTestResult testResult = createTestResult(registrationRequest, testCode, testCode,
                registrationRequest.getSectionCode(),
                groupSeqNo,
                groupSeqNo,
                testComments, cancelledYn, hideTestYn,
                subSection, subSection, donorSpecimen);
        rlTestResultRepository.save(testResult);
        insertReflexTestService.updateProcedureCoding(registrationRequest.getPatientId(),
                Long.parseLong(registrationRequest.getSpecimenNo()),
                testCode,
                registrationRequest.getOrderedFacilityId(),
                Variables.VAR_R, ndHmcYn);
        log.debug("Completed insert for testCode: {}", testCode);
    }

    /**
     * Inserts test result record into the database.
     *
     * @param registrationRequest the registration request
     * @param testCode            the actual test code to insert
     * @param groupSeqNo          group sequence number
     * @param testComments        map of test comments
     * @param cancelledYn         cancelled flag
     * @param hideTestYn          hide test flag
     * @param subSection          subsection code
     * @param subSectionInd       subsection indicator
     * @param donorSpecimen       donor specimen
     */
    void insertRlTestResult(SubmitRegistrationRequestDTO registrationRequest, String testCode, String ndHmcYn, String donorSpecimen, Long groupSeqNo, ListOfTestCodeDTO tRec, Map<String, String> testComments, String cancelledYn, String hideTestYn, String subSection, String subSectionInd) {
        log.debug("Inserting test result for testCode: {}, childTestCode: {}, patientId: {}, specimenNo: {}", testCode, tRec.getTestCode(), registrationRequest.getPatientId(), registrationRequest.getSpecimenNo());
        RlTestResult testResult = createTestResult(registrationRequest, tRec.getTestCode(), testCode,
                registrationRequest.getSectionCode(),
                groupSeqNo, Long.valueOf(tRec.getSeqNo()),
                testComments, cancelledYn, hideTestYn, subSection, subSectionInd, donorSpecimen);
        log.debug("Saving test result for testCode: {}", tRec.getTestCode());
        rlTestResultRepository.save(testResult);
        insertReflexTestService.updateProcedureCoding(registrationRequest.getPatientId(), Long.parseLong(registrationRequest.getSpecimenNo()), tRec.getTestCode(), registrationRequest.getOrderedFacilityId(), "R", ndHmcYn);
    }

    /**
     * PROCEDURE : UPDATE_ORDER_LINE_STATUS_REQ
     * Updates the order line status for a request.
     *
     * @param specimenNo The specimen number
     * @param orderId The order ID
     * @param orderTypeCode The order type code
     * @param testCode The test code
     * @param mordStatus The order status
     * @param cancelReason The cancellation reason
     * @param userId The user ID
     */
    void updateOrderLineStatusRequest(String specimenNo, String orderId, String orderTypeCode, String testCode, String mordStatus, String cancelReason, String userId, String workStationNumber) {
        populateOrderTestService.updateOrderLineStatusReq(specimenNo, orderId, orderTypeCode, testCode, mordStatus, cancelReason, userId, workStationNumber);
    }

    /**
     * PROCEDURE : INSERT_ANALYER_REQUEST
     * Inserts an analyzer request for a given facility and specimen.
     *
     * @param facilityId The facility ID
     * @param specimenNo The specimen number
     * @param sectionCode The section code
     * @param machineName The machine name
     * @throws IOException If there are issues with API calls
     * @throws InterruptedException If the process is interrupted
     */
    void insertAnalyerRequest(String facilityId, String specimenNo, String sectionCode, String machineName) throws IOException, InterruptedException {
        UriComponentsBuilder uri = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "acknowledge", "insertAnalyzerRequest")
                .queryParam("facilityId", facilityId)
                .queryParam("specimenNo", specimenNo)
                .queryParam("sectionCode", sectionCode)
                .queryParam("machineName", machineName);
        String url = uri.toUriString();
        apiService.makeApiCallForGet(url);
    }

    /**
     * PROCEDURE : INSERT_RL_DIFF_RESULT_HDR
     * Inserts differential result header information.
     *
     * @param groupTestYn Group test flag
     * @param testCode The test code
     * @param patientId The patient ID
     * @param specimenNo The specimen number
     * @param facilityId The facility ID
     * @param wsNo The workstation number
     * @param specRegdDateTime The specimen registration date/time
     * @param user The user ID
     */
    public void insertRLDiffResultHdr(String groupTestYn, String testCode, String patientId, String specimenNo, String facilityId, String wsNo, String specRegdDateTime, String user) {
        Function<String, Date> stringToDate = dateStr -> {
            if(dateStr == null){
                return null;
            }
            SimpleDateFormat formatter = new SimpleDateFormat(Variables.DATE_FORMAT);
            try {
                return formatter.parse(dateStr);
            } catch (ParseException e) {
                return null;
            }
        };
        if (YesOrNoValue.YES.getValue().equals(groupTestYn)) {
            Optional<RlDiffRefHdr> diffRequest = rlDiffRefHdrRepository.findByDiffTestCode(testCode);
            if (diffRequest.isPresent()) {
                boolean diffRequestFound = Boolean.parseBoolean(rlDiffResultHdrRepository.checkDiffRequestFound(patientId, specimenNo, facilityId));
                if (!diffRequestFound) {
                    RlDiffResultHdrId rlDiffResultHdrId = new RlDiffResultHdrId();
                    rlDiffResultHdrId.setPatientId(patientId);
                    rlDiffResultHdrId.setSpecimenNo(Long.valueOf(specimenNo));
                    rlDiffResultHdrId.setOperatingFacilityId(facilityId);
                    RlDiffResultHdr newEntry = new RlDiffResultHdr();
                    newEntry.setId(rlDiffResultHdrId);
                    newEntry.setSpecRegdDateTime(stringToDate.apply(specRegdDateTime));
                    newEntry.setAddedById(user);
                    newEntry.setAddedDate(new Date());
                    newEntry.setModifiedById(user);
                    newEntry.setModifiedDate(new Date());
                    newEntry.setCancelledYn(YesOrNoValue.NO.getValue());
                    newEntry.setAddedAtWsNo(wsNo);
                    newEntry.setAddedFacilityId(facilityId);
                    newEntry.setModifiedAtWsNo(wsNo);
                    newEntry.setModifiedFacilityId(facilityId);
                    rlDiffResultHdrRepository.save(newEntry);
                }
            }
        }
    }

    /**
     * PROCEDURE : INSERT_TL_RETIC_RESULT_HDR
     * Inserts retic result header information.
     *
     * @param specimenNo The specimen number
     * @param testCode The test code
     * @param patientId The patient ID
     * @param operatingFacilityId The operating facility ID
     * @param specRegdDateTime The specimen registration date/time
     */
    public void insertRlReticResultHdr(Long specimenNo, String testCode, String patientId, String operatingFacilityId, String specRegdDateTime) {
        Function<String, Date> stringToDate = dateStr -> {
            if(dateStr == null){
                return null;
            }
            SimpleDateFormat formatter = new SimpleDateFormat(Variables.DATE_FORMAT);
            try {
                return formatter.parse(dateStr);
            } catch (ParseException e) {
                return null;
            }
        };
        String groupTestYn = testCodeRepository.findGroupTestYnByTestCode(testCode);
        String retiRequest = null;
        if (YesOrNoValue.NO.getValue().equalsIgnoreCase(groupTestYn)) {
            retiRequest = rlReticRefHdrRepository.findRetiRequestByTestCode(testCode).orElse(null);
        } else {
            List<String> groupTestCodes = rlGroupTestDetailRepository.findTestCodesByGroupTestCode(testCode);
            retiRequest = rlReticRefHdrRepository.findRetiRequestByGroupTestCodes(groupTestCodes).orElse(null);
        }

        if (retiRequest != null) {
            boolean exists = rlReticResultHdrRepository.existsByPatientIdAndSpecimenNo(patientId, specimenNo);
            if (!exists) {
                RlReticResultHdrId rlReticResultHdrId = new RlReticResultHdrId();
                rlReticResultHdrId.setOperatingFacilityId(operatingFacilityId);
                rlReticResultHdrId.setPatientId(patientId);
                rlReticResultHdrId.setSpecimenNo(specimenNo);
                RlReticResultHdr entity = new RlReticResultHdr();
                entity.setId(rlReticResultHdrId);
                entity.setSpecRegdDateTime(stringToDate.apply(specRegdDateTime));
                entity.setCancelledYn(YesOrNoValue.NO.getValue());
                rlReticResultHdrRepository.save(entity);
            }
        }
    }

    /**
     * Builds a BL interface details DTO for billing purposes.
     *
     * @param registrationRequest The registration request
     * @param vTestDesc The test description
     * @param vPerfPhysicianId The performing physician ID
     * @param vBilledTestYn Billed test flag
     * @param vTestCode The test code
     * @param languageId The language ID
     * @return BlInterfaceDetailsDTO containing billing interface details
     */
    private BlInterfaceDetailsDTO buildBlInterfaceDetailsDTO(SubmitRegistrationRequestDTO registrationRequest,
                                                             String vTestDesc,
                                                             String vPerfPhysicianId,
                                                             String vBilledTestYn,
                                                             String vTestCode,
                                                             String languageId,
                                                             String facilityId, Integer lineNo) {


        Map<String, Object> blDetails = registrationService.interfaceCheckInstall(facilityId);

        String blInstalled = blDetails.get("BL_INSTALLED")!=null?blDetails.get("BL_INSTALLED").toString():null;



        return BlInterfaceDetailsDTO.builder()
                .longDesc(vTestDesc)
                .vPrefPhysicianId(vPerfPhysicianId)
                .vBillingTxn(vBilledTestYn)
                .vNdLineNum(lineNo)
                .ndOrderId(registrationRequest.getOrderId())
                .vRelexYn(YesOrNoValue.YES.getValue())
                .episodeType(registrationRequest.getEpisodeType())
                .pBlInstalled(YesOrNoValue.YES.getValue())
                .testCode(vTestCode)
                .patientId(registrationRequest.getPatientId())
                .episodeNo(String.valueOf(registrationRequest.getEpisodeNo()))
                .tfrVisitNo(String.valueOf(registrationRequest.getTfrVisitNo()))
                .facilityId(registrationRequest.getOperatingFacilityId())
                .specRegDate(registrationRequest.getSpecRegdDateTime())
                .languageId(languageId)
                .consultantCode(vPerfPhysicianId)
                .specimenNo(registrationRequest.getSpecimenNo())
                .sectionCode(registrationRequest.getSectionCode())
                .user(registrationRequest.getUser())
                .wsNo(registrationRequest.getWorkStationNo())
                .pBlInstalled(blInstalled)
                .sourceCode(registrationRequest.getSourceCode())
                .build();


    }

    /**
     * PROCEDURE : GET_ORDER_CATALOG_FROM_TEST
     * Gets the order catalog from a test code.
     *
     * @param vTestCode The test code
     * @return The order catalog code
     */
    private String getOrderCatalogFromTest(String vTestCode) {
        return orOrderCatalogRepository.findOrderCatalog(vTestCode);
    }

    /**
     * PROCEDURE : CHECK_ORDER_STATUS_CODE
     * Checks the order status code for validity.
     *
     * @param vStatusType The status type to check
     * @return Map containing status code and validity flag
     */
    public Map<String, String> checkOrderStatusCode(String vStatusType) {
        if (vStatusType == null || vStatusType.trim().isEmpty()) {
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
            vValidYn = YesOrNoValue.NO.getValue();
        }
        if (vStatusCode == null) {
            vValidYn = YesOrNoValue.NO.getValue();
        }
        String statusCode = vStatusCode;
        String validYn = vValidYn;
        log.info("Final vValidYn value: {}", vValidYn);
        Map<String, String> checkOrderStatusCodeMap = new HashMap<>();
        checkOrderStatusCodeMap.put("statusCode", statusCode);
        checkOrderStatusCodeMap.put("validYn", validYn);
        return checkOrderStatusCodeMap;
    }

    /**
     * PROCEDURE : GET_ORDER_CATALOG_DTLS
     * Gets order catalog details for a test code and episode number.
     *
     * @param vTestCode The test code
     * @param episodeNo The episode number
     * @return Map containing order catalog details
     * @throws IOException If there are issues with API calls
     * @throws InterruptedException If the process is interrupted
     */
    Map<String, Object> getOrderCatalogDtls(String vTestCode, String episodeType) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-release", "get-order-catalog")
                .queryParam("moduleId", "RL")
                .queryParam("itemCode", vTestCode)
                .queryParam("episodeType", episodeType);
        String url = uriBuilder.toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        return objectMapper.readValue(response.body(), new TypeReference<>() {
        });
    }

    /**
     * PROCEDURE : UPDATE_BD_TABLE_FOR_SPECIMEN
     * Updates BD laboratory tables for specimen registration.
     *
     * @param params The registration request parameters
     * @param testCode The test code
     * @param ndHmcYn HMC flag
     * @param cancelledYn Cancellation flag
     */
    void updateBdTablesForSpecimen(SubmitRegistrationRequestDTO params, String testCode, String ndHmcYn, String cancelledYn, String facilityId) {
        log.debug("Updating BD tables for specimen: {}", params.getSpecimenNo());
        Map<String, Object> screeenUnitsMap = registrationService.getScreenUnitDetails(params.getSpecimenNo(), params.getOperatingFacilityId());
        String unitNumber = screeenUnitsMap.get("unitNumber") != null ? screeenUnitsMap.get("unitNumber").toString() : null;
        String productCode = screeenUnitsMap.get("productCode") != null ? screeenUnitsMap.get("productCode").toString() : null;
        String sampleType = screeenUnitsMap.get("sampleType") != null ? screeenUnitsMap.get("sampleType").toString() : null;

        String operationalModules = getReportServiceInfo(facilityId);

        if (operationalModules != null && operationalModules.contains("BD|")) {
            if (isHmcUpdateRequired(params, ndHmcYn)) {
                updateHmcTables(params, unitNumber, productCode, testCode);
            } else {
                updateNonHmcTables(params, unitNumber, productCode, testCode, cancelledYn, sampleType);
            }
        }
    }


    public String getReportServiceInfo(String facilityId) {

        String operationalModules = null;

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("GET_OPERATIONAL_MODULES");

        // Register input and output parameters
        query.registerStoredProcedureParameter("P_facility_id", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_operational_modules", String.class, ParameterMode.OUT);


        // Set input parameter
        query.setParameter("P_facility_id", facilityId);

        // Execute stored procedure
        query.execute();
        operationalModules =  query.getOutputParameterValue("P_operational_modules").toString();

        return operationalModules;
    }

    /**
     * Checks whether HMC-related tables require an update based on application version and HMC flag.
     *
     * @param params   DTO containing registration request details.
     * @param ndHmcYn  Flag indicating whether HMC is applicable (Yes/No).
     * @return true if update is required, false otherwise.
     */
    private boolean isHmcUpdateRequired(SubmitRegistrationRequestDTO params, String ndHmcYn) {
        return Variables.VAR_APPLICATION_VERSION.equals(params.getApplicationVersion()) &&
                YesOrNoValue.YES.getValue().equals(ndHmcYn);
    }

    /**
     * Updates HMC-specific lab screen group and test detail tables using the given specimen and test details.
     *
     * @param params        DTO containing registration request details.
     * @param unitNumber    Unit number of the specimen.
     * @param productCode   Product code of the test.
     * @param testCode      Test code to be updated.
     */
    void updateHmcTables(SubmitRegistrationRequestDTO params, String unitNumber, String productCode, String testCode) {
        bdLabScreenGroupDtlRepository.updateSpecimenForHmc(
                Long.valueOf(params.getSpecimenNo()),
                Variables.VAR_RG,
                unitNumber,
                productCode,
                params.getOperatingFacilityId(),
                params.getSectionCode(),
                testCode);
        bdLabScreenTestDtlRepository.updateSpecimenForHmc(
                params.getSpecimenNo(),
                Variables.VAR_RG,
                unitNumber,
                productCode,
                params.getAddedFacilityId(),
                params.getSectionCode(),
                testCode);
    }

    /**
     * Updates non-HMC group and test detail tables using the given test and cancellation information.
     *
     * @param params        DTO containing registration request details.
     * @param unitNumber    Unit number of the specimen.
     * @param productCode   Product code of the test.
     * @param testCode      Test code to be updated.
     * @param cancelledYn   Flag indicating if the test was cancelled.
     * @param sampleType    Type of sample.
     */
    void updateNonHmcTables(SubmitRegistrationRequestDTO params, String unitNumber, String productCode,
                            String testCode, String cancelledYn, String sampleType) {
        String status = getStatusForNonHmc(cancelledYn);
        String cancelledFlag = getCancelledFlag(cancelledYn);

        updateGroupDtlForNonHmc(params, unitNumber, productCode, testCode, cancelledYn, sampleType, status, cancelledFlag);
        updateTestDtlForNonHmc(params, unitNumber, productCode, testCode, cancelledYn, sampleType, status, cancelledFlag);
    }

    /**
     * Determines the specimen status based on cancellation flag.
     *
     * @param cancelledYn Flag indicating if the test was cancelled.
     * @return Status string (e.g., RG or RR).
     */
    String getStatusForNonHmc(String cancelledYn) {
        return YesOrNoValue.YES.getValue().equals(cancelledYn) ? Variables.VAR_RR : Variables.VAR_RG;
    }

    /**
     * Returns the appropriate cancelled flag value (Y/N) based on the input.
     *
     * @param cancelledYn Flag indicating if the test was cancelled.
     * @return "Y" if cancelled, otherwise "N".
     */
    String getCancelledFlag(String cancelledYn) {
        return YesOrNoValue.YES.getValue().equals(cancelledYn) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
    }

    /**
     * Updates the group detail table for non-HMC entries.
     *
     * @param params         DTO containing registration request details.
     * @param unitNumber     Unit number of the specimen.
     * @param productCode    Product code.
     * @param testCode       Test code.
     * @param cancelledYn    Cancellation flag.
     * @param sampleType     Sample type.
     * @param status         Status of the specimen.
     * @param cancelledFlag  Final cancellation flag.
     */
    private void updateGroupDtlForNonHmc(SubmitRegistrationRequestDTO params, String unitNumber, String productCode,
                                         String testCode, String cancelledYn, String sampleType, String status, String cancelledFlag) {
        bdLabScreenGroupDtlRepository.updateSpecimenForNonHmc(
                Long.valueOf(params.getSpecimenNo()),
                status,
                cancelledFlag,
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? cancelledYn : null,
                unitNumber,
                productCode,
                params.getOperatingFacilityId(),
                params.getSectionCode(),
                testCode,
                String.valueOf(sampleType));
    }

    /**
     * Updates the test detail table for non-HMC entries.
     *
     * @param params         DTO containing registration request details.
     * @param unitNumber     Unit number of the specimen.
     * @param productCode    Product code.
     * @param testCode       Test code.
     * @param cancelledYn    Cancellation flag.
     * @param sampleType     Sample type.
     * @param status         Status of the specimen.
     * @param cancelledFlag  Final cancellation flag.
     */
    private void updateTestDtlForNonHmc(SubmitRegistrationRequestDTO params, String unitNumber, String productCode,
                                        String testCode, String cancelledYn, String sampleType, String status, String cancelledFlag) {
        bdLabScreenTestDtlRepository.updateSpecimenForNonHmc(
                params.getSpecimenNo(),
                status,
                cancelledFlag,
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? cancelledYn : null,
                unitNumber,
                productCode,
                params.getOperatingFacilityId(),
                params.getSectionCode(),
                testCode,
                String.valueOf(sampleType));
    }

    /**
     * PROCEDURE : UPDATE_BT_TABLE_FOR_SPECIMEN
     * Updates BT laboratory tables for specimen registration.
     *
     * @param registrationRequestDTO The registration request
     * @param testCode The test code
     * @param cancelledYn Cancellation flag
     */
    void updateBtTablesForSpecimen(SubmitRegistrationRequestDTO registrationRequestDTO, String testCode, String cancelledYn) {
        log.debug("Updating BT tables for specimen: {}", registrationRequestDTO.getSpecimenNo());
        Map<String, Object> screeenUnitsMap = registrationService.getScreenUnitDetails(registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getOperatingFacilityId());
        String unitNumber = screeenUnitsMap.get("unitNumber") != null ? screeenUnitsMap.get("unitNumber").toString() : null;
        String productCode = screeenUnitsMap.get("productCode") != null ? screeenUnitsMap.get("productCode").toString() : null;
        btLabScreenGroupDtlRepository.updateSpecimen(
                registrationRequestDTO.getSpecimenNo(),
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? Variables.VAR_RR : Variables.VAR_RG,
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue(),
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? cancelledYn : null,
                unitNumber, productCode,
                registrationRequestDTO.getAddedFacilityId(),
                registrationRequestDTO.getSectionCode(),
                testCode);
        btLabScreenTestDtlRepository.updateSpecimen(
                registrationRequestDTO.getSpecimenNo(),
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? Variables.VAR_RR : Variables.VAR_RG,
                YesOrNoValue.YES.getValue().equals(cancelledYn) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue(),
                unitNumber,
                productCode,
                registrationRequestDTO.getAddedFacilityId(),
                registrationRequestDTO.getSectionCode(),
                testCode);
    }

    /**
     * PROCEDURE : GET_CATALOG_FROM_TESTS
     * Gets the catalog code from a test code.
     *
     * @param vTestCode The test code
     * @return The catalog code
     */
    public String getCatalogFromTests(String vTestCode) {
        return orOrderCatalogRepository.findOrderCatalogCode(vTestCode);
    }

    /**
     * PROCEDURE : GET_ORDER_STATUS_TYPE
     * Gets order status types based on application version and mode.
     *
     * @param applicationVersion The application version
     * @param mode The mode (REG/CAN)
     * @param l Array to store status types
     */
    void getOrderStatusTypes(String applicationVersion, String mode, String[] l) {
        if (Variables.VAR_REG.equals(mode)) {
            if (Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)) {
                l[0] = NUM_10;
                l[1] = NUM_15;
                l[2] = NUM_20;
                l[3] = NUM_23;
            } else {
                l[0] = NUM_10;
                l[1] = NUM_15;
                l[2] = NUM_10;
                l[3] = NUM_15;
            }
        } else if (Variables.VAR_CAN.equals(mode)) {
            if (Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)) {
                l[0] = NUM_93;
                l[1] = NUM_96;
                l[2] = NUM_99;
                l[3] = NUM_99;
            } else {
                l[0] = NUM_96;
                l[1] = NUM_96;
                l[2] = NUM_99;
                l[3] = NUM_99;
            }
        }
    }

    /**
     * PROCEDURE : CHECK_TEST_ORDERED
     * Checks if a test has already been ordered.
     *
     * @param testCode The test code to check
     * @param applicationVersion The application version
     * @return Map containing ordered flag and order line status
     */
    public Map<String, Object> checkTestOrdered(String testCode, String applicationVersion) {
        log.debug("Checking if test is already ordered: {}", testCode);
        Map<String, Object> result = new HashMap<>();
        String orderedYn = YesOrNoValue.NO.getValue();
        String ordLineStatus = null;
        String orderCatalog = getCatalogFromTests(testCode);
        log.debug("Order catalog retrieved: {}", orderCatalog);
        String[] orderStatusTypes = new String[4];
        getOrderStatusTypes(applicationVersion, "CAN", orderStatusTypes);
        List<String> orderStatusList = Arrays.asList(orderStatusTypes);
        log.debug("Order status types retrieved: {}", orderStatusList);
        List<String> orderDetails = orderLineHistoryRepository.getOrderDetails(orderCatalog, orderStatusList);
        if (!orderDetails.isEmpty()) {
            orderedYn = YesOrNoValue.YES.getValue();
            ordLineStatus = orderDetails.get(0);
        }
        result.put("orderedYn", orderedYn);
        result.put("ordLineStatus", ordLineStatus);
        log.debug("Test order check result: {}", result);
        return result;
    }

    /**
     * PROCEDURE : CHECK_BD_TEST_ORDERED
     * Checks if a BD test has been ordered.
     *
     * @param unitNo The unit number
     * @param productCode The product code
     * @param testCode The test code
     * @return Yes/No value indicating if the test is ordered
     */
    String checkBdTestOrdered(String unitNo, String productCode, String testCode) {
        log.debug("Checking if BD test is ordered: unit={}, product={}, test={}", unitNo, productCode, testCode);
        try {
            int count = bdUnitTestDtlRepository.countOrderedTests(unitNo, productCode, testCode);
            return (count > 0) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
        } catch (Exception e) {
            log.error("Error checking BD test ordered status: {}", e.getMessage(), e);
            return YesOrNoValue.NO.getValue();
        }
    }

    /**
     * PROCEDURE : CHECK_CANCEL_CODE_FOR_SUSPEND
     * Checks cancellation code for suspended tests.
     *
     * @return Map containing cancellation status and details
     * @throws IOException If there are issues with API calls
     * @throws InterruptedException If the process is interrupted
     */
    public Map<String, Object> checkCancelCodeForSuspend() throws IOException, InterruptedException {
        String url = apiEndpoints.getOrder() + "api/order/" + "checkCancelCode";
        log.debug("Initiating API call to check cancellation code with URL: {}", url);
        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        log.debug("Received API response with status code: {}", response.statusCode());
        if (response.statusCode() != 200) {
            log.error("Failed to retrieve cancellation code. Status code: {}, Response body: {}", response.statusCode(), response.body());
            throw new IOException("API call failed with status code: " + response.statusCode());
        }
        Map<String, Object> responseMap = objectMapper.readValue(response.body(), new TypeReference<>() {
        });
        log.info("Successfully parsed API response: {}", responseMap);
        String vStat = YesOrNoValue.NO.getValue();
        String vCancelCode = responseMap.get("cancelCode") != null ? responseMap.get("cancelCode").toString() : null;
        String vLongDesc = responseMap.get("longDesc") != null ? responseMap.get("longDesc").toString() : null;
        log.info("Updated values - vCancelCode: {}, vLongDesc: {}, vStat: {}", vCancelCode, vLongDesc, vStat);
        Map<String, Object> checkCancelCodeForSuspend = new HashMap<>();
        checkCancelCodeForSuspend.put("vStat", vStat);
        checkCancelCodeForSuspend.put("vCancelCode", vCancelCode);
        checkCancelCodeForSuspend.put("vLongDesc", vLongDesc);
        return checkCancelCodeForSuspend;
    }

    /**
     * PROCEDURE : INSERT_BT_REQUEST
     * Inserts BT request information.
     *
     * @param registrationRequest The registration request
     * @param languageId The language ID
     */
    private void insertBtRequest(SubmitRegistrationRequestDTO registrationRequest, String languageId, String testCode) {
        insertReflexTestService.insertBtRequest(registrationRequest, languageId, testCode);
    }

    /**
     * PROCEDURE : update_patient_reorder_test
     * Updates patient reorder test information.
     *
     * @param vTestCode The test code
     * @param vReOrderPeriod The reorder period
     * @param vGroupTestYn Group test flag
     * @param patientId The patient ID
     * @param userId The user ID
     * @param facilityId The facility ID
     */
    private void updatePatientReOrderTest(String vTestCode, Integer vReOrderPeriod, String vGroupTestYn, String patientId, String userId, String facilityId, String workStationNumber) {
        insertReflexTestService.updatePatientReOrderTest(vTestCode, vReOrderPeriod, vGroupTestYn, patientId, userId, facilityId, workStationNumber);
    }

    /**
     * PROCEDURE : INS_RL_TEST_RES_FOR_DUP_TEST
     * Inserts test results for duplicate tests.
     *
     * @param patientId The patient ID
     * @param specimenNo The specimen number
     * @param sectionCode The section code
     * @param listOfTestCode List of test codes
     * @param facilityId The facility ID
     * @param languageId The language ID
     */
    void insRlTestResForDupTest(String patientId, String specimenNo, String sectionCode, List<String> listOfTestCode, String facilityId, String languageId) {
        postFormsCommitService.insRlTestResForDupTest(patientId, specimenNo, sectionCode, listOfTestCode, facilityId, languageId);
    }

    /**
     * PROCEDURE : insert_analyzer_test_balert
     * Inserts analyzer test alert.
     *
     * @param lSpecimenNo The specimen number
     * @param lTestCode The test code
     * @param lMode The mode
     * @param facilityId The facility ID
     * @param userId The user ID
     */
    void insertAnalyerTestBalert(String lSpecimenNo, String lTestCode, String lMode, String facilityId, String userId, String workStation) {
        insertReflexTestService.insertAnalyerTestBalert(lSpecimenNo, lTestCode, lMode, facilityId, userId, workStation);
    }

    /**
     * PROCEDURE : BL_INTERFACE_DETAIL_INSERT
     * Inserts BL interface details.
     *
     * @param blInterfaceDetailsDto The interface details DTO
     * @throws IOException If there are issues with API calls
     * @throws InterruptedException If the process is interrupted
     */
    public void blInterfaceDetailsInsert(BlInterfaceDetailsDTO blInterfaceDetailsDto) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "bl-interface-details");
        String finalUrl = uriBuilder.toUriString();
        String requestBody = objectMapper.writeValueAsString(blInterfaceDetailsDto);
        apiService.makeApiCallForPost(finalUrl, requestBody);
    }

    /**
     * PROCEDURE : BL_INTERFACE_ERROR_HANDLER
     * Handles BL interface errors.
     *
     * @param requestDTO The service panel details request
     * @return Map containing error details
     */
    Map<String, Object> blInterfaceErrorHandler(ServPanelDetailsRequestDTO requestDTO) {
        return registrationService.blInterfaceErrorHandler(requestDTO);
    }

    /**
     * Procedure : RLORDUPD.update_order_line_status_can
     * Updates order line status for cancellation.
     *
     * @param vOrderId The order ID
     * @param vOrderTypeCode The order type code
     * @param vTestCode The test code
     * @param vDetailsCancelReason The cancellation reason
     * @param vMordStatus The order status
     * @param vUserId The user ID
     * @param vFacilityId The facility ID
     * @throws IOException If there are issues with API calls
     * @throws InterruptedException If the process is interrupted
     */
    void updateOrderLineStatusCan(String vOrderId, String vOrderTypeCode, String vTestCode, String vDetailsCancelReason, String vMordStatus, String vUserId, String vFacilityId) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-release", "update-line-status")
                .queryParam("orderId", vOrderId)
                .queryParam("ordTypeCode", vOrderTypeCode)
                .queryParam("testCode", vTestCode)
                .queryParam("detailsCancelReason", vDetailsCancelReason)
                .queryParam("mordStatus", vMordStatus)
                .queryParam("userId", vUserId)
                .queryParam("facilityId", vFacilityId);
        String url = uriBuilder.toUriString();
        apiService.makeApiCallForGet(url);
    }

    /**
     * PROCEDURE : GET_MAX_ORDER_LINE_NO
     * Gets the maximum order line number for an order.
     *
     * @param orderTypeCode The order type code
     * @param orderId The order ID
     * @return The maximum order line number
     */
    private Integer getMaxOrderLineNo(String orderTypeCode, String orderId) {
        log.debug("Getting max order line number for order: {}, type: {}", orderId, orderTypeCode);

        try {
            Integer maxLineNo = orderLineRepository.findMaxLineNo(orderId, orderTypeCode);
            return maxLineNo != null ? maxLineNo : 0;
        } catch (Exception e) {
            log.error("Error retrieving max order line number: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * PROCEDURE : POST_INSERT_BILL_LOGIC
     * Handles post-insert billing logic.
     *
     * @param mode The mode
     * @param registrationRequest The registration request
     * @param testCode The test code
     * @param includeSuspendTestYn Whether to include suspended tests
     */
    void postInsertBillLogic(String mode, SubmitRegistrationRequestDTO registrationRequest, String testCode, String includeSuspendTestYn) throws IOException, InterruptedException {

        Map<String, Object>  orderedYnMap  = checkTestOrdered(testCode, APPLICATION_VERSION);
        String orderYN = orderedYnMap.get("orderedYn")!=null?orderedYnMap.get("orderedYn").toString():YesOrNoValue.NO.getValue();
        String orderTestYn = "";

        Long specimenNo = helperService.convertStringToLong(registrationRequest.getSpecimenNo());

        Integer currentLineNum = rlRequestDetailRepository.getLineNum(specimenNo, testCode);
        int lineNumber = (currentLineNum != null ? currentLineNum : 0) + 1;

        if(registrationRequest.getOrderId()!=null && !orderYN.equalsIgnoreCase(YesOrNoValue.YES.getValue())){
            orderTestYn = Variables.VAR_Y;
        }else{
            orderTestYn =YesOrNoValue.NO.getValue();
        }


        String billedYn = Variables.VAR_N;
        int pMax = 0;
        boolean hasOrder = registrationRequest.getOrderId() != null ? Boolean.TRUE : Boolean.FALSE;
        if (!hasOrder || !YesOrNoValue.YES.getValue().equals(includeSuspendTestYn)) {
            return;
        }
        String lineNum = helperService.safeCastObjectToString(lineNumber);
        if(mode.equalsIgnoreCase(Variables.VAR_B) && orderTestYn.equalsIgnoreCase(YesOrNoValue.NO.getValue())) {
            pMax = insertReflexTestService.rlInsertOrder(Variables.VAR_L, registrationRequest.getOrderId(), registrationRequest.getOrderTypeCode(), testCode, registrationRequest.getSpecimenNo(), lineNum, registrationRequest.getUser(), registrationRequest.getOperatingFacilityId(), billedYn, registrationRequest.getWorkStationNo() );
        }
        Long pMaxLong = helperService.safeCastObjectToLong(pMax, null);
        boolean isModeNullOrB = mode == null || "B".equals(mode);
        boolean shouldUpdateOrderLine = isModeNullOrB && Variables.VAR_N.equals(orderTestYn);
        boolean shouldUpdateBilledStatus = "A".equals(mode) && hasOrder && YesOrNoValue.YES.getValue().equals(billedYn);
        if (shouldUpdateOrderLine) {
            int updated = rlRequestDetailRepository.updateOrderLineNo(
                    pMaxLong,
                    registrationRequest.getPatientId(),
                    registrationRequest.getSpecimenNo(),
                    registrationRequest.getOperatingFacilityId(),
                    testCode
            );
            if (updated > 0) {
                log.debug("Updated order line number for test: {}", testCode);
            }
        }
        if (shouldUpdateBilledStatus) {
            int updated = orOrderLineRepository.updateBilledStatus(
                    registrationRequest.getOrderId(),
                    registrationRequest.getOrderTypeCode(),
                    testCode,
                    billedYn
            );
            if (updated > 0) {
                log.debug("Updated billed status for test: {}", testCode);
            }
        }
    }
    /**
     * PROCEDURE : INSERT_INTERVAL_TEST
     * Inserts interval test information.
     *
     * @param specimenNo The specimen number
     * @param intervalNo The interval number
     * @param testCode The test code
     * @param seqNo The sequence number
     * @param facilityId The facility ID
     */
    void insertIntervalTest(Long specimenNo, Long intervalNo, String testCode, Integer seqNo, String facilityId) {
        TestCode testCodeEntity = testCodeRepository.findByTestCode(testCode);
        String groupTestYn = testCodeEntity.getGroupTestYn() != null ? testCodeEntity.getGroupTestYn() : YesOrNoValue.NO.getValue();
        String intervalTestYn = testCodeEntity.getIntervalTestYn() != null ? testCodeEntity.getIntervalTestYn() : YesOrNoValue.NO.getValue();

        if (YesOrNoValue.NO.getValue().equals(groupTestYn) && YesOrNoValue.YES.getValue().equals(intervalTestYn)) {
            insertSingleIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId, testCode);
        } else if (YesOrNoValue.YES.getValue().equals(groupTestYn)) {
            List<String> groupTestDetails = testCodeRepository.findTestCodesByGroupTestCodeAndIntervalTestYn(testCode);
            for (String detail : groupTestDetails) {
                insertSingleIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId, detail);
            }
        }
    }

    /**
     * Inserts a single {@link RlIntervalTestSpecimen} record into the repository if it doesn't already exist.
     * <p>
     * The method checks whether a record with the specified {@code specimenNo}, {@code facilityId}, and {@code testCode}
     * already exists. If not, it creates a new {@link RlIntervalTestSpecimen} object with the provided parameters
     * and saves it to the repository.
     *
     * @param specimenNo   the unique identifier for the specimen
     * @param intervalNo   the interval test specimen number
     * @param groupTestCode the group test code associated with the specimen
     * @param seqNo        the sequence number (nullable)
     * @param facilityId   the ID of the operating facility
     * @param testCode     the test code to be inserted
     */
    void insertSingleIntervalTest(Long specimenNo, Long intervalNo, String groupTestCode, Integer seqNo, String facilityId, String testCode) {
        long count = rlIntervalTestSpecimenRepository.countBySpecimenNoAndFacilityIdAndTestCode(specimenNo, facilityId, testCode);
        if (count == 0) {
            RlIntervalTestSpecimen specimen = new RlIntervalTestSpecimen();
            specimen.setOperatingFacilityId(facilityId);
            specimen.setSpecimenNo(specimenNo);
            specimen.setIntervalTestSpecimenNo(intervalNo);
            specimen.setGroupTestCode(groupTestCode);
            specimen.setTestCode(testCode);
            specimen.setSeqNo(seqNo != null ? Long.valueOf(seqNo) : null);
            rlIntervalTestSpecimenRepository.save(specimen);
        }
    }

    /**
     * PROCEURE : blUpdIntRecForChrgStage
     * Updates BL interface record for charge stage.
     *
     * @param facilityId The facility ID
     * @param moduleId The module ID
     * @param ordRegnNum The order registration number
     * @param ordRegnLineNum The order registration line number
     * @param ordItemCode The order item code
     * @return UpdateRecordForCompletion containing update status
     */

    public Map<String, Object> blUpdInt(String facilityId, String moduleId, Long ordRegnNum, String ordRegnLineNum, String ordItemCode) throws DataAccessException {
        Map<String, Object> response = new HashMap<>();
        String chargeStage = CHARGE_STAGE_REG;
        Long orderRegistrationLineNum = 1L;

        log.debug("Starting blUpdInt with facilityId={}, moduleId={}, ordRegnNum={}, ordRegnLineNum={}, ordItemCode={}",
                facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode);

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.BL_UPD_INT_REC_FOR_CHRG_STAGE");

        // Register input and output parameters
        query.registerStoredProcedureParameter("P_FACILITY_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_MODULE_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ORD_REGN_NUM", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ORD_REGN_LINE_NUM", Long.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ORD_CUR_CHARGE_STAGE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_ORD_ITEM_CODE", String.class, ParameterMode.IN);

        query.registerStoredProcedureParameter("P_ERR_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        // Set input parameters
        query.setParameter("P_FACILITY_ID", facilityId);
        query.setParameter("P_MODULE_ID", moduleId);
        query.setParameter("P_ORD_REGN_NUM", ordRegnNum);
        query.setParameter("P_ORD_REGN_LINE_NUM", orderRegistrationLineNum);
        query.setParameter("P_ORD_CUR_CHARGE_STAGE", chargeStage);
        query.setParameter("P_ORD_ITEM_CODE", ordItemCode);

        log.debug("Stored procedure parameters set. Executing procedure...");

        // Execute stored procedure
        query.execute();

        // Get output values
        String errorCode = (String) query.getOutputParameterValue("P_ERR_CODE");
        String errorText = (String) query.getOutputParameterValue("P_ERROR_TEXT");

        response.put("errorCode", errorCode);
        response.put("errorText", errorText);

        log.debug("Stored procedure executed. errorCode={}, errorText={}", errorCode, errorText);

        return response;
    }

    /**
     * Creates a test result entity.
     *
     * @param registrationRequest The registration request
     * @param testCode The test code
     * @param groupTestCode The group test code
     * @param sectionCode The section code
     * @param groupSeqNo The group sequence number
     * @param testSeqNo The test sequence number
     * @param testComments The test comments
     * @param cancelledYn Cancellation flag
     * @param hideTestYn Hide test flag
     * @param subSection The subsection code
     * @param subSectionInd The subsection indicator
     * @param donorSpecimen Donor specimen flag
     * @return RlTestResult entity
     */
    RlTestResult createTestResult(SubmitRegistrationRequestDTO registrationRequest, String testCode,
                                  String groupTestCode, String sectionCode, Long groupSeqNo,
                                  Long testSeqNo, Map<String, String> testComments,
                                  String cancelledYn, String hideTestYn, String subSection,
                                  String subSectionInd, String donorSpecimen) {
        Function<String, Date> stringToDate = dateStr -> {
            if(dateStr == null){
                return null;
            }
            SimpleDateFormat formatter = new SimpleDateFormat(Variables.DATE_FORMAT);
            try {
                return formatter.parse(dateStr);
            } catch (ParseException e) {
                return null;
            }
        };
        TestCodesDTO value = Optional.ofNullable(registrationRequest.getTestCode())
                .stream()
                .flatMap(Collection::stream)
                .filter(t -> Objects.equals(testCode, t.getTestCode()))
                .findFirst()
                .orElse(null);
        RlTestResult testResult = new RlTestResult();
        RlTestResultId id = new RlTestResultId();
        id.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
        id.setSpecimenNo(Long.parseLong(registrationRequest.getSpecimenNo()));
        id.setPatientId(registrationRequest.getPatientId());
        id.setTestCode(testCode);
        id.setGroupTestCode(groupTestCode);
        testResult.setId(id);
        testResult.setSectionCode(sectionCode);
        testResult.setGroupSeqNo(groupSeqNo);
        testResult.setTestSeqNo(testSeqNo);
        testResult.setAddedById(registrationRequest.getUser());
        testResult.setModifiedById(registrationRequest.getUser());
        testResult.setAddedDate(stringToDate.apply(registrationRequest.getAddedDate()));
        testResult.setModifiedDate(stringToDate.apply(registrationRequest.getModifiedDate()));
        if (testComments != null) {
            testResult.setResultCommentCode1(testComments.get("CD1"));
            testResult.setResultCommentDesc1(testComments.get("CM1"));
            testResult.setResultCommentCode2(testComments.get("CD2"));
            testResult.setResultCommentDesc2(testComments.get("CM2"));
            testResult.setResultCommentCode3(testComments.get("CD3"));
            testResult.setResultCommentDesc3(testComments.get("CM3"));
            testResult.setResultCommentCode4(testComments.get("CD4"));
            testResult.setResultCommentDesc4(testComments.get("CM4"));
        }
        testResult.setCancelled(cancelledYn);
        testResult.setAddedAtWsNo(registrationRequest.getWorkStationNo());
        testResult.setAddedFacilityId(registrationRequest.getAddedFacilityId());
        testResult.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
        testResult.setModifiedFacilityId(registrationRequest.getModifiedFacilityId());
        testResult.setHideTest(hideTestYn);
        if(value != null) {
            testResult.setNumericPrefix(value.getNumericPrefix());
            testResult.setNumericResult(value.getNumericResult());
        }
        testResult.setDonorSpecimen(donorSpecimen);
        testResult.setSubSectionCode(subSection);
        testResult.setSubSectionCodeInd(subSectionInd);
        return testResult;
    }

    /**
     * PROCEURE : CHECK_FOR_PROMPT_TESTS
     * Checks for prompt tests in a group test.
     *
     * @param detailBlkTestCode The detail block test code
     * @return Map containing prompt test details
     */
    public Map<String, Object> checkForPromptTests(String detailBlkTestCode) {
        Map<String, Object> result = new HashMap<>();
        List<Object[]> c1 = rlRequestHeaderRepository.findTestDetailsByGroupTestCode(detailBlkTestCode);
        String promptGroupYn = YesOrNoValue.NO.getValue();
        String promptGroupTest = null;
        String promptTest = null;
        for (Object[] row : c1) {
            String promptResultYn = row[1] != null ? row[1].toString() : YesOrNoValue.NO.getValue();

            if (YesOrNoValue.YES.getValue().equals(promptResultYn)) {
                promptGroupYn = YesOrNoValue.YES.getValue();
                promptGroupTest = row[0] != null ? row[0].toString() : null;
                promptTest = row[2] != null ? row[2].toString() : null;
                String ndErrorYn = row[3] != null ? row[3].toString() : null;

                result.put("ndErrorYn", ndErrorYn);
                break;
            }
        }
        result.put("promptGroupYn", promptGroupYn);
        result.put("promptGroupTest", promptGroupTest);
        result.put("promptTest", promptTest);
        return result;
    }

    /**
     * PROCEDURE : UPDATE_INTERVAL_TEST
     * Updates interval test information.
     *
     * @param specimenNo The specimen number
     * @param intervalNo The interval number
     * @param testCode The test code
     * @param seqNo The sequence number
     * @param facilityId The facility ID
     * @param orderId The order ID
     * @param orderTypeCode The order type code
     */
    void updateIntervalTest(String specimenNo, Long intervalNo, String testCode, Long seqNo, String facilityId, String orderId, String orderTypeCode) {
        UpdateIntervalDTO rlTestCode = testCodeRepository.findTestYns(testCode);
        String groupTestYn = Optional.ofNullable(rlTestCode.getGroupTestYn()).orElse(YesOrNoValue.NO.getValue());
        String intervalTestYn = Optional.ofNullable(rlTestCode.getIntervalTestYn()).orElse(YesOrNoValue.NO.getValue());
        String facilityIdStr = String.valueOf(facilityId);
        Long specimenNoLong = specimenNo != null ? Long.valueOf(specimenNo) : null;

        if (isNonGroupIntervalTest(groupTestYn, intervalTestYn)) {
            processSingleIntervalTest(specimenNo, specimenNoLong, intervalNo, testCode, seqNo, facilityIdStr, orderId, orderTypeCode);
        } else {
            processGroupIntervalTests(specimenNo, specimenNoLong, intervalNo, testCode, seqNo, facilityIdStr, orderId, orderTypeCode);
        }
    }

    /**
     * Processes a single test associated with a specimen for interval testing.
     *
     * @param specimenNo       the specimen number (string representation)
     * @param specimenNoLong   the specimen number (long representation)
     * @param intervalNo       the interval number for the test
     * @param testCode         the test code to process
     * @param seqNo            the sequence number
     * @param facilityId       the ID of the operating facility
     * @param orderId          the order ID
     * @param orderTypeCode    the order type code
     */
    private void processSingleIntervalTest(String specimenNo, Long specimenNoLong, Long intervalNo, String testCode, Long seqNo, String facilityId, String orderId, String orderTypeCode) {
        if (rlIntervalTestSpecimenRepository.countBySpecimenAndTest(specimenNo, testCode, facilityId) == 0) {
            handleIntervalTestCreation(specimenNoLong, intervalNo, testCode, testCode, seqNo, facilityId, orderId, orderTypeCode);
        }
    }

    /**
     * Processes a group of tests associated with a specimen for interval testing.
     *
     * @param specimenNo       the specimen number (string representation)
     * @param specimenNoLong   the specimen number (long representation)
     * @param intervalNo       the interval number for the tests
     * @param groupTestCode    the code of the group test
     * @param seqNo            the sequence number
     * @param facilityId       the ID of the operating facility
     * @param orderId          the order ID
     * @param orderTypeCode    the order type code
     */
    private void processGroupIntervalTests(String specimenNo, Long specimenNoLong, Long intervalNo, String groupTestCode, Long seqNo, String facilityId, String orderId, String orderTypeCode) {
        List<String> testCodes = rlGroupTestDetailRepository.findTestCodesByGroupTestCode(groupTestCode);
        testCodes.forEach(innerTestCode -> {
            if (rlIntervalTestSpecimenRepository.countBySpecimenAndTest(specimenNo, innerTestCode, facilityId) == 0) {
                handleIntervalTestCreation(specimenNoLong, intervalNo, groupTestCode, innerTestCode, seqNo, facilityId, orderId, orderTypeCode);
            }
        });
    }

    /**
     * Handles creation or update of an interval test based on whether it already exists.
     *
     * @param specimenNo       the specimen number
     * @param intervalNo       the interval number
     * @param groupTestCode    the group test code
     * @param testCode         the individual test code
     * @param seqNo            the sequence number
     * @param facilityId       the facility ID
     * @param orderId          the order ID
     * @param orderTypeCode    the order type code
     */
    private void handleIntervalTestCreation(Long specimenNo, Long intervalNo, String groupTestCode, String testCode, Long seqNo, String facilityId, String orderId, String orderTypeCode) {
        if (rlIntervalTestSpecimenRepository.countByOrderAndTest(orderId, orderTypeCode, testCode, facilityId) == 0) {
            createNewIntervalTest(specimenNo, intervalNo, groupTestCode, testCode, seqNo, facilityId, orderId, orderTypeCode);
        } else {
            updateExistingIntervalTest(specimenNo, intervalNo, testCode, seqNo, facilityId, orderId, orderTypeCode);
        }
    }

    /**
     * Creates a new interval test specimen record.
     *
     * @param specimenNo       the specimen number
     * @param intervalNo       the interval number
     * @param groupTestCode    the group test code
     * @param testCode         the test code
     * @param seqNo            the sequence number
     * @param facilityId       the facility ID
     * @param orderId          the order ID
     * @param orderTypeCode    the order type code
     */
    private void createNewIntervalTest(Long specimenNo, Long intervalNo, String groupTestCode, String testCode, Long seqNo, String facilityId, String orderId, String orderTypeCode) {
        RlIntervalTestSpecimen newSpecimen = new RlIntervalTestSpecimen();
        newSpecimen.setOperatingFacilityId(facilityId);
        newSpecimen.setSpecimenNo(specimenNo);
        newSpecimen.setIntervalTestSpecimenNo(intervalNo);
        newSpecimen.setGroupTestCode(groupTestCode);
        newSpecimen.setTestCode(testCode);
        newSpecimen.setSeqNo(seqNo);
        newSpecimen.setOrderId(orderId);
        newSpecimen.setOrderTypeCode(orderTypeCode);
        rlIntervalTestSpecimenRepository.save(newSpecimen);
    }

    /**
     * Updates an existing interval test specimen with new specimen and interval data.
     *
     * @param specimenNo       the new specimen number
     * @param intervalNo       the new interval number
     * @param testCode         the test code
     * @param seqNo            the sequence number
     * @param facilityId       the facility ID
     * @param orderId          the order ID
     * @param orderTypeCode    the order type code
     */
    private void updateExistingIntervalTest(Long specimenNo, Long intervalNo, String testCode, Long seqNo, String facilityId, String orderId, String orderTypeCode) {
        Optional<RlIntervalTestSpecimen> existing = rlIntervalTestSpecimenRepository.findByOrderIdAndOrderTypeCodeAndOperatingFacilityIdAndTestCodeAndSeqNo(
                orderId, orderTypeCode, facilityId, testCode, seqNo);
        existing.ifPresent(specimen -> {
            specimen.setSpecimenNo(specimenNo);
            specimen.setIntervalTestSpecimenNo(intervalNo);
            rlIntervalTestSpecimenRepository.save(specimen);
        });
    }

    /**
     * Determines if a test is a non-group interval test based on flags.
     *
     * @param groupTestYn      "Y" or "N" indicating if it's a group test
     * @param intervalTestYn   "Y" or "N" indicating if it's an interval test
     * @return true if it's not a group test but is an interval test
     */
    private boolean isNonGroupIntervalTest(String groupTestYn, String intervalTestYn) {
        return YesOrNoValue.NO.getValue().equals(groupTestYn) &&
                YesOrNoValue.YES.getValue().equals(intervalTestYn);
    }

	/**
	 * PROCEDURE : INSERT_RL_REFERRED_REQUEST Inserts referred request information.
	 *
	 * @param tCode                The test code
	 * @param lGroupTestYn         Group test flag
	 * @param vCancelledYn         Cancellation flag
	 * @param validationRequestDTO The validation request
	 */
    void insertRlReferredRequest(String tCode, String lGroupTestYn, String vCancelledYn,
                                 SubmitRegistrationRequestDTO validationRequestDTO) {
		int vCnt;
		int lCount;
		String patientId = validationRequestDTO.getPatientId();
		String userId = validationRequestDTO.getUser();
		String wsNo = validationRequestDTO.getWorkStationNo();
		String facilityId = validationRequestDTO.getOperatingFacilityId();
		String specimenNo = validationRequestDTO.getSpecimenNo();
		String sectionCode = validationRequestDTO.getSectionCode();
		log.debug("Fetching referred test details for FacilityId: {}, TestCode: {}", facilityId, tCode);
		ReferredRequestDto referredRequest = referredTestCodeAndDescriptionRepository
				.fetchReferredTestDetails(facilityId, tCode);
		if (referredRequest != null) {
			String lLabCode = referredRequest.getReferredLabCode();
			lCount = 1;
			if (referredRequest.getReferredLabCode() == null && referredRequest.getUnits() == null
					&& referredRequest.getLeadTime() == null) {
				lCount = 0;
				log.debug("Referred test details are missing; skipping insert.");
			}
			if (lCount > 0) {
				log.debug("Checking if referred specimen already exists for SpecimenNo: {}, TestCode: {}", specimenNo,
						tCode);
				vCnt = rlReferredSpecimensRepository.countReferredSpecimens(facilityId, specimenNo, tCode, sectionCode);
				if (vCnt == 0) {
					log.debug("No existing referred specimen found. Proceeding to insert for SpecimenNo: {}",
							specimenNo);
					RlReferredSpecimens rlReferredSpecimens = new RlReferredSpecimens();
					RlReferredSpecimensId id = new RlReferredSpecimensId();
					id.setOperatingFacilityId(facilityId);
					id.setReferredLabCode(lLabCode);
					id.setTestCode(tCode);
					rlReferredSpecimens.setSectionCode(sectionCode);
					try {
						id.setSpecimenNo(Long.valueOf(specimenNo));
					} catch (NumberFormatException e) {
						log.error("Invalid specimen number format: {}", specimenNo, e);
					}
					rlReferredSpecimens.setId(id);
					rlReferredSpecimens.setPatientId(patientId);
					rlReferredSpecimens.setGroupTestYn(lGroupTestYn);
					rlReferredSpecimens.setAddedById(userId);
					rlReferredSpecimens.setModifiedById(userId);
					rlReferredSpecimens.setAddedDate(Timestamp.valueOf(LocalDateTime.now()));
					rlReferredSpecimens.setModifiedDate(Timestamp.valueOf(LocalDateTime.now()));
					rlReferredSpecimens.setAddedAtWsNo(wsNo);
					rlReferredSpecimens.setAddedFacilityId(facilityId);
					rlReferredSpecimens.setModifiedAtWsNo(wsNo);
					rlReferredSpecimens.setModifiedFacilityId(facilityId);
					rlReferredSpecimens.setCancelledYn(vCancelledYn);
					rlReferredSpecimensRepository.save(rlReferredSpecimens);
					log.debug("Referred specimen inserted successfully for SpecimenNo: {}", specimenNo);
				} else {
					log.debug("Referred specimen already exists for SpecimenNo: {}, skipping insert.", specimenNo);
				}
			}
		} else {
			log.debug(
					"referredRequest is null from referredTestCodeAndDescriptionRepository.fetchReferredTestDetails(facilityId, tCode) thus skipping insert.");
		}
	}

    /**
     * PROCEDURE : INSERT_RL_PROMPT_RESULT_TEXT
     * Inserts prompt result text.
     *
     * @param registrationRequest The registration request
     * @param groupTestCode The group test code
     * @param testCode The test code
     */
    void insertRlPromptResultText(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode, String testCode) {
        log.debug("Inserting prompt result text for SpecimenNo: {}, GroupTestCode: {}, TestCode: {}", registrationRequest.getSpecimenNo(), groupTestCode, testCode);
        insertReflexTestService.rlInsertPromptResultText(registrationRequest, groupTestCode, testCode);
    }

    /**
     * Validates BL interface test parameters based on test code, episode type, and facility configuration.
     *
     * @param testCode                 the code for the test being validated
     * @param orderTestYn             flag indicating if this is an order test
     * @param languageId              the ID of the language for localization purposes
     * @param registrationRequestDTO  the DTO containing registration and order details
     * @return a map containing service panel indicator, billing service code, and charging stage if interfaced
     * @throws IOException            if there is an I/O error during external service calls
     * @throws InterruptedException   if the thread is interrupted during processing
     */
    public Map<String, Object> blInterfaceTestValidations(String testCode, String orderTestYn, String languageId, SubmitRegistrationRequestDTO registrationRequestDTO) throws IOException, InterruptedException {


        log.debug("Starting BL Interface Test Validations for testCode: {}, orderTestYn: {}, languageId: {}", testCode, orderTestYn, languageId);

        Map<String, Object> interfaceDetails = registrationService.interfaceCheckInstall(registrationRequestDTO.getOperatingFacilityId());


        Map<String, Object> interfaceTestValidationsMap = new HashMap<>();
        String blInterfaced = interfaceDetails.get("BL_INTERFACED") != null
                ? interfaceDetails.get("BL_INTERFACED").toString()
                : YesOrNoValue.NO.getValue();

        String patientClass = "";
        String vEpisodeType = registrationRequestDTO.getEpisodeType();

        Map<String, Object> episodeTypeMap = getBlEpisodeType(
                registrationRequestDTO.getOrderId(),
                registrationRequestDTO.getOrderTypeCode(),
                registrationRequestDTO.getApplicationVersion(),
                registrationRequestDTO.getOperatingFacilityId());

        String blEpisodeType = episodeTypeMap.get("blEpisodeType") != null
                ? episodeTypeMap.get("blEpisodeType").toString()
                : null;

        String headerBlkPatientClass = episodeTypeMap.get("patientClass") != null
                ? episodeTypeMap.get("patientClass").toString()
                : null;

        if (blInterfaced.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {

            log.debug("BL interfaced is enabled.");

            if (vEpisodeType.equalsIgnoreCase(EpisodeType.R.getValue())
                    || vEpisodeType.equalsIgnoreCase(EpisodeType.H.getValue())) {
                patientClass = "XT";
            }

            if (blEpisodeType == null) {
                log.debug("blEpisodeType is null, attempting to retrieve using patientClass: {}", headerBlkPatientClass);
                Map<String, Object> getEpisodeTypeFromClassMap = getEpisodeTypeFromClass(headerBlkPatientClass, registrationRequestDTO.getOrderId());

                String foundYN = getEpisodeTypeFromClassMap.get("foundYn") != null
                        ? getEpisodeTypeFromClassMap.get("foundYn").toString()
                        : YesOrNoValue.NO.getValue();

                if (foundYN.equalsIgnoreCase(YesOrNoValue.NO.getValue())) {
                    log.debug("Episode type not found for patientClass. Defaulting based on episode type.");

                    if (vEpisodeType.equals(EpisodeType.H.getValue())) {
                        vEpisodeType = EpisodeType.R.getValue();
                    } else {
                        vEpisodeType = registrationRequestDTO.getEpisodeType();
                    }

                    blEpisodeType = vEpisodeType;
                }
            }

            vEpisodeType = blEpisodeType;
            log.debug("Final episode type used for lookup: {}", vEpisodeType);

            Map<String, Object> orderCatalogDetails = getOrderCatalogDtls(testCode, vEpisodeType);
            log.debug("Order catalog details: {}", orderCatalogDetails);

            String servPanelInd = orderCatalogDetails.get("servPanelInd") != null
                    ? orderCatalogDetails.get("servPanelInd").toString()
                    : null;

            String blngServCode = orderCatalogDetails.get("servPanelCode") != null
                    ? orderCatalogDetails.get("servPanelCode").toString()
                    : null;

            String chargingStage = orderCatalogDetails.get("chargingStage") != null
                    ? orderCatalogDetails.get("chargingStage").toString()
                    : null;

            interfaceTestValidationsMap.put("servPanelInd", servPanelInd);
            interfaceTestValidationsMap.put("blngServCode", blngServCode);
            interfaceTestValidationsMap.put("chargingStage", chargingStage);
        }

        log.debug("BL Interface Test Validations result: {}", interfaceTestValidationsMap);
        return interfaceTestValidationsMap;
    }

    /**
     * Calls the external order API to retrieve the episode type and patient class for a given order.
     *
     * @param orderId             the unique ID of the order
     * @param orderTypeCode       the code representing the type of the order
     * @param applicationVersion  the version of the application
     * @param facilityId          the facility's unique ID
     * @return a map containing the episode type and patient class
     * @throws IOException if an I/O error occurs during the API call
     * @throws InterruptedException if the thread is interrupted during the API call
     */
    Map<String, Object> getBlEpisodeType(String orderId, String orderTypeCode, String applicationVersion, String facilityId)
            throws IOException, InterruptedException {


        log.debug("Calling getBlEpisodeType with orderId: {}, orderTypeCode: {}, applicationVersion: {}, facilityId: {}",
                orderId, orderTypeCode, applicationVersion, facilityId);

        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "getEpisodeType")
                .queryParam("orderId", orderId)
                .queryParam("orderTypeCode", orderTypeCode)
                .queryParam("applicationVersion", applicationVersion)
                .queryParam("facilityId", facilityId)
                .toUriString();

        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        log.debug("Received response from getEpisodeType API for orderId {}: {}", orderId, response.body());

        Map<String, Object> getEpisodeTypeMap = objectMapper.readValue(response.body(), Map.class);
        return getEpisodeTypeMap;
    }

    /**
     * Retrieves episode type information from the repository based on the patient class.
     * If the episode type is "R" and orderId is provided, it updates the episode type to "V".
     * In case of any exception, the method defaults foundYn to "N".
     *
     * @param patientClass the class of the patient (e.g., "I", "O", "E")
     * @param orderId      the order identifier used for additional logic
     * @return a map containing:
     *         - blEpisodeType
     *         - foundYn (Yes/No)
     *         - episodeType (possibly overridden to "V")
     * @throws DataAccessException if the repository access fails
     */
    Map<String, Object> getEpisodeTypeFromClass(String patientClass, String orderId) throws DataAccessException {
        Map<String, Object> filteredData = new HashMap<>();

        try {
            log.debug("Fetching episode type from class for patientClass: {}, orderId: {}", patientClass, orderId);

            Map<String, Object> episodeTypeMap = tissueDescTypeRepository.getEpisodeTypeFromClass(patientClass);
            log.debug("Episode type map retrieved: {}", episodeTypeMap);

            String blEpisodeType = episodeTypeMap.get("blEpisodeType") != null ? episodeTypeMap.get("blEpisodeType").toString() : null;
            String foundYN = episodeTypeMap.get("foundYn") != null ? episodeTypeMap.get("foundYn").toString() : null;
            String episodeType = episodeTypeMap.get("episodeType") != null ? episodeTypeMap.get("episodeType").toString() : null;

            filteredData.put("blEpisodeType", blEpisodeType);
            filteredData.put("foundYn", foundYN);
            filteredData.put("episodeType", episodeType);

            if (orderId != null && "R".equalsIgnoreCase(episodeType)) {
                filteredData.put("episodeType", "V");
                log.debug("Episode type changed from 'R' to 'V' for orderId: {}", orderId);
            }

        } catch (Exception e) {
            log.error("Error occurred while fetching episode type from class for patientClass: {}", patientClass, e);
            filteredData.put("foundYn", YesOrNoValue.NO.getValue());
        }

        return filteredData;
    }

    /**
     * Retrieves billing details for a given test code based on service details and conditions such as system-defined flags,
     * perform site code, and ND HMC indicator.
     *
     * @param testCode                 the test code
     * @param sectionCode              the section code
     * @param languageId              the language identifier
     * @param registrationRequestDTO   DTO containing registration data such as perform site and facility ID
     * @param ndHmcYn                 indicator for ND HMC
     * @return a map of billing details if applicable
     * @throws IOException            if an I/O error occurs
     * @throws InterruptedException   if the operation is interrupted
     */
    public Map<String, Object> getTestCodeDescForServDetails(String testCode, String sectionCode, String languageId, SubmitRegistrationRequestDTO registrationRequestDTO, String ndHmcYn) throws IOException, InterruptedException {

        log.debug("Fetching test code description for testCode: {}, sectionCode: {}, languageId: {}", testCode, sectionCode, languageId);

        Optional<RLTestCodeLangVW> testDetails = rlTestCodeLangVWRepository.findLongDescAndAddedDate(testCode, sectionCode, languageId);

        String systemDefinedYn = testDetails.get().getSystemDefinedYn() != null ? testDetails.get().getSystemDefinedYn() : YesOrNoValue.NO.getValue();
        String systemDefinedInd = testDetails.get().getSystemDefinedInd() != null ? testDetails.get().getSystemDefinedInd() : "!";

        String performSiteCode = registrationRequestDTO.getPerformSiteCode();
        log.debug("SystemDefinedYn: {}, SystemDefinedInd: {}, PerformSiteCode: {}", systemDefinedYn, systemDefinedInd, performSiteCode);

        if (!systemDefinedYn.equalsIgnoreCase(YesOrNoValue.YES.getValue()) && !systemDefinedInd.equalsIgnoreCase("BTS_UNIT")) {
            if (performSiteCode == null) {
                Map<String, Object> statusDetails = tissueDescTypeRepository.getStatusDetails(registrationRequestDTO.getOperatingFacilityId(), testCode);
                log.debug("Status details without performSiteCode: {}", statusDetails);

                if (statusDetails == null) {
                    Map<String, String> referOutMap = populateOrderTestService.checkInReferOutForVStat(testCode, registrationRequestDTO.getOperatingFacilityId());
                    String stat = referOutMap.get("vStat") != null ? referOutMap.get("vStat") : null;
                    log.debug("ReferOut VStat: {}", stat);
                }
            } else {
                tissueDescTypeRepository.getStatusDetailsWhenPerformSiteCode(testCode, performSiteCode, registrationRequestDTO.getOperatingFacilityId());
                log.debug("Fetched status details with performSiteCode.");
            }
        }

        String orderCatalog;
        String orderTestYn = YesOrNoValue.YES.getValue();
        OrderCatalogForTestCodeDescriptionDTO orderCatalogForTestCodeDescriptionDTO = new OrderCatalogForTestCodeDescriptionDTO();

        if (ndHmcYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
            orderCatalog = populateOrderTestService.getOrderCatalogFromTest(testCode);
        } else {
            orderCatalog = insertReflexTestService.getCatalogFromTests(testCode);
        }
        log.debug("OrderCatalog: {}", orderCatalog);

        if (orderCatalog != null) {
            orderCatalogForTestCodeDescriptionDTO = orOrderCatalogRepository.findOrderCatalogByCode(orderCatalog);
        }

        Map<String, Object> billDetails = new HashMap<>();
        String detailBlkBillYn = orderCatalogForTestCodeDescriptionDTO.getBill() != null ? orderCatalogForTestCodeDescriptionDTO.getBill() : YesOrNoValue.NO.getValue();

        if (detailBlkBillYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
            billDetails = checkAndGetBillAmt(registrationRequestDTO, testCode, orderTestYn, languageId);
            log.debug("Billing details computed: {}", billDetails);
        }

        return billDetails;
    }

    //CHECK_AND_GET_BILL_AMT
    Map<String, Object> checkAndGetBillAmt(SubmitRegistrationRequestDTO registrationRequestDTO, String vTestCode, String vOrderTestYn, String languageId) throws IOException, InterruptedException {
        Map<String, String> checkBlInterfaceInstalled = registrationService.checkBlInterfaceInstalled(registrationRequestDTO.getOperatingFacilityId());
        String pBlInterfaced = checkBlInterfaceInstalled.get("P_BL_INTERFACED");
        String pBlInstalled = checkBlInterfaceInstalled.get("P_BL_INSTALLED");
        Map<String, Object> detailsMap = blInterfaceTestValidations(vTestCode, vOrderTestYn, languageId, registrationRequestDTO);

        String lShouldBillYn = "N";
        String vServPanelInd = detailsMap.get("servPanelInd")!=null?detailsMap.get("servPanelInd").toString():null;
        String blngServCode = detailsMap.get("blngServCode")!=null?detailsMap.get("blngServCode").toString():null;
        String chargingStage = detailsMap.get("chargingStage")!=null?detailsMap.get("chargingStage").toString():null;
        if(Arrays.asList("ORD", "REG").contains(chargingStage)){
            lShouldBillYn = "Y";
        }

        return detailsMap;
    }




}