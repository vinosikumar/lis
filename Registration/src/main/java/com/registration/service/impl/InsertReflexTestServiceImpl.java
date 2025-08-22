package com.registration.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.NumberConstants;
import com.registration.constant.Variables;
import com.registration.dto.*;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.exception.InvalidInputException;
import com.registration.model.*;
import com.registration.model.compositekeys.*;
import com.registration.repository.AllowableCommentCodeRepository;
import com.registration.repository.BtCategoryMastRepository;
import com.registration.repository.BtParamForFacilityRepository;
import com.registration.repository.BtParamRepository;
import com.registration.repository.BtPatientBlgrpRhAntRepository;
import com.registration.repository.BtProductMastRepository;
import com.registration.repository.BtUnitRequestCategoryRepository;
import com.registration.repository.BtUnitRequestHdrRepository;
import com.registration.repository.MrTermCodeRepository;
import com.registration.repository.OROrderLineLBRepository;
import com.registration.repository.OROrderRepository;
import com.registration.repository.OrOrderCatalogProcLinkRepository;
import com.registration.repository.OrOrderCatalogRepository;
import com.registration.repository.OrOrderLineHisVwRepository;
import com.registration.repository.OrOrderLineRepository;
import com.registration.repository.OrderLineFieldValuesRepository;
import com.registration.repository.OrderStatusCodeRepository;
import com.registration.repository.PatientReorderTestRepository;
import com.registration.repository.RLParamRepository;
import com.registration.repository.RLResultSnomedRepository;
import com.registration.repository.ReferInTestCodeRepository;
import com.registration.repository.RlDiffResultHdrRepository;
import com.registration.repository.RlGroupTestDetailRepository;
import com.registration.repository.RlOnlineInstrumentRepository;
import com.registration.repository.RlOrderReflexTestRepository;
import com.registration.repository.RlPatientMarkersRepository;
import com.registration.repository.RlRequestDetailRepository;
import com.registration.repository.RlResultTextCodeRepository;
import com.registration.repository.RlResultTextRepository;
import com.registration.repository.RlReticResultHdrRepository;
import com.registration.repository.RlSectionCtlRepository;
import com.registration.repository.RlSnomedCodeRepository;
import com.registration.repository.RlSpecimenBarcodeRepository;
import com.registration.repository.RlTestResultRepository;
import com.registration.repository.RlTextSnomedPairRepository;
import com.registration.repository.SampleDetailsRepository;
import com.registration.repository.SmMessageViewRepository;
import com.registration.repository.TestCodeRepository;
import com.registration.repository.TissueDescTypeRepository;
import com.registration.service.GroupService;
import com.registration.service.InsertReflexTestService;
import com.registration.service.RegistrationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.InetAddress;
import java.net.http.HttpResponse;
import java.sql.Types;
import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import com.emlis.common.service.RecordGroupRedisService;

@Slf4j
@Service
@RequiredArgsConstructor
public class InsertReflexTestServiceImpl implements InsertReflexTestService {

    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final RlRequestDetailRepository rlRequestDetailRepository;
    private final TestCodeRepository testCodeRepository;
    private final OrOrderCatalogRepository orOrderCatalogRepository;
    private final JdbcTemplate jdbcTemplate;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;
    private final RlOrderReflexTestRepository rlOrderReflexTestRepository;
    private final OROrderRepository orOrderRepository;
    private final OROrderLineLBRepository orOrderLineLBRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    private final OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    private final ApiEndpoints apiEndpoints;
    private final GroupService groupService;
    private final ReferInTestCodeRepository referInTestCodeRepository;
    private final RLParamRepository rlParamRepository;
    private final RlOnlineInstrumentRepository rlOnlineInstrumentRepository;
    private final RlSpecimenBarcodeRepository rlSpecimenBarcodeRepository;
    private final RlReticResultHdrRepository rlReticResultHdrRepository;
    private final RlDiffResultHdrRepository rlDiffResultHdrRepository;
    private final PatientReorderTestRepository patientReorderTestRepository;
    private final RlPatientMarkersRepository rlPatientMarkersRepository;
    private final OrOrderLineHisVwRepository orOrderLineHisVwRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final AllowableCommentCodeRepository allowableCommentCodeRepository;
    private final RLResultSnomedRepository rlResultSnomedRepository;
    private final RlResultTextCodeRepository rlResultTextCodeRepository;
    private final RlResultTextRepository rlResultTextRepository;
    private final RlTextSnomedPairRepository rlTextSnomedPairRepository;
    private final RlSnomedCodeRepository rlSnomedCodeRepository;
    private final TissueDescTypeRepository tissueDescTypeRepository;
    private final SampleDetailsRepository sampleDetailsRepository;
    private final BtPatientBlgrpRhAntRepository btPatientBlgrpRhAntRepository;
    private final BtParamForFacilityRepository btParamForFacilityRepository;
    private final BtUnitRequestHdrRepository btUnitRequestHdrRepository;
    private final BtCategoryMastRepository btCategoryMastRepository;
    private final BtUnitRequestCategoryRepository btUnitRequestCategoryRepository;
    private final BtParamRepository btParamRepository;
    private final BtProductMastRepository btProductMastRepository;
    private final OrderStatusCodeRepository orderStatusCodeRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final OrOrderCatalogProcLinkRepository orderCatalogProcLinkRepository;
    private final MrTermCodeRepository mrTermCodeRepository;
    private final RecordGroupRedisService recordGroupRedisService;

    @Autowired
    @Lazy
    private RegistrationService registrationService;

    @PersistenceContext
    private final EntityManager entityManager;

