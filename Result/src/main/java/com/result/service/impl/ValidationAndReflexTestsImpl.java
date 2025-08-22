package com.result.service.impl;

import com.emlis.common.dto.TestCodeDTO;
import com.emlis.common.dto.TestCodeInsertTestResultDto;
import com.emlis.common.dto.TextBlockYnDto;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.RlTestDetailRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.model.compositekeys.RlDeltaPercentageId;
import com.result.model.compositekeys.RlRequestDetailsId;
import com.result.model.compositekeys.RlTestResultId;
import com.result.model.compositekeys.SpecimenRuleValidationId;
import com.result.repository.*;
import com.result.service.*;
import com.result.utils.DateUtils;
import com.result.utils.NumericResultPrefixEvaluator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.http.HttpResponse;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationAndReflexTestsImpl implements ValidationAndReflexTests {

    private final ApiEndpoints apiEndpoints;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;

    @Autowired
    @Lazy
     ResultEntryService resultEntryService;
    private final RlTestRuleRepository rlTestRuleRepository;
    private final RlRuleDtlRepository rlRuleDtlRepository;
    private final RlRuleLangRepository rlRuleLangRepository;
    private final RLResultSnomedRepository rlResultSnomedRepository;
    private final RlResultTextRepository rlResultTextRepository;
    private final RLSpecimenUserMarkerRepository rlSpecimenUserMarkerRepository;
    private final RLRulesOnSpecimenRepository rlRulesOnSpecimenRepository;
    private final SpecimenRuleValidationRepository specimenRuleValidationRepository;
    private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    private final RlDeltaPercentageRepository rlDeltaPercentageRepository;
    private final TestQualityMasterRepository testQualityMasterRepository;
    private final ResultOrganismDetailRepository resultOrganismDetailRepository;
    private final RlDeltaOrganismRepository rlDeltaOrganismRepository;
    private final ResultOrganismRepository resultOrganismRepository;
    private final OleResultTextRepository oleResultTextRepository;
    private final AgeRangeRepository ageRangeRepository;
    private final ResultRepository resultRepository;
    private final SensitivityDTlRepository sensitivityDTlRepository;
    private final RuleOrganismDtlRepository ruleOrganismDtlRepository;
    private final RlReqCommentForTestRepository rlReqCommentForTestRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final AllowableCommentCodeRepository allowableCommentCodeRepository;
    private final RlRuleDeriveResultRepository rlRuleDeriveResultRepository;
    private final RuleDeriveResultHdrRepository ruleDeriveResultHdrRepository;
    private final RuleDeriveResultDtlRepository ruleDeriveResultDtlRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final TestFunctionRepository testFunctionRepository;
    private final RlRequestDetailsRepository rlRequestDetailsRepository;
    private final RlRuleRepository rlRuleRepository;
    private final RlRuleReflexTestRepository rlRuleReflexTestRepository;
    private final TestCodeRepository testCodeRepository;
    private final DiffResultHeaderRepository diffResultHeaderRepository;
    private final AnalyzerRequestRepository analyzerRequestRepository;
    private final ResultReleaseService resultReleaseService;
    private final BlAmReferralRepository blAmReferralRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RlTestDetailRepository rlTestDetailRepository;
    private final RlReferredTestCodeRepository rlReferredTestCodeRepository;
    private final RlSnomedCodeRepository rlSnomedCodeRepository;
    private final RlTextSnomedPairRepository rlTextSnomedPairRepository;
    private final RlResultTextCodeRepository rlResultTextCodeRepository;
    private final RlReferredSpecimensRepository rlReferredSpecimensRepository;
    private final ResultEntryRepository resultEntryRepository;
    private final RecordGroupRedisService recordGroupRedisService;
    private final HelperService helperService;
    private final RlAgeSexRangeRepository rlAgeSexRangeRepository;
    private final RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
    private final PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
    private static final String RECORD_GROUP_NAME = "validate_tests_rg";
    private static final String FUNCTION_NAME = "Result";
    private static final String DEFAULT_USER_TECH_REVIEW_YN = "N";
    private static final String MODE_PATH_REVIEW = "P";

    @Autowired
    @Lazy
     LevelOneReviewService levelOneReviewService;

    @Lazy
    @Autowired
    private InvestigationDetailService investigationDetailService;

    @Lazy
    @Autowired
    private HoldAndSaveService holdAndSaveService;
    private final RlParamForFacilityRepository rlParamForFacilityRepository;
    private final OrderStatusCodeRepository orderStatusCodeRepository;
    private final RlTestCodeRepository rlTestCodeRepository;
    private final ViewPrintDraftCopyServiceImpl viewPrintDraftCopyService;
    public static String controlBlockNdFormulaString = null;

     String getErrorMessageByErrorCode(String errorCode,String languageId) {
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
	public Map<String, String> validateSpecRule(String testCode, String vMode,String facilityId, String userId, String workStationNo)
			throws IOException, InterruptedException {
		return checkForSpecRuleCount(testCode, vMode, facilityId, userId, workStationNo);
	}


    public Map<String, Object> getTestCodeDescFromRlTestCode(String testCode) throws IOException, InterruptedException {
        return resultEntryService.getTestCodeDesc(testCode);
    }

    public Map<String, Object> getApplyTestRules(String testCode, String specimenNo, String patientId, String vMode,
                                                 ValidationRequestDTO validationRequestDTO, InvestigationResultDTO testCodeAndGroupCode, String callingFunction)
            throws IOException, InterruptedException, ParseException {
        return applyTestRules(testCode, specimenNo, patientId, vMode, validationRequestDTO, testCodeAndGroupCode,null, callingFunction);
    }

    // GET_SECTION_DESC
    public Map<String, Object> getSectionDesc(String sectionCode, String facilityId)
            throws IOException, InterruptedException {
        String testCodeDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "section-desc", sectionCode, facilityId).toUriString();
        HttpResponse<String> testCodeDescResponse = apiService.makeApiCallForGet(testCodeDescUrl);
        return objectMapper.readValue(testCodeDescResponse.body(), new TypeReference<>() {
        });
    }

    //GET_BLOOD_RHESUS_ANTIBODY
    public Map<String, Object> getBloodRhesusAntibody() throws IOException, InterruptedException {
        String bloodRhesusAntibodyUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getPatient())
                .pathSegment("api", "patient", "blood-rhesus-antibody")
                .toUriString();
        HttpResponse<String> bloodRhesusAntibodyResponse = apiService.makeApiCallForGet(bloodRhesusAntibodyUrl);
        return objectMapper.readValue(bloodRhesusAntibodyResponse.body(), new TypeReference<>() {});
    }

    public Map<String, Object> getTestCode(String testCode, String facilityId) throws IOException, InterruptedException {
        String testCodeUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getTestbase())
                .pathSegment("api", "test-codes", "test-method", testCode, facilityId)
                .toUriString();
        HttpResponse<String> testCodeResponse = apiService.makeApiCallForGet(testCodeUrl);
        return objectMapper.readValue(testCodeResponse.body(), new TypeReference<>() {});
    }

    /**
     * WHEN_BUTTON_PRESSED Under PB_COMPUTE
     * Processes the validation request by executing reflex logic, rule derivation,
     * creating necessary record groups in Redis, and fetching the related data for the user.
     * <p>
     * The method performs the following steps:
     * <ul>
     *   <li>Retrieves blood rhesus antibody information</li>
     *   <li>Executes reflex function logic</li>
     *   <li>Executes rule derivation logic</li>
     *   <li>Creates multiple record groups in Redis with the current date</li>
     *   <li>Views reflex tests and rules</li>
     *   <li>Fetches record rows from Redis for each group</li>
     *   <li>Populates and returns a ValidateAndReflexDTO with the fetched data</li>
     * </ul>
     *
     * @param validationRequestDTO the request DTO containing validation details including userId
     * @return a {@link ValidateAndReflexDTO} containing lists of reflex tests, validation tests, rules, and check result statuses
     * @throws IOException if an I/O error occurs during processing
     * @throws InterruptedException if the thread executing the process is interrupted
     * @throws ParseException if there is an error parsing any data during processing
     */
    @Override
    public ValidateAndReflexDTO whenButtonPressed(ValidationRequestDTO validationRequestDTO, String callingFunction)
            throws IOException, InterruptedException, ParseException {
        log.info("whenButtonPressed started for userId: {}", validationRequestDTO.getUserId());
        Optional<RlRequestHeader> rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(helperService.parseLongSafe(validationRequestDTO.getSpecimenNo(), 0L), validationRequestDTO.getFacilityId());
        if (rlRequestHeader.isEmpty()) {
            log.warn("RlRequestHeader not found for specimenNo={} and facilityId={}",
                    validationRequestDTO.getSpecimenNo(), validationRequestDTO.getFacilityId());
        }
        validationRequestDTO.setRlRequestHeader(rlRequestHeader.orElse(new RlRequestHeader()));
        ValidateAndReflexDTO validateAndReflexDTO = new ValidateAndReflexDTO();
        rlFunction(validationRequestDTO);
        log.info("rlFunction executed for userId: {}", validationRequestDTO.getUserId());
        rlDerive(validationRequestDTO);
        log.info("rlDerive executed for userId: {}", validationRequestDTO.getUserId());
        recordGroupRedisService.createRecordGroup("reflex_tests_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        log.info("Created record group 'reflex_tests_rg' for userId: {}", validationRequestDTO.getUserId());
        recordGroupRedisService.createRecordGroup("validate_tests_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        log.info("Created record group 'validate_tests_rg' for userId: {}", validationRequestDTO.getUserId());
        recordGroupRedisService.createRecordGroup("rules_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        log.info("Created record group 'rules_rg' for userId: {}", validationRequestDTO.getUserId());
        recordGroupRedisService.createRecordGroup("chk_rslt_status", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        log.info("Created record group 'chk_rslt_status' for userId: {}", validationRequestDTO.getUserId());
        viewReflexTestAndRules(validationRequestDTO, callingFunction);
        log.info("viewReflexTestAndRules executed for userId: {}", validationRequestDTO.getUserId());

        List<Map<String, Object>> reflexTestsRg = recordGroupRedisService.fetchAllRecordRow("reflex_tests_rg", "Result",
                validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        List<Map<String, Object>> validateTestsRg = recordGroupRedisService.fetchAllRecordRow("validate_tests_rg",
                "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        List<Map<String, Object>> rulesRg = recordGroupRedisService.fetchAllRecordRow("rules_rg", "Result",
                validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        List<Map<String, Object>> checkResultStatusRg = recordGroupRedisService.fetchAllRecordRow("chk_rslt_status",
                "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
        log.debug("Fetched reflexTestsRg size: {}", reflexTestsRg.size());
        log.debug("Fetched validateTestsRg size: {}", validateTestsRg.size());
        log.debug("Fetched rulesRg size: {}", rulesRg.size());
        log.debug("Fetched checkResultStatusRg size: {}", checkResultStatusRg.size());
        validateAndReflexDTO.setReflexTestsRgList(reflexTestsRg);
        validateAndReflexDTO.setValidateTestRgList(validateTestsRg);
        validateAndReflexDTO.setRuleRgList(rulesRg);
        validateAndReflexDTO.setCheckResultStatusRgList(checkResultStatusRg);
        log.info("whenButtonPressed completed successfully for userId: {}", validationRequestDTO.getUserId());
        validateAndReflexDTO.setListOfTestCodes(validationRequestDTO.getListOfTestCodes());
        return validateAndReflexDTO;
    }

     boolean isChanged(RlTestResult rlTestResult, InvestigationResultDTO investigationDTO) {
        return  !nvl(rlTestResult.getNumericPrefix()).equals(nvl(investigationDTO.getNumericPrefix())) ||
                !nvl(rlTestResult.getNumericResult()).equals(nvl(investigationDTO.getNumericResult())) ||
                !nvl(rlTestResult.getResultCommentCode1()).equals(nvl(investigationDTO.getResultCommentCode1())) ||
                !nvl(rlTestResult.getResultCommentCode2()).equals(nvl(investigationDTO.getResultCommentCode2())) ||
                !nvl(rlTestResult.getResultCommentCode3()).equals(nvl(investigationDTO.getResultCommentCode3())) ||
                !nvl(rlTestResult.getResultCommentCode4()).equals(nvl(investigationDTO.getResultCommentCode4()));
    }

    private String nvl(String value) {
        return StringUtils.hasText(value) ? value : "";
    }

    @Override
    public String checkResultNullNew(String patientId, String specimenNo, String facilityId, InvestigationResultDTO testCodeAndGroupCode, String testCode, String groupTestCode) throws IOException, InterruptedException {
        return checkResultNull(patientId, specimenNo, facilityId, testCodeAndGroupCode, testCode, groupTestCode);
    }

    //rl_fuct
    public void rlFunction(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException {
        Double formulaResult = null;
        Integer vNoOfDecimal;
        int vSignificantDigit = 0;
        int vTestResult = 0;
        List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
        for(InvestigationResultDTO code : listOfTestCodes){
            Map<String, Object> testCodeDescFromRlTestCode = getTestCodeDescFromRlTestCode(code.getTestCode());
            if(!Variables.Y.equals(helperService.safeCastObjectToString(testCodeDescFromRlTestCode.get("function")))) {
                continue;
            }
            List<String> formulaFunctionByTestCode = testFunctionRepository.findFormulaFunctionByTestCode(code.getTestCode());
            for (String formulaFunction : formulaFunctionByTestCode) {
                controlBlockNdFormulaString = formulaFunction;
                checkFormulaString("RESULT", validationRequestDTO, code.getTestCode(), validationRequestDTO.getUserId(), code.getNumericResult(), null);
                formulaResult = calculateFormulaString(vTestResult, validationRequestDTO.getUserId());
            }

            if(formulaResult == null) {
                code.setNumericResult(null);
            }
            else {
                String roundDecimal = testCodeDescFromRlTestCode.get("roundDecimal").toString();
                vNoOfDecimal = Integer.parseInt(testCodeDescFromRlTestCode.get("noOfDecimals").toString());
                formulaResult = Double.valueOf(checkRoundOfDecimal(String.valueOf(formulaResult), roundDecimal, vNoOfDecimal));
                code.setNumericResult(checkSignificantDecimalDigits(formulaResult, vNoOfDecimal, vSignificantDigit));
            }
            if(code.getNumericResult() != null && new BigDecimal(code.getNumericResult()).compareTo(BigDecimal.ZERO)<0){
                code.setNumericResult(String.valueOf(Math.abs(Integer.parseInt(code.getNumericResult()))));
                code.setNumericPrefix("-");
            }
        }
    }




    //check_formula_test
     Map<String, Object> checkFormulaTestForValidate(String vOperand, String specimenNo, String facilityId, ValidationRequestDTO validationRequestDTO){
        double vTestResult = -1.0;
        String vTestFound = YesOrNoValue.NO.getValue();
        int lNumericResult = 0;
        String lNumericPrefix = null;

        List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
        for(InvestigationResultDTO value : listOfTestCodes){
            if (vOperand.equals(value.getTestCode())) {
                if(StringUtils.hasText(value.getNumericResult())){
                    vTestResult =  helperService.parseDoubleSafe(value.getNumericResult(), -1.0);
                    lNumericPrefix = value.getNumericPrefix() != null ? value.getNumericPrefix() : null;
                    if (vTestResult != -1) {
                        if ("-".equals(lNumericPrefix)) {
                            vTestResult = vTestResult * -1;
                        }
                        vTestFound = YesOrNoValue.YES.getValue();
                        break;
                    } else {
                        vTestFound = YesOrNoValue.NO.getValue();
                        break;
                    }
                }
            }
        }
        Map<String, Object> checkFormulaTestMap = new HashMap<>();
        checkFormulaTestMap.put("vTestResult", vTestResult);
        checkFormulaTestMap.put("vTestFound", vTestFound);
        return checkFormulaTestMap;
    }

    //CHECK_FORMULA_STRING
    public void checkFormulaString(String vParam, ValidationRequestDTO validationRequestDTO, String testCode, String userId, String numericResult,String formulaFunction)
            throws DataAccessException{
        int lOpenBracket= 0;
        int lCloseBracket = 0;
        int lOSquareBracket = 0;
        int lCSquareBracket = 0;
        int lCnt = 1;
        int lPos = 0;
        Double lResult = 0.0;
        String lTestCode = null;
        String lTestCodeB = null;
        String lString = null;
        String vStat = YesOrNoValue.YES.getValue();
        String lErrorText = null;
        String lExist = "N";
        String testFound = null;
        int xAlertButton = 0;
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String languageId = validationRequestDTO.getLanguageId();
        String ndFormulaFunction = formulaFunction!= null ? formulaFunction : controlBlockNdFormulaString;
        int lLength = ndFormulaFunction.length();
        while(lCnt <= lLength){
            char currentChar = ndFormulaFunction.charAt(lCnt -1);
            if (currentChar == '(') {
                lOpenBracket++;
            } else if (currentChar == ')') {
                lCloseBracket++;
            } else if (currentChar == '[') {
                lOSquareBracket++;
            } else if (currentChar == ']') {
                lCSquareBracket++;
            }
            lCnt++;
        }
        if(lOpenBracket != lCloseBracket){
            if(lOpenBracket > lCSquareBracket){
                String errorMessage = ErrorCodes.ERROR_RL7127 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7127, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7127, errorMessage);
            }
            else{
                String errorMessage = ErrorCodes.ERROR_RL7128 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7128, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7128, errorMessage);
            }
        }
        if(lOSquareBracket != lCSquareBracket){
            if(lOSquareBracket > lCSquareBracket){
                String errorMessage = ErrorCodes.ERROR_RL7129 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7129, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7129, errorMessage);
            }
            else{
                String errorMessage = ErrorCodes.ERROR_RL7130 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7130, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7130, errorMessage);
            }
        }
        lString = controlBlockNdFormulaString;
        lCnt = 1;
        List<String> testTab = new ArrayList<>();
        List<String> testTabB = new ArrayList<>();
        String vRecName = "FORMULA";
        for (int i = 1; i <= lOSquareBracket; i++) {
            int startIdx = nthIndexOf(ndFormulaFunction, "[", i);
            int endIdx = nthIndexOf(ndFormulaFunction, "]", i);
            if (startIdx != -1 && endIdx != -1) {
                lTestCode = ndFormulaFunction.substring(
                        startIdx + 1,
                        startIdx + 1 + (endIdx - startIdx - 1)
                );

                lTestCodeB = ndFormulaFunction.substring(
                        startIdx,
                        startIdx + (endIdx - startIdx + 1)
                );
            } else {
                continue;
            }
            if (i > 1) {
                for (int j = 0; j < i - 1; j++) {
                    if (!testTab.get(j).equals(lTestCode)) {
                        lExist = "N";
                    }
                    else {
                        lExist = "Y";
                        break;
                    }
                }
            }
            if ("N".equals(lExist)) {
                vStat = checkValidTest(lTestCode.trim().toUpperCase());
                if (vStat == null || vStat.equals("N") || vStat.equals("S")) {
                    break;
                } else {
                    testTab.add(lTestCode.trim().toUpperCase());
                    testTabB.add(lTestCodeB);
                }
            }
        }
        int lCount = 0;

        boolean groupExists =recordGroupRedisService.groupExists(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate()));
        if(groupExists){
            recordGroupRedisService.deleteAllRecordRow(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate()));
        }
        for (int i = 0; i < testTab.size(); i++) {
            String test = testTab.get(i);
            lCount= recordGroupRedisService.fetchAllRecordRow(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate())).size();
            Map<String, Object> row = new HashMap<>();
            row.put("Test_code", testTab.get(i));
            row.put("Test_code_b", testTabB.get(i));
            Map<String, Object> checkFormulaTest = checkFormulaTestForValidate(testTab.get(i), specimenNo, facilityId, validationRequestDTO);
            lResult = helperService.safeCastObjectToDouble(checkFormulaTest.get("vTestResult"), 0.0);
            testFound = checkFormulaTest.get("vTestFound").toString();
            row.put("TEST_result", lResult);
            recordGroupRedisService.addRowToRecordGroup(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate()), row);
        }

    }

     static int nthIndexOf(String str, String sub, int n) {
        int pos = -1;
        int fromIndex = 0;
        while (n-- > 0) {
            pos = str.indexOf(sub, fromIndex);
            if (pos == -1) return -1;
            fromIndex = pos + 1;
        }
        return pos;
    }

    //check_valid_test
     String checkValidTest(String lTestCode) {
        String vStat = rlTestCodeRepository.findStatusByTestCode(lTestCode);
        return vStat == null ? YesOrNoValue.NO.getValue() : vStat;
    }

    //calculate_formula_string
    public Double calculateFormulaString(int vTestResult, String userId){
        Double actualVTestResult = null;
        String lString = controlBlockNdFormulaString;
        String lTestCode = null;
        double lTestResult = -1.0;
        String vRecName = "FORMULA";
        String lTestCodeB = null;
        int rowCount = recordGroupRedisService.fetchAllRecordRow(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate())).size();
        List<Map<String, Object>> formula = recordGroupRedisService.fetchAllRecordRow(vRecName, "Result", userId, String.valueOf(helperService.getCurrentDate()));
        //l_string := :cntrlblk1.nd_formula_function;
        if(rowCount != 0){
            for(Map<String, Object> row : formula){
                lTestCode = row.get("Test_code") == null ? "" : row.get("Test_code").toString();
                lTestCodeB = row.get("Test_code_b") == null ? "" :row.get("Test_code_b").toString();
                lTestResult = helperService.safeCastObjectToDouble(row.get("TEST_result"), -1.0);
                if(lTestResult != -1.0){
                    lString = lString.replace(lTestCodeB, String.valueOf(lTestResult));
                }
            }
        }
        if(lString != null){
            actualVTestResult = calc(lString);
        }
        return actualVTestResult;
    }

    /**
     * Evaluates a mathematical expression represented as a string. Supports
     * conversion of square brackets to parentheses for expression grouping. Logs
     * evaluation steps and handles arithmetic exceptions such as division by zero.
     *
     * @param expression The mathematical expression to evaluate. Example: "2 + [3 *
     *                   4]"
     * @return The result of the evaluated expression as a double. Returns 0.0 if an
     *         error occurs.
     */
    @Override
    public Double calc(String expression) {

        log.debug("Received expression to evaluate: {}", expression);

        try {
            String expressionStr = expression.replaceAll("\\[([^\\]]+)\\]", "($1)");
            log.debug("Converted expression after replacing brackets: {}", expressionStr);

            Expression expressionExecution = new ExpressionBuilder(expressionStr).build();
            Double result = expressionExecution.evaluate();

            log.info("Successfully evaluated expression: {} = {}", expressionStr, result);
            return result;
        } catch (ArithmeticException e) {
            log.error("Arithmetic error in expression: {} - {}", expression, e.getMessage());
            return null; // or consider throwing a custom exception
        } catch (Exception e) {
            log.error("Unexpected error while evaluating expression: {} - {}", expression, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Updates the path review status in the record group when the list view changes.
     *
     * @param viewReflexReviewHdrDTO The DTO containing reflex review data.
     */
    @Override
    public void updatePathReviewStatusOnListChange(ViewReflexReviewHdrDTO viewReflexReviewHdrDTO) {

        if (viewReflexReviewHdrDTO == null) {
            log.warn("Input DTO viewReflexReviewHdr is null.");
            return;
        }

        String pathReview = viewReflexReviewHdrDTO.getMarkedForPathReview();
        String userPathReviewYn;

        if (pathReview != null &&
                (Objects.equals(pathReview, Variables.A) ||
                        Objects.equals(pathReview, YesOrNoValue.NO.getValue()))) {
            userPathReviewYn = YesOrNoValue.YES.getValue();
        } else {
            userPathReviewYn = YesOrNoValue.NO.getValue();
        }

        log.info("Updating record group '{}' for specimenNo={}, patientId={}, testCode={}",
                RECORD_GROUP_NAME,
                viewReflexReviewHdrDTO.getSpecimenNo(),
                viewReflexReviewHdrDTO.getPatientId(),
                viewReflexReviewHdrDTO.getTestCode());

        levelOneReviewService.updateUserInputRecGroup(
                RECORD_GROUP_NAME,
                viewReflexReviewHdrDTO.getUserId(),
                FUNCTION_NAME,
                viewReflexReviewHdrDTO.getCurrentDate(),
                viewReflexReviewHdrDTO.getSpecimenNo(),
                viewReflexReviewHdrDTO.getPatientId(),
                viewReflexReviewHdrDTO.getGroupTestCode(),
                viewReflexReviewHdrDTO.getTestCode(),
                viewReflexReviewHdrDTO.getMarkedForTechReview(),
                viewReflexReviewHdrDTO.getMarkedForPathReview(),
                DEFAULT_USER_TECH_REVIEW_YN,
                userPathReviewYn,
                MODE_PATH_REVIEW
        );

        log.info("Successfully updated path review status.");

    }


    //CHECK_ROUNDING_OF_DECIMAL
    @Override
    public String checkRoundOfDecimal(String formulaString, String roundDecimal, int vNoOfDecimal)  {
        String formulaResultOutput = formulaString;
        BigDecimal bd = new BigDecimal(Double.toString(Double.parseDouble(formulaString)));
        if (YesOrNoValue.YES.getValue().equalsIgnoreCase(roundDecimal)) {
            formulaResultOutput = bd.setScale(vNoOfDecimal, RoundingMode.HALF_UP).toString();
        }

        return formulaResultOutput;
    }

    //CHECK_SIGNIF_DECIMAL_DIGITS
    public String checkSignificantDecimalDigits(double vNumericResult, double vNoOfDecimal, int vSignificantDigits){
        String vDtlBlkNumResult;
        String tempResult = String.format("%.15f", vNumericResult).replaceAll("0+$", "").replaceAll("\\.$", "");;
        String significantPart;
        String integerPart;
        String decimalPart = "";
        int decimalPosition = tempResult.indexOf('.');
        int digit;
        String finalResult = null;
        boolean significantDigitsAppliedYn = false;
        String lPart;
        int lLength;
        if (decimalPosition > 0) {
            integerPart = tempResult.substring(0, decimalPosition);
            if (tempResult.length() > decimalPosition + 1) {
                decimalPart = tempResult.substring(decimalPosition + 1);
            }
        } else {
            integerPart = tempResult;
        }
        if (!integerPart.isEmpty()) {
            if (vSignificantDigits > 0) {
                if (integerPart.length() <= vSignificantDigits) {
                    finalResult = integerPart;
                } else {
                    significantDigitsAppliedYn = true;
                    significantPart = integerPart.substring(0, vSignificantDigits);
                    digit = Character.getNumericValue(integerPart.charAt(vSignificantDigits));
                    lPart = String.valueOf(Integer.parseInt(significantPart));
                    if (digit >= 5) {
                        significantPart = String.valueOf(Integer.parseInt(significantPart) + 1);
                    }
                    lLength = (significantPart.length() > lPart.length()) ? integerPart.length() + 1 : integerPart.length();
                    if (digit == 9) {
                        finalResult = String.format("%1$-" + lLength + "s", significantPart).replace(' ', '0');
                        if (finalResult.length() > 10) {
                            finalResult = tempResult;
                        }
                    } else {
                        finalResult = String.format("%1$-" + lLength + "s", significantPart).replace(' ', '0');
                    }
                }
            } else {
                finalResult = integerPart;
            }
            if (!decimalPart.isEmpty() && !significantDigitsAppliedYn) {
                if (vNoOfDecimal > 0) {
                    finalResult += ".";
                    if (decimalPart.length() <= vNoOfDecimal) {
                        finalResult += decimalPart;
                    } else {
                        finalResult += decimalPart.substring(0, (int) vNoOfDecimal);
                    }
                }
            }
        }
        vDtlBlkNumResult = finalResult;
        return vDtlBlkNumResult;
    }

    //RL_DERIVE
    public void rlDerive(ValidationRequestDTO validationRequestDTO){
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String sectionCode = validationRequestDTO.getSectionCode();
        String rgName = Variables.DERIVED_VALUE;
        List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
        Set<String> testCodes = listOfTestCodes.stream().map(InvestigationResultDTO::getTestCode).collect(Collectors.toSet());
        List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
        Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));
        List<String> derivedTestCodes = new ArrayList<>();
        validationRequestDTO.getListOfTestCodes().forEach(test -> {
            RlTestCode rlTestCode = testCodeMap.get(test.getTestCode());
            if(rlTestCode != null) {
                test.setRlTestCode(rlTestCode);
                if(Variables.Y.equals(rlTestCode.getDeriveResult())) {
                    derivedTestCodes.add(test.getTestCode());
                }
            }
        });

        if(!derivedTestCodes.isEmpty()) {
            createRecordGroupForDerivedValue(validationRequestDTO, rgName);
            processListOfTestCodes(validationRequestDTO, listOfTestCodes, derivedTestCodes, sectionCode, specimenNo, facilityId, rgName);
        }
    }

     void processListOfTestCodes(ValidationRequestDTO validationRequestDTO, List<InvestigationResultDTO> listOfTestCodes, List<String> derivedTestCodes, String sectionCode, String specimenNo, String facilityId, String rgName) {
        String testFound;
        String vBloodRhGroup;
        String lSetupExistsYn;
        String derivedResComm = null;
        String derivedResCommDesc = null;
        String lBloodTest = null;
        log.debug("Starting processListOfTestCodes for userId={}, specimenNo={}, facilityId={}, sectionCode={}", validationRequestDTO.getUserId(), specimenNo, facilityId, sectionCode);
        for (InvestigationResultDTO code : listOfTestCodes) {
            log.debug("Processing testCode={}", code.getTestCode());
            for (String vTestCode : derivedTestCodes) {
                if(code.getTestCode().equals(vTestCode)){
                    code.setResultCommentCode1(null);
                    code.setResultCommentDesc1(null);
                }
                testFound = YesOrNoValue.YES.getValue();
                lSetupExistsYn = YesOrNoValue.NO.getValue();
                List<DerivedResultDTO> derivedResults = rlRuleDeriveResultRepository.findDerivedResults(sectionCode, vTestCode);
                for(DerivedResultDTO c1 : derivedResults){
                    log.debug("Evaluating deriveCode={} deriveTestCode={}", c1.getDeriveCode(), c1.getDeriveTestCode());
                    lSetupExistsYn = YesOrNoValue.YES.getValue();
                    lBloodTest = vTestCode;
                    List<RuleDeriveResultCountDTO> matchingDeriveSeqNumbers = ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(c1.getDeriveCode(), sectionCode, c1.getDeriveTestCode(), specimenNo, facilityId);
                    for(RuleDeriveResultCountDTO c4 : matchingDeriveSeqNumbers){
                        log.debug("Matching deriveSeqNo={}", c4.getDeriveSeqNo());
                        List<RuleDeriveResultHdrDTO> ruleDerive = ruleDeriveResultHdrRepository.findByCriteria(c1.getDeriveCode(), sectionCode, c4.getDeriveSeqNo(), c1.getDeriveTestCode());
                        for(RuleDeriveResultHdrDTO c2 : ruleDerive){
                            log.debug("Evaluating RuleDeriveResultHdr with deriveCode={}, deriveTestCode={}, component={}", c2.getDeriveCode(), c2.getDeriveTestCode(), c2.getComponent());
                            List<RuleDeriveResultDtlDTO> ruleDeriveResult = ruleDeriveResultDtlRepository.findByCriteria(c2.getDeriveCode(), sectionCode, c2.getDeriveTestCode(), c4.getDeriveSeqNo());
                            testFound = processC3List(listOfTestCodes, specimenNo, facilityId, code, ruleDeriveResult, testFound);
                            if(YesOrNoValue.NO.getValue().equals(testFound)){
                                if(Variables.REC.equals(c2.getComponent())){
                                    derivedResComm = null;
                                }
                            } else if (YesOrNoValue.YES.getValue().equals(testFound)) {
                                if(Variables.REC.equals(c2.getComponent())){
                                    addRowToDerivedValueWhenTestFound(validationRequestDTO, c2, rgName);
                                    if(YesOrNoValue.YES.getValue().equals(lSetupExistsYn)){
                                        if(code.getResultCommentCode1() == null){
                                            derivedResComm = c2.getDeriveTestValue();
                                            derivedResCommDesc = allowableCommentCodeRepository.findResultCommentByCodes(derivedResComm, validationRequestDTO.getSectionCode(), validationRequestDTO.getLanguageId());
                                            checkColorForComment(validationRequestDTO, sectionCode, derivedResComm, code, vTestCode);
                                            break;
                                        }
                                        else if(code.getResultCommentCode1() != null){
                                            vBloodRhGroup = code.getResultCommentCode1();
                                            if(c2.getDeriveTestCode().equals(code.getResultCommentCode1())){
                                                derivedResComm = c2.getDeriveTestCode();
                                                break;
                                            }
                                            if(code.getResultCommentCode1() == null && vBloodRhGroup.equals(c2.getDeriveTestValue())){
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if(derivedResComm != null){
                            break;
                        }
                    }
                    if(derivedResComm != null){
                        break;
                    }
                }
                processBloodTest(lBloodTest, derivedResComm, derivedResCommDesc, code, lSetupExistsYn);
                log.debug("Finished processing blood test for testCode={}", code.getTestCode());
            }
        }
    }

    /**
     * Checks if a comment result matches the derived result comment and sets the notification flag accordingly
     * in the provided {@link InvestigationResultDTO} object.
     * This method retrieves a list of result comments from the {@code patientRbcPhenotypeRepository}
     * based on the given section code, test code, and language ID. It then compares each comment's result
     * with the provided {@code derivedResComm}. If a match is found, the {@code notifyYn} flag on the
     * {@code code} DTO is updated based on the 4th column (index 3) of the comment result.
     *
     * @param validationRequestDTO contains the language ID used to fetch result comments.
     * @param sectionCode          the section code to query result comments.
     * @param derivedResComm       the derived result comment to match against.
     * @param code                 the {@link InvestigationResultDTO} object to update if a match is found.
     * @param vTestCode            the test code to filter the result comments.
     */
     void checkColorForComment(ValidationRequestDTO validationRequestDTO, String sectionCode, String derivedResComm, InvestigationResultDTO code, String vTestCode) {
        List<Object[]> resultComments = patientRbcPhenotypeRepository.getResultComments(sectionCode, vTestCode, validationRequestDTO.getLanguageId(), null);
        if(!resultComments.isEmpty()){
            for (Object[] value : resultComments) {
                if (value.length == 6) {
                    String result = value[0] != null ? value[0].toString() : null;
                    if (result != null && result.equals(derivedResComm)) {
                        code.setNotifyYn(value[3] != null ? value[3].toString() : YesOrNoValue.NO.getValue());
                    }
                }
            }
        }
    }

    /**
     * Processes a list of C3-type rule derivation details to determine if any matching test conditions are met.
     *
     * <p>This method iterates through each {@link RuleDeriveResultDtlDTO} entry, checks if the test code
     * and value match any entry in the provided list of test codes, and determines whether a test is found
     * based on specific criteria.</p>
     *
     * @param listOfTestCodes   the list of investigation result DTOs to check for matching values
     * @param specimenNo        the specimen number under investigation
     * @param facilityId        the facility ID associated with the test
     * @param code              the current test result DTO being evaluated
     * @param ruleDeriveResult  the list of derived rule details (C3 conditions) to evaluate
     * @param testFound         a flag indicating whether a test has been found; may be updated during processing
     * @return                  {@code "Y"} if a matching test is found; otherwise, {@code "N"}
     */
     String processC3List(List<InvestigationResultDTO> listOfTestCodes, String specimenNo, String facilityId, InvestigationResultDTO code, List<RuleDeriveResultDtlDTO> ruleDeriveResult, String testFound) {
        log.debug("Starting processC3List with specimenNo={}, facilityId={}, currentTestCode={}", specimenNo, facilityId, code.getTestCode());
        for(RuleDeriveResultDtlDTO c3 : ruleDeriveResult){
            testFound = YesOrNoValue.NO.getValue();
            if(!code.getTestCode().equals(c3.getTestCode())){
                for (InvestigationResultDTO value : listOfTestCodes){
                    if (c3.getValue().equals(value.getResultCommentCode1()) ||
                            c3.getValue().equals(value.getResultCommentCode2()) ||
                            c3.getValue().equals(value.getResultCommentCode3()) ||
                            c3.getValue().equals(value.getResultCommentCode4())) {
                        testFound = YesOrNoValue.YES.getValue();
                        log.debug("Match found in listOfTestCodes for value={}, marking testFound=Y", c3.getValue());
                        break;
                    }
                }
            }
            if(YesOrNoValue.NO.getValue().equals(testFound)){
                break;
            }
        }
        log.debug("processC3List completed, final testFound={}", testFound);
        return testFound;
    }

    /**
     * Processes a blood test and prepares derived result comments if applicable.
     *
     * <p>This method handles logic for a given blood test, including checking setup flags and associating
     * derived result comments and descriptions. It may enrich or modify the {@code InvestigationResultDTO}
     * based on the test configuration and provided derived result data.</p>
     *
     * @param lBloodTest           the blood test code to be processed
     * @param derivedResComm       the derived result comment code associated with the test
     * @param derivedResCommDesc   the description of the derived result comment
     * @param code                 the DTO containing investigation result details to be updated
     * @param lSetupExistsYn       a flag indicating whether the test setup exists ("Y" or "N")
     */
     void processBloodTest(String lBloodTest, String derivedResComm, String derivedResCommDesc, InvestigationResultDTO code, String lSetupExistsYn) {
        if (lBloodTest != null && lBloodTest.equals(code.getTestCode()) && derivedResComm == null) {
            code.setResultCommentCode1(null);
            code.setResultCommentCode2(null);
        }

        if (YesOrNoValue.YES.getValue().equals(lSetupExistsYn) && lBloodTest != null && lBloodTest.equals(code.getTestCode())) {
            if (derivedResComm == null) {
                code.setResultCommentCode1(null);
                code.setResultCommentDesc1(null);
            } else {
                code.setResultCommentCode1(derivedResComm);
                code.setResultCommentDesc1(derivedResCommDesc);
            }
        }
    }

    /**
     * Adds a row to the derived value record group when a matching test is found.
     *
     * <p>This method extracts relevant test and result comment data from the provided
     * {@code ValidationRequestDTO} and {@code RuleDeriveResultHdrDTO} objects, and adds
     * the information as a new row in the specified Redis record group.</p>
     *
     * @param validationRequestDTO the DTO containing validation-related inputs such as user ID,
     *                             test code, group test code, and result comment codes
     * @param c2                   the rule header DTO containing details for a derived result
     * @param rgName               the name of the record group in Redis where the row should be added
     */
     void addRowToDerivedValueWhenTestFound(ValidationRequestDTO validationRequestDTO, RuleDeriveResultHdrDTO c2, String rgName) {
        Map<String, Object> addRow = new HashMap<>();
        addRow.put("derive_code", c2.getDeriveCode());
        addRow.put("derive_test_code", c2.getDeriveTestCode());
        addRow.put("derive_seq_no", c2.getDeriveSeqNo());
        addRow.put("derive_test_value", c2.getDeriveTestValue());
        addRow.put("derived_yn", YesOrNoValue.YES.getValue());
        recordGroupRedisService.addRowToRecordGroup(rgName, "Result", validationRequestDTO.getUserId(), helperService.getCurrentDate(), addRow);
    }

    /**
     * Creates a record group in Redis for a derived value based on the provided validation request.
     *
     * <p>This method is used to prepare and store derived test value configurations in the Redis
     * record group service. It uses the given {@code ValidationRequestDTO} to extract necessary details
     * and associates them with a specific record group name.</p>
     *
     * @param validationRequestDTO the DTO containing test validation parameters and metadata
     *                              (such as user ID, test codes, result comments, and configuration flags)
     * @param rgName               the name of the record group to create or update (e.g., "DERIVE", "DERIVE1")
     */
     void createRecordGroupForDerivedValue(ValidationRequestDTO validationRequestDTO, String rgName) {
        recordGroupRedisService.createRecordGroup(rgName, "Result", validationRequestDTO.getUserId(), helperService.getCurrentDate());
        Map<String, Object> newRow = new HashMap<>();
        newRow.put("derive_code", null);
        newRow.put("derive_test_code", null);
        newRow.put("derive_seq_no", null);
        newRow.put("no_of_test", null);
        newRow.put("derive_test_value", null);
        newRow.put("derived_yn", null);
        recordGroupRedisService.addRowToRecordGroup(rgName, "Result", validationRequestDTO.getUserId(), helperService.getCurrentDate(), newRow);
    }

    //CHECK_FORMULA_TEST - Under rl_derive
     String checkFormulaTest(String specimenNo, String facilityId, String vTestCode, String vComponent, String vValue){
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
                }
            }
            else {
                vTestFound = YesOrNoValue.NO.getValue();
            }
        }
        return vTestFound;
    }

    boolean isTextBlockChanged(InvestigationResultDTO testCodeAndGroupCode, Long specimenNumber) {
        int currentSize = testCodeAndGroupCode.getRlTextResultDTOList() != null ? testCodeAndGroupCode.getRlTextResultDTOList().size() : 0;
        if(currentSize == 0) return false;
        List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCodeAndGroupCode.getTestCode());
        int existingSize = existingTextResult != null ? existingTextResult.size() : 0;
        return  existingSize != currentSize;
    }

    //VIEW_REFLEX_TESTS_AND_RULES
    public void viewReflexTestAndRules(ValidationRequestDTO validationRequestDTO, String callingFunction) throws IOException, InterruptedException, ParseException {
        String mResultNullYn = null;
        String lResultChangedYn = null;
        String vDetailBlkStatus = null;
        String atrVDetailBlkStatus = null;
        String vTechStatus = null;
        String vDeltaStatus = null;
        String vQltyStatus = null;
        String vCmntStatus = null;
        String vRsltStatus = null;
        String vPathStatus = null;
        String applyTestRulevPathStatus = null;
        String vRuleReviewIndicator;
        String vRuleStatus = null;
        String vRulePathReviewType = null;
        String vRuleFailedYn = null;
        String lTechReviewYn = null;
        String lAbnReviewYn = null;
        String lNorReviewYn = null;
        String lTechReviewFailed = null;
        String lPathReviewFailed = null;
        String lUserTechReviewFailed = null;
        String lUserPathReviewFailed;
        String vRuleCode = null;
        String vRuleDesc = null;
        String vRuleCountStatus = null;
        String lRuleStatus;
        String lRulePathStatus = null;
        String lErrTxt;
        String lStatus;
        String lPathStatus;
        int xAlertButton = 0;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        Map<String, Object> testCodeDescFromRlTestCode;
        for(InvestigationResultDTO testCodeAndGroupCode : validationRequestDTO.getListOfTestCodes()){
            vPathStatus = null;
            RlTestResult testResultDetails = rlTestResultRepository.getTestResultDetails(
                    testCodeAndGroupCode.getTestCode(),
                    Long.valueOf(validationRequestDTO.getSpecimenNo()),
                    validationRequestDTO.getPatientId(),
                    testCodeAndGroupCode.getGroupCode() == null ? testCodeAndGroupCode.getTestCode(): testCodeAndGroupCode.getGroupCode()
            );
            Double calculatedNumericResult = NumericResultPrefixEvaluator.calcNumericResultBasedOnPrefix(helperService.safeCastObjectToDouble(testCodeAndGroupCode.getNumericResult(), null),testCodeAndGroupCode.getNumericPrefix());
            testCodeAndGroupCode.setCalculatedNumericResult(calculatedNumericResult == null ? null : String.valueOf(calculatedNumericResult));
            String testCode = testCodeAndGroupCode.getTestCode();
            String numResult = testCodeAndGroupCode.getNumericResult();
            String groupCode = testCodeAndGroupCode.getGroupCode();
            String ruleCode = testResultDetails.getRuleCode();
            lResultChangedYn = (testResultDetails == null || isChanged(testResultDetails, testCodeAndGroupCode) || isTextBlockChanged(testCodeAndGroupCode, helperService.parseLongSafe(specimenNo, 0L))) ? Variables.Y : Variables.N;
            log.debug("Result changed for specimenNo: {} testCode: {}, ResultChanged:{}", specimenNo, testCode, lResultChangedYn);
            mResultNullYn = checkResultNull(patientId, specimenNo, facilityId, testCodeAndGroupCode, testCode, groupCode);
            testCodeDescFromRlTestCode = getTestCodeDescFromRlTestCode(testCode);
            String status = testCodeAndGroupCode.getStatus();
            String specRuleReview = testCodeDescFromRlTestCode.get("specRuleReview") != null ? testCodeDescFromRlTestCode.get("specRuleReview").toString() : null;
            String specRulePathReview = testCodeDescFromRlTestCode.get("specRulePathReview") != null ? testCodeDescFromRlTestCode.get("specRulePathReview").toString() : null;
            String essential = testCodeDescFromRlTestCode.get("essential") != null ? testCodeDescFromRlTestCode.get("essential").toString() : null;
            String numericResult = testCodeDescFromRlTestCode.get("numericResult") != null ? testCodeDescFromRlTestCode.get("numericResult").toString() : null;
            String pathReviewYn =  testCodeDescFromRlTestCode.get("pathReview") != null ? testCodeDescFromRlTestCode.get("pathReview").toString() : null;
            String lowValueTechnician = testCodeDescFromRlTestCode.get("lowValueTechnician") != null ? testCodeDescFromRlTestCode.get("lowValueTechnician").toString() : null;
            String highValueTechnician = testCodeDescFromRlTestCode.get("highValueTechnician") != null ? testCodeDescFromRlTestCode.get("highValueTechnician").toString() : null;
            String highValueNormal = testCodeDescFromRlTestCode.get("highValueNormal") != null ? testCodeDescFromRlTestCode.get("highValueNormal").toString() : null;
            String lowValueNormal = testCodeDescFromRlTestCode.get("lowValueNormal") != null ? testCodeDescFromRlTestCode.get("lowValueNormal").toString() : null;
            Map<String, Object> addRowForValidateTestsRg = new HashMap<>();
            if(status == null || "H".equals(status)){
                lResultChangedYn = YesOrNoValue.YES.getValue();
            }
            if(YesOrNoValue.YES.getValue().equals(mResultNullYn)){
                if(YesOrNoValue.YES.getValue().equals(essential)){
                    lResultChangedYn = YesOrNoValue.NO.getValue();
                }
            }
            if(YesOrNoValue.YES.getValue().equals(lResultChangedYn)){
                vDetailBlkStatus = Variables.R;
                if(YesOrNoValue.NO.getValue().equals(mResultNullYn)){
                    addRowForValidateTestsRg.put("Specimen_no", specimenNo);
                    addRowForValidateTestsRg.put("Patient_id", patientId);
                    addRowForValidateTestsRg.put("Group_Test_code", groupCode);
                    addRowForValidateTestsRg.put("Test_code", testCode);
                    Map<String, String> preliminaryReviewMap = preliminaryReview(testCodeAndGroupCode, Variables.V, testCode, validationRequestDTO.getSectionCode(), validationRequestDTO.getFacilityId(), validationRequestDTO.getSex(), validationRequestDTO);
                    vDetailBlkStatus = preliminaryReviewMap.get("vDetailBlkStatus");
                    vTechStatus = preliminaryReviewMap.get("vTechStatus");
                    vDeltaStatus = preliminaryReviewMap.get("vDeltaStatus");
                    vQltyStatus = preliminaryReviewMap.get("vQltyStatus");
                    vCmntStatus = preliminaryReviewMap.get("vCmntStatus");
                    vRsltStatus = preliminaryReviewMap.get("vRsltStatus");
                    if ("A".equals(vDetailBlkStatus)) {
                        lTechReviewYn = YesOrNoValue.YES.getValue();
                    }
                    else{
                        Map<String, String> pathReviewMap = pathReview(Variables.V,numericResult, pathReviewYn,highValueNormal ,lowValueNormal, testCodeAndGroupCode.getCalculatedNumericResult());
                        vDetailBlkStatus = pathReviewMap.get("vDetailBlkStatus");
                        vPathStatus = pathReviewMap.get("vPathStatus");
                        if("A".equals(vPathStatus)){
                            lAbnReviewYn = YesOrNoValue.YES.getValue();
                        }
                        if(YesOrNoValue.NO.getValue().equals(vPathStatus)){
                            lNorReviewYn = YesOrNoValue.YES.getValue();
                        }
                    }
                }
                if(validationRequestDTO.getNation() == null) {
                    validationRequestDTO.setNation("");
                }
                Map<String, Object> applyTestRulesMap = applyTestRules(testCode, validationRequestDTO.getSpecimenNo(), validationRequestDTO.getPatientId(), "V", validationRequestDTO, testCodeAndGroupCode,numResult, callingFunction);
                atrVDetailBlkStatus = applyTestRulesMap.get("vDetailBlkStatus") != null ? applyTestRulesMap.get("vDetailBlkStatus").toString() : null;
                vDetailBlkStatus = vDetailBlkStatus != null ? vDetailBlkStatus : atrVDetailBlkStatus;
                vRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
                vRuleStatus = applyTestRulesMap.get("vRuleStatus") != null ? applyTestRulesMap.get("vRuleStatus").toString() : null;
                applyTestRulevPathStatus = applyTestRulesMap.get("vPathStatus") != null ? applyTestRulesMap.get("vPathStatus").toString() : null;
                vPathStatus = applyTestRulevPathStatus !=null ? applyTestRulevPathStatus : vPathStatus;
                vRulePathReviewType = applyTestRulesMap.get("vRulePathReviewType") != null ? applyTestRulesMap.get("vRulePathReviewType").toString() : null;
                int count = recordGroupRedisService.fetchAllRecordRow("rules_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate())).size();
                if(ruleCode == null) {
                    for (int i = 0; i < count; i++) {
                        Map<String, Object> dataMap = recordGroupRedisService.fetchRecordRow("rules_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), i);
                        Integer ruleRgSpecimenNo = Integer.parseInt(dataMap.getOrDefault("Specimen_no", null).toString());
                        String ruleRgPatientId = dataMap.getOrDefault("Patient_id", null).toString();
                        String ruleRgTestCode = dataMap.getOrDefault("Test_code", null).toString();
                        String ruleRgRuleCode = dataMap.getOrDefault("Rule_code", null).toString();
                        String ruleRgRuleDesc = dataMap.getOrDefault("Rule_desc", null).toString();
                        if (ruleRgRuleCode != null && !ruleRgRuleCode.isEmpty() && ruleRgTestCode.equals(testCode)) {
                            vRuleCode = ruleRgRuleCode;
                            vRuleDesc = ruleRgRuleDesc;
                            break;
                        } else {
                            vRuleCode = null;
                        }
                    }
                }
                vRuleFailedYn = null;
                if(vRuleCode != null && testResultDetails.getRuleCode() == null){
                    vRuleFailedYn = Variables.L;
                }
                if(Variables.T.equals(vRuleReviewIndicator)){
                    lTechReviewYn = YesOrNoValue.YES.getValue();
                }
                if(Variables.A.equals(vRuleReviewIndicator)){
                    lAbnReviewYn = YesOrNoValue.YES.getValue();
                }
                if(Variables.N.equals(vRuleReviewIndicator)){
                    lNorReviewYn = YesOrNoValue.YES.getValue();
                }
                if(YesOrNoValue.NO.getValue().equals(lTechReviewYn)){
                    lTechReviewFailed = YesOrNoValue.YES.getValue();
                }
                else if(YesOrNoValue.NO.getValue().equals(lAbnReviewYn)){
                    lPathReviewFailed = Variables.A;
                    lTechReviewFailed = YesOrNoValue.NO.getValue();
                }
                else if(YesOrNoValue.YES.getValue().equals(lNorReviewYn)){
                    lPathReviewFailed = YesOrNoValue.NO.getValue();
                    lTechReviewFailed = YesOrNoValue.NO.getValue();
                }
                lUserTechReviewFailed = YesOrNoValue.NO.getValue();
                lUserPathReviewFailed = YesOrNoValue.NO.getValue();
                if (YesOrNoValue.NO.getValue().equals(lTechReviewYn) && YesOrNoValue.NO.getValue().equals(lAbnReviewYn) && YesOrNoValue.NO.getValue().equals(lNorReviewYn)) {
                    if (YesOrNoValue.NO.getValue().equals(specRuleReview) && YesOrNoValue.NO.getValue().equals(specRulePathReview)) {
                        Map<String, String> checkForSpecRuleCountMap = checkForSpecRuleCount(testCode, Variables.V, facilityId, validationRequestDTO.getUserId(), validationRequestDTO.getWsNo());
                        lRuleStatus = checkForSpecRuleCountMap.get("lRuleStatus");
                        lRulePathStatus = checkForSpecRuleCountMap.get("lRulePathStatus");
                        lErrTxt = checkForSpecRuleCountMap.get("lErrTxt");
                        if(lErrTxt == null){
                            if(Variables.T.equals(lRuleStatus)){
                                vRuleCountStatus = Variables.M;
                                lTechReviewFailed = Variables.Y;
                                vDetailBlkStatus = Variables.A;
                            }
                        }
                    }
                }
                addRowForValidateTestsRg.put("Tech_Status", vTechStatus);
                addRowForValidateTestsRg.put("Delta_Status", vDeltaStatus);
                addRowForValidateTestsRg.put("Qlty_Status", vQltyStatus);
                addRowForValidateTestsRg.put("Cmnt_Status", vCmntStatus);
                addRowForValidateTestsRg.put("Rslt_Status", vRsltStatus);
                addRowForValidateTestsRg.put("Path_Status", vPathStatus);
                addRowForValidateTestsRg.put("Rule_Failed_YN", vRuleFailedYn);
                addRowForValidateTestsRg.put("Tech_Review_YN", lTechReviewFailed);
                addRowForValidateTestsRg.put("Path_Review_YN", lPathReviewFailed);
                addRowForValidateTestsRg.put("User_Tech_Review_YN", lUserTechReviewFailed);
                addRowForValidateTestsRg.put("User_Path_Review_YN", lUserPathReviewFailed);
                addRowForValidateTestsRg.put("Rule_Count_Status", vRuleCountStatus);
                addRowForValidateTestsRg.put("V_DetailBlk_Status", vDetailBlkStatus);
                recordGroupRedisService.addRowToRecordGroup("validate_tests_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), addRowForValidateTestsRg);
            }
            if(YesOrNoValue.NO.getValue().equals(lResultChangedYn)){
                lStatus = vDetailBlkStatus;
                lPathStatus = vPathStatus;
            }
            else {
                lStatus = vDetailBlkStatus;
                lPathStatus = vPathStatus;
            }
            Map<String, Object> checkResultStatusRg = new HashMap<>();
            checkResultStatusRg.put("Specimen_no", validationRequestDTO.getSpecimenNo());
            checkResultStatusRg.put("Patient_id", validationRequestDTO.getPatientId());
            checkResultStatusRg.put("Group_Test_code", groupCode);
            checkResultStatusRg.put("Test_code", testCode);
            checkResultStatusRg.put("Status", lStatus);
            checkResultStatusRg.put("Path_Status", lPathStatus);
            checkResultStatusRg.put("Essential_YN", essential);
            checkResultStatusRg.put("Result_Null_YN", mResultNullYn);
            recordGroupRedisService.addRowToRecordGroup("chk_rslt_status", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), checkResultStatusRg);
        }
    }

    //APPLY_TEST_RULES
     Map<String, Object> applyTestRules(String testCode, String specimenNo, String patientId, String vMode, ValidationRequestDTO validationRequestDTO, InvestigationResultDTO testCodeAndGroupCode, String numResult, String callingFunction) throws IOException, InterruptedException, ParseException {
        String vRuleValidYn;
        String vTechRevYn;
        String vPathRevType = null;
        String vOrderTestYn;
        String vFoundYn;
        String vUserMarker;
        String vLongDesc;
        String vRulePassYn;
        String vPrevCompPassYn;
        String vCompPassYn;
        String vPrevOper2 = null;
        boolean firstComponent;
        boolean flag;
        String detailBlkRuleCode = null;
        String lRuleTechStatus = null;
        String vExistYn = null;
        String vDetailBlkStatus = null;
        String vRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
        String vRuleStatus = null;
        String vPathStatus = null;
        String vRulePathReviewType = null;
        RlRequestHeader rlRequestHeader = validationRequestDTO.getRlRequestHeader();
        List<String> ruleCodesList = getRuleCode(testCode);
        for (String ruleCode : ruleCodesList) {
            vRuleValidYn = YesOrNoValue.YES.getValue();
            GetRuleSetupDTO ruleSetup = getRuleSetup(ruleCode,validationRequestDTO.getLanguageId());
            vTechRevYn = ruleSetup.getTecRevYn();
            vPathRevType = ruleSetup.getPathRevType();
            vOrderTestYn = ruleSetup.getOrderTestsYn();
            vFoundYn = ruleSetup.getFound();
            vUserMarker = ruleSetup.getUserMarkerCode();
            vLongDesc = ruleSetup.getLongDesc();
            vRulePassYn = Variables.Y;
            firstComponent = Boolean.TRUE;
            vPrevCompPassYn = Variables.X;
            vCompPassYn = Variables.X;
            flag = true;
            int numberOfComponents = 0;
            List<RlRuleDtlDTO> ruleDetails = getRuleDetails(ruleCode);
            for (RlRuleDtlDTO rule : ruleDetails) {
                if (rule.getTestCode().equals(testCode)) {
                    numberOfComponents += 1;
                    vPrevCompPassYn = vCompPassYn;
                    if (YesOrNoValue.YES.getValue().equals(vRuleValidYn)) {
                        vRuleValidYn = checkTestPresent(rule.getTestCode(), specimenNo, validationRequestDTO.getFacilityId());
                        if (YesOrNoValue.YES.getValue().equals(vRuleValidYn)) {
                            switch (rule.getComponent()) {
                                case Variables.AGE ->
                                        vCompPassYn = checkAge(rule.getOperator1(), rule.getValue(), patientId);
                                case Variables.SEX ->
                                        vCompPassYn = checkSex(rule.getOperator1(), rule.getValue(), validationRequestDTO.getSex());
                                case Variables.NAT ->
                                        vCompPassYn = checkNationality(rule.getOperator1(), rule.getValue(), validationRequestDTO.getNation());
                                case Variables.SRC ->
                                        vCompPassYn = checkSource(rule.getOperator1(), rule.getValue(), validationRequestDTO.getSourceCode());
                                case Variables.CLC -> {
                                    if (rlRequestHeader != null) {
                                        vCompPassYn = checkClinicalComment(rule.getOperator1(), rule.getValue(), rlRequestHeader.getRequestCommentCode1(), rlRequestHeader.getRequestCommentCode2(), rlRequestHeader.getRequestCommentCode3());
                                    } else {
                                        log.warn("rlRequestHeader is null for specimenNo {}. CLC rule for ruleCode {} will not be evaluated.", validationRequestDTO.getSpecimenNo(), ruleCode);
                                        vCompPassYn = YesOrNoValue.NO.getValue();
                                    }
                                }
                                case Variables.NRE ->
                                        vCompPassYn = checkNumericResult(rule.getTestCode(), rule.getOperator1(), rule.getValue(), specimenNo, validationRequestDTO.getFacilityId(), testCodeAndGroupCode.getNumericResult());
                                case Variables.REC ->
                                        vCompPassYn = checkResultComment(rule.getOperator1(), rule.getValue(), testCodeAndGroupCode);
                                case Variables.SMD ->
                                        vCompPassYn = checkSnomeds(rule.getTestCode(), rule.getOperator1(), rule.getValue(), validationRequestDTO);
                                case Variables.SNS ->
                                        vCompPassYn = checkSensitivities(ruleCode, rule.getTestCode(), validationRequestDTO);
                                case Variables.TXT ->
                                        vCompPassYn = checkTextBlocks(rule.getTestCode(), rule.getOperator1(), rule.getValue(), validationRequestDTO);
                            }
                        }
                        if (!firstComponent) {
                            if (flag) {
                                if (vPrevOper2 != null) {
                                    if (Variables.A.equals(vPrevOper2)) {
                                        if (YesOrNoValue.YES.getValue().equals(vPrevCompPassYn) && YesOrNoValue.YES.getValue().equals(vCompPassYn)) {
                                            vRulePassYn = YesOrNoValue.YES.getValue();
                                        } else {
                                            vRulePassYn = YesOrNoValue.NO.getValue();
                                            flag = false;
                                        }
                                    } else {
                                        if (YesOrNoValue.YES.getValue().equals(vPrevCompPassYn) || YesOrNoValue.YES.getValue().equals(vCompPassYn)) {
                                            vRulePassYn = YesOrNoValue.YES.getValue();
                                            flag = false;
                                        } else {
                                            vRulePassYn = YesOrNoValue.NO.getValue();
                                        }
                                    }
                                }
                            }
                        }
                        vPrevOper2 = rule.getOperator2();
                    }
                    firstComponent = Boolean.FALSE;
                }
            }
            if (numberOfComponents == 1) {
                vRulePassYn = vCompPassYn;
            }
            if (numberOfComponents > 0) {
                if (YesOrNoValue.YES.getValue().equals(vRuleValidYn)) {
                    if (YesOrNoValue.YES.getValue().equals(vRulePassYn)) {
                        if (Arrays.asList(Variables.R, Variables.F).contains(vMode)) {
                            testCodeAndGroupCode.setRuleCode(ruleCode);
                            if((Variables.F).equals(vMode)){
                                testCodeAndGroupCode.setReflexBeforeReleaseYn(Variables.Y);
                            }
                            if(StringUtils.hasText(vUserMarker)) {
                                insertSpecimenUserMarker(testCode, vUserMarker, validationRequestDTO);
                            }
                        }
                        RuleRgDTO ruleRgDTO = new RuleRgDTO();
                        if(YesOrNoValue.YES.getValue().equals(vOrderTestYn)){
                            if(Variables.FIRST_LEVEL_REVIEW.equals(callingFunction)) {

                            }else{
                                orderReflexTest(ruleCode, testCode, vMode, validationRequestDTO);
                                if(Variables.V.equals(vMode)){
                                    boolean reflexTestsRg =recordGroupRedisService.groupExists("reflex_tests_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
                                    if(reflexTestsRg){
                                        vExistYn = YesOrNoValue.YES.getValue();
                                    }
                                    if(YesOrNoValue.YES.getValue().equals(vExistYn)){
                                        Map<String, Object> addRowForRulesRg = new HashMap<>();
                                        addRowForRulesRg.put("Specimen_no", specimenNo);
                                        addRowForRulesRg.put("Patient_id", patientId);
                                        addRowForRulesRg.put("Test_code", testCode);
                                        addRowForRulesRg.put("Rule_code", ruleCode);
                                        addRowForRulesRg.put("Rule_desc", vLongDesc);
                                        recordGroupRedisService.addRowToRecordGroup("rules_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), addRowForRulesRg);
                                    }

                                }
                            }
                        } else {
                            if (Arrays.asList(Variables.R, Variables.V).contains(vMode)) {
                                if (Variables.V.equals(vMode)) {
                                    Map<String, Object> addRowForRulesRg = new HashMap<>();
                                    addRowForRulesRg.put("Specimen_no", specimenNo);
                                    addRowForRulesRg.put("Patient_id", patientId);
                                    addRowForRulesRg.put("Test_code", testCode);
                                    addRowForRulesRg.put("Rule_code", ruleCode);
                                    addRowForRulesRg.put("Rule_desc", vLongDesc);
                                    recordGroupRedisService.addRowToRecordGroup("rules_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), addRowForRulesRg);
                                }
                                if (YesOrNoValue.YES.getValue().equals(vTechRevYn)) {
                                    vDetailBlkStatus = Variables.A;
                                    vRuleReviewIndicator = Variables.T;
                                    vRuleStatus = Variables.L;
                                }
                                if (vPathRevType != null) {
                                    vPathStatus = vPathRevType;
                                    vRulePathReviewType = vPathRevType;
                                    vRuleStatus = Variables.L;
                                    testCodeAndGroupCode.setRuleStatus(vRuleStatus);
                                    vDetailBlkStatus = Variables.A;
                                    if (vRuleReviewIndicator == null) {
                                        vRuleReviewIndicator = vPathRevType;
                                    } else if (YesOrNoValue.NO.getValue().equals(vRuleReviewIndicator)) {
                                        vRuleReviewIndicator = vPathRevType;
                                    }
                                }
                                if (Variables.R.equals(vMode)) {
                                    if (YesOrNoValue.YES.getValue().equals(vTechRevYn)) {
                                        lRuleTechStatus = Variables.T;
                                    }
                                    insertRlRulesOnSpecimen(specimenNo, testCode, ruleCode, null, lRuleTechStatus, vRulePathReviewType, validationRequestDTO);
                                }
                            }
                        }
                    }
                }
            }
        }
        validationRequestDTO.setRuleReviewIndicator(vRuleReviewIndicator);
        testCodeAndGroupCode.setRulePathReviewType(vRulePathReviewType);
        testCodeAndGroupCode.setRuleStatus(vRuleStatus);

        Map<String, Object> applyTestRulesMap = new HashMap<>();
        applyTestRulesMap.put("vDetailBlkStatus", vDetailBlkStatus);
        applyTestRulesMap.put("vRuleReviewIndicator", vRuleReviewIndicator);
        applyTestRulesMap.put("vRuleStatus", vRuleStatus);
        applyTestRulesMap.put("vPathStatus", vPathStatus);
        applyTestRulesMap.put("vRulePathReviewType", vRulePathReviewType);
        return applyTestRulesMap;
    }

    //INSERT_SPECIMEN_USER_MARKER
    @Transactional
     void insertSpecimenUserMarker(String testCode, String vUserMarker, ValidationRequestDTO validationRequestDTO) {
        int lCount = rlSpecimenUserMarkerRepository.countBySpecimenNoAndFacilityIdAndTestCodeAndUserMarkerCode(validationRequestDTO.getSpecimenNo(), validationRequestDTO.getFacilityId(), testCode, vUserMarker);
        if (lCount == 0) {
            RLSpecimenUserMarker createRlSpecimenUserMarker = new RLSpecimenUserMarker();
            createRlSpecimenUserMarker.setOperatingFacilityId(validationRequestDTO.getFacilityId());
            createRlSpecimenUserMarker.setSpecimenNo(Long.valueOf(validationRequestDTO.getSpecimenNo()));
            createRlSpecimenUserMarker.setPatientId(validationRequestDTO.getPatientId());
            createRlSpecimenUserMarker.setTestCode(testCode);
            createRlSpecimenUserMarker.setUserMarkerCode(vUserMarker);
            createRlSpecimenUserMarker.setReportedDate(new Date());
            createRlSpecimenUserMarker.setAddedById(validationRequestDTO.getUserId());
            createRlSpecimenUserMarker.setModifiedById(validationRequestDTO.getUserId());
            createRlSpecimenUserMarker.setAddedDate(new Date());
            createRlSpecimenUserMarker.setModifiedDate(new Date());
            createRlSpecimenUserMarker.setAddedAtWsNo(validationRequestDTO.getWsNo());
            createRlSpecimenUserMarker.setAddedFacilityId(validationRequestDTO.getFacilityId());
            createRlSpecimenUserMarker.setModifiedAtWsNo(validationRequestDTO.getWsNo());
            createRlSpecimenUserMarker.setModifiedFacilityId(validationRequestDTO.getFacilityId());
            rlSpecimenUserMarkerRepository.save(createRlSpecimenUserMarker);
        }
    }

    //ORDER_REFLEX_TESTS
     void orderReflexTest(String ruleCode, String testCode, String vMode, ValidationRequestDTO validationRequestDTO) throws ParseException, IOException, InterruptedException {
        insertReflexTests(ruleCode, testCode, vMode, validationRequestDTO);
    }

    //INSERT_REFLEX_TESTS
     void insertReflexTests(String ruleCode, String testCode, String vMode, ValidationRequestDTO validationRequestDTO) throws ParseException, IOException, InterruptedException {
        List<String> ruleCodes = rlRuleRepository.findRuleCodes(testCode, ruleCode);
        for (String rule : ruleCodes) {
            List<ReflexTestDTO> reflexTestsByRuleCode = rlRuleReflexTestRepository.findReflexTestsByRuleCode(rule);
            for (ReflexTestDTO reflexTest : reflexTestsByRuleCode) {
                orderTest(reflexTest.getTestCode(), reflexTest.getBillYn(), testCode, rule, vMode, validationRequestDTO);
            }
        }
    }

    //ORDER_TEST
     void orderTest(String vTestCode, String vBillYn, String vParentTest, String vRuleCode, String vMode, ValidationRequestDTO validationRequestDTO) throws ParseException, IOException, InterruptedException {
        String vTestExistsYn = null;
        String insertYn = null;
        String vCancelledYn = null;
        String vCancelCode = null;
        String vCancelDesc = null;
        String vReflexNonPerformTestYn = null;
        String vReflexSuspendTestYn = null;
        TestCodeDTO testCodeDetails = testCodeRepository.findTestCodeDetails(vTestCode);
        String vGrpTstYn = testCodeDetails.getGroupTestYn();
        String vPatMarkYn = testCodeDetails.getPatientMarkerYn();
        int vSeqNo = testCodeDetails.getSeqNo();
        String vReferredTestYn = testCodeDetails.getReferredTestYn();
        String vInhibitYn = testCodeDetails.getInhibitReportYn();
        String patientId = validationRequestDTO.getPatientId();
        String facilityId = validationRequestDTO.getFacilityId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        if (YesOrNoValue.YES.getValue().equals(vGrpTstYn)) {
            String checkIfTestExists = rlRequestDetailsRepository.checkIfTestExists(patientId, specimenNo, vTestCode, facilityId);
            if (checkIfTestExists == null) {
                vTestExistsYn = YesOrNoValue.NO.getValue();
            }
        } else {
            RlTestResult rlTestResult = rlTestResultRepository.getTestResultDetails(vTestCode, helperService.parseLongSafe(specimenNo, null), patientId, vTestCode);
            if (ObjectUtils.isEmpty(rlTestResult)) {
                vTestExistsYn = YesOrNoValue.NO.getValue();
            }
        }
        if (YesOrNoValue.NO.getValue().equals(vTestExistsYn)) {
            if (Arrays.asList(Variables.R, Variables.F).contains(vMode)) {
                if (YesOrNoValue.YES.getValue().equals(vGrpTstYn)) {
                    insertRlDiffResultHdr(validationRequestDTO);
                }
                insertRlAnalyzerRequest(specimenNo, validationRequestDTO.getFacilityId(), validationRequestDTO.getWsNo(), validationRequestDTO.getSectionCode());
            }
            //INSERT_REQUEST_DETAIL();
            insertRequestDetail(vTestCode, vGrpTstYn, vSeqNo, vPatMarkYn, vReferredTestYn, vBillYn, vParentTest, vRuleCode, vMode, vInhibitYn, validationRequestDTO);
        }
    }

    //INSERT_RL_DIFF_RESULT_HDR
    public void insertRlDiffResultHdr(ValidationRequestDTO validationRequestDTO) {
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String patientId = validationRequestDTO.getPatientId();
        String facilityId = validationRequestDTO.getFacilityId();
        Optional<String> diffRequestFound = diffResultHeaderRepository.findRecord(patientId, specimenNo, facilityId);
        Function<LocalDateTime, Date> localDateTimeToDate = ldt -> Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        if (diffRequestFound.isEmpty()) {
            DiffResultHeader diffResultHeader = new DiffResultHeader();
            diffResultHeader.setPatientId(patientId);
            diffResultHeader.setSpecimenNo(Long.valueOf(specimenNo));
            diffResultHeader.setSpecRegdDateTime(localDateTimeToDate.apply(validationRequestDTO.getSpecimenRegisteredDate()));
            diffResultHeader.setAddedById(validationRequestDTO.getUserId());
            diffResultHeader.setAddedDate(new Date());
            diffResultHeader.setModifiedById(validationRequestDTO.getUserId());
            diffResultHeader.setModifiedDate(new Date());
            diffResultHeader.setOperatingFacilityId(facilityId);
            diffResultHeader.setAddedAtWsNo(validationRequestDTO.getWsNo());
            diffResultHeader.setAddedFacilityId(facilityId);
            diffResultHeader.setModifiedAtWsNo(validationRequestDTO.getWsNo());
            diffResultHeader.setModifiedFacilityId(facilityId);
            diffResultHeaderRepository.save(diffResultHeader);
        }
    }

    //INSERT_RL_ANALYZER_REQUESTS
     void insertRlAnalyzerRequest(String specimenNo, String facilityId, String wsNo, String sectionCode) {
        List<String> spNo = analyzerRequestRepository.findSpecimenNo(facilityId, specimenNo);
        if(spNo.isEmpty()){
            AnalyzerRequest analyzerRequest = new AnalyzerRequest();
            analyzerRequest.setSpecimenNo(specimenNo);
            analyzerRequest.setForegroundFlag("N");
            analyzerRequest.setSectionCode(sectionCode);
            analyzerRequest.setOperatingFacilityId(facilityId);
            analyzerRequest.setAddedAtWsNo(wsNo);
            analyzerRequest.setAddedFacilityId(facilityId);
            analyzerRequest.setModifiedAtWsNo(wsNo);
            analyzerRequest.setModifiedFacilityId(facilityId);
            analyzerRequestRepository.save(analyzerRequest);
        }
    }

    //INSERT_REQUEST_DETAIL
     Map<String,Object> insertRequestDetail(String vTestCode, String vGrpTstYn, int vSeqNo, String vPatMarkYn, String vReferredTestYn, String vBillYn, String vParentTest, String vRuleCode, String vMode, String vInhibitYn, ValidationRequestDTO validationRequestDTO) throws ParseException, IOException, InterruptedException {
        Map<String,Object> response = new HashMap<>();
        Double lGrossCharge = null;
        Double lNetCharge = null;
        Double lEffectiveCharge = null;
        Double lDiscountPercentage = null;
        int lLineNo = 0;
        int ndLineNum = 0;
        int ndOrderLineNum = 0;
        int lOrderLineNo = -1;
        int vMaxNum = -1;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String userId = validationRequestDTO.getUserId();
        String wsNo = validationRequestDTO.getWsNo();
        String sectionCode = validationRequestDTO.getSectionCode();
        if(Arrays.asList(Variables.R, Variables.F).contains(vMode)){
            Object[] maxLineNumbers = rlRequestDetailsRepository.findMaxLineNumbers(patientId, specimenNo, facilityId);
            if(maxLineNumbers != null) {
                Object[] obj1 = (Object[])maxLineNumbers[0];
                lLineNo = Integer.parseInt(obj1[0] != null ? obj1[0].toString() : "0");
                ndLineNum = Integer.parseInt(obj1[1] != null ? obj1[1].toString() : "0");
                ndOrderLineNum = ndLineNum;
            }
        }
        /* check_reflex_test_suspended */
        Map<String, Object> checkReflexTestSuspendedMap = resultReleaseService.checkReflexTestSuspended(facilityId, vTestCode, vGrpTstYn);
        String lReferredTestYn = checkReflexTestSuspendedMap.get("vReferredTestYn").toString();
        String vStat = checkReflexTestSuspendedMap.get("vStatus").toString();
        String vReflexSuspendTestYn = null;
        String vReflexNonPerformTestYn = null;
        if(Variables.D.equals(vStat)) {
            vReflexSuspendTestYn = Variables.Y;
        }
        if(Variables.N.equals(vStat)) {
            vReflexNonPerformTestYn = Variables.Y;
        }
        Map<String, Object> fetchFacilityParamsMap = getInternalFlags(facilityId);
        String reflexSuspTestYN = helperService.safeCastObjectToString(fetchFacilityParamsMap.get("ndSuspTestYn"));
        String reflexNonPerfmTestYn = helperService.safeCastObjectToString(fetchFacilityParamsMap.get("perfPhysInFolioYn"));
        if(Variables.D.equals(vStat) && !Variables.Y.equals(reflexSuspTestYN)) {
            vReflexSuspendTestYn = Variables.Y;
        }
        if(Variables.N.equals(vStat) && !Variables.Y.equals(reflexNonPerfmTestYn)) {
            vReflexNonPerformTestYn = Variables.Y;
        }
        String vCancelledYn = YesOrNoValue.NO.getValue();
        String vCancelCode = null;
        String vCancelDesc = null;
        String lCancelStat = null;
        if (YesOrNoValue.NO.getValue().equals(vReflexSuspendTestYn) || YesOrNoValue.NO.getValue().equals(vReflexNonPerformTestYn)) {
            /* check_cancel_cd_for_suspend_yn */
            Map<String, Object> checkCancelCdForSuspendMap = resultReleaseService.checkCancelCdForSuspend();
            vCancelCode = checkCancelCdForSuspendMap.get("cancelCode").toString();
            vCancelDesc = checkCancelCdForSuspendMap.get("longDesc").toString();
            lCancelStat = checkCancelCdForSuspendMap.get("longCancelstatus").toString();
            if (YesOrNoValue.YES.getValue().equals(lCancelStat)) {
                vCancelledYn = YesOrNoValue.YES.getValue();
            } else {
                vCancelCode = null;
                vCancelDesc = null;
                String errorMessage = ErrorCodes.ERROR_RL7034 +"- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, validationRequestDTO.getLanguageId());
                throw new BusinessException(ErrorCodes.ERROR_RL7034, errorMessage);
            }
        }
        String lBillTestYn = null;
        String lBillYn = null;
        String lShouldBillYn = null;
        String vOrderCatalog = null;
        String vDeptOnlyYn = null;
        String vTestAttributeForOrder = null;
        String LNetCharge = null;
        Double lAddlBlngFactor = null;
        Double lBaseRate = null;
        String lBlngServCode = null;
        String lServPanelInd = null;
        Double lDiscountValue = null;
        String vOrderStatusType = null;
        String lPerfPhysicianId = null;
        String ndPhysFolipYn = null;

        if (Arrays.asList(Variables.R, Variables.F).contains(vMode)) {

            ndPhysFolipYn = fetchFacilityParamsMap.get("ndPhysFoliopYn") != null ? fetchFacilityParamsMap.get("ndPhysFoliopYn").toString() : null;
            if (YesOrNoValue.YES.getValue().equals(ndPhysFolipYn)) {
                lPerfPhysicianId = resultReleaseService.getPreferredPhysicianId(null, patientId, specimenNo, vTestCode, facilityId);
            } else {
                lPerfPhysicianId = null;
            }
            lLineNo += 1;
            Map<String, Object> specDetails = rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId);
            String orderId = specDetails.get("orderId") != null ? specDetails.get("orderId").toString() : null;
            String ordTypeCode = specDetails.get("ordTypeCode") != null ? specDetails.get("ordTypeCode").toString() : null;
            String episodeNo = specDetails.get("episodeNo") != null ? specDetails.get("episodeNo").toString() : null;
            String tfrVisitNo = specDetails.get("tfrVisitNo") != null ? specDetails.get("tfrVisitNo").toString() : null;
            String consultantCode = specDetails.get("consultantCode") != null ? specDetails.get("consultantCode").toString() : null;
            String bedClassCode = specDetails.get("bedClassCode") != null ? specDetails.get("bedClassCode").toString() : null;
            String sourceCode = specDetails.get("sourceCode") != null ? specDetails.get("sourceCode").toString() : null;
            String sourceType = specDetails.get("sourceType") != null ? specDetails.get("sourceType").toString() : null;
            String specRegDate = specDetails.get("specimenRegistered") != null ? specDetails.get("specimenRegistered").toString() : null;
            String vOrderStatusCode = null;
            String vValidYn = null;
            if(lPerfPhysicianId == null) {
                lPerfPhysicianId = consultantCode;
            }
            if (orderId != null) {
                vMaxNum = resultReleaseService.rlInsertOrder("L", orderId, ordTypeCode, vTestCode, specimenNo, String.valueOf(lLineNo), validationRequestDTO.getUserId(), validationRequestDTO.getWsNo(),
                        validationRequestDTO.getFacilityId(), vBillYn);
                lOrderLineNo = vMaxNum;
                ndOrderLineNum = vMaxNum;
                if (YesOrNoValue.YES.getValue().equals(vCancelledYn)) {
                    vOrderStatusType = "4.1".equals(validationRequestDTO.getApplicationVersion()) ? "96" : "99";
                    /* RLORDUPD.check_order_status_code */
                    String[] statusCode = checkOrderStatusCode(vOrderStatusType);
                    vOrderStatusCode = statusCode[0];
                    vValidYn = statusCode[1];
                    if (YesOrNoValue.YES.getValue().equals(vValidYn)) {
                        /* RLORDUPD.update_order_line_status_can */
                        resultReleaseService.updateOrderLineStatusCan(orderId, ordTypeCode, vTestCode, vCancelDesc, vOrderStatusCode, userId, facilityId);
                    } else {
                        throw new BusinessException(
                                String.valueOf(HttpStatus.NOT_FOUND.value()),
                                ErrorCodes.ERROR_RL3244 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, validationRequestDTO.getLanguageId())
                        );
                    }
                }
            }
            if (/*:PARAMETER.P_BL_INSTALLED = 'Y'*/ YesOrNoValue.YES.getValue().equals(vBillYn) /*NVL(:headerblk.bill_yn,'N') = 'Y'*/) {
                lBillTestYn = YesOrNoValue.YES.getValue();
                Map<String, Object> headerDet = rlRequestHeaderRepository.findEpisodeType(specimenNo, facilityId);
                String episodeType = headerDet.get("episodeType") != null ? headerDet.get("episodeType").toString() : null;
                if (Variables.R.equals(episodeType) /* AND :HEADERBLK.P_CHG_POST_MODE = 'X' */) {
                    lBillTestYn = YesOrNoValue.NO.getValue();
                }
                /* GET_CATALOG_DETAILS */
                Map<String, Object> catalogDetails = resultReleaseService.getCatalogDetails(vTestCode);
                vOrderCatalog = catalogDetails.get("orderCatlogCode").toString();
                vDeptOnlyYn = catalogDetails.get("deptOnlyYn").toString();
                if (YesOrNoValue.YES.getValue().equals(vDeptOnlyYn) && YesOrNoValue.YES.getValue().equals(vInhibitYn)) {
                    vTestAttributeForOrder = "IHDP";
                }
                Map<String, Object> testDetails = getTestDetails(vTestCode, specimenNo, lBillYn, "O", lShouldBillYn, vCancelledYn, vTestAttributeForOrder, episodeNo, tfrVisitNo, consultantCode, bedClassCode, sourceCode, sourceType, specRegDate, validationRequestDTO);
                lBaseRate = testDetails.get("baseRate") != null ? Double.parseDouble(testDetails.get("baseRate").toString()) : null;
                lGrossCharge = testDetails.get("grossChargeAmount") != null ? Double.parseDouble(testDetails.get("grossChargeAmount").toString()) : null;
                lDiscountPercentage = testDetails.get("discountPercentage") != null ? Double.parseDouble(testDetails.get("discountPercentage").toString()) : null;
                lAddlBlngFactor = testDetails.get("additionalFactor") != null ? Double.parseDouble(testDetails.get("additionalFactor").toString()) : null;
                lDiscountValue = testDetails.get("discountAmount") != null ? Double.parseDouble(testDetails.get("discountAmount").toString()) : null;
                lNetCharge = testDetails.get("netChargeAmount") != null ? Double.parseDouble(testDetails.get("netChargeAmount").toString()) : null;

            } else {
                lBillTestYn = YesOrNoValue.NO.getValue();
                lBillYn = YesOrNoValue.NO.getValue();
                lShouldBillYn = YesOrNoValue.NO.getValue();
            }
            if (orderId != null && YesOrNoValue.YES.getValue().equals(lBillYn)) {
                /*
                UPDATE_ORDER_LINE_BILLED_YN(:headerblk.order_id,:headerblk.order_type_code,v_test_code,l_billed_yn,l_stat, l_serv_panel_ind,l_blng_serv_code,'N');
                 */
                updateBilledYn(orderId, ordTypeCode, vTestCode, vBillYn, vStat, validationRequestDTO.getApplicationVersion());
            }
            Function<String, String> decodeCancelledYn = input -> switch (input) {
                case "Y" -> "N";
                case "N" -> "Y";
                default -> "Y";
            };
            Map<String, Object> specimenDetails = rlRequestHeaderRepository
                    .findSpecimenDetails(validationRequestDTO.getSpecimenNo(), validationRequestDTO.getFacilityId());
            String donorSpecimenYn = specimenDetails.get("donorSpecYn") != null ? specimenDetails.get("donorSpecYn").toString() : null;

            RlRequestDetails rlRequestDetails = new RlRequestDetails();
            RlRequestDetailsId id = new RlRequestDetailsId();
            id.setSpecimenNo(Long.valueOf(specimenNo));
            id.setPatientId(patientId);
            id.setTestCode(vTestCode);
            id.setOperatingFacilityId(facilityId);
            rlRequestDetails.setId(id);
            rlRequestDetails.setGroupTestYn(vGrpTstYn);
            rlRequestDetails.setResultStatus("O");
            rlRequestDetails.setPrintYn("N");
            rlRequestDetails.setLineNo(lLineNo);
            rlRequestDetails.setOrderLineNo(lOrderLineNo);
            rlRequestDetails.setBilledYn(lBillYn);
            rlRequestDetails.setBaseRate(lBaseRate);
            rlRequestDetails.setAdditionalBillingFactor(lAddlBlngFactor);
            rlRequestDetails.setDiscountPercent(lDiscountPercentage);
            rlRequestDetails.setEffectiveCharge(lEffectiveCharge);
            rlRequestDetails.setGrossCharge(lGrossCharge);
            rlRequestDetails.setDiscountValue(lDiscountValue);
            rlRequestDetails.setNetCharge(lNetCharge);
            rlRequestDetails.setBillingServiceCode(lBlngServCode);
            rlRequestDetails.setSectionCode(sectionCode);
            rlRequestDetails.setCancelledYn(vCancelledYn);
            rlRequestDetails.setCancelledReason(vCancelDesc);
            rlRequestDetails.setAddedById(userId);
            rlRequestDetails.setModifiedById(userId);
            rlRequestDetails.setAddedDate(new Date());
            rlRequestDetails.setModifiedDate(new Date());
            rlRequestDetails.setReflexType("RR");
            rlRequestDetails.setAddedAtWorkstationNo(validationRequestDTO.getWsNo());
            rlRequestDetails.setAddedFacilityId(facilityId);
            rlRequestDetails.setModifiedAtWorkstationNo(validationRequestDTO.getWsNo());
            rlRequestDetails.setModifiedFacilityId(facilityId);
            rlRequestDetails.setOrderTestYn("N");
            rlRequestDetails.setPerformingPhysicianId(lPerfPhysicianId);
            rlRequestDetails.setBillTestYn(lBillTestYn);
            rlRequestDetails.setServicePanelIndicator(lServPanelInd);
            rlRequestDetails.setParentReflexTest(vParentTest);
            rlRequestDetails.setProcessDate(new Date());
            rlRequestDetails.setCancelCode(vCancelCode);
            rlRequestDetails.setReflexSuspendTestYn(vReflexSuspendTestYn);
            rlRequestDetails.setReflexNonPerformedTestYn(vReflexNonPerformTestYn);
            rlRequestDetails.setIncludeSuspendTestYn(decodeCancelledYn.apply(vCancelledYn));
            rlRequestDetails.setTestAttributeForOrder(vTestAttributeForOrder);
            rlRequestDetails.setDonorSpecimenYn(donorSpecimenYn);
            rlRequestDetailsRepository.save(rlRequestDetails);

            /* Update_Procedure_Coding */
            StringBuilder sb = new StringBuilder();
            resultReleaseService.updateProcedureCoding(patientId, specimenNo, vTestCode, facilityId, "Q", null, sb, "");
            if(!sb.isEmpty()) {
                response.put("alert", AlertBoxDTO.builder().code(ErrorCodes.ERROR_RL7124).message(sb.toString()));
            }
            /* INSERT_TEST_RESULT */
            Map<String,Object> testResultResponse = insertTestResult(vTestCode, vGrpTstYn, vSeqNo, vPatMarkYn, lReferredTestYn, vCancelledYn, vMode, validationRequestDTO);
            response.putAll(testResultResponse);

            /* INSERT_RL_RULES_ON_SPECIMEN */
            insertRlRulesOnSpecimen(specimenNo, vParentTest, vRuleCode, vTestCode, null, null, validationRequestDTO);
        }
        if(YesOrNoValue.NO.getValue().equals(vCancelledYn) && Variables.V.equalsIgnoreCase(vMode)) {

            //temp solution to fetch the desc for reflexTestCode
            TestCode testDetails = testCodeRepository.findTestCodeByTestCode(vTestCode);
            String longDesc = testDetails.getLongDesc();

            Map<String, Object> addRow = new HashMap<>();
            addRow.put("Specimen_no", specimenNo);
            addRow.put("Patient_id", patientId);
            addRow.put("Test_code", vParentTest);
            addRow.put("Reflex_Test_code", vTestCode);
            addRow.put("Reflex_Test_desc", longDesc);
            addRow.put("Rule_Code_Failed", vRuleCode);
            addRow.put("Reflex_Type", "RR");
            recordGroupRedisService.addRowToRecordGroup("reflex_tests_rg", "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), addRow);
        }
        Optional<String> reflexTestYn = testCodeRepository.findReflexTestYn(vTestCode);
        if(reflexTestYn.isPresent()){
            String lReflexTestYn = reflexTestYn.get();
            if(YesOrNoValue.YES.getValue().equals(lReflexTestYn) && !YesOrNoValue.YES.getValue().equals(vCancelledYn)){
                /* insert_reflex_test */
                resultReleaseService.insertReflexTest(specimenNo, vTestCode, vParentTest, String.valueOf(lLineNo), lPerfPhysicianId, vMode, vRuleCode,facilityId, userId, "clientIp", "appVersion", "languageId",wsNo, validationRequestDTO);
            }
        }
        return response;
    }

    /**
     * Get_Internal_flags
     * @param facilityId
     * @return
     */
     Map<String, Object> getInternalFlags(String facilityId) {
        Function<String, Map<String, Object>> fetchFacilityParams = value -> {
            Map<String, Object> fetchFacilityParamsMap = new HashMap<>();
            Object[] objects = rlParamForFacilityRepository.fetchFacilityParams(value);
            if(objects != null && objects.length > 0) {
                Object[] obj1 = (Object[]) objects[0];
                fetchFacilityParamsMap.put("blYn", obj1[0]);
                fetchFacilityParamsMap.put("ndSuspTestYn", obj1[1]);
                fetchFacilityParamsMap.put("perfPhysInFolioYn", obj1[2]);
                fetchFacilityParamsMap.put("ndPhysFoliopYn", obj1[3]);
            }
            return fetchFacilityParamsMap;
        };
        return  fetchFacilityParams.apply(facilityId);
    }

    //INSERT_TEST_RESULT
     Map<String,Object> insertTestResult(String vTestCode, String vGrpTstYn, int vSeqNo, String vPatMarkYn, String vReferredTestYn, String vCancelledYn, String vMode, ValidationRequestDTO validationRequestDTO) {
        String code1;
        String code2;
        String code3;
        String code4;
        String comm1;
        String comm2;
        String comm3;
        String comm4;
        int lCount = 0;
        Map<String,Object> response = new HashMap<>();
        String vStatus;
        String lCancelStat;
        String lErrorText;
        String lReflexBeforeReleaseYn = null;
        String lReflexMarkedUserId = null;
        Date lReflexMarkedDate = null;
        String lReferredTestYn;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String sectionCode = validationRequestDTO.getSectionCode();
        sectionCode = sectionCode == null ? Variables.B : sectionCode;
        String userId = validationRequestDTO.getUserId();
        if(Variables.F.equals(vMode)){
            lReflexBeforeReleaseYn = YesOrNoValue.YES.getValue();
            lReflexMarkedUserId = userId;
            lReflexMarkedDate = new Date();
        }
        String facilityId = validationRequestDTO.getFacilityId();
        String wsNo = validationRequestDTO.getWsNo();
        if(YesOrNoValue.YES.getValue().equals(vGrpTstYn)){
            lCount = rlTestDetailRepository.countByGroupTestCodeAndTestResult(vTestCode, specimenNo, facilityId);
            if(lCount == 0){
                List<TestCodeInsertTestResultDto> byGroupTestCode = testCodeRepository.findByGroupTestCode(vTestCode);
                for(TestCodeInsertTestResultDto value : byGroupTestCode){
                    Map<String, String> fetchTestCommentsMap = fetchTestComments(value.getTestCode(),sectionCode);
                    code1 = fetchTestCommentsMap.get("CD1");
                    code2 = fetchTestCommentsMap.get("CD2");
                    code3 = fetchTestCommentsMap.get("CD3");
                    code4 = fetchTestCommentsMap.get("CD4");
                    comm1 = fetchTestCommentsMap.get("CM1");
                    comm2 = fetchTestCommentsMap.get("CM2");
                    comm3 = fetchTestCommentsMap.get("CM3");
                    comm4 = fetchTestCommentsMap.get("CM4");
                    RlTestResult rlTestResult = new RlTestResult();
                    RlTestResultId id = new RlTestResultId();
                    id.setPatientId(patientId);
                    id.setGroupTestCode(vTestCode);
                    id.setTestCode(value.getTestCode());
                    id.setSpecimenNo(Long.valueOf(specimenNo));
                    id.setOperatingFacilityId(facilityId);
                    rlTestResult.setId(id);
                    rlTestResult.setSectionCode(sectionCode);
                    log.info("Sequence Number in Insert into Test result (RL_TEST_RESULT) groupSeqNo: {}, seqNo: {}", vSeqNo, Long.valueOf(value.getSeqNo()));
                    rlTestResult.setGroupSeqNo((long) vSeqNo);
                    rlTestResult.setTestSeqNo(Long.valueOf(value.getSeqNo()));
                    rlTestResult.setAddedById(userId);
                    rlTestResult.setModifiedById(userId);
                    rlTestResult.setAddedDate(new Date());
                    rlTestResult.setModifiedDate(new Date());
                    rlTestResult.setResultCommentCode1(code1);
                    rlTestResult.setResultCommentCode2(code2);
                    rlTestResult.setResultCommentCode3(code3);
                    rlTestResult.setResultCommentCode4(code4);
                    rlTestResult.setResultCommentDesc1(comm1);
                    rlTestResult.setResultCommentDesc2(comm2);
                    rlTestResult.setResultCommentDesc3(comm3);
                    rlTestResult.setResultCommentDesc4(comm4);
                    rlTestResult.setAddedAtWsNo(validationRequestDTO.getWsNo());
                    rlTestResult.setAddedFacilityId(facilityId);
                    rlTestResult.setModifiedAtWsNo(validationRequestDTO.getWsNo());
                    rlTestResult.setModifiedFacilityId(facilityId);
                    rlTestResult.setCancelled(vCancelledYn);
                    rlTestResult.setReflexBeforeRelease(lReflexBeforeReleaseYn);
                    rlTestResult.setReflexMarkedUserId(lReflexMarkedUserId);
                    rlTestResult.setReflexMarkedDate(lReflexMarkedDate);
                    rlTestResult.setDonorSpecimen(null);
                    rlTestResultRepository.save(rlTestResult);

                    /* Update_Procedure_Coding */
                    StringBuilder sb = new StringBuilder();

                    resultReleaseService.updateProcedureCoding(patientId,specimenNo, value.getTestCode(), facilityId, "R", null, sb, "");
                    if(!sb.isEmpty()) {
                        response.put("alert", AlertBoxDTO.builder().code(ErrorCodes.ERROR_RL7124).message(sb.toString()));
                    }

                    /* RL_Insert_Prompt_Result_Text : DB Procedure */
                    rlInsertPromptResultText(facilityId, specimenNo, patientId, sectionCode, vTestCode, value.getTestCode(), "RLTRESVL", validationRequestDTO);

                    if(YesOrNoValue.YES.getValue().equals(value.getPatientMarkerYn())){
                        resultReleaseService.insertMpPatientMarkers(patientId, vTestCode, userId, wsNo, facilityId);
                    }
                    if(YesOrNoValue.YES.getValue().equals(vReferredTestYn)){
                        /* insert_rl_referred_request */
                        insertRlReferredRequest(vTestCode, "Y", vCancelledYn, validationRequestDTO);
                    }
                    else{
                        lReferredTestYn = rlReferredTestCodeRepository.findReferredTestYn(facilityId, vTestCode);
                        if(YesOrNoValue.YES.getValue().equals(lReferredTestYn)){
                            /* insert_rl_referred_request */
                            insertRlReferredRequest(vTestCode, "N", vCancelledYn, validationRequestDTO);
                        }
                    }
                }
            }
        }
        else{
            Map<String, String> fetchTestCommentsMap = fetchTestComments(vTestCode, sectionCode);
            code1 = fetchTestCommentsMap.get("CD1");
            code2 = fetchTestCommentsMap.get("CD2");
            code3 = fetchTestCommentsMap.get("CD3");
            code4 = fetchTestCommentsMap.get("CD4");
            comm1 = fetchTestCommentsMap.get("CM1");
            comm2 = fetchTestCommentsMap.get("CM2");
            comm3 = fetchTestCommentsMap.get("CM3");
            comm4 = fetchTestCommentsMap.get("CM4");
            lCount = rlTestResultRepository.countBySpecimenNo(specimenNo, facilityId, vTestCode);
            if(lCount == 0){
                RlTestResult rlTestResult = new RlTestResult();
//                rlTestResult.setSpecimenNo(Long.valueOf(specimenNo));
//                rlTestResult.setPatientId(patientId);
//                rlTestResult.setTestCode(vTestCode);
//                rlTestResult.setGroupTestCode(vTestCode);
                RlTestResultId id = new RlTestResultId();
                id.setPatientId(patientId);
                id.setGroupTestCode(vTestCode);
                id.setTestCode(vTestCode);
                id.setSpecimenNo(Long.valueOf(specimenNo));
                id.setOperatingFacilityId(facilityId);
                rlTestResult.setId(id);
                rlTestResult.setSectionCode(sectionCode);
                rlTestResult.setGroupSeqNo((long) vSeqNo);
                rlTestResult.setTestSeqNo((long) vSeqNo);
                log.info("Sequence Number in Insert into Test result (RL_TEST_RESULT) groupSeqNo: {}, seqNo: {}", vSeqNo, vSeqNo);
                rlTestResult.setAddedById(userId);
                rlTestResult.setModifiedById(userId);
                rlTestResult.setAddedDate(new Date());
                rlTestResult.setModifiedDate(new Date());
                rlTestResult.setResultCommentCode1(code1);
                rlTestResult.setResultCommentCode2(code2);
                rlTestResult.setResultCommentCode3(code3);
                rlTestResult.setResultCommentCode4(code4);
                rlTestResult.setResultCommentDesc1(comm1);
                rlTestResult.setResultCommentDesc2(comm2);
                rlTestResult.setResultCommentDesc3(comm3);
                rlTestResult.setResultCommentDesc4(comm4);
                //rlTestResult.setOperatingFacilityId(facilityId);
                rlTestResult.setAddedAtWsNo(validationRequestDTO.getWsNo());
                rlTestResult.setAddedFacilityId(facilityId);
                rlTestResult.setModifiedAtWsNo(validationRequestDTO.getWsNo());
                rlTestResult.setModifiedFacilityId(facilityId);
                rlTestResult.setCancelled(vCancelledYn);
                rlTestResult.setReflexBeforeRelease(lReflexBeforeReleaseYn);
                rlTestResult.setReflexMarkedUserId(lReflexMarkedUserId);
                rlTestResult.setReflexMarkedDate(lReflexMarkedDate);
                rlTestResult.setDonorSpecimen(null);
                rlTestResultRepository.save(rlTestResult);

                StringBuilder sb = new StringBuilder();
                /* Update_Procedure_Coding */
                resultReleaseService.updateProcedureCoding(patientId,specimenNo, vTestCode, facilityId, "R", null, sb, "");
                if(!sb.isEmpty()) {
                    response.put("alert", AlertBoxDTO.builder().code(ErrorCodes.ERROR_RL7124).message(sb.toString()));
                }
                /* RL_Insert_Prompt_Result_Text : DB Procedure */
                rlInsertPromptResultText(facilityId, specimenNo, patientId, sectionCode, vTestCode, vTestCode, "RLTRESVL", validationRequestDTO);

                if(YesOrNoValue.YES.getValue().equals(vReferredTestYn)){
                    /* insert_rl_referred_request */
                    insertRlReferredRequest(vTestCode, "N", vCancelledYn, validationRequestDTO);
                }
                if(YesOrNoValue.YES.getValue().equals(vPatMarkYn)){
                    resultReleaseService.insertMpPatientMarkers(patientId, vTestCode, userId, wsNo, facilityId);
                }
            }
        }
        return response;
    }

    //FETCH_TEST_COMMENTS
     Map<String, String> fetchTestComments(String testCode, String sectionCode) {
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

    //INSERT_RL_REFERRED_REQUEST
    public void insertRlReferredRequest(String tCode, String lGroupTestYn, String vCancelledYn, ValidationRequestDTO validationRequestDTO) {
        int vCnt;
        String mTableName = "RL_REFERRED_TEST_CODE";
        Date mDate = null;
        int lCount;
        String patientId = validationRequestDTO.getPatientId();
        String userId = validationRequestDTO.getUserId();
        String wsNo = validationRequestDTO.getWsNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String sectionCode = validationRequestDTO.getSectionCode();
        ReferredRequestDto referredRequest = rlReferredTestCodeRepository.fetchReferredTestDetails(facilityId, tCode);
        String lLabCode = referredRequest.getReferredLabCode();
        String unit = referredRequest.getUnits();
        int ldTime = Math.toIntExact(referredRequest.getLeadTime());
        lCount = 1;
        LocalDateTime localDateTime = getLocalDateTime(unit, ldTime);
        if (referredRequest.getReferredLabCode() == null && referredRequest.getUnits() == null && referredRequest.getLeadTime() == null) {
            lCount = 0;
        }
        mDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        if(lCount > 0){
            vCnt = rlReferredSpecimensRepository.countReferredSpecimens(facilityId, specimenNo, tCode, sectionCode);
            if(vCnt == 0){
                RlReferredSpecimens rlReferredSpecimens = new RlReferredSpecimens();
                rlReferredSpecimens.setOperatingFacilityId(facilityId);
                rlReferredSpecimens.setReferredLabCode(lLabCode);
                rlReferredSpecimens.setTestCode(tCode);
                rlReferredSpecimens.setSectionCode(sectionCode);
                rlReferredSpecimens.setSpecimenNo(Long.valueOf(specimenNo));
                rlReferredSpecimens.setPatientId(patientId);
                rlReferredSpecimens.setGroupTestYn(lGroupTestYn);
                rlReferredSpecimens.setAddedById(userId);
                rlReferredSpecimens.setModifiedById(userId);
                rlReferredSpecimens.setAddedDate(new Date());
                rlReferredSpecimens.setModifiedDate(new Date());
                rlReferredSpecimens.setAddedAtWsNo(validationRequestDTO.getWsNo());
                rlReferredSpecimens.setAddedFacilityId(facilityId);
                rlReferredSpecimens.setModifiedAtWsNo(validationRequestDTO.getWsNo());
                rlReferredSpecimens.setModifiedFacilityId(facilityId);
                rlReferredSpecimens.setCancelledYn(vCancelledYn);
                rlReferredSpecimensRepository.save(rlReferredSpecimens);
            }
        }
    }

    /**
     * Inserts or updates a row in the Redis record group for test validation.
     * <p>
     * This method searches the Redis-backed record group named "validate_tests_rg" and block "Result"
     * for a row matching the specimen number from the provided {@link ValidateTestRgDTO}.
     * If found, it updates that row with technical review flags and saves it back to Redis.
     *
     * @param validateTestRgDTO the data transfer object containing the test validation input details.
     */
    @Override
    public void insertValidateTestsRg(ValidateTestRgDTO validateTestRgDTO) {
        log.debug("Starting insertValidateTestsRg for specimenNo: {}, userId: {}",
                validateTestRgDTO.getSpecimenNo(), validateTestRgDTO.getUserId());

        List<Map<String, Object>> fetchAllRecordRow = recordGroupRedisService.fetchAllRecordRow(
                "validate_tests_rg", "Result", validateTestRgDTO.getUserId(), helperService.getCurrentDate());

        for (int i = 0; i < fetchAllRecordRow.size(); i++) {
            Map<String, Object> allRow = fetchAllRecordRow.get(i);

            if (validateTestRgDTO.getSpecimenNo().equals(allRow.get("Specimen_no"))) {
                log.debug("Matching specimen found at index {}. Updating record...", i);

                Map<String, Object> updatedRow = new HashMap<>(allRow);
                updatedRow.put("Marked_For_Tech_Review", "Y");
                updatedRow.put("User_Tech_Review_YN", validateTestRgDTO.getUserTechReviewYn());
                updatedRow.put("User_Path_Review_YN", "N");
                updatedRow.put("Mode", "T");

                recordGroupRedisService.updateRowByIndex(
                        "validate_tests_rg",
                        "Result",
                        validateTestRgDTO.getUserId(),
                        helperService.getCurrentDate(),
                        i,
                        updatedRow
                );

                log.debug("Updated Redis row at index {}: {}", i, updatedRow);
            }
        }

        log.debug("Completed insertValidateTestsRg for specimenNo: {}", validateTestRgDTO.getSpecimenNo());
    }


    private static LocalDateTime getLocalDateTime(String unit, int ldTime) {
        Date specimenRegisteredDateTime = new Date();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(specimenRegisteredDateTime.toInstant(), ZoneId.systemDefault());
        localDateTime = switch (unit) {
            case "MON" -> localDateTime.plusMonths(ldTime);
            case "WKS" -> localDateTime.plusWeeks(ldTime);
            case "DAY" -> localDateTime.plusDays(ldTime);
            case "HRS" -> localDateTime.plusHours(ldTime);
            case "MIN" -> localDateTime.plusMinutes(ldTime);
            default -> localDateTime;
        };
        return localDateTime;
    }

    //RL_Insert_Prompt_Result_Text : DB Procedure
    public void rlInsertPromptResultText(String facilityId, String specimenNo, String patientId, String sectionCode, String groupTestCode, String testCode, String functionId, ValidationRequestDTO validationRequestDTO) {

        /* Get_Text_Block_YN */
        Function<String, TextBlockYnDto> getTextBlockYn = iTestCode -> {
            TextBlockYnDto textBlockYnByTestCode = testCodeRepository.findTextBlockYnByTestCode(iTestCode);
            return Objects.requireNonNullElseGet(textBlockYnByTestCode, () -> new TextBlockYnDto("N", null));
        };

        /* Get_Snomed_Marker_Code */
        Function<String, String> getMarkerCode = rlSnomedCodeRepository::findSnomedMarkerCodeBySnomedCode;

        String lvDuplicateExistsYn = YesOrNoValue.NO.getValue();
        int lnNextSerialNo = 0;
        int lnSnomedNextSerialNo = 0;
        String lAppErrKey = null;
        String lErrMesg = null;
        TextBlockYnDto testBlock = getTextBlockYn.apply(testCode);
        String lvTextBlockYn = testBlock.getTextBlockYn();
        String lvSnomedYn = testBlock.getSnomedYn();
        String lvSnomedMarkerCode1 = null;
        String lvSnomedMarkerCode2 = null;
        String userId = validationRequestDTO.getUserId();
        if(!YesOrNoValue.NO.getValue().equals(lvTextBlockYn)){
            List<CRsTxtDTO> cRsTxtDTOList = rlResultTextCodeRepository.fetchResultTextDetails(testCode, sectionCode);
            for(CRsTxtDTO iRec : cRsTxtDTOList){
                List<CSpecRsTxtDTO> cSpecRsTxtDTOList = rlResultTextRepository.findResultTextByFilters(patientId, specimenNo, facilityId, groupTestCode, testCode);
                for(CSpecRsTxtDTO iSpecRec : cSpecRsTxtDTOList){
                    if(iSpecRec.getResultTextCode().equals(iRec.getResultTextCode())){
                        lvDuplicateExistsYn = YesOrNoValue.YES.getValue();
                    }
                    lnNextSerialNo = Math.toIntExact(iSpecRec.getSerialNo());
                }
                lnNextSerialNo = lnNextSerialNo + 1;
                if(!YesOrNoValue.YES.getValue().equals(lvDuplicateExistsYn)){
                    RlResultText rlResultText = new RlResultText();
                    rlResultText.setOperatingFacilityId(facilityId);
                    rlResultText.setSpecimenNo(Long.valueOf(specimenNo));
                    rlResultText.setPatientId(patientId);
                    rlResultText.setGroupTestCode(groupTestCode);
                    rlResultText.setTestCode(testCode);
                    rlResultText.setResultTextCode(iRec.getResultTextCode());
                    rlResultText.setResultText(iRec.getResultText());
                    rlResultText.setHideTextYn(null);
                    rlResultText.setUserMarkerCode(null);
                    rlResultText.setCancerRegisterYn(iRec.getCancerRegisterYn());
                    rlResultText.setDiagnosisYn(iRec.getDiagnosisYn());
                    rlResultText.setSerialNo((long) lnNextSerialNo);
                    rlResultText.setAddedById(userId);
                    rlResultText.setModifiedById(userId);
                    rlResultText.setAddedDate(new Date());
                    rlResultText.setModifiedDate(new Date());
                    rlResultText.setAddedAtWsNo(validationRequestDTO.getWsNo());
                    rlResultText.setAddedFacilityId(facilityId);
                    rlResultText.setModifiedFacilityId(facilityId);
                    rlResultText.setModifiedAtWsNo(validationRequestDTO.getWsNo());
                    rlResultText.setModifiedById(facilityId);
                    rlResultTextRepository.save(rlResultText);
                }
                if(!YesOrNoValue.NO.getValue().equals(lvSnomedYn)){
                    List<CSnomedPairDTO> cSnomedPairDTOList = rlTextSnomedPairRepository.findSnomedCodesByResultTextCodeAndSectionCode(iRec.getResultTextCode(), sectionCode);
                    for(CSnomedPairDTO iSnomedPairRec : cSnomedPairDTOList){
                        lvDuplicateExistsYn = YesOrNoValue.NO.getValue();
                        List<CSpecSnomedrsDTO> cSpecSnomedrsDTOList = rlResultSnomedRepository.findResultSnomedByFilters(patientId, specimenNo, facilityId, groupTestCode, testCode);
                        for(CSpecSnomedrsDTO iSpecSnomedrs : cSpecSnomedrsDTOList){
                            if((iSpecSnomedrs.getSnomedCode().equals(iSnomedPairRec.getSnomedCode1()) && iSpecSnomedrs.getSnomedCode2().equals(iSnomedPairRec.getSnomedCode2())) ||
                                    (iSpecSnomedrs.getSnomedCode().equals(iSnomedPairRec.getSnomedCode2()) && iSpecSnomedrs.getSnomedCode2().equals(iSnomedPairRec.getSnomedCode1())))
                            {
                                lvDuplicateExistsYn = YesOrNoValue.YES.getValue();
                            }
                            lnSnomedNextSerialNo = iSpecSnomedrs.getSerialNo();
                        }
                        lnSnomedNextSerialNo = lnSnomedNextSerialNo + 1;
                        if(!YesOrNoValue.YES.getValue().equals(lvDuplicateExistsYn)){
                            lvSnomedMarkerCode1 = getMarkerCode.apply(iSnomedPairRec.getSnomedCode1());
                            lvSnomedMarkerCode2 = getMarkerCode.apply(iSnomedPairRec.getSnomedCode2());
                            RLResultSnomed rlResultSnomed = new RLResultSnomed();
                            rlResultSnomed.setOperatingFacilityId(facilityId);
                            rlResultSnomed.setSpecimenNo(Long.valueOf(specimenNo));
                            rlResultSnomed.setPatientId(patientId);
                            rlResultSnomed.setGroupTestCode(groupTestCode);
                            rlResultSnomed.setTestCode(testCode);
                            rlResultSnomed.setSnomedCode(iSnomedPairRec.getSnomedCode1());
                            rlResultSnomed.setSnomedMarkerCode1(lvSnomedMarkerCode1);
                            rlResultSnomed.setSnomedCode2(iSnomedPairRec.getSnomedCode2());
                            rlResultSnomed.setSnomedMarkerCode2(lvSnomedMarkerCode1);
                            rlResultSnomed.setSerialNo(lnNextSerialNo);
                            rlResultSnomed.setAddedById(userId);
                            rlResultSnomed.setModifiedById(userId);
                            rlResultSnomed.setAddedDate(new Date());
                            rlResultSnomed.setModifiedDate(new Date());
                            rlResultSnomed.setAddedAtWsNo(validationRequestDTO.getWsNo());
                            rlResultSnomed.setAddedFacilityId(facilityId);
                            rlResultSnomed.setModifiedAtWsNo(validationRequestDTO.getWsNo());
                            rlResultSnomed.setModifiedFacilityId(facilityId);
                            rlResultSnomedRepository.save(rlResultSnomed);
                        }
                    }
                }
            }
        }
    }

    /* GET_TEST_DETAILS */
    public Map<String, Object> getTestDetails(String vTestCode, String specimenNo, String lBillYn, String lMode, String lShouldBillYn, String vCancelledYn, String vTestAttributeForOrder, String episodeNo, String tfrVisitNo, String consultantCode, String bedClassCode, String sourceCode, String sourceType, String specRegDate,
                                              ValidationRequestDTO validationRequestDTO) throws ParseException {
        Map<String, Object> checkInstall = resultReleaseService.interfaceCheckInstall(validationRequestDTO.getFacilityId());
        String pBlInstalled = checkInstall.get("BL_INSTALLED") != null ? checkInstall.get("BL_INSTALLED").toString() : null;;
        Map<String, Object> headerDet = rlRequestHeaderRepository.findEpisodeType(validationRequestDTO.getSpecimenNo(), validationRequestDTO.getFacilityId());
        String episodeType = headerDet.get("episodeType") != null ? headerDet.get("episodeType").toString() : null;
        Map<String, Object> lamReferral = blAmReferralRepository.findChargePostingMode(validationRequestDTO.getFacilityId());
        String pChgPostMode = lamReferral.get("pChgPostMode") != null ? lamReferral.get("pChgPostMode").toString() : null;
        String linkedpatId = lamReferral.get("linkedpatId") != null ? lamReferral.get("linkedpatId").toString() : null;
        Map<String, Object> catlogDetails = resultReleaseService.getCatalogDetails(vTestCode);
        String orderCatLog = catlogDetails.get("orderCatlogCode") != null ? catlogDetails.get("orderCatlogCode").toString() : null;
        Map<String, Object> getTestDetailsMap = new HashMap<>();
        Map<String, Object> testDetails = resultReleaseService.getTestDetails(
                vTestCode,
                specimenNo,
                lBillYn,
                lMode,
                lShouldBillYn,
                vCancelledYn,
                vTestAttributeForOrder,
                "Y",
                pBlInstalled,
                episodeType,
                pChgPostMode,
                linkedpatId,
                validationRequestDTO.getPatientId(),
                validationRequestDTO.getFacilityId(),
                episodeNo,
                tfrVisitNo,
                specRegDate,
                validationRequestDTO.getLanguageId(),
                consultantCode,
                orderCatLog,
                validationRequestDTO.getUserId(),
                validationRequestDTO.getWsNo(),
                validationRequestDTO.getSectionCode()
        );
        getTestDetailsMap.put("baseRate", testDetails.get("baseRate"));
        getTestDetailsMap.put("sysMessageId", testDetails.get("sysMessageId"));
        getTestDetailsMap.put("errorText", testDetails.get("errorText"));
        getTestDetailsMap.put("baseChargeAmount", testDetails.get("baseChargeAmount"));
        getTestDetailsMap.put("grossChargeAmount", testDetails.get("grossChargeAmount"));
        getTestDetailsMap.put("discountAmount", testDetails.get("grossChargeAmount"));
        getTestDetailsMap.put("discountPercentage", testDetails.get("discountPercentage"));
        getTestDetailsMap.put("netChargeAmount", testDetails.get("netChargeAmount"));
        getTestDetailsMap.put("additionalFactor", testDetails.get("additionalFactor"));
        return getTestDetailsMap;
    }


    //INSERT_RL_RULES_ON_SPECIMEN
     void insertRlRulesOnSpecimen(String vSpecimenNo, String vTestCode, String vRuleCode,
                                         String vReflexTestCode, String vRuleTechStatus, String vRulePathStats,
                                         ValidationRequestDTO validationRequestDTO) {

        Date now = new Date();

        rlRulesOnSpecimenRepository.insertRulesOnSpecimenNative(
                validationRequestDTO.getFacilityId(),
                Long.valueOf(vSpecimenNo),
                vTestCode,
                vRuleCode,
                vReflexTestCode,
                vRuleTechStatus,
                vRulePathStats,
                null,
                validationRequestDTO.getUserId(),
                validationRequestDTO.getUserId(),
                now,
                now,
                validationRequestDTO.getWsNo(),
                validationRequestDTO.getFacilityId(),
                validationRequestDTO.getWsNo(),
                validationRequestDTO.getFacilityId()
        );
    }






    // CHECK_TEST_PRESENT
     String checkTestPresent(String testCode, String specimenNo, String facilityId)
            throws IOException, InterruptedException {
        String vRuleValidYn = YesOrNoValue.NO.getValue();
        Integer lCount = rlTestResultRepository.countTestResult(specimenNo, facilityId, testCode);
        if (lCount > 0) {
            vRuleValidYn = YesOrNoValue.YES.getValue();
        }
        return vRuleValidYn;
    }

    // CHECK_AGE
     String checkAge(String operator, String value, String patientId) throws IOException, InterruptedException {
        int years = Integer.parseInt(value.substring(0, 3));
        int months = Integer.parseInt(value.substring(4, 6));
        int days = Integer.parseInt(value.substring(7, 9));
        int ruleAgeInDays = calculateAgeInDays(years, months, days);
        int totalAgeInDays = getTotalAgeInDays(patientId);
        return switch (operator) {
            case Variables.GT ->
                    totalAgeInDays > ruleAgeInDays ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
            case Variables.LT ->
                    totalAgeInDays < ruleAgeInDays ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
            case Variables.EQ ->
                    totalAgeInDays == ruleAgeInDays ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
            default -> YesOrNoValue.NO.getValue();
        };
    }

    //CHECK_SEX
     String checkSex(String operator, String value, String ndSex) {
        String passYn = Variables.G.equals(value) ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
        switch (operator) {
            case Variables.EQ -> {
                if (value.equals(ndSex)) {
                    passYn = YesOrNoValue.YES.getValue();
                }
            }
            case Variables.NE -> {
                if (!operator.equals(value)) {
                    passYn = YesOrNoValue.YES.getValue();
                }
            }
        }
        return passYn;
    }

    // CHECK_NATIONALITY
     String checkNationality(String operator, String value, String nation) {
        String passYn = YesOrNoValue.NO.getValue();
        if (Variables.EQ.equals(operator)) {
            if (value.equals(nation)) {
                passYn = YesOrNoValue.YES.getValue();
            }
        } else {
            if (!value.equals(nation)) {
                passYn = YesOrNoValue.YES.getValue();
            }
        }

        return passYn;
    }

    // CHECK_SOURCE
     String checkSource(String operator, String value, String sourceCode) {
        String passYn = YesOrNoValue.NO.getValue();
        if (Variables.EQ.equals(operator)) {
            if (value.equals(sourceCode)) {
                passYn = YesOrNoValue.YES.getValue();
            }
        } else {
            if (!value.equals(sourceCode)) {
                passYn = YesOrNoValue.YES.getValue();
            }
        }
        return passYn;
    }

    //CHECK_CLINICAL_COMMENT
     String checkClinicalComment(String operator, String value, String requestCommentCode1, String requestCommentCode2, String requestCommentCode3) {
        String passYn = YesOrNoValue.NO.getValue();
        String code1 = (requestCommentCode1 != null) ? requestCommentCode1 : Variables.ZYXW;
        String code2 = (requestCommentCode2 != null) ? requestCommentCode2 : Variables.ZYXW;
        String code3 = (requestCommentCode3 != null) ? requestCommentCode3 : Variables.ZYXW;
        if (Variables.EQ.equals(operator)) {
            if (value.equals(code1) || value.equals(code2) || value.equals(code3)) {
                passYn = YesOrNoValue.YES.getValue();
            }
        } else {
            if (!value.equals(code1) && !value.equals(code2) && !value.equals(code3)) {
                passYn = YesOrNoValue.YES.getValue();
            }
        }

        return passYn;
    }

    // CHECK_NUMERIC_RESULT
     String checkNumericResult(String testCode, String operator, String value, String specimenNo,
                                      String facilityId, String numResult) throws IOException, InterruptedException {
        String passYn = YesOrNoValue.NO.getValue();
        String numericResultUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
                .pathSegment("api", "rl-test-results", "numeric-result", specimenNo, facilityId, testCode)
                .toUriString();
        HttpResponse<String> numericResultResponse = apiService.makeApiCallForGet(numericResultUrl);
        String numericResult = numericResultResponse.body();
        numericResult = numericResult == null || numericResult.isEmpty() ? "0" : numericResult;
        if(numResult!= null && !numResult.isEmpty()){
            double numericResultValue = Double.parseDouble(numResult);
            double valueToCompare = Double.parseDouble(value);
            switch (operator) {
                case Variables.EQ -> {
                    if (numericResultValue == valueToCompare) {
                        passYn = YesOrNoValue.YES.getValue();
                    }
                }
                case Variables.NE -> {
                    if (numericResultValue != valueToCompare) {
                        passYn = YesOrNoValue.YES.getValue();
                    }
                }
                case Variables.GT -> {
                    if (numericResultValue > valueToCompare) {
                        passYn = YesOrNoValue.YES.getValue();
                    }
                }
                case Variables.LT -> {
                    if (numericResultValue < valueToCompare) {
                        passYn = YesOrNoValue.YES.getValue();
                    }
                }
            }
        }

        return passYn;
    }

    //CHECK_RESULT_COMMENTS
     String checkResultComment(String operator, String value, InvestigationResultDTO testCodeAndGroupCode) {
        String vPassYn = YesOrNoValue.NO.getValue();
        String vCode1 = testCodeAndGroupCode.getResultCommentCode1();
        String vCode2 = testCodeAndGroupCode.getResultCommentCode2();
        String vCode3 = testCodeAndGroupCode.getResultCommentCode3();
        String vCode4 = testCodeAndGroupCode.getResultCommentCode4();
        if (vCode1 != null || vCode2 != null || vCode3 != null || vCode4 != null) {
            if (Variables.EQ.equals(operator)) {
                if (value.equalsIgnoreCase(vCode1 != null ? vCode1 : Variables.ZYXW) ||
                        value.equalsIgnoreCase(vCode2 != null ? vCode2 : Variables.ZYXW) ||
                        value.equalsIgnoreCase(vCode3 != null ? vCode3 : Variables.ZYXW) ||
                        value.equalsIgnoreCase(vCode4 != null ? vCode4 : Variables.ZYXW)) {
                    vPassYn = YesOrNoValue.YES.getValue();
                }
            } else {
                if (!value.equalsIgnoreCase(vCode1 != null ? vCode1 : Variables.ZYXW) &&
                        !value.equalsIgnoreCase(vCode2 != null ? vCode2 : Variables.ZYXW) &&
                        !value.equalsIgnoreCase(vCode3 != null ? vCode3 : Variables.ZYXW) &&
                        !value.equalsIgnoreCase(vCode4 != null ? vCode4 : Variables.ZYXW)) {
                    vPassYn = YesOrNoValue.YES.getValue();
                }
            }
        }
        return vPassYn;
    }

    //CHECK_SNOMEDS
     String checkSnomeds(String testCode, String operator, String value, ValidationRequestDTO validationRequestDTO) {
        String vPassYn = YesOrNoValue.NO.getValue();
        int neFlag = 0;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        List<Object[]> snomedCodesList = rlResultSnomedRepository.findSnomedCodes(patientId, specimenNo, facilityId, testCode);
        String snomedCode1;
        String snomedCode2;
        for (Object[] snomedCode : snomedCodesList) {
            snomedCode1 = snomedCode[0].toString();
            snomedCode2 = snomedCode[1].toString();
            if (Variables.EQ.equals(operator)) {
                if (value.equals(snomedCode1) || value.equals(snomedCode2)) {
                    vPassYn = YesOrNoValue.YES.getValue();
                }
            } else {
                if (neFlag == 0) {
                    if (!value.equals(snomedCode1) || !value.equals(snomedCode2)) {
                        vPassYn = YesOrNoValue.YES.getValue();
                    } else {
                        neFlag = 1;
                        vPassYn = YesOrNoValue.NO.getValue();
                    }
                }
            }
        }
        return vPassYn;
    }

    //CHECK_SENSITIVITIES
     String checkSensitivities(String ruleCode, String testCode, ValidationRequestDTO validationRequestDTO) {
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        List<Object[]> organismDetails = ruleOrganismDtlRepository.findRuleOrganisms(ruleCode, testCode);
        List<Object[]> resultOrganisms = resultRepository.findOrganisms(patientId, specimenNo, facilityId, testCode);
        List<Object[]> resultOrganismDetails = resultRepository.findOrganismDetails(patientId, specimenNo, facilityId, testCode);
        String vPassYn = null;
        String lPrevOperator1 = null;
        String lPrevOperator2 = null;
        String lPassYn = null;
        for (Object[] resultOrganism : resultOrganisms) {
            for (Object[] organismDetail : organismDetails) {
                boolean organismExists = resultOrganisms.stream()
                        .anyMatch(ro -> ro[0].equals(organismDetail[0]) && ro[1].equals(organismDetail[1]));

                if (!organismExists) {
                    if (Variables.A.equals(lPrevOperator1) || Variables.A.equals(organismDetail[2])) {
                        vPassYn = YesOrNoValue.NO.getValue();
                    }
                } else {
                    vPassYn = YesOrNoValue.YES.getValue();
                }

                if (YesOrNoValue.YES.getValue().equals(vPassYn)) {
                    List<Object[]> sensitivityDetails = sensitivityDTlRepository.findRuleSensitivities(ruleCode, testCode, (String) organismDetail[0], (String) organismDetail[1]);

                    for (Object[] sensitivityDetail : sensitivityDetails) {
                        boolean sensitivityExists = resultOrganismDetails.stream()
                                .anyMatch(rod -> rod[0].equals(organismDetail[0]) && rod[1].equals(organismDetail[1]) && rod[2].equals(sensitivityDetail[0]) &&
                                        (Variables.EQ.equals(sensitivityDetail[1]) ? rod[3].equals(sensitivityDetail[2]) : !rod[3].equals(sensitivityDetail[2])));

                        if (!sensitivityExists) {
                            if (Variables.A.equals(lPrevOperator2) || Variables.A.equals(sensitivityDetail[3])) {
                                lPassYn = YesOrNoValue.NO.getValue();
                            }
                        } else {
                            lPassYn = YesOrNoValue.YES.getValue();
                        }

                        if (YesOrNoValue.NO.getValue().equals(lPassYn) && (Variables.A.equals(lPrevOperator2) || Variables.A.equals(sensitivityDetail[3]))) {
                            break;
                        }
                        lPrevOperator2 = (String) sensitivityDetail[3];
                    }
                }

                if (YesOrNoValue.NO.getValue().equals(vPassYn) || YesOrNoValue.NO.getValue().equals(lPassYn)) {
                    if (Variables.A.equals(lPrevOperator1) || Variables.A.equals(organismDetail[2])) {
                        return YesOrNoValue.NO.getValue();
                    }
                }
                lPrevOperator1 = (String) organismDetail[2];
            }
        }
        return lPassYn != null ? lPassYn : vPassYn;
    }

    //CHECK_TEXT_BLOCKS
     String checkTextBlocks(String testCode, String operator, String value, ValidationRequestDTO validationRequestDTO) {
        String vPassYn = YesOrNoValue.NO.getValue();
        int neFlag = 0;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        List<String> resultTextCodesList = rlResultTextRepository.findResultTextCodes(patientId, specimenNo, facilityId, testCode);
        for (String resultText : resultTextCodesList) {
            if (Variables.EQ.equals(operator)) {
                if (value.equals(resultText)) {
                    vPassYn = YesOrNoValue.YES.getValue();
                }
            } else {
                if (neFlag == 0) {
                    if (!operator.equals(resultText)) {
                        vPassYn = YesOrNoValue.YES.getValue();
                    } else {
                        neFlag = 1;
                        vPassYn = YesOrNoValue.NO.getValue();
                    }
                }
            }
        }
        return vPassYn;
    }

     int getTotalAgeInDays(String patientId) throws IOException, InterruptedException {
        String totalAgeInDaysUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                .pathSegment("api", "test-codes", "getTotalDaysFromDOB").queryParam(patientId).toUriString();
        HttpResponse<String> totalAgeInDaysResponse = apiService.makeApiCallForGet(totalAgeInDaysUrl);
        return Integer.parseInt(totalAgeInDaysResponse.body());
    }

    //CALC_AGE_IN_DAYS
    public int calculateAgeInDays(int years, int months, int days) {
        int totalAgeInDays = 0;
        totalAgeInDays += (Math.max(years, 0)) * 365;
        totalAgeInDays += (Math.max(months, 0)) * 30;
        totalAgeInDays += (Math.max(days, 0));
        return totalAgeInDays;
    }

    //Procedure : GET_RULE_SETUP
     GetRuleSetupDTO getRuleSetup(String ruleCode,String languageId) {
        GetRuleSetupDTO ruleSetupList = rlRuleLangRepository.findRuleLangByRuleCodeAndLanguageId(ruleCode, languageId);
        if (ruleSetupList == null) {
            GetRuleSetupDTO dto = new GetRuleSetupDTO();
            dto.setFound(Variables.N);
            return dto;
        }
        return ruleSetupList;
    }

     List<String> getRuleCode(String testCode) {
        return rlTestRuleRepository.findRuleCodesByTestCode(testCode);
    }

     List<RlRuleDtlDTO> getRuleDetails(String ruleCode) {
        return rlRuleDtlRepository.findByRuleCodeOrdered(ruleCode);
    }

    //CHECK_PREVIOUS_RESULT
    public String checkPreviousResult(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException {
        String vSTat = null;
        String lOrgResultFinalYn = checkOrganismResultFinalYn(patientId, specimenNo, facilityId, testCode, groupTestCode);
        vSTat = "N".equals(lOrgResultFinalYn) ? "N" : "Y";
        return vSTat;
    }

    //CHECK_RESULT_NULL
    @Override
    public String   checkResultNull(String patientId, String specimenNo, String facilityId, InvestigationResultDTO testCodeAndGroupCode, String testCode, String groupTestCode) throws IOException, InterruptedException {
        String numericPrefix =  testCodeAndGroupCode.getNumericPrefix() == null ? "": testCodeAndGroupCode.getNumericPrefix();
        String numericResult = testCodeAndGroupCode.getNumericResult();
        String resultCommentCode1 = testCodeAndGroupCode.getResultCommentCode1();
        String resultCommentCode2 = testCodeAndGroupCode.getResultCommentCode2();
        String resultCommentCode3 = testCodeAndGroupCode.getResultCommentCode3();
        String resultCommentCode4 = testCodeAndGroupCode.getResultCommentCode4();
        String resultCommentDesc1 = testCodeAndGroupCode.getResultCommentDesc1();
        String resultCommentDesc2 = testCodeAndGroupCode.getResultCommentDesc2();
        String resultCommentDesc3 = testCodeAndGroupCode.getResultCommentDesc3();
        String resultCommentDesc4 = testCodeAndGroupCode.getResultCommentDesc4();
        String lOrgResultFinalYn = null;
        String mSecResultNullYn = checkSecondaryResultNull(patientId, specimenNo, facilityId, testCode, groupTestCode);
        if(Variables.Y.equals(mSecResultNullYn)) {
            mSecResultNullYn = testCodeAndGroupCode.getRlTextResultDTOList() == null || testCodeAndGroupCode.getRlTextResultDTOList().isEmpty() ? Variables.Y : Variables.N;
        }
        String vStat = null;
        Predicate<String> textNotPresent = (value) -> !StringUtils.hasText(value);
        if (YesOrNoValue.NO.getValue().equals(mSecResultNullYn)) {
            vStat = YesOrNoValue.NO.getValue();
        } else {
            if ((textNotPresent.test(numericPrefix)) &&
                    (textNotPresent.test(numericResult)) && textNotPresent.test(resultCommentCode1) &&
                    textNotPresent.test(resultCommentCode2) && textNotPresent.test(resultCommentCode3) &&
                    textNotPresent.test(resultCommentCode4)  && textNotPresent.test(resultCommentDesc1) &&
                    textNotPresent.test(resultCommentDesc2)  && textNotPresent.test(resultCommentDesc3) && textNotPresent.test(resultCommentDesc4)) {
                vStat = YesOrNoValue.YES.getValue();
            } else {
                vStat = YesOrNoValue.NO.getValue();
            }
        }
        lOrgResultFinalYn = YesOrNoValue.NO.getValue();
        lOrgResultFinalYn = checkOrganismResultFinalYn(patientId, specimenNo, facilityId, testCode, groupTestCode);
        if (YesOrNoValue.NO.getValue().equals(lOrgResultFinalYn)) {
            vStat = YesOrNoValue.YES.getValue();
        } else if (YesOrNoValue.YES.getValue().equals(lOrgResultFinalYn)) {
            vStat = YesOrNoValue.NO.getValue();
        }
        return vStat;
    }

     Map<String, String> getCheckSecondaryResultNullValues(String testCode) throws IOException, InterruptedException {
        Map<String, Object> testCodeDescFromRlTestCode = getTestCodeDescFromRlTestCode(testCode);
        Map<String, String> valueMap = new HashMap<>();
        valueMap.put("cultureTest", testCodeDescFromRlTestCode.get("cultureTest")!=null?testCodeDescFromRlTestCode.get("cultureTest").toString():null);
        valueMap.put("snomed", testCodeDescFromRlTestCode.get("snomed")!=null?testCodeDescFromRlTestCode.get("snomed").toString():null);
        valueMap.put("textBlock", testCodeDescFromRlTestCode.get("textBlock")!=null?testCodeDescFromRlTestCode.get("textBlock").toString():null);
        return valueMap;
    }

    //CHECK_SECONDARY_RESULT_NULL
    @Override
    public String checkSecondaryResultNull(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException {
        int vCount = 0;
        int lOrgCount = 0;
        Map<String, String> checkSecondaryResultNullValues = getCheckSecondaryResultNullValues(testCode);
        String cultureTestYn = checkSecondaryResultNullValues.get("cultureTest");
        String snomed = checkSecondaryResultNullValues.get("snomed");
        String textBlock = checkSecondaryResultNullValues.get("textBlock");
        String vNullYn = YesOrNoValue.YES.getValue();
        if (YesOrNoValue.YES.getValue().equals(cultureTestYn)) {
            vCount = resultOrganismRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
            if (vCount == 0) {
                resultOrganismDetailRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
            }
            lOrgCount = vCount;
        }
        if (YesOrNoValue.YES.getValue().equals(snomed)) {
            if (vCount == 0) {
                vCount = rlResultSnomedRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
            }
        }
        if (YesOrNoValue.YES.getValue().equals(textBlock)) {
            if (vCount == 0) {
                vCount = rlResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
            }
            if (vCount == 0) {
                vCount = oleResultTextRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
            }
        }
        if (vCount > 0) {
            vNullYn = YesOrNoValue.NO.getValue();
        }
        if (lOrgCount > 0) {
            vNullYn = YesOrNoValue.YES.getValue();
        }
        return vNullYn;
    }

    //CHECK_ORGANISM_RESULT_FINAL_YN
     String checkOrganismResultFinalYn(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException {
        String vFinalYn = null;
        int vCount = 0;
        Map<String, String> checkSecondaryResultNullValues = getCheckSecondaryResultNullValues(testCode);
        String cultureTestYn = checkSecondaryResultNullValues.get("cultureTest");
        String resultReleaseTypeInd = rlRequestHeaderRepository.findReleaseTypeIndById(Long.valueOf(specimenNo));
        String releaseType = resultReleaseTypeInd != null ? resultReleaseTypeInd : "S";
        if (YesOrNoValue.YES.getValue().equals(cultureTestYn)) {
            vCount = resultOrganismRepository.countByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
        }
        if (vCount == 0) {
            vFinalYn = Variables.X;
        }
        String expectedValue = resultReleaseTypeInd == null ? releaseType : resultReleaseTypeInd;
        if (vCount > 0 && !Variables.F.equals(expectedValue)) {
            vFinalYn = YesOrNoValue.NO.getValue();
        } else if (Variables.F.equals(expectedValue) && vCount > 0) {
            vFinalYn = YesOrNoValue.YES.getValue();
        }
        return vFinalYn;
    }

    //CHECK_FOR_SPEC_RULE_COUNT

  public Map<String, String> checkForSpecRuleCount(String testCode, String vMode, String facilityId, String userId, String wsNo) throws IOException, InterruptedException {

        Map<String, Object> testCodeDescFromRlTestCode = getTestCodeDescFromRlTestCode(testCode);
        int specRuleCount = Integer.parseInt(testCodeDescFromRlTestCode.get("specRuleCount").toString());
        String specRuleReview = testCodeDescFromRlTestCode.get("specRuleReview").toString();
        String specRulePathReview = testCodeDescFromRlTestCode.get("specRuleReview").toString();
        String lRuleStatus = null;
        String lRulePathStatus = null;
        String lErrTxt = null;
        int lSPecRuleCount = -1;
        int lCurrRuleCount;
        int mirrorNdSpecTestRuleCount = 0;
        lSPecRuleCount = Variables.R.equals(vMode) ?
                specimenRuleValidationRepository.findSpecRuleCountWithVMode(testCode, facilityId) :
                specimenRuleValidationRepository.findSpecRuleCount(testCode, facilityId);
        if ((lSPecRuleCount != -1 && specRuleCount <= lSPecRuleCount + 1) || (specRuleCount == 1)) {
            if (YesOrNoValue.YES.getValue().equals(specRuleReview)) {
                if (Variables.R.equals(vMode)) {
                    //:mirror.ND_SPEC_TEST_RULE_COUNT := (l_spec_rule_count + 1);
                    mirrorNdSpecTestRuleCount = lSPecRuleCount + 1;
                }
                lRuleStatus = Variables.T;
            }
            if (YesOrNoValue.YES.getValue().equals(specRulePathReview)) {
                lRulePathStatus = specRulePathReview;
            }
            if (Variables.R.equals(vMode)) {
                lErrTxt = updateRuleValidation(testCode, 0, facilityId);
            }
        } else {
            if (Variables.R.equals(vMode)) {
                lErrTxt = updateRuleValidation(testCode, lSPecRuleCount + 1, facilityId);
            }
        }
        if (lSPecRuleCount == -1) {
            lCurrRuleCount = 1;
            if (specRuleCount == 1) {
                lCurrRuleCount = 0;
                if (YesOrNoValue.YES.getValue().equals(specRuleReview)) {
                    lRuleStatus = Variables.T;
                }
                if (YesOrNoValue.YES.getValue().equals(specRulePathReview)) {
                    lRulePathStatus = specRulePathReview;
                }
            }
            if (Variables.R.equals(vMode)) {
                insRlSpecimenRuleValidation(testCode, lCurrRuleCount, userId, facilityId, wsNo);
            }
        }
        Map<String, String> checkForSpecRuleCount = new HashMap<>();
        checkForSpecRuleCount.put("lRuleStatus", lRuleStatus);
        checkForSpecRuleCount.put("lRulePathStatus", lRulePathStatus);
        checkForSpecRuleCount.put("lErrTxt", lErrTxt);
        return checkForSpecRuleCount;
    }

    //UPDATE_RULE_VALIDATION_COUNT
     String updateRuleValidation(String testCode, int vCount, String facilityId) {
        String lErrTxt = null;
        try {
            specimenRuleValidationRepository.updateSpecRuleCount(vCount, testCode, facilityId);
        } catch (Exception e) {
            lErrTxt = "Error updating RL_SPECIMEN_RULE_VALIDATION, Test=" + testCode + "," + e.getMessage();
        }
        return lErrTxt;
    }

    //INS_RL_SPECIMEN_RULE_VALIDATN
     void insRlSpecimenRuleValidation(String testCode, int lCurrRuleCount, String userId, String facilityId, String workStationNo) {
        SpecimenRuleValidation specimenRuleValidation = new SpecimenRuleValidation();
        SpecimenRuleValidationId specimenRuleValidationId = new SpecimenRuleValidationId();
        specimenRuleValidationId.setTestCode(testCode);
        specimenRuleValidationId.setOperatingFacilityId(facilityId);
        specimenRuleValidation.setId(specimenRuleValidationId);
        specimenRuleValidation.setSpecRuleCount(lCurrRuleCount);
        specimenRuleValidation.setModifiedById(userId);
        specimenRuleValidation.setModifiedDate(new Date());
        specimenRuleValidation.setModifiedAtWsNo(workStationNo);
        specimenRuleValidation.setModifiedFacilityId(facilityId);
        specimenRuleValidationRepository.save(specimenRuleValidation);
    }

    //PRELIMINARY_REVIEWS
    @Override
    public Map<String, String> preliminaryReview(InvestigationResultDTO investigationRequestDTO, String vMode, String testCode, String sectionCode, String facilityId, String sex,
                                                 ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException {
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String patientId = validationRequestDTO.getPatientId();
        String userId = validationRequestDTO.getUserId();
        String performSiteCode = validationRequestDTO.getPerformSiteCode();
        Map<String, String> preliminaryReviewMap = new HashMap<>();
        String vDetailBlkStatus = null;
        String vTechStatus = null;
        String vDeltaStatus = null;
        String vQltyStatus = null;
        String vCmntStatus = null;
        String vRsltStatus = null;
        String mStat = null;
        String mLowValue = null;
        String mHighValue = null;
        double vLowValue = 0L;
        double vHighValue = 0L;
        Map<String, Object> testCodeDescFromRlTestCode = getTestCodeDescFromRlTestCode(testCode);
        String numericResultYn = testCodeDescFromRlTestCode.get("numericResult").toString();
        String numericPrefix = investigationRequestDTO.getNumericPrefix();
        numericPrefix = StringUtils.hasText(numericPrefix) ? numericPrefix : "+";
        String numericResult = investigationRequestDTO.getNumericResult();
        String resultCommentCode1 = investigationRequestDTO.getResultCommentCode1();
        String resultCommentCode2 = investigationRequestDTO.getResultCommentCode2();
        String resultCommentCode3 = investigationRequestDTO.getResultCommentCode3();
        String resultCommentCode4 = investigationRequestDTO.getResultCommentCode4();
        String techReview = testCodeDescFromRlTestCode.get("techReview").toString();
        String ageSexRange = testCodeDescFromRlTestCode.get("ageSexRange").toString();
        String deltaCheck = testCodeDescFromRlTestCode.get("deltaCheck").toString();
        String qualityReview = testCodeDescFromRlTestCode.get("qltyReview").toString();
        String deltaCommCheck = testCodeDescFromRlTestCode.get("deltaCommCheck").toString();
        String deltaOrgCheck = testCodeDescFromRlTestCode.get("deltaOrgCheck").toString();
        String commentReview = testCodeDescFromRlTestCode.get("commentReview").toString();
        String resultCommentReview = testCodeDescFromRlTestCode.get("resultCommentReview").toString();
        Map<String, Object> sectionDescMap = getSectionDesc(sectionCode, facilityId);
        String reviewResultYn = sectionDescMap.get("vReviewResultYn").toString();
        Map<String, Object> testCodeDetailsMap = getTestCode(testCode, facilityId);
        String testMethodCode = testCodeDetailsMap.get("testMethodCode").toString();
        String lowValueTechnician = testCodeDescFromRlTestCode.get("lowValueTechnician") != null ? testCodeDescFromRlTestCode.get("lowValueTechnician").toString() : null;
        String highValueTechnician = testCodeDescFromRlTestCode.get("highValueTechnician") != null ? testCodeDescFromRlTestCode.get("highValueTechnician").toString() : null;
        int deltaValidityPeriod = Integer.parseInt(testCodeDescFromRlTestCode.get("deltaValidityPeriod").toString());
        String deltaValPeriodUnits = testCodeDescFromRlTestCode.get("deltaValPeriodUnits") != null ? testCodeDescFromRlTestCode.get("deltaValPeriodUnits").toString() : null;
        String deltaCheckType = testCodeDescFromRlTestCode.get("deltaCheckType") != null ? testCodeDescFromRlTestCode.get("deltaCheckType").toString() : null;
        Integer intervalSeqNo = rlIntervalTestSpecimensRepository.findSeqNoBySpecimenNoAndFacilityIdAndTestCode(specimenNo, facilityId, testCode);
        double deltaPercentage = Double.parseDouble(testCodeDescFromRlTestCode.get("deltaPercentage").toString());
        int qltyValidityPeriod = Integer.parseInt(testCodeDescFromRlTestCode.get("qltyValidityPeriod").toString());
        String qltyValPeriodUnits = testCodeDescFromRlTestCode.get("qltyValPeriodUnits") != null ? testCodeDescFromRlTestCode.get("qltyValPeriodUnits").toString() : null;
        Map<String, String> rangeReviewMap;
        if (YesOrNoValue.YES.getValue().equals(numericResultYn)) {
            if (StringUtils.hasText(numericResult)) {
                if (YesOrNoValue.YES.getValue().equals(techReview)) {
                    if (YesOrNoValue.NO.getValue().equals(reviewResultYn)) {
                        if (YesOrNoValue.YES.getValue().equals(ageSexRange)) {
                            if (Arrays.asList(Variables.M, Variables.F, Variables.U).contains(sex) && intervalSeqNo != null) {
                                Map<String, Object> ageRanges = getAgeRanges(testCode, testMethodCode, intervalSeqNo, validationRequestDTO.getSex(), getTotalAgeInDays(patientId), facilityId);
                                mStat = (String) ageRanges.get("vStat");
                            } else {
                                mStat = YesOrNoValue.NO.getValue();
                            }
                            if (YesOrNoValue.YES.getValue().equals(mStat)) {
                                vDetailBlkStatus = Variables.A;
                                vTechStatus = Variables.T;
                            }
                            else {
                                rangeReviewMap = rangeReview(lowValueTechnician, highValueTechnician, investigationRequestDTO.getCalculatedNumericResult());
                                vTechStatus = rangeReviewMap.get("vTechStatus");
                                vDetailBlkStatus = rangeReviewMap.get("vDetailBlkStatus");
                            }
                        }
                        else {
                            rangeReviewMap = rangeReview(lowValueTechnician, highValueTechnician, investigationRequestDTO.getCalculatedNumericResult());
                            vTechStatus = rangeReviewMap.get("vTechStatus");
                            vDetailBlkStatus = rangeReviewMap.get("vDetailBlkStatus");
                        }
                    }
                    else {
                        rangeReviewMap = rangeReview(lowValueTechnician, highValueTechnician, investigationRequestDTO.getCalculatedNumericResult());
                        vTechStatus = rangeReviewMap.get("vTechStatus");
                        vDetailBlkStatus = rangeReviewMap.get("vDetailBlkStatus");
                    }
                }
                if (YesOrNoValue.YES.getValue().equals(deltaCheck) && !investigationRequestDTO.getNumericResult().isEmpty()){
                    Map<String, String> deltaReviewResponse = deltaReview(patientId, testCode, vMode, deltaValidityPeriod, deltaValPeriodUnits, deltaCheckType, deltaPercentage, investigationRequestDTO,validationRequestDTO);
                    if(vDeltaStatus == null ) {
                        vDeltaStatus = deltaReviewResponse.get("vDeltaStatus");
                    }
                    if(vDetailBlkStatus == null ) {
                        vDetailBlkStatus = deltaReviewResponse.get("vDetailBlkStatus");
                    }
                }
                if(YesOrNoValue.YES.getValue().equals(qualityReview)){
                    Map<String, String> qualityReviewMap = qualityReview(testCode, qltyValidityPeriod, qltyValPeriodUnits, facilityId, sectionCode);
                    vDetailBlkStatus = qualityReviewMap.get("vDetailBlkStatus");
                    vQltyStatus = qualityReviewMap.get("vQltyStatus");
                }
            }
        }
        if (YesOrNoValue.YES.getValue().equals(deltaCommCheck)) {
            if (resultCommentCode1 != null || resultCommentCode2 != null || resultCommentCode3 != null || resultCommentCode4 != null) {
                Map<String, String> deltaReviewCommentMap = deltaReviewComment(patientId, testCode, vMode, resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4, deltaValidityPeriod,
                        deltaValPeriodUnits, validationRequestDTO);
                if(vDeltaStatus == null ) {
                    vDeltaStatus = deltaReviewCommentMap.get("vDeltaStatus");
                }
                if(vDetailBlkStatus == null ) {
                    vDetailBlkStatus = deltaReviewCommentMap.get("vDetailBlkStatus");
                }
            }
        }
        if (YesOrNoValue.YES.getValue().equals(deltaOrgCheck)) {
            Map<String, String> deltaReviewOrganismMap = deltaReviewOrganism(validationRequestDTO, investigationRequestDTO, vMode, deltaValidityPeriod, deltaValPeriodUnits);
            if(vDeltaStatus == null ) {
                vDeltaStatus = deltaReviewOrganismMap.get("vDeltaStatus");
            }
            if(vDetailBlkStatus == null ) {
                vDetailBlkStatus = deltaReviewOrganismMap.get("vDetailBlkStatus");
            }
        }
        if (YesOrNoValue.YES.getValue().equals(commentReview)) {
            Map<String, Object> stringObjectMap = commentReview(specimenNo, testCode, facilityId, sectionCode, userId, performSiteCode);
            vCmntStatus = stringObjectMap.get("vCmntStatus") != null ? stringObjectMap.get("vCmntStatus").toString() : null;
            if(vDetailBlkStatus == null) {
                vDetailBlkStatus = stringObjectMap.get("vDetailBlkStatus") != null ? stringObjectMap.get("vDetailBlkStatus").toString() : null;
            }
        }
        if(YesOrNoValue.YES.getValue().equals(resultCommentReview)){
            Map<String, Object> resultCommentReviewMap = resultCommentReview(testCode,investigationRequestDTO);
            vRsltStatus = resultCommentReviewMap.get("vRsltStatus") != null ? resultCommentReviewMap.get("vRsltStatus").toString() : null;
            if(vDetailBlkStatus == null || !vDetailBlkStatus.equals(Variables.A)) {
                vDetailBlkStatus = resultCommentReviewMap.get("vDetailBlkStatus") != null ? resultCommentReviewMap.get("vDetailBlkStatus").toString() : null;
            }
        }
        preliminaryReviewMap.put("vDetailBlkStatus", vDetailBlkStatus);
        preliminaryReviewMap.put("vTechStatus", vTechStatus);
        preliminaryReviewMap.put("vDeltaStatus", vDeltaStatus);
        preliminaryReviewMap.put("vQltyStatus", vQltyStatus);
        preliminaryReviewMap.put("vCmntStatus", vCmntStatus);
        preliminaryReviewMap.put("vRsltStatus",vRsltStatus);
        return preliminaryReviewMap;
    }

    @Override
    public Map<String, String> pathReviewService(String vMode, String numericResultYn, String pathReviewYn, String highValueTechnician, String lowValueTechnician,String numericResult) {
        return pathReview(vMode, numericResultYn, pathReviewYn, highValueTechnician, lowValueTechnician, numericResult);
    }

    //DELTA_REVIEW_ORGANISM
     Map<String, String> deltaReviewOrganism(ValidationRequestDTO validationRequestDTO, InvestigationResultDTO investigationRequestDTO, String vMode, int deltaValidityPeriod, String deltaValPeriodUnits) {
        Map<String, String> deltaReviewOrganismMap = new HashMap<>();
        String vDeltaStatus = null;
        String vDetailBlkStatus = null;
        String mDeltaFoundYn = null;
        String mWithinValidityPeriodYn;
        Date mSpecDate = null;
        String vOrganismCode = null;
        String vAntibioticCode = null;
        String vSensitivityInd = null;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String testCode = investigationRequestDTO.getTestCode();
        String groupTestCode = investigationRequestDTO.getTestCode();
        List<DeltaReviewOrganism> byCriteria = resultOrganismDetailRepository.findByCriteria(patientId, specimenNo, facilityId, groupTestCode, testCode);
        for(DeltaReviewOrganism value : byCriteria){
            vOrganismCode = value.getOrganismCode();
            vAntibioticCode = value.getAntibioticCode();
            vSensitivityInd = value.getSensitivityInd();
            Map<String, Object> deltaOrganism = resultEntryService.getDeltaOrganism(patientId, specimenNo, value.getTestCode(), vAntibioticCode);
            vOrganismCode = deltaOrganism.get("organismCode").toString();
            vSensitivityInd = deltaOrganism.get("sensitivityInd").toString();
            mDeltaFoundYn = deltaOrganism.get("deltaFoundYn").toString();
            mSpecDate = (Date) deltaOrganism.get("modifiedDate");
            if(YesOrNoValue.YES.getValue().equals(mDeltaFoundYn)){
                mWithinValidityPeriodYn = checkWithinValidityPeriod(mSpecDate, deltaValidityPeriod, deltaValPeriodUnits);
                if(YesOrNoValue.YES.getValue().equals(mWithinValidityPeriodYn)){
                    if(!value.getSensitivityInd().equals(vSensitivityInd)){
                        vDeltaStatus = Variables.D;
                        vDetailBlkStatus = Variables.A;
                    }
                    else {
                        if(Variables.R.equals(vMode)){
                            Function<LocalDateTime, Date> localDateTimeToDate = ldt -> Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
                            resultEntryService.updateDeltaDetailsOrg(patientId, specimenNo, localDateTimeToDate.apply(validationRequestDTO.getSpecimenRegisteredDate()), value.getOrganismCode(), value.getAntibioticCode(), value.getSensitivityInd(),validationRequestDTO.getUserId(),validationRequestDTO.getFacilityId(),
                                    testCode, validationRequestDTO.getWsNo());
                        }
                    }
                }
            }
            else{
                if(Variables.R.equals(vMode)){
                    resultEntryService.insertDeltaDetailsOrg(patientId, testCode
                            , value.getOrganismCode(), value.getAntibioticCode(), value.getSensitivityInd(), validationRequestDTO);
                }
            }
        }
        deltaReviewOrganismMap.put("vDeltaStatus", vDeltaStatus);
        deltaReviewOrganismMap.put("vDetailBlkStatus", vDetailBlkStatus);
        return deltaReviewOrganismMap;
    }

    //COMMENT_REVIEW
     Map<String, Object> commentReview(String specimenNo, String testCode, String facilityId,
                                              String sectionCode, String userId, String performSiteCode) throws IOException, InterruptedException {

        String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);
        Map<String, Object> requestHeaderDetails = rlRequestHeaderRepository.findRequestHeaderDetails(specimenNo, facilityId, sectionCode, locationAccessType, performSiteCode);
        List<String> requestCommentCodes = Stream.of(
                (String) requestHeaderDetails.get("requestCommentCode1"),
                (String) requestHeaderDetails.get("requestCommentCode2"),
                (String) requestHeaderDetails.get("requestCommentCode3")
        ).filter(Objects::nonNull).toList();
        int vCount = rlReqCommentForTestRepository.countByTestCodeAndRequestCommentCodeIn(testCode, requestCommentCodes);
        Map<String, Object> response = new HashMap<>();
        response.put("vCmntStatus", vCount > 0 ? Variables.C : null);
        response.put("vDetailBlkStatus", vCount > 0 ? Variables.A : null);

        return response;
    }

     String getLocationAccessType(String facilityId, String sectionCode, String userId) throws IOException, InterruptedException {
        String apiUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getOrder())
                .pathSegment("getNdLocation", facilityId, sectionCode, userId)
                .toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(apiUrl);
        return response.body();
    }

    //RESULT_COMMENT_REVIEW
    public Map<String, Object> resultCommentReview(String testCode, InvestigationResultDTO investigationRequestDTO) {
        Map<String, Object> resultCommentReviewMap = new HashMap<>();
        String vRsltStatus = null;
        String vDetailBlkStatus = null;
        int lCount;
        String vCode;
        String commentCode;
        String flag = Variables.F;
        for (int cnt = 1; cnt <= 4; cnt++) {
            vCode = cnt <= 2 ? "DETAILBLK.result_comment_code" + cnt
                    : "CNTRLBLK.result_comment_code" + cnt;

            commentCode = nameIn(vCode, investigationRequestDTO);

            if (commentCode != null && Variables.F.equals(flag)) {
                lCount = allowableCommentCodeRepository.countAllowableCommentCode(testCode, commentCode);
                if (lCount > 0) {
                    vRsltStatus = Variables.S;
                    vDetailBlkStatus = Variables.A;
                    flag = Variables.T;
                }
            } else if (commentCode == null && Variables.F.equals(flag)) {
                vRsltStatus = null;
            }
        }
        resultCommentReviewMap.put("vRsltStatus", vRsltStatus);
        resultCommentReviewMap.put("vDetailBlkStatus", vDetailBlkStatus);
        return resultCommentReviewMap;
    }


    //NAME_IN
     String nameIn(String vCode, InvestigationResultDTO dto) {
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("DETAILBLK.result_comment_code1", dto.getResultCommentCode1());
        fieldMap.put("DETAILBLK.result_comment_code2", dto.getResultCommentCode2());
        fieldMap.put("CNTRLBLK.result_comment_code3", dto.getResultCommentCode3());
        fieldMap.put("CNTRLBLK.result_comment_code4", dto.getResultCommentCode4());

        return fieldMap.getOrDefault(vCode, null);
    }

    //DELTA_REVIEW_COMMENT
     Map<String, String> deltaReviewComment(String patientId, String testCode, String vMode, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4, int deltaValidityPeriod, String deltaValPeriodUnits,
                                                   ValidationRequestDTO validationRequestDTO) {
        Map<String, String> deltaReviewCommentMap = new HashMap<>();
        String vDeltaStatus = null;
        String vDetailBlkStatus = null;
        String mDeltaFoundYn;
        String mWithInValidityPeriodYn;
        Date mSpecDate;
        Map<String, Object> deltaCommentMap = getDeltaComment(patientId, testCode);
        String vCode1 = deltaCommentMap.get("vCode1") != null ? deltaCommentMap.get("vCode1").toString() : "~";
        String vCode2 = deltaCommentMap.get("vCode2") != null ? deltaCommentMap.get("vCode2").toString() : "~";
        String vCode3 = deltaCommentMap.get("vCode3") != null ? deltaCommentMap.get("vCode3").toString() : "~";
        String vCode4 = deltaCommentMap.get("vCode4") != null ? deltaCommentMap.get("vCode4").toString() : "~";
        mDeltaFoundYn = deltaCommentMap.get("mDeltaFoundYn").toString();
        mSpecDate = (Date) deltaCommentMap.get("mSpecDate");
        String resultCode1 = resultCommentCode1 != null ? resultCommentCode1 : "~";
        String resultCode2 = resultCommentCode2 != null ? resultCommentCode2 : "~";
        String resultCode3 = resultCommentCode3 != null ? resultCommentCode3 : "~";
        String resultCode4 = resultCommentCode4 != null ? resultCommentCode4 : "~";
        if(YesOrNoValue.YES.getValue().equals(mDeltaFoundYn)){
            mWithInValidityPeriodYn = checkWithinValidityPeriod(mSpecDate, deltaValidityPeriod, deltaValPeriodUnits);
            if(YesOrNoValue.YES.getValue().equals(mWithInValidityPeriodYn)){
                if(!resultCode1.equals(vCode1) && !resultCode2.equals(vCode1) && !resultCode3.equals(vCode1) && !resultCode4.equals(vCode1) &&
                        !resultCode1.equals(vCode2) && !resultCode2.equals(vCode2) && !resultCode3.equals(vCode2) && !resultCode4.equals(vCode2) &&
                        !resultCode1.equals(vCode3) && !resultCode2.equals(vCode3) && !resultCode3.equals(vCode3) && !resultCode4.equals(vCode3) &&
                        !resultCode1.equals(vCode4) && !resultCode2.equals(vCode4) && !resultCode3.equals(vCode4) && !resultCode4.equals(vCode4)){
                    vDeltaStatus = Variables.D;
                    vDetailBlkStatus = Variables.A;
                }
                else {
                    if(Variables.R.equals(vMode)){
                        //need to pass specimenRegisterDate
                        updateDeltaDetailsComment(patientId, testCode, convertToDate(validationRequestDTO.getSpecimenRegisteredDate()), resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4, validationRequestDTO);
                    }
                }
            }

        }
        else {
            if(Variables.R.equals(vMode)){
                //need to pass specimenRegisterDate
                insertDeltaDetailsComment(patientId, testCode, convertToDate(validationRequestDTO.getSpecimenRegisteredDate()), resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4,validationRequestDTO);
            }
        }
        deltaReviewCommentMap.put("vDeltaStatus", vDeltaStatus);
        deltaReviewCommentMap.put("vDetailBlkStatus", vDetailBlkStatus);
        return deltaReviewCommentMap;
    }

    //GET_DELTA_COMMENT
     Map<String, Object> getDeltaComment(String patientId, String testCode) {
        return rlDeltaPercentageRepository.findLatestDeltaDetails(patientId, testCode)
                .map(deltaCommentsDTO -> {
                    Map<String, Object> deltaCommentMap = new HashMap<>();
                    deltaCommentMap.put("mDeltaFoundYn", YesOrNoValue.YES.getValue());
                    deltaCommentMap.put("mSpecDate", deltaCommentsDTO.getModifiedDate());
                    deltaCommentMap.put("vCode1", deltaCommentsDTO.getCode1());
                    deltaCommentMap.put("vCode2", deltaCommentsDTO.getCode2());
                    deltaCommentMap.put("vCode3", deltaCommentsDTO.getCode3());
                    deltaCommentMap.put("vCode4", deltaCommentsDTO.getCode4());
                    return deltaCommentMap;
                })
                .orElseGet(() -> {
                    Map<String, Object> deltaCommentMap = new HashMap<>();
                    deltaCommentMap.put("mDeltaFoundYn", YesOrNoValue.NO.getValue());
                    return deltaCommentMap;
                });
    }

    //UPDATE_DELTA_DETAILS_COMMENT
     void updateDeltaDetailsComment(String patientId, String testCode, Date specimenRegDate, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4,
                                           ValidationRequestDTO validationRequestDTO) {
        rlDeltaPercentageRepository.updateDeltaPercentageForDeltaDetailComments(
                resultCommentCode1,
                resultCommentCode2,
                resultCommentCode3,
                resultCommentCode4,
                specimenRegDate,
                validationRequestDTO.getUserId(),
                new Date(),
                validationRequestDTO.getWsNo(),
                validationRequestDTO.getFacilityId(),
                patientId,
                testCode
        );
    }

    //INSERT_DELTA_DETAILS_COMMENT
     void insertDeltaDetailsComment(String patientId, String testCode, Date specimenRegDate, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4,
                                           ValidationRequestDTO validationRequestDTO) {
        RlDeltaPercentageId rlDeltaPercentageId = new RlDeltaPercentageId();
        rlDeltaPercentageId.setPatientId(patientId);
        rlDeltaPercentageId.setTestCode(testCode);
        RlDeltaPercentage insertRlDeltaPercentage = new RlDeltaPercentage();
        insertRlDeltaPercentage.setId(rlDeltaPercentageId);
        insertRlDeltaPercentage.setResultCommentCode1(resultCommentCode1);
        insertRlDeltaPercentage.setResultCommentCode2(resultCommentCode2);
        insertRlDeltaPercentage.setResultCommentCode3(resultCommentCode3);
        insertRlDeltaPercentage.setResultCommentCode4(resultCommentCode4);
        insertRlDeltaPercentage.setSpecimenDate(specimenRegDate);
        insertRlDeltaPercentage.setAddedById(validationRequestDTO.getUserId());
        insertRlDeltaPercentage.setModifiedById(validationRequestDTO.getUserId());
        insertRlDeltaPercentage.setAddedDate(new Date());
        insertRlDeltaPercentage.setModifiedDate(new Date());
        insertRlDeltaPercentage.setAddedAtWsNo(validationRequestDTO.getWsNo());
        insertRlDeltaPercentage.setAddedFacilityId(validationRequestDTO.getFacilityId());
        insertRlDeltaPercentage.setModifiedAtWsNo(validationRequestDTO.getWsNo());
        insertRlDeltaPercentage.setModifiedFacilityId(validationRequestDTO.getFacilityId());
        rlDeltaPercentageRepository.save(insertRlDeltaPercentage);
    }

    //QUALITY_REVIEW
     Map<String, String> qualityReview(String testCode, int qltyValidityPeriod, String qltyValPeriodUnits, String facilityId, String sectionCode) {
        String mAbnormalityFoundYn = YesOrNoValue.NO.getValue();
        String mWithinValidityPeriod;
        List<QualityReviewDTO> testQualityDetails = testQualityMasterRepository.findTestQualityDetails(facilityId, sectionCode, testCode);
        for(QualityReviewDTO values : testQualityDetails){
            mWithinValidityPeriod = checkWithinValidityPeriod(values.getLastResultDateTime(), qltyValidityPeriod, qltyValPeriodUnits);
            if(YesOrNoValue.NO.getValue().equals(mWithinValidityPeriod)){
                mAbnormalityFoundYn = YesOrNoValue.YES.getValue();
                break;
            }
            else{
                if(values.getQltyLowValue() != null && values.getQltyHighValue() != null){
                    if(!Variables.A.equals(values.getQualityStatus())) {
                        mAbnormalityFoundYn = YesOrNoValue.YES.getValue();
                        break;
                    }
                }
            }
        }
        String vQltyStatus = null;
        String vDetailBlkStatus = null;
        if(YesOrNoValue.YES.getValue().equals(mAbnormalityFoundYn)){
            vDetailBlkStatus = Variables.A;
            vQltyStatus = Variables.Q;
        }
        Map<String, String> qualityReviewMap = new HashMap<>();
        qualityReviewMap.put("vDetailBlkStatus", vDetailBlkStatus);
        qualityReviewMap.put("vQltyStatus",vQltyStatus);
        return qualityReviewMap;
    }

    //DELTA_REVIEW
     Map<String, String> deltaReview(String patientId, String testCode, String vMode, int deltaValidityPeriod, String deltaValPeriodUnits, String deltaCheckType, double deltaPercentage, InvestigationResultDTO investigationRequestDTO, ValidationRequestDTO validationRequestDTO) {
        String vDeltaStatus = null;
        String vDetailBlkStatus = null;
        Double mPrevDeltaResult = null;
        String mDeltaFoundYn = null;
        Double mPresPercentage = 0D;
        String mWithinValidityPeriodYn;
        Date mSpecDate;
        String lString = null;
        Map<String, String> deltaReviewResponse = new HashMap<>();
        Map<String, Object> deltaResultMap = getDeltaResult(patientId, testCode);
        mDeltaFoundYn = deltaResultMap.get("vDeltaFoundYn") != null ? deltaResultMap.get("vDeltaFoundYn").toString()
                : "";
        mPrevDeltaResult = Double.parseDouble(deltaResultMap.get("vDeltaResult") != null ? deltaResultMap.get("vDeltaResult").toString() : "0");
        mSpecDate = deltaResultMap.get("vModifiedDate") != null ? (Date) deltaResultMap.get("vModifiedDate") : null;
        String numericResult = investigationRequestDTO.getNumericResult();
        Double calculatedNumericResult = helperService.parseDoubleSafe(investigationRequestDTO.getCalculatedNumericResult(),0.0);
        if (YesOrNoValue.YES.getValue().equals(mDeltaFoundYn)) {
            mWithinValidityPeriodYn = checkWithinValidityPeriod(mSpecDate, deltaValidityPeriod, deltaValPeriodUnits);
            if (YesOrNoValue.YES.getValue().equals(mWithinValidityPeriodYn)) {
                if (Variables.P.equals(deltaCheckType)) {
                    if(mPrevDeltaResult == 0){
                        mPresPercentage = Math.abs(calculatedNumericResult);
                    }
                    else {
                        mPresPercentage = (Math.abs(calculatedNumericResult - mPrevDeltaResult) / mPrevDeltaResult) * 100;
                    }
                    lString = String.format("PER %.2f", mPresPercentage);
                }
                else if(Variables.A.equals(deltaCheckType)){
                    mPresPercentage = Math.abs(calculatedNumericResult
                            - mPrevDeltaResult);
                    lString = String.format("ABS %.2f", mPresPercentage);
                }
                if(mPresPercentage > deltaPercentage){
                    vDeltaStatus =Variables.D;
                    vDetailBlkStatus = Variables.A;
                    if(Variables.R.equals(vMode)){
                        investigationRequestDTO.setDeltaFailVariation(lString != null ? lString.replaceAll("(\\.00)$", "") : null);
                    }
                } else {
                    if(Variables.R.equals(vMode)) {
                        updateDeltaDetails(patientId, testCode, mSpecDate, numericResult, validationRequestDTO);
                    }
                }
            }
            else {
                if(Variables.R.equals(vMode)){
                    updateDeltaDetails(patientId, testCode , mSpecDate, numericResult,validationRequestDTO);
                }
            }
        }
        else {
            if(Variables.R.equals(vMode)){
                insertDeltaDetails(patientId, testCode , mSpecDate, numericResult,validationRequestDTO);
            }
        }
        deltaReviewResponse.put("vDeltaStatus", vDeltaStatus);
        deltaReviewResponse.put("vDetailBlkStatus", vDetailBlkStatus);
        return deltaReviewResponse;
    }


    //UPDATE_DELTA_DETAILS
    public void updateDeltaDetails(String patientId, String testCode, Date specimenRegistered, String numericResult, ValidationRequestDTO validationRequestDTO) {
        rlDeltaPercentageRepository.updateDeltaDetailsForDeltaReview(patientId, testCode, numericResult, specimenRegistered, validationRequestDTO.getUserId(), new Date(),
                validationRequestDTO.getWsNo(), validationRequestDTO.getFacilityId());
    }

    //INSERT_DELTA_DETAILS
    public void insertDeltaDetails(String patientId, String testCode, Date mSpecDate, String numericResult, ValidationRequestDTO validationRequestDTO) {
        RlDeltaPercentageId rlDeltaPercentageId = new RlDeltaPercentageId();
        rlDeltaPercentageId.setPatientId(patientId);
        rlDeltaPercentageId.setTestCode(testCode);
        RlDeltaPercentage insertRlDeltaPercentage = new RlDeltaPercentage();
        insertRlDeltaPercentage.setId(rlDeltaPercentageId);
        insertRlDeltaPercentage.setPrevDeltaResult(numericResult);
        insertRlDeltaPercentage.setSpecimenDate(mSpecDate == null ? Date.from(validationRequestDTO.getSpecimenRegisteredDate().atZone(ZoneId.systemDefault()).toInstant()) : mSpecDate);
        insertRlDeltaPercentage.setAddedById(validationRequestDTO.getUserId());
        insertRlDeltaPercentage.setModifiedById(validationRequestDTO.getUserId());
        insertRlDeltaPercentage.setAddedDate(new Date());
        insertRlDeltaPercentage.setModifiedDate(new Date());
        insertRlDeltaPercentage.setAddedAtWsNo(validationRequestDTO.getWsNo());
        insertRlDeltaPercentage.setAddedFacilityId(validationRequestDTO.getFacilityId());
        insertRlDeltaPercentage.setModifiedAtWsNo(validationRequestDTO.getWsNo());
        insertRlDeltaPercentage.setModifiedFacilityId(validationRequestDTO.getFacilityId());
        rlDeltaPercentageRepository.save(insertRlDeltaPercentage);
    }

    //CHECK_WITHIN_VALIDITY_PERIOD
     String checkWithinValidityPeriod(Date vDateTime, int vValidityPeriod, String vValPeriodUnits) {
        if (vDateTime == null || vValPeriodUnits == null) {
            log.warn("checkWithinValidityPeriod called with null vDateTime or vValPeriodUnits (vDateTime={}, vValPeriodUnits={})",
                    vDateTime, vValPeriodUnits);
            return null;
        }

        LocalDateTime dateTime;
        try {
            // convert to LocalDateTime at start of day
            LocalDate localDate = LocalDate.parse(vDateTime.toString(), DateTimeFormatter.ISO_LOCAL_DATE);
            dateTime = localDate.atStartOfDay();
        } catch (DateTimeParseException e) {
            log.error("Failed to parse vDateTime '{}' into LocalDate: {}", vDateTime, e.getMessage(), e);
            return null;
        }

        LocalDateTime calculatedDate;
        try {
            calculatedDate = switch (vValPeriodUnits) {
                case Variables.MON -> dateTime.plusMonths(vValidityPeriod);
                case Variables.WKS -> dateTime.plusWeeks(vValidityPeriod);
                case Variables.DAY -> dateTime.plusDays(vValidityPeriod);
                case Variables.HRS -> dateTime.plusHours(vValidityPeriod);
                case Variables.MIN -> dateTime.plusMinutes(vValidityPeriod);
                default -> {
                    throw new UnsupportedOperationException("Unsupported time unit: " + vValPeriodUnits);
                }
            };
        } catch (UnsupportedOperationException e) {
            log.error("Invalid validity period unit '{}': {}", vValPeriodUnits, e.getMessage(), e);
            return null;
        } catch (Exception e) {
            log.error("Unexpected error computing calculatedDate (unit='{}', period={}): {}",
                    vValPeriodUnits, vValidityPeriod, e.getMessage(), e);
            return null;
        }

        boolean withinPeriod = calculatedDate.isAfter(LocalDateTime.now());
        log.debug("Validity check for vDateTime='{}', period={}{}, calculatedExpiry='{}', now='{}' => {}",
                vDateTime, vValidityPeriod, vValPeriodUnits, calculatedDate, LocalDateTime.now(),
                withinPeriod ? YesOrNoValue.YES : YesOrNoValue.NO);

        return withinPeriod
                ? YesOrNoValue.YES.getValue()
                : YesOrNoValue.NO.getValue();
    }

    //GET_DELTA_RESULT
    public Map<String, Object> getDeltaResult(String patientId, String testCode) {
        List<Object[]> latestModifiedDateAndPrevDeltaResult = rlDeltaPercentageRepository.findLatestModifiedDateAndPrevDeltaResult(patientId, testCode);
        Object vModifiedDate = null;
        String vDeltaResult = null;
        String vDeltaFoundYn = null;
        if (!latestModifiedDateAndPrevDeltaResult.isEmpty()) {
            Object[] latestResult = latestModifiedDateAndPrevDeltaResult.get(0);
            vModifiedDate = latestResult[0];
            vDeltaResult = latestResult[1] != null ? latestResult[1].toString() : null;
            vDeltaFoundYn = YesOrNoValue.YES.getValue();
        } else {
            vDeltaFoundYn = YesOrNoValue.NO.getValue();
        }
        Map<String, Object> getDeltaResultMap = new HashMap<>();
        getDeltaResultMap.put("vDeltaFoundYn", vDeltaFoundYn);
        getDeltaResultMap.put("vDeltaResult", vDeltaResult);
        getDeltaResultMap.put("vModifiedDate", vModifiedDate);
        return getDeltaResultMap;
    }

    //RANGE_REVIEW
     Map<String, String> rangeReview(String lowValueTechnician, String highValueTechnician, String numericResult) {
        String vTechStatus = null;
        String vDetailBlkStatus = null;
        Map<String, String> rangeReviewMap = new HashMap<>();
         Double low = helperService.parseDoubleSafe(lowValueTechnician, null);
         Double high = helperService.parseDoubleSafe(highValueTechnician, null);
         Double result = helperService.parseDoubleSafe(numericResult, null);
        if (low != null && high != null && result != null) {
            if (low <= result && result <= high) {
                return rangeReviewMap;
            } else {
                vDetailBlkStatus = Variables.A;
                vTechStatus = Variables.T;
            }
        }
        rangeReviewMap.put("vDetailBlkStatus", vDetailBlkStatus);
        rangeReviewMap.put("vTechStatus", vTechStatus);
        return rangeReviewMap;
    }

    /**
     * Retrieves the normal low and high value age ranges for a given test based on test details,
     * patient sex, age, and facility ID. It supports both legacy and new age-sex range functionality.
     *
     * <p>This method returns a map containing the following keys:
     * <ul>
     *   <li><b>vLowValue</b> - The lower bound of the normal value range as a string. Can be {@code null} if not found.</li>
     *   <li><b>vHighValue</b> - The upper bound of the normal value range as a string. Can be {@code null} if not found.</li>
     *   <li><b>vStat</b> - A status flag indicating certain fallback conditions. Set to {@code Variables.N} only in specific exception cases.</li>
     * </ul>
     *
     * @param testCode the code representing the test
     * @param testMethodCode the method code used for the test (can be {@code null})
     * @param intervalSeqNo the interval sequence number for test reference
     * @param sex the biological sex of the patient (e.g., "M", "F")
     * @param age the age of the patient
     * @param facilityId the ID of the medical facility
     * @return a {@code Map<String, Object>} containing {@code vLowValue}, {@code vHighValue}, and {@code vStat}
     */
    public Map<String, Object> getAgeRanges(String testCode, String testMethodCode, int intervalSeqNo, String sex, int age, String facilityId){
        Map<String, Object> response = new HashMap<>();
        int newAgeSexRangeFun = ageRangeRepository.countAgeSexRangeFunctionality();

        String vLowValue = null;
        String vHighValue = null;
        String vStat = null;
        if (newAgeSexRangeFun == 0){
            Optional<RlAgeSexRange> sexAndAgeInRange = rlAgeSexRangeRepository.findByTestCodeAndTestMethodCodeAndSeqNoAndSexAndAgeInRange(testCode, testMethodCode, intervalSeqNo, sex, age);
            if (sexAndAgeInRange.isPresent()){
                RlAgeSexRange range = sexAndAgeInRange.get();
                vLowValue = String.valueOf(range.getLowValueNormal());
                vHighValue = String.valueOf(range.getHighValueNormal());
            } else {
                Optional<RlAgeSexRange> sexAndAgeInRange1 = rlAgeSexRangeRepository.findByTestCodeAndSexAndAgeInRange(testCode, sex, age);
                if (sexAndAgeInRange1.isPresent()){
                    RlAgeSexRange range = sexAndAgeInRange1.get();
                    vLowValue = String.valueOf(range.getLowValueNormal());
                    vHighValue = String.valueOf(range.getHighValueNormal());
                }
            }
        } else {
            if (testMethodCode != null) {
                Optional<RlAgeSexRangeFacility> rangeValuesByTestDetails = Optional.empty();
                try {
                    rangeValuesByTestDetails = rlAgeSexRangeFacilityRepository.findRangeValuesByTestDetailsAndAge(testCode, facilityId, testMethodCode, intervalSeqNo, sex, age);
                } catch (Exception e) {
                    vLowValue = null;
                    vHighValue = null;
                    vStat = Variables.N;
                }
                if (rangeValuesByTestDetails.isPresent()) {
                    RlAgeSexRangeFacility range = rangeValuesByTestDetails.get();
                    Double low = range.getLowValueNormal();
                    Double high = range.getHighValueNormal();

                    vLowValue = String.valueOf((low != null) ? low.intValue() : null);
                    vHighValue = String.valueOf((high != null) ? high.intValue() : null);
                } else {
                    Optional<RlAgeSexRange> sexAndAgeInRange = rlAgeSexRangeRepository.findByTestCodeAndTestMethodCodeAndSeqNoAndSexAndAgeInRange(testCode, testMethodCode, intervalSeqNo, sex, age);
                    if (sexAndAgeInRange.isPresent()) {
                        RlAgeSexRange range = sexAndAgeInRange.get();
                        vLowValue = String.valueOf(range.getLowValueNormal());
                        vHighValue = String.valueOf(range.getHighValueNormal());
                    }
                }
            } else {
                Optional<Object[]> result = Optional.empty();
                try {
                    result = rlAgeSexRangeFacilityRepository.findNormalRangeValues(testCode, facilityId, sex, age);
                } catch (Exception e) {
                    vLowValue = null;
                    vHighValue = null;
                }
                if (result.isPresent()) {
                    Object[] values = result.get();

                    Double low = (Double) values[0];
                    Double high = (Double) values[1];

                    vLowValue = String.valueOf(low != null ? low.intValue() : null);
                    vHighValue = String.valueOf(high != null ? high.intValue() : null);
                } else {
                    Optional<RlAgeSexRange> sexAndAgeInRange1 = rlAgeSexRangeRepository.findByTestCodeAndSexAndAgeInRange(testCode, sex, age);
                    if (sexAndAgeInRange1.isPresent()){
                        RlAgeSexRange range = sexAndAgeInRange1.get();
                        vLowValue = String.valueOf(range.getLowValueNormal());
                        vHighValue = String.valueOf(range.getHighValueNormal());
                    }
                }
            }
        }
        response.put("vLowValue", vLowValue);
        response.put("vHighValue", vHighValue);
        response.put("vStat", vStat);
        return response;
    }

    // PATH_REVIEW
    public Map<String, String> pathReview(String vMode, String numericResultYn, String pathReviewYn,
                                          String highValueTechnician, String lowValueTechnician, String numResult) throws NumberFormatException {
        String vDetailBlockStatus = null;
        String vPathStatus = null;
        String insertNormalReviewYN = null;
        String insertAbnormalReviewYN = null;
        if (pathReviewYn != null) {
            if (Variables.A.equals(pathReviewYn)) {
                if (StringUtils.hasText(numResult)) {
                    Double lowValueTechnicianDouble = lowValueTechnician != null
                            ? Double.parseDouble(lowValueTechnician)
                            : null;
                    Double highValueTechnicianDouble = highValueTechnician != null
                            ? Double.parseDouble(highValueTechnician)
                            : null;
                    Map<String, String> abnormalPathReviewMap = resultReleaseService.abnormalPathReview(numericResultYn,
                            lowValueTechnicianDouble, highValueTechnicianDouble, numResult, vMode);

//                        abnormalPathReview(vMode);
                    vDetailBlockStatus = abnormalPathReviewMap.get("vResultStatus");
                    vPathStatus = abnormalPathReviewMap.get("vPathStatus");
                    insertAbnormalReviewYN = abnormalPathReviewMap.get("insertAbnormalReviewYN");
                }
            } else if (YesOrNoValue.NO.getValue().equals(pathReviewYn)) {
                vDetailBlockStatus = Variables.A;
                vPathStatus = YesOrNoValue.NO.getValue();
                if(Variables.R.equals(vMode)) {
                    insertNormalReviewYN = Variables.Y;
                }
            }
        }
        Map<String, String> pathReviewMap = new HashMap<>();
        pathReviewMap.put("vDetailBlockStatus", vDetailBlockStatus);
        pathReviewMap.put("vPathStatus", vPathStatus);
        pathReviewMap.put("insertNormalReviewYN", insertNormalReviewYN);
        pathReviewMap.put("insertAbnormalReviewYN", insertAbnormalReviewYN);
        return pathReviewMap;
    }


    //REFLEX_TESTS_BEFORE_RELEASE
    public void reflexTestBeforeRelease(ValidationRequestDTO validationRequestDTO, String callingFunction) throws IOException, InterruptedException, ParseException {
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
        Map<String, Object> testCodeDescFromRlTestCode = new HashMap<>();
        String mResultNullYn;
        String lResultChangedYn;
        String vDetailBlkStatus;
        String vRuleReviewIndicator;
        String vRuleStatus;
        String vPathStatus;
        String vRulePathReviewType;
        String vRuleCode;
        String essentialYn;
        List<RuleRgDTO> ruleRgList = new ArrayList<>();
        for (InvestigationResultDTO investigationResultDTO : listOfTestCodes) {
            String testCode = investigationResultDTO.getTestCode();
            String numResult = investigationResultDTO.getNumericResult();
            String groupTestCode = investigationResultDTO.getGroupCode();
            mResultNullYn = checkResultNull(patientId, specimenNo, facilityId, investigationResultDTO, testCode, groupTestCode);
            lResultChangedYn = checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode);
            if (investigationResultDTO.getStatus() == null || investigationResultDTO.getStatus().equalsIgnoreCase(Variables.H)) {
                lResultChangedYn = YesOrNoValue.YES.getValue();
            }
            TestCode testDetails = testCodeRepository.findTestCodeByTestCode(testCode);
            essentialYn = testDetails.getEssential() != null ? testDetails.getEssential() : "";
            if (YesOrNoValue.YES.getValue().equals(mResultNullYn)) {
                if(YesOrNoValue.YES.getValue().equals(essentialYn)) {
                    lResultChangedYn = YesOrNoValue.NO.getValue();
                }
            }
            if (YesOrNoValue.YES.getValue().equals(lResultChangedYn)) {
                Map<String, Object> applyTestRulesMap = applyTestRules(testCode, specimenNo, patientId, "F", validationRequestDTO, investigationResultDTO,numResult,callingFunction);
                vDetailBlkStatus = applyTestRulesMap.get("vDetailBlkStatus") != null ? applyTestRulesMap.get("vDetailBlkStatus").toString() : null;
                vRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
                vRuleStatus = applyTestRulesMap.get("vRuleStatus") != null ? applyTestRulesMap.get("vRuleStatus").toString() : null;
                vPathStatus = applyTestRulesMap.get("vPathStatus") != null ? applyTestRulesMap.get("vPathStatus").toString() : null;
                vRulePathReviewType = applyTestRulesMap.get("vRulePathReviewType") != null ? applyTestRulesMap.get("vRulePathReviewType").toString() : null;
//                vRuleCode = ruleRgList.get(0).getRuleCode();
            }
        }
    }


    //Procedure name : RLORDUPD.CHECK_ORDER_STATUS_CODE
    public String[] checkOrderStatusCode(String statusType) {
        log.info("Checking order status code for statusType: {}", statusType);

        String statusCode = null;
        String validYn = Variables.N;

        statusCode = orderStatusCodeRepository.findOrderStatusCodeByType(statusType);
        log.info("Fetched statusCode: {}", statusCode);

        if (statusCode != null) {
            validYn = Variables.Y;
        } else {
            log.warn("No data found for statusType: {}, setting validYn to 'N'", statusType);
            validYn = Variables.N;
        }

        log.info("Returning response with statusCode: {}, validYn: {}", statusCode, validYn);
        return new String[]{statusCode, validYn};
    }

    // Procedure name : rl_derive for 2nd level review
    public ValidationRequestDTO rlDeriveFor2ndLevelReview(ValidationRequestDTO validationRequestDTO) {
        String testFound = null;
        String derivedResComm = null;
        String lSetupExistsYn;
        String lBloodTest = null;
        String vBloodRhGroup;
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String sectionCode = validationRequestDTO.getSectionCode();
        List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
        for (InvestigationResultDTO code : listOfTestCodes) {
            testFound = YesOrNoValue.YES.getValue();
            lSetupExistsYn = YesOrNoValue.NO.getValue();
            List<DerivedResultDTO> derivedResults = rlRuleDeriveResultRepository.findDerivedResults(sectionCode, code.getTestCode());
            for (DerivedResultDTO c1 : derivedResults) {
                lSetupExistsYn = YesOrNoValue.YES.getValue();
                lBloodTest = code.getTestCode();
                List<RuleDeriveResultCountDTO> matchingDeriveSeqNumbers = ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(c1.getDeriveCode(), sectionCode, c1.getDeriveTestCode(), specimenNo, facilityId);
                for (RuleDeriveResultCountDTO c4 : matchingDeriveSeqNumbers) {
                    List<RuleDeriveResultHdrDTO> ruleDerive = ruleDeriveResultHdrRepository.findByCriteria(c1.getDeriveCode(), sectionCode, c4.getDeriveSeqNo(), c1.getDeriveTestCode());
                    for (RuleDeriveResultHdrDTO c2 : ruleDerive) {
                        List<RuleDeriveResultDtlDTO> ruleDeriveResult = ruleDeriveResultDtlRepository.findByCriteria(c2.getDeriveCode(), sectionCode, c2.getDeriveTestCode(), c4.getDeriveSeqNo());
                        for (RuleDeriveResultDtlDTO c3 : ruleDeriveResult) {
                            testFound = checkFormulaTest(specimenNo, facilityId, c3.getTestCode(), c3.getComponent(), c3.getValue());
                            if (YesOrNoValue.NO.getValue().equals(testFound)) {
                                break;
                            }
                        }
                        if (YesOrNoValue.NO.getValue().equals(testFound)) {
                            if (Variables.REC.equals(c2.getComponent())) {
                                derivedResComm = null;
                            }
                        } else if (YesOrNoValue.YES.getValue().equals(testFound)) {
                            if (Variables.REC.equals(c2.getComponent())) {
                                if (YesOrNoValue.YES.getValue().equals(lSetupExistsYn)) {
                                    if (code.getResultCommentCode1() == null) {
                                        derivedResComm = c2.getDeriveTestValue();
                                        break;
                                    } else if (code.getResultCommentCode1() != null) {
                                        vBloodRhGroup = code.getResultCommentCode1();
                                        if (c2.getDeriveTestCode().equals(code.getResultCommentCode1())) {
                                            derivedResComm = c2.getDeriveTestCode();
                                            break;
                                        }
                                        if (code.getResultCommentCode1() == null && vBloodRhGroup.equals(c2.getDeriveTestValue())) {
                                            break;
                                        }
                                    }
                                }
                            }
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
                }
            }
            if (YesOrNoValue.YES.getValue().equals(lSetupExistsYn)) {
                if (lBloodTest != null && lBloodTest.equals(code.getTestCode())) {
                    derivedResComm = null;
                    code.setResultCommentCode1(null);
                    code.setResultCommentDesc1(null);
                } else {
                    code.setResultCommentCode1(derivedResComm);
                }
            }
        }
        return validationRequestDTO;
    }

    //Procedure name: CHECK_FORMULA_STRING for 2nd level Review same for 1st level review
    public Map<String, Double> checkFormulaStringFor2ndLevelReview(String vParam, ValidationRequestDTO validationRequestDTO, String testCode, String formulaFunction) {
        int lOpenBracket = 0;
        int lCloseBracket = 0;
        int lOSquareBracket = 0;
        int lCSquareBracket = 0;
        int lCnt = 0;
        int lPos = 0;
        double lResult = 0;
        String lTestCode = null;
        String lTestCodeB = null;
        String lString = null;
        String vStat = YesOrNoValue.YES.getValue();
        String lErrorText = null;
        boolean lExist;
        String testFound = null;
        int xAlertButton = 0;
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String languageId = validationRequestDTO.getLanguageId();
        String ndFormulaFunction = formulaFunction; //:cntrlblk1.nd_formula_function
        int lLength = ndFormulaFunction.length();
        while (lCnt < lLength) {
            char currentChar = ndFormulaFunction.charAt(lCnt);
            if (currentChar == '(') {
                lOpenBracket++;
            } else if (currentChar == ')') {
                lCloseBracket++;
            } else if (currentChar == '[') {
                lOSquareBracket++;
            } else if (currentChar == ']') {
                lCSquareBracket++;
            }
            lCnt++;
        }
        if (lOpenBracket != lCloseBracket) {
            if (lOpenBracket > lCSquareBracket) {
                String errorMessage = ErrorCodes.ERROR_RL7127 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7127, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7127, errorMessage);
            } else {
                String errorMessage = ErrorCodes.ERROR_RL7128 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7128, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7128, errorMessage);
            }
        }
        if (lOSquareBracket != lCSquareBracket) {
            if (lOSquareBracket > lCSquareBracket) {
                String errorMessage = ErrorCodes.ERROR_RL7129 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7129, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7129, errorMessage);
            } else {
                String errorMessage = ErrorCodes.ERROR_RL7130 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7130, languageId);
                throw new BusinessException(ErrorCodes.ERROR_RL7130, errorMessage);
            }
        }
        lString = formulaFunction;
        lCnt = 1;
        List<String> testTab = new ArrayList<>();
        List<String> testTabB = new ArrayList<>();
        Map<String, Double> testResults = new HashMap<>();
        String vRecName = "FORMULA";
        for (int i = 1; i <= lOSquareBracket; i++) {
            int startIdx = ndFormulaFunction.indexOf("[", ndFormulaFunction.indexOf("[") + (i - 1));
            int endIdx = ndFormulaFunction.indexOf("]", startIdx);
            if (startIdx != -1 && endIdx != -1) {
                lTestCode = ndFormulaFunction.substring(startIdx + 1, endIdx);
                lTestCodeB = ndFormulaFunction.substring(startIdx, endIdx + 1);
            } else {
                continue;
            }
            lExist = false;
            if (i > 1) {
                for (int j = 0; j < i - 1; j++) {
                    if (testTab.get(j).equals(lTestCode)) {
                        lExist = true;
                        break;
                    }
                }
            }
            if (!lExist) {
                vStat = checkValidTestForReview(lTestCode.trim().toUpperCase()); // Assuming checkValidTest() returns a string
                if (vStat == null || vStat.equals("N") || vStat.equals("S")) {
                    break;
                } else {
                    testTab.add(lTestCode.trim().toUpperCase());
                    testTabB.add(lTestCodeB);
                }
            }
        }
        int lCount = 0;
        if ("RESULT".equals(vParam)) {
            recordGroupRedisService.groupExists(vRecName, "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()));
            /*
            IF NOT Id_Null(rg_id) THEN
                Delete_Group( rg_id );
             END IF;
             */
            for (int i = 0; i < testTab.size(); i++) {
                String test = testTab.get(i);
                int rowCount = recordGroupRedisService.fetchAllRecordRow(vRecName, "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate())).size() + 1;
                Map<String, Object> addRow = new HashMap<>();
                addRow.put("Test_code", testTab.get(i));
                addRow.put("Test_code_b", testTabB.get(i));
                Map<String, Object> checkFormulaTest = checkFormulaTestForReview(testTab.get(i), specimenNo, facilityId, testCode);
//                Map<String, Object> checkFormulaTest = checkFormulaTest(testTab.get(i), specimenNo, facilityId, testCode);
                lResult = helperService.parseDoubleSafe(checkFormulaTest.get("vTestResult").toString(), null);
                testResults.put(testTab.get(i), lResult);
                testFound = checkFormulaTest.get("vTestFound").toString();
                addRow.put("Test_result", lResult);
                recordGroupRedisService.addRowToRecordGroup(vRecName, "Result", validationRequestDTO.getUserId(), String.valueOf(helperService.getCurrentDate()), addRow);
            }
        }

        return testResults;
    }

    //Procedure name: CHECK_VALID_TEST for 2nd level review

     String checkValidTestForReview(String lTestCode) {
        String vStat = rlTestCodeRepository.findStatusWithTestCode(lTestCode);
        return vStat == null ? YesOrNoValue.NO.getValue() : vStat;
    }

    //Procedure name: CHECK_FORMULA_TEST for 2nd level review

     Map<String, Object> checkFormulaTestForReview(String vOperand, String specimenNo, String facilityId, String testCode) {
        double vTestResult = -1;
        String vTestFound = YesOrNoValue.NO.getValue();
        int lNumericResult = 0;
        String lNumericPrefix = null;
        Object[] testResult = rlTestResultRepository.findTestByResult(specimenNo, facilityId, vOperand);
        if (testResult == null || testResult.length == 0 || !(testResult[0] instanceof Object[])) {
            log.error("Insufficient data or invalid test result structure for facilityId={}, testCode={}", facilityId, testCode);
            throw new BusinessException("Category details are missing or have an invalid structure");
        }

        Object[] testdetail = (Object[]) testResult[0];

        if (testdetail.length < 2) {
            log.error("Inner result array has insufficient data for facilityId={}, testCode={}", facilityId, testCode);
            throw new BusinessException("testCode details are incomplete");
        }
        vTestResult = testdetail[0] != null ? helperService.parseDoubleSafe(testdetail[0].toString(), -1.0) : -1.0;
        lNumericPrefix = testdetail[1] != null ? testdetail[1].toString() : null;
        if (vTestResult != -1) {
            if ("-".equals(lNumericPrefix)) {
                vTestResult = vTestResult * -1;
            }
            vTestFound = YesOrNoValue.YES.getValue();
        } else {
            vTestFound = YesOrNoValue.NO.getValue();
        }

        Map<String, Object> checkFormulaTestMap = new HashMap<>();
        checkFormulaTestMap.put("vTestResult", vTestResult);
        checkFormulaTestMap.put("vTestFound", vTestFound);
        return checkFormulaTestMap;
    }

     double evaluateFormulaExpression(String formula) {
        formula = formula.replaceAll("\\s+", "");
        return evaluateExpression(formula);
    }

     double evaluateExpression(String expression) {
        Stack<Double> values = new Stack<>();
        Stack<Character> operators = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    sb.append(expression.charAt(i++));
                }
                i--;
                values.push(Double.parseDouble(sb.toString()));
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^') {
                while (!operators.isEmpty() && hasPrecedence(c, operators.peek())) {
                    values.push(applyOperation(operators.pop(), values.pop(), values.pop()));
                }
                operators.push(c);
            }
        }
        while (!operators.isEmpty()) {
            values.push(applyOperation(operators.pop(), values.pop(), values.pop()));
        }
        return values.pop();
    }

     boolean hasPrecedence(char op1, char op2) {
        if (op2 == '(' || op2 == ')') return false;
        if (op1 == '^') return false;
        return ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-'));
    }

     double applyOperation(char operator, double b, double a) {
        switch (operator) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0) {
                    return Double.parseDouble(null);
                }
                return a / b;
            case '^':
                return Math.pow(a, b);
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator);
        }
    }

    public double checkRoundOfDecimalForReview(double formulaString, String roundDecimal, double vNoOfDecimal) {
        double formulaResultOutput = formulaString;
        if (YesOrNoValue.YES.getValue().equalsIgnoreCase(roundDecimal)) {
            formulaResultOutput = Math.round(formulaString * Math.pow(10, vNoOfDecimal)) / Math.pow(10, vNoOfDecimal);
        }
        return formulaResultOutput;
    }

     void updateBilledYn(String orderId, String orderTypeCode, String testCode, String billedYn,
                                String stat, String applicationVersion) throws IOException, InterruptedException {
        String apiUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getRegistration())
                .pathSegment("api", "registration", "update-billed-yn")
                .queryParam("orderId", orderId)
                .queryParam("orderTypeCode", orderTypeCode)
                .queryParam("testCode", testCode)
                .queryParam("billedYn", billedYn)
                .queryParam("stat", stat)
                .queryParam("applicationVersion", applicationVersion)
                .toUriString();
        apiService.makeApiCallForGet(apiUrl);
    }

     Date convertToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }


    /**
     * Trigger: WHEN-BUTTON-PRESSED (PB_VIEW_REFLEX_REVIEW_DTLS)
     * DataBlock: HeaderBlk
     * Description: This method is used to close the reflex review details.
     *
     * @param languageId
     * @return
     */
    public Map<String, Object> viewReflexReviewDetailsAlert(String userId, String languageId) throws IOException {
        List<Map<String, Object>> reflexTestsRg = recordGroupRedisService.fetchAllRecordRow("reflex_tests_rg", "Result",
                userId, String.valueOf(helperService.getCurrentDate()));
        int vTotalRowCount = reflexTestsRg.size();
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> alert = new HashMap<>();
        if (vTotalRowCount > 0) {
            alert.put("code", ErrorCodes.ERROR_RL7174);
            alert.put("message",
                    getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7174, languageId));
            result.put("alert", alert);
        }
        return result;
    }

    void cleanUpRecordGroup(String userId) {
        try{
            String currentDate = helperService.getCurrentDate();
            List<Map<String, Object>> rulesRg = recordGroupRedisService.fetchAllRecordRow(Variables.RULES_RG, Variables.RESULT_RG,
                    userId, currentDate);
            List<Map<String, Object>> reflexTestsRg = recordGroupRedisService.fetchAllRecordRow(Variables.REFLEX_TESTS_RG, Variables.RESULT_RG,
                    userId, currentDate);
            if(!CollectionUtils.isEmpty(rulesRg)) {
                recordGroupRedisService.deleteAllRecordRow(Variables.RULES_RG, Variables.RESULT_RG,
                        userId, currentDate);
            }
            if(!CollectionUtils.isEmpty(reflexTestsRg)) {
                recordGroupRedisService.deleteAllRecordRow(Variables.REFLEX_TESTS_RG, Variables.RESULT_RG,
                        userId, currentDate);
            }
        } catch (Exception e) {
            log.error("Error during cleanup in finally block", e);
        }
    }

    /**
     * Logic for when Alert Button clicked Yes
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> whenAlertBoxClickedYes(ValidationRequestDTO validationRequestDTO)
            throws IOException, InterruptedException, ParseException {
        try {
            reflexTestBeforeRelease(validationRequestDTO, validationRequestDTO.getCallingFunction());
        } finally {
            cleanUpRecordGroup(validationRequestDTO.getUserId());
        }
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String patientId = validationRequestDTO.getPatientId();
        String facilityId = validationRequestDTO.getFacilityId();
        String languageId = validationRequestDTO.getLanguageId();
        HoldTabRequestDTO holdTabRequestDTO=new HoldTabRequestDTO();
        holdTabRequestDTO.setUser(validationRequestDTO.getUserId());
        holdTabRequestDTO.setSpecimenNo(validationRequestDTO.getSpecimenNo());
        holdTabRequestDTO.setFacilityId(validationRequestDTO.getFacilityId());
        holdTabRequestDTO.setLanguageId(validationRequestDTO.getLanguageId());
        holdTabRequestDTO.setVersion(validationRequestDTO.getApplicationVersion());
        holdTabRequestDTO.setSectionCode(validationRequestDTO.getSectionCode());
        holdTabRequestDTO.setPatientId(patientId);
        holdTabRequestDTO.setNotifyRecords(validationRequestDTO.getNotifyRecords());
        List<InvestigationDTO> investigationDetailsList = new ArrayList<>();
        for(InvestigationResultDTO investigationResultDTO:validationRequestDTO.getListOfTestCodes()){

            InvestigationDTO investigationDTO = new InvestigationDTO();
            investigationDTO.setTest(investigationResultDTO.getTestCode());
            investigationDTO.setGroup(investigationResultDTO.getGroupCode());
            investigationDTO.setStatus(investigationResultDTO.getStatus());
            investigationDTO.setNumericPrefix(investigationResultDTO.getNumericPrefix());
            investigationDTO.setNumericResult(investigationResultDTO.getNumericResult());
            investigationDTO.setResultCommentCode1(investigationResultDTO.getResultCommentCode1());
            investigationDTO.setResultCommentCode2(investigationResultDTO.getResultCommentCode2());
            investigationDTO.setResultCommentCode3(investigationResultDTO.getResultCommentCode3());
            investigationDTO.setResultCommentCode4(investigationResultDTO.getResultCommentCode4());
            investigationDTO.setResultCommentDesc1(investigationResultDTO.getResultCommentDesc1());
            investigationDTO.setResultCommentDesc2(investigationResultDTO.getResultCommentDesc2());
            investigationDTO.setResultCommentDesc3(investigationResultDTO.getResultCommentDesc3());
            investigationDTO.setResultCommentDesc4(investigationResultDTO.getResultCommentDesc4());
            investigationDTO.setRuleCode(investigationResultDTO.getRuleCode());
            investigationDTO.setReflexBeforeReleaseYn(investigationResultDTO.getReflexBeforeReleaseYn());
            investigationDTO.setRlTextResultDTOList(investigationResultDTO.getRlTextResultDTOList());
            investigationDetailsList.add(investigationDTO);
        }
        //updateNumericResultForValidate(validationRequestDTO.getListOfTestCodes(), Long.valueOf(specimenNo), facilityId);

        holdTabRequestDTO.setInvestigationDetailsList(investigationDetailsList);
        log.info("holdTabRequestDTO: {}", holdTabRequestDTO);
        log.info("Calling setStatusHold");
        holdAndSaveService.getHoldTheSpecimen(holdTabRequestDTO, "HOLD");
//        preQueryDetailBlk_reflextTests(validationRequestDTO.getUserId());
//        for(InvestigationResultDTO investigationResultDTO:validationRequestDTO.getListOfTestCodes()) {
//		    resultEntryService.postQuery(specimenNo, patientId, investigationResultDTO.getTestCode(), facilityId, languageId, investigationResultDTO.getResultCommentCode1(), investigationResultDTO.getGroupCode());
//        }
        Map<String, Object> specimenDetails = rlRequestHeaderRepository
                .findSpecimenDetails(validationRequestDTO.getSpecimenNo(), validationRequestDTO.getFacilityId());
        String specimenRegisteredDate = String.valueOf(specimenDetails.get("specimenRegistered"));
        String donorSpecimenYn = String.valueOf(specimenDetails.get("donorSpecYn"));
        String hideDonorDetails = resultEntryRepository.findHideDonorDetailsValue();
        if (null != specimenRegisteredDate && !specimenRegisteredDate.isEmpty()) {
            if (Variables.Y.equals(hideDonorDetails)) {
                if (Variables.N.equals(donorSpecimenYn)) {
                    resultEntryService.displayPrevResult(specimenNo);
                }
            } else {
                log.info("Calling displayPrevResult for hideDonorDetails: {}", hideDonorDetails);
                resultEntryService.displayPrevResult(specimenNo);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("message", "success");
        return result;
    }

    /**
     * PATH_REVIEW FOR 1STU LVL
     * Determines the pathology review status and detail block status for a test result
     * based on rule settings, mode, and result value analysis.
     * <p>
     * This method evaluates whether the test result should undergo pathology review based on:
     * - Rule-level or configuration-level path review flags (`pathReviewYn`, `rulePathReviewType`)
     * - The numeric result status and range (`numericResultYn`, `lowValueNormal`, `hihValueNormal`, `numResult`)
     * - The review mode (`vMode`)
     * - Any pre-marked path status (`markedPathStatus`)
     * <p>
     * It sets appropriate statuses and flags for downstream logic such as whether to insert a
     * normal review record.
     *
     * @param vMode              The current validation mode (e.g., "R" for release).
     * @param pathReviewYn       Pathology review indicator from the test setup.
     * @param rulePathReviewType Pathology review type defined by the rule.
     * @param markedPathStatus   Pre-marked path status, if any.
     * @param numericResultYn    Flag indicating if the result is numeric.
     * @param lowValueNormal     Lower bound of the normal range.
     * @param hihValueNormal     Upper bound of the normal range.
     * @param numResult          The actual numeric result as a string.
     * @return A map containing:
     *         - {@code vDetailBlkStatus}: the status to be applied to the detail block
     *         - {@code vPathStatus}: the status indicating path review outcome
     *         - {@code insertNormalReviewYn}: a boolean flag to indicate if a normal review record should be inserted
     */
    public Map<String, Object> flrPathReview(String vMode, String pathReviewYn,
                                             String rulePathReviewType, String markedPathStatus, String numericResultYn, Double lowValueNormal, Double hihValueNormal, String numResult) {

        String vDetailBlockStatus = null;
        String vPathStatus = null;
        String insertNormalReviewYn = null;
        String insertAbnormalReviewYN = null;

        if (pathReviewYn != null || rulePathReviewType != null) {
            if (Variables.A.equals(pathReviewYn) || Variables.A.equals(rulePathReviewType)) {
                Map<String, String> abnormal = ResultReleaseServiceImpl.flrAbnormalPathReview(numericResultYn, lowValueNormal, hihValueNormal, vMode, numResult);
                vDetailBlockStatus = abnormal.get("vDetailBlockStatus");
                vPathStatus = abnormal.get("vPathStatus");
                insertAbnormalReviewYN = abnormal.get("insertAbnormalReviewYn");

            } else if (Variables.N.equals(pathReviewYn) || Variables.N.equals(rulePathReviewType)) {
                vDetailBlockStatus = Variables.A;
                vPathStatus = Variables.N;
                if (Variables.R.equals(vMode)) {
                    insertNormalReviewYn = Variables.Y;
                }
            }
        } else {
            vDetailBlockStatus = Variables.R;
        }

        if (Variables.N.equals(markedPathStatus)) {
            vDetailBlockStatus = Variables.A;
            vPathStatus = Variables.N;
            if (Variables.R.equals(vMode)) {
                insertNormalReviewYn = Variables.Y;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("vDetailBlkStatus", vDetailBlockStatus);
        result.put("vPathStatus", vPathStatus);
        result.put("insertNormalReviewYn", insertNormalReviewYn);
        result.put("insertAbnormalReviewYN", insertAbnormalReviewYN);
        return result;

    }

    /**
     * Procedure Used VIEW_REFLEX_TESTS_AND_RULES for First Level Review
     * Performs the first level review of investigation results using reflex test rules.
     * <p>
     * This method processes each test in the validation request, applies test-specific rules,
     * evaluates abnormal/pathology review conditions, determines statuses, and updates the
     * record group accordingly.
     * <p>
     * Based on logic from the PL/SQL procedure {@code VIEW_REFLEX_TESTS_AND_RULES}.
     *
     * @param validationRequestDTO the input data containing patient, specimen, and test result details
     * @param currentDate          the current date string used for record tracking
     * @throws IOException         if an I/O error occurs during processing
     * @throws InterruptedException if the thread is interrupted during processing
     * @throws ParseException      if there is an error parsing date formats or numeric values
     */
    public void flrViewReflexTestAndRules(ValidationRequestDTO validationRequestDTO, String currentDate) throws IOException, InterruptedException, ParseException {
        String mResultNullYn = null;
        String lResultChangedYn = null;
        String vDetailBlkStatus = null;
        String vTechStatus = null;
        String vDeltaStatus = null;
        String vQltyStatus = null;
        String vCmntStatus = null;
        String vRsltStatus = null;
        String vPathStatus = null;
        String vRuleReviewIndicator = null;
        String vRuleStatus = null;
        String vRulePathReviewType = null;
        String vRuleFailedYn = null;
        String lTechReviewYn = null;
        String lAbnReviewYn = null;
        String lNorReviewYn = null;
        String lTechReviewFailed = null;
        String lPathReviewFailed = null;
        String lUserTechReviewFailed = null;
        String lUserPathReviewFailed = null;
        String vRuleCode = null;
        String vRuleDesc = null;
        String numericResultYn = null;
        String lDetailBlkStatus = null;
        String lvRuleReviewIndicator = null;
        int significantDigit = 0;
        int noOfDecimals = 0;

        Map<String, Object> testCodeDescFromRlTestCode;
        String patientId = validationRequestDTO.getPatientId();
        String specimenNo = validationRequestDTO.getSpecimenNo();
        String facilityId = validationRequestDTO.getFacilityId();
        String languageId = validationRequestDTO.getLanguageId();

        for (InvestigationResultDTO investigationResultDTO : validationRequestDTO.getListOfTestCodes()) {
            lAbnReviewYn = null;
            lNorReviewYn = null;
            vPathStatus = null;
            lTechReviewFailed = null;
            lPathReviewFailed = null;
            lUserTechReviewFailed = null;
            lUserPathReviewFailed = null;
            vRuleFailedYn = null;
            lTechReviewYn = null;
            vRuleReviewIndicator = null;
            vDetailBlkStatus = null;
            vTechStatus = null;
            vDeltaStatus = null;
            vQltyStatus = null;
            vCmntStatus = null;
            vRsltStatus = null;
            lResultChangedYn = null;
            mResultNullYn = null;
            vRuleStatus = null;
            vRulePathReviewType = null;
            lDetailBlkStatus = null;


            String groupCode = investigationResultDTO.getGroupCode();
            String testCode = investigationResultDTO.getTestCode();
            String status = investigationResultDTO.getStatus();
            String numResult = investigationResultDTO.getNumericResult();

            setPreviousResult(investigationResultDTO, specimenNo, patientId, groupCode);
            investigationResultDTO.setNdSatYn(isTextBlockChanged(investigationResultDTO, helperService.parseLongSafe(specimenNo, 0L)) ? Variables.Y :Variables.N);
            lResultChangedYn = resultReleaseService.checkPreviousResult(investigationResultDTO, specimenNo, investigationResultDTO.getTestCode(), facilityId);
            mResultNullYn = resultEntryService.getCheckResultNull(investigationResultDTO, patientId, specimenNo, facilityId, investigationResultDTO.getResultReleaseTypeInd(), languageId);
            testCodeDescFromRlTestCode = getTestCodeDescFromRlTestCode(testCode);
            String essential = testCodeDescFromRlTestCode.get("essential") != null ? testCodeDescFromRlTestCode.get("essential").toString() : null;

            if (status == null || Variables.A.equals(status)) {
                lResultChangedYn = Variables.Y;
            }

            if (Variables.Y.equals(mResultNullYn)) {
                if (Variables.Y.equals(essential)) {
                    lResultChangedYn = Variables.N;
                }
            }

            Map<String, Object> addRecordGroupMap = new HashMap<>();

            if (Variables.Y.equals(lResultChangedYn)) {
                addRecordGroupMap.put("Specimen_no", specimenNo);
                addRecordGroupMap.put("Patient_id", patientId);
                addRecordGroupMap.put("Group_Test_code", groupCode);
                addRecordGroupMap.put("Test_code", testCode);
                String ruleStatus = null;
                Double calculatedNumericResult = NumericResultPrefixEvaluator.calcNumericResultBasedOnPrefix(helperService.safeCastObjectToDouble(investigationResultDTO.getNumericResult(), null),investigationResultDTO.getNumericPrefix());
                investigationResultDTO.setCalculatedNumericResult(calculatedNumericResult == null ? null : String.valueOf(calculatedNumericResult));
                Map<String, Object> applyTestRulesMap = flrApplyTestRules(testCode, validationRequestDTO.getSpecimenNo(), validationRequestDTO.getPatientId(), "V", validationRequestDTO, investigationResultDTO, currentDate);
                vDetailBlkStatus = applyTestRulesMap.get("vDetailBlkStatus") != null ? applyTestRulesMap.get("vDetailBlkStatus").toString() : null;
                vRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
                ruleStatus = applyTestRulesMap.get("vRuleStatus") != null ? applyTestRulesMap.get("vRuleStatus").toString() : null;
                vPathStatus = applyTestRulesMap.get("vPathStatus") != null ? applyTestRulesMap.get("vPathStatus").toString() : null;
                vRulePathReviewType = applyTestRulesMap.get("vRulePathReviewType") != null ? applyTestRulesMap.get("vRulePathReviewType").toString() : null;

                Map<String, Object> getTestCodeDetails = resultEntryService.getTestCodeDesc(testCode);
                significantDigit = (Integer) getTestCodeDetails.get("significantDigit");
                noOfDecimals = (Integer) getTestCodeDetails.get("noOfDecimals");
                numericResultYn = (String) getTestCodeDetails.get("numericResult");

                String pathReviewYn = (String) getTestCodeDetails.get("pathReview");
                String techPathReviewYn = (String) getTestCodeDetails.get("techPathReview");
                String deltaPathReviewYn = (String) getTestCodeDetails.get("deltaPathReview");
                String deltaOrgPathReviewYn = (String) getTestCodeDetails.get("deltaOrgPathReview");
                String deltaCommPathReviewYn = (String) getTestCodeDetails.get("deltaCommPathReview");
                String qltyPathReviewYn = (String) getTestCodeDetails.get("qltyPathReview");
                String commentPathReviewYn = (String) getTestCodeDetails.get("commentPathReview");
                String resultCommentPathReviewYn = (String) getTestCodeDetails.get("resultCommentPathReview");
                String ndSpecRulePathReviewYn = (String) getTestCodeDetails.get("specRulePathReview");
                Double lowValueNormal = (Double) getTestCodeDetails.get("lowValueNormal");
                Double highValueNormal = (Double) getTestCodeDetails.get("highValueNormal");
                //Getting the stored data from Result entry

                RlTestResult testResultDetails = rlTestResultRepository.getTestResultDetails(
                        investigationResultDTO.getTestCode(),
                        Long.valueOf(validationRequestDTO.getSpecimenNo()),
                        validationRequestDTO.getPatientId(),
                        investigationResultDTO.getGroupCode() == null ? investigationResultDTO.getTestCode() : investigationResultDTO.getGroupCode()
                );

                String techStatus = null;
                String deltaStatus = null;
                String qltyStatus = null;
                String cmntStatus = null;
                String rsltStatus = null;
                String specRuleStatus = null;
                String markedPathStatus = null;
                String rulePathReviewType = null;

                if (testResultDetails != null) {
                    techStatus = testResultDetails.getTechStatus();
                    deltaStatus = testResultDetails.getDeltaStatus();
                    qltyStatus = testResultDetails.getQltyStatus();
                    cmntStatus = testResultDetails.getCmntStatus();
                    rsltStatus = testResultDetails.getRsltStatus();
                    specRuleStatus = testResultDetails.getSpecRuleStatus();
                    ruleStatus = ruleStatus == null ? testResultDetails.getRuleStatus() : ruleStatus;
                    markedPathStatus = testResultDetails.getMarkedPathStatus();
                    rulePathReviewType = vRulePathReviewType == null ? testResultDetails.getRulePathReviewType() : vRulePathReviewType;
                }
                if ((Variables.Y.equals(techPathReviewYn) && Objects.toString(techStatus, "*").equals(Variables.T)) ||
                        (Variables.Y.equals(deltaPathReviewYn) && Objects.toString(deltaStatus, "*").equals(Variables.D)) ||
                        (Variables.Y.equals(deltaOrgPathReviewYn) && Objects.toString(deltaStatus, "*").equals(Variables.D)) ||
                        (Variables.Y.equals(deltaCommPathReviewYn) && Objects.toString(deltaStatus, "*").equals(Variables.D)) ||
                        (Variables.Y.equals(qltyPathReviewYn) && Objects.toString(qltyStatus, "*").equals(Variables.Q)) ||
                        (Variables.Y.equals(commentPathReviewYn) && Objects.toString(cmntStatus, "*").equals(Variables.C)) ||
                        (Variables.Y.equals(resultCommentPathReviewYn) && Objects.toString(rsltStatus, "*").equals(Variables.S)) ||
                        (Variables.A.equals(Objects.toString(rulePathReviewType, Variables.X)) &&
                                Objects.toString(ruleStatus, "*").equals(Variables.L)) ||
                        Objects.toString(markedPathStatus, "!").equals(Variables.A) ||
                        (Variables.Y.equals(Objects.toString(ndSpecRulePathReviewYn, Variables.N)) &&
                                Objects.toString(specRuleStatus, "*").equals(Variables.R))) {

                    vPathStatus = Variables.A;
                }
                else {
                    numResult = flCalcNumericResult(numericResultYn, investigationResultDTO.getNumericPrefix(), numResult, noOfDecimals, significantDigit);
                    Map<String, Object> pathReviewDetails = flrPathReview(Variables.V, pathReviewYn, rulePathReviewType, markedPathStatus, numericResultYn, lowValueNormal, highValueNormal, investigationResultDTO.getCalculatedNumericResult());
                    vDetailBlkStatus = (String) pathReviewDetails.get("vDetailBlkStatus");
                    vPathStatus = (String) pathReviewDetails.get("vPathStatus");
                }

                if (Variables.A.equals(vPathStatus)) {
                    lAbnReviewYn = Variables.Y;
                }
                if (Variables.N.equals(vPathStatus)) {
                    lNorReviewYn = Variables.Y;
                }

                 if (Variables.A.equals(vRuleReviewIndicator)) {
                    lAbnReviewYn = Variables.Y;
                } else if (Variables.N.equals(vRuleReviewIndicator)) {
                    lNorReviewYn = Variables.Y;
                }

                if (Variables.Y.equals(lAbnReviewYn)) {
                    lPathReviewFailed = Variables.A;
                } else if (Variables.Y.equals(lNorReviewYn)) {
                    lPathReviewFailed = Variables.N;
                }

                lUserPathReviewFailed = Variables.N;

                //implementation for validate_tests_rg.update_rec_group
                addRecordGroupMap.put("vTechStatus", vTechStatus);
                addRecordGroupMap.put("vDeltaStatus", vDeltaStatus);
                addRecordGroupMap.put("vQltyStatus", vQltyStatus);
                addRecordGroupMap.put("vCmntStatus", vCmntStatus);
                addRecordGroupMap.put("vRsltStatus", vRsltStatus);
                addRecordGroupMap.put("Path_Status", vPathStatus);
                addRecordGroupMap.put("vRuleFailedYn", vRuleFailedYn);
                addRecordGroupMap.put("lTechReviewFailed", lTechReviewFailed);
                addRecordGroupMap.put("lPathReviewFailed", lPathReviewFailed);
                addRecordGroupMap.put("lUserTechReviewFailed", lUserTechReviewFailed);
                addRecordGroupMap.put("lUserPathReviewFailed", lUserPathReviewFailed);
                recordGroupRedisService.addRowToRecordGroup("validate_tests_rg", "FLR", validationRequestDTO.getUserId(), currentDate, addRecordGroupMap);
            }
        }

    }

    public void setPreviousResult(InvestigationResultDTO dto, String specimenNo, String patientId,String groupCode) {
        log.debug("setPreviousResult");
        if(groupCode == null) {
            groupCode = dto.getTestCode();
        }
        RlTestResult result = rlTestResultRepository.getTestResultDetails(dto.getTestCode(), helperService.parseLongSafe(specimenNo,0L), patientId, groupCode);
        log.debug("RlTestResult: {}", result);
        if (result != null) {
            dto.setNumericPrefix0(result.getNumericPrefix());
            dto.setNumericResult0(result.getNumericResult());
            dto.setResultCommentCode10(result.getResultCommentCode1());
            dto.setResultCommentCode20(result.getResultCommentCode2());
            dto.setResultCommentCode30(result.getResultCommentCode3());
            dto.setResultCommentCode40(result.getResultCommentCode4());
            dto.setResultCommentDesc10(result.getResultCommentDesc1());
            dto.setResultCommentDesc20(result.getResultCommentDesc2());
            dto.setResultCommentDesc30(result.getResultCommentDesc3());
            dto.setResultCommentDesc40(result.getResultCommentDesc4());
        }
    }


    /**
     * APPLY_TEST_RULES for First Level Review
     * Applies first-level validation rules for a given test on a specimen.
     * <p>
     * This method evaluates a series of configured rules associated with the specified test code.
     * Each rule may contain multiple components such as age, sex, nationality, result values, etc.,
     * which are individually validated against the patient's and test's data.
     * <p>
     * If a rule passes, the method may mark the specimen with user markers, insert rule records,
     * and prepare validation flags for further processing.
     *
     * @param testCode               The code of the test to validate.
     * @param specimenNo             The specimen number associated with the test.
     * @param patientId              The ID of the patient.
     * @param vMode                  The validation mode (e.g., R, V, F).
     * @param validationRequestDTO   Object containing patient and request context data.
     * @param testCodeAndGroupCode   Object containing test result data.
     * @param currentDate            Current date as a string.
     * @return A map containing rule evaluation results including:
     *         - vDetailBlkStatus
     *         - vRuleReviewIndicator
     *         - vRuleStatus
     *         - vPathStatus
     *         - vRulePathReviewType
     * @throws IOException           If an I/O error occurs.
     * @throws InterruptedException If the thread is interrupted.
     * @throws ParseException        If date parsing fails.
     */
     Map<String, Object> flrApplyTestRules(String testCode, String specimenNo, String patientId, String vMode, ValidationRequestDTO validationRequestDTO, InvestigationResultDTO testCodeAndGroupCode, String currentDate) throws IOException, InterruptedException, ParseException {
        String vRuleValidYn;
        String vTechRevYn;
        String vPathRevType;
        String vOrderTestYn;
        String vFoundYn;
        String vUserMarker;
        String vLongDesc;
        String vRulePassYn;
        String vPrevCompPassYn;
        String vCompPassYn;
        String vPrevOper2 = null;
        int numberOfComponents = 0;
        boolean firstComponent;
        boolean flag;
        String detailBlkRuleCode = null;
        String lRuleTechStatus = null;
        String vExistYn = null;
        String vDetailBlkStatus = null;
        String vRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
        String vRuleStatus = null;
        String vPathStatus = null;
        String vRulePathReviewType = null;
        List<String> ruleCodesList = getRuleCode(testCode);
        RlRequestHeader rlRequestHeader = validationRequestDTO.getRlRequestHeader();
        for (String ruleCode : ruleCodesList) {
            vRuleValidYn = YesOrNoValue.YES.getValue();
            GetRuleSetupDTO ruleSetup = getRuleSetup(ruleCode,validationRequestDTO.getLanguageId());
            vTechRevYn = ruleSetup.getTecRevYn();
            vPathRevType = ruleSetup.getPathRevType();
            vOrderTestYn = ruleSetup.getOrderTestsYn();
            vFoundYn = ruleSetup.getFound();
            vUserMarker = ruleSetup.getUserMarkerCode();
            vLongDesc = ruleSetup.getLongDesc();
            vRulePassYn = Variables.X;
            firstComponent = Boolean.TRUE;
            vPrevCompPassYn = Variables.X;
            vCompPassYn = Variables.X;
            flag = true;
            List<RlRuleDtlDTO> ruleDetails = getRuleDetails(ruleCode);
            for (RlRuleDtlDTO rule : ruleDetails) {
                numberOfComponents += 1;
                vPrevCompPassYn = vCompPassYn;
                if (YesOrNoValue.YES.getValue().equals(vRuleValidYn)) {
                    vRuleValidYn = checkTestPresent(rule.getTestCode(), specimenNo, validationRequestDTO.getFacilityId());
                    if (YesOrNoValue.YES.getValue().equals(vRuleValidYn)) {
                        switch (rule.getComponent()) {
                            case Variables.AGE ->
                                    vCompPassYn = checkAge(rule.getOperator1(), rule.getValue(), patientId);
                            case Variables.SEX ->
                                    vCompPassYn = checkSex(rule.getOperator1(), rule.getValue(), validationRequestDTO.getSex());
                            case Variables.NAT ->
                                    vCompPassYn = checkNationality(rule.getOperator1(), rule.getValue(), validationRequestDTO.getNation());
                            case Variables.SRC ->
                                    vCompPassYn = checkSource(rule.getOperator1(), rule.getValue(), validationRequestDTO.getSourceCode());
                            case Variables.CLC -> {
                                if (rlRequestHeader != null) {
                                    vCompPassYn = checkClinicalComment(rule.getOperator1(), rule.getValue(), rlRequestHeader.getRequestCommentCode1(), rlRequestHeader.getRequestCommentCode2(), rlRequestHeader.getRequestCommentCode3());
                                } else {
                                    log.warn("rlRequestHeader is null for specimenNo {}. CLC rule for ruleCode {} will not be evaluated.", validationRequestDTO.getSpecimenNo(), ruleCode);
                                    vCompPassYn = YesOrNoValue.NO.getValue();
                                }
                            }
                            case Variables.NRE ->
                                    vCompPassYn = checkNumericResult(rule.getTestCode(), rule.getOperator1(), rule.getValue(), specimenNo, validationRequestDTO.getFacilityId(),testCodeAndGroupCode.getNumericResult());
                            case Variables.REC ->
                                    vCompPassYn = checkResultComment(rule.getOperator1(), rule.getValue(), testCodeAndGroupCode);
                            case Variables.SMD ->
                                    vCompPassYn = checkSnomeds(rule.getTestCode(), rule.getOperator1(), rule.getValue(), validationRequestDTO);
                            case Variables.SNS ->
                                    vCompPassYn = checkSensitivities(ruleCode, rule.getTestCode(), validationRequestDTO);
                            case Variables.TXT ->
                                    vCompPassYn = checkTextBlocks(rule.getTestCode(), rule.getOperator1(), rule.getValue(), validationRequestDTO);
                        }
                    }
                    if (!firstComponent) {
                        if (flag) {
                            if (vPrevOper2 != null) {
                                if (Variables.A.equals(vPrevOper2)) {
                                    if (YesOrNoValue.YES.getValue().equals(vPrevCompPassYn) && YesOrNoValue.YES.getValue().equals(vCompPassYn)) {
                                        vRulePassYn = YesOrNoValue.YES.getValue();
                                    } else {
                                        vRulePassYn = YesOrNoValue.NO.getValue();
                                        flag = false;
                                    }
                                } else {
                                    if (YesOrNoValue.YES.getValue().equals(vPrevCompPassYn) || YesOrNoValue.YES.getValue().equals(vCompPassYn)) {
                                        vRulePassYn = YesOrNoValue.YES.getValue();
                                        flag = false;
                                    } else {
                                        vRulePassYn = YesOrNoValue.NO.getValue();
                                    }
                                }
                            }
                        }
                    }
                    vPrevOper2 = rule.getOperator2();
                }
                firstComponent = Boolean.FALSE;
            }
            if (numberOfComponents == 1) {
                vRulePassYn = vCompPassYn;
            }
            if (numberOfComponents > 0) {
                if (YesOrNoValue.YES.getValue().equals(vRuleValidYn)) {
                    if (YesOrNoValue.YES.getValue().equals(vRulePassYn)) {
                        if (Arrays.asList(Variables.R, Variables.F).contains(vMode) && vUserMarker!= null) {
                            insertSpecimenUserMarker(testCode, vUserMarker, validationRequestDTO);
                        }
                        if (YesOrNoValue.YES.getValue().equals(vOrderTestYn)) {
                        } else {
                            if (Arrays.asList(Variables.R, Variables.V).contains(vMode)) {
                                if (Variables.V.equals(vMode)) {
                                    Map<String, Object> addRecordGroupMap = new HashMap<>(5);
                                    addRecordGroupMap.put("Specimen_no", specimenNo);
                                    addRecordGroupMap.put("Patient_id", patientId);
                                    addRecordGroupMap.put("Test_code", testCode);
                                    addRecordGroupMap.put("Rule_code", ruleCode);
                                    addRecordGroupMap.put("Rule_desc", vLongDesc);
                                    recordGroupRedisService.addRowToRecordGroup("rules_rg", "FLR", validationRequestDTO.getUserId(), currentDate, addRecordGroupMap);
                                }
                                if (YesOrNoValue.YES.getValue().equals(vTechRevYn)) {
                                    vDetailBlkStatus = Variables.A;
                                    vRuleReviewIndicator = Variables.T;
                                    vRuleStatus = Variables.L;
                                    testCodeAndGroupCode.setRuleStatus(vRuleStatus);
                                }
                                if (vPathRevType != null) {
                                    vPathStatus = vPathRevType;
                                    vRulePathReviewType = vPathRevType;
                                    vRuleStatus = Variables.L;
                                    testCodeAndGroupCode.setRuleStatus(vRuleStatus);
                                    vDetailBlkStatus = Variables.A;
                                    if (vRuleReviewIndicator == null) {
                                        vRuleReviewIndicator = vPathRevType;
                                    } else if (YesOrNoValue.NO.getValue().equals(vRuleReviewIndicator)) {
                                        vRuleReviewIndicator = vPathRevType;
                                    }
                                }
                                if (Variables.R.equals(vMode)) {
                                    if (YesOrNoValue.YES.getValue().equals(vTechRevYn)) {
                                        lRuleTechStatus = Variables.T;
                                    }
                                    insertRlRulesOnSpecimen(specimenNo, testCode, ruleCode, null, lRuleTechStatus, vRulePathReviewType, validationRequestDTO);
                                }
                            }
                        }
                    }
                }
            }
        }
        validationRequestDTO.setRuleReviewIndicator(vRuleReviewIndicator);
        testCodeAndGroupCode.setRuleStatus(vRuleStatus);
        testCodeAndGroupCode.setRulePathReviewType(vRulePathReviewType);
        Map<String, Object> applyTestRulesMap = new HashMap<>();
        applyTestRulesMap.put("vDetailBlkStatus", vDetailBlkStatus);
        applyTestRulesMap.put("vRuleReviewIndicator", vRuleReviewIndicator);
        applyTestRulesMap.put("vRuleStatus", vRuleStatus);
        applyTestRulesMap.put("vPathStatus", vPathStatus);
        applyTestRulesMap.put("vRulePathReviewType", vRulePathReviewType);
        return applyTestRulesMap;
    }


    //   Procedure Used - CALC_NUMERIC_RESULT for First level Review
    public String flCalcNumericResult(String numericResultYn,
                                      String numericPrefix,
                                      String numericResult,
                                      int noOfDecimals,
                                      int significantDigit) {

        Double nNumericResult = null;
        Double cNumericResult = null;

        if ("Y".equals(numericResultYn)) {
            String prefix = (numericPrefix == null || numericPrefix.isEmpty()) ? "+" : numericPrefix;

            if (StringUtils.hasText(numericResult)) {
                nNumericResult = Double.parseDouble(numericResult);
                double numericValue = helperService.parseDoubleSafe(numericResult, 0.0);

                switch (prefix) {
                    case "+":
                        cNumericResult = numericValue;
                        break;
                    case "-":
                        cNumericResult = -numericValue;
                        break;
                    case ">":
                        cNumericResult = numericValue + 1;
                        break;
                    case "<":
                        cNumericResult = numericValue - 1;
                        break;
                    default:
                        cNumericResult = numericValue;
                }

                if (!(noOfDecimals == 0 && significantDigit == 0)) {
                    checkSignificantDecimalDigits(nNumericResult, noOfDecimals, significantDigit);
                }

                numericResult = investigationDetailService.getLeadingZeros(numericResult);
            }
        }

        return numericResult;
    }


    /**
     * WHEN_BUTTON_PRESSED Under PB_COMPUTE
     * Processes the validation request by executing reflex logic, rule derivation,
     * creating necessary record groups in Redis, and fetching the related data for the user.
     * <p>
     * The method performs the following steps:
     * <ul>
     *   <li>Retrieves blood rhesus antibody information</li>
     *   <li>Executes reflex function logic</li>
     *   <li>Executes rule derivation logic</li>
     *   <li>Creates multiple record groups in Redis with the current date</li>
     *   <li>Views reflex tests and rules</li>
     *   <li>Fetches record rows from Redis for each group</li>
     *   <li>Populates and returns a ValidateAndReflexDTO with the fetched data</li>
     * </ul>
     *
     * @param validationRequestDTO the request DTO containing validation details including userId
     * @return a {@link ValidateAndReflexDTO} containing lists of reflex tests, validation tests, rules, and check result statuses
     * @throws IOException if an I/O error occurs during processing
     * @throws InterruptedException if the thread executing the process is interrupted
     * @throws ParseException if there is an error parsing any data during processing
     */
    @Override
    public ValidateAndReflexDTO flrWhenButtonPressed(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException {
        log.info("whenButtonPressed started for userId: {}", validationRequestDTO.getUserId());
        ValidateAndReflexDTO validateAndReflexDTO = new ValidateAndReflexDTO();

        String currentDate = DateUtils.getCurrentDate();

        Optional<RlRequestHeader> rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(helperService.parseLongSafe(validationRequestDTO.getSpecimenNo(), 0L), validationRequestDTO.getFacilityId());
        if (rlRequestHeader.isEmpty()) {
            log.warn("RlRequestHeader not found for specimenNo={} and facilityId={}",
                    validationRequestDTO.getSpecimenNo(), validationRequestDTO.getFacilityId());
        }
        validationRequestDTO.setRlRequestHeader(rlRequestHeader.orElse(new RlRequestHeader()));

        //ValidationRequestDTO computedRequest = levelOneReviewService.computeResultByFormula(validationRequestDTO);
        rlFunction(validationRequestDTO);
        rlDerive(validationRequestDTO);

        recordGroupRedisService.createRecordGroup("rules_rg", "FLR", validationRequestDTO.getUserId(), currentDate);
        recordGroupRedisService.createRecordGroup("validate_tests_rg", "FLR", validationRequestDTO.getUserId(), currentDate);
        flrViewReflexTestAndRules(validationRequestDTO, currentDate);

        List<Map<String, Object>> validateTestsRg = recordGroupRedisService.fetchAllRecordRow("validate_tests_rg",
                "FLR", validationRequestDTO.getUserId(), currentDate);
        List<Map<String, Object>> rulesRg = recordGroupRedisService.fetchAllRecordRow("rules_rg", "FLR",
                validationRequestDTO.getUserId(), currentDate);
        List<Map<String, Object>> reflexTestsRg = recordGroupRedisService.fetchAllRecordRow("reflex_tests_rg", "Result",
                validationRequestDTO.getUserId(), helperService.getCurrentDate());
        log.debug("Fetched reflexTestsRg size: {}", reflexTestsRg.size());
        //validateAndReflexDTO.setReflexTestsRgList(reflexTestsRg);
        validateAndReflexDTO.setValidateTestRgList(validateTestsRg);
        //validateAndReflexDTO.setRuleRgList(rulesRg);
        validateAndReflexDTO.setListOfTestCodes(validationRequestDTO.getListOfTestCodes());
        return validateAndReflexDTO;
    }

    /**
     * Handles the Second Level Review (SLR) logic for the given validation request.
     * <p>
     * If valid test codes are present, it computes the result and applies derived rules.
     *
     * @param validationRequestDTO the input request containing test code details
     * @return a response DTO with the updated list of test codes
     * @throws IOException if an I/O error occurs
     * @throws InterruptedException if the operation is interrupted
     * @throws ParseException if a date parsing error occurs
     */
    @Override
    public ValidateAndReflexDTO slrWhenButtonPressed(ValidationRequestDTO validationRequestDTO)
            throws IOException, InterruptedException, ParseException {

        log.info("slrWhenButtonPressed started for userId: {}", validationRequestDTO.getUserId());
        ValidateAndReflexDTO validateAndReflexDTO = new ValidateAndReflexDTO();
        List<InvestigationResultDTO> testCodes = validationRequestDTO.getListOfTestCodes();
        boolean hasTestCode = testCodes != null && testCodes.stream()
                .anyMatch(tc -> tc.getTestCode() != null && !tc.getTestCode().trim().isEmpty());
        if (hasTestCode) {
            rlFunction(validationRequestDTO);
            rlDerive(validationRequestDTO);
            validateAndReflexDTO.setListOfTestCodes(validationRequestDTO.getListOfTestCodes());
        }

        return validateAndReflexDTO;
    }


}
