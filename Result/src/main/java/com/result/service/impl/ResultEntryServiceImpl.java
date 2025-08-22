package com.result.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.dto.SectionDTO;
import com.emlis.common.model.SectionCode;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.OrderHistoryRepository;
import com.emlis.common.repository.SectionCodeRepository;
import com.emlis.common.repository.SmInstallationRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.DateTimeFormat;
import com.result.constant.EpisodeType;
import com.result.constant.NumberConstants;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.ResultStatusEnum;
import com.result.enums.Sex;
import com.result.enums.TestStatusEnum;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.ErrorKeyWord;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;
import io.micrometer.common.util.StringUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.chrono.ThaiBuddhistChronology;
import java.time.chrono.ThaiBuddhistDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResultEntryServiceImpl implements ResultEntryService {

	@Value("${section.indicator.hi}")
	private String sectionIndicatorHi;

	@Value("${section.indicator.cy}")
	private String sectionIndicatorCy;

	@Value("${operational.module.bd}")
	private String operationalModuleBd;

	private final ApiService apiService;
	private final ObjectMapper objectMapper;

	@Autowired
	private ApiEndpoints apiEndpoints;
	@Autowired
	private ResultEntryRepository resultEntryRepository;

	private final RlReferredTestCodeRepository rlReferredTestCodeRepository;
	private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss.S";
    private static final String INDICATOR_ON = "ON";
    private static final String INDICATOR_OFF = "OFF";
    private static final String INPATIENT = "Inpatient";
    private static final String OUTPATIENT = "Outpatient";
    private static final String EXTERNAL = "External";
    private static final String FILE_UPLOAD_DATE_FORMAT = "ddMMMyyyy";
	private static final String MODULE_ID = "RL";
	private static final String REPORT_ID = "RLRWHODT";
	private static final String LONG_DESC = "LONG_DESC";
	private static final String ANTIBIOTIC_GROUP_CODE = "ANTIBIOTIC_GROUP_CODE";
	private static final String STATUS = "STATUS";
	private static final String VSTAT = "vStat";
	private static final String DERIVE = "DERIVE";
	private static final String FUNCTION = "FUNCTION";
	private static final String FUN1 = "FUN1";
	private static final String DERIVE1 = "DERIVE1";
	private static final String YES = "Y";
	private static final String NO = "N";
	private final InvestigationDetailService investigationDetailService;
	private final SpecimenTypeCodeLangRepository specimenTypeCodeLangRepository;
    private final RlSitesLangVwRepository rlSitesLangVwRepository;
    private final RlOutstWorkGroupLangVwRepository rlOutstWorkGroupLangVwRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final CategoryCodeLangVwRepository categoryCodeLangVwRepository;
    private final OperationalModulesRepository operationalModulesRepository;
    private final PatientAntibodyRepository antibodyRepository;
    private final PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
	private final RlTestCodeRepository rlTestCodeRepository;
    private final AccEntityLangRepository accEntityLangRepository;
    public static final String MP_OPERATIONAL_MODULE = "MP|";
    public static final String INSTALLATION_YES = "Y";
    public static final String INSTALLATION_NO = "N";
	private static final String DD_MM_YYYY_HH_MM_PATTERN = "dd/MM/yyyy HH:mm";
	private static final String MM_DD_YYYY_HH_MM_PATTERN = "MM/dd/yyyy HH:mm";
	private static final DateTimeFormatter PAST_NUMERIC_INPUT_FORMATTER = DateTimeFormatter.ofPattern(DD_MM_YYYY_HH_MM_PATTERN);
	private static final DateTimeFormatter PAST_NUMERIC_OUTPUT_FORMATTER = DateTimeFormatter.ofPattern(DD_MM_YYYY_HH_MM_PATTERN);
    private final ResultTextCodeLangViewRepository resultTextCodeLangViewRepository;
    private final RLResultTextForTestRepository rlResultTextForTestRepository;
	private final HelperService helperService;
	private final TestCodeRepository testCodeRepository;
    private final SmFunctionControlRepository smFunctionControlRepository;
    private final AgeSexRangeRepository ageSexRangeRepository;
    private final RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final RlParamRepository rlParamRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RlResultTextRepository rlResultTextRepository;
    private final RlReasonCodeLangVWRepository rlReasonCodeLangVWRepository;
    private final RlParamForFacilityRepository rlParamForFacilityRepository;
    private final UserDeptViewResultsRepository userDeptViewResultsRepository;
    private final OrderStatusCodeRepository orderStatusCodeRepository;
	private final OrOrderLineRepository orderLineRepository;
	private final RlRequestDetailsRepository rlRequestDetailsRepository;
	private final RlRequestDetailRepository rlRequestDetailRepository;
	private final OrderCatalogRepository orderCatalogRepository;
	private final RlUserWorkGroupsRepository rlUserWorkGroupsRepository;
	private final SpecimenListService specimenListService;
	private final RlResultTextCodeRepository rlResultTextCodeRepository;
	private final ValidationAndReflexTests validationAndReflexTests;
	private final ResultEntryErrorService resultEntryErrorService;
	private final SpecimenScanService specimenScanService;
	private static final long MAX_FILE_SIZE = 3 * 1024 * 1024; // 3MB in bytes
    private static final List<String> ALLOWED_FILE_TYPES = Arrays.asList("image/jpg","image/jpeg", "image/png", "image/svg+xml");
    private static final String DEFAULT_WORK_STATION = "DFLTWS_NO";
	private static final String LOW_VALUE_CRITICAL = "lowValueCritical";
	private static final String HIGH_VALUE_CRITICAL = "highValueCritical";
	private static final String GENDER_SORTING= "ND_SEX";
	private static final String URGENT_INDICATOR= "A";
	private final TestFunctionRepository testFunctionRepository;
	private final SecondLevelReviewCustomRepository secondLevelReviewCustomRepository;
	private final RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;
	@Autowired
    @Lazy
    private PatientDemoGraphicsService patientDemoGraphicsService;
    private final PatientMarkersService patientMarkersService;

	@Value("${storage.local.path}") // Get local path from properties
	private String localStoragePath;

	private final SyUserLangVwRepository syUserLangVwRepository;
	private final SmApplUserLangVwRepository smApplUserLangVwRepository;
	private final RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
    private final ReportGenerateRequestRepository reportGenerateRequestRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final IpEpisodeRepository ipEpisodeRepository;
    private final IpOpenEpisodeRepository ipOpenEpisodeRepository;
    private final OnlineReportsRepository onlineReportsRepository;
    private final  SyProgParamRepository syProgParamRepository;
    private final SyReportGenerateRequestRepository syReportGenerateRequestRepository;
	public static final String DEFAULT_DATE_FORMAT = "dd/MM/yyyy HH:mm";
	private final RlResultModifyReasonRepository rlResultModifyReasonRepository;
	private final UserDepartmentRepository userDepartmentRepository;
	private final RlWorkloadStatHdrRepository rlWorkloadStatHdrRepository;
	private final RlWorkloadStatDtlRepository rlWorkloadStatDtlRepository;
	private final RlResultOrganismRepository rlResultOrganismRepository;
	private final RlDeltaPercentageRepository rlDeltaPercentageRepository;
	private final ResultOrganismDetailRepository resultOrganismDetailRepository;
    private final RlDeltaOrganismRepository rlDeltaOrganismRepository;
    private final RuleOrganismDtlRepository ruleOrganismDtlRepository;
	private final AllowableCommentCodeRepository allowableCommentCodeRepository;
	private final RecordGroupRedisService recordGroupRedisService;
	private final SmInstallationRepository smInstallationRepository;
	private final SectionCodeRepository sectionDetailRepository;
	private final OrderHistoryRepository orderHistoryRepository;
	private final FirstLevelReviewTriggerService firstLevelReviewTriggerService;
	private final ResultEntrySpecimenScan resultEntrySpecimenScan;
	private final CustomeResultEntryRepository customeResultEntryRepository;
	private final RlNotifyDetailsRepository rlNotifyDetailsRepository;
	private final TriggerService triggerService;
	private final ResultReleaseService resultReleaseService;
	private final OleResultTextRepository oleResultTextRepository;
	private final ReleaseButtonService releaseButtonService;
	private final RlTechnicianReviewRepository rlTechnicianReviewRepository;
	private final PrEncounterRepository prEncounterRepository;
	/**
	 * This method parses the provided JSON response body into a map of exception
	 * messages. It uses the Jackson `ObjectMapper` to deserialize the JSON string
	 * into a `Map<String, String>`.
	 *
	 * 
	 * @param responseBody The JSON string that represents the response body
	 *                     containing exception messages.
	 * @return A map where the key is a string representing the exception type or
	 *         code, and the value is the corresponding exception message.
	 * @throws JsonProcessingException If there is an error in processing the JSON
	 *                                 string.
	 */
    Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
		return objectMapper.readValue(responseBody, new TypeReference<>() {
		});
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
				throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),
						paramName + " cannot be null or empty");
			}
		});
	}

	public LocalDateTime convertToLocalDateTime(String dateTimeStr) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTimeFormat.dateTimeFormat);
		return LocalDateTime.parse(dateTimeStr, formatter);
	}

	public LocalDateTime convertToLocalDateTimeWithSeconds(String dateTimeStr) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTimeFormat.dateTimeFormatWithSeconds);
		return LocalDateTime.parse(dateTimeStr, formatter);
	}


	Map<String, String> getSpecimenDetails(String specimenNo) throws IOException, InterruptedException {
		String specimenDetailsUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
				.pathSegment("api", "registration", "specimen-details", specimenNo).toUriString();
		HttpResponse<String> specimenDetailsResponse = apiService.makeApiCallForGet(specimenDetailsUrl);
		return objectMapper.readValue(specimenDetailsResponse.body(), new TypeReference<>() {
		});
	}

    /**
     * Retrieves an error message corresponding to the given error code from the repository.
     * If the repository lookup fails, a default error message is returned.
     *
     * @param errorCode the error code for which the corresponding error message is to be retrieved
     * @return the error message associated with the provided error code,
     *         or a default message if an exception occurs during retrieval
     */
    @Override
    public String getErrorMessageByErrorCode(String errorCode,String languageId) {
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
	 * This method fetches the investigation details for a specific specimen number
	 * and facility ID by making an API call to retrieve test code information. It
	 * processes the response and returns a list of InvestigationDTO objects, each
	 * containing test details such as group code, test code, and group test code.
	 *
	 * @param specimenNo the specimen number to fetch investigation details for
	 * @return a list of InvestigationDTO objects containing investigation details
	 * @throws IOException               if there is an issue with making the API
	 *                                   call or parsing the response
	 * @throws InterruptedException      if the thread is interrupted during the API
	 *                                   call
	 * @throws ResourceNotFoundException if the API response does not return a
	 *                                   successful status code
	 */
	public InvestigationDetailsDTO getInvestigationDetails(String specimenNo, String languageId, String userId, String wsNo)
			throws IOException, InterruptedException {
		if(wsNo == null || wsNo.isEmpty()){
			wsNo = CommonVariables.DEFAULT_WS_NO;
		}
		int completedtestCount = 0;
		validateInputParams(new Object[][] { { "Specimen number", specimenNo }, { "LanguageId", languageId } });
		Map<String, String> specimenDetailsMap = getSpecimenDetails(specimenNo);
		String patientId = specimenDetailsMap.get("patientId");
		String facilityId = specimenDetailsMap.get("facilityId");
		String sectionCode = specimenDetailsMap.get("sectionCode");
		checkSpecimenNo(specimenNo, languageId);
		Long specimenValue = Long.parseLong(specimenNo);
		specimenScanService.checkConfidentialAccess(specimenValue, facilityId, userId, languageId);
		LocalDateTime specimenRegisteredTime = convertToLocalDateTimeWithSeconds(specimenDetailsMap.get("specimenRegisteredTime"));
		InvestigationDetailsDTO investigationDetailsDTO = new InvestigationDetailsDTO();
		List<InvestigationDTO> investigationList = new ArrayList<>();
		List<PreviousSpecimenDetailsDTO> previousSpecimenDetailsList = new ArrayList<>();
		String rlTestResultUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "investigation-details", specimenNo, facilityId).toUriString();
		log.debug("Calling API: {}", rlTestResultUrl);
		HttpResponse<String> rlTestResultResponse = apiService.makeApiCallForGet(rlTestResultUrl);
		log.debug("API Response Status Code: {}", rlTestResultResponse.statusCode());
		if (rlTestResultResponse.statusCode() != HttpStatus.OK.value()) {
			log.error("API call failed with response: {}", rlTestResultResponse.body());
			Map<String, String> exceptionMessage = getExceptionMessage(rlTestResultResponse.body());
			log.error("Error Code: {}, Error Message: {}", exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		log.debug("API call successful. Response body: {}", rlTestResultResponse.body());
		List<Map<String, Object>> rlTestResultMap = objectMapper.readValue(rlTestResultResponse.body(),
				new TypeReference<>() {
				});
		List<Map<String, String>> previousDate = getPreviousSpecimenDates(patientId, specimenNo, facilityId,
				sectionCode, specimenRegisteredTime);
		Map<String, Map<String, String>> previousResultsMap = new LinkedHashMap<>();
		String firstKey;
		String firstKeyDate;
		if (!previousDate.isEmpty()) {
			firstKey = previousDate.get(0).keySet().iterator()
					.next(); /* get the first previous specimenNo for the given patientId */
			firstKeyDate = previousDate.get(0).get(firstKey);
			List<Map<String, Object>> displayPrevResult = displayPrevResult(firstKey);
			displayPrevResult.forEach(previousResult -> previousResult.forEach(
					(key, value) -> previousResultsMap.put(key, objectMapper.convertValue(value, new TypeReference<>() {
					}))));
			for (int i = 0; i < previousDate
					.size(); i++) {
				Map<String, String> dates = previousDate.get(i);
				PreviousSpecimenDetailsDTO previousDetails = new PreviousSpecimenDetailsDTO();
				String prevSpec = dates.keySet().iterator().next();
				Object prevSpecDate = dates.get(prevSpec);
				previousDetails.setPreviousSpecimen(prevSpec);
				previousDetails.setPreviousSpecimenRegisteredDate(prevSpecDate);
				previousSpecimenDetailsList.add(previousDetails);
			}
		} else {
			firstKey = null;
			firstKeyDate = null;
		}

		List<String> listOfTestCodes = rlTestResultMap.stream()
				.map(result -> result.get("testCode"))
				.filter(Objects::nonNull)
				.map(String::valueOf)
				.collect(Collectors.toList());

		String computeButtonIndicator = calculateComputeRedIndicator(specimenNo,facilityId,patientId,listOfTestCodes);
		boolean isTextBlockEnable = false;
		Map<String, Object> alertBoxMap = new HashMap<>();
		Map<String ,Object> patientData = getDaysAndGenderForPatient(patientId);
		Optional<String> parameterStopCriStr = smFunctionControlRepository.getStopCriticalStr();

		String age = String.valueOf(patientData.get("dateOfBirth"));
		String sex = patientData.get("sex") != null ? patientData.get("sex").toString() : "Unknown";
		for (Map<String, Object> result : rlTestResultMap) {
			String testCode = result.get("testCode").toString();
			String numericPrefix = result.get("numericPrefix") != null ? result.get("numericPrefix").toString() : null;
			String status=result.get("status")!= null ? result.get("status").toString():null;
			List<String> groupTypes = sectionDetailRepository.findGroupType(testCode, languageId, facilityId);
            String isTextEnable =  testCodeRepository.findTextBlockIsEnableByTestCode(testCode);
			String groupTestCode = result.get("groupTestCode").toString();
			log.debug("Processing testCode: {}", testCode);
			String criticalRange = YesOrNoValue.NO.getValue();
			String resultCommentCode1 = result.get("resultCommentCode1") != null ? result.get("resultCommentCode1").toString() : null;
			String resultCommentCode2 = result.get("resultCommentCode2") != null ? result.get("resultCommentCode2").toString() : null;
			String resultCommentCode3 = result.get("resultCommentCode3") != null ? result.get("resultCommentCode3").toString() : null;
			String resultCommentCode4 = result.get("resultCommentCode4") != null ? result.get("resultCommentCode4").toString() : null;
			String resultCommentDesc1 = result.get("resultCommentDesc1") != null ? result.get("resultCommentDesc1").toString() : null;
			String resultCommentDesc2 = result.get("resultCommentDesc2") != null ? result.get("resultCommentDesc2").toString() : null;
			String resultCommentDesc3 = result.get("resultCommentDesc3") != null ? result.get("resultCommentDesc3").toString() : null;
			String resultCommentDesc4 = result.get("resultCommentDesc4") != null ? result.get("resultCommentDesc4").toString() : null;
			String numericResult = result.get("numericResult") != null ? result.get("numericResult").toString() : null;
			String highLowInd = result.get("highLowInd") != null ? result.get("highLowInd").toString() : null;
			PreUpdateDTO value = getPreUpdateDTO(result, facilityId, resultCommentCode1, patientId);
			investigationDetailService.preUpdate(value, sectionCode, facilityId, userId, String.valueOf(1));
            Map<String, Object> postQueryResult = postQuery(specimenNo, patientId, result.get("testCode").toString(), facilityId, languageId, resultCommentCode1, status, groupTestCode);
			String configCode = postQueryResult.get("code") != null ? postQueryResult.get("code").toString() : null;
			Integer noOfDecimal = postQueryResult.get("noOfDecimals") != null ? Integer.parseInt(postQueryResult.get("noOfDecimals").toString()) : null;
			Integer significantDigit = postQueryResult.get("significantDigit") != null ? Integer.parseInt(postQueryResult.get("significantDigit").toString()) : null;
			createRecordGroupForFunctionAndDerivedTestCodes(userId, configCode, status, groupTestCode, testCode, noOfDecimal, significantDigit, resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4);
			if ("O".equalsIgnoreCase(postQueryResult.get("resStat") != null ? postQueryResult.get("resStat").toString() : null)) {
				String errorCode = ErrorCodes.ERROR_RL3136;
				String errorMsg = errorCode + " - " + smMessageViewRepository.getErrorMessage(errorCode, languageId);
				alertBoxMap.put(testCode, errorMsg);

			}
			String detailBlockStatus = value.getStatus() != null ? value.getStatus() : Variables.O;
			boolean isValidStatus = Arrays.asList(Variables.O,Variables.H).contains(detailBlockStatus);
			CriticalCheckIndicatorDTO checkIndicatorDTO = CriticalCheckIndicatorDTO.builder().specimenNo(specimenNo).languageId(languageId).userId(userId).testCode(testCode).groupTestCode(groupTestCode).numericResult(numericResult).numericPrefix(numericPrefix).facilityId(facilityId).patientId(patientId).build();
			Map<String, Object> getCriticalCheckIndicator = getCriticalCheckIndicator(checkIndicatorDTO);
			String criticalCheck = getCriticalCheckIndicator.get("criticalValue") != null ? getCriticalCheckIndicator.get("criticalValue").toString() : null;
			if(highLowInd == null && value.getNumericResult() != null && isValidStatus) {
				Double numericResultVal = helperService.parseDoubleSafe(value.getNumericResult(), 0.0);
				Map<String, Object> highOrLowIndicator = getAgeRangeInResult(sex, age,testCode, specimenNo,facilityId,value.getNumericPrefix(),numericResultVal,patientId);
				highLowInd = String.valueOf(highOrLowIndicator.getOrDefault("highLowIndicator", null));
				criticalRange = String.valueOf(highOrLowIndicator.getOrDefault("criticalRange", Variables.N));
				if(criticalCheck == null) {
					Map<String,Object> criticalValues = getAgeRangeForCritical(testCode,
											helperService.safeCastObjectToString(highOrLowIndicator.get("testMethodCode")),
											helperService.safeCastObjectToInt(highOrLowIndicator.get("intervalSequenceNumber"),1),
											sex, Integer.parseInt(age), facilityId);
					Double lowValueCritical = helperService.safeCastObjectToDouble(criticalValues.get(LOW_VALUE_CRITICAL), null);
					Double highValueCritical = helperService.safeCastObjectToDouble(criticalValues.get(HIGH_VALUE_CRITICAL), null);
					criticalCheck = getCriticalReview(numericResultVal, numericPrefix,criticalRange,lowValueCritical, highValueCritical , parameterStopCriStr,Variables.V);
				}
			}

			if("N".equalsIgnoreCase(postQueryResult.get("textBlockEnable") !=null ? postQueryResult.get("textBlockEnable").toString():null)) {
				isTextBlockEnable = true;
			}
			if(testCode != null && testCode.equals(groupTestCode)) {
				groupTestCode = null;
			}
			String groupCode = postQueryResult.get("code") != null ? postQueryResult.get("code").toString() : null;
			TestCode detailsByTestCode = getDetailsByTestCode(testCode);
			String useEditorFeature = (detailsByTestCode != null && detailsByTestCode.getUseEditorFeature() != null) ? detailsByTestCode.getUseEditorFeature() : Variables.N;
			InvestigationDTO investigationDTO = new InvestigationDTO();
			investigationDTO.setCriticalValue(criticalCheck);
			investigationDTO.setNumericResultYn(
					postQueryResult.get("numericResultYn") != null && "Y".equals(postQueryResult.get("numericResultYn").toString())
							? Boolean.TRUE.booleanValue() : Boolean.FALSE.booleanValue()
					);
			Long resultCount = patientRbcPhenotypeRepository.countResultComments(sectionCode,testCode,languageId);
			investigationDTO.setCommentResult(resultCount > 0 ? true : false);
			investigationDTO.setIsTextEnable(isTextEnable != null ? isTextEnable : "N");
			investigationDTO.setTest(testCode);
			investigationDTO.setGroup(groupTestCode);
			investigationDTO.setGroupCode(groupCode);
			investigationDTO.setNumericPrefix(numericPrefix);
			investigationDTO.setNumericResult(numericResult);
			investigationDTO.setCompletedNumericResultHighLowInd(highLowInd);
			investigationDTO.setCriticalCheckIndicator(YesOrNoValue.YES.getValue().equalsIgnoreCase(criticalCheck));
			investigationDTO.setTextBlockEnable(isTextBlockEnable);
			investigationDTO.setHc(result.get("hideResultComments")!=null?result.get("hideResultComments").toString():null);
			investigationDTO.setUseEditorFeature(useEditorFeature);
			investigationDTO.setColorCodeForGroup(postQueryResult.get("colorCodeForGroupTest") != null
					? postQueryResult.get("colorCodeForGroupTest").toString()
					: null);
			investigationDTO.setColorCodeForTest(
					postQueryResult.get("colorCodeForTest") != null ? postQueryResult.get("colorCodeForTest").toString()
							: null);
			investigationDTO.setColorCodeForNumResult(postQueryResult.get("colorCodeForNumericResult") != null
					? postQueryResult.get("colorCodeForNumericResult").toString()
					: null);
			investigationDTO.setColorCodeForTestReferredOut(postQueryResult.get("colorCodeForTestReferredOut") != null
					? postQueryResult.get("colorCodeForTestReferredOut").toString()
					: null);
			if (groupTypes != null && !groupTypes.isEmpty() && groupTypes.get(0) != null) {
				investigationDTO.setGroupStatus(groupTypes.get(0));
			}
			investigationDTO.setResultCommentCriticalCheck(postQueryResult.get("resultCommentCriticalCheck") != null ? postQueryResult.get("resultCommentCriticalCheck").toString() : null);
			if (previousResultsMap.containsKey(testCode)) {
				Map<String, String> previousResult = previousResultsMap.get(testCode);
				investigationDTO.setPreviousSpecimen(firstKey);
				investigationDTO.setPreviousSpecimenRegistered(firstKeyDate);
				investigationDTO.setPreviousResult(previousResult.get("prevNumericResult"));
				investigationDTO.setPreviousNumeric(previousResult.get("prevNumericPrefix"));
			}


			investigationDTO.setResultCommentCode1(resultCommentCode1);
			investigationDTO.setResultCommentCode2(resultCommentCode2);
			investigationDTO.setResultCommentCode3(resultCommentCode3);
			investigationDTO.setResultCommentCode4(resultCommentCode4);
			investigationDTO.setResultCommentDesc1(resultCommentDesc1);
			investigationDTO.setResultCommentDesc2(resultCommentDesc2);
			investigationDTO.setResultCommentDesc3(resultCommentDesc3);
			investigationDTO.setResultCommentDesc4(resultCommentDesc4);
			String addWork = result.get("addWorkCount") != null ? result.get("addWorkCount").toString() : null;
			investigationDTO.setAddWork(addWork);
			investigationDTO.setStatus(status);
			if (TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForGroupTest"))
					&& TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForTest"))) {
				completedtestCount++;
				Map<String, Object> completedNumResultValues = getCompletedNumResultValues(specimenNo, testCode);

				investigationDTO.setCompletedNumericResultHighLowInd(completedNumResultValues.get("highLowInd") != null
						? completedNumResultValues.get("highLowInd").toString()
						: null);
				investigationDTO
						.setCompletedNumericPrefix(completedNumResultValues.get("completedNumericPrefix") != null
								? completedNumResultValues.get("completedNumericPrefix").toString()
								: null);
				investigationDTO
						.setCompletedNumericResult(completedNumResultValues.get("completedNumericResult") != null
								? completedNumResultValues.get("completedNumericResult").toString()
								: null);
			}
			//Implemented previous result test and comment handling to achieve the intended behavior. - Nethaji
			List<ResultTextCodeDTO> textCodePreviousResult = getTextCodeForPreviousResult(specimenNo,  patientId, facilityId,  groupTestCode == null ? testCode : groupTestCode, testCode, userId, languageId, wsNo);
			investigationDTO.setResultText(textCodePreviousResult);
			Map<String, Object> previousResultDTO = getPreviousResultComments(patientId,
					specimenNo, facilityId, languageId, null, testCode);
			Object previousResultComments = previousResultDTO.get("value");
			@SuppressWarnings("unchecked")
			List<Map<String, Object>> resultCommentList =
					previousResultComments instanceof List ? (List<Map<String, Object>>) previousResultComments : Collections.emptyList();
			investigationDTO.setResultComment(resultCommentList);
			investigationList.add(investigationDTO);
			log.debug("Created InvestigationDTO: {}", investigationDTO);
		}
		List<InvestigationResultDTO> investigationResultDTOList = new ArrayList<>();
		investigationList.stream().forEach(dto->{
			InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
			investigationResultDTO.setTestCode(dto.getTest());
			investigationResultDTO.setNumericResult(dto.getNumericResult());
			investigationResultDTO.setNumericPrefix(dto.getNumericPrefix());
			investigationResultDTO.setGroupCode(dto.getGroup());
			investigationResultDTOList.add(investigationResultDTO);
		});
		for(InvestigationDTO investigationDTO : investigationList) {
			Map<String, Object> highORLowIndicatorBasedOnTestCode = getHighORLowIndicatorBasedOnTestCode(investigationDTO.getNumericResult(), investigationDTO.getTest(), investigationDTO.getNumericPrefix(), facilityId, patientId, specimenNo, userId, languageId, null, investigationResultDTOList);
		    investigationDTO.setNumericResult(helperService.safeCastObjectToString(highORLowIndicatorBasedOnTestCode.get("finalNumericResult")));
			String numericPrefix  = helperService.safeCastObjectToString(highORLowIndicatorBasedOnTestCode.get("numericPrefix"));
			if(numericPrefix == null) {
				numericPrefix = investigationDTO.getNumericPrefix();
			}
			investigationDTO.setNumericPrefix(numericPrefix);
			investigationDTO.setCriticalValue(helperService.safeCastObjectToString(highORLowIndicatorBasedOnTestCode.get("criticalValue")));
			investigationDTO.setCriticalCheckIndicator("Y".equals(investigationDTO.getCriticalValue()));
			investigationDTO.setCompletedNumericResultHighLowInd(helperService.safeCastObjectToString(highORLowIndicatorBasedOnTestCode.get("highLowIndicator")));
		}
		investigationDetailsDTO.setInvestigationDetailsList(investigationList);
		investigationDetailsDTO.setSpecimenDetailsList(previousSpecimenDetailsList);
		investigationDetailsDTO.setAlertBoxMap(alertBoxMap);
		Object[] remarkResult = resultEntryRepository.findLatestRemarkBySpecimenNo(specimenNo);
		if (remarkResult != null && remarkResult.length > 0 && remarkResult[0] != null) {
			investigationDetailsDTO.setRemarkText(remarkResult[0].toString());
		} else {
			investigationDetailsDTO.setRemarkText(null);
		}
		investigationDetailsDTO.setComputeButtonRedIndicator("Y".equalsIgnoreCase(computeButtonIndicator));
		log.debug("Total number of investigations fetched: {}", investigationList.size());
		investigationDetailsDTO.setEnableDisableModify(getUserDepartmentModifyResult(userId, facilityId, sectionCode, languageId));
		investigationDetailsDTO.setAttachImageYn(completedtestCount == investigationResultDTOList.size());
		return investigationDetailsDTO;
	}

	/**
	 * Determines the critical high or low indicator for a given test result using
	 * data provided in a {@link CriticalCheckIndicatorDTO} object.
	 *
	 * @param checkIndicatorDTO DTO containing all required test and patient details.
	 * @return A map containing the critical indicator information (e.g., high/low flags).
	 * @throws IOException          If an I/O error occurs during processing.
	 * @throws InterruptedException If the operation is interrupted.
	 */
	private Map<String, Object> getCriticalCheckIndicator(CriticalCheckIndicatorDTO checkIndicatorDTO) throws IOException, InterruptedException {
		InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
		investigationResultDTO.setTestCode(checkIndicatorDTO.getTestCode());
		investigationResultDTO.setGroupCode(checkIndicatorDTO.getGroupTestCode());
		investigationResultDTO.setNumericResult(checkIndicatorDTO.getNumericResult());
		investigationResultDTO.setNumericPrefix(checkIndicatorDTO.getNumericPrefix());
		return getHighORLowIndicatorBasedOnTestCode(
				checkIndicatorDTO.getNumericResult(),
				checkIndicatorDTO.getTestCode(),
				checkIndicatorDTO.getNumericPrefix(),
				checkIndicatorDTO.getFacilityId(),
				checkIndicatorDTO.getPatientId(),
				checkIndicatorDTO.getSpecimenNo(),
				checkIndicatorDTO.getUserId(),
				checkIndicatorDTO.getLanguageId(),
				null,
				List.of(investigationResultDTO)
		);
	}

	/**
	 * Implementation of PL/SQL procedure BUT_COMPUTE_RED.
	 *
	 * Checks review flags for a given specimen, facility, and patient.
	 * If any review flag is marked as 'Y' or if path review is not null,
	 * sets changeCol to 'Y'.
	 *
	 * @param specimenNo the specimen number
	 * @param facilityId the facility ID
	 * @param patientId  the patient ID
	 */
	public String calculateComputeRedIndicator(String specimenNo, String facilityId, String patientId, List<String> testCodes) throws IOException, InterruptedException{
		if (testCodes != null && !testCodes.isEmpty()) {
        if (rlTestCodeRepository.countMatchingTestCodes(testCodes) > 0) {
            return Variables.Y;
        }
    }

    List<TestReviewFlagsDTO> testReviewFlags = rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId, patientId);

    for (TestReviewFlagsDTO flag : testReviewFlags) {
        if (Variables.Y.equals(flag.getTechReviewYn()) || Variables.Y.equals(flag.getCommentReviewYn())
                || Variables.Y.equals(flag.getResultCommentReviewYn()) || Variables.Y.equals(flag.getDeltaCheckYn())
                || Variables.Y.equals(flag.getDeltaCommCheckYn()) || Variables.Y.equals(flag.getDeltaOrgCheckYn())
                || Variables.Y.equals(flag.getQltyReviewYn()) || Variables.Y.equals(flag.getSpecRuleReviewYn())
                || flag.getPathReviewYn() != null) {
            return Variables.Y;
        }
    }

    return Variables.N;
  }


	/**
	 * Creates a record group for a given function and its associated derived test codes.
	 *
	 * This method is responsible for creating a new record group configuration based on the
	 * provided parameters, including test codes, formatting details, and result comment codes.</p>
	 *
	 * @param userId             the ID of the user performing the operation
	 * @param configCode         the configuration code for the record group
	 * @param status             the status of the record group (e.g., active, inactive)
	 * @param groupTestCode      the main test code representing the group
	 * @param testCode           the specific test code being associated
	 * @param noOfDecimal        the number of decimal places to retain in result values
	 * @param significantDigit   the number of significant digits for result formatting
	 * @param resultCommentCode1 optional result comment code 1 (e.g., for normal result)
	 * @param resultCommentCode2 optional result comment code 2 (e.g., for abnormal result)
	 * @param resultCommentCode3 optional result comment code 3 (e.g., for borderline result)
	 * @param resultCommentCode4 optional result comment code 4 (e.g., for critical result)
	 */
    void createRecordGroupForFunctionAndDerivedTestCodes(String userId, String configCode, String status, String groupTestCode, String testCode, Integer noOfDecimal, Integer significantDigit, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4) {
		log.info("Creating record group for configCode={}, status={}, groupTestCode={}, testCode={}", configCode, status, groupTestCode, testCode);
		if (Variables.F.equals(configCode)) {
			if (!Arrays.asList(Variables.R, Variables.P).contains(status)) {
				log.debug("Creating FUNCTION record group (primary) for status={}", status);
				recordGroupRedisService.createRecordGroup(Variables.FUNCTION, "Result", userId, helperService.getCurrentDate());
				Map<String, Object> addRow = new HashMap<>();
				addRow.put("Group_Test_Code", groupTestCode);
				addRow.put("Test_Code", testCode);
				addRow.put("No_Of_Decimal", noOfDecimal);
				addRow.put("Significant_Digits", significantDigit);
				addRow.put("Status", status);
				log.debug("Adding row to FUNCTION record group: {}", addRow);
				recordGroupRedisService.addRowToRecordGroup(Variables.FUNCTION, "Result", userId, helperService.getCurrentDate(), addRow);
			}
			log.debug("Creating FUNCTION record group (secondary)");
			recordGroupRedisService.createRecordGroup(Variables.FUN1, "Result", userId, helperService.getCurrentDate());
			Map<String, Object> addRow = new HashMap<>();
			addRow.put("Group_Test_Code", groupTestCode);
			addRow.put("Test_Code", testCode);
			addRow.put("No_Of_Decimal", noOfDecimal);
			addRow.put("Significant_Digits", significantDigit);
			addRow.put("Status", status);
			log.debug("Adding row to FUNCTION secondary group: {}", addRow);
			recordGroupRedisService.addRowToRecordGroup(Variables.FUN1, "Result", userId, helperService.getCurrentDate(), addRow);
		} else if (Variables.D.equals(configCode)) {
			if (!Arrays.asList(Variables.R, Variables.P).contains(status)) {
				log.debug("Creating DERIVE record group (primary) for status={}", status);
				recordGroupRedisService.createRecordGroup(Variables.DERIVE, "Result", userId, helperService.getCurrentDate());
				Map<String, Object> addRow = new HashMap<>();
				addRow.put("Group_Test_Code", groupTestCode);
				addRow.put("Test_Code", testCode);
				addRow.put("Result_Comment_Code1", resultCommentCode1);
				addRow.put("Result_Comment_Code2", resultCommentCode2);
				addRow.put("Result_Comment_Code3", resultCommentCode3);
				addRow.put("Result_Comment_Code4", resultCommentCode4);
				addRow.put("Status", status);
				log.debug("Adding row to DERIVE record group: {}", addRow);
				recordGroupRedisService.addRowToRecordGroup(Variables.DERIVE, "Result", userId, helperService.getCurrentDate(), addRow);
			}
			log.debug("Creating DERIVE record group (secondary)");
			recordGroupRedisService.createRecordGroup(Variables.DERIVE1, "Result", userId, helperService.getCurrentDate());
			Map<String, Object> addRow = new HashMap<>();
			addRow.put("Group_Test_Code", groupTestCode);
			addRow.put("Test_Code", testCode);
			addRow.put("Result_Comment_Code1", resultCommentCode1);
			addRow.put("Result_Comment_Code2", resultCommentCode2);
			addRow.put("Result_Comment_Code3", resultCommentCode3);
			addRow.put("Result_Comment_Code4", resultCommentCode4);
			addRow.put("Status", status);
			log.debug("Adding row to DERIVE secondary group: {}", addRow);
			recordGroupRedisService.addRowToRecordGroup(Variables.DERIVE1, "Result", userId, helperService.getCurrentDate(), addRow);
		}
	}

	/**
	 * Constructs a {@link PreUpdateDTO} object using the given result map and additional parameters.
	 *
	 * @param result             a map containing test result data, typically retrieved from a database or service
	 * @param facilityId         the ID of the facility where the data was modified
	 * @param resultCommentCode1 the result comment code to be assigned
	 * @param patientId          the patient ID associated with the result
	 * @return a fully populated {@link PreUpdateDTO} instance
	 */
	private static PreUpdateDTO getPreUpdateDTO(Map<String, Object> result, String facilityId, String resultCommentCode1, String patientId) {
		PreUpdateDTO value = new PreUpdateDTO();
		value.setNumericPrefix(result.get("numericPrefix") != null ? result.get("numericPrefix").toString() : null);
		value.setNumericResult(result.get("numericResult") != null ? result.get("numericResult").toString() : null);
		value.setStatus(result.get("status") != null ? result.get("status").toString() : null);
		value.setModifiedFacilityId(facilityId);
		value.setResultCommentCode1(resultCommentCode1);
		value.setPatientId(patientId);
		value.setTestRefRangeComment(result.get("testRefRangeComment") != null ? result.get("testRefRangeComment").toString() : null);
		value.setNdTestMethodCode(result.get("testMethodCode") != null ? result.get("testMethodCode").toString() : null);
		value.setAgeRangeLow(result.get("ageRangeLow") != null ? result.get("ageRangeLow").toString() : null);
		value.setAgeRangeHigh(result.get("ageRangeHigh") != null ? result.get("ageRangeHigh").toString() : null);
		value.setHighLowInd(result.get("highLowInd") != null ? result.get("highLowInd").toString() : null);
		value.setAgeSexRangeEnabled(true);
		value.setTestCode(result.get("testCode") != null ? result.get("testCode").toString() : null);
		return value;
	}
	private static PreUpdateDTO flGetPreUpdateDTO(Map<String, Object> result, String facilityId, String resultCommentCode1, String patientId) {
		PreUpdateDTO value = new PreUpdateDTO();
		value.setNumericPrefix(result.get("numericPrefix") != null ? result.get("numericPrefix").toString() : null);
		value.setNumericResult(result.get("numericResult") != null ? result.get("numericResult").toString() : null);
		value.setStatus(result.get("status") != null ? result.get("status").toString() : null);
		value.setModifiedFacilityId(facilityId);
		value.setResultCommentCode1(resultCommentCode1);
		value.setPatientId(patientId);
		value.setTestRefRangeComment(result.get("testRefRangeComment") != null ? result.get("testRefRangeComment").toString() : null);
		value.setNdTestMethodCode(result.get("testMethodCode") != null ? result.get("testMethodCode").toString() : null);
		value.setAgeRangeLow(result.get("ageRangeLow") != null ? result.get("ageRangeLow").toString() : null);
		value.setAgeRangeHigh(result.get("ageRangeHigh") != null ? result.get("ageRangeHigh").toString() : null);
		value.setHighLowInd(result.get("highLowInd") != null ? result.get("highLowInd").toString() : null);
		value.setAgeSexRangeEnabled(true);
		value.setTestCode(result.get("testCode") != null ? result.get("testCode").toString() : null);
		value.setTestUnits(null);
		return value;
	}



	@Override
	public List<PreviousSpecimenRecordsDTO> previousSpecimenRecords(String patientId, String specimenNo,
			String facilityId, String sectionCode, LocalDateTime specimenRegisteredDate)
			throws IOException, InterruptedException {
		List<Map<String, String>> previousDate = getPreviousSpecimenDates(patientId, specimenNo, facilityId,
				sectionCode, specimenRegisteredDate);
		List<PreviousSpecimenRecordsDTO> answer = new ArrayList<>();
		for (int i = 1; i < previousDate.size(); i++) { /* skip the first previous specimenNo for the given patientId */
			Map<String, String> values = previousDate.get(i);
			String secondKey = values.keySet().iterator().next();
			PreviousSpecimenRecordsDTO recordsDTO = new PreviousSpecimenRecordsDTO();
			recordsDTO.setSpecimenNo(secondKey);
			recordsDTO.setPreviousSpecimenRegisteredDate(values.get(secondKey));
			List<Map<String, Object>> displayPrev = displayPrevResult(secondKey);
			Map<String, Object> previousRecordsMap = new LinkedHashMap<>();
			displayPrev.forEach(prev -> prev.forEach((next, value) -> previousRecordsMap.put(next,
					objectMapper.convertValue(value, new TypeReference<>() {
					}))));
			recordsDTO.setPreviousRecords(previousRecordsMap);
			answer.add(recordsDTO);
		}
		return answer;
	}

	/**
	 * Procedure : POST-QUERY(DETAILBLK) This method performs an API call to
	 * retrieve investigation details based on a given test code. It processes the
	 * response to determine whether the test is of type 'F' (Function) or 'D'
	 * (Derived Result) and returns a map containing the appropriate code.
	 *
	 * @param testCode the test code used to fetch investigation details from the
	 *                 API
	 * @return a map containing the 'code' (either "F" or "D") based on the API
	 *         response
	 * @throws IOException          if there is an issue during the API call or JSON
	 *                              parsing
	 * @throws InterruptedException if the thread is interrupted while waiting for
	 *                              the API response
	 */
	@Override
	public Map<String, Object> postQuery(String specimenNo, String patientId, String testCode, String facilityId,
			String languageId, String resultCommentCode1,String status,String groupTestCode) throws IOException, InterruptedException {
		Map<String, Object> postQueryOutputMap = new HashMap<>();
		String code = null;
		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "investigation-details", testCode).toUriString();

		log.debug("Calling API for testCode: {} | URL: {}", testCode, functionYnUrl);

		HttpResponse<String> functionResponse = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", functionResponse.statusCode(), functionResponse.body());

		Map<String, Object> functionYnMap = objectMapper.readValue(functionResponse.body(), new TypeReference<>() {
		});
		log.debug("Parsed API Response Map: {}", functionYnMap);
		String functionYn = (String) functionYnMap.getOrDefault("function", "N");
		String deriveResult = (String) functionYnMap.getOrDefault("deriveResult", "N");
		log.debug("Extracted functionYn: {}, deriveResult: {}", functionYn, deriveResult);
		if ("Y".equals(functionYn)) {
			code = "F";
		} else if ("Y".equals(deriveResult)) {
			code = "D";
		}
		log.debug("Determined code: {}", code);

		Map<String, Object> testCodeDesc = getTestCodeDesc(testCode);
		log.debug("Fetched test code description: {}", testCodeDesc);

		String inhibitReport = testCodeDesc.get("inhibitReport") != null ? testCodeDesc.get("inhibitReport").toString()
				: null;
		String essential = testCodeDesc.get("essential") != null ? testCodeDesc.get("essential").toString() : null;
		String textBlock = testCodeDesc.get("textBlock") != null ? testCodeDesc.get("inhibitReport").toString() : "N";
		postQueryOutputMap.put("code", code);
		String numericResultYn = testCodeDesc.get("numericResult") != null ? testCodeDesc.get("numericResult").toString() : null;
		String fileredTestCode = !testCode.equalsIgnoreCase(groupTestCode) ? groupTestCode : testCode;
		Integer noOfDecimals = testCodeDesc.get("noOfDecimals") != null ? Integer.parseInt(testCodeDesc.get("noOfDecimals").toString()) : null;
		Integer significantDigit = testCodeDesc.get("significantDigit") != null ? Integer.parseInt(testCodeDesc.get("significantDigit").toString()) : null;

		String resultStatus = getRequestDetailStatus(specimenNo, patientId, fileredTestCode, facilityId, languageId);

		String resStat = resultStatus==null?"O":resultStatus;
		log.debug("Request Detail Status: {}", resStat);

		Map<String, Object> testCodeAttributeMap = setTestCodeAttribute(resStat, inhibitReport, essential, specimenNo,
				patientId, testCode, facilityId,status,groupTestCode,null);
		log.debug("testCodeAttributeMap before merging: {}", testCodeAttributeMap);
		String resultCommentCriticalCheck = investigationDetailService.resultCommentCriticalCheck(testCode, resultCommentCode1);
		log.debug("resultCommentCriticalCheck value: {}", resultCommentCriticalCheck);
		if (!testCodeAttributeMap.isEmpty()) {
			Object colorCodeForTest = testCodeAttributeMap.get("colorCodeForTest");
			Object colorCodeForGroupTest = testCodeAttributeMap.get("colorCodeForGroupTest");
			Object colorCodeForNumericResult = testCodeAttributeMap.get("colorCodeForNumericResult");
			Object colorCodeForTestReferredOut = testCodeAttributeMap.get("colorCodeForTestReferredOut");
			postQueryOutputMap.put("colorCodeForTestReferredOut", colorCodeForTestReferredOut);
			postQueryOutputMap.put("colorCodeForTest", colorCodeForTest);
			postQueryOutputMap.put("colorCodeForNumericResult", colorCodeForNumericResult);
			postQueryOutputMap.put("colorCodeForGroupTest", colorCodeForGroupTest);
		}
			postQueryOutputMap.put("numericResultYn", numericResultYn);
			postQueryOutputMap.put("textBlockEnable", textBlock);
			postQueryOutputMap.put("resultCommentCriticalCheck", resultCommentCriticalCheck);
			postQueryOutputMap.put("noOfDecimal", noOfDecimals);
			postQueryOutputMap.put("significantDigit", significantDigit);
			postQueryOutputMap.put("resStat",resultStatus);


		log.debug("Final Output Map: {}", postQueryOutputMap);
		return postQueryOutputMap;
	}

	/**
	 * Procedure : POST-QUERY(DETAILBLK) This method performs an API call to
	 * retrieve investigation details based on a given test code. It processes the
	 * response to determine whether the test is of type 'F' (Function) or 'D'
	 * (Derived Result) and returns a map containing the appropriate code.
	 *
	 * @param testCode the test code used to fetch investigation details from the
	 *                 API
	 * @return a map containing the 'code' (either "F" or "D") based on the API
	 *         response
	 * @throws IOException          if there is an issue during the API call or JSON
	 *                              parsing
	 * @throws InterruptedException if the thread is interrupted while waiting for
	 *                              the API response
	 */

	public Map<String, Object> flpostQuery(String specimenNo, String patientId, String testCode, String facilityId,
										 String languageId, String resultCommentCode1,String status,String groupTestCode) throws IOException, InterruptedException {
		Map<String, Object> postQueryOutputMap = new HashMap<>();
		String code = null;

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "investigation-details", testCode).toUriString();

		log.debug("Calling API for testCode: {} | URL: {}", testCode, functionYnUrl);

		HttpResponse<String> functionResponse = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", functionResponse.statusCode(), functionResponse.body());

		Map<String, Object> functionYnMap = objectMapper.readValue(functionResponse.body(), new TypeReference<>() {
		});
		log.debug("Parsed API Response Map: {}", functionYnMap);
		String functionYn = (String) functionYnMap.getOrDefault("function", "N");
		String deriveResult = (String) functionYnMap.getOrDefault("deriveResult", "N");
		log.debug("Extracted functionYn: {}, deriveResult: {}", functionYn, deriveResult);
		if ("Y".equals(functionYn)) {
			code = "F";
		} else if ("Y".equals(deriveResult)) {
			code = "D";
		}
		log.debug("Determined code: {}", code);

		Map<String, Object> testCodeDesc = getTestCodeDesc(testCode);
		log.debug("Fetched test code description: {}", testCodeDesc);

		String inhibitReport = testCodeDesc.get("inhibitReport") != null ? testCodeDesc.get("inhibitReport").toString()
				: null;
		String essential = testCodeDesc.get("essential") != null ? testCodeDesc.get("essential").toString() : null;
		String textBlock = testCodeDesc.get("textBlock") != null ? testCodeDesc.get("inhibitReport").toString() : "N";
		postQueryOutputMap.put("code", code);
		String numericResultYn = testCodeDesc.get("numericResult") != null ? testCodeDesc.get("numericResult").toString() : null;
		String fileredTestCode = !testCode.equalsIgnoreCase(groupTestCode) ? groupTestCode : testCode;
		Integer noOfDecimals = testCodeDesc.get("noOfDecimals") != null ? Integer.parseInt(testCodeDesc.get("noOfDecimals").toString()) : null;
		Integer significantDigit = testCodeDesc.get("significantDigit") != null ? Integer.parseInt(testCodeDesc.get("significantDigit").toString()) : null;
		Object methodCodeObj = testCodeDesc.get("testMethodCode");
		String testMethodCode = helperService.safeCastObjectToString(methodCodeObj);

		String resStat = flGetRequestDetailStatus(specimenNo, patientId, fileredTestCode, facilityId);
		log.debug("Request Detail Status: {}", resStat);

		Map<String, Object> testCodeAttributeMap = setTestCodeAttribute(resStat, inhibitReport, essential, specimenNo,
				patientId, testCode, facilityId,status,groupTestCode,Variables.FIRST_LEVEL_REVIEW);
		log.debug("testCodeAttributeMap before merging: {}", testCodeAttributeMap);
		String resultCommentCriticalCheck = investigationDetailService.resultCommentCriticalCheck(testCode, resultCommentCode1);
		log.debug("resultCommentCriticalCheck value: {}", resultCommentCriticalCheck);
		if (!testCodeAttributeMap.isEmpty()) {
			Object colorCodeForTest = testCodeAttributeMap.get("colorCodeForTest");
			Object colorCodeForGroupTest = testCodeAttributeMap.get("colorCodeForGroupTest");
			Object colorCodeForNumericResult = testCodeAttributeMap.get("colorCodeForNumericResult");
			Object colorCodeForTestReferredOut = testCodeAttributeMap.get("colorCodeForTestReferredOut");
			postQueryOutputMap.put("colorCodeForTestReferredOut", colorCodeForTestReferredOut);
			postQueryOutputMap.put("colorCodeForTest", colorCodeForTest);
			postQueryOutputMap.put("textBlockEnable", textBlock);
			postQueryOutputMap.put("colorCodeForNumericResult", colorCodeForNumericResult);
			postQueryOutputMap.put("colorCodeForGroupTest", colorCodeForGroupTest);
			postQueryOutputMap.put("resultCommentCriticalCheck", resultCommentCriticalCheck);
			postQueryOutputMap.put("testMethodCode", testMethodCode);

		}

		postQueryOutputMap.put("numericResultYn", numericResultYn);
		postQueryOutputMap.put("textBlockEnable", textBlock);
		postQueryOutputMap.put("resultCommentCriticalCheck", resultCommentCriticalCheck);
		postQueryOutputMap.put("noOfDecimal", noOfDecimals);
		postQueryOutputMap.put("significantDigit", significantDigit);

		log.debug("Final Output Map: {}", postQueryOutputMap);
		return postQueryOutputMap;
	}


	/**
	 * Procedure: GET_REQUEST_DETAIL_STATUS Retrieves the color code based on the
	 * provided parameters by making an API call.
	 * 
	 * @param specimenNo The specimen number for the request.
	 * @param patientId  The patient ID associated with the request.
	 * @param testCode   The test code associated with the request.
	 * @param facilityId The facility ID associated with the request.
	 * @return The color code as a string retrieved from the API.
	 * @throws IOException          If an I/O exception occurs while making the API
	 *                              call.
	 * @throws InterruptedException If the thread is interrupted while making the
	 *                              API call.
	 * @throws BusinessException    If the API response is not successful.
	 */
	private String getRequestDetailStatus(String specimenNo, String patientId, String testCode, String facilityId,
			String languageId) throws IOException, InterruptedException {
		String getColorCodeUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
				.pathSegment("api", "registration", "get-color-code", specimenNo, patientId, testCode, facilityId)
				.toUriString();
		log.debug("Calling API to get color code: {}", getColorCodeUrl);
		HttpResponse<String> getColorCodeResponse = apiService.makeApiCallForGet(getColorCodeUrl);
		log.debug(
				"Successfully retrieved request detail status for SpecimenNo: {}, PatientId: {}, TestCode: {}, FacilityId: {}",
				specimenNo, patientId, testCode, facilityId);
		Map<String, String> requestDetailStatusMap = objectMapper.readValue(getColorCodeResponse.body(),
				new TypeReference<>() {
				});
		return requestDetailStatusMap.get("resStat")!=null?requestDetailStatusMap.get("resStat"):"O";
	}

	private boolean isSpecimenReferredOut(String specimenNo, String patientId, String testCode, String facilityId,String groupTestCode) {
		log.debug("Checking referred specimen for Facility ID: {}, Specimen No: {}, Patient ID: {}", facilityId,
				specimenNo, patientId, testCode);

		int count = resultEntryRepository.countReferredSpecimens(specimenNo,patientId,testCode, facilityId, groupTestCode);
		log.debug("Referred specimen count: {}", count);
		return count > 0;

	}

	/**
	 * Procedure: GET_REQUEST_DETAIL_STATUS
	 * Retrieves the request detail status based on the provided parameters.
	 *
	 * @param specimenNo The specimen number for the request
	 * @param patientId The patient ID associated with the request
	 * @param testCode The test code associated with the request
	 * @param facilityId The facility ID associated with the request
	 * @return The final status
	 * @throws ResourceNotFoundException If no values are found for the provided parameters
	 */
    String flGetRequestDetailStatus(String specimenNo, String patientId, String testCode, String facilityId){
		log.debug("Fetching request detail status for SpecimenNo: {}, PatientId: {}, TestCode: {}, FacilityId: {}", specimenNo, patientId, testCode, facilityId);
		String vStat = null;
		Integer vCount = null;

		List<Object[]> requestDetailStatus = rlRequestDetailRepository.requestDetailStatus(specimenNo, patientId, testCode, facilityId);

		if (requestDetailStatus != null && !requestDetailStatus.isEmpty()) {
			Object[] value = requestDetailStatus.get(0);
			if (value != null && value.length > 0) {
				vStat = (value[0] != null) ? value[0].toString() : Variables.O;
			} else {
				vStat = Variables.O;
			}
		} else {
			vStat = Variables.O;
		}

		if (vStat == null) {
			log.error("Failed to retrieve values for SpecimenNo: {}, PatientId: {}, TestCode: {}, FacilityId: {}",
					specimenNo, patientId, testCode, facilityId);
			throw new ResourceNotFoundException(ErrorCodes.ERROR_RL3136,
					"Error with data in RL_REQUEST_DETAIL..."
			);
		}
		if ("O".equals(vStat)) {
			vCount = rlTestResultRepository.countTestResultsWithStatusA(specimenNo, testCode, facilityId);
			if (vCount != null && vCount > 0) {
				vStat = "A";
			}
		}
		log.debug("Successfully retrieved request detail status for SpecimenNo: {}, PatientId: {}, TestCode: {}", specimenNo, patientId, testCode);
		return vStat;
	}

	/**
	 * Determines the test code attribute based on the result status, inhibit report
	 * flag, and essential flag. Procedure: SET_TEST_CODE_ATTRIBUTE
	 *
	 * @param resStat       the result status (e.g., "O" for open, etc.).
	 * @param inhibitReport the flag indicating if the report should be inhibited
	 *                      (e.g., "Y" or "N").
	 * @param essential     the flag indicating if the test is marked as essential
	 *                      (e.g., "Y" or "N")
	 * @return the determined test code attribute, either "INHIBIT_YN_VA",
	 *         "ESSENTIAL_VA", "REFERREDOUT_VA", or {@code null} if no condition is
	 *         met.
	 */
    Map<String, Object> setTestCodeAttribute(String resStat, String inhibitReport, String essential,
                                             String specimenNo, String patientId, String testCode, String facilityId, String status, String groupTestCode, String callingFunction) {

		log.debug(
				"Checking test code attributes with - resStat: {}, inhibitReport: {}, essential: {}, facilityId: {}, specimenNo: {}, patientId: {}, testCode: {}, groupTestCode: {}",
				resStat, inhibitReport, essential, facilityId, specimenNo, patientId, testCode);

		Map<String, Object> testCodeAttributemap = new HashMap<>();
		boolean isReferred = isSpecimenReferredOut(specimenNo, patientId, testCode, facilityId,groupTestCode);

		if (isReferred) {
			log.debug("Specimen is referred. Returning REFERRED_OUT.");
			testCodeAttributemap.put("colorCodeForTestReferredOut", TestStatusEnum.REFERRED_OUT.getValue());
		}
		if ("Y".equals(inhibitReport)) {
			testCodeAttributemap.put("colorCodeForNumericResult", TestStatusEnum.INHIBIT_YN.getValue());
		}
		if ("Y".equals(essential) && !List.of("R", "P", "A").contains(resStat != null ? resStat : "O")	) {
			testCodeAttributemap.put("colorCodeForTest", TestStatusEnum.ESSENTIAL.getValue());
		}
        if(ResultStatusEnum.PENDING.getValue().equalsIgnoreCase(resStat) || ResultStatusEnum.REVIEWED.getValue().equalsIgnoreCase(resStat)){
			testCodeAttributemap.put("colorCodeForTest", TestStatusEnum.COMPLETED.getValue());
		}
		// Handling Resulted and Abnormal attributes
		if (ResultStatusEnum.PENDING.getValue().equals(resStat) || ResultStatusEnum.REVIEWED.getValue().equals(resStat)) {
			testCodeAttributemap.put("colorCodeForGroupTest", TestStatusEnum.COMPLETED.getValue());
			testCodeAttributemap.put("colorCodeForTest",TestStatusEnum.COMPLETED.getValue());
		}
		if(Variables.FIRST_LEVEL_REVIEW.equals(callingFunction))
		{
			if (ResultStatusEnum.ABNORMAL.getValue().equals(resStat)) {
				testCodeAttributemap.put("colorCodeForGroupTest", TestStatusEnum.GROUPTESTCODE.getValue());
				testCodeAttributemap.put("colorCodeForTest",TestStatusEnum.GROUPTESTCODE.getValue());
			}
			// Handling Test Abnormal attributes
			if (ResultStatusEnum.ABNORMAL.getValue().equals(status == null ? "O" : status)) {
				testCodeAttributemap.put("colorCodeForTest", TestStatusEnum.ABNORMALTEST.getValue());
			}
		}


		return testCodeAttributemap;
	}

	@Override
	public Map<String, Object> resultEntryFormInit(SpecimenListRequestDto request, Pageable pageable) throws IOException, InterruptedException {

		String callingFunction = (request.getCallingFunction() != null) ? request.getCallingFunction() : Variables.RES;
		String priority = (request.getPriority() != null) ? request.getPriority() : null;
		String searchKeyword = (request.getSearchKeyword() != null) ? request.getSearchKeyword().toUpperCase() : null;
		String facilityId = (request.getFacilityId() != null) ? request.getFacilityId() : null;
		String sectionCode = (request.getSectionCode() != null) ? request.getSectionCode() : null;
		String languageId = (request.getLanguageId() != null) ? request.getLanguageId() : null;
		String userId = (request.getUserId() != null) ? request.getUserId() : null;
		String performSiteCode = (request.getPerformSiteCode() != null) ? request.getPerformSiteCode() : null;
		String workGroupCode = (request.getWorkGroupCode() != null) ? request.getWorkGroupCode() : null;
		String isloadingPageIdentification = request.getLoadingPageIdentification();
		log.debug(
				"Initializing result entry form with facilityId: {}, sectionCode: {}, languageId: {}, userId: {}, performSiteCode: {}, workGroupCode: {}, callingFunction: {}, priority: {}, searchKeyword: {}",
				facilityId, sectionCode, languageId, userId, performSiteCode, workGroupCode, callingFunction, priority,
				searchKeyword);
		whenValidateControlBlk(facilityId,userId,sectionCode,workGroupCode,languageId);
		specimenListService.getSiteDetails(performSiteCode,request.getSectionCode(),facilityId,userId,languageId);
		int statCount = 0;
		int urgentCount = 0;
		int routineCount = 0;
		Map<String, Object> specimenResultData = new HashMap<>();
		String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);
		List<ListOfSpecimenResultDTO> listOfSpecimenResultsDto = new ArrayList<>();
		String sectionIndicatorUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "getSectionInd").queryParam("sectionCode", sectionCode).toUriString();
		log.debug("Calling API for Section Indicator with URL: {}", sectionIndicatorUrl);
		HttpResponse<String> sectionIndicatorResp = apiService.makeApiCallForGet(sectionIndicatorUrl);
		if(Variables.RES.equalsIgnoreCase(callingFunction))
		{
			request.setCallingFunction(Variables.RES);
		}
		specimenListService.appCustomize(request);
		if (sectionIndicatorResp.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(sectionIndicatorResp.body());
			log.error("Failed to fetch Section Indicator. Error Code: {}, Error Message: {}",
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE), exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE) + "- "+ exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		String sectionIndicator = sectionIndicatorResp.body();
		log.debug("Fetched Section Indicator: {}", sectionIndicator);
		String operationalModules = getOperationalModules(facilityId);
		log.debug("Operational Modules: {}", operationalModules);
		// Set Unit Number Status Based on Section Indicator and Operational Modules
		String pInd = (!sectionIndicatorHi.equals(sectionIndicator) && !sectionIndicatorCy.equals(sectionIndicator)
				&& operationalModules.contains(operationalModuleBd)) ? INDICATOR_ON : INDICATOR_OFF;
		specimenResultData.put("pInd", pInd);
		log.debug("Set pInd: {}", pInd);
		// Get Perform Site Details if present
		if ("SA".equals(locationAccessType) || "SS".equals(locationAccessType)) {
			if (StringUtils.isNotBlank(performSiteCode)) {
				log.debug("Fetching Perform Site Description for performSiteCode: {}", performSiteCode);
				Map<String, Object> performSiteDescriptionMap = getSiteDescForResultEntry(performSiteCode, sectionCode,
						facilityId, languageId, locationAccessType, userId);
				specimenResultData.put("performSiteDescription",
						performSiteDescriptionMap.get("performSiteDescription"));
				specimenResultData.put("vStatus", performSiteDescriptionMap.get("vStatus"));
				log.debug("Fetched Perform Site Description: {}",
						performSiteDescriptionMap.get("performSiteDescription"));
			}
		} else {
			specimenResultData.put("performSiteDescription", "");
			specimenResultData.put("vStatus", "");
		}

		Map<String, Integer> fullListForCount = preQueryListOfSpecimenResultCount(
				facilityId, sectionCode, languageId, priority, searchKeyword, workGroupCode,
				locationAccessType, performSiteCode, pageable, callingFunction
		);
		statCount = fullListForCount.getOrDefault("statCount", 0);
		urgentCount = fullListForCount.getOrDefault("urgentCount", 0);
		routineCount = fullListForCount.getOrDefault("routineCount", 0);

		StringBuilder count = new StringBuilder();
		List<Map<String, Object>> specimenResultList = preQueryListOfSpecimenResult(facilityId, sectionCode, languageId,
				priority, searchKeyword, workGroupCode, locationAccessType, performSiteCode, pageable, count, isloadingPageIdentification, callingFunction);

		Long totalRecords = (count != null) ? Long.parseLong(count.toString()) : 0L;
		log.debug("Fetched specimenResultList of size: {}", specimenResultList.size());
		List<ListOfSpecimenResultDTO> statList = new ArrayList<>();
		List<ListOfSpecimenResultDTO> urgentList = new ArrayList<>();
		List<ListOfSpecimenResultDTO> routineList = new ArrayList<>();
		for (Map<String, Object> specimenResult : specimenResultList) {
			ListOfSpecimenResultDTO specimenResultDto = populateSpecimenResults(specimenResult, facilityId, languageId);
			listOfSpecimenResultsDto.add(specimenResultDto);
		}

		Comparator<ListOfSpecimenResultDTO> sortingComparator = getSortingComparator(
				pageable.getSort().toList().get(0));

		statList.sort(sortingComparator);
		urgentList.sort(sortingComparator);
		routineList.sort(sortingComparator);

		listOfSpecimenResultsDto.addAll(statList);
		listOfSpecimenResultsDto.addAll(urgentList);
		listOfSpecimenResultsDto.addAll(routineList);

		int pageSize = (int) Math.min(totalRecords, pageable.getPageSize());
		int start = (int) pageable.getOffset();
		int end = (int) Math.min(start + pageSize, totalRecords);

		if (priority != null) {
			switch (priority.toUpperCase()) {
				case Variables.S -> {
					urgentCount = 0;
					routineCount = 0;
				}
				case Variables.U ->  {
					statCount = 0;
					routineCount = 0;
				}
				case Variables.R -> {
					statCount = 0;
					urgentCount = 0;
				}
			}
		}

		specimenResultData.put("statCount", statCount);
		specimenResultData.put("urgentCount", urgentCount);
		specimenResultData.put("routineCount", routineCount);
		specimenResultData.put("content", listOfSpecimenResultsDto);
		specimenResultData.put("pageNumber", pageable.getPageNumber());
		specimenResultData.put("pageSize", pageable.getPageSize());
		specimenResultData.put("totalRecords", totalRecords);
		specimenResultData.put("totalPages", (int) Math.ceil((double) totalRecords / pageable.getPageSize()));
		log.debug("Result entry form initialized with specimenResultData: {}", specimenResultData);
		return specimenResultData;
	}

	public boolean containsSpecialCharacters(String input) {
		if (input == null) return false;
		return !input.matches("^[a-zA-Z0-9]*$");
	}

	public Comparator<ListOfSpecimenResultDTO> getSortingComparator(Sort.Order order) {
		Comparator<ListOfSpecimenResultDTO> comparator = getComparatorByField(order.getProperty());
		return order.isDescending() ? comparator.reversed() : comparator;
	}

	Comparator<ListOfSpecimenResultDTO> getComparatorByField(String fieldName) {
		return switch (fieldName) {
		case "SPECIMEN_NO" -> Comparator.comparing(ListOfSpecimenResultDTO::getSpecimenNo);
		case "SPEC_REGD_DATE_TIME" -> Comparator.comparing(ListOfSpecimenResultDTO::getRegdDateTime);
		case "ND_LONG_NAME" -> Comparator.comparing(ListOfSpecimenResultDTO::getPatientName);
		case "PATIENT_ID" -> Comparator.comparing(ListOfSpecimenResultDTO::getPatientId);
		case "ND_SEX" -> Comparator.comparing(ListOfSpecimenResultDTO::getGender);
		case "SOURCE_CODE" -> Comparator.comparing(ListOfSpecimenResultDTO::getSourceCode);
		case "ND_UNIT_NO" -> Comparator.comparing(ListOfSpecimenResultDTO::getUnitNumber);
		case "CATEGORY_CODE" -> Comparator.comparing(ListOfSpecimenResultDTO::getCategoryCode);
		case "CATEGORY_YEAR" -> Comparator.comparing(ListOfSpecimenResultDTO::getCategoryYear);
		case "CATEGORY_NUMBER" -> Comparator.comparing(ListOfSpecimenResultDTO::getCategoryNumber);
		default -> Comparator.comparing(ListOfSpecimenResultDTO::getSpecimenNo);
		};
	}

	public String getLocationAccessType(String facilityId, String sectionCode, String userId)
			throws IOException, InterruptedException {
		String locationAccessUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "getNdLocation", facilityId, sectionCode, userId).toUriString();
		HttpResponse<String> response = apiService.makeApiCallForGet(locationAccessUrl);
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		return response.body();
	}

	ListOfSpecimenResultDTO populateSpecimenResults(Map<String, Object> specimenResult, String facilityId,
                                                    String languageId) throws IOException, InterruptedException {
		ListOfSpecimenResultDTO specimenResultDto = new ListOfSpecimenResultDTO();

		String specimenNo = specimenResult.get("specimenNo") != null ? specimenResult.get("specimenNo").toString() : "";
		log.debug("Processing specimenNo: {}", specimenNo);
		specimenResultDto.setSpecimenNo(specimenNo);

		LocalDateTime regdDateTime = specimenResult.get("specRegdDateTime") != null
				? convertToLocaleDate(specimenResult.get("specRegdDateTime").toString(), DATE_TIME_FORMAT)
				: LocalDateTime.now();
		log.debug("Converted regdDateTime: {}", regdDateTime);
		specimenResultDto.setRegdDateTime(regdDateTime);

		specimenResultDto.setPatientName(
				specimenResult.get("longName") != null ? specimenResult.get("longName").toString() : "");
		specimenResultDto.setPatientId(
				specimenResult.get("patientId") != null ? specimenResult.get("patientId").toString() : "");

		String episodeType = specimenResult.get("episodeType") != null ? specimenResult.get("episodeType").toString()
				: "null";
		specimenResultDto.setEpisodeType(episodeType);

		specimenResultDto.setGender(specimenResult.get("sex") != null ? specimenResult.get("sex").toString() : "");

		String sourceCode = specimenResult.get("sourceCode") != null ? specimenResult.get("sourceCode").toString() : "";
		specimenResultDto.setSourceCode(sourceCode);

		log.info("sourceCode: {}",sourceCode);
		String sourceDesc = getSourceDesc(episodeType, sourceCode, facilityId, languageId);
		specimenResultDto.setSourceDesc(sourceDesc);

		specimenResultDto
				.setUnitNumber(specimenResult.get("unitNo") != null ? specimenResult.get("unitNo").toString() : "");
		specimenResultDto.setUrgentIndicator(
				specimenResult.get("urgentIndicator") != null ? specimenResult.get("urgentIndicator").toString() : "");
		specimenResultDto.setCategoryCode(
				specimenResult.get("categoryCode") != null ? specimenResult.get("categoryCode").toString() : "");
		specimenResultDto.setCategoryYear(
				specimenResult.get("categoryYear") != null ? specimenResult.get("categoryYear").toString() : "");
		specimenResultDto.setCategoryNumber(
				specimenResult.get("categoryNumber") != null ? specimenResult.get("categoryNumber").toString() : "");

		return specimenResultDto;
	}

	String getSourceDesc(String episodeType, String sourceCode, String facilityId, String languageId)
			throws IOException, InterruptedException {
		log.debug("Fetching source description with episodeType: {}, sourceCode: {}, facilityId: {}, languageId: {}",
				episodeType, sourceCode, facilityId, languageId);
		String safeSourceCode = (sourceCode == null || sourceCode.trim().isEmpty()) ? "null" : sourceCode;
		String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "sourceDescriptionForAckandVerify")
				.pathSegment(episodeType, safeSourceCode, facilityId, languageId).toUriString();
		log.debug("Generated URL for source description API call: {}", url);
		HttpResponse<String> response = apiService.makeApiCallForGet(url);
		log.debug("Received response with status code: {}", response.statusCode());
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			log.error("Failed to fetch source description. Error Code: {}, Error Message: {}",
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE), exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE) + "- "+ exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		Map<String, Object> sourceDescriptionMap = objectMapper.readValue(response.body(), Map.class);
		String sourceDescription = (String) sourceDescriptionMap.get("sourceDescription");
		if (sourceDescription != null) {
			log.debug("Successfully extracted source description: {}", sourceDescription);
		} else {
			log.warn("Source description not found in the response.");
		}
		return sourceDescription;
	}

	private LocalDateTime convertToLocaleDate(String dateTime, String dateFormat) {
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
			return LocalDateTime.parse(dateTime, formatter);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("Failed to parse date: " + dateTime, e);
		}
	}

	List<Map<String, Object>> preQueryListOfSpecimenResult(String facilityId, String sectionCode,
                                                           String languageId, String priority, String searchKeyword, String workGroupCode, String locationAccessType,
                                                           String performSiteCode, Pageable pageable, StringBuilder count, String loadingPageIdentification, String callingFunction) throws IOException, InterruptedException {
		log.info(
				"Entering preQueryListOfSpecimenResult method with parameters: facilityId={}, sectionCode={}, languageId={}, priority={}, searchKeyword={}, workGroupCode={}, locationAccessType={}, performSiteCode={}, callingFunction={}",
				facilityId, sectionCode, languageId, priority, searchKeyword, workGroupCode, locationAccessType,
				performSiteCode, callingFunction);
		List<Map<String, Object>> resultList = new ArrayList<>();
		try {
			Page<Object[]> results = null;
			if(callingFunction.equals(Variables.FRF)){
				if (loadingPageIdentification.equals("true")) {
					results = resultEntryRepository.getListOfSpecimenResultsfForFirstReview(facilityId, sectionCode, priority,
							searchKeyword, workGroupCode, locationAccessType, performSiteCode, pageable);
				} else {
					results = resultEntryRepository.getListOfSpecimenResultsBasedOnColumnForFirstReview(facilityId, sectionCode, priority,
							searchKeyword, workGroupCode, locationAccessType, performSiteCode, pageable);
				}
			}
			else if(callingFunction.equals(Variables.SECOND_LEVEL_REVIEW))
			{
				if (loadingPageIdentification.equals("true")) {
					results = resultEntryRepository.getSecondLevelReviewListOfSpecimenResults (facilityId, sectionCode, priority,
							searchKeyword, workGroupCode, locationAccessType, performSiteCode,pageable);

				}else {
					results = secondLevelReviewCustomRepository.getListOfSpecimenResultsForSecondLevel(facilityId, sectionCode, priority, searchKeyword, workGroupCode, locationAccessType, performSiteCode, pageable);

				}
			}
			else
			{

				if (loadingPageIdentification.equals("true")) {
					results = resultEntryRepository.getListOfSpecimenResults(facilityId, sectionCode, priority,
							searchKeyword, workGroupCode, locationAccessType, performSiteCode, pageable);
				} else {
					results = customeResultEntryRepository.getListOfSpecimenResults(facilityId, sectionCode, priority,
							searchKeyword, workGroupCode, locationAccessType, performSiteCode, pageable);
				}
			}
			count.append(String.valueOf(results.getTotalElements()));


                if (results == null || results.isEmpty()) {
				log.warn("No specimen results found for facilityId: {}, sectionCode: {}, languageId: {}", facilityId,
						sectionCode, languageId, priority, searchKeyword);
				return resultList;
			}
			resultList = results.stream().map(this::mapRowToResult).collect(Collectors.toList());
			log.debug(
					"Successfully fetched and mapped specimen results for facilityId: {}, sectionCode: {}, languageId: {}",
					facilityId, sectionCode, languageId);
		} catch (Exception e) {
			log.error("Failed to fetch or map specimen results for facilityId: {}, sectionCode: {}, languageId: {}",
					facilityId, sectionCode, languageId, e);
		}
		return resultList;
	}

	Map<String, Integer> preQueryListOfSpecimenResultCount(String facilityId, String sectionCode,
														   String languageId, String priority, String searchKeyword, String workGroupCode, String locationAccessType,
														   String performSiteCode, Pageable pageable, String callingFunction) throws IOException, InterruptedException {
		log.info(
				"Entering preQueryListOfSpecimenResult method with parameters: facilityId={}, sectionCode={}, languageId={}, priority={}, searchKeyword={}, workGroupCode={}, locationAccessType={}, performSiteCode={}",
				facilityId, sectionCode, languageId, priority, searchKeyword, workGroupCode, locationAccessType,
				performSiteCode);
		List<Object[]> results = new ArrayList<>();
		int statCount = 0, urgentCount = 0, routineCount = 0;

		try {
			if(callingFunction.equals(Variables.FRF)){
//				results = resultEntryRepository.getUrgentIndicatorCountsForFirstReview(facilityId, sectionCode,
//						priority, searchKeyword, workGroupCode, locationAccessType, performSiteCode);
			}
			else if(callingFunction.equals(Variables.SECOND_LEVEL_REVIEW))
			{
				results = resultEntryRepository.getSecondLevelReviewUrgentIndicatorCounts (facilityId, sectionCode,
						priority, searchKeyword, workGroupCode, locationAccessType, performSiteCode);
			}
			else
			{
				results = resultEntryRepository.getSpecimenUrgentCountsForOutstandingReview(facilityId, sectionCode,
						priority, searchKeyword, workGroupCode, locationAccessType, performSiteCode);
			}
			if (results == null || results.isEmpty()) {
				log.warn("No specimen results found for facilityId: {}, sectionCode: {}, languageId: {}", facilityId,
						sectionCode, languageId, priority, searchKeyword);
				return Map.of("statCount", statCount,"urgentCount",urgentCount,"routineCount", routineCount);
			}

			for (Object[] row : results){
				String indicator = (String) row[0]; // "S", "U", "R", or "DEFAULT"
				int count = ((BigDecimal) row[1]).intValue(); // May vary if DB returns Long/BigInteger

				switch (indicator) {
					case "S":
						statCount = count;
						break;
					case "U":
						urgentCount = count;
						break;
					case "R":
						routineCount = count;
						break;
					default:
						break;
				}
			}
			log.debug(
					"Successfully fetched and mapped specimen results for facilityId: {}, sectionCode: {}, languageId: {}",
					facilityId, sectionCode, languageId);

		}
		catch (Exception e) {
			log.error("Failed to fetch or map specimen results for facilityId: {}, sectionCode: {}, languageId: {}, callingFunction: {}",
					facilityId, sectionCode, languageId, callingFunction, e);
		}
		return Map.of("statCount", statCount,"urgentCount",urgentCount,"routineCount", routineCount);
	}

	Map<String, Object> mapRowToResult(Object[] row) {
		String[] columns = { "specimenNo", "specRegdDateTime", "patientId", "episodeType", "sourceCode",
				"urgentIndicator", "categoryCode", "categoryYear", "categoryNumber", "longName", "sex", "unitNo" };
		// Map row data to column names
		Map<String, Object> rowMap = new HashMap<>();
		for (int i = 0; i < row.length; i++) {
			if (i < columns.length) {
				rowMap.put(columns[i], row[i]);
			}
		}
		return rowMap;
	}

	public Map<String, Object> getSiteDescForResultEntry(String performSiteCode, String sectionCode, String facilityId,
			String languageId, String locationAccessType, String userId) throws IOException, InterruptedException {

		String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "performSiteDescriptionForAckAndVerify")
				.pathSegment(performSiteCode, sectionCode, facilityId, languageId, userId)
				.toUriString();
		log.debug("Generated URL for getSiteDescForResultEntry: {}", url);
		HttpResponse<String> response = apiService.makeApiCallForGet(url);
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			log.error("Failed to fetch site description. Error Code: {}, Error Message: {}",
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE), exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
			throw new ResourceNotFoundException(
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)
			);

		}
		log.debug("Successfully fetched site description for site code: {}", performSiteCode);
		Map<String, Object> siteDescription = objectMapper.readValue(response.body(), Map.class);
		if (siteDescription == null || siteDescription.isEmpty()) {
			log.warn("No site description found for site code: {}", performSiteCode);
		}
		log.debug("Returning site description: {}", siteDescription);
		return siteDescription;

	}

    /**
     * Gets operational modules.
     * DB PROCEDURE NAME : get_operational_modules
     *
     * @param facilityId the facility id
     * @return the operational modules
     */
    @Override
    public String getOperationalModules(String facilityId) {
        return operationalModulesRepository.getOperationalModulesProcedure(facilityId);
    }

	/**
	 * Retrieves the description of a specimen type based on its type code and
	 * language ID.
	 *
	 * <p>
	 * This method fetches the specimen description from the repository using the
	 * specified specimen type code and language ID.
	 * </p>
	 *
	 * <p>
	 * Referred procedure: GET-SPECIMEN_TYPE_DESC
	 * </p>
	 *
	 * @param specimenTypeCode the code representing the specimen type.
	 * @param languageId       the ID representing the language for the description.
	 * @return the description of the specimen type, or {@code null} if no matching
	 *         record is found.
	 */
	@Override
	public String getSpecimenDescription(String specimenTypeCode, String languageId) {
		log.info("Fetching specimen description for Specimen Type Code: {} and Language ID: {}", specimenTypeCode,
				languageId);

		String specimenDescription = specimenTypeCodeLangRepository
				.findSpecimenDescriptionByTypeCodeAndLanguageId(specimenTypeCode, languageId);

		if (specimenDescription == null || specimenDescription.isEmpty()) {
			log.warn("No specimen description found for Specimen Type Code: {} and Language ID: {}", specimenTypeCode,
					languageId);
			// throw new ResourceNotFoundException("Specimen description not found for the
		}

		log.info("Specimen description fetched successfully for Specimen Type Code: {}", specimenTypeCode);
		return specimenDescription;
	}

	@Override
	public Map<String, Object> getSpecimenDetails(String facilityId, String specimenNo, String appVersion,
			String languageCode) throws IOException, InterruptedException {
		String totalDays = null;
		Map<String, Object> returnData = new HashMap<String, Object>();
		Map<String, Object> specimenDetails = rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId);
		String patientId = (String) specimenDetails.get("patientId");
		Map<String, Object> categoryDetails = rlRequestHeaderRepository.getCategoryDetailsBySpecNumber(specimenNo);
		if (categoryDetails == null || categoryDetails.isEmpty()) {
			log.info("No category details found.");
		}
		specimenDetails.forEach((key, value) -> log.info("key: {}, value: {} ", key, value));
		String orderId = (String) specimenDetails.get("orderId");
		String assignTo = (String) specimenDetails.get("assignTo");
		returnData.put("categoryCode", (String) categoryDetails.get("categoryCode"));
		returnData.put("categoryYear", (String) categoryDetails.get("categoryYear"));
		returnData.put("categoryNumber", (String) categoryDetails.get("categoryNumber"));
		returnData.put("urgencyIndr", specimenDetails.get("urgentIndicator"));
		returnData.put("priorityYn", (Character) specimenDetails.get("priorityYn") != null ? (Character) specimenDetails.get("priorityYn"):null);
		returnData.put("patientId", patientId);

		Object specRegDateObj = specimenDetails.get("specimenRegistered");

		String specRegDateStr = null;
		if (specRegDateObj != null) {
			if (specRegDateObj instanceof Timestamp) {
				LocalDateTime registeredDate = ((Timestamp) specRegDateObj).toLocalDateTime();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
				specRegDateStr = registeredDate.format(formatter);
			} else if (specRegDateObj instanceof String) {
				specRegDateStr = (String) specRegDateObj;
			}
			returnData.put("registeredDate", specRegDateStr);
		} else {
			log.info("Warning: Specimen Registered Date is null. Skipping date formatting.");
		}
		String orderTypeCode = (String) specimenDetails.get("ordTypeCode");
		if (orderId != null && orderTypeCode != null && specRegDateStr != null) {
			totalDays = rlRequestHeaderRepository.findTotalDaysBySpecRegDateAndOrdTypeCode(specRegDateStr,
					orderTypeCode, orderId);
		} else {
			totalDays = rlRequestHeaderRepository.findTotalDaysBySpecRegDateAndOrdTypeCode(specRegDateStr, null, null);
		}

		String orderDetailsUrl = UriComponentsBuilder
				.fromUriString(apiEndpoints.getOrder() + "/api/order/getOrderdetails-investigationTab")
				.queryParam("specimenNo", Long.valueOf(specimenNo)).queryParam("facilityId", facilityId)
				.queryParam("orderId", orderId).queryParam("applicationVersion", appVersion)
				.queryParam("languageId", languageCode).queryParam("orderTypeCode", orderTypeCode).toUriString();

		HttpResponse<String> getOrderDetails = apiService.makeApiCallForGet(orderDetailsUrl);
		Map<String, Object> getOrderDetailsMap = objectMapper.readValue(getOrderDetails.body(), Map.class);

		int modifyCount = checkModificationIndicator(specimenNo, facilityId);
		returnData.put("specModifyIndicator", modifyCount > 0 ? "true" : "false");
		returnData.put("performSiteCode", getOrderDetailsMap.get("performSiteCode"));
		returnData.put("specType", specimenDetails.get("specimenTypeCode"));
		returnData.put("specimenNo", specimenNo);
		returnData.put("totalDays", totalDays);
		returnData.put("assignTo", assignTo);
		returnData.put("performSiteDescription", getOrderDetailsMap.get("performSiteDesc"));

		String specTypeDesc = getSpecimenDescription((String) specimenDetails.get("specimenTypeCode"), languageCode);
		returnData.put("specTypeDesc", specTypeDesc);
		return returnData;
	}

	@Override
	public Map<String, Object> getRegistrationDetailsForInvestigation(String facilityId, String specimenNo,
			String languageId, String applicationVersion, String patientId) throws IOException, InterruptedException {
		log.info("Fetching registration details for Facility ID: {}, Specimen No: {}, Language ID: {}, App Version: {}",
				facilityId, specimenNo, languageId, applicationVersion);

		Map<String, Object> registrationDetails = new HashMap<>();

		String url = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "form-init-investigation").queryParam("specimenNo", specimenNo)
				.queryParam("facilityId", facilityId).queryParam("languageId", languageId)
				.queryParam("applicationVersion", applicationVersion).toUriString();

		HttpResponse<String> response = apiService.makeApiCallForGet(url);

		Map<String, Object> formInitMap;
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, Object> errorMap = objectMapper.readValue(response.body(), new TypeReference<>() {
			});
			String errorMessage = errorMap.get("errorCode").toString() + ": " + errorMap.get("message").toString();
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
		} else {
			formInitMap = objectMapper.readValue(response.body(), new TypeReference<>() {
			});
		}
		registrationDetails.putAll(formInitMap);

		String orderDetailUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "validate-orderId-investigation").queryParam("facilityId", facilityId)
				.queryParam("specimenNo", specimenNo).queryParam("languageId", languageId)
				.queryParam("applicationVersion", applicationVersion).queryParam("orderId", formInitMap.get("orderId"))
				.queryParam("orderTypeCode", formInitMap.get("orderTypeCode")).toUriString();

		HttpResponse<String> orderDetailResponse = apiService.makeApiCallForGet(orderDetailUrl);

		Map<String, Object> orderDetails;
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, Object> errorMap = objectMapper.readValue(response.body(), new TypeReference<>() {
			});
			String errorMessage = errorMap.get("errorCode").toString() + "- " + errorMap.get("message").toString();
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
		} else {
			orderDetails = objectMapper.readValue(orderDetailResponse.body(), new TypeReference<>() {
			});
		}

		registrationDetails.putAll(orderDetails);
		System.out.println("Description details " + registrationDetails);
		if (String.valueOf(orderDetails.get("specType")) != null) {
			String specimenTypeCode = String.valueOf(orderDetails.get("specType"));
			String specTypeDesc = getSpecimenDescription(specimenTypeCode, languageId);
			registrationDetails.put("specTypeDesc", specTypeDesc);
			String siteDesc = getSiteDescription(facilityId, (String) orderDetails.get("sectionCode"),
					(String) formInitMap.get(VSTAT), (String) orderDetails.get("performSiteCode"), languageId);
			registrationDetails.put("siteDescription", siteDesc);
		}
		Map<String, Object> categoryDetails = rlRequestHeaderRepository.getCategoryDetailsBySpecNumber(specimenNo);
		if (categoryDetails == null || categoryDetails.isEmpty()) {
			System.out.println("No category details found.");
		}
		String categoryCode = (String) categoryDetails.get("categoryCode"); // Case-sensitive
		Integer categoryYear = (Integer) categoryDetails.get("categoryYear");
		String categoryNumber = (String) categoryDetails.get("categoryNumber");
		registrationDetails.put("categoryCode", categoryCode);
		registrationDetails.put("categoryYear", categoryYear);
		registrationDetails.put("categoryNumber", categoryNumber);

		System.out.println("Category Code: " + categoryCode);
		System.out.println("Category Year: " + categoryYear);
		System.out.println("Category Number: " + categoryNumber);
		return registrationDetails;
	}

	public String getSiteDescription(String facilityId, String sectionCode, String accessType, String siteCode,
			String languageId) {
		String siteDesc = null;
		String vStat = "N";

		// First query: Fetch site description from RL_SITES_LANG_VW
		Map<String, Object> siteDetails = rlSitesLangVwRepository.findSiteDescription(facilityId, siteCode, languageId);
		if (siteDetails != null) {
			siteDesc = (String) siteDetails.get("long_desc");
			vStat = (String) siteDetails.get("status");
		}
		log.info("Site Description: {}, {} ", siteDesc, vStat);
		return siteDesc;
	}

	@Override
	public List<Map<String, Object>> getListOfWorkGroupCode(String facilityId, String sectionCode, String userId, String languageId) {
		List<Map<String, Object>> uppercaseResult = rlSitesLangVwRepository.findWorkGroupCode(facilityId, sectionCode,
				userId, languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	@Override
	public List<Map<String, Object>> getListOfHistologyMarker(String facilityId, String languageId) {

		List<Map<String, Object>> uppercaseResult = rlOutstWorkGroupLangVwRepository
				.getListOfHistologyMarker(facilityId, languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	@Override
	public List<Map<String, Object>> getFilteredCategories(String facilityId, String sectionCode, String languageId) {
		List<Map<String, Object>> uppercaseResult = categoryCodeLangVwRepository.findFilteredCategories(facilityId,
				sectionCode, languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	Map<String, Object> convertKeysToCamelCase(Map<String, Object> map) {
		Map<String, Object> camelCaseMap = new LinkedHashMap<>();
		map.forEach((key, value) -> {
			String camelCaseKey = toCamelCase(key);
			camelCaseMap.put(camelCaseKey, value);
		});
		return camelCaseMap;
	}

	String toCamelCase(String key) {
		StringBuilder result = new StringBuilder();
		boolean nextUpper = false;
		for (char ch : key.toCharArray()) {
			if (ch == '_') {
				nextUpper = true;
			} else if (nextUpper) {
				result.append(Character.toUpperCase(ch));
				nextUpper = false;
			} else {
				result.append(Character.toLowerCase(ch));
			}
		}
		return result.toString();
	}

	/**
	 * Checks if the button should be enabled based on antibody count. PROCEDURE
	 * NAME : DISP_ANT_BTN
	 *
	 * @param patientId ID of the patient to check.
	 * @return true if the button should be enabled, false otherwise.
	 */
	@Override
	public boolean isAntibodyButtonEnabled(String patientId) {
		int antibodyCount = antibodyRepository.countAntibodiesByPatientId(patientId);
		return antibodyCount >= 1;
	}

	/**
	 * Determines if the RBC Phenotype button should be enabled. PROCEDURE NAME :
	 * DISP_RBCPHENOTYPE_BTN
	 *
	 * @param patientId ID of the patient to check.
	 * @return true if the button should be enabled, false otherwise.
	 */
	@Override
	public boolean isRbcPhenotypeButtonEnabled(String patientId) {
		if (patientRbcPhenotypeRepository.getRbcPhenotypeCount() > 0) {
			int rbcPhenotypeCount = patientRbcPhenotypeRepository.countRbcPhenotypesByPatientId(patientId);
			return rbcPhenotypeCount >= 1;
		}
		return false;
	}
	/**
	 * PROCEDURE NAME : GET_SOURCE_DESC
	 *
	 * Retrieves the source description based on the source type, code, and language,
	 * along with facility context if applicable.
	 *
	 * <p>Depending on the provided type:
	 * <ul>
	 *     <li><strong>"E"</strong> – Fetches a referral source description.</li>
	 *     <li><strong>"C"</strong> – Fetches a clinic source description using the appropriate facility ID.</li>
	 *     <li><strong>"W"</strong> – Fetches a ward source description using the appropriate facility ID.</li>
	 * </ul>
	 *
	 * @param type the type of source ("E" for referral, "C" for clinic, "W" for ward)
	 * @param code the source code
	 * @param languageId the language identifier for localization
	 * @param orderedFacilityId the ordered facility ID, used when available
	 * @param parameterFacilityId fallback facility ID if the ordered one is not provided
	 * @return the localized description of the source
	 * @throws BusinessException if any error occurs during lookup or repository interaction
	 */
	public String getSourceDescription(String type, String code, String languageId, String orderedFacilityId,
									   String parameterFacilityId) {
		String sourceDesc = null;
		String facilityId = (orderedFacilityId != null) ? orderedFacilityId : parameterFacilityId;
		try {
			if (type != null && !type.isEmpty()) {
				char firstChar = Character.toUpperCase(type.charAt(0));
				if ('E' == firstChar) {
					sourceDesc = resultEntryRepository.findReferralSourceDescription(code, languageId);
				} else if ('C' == firstChar) {
					sourceDesc = resultEntryRepository.findClinicSourceDescription(facilityId, code, languageId);
				} else if ('W' == firstChar) {
					sourceDesc = resultEntryRepository.findWardSourceDescription(facilityId, code, languageId);
				}
			}
		} catch (Exception e) {
			String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127,
					languageId);
			errorMessage = ErrorCodes.ERROR_SY0127 + "- " + errorMessage;
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}
		return sourceDesc;
	}

	/**
	 * Retrieves patient details by making an API call and returns the data as a
	 * {@link PatientDetailsDTO}. PROCEDURE NAME : FORM-INIT AND SOME PART OF POST
	 * QUERY OF RLLKPADT FORM HEADER BLOCK
	 * 
	 * This method validates the input parameters, constructs an API URL using the
	 * provided details, and makes an API call to retrieve patient data. The method
	 * processes the response, extracts relevant details such as the patient's
	 * episode type, physician information, and facility details, and sets them into
	 * a {@link PatientDetailsDTO}. If any of the input parameters are null, the
	 * method throws a {@link ResourceNotFoundException} with an appropriate error
	 * message.
	 *
	 * @param specimenNo        The specimen number associated with the patient.
	 * @param facilityId        The identifier for the facility where the patient is
	 *                          being treated.
	 * @param languageId        The language identifier for the response.
	 * @param defaultFacilityId The default facility identifier for fetching
	 *                          additional details.
	 * @return A {@link PatientDetailsDTO} containing the patient's details.
	 * @throws ResourceNotFoundException If any required input parameter is null or
	 *                                   empty.
	 */

	@SneakyThrows
	@Override
	public PatientDetailsDTO postQueryPatientDetails(String specimenNo, String facilityId, String languageId,
			String defaultFacilityId, String epiType, String userId, String sectionCode) {

		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(facilityId, "Facility Id");
		validateQueryParams(languageId, "Language Id");
		validateQueryParams(defaultFacilityId, "Default Facility Id");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "patientDetails").queryParam("specimenNo", specimenNo)
				.queryParam("facilityId", facilityId).queryParam("languageId", languageId)
				.queryParam("defaultFacilityId", defaultFacilityId)
				.queryParam("userId", userId).queryParam("sectionCode", sectionCode)
				.toUriString();
		log.debug("Calling API for patient details for specimen number: {} | URL: {}", specimenNo, functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());

		if (responseMap.statusCode() != 200) {
			ObjectMapper objectMapper = new ObjectMapper();
			JsonNode errorJson = objectMapper.readTree(responseMap.body());
			String errorCode = errorJson.path("errorCode").asText();
			String errorMessage = errorJson.path("message").asText();
			log.error("API call failed with code: {}, message: {}", errorCode, errorMessage);
			throw new BusinessException(errorCode, errorMessage);
		}

		Map<String, Object> patientDetailsMap = objectMapper.readValue(responseMap.body(), Map.class);
		log.debug("Patient details data retrieved: {}", patientDetailsMap);

		String pOperationalModules = getOperationalModules(facilityId);
		String mpInstall = null;
		if (pOperationalModules.contains(MP_OPERATIONAL_MODULE)) {
			mpInstall = INSTALLATION_YES;
		} else {
			mpInstall = INSTALLATION_NO;
		}

		PatientDetailsDTO patientDto = new PatientDetailsDTO();
		String sourceCode = patientDetailsMap.get("sourceCode") != null ? (String) patientDetailsMap.get("sourceCode") : "";
		String sourceType = patientDetailsMap.get("sourceType") != null ? (String) patientDetailsMap.get("sourceType") : "";
		String sourceDescription = getSourceDescription(sourceType, sourceCode, languageId, facilityId, defaultFacilityId);
		patientDto.setSource(combineFields(sourceType, sourceCode, sourceDescription));
		patientDto.setEpisodeType(combineFields(
				patientDetailsMap.get("episodeType") != null ? (String) patientDetailsMap.get("episodeType") : "",
				patientDetailsMap.get("episodeNumber") != null ? String.valueOf(patientDetailsMap.get("episodeNumber"))
						: ""));
		patientDto.setRhPhenotype(combineFields(
				patientDetailsMap.get("rhPhenoTypeCode") != null ? (String) patientDetailsMap.get("rhPhenoTypeCode")
						: "",
				patientDetailsMap.get("rhPhenoTypeCodeDescription") != null
						? (String) patientDetailsMap.get("rhPhenoTypeCodeDescription")
						: ""));
		patientDto.setOrderingDoctor(combineFields(
				patientDetailsMap.get("ConsultantCode") != null ? (String) patientDetailsMap.get("ConsultantCode") : "",
				patientDetailsMap.get("ConsultantName") != null ? (String) patientDetailsMap.get("ConsultantName")
						: ""));
		patientDto.setAttendingDoctor(combineFields(
				patientDetailsMap.get("physicianId") != null ? (String) patientDetailsMap.get("physicianId") : "",
				patientDetailsMap.get("physicianName") != null ? (String) patientDetailsMap.get("physicianName") : ""));
		patientDto.setFacility(combineFields(facilityId,
				patientDetailsMap.get("orderingFacilityName") != null
						? (String) patientDetailsMap.get("orderingFacilityName")
						: ""));
		patientDto.setRace(combineFields(
				patientDetailsMap.get("patientRaceCode") != null ? (String) patientDetailsMap.get("patientRaceCode")
						: "",
				patientDetailsMap.get("patientRaceDescription") != null
						? (String) patientDetailsMap.get("patientRaceDescription")
						: ""));
		patientDto.setEncounterId(patientDetailsMap.get("encounterId") != null ? patientDetailsMap.get("encounterId").toString() : null);
		patientDto.setEncounterType(patientDetailsMap.get("encounterType") != null ? patientDetailsMap.get("encounterType").toString() : null);
		patientDto.setPatientId(patientDetailsMap.get("patientId") != null ? patientDetailsMap.get("patientId").toString() : null);
		patientDto.setPatientName(patientDetailsMap.get("patientName") != null ? patientDetailsMap.get("patientName").toString() : null);
		patientDto.setGender(patientDetailsMap.get("patientGender") != null ? patientDetailsMap.get("patientGender").toString() : null);
		patientDto.setBloodGroup(patientDetailsMap.get("bloodGroup") != null ? patientDetailsMap.get("bloodGroup").toString() : null);
		patientDto.setVisitTfrNo(patientDetailsMap.get("visitTFRNumber") != null
				? Long.valueOf(patientDetailsMap.get("visitTFRNumber").toString())
				: null);
		patientDto.setRhesusCode(patientDetailsMap.get("rhesusCode") != null ? patientDetailsMap.get("rhesusCode").toString() : null);
		String episodeType = patientDetailsMap.get("episodeType") != null ? patientDetailsMap.get("episodeType").toString() : null;
		patientDto.setDateOfBirth(patientDetailsMap.get("actualDOB") != null && patientDetailsMap.get("actualDOB").toString().contains("T") ? patientDetailsMap.get("actualDOB").toString().substring(0, patientDetailsMap.get("actualDOB").toString().indexOf("T")) : null);
		String actualAge = calculateAgeBasedOnLeapYearHandling(patientDetailsMap);
		patientDto.setAdmissionDate(patientDetailsMap.get("RegnDate") != null ? OffsetDateTime.parse(patientDetailsMap.get("RegnDate").toString(), DateTimeFormatter.ofPattern(DateTimeFormat.releaseDateTimeFormat)).format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT)) : null);
		if ("Inpatient".equals(episodeType)) {
			patientDto.setRoomNo(patientDetailsMap.get("roomNumber") != null ? patientDetailsMap.get("roomNumber").toString() : null);
			patientDto.setBedNo(patientDetailsMap.get("bedNumber") != null ? patientDetailsMap.get("bedNumber").toString() : null);
			patientDto.setAge(actualAge);
		} else if ("External".equals(episodeType)) {
			patientDto.setReferralPatientId((String) patientDetailsMap.get("referralNumber"));
			patientDto.setReferralHospital(combineFields(
					patientDetailsMap.get("refSourceCode") != null ? patientDetailsMap.get("refSourceCode").toString() : "",
					patientDetailsMap.get("refSourceDescription") != null
							? (String) patientDetailsMap.get("refSourceDescription")
							: ""));
			patientDto.setAge(actualAge);
			patientDto.setLocation(patientDetailsMap.get("location") != null ? patientDetailsMap.get("location").toString() : null);
		} else {
			patientDto.setAge(actualAge);
		}

		FormInitRequestDTO formInitRequestDTO = new FormInitRequestDTO();
		formInitRequestDTO.setFacilityId(facilityId);
		formInitRequestDTO.setLanguageId(languageId);
		formInitRequestDTO.setPatientId(patientDto.getPatientId());
		if (episodeType != null && !episodeType.isEmpty()) {
		    char firstChar = episodeType.charAt(0);
		    String firstIndexValue = String.valueOf(firstChar);
		    formInitRequestDTO.setEpisodeType(firstIndexValue);
		}
		formInitRequestDTO.setVisitTrf(patientDto.getVisitTfrNo());
		formInitRequestDTO.setFunctionId("RL_patient_dtls");
		String dobStr = patientDetailsMap.get("patientDOB") != null ? patientDetailsMap.get("patientDOB").toString() : null;
		
		patientDto.setSourceCode(patientDetailsMap.get("sourceCode") != null ? (String) patientDetailsMap.get("sourceCode") : "");
		patientDto.setSourceType(patientDetailsMap.get("sourceType") != null ? (String) patientDetailsMap.get("sourceType") : "");
		patientDto.setSourceDesc(getSourceDescription(sourceType, sourceCode, languageId, facilityId, defaultFacilityId));

		int years = 0, months = 0, days = 0;
		Pattern pattern = Pattern.compile("(\\d+)Y\\s*(\\d+)M\\s*(\\d+)D");
		Matcher matcher =null;
		if(dobStr != null)
		 matcher = pattern.matcher(dobStr);

		if (matcher != null && matcher.matches()) {
		    years = Integer.parseInt(matcher.group(1));
		    months = Integer.parseInt(matcher.group(2));
		    days = Integer.parseInt(matcher.group(3));
		}
		formInitRequestDTO.setYears(years);
		formInitRequestDTO.setMonths(months);
		formInitRequestDTO.setDays(days);
		String specRegDateStr = (String) patientDetailsMap.get("specRegDate");
		LocalDate specRegDate = specRegDateStr != null
			    ? OffsetDateTime.parse(specRegDateStr).toLocalDate()
			    : LocalDate.now();
		formInitRequestDTO.setSourceCode(sourceCode);
        formInitRequestDTO.setSourceType(sourceType);
		formInitRequestDTO.setSpecRegDate(specRegDate);
		formInitRequestDTO.setEpisodeType(epiType);
		Object episodeNumberObj = patientDetailsMap.get("episodeNumber");
		Long episodeId = null;
			try {
				episodeId = episodeNumberObj!=null?Long.parseLong(episodeNumberObj.toString()):null;
				formInitRequestDTO.setEpisodeId(episodeId);
			} catch (NumberFormatException e) {
				log.error("Error parsing episode number: {}", e.getMessage());
				throw new BusinessException("Invalid Episode Id", "Episode Id is not valid.");
			}
		Map<String, Object> patientDetails = patientDemoGraphicsService.formInit(formInitRequestDTO);
		String nationalityCode = (String) patientDetails.get("nationalityCode") != null ? (String) patientDetails.get("nationalityCode") : null ;
		patientDto.setNationality(patientDetailsMap.get("patientNationality") != null ? nationalityCode + " / " + patientDetailsMap.get("patientNationality").toString() : null);
		patientDto.setPatientDetails(patientDetails);
		patientDto.setEnableDisablePatientChart((Boolean) patientDetailsMap.get("enableDisablePatientChart"));
		getSpecialtyCodeDischargeDateTime(patientDto, patientDto.getPatientId(), patientDto.getEncounterId(), facilityId);
		return patientDto;
	}

	private void getSpecialtyCodeDischargeDateTime(PatientDetailsDTO patientDto, String patientId, String encounterId, String facilityId) {
		List<Object[]> specialtyCodeAndDischargeDateTime = prEncounterRepository.findSpecialtyCodeAndDischargeDateTime(patientId, encounterId, facilityId);
		if (specialtyCodeAndDischargeDateTime != null && !specialtyCodeAndDischargeDateTime.isEmpty()) {
			Object[] specialtyCodeAndDischargeDateTimeFirst = specialtyCodeAndDischargeDateTime.get(0);
			if (specialtyCodeAndDischargeDateTimeFirst.length >= 2) {
				String specialtyCode = specialtyCodeAndDischargeDateTimeFirst[0] != null ? specialtyCodeAndDischargeDateTimeFirst[0].toString() : null;
				String dischargeDateTime = null;
				if (specialtyCodeAndDischargeDateTimeFirst[1] != null) {
					LocalDateTime dateTime = ((Timestamp) specialtyCodeAndDischargeDateTimeFirst[1]).toLocalDateTime();
					dischargeDateTime = dateTime.format(DateTimeFormatter.ofPattern(DEFAULT_DATE_FORMAT));
				}
				String specialtyCodeDescription = prEncounterRepository.findShortDescBySpecialtyCode(specialtyCode);
				patientDto.setSpecialty(specialtyCodeDescription);
				patientDto.setDischargeDate(dischargeDateTime);
			}
		}
	}

	/**
	 * Calculates the age of a patient based on actual date of birth (actualDOB)
	 * and specimen registration date (specRegDate) from a map.
	 *
	 * @param patientDetailsMap a map containing keys "actualDOB" and "specRegDate" with ISO date-time string values
	 * @return the calculated age as a formatted string, or a default message if dates are invalid
	 */
	public String getActualAge(Map<String, Object> patientDetailsMap) {

	    String dobStr = patientDetailsMap.get("actualDOB") instanceof String
	            ? (String) patientDetailsMap.get("actualDOB")
	            : null;
	    if (dobStr == null) {
	        log.error("actualDOB missing or not a string");
	        return null;
	    }

	    String specStr = patientDetailsMap.get("specRegDate") instanceof String
	            ? (String) patientDetailsMap.get("specRegDate")
	            : null;
	    if (specStr == null) {
	        log.error("specRegDate missing or not a string");
	        return null;
	    }

	    OffsetDateTime dobDateTime = parseToOffsetDateTime(dobStr, "actualDOB");
	    OffsetDateTime specDateTime = parseToOffsetDateTime(specStr, "specRegDate");

		if (dobDateTime == null || specDateTime == null)
			return null;

		if (specDateTime.isBefore(dobDateTime)) {
			log.warn("Specimen date is before DOB. Invalid age.");
			return null;
		}

		// Calculate the period (Y/M/D) difference
		Period period = Period.between(dobDateTime.toLocalDate(), specDateTime.toLocalDate());

		// Reconstruct interim datetime
		OffsetDateTime interimDateTime = dobDateTime.plusYears(period.getYears()).plusMonths(period.getMonths())
				.plusDays(period.getDays());

		Duration timeDiff = Duration.between(interimDateTime, specDateTime);

		// If interim is after specimen, subtract 1 day from specimen and recalculate
		if (timeDiff.isNegative()) {
			specDateTime = specDateTime.minusDays(1);
			period = Period.between(dobDateTime.toLocalDate(), specDateTime.toLocalDate());
			interimDateTime = dobDateTime.plusYears(period.getYears()).plusMonths(period.getMonths())
					.plusDays(period.getDays());
			timeDiff = Duration.between(interimDateTime, specDateTime);
		}

		long hours = timeDiff.toHoursPart();
		long minutes = timeDiff.toMinutesPart();
		String age = String.format("%dY %dM %dD", period.getYears(), period.getMonths(), period.getDays());
		log.info("Calculated age: {}", age);
		return age;
	}


	public String calculateAgeBasedOnLeapYearHandling(Map<String, Object> patientDetailsMap) {
		String dobStr = patientDetailsMap.get("actualDOB") instanceof String
				? (String) patientDetailsMap.get("actualDOB")
				: null;

		if (dobStr == null) {
			log.error("actualDOB missing or not a string");
			return null;
		}

		OffsetDateTime dobDateTime = parseToOffsetDateTime(dobStr, "actualDOB");
		if (dobDateTime == null)
			return null;

		int dobYear = dobDateTime.getYear();
		boolean isLeapYear = Year.isLeap(dobYear);

		// Delegate to appropriate method
		if (isLeapYear) {
			return getActualAgeForLeapYear(patientDetailsMap);
		} else {
			return getActualAge(patientDetailsMap);
		}
	}

	public String getActualAgeForLeapYear(Map<String, Object> patientDetailsMap) {
		String dobStr = patientDetailsMap.get("actualDOB") instanceof String
				? (String) patientDetailsMap.get("actualDOB")
				: null;
		if (dobStr == null) {
			log.error("actualDOB missing or not a string");
			return null;
		}

		String specStr = patientDetailsMap.get("specRegDate") instanceof String
				? (String) patientDetailsMap.get("specRegDate")
				: null;
		if (specStr == null) {
			log.error("specRegDate missing or not a string");
			return null;
		}

		OffsetDateTime dobDateTime = parseToOffsetDateTime(dobStr, "actualDOB");
		OffsetDateTime specDateTime = parseToOffsetDateTime(specStr, "specRegDate");

		if (dobDateTime == null || specDateTime == null)
			return null;
		if (specDateTime.isBefore(dobDateTime)) {
			log.warn("Specimen date is before DOB. Invalid age.");
			return null;
		}

		LocalDate dobDate = dobDateTime.toLocalDate();
		LocalDate specDate = specDateTime.toLocalDate();

		// Handle Feb 29 birthdays
		if (dobDate.getMonthValue() == 2 && dobDate.getDayOfMonth() == 29 && !specDate.isLeapYear()) {
			dobDate = LocalDate.of(dobDate.getYear(), 2, 28);
		}

		Period period = Period.between(dobDate, specDate);

		// Recalculate date after adding Y/M/D
		LocalDate calculatedDate = dobDate.plusYears(period.getYears()).plusMonths(period.getMonths())
				.plusDays(period.getDays());

		// Adjust only if calculated date is AFTER spec date (rare edge case)
		if (calculatedDate.isAfter(specDate)) {
			specDate = specDate.minusDays(1);
			period = Period.between(dobDate, specDate);
		}

		String age = String.format("%dY %dM %dD", period.getYears(), period.getMonths(), period.getDays());
		log.info("Final age: {}", age);
		return age;
	}

    OffsetDateTime parseToOffsetDateTime(String input, String fieldName) {
        try {
            // Full ISO format with offset
            return OffsetDateTime.parse(input);
        } catch (DateTimeParseException e1) {
            try {
                // ISO format without offset
                LocalDateTime dateTime = LocalDateTime.parse(input);
                ZoneOffset offset = ZoneOffset.systemDefault().getRules().getOffset(Instant.now());
                return dateTime.atOffset(offset);
            } catch (DateTimeParseException e2) {
                try {
                    // Date only
                    LocalDate date = LocalDate.parse(input);
                    LocalDateTime dateTime = date.atStartOfDay();
                    ZoneOffset offset = ZoneOffset.systemDefault().getRules().getOffset(Instant.now());
                    return dateTime.atOffset(offset);
                } catch (DateTimeParseException e3) {
                    log.error("Failed to parse {}: '{}'", fieldName, input, e3);
                    return null;
                }
            }
        }
    }

	/**
	 * Calculates and displays the age in years, months, and days based on the provided date of birth.
	 *
	 * <p>The method computes the age using the current date and the given date of birth.
	 * If the age is less than a month, it calculates the total number of days instead of years and months.</p>
	 *
	 * <p>Referred procedure: DISP_AGE</p>
	 *
	 * @param dateOfBirth the date of birth to calculate the age from.
	 * @return a string representing the age in the format "X Years Y Months Z Days"
	 * (e.g., "5Y 3M 20D" for 5 years, 3 months, and 20 days).
	 */
	public String calculateAndDisplayAge(Date dateOfBirth, LocalDate specRegdDate) throws IOException {
		if (dateOfBirth == null) {
			log.warn("Date of birth is null, cannot calculate age.");
			return null;
		}
		if (specRegdDate == null) {
			log.warn("specRegdDate is null, cannot calculate age.");
			return null;
		}

		LocalDate localDateOfBirth = dateOfBirth.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate today = specRegdDate;

		if (localDateOfBirth.isAfter(today)) {
			log.warn("Date of birth {} is in the future, invalid input.", dateOfBirth);
			return "Invalid Date of Birth";
		}

		Period period = Period.between(localDateOfBirth, today);
		int years = period.getYears();
		int months = period.getMonths();
		int days = period.getDays();

		if (years == 0 && months == 0) {
			long totalDays = today.toEpochDay() - localDateOfBirth.toEpochDay();
			days = (int) totalDays;
		}

		String age = years + "Y " + months + "M " + days + "D";
		log.info("Calculated age: {}", age);
		return age;

	}


	/**
	 * Retrieves patient markers, including test details, patient name, and gender.
	 *
	 * @param patientId The ID of the patient whose markers are to be retrieved.
	 * @return A map containing patient details and a list of test details.
	 */
	@Override
	public Map<String, Object> getPatientMarkers(String patientId, String userId, String facilityId, String languageId, String sectionCode, String callingForm) throws IOException, InterruptedException {

		log.info("Fetching patient markers for patientId: {}", patientId);
		if (patientId == null || patientId.isEmpty() || userId == null || userId.isEmpty() || facilityId == null || facilityId.isEmpty() || languageId == null || languageId.isEmpty() || sectionCode == null || sectionCode.isEmpty()) {
		    return Collections.emptyMap();
		}

		// displayMarkersYn is a flag to check if the markers are displayed for the section
		String displayMarkersYn = rlSectionCtlRepository.getDiplayMarkersFlag(facilityId, sectionCode);
		displayMarkersYn = displayMarkersYn != null ? displayMarkersYn : "N";
		if("REG".equals(callingForm) && YesOrNoValue.NO.getValue().equals(displayMarkersYn)){
			log.debug("Patient markers are not displayed for patientId: {}", patientId);
			return Collections.emptyMap();
		}
		String patientMarkerStatus = resultEntrySpecimenScan.checkPatientMarkersExist(patientId);
		if(YesOrNoValue.NO.getValue().equals(patientMarkerStatus)) {
			log.debug("Patient markers are not displayed for patientId: {}", patientId);
			return Collections.emptyMap();
		}
		
		patientMarkersService.preQueryPatientId(patientId, languageId);

		if (!patientMarkersService.validatePatient(patientId, languageId)) {
			log.warn("Patient validation failed for patientId: {}", patientId);
			return Collections.emptyMap();
		}

		List<Object[]> results = resultEntryRepository.findPatientMarkerData(patientId);
		if (results.isEmpty()) {
			log.warn("No data found for patientId: {}", patientId);
			return Collections.emptyMap();
		}

		Map<String, Object> response = new HashMap<>();
		List<Map<String, Object>> testDetailsList = new ArrayList<>();


		for (Object[] row : results) {
			Map<String, Object> map = new HashMap<>();
			if (row.length >= 5) {
				map.put("testCode", row[0]);
				map.put("commentResult", row[1] != null ? row[1].toString().toUpperCase() : null);
				map.put("numResult", row[2]);
				map.put("numericPrefix", row[3]);
				map.put("description", row[4]);
			}
			Map<String, Object> formInitMap = patientMarkersService.formInit(patientId, userId,  facilityId,languageId, (String) row[0]);
			map.put("formInitMap", formInitMap);
			testDetailsList.add(map);
		}
		response.put("testDetails", testDetailsList);
		log.info("Retrieved {} test records for patientId: {}", testDetailsList.size(), patientId);
		return response;
	}

	private String combineFields(String... fields) {
		List<String> processedFields = Arrays.stream(fields).map(field -> field == null ? "" : field.trim())
				.collect(Collectors.toList());

		if (processedFields.stream().allMatch(String::isEmpty)) {
			return null;
		}

		return processedFields.stream().map(field -> field.isEmpty() ? "" : field).collect(Collectors.joining(" / "));
	}

	/**
	 * Procedure : KEY-LISTVAL Retrieves test result details for a given test code
	 * and language ID. If no records are found for the provided test code, filtered
	 * results are returned; otherwise, detailed results are retrieved.
	 *
	 * @param testCode   The test code to search for.
	 * @param languageId The language ID for the results.
	 * @return A list of {@link ResultTextCodeDTO} containing the test result
	 *         details.
	 * @throws ResourceNotFoundException If either the testCode or languageId is
	 *                                   null.
	 */
	public List<ResultTextCodeDTO> getTestResult(String testCode, String languageId, String searchKeyword) {
		validateInputParams(new Object[][] { { "Test Code", testCode }, { "Language Id", languageId } });
		log.debug("Retrieving test results for testCode: {} and languageId: {}", testCode, languageId);
		int vCount = rlResultTextForTestRepository.countResultTextCodesByTestCodeAndSectionCode(testCode);
		log.debug("Count of results for testCode {}: {}", testCode, vCount);
		List<Object[]> filteredResults = (vCount == 0)
				? resultTextCodeLangViewRepository.findFilteredResults(testCode, languageId, searchKeyword)
				: resultTextCodeLangViewRepository.getResultTextDetails(testCode, languageId, searchKeyword);
		log.debug("Fetched {} result(s) for testCode: {} and languageId: {}", filteredResults.size(), testCode,
				languageId);

		return filteredResults.stream()
				.filter(values -> values != null && values.length >= 5)
				.map(values -> {
					ResultTextCodeDTO resultTextCode = new ResultTextCodeDTO();

					resultTextCode.setDescription(values[0] != null ? values[0].toString() : null);
					resultTextCode.setCode(values[1] != null ? values[1].toString() : null);
					resultTextCode.setText(values[2] != null ? values[2].toString() : null);
					resultTextCode.setDiagnosis(values[3] != null ? values[3].toString() : null);
					resultTextCode.setCancerRegister(values[4] != null ? values[4].toString() : null);

					return resultTextCode;
				})
				.collect(Collectors.toList());

	}

	/**
	 * Retrieves test details for the eye icon by making API calls to fetch patient
	 * age and test details.
	 *
	 * @param testCode       The code of the test.
	 * @param specimenNumber The specimen number associated with the test.
	 * @param facilityId     The ID of the facility.
	 * @param sex            The sex of the patient.
	 * @param patientId      The ID of the patient.
	 * @return TestResultDTO The details of the test result.
	 * @throws IOException          If an error occurs during API communication or
	 *                              object mapping.
	 * @throws InterruptedException If the thread is interrupted during API call
	 *                              execution.
	 */
	public TestResultDTO getTestDetailsForEyeIcon(String testCode, String specimenNumber, String facilityId, String sex,
			String patientId, String groupTestCode, String languageId) throws IOException, InterruptedException {

		// Build the URL to fetch the patient's age
		String patientServiceUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "getTotalDaysOfFromDOBToCurrentDay").queryParam("patientId", patientId)
				.toUriString();

		log.debug("Fetching patient age from URL: {}", patientServiceUrl);

		// Make the API call to fetch the patient's age
		HttpResponse<String> response = apiService.makeApiCallForGet(patientServiceUrl);
		log.debug("Patient age API Response Status: {}, Body: {}", response.statusCode(), response.body());

		if (response.statusCode() != 200) {
			log.error("Failed to fetch patient age. Status Code: {}, Response Body: {}", response.statusCode(),
					response.body());
			throw new IOException("Error fetching patient age from API.");
		}

		String age = response.body();

		// Build the URL to fetch test details
		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "rl-test-results", "getTestDetailsForEyeIcon").queryParam("testCode", testCode)
				.queryParam("specimenNumber", specimenNumber).queryParam("facilityId", facilityId)
				.queryParam("sex", sex).queryParam("age", age).queryParam("groupTestCode",groupTestCode)
				.queryParam("languageId",languageId).toUriString();

		log.debug("Fetching test details from URL: {}", functionYnUrl);

		// Make the API call to fetch test details
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("Test details API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());

		if (responseMap.statusCode() != 200) {
			log.error("Failed to fetch test details. Status Code: {}, Response Body: {}", responseMap.statusCode(),
					responseMap.body());
			throw new IOException("Error fetching test details from  testbase API.");
		}

		// Map the response body to TestResultDTO
		TestResultDTO testDetails = objectMapper.readValue(responseMap.body(), TestResultDTO.class);
		log.debug("Test details retrieved successfully: {}", testDetails);

		return testDetails;
	}

	/**
	 * Retrieves the previous specimen history based on the provided specimen
	 * number, patient ID, language ID, and section code.
	 *
	 * This method constructs the URL for the API call using the provided
	 * parameters, then makes a GET request to fetch the previous specimen history
	 * data. It handles null or empty inputs by throwing a custom exception and logs
	 * relevant information for debugging purposes.
	 *
	 * @param specimenNo  The specimen number to fetch the history for.
	 * @param patientId   The patient ID to fetch the history for.
	 * @param languageId  The language ID for the desired language of the specimen
	 *                    history.
	 * @param sectionCode The section code to identify the specific section of the
	 *                    specimen history.
	 * @return A list of maps, each containing a previous specimen's details.
	 * @throws ResourceNotFoundException If any of the parameters (specimenNo,
	 *                                   patientId, languageId, or sectionCode) are
	 *                                   null or empty.
	 * @throws SneakyThrows              If there is an error during the API call or
	 *                                   JSON deserialization.
	 */

	@SneakyThrows
	public Map<String, Object> getPreviousSpecimenHistory(String patientId, String specimenNo, String facilityId,
			String languageId, String sectionCode) {

		validateQueryParams(patientId, "Patient Id");
		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(facilityId, "Facility Id");
		validateQueryParams(languageId, "Language Id");
		validateQueryParams(sectionCode, "Section Code");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "previousSpecimenHistory").queryParam("patientId", patientId)
				.queryParam("specimenNo", specimenNo).queryParam("facilityId", facilityId)
				.queryParam("languageId", languageId).queryParam("sectionCode", sectionCode).toUriString();
		log.debug("Calling API for Previous Specimen History list for specimenNo: {} | URL: {}", specimenNo,
				functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());

		Map<String, Object> previousSpecimenHistoryMap = objectMapper.readValue(responseMap.body(), Map.class);
		return previousSpecimenHistoryMap;
	}

	private void validateQueryParams(String value, String variableName) {
		if (value == null || value.isBlank()) {
			log.error("Invalid {} received.It cannot be null or empty", value);
			throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),
					variableName + " cannot be null or empty");
		}
	}


	/**
	 * Retrieves the status of previous test results for a given patient and specimen.
	 * <p>
	 * This method checks the presence of records in different result tables (Organism, Text, and SNOMED)
	 * and returns a map indicating whether each result type is available ("Y") or not ("N").
	 * </p>
	 *
	 * @param patientId        The unique identifier of the patient.
	 * @param specimenNo       The specimen number associated with the test.
	 * @param facilityId       The operating facility ID.
	 * @param groupTestCode    The group test code for the test.
	 * @param testCode         The specific test code.
	 * @param useSectionWordYn A boolean flag indicating whether to use the OLE section result table
	 *                          (true = use `RL_OLE_RESULT_TEXT`, false = use `RL_RESULT_TEXT`).
	 * @return A {@link Map} with keys:
	 *         <ul>
	 *           <li><b>cultureStat</b> - "Y" if organism result exists, otherwise "N"</li>
	 *           <li><b>textStat</b> - "Y" if text result exists, otherwise "N"</li>
	 *           <li><b>snomedStat</b> - "Y" if SNOMED result exists, otherwise "N"</li>
	 *         </ul>
	 */
	public Map<String, String> getPreviousResultStatus(String patientId, String specimenNo, String facilityId,
													   String groupTestCode, String testCode, boolean useSectionWordYn) {
		Map<String, String> resultMap = new HashMap<>();
		resultMap.put("cultureStat", "N");
		resultMap.put("textStat", "N");
		resultMap.put("snomedStat", "N");

		if (patientId == null || specimenNo == null || facilityId == null || groupTestCode == null || testCode == null) {
			return resultMap;
		}

		if (resultEntryRepository.existsInOrganismDtl(patientId, specimenNo, facilityId, groupTestCode, testCode)) {
			resultMap.put("cultureStat", "Y");
		}

		boolean textExists = useSectionWordYn
				? resultEntryRepository.existsInOleResultText(patientId, specimenNo, facilityId, groupTestCode, testCode)
				: resultEntryRepository.existsInTextResult(patientId, specimenNo, facilityId, groupTestCode, testCode);

		if (textExists) {
			resultMap.put("textStat", "Y");
		}

		if (resultEntryRepository.existsInSnomed(patientId, specimenNo, facilityId, groupTestCode, testCode)) {
			resultMap.put("snomedStat", "Y");
		}

		return resultMap;
	}

	/**
	 * Retrieves the clinical comments description for a specific patient and
	 * specimen by calling an external API.
	 *
	 * This method validates the provided `patientId` and `specimenNo`, constructs
	 * the URL for the API request, and makes an HTTP GET call to the relevant
	 * endpoint to fetch the clinical comments description. The response from the
	 * API is then parsed into a map and returned.
	 *
	 * @param specimenNo The specimen number associated with the request.
	 * @param facilityId The ID of the facility.
	 * @return A map containing the clinical comments description details returned
	 *         from the API. The map is expected to include various comment-related
	 *         data based on the response from the external service.
	 * @throws SneakyThrows If there is an error during the API call or JSON
	 *                      deserialization.
	 */

	@SneakyThrows
	public Map<String, Object> getClinicalCommentsDescription(String specimenNo, String facilityId) {
		validateQueryParams(specimenNo, "Specimen Number");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "clinicalCommentsDescription").queryParam("specimenNo", specimenNo)
				.queryParam("facilityId", facilityId).toUriString();
		log.debug("Calling API for Clinical Comments Description for specimenNo: {} | URL: {}", specimenNo,
				functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());
		Map<String, Object> clinicalCommentsDescriptionMap = objectMapper.readValue(responseMap.body(), Map.class);
		return clinicalCommentsDescriptionMap;

	}

	/**
	 * Retrieves the clinical history code and description for a specific specimen
	 * and patient by calling an external API.
	 *
	 * This method validates the provided `specimenNo` and `patientId`, constructs
	 * the URL for the API request, and makes an HTTP GET call to the relevant
	 * endpoint to fetch the clinical history details. The response from the API is
	 * then parsed into a list of maps and returned.
	 *
	 * @param specimenNo The specimen number associated with the request.
	 * @param patientId  The ID of the patient.
	 * @return A list of maps containing the clinical history code and description
	 *         details returned from the API. Each map in the list represents a
	 *         clinical history entry with relevant data.
	 * @throws SneakyThrows If there is an error during the API call or JSON
	 *                      deserialization.
	 */

	@SneakyThrows
	public List<Map<String, Object>> getClinicalHistoryCodeAndDescription(String specimenNo, String patientId) {
		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(patientId, "Patient Id");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "clinicalHistory").queryParam("specimenNo", specimenNo)
				.queryParam("patientId", patientId).toUriString();
		log.debug("Calling API for Clinical Comments Description for specimenNo: {} | URL: {}", specimenNo,
				functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());

		if (responseMap.body() == null || responseMap.body().isBlank()) {
			log.warn("Empty response body for specimenNo: {}", specimenNo);
			return Collections.emptyList();
		}
		List<Map<String, Object>> clinicalHistoryDescriptionList = objectMapper.readValue(responseMap.body(),
				List.class);
		return clinicalHistoryDescriptionList;
	}

	/**
	 * LOV - CNTRLBLK_RESULT_COMM_LOV2 Fetches a list of result comments for a
	 * specific section code, test code, and language ID. The method retrieves the
	 * result comments from the database using the specified parameters, processes
	 * them, and maps them to a list of {@link ListOfResultCommentsDTO} objects. If
	 * no data is found for the given test code, the method will return an empty
	 * list.
	 * 
	 * @return a list of {@link ListOfResultCommentsDTO} objects containing the
	 *         result comments
	 * @throws ResourceNotFoundException if any of the input parameters are null or
	 *                                   empty
	 */
	@Override
	public List<ListOfResultCommentsDTO> getListOfResultComments(String sectionCode, String testCode, String languageId, String searchKeyword, String specimenNo) {
		if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
			Long suspendedCount = patientRbcPhenotypeRepository.countSuspendedComments(sectionCode, testCode, languageId, searchKeyword);
			if (suspendedCount != null && suspendedCount > 0) {
				throw new BusinessException(
						ErrorCodes.ERROR_RL1014,
						ErrorCodes.ERROR_RL1014 + "- " +
								smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1014, languageId)
				);
			}
		}
		List<Object[]> resultComments = patientRbcPhenotypeRepository.getResultComments(sectionCode, testCode,
				languageId, searchKeyword);

		if ((resultComments == null || resultComments.isEmpty()) && StringUtils.isNotBlank(searchKeyword)) {
			throw new BusinessException(
					ErrorCodes.ERROR_RL1013,
					ErrorCodes.ERROR_RL1013 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1013, languageId)
			);
		}
		List<ListOfResultCommentsDTO> listOfResultCommentsDTOS = resultComments.stream().map(this::mapRowToResultCommentsDTO)
				.collect(Collectors.toList());
		setCommentSTblToScr(specimenNo, testCode);

		return listOfResultCommentsDTOS;
	}

	private ListOfResultCommentsDTO mapRowToResultCommentsDTO(Object[] row) {
		ListOfResultCommentsDTO resultCommentsDTO = new ListOfResultCommentsDTO();
		if (row != null) {
			resultCommentsDTO.setCode(row[0].toString());
			resultCommentsDTO.setDescription(row[1].toString());
			resultCommentsDTO.setMdroYn(row[2].toString());
			resultCommentsDTO.setNotifyYn(row[3].toString());
			resultCommentsDTO.setPromptCommentYn(row[4].toString());
			resultCommentsDTO.setReviewYn(row[5].toString());
		}
		return resultCommentsDTO;
	}

	@Override
	public Map<String, Object> getHighORLowIndicatorBasedOnTestCode(String numResult, String testCode,
			String numericPrefix, String facilityId, String patientId,String specimenNumber, String userId, String languageId,
			String callingFunction, List<InvestigationResultDTO> investigationResultDTO)
			throws IOException, InterruptedException {

		String vStatus = null;
		String roundDecimalYn = "";
		int noOfDecimals = 0;
		String numericResultYn = null;
		int significantDigit = 0;
		Optional<String> parameterStopCriStr = null;
		String criticalValueYn = null;
		String vHighLowInd = null;
		double finalResult = 0;
		double lowValueCritical = 0;
		double highValueCritical = 0;
		double physicianLowValue = 0;
		double physicianHighValue = 0;
		Map<String, Object> getRangeResult = new HashMap<>();
		Map<String, Object> significatDecimalDigits;
		Map<String, Object> ageRangeReports = new HashMap<>();
		String status = YesOrNoValue.NO.getValue();
		validateNumericPrefix(numericPrefix, testCode, languageId);

		Map<String, Object> patientData = getDaysAndGenderForPatient(patientId);

		String age = String.valueOf(patientData.get("dateOfBirth"));
		String sex = patientData.get("sex") != null ? patientData.get("sex").toString() : "Unknown";
		String updatedNumericPrefix = null;
		List<String> formulaFunctionByTestCode = testFunctionRepository.findFormulaFunctionByTestCode(testCode);
		String formula = formulaFunctionByTestCode != null && !formulaFunctionByTestCode.isEmpty() ? formulaFunctionByTestCode.get(0).replaceAll("[\\r\\n]+", "") : null;
		boolean isFormulaPresent = (formula != null);
		getRangeResult.put("isFormula", isFormulaPresent);
		if (isFormulaPresent) {
			getRangeResult.put("formula", formula);
			ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
			Set<String> testCodes = investigationResultDTO.stream().map(InvestigationResultDTO::getTestCode).collect(Collectors.toSet());
			List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
			Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));
			investigationResultDTO.stream()
				.forEach(dto -> dto.setRlTestCode(testCodeMap.get(dto.getTestCode())));
			validationRequestDTO.setListOfTestCodes(investigationResultDTO);
			validationRequestDTO.setSpecimenNo(specimenNumber);
			validationRequestDTO.setPatientId(patientId);
			validationRequestDTO.setFacilityId(facilityId);
			validationRequestDTO.setUserId(userId);
			validationAndReflexTests.rlFunction(validationRequestDTO);
			investigationResultDTO.stream()
					.filter(dto -> dto.getTestCode().equals(testCode))
					.findFirst()
					.ifPresent(dto -> {
						getRangeResult.put("numericPrefix",
								StringUtils.isNotBlank(dto.getNumericPrefix()) ? dto.getNumericPrefix() : null);
						getRangeResult.put("finalNumericResult",
								"0".equals(dto.getNumericResult()) ? null : dto.getNumericResult());
					});
			Object finalNumericResult = getRangeResult.get("finalNumericResult");
			if (finalNumericResult != null && !finalNumericResult.equals(0) && !finalNumericResult.equals("0")) {
				numResult = String.valueOf(finalNumericResult);
				numericPrefix = String.valueOf(getRangeResult.get("numericPrefix"));
			} else {
				numResult = null;
			}
		}
		if (numResult != null && !numResult.equals("null") && !numResult.isEmpty()) {
			if (!numResult.matches("-?\\d+(\\.\\d+)?")) {
				throw new BusinessException(ErrorCodes.ERROR_RL1093,
						ErrorCodes.ERROR_RL1093 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1093, languageId));
			}
			BigDecimal numericResult = new BigDecimal(numResult);
			if (numericResult.compareTo(BigDecimal.ZERO) < 0) {
				numericResult = numericResult.abs();
				vHighLowInd = "-";
				numericPrefix = "-";
				getRangeResult.put("numericPrefix", numericPrefix);
			} else {
				vHighLowInd = "+";
				updatedNumericPrefix = "+";
			}
			Map<String, Object> getTestCodeDetails = getTestCodeDesc(testCode);
			significantDigit = getTestCodeDetails.get("significantDigit") != null ? Integer.parseInt(getTestCodeDetails.get("significantDigit").toString()) : 0;
			noOfDecimals = getTestCodeDetails.get("noOfDecimals") != null ? Integer.parseInt(getTestCodeDetails.get("noOfDecimals").toString()) : 0;
			roundDecimalYn = Objects.requireNonNullElse(getTestCodeDetails.get("roundDecimal"), "N").toString();
			numericResultYn = Objects.requireNonNullElse(getTestCodeDetails.get("numericResult"), "N").toString();
			criticalValueYn = Objects.requireNonNullElse(getTestCodeDetails.get("criticalRange"), "N").toString();

			// Round the numeric result if needed (mimicking CHECK_ROUNDING_OF_DECIMAL)
			String numResultValue = null;
			if ("Y".equalsIgnoreCase(roundDecimalYn)) {
				numResultValue = roundToDecimalPlaces(numericResult.doubleValue(), noOfDecimals, roundDecimalYn);
			} else {
				numResultValue = numResult;
			}
			numericResult = new BigDecimal(numResultValue).abs();
			if ("Y".equals(numericResultYn)) {
				// PROCEDURE :vCALC_NUMERIC_RESULT
				if ("Y".equalsIgnoreCase(numericResultYn)) {
					if(numericPrefix == null || numericPrefix.isBlank()) {
						numericPrefix = "+";
					}
					if (numericPrefix != null && numericResult != null) {

						BigDecimal nNumericResult = BigDecimal.ZERO;
						BigDecimal cNumericResult = BigDecimal.ZERO;

						switch (numericPrefix) {
							case "+":
								nNumericResult = numericResult.multiply(BigDecimal.ONE);
								cNumericResult = nNumericResult;
								break;
							case "-":
								nNumericResult = numericResult;
								cNumericResult = numericResult.multiply(BigDecimal.valueOf(-1));
								break;
							case ">":
								nNumericResult = numericResult;
								cNumericResult = numericResult.add(BigDecimal.ONE);
								break;
							case "<":
								nNumericResult = numericResult;
								cNumericResult = numericResult.subtract(BigDecimal.ONE);
								break;
							default:
								nNumericResult = numericResult;
								cNumericResult = numericResult;
								break;
						}

						// Handling decimal precision & significant digits
						if (noOfDecimals != 0 || significantDigit != 0) {
							Map<String, Object> significantDecimalDigits = checkSignificantDecimalDigits(nNumericResult.doubleValue(),
									noOfDecimals, significantDigit);

							Object finalResultObj = significantDecimalDigits.get("finalResult");
							if (finalResultObj instanceof BigDecimal) {
								numericResult = (BigDecimal) finalResultObj;
							} else if (finalResultObj instanceof Number) {
								numericResult = new BigDecimal(((Number) finalResultObj).toString());
							} else if (finalResultObj instanceof String) {
								numericResult = new BigDecimal((String) finalResultObj);
							}
							boolean significantDigitsApplied = Boolean.parseBoolean(
									String.valueOf(significantDecimalDigits.get("significantDigitsApplied")));

						}
						String getLeadingZeros = getLeadingZeros(finalResult);
					}
				}
				Map<String, Object> result = addZeroAfterResult(numericResult, noOfDecimals, roundDecimalYn);
				Object formattedResultObj = result.get("formattedResult");
				getRangeResult.put("finalNumericResult", formattedResultObj);

					ageRangeReports = getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId, numericPrefix,
							helperService.parseDoubleSafe(numericResult.toString(), 0.0),patientId);

					status = ageRangeReports.get("vStatus") != null ? (String) ageRangeReports.get("vStatus") : YesOrNoValue.NO.getValue();

					Object ageRangeLowObj = ageRangeReports.get("ageRangeLow");
					lowValueCritical = (ageRangeLowObj instanceof Number) ? ((Number) ageRangeLowObj).doubleValue() : 0.0;

					Object ageRangeHighObj = ageRangeReports.get("ageRangeHigh");
					highValueCritical = (ageRangeHighObj instanceof Number) ? ((Number) ageRangeHighObj).doubleValue()
							: 0.0;

					char highLowIndicator = (char) ageRangeReports.get("highLowIndicator");
					BigDecimal adjustedNumericResult = BigDecimal.ZERO;
					getRangeResult.put("highLowIndicator", highLowIndicator);
					if ("-".equals(numericPrefix)) {
						adjustedNumericResult = numericResult.multiply(BigDecimal.valueOf(-1));
					}


			}
			Double lowValueCriticalRange = 0.0;
			Double highValueCriticalRange = 0.0;

			Double ageRangeLowValueCritical = null;
			Double ageRangeHighValueCritical = null;
			if (ageRangeReports.get("ageRangeLowCritical") != null && ageRangeReports.get("ageRangeHighCritical") != null) { //Added if condition to avoid null pointer
				ageRangeLowValueCritical = helperService.safeCastObjectToDouble(ageRangeReports.get("ageRangeLowCritical"), null);
				ageRangeHighValueCritical = helperService.safeCastObjectToDouble(ageRangeReports.get("ageRangeHighCritical"), null);
			}

			if (ageRangeLowValueCritical != null && ageRangeHighValueCritical != null) {
				lowValueCriticalRange = ageRangeLowValueCritical;
				highValueCriticalRange = ageRangeHighValueCritical;
			} else {

				Map<String, Object> getCriticalValueRange = testCodeRepository.findCriticalValuesByTestCode(testCode);

				// Safely extract values from the Map
				if (getCriticalValueRange != null) {
					Object lowValueObj = getCriticalValueRange.get("lowValueCritical");
					Object highValueObj = getCriticalValueRange.get("highValueCritical");

					// Convert to Double safely
					if (lowValueObj != null && highValueObj != null) { //Added if condition to avoid null pointer
						lowValueCriticalRange = helperService.safeCastObjectToDouble(lowValueObj, null);
						highValueCriticalRange = helperService.safeCastObjectToDouble(highValueObj, null);
					}
				}
			}

			parameterStopCriStr = smFunctionControlRepository.getStopCriticalStr();
			String result = getCriticalReview(numericResult.doubleValue(), numericPrefix, criticalValueYn, lowValueCriticalRange,
					highValueCriticalRange, parameterStopCriStr, status );
			getRangeResult.put("criticalValue", result);
		}
		
		return getRangeResult;
	}

	/**
	 * Retrieves the test code description by making an API call to the test-codes
	 * endpoint. Procedure: GET_TEST_CODE_DESC
	 * 
	 * @param testCode the test code for which the description needs to be fetched.
	 * @return a map containing key-value pairs of test code description attributes.
	 * @throws IOException          if an error occurs while processing the
	 *                              response.
	 * @throws InterruptedException if the thread executing the API call is
	 *                              interrupted.
	 */
	public Map<String, Object> getTestCodeDesc(String testCode) throws IOException, InterruptedException {
		log.debug("Starting GET_TEST_CODE_DESC procedure for TestCode: {}", testCode);
		String testCodeDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "get-test-code-desc", testCode).toUriString();
		HttpResponse<String> testCodeDescResponse = apiService.makeApiCallForGet(testCodeDescUrl);
		log.debug("Received response from Test Code Description API. Status Code: {}, Body: {}",
				testCodeDescResponse.statusCode(), testCodeDescResponse.body());
		Map<String, Object> testCodeDesc = objectMapper.readValue(testCodeDescResponse.body(), new TypeReference<>() {
		});
		log.debug("Successfully retrieved Test Code Description for TestCode: {}. Description: {}", testCode,
				testCodeDesc);
		return testCodeDesc;
	}

	String roundToDecimalPlaces(double numericResult, int noOfDecimals, String roundDecimalYn) {
		return validationAndReflexTests.checkRoundOfDecimal(String.valueOf(numericResult), roundDecimalYn, noOfDecimals);
	}

	public String getLeadingZeros(double finalResult) {
		String result = String.valueOf(Math.abs(finalResult));
		String finalResultString;
		long floorValue = (long) finalResult;

		if (finalResult > 0) {
			if (floorValue == 0) {
				if (finalResult > 0) {
					// Adjust result length to 9 characters
					result = result.length() > 9 ? result.substring(0, 9) : result;
					finalResultString = "0" + result;
				} else {
					finalResultString = "0";
				}
			} else {
				if (floorValue < 0) {
					if (finalResult > 0 && finalResult < 1) {
						// Adjust result length to 8 characters
						result = result.length() > 8 ? result.substring(0, 8) : result;
						finalResultString = "-0" + result;

						if (Double.parseDouble(result) == 0) {
							finalResultString = "0";
						}
					} else {
						finalResultString = "0";
					}
				} else {
					finalResultString = result;
				}
			}
		} else {
			finalResultString = "0";
		}

		return finalResultString;
	}

	@Override
	public Map<String, Object> checkSignificantDecimalDigits(double numericResult, int noOfDecimals,
			int significantDigits) {
		String tempResult = String.format("%.15f", numericResult).replaceAll("0*$", "").replaceAll("\\.$", "");

		String integerPart = null;
		String decimalPart = null;
		int decimalPosition = tempResult.indexOf(".");
		String finalResult;
		boolean significantDigitsApplied = false;

		if (decimalPosition > 0) {
			integerPart = tempResult.substring(0, decimalPosition);
			if (tempResult.length() > decimalPosition) {
				decimalPart = tempResult.substring(decimalPosition + 1);
			}
		} else {
			integerPart = tempResult;
		}

		if (integerPart != null) {
			if (significantDigits > 0) {
				if (integerPart.length() <= significantDigits) {
					finalResult = integerPart;
				} else {
					significantDigitsApplied = true;
					String significantPart = integerPart.substring(0, significantDigits);

					int nextDigit = Integer.parseInt(integerPart.substring(significantDigits, significantDigits + 1));
					if (nextDigit >= 5) {
						significantPart = String.valueOf(Integer.parseInt(significantPart) + 1);
					}

					int adjustedLength = (significantPart.length() > significantDigits) ? integerPart.length() + 1
							: integerPart.length();

					if (nextDigit == 9) {
						finalResult = significantPart + "0".repeat(adjustedLength - significantDigits);
						if (finalResult.length() > 10) {
							finalResult = tempResult;
						}
					} else {
						finalResult = significantPart + "0".repeat(adjustedLength - significantDigits);
					}
				}
			} else {
				finalResult = integerPart;
			}
		} else {
			finalResult = "";
		}

		if (decimalPart != null && !significantDigitsApplied) {
			if (noOfDecimals > 0) {
				finalResult += ".";
				if (decimalPart.length() <= noOfDecimals) {
					finalResult += decimalPart;
				} else {
					finalResult += decimalPart.substring(0, noOfDecimals);
				}
			}
		}

		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("significantDigitsApplied", significantDigitsApplied);
		resultMap.put("finalResult", finalResult);
		return resultMap;
	}

	public static Map<String, Object> addZeroAfterResult(BigDecimal numericResult, int noOfDecimals, String roundResultYn) {
		Map<String, Object> resultMap = new HashMap<>();

		if (numericResult == null) {
			resultMap.put("formattedResult", "");
			return resultMap;
		}

		BigDecimal formattedResult = numericResult;

		if ("Y".equalsIgnoreCase(roundResultYn)) {
			formattedResult = formattedResult.setScale(noOfDecimals, RoundingMode.HALF_UP);
		} else {
			// No rounding, just pad zeros if needed
			int existingScale = formattedResult.scale();
			if (existingScale < noOfDecimals) {
				formattedResult = formattedResult.setScale(noOfDecimals, RoundingMode.HALF_UP);
			}
		}

		// Ensure string does not exceed 10 characters
		String resultStr = formattedResult.toPlainString();
		if (resultStr.length() > 10) {
			resultStr = resultStr.substring(0, 10);
		}

		resultMap.put("formattedResult", resultStr);
		return resultMap;
	}

	/**
	 * Procedure : whenMouseDoubleClicked
	 * Retrieves the age range for a given test based on sex, age, and other
	 * parameters.
	 *
	 * @param sex            the sex of the person (male, female, unknown)
	 * @param age            the age of the person
	 * @param testCode       the test code for which the age range needs to be
	 *                       fetched
	 * @param specimenNumber the specimen number
	 * @param facilityId     the facility ID
	 * @return a map containing the low and high values for the age range
	 * @throws IOException              if there is an issue with data retrieval
	 * @throws InterruptedException     if the thread is interrupted during
	 *                                  execution
	 * @throws IllegalArgumentException if invalid inputs (like sex) are provided
	 */
	public Map<String, Object> getAgeRangeInResult(String sex, String age, String testCode, String specimenNumber,
																								 String facilityId, String numericPrefix, double numericResult, String patientId)
			throws IOException, InterruptedException, IllegalArgumentException {

		// Retrieve test details for the given testCode
		TestCode testDetails = getDetailsByTestCode(testCode);
		Double physicianLowValue = testDetails != null && testDetails.getPhysicianLowValue() != null ? Double.valueOf(testDetails.getPhysicianLowValue()) : null;
		Double physicianHighValue = testDetails != null && testDetails.getPhysicianHighValue() != null ? Double.valueOf(testDetails.getPhysicianHighValue()) : null;
		String ageRangeLow = null, ageRangeHigh = null;
		String sexRangeYN = testDetails.getAgeSexRange();
		String testDetailsTestCode = testDetails.getTestCode();
		String testMethodCode = rlReferredTestCodeRepository.flFindTestMethodCode(testCode, facilityId);

		// Fetch interval sequence number if applicable
		Long intervalSequenceNumber = getIntervalSequenceNumber(specimenNumber, testCode, facilityId) != null
				? getIntervalSequenceNumber(specimenNumber, testCode, facilityId)
				: null;

		// Initialize maps for storing age range results
		Map<String, Object> ageRangeReports = new HashMap<>();
		Map<String, Object> ageRangeDetails = new HashMap<>();
		Object[] ageDetails = new Object[2];

		// Log starting the method execution
		log.debug("Fetching age range details for testCode: {}, specimenNumber: {}, sex: {}, age: {}, facilityId: {}",
				testCode, specimenNumber, sex, age, facilityId);

		if ("Y".equalsIgnoreCase(sexRangeYN)) {

			Sex validSex = Sex.fromValue(sex);
			sex = validSex.getValue();

			Map<String, Object> patientData = getDaysAndGenderForPatient(patientId);

			String ageInDays = String.valueOf(patientData.get("dateOfBirth"));

			// Fetch age range for the specified sex
			if ("M".equalsIgnoreCase(sex) || "F".equalsIgnoreCase(sex) || "U".equalsIgnoreCase(sex)) {
				ageRangeReports = getAgeRangeForReporting(testCode, testMethodCode, intervalSequenceNumber, sex, ageInDays,
						facilityId);
				if(ageRangeReports!=null) {
					ageRangeLow = ageRangeReports.get("vLowValue")!=null ? ageRangeReports.get("vLowValue").toString():null;
					ageRangeHigh = ageRangeReports.get("vHighValue")!=null?ageRangeReports.get("vHighValue").toString():null;
				}
			}

			// Check if valid age range reports are found
			if ("Y".equals(ageRangeReports.get("status"))) {
				ageRangeLow = ageRangeReports.get("vLowValue").toString();
				ageRangeHigh = ageRangeReports.get("vHighValue").toString();
			} else {
				// Fetch default age range if no valid reports found
				Object[] ageDetailsAll = rlTestCodeRepository.getAgeRange(testCode);
				if (ageDetailsAll != null) {
					ageDetails = (Object[]) ageDetailsAll[0];
					ageRangeLow = ageDetails.length == 2 && ageDetails[0] != null ? ageDetails[0].toString() : null;
					ageRangeHigh = ageDetails.length == 2 && ageDetails[1] != null ? ageDetails[1].toString() : null;
				}
			}
		} else {
			Object[] ageDetailsAll = rlTestCodeRepository.getAgeRange(testCode);
			if (ageDetailsAll != null) {
				ageDetails = (Object[]) ageDetailsAll[0];
				ageRangeLow = ageDetails.length == 2 && ageDetails[0] != null ? ageDetails[0].toString() : null;
				ageRangeHigh = ageDetails.length == 2 && ageDetails[1] != null ? ageDetails[1].toString() : null;
			}

		}
		double l_numeric_result = 0.0;
		if ("-".equals(numericPrefix)) {
			l_numeric_result = numericResult * -1;
		} else {
			l_numeric_result = numericResult;
		}
		Double ageRangeLowVal = null;
		Double ageRangeHighVal = null;
		if (ageRangeLow != null && ageRangeHigh != null) {
			ageRangeLowVal = (ageRangeLow.isEmpty() || "null".equalsIgnoreCase(ageRangeLow.trim()))
					? 0.0 : Double.parseDouble(ageRangeLow);

			ageRangeHighVal = (ageRangeHigh.isEmpty() || "null".equalsIgnoreCase(ageRangeHigh.trim()))
					? 0.0 : Double.parseDouble(ageRangeHigh);
		}
		char vHighLowInd = ' ';
		Map<String, Object> ndValue = rlParamRepository.getRlParamData();
		if (ageRangeLowVal != null && ageRangeHighVal != null) {
			if (Double.compare(l_numeric_result, ageRangeLowVal) == 0 && "<".equals(numericPrefix)) {
				vHighLowInd = (char) ndValue.get("lowValueInd");
			} else if (l_numeric_result < ageRangeLowVal) {
				vHighLowInd = (char) ndValue.get("lowValueInd");
			} else if (Double.compare(l_numeric_result, ageRangeHighVal) == 0 && ">".equals(numericPrefix)) {
				vHighLowInd = (char) ndValue.get("highValueInd");
			} else if (l_numeric_result > ageRangeHighVal) {
				vHighLowInd = (char) ndValue.get("highValueInd");
			}
		}

		// Add the retrieved age range values to the result map
		ageRangeDetails.put("ageRangeLow", ageRangeLow);
		ageRangeDetails.put("ageRangeHigh", ageRangeHigh);
		ageRangeDetails.put("highLowIndicator", vHighLowInd);
		ageRangeDetails.put("vStatus", ageRangeReports.get("status"));
		ageRangeDetails.put("intervalSequenceNumber", intervalSequenceNumber);
		ageRangeDetails.put("testMethodCode", testMethodCode);

		//add critical values
		ageRangeDetails.put("criticalRange", testDetails.getCriticalRange());
		ageRangeDetails.put("ageRangeLowCritical", ageRangeReports.get("lowValueCritical"));
		ageRangeDetails.put("ageRangeHighCritical", ageRangeReports.get("highValueCritical"));
		// Log the final age range details
		log.debug("Age range details for testCode: {}: Low: {}, High: {}", testCode, ageRangeLow, ageRangeHigh);

		return ageRangeDetails;
	}

	@Override
	public String getCriticalReview(Double numericResult, String numericPrefix, String criticalValueYn,
			Double lowValueCritical, Double highValueCritical, Optional<String> parameterStopCriStr, String vFlag) {

		log.info(
				"Method getCriticalReview called with values: numericResult={}, numericPrefix={}, criticalValueYn={}, "
						+ "lowValueCritical={}, " + "highValueCritical={}, parameterStopCriStr={}, vFlag={}",
				numericResult, numericPrefix, criticalValueYn, lowValueCritical, highValueCritical,
				parameterStopCriStr.orElse("N"), vFlag);

		String criticalReviewYn = "N";
		String stopCriStr = parameterStopCriStr.orElse("N");
		String resultChangedYn = "N";
		String criticalValueYnResult = "";
		Double lNumericResult = null;
		String rFlag = "R";
		String YFlag = "Y";
		String resultCommentDesc2 = null;
		String resultCommentDesc3 = null;
		String resultCommentDesc4 = null;

		if (numericResult != null) {
			lNumericResult = "-".equals(numericPrefix) ? numericResult * -1 : numericResult;

			if (YFlag.equalsIgnoreCase(criticalValueYn)) {
				if (lowValueCritical != null && highValueCritical != null) {
					if (lNumericResult != null) {
						if (lNumericResult.equals(lowValueCritical) && "<".equals(numericPrefix)) {
							criticalReviewYn = "Y";
						} else if (lNumericResult < lowValueCritical) {
							criticalReviewYn = "Y";
						} else if (lNumericResult.equals(highValueCritical) && ">".equals(numericPrefix)) {
							criticalReviewYn = "Y";
						} else if (lNumericResult > highValueCritical) {
							criticalReviewYn = "Y";
						} else {
							criticalReviewYn = "N";
						}
					}
				}
			}

			if (rFlag.equals(vFlag)) {
				if (YFlag.equals(criticalReviewYn)) {
					if (YFlag.equals(stopCriStr)) {
						resultCommentDesc2 = null;
						resultCommentDesc3 = null;
						resultCommentDesc4 = null;
					}

					resultChangedYn = "Y";

					resetResultCommentDesc(resultCommentDesc2, resultCommentDesc3, resultCommentDesc4);

				} else {
					resetResultCommentDesc(null, null, null);
				}

				if (YFlag.equals(criticalReviewYn)) {
					criticalValueYnResult = "Y";
				} else {
					criticalValueYnResult = " ";
				}
			}
		}

		return criticalReviewYn;
	}

	/**
	 * Resets result comment descriptions based on the given values. If all three
	 * values are null, the descriptions are reset to empty.
	 */
    void resetResultCommentDesc(String desc2, String desc3, String desc4) {
		if (desc2 == null && desc3 == null && desc4 == null) {
			log.info("Resetting result comment descriptions to empty.");
		} else {
			log.info("Setting result comment descriptions:\nDesc2: {}\nDesc3: {}\nDesc4: {}", desc2, desc3, desc4);
		}
	}

	TestCode getDetailsByTestCode(String testCode) {
		TestCode testDescriptionDetails = testCodeRepository.findByTestCode(testCode);
		return testDescriptionDetails;
	}

	Long getIntervalSequenceNumber(String specimenNumber, String testCode, String facilityId) {
		return rlIntervalTestSpecimensRepository.findIntervalSeqNo(Long.valueOf(specimenNumber), facilityId, testCode);
	}

	/**
	 * Retrieves the age range values (normal and critical) for a given test code, test method, and patient demographics.
	 * <p>
	 * This method fetches test-specific reference values based on age, sex, and facility configuration.
	 * It considers system-level flags such as `newAgeSexRange` and `criticalValueCheck`, and conditionally
	 * queries different repositories to determine the applicable value ranges.
	 * </p>
	 *
	 * <p>
	 * The returned map typically contains the following keys:
	 * <ul>
	 *   <li><b>vLowValue</b>: Lower bound of the normal range</li>
	 *   <li><b>vHighValue</b>: Upper bound of the normal range</li>
	 *   <li><b>lowValueCritical</b>: Lower bound of the critical range</li>
	 *   <li><b>highValueCritical</b>: Upper bound of the critical range</li>
	 *   <li><b>status</b>: Indicates whether the values were fetched using facility-specific rules (Y/N/null)</li>
	 * </ul>
	 * </p>
	 *
	 * @param testCode              the lab test code used to identify the test
	 * @param testMethodCode        the specific method code used for the test (nullable)
	 * @param intervalSequenceNumber the sequence number representing the test interval
	 * @param sex                   the sex of the patient ("M", "F", or other applicable values)
	 * @param age                   the age of the patient (typically in a formatted string, e.g., "30Y")
	 * @param facilityId            the unique identifier of the facility performing the test
	 * @return a map containing the computed or retrieved age range and critical values for the test
	 * @throws IOException           if an I/O error occurs during external API calls
	 * @throws InterruptedException  if the thread is interrupted while making external calls
	 * @throws DataAccessException   if an error occurs while accessing the database
	 */
	@Override
	public Map<String, Object> getAgeRangeForReporting(String testCode, String testMethodCode,
													   Long intervalSequenceNumber, String sex, String age, String facilityId)
			throws IOException, InterruptedException, DataAccessException {
		log.info(
				"Fetching age range details for Test Code: {}, Test Method Code: {}, Interval: {}, Sex: {}, Age: {}, Facility ID: {}",
				testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

		Map<String, Object> ageRangeDetails = new HashMap<>();

		TestCode testDetailsForReportRange = getDetailsByTestCode(testCode);
		Double lowValueNormal = testDetailsForReportRange != null && testDetailsForReportRange.getLowValueNormal() != null ? Double.valueOf(testDetailsForReportRange.getLowValueNormal()) : null;
		Double highValueNormal = testDetailsForReportRange != null && testDetailsForReportRange.getHighValueNormal() != null ? Double.valueOf(testDetailsForReportRange.getHighValueNormal()) : null;
		Double lowValueCritical = testDetailsForReportRange != null && testDetailsForReportRange.getLowValueCritical() != null ? Double.valueOf(testDetailsForReportRange.getLowValueCritical()) : null;
		Double highValueCritical = testDetailsForReportRange != null && testDetailsForReportRange.getHighValueCritical() != null ? Double.valueOf(testDetailsForReportRange.getHighValueCritical()) : null;

		log.debug(
				"Fetched test details: lowValueNormal: {}, highValueNormal: {}, lowValueCritical: {}, highValueCritical: {}",
				lowValueNormal, highValueNormal, lowValueCritical, highValueCritical);

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
				.pathSegment("api", "site-params", "newAgeSexRange").toUriString();
		HttpResponse<String> response = apiService.makeApiCallForGet(functionYnUrl);

		String facilityDetail = response.body();
		log.debug("Facility Detail Response: {}", facilityDetail);

		String functionYnUrlForCriticalCheck = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
				.pathSegment("api", "site-params", "criticalValueCheck").toUriString();
		HttpResponse<String> responseOfCriticalCheck = apiService.makeApiCallForGet(functionYnUrlForCriticalCheck);

		String facilityDetailForCriticalValue = responseOfCriticalCheck.body();
		log.debug("Facility Critical Value Response: {}", facilityDetailForCriticalValue);

		Integer newAgeSexRangeFun = facilityDetail != null ? Integer.valueOf(facilityDetail) : null;
		String criticalValueCheck = facilityDetailForCriticalValue;

		log.debug("newAgeSexRangeFun: {}, criticalValueCheck: {}", newAgeSexRangeFun, criticalValueCheck);

		if (newAgeSexRangeFun != null && newAgeSexRangeFun == 0) {
			log.info("Processing with newAgeSexRangeFun == 0");

			if (criticalValueCheck.equalsIgnoreCase("N")) {

				if (testMethodCode != null) {
					Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(testCode,
							testMethodCode, intervalSequenceNumber, sex, age);
					log.debug("Fetched age details with testMethodCode: {}", ageDetails);
					ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
					ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
					ageRangeDetails.put("status", null);

				} else {
					Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, sex,
							age);
					log.debug("Fetched age details with null testMethodCode: {}", ageDetails);
					ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
					ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
					ageRangeDetails.put("status", "N");
				}
			} else if (criticalValueCheck.equalsIgnoreCase("Y")) {

				if (testMethodCode != null) {
					Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(testCode,
							testMethodCode, intervalSequenceNumber, sex, age);
					log.debug("Fetched age details with testMethodCode: {}", ageDetails);
					ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
					ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
					ageRangeDetails.put("status", "N");
				}
			} else {
				log.warn("No valid critical value check found, proceeding with default values.");
				Object[] ageDetailsList = ageSexRangeRepository
						.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age);
				if(ageDetailsList!=null && ageDetailsList.length>0) {
					Object[] ageDetails = ageDetailsList[0]!=null?(Object[]) ageDetailsList[0]:null;

					ageRangeDetails.put("vLowValue", ageDetails.length>=0 && ageDetails[0] != null  ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails.length>=1 && ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical", ageDetails.length>=2 && ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
					ageRangeDetails.put("highValueCritical", ageDetails.length>=3 && ageDetails[3] != null ? ageDetails[3] : highValueCritical);
					ageRangeDetails.put("status", Variables.Y);
				}
			}
		} else {

			if (criticalValueCheck.equalsIgnoreCase("N")) {

				if (testMethodCode != null) {
					Object[] ageDetails = rlAgeSexRangeFacilityRepository
							.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(testCode, facilityId, testMethodCode,
									intervalSequenceNumber, sex, age);
					log.debug("Fetched age details with testMethodCode: {}", ageDetails);
					ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
					ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
					ageRangeDetails.put("status", "Y");

					if (ageDetails == null) {
						Optional<Object[]> ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository
								.fetchAgeSexRangeDataWhenNoDataFound(testCode, testMethodCode, intervalSequenceNumber,
										sex, age);
						Object[] ageDetailsEach = ageDetailsWhenNoDataFound.get();
						ageRangeDetails.put("vLowValue",
								ageDetailsEach[0] != null ? ageDetailsEach[0] : lowValueNormal);
						ageRangeDetails.put("vHighValue",
								ageDetailsEach[1] != null ? ageDetailsEach[1] : highValueNormal);
						ageRangeDetails.put("lowValueCritical",
								ageDetailsEach[2] != null ? ageDetailsEach[2] : lowValueCritical);
						ageRangeDetails.put("highValueCritical",
								ageDetailsEach[3] != null ? ageDetailsEach[3] : highValueCritical);
						ageRangeDetails.put("status", "N");
					}
				} else {
					Object[] ageDetailsForN = rlAgeSexRangeFacilityRepository
							.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(testCode, facilityId,
									sex, age);
					log.debug("Fetched age details with null testMethodCode: {}", ageDetailsForN);
					ageRangeDetails.put("vLowValue", ageDetailsForN[0] != null ? ageDetailsForN[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetailsForN[1] != null ? ageDetailsForN[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical",
							ageDetailsForN[2] != null ? ageDetailsForN[2] : lowValueCritical);
					ageRangeDetails.put("highValueCritical",
							ageDetailsForN[3] != null ? ageDetailsForN[3] : highValueCritical);
					ageRangeDetails.put("status", "Y");

					if (ageDetailsForN == null) {
						Object[] ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository
								.fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age);
						log.debug("Fetched age details when no data found: {}", ageDetailsWhenNoDataFound);
						ageRangeDetails.put("vLowValue",
								ageDetailsWhenNoDataFound[0] != null ? ageDetailsWhenNoDataFound[0] : lowValueNormal);
						ageRangeDetails.put("vHighValue",
								ageDetailsWhenNoDataFound[1] != null ? ageDetailsWhenNoDataFound[1] : highValueNormal);
						ageRangeDetails.put("lowValueCritical",
								ageDetailsWhenNoDataFound[2] != null ? ageDetailsWhenNoDataFound[2] : lowValueCritical);
						ageRangeDetails.put("highValueCritical",
								ageDetailsWhenNoDataFound[3] != null ? ageDetailsWhenNoDataFound[3]
										: highValueCritical);
						ageRangeDetails.put("status", "N");
					}
				}
			} else if (criticalValueCheck.equalsIgnoreCase("Y")) {

				if (testMethodCode != null) {
					Object[] ageDetails = rlAgeSexRangeFacilityRepository
							.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(testCode, facilityId, testMethodCode,
									intervalSequenceNumber, sex, age);
					log.debug("Fetched age details with testMethodCode: {}", ageDetails);
					ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
					ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
					ageRangeDetails.put("status", "Y");
				}
			}
		}

		log.info("Returning age range details: {}", ageRangeDetails);
		return ageRangeDetails;
	}

	//GET_AGE_RANGE_FOR_REPORTING
	public Map<String, Object> flGetAgeRangeForReporting(String testCode, String testMethodCode,
														  Long intervalSequenceNumber, String sex, String age, String facilityId)
			throws IOException, InterruptedException {
		log.info(
				"Fetching age range details for Test Code: {}, Test Method Code: {}, Interval: {}, Sex: {}, Age: {}, Facility ID: {}",
				testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

		Map<String, Object> ageRangeDetails = new HashMap<>();

		TestCode testDetailsForReportRange = getDetailsByTestCode(testCode);
		Double lowValueNormal = testDetailsForReportRange != null && testDetailsForReportRange.getLowValueNormal() != null ? Double.valueOf(testDetailsForReportRange.getLowValueNormal()) : null;
		Double highValueNormal = testDetailsForReportRange != null && testDetailsForReportRange.getHighValueNormal() != null ? Double.valueOf(testDetailsForReportRange.getHighValueNormal()) : null;

		log.debug(
				"Fetched test details: lowValueNormal: {}, highValueNormal: {}",
				lowValueNormal, highValueNormal);

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
				.pathSegment("api", "site-params", "newAgeSexRange").toUriString();
		HttpResponse<String> response = apiService.makeApiCallForGet(functionYnUrl);

		String facilityDetail = response.body();
		log.debug("Facility Detail Response: {}", facilityDetail);

		;

		Integer newAgeSexRangeFun = Integer.valueOf(facilityDetail);

		log.debug("newAgeSexRangeFun: {}", newAgeSexRangeFun);

		if (newAgeSexRangeFun == 0) {
			log.info("Processing with newAgeSexRangeFun == 0");

			if (testMethodCode != null) {
				Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(testCode,
						testMethodCode, intervalSequenceNumber, sex, age);
				log.debug("Fetched age details with testMethodCode: {}", ageDetails);
				ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
				ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
				ageRangeDetails.put("status", null);

			} else {
				Object[] ageDetails = ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, sex,
						age);
				log.debug("Fetched age details with null testMethodCode: {}", ageDetails);
				ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
				ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
				ageRangeDetails.put("status", "N");
			}
		} else {
			if (testMethodCode != null) {
				try {
					Object[] ageDetails = rlAgeSexRangeFacilityRepository
							.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(testCode, facilityId, testMethodCode,
									intervalSequenceNumber, sex, age);
					log.debug("Fetched age details with testMethodCode: {}", ageDetails);
					ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
					ageRangeDetails.put("status", "Y");

					if (ageDetails == null || ageDetails.length == 0 || (ageDetails[0] == null && ageDetails[1] == null)) {
						Optional<Object[]> ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository
								.fetchAgeSexRangeDataWhenNoDataFound(testCode, testMethodCode, intervalSequenceNumber, sex, age);
						ageDetailsWhenNoDataFound.ifPresentOrElse((ageDetailsEach -> {
							ageRangeDetails.put("vLowValue",
									ageDetailsEach[0] != null ? ageDetailsEach[0] : lowValueNormal);
							ageRangeDetails.put("vHighValue",
									ageDetailsEach[1] != null ? ageDetailsEach[1] : highValueNormal);
						}), () -> {
							ageRangeDetails.put("vLowValue", null);
							ageRangeDetails.put("vHighValue", null);
						});
						ageRangeDetails.put("status", "N");
					}

				} catch (Exception e) {
					log.debug("Setting default null values due to exception.");
					ageRangeDetails.put("vLowValue", null);
					ageRangeDetails.put("status", "N");
					ageRangeDetails.put("vHighValue", null);
				}
			}
			else {
				try {
					Object[] ageDetailsForN = rlAgeSexRangeFacilityRepository
							.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(testCode, facilityId,
									sex, age);
					log.debug("Fetched age details with null testMethodCode: {}", ageDetailsForN);
					ageRangeDetails.put("vLowValue", ageDetailsForN[0] != null ? ageDetailsForN[0] : lowValueNormal);
					ageRangeDetails.put("vHighValue", ageDetailsForN[1] != null ? ageDetailsForN[1] : highValueNormal);
					ageRangeDetails.put("status", "Y");

					if (ageDetailsForN == null || ageDetailsForN.length == 0 || (ageDetailsForN[0] == null && ageDetailsForN[1] == null)) {
						Optional<Object[]> ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository
								.flfetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age);

						log.debug("Fetched age details when no data found: {}", ageDetailsWhenNoDataFound);

						ageDetailsWhenNoDataFound.ifPresentOrElse(ageDetailsEach -> {
							ageRangeDetails.put("vLowValue",
									ageDetailsEach[0] != null ? ageDetailsEach[0] : lowValueNormal);
							ageRangeDetails.put("vHighValue",
									ageDetailsEach[1] != null ? ageDetailsEach[1] : highValueNormal);
						}, () -> {
							ageRangeDetails.put("vLowValue", null);
							ageRangeDetails.put("vHighValue", null);
						});

						ageRangeDetails.put("status", "N");
					}

				} catch (Exception e) {
					log.debug("Setting default null values due to exception.");
					ageRangeDetails.put("vLowValue", null);
					ageRangeDetails.put("status", "N");
					ageRangeDetails.put("vHighValue", null);
				}
			}
		}

		log.info("Returning age range details: {}", ageRangeDetails);
		return ageRangeDetails;
	}



	/**
	 * Fetches the current specimen history based on the provided parameters.
	 *
	 * This method validates the input parameters, constructs the appropriate API
	 * request URL, makes a GET request to the external service, and returns the
	 * response data in the form of a list of maps containing specimen history
	 * information.
	 *
	 * @param specimenNo  The specimen number to fetch the history for.
	 * @param patientId   The patient ID associated with the specimen.
	 * @param languageId  The language identifier for the response.
	 * @param sectionCode The section code related to the specimen history.
	 * @return A list of maps containing the specimen history details.
	 * @throws Exception If there is an error during the API call or processing.
	 */

	@SneakyThrows
	public List<Map<String, Object>> getCurrentSpecimenHistory(String specimenNo, String patientId, String languageId,
			String sectionCode) {

		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(patientId, "Patient Id");
		validateQueryParams(languageId, "Language Id");
		validateQueryParams(sectionCode, "Section Code");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "currentSpecimenHistory").queryParam("specimenNo", specimenNo)
				.queryParam("patientId", patientId).queryParam("languageId", languageId)
				.queryParam("sectionCode", sectionCode).toUriString();
		log.debug("Calling API for Previous Specimen History list for specimenNo: {} | URL: {}", specimenNo,
				functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());
	  
		if (responseMap.body() == null || responseMap.body().isBlank()) {
	        log.warn("Empty response for currentSpecimenHistory. Returning empty list.");
	        return Collections.emptyList();
	    }
		List<Map<String, Object>> currentSpecimenHistoryMap = objectMapper.readValue(responseMap.body(), List.class);
		return currentSpecimenHistoryMap;
	}

	/**
	 * Fetches the clinical text code descriptions and associated text based on the
	 * provided parameters.
	 *
	 * This method validates the input parameters, constructs the appropriate API
	 * request URL, makes a GET request to the external service, and returns the
	 * response data as a list of maps containing clinical text code descriptions
	 * and text.
	 *
	 * @param sectionCode The section code for which clinical text information is
	 *                    required.
	 * @param languageId  The language identifier for the response.
	 * @return A list of maps where each map contains a clinical text code and its
	 *         description.
	 * @throws Exception If there is an error during the API call or processing.
	 */

	@SneakyThrows
	public List<Map<String, String>> getClinicalTextCodeDescAndText(String sectionCode, String languageId) {
		validateQueryParams(sectionCode, "Section Code");
		validateQueryParams(languageId, "Language Id");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "clinicalHistoryList").queryParam("sectionCode", sectionCode)
				.queryParam("languageId", languageId).toUriString();
		log.debug("Calling API for Clinical Comments Description | URL: {}", functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());
		List<Map<String, String>> clinicalHistoryList = objectMapper.readValue(responseMap.body(), List.class);
		return clinicalHistoryList;
	}

	@Override
	@Transactional
	public Map<String, Object> fetchSpecimenDetailsForInvestigation(String specimenNo, String facilityId,
			String applicationVersion, String userId, String sectionCode, String languageId,String callingFunction, String requestFlag, String workStationNo) throws IOException, InterruptedException {

		log.info(
				"Received request to search for specimen details with specimenNo: {}, facilityId: {}, applicationVersion: {}, languageId: {}",
				specimenNo, facilityId, applicationVersion, languageId);

		checkValidSpecimenNo(specimenNo);
		checkValidFields(facilityId, "Facility ID");
		checkValidFields(applicationVersion, "Application version");
		checkValidFields(languageId, "Language ID");
		if(Variables.FIRST_LEVEL_REVIEW.equals(callingFunction) || Variables.SECOND_LEVEL_REVIEW.equals(callingFunction)) {
			sectionCode=triggerService.getSectionCodeBySpecimen(helperService.parseLongSafe(specimenNo, 0L),languageId);
			return getFlSpecimenDetails(specimenNo,facilityId,applicationVersion,userId,sectionCode,languageId, requestFlag, workStationNo);
		} else {
			return getResultEntrySpecimenDetails(specimenNo,facilityId,applicationVersion,userId,languageId, requestFlag, workStationNo);
		}
	}

	Map<String, Object> getResultEntrySpecimenDetails(String specimenNo, String facilityId,
                                                      String applicationVersion, String userId, String languageId, String requestFlag, String workStationNo) throws IOException, InterruptedException {

        Map<String, Object> specimenDetailsMap = getSpecimenDetails(facilityId, specimenNo, applicationVersion,
                languageId);
        String performSite = specimenDetailsMap.get("performSiteCode") != null ? specimenDetailsMap.get("performSiteCode").toString() : null;
        String workGroupCode = specimenDetailsMap.get("workGroupCode") != null ? specimenDetailsMap.get("workGroupCode").toString() : null;
        Map<String, Object> preQueryResult = triggerService.preQuery(facilityId, userId,performSite, languageId, specimenNo, workGroupCode, requestFlag, workStationNo);
        Map<String, Object> postQueryResult = triggerService.postQuery(facilityId, userId, performSite, languageId,
                specimenNo, workStationNo);
        specimenDetailsMap.putAll(preQueryResult);
        specimenDetailsMap.putAll(postQueryResult);
		specimenDetailsMap.put("alert", checkAlertMessage(specimenNo, languageId));

        String sectionCode = preQueryResult.get("sectionCode") != null ? String.valueOf(preQueryResult.get("sectionCode")) : null;
        Map<String, Object> printDraftFlag = syUserLangVwRepository.findResultAndPrintDraft(facilityId, userId,
                sectionCode);
        specimenDetailsMap.put("printDraftFlag",
                printDraftFlag != null && printDraftFlag.get("PRINT_DRAFT_REPORT_YN") != null
                        ? String.valueOf(printDraftFlag.get("PRINT_DRAFT_REPORT_YN"))
                        : "N");
		String patientId = helperService.safeCastObjectToString(specimenDetailsMap.get("patientId"));
		String patientMarkerStatus = resultEntrySpecimenScan.checkPatientMarkersExist(patientId);
		specimenDetailsMap.put("enablePatientMarkers", !Variables.N.equals(patientMarkerStatus));
        return specimenDetailsMap;
	}

	private Map<String,Object> getFlSpecimenDetails(String specimenNo, String facilityId,
													String applicationVersion, String userId,String sectionCode, String languageId, String requestFlag, String workStationNo) throws IOException, InterruptedException {

		Map<String,Object> result = new HashMap<>();
		FlPreQueryDto flPreQueryDto = FlPreQueryDto.builder()
							.specimenNo(Long.parseLong(specimenNo))
							.facilityId(facilityId)
							.sectionCode(sectionCode)
							.appVersion(applicationVersion)
							.userId(userId)
							.languageId(languageId)
				            .workStationNo(workStationNo)
							.build();
		firstLevelReviewTriggerService.preQuery(flPreQueryDto,result, requestFlag);
		firstLevelReviewTriggerService.postQuery(flPreQueryDto,result);
		return  result;
	}

	void checkValidSpecimenNo(String specimenNo) {
		if (specimenNo == null) {
			log.warn("Invalid specimenNo received: {}", specimenNo);
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					"Invalid specimen number. It cannot be a null or blank");
		}

		if (!specimenNo.matches("\\d{10}")) {
			log.warn("Invalid specimenNo received: {}", specimenNo);
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					"Specimen number must contain exactly 10 digits.");
		}

		if (!specimenNo.matches("\\d+")) {
			log.warn("Specimen number contains non-numeric characters: {}", specimenNo);
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					"Specimen number must only contain numeric characters.");
		}
	}

	private void checkValidFields (String value, String name) {
		if (!org.springframework.util.StringUtils.hasText(value)) {
			log.warn("Invalid {} received: {}", name, value);
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					name.concat(" cannot be null or blank."));
		}
	}

	@Override
	public String getUnitNumber(String specimenNo, String facilityId) throws IOException, InterruptedException {
		Optional<String> unitNumberOpt = resultEntryRepository.getUnitNo(specimenNo, facilityId);
		return unitNumberOpt.isPresent() ? unitNumberOpt.get() : null;

	}

	/**
	 * Fetches the modification count for a specimen.
	 */
	public int checkModificationIndicator(String specimenNo, String facilityId) {
		int modificationCount = rlResultTextForTestRepository.getModificationCount(specimenNo, facilityId);
		log.info("Modification count for specimenNo: {}, facilityId: {} => {}", specimenNo, facilityId,
				modificationCount);
		return modificationCount;
	}

	@Override
	public List<Map<String, String>> getPreviousSpecimenDates(String patientId, String specimenNo, String facilityId,
			String sectionCode, LocalDateTime specimenRegisteredDate) throws IOException, InterruptedException {

		String getPreviousDateForPatientUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
				.pathSegment("api", "registration", "past-dates", patientId, specimenNo, sectionCode)
				.queryParam("specimenRegisteredDate", specimenRegisteredDate).toUriString();
		HttpResponse<String> getPreviousDateForPatientResponse = apiService
				.makeApiCallForGet(getPreviousDateForPatientUrl);
		return objectMapper.readValue(
				getPreviousDateForPatientResponse.body(), new TypeReference<>() {}
		);
	}

	/**
	 * Retrieves and displays previous test results for a given specimen.
	 *
	 * <p>
	 * procedure used DISP_PREV_RESULT
	 * It collects prior test result values (numeric result, prefix, and high/low indicator)
	 * for each test associated with a given specimen number and returns them in a structured list format.
	 * </p>
	 *
	 * @param specimenNo the unique identifier of the specimen
	 * @return a list of maps, each containing:
	 *         <ul>
	 *             <li>testCode: the test code associated with the previous result</li>
	 *             <li>prevNumericResult: the numeric value of the previous result</li>
	 *             <li>prevNumericPrefix: any prefix associated with the numeric result</li>
	 *             <li>highLowInd: indicator if the result is high or low</li>
	 *         </ul>
	 * @throws IOException if there's an error in API communication
	 * @throws InterruptedException if the thread is interrupted during execution
	 *
	 * @see #getSpecimenDetails(String)
	 * @see #getTestResultDetails(String, String, String)
	 */
	@Override
	public List<Map<String, Object>> displayPrevResult(String specimenNo) throws IOException, InterruptedException {
		validateInputParams(new Object[][] { { "Specimen number", specimenNo } });
		Map<String, String> specimenDetailsMap = getSpecimenDetails(specimenNo);
		String patientId = specimenDetailsMap.get("patientId");
		String facilityId = specimenDetailsMap.get("facilityId");
		List<Map<String, Object>> displayPrevResultMap = new ArrayList<>();
		String displayPrevResultUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "display-previous-result", specimenNo, facilityId).toUriString();
		HttpResponse<String> displayPrevResultResponse = apiService.makeApiCallForGet(displayPrevResultUrl);
		List<Map<String, Object>> displayPrevResultList = objectMapper.readValue(displayPrevResultResponse.body(),
				new TypeReference<>() {
				});
		List<Map<String, Object>> testResultDetails = getTestResultDetails(specimenNo, patientId, facilityId);
		Set<String> testResultTestCodes = testResultDetails.stream().map(
				testResult -> objectMapper.convertValue(testResult.get("id"), new TypeReference<Map<String, String>>() {
				})).map(value2 -> value2.get("testCode")).collect(Collectors.toSet());
		for (Map<String, Object> previousResult : displayPrevResultList) {
			String mTestCode = objectMapper
					.convertValue(previousResult.get("id"), new TypeReference<Map<String, String>>() {
					}).get("testCode");
			Map<String, Object> previousTestCodeValues = new HashMap<>();
			if (testResultTestCodes.contains(mTestCode)) {
				testResultDetails.stream().filter(testResult -> mTestCode.equals(
						objectMapper.convertValue(testResult.get("id"), new TypeReference<Map<String, String>>() {
						}).get("testCode"))).forEach(testResult -> {
							Map<String, Object> testCodeValues = new HashMap<>();
							testCodeValues.put("prevNumericResult", testResult.get("numericResult"));
							testCodeValues.put("prevNumericPrefix", testResult.get("numericPrefix"));
							testCodeValues.put("highLowInd", testResult.get("highLowInd"));
							previousTestCodeValues.put(mTestCode, testCodeValues);
							displayPrevResultMap.add(previousTestCodeValues);
						});
			}
		}
		return displayPrevResultMap;
	}

	private List<Map<String, Object>> getTestResultDetails(String specimenNo, String patientId, String facilityId)
			throws IOException, InterruptedException {
		String testResultDetailsUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "test-result", specimenNo, patientId, facilityId).toUriString();
		HttpResponse<String> testResultDetailsResponse = apiService.makeApiCallForGet(testResultDetailsUrl);
		return objectMapper.readValue(testResultDetailsResponse.body(), new TypeReference<>() {
		});
	}

	@SneakyThrows
	public boolean validateSpecimenNumber(String specimenNumber, String facilityId, String sectionCode,
			String languageId, String userId) {

		String locationAccessType = getLocationAccessType(facilityId, sectionCode, userId);

		List<Map<String, Object>> allSpecimenDetails = preQueryListOfSpecimenResult(facilityId, sectionCode, languageId,
				"", "", "", locationAccessType, "", Pageable.unpaged(), null,  "false",null);

		List<String> allSpecimenNumbers = allSpecimenDetails.stream()
				.map(specimen -> specimen.get("specimenNo").toString()).collect(Collectors.toList());

		if (!allSpecimenNumbers.contains(specimenNumber)) {
			log.error("Specimen number {} not found!", specimenNumber);
			throw new ResourceNotFoundException(ErrorCodes.ERROR_RL1078,
					ErrorCodes.ERROR_RL1078 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1078, languageId));
		}
		return true;
	}

	@Override
	public GraphPastNumericResultDTO getGraphPastNumericResult(String patientId, String episodeType, String testCode,
			String sex, String age, String sectionCode, String languageId, String facilityId)
			throws InterruptedException, IOException {
		Map<String, Object> patientDetails = getPastNumericResultsFormInit(patientId, episodeType, testCode,
				sectionCode, languageId, facilityId);

		String patientName = patientDetails.getOrDefault("shortName", "").toString();
		String testCodeDescription = patientDetails.getOrDefault("testCodeDescription", "").toString();
		String testUnitDescription = patientDetails.getOrDefault("testUnitsDesc", "").toString();

		String graphPastNumericUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "graphPastNumericResult").queryParam("testCode", testCode)
				.queryParam("sex", sex).queryParam("age", age).queryParam("languageId", languageId).toUriString();

		log.info("Calling TestBase service at URL: {}", graphPastNumericUrl);
		HttpResponse<String> numericResult = apiService.makeApiCallForGet(graphPastNumericUrl);

		log.debug("API Response Status: {}", numericResult.statusCode());
		log.debug("API Response Body: {}", numericResult.body());

		if (numericResult.statusCode() != 200) {
			log.error("Failed to get graph past numeric result, Status Code: {}", numericResult.statusCode());
			throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), numericResult.body());
		}

		Map<String, Object> graphPastNumericResultMap = objectMapper.readValue(numericResult.body(),
				new TypeReference<>() {
				});
		log.debug("Graph Past Numeric Result: {}", graphPastNumericResultMap);

		return mapToGraphPastNumericResultDTO(patientId, patientName, testCode, testCodeDescription,
				testUnitDescription, graphPastNumericResultMap);
	}

	private GraphPastNumericResultDTO mapToGraphPastNumericResultDTO(String patientId, String patientName,
			String testCode, String testCodeDescription, String testUnitDescription, Map<String, Object> resultMap) {
		GraphPastNumericResultDTO graphPastNumericResultDTO = new GraphPastNumericResultDTO();

		graphPastNumericResultDTO.setPatientId(patientId);
		graphPastNumericResultDTO.setPatientName(patientName);
		graphPastNumericResultDTO.setTestCode(testCode);
		graphPastNumericResultDTO.setTestCodeDescription(testCodeDescription);
		graphPastNumericResultDTO.setTestUnitDescription(testUnitDescription);

		graphPastNumericResultDTO.setReportingTestRangeLow(
				resultMap.get("reportingLow") != null ? resultMap.get("reportingLow").toString() : "");
		graphPastNumericResultDTO.setReportingTestRangeHigh(
				resultMap.get("reportingHigh") != null ? resultMap.get("reportingHigh").toString() : "");
		graphPastNumericResultDTO.setCurrentApplicationTestRangeLow(
				resultMap.get("lowValue") != null ? resultMap.get("lowValue").toString() : "");
		graphPastNumericResultDTO.setCurrentApplicationTestRangeHigh(
				resultMap.get("highValue") != null ? resultMap.get("highValue").toString() : "");
		return graphPastNumericResultDTO;
	}

	//NEW_FORM_INIT
	@Override
	public Map<String, Object> getPastNumericResultsFormInit(String patientId, String episodeType, String testCode,
			String sectionCode, String languageId, String facilityId) throws IOException, InterruptedException {

		String testUnits = null;
		String testUnitsDesc = null;
		Map<String, Object> pastNumericResults = new HashMap<>();
		if (episodeType.equalsIgnoreCase(INPATIENT)) {
			episodeType = EpisodeType.I.name();
		} else if (episodeType.equalsIgnoreCase(OUTPATIENT)) {
			episodeType = EpisodeType.O.name();
		} else if (episodeType.equalsIgnoreCase(EXTERNAL)) {
			episodeType = EpisodeType.R.name();
		}
		pastNumericResults.put("testCode", testCode);
		Map<String, Object> patientDetails = getPatientDetails(patientId, episodeType, languageId);
		pastNumericResults.put("patientId", patientId);
		pastNumericResults.put("shortName", patientDetails.get("shortName"));
		pastNumericResults.put("sex", patientDetails.get("sex"));
		pastNumericResults.put("actualDobYn", patientDetails.get("actualDobYn"));
		pastNumericResults.put("dateOfBirth", patientDetails.get("dateOfBirth"));

		Map<String, Object> testCodeDetails = getTestCodeDesc(testCode, sectionCode, languageId);
		if (testCodeDetails != null) {
			pastNumericResults.put("testCodeDescription", testCodeDetails.get("longDesc"));
			pastNumericResults.put("testUnits", testCodeDetails.get("testUnits"));
			testUnits = testCodeDetails.get("testUnits") != null ? testCodeDetails.get("testUnits").toString() : null;
			testUnitsDesc = getTestUnitsDesc(testUnits, languageId);
			pastNumericResults.put("testUnitsDesc", testUnitsDesc);
		}
		String facilityIdDesc = getFacilityIdDesc(facilityId);
		pastNumericResults.put("facilityIdDesc", facilityIdDesc);

		String rlTestResultUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "list-of-pastNumericResults").queryParam("patientId", patientId)
				.queryParam("testCode", testCode).toUriString();
		HttpResponse<String> rlTestResultResponse = apiService.makeApiCallForGet(rlTestResultUrl);
		if (rlTestResultResponse.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(rlTestResultResponse.body());
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		List<Map<String, Object>> listOfPastNumericResults = objectMapper.readValue(rlTestResultResponse.body(),
				new TypeReference<>() {
				});
		for (Map<String, Object> result : listOfPastNumericResults) {
			result.put("facilityIdDesc", facilityIdDesc);
			String dateTimeStr = helperService.safeCastObjectToString(result.get("specRegdDateTime"));
			if (dateTimeStr != null && !dateTimeStr.isEmpty()) {
				try {
					LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, PAST_NUMERIC_OUTPUT_FORMATTER);
					String formattedDate = dateTime.format(PAST_NUMERIC_INPUT_FORMATTER);
					result.put("specRegdDateTime", formattedDate);
				} catch (DateTimeParseException e) {
					log.warn("Failed to parse date '{}': {}", dateTimeStr, e.getMessage());
					result.put("specRegdDateTime", dateTimeStr);
				}
			}
		}
		pastNumericResults.put("listOfPastNumericResults", listOfPastNumericResults);
		return pastNumericResults;
	}

	String getFacilityIdDesc(String facilityId) throws IOException, InterruptedException {
		String facilityNameUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
				.pathSegment("api", "facility", "facility-name", facilityId).toUriString();
		HttpResponse<String> rlTestResultResponse = apiService.makeApiCallForGet(facilityNameUrl);
		if (rlTestResultResponse.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(rlTestResultResponse.body());
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		return rlTestResultResponse.body();
	}

	// FETCH_IN_OUT_PATIENT_DTL and FETCH_REFERRAL_PATIENT_DTL
    Map<String, Object> getPatientDetails(String patientId, String episodeType, String languageId) {
		List<Object[]> patientDetailsList = null;

		// Fetch patient details based on episodeType
		if (EpisodeType.O.name().equals(episodeType) || EpisodeType.I.name().equals(episodeType)
				|| EpisodeType.H.name().equals(episodeType)) {
			patientDetailsList = resultEntryRepository.fetchInOutPatientDetails(patientId, languageId);
			if (patientDetailsList == null || patientDetailsList.isEmpty()) {
				throw new ResourceNotFoundException(ErrorCodes.ERROR_RL3079, "No data found for patient ID");
			}
			if (patientDetailsList.size() > 1) {
				throw new ResourceNotFoundException(ErrorCodes.ERROR_RL3080, "Too many rows found for patient ID");
			}
		} else if (EpisodeType.R.name().equals(episodeType)) {
			patientDetailsList = resultEntryRepository.fetchReferralPatientDetails(patientId);
			if (patientDetailsList == null || patientDetailsList.isEmpty()) {
				throw new ResourceNotFoundException(ErrorCodes.ERROR_RL3084, "No data found for patient ID");
			}
			if (patientDetailsList.size() > 1) {
				throw new ResourceNotFoundException(ErrorCodes.ERROR_RL3080, "Too many rows found for patient ID");
			}
		}
		Object[] patientDetails = patientDetailsList.get(0);

		Map<String, Object> patientDetailsMap = new HashMap<>();
		patientDetailsMap.put("shortName", patientDetails[0]);
		patientDetailsMap.put("sex", patientDetails[1]);
		patientDetailsMap.put("actualDobYn", patientDetails[2]);
		patientDetailsMap.put("dateOfBirth", patientDetails[3]);

		return patientDetailsMap;
	}

	// GET_TEST_CODE_DESC
	@Override
	public Map<String, Object> getTestCodeDesc(String testCode, String sectionCode, String languageId) {
		List<Object[]> testCodeDesc = resultEntryRepository.fetchTestCodeDescription(testCode, sectionCode, languageId);

		return testCodeDesc.stream().findFirst().map(row -> {
			Map<String, Object> testCodeDetails = new HashMap<>();
			if (row.length > 0)
				testCodeDetails.put("longDesc", row[0] != null ? row[0].toString() : "");
			if (row.length > 1)
				testCodeDetails.put("testUnits", row[1] != null ? row[1].toString() : "");
			return testCodeDetails;
		}).orElseGet(HashMap::new);
	}

	// GET_TEST_UNITS_DESC
    String getTestUnitsDesc(String testUnits, String languageId) {
		String testUnitsDesc = resultEntryRepository.fetchTestUnitsDescription(testUnits, languageId);
		if (testUnitsDesc == null) {
			testUnitsDesc = testUnits;
		}
		return testUnitsDesc;
	}

	/**
	 * Retrieves the previous test results for a given patient and specimen.
	 *
	 * @param patientId     The ID of the patient.
	 * @param specimenNo    The specimen number.
	 * @param facilityId    The facility ID.
	 * @param languageId    The language ID.
	 * @param sortDirection Sorting direction (ASC/DESC).
	 * @return List of {@link PreviousResultDTO} containing test results.
	 * @throws IOException          If there is an error reading the API response.
	 * @throws InterruptedException If the API call is interrupted.
	 */
	public List<Map<String, Object>> getPreviousResult(String patientId, String specimenNo, String facilityId, String languageId,
			String sortDirection) throws IOException, InterruptedException {
		log.debug("Validating query parameters...");
		validateQueryParams(patientId, "Patient Id");
		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(facilityId, "Facility Id");
		validateQueryParams(languageId, "Language Id");
		validateQueryParams(sortDirection, "Sort Direction");

		log.debug("Fetching ordering facility name...");
		String orderingFacilityName = getOrderedFacilityName(facilityId, specimenNo, patientId, languageId);

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "rl-test-results", "previousTestDetails").queryParam("specimenNumber", specimenNo)
				.queryParam("patientId", patientId).queryParam("facilityId", facilityId)
				.queryParam("sortDirection", sortDirection).toUriString();

		log.debug("Calling API for previous specimen history: {}", functionYnUrl);
		HttpResponse<String> response = apiService.makeApiCallForGet(functionYnUrl);

		log.debug("API Response - Status: {}, Body: {}", response.statusCode(), response.body());

		if (response.statusCode() != 200) {
			log.error("Failed to fetch previous results: HTTP Status {}", response.statusCode());
			throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.value() + "",
					"Failed to fetch previous test results");
		}

		// Parse response body into a List of Maps
		List<Map<String, Object>> responseList = objectMapper.readValue(response.body(), new TypeReference<>() {
		});

		log.debug("Parsing API response...");
		List<Map<String, Object>> formattedResults = new ArrayList<>();

		for (Map<String, Object> responseMap : responseList) {
			Map<String, Object> testResult = new HashMap<>();
			String testCode = getStringValue(responseMap, "testCode");
			String sectionCode = getStringValue(responseMap, "sectionCode");
			String groupTestCode = getStringValue(responseMap, "groupTestCode");
			String groupTestYn = rlRequestDetailRepository.isGroupTestEnabled(groupTestCode, specimenNo);
			boolean isGroupTestEnabled = "Y".equalsIgnoreCase(groupTestYn);
			testResult.put("groupTestCode", isGroupTestEnabled ? groupTestCode : null);
			testResult.put("testCode", getStringValue(responseMap, "testCode"));
			testResult.put("numPrefix", getStringValue(responseMap, "numericPrefix"));
			testResult.put("numResult", getStringValue(responseMap, "numericResult"));
			testResult.put("commentResult", getStringValue(responseMap, "resultComment"));
			testResult.put("commentResultDescription", getStringValue(responseMap,"commentResultDescription"));
			testResult.put("failedInT", getStringValue(responseMap, "techStatus"));
			testResult.put("failedInD", getStringValue(responseMap, "deltaStatus"));
			testResult.put("failedInQ", getStringValue(responseMap, "qualityStatus"));
			testResult.put("failedInC", getStringValue(responseMap, "commentStatus"));
			testResult.put("failedInS", getStringValue(responseMap, "resultStatus"));
			testResult.put("pathStatus", getStringValue(responseMap, "pathStatus"));
			testResult.put("commentResultCode", getStringValue(responseMap, "commentResultCode"));
			testResult.put("facilityName", orderingFacilityName);
			testResult.put("isCommentEnable", getStringValue(responseMap, "isCommentEnable"));
			String editorTextualResultYn = rlSectionCtlRepository.getEditorTextualResultYn(sectionCode, facilityId);
			Map<String, Object> previousResultStatus = checkIsTextEnable(patientId, specimenNo, facilityId, groupTestCode, testCode, "Y".equals(editorTextualResultYn));
			testResult.put("isTextEnable", previousResultStatus.get("textStat"));
			formattedResults.add(testResult);
		}

		log.debug("Successfully fetched {} previous test results.", formattedResults.size());
		return formattedResults;
	}

	/**
	 * Retrieves the ordered facility name.
	 *
	 * @param facilityId The facility ID.
	 * @param specimenNo The specimen number.
	 * @param patientId  The patient ID.
	 * @param languageId The language ID.
	 * @return The name of the ordering facility.
	 */
    String getOrderedFacilityName(String facilityId, String specimenNo, String patientId, String languageId) {
		log.debug("Finding ordered facility ID...");
		resultEntryRepository.findOrderedFacilityId(patientId, specimenNo, facilityId);

		log.debug("Fetching facility name for ID: {} and Language: {}", facilityId, languageId);
		String orderingFacility = accEntityLangRepository.findAccEntityNameByFacilityIdAndLanguageId(facilityId,
				languageId);

		if (orderingFacility == null || orderingFacility.isBlank()) {
			log.error("Ordering facility name not found for facilityId: {}", facilityId);
			throw new BusinessException(ErrorCodes.ERROR_RL7125,
					ErrorCodes.ERROR_RL7125 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7125, languageId));
		}

		log.debug("Ordering facility name retrieved: {}", orderingFacility);
		return orderingFacility;
	}

	/**
	 * Helper method to get a string value from a map safely.
	 *
	 * @param map The map containing the data.
	 * @param key The key to retrieve the value for.
	 * @return The string value or null if not present.
	 */
	private String getStringValue(Map<String, Object> map, String key) {
		return map.get(key) != null ? map.get(key).toString() : null;
	}

	@Override
	public List<ResultTextCodeDTO> getTextCodeForPreviousResult(String specimenNo, String patientId, String operatingFacilityId, String groupTestCode, String testCode,String userId, String languageId, String wsNo) {

		TestCode testCodeDetails = getDetailsByTestCode(testCode);
		if (wsNo == null || wsNo.isEmpty()) {
			wsNo = CommonVariables.DEFAULT_WS_NO;
		}
		List<ResultTextCodeDTO> textListForCode = new ArrayList<>();
		Long specimenNoAsLong = helperService.parseLongSafe(specimenNo, null);
		Long count = rlResultTextRepository.countTestsByPatientSpecimenAndFacility(specimenNoAsLong, patientId,
				operatingFacilityId, groupTestCode, testCode);
		if (count > 0) {
			List<RlResultText> textDetailList = rlResultTextRepository.getTextDetail(specimenNoAsLong, patientId,
					operatingFacilityId, groupTestCode, testCode);

			List<String> textCodes = textDetailList.stream()
					.map(RlResultText::getResultTextCode)
					.collect(Collectors.toList());

			// New: Fetch SHORT_DESC (description) for all resultTextCodes in one go
			Map<String, String> textShortDescriptionAndCodeMap = resultTextCodeLangViewRepository.getDescriptionsByCodes(textCodes)
					.stream()
					.filter(row -> row != null && row.length > 1 && row[0] != null && row[1] != null)
					.collect(Collectors.toMap(
							row -> row[0].toString(),
							row -> row[1].toString(),
							(v1, v2) -> v1
					));

			textListForCode = textDetailList.stream().map(textDetail -> {
				ResultTextCodeDTO resultTextCode = new ResultTextCodeDTO();
				String code = textDetail.getResultTextCode();
				resultTextCode.setText(textDetail.getResultText());
				resultTextCode.setCode(textDetail.getResultTextCode());
				resultTextCode.setDescription(textShortDescriptionAndCodeMap.getOrDefault(code, code));
				resultTextCode.setDiagnosis(textDetail.getDiagnosisYn());
				resultTextCode.setCancerRegister(textDetail.getCancerRegisterYn());
				resultTextCode.setHideTextYn(textDetail.getHideTextYn());
				return resultTextCode;
			}).collect(Collectors.toList());
		}
		return textListForCode;
	}

	/**
	 * Retrieves the previous test results for a given patient and specimen.
	 *
	 * @param patientId     The ID of the patient.
	 * @param specimenNo    The specimen number.
	 * @param facilityId    The facility ID.
	 * @param languageId    The language ID.
	 * @param sortDirection Sorting direction (ASC/DESC).
	 * @return List of {@link PreviousResultDTO} containing test results.
	 * @throws IOException          If there is an error reading the API response.
	 * @throws InterruptedException If the API call is interrupted.
	 */
	public Map<String, Object> getPreviousResultComments(String patientId, String specimenNo, String facilityId,
			String languageId, String sortDirection, String testCode) throws IOException, InterruptedException {
		log.debug("Validating query parameters...");

		validateQueryParams(patientId, "Patient Id");
		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(facilityId, "Facility Id");
		validateQueryParams(languageId, "Language Id");
		if(sortDirection != null && !sortDirection.isEmpty()) {
			validateQueryParams(sortDirection, "Sort Direction");
		}else{
			sortDirection = "asc";
		}

		log.debug("Fetching ordering facility name...");

		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "rl-test-results", "testCode", "previous-comments")
				.queryParam("specimenNumber", specimenNo).queryParam("patientId", patientId)
				.queryParam("facilityId", facilityId).queryParam("sortDirection", sortDirection)
				.queryParam("testCode", testCode).toUriString();

		log.debug("Calling API for previous specimen history: {}", functionYnUrl);
		HttpResponse<String> response = apiService.makeApiCallForGet(functionYnUrl);

		log.debug("API Response - Status: {}, Body: {}", response.statusCode(), response.body());

		if (response.statusCode() != 200) {
			log.error("Failed to fetch previous results: HTTP Status {}", response.statusCode());
			throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.value() + "",
					"Failed to fetch previous test results");
		}

		Map<String, Object> responseMap = objectMapper.readValue(response.body(), new TypeReference<>() {});
		log.debug("Parsing API response...");
		List<Map<String, Object>> responseMapList = objectMapper.convertValue(responseMap.get("value"), new TypeReference<>() {});
		List<Map<String, String>> valueList = new ArrayList<>();
		addEntry(responseMapList, "resultCommentCode2", "resultCommentDesc2", valueList,testCode);
		addEntry(responseMapList, "resultCommentCode3", "resultCommentDesc3", valueList,testCode);
		addEntry(responseMapList, "resultCommentCode4", "resultCommentDesc4", valueList, testCode);
		Map<String, Object> finalResult = new HashMap<>();
		finalResult.put("value", valueList);
		log.debug("Successfully fetched previous test result comments.");
		return finalResult;
	}

	private  void addEntry(List<Map<String, Object>> testResultsList, String codeKey, String descKey, List<Map<String, String>> valueList,String testCode) {
		for(Map<String, Object> testResults : testResultsList){
			if (testResults.get(codeKey) != null && testResults.get(descKey) != null) {
				Map<String, String> entry = new HashMap<>();
				String commentCode = helperService.safeCastObjectToString(testResults.get(codeKey));
				String desc = helperService.safeCastObjectToString(testResults.get(descKey));
				entry.put("code", commentCode);
				entry.put("description", desc);
				entry.put("notifyYn",investigationDetailService.resultCommentCriticalCheck(testCode,commentCode));
				valueList.add(entry);
			}
		}
	}

	Map<String, Object> getCompletedNumResultValues(String specimenNo, String testCode)
			throws IOException, InterruptedException {
		Map<String, Object> completedNumResultMap = new HashMap<>();
		List<Map<String, Object>> displayPrevResult = displayPrevResult(specimenNo);
		displayPrevResult.stream().filter(displayResult -> displayResult.get(testCode) != null)
				.map(displayResult -> objectMapper.convertValue(displayResult.get(testCode),
						new TypeReference<Map<String, String>>() {
						}))
				.forEach(completedNum -> {
					completedNumResultMap.put("highLowInd", completedNum.get("highLowInd"));
					completedNumResultMap.put("completedNumericResult", completedNum.get("prevNumericResult"));
					completedNumResultMap.put("completedNumericPrefix", completedNum.get("prevNumericPrefix"));
				});
		return completedNumResultMap;
	}

	@Override
	public List<Map<String, Object>> getAllUsersMarker(String facility, String languageId)
			throws IOException, InterruptedException {

		List<Map<String, Object>> uppercaseResult = rlOutstWorkGroupLangVwRepository.getListOfUserMarker(facility,
				languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	public Map<String, Object> getModificationReasonCodeDetails(String languageId, String searchKey) {
		List<ModificationReasonDetailsDTO> reasonDetails = null;
		Map<String, Object> finalResult = new HashMap<>();
		String uppercaseSearchKey;
		if (StringUtils.isNotBlank(searchKey)) {
			String uppercaseSearchKeyValidate = searchKey.toUpperCase();
			 uppercaseSearchKey = "%" + searchKey.toUpperCase() + "%";
			reasonDetails = rlReasonCodeLangVWRepository.searchModificationDetails(
					languageId,
					uppercaseSearchKey);
			if(reasonDetails==null || reasonDetails.isEmpty()){
				validateRemarkCode(uppercaseSearchKeyValidate, languageId);
			}


		} else {
			reasonDetails = rlReasonCodeLangVWRepository.getModificationDetails(languageId);
		}
		finalResult.put("value", reasonDetails);
		return finalResult;
	}

	@Override
	public List<Map<String, Object>> getListOfNotifyByUser(String facilityId, String languageId) {
		List<Map<String, Object>> uppercaseResult = syUserLangVwRepository.findNotifyByUser(facilityId, languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	@Override
	public List<Map<String, Object>> getListOfNotifyToUser(String languageId) {
		List<Map<String, Object>> uppercaseResult = smApplUserLangVwRepository.findNotifyToUser(languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	@Override
	public List<Map<String, Object>> getListOfNotifyTextCodes(String sectionCode, String languageId) {
		List<Map<String, Object>> uppercaseResult = rlResultNotifyCodeLangVwRepository.notifyTextCode(sectionCode,
				languageId);
		return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
	}

	public String getCurrentDateForNotify(String locale, String dateFormat) {
		log.info("Entering into getCurrentDate() Method with parameters: locale={}, dateFormat={}", locale, dateFormat);
		dateFormat = ObjectUtils.isEmpty(dateFormat) ? DEFAULT_DATE_FORMAT : dateFormat;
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
		log.debug("Exiting getCurrentDate() with formattedDate: {}", formattedDate);
		return formattedDate;
	}

	@Override
	public NotifyDTO getNotifyData(String locale, String dateFormat, String userId) {
		String currentDate = getCurrentDateForNotify(locale, dateFormat);
		log.info("Returning current date {} and userId {}", currentDate, userId);
		return new NotifyDTO(currentDate, userId);
	}

	public List<NotifyRecord> getNotifyRecords(String specimenNo, String locale, String dateFormat, String userId, String sectionCode) {
		log.info("Fetching notify records for specimenNo: {}", specimenNo);

		List<RLNotifyDetails> notifyEntities = rlNotifyDetailsRepository.findBySpecimenNoOrdered(specimenNo);

		if (notifyEntities != null && !notifyEntities.isEmpty()) {
			return notifyEntities.stream()
					.map(entity -> {
						String shortDesc = null;

						// Fetch shortDesc if notifyCode is not null
						if (entity.getNotifyCode() != null) {
							shortDesc = rlNotifyDetailsRepository.findShortDescBySectionCodeAndNotifyCode(
									sectionCode, entity.getNotifyCode());
						}

						return new NotifyRecord(
								entity.getNotifyBy(),
								entity.getNotifyTo(),
								shortDesc,
								entity.getNotifyCode(),
								entity.getNotifyText(),
								entity.getNotifyDateTime() != null
										? entity.getNotifyDateTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
										: null,
								sectionCode
						);
					})
					.collect(Collectors.toList());
		}

		// No records found — return default single NotifyRecord
		dateFormat = ObjectUtils.isEmpty(dateFormat) ? DEFAULT_DATE_FORMAT : dateFormat;
		String currentDateTimeStr = getCurrentDateForNotify(locale, dateFormat);
		LocalDateTime currentDateTime = LocalDateTime.parse(currentDateTimeStr, DateTimeFormatter.ofPattern(dateFormat));

		NotifyRecord defaultRecord = new NotifyRecord();
		defaultRecord.setUserId(userId);
		defaultRecord.setNotifyDateTime(currentDateTime);
		defaultRecord.setSectionCode(sectionCode);

		return List.of(defaultRecord);
	}

	static DateValidationResult appValidateDate(String pDate, String pLanguageId, String pDateFormat) {
		log.info("Entering appValidateDate() with pDate={}, pLanguageId={}, pDateFormat={}", pDate, pLanguageId,
				pDateFormat);
		String changedDate = null;
		String error = null;

		try {
			if ("th".equalsIgnoreCase(pLanguageId)) {
				DateTimeFormatter thaiFormatter = new DateTimeFormatterBuilder().appendPattern(pDateFormat)
						.toFormatter(Locale.forLanguageTag("th-TH")).withChronology(ThaiBuddhistChronology.INSTANCE);
				ThaiBuddhistDate thaiDate = ThaiBuddhistDate.from(thaiFormatter.parse(pDate));
				changedDate = thaiFormatter.format(thaiDate);
			} else {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pDateFormat, Locale.ENGLISH);
				LocalDateTime dateTime = LocalDateTime.parse(pDate, formatter);
				changedDate = formatter.format(dateTime);
			}
		} catch (Exception ex) {
			error = ex.getMessage();
			log.error("Error in appValidateDate: {}", error);
		}
		log.info("Exiting appValidateDate() with changedDate={} and error={}", changedDate, error);
		return new DateValidationResult(changedDate, error);
	}

	//Procedure Name : CHECK_DUP_NOTIFY
	public NotifyResult checkDupNotify(List<NotifyRecord> notifyRecords, String languageId, String dateTimeFormat) {
		String dupFound = "N";
		String notifyTo = null;
		String notifyBy = null;
		LocalDateTime notifyDate = null;
		String dateNull = "N";
		String dateGrt = "N";
		String notifyNull = "N";
		dateTimeFormat = ObjectUtils.isEmpty(dateTimeFormat) ? "dd/MM/yyyy HH:mm" : dateTimeFormat;

		for (int i = 0; i < notifyRecords.size(); i++) {
			NotifyRecord currentRecord = notifyRecords.get(i);

			if (currentRecord.getNotifyDateTime() == null) {
				dateNull = "Y";
				break;
			}

			String notifyDateTimeStr = currentRecord.getNotifyDateTime()
					.format(DateTimeFormatter.ofPattern(dateTimeFormat));
			DateValidationResult validationResult = appValidateDate(notifyDateTimeStr, languageId, dateTimeFormat);

			if (validationResult.getError() != null) {
				log.error("Date validation failed: {}", validationResult.getError());
				dateNull = "Y";
				break;
			}

			LocalDateTime gregorianDateTime;
			gregorianDateTime = currentRecord.getNotifyDateTime();
			if (gregorianDateTime == null) {
				log.error("NotifyDateTime is null for the current record.");
				dateNull = "Y";
				break;
			}

			if (gregorianDateTime.isAfter(LocalDateTime.now())) {
				dateGrt = "Y";
				break;
			}

			if (currentRecord.getNotifyText() == null || currentRecord.getNotifyText().trim().isEmpty()) {
				notifyNull = "Y";
				break;
			}

			for (int j = 0; j < notifyRecords.size(); j++) {
				if (i != j) {
					NotifyRecord otherRecord = notifyRecords.get(j);
					if (currentRecord.getUserId().equals(otherRecord.getUserId()) &&
							currentRecord.getApplUserId().equalsIgnoreCase(otherRecord.getApplUserId()) &&
							currentRecord.getNotifyDateTime().toLocalDate().equals(
									otherRecord.getNotifyDateTime().toLocalDate())) {
						LocalDate currentDate = currentRecord.getNotifyDateTime().toLocalDate();
						LocalDate otherDate = otherRecord.getNotifyDateTime().toLocalDate();
						if (currentDate.equals(otherDate)) {
							dupFound = "Y";
						}
						notifyTo = currentRecord.getUserId();
						notifyBy = currentRecord.getApplUserId();
						notifyDate = gregorianDateTime;
						break;
					}
				}
			}


			if (dupFound.equals("Y") || dateNull.equals("Y") || dateGrt.equals("Y") || notifyNull.equals("Y")) {
				break;
			}
		}

		return new NotifyResult(dupFound, notifyTo, notifyBy, notifyDate, dateNull, dateGrt, notifyNull);
	}

	/**
	 * Validates a list of NotifyRecord entries by performing the following:
	 * <ul>
	 *     <li>Extracts and logs relevant data from each record</li>
	 *     <li>Calls error handling services to fetch error messages based on user and notification info</li>
	 *     <li>Logs the resolved error messages for each NotifyRecord</li>
	 * </ul>
	 *
	 * @param request       List of {@link NotifyRecord} objects containing notification details
	 * @param languageId    Language identifier used for fetching localized error messages
	 * @param facilityId    Identifier for the facility associated with the notification
	 * @param dateTimeFormat Format used to display or log the notification date and time (optional; defaults may apply)
	 */
	public void validateNotifyResult(List<NotifyRecord> request, String languageId, String facilityId, String dateTimeFormat) {
		for (NotifyRecord record : request) {
			String userId = record.getUserId();
			String applUserId = record.getApplUserId();
			String shortDesc = record.getShortDesc();
			String resultNotifyCode = record.getResultNotifyCode();
			String notifyText = record.getNotifyText();
			String sectionCode = record.getSectionCode();
			LocalDateTime notifyDateTime = record.getNotifyDateTime();
			log.debug("Processing NotifyRecord - userId: {}, applUserId: {}, shortDesc: {}, resultNotifyCode: {}, sectionCode: {}, notifyDateTime: {}",
					userId, applUserId, shortDesc, resultNotifyCode, sectionCode, notifyDateTime);
			String notifyTomessage = resultEntryErrorService.handleNotifyToError(userId, applUserId, facilityId, languageId);
			String notifyByMessage = resultEntryErrorService.handleNotifyByError(userId, applUserId, facilityId, languageId);
			String notifyTextMessage = resultEntryErrorService.handleNotifyCodeError(resultNotifyCode,sectionCode,languageId);
			log.debug("NotifyToMessage: {}", notifyTomessage);
			log.debug("NotifyByMessage: {}", notifyByMessage);
			log.debug("NotifyTextMessage: {}", notifyTextMessage);
		}

		NotifyResult result = checkDupNotify(request, languageId, dateTimeFormat);

		if ("Y".equals(result.getDupFound())) {
			throw new ResourceNotFoundException(ErrorCodes.ERROR_RL5123,
					ErrorCodes.ERROR_RL5123 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL5123, languageId));
		}

		if ("Y".equals(result.getDateNull())) {
			throw new ResourceNotFoundException(ErrorCodes.ERROR_RL7740,
					ErrorCodes.ERROR_RL7740 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7740, languageId));
		}

		if ("Y".equals(result.getDateGrt())) {
			throw new ResourceNotFoundException(ErrorCodes.ERROR_RL7735,
					ErrorCodes.ERROR_RL7735 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7735, languageId));
		}

		if ("Y".equals(result.getNotifyNull())) {
			throw new ResourceNotFoundException(ErrorCodes.ERROR_RL7741,
					ErrorCodes.ERROR_RL7741 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7741, languageId));
		}

		if ("Y".equals(result.getDateGrt())) {
			throw new ResourceNotFoundException(
					ErrorCodes.ERROR_RL7735,
					ErrorCodes.ERROR_RL7735 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7735, languageId)
			);
		}

		if ("N".equals(result.getDupFound()) && "N".equals(result.getDateNull()) && "N".equals(result.getDateGrt())
				&& "N".equals(result.getNotifyNull())) {
			log.info("Notify result validation successful");
		}
	}

	/**
	 * Retrieves the first-level review investigation details for a given specimen
	 * number and language ID.
	 *
	 * @param specimenNo The specimen number to fetch investigation details for.
	 * @param languageId The language ID for localization.
	 * @return A {@link InvestigationDetailsDTO} object containing
	 *         investigation details.
	 * @throws IOException          If an error occurs during API communication.
	 * @throws InterruptedException If the thread is interrupted during execution.
	 */
	@Override
	public InvestigationDetailsDTO getFirstLevelReviewInvestigationDetails(String specimenNo, String languageId,String userId, String wsNo)
			throws IOException, InterruptedException {
		validateInputParams(specimenNo, languageId);
		if(wsNo == null || wsNo.isEmpty()){
			wsNo = CommonVariables.DEFAULT_WS_NO;
		}
		Map<String, String> specimenDetails = getSpecimenDetails(specimenNo);
		LocalDateTime specimenRegisteredDate = convertToLocalDateTimeWithSeconds(specimenDetails.get("specimenRegisteredTime"));
		String sectionCode=specimenDetails.get("sectionCode");
		InvestigationDetailsDTO firstInvestigationDetailsDTO = new InvestigationDetailsDTO();
		List<InvestigationDTO> firstInvestigationList = new ArrayList<>();
		List<PreviousSpecimenDetailsDTO> previousSpecimenDetailsList = new ArrayList<>();


		List<Map<String, Object>> rlTestResultMap = fetchInvestigationDetails(specimenNo,
				specimenDetails.get("facilityId"));
		List<Map<String, String>> previousDate = getPreviousSpecimenDates(specimenDetails.get("patientId"), specimenNo, specimenDetails.get("facilityId"),
				sectionCode, specimenRegisteredDate);
		Map<String, Map<String, String>> previousResultsMap = new LinkedHashMap<>();
		String firstKey;
		String firstKeyDate;
		if (!previousDate.isEmpty()) {
			firstKey = previousDate.get(0).keySet().iterator().next();
			firstKeyDate = previousDate.get(0).get(firstKey);

			List<Map<String, Object>> displayPrevResult = displayPrevResult(firstKey);
			displayPrevResult.forEach(previousResult -> previousResult.forEach(
					(key, value) -> previousResultsMap.put(key, objectMapper.convertValue(value, new TypeReference<>() {
					}))));

			for (int i = 0; i < previousDate.size(); i++) {
				Map<String, String> dates = previousDate.get(i);
				PreviousSpecimenDetailsDTO previousDetails = new PreviousSpecimenDetailsDTO();
				String prevSpec = dates.keySet().iterator().next();
				Object prevSpecDate = dates.get(prevSpec);
				previousDetails.setPreviousSpecimen(prevSpec);
				previousDetails.setPreviousSpecimenRegisteredDate(prevSpecDate);
				previousSpecimenDetailsList.add(previousDetails);
			}
		}else {
			firstKey = null;
			firstKeyDate = null;
		}

		boolean attachImage = processTestResults(rlTestResultMap, specimenNo, specimenDetails.get("patientId"),
				specimenDetails.get("facilityId"), languageId, firstInvestigationList, previousResultsMap,sectionCode,userId,firstKey,firstKeyDate, wsNo);

		firstInvestigationDetailsDTO.setInvestigationDetailsList(firstInvestigationList);
		firstInvestigationDetailsDTO.setAttachImageYn(attachImage);
		firstInvestigationDetailsDTO.setSpecimenDetailsList(previousSpecimenDetailsList);
		firstInvestigationDetailsDTO.setEnableDisableModify(getUserDepartmentModifyResult(userId, specimenDetails.get("facilityId"), sectionCode, languageId));
		Object[] remarkResult = resultEntryRepository.findLatestRemarkBySpecimenNo(specimenNo);
		if (remarkResult != null && remarkResult.length > 0 && remarkResult[0] != null) {
			firstInvestigationDetailsDTO.setRemarkText(remarkResult[0].toString());
		} else {
			firstInvestigationDetailsDTO.setRemarkText(null);
		}
		log.debug("Total number of investigations fetched: {}", firstInvestigationList.size());
		return firstInvestigationDetailsDTO;
	}

	private void validateInputParams(String specimenNo, String languageId) {
		validateInputParams(new Object[][] { { "Specimen number", specimenNo }, { "LanguageId", languageId } });
	}

	List<Map<String, Object>> fetchInvestigationDetails(String specimenNo, String facilityId)
			throws IOException, InterruptedException {
		String url = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "investigation-details", specimenNo, facilityId).toUriString();
		log.debug("Calling API: {}", url);
		HttpResponse<String> response = apiService.makeApiCallForGet(url);
		if (response.statusCode() != HttpStatus.OK.value()) {
			log.error("API call failed: {}", response.body());
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		return objectMapper.readValue(response.body(), new TypeReference<>() {
		});
	}


	private boolean processTestResults(List<Map<String, Object>> testResults, String specimenNo, String patientId,
			String facilityId, String languageId, List<InvestigationDTO> investigationList,
			Map<String, Map<String, String>> previousResultsMap,String sectionCode,String userId,String firstKey,String firstKeyDate, String wsNo) throws IOException, InterruptedException {

		int completedTestCount = 0;
		boolean attachImageYn = false;

		Set<String> allTextKeys = new HashSet<>();
		for(Map<String, Object> result : testResults){
			String testCode = result.get("testCode")!=null?result.get("testCode").toString():null;
			String groupTestCode = result.get("groupTestCode")!=null?result.get("groupTestCode").toString():null;
			String finalKey = (groupTestCode != null && !testCode.equals(groupTestCode)) ? groupTestCode : testCode;

			allTextKeys.add(finalKey + "|" + testCode);
		}

		Map<String, List<ResultTextCodeDTO>> preFetchedTextMap = new HashMap<>();

		for (String key : allTextKeys) {
			String[] parts = key.split("\\|");

			List<ResultTextCodeDTO> dtos = getTextCodeForPreviousResult(
					specimenNo, patientId, facilityId, parts[0], parts[1], userId, languageId, wsNo
			);

			preFetchedTextMap.put(key, dtos);
		}


		for (Map<String, Object> result : testResults) {
			String testCode = result.get("testCode").toString();
			String status = result.get("status") != null ? result.get("status").toString():null;
			List<String> groupTypes = sectionDetailRepository.findGroupType(testCode, languageId, facilityId);
			String criticalValueYn=result.get("criticalValue")!=null ? result.get("criticalValue").toString() : YesOrNoValue.NO.getValue();
			String groupTestCode = result.get("groupTestCode").toString();
			boolean isTextBlockEnable = false;
			String isTextEnable =  testCodeRepository.findTextBlockIsEnableByTestCode(testCode);
			String resultCommentCode1 = result.get("resultCommentCode1") != null
					? result.get("resultCommentCode1").toString()
					: null;
			String resultCommentCode2 = result.get("resultCommentCode2") != null ? result.get("resultCommentCode2").toString() : null;
			String resultCommentCode3 = result.get("resultCommentCode3") != null ? result.get("resultCommentCode3").toString() : null;
			String resultCommentCode4 = result.get("resultCommentCode4") != null ? result.get("resultCommentCode4").toString() : null;
			String resultCommentDesc1 = result.get("resultCommentDesc1") != null ? result.get("resultCommentDesc1").toString() : null;
			String resultCommentDesc2 = result.get("resultCommentDesc2") != null ? result.get("resultCommentDesc2").toString() : null;
			String resultCommentDesc3 = result.get("resultCommentDesc3") != null ? result.get("resultCommentDesc3").toString() : null;
			String resultCommentDesc4 = result.get("resultCommentDesc4") != null ? result.get("resultCommentDesc4").toString() : null;
			PreUpdateDTO value = flGetPreUpdateDTO(result, facilityId, resultCommentCode1, patientId);
			investigationDetailService.flPreUpdate(value, sectionCode, facilityId, userId, String.valueOf(1));
			log.debug("Processing testCode: {}", testCode);

			Map<String, Object> postQueryResult = flpostQuery(specimenNo, patientId, testCode, facilityId, languageId, resultCommentCode1,status,groupTestCode);
			String configCode = postQueryResult.get("code") != null ? postQueryResult.get("code").toString() : null;
			Integer noOfDecimal = postQueryResult.get("noOfDecimals") != null ? Integer.parseInt(postQueryResult.get("noOfDecimals").toString()) : null;
			Integer significantDigit = postQueryResult.get("significantDigit") != null ? Integer.parseInt(postQueryResult.get("significantDigit").toString()) : null;
			createRecordGroupForFunctionAndDerivedTestCodes(userId, configCode, status, groupTestCode, testCode, noOfDecimal, significantDigit, resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4);
			String ndAgeRangeHighLowInd= null;
			if(Variables.Y.equals(criticalValueYn))
			{
				ndAgeRangeHighLowInd = Variables.CRITICAL_RANGE_YN_VA;
			}
			else
			{
				ndAgeRangeHighLowInd = Variables.NORMAL_VA;
			}
			if(testCode.equals(groupTestCode))
			{
				groupTestCode = null;
			}

			if(Variables.Y.equalsIgnoreCase(postQueryResult.get("textBlockEnable") != null ? postQueryResult.get("textBlockEnable").toString() : null)) {
				isTextBlockEnable = true;
			}

			String lookupKey = (groupTestCode == null ? testCode : groupTestCode) + "|" + testCode;
			List<ResultTextCodeDTO> textCodePreviousResult = preFetchedTextMap.getOrDefault(lookupKey, Collections.emptyList());
			String numericResult = helperService.safeCastObjectToString(result.get("numericResult"));
			String numericPrefix = helperService.safeCastObjectToString(result.get("numericPrefix"));
			Long resultCount = patientRbcPhenotypeRepository.countResultComments(sectionCode,testCode,languageId);
			CriticalCheckIndicatorDTO checkIndicatorDTO = CriticalCheckIndicatorDTO.builder().specimenNo(specimenNo).languageId(languageId).userId(userId).testCode(testCode).groupTestCode(groupTestCode).numericResult(numericResult).numericPrefix(numericPrefix).facilityId(facilityId).patientId(patientId).build();
			Map<String, Object> getCriticalCheckIndicator = getCriticalCheckIndicator(checkIndicatorDTO);
			String criticalCheck = getCriticalCheckIndicator.get("criticalValue") != null ? getCriticalCheckIndicator.get("criticalValue").toString() : null;
			TestCode detailsByTestCode = getDetailsByTestCode(testCode);
			String useEditorFeature = (detailsByTestCode != null && detailsByTestCode.getUseEditorFeature() != null) ? detailsByTestCode.getUseEditorFeature() : Variables.N;
			InvestigationDTO dto = new InvestigationDTO();
			dto.setTest(testCode);
			dto.setGroup(groupTestCode);
			dto.setCommentResult(resultCount > 0 ? true : false);
			dto.setIsTextEnable(isTextEnable != null ? isTextEnable : Variables.N);
			dto.setGroupCode(getStringValue(postQueryResult.get("code")));
			dto.setColorCodeForTest(getStringValue(postQueryResult.get("colorCodeForTest")));
			dto.setColorCodeForGroup(getStringValue(postQueryResult.get("colorCodeForGroupTest")));
			dto.setColorCodeForNumResult(getStringValue(postQueryResult.get("colorCodeForNumericResult")));
			dto.setColorCodeForTestReferredOut(getStringValue(postQueryResult.get("colorCodeForTestReferredOut")));
			dto.setNumericResult(result.get("numericResult")!=null? result.get("numericResult").toString():null);
			dto.setNumericPrefix(result.get("numericPrefix")!=null? result.get("numericPrefix").toString():null);
			dto.setAddWork(result.get("addWorkCount")!=null?result.get("addWorkCount").toString():null);
			dto.setHc(result.get("hideResultComments") != null ? result.get("hideResultComments").toString() : "N");
			dto.setFacility(result.get("operatingFacilityId")!=null?result.get("operatingFacilityId").toString():null);
			dto.setReleaseBy(result.get("releasedById")!=null?result.get("releasedById").toString():null);
			dto.setTextBlockEnable(isTextBlockEnable);
			dto.setAgeRangeHighLowInd(ndAgeRangeHighLowInd);
			dto.setResultCommentCode1(resultCommentCode1);
			dto.setResultCommentCode2(resultCommentCode2);
			dto.setNumericResultYn(
					postQueryResult.get("numericResultYn") != null && "Y".equals(postQueryResult.get("numericResultYn").toString())
							? Boolean.TRUE : Boolean.FALSE
			);
			dto.setUseEditorFeature(useEditorFeature);
			dto.setResultCommentCode3(resultCommentCode3);
			dto.setResultCommentCode4(resultCommentCode4);
			dto.setResultCommentDesc1(resultCommentDesc1);
			dto.setResultCommentDesc2(resultCommentDesc2);
			dto.setResultCommentDesc3(resultCommentDesc3);
			dto.setResultCommentDesc4(resultCommentDesc4);
			dto.setCriticalValue(helperService.safeCastObjectToString(result.get("criticalValue")));
			dto.setCriticalCheckIndicator(Variables.Y.equals(criticalCheck));
			dto.setHighLowInd(result.get("highLowInd")!=null?result.get("highLowInd").toString():null);
			dto.setTechStatus(result.get("techStatus")!= null
					? result.get("techStatus").toString()
					: null);
			dto.setQltyStatus(result.get("qltyStatus")!= null
					? result.get("qltyStatus").toString()
					: null);
			dto.setCmntStatus(result.get("cmntStatus")!= null
					? result.get("cmntStatus").toString()
					: null);
			dto.setDeltaStatus(result.get("deltaStatus")!= null
					? result.get("deltaStatus").toString()
					: null);
			dto.setPathStatus(result.get("pathStatus")!= null
					? result.get("pathStatus").toString()
					: null);
			dto.setRsltStatus(result.get("rsltStatus")!= null
					? result.get("rsltStatus").toString()
					: null);
			dto.setRuleStatus(result.get("ruleStatus")!= null
					? result.get("ruleStatus").toString()
					: null);
			dto.setSpecRuleStatus(result.get("specRuleStatus")!=null
					? result.get("specRuleStatus").toString()
					:null);
			dto.setStatus(status);
			dto.setResultText(textCodePreviousResult);
			if (!groupTypes.isEmpty() && groupTypes.get(0) != null) {
				dto.setGroupStatus(groupTypes.get(0));
			}
			dto.setResultCommentCriticalCheck(postQueryResult.get("resultCommentCriticalCheck") != null ? postQueryResult.get("resultCommentCriticalCheck").toString() : null);
			dto.setTestMethodCode(getStringValue(postQueryResult.get("testMethodCode")));
			completedTestCount+=isCompleted(postQueryResult);
			previousResultsMap.computeIfPresent(testCode, (key, previousResult) -> {
				dto.setPreviousSpecimen(firstKey);
				dto.setPreviousSpecimenRegistered(firstKeyDate);
				dto.setPreviousResult(previousResult.get("prevNumericResult"));
				dto.setPreviousNumeric(previousResult.get("prevNumericPrefix"));
				return previousResult;
			});
//			if (previousResultsMap.containsKey(testCode)) {
//				Map<String, String> previousResult = previousResultsMap.get(testCode);
//				dto.setPreviousSpecimen(previousResult.get("prevSpecimen"));
//				dto.setPreviousSpecimenRegistered(previousResult.get("prevSpecimenDate"));
//				dto.setPreviousResult(previousResult.get("prevNumericResult"));
//				dto.setPreviousNumeric(previousResult.get("prevNumericPrefix"));
//			}

//			if (isCompleted(postQueryResult)) {
//				Map<String, Object> completedNumResultValues = getCompletedNumResultValues(specimenNo, testCode);
//				dto.setCompletedNumericResultHighLowInd(getStringValue(completedNumResultValues.get("highLowInd")));
//				dto.setCompletedNumericPrefix(getStringValue(completedNumResultValues.get("completedNumericPrefix")));
//				dto.setCompletedNumericResult(getStringValue(completedNumResultValues.get("completedNumericResult")));
//			}
			attachImageYn = completedTestCount == testResults.size();
			investigationList.add(dto);
			log.debug("Created InvestigationDTO: {}", dto);
		}
		return attachImageYn;
	}

	int isCompleted(Map<String, Object> postQueryResult) {
		if (TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForGroupTest"))
				&& TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForTest"))) {
			return 1;
		}
		return 0;
	}

    private String getStringValue(Object value) {
        return value != null ? value.toString() : null;
    }
      //procedure : INSERT_MODIFY_REASON
    @Transactional
    @Override
    public void insertOrUpdateModifyReason(Long specimenNo, String patientId, String groupTestCode, String testCode,
                                           String remarkCode, String remarkText, String releasedBy, Date releasedDate,
                                           String numericPrefix, String numericResult, String modifyInd,
                                           String operatingFacilityId, String wsNo, String facilityId, String userId) {
		Long sequenceNUmber = resultEntryRepository.getNextModifyLogSequenceNo();
		long count = rlResultModifyReasonRepository.countBySpecimenNoAndTestCodeAndModifyLogSeqNo(specimenNo, testCode, sequenceNUmber);

		if (count == 0) {

			RlResultModifyReason entity = new RlResultModifyReason();
			entity.setOperatingFacilityId(operatingFacilityId);
			entity.setSpecimenNo(specimenNo);
			entity.setPatientId(patientId);
			entity.setGroupTestCode(groupTestCode == null ? testCode : groupTestCode);
			entity.setTestCode(testCode);
			entity.setRemarkCode(remarkCode);
			entity.setRemarkText(remarkText);
			entity.setReleasedBy(releasedBy);
			entity.setReleasedDate(LocalDateTime.now());
			entity.setAddedById(userId);
			entity.setModifiedById(userId);
			entity.setAddedDate(LocalDateTime.now());
			entity.setModifiedDate(LocalDateTime.now());
			entity.setAddedAtWsNo(wsNo);
			entity.setAddedFacilityId(facilityId);
			entity.setModifiedAtWsNo(wsNo);
			entity.setModifiedFacilityId(facilityId);
			entity.setModifyComponentsInd(modifyInd);
			entity.setNumericPrefix(numericPrefix);
			entity.setNumericResult(numericResult);
			entity.setModifyLogSeqNo(sequenceNUmber);
			rlResultModifyReasonRepository.save(entity);
		}
	}

    //procedure : GET_INTERFACE_FLAGS
    @Transactional
    @Override
	public InterfaceFlagsDTO getInterfaceFlags(String operationalModules, String facilityId) {
		InterfaceFlagsDTO flagsDTO = new InterfaceFlagsDTO();

		// Checking OR_YN
		flagsDTO.setOrYn(operationalModules.contains("OR|") ? "Y" : "N");

		// Checking BL_YN
		String blYn = rlParamForFacilityRepository.getBlYn(facilityId);
		flagsDTO.setBlYn(blYn != null ? blYn : "N");

		try {
			// Fetching values from RL_PARAM
			List<Object[]> result = rlParamRepository.getRlParamValues();
			for (Object[] row : result) {
				if (row.length >= 4) {
					flagsDTO.setLValueInd(row[0] != null ? row[0].toString() : null);
					flagsDTO.setHValueInd(row[1] != null ? row[1].toString() : null);
					flagsDTO.setVXmatchTest(row[2] != null ? row[2].toString() : null);
					BigDecimal b = (BigDecimal) row[3];
					flagsDTO.setVSpecimenLength(b.intValue());
				}
			}
		} catch (Exception e) {
			throw new RuntimeException("Error fetching RL_PARAM data", e);
		}

		return flagsDTO;
	}

    //procedure : GET_ENTITY_ID
    @Transactional
    @Override
    public AccEntityResponse getEntityDetails(String facilityId, String languageId) {
        Optional<AccEntityLanguage> entity = accEntityLangRepository.findByAccEntityIdAndLanguageId(facilityId, languageId);
        AccEntityResponse response = new AccEntityResponse();

		if (entity.isPresent()) {
			response.setStatus("Y");
			response.setEntityId(entity.get().getAccEntityId());
			response.setEntityName(entity.get().getAccEntityName());
			response.setTelNum(entity.get().getTelNum());
			response.setFaxNum(entity.get().getFaxNum());
		} else {
			response.setStatus("N");
		}

		return response;
	}

	public Map<String, Object> getSpecimenDetailsForResultEntry(Long specimenNo, String facilityId,
			String applicationVersion,String sectionCode, String languageId, String userId,String callingFunction, String requestFlag, String workStationNo) throws IOException, InterruptedException {

		String url = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "specimen-details-result").queryParam("facilityId", facilityId)
				.queryParam("specimenNo", specimenNo).queryParam("languageId", languageId)
				.queryParam("applicationVersion", applicationVersion).toUriString();

		log.debug("Generated URL for getSpecimenDetailsForResultEntry: {}", url);
		HttpResponse<String> response = apiService.makeApiCallForGet(url);
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			log.error("Failed to fetch Specimen Details. Error Code: {}, Error Message: {}",
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE), exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
			throw new ResourceNotFoundException(exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
					exceptionMessage.get(ErrorKeyWord.ERROR_CODE) + "- "+ exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
		}
		log.debug("Successfully fetched Specimen Details for specimenNumber: {}", specimenNo);
		Map<String, Object> specimenDetails = objectMapper.readValue(response.body(), Map.class);
		if (specimenDetails == null || specimenDetails.isEmpty()) {
			log.warn("No Specimen Details found for specimenNumber: {}", specimenNo);
		}
		log.debug("Returning specimenDetails: {}", specimenDetails);

		SpecimenDetailsDTO specimenDetailsDTO = new SpecimenDetailsDTO();

		Map<String, Object> specimenDetailsMap = fetchSpecimenDetailsForInvestigation(String.valueOf(specimenNo),
				facilityId, applicationVersion,userId, sectionCode,languageId,callingFunction, requestFlag, workStationNo);
		if (specimenDetailsMap != null) {
			if ((callingFunction != null) && (callingFunction.equals(Variables.FIRST_LEVEL_REVIEW)
					|| callingFunction.equals(Variables.SECOND_LEVEL_REVIEW))) {
				Object specimenDetailObj = specimenDetailsMap.get("specimenDetailsDTO");
				if (specimenDetailObj != null) {
					if (specimenDetailObj instanceof SpecimenDetailsDTO specimenDetail) {
						specimenDetailsDTO.setPerformSiteDesc(
								specimenDetail.getPerformSiteDesc() == null ? "" : specimenDetail.getPerformSiteDesc());
						specimenDetailsDTO.setCategoryCode(
								specimenDetail.getCategoryCode() == null ? "" : specimenDetail.getCategoryCode());
						specimenDetailsDTO.setCategoryNumber(
								specimenDetail.getCategoryNumber() == null ? "" : specimenDetail.getCategoryNumber());
						specimenDetailsDTO.setCategoryYear(
								specimenDetail.getCategoryYear() == null ? "" : specimenDetail.getCategoryYear());
					}
				}
			}
			else {
				String performSiteDesc = specimenDetailsMap.get("performSiteDescription") != null
						? specimenDetailsMap.get("performSiteDescription").toString()
						: null;
				String categoryCode = specimenDetailsMap.get("categoryCode") != null
						? specimenDetailsMap.get("categoryCode").toString()
						: null;
				String categoryNumber = specimenDetailsMap.get("categoryNumber") != null
						? specimenDetailsMap.get("categoryNumber").toString()
						: null;
				String categoryYear = specimenDetailsMap.get("categoryYear") != null
						? specimenDetailsMap.get("categoryYear").toString()
						: null;

				specimenDetailsDTO.setPerformSiteDesc(performSiteDesc);
				specimenDetailsDTO.setCategoryCode(categoryCode);
				specimenDetailsDTO.setCategoryNumber(categoryNumber);
				specimenDetailsDTO.setCategoryYear(categoryYear);
			}
		}
		specimenDetails.put("categoryDetails", specimenDetailsDTO);
		return specimenDetails;

	}

	// Procedure name : UPDATE_RESULT_WORKLOAD and rl_workload_stat
	@Override
	public void updateWorkloadStat(String facilityId, String testCode, Integer workCount,
			String sourceCode, String sourceType, String userId, String wsNo) {

		LocalDateTime transDate = LocalDateTime.now();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
		String transDateStr = transDate.format(formatter);

		int count = rlWorkloadStatHdrRepository.countByFacilityIdAndTransDateAndTestCode(facilityId, transDateStr,
				testCode);

		if (count == 0) {
			rlWorkloadStatHdrRepository.insertWorkloadStatHdr(facilityId, transDateStr, testCode, userId, wsNo);
		}

		rlWorkloadStatDtlRepository.insertWorkloadStatDtl(facilityId, transDateStr, testCode,
				workCount, sourceCode, sourceType, userId, wsNo);
	}

	// Procedure name : INSERT_MODIFY_REASON

	public void insertOrModifyReason(Long specimenNo, String patientId, String groupTestCode, String testCode,
			String remarkCode, String remarkText, String releasedBy, LocalDateTime releasedDate, String numericPrefix,
			String numericResult, String modifyInd, String facilityId, String wsNo, Long modifySeqNo, String userId) {

		int count = rlResultModifyReasonRepository.countBySpecimenNoAndFacilityIdAndTestCodeAndModifySeqNo(specimenNo,
				facilityId, testCode, modifySeqNo);

		if (count == 0) {

			rlResultModifyReasonRepository.insertResultModifyReason(specimenNo, patientId, groupTestCode, testCode,
					remarkCode, remarkText, releasedBy, releasedDate, numericPrefix, numericResult, modifyInd,
					facilityId, wsNo, modifySeqNo, userId);
		}
	}

	// Procedure name : CHECK_ORGANISM_RESULT_FINAL_YN

	public String checkOrganismResultFinalYn(String patientId, Long specimenNo, String facilityId, String groupTestCode,
			String testCode, String resultReleaseTypeInd) {
		String finalYn = "N";
		int count = 0;
		TestCode testDetails = getDetailsByTestCode(testCode);

		String cultureTestYn = testDetails.getCultureTest();
		cultureTestYn = Objects.requireNonNullElse(cultureTestYn, "N");

		String ndSelectedReleaseTypeInd = resultReleaseTypeInd;

		if ("Y".equals(cultureTestYn)) {
			count = rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
					patientId, specimenNo, facilityId, groupTestCode, testCode);
		}

		if (count == 0) {
			finalYn = "X";
		} else if (count > 0) {
			String releaseTypeInd = Objects.requireNonNullElse(ndSelectedReleaseTypeInd,
					Objects.requireNonNullElse(resultReleaseTypeInd, "S"));
			if (!"F".equals(releaseTypeInd)) {
				finalYn = "N";
			} else if ("F".equals(releaseTypeInd)) {
				finalYn = "Y";
			}
		}

		return finalYn;
	}

	// Procedure name : CHECK_PREVIOUS_RESULT
	@Override
	public String checkPreviousResult(String numericPrefix, String numericPrefix0, String numericResult,
			String numericResult0, String resultCommentCode1, String resultCommentCode10, String resultCommentCode2,
			String resultCommentCode20, String resultCommentCode3, String resultCommentCode30,
			String resultCommentCode4, String resultCommentCode40, String resultCommentDesc1,
			String resultCommentDesc10, String resultCommentDesc2, String resultCommentDesc20,
			String resultCommentDesc3, String resultCommentDesc30, String resultCommentDesc4,
			String resultCommentDesc40, String patientId, Long specimenNo, String facilityId, String groupTestCode,
			String testCode, String resultReleaseTypeInd) {

		String vStat = "Y";

		String pQryFromValidationYn = "N";

		String oleBlockChangedYn = null;
		String textBlockChangedYn = null;
		String snomedBlockChangedYn = null;
		String organismBlockChangedYn = null;
		String sensitivityBlockChangedYn = null;
		if ("N".equals(pQryFromValidationYn)) {
			oleBlockChangedYn = "N";
			textBlockChangedYn = "N";
			snomedBlockChangedYn = "N";
			organismBlockChangedYn = "N";
			sensitivityBlockChangedYn = "N";
		}

		String numPrefix = Objects.requireNonNullElse(numericPrefix, "+");
		String numPrefix0 = Objects.requireNonNullElse(numericPrefix0, "+");
		String numResult = Objects.requireNonNullElse(numericResult, "!!!!!");
		String numResult0 = Objects.requireNonNullElse(numericResult0, "!!!!!");
		String resCode1 = Objects.requireNonNullElse(resultCommentCode1, "!!!!");
		String resCode10 = Objects.requireNonNullElse(resultCommentCode10, "!!!!");
		String resCode2 = Objects.requireNonNullElse(resultCommentCode2, "!!!!");
		String resCode20 = Objects.requireNonNullElse(resultCommentCode20, "!!!!");
		String resCode3 = Objects.requireNonNullElse(resultCommentCode3, "!!!!");
		String resCode30 = Objects.requireNonNullElse(resultCommentCode30, "!!!!");
		String resCode4 = Objects.requireNonNullElse(resultCommentCode4, "!!!!");
		String resCode40 = Objects.requireNonNullElse(resultCommentCode40, "!!!!");
		String resDesc1 = Objects.requireNonNullElse(resultCommentDesc1, "!!!!");
		String resDesc10 = Objects.requireNonNullElse(resultCommentDesc10, "!!!!");
		String resDesc2 = Objects.requireNonNullElse(resultCommentDesc2, "!!!!");
		String resDesc20 = Objects.requireNonNullElse(resultCommentDesc20, "!!!!");
		String resDesc3 = Objects.requireNonNullElse(resultCommentDesc3, "!!!!");
		String resDesc30 = Objects.requireNonNullElse(resultCommentDesc30, "!!!!");
		String resDesc4 = Objects.requireNonNullElse(resultCommentDesc4, "!!!!");
		String resDesc40 = Objects.requireNonNullElse(resultCommentDesc40, "!!!!");

		if (numPrefix.equals(numPrefix0) && numResult.equals(numResult0) && resCode1.equals(resCode10)
				&& resCode2.equals(resCode20) && resCode3.equals(resCode30) && resCode4.equals(resCode40)
				&& resDesc1.equals(resDesc10) && resDesc2.equals(resDesc20) && resDesc3.equals(resDesc30)
				&& resDesc4.equals(resDesc40) && "N".equals(oleBlockChangedYn) && "N".equals(textBlockChangedYn)
				&& "N".equals(snomedBlockChangedYn) && "N".equals(organismBlockChangedYn)
				&& "N".equals(sensitivityBlockChangedYn)) {

			vStat = "N";
		} else {
			vStat = "Y";
		}

		if ("Y".equals(Objects.requireNonNullElse(organismBlockChangedYn, "N"))) {
			String lOrgResultFinalYn = checkOrganismResultFinalYn(patientId, specimenNo, facilityId, groupTestCode,
					testCode, resultReleaseTypeInd);
			if ("N".equals(lOrgResultFinalYn)) {
				vStat = "N";
			} else if ("Y".equals(lOrgResultFinalYn)) {
				vStat = "Y";
			}
		}

		String ndImageDate = resultEntryRepository.findMaxModifiedDate(specimenNo, testCode, facilityId).orElse("!!!");
		String ndImageDate1 = resultEntryRepository.findMaxModifiedDate(specimenNo, testCode, facilityId).orElse("!!!");

		if (!Objects.requireNonNullElse(ndImageDate1, "!!!").equals(Objects.requireNonNullElse(ndImageDate, "!!!"))) {
			if ("N".equals(vStat)) {
				vStat = "Y";
			}
		}

		return vStat;
	}

	// Procedure name: save_and_update_workload

	@Transactional
	public void saveAndUpdateWorkload(WorkloadRequestWrapperDTO workloadRequestWrapperDTO) {

		if (Objects.isNull(workloadRequestWrapperDTO)) {
			log.warn("Invalid request: workloadRequestWrapperDTO is null/empty");
			throw new IllegalArgumentException("Invalid request: workloadRequestWrapperDTO is null/empty");
		}
		if (Objects.isNull(workloadRequestWrapperDTO.getRequestList())
				|| workloadRequestWrapperDTO.getRequestList().isEmpty()) {
			log.debug("No request data to process. Exiting method.");
			return;
		}


		String patientId = workloadRequestWrapperDTO.getPatientId();
		Long specimenNo = Long.valueOf(workloadRequestWrapperDTO.getSpecimenNo());
		String facilityId = workloadRequestWrapperDTO.getFacilityId();
		String sourceCode = workloadRequestWrapperDTO.getSourceCode();
		String sourceType = workloadRequestWrapperDTO.getSourceType();
		String userId = workloadRequestWrapperDTO.getUserId();
		String wsNo = workloadRequestWrapperDTO.getWsNo() != null ? workloadRequestWrapperDTO.getWsNo()
				: DEFAULT_WORK_STATION;
		String sectionCode = workloadRequestWrapperDTO.getSectionCode();

		for (WorkloadRequestDTO request : workloadRequestWrapperDTO.getRequestList()) {
			RlTestResult testResultDetails = rlTestResultRepository.getTestResultDetails(request.getTestCode(),
					specimenNo, patientId, request.getGroupTestCode());
			if (testResultDetails == null) {
				log.warn(
						"No test result details found for testCode {} and specimenNo {}. Skipping processing for this request.",
						request.getTestCode(), workloadRequestWrapperDTO.getSpecimenNo());
				continue;
			}
			String resultReleaseTypeInd = testResultDetails.getResultReleaseTypeInd();

			String numericPrefix = Objects.requireNonNullElse(request.getNumericPrefix(), "+");
			String numericPrefix0 = Objects.requireNonNullElse(request.getNumericPrefix(), "+");
			String numericResult = Objects.requireNonNullElse(request.getNumericResult(), "!!!!!");
			String numericResult0 = Objects.requireNonNullElse(request.getNumericResult(), "!!!!!");
			String status = Objects.requireNonNullElse(testResultDetails.getStatus(), "O");

			String remarkCode = request.getRemarkCode();
			String remarkText = request.getRemarkText();
			String ndModifyResultYn = resultEntryRepository.findModifyResultYn(facilityId, userId, sectionCode);
			String ndModifyFlagYn = "N";

			Long pModifySeqNo = testResultDetails.getModifyLogSeqNo() != null ? testResultDetails.getModifyLogSeqNo()
					: null;

			if (Objects.nonNull(remarkCode) || Objects.nonNull(remarkText)) {

				if (Objects.isNull(pModifySeqNo)) {
					Long nextVal = resultEntryRepository.getNextModifyLogSequenceNo();

					pModifySeqNo = nextVal;
				}

				ndModifyFlagYn = "Y";
			}

			String resultCommentCode10 = request.getResultCommentCode1();
			String resultCommentCode20 = testResultDetails.getResultCommentCode2();
			String resultCommentCode30 = testResultDetails.getResultCommentCode3();
			String resultCommentCode40 = testResultDetails.getResultCommentCode4();
			String resultCommentDesc10 = request.getResultCommentDesc1();
			String resultCommentDesc20 = testResultDetails.getResultCommentDesc2();
			String resultCommentDesc30 = testResultDetails.getResultCommentDesc3();
			String resultCommentDesc40 = testResultDetails.getResultCommentDesc4();

			String prevResultChangedYn = checkPreviousResult(numericPrefix, numericPrefix0, numericResult,
					numericResult0, request.getResultCommentCode1(), resultCommentCode10,
					testResultDetails.getResultCommentCode2(), resultCommentCode20,
					testResultDetails.getResultCommentCode3(), resultCommentCode30,
					testResultDetails.getResultCommentCode4(), resultCommentCode40, request.getResultCommentDesc1(),
					resultCommentDesc10, testResultDetails.getResultCommentDesc2(), resultCommentDesc20,
					testResultDetails.getResultCommentDesc3(), resultCommentDesc30,
					testResultDetails.getResultCommentDesc4(), resultCommentDesc40, patientId, specimenNo, facilityId,
					request.getGroupTestCode(), request.getTestCode(), resultReleaseTypeInd);

			if (Objects.equals(prevResultChangedYn, "Y")) {
				Integer workCount = Math.toIntExact(request.getWorkCount() != null ? request.getWorkCount() : 0);
				updateWorkloadStat(facilityId, request.getTestCode(), workCount, sourceCode,
						sourceType, userId, wsNo);

				if ("Y".equals(ndModifyResultYn) && "Y".equals(ndModifyFlagYn)
						&& ("R".equals(status) || "P".equals(status))) {
					String modifyComponentsInd = null;
					String oldNumericPrefix = null;
					String oldNumericResult = null;

					if (!Objects.equals(numericPrefix, numericPrefix0)
							|| !Objects.equals(numericResult, numericResult0)) {
						modifyComponentsInd = "NM";
						oldNumericPrefix = numericPrefix0;
						oldNumericResult = numericResult0;
					}

					insertOrModifyReason(specimenNo, patientId, request.getGroupTestCode(), request.getTestCode(),
							request.getRemarkCode(), request.getRemarkText(), userId, LocalDateTime.now(),
							oldNumericPrefix, oldNumericResult, modifyComponentsInd, facilityId, wsNo, pModifySeqNo,
							userId);
				}
			}
	}
}

	// Procedure name: get_into_local

	public LocalDTO getIntoLocal(String groupTestCode, String testCode, String numericPrefix, String numericResult,
			String resultCommentCode1, String resultCommentDesc1, String resultCommentCode2, String resultCommentDesc2,
			String resultCommentCode3, String resultCommentDesc3, String resultCommentCode4, String resultCommentDesc4,
			String resultChangedYn, String selectedReleaseTypeInd) {
		LocalDTO outputDTO = new LocalDTO();

		outputDTO.setGroupTestCode(groupTestCode);
		outputDTO.setTestCode(testCode);
		outputDTO.setNumericPrefix(numericPrefix);
		outputDTO.setNumericResult(numericResult);
		outputDTO.setResultCommentCode1(resultCommentCode1);
		outputDTO.setResultCommentDesc1(resultCommentDesc1);
		outputDTO.setResultCommentCode2(resultCommentCode2);
		outputDTO.setResultCommentDesc2(resultCommentDesc2);
		outputDTO.setResultCommentCode3(resultCommentCode3);
		outputDTO.setResultCommentDesc3(resultCommentDesc3);
		outputDTO.setResultCommentCode4(resultCommentCode4);
		outputDTO.setResultCommentDesc4(resultCommentDesc4);
		outputDTO.setResultChangedYn(resultChangedYn);
		outputDTO.setSelectedReleaseTypeInd(selectedReleaseTypeInd);

		return outputDTO;
	}

	// Procedure name: put_from_local

	public LocalDTO putFromLocal(String groupTestCode, String testCode, String numericPrefix, String numericResult,
			String resultCommentCode1, String resultCommentDesc1, String resultCommentCode2, String resultCommentDesc2,
			String resultCommentCode3, String resultCommentDesc3, String resultCommentCode4, String resultCommentDesc4,
			String resultChangedYn, String selectedReleaseTypeInd) {

		LocalDTO outputDTO = new LocalDTO();
		outputDTO.setGroupTestCode(groupTestCode);
		outputDTO.setTestCode(testCode);
		outputDTO.setNumericPrefix(numericPrefix);
		outputDTO.setNumericResult(numericResult);
		outputDTO.setResultCommentCode1(resultCommentCode1);
		outputDTO.setResultCommentDesc1(resultCommentDesc1);
		outputDTO.setResultCommentCode2(resultCommentCode2);
		outputDTO.setResultCommentDesc2(resultCommentDesc2);
		outputDTO.setResultCommentCode3(resultCommentCode3);
		outputDTO.setResultCommentDesc3(resultCommentDesc3);
		outputDTO.setResultCommentCode4(resultCommentCode4);
		outputDTO.setResultCommentDesc4(resultCommentDesc4);
		outputDTO.setResultChangedYn(resultChangedYn);
		outputDTO.setSelectedReleaseTypeInd(selectedReleaseTypeInd);

		LocalDTO putlocalDTO = putMirrorDtl(outputDTO.getGroupTestCode(), outputDTO.getTestCode(),
				outputDTO.getNumericPrefix(), outputDTO.getNumericResult(), outputDTO.getResultCommentCode1(),
				outputDTO.getResultCommentDesc1(), outputDTO.getResultCommentCode2(), outputDTO.getResultCommentDesc2(),
				outputDTO.getResultCommentCode3(), outputDTO.getResultCommentDesc3(), outputDTO.getResultCommentCode4(),
				outputDTO.getResultCommentDesc4());
		return putlocalDTO;
	}

	// Procedure name: PUT_MIRROR_DTL

	public LocalDTO putMirrorDtl(String groupTestCode, String testCode, String numericPrefix, String numericResult,
			String resultCommentCode1, String resultCommentDesc1, String resultCommentCode2, String resultCommentDesc2,
			String resultCommentCode3, String resultCommentDesc3, String resultCommentCode4,
			String resultCommentDesc4) {

		LocalDTO outputDTO = new LocalDTO();

		outputDTO.setGroupTestCode(groupTestCode);
		outputDTO.setTestCode(testCode);
		outputDTO.setNumericPrefix(numericPrefix);
		outputDTO.setNumericResult(numericResult);
		outputDTO.setResultCommentCode1(resultCommentCode1);
		outputDTO.setResultCommentDesc1(resultCommentDesc1);
		outputDTO.setResultCommentCode2(resultCommentCode2);
		outputDTO.setResultCommentDesc2(resultCommentDesc2);
		outputDTO.setResultCommentCode3(resultCommentCode3);
		outputDTO.setResultCommentDesc3(resultCommentDesc3);
		outputDTO.setResultCommentCode4(resultCommentCode4);
		outputDTO.setResultCommentDesc4(resultCommentDesc4);

		return outputDTO;
	}

	// Procedure name : WHEN-BUTTON-PRESSED Trigger in Request button
	@SneakyThrows
	public Map<String, Object> requestSpecimen(WorkloadRequestWrapperDTO workloadRequestWrapperDTO,String callingFunction) {
		log.debug("Entering requestSpecimen() with workloadRequestWrapperDTO: {}", workloadRequestWrapperDTO);
		saveAndUpdateWorkload(workloadRequestWrapperDTO);
		Map<String, Object> specimenDetails = getSpecimenDetailsForResultEntry(
				Long.valueOf(workloadRequestWrapperDTO.getSpecimenNo()), workloadRequestWrapperDTO.getFacilityId(),
				workloadRequestWrapperDTO.getApplicationVersion(),workloadRequestWrapperDTO.getSectionCode(), workloadRequestWrapperDTO.getLanguageId(),workloadRequestWrapperDTO.getUserId(),callingFunction,  workloadRequestWrapperDTO.getRequestFlag(),workloadRequestWrapperDTO.getWsNo() );
		processSpecimen(workloadRequestWrapperDTO);
		return specimenDetails;
	}

	/**
	 * Updates the priority status of a specimen based on the provided workload request wrapper DTO.
	 * The status is set to "Y" if the specimen is marked as priority, otherwise "N".
	 *
	 * @param workloadRequestWrapperDTO the wrapper DTO containing the priority flag and specimen number
	 * @throws DataAccessException if there is any issue while accessing the database
	 */
	@Transactional
	public void updatePriorityStatus(WorkloadRequestWrapperDTO workloadRequestWrapperDTO) throws DataAccessException {

		String specimenNo = workloadRequestWrapperDTO.getSpecimenNo();
		String prioritySpecimen = workloadRequestWrapperDTO.isPrioritySpecimen()
				? YesOrNoValue.YES.getValue()
				: YesOrNoValue.NO.getValue();

		rlRequestHeaderRepository.updatePriorityStatus(prioritySpecimen, specimenNo);

		log.debug("Successfully updated priority status for specimenNo: {}", specimenNo);
	}

	@SneakyThrows
	public void processSpecimen(WorkloadRequestWrapperDTO workloadRequestWrapperDTO) {

		Optional<RequestHeader> requestHeader = rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNo(
				workloadRequestWrapperDTO.getSpecimenNo(), workloadRequestWrapperDTO.getFacilityId());
		if (requestHeader.get().getSpecRegdDateTime() != null) {
			String pHideDonorDetails = resultEntryRepository.findHideDonorDetailsValue();
			if ("Y".equals(pHideDonorDetails)) {
				if ("N".equals(requestHeader.get().getDonorSpecimen())) {
					List<Map<String, Object>> previousResults = displayPrevResult(
							String.valueOf(requestHeader.get().getSpecimenNo()));
					log.debug("Previous Results: " + previousResults);
				}
			} else {
				List<Map<String, Object>> previousResults = displayPrevResult(
						String.valueOf(requestHeader.get().getSpecimenNo()));
				log.debug("Previous Results: " + previousResults);
			}
		}
		for (WorkloadRequestDTO request : workloadRequestWrapperDTO.getRequestList()) {
			RlTestResult testResultDetails = rlTestResultRepository.getTestResultDetails(request.getTestCode(),
					Long.valueOf(workloadRequestWrapperDTO.getSpecimenNo()),workloadRequestWrapperDTO.getPatientId(),request.getGroupTestCode());
			if (testResultDetails == null) {
				log.warn(
						"No test result details found for testCode {} and specimenNo {}. Skipping processing for this request.",
						request.getTestCode(), workloadRequestWrapperDTO.getSpecimenNo());
				continue;
			}
			String selectedReleaseTypeInd = testResultDetails.getResultReleaseTypeInd();

			// Handling NVL logic in Java
			String numericPrefix0 = Objects.requireNonNullElse(request.getNumericPrefix(), "+");
			String numericResult0 = Objects.requireNonNullElse(request.getNumericResult(), "!!!!!");

			String resultCommentCode10 = request.getResultCommentCode1();
			String resultCommentCode20 = testResultDetails.getResultCommentCode2();
			String resultCommentCode30 = testResultDetails.getResultCommentCode3();
			String resultCommentCode40 = testResultDetails.getResultCommentCode4();
			String resultCommentDesc10 = request.getResultCommentDesc1();
			String resultCommentDesc20 = testResultDetails.getResultCommentDesc2();
			String resultCommentDesc30 = testResultDetails.getResultCommentDesc3();
			String resultCommentDesc40 = testResultDetails.getResultCommentDesc4();

			LocalDTO getlocalDTO = getIntoLocal(request.getGroupTestCode(), request.getTestCode(), numericPrefix0,
					numericResult0, resultCommentCode10, resultCommentDesc10, resultCommentCode20, resultCommentDesc20,
					resultCommentCode30, resultCommentDesc30, resultCommentCode40, resultCommentDesc40, null,
					selectedReleaseTypeInd);
			if (request.getTestCode() == getlocalDTO.getTestCode()) {
				LocalDTO putlocalDTO = putFromLocal(getlocalDTO.getGroupTestCode(), getlocalDTO.getTestCode(),
						getlocalDTO.getNumericPrefix(), getlocalDTO.getNumericResult(),
						getlocalDTO.getResultCommentCode1(), getlocalDTO.getResultCommentDesc1(),
						getlocalDTO.getResultCommentCode2(), getlocalDTO.getResultCommentDesc2(),
						getlocalDTO.getResultCommentCode3(), getlocalDTO.getResultCommentDesc3(),
						getlocalDTO.getResultCommentCode4(), getlocalDTO.getResultCommentDesc4(),
						getlocalDTO.getResultChangedYn(), getlocalDTO.getSelectedReleaseTypeInd());
			}
		}
	}

    /**
     * Validates the given specimen number and retrieves the corresponding document link.
     *
     * @param specimenNumber The specimen number to be validated.
     * @param languageId     The language identifier for localized error messages.
     * @param userId         The user ID making the request.
     * @param facilityId     The facility ID where the specimen is processed.
     * @param sectionCode    The section code related to the specimen.
     * @return The document link if validation is successful.
     * @throws IOException           If an I/O error occurs.
     * @throws InterruptedException  If the operation is interrupted.
     * @throws BusinessException     If the specimen number is invalid or not found.
     */
    public String whenValidateItemForWhoDoneIt(String specimenNumber, String languageId, String userId, String facilityId, String sectionCode)
            throws IOException, InterruptedException {

        if (specimenNumber == null || specimenNumber.trim().isEmpty()) {
            log.debug("Specimen number is null or empty");
            throw new BusinessException(ErrorCodes.ERROR_009150, ErrorCodes.ERROR_009150 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId));
        }

        searchSpecimenNumber(specimenNumber, userId, facilityId, languageId);
        String documentLink = checkConfidentialAccess(specimenNumber, facilityId, userId, sectionCode, languageId);
        return documentLink;
    }


    /**
     * Searches for the given specimen number in the repository.
     *
     * @param specimenNo  The specimen number to search.
     * @param userId      The ID of the user making the request.
     * @param facilityId  The facility ID where the specimen is processed.
     * @param languageId  The language identifier for localized error messages.
     * @throws BusinessException If the specimen number is not found or is invalid.
     */
    private void searchSpecimenNumber(String specimenNo, String userId, String facilityId, String languageId) {

        log.debug("Searching for specimen number: {}", specimenNo);

        String specimenNumber = rlRequestHeaderRepository.getSpecimenNumberForWhodoneIt(specimenNo, facilityId, userId);

        if (specimenNumber == null || specimenNumber.trim().isEmpty()) {
            log.debug("Specimen number not found for specimenNo: {}", specimenNo);
            throw new BusinessException(ErrorCodes.ERROR_RL3082,
					ErrorCodes.ERROR_RL3082 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3082, languageId));
        }

    }


    /**
     * Checks if the user has access to confidential test results for a given specimen.
     *
     * @param specimenNo  The specimen number to check.
     * @param facilityId  The facility ID where the specimen is processed.
     * @param userId      The user ID making the request.
     * @param sectionCode The section code related to the specimen.
     * @param languageId  The language identifier for localized error messages.
     * @return The URL for the document if access is granted.
     * @throws IOException          If an I/O error occurs.
     * @throws InterruptedException If the operation is interrupted.
     * @throws BusinessException    If the user does not have access to confidential tests.
     */
    private String checkConfidentialAccess(String specimenNo, String facilityId, String userId, String sectionCode, String languageId)
            throws IOException, InterruptedException {


        log.debug("Checking confidential access for specimenNo: {}", specimenNo);

        String lConfidentialYn = "N";
        String lViewConfResult = "N";
        String pSection = null;
        String url = "";
        List<Object[]> testResults = rlTestResultRepository.findBySpecimenNoAndFacilityId(specimenNo, facilityId);

        for (Object[] row : testResults) {
            String testCode = (String) row[0];

            lConfidentialYn = testCodeRepository.findConfidentialYnByTestCodeAndSectionCode(testCode, sectionCode)
                    .orElse("N");

            if ("Y".equals(lConfidentialYn)) {
                pSection = sectionCode;
                break;
            }
        }

        if ("Y".equals(lConfidentialYn)) {
            lViewConfResult = userDeptViewResultsRepository
                    .findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(pSection, facilityId, userId)
                    .orElse("N");

            if ("N".equals(lViewConfResult)) {
                log.debug("User does not have access to confidential tests for specimenNo: {}", specimenNo);
                throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "User does not have access for confidential tests");
            }
        } else {
            url = acceptProcedure(specimenNo, facilityId, userId, sectionCode, languageId);
        }
        return url;
    }

    /**
     * Calls an external API to generate a document URL for the given specimen.
     *
     * @param specimenNumber The specimen number for which the document is generated.
     * @param facilityId     The facility ID where the specimen is processed.
     * @param userName       The username of the person making the request.
     * @param sectionCode    The section code related to the specimen.
     * @param languageId     The language identifier for localized responses.
     * @return The generated document URL.
     * @throws IOException          If an I/O error occurs while calling the API.
     * @throws InterruptedException If the API call is interrupted.
     */
    private String acceptProcedure(String specimenNumber, String facilityId, String userName, String sectionCode, String languageId)
            throws IOException, InterruptedException {


        Object[] sessionData = userDeptViewResultsRepository.getSessionDetails();
        Object[] eachSessionData = (Object[]) sessionData[0];

		Map<String, Object> inputParams = new HashMap<>();
		inputParams.put("ND_OPERATING_FACILITY_ID", facilityId);
		inputParams.put("ND_SECTION_CODE", sectionCode);
		inputParams.put("ND_SPECIMEN_NO", specimenNumber);

        String generateDocumentUrl;

        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                .pathSegment("api", "documents", "generate-document")
                .queryParam("facilityId", facilityId)
                .queryParam("moduleId", MODULE_ID)
                .queryParam("reportId", REPORT_ID)
                .queryParam("userName", userName)
                .queryParam("sectionCode", sectionCode)
                .queryParam("specimenNumber", specimenNumber)
                .queryParam("languageId", languageId)
				.queryParam("destinationType", Variables.V)
				.queryParam("lNoOfCopies", 1)
				.toUriString();

		HttpResponse<String> response = apiService.makeApiCallForPost(url, inputParams);

		if (response == null || response.body() == null || response.body().trim().isEmpty()) {
			log.error("API response is empty or null for specimenNumber: {}", specimenNumber);
			throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "Failed to generate document URL.");
		}

		generateDocumentUrl = response.body();
		log.debug("Generated document URL: {}", generateDocumentUrl);

		return generateDocumentUrl;
	}

	/**
	 * Checks the previous test result for a given patient and test details.
	 *
	 * @param patientId    the unique identifier of the patient; must not be null or empty
	 * @param specimenNo   the specimen number; must not be null or empty
	 * @param facilityId   the facility identifier; must not be null or empty
	 * @param testCode     the code of the test to check; must not be null or empty
	 * @param groupTestCode the group test code; must not be null or empty
	 * @return the previous test result as a String
	 * @throws IOException          if an I/O error occurs during processing
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IllegalArgumentException if any parameter is null or empty
	 */
	@Override
	public String checkPreviousResult(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException {
		log.info("Entering checkPreviousResult with patientId={}, specimenNo={}, facilityId={}, testCode={}, groupTestCode={}",
				patientId, specimenNo, facilityId, testCode, groupTestCode);

		if (isNullOrEmpty(patientId) || isNullOrEmpty(specimenNo) || isNullOrEmpty(facilityId)) {
			log.error("Invalid parameters passed to checkPreviousResult: patientId={}, specimenNo={}, facilityId={}, testCode={}, groupTestCode={}",
					patientId, specimenNo, facilityId, testCode, groupTestCode);
			throw new IllegalArgumentException("None of the input parameters can be null or empty.");
		}

		return validationAndReflexTests.checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode);
	}

	private boolean isNullOrEmpty(String str) {
		return str == null || str.trim().isEmpty();
	}

	// Procedure name : RLORDUPD.UPDATE_ORDER_LINE_STATUS
	@Override
	public String updateOrderLineStatus(String mresultStatus, String groupTest, Long specimenNo, String facilityId,
										String orderId, String orderTypeCode, String userId, String cancelReason) {

		String ordStatusType = null;
		String ordStatusCode = null;
		String ordLineStatusType = null;
		String ordLineStatusCode = null;
		String validYn = Variables.N;
		String validLineYn = Variables.N;
		String orderCatalog = null;
		String stat = Variables.Y;
		String contOrderInd = null;
		String parentOrderId = null;

		if (Variables.O.equals(mresultStatus) || mresultStatus == null) {
			ordStatusType = NumberConstants.NUM_25;
			ordLineStatusType = NumberConstants.NUM_25;
		} else if (Variables.H.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_50;
			ordLineStatusType = NumberConstants.NUM_50;
		} else if (Variables.E.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_98;
			ordLineStatusType = NumberConstants.NUM_98;
		} else if (Variables.V.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_30;
			ordLineStatusType = NumberConstants.NUM_30;
		} else if (Variables.A.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_52;
			ordLineStatusType = NumberConstants.NUM_70;
		} else if (Variables.R.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_60;
			ordLineStatusType = NumberConstants.NUM_85;
		} else if (Variables.I.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_55;
			ordLineStatusType = NumberConstants.NUM_80;
		} else if (Variables.P.equals(mresultStatus)) {
			ordStatusType = NumberConstants.NUM_54;
			ordLineStatusType = NumberConstants.NUM_54;
		}
		
		String safeSpecimenNo = helperService.safeCastObjectToString(specimenNo);
		String shouldReleaseYn = resultReleaseService.checkShouldPrintYn(safeSpecimenNo, facilityId);

		if (!Variables.Y.equals(shouldReleaseYn)) {
			if (Variables.R.equals(mresultStatus)) {
				ordStatusType = NumberConstants.NUM_52;
				ordLineStatusType = NumberConstants.NUM_75;
			}
		} else {
			String[] checkPrintStatus = checkShouldPrintYnStatus(specimenNo, facilityId, groupTest, ordStatusType, ordLineStatusType);
			ordStatusType = checkPrintStatus[0];
			ordLineStatusType = checkPrintStatus[1];
		}

		orderCatalog = getCatalogFromTest(groupTest);

		List<Long> intervalTestSpecimenNos = rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(specimenNo,
				facilityId);

		for (Long intervalSpecimenNo : intervalTestSpecimenNos) {
			List<String> groupTestCodes = orderLineRepository.findGroupTestCode(intervalSpecimenNo, facilityId,
					groupTest, orderId, orderTypeCode, orderCatalog);

			if (!groupTestCodes.isEmpty()) {
				groupTest = groupTestCodes.get(0);
				break;
			}
		}

		String[] result1 = checkOrderStatusCode(ordStatusType);
		ordStatusCode = result1[0];
		validYn = result1[1];

		String[] result2 = checkOrderStatusCode(ordLineStatusType);
		ordLineStatusCode = result2[0];
		validLineYn = result2[1];

		if (Variables.Y.equals(validYn)) {

			if (Variables.Y.equals(validLineYn)) {

				Object[] orderLine = orderLineRepository.findOrderLineDetails(orderId, orderTypeCode, orderCatalog);



				if (orderLine != null && orderLine.length > 0 && orderLine[0] != null) {
					Object[] innerResult = (Object[]) orderLine[0];

					if (innerResult != null && innerResult.length > 0) {
						contOrderInd = innerResult[0] != null ? innerResult[0].toString() : null;
						parentOrderId = innerResult.length > 1 && innerResult[1] != null ? innerResult[1].toString() : null;
					}
				}

				orderLineRepository.updateOrderLineStatus(ordStatusCode, ordLineStatusCode, userId,
						orderId, orderTypeCode, orderCatalog);

				if (Variables.DS.equals(contOrderInd)) {
					stat = updOrderLineParentChildL(orderId, orderTypeCode, orderCatalog, contOrderInd, parentOrderId,
							cancelReason, userId);
				}

			} else {
				stat = Variables.E;
			}
		}
		return stat;
	}

	// Procedure name : RLORDUPD.CHECK_SHOULD_PRINT_YN_STATUS

	public String[] checkShouldPrintYnStatus(Long specimenNo, String facilityId, String groupTest, String orderStatusType, String ordLineStatusType) {
		String vOrdStatusType = orderStatusType;
		String vOrdLineStatusType = ordLineStatusType;
		Long lIntervalTestSpecNo = 0L;
		String lGroupTest = "";
		Long rPCount = 0L;
		Long hCount = 0L;
		Long aCount = 0L;
		Long lCount = 0L;

		List<Object[]> c1Results = rlIntervalTestSpecimensRepository
				.findIntervalTestSpecimenNoAndGroupTestCode(specimenNo, facilityId, groupTest);
		for (Object[] row : c1Results) {
			if (row == null || row.length < 2) {
				continue;
			}
			lIntervalTestSpecNo = helperService.safeCastObjectToLong(row[0], 0L);
			lGroupTest = helperService.safeCastObjectToString(row[1]);
		}

		lCount = rlIntervalTestSpecimensRepository.countIntervalTestSpecimens(lIntervalTestSpecNo, facilityId,
				groupTest);

		if (lCount > 0) {
			List<Object[]> c2Results = rlIntervalTestSpecimensRepository.findStatusAndGroupTestCode(lIntervalTestSpecNo,
					facilityId, lGroupTest);
			for (Object[] row : c2Results) {
				if (row == null || row.length == 0) continue;
				String status = helperService.safeCastObjectToString(row[0]);
				if (Variables.R.equals(status) || Variables.P.equals(status)) {
					rPCount++;
				} else if (Variables.H.equals(status)) {
					hCount++;
				} else if (Variables.A.equals(status)) {
					aCount++;
				}
			}

			if (rPCount == 0 && hCount == 0 && aCount == 0) {
				vOrdStatusType = NumberConstants.NUM_25;
				vOrdLineStatusType = NumberConstants.NUM_25;
			} else {
				// C
				if (rPCount.equals(lCount)) {
					vOrdStatusType = NumberConstants.NUM_60;
					vOrdLineStatusType = NumberConstants.NUM_85;
				} else {
					if (aCount > 0) {
						if (rPCount > 0) {
							vOrdStatusType = NumberConstants.NUM_80;
							vOrdLineStatusType = NumberConstants.NUM_80;
						} else {
							vOrdStatusType = NumberConstants.NUM_52;
							vOrdLineStatusType = NumberConstants.NUM_70;
						}
					} else {
						if (rPCount > 0 || hCount > 0) {
							vOrdStatusType = NumberConstants.NUM_80;
							vOrdLineStatusType = NumberConstants.NUM_80;
						}
					}
				}
			}
		}

		return new String[] {vOrdStatusType, vOrdLineStatusType};
	}

	// Procedure name : RLORDUPD.upd_order_line_parent_child_l

	@Transactional
	public String updOrderLineParentChildL(String orderId, String orderTypeCode, String catalogCode,
										   String contOrderInd, String parentOrderId, String cancelReason, String userId) {

		String v_ord_status_type = null;
		String v_ord_line_status_type = null;
		String v_ord_status_code = null;
		String v_ord_line_status_code = null;
		String v_valid_yn = Variables.N;
		String v_valid_line_yn = Variables.N;
		String v_stat = Variables.S;

		Object[] statusTypeAndCount = orderLineRepository.findOrderStatusTypeAndCount(parentOrderId, catalogCode);

		if (statusTypeAndCount == null || statusTypeAndCount.length == 0 || !(statusTypeAndCount[0] instanceof Object[])) {
			log.error("Insufficient data or invalid result structure for ordStatusType");
			throw new IllegalStateException("Order StatusType and Count are missing or have an invalid structure");
		}

		Object[] innerResult = (Object[]) statusTypeAndCount[0];

		if (innerResult.length < 2) {
			log.error("Inner result array has insufficient data");
			throw new IllegalStateException("Order StatusType and Count details are incomplete");
		}

		v_ord_status_type = innerResult[0] != null ? innerResult[0].toString() : null;
		int v_count = innerResult[1] != null ? ((Number) innerResult[1]).intValue() : 0;
		log.info("Fetched orderStatusType: {}, count: {}", v_ord_status_type, v_count);

		if (v_count == 0) {
			v_ord_line_status_type = NumberConstants.NUM_96;
			v_ord_status_type = NumberConstants.NUM_96;
		} else {
			switch (Objects.requireNonNull(v_ord_status_type)) {
				case NumberConstants.NUM_25:
					v_ord_line_status_type = NumberConstants.NUM_25;
					break;
				case NumberConstants.NUM_35:
					v_ord_line_status_type = NumberConstants.NUM_35;
					break;
				case NumberConstants.NUM_52:
					v_ord_line_status_type = NumberConstants.NUM_52;
					break;
				case NumberConstants.NUM_60:
					int k_count = orderLineRepository.findKCount(parentOrderId, catalogCode);
					if (v_count == k_count) {
						v_ord_line_status_type = NumberConstants.NUM_85;
						v_ord_status_type = NumberConstants.NUM_60;
					} else {
						v_ord_line_status_type = NumberConstants.NUM_55;
						v_ord_status_type = NumberConstants.NUM_55;
					}
					break;
			}
		}

		String[] result1 = checkOrderStatusCode(v_ord_status_type);
		v_ord_status_code = result1[0];
		v_valid_yn = result1[1];

		String[] result2 = checkOrderStatusCode(v_ord_line_status_type);
		v_ord_line_status_code = result2[0];
		v_valid_line_yn = result2[1];

		if (Variables.Y.equals(v_valid_yn) && Variables.Y.equals(v_valid_line_yn)) {
			String mStatus = orderLineRepository.findOrderLineStatusForUpdate(parentOrderId, orderTypeCode,
					catalogCode);

			orderLineRepository.updateOrderLineL(v_ord_status_code, v_ord_line_status_code, cancelReason, parentOrderId,
					orderTypeCode, catalogCode, userId);
		} else {
			v_stat = Variables.E;
		}
		return v_stat;
	}

	// Procedure name : RLORDUPD.GET_CATALOG_FROM_TEST

	public String getCatalogFromTest(String testCode) {

		String orderCatalogCode;
		orderCatalogCode = orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode);

		if (orderCatalogCode == null) {
			orderCatalogCode = testCode;
		}
		return orderCatalogCode;
	}

	// Procedure name : RLORDUPD.CHECK_ORDER_STATUS_CODE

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
		return new String[] {statusCode, validYn};
	}

	/**
	 * procedures: CHECK_RESULT_NULL 1st level Review
	 *
	 * @return
	 */
	@Override
	public String getCheckResultNull(InvestigationResultDTO investigationResultDTO, String patientId, String specimenNo, String facilityId,
									 String resultReleaseTypeInd, String languageId) {
		String vStat = null;
		String matSatNullYn = "Y";
		String testCode = investigationResultDTO.getTestCode();
		String groupTestCode = investigationResultDTO.getGroupCode();
//		matSatNullYn = checkStatBlockStatusNull(matSatNullYn, facilityId, languageId, testCode);
		List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(helperService.parseLongSafe(specimenNo, 0L), investigationResultDTO.getTestCode());
		matSatNullYn =	(existingTextResult == null || existingTextResult.isEmpty()) && (investigationResultDTO.getRlTextResultDTOList() == null || investigationResultDTO.getRlTextResultDTOList().isEmpty()) ? Variables.Y : Variables.N;

		if (Variables.N.equals(matSatNullYn)) {
			vStat = Variables.N;
		}
		else {
		String numericPrefix = investigationResultDTO.getNumericPrefix();
		String numericResult = investigationResultDTO.getNumericResult();
		String resultCommentCode1 = investigationResultDTO.getResultCommentCode1();
		String resultCommentCode2 = investigationResultDTO.getResultCommentCode2();
		String resultCommentCode3 = investigationResultDTO.getResultCommentCode3();
		String resultCommentCode4 = investigationResultDTO.getResultCommentCode4();
		String resultCommentDesc1 = investigationResultDTO.getResultCommentDesc1();
		String resultCommentDesc2 = investigationResultDTO.getResultCommentDesc2();
		String resultCommentDesc3 = investigationResultDTO.getResultCommentDesc3();
		String resultCommentDesc4 = investigationResultDTO.getResultCommentDesc4();
		if (StringUtils.isEmpty(numericPrefix) && StringUtils.isEmpty(numericResult)
				&& StringUtils.isEmpty(resultCommentCode1) && StringUtils.isEmpty(resultCommentCode2)
				&& StringUtils.isEmpty(resultCommentCode3) && StringUtils.isEmpty(resultCommentCode4)
				&& StringUtils.isEmpty(resultCommentDesc1) && StringUtils.isEmpty(resultCommentDesc2)
				&& StringUtils.isEmpty(resultCommentDesc3) && StringUtils.isEmpty(resultCommentDesc4)) {
			vStat = "Y";
		} else {
			vStat = "N";
		}
	}
		String lOrgResultFinalYn = checkOrganismResultFinalYnFirstLevel(patientId, Long.parseLong(specimenNo),
				facilityId, groupTestCode, testCode, resultReleaseTypeInd);
		if(Variables.N.equals(lOrgResultFinalYn)) {
			vStat = Variables.Y;
		} else if (Variables.Y.equals(lOrgResultFinalYn)) {
			vStat = Variables.N;
		}
		return vStat;
	}

	/**
	 * Procedures: CHECK_ORGANISM_RESULT_FINAL_YN 1st level Review
	 * @param patientId
	 * @param specimenNo
	 * @param facilityId
	 * @param groupTestCode
	 * @param testCode
	 * @param resultReleaseTypeInd
	 * @return
	 */

	public String checkOrganismResultFinalYnFirstLevel(String patientId, Long specimenNo, String facilityId,
			String groupTestCode, String testCode, String resultReleaseTypeInd) {
		String finalYn = "N";
		int count = 0;
		TestCode testDetails = getDetailsByTestCode(testCode);

		String cultureTestYn = testDetails.getCultureTest();
		cultureTestYn = Objects.requireNonNullElse(cultureTestYn, "N");

		String ndSelectedReleaseTypeInd = resultReleaseTypeInd;

		if ("Y".equals(cultureTestYn)) {
			count = rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(
					patientId, specimenNo, facilityId, groupTestCode, testCode);
		}

		if (count == 0) {
			finalYn = "X";
		}
		String releaseTypeInd = Objects.requireNonNullElse(ndSelectedReleaseTypeInd,
				Objects.requireNonNullElse(resultReleaseTypeInd, "F"));
		if (count > 0 && !"F".equals(releaseTypeInd)) {
			finalYn = "N";
		} else if (count > 0 && "F".equals(releaseTypeInd)) {
			finalYn = "Y";
		}
		return finalYn;
	}

	/**
	 * procedures: GET_DELTA_COMMENT 1st level review
	 */
	public Map<String, Object> getDeltaComment(String patientId, String testCode) {
		List<Object[]> result = rlDeltaPercentageRepository.findLatestModifiedDateAndPrevDeltaResult(patientId,
				testCode);
		Map<String, Object> returnRes = new HashMap<>();
		String vDeltaFound = "N";
		String vModifiedDate = null;
		for (Object[] res : result) {
			vModifiedDate = (String) res[0];
			if (StringUtils.isEmpty(vModifiedDate)) {
				vDeltaFound = "Y";
			}
		}
		returnRes.put("vDeltaFound", vDeltaFound);
		returnRes.put("vModifiedDate", vModifiedDate);
		return returnRes;
	}
	
	/**
	 * procedures: DELTA_REVIEW_ORGANISM 1st level review 
	 * Please ensure that use this function only for 1st level review
	 */
	@Override
	public Map<String, String> getDeltaReviewOrganism(String patientId, String specimenNo, String facilityId,
			String testCode, String groupTestCode,LocalDateTime specRegdDate,Object validationRequestDTO, String  workStationNo) throws DataAccessException {
		Map<String, String> deltaReviewOrganismMap = new HashMap<>();
		String vDeltaStatus = null;
		String vDetailBlkStatus = null;
		String mDeltaFoundYn = null;
		String mWithinValidityPeriodYn;
		Date mSpecDate = null;
		String vOrganismCode = null;
		String vAntibioticCode = null;
		String vSensitivityInd = null;
		ValidationRequestDTO validationRequestDTO1 = null;
		if (validationRequestDTO instanceof ValidationRequestDTO){
			validationRequestDTO1 = (ValidationRequestDTO) validationRequestDTO;
		}
		List<DeltaReviewOrganism> byCriteria = resultOrganismDetailRepository.findByCriteria(patientId, specimenNo,
				facilityId, groupTestCode, testCode);
		for (DeltaReviewOrganism value : byCriteria) {
			vOrganismCode = value.getOrganismCode();
			vAntibioticCode = value.getAntibioticCode();
			vSensitivityInd = value.getSensitivityInd();
			Map<String, Object> deltaOrganism = getDeltaOrganism(patientId, specimenNo, value.getTestCode(),
					vAntibioticCode);
			vOrganismCode = deltaOrganism.get("organismCode").toString();
			vSensitivityInd = deltaOrganism.get("sensitivityInd").toString();
			mDeltaFoundYn = deltaOrganism.get("deltaFoundYn").toString();
			mSpecDate = (Date) deltaOrganism.get("modifiedDate");
			if (YesOrNoValue.YES.getValue().equals(mDeltaFoundYn)) {
				Function<LocalDateTime, Date> localDateTimeToDate = ldt -> Date
						.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
				updateDeltaDetailsOrg(patientId, specimenNo,
						localDateTimeToDate.apply(specRegdDate),
						value.getOrganismCode(), value.getAntibioticCode(), value.getSensitivityInd(),validationRequestDTO1.getUserId(),
						validationRequestDTO1.getFacilityId(), testCode, workStationNo);
			} else {
				insertDeltaDetailsOrg(patientId, testCode, value.getOrganismCode(), value.getAntibioticCode(),
						value.getSensitivityInd(), validationRequestDTO);
			}
		}
		deltaReviewOrganismMap.put("vDeltaStatus", vDeltaStatus);
		deltaReviewOrganismMap.put("vDetailBlkStatus", vDetailBlkStatus);
		return deltaReviewOrganismMap;
	}
	//INSERT_DELTA_DETAILS_ORG
	@Override
    public void insertDeltaDetailsOrg(String patientId, String testCode, String organismCode, String antibioticCode, String sensitivityInd, Object validationRequest){
        Function<LocalDateTime, Date> localDateTimeToDate = ldt -> Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        ValidationRequestDTO validationRequestDTO=(ValidationRequestDTO) validationRequest;
        RlDeltaOrganism rlDeltaOrganism = new RlDeltaOrganism();
        rlDeltaOrganism.setPatientId(patientId);
        rlDeltaOrganism.setTestCode(testCode);
        rlDeltaOrganism.setOrganismCode(organismCode);
        rlDeltaOrganism.setAntibioticCode(antibioticCode);
        rlDeltaOrganism.setSensitivityInd(sensitivityInd);
        rlDeltaOrganism.setSpecimenDate(localDateTimeToDate.apply(validationRequestDTO.getSpecimenRegisteredDate()));
        rlDeltaOrganism.setAddedById(validationRequestDTO.getUserId());
        rlDeltaOrganism.setModifiedById(validationRequestDTO.getPatientId());
        rlDeltaOrganism.setAddedDate(new Date());
        rlDeltaOrganism.setModifiedDate(new Date());
        rlDeltaOrganism.setAddedAtWsNo(validationRequestDTO.getWsNo());
        rlDeltaOrganism.setModifiedAtWsNo(validationRequestDTO.getWsNo());
        rlDeltaOrganism.setAddedFacilityId(validationRequestDTO.getFacilityId());
        rlDeltaOrganism.setModifiedFacilityId(validationRequestDTO.getFacilityId());
        rlDeltaOrganismRepository.save(rlDeltaOrganism);
    }
	
	//GET_DELTA_ORGANISM
	@Override
	public Map<String, Object> getDeltaOrganism(String patientId, String specimenNo, String testCode,
			String antibioticCode) {
		String deltaFoundYn = YesOrNoValue.NO.getValue();
		String organismCode = null;
		Date modifiedDate = null;
		String sensitivityInd = null;
		Object[] latestModifiedDateAndSensitivityInd = rlDeltaOrganismRepository
				.findLatestModifiedDateAndSensitivityInd(patientId, testCode, antibioticCode);
		if (latestModifiedDateAndSensitivityInd.length > 0) {
			modifiedDate = latestModifiedDateAndSensitivityInd.length > 0 ? (Date)latestModifiedDateAndSensitivityInd[0] : null;
			sensitivityInd = latestModifiedDateAndSensitivityInd.length > 0 ? latestModifiedDateAndSensitivityInd[1].toString() : null;
			deltaFoundYn = YesOrNoValue.YES.getValue();
		}
		Map<String, Object> getDeltaOrganismMap = new HashMap<>();
		getDeltaOrganismMap.put("deltaFoundYn", deltaFoundYn);
		getDeltaOrganismMap.put("organismCode", organismCode);
		getDeltaOrganismMap.put("modifiedDate", modifiedDate);
		getDeltaOrganismMap.put("sensitivityInd", sensitivityInd);
		return getDeltaOrganismMap;
	}
	//UPDATE_DELTA_DETAILS_ORG
	@Override
    public void updateDeltaDetailsOrg(String patientId, String specimenNo, Date specimenRegistered, String organismCode, String antibioticCode, String sensitivityInd,
									  String userId, String facilityId, String testCode, String workStationNo){
        rlDeltaOrganismRepository.updateOrganismRecord(
                sensitivityInd,
                specimenRegistered,
				userId,
                new Date(),
                workStationNo,
				facilityId,
                patientId,
				testCode,
                organismCode,
                antibioticCode
        );
    }
	
	/**
	 * procedure : POST_QUERY FOR TEXTBLK 1ST LEVEL REVIEW 
	 * 
	 */
	@Override
	public Map<String, String> postQueryTextBlock(String resultTextCode, String testCode, String languageId,
			String userMarkerCode, String facilityId) {
		Map<String, String> result = new HashMap<>();
		String getShortDesc = null;
		List<String> getVstatAndDesc = null;
		if (null != resultTextCode) {
			getShortDesc = resultTextCodeLangViewRepository.getShortDescByResultTextCode(testCode, resultTextCode,
					languageId);
		}
		if (null != userMarkerCode) {
			getVstatAndDesc = getUserMarkerDesc(userMarkerCode, facilityId, languageId);
		}
		result.put("ShortDesc", getShortDesc);
		if (null != getVstatAndDesc && getVstatAndDesc.size()>1) {
			result.put(VSTAT, getVstatAndDesc.get(0));
			result.put("VShortDesc", getVstatAndDesc.get(1));
		}
		return result;
	}

	/**
	 * procedure: GET_USER_MARKER_DESC FOR TEXTBLK 1ST LEVEL REVIEW
	 * @param userMarkerCode
	 * @param facilityId
	 * @return
	 */
	private List<String> getUserMarkerDesc(String userMarkerCode, String facilityId, String languageId) {
		String vStat = "Y";
		List<String> res = new ArrayList<>();
		Map<String, Object> getShortDesc = resultTextCodeLangViewRepository.getShortDescAndStatus(userMarkerCode,
				languageId, facilityId);
		String status = (String) getShortDesc.get(STATUS);
		String vDesc = (String) getShortDesc.get("SHORT_DESC");
		if (null != status) {
			vStat = "N";
		}
		res.add(vStat);
		res.add(vDesc);
		return res;
	}
	
	/**
	 * procedure: POST_QUERY FOR ORGSMBLK 1ST LEVEL REVIEW
	 */
	@Override
	public String postQueryForOgsmBlock(String organismCode, String anatomySiteCode,
			String languageId) {
		Map<String, String> mp = new HashMap<>();
		String antiBioticGroupCode = null;
		if (null != organismCode) {
			mp = getOrganismDesc(languageId, organismCode);
		}
		antiBioticGroupCode = mp.get(ANTIBIOTIC_GROUP_CODE);
		if (null != antiBioticGroupCode) {
			mp = getAntiBioDesc(antiBioticGroupCode, languageId);
		}
		if (null != anatomySiteCode) {
			mp = getAnatomySiteDesc(anatomySiteCode, languageId);
		}
		return mp.get(VSTAT);
	}
	/**
	 * procedure: GET_ORGANISM_DESC 1ST LEVEL REVIEW
	 */
	private Map<String, String> getOrganismDesc(String languageId, String organismCode) {
		Map<String, String> ans = new HashMap<>();
		List<Object[]> result = ruleOrganismDtlRepository.findOrganismDesc(organismCode, languageId);
		for (Object[] res : result) {
			String longDesc = (String) res[0];
			String antibioticGroupCode = (String) res[1];
			String vStat = (String) res[2];
			ans.put(LONG_DESC, longDesc);
			ans.put(ANTIBIOTIC_GROUP_CODE, antibioticGroupCode);
			if (StringUtils.isBlank(vStat)) {
				vStat = "N";
			}
			ans.put(STATUS, vStat);
		}
		return ans;
	}
	/**
	 * procedure: GET_ANTIBIO_DESC 1st LEVEL REVIEW
	 */
	
	private Map<String, String> getAntiBioDesc(String antiBioticGroupCode, String languageId) {
		Map<String, String> ans = new HashMap<>();
		List<Object[]> result = ruleOrganismDtlRepository.findAntiBioticDec(antiBioticGroupCode, languageId);
		for (Object[] res : result) {
			String longDesc = (String) res[0];
			String vStat = (String) res[1];
			ans.put(LONG_DESC, longDesc);
			if (StringUtils.isBlank(vStat)) {
				vStat = "N";
			}
			ans.put(STATUS, vStat);
		}
		return ans;
	}

	/**
	 * procedure: GET_ANATOMY_SITE_DESC 1ST LEVEL REVIEW
	 */
	private Map<String, String> getAnatomySiteDesc(String anatomySiteCode, String languageId) {
		Map<String, String> ans = new HashMap<>();
		List<Object[]> result = ruleOrganismDtlRepository.findAnatomySiteDesc(anatomySiteCode, languageId);
		for (Object[] res : result) {
			String longDesc = (String) res[0];
			String vStat = (String) res[1];
			ans.put(LONG_DESC, longDesc);
			if (StringUtils.isBlank(vStat)) {
				vStat = "N";
			}
			ans.put(STATUS, vStat);
		}
		return ans;
	}
	/**
	 * procedure: POST_QUERY FOR SNOMDBLK 1ST LEVEL REVIEW
	 */
	@Override
	public String postQuerySnomdBlock(String snomdCode, String snomedCode2, String userMarkerCode,
			String userMarkerCode2, String facilityId, String languageId) {
		String vStat = null;
		if (null != snomdCode) {
			vStat = getNewSnomedDesc(snomdCode, languageId);
		}
		if (null != snomedCode2) {
			vStat = getNewSnomedDesc(snomedCode2, languageId);
		}
		if (null != userMarkerCode) {
			List<String> userMarker = getUserMarkerDesc(userMarkerCode, facilityId, languageId);
			vStat = userMarker.get(0);
		}
		if (null != userMarkerCode2) {
			List<String> userMarker = getUserMarkerDesc(userMarkerCode2, facilityId, languageId);
			vStat = userMarker.get(0);
		}
		return vStat;
	}

	/**
	 * procedure: get_new_snomed_desc FOR SNOMDBLK 1ST LEVEL REVIEW
	 */
	private String getNewSnomedDesc(String snomdCode, String languageId) {
		String vStat = "Y";
		List<Object[]> result = ruleOrganismDtlRepository.findSnomdDescAndUserMarkerCode(snomdCode, languageId);
		if (null == result) {
			vStat = "N";
		}
		if (null != result && result.isEmpty()) {
			vStat = "N";
		}
		return vStat;
	}

	// Procedure name : WHEN-VALIDATE-ITEM-NUMERIC-PREFIX

	public void validateNumericPrefix(String numericPrefix, String testCode, String languageId) throws IOException, InterruptedException{
		numericPrefix = numericPrefix == null || numericPrefix.equals("null") || numericPrefix.isEmpty() ? "+"
				: numericPrefix;
		Map<String, Object> getTestCodeDetails = getTestCodeDesc(testCode);
		String numericResultYn = (String) getTestCodeDetails.get("numericResult");
		if ("Y".equals(numericResultYn)) {
			validateNumericPrefix(numericPrefix, languageId);
		}

	}

	void validateNumericPrefix(String numericPrefix, String languageId) {
		if (numericPrefix != null && !isValidNumericPrefix(numericPrefix)) {
			throw new BusinessException(
					ErrorCodes.ERROR_RL1070,
					ErrorCodes.ERROR_RL1070 + "- " +
							getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1070, languageId)
			);
		}
	}

	boolean isValidNumericPrefix(String prefix) {
		return
				prefix == null || prefix.isBlank() ||
				prefix.equals("+") ||
				prefix.equals("-") ||
				prefix.equals(">") ||
				prefix.equals("<");
	}

	// Procedure name : GET_RESULT_COMMENT_DESC

	public Map<String, String> getResultCommentDescription(String testCode, String commentCode,
														   String sectionCode, String languageId) {
		Map<String, String> response = new HashMap<>();

		try {

			Map<String, Object> result = allowableCommentCodeRepository.findResultCommentDescription(
					testCode, commentCode, sectionCode, languageId);

			if (result != null && !result.isEmpty()) {
				response.put("resultDesc", helperService.safeCastObjectToString(result.get("comment")));
				response.put("status", helperService.safeCastObjectToString(result.get("status")));
			} else {
				response.put("status", "N");
			}

		} catch(EmptyResultDataAccessException e){
			response.put("status", "N");
		} catch (Exception e) {
			log.error("Error occurred in getResultCommentDesc", e);
			throw new BusinessException(ErrorCodes.ERROR_SY0127,
					ErrorCodes.ERROR_SY0127 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
		}

		return response;
	}


	// Procedure name : WHEN-VALIDATE-ITEM-RESULT-COMMENT-CODE

	public void validateResultComment(String testCode, String resultCommentCode, String sectionCode, String languageId, List<String> selectedComments) {
		if (resultCommentCode  != null) {
			Map<String, String> resultMap = getResultCommentDescription(testCode, resultCommentCode, sectionCode, languageId);

			String status = resultMap.get("status");
			if ("N".equals(status)) {
				throw new BusinessException(ErrorCodes.ERROR_RL1013,
						ErrorCodes.ERROR_RL1013 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1013, languageId));
			} else if ("S".equals(status)) {
				throw new BusinessException(ErrorCodes.ERROR_RL1014,
						ErrorCodes.ERROR_RL1014 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1014, languageId));
			}
			if(helperService.checkForDuplicatesInList(selectedComments)) {
				throw new BusinessException(ErrorCodes.ERROR_RL3091, ErrorCodes.ERROR_RL3091 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3091, languageId));
			}
		}

	}

	// Procedure name : GET_MODIFY_REASON_DESC

	public Map<String, String> getModifyReasonDescription(String remarkCode, String languageId) {
		Map<String, String> response = new HashMap<>();

		try {
			Map<String, Object> result = rlReasonCodeLangVWRepository.findModifyReasonDescription(
					remarkCode, languageId);

			if (result != null && !result.isEmpty()) {
				response.put("remarkText", result.get("remarkText") != null ? result.get("remarkText").toString() : null);
				response.put("status", result.get("status") != null ? result.get("status").toString() : null);
			} else {
				response.put("status", "N");
			}

		} catch(EmptyResultDataAccessException e){
			response.put("status", "N");
		} catch (Exception e) {
			throw new BusinessException(ErrorCodes.ERROR_SY0127,
					ErrorCodes.ERROR_SY0127 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
		}

		return response;
	}

	// Procedure name : WHEN-VALIDATE-ITEM-REMARK-CODE

	public void validateRemarkCode(String remarkCode, String languageId) {
		if (remarkCode != null && !remarkCode.isEmpty()) {
			Map<String, String> result = getModifyReasonDescription(remarkCode, languageId);
			String status = result.get("status");

			if ("N".equals(status)) {
				throw new BusinessException(ErrorCodes.ERROR_RL7149,
						ErrorCodes.ERROR_RL7149 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7149, languageId));
			} else if ("S".equals(status)) {
				throw new BusinessException(ErrorCodes.ERROR_RL7150,
						ErrorCodes.ERROR_RL7150 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7150, languageId));
			}
		}
	}


	/**
	 * Validates the user's work group status for a specific section in a facility.
	 *
	 * PROCEDURE NAME : When-validate_Item -> CNTRLBLK -> ND_WORKGROUP_CODE (RLKUPSPC)
	 * <p>
	 * This method checks if the given {@code workGrpCode} is valid for the user
	 * in the provided facility and section. If the status returned from the repository
	 * is "N" (Not Found) or "S" (Suspended), a {@link BusinessException} is thrown
	 * with an appropriate error message and HTTP 404 status code.
	 * </p>
	 *
	 * @param facilityId  the ID of the operating facility
	 * @param userId      the ID of the user whose work group is being validated
	 * @param sectionCode the section code under which the work group is categorized
	 * @param workGrpCode the code of the work group to validate
	 * @param languageId  the preferred language ID used to fetch error messages
	 * @throws BusinessException if the work group is not found ("N") or is suspended ("S")
	 */
	@Override
	public void whenValidateControlBlk(String facilityId, String userId, String sectionCode,
									   String workGrpCode, String languageId) throws IOException, InterruptedException {
		String status = null;
		if (!workGrpCode.isBlank()) {
			if (containsSpecialCharacters(workGrpCode)) {
				log.error("Invalid characters in workGroupCode: {}", workGrpCode);
				throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
						ErrorCodes.ERROR_RL3177 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3177, languageId));
			}
			status = resultEntrySpecimenScan.getWorkGroupDesc(facilityId, sectionCode, workGrpCode, userId,
					languageId);
			if (Variables.N.equals(status)) {
				throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
						ErrorCodes.ERROR_RL3177 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3177, languageId));
			} else if (Variables.S.equals(status)) {
				throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()),
						ErrorCodes.ERROR_RL3176 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3176, languageId));
			}
		}
	}
	

    AlertBoxDTO checkAlertMessage(String specimenNo, String languageId) {
		Optional<String> statusBySpecimenNo = rlRequestHeaderRepository.findStatusBySpecimenNo(specimenNo);
		if(statusBySpecimenNo.isPresent()) {
			String getStatus = statusBySpecimenNo.get();
			if(Arrays.asList("R", "P").contains(getStatus)){
				String errorMessageByErrorCode = ErrorCodes.ERROR_RL1115 + ": " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1115, languageId);
				return new AlertBoxDTO("true", errorMessageByErrorCode, 1);
			}
		}
		return null;
	}

	@Override
	public Map<String, Object> searchResultBySpecimenNo(String facilityId, String userId, String performSiteCode,
			String languageId, String specimenNo, String workGroupCode, String callingFunction,  String applicationVersion, String workStationNo) throws IOException, InterruptedException {
    
		if (specimenNo != null) {
			try {
				Long.parseLong(specimenNo);
			        // OK — use specVal from here on
			    }
			    catch (NumberFormatException nfe) {
			        // either not a number or out of long’s range
			        throw new BusinessException(
			            HttpStatus.NOT_FOUND.toString(),
			            ErrorCodes.ERROR_RL1078 + " - " +
			            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId)
			        );
			    }
			if (!specimenNo.matches("\\d+")) {
				throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL1078 + "- " +
						smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
			}
		}		
		checkSpecimenNo(specimenNo, languageId);

		AlertBoxDTO checkAlertMessage = checkAlertMessage(specimenNo, languageId);
		Map<String, Object> result = new HashMap<>();

		if(Variables.FIRST_LEVEL_REVIEW.equals(callingFunction)){
			String existsFlag = rlTechnicianReviewRepository.findReviewExistsFlag(helperService.parseLongSafe(specimenNo, null), facilityId);
			if(Variables.N.equals(existsFlag)){
				throw new BusinessException(
						HttpStatus.NOT_FOUND.toString(),
								"No records found for this specimen");

			}
		}

		if(Variables.SECOND_LEVEL_REVIEW.equals(callingFunction)){
			String existsFlag = specimenScanService.getSpecimenInNormalRev(helperService.parseLongSafe(specimenNo, null), facilityId);
			if(Variables.N.equals(existsFlag)){
				throw new BusinessException(
						HttpStatus.NOT_FOUND.toString(),
						"No records found for this specimen");

			}
		}



		if(Variables.FIRST_LEVEL_REVIEW.equals(callingFunction) ||Variables.SECOND_LEVEL_REVIEW.equals(callingFunction)) {
			String sectionCode = triggerService.getSectionCodeBySpecimen(helperService.parseLongSafe(specimenNo, 0L),languageId);
			return getFLReviewSpecimenDetails(specimenNo,facilityId,applicationVersion,userId,sectionCode,languageId, null,workStationNo);
		}
		Map<String, Object> preQueryResult = triggerService.preQuery(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, null,workStationNo);

		result.putAll(preQueryResult);
		result.put("alert", checkAlertMessage);
		return result;
	}

	private Map<String, Object> getFLReviewSpecimenDetails(String specimenNo, String facilityId,
			String applicationVersion, String userId, String sectionCode, String languageId, String requestFlag,String workStationNo)
			throws IOException, InterruptedException {

		Map<String, Object> result = new HashMap<>();
		FlPreQueryDto flPreQueryDto = FlPreQueryDto.builder().specimenNo(helperService.parseLongSafe(specimenNo, 0L))
				.workStationNo(workStationNo)
				.facilityId(facilityId).sectionCode(sectionCode).appVersion(applicationVersion).userId(userId)
				.languageId(languageId).build();
		firstLevelReviewTriggerService.preQuery(flPreQueryDto, result, requestFlag);
		return result;
	}

	/**
	 *
	 * WHEN-BUTTON-PRESSED FROM CLOSE BUTTON OF COMMENTS PAGE
	 * Handles the logic when the close button is clicked in the comment screen.
	 *
	 * @param resultCommentDTO the DTO containing result comment data
	 * @return a map containing the updated result comment fields
	 * @throws IllegalArgumentException if resultCommentDTO is null
	 */
	public Map<String, Object> whenClickCloseInComment(ResultCommentDTO resultCommentDTO) {
		Map<String, Object> resultcommentMap = setCommentScrToTbl(resultCommentDTO);
		log.debug("Exiting whenClickCloseInComment with output: {}", resultcommentMap);
		return resultcommentMap;
	}


	/**
	 * PROCEDURE NAME: SET_COMMENT_SCR_TO_TBL
	 * Maps the result comment details from the given DTO to a detail block map.
	 *
	 * @param resultCommentDTO the DTO containing result comment data
	 * @return a map containing mapped result comment fields
	 * @throws IllegalArgumentException if resultCommentDTO is null
	 */
	private Map<String, Object> setCommentScrToTbl(ResultCommentDTO resultCommentDTO) {


		log.debug("Entering setCommentScrToTbl with input: {}", resultCommentDTO);

		Map<String, Object> detailBlkMap = new HashMap<>();
		detailBlkMap.put("resultCommentCode2", resultCommentDTO.getResultCommentCode2());
		detailBlkMap.put("resultCommentCode3", resultCommentDTO.getResultCommentCode3());
		detailBlkMap.put("resultCommentCode4", resultCommentDTO.getResultCommentCode4());
		detailBlkMap.put("resultCommentDesc2", resultCommentDTO.getResultCommentDesc2());
		detailBlkMap.put("resultCommentDesc3", resultCommentDTO.getResultCommentDesc3());
		detailBlkMap.put("resultCommentDesc4", resultCommentDTO.getResultCommentDesc4());

		log.debug("Exiting setCommentScrToTbl with output: {}", detailBlkMap);

		return detailBlkMap;
	}

	/**
	 * Retrieves comment-related data for a given specimen and test code, and sets it into a map.
	 * <p>
	 * This method fetches test result comments from the database and prepares a control block map
	 * that contains comment codes and descriptions, which can be used to populate screen fields.
	 * </p>
	 *
	 * @param specimenNo the specimen number to identify the lab record
	 * @param testCode the test code for which the comments are required
	 * @return a map containing result comment codes and descriptions
	 */
    List<Map<String, Object>> setCommentSTblToScr(String specimenNo, String testCode) throws DataAccessException {
		log.debug("Entering setCommentSTblToScr with specimenNo: {}, testCode: {}", specimenNo, testCode);

		List<RlTestResult> testDataList = rlTestResultRepository.getTestDetailsForComments(specimenNo, testCode);
		if (testDataList == null) {
			log.warn("No test result data found for specimenNo: {}, testCode: {}", specimenNo, testCode);
			return Collections.emptyList();
		}
		List<Map<String, Object>> resultList = new ArrayList<>();

		for (RlTestResult testData : testDataList) {
			Map<String, Object> controlBlkMap = new HashMap<>();
			controlBlkMap.put("resultCommentCode2", testData.getResultCommentCode2());
			controlBlkMap.put("resultCommentCode3", testData.getResultCommentCode3());
			controlBlkMap.put("resultCommentCode4", testData.getResultCommentCode4());
			controlBlkMap.put("resultCommentDesc2", testData.getResultCommentDesc2());
			controlBlkMap.put("resultCommentDesc3", testData.getResultCommentDesc3()); // corrected from getResultCommentDesc2
			controlBlkMap.put("resultCommentDesc4", testData.getResultCommentDesc4());
			resultList.add(controlBlkMap);
		}

		log.debug("Exiting setCommentSTblToScr with output: {}", resultList);

		return resultList;
	}



	/**
	 * PROCEDURE - MODIFY_REC_GROUP
	 * Modifies the "FUNCTION" record group by deleting its existing entries and
	 * repopulating it from the "FUN1" record group if available.
	 *
	 * This method:
	 * - Checks if "FUNCTION" record group exists and deletes all its entries.
	 * - Checks if "FUN1" record group exists and has rows.
	 * - If so, each row from "FUN1" is fetched individually by index and added back to "FUN1".
	 *
	 * @param callingForm the name of the form invoking this modification
	 * @param userId      the ID of the user performing the action
	 */
	private void modifyRecordGroup(String callingForm, String userId) throws DataAccessException {
		log.debug("Entered modifyRecordGroup with callingForm: {}, userId: {}", callingForm, userId);

		String currentDate = String.valueOf(new Date());

		boolean functionExists = recordGroupRedisService.groupExists(FUNCTION, callingForm, userId, currentDate);
		if (functionExists) {
			log.debug("Deleting existing FUNCTION group for callingForm: {}, userId: {}", callingForm, userId);
			recordGroupRedisService.deleteAllRecordRow(FUNCTION, callingForm, userId, currentDate);
		}

		boolean fun1Exists = recordGroupRedisService.groupExists(FUN1, callingForm, userId, currentDate);
		List<Map<String, Object>> fun1Map = recordGroupRedisService.fetchAllRecordRow(FUN1, callingForm, userId, currentDate);
		int fun1Size = fun1Map.size();

		if (fun1Exists && fun1Size > 0) {
			log.debug("FUN1 group exists with {} rows. Starting transfer of rows.", fun1Size);

			AtomicInteger loopCount = new AtomicInteger(1);
			fun1Map.forEach(row -> {
				int currentIndex = loopCount.getAndIncrement();
				Map<String, Object> fetchedRow = recordGroupRedisService.fetchRecordRow(FUN1, callingForm, userId, currentDate, currentIndex);
				recordGroupRedisService.addRowToRecordGroup(FUNCTION, callingForm, userId, currentDate, fetchedRow);
				log.debug("Transferred row at index {} from FUN1 to FUNCTION", currentIndex);			});
		} else {
			log.debug("No rows to transfer. FUN1 group either does not exist or is empty.");
		}

	}


	/**
	 *
	 * DERIVE_MODIFY_RECORD_GROUP
	 * Derives and modifies the "DERIVE" record group from "DERIVE1" group.
	 *
	 * This method checks if the "DERIVE" record group exists and deletes it.
	 * Then, if the "DERIVE1" group exists and contains data, it iterates through each row
	 * and adds them to the "DERIVE" group using indexed access.
	 *
	 * @param callingForm the name of the calling form
	 * @param userId      the ID of the user making the request
	 */
	private void deriveModifyRecordGroup(String callingForm, String userId) throws  DataAccessException{
		log.debug("Entered deriveModifyRecordGroup with callingForm: {}, userId: {}", callingForm, userId);

		String currentDate = String.valueOf(new Date());

		boolean deriveGroupExist = recordGroupRedisService.groupExists(DERIVE, callingForm, userId, currentDate);
		if (deriveGroupExist) {
			log.debug("Deleting existing DERIVE group for callingForm: {}, userId: {}", callingForm, userId);
			recordGroupRedisService.deleteAllRecordRow(DERIVE, callingForm, userId, currentDate);
		}

		boolean deriveGroup1Exist = recordGroupRedisService.groupExists(DERIVE1, callingForm, userId, currentDate);
		List<Map<String, Object>> rowCountListDerive1 = recordGroupRedisService.fetchAllRecordRow(DERIVE1, callingForm, userId, currentDate);
		int derive1Size = rowCountListDerive1.size();

		if (deriveGroup1Exist && derive1Size > 0) {
			log.debug("DERIVE1 group exists with {} rows. Starting data transfer to DERIVE group.", derive1Size);

			AtomicInteger loopCount = new AtomicInteger(1);
			rowCountListDerive1.forEach(row -> {
				int currentIndex = loopCount.getAndIncrement();
				Map<String, Object> fetchedRow = recordGroupRedisService.fetchRecordRow(DERIVE1, callingForm, userId, currentDate, currentIndex);
				recordGroupRedisService.addRowToRecordGroup(DERIVE, callingForm, userId, currentDate, fetchedRow);
				log.debug("Transferred row at index {} from DERIVE1 to DERIVE", currentIndex);
			});
		} else {
			log.debug("No rows to transfer. DERIVE1 group either does not exist or is empty.");
		}

	}


	/**
	 * PROCEDURE -- WHEN-BUTTON-PRESSED --> PB_COMMENT_CLOSE
	 * Handles the close button action during modification.
	 *
	 * <p>This method checks whether a clinical description or code is present.
	 * If so, it generates a sequence number, updates the modify flag, and triggers
	 * record group modifications. If both are null and the modify flag is set to YES,
	 * it throws a and IOException and InterruptedException.</p>
	 *
	 */
	public List<Map<String, Object>> handleCloseButtonInModify(
			String clinicalDescription,
			String code,
			String callingForm,
			String userId,
			String languageId,
			String specimenNo,
			String facilityId) throws IOException, InterruptedException {

		log.debug("Entered handleCloseButtonInModify with clinicalDescription: {}, code: {}, callingForm: {}, userId: {}", clinicalDescription, code, callingForm, userId);

		List<Map<String, Object>> resultList = new ArrayList<>();
		Long sequenceNumber = null;
		String modifyFlagYn = YesOrNoValue.NO.getValue();
		boolean sequenceGenerated = false;

		String rlTestResultUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "investigation-details", specimenNo, facilityId).toUriString();
		log.debug("Calling API: {}", rlTestResultUrl);
		HttpResponse<String> rlTestResultResponse = apiService.makeApiCallForGet(rlTestResultUrl);


		log.debug("API call successful. Response body: {}", rlTestResultResponse.body());

		List<Map<String, Object>> rlTestResultMap = objectMapper.readValue(rlTestResultResponse.body(),
				new TypeReference<>() {
				});

		if (rlTestResultMap != null && !rlTestResultMap.isEmpty()) {
			for (Map<String, Object> testMap : rlTestResultMap) {
				Map<String, Object> responseMap = new HashMap<>();
				boolean numericResultYn = false;

				String testCode = (String) testMap.get("testCode");

				if (testCode != null && (code != null || clinicalDescription != null)) {
					log.debug("Non-null code or clinical description detected for testCode: {}", testCode);

					String numericYn = rlTestCodeRepository.getNumericResultYn(testCode);
					numericResultYn = YesOrNoValue.YES.getValue().equalsIgnoreCase(numericYn);

					if (!sequenceGenerated) {
						log.debug("Generating new sequence number.");
						sequenceNumber = accEntityLangRepository.getSequenceNumber();
						modifyFlagYn = YesOrNoValue.YES.getValue();
						modifyRecordGroup(callingForm, userId);
						deriveModifyRecordGroup(callingForm, userId);
						sequenceGenerated = true;
					}
				}

				responseMap.put("testCode", testCode);
				responseMap.put("HoldButton", "enabled");
				responseMap.put("sequenceNumber", sequenceNumber);
				responseMap.put("numericResultYn", numericResultYn);

				resultList.add(responseMap);
			}
		}else if (clinicalDescription == null && code == null) {
			if (modifyFlagYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
				log.error("Clinical description and code are both null after modification. Throwing BusinessException.");
				throw new BusinessException(ErrorCodes.ERROR_RL7151,
						ErrorCodes.ERROR_RL7151 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7151, languageId));
			}
		}

		log.debug("Exiting handleCloseButtonInModify with result: {}", resultList);
		return resultList;
	}





	/**
	 * Procedure CHECK_INTERVAL_SPECIMEN
	 * Checks if a specimen is part of an interval test based on its specimen number and facility ID.
	 * If the specimen is part of an interval test, the method returns "Y". If not, it returns "N".
	 * In case of an error while querying the database, the method returns "N".
	 *
	 * @param specimenNo The specimen number to check.
	 * @param facilityId The facility ID where the specimen exists.
	 * @return The status indicating if the specimen is part of an interval test: "Y" if it is, "N" if not.
	 * @throws RuntimeException If there is an issue with database retrieval or other error, the status will be "N".
	 */
	public String checkIntervalSpecimen(String specimenNo, String facilityId) {
		String ndIntervalTestYn = "N";
		try {
			Long count = rlIntervalTestSpecimensRepository.countIntervalSpecimens(specimenNo, facilityId);
			if (count != null && count > 0) {
				ndIntervalTestYn = "Y";
			}
		} catch (Exception e) {
			log.error("Error checking interval specimen", e);
			ndIntervalTestYn = "N";
		}
		return ndIntervalTestYn;
	}


	/**
	 Procedure GET_VERSION
	 */
	public String getVersion() {
		String version;
		try {
			if (checkSmInstallationTab()) {
				version = "4.1";
			} else {
				version = "2.1";
			}
		} catch (Exception e) {
			displayAlertBox( "RL7067","OK",null , null);
			version = null;
		}
		return version;
	}

	void displayAlertBox(String errorCode, String button, String message, String languageId) {
		throw new BusinessException(errorCode, errorCode+ "- " +smMessageViewRepository.getErrorMessage(errorCode, languageId));
	}


	/**
	 * Checks if the SM_INSTALLATION table exists.
	 */
	public boolean checkSmInstallationTab() {
		try {
			String result = smInstallationRepository.checkSmInstallationTable();
			return result != null;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * procedure GET_USER_SECTION_DESC
	 * Retrieves the description of a section for a given section code, facility ID, and user ID.
	 * The method first tries to fetch the short name of the section based on the section code.
	 * If the user's department description is available, it overrides the section description.
	 * The status returned indicates whether the retrieval was successful or encountered issues.
	 *
	 * @param sectionCode The section code for which the description is being retrieved.
	 * @param facilityId The facility ID where the section is located.
	 * @param userId The user ID for which the user-specific section description is fetched.
	 * @return An array of strings where the first element is the description and the second is the status ("Y" for success, "L" for user-specific issue, "N" for failure).
	 * @throws BusinessException If any input is invalid or if there is a failure in data retrieval.
	 */
	@Override
	public String[] getUserSectionDesc(String sectionCode, String facilityId, String userId) {
		String vStat = "Y";
		String desc = "";
		if(!isValid(sectionCode) && !isValid(facilityId) && !isValid(userId) ){
			log.error("Invalid input: field is null or empty");
			throw new BusinessException("400","field cannot be null or empty.");
		}
		try {
			desc = sectionDetailRepository.findShortNameBySectionCode(sectionCode);
			try {
				String userDeptDesc = sectionDetailRepository.findShortNameFromSectionAndUserDept(facilityId, userId, sectionCode);
				if (userDeptDesc != null) {
					desc = userDeptDesc;
				}
			} catch (Exception e) {
				vStat = "L";
			}
		} catch (Exception e) {
			vStat = "N";
		}
		return new String[]{desc, vStat};
	}

	/**
	 * Validates if a given string is not null or empty (ignores leading/trailing whitespace).
	 *
	 * @param value The string to validate.
	 * @return true if the string is neither null nor empty after trimming; false otherwise.
	 */
	private boolean isValid(String value) {
		return value != null && !value.trim().isEmpty();
	}

	/**
	 * procedure GET_SECTION_DESC
	 * Retrieves the section description based on the provided SectionDTO.
	 *
	 * @param sectionDTO The DTO containing section-related information such as section code and facility ID.
	 * @return SectionDTO populated with the details of the section if found; otherwise, returns a default DTO with status "N".
	 * @throws BusinessException if an error occurs while retrieving section details.
	 */
	@Override
	public SectionDTO getSectionDesc(SectionDTO sectionDTO,String callingFrom) {
		SectionDTO dto = new SectionDTO();
		try {
			SectionDTO sectionDetails;
			if(Variables.FIRST_LEVEL_REVIEW.equals(callingFrom)) {
				SectionCode sectionCode = sectionDetailRepository.getBasicSectionDetailsForFirstLevel(sectionDTO.getSectionCode());
				sectionDetails = objectMapper.convertValue(sectionCode, SectionDTO.class);
			} else {
				sectionDetails = sectionDetailRepository.findSectionDetails(sectionDTO.getSectionCode());
			}
			if (sectionDetails != null) {
				dto.setShortName(sectionDetails.getShortName());
				dto.setStatus(sectionDetails.getStatus());
				dto.setSpecimenPrefix(sectionDetails.getSpecimenPrefix());
				dto.setSectionInd(sectionDetails.getSectionInd());
			} else {
				log.warn("No section details found for section code: {}", sectionDTO.getSectionCode());
				dto.setStatus("N");
				return dto;
			}

			String btSectionCode = rlParamRepository.findBtSectionCode();
			if (btSectionCode != null && btSectionCode.equals(sectionDTO.getSectionCode())) {
				dto.setShowBbCommButton(true);
			} else {
				dto.setShowBbCommButton(false);
			}
			SectionDTO ctlDetails = rlSectionCtlRepository.findSectionCtlDetails(sectionDTO.getFacilityId(), sectionDTO.getSectionCode());
			if (ctlDetails != null) {
				dto.setReviewResult(ctlDetails.getReviewResult());
				dto.setSectionWord(ctlDetails.getSectionWord());
				dto.setReportEntireSpec(ctlDetails.getReportEntireSpec());
			}
			else {
				log.warn("No section control details found for facilityId: {} and sectionCode: {}", sectionDTO.getFacilityId(), sectionDTO.getSectionCode());
			}
		} catch (Exception e) {
			log.error("Error occurred while retrieving section description for section code: {}. Error: {}", sectionDTO.getSectionCode(), e.getMessage());
			throw new BusinessException("500","An error occurred while retrieving the section description");
		}
		return dto;
	}


	public String getTotalAgeInDays(String patientId) throws IOException, InterruptedException {
		log.info("Starting getTotalAgeInDays for patientId: " + patientId);
		String totalAgeInDaysUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "getTotalDaysFromDOB")
				.queryParam("patientId", patientId)
				.toUriString();
		log.info("Constructed URL: " + totalAgeInDaysUrl);
		HttpResponse<String> totalAgeInDaysResponse = apiService.makeApiCallForGet(totalAgeInDaysUrl);
		log.info("Response body: " + totalAgeInDaysResponse.body());
		return totalAgeInDaysResponse.body();
	}

	/**
	 * Stores age range reference data and calculates the high/low indicator for a given test result.
	 *
	 * <p>This method handles:
	 * <ul>
	 *     <li>Setting age range based on patient's age and sex</li>
	 *     <li>Applying default reference ranges if specific conditions are not met</li>
	 *     <li>Determining high/low indicator based on numeric result</li>
	 *     <li>Handling conditional reference range comments</li>
	 * </ul>
	 *
	 * @param dto The test result data transfer object.
	 * @param ageSexRangeEnabled Flag indicating if age/sex-specific reference range is enabled.
	 * @param sex The patient's sex ('M', 'F', 'U' or null).
	 * @param incrRefRangeComment Integer flag indicating if reference range comments should be included.
	 * @throws IOException if an I/O exception occurs during external data calls.
	 * @throws InterruptedException if the thread is interrupted during processing.
	 */
	@Override
	public void storeAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment)
			throws IOException, InterruptedException {

		String totalAgeInDays = getTotalAgeInDays(dto.getPatientId());
		String vStat = "N";
		Long lowValueNormal = null;
		Long highValueNormal = null;

		String reportRefComment = null;
		if (incrRefRangeComment > 0) {
			reportRefComment = dto.getTestRefRangeComment();
		}

		String value = ageSexRangeEnabled ? YES : NO;

		if (YES.equalsIgnoreCase(value)) {
			String normalizedSex = (sex == null || sex.isEmpty()) ? "M" : sex;
			if (Arrays.asList(Sex.M, Sex.F, Sex.U).contains(normalizedSex)) {
				AgeRangeResponseDTO ageRangeResult = (AgeRangeResponseDTO) getAgeRangeForReporting(
						dto.getTestCode(),
						dto.getNdTestMethodCode(),
						dto.getNdIntervalSeqNo(),
						dto.getAddedFacilityId(),
						sex,
						totalAgeInDays
				);

				if (ageRangeResult != null && "Y".equalsIgnoreCase(ageRangeResult.getStatus())) {
					dto.setAgeRangeLow(ageRangeResult.getLowValue());
					dto.setAgeRangeHigh(ageRangeResult.getHighValue());
					dto.setTestRefRangeComment(null);
				} else {
					setAgeRangeFromTestCode(dto);
				}
			} else {
				setAgeRangeFromTestCode(dto);
			}
		} else {
			setAgeRangeFromTestCode(dto);
		}

		if (dto.getAgeRangeLow() != null || dto.getAgeRangeHigh() != null) {
			dto.setTestRefRangeComment(null);
		}

		Double numericResult = parseNumericResult(dto.getNumericResult(), dto.getNumericPrefix());

		if (dto.getAgeRangeLow() != null && dto.getAgeRangeHigh() != null && numericResult != null) {
			if (numericResult.equals(dto.getAgeRangeLow()) && "<".equals(dto.getNumericPrefix())) {
				dto.setHighLowInd("L");
			} else if (numericResult < dto.getAgeRangeLow()) {
				dto.setHighLowInd("L");
			} else if (numericResult.equals(dto.getAgeRangeHigh()) && ">".equals(dto.getNumericPrefix())) {
				dto.setHighLowInd("H");
			} else if (numericResult > dto.getAgeRangeHigh()) {
				dto.setHighLowInd("H");
			} else {
				dto.setHighLowInd(null);
			}
		}

		if (incrRefRangeComment > 0) {
			dto.setTestRefRangeComment(reportRefComment);
		}
	}

	/**
	 * Sets default age range low and high values for the test using data from {@code TestCode} entity.
	 *
	 * @param dto The test result data transfer object.
	 */
	public void setAgeRangeFromTestCode(RlTestResultDTO dto) {
	    Optional<TestCode> range = Optional.ofNullable(testCodeRepository.findByTestCode(dto.getTestCode()));
	    range.ifPresent(r -> {
	        // For age range low
	        Long lowValue = r.getPhysicianLowValue();
	        if (lowValue == null) {
	            lowValue = r.getLowValueNormal();
	        }
	        dto.setAgeRangeLow(lowValue != null ? lowValue.doubleValue() : 0.0);
	        
	        // For age range high
	        Long highValue = r.getPhysicianHighValue();
	        if (highValue == null) {
	            highValue = r.getHighValueNormal();
	        }
	        dto.setAgeRangeHigh(highValue != null ? highValue.doubleValue() : 0.0);
	    });
	}

	/**
	 * Parses the numeric result into a {@code Double}, considering the prefix.
	 *
	 * @param result The result value as a string.
	 * @param prefix Optional prefix ('<' or '>') indicating boundary condition.
	 * @return Parsed numeric value, or {@code null} if input is invalid.
	 */
	public Double parseNumericResult(String result, String prefix) {
		if (StringUtils.isBlank(result)) return null;
		try {
			double value = Double.parseDouble(result);
			return "-".equals(prefix) ? -1 * value : value;
		} catch (NumberFormatException e) {
			return null;
		}
	}
	/**
	 * Formats a numeric string by prepending leading zeros based on Oracle procedure logic.
	 * - If number is a small positive decimal like "0.123", result is "00.123..."
	 * - If number is a small negative decimal like "-0.123", result is "-00.123..."
	 * - If number is 0 or invalid, result is "0"
	 *
	 * @param finalResult input string representing a number
	 * @return formatted result with leading zeros or "0" for invalid input
	 */
	public String getLeadingZeros(String finalResult) {
		if (finalResult == null || finalResult.isBlank()) {
			return "0";
		}

		finalResult = finalResult.trim();

		boolean isNegative = finalResult.startsWith("-");
		String numericPart = isNegative ? finalResult.substring(1) : finalResult;

		// Validate numericPart: should only contain digits and at most one dot
		if (!numericPart.matches("\\d*\\.?\\d+")) {
			return "0";
		}

		double number = Double.parseDouble(finalResult);
		double absValue = Math.abs(number);

		if (absValue == 0) {
			return "0";
		}

		long floorValue = (long) Math.floor(number);
		String result = String.valueOf(absValue);

		if (floorValue == 0) {
			result = result.length() > 9 ? result.substring(0, 9) : result;
			return (isNegative ? "-0" : "0") + result;
		}

		return finalResult;
	}

	/**
	 * Sets default facility ID and workstation number based on provided parameters.
	 *
	 * @param parameterFacilityId the facility ID from the system parameter or session
	 * @param parameterWsNo       the workstation number from the system parameter or session
	 * @return a map containing the default facility ID and workstation number
	 */
	@Override
	public Map<String, String> setDefaultWsFacilityInsert(String parameterFacilityId, String parameterWsNo) {
		Map<String, String> result = new HashMap<>();
		result.put("facilityId", parameterFacilityId);
		result.put("wsNo", parameterWsNo);
		return result;
	}

	/**
	 * Retrieves and evaluates the 'MODIFY_RESULT_YN' flag for a given user, facility, and section.
	 * <p>
	 * This method checks if the user has permission to modify results based on data fetched
	 * from the repository. It also validates the number of entries in the result map.
	 *
	 * @param userId      the ID of the user
	 * @param facilityId  the ID of the facility
	 * @param sectionCode the code of the section
	 * @param languageId  the ID of the language (used for error messages)
	 * @return true if 'MODIFY_RESULT_YN' is 'Y', false otherwise
	 * @throws BusinessException if the result is empty or contains unexpected keys
	 */
    boolean getUserDepartmentModifyResult(String userId, String facilityId, String sectionCode, String languageId) throws  DataAccessException{
		log.info("Fetching modify result flag for userId={}, facilityId={}, sectionCode={}", userId, facilityId, sectionCode);

		Map<String, Object> getModifyResult = syUserLangVwRepository.findModifyResult(facilityId, userId, sectionCode);

		if (getModifyResult == null || getModifyResult.isEmpty()) {
			log.error("No result found for userId={}, facilityId={}, sectionCode={}", userId, facilityId, sectionCode);
			throw new BusinessException(ErrorCodes.ERROR_RL1021,
					ErrorCodes.ERROR_RL1021 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1021, languageId));
		}

		if (getModifyResult.size() > 2) {
			log.error("Multiple modify result entries found (size={}): {}", getModifyResult.size(), getModifyResult);
			throw new BusinessException(ErrorCodes.ERROR_RL3129,
					ErrorCodes.ERROR_RL3129 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3129, languageId));
		}

		String modifyResultYn = getModifyResult.get("MODIFY_RESULT_YN")!=null?getModifyResult.get("MODIFY_RESULT_YN").toString():null;
		boolean result = YesOrNoValue.YES.getValue().equalsIgnoreCase(modifyResultYn);

		log.debug("MODIFY_RESULT_YN value: '{}', interpreted result: {}", modifyResultYn, result);
		return result;
	}

	/**
	 * PROCEDURE NAME : GET_AGE_RANGE_FOR_CRITICAL, Form Name : RLTRESVL Retrieves
	 * the low and high critical values for a lab test based on age, sex, and
	 * optionally method and facility. This replicates the Oracle procedure
	 * GET_AGE_RANGE_FOR_CRITICAL.
	 *
	 * @param testCode         the lab test code
	 * @param testMethodCode   the test method code (nullable)
	 * @param intervalSeqNo    the interval sequence number
	 * @param sex              the patient's sex
	 * @param age              the patient age in days
	 * @param facilityId       the facility ID
	 * @return a map containing "lowValueCritical" and "highValueCritical"
	 */
	@Override
	public Map<String, Object> getAgeRangeForCritical(String testCode, String testMethodCode, int intervalSeqNo,
													  String sex, int age, String facilityId) {
		
	    log.info("Fetching critical age range for: testCode={}, testMethodCode={}, intervalSeqNo={}, sex={}, age={}, facilityId={}",
	            testCode, testMethodCode, intervalSeqNo, sex, age, facilityId);

		Map<String, Object> resultMap = new HashMap<>();
		Double lowValueCritical = null;
		Double highValueCritical = null;
		int newAgeSexRangeFun = ageSexRangeRepository.countNewAgeSexRangeFunction();
		if (newAgeSexRangeFun == 0) {
			if (testMethodCode != null) {
				List<Object[]> resultRows = ageSexRangeRepository.findCriticalRange(testCode, testMethodCode,
						intervalSeqNo, sex, age);
				if (!resultRows.isEmpty()) {
					Object[] row = resultRows.get(0);
					if (row != null && row.length >= 2) {
						lowValueCritical = row[0] != null ? (Double) row[0] : 0.0;
						highValueCritical = row[1] != null ? (Double) row[1] : 0.0;
						resultMap.put(LOW_VALUE_CRITICAL, lowValueCritical);
						resultMap.put(HIGH_VALUE_CRITICAL, highValueCritical);
					}
				}
			} else {
				List<Map<String, Object>> result = ageSexRangeRepository.findCriticalRange(testCode, sex, age);
				if (!result.isEmpty()) {
					Map<String, Object> row = result.get(0);
					lowValueCritical = row.get(LOW_VALUE_CRITICAL) != null ? (Double) row.get(LOW_VALUE_CRITICAL) : null;
					highValueCritical = row.get(HIGH_VALUE_CRITICAL) != null ? (Double) row.get(HIGH_VALUE_CRITICAL)
							: null;
				}
			}
			resultMap.put(LOW_VALUE_CRITICAL, lowValueCritical);
			resultMap.put(HIGH_VALUE_CRITICAL, highValueCritical);
		} else {
			if (testMethodCode != null) {
				Map<String, Double> criticalRange = fetchCriticalRangeValues(
						testCode, facilityId, testMethodCode, intervalSeqNo, sex, age
				);
				resultMap.putAll(criticalRange);
			} else {
				Map<String, Object> criticalRangeMap = getCriticalRangeWithoutTestMethod(testCode, facilityId, sex,
						age);
				resultMap.putAll(criticalRangeMap);
			}
		}
		return resultMap;
	}

	Map<String, Object> getCriticalRangeWithoutTestMethod(String testCode, String facilityId, String sex,
                                                          int age) {
	    log.info("Fetching critical age range for: testCode={} , sex={}, age={}, facilityId={}",
	            testCode, sex, age, facilityId);

		double lowValueCritical = 0.0;
		double highValueCritical = 0.0;
		List<Map<String, Object>> facilityResult = rlAgeSexRangeFacilityRepository
				.findCriticalRangeWithoutTestMethodCode(testCode, facilityId, sex, age);
		if (!facilityResult.isEmpty()) {
			Map<String, Object> row = facilityResult.get(0);
			if (row != null) {
				lowValueCritical = row.get(LOW_VALUE_CRITICAL) != null ? (Double) row.get(LOW_VALUE_CRITICAL) : 0.0;
				highValueCritical = row.get(HIGH_VALUE_CRITICAL) != null ? (Double) row.get(HIGH_VALUE_CRITICAL) : 0.0;
			}
		} else {
			List<Map<String, Object>> fallbackResult = ageSexRangeRepository.findCriticalRange(testCode, sex, age);
			if (!fallbackResult.isEmpty()) {
				Map<String, Object> row = fallbackResult.get(0);
				if (row != null) {
					lowValueCritical = row.get(LOW_VALUE_CRITICAL) != null ? (Double) row.get(LOW_VALUE_CRITICAL) : 0.0;
					highValueCritical = row.get(HIGH_VALUE_CRITICAL) != null ? (Double) row.get(HIGH_VALUE_CRITICAL)
							: 0.0;
				}
			}
		}
		Map<String, Object> result = new HashMap<>();
		result.put(LOW_VALUE_CRITICAL, lowValueCritical);
		result.put(HIGH_VALUE_CRITICAL, highValueCritical);
		return result;
	}

	/**
	 * PROCEDURE NAME : GET_MDRO_YN,  Form Name : RLTRESVL
	 * Returns a map of MDRO flags for each provided comment code (up to 4).
	 *
	 * @param testCode           the test code
	 * @param resultCommentCode1 optional comment code 1
	 * @param resultCommentCode2 optional comment code 2
	 * @param resultCommentCode3 optional comment code 3
	 * @param resultCommentCode4 optional comment code 4
	 * @return Map with keys nd_mdro_yn1, nd_mdro_yn2, etc., and values as "Y" or
	 * "N"
	 */
	@Override
	public Map<String, String> getMdroFlags(String testCode, String resultCommentCode1, String resultCommentCode2,
											String resultCommentCode3, String resultCommentCode4) {
		Map<String, String> resultMap = new HashMap<>();
		resultMap.put("ndMdroYn1", getMdroYn(testCode, resultCommentCode1));
		resultMap.put("ndMdroYn2", getMdroYn(testCode, resultCommentCode2));
		resultMap.put("ndMdroYn3", getMdroYn(testCode, resultCommentCode3));
		resultMap.put("ndMdroYn4", getMdroYn(testCode, resultCommentCode4));
		return resultMap;
	}

	private String getMdroYn(String testCode, String commentCode) {
		if (commentCode != null) {
			return allowableCommentCodeRepository.findMdroYnByCommentCodeAndTestCode(commentCode, testCode).orElse("N");
		}
		return null;
	}

	Map<String, Double> fetchCriticalRangeValues(String testCode, String facilityId, String testMethodCode,
                                                 Integer intervalSeqNo, String sex, Integer age) {
		
	    log.info("Fetching critical age range for: testCode={}, testMethodCode={}, intervalSeqNo={}, sex={}, age={}, facilityId={}",
	            testCode, testMethodCode, intervalSeqNo, sex, age, facilityId);

		double lowValueCritical = 0.0;
		double highValueCritical = 0.0;
		List<Map<String, Object>> result = rlAgeSexRangeFacilityRepository.findFacilityCriticalRange(testCode,
				facilityId, testMethodCode, intervalSeqNo, sex, age);
		if (!result.isEmpty()) {
			Map<String, Object> row = result.get(0);
			lowValueCritical = row.get(LOW_VALUE_CRITICAL) != null ? (Double) row.get(LOW_VALUE_CRITICAL) : 0.0;
			highValueCritical = row.get(HIGH_VALUE_CRITICAL) != null ? (Double) row.get(HIGH_VALUE_CRITICAL) : 0.0;
		} else {
			List<Map<String, Object>> fallbackResult = ageSexRangeRepository.findCriticalRange(testCode, sex, age);

			if (!fallbackResult.isEmpty()) {
				Map<String, Object> row = fallbackResult.get(0);
				lowValueCritical = row.get(LOW_VALUE_CRITICAL) != null ? (Double) row.get(LOW_VALUE_CRITICAL) : 0.0;
				highValueCritical = row.get(HIGH_VALUE_CRITICAL) != null ? (Double) row.get(HIGH_VALUE_CRITICAL) : 0.0;
			}
		}
		Map<String, Double> criticalRangeMap = new HashMap<>();
		criticalRangeMap.put(LOW_VALUE_CRITICAL, lowValueCritical);
		criticalRangeMap.put(HIGH_VALUE_CRITICAL, highValueCritical);
		return criticalRangeMap;
	}

	/**
	 * Inserts reflex text records based on provided test and comment codes.
	 * <p> PROCEDURE NAME: INSERT_REFLEX_TEXT
	 * This method checks if a reflex text entry already exists for the given patient, specimen, facility,
	 * test, and reflex code combination. If not, it constructs and saves a new {@link RlResultText} record.
	 * Reflex text codes are fetched based on provided testCode and result comments.
	 *
	 * @param requestDto The request DTO containing groupTestCode, testCode, result comments (1-3),
	 *                   patientId, specimenNo, facilityId, and userId.
	 */

	@Transactional
	@Override
	public void insertReflexText(ReflexTextRequestDto requestDto) throws DataAccessException{
		log.info("Starting insertReflexText for Patient ID: {}, Specimen No: {}", requestDto.getPatientId(), requestDto.getSpecimenNo());
		String lResultText = null;
		String lCancerRegisterYn = null;
		int lCount = 0;
		long lSerialNo = 0;
		List<String> allowableComments = getNonNullableResultComments(requestDto.getResultComment1(),requestDto.getResultComment2(),requestDto.getResultComment3(),requestDto.getResultComment4());

		List<String> c1 = allowableCommentCodeRepository.findReflexTextCodesByTestCodeAndCommentCodesIn(requestDto.getTestCode(), allowableComments);
		if (c1 != null && !c1.isEmpty()) {
			for (String reflexTextCode : c1) {
				if(reflexTextCode == null) continue;
				Map<String, Object> resultTextAndCancerRegisterYn = rlResultTextCodeRepository
						.findResultTextAndCancerRegisterYn(reflexTextCode, requestDto.getTestCode());
				if (resultTextAndCancerRegisterYn != null) {
					lResultText = resultTextAndCancerRegisterYn.get("resultText") != null
							? helperService.safeCastObjectToString(resultTextAndCancerRegisterYn.get("resultText"))
							: null;
					lCancerRegisterYn = resultTextAndCancerRegisterYn.get("registerYn") != null
							? helperService.safeCastObjectToString(resultTextAndCancerRegisterYn.get("registerYn"))
							: null;
				} else {
					lResultText = null;
					lCancerRegisterYn = null;
				}

				lCount = rlResultTextRepository.countByAllFields(requestDto.getPatientId(), requestDto.getSpecimenNo(),
						requestDto.getFacilityId(), requestDto.getGroupTestCode(), requestDto.getTestCode(),
						reflexTextCode);
			
			log.debug("Count of existing records: {}", lCount);

				if (lCount == 0) {
					requestDto.setCancerRegisterYN(lCancerRegisterYn);
					insertingRlResultTextRow(requestDto, reflexTextCode, lResultText);
				}
			}
		}
		log.info("Completed insertReflexText for Patient ID: {}, Specimen No: {}", requestDto.getPatientId(), requestDto.getSpecimenNo());
	}

	private List<String> getNonNullableResultComments(String ...values) {
		List<String> allowableComments = new LinkedList<>();
		for (String value: values) {
			if(StringUtils.isNotBlank(value)) {
				allowableComments.add(value);
			}
		}
		return allowableComments;
	}

	private void insertingRlResultTextRow(ReflexTextRequestDto requestDto, String reflexTextCode,
			String lResultText) {

			RlTextResultDTO rlResultText = new RlTextResultDTO();
			rlResultText.setSpecimenNo(requestDto.getSpecimenNo());
			rlResultText.setPatientId(requestDto.getPatientId());
			rlResultText.setGroupTestCode(
					requestDto.getGroupTestCode() == null ? requestDto.getTestCode() : requestDto.getGroupTestCode());
			rlResultText.setResultTextCode(reflexTextCode);
			rlResultText.setTestCode(requestDto.getTestCode());
			rlResultText.setResultText(lResultText);
			rlResultText.setHideTextYn(null);
			rlResultText.setCancelRegisterYn(requestDto.getCancerRegisterYN());
			rlResultText.setOperatingFacilityId(requestDto.getFacilityId());
			if(requestDto.getRlTextResultDTOList() == null) {
				requestDto.setRlTextResultDTOList(new ArrayList<>());
			}
			requestDto.getRlTextResultDTOList().add(rlResultText);
			log.info("Inserted new RlResultText for reflexTextCode: {}", reflexTextCode);
	}

	/**
	 * Fetch sex and age in days from patient service
	 * @param patientId
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@Override
	public Map<String,Object> getDaysAndGenderForPatient(String patientId) throws IOException, InterruptedException {
		String patientServiceUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "getTotalDaysAndGenderFromDOB").queryParam("patientId", patientId)
				.toUriString();

		log.debug("Fetching patient age from URL: {}", patientServiceUrl);

		HttpResponse<String> response = apiService.makeApiCallForGet(patientServiceUrl);
		log.debug("Patient age API Response Status: {}, Body: {}", response.statusCode(), response.body());

		if (response.statusCode() != 200) {
			log.error("Failed to fetch patient age. Status Code: {}, Response Body: {}", response.statusCode(),
					response.body());
			throw new IOException("Error fetching patient age from API.");
		}
		return objectMapper.readValue(response.body(), Map.class);
	}

	/**
	 * Determines and sets the age-based reference range and high/low indicator for a given test result.
	 * <p>
	 * This method checks whether the age-sex based reference range should be applied and accordingly fetches
	 * the appropriate reference range. It also calculates and sets the high/low indicator (`H`, `L`, or `null`)
	 * based on the test result and the fetched or default reference range. Additionally, it handles logic for
	 * preserving or nullifying the reference range comment.
	 * </p>
	 *
	 * @param dto                  The {@link RlTestResultDTO} containing the test result data to be processed.
	 * @param ageSexRangeEnabled  Flag to indicate if age-sex based reference range logic should be applied.
	 * @param sex                  The patient's sex, used for determining the appropriate reference range.
	 * @param incrRefRangeComment An integer flag used to determine whether to preserve the original reference range comment.
	 *                            If greater than zero, the existing comment is preserved.
	 *
	 * @return A {@link String} indicating the result's status relative to the reference range:
	 *         <ul>
	 *             <li>{@code "H"} - High</li>
	 *             <li>{@code "L"} - Low</li>
	 *             <li>{@code null} - Normal or indeterminate</li>
	 *         </ul>
	 *
	 * @throws IOException          if there is an I/O error during the processing.
	 * @throws InterruptedException if the operation is interrupted during execution.
	 */


	public String flStoreAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment)
			throws IOException, InterruptedException {


		String totalAgeInDays = getTotalAgeInDays(dto.getPatientId());
		String vStat = "N";
		Long lowValueNormal = null;
		Long highValueNormal = null;
		String highLowInd = null;
		String reportRefComment = null;

		// Handle reference range comment increment
		if (incrRefRangeComment > 0) {
			reportRefComment = dto.getTestRefRangeComment();
		}

		// Main condition check for high_low_ind and status
		if (dto.getHighLowInd() == null && dto.getNumericResult() != null
				&& ("O".equals(dto.getStatus()) || "H".equals(dto.getStatus()))) {

			String value = ageSexRangeEnabled ? YES : NO;

			if (YES.equalsIgnoreCase(value)) {
				String normalizedSex = (sex == null || sex.isEmpty()) ? "M" : sex;
				if (Arrays.asList(com.emlis.common.enums.Sex.M, com.emlis.common.enums.Sex.F, com.emlis.common.enums.Sex.U).contains(normalizedSex)) {
					AgeRangeResponseDTO ageRangeResult = (AgeRangeResponseDTO) flGetAgeRangeForReporting(
							dto.getTestCode(),
							dto.getNdTestMethodCode(),
							dto.getNdIntervalSeqNo(),
							dto.getAddedFacilityId(),
							sex,
							totalAgeInDays
					);

					if (ageRangeResult != null && "Y".equalsIgnoreCase(ageRangeResult.getStatus())) {
						dto.setAgeRangeLow(ageRangeResult.getLowValue());
						dto.setAgeRangeHigh(ageRangeResult.getHighValue());
						dto.setTestRefRangeComment(null);
					} else {
						dto.setTestRefRangeComment(dto.getTestRefRangeComment());
						setAgeRangeFromTestCode(dto);
					}
				}
			} else {
				setAgeRangeFromTestCode(dto);
			}
		}

		// Handle test reference range comment
		if (dto.getAgeRangeLow() != null || dto.getAgeRangeHigh() != null) {
			dto.setTestRefRangeComment(null);
		} else {
			dto.setTestRefRangeComment(dto.getTestRefRangeComment());
		}

		Double numericResult = parseNumericResult(dto.getNumericResult(), dto.getNumericPrefix());
		// Determine high/low indicator
		if (numericResult != null && dto.getAgeRangeLow() != null && dto.getAgeRangeHigh() != null) {
			if (numericResult.equals(dto.getAgeRangeLow()) && "<".equals(dto.getNumericPrefix())) {
				highLowInd = Variables.L;  // Assuming L is the low value indicator
			} else if (numericResult < dto.getAgeRangeLow()) {
				highLowInd = Variables.L;
			} else if (numericResult.equals(dto.getAgeRangeHigh()) && ">".equals(dto.getNumericPrefix())) {
				highLowInd = Variables.H;  // Assuming H is the high value indicator
			} else if (numericResult > dto.getAgeRangeHigh()) {
				highLowInd = Variables.H;
			} else {
				highLowInd = " ";
			}
		}

		// Handle reference range comment increment
		if (incrRefRangeComment > 0) {
			dto.setTestRefRangeComment(reportRefComment);
		}

		return highLowInd;
	}

	public void checkSpecimenNo(String specimenNo, String languageId) {
		if (specimenNo == null || !specimenNo.matches("\\d+")) {
			throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL1078 + "- " +
					smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
		}
	}

	/**
	 * Determines whether the text button should be enabled or disabled based on the presence of a result text entry.
	 * This method checks if a textual result exists for the given combination of patient ID, specimen number,
	 * facility ID, group test code, and test code. Based on the {@code useSectionWordYn} flag, it chooses between
	 * two different repositories to perform the check.
	 *
	 * @param patientId        the ID of the patient
	 * @param specimenNo       the specimen number
	 * @param facilityId       the operating facility ID
	 * @param groupTestCode    the group test code
	 * @param testCode         the individual test code
	 * @param useSectionWordYn flag indicating which repository to use for the lookup
	 * @return a map containing a single entry with the key {@code "textStat"} and a value of {@code "Y"} if text exists or {@code "N"} if not
	 */
    Map<String, Object> checkIsTextEnable(String patientId, String specimenNo, String facilityId, String groupTestCode, String testCode, boolean useSectionWordYn) {
		int textExists = useSectionWordYn
				? oleResultTextRepository.countByPatientAndSpecimenAndFacilityAndGroupTestAndTestCode(patientId, specimenNo, facilityId, groupTestCode, testCode)
				: rlResultTextRepository.countByPatientSpecimenFacilityGroupTestAndTestCode(patientId, specimenNo, facilityId, groupTestCode, testCode);
		Map<String, Object> checkIsTextEnableMap = new HashMap<>();
		checkIsTextEnableMap.put("textStat", textExists > 0 ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue());
		return checkIsTextEnableMap;
	}
	
	/**
	 * Unlocks a specimen in the given section, allowing it to be edited or
	 * processed further.
	 *
	 * @param specimenNo  the unique identifier of the specimen to unlock
	 * @param sectionCode the code representing the section where the specimen is
	 *                    located
	 */
	public void unlockSpecimen(String specimenNo, String sectionCode) {
         if(specimenNo != null && sectionCode != null) {
        	 rlSpecimenLockDetailsRepository.deleteBySpecimenNoAndSectionCode(specimenNo, sectionCode);
         }
	}

}
