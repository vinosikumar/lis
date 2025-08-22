package com.result.controller;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.exception.ResourceNotFoundException;
import com.result.exception.BusinessException;
import com.result.service.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/result-entry")
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@Slf4j
@RequiredArgsConstructor
public class ResultEntryController {

	private final ResultEntryService resultEntryService;
	private final ResultEntryErrorService resultEntryErrorService;
    private static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";
    private static final String DATE_PATTERN = "dd-MM-yyyy";
	private final InvestigationDetailService investigationDetailService;
	private final ReleaseButtonService releaseButtonService;
	private final ResultReleaseService resultReleaseService;
	private final HelperService helperService;
    private final LevelOneReviewService levelOneReviewService;
    private final LevelTwoReviewService levelTwoReviewService;
	private final ResultEntryImageService resultEntryImageService;

	/**
	 * Retrieves patient markers by patient ID.
	 *
	 * @param patientId The ID of the patient (passed as a request parameter).
	 * @return ResponseEntity containing the patient details and test records.
	 */
	@GetMapping("/patient-markers")
	public ResponseEntity<Map<String, Object>> getPatientMarkers(@RequestParam String patientId,
			@RequestParam String userId, @RequestParam String facilityId, @RequestParam String languageId, @RequestParam String sectionCode, @RequestParam String callingFunction) throws IOException, InterruptedException {
		log.info("Received request to fetch patient markers for patientId: {}", patientId);

		Map<String, Object> response = resultEntryService.getPatientMarkers(patientId, userId, facilityId, languageId, sectionCode, callingFunction);
		if (response.isEmpty()) {
			log.warn("No patient markers found for patientId: {}", patientId);
		} else {
			log.info("Successfully retrieved patient markers for patientId: {}", patientId);
		}
		return ResponseEntity.ok(response);
	}

	@GetMapping("/patient-results/{specimenNo}")
	public PatientResultsDTO getPatientResults(@PathVariable String specimenNo) {
		PatientResultsDTO patientResults =  new PatientResultsDTO();
		return patientResults;
	}

	@GetMapping("/list-of-specimens")
	public ResponseEntity<Map<String, Object>> getSpecimenListForResultEntry(
			@ModelAttribute SpecimenListRequestDto request) throws IOException, InterruptedException {

		if (request.getFacilityId() == null || request.getFacilityId().isBlank() ||
				request.getSectionCode() == null || request.getSectionCode().isBlank() ||
				request.getLanguageId() == null || request.getLanguageId().isBlank() ||
				request.getUserId() == null || request.getUserId().isBlank()
				) {

			log.warn("Missing or empty parameters: facilityId={}, sectionCode={}, languageId={}, userId={}, callingFunction={}",
					request.getFacilityId(), request.getSectionCode(), request.getLanguageId(),
					request.getUserId(), request.getCallingFunction());

			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body(new HashMap<>() {{
						put("ErrorCode", "400");
						put("ErrorMessage", "One or more required parameters are missing or empty.");
					}});
		}
		String defaultSort = "SPECIMEN_NO";
		String sortParam = (request.getSort() != null && !request.getSort().isBlank())
				? request.getSort()
				: defaultSort;

		String[] sortParams = sortParam.split(",");
		String sortBy = sortParams[0];
		Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
				? Sort.Direction.DESC
				: Sort.Direction.ASC;

		Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(direction, sortBy));

		Map<String, Object> result = resultEntryService.resultEntryFormInit(request, pageable);