    /**
     * Retrieves the error message corresponding to a given error code and language ID.
     * If the retrieval fails, a default error message is returned.
     *
     * @param errorCode  the error code for which the message is retrieved
     * @param languageId the language ID in which the message should be returned
     * @return the corresponding error message, or a default error message in case of failure
     */
    String getErrorMessageByErrorCode(String errorCode, String languageId) {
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
     * Procedure : INSERT_REFLEX_TEST
     * Inserts a reflex test into the system.
     *
     * @param registrationRequest The registration request details.
     * @param vMode               The mode of operation.
     * @param vPhysicianId        The ID of the performing physician.
     * @param facilityId          The facility where the test is being conducted.
     * @param languageId          The language preference.
     * @return A map containing details of the inserted reflex test.
     * @throws IOException         If an I/O error occurs.
     * @throws InterruptedException If the operation is interrupted.
     */
    @Override
    public Map<String, Object> insertReflexTest(String specimenNo, String testCode, SubmitRegistrationRequestDTO registrationRequest, String vMode, String vPhysicianId, String facilityId, String languageId) throws IOException, InterruptedException {
        Map<String, Object> insertReflexTestAlertMap = new HashMap<>();
        String vSpecimenNo = String.valueOf(specimenNo);
        String vGroupTestCode = testCode;
        String orderId = registrationRequest.getOrderId();
        String applicationVersion = registrationRequest.getApplicationVersion();
        String patientId = registrationRequest.getPatientId();
        String lTestDesc;
        String lPatientMarkerYn;
        String lBilledYn;
        String lReferredTestYn = null;
        Integer lNumEssential = null;
        Long lGrossCharge;
        Long lNetCharge;
        Long lEffectiveCharge;
        Long lDiscountPercent;
        Long lAddlBlngFactor;
        Long lBaseRate;
        String lBlngServCode;
        Long lDiscountValue;
        String lGroupTestYn;
        int lCount;
        String vStatus;
        Integer vMaxNum;
        String vShouldInsertYn;
        String lReflexNonPerfmTestYn;
        String lReflexSuspendTestYn;
        String vPerfPhysicianId;
        String lBillTestYn = null;
        Integer lLineNoForDetail = null;
        Integer vRoPeriod;
        String lCancelCode = null;
        String lCancelDesc = null;
        String lCancelledYn;
        String lCancelStat;
        String mStatus = null;
        String lBlngServPanelInd;
        String vOrderStatusType;
        String vOrderStatusCode;
        String vValidYn;
        String lInhibitYn;
        String lDeptOnlyYn = null;
        String lTestAttributeForOrder;
        String lTestExistsYn;
        String lAlteredGroupYn = null;
        String lReflexYn = null;
        String mirrorNdPhysFolipYn = YesOrNoValue.NO.getValue();
        String allowDuplicateTestInRgn = rlSectionCtlRepository.getAllowDuplicateTestInRegistered(registrationRequest.getOperatingFacilityId(), registrationRequest.getSectionCode());
        BiFunction<String, String, Integer> maxValue = rlRequestDetailRepository::findMaxLineNo;
        String ndMaxLineNo = String.valueOf(maxValue.apply(registrationRequest.getSpecimenNo(), facilityId));
        String episodeType = orOrderCatalogRepository.findEpisodeTypeBySpecimenAndFacility(registrationRequest.getSpecimenNo(), facilityId);
        List<ReflexTestDTO> reflexTestsByGroupTestCode = rlOrderReflexTestRepository.findReflexTestsByGroupTestCode(vGroupTestCode);
        for(ReflexTestDTO value : reflexTestsByGroupTestCode){
            if(orderId != null){
                if(Variables.VAR_BUNTREQ.equals(vGroupTestCode)){
                    lReflexYn = btReflexBldGrpTest(value.getReflexTestCode(), orderId);
                }
                else {
                    lReflexYn = YesOrNoValue.YES.getValue();
                }
            }
            else {
                lReflexYn = YesOrNoValue.YES.getValue();
            }
            if(YesOrNoValue.YES.getValue().equals(lReflexYn)){
                if(YesOrNoValue.YES.getValue().equals(allowDuplicateTestInRgn)){
                    lTestExistsYn = checkTestsInRg(Variables.VAR_REFLEX, YesOrNoValue.NO.getValue(), vGroupTestCode, value.getReflexTestCode(), value.getReflexTestCode(), registrationRequest);
                    lAlteredGroupYn = checkGroupAlteredYn(Variables.VAR_REFLEX, YesOrNoValue.NO.getValue(), vGroupTestCode, value.getReflexTestCode(), value.getReflexTestCode(), registrationRequest);
                }
                else {
                    lTestExistsYn = YesOrNoValue.YES.getValue();
                    lAlteredGroupYn = YesOrNoValue.NO.getValue();
                }
                if(YesOrNoValue.YES.getValue().equals(lTestExistsYn)){
                    // Data should not update from result Entry and First level review to RL_REQUEST_DETAIL, checkRequest Flag
                    // Currently its getting updated and need to stop it 
                    lCount = rlRequestDetailRepository.countBySpecimenNoAndTestCodeAndFacilityId(vSpecimenNo, value.getReflexTestCode(), facilityId);
                    GetTestDescAndGroupTestDTO testDetailsByTestCode = testCodeRepository.findTestDetailsByTestCode(value.getReflexTestCode());
                    lGroupTestYn = testDetailsByTestCode.getGroupTestYn();
                    lTestDesc = testDetailsByTestCode.getTestDesc();
                    lInhibitYn = testDetailsByTestCode.getInhibitYn();
                    if(lCount == 0){
                        lTestAttributeForOrder = null;
                        vStatus = checkReflexTestSuspended(facilityId, value.getReflexTestCode(), lGroupTestYn);
                        if (YesOrNoValue.YES.getValue().equals(mirrorNdPhysFolipYn)) {
                            vPerfPhysicianId = vPhysicianId;
                        } else {
                            vPerfPhysicianId = registrationRequest.getConsultantCode();
                        }
                        Map<String, Object> dupChkOrBehindAheadMap = dupChkOrBehindAhead(value.getReflexTestCode(), Variables.VAR_OO, patientId, orderId, languageId);
                        vShouldInsertYn = dupChkOrBehindAheadMap.get("vShouldInsertYn") != null ? dupChkOrBehindAheadMap.get("vShouldInsertYn").toString() : null;
                        Map<String, Object> alertMap = objectMapper.convertValue(dupChkOrBehindAheadMap.get("alert"), new TypeReference<>() {});
                        insertReflexTestAlertMap.putAll(alertMap);
                        if(YesOrNoValue.YES.getValue().equals(vShouldInsertYn)){
                            if(Variables.VAR_O.equals(vMode)){
                                reflexTestDetails(value.getReflexTestCode());
                            }
                            else{
                                lBilledYn  = YesOrNoValue.NO.getValue();
                                lGrossCharge = null;
                                lNetCharge = null;
                                lEffectiveCharge = null;
                                lDiscountPercent = null;
                                lAddlBlngFactor = null;
                                lBaseRate = null;
                                lBlngServCode = null;
                                lDiscountValue = null;
                                lBlngServPanelInd = null;
                                Map<String, Object> reOrdPeriodForTest = getReOrdPeriodForTest(value.getReflexTestCode());
                                vRoPeriod = reOrdPeriodForTest.get("vRoPeriod") != null ? Integer.parseInt(reOrdPeriodForTest.get("vRoPeriod").toString()) : null;
                                lDeptOnlyYn = reOrdPeriodForTest.get("lDeptOnlyYn") != null ? reOrdPeriodForTest.get("lDeptOnlyYn").toString() : null;
                                lReflexSuspendTestYn = null;
                                lReflexNonPerfmTestYn = null;
                                if(Variables.VAR_D.equals(vStatus)){
                                    lReflexSuspendTestYn = YesOrNoValue.YES.getValue();
                                }
                                if(YesOrNoValue.NO.getValue().equals(vStatus)){
                                    lReflexNonPerfmTestYn = YesOrNoValue.YES.getValue();
                                }
                                if(Variables.VAR_D.equals(vStatus)){
                                    lReflexSuspendTestYn = YesOrNoValue.NO.getValue();
                                }
                                else if (YesOrNoValue.NO.getValue().equals(vStatus)){
                                    lReflexNonPerfmTestYn = YesOrNoValue.NO.getValue();
                                }
                                lCancelledYn = YesOrNoValue.NO.getValue();
                                if(YesOrNoValue.NO.getValue().equals(lReflexSuspendTestYn) || YesOrNoValue.NO.getValue().equals(lReflexNonPerfmTestYn)){
                                    Map<String, String> cancelCodeForSuspend = checkCancelCodeForSuspend();
                                    lCancelCode = cancelCodeForSuspend.get("vCancelCode");
                                    lCancelDesc = cancelCodeForSuspend.get("vLongDesc");
                                    lCancelStat = cancelCodeForSuspend.get("vStat");
                                    if(YesOrNoValue.YES.getValue().equals(lCancelStat)){
                                        lCancelledYn = YesOrNoValue.YES.getValue();
                                    }
                                    else {
                                        String errorMessage = ErrorCodes.ERROR_RL7034  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, languageId);
                                        throw new BusinessException(ErrorCodes.ERROR_RL7034, errorMessage);
                                    }
                                }
                                if(Variables.VAR_B.equals(vMode)){
                                    if(orderId != null){
                                        vMaxNum = rlInsertOrder(Variables.VAR_L, orderId, registrationRequest.getOrderTypeCode(), value.getReflexTestCode(), registrationRequest.getSpecimenNo(), ndMaxLineNo, registrationRequest.getUser(), facilityId, value.getBillYn(), registrationRequest.getWorkStationNo());
                                        if(YesOrNoValue.YES.getValue().equals(lCancelledYn)){
                                            if(Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)) {
                                                vOrderStatusType = Variables.VAR_96;
                                            }
                                            else{
                                                vOrderStatusType = Variables.VAR_98;
                                            }
                                            Map<String, String> checkOrderStatusCode = checkOrderStatusCode(vOrderStatusType);
                                            vOrderStatusCode = checkOrderStatusCode.get("statusCode");
                                            vValidYn = checkOrderStatusCode.get("validYn");
                                            if(YesOrNoValue.YES.getValue().equals(vValidYn)){
                                                updateOrderLineStatusCan(orderId, registrationRequest.getOrderTypeCode(), value.getReflexTestCode(), lCancelDesc, vOrderStatusCode, registrationRequest.getUser(), facilityId);
                                            }
                                            else {
                                                String errorMessage = ErrorCodes.ERROR_RL3244  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
                                                throw new BusinessException(ErrorCodes.ERROR_RL3244, errorMessage);
                                            }
                                        }
                                    }
                                    else {
                                        vMaxNum = null;
                                    }
                                    if(YesOrNoValue.YES.getValue().equals(lInhibitYn) && YesOrNoValue.YES.getValue().equals(lDeptOnlyYn)){
                                        vMaxNum = null;
                                        lTestAttributeForOrder = Variables.VAR_IHDP;
                                    }
                                    else {
                                    }
                                    if(YesOrNoValue.YES.getValue().equals(value.getBillYn())){
                                        if(Arrays.asList(Variables.VAR_I, Variables.VAR_O, Variables.VAR_H).contains(episodeType) || Variables.VAR_R.equals(episodeType)){
                                            Map<String, Object> billingForReflexTestsMap = billingForReflexTests(registrationRequest, value.getReflexTestCode(), lTestDesc, lCancelledYn, 0, vPhysicianId, languageId);
                                            lBlngServCode = billingForReflexTestsMap.get("vBlngServCode") != null ? billingForReflexTestsMap.get("vBlngServCode").toString() : null;
                                            lBlngServPanelInd = billingForReflexTestsMap.get("vSerPanelInd") != null ? billingForReflexTestsMap.get("vSerPanelInd").toString() : null;
                                            lBilledYn = billingForReflexTestsMap.get("vBilledYn") != null ? billingForReflexTestsMap.get("vBilledYn").toString() : null;
                                            lBillTestYn = billingForReflexTestsMap.get("vBilledTestYn") != null ? billingForReflexTestsMap.get("vBilledTestYn").toString() : null;
                                        }
                                        else {
                                            if(YesOrNoValue.YES.getValue().equals(lCancelledYn)){
                                                lGrossCharge = null;
                                                lNetCharge = null;
                                                lEffectiveCharge = null;
                                                lDiscountPercent = null;
                                                lAddlBlngFactor = null;
                                                lBaseRate = null;
                                                lBlngServCode = null;
                                                lBlngServPanelInd = null;
                                                lDiscountValue = null;
                                            }
                                        }
                                        if(orderId != null && YesOrNoValue.YES.getValue().equals(lBilledYn)){
                                            mStatus = updateOrderLineBilledYn(orderId, registrationRequest.getOrderTypeCode(), value.getReflexTestCode(), lBilledYn, mStatus, registrationRequest.getApplicationVersion());
                                        }
                                    }
                                }
                                else{

                                    lBillTestYn = YesOrNoValue.NO.getValue();
                                    vMaxNum = getOrderLineNo(registrationRequest.getApplicationVersion(), registrationRequest.getOrderTypeCode(), orderId, value.getReflexTestCode());
                                }
                                if(!YesOrNoValue.YES.getValue().equals(lCancelledYn)){
                                    lReferredTestYn = checkReferredTest(value.getReflexTestCode(), lGroupTestYn, facilityId);
                                }

                                RlRequestDetail rlRequestDetail = new RlRequestDetail();
                                RlRequestDetailId id = new RlRequestDetailId();
                                id.setPatientId(patientId);
                                id.setOperatingFacilityId(facilityId);
                                id.setTestCode(value.getReflexTestCode());
                                if (vSpecimenNo == null || vSpecimenNo.trim().isEmpty() || !vSpecimenNo.matches("\\d+")) {
                                    log.error("Invalid specimen number format: {}", vSpecimenNo);
                                }
                                else {
                                    id.setSpecimenNo(Long.parseLong(vSpecimenNo));
                                }
                                rlRequestDetail.setId(id);
                                rlRequestDetail.setGroupTestYn(lGroupTestYn);
                                rlRequestDetail.setNumTests(registrationRequest.getNumTests());
                                rlRequestDetail.setNumEssential(lNumEssential);
                                rlRequestDetail.setResultStatus(Variables.VAR_O);
                                rlRequestDetail.setPrintYn(YesOrNoValue.NO.getValue());
                                rlRequestDetail.setNumericResult(null);
                                rlRequestDetail.setNumericPrefix(null);
                                rlRequestDetail.setLineNo(lLineNoForDetail);
                                rlRequestDetail.setOrderLineNo(vMaxNum);
                                rlRequestDetail.setBilledYn(lBilledYn);
                                rlRequestDetail.setBaseRate(lBaseRate != null ? Math.toIntExact(lBaseRate) : null);
                                rlRequestDetail.setAdditionalBillingFactor(lAddlBlngFactor != null ? Math.toIntExact(lAddlBlngFactor) : null);
                                rlRequestDetail.setDiscountPercent(lDiscountPercent != null ? Math.toIntExact(lDiscountPercent) : null);
                                rlRequestDetail.setEffectiveCharge(lEffectiveCharge != null ? Math.toIntExact(lEffectiveCharge) : null);
                                rlRequestDetail.setGrossCharge(lGrossCharge != null ? Math.toIntExact(lGrossCharge) : null);
                                rlRequestDetail.setDiscountValue(lDiscountValue != null ? Math.toIntExact(lDiscountValue) : null);
                                rlRequestDetail.setNetCharge(lNetCharge != null ? Math.toIntExact(lNetCharge) : null);
                                rlRequestDetail.setBillingServiceCode(lBlngServCode);
                                rlRequestDetail.setSectionCode(registrationRequest.getSectionCode());
                                rlRequestDetail.setCancelledYn(lCancelledYn == null ? YesOrNoValue.NO.getValue() : lCancelledYn);
                                rlRequestDetail.setReferredTestYn(lReferredTestYn);
                                rlRequestDetail.setAddedById(registrationRequest.getUser());
                                rlRequestDetail.setModifiedById(registrationRequest.getUser());
                                rlRequestDetail.setAddedDate(LocalDateTime.now());
                                rlRequestDetail.setModifiedDate(LocalDateTime.now());
                                rlRequestDetail.setReflexType(Variables.VAR_OO);
                                rlRequestDetail.setProcessDate(
                                        LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0));
                                rlRequestDetail.setBillTestYn(lBillTestYn);
                                rlRequestDetail.setParentReflexTest(vGroupTestCode);
                                rlRequestDetail.setReflexNonPerformTestYn(lReflexNonPerfmTestYn);
                                rlRequestDetail.setReflexSuspendTestYn(lReflexSuspendTestYn);
                                rlRequestDetail.setAddedAtWsNo(registrationRequest.getWorkStationNo());
                                rlRequestDetail.setAddedFacilityId(registrationRequest.getAddedFacilityId());
                                rlRequestDetail.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
                                rlRequestDetail.setModifiedFacilityId(registrationRequest.getModifiedFacilityId());
                                rlRequestDetail.setPerformingPhysicianId(vPerfPhysicianId);
                                rlRequestDetail.setCancelCode(lCancelCode);
                                rlRequestDetail.setCancelledReason(lCancelDesc);
                                rlRequestDetail.setServicePanelIndicator(lBlngServPanelInd);
                                rlRequestDetail.setIncludeSuspendTestYn(Variables.VAR_Y.equals(lCancelledYn) ? Variables.VAR_N : Variables.VAR_Y);
                                rlRequestDetail.setTestAttributeForOrder(lTestAttributeForOrder);
                                rlRequestDetail.setAlteredGroupYn(lAlteredGroupYn);
                                rlRequestDetail.setDonorSpecimenYn(YesOrNoValue.NO.getValue());

                                rlRequestDetailRepository.save(rlRequestDetail);

                                try {
                                    updateProcedureCoding(patientId, Long.parseLong(vSpecimenNo), value.getReflexTestCode(), facilityId, Variables.VAR_Q, YesOrNoValue.NO.getValue());
                                } catch (NumberFormatException e) {
                                    log.error("Invalid specimen number format: {}", vSpecimenNo, e);
                                    // Consider throwing a custom exception or handling the error appropriately
                                    throw new IllegalArgumentException("Invalid specimen number format", e);
                                }

                                insertAnalyerTestBalert(registrationRequest.getSpecimenNo(), value.getReflexTestCode(), Variables.VAR_A, facilityId, registrationRequest.getUser(), registrationRequest.getWorkStationNo());

                                if(Variables.VAR_R.equals(registrationRequest.getRequestCheck())){
                                    insertBtRequest(registrationRequest, languageId, value.getReflexTestCode());
                                    insertRlDiffResultHdrGtt(patientId, vSpecimenNo, value.getReflexTestCode(), facilityId, registrationRequest.getSpecRegdDateTime(), registrationRequest.getUser(), registrationRequest.getWorkStationNo());
                                    insertRlReticResultHdrGtt(patientId, vSpecimenNo, value.getReflexTestCode(), facilityId, registrationRequest.getSpecRegdDateTime(), registrationRequest.getUser());
                                    updatePatientReOrderTest(value.getReflexTestCode(), vRoPeriod, lGroupTestYn, patientId, registrationRequest.getUser(), registrationRequest.getOperatingFacilityId(), registrationRequest.getWorkStationNo());
                                    Map<String, Object> seqPatientMarkerInfo = getSeqPatientMarkerInfo(value.getReflexTestCode());
                                    lPatientMarkerYn = seqPatientMarkerInfo.get("lPatientMarkerYn") != null ? seqPatientMarkerInfo.get("lPatientMarkerYn").toString() : null;
                                    if(YesOrNoValue.YES.getValue().equals(lPatientMarkerYn)){
                                        insertMpPatientMarker(patientId, value.getReflexTestCode(), facilityId, registrationRequest.getWorkStationNo());
                                    }
                                    insertIntoTestResult(registrationRequest, value.getReflexTestCode(), (lCancelledYn == null ? YesOrNoValue.NO.getValue() : lCancelledYn), vGroupTestCode);
                                }
                            }
                        }
                    }
                }
            }
        }
        return insertReflexTestAlertMap;
    }

    /**
     * Procedure : REFLEX_TEST_DETAILS
     * This REFLEX_TEST_DETAILS procedure call the GET_TEST_CODE_DESC Procedure.
     * Get reflex test details
     *
     * @param testCode            The test code.
     * @throws IOException         If an I/O error occurs.
     * @throws InterruptedException If the operation is interrupted.
     */
    public void reflexTestDetails(String testCode) throws IOException, InterruptedException {
        log.debug("Starting REFLEX_TEST_DETAILS procedure for TestCode: {}", testCode);
        String testCodeDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
                .pathSegment("api", "test-codes", "get-test-code-desc", testCode).toUriString();
        HttpResponse<String> testCodeDescResponse = apiService.makeApiCallForGet(testCodeDescUrl);
        log.debug("Received response from Test Code Description API. Status Code: {}, Body: {}",
                testCodeDescResponse.statusCode(), testCodeDescResponse.body());
        Map<String, Object> testCodeDesc = objectMapper.readValue(testCodeDescResponse.body(), new TypeReference<>() {
        });
        log.debug("Successfully retrieved Test Code Description for TestCode: {}. Description: {}", testCode, testCodeDesc);
    }

    /**
     * Procedure : RLORDUPD.update_order_line_status_can
     * Updates the status of an order line to canceled.
     *
     * @param vOrderId             The order ID.
     * @param vOrderTypeCode       The order type code.
     * @param vTestCode            The test code.
     * @param vDetailsCancelReason The reason for cancellation.
     * @param vMordStatus          The modified order status.
     * @param vUserId              The ID of the user performing the update.
     * @param vFacilityId          The facility ID where the order was placed.
     * @throws IOException         If an I/O error occurs.
     * @throws InterruptedException If the operation is interrupted.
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
     * Procedure : BILLING_FOR_REFLEX_TESTS
     * Handles billing for reflex tests.
     *
     * @param registrationRequest The registration request DTO.
     * @param vTestCode           The test code for the reflex test.
     * @param vTestDesc           The description of the test.
     * @param vCancelledYn        Indicates if the test was canceled (Yes/No).
     * @param vLineNo             The line number of the test.
     * @param vPerfPhysicianId    The performing physician's ID.
     * @param languageId          The language ID associated with the test.
     * @return A map containing billing details.
     * @throws IOException        If an I/O error occurs.
     * @throws InterruptedException If the operation is interrupted.
     */
    Map<String, Object> billingForReflexTests(SubmitRegistrationRequestDTO registrationRequest, String vTestCode, String vTestDesc, String vCancelledYn, int vLineNo, String vPerfPhysicianId, String languageId) throws IOException, InterruptedException {
        Map<String, Object> billingForReflexTestsMap = new HashMap<>();
        Map<String, Object> blUpdIntRecForChrgStage = new HashMap<>();
        String vBlngServCode = null;
        String vBlngServDept = null;
        String vBilledYn = null;
        String vBilledTestYn = null;
        String vSerPanelInd = null;
        if (YesOrNoValue.YES.getValue().equals(registrationRequest.getBill())) {
            Map<String, Object> orderCatalogDtls = getOrderCatalogDtls(vTestCode, registrationRequest.getEpisodeNo());
            String vChargeStage = getValueFromMap(orderCatalogDtls, "chargingStage");
            vSerPanelInd = getValueFromMap(orderCatalogDtls, "servPanelInd");
            String lShouldBillYn = determineBillingStatus(vChargeStage);
            vBilledTestYn = (vChargeStage != null) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
            if (isBillingApplicable(registrationRequest.getEpisodeType())) {
                if (YesOrNoValue.YES.getValue().equals(lShouldBillYn)) {
                    insertBillingDetails(registrationRequest, vTestDesc, vPerfPhysicianId, vBilledTestYn, vTestCode, languageId);
                    vBilledTestYn = YesOrNoValue.YES.getValue();
                } else if (isChargeStageApplicable(vChargeStage, vCancelledYn)) {
                    insertBillingDetails(registrationRequest, vTestDesc, vPerfPhysicianId, vBilledTestYn, vTestCode, languageId);
                }
                blUpdIntRecForChrgStage = blUpdIntRecForChrgStage(registrationRequest.getOperatingFacilityId(), Variables.VAR_RL, registrationRequest.getSpecimenNo(), vLineNo, vTestCode);
            }
        }

        billingForReflexTestsMap.put("blUpdIntRecForChrgStage", blUpdIntRecForChrgStage);
        billingForReflexTestsMap.put("vBlngServCode", vBlngServCode);
        billingForReflexTestsMap.put("vSerPanelInd", vSerPanelInd);
        billingForReflexTestsMap.put("vBlngServDept", vBlngServDept);
        billingForReflexTestsMap.put("vBilledYn", vBilledYn);
        billingForReflexTestsMap.put("vBilledTestYn", vBilledTestYn);
        return billingForReflexTestsMap;
    }

    /**
     * Retrieves a value from the given map based on the specified key.
     *
     * @param map The map containing key-value pairs.
     * @param key The key whose associated value is to be retrieved.
     * @return The value associated with the key as a string, or null if the key is not present.
     */
    String getValueFromMap(Map<String, Object> map, String key) {
        return map.get(key) != null ? map.get(key).toString() : null;
    }

    /**
     * Determines the billing status based on the charge stage.
     *
     * @param vChargeStage The charge stage to evaluate.
     * @return "YES" if the charge stage is applicable for billing, otherwise "NO".
     */
    String determineBillingStatus(String vChargeStage) {
        return Arrays.asList(Variables.VAR_ORD, Variables.VAR_REG).contains(vChargeStage) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
    }

    /**
     * Checks whether billing is applicable based on the episode type.
     *
     * @param episodeType The episode type to evaluate.
     * @return True if billing is applicable, otherwise false.
     */
    boolean isBillingApplicable(String episodeType) {
        return Arrays.asList(Variables.VAR_I, Variables.VAR_O, Variables.VAR_H).contains(episodeType) || Variables.VAR_R.equals(episodeType);
    }

    /**
     * Checks whether the charge stage is applicable for processing.
     *
     * @param vChargeStage The charge stage to evaluate.
     * @param vCancelledYn The cancellation status.
     * @return True if the charge stage is applicable and not canceled, otherwise false.
     */
    boolean isChargeStageApplicable(String vChargeStage, String vCancelledYn) {
        return Arrays.asList(Variables.VAR_CMP, Variables.VAR_RST).contains(vChargeStage) && !YesOrNoValue.YES.getValue().equals(vCancelledYn);
    }

    /**
     * Inserts billing details into the system.
     *
     * @param registrationRequest The registration request data transfer object.
     * @param vTestDesc The description of the test.
     * @param vPerfPhysicianId The performing physician's ID.
     * @param vBilledTestYn The billing status of the test.
     * @param vTestCode The test code.
     * @param languageId The language ID.
     * @throws IOException If an I/O error occurs.
     * @throws InterruptedException If the operation is interrupted.
     */
    void insertBillingDetails(SubmitRegistrationRequestDTO registrationRequest, String vTestDesc, String vPerfPhysicianId, String vBilledTestYn, String vTestCode, String languageId) throws IOException, InterruptedException {
        BlInterfaceDetailsDTO blInterfaceDetailsDTO = buildBlInterfaceDetailsDTO(registrationRequest, vTestDesc, vPerfPhysicianId, vBilledTestYn, vTestCode, languageId);
        blInterfaceDetailsInsert(blInterfaceDetailsDTO);
    }

    /**
     * Procedure : UPDATE_ORDER_LINE_BILLED_YN
     * Updates the billed status of an order line.
     *
     * @param vOrderId           The order ID.
     * @param vOrderTypeCode     The order type code.
     * @param vTestCode          The test code associated with the order.
     * @param vBilledYn          The billed status (Yes/No).
     * @param vStat              The status of the order.
     * @param applicationVersion The version of the application.
     * @return A string indicating the update status.
     */
    @Override
    public String updateOrderLineBilledYn(String vOrderId, String vOrderTypeCode, String vTestCode, String vBilledYn, String vStat, String applicationVersion){
        String lBilledYn = null;
        String lOrderCatalog = getCatalogFromTests(vTestCode);
        if(Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)){
            lBilledYn = orOrderLineHisVwRepository.findBilledStatusForUpdate(vOrderId, lOrderCatalog);
            if(YesOrNoValue.NO.getValue().equals(lBilledYn)){
                orOrderLineHisVwRepository.updateBilledStatus(vBilledYn, vOrderId, lOrderCatalog);
            }
        }
        else {
            Object[] billedStatusAndOrderLineNumForUpdate = orOrderLineHisVwRepository.findBilledStatusAndOrderLineNumForUpdate(vOrderTypeCode, vOrderId, lOrderCatalog);
            if(billedStatusAndOrderLineNumForUpdate.length >= 2){
                lBilledYn = billedStatusAndOrderLineNumForUpdate[0] != null ? billedStatusAndOrderLineNumForUpdate[0].toString() : null;
            }
            if(YesOrNoValue.NO.getValue().equals(lBilledYn)){
                orOrderLineHisVwRepository.updateBilledStatus(vBilledYn, vOrderTypeCode, vOrderId, lOrderCatalog);
            }
        }
        vStat = YesOrNoValue.YES.getValue();
        return vStat;
    }

    /**
     * Procedure : BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS
     * Retrieves order catalog details for a given test code and episode number.
     *
     * @param vTestCode  The test code for which catalog details are requested.
     * @param episodeNo  The episode number associated with the test.
     * @return A map containing the order catalog details.
     * @throws IOException          If an input-output error occurs during processing.
     * @throws InterruptedException If the operation is interrupted.
     */
    Map<String, Object> getOrderCatalogDtls(String vTestCode, Integer episodeNo) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-release", "get-order-catalog")
                .queryParam("moduleId", "RL")
                .queryParam("itemCode", vTestCode)
                .queryParam("episodeType", episodeNo);
        String url = uriBuilder.toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        return objectMapper.readValue(response.body(), new TypeReference<>() {});
    }

    /**
     * Procedure : blUpdIntRecForChrgStage
     * Updates the internal record for charge stage in the billing module.
     *
     * @param facilityId       The ID of the facility where the update is performed.
     * @param moduleId         The ID of the module related to the charge stage update.
     * @param ordRegnNum       The order registration number.
     * @param ordRegnLineNum   The line number associated with the order registration.
     * @param ordItemCode      The item code for the order.
     * @return A map containing the details of the updated record.
     * @throws IOException          If an input-output error occurs during processing.
     * @throws InterruptedException If the operation is interrupted.
     */
    Map<String, Object> blUpdIntRecForChrgStage(String facilityId, String moduleId, String ordRegnNum, int ordRegnLineNum, String ordItemCode) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-release", "blUpdate-catalog")
                .queryParam("facilityId", facilityId)
                .queryParam("moduleId", moduleId)
                .queryParam("ordRegnNum", ordRegnNum)
                .queryParam("ordRegnLineNum", ordRegnLineNum)
                .queryParam("ordItemCode", ordItemCode);
        String url = uriBuilder.toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        return objectMapper.readValue(response.body(), new TypeReference<>() {});
    }

    /**
     * Procedure : CHECK_AND_GET_VALID_TESTS_PRCS.CHECK_TESTS_IN_RG
     * Checks if the given test exists in the RG (Report Group) based on the provided parameters.
     *
     * @param vInsMode    The insertion mode indicating how the test was added.
     * @param vRecType    The record type associated with the test.
     * @param vParentTest The parent test code.
     * @param vGroupTest  The group test code.
     * @param vTest       The specific test code.
     * @return A string indicating whether the test exists in the RG (Yes/No).
     */
    @Override
    public String checkTestsInRg(String vInsMode, String vRecType, String vParentTest, String vGroupTest, String vTest, SubmitRegistrationRequestDTO registrationRequest) {
        String userId = registrationRequest.getUser();
        String currentDate = registrationService.getCurrentDate(registrationRequest.getCurrentTime());
        String functionName = registrationRequest.getCallingForm();
        boolean groupExists = recordGroupRedisService.groupExists(Variables.VAR_CHK_DUPS, functionName, userId, currentDate);
        String vExistsYn = YesOrNoValue.NO.getValue();

        if (groupExists) {
            List<Map<String, Object>> chkDups = recordGroupRedisService.fetchAllRecordRow(Variables.VAR_CHK_DUPS, functionName, userId, currentDate);

            if (Variables.VAR_NORMAL.equals(vInsMode) || Variables.VAR_REFLEX.equals(vInsMode)) {
                vExistsYn = checkRecordMatchForCheckTestsInRg(chkDups, vRecType, vParentTest, null, vTest);
            } else if (Variables.VAR_REFLEX_INDV.equals(vInsMode)) {
                vExistsYn = checkRecordMatchForCheckTestsInRg(chkDups, vRecType, vParentTest, vGroupTest, vTest);
            }
        }

        return vExistsYn;
    }

    /**
     * Checks if a record matches the given test parameters within the provided list of records.
     *
     * @param chkDups The list of records to check for duplicates.
     * @param vRecType The record type to match.
     * @param vParentTest The parent test value to match.
     * @param vGroupTest The group test value to match (can be null).
     * @param vTest The test value to match.
     * @return "YES" if a matching record is found, otherwise "NO".
     */
    String checkRecordMatchForCheckTestsInRg(List<Map<String, Object>> chkDups, String vRecType, String vParentTest, String vGroupTest, String vTest) {
        for (Map<String, Object> allColumns : chkDups) {
//            Map<String, Object> allColumns = chk.getAllColumns();
            String lRecType = getColumnValueForCheckTestsInRg(allColumns, "RecType");
            String lParentTest = getColumnValueForCheckTestsInRg(allColumns, "ParentTest");
            String lGroupTest = getColumnValueForCheckTestsInRg(allColumns, "GroupTest");
            String lTest = getColumnValueForCheckTestsInRg(allColumns, "Test");

            if (vRecType.equals(lRecType) && vParentTest.equals(lParentTest) &&
                    (vGroupTest == null || vGroupTest.equals(lGroupTest)) && vTest.equals(lTest)) {
            return YesOrNoValue.YES.getValue();
        }
        }
        return YesOrNoValue.NO.getValue();
    }

    /**
     * Retrieves a column value from a record's column map and converts it to a string.
     *
     * @param allColumns The map containing column names as keys and their corresponding values.
     * @param key The column name whose value needs to be retrieved.
     * @return The string representation of the column value, or null if the key is not present.
     */
    String getColumnValueForCheckTestsInRg(Map<String, Object> allColumns, String key) {
        return allColumns.get(key) != null ? allColumns.get(key).toString() : null;
    }

    /**
     * Procedure : CHECK_AND_GET_VALID_TESTS_PRCS.CHECK_GROUP_ALTERED_YN
     * Checks if the group test has been altered based on the given parameters.
     *
     * @param vInsMode    The insertion mode indicating how the test was added.
     * @param vRecType    The record type associated with the test.
     * @param vParentTest The parent test code.
     * @param vGroupTest  The group test code.
     * @param vTest       The specific test code.
     * @return A string indicating whether the group test has been altered (Yes/No).
     */
    String checkGroupAlteredYn(String vInsMode, String vRecType, String vParentTest, String vGroupTest, String vTest, SubmitRegistrationRequestDTO registrationRequest) {
        String userId = registrationRequest.getUser();
        String currentDate = registrationService.getCurrentDate(registrationRequest.getCurrentTime());
        String functionName = registrationRequest.getCallingForm();
        if (!recordGroupRedisService.groupExists(Variables.VAR_DUPS_DTLS, functionName, userId, currentDate)) {
            return YesOrNoValue.NO.getValue();
        }

        List<Map<String, Object>> dupsDtls = recordGroupRedisService.fetchAllRecordRow(Variables.VAR_DUPS_DTLS, functionName, userId, currentDate);

        if (Variables.VAR_NORMAL.equals(vInsMode)) {
            return checkRecordMatchForCheckGroupAlteredYn(dupsDtls, vRecType, vParentTest, null, vTest);
        } else if (Variables.VAR_REFLEX.equals(vInsMode)) {
            return checkRecordMatchForCheckGroupAlteredYn(dupsDtls, vRecType, vParentTest, vGroupTest, vTest);
        }

        return YesOrNoValue.NO.getValue();
    }

    String checkRecordMatchForCheckGroupAlteredYn(List<Map<String, Object>> records, String vRecType, String vParentTest, String vGroupTest, String vTest) {
        if(records.size() > 0) {
            for (Map<String, Object> allColumns : records) {
//            Map<String, Object> allColumns = record.getAllColumns();
                String lRecType = getColumnValueForCheckGroupAlteredYn(allColumns, "RecType");
                String lParentTest = getColumnValueForCheckGroupAlteredYn(allColumns, "ParentTest");
                String lGroupTest = getColumnValueForCheckGroupAlteredYn(allColumns, "GroupTest");
                String lTest = getColumnValueForCheckGroupAlteredYn(allColumns, "Test");

                if (vRecType.equals(lRecType) && vParentTest.equals(lParentTest) &&
                        (vGroupTest == null || vGroupTest.equals(lGroupTest)) &&
                        vTest.equals(lTest)) {
                    return YesOrNoValue.YES.getValue();
                }
            }
        }
        return YesOrNoValue.NO.getValue();
    }

    String getColumnValueForCheckGroupAlteredYn(Map<String, Object> allColumns, String key) {
        return allColumns.get(key) != null ? allColumns.get(key).toString() : null;
    }

    /**
     * Procedure : DUP_CHK_OR_BEHIND_AHEAD
     * Checks for duplicate orders based on test code and reflex type,
     * and determines whether an insert operation should be performed.
     *
     * @param vTestCode        The test code to check for duplicates.
     * @param vReflexType      The reflex type associated with the test.
     * @param patientId        The ID of the patient associated with the test.
     * @param orderId          The unique identifier for the order.
     * @param languageId       The language identifier for localization.
     * @return A map containing details about the duplicate check result.
     */
    Map<String, Object> dupChkOrBehindAhead(String vTestCode, String vReflexType, String patientId, String orderId, String languageId){
        Map<String, Object> dupChkOrBehindAheadAlertMap = new HashMap<>();
        String[] lErrText = new String[6];
        String vDuplBehind = null;
        String vDuplBehindUnit = null;
        Integer vDuplBehindPeriod = null;
        String vDuplAhead = null;
        String vDuplAheadUnit = null;
        Integer vDuplAheadPeriod = null;
        String vDuplStat = null;
        String vCatalogCode = null;
        String vDuplYn = null;
        String pTestDateTimeBehind = null;
        String pVbStatus = null;
        String pCatalogDescBehind = null;
        String pOrderedPractBehind = null;
        String pOrderStatusBehind = null;
        String pEndDateTimeBehind = null;
        String pTestDateTimeAhead = null;
        String pVaStatus = null;
        String pCatalogDescAhead = null;
        String pOrderedPractAhead = null;
        String pOrderStatusAhead = null;
        String pEndDateTimeAhead = null;
        Integer xAlertButton;
        String lvAheadOrBehindInd;
        String vShouldInsertYn = YesOrNoValue.YES.getValue();
        String vProceedYn;
        boolean isAlert = Boolean.FALSE;
        String error = null;
        Map<String, Object> getOrAheadDetailsMap = getOrAheadDetails(vTestCode);
        vCatalogCode = getOrAheadDetailsMap.get("vCatalogCode") != null ? getOrAheadDetailsMap.get("vCatalogCode").toString() : null;
        vDuplYn = getOrAheadDetailsMap.get("vDuplYn") != null ? getOrAheadDetailsMap.get("vDuplYn").toString() : null;
        vDuplStat = getOrAheadDetailsMap.get("vDuplStat") != null ? getOrAheadDetailsMap.get("vDuplStat").toString() : null;
        vDuplBehind = getOrAheadDetailsMap.get("vDuplBehind") != null ?  getOrAheadDetailsMap.get("vDuplBehind").toString() : null;
        vDuplBehindUnit = getOrAheadDetailsMap.get("vDuplBehindUnit") != null ? getOrAheadDetailsMap.get("vDuplBehindUnit").toString() : null;
        vDuplBehindPeriod = getOrAheadDetailsMap.get("vDuplBehindPeriod") != null ? Integer.parseInt(getOrAheadDetailsMap.get("vDuplBehindPeriod").toString()) : null;
        vDuplAhead = getOrAheadDetailsMap.get("vDuplAhead") != null ? getOrAheadDetailsMap.get("vDuplAhead").toString() : null;
        vDuplAheadUnit = getOrAheadDetailsMap.get("vDuplAheadUnit") != null ? getOrAheadDetailsMap.get("vDuplAheadUnit").toString() : null;
        vDuplAheadPeriod = getOrAheadDetailsMap.get("vDuplAheadPeriod") != null ? Integer.parseInt(getOrAheadDetailsMap.get("vDuplAheadPeriod").toString()) : null;
        pTestDateTimeAhead = getOrAheadDetailsMap.get("vDuplAheadPeriod") != null ? getOrAheadDetailsMap.get("vDuplAheadPeriod").toString() : null;
        if(YesOrNoValue.YES.getValue().equals(vDuplYn)){
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String formattedDate = now.format(formatter);
            OrValidateDuplicateCheckDTO duplicateCheckRequest = new OrValidateDuplicateCheckDTO(
                    patientId, vCatalogCode, vDuplBehind, vDuplBehindUnit, formattedDate,
                    vDuplBehindPeriod, vDuplStat, vDuplAhead, vDuplAheadPeriod, vDuplAheadUnit,
                    pTestDateTimeBehind, pVbStatus, pCatalogDescBehind, pOrderedPractBehind, pOrderStatusBehind,
                    pEndDateTimeBehind, pVaStatus, pCatalogDescAhead, pOrderedPractAhead, pOrderStatusAhead,
                    pEndDateTimeAhead, pEndDateTimeAhead, orderId
            );
            Map<String, Object> orValidateDuplicateCheckMap = orValidateDuplicateCheck(duplicateCheckRequest);
            pVbStatus = orValidateDuplicateCheckMap.get("vbStatus") != null ? orValidateDuplicateCheckMap.get("vbStatus").toString() : null;
            pTestDateTimeBehind = orValidateDuplicateCheckMap.get("pTestDateTimeBehind") != null ? orValidateDuplicateCheckMap.get("pTestDateTimeBehind").toString() : null;
            pOrderedPractBehind = orValidateDuplicateCheckMap.get("vOrderedPractBehind") != null ? orValidateDuplicateCheckMap.get("vOrderedPractBehind").toString() : null;
            pOrderStatusBehind = orValidateDuplicateCheckMap.get("vOrderStatusBehind") != null ? orValidateDuplicateCheckMap.get("vOrderStatusBehind").toString() : null;
            pVaStatus = orValidateDuplicateCheckMap.get("vaStatus") != null ? orValidateDuplicateCheckMap.get("vaStatus").toString() : null;
            pOrderedPractAhead = orValidateDuplicateCheckMap.get("vOrderedPractAhead") != null ? orValidateDuplicateCheckMap.get("vOrderedPractAhead").toString() : null;
            pOrderStatusAhead = orValidateDuplicateCheckMap.get("vOrderStatusAhead") != null ? orValidateDuplicateCheckMap.get("vOrderStatusAhead").toString() : null;
            pEndDateTimeAhead = orValidateDuplicateCheckMap.get("vEndDateTimeAhead") != null ? orValidateDuplicateCheckMap.get("vEndDateTimeAhead").toString() : null;
            pEndDateTimeBehind = orValidateDuplicateCheckMap.get("pTestDateTimeAhead") != null ? orValidateDuplicateCheckMap.get("pTestDateTimeAhead").toString() : null;
            vProceedYn = YesOrNoValue.YES.getValue();
        }
        else{
            vProceedYn = YesOrNoValue.NO.getValue();
        }
        if(YesOrNoValue.YES.getValue().equals(vProceedYn)){
            if(Arrays.asList(Variables.VAR_WA, Variables.VAR_EA).contains(pVaStatus) || Arrays.asList(Variables.VAR_WB, Variables.VAR_EB).contains(pVbStatus)){
                if(Variables.VAR_EA.equals(pVaStatus) || Variables.VAR_EB.equals(pVbStatus)){
                    if(Variables.VAR_EA.equals(pVaStatus)){
                        lErrText[0] = "";
                        lErrText[1] = pTestDateTimeAhead;
                        lErrText[2] = pOrderedPractAhead;
                        lErrText[3] = pEndDateTimeAhead;
                        lErrText[4] = pOrderStatusAhead;
                        if(Arrays.asList("OO", "OR").contains(vReflexType)){
                            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7119, languageId);
                            isAlert = Boolean.TRUE;
                            error = ErrorCodes.ERROR_RL7119  + "- " + MessageFormat.format(errorMessage,
                                    ":",
                                    lErrText[0],
                                    lErrText[1],
                                    lErrText[2],
                                    lErrText[3],
                                    lErrText[4]
                            );
                        }
                    }
                    else{
                        lErrText[0] = "";
                        lErrText[1] = pTestDateTimeBehind;
                        lErrText[2] = pOrderedPractBehind;
                        lErrText[3] = pEndDateTimeBehind;
                        lErrText[4] = pOrderStatusBehind;
                        if(Arrays.asList(Variables.VAR_OO, Variables.VAR_OR).contains(vReflexType)){
                            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7119, languageId);
                            isAlert = Boolean.TRUE;
                            error = ErrorCodes.ERROR_RL7119  + "- " + MessageFormat.format(errorMessage,
                                    ":",
                                    lErrText[0],
                                    lErrText[1],
                                    lErrText[2],
                                    lErrText[3],
                                    lErrText[4]
                            );
                        }
                    }
                    vShouldInsertYn = YesOrNoValue.NO.getValue();
                } else if (Variables.VAR_WA.equals(pVaStatus) || Variables.VAR_WB.equals(pVbStatus)) {
                    if(Variables.VAR_WA.equals(pVaStatus)){
                        lErrText[0] = "";
                        lErrText[1] = pTestDateTimeAhead;
                        lErrText[2] = pOrderedPractAhead;
                        lErrText[3] = pEndDateTimeAhead;
                        lErrText[4] = pOrderStatusAhead;
                        lvAheadOrBehindInd = Variables.VAR_A;
                    }
                    else {
                        lErrText[0] = "";
                        lErrText[1] = pTestDateTimeBehind;
                        lErrText[2] = pOrderedPractBehind;
                        lErrText[3] = pEndDateTimeBehind;
                        lErrText[4] = pOrderStatusBehind;
                        lvAheadOrBehindInd = Variables.VAR_B;
                    }
                    if(Arrays.asList(Variables.VAR_OO, Variables.VAR_OR).contains(vReflexType)){
                        Map<String, Object> sHowAlert = sHowAlert(lvAheadOrBehindInd, lErrText, languageId);
                        Map<String, Object> alertMessage = objectMapper.convertValue(sHowAlert.get("alert"), new TypeReference<>() {});
                        boolean isAlertEnable = (boolean) alertMessage.get("isAlert");
                        if(isAlertEnable){
                            dupChkOrBehindAheadAlertMap.putAll(alertMessage);
                        }
                    }
                }
            }
        }
        Map<String, Object> dupChkOrBehindAheadAlerMap = new HashMap<>();
        if(isAlert){
            dupChkOrBehindAheadAlerMap.put("isAlert", isAlert);
            dupChkOrBehindAheadAlerMap.put("message", error);
        }
        else {
            dupChkOrBehindAheadAlerMap.put("isAlert", isAlert);
        }
        dupChkOrBehindAheadAlertMap.put("vShouldInsertYn", vShouldInsertYn);
        dupChkOrBehindAheadAlertMap.put("alert", dupChkOrBehindAheadAlerMap);
        return dupChkOrBehindAheadAlertMap;
    }

    /**
     * Procedure : RL_INS_ORDER
     * Inserts a new order record into the system.
     *
     * @param pHdrLine       The header line identifier.
     * @param orderId        The unique identifier for the order.
     * @param ordTypeCode    The order type code.
     * @param itemCode       The code for the ordered item.
     * @param requestNum     The request number associated with the order.
     * @param requestLineNum The request line number.
     * @param pTechnician    The technician handling the order.
     * @param facilityId     The facility where the order is placed.
     * @param lBilledyn      Indicates whether the order is billed (Yes/No).
     * @return The result of the insert operation, typically the number of records affected.
     * @throws IOException          If an input or output exception occurs.
     * @throws InterruptedException If the thread executing the operation is interrupted.
     */
    @Override
    public int rlInsertOrder(String pHdrLine, String orderId, String ordTypeCode, String itemCode, String requestNum, String requestLineNum, String pTechnician, String facilityId, String lBilledyn, String workStationNumer) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-release", "rl-ins-order")
                .queryParam("pHdrLine", pHdrLine)
                .queryParam("orderId", orderId)
                .queryParam("ordTypeCode", ordTypeCode)
                .queryParam("itemCode", itemCode)
                .queryParam("requestNum", requestNum)
                .queryParam("requestLineNum", requestLineNum)
                .queryParam("pTechnician", pTechnician)
                .queryParam("wsIp", workStationNumer)
                .queryParam("facilityId", facilityId)
                .queryParam("lBilledyn", lBilledyn);
        String url = uriBuilder.toUriString();
        HttpResponse<String> httpResponse = apiService.makeApiCallForGet(url);
        return httpResponse.statusCode() == HttpStatus.OK.value() ? Integer.parseInt(httpResponse.body()) : 0;
    }

    /**
     * Procedure : GET_OR_AHEAD_BEHIND_DETAILS
     * Retrieves ahead details for a given test and catalog code, including duplicate handling parameters.
     *
     * @param vTestCode         The test code.
     * @return A map containing details about ahead and duplicate validations.
     */
    Map<String, Object> getOrAheadDetails(String vTestCode){
        String vCatalogCode = null;
        String vDuplYn = null;
        String vDuplStat = null;
        String vDuplBehind = null;
        String vDuplBehindUnit = null;
        Integer vDuplBehindPeriod = null;
        String vDuplAhead = null;
        String vDuplAheadUnit = null;
        Integer vDuplAheadPeriod = null;
        Map<String, Object> getOrAheadDetailsMap = new HashMap<>();
        Optional<GetOrAheadDetailsDTO> orderCatalogByItemCode = orOrderCatalogRepository.findOrderCatalogByItemCode(vTestCode);
        if(orderCatalogByItemCode.isPresent()){
            GetOrAheadDetailsDTO orderCatalog = orderCatalogByItemCode.get();
            vCatalogCode = orderCatalog.getOrderCatalogCode();
            vDuplYn = orderCatalog.getChkForDupl();
            vDuplStat = orderCatalog.getChkForDuplStatus();
            vDuplBehind = orderCatalog.getChkForDuplBehindAction();
            vDuplBehindUnit = orderCatalog.getChkForDuplBehindUnit();
            vDuplBehindPeriod = orderCatalog.getChkForDuplBehindPeriod();
            vDuplAhead = orderCatalog.getChkForDuplAheadAction();
            vDuplAheadUnit = orderCatalog.getChkForDuplAheadUnit();
            vDuplAheadPeriod = orderCatalog.getChkForDuplAheadPeriod();
        }
        getOrAheadDetailsMap.put("vCatalogCode", vCatalogCode);
        getOrAheadDetailsMap.put("vDuplYn", vDuplYn);
        getOrAheadDetailsMap.put("vDuplStat", vDuplStat);
        getOrAheadDetailsMap.put("vDuplBehind", vDuplBehind);
        getOrAheadDetailsMap.put("vDuplBehindUnit", vDuplBehindUnit);
        getOrAheadDetailsMap.put("vDuplBehindPeriod", vDuplBehindPeriod);
        getOrAheadDetailsMap.put("vDuplAhead", vDuplAhead);
        getOrAheadDetailsMap.put("vDuplAheadUnit", vDuplAheadUnit);
        getOrAheadDetailsMap.put("vDuplAheadPeriod", vDuplAheadPeriod);
        return getOrAheadDetailsMap;
    }

    /**
     * DB Procedure : or_validate_duplicate_check
     * Validates for duplicate records based on the provided request data.
     *
     * @param duplicateCheckRequest The DTO containing details required for duplicate validation.
     * @return A map containing validation results and any relevant messages.
     */
    Map<String, Object> orValidateDuplicateCheck(OrValidateDuplicateCheckDTO duplicateCheckRequest){

        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("or_validate_duplicate_check")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("V_PATIENT_ID", Types.VARCHAR),
                        new SqlParameter("V_ITEM_ID", Types.VARCHAR),
                        new SqlParameter("V_CHK_DUPL_BEHIND", Types.VARCHAR),
                        new SqlParameter("V_CHK_DUP_BEHIND_UNIT", Types.VARCHAR),
                        new SqlParameter("V_TEST_DATE_TIME", Types.VARCHAR),
                        new SqlParameter("V_BEHIND_PERIOD", Types.NUMERIC),
                        new SqlParameter("V_CHK_FOR_DUPL_STAT", Types.VARCHAR),
                        new SqlParameter("V_CHK_DUPL_AHEAD", Types.VARCHAR),
                        new SqlParameter("V_AHEAD_PERIOD", Types.NUMERIC),
                        new SqlParameter("V_CHK_DUP_AHEAD_UNIT", Types.VARCHAR),
                        new SqlParameter("P_TEST_DATE_TIME_BEHIND", Types.VARCHAR),  // INOUT
                        new SqlOutParameter("VB_STATUS", Types.VARCHAR),
                        new SqlOutParameter("V_CATALOG_DESC_BEHIND", Types.VARCHAR),
                        new SqlOutParameter("V_ORDERED_PRACT_BEHIND", Types.VARCHAR),
                        new SqlOutParameter("V_ORDER_STATUS_BEHIND", Types.VARCHAR),
                        new SqlOutParameter("V_END_DATE_TIME_BEHIND", Types.VARCHAR),
                        new SqlOutParameter("VA_STATUS", Types.VARCHAR),
                        new SqlOutParameter("V_CATALOG_DESC_AHEAD", Types.VARCHAR),
                        new SqlOutParameter("V_ORDERED_PRACT_AHEAD", Types.VARCHAR),
                        new SqlOutParameter("V_ORDER_STATUS_AHEAD", Types.VARCHAR),
                        new SqlOutParameter("V_END_DATE_TIME_AHEAD", Types.VARCHAR),
                        new SqlParameter("P_TEST_DATE_TIME_AHEAD", Types.VARCHAR), // INOUT
                        new SqlParameter("V_ORDER_ID", Types.VARCHAR),
                        new SqlParameter("V_ACTIVITY_TYPE", Types.VARCHAR)
                );

        // Prepare input parameters as a Map - match the exact procedure signature
        Map<String, Object> inParams = new HashMap<>();
        inParams.put("V_PATIENT_ID", duplicateCheckRequest.getPatientId());
        inParams.put("V_ITEM_ID", duplicateCheckRequest.getVCatalogCode());
        inParams.put("V_CHK_DUPL_BEHIND", duplicateCheckRequest.getVDuplBehind());
        inParams.put("V_CHK_DUP_BEHIND_UNIT", duplicateCheckRequest.getVDuplBehindUnit());
        inParams.put("V_TEST_DATE_TIME", duplicateCheckRequest.getFormattedDate());
        inParams.put("V_BEHIND_PERIOD", duplicateCheckRequest.getVDuplBehindPeriod());
        inParams.put("V_CHK_FOR_DUPL_STAT", duplicateCheckRequest.getVDuplStat());
        inParams.put("V_CHK_DUPL_AHEAD", duplicateCheckRequest.getVDuplAhead());
        inParams.put("V_AHEAD_PERIOD", duplicateCheckRequest.getVDuplAheadPeriod());
        inParams.put("V_CHK_DUP_AHEAD_UNIT", duplicateCheckRequest.getVDuplAheadUnit());
        inParams.put("P_TEST_DATE_TIME_BEHIND", duplicateCheckRequest.getPTestDateTimeBehind()); // INOUT parameter
        inParams.put("P_TEST_DATE_TIME_AHEAD", duplicateCheckRequest.getPEndDateTimeAhead2()); // INOUT parameter
        inParams.put("V_ORDER_ID", duplicateCheckRequest.getOrderId());
        inParams.put("V_ACTIVITY_TYPE", "DEFAULT_VALUE");

        try {
            // Execute stored procedure
            Map<String, Object> outParams = jdbcCall.execute(inParams);

            // Extract output parameters
            Map<String, Object> response = new HashMap<>();
            response.put("pTestDateTimeBehind", outParams.get("P_TEST_DATE_TIME_BEHIND"));
            response.put("vbStatus", outParams.get("VB_STATUS"));
            response.put("vCatalogDescBehind", outParams.get("V_CATALOG_DESC_BEHIND"));
            response.put("vOrderPractBehind", outParams.get("V_ORDERED_PRACT_BEHIND"));
            response.put("vOrderStatusBehind", outParams.get("V_ORDER_STATUS_BEHIND"));
            response.put("vEndDateTimeBehind", outParams.get("V_END_DATE_TIME_BEHIND"));
            response.put("vaStatus", outParams.get("VA_STATUS"));
            response.put("vCatalogDescAhead", outParams.get("V_CATALOG_DESC_AHEAD"));
            response.put("vOrderPractAhead", outParams.get("V_ORDERED_PRACT_AHEAD"));
            response.put("vOrderStatusAhead", outParams.get("V_ORDER_STATUS_AHEAD"));
            response.put("vEndDateTimeAhead", outParams.get("V_END_DATE_TIME_AHEAD"));
            response.put("pTestDateTimeAhead", outParams.get("P_TEST_DATE_TIME_AHEAD"));

            return response;
        } catch (Exception e) {
            log.error("Error calling or_validate_duplicate_check procedure: {}", e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("errorText", "Error calling stored procedure: " + e.getMessage());
            errorResponse.put("systemMessageId", "ERROR");
            return errorResponse;
        }

    }

    /**
     * Procedure : S_HOW_ALERT
     * Displays an alert based on the provided indicator and error text.
     *
     * @param ivAheadOrBehindInd Indicator specifying whether the alert is ahead or behind.
     * @param ivErrText          Array of error messages to be displayed.
     * @param languageId         The language ID for localization.
     * @return A map containing alert details.
     */
    Map<String, Object> sHowAlert(String ivAheadOrBehindInd, String[] ivErrText, String languageId){
        String error = null;
        boolean isAlert = Boolean.FALSE;
        if(Variables.VAR_A.equals(ivAheadOrBehindInd)){
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7119, languageId);
            isAlert = Boolean.TRUE;
            error = ErrorCodes.ERROR_RL7119  + "- " + MessageFormat.format(errorMessage,
                    ":",
                    ivErrText[0],
                    ivErrText[1],
                    ivErrText[2],
                    ivErrText[3],
                    ivErrText[4]
            );
        } else if (Variables.VAR_B.equals(ivAheadOrBehindInd)) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7120, languageId);
            isAlert = Boolean.TRUE;
            error = ErrorCodes.ERROR_RL7120  + "- " + MessageFormat.format(errorMessage,
                    ":",
                    ivErrText[0],
                    ivErrText[1],
                    ivErrText[2],
                    ivErrText[3],
                    ivErrText[4]
            );
        }
        Map<String, Object> sHowAlertMap = new HashMap<>();
        Map<String, Object> sHowAlertAlerMap = new HashMap<>();
        if(isAlert){
            sHowAlertAlerMap.put("isAlert", isAlert);
            sHowAlertAlerMap.put("message", error);
        }
        else {
            sHowAlertAlerMap.put("isAlert", isAlert);
        }
        sHowAlertMap.put("alert", sHowAlertAlerMap);
        return sHowAlertMap;
    }

    /**
     * Procedure : CHECK_REFLEX_TEST_SUSPENDED
     * Checks if a reflex test is suspended for a given facility and test code.
     *
     * @param vFacilityId The ID of the facility where the test is conducted.
     * @param vTestCode   The test code to check for suspension.
     * @param vGroupYn    Indicates if the test is part of a group (Yes/No).
     * @return A string indicating whether the reflex test is suspended.
     */
    String checkReflexTestSuspended(String vFacilityId, String vTestCode, String vGroupYn){
        int lCount;
        String vStatus = Optional.ofNullable(referInTestCodeRepository.findEffStatus(vFacilityId, vTestCode))
                .orElse(Variables.VAR_E);
        if(YesOrNoValue.YES.getValue().equals(vGroupYn)){
            lCount = rlGroupTestDetailRepository.countGroupTestDetails(vTestCode, vFacilityId);
            if(lCount > 0){
                vStatus = Variables.VAR_D;
            }
        }
        return vStatus;
    }

    /**
     * Procedure : getReOrdPeriodForTest
     * Retrieves the reorder period details for a given test.
     *
     * @param vTestCode         The test code for which the reorder period is being fetched.
     * @return A map containing reorder period details.
     */
    Map<String, Object> getReOrdPeriodForTest(String vTestCode){
        Map<String, Object> getReOrdPeriodForTestMap = new HashMap<>();
        Integer vRoPeriod = 0;
        String vRoUnits = null;
        String vAction = null;
        String vOrderCatalogCode = getCatalogFromTests(vTestCode);
        String vDeptOnlyYn = null;
        if(vOrderCatalogCode != null ){
            DuplicateCheckDetailsDTO duplicateCheckDetails = orOrderCatalogRepository.findDuplicateCheckDetails(vOrderCatalogCode);
            if(duplicateCheckDetails != null){
                vRoPeriod = duplicateCheckDetails.getChkForDuplBehindPeriod()!=null?duplicateCheckDetails.getChkForDuplBehindPeriod():null;
                vRoUnits = duplicateCheckDetails.getChkForDuplBehindUnit();
                vAction = duplicateCheckDetails.getChkForDuplBehindAction();
                vDeptOnlyYn = duplicateCheckDetails.getDeptOnly();
            }
        }
        getReOrdPeriodForTestMap.put("vRoPeriod", vRoPeriod);
        getReOrdPeriodForTestMap.put("vRoUnits", vRoUnits);
        getReOrdPeriodForTestMap.put("vAction", vAction);
        getReOrdPeriodForTestMap.put("vDeptOnlyYn", vDeptOnlyYn);
        getReOrdPeriodForTestMap.put("vOrderCatalogCode", vOrderCatalogCode);
        return getReOrdPeriodForTestMap;
    }

    /**
     * Procedure : rlordupd.get_catalog_from_test
     * Retrieves the catalog code associated with the given test code.
     *
     * @param vTestCode The test code for which the catalog code is to be retrieved.
     * @return The catalog code as a String.
     */
    @Override
    public String getCatalogFromTests(String vTestCode) {
        return orOrderCatalogRepository.findOrderCatalogCode(vTestCode);
    }

    /**
     * Procedure : BT_REFLEX_BLDGRP_TEST_YN
     * Determines the reflex blood group test based on the given test code and order ID.
     *
     * @param mTestCode The test code for the blood group test.
     * @param mOrderId  The order ID associated with the test.
     * @return The reflex blood group test result as a String.
     */
    public String btReflexBldGrpTest(String mTestCode, String mOrderId) {
        if (mOrderId == null || mTestCode == null) {
            return YesOrNoValue.NO.getValue();
        }
        BtReflexBloodGroupTestDTO allRlParams = rlParamRepository.findAllRlParams();
        String mReflexInd = checkIfTestCodeMatches(allRlParams, mTestCode);
        if (YesOrNoValue.NO.getValue().equals(mReflexInd)) {
            mReflexInd = checkIfGroupTestContainsMatchingCode(mTestCode, allRlParams);
        }
        int mConfCnt = (YesOrNoValue.YES.getValue().equals(mReflexInd))
                ? orOrderCatalogRepository.findConfCnt(mOrderId)
                : 0;
        return (mConfCnt == 0) ? YesOrNoValue.NO.getValue() : YesOrNoValue.YES.getValue();
    }

    /**
     * Checks if the given test code matches any of the test codes present in the BtReflexBloodGroupTestDTO object.
     *
     * @param allRlParams The DTO containing various blood group test codes.
     * @param mTestCode   The test code to check for a match.
     * @return "Y" if the test code matches any of the test codes in the DTO, otherwise "N".
     */
    String checkIfTestCodeMatches(BtReflexBloodGroupTestDTO allRlParams, String mTestCode) {
        List<String> testCodes = Arrays.asList(
                allRlParams.getBloodGroupTest(), allRlParams.getRhesusTest(),
                allRlParams.getAntibodyTest(), allRlParams.getAntibodyScrnTest(),
                allRlParams.getBloodTypingTestCode()
        );
        return testCodes.contains(mTestCode) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
    }

    /**
     * Checks if the given test code belongs to a group test and if any of the associated test codes
     * match the test codes in the BtReflexBloodGroupTestDTO object.
     *
     * @param mTestCode   The test code to check.
     * @param allRlParams The DTO containing various blood group test codes.
     * @return "Y" if the test code is part of a group test and any of its associated test codes match
     *         those in the DTO, otherwise "N".
     */
    String checkIfGroupTestContainsMatchingCode(String mTestCode, BtReflexBloodGroupTestDTO allRlParams) {
        String mGroupTestYn = testCodeRepository.findGroupTestYnByTestCode(mTestCode);
        if (YesOrNoValue.YES.getValue().equals(mGroupTestYn)) {
            List<String> testCodesByGroupTestCode = rlGroupTestDetailRepository.findTestCodesByGroupTestCode(mTestCode);
            List<String> testCodes = Arrays.asList(
                    allRlParams.getBloodGroupTest(), allRlParams.getRhesusTest(),
                    allRlParams.getAntibodyTest(), allRlParams.getAntibodyScrnTest(),
                    allRlParams.getBloodTypingTestCode()
            );
            for (String testCode : testCodesByGroupTestCode) {
                if (testCodes.contains(testCode)) {
                    return YesOrNoValue.YES.getValue();
                }
            }
        }
        return YesOrNoValue.NO.getValue();
    }

    /**
     * Procedure : get_order_line_no
     * Retrieves the order line number based on the application version, order type code, order ID, and test code.
     *
     * @param applicationVersion The version of the application.
     * @param vOrderTypeCode     The order type code.
     * @param vOrderId           The ID of the order.
     * @param vTestCode          The test code.
     * @return The order line number.
     */
    private int getOrderLineNo(String applicationVersion, String vOrderTypeCode, String vOrderId, String vTestCode){
        int vMaxNum;
        if(Variables.VAR_APPLICATION_VERSION.equals(applicationVersion)){
            vMaxNum = orOrderCatalogRepository.findMaxOrderLineNum(vOrderId, vTestCode);
        }
        else {
            vMaxNum = orOrderCatalogRepository.findMaxOrderLineNum(vOrderTypeCode, vOrderId, vTestCode);
        }
        return vMaxNum;
    }

    /**
     * Procedure : CHECK_REFERRED_TEST
     * Checks if a test is referred based on the test code, group indicator, and facility ID.
     *
     * @param lTestCode   The test code to check.
     * @param lGrpYn      Indicator specifying if the test is part of a group (Y/N).
     * @param facilityId  The ID of the facility where the test is conducted.
     * @return A string indicating whether the test is referred.
     */
    private String checkReferredTest(String lTestCode, String lGrpYn, String facilityId){
        String lRefdTestYn;
        /*
        Since DUAL is a dummy table, we don't need to create a repository layer.
        Instead, we can execute this query directly using EntityManager.
         */
        if(YesOrNoValue.NO.getValue().equals(lGrpYn)){
            try{
                lRefdTestYn = entityManager.createQuery("""
                    SELECT 'Y'
                    FROM RlReferredTestCode r
                    WHERE r.operatingFacilityId = :facilityId
                    AND r.testCode = :testCode
                    AND (SELECT COUNT(r2) FROM RlReferredTestCode r2
                         WHERE r2.operatingFacilityId = :facilityId
                         AND r2.testCode = :testCode) > 0
                    """, String.class)
                        .setParameter("facilityId", facilityId)
                        .setParameter("testCode", lTestCode)
                        .getSingleResult();
            }
            catch (Exception e) {
                lRefdTestYn = YesOrNoValue.NO.getValue();
            }
        }
        else {
            try{
                lRefdTestYn = entityManager.createQuery("""
                    SELECT 'Y'
                    FROM RlReferredTestCode r
                    WHERE r.operatingFacilityId = :facilityId
                    AND r.testCode IN (
                        SELECT g.testCode FROM RlGroupTestDetail g WHERE g.groupTestCode = :groupTestCode
                    )
                    AND (SELECT COUNT(r2) FROM RlReferredTestCode r2
                         WHERE r2.operatingFacilityId = :facilityId
                         AND r2.testCode IN (
                             SELECT g2.testCode FROM RlGroupTestDetail g2 WHERE g2.groupTestCode = :groupTestCode
                         )) > 0
                    """, String.class)
                        .setParameter("facilityId", facilityId)
                        .setParameter("groupTestCode", lTestCode)
                        .getSingleResult();
            }
            catch (Exception e) {
                lRefdTestYn = YesOrNoValue.NO.getValue();
            }
        }
        return lRefdTestYn;
    }

    /**
     * Procedure : insert_analyzer_test_balert
     * Inserts an analyzer test alert into the system.
     *
     * @param lSpecimenNo The specimen number associated with the test.
     * @param lTestCode   The test code for the analyzer test.
     * @param lMode       The mode of the test alert.
     * @param facilityId  The facility where the test is conducted.
     * @param userId      The ID of the user performing the operation.
     */
    @Override
    public void insertAnalyerTestBalert(String lSpecimenNo, String lTestCode, String lMode, String facilityId, String userId, String workStationNumer) {
        String lGroupTestYn = testCodeRepository.findGroupTestByTestCode(lTestCode);
        List<String> instrumentCodesByFacilityId = rlOnlineInstrumentRepository.findInstrumentCodesByFacilityId(facilityId);

        for (String lInstrumentCode : instrumentCodesByFacilityId) { // c2
            if (YesOrNoValue.YES.getValue().equals(lGroupTestYn)) {
                processGroupTest(lSpecimenNo, lTestCode, lMode, facilityId, userId, lInstrumentCode, workStationNumer);
            } else {
                processSingleTest(lSpecimenNo, lTestCode, lMode, facilityId, userId, lInstrumentCode, workStationNumer);
            }
        }
    }

    /**
     * Processes a group test by retrieving all individual test codes associated with the given group test code
     * and handling specimen barcode processing if the mode matches the expected value.
     *
     * @param lSpecimenNo The specimen number.
     * @param lTestCode The group test code.
     * @param lMode The mode of processing.
     * @param facilityId The facility ID where the test is being processed.
     * @param userId The user performing the action.
     * @param lInstrumentCode The instrument code used in the test.
     */
    void processGroupTest(String lSpecimenNo, String lTestCode, String lMode, String facilityId, String userId, String lInstrumentCode, String workStationNumber) {
        List<String> testCodesByGroupTestCode = rlGroupTestDetailRepository.findTestCodesByGroupTestCode(lTestCode);
        for (String testCode : testCodesByGroupTestCode) { // c1
            if (Variables.VAR_A.equals(lMode)) {
                handleSpecimenBarcode(lSpecimenNo, testCode, facilityId, userId, lInstrumentCode, workStationNumber);
            }
        }
    }

    /**
     * Processes a single test by checking the mode and handling specimen barcode processing accordingly.
     *
     * @param lSpecimenNo The specimen number.
     * @param lTestCode The test code.
     * @param lMode The mode of processing.
     * @param facilityId The facility ID where the test is being processed.
     * @param userId The user performing the action.
     * @param lInstrumentCode The instrument code used in the test.
     */
    void processSingleTest(String lSpecimenNo, String lTestCode, String lMode, String facilityId, String userId, String lInstrumentCode, String workStationNumber) {
        if (Variables.VAR_A.equals(lMode)) {
            handleSpecimenBarcode(lSpecimenNo, lTestCode, facilityId, userId, lInstrumentCode, workStationNumber);
        }
    }

    /**
     * Handles the specimen barcode by checking if it exists in the repository.
     * If it does not exist, it saves a new barcode. Otherwise, it deletes the existing record.
     *
     * @param lSpecimenNo The specimen number.
     * @param testCode The test code.
     * @param facilityId The facility ID where the test is being processed.
     * @param userId The user performing the action.
     * @param lInstrumentCode The instrument code used in the test.
     */
    void handleSpecimenBarcode(String lSpecimenNo, String testCode, String facilityId, String userId, String lInstrumentCode, String workStationNumber) {
        int lCount = rlSpecimenBarcodeRepository.countBySpecimenNoAndFacilityIdAndInstCodeAndTestCode(lSpecimenNo, facilityId, lInstrumentCode, testCode);

        if (lCount == 0) {
            saveSpecimenBarcode(lSpecimenNo, testCode, facilityId, userId, lInstrumentCode, workStationNumber);
        } else {
            rlSpecimenBarcodeRepository.deleteBySpecimenNoAndInstCodeAndFacilityIdAndTestCode(lSpecimenNo, lInstrumentCode, facilityId, testCode);
        }
    }

    /**
     * Saves a specimen barcode record in the repository.
     *
     * @param lSpecimenNo The specimen number.
     * @param testCode The test code.
     * @param facilityId The facility ID where the test is being processed.
     * @param userId The user performing the action.
     * @param lInstrumentCode The instrument code used in the test.
     */
     void saveSpecimenBarcode(String lSpecimenNo, String testCode, String facilityId, String userId, String lInstrumentCode, String workStationNumber) {
        RlSpecimenBarcode rlSpecimenBarcode = new RlSpecimenBarcode();
        rlSpecimenBarcode.setOperatingFacilityId(facilityId);
        rlSpecimenBarcode.setSpecimenNo(Long.valueOf(lSpecimenNo));
        rlSpecimenBarcode.setInstCode(lInstrumentCode);
        rlSpecimenBarcode.setTestCode(testCode);
        rlSpecimenBarcode.setSectionCode(null);
        rlSpecimenBarcode.setAddedDate(new Date());
        rlSpecimenBarcode.setAddedById(userId);
        rlSpecimenBarcode.setModifiedDate(new Date());
        rlSpecimenBarcode.setModifiedById(userId);
        rlSpecimenBarcode.setAddedAtWsNo(workStationNumber);
        rlSpecimenBarcode.setAddedFacilityId(facilityId);
        rlSpecimenBarcode.setModifiedAtWsNo(workStationNumber);
        rlSpecimenBarcode.setModifiedFacilityId(facilityId);
        rlSpecimenBarcodeRepository.save(rlSpecimenBarcode);
    }

    /**
     * Procedure : INSERT_BT_REQUEST
     * Inserts a blood transfusion request into the system.
     *
     * @param registrationRequest The registration request details.
     * @param languageId         The language identifier for the request.
     */
    @Override
    public void insertBtRequest(SubmitRegistrationRequestDTO registrationRequest, String languageId, String testCode) {
        String lBloodGroup;
        String lRhesusCode;
        String lAntibody;
        String lPatientClass = null;
        String vOrderStatusType;
        String vOrderStatusCode;
        String vValidYn;
        String lBillYn;
        String lBlInterfaceYn;

        Map<String, Object> xmTestDetails = getXmTestCode(languageId);
        String xmTestCode = xmTestDetails.get("xmatchTestCode")!=null?xmTestDetails.get("xmatchTestCode").toString():null;

        if (xmTestCode != null && testCode.equalsIgnoreCase(xmTestCode)) {

            Map<String, String> patientBloodGroup = displayPatientBloodGroup(registrationRequest.getPatientId());
            lBloodGroup = patientBloodGroup.get("bloodGroup");
            lRhesusCode = patientBloodGroup.get("rhesusCode");
            lAntibody = patientBloodGroup.get("antibodyCode1");

            if (Arrays.asList(Variables.VAR_I, Variables.VAR_O).contains(registrationRequest.getEpisodeType())) {
                lPatientClass = registrationRequest.getPatientClass();
            } else if (Arrays.asList(Variables.VAR_R, Variables.VAR_H).contains(registrationRequest.getEpisodeType())) {
                lPatientClass = "XT";
            }

            lBillYn = registrationRequest.getBill();
            try {
                lBlInterfaceYn = btParamForFacilityRepository.findBlInterfaceYnByFacilityId(
                        registrationRequest.getOrderedFacilityId() != null ?
                                registrationRequest.getOrderedFacilityId() : registrationRequest.getOperatingFacilityId());

                if (YesOrNoValue.NO.getValue().equals(lBlInterfaceYn)) {
                    lBillYn = YesOrNoValue.NO.getValue();
                }
            } catch (Exception e) {
                lBillYn = YesOrNoValue.NO.getValue();
            }

            Function<String, Date> stringToDate = dateStr -> {
                SimpleDateFormat formatter = new SimpleDateFormat(Variables.DATE_FORMAT);
                try {
                    return formatter.parse(dateStr);
                } catch (ParseException e) {
                    return null;
                }
            };

            BtUnitRequestHdr requestHdr = new BtUnitRequestHdr();
            BtUnitRequestHdrId id = new BtUnitRequestHdrId();
            id.setSpecimenNo(registrationRequest.getSpecimenNo() != null ? Long.valueOf(registrationRequest.getSpecimenNo()) : null);
            id.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
            requestHdr.setId(id);
            requestHdr.setSpecRegdDateTime(stringToDate.apply(registrationRequest.getSpecRegdDateTime()));
            requestHdr.setPatientId(registrationRequest.getPatientId());
            requestHdr.setBloodGroup(lBloodGroup);
            requestHdr.setRhesusCode(lRhesusCode);
            requestHdr.setAntibodyCode1(lAntibody);
            requestHdr.setCancelledYn(YesOrNoValue.NO.getValue());
            requestHdr.setAddedById(registrationRequest.getUser());
            requestHdr.setModifiedById(registrationRequest.getUser());
            requestHdr.setAddedDate(new Date());
            requestHdr.setModifiedDate(new Date());
            requestHdr.setAddedAtWsNo(registrationRequest.getWorkStationNo());
            requestHdr.setAddedFacilityId(registrationRequest.getAddedFacilityId());
            requestHdr.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
            requestHdr.setModifiedFacilityId(registrationRequest.getModifiedFacilityId());
            requestHdr.setSourceCode(registrationRequest.getSourceCode());
            requestHdr.setConsultantCode(registrationRequest.getConsultantCode());
            requestHdr.setEpisodeType(registrationRequest.getEpisodeType());
            requestHdr.setSourceType(registrationRequest.getSourceType());
            requestHdr.setBedClassCode(registrationRequest.getBedClassCode());
            requestHdr.setBillYn(lBillYn);
            Integer tfrVisitNo = registrationRequest.getTfrVisitNo();
            requestHdr.setTfrVisitNo(tfrVisitNo != null ? Long.valueOf(tfrVisitNo) : 0L);
            requestHdr.setPatientClass(lPatientClass);
            Integer episodeNo = registrationRequest.getEpisodeNo();
            requestHdr.setEpisodeNo(episodeNo != null ? Long.valueOf(episodeNo) : 0L);

            btUnitRequestHdrRepository.save(requestHdr);
            String orderId = registrationRequest.getOrderId();
            if (registrationRequest.getOrderId() != null) {
                btRequestUnitsFromOr(orderId, registrationRequest);
            } else {
                btRequestUnitsFromOrProd(orderId, registrationRequest.getOrderTypeCode(), registrationRequest);

                vOrderStatusType = Variables.VAR_APPLICATION_VERSION.equals(registrationRequest.getApplicationVersion()) ? "25" : "20";
                Map<String, String> checkOrderStatusCode = checkOrderStatusCode(vOrderStatusType);
                vValidYn = checkOrderStatusCode.get("validYn");
                vOrderStatusCode = checkOrderStatusCode.get("orderStatusCode");
                if ("Y".equals(vValidYn)) {
                    // RLORDUPD.UPDATE_ORDER_STATUS_REQ_BT
                    updateOrderStatusReqBt(orderId,
                            registrationRequest.getOrderTypeCode(),
                            vOrderStatusCode,
                            registrationRequest.getUser(),
                            formatDateTime(registrationRequest.getSpecColltdDateTime()));
                } else {
                    String errorMessage = ErrorCodes.ERROR_RL3244 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
                    throw new BusinessException(ErrorCodes.ERROR_RL3244, errorMessage);
                }
            }
        }
    }

    /**
     * Formats a given date-time string from ISO offset format to "dd/MM/yyyy HH:mm" format.
     *
     * @param dateTime The date-time string in ISO offset format (e.g., "2024-03-24T10:15:30+05:30").
     * @return The formatted date-time string in "dd/MM/yyyy HH:mm" format, or {@code null} if parsing fails.
     */
    String formatDateTime(String dateTime) {
        log.info("Formatting dateTime: {}", dateTime);
        try {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            OffsetDateTime parsedDateTime = OffsetDateTime.parse(dateTime, inputFormatter);
            return parsedDateTime.format(outputFormatter);
        } catch (DateTimeParseException e) {
            log.error("Error formatting date: {}", dateTime, e);
            return null;
        }
    }

    /**
     * Procedure : RLORDUPD.UPDATE_ORDER_STATUS_REQ_BT
     * Updates the order status for a blood transfusion request.
     *
     * @param orderId            The unique identifier of the order.
     * @param orderTypeCode      The type code of the order.
     * @param mordStatus         The updated status of the order.
     * @param userId             The ID of the user performing the update.
     * @param specCollnDateTime  The specimen collection date and time.
     */
    void updateOrderStatusReqBt(String orderId, String orderTypeCode,
                                String mordStatus, String userId,
                                String specCollnDateTime) {
        // Get order details
        OrOrder order = orOrderRepository.findByOrderIdAndOrderTypeCodeForUpdate(orderId, orderTypeCode).orElse(null);
        String cancelReason = null;
        if(order != null){
            order.setOrderStatus(mordStatus);
            order.setResultStatus(mordStatus);
            order.setModifiedById(userId);
            order.setModifiedDate(new Date());
            orOrderRepository.save(order);
        }
        List<OrOrderLineLb> orderLines = orOrderLineLBRepository.findByOrderIdForUpdate(orderId);
        String specimenCollectDateTime = "";
        for (OrOrderLineLb orderLine : orderLines) {
            if (YesOrNoValue.YES.getValue().equals(orderLine.getCollReqd()) &&
                    (YesOrNoValue.NO.getValue().equals(orderLine.getSpecimenCollect()) ||
                            orderLine.getSpecimenCollectDateTime() == null)) {
                if (orderLine.getSpecimenCollectDateTime() == null) {
                    specimenCollectDateTime = specCollnDateTime;
                }
                if (YesOrNoValue.NO.getValue().equals(orderLine.getSpecimenCollect())) {
                    orderLine.setSpecimenCollect(YesOrNoValue.YES.getValue());
                }
                orOrderLineLBRepository.updateSpecimenCollection(orderId, specimenCollectDateTime);
            }
        }

        if ("DS".equals(order.getContOrderInd())) {
            updateOrderLineParentChildH(orderTypeCode, order.getParentOrderId(), cancelReason, userId);
        }
    }

    /**
     * Parses a date-time string into a {@link Date} object.
     *
     * @param dateTimeStr The date-time string in the format "dd/MM/yyyy HH:mm:ss".
     * @return The parsed {@link Date} object, or {@code null} if parsing fails.
     */
    Date parseDateTime(String dateTimeStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Variables.DATE_FORMAT);
            return sdf.parse(dateTimeStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Procedure : BT_REQUEST_UNITS_FROM_OR
     * Processes a blood transfusion unit request from an order.
     *
     * @param orderId              The unique identifier of the order.
     * @param registrationRequest  The registration request details.
     */
    public void btRequestUnitsFromOr(String orderId, SubmitRegistrationRequestDTO registrationRequest) {
        Integer orderLineNum = orOrderLineHisVwRepository.findOrderLineNumByOrderIdAndCatalogCode(orderId);
        List<OrderLineFieldValues> fieldValues = getOrderLineFieldValues(orderId, orderLineNum);
        processFieldValues(fieldValues, registrationRequest);
    }

    /**
     * Retrieves a list of order line field values based on the given order ID and order line number.
     *
     * @param orderId      The ID of the order.
     * @param orderLineNum The line number of the order.
     * @return A list of {@link OrderLineFieldValues} matching the criteria.
     */
    List<OrderLineFieldValues> getOrderLineFieldValues(String orderId, Integer orderLineNum) {
        return orderLineFieldValuesRepository.findOrderLineFieldValuesByOrderIdAndLineNumAndStatus(
                orderId,
                orderLineNum,
                Arrays.asList("93", "96", "99")
        );
    }

    /**
     * Processes the list of order line field values and creates category requests when complete.
     *
     * @param fieldValues         The list of order line field values.
     * @param registrationRequest The registration request details.
     */
    void processFieldValues(List<OrderLineFieldValues> fieldValues, SubmitRegistrationRequestDTO registrationRequest) {
        CategoryRequestStateDTO state = new CategoryRequestStateDTO();

        for (OrderLineFieldValues field : fieldValues) {
            processFieldValue(field, state);
            if (state.isComplete()) {
                processCompleteRequest(state, registrationRequest);
                state.reset();
            }
        }
    }

    /**
     * Processes an individual field value and updates the request state accordingly.
     *
     * @param field The field value to process.
     * @param state The current state of the category request.
     */
    void processFieldValue(OrderLineFieldValues field, CategoryRequestStateDTO state) {
        switch (field.getOrderLineFieldMnemonic()) {
            case Variables.VAR_BLOOD_CATEGORY_RQST, Variables.VAR_BLOOD_PROD_RQST, Variables.VAR_BLOOD_CATG_RQST:
                state.setCategoryRequest(field.getOrderLineFieldValue());
                break;
            case Variables.VAR_BLOOD_CATEGORY_RQST_QTY, Variables.VAR_BLOOD_PROD_RQST_QTY, Variables.VAR_BLOOD_CATG_RQST_QTY:
                state.setCategoryQuantity(Integer.parseInt(field.getOrderLineFieldValue()));
                break;
            case Variables.VAR_BLOOD_CATEGORY_RQST_DATE, Variables.VAR_BLOOD_PROD_RQST_DATE, Variables.VAR_BLOOD_CATG_RQST_DATE:
                state.setCategoryDate(parseDate(field.getOrderLineFieldValue(), Variables.DATE_FORMAT));
                break;
            case Variables.VAR_BLOOD_CATG_RQST_RMKS, Variables.VAR_BLOOD_PROD_RQST_RMKS:
                state.setRemarks(field.getOrderLineFieldValue());
                break;
            default:
                break;
        }
    }

    /**
     * Processes a completed category request and inserts it into the system if valid.
     *
     * @param state              The completed category request state.
     * @param registrationRequest The registration request details.
     */
    void processCompleteRequest(CategoryRequestStateDTO state, SubmitRegistrationRequestDTO registrationRequest) {
        if (state.getCategoryCode() != null) {
            ValidationStatusDTO validationStatusDTO = validateCategoryRequest(state);
            if (validationStatusDTO.isValid()) {
                insertIntoBtCategory(
                        state.getCategoryCode(),
                        state.getCategoryQty(),
                        state.getCategoryDate(),
                        state.getRemarks(),
                        registrationRequest
                );
            }
        }
    }

    /**
     * Validates the given category request state.
     *
     * @param state The category request state to validate.
     * @return A {@link ValidationStatusDTO} representing the validation status.
     */
    ValidationStatusDTO validateCategoryRequest(CategoryRequestStateDTO state) {
        ValidationStatusDTO status = new ValidationStatusDTO();
        status.setCategoryStatus(checkForValidCategory(state.getCategoryCode()));
        status.setQuantityStatus(validateQuantity(state.getCategoryQty()));
        status.setDateStatus(validateDate(state.getCategoryDate()));
        return status;
    }

    /**
     * Validates the given category quantity.
     *
     * @param categoryQty The category quantity to validate.
     * @return "YES" if valid, otherwise "NO".
     */
    String validateQuantity(Integer categoryQty) {
        try {
            return categoryQty != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
        } catch (Exception e) {
            return YesOrNoValue.NO.getValue();
        }
    }

    /**
     * Validates the given category date.
     *
     * @param categoryDate The category date to validate.
     * @return "YES" if valid, otherwise "NO".
     */
    String validateDate(Date categoryDate) {
        try {
            return categoryDate != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
        } catch (Exception e) {
            return YesOrNoValue.NO.getValue();
        }
    }

    /**
     * Procedure : CHECK_FOR_VALID_CATEGORY
     * Checks if the given category code is valid.
     *
     * @param categoryCode The code representing the category to validate.
     * @return The valid category code if it exists, otherwise returns null or an appropriate response.
     */
    String checkForValidCategory(String categoryCode) {
        String status = YesOrNoValue.YES.getValue();
        long count = btCategoryMastRepository.countByCategoryCodeAndStatusNot(
                categoryCode, Variables.VAR_S);
        if (count > 0) {
            status = YesOrNoValue.YES.getValue();
        }
        return status;
    }

    /**
     * Procedure : CHECK_FOR_VALID_CATEGORY
     * Inserts a new blood transfusion (BT) category record with the specified details.
     *
     * @param categoryCode  The code representing the BT category.
     * @param categoryQty   The quantity associated with the BT category.
     * @param categoryDate  The date when the category is recorded.
     * @param remarks       Additional remarks or comments.
     * @param registrationRequest The registration request containing relevant patient or order details.
     */
    void insertIntoBtCategory(String categoryCode, Integer categoryQty,
                              Date categoryDate, String remarks, SubmitRegistrationRequestDTO registrationRequest) {
        long count = btUnitRequestCategoryRepository.countBySpecimenNoAndFacilityIdAndCategoryCode(
                registrationRequest.getSpecimenNo(),
                registrationRequest.getOperatingFacilityId(),
                categoryCode
        );
        if (count == 0) {
            BtUnitRequestCategory category = new BtUnitRequestCategory();
            category.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
            category.setSpecimenNo(Long.valueOf(registrationRequest.getSpecimenNo()));
            category.setPatientId(registrationRequest.getPatientId());
            category.setCategoryCode(categoryCode);
            category.setCategoryRequested(Long.valueOf(categoryQty));
            category.setCategoryReqdDate(categoryDate);
            category.setRemarks(remarks);
            category.setAddedAtWsNo(registrationRequest.getWorkStationNo());
            category.setAddedFacilityId(registrationRequest.getAddedFacilityId());
            category.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
            category.setModifiedFacilityId(registrationRequest.getModifiedFacilityId());
            category.setAddedById(registrationRequest.getUser());
            category.setAddedDate(new Date());
            category.setModifiedById(registrationRequest.getUser());
            category.setModifiedDate(new Date());

            btUnitRequestCategoryRepository.save(category);
        }
    }

    /**
     * Parses a date string into a {@link Date} object using the specified format.
     *
     * <p>If the parsing fails due to an invalid format, this method returns {@code null}.</p>
     *
     * @param dateStr The date string to be parsed.
     * @param format  The date format pattern (e.g., "yyyy-MM-dd").
     * @return A {@link Date} object if parsing is successful, otherwise {@code null}.
     */
    Date parseDate(String dateStr, String format) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Procedure : GET_ORDER_STATUS_TYPES
     * Retrieves order status types based on the provided application version and mode.
     *
     * <p>This method fetches a list of order status types depending on the application's
     * version and operating mode.</p>
     *
     * @param applicationVersion The version of the application.
     * @param mode The operational mode.
     * @param l An array that may contain additional parameters for filtering or processing.
     */
    void getOrderStatusTypes(String applicationVersion, String mode, String[] l) {
        if ("REG".equals(mode)) {
            if ("4.1".equals(applicationVersion)) {
                l[0] = "10";
                l[1] = "15";
                l[2] = "20";
                l[3] = "23";
        } else {
                l[0] = "10";
                l[1] = "15";
                l[2] = "10";
                l[3] = "15";
            }
        } else if ("CAN".equals(mode)) {
            if ("4.1".equals(applicationVersion)) {
                l[0] = "93";
                l[1] = "96";
                l[2] = "99";
                l[3] = "99";
            } else {
                l[0] = "96";
                l[1] = "96";
                l[2] = "99";
                l[3] = "99";
            }
        }
    }

    /**
     * Procedure : GET_PRODUCT_DTLS
     * Retrieves product details based on the given product code.
     *
     * <p>This method fetches product-related information and returns it as a map,
     * where keys represent attribute names and values represent corresponding data.</p>
     *
     * @param productCode The unique identifier of the product.
     * @return A map containing product details, or an empty map if no details are found.
     */
    Map<String, Object> getProductDetails(String productCode) {
        BtProductMast product = btProductMastRepository.findByProductCode(productCode)
                .orElse(null);
        Map<String, Object> details = new HashMap<>();
        details.put("categoryCode", product != null ? product.getCategory() : null);
        details.put("defaultVol", product != null ? product.getDefaultVolume() : null);
        details.put("volUnit", product != null ? product.getVolumeUnit() : null);
        details.put("stockUnit", product != null ? product.getStockUnit() : null);
        details.put("vStat", product != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue());

        return details;
    }

    /**
     * Procedure : BT_REQUEST_UNITS_FROM_OR_PROD
     * Requests blood transfusion (BT) units from the order product repository based on the given order details.
     *
     * <p>This method retrieves and processes BT units for a specified order ID and order type,
     * using the details provided in the registration request.</p>
     *
     * @param orderId                 The unique identifier of the order.
     * @param orderTypeCode           The type code of the order.
     * @param registrationRequestDTO  The registration request data transfer object containing additional request details.
     */
    void btRequestUnitsFromOrProd(String orderId, String orderTypeCode, SubmitRegistrationRequestDTO registrationRequestDTO) {
        String[] orderStatusTypes = getOrderStatusTypesForRegistration(registrationRequestDTO.getApplicationVersion());
        Integer timePerForSpecInHrs = btParamRepository.findTimePerForSpecInHrs().orElse(0);

        List<OrderLineDetail> orderLines = getOrderLines(orderId, orderTypeCode, orderStatusTypes);
        processOrderLines(orderLines, timePerForSpecInHrs, registrationRequestDTO);
    }

    /**
     * Retrieves the order status types for registration based on the given application version.
     *
     * @param applicationVersion The application version.
     * @return An array containing the order status types for registration.
     */
    String[] getOrderStatusTypesForRegistration(String applicationVersion) {
        String[] orderStatusTypes = new String[4];
        getOrderStatusTypes(applicationVersion, "REG", orderStatusTypes);
        return orderStatusTypes;
    }

    /**
     * Retrieves a list of order lines based on order ID, order type code, and order status types.
     *
     * @param orderId         The order ID.
     * @param orderTypeCode   The order type code.
     * @param orderStatusTypes The array of order status types.
     * @return A list of {@link OrderLineDetail} matching the criteria.
     */
    List<OrderLineDetail> getOrderLines(String orderId, String orderTypeCode, String[] orderStatusTypes) {
        return orOrderLineHisVwRepository.findOrderLinesByOrderIdAndTypeCodeAndStatus(
                orderId,
                orderTypeCode,
                Arrays.asList(orderStatusTypes)
        );
    }

    /**
     * Processes the given list of order lines.
     *
     * @param orderLines                The list of order lines to process.
     * @param timePerForSpecInHrs        The time per specification in hours.
     * @param registrationRequestDTO     The registration request details.
     */
    void processOrderLines(List<OrderLineDetail> orderLines, Integer timePerForSpecInHrs, SubmitRegistrationRequestDTO registrationRequestDTO) {
        for (OrderLineDetail orderLine : orderLines) {
            processOrderLine(orderLine, timePerForSpecInHrs, registrationRequestDTO);
        }
    }

    /**
     * Processes an individual order line.
     *
     * @param orderLine                 The order line to process.
     * @param timePerForSpecInHrs        The time per specification in hours.
     * @param registrationRequestDTO     The registration request details.
     */
    void processOrderLine(OrderLineDetail orderLine, Integer timePerForSpecInHrs,
                          SubmitRegistrationRequestDTO registrationRequestDTO) {
        Map<String, String> catalogDetails = getCatalogDetails(orderLine.getCatalogCode());
        String productCode = catalogDetails.get("productCode");
        String modId = catalogDetails.get("modId");
        if ("BT".equals(modId)) {
            processBtOrderLine(orderLine, productCode, timePerForSpecInHrs, registrationRequestDTO);
        }
    }

    /**
     * Processes a BT (Blood Transfusion) order line.
     *
     * @param orderLine                 The order line details.
     * @param productCode               The product code.
     * @param timePerForSpecInHrs        The time per specification in hours.
     * @param registrationRequestDTO     The registration request details.
     */
    void processBtOrderLine(OrderLineDetail orderLine, String productCode, Integer timePerForSpecInHrs, SubmitRegistrationRequestDTO registrationRequestDTO) {
        Map<String, Object> productDetails = getProductDetails(productCode);
        String volUnit = (String) productDetails.get("volUnit");
        Integer defaultVol = (Integer) productDetails.get("defaultVol");
        String categoryCode = (String) productDetails.get("categoryCode");
        Date transExpDate = orderLineFieldValuesRepository.findTransfusionExpiryDate(registrationRequestDTO.getOrderId(), Math.toIntExact(orderLine.getOrderLineNum()));
        CategoryQuantityInfoDTO categoryInfo = calculateCategoryQuantity(orderLine, volUnit, defaultVol);
        Date categoryDate = calculateCategoryDate(registrationRequestDTO.getSpecColltdDateTime(), timePerForSpecInHrs);
        insertIntoBtCategoryWithProd(
                productCode,
                categoryInfo.getOrderVol(),
                volUnit,
                categoryCode,
                categoryInfo.getCategoryQty(),
                categoryDate,
                null,
                transExpDate,
                registrationRequestDTO
        );
    }

    /**
     * Calculates the category quantity and order volume for a given order line.
     *
     * @param orderLine  The order line details.
     * @param volUnit    The volume unit.
     * @param defaultVol The default volume.
     * @return A {@link CategoryQuantityInfoDTO} containing the calculated values.
     */
    CategoryQuantityInfoDTO calculateCategoryQuantity(OrderLineDetail orderLine, String volUnit, Integer defaultVol) {
        Integer categoryQty;
        Integer orderVol;
        if (volUnit.equals(orderLine.getOrderUom())) {
            categoryQty = calculateCategoryQtyForMatchingUom(orderLine.getOrderQty(), defaultVol);
            orderVol = Math.toIntExact(orderLine.getOrderQty());
        } else {
            categoryQty = Math.toIntExact(orderLine.getOrderQty());
            orderVol = calculateOrderVol(defaultVol, orderLine.getOrderQty());
        }
        return new CategoryQuantityInfoDTO(categoryQty, orderVol);
    }

    /**
     * Calculates the category quantity when the order unit of measure (UOM) matches the volume unit.
     *
     * @param orderQty   The order quantity.
     * @param defaultVol The default volume.
     * @return The calculated category quantity.
     */
    Integer calculateCategoryQtyForMatchingUom(Long orderQty, Integer defaultVol) {
        return defaultVol <= orderQty ?
                (int) Math.ceil(orderQty / (double) defaultVol) : 1;
    }

    /**
     * Calculates the order volume based on the default volume and order quantity.
     *
     * @param defaultVol The default volume.
     * @param orderQty   The order quantity.
     * @return The calculated order volume.
     */
    Integer calculateOrderVol(Integer defaultVol, Long orderQty) {
        return Math.toIntExact((defaultVol != null ? defaultVol : 0) *
                (orderQty != null ? orderQty : 0));
    }

    /**
     * Calculates the category date based on the specimen collection date and additional time.
     *
     * @param specColltdDateTime The specimen collected date and time in string format.
     * @param timePerForSpecInHrs The additional time in hours.
     * @return The calculated category date.
     */
    Date calculateCategoryDate(String specColltdDateTime, Integer timePerForSpecInHrs) {
        return addHours(
                parseDate(specColltdDateTime, Variables.DATE_FORMAT),
                timePerForSpecInHrs
        );
    }

    /**
     * Adds the specified number of hours to the given date.
     *
     * <p>This method modifies the provided date by adding the given number of hours
     * and returns the updated date.</p>
     *
     * @param date  The original date to which hours will be added.
     * @param hours The number of hours to add.
     * @return The updated date with the added hours.
     */
    Date addHours(Date date, int hours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR_OF_DAY, hours);
        return cal.getTime();
    }

    /**
     * Procedure : GET_CATALOG_DTLS
     * Retrieves catalog details based on the provided catalog code.
     *
     * <p>This method fetches key-value pairs representing catalog information,
     * where the keys are attribute names and the values are their corresponding details.</p>
     *
     * @param catalogCode The unique identifier of the catalog.
     * @return A map containing catalog details, with attribute names as keys and their values as corresponding details.
     */
    public Map<String, String> getCatalogDetails(String catalogCode) {
        OrOrderCatalog orderCatalog = orOrderCatalogRepository.findByOrderCatalogCode(catalogCode);
        if (orderCatalog == null) {
            log.warn("No catalog details found for catalogCode: {}", catalogCode);
            return Collections.singletonMap("orderCatalogCode", catalogCode);
        }
        return Map.of(
                "orderCatalogCode", orderCatalog.getOrderCatalogCode(),
                "orderCategory", String.valueOf(orderCatalog.getOrderCategory()),
                "contrModId", String.valueOf(orderCatalog.getContrModId())
        );
    }

    /**
     * Procedure : INSERT_INTO_BT_CATEG_WITH_PROD
     * Inserts a new entry into the Blood Transfusion (BT) category along with the associated product details.
     *
     * <p>This method stores information about a blood product, including its volume, category, expiration date,
     * and additional remarks.</p>
     *
     * @param productCode              The unique code identifying the product.
     * @param productVol               The volume of the product.
     * @param volUnit                  The unit of measurement for the volume.
     * @param categoryCode             The code representing the category of the product.
     * @param categoryQty              The quantity of the product in the category.
     * @param categoryDate             The date associated with the product category.
     * @param remarks                  Any additional remarks or notes related to the product.
     * @param transExpDate             The expiration date of the transaction.
     * @param registrationRequestDTO   The registration request containing relevant submission details.
     */
    void insertIntoBtCategoryWithProd(String productCode, Integer productVol,
                                      String volUnit, String categoryCode,
                                      Integer categoryQty, Date categoryDate,
                                      String remarks, Date transExpDate, SubmitRegistrationRequestDTO registrationRequestDTO) {
        long count = btUnitRequestCategoryRepository.countBySpecimenNoAndFacilityIdAndCategoryCodeAndProductCode(
                registrationRequestDTO.getSpecimenNo(),
                registrationRequestDTO.getOperatingFacilityId(),
                categoryCode,
                productCode
        );

        if (count == 0) {
            if (registrationRequestDTO.getSpecimenNo() != null) {
                String orderStatusType = Variables.VAR_APPLICATION_VERSION.equals(registrationRequestDTO.getApplicationVersion()) ? "25" : "20";
                Map<String, String> checkOrderStatusCode = checkOrderStatusCode(orderStatusType);
                if (YesOrNoValue.YES.getValue().equals(checkOrderStatusCode.get("validYn"))) {
                    //RLORDUPD.UPDATE_ORDER_LINE_STAT_REQ_BT
                    updateOrderLineStatReqBt(
                            registrationRequestDTO.getSpecimenNo(),
                            registrationRequestDTO.getOrderId(),
                            registrationRequestDTO.getOrderTypeCode(),
                            productCode,
                            checkOrderStatusCode.get("orderStatusCode"),
                            registrationRequestDTO.getUser()
                    );
                } else {
                    String errorMessage = ErrorCodes.ERROR_RL3244  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, "languageId");
                    throw new BusinessException(ErrorCodes.ERROR_RL3244, errorMessage);
                }
            }
            Integer lProductVol;
            String lVolUnit;
            if (Variables.VAR_APPLICATION_VERSION.equals(registrationRequestDTO.getApplicationVersion())) {
                lProductVol = productVol;
                lVolUnit = volUnit;
            } else {
                lProductVol = null;
                lVolUnit = volUnit;
            }
            String bypassBldConfYn = btProductMastRepository.findBypassBldConfYnByProductCode(productCode)
                    .orElse(YesOrNoValue.NO.getValue());
            BtUnitRequestCategory category = new BtUnitRequestCategory();
            category.setOperatingFacilityId(registrationRequestDTO.getOperatingFacilityId());
            category.setSpecimenNo(Long.valueOf(registrationRequestDTO.getSpecimenNo()));
            category.setPatientId(registrationRequestDTO.getPatientId());
            category.setCategoryCode(categoryCode);
            category.setCategoryRequested(Long.valueOf(categoryQty));
            category.setCategoryReqdDate(categoryDate);
            category.setRemarks(remarks);
            category.setAddedAtWsNo(registrationRequestDTO.getWorkStationNo());
            category.setAddedFacilityId(registrationRequestDTO.getAddedFacilityId());
            category.setModifiedAtWsNo(registrationRequestDTO.getWorkStationNo());
            category.setModifiedFacilityId(registrationRequestDTO.getModifiedFacilityId());
            category.setAddedById(registrationRequestDTO.getUser());
            category.setAddedDate(new Date());
            category.setModifiedById(registrationRequestDTO.getUser());
            category.setModifiedDate(new Date());
            category.setProductCode(productCode);
            category.setVolume(lProductVol != null ? Long.valueOf(lProductVol) : null);
            category.setVolumeUnit(lVolUnit);
            category.setTransfuseExpectDateTime(transExpDate);
            category.setBypassBldConfYn(bypassBldConfYn);
            btUnitRequestCategoryRepository.save(category);
        }
    }

    /**
     * Procedure : GET_CATALOG_FROM_PRODUCT
     * Retrieves the catalog code associated with a given product code.
     *
     * <p>This method fetches the order catalog code from the repository based on
     * the specified product code, category, and module.</p>
     *
     * @param productCode The unique identifier of the product.
     * @return The catalog code if found; otherwise, returns {@code null}.
     */
    String getCatalogFromProduct(String productCode) {
        return orOrderCatalogRepository.findOrderCatalogCodeByProductCodeAndCategoryAndModule(
                        productCode, "LB", "BT")
                .orElse(null);
    }

    /**
     * Procedure : UPDATE_ORDER_STATUS_REQ_BT
     * Updates the order line status for a blood test request.
     *
     * <p>This method modifies the status of an order line based on the provided
     * specimen number, order ID, order type, and product code.</p>
     *
     * @param specimenNo   The specimen number associated with the order.
     * @param orderId      The unique identifier of the order.
     * @param orderTypeCode The code representing the type of order.
     * @param productCode  The code of the product related to the order.
     * @param mordStatus   The new status of the order.
     */
    void updateOrderLineStatReqBt(String specimenNo, String orderId,
                                  String orderTypeCode, String productCode,
                                  String mordStatus, String userId) {
        String orderCatalog = getCatalogFromProduct(productCode);
        String cancelReason = null;
        OrOrderLine orderLine = orOrderLineRepository.findByOrderIdAndOrderTypeCodeAndOrderCatalogCodeForUpdate(
                orderId, orderTypeCode, orderCatalog);

        if(orderLine != null){
            if(orderLine.getAccessionLineNum() == null){
                orOrderLineRepository.updateOrderLinesWithSpecimen(specimenNo, mordStatus, userId, orderId, orderTypeCode, orderCatalog);
            }
            else {
                orOrderLineRepository.updateOrderLinesWithoutSpecimen(mordStatus, userId, orderId, orderTypeCode, orderCatalog);
            }
            if ("DS".equals(orderLine.getContOrderInd())) {
                updateOrderLineParentChildL(
                        orderTypeCode,
                        orderCatalog,
                        orderLine.getParentOrderId(),
                        cancelReason,
                        userId
                );
            }
        }

    }

    /**
     * Procedure : DISP_PAT_BLD_RH
     * Retrieves and displays the blood group information of a patient.
     *
     * <p>This method fetches the patient's blood group details from the database
     * based on the provided patient ID.</p>
     *
     * @param patientId The unique identifier of the patient.
     * @return A map containing the blood group details, where the key represents
     *         the blood group type and the value represents its corresponding description.
     */
    Map<String, String> displayPatientBloodGroup(String patientId) {
        return btPatientBlgrpRhAntRepository.findBloodGroupAndRhesusByPatientId(patientId)
                .map(result -> {
                    Map<String, String> bloodInfo = new HashMap<>();
                    bloodInfo.put("bloodGroup", result.getBloodGroup());
                    bloodInfo.put("rhesusCode", result.getRhesusCode());
                    bloodInfo.put("antibodyCode1", result.getAntibodyCode1());
                    return bloodInfo;
                })
                .orElse(new HashMap<>());
    }

    /**
     * Procedure : INSERT_RL_DIFF_RESULT_HDR_GTT
     * Inserts a new differential result header record into the system.
     *
     * <p>This method records differential test results for a patient, associating them
     * with a specific specimen, test code, and facility.</p>
     *
     * @param patientId              The ID of the patient.
     * @param lSpecimenNo            The specimen number associated with the test.
     * @param lTestCode              The test code for the differential result.
     * @param facilityId             The ID of the facility where the test was conducted.
     * @param specimenRegisteredDate The date when the specimen was registered.
     * @param userId                 The ID of the user performing the operation.
     */
     void insertRlDiffResultHdrGtt(String patientId, String lSpecimenNo, String lTestCode, String facilityId, String specimenRegisteredDate, String userId, String workStationNumber){
        Function<String, Date> stringToDate = dateStr -> {
            SimpleDateFormat formatter = new SimpleDateFormat(Variables.DATE_FORMAT);
            try {
                return formatter.parse(dateStr);
            } catch (ParseException e) {
                return null;
            }
        };
        String lGroupTestYn = testCodeRepository.findGroupTestYnByTestCode(lTestCode);
        if(YesOrNoValue.YES.getValue().equals(lGroupTestYn)){
            String diffRequestFound = rlDiffResultHdrRepository.checkDiffRequestFound(patientId, lSpecimenNo, facilityId);
            if(diffRequestFound == null){
                RlDiffResultHdr rlDiffResultHdr = new RlDiffResultHdr();
                RlDiffResultHdrId id = new RlDiffResultHdrId();
                id.setOperatingFacilityId(facilityId);
                id.setPatientId(patientId);
                id.setSpecimenNo(Long.valueOf(lSpecimenNo));
                rlDiffResultHdr.setId(id);
                rlDiffResultHdr.setSpecRegdDateTime(stringToDate.apply(specimenRegisteredDate));
                rlDiffResultHdr.setAddedById(userId);
                rlDiffResultHdr.setAddedDate(new Date());
                rlDiffResultHdr.setModifiedById(userId);
                rlDiffResultHdr.setModifiedDate(new Date());
                rlDiffResultHdr.setCancelledYn(YesOrNoValue.NO.getValue());
                rlDiffResultHdr.setAddedAtWsNo(workStationNumber);
                rlDiffResultHdr.setAddedFacilityId(facilityId);
                rlDiffResultHdr.setModifiedAtWsNo(workStationNumber);
                rlDiffResultHdr.setModifiedFacilityId(facilityId);
                rlDiffResultHdrRepository.save(rlDiffResultHdr);
            }
        }
    }

    /**
     * Procedure : upd_order_line_parent_child_l
     * Updates the parent-child relationship of an order line with additional catalog details.
     *
     * <p>This method modifies an order line based on the provided order type, catalog code,
     * parent order ID, cancellation reason, and status.</p>
     *
     * @param orderTypeCode The type of the order being updated.
     * @param catalogCode   The catalog code associated with the order.
     * @param parentOrderId The ID of the parent order.
     * @param cancelReason  The reason for canceling the order, if applicable.
     */
    @Override
    public void updateOrderLineParentChildL(String orderTypeCode,
                                             String catalogCode,
                                             String parentOrderId, String cancelReason, String userId) {
        OrderStatusSummary statusInfo = orderStatusCodeRepository.findMaxOrderStatusTypeAndCount(parentOrderId, catalogCode);
        String vOrdStatusType = statusInfo.getOrderStatusType();
        Long vCount = statusInfo.getCount();
        String[] statusTypes = determineStatusTypes(vOrdStatusType, vCount, parentOrderId, catalogCode);
        vOrdStatusType = statusTypes[0];
        String vOrdLineStatusType = statusTypes[1];
        Map<String, String> orderStatusCheck = checkOrderStatusCode(vOrdStatusType);
        Map<String, String> orderLineStatusCheck = checkOrderStatusCode(vOrdLineStatusType);
        String vValidYn = orderStatusCheck.get("validYn");
        String vOrdStatusCode = orderStatusCheck.get("statusCode");
        String vOrdLineStatusCode = orderLineStatusCheck.get("statusCode");
        if (YesOrNoValue.YES.getValue().equals(vValidYn)) {
            updateOrderLineStatus(parentOrderId, orderTypeCode, catalogCode, vOrdStatusCode, vOrdLineStatusCode, cancelReason, userId);
        }
    }

    /**
     * Determines the order status types based on the given order status type, count, parent order ID, and catalog code.
     *
     * @param vOrdStatusType The current order status type.
     * @param vCount         The count of order lines.
     * @param parentOrderId  The ID of the parent order.
     * @param catalogCode    The catalog code associated with the order.
     * @return An array containing the updated order status type and order line status type.
     */
    String[] determineStatusTypes(String vOrdStatusType, Long vCount,
                                  String parentOrderId, String catalogCode) {
        String vOrdLineStatusType;
        if (vCount == 0) {
            vOrdLineStatusType = NumberConstants.NUM_96;
            vOrdStatusType = NumberConstants.NUM_96;
        } else {
            vOrdLineStatusType = determineOrderLineStatusType(vOrdStatusType, vCount,
                    parentOrderId, catalogCode);
        }
        return new String[]{vOrdStatusType, vOrdLineStatusType};
    }

    /**
     * Determines the order line status type based on the given order status type, count, parent order ID, and catalog code.
     *
     * @param vOrdStatusType The current order status type.
     * @param vCount         The count of order lines.
     * @param parentOrderId  The ID of the parent order.
     * @param catalogCode    The catalog code associated with the order.
     * @return The updated order line status type.
     */
    String determineOrderLineStatusType(String vOrdStatusType, Long vCount,
                                        String parentOrderId, String catalogCode) {
        if (NumberConstants.NUM_25.equals(vOrdStatusType)) {
            return NumberConstants.NUM_25;
        } else if (NumberConstants.NUM_35.equals(vOrdStatusType)) {
            return NumberConstants.NUM_35;
        } else if (NumberConstants.NUM_52.equals(vOrdStatusType)) {
            return NumberConstants.NUM_52;
        } else if (NumberConstants.NUM_60.equals(vOrdStatusType)) {
            return handleStatusType60(vCount, parentOrderId, catalogCode);
        } else {
            return vOrdStatusType;
        }
    }

    /**
     * Handles the order status type when it is equal to 60.
     *
     * @param vCount        The count of order lines.
     * @param parentOrderId The ID of the parent order.
     * @param catalogCode   The catalog code associated with the order.
     * @return The updated order status type based on order count.
     */
    String handleStatusType60(Long vCount, String parentOrderId, String catalogCode) {
        Long kCount = orderStatusCodeRepository.countByOrderStatusTypeAndParentOrderId(
                NumberConstants.NUM_60, parentOrderId, catalogCode);

        if (vCount.equals(kCount)) {
            return NumberConstants.NUM_85;
        } else {
            return NumberConstants.NUM_55;
        }
    }

    /**
     * Updates the order line status based on the given parameters.
     *
     * @param parentOrderId   The ID of the parent order.
     * @param orderTypeCode   The type code of the order.
     * @param catalogCode     The catalog code associated with the order.
     * @param vOrdStatusCode  The new order status code.
     * @param vOrdLineStatusCode The new order line status code.
     * @param cancelReason    The reason for order cancellation (if applicable).
     * @param userId          The ID of the user making the modification.
     */
    void updateOrderLineStatus(String parentOrderId, String orderTypeCode,
                               String catalogCode, String vOrdStatusCode,
                               String vOrdLineStatusCode, String cancelReason, String userId) {
        OrOrderLine orderLine = orOrderLineRepository.findByOrderIdAndOrderTypeCodeAndOrderCatalogCodeForUpdate(
                parentOrderId, orderTypeCode, catalogCode);
        if (orderLine != null) {
            orderLine.setOrderLineStatus(vOrdStatusCode);
            orderLine.setResultLineStatus(vOrdLineStatusCode);
            orderLine.setCanLineReason(cancelReason);
            orderLine.setCanDateTime(LocalDateTime.now());
            orderLine.setModifiedById(userId);
            orderLine.setModifiedDate(LocalDateTime.now());
            orOrderLineRepository.save(orderLine);
        }
    }

    /**
     * Procedure : upd_order_line_parent_child_h
     * Updates the parent-child relationship of an order line in the system.
     *
     * <p>This method modifies an order line based on the provided order type, parent order ID,
     * cancellation reason, and status.</p>
     *
     * @param orderTypeCode The type of the order being updated.
     * @param parentOrderId The ID of the parent order.
     * @param cancelReason  The reason for canceling the order, if applicable.
     */
    void updateOrderLineParentChildH(String orderTypeCode, String parentOrderId,
                                     String cancelReason, String userId) {
        OrderStatusSummary statusInfo = orderStatusCodeRepository.findMaxOrderStatusTypeAndCountForOrder(parentOrderId);
        String vOrdStatusType = statusInfo.getOrderStatusType();
        Long vCount = statusInfo.getCount();
        String[] statusTypes = determineStatusTypes(vOrdStatusType, vCount, parentOrderId);
        vOrdStatusType = statusTypes[0];
        String vOrdLineStatusType = statusTypes[1];
        Map<String, String> orderStatusCheck = checkOrderStatusCode(vOrdStatusType);
        Map<String, String> orderLineStatusCheck = checkOrderStatusCode(vOrdLineStatusType);
        String vValidYn = orderStatusCheck.get("validYn");
        String vOrdStatusCode = orderStatusCheck.get("statusCode");
        String vOrdLineStatusCode = orderLineStatusCheck.get("statusCode");
        if (YesOrNoValue.YES.getValue().equals(vValidYn)) {
            updateOrderStatus(parentOrderId, orderTypeCode, vOrdStatusCode, vOrdLineStatusCode, vOrdStatusType, cancelReason, userId);
        }
    }

    /**
     * Determines the order status types based on the given order status type and count.
     *
     * @param vOrdStatusType The current order status type.
     * @param vCount         The count of order lines.
     * @param parentOrderId  The ID of the parent order.
     * @return An array containing the updated order status type and order line status type.
     */
    String[] determineStatusTypes(String vOrdStatusType, Long vCount, String parentOrderId) {
        String vOrdLineStatusType;
        if (vCount == 0) {
            vOrdLineStatusType = NumberConstants.NUM_96;
            vOrdStatusType = NumberConstants.NUM_96;
        } else {
            vOrdLineStatusType = determineOrderLineStatusType(vOrdStatusType, vCount, parentOrderId);
        }
        return new String[]{vOrdStatusType, vOrdLineStatusType};
    }

    /**
     * Determines the order line status type based on the given order status type and count.
     *
     * @param vOrdStatusType The current order status type.
     * @param vCount         The count of order lines.
     * @param parentOrderId  The ID of the parent order.
     * @return The updated order line status type.
     */
    String determineOrderLineStatusType(String vOrdStatusType, Long vCount, String parentOrderId) {
        if (NumberConstants.NUM_25.equals(vOrdStatusType)) {
            return NumberConstants.NUM_25;
        } else if (NumberConstants.NUM_35.equals(vOrdStatusType)) {
            return NumberConstants.NUM_35;
        } else if (NumberConstants.NUM_52.equals(vOrdStatusType)) {
            return NumberConstants.NUM_52;
        } else if (NumberConstants.NUM_60.equals(vOrdStatusType)) {
            return handleStatusType60(vCount, parentOrderId);
        } else {
            return vOrdStatusType;
        }
    }

    /**
     * Handles the order status type when it is equal to 60.
     *
     * @param vCount        The count of order lines.
     * @param parentOrderId The ID of the parent order.
     * @return The updated order status type based on order count.
     */
    String handleStatusType60(Long vCount, String parentOrderId) {
        Long kCount = orderStatusCodeRepository.countByOrderStatusTypeForOrder(NumberConstants.NUM_60, parentOrderId);
        if (vCount.equals(kCount)) {
            return NumberConstants.NUM_85;
        } else {
            return NumberConstants.NUM_55;
        }
    }

    /**
     * Updates the order status based on the given parameters.
     *
     * @param parentOrderId   The ID of the parent order.
     * @param orderTypeCode   The type code of the order.
     * @param vOrdStatusCode  The new order status code.
     * @param vOrdLineStatusCode The new order line status code.
     * @param vOrdStatusType  The new order status type.
     * @param cancelReason    The reason for order cancellation (if applicable).
     * @param userId          The ID of the user making the modification.
     */
    void updateOrderStatus(String parentOrderId, String orderTypeCode,
                           String vOrdStatusCode, String vOrdLineStatusCode,
                           String vOrdStatusType, String cancelReason, String userId) {
        OrOrder order = orOrderRepository.findByOrderIdAndOrderTypeCodeForUpdate(parentOrderId, orderTypeCode).orElse(null);
        if (order != null) {
            order.setOrderStatus(vOrdStatusCode);
            order.setResultStatus(vOrdLineStatusCode);
            order.setCanReason(NumberConstants.NUM_96.equals(vOrdStatusType) ? cancelReason : null);
            order.setModifiedById(userId);
            order.setModifiedDate(new Date());
            orOrderRepository.save(order);
        }
    }

    /**
     * Procedure : INSERT_RL_RETIC_RESULT_HDR_GTT
     * Inserts a new record into the RL Retic Result Header GTT table.
     *
     * <p>This method adds an entry for a given patient and test result, capturing details
     * such as specimen number, test code, facility information, and registration date.</p>
     *
     * @param patientId              The unique identifier of the patient.
     * @param lSpecimenNo            The specimen number associated with the test.
     * @param lTestCode              The test code for which the result is being recorded.
     * @param facilityId             The ID of the facility where the test was conducted.
     * @param specimenRegisteredDate The date the specimen was registered.
     * @param userId                 The ID of the user performing the insertion.
     */
    void insertRlReticResultHdrGtt(String patientId, String lSpecimenNo, String lTestCode, String facilityId, String specimenRegisteredDate, String userId){
        Function<String, Date> stringToDate = dateStr -> {
            SimpleDateFormat formatter = new SimpleDateFormat(Variables.DATE_FORMAT);
            try {
                return formatter.parse(dateStr);
            } catch (ParseException e) {
                return null;
            }
        };
        String rlReticRefHdr = rlReticResultHdrRepository.findRetiRequestFound(patientId, lSpecimenNo);
        if(rlReticRefHdr == null){
            RlReticResultHdr rlReticResultHdr = new RlReticResultHdr();
            RlReticResultHdrId id = new RlReticResultHdrId();
            id.setOperatingFacilityId(facilityId);
            id.setPatientId(patientId);
            id.setSpecimenNo(Long.valueOf(lSpecimenNo));
            rlReticResultHdr.setId(id);
            rlReticResultHdr.setSpecRegdDateTime(stringToDate.apply(specimenRegisteredDate));
            rlReticResultHdr.setCancelledYn(YesOrNoValue.NO.getValue());
            rlReticResultHdrRepository.save(rlReticResultHdr);
        }
    }

    /**
     * Procedure : update_patient_reorder_test
     * Updates the reorder status of a test for a given patient.
     *
     * <p>This method updates the reorder period and group test status for a specified test
     * associated with a patient in a given facility. It ensures that test reorder details
     * are recorded and maintained.</p>
     *
     * @param vTestCode       The test code to be updated.
     * @param vReOrderPeriod  The period after which the test can be reordered.
     * @param vGroupTestYn    Indicates whether the test belongs to a group ("Y" for yes, "N" for no).
     * @param patientId       The unique identifier of the patient.
     * @param userId          The ID of the user making the update.
     * @param facilityId      The ID of the facility where the test is conducted.
     */
   /* @Override
    public void updatePatientReOrderTest(String vTestCode, Integer vReOrderPeriod, String vGroupTestYn, String patientId,
                                          String userId, String facilityId) {
        if (YesOrNoValue.NO.getValue().equals(vGroupTestYn)) {
            processNonGroupTest(vTestCode, vReOrderPeriod, patientId, userId, facilityId);
        } else {
            processGroupTest(vTestCode, patientId, userId, facilityId);
        }
    }*/

    /**
     * Processes a non-group test based on the re-order period.
     * If the re-order period is provided, it processes the test accordingly.
     * Otherwise, it updates the test date in the repository.
     *
     * @param vTestCode    The test code.
     * @param vReOrderPeriod The re-order period (nullable).
     * @param patientId    The ID of the patient.
     * @param userId       The ID of the user performing the operation.
     * @param facilityId   The facility ID.
     */
     void processNonGroupTest(String vTestCode, Integer vReOrderPeriod, String patientId, String userId,
                                     String facilityId, String workStationNumber) {
        if (vReOrderPeriod != null) {
            processReOrderPeriodTest(vTestCode, patientId, userId, facilityId, workStationNumber);
        } else {
            patientReorderTestRepository.updateTestDate(patientId, vTestCode, userId, new Date());
        }
    }

    /**
     * Processes a test with a re-order period.
     * If the test does not exist in the repository, it saves the patient reorder test.
     *
     * @param vTestCode  The test code.
     * @param patientId  The ID of the patient.
     * @param userId     The ID of the user performing the operation.
     * @param facilityId The facility ID.
     */
     void processReOrderPeriodTest(String vTestCode, String patientId, String userId, String facilityId, String workStationNumber) {
        String testExistsYn = checkPatientReOrderTest(patientId, vTestCode, null);
        if (YesOrNoValue.NO.getValue().equals(testExistsYn)) {
            savePatientReorderTest(vTestCode, patientId, userId, facilityId, workStationNumber);
        }
    }

    /**
     * Processes a group test by fetching test details and handling duplication checks.
     *
     * @param vTestCode  The test code.
     * @param patientId  The ID of the patient.
     * @param userId     The ID of the user performing the operation.
     * @param facilityId The facility ID.
     */
     void processGroupTest(String vTestCode, String patientId, String userId, String facilityId, String workStationNumber) {
        Map<String, Object> testDetails = testCodeRepository.findTestDetails(vTestCode);
        String lGTestCode = getTestCodeFromDetails(testDetails);
        Integer lChkForDuplBehindPeriod = getChkForDuplBehindPeriod(testDetails);

        if (lChkForDuplBehindPeriod != null) {
            processGroupTestWithPeriod(vTestCode, lGTestCode, patientId, userId, facilityId, workStationNumber);
        }

        processGroupTestDetails(vTestCode, lGTestCode, patientId, userId, facilityId, workStationNumber);
    }

    /**
     * Extracts the test code from the test details map.
     *
     * @param testDetails The map containing test details.
     * @return The test code if present, otherwise null.
     */
    String getTestCodeFromDetails(Map<String, Object> testDetails) {
        return testDetails.get("TEST_CODE") != null ? testDetails.get("TEST_CODE").toString() : null;
    }

    /**
     * Extracts the duplicate check period from the test details map.
     *
     * @param testDetails The map containing test details.
     * @return The duplicate check period if present, otherwise null.
     */
    Integer getChkForDuplBehindPeriod(Map<String, Object> testDetails) {
        return testDetails.get("chk_for_dupl_behind_period") != null ?
                Integer.parseInt(testDetails.get("chk_for_dupl_behind_period").toString()) : null;
    }

    /**
     * Processes a group test that has a defined duplicate check period.
     * If the test does not exist, it saves the patient reorder test; otherwise, it updates the test date.
     *
     * @param vTestCode  The test code.
     * @param lGTestCode The group test code.
     * @param patientId  The ID of the patient.
     * @param userId     The ID of the user performing the operation.
     * @param facilityId The facility ID.
     */
     void processGroupTestWithPeriod(String vTestCode, String lGTestCode, String patientId, String userId,
                                            String facilityId, String workStationNumber) {
        String testExistsYn = checkPatientReOrderTest(patientId, vTestCode, null);
        if (YesOrNoValue.NO.getValue().equals(testExistsYn)) {
            savePatientReorderTest(vTestCode, patientId, userId, facilityId, workStationNumber);
        } else {
            patientReorderTestRepository.updateTestDate(patientId, lGTestCode, userId, new Date());
        }
    }

    /**
     * Processes group test details by iterating through the associated test details.
     *
     * @param vTestCode  The test code.
     * @param lGTestCode The group test code.
     * @param patientId  The ID of the patient.
     * @param userId     The ID of the user performing the operation.
     * @param facilityId The facility ID.
     */
     void processGroupTestDetails(String vTestCode, String lGTestCode, String patientId, String userId,
                                         String facilityId, String workStationNumber) {
        List<GroupTestDetailsForUpdatePatientDTO> groupTestDetails = rlGroupTestDetailRepository.findTestDetails(vTestCode);
        for (GroupTestDetailsForUpdatePatientDTO groupTest : groupTestDetails) {
            if (groupTest.getChkForDuplBehindPeriod() != null) {
                processGroupTestDetail(groupTest, lGTestCode, patientId, userId, facilityId, workStationNumber);
            }
        }
    }

    /**
     * Processes an individual group test detail by checking if it exists and handling the test update accordingly.
     *
     * @param groupTest  The group test detail.
     * @param lGTestCode The group test code.
     * @param patientId  The ID of the patient.
     * @param userId     The ID of the user performing the operation.
     * @param facilityId The facility ID.
     */
     void processGroupTestDetail(GroupTestDetailsForUpdatePatientDTO groupTest, String lGTestCode,
                                        String patientId, String userId, String facilityId, String workStationNumber) {
        String testExistsYn = checkPatientReOrderTest(patientId, groupTest.getTestCode(), null);
        if (YesOrNoValue.NO.getValue().equals(testExistsYn)) {
            savePatientReorderTest(groupTest.getTestCode(), patientId, userId, facilityId, workStationNumber);
        } else {
            patientReorderTestRepository.updateTestDate(patientId, lGTestCode, userId, new Date());
        }
    }

    /**
     * Saves a patient reorder test record in the repository.
     *
     * @param testCode   The test code.
     * @param patientId  The ID of the patient.
     * @param userId     The ID of the user performing the operation.
     * @param facilityId The facility ID.
     */
     void savePatientReorderTest(String testCode, String patientId, String userId, String facilityId, String workStationNumber) {
        PatientReorderTest patientReorderTest = new PatientReorderTest();
        PatientReorderTestId id = new PatientReorderTestId();
        id.setPatientId(patientId);
        id.setTestCode(testCode);
        patientReorderTest.setId(id);
        patientReorderTest.setTestDate(new Date());
        patientReorderTest.setAddedById(userId);
        patientReorderTest.setAddedDate(new Date());
        patientReorderTest.setModifiedById(userId);
        patientReorderTest.setModifiedDate(new Date());
        patientReorderTest.setAddedAtWsNo(workStationNumber);
        patientReorderTest.setAddedFacilityId(facilityId);
        patientReorderTest.setModifiedAtWsNo(workStationNumber);
        patientReorderTest.setModifiedFacilityId(facilityId);
        patientReorderTestRepository.save(patientReorderTest);
    }

    /**
     * Procedure : CHECK_PATIENT_REORDER_TEST
     * Checks whether a test has been reordered for a given patient.
     *
     * <p>This method queries the repository to determine if the specified test has been reordered
     * for the given patient. If a record exists, it returns the corresponding value; otherwise,
     * it defaults to "NO".</p>
     *
     * @param vPid      The unique identifier of the patient.
     * @param vTest     The test code to check for reordering.
     * @param vExistsYn A variable to store the existence status of the test reorder (updated within the method).
     * @return Returns "Y" if the test has been reordered, otherwise returns "N".
     */
    String  checkPatientReOrderTest(String vPid, String vTest, String vExistsYn){
        vExistsYn = patientReorderTestRepository.checkIfExists(vPid, vTest);
        return vExistsYn != null ? vExistsYn : YesOrNoValue.NO.getValue();
    }

    /**
     * Procedure : GET_SEQ_PATIENT_MARKER_INFO
     * Retrieves patient marker information based on the given test code, marker status, and sequence number.
     *
     * <p>This method fetches a map containing key-value pairs of patient marker details
     * associated with the specified test code, marker status, and sequence number.</p>
     *
     * @param lTestCode       The test code identifying the specific test.
     * @return A map containing patient marker details, where keys represent field names and values hold corresponding data.
     */
    Map<String, Object> getSeqPatientMarkerInfo(String lTestCode){
        Optional<GetSeqPatientMarkerInfoDTO> testCodeDetails = testCodeRepository.findTestCodeDetailsForSeqPatient(lTestCode);
        String lPatientMarkerYn = null;
        Integer lSeqNo = null;
        if(testCodeDetails.isPresent()){
            GetSeqPatientMarkerInfoDTO value = testCodeDetails.get();
            lPatientMarkerYn = value.getPatientMarkerYn();
            lSeqNo = value.getSeqNo();
        }
        Map<String, Object> getSeqPatientMarkerInfoMap = new HashMap<>();
        getSeqPatientMarkerInfoMap.put("lPatientMarkerYn", lPatientMarkerYn);
        getSeqPatientMarkerInfoMap.put("lSeqNo", lSeqNo);
        return getSeqPatientMarkerInfoMap;
    }

    /**
     * Procedure : INSERT_MP_PATIENT_MARKERS
     * Inserts a patient marker into the system for the specified patient and test code.
     *
     * <p>This method associates a patient with a specific test marker within a given facility.
     * It ensures that the relevant patient marker data is recorded for tracking and reference purposes.</p>
     *
     * @param pId        The unique identifier of the patient.
     * @param tCode      The test code associated with the patient marker.
     * @param facilityId The ID of the facility where the test is conducted.
     */
    @Override
    public void insertMpPatientMarker(String pId, String tCode, String facilityId, String workStationNumber){
        int vCnt1 = rlPatientMarkersRepository.countPatientMarkersForNm(pId, tCode);
        if(vCnt1 == 0){
            RlPatientMarkers rlPatientMarkers = new RlPatientMarkers();
            RlPatientMarkersId id = new RlPatientMarkersId();
            id.setPatientId(pId);
            id.setTestCode(tCode);
            id.setResultTypeInd("NM");
            rlPatientMarkers.setId(id);
            rlPatientMarkers.setAddedById(facilityId);
            rlPatientMarkers.setModifiedById(facilityId);
            rlPatientMarkers.setAddedDate(new Date());
            rlPatientMarkers.setModifiedDate(new Date());
            rlPatientMarkers.setAddedAtWsNo(workStationNumber);
            rlPatientMarkers.setAddedFacilityId(facilityId);
            rlPatientMarkers.setModifiedAtWsNo(workStationNumber);
            rlPatientMarkers.setModifiedFacilityId(facilityId);
        }
        int vCnt2 = rlPatientMarkersRepository.countPatientMarkersForRc(pId, tCode);
        if(vCnt2 == 0){
            RlPatientMarkers rlPatientMarkers = new RlPatientMarkers();
            RlPatientMarkersId id = new RlPatientMarkersId();
            id.setPatientId(pId);
            id.setTestCode(tCode);
            id.setResultTypeInd("NM");
            rlPatientMarkers.setId(id);
            rlPatientMarkers.setAddedById(facilityId);
            rlPatientMarkers.setModifiedById(facilityId);
            rlPatientMarkers.setAddedDate(new Date());
            rlPatientMarkers.setModifiedDate(new Date());
            rlPatientMarkers.setAddedAtWsNo(workStationNumber);
            rlPatientMarkers.setAddedFacilityId(facilityId);
            rlPatientMarkers.setModifiedAtWsNo(workStationNumber);
            rlPatientMarkers.setModifiedFacilityId(facilityId);
        }
    }

    /**
     * Procedure : INSERT_INTO_TEST_RESULT
     * Inserts test result data into the system based on the provided registration request.
     *
     * <p>This method processes the test result details and inserts them into the system using
     * the provided specimen number, test code, cancellation status, parent test, and language ID.</p>
     *
     * @param registrationRequest The DTO containing registration-related details.
     * @param vTest               The test code identifying the specific test.
     * @param vCancelledYn        Indicates whether the test was canceled ("Y" for yes, "N" for no).
     * @param vParentTest         The parent test code if the test is part of a grouped test.
     */
    void insertIntoTestResult(SubmitRegistrationRequestDTO registrationRequest, String vTest, String vCancelledYn, String vParentTest) {
        TestCode testCode = testCodeRepository.findByTestCode(vTest);
        String lGroupTestYn = getGroupTestYn(testCode);
        String vSubSection = getSubSectionCode(vTest, registrationRequest.getSectionCode());
        String allowDuplicateTestInRgn = rlSectionCtlRepository.getAllowDuplicateTestInRegistered(registrationRequest.getOperatingFacilityId(), registrationRequest.getSectionCode());
        if (YesOrNoValue.YES.getValue().equals(lGroupTestYn)) {
            processGroupTest(registrationRequest, vTest, vCancelledYn, vParentTest, testCode, vSubSection, allowDuplicateTestInRgn);
        } else {
            processIndividualTest(registrationRequest, vTest, vCancelledYn, vParentTest, testCode, vSubSection, allowDuplicateTestInRgn);
        }
    }

    /**
     * Retrieves the "Group Test" indicator for a given test code.
     * If the value is null, it defaults to "NO".
     *
     * @param testCode The test code object containing the "Group Test" indicator.
     * @return The "Group Test" indicator (Yes/No).
     */
    String getGroupTestYn(TestCode testCode) {
        return testCode.getGroupTestYn() != null ? testCode.getGroupTestYn() : YesOrNoValue.NO.getValue();
    }

    /**
     * Retrieves the group test indicator for a given TestCode.
     *
     * @param testCode The test code object.
     * @return "YES" if the test is a group test, otherwise "NO".
     *
    private String getGroupTestYn(TestCode testCode) {
        return testCode.getGroupTestYn() != null ? testCode.getGroupTestYn() : YesOrNoValue.NO.getValue();
    }

    /**
     * Processes group tests by retrieving the list of group test codes
     * and handling each test individually.
     *
     * @param registrationRequest The registration request DTO.
     * @param vTest The test code.
     * @param vCancelledYn The cancellation indicator.
     * @param vParentTest The parent test code.
     * @param testCode The TestCode object.
     * @param vSubSection The subsection code.
     * @param allowDuplicateTestInRgn Indicates whether duplicate tests are allowed.
     */
    void processGroupTest(SubmitRegistrationRequestDTO registrationRequest, String vTest,
                          String vCancelledYn, String vParentTest, TestCode testCode, String vSubSection, String allowDuplicateTestInRgn) {
        List<ListOfTestCodeDTO> groupTests = testCodeRepository.findByGroupTestCode(vTest);
        for (ListOfTestCodeDTO tRec : groupTests) {
            processGroupTestRecord(registrationRequest, vTest, vCancelledYn, vParentTest, testCode, vSubSection,
                    allowDuplicateTestInRgn, tRec);
        }
    }


    /**
     * Processes an individual group test record.
     *
     * @param registrationRequest The registration request DTO.
     * @param vTest The test code.
     * @param vCancelledYn The cancellation indicator.
     * @param vParentTest The parent test code.
     * @param testCode The TestCode object.
     * @param vSubSection The subsection code.
     * @param allowDuplicateTestInRgn Indicates whether duplicate tests are allowed.
     * @param tRec The test record DTO.
     */
    void processGroupTestRecord(SubmitRegistrationRequestDTO registrationRequest, String vTest,
                                String vCancelledYn, String vParentTest, TestCode testCode, String vSubSection, String allowDuplicateTestInRgn,
                                ListOfTestCodeDTO tRec) {
        String vSubSectionInd = getSubSectionCode(tRec.getTestCode(), registrationRequest.getSectionCode());
        String lTestExistsYn = checkTestExists(allowDuplicateTestInRgn, vParentTest, vTest, tRec.getTestCode(), registrationRequest);

        if (YesOrNoValue.YES.getValue().equals(lTestExistsYn)) {
            saveGroupTestResult(registrationRequest, vTest, vCancelledYn, vSubSection, vSubSectionInd,
                    testCode, tRec);
        }
    }

    /**
     * Checks whether a test already exists.
     *
     * @param allowDuplicateTestInRgn Indicates if duplicate tests are allowed.
     * @param vParentTest The parent test code.
     * @param vTest The test code.
     * @param testCode The test code to check.
     * @return "YES" if the test exists, otherwise "NO".
     */
    String checkTestExists(String allowDuplicateTestInRgn, String vParentTest, String vTest, String testCode, SubmitRegistrationRequestDTO registrationRequest) {
        if (YesOrNoValue.YES.getValue().equals(allowDuplicateTestInRgn)) {
            return checkTestsInRg("REFLEX_INDV", YesOrNoValue.NO.getValue(), vParentTest, vTest, testCode, registrationRequest);
        }
        return YesOrNoValue.YES.getValue();
    }

    /**
     * Saves the result for a group test.
     *
     * @param registrationRequest The registration request DTO.
     * @param vTest The test code.
     * @param vCancelledYn The cancellation indicator.
     * @param vSubSection The subsection code.
     * @param vSubSectionInd The subsection indicator.
     * @param testCode The TestCode object.
     * @param tRec The test record DTO.
     */
    void saveGroupTestResult(SubmitRegistrationRequestDTO registrationRequest, String vTest,
                             String vCancelledYn, String vSubSection, String vSubSectionInd, TestCode testCode, ListOfTestCodeDTO tRec) {
        saveRlTestResult(tRec, vTest, testCode.getSeqNo(), vCancelledYn, vSubSection, vSubSectionInd,
                registrationRequest);
        Long specimenNoValue = null;
        try {
            specimenNoValue = registrationRequest.getSpecimenNo() != null
                    ? Long.parseLong(registrationRequest.getSpecimenNo())
                    : null;
        } catch (NumberFormatException e) {
            log.error("Invalid specimen number format: {}", registrationRequest.getSpecimenNo(), e);
            // Consider throwing a custom exception or handling the error appropriately
            throw new IllegalArgumentException("Invalid specimen number format", e);
        }
        updateProcedureCoding(registrationRequest.getPatientId(), specimenNoValue, tRec.getTestCode(),
                registrationRequest.getOperatingFacilityId(), "R", YesOrNoValue.NO.getValue());
        if (YesOrNoValue.YES.getValue().equals(tRec.getPatientMarkerYn())) {
            insertMpPatientMarker(registrationRequest.getPatientId(), tRec.getTestCode(),
                    registrationRequest.getOperatingFacilityId(), registrationRequest.getWorkStationNo());
        }
        rlInsertPromptResultText(registrationRequest, vTest, tRec.getTestCode());

        if (YesOrNoValue.YES.getValue().equals(tRec.getSnomedYn())) {
            rlInsertSnomedLocal(registrationRequest, vTest, tRec.getTestCode(), "RL_SPEC_REG");
        }
    }

    /**
     * Processes an individual test.
     *
     * @param registrationRequest The registration request DTO.
     * @param vTest The test code.
     * @param vCancelledYn The cancellation indicator.
     * @param vParentTest The parent test code.
     * @param testCode The TestCode object.
     * @param vSubSection The subsection code.
     * @param allowDuplicateTestInRgn Indicates if duplicate tests are allowed.
     */
    void processIndividualTest(SubmitRegistrationRequestDTO registrationRequest, String vTest,
                               String vCancelledYn, String vParentTest, TestCode testCode, String vSubSection, String allowDuplicateTestInRgn) {
        String lTestExistsYn = checkTestExists(allowDuplicateTestInRgn, vParentTest, vTest, vTest, registrationRequest);

        if (YesOrNoValue.YES.getValue().equals(lTestExistsYn)) {
            saveIndividualTestResult(registrationRequest, registrationRequest.getSpecimenNo(), vTest, vCancelledYn, vSubSection, testCode);
        }
    }

    /**
     * Saves the result for an individual test.
     *
     * @param registrationRequest The registration request DTO.
     * @param vSpecimenNo The specimen number.
     * @param vTest The test code.
     * @param vCancelledYn The cancellation indicator.
     * @param vSubSection The subsection code.
     * @param testCode The TestCode object.
     */
    void saveIndividualTestResult(SubmitRegistrationRequestDTO registrationRequest, String vSpecimenNo, String vTest,
                                  String vCancelledYn, String vSubSection, TestCode testCode) {
        if (YesOrNoValue.YES.getValue().equals(testCode.getPatientMarkerYn())) {
            insertMpPatientMarker(registrationRequest.getPatientId(), vTest, registrationRequest.getOperatingFacilityId(), registrationRequest.getWorkStationNo());
        }
        saveRlTestResult(vTest, vSpecimenNo, testCode.getSeqNo(), vCancelledYn, vSubSection, registrationRequest);
        try {
            updateProcedureCoding(registrationRequest.getPatientId(), Long.parseLong(vSpecimenNo), vTest, registrationRequest.getOperatingFacilityId(), Variables.VAR_R, YesOrNoValue.NO.getValue());
        } catch (NumberFormatException e) {
            log.error("Invalid specimen number format: {}", vSpecimenNo, e);
            // Consider throwing a custom exception or handling the error appropriately
            throw new IllegalArgumentException("Invalid specimen number format", e);
        }
        rlInsertPromptResultText(registrationRequest, vTest, vTest);
        if (YesOrNoValue.YES.getValue().equals(testCode.getSnomedYn())) {
            rlInsertSnomedLocal(registrationRequest, vTest, vTest, "RL_SPEC_REG");
        }
    }

    /**
     * Saves the RL test result for a given test.
     *
     * @param tRec                The test record containing test details.
     * @param vTest               The test code.
     * @param vSeq                The sequence number of the test.
     * @param vCancelledYn        Indicates whether the test is canceled (Y/N).
     * @param vSubSection         The subsection code of the test.
     * @param vSubSectionInd      The subsection indicator.
     * @param registrationRequest The registration request containing patient and specimen details.
     */
    void saveRlTestResult(
            ListOfTestCodeDTO tRec, String vTest, int vSeq, String vCancelledYn, String vSubSection,
            String vSubSectionInd, SubmitRegistrationRequestDTO registrationRequest) {

        Map<String, String> fetchTestCommentsMap = fetchTestComments(tRec.getTestCode(), registrationRequest.getSectionCode());
        String code1 = fetchTestCommentsMap.get("CD1");
        String code2 = fetchTestCommentsMap.get("CD2");
        String code3 = fetchTestCommentsMap.get("CD3");
        String code4 = fetchTestCommentsMap.get("CD4");
        String comm1 = fetchTestCommentsMap.get("CM1");
        String comm2 = fetchTestCommentsMap.get("CM2");
        String comm3 = fetchTestCommentsMap.get("CM3");
        String comm4 = fetchTestCommentsMap.get("CM4");
        TestCodesDTO value = Optional.ofNullable(registrationRequest.getTestCode())
                .stream()
                .flatMap(Collection::stream)
                .filter(t -> Objects.equals(vTest, t.getTestCode()))
                .findFirst()
                .orElse(null);
        RlTestResult testResult = new RlTestResult();
        RlTestResultId id = new RlTestResultId();
        id.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
        id.setSpecimenNo(registrationRequest.getSpecimenNo() != null ? Long.valueOf(registrationRequest.getSpecimenNo()) : null);
        id.setPatientId(registrationRequest.getPatientId());
        id.setTestCode(vTest);
        id.setGroupTestCode(vTest);
        if(value != null) {
            testResult.setNumericPrefix(value.getNumericPrefix());
            testResult.setNumericResult(value.getNumericResult());
        }
        testResult.setId(id);
        testResult.setSectionCode(registrationRequest.getSectionCode());
        testResult.setGroupSeqNo((long) vSeq);
        testResult.setTestSeqNo((long) vSeq);
        testResult.setAddedById(registrationRequest.getOperatingFacilityId());
        testResult.setModifiedById(registrationRequest.getOperatingFacilityId());
        testResult.setAddedDate(new Date());
        testResult.setModifiedDate(new Date());
        testResult.setStatus(null);
        testResult.setResultCommentCode1(code1);
        testResult.setResultCommentDesc1(comm1);
        testResult.setResultCommentCode2(code2);
        testResult.setResultCommentDesc2(comm2);
        testResult.setResultCommentCode3(code3);
        testResult.setResultCommentDesc3(comm3);
        testResult.setResultCommentCode4(code4);
        testResult.setResultCommentDesc4(comm4);
        testResult.setCancelled(vCancelledYn);
        testResult.setAddedAtWsNo(registrationRequest.getWorkStationNo());
        testResult.setAddedFacilityId(registrationRequest.getOperatingFacilityId());
        testResult.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
        testResult.setModifiedFacilityId(registrationRequest.getOperatingFacilityId());
        testResult.setDonorSpecimen(YesOrNoValue.NO.getValue());
        testResult.setSubSectionCode(vSubSection);
        testResult.setSubSectionCodeInd(vSubSectionInd);
        rlTestResultRepository.save(testResult);
    }

    /**
     * Saves the RL test result for a given test using a specimen number.
     *
     * @param vTest               The test code.
     * @param vSpecimenNo         The specimen number associated with the test.
     * @param vSeq                The sequence number of the test.
     * @param vCancelledYn        Indicates whether the test is canceled (Y/N).
     * @param vSubSection         The subsection code of the test.
     * @param registrationRequest The registration request containing patient and specimen details.
     */
    void saveRlTestResult(String vTest, String vSpecimenNo, int vSeq, String vCancelledYn, String vSubSection, SubmitRegistrationRequestDTO registrationRequest) {
        Map<String, String> fetchTestCommentsMap = fetchTestComments(vTest, registrationRequest.getSectionCode());
        String code1 = fetchTestCommentsMap.get("CD1");
        String code2 = fetchTestCommentsMap.get("CD2");
        String code3 = fetchTestCommentsMap.get("CD3");
        String code4 = fetchTestCommentsMap.get("CD4");
        String comm1 = fetchTestCommentsMap.get("CM1");
        String comm2 = fetchTestCommentsMap.get("CM2");
        String comm3 = fetchTestCommentsMap.get("CM3");
        String comm4 = fetchTestCommentsMap.get("CM4");
        TestCodesDTO value = Optional.ofNullable(registrationRequest.getTestCode())
                .stream()
                .flatMap(Collection::stream)
                .filter(t -> Objects.equals(vTest, t.getTestCode()))
                .findFirst()
                .orElse(null);
        RlTestResult testResult = new RlTestResult();
        RlTestResultId id = new RlTestResultId();
        id.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
        id.setSpecimenNo(Long.valueOf(vSpecimenNo));
        id.setPatientId(registrationRequest.getPatientId());
        id.setTestCode(vTest);
        id.setGroupTestCode(vTest);
        if(value != null) {
            testResult.setNumericPrefix(value.getNumericPrefix());
            testResult.setNumericResult(value.getNumericResult());
        }
        testResult.setId(id);
        testResult.setSectionCode(registrationRequest.getSectionCode());
        testResult.setGroupSeqNo((long) vSeq);
        testResult.setTestSeqNo((long) vSeq);
        testResult.setAddedById(registrationRequest.getUser());
        testResult.setModifiedById(registrationRequest.getOperatingFacilityId());
        testResult.setAddedDate(new Date());
        testResult.setModifiedDate(new Date());
        testResult.setStatus(null);
        testResult.setResultCommentCode1(code1);
        testResult.setResultCommentDesc1(comm1);
        testResult.setResultCommentCode2(code2);
        testResult.setResultCommentDesc2(comm2);
        testResult.setResultCommentCode3(code3);
        testResult.setResultCommentDesc3(comm3);
        testResult.setResultCommentCode4(code4);
        testResult.setResultCommentDesc4(comm4);
        testResult.setCancelled(vCancelledYn);
        testResult.setAddedAtWsNo(registrationRequest.getWorkStationNo());
        testResult.setAddedFacilityId(registrationRequest.getOperatingFacilityId());
        testResult.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
        testResult.setModifiedFacilityId(registrationRequest.getOperatingFacilityId());
        testResult.setDonorSpecimen(YesOrNoValue.NO.getValue());
        testResult.setSubSectionCode(vSubSection);
        testResult.setSubSectionCodeInd(vSubSection);
        rlTestResultRepository.save(testResult);
    }

    /**
     * Procedure : GET_SUB_SECTION_CODE
     * Retrieves the subsection code for a given test code and section code.
     *
     * <p>This method queries the repository to find the subsection code associated
     * with the provided test code and section code. If no matching record is found,
     * it returns {@code null}.</p>
     *
     * @param testCode    The test code identifying the specific test.
     * @param sectionCode The section code categorizing the test.
     * @return The corresponding subsection code if found, otherwise {@code null}.
     */
    String getSubSectionCode(String testCode, String sectionCode){
        return testCodeRepository.findSubSectionCodeByTestCodeAndSectionCode(testCode, sectionCode)
                .orElse(null);
    }

    /**
     * Procedure : FETCH_TEST_COMMENTS
     * Fetches test comments based on the given test code and section code.
     *
     * <p>This method retrieves a map of test comments where the key represents a specific
     * identifier, and the value contains the corresponding comment. The comments provide
     * additional information or guidance related to the test.</p>
     *
     * @param testCode    The test code identifying the specific test.
     * @param sectionCode The section code categorizing the test.
     * @return A map where keys represent comment identifiers and values contain the corresponding comments.
     */
    @Override
    public Map<String, String> fetchTestComments(String testCode, String sectionCode) {
        Map<String, String> fetchTestCommentsMap = new HashMap<>();
        String cd1 = null;
        String cd2 = null;
        String cd3 = null;
        String cd4 = null;
        String cm1 = null;
        String cm2 = null;
        String cm3 = null;
        String cm4 = null;
        List<FetchTestCommentsDto> fetchTestComments = allowableCommentCodeRepository.fetchTestComments(testCode, sectionCode);
        int i = 0;
        while(i < fetchTestComments.size()){
            FetchTestCommentsDto fetchTestCommentsDto = fetchTestComments.get(i);
            if(i == 0){
                cd1 = fetchTestCommentsDto.getAllowableCommentCode();
                cm1 = fetchTestCommentsDto.getResultComment();
            }
            if(i == 1){
                cd2 = fetchTestCommentsDto.getAllowableCommentCode();
                cm2 = fetchTestCommentsDto.getResultComment();
            }
            if(i == 2){
                cd3 = fetchTestCommentsDto.getAllowableCommentCode();
                cm3 = fetchTestCommentsDto.getResultComment();
            }
            if(i == 3){
                cd4 = fetchTestCommentsDto.getAllowableCommentCode();
                cm4 = fetchTestCommentsDto.getResultComment();
            }
            i++;
        }
        fetchTestCommentsMap.put("CD1", cd1);
        fetchTestCommentsMap.put("CD2", cd2);
        fetchTestCommentsMap.put("CD3", cd3);
        fetchTestCommentsMap.put("CD4", cd4);
        fetchTestCommentsMap.put("CM1", cm1);
        fetchTestCommentsMap.put("CM2", cm2);
        fetchTestCommentsMap.put("CM3", cm3);
        fetchTestCommentsMap.put("CM4", cm4);
        return fetchTestCommentsMap;
    }

    /**
     * Procedure : Get_Snomed_Marker_Code
     * Retrieves the marker code associated with the given SNOMED code.
     *
     * @param snomedCode The SNOMED code for which the marker code is to be retrieved.
     * @return The marker code associated with the given SNOMED code.
     */
    private String getMarkerCode(String snomedCode) {
        return rlSnomedCodeRepository.findSnomedMarkerCodeBySnomedCode(snomedCode);
    }

    /**
     * Procedure : Get_Text_Block_YN
     * Function to retrieve the Text Block YN (Yes/No) value for a given test code.
     * If no record is found, it returns a default value of "NO".
     */
    TextBlockYnDto getTextBlockYn(String iTestCode) {
        TextBlockYnDto textBlockYnByTestCode = testCodeRepository.findTextBlockYnByTestCode(iTestCode);
        return Objects.requireNonNullElseGet(textBlockYnByTestCode, () -> new TextBlockYnDto(YesOrNoValue.NO.getValue(), null));
    }

    /**
     * Procedure : rlInsertPromptResultText
     * Inserts a prompt result text for a given patient and specimen.
     *
     * <p>This method processes and stores prompt result text information based on the provided
     * facility ID, specimen number, patient ID, section code, group test code, and test code.
     * The additional data required for the insertion is obtained from the {@code registrationRequest}
     * DTO.</p>
     *
     * @param groupTestCode       The group test code associated with the test.
     * @param testCode            The test code identifying the specific test.
     * @param registrationRequest The DTO containing additional registration-related details.
     */
    @Override
    public void rlInsertPromptResultText(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode, String testCode) {
        TextBlockYnDto testBlock = getTextBlockYn(testCode);
        String lvTextBlockYn = testBlock.getTextBlockYn();
        String lvSnomedYn = testBlock.getSnomedYn();

        if (!YesOrNoValue.NO.getValue().equals(lvTextBlockYn)) {
            processResultTextRecords(registrationRequest, groupTestCode, testCode, lvSnomedYn);
        }
    }

    /**
     * Processes result text records for a given test by fetching details and processing each record.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @param lvSnomedYn Indicates whether Snomed codes should be processed.
     */
    void processResultTextRecords(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode,
                                  String testCode, String lvSnomedYn) {
        List<CRsTxtDTO> cRsTxtDTOList = rlResultTextCodeRepository.fetchResultTextDetails(testCode,
                registrationRequest.getSectionCode());

        for (CRsTxtDTO iRec : cRsTxtDTOList) {
            processResultTextRecord(registrationRequest, groupTestCode, testCode, lvSnomedYn, iRec);
        }
    }

    /**
     * Processes a single result text record, checking for duplicates before saving and handling Snomed codes if needed.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @param lvSnomedYn Indicates whether Snomed codes should be processed.
     * @param iRec The result text record to process.
     */
    void processResultTextRecord(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode,
                                 String testCode, String lvSnomedYn, CRsTxtDTO iRec) {
        String lvDuplicateExistsYn = checkDuplicateResultText(registrationRequest, groupTestCode, testCode, iRec);
        int lnNextSerialNo = getNextSerialNo(registrationRequest, groupTestCode, testCode);

        if (!YesOrNoValue.YES.getValue().equals(lvDuplicateExistsYn)) {
            saveRlResultText(iRec, registrationRequest, groupTestCode, testCode, lnNextSerialNo);
        }

        if (!YesOrNoValue.NO.getValue().equals(lvSnomedYn)) {
            processSnomedCodes(registrationRequest, groupTestCode, testCode, iRec.getResultTextCode(), lnNextSerialNo);
        }
    }

    /**
     * Checks if a given result text record already exists in the database.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @param iRec The result text record to check.
     * @return {@code "YES"} if a duplicate exists, otherwise {@code "NO"}.
     */
    String checkDuplicateResultText(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode,
                                    String testCode, CRsTxtDTO iRec) {
        List<CSpecRsTxtDTO> cSpecRsTxtDTOList = rlResultTextRepository.findResultTextByFilters(
                registrationRequest.getPatientId(), registrationRequest.getSpecimenNo(),
                registrationRequest.getOperatingFacilityId(), groupTestCode, testCode);

        for (CSpecRsTxtDTO iSpecRec : cSpecRsTxtDTOList) {
            if(iSpecRec.getResultTextCode()!=null) {
                if (iSpecRec.getResultTextCode().equals(iRec.getResultTextCode())) {
                    return YesOrNoValue.YES.getValue();
                }
            }
        }
        return YesOrNoValue.NO.getValue();
    }

    /**
     * Determines the next available serial number for a result text record.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @return The next available serial number.
     */
    int getNextSerialNo(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode, String testCode) {
        List<CSpecRsTxtDTO> cSpecRsTxtDTOList = rlResultTextRepository.findResultTextByFilters(
                registrationRequest.getPatientId(), registrationRequest.getSpecimenNo(),
                registrationRequest.getOperatingFacilityId(), groupTestCode, testCode);

        int maxSerialNo = 0;
        for (CSpecRsTxtDTO iSpecRec : cSpecRsTxtDTOList) {
            maxSerialNo = Math.max(maxSerialNo, Math.toIntExact(iSpecRec.getSerialNo()));
        }
        return maxSerialNo + 1;
    }

    /**
     * Processes Snomed codes associated with a result text record.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @param resultTextCode The result text code associated with Snomed codes.
     * @param lnNextSerialNo The serial number for the current record.
     */
    void processSnomedCodes(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode,
                            String testCode, String resultTextCode, int lnNextSerialNo) {
        List<CSnomedPairDTO> cSnomedPairDTOList = rlTextSnomedPairRepository.findSnomedCodesByResultTextCodeAndSectionCode(
                resultTextCode, registrationRequest.getSectionCode());

        for (CSnomedPairDTO iSnomedPairRec : cSnomedPairDTOList) {
            processSnomedPair(registrationRequest, groupTestCode, testCode, iSnomedPairRec, lnNextSerialNo);
        }
    }

    /**
     * Processes a single Snomed pair record, checking for duplicates before saving.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @param iSnomedPairRec The Snomed pair record to process.
     * @param lnNextSerialNo The serial number for the current record.
     */
    void processSnomedPair(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode,
                           String testCode, CSnomedPairDTO iSnomedPairRec, int lnNextSerialNo) {
        String lvDuplicateExistsYn = checkDuplicateSnomed(registrationRequest, groupTestCode, testCode, iSnomedPairRec);
        if (!YesOrNoValue.YES.getValue().equals(lvDuplicateExistsYn)) {
            saveRLResultSnomed(iSnomedPairRec, registrationRequest, groupTestCode, testCode, lnNextSerialNo);
        }
    }


    /**
     * Checks if the given Snomed pair already exists in the database for a specific patient, specimen,
     * and test codes. The method queries existing Snomed records and compares them using the
     * {@code isSnomedPairMatch} method.
     *
     * @param registrationRequest The registration request containing patient and specimen details.
     * @param groupTestCode The code of the group test.
     * @param testCode The code of the specific test.
     * @param iSnomedPairRec The Snomed pair record to check for duplication.
     * @return {@code "YES"} if a duplicate Snomed pair exists, otherwise {@code "NO"}.
     */
    private String checkDuplicateSnomed(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode,
                                        String testCode, CSnomedPairDTO iSnomedPairRec) {
        List<CSpecSnomedrsDTO> cSpecSnomedrsDTOList = rlResultSnomedRepository.findResultSnomedByFilters(
                registrationRequest.getPatientId(), registrationRequest.getSpecimenNo(),
                registrationRequest.getOperatingFacilityId(), groupTestCode, testCode);

        for (CSpecSnomedrsDTO iSpecSnomedrs : cSpecSnomedrsDTOList) {
            if (isSnomedPairMatch(iSpecSnomedrs, iSnomedPairRec)) {
                return YesOrNoValue.YES.getValue();
            }
        }
        return YesOrNoValue.NO.getValue();
    }

    /**
     * Checks if the given Snomed pair matches the provided specimen Snomed record.
     * The match is considered valid if the Snomed codes are present in either order.
     *
     * @param iSpecSnomedrs The specimen Snomed record containing Snomed codes.
     * @param iSnomedPairRec The Snomed pair record to be matched against the specimen record.
     * @return {@code true} if the Snomed codes match in any order, otherwise {@code false}.
     */
    private boolean isSnomedPairMatch(CSpecSnomedrsDTO iSpecSnomedrs, CSnomedPairDTO iSnomedPairRec) {
        return (iSpecSnomedrs.getSnomedCode().equals(iSnomedPairRec.getSnomedCode1())
                && iSpecSnomedrs.getSnomedCode2().equals(iSnomedPairRec.getSnomedCode2()))
                || (iSpecSnomedrs.getSnomedCode().equals(iSnomedPairRec.getSnomedCode2())
                && iSpecSnomedrs.getSnomedCode2().equals(iSnomedPairRec.getSnomedCode1()));
    }

    /**
     * Saves result text details into the RLResultText repository.
     * This method creates an RLResultText entity with patient, specimen, and test details,
     * along with diagnostic and cancer registry information, and persists it in the database.
     *
     * @param iRec               The result text record containing the result text and related attributes.
     * @param registrationRequest The registration request containing patient, facility, and test details.
     * @param groupTestCode      The test code associated with the group test.
     * @param testCode           The specific test code for which result text is being saved.
     * @param lnNextSerialNo     The serial number assigned to the result text entry.
     */
    void saveRlResultText(CRsTxtDTO iRec, SubmitRegistrationRequestDTO registrationRequest, String groupTestCode, String testCode, int lnNextSerialNo) {
        RlResultText rlResultText = new RlResultText();
        rlResultText.setOperatingFacilityId(registrationRequest.getOperatingFacilityId());
        rlResultText.setSpecimenNo(registrationRequest.getSpecimenNo() != null ? Long.valueOf(registrationRequest.getSpecimenNo()) : null);
        rlResultText.setPatientId(registrationRequest.getPatientId());
        rlResultText.setGroupTestCode(groupTestCode);
        rlResultText.setTestCode(testCode);
        rlResultText.setModifiedFacilityId(registrationRequest.getOperatingFacilityId());
        rlResultText.setResultTextCode(iRec.getResultTextCode());
        rlResultText.setResultText(iRec.getResultText());
        rlResultText.setHideTextYn(null);
        rlResultText.setUserMarkerCode(null);
        rlResultText.setCancerRegisterYn(iRec.getCancerRegisterYn());
        rlResultText.setDiagnosisYn(iRec.getDiagnosisYn());
        rlResultText.setSerialNo((long) lnNextSerialNo);
        rlResultText.setAddedById(registrationRequest.getUser());
        rlResultText.setModifiedById(registrationRequest.getUser());
        rlResultText.setAddedDate(new Date());
        rlResultText.setModifiedDate(new Date());
        rlResultText.setAddedAtWsNo(registrationRequest.getWorkStationNo());
        rlResultText.setAddedFacilityId(registrationRequest.getAddedFacilityId());
        rlResultText.setModifiedAtWsNo(registrationRequest.getWorkStationNo());
        rlResultTextRepository.save(rlResultText);
    }

    /**
     * Saves SNOMED result details into the RLResultSnomed repository.
     * This method populates an RLResultSnomed entity with SNOMED codes, marker codes, patient and test details,
     * and persists the record in the database.
     *
     * @param iSnomedPairRec        The SNOMED pair containing two SNOMED codes.
     * @param registrationRequestDTO The registration request containing patient, facility, and test details.
     * @param groupTestCode         The test code associated with the group test.
     * @param testCode              The specific test code for which SNOMED results are being saved.
     * @param lnNextSerialNo        The serial number assigned to the SNOMED result entry.
     */
    private void saveRLResultSnomed(CSnomedPairDTO iSnomedPairRec, SubmitRegistrationRequestDTO registrationRequestDTO, String groupTestCode, String testCode, int lnNextSerialNo) {
        String lvSnomedMarkerCode1 = getMarkerCode(iSnomedPairRec.getSnomedCode1());
        String lvSnomedMarkerCode2 = getMarkerCode(iSnomedPairRec.getSnomedCode2());
        RLResultSnomed rlResultSnomed = new RLResultSnomed();
        rlResultSnomed.setOperatingFacilityId(registrationRequestDTO.getOperatingFacilityId());
        rlResultSnomed.setSpecimenNo(registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null);
        rlResultSnomed.setPatientId(registrationRequestDTO.getPatientId());
        rlResultSnomed.setGroupTestCode(groupTestCode);
        rlResultSnomed.setTestCode(testCode);
        rlResultSnomed.setSnomedCode(iSnomedPairRec.getSnomedCode1());
        rlResultSnomed.setSnomedMarkerCode1(lvSnomedMarkerCode1);
        rlResultSnomed.setSnomedCode2(iSnomedPairRec.getSnomedCode2());
        rlResultSnomed.setSnomedMarkerCode2(lvSnomedMarkerCode2);
        rlResultSnomed.setSerialNo(lnNextSerialNo);
        rlResultSnomed.setAddedById(registrationRequestDTO.getUser());
        rlResultSnomed.setModifiedById(registrationRequestDTO.getUser());
        rlResultSnomed.setAddedDate(new Date());
        rlResultSnomed.setModifiedDate(new Date());
        rlResultSnomed.setAddedAtWsNo(registrationRequestDTO.getWorkStationNo());
        rlResultSnomed.setAddedFacilityId(registrationRequestDTO.getAddedFacilityId());
        rlResultSnomed.setModifiedAtWsNo(registrationRequestDTO.getWorkStationNo());
        rlResultSnomed.setModifiedFacilityId(registrationRequestDTO.getModifiedFacilityId());
        rlResultSnomedRepository.save(rlResultSnomed);
    }

    /**
     * Procedure : RL_INSERT_SNOMED_LOCAL
     * Inserts a SNOMED record for a given patient and specimen if no existing record is found.
     *
     * <p>This method first checks whether a SNOMED record already exists for the given patient,
     * specimen, group test code, test code, and facility. If no record is found, it retrieves
     * the maximum serial number associated with the patient and specimen and increments it
     * to determine the new serial number. Then, it calls {@code rlInsertSnomed} to insert
     * the SNOMED record.</p>
     *
     * @param groupTestCode  The group test code.
     * @param testCode       The test code for the SNOMED mapping.
     * @param functionId     The function identifier, used to determine the retrieval logic.
     */
    @Override
    public void rlInsertSnomedLocal(SubmitRegistrationRequestDTO registrationRequestDTO, String groupTestCode,
                                    String testCode, String functionId) {
        long snomedCount = rlResultSnomedRepository.countByPatientIdAndSpecimenNoAndGroupTestCodeAndTestCodeAndOperatingFacilityId(
                registrationRequestDTO.getPatientId(), registrationRequestDTO.getSpecimenNo(), groupTestCode, testCode, registrationRequestDTO.getOperatingFacilityId());

        if (snomedCount == 0) {
            Integer snomedSerialNo = rlResultSnomedRepository.findMaxSerialNoByPatientIdAndSpecimenNoAndGroupTestCodeAndTestCodeAndOperatingFacilityId(
                    registrationRequestDTO.getPatientId(), registrationRequestDTO.getSpecimenNo(), groupTestCode, testCode, registrationRequestDTO.getOperatingFacilityId()
            ).orElse(0) + 1;

            rlInsertSnomed(registrationRequestDTO, groupTestCode, testCode, snomedSerialNo, null, functionId);
        }
    }

    /**
     * Procedure : RL_INSERT_SNOMED
     * Inserts SNOMED codes based on specimen details and test configuration.
     *
     * <p>This method retrieves SNOMED codes and markers based on the provided specimen details, test codes,
     * and function identifier. It then inserts the SNOMED code into the database if applicable.</p>
     *
     * <p>If the function ID is "RL_HISTO_SAMPLE_DETAILS", the method retrieves a tissue description code
     * and fetches the corresponding SNOMED code and marker. Based on the test code's configuration,
     * it determines whether the test is a group test and inserts the SNOMED code accordingly.</p>
     *
     * <p>For other function IDs, it retrieves all tissue description codes associated with the specimen
     * and inserts SNOMED codes for each.</p>
     *
     * @param groupTestCode       The group test code, if applicable.
     * @param testCode            The test code for the SNOMED mapping.
     * @param serialNo            The serial number of the test.
     * @param sampleId            The sample ID associated with the test.
     * @param functionId          The function identifier, used to determine the retrieval logic.
     */
    void rlInsertSnomed(SubmitRegistrationRequestDTO registrationRequestDTO,
                        String groupTestCode, String testCode,
                        Integer serialNo, String sampleId, String functionId) {
        if (Variables.VAR_RL_HISTO_SAMPLE_DETAILS.equals(functionId)) {
            handleHistoSampleDetails(registrationRequestDTO, groupTestCode, testCode, serialNo, sampleId);
        } else {
            handleNonHistoSampleDetails(registrationRequestDTO, groupTestCode, serialNo);
        }
    }

    /**
     * Handles the retrieval and processing of histological sample details.
     * This method fetches the tissue description code for a given specimen, facility, test code, and sample ID.
     * If applicable, it retrieves the corresponding SNOMED code and marker, then either processes group tests
     * or inserts the SNOMED data based on the test configuration.
     *
     * @param registrationRequestDTO The registration request containing specimen and facility details.
     * @param groupTestCode          The test code associated with the group test.
     * @param testCode               The specific test code to check for group test and SNOMED mapping.
     * @param serialNo               The serial number associated with the sample.
     * @param sampleId               The identifier of the sample being processed.
     */
    void handleHistoSampleDetails(SubmitRegistrationRequestDTO registrationRequestDTO,
                                  String groupTestCode, String testCode,
                                  Integer serialNo, String sampleId) {
        String vSnomedCode = null;
        String vSnomedMarker = null;

        String tissueDescCode = sampleDetailsRepository.findTissueDescCodeBySpecimenNoAndFacilityIdAndTestCodeAndSampleId(
                registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getOperatingFacilityId(), groupTestCode, sampleId);

        if (tissueDescCode != null) {
            vSnomedCode = tissueDescTypeRepository.findSnomedCodeByTissueDescCode(tissueDescCode);
            if (vSnomedCode != null) {
                vSnomedMarker = rlSnomedCodeRepository.findSnomedMarkerCodeBySnomedCode(vSnomedCode);
            }
        }

        TestCode testCodeInfo = testCodeRepository.findByTestCode(testCode);
        String groupTestYn = testCodeInfo.getGroupTestYn();
        String snomedYn = testCodeInfo.getSnomedYn();

        if (YesOrNoValue.YES.getValue().equals(groupTestYn)) {
            processGroupTests(registrationRequestDTO, groupTestCode, serialNo, vSnomedCode, vSnomedMarker);
        } else if (YesOrNoValue.YES.getValue().equals(snomedYn)) {
            insertSnomed(vSnomedCode, vSnomedMarker, groupTestCode, registrationRequestDTO, groupTestCode, serialNo);
        }
    }

    /**
     * Processes group tests by retrieving associated test codes and checking if they require SNOMED mapping.
     * If the test is marked for SNOMED, it inserts the corresponding SNOMED code and marker.
     *
     * @param registrationRequestDTO The registration request containing specimen and facility details.
     * @param groupTestCode          The test code associated with the group test.
     * @param serialNo               The serial number associated with the sample.
     * @param vSnomedCode            The SNOMED code to be inserted if applicable.
     * @param vSnomedMarker          The SNOMED marker code to be inserted if applicable.
     */
    private void processGroupTests(SubmitRegistrationRequestDTO registrationRequestDTO,
                                   String groupTestCode, Integer serialNo,
                                   String vSnomedCode, String vSnomedMarker) {
        List<String> groupTestCodes = rlGroupTestDetailRepository.findTestCodesByGroupTestCode(groupTestCode);
        for (String groupTest : groupTestCodes) {
            TestCode groupTestInfo = testCodeRepository.findByTestCode(groupTest);
            if (YesOrNoValue.YES.getValue().equals(groupTestInfo.getSnomedYn())) {
                insertSnomed(vSnomedCode, vSnomedMarker, groupTestCode, registrationRequestDTO, groupTestCode, serialNo);
            }
        }
    }

    /**
     * Handles the retrieval and processing of non-histological sample details.
     * This method fetches tissue description codes based on specimen number, facility ID, and test code,
     * then retrieves the corresponding SNOMED code and marker code before inserting the data.
     *
     * @param registrationRequestDTO The registration request containing specimen and facility details.
     * @param groupTestCode          The test code used to filter tissue description codes.
     * @param serialNo               The serial number associated with the sample.
     */
    void handleNonHistoSampleDetails(SubmitRegistrationRequestDTO registrationRequestDTO,
                                     String groupTestCode, Integer serialNo) {
        List<String> tissueDescCodes = sampleDetailsRepository.findTissueDescCodesBySpecimenNoAndFacilityIdAndTestCode(
                registrationRequestDTO.getSpecimenNo(), registrationRequestDTO.getOperatingFacilityId(), groupTestCode);

        for (String tissueDescCode : tissueDescCodes) {
            if (tissueDescCode != null) {
                String vSnomedCode = tissueDescTypeRepository.findSnomedCodeByTissueDescCode(tissueDescCode);
                String vSnomedMarker = rlSnomedCodeRepository.findSnomedMarkerCodeBySnomedCode(vSnomedCode);
                insertSnomed(vSnomedCode, vSnomedMarker, groupTestCode, registrationRequestDTO, groupTestCode, serialNo);
            }
        }
    }

    /**
     * Procedure : INSERT_SNOMED
     * Inserts a SNOMED code into the database if it does not already exist.
     *
     * <p>This method checks for duplicate entries based on the operating facility ID, specimen number, test code,
     * and SNOMED code. If no duplicate is found and the SNOMED code is not null, a new record is created and saved.</p>
     *
     * @param snomedCode          The SNOMED code to be inserted.
     * @param snomedMarker        The SNOMED marker associated with the code.
     * @param testCode            The test code associated with the SNOMED entry.
     * @param groupTestCode       The group test code, if applicable.
     * @param serialNo            The serial number of the test.
     */
    void insertSnomed(String snomedCode, String snomedMarker, String testCode, SubmitRegistrationRequestDTO registrationRequestDTO, String groupTestCode, Integer serialNo) {
        long duplicateCount = rlResultSnomedRepository.countByOperatingFacilityIdAndSpecimenNoAndTestCodeAndSnomedCode(
                registrationRequestDTO.getOperatingFacilityId(), registrationRequestDTO.getSpecimenNo(), testCode, snomedCode);

        if (duplicateCount == 0 && snomedCode != null) {
            RLResultSnomed snomed = new RLResultSnomed();
            snomed.setOperatingFacilityId(registrationRequestDTO.getOperatingFacilityId());
            snomed.setSpecimenNo(registrationRequestDTO.getSpecimenNo() != null ? Long.valueOf(registrationRequestDTO.getSpecimenNo()) : null);
            snomed.setPatientId(registrationRequestDTO.getPatientId());
            snomed.setGroupTestCode(groupTestCode);
            snomed.setTestCode(testCode);
            snomed.setSnomedCode(snomedCode);
            snomed.setSnomedMarkerCode1(snomedMarker);
            snomed.setSerialNo(serialNo);
            snomed.setAddedById(registrationRequestDTO.getUser());
            snomed.setModifiedById(registrationRequestDTO.getUser());
            snomed.setAddedDate(new Date());
            snomed.setModifiedDate(new Date());
            snomed.setAddedAtWsNo(registrationRequestDTO.getWorkStationNo());
            snomed.setAddedFacilityId(registrationRequestDTO.getAddedFacilityId());
            snomed.setModifiedAtWsNo(registrationRequestDTO.getWorkStationNo());
            snomed.setModifiedFacilityId(registrationRequestDTO.getModifiedFacilityId());
            rlResultSnomedRepository.save(snomed);
        }
    }

    /**
     * Procedure : BL_INTERFACE_DETAIL_INSERT
     * Inserts BL interface details by making a POST API call to the acknowledge endpoint.
     *
     * <p>This method constructs the URI dynamically using `UriComponentsBuilder`, converts
     * the given `BlInterfaceDetailsDTO` object into a JSON string, and then sends a
     * POST request using `apiService.makeApiCallForPost`.
     *
     * @param blInterfaceDetailsDto The DTO containing BL interface details to be inserted.
     * @throws IOException If an error occurs while serializing the DTO to JSON.
     * @throws InterruptedException If the thread is interrupted during API communication.
     */
    public void blInterfaceDetailsInsert(BlInterfaceDetailsDTO blInterfaceDetailsDto) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "bl-interface-details");
        String finalUrl = uriBuilder.toUriString();
        String requestBody = objectMapper.writeValueAsString(blInterfaceDetailsDto);
        apiService.makeApiCallForPost(finalUrl, requestBody);
    }

    /**
     * Builds a {@link BlInterfaceDetailsDTO} object using the provided registration request and additional parameters.
     *
     * <p>This method initializes a DTO with relevant details from the given {@link SubmitRegistrationRequestDTO}
     * and other parameters such as test description, physician ID, billing transaction status, test code,
     * and language ID.
     *
     * @param registrationRequest The registration request containing patient and order details.
     * @param vTestDesc The test description.
     * @param vPerfPhysicianId The performing physician's ID.
     * @param vBilledTestYn The billing transaction status indicator.
     * @param vTestCode The test code associated with the registration.
     * @param languageId The language ID for localization.
     * @return A fully populated {@link BlInterfaceDetailsDTO} instance.
     */
    BlInterfaceDetailsDTO buildBlInterfaceDetailsDTO(SubmitRegistrationRequestDTO registrationRequest,
                                                     String vTestDesc,
                                                     String vPerfPhysicianId,
                                                     String vBilledTestYn,
                                                     String vTestCode,
                                                     String languageId) {
        return BlInterfaceDetailsDTO.builder()
                .longDesc(vTestDesc)
                .vPrefPhysicianId(vPerfPhysicianId)
                .vBillingTxn(vBilledTestYn)
                .vNdLineNum(1)
                .ndOrderId(registrationRequest.getOrderId())
                .vRelexYn("Y")
                .episodeType(registrationRequest.getEpisodeType())
                .pBlInstalled("Y")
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
                .build();
    }

    /**
     * Makes an API call to retrieve the cancellation code and related information.
     * Parses the API response and returns a map containing the cancellation status, code, and description.
     *
     * @return A {@link Map} containing:
     *         - "vStat" (default value "N")
     *         - "vCancelCode" (cancellation code from the response, if available)
     *         - "vLongDesc" (long description from the response, if available)
     * @throws IOException          If the API call fails or the response cannot be parsed.
     * @throws InterruptedException If the API call is interrupted.
     */
    Map<String, String> checkCancelCodeForSuspend() throws IOException, InterruptedException {
        String url = apiEndpoints.getOrder()+"api/order/"+"checkCancelCode";
        log.debug("Initiating API call to check cancellation code with URL: {}", url);

        HttpResponse<String> response = apiService.makeApiCallForGet(url);
        log.debug("Received API response with status code: {}", response.statusCode());

        if (response.statusCode() != 200) {
            log.error("Failed to retrieve cancellation code. Status code: {}, Response body: {}", response.statusCode(), response.body());
            throw new IOException("API call failed with status code: " + response.statusCode());
        }

        Map<String, Object> responseMap = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Successfully parsed API response: {}", responseMap);

        String vStat = "N"; // Default value
        String vCancelCode = responseMap.get("cancelCode") != null ? responseMap.get("cancelCode").toString() : null;
        String vLongDesc = responseMap.get("longDesc") != null ? responseMap.get("longDesc").toString() : null;

        log.info("Updated values - vCancelCode: {}, vLongDesc: {}, vStat: {}", vCancelCode, vLongDesc, vStat);
        Map<String, String> checkCancelCodeForSuspend = new HashMap<>();
        checkCancelCodeForSuspend.put("vStat", vStat);
        checkCancelCodeForSuspend.put("vCancelCode", vCancelCode);
        checkCancelCodeForSuspend.put("vLongDesc", vLongDesc);
        return checkCancelCodeForSuspend;
    }

    /**
     * Checks the order status code for a given status type.
     *
     * @param vStatusType The type of order status to check.
     * @return A map containing the status code and a flag indicating validity.
     *         The map has two keys:
     *         - "statusCode": The retrieved status code, or null if not found.
     *         - "validYn": "Y" if the status code is valid, otherwise "N".
     * @throws InvalidInputException If the provided status type is null or empty.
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
        return Map.of(
                "statusCode", statusCode,
                "validYn", validYn
        );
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
    public void updateProcedureCoding(String patientId, Long specimenNo, String testCode, String facilityId, String reqDetOrTestResult, String hmcYn) {
        log.info("Starting updateProcedureCoding with patientId: {}, specimenNo: {}, testCode: {}, facilityId: {}, reqDetOrTestResult: {}, hmcYn: {}",
                patientId, specimenNo, testCode, facilityId, reqDetOrTestResult, hmcYn);
        if (!"4.1".equals(System.getenv("G_PRODUCT_VERSION")) || "Y".equalsIgnoreCase(hmcYn)) {
            log.debug("Product version is not 4.1 or hmcYn is 'Y'. Skipping procedure code update.");
            return;
        }
        log.debug("Product version is 4.1 and hmcYn is not 'Y'.");
        OrOrderCatalog catalogData = getCatalogData(testCode);
        String procLinkApplicable = catalogData != null ? catalogData.getProcLinkApplicable() : null;
        String termSetId = catalogData != null ? catalogData.getTermSetId() : null;
        String termCode = catalogData != null ? catalogData.getTermCode() : null;
        if (termSetId == null || termCode == null) {
            log.debug("termSetId or termCode is null. Attempting to retrieve from proc links.");
            String[] termData = getTermDataFromProcLinks(testCode);
            termSetId = termData[0];
            termCode = termData[1];
        }
        if (!"P".equals(procLinkApplicable) && !"R".equals(procLinkApplicable)) {
            log.debug("procLinkApplicable is not 'P' or 'R'. Skipping procedure code update.");
            return;
        }
        updateProcedureCode(patientId, specimenNo, testCode, facilityId, reqDetOrTestResult, termSetId, termCode);
        log.info("Completed updateProcedureCoding for patientId: {}, specimenNo: {}, testCode: {}", patientId, specimenNo, testCode);
    }

    /**
     * Retrieves catalog data for a given test code.
     *
     * @param testCode the test code for which catalog data is retrieved
     * @return the {@link OrOrderCatalog} object if found, otherwise {@code null}
     */
    OrOrderCatalog getCatalogData(String testCode) {
        Optional<OrOrderCatalog> catalog = orOrderCatalogRepository.findByContrModIdAndContrMsrPanelIdAndOrderCategory("RL", testCode, "LB");
        log.debug("Retrieved catalog for testCode: {}. Catalog present: {}", testCode, catalog.isPresent());
        return catalog.orElse(null);
    }

    /**
     * Retrieves term data from procedure links associated with a given test code.
     *
     * @param testCode the test code for which term data is retrieved
     * @return an array containing the termSetId and termCode if found, otherwise an array with {@code null} values
     */
    String[] getTermDataFromProcLinks(String testCode) {
        List<OrOrderCatalogProcLink> procLinks = orderCatalogProcLinkRepository.findByOrderCatalogCodeAndDefaultYnNot(testCode, "N");
        log.debug("Retrieved {} proc links for testCode: {}", procLinks.size(), testCode);
        for (OrOrderCatalogProcLink link : procLinks) {
            log.debug("Processing proc link with scheme: {} and code: {}", link.getProcCodingScheme(), link.getProcCode());
            Optional<MrTermCode> termCodeData = mrTermCodeRepository.findByTermSetIdAndTermCode(link.getProcCodingScheme(), link.getProcCode());
            if (termCodeData.isPresent()) {
                log.debug("Found termCodeData. Updated termSetId: {}, termCode: {}", link.getProcCodingScheme(), link.getProcCode());
                return new String[]{link.getProcCodingScheme(), link.getProcCode()};
            }
        }
        return new String[]{null, null};
    }

    /**
     * Updates the procedure code for a request detail if the request detail or test result is 'Q'.
     *
     * @param patientId          the ID of the patient
     * @param specimenNo         the specimen number
     * @param testCode           the test code
     * @param facilityId         the facility ID
     * @param reqDetOrTestResult the request detail or test result
     * @param termSetId          the term set ID
     * @param termCode           the term code
     */
    @Transactional
    public void updateProcedureCode(String patientId, Long specimenNo, String testCode, String facilityId, String reqDetOrTestResult, String termSetId, String termCode) {
        if (!"Q".equalsIgnoreCase(reqDetOrTestResult)) {
            return;
        }
        log.debug("reqDetOrTestResult is 'Q'. Updating procedure code for patientId: {}, specimenNo: {}, testCode: {}, facilityId: {}.",
                patientId, specimenNo, testCode, facilityId);
        rlRequestDetailRepository.updateProcCodeForRequestDetail(termSetId, termCode, patientId, specimenNo, testCode, facilityId);
        log.info("Procedure code updated with termSetId: {}, termCode: {}", termSetId, termCode);
    }


    public Map<String, Object> getXmTestCode(String languageId) {
        try {
            Map<String, Object> result = rlParamRepository.fetchRlParamDetails();
            return (result != null) ? result : new HashMap<>();
        } catch (Exception e) {
            throw new BusinessException(ErrorCodes.ERROR_RL7035, getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7035, languageId));
        }
    }


    public void updatePatientReOrderTest(String vTestCode, Integer vReOrderPeriod, String vGroupTestYn, String patientId, String userId, String facilityId, String workStationNumber){
        String testExistsYn = null;
        String mTableName = "RL_PATIENT_REORDER_TEST";
        if(YesOrNoValue.NO.getValue().equals(vGroupTestYn)){
            if(vReOrderPeriod != null && vReOrderPeriod!=0) {
                testExistsYn = checkPatientReOrderTest(patientId, vTestCode, testExistsYn);
                if (YesOrNoValue.NO.getValue().equals(testExistsYn)) {
                    PatientReorderTest patientReorderTest = new PatientReorderTest();
                    PatientReorderTestId id = new PatientReorderTestId();
                    id.setPatientId(patientId);
                    id.setTestCode(vTestCode);
                    patientReorderTest.setId(id);
                    patientReorderTest.setTestDate(new Date());
                    patientReorderTest.setAddedById(userId);
                    patientReorderTest.setAddedDate(new Date());
                    patientReorderTest.setModifiedById(userId);
                    patientReorderTest.setModifiedDate(new Date());
                    patientReorderTest.setAddedAtWsNo(workStationNumber);
                    patientReorderTest.setAddedFacilityId(facilityId);
                    patientReorderTest.setModifiedAtWsNo(workStationNumber);
                    patientReorderTest.setModifiedFacilityId(facilityId);
                    patientReorderTestRepository.save(patientReorderTest);
                } else {
                    Date tstDate = patientReorderTestRepository.findTestDateWithLock(patientId, vTestCode);
                    patientReorderTestRepository.updateTestDate(patientId, vTestCode, userId, new Date());
                }
            }
        }
        else{
            Map<String, Object> testDetails = testCodeRepository.findTestDetails(vTestCode);
            String lGTestCode = testDetails.get("TEST_CODE") != null ? testDetails.get("TEST_CODE").toString() : null;
            Integer lChkForDuplBehindPeriod = testDetails.get("chk_for_dupl_behind_period") != null ? Integer.parseInt(testDetails.get("chk_for_dupl_behind_period").toString()) : null;
            if(lChkForDuplBehindPeriod != null) {
                testExistsYn = checkPatientReOrderTest(patientId, vTestCode, testExistsYn);
                if(YesOrNoValue.NO.getValue().equals(testExistsYn)){
                    PatientReorderTest patientReorderTest = new PatientReorderTest();
                    PatientReorderTestId id = new PatientReorderTestId();
                    id.setPatientId(patientId);
                    id.setTestCode(vTestCode);
                    patientReorderTest.setId(id);
                    patientReorderTest.setTestDate(new Date());
                    patientReorderTest.setAddedById(userId);
                    patientReorderTest.setAddedDate(new Date());
                    patientReorderTest.setModifiedById(userId);
                    patientReorderTest.setModifiedDate(new Date());
                    patientReorderTest.setAddedAtWsNo(workStationNumber);
                    patientReorderTest.setAddedFacilityId(facilityId);
                    patientReorderTest.setModifiedAtWsNo(workStationNumber);
                    patientReorderTest.setModifiedFacilityId(facilityId);
                    patientReorderTestRepository.save(patientReorderTest);
                }
                else {
                    Date tstDate = patientReorderTestRepository.findTestDateWithLock(patientId, vTestCode);
                    patientReorderTestRepository.updateTestDate(patientId, lGTestCode, userId, new Date());
                }
            }
            List<GroupTestDetailsForUpdatePatientDTO> groupTestDetails = rlGroupTestDetailRepository.findTestDetails(vTestCode);
            for(GroupTestDetailsForUpdatePatientDTO groupTest : groupTestDetails){
                if(groupTest.getChkForDuplBehindPeriod() != null){
                    testExistsYn = checkPatientReOrderTest(patientId, vTestCode, testExistsYn);
                    if(YesOrNoValue.NO.getValue().equals(testExistsYn)){
                        PatientReorderTest patientReorderTest = new PatientReorderTest();
                        PatientReorderTestId id = new PatientReorderTestId();
                        id.setPatientId(patientId);
                        id.setTestCode(groupTest.getTestCode());
                        patientReorderTest.setId(id);
                        patientReorderTest.setTestDate(new Date());
                        patientReorderTest.setAddedById(userId);
                        patientReorderTest.setAddedDate(new Date());
                        patientReorderTest.setModifiedById(userId);
                        patientReorderTest.setModifiedDate(new Date());
                        patientReorderTest.setAddedAtWsNo(workStationNumber);
                        patientReorderTest.setAddedFacilityId(facilityId);
                        patientReorderTest.setModifiedAtWsNo(workStationNumber);
                        patientReorderTest.setModifiedFacilityId(facilityId);
                        patientReorderTestRepository.save(patientReorderTest);
                    }
                    else{
                        Date tstDate = patientReorderTestRepository.findTestDateWithLock(patientId, vTestCode);
                        patientReorderTestRepository.updateTestDate(patientId, lGTestCode, userId, new Date());
                    }
                }
            }
        }
    }


}
