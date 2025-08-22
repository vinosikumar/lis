package com.result.service.impl;

import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.AllowedForm;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.model.compositekeys.PrBarcodeScanDetailsId;
import com.result.model.compositekeys.RlTestResultId;
import com.result.repository.*;
import com.result.service.*;
import com.result.utils.NumericResultPrefixEvaluator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReleaseButtonServiceImpl implements ReleaseButtonService {

    @Autowired
    @Lazy
    private HoldAndSaveServiceimpl holdAndSaveServiceimpl;
    @Autowired
    @Lazy
    private ResultEntryService resultEntryService;
    private final ResultReleaseService resultReleaseService;
    private final ResultReleaseServiceImpl resultReleaseServiceImpl;
    private final ResultEntryRepository resultEntryRepository;
    private final RlParamRepository rlParamRepository;
    private final BtParamSceenPatinetRepository btParamSceenPatinetRepository;
    private final BdParamDonorRepository bdParamDonorRepository;
    private final HoldAndSaveService holdAndSaveService;
    private final ValidationAndReflexTests validationAndReflexTests;
    private final HelperService helperService;
    private final PrEncounterRepository prEncounterRepository;
    private final PrBarcodeScanDetailsRepository prBarcodeScanDetailsRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final RlRuleDeriveResultRepository rlRuleDeriveResultRepository;
    private final RuleDeriveResultDtlRepository ruleDeriveResultDtlRepository;
    private final RuleDeriveResultHdrRepository ruleDeriveResultHdrRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final TestFunctionRepository testFunctionRepository;
    private final RecordGroupRedisService recordGroupRedisService;

    private final LevelOneReviewServiceImpl levelOneReviewServiceImpl;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final LevelOneReviewService levelOneReviewService;
    private final RlTechnicianReviewRepository rlTechnicianReviewRepository;
    private final ResultEntryErrorService resultEntryErrorService;

    @Autowired
    @Lazy
    private LevelTwoReviewServiceImpl levelTwoReviewServiceImpl;

    private final SpecimenScanServiceImpl specimenScanServiceImpl;
    private final RlPatientClinicalTextRepository rlPatientClinicalTextRepository;
    private final SyUserLangVwRepository syUserLangVwRepository;
    private final RlTestCodeRepository rlTestCodeRepository;
    private final SmFunctionControlRepository smFunctionControlRepository;


    public static final String STATUS = "R";
	  public static final String RL_REPORTS_ENQUIRY = "RLRRSENQ";


    private final RlNotifyDetailsRepository rlNotifyDetailsRepository;
    private final RlResultTextRepository rlResultTextRepository;
    private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;

    /**
     * Processes the given transaction data when the button is pressed.
     * <p> WHEN_BUTTON_PRESSED
     * For each test code in the transaction, this method performs multiple validations,
     * retrieves result comment descriptions, checks uniqueness of result comments,
     * and verifies blood group and rhesus codes against patient data.
     * <p>
     * Alerts are generated when certain conditions are met (e.g., mismatches in blood group or rhesus codes).
     * The transaction results are saved for each test code.
     *
     * @param saveTransactionDTO the DTO containing transaction data including patient info,
     *                           test codes, section code, and language ID; must not be null
     * @return a map containing the result of the operation and alert information;
     *         keys include "alert" (map with alert details) and other save operation results
     * @throws IOException if an I/O error occurs during processing
     * @throws InterruptedException if the operation is interrupted during processing
     * @throws ParseException if parsing of any date or formatted data fails
     * @throws BusinessException if validation on result comment status or uniqueness fails
     * @throws NullPointerException if saveTransactionDTO or any required fields inside it are null
     */
    @Transactional(rollbackFor = {Exception.class})
    public Map<String, Object> whenButtonPressed (SaveTransactionDTO saveTransactionDTO, String callingFunction) throws IOException, InterruptedException, ParseException {
        String mStat = null;
        String lBloodGroup = null;
        String lRhesusCode = null;
        String lAntiBody = null;
        String rhPhenoTypeCode = null;
        String lCode = null;
        String lvMessageParam = null;
        String resultCommentDesc1 = null;
        String ndRhesusTest = null;
        String qStat = null;
        String rlPhenoTypeTest = null;
        String mirrorNdHmcYn = null;
        Map<String, Object> responseMap = new HashMap<>();

        Map<String, Object> result = new HashMap<>();
        Map<String, Object> alert = new HashMap<>();
        alert.put("isAlert",false);
        String testCode = null;
        String markerCode = saveTransactionDTO.getHistologicalMarkerCode();
        if (markerCode != null && !markerCode.isBlank()) {
            markerCode = markerCode.toUpperCase();
            saveTransactionDTO.setHistologicalMarkerCode(markerCode);
            String longDesc = resultEntryErrorService.getLongDescByUserMarker(
                    markerCode,
                    saveTransactionDTO.getFacilityId(),
                    saveTransactionDTO.getLanguageId()
            );
            saveTransactionDTO.setHistologicalMarkerDesc(longDesc);
        }
        Optional<RlRequestHeader> rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(helperService.parseLongSafe(saveTransactionDTO.getSpecimenNo(), 0L), saveTransactionDTO.getFacilityId());
        Set<String> testCodes = saveTransactionDTO.getTestCodes().stream().map(InvestigationResultDTO::getTestCode).collect(Collectors.toSet());
        List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
        Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));
        for (InvestigationResultDTO resultDTO :saveTransactionDTO.getTestCodes()){
            if(resultDTO.getGroupCode() == null) {
                resultDTO.setGroupCode(resultDTO.getTestCode());
            }
            Double calculatedNumericResult = NumericResultPrefixEvaluator.calcNumericResultBasedOnPrefix(helperService.safeCastObjectToDouble(resultDTO.getNumericResult(), null),resultDTO.getNumericPrefix());
            resultDTO.setCalculatedNumericResult(calculatedNumericResult == null ? null : String.valueOf(calculatedNumericResult));
            resultDTO.setRlTestCode(testCodeMap.get(resultDTO.getTestCode()));
            rlRequestHeader.ifPresent(resultDTO::setRlRequestHeader);
            log.info("Processing testCode: {} with resultCommentCode1: {}", resultDTO.getTestCode(), resultDTO.getResultCommentCode1());
            if (StringUtils.hasText(resultDTO.getResultCommentCode1())){
                Map<String, String> resultMap = resultEntryService.getResultCommentDescription(resultDTO.getTestCode(), resultDTO.getResultCommentCode1(), saveTransactionDTO.getSectionCode(), saveTransactionDTO.getLanguageId());
                mStat = (String) resultMap.get("status");
                resultCommentDesc1 = (String) resultMap.get("resultDesc");
                log.info("Result comment status: {}, description: {}", mStat, resultCommentDesc1);
                if (Variables.N.equals(mStat)){
                    log.error("BusinessException ERROR_RL1013: {}", resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1013, saveTransactionDTO.getLanguageId()));
                    throw new BusinessException(ErrorCodes.ERROR_RL1013,
                            ErrorCodes.ERROR_RL1013 + "- " + resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1013, saveTransactionDTO.getLanguageId()));
                } else if (Variables.S.equals(mStat)) {
                    log.error("BusinessException ERROR_RL1014: {}", resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1014, saveTransactionDTO.getLanguageId()));
                    throw new BusinessException(ErrorCodes.ERROR_RL1014,
                            ErrorCodes.ERROR_RL1014 + "- " + resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1014, saveTransactionDTO.getLanguageId()));
                }
                log.info("Validated uniqueness of result comments for testCode: {}", resultDTO.getTestCode());
                resultReleaseService.checkResultCommentUnique(resultDTO.getResultCommentCode1(), resultDTO.getResultCommentCode2(), resultDTO.getResultCommentCode3(),
                        resultDTO.getResultCommentCode4(), saveTransactionDTO.getLanguageId());
            }
            ndRhesusTest = String.valueOf(rlParamRepository.findRhesusTest());
            String btSectionCode = rlParamRepository.findBtSectionCode();
            rlPhenoTypeTest = rlParamRepository.findRhPhenoTypeTest();
            mirrorNdHmcYn = rlParamRepository.findHmcYnOrDefault();
            log.info("Blood group parameters: btSectionCode={}, ndRhesusTest={}, rlPhenoTypeTest={}, mirrorNdHmcYn={}",
                    btSectionCode, ndRhesusTest, rlPhenoTypeTest, mirrorNdHmcYn);
            checkBloodGroupPhenotypeConsistency(saveTransactionDTO, resultDTO, btSectionCode, alert, ndRhesusTest, rlPhenoTypeTest, mirrorNdHmcYn);
            saveTransactionDTO.setTestCodeDto(resultDTO);

        }
        try {
            responseMap = saveTransaction(saveTransactionDTO, callingFunction);
        } finally {
           cleanUpRecordGroup(saveTransactionDTO);
        }


        result.put("alert",alert);
        log.info("Completed whenButtonPressed with alert status: {}", alert.get("isAlert"));
        String prioritySpecimen = saveTransactionDTO.isPrioritySpecimen()
                ? YesOrNoValue.YES.getValue()
                : YesOrNoValue.NO.getValue();
        rlRequestHeaderRepository.updatePriorityStatus(prioritySpecimen, saveTransactionDTO.getSpecimenNo());
        saveClinicalHistoryData(saveTransactionDTO);
        result.putAll(responseMap);
        return result;
    }

    void cleanUpRecordGroup(SaveTransactionDTO saveTransactionDTO) {
        try{
            String currentDate = helperService.getCurrentDate();
            List<Map<String, Object>> rulesRg = recordGroupRedisService.fetchAllRecordRow(Variables.RULES_RG, Variables.RESULT_RG,
                    saveTransactionDTO.getUserId(), currentDate);
            List<Map<String, Object>> reflexTestsRg = recordGroupRedisService.fetchAllRecordRow(Variables.REFLEX_TESTS_RG, Variables.RESULT_RG,
                    saveTransactionDTO.getUserId(), currentDate);
            if(!CollectionUtils.isEmpty(rulesRg)) {
                recordGroupRedisService.deleteAllRecordRow(Variables.RULES_RG, Variables.RESULT_RG,
                        saveTransactionDTO.getUserId(), currentDate);
            }
            if(!CollectionUtils.isEmpty(reflexTestsRg)) {
                recordGroupRedisService.deleteAllRecordRow(Variables.REFLEX_TESTS_RG, Variables.RESULT_RG,
                        saveTransactionDTO.getUserId(), currentDate);
            }
        } catch (Exception e) {
            log.error("Error during cleanup in finally block", e);
        }
    }



    /**
     * Saves the clinical history data for a given transaction DTO.
     *
     * @param saveTransactionDTO DTO containing clinical comments and associated data.
     * @throws ParseException if date parsing fails during processing.
     */
    @Override
    public void saveClinicalHistoryData(SaveTransactionDTO saveTransactionDTO) throws DataAccessException {
        List<ClinicalCommentDTO> comments =  saveTransactionDTO.getClinicalHistory();
        Date now = new Date();
        Long specimenNo = helperService.convertStringToLong(saveTransactionDTO.getSpecimenNo());

        log.debug("Start saving clinical history data for specimenNo: {}, facilityId: {}",
                saveTransactionDTO.getSpecimenNo(), saveTransactionDTO.getFacilityId());

        int lSerialNo = rlPatientClinicalTextRepository.getMaxLineNo(
                specimenNo,
                saveTransactionDTO.getFacilityId()
        );


        if (comments != null && !comments.isEmpty()) {
            for (ClinicalCommentDTO dto : comments) {
                if(dto.getClinicalTextCode()!=null && !dto.getClinicalTextCode().isEmpty()) {
                    int existingCount = rlPatientClinicalTextRepository.getCountForSpecificTextCode(specimenNo, saveTransactionDTO.getPatientId(), dto.getClinicalTextCode());
                    String oldClinicalText = rlPatientClinicalTextRepository.getClinicalTextForUpdateForClinical(specimenNo, saveTransactionDTO.getPatientId(), dto.getClinicalTextCode());
                    String clinicalTextCode = dto.getClinicalTextCode();
                    String clinicalTextInsert = dto.getClinicalText();

                if (clinicalTextInsert != null && clinicalTextCode != null) {
                    RlPatientClinicalText rlPatientClinicalTextDTO = new RlPatientClinicalText();
                    lSerialNo = lSerialNo + 1;
                    rlPatientClinicalTextDTO.setClinicalText(clinicalTextInsert);
                    rlPatientClinicalTextDTO.setClinicalTextCode(clinicalTextCode);
                    rlPatientClinicalTextDTO.setAddedFacilityId(saveTransactionDTO.getFacilityId());
                    rlPatientClinicalTextDTO.setModifiedFacilityId(saveTransactionDTO.getFacilityId());
                    rlPatientClinicalTextDTO.setSpecimenNo(Long.valueOf(saveTransactionDTO.getSpecimenNo()));
                    rlPatientClinicalTextDTO.setPatientId(saveTransactionDTO.getPatientId());
                    rlPatientClinicalTextDTO.setAddedById(saveTransactionDTO.getUserId());
                    rlPatientClinicalTextDTO.setModifiedById(saveTransactionDTO.getUserId());
                    rlPatientClinicalTextDTO.setAddedAtWsNo(saveTransactionDTO.getWorkStationNo());
                    rlPatientClinicalTextDTO.setSerialNo((long) lSerialNo);
                    rlPatientClinicalTextDTO.setOperatingFacilityId(saveTransactionDTO.getFacilityId());
                    rlPatientClinicalTextDTO.setAddedDate(now);
                    rlPatientClinicalTextDTO.setModifiedDate(now);
                    rlPatientClinicalTextDTO.setModifiedAtWsNo(saveTransactionDTO.getWorkStationNo());

                        rlPatientClinicalTextRepository.save(rlPatientClinicalTextDTO);
                        log.debug("Saved clinical text: {} for code: {}", clinicalTextInsert, clinicalTextCode);
                    }
                    if(existingCount > 0 && (dto.getClinicalText() != null ? !dto.getClinicalText().equalsIgnoreCase(oldClinicalText) : oldClinicalText != null)) {
                        int rowsUpdated = rlPatientClinicalTextRepository.updateExistingRecords(
                                dto.getClinicalText(),
                                saveTransactionDTO.getUserId(),
                                saveTransactionDTO.getWorkStationNo(),
                                specimenNo,
                                saveTransactionDTO.getPatientId(),
                                dto.getClinicalTextCode()
                        );
                        if (rowsUpdated > 0) {
                            log.debug("updated" + rowsUpdated);
                        } else {
                            log.debug("No update performed.");
                        }
                    }

                }
            }
        }
    }

    public void saveNotifyRecords(SaveTransactionDTO dto) {
        List<NotifyRecord> incomingList = dto.getNotifyRecords();
        List<RLNotifyDetails> existingList = rlNotifyDetailsRepository
                .findBySpecimenNoOrdered(dto.getSpecimenNo());

        // If incoming list is null or empty, delete all existing and return
        if (incomingList == null || incomingList.isEmpty()) {
            rlNotifyDetailsRepository.deleteAllInBatch(existingList);
            return;
        }

        int incomingCount = incomingList.size();
        int existingCount = existingList.size();

        // Loop through incoming and update or insert accordingly
        for (int i = 0; i < incomingCount; i++) {
            NotifyRecord record = incomingList.get(i);

            if (i < existingCount) {
                RLNotifyDetails existing = existingList.get(i);

                rlNotifyDetailsRepository.updateNotifyDetailByMatch(
                        dto.getPatientId(),
                        record.getResultNotifyCode(),
                        record.getNotifyText(),
                        record.getUserId(),
                        record.getApplUserId(),
                        record.getNotifyDateTime(),
                        dto.getUserId(),
                        dto.getWorkStationNo(),
                        dto.getFacilityId(),
                        dto.getSpecimenNo(),
                        existing.getNotifyBy(),
                        existing.getNotifyTo(),
                        existing.getNotifyCode(),
                        existing.getNotifyText()
                );

            } else {
                // Insert new record
                rlNotifyDetailsRepository.insertNotifyDetail(
                        dto.getFacilityId(),
                        dto.getSpecimenNo(),
                        dto.getPatientId(),
                        record.getResultNotifyCode(),
                        record.getNotifyText(),
                        record.getUserId(),
                        record.getApplUserId(),
                        record.getNotifyDateTime(),
                        dto.getUserId(),
                        dto.getWorkStationNo(),
                        dto.getFacilityId()
                );
            }
        }

        // Delete extra existing records if any
        if (existingCount > incomingCount) {
            List<RLNotifyDetails> toDelete = existingList.subList(incomingCount, existingCount);
            rlNotifyDetailsRepository.deleteAllInBatch(toDelete);
        }
    }


    /**
     * Checks the consistency between blood group and phenotype codes for the given patient and test result.
     * <p>
     * This method validates the result comment codes against the patient's registered blood group,
     * rhesus code, and phenotype code. If inconsistencies are detected, it updates the alert map with appropriate messages
     * and clears inconsistent result comment codes.
     * <p>
     * The check is performed only if the given section code matches the blood transfusion section code,
     * and the result comment code is not null. It excludes patients identified as screen patients or donors.
     *
     * @param saveTransactionDTO the transaction data containing patient and section information; must not be null
     * @param resultDTO the test result data containing test codes and result comment codes; must not be null
     * @param btSectionCode the blood transfusion section code to compare against the transaction section code
     * @param alert a map to store alert flags and messages if inconsistencies are found; modified by this method
     * @param ndRhesusTest the test code identifying rhesus test
     * @param rlPhenoTypeTest the test code identifying phenotype test
     * @param mirrorNdHmcYn a flag indicating whether HMC mirror testing is enabled (expected "Y" or "N")
     * @throws IOException if an I/O error occurs during data retrieval
     * @throws InterruptedException if the thread executing this method is interrupted
     */
    void checkBloodGroupPhenotypeConsistency(SaveTransactionDTO saveTransactionDTO, InvestigationResultDTO resultDTO, String btSectionCode, Map<String, Object> alert, String ndRhesusTest, String rlPhenoTypeTest, String mirrorNdHmcYn) throws IOException, InterruptedException {
        String qStat;
        String lCode;
        String lvMessageParam;
        String lRhesusCode;
        String lBloodGroup;
        String rhPhenoTypeCode;
        String resultCommentDesc1;
        log.info("Checking blood group phenotype consistency for patientId: {}, testCode: {}", saveTransactionDTO.getPatientId(), resultDTO.getTestCode());
        if (btSectionCode.equals(saveTransactionDTO.getSectionCode()) && resultDTO.getResultCommentCode1() != null){
            String pScreenPatientId = String.valueOf(btParamSceenPatinetRepository.findScreenPatientIdOrDefault());
            String pScreenDonorId = bdParamDonorRepository.findScreenDonorIds();
            log.info("Screen patient ID: {}, donor ID: {}", pScreenPatientId, pScreenDonorId);
            if (!saveTransactionDTO.getPatientId().equals(pScreenPatientId) && !saveTransactionDTO.getPatientId().equals(pScreenDonorId)){
                CheckInPatBloodGroupResponse response = resultReleaseService.checkInPatBloodGroup(saveTransactionDTO.getPatientId());
                lBloodGroup = response.getBloodGroup();
                lRhesusCode = response.getRhesusCode();
                rhPhenoTypeCode = response.getRhPhenoTypeCode();

                log.info("Existing blood group info for patientId {}: BloodGroup={}, RhesusCode={}, RhPhenoTypeCode={}",
                        saveTransactionDTO.getPatientId(), lBloodGroup, lRhesusCode, rhPhenoTypeCode);
                String ndBloodGroupTest = String.valueOf(rlParamRepository.findBloodGroupTest());
                if (ndBloodGroupTest.equals(resultDTO.getTestCode())){
                    qStat = holdAndSaveService.checkForBloodGroup(resultDTO.getResultCommentCode1());
                    lCode = lBloodGroup;

                    if (lBloodGroup!=null && qStat.equals(Variables.Y)){
                        if (!Objects.equals(resultDTO.getResultCommentCode1(), lCode)){
                            lvMessageParam = lBloodGroup + "|" + lRhesusCode;
                            log.info("Blood group mismatch for patientId: {}, expected: {}, actual: {}", saveTransactionDTO.getPatientId(), lCode, resultDTO.getResultCommentCode1());
                            resultDTO.setResultCommentCode1(null);
                            resultCommentDesc1 = null;

                            alert.put("isAlert",true);
                            alert.put("message",buildErrorMessage(ErrorCodes.ERROR_RL7175, saveTransactionDTO.getLanguageId()));
                        }
                    }

                } else if (ndRhesusTest.equals(resultDTO.getTestCode())) {
                    qStat = holdAndSaveService.chechForRehsus(resultDTO.getResultCommentCode1());
                    lCode = lRhesusCode;

                    if (lRhesusCode!=null && qStat.equals(Variables.Y)){

                        if (!Objects.equals(resultDTO.getResultCommentCode1(), lCode)){
                            lvMessageParam = lBloodGroup + "|" + lRhesusCode;
                            log.info("Rhesus code mismatch for patientId: {}, expected: {}, actual: {}", saveTransactionDTO.getPatientId(), lCode, resultDTO.getResultCommentCode1());
                            resultDTO.setResultCommentCode1(null);
                            resultCommentDesc1 = null;

                            alert.put("isAlert",true);
                            alert.put("message",buildErrorMessage(ErrorCodes.ERROR_RL7175, saveTransactionDTO.getLanguageId()));
                        }
                    }
                } else if (rlPhenoTypeTest.equals(resultDTO.getTestCode()) && mirrorNdHmcYn.equals(Variables.N)) {
                    lCode = rhPhenoTypeCode;
                    if (rhPhenoTypeCode!=null){
                        qStat = Variables.Y;
                    } else {
                        qStat = Variables.N;
                    }
                    if (!Objects.equals(resultDTO.getResultCommentCode1(), lCode)){
                        log.info("Phenotype mismatch for patientId: {}, expected: {}, actual: {}", saveTransactionDTO.getPatientId(), lCode, resultDTO.getResultCommentCode1());
                        alert.put("isAlert",true);
                        alert.put("message",buildErrorMessage(ErrorCodes.ERROR_RL7176, saveTransactionDTO.getLanguageId()));
                    }
                }
            }
        }
    }

    /**
     * Saves a transaction and processes investigation results, including validations,
     * checks for abnormal/normal/technical review requirements, printing decisions,
     * and request header updates.
     *
     * @param saveTransactionDTO The DTO containing transaction and patient details.
     * @return A map containing the outcome of the transaction, including any button properties and flags.
     * @throws IOException If an I/O error occurs during result validation or service interactions.
     * @throws InterruptedException If the operation is interrupted.
     * @throws ParseException If there is a date parsing error.
     */
    @Override
    public Map<String, Object> saveTransaction(SaveTransactionDTO saveTransactionDTO, String callingFunction) throws IOException, InterruptedException, ParseException {
        String vSpecimenNo = null;
        String pBillErrorYn = YesOrNoValue.NO.getValue();
        String pCommittedYn;
        String ndPrintResultYn = null;
        String ndUpdReqHdrYn = null;
        String lShouldPrintYn = null;
        String vPrintYn = null;
        String pPrintResultYn = null;
        int ndInsertSpecimenForPrint = 0;
        int ndBloodCounter = 0;
        String lSpecialtyCode = null;
        String lPatientClass = null;
        String functionId = Variables.RESULT_ENT_SPEC;
        Date vDate = null;
        String ndInsertTechnicalReviewYn = null;
        int ndInsertTech = 0;
        String ndHmcYn = null;
        String ndInsertAbnormalReviewYn = null;
        String ndInsertNormalReviewYn = null;
        String lvMessageRefId = null;
        int ndInsertAbn = 0;
        int ndInsertNor = 0;
        int pNearCrossedTat = 0;
        String lSpecimenNo = saveTransactionDTO.getSpecimenNo();
        String lPatientId = saveTransactionDTO.getPatientId();
        String numericResult = saveTransactionDTO.getNumericResult();
        String facilityId = saveTransactionDTO.getFacilityId();
        String applicationVersion = saveTransactionDTO.getApplicationVersion();

        String performSiteCode = saveTransactionDTO.getPerformSiteCode();
        String sectionCode = saveTransactionDTO.getSectionCode();
        String episodeType = saveTransactionDTO.getEpisodeType();
        String userId=saveTransactionDTO.getUserId();
        String orderId = null;
        String orderTypeCode = null;
        String encounterId = null;
        String languageId = saveTransactionDTO.getLanguageId();
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> modifyMap = syUserLangVwRepository.findResultAndPrintDraft(facilityId, userId, sectionCode);

        String modifyResultYn =  helperService.safeCastObjectToString(modifyMap.get("MODIFY_RESULT_YN"));
        Map<String ,Object> patientData = resultEntryService.getDaysAndGenderForPatient(lPatientId);
        String sex = helperService.safeCastObjectToString(patientData.get("sex"));

        String useSectionWordYn = rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(facilityId,sectionCode);
        if (lSpecimenNo != null) {
                vSpecimenNo = lSpecimenNo;
                result.put("buttonProperties",resultReleaseService.enableDisableButtons("D", functionId));
                pBillErrorYn = Variables.N;
                pCommittedYn = null;
                ndPrintResultYn = Variables.N;
                ndUpdReqHdrYn = Variables.N;

            log.info("Performing validation for PatientId: {}", lPatientId);
            ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
            validationRequestDTO.setPatientId(lPatientId);
            validationRequestDTO.setFacilityId(facilityId);
            validationRequestDTO.setApplicationVersion(applicationVersion);
            validationRequestDTO.setPerformSiteCode(performSiteCode);
            validationRequestDTO.setSectionCode(sectionCode);
            validationRequestDTO.setLanguageId(languageId);
            validationRequestDTO.setListOfTestCodes(saveTransactionDTO.getTestCodes());
            validationRequestDTO.setUserId(userId);
            validationRequestDTO.setWsNo(saveTransactionDTO.getWorkStationNo());
            validationRequestDTO.setSpecimenNo(saveTransactionDTO.getSpecimenNo());

                if (pBillErrorYn.equalsIgnoreCase(YesOrNoValue.NO.getValue())) {
                    rlFunction(validationRequestDTO);

                validationAndReflexTests.rlDerive(validationRequestDTO);
                ValidateBeforeCommitInput commitInput = new ValidateBeforeCommitInput();
                commitInput.setTestCodes(saveTransactionDTO.getTestCodes());
                commitInput.setFacilityId(facilityId);
                commitInput.setSex(sex);
                commitInput.setSourceCode(saveTransactionDTO.getSourceCode());
                commitInput.setNationalityCode(saveTransactionDTO.getNationalityCode());
                commitInput.setLanguageId(languageId);
                commitInput.setSpecimenNo(Long.valueOf(lSpecimenNo));
                commitInput.setPatientId(lPatientId);
                commitInput.setPerformSiteCode(saveTransactionDTO.getPerformSiteCode());
                commitInput.setEpisodeType(episodeType);
                commitInput.setSectionCode(sectionCode);
                commitInput.setStatus(saveTransactionDTO.getStatus());
                commitInput.setUser(saveTransactionDTO.getUserId());
                commitInput.setPOrgMultiStg(resultEntryRepository.countOrgMultiStage());
                commitInput.setOperatingFacilityId(saveTransactionDTO.getFacilityId());
                commitInput.setSpecimenRegisterDate(saveTransactionDTO.getSpecimenRegisterDate());
                commitInput.setRemarkText(saveTransactionDTO.getModifiedText());
                commitInput.setRemarkCode(saveTransactionDTO.getModifiedCode());
                commitInput.setNdModifyResultYn(modifyResultYn);
                commitInput.setWsNo(saveTransactionDTO.getWorkStationNo());

                if (commitInput.getRemarkCode() != null && commitInput.getRemarkText() != null) {
                    commitInput.setNdModifyFlagYn(YesOrNoValue.YES.getValue());
                } else {
                    commitInput.setNdModifyFlagYn(YesOrNoValue.NO.getValue());
                }

                commitInput.setAnatomyUserMarkerCode(saveTransactionDTO.getHistologicalMarkerCode());
                ValidateBeforeCommitOutput validateBeforeCommitOutput = resultReleaseService.validateBeforeCommit(commitInput, callingFunction);

                ndHmcYn = rlParamRepository.getNdHmcYNValue();
                ndInsertAbn = validateBeforeCommitOutput.getNdInsertAbn();
                ndInsertAbnormalReviewYn = validateBeforeCommitOutput.getNdInsertAbnormalReviewYn();
                ndInsertNormalReviewYn = validateBeforeCommitOutput.getNdInsertNormalReviewYn();
                ndInsertTech = validateBeforeCommitOutput.getNdInsertTech();
                ndInsertTechnicalReviewYn = validateBeforeCommitOutput.getNdInsertTechnicalReview();
                ndInsertNor = validateBeforeCommitOutput.getNdInsertNor();
                log.info("callingFunction: {}", callingFunction);
                Map<String, Object> checkResultStatus = resultReleaseService.checkResultStatus(saveTransactionDTO.getTestCodes(), null,
                        Long.parseLong(lSpecimenNo), Variables.R, facilityId, validationRequestDTO.getSourceCode(), saveTransactionDTO.getSourceType(), validationRequestDTO.getUserId(), saveTransactionDTO.getWorkStationNo(), null,
                        lPatientId, languageId,applicationVersion,callingFunction);
                ndPrintResultYn = checkResultStatus.get("printResultYn") != null ? (String) checkResultStatus.get("printResultYn") : null;
                ndInsertSpecimenForPrint = checkResultStatus.get("insertSpecimenForPrint") != null ? (int) checkResultStatus.get("insertSpecimenForPrint") : 0;
                orderId = checkResultStatus.get("orderId") != null ? (String) checkResultStatus.get("orderId") : null;
                orderTypeCode = checkResultStatus.get("orderTypeCode") != null ? (String) checkResultStatus.get("orderTypeCode") : null;
                encounterId = checkResultStatus.get("encounterId") != null ? (String) checkResultStatus.get("encounterId") : null;
                ndUpdReqHdrYn = checkResultStatus.get("ndUpdReqHdrYn") != null ? checkResultStatus.get("ndUpdReqHdrYn").toString() : YesOrNoValue.NO.getValue();
                saveTransactionDTO.setOrderId(orderId);
                saveTransactionDTO.setOrderTypeCode(orderTypeCode);
                saveTransactionDTO.setEncounterId(encounterId);

                String anatomyUserMarkerCode = commitInput.getAnatomyUserMarkerCode();
                if (anatomyUserMarkerCode != null) {
                    holdAndSaveService.updateSampleMarkerCode(lPatientId, Long.valueOf(lSpecimenNo), anatomyUserMarkerCode, facilityId, saveTransactionDTO.getWorkStationNo(), userId);
                }
                log.info("updateRequestHeaderYn callingFunction: {}, ndUpdReqHdrYn: {}", callingFunction, ndUpdReqHdrYn);
                if (ndUpdReqHdrYn.equals(Variables.Y) && !"HOLD".equals(callingFunction)) {
                    resultReleaseService.updateRequestHeader(lPatientId, lSpecimenNo, facilityId, validationRequestDTO.getUserId(), languageId);
                }
                lShouldPrintYn = Variables.Y;
                String ndIntervalTestYn = resultEntryService.checkIntervalSpecimen(lSpecimenNo, facilityId);
                log.info("Preparing final transaction data for specimenNo={}", lSpecimenNo);
                prepareTransactionData(saveTransactionDTO, ndIntervalTestYn, ndPrintResultYn, ndInsertSpecimenForPrint, lShouldPrintYn, lSpecimenNo, facilityId, vPrintYn, pPrintResultYn, sectionCode, lPatientId, languageId, validationRequestDTO, saveTransactionDTO.getTestCodes(), episodeType, useSectionWordYn, orderId, orderTypeCode, vDate, ndBloodCounter, encounterId, lSpecialtyCode, lPatientClass, functionId, result, ndInsertTechnicalReviewYn, ndInsertTech, applicationVersion, ndHmcYn, lvMessageRefId, ndInsertAbnormalReviewYn, ndInsertAbn, ndInsertNormalReviewYn, ndInsertNor, callingFunction, saveTransactionDTO.getWorkStationNo());
            }
            Date dateSave = new Date();
            for (InvestigationResultDTO testCodeData : saveTransactionDTO.getTestCodes()) {
                if("HOLD".equals(callingFunction)) {
                    testCodeData.setStatus(Variables.H);
                }
                saveRlTestResult(testCodeData, lSpecimenNo, lPatientId, facilityId, sectionCode, userId, dateSave, languageId, saveTransactionDTO.getWorkStationNo());
            }
            saveNotifyRecords(saveTransactionDTO);
            log.info("Completed saveTransaction for specimenNo={}", lSpecimenNo);
        }

        return result;
    }
    /**
     * save the test result to the database
     * @param testCode
     * @param specimenNo
     * @param patientId
     * @param facilityId
     * @param sectionCode
     * @param userId
     * @param testDate
     */
   
    void saveRlTestResult(InvestigationResultDTO testCode, String specimenNo, String patientId,
            String facilityId, String sectionCode, String userId, Date testDate,String languageId, String workStationNo) throws IOException, InterruptedException, DataAccessException {
        String testCode1 = testCode.getTestCode();

        RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(testCode.getTestCode(),specimenNo, testCode.getGroupCode());

        RlTestCode rlTestCode = testCode.getRlTestCode();

        if(rlTestResult == null) {
            rlTestResult = new RlTestResult();
        }

        if(rlTestResult.getRuleCode() == null){
            rlTestResult.setRuleCode(testCode.getRuleCode());
        }

        setMdroYn(testCode, sectionCode, specimenNo, rlTestResult, languageId);

        String status = testCode.getStatus();
        RlTestResultMapper.toEntity(testCode,rlTestResult);

        rlTestResult.setTestMethodCode(testCode.getTestMethodCode());

        rlTestResult.setHideResultComments(testCode.getHc());

        setLowHighCriticalValues(rlTestResult, testCode, patientId, specimenNo, facilityId);

        setIfPresent(testCode::getMarkedPathStatus, rlTestResult::setMarkedPathStatus);
        setIfPresent(testCode::getReviewMarkedUserId, rlTestResult::setReviewMarkedUserId);
        setIfPresent(testCode::getReviewMarkedDate, rlTestResult::setReviewMarkedDate);
        setIfPresent(testCode::getMarkedTechStatus, rlTestResult::setMarkedTechStatus);
        setIfPresent(testCode::getDeltaFailVariation, rlTestResult::setDeltaFailVariation);
        setIfPresent(testCode::getModified, rlTestResult::setModified);
        setIfPresent(testCode::getModifyLogSeqNo, rlTestResult::setModifyLogSeqNo);
        setIfPresent(testCode::getRuleStatus, rlTestResult::setRuleStatus);
        setIfPresent(testCode::getRulePathReviewType, rlTestResult::setRulePathReviewType);

        rlTestResult.setSectionCode(sectionCode);
        rlTestResult.setAddedAtWsNo(workStationNo);
        rlTestResult.setAddedFacilityId(facilityId);
        rlTestResult.setModifiedAtWsNo(workStationNo);
        rlTestResult.setModifiedFacilityId(facilityId);
        rlTestResult.setTestUnits(rlTestCode.getTestUnits());
        if(status != null && !Variables.H.equals(status)) {
            rlTestResult.setReviewedById(userId);
            rlTestResult.setReviewedDate(testDate);
            rlTestResult.setReleasedById(userId);
            rlTestResult.setReleasedDate(testDate);
        }
        rlTestResult.setReflexBeforeRelease(testCode.getReflexBeforeReleaseYn());

        rlTestResult.setModifiedDate(testDate);
        saveTextResult(testCode,patientId,facilityId,specimenNo,userId, workStationNo);
        rlTestResultRepository.save(rlTestResult);
    }

    @Transactional
    void saveTextResult(InvestigationResultDTO investigationResultDTO, String patientId, String facilityId, String specimenNo, String userId, String wsNo) {
        String testCode = investigationResultDTO.getTestCode();
        String groupTestCode = investigationResultDTO.getGroupCode();
        Long specimen = helperService.parseLongSafe(specimenNo, 0L);
        List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimen, testCode);
        rlResultTextRepository.deleteAllInBatch(existingTextResult);
        if (investigationResultDTO.getRlTextResultDTOList() == null || investigationResultDTO.getRlTextResultDTOList().isEmpty())
            return;
        for (RlTextResultDTO rlTextResultDTO : investigationResultDTO.getRlTextResultDTOList()) {
            long lSerialNo = rlResultTextRepository.findMaxSerialNo(patientId,
                    specimen, facilityId, investigationResultDTO.getGroupCode(),
                    investigationResultDTO.getTestCode());

            Optional<RlResultText> existingData = rlResultTextRepository
                    .findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(specimen, testCode,
                            groupTestCode, rlTextResultDTO.getResultTextCode(),
                            patientId);
            if (existingData.isEmpty()) {

                RlResultText result = new RlResultText();
                result.setSpecimenNo(specimen);
                result.setPatientId(patientId);
                result.setGroupTestCode(groupTestCode);
                result.setTestCode(testCode);
                result.setResultTextCode(rlTextResultDTO.getResultTextCode());
                result.setResultText(rlTextResultDTO.getResultText());
                result.setUserMarkerCode(null);
                result.setHideTextYn(rlTextResultDTO.getHideTextYn());
                result.setCancerRegisterYn(rlTextResultDTO.getCancelRegisterYn());
                result.setDiagnosisYn(rlTextResultDTO.getDiagnosisYn());
                result.setSerialNo(++lSerialNo);
                result.setAddedById(userId);
                result.setModifiedById(userId);
                result.setAddedDate(new Date());
                result.setModifiedDate(new Date());
                result.setOperatingFacilityId(facilityId);
                result.setAddedFacilityId(facilityId);
                result.setModifiedFacilityId(facilityId);
                result.setAddedAtWsNo(wsNo);
                result.setModifiedAtWsNo(wsNo);
                rlResultTextRepository.save(result);
            }
        }

    }

     void setLowHighCriticalValues(RlTestResult rlTestResult,InvestigationResultDTO testCode,String patientId,String specimenNo, String facilityId) throws IOException, InterruptedException {
        Map<String ,Object> patientData = resultEntryService.getDaysAndGenderForPatient(patientId);
        RlTestCode rlTestCode = testCode.getRlTestCode();
        String age = helperService.safeCastObjectToString(patientData.get("dateOfBirth"));
        String sex = patientData.get("sex") != null ? patientData.get("sex").toString() : Variables.U;

        Double numericResultVal = helperService.parseDoubleSafe(testCode.getNumericResult(), 0.0);
        Map<String, Object> highOrLowIndicator = resultEntryService.getAgeRangeInResult(sex, age, testCode.getTestCode(), specimenNo,facilityId,testCode.getNumericPrefix(), numericResultVal, patientId);

        String ageRangeHighObj = helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeHigh"));
        BigDecimal ageRangeHigh = helperService.parseBigDecimalSafe(ageRangeHighObj, null);

        String ageRangeLowObj = helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeLow"));
        BigDecimal ageRangeLow = helperService.parseBigDecimalSafe(ageRangeLowObj, null);

        if (ageRangeHigh != null) {
            rlTestResult.setAgeRangeHigh(ageRangeHigh);
        }
        if (ageRangeLow != null) {
            rlTestResult.setAgeRangeLow(ageRangeLow);
        }
        BigDecimal lowValueCritical = null;
        BigDecimal highValueCritical = null;
        if(Variables.Y.equals(rlTestCode.getAgeSexRangeYn())) {
            lowValueCritical = helperService.parseBigDecimalSafe(helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeLowCritical")),null);
            highValueCritical = helperService.parseBigDecimalSafe(helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeHighCritical")),null);

        } else {
            lowValueCritical =  rlTestCode.getLowValueCritical() != null ? BigDecimal.valueOf(rlTestCode.getLowValueCritical()) : null;
            highValueCritical = rlTestCode.getHighValueCritical() != null ? BigDecimal.valueOf(rlTestCode.getHighValueCritical()) : null;
        }

        rlTestResult.setAddedFacilityId(facilityId);
        rlTestResult.setModifiedFacilityId(facilityId);

        double lowCriticalValue = lowValueCritical == null ? 0.0 : lowValueCritical.doubleValue();
        double highCriticalValue = highValueCritical == null ? 0.0 : highValueCritical.doubleValue();
        Optional<String> parameterStopCriStr = smFunctionControlRepository.getStopCriticalStr();
        String result = resultEntryService.getCriticalReview(numericResultVal, testCode.getNumericPrefix() , rlTestCode.getCriticalRangeYn(), lowCriticalValue,
                highCriticalValue, parameterStopCriStr, helperService.safeCastObjectToString(highOrLowIndicator.get("vStatus")));

        String highLowInd = helperService.safeCastObjectToString(highOrLowIndicator.get("highLowIndicator"));
        highLowInd = StringUtils.hasText(highLowInd) ? highLowInd : null;

        rlTestResult.setLowValueCritical(lowValueCritical);
        rlTestResult.setHighValueCritical(highValueCritical);
        if(StringUtils.hasText(testCode.getNumericResult())) {
            rlTestResult.setHighLowInd(highLowInd);
            rlTestResult.setCriticalValue(result);
        } else {
            rlTestResult.setHighLowInd(null);
            rlTestResult.setCriticalValue(null);
        }

    }

    private <T> void setIfPresent(Supplier<T> key, Consumer<T> setter) {
        T value = key.get();
        if (value != null) {
            setter.accept(value);
        }
    }
    /**
     * Handles the detailed transaction flow for a laboratory specimen including validation checks,
     * print status determination, infection handling, barcode scanning setup, report generation,
     * SMS notifications, and specimen locking.
     *
     * <p>This method performs conditional operations based on various flags like
     * {@code ndIntervalTestYn}, {@code ndPrintResultYn}, and others to determine the required
     * transaction steps. It also throws {@link BusinessException} in case of specific business rule violations.</p>
     *
     * @param saveTransactionDTO              DTO containing transaction data.
     * @param ndIntervalTestYn               Flag to determine if interval test processing is required.
     * @param ndPrintResultYn                Flag to determine if result printing is enabled.
     * @param ndInsertSpecimenForPrint       Count indicating if specimen needs to be inserted for printing.
     * @param lShouldPrintYn                 Flag to determine if printing should occur.
     * @param lSpecimenNo                    Specimen number identifier.
     * @param facilityId                     Identifier for the facility.
     * @param vPrintYn                       Output flag for print status.
     * @param pPrintResultYn                 Output flag for print result status.
     * @param sectionCode                    Code for the lab section.
     * @param lPatientId                     Patient identifier.
     * @param languageId                     Identifier for the user's language.
     * @param validationRequestDTO           DTO containing request validation info.
     * @param testCodes                      List of test codes involved in the transaction.
     * @param episodeType                    Type of medical episode.
     * @param useSectionWordYn              Flag indicating if section-specific document copy is needed.
     * @param orderId                        Identifier for the order.
     * @param orderTypeCode                  Code for the order type.
     * @param vDate                          Date object for infection result.
     * @param ndBloodCounter                 Counter for blood-related processing.
     * @param encounterId                    Identifier for the patient encounter.
     * @param lSpecialtyCode                 Specialty code related to the patient.
     * @param lPatientClass                  Class of the patient (e.g., inpatient/outpatient).
     * @param functionId                     Functional ID for screen or module.
     * @param result                         Map to store result values and button configurations.
     * @param ndInsertTechnicalReviewYn      Flag for triggering technical review processing.
     * @param ndInsertTech                   Count for technical reviews.
     * @param applicationVersion             Version of the application in use.
     * @param ndHmcYn                        Flag indicating HMC-related processing.
     * @param lvMessageRefId                 Reference ID for the error message.
     * @param ndInsertAbnormalReviewYn      Flag for abnormal review.
     * @param ndInsertAbn                   Count for abnormal reviews.
     * @param ndInsertNormalReviewYn        Flag for normal review.
     * @param ndInsertNor                   Count for normal reviews.
     *
     * @throws ParseException                If parsing of date or data format fails.
     * @throws IOException                   If there is an I/O issue during document copy or saving.
     * @throws InterruptedException          If any thread operations are interrupted.
     * @throws BusinessException             If business rule validations fail during processing.
     */

  void prepareTransactionData(SaveTransactionDTO saveTransactionDTO, String ndIntervalTestYn, String ndPrintResultYn, int ndInsertSpecimenForPrint, String lShouldPrintYn, String lSpecimenNo, String facilityId, String vPrintYn, String pPrintResultYn, String sectionCode, String lPatientId, String languageId, ValidationRequestDTO validationRequestDTO, List<InvestigationResultDTO> testCodes, String episodeType, String useSectionWordYn, String orderId, String orderTypeCode, Date vDate, int ndBloodCounter, String encounterId, String lSpecialtyCode, String lPatientClass, String functionId, Map<String, Object> result, String ndInsertTechnicalReviewYn, int ndInsertTech, String applicationVersion, String ndHmcYn, String lvMessageRefId, String ndInsertAbnormalReviewYn,
                                        int ndInsertAbn, String ndInsertNormalReviewYn, int ndInsertNor, String callingFunction, String workStationNo) throws ParseException, IOException, InterruptedException, NumberFormatException {
        String vInfectionPrintYn;
        String globalResonCode;
        String pEncounterId;
        String lReportExecInd;
        Date ndCreatedDateTime;
        String lToPrintYn;
        String vStat;
        String lRemarksRequiredYn;
        String pBarScanCheck;
        String globalIsOk;
        String lPrintCaNoteYn;
        String lStat;
        int pNearCrossedTat;
        String ndSessionId;
        String pBillErrorYn;
        String globalRemarks;
        int pBarManRea;
        int pSmsNotiDepFaci;
        String lAlertRequiredYn;
        String lBaseUrl;
        String lEntry;
        String globalRemarksRequired;
        int lCount;
        String pCommittedYn;
        String lScanRequiredYn;
        Map<String, Object> alert = new HashMap<>();
        alert.put("isAlert", false);


        if (ndIntervalTestYn.equals(Variables.Y)) {
            if (Variables.Y.equals(ndPrintResultYn) && ndInsertSpecimenForPrint > 0) {
                lShouldPrintYn = resultReleaseService.checkShouldPrintYn(lSpecimenNo, facilityId);
                vPrintYn = Variables.N;
                pPrintResultYn = Variables.N;
            }
        }
            if (Variables.Y.equals(ndPrintResultYn) || ndInsertSpecimenForPrint >0 &&
                    lShouldPrintYn.equals(Variables.Y) && !"HOLD".equals(callingFunction)) {
                vStat = resultReleaseService.getPrintStatus(facilityId, sectionCode);
                log.info("vStat callingFunction: {}, vStat: {}", callingFunction, vStat);
                if (Variables.Y.equals(vStat)){
                	Long specimenId = helperService.convertStringToLong(lSpecimenNo);
                    vStat = levelOneReviewServiceImpl.getRequestStatus(lPatientId, specimenId, facilityId, languageId);
                    
                    if (Variables.Y.equals(vStat)){
                        vPrintYn = Variables.Y;
                    }
                } else {
                    vPrintYn = Variables.N;
                }

                if (Variables.Y.equals(vPrintYn)){
                    ndCreatedDateTime = rlParamRepository.getServerDate();
                    ndSessionId = rlParamRepository.getSessionId();
                    resultReleaseService.insertSyBgRepGenRequest(lPatientId, lSpecimenNo, String.valueOf(ndCreatedDateTime),ndSessionId, facilityId, sectionCode,null,
                            validationRequestDTO.getUserId(),workStationNo,workStationNo, testCodes);
                }
            }
            if ("Y".equals(ndPrintResultYn) || ndInsertSpecimenForPrint >0 &&
                    lShouldPrintYn.equals("Y") && !"HOLD".equals(callingFunction)){
                if (!Variables.R.equals(episodeType)){

                    if (useSectionWordYn.equals(Variables.Y)){
                        lBaseUrl = resultReleaseService.getCrUrlForWP(Variables.MSWLR);
                        if (lBaseUrl!=null){
                            resultReleaseService.copyWpDocForCrRep(lBaseUrl, Long.valueOf(lSpecimenNo), lPatientId, facilityId);
                        }
                    }
                }

                if (Variables.Y.equals(vPrintYn) && Variables.Y.equals(pPrintResultYn)){
                    lPrintCaNoteYn = Variables.N;
                    lCount = resultReleaseService.checkPendingWordResult(lPatientId, lSpecimenNo, facilityId);

                    if (lCount>0){
                        lPrintCaNoteYn = Variables.Y;
                    }
                }
            }

            if (orderId !=null){
                lStat = resultReleaseService.updateOrderStatus(lSpecimenNo, facilityId, orderTypeCode, orderId, saveTransactionDTO.getUserId());

                if (Variables.E.equals(lStat)){
                    throw new BusinessException(ErrorCodes.ERROR_RL3244,
                            ErrorCodes.ERROR_RL3244 + "- " + resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId));
                }
            }

            vInfectionPrintYn = Variables.N;
            if (Variables.Y.equals(ndPrintResultYn) && !"HOLD".equals(callingFunction)){
                Map<String, Object> infectionDetails = resultReleaseService.getInfectionDetails(lPatientId, lSpecimenNo, facilityId, String.valueOf(validationRequestDTO.getSpecimenRegisteredDate()), null,
                        validationRequestDTO.getSourceCode(), validationRequestDTO.getUserId(), workStationNo);
                vDate = (Date) infectionDetails.get("vDate");
            }

            ndBloodCounter = ndBloodCounter + 1;
            pCommittedYn = Variables.N;
            pBarManRea = rlParamRepository.getBarcodeScanningApplicableCount();

            if (pBarManRea>0) {
                pEncounterId = resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(lPatientId, lSpecimenNo, facilityId);
                Object[] encounterAndFacility = prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility(lPatientId, encounterId, facilityId);

                if (encounterAndFacility != null && encounterAndFacility.length >= 2) {
                    lSpecialtyCode = encounterAndFacility[0] != null ? encounterAndFacility[0].toString() : null;
                    lPatientClass = encounterAndFacility[1] != null ? encounterAndFacility[1].toString() : null;
                }

                rlParamRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility(lPatientId, encounterId, facilityId);
                Map<String, Object> checkBarScanSetup = resultReleaseService.rlCheckBarScanSetup(functionId, lPatientClass);
                lAlertRequiredYn = (String) checkBarScanSetup.get("lAlertRequiredYn");
                lRemarksRequiredYn = (String) checkBarScanSetup.get("lRemarksRequiredYn");
                lScanRequiredYn = (String) checkBarScanSetup.get("lScanRequiredYn");
                pBarScanCheck = String.valueOf(Integer.parseInt(lSpecimenNo) - 1);
                lEntry = pBarScanCheck.equals(Variables.DOLLAR) ? Variables.S : Variables.M;

                globalResonCode = null;
                globalRemarks = null;
                globalIsOk = null;
                globalRemarksRequired = lRemarksRequiredYn;

                if (!pBarScanCheck.equals(Variables.DOLLAR)) {

                    if (!lScanRequiredYn.equals(Variables.Y)) {
                        globalIsOk = Variables.Y;
                    }

                    if (Variables.Y.equals(globalIsOk)) {
                        PrBarcodeScanDetails prBarcodeScanDetails = new PrBarcodeScanDetails();
                        PrBarcodeScanDetailsId prBarcodeScanDetailsId = new PrBarcodeScanDetailsId();
                        prBarcodeScanDetailsId.setOperatingFacilityId(facilityId);
                        prBarcodeScanDetailsId.setModuleId(null);
                        prBarcodeScanDetailsId.setFunctionId(functionId);
                        prBarcodeScanDetailsId.setSubFunctionId(null);
                        prBarcodeScanDetailsId.setEntryType(lEntry);
                        prBarcodeScanDetailsId.setEntryDateTime(new Date());
                        prBarcodeScanDetails.setId(prBarcodeScanDetailsId);
                        prBarcodeScanDetails.setPatientId(lPatientId);
                        prBarcodeScanDetails.setEncounterId(pEncounterId);
                        prBarcodeScanDetails.setSpecialityCode(lSpecialtyCode);
                        prBarcodeScanDetails.setPatientClass(lPatientClass);
                        prBarcodeScanDetails.setOrderId(orderId);
                        prBarcodeScanDetails.setOrderLineNo(null);
                        prBarcodeScanDetails.setItemCode(null);
                        prBarcodeScanDetails.setBatchId(null);
                        prBarcodeScanDetails.setUnitNo(null);
                        prBarcodeScanDetails.setSpecimenNo(lSpecimenNo);
                        prBarcodeScanDetails.setReasonCode(globalResonCode);
                        prBarcodeScanDetails.setReasonRemarks(globalRemarks);
                        prBarcodeScanDetails.setAddedAtWsNo(workStationNo);
                        prBarcodeScanDetails.setAddedFacilityId(facilityId);
                        prBarcodeScanDetails.setModifiedAtWsNo(workStationNo);
                        prBarcodeScanDetails.setModifiedFacilityId(facilityId);
                        prBarcodeScanDetailsRepository.save(prBarcodeScanDetails);
                    }
                } else {
                    PrBarcodeScanDetails prBarcodeScanDetails = new PrBarcodeScanDetails();
                    PrBarcodeScanDetailsId prBarcodeScanDetailsId = new PrBarcodeScanDetailsId();
                    prBarcodeScanDetailsId.setOperatingFacilityId(facilityId);
                    prBarcodeScanDetailsId.setModuleId(null);
                    prBarcodeScanDetailsId.setFunctionId(functionId);
                    prBarcodeScanDetailsId.setSubFunctionId(null);
                    prBarcodeScanDetailsId.setEntryType(lEntry);
                    prBarcodeScanDetailsId.setEntryDateTime(new Date());
                    prBarcodeScanDetails.setId(prBarcodeScanDetailsId);
                    prBarcodeScanDetails.setPatientId(lPatientId);
                    prBarcodeScanDetails.setEncounterId(pEncounterId);
                    prBarcodeScanDetails.setSpecialityCode(lSpecialtyCode);
                    prBarcodeScanDetails.setPatientClass(lPatientClass);
                    prBarcodeScanDetails.setOrderId(orderId);
                    prBarcodeScanDetails.setOrderLineNo(null);
                    prBarcodeScanDetails.setItemCode(null);
                    prBarcodeScanDetails.setBatchId(null);
                    prBarcodeScanDetails.setUnitNo(null);
                    prBarcodeScanDetails.setSpecimenNo(lSpecimenNo);
                    prBarcodeScanDetails.setReasonCode(globalResonCode);
                    prBarcodeScanDetails.setReasonRemarks(globalRemarks);
                    prBarcodeScanDetails.setAddedAtWsNo(workStationNo);
                    prBarcodeScanDetails.setAddedFacilityId(facilityId);
                    prBarcodeScanDetails.setModifiedAtWsNo(workStationNo);
                    prBarcodeScanDetails.setModifiedFacilityId(facilityId);
                    prBarcodeScanDetailsRepository.save(prBarcodeScanDetails);
                }

            }
            pSmsNotiDepFaci = resultEntryRepository.countSmsNotifDepFaci();
            if (pSmsNotiDepFaci>0){
                resultReleaseService.insertSmsInterface(saveTransactionDTO);
            }
            Map<String, String> rlReports = resultReleaseService.checkRlReports(RL_REPORTS_ENQUIRY);
            lToPrintYn = rlReports.get("printYn");
            lReportExecInd = rlReports.get("reportExeInd");

            if (Variables.RS.equals(lReportExecInd)){
                result.put("generatedDocument",resultReleaseService.acceptProcNew(facilityId, sectionCode, lSpecimenNo, validationRequestDTO.getUserId(), workStationNo, testCodes, languageId));
            }

            result.put("buttonProperties",resultReleaseService.enableDisableButtons("E", functionId));
            if (vInfectionPrintYn.equals(Variables.Y)){
                resultReleaseService.acceptProcInfeec(vDate,facilityId,sectionCode, lSpecimenNo, validationRequestDTO.getUserId(), languageId);
            }

            pBillErrorYn = Variables.N;
            if (Variables.Y.equals(ndInsertTechnicalReviewYn) || ndInsertTech > 0){
                if (Variables.APPLICATION_VERSION.equals(applicationVersion) && !Variables.Y.equals(ndHmcYn)){
                    lvMessageRefId = ErrorCodes.ERROR_RL7167;
                } else {
                    lvMessageRefId = ErrorCodes.ERROR_RL7168;
                }
            } else if (Variables.Y.equals(ndInsertAbnormalReviewYn) ||
                    ndInsertAbn > 0) {

                if (Variables.APPLICATION_VERSION.equals(applicationVersion) && !ndHmcYn.equals(Variables.Y)){
                    lvMessageRefId = ErrorCodes.ERROR_RL7169;
                } else {
                    lvMessageRefId = ErrorCodes.ERROR_RL7170;
                }
            }else if(Variables.Y.equals(ndInsertNormalReviewYn) || ndInsertNor>0){

                if (Variables.APPLICATION_VERSION.equals(applicationVersion) && !ndHmcYn.equals(Variables.Y)){
                    lvMessageRefId = ErrorCodes.ERROR_RL7171;
                } else {
                    lvMessageRefId = ErrorCodes.ERROR_RL7172;
                }

            }

            if (Variables.Y.equals(ndInsertTechnicalReviewYn) ||
                    Variables.Y.equals(ndInsertAbnormalReviewYn) ||
                    Variables.Y.equals(ndInsertNormalReviewYn) ||
                    ndInsertTech > 0 || ndInsertAbn > 0 || ndInsertNor > 0){
                alert.put("isAlert",true);
                alert.put("alertInfo", lvMessageRefId + "- " + resultEntryService.getErrorMessageByErrorCode(lvMessageRefId, languageId));
            }

            result.put("buttonProperties",resultReleaseService.enableDisableButtons(Variables.RD, functionId));
            pNearCrossedTat = resultEntryRepository.countByFunctionalId();
            if (pNearCrossedTat>0){
                rlNearExceedTat(sectionCode);
            } else {
                result.put("itemProperty",resultReleaseService.setItemProperty("VISIBLE","PB_NEAR_CROSS_TAT_COUNT","PROPERTY_FALSE"));
            }
            resultReleaseService.processSpecimenLockDetails(facilityId, lSpecimenNo, lPatientId, sectionCode, functionId, validationRequestDTO.getUserId(),
                   workStationNo,workStationNo, facilityId,workStationNo, facilityId,Variables.D);

        result.putAll( alert);
    }

    void rlNearExceedTat(String sectionCode ) throws DataAccessException {
        holdAndSaveService.getRlRequestHeaderDetails(Variables.O, sectionCode, null, Variables.T);
    }

    /**
     * Saves a transaction and processes investigation results, including validations,
     * checks for abnormal/normal/technical review requirements, printing decisions,
     * and request header updates.
     *
     * @param saveTransactionDTO The DTO containing transaction and patient details.
     * @return A map containing the outcome of the transaction, including any button properties and flags.
     * @throws IOException If an I/O error occurs during result validation or service interactions.
     * @throws InterruptedException If the operation is interrupted.
     * @throws ParseException If there is a date parsing error.
     */
    @Override
    @Transactional

    public Map<String, Object> flrSaveTransaction(SaveTransactionDTO saveTransactionDTO, String callingFunction, String pHaadColor, String pHideDonarDtls) throws IOException, InterruptedException, ParseException {
        log.info("Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", 
                saveTransactionDTO.getSpecimenNo(), saveTransactionDTO.getPatientId(), saveTransactionDTO.getFacilityId());
        
        String l_cursor_block = null;
        String vSpecimenNo = null;
        String pBillErrorYn = null;
        String pCommittedYn;
        String ndPrintResultYn = null;
        String ndUpdReqHdrYn = null;
        String lShouldPrintYn = null;
        String vPrintYn = null;
        String pPrintResultYn = null;
        int ndInsertSpecimenForPrint = 0;
        int ndBloodCounter = 0;
        String lSpecialtyCode = null;
        String lPatientClass = null;
        String functionId = Variables.RESULT_ENT_SPEC;
        Date vDate = null;
        String ndInsertTechnicalReviewYn = null;
        int ndInsertTech = 0;
        String ndHmcYn = null;
        String ndInsertAbnormalReviewYn = null;
        String ndInsertNormalReviewYn = null;
        String lvMessageRefId = null;
        int ndInsertAbn = 0;
        int ndInsertNor = 0;
        int pNearCrossedTat = 0;
        String anatomyUserMarkerCode = null;

        String lSpecimenNo = saveTransactionDTO.getSpecimenNo();
        String lPatientId = saveTransactionDTO.getPatientId();
        String facilityId = saveTransactionDTO.getFacilityId();
        String applicationVersion = saveTransactionDTO.getApplicationVersion();
        List<InvestigationResultDTO> testCodes = saveTransactionDTO.getTestCodes();
        String performSiteCode = saveTransactionDTO.getPerformSiteCode();
        String sectionCode = saveTransactionDTO.getSectionCode();
        String episodeType = saveTransactionDTO.getEpisodeType();
        String userId=saveTransactionDTO.getUserId();
        String workGroupCode = saveTransactionDTO.getWorkGroupCode();
        String orderId = null;
        String orderTypeCode = null;
        String encounterId = null;
        String languageId = saveTransactionDTO.getLanguageId();
        Map<String, Object> result = new HashMap<>();

        RlRequestHeader rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(saveTransactionDTO.getSpecimenNo(),saveTransactionDTO.getSectionCode(), saveTransactionDTO.getPatientId(), saveTransactionDTO.getFacilityId());

        saveTransactionDTO.getTestCodes().forEach(testCode -> testCode.setRlRequestHeader(rlRequestHeader));
        log.debug("Retrieving section word configuration for facilityId: {}, sectionCode: {}", facilityId, sectionCode);
        String useSectionWordYn = rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(facilityId,sectionCode);
        Map<String, Object> modifyMap = syUserLangVwRepository.findResultAndPrintDraft(facilityId, userId, sectionCode);
        String modifyResultYn =  helperService.safeCastObjectToString(modifyMap.get("MODIFY_RESULT_YN"));
        if (lSpecimenNo!=null) {
            log.info("Processing specimen number: {}", lSpecimenNo);
            vSpecimenNo = lSpecimenNo;

            result.put("buttonProperties", resultReleaseService.enableDisableButtons("D", functionId));
            pBillErrorYn = Variables.N;
            ndInsertAbnormalReviewYn = Variables.N;
            ndInsertNormalReviewYn = Variables.N;

            log.info("Performing validation for PatientId: {}", lPatientId);
            ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
            validationRequestDTO.setPatientId(lPatientId);
            validationRequestDTO.setListOfTestCodes(testCodes);
            validationRequestDTO.setFacilityId(facilityId);
            validationRequestDTO.setApplicationVersion(applicationVersion);
            validationRequestDTO.setPerformSiteCode(performSiteCode);
            validationRequestDTO.setSectionCode(sectionCode);
            validationRequestDTO.setLanguageId(languageId);
            validationRequestDTO.setListOfTestCodes(testCodes);
            validationRequestDTO.setSpecimenNo(lSpecimenNo);
            validationRequestDTO.setUserId(userId);
            validationRequestDTO.setWsNo(saveTransactionDTO.getWorkStationNo());

            Long vSpecimenNumber = Long.valueOf(lSpecimenNo);

            if(!Variables.Y.equals(pBillErrorYn != null ? pBillErrorYn : Variables.N)){   //-------1
                log.debug("Deleting from review for specimenNo: {}", vSpecimenNumber);
                levelOneReviewServiceImpl.deleteFromReview(vSpecimenNumber, facilityId, lPatientId, languageId);

                log.debug("Computing result by formula");
                validationAndReflexTests.rlFunction(validationRequestDTO);

                log.debug("Running RL derive validation");
                validationAndReflexTests.rlDerive(validationRequestDTO);


                ValidateBeforeCommitInput commitInput = new ValidateBeforeCommitInput();
                commitInput.setTestCodes(saveTransactionDTO.getTestCodes());
                commitInput.setFacilityId(facilityId);
                commitInput.setLanguageId(languageId);
                commitInput.setWsNo(saveTransactionDTO.getWorkStationNo());
                commitInput.setNdModifyFlagYn(Variables.N);
                commitInput.setGender(saveTransactionDTO.getGender());
                commitInput.setTotalAgeInDays(saveTransactionDTO.getTotalAgeInDays());
                commitInput.setSpecimenNo(Long.valueOf(lSpecimenNo));
                commitInput.setPatientId(lPatientId);
                commitInput.setEpisodeType(episodeType);
                commitInput.setSectionCode(sectionCode);
                commitInput.setStatus(saveTransactionDTO.getStatus());
                commitInput.setUser(saveTransactionDTO.getUserId());
                commitInput.setPOrgMultiStg(resultEntryRepository.countOrgMultiStage());
                commitInput.setOperatingFacilityId(saveTransactionDTO.getFacilityId());
                commitInput.setSpecimenRegisterDate(saveTransactionDTO.getSpecimenRegisterDate());
                commitInput.setRemarkCode(saveTransactionDTO.getModifiedText());
                commitInput.setRemarkText(saveTransactionDTO.getModifiedCode());
                commitInput.setNdModifyResultYn(modifyResultYn);
                if (commitInput.getRemarkCode() != null && commitInput.getRemarkText() != null) {
                    commitInput.setNdModifyFlagYn(YesOrNoValue.YES.getValue());
                }
                commitInput.setModifyAbnormalResultYn(commitInput.getNdModifyFlagYn());
                log.debug("Validating before commit");
                ValidateBeforeCommitOutput validateBeforeCommitOutput = levelOneReviewServiceImpl.validateBeforeCommit(commitInput, callingFunction);
                ndHmcYn = rlParamRepository.getNdHmcYNValue();
                ndInsertAbn = validateBeforeCommitOutput.getNdInsertAbn();
                ndInsertAbnormalReviewYn = validateBeforeCommitOutput.getNdInsertAbnormalReviewYn();
                ndInsertNormalReviewYn = validateBeforeCommitOutput.getNdInsertNormalReviewYn();
                ndInsertTech = validateBeforeCommitOutput.getNdInsertTech();
                ndInsertTechnicalReviewYn = validateBeforeCommitOutput.getNdInsertTechnicalReview();
                ndInsertNor = validateBeforeCommitOutput.getNdInsertNor();

                log.debug("Checking result status");
                Map<String, Object> checkResultStatus = resultReleaseServiceImpl.flCheckResultStatus(validateBeforeCommitOutput.getInvestigationList(),null,
                        lSpecimenNo,facilityId, validationRequestDTO.getSourceCode(),saveTransactionDTO.getSourceType(), validationRequestDTO.getUserId(),commitInput.getWsNo(),
                        lPatientId,applicationVersion,languageId);

                ndPrintResultYn = checkResultStatus.get("printResultYn") != null ? (String) checkResultStatus.get("printResultYn") : null;
                ndInsertSpecimenForPrint = checkResultStatus.get("insertSpecimenForPrint") != null ? (int) checkResultStatus.get("insertSpecimenForPrint") : 0;
                orderId = checkResultStatus.get("orderId") != null ? (String) checkResultStatus.get("orderId") : null;
                orderTypeCode = checkResultStatus.get("orderTypeCode") != null ? (String) checkResultStatus.get("orderTypeCode") : null;
                encounterId = checkResultStatus.get("encounterId") != null ? (String) checkResultStatus.get("encounterId") : null;
                ndUpdReqHdrYn = checkResultStatus.get("ndUpdReqHdrYn") != null ? (String) checkResultStatus.get("ndUpdReqHdrYn") : null;

                saveTransactionDTO.setOrderId(orderId);
                saveTransactionDTO.setOrderTypeCode(orderTypeCode);
                saveTransactionDTO.setEncounterId(encounterId);

                log.debug("Retrieving anatomy user marker code");

                if(StringUtils.hasText(saveTransactionDTO.getHistologicalMarkerCode())) {
                    levelOneReviewServiceImpl.updateSampleMarkerCode(lPatientId, vSpecimenNumber, saveTransactionDTO.getHistologicalMarkerCode(), facilityId, commitInput.getWsNo(), userId);
                }
                if (Variables.Y.equals(ndUpdReqHdrYn)) {
                    log.debug("Updating request header");
                    resultReleaseService.updateRequestHeader(lPatientId, lSpecimenNo, facilityId, validationRequestDTO.getUserId(),languageId);
                }
                try{

                log.debug("Retrieving category details");
                CategoryDetailsViewDTO categoryDetailsViewDTO = rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(lPatientId, vSpecimenNumber,facilityId);

                LocalDateTime assignedDate = rlRequestHeader.getAssignDateTime() != null ? LocalDateTime.ofInstant(rlRequestHeader.getAssignDateTime().toInstant(), ZoneId.systemDefault()) : LocalDateTime.now();
                // implement the above procedure here
                if (Variables.Y.equals(ndInsertAbnormalReviewYn)) {
                    log.info("Inserting abnormal review for specimenNo: {}", lSpecimenNo);
                    ndInsertNormalReviewYn = Variables.N; // set normal review flag to N if abnormal is Y

                    InsertAbnormalReviewDTO abnormalReviewDTO = new InsertAbnormalReviewDTO();
                    abnormalReviewDTO.setPatientId(lPatientId);
                    abnormalReviewDTO.setSpecimenNo(Long.valueOf(lSpecimenNo));
                    abnormalReviewDTO.setOperatingFacilityId(facilityId);
                    abnormalReviewDTO.setSectionCode(sectionCode);
                    abnormalReviewDTO.setAssignTo(rlRequestHeader.getAssignTo());
                    abnormalReviewDTO.setAssignDateTime(assignedDate);
                    abnormalReviewDTO.setCategoryCode(rlRequestHeader.getCategoryCode());
                    abnormalReviewDTO.setCategoryYear(rlRequestHeader.getCategoryYear());
                    abnormalReviewDTO.setCategoryNumber(rlRequestHeader.getCategoryNumber());
                    abnormalReviewDTO.setWsNo(saveTransactionDTO.getWorkStationNo());
                    abnormalReviewDTO.setPerformSiteCode(rlRequestHeader.getPerformSiteCode());
                    abnormalReviewDTO.setCurrentUser(userId);
                    abnormalReviewDTO.setUrgentIndicator(rlRequestHeader.getUrgentIndicator());

                    resultReleaseServiceImpl.insertAbnormalReview(abnormalReviewDTO,rlRequestHeader);
                }

                if (Variables.Y.equals(ndInsertNormalReviewYn)) {
                    log.info("Inserting normal review for specimenNo: {}", lSpecimenNo);
                    InsertNormalReviewDTO normalReviewDTO = new InsertNormalReviewDTO();
                    normalReviewDTO.setPatientId(lPatientId);
                    normalReviewDTO.setSpecimenNo(Long.valueOf(lSpecimenNo));
                    normalReviewDTO.setOperatingFacilityId(facilityId);
                    normalReviewDTO.setSectionCode(sectionCode);
                    normalReviewDTO.setAssignTo(rlRequestHeader.getAssignTo());
                    normalReviewDTO.setAssignDateTime(assignedDate);
                    normalReviewDTO.setCategoryCode(rlRequestHeader.getCategoryCode());
                    normalReviewDTO.setCategoryYear(rlRequestHeader.getCategoryYear());
                    normalReviewDTO.setCategoryNumber(rlRequestHeader.getCategoryNumber());
                    normalReviewDTO.setWsNo(saveTransactionDTO.getWorkStationNo());
                    normalReviewDTO.setPerformSiteCode(performSiteCode);
                    normalReviewDTO.setCurrentUser(userId);
                    normalReviewDTO.setUrgentIndicator(rlRequestHeader.getUrgentIndicator());

                    resultReleaseServiceImpl.insertNormalReview(normalReviewDTO,rlRequestHeader);
                }

               

                    lShouldPrintYn ="Y";
                    String ndIntervalTestYn = resultEntryService.checkIntervalSpecimen(lSpecimenNo, facilityId);

                    prepareTransactionData(saveTransactionDTO, ndIntervalTestYn, ndPrintResultYn, ndInsertSpecimenForPrint, lShouldPrintYn, lSpecimenNo, facilityId, vPrintYn, pPrintResultYn, sectionCode, lPatientId, languageId, validationRequestDTO, saveTransactionDTO.getTestCodes(), episodeType, useSectionWordYn, orderId, orderTypeCode, vDate, ndBloodCounter, encounterId, lSpecialtyCode, lPatientClass, functionId, result, ndInsertTechnicalReviewYn, ndInsertTech, applicationVersion, ndHmcYn, lvMessageRefId, ndInsertAbnormalReviewYn, ndInsertAbn, ndInsertNormalReviewYn, ndInsertNor, callingFunction, saveTransactionDTO.getWorkStationNo());
                    
                } catch (Exception e) {
                    log.error("Error during transaction preparation for specimenNo: {}", lSpecimenNo, e);
                    throw new BusinessException(ErrorCodes.ERROR_RL1013, 
                            "Transaction preparation failed: " + e.getMessage());
                }

                for(InvestigationResultDTO resultDTO : validateBeforeCommitOutput.getInvestigationList()) {
                    flrSaveRlTestResult(resultDTO, lSpecimenNo,lPatientId, facilityId, userId, sectionCode, languageId, saveTransactionDTO.getWorkStationNo());
                }
                saveClinicalHistoryData(saveTransactionDTO);
                saveNotifyRecords(saveTransactionDTO);
            } else {
                log.warn("Specimen number is null, skipping transaction processing");

            }

        }
        log.info("Completed flrSaveTransaction successfully for specimenNo={}", lSpecimenNo);
        return result;

    }

 void flrSaveRlTestResult (InvestigationResultDTO resultDTO, String specimenNo,String patientId,String facilityId,String user, String sectionCode, String languageId, String workStationNo) throws IOException, InterruptedException {
        RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(resultDTO.getTestCode(),specimenNo, resultDTO.getGroupCode());

        setLowHighCriticalValues(rlTestResult, resultDTO, patientId, specimenNo, facilityId);

        if(StringUtils.hasText(resultDTO.getMarkedPathStatus()) && !StringUtils.hasText(rlTestResult.getMarkedPathStatus())){
            rlTestResult.setReviewMarkedUserId(resultDTO.getReviewMarkedUserId());
            rlTestResult.setReviewMarkedDate(resultDTO.getReviewMarkedDate());
        }

        setIfPresent(resultDTO::getTestMethodCode, rlTestResult::setTestMethodCode);
        setIfPresent(resultDTO::getMarkedPathStatus, rlTestResult::setMarkedPathStatus);
        setIfPresent(resultDTO::getAddWorkCount, rlTestResult::setAddWorkCount);
        setIfPresent(resultDTO::getMdroYn, rlTestResult::setMdroYn);
        setIfPresent(resultDTO::getPathStatus, rlTestResult::setPathStatus);
        setIfPresent(resultDTO::getHc, rlTestResult::setHideResultComments);
        setIfPresent(resultDTO::getRuleStatus, rlTestResult::setRuleStatus);
        setIfPresent(resultDTO::getRulePathReviewType, rlTestResult::setRulePathReviewType);

        Date currentDate = new Date();
        if (Variables.Y.equals(resultDTO.getPreviousResultChangedYn())) {
            rlTestResult.setReviewedById(user);
            rlTestResult.setReviewedDate(currentDate);
            rlTestResult.setTechReviewedBy(user);
            rlTestResult.setTechReviewedDate(currentDate);
        }

        FlrTestResultMapper.toEntity(resultDTO, rlTestResult);

        setMdroYn(resultDTO, sectionCode, specimenNo, rlTestResult, languageId);
        saveTextResult(resultDTO, patientId,facilityId,specimenNo,user, workStationNo);
        rlTestResultRepository.save(rlTestResult);
    }

  void slrSaveRlTestResult (InvestigationResultDTO resultDTO, String specimenNo,String patientId,String facilityId, String user, String sectionCode, String languageId, String workStationNo) throws IOException, InterruptedException {

        RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(resultDTO.getTestCode(),specimenNo, resultDTO.getGroupCode());
        if (rlTestResult == null) {
            log.warn("RlTestResult not found for testCode: {}, specimenNo: {}. Cannot save SLR test result.", resultDTO.getTestCode(), specimenNo);
            return;
        }
        setLowHighCriticalValues(rlTestResult, resultDTO, patientId, specimenNo, facilityId);

        Date currentDate = new Date();
        if(resultDTO.getReviewedById() != null ) {
            rlTestResult.setNormalReviewedBy(user);
            rlTestResult.setNormalReviewedDate(currentDate);
            rlTestResult.setReviewedById(user);
            rlTestResult.setReviewedDate(currentDate);
        }
        setIfPresent(resultDTO::getTestMethodCode, rlTestResult::setTestMethodCode);
        setIfPresent(resultDTO::getMarkedPathStatus, rlTestResult::setMarkedPathStatus);
        setIfPresent(resultDTO::getAddWorkCount, rlTestResult::setAddWorkCount);
        setIfPresent(resultDTO::getMdroYn, rlTestResult::setMdroYn);
        setIfPresent(resultDTO::getPathStatus, rlTestResult::setPathStatus);
        setIfPresent(resultDTO::getHc, rlTestResult::setHideResultComments);

        setMdroYn(resultDTO, sectionCode, specimenNo, rlTestResult, languageId);

        FlrTestResultMapper.toEntity(resultDTO, rlTestResult);
        saveTextResult(resultDTO, patientId,facilityId,specimenNo,user, workStationNo);
        rlTestResultRepository.save(rlTestResult);
    }

    /**
     * Prepares transaction data for FLR (Final Laboratory Result) processing.
     * This method orchestrates the entire transaction preparation workflow by calling
     * specialized handler methods for different aspects of the process.
     *
     * @param saveTransactionDTO The transaction data to be saved
     * @param contextDTO The context containing all necessary data for transaction processing
     * @throws ParseException If date parsing fails during processing

     */
    void flrPrepareTransactionData(SaveTransactionDTO saveTransactionDTO, FlrTransactionContextDTO contextDTO) throws ParseException {
        log.info("Starting SLR transaction data preparation for specimen: {}, patient: {}, facility: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getLPatientId(), contextDTO.getFacilityId());

        try {
            if (!contextDTO.getNdIntervalTestYn().equals(Variables.Y)) {
                log.debug("Interval test flag is not 'Y', skipping transaction preparation");
                return;
            }

            slrHandlePrintingLogic(contextDTO);
            handleOrderStatusUpdate(contextDTO, saveTransactionDTO);
            handleInfectionDetails(contextDTO);
            handleBarcodeScanningLogic(contextDTO);
            handleSmsNotification(saveTransactionDTO);
            handleReportGeneration(contextDTO);
            handleReviewValidation(contextDTO);
            handleTatAndLocking(contextDTO);


            log.info("Successfully completed FLR transaction data preparation for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (BusinessException e) {
            log.error("Business exception during FLR transaction preparation for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during FLR transaction preparation for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to prepare FLR transaction data", e);
        }
    }

    /**
     * Handles all printing-related logic including print status determination,
     * print request insertion, word processing, and pending word result handling.
     *
     * @param contextDTO The context containing specimen and facility information
     * @throws ParseException If date parsing fails during print request processing
     * @throws IOException If I/O operations fail during word processing
     * @throws InterruptedException If the process is interrupted during word processing
     */
    void slrHandlePrintingLogic(FlrTransactionContextDTO contextDTO) throws ParseException, IOException, InterruptedException {
        log.debug("Starting printing logic for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            if (Variables.Y.equals(contextDTO.getNdPrintResultYn()) && contextDTO.getNdInsertSpecimenForPrint() > 0) {
                log.debug("Checking print eligibility for specimen: {}", contextDTO.getLSpecimenNo());
                contextDTO.setLShouldPrintYn(resultReleaseService.checkShouldPrintYn(contextDTO.getLSpecimenNo(), contextDTO.getFacilityId()));
                contextDTO.setVPrintYn(Variables.N);
                contextDTO.setPPrintResultYn(Variables.N);
            }

            if (shouldProcessPrinting(contextDTO)) {
                log.debug("Processing printing for specimen: {}", contextDTO.getLSpecimenNo());
                processPrintStatus(contextDTO);

                if (Variables.Y.equals(contextDTO.getVPrintYn())) {
                    insertPrintRequest(contextDTO);
                }

                handleWordProcessingAndCopyDoc(contextDTO);
                handlePendingWordResult(contextDTO);
            } else {
                log.debug("Skipping printing process for specimen: {}", contextDTO.getLSpecimenNo());
            }

            log.debug("Completed printing logic for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (Exception e) {
            log.error("Error in printing logic for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Determines whether printing should be processed based on print result settings
     * and specimen print requirements.
     *
     * @param contextDTO The context containing print configuration flags
     * @return true if printing should be processed, false otherwise
     */
    boolean shouldProcessPrinting(FlrTransactionContextDTO contextDTO) {
        try {
            boolean shouldProcess = Variables.Y.equals(contextDTO.getNdPrintResultYn()) ||
                    (contextDTO.getNdInsertSpecimenForPrint() > 0 && contextDTO.getLShouldPrintYn().equals(Variables.Y));

            log.debug("Print processing decision for specimen {}: {}", contextDTO.getLSpecimenNo(), shouldProcess);
            return shouldProcess;
        } catch (Exception e) {
            log.error("Error determining print processing for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Processes the print status by checking facility and section print settings,
     * then determining the final print status based on patient and specimen information.
     *
     * @param contextDTO The context containing facility, section, patient, and specimen data
     */
    void processPrintStatus(FlrTransactionContextDTO contextDTO) {
        log.debug("Processing print status for specimen: {}, facility: {}, section: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getFacilityId(), contextDTO.getSectionCode());

        try {
            String vStat = resultReleaseService.getPrintStatus(contextDTO.getFacilityId(), contextDTO.getSectionCode());
            log.debug("Initial print status for facility {}: {}", contextDTO.getFacilityId(), vStat);

            if (Variables.Y.equals(vStat)) {
            	Long specimenId = helperService.convertStringToLong(contextDTO.getLSpecimenNo());
                vStat = levelOneReviewServiceImpl.getRequestStatus(contextDTO.getLPatientId(), specimenId,contextDTO.getFacilityId(), contextDTO.getLanguageId());
                contextDTO.setVPrintYn(Variables.Y.equals(vStat) ? Variables.Y : Variables.N);
                log.debug("Final print status for specimen {}: {}", contextDTO.getLSpecimenNo(), contextDTO.getVPrintYn());
            } else {
                contextDTO.setVPrintYn(Variables.N);
                log.debug("Print disabled for facility {}, setting print status to N", contextDTO.getFacilityId());
            }
        } catch (Exception e) {
            log.error("Error processing print status for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            contextDTO.setVPrintYn(Variables.N);
        }
    }

    /**
     * Inserts a background report generation request for printing.
     * Creates a new session and timestamp for the print request.
     *
     * @param contextDTO The context containing patient, specimen, and facility information
     */
    void insertPrintRequest(FlrTransactionContextDTO contextDTO) {
        log.debug("Inserting print request for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Date ndCreatedDateTime = rlParamRepository.getServerDate();
            String ndSessionId = rlParamRepository.getSessionId();

            log.debug("Generated session ID: {} for print request", ndSessionId);

            resultReleaseService.insertSyBgRepGenRequest(
                    contextDTO.getLPatientId(),
                    contextDTO.getLSpecimenNo(),
                    String.valueOf(ndCreatedDateTime),
                    ndSessionId,
                    contextDTO.getFacilityId(),
                    contextDTO.getSectionCode(),
                    null,
                    contextDTO.getValidationRequestDTO().getUserId(),
                   contextDTO.getWorkStationNo(),
                    contextDTO.getWorkStationNo(),
                    contextDTO.getTestCodes()
            );

            log.info("Successfully inserted print request for specimen: {}, session: {}",
                    contextDTO.getLSpecimenNo(), ndSessionId);
        } catch (Exception e) {
            log.error("Error inserting print request for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to insert print request", e);
        }
    }

    /**
     * Handles word processing document copying for Crystal Reports.
     * Copies word processing documents if the episode type is not 'R' and
     * section word usage is enabled.
     *
     * @param contextDTO The context containing episode type and section word configuration
     * @throws IOException If document copying fails
     * @throws InterruptedException If the copying process is interrupted
     */
    void handleWordProcessingAndCopyDoc(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling word processing for specimen: {}, episode type: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getEpisodeType());

        try {
            if (!Variables.R.equals(contextDTO.getEpisodeType()) && contextDTO.getUseSectionWordYn().equals(Variables.Y)) {
                String lBaseUrl = resultReleaseService.getCrUrlForWP(Variables.MSWLR);
                if (lBaseUrl != null) {
                    log.debug("Copying word processing document from URL: {} for specimen: {}",
                            lBaseUrl, contextDTO.getLSpecimenNo());

                    resultReleaseService.copyWpDocForCrRep(lBaseUrl, Long.valueOf(contextDTO.getLSpecimenNo()),
                            contextDTO.getLPatientId(), contextDTO.getFacilityId());

                    log.info("Successfully copied word processing document for specimen: {}", contextDTO.getLSpecimenNo());
                } else {
                    log.warn("Base URL for word processing is null for specimen: {}", contextDTO.getLSpecimenNo());
                }
            } else {
                log.debug("Skipping word processing copy for specimen: {} (episode type: {}, use section word: {})",
                        contextDTO.getLSpecimenNo(), contextDTO.getEpisodeType(), contextDTO.getUseSectionWordYn());
            }
        } catch (Exception e) {
            log.error("Error in word processing document copy for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle word processing", e);
        }
    }

    /**
     * Handles pending word result processing by checking for pending word results
     * when both print flags are enabled.
     *
     * @param contextDTO The context containing print flags and patient/specimen information
     */
    void handlePendingWordResult(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling pending word result for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            if (Variables.Y.equals(contextDTO.getVPrintYn()) && Variables.Y.equals(contextDTO.getPPrintResultYn())) {
                int lCount = resultReleaseService.checkPendingWordResult(contextDTO.getLPatientId(),
                        contextDTO.getLSpecimenNo(), contextDTO.getFacilityId());

                log.debug("Found {} pending word results for specimen: {}", lCount, contextDTO.getLSpecimenNo());
                // Note: lPrintCaNoteYn logic was incomplete in original code
            } else {
                log.debug("Skipping pending word result check for specimen: {} (vPrint: {}, pPrint: {})",
                        contextDTO.getLSpecimenNo(), contextDTO.getVPrintYn(), contextDTO.getPPrintResultYn());
            }
        } catch (Exception e) {
            log.error("Error handling pending word result for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            // Non-critical error, continue processing
        }
    }

    /**
     * Updates the order status for the given specimen and handles any errors
     * that occur during the update process.
     *
     * @param contextDTO The context containing order and specimen information
     * @param saveTransactionDTO The transaction data containing user information
     * @throws BusinessException If the order status update fails with error code 'E'
     */
    void handleOrderStatusUpdate(FlrTransactionContextDTO contextDTO, SaveTransactionDTO saveTransactionDTO) {
        log.debug("Handling order status update for specimen: {}, order ID: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getOrderId());

        try {
            if (contextDTO.getOrderId() != null) {
                String lStat = resultReleaseService.updateOrderStatus(contextDTO.getLSpecimenNo(),
                        contextDTO.getFacilityId(), contextDTO.getOrderTypeCode(), contextDTO.getOrderId(),
                        saveTransactionDTO.getUserId());

                log.debug("Order status update result for order {}: {}", contextDTO.getOrderId(), lStat);

                if (Variables.E.equals(lStat)) {
                    log.error("Order status update failed with error status for order: {}", contextDTO.getOrderId());
                    throw new BusinessException(ErrorCodes.ERROR_RL3244,
                            ErrorCodes.ERROR_RL3244 + "- " + resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, contextDTO.getLanguageId()));
                }

                log.info("Successfully updated order status for order: {}", contextDTO.getOrderId());
            } else {
                log.debug("No order ID provided, skipping order status update for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (BusinessException e) {
            log.error("Business exception during order status update for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during order status update for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to update order status", e);
        }
    }

    /**
     * Handles infection-related details processing including retrieving infection
     * information and incrementing the blood counter.
     *
     * @param contextDTO The context containing patient, specimen, and validation information
     */
    void handleInfectionDetails(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling infection details for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            if (Variables.Y.equals(contextDTO.getNdPrintResultYn())) {
                log.debug("Retrieving infection details for specimen: {}", contextDTO.getLSpecimenNo());

                Map<String, Object> infectionDetails = resultReleaseService.getInfectionDetails(
                        contextDTO.getLPatientId(),
                        contextDTO.getLSpecimenNo(),
                        contextDTO.getFacilityId(),
                        String.valueOf(contextDTO.getValidationRequestDTO().getSpecimenRegisteredDate()),
                        null,
                        contextDTO.getValidationRequestDTO().getSourceCode(),
                        contextDTO.getValidationRequestDTO().getUserId(),
                        contextDTO.getWorkStationNo()
                    );

                contextDTO.setVDate((Date) infectionDetails.get("vDate"));
                log.debug("Set infection date for specimen: {}", contextDTO.getLSpecimenNo());
            }

            int currentBloodCounter = contextDTO.getNdBloodCounter();
            contextDTO.setNdBloodCounter(currentBloodCounter + 1);
            log.debug("Incremented blood counter from {} to {} for specimen: {}",
                    currentBloodCounter, contextDTO.getNdBloodCounter(), contextDTO.getLSpecimenNo());
        } catch (Exception e) {
            log.error("Error handling infection details for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle infection details", e);
        }
    }

    /**
     * Handles barcode scanning logic by checking if barcode scanning is applicable
     * and processing the scanning setup if required.
     *
     * @param contextDTO The context containing facility and function information
     */
    void handleBarcodeScanningLogic(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling barcode scanning logic for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            int pBarManRea = rlParamRepository.getBarcodeScanningApplicableCount();
            log.debug("Barcode scanning applicable count: {}", pBarManRea);

            if (pBarManRea > 0) {
                log.debug("Processing barcode scanning for specimen: {}", contextDTO.getLSpecimenNo());
                setupEncounterAndPatientDetails(contextDTO);
                processBarcodeScanSetup(contextDTO);
                log.info("Successfully processed barcode scanning for specimen: {}", contextDTO.getLSpecimenNo());
            } else {
                log.debug("Barcode scanning not applicable for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (Exception e) {
            log.error("Error in barcode scanning logic for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle barcode scanning", e);
        }
    }

    /**
     * Sets up encounter and patient details for barcode scanning by retrieving
     * encounter ID, specialty code, and patient class information.
     *
     * @param contextDTO The context to populate with encounter and patient details
     */
    void setupEncounterAndPatientDetails(FlrTransactionContextDTO contextDTO) {
        log.debug("Setting up encounter and patient details for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            String pEncounterId = resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(
                    contextDTO.getLPatientId(), contextDTO.getLSpecimenNo(), contextDTO.getFacilityId());

            log.debug("Retrieved encounter ID: {} for patient: {}", pEncounterId, contextDTO.getLPatientId());

            Object[] encounterAndFacility = prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility(
                    contextDTO.getLPatientId(), contextDTO.getEncounterId(), contextDTO.getFacilityId());

            if (encounterAndFacility != null && encounterAndFacility.length >= 2) {
                contextDTO.setLSpecialtyCode(encounterAndFacility[0] != null ? encounterAndFacility[0].toString() : null);
                contextDTO.setLPatientClass(encounterAndFacility[1] != null ? encounterAndFacility[1].toString() : null);

                log.debug("Set specialty code: {} and patient class: {} for patient: {}",
                        contextDTO.getLSpecialtyCode(), contextDTO.getLPatientClass(), contextDTO.getLPatientId());
            } else {
                log.warn("No encounter and facility data found for patient: {}, encounter: {}",
                        contextDTO.getLPatientId(), contextDTO.getEncounterId());
            }

            // Store pEncounterId in context for later use
            contextDTO.setPEncounterId(pEncounterId);
        } catch (Exception e) {
            log.error("Error setting up encounter and patient details for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to setup encounter and patient details", e);
        }
    }

    /**
     * Processes barcode scan setup by retrieving scan configuration settings
     * and saving barcode details based on the determined scan status.
     *
     * @param contextDTO The context containing function ID and patient class information
     */
    void processBarcodeScanSetup(FlrTransactionContextDTO contextDTO) {
        log.debug("Processing barcode scan setup for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Map<String, Object> checkBarScanSetup = resultReleaseService.rlCheckBarScanSetup(
                    contextDTO.getFunctionId(), contextDTO.getLPatientClass());

            String lAlertRequiredYn = (String) checkBarScanSetup.get("lAlertRequiredYn");
            String lRemarksRequiredYn = (String) checkBarScanSetup.get("lRemarksRequiredYn");
            String lScanRequiredYn = (String) checkBarScanSetup.get("lScanRequiredYn");

            log.debug("Barcode scan setup - Alert required: {}, Remarks required: {}, Scan required: {}",
                    lAlertRequiredYn, lRemarksRequiredYn, lScanRequiredYn);

            String pBarScanCheck = String.valueOf(Integer.parseInt(contextDTO.getLSpecimenNo()) - 1);
            String lEntry = pBarScanCheck.equals(Variables.DOLLAR) ? Variables.S : Variables.M;

            log.debug("Barcode scan check value: {}, entry type: {}", pBarScanCheck, lEntry);

            String globalIsOk = determineBarcodeGlobalStatus(pBarScanCheck, lScanRequiredYn);

            if (globalIsOk != null && globalIsOk.equals(Variables.Y)) {
                log.debug("Saving barcode details with OK status for specimen: {}", contextDTO.getLSpecimenNo());
                saveBarcodeDetails(contextDTO, lEntry, null, null);
            } else if (pBarScanCheck.equals(Variables.DOLLAR)) {
                log.debug("Saving barcode details for dollar check for specimen: {}", contextDTO.getLSpecimenNo());
                saveBarcodeDetails(contextDTO, lEntry, null, null);
            } else {
                log.debug("Skipping barcode details save for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (NumberFormatException e) {
            log.error("Invalid specimen number format for barcode scanning: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Invalid specimen number for barcode scanning", e);
        } catch (Exception e) {
            log.error("Error processing barcode scan setup for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to process barcode scan setup", e);
        }
    }

    /**
     * Determines the global status for barcode scanning based on the scan check value
     * and scan requirement settings.
     *
     * @param pBarScanCheck The barcode scan check value
     * @param lScanRequiredYn Flag indicating if scanning is required
     * @return The global status ('Y' if OK, null otherwise)
     */
    String determineBarcodeGlobalStatus(String pBarScanCheck, String lScanRequiredYn) {
        try {
            if (pBarScanCheck.equals(Variables.DOLLAR)) {
                log.debug("Barcode scan check is DOLLAR, returning null status");
                return null; // Will be handled separately
            }

            if (!lScanRequiredYn.equals(Variables.Y)) {
                log.debug("Scan not required, returning OK status");
                return Variables.Y;
            }

            log.debug("Scan required but conditions not met, returning null status");
            return null;
        } catch (Exception e) {
            log.error("Error determining barcode global status - pBarScanCheck: {}, lScanRequiredYn: {} - Error: {}",
                    pBarScanCheck, lScanRequiredYn, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Saves barcode scan details to the database by creating and persisting
     * a PrBarcodeScanDetails entity with all relevant information.
     *
     * @param contextDTO The context containing all barcode scan related information
     * @param lEntry The entry type for the barcode scan
     * @param globalResonCode The reason code (can be null)
     * @param globalRemarks The remarks (can be null)
     */
    void saveBarcodeDetails(FlrTransactionContextDTO contextDTO, String lEntry, String globalResonCode, String globalRemarks) {
        log.debug("Saving barcode details for specimen: {}, entry type: {}", contextDTO.getLSpecimenNo(), lEntry);
        String pEncounterId;
        try {
            PrBarcodeScanDetails prBarcodeScanDetails = new PrBarcodeScanDetails();
            PrBarcodeScanDetailsId prBarcodeScanDetailsId = new PrBarcodeScanDetailsId();

            prBarcodeScanDetailsId.setOperatingFacilityId(contextDTO.getFacilityId());
            prBarcodeScanDetailsId.setModuleId(null);
            prBarcodeScanDetailsId.setFunctionId(contextDTO.getFunctionId());
            prBarcodeScanDetailsId.setSubFunctionId(null);
            prBarcodeScanDetailsId.setEntryType(lEntry);
            prBarcodeScanDetailsId.setEntryDateTime(new Date());

            prBarcodeScanDetails.setId(prBarcodeScanDetailsId);
            prBarcodeScanDetails.setPatientId(contextDTO.getLPatientId());
            prBarcodeScanDetails.setEncounterId(contextDTO.getPEncounterId());
            prBarcodeScanDetails.setSpecialityCode(contextDTO.getLSpecialtyCode());
            prBarcodeScanDetails.setPatientClass(contextDTO.getLPatientClass());
            prBarcodeScanDetails.setOrderId(contextDTO.getOrderId());
            prBarcodeScanDetails.setOrderLineNo(null);
            prBarcodeScanDetails.setItemCode(null);
            prBarcodeScanDetails.setBatchId(null);
            prBarcodeScanDetails.setUnitNo(null);
            prBarcodeScanDetails.setSpecimenNo(contextDTO.getLSpecimenNo());
            prBarcodeScanDetails.setReasonCode(globalResonCode);
            prBarcodeScanDetails.setReasonRemarks(globalRemarks);
            prBarcodeScanDetails.setAddedAtWsNo(contextDTO.getWorkStationNo());
            prBarcodeScanDetails.setAddedFacilityId(contextDTO.getFacilityId());
            prBarcodeScanDetails.setModifiedAtWsNo(contextDTO.getWorkStationNo());
            prBarcodeScanDetails.setModifiedFacilityId(contextDTO.getFacilityId());

            prBarcodeScanDetailsRepository.save(prBarcodeScanDetails);

            log.info("Successfully saved barcode scan details for specimen: {}, patient: {}",
                    contextDTO.getLSpecimenNo(), contextDTO.getLPatientId());
        } catch (Exception e) {
            log.error("Error saving barcode details for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to save barcode details", e);
        }
    }

    /**
     * Handles SMS notification processing by checking if SMS notifications
     * are enabled for the facility and inserting SMS interface records if required.
     *
     * @param saveTransactionDTO The transaction data for SMS notification processing
     */
    void handleSmsNotification(SaveTransactionDTO saveTransactionDTO) {
        log.debug("Handling SMS notification processing");

        try {
            int pSmsNotiDepFaci = resultEntryRepository.countSmsNotifDepFaci();
            log.debug("SMS notification dependent facilities count: {}", pSmsNotiDepFaci);

            if (pSmsNotiDepFaci > 0) {
                log.debug("Processing SMS interface insertion");
                resultReleaseService.flrInsertSmsInterface(saveTransactionDTO);
                log.info("Successfully processed SMS notification");
            } else {
                log.debug("No SMS notification facilities found, skipping SMS processing");
            }
        } catch (Exception e) {
            log.error("Error handling SMS notification - Error: {}", e.getMessage(), e);
            // SMS notification is not critical, log error but continue processing
        }
    }

    /**
     * Handles report generation by checking report settings, generating documents
     * if required, setting button properties, and processing infection reports.
     *
     * @param contextDTO The context containing facility, section, and test information
     */
    void handleReportGeneration(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling report generation for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Map<String, String> rlReports = resultReleaseService.checkRlReports(RL_REPORTS_ENQUIRY);
            String lToPrintYn = rlReports.get("printYn");
            String lReportExecInd = rlReports.get("reportExeInd");

            log.debug("Report settings - Print: {}, Execution indicator: {}", lToPrintYn, lReportExecInd);

            if (Variables.RS.equals(lReportExecInd)) {
                log.debug("Generating report document for specimen: {}", contextDTO.getLSpecimenNo());

                Object generatedDocument = resultReleaseService.acceptProcNew(contextDTO.getFacilityId(), contextDTO.getSectionCode(),
                        contextDTO.getLSpecimenNo(), contextDTO.getValidationRequestDTO().getUserId(),
                        contextDTO.getWorkStationNo(), contextDTO.getTestCodes(), contextDTO.getLanguageId());

                contextDTO.getResult().put("generatedDocument", generatedDocument);
                log.info("Successfully generated report document for specimen: {}", contextDTO.getLSpecimenNo());
            }

            Object buttonProperties = resultReleaseService.enableDisableButtons("E", contextDTO.getFunctionId());
            contextDTO.getResult().put("buttonProperties", buttonProperties);
            log.debug("Set button properties for function: {}", contextDTO.getFunctionId());

            // Handle infection print if needed
            String vInfectionPrintYn = Variables.N; // This was set but never used meaningfully in original
            if (vInfectionPrintYn.equals(Variables.Y)) {
                log.debug("Processing infection report for specimen: {}", contextDTO.getLSpecimenNo());
                resultReleaseService.acceptProcInfeec(contextDTO.getVDate(),contextDTO.getFacilityId(),contextDTO.getSectionCode(),contextDTO.getLSpecimenNo(),contextDTO.getUserId(),contextDTO.getLanguageId());
                log.info("Processed infection report for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (Exception e) {
            log.error("Error handling report generation for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle report generation", e);
        }
    }

    /**
     * Handles review validation by setting bill error status, determining message
     * reference IDs, and throwing business exceptions if review conditions are met.
     *
     * @param contextDTO The context containing review flags and application version information
     * @throws BusinessException If any review validation conditions are triggered
     */
    void handleReviewValidation(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling review validation for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            contextDTO.setPBillErrorYn(Variables.N);


            if (shouldThrowReviewException(contextDTO)) {
                String errorMessage = contextDTO.getLvMessageRefId() + "- " +
                        resultEntryService.getErrorMessageByErrorCode(contextDTO.getLvMessageRefId(), contextDTO.getLanguageId());

                log.error("Review validation failed for specimen: {} - Message ID: {}, Error: {}",
                        contextDTO.getLSpecimenNo(), contextDTO.getLvMessageRefId(), errorMessage);

                throw new BusinessException(contextDTO.getLvMessageRefId(), errorMessage);
            }

            log.debug("Review validation passed for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (BusinessException e) {
            log.error("Business exception during review validation for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during review validation for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle review validation", e);
        }
    }

    /**
     * Determines the appropriate message reference ID based on review type
     * (technical or abnormal) and application version settings.
     *
     * @param contextDTO The context to update with the determined message reference ID
     */
    void determineMessageRefId(FlrTransactionContextDTO contextDTO) {
        try {
            if (Variables.Y.equals(contextDTO.getNdInsertTechnicalReviewYn()) || contextDTO.getNdInsertTech() > 0) {
                if (Variables.APPLICATION_VERSION.equals(contextDTO.getApplicationVersion()) && Variables.Y.equals(contextDTO.getNdHmcYn())) {
                    contextDTO.setLvMessageRefId(ErrorCodes.ERROR_RL7167);
                    log.debug("Set technical review message ID to ERROR_RL7167 for specimen: {}", contextDTO.getLSpecimenNo());
                } else {
                    contextDTO.setLvMessageRefId(ErrorCodes.ERROR_RL7168);
                    log.debug("Set technical review message ID to ERROR_RL7168 for specimen: {}", contextDTO.getLSpecimenNo());
                }
            } else if (Variables.Y.equals(contextDTO.getNdInsertAbnormalReviewYn()) || contextDTO.getNdInsertAbn() > 0) {
                if (Variables.APPLICATION_VERSION.equals(contextDTO.getApplicationVersion()) && !contextDTO.getNdHmcYn().equals(Variables.Y)) {
                    contextDTO.setLvMessageRefId(ErrorCodes.ERROR_RL7171);
                    log.debug("Set abnormal review message ID to ERROR_RL7171 for specimen: {}", contextDTO.getLSpecimenNo());
                } else {
                    contextDTO.setLvMessageRefId(ErrorCodes.ERROR_RL7172);
                    log.debug("Set abnormal review message ID to ERROR_RL7172 for specimen: {}", contextDTO.getLSpecimenNo());
                }
            }
        } catch (Exception e) {
            log.error("Error determining message reference ID for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            // Continue processing as this is not critical
        }
    }

    /**
     * Determines whether a review exception should be thrown based on various
     * review flags and insertion counters.
     *
     * @param contextDTO The context containing review flags and insertion counters
     * @return true if an exception should be thrown, false otherwise
     */
    boolean shouldThrowReviewException(FlrTransactionContextDTO contextDTO) {
        try {
            boolean shouldThrow = Variables.Y.equals(contextDTO.getNdInsertTechnicalReviewYn()) ||
                    Variables.Y.equals(contextDTO.getNdInsertAbnormalReviewYn()) ||
                    Variables.Y.equals(contextDTO.getNdInsertNormalReviewYn()) ||
                    contextDTO.getNdInsertTech() > 0 ||
                    contextDTO.getNdInsertAbn() > 0 ||
                    contextDTO.getNdInsertNor() > 0;

            log.debug("Review exception decision for specimen {}: {} (Tech: {}, Abn: {}, Nor: {}, TechCount: {}, AbnCount: {}, NorCount: {})",
                    contextDTO.getLSpecimenNo(), shouldThrow,
                    contextDTO.getNdInsertTechnicalReviewYn(), contextDTO.getNdInsertAbnormalReviewYn(), contextDTO.getNdInsertNormalReviewYn(),
                    contextDTO.getNdInsertTech(), contextDTO.getNdInsertAbn(), contextDTO.getNdInsertNor());

            return shouldThrow;
        } catch (Exception e) {
            log.error("Error determining review exception for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Handles Turn Around Time (TAT) monitoring and specimen locking by setting
     * button properties, checking for near-exceeded TAT, and processing specimen lock details.
     *
     * @param contextDTO The context containing facility, specimen, and function information
     */
    void handleTatAndLocking(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling TAT and locking for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Object buttonProperties = resultReleaseService.enableDisableButtons(Variables.RD, contextDTO.getFunctionId());
            contextDTO.getResult().put("buttonProperties", buttonProperties);
            log.debug("Set RD button properties for function: {}", contextDTO.getFunctionId());

            int pNearCrossedTat = resultEntryRepository.countByFunctionalId();
            log.debug("Near crossed TAT count: {}", pNearCrossedTat);

            if (pNearCrossedTat > 0) {
                log.debug("Processing near exceed TAT for section: {}", contextDTO.getSectionCode());
                holdAndSaveService.getRlNearExceedTat(contextDTO.getSectionCode());
                log.info("Processed near exceed TAT for section: {}", contextDTO.getSectionCode());
            } else {
                Object itemProperty = resultReleaseService.setItemProperty("VISIBLE", "PB_NEAR_CROSS_TAT_COUNT", "PROPERTY_FALSE");
                contextDTO.getResult().put("itemProperty", itemProperty);
                log.debug("Set TAT count visibility to false");
            }

            log.debug("Processing specimen lock details for specimen: {}", contextDTO.getLSpecimenNo());
            resultReleaseService.processSpecimenLockDetails(contextDTO.getFacilityId(), contextDTO.getLSpecimenNo(),
                    contextDTO.getLPatientId(), contextDTO.getSectionCode(), contextDTO.getFunctionId(),
                    contextDTO.getValidationRequestDTO().getUserId(), contextDTO.getWorkStationNo(),
                   contextDTO.getWorkStationNo(), contextDTO.getFacilityId(), contextDTO.getWorkStationNo(),
                    contextDTO.getFacilityId(), Variables.D);

            log.info("Successfully processed TAT and locking for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (Exception e) {
            log.error("Error handling TAT and locking for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle TAT and locking", e);
        }
    }


    public CategoryDetailsViewDTO getCategoryDetailsView(Long specimenNo, String lPatientId, String facilityId) {
        CategoryDetailsViewDTO categoryDetailsViewDTO = rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(lPatientId, specimenNo,facilityId);
        return categoryDetailsViewDTO;

    }

     public String buildErrorMessage(String errorCode, String languageId) {
        return errorCode + " - " + resultEntryService.getErrorMessageByErrorCode(errorCode, languageId);
    }

    /**
     * Processes validation rules and computes formula-based test results.
     * PROCEDURE NAME: rl_fuct
     * <p>This method checks if a record group exists for the user and test code,
     * retrieves all related records, applies test-specific formulas, calculates
     * results, rounds them as required, and assigns numeric prefixes for negative values.</p>
     *
     * @param validationRequestDTO DTO containing user information and test context
     * @throws IOException if an I/O error occurs during processing
     * @throws InterruptedException if the thread is interrupted
     */
    @Override
    public void rlFunction(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException {
        Double formulaResult = null;
        String controlBlockNdFormulaString = null;
        int vNoOfDecimal;
        int vSignificantDigit = 0;
        int vTestResult = 0;
        String numericResult = null;
        String numericPrefix = "";
        boolean groupExists = recordGroupRedisService.groupExists("FUNCTION", Variables.RESULT, validationRequestDTO.getUserId(), String.valueOf(new Date()));
        int lCount = recordGroupRedisService.fetchAllRecordRow("FUNCTION", Variables.RESULT, validationRequestDTO.getUserId(), String.valueOf(new Date())).size();
        log.debug("Group exists: {}, Record count: {}", groupExists, lCount);
        for (InvestigationResultDTO testCode : validationRequestDTO.getListOfTestCodes()) {
           RlTestCode testCodeMaster = testCode.getRlTestCode();
            if(!Variables.Y.equals(helperService.safeCastObjectToString(testCodeMaster.getFunction()))) {
                continue;
            }
            RlTestResult numericResultFromDbDto = rlTestResultRepository.getTestDetailsForEyeIcon(testCode.getTestCode(), validationRequestDTO.getSpecimenNo(), testCode.getGroupCode());
            if (numericResultFromDbDto == null) {
                log.warn("No RlTestResult found for testCode: {}, specimenNo: {}, groupCode: {}", testCode.getTestCode(), validationRequestDTO.getSpecimenNo(), testCode.getGroupCode());
                continue;
            }
            String numericResultDB = numericResultFromDbDto.getNumericResult() != null ? numericResultFromDbDto.getNumericResult() : "!!";
            if (testCode.getNumericResult() != null) {
                if (!numericResultDB.equalsIgnoreCase(testCode.getNumericResult())) {
                    List<String> formulaFunctionByTestCode = testFunctionRepository.findFormulaFunctionByTestCode(testCode.getTestCode());
                    for (String formulaFunction : formulaFunctionByTestCode) {
                        ValidationAndReflexTestsImpl.controlBlockNdFormulaString = formulaFunction;
                        validationAndReflexTests.checkFormulaString("RESULT", validationRequestDTO, testCode.getTestCode(), validationRequestDTO.getUserId(), testCode.getNumericResult(), null);
                        formulaResult = validationAndReflexTests.calculateFormulaString(vTestResult, validationRequestDTO.getUserId());
                        log.info("Record [{}]: Formula [{}] evaluated. Result: {}", testCode, controlBlockNdFormulaString, formulaResult);
                    }
                    if (formulaResult == null) {
                      continue;
                    } else {
                        String roundDecimal = testCodeMaster.getRoundDecimal();
                        vNoOfDecimal = testCodeMaster.getNoOfDecimals() == null ? 0 : testCodeMaster.getNoOfDecimals();
                        vSignificantDigit = testCodeMaster.getSignificantDigit() == null ? 0 : testCodeMaster.getSignificantDigit();
                        formulaResult = Double.valueOf(validationAndReflexTests.checkRoundOfDecimal(String.valueOf(formulaResult), roundDecimal, vNoOfDecimal));
                        numericResult = validationAndReflexTests.checkSignificantDecimalDigits(formulaResult, vNoOfDecimal, vSignificantDigit);

                    }
                    if (numericResult != null && helperService.parseDoubleSafe(numericResult, 0.0) < 0.0) {
                        testCode.setNumericPrefix("-");
                        testCode.setNumericResult(String.valueOf(Math.abs(helperService.parseDoubleSafe(numericResult, 0.0))));
                    } else {
                        testCode.setNumericPrefix(null);
                        testCode.setNumericResult(numericResult);
                    }
                }
            }
        }
    }
    
    /**
     * Applies derived result rules to a list of investigation test codes for a given specimen.
     * PROCEDURE NAME:  RL_DERIVE
     * <p>This method evaluates each test code in the {@link ValidationRequestDTO} against configured
     * derived result rules (if any exist). If a match is found and the formula conditions are satisfied,
     * it assigns a derived comment to the test code. Otherwise, it clears the result comment fields.
     *
     * <p>The derived rules are determined by querying relevant repositories based on section code,
     * test code, derive code, and specimen details. Each applicable rule is evaluated against a formula
     * using {@code checkFormulaTest}. If successful, the corresponding derived result comment is applied
     * to the test code.
     *
     * @param validationRequestDTO the data transfer object containing specimen and test code information
     */
	public void rlDerive(ValidationRequestDTO validationRequestDTO) throws DataAccessException{
		String testFound = null;
		String derivedResComm = null;
		String lSetupExistsYn;
		String lBloodTest = null;
		String vBloodRhGroup;
		String specimenNo = validationRequestDTO.getSpecimenNo();
		String facilityId = validationRequestDTO.getFacilityId();
		String sectionCode = validationRequestDTO.getSectionCode();

        boolean exist = recordGroupRedisService.groupExists(Variables.DERIVE, Variables.RESULT,
                validationRequestDTO.getUserId(), String.valueOf(new Date()));
        int count = recordGroupRedisService
                .fetchAllRecordRow(Variables.DERIVE, Variables.RESULT, validationRequestDTO.getUserId(),
                        String.valueOf(new Date()))
                .size();

        if (!exist || count == 0) {
            log.info("No records found for userId={} - exiting rlDerive", validationRequestDTO.getUserId());
            return;
        }

        for (int i = 0; i < count; i++) {
            Map<String, Object> map = recordGroupRedisService.fetchRecordRow(Variables.DERIVE, Variables.RESULT,
                    validationRequestDTO.getUserId(), String.valueOf(new Date()), i);
            List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
            log.debug("Processing record {} with map keys: {}", i, map.keySet());
            for (InvestigationResultDTO code : listOfTestCodes) {
                log.debug("Processing test code: {}", code.getTestCode());
                testFound = YesOrNoValue.YES.getValue();
                lSetupExistsYn = YesOrNoValue.NO.getValue();
                derivedResComm = null;

                List<DerivedResultDTO> derivedResults = rlRuleDeriveResultRepository.findDerivedResults(sectionCode,
                        code.getTestCode());

                if (derivedResults.isEmpty()) {
                    log.debug("No derived results found for test code {}", code.getTestCode());
                    continue;
                }

                lSetupExistsYn = YesOrNoValue.YES.getValue();
                lBloodTest = code.getTestCode();

                for (DerivedResultDTO c1 : derivedResults) {
                    log.debug("DerivedResult: deriveCode={}, deriveTestCode={}", c1.getDeriveCode(), c1.getDeriveTestCode());
                    List<RuleDeriveResultCountDTO> matchingDeriveSeqNumbers = ruleDeriveResultDtlRepository
                            .findMatchingDeriveSeqNumbers(c1.getDeriveCode(), sectionCode, c1.getDeriveTestCode(),
                                    specimenNo, facilityId);

                    for (RuleDeriveResultCountDTO c4 : matchingDeriveSeqNumbers) {
                        List<RuleDeriveResultHdrDTO> ruleDerive = ruleDeriveResultHdrRepository.findByCriteria(
                                c1.getDeriveCode(), sectionCode, c4.getDeriveSeqNo(), c1.getDeriveTestCode());

                        for (RuleDeriveResultHdrDTO c2 : ruleDerive) {
                            List<RuleDeriveResultDtlDTO> ruleDeriveResult = ruleDeriveResultDtlRepository.findByCriteria(
                                    c2.getDeriveCode(), sectionCode, c2.getDeriveTestCode(), c4.getDeriveSeqNo());

                            for (RuleDeriveResultDtlDTO c3 : ruleDeriveResult) {
                                log.debug("checkFormulaTest for testCode={}, component={}, value={} => {}",
                                        c3.getTestCode(), c3.getComponent(), c3.getValue(), testFound);

                                testFound = checkFormulaTest(specimenNo, facilityId, c3.getTestCode(), c3.getComponent(),
                                        c3.getValue());
                                if (YesOrNoValue.NO.getValue().equals(testFound)) {
                                    log.debug("checkFormulaTest returned NO, breaking inner loop");
                                    break;
                                }
                            }

                            if (YesOrNoValue.NO.getValue().equals(testFound)) {
                                if (Variables.REC.equals(c2.getComponent())) {
                                    derivedResComm = null;
                                    log.debug("ResultCommentCode1 is null, derivedResComm set to {}", derivedResComm);
                                }
                                break;
                            }

                            if (!Variables.REC.equals(c2.getComponent())) {
                                continue;
                            }

                            if (!YesOrNoValue.YES.getValue().equals(lSetupExistsYn)) {
                                continue;
                            }

                            Optional<String> optResultCommentCode1 = Optional.ofNullable(code.getResultCommentCode1());

                            if (optResultCommentCode1.isEmpty()) {
                                derivedResComm = c2.getDeriveTestValue();
                                break;
                            }

                            vBloodRhGroup = optResultCommentCode1.get();
                            if (c2.getDeriveTestCode().equals(vBloodRhGroup)) {
                                derivedResComm = c2.getDeriveTestCode();
                                break;
                            }

                        }

                        if (derivedResComm != null) {
                            break;
                        }
                    }

                    if (derivedResComm != null) {
                        break;
                    }
                }

                if (lBloodTest != null && lBloodTest.equals(code.getTestCode())) {
                    if (derivedResComm == null) {
                        code.setResultCommentCode1(null);
                        code.setResultCommentCode2(null);
                        log.info("Set resultCommentCode1 and Code2 to null for testCode {}", code.getTestCode());
                    }
                }

                if (YesOrNoValue.YES.getValue().equals(lSetupExistsYn)) {
                    if (lBloodTest != null && lBloodTest.equals(code.getTestCode())) {
                        derivedResComm = null;
                        code.setResultCommentCode1(null);
                        code.setResultCommentDesc1(null);
                        log.info("Setup exists and bloodTest matches testCode, cleared derivedResComm and comment codes for testCode {}", code.getTestCode());
                    } else {
                        code.setResultCommentCode1(derivedResComm);
                    }
                }
            }
        }
        log.info("Finished rlDerive for userId={}", validationRequestDTO.getUserId());
    }

    /**
     * Checks whether the specified value exists among the result comment codes for a given test.
     * This method is specifically used for formula tests under the REC (Result Comment) component type.
     * CHECK_FORMULA_TEST - Under rl_derive
     * @param specimenNo the specimen number associated with the test
     * @param facilityId the facility ID where the test was performed
     * @param vTestCode the test code to look up
     * @param vComponent the component type (expected to be "REC" to perform the check)
     * @param vValue the value to compare against result comment codes
     * @return "Y" if the value matches any result comment code; "N" otherwise
     * @throws Exception if an unexpected error occurs during result comment retrieval or comparison
     */
    String checkFormulaTest(String specimenNo, String facilityId, String vTestCode, String vComponent, String vValue) throws DataAccessException {
        log.info("Checking formula test for specimenNo={}, facilityId={}, testCode={}, component={}, value={}",
                specimenNo, facilityId, vTestCode, vComponent, vValue);
        String vTestFound = YesOrNoValue.NO.getValue();
        String lResultCommentCode1;
        String lResultCommentCode2;
        String lResultCommentCode3;
        String lResultCommentCode4;
        if(Variables.REC.equals(vComponent)){
            Optional<TestResultCommentDTO> resultComments = rlTestResultRepository.findResultComments(specimenNo, facilityId, vTestCode);
            if(resultComments.isPresent()){
                TestResultCommentDTO testResultCommentDTO = resultComments.get();
                lResultCommentCode1 = testResultCommentDTO.getResultCommentCode1();
                lResultCommentCode2 = testResultCommentDTO.getResultCommentCode2();
                lResultCommentCode3 = testResultCommentDTO.getResultCommentCode3();
                lResultCommentCode4 = testResultCommentDTO.getResultCommentCode4();
                if(vValue.equals(lResultCommentCode1) || vValue.equals(lResultCommentCode2) || vValue.equals(lResultCommentCode3) || vValue.equals(lResultCommentCode4)){
                    vTestFound = YesOrNoValue.YES.getValue();
                    log.info("Match found for value={} in result comments for testCode={}", vValue, vTestCode);
                }
            }
            else {
                vTestFound = YesOrNoValue.NO.getValue();
            }
        }
        return vTestFound;
    }

    //Second-level-review -Save_transaction
    /**
     * Saves a transaction and processes investigation results, including validations,
     * checks for abnormal/normal/technical review requirements, printing decisions,
     * and request header updates.
     *
     * @param saveTransactionDTO The DTO containing transaction and patient details.
     * @return A map containing the outcome of the transaction, including any button properties and flags.
     * @throws IOException If an I/O error occurs during result validation or service interactions.
     * @throws InterruptedException If the operation is interrupted.
     * @throws ParseException If there is a date parsing error.
     */
    @Override
    @Transactional
    public Map<String, Object> slrSaveTransaction(SaveTransactionDTO saveTransactionDTO, String callingFunction, String pHaadColor, String pHideDonorDtls) throws IOException, InterruptedException, ParseException, DataAccessException {
        log.info("Starting slrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                saveTransactionDTO.getSpecimenNo(), saveTransactionDTO.getPatientId(), saveTransactionDTO.getFacilityId());

        String l_cursor_block = null;
        String vSpecimenNo = null;
        String pBillErrorYn = null;
        String pCommittedYn;
        String ndPrintResultYn = null;
        String ndUpdReqHdrYn = null;
        String lShouldPrintYn = null;
        String vPrintYn = null;
        String pPrintResultYn = null;
        int ndInsertSpecimenForPrint = 0;
        int ndBloodCounter = 0;
        String lSpecialtyCode = null;
        String lPatientClass = null;
        String functionId = Variables.RESULT_ENT_SPEC;
        Date vDate = null;
        String ndInsertTechnicalReviewYn = null;
        int ndInsertTech = 0;
        String ndHmcYn = null;
        String ndInsertAbnormalReviewYn = null;
        String ndInsertNormalReviewYn = null;
        String lvMessageRefId = null;
        int ndInsertAbn = 0;
        int ndInsertNor = 0;
        int pNearCrossedTat = 0;
        String anatomyUserMarkerCode = null;

        String lSpecimenNo = saveTransactionDTO.getSpecimenNo();
        String lPatientId = saveTransactionDTO.getPatientId();
        String facilityId = saveTransactionDTO.getFacilityId();
        String applicationVersion = saveTransactionDTO.getApplicationVersion();
        List<InvestigationResultDTO> testCodes = saveTransactionDTO.getTestCodes();
        String performSiteCode = saveTransactionDTO.getPerformSiteCode();
        String sectionCode = saveTransactionDTO.getSectionCode();
        String episodeType = saveTransactionDTO.getEpisodeType();
        String userId=saveTransactionDTO.getUserId();
        String workGroupCode = saveTransactionDTO.getWorkGroupCode();
        String orderId = null;
        String orderTypeCode = null;
        String encounterId = null;
        String languageId = saveTransactionDTO.getLanguageId();
        Map<String, Object> result = new HashMap<>();

        RlRequestHeader rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(saveTransactionDTO.getSpecimenNo(),saveTransactionDTO.getSectionCode(), saveTransactionDTO.getPatientId(), saveTransactionDTO.getFacilityId());

        saveTransactionDTO.getTestCodes().forEach(testCode -> testCode.setRlRequestHeader(rlRequestHeader));
        log.debug("Retrieving section word configuration for facilityId: {}, sectionCode: {}", facilityId, sectionCode);
        String useSectionWordYn = rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(facilityId,sectionCode);

        if (saveTransactionDTO.getSpecimenNo() != null) {

            log.info("Processing specimen number: {}", lSpecimenNo);
            vSpecimenNo = lSpecimenNo;

            result.put("buttonProperties", resultReleaseService.enableDisableButtons("D", functionId));
            pBillErrorYn = Variables.N;


            log.info("Performing validation for PatientId: {}", lPatientId);
            ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
            validationRequestDTO.setPatientId(lPatientId);
            validationRequestDTO.setListOfTestCodes(testCodes);
            validationRequestDTO.setFacilityId(facilityId);
            validationRequestDTO.setApplicationVersion(applicationVersion);
            validationRequestDTO.setPerformSiteCode(performSiteCode);
            validationRequestDTO.setSectionCode(sectionCode);
            validationRequestDTO.setLanguageId(languageId);
            validationRequestDTO.setListOfTestCodes(testCodes);
            validationRequestDTO.setUserId(userId);
            validationRequestDTO.setSpecimenNo(lSpecimenNo);
            Long vSpecimenNumber = Long.valueOf(lSpecimenNo);
            ValidateBeforeCommitOutput validateBeforeCommitOutput = null;

            if (!Variables.Y.equals(pBillErrorYn != null ? pBillErrorYn : Variables.N)) {   //-------1
                log.debug("Deleting from review for lSpecimenNo: {}", vSpecimenNumber);
                levelTwoReviewServiceImpl.deleteFromReview(helperService.parseLongSafe(lSpecimenNo, null), facilityId, lPatientId, languageId);

                log.debug("Computing result by formula");
                validationAndReflexTests.rlFunction(validationRequestDTO);

                log.debug("Running RL derive validation");
                validationAndReflexTests.rlDerive(validationRequestDTO);


                ValidateBeforeCommitInput commitInput = new ValidateBeforeCommitInput();
                commitInput.setTestCodes(saveTransactionDTO.getTestCodes());
                commitInput.setFacilityId(facilityId);
                commitInput.setLanguageId(languageId);
                commitInput.setWsNo(saveTransactionDTO.getWorkStationNo());
                commitInput.setNdModifyFlagYn(Variables.N);
                commitInput.setGender(saveTransactionDTO.getGender());
                commitInput.setTotalAgeInDays(saveTransactionDTO.getTotalAgeInDays());
                commitInput.setSpecimenNo(Long.valueOf(lSpecimenNo));
                commitInput.setPatientId(lPatientId);
                commitInput.setEpisodeType(episodeType);
                commitInput.setSectionCode(sectionCode);
                commitInput.setStatus(saveTransactionDTO.getStatus());
                commitInput.setUser(saveTransactionDTO.getUserId());
                commitInput.setPOrgMultiStg(resultEntryRepository.countOrgMultiStage());
                commitInput.setOperatingFacilityId(saveTransactionDTO.getFacilityId());
                commitInput.setSpecimenRegisterDate(saveTransactionDTO.getSpecimenRegisterDate());

                log.debug("Validating before commit");
                validateBeforeCommitOutput = levelTwoReviewServiceImpl.validateBeforeCommit(commitInput);
                ndHmcYn = rlParamRepository.getNdHmcYNValue();
                ndInsertAbn = validateBeforeCommitOutput.getNdInsertAbn();
                ndInsertAbnormalReviewYn = validateBeforeCommitOutput.getNdInsertAbnormalReviewYn();
                ndInsertNormalReviewYn = validateBeforeCommitOutput.getNdInsertNormalReviewYn();
                ndInsertTech = validateBeforeCommitOutput.getNdInsertTech();
                ndInsertTechnicalReviewYn = validateBeforeCommitOutput.getNdInsertTechnicalReview();
                ndInsertNor = validateBeforeCommitOutput.getNdInsertNor();

                log.debug("Checking result status");
                Map<String, Object> checkResultStatus = resultReleaseServiceImpl.flCheckResultStatus(validateBeforeCommitOutput.getInvestigationList(),null,
                        lSpecimenNo,facilityId, validationRequestDTO.getSourceCode(),saveTransactionDTO.getSourceType(), validationRequestDTO.getUserId(),commitInput.getWsNo(),
                        lPatientId,applicationVersion,languageId);

                ndPrintResultYn = checkResultStatus.get("printResultYn") != null ? (String) checkResultStatus.get("printResultYn") : null;
                ndInsertSpecimenForPrint = checkResultStatus.get("insertSpecimenForPrint") != null ? (int) checkResultStatus.get("insertSpecimenForPrint") : 0;
                orderId = checkResultStatus.get("orderId") != null ? (String) checkResultStatus.get("orderId") : null;
                orderTypeCode = checkResultStatus.get("orderTypeCode") != null ? (String) checkResultStatus.get("orderTypeCode") : null;
                encounterId = checkResultStatus.get("encounterId") != null ? (String) checkResultStatus.get("encounterId") : null;
                ndUpdReqHdrYn = checkResultStatus.get("ndUpdReqHdrYn") != null ? (String) checkResultStatus.get("ndUpdReqHdrYn") : null;

                saveTransactionDTO.setOrderId(orderId);
                saveTransactionDTO.setOrderTypeCode(orderTypeCode);
                saveTransactionDTO.setEncounterId(encounterId);

                log.debug("Retrieving anatomy user marker code");
                if (StringUtils.hasText(saveTransactionDTO.getHistologicalMarkerCode())) {
                    levelOneReviewServiceImpl.updateSampleMarkerCode(lPatientId, vSpecimenNumber, saveTransactionDTO.getHistologicalMarkerCode(), facilityId, commitInput.getWsNo(), userId);
                }
            }

            if (Variables.Y.equals(ndUpdReqHdrYn)) {
                log.debug("Updating request header");
                resultReleaseService.updateRequestHeader(lPatientId, lSpecimenNo, facilityId, validationRequestDTO.getUserId(), languageId);
            }

            lShouldPrintYn = "Y";
            String ndIntervalTestYn = resultEntryService.checkIntervalSpecimen(lSpecimenNo, facilityId);

            prepareTransactionData(saveTransactionDTO, ndIntervalTestYn, ndPrintResultYn, ndInsertSpecimenForPrint, lShouldPrintYn, lSpecimenNo, facilityId, vPrintYn, pPrintResultYn, sectionCode, lPatientId, languageId, validationRequestDTO, saveTransactionDTO.getTestCodes(), episodeType, useSectionWordYn, orderId, orderTypeCode, vDate, ndBloodCounter, encounterId, lSpecialtyCode, lPatientClass, functionId, result, ndInsertTechnicalReviewYn, ndInsertTech, applicationVersion, ndHmcYn, lvMessageRefId, ndInsertAbnormalReviewYn, ndInsertAbn, ndInsertNormalReviewYn, ndInsertNor, callingFunction, saveTransactionDTO.getWorkStationNo());

            for (InvestigationResultDTO resultDTO : validateBeforeCommitOutput.getInvestigationList()) {
                try {
                    slrSaveRlTestResult(resultDTO, lSpecimenNo, lPatientId, facilityId, userId, sectionCode, languageId, saveTransactionDTO.getWorkStationNo());
                } catch (IOException | InterruptedException e) {
                    log.error("Error saving RlTestResult for testCode: {}, specimenNo: {}.", resultDTO.getTestCode(), lSpecimenNo, e);
                }
            }
            saveClinicalHistoryData(saveTransactionDTO);
            saveNotifyRecords(saveTransactionDTO);
        }

        log.info("Completed slrSaveTransaction successfully for lSpecimenNo={}", saveTransactionDTO.getSpecimenNo());
        return result;
    }

    /**
     * Validates the transaction input by performing:
     * - Review deletion
     * - Formula-based result calculation
     * - Derivation validation logic
     *
     * Also prepares and returns the `ValidateBeforeCommitInput` used for subsequent review and commit processing.
     *
     * @param dto    The transaction DTO containing all input data for processing.
     * @param result A shared result map to store interim data such as button properties.
     * @return A fully populated {@link ValidateBeforeCommitInput} object used for validation and commit processing.
     * @throws BusinessException If any exception occurs during validation steps.
     */
    ValidateBeforeCommitInput validateTransactionInputs(SaveTransactionDTO dto, Map<String, Object> result) {
        log.info("Starting transaction validation for specimenNo: {}", dto.getSpecimenNo());
        try {
            String facilityId = dto.getFacilityId();
            String lPatientId = dto.getPatientId();
            String languageId = dto.getLanguageId();
            String vSpecimenNo = dto.getSpecimenNo();

            result.put("buttonProperties", resultReleaseService.enableDisableButtons("D", Variables.RESULT_ENT_SPEC));

            ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
            validationRequestDTO.setPatientId(lPatientId);
            validationRequestDTO.setListOfTestCodes(dto.getTestCodes());
            validationRequestDTO.setFacilityId(facilityId);
            validationRequestDTO.setApplicationVersion(dto.getApplicationVersion());
            validationRequestDTO.setPerformSiteCode(dto.getPerformSiteCode());
            validationRequestDTO.setSectionCode(dto.getSectionCode());
            validationRequestDTO.setLanguageId(languageId);
            validationRequestDTO.setUserId(dto.getUserId());

            Long specimenNo = Long.valueOf(vSpecimenNo);

            log.debug("Deleting existing review data");
            levelTwoReviewServiceImpl.deleteFromReview(specimenNo, facilityId, lPatientId, languageId);

            log.debug("Computing formula results for validation");
            levelOneReviewService.computeResultByFormula(validationRequestDTO);

            log.debug("Running RL derive validation logic");
            validationAndReflexTests.rlDerive(validationRequestDTO);

            log.debug("Preparing ValidateBeforeCommitInput object");
            ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
            input.setTestCodes(dto.getTestCodes());
            input.setFacilityId(facilityId);
            input.setLanguageId(languageId);
            input.setNdModifyFlagYn(Variables.N);
            input.setSpecimenNo(specimenNo);
            input.setPatientId(lPatientId);
            input.setEpisodeType(dto.getEpisodeType());
            input.setSectionCode(dto.getSectionCode());
            input.setStatus(dto.getStatus());
            input.setUser(dto.getUserId());
            input.setPOrgMultiStg(resultEntryRepository.countOrgMultiStage());
            input.setOperatingFacilityId(facilityId);
            input.setSpecimenRegisterDate(dto.getSpecimenRegisterDate());
            input.setWsNo(dto.getWorkStationNo());

            log.info("Validation completed successfully for specimenNo: {}", dto.getSpecimenNo());
            return input;
        } catch (Exception e) {
            log.error("Error during transaction validation for specimenNo: {}", dto.getSpecimenNo());
            throw new BusinessException("Validation failed for specimen: " + dto.getSpecimenNo());
        }
    }

    /**
     * Handles second-level validation output, including:
     * - Technical/abnormal/normal review flags
     * - Result print status
     * - Order and encounter information retrieval
     *
     * Populates relevant output and sets values back into the input DTO as needed.
     *
     * @param dto   The transaction DTO which may get updated with order-related details.
     * @param input The input for validation previously built.
     * @return {@link ReviewStatusOutput} containing review-related flags and order data.
     * @throws BusinessException If review computation or status checking fails.
     */
    ReviewStatusOutput processReviewAndStatus(SaveTransactionDTO dto, ValidateBeforeCommitInput input) {
        log.info("Starting review and result status checks for specimenNo: {}", dto.getSpecimenNo());
        try {
            ValidateBeforeCommitOutput output = levelTwoReviewServiceImpl.validateBeforeCommit(input);
            Map<String, Object> statusMap = resultReleaseServiceImpl.SlrCheckResultStatus(
                    dto.getTestCodes(), null, Long.valueOf(dto.getSpecimenNo()), dto.getFacilityId(), null,
                    dto.getSourceType(), dto.getUserId(), input.getWsNo(), null,
                    dto.getPatientId(), dto.getLanguageId(), null  ,dto.getApplicationVersion()
            );

            ReviewStatusOutput review = new ReviewStatusOutput();
            review.setNdInsertTech(output.getNdInsertTech());
            review.setNdInsertTechnicalReviewYn(output.getNdInsertTechnicalReview());
            review.setNdInsertAbn(output.getNdInsertAbn());
            review.setNdInsertAbnormalReviewYn(output.getNdInsertAbnormalReviewYn());
            review.setNdInsertNormalReviewYn(output.getNdInsertNormalReviewYn());
            review.setNdInsertNor(output.getNdInsertNor());
            review.setNdHmcYn(output.getNdHmcYn());
            review.setPrintResultYn((String) statusMap.get("printResultYn"));
            review.setInsertSpecimenForPrint((int) statusMap.getOrDefault("insertSpecimenForPrint", 0));
            review.setOrderId((String) statusMap.get("orderId"));
            review.setOrderTypeCode((String) statusMap.get("orderTypeCode"));
            review.setEncounterId((String) statusMap.get("encounterId"));

            dto.setOrderId(review.getOrderId());
            dto.setOrderTypeCode(review.getOrderTypeCode());
            dto.setEncounterId(review.getEncounterId());

            log.info("Review and result status check completed for specimenNo: {}", dto.getSpecimenNo());
            return review;
        } catch (Exception e) {
            log.error("Error during review/status check for specimenNo: {}", dto.getSpecimenNo());
            throw new BusinessException("Review or status evaluation failed for specimen: " + dto.getSpecimenNo());
        }
    }

    /**
     * Prepares final transaction data to be committed. This includes:
     * - Building a full {@link FlrTransactionContextDTO}
     * - Populating it with patient, order, review, and category info
     * - Calling the downstream `slrPrepareTransactionData` method
     *
     * @param dto              The incoming DTO with user and transaction details.
     * @param result           The result map that will be updated and eventually returned.
     * @param input            The validated input object from earlier processing steps.
     * @param review           The computed review output flags.
     * @param useSectionWordYn A flag determining section editor behavior from repository.
     * @throws BusinessException If any exception is encountered while preparing data.
     */
    void prepareFinalTransactionData(SaveTransactionDTO dto, Map<String, Object> result,
                                             ValidateBeforeCommitInput input, ReviewStatusOutput review,
                                             String useSectionWordYn, String pHaadColor, String pHideDonorDtls, String callingFuntion) {
        log.info("Preparing final transaction data for specimenNo: {}", dto.getSpecimenNo());
        try {
            String lPatientId = dto.getPatientId();
            Long specimenNo = Long.valueOf(dto.getSpecimenNo());

            CategoryDetailsViewDTO categoryDetails = rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(
                    lPatientId, specimenNo, dto.getFacilityId());

            FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
            contextDTO.setNdIntervalTestYn(resultEntryService.checkIntervalSpecimen(dto.getSpecimenNo(), dto.getFacilityId()));
            contextDTO.setNdPrintResultYn(review.getPrintResultYn());
            contextDTO.setNdInsertSpecimenForPrint(review.getInsertSpecimenForPrint());
            contextDTO.setLShouldPrintYn("Y");
            contextDTO.setLSpecimenNo(dto.getSpecimenNo());
            contextDTO.setFacilityId(dto.getFacilityId());
            contextDTO.setSectionCode(dto.getSectionCode());
            contextDTO.setLPatientId(lPatientId);
            contextDTO.setLanguageId(dto.getLanguageId());
            contextDTO.setUserId(dto.getUserId());
            contextDTO.setTestCodes(dto.getTestCodes());
            contextDTO.setEpisodeType(dto.getEpisodeType());
            contextDTO.setUseSectionWordYn(useSectionWordYn);
            contextDTO.setOrderId(dto.getOrderId());
            contextDTO.setOrderTypeCode(dto.getOrderTypeCode());
            contextDTO.setEncounterId(dto.getEncounterId());
            contextDTO.setFunctionId(Variables.RESULT_ENT_SPEC);
            contextDTO.setResult(result);
            contextDTO.setNdInsertTechnicalReviewYn(review.getNdInsertTechnicalReviewYn());
            contextDTO.setNdInsertTech(review.getNdInsertTech());
            contextDTO.setApplicationVersion(dto.getApplicationVersion());
            contextDTO.setNdHmcYn(review.getNdHmcYn());
            contextDTO.setNdInsertAbnormalReviewYn(review.getNdInsertAbnormalReviewYn());
            contextDTO.setNdInsertAbn(review.getNdInsertAbn());
            contextDTO.setNdInsertNormalReviewYn(review.getNdInsertNormalReviewYn());
            contextDTO.setNdInsertNor(review.getNdInsertNor());
            contextDTO.setPBillErrorYn(Variables.N);
            contextDTO.setPHaadColor(pHaadColor);
            contextDTO.setCallingFunction(callingFuntion);
            contextDTO.setPHideDonarDtls(pHideDonorDtls);
            contextDTO.setCategoryDetailsViewDTO(categoryDetails);
            contextDTO.setWorkGroupCode(dto.getWorkGroupCode());
            contextDTO.setPerformSiteCode(dto.getPerformSiteCode());
            contextDTO.setWorkStationNo(dto.getWorkStationNo());

            slrPrepareTransactionData(dto, contextDTO);

            log.info("Transaction preparation complete for specimenNo: {}", dto.getSpecimenNo());
        } catch (Exception e) {
            log.error("Error preparing transaction data for slrPrepareTransactionData against specimenNo: {}", dto.getSpecimenNo());
            throw new BusinessException("Failed to prepare transaction data for slrPrepareTransactionData against specimen: " + dto.getSpecimenNo());
        }
    }

    /**
     * Prepares transaction data for FLR (Final Laboratory Result) processing.
     * This method orchestrates the entire transaction preparation workflow by calling
     * specialized handler methods for different aspects of the process.
     *
     * @param saveTransactionDTO The transaction data to be saved
     * @param contextDTO The context containing all necessary data for transaction processing
     * @throws ParseException If date parsing fails during processing

     */

    void slrPrepareTransactionData(SaveTransactionDTO saveTransactionDTO, FlrTransactionContextDTO contextDTO) throws ParseException {
        log.info("Starting SLR transaction data preparation for specimen: {}, patient: {}, facility: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getLPatientId(), contextDTO.getFacilityId());

        try {
            if (!contextDTO.getNdIntervalTestYn().equals(Variables.Y)) {
                log.debug("Interval test flag is not 'Y', skipping transaction preparation");
                handlePrintingLogic(contextDTO);
                return;
            }


            slrHandleOrderStatusUpdate(contextDTO, saveTransactionDTO);
            slrHandleInfectionDetails(contextDTO);
            slrHandleBarcodeScanningLogic(contextDTO);
            slrHandleSmsNotification(saveTransactionDTO);
            slrHhandleReportGeneration(contextDTO);
            slrHandleTatAndLocking(contextDTO);

            log.info("Successfully completed SLR transaction data preparation for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (BusinessException e) {
            log.error("Business exception during Saving transaction for second level review for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during Saving transaction for second level review for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to prepare Save transaction data for second level review", e);
        }
    }

    /**
     * Handles all printing-related logic including print status determination,
     * print request insertion, word processing, and pending word result handling.
     *
     * @param contextDTO The context containing specimen and facility information
     * @throws ParseException If date parsing fails during print request processing
     * @throws IOException If I/O operations fail during word processing
     * @throws InterruptedException If the process is interrupted during word processing
     */
    void handlePrintingLogic(FlrTransactionContextDTO contextDTO) throws ParseException, IOException, InterruptedException {
        log.debug("Starting printing logic for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            if (Variables.Y.equals(contextDTO.getNdPrintResultYn()) && contextDTO.getNdInsertSpecimenForPrint() > 0) {
                log.debug("Checking print eligibility for specimen: {}", contextDTO.getLSpecimenNo());
                contextDTO.setLShouldPrintYn(resultReleaseServiceImpl.checkShouldPrintYn(contextDTO.getLSpecimenNo(), contextDTO.getFacilityId()));
                contextDTO.setVPrintYn(Variables.N);
                contextDTO.setPPrintResultYn(Variables.N);
            }

            if (slrShouldProcessPrinting(contextDTO)) {
                log.debug("Processing printing for specimen: {}", contextDTO.getLSpecimenNo());
                slrProcessPrintStatus(contextDTO);

                if (Variables.Y.equals(contextDTO.getVPrintYn())) {
                    slrInsertPrintRequest(contextDTO);
                }

                slrHandleWordProcessingAndCopyDoc(contextDTO);
                slrHandlePendingWordResult(contextDTO);
            } else {
                log.debug("Skipping printing process for specimen: {}", contextDTO.getLSpecimenNo());
            }

            log.debug("Completed printing logic for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (Exception e) {
            log.error("Error during fetch print status for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Determines whether printing should be processed based on print result settings
     * and specimen print requirements.
     *
     * @param contextDTO The context containing print configuration flags
     * @return true if printing should be processed, false otherwise
     */
    boolean slrShouldProcessPrinting(FlrTransactionContextDTO contextDTO) {
        try {
            boolean shouldProcess = Variables.Y.equals(contextDTO.getNdPrintResultYn()) ||
                    (contextDTO.getNdInsertSpecimenForPrint() > 0 && contextDTO.getLShouldPrintYn().equals(Variables.Y));

            log.debug("Print processing decision for specimen {}: {}", contextDTO.getLSpecimenNo(), shouldProcess);
            return shouldProcess;
        } catch (Exception e) {
            log.error("Error determining print processing for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Processes the print status by checking facility and section print settings,
     * then determining the final print status based on patient and specimen information.
     *
     * @param contextDTO The context containing facility, section, patient, and specimen data
     */
    void slrProcessPrintStatus(FlrTransactionContextDTO contextDTO) {
        log.debug("Processing print status for specimen: {}, facility: {}, section: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getFacilityId(), contextDTO.getSectionCode());

        try {
            String vStat = resultReleaseService.getPrintStatus(contextDTO.getFacilityId(), contextDTO.getSectionCode());
            log.debug("Initial print status for facility {}: {}", contextDTO.getFacilityId(), vStat);

            if (Variables.Y.equals(vStat)) {    
            	Long specimenId = helperService.convertStringToLong(contextDTO.getLSpecimenNo());
                vStat = levelOneReviewServiceImpl.getRequestStatus(contextDTO.getLPatientId(), specimenId, contextDTO.getFacilityId(), contextDTO.getLanguageId());

                contextDTO.setVPrintYn(Variables.Y.equals(vStat) ? Variables.Y : Variables.N);
                log.debug("Final print status for specimen {}: {}", contextDTO.getLSpecimenNo(), contextDTO.getVPrintYn());
            } else {
                contextDTO.setVPrintYn(Variables.N);
                log.debug("Print disabled for facility {}, setting print status to N", contextDTO.getFacilityId());
            }
        } catch (Exception e) {
            log.error("Error processing print status for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            contextDTO.setVPrintYn(Variables.N);
        }
    }

    /**
     * Inserts a background report generation request for printing.
     * Creates a new session and timestamp for the print request.
     *
     * @param contextDTO The context containing patient, specimen, and facility information
     */
    void slrInsertPrintRequest(FlrTransactionContextDTO contextDTO) {
        log.debug("Inserting print request for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Date ndCreatedDateTime = rlParamRepository.getServerDate();
            String ndSessionId = rlParamRepository.getSessionId();

            log.debug("Generated session ID: {} for print request", ndSessionId);

            resultReleaseService.insertSyBgRepGenRequest(
                    contextDTO.getLPatientId(),
                    contextDTO.getLSpecimenNo(),
                    String.valueOf(ndCreatedDateTime),
                    ndSessionId,
                    contextDTO.getFacilityId(),
                    contextDTO.getSectionCode(),
                    null,
                    contextDTO.getValidationRequestDTO().getUserId(),
                    contextDTO.getWorkStationNo(),
                    contextDTO.getWorkStationNo(),
                    contextDTO.getTestCodes()
            );

            log.info("Successfully inserted print request for specimen: {}, session: {}",
                    contextDTO.getLSpecimenNo(), ndSessionId);
        } catch (Exception e) {
            log.error("Error inserting print request for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to insert print request", e);
        }
    }

    /**
     * Handles word processing document copying for Crystal Reports.
     * Copies word processing documents if the episode type is not 'R' and
     * section word usage is enabled.
     *
     * @param contextDTO The context containing episode type and section word configuration
     * @throws IOException If document copying fails
     * @throws InterruptedException If the copying process is interrupted
     */
    void slrHandleWordProcessingAndCopyDoc(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling word processing for specimen: {}, episode type: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getEpisodeType());

        try {
            if (!Variables.R.equals(contextDTO.getEpisodeType()) && contextDTO.getUseSectionWordYn().equals(Variables.Y)) {
                String lBaseUrl = resultReleaseService.getCrUrlForWP(Variables.MSWLR);
                if (lBaseUrl != null) {
                    log.debug("Copying word processing document from URL: {} for specimen: {}",
                            lBaseUrl, contextDTO.getLSpecimenNo());

                    resultReleaseService.copyWpDocForCrRep(lBaseUrl, Long.valueOf(contextDTO.getLSpecimenNo()),
                            contextDTO.getLPatientId(), contextDTO.getFacilityId());

                    log.info("Successfully copied word processing document for specimen: {}", contextDTO.getLSpecimenNo());
                } else {
                    log.warn("Base URL for word processing is null for specimen: {}", contextDTO.getLSpecimenNo());
                }
            } else {
                log.debug("Skipping word processing copy for specimen: {} (episode type: {}, use section word: {})",
                        contextDTO.getLSpecimenNo(), contextDTO.getEpisodeType(), contextDTO.getUseSectionWordYn());
            }
        } catch (Exception e) {
            log.error("Error in word processing document copy for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle word processing", e);
        }
    }

    /**
     * Handles pending word result processing by checking for pending word results
     * when both print flags are enabled.
     *
     * @param contextDTO The context containing print flags and patient/specimen information
     */
    void slrHandlePendingWordResult(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling pending word result for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            if (Variables.Y.equals(contextDTO.getVPrintYn()) && Variables.Y.equals(contextDTO.getPPrintResultYn())) {
                int lCount = resultReleaseService.checkPendingWordResult(contextDTO.getLPatientId(),
                        contextDTO.getLSpecimenNo(), contextDTO.getFacilityId());

                log.debug("Found {} pending word results for specimen: {}", lCount, contextDTO.getLSpecimenNo());
                // Note: lPrintCaNoteYn logic was incomplete in original code
            } else {
                log.debug("Skipping pending word result check for specimen: {} (vPrint: {}, pPrint: {})",
                        contextDTO.getLSpecimenNo(), contextDTO.getVPrintYn(), contextDTO.getPPrintResultYn());
            }
        } catch (Exception e) {
            log.error("Error handling pending word result and pending result count for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            // Non-critical error, continue processing
        }
    }

    /**
     * Updates the order status for the given specimen and handles any errors
     * that occur during the update process.
     *
     * @param contextDTO The context containing order and specimen information
     * @param saveTransactionDTO The transaction data containing user information
     * @throws BusinessException If the order status update fails with error code 'E'
     */
    void slrHandleOrderStatusUpdate(FlrTransactionContextDTO contextDTO, SaveTransactionDTO saveTransactionDTO) {
        log.debug("Handling order status update for specimen: {}, order ID: {}",
                contextDTO.getLSpecimenNo(), contextDTO.getOrderId());

        try {
            if (contextDTO.getOrderId() != null) {
                String lStat = resultReleaseService.updateOrderStatus(contextDTO.getLSpecimenNo(),
                        contextDTO.getFacilityId(), contextDTO.getOrderTypeCode(), contextDTO.getOrderId(),
                        saveTransactionDTO.getUserId());

                log.debug("Order status update result for order {}: {}", contextDTO.getOrderId(), lStat);

                if (Variables.E.equals(lStat)) {
                    log.error("Order status update failed with error status for order: {}", contextDTO.getOrderId());
                    throw new BusinessException(ErrorCodes.ERROR_RL3244,
                            ErrorCodes.ERROR_RL3244 + "- " + resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, contextDTO.getLanguageId()));
                }

                log.info("Successfully updated order status for order: {}", contextDTO.getOrderId());
            } else {
                log.debug("No order ID provided, skipping order status update for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (BusinessException e) {
            log.error("Business exception during order status update for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during order status update for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to update order status", e);
        }
    }

    /**
     * Handles infection-related details processing including retrieving infection
     * information and incrementing the blood counter.
     *
     * @param contextDTO The context containing patient, specimen, and validation information
     */
    void slrHandleInfectionDetails(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling infection details for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            if (Variables.Y.equals(contextDTO.getNdPrintResultYn())) {
                log.debug("Retrieving infection details for specimen: {}", contextDTO.getLSpecimenNo());

                Map<String, Object> infectionDetails = resultReleaseService.getInfectionDetails(
                        contextDTO.getLPatientId(),
                        contextDTO.getLSpecimenNo(),
                        contextDTO.getFacilityId(),
                        String.valueOf(contextDTO.getValidationRequestDTO().getSpecimenRegisteredDate()),
                        null,
                        contextDTO.getValidationRequestDTO().getSourceCode(),
                        contextDTO.getValidationRequestDTO().getUserId(),
                       contextDTO.getWorkStationNo()
                );

                contextDTO.setVDate((Date) infectionDetails.get("vDate"));
                log.debug("Set infection date for specimen: {}", contextDTO.getLSpecimenNo());
            }

            int currentBloodCounter = contextDTO.getNdBloodCounter();
            contextDTO.setNdBloodCounter(currentBloodCounter + 1);
            log.debug("Incremented blood counter from {} to {} for specimen: {}",
                    currentBloodCounter, contextDTO.getNdBloodCounter(), contextDTO.getLSpecimenNo());
        } catch (Exception e) {
            log.error("Error handling infection details for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle infection details", e);
        }
    }

    /**
     * Handles barcode scanning logic by checking if barcode scanning is applicable
     * and processing the scanning setup if required.
     *
     * @param contextDTO The context containing facility and function information
     */
    void slrHandleBarcodeScanningLogic(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling barcode scanning logic for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            int pBarManRea = rlParamRepository.getBarcodeScanningApplicableCount();
            log.debug("Barcode scanning applicable count: {}", pBarManRea);

            if (pBarManRea > 0) {
                log.debug("Processing barcode scanning for specimen: {}", contextDTO.getLSpecimenNo());
                slrSetupEncounterAndPatientDetails(contextDTO);
                slrProcessBarcodeScanSetup(contextDTO);
                log.info("Successfully processed barcode scanning for specimen: {}", contextDTO.getLSpecimenNo());
            } else {
                log.debug("Barcode scanning not applicable for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (Exception e) {
            log.error("Error in barcode scanning logic for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle barcode scanning", e);
        }
    }

    /**
     * Sets up encounter and patient details for barcode scanning by retrieving
     * encounter ID, specialty code, and patient class information.
     *
     * @param contextDTO The context to populate with encounter and patient details
     */
    void slrSetupEncounterAndPatientDetails(FlrTransactionContextDTO contextDTO) {
        log.debug("Setting up encounter and patient details for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            String pEncounterId = resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(
                    contextDTO.getLPatientId(), contextDTO.getLSpecimenNo(), contextDTO.getFacilityId());

            log.debug("Retrieved encounter ID: {} for patient: {}", pEncounterId, contextDTO.getLPatientId());

            Object[] encounterAndFacility = prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility(
                    contextDTO.getLPatientId(), contextDTO.getEncounterId(), contextDTO.getFacilityId());

            if (encounterAndFacility != null && encounterAndFacility.length >= 2) {
                contextDTO.setLSpecialtyCode(encounterAndFacility[0] != null ? encounterAndFacility[0].toString() : null);
                contextDTO.setLPatientClass(encounterAndFacility[1] != null ? encounterAndFacility[1].toString() : null);

                log.debug("Set specialty code: {} and patient class: {} for patient: {}",
                        contextDTO.getLSpecialtyCode(), contextDTO.getLPatientClass(), contextDTO.getLPatientId());
            } else {
                log.warn("No encounter and facility data found for patient: {}, encounter: {}",
                        contextDTO.getLPatientId(), contextDTO.getEncounterId());
            }

            // Store pEncounterId in context for later use
            contextDTO.setPEncounterId(pEncounterId);
        } catch (Exception e) {
            log.error("Error setting up encounter and patient details for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to setup encounter and patient details", e);
        }
    }

    /**
     * Processes barcode scan setup by retrieving scan configuration settings
     * and saving barcode details based on the determined scan status.
     *
     * @param contextDTO The context containing function ID and patient class information
     */
    void slrProcessBarcodeScanSetup(FlrTransactionContextDTO contextDTO) {
        log.debug("Processing barcode scan setup for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Map<String, Object> checkBarScanSetup = resultReleaseService.rlCheckBarScanSetup(
                    contextDTO.getFunctionId(), contextDTO.getLPatientClass());

            String lAlertRequiredYn = (String) checkBarScanSetup.get("lAlertRequiredYn");
            String lRemarksRequiredYn = (String) checkBarScanSetup.get("lRemarksRequiredYn");
            String lScanRequiredYn = (String) checkBarScanSetup.get("lScanRequiredYn");

            log.debug("Barcode scan setup - Alert required: {}, Remarks required: {}, Scan required: {}",
                    lAlertRequiredYn, lRemarksRequiredYn, lScanRequiredYn);

            String pBarScanCheck = String.valueOf(Integer.parseInt(contextDTO.getLSpecimenNo()) - 1);
            String lEntry = pBarScanCheck.equals(Variables.DOLLAR) ? Variables.S : Variables.M;

            log.debug("Barcode scan check value: {}, entry type: {}", pBarScanCheck, lEntry);

            String globalIsOk = slrDetermineBarcodeGlobalStatus(pBarScanCheck, lScanRequiredYn);

            if (globalIsOk != null && globalIsOk.equals(Variables.Y)) {
                log.debug("Saving barcode details with OK status for specimen: {}", contextDTO.getLSpecimenNo());
                slrSaveBarcodeDetails(contextDTO, lEntry, null, null);
            } else if (pBarScanCheck.equals(Variables.DOLLAR)) {
                log.debug("Saving barcode details for dollar check for specimen: {}", contextDTO.getLSpecimenNo());
                slrSaveBarcodeDetails(contextDTO, lEntry, null, null);
            } else {
                log.debug("Skipping barcode details save for specimen: {}", contextDTO.getLSpecimenNo());
            }
        } catch (NumberFormatException e) {
            log.error("Invalid specimen number format for barcode scanning: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Invalid specimen number for barcode scanning", e);
        } catch (Exception e) {
            log.error("Error processing barcode scan setup for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to process barcode scan setup", e);
        }
    }

    /**
     * Determines the global status for barcode scanning based on the scan check value
     * and scan requirement settings.
     *
     * @param pBarScanCheck The barcode scan check value
     * @param lScanRequiredYn Flag indicating if scanning is required
     * @return The global status ('Y' if OK, null otherwise)
     */
    String slrDetermineBarcodeGlobalStatus(String pBarScanCheck, String lScanRequiredYn) {
        try {
            if (pBarScanCheck.equals(Variables.DOLLAR)) {
                log.debug("Barcode scan check is DOLLAR, returning null status");
                return null; // Will be handled separately
            }

            if (!lScanRequiredYn.equals(Variables.Y)) {
                log.debug("Scan not required, returning OK status");
                return Variables.Y;
            }

            log.debug("Scan required but conditions not met, returning null status");
            return null;
        } catch (Exception e) {
            log.error("Error determining barcode global status - pBarScanCheck: {}, lScanRequiredYn: {} - Error: {}",
                    pBarScanCheck, lScanRequiredYn, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Saves barcode scan details to the database by creating and persisting
     * a PrBarcodeScanDetails entity with all relevant information.
     *
     * @param contextDTO The context containing all barcode scan related information
     * @param lEntry The entry type for the barcode scan
     * @param globalResonCode The reason code (can be null)
     * @param globalRemarks The remarks (can be null)
     */
    void slrSaveBarcodeDetails(FlrTransactionContextDTO contextDTO, String lEntry, String globalResonCode, String globalRemarks) {
        log.debug("Saving barcode details for specimen: {}, entry type: {}", contextDTO.getLSpecimenNo(), lEntry);
        String pEncounterId;
        try {
            PrBarcodeScanDetails prBarcodeScanDetails = new PrBarcodeScanDetails();
            PrBarcodeScanDetailsId prBarcodeScanDetailsId = new PrBarcodeScanDetailsId();

            prBarcodeScanDetailsId.setOperatingFacilityId(contextDTO.getFacilityId());
            prBarcodeScanDetailsId.setModuleId(null);
            prBarcodeScanDetailsId.setFunctionId(contextDTO.getFunctionId());
            prBarcodeScanDetailsId.setSubFunctionId(null);
            prBarcodeScanDetailsId.setEntryType(lEntry);
            prBarcodeScanDetailsId.setEntryDateTime(new Date());

            prBarcodeScanDetails.setId(prBarcodeScanDetailsId);
            prBarcodeScanDetails.setPatientId(contextDTO.getLPatientId());
            prBarcodeScanDetails.setEncounterId(contextDTO.getPEncounterId());
            prBarcodeScanDetails.setSpecialityCode(contextDTO.getLSpecialtyCode());
            prBarcodeScanDetails.setPatientClass(contextDTO.getLPatientClass());
            prBarcodeScanDetails.setOrderId(contextDTO.getOrderId());
            prBarcodeScanDetails.setOrderLineNo(null);
            prBarcodeScanDetails.setItemCode(null);
            prBarcodeScanDetails.setBatchId(null);
            prBarcodeScanDetails.setUnitNo(null);
            prBarcodeScanDetails.setSpecimenNo(contextDTO.getLSpecimenNo());
            prBarcodeScanDetails.setReasonCode(globalResonCode);
            prBarcodeScanDetails.setReasonRemarks(globalRemarks);
            prBarcodeScanDetails.setAddedAtWsNo(contextDTO.getWorkStationNo());
            prBarcodeScanDetails.setAddedFacilityId(contextDTO.getFacilityId());
            prBarcodeScanDetails.setModifiedAtWsNo(contextDTO.getWorkStationNo());
            prBarcodeScanDetails.setModifiedFacilityId(contextDTO.getFacilityId());

            prBarcodeScanDetailsRepository.save(prBarcodeScanDetails);

            log.info("Successfully saved barcode scan details for specimen: {}, patient: {}",
                    contextDTO.getLSpecimenNo(), contextDTO.getLPatientId());
        } catch (Exception e) {
            log.error("Error saving barcode details for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to save barcode details", e);
        }
    }

    /**
     * Handles SMS notification processing by checking if SMS notifications
     * are enabled for the facility and inserting SMS interface records if required.
     *
     * @param saveTransactionDTO The transaction data for SMS notification processing
     */
    void slrHandleSmsNotification(SaveTransactionDTO saveTransactionDTO) {
        log.debug("Handling SMS notification processing");

        try {
            int pSmsNotiDepFaci = resultEntryRepository.countSmsNotifDepFaci();
            log.debug("SMS notification dependent facilities count: {}", pSmsNotiDepFaci);

            if (pSmsNotiDepFaci > 0) {
                log.debug("Processing SMS interface insertion");
                resultReleaseService.flrInsertSmsInterface(saveTransactionDTO);
                log.info("Successfully processed SMS notification");
            } else {
                log.debug("No SMS notification facilities found, skipping SMS processing");
            }
        } catch (Exception e) {
            log.error("Error handling SMS notification - Error: {}", e.getMessage(), e);
            // SMS notification is not critical, log error but continue processing
        }
    }

    /**
     * Handles report generation by checking report settings, generating documents
     * if required, setting button properties, and processing infection reports.
     *
     * @param contextDTO The context containing facility, section, and test information
     */
    void slrHhandleReportGeneration(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling report generation for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Map<String, String> rlReports = resultReleaseService.checkRlReports(RL_REPORTS_ENQUIRY);
            String lToPrintYn = rlReports.get("printYn");
            String lReportExecInd = rlReports.get("reportExeInd");

            log.debug("Report settings - Print: {}, Execution indicator: {}", lToPrintYn, lReportExecInd);

            if (Variables.RS.equals(lReportExecInd)) {
                log.debug("Generating report document for specimen: {}", contextDTO.getLSpecimenNo());

                Object generatedDocument = resultReleaseService.acceptProcNew(contextDTO.getFacilityId(), contextDTO.getSectionCode(),
                        contextDTO.getLSpecimenNo(), contextDTO.getValidationRequestDTO().getUserId(),
                        contextDTO.getWorkStationNo(), contextDTO.getTestCodes(), contextDTO.getLanguageId());

                contextDTO.getResult().put("generatedDocument", generatedDocument);
                log.info("Successfully generated report document for specimen: {}", contextDTO.getLSpecimenNo());
            }

            Object buttonProperties = resultReleaseService.enableDisableButtons("E", contextDTO.getFunctionId());
            contextDTO.getResult().put("buttonProperties", buttonProperties);
            log.debug("Set button properties for function: {}", contextDTO.getFunctionId());

            // Handle infection print if needed
            String vInfectionPrintYn = Variables.N; // This was set but never used meaningfully in original
            if (vInfectionPrintYn.equals(Variables.Y)) {
                resultReleaseService.acceptProcInfeec(contextDTO.getVDate(),contextDTO.getFacilityId(),contextDTO.getSectionCode(),contextDTO.getLSpecimenNo(),contextDTO.getUserId(),contextDTO.getLanguageId());
                log.info("Processed infection report for specimen: {}", contextDTO.getLSpecimenNo());
            }
            contextDTO.setPBillErrorYn(Variables.N);
            String characteristic = resultReleaseServiceImpl.applicationCharacteristic(contextDTO.getCallingFunction());
            Set<String> allowedForms = AllowedForm.getAllFormNames();

            if (characteristic != null && allowedForms.contains(characteristic.toUpperCase())) {
                //DO_KEY('EXIT_FORM');

            }
            else {
                resultReleaseService.processSpecimenLockDetails(contextDTO.getFacilityId(), contextDTO.getLSpecimenNo(),
                        contextDTO.getLPatientId(), contextDTO.getSectionCode(), contextDTO.getFunctionId(),
                        contextDTO.getValidationRequestDTO().getUserId(), contextDTO.getWorkStationNo(),
                        contextDTO.getWorkStationNo(), contextDTO.getFacilityId(), contextDTO.getWorkStationNo(),
                        contextDTO.getFacilityId(), Variables.D);
                slrPatHaadDetails(contextDTO);
            }
        } catch (Exception e) {
            log.error("Error handling report generation for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle report generation", e);
        }
    }

    /**
     * Retrieves HAAD-related patient details and checks image button setup
     * for the given patient and specimen based on HAAD color indicator.
     *
     * <p>If the HAAD color flag is set to "Y", it triggers services to:
     * <ul>
     *   <li>Fetch patient HAAD details</li>
     *   <li>Verify setup for viewing image button</li>
     * </ul>
     *
     * @param contextDTO the transaction context containing patient, specimen, and facility details
     */
    void slrPatHaadDetails(FlrTransactionContextDTO contextDTO) {
        try {
            if ("Y".equals(contextDTO.getPHaadColor())) {
                holdAndSaveServiceimpl.getPatHaadDetails(
                        contextDTO.getLPatientId(),
                        contextDTO.getFacilityId(),
                        contextDTO.getEpisodeType()
                );
                levelOneReviewServiceImpl.getCheckSetupForViewImgBut(
                        contextDTO.getSectionCode(),
                        contextDTO.getLSpecimenNo(),
                        contextDTO.getFacilityId()
                );
            }
        } catch (Exception e) {
            System.err.println("Error in slrPatHaadDetails: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handles Turn Around Time (TAT) monitoring and specimen locking by setting
     * button properties, checking for near-exceeded TAT, and processing specimen lock details.
     *
     * @param contextDTO The context containing facility, specimen, and function information
     */
    void slrHandleTatAndLocking(FlrTransactionContextDTO contextDTO) {
        log.debug("Handling TAT and locking for specimen: {}", contextDTO.getLSpecimenNo());

        try {
            Object buttonProperties = resultReleaseService.enableDisableButtons(Variables.RD, contextDTO.getFunctionId());
            contextDTO.getResult().put("buttonProperties", buttonProperties);
            log.debug("Set RD button properties for function: {}", contextDTO.getFunctionId());

            int pNearCrossedTat = resultEntryRepository.countByFunctionalId();
            log.debug("Near crossed TAT count: {}", pNearCrossedTat);

            if (pNearCrossedTat > 0) {
                log.debug("Processing near exceed TAT for section: {}", contextDTO.getSectionCode());
                levelTwoReviewServiceImpl.getRlNearExceedTat(contextDTO.getSectionCode());
                log.info("Processed near exceed TAT for section: {}", contextDTO.getSectionCode());
            } else {
                Object itemProperty = resultReleaseService.setItemProperty("VISIBLE", "PB_NEAR_CROSS_TAT_COUNT", "PROPERTY_FALSE");
                contextDTO.getResult().put("itemProperty", itemProperty);
                log.debug("Set TAT count visibility to false");
            }
            levelOneReviewServiceImpl.getSLRModifiedIndicator(contextDTO.getLSpecimenNo(), contextDTO.getFacilityId());

            if (contextDTO.getLSpecimenNo() != null) {
                if ("Y".equals(contextDTO.getPHideDonarDtls())) {
                    levelOneReviewServiceImpl.getHideDonorDetails(contextDTO.getNdDonarSpecimenYN());

                    // PL/SQL: if ND_DONOR_SPECIMEN_YN = 'N' then DISP_PREV_RESULT
                    if ("N".equals(contextDTO.getNdDonarSpecimenYN())) {
                        resultEntryService.displayPrevResult(contextDTO.getLSpecimenNo());
                    }
                } else {
                    resultEntryService.displayPrevResult(contextDTO.getLSpecimenNo());
                }
                contextDTO.setNdSpecimenCount(0);
                levelOneReviewServiceImpl.countPendingSpecimen(contextDTO.getWorkGroupCode(),contextDTO.getAssignTo(), Long.valueOf(contextDTO.getLSpecimenNo()),contextDTO.getFacilityId(),contextDTO.getSectionCode(),
                        contextDTO.getLPatientId(), contextDTO.getCategoryDetailsViewDTO().getCategoryCode(),contextDTO.getCategoryDetailsViewDTO().getCategoryYear(),contextDTO.getCategoryDetailsViewDTO().getCategoryNumber());

            } else {
                log.debug("Specimen number is null. Processing fallback logic.");


                resultReleaseService.processSpecimenLockDetails(
                        contextDTO.getFacilityId(),
                        contextDTO.getLSpecimenNo(),
                        contextDTO.getLPatientId(),
                        contextDTO.getSectionCode(),
                        contextDTO.getFunctionId(),
                        contextDTO.getValidationRequestDTO().getUserId(),
                        contextDTO.getWorkStationNo(),
                        contextDTO.getWorkStationNo(),
                        contextDTO.getFacilityId(),
                        contextDTO.getWorkStationNo(),
                        contextDTO.getFacilityId(),
                        Variables.D
                );

            }

            log.info("Successfully processed TAT and locking for specimen: {}", contextDTO.getLSpecimenNo());
        } catch (Exception e) {
            log.error("Error handling TAT and locking for specimen: {} - Error: {}",
                    contextDTO.getLSpecimenNo(), e.getMessage(), e);
            throw new RuntimeException("Failed to handle TAT and locking", e);
        }
    }

    void setMdroYn (InvestigationResultDTO investigationResultDTO, String sectionCode, String specimenNo, RlTestResult rlTestResult, String languageId){
        List<ListOfResultCommentsDTO> getListOfResultComments =  resultEntryService.getListOfResultComments(sectionCode, investigationResultDTO.getTestCode(),languageId, null, specimenNo);
        List<String> commentCodes = Stream.of(
                        investigationResultDTO.getResultCommentCode1(),
                        investigationResultDTO.getResultCommentCode2(),
                        investigationResultDTO.getResultCommentCode3(),
                        investigationResultDTO.getResultCommentCode4()
                ).filter(Objects::nonNull)
                .toList();

        boolean isYFlagPresent = false;
        if(getListOfResultComments != null && !getListOfResultComments.isEmpty()) {
            Map<String, String> listOfResultComments  = getListOfResultComments.stream().collect(Collectors.toMap(ListOfResultCommentsDTO::getCode, ListOfResultCommentsDTO::getMdroYn));
            for(String comment : commentCodes) {
                String mdroYnFlag = listOfResultComments.getOrDefault(comment, Variables.N);
                if(Variables.Y.equals(mdroYnFlag)) {
                    isYFlagPresent = true;
                    break;
                }
            }
        }
        rlTestResult.setMdroYn(isYFlagPresent ? Variables.Y : Variables.N);
    }

}
