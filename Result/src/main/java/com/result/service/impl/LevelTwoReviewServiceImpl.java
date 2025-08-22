package com.result.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.LevelTwoReviewService;
import com.result.service.ReleaseButtonService;
import com.result.service.ResultEntryErrorService;
import com.result.service.LevelOneReviewService;
import com.result.service.HoldAndSaveService;
import com.result.service.ResultReleaseService;
import com.result.service.ResultEntryService;
import io.micrometer.common.util.StringUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LevelTwoReviewServiceImpl implements LevelTwoReviewService {

    private final ValidationAndReflexTestsImpl validationAndReflexTests;
    private final LevelOneReviewService levelOneReviewService;
    private final HoldAndSaveService holdAndSaveService;
    private final RLNormalReviewRepository rlNormalReviewRepository;
    private final ResultReleaseService resultReleaseService;
    private final RlRequestDetailsRepository rlRequestDetailsRepository;
    private final HelperService helperService;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final ResultEntryErrorService resultEntryErrorService;
    @Autowired
    @Lazy
    private ResultEntryService resultEntryService;
    private final ResultReleaseServiceImpl resultReleaseServiceImpl;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final RlOleResultTextRepository rlOleResultTextRepository;
    private final ValidationAndReflexTestsImpl validationAndReflexTestsImpl;
	private final SmFunctionControlRepository smFunctionControlRepository;
	private final ReleaseButtonService releaseButtonService;
    private final RlTestCodeRepository rlTestCodeRepository;
    private final RlResultTextRepository rlResultTextRepository;
    private final RlTestResultRepository rlTestResultRepository;

    // Procedure name: WHEN_BUTTON_PRESSED Under PB_COMPUTE (2nd Level Review (Normal and abnormal))

    public List<InvestigationResultDTO> whenButtonPressed(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException {
        List<InvestigationResultDTO> originalTestCodes = validationRequestDTO.getListOfTestCodes();
        List<InvestigationResultDTO> functionYTestCodes = new ArrayList<>();
        Map<String, InvestigationResultDTO> functionYTestCodeMap = new HashMap<>();

        for (InvestigationResultDTO testCodeRequestDTO : originalTestCodes) {
            Map<String, Object> testCodeDetailsFromRlTestCode = validationAndReflexTests.getTestCodeDescFromRlTestCode(testCodeRequestDTO.getTestCode());
            String functionYn = testCodeDetailsFromRlTestCode.get("function") != null
                    ? testCodeDetailsFromRlTestCode.get("function").toString()
                    : YesOrNoValue.NO.getValue();
            if (YesOrNoValue.YES.getValue().equalsIgnoreCase(functionYn)) {
                functionYTestCodes.add(testCodeRequestDTO);
                functionYTestCodeMap.put(testCodeRequestDTO.getTestCode(), testCodeRequestDTO);
            }
        }

        if (!functionYTestCodes.isEmpty()) {
            ValidationRequestDTO functionYValidationRequestDTO = new ValidationRequestDTO();
            BeanUtils.copyProperties(validationRequestDTO, functionYValidationRequestDTO);
            ValidationRequestDTO computedRequest = levelOneReviewService.computeResultByFormula(functionYValidationRequestDTO);
            ValidationRequestDTO finalComputedRequest = validationAndReflexTests.rlDeriveFor2ndLevelReview(computedRequest);

            Map<String, InvestigationResultDTO> updatedFunctionYTestCodeMap = new HashMap<>();
            for (InvestigationResultDTO updatedTestCode : finalComputedRequest.getListOfTestCodes()) {
                updatedFunctionYTestCodeMap.put(updatedTestCode.getTestCode(), updatedTestCode);
            }

            List<InvestigationResultDTO> orderedFinalTestCodes = new ArrayList<>();
            for (InvestigationResultDTO testCodeRequestDTO : originalTestCodes) {
                if (functionYTestCodeMap.containsKey(testCodeRequestDTO.getTestCode())) {
                    orderedFinalTestCodes.add(updatedFunctionYTestCodeMap.get(testCodeRequestDTO.getTestCode()));
                } else {
                    orderedFinalTestCodes.add(testCodeRequestDTO);
                }
            }

            return orderedFinalTestCodes;
        }
        return originalTestCodes;
    }

    // Procedure name: WHEN_BUTTON_PRESSED under PB_RELEASE - 2nd level review release(Abnormal)

    public void whenButtonPressed(String specimenNo, String assignTo, String userId, String facilityId, String sectionCode) throws IOException, InterruptedException {
        //TODO  - Testing -  method implementation to be done which other dev is working on
        Map<String, Boolean> result = new HashMap<>();

        Map<String, Object> categoryUsed = holdAndSaveService.getCategoryUsed(facilityId, sectionCode);
        String ndUserPrintCodeYn = (String) categoryUsed.get("userPrintCodeYn");
        String nd_pin_code = null;
        String nd_assign_pin_code = null;
        String nd_proceed_yn= null;

        if (specimenNo != null) {

            if (YesOrNoValue.YES.getValue().equals(ndUserPrintCodeYn)) {
                if (assignTo != null) {
                    if (!assignTo.equals(userId)) {
                        levelOneReviewService.addFieldProperties(result, "pincode.nd_pin_legend", true, null);
                        levelOneReviewService.addFieldProperties(result, "pincode.nd_assign_pin_code", true, true);
                    } else {
                        levelOneReviewService.addFieldProperties(result, "pincode.nd_pin_legend", false, null);
                        levelOneReviewService.addFieldProperties(result, "pincode.nd_assign_pin_code", false, null);
                    }
                } else {
                    levelOneReviewService.addFieldProperties(result, "pincode.nd_pin_legend", false, null);
                    levelOneReviewService.addFieldProperties(result, "pincode.nd_assign_pin_code", false, null);
                }

                nd_proceed_yn = YesOrNoValue.NO.getValue();
            } else {
                nd_proceed_yn = YesOrNoValue.YES.getValue();
//                saveTransaction(); //TODO - Other dev working on
            }
        }

    }

    /**
     * Procedure : RL_NEAR_EXCEED_TAT - 2nd level review(normal)
     * @param sectionCode
     * @return
     * @throws IOException
     * @throws InterruptedException
     */
    public Map<String, Integer> getRlNearExceedTat(String sectionCode) throws IOException, InterruptedException {
        String pTestCode = null;
        String pNearCrossCount = Variables.A;
        String pStage = Variables.O;
        return holdAndSaveService.getRlRequestHeaderDetails(pStage,sectionCode, pTestCode, pNearCrossCount);
    }

    /**
     * procedure : DELETE_FROM_REVIEW - 2nd level review(normal)
     * @param specimenNo
     * @param facilityId
     * @param patientId
     */
    @Transactional
    public void deleteFromReview(Long specimenNo, String facilityId, String patientId, String languageId) {
        if (specimenNo == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Specimen number cannot be null.");
        }

        if (facilityId == null || facilityId.trim().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Facility ID cannot be null or empty.");
        }

        if (patientId == null || patientId.trim().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Patient ID cannot be null or empty.");
        }

        if (languageId == null || languageId.trim().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Language ID cannot be null or empty.");
        }
        rlNormalReviewRepository.deleteBySpecimenNoAndFacilityIdAndPatientId(specimenNo, facilityId, patientId);

    }

    /**
     *  // procedure : UPDATE_REQUEST_DETAIL(2nd level review)
     * Updates request details for a patient and test based on provided parameters such as result status,
     * billing info, release flags, and charge posting logic. It performs all necessary checks and
     * updates relevant entities, including charge stage and billing.
     *
     * @param vPatientId      the patient ID
     * @param vSpecimenNo     the specimen number
     * @param vTestCode       the test code
     * @param resultStatus    the new result status
     * @param profileYn       profile indicator
     * @param prelReleaseYn   preliminary release flag
     * @param prelReleaseInd  preliminary release indicator
     * @param facilityId      the facility ID
     * @param orderTypeCode   the order type code
     * @param servPanelInd    service panel indicator
     * @param blngServCode    billing service code
     * @param orderId         order ID
     * @param userId          the user ID performing the update
     * @param ndBillYn        indicates if billing is needed
     * @param episodeType     type of episode
     * @param pChgPostMode    charge post mode
     * @param pBlInstalled    billing system installed
     * @param languageId      language for messages
     * @return a map containing updated group result status and change flag
     * @throws ParseException when date parsing fails
     */
    @Transactional
    public Map<String, Object> updateRequestDetail(String vPatientId, String vSpecimenNo, String vTestCode, String resultStatus,
                                    String profileYn, String prelReleaseYn,
                                    String prelReleaseInd, String facilityId, String orderTypeCode, String servPanelInd,
                                    String blngServCode, String orderId, String userId, String ndBillYn, String episodeType, String pChgPostMode, String pBlInstalled, String languageId,
                                    String episodeNo, String tfrVisitNo, String wsNo, String sectionId,String applicationVersion) throws DataAccessException, InterruptedException, ParseException {

        String mResultStatus = null;
        String ndLineNum = null;
        String ndOrderLineNum = null;
        String updPrelimValuesYn = YesOrNoValue.NO.getValue();
        String shouldBillYn = YesOrNoValue.NO.getValue();
        String releasedYn = YesOrNoValue.NO.getValue();
        String vResultStatus = resultStatus;
        String releasedById = null;
        String grpResultStatus = null;
        String vChangedYn = null;

        log.info("Starting updateRequestDetail for patientId={}, specimenNo={}, testCode={}", vPatientId, vSpecimenNo, vTestCode);
        if (vSpecimenNo == null) {
            log.error("Specimen number is null");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Specimen number cannot be null.");
        }

        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.error("Facility ID is blank");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Facility ID cannot be null or empty.");
        }

        if (vPatientId == null || vPatientId.trim().isEmpty()) {
            log.error("Patient ID is blank");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Patient ID cannot be null or empty.");
        }

        if (userId == null || userId.trim().isEmpty()) {
            log.error("User ID is blank");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "user cannot be null or empty.");
        }

        if (vTestCode == null || vTestCode.trim().isEmpty()) {
            log.error("Test code is blank");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Test code cannot be null or empty.");
        }

        if (languageId == null || languageId.trim().isEmpty()) {
            log.error("Language ID is blank");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Language ID cannot be null or empty.");
        }

        Optional<Map<String, Object>> resultDetailsOptional = rlRequestDetailsRepository.findRequestDetails(
                vPatientId, helperService.convertStringToLong(vSpecimenNo), vTestCode, facilityId);

        if (resultDetailsOptional.isEmpty()) {
            log.error("Test code not found for patientId={}, specimenNo={}, testCode={}", vPatientId, vSpecimenNo, vTestCode);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Test code not found.");
        }
        Map<String, Object> resultDetails = resultDetailsOptional.get();

        mResultStatus = (String) resultDetails.getOrDefault("resultStatus", Variables.O);
        ndLineNum = String.valueOf(resultDetails.get("lineNo"));
        ndOrderLineNum = String.valueOf(resultDetails.get("orderLineNo"));
        String lBilledyn = (String) resultDetails.getOrDefault("billedYn", Variables.N);
        String billTestYn = (String) resultDetails.getOrDefault("billTestYn", Variables.N);
        String cancelledYn = (String) resultDetails.getOrDefault("cancelledYn", Variables.N);
        String testAttributeForOrder = (String) resultDetails.getOrDefault("testAttributeForOrder", "!!!!");
        String orderTestYn = (String) resultDetails.getOrDefault("orderTestYn", Variables.N);
        Date releasedDate = (Date) resultDetails.get("releasedDate");
        String groupTestYn = (String) resultDetails.getOrDefault("groupTestYn", Variables.N);
        Date testReviewedDate = (Date) resultDetails.get("testReviewedDate");

        if (Arrays.asList(Variables.P, Variables.R).contains(vResultStatus != null ? vResultStatus : Variables.U)) {
            resultReleaseService.resultChangeRecGroup(vTestCode, " ", vResultStatus, Variables.U, userId);
            releasedYn = (testReviewedDate == null) ? Variables.S : Variables.U;
        } else {
            releasedYn = YesOrNoValue.NO.getValue();
            if (YesOrNoValue.YES.getValue().equals(profileYn)) {
                Date vGroupTestReviewedDate = resultReleaseService.processResultChange(vTestCode, " ", vResultStatus, Variables.U, userId);
                if (vGroupTestReviewedDate != null) {
                    releasedYn = Variables.U;
                    grpResultStatus = Variables.I;
                } else if (Arrays.asList(Variables.P, Variables.R).contains(vResultStatus != null ? vResultStatus : Variables.U)){
                    vGroupTestReviewedDate = resultReleaseService.processResultChange(vTestCode, " ", vResultStatus, Variables.U, userId);
                    releasedYn = Variables.U;
                    grpResultStatus = Variables.I;
                }else{
                    releasedYn = Variables.S;
                }
            }
        }

        if (!(Variables.R.equals(mResultStatus) || Variables.P.equals(mResultStatus) &&
                (Variables.R.equals(vResultStatus) || Variables.P.equals(vResultStatus)) &&
                !Variables.U.equals(releasedYn))) {
            releasedYn = Variables.U;
        }

        String specRegDate = null;
        String  consultantCode = null;
        String orderCatLog = null;
        String linkedpatId = null;
        String lShouldBillYn = null;
        String  vCancelledYn = null;
        String  vTestAttributeForOrder = null;

        if (List.of(Variables.R, Variables.P).contains(vResultStatus)
                && Variables.Y.equalsIgnoreCase(billTestYn)
                && Variables.Y.equalsIgnoreCase(ndBillYn)) {

            log.debug("Fetching test details with resultStatus={}", vResultStatus);
            Map<String, Object> testDetailMap = resultReleaseService.getTestDetails(
                    vTestCode, vSpecimenNo, lBilledyn, Variables.R, lShouldBillYn, vCancelledYn,
                    vTestAttributeForOrder, Variables.Y, pBlInstalled, episodeType, pChgPostMode,
                    linkedpatId, vPatientId, facilityId, episodeNo, tfrVisitNo, specRegDate,
                    languageId, consultantCode, orderCatLog, userId, wsNo, sectionId);

            if (orderId != null && Variables.Y.equalsIgnoreCase(lBilledyn)) {
                resultReleaseService.updateOrderLineBilledYn(orderId, orderTypeCode, vTestCode, lBilledyn, servPanelInd,
                        blngServCode, orderTestYn,applicationVersion);
            }

        } else if (Variables.Y.equalsIgnoreCase(billTestYn)
                && Variables.Y.equalsIgnoreCase(ndBillYn != null ? ndBillYn : Variables.N)
                && Variables.Y.equalsIgnoreCase(pBlInstalled)) {

            log.debug("Fetching test details with overridden billing path");
            Map<String, Object> testDetailMap = resultReleaseService.getTestDetails(
                    vTestCode, vSpecimenNo, lBilledyn, Variables.O, lShouldBillYn, vCancelledYn,
                    vTestAttributeForOrder, Variables.Y, pBlInstalled, episodeType, pChgPostMode,
                    linkedpatId, vPatientId, facilityId, episodeNo, tfrVisitNo, specRegDate,
                    languageId, consultantCode, orderCatLog, userId, wsNo, sectionId);

            lBilledyn = Variables.N;
            lShouldBillYn = Variables.N;
        }

        log.info("Processing completion and charge stage update");
        processCompletionAndChargeStageUpdate(vSpecimenNo, vTestCode, resultStatus, facilityId, ndBillYn, episodeType, pChgPostMode, pBlInstalled, languageId, lBilledyn, ndLineNum);

        log.info("Updating details and checking changes");
        vChangedYn = updateDetailsAndCheckChange(vPatientId, vSpecimenNo, vTestCode, facilityId, userId, episodeType, pChgPostMode, vResultStatus, releasedYn, releasedById, releasedDate, lShouldBillYn, vChangedYn);

        String finalVChangedYn = vChangedYn;
        String finalGrpResultStatus = grpResultStatus;
        return new HashMap<>(){{
            put("grpResultStatus", finalGrpResultStatus);
            put("vChangedYn", finalVChangedYn);

        }};
    }

    /**
     * Processes the test completion and charge stage update for a given test code and specimen number.
     *
     * <p>This method is invoked when the result status is final or preliminary and the test
     * is billed and billing is installed. It triggers updates for internal completion and
     * charge stage records. If an error occurs during the charge stage update, it logs and
     * escalates it through a business exception handler.
     *
     * @param vSpecimenNo  Specimen number
     * @param vTestCode    Test code
     * @param resultStatus Result status of the test
     * @param facilityId   Facility identifier
     * @param ndBillYn     Indicates if billing is enabled for this test
     * @param episodeType  Type of the episode (e.g., I, O, H, etc.)
     * @param pChgPostMode Charge posting mode
     * @param pBlInstalled Indicates if billing is installed
     * @param languageId   Language preference ID
     * @param lBilledyn    Indicates if the test is already billed
     * @param ndLineNum    Line number of the test in internal record
     *
     * @throws BusinessException if charge stage update returns an error
     */
    @Transactional
     void processCompletionAndChargeStageUpdate(
            String vSpecimenNo, String vTestCode, String resultStatus, String facilityId,
            String ndBillYn, String episodeType, String pChgPostMode, String pBlInstalled,
            String languageId, String lBilledyn, String ndLineNum) throws InterruptedException, DataAccessException{

        log.info("Starting processCompletionAndChargeStageUpdate for specimenNo={}, testCode={}, resultStatus={}", vSpecimenNo, vTestCode, resultStatus);

        if (List.of(Variables.R, Variables.P).contains(resultStatus)
                && Variables.Y.equalsIgnoreCase(lBilledyn != null ? lBilledyn : Variables.N)
                && Variables.Y.equalsIgnoreCase(ndBillYn != null ? ndBillYn : Variables.N)
                && Variables.Y.equalsIgnoreCase(pBlInstalled)) {

            if ((List.of(Variables.I, Variables.O, Variables.H).contains(episodeType)
                    || Variables.R.equals(episodeType))
                    && List.of(Variables.X, Variables.A).contains(pChgPostMode != null ? pChgPostMode : Variables.X)) {

                log.debug("Conditions met for billing and episode; calling blUpdIntRecForCompletion");

                UpdateRecordForCompletion completionMap = resultReleaseService.blUpdIntRecForCompletion(
                        facilityId, Variables.RL, vSpecimenNo, ndLineNum, vTestCode);

                log.debug("Completion update result: {}", completionMap);

                UpdateRecordForCompletion chrgStageMap = resultReleaseService.blUpdIntRecForChrgStage(
                        facilityId, Variables.RL, vSpecimenNo, ndLineNum, vTestCode);

                log.debug("Charge stage update result: {}", chrgStageMap);

                if (chrgStageMap.getErrCode() != null || chrgStageMap.getErrorText() != null) {
                    log.error("Charge stage update error: errCode={}, errText={}",
                            chrgStageMap.getErrCode(), chrgStageMap.getErrorText());

                    resultReleaseService.blInterfaceErrorHandler(
                            chrgStageMap.getErrCode(), chrgStageMap.getErrorText(), null, languageId);

                    throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Charge stage update failed: " + chrgStageMap.getErrorText());
                }
            } else {
                log.info("Episode type or charge post mode did not match required values.");
            }
        } else {
            log.info("Conditions for processCompletionAndChargeStageUpdate not met. Skipping update.");
        }
    }


    /**
     * Updates the request details for a specific test and checks if the released date has changed.
     *
     * <p>This method updates result status, billing fields, and release information in the
     * RlRequestDetails entity based on provided flags. It also determines if the released
     * date has changed compared to its previous value.
     *
     * @param vPatientId       Patient identifier
     * @param vSpecimenNo      Specimen number
     * @param vTestCode        Test code
     * @param facilityId       Facility ID
     * @param userId           User performing the update
     * @param episodeType      Type of episode (e.g., I, O, H, R)
     * @param pChgPostMode     Charge posting mode
     * @param vResultStatus    Result status
     * @param releasedYn       Flag indicating if the result is released
     * @param releasedById     ID of the user who released the result
     * @param releasedDate     Date when the result was released
     * @param lShouldBillYn    Indicates if the record should be billed
     * @param vChangedYn       Flag to indicate if released date has changed
     * @return Updated value of {@code vChangedYn}
     * @throws BusinessException if the request detail record is not found
     */
    @Transactional
    String updateDetailsAndCheckChange(
            String vPatientId, String vSpecimenNo, String vTestCode, String facilityId,
            String userId, String episodeType, String pChgPostMode, String vResultStatus,
            String releasedYn, String releasedById, Date releasedDate,
            String lShouldBillYn, String vChangedYn) throws InterruptedException, DataAccessException {

        log.info("Starting updateDetailsAndCheckChange for patientId={}, specimenNo={}, testCode={}", vPatientId, vSpecimenNo, vTestCode);

        // Episode type charge initialization
        Double lBaseRate = null, lAddlBlngFactor = null, lDiscountPercent = null, lEffectiveCharge = null;
        Double lGrossCharge = null, lDiscountValue = null, lNetCharge = null;

        if (List.of(Variables.I, Variables.O, Variables.H).contains(episodeType)
                || (Variables.R.equals(episodeType) && List.of(Variables.B, Variables.X).contains(pChgPostMode))) {
            lBaseRate = lAddlBlngFactor = lDiscountPercent = lEffectiveCharge = null;
            lGrossCharge = lDiscountValue = lNetCharge = null;
        }

        Optional<RlRequestDetails> optionalDetail = rlRequestDetailsRepository
                .findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(vPatientId, vSpecimenNo, vTestCode, facilityId);

        if (optionalDetail.isEmpty()) {
            log.error("Request detail not found for patientId={}, specimenNo={}, testCode={}", vPatientId, vSpecimenNo, vTestCode);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Request detail not found for given patient/test/specimen/facility.");
        }

        RlRequestDetails detail = optionalDetail.get();

        detail.setResultStatus(vResultStatus);
        detail.setPrintYn(Variables.N);
        detail.setModifiedById(userId);
        detail.setModifiedDate(new Date());

        switch (releasedYn) {
            case Variables.S -> {
                detail.setReleasedById(releasedById);
                detail.setReleasedDate(releasedDate);
            }
            case Variables.U -> {
                detail.setReleasedById(userId);
                detail.setReleasedDate(new Date());
            }
            case Variables.N -> {
                detail.setReleasedById(null);
                detail.setReleasedDate(null);
            }
            default -> {
                detail.setReleasedById(userId);
                detail.setReleasedDate(new Date());
            }
        }

        if (Variables.Y.equalsIgnoreCase(lShouldBillYn)) {
            detail.setBilledYn(Variables.Y);
            detail.setBaseRate(lBaseRate);
            detail.setAdditionalBillingFactor(lAddlBlngFactor);
            detail.setDiscountPercent(lDiscountPercent);
            detail.setEffectiveCharge(lEffectiveCharge);
            detail.setGrossCharge(lGrossCharge);
            detail.setDiscountValue(lDiscountValue);
            detail.setNetCharge(lNetCharge);
        }

        rlRequestDetailsRepository.save(detail);
        log.debug("Saved RlRequestDetails for specimenNo={}, testCode={}", vSpecimenNo, vTestCode);

        // Handle date comparison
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

        vChangedYn = Objects.equals(effectiveReleasedDate, effectiveLReleasedDate2) ? Variables.N : Variables.Y;

        log.info("Finished updateDetailsAndCheckChange. vChangedYn={}", vChangedYn);
        return vChangedYn;
    }

    boolean isTextBlockChanged(InvestigationResultDTO testCodeAndGroupCode, Long specimenNumber) {
        int currentSize = testCodeAndGroupCode.getRlTextResultDTOList() != null ? testCodeAndGroupCode.getRlTextResultDTOList().size() : 0;
        if(currentSize == 0) return false;
        List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCodeAndGroupCode.getTestCode());
        int existingSize = existingTextResult != null ? existingTextResult.size() : 0;
        return  existingSize != currentSize;
    }

    /**
     * Procedure Used VALIDATE_BEFORE_COMMIT for 2nd level review
     * Validates and prepares investigation results for second-level (technical/pathological) review
     * before committing the results to the system. This method performs various checks, updates,
     * logging, and rule validations on test results associated with a given specimen and patient.
     *
     * <p>Key operations include:
     * <ul>
     *     <li>Checking sample categories and anatomy user marker codes.</li>
     *     <li>Identifying and logging modified results.</li>
     *     <li>Validating null/empty results and essential test handling.</li>
     *     <li>Performing critical and delta checks for numeric results.</li>
     *     <li>Handling result comments, reflex tests, and SNOMED mappings.</li>
     *     <li>Recording referred result text and updating interval test results if needed.</li>
     *     <li>Updating patient markers and logging result modifications.</li>
     *     <li>Updating rule-related configurations and handling OLE (text block) result text.</li>
     * </ul>
     *
     * @param validateBeforeCommitInput the input DTO containing all required context such as specimen number,
     *                                  patient ID, test codes, facility details, and review status.
     * @return a {@link ValidateBeforeCommitOutput} containing the updated list of investigation results.
     * @throws InterruptedException if any operation is interrupted during execution.
     * @throws IOException if any I/O exception occurs during data access or processing.
     * @throws BusinessException if the validation logic encounters a business rule violation
     *                           (e.g., missing required markers for sample category).
     */
    public ValidateBeforeCommitOutput validateBeforeCommit(ValidateBeforeCommitInput validateBeforeCommitInput) throws InterruptedException, IOException {
        log.debug("Starting validation before commit for specimen: {}", validateBeforeCommitInput.getSpecimenNo());
        Long specimenNo = validateBeforeCommitInput.getSpecimenNo();
        String patientId = validateBeforeCommitInput.getPatientId();
        String sectionCode = validateBeforeCommitInput.getSectionCode();
        String facilityId = validateBeforeCommitInput.getFacilityId();
        String remarkCode = validateBeforeCommitInput.getRemarkCode();
        String remarkText = validateBeforeCommitInput.getRemarkText();
        String user = validateBeforeCommitInput.getUser();
        String operatingFacilityId = validateBeforeCommitInput.getOperatingFacilityId();
        Long modifyLogSeqNo = validateBeforeCommitInput.getModifyLogSeqNo();
        String essentialYn = validateBeforeCommitInput.getEssentialYn();

        String mirrorNdIntervalTestYn = checkIntervalSpecimen(validateBeforeCommitInput);

        validateAnatomyMarker(validateBeforeCommitInput);

        ResultChangeOutput rcrOutput = resultReleaseServiceImpl.resultChangeRecGroup(" ", " ", Variables.O, Variables.C, validateBeforeCommitInput.getUser()); // By default, empty string is passing in the procedure
        List<InvestigationResultDTO> testCodes = validateBeforeCommitInput.getTestCodes();
        String status = validateBeforeCommitInput.getStatus();
        String mDeltaFoundYn = null;
        String mPrevDeltaResult = null;
        Date mSpecDate = new Date();
        Map<String, Object> testCodeDescFromRlTestCode;
        List<InvestigationResultDTO> investigationList = new ArrayList<>();
        for (InvestigationResultDTO value : testCodes) {
            RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(value.getTestCode(), specimenNo.toString(), value.getGroupCode());
            String preStatus = value.getStatus();
            String testCode = value.getTestCode();
            String groupTestCode = value.getGroupCode();
            RlTestCode testCodeMaster = value.getRlTestCode();
            testCodeDescFromRlTestCode = resultEntryService.getTestCodeDesc(testCode);
            String deltaOrgCheckYn = helperService.safeCastObjectToString(testCodeDescFromRlTestCode.get("deltaOrgCheck"));
            String deltaCommCheckYn = helperService.safeCastObjectToString( testCodeDescFromRlTestCode.get("deltaCommCheck"));
            value.setNumericResult0(rlTestResult.getNumericResult());
            value.setNumericPrefix0(StringUtils.isBlank(rlTestResult.getNumericPrefix()) ? "": rlTestResult.getNumericPrefix());
            value.setResultCommentCode10(rlTestResult.getResultCommentCode1());
            value.setResultCommentCode20(rlTestResult.getResultCommentCode2());
            value.setResultCommentCode30(rlTestResult.getResultCommentCode3());
            value.setResultCommentCode40(rlTestResult.getResultCommentCode4());
            value.setResultCommentDesc10(rlTestResult.getResultCommentDesc1());
            value.setResultCommentDesc20(rlTestResult.getResultCommentCode2());
            value.setResultCommentDesc30(rlTestResult.getResultCommentDesc3());
            value.setResultCommentDesc40(rlTestResult.getResultCommentDesc4());
            value.setNdSatYn(isTextBlockChanged(value, specimenNo) ? Variables.Y : Variables.N);
            String prevResultChanged = resultReleaseService.checkPreviousResult(value, String.valueOf(specimenNo), testCode, facilityId);
            String resultChangedYn = prevResultChanged;
            if (Variables.Y.equals(prevResultChanged)) {
                validateAndPerformInsertOrUpdateModifyReason(validateBeforeCommitInput, value, specimenNo, patientId, groupTestCode, testCode, remarkCode, remarkText, user, facilityId, validateBeforeCommitInput.getWsNo());
            }

            String resultNullYn = resultEntryService.getCheckResultNull(value, patientId, String.valueOf(specimenNo), facilityId, null, validateBeforeCommitInput.getLanguageId());

            if (Variables.A.equals(preStatus == null ? Variables.O : preStatus)) {
                resultChangedYn = Variables.Y;
                value.setStatus(Variables.R);
            }
            if (value.getStatus() == null) {
                resultChangedYn = Variables.Y;
                value.setStatus(Variables.R);
            }
            if (Variables.Y.equals(resultNullYn)) {
                if (Variables.Y.equals(testCodeMaster.getEssential())) {
                    value.setStatus(null);
                    resultChangedYn = Variables.N;
                }
            }
            if (Variables.Y.equals(resultChangedYn)) {
                if (Variables.N.equals(resultNullYn)) {
                    value.setStatus(Variables.R);
                }
            }
            if (Variables.Y.equals(resultChangedYn)) {
				if (value.getNumericResult() != null) {
					Double numericResult = helperService.parseDoubleSafe(value.getNumericResult(), 0.0);
					String numericPrefix = value.getNumericPrefix();
					levelOneReviewService.criticalReview(Variables.R, testCode, null, null, numericResult,
							numericPrefix, null, facilityId, specimenNo.toString(), value.getStatus(), null);
				}
            }
            if (value.getResultCommentCode1() != null) {
                HoldTabRequestDTO tabRequestDto = new HoldTabRequestDTO();
                InvestigationDTO investigationDTO = new InvestigationDTO();
                holdAndSaveService.getBloodGroupdRhesusCheck(tabRequestDto, investigationDTO);
            }
            value.setPreviousResultChangedYn(resultChangedYn);
            if (Variables.Y.equals(resultChangedYn)) {
                ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
                validationRequestDTO.setPatientId(patientId);
                validationRequestDTO.setSex(null);
                validationRequestDTO.setUserId(user);
                validationRequestDTO.setPerformSiteCode("");
                validationRequestDTO.setSectionCode(sectionCode);
                validationRequestDTO.setSourceCode("sourceX");
                validationRequestDTO.setNation("");
                validationRequestDTO.setSpecimenNo(String.valueOf(specimenNo));
                validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
                validationRequestDTO.setFacilityId(facilityId);
                validationRequestDTO.setLanguageId(validateBeforeCommitInput.getLanguageId());
                validationRequestDTO.setWsNo(validateBeforeCommitInput.getWsNo());
                validationRequestDTO.setApplicationVersion(Variables.APPLICATION_VERSION);

                String numericResultYn = testCodeMaster.getNumericResultYn();
                String deltaCheckYn = value.getDeltaCheckYn();
                if (Variables.Y.equals(numericResultYn)) {
                    if (Variables.Y.equals(deltaCheckYn)) {
                        mDeltaFoundYn = Variables.N;
                        mPrevDeltaResult = null;
                        mSpecDate = null;
                        Map<String, Object> deltaStatusMap = validationAndReflexTestsImpl.getDeltaResult(patientId, testCode);
                        mDeltaFoundYn = (String) deltaStatusMap.get("mDeltaFoundYn");
                        if (Variables.Y.equals(mDeltaFoundYn)) {
                            validationAndReflexTestsImpl.updateDeltaDetails(patientId, testCode, mSpecDate, value.getNumericResult(), validationRequestDTO);
                        } else {
                            validationAndReflexTestsImpl.insertDeltaDetails(patientId, testCode, mSpecDate, value.getNumericResult(), validationRequestDTO);
                        }
                    }
                }
                if (Variables.Y.equals(deltaCommCheckYn == null ? Variables.N : deltaCommCheckYn)) {
                    if (value.getResultCommentCode1() != null || value.getResultCommentCode2() != null
                            || value.getResultCommentCode3() != null || value.getResultCommentCode4() != null) {
                        Date specimenRegisteredDateTime = LevelOneReviewServiceImpl.convertLocalDateTimeToDate(validateBeforeCommitInput.getSpecimenRegisterDate());
                        levelOneReviewService.deltaReviewComment(patientId, testCode, value.getResultCommentCode1(), value.getResultCommentCode2(), value.getResultCommentCode3(), value.getResultCommentCode4(), specimenRegisteredDateTime, facilityId, user, validateBeforeCommitInput.getWsNo());
                    }
                }
                if (Variables.Y.equals(deltaOrgCheckYn == null ? Variables.N : deltaOrgCheckYn)) {
                    resultEntryService.getDeltaReviewOrganism(patientId, specimenNo.toString(), facilityId, testCode, groupTestCode, validationRequestDTO.getSpecimenRegisteredDate(), validationRequestDTO, validateBeforeCommitInput.getWsNo());
                }

                ReflexTextRequestDto requestDto = new ReflexTextRequestDto();
                requestDto.setResultComment1(value.getResultCommentCode1());
                requestDto.setResultComment2(value.getResultCommentCode2());
                requestDto.setResultComment3(value.getResultCommentCode3());
                requestDto.setResultComment4(value.getResultCommentCode4());
                requestDto.setPatientId(patientId);
                requestDto.setSpecimenNo(specimenNo.toString());
                requestDto.setFacilityId(facilityId);
                requestDto.setTestCode(value.getTestCode());
                requestDto.setGroupTestCode(groupTestCode);
                requestDto.setUserId(user);
                requestDto.setRlTextResultDTOList(value.getRlTextResultDTOList());
                performInsertReflexTextAndInsertTextSnomedPair(specimenNo, patientId, groupTestCode, testCode, facilityId, validateBeforeCommitInput.getWsNo(), requestDto);
                value.setRlTextResultDTOList(requestDto.getRlTextResultDTOList());

                if (Variables.R.equals(value.getStatus())) {
                    performInsertReferredResultText(specimenNo, patientId, testCode, groupTestCode, facilityId, sectionCode, user, validateBeforeCommitInput.getWsNo());
                }
                if (Variables.Y.equals(mirrorNdIntervalTestYn)) {
                    levelOneReviewService.updateIntervalTest(specimenNo, value.getGroupCode(), value.getTestCode(), validateBeforeCommitInput.getStatus(), Variables.R, validateBeforeCommitInput.getFacilityId(), specimenNo);
                }
                levelOneReviewService.insertResultLog(patientId, specimenNo, groupTestCode,
                        testCode, sectionCode, value.getStatisticsYn(),
                        value.getNumericPrefix(), value.getNumericResult(), value.getResultCommentCode1(),
                        value.getStatus(), facilityId, validateBeforeCommitInput.getWsNo(), user);
                if (Variables.Y.equals(validateBeforeCommitInput.getPatienMarkeryN())) {
                    performUpdatePatientMarker(validateBeforeCommitInput, value, patientId, testCode, specimenNo, facilityId, user);
                }
                if (Variables.R.equals(value.getStatus())) {
                    resultReleaseServiceImpl.checkAndUpdateG6pdSicc(value.getTestCode(), value.getResultCommentDesc1(), patientId);
                }
                if (Variables.R.equals(value.getStatus())) {
                    resultReleaseServiceImpl.updateRlRulesOnSpecimen(String.valueOf(specimenNo), testCode, facilityId, validateBeforeCommitInput.getWsNo(), user);
                }
                value.setReviewedById(user);
                value.setReviewedDate(LocalDateTime.now());

                resultReleaseServiceImpl.resultChangeRecGroupFirstReview(groupTestCode, testCode, value.getStatus(), Variables.A, user);
                String textBlockYn = validateBeforeCommitInput.getTextBlockChangedYn() == null ? Variables.N
                        : validateBeforeCommitInput.getTextBlockChangedYn();
                String ndUseEditorFeatureYn = validateBeforeCommitInput.getNdUseEditorFeatureYn();
                if ((Variables.Y.equals(textBlockYn)) && (ndUseEditorFeatureYn != null)) {
                    RlOleResultText oleResultText = rlOleResultTextRepository.getRlOleResText(patientId, specimenNo,
                            operatingFacilityId, groupTestCode, testCode);

                    if (oleResultText != null) {
                        resultReleaseServiceImpl.rlUpdTestNote(facilityId, patientId, specimenNo, testCode);
                    }
                }
            }
            investigationList.add(value);
        }
        ValidateBeforeCommitOutput output = new ValidateBeforeCommitOutput();
        output.setInvestigationList(investigationList);
        log.debug("Completed validation before commit for specimen: {}", validateBeforeCommitInput.getSpecimenNo());
        return output;
    }

     void performUpdatePatientMarker(ValidateBeforeCommitInput validateBeforeCommitInput, InvestigationResultDTO value, String patientId, String testCode, Long specimenNo, String facilityId, String user) {
        UpdatePatientMarkerDTO updatePatientMarker = new UpdatePatientMarkerDTO();
        updatePatientMarker.setPatientId(patientId);
        updatePatientMarker.setTestCode(testCode);
        updatePatientMarker.setNumericResult(value.getNumericResult());
        updatePatientMarker.setNumericPrefix(value.getNumericPrefix());
        updatePatientMarker.setResultCommentCode1(value.getResultCommentCode1());
        updatePatientMarker.setResultCommentDesc1(value.getResultCommentDesc1());
        updatePatientMarker.setResultCommentCode2(value.getResultCommentCode2());
        updatePatientMarker.setResultCommentDesc2(value.getResultCommentDesc2());
        updatePatientMarker.setResultCommentCode3(value.getResultCommentCode3());
        updatePatientMarker.setResultCommentDesc3(value.getResultCommentDesc3());
        updatePatientMarker.setResultCommentCode4(value.getResultCommentCode4());
        updatePatientMarker.setResultCommentDesc4(value.getResultCommentDesc4());
        updatePatientMarker.setSpecRegdDateTime(validateBeforeCommitInput.getSpecimenRegisterDate());
        updatePatientMarker.setSpecimenNo(specimenNo);
        updatePatientMarker.setFacilityId(facilityId);
        updatePatientMarker.setWsNo(validateBeforeCommitInput.getWsNo());
        updatePatientMarker.setCurrentUser(user);
        resultReleaseServiceImpl.updatePatientMarker(updatePatientMarker);
    }

     void performInsertReferredResultText(Long specimenNo, String patientId, String testCode, String groupTestCode, String facilityId, String sectionCode, String user, String workStationNo) {
        InsertReferredResultTextDTO insertReferredResultTextDTO = new InsertReferredResultTextDTO();
        insertReferredResultTextDTO.setSpecimenNo(specimenNo);
        insertReferredResultTextDTO.setPatientId(patientId);
        insertReferredResultTextDTO.setGroupTestCode(testCode);
        insertReferredResultTextDTO.setTestCode(groupTestCode);
        insertReferredResultTextDTO.setFacilityId(facilityId);
        insertReferredResultTextDTO.setSectionCode(sectionCode);
        insertReferredResultTextDTO.setWsNo(workStationNo);
        insertReferredResultTextDTO.setUserId(user);
        resultReleaseServiceImpl.insertReferredResultText(insertReferredResultTextDTO);
    }

     void validateAndPerformInsertOrUpdateModifyReason(ValidateBeforeCommitInput validateBeforeCommitInput, InvestigationResultDTO value, Long specimenNo, String patientId, String groupTestCode, String testCode, String remarkCode, String remarkText, String user, String facilityId, String wsNo) {
        String lModifyComponentsInd;
        String lOldNumericPrefix;
        String lOldNumericResult;
        if (Variables.Y.equals(validateBeforeCommitInput.getNdModifyResultYn()) && Variables.Y.equals(validateBeforeCommitInput.getModifyAbnormalResultYn())
                && (Variables.R.equals(value.getStatus()) || Variables.P.equals(value.getStatus()))
                && (validateBeforeCommitInput.getRemarkText() != null)) {

            if (!(Objects.equals(value.getNumericPrefix(),
                    value.getNumericPrefix0()))
                    || (!Objects.equals(value.getNumericResult(),
                    value.getNumericResult0()))) {
                lModifyComponentsInd = Variables.NM;
                lOldNumericPrefix = value.getNumericPrefix0();
                lOldNumericResult = value.getNumericResult0();
            } else {
                lModifyComponentsInd = null;
                lOldNumericPrefix = null;
                lOldNumericResult = null;
            }

            resultEntryService.insertOrUpdateModifyReason(specimenNo, patientId,
                    groupTestCode, testCode, remarkCode, remarkText, user, new Date(),
                    lOldNumericPrefix, lOldNumericResult, lModifyComponentsInd, facilityId, wsNo, facilityId,
                    user);
        }
    }

     void performInsertReflexTextAndInsertTextSnomedPair(Long specimenNo, String patientId, String groupTestCode, String testCode, String facilityId, String workStationNo, ReflexTextRequestDto requestDto) {
        resultEntryService.insertReflexText(requestDto);
        TextSnomedPairRequestDTO textSnomedPairRequestDTO = new TextSnomedPairRequestDTO();
        textSnomedPairRequestDTO.setSpecimenNo(specimenNo);
        textSnomedPairRequestDTO.setPatientId(patientId);
        textSnomedPairRequestDTO.setGroupTestCode(groupTestCode);
        textSnomedPairRequestDTO.setTestCode(testCode);
        textSnomedPairRequestDTO.setFacilityId(facilityId);
        textSnomedPairRequestDTO.setWsNo(workStationNo);
        resultReleaseServiceImpl.insertTextSnomedPair(textSnomedPairRequestDTO);
    }

     void validateAnatomyMarker(ValidateBeforeCommitInput input) {
        Long specimenNo = input.getSpecimenNo();
        RequestHeader reqHead = rlRequestHeaderRepository.getRequestHeaderBySpecimenNo(specimenNo);
        String anatomyUserMarkerCode = reqHead.getAnatomyUserMarkerCode();

        Object[] obj = rlSectionCtlRepository.findSectionControlValues(input.getSectionCode());
        String includeSampleCategory = obj[0].toString();

        if (Variables.Y.equalsIgnoreCase(includeSampleCategory) && anatomyUserMarkerCode == null) {
            String errorMessage = resultReleaseServiceImpl.getErrorMessageByErrorCode(
                    ErrorCodes.ERROR_RL7833, input.getLanguageId());
            log.error("Validation failed - missing anatomy marker for specimen: {}", specimenNo);
            throw new BusinessException(ErrorCodes.ERROR_RL7833, ErrorCodes.ERROR_RL7833 + "- " + errorMessage);
        }
    }

     String checkIntervalSpecimen(ValidateBeforeCommitInput input) {
        return resultEntryService.checkIntervalSpecimen(
                String.valueOf(input.getSpecimenNo()),
                input.getOperatingFacilityId());
    }

    @Override
	@org.springframework.transaction.annotation.Transactional(rollbackFor = {Exception.class})
	public Map<String, Object> releaseWhenButtonPressed(
			SaveTransactionDTO flrSaveTransactionDTO,
			String callingFunction)
			throws IOException, InterruptedException, ParseException, BusinessException {

		if (flrSaveTransactionDTO == null) {
			log.error("Test code is blank");
			throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Test code cannot be null or empty.");
		}

        if(flrSaveTransactionDTO.getWorkStationNo() == null){
            flrSaveTransactionDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
        }
        String markerCode = flrSaveTransactionDTO.getHistologicalMarkerCode();
        if (markerCode != null && !markerCode.isBlank()) {
            markerCode = markerCode.toUpperCase();
            flrSaveTransactionDTO.setHistologicalMarkerCode(markerCode);
            String longDesc = resultEntryErrorService.getLongDescByUserMarker(
                    markerCode,
                    flrSaveTransactionDTO.getFacilityId(),
                    flrSaveTransactionDTO.getLanguageId()
            );
            flrSaveTransactionDTO.setHistologicalMarkerDesc(longDesc);
        }
        Map<String, Object> result = new HashMap<>();

		log.info("Starting whenButtonPressed for function: {}", callingFunction);

		String pHaadColor = smFunctionControlRepository.getpHaadColourYn();
		String pHideDonorDtls = smFunctionControlRepository.getHideDonorDetails();

        Set<String> testCodes = flrSaveTransactionDTO.getTestCodes().stream().map(InvestigationResultDTO::getTestCode).collect(Collectors.toSet());
        List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
        Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));
        flrSaveTransactionDTO.getTestCodes().forEach(test -> test.setRlTestCode(testCodeMap.get(test.getTestCode())));

        Map<String, Object> responseMap = releaseButtonService.slrSaveTransaction(flrSaveTransactionDTO,
				callingFunction, pHaadColor, pHideDonorDtls);

		result.putAll(responseMap);

		log.info("Completed whenButtonPressed successfully.");

		return result;
	}
}
