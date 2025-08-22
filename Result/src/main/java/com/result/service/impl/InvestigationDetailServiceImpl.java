package com.result.service.impl;

import com.emlis.common.dto.BloodTestDTO;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.CaExtIntParam;
import com.result.model.RlRequestHeader;
import com.result.repository.*;
import com.result.service.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.BinaryOperator;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvestigationDetailServiceImpl implements InvestigationDetailService {

    @PersistenceContext
    private EntityManager entityManager;

    private final TestCodeRepository testCodeRepository;
    private final SmSiteParamRepository smSiteParamRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final RlRequestDetailsRepository rlRequestDetailsRepository;
    private final CaEncntrNoteRepository caEncntrNoteRepository;
    private final RlOleResultTextRepository rlOleResultTextRepository;
    private final AllowableCommentCodeRepository allowableCommentCodeRepository;
    private final RlReferredSpecimensRepository rlReferredSpecimensRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final OrderCatalogRepository orderCatalogRepository;
    private final BlAmReferralRepository blAmReferralRepository;
    private final ResultReleaseService resultReleaseService;
    private final RlResultTextRepository rlResultTextRepository;
    private final ResultEntryRepository resultEntryRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RecordGroupRedisService recordGroupRedisService;
    private final JdbcTemplate jdbcTemplate;
    private final BTCheckForBloodGroupRepository bloodGroupRepository;
    private final BtCheckForRehsusRepository btCheckForRehsusRepository;
    private final RbcPhenotypeRepository rbcPhenotypeRepository;
    private final ApiEndpoints apiEndpoints;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final HelperService helperService;
    private final CaExtIntParamRepository caExtIntParamRepository;
    private final SmApplUserRepository smApplUserRepository;

    @Autowired
    @Lazy
    private ResultEntryService resultEntryService;

    private final  ValidationAndReflexTests validationAndReflexTests;
    private final RlParamRepository rlParamRepository;
    private final SpecimenListService specimenListService;
    private final SmFunctionControlRepository smFunctionControlRepository;
    private final ResultEntrySpecimenScan resultEntrySpecimenScan;
    private final RlTestCodeRepository rlTestCodeRepository;
    private static String ndCriticalReviewYn; /* This variable may use in other procedure */

    /**
     * Procedure : ADD_ZERO_AFTER_RESULT
     * Appends trailing zeros to a numeric string to match the specified number of decimal places.
     * If the input string already contains a decimal point, it ensures that the number
     * of digits after the decimal point matches {@code vNoOfDecimals} by adding zeros if necessary.
     * If the input does not contain a decimal point and {@code vNoOfDecimals} is greater than zero,
     * a decimal point followed by zeros is appended.
     *
     * @param rRslt         The numeric string to be formatted.
     * @param vNoOfDecimals The number of decimal places to ensure in the result.
     * @return A string representation of the number with exactly {@code vNoOfDecimals} decimal places.
     */
    public String addZeroAfterResult(String rRslt, Integer vNoOfDecimals) {
        log.info("addZeroAfterResult called with rRslt='{}', vNoOfDecimals={}", rRslt, vNoOfDecimals);
        Integer lDecimalPosition = null;
        StringBuilder vResultBuilder = new StringBuilder(rRslt != null ? rRslt : "");
        String sql = getDecimalInfoQuery();
        log.debug("Executing decimal info SQL query: {}", sql);
        Object[] result = (Object[]) entityManager.createNativeQuery(sql)
                .setParameter("rRslt", rRslt)
                .getSingleResult();
        log.debug("Query result: {}", (Object) result);
        Integer lExistDecimals = result.length > 2 && result[1] != null ? Integer.parseInt(result[1].toString()) : null;
        Integer lInstDecimals = result.length > 2 && result[2] != null ? Integer.parseInt(result[2].toString()) : null;
        if (lInstDecimals != null && lInstDecimals == 0) {
            lExistDecimals = 0;
        }
        lDecimalPosition = lExistDecimals;
        if (lExistDecimals != null) {
            for (int i = lExistDecimals; i < vNoOfDecimals - 1; i++) {
                if (lDecimalPosition == 0) {
                    vResultBuilder.append(".");
                }
                vResultBuilder.append("0");
                lDecimalPosition++;
            }
        }
        String vResult = vResultBuilder.toString();
        log.debug("Final result before length check: '{}'", vResult);
        if (vResult.length() > 10) {
            rRslt = vResult.substring(0, 10);
        } else {
            rRslt = vResult;
        }
        log.info("Returning result: '{}'", rRslt);
        return rRslt;
    }

    /**
     * Constructs a SQL query that extracts decimal-related information from a numeric string.
     * The query uses Oracle SQL functions to return:
     * The query is parameterized using a named bind variable {@code :rRslt}.
     *
     * @return A SQL query string that can be used to analyze the decimal structure of a numeric input.
     */
    private String getDecimalInfoQuery() {
        return "SELECT TO_NUMBER(:rRslt) - FLOOR(TO_NUMBER(:rRslt)), " +
                "LENGTH(SUBSTR(:rRslt, INSTR(:rRslt, '.') + 1)), " +
                "INSTR(:rRslt, '.') " +
                "FROM DUAL";
    }

    /**
     * Procedure : CHECK_NUM_RESULT_CHANGED_YN
     * Determines whether the numeric result in the provided {@link DetailBlockDTO} has changed.
     * This method analyzes the numeric result contained within the {@code detailBlk} object and
     * compares it against a reference or previous value (implementation-dependent) to assess
     * whether a change has occurred.
     *
     * @param detailBlk The {@code DetailBlockDTO} object containing the numeric result to be checked.
     * @return A {@code String} indicating whether the result has changed ("Y" for Yes, "N" for No).
     */
    public String checkNumResultChangedYn(DetailBlockDTO detailBlk, String vNumResultChangedYn) {
        BinaryOperator<String> nvl = (value, defaultValue) -> value == null ? defaultValue : value;
        if (!nvl.apply(detailBlk.getNumericPrefix(), "+").equals(nvl.apply(detailBlk.getNumericPrefix0(), "+")) ||
                !nvl.apply(detailBlk.getNumericResult(), "!!!!!").equals(nvl.apply(detailBlk.getNumericResult0(), "!!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode1(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode10(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode2(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode20(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode3(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode30(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode4(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode40(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc1(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc10(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc2(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc20(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc3(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc30(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc4(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc40(), "!!!!"))) {
            vNumResultChangedYn = YesOrNoValue.YES.getValue();
        } else {
            vNumResultChangedYn = YesOrNoValue.NO.getValue();
        }
        log.info("Numeric result changed flag: {}", vNumResultChangedYn);
        return vNumResultChangedYn;
    }

    /**
     * Retrieves the details of a test based on the provided test code.
     * This method queries the {@code testCodeRepository} to fetch a {@link TestCode}
     * entity that matches the given test code.
     *
     * @param testCode The unique identifier of the test for which details are to be retrieved.
     * @return The {@link TestCode} object containing details of the specified test code,
     * or {@code null} if no match is found.
     */
    private TestCode fetchTestCodeDetails(String testCode) throws DataAccessException {
        return testCodeRepository.findByTestCode(testCode);
    }

    /**
     * Procedure : get_zero_prefix_for_range
     * Formats the provided low and high range values by applying leading zeros and adjusting
     * the number of decimal places based on the test code's configuration.
     * This method retrieves the number of decimals from the associated {@link TestCode} using the
     * provided {@code testCode}. It then processes {@code lowValue} and {@code highValue} by
     * applying leading zeros and appending decimal places as required. The results are returned
     * in a map with keys {@code "lowValue"} and {@code "highValue"}.
     *
     * @param lowValue  The lower bound of the range as a string (may be null).
     * @param highValue The upper bound of the range as a string (may be null).
     * @param testCode  The test code used to determine the required number of decimal places.
     * @return A map containing the formatted {@code "lowValue"} and {@code "highValue"} strings,
     * with applied leading zeros and appropriate decimal precision.
     */
    public Map<String, Object> getZeroPrefixForRange(String lowValue, String highValue, String testCode) {
        log.info("Fetching zero-prefixed range for testCode: {}", testCode);
        String lowValueResult = null;
        String highValueResult = null;
        TestCode testCodeDetails = fetchTestCodeDetails(testCode);
        Integer numberOfDecimals = testCodeDetails.getNoOfDecimals();
        log.debug("Test code details fetched. No. of decimals: {}", numberOfDecimals);
        Map<String, Object> ageRangeDetails = new HashMap<>();
        if (lowValue != null) {
            lowValueResult = getLeadingZeros(lowValue);
            lowValueResult = addZeroAfterResult(lowValueResult, numberOfDecimals);
        }
        if (highValue != null) {
            highValueResult = getLeadingZeros(highValue);
            highValueResult = addZeroAfterResult(highValueResult, numberOfDecimals);

        }
        ageRangeDetails.put("lowValue", lowValueResult);
        ageRangeDetails.put("highValue", highValueResult);
        log.info("Returning age range details: {}", ageRangeDetails);
        return ageRangeDetails;
    }

    /**
     * Procedure : GET_LEADING_ZEROS
     * Formats a numeric string by ensuring it has a leading zero before the decimal point
     * when the number is less than one, and handles positive and negative values accordingly.
     * If the numeric value is positive and less than 1, a leading zero is prefixed (e.g., "0.123").
     * If it's negative and less than -1, it is formatted as "-0.xxx". For values greater than or
     * equal to 1, or less than or equal to -1, the original value is preserved (up to 9 or 8 characters,
     * depending on the sign). If the parsed numeric value is zero or less, the method returns "0".
     *
     * @param finalResult The input numeric value as a string.
     * @return A formatted string with a leading zero if applicable, or "0" for zero and invalid inputs.
     */
    @Override
    public String getLeadingZeros(String finalResult) {
        log.info("Processing leading zeros for finalResult: {}", finalResult);
        double finalResultDouble = Double.parseDouble(finalResult);
        double vFloor = Math.floor(finalResultDouble);
        String vResult = String.valueOf(Math.abs(finalResultDouble));
        if (finalResultDouble > 0) {
            if (vFloor == 0) {
                vResult = vResult.substring(0, Math.min(9, vResult.length()));
                finalResult = "0" + vResult;
                log.debug("Final result after adding leading zeros (positive): {}", finalResult);
            } else if (vFloor < 0 && finalResultDouble < 1) {
                vResult = vResult.substring(0, Math.min(8, vResult.length()));
                finalResult = "-0" + vResult;
                log.debug("Final result after adding leading zeros (negative, less than 1): {}", finalResult);
                if (Double.parseDouble(vResult) == 0) {
                    finalResult = "0";
                }
            }
        } else {
            finalResult = "0";
            log.debug("Final result is zero: {}", finalResult);
        }
        log.info("Returning finalResult with leading zeros: {}", finalResult);
        return finalResult;
    }

    /**
     * Procedure : CRITICAL_REVIEW
     * Evaluates whether a numeric test result falls within a critical range and updates the review status accordingly.
     * This method checks if the given numeric result (with an optional prefix like "-" or "&lt;") falls outside the
     * critical value bounds defined in the corresponding {@link TestCode} configuration. If the result is deemed
     * critical based on the thresholds and flags, a review indicator is set, and warning messages are populated
     * in a {@link DetailBlockCommentDescDTO} object.
     *
     * @param vFlag         A flag indicating the result context, typically "R" for reportable results.
     * @param testCode      The code of the test to be evaluated for critical value thresholds.
     * @param numericResult The numeric result of the test (nullable).
     * @param numericPrefix An optional prefix indicating result modifiers (e.g., "-", "&lt;").
     */
    public void criticalReview(String vFlag, String testCode, Integer numericResult, String numericPrefix) {
        log.info("Entering criticalReview with vFlag: {}, testCode: {}, numericResult: {}, numericPrefix: {}", vFlag, testCode, numericResult, numericPrefix);
        TestCode testCodeDetails = fetchTestCodeDetails(testCode);
        String ndCriticalValueYn = testCodeDetails.getCriticalRange();
        Long lowValueCritical = testCodeDetails.getLowValueCritical();
        Long highValueCritical = testCodeDetails.getHighValueCritical();
        log.debug("TestCode details fetched: criticalRange: {}, lowValueCritical: {}, highValueCritical: {}", ndCriticalValueYn, lowValueCritical, highValueCritical);
        DetailBlockCommentDescDTO blockCommentDescDTO = new DetailBlockCommentDescDTO();
        int lNumericResult;
        if (numericResult != null) {
            if ("-".equals(numericPrefix)) {
                lNumericResult = numericResult * -1;
                log.debug("Numeric result is negative, adjusting to: {}", lNumericResult);
            } else {
                lNumericResult = numericResult;
                log.debug("Numeric result is positive, using as is: {}", lNumericResult);
            }
            processLowValueAndHighValue(vFlag, numericPrefix, ndCriticalValueYn, lowValueCritical, highValueCritical, lNumericResult, blockCommentDescDTO);
        }
    }

    /**
     * Processes the low and high critical value ranges based on the provided parameters and updates the block comment description accordingly.
     * This method checks whether the critical value range is active, and depending on the result flag, numeric result,
     * and critical value thresholds, it sets the appropriate comment in the {@link DetailBlockCommentDescDTO}. The method
     * ensures that critical and normal result values are handled based on the provided flags and numeric values.
     *
     * @param vFlag               The result flag (e.g., "R" for reportable results) used to evaluate whether to process the critical range.
     * @param numericPrefix       A prefix for the numeric result (e.g., "-" or "<") that may alter the comparison logic.
     * @param ndCriticalValueYn   The indicator specifying if the critical value check is enabled ("Y" means enabled).
     * @param lowValueCritical    The lower bound for critical value check.
     * @param highValueCritical   The upper bound for critical value check.
     * @param lNumericResult      The numeric result to evaluate against the critical value range.
     * @param blockCommentDescDTO The {@link DetailBlockCommentDescDTO} object to be updated with comments based on the critical value check.
     */
    private void processLowValueAndHighValue(String vFlag, String numericPrefix, String ndCriticalValueYn, Long lowValueCritical, Long highValueCritical, int lNumericResult, DetailBlockCommentDescDTO blockCommentDescDTO) {
        log.info("Entering processLowValueAndHighValue with vFlag: {}, numericPrefix: {}, ndCriticalValueYn: {}, lowValueCritical: {}, highValueCritical: {}, lNumericResult: {}",
                vFlag, numericPrefix, ndCriticalValueYn, lowValueCritical, highValueCritical, lNumericResult);
        if (Variables.Y.equals(ndCriticalValueYn) && lowValueCritical != null && highValueCritical != null && Variables.R.equals(vFlag)) {
            if (lNumericResult == lowValueCritical && "<".equals(numericPrefix)) {
                ndCriticalReviewYn = YesOrNoValue.YES.getValue();
            } else if (lNumericResult < lowValueCritical) {
                ndCriticalReviewYn = YesOrNoValue.YES.getValue();
            } else if (lNumericResult == highValueCritical && "<".equals(numericPrefix)) {
                ndCriticalReviewYn = YesOrNoValue.YES.getValue();
            } else if (lNumericResult > highValueCritical) {
                ndCriticalReviewYn = YesOrNoValue.YES.getValue();
            } else {
                ndCriticalReviewYn = YesOrNoValue.NO.getValue();
            }
            blockCommentDescDTO.setDetailBlkResultCommentDes2("****************************************");
            blockCommentDescDTO.setDetailBlkResultCommentDes3("****   !!!   CRITICAL VALUE   !!!   ****");
            blockCommentDescDTO.setDetailBlkResultCommentDes4("****************************************");
            log.debug("Block comment set for critical value.");
        }
    }

    /**
     * Procedure : CALL_CA_NOTE_WEB
     * Invokes the update of test notes based on the operation mode.
     * If the provided mode is not equal to "P" (presumably indicating a passive or print-only mode),
     * this method triggers the update of test notes by calling {@code rlUpdTestNote} with the provided identifiers.
     *
     * @param lMode               The operation mode; if not "P", test notes will be updated.
     * @param operatingFacilityId The identifier of the facility where the operation is performed.
     * @param patientId           The unique identifier of the patient.
     * @param specimenNo          The specimen number associated with the test.
     * @param testCode            The code of the test for which notes should be updated.
     */
    @Override
    public String callCaNoteWeb(String lMode, String operatingFacilityId, String patientId, String specimenNo, String testCode, String userId, String languageId, String wsNo) {
        String varUrl = null;
        if (!Variables.P.equals(lMode)) {
            varUrl = rlGetUrlCaNoteWs(Variables.R, operatingFacilityId, patientId, specimenNo, testCode, userId, languageId, wsNo);
            rlUpdTestNote(operatingFacilityId, patientId, specimenNo, testCode);
        }
        return varUrl;
    }

    /**
     * Procedure : RL_HTML_RESULT_TEXT.RL_UPD_TEST_NOTE
     * Updates the result note for a specific test by retrieving compressed note content based on system configuration.
     * <p>
     * This method fetches required context such as customer ID, ordering facility ID, and test line number using
     * various repository calls. Based on the customer ID, it chooses the appropriate query to fetch compressed
     * note content from the {@code caEncntrNoteRepository}. The retrieved note content is then used to update
     * the result text in the {@code rlOleResultTextRepository}.
     * </p>
     *
     * @param operatingFacilityId The facility ID where the test was performed.
     * @param patientId           The ID of the patient associated with the test.
     * @param specimenNo          The specimen number corresponding to the test.
     * @param testCode            The code identifying the specific test.
     * @throws DataAccessException If an error occurs during database access.
     */
    void rlUpdTestNote(String operatingFacilityId, String patientId, String specimenNo, String testCode) throws DataAccessException {
        log.info("Entering rlUpdTestNote method with operatingFacilityId: {}, patientId: {}, specimenNo: {}, testCode: {}",
                operatingFacilityId, patientId, specimenNo, testCode);
        String lCustomerId = smSiteParamRepository.findCustomerId() != null ? smSiteParamRepository.findCustomerId() : null;
        String lOrdFacilityId = rlRequestHeaderRepository.findOrdFacilityId(specimenNo, operatingFacilityId) != null ? rlRequestHeaderRepository.findOrdFacilityId(specimenNo, operatingFacilityId) : null;
        Integer lLineNo = rlRequestDetailsRepository.findLineNo(patientId, specimenNo, testCode, operatingFacilityId) != null ? rlRequestDetailsRepository.findLineNo(patientId, specimenNo, testCode, operatingFacilityId) : 1;
        CompressNoteDto compressNoteContent = new CompressNoteDto();
        if (Variables.MOD.equals(lCustomerId)) {
            log.debug("Customer ID is MOD, fetching compress note content with MOD logic.");
            compressNoteContent = caEncntrNoteRepository.findCompressNoteContent(operatingFacilityId, lOrdFacilityId, specimenNo, testCode, lLineNo);
        } else {
            log.debug("Customer ID is not MOD, fetching compress note content with non-MOD logic.");
            compressNoteContent = caEncntrNoteRepository.findCompressNoteContentIgnoreError(lOrdFacilityId, specimenNo, testCode, lLineNo);
        }
        if(compressNoteContent == null) {
            compressNoteContent = new CompressNoteDto();
        }
        String lHistDataCompressYn = compressNoteContent.getCompressNoteContentYn();
        String lHistDataCompress = compressNoteContent.getCompressNoteContent() != null ? Arrays.toString(compressNoteContent.getCompressNoteContent()) : null;
        log.debug("Fetched lHistDataCompressYn: {}, lHistDataCompress: {}", lHistDataCompressYn, lHistDataCompress);
        rlOleResultTextRepository.updateResultText(lHistDataCompressYn, lHistDataCompress, operatingFacilityId, patientId, specimenNo, testCode);
        log.info("Exiting rlUpdTestNote method.");
    }

    //PROCEDURE used rl_get_url_ca_note_ws
    private String rlGetUrlCaNoteWs(String pViewType, String operatingFacilityId, String patientId,
                                    String specimenNo, String testCode, String userId,
                                    String languageId, String wsNo) {
        String varUrl;
        String lLimitFunction = null;
        String lEncounterId = null;
        String lOrdFacilityId = null;
        String vAccessionNum;
        String vNoteType;
        String appServerURL;
        String patHistFuncURL;
        String lUserPassword;
        String pRespId = "RL_MANAGER";
        String vBrowser = null;
        String lCustomerId = smSiteParamRepository.findCustomerId();
        if (Variables.E.equals(pViewType)) {
            lLimitFunction = "CLINICAL_NOTES";
        } else if (Variables.V.equals(pViewType)) {
            lLimitFunction = "PHYSICIAN_NOTES";
        }
        Optional<RlRequestHeader> rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(helperService.parseLongSafe(specimenNo,0L), operatingFacilityId);
        if(rlRequestHeader.isPresent()) {
            RlRequestHeader header = rlRequestHeader.get();
            lEncounterId = header.getEncounterId() == null ? null : String.valueOf(header.getEncounterId());
            lOrdFacilityId = header.getOrderedFacilityId() == null ? null : header.getOrderedFacilityId();
        }

        Integer lLineNo = Optional.ofNullable(
                        rlRequestDetailsRepository.findLineNo(patientId, specimenNo, testCode, lOrdFacilityId))
                .orElse(1);
        String contrModAccession;
        if ("MOD".equals(lCustomerId)) {
            contrModAccession = operatingFacilityId + lOrdFacilityId + specimenNo + testCode + lLineNo;
            vAccessionNum = caEncntrNoteRepository.findAccessionNumber(lOrdFacilityId, contrModAccession);
        } else {
            contrModAccession = lOrdFacilityId + specimenNo + testCode + lLineNo;
            vAccessionNum = caEncntrNoteRepository.findAccessionNumberWithRowNum(lOrdFacilityId, contrModAccession);
        }
        vNoteType = rlTestCodeRepository.findNoteTypeByTestCode(testCode);
        Optional<CaExtIntParam> caObj = caExtIntParamRepository.findByFacilityId(lOrdFacilityId);
        if (caObj.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND.value() + "",
                    "FacilityId " + lOrdFacilityId + " not found");
        }
        appServerURL = caObj.get().getAppServerUrl();
        patHistFuncURL = caObj.get().getPatHistFuncUrl();
        lUserPassword = smApplUserRepository.findUserPassword(userId);
        if (wsNo != null) {
            vBrowser = getAppPrintBrowser(wsNo);
        }
        if (vBrowser == null) {
            vBrowser = "iexplore";
        }
        String baseUrl = "MOD".equals(lCustomerId)
                ? vBrowser + " " + appServerURL + patHistFuncURL
                : appServerURL + patHistFuncURL;

        varUrl = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("p_login_user", userId)
                .queryParam("p_user_password", lUserPassword)
                .queryParam("p_resp_id", pRespId)
                .queryParam("mode", "R")
                .queryParam("p_patient_id", patientId)
                .queryParam("p_facility_id", lOrdFacilityId)
                .queryParam("p_encounter_id", lEncounterId)
                .queryParam("limit_function_id", lLimitFunction)
                .queryParam("note_type", vNoteType)
                .queryParam("contr_mod_accession_num", contrModAccession)
                .queryParam("function_id", "SPCL_NOTE")
                .queryParam("accession_number", vAccessionNum)
                .queryParam("locale", languageId)
                .toUriString();
        return varUrl;
    }

    public String getAppPrintBrowser(String wsNo) {
        String procedureCall = "{ call APPPRINT.get_browser(?,?,?) }";
        try {
            return jdbcTemplate.execute(connection -> {
                CallableStatement callableStatement = connection.prepareCall(procedureCall);
                // Set IN parameters
                callableStatement.setString(1, wsNo);

                // Register OUT parameters
                callableStatement.registerOutParameter(2, Types.VARCHAR);
                callableStatement.registerOutParameter(3, Types.VARCHAR);

                return callableStatement;
            }, (CallableStatement callableStatement) -> {
                try {
                    callableStatement.execute();
                    // Handle OUT parameters
                    String browser = callableStatement.getString(2);
                    String errorMsg = callableStatement.getString(3);

                    // Check for errors
                    if (errorMsg != null && !errorMsg.isEmpty()) {
                        throw new BusinessException("Error: " , errorMsg);
                    }

                    return browser;
                } catch (SQLException e) {
                    throw new BusinessException("SQL Exception: " , e.getMessage());
                }
            });
        } catch (Exception e) {
            throw new BusinessException("Database operation failed: " , e.getMessage());
        }
    }

    /**
     * Procedure : RESULT_COMMENT_CRITICAL_CHECK
     * Determines whether a result comment code for a given test is considered critical.
     * <p>
     * This method queries the {@code allowableCommentCodeRepository} to check if the provided
     * result comment code is marked as requiring notification (i.e., critical). Based on the
     * {@code notifyYn} value retrieved, it returns a corresponding indicator string.
     * </p>
     *
     * @param testCode           The code of the test for which the result comment is being checked.
     * @param pResultCommentCode The result comment code to evaluate.
     * @return {@code "CRITICAL_RANGE_YN_VA"} if the comment is marked for notification (i.e., critical),
     * otherwise {@code "NORMAL_VA"}.
     */
    public String resultCommentCriticalCheck(String testCode, String pResultCommentCode) throws DataAccessException {
        String notifyYn=null;
        notifyYn = allowableCommentCodeRepository.findNotifyYnOrDefault(testCode, pResultCommentCode);
        if(notifyYn==null)
        {
            return null;
        }
        return Variables.Y.equals(notifyYn) ? Variables.CRITICAL_RANGE_YN_VA : Variables.NORMAL_VA;


    }

    /**
     * Procedure : SET_REFERREL_ATTR
     * Sets a referral attribute based on the count of referred specimens for a specific test.
     * <p>
     * This method checks whether any referred specimens exist for the provided parameters (specimen number,
     * operating facility ID, patient ID, and test code) by querying the {@code rlReferredSpecimensRepository}.
     * If the count of referred specimens is greater than zero, it returns a string indicating the specimen is referred;
     * otherwise, it returns {@code null}.
     * </p>
     *
     * @param specimenNo          The specimen number associated with the test.
     * @param operatingFacilityId The ID of the operating facility.
     * @param patientId           The patient ID associated with the test.
     * @param testCode            The test code for which the referral attribute is being set.
     * @return {@code "REFERREDOUT_VA"} if referred specimens are found; otherwise, {@code null}.
     */
    public String setReferrelAttr(String specimenNo, String operatingFacilityId, String patientId, String testCode) throws DataAccessException {
        int vCount = rlReferredSpecimensRepository.countReferredSpecimensWhenDateIsNotNull(operatingFacilityId, specimenNo, patientId, testCode);
        return vCount > 0 ? Variables.REFERREDOUT_VA : null;
    }

    /**
     * Procedure : GET_PROITITY_STAT_TIME
     * Retrieves the priority status time for a given specimen and related parameters.
     * <p>
     * This method fetches the priority status time based on the provided specimen number,
     * facility ID, patient ID, section code, and urgent indicator. The logic for determining
     * the priority status time is not detailed here, but it's assumed to be implemented within
     * the method's body or external service.
     * </p>
     *
     * @param specimenNo      The specimen number associated with the test.
     * @param facilityId      The ID of the facility where the test is being performed.
     * @param patientId       The unique ID of the patient.
     * @param sectionCode     The code representing the section or category of the test.
     * @param urgentIndicator The indicator that marks the test as urgent, if applicable.
     */
    public void getProitityStatTime(String specimenNo, String facilityId, String patientId, String sectionCode, String urgentIndicator) throws DataAccessException {
        log.info("Entering getProitityStatTime method with specimenNo: {}, facilityId: {}, patientId: {}, sectionCode: {}, urgentIndicator: {}",
                specimenNo, facilityId, patientId, sectionCode, urgentIndicator);
        int vStatWtaTime = 0;
        int vUrgeWtaTime = 0;
        int vRoutWtaTime = 0;
        int vStatTaTime = 0;
        int vUrgeTaTime = 0;
        int vRoutTaTime = 0;
        Integer vStatWtaTime1;
        String vStatWtaType1;
        int vUrgeWtaTime1 = 0;
        String vUrgeWtaType1;
        Integer vRoutWtaTime1;
        String vRoutWtaType1;
        Integer vStatTaTime1;
        String vStatTaType1;
        Integer vUrgeTaTime1;
        String vUrgeTaType1;
        Integer vRoutTaTime1;
        String vRoutTaType1;
        int vTatPinkFlag = 0;
        int vTatYellowFlag = 0;
        List<String> testCodes = rlTestResultRepository.findTestCodes(specimenNo, facilityId, patientId, sectionCode);
        for (String value : testCodes) {
            TurnAroundTimeDTO turnAroundTimesByTestCode = orderCatalogRepository.findTurnAroundTimesByTestCode(value);
            vStatWtaTime1 = turnAroundTimesByTestCode.getStatWarnTurnAroundTime();
            vStatWtaType1 = turnAroundTimesByTestCode.getStatWarnTurnAroundType();
            vUrgeWtaTime1 = turnAroundTimesByTestCode.getUrgeWarnTurnAroundTime();
            vUrgeWtaType1 = turnAroundTimesByTestCode.getUrgeWarnTurnAroundType();
            vRoutWtaTime1 = turnAroundTimesByTestCode.getRoutWarnTurnAroundTime();
            vRoutWtaType1 = turnAroundTimesByTestCode.getRoutWarnTurnAroundType();
            vStatTaTime1 = turnAroundTimesByTestCode.getStatTurnAroundTime();
            vStatTaType1 = turnAroundTimesByTestCode.getStatTurnAroundType();
            vUrgeTaTime1 = turnAroundTimesByTestCode.getUrgentTurnAroundTime();
            vUrgeTaType1 = turnAroundTimesByTestCode.getUrgentTurnAroundType();
            vRoutTaTime1 = turnAroundTimesByTestCode.getRoutineTurnAroundTime();
            vRoutTaType1 = turnAroundTimesByTestCode.getRoutineTurnAroundType();
            log.debug("Turnaround times for test code {}: StatWtaTime1: {}, UrgeWtaTime1: {}, RoutWtaTime1: {}, StatTaTime1: {}, UrgeTaTime1: {}, RoutTaTime1: {}",
                    value, vStatWtaTime1, vUrgeWtaTime1, vRoutWtaTime1, vStatTaTime1, vUrgeTaTime1, vRoutTaTime1);
            if (Variables.S.equals(urgentIndicator) && vStatWtaTime1 > 0) {
                vStatWtaTime = calculateStatWtaTime(vStatWtaTime, vStatWtaTime1, vStatWtaType1);
                log.debug("Updated vStatWtaTime: {}", vStatWtaTime);
            } else if (Variables.R.equals(urgentIndicator) && vRoutWtaTime1 > 0) {
                vRoutWtaTime = calculateRoutWtaTime(vRoutWtaTime, vRoutWtaTime1, vRoutWtaType1, vStatWtaTime1);
                log.debug("Updated vRoutWtaTime: {}", vRoutWtaTime);
            } else if (Variables.U.equals(urgentIndicator) && vUrgeWtaTime1 > 0) {
                vUrgeWtaTime = calculateUrgeWtaTime(vUrgeWtaTime, vUrgeWtaTime1, vUrgeWtaType1);
                log.debug("Updated vUrgeWtaTime: {}", vUrgeWtaTime);
            }
            if (Variables.S.equals(urgentIndicator) && vStatTaTime1 > 0) {
                vStatTaTime = calculateStatTime(vStatTaTime, vStatTaTime1, vStatTaType1, vStatWtaTime1);
                log.debug("Updated vStatTaTime: {}", vStatTaTime);
            } else if (Variables.R.equals(urgentIndicator) && vRoutTaTime1 > 0) {
                vRoutTaTime = calculateRoutTime(vRoutTaTime, vRoutTaTime1, vRoutTaType1, vStatTaTime1);
                log.debug("Updated vRoutTaTime: {}", vRoutTaTime);
            } else if (Variables.U.equals(urgentIndicator) && vUrgeWtaTime1 > 0) {
                vUrgeTaTime = calculateUrgentTime(vUrgeTaTime, vUrgeTaTime1, vUrgeTaType1);
                log.debug("Updated vUrgeTaTime: {}", vUrgeTaTime);
            }
        }
        processTatPinkFlagAndTatYellowFlag(specimenNo, facilityId, patientId, sectionCode, urgentIndicator, vUrgeTaTime, vTatPinkFlag, vTatYellowFlag, vUrgeWtaTime, vRoutTaTime, vRoutWtaTime, vStatTaTime, vStatWtaTime);
        log.info("Exiting getProitityStatTime method.");
    }

    /**
     * Calculates the effective static wait time based on the provided type and value.
     * The method adjusts the input static wait time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months). If the current static wait time is
     * zero or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vStatWtaTime   the current static wait time in minutes
     * @param vStatWtaTime1  the input value to be converted based on the time type
     * @param vStatWtaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @return               the updated static wait time in minutes
     */
    private int calculateStatWtaTime(int vStatWtaTime, int vStatWtaTime1, String vStatWtaType1) {
        int calculatedTime = switch (vStatWtaType1) {
            case Variables.M -> vStatWtaTime1;
            case Variables.H -> vStatWtaTime1 * Variables.MINUTES_IN_HOUR;
            case Variables.D -> vStatWtaTime1 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.W -> vStatWtaTime1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.L, Variables.Y -> calculateMonthlyTime(vStatWtaTime1);
            default -> vStatWtaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vStatWtaTime == 0 || vStatWtaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vStatWtaTime as final result.");
        return vStatWtaTime;
    }

    /**
     * Calculates the effective routine wait time based on the provided type and value.
     * The method adjusts the input routine wait time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months). If the current routine wait time is
     * zero or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vRoutWtaTime   the current routine wait time in minutes
     * @param vRoutWtaTime1  the input value to be converted based on the time type
     * @param vRoutWtaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @param vStatWtaTime1  the static wait time used for calculations when the type is "D" or other relevant types
     * @return               the updated routine wait time in minutes
     */
    private int calculateRoutWtaTime(int vRoutWtaTime, int vRoutWtaTime1, String vRoutWtaType1, int vStatWtaTime1) {
        int calculatedTime = switch (vRoutWtaType1) {
            case Variables.M -> vRoutWtaTime1;
            case Variables.H -> vRoutWtaTime1 * Variables.MINUTES_IN_HOUR;
            case Variables.D -> vStatWtaTime1 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.W -> vRoutWtaTime1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.L, Variables.Y -> calculateMonthlyTime(vRoutWtaTime1);
            default -> vRoutWtaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vRoutWtaTime == 0 || vRoutWtaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vRoutWtaTime as final result.");
        return vRoutWtaTime;
    }


    /**
     * Calculates the effective urgent wait time based on the provided type and value.
     * The method adjusts the input urgent wait time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months, years). If the current urgent wait time is
     * zero or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vUrgeWtaTime   the current urgent wait time in minutes
     * @param vUrgeWtaTime1  the input value to be converted based on the time type
     * @param vUrgeWtaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months, "Y" for years)
     * @return               the updated urgent wait time in minutes
     */
    private int calculateUrgeWtaTime(int vUrgeWtaTime, int vUrgeWtaTime1, String vUrgeWtaType1) {
        int calculatedTime = switch (vUrgeWtaType1) {
            case Variables.M -> vUrgeWtaTime1;
            case Variables.D -> vUrgeWtaTime1 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.W -> vUrgeWtaTime1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.L -> calculateMonthlyTime(vUrgeWtaTime1);
            case Variables.Y -> calculateMonthlyTime(vUrgeWtaTime1 * 12);
            default -> vUrgeWtaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vUrgeWtaTime == 0 || vUrgeWtaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vUrgeWtaTime as final result.");
        return vUrgeWtaTime;
    }

    /**
     * Calculates the effective static turnaround time based on the provided type and value.
     * The method adjusts the input static turnaround time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months). If the current static turnaround time is zero
     * or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vStatTaTime    the current static turnaround time in minutes
     * @param vStatTaTime1   the input value to be converted based on the time type
     * @param vStatTaType1   the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @param vStatWtaTime1  the static wait time used for calculations when the type is "D" or other relevant types
     * @return               the updated static turnaround time in minutes
     */
    private int calculateStatTime(int vStatTaTime, int vStatTaTime1, String vStatTaType1, int vStatWtaTime1) {
        int calculatedTime = switch (vStatTaType1) {
            case Variables.M -> vStatTaTime1;
            case Variables.H -> vStatTaTime1 * Variables.MINUTES_IN_HOUR;
            case Variables.D -> vStatTaTime1 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.W -> vStatTaTime1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.L, Variables.Y -> calculateMonthlyTime(vStatTaTime1);
            default -> vStatTaTime;
        };
        if (Variables.Y.equals(vStatTaType1) && (vStatTaTime == 0 || vStatTaTime > calculatedTime)) {
            log.info("Time type is Year and condition met: returning vStatWtaTime1 = " + vStatWtaTime1);
            return vStatWtaTime1;
        }
        if (vStatTaTime == 0 || vStatTaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vStatTaTime as final result.");
        return vStatTaTime;
    }

    /**
     * Calculates the effective routine turnaround time based on the provided type and value.
     * The method adjusts the input turnaround time based on the time unit type (e.g., minutes, hours, days, weeks, months).
     * If the current routine turnaround time is zero or exceeds the recalculated value, it is updated.
     *
     * @param vRoutTaTime   the current routine turnaround time in minutes
     * @param vRoutTaTime1  the input value to be converted based on the time type
     * @param vRoutTaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @param vStatTaTime1  the static turnaround time used for calculations when the type is "D" or other relevant types
     * @return              the updated routine turnaround time in minutes
     */
    private int calculateRoutTime(int vRoutTaTime, int vRoutTaTime1, String vRoutTaType1, int vStatTaTime1) {
        int calculatedTime = switch (vRoutTaType1) {
            case Variables.M -> vRoutTaTime1;
            case Variables.H -> vRoutTaTime1 * Variables.MINUTES_IN_HOUR;
            case Variables.D -> vStatTaTime1 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.W -> vRoutTaTime1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            case Variables.L, Variables.Y -> calculateMonthlyTime(vRoutTaTime1);
            default -> vRoutTaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vRoutTaTime == 0 || vRoutTaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vRoutTaTime as final result.");
        return vRoutTaTime;
    }

    /**
     * Calculates the total time in minutes for a given number of months.
     * The method determines the number of days between the current date and the last day of the current month,
     * and then calculates the corresponding time in minutes for the specified number of months to add.
     *
     * @param monthsToAdd the number of months to add for the calculation
     * @return            the total time in minutes for the specified number of months
     */
    int calculateMonthlyTime(int monthsToAdd) {
        LocalDate now = LocalDate.now();
        log.info("Current date: " + now);
        LocalDate startOfRange = now.with(TemporalAdjusters.lastDayOfMonth());
        log.info("Start of range (end of current month): " + startOfRange);
        LocalDate endDate = startOfRange.plusMonths(monthsToAdd);
        log.info("End of range (end of future month): " + endDate);
        long daysBetween = ChronoUnit.DAYS.between(startOfRange, endDate);
        log.info("Days between: " + daysBetween);
        int minutes = (int) Math.round(daysBetween * 1440.0);
        log.info("Calculated minutes: " + minutes);
        return minutes;
    }

    /**
     * Calculates the effective urgent turnaround time based on the provided type and value.
     * The calculation adjusts the input time value according to its unit type (e.g., minutes, days, weeks, months, years).
     * If the current urgent turnaround time is zero or exceeds the recalculated value, it is updated.
     *
     * @param vUrgeTaTime     the current urgent turnaround time in minutes
     * @param vUrgeTaTime1    the input value to be converted based on the time type
     * @param vUrgeTaType1    the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L"/"Y" for months/years)
     * @return                the updated urgent turnaround time in minutes
     */
    private int calculateUrgentTime(int vUrgeTaTime, int vUrgeTaTime1, String vUrgeTaType1) {
        log.info("Calculating urgent time. Input: vUrgeTaTime = {}, vUrgeTaTime1 = {}, vUrgeTaType1 = {}", vUrgeTaTime, vUrgeTaTime1, vUrgeTaType1);
        if (Variables.M.equals(vUrgeTaType1)) {
            log.debug("Urgent type is MINUTES");
            if (vUrgeTaTime == 0 || vUrgeTaTime > vUrgeTaTime1) {
                log.debug("Updating vUrgeTaTime from {} to {}", vUrgeTaTime, vUrgeTaTime1);
                vUrgeTaTime = vUrgeTaTime1;
            }
        } else if (Variables.W.equals(vUrgeTaType1)) {
            log.debug("Urgent type is WEEKS");
            int convertedTime = vUrgeTaTime1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
            log.debug("Converted weeks to minutes: {}", convertedTime);
            if (vUrgeTaTime == 0 || vUrgeTaTime > convertedTime) {
                log.debug("Updating vUrgeTaTime from {} to {}", vUrgeTaTime, convertedTime);
                vUrgeTaTime = convertedTime;
            }
        } else if (Variables.Y.equals(vUrgeTaType1)) {
            log.debug("Urgent type is YEARS");
            LocalDate lastDay = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
            int convertedTime = (int) Math.round(
                    ChronoUnit.DAYS.between(
                            lastDay,
                            lastDay.plusMonths(vUrgeTaTime1 * 12L)
                    ) * 1440.0
            );
            log.debug("Converted years to minutes: {}", convertedTime);
            if (vUrgeTaTime == 0 || vUrgeTaTime > convertedTime) {
                log.debug("Updating vUrgeTaTime from {} to {}", vUrgeTaTime, convertedTime);
                vUrgeTaTime = convertedTime;
            }
        }
        return vUrgeTaTime;
    }

    /**
     * Processes and determines the setting of pink and yellow TAT (Turnaround Time) flags
     * for a given specimen based on urgency level and various timing thresholds.
     * This method evaluates the turnaround and wait times for urgent, routine, and static processing,
     * and applies pink or yellow flags accordingly for the specimen.
     *
     * @param specimenNo      the unique identifier of the specimen
     * @param facilityId      the identifier of the facility handling the specimen
     * @param patientId       the patient’s identifier
     * @param sectionCode     the section or department code
     * @param urgentIndicator the indicator specifying the urgency level (e.g., U, R, S)
     * @param vUrgeTaTime     turnaround time for urgent cases (in minutes)
     * @param vTatPinkFlag    pink flag threshold (in minutes)
     * @param vTatYellowFlag  yellow flag threshold (in minutes)
     * @param vUrgeWtaTime    wait time threshold for urgent cases (in minutes)
     * @param vRoutTaTime     turnaround time for routine cases (in minutes)
     * @param vRoutWtaTime    wait time threshold for routine cases (in minutes)
     * @param vStatTaTime     turnaround time for static cases (in minutes)
     * @param vStatWtaTime    wait time threshold for static cases (in minutes)
     */
    private void processTatPinkFlagAndTatYellowFlag(String specimenNo, String facilityId, String patientId, String sectionCode, String urgentIndicator, int vUrgeTaTime, int vTatPinkFlag, int vTatYellowFlag, int vUrgeWtaTime, int vRoutTaTime, int vRoutWtaTime, int vStatTaTime, int vStatWtaTime) throws DataAccessException {
        log.info("Processing TAT flags for SpecimenNo: {}, FacilityId: {}, PatientId: {}, SectionCode: {}, UrgentIndicator: {}",
                specimenNo, facilityId, patientId, sectionCode, urgentIndicator);
        Integer vSpecRegDateMinutes;
        Object[] specimenTat = rlRequestHeaderRepository.findSpecimenTat(specimenNo, facilityId, patientId, sectionCode);
        Object[] specDate = specimenTat != null ? (Object[]) specimenTat[0] : null;
        log.debug("Specimen TAT result: {}", Arrays.toString(specimenTat));
        vSpecRegDateMinutes = (specDate != null && specDate[0] != null) ? Integer.parseInt(specDate[0].toString()) : null;
        if (Variables.U.equals(urgentIndicator)) {
            log.info("Urgent indicator is 'U' - processing urgent flags");
            processFlagForUrgentIndicatorU(vUrgeTaTime, vTatPinkFlag, vTatYellowFlag, vUrgeWtaTime, vSpecRegDateMinutes);
        } else if (Variables.R.equals(urgentIndicator)) {
            log.info("Urgent indicator is 'R' - processing routine flags");
            processFlagForUrgentIndicatorR(vTatPinkFlag, vTatYellowFlag, vRoutTaTime, vRoutWtaTime, vSpecRegDateMinutes);
        } else if (Variables.S.equals(urgentIndicator)) {
            log.info("Urgent indicator is 'S' - processing stat flags");
            processFlagForUrgentIndicatorS(vTatPinkFlag, vTatYellowFlag, vStatTaTime, vStatWtaTime, vSpecRegDateMinutes);
        }
    }

    /**
     * Processes static urgency flags based on turnaround and wait time thresholds.
     * This method likely evaluates static or standard task urgency and applies corresponding flags
     * (such as pink or yellow) depending on provided time limits and thresholds.
     *
     * @param vTatPinkFlag          the pink flag threshold for static urgency
     * @param vTatYellowFlag        the yellow flag threshold for static urgency
     * @param vStatTaTime           the actual static turnaround time in minutes
     * @param vStatWtaTime          the allowed wait time for static cases in minutes
     * @param vSpecRegDateMinutes   optional special registration date offset in minutes (nullable)
     */
    private void processFlagForUrgentIndicatorS(int vTatPinkFlag, int vTatYellowFlag, int vStatTaTime, int vStatWtaTime, Integer vSpecRegDateMinutes) {
        if (vStatTaTime > 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vStatTaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_PINK_ATTR' );
            vTatPinkFlag = 1;
        }
        if (vStatWtaTime > 0 && vTatPinkFlag == 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vStatWtaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_YELLOW_ATTR' );
            vTatYellowFlag = 1;
        }
    }

    /**
     * Processes routine urgency flags based on turnaround and wait time thresholds.
     * This method likely evaluates routine task urgency and sets corresponding flags
     * (such as pink or yellow) based on provided thresholds and timing information.
     *
     * @param vTatPinkFlag          the pink flag threshold for routine urgency
     * @param vTatYellowFlag        the yellow flag threshold for routine urgency
     * @param vRoutTaTime           the actual routine turnaround time in minutes
     * @param vRoutWtaTime          the allowed wait time for routine cases in minutes
     * @param vSpecRegDateMinutes   optional special registration date offset in minutes (can be null)
     */
    private void processFlagForUrgentIndicatorR(int vTatPinkFlag, int vTatYellowFlag, int vRoutTaTime, int vRoutWtaTime, Integer vSpecRegDateMinutes) {
        if (vRoutTaTime > 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vRoutTaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_PINK_ATTR' );
            vTatPinkFlag = 1;
        }
        if (vRoutWtaTime > 0 && vTatPinkFlag == 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vRoutWtaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_YELLOW_ATTR' );
            vTatYellowFlag = 1;
        }
    }

    /**
     * Processes urgency flags based on the provided turnaround and wait times.
     * This method likely determines whether specific urgency indicators (e.g., pink or yellow flags)
     * should be triggered based on time thresholds for a task or request.
     *
     * @param vUrgeTaTime           the actual turnaround time in minutes
     * @param vTatPinkFlag          the pink urgency flag value or threshold
     * @param vTatYellowFlag        the yellow urgency flag value or threshold
     * @param vUrgeWtaTime          the wait time allowed for an urgent case in minutes
     * @param vSpecRegDateMinutes   optional special registration date offset in minutes (may be null)
     */
    private void processFlagForUrgentIndicatorU(int vUrgeTaTime, int vTatPinkFlag, int vTatYellowFlag, int vUrgeWtaTime, Integer vSpecRegDateMinutes) {
        if (vUrgeTaTime > 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vUrgeTaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_PINK_ATTR' );
            vTatPinkFlag = 1;
        }
        if (vUrgeWtaTime > 0 && vTatPinkFlag == 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vUrgeWtaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_YELLOW_ATTR' );
            vTatYellowFlag = 1;
        }
    }

    /**
     * Trigger: WHEN-BUTTON-PRESSED (DETAILBLK.EDIT_SERV_PANEL_DTLS)
     * Executes logic when the Edit Service Panel Details button is pressed.
     * Typically triggers backend processes based on the provided context (episode, test, patient, etc.).
     *
     * @param episodeType the type of episode (e.g., "I" for inpatient, "O" for outpatient)
     * @param testCode the code representing the test or order
     * @param patientId the ID of the patient
     * @param specimenNo the specimen number associated with the test
     * @param facilityId the facility identifier where the service is being provided
     * @param sourceCode the source code indicating the origin of the request
     * @param userId the user performing the action
     * @param languageId the language ID for localization or messages
     */
    public void whenButtonPressedDetailBlockEditServPanelDtls(String episodeType, String testCode, String patientId, String specimenNo, String facilityId, String sourceCode, String userId, String languageId) throws DataAccessException {
        log.info("Entering method with episodeType={}, testCode={}, patientId={}, specimenNo={}, facilityId={}, sourceCode={}", episodeType, testCode, patientId, specimenNo, facilityId, sourceCode);
        TestCode testCodeDetails = fetchTestCodeDetails(testCode);
        String reflexTest = testCodeDetails != null ? testCodeDetails.getReflexTest() : null;
        String ndBillTestYn = rlRequestDetailsRepository.findBillTestYnByPatientAndSpecimenAndFacilityAndTestCode(patientId, specimenNo, facilityId, testCode);
        String headerBlockPChgPostMode = blAmReferralRepository.getBlReferalDtls(sourceCode).get("CHARGE_POSTING_MODE") != null ? blAmReferralRepository.getBlReferalDtls(sourceCode).get("CHARGE_POSTING_MODE").toString() : null;
        if (Arrays.asList(Variables.I, Variables.O, Variables.H).contains(episodeType) || Variables.R.equals(episodeType) && Variables.VAR_B.equals(headerBlockPChgPostMode)) {
            if (reflexTest != null && Variables.N.equals(ndBillTestYn)) {
                String errorMessage = ErrorCodes.ERROR_RL7656 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7656, languageId);
                log.info("BusinessException triggered: {} - {}", ErrorCodes.ERROR_RL7656, errorMessage);
                throw new BusinessException(ErrorCodes.ERROR_RL7656, errorMessage);
            }
            if (testCode != null) {
                log.info("Calling processWhenTestCodeIsNotNull with testCode={}", testCode);
                processWhenTestCodeIsNotNull(episodeType, testCode, userId);
            }
        }
    }

    /**
     * Processes logic when the test code is not null, typically invoking business logic or stored procedures.
     * This may involve processing the test code within the context of the provided episode type and user.
     *
     * @param episodeType the type of episode (e.g., inpatient or outpatient)
     * @param testCode the test code that is being processed
     * @param userId the ID of the user who is performing the action
     */
    private void processWhenTestCodeIsNotNull(String episodeType, String testCode, String userId) {
        log.info("Entering processWhenTestCodeIsNotNull with episodeType={}, testCode={}, userId={}", episodeType, testCode, userId);
        String lTestCode;
        String lPanelStr;
        OrderCatalogRequestDTO orderCatalogRequestDTO = new OrderCatalogRequestDTO();
        orderCatalogRequestDTO.setModuleId(Variables.RL);
        orderCatalogRequestDTO.setItemCode(testCode);
        orderCatalogRequestDTO.setEpisodeType(episodeType);
        resultReleaseService.getOrderCatalogDetails(orderCatalogRequestDTO);
        Map<String, Object> billingPanel = recordGroupRedisService.fetchRecordRow("BILLING_PANEL", null, userId, String.valueOf(new Date()), 0);
        log.info("Setting session values");
        lTestCode = billingPanel.get("L_TEST_CODE") != null ? billingPanel.get("L_TEST_CODE").toString() : null;
        lPanelStr = billingPanel.get("L_PANEL_STR") != null ? billingPanel.get("L_PANEL_STR").toString() : null;
        setGServPanelStr("detailblk.P_PANEL_STR");
        setGPanelAmt("DETAILBLK.NET_CHARGE");
        setGPanelPatAmt(0);
        setGPanelPatPaidAmt(0);
        setGExclInclActionInd("DETAILBLK.ND_EXCL_INCL_ACTION_IND");
        setGActionReasonCode("DETAILBLK.ND_REASON_CODE");
        setGAcceptYn(Variables.N);
        String gAcceptYn = getGAcceptYn();
        log.info("getGAcceptYn returned: {}", gAcceptYn);
        if (Variables.Y.equals(gAcceptYn)) {
            log.info("Processing G_ACCEPT_YN = Y: calling processGAcceptYn with lTestCode={}, lPanelStr={}", lTestCode, lPanelStr);
            processGAcceptYn(userId, lTestCode, lPanelStr);
        }
    }

    /**
     * Processes the global accept flag (G_ACCEPT_YN) logic based on the user and test context.
     * This may involve reading or setting global variables or invoking related business rules.
     *
     * @param userId the ID of the user performing the action
     * @param lTestCode the code of the test being processed
     * @param lPanelStr the panel string associated with the test
     */
    void processGAcceptYn(String userId, String lTestCode, String lPanelStr) {
        log.info("Entering processGAcceptYn with userId={}, lTestCode={}, lPanelStr={}", userId, lTestCode, lPanelStr);
        boolean groupExists = recordGroupRedisService.groupExists("BILLING_PANEL", "Result", userId, String.valueOf(new Date()));
        log.info("Group exists check for userId={}, groupExists={}", userId, groupExists);
        if (groupExists) {
            List<Map<String, Object>> fetchAllRecordRow = recordGroupRedisService.fetchAllRecordRow("BILLING_PANEL", "Result", userId, String.valueOf(new Date()));
            int size = fetchAllRecordRow.size();
            Map<String, Object> newData = new HashMap<>();
            newData.put("L_TEST_CODE", lTestCode);
            newData.put("L_PANEL_STR", lPanelStr);
            recordGroupRedisService.updateRowByIndex("BILLING_PANEL", "Result", userId, String.valueOf(new Date()), size, newData);
            log.info("Record group updated successfully for userId={}", userId);
        }
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_SERV_PANEL_STR} to set the service panel string.
     *
     * @param pPanelStr the panel string value to be set. If null, an empty string is used.
     */
    public void setGServPanelStr(String pPanelStr) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_SERV_PANEL_STR with pPanelStr={}", pPanelStr);
        String procedureCall = "{ call blcore.set_G_SERV_PANEL_STR(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>) connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setString(1, pPanelStr);
            callableStatement.execute();
            log.info("Procedure blcore.set_G_SERV_PANEL_STR executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_PANEL_AMT} to set the net charge amount for the panel.
     *
     * @param netCharge the net charge amount to set, passed as a string (e.g., "100.00").
     */
    public void setGPanelAmt(String netCharge) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_PANEL_AMT with netCharge={}", netCharge);
        String procedureCall = "{ call blcore.set_G_PANEL_AMT(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>) connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setString(1, netCharge);
            callableStatement.execute();
            log.info("Procedure blcore.set_G_PANEL_AMT executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_PANEL_PAT_AMT} to set the patient's payable amount.
     *
     * @param ndPatPayable the amount payable by the patient. Typically passed as an integer (e.g., in cents or whole units).
     */
    public void setGPanelPatAmt(int ndPatPayable) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_PANEL_PAT_AMT with ndPatPayable={}", ndPatPayable);
        String procedureCall = "{ call blcore.set_G_PANEL_PAT_AMT(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>) connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
                callableStatement.setInt(1, ndPatPayable);
                callableStatement.execute();
            log.info("Procedure blcore.set_G_PANEL_PAT_AMT executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_PANEL_PAT_PAID_AMT} to set the patient's paid amount.
     *
     * @param ndPatPaid the amount paid by the patient. Typically passed as an integer (e.g., in cents or full units).
     */
    public void setGPanelPatPaidAmt(int ndPatPaid) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_PANEL_PAT_PAID_AMT with ndPatPaid={}", ndPatPaid);
        String procedureCall = "{ call blcore.set_G_PANEL_PAT_PAID_AMT(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>) connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setInt(1, ndPatPaid);
            callableStatement.execute();
            log.info("Procedure blcore.set_G_PANEL_PAT_PAID_AMT executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_EXCL_INCL_ACTION_IND} to set the exclude/include action indicator.
     *
     * @param exclInclActionInd the indicator value to set. If null, an empty string is passed to the procedure.
     */
    public void setGExclInclActionInd(String exclInclActionInd) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_EXCL_INCL_ACTION_IND with exclInclActionInd='{}'", exclInclActionInd);
        String procedureCall = "{ call blcore.set_G_EXCL_INCL_ACTION_IND(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>)connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setString(1, exclInclActionInd != null ? exclInclActionInd : "");
            callableStatement.execute();
            log.info("Procedure blcore.set_G_EXCL_INCL_ACTION_IND executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_ACTION_REASON_CODE} to set the action reason code.
     *
     * @param reasonCode the reason code to set. If null, an empty string is passed to the procedure.
     */
    public void setGActionReasonCode(String reasonCode) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_ACTION_REASON_CODE with reasonCode='{}'", reasonCode);
        String procedureCall = "{ call blcore.set_G_ACTION_REASON_CODE(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>)connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setString(1, reasonCode != null ? reasonCode : "");
            callableStatement.execute();
            log.info("Procedure blcore.set_G_ACTION_REASON_CODE executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored procedure {@code blcore.set_G_ACCEPT_YN} to set the "Accept Y/N" flag in the database.
     *
     * @param acceptYn the value to set, typically "Y" or "N". If null, defaults to "N".
     */
    public void setGAcceptYn(String acceptYn) throws DataAccessException {
        log.info("Calling procedure blcore.set_G_ACCEPT_YN with acceptYn='{}'", acceptYn);
        String procedureCall = "{ call blcore.set_G_ACCEPT_YN(?) }";
        jdbcTemplate.execute((ConnectionCallback<Object>) connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.setString(1, acceptYn);
            callableStatement.execute();
            log.info("Procedure blcore.set_G_ACCEPT_YN executed successfully");
            return null;
        });
    }

    /**
     * Calls the stored function {@code blcore.get_G_ACCEPT_YN} from the database and returns its result.
     * This function is expected to return a single VARCHAR value indicating the "Accept Y/N" flag.
     *
     * @return the value returned by {@code blcore.get_G_ACCEPT_YN()}, typically "Y", "N", or null.
     */
    public String getGAcceptYn() throws DataAccessException {
        log.info("Calling procedure blcore.get_G_ACCEPT_YN");
        String procedureCall = "{ ? = call blcore.get_G_ACCEPT_YN() }";
        return jdbcTemplate.execute((ConnectionCallback<String>) connection -> {
            CallableStatement callableStatement = connection.prepareCall(procedureCall);
            callableStatement.registerOutParameter(1, Types.VARCHAR);
            callableStatement.execute();
            log.info("Procedure blcore.get_G_ACCEPT_YN executed successfully");
            return callableStatement.getString(1);
        });
    }

    /**
     * Trigger : PRE-UPDATE (DETAILBLK)
     * Performs pre-update validation and business logic for result entry, including:
     *
     * @param preUpdateDTO  A DTO containing numeric result data, status, prefixes, and MDRO flags.
     * @param ndSectionCode The section code for the test being validated.
     * @param facilityId    The facility identifier performing the update.
     * @param userId        The ID of the user performing the update.
     * @param modifySeqNo   The sequence number to use for modify logging if applicable.
     * @throws IOException          If any I/O errors occur during external interactions.
     * @throws InterruptedException If the thread is interrupted during a long-running process.
     */
    public void preUpdate(PreUpdateDTO preUpdateDTO, String ndSectionCode, String facilityId, String userId, String modifySeqNo) throws IOException, InterruptedException {
        validateNotNull(preUpdateDTO, "preUpdateDTO");
        validateNotNull(ndSectionCode, "ndSectionCode");
        validateNotNull(facilityId, "facilityId");
        validateNotNull(userId, "userId");
        validateNotNull(modifySeqNo, "modifySeqNo");
        String numResultChangedYn = "";
        resultEntryService.setDefaultWsFacilityInsert(preUpdateDTO.getModifiedFacilityId(), preUpdateDTO.getModifiedAtWsNo());
        Map<String, Object> bloodRhesusAntibody = validationAndReflexTests.getBloodRhesusAntibody();
        String ndBtSection = bloodRhesusAntibody.get("btSectionCode").toString();
        if (ndBtSection.equals(ndSectionCode)) {
            insertBloodRhesus(preUpdateDTO);
        }
        if (!defaultIfNull(preUpdateDTO.getNumericPrefix(), "+").equals(defaultIfNull(preUpdateDTO.getNumericPrefix0(), "+")) ||
            !defaultIfNull(preUpdateDTO.getNumericResult(), "!!!!!").equals(defaultIfNull(preUpdateDTO.getNumericResult0(), "!!!!!")) ||
            (!defaultIfNull(preUpdateDTO.getStatus(), "!!").equals(Variables.R) && !defaultIfNull(preUpdateDTO.getStatus(), "!!").equals(Variables.P))
        ) {
            RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
            rlTestResultDTO.setPatientId(preUpdateDTO.getPatientId());
            rlTestResultDTO.setTestRefRangeComment(preUpdateDTO.getTestRefRangeComment());
            rlTestResultDTO.setNdTestMethodCode(preUpdateDTO.getNdTestMethodCode());
            rlTestResultDTO.setNdIntervalSeqNo(preUpdateDTO.getNdIntervalSeqNo() != null ? Long.valueOf(preUpdateDTO.getNdIntervalSeqNo()) : null);
            rlTestResultDTO.setAgeRangeLow(preUpdateDTO.getAgeRangeLow() != null ? Double.valueOf(preUpdateDTO.getAgeRangeLow()) : null);
            rlTestResultDTO.setAgeRangeHigh(preUpdateDTO.getAgeRangeHigh() != null ? Double.valueOf(preUpdateDTO.getAgeRangeHigh()) : null);
            rlTestResultDTO.setHighLowInd(preUpdateDTO.getHighLowInd());
            rlTestResultDTO.setNumericResult(preUpdateDTO.getNumericResult());
            rlTestResultDTO.setNumericPrefix(preUpdateDTO.getNumericPrefix());
            rlTestResultDTO.setTestCode(preUpdateDTO.getTestCode());
            rlTestResultDTO.setAddedFacilityId(facilityId);
            String result = preUpdateDTO.getNumericResult();
            Integer numericResultValue = (result != null && result.matches("-?\\d+(\\.\\d+)?"))
                    ? (int) Double.parseDouble(result)
                    : 0;
            resultEntryService.storeAgeRangeInResult(rlTestResultDTO, preUpdateDTO.isAgeSexRangeEnabled(), preUpdateDTO.getSex(), preUpdateDTO.getIncrRefRangeComment());
			criticalReview(Variables.R, preUpdateDTO.getTestCode(),
          numericResultValue,
					preUpdateDTO.getNumericPrefix());
        }
        DetailBlockDTO dto = new DetailBlockDTO();
        dto.setNumericPrefix(preUpdateDTO.getNumericPrefix());
        dto.setNumericResult(preUpdateDTO.getNumericResult());
        dto.setNumericPrefix0(preUpdateDTO.getNumericPrefix0());
        dto.setNumericResult0(preUpdateDTO.getNumericResult0());
        dto.setResultCommentCode1(preUpdateDTO.getResultCommentCode1());
        checkNumResultChangedYn(dto, numResultChangedYn);
        String ndModifyResultYn = resultEntryRepository.findModifyResultYn(facilityId, userId, ndSectionCode);
        String ndOldStat = defaultIfNull(preUpdateDTO.getStatus(), Variables.O);
        String remarkText = "";
        String ndModifyFlagYn = Variables.N;
        if (defaultIfNull(numResultChangedYn, Variables.N).equals(Variables.Y)) {
            if (ndModifyResultYn.equals(Variables.Y) && ndModifyFlagYn.equals(Variables.Y) && ndOldStat.equals(Variables.R) || ndOldStat.equals(Variables.N)) {
                if (remarkText != null) {
                    preUpdateDTO.setModifyLogSeqNo(modifySeqNo);
                }
            } else {
                preUpdateDTO.setModifyLogSeqNo(null);
            }
        }
        if (preUpdateDTO.getResultCommentCode1() == null) {
            preUpdateDTO.setNdMdroYn1(Variables.N);
        }

        if (defaultIfNull(preUpdateDTO.getNdMdroYn1(), "!").equals(Variables.Y)) {
            preUpdateDTO.setMdroYn(Variables.Y);
        } else {
            preUpdateDTO.setMdroYn(Variables.N);
        }

    }

    @Override
    public void flPreUpdate(PreUpdateDTO flPreUpdateDTO, String ndSectionCode, String facilityId, String userId, String modifySeqNo) throws IOException, InterruptedException {
        validateNotNull(flPreUpdateDTO, "preUpdateDTO");
        validateNotNull(ndSectionCode, "ndSectionCode");
        validateNotNull(facilityId, "facilityId");
        validateNotNull(userId, "userId");
        validateNotNull(modifySeqNo, "modifySeqNo");

        String numResultChangedYn = "";

        Map<String,Object> testCodeDetails=rlTestCodeRepository.findTestCodeDetails(flPreUpdateDTO.getTestCode());
        String testUnits = testCodeDetails.get("testUnits") != null
                ? testCodeDetails.get("testUnits").toString()
                : null;
        if (flPreUpdateDTO.getTestUnits() == null && testUnits!= null) {
            flPreUpdateDTO.setTestUnits(testUnits);
        }

        flPreUpdateDTO.setRecordCommittedYn(Variables.N);

        Map<String, Object> bloodRhesusAntibody = validationAndReflexTests.getBloodRhesusAntibody();
        String ndBtSection = bloodRhesusAntibody.get("btSectionCode").toString();
        if (ndBtSection.equals(ndSectionCode)) {
            insertBloodRhesus(flPreUpdateDTO);
        }
        RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
        rlTestResultDTO.setPatientId(flPreUpdateDTO.getPatientId());
        rlTestResultDTO.setTestRefRangeComment(flPreUpdateDTO.getTestRefRangeComment());
        rlTestResultDTO.setNdTestMethodCode(flPreUpdateDTO.getNdTestMethodCode());
        rlTestResultDTO.setNdIntervalSeqNo(flPreUpdateDTO.getNdIntervalSeqNo() != null ? Long.valueOf(flPreUpdateDTO.getNdIntervalSeqNo()) : null);
        rlTestResultDTO.setAgeRangeLow(flPreUpdateDTO.getAgeRangeLow() != null ? Double.valueOf(flPreUpdateDTO.getAgeRangeLow()) : null);
        rlTestResultDTO.setAgeRangeHigh(flPreUpdateDTO.getAgeRangeHigh() != null ? Double.valueOf(flPreUpdateDTO.getAgeRangeHigh()) : null);
        rlTestResultDTO.setHighLowInd(flPreUpdateDTO.getHighLowInd());
        rlTestResultDTO.setNumericResult(flPreUpdateDTO.getNumericResult());
        rlTestResultDTO.setNumericPrefix(flPreUpdateDTO.getNumericPrefix());
        rlTestResultDTO.setTestCode(flPreUpdateDTO.getTestCode());
        rlTestResultDTO.setAddedFacilityId(facilityId);
        String highLowInd=resultEntryService.flStoreAgeRangeInResult(rlTestResultDTO, flPreUpdateDTO.isAgeSexRangeEnabled(), flPreUpdateDTO.getSex(), flPreUpdateDTO.getIncrRefRangeComment());
        flPreUpdateDTO.setHighLowInd(highLowInd);
        Double doubleVal = Double.valueOf(flPreUpdateDTO.getNumericResult() == null ? "0" : flPreUpdateDTO.getNumericResult());
        Integer intVal = doubleVal.intValue();

        criticalReview(Variables.R, flPreUpdateDTO.getTestCode(),
                intVal,
                flPreUpdateDTO.getNumericPrefix());

        // Check result change
        DetailBlockDTO dto = new DetailBlockDTO();
        dto.setNumericPrefix(flPreUpdateDTO.getNumericPrefix());
        dto.setNumericResult(flPreUpdateDTO.getNumericResult());
        dto.setNumericPrefix0(flPreUpdateDTO.getNumericPrefix0());
        dto.setNumericResult0(flPreUpdateDTO.getNumericResult0());
        dto.setResultCommentCode1(flPreUpdateDTO.getResultCommentCode1());

        checkNumResultChangedYn(dto, numResultChangedYn);

        String ndModifyResultYn =  resultEntryRepository.findModifyResultYn(facilityId, userId, ndSectionCode);
        String modifyAbnormalResultYn = Variables.N;
        String ndOldStat = defaultIfNull(flPreUpdateDTO.getStatus(), Variables.O);
        String remarkText = "";

        if (defaultIfNull(numResultChangedYn, Variables.N).equals(Variables.Y)) {
            if (ndModifyResultYn.equals(Variables.Y) &&
                    modifyAbnormalResultYn.equals(Variables.Y) &&
                    (ndOldStat.equals(Variables.R) || ndOldStat.equals(Variables.P))) {

                if (remarkText != null) {
                    flPreUpdateDTO.setModifyLogSeqNo(modifySeqNo);
                }
            } else {
                flPreUpdateDTO.setModifyLogSeqNo(null);
            }
        }

        if (flPreUpdateDTO.getResultCommentCode1() == null) {
            flPreUpdateDTO.setNdMdroYn1(Variables.N);
        }


        if (Variables.Y.equals(defaultIfNull(flPreUpdateDTO.getNdMdroYn1(), "!")) ) {
            flPreUpdateDTO.setMdroYn(Variables.Y);
        } else {
            flPreUpdateDTO.setMdroYn(Variables.N);
        }
    }


    private String defaultIfNull(String value, String defaultValue) {
        return value != null ? value : defaultValue;
    }

    private static void validateNotNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
    }

    /**
     * Trigger : WHEN-VALIDATE-ITEM (DETAILBLK.NUMERIC_PREFIX)
     * Validates a numeric test result item by checking the numeric prefix and fetching the relevant age range data.
     *
     * @param numericPrefix      The symbol used to qualify the numeric result (e.g., "+", "-", etc.)
     * @param numericResult      The actual numeric result value
     * @param testCode           The code of the test being validated
     * @param specimenNo         The specimen number for the test
     * @param facilityId         ID of the facility where the result is being validated
     * @param sex                Gender status
     * @param age                The age of the patient.
     */
    public void whenValidateItem(String numericPrefix, String numericResult, String testCode,
                                 String specimenNo, String facilityId, String sex, String age, String languageId, String patientId) throws IOException, InterruptedException {
        validateNotNull(testCode, "testCode");
        validateNotNull(specimenNo, "specimenNo");
        validateNotNull(facilityId, "facilityId");
        validateNotNull(sex, "sex");
        validateNotNull(age, "age");
        validateNotNull(languageId, "languageId");
        String numericResultYN = numericResult != null ? Variables.Y : Variables.N;
        if (Variables.Y.equals(numericResultYN)) {
            if (numericPrefix != null && !List.of("+", "-", ">", "<").contains(numericPrefix)) {
                throw new BusinessException(ErrorCodes.ERROR_RL1070,
                    ErrorCodes.ERROR_RL1070 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1070, languageId));
            }
        }
        if (numericResult != null) {
            if (!numericResult.matches("\\d+(\\.\\d+)?")) {
                throw new BusinessException(ErrorCodes.ERROR_RL1093,
                        ErrorCodes.ERROR_RL1093 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1093, languageId));
            }
        }

        if (numericResult != null) {
            resultEntryService.getAgeRangeInResult(sex, age, testCode, specimenNo, facilityId, numericPrefix, Double.parseDouble(numericResult), patientId);
            criticalReview(Variables.V, testCode, Integer.valueOf(numericResult), numericPrefix);
        }
    }


    /**
     * procedure : insert_blood_rhesus
     * Processes blood test results for a given test code and sets flags/values
     * depending on validation logic for blood group, rhesus, antibodies, phenotypes, etc.
     *
     * @param preUpdateDTO Data Transfer Object containing the test code and result comments.
     * @throws IOException          If any IO operations fail during processing.
     * @throws InterruptedException If the thread is interrupted during execution.
     */
    public void insertBloodRhesus(PreUpdateDTO preUpdateDTO) throws IOException, InterruptedException {
        validateNotNull(preUpdateDTO, "preUpdateDTO");
        validateNotNull(preUpdateDTO.getTestCode(), "testCode");
        String testCode = preUpdateDTO.getTestCode();
        BloodTestDTO allBloodTestParams = rlParamRepository.findAllBloodTestParams();
        if (allBloodTestParams == null) {
            log.error("Blood test parameters not found");
            throw new BusinessException(HttpStatus.BAD_REQUEST.value()+ "","Blood test parameters could not be loaded");
        }
        String vStat = "";
        String ndBloodGroupValue = "";
        String ndBloodGroupYn = "";
        String ndRhesusYn = "";
        String ndRhesusValue = "";
        String ndAntibodyYn = "";
        String ndAntibodyValue = "";
        String ndRhPhenoTypeTestValue = "";
        String ndRhPhenoTypeTestYn = "";
        String ndAntibodyScrnTestYn = "";
        String ndRbcPhenoTypeYn = "";
        String ndRbcPhenoValue = "";
        if (testCode.equals(allBloodTestParams.getBloodGroupTest())) {
            vStat = checkForBloodGroup(preUpdateDTO.getResultCommentCode1());
            if (Variables.Y.equals(Optional.ofNullable(vStat).orElse(Variables.N))) {
                ndBloodGroupValue = preUpdateDTO.getResultCommentCode1();
                ndBloodGroupYn = Variables.Y;
            } else {
                ndBloodGroupYn = Variables.N;
                ndBloodGroupValue = null;
            }
        } else if (testCode.equals(allBloodTestParams.getRhesusTest())) {
            vStat = chechForRehsus(preUpdateDTO.getResultCommentCode1());

            if (Variables.Y.equals(Optional.ofNullable(vStat).orElse(Variables.N))) {
                ndRhesusYn = Variables.Y;
                ndRhesusValue = preUpdateDTO.getResultCommentCode1();
            } else {
                ndRhesusYn = Variables.N;
                ndRhesusValue = null;
            }

        } else if (testCode.equals(allBloodTestParams.getAntibodyTest())) {
            vStat = checkForAntibody(preUpdateDTO.getResultCommentCode1());
            if (Variables.Y.equals(Optional.ofNullable(vStat).orElse(Variables.N))) {
                ndAntibodyYn = Variables.Y;
                ndAntibodyValue = preUpdateDTO.getResultCommentCode1();
            } else {
                ndAntibodyYn = Variables.N;
                ndAntibodyValue = null;
            }

        } else if (preUpdateDTO.getTestCode().equals(allBloodTestParams.getRhPhenoTypeTest())) {
            ndRhPhenoTypeTestValue = preUpdateDTO.getResultCommentCode1();
            ndRhPhenoTypeTestYn = Variables.Y;

        } else if (preUpdateDTO.getTestCode().equals(allBloodTestParams.getAntibodyScrnTest())) {
            boolean isPositive = allBloodTestParams.getAntibodyPosResult().equals(preUpdateDTO.getResultCommentCode1());
            if (isPositive) {
                ndAntibodyScrnTestYn = Variables.Y;
            } else {
                ndAntibodyScrnTestYn = Variables.N;
            }
        } else if (preUpdateDTO.getTestCode().equals(allBloodTestParams.getRbcPhenoTypeTest())) {

            vStat = checkForRbcPhenoTypeTest(preUpdateDTO.getResultCommentCode1());
            if (Variables.Y.equals(Optional.ofNullable(vStat).orElse(Variables.N))) {
                ndRbcPhenoTypeYn = Variables.Y;
                ndRbcPhenoValue = preUpdateDTO.getResultCommentCode1();
            } else {
                ndRbcPhenoTypeYn = Variables.N;
                ndRbcPhenoValue = null;
            }
        }
    }

    /**
     * procedure: check_for_blood_group
     *
     * @param vResultCommentCode
     * @return a string
     */
    private String checkForBloodGroup(String vResultCommentCode) {
        long count = bloodGroupRepository.countByBloodGroup(vResultCommentCode);
        return count == 0 ? "N" : "Y";
    }

    /**
     * procedure: check_for_rhesus
     *
     * @param vResultCommentCode
     * @return
     * @throws IOException
     * @throws InterruptedException
     */
    private String chechForRehsus(String vResultCommentCode) throws IOException, InterruptedException {
        long count = btCheckForRehsusRepository.countByRhesusCode(vResultCommentCode);
        return count == 0 ? "N" : "Y";
    }

    /**
     * Check if the given antibody code exists.
     * CHECK_FOR_ANTIBIDY
     *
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

    /**
     * Conversion of PL/SQL procedure CHECK_FOR_RBC_PHENO_TYPE_TEST
     *
     * @param resultCommentCode1 incoming VARCHAR2
     * @return 'Y' if a row exists in BT_RBC_PHENOTYPE_CODE for that code, otherwise
     * 'N'
     * @throws InterruptedException if the operation is interrupted
     * @throws IOException          if an I/O error occurs
     */
    public String checkForRbcPhenoTypeTest(String resultCommentCode1) throws InterruptedException, IOException {
        long count = rbcPhenotypeRepository.countByRbcPhenotypeCode(resultCommentCode1);
        return (count == 0) ? Variables.N : Variables.Y;
    }

    /**
	 * Handles the processing of a numeric result in the DetailBlockDTO. Equivalent
	 * to the PL/SQL procedure for processing numeric results. trigger name -
	 * WHEN-VALIDATE-ITEM (DETAILBLK.NUMERIC_RESULT)
	 * 
	 * This method: 1. Validates and normalizes the numeric result 2. Converts
	 * negative values to use a prefix instead 3. Checks rounding of decimals 4.
	 * Calculates the numeric result 5. Applies zero padding after the result 6.
	 * Gets age range in result 7. Performs critical review
	 *
	 * @param detailBlk      The DetailBlockDTO containing the numeric result to
	 *                       process
	 * @param roundDecimalYn Flag indicating whether to round decimals
	 * @param noOfDecimals   Number of decimal places to maintain
	 * @return A string containing any error message, or null if successful
	 */
    @Override
	public void handleNumericResult(String numericResult, String testCode, String languageId, String facilityId,
			String specimenNo, String sex, String age, String patientId) {
    log.info("Entering handleNumericResult with numericResult: {}, testCode: {}, languageId: {}, facilityId: {}, specimenNo: {}, sex: {}, age: {}", 
                numericResult, testCode, languageId, facilityId, specimenNo, sex, age);
		try {
			int significantDigit = 0;
			int noOfDecimals = 0;
			String roundDecimalYn = "";
			String numericResultYn = null;
			String numericPrefix = null;
			double finalResult = 0;
			if (numericResult != null && !numericResult.equals("null") && !numericResult.isEmpty()) {
				// Convert the numeric result to ensure it's a valid number
				double numericValue = Double.parseDouble(numericResult);

				// Handle negative values by using the prefix
				if (numericValue < 0) {
					numericResult = String.valueOf(Math.abs(numericValue));
					numericPrefix = "-";
				}

				Map<String, Object> getTestCodeDetails = resultEntryService.getTestCodeDesc(testCode);
				significantDigit = (Integer) getTestCodeDetails.get("significantDigit");
				noOfDecimals = (Integer) getTestCodeDetails.get("noOfDecimals");
				numericResultYn = (String) getTestCodeDetails.get("numericResult");

				// PROCEDURE :CALC_NUMERIC_RESULT
				if ("Y".equalsIgnoreCase(numericResultYn)) {
					if (numericPrefix != null && numericResult != null) {

						double nNumericResult = 0.0;

						switch (numericPrefix) {
						case "+":
							nNumericResult = numericValue * 1;
							break;
						case "-":
							nNumericResult = numericValue;
							break;
						case ">":
							nNumericResult = numericValue;
							break;
						case "<":
							nNumericResult = numericValue;
							break;
						default:
							nNumericResult = numericValue;
							break;
						}

						// Handling decimal precision & significant digits
						if (noOfDecimals != 0 || significantDigit != 0) {
							Map<String, Object> significantDecimalDigits = resultEntryService
									.checkSignificantDecimalDigits(nNumericResult, noOfDecimals, significantDigit);

							Object finalResultObj = significantDecimalDigits.get("finalResult");
							if (finalResultObj instanceof Number) {
								finalResult = ((Number) finalResultObj).doubleValue();
							} else if (finalResultObj instanceof String) {
								finalResult = Double.parseDouble((String) finalResultObj);
							}
						}
					}
				}

				// Apply zero after result
				String formattedResult = addZeroAfterResult(numericResult, noOfDecimals);
				resultEntryService.getAgeRangeInResult(sex, age, testCode, specimenNo, facilityId, numericPrefix,
						numericValue, patientId);

				int numericResultInt = (int) Double.parseDouble(formattedResult);
				criticalReview("V", testCode, numericResultInt, numericPrefix);
			}
		} catch (Exception e) {
        log.error("Error processing numeric result: {}", e.getMessage(), e);
        String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1093, languageId);
        errorMessage = ErrorCodes.ERROR_RL1093 + "- " + errorMessage;
        log.error("Throwing BusinessException with error message: {}", errorMessage);
        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
	}

	private String getErrorMessageByErrorCode(String errorCode, String languageId) {
        log.debug("Getting error message for errorCode: {}, languageId: {}", errorCode, languageId);
        String errorMessage;
        try {
            errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
            log.debug("Retrieved error message: {}", errorMessage);
        } catch (Exception e) {
            log.error("Failed to retrieve error message from repository for code {}. Falling back to default message.",
                    errorCode, e);
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }

	// PRE-INSERT (NOTIFYBLK)
	public void preInsertNotifyBlckTrigger(String parameterFacilityId, String parameterWsNo) {
		resultEntryService.setDefaultWsFacilityInsert(parameterFacilityId, parameterWsNo);
	}

  /**
     * WHEN-BUTTON-PRESSED (PRV_TST_RSLT) Block
     * PB_TEXT_BLOCK1
     *
     * @param patientId
     * @param specimenNo
     * @param facilityId
     * @param groupTestCode
     * @param testCode
     * @param languageId
     * @return
     */
    public void pbTextBlock1(String patientId, String specimenNo, String facilityId, String groupTestCode,
                             String testCode, String languageId, String userId, String wsNo) throws IOException, InterruptedException {
        int count = rlResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
        if (count > 0) {
        
        } else {
            boolean exists = resultEntryRepository.existsInOleResultText(patientId, specimenNo, facilityId,
                    groupTestCode, testCode);
            if (exists) {
                log.info("pbTextBlock1: exists");
                callCaNoteWeb("P", facilityId, patientId, specimenNo,testCode,userId,languageId, wsNo);
            } else {
                log.error("Error_RL7665: " + specimenListService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7665, languageId));
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                        ErrorCodes.ERROR_RL7665 + "- "
                                + specimenListService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7665, languageId));
            }
        }
    }
          
    /**
     * Trigger WHEN-NEW-RECORD-INSTANCE (Detailblk)
     * nd_status : ndStatus
     * @param status
     * @param ndStatus
     * @param specimenNo
     * @param facilityId
     * @param patientId
     * @throws IOException
     * @throws InterruptedException
     */
    public void whenNewRecordInstanceDetailblk(String status, String ndStatus, String specimenNo, String facilityId,
            String patientId)
            throws IOException, InterruptedException {
        String ndModifiedFlagYn = "N";
        if ("N".equals(ndModifiedFlagYn)) {
            if (List.of("P", "R").contains(status) && List.of("P", "R").contains(ndStatus)) {

            } else {
                // TODO : check_resulted_new
            }
        } else {

        }
        String computeValidate = smFunctionControlRepository.getComputeValidate();
        if ("Y".equals(computeValidate)) {
            resultEntrySpecimenScan.butComputeRed(specimenNo, facilityId, patientId);
        }
    }





}