		return ResponseEntity.ok(result);
	}

	@GetMapping("/patient-details/{patientId}/{languageId}")
	public PatientDetailsDTO getPatientDetails(@PathVariable String patientId, @PathVariable String languageId) {
		PatientDetailsDTO patientDetailsDTO = new PatientDetailsDTO();
		return patientDetailsDTO;
	}

    @GetMapping("/patient-details")
    public PatientDetailsDTO getPatientDetails(
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String defaultFacilityId,
            @RequestParam(required = false) String episodeType,
			@RequestParam String userId,
			@RequestParam String sectionCode) {
        return resultEntryService.postQueryPatientDetails(specimenNo, facilityId, languageId, defaultFacilityId, episodeType, userId, sectionCode);
    }

	@GetMapping("/investigation-details")
	public ResponseEntity<InvestigationDetailsDTO> getInvestigationDetails(
			@RequestParam(required = false) String specimenNo,@RequestParam(required = false) String languageId, @RequestParam("userId")String userId,@RequestParam(value = "callingFunction", required = false) String callingFunction, @RequestParam(required = false) String wsNo)
			throws IOException, InterruptedException {
		if(Variables.FRF.equals(callingFunction) ||Variables.SECOND_LEVEL_REVIEW.equals(callingFunction))
		{
			return ResponseEntity.ok(resultEntryService.getFirstLevelReviewInvestigationDetails(specimenNo,languageId,userId, wsNo));
		}
		return ResponseEntity.ok(resultEntryService.getInvestigationDetails(specimenNo,languageId, userId, wsNo));
	}

	@GetMapping("/previous-result/{specimenNo}/{patientId}")
	public ViewPreviousResultDTO getPreviousResult(@PathVariable String specimenNo, @PathVariable String patientId) {
		ViewPreviousResultDTO patientResults =  new ViewPreviousResultDTO();
		return patientResults;
	}

	/**
	 * Gets groupcode.
	 *
	 * @param facilityId  the facility id
	 * @param sectionCode  the section code
	 * @param userId the user id
	 * @return the list of groupcode
	 * @throws IOException the io exception
	 * @throws InterruptedException the interrupted exception
	 */
	@GetMapping("/group-code")
	public List<Map<String, Object>> getWorkGroupCode(@RequestParam(required = false) String facilityId,
													  @RequestParam(required = false) String sectionCode,
													  @RequestParam(required = false) String userId,
													  @RequestParam(required = false) String languageId) throws IOException, InterruptedException {
		List<Map<String, Object>> getListOfWorkGroupCode = null;
		if (userId != null) {
			getListOfWorkGroupCode = resultEntryService.getListOfWorkGroupCode(facilityId, sectionCode, userId, languageId);
		} else {
            log.warn("Invalid userId received: {}", userId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
                    "User ID cannot be null or blank.");
        }
		if (getListOfWorkGroupCode.isEmpty()) {
			log.warn("No Work Group Codes found for facilityId: {}, sectionCode: {}", facilityId, sectionCode);
		} else {
			log.info("Successfully fetched Work Group Codes: {}", getListOfWorkGroupCode);
		}
		return getListOfWorkGroupCode;
	}

	/**
	 * Gets history marker.
	 *
	 * @param facilityId  the facility id
	 * @param languageId  the language id
	 * @return the list of history marker
	 * @throws IOException          the io exception
	 * @throws InterruptedException the interrupted exception
	 */
	@GetMapping("/histology-marker")
	public List<Map<String, Object>> getHistologyMarker(@RequestParam(required = false) String facilityId,
														@RequestParam(required = false) String languageId) throws IOException, InterruptedException {
		List<Map<String, Object>> getHistologyMarker = null;
		if (facilityId != null) {
			getHistologyMarker = resultEntryService.getListOfHistologyMarker(facilityId, languageId);
		} else {
			if (facilityId == null || facilityId.isBlank()) {
				log.warn("Invalid facilityId received: {}", facilityId);
				throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
						"Facility ID cannot be null or blank.");
			}
		}
		return getHistologyMarker;
	}

	/**
	 * Gets category fields.
	 *
	 * @param facilityId  the facility id
	 * @param sectionCode the section code
	 * @param languageId  the language id
	 * @return the category fields
	 * @throws IOException          the io exception
	 * @throws InterruptedException the interrupted exception
	 */
	@GetMapping("/categoryFields")
	public List<Map<String, Object>> getFilteredCategories(@RequestParam(required = false) String facilityId,
														   @RequestParam(required = false) String sectionCode, @RequestParam(required = false) String languageId) {

		log.info("Fetching filtered categories for facilityId: {}, sectionCode: {}, languageId: {}", facilityId,
				sectionCode, languageId);

		List<Map<String, Object>> listOfCategoriesCode = resultEntryService.getFilteredCategories(facilityId,
				sectionCode, languageId);
		log.info("Filtered categories fetched successfully for facilityId: {}", facilityId);
		return listOfCategoriesCode;
	}

	@GetMapping("/previousSpecimenHistory")
	public ResponseEntity<Map<String, Object>> getPreviousSpecimenHistory(
			@RequestParam(required = false) String patientId,
			@RequestParam(required = false) String specimenNo,
			@RequestParam(required = false) String facilityId,
			@RequestParam(required = false) String languageId,
			@RequestParam(required = false) String sectionCode) {
		log.info("Received request for clinical history with specimenId: {}, patientId: {}, languageId: {}, sectionCode: {}",
				specimenNo, patientId, languageId, sectionCode);
		Map<String, Object> clinicalHistory = resultEntryService.getPreviousSpecimenHistory(patientId, specimenNo, facilityId, languageId, sectionCode);
		return ResponseEntity.ok(clinicalHistory);
	}

    @GetMapping("/clinicalCommentsDescription")
    public ResponseEntity<Map<String, Object>> getClinicalCommentsDescription(
            @RequestParam(required = false) String specimenNo,
			@RequestParam(required = false) String facilityId) {
        log.info("Received request for clinical history with specimenId: {}",specimenNo);
        Map<String, Object> clinicalHistory = resultEntryService.getClinicalCommentsDescription(specimenNo,facilityId);
        return ResponseEntity.ok(clinicalHistory);
    }

	@GetMapping("/clinicalHistory")
	public ResponseEntity<List<Map<String, Object>>> getClinicalHistoryCodeAndDescription(
			@RequestParam(required = false) String specimenNo,
			@RequestParam(required = false) String patientId) {

		log.info("Fetching clinical history for specimenNo: {}", specimenNo);
		List<Map<String, Object>> clinicalHistory = resultEntryService.getClinicalHistoryCodeAndDescription(specimenNo,patientId);
		log.info("Successfully fetched clinical history for specimenNo: {}", specimenNo);
		return ResponseEntity.ok(clinicalHistory);
	}

	@GetMapping("/result-comments")
	public ResponseEntity<List<ListOfResultCommentsDTO>> getListOfResultComments(@RequestParam String sectionCode,
																				 @RequestParam String testCode,
																				 @RequestParam String languageId,
																				 @RequestParam String specimenNo,
																				 @RequestParam(required = false) String searchKeyword) {
		return ResponseEntity.ok(resultEntryService.getListOfResultComments(sectionCode, testCode, languageId, searchKeyword, specimenNo));
	}

	@GetMapping("/getTestDetailsForEyeIcon")
	public ResponseEntity<TestResultDTO> getTestDetailsForEyeIcon(
			@RequestParam String testCode,
			@RequestParam String specimenNumber,
			@RequestParam String facilityId,
			@RequestParam String gender,
			@RequestParam String patientId,
			@RequestParam String groupTestCode,
			@RequestParam String languageId) throws IOException, InterruptedException {

		// Validate parameters
		validateParams(testCode, specimenNumber, facilityId, gender, patientId, groupTestCode);

		// Fetch test details
		TestResultDTO testDetails = resultEntryService.getTestDetailsForEyeIcon(testCode, specimenNumber, facilityId, gender, patientId, groupTestCode, languageId);
		return ResponseEntity.ok(testDetails);
	}

	void validateParams(String... params) throws BusinessException {
		for (String param : params) {
			if (param == null || param.trim().isEmpty()) {
				throw new BusinessException(HttpStatus.NOT_FOUND.value()+"", "Invalid request: Missing or empty parameters.");
			}
		}
	}

	@GetMapping("/result-text-code")
	public ResponseEntity<List<ResultTextCodeDTO>> getTestResult(
			@RequestParam(required = false) String testCode,
			@RequestParam(required = false) String languageId,
			@RequestParam(required = false) String searchKeyword
	) {
		return ResponseEntity.ok(resultEntryService.getTestResult(testCode, languageId, searchKeyword));
	}

	@PostMapping("/numResult-high-low-indicator")
	public Map<String, Object> getHighORLowForTestCode(@RequestParam(required = false) String numResult,
													   @RequestParam(required = false) String testCode,
													   @RequestParam(required = false) String numericPrefix,
													   @RequestParam(required = false) String facilityId,
													   @RequestParam(required = false) String patientId,
													   @RequestParam(required = false) String specimenNumber,
													   @RequestParam(required = false) String userId,
													   @RequestParam(required = false) String sex,
													   @RequestParam(required = false) String age,
													   @RequestParam(required = false) String languageId,
													   @RequestParam(required = false) String callingFunction,
													   @RequestBody List<InvestigationResultDTO> investigationResultDTO

		) throws IOException, InterruptedException {

		if (numResult.startsWith(".")) {
			numResult = "0" + numResult;
		}

		investigationDetailService.handleNumericResult(numResult, testCode, languageId, facilityId, specimenNumber, sex, age, patientId);
		Map<String, Object> getValidationData = resultEntryService.getHighORLowIndicatorBasedOnTestCode(numResult,
				testCode, numericPrefix, facilityId, patientId, specimenNumber, userId, languageId,
				callingFunction, investigationResultDTO);
		return getValidationData;
	}

	@GetMapping("/currentSpecimenHistory")
	public ResponseEntity<List<Map<String, Object>>> getCurrentSpecimenHistory(
			@RequestParam String specimenNo,
			@RequestParam String patientId,
			@RequestParam(required = false) String languageId,
			@RequestParam(required = false) String sectionCode) {

		log.info("Fetching current clinical history for specimenNo: {}", specimenNo);
		List<Map<String, Object>> clinicalHistory = resultEntryService.getCurrentSpecimenHistory(specimenNo,patientId,languageId,sectionCode);
		log.info("Successfully fetched clinical history for specimenNo: {}", specimenNo);
		return ResponseEntity.ok(clinicalHistory);
	}

	@GetMapping("/clinicalHistoryList")
	public ResponseEntity<List<Map<String, String>>> getClinicalTextCodeDescAndText(
			@RequestParam(required = false) String sectionCode,
			@RequestParam(required = false) String languageId) {

		log.info("Received request to fetch clinical text codes, descriptions, and texts for Section Code: {}, Language ID: {}", sectionCode, languageId);
		List<Map<String, String>> response = resultEntryService.getClinicalTextCodeDescAndText(sectionCode, languageId);

		log.info("Returning {} clinical text records", response.size());
		return ResponseEntity.ok(response);
	}

	/**
	 * Gets specimen details.
	 *
	 * @param facilityId  the facility id
	 * @param languageId  the language id
	 * @return the list of specimen details
	 * @throws IOException the io exception
	 * @throws InterruptedException the interrupted exception
	 */
	@GetMapping("/investigation/specimen-details")
	public SpecimenDetailsDTO getSpecimenDetailsForInvestigationTab(@RequestParam(required = false) String specimenNo,
																	@RequestParam(required = false) String facilityId,
																	@RequestParam(required = false) String applicationVersion,
																	@RequestParam(required = false) String userId,
																	@RequestParam(required = false) String languageId,
																	@RequestParam(required = false) String sectionCode,
																	@RequestParam(required = false) String workStationNo,
																	@RequestParam(required = false) String callingFunction) throws IOException, InterruptedException {
		SpecimenDetailsDTO specimenDetailsDTO = new SpecimenDetailsDTO();
		if(workStationNo == null){
			workStationNo = CommonVariables.DEFAULT_WS_NO;
		}
		Map<String, Object> specimenDetailsMap = resultEntryService.fetchSpecimenDetailsForInvestigation(specimenNo,
				facilityId, applicationVersion,userId, sectionCode, languageId, callingFunction, null,workStationNo);
		if(Variables.FIRST_LEVEL_REVIEW.equals(callingFunction) || Variables.SECOND_LEVEL_REVIEW.equals(callingFunction)) {
			specimenDetailsDTO =(SpecimenDetailsDTO) specimenDetailsMap.get("specimenDetailsDTO");
			return  specimenDetailsDTO;
		}

		specimenDetailsDTO.setSpecModifyIndicator(specimenDetailsMap.get("specModifyIndicator") == null ? ""
				: specimenDetailsMap.get("specModifyIndicator").toString());
		specimenDetailsDTO.setSpecimenNo(
				specimenDetailsMap.get("specimenNo") == null ? "" : specimenDetailsMap.get("specimenNo").toString());
		specimenDetailsDTO.setAssignTo(
				specimenDetailsMap.get("assignTo") == null ? "" : specimenDetailsMap.get("assignTo").toString());
		specimenDetailsDTO.setPerformSite(specimenDetailsMap.get("performSiteCode") == null ? ""
				: specimenDetailsMap.get("performSiteCode").toString());
		specimenDetailsDTO.setPriority(
				specimenDetailsMap.get("urgencyIndr") == null ? "" : specimenDetailsMap.get("urgencyIndr").toString());
		specimenDetailsDTO.setSpecimenType(
				specimenDetailsMap.get("specType") == null ? "" : specimenDetailsMap.get("specType").toString());
		specimenDetailsDTO.setSpecimenTypeDesc(specimenDetailsMap.get("specTypeDesc") == null ? ""
				: specimenDetailsMap.get("specTypeDesc").toString());
		Object alertBoxObj = specimenDetailsMap.getOrDefault("alert",null);
		Object orderCompletedAlert = specimenDetailsMap.getOrDefault("orderCompletedAlert", null);
		specimenDetailsDTO.setOrderCompletedAlert(orderCompletedAlert!=null);
		if (alertBoxObj instanceof AlertBoxDTO) {
			specimenDetailsDTO.setAlert((AlertBoxDTO) alertBoxObj);
		}
		String unitNumber = resultEntryService.getUnitNumber(specimenNo, facilityId);
		log.info("Fetched unit number: {}", unitNumber);
		specimenDetailsDTO.setUnitNumber( unitNumber);

		Object totDaysObj = specimenDetailsMap.get("totalDays");
		String registeredDateStr = null;
		if ((String) specimenDetailsMap.get("registeredDate") != null) {
		    registeredDateStr = (String) specimenDetailsMap.get("registeredDate");
		    DateTimeFormatter formatter;
	        LocalDateTime registeredDateTime;

		    if (registeredDateStr.contains(":")) {
		        formatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);
	            registeredDateTime = LocalDateTime.parse(registeredDateStr, formatter);
		    } else {
		        formatter = DateTimeFormatter.ofPattern(DATE_PATTERN);
		        LocalDate registeredDate = LocalDate.parse(registeredDateStr, formatter);
	            registeredDateTime = registeredDate.atStartOfDay();
		    }
	        specimenDetailsDTO.setSpecimenRegistered(registeredDateTime);
		}

		String totDays = (totDaysObj != null) ? String.valueOf(totDaysObj) : "0";
		specimenDetailsDTO.setTotDays(totDays);
		specimenDetailsDTO.setPerformLocation(specimenDetailsMap.get("performSiteDescription") == null ? ""
				: specimenDetailsMap.get("performSiteDescription").toString());
		specimenDetailsDTO.setCategoryCode(specimenDetailsMap.get("categoryCode") == null ? ""
				: specimenDetailsMap.get("categoryCode").toString());
		specimenDetailsDTO.setCategoryNumber(specimenDetailsMap.get("categoryNumber") == null ? ""
				: specimenDetailsMap.get("categoryNumber").toString());
		specimenDetailsDTO.setCategoryYear(specimenDetailsMap.get("categoryYear") == null ? ""
				: specimenDetailsMap.get("categoryYear").toString());
		specimenDetailsDTO.setPriorityYn(
				specimenDetailsMap.get("priorityYn") == null ? "" : specimenDetailsMap.get("priorityYn").toString());
		specimenDetailsDTO.setPrintDraftFlag(
				specimenDetailsMap.get("printDraftFlag") == null ? "N" : specimenDetailsMap.get("printDraftFlag").toString());
		specimenDetailsDTO.setHistologicalMarkerCode(
				specimenDetailsMap.get("histologicalMarkerCode") == null ? "" : specimenDetailsMap.get("histologicalMarkerCode").toString());
		specimenDetailsDTO.setHistologicalMarkerDesc(
				specimenDetailsMap.get("histologicalMarkerDesc") == null ? "" : specimenDetailsMap.get("histologicalMarkerDesc").toString());
		specimenDetailsDTO.setEnablePatientMarkers(helperService.safeCastObjectToString(specimenDetailsMap.get("enablePatientMarkers")));
		return specimenDetailsDTO;
	}

	@GetMapping("/previous-date/{patientId}/{specimenNo}/{facilityId}/{sectionCode}")
	public ResponseEntity<List<Map<String, String>>> getPreviousSpecimenDates(
			@PathVariable String patientId,
			@PathVariable String specimenNo,
			@PathVariable String facilityId,
			@PathVariable String sectionCode,
			@RequestParam("specimenRegisteredDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime specRegdDateTime)
			throws IOException, InterruptedException {
		List<Map<String, String>> specimenDates = resultEntryService.getPreviousSpecimenDates(
				patientId, specimenNo, facilityId, sectionCode, specRegdDateTime);
		return ResponseEntity.ok(specimenDates);
	}
	@GetMapping("/display-previous-result")
	public ResponseEntity<List<Map<String, Object>>> displayPrevResult(@RequestParam(required = false) String specimenNo) throws IOException, InterruptedException {
		return ResponseEntity.ok(resultEntryService.displayPrevResult(specimenNo));
	}

	@GetMapping("/previous-specimen-details")
	public ResponseEntity<List<PreviousSpecimenRecordsDTO>> previousSpecimenRecords(@RequestParam(required = false) String specimenNo,
																					@RequestParam(required = false) String facilityId,
																					@RequestParam(required = false) String patientId,
																					@RequestParam(required = false) String sectionCode,
																					@RequestParam(value = "specimenRegisteredDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime specimenRegisteredDate) throws IOException, InterruptedException {
		return ResponseEntity.ok(resultEntryService.previousSpecimenRecords(patientId, specimenNo, facilityId, sectionCode, specimenRegisteredDate));
	}

	@GetMapping("/IsSpecimenNumberExists")
	public ResponseEntity<Map<String, Boolean>> validateSpecimen(
			@RequestParam String specimenNumber,
			@RequestParam String facilityId,
			@RequestParam String sectionCode,
			@RequestParam String languageId,
			@RequestParam String userId) {

		boolean isValid = resultEntryService.validateSpecimenNumber(specimenNumber, facilityId, sectionCode, languageId, userId);

		return ResponseEntity.ok(Collections.singletonMap("valid", isValid));
	}


	@GetMapping("/past-numeric-results")
	public ResponseEntity<Map<String, Object>> getPastNumericResults(@RequestParam String patientId,
																	 @RequestParam String episodeType,
																	 @RequestParam String testCode,
																	 @RequestParam String sectionCode,
																	 @RequestParam String languageId,
																	 @RequestParam String facilityId) throws IOException, InterruptedException {
		return ResponseEntity.ok(resultEntryService.getPastNumericResultsFormInit(patientId, episodeType, testCode, sectionCode, languageId, facilityId));
	}

	@GetMapping("/previousTestResults")
	public ResponseEntity<List<Map<String, Object>>> getPreviousTestResultData(@RequestParam("specimenNumber") String specimenNo,
																			 @RequestParam("patientId") String patientId,
																			 @RequestParam("facilityId") String facilityId,
																			 @RequestParam("languageId") String languageId,
																			 @RequestParam String sortDirection) throws IOException, InterruptedException {

		// Null checks for the input parameters
		if (specimenNo == null || specimenNo.isEmpty() || "null".equalsIgnoreCase(specimenNo)) {
			return ResponseEntity.ok(Collections.emptyList());
		}
		if (patientId == null || patientId.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (facilityId == null || facilityId.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (languageId == null || languageId.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (sortDirection == null || sortDirection.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}

		// If all parameters are valid, call the service method
		List<Map<String, Object>> previousResults = resultEntryService.getPreviousResult(patientId, specimenNo, facilityId, languageId, sortDirection);
		return ResponseEntity.ok(previousResults);
	}

	@GetMapping("/previousTestResultsComments")
	public ResponseEntity<Map<String, Object>> getPreviousTestResultComments(
			@RequestParam("specimenNumber") String specimenNo, @RequestParam("patientId") String patientId,
			@RequestParam("facilityId") String facilityId, @RequestParam("languageId") String languageId,
			@RequestParam(value = "sortDirection", required = false) String sortDirection, @RequestParam("testCode") String testCode)
			throws IOException, InterruptedException {

		// Null checks for the input parameters
		if (specimenNo == null || specimenNo.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (patientId == null || patientId.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (facilityId == null || facilityId.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (languageId == null || languageId.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}
		if (testCode == null || testCode.isEmpty()) {
			return ResponseEntity.badRequest().body(null);
		}

		// If all parameters are valid, call the service method
		Map<String, Object> previousResultDTO = resultEntryService.getPreviousResultComments(patientId,
				specimenNo, facilityId, languageId, sortDirection, testCode);
		return ResponseEntity.ok(previousResultDTO);
	}

	@GetMapping("graphPastNumericResult")
	public GraphPastNumericResultDTO getGraphPastNumericResult(@RequestParam String patientId,
															   @RequestParam String episodeType,
															   @RequestParam String testCode,
															   @RequestParam String sex,
															   @RequestParam String age,
															   @RequestParam String sectionCode,
															   @RequestParam String languageId,
															   @RequestParam String facilityId) throws IOException, InterruptedException {
		return resultEntryService.getGraphPastNumericResult(patientId, episodeType, testCode, sex, age, sectionCode, languageId, facilityId);
	}


	@GetMapping("/text-code")
	public ResponseEntity<List<ResultTextCodeDTO>> getTextCodeForPreviousResult(@RequestParam(required = false) String specimenNo,
																@RequestParam(required = false) String patientId,
																@RequestParam(required = false) String operatingFacilityId,
																@RequestParam(required = false) String groupTestCode,
																@RequestParam(required = false) String testCode,
																@RequestParam(required = false) String userId,
																@RequestParam(required = false) String languageId, @RequestParam(required = false) String wsNo){
		return ResponseEntity.ok(resultEntryService.getTextCodeForPreviousResult(specimenNo, patientId, operatingFacilityId, groupTestCode, testCode,userId, languageId, wsNo));
	}
	
	/**
	 * Gets user marker for specimen.
	 *
	 * @param facilityId  the facility id
	 * @param languageId  the language id
	 * @return the list of user marker for specimen
	 * @throws IOException          the io exception
	 * @throws InterruptedException the interrupted exception
	 */
	@GetMapping("/user-marker")
	public ResponseEntity<List<Map<String, Object>>> getUserMarkerCode(
			@RequestParam(required = true) String facilityId, @RequestParam(required = true) String languageId)
			throws IOException, InterruptedException {
		List<Map<String, Object>> userMarker = null;
		if (facilityId != null) {
			userMarker = resultEntryService.getAllUsersMarker(facilityId, languageId);
		} else {
			log.warn("Invalid facilityId received: {}", facilityId);
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					"Facility ID cannot be null or blank.");
		}
		return ResponseEntity.ok(userMarker);
	}
	@GetMapping("/modification-reason-code")
	public ResponseEntity<Map<String, Object>> getModificationReasonCodeDetails(
			@RequestParam(required = false) String languageId,
			@RequestParam(required = false) String searchKey) throws IOException, InterruptedException {

		return ResponseEntity.ok(resultEntryService.getModificationReasonCodeDetails(languageId,searchKey));
	}

	@GetMapping("/get-images")
	public ResponseEntity<List<TestCodeImageResponseDTO> > getImages(@RequestParam String specimenNo,
																	 @RequestParam String facilityId,
																	 @RequestParam String patientId,
																	 @RequestParam String sectionCode,
																	 @RequestParam boolean modifyKeyIsEnable) throws IOException {

		if ("null".equalsIgnoreCase(specimenNo) || specimenNo == null || specimenNo.isEmpty() || "null".equalsIgnoreCase(facilityId) || facilityId == null || facilityId.isEmpty() || "null".equalsIgnoreCase(patientId) || patientId == null || patientId.isEmpty() || "null".equalsIgnoreCase(sectionCode) || sectionCode == null || sectionCode.isEmpty()) {
			throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "All parameters are required.");
		}
		List<TestCodeImageResponseDTO> getImagesForSpecimen = resultEntryImageService.getImages(specimenNo, facilityId, patientId, sectionCode, modifyKeyIsEnable);
		return ResponseEntity.ok(getImagesForSpecimen);
	}

	@GetMapping("/informed-by")
	public List<Map<String, Object>> getNotifyByUser(@RequestParam(required = false) String facilityId,
													 @RequestParam(required = false) String languageId) {
        return resultEntryService.getListOfNotifyByUser(facilityId, languageId);
	}

	@GetMapping("/informed-to")
	public List<Map<String, Object>> getNotifyToUser(@RequestParam(required = false) String languageId) {
        return resultEntryService.getListOfNotifyToUser(languageId);
	}

	@GetMapping("/notify-text-codes")
	public List<Map<String, Object>> getNotifyTextCodes(@RequestParam(required = false) String sectionCode,@RequestParam(required = false) String languageId) {
        return resultEntryService.getListOfNotifyTextCodes(sectionCode,languageId);
	}

	@GetMapping("/notify")
	public List<NotifyRecord> getNotifyRecords(
			@RequestParam String specimenNo,
			@RequestParam String languageId,
			@RequestParam(required = false) String dateFormat,
			@RequestParam String userId,
			@RequestParam String sectionCode
	) {
		return resultEntryService.getNotifyRecords(specimenNo, languageId, dateFormat, userId, sectionCode);
	}

	@PostMapping("/confirm-notify")
	public ResponseEntity<Map<String, String>> validateNotify(
			@RequestBody List<NotifyRecord> notifyRecords,
			@RequestParam String languageId,
			@RequestParam String facilityId,
			@RequestParam(required = false) String dateTimeFormat) {

		resultEntryService.validateNotifyResult(notifyRecords, languageId, facilityId, dateTimeFormat);
		Map<String, String> result = new HashMap<>();
		result.put("message", "success");
		return ResponseEntity.ok(result);
	}

	@PostMapping("/request")
	public ResponseEntity<Map<String, Object>> requestSpecimen(@RequestBody WorkloadRequestWrapperDTO requestWrapper, @RequestParam(required = false) String callingFunction) {

		if(requestWrapper.getWsNo() == null){
			requestWrapper.setWsNo(CommonVariables.DEFAULT_WS_NO);
		}
		resultEntryService.updatePriorityStatus(requestWrapper);
		Map<String, Object> specimenDetails = resultEntryService.requestSpecimen(requestWrapper,callingFunction);
		return ResponseEntity.ok(specimenDetails);

	}


	/**
	 * Retrieves the "Who Done It" document link for the given specimen.
	 *
	 * @param specimenNumber The specimen number to search for.
	 * @param languageId     The language identifier for error messages.
	 * @param userId         The user ID requesting the document.
	 * @param facilityId     The facility ID where the specimen is processed.
	 * @param sectionCode    The section code related to the specimen.
	 * @return The document link as a {@link ResponseEntity} containing a string.
	 * @throws IOException           If an I/O error occurs while retrieving the document.
	 * @throws InterruptedException  If the operation is interrupted.
	 * @throws BusinessException     If the specimen number is invalid or access is denied.
	 */
	@GetMapping("/whoDoneItDocumentUrl")
	public ResponseEntity<String> getWhoDoneItDocumentLinkForResultEntry(
			@RequestParam String specimenNumber,
			@RequestParam String languageId,
			@RequestParam String userId,
			@RequestParam String facilityId,
			@RequestParam String sectionCode)
			throws IOException, InterruptedException {

		// Validate request parameters
		validateRequestParams(specimenNumber, "specimenNumber");
		validateRequestParams(languageId, "languageId");
		validateRequestParams(userId, "userId");
		validateRequestParams(facilityId, "facilityId");
		validateRequestParams(sectionCode, "sectionCode");

		String documentLink = resultEntryService.whenValidateItemForWhoDoneIt(
				specimenNumber, languageId, userId, facilityId, sectionCode);

		return ResponseEntity.ok(documentLink);
	}

	/**
	 * Validates a request parameter to ensure it is not null or empty.
	 *
	 * @param paramValue The value of the parameter.
	 * @param paramName  The name of the parameter (for logging and error messages).
	 * @throws BusinessException If the parameter is null or empty.
	 */
    void validateRequestParams(String paramValue, String paramName) {
		if (paramValue == null || paramValue.trim().isEmpty()) {
			log.error("Validation failed: {} is missing or empty.", paramName);
			throw new BusinessException("ERROR_MISSING_PARAM", paramName + " cannot be null or empty.");
		}
	}

	@GetMapping("/validate-numeric-prefix")
	public ResponseEntity<Void> validateNumericPrefix(
			@RequestParam String numericPrefix,
			@RequestParam String testCode,
			@RequestParam String languageId) throws IOException, InterruptedException {

		resultEntryService.validateNumericPrefix(numericPrefix, testCode, languageId);
		return ResponseEntity.noContent().build();

	}

	@GetMapping("/validate-result-comment")
	public ResponseEntity<Void> validateResultComment(
			@RequestParam String testCode,
			@RequestParam String commentCode,
			@RequestParam String sectionCode,
			@RequestParam String languageId,
			@RequestParam List<String> selectedComments) {

		resultEntryService.validateResultComment(testCode, commentCode, sectionCode, languageId, selectedComments);
		return ResponseEntity.noContent().build();

	}
	@GetMapping("/work-group-validate")
	public ResponseEntity<Map<String, Object>> validateWorkGroup(
			@RequestParam String facilityId,
			@RequestParam String userId,
			@RequestParam String sectionCode,
			@RequestParam String workGrpCode,
			@RequestParam String languageId) throws IOException, InterruptedException {

		validateRequestParams(facilityId, "facilityId");
		validateRequestParams(userId, "userId");
		validateRequestParams(sectionCode, "sectionCode");
		validateRequestParams(workGrpCode, "workGrpCode");
		validateRequestParams(languageId, "languageId");
		resultEntryService.whenValidateControlBlk(facilityId,userId,sectionCode,workGrpCode,languageId);
		Map<String, Object> response = new HashMap<>();
		response.put("message", "Validation passed");
		return ResponseEntity.ok(response);
	}

	@GetMapping("result-BySpecimenNo/{facilityId}/{userId}/{performSiteCode}/{languageId}/{specimenNo}/{workGroupCode}")
	public ResponseEntity<Map<String, Object>> getResultBySpecimenNo(@PathVariable String facilityId,
																	 @PathVariable String userId, @PathVariable String performSiteCode, @PathVariable String languageId,
																	 @PathVariable String specimenNo, @PathVariable String workGroupCode, @RequestParam(required = false) String callingFunction, @RequestParam(required = false) String applicationVersion,
																	 @RequestParam String workStationNo	) throws IOException, InterruptedException {

		if(workStationNo == null){
			workStationNo = CommonVariables.DEFAULT_WS_NO;
		}

		Map<String, Object> result = resultEntryService.searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId,
				specimenNo, workGroupCode, callingFunction, applicationVersion, workStationNo);
		return ResponseEntity.ok(result);
	}

	/**
	 * API to handle close click action in the comment section.
	 *
	 * @param resultCommentDTO the comment details from the client
	 * @return a map with updated comment details
	 */
	@PostMapping("/comments/close")
	public ResponseEntity<Map<String, Object>> closeComment(@RequestBody ResultCommentDTO resultCommentDTO) throws IOException, InterruptedException {
		Map<String, Object> result = resultEntryService.whenClickCloseInComment(resultCommentDTO);
		return ResponseEntity.ok(result);
	}





	/**
	 * Endpoint to handle close button action in modify form.
	 *
	 * @param clinicalDescription optional clinical description
	 * @param code                optional code
	 * @param callingForm         name of the calling form
	 * @param userId              user ID
	 * @param languageId          language ID
	 * @param specimenNo          specimenNo
	 * @param facilityId          faciltyId
	 * @return response map with hold button status and sequence number
	 */
	@GetMapping("/modify/close")
	public ResponseEntity<List<Map<String, Object>>> handleCloseButton(
			@RequestParam String clinicalDescription,
			@RequestParam String code,
			@RequestParam String callingForm,
			@RequestParam String userId,
			@RequestParam String languageId,
			@RequestParam (required = false) String specimenNo,
	        @RequestParam (required = false) String facilityId) throws IOException, InterruptedException {
		validateRequestParams(userId, "userId");
		validateRequestParams(languageId, "languageId");
		validateRequestParams(callingForm, "callingForm");

		List<Map<String, Object>> response = resultEntryService.handleCloseButtonInModify(
				clinicalDescription, code, callingForm, userId, languageId,specimenNo,facilityId);

		return ResponseEntity.ok(response);
	}

	/**
	 * Validates a notification text code based on section and language context.
	 *
	 * This endpoint checks whether the specified {@code notifyTextCode} is valid within the given
	 * {@code sectionCode} and {@code languageId}. It delegates validation to the service layer, and
	 * returns the outcome as a response message.
	 *
	 * @param notifyTextCode the notification text code to validate
	 * @param sectionCode the code representing the section context of the notification
	 * @param languageId the identifier of the language for localized processing
	 * @return a map containing a key {@code message} with the result of the validation
	 * (e.g., success or error message)
	 */
	@GetMapping("/validateNotifyCode")
	public Map<String, String> validateNotifyCode(
			@RequestParam String notifyTextCode,
			@RequestParam String sectionCode,
			@RequestParam String languageId) {
		String message = resultEntryErrorService.handleNotifyCodeError(notifyTextCode, sectionCode, languageId);
		Map<String, String> result = new HashMap<>();
		result.put("message", message);
		return result;
	}


	/**
	 * Validates the "notifyTo" parameter using provided details.
	 *
	 * This endpoint checks whether the provided {@code notifyTo} value is valid in the context of the
	 * given {@code notifyBy}, {@code facilityId}, and {@code languageId}. It returns a message indicating
	 * the outcome of the validation.
	 *
	 * @param notifyBy   the sender of the notification (optional)
	 * @param notifyTo   the recipient of the notification (optional)
	 * @param facilityId the ID of the facility
	 * @param languageId the language identifier for error messages
	 * @return a map containing a key {@code message} with the result of the validation
	 */
	@GetMapping("/validateNotifyTo")
	public Map<String, String> validateNotifyTo(
			@RequestParam(required = false) String notifyBy,
			@RequestParam(required = false) String notifyTo,
			@RequestParam String facilityId,
			@RequestParam String languageId) {
		String message = resultEntryErrorService.handleNotifyToError(notifyBy, notifyTo, facilityId, languageId);
		Map<String, String> result = new HashMap<>();
		result.put("message", message);
		return result;
	}


	/**
	 * Validates the "notifyBy" parameter using the provided details.
	 *
	 * This endpoint checks whether the provided {@code notifyBy} value is valid in the context of the
	 * specified {@code notifyTo}, {@code facilityId}, and {@code languageId}. It returns a message
	 * indicating the result of the validation.
	 *
	 * @param notifyBy   the sender of the notification (optional)
	 * @param notifyTo   the recipient of the notification (optional)
	 * @param facilityId the ID of the facility
	 * @param languageId the language identifier for error messages
	 * @return a map containing a key {@code message} with the result of the validation
	 */
	@GetMapping("/validateNotifyBy")
	public Map<String, String> validateNotifyBy(
			@RequestParam(required = false) String notifyBy,
			@RequestParam(required = false) String notifyTo,
			@RequestParam String facilityId,
			@RequestParam String languageId) {
		String message = resultEntryErrorService.handleNotifyByError(notifyBy, notifyTo, facilityId, languageId);
		Map<String, String> result = new HashMap<>();
		result.put("message", message);
		return result;
	}


	/**
	 * Validates the result text for the provided resultTextCode, testCode, and languageId.
	 *
	 * This endpoint checks whether the provided {@code resultTextCode} is valid for the given
	 * {@code testCode} and {@code languageId}. It returns a message indicating the result
	 * of the validation.
	 *
	 * @param resultTextCode the result text code to validate
	 * @param testCode       the test code associated with the result text
	 * @param languageId     the language identifier for error messages
	 * @return a map containing a key {@code message} with the result of the validation
	 */
	@GetMapping("/validateResultText")
	public Map<String, String> validateResultText(
			@RequestParam String resultTextCode,
			@RequestParam String testCode,
			@RequestParam String languageId) {
		String message = resultEntryErrorService.handleResultTextError(resultTextCode, testCode, languageId);
		Map<String, String> result = new HashMap<>();
		result.put("message", message);
		return result;
	}


	/**
	 * Validates a list of result text codes for duplicates.
	 *
	 * This endpoint checks whether the provided list of {@code resultTextCodes} contains
	 * any duplicate values. If duplicates are found, it throws a {@code BusinessException}
	 * with a localized error message; otherwise, it returns a success message.
	 *
	 * @param resultTextCodes list of result text codes to validate
	 * @param languageId      the language identifier used for error messages
	 * @return a map containing a key {@code message} with the validation result
	 */
	@PostMapping("/checkDuplicateResultTextCodes")
	public Map<String, String> checkDuplicateResultTextCodes(
			@RequestBody List<String> resultTextCodes,
			@RequestParam String languageId) {
		String message = resultEntryErrorService.checkDuplicateResultTextCodes(resultTextCodes, languageId);
		Map<String, String> result = new HashMap<>();
		result.put("message", message);
		return result;
	}
	/**
	 * Retrieves the long description for the given user marker code.
	 *
	 * @param userMarkerCode the user marker code to lookup
	 * @param facilityId     the operating facility ID
	 * @param languageId     the language ID for localized data
	 * @return a map containing the long description
	 */
	@GetMapping("/validateUserMarkerCode")
	public Map<String, String> validateUserMarkerCode(
			@RequestParam String userMarkerCode,
			@RequestParam String facilityId,
			@RequestParam String languageId) {

		if (!StringUtils.hasText(userMarkerCode)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userMarkerCode is required");
		}

		if (!StringUtils.hasText(facilityId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "facilityId is required");
		}

		if (!StringUtils.hasText(languageId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "languageId is required");
		}
		String longDesc = resultEntryErrorService.getLongDescByUserMarker(userMarkerCode, facilityId, languageId);

		Map<String, String> response = new HashMap<>();
		response.put("longDesc", longDesc);
		return response;
	}
	@PostMapping("/release-button")
	public ResponseEntity<Map<String, Object>> whenButtonPressed(
			@RequestBody SaveTransactionDTO saveTransactionDTO, @RequestParam(required = false) String callingFunction)
			throws IOException, InterruptedException, ParseException {

		if(saveTransactionDTO.getWorkStationNo() == null){
			saveTransactionDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}

		Map<String, Object> response;

		if (Variables.FIRST_LEVEL_REVIEW.equals(callingFunction)) {
			response = levelOneReviewService.whenButtonPressed(saveTransactionDTO, callingFunction);
		} else if (Variables.SECOND_LEVEL_REVIEW.equals(callingFunction)) {
			response = levelTwoReviewService.releaseWhenButtonPressed(saveTransactionDTO, callingFunction);
		} else {
			response = releaseButtonService.whenButtonPressed(saveTransactionDTO, callingFunction);
		}
		return ResponseEntity.ok(response);

	}

	@PostMapping("/upload-images")
	public ResponseEntity<Map<String, String>> uploadImage(
			@RequestParam MultiValueMap<String, MultipartFile> fileMap,
			@RequestParam String userId,
			@RequestParam String specimenNo,
			@RequestParam String facilityId,
			@RequestParam String workStationNo) throws IOException {
		resultEntryImageService.uploadImage(fileMap, specimenNo, facilityId, userId, workStationNo);
		return ResponseEntity.ok(
				Map.of("value", "APP-SM0001 Operation Completed Successfully ...")
		);
	}

	@GetMapping("/view-images")
	public ResponseEntity<byte[]> viewImage(
			@RequestParam String fileName,
			@RequestParam String facilityId,
			@RequestParam String sectionCode) {
		try {
			ImageData imageData = resultEntryImageService.viewImage(fileName, facilityId, sectionCode);
			if (imageData == null) {
				return ResponseEntity.notFound().build();
			}
			return ResponseEntity.ok()
					.contentType(MediaType.parseMediaType(imageData.getContentType()))
					.body(imageData.getData());
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@DeleteMapping("/delete-images")
	public void deleteImage(
			@RequestParam String fileName,
			@RequestParam String facilityId,
			@RequestParam String sectionCode) {
		resultEntryImageService.deleteImage(fileName, facilityId, sectionCode);
	}

	@DeleteMapping("/unlock-specimen")
	public void unlockSpecimen(
			@RequestParam String specimenNo,
			@RequestParam String sectionCode) {
		resultEntryService.unlockSpecimen(specimenNo, sectionCode);
	}
}
