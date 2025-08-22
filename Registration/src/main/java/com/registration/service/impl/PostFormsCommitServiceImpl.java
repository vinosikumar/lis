package com.registration.service.impl;

import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.ColumnType;
import com.registration.constant.Variables;
import com.registration.dto.*;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.model.*;
import com.registration.model.compositekeys.RlRequestDetailId;
import com.registration.repository.*;
import com.registration.service.InsertReflexTestService;
import com.registration.service.PostFormsCommitService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostFormsCommitServiceImpl implements PostFormsCommitService {


    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final ApiService apiService;
    private final RlIntervalTestTempRepository rlIntervalTestTempRepository;
    private final RlRequestDetailRepository rlRequestDetailRepository;
    private final TestCodeRepository testCodeRepository;
    private final NeonateMotherSpecimenRepository neonateMotherSpecimenRepository;
    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;
    private final OROrderRepository orOrderRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    private final ApiEndpoints apiEndpoints;
    private final RlOnlineInstrumentRepository rlOnlineInstrumentRepository;
    private final RlOnlineInstrumentTestRepository rlOnlineInstrumentTestRepository;
    private final RlSpecimenBarcodeRepository rlSpecimenBarcodeRepository;
    private final RLParamRepository rlParamRepository;
    private final RlSpecimenTypeForTestRepository rlSpecimenTypeForTestRepository;
    private final RegistrationServiceImpl registrationServiceImpl;
    private final RlDupTestInsertRepository rlDupTestInsertRepository;
    private final RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    private final OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    private final OrOrderLineHisVwRepository orOrderLineHisVwRepository;
    private final InsertReflexTestService insertReflexTestService;
    private final RecordGroupRedisService recordGroupRedisService;
    private final HelperService helperService;
    private static final String RECORD_GROUP_REFLEX = "Reflex";
    private static final String FUNCTION_NAME_REG = "REGISTRATION";
    private final ReferInTestCodeRepository referInTestCodeRepository;


    public static final String ERROR_CODE = "errorCode";
    public static final String ERROR_TEXT = "errorText";




    @PersistenceContext
    private final EntityManager entityManager;


    /**
     * Implementation of the PL/SQL POST_FORMS_COMMIT procedure.
     * This method handles post-commit operations for registration forms.
     *
     * @param registrationRequest The registration request containing all necessary data
     * @param languageId The language ID for error messages
     * @throws IOException If there's an error in API calls
     * @throws InterruptedException If the operation is interrupted
     */


    public void postFormsCommit(SubmitRegistrationRequestDTO registrationRequest, String languageId)
            throws IOException, InterruptedException {

        String requestCheck = getRequestCheck(registrationRequest.getOperatingFacilityId(), registrationRequest.getSectionCode(), languageId, registrationRequest.getRequestCheckFlag());
        registrationRequest.setRequestCheck(requestCheck);

        reflexOrderTest(registrationRequest.getTestCode(), registrationRequest.getSpecimenNo(), registrationRequest.getConsultantCode(), languageId, registrationRequest.getSectionCode(), registrationRequest.getUser());
        includeReflexTest(registrationRequest.getSpecimenNo(), registrationRequest, languageId);

        // Insert blood group if HMC is enabled
        insertBloodGroupIfHmcEnabled(registrationRequest, languageId);

        // Process specimen-related operations
        if (registrationRequest.getSpecimenNo() != null) {
            processSpecimenOperations(registrationRequest, languageId);
        }

        // Insert analyzer requests if not verification
        if (requestCheck!=null && !"V".equals(requestCheck)) {
            insertRlAnalyzerRequests(registrationRequest.getSpecimenNo(), registrationRequest.getSectionCode(), registrationRequest.getAddedFacilityId(), registrationRequest.getWorkStationNo());
        }

        // Handle neonate specimen
        handleNeonateSpecimen(registrationRequest, languageId);

        // Delete interval test temp records
        deleteIntervalTestTempRecords(registrationRequest, languageId);

        BlInterfaceDTO blInterfaceDTO = new BlInterfaceDTO();
        Map<String, Object> billingMap = getBlReferralDetails(registrationRequest.getSourceCode());
        String chargePostMode = billingMap.get("chargePostingMode")!=null?billingMap.get("chargePostingMode").toString():null;
        String linkedPatientId = billingMap.get("linkedPatientId")!=null?billingMap.get("linkedPatientId").toString():null;

        Long specimenNo = helperService.convertStringToLong(registrationRequest.getSpecimenNo());

        RequestHeader requestHeader = rlRequestHeaderRepository.findSpecimenDetails(specimenNo, registrationRequest.getOperatingFacilityId());
        String billYn = requestHeader.getBill()!=null?requestHeader.getBill():YesOrNoValue.NO.getValue();
        String episodeType = registrationRequest.getEpisodeType();
        blInterfaceDTO.setEpisodeType(episodeType);
        blInterfaceDTO.setPatientId(registrationRequest.getPatientId());
        blInterfaceDTO.setEpisodeId(registrationRequest.getEpisodeNo());
        blInterfaceDTO.setVisitId(registrationRequest.getTfrVisitNo());
        blInterfaceDTO.setOrderId(registrationRequest.getOrderId());
        blInterfaceDTO.setModuleId("RL");
        blInterfaceDTO.setSpecimenNo(registrationRequest.getSpecimenNo());
        blInterfaceDTO.setUserId(registrationRequest.getUser());
        blInterfaceDTO.setWorkStationNo(registrationRequest.getWorkStationNo());
        blInterfaceDTO.setFacilityId(registrationRequest.getOperatingFacilityId());
        blInterfaceDTO.setLinkedPatientId(linkedPatientId);

       Map<String, Object> interfaceMap =  registrationServiceImpl.interfaceCheckInstall(registrationRequest.getOperatingFacilityId());

       String blInterfaced = interfaceMap.get("BL_INTERFACED")!=null? interfaceMap.get("BL_INTERFACED").toString():YesOrNoValue.NO.getValue();
       blInterfaceDTO.setPBlInterfaced(blInterfaced);

        if(billYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())){
            if(episodeType.contains("I") || episodeType.equalsIgnoreCase("O") || episodeType.equalsIgnoreCase("H") || (episodeType.equalsIgnoreCase("R") &&  "B".equalsIgnoreCase(chargePostMode))){
                blInterfacePostFormsCommit(blInterfaceDTO);
            }
        }

    }

    /** Helper Method to Insert Blood Group */
    void insertBloodGroupIfHmcEnabled(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException {
        HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
        String ndHmcYn = ndHmcYnResponse.body();

        if ("Y".equals(ndHmcYn)) {
            insertBloodRhesDonorPat(
                    registrationRequest.getAddedFacilityId(),
                    languageId,
                    registrationRequest.getSectionCode(),
                    registrationRequest.getSpecimenNo(),
                    registrationRequest.getPatientId(),
                    registrationRequest.getUser(),
                    registrationRequest.getWorkStationNo()
            );
        }
    }



    void processSpecimenOperations(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException {
        String specimenNo = registrationRequest.getSpecimenNo();
        String facilityId = registrationRequest.getOperatingFacilityId();

        // Update max detail line number
        Integer maxDtlLineNo = rlRequestDetailRepository.findMaxLineNo(specimenNo, facilityId);
        rlRequestHeaderRepository.updateMaxDtlLineNo(specimenNo, maxDtlLineNo, facilityId);

        // Check for cancelled tests
        Long activeTestCount = rlRequestDetailRepository.countActiveTests(specimenNo, facilityId);

        if (activeTestCount == 0) {
            handleCancelledTests(registrationRequest, languageId, specimenNo);
        }
    }

    /** Helper Method to Handle Cancelled Tests */
    void handleCancelledTests(SubmitRegistrationRequestDTO registrationRequest, String languageId, String specimenNo) throws IOException, InterruptedException {
        String vCancelCode = null;
        String vLongDesc = null;
        String vStat = null;

        // Get cancel code for suspend
        Map<String, Object> cancelData = registrationServiceImpl.checkCancelCodeForSuspend(vCancelCode, vLongDesc, vStat);
        vCancelCode = cancelData.get("vCancelCode") != null ? cancelData.get("vCancelCode").toString() : null;
        vLongDesc = cancelData.get("vLongDesc") != null ? cancelData.get("vLongDesc").toString() : null;

        // Update request header for cancellation
        rlRequestHeaderRepository.updateHeaderForCancellation(specimenNo, vCancelCode, vLongDesc, "R");

        // Update order status if order exists
        if (registrationRequest.getOrderId() != null) {
            updateOrderStatus(registrationRequest, languageId, specimenNo, vLongDesc);
        }
    }

    /** Helper Method to Update Order Status */
    void updateOrderStatus(SubmitRegistrationRequestDTO registrationRequest, String languageId, String specimenNo, String cancelReason) {
        String errorCode = updateOrderStatusCan(
                specimenNo,
                registrationRequest.getOrderId(),
                registrationRequest.getOrderTypeCode(),
                registrationRequest.getUser(),
                cancelReason // cancelReason
        );

        if (errorCode != null) {
            throw new BusinessException(errorCode, registrationServiceImpl.getErrorMessageByErrorCode(errorCode, languageId));
        }
    }

    /** Helper Method to Handle Neonate Specimen */

    public void handleNeonateSpecimen(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException {
        String neonateSpecimen = rlNeonateSpecYn(registrationRequest.getOrderId(), registrationRequest.getOrderTypeCode());
        if ("Y".equals(neonateSpecimen)) {
            insertNeonateMotherSpecimen(registrationRequest, languageId, "Y"); // Assuming ndHmcYn is "Y"
        }
    }

    /** Helper Method to Delete Interval Test Temp Records */
    void deleteIntervalTestTempRecords(SubmitRegistrationRequestDTO registrationRequest, String languageId) {
        try {
            rlIntervalTestTempRepository.deleteRecordPostFormsCommit(registrationRequest.getOrderedFacilityId(), registrationRequest.getUser());
        } catch (Exception e) {
            String errorMessage = ErrorCodes.ERROR_RL7080 + "- " + registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7080, languageId);
            log.error("No records found to delete in interval test temp. Error: {}", errorMessage);
            throw new BusinessException(ErrorCodes.ERROR_RL7080, errorMessage);
        }
    }




    /**
     * Java implementation of the PL/SQL procedure UPDATE_ORDER_STATUS_CAN.
     * Updates the order status based on various conditions and counts.
     *
     * @param specimenNo The specimen number
     * @param orderId The order ID
     * @param orderTypeCode The order type code
     * @param headerCancelReason The cancellation reason
     * @param user The user making the update
     * @return The status code (null if successful, error code if failed)
     */
    public String updateOrderStatusCan(
            String specimenNo, String orderId, String orderTypeCode, String user, String headerCancelReason) {

        log.info("Starting updateOrderStatusCan for orderId: {}, orderTypeCode: {}", orderId, orderTypeCode);
        String vStat = null;

        try {
            Integer itemCount = orOrderLineRepository.countActiveOrderLines(orderId, orderTypeCode);
            Integer resultedCount = orOrderLineRepository.countResultedOrderLines(orderId, orderTypeCode);
            Integer processedCount = orOrderLineRepository.countProcessedOrderLines(orderId, orderTypeCode);
            Integer lCount = rlRequestDetailRepository.countActiveRequestDetails(specimenNo);
            Integer kCount = rlRequestDetailRepository.countNonOpenRequestDetails(specimenNo);

            // Get the order status
            OrderStatusDetails statusDetails = determineOrderStatus(itemCount, resultedCount, processedCount, lCount, kCount);
            if (statusDetails == null) {
                return "RL3244"; // Invalid status
            }

            // Fetch and update order
            Optional<OrOrder> orderOpt = orOrderRepository.findByOrderIdAndOrderTypeCode(orderId, orderTypeCode);
            if (orderOpt.isEmpty()) {
                log.error("Order not found for orderId: {} and orderTypeCode: {}", orderId, orderTypeCode);
                return "RL3239";
            }

            updateOrder(orderOpt.get(), user, headerCancelReason, statusDetails);

        } catch (Exception e) {
            log.error("Error in updateOrderStatusCan", e);
            return "RL3239";
        }

        return vStat;
    }

    /**
     * Determines the order and line status codes based on count conditions.
     */
    OrderStatusDetails determineOrderStatus(
            int itemCount, int resultedCount, int processedCount, int lCount, int kCount) {

        String vOrdStatusType;
        String vOrdLineStatusType;
        if (resultedCount == itemCount && lCount == 0) {
            vOrdStatusType = (itemCount == 0) ? "96" : "60";
            vOrdLineStatusType = (itemCount == 0) ? "96" : "85";
        } else if (processedCount > 0) {
            vOrdStatusType = "52";
            vOrdLineStatusType = "52";
        } else if (resultedCount > 0 || kCount > 0) {
            vOrdStatusType = "55";
            vOrdLineStatusType = "80";
        } else {
            vOrdStatusType = "25";
            vOrdLineStatusType = "25";
        }

        Map<String, String> orderStatusMap = registrationServiceImpl.checkOrderStatusCode(vOrdStatusType);
        Map<String, String> lineStatusMap = registrationServiceImpl.checkOrderStatusCode(vOrdLineStatusType);

        if (!"Y".equals(orderStatusMap.get("validYn"))) {
            return null;
        }

        return new OrderStatusDetails(orderStatusMap.get("statusCode"), lineStatusMap.get("statusCode"));
    }

    /**
     * Updates the order with new status and modifies necessary fields.
     */
    private void updateOrder(OrOrder order, String user, String headerCancelReason, OrderStatusDetails statusDetails) {
        order.setOrderStatus(statusDetails.orderStatusCode);
        order.setResultStatus(statusDetails.orderStatusCode);

        if ("96".equals(statusDetails.orderStatusCode)) {
            order.setCanReason(headerCancelReason);
        }

        order.setModifiedById(user);
        order.setModifiedDate(new Date());
        orOrderRepository.save(order);
    }

    /**
     * Helper class to hold order status details.
     */
    private static class OrderStatusDetails {
        String orderStatusCode;
        String orderLineStatusCode;

        public OrderStatusDetails(String orderStatusCode, String orderLineStatusCode) {
            this.orderStatusCode = orderStatusCode;
            this.orderLineStatusCode = orderLineStatusCode;
        }
    }

    /**
     * Calls the Acknowledge service to insert analyzer requests.
     * This method makes an API call to the Acknowledge service's insertAnalyzerRequest endpoint.
     *
     * @param specimenNo The specimen number for which to insert analyzer requests
     * @throws IOException If there's an error making the API call
     * @throws InterruptedException If the API call is interrupted
     */
    void insertRlAnalyzerRequests(String specimenNo, String sectionCode, String facilityId, String wsNo) throws IOException, InterruptedException {
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getAcknowledge())
                .path("/api/acknowledge/insertAnalyzerRequest")
                .queryParam("facilityId", facilityId)
                .queryParam("specimenNo", specimenNo)
                .queryParam("sectionCode", sectionCode)
                .queryParam("wsNo", wsNo)
                .toUriString();

        // Make the API call
        HttpResponse<String> response = apiService.makeApiCallForGet(url);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to insert analyzer request. Status code: {}, Response: {}",
                    response.statusCode(), response.body());
        } else {
            log.info("Successfully inserted analyzer request for specimenNo: {}", specimenNo);
        }
    }

    void insertBloodRhesDonorPat(String facilityId, String languageId, String sectionCode, String specimenNumber, String patientId, String userId, String wsNo) throws IOException, InterruptedException {


        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                .path("/api/patient/insert-blood-rhes-donor-test")
                .queryParam("facilityId", facilityId)
                .queryParam("languageId", languageId)
                .queryParam("sectionCode", sectionCode)
                .queryParam("specimenNumber", specimenNumber)
                .queryParam("patientId", patientId)
                .queryParam("userId", userId)
                .queryParam("wsNo", wsNo)
                .toUriString();

        HttpResponse<String> response = apiService.makeApiCallForPost(url, null);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to insert blood rhesus donor test. Status code: {}, Response: {}",
                    response.statusCode(), response.body());
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                    "Failed to insert blood rhesus donor test"
            );
        }

    }

    /**
     * Java implementation of the PL/SQL procedure INSERT_NEONATE_MOTHER_SPECIMEN.
     * This method handles the insertion and processing of neonate mother specimens.
     *
     * @param registrationRequest The registration request containing all necessary data
     * @throws BusinessException If there are any business validation errors
     */

    public void insertNeonateMotherSpecimen(SubmitRegistrationRequestDTO registrationRequest, String languageId, String ndHmcYn) throws IOException, InterruptedException {
        NeonateTestCodeDTO neonateTestCodeDTO = getNeonateTestCode(registrationRequest.getOrderId(), registrationRequest.getOrderTypeCode());
        Map<String, String> btParam = getFromBtParam();

        List<NeonateMotherSpecimenDTO> specimens = neonateMotherSpecimenRepository.findCustomSpecimens(
                registrationRequest.getOrderId(),
                registrationRequest.getOrderTypeCode(),
                registrationRequest.getOperatingFacilityId()
        );

        for (NeonateMotherSpecimenDTO specimen : specimens) {
            processSpecimen(specimen, registrationRequest, neonateTestCodeDTO, btParam, languageId, ndHmcYn);
        }
    }


    public void processSpecimen(NeonateMotherSpecimenDTO specimen, SubmitRegistrationRequestDTO registrationRequest,
                                 NeonateTestCodeDTO neonateTestCodeDTO, Map<String, String> btParam,
                                 String languageId, String ndHmcYn) throws IOException, InterruptedException {
        if (!"N".equals(specimen.getNnSpecimenNoYn())) {
            return;
        }

        Long specimenNo = generateSpecimenNo(specimen, registrationRequest, ndHmcYn, languageId);

        RequestHeader requestHeader = createRequestHeader(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        rlRequestHeaderRepository.save(requestHeader);

        RlRequestDetail requestDetail = createRequestDetail(specimenNo, registrationRequest, neonateTestCodeDTO, btParam);
        rlRequestDetailRepository.save(requestDetail);

        registrationServiceImpl.updateProcedureCoding(
                neonateTestCodeDTO.getMotherPatientId(),
                specimenNo,
                neonateTestCodeDTO.getNeonateTestCode(),
                registrationRequest.getOperatingFacilityId(),
                "Q",
                ndHmcYn
        );

        updateSpecimenNumbers(specimenNo, registrationRequest);

        if (!"R".equals(registrationRequest.getRequestCheck())) {
            insertAnalyzerTestBAlert(
                    registrationRequest.getSpecimenNo(),
                    neonateTestCodeDTO.getNeonateTestCode(),
                    "A",
                    registrationRequest.getModifiedFacilityId(),
                    registrationRequest.getSectionCode(),
                    registrationRequest.getUser(),
                    registrationRequest.getWorkStationNo()
            );
        }
    }

    Long generateSpecimenNo(NeonateMotherSpecimenDTO specimen, SubmitRegistrationRequestDTO registrationRequest, String ndHmcYn, String languageId) throws IOException, InterruptedException {
        Long specimenNo = specimen.getSpecimenNo();

        if ("Y".equals(registrationRequest.getSpecGenYn()) && specimenNo == null) {
            if ("2.1".equals(registrationRequest.getApplicationVersion()) ||
                    ("N".equals(ndHmcYn) && "N".equals(rlRequestDetailRepository.getSpecimenUnique()))) {
                return registrationServiceImpl.genSpecimenSeries(
                        0L,
                        registrationRequest.getOrderedFacilityId(),
                        registrationRequest.getOperatingFacilityId(),
                        registrationRequest.getOrderTypeCode(),
                        registrationRequest.getUser(),
                        languageId
                ).longValue();
            } else {
                return genSpecimenSeriesEh(specimenNo,
                        registrationRequest.getOrderedFacilityId(),
                        registrationRequest.getModifiedFacilityId(),
                        registrationRequest.getOrderTypeCode(),
                        registrationRequest.getWorkStationNo(),
                        registrationRequest.getUser(),
                        languageId
                );
            }
        }
        return specimenNo;
    }

    RequestHeader createRequestHeader(Long specimenNo, SubmitRegistrationRequestDTO registrationRequest,
                                      NeonateTestCodeDTO neonateTestCodeDTO, Map<String, String> btParam
    ) {
        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
        requestHeader.setSpecimenNo(specimenNo);
        requestHeader.setPatientId(neonateTestCodeDTO.getMotherPatientId());
        requestHeader.setEpisodeType(neonateTestCodeDTO.getMotherEpisodeType());
        requestHeader.setSourceType("E");
        requestHeader.setSourceCode(btParam.get("sourceCode"));
        requestHeader.setConsultantCode(btParam.get(Variables.CONSULTANT_CODE));
        requestHeader.setOrderedFacilityId(registrationRequest.getOrderedFacilityId() != null ?
                registrationRequest.getOrderedFacilityId() : registrationRequest.getOperatingFacilityId());
        requestHeader.setAddedById(registrationRequest.getUser());
        requestHeader.setAddedAtWsNo(registrationRequest.getWorkStationNo());
        requestHeader.setModifiedById(registrationRequest.getUser());
        requestHeader.setModifiedAtWsNo(registrationRequest.getWorkStationNo());

        return requestHeader;
    }

    RlRequestDetail createRequestDetail(Long specimenNo, SubmitRegistrationRequestDTO registrationRequest,
                                        NeonateTestCodeDTO neonateTestCodeDTO, Map<String, String> btParam) {
        RlRequestDetail requestDetail = new RlRequestDetail();
        RlRequestDetailId requestDetailId = new RlRequestDetailId();
        requestDetailId.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
        requestDetailId.setSpecimenNo(specimenNo);
        requestDetailId.setPatientId(neonateTestCodeDTO.getMotherPatientId());
        requestDetailId.setTestCode(neonateTestCodeDTO.getNeonateTestCode());
        requestDetail.setId(requestDetailId);

        requestDetail.setGroupTestYn((String) testCodeRepository.findTestCodeDetails(neonateTestCodeDTO.getNeonateTestCode()).get("group_test_yn"));
        requestDetail.setResultStatus("O");
        requestDetail.setAddedById(registrationRequest.getUser());
        requestDetail.setAddedAtWsNo(registrationRequest.getWorkStationNo());
        requestDetail.setModifiedById(registrationRequest.getUser());
        requestDetail.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
        requestDetail.setPerformingPhysicianId(btParam.get(Variables.CONSULTANT_CODE));

        return requestDetail;
    }

    void updateSpecimenNumbers(Long specimenNo, SubmitRegistrationRequestDTO registrationRequest) {
        neonateMotherSpecimenRepository.updateSpecimenNoForNeonateY(
                Long.valueOf(registrationRequest.getSpecimenNo()),
                registrationRequest.getOrderId(),
                registrationRequest.getOrderTypeCode(),
                registrationRequest.getOperatingFacilityId()
        );

        neonateMotherSpecimenRepository.updateSpecimenNoForNeonateN(
                specimenNo,
                Long.valueOf(registrationRequest.getSpecimenNo()),
                registrationRequest.getOrderId(),
                registrationRequest.getOrderTypeCode(),
                registrationRequest.getOperatingFacilityId()
        );
    }

    /**
     * Java implementation of the PL/SQL procedure GEN_SPECIMEN_SERIES_EH.
     * Generates a specimen series number using enterprise-wide logic.
     *
     * @param specimenNo The specimen number to be generated/updated
     * @param orderedFacilityId The facility ID where the order originated
     * @param facilityId The current facility ID
     * @param orderTypeCode The type code for the order
     * @param wsNo The workstation number
     * @param user The user performing the operation
     * @param languageId The language ID for error messages
     * @return The generated specimen number
     * @throws BusinessException If there are any business validation errors
     */
    Long genSpecimenSeriesEh(
            Long specimenNo,
            String orderedFacilityId,
            String facilityId,
            String orderTypeCode,
            String wsNo,
            String user,
            String languageId) throws IOException, InterruptedException {



        String collLabelGenRule = null;
        String reportExecInd = null;
        String errorCode = null;
        String errorText = null;

        // PROCEDURE: RL_SPECIMEN_NO_GENERATE.GET_SPECIMEN_NO
        // Get specimen number using the specimen number generator service
        Map<String, Object> specimenNoMap = registrationServiceImpl.getSpecimenNo(
                "RL",
                orderedFacilityId,
                facilityId,
                orderTypeCode,
                collLabelGenRule,
                (long) Math.toIntExact(specimenNo),
                reportExecInd,
                errorCode,
                wsNo,
                user
        );

        specimenNo = (Long) specimenNoMap.get("vSpecimenNo");
        errorCode = (String) specimenNoMap.get("vErrorCode");


        // Handle error cases
        if (errorCode != null) {
            if (errorCode.startsWith("RL")) {
                throw new BusinessException(errorCode, registrationServiceImpl.getErrorMessageByErrorCode(errorCode, languageId));
            } else {

                String logMessage = String.format(
                        "Table Locked:RL_SECTION_CTL_DTL.,USER:%s,SPECIMEN:%d",
                        user, specimenNo
                );
                log.error(logMessage);
                throw new BusinessException(errorCode, errorCode + "- " + registrationServiceImpl.getErrorMessageByErrorCode(errorCode, languageId));
            }
        } else if (specimenNo == null || specimenNo == 0) {
            errorText = "Error Occurred while getting the next Specimen number..try again";
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(),
                    errorText
            );
        }

        return specimenNo;


    }

    /**
     * Java implementation of PL/SQL procedure GET_FROM_BT_PARAM.
     * Retrieves source code and consultant code from BT_PARAM table.
     *
     * @return Map containing sourceCode, consultantCode, and status
     */
    Map<String, String> getFromBtParam() {
        Map<String, String> result = new HashMap<>();
        result.put("stat", "N"); // Default status


        Object[] btParam = neonateMotherSpecimenRepository.getBtParamValues();

        Object[] eachBtParam = (Object[]) btParam[0];

        if (eachBtParam!=null) {
            result.put("sourceCode", eachBtParam[0].toString());
            result.put("consultantCode", eachBtParam[1].toString());
            result.put("stat", "Y");
        }


        return result;
    }

    /**
     * Java implementation of the PL/SQL procedure INSERT_ANALYZER_TEST_BALERT.
     * This method handles the insertion of analyzer test records for BACTALERT instruments.
     *
     * @param specimenNo The specimen number
     * @param testCode The test code
     * @param mode The mode of operation ('A' for add, 'D' for delete)
     * @param facilityId The facility ID
     * @param sectionCode The section code
     * @param user The user ID
     * @param wsNo The workstation number
     */

    public void insertAnalyzerTestBAlert(String specimenNo, String testCode, String mode,
                                         String facilityId, String sectionCode, String user, String wsNo) {

        // Get group test indicator for the test code
        String groupTestYn = testCodeRepository.findGroupTestYnByTestCode(testCode);
        groupTestYn = groupTestYn != null ? groupTestYn : "N";

        // Get instrument codes for BACTALERT
        List<String> instrumentCodes = rlOnlineInstrumentRepository.findInstrumentCodesForBactalert(facilityId);

        for (String instrumentCode : instrumentCodes) {
            if ("Y".equals(groupTestYn)) {
                // Handle group test
                List<String> groupTestCodes = rlGroupTestDetailRepository.findVGroupTestCode(testCode);

                for (String groupTestCode : groupTestCodes) {
                    processTestForInstrument(Integer.valueOf(specimenNo), groupTestCode, instrumentCode, mode,
                            facilityId, sectionCode, user, wsNo);
                }
            } else {
                // Handle single test
                processTestForInstrument(Integer.valueOf(specimenNo), testCode, instrumentCode, mode,
                        facilityId, sectionCode, user, wsNo);
            }
        }

    }

    /**
     * Helper method to process a single test for an instrument.
     * This handles both insertion and deletion of specimen barcode records.
     */
    public void processTestForInstrument(Integer specimenNo, String testCode, String instrumentCode, String mode,
                                          String facilityId, String sectionCode, String user, String wsNo) {

        // Check if test exists for the instrument
        String testExists = rlOnlineInstrumentTestRepository.findTestExists(facilityId, instrumentCode, testCode);

        if (testExists != null) {
            if ("A".equals(mode != null ? mode : "A")) {
                // Add mode
                int count = rlSpecimenBarcodeRepository.countBySpecimenAndInstrument(
                        specimenNo, facilityId, instrumentCode, testCode);

                if (count == 0) {
                    RlSpecimenBarcode barcode = new RlSpecimenBarcode();
                    barcode.setOperatingFacilityId(facilityId);
                    barcode.setSpecimenNo(Long.valueOf(specimenNo));
                    barcode.setInstCode(instrumentCode);
                    barcode.setTestCode(testCode);
                    barcode.setSectionCode(sectionCode);
                    barcode.setAddedDate(new Date());
                    barcode.setAddedById(user);
                    barcode.setModifiedDate(new Date());
                    barcode.setModifiedById(user);
                    barcode.setAddedAtWsNo(wsNo);
                    barcode.setAddedFacilityId(facilityId);
                    barcode.setModifiedAtWsNo(wsNo);
                    barcode.setModifiedFacilityId(facilityId);

                    rlSpecimenBarcodeRepository.save(barcode);
                }
            } else {
                // Delete mode
                rlSpecimenBarcodeRepository.deleteBySpecimenAndInstrument(
                        specimenNo, instrumentCode, facilityId, testCode);
            }
        }

    }

    /**
     * Java implementation of the PL/SQL procedure GET_NEONATE_TEST_CODE.
     * This method retrieves neonate test code and related information.
     *
     * @param orderId The order ID
     * @param orderTypeCode The order type code
     * @return NeonateTestCodeDTO containing the neonate test information and status
     */
    public NeonateTestCodeDTO getNeonateTestCode(String orderId, String orderTypeCode) {
        NeonateTestCodeDTO result = new NeonateTestCodeDTO();


        // Get neonate test code from RL_PARAM
        String neonateTestCode = rlParamRepository.findNeonateOrBloodTypingTestCode();

        if (neonateTestCode == null) {
            result.setStatus("N");
            result.setErrorText("Neonate Test Code is not setup.");
            return result;
        }

        result.setNeonateTestCode(neonateTestCode);

        // Get specimen type code from RL_TEST_CODE
        String specimenTypeCode = testCodeRepository.findSpecimenTypeCodeByTestCode(neonateTestCode);

        // If specimen type code is not found in RL_TEST_CODE, try RL_SPECIMEN_TYPE_FOR_TEST
        if (specimenTypeCode == null) {
            try {
                specimenTypeCode = rlSpecimenTypeForTestRepository.findFirstSpecimenTypeCodeByTestCode(neonateTestCode);
            } catch (Exception e) {
                log.error("Error getting specimen type from RL_SPECIMEN_TYPE_FOR_TEST: {}", e.getMessage());
                result.setStatus("N");
                result.setErrorText(e.getMessage());
                return result;
            }
        }

        result.setSpecimenTypeCode(specimenTypeCode);

        // If order ID and type code are provided, get mother patient details
        if (orderId != null && orderTypeCode != null) {

            NeonateMotherPatientDTO neonateDto =  rlNeonateMotherPatientName(orderId, orderTypeCode);
            if(neonateDto.getStatus().equalsIgnoreCase("Y")){
                result.setSpecimenTypeCode(null);
            }
            result.setStatus("Y");
        }



        return result;
    }

    /**
     * Java implementation of the PL/SQL procedure RL_NEONATE_MOTHER_PATIENT_NAME.
     * This method retrieves mother patient details for neonate specimens.
     *
     * @param orderId The order ID
     * @param orderTypeCode The order type code
     * @return NeonateMotherPatientDTO containing mother patient details and status
     */
    public NeonateMotherPatientDTO rlNeonateMotherPatientName(String orderId, String orderTypeCode) {
        NeonateMotherPatientDTO result = new NeonateMotherPatientDTO();

        try {
            // Get debug flag from RL_PARAM
            String debugYn = rlParamRepository.findDebugYn().orElse("N");

            if ("Y".equals(debugYn)) {
                log.debug("Start rl_neonate_mother_patient_name()");
            }

            // Fetch mother patient details
            fetchMotherPatientDetails(orderId, orderTypeCode, result, debugYn);

            if ("Y".equals(debugYn) && result.getErrorText() == null) {
                log.debug("Mother Name: {}", result.getMotherPatientName());
            }

            if ("Y".equals(debugYn)) {
                log.debug("End rl_neonate_mother_patient_name()");
            }

        } catch (Exception e) {
            result.setStatus("N");
            result.setErrorText("rl_neo_mother_pat_name():" + e.getMessage());
            log.error(result.getErrorText());
        }

        return result;
    }

    /**
     * Fetches and sets the mother patient details in the given DTO.
     */
    void fetchMotherPatientDetails(String orderId, String orderTypeCode,
                                   NeonateMotherPatientDTO result, String debugYn) {
        try {
            String patientId = neonateMotherSpecimenRepository.findMotherPatientId(orderId, orderTypeCode);
            result.setMotherPatientId(patientId);

            // Try to get patient name from either MP_PATIENT_MAST or RL_PATIENT_MAST
            boolean nameFound = setMotherNameFromSource(patientId, result, "MP")
                    || setMotherNameFromSource(patientId, result, "RL");

            if (!nameFound) {
                result.setStatus("N");
                result.setErrorText("Patient Id does not exist in Patient Master.");
                if ("Y".equals(debugYn)) {
                    log.error(result.getErrorText());
                }
            }
        } catch (Exception e) {
            result.setStatus("N");
            result.setErrorText("Mother Specimen does not exist for this Order ID.");
            if ("Y".equals(debugYn)) {
                log.error(result.getErrorText());
            }
        }
    }


    /**
     * Attempts to set the mother's name from a specified source.
     * @param motherPatientIdNumber The mother’s patient ID.
     * @param result DTO to store the fetched name.
     * @param source "MP" for MP_PATIENT_MAST, "RL" for RL_PATIENT_MAST.
     * @return true if name was found, false otherwise.
     */
    boolean setMotherNameFromSource(String motherPatientIdNumber,
                                    NeonateMotherPatientDTO result, String source) {
        try {
            String motherName = (source.equals("MP"))
                    ? neonateMotherSpecimenRepository.findMotherNameFromMpPatientMast(motherPatientIdNumber)
                    : neonateMotherSpecimenRepository.findMotherNameFromRlPatientMast(motherPatientIdNumber);

            result.setMotherPatientName(motherName);
            result.setStatus("Y");
            result.setMotherEpisodeType(source.equals("MP") ? "H" : "R");
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * Java implementation of PL/SQL procedure RL_NEONATE_SPEC_YN.
     * Checks if neonate specimens exist for a given order.
     *
     * @param orderId The order ID
     * @param orderTypeCode The order type code
     * @return 'Y' if neonate specimens exist, 'N' otherwise
     */
    private String rlNeonateSpecYn(String orderId, String orderTypeCode) {
        String neonateSpecYn = "N"; // Default value

        try {
            // Check if any neonate specimens exist
            List<String> results = neonateMotherSpecimenRepository.getNeonateMotherSpecimen(orderId, orderTypeCode);

            if (results != null && !results.isEmpty()) {
                neonateSpecYn = "Y";
            }
        } catch (Exception e) {
            neonateSpecYn = "N";

            // Log the error (equivalent to INS_MESSAGE in PL/SQL)
            String errorMessage = "rl_neo_spec_yn():" + e.getMessage();
            log.error(errorMessage);

        }

        return neonateSpecYn;
    }

    TestCodeLangDTO testCodeDesc(String testCode, String sectionCode, String languageId){
        Optional<TestCodeLangDTO> testCodeDetails = rlTestCodeLangVWRepository.findTestCodeDetails(testCode, sectionCode, languageId);
        return testCodeDetails.orElseGet(TestCodeLangDTO::new);
    }

    String getSessionId(){
        Object result = entityManager.createNativeQuery(
                "SELECT USERENV('SESSIONID') FROM DUAL"
                ).getSingleResult();
        return result != null ?  result.toString() : null;
    }

    /**
     * Inserts duplicate test records for a given patient and specimen based on test codes.
     *
     * Procedure : INS_RL_TEST_RES_FOR_DUP_TEST
     * <p>This method iterates through a list of test codes and checks if they belong to a group test.
     * If a test code is part of a group test, it retrieves duplicate test records associated with the group test code
     * and updates the test records accordingly in the repository.
     *
     * @param patientId   The ID of the patient.
     * @param specimenNo  The specimen number associated with the test.
     * @param sectionCode The section code where the test is conducted.
     * @param listOfTestCode A list of test codes to be processed.
     * @param facilityId  The ID of the facility where the test is conducted.
     * @param languageId  The language ID used for fetching test descriptions.
     */
    public void insRlTestResForDupTest(String patientId, String specimenNo, String sectionCode, List<String> listOfTestCode, String facilityId, String languageId) {
        for(String detailBlkTestCode : listOfTestCode){
            String ndGroupTestYn = testCodeDesc(detailBlkTestCode, sectionCode, languageId).getGroupTestYn();
            if(YesOrNoValue.YES.getValue().equals(ndGroupTestYn)){
                List<InsRlTestResForDupTestDTO> duplicateTestByGroupTestCode = testCodeRepository.findDuplicateTestByGroupTestCode(detailBlkTestCode);
                for(InsRlTestResForDupTestDTO tRec : duplicateTestByGroupTestCode){
                    String lSessionId = getSessionId();
                    Integer ndSeqNo = testCodeDesc(detailBlkTestCode, sectionCode, languageId).getSeqNo();
                    rlDupTestInsertRepository.updateTestRecord(
                            specimenNo,
                            sectionCode,
                            ndSeqNo,
                            tRec.getSeqNo(),
                            lSessionId,
                            detailBlkTestCode,
                            tRec.getTestCode(),
                            patientId,
                            facilityId
                    );
                }
            }
        }
    }

    /**
     * Procedure : generate_alpha_sequence
     * Generates an alphanumeric sequence based on the given sequence number.
     *
     * @param vSeqNo The sequence number used to determine the alphabetic sequence.
     * @return A {@code Map<String, Object>} containing:
     *         <ul>
     *           <li>{@code "vAlphaSeq"} - The generated alphabetic sequence as a {@code String}.</li>
     *           <li>{@code "vStat"} - The status of the operation (Yes/No) as a {@code String}.</li>
     *         </ul>
     */
    public Map<String, Object> generateAlphaSequence(int vSeqNo){
        Map<String, Object> generateAlphaSequence = new HashMap<>();
        int vNo = 0;
        String vAlphaSeq = null;
        String vStat = YesOrNoValue.NO.getValue();
        String lString = Variables.VAR_ALPHABETS;
        try {
            if(vSeqNo >= 53 && vSeqNo <= 78){
                vNo = vSeqNo - 52;
                vAlphaSeq = Variables.VAR_B +  lString.substring(0, vNo);
            }
            else if (vSeqNo >= 27 && vSeqNo <= 52) {
                vNo = vSeqNo - 26;
                vAlphaSeq = Variables.VAR_A +  lString.substring(0, vNo);
            }
            else {
                vAlphaSeq = lString.substring(0, vNo);
            }
        }
        catch (Exception e){
            vStat = YesOrNoValue.NO.getValue();
        }
        generateAlphaSequence.put("vAlphaSeq", vAlphaSeq);
        generateAlphaSequence.put("vStat", vStat);
        return generateAlphaSequence;
    }


    /**
     * Procedure : Find_Sample_Assigned
     * Finds the number of samples already assigned based on the order ID.
     *
     * @return The count of samples already assigned in the order.
     */
    public int findSampleAssigned(List<FindSampleAssignedDTO> orderLineFieldValues){
        int lSampleAlreadyAssigned = 0;
        for(FindSampleAssignedDTO value : orderLineFieldValues){
            if(Variables.VAR_ANATOMY_SAMPLE_ID.equals(value.getOrderLineFieldMnemonic()) && value.getOrderLineFieldValue() != null){
                lSampleAlreadyAssigned++;
            }
        }
        return lSampleAlreadyAssigned;
    }

    /**
     * Procedure : Check_Sample_id_Flex_For_Test
     * Checks if a sample ID flex exists for a given order type and order ID.
     *
     * @param pOrderTypeCode The order type code to filter the records.
     * @param orderId The ID of the order to check.
     * @return "Y" if a matching record exists, otherwise "N".
     */
    public String checkSampleIdFlexForTest(String pOrderTypeCode, String orderId){
        String oSampleIdFlexExistsYn = YesOrNoValue.NO.getValue();
        int lCount = orOrderLineHisVwRepository.countOrderFormats(pOrderTypeCode, orderId);
        if(lCount > 0){
            oSampleIdFlexExistsYn = YesOrNoValue.YES.getValue();
        }
        return oSampleIdFlexExistsYn;
    }
    /**
	 * Converts an alphabetic sequence to a numeric value (similar to Excel column references).
	 * This implementation matches the Oracle Forms PL/SQL Gen_Numeric_Series program unit.
	 * For example: A=1, B=2, AA=27, AB=28, etc.
	 *
	 * @param alphaSeq The alphabetic sequence to convert (e.g., "AB", "CD")
	 * @param vSeq The initial sequence value (IN OUT parameter)
	 * @return A map containing:
	 *         - "seq": The calculated numeric value
	 *         - "stat": Status flag ('Y' for success, 'N' for failure)
	 */
    @Override
	public Map<String, Object> genNumericSeries(String alphaSeq, int vSeq) {
		Map<String, Object> result = Map.of(
			"seq", 0,  // Initialize V_SEQ to 0 as per PL/SQL
			"stat", "Y"
		);

		try {
			// Input validation
			if (alphaSeq == null || alphaSeq.isEmpty()) {
				result.put("stat", "N");
				return result;
			}

			// Convert to uppercase and get length
			alphaSeq = alphaSeq.toUpperCase();
			final int length = alphaSeq.length();
			
			// Check length constraint (max 2 characters)
			if (length > 2) {
				result.put("stat", "N");
				return result;
			}

			int vNo = 0;
			int lLength1 = length;

			// Process each character from right to left
			for (int i = 1; i <= length; i++) {
				char currentChar = alphaSeq.charAt(lLength1 - 1);
				int charPosition = Variables.VAR_ALPHABETS.indexOf(currentChar);
				
				// Validate character is in alphabet
				if (charPosition == -1) {
					result.put("stat", "N");
					return result;
				}

				// Calculate value using 1-based position
				vNo = (charPosition + 1) * (int)Math.pow(26, i - 1);
				vSeq += vNo;
				lLength1--;
			}

			result.put("seq", vSeq);
		} catch (Exception e) {
			log.error("Failed to convert alphabetic sequence '{}' to numeric value: {}", alphaSeq, e.getMessage(), e);
			result.put("stat", "N");
		}

		return result;
	}

    String getRequestCheck(String facilityId, String sectionCode, String languageId, String requestCheckFlag){
        String verifyRequest = registrationServiceImpl.getSectionVerifyRequest(facilityId, sectionCode, languageId, requestCheckFlag);
        String requestCheck;
        if ("Y".equals(verifyRequest)) {
            requestCheck = "V";
        } else {
            requestCheck = "R";
        }
        return  requestCheck;
    }

    /**
     * Procedure Name - REFLEX_ORDER_TEST
     * Processes a list of test codes and determines if reflex testing is required.
     * If reflex testing is needed, it associates the test with a physician
     * and adds the information to a record group.
     *
     * @param testCode      List of {@link TestCodesDTO} objects containing test codes.
     * @param specimenNo    The specimen number for which reflex testing is being processed.
     * @param consultantCode The default physician/consultant code to use if no specific physician is found.
     * @param languageId    The language ID for retrieving localized test information.
     * @param sectionCode   The section code associated with the test.
     */
    public void reflexOrderTest(List<TestCodesDTO> testCode, String specimenNo, String consultantCode, String languageId, String sectionCode, String userId) {

        List<Map<String, Object>> reflexMap = new ArrayList<>();

        recordGroupRedisService.createRecordGroup(RECORD_GROUP_REFLEX, FUNCTION_NAME_REG, userId, String.valueOf(new Date()));

        for (TestCodesDTO eachDTO : testCode) {
            String reflexTestYn = rlRequestDetailRepository.getReflexTestYnValue(eachDTO.getTestCode(), sectionCode, languageId);
            reflexTestYn = (reflexTestYn != null) ? reflexTestYn : "N";
            Map<String,Object> reflexMapRow=new HashMap<>();
            if (reflexTestYn.equalsIgnoreCase("Y")) {
                String physician = rlRequestDetailRepository.getPerfPhysicianId(specimenNo, eachDTO.getTestCode());
                physician = (physician != null) ? physician : consultantCode;

                reflexMapRow.put("Test", eachDTO.getTestCode());
                reflexMapRow.put("Physician", physician);

                reflexMap.add(reflexMapRow);

            }
        }
        recordGroupRedisService.addMultipleRowsToRecordGroup(RECORD_GROUP_REFLEX, FUNCTION_NAME_REG, userId, String.valueOf(helperService.getCurrentDate()), reflexMap);
    }


    /**
     * Processes and includes reflex tests for a given specimen number.
     * The method fetches all reflex test records from the record group, extracts the necessary details,
     * and inserts reflex test entries into the system. After processing, all reflex test records
     * are deleted from the record group.
     *
     * @param specimenNumber     The specimen number for which reflex tests are being processed.
     * @param registrationRequest The registration request containing additional details required for processing.
     * @param languageId         The language ID for localization purposes.
     * @throws IOException       If an input or output exception occurs during processing.
     * @throws InterruptedException If the thread execution is interrupted.
     */
    public void includeReflexTest(String specimenNumber, SubmitRegistrationRequestDTO registrationRequest, String languageId)
            throws IOException, InterruptedException {

        // Fetch all reflex test records from the record group
        List<Map<String, Object>> reflexTests = recordGroupRedisService.fetchAllRecordRow(RECORD_GROUP_REFLEX, FUNCTION_NAME_REG, registrationRequest.getUser(), String.valueOf(helperService.getCurrentDate()));

        for (Map<String, Object> eachTest : reflexTests) {
            String testCode = (eachTest.get("Test") != null) ? eachTest.get("Test").toString() : null;
            String physicianId = (eachTest.get("Physician") != null) ? eachTest.get("Physician").toString() : null;

            if (testCode != null) {
                insertReflexTestService.insertReflexTest(specimenNumber, testCode, registrationRequest, "B",
                        physicianId, registrationRequest.getOrderedFacilityId(), languageId);
            }
        }
        recordGroupRedisService.deleteAllRecordRow(RECORD_GROUP_REFLEX, FUNCTION_NAME_REG, registrationRequest.getUser(), String.valueOf(helperService.getCurrentDate()));
    }

    /**
     * PROCEDURE -- BL_INTERFACE_POST_FORMS_COMMIT
     * Handles post-form commit operations for billing interface.
     * <p>
     * If billing is interfaced (P_BL_INTERFACED is YES), and the episode type is 'R' with charge post mode 'B',
     * it resets the patientId, episodeId, and visitId from linkedPatientId and defaults. Then it calls
     * {@code populateInterfacedRecsNew} with the updated DTO.
     *
     * @param blInterfaceDTO the billing interface DTO containing episode and patient information
     */
    void blInterfacePostFormsCommit(BlInterfaceDTO blInterfaceDTO){

      String billingInterfaced =  blInterfaceDTO.getPBlInterfaced()!=null?blInterfaceDTO.getPBlInterfaced():YesOrNoValue.NO.getValue();
      String episodeType = blInterfaceDTO.getEpisodeType();

      if(billingInterfaced.equalsIgnoreCase(YesOrNoValue.YES.getValue())){

          if(episodeType.equalsIgnoreCase(Variables.VAR_R) && "B".equalsIgnoreCase(blInterfaceDTO.getChargePostMode())) {
              blInterfaceDTO.setPatientId(blInterfaceDTO.getLinkedPatientId());
              blInterfaceDTO.setEpisodeId(0);
              blInterfaceDTO.setVisitId(0);
          }
          log.debug("Calling populateInterfacedRecsNew with updated blInterfaceDTO: {}", blInterfaceDTO);
          populateInterfacedRecsNew(blInterfaceDTO);
      }

    }

    /**
     * Retrieves billing referral details for a given referral code.
     * <p>
     * Performs validations based on the charge posting mode:
     * - If mode is 'B', linkedPatientId must be present.
     * - If mode is 'A', billingGroupId, billingClassCode, and customerCode must be present.
     * - If no billing details found and indicator is not BD/BT, returns error RL7112.
     *
     * @param referralCode the referral code to fetch billing details for
     * @return a map containing billing details and any error info if applicable
     * @throws DataAccessException if repository call fails
     */
    Map<String, Object> getBlReferralDetails(String referralCode) throws DataAccessException {
        log.debug("Fetching billing referral details for referralCode: {}", referralCode);

        Map<String, Object> billingDetails = referInTestCodeRepository.getBlReferalDtls(referralCode);

        String pChgPostMode = billingDetails.get("chargePostingMode") != null
                ? billingDetails.get("chargePostingMode").toString()
                : null;
        String linkedPatientId = billingDetails.get("linkedPatientId") != null
                ? billingDetails.get("linkedPatientId").toString()
                : null;
        String billingGroupId = billingDetails.get("billingGroupId") != null
                ? billingDetails.get("billingGroupId").toString()
                : null;
        String billingClassCode = billingDetails.get("billingClassCode") != null
                ? billingDetails.get("billingClassCode").toString()
                : null;
        String customerCode = billingDetails.get("custCode") != null
                ? billingDetails.get("custCode").toString()
                : null;

        String btBdIndicator = "!";

        Map<String, Object> errorMap = new HashMap<>();

        if (Variables.VAR_B.equalsIgnoreCase(pChgPostMode) && linkedPatientId == null) {
            errorMap.put(ERROR_CODE, 10);
            errorMap.put(ERROR_TEXT, "RL7110");
        }

        if (Variables.VAR_A.equalsIgnoreCase(pChgPostMode)
                && (billingGroupId == null || billingClassCode == null || customerCode == null)) {
            errorMap.put(ERROR_CODE, 10);
            errorMap.put(ERROR_TEXT, "RL7111");
        }

        if (billingDetails == null || billingDetails.isEmpty()) {
            if ("BD".equalsIgnoreCase(btBdIndicator) || "BT".equalsIgnoreCase(btBdIndicator)) {
                billingDetails.put("chargePostingMode", "X");
            } else {
                errorMap.put(ERROR_CODE, 10);
                errorMap.put(ERROR_TEXT, "RL7112");
            }
        }

        billingDetails.putAll(errorMap);
        return billingDetails;
    }


    /**
     * Executes the stored procedure 'BL_PROC_FOR_EXT_SERVICE_MP.PROCESS_INTERFACED_REC'
     * using the values provided in the {@link BlInterfaceDTO}.
     *
     * <p>If the stored procedure returns any error details via output parameters
     * (P_ERR_CODE, P_SYS_MESSAGE_ID, or P_ERROR_TEXT), a {@link BusinessException} is thrown.
     *
     * @param populateInterfacedRecDto the DTO containing input parameters for the stored procedure
     * @throws DataAccessException if the database access fails
     * @throws BusinessException   if the procedure returns any business-level error
     */
    public void populateInterfacedRecsNew(BlInterfaceDTO populateInterfacedRecDto) throws DataAccessException {

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.PROCESS_INTERFACED_REC");

        // Register input parameters
        query.registerStoredProcedureParameter("V_FACILITY_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_PATIENT_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_EPISODE_TYPE", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_EPISODE_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_VISIT_ID", Integer.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_ORDER_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_SUBS_MODULE_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("V_SUBS_REGN_NUM", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_USER", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_WS_NO", String.class, ParameterMode.IN);

        // Register output parameters
        query.registerStoredProcedureParameter("P_ERR_CODE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_SYS_MESSAGE_ID", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        // Set input values
        query.setParameter("V_FACILITY_ID", populateInterfacedRecDto.getFacilityId());
        query.setParameter("P_PATIENT_ID", populateInterfacedRecDto.getPatientId());
        query.setParameter("V_EPISODE_TYPE", populateInterfacedRecDto.getEpisodeType());
        query.setParameter("V_EPISODE_ID", populateInterfacedRecDto.getEpisodeId());
        query.setParameter("V_VISIT_ID", populateInterfacedRecDto.getVisitId());
        query.setParameter("V_ORDER_ID", populateInterfacedRecDto.getOrderId());
        query.setParameter("V_SUBS_MODULE_ID", populateInterfacedRecDto.getModuleId());
        query.setParameter("V_SUBS_REGN_NUM", populateInterfacedRecDto.getSpecimenNo());
        query.setParameter("P_USER", populateInterfacedRecDto.getUserId());
        query.setParameter("P_WS_NO", populateInterfacedRecDto.getWorkStationNo());

        log.debug("Executing stored procedure BL_PROC_FOR_EXT_SERVICE_MP.PROCESS_INTERFACED_REC with parameters: {}", populateInterfacedRecDto);

        // Execute stored procedure
        query.execute();

        // Extract output values
        String errorCode = query.getOutputParameterValue("P_ERR_CODE") != null
                ? query.getOutputParameterValue("P_ERR_CODE").toString()
                : null;
        String systemMessageId = query.getOutputParameterValue("P_SYS_MESSAGE_ID") != null
                ? query.getOutputParameterValue("P_SYS_MESSAGE_ID").toString()
                : null;
        String errorText = query.getOutputParameterValue("P_ERROR_TEXT") != null
                ? query.getOutputParameterValue("P_ERROR_TEXT").toString()
                : null;

        log.debug("Stored procedure output - ErrorCode: {}, SystemMessageId: {}, ErrorText: {}", errorCode, systemMessageId, errorText);

        if (errorCode != null || systemMessageId != null || errorText != null) {
            log.error("Stored procedure returned an error. Throwing BusinessException.");
            throw new BusinessException(systemMessageId, errorText);
        }

        log.debug("populateInterfacedRecsNew executed successfully for patientId: {}", populateInterfacedRecDto.getPatientId());
    }
}
