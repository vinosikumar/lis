package com.registration.controller;

import com.emlis.common.constant.CommonVariables;
import com.registration.constant.Defaultvalues;
import com.registration.dto.*;
import com.registration.constant.Variables;
import com.registration.exception.BusinessException;
import com.registration.exception.InvalidInputException;
import com.registration.exception.ResourceNotFoundException;
import com.registration.service.PostFormsCommitService;
import com.registration.service.impl.PreInsertHeaderBlkServiceImpl;
import com.registration.service.impl.RegistrationServiceImpl;
import com.registration.service.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for handling registration-related operations.
 * Provides endpoints to search and retrieve registration details.
 */
@Slf4j
@RestController
@RequestMapping("/api/registration")
@RequiredArgsConstructor
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class RegistrationController {

    private final RegistrationService registrationService;
    private final PostFormsCommitService postFormsCommitService;
    private final PopulateOrderTestService populateOrderTestService;
    private final PreInsertDetailBlock preInsertDetailBlock;
    private final PreInsertHeaderBlkServiceImpl preInsertHeaderBlkServiceImpl;
    private final RegistrationServiceImpl registrationServiceImpl;
    private final InsertReflexTestService insertReflexTestService;

    /**
     * Retrieves registration details based on the specimen number and additional parameters.
     *
     * @param specimenNo        The unique identifier for the specimen.
     * @param facilityId        The ID of the facility associated with the specimen.
     * @param applicationVersion The application version of the client making the request.
     * @param languageId        The language ID for localization.
     * @return A map containing the registration details for the given specimen.
     */
    @GetMapping("/searchBySpecimenNo/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/{userId}/{callingForm}")
    public ResponseEntity<Map<String, Object>> searchBySpecimenNo(
            @PathVariable String specimenNo,
            @PathVariable String facilityId,
            @PathVariable String applicationVersion,
            @PathVariable String languageId,
            @PathVariable String userId,
            @PathVariable String callingForm,
            @RequestParam(required = false) String workStationNo
    ) throws IOException, InterruptedException {
        log.info("Received request to search for registration details with specimenNo: {}, facilityId: {}, applicationVersion: {}, languageId: {}",
                specimenNo, facilityId, applicationVersion, languageId);

        if(workStationNo == null) {
            workStationNo = CommonVariables.DEFAULT_WS_NO;
        }

        if (specimenNo == null) {
            log.warn("Invalid specimenNo received: {}", specimenNo);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Invalid specimen number. It cannot be a null or blank");
        }

        if (facilityId == null || facilityId.isBlank()) {
            log.warn("Invalid facilityId received: {}", facilityId);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Facility ID cannot be null or blank.");
        }

        if (applicationVersion == null || applicationVersion.isBlank()) {
            log.warn("Invalid applicationVersion received: {}", applicationVersion);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Application version cannot be null or blank.");
        }

        if (languageId == null || languageId.isBlank()) {
            log.warn("Invalid languageId received: {}", languageId);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Language ID cannot be null or blank.");
        }

        Map<String, Object> registrationDetails = registrationService.getRegistrationDetails(
                facilityId, specimenNo, languageId, applicationVersion, userId, callingForm, workStationNo
        );

        if (registrationDetails.isEmpty()) {
            log.warn("No registration details found for specimenNo: {}, facilityId: {}", specimenNo, facilityId);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "No registration details found for the provided inputs.");
        }

        log.info("Successfully retrieved registration details for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(registrationDetails);

    }



    /**
     * Retrieves registration details based on the specimen number and additional parameters
     * when the "acknowledge" action is performed.
     *
     * This API is specifically designed to handle acknowledgment actions, where clients
     * confirm receipt or review of the registration details.
     *
     * @param specimenNo        The unique identifier for the specimen.
     * @param facilityId        The ID of the facility associated with the specimen.
     * @param applicationVersion The application version of the client making the request.
     * @param languageId        The language ID for localization.
     * @return A map containing the registration details for the given specimen.
     */
    @GetMapping("/searchBySpecimenNoAck/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/{callingForm}")
    public ResponseEntity<Map<String, Object>> searchBySpecimenNoAck(
            @PathVariable String specimenNo,
            @PathVariable String facilityId,
            @PathVariable String applicationVersion,
            @PathVariable String languageId,
            @PathVariable String callingForm
    ) throws IOException, InterruptedException {
        log.info("Received request to search for registration details with specimenNo: {}, facilityId: {}, applicationVersion: {}, languageId: {}",
                specimenNo, facilityId, applicationVersion, languageId);

        if (specimenNo == null) {
            log.warn("Invalid specimenNo received: {}", specimenNo);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Invalid specimen number. It cannot be a null or blank");
        }

        if (facilityId == null || facilityId.isBlank()) {
            log.warn("Invalid facilityId received: {}", facilityId);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Facility ID cannot be null or blank.");
        }

        if (applicationVersion == null || applicationVersion.isBlank()) {
            log.warn("Invalid applicationVersion received: {}", applicationVersion);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Application version cannot be null or blank.");
        }

        if (languageId == null || languageId.isBlank()) {
            log.warn("Invalid languageId received: {}", languageId);
            throw new InvalidInputException(HttpStatus.NOT_FOUND.toString(), "Language ID cannot be null or blank.");
        }

        Map<String, Object> registrationDetails = registrationService.getRegistrationDetailsAck(
                facilityId, specimenNo, languageId, applicationVersion, callingForm);

        if (registrationDetails.isEmpty()) {
            log.warn("No registration details found for specimenNo: {}, facilityId: {}", specimenNo, facilityId);
            throw new ResourceNotFoundException("Error","No registration details found for the provided inputs.");
        }

        log.info("Successfully retrieved registration details for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(registrationDetails);

    }
    
	private static final DateTimeFormatter ISO_IN = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
	private static final DateTimeFormatter OUT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	String reformat(String isoDateTime) {
		return LocalDateTime.parse(isoDateTime, ISO_IN).format(OUT_FMT);
	}

    /**
     * This method handles the submission of a registration request.
     * It calls the submitRegistration service method to process the request and returns a success response.
     *
     * @param registrationRequest The request body containing the registration data.
     * @return A ResponseEntity containing the success message.
     * @throws ParseException 
     */
	@PostMapping("/submitRegistration")
	public ResponseEntity<Map<String, Object>> submitRegistration(
			@RequestBody SubmitRegistrationRequestDTO registrationRequest, @RequestParam String languageId)
			throws IOException, InterruptedException, ParseException {
		log.info("Starting registration submission for request: {}", registrationRequest);
        if(registrationRequest.getWorkStationNo() == null){
            registrationRequest.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
        }
		String recdIso = registrationRequest.getSpecRecdDateTime();
		String collIso = registrationRequest.getSpecColltdDateTime();
		String regdIso = registrationRequest.getSpecRegdDateTime();
		if (recdIso != null && collIso != null) {
			String recdFmt = reformat(recdIso);
			String collFmt = reformat(collIso);
			registrationService.validatespecRecDates(recdFmt, collFmt, languageId);
		}

        registrationService.validateNumericPrefix(registrationRequest.getTestCode(), registrationRequest.getSectionCode(), languageId);
        registrationService.validateNumericResult(registrationRequest.getTestCode(), registrationRequest.getSectionCode(), languageId);
		if (recdIso != null && regdIso != null) {
			String recdFmt = reformat(recdIso);
			String regdFmt = reformat(regdIso);
			registrationService.validateAndCompareDates(regdFmt, recdFmt, languageId);
		}
		List<TestCodesDTO> testCodeLists = registrationRequest.getTestCode();
        registrationService.whenValidateItemTestCode(testCodeLists, languageId);
        registrationService.validateTestCodes(registrationRequest.getTestCode(), languageId);
        registrationService.removeReleasedTestCodesFromRegistration(registrationRequest);
        testCodeLists = registrationRequest.getTestCode();

        if(registrationRequest.getSpecimenNo() != null && !testCodeLists.isEmpty()) {
          registrationService.populateIntervalBlock(testCodeLists, registrationRequest);
        }

		registrationRequest = registrationService.commitFormProc(registrationRequest, languageId);
		Map<String, Object> alertMessageMap = registrationService.postCommitValidation(registrationRequest, languageId);
		Map<String, Object> resultMap = new HashMap<>(alertMessageMap);
		registrationService.submitRegistration(registrationRequest, languageId);
		postFormsCommitService.postFormsCommit(registrationRequest, languageId);
		registrationService.saveVerifyData(registrationRequest, languageId);
		log.info("Registration submitted successfully for request: {}", registrationRequest);
		resultMap.put("value", registrationRequest.getSpecimenNo() + " : Registration submitted successfully");
        resultMap.put("printLabelUrl", registrationRequest.getPrintLabelUrl());
        resultMap.put("printRequestSlipUrl", registrationRequest.getPrintRequestSlipUrl());
		return ResponseEntity.ok(resultMap);
	}


    /**
     * Fetches a list of specimens for acknowledge and verify.
     *
     * @param facilityId      the ID of the facility where specimens are being processed.
     * @param userId          the ID of the user requesting the data.
     * @param sectionCode     the code representing the section of the specimens.
     * @param performSiteCode the code of the site performing the process.
     * @param languageId      the ID of the language for localization.
     * @param page            the page number for pagination (default is 0).
     * @param size            the number of records per page for pagination (default is 10).
     * @param sort            the sort parameter in the format "field,direction" (e.g., "PATIENT_ID,desc").
     * @return a {@link ResponseEntity} containing the list of specimens or an error message in case of failure.
     *
     * Logs detailed information about the request and errors, if any. Handles exceptions gracefully with proper HTTP responses.
     *
     * @throws IOException        if an I/O error occurs during data retrieval.
     * @throws InterruptedException if the request is interrupted during execution.
     * @throws ParseException 
     */

    @GetMapping("/acknowledge-and-verify/{facilityId}/{userId}/{sectionCode}/{performSiteCode}/{languageId}")
    public ResponseEntity<List<Map<String, Object>>> getAllSpecimensForAcknowledgeAndVerify(
            @PathVariable("facilityId") String facilityId,
            @PathVariable("userId") String userId,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("performSiteCode") String performSiteCode,
            @PathVariable("languageId") String languageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String sort
    ) throws IOException, InterruptedException, ParseException {

        // Parse sort parameter
        String[] sortParams = sort.split(",");
        String sortBy = sortParams[0];
        Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        // Fetch specimens
        List<Map<String, Object>> specimens = registrationService.getAllSpecimensForAcknowledgeAndVerify(
                facilityId, userId, sectionCode, performSiteCode, languageId, pageable);

        log.info("Successfully retrieved {} specimens.", specimens.size());
        return ResponseEntity.ok(specimens);

    }

    /**
     * Retrieves the description of a specimen based on its type and language ID.
     *
     * @param specimenTypeCode the code representing the type of the specimen
     * @param languageId the ID of the language for the description
     * @return a string containing the specimen description for the given type and language
     */
    @GetMapping("/getSpecimenDescription/{specimenTypeCode}/{languageId}")
    public String getSpecimenDescription(@PathVariable String specimenTypeCode, @PathVariable String languageId) {
        return registrationService.getSpecimenDescription(specimenTypeCode, languageId);
    }

    @GetMapping("/previous-date/{patientId}/{specimenNo}/{facilityId}/{sectionCode}")
    public ResponseEntity<List<Map<String, String>>> getPreviousDateForPatient(
            @PathVariable String patientId,
            @PathVariable String specimenNo,
            @PathVariable String facilityId,
            @PathVariable String sectionCode,
            @RequestParam("specimenRegisteredDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime specRegdDateTime) {
        return ResponseEntity.ok(registrationService.getPreviousDateForPatient(patientId, specimenNo, facilityId, sectionCode, specRegdDateTime));
    }

    @GetMapping("/specimen-details/{specimenNo}")
    public ResponseEntity<Map<String, String>> getSpecimenDetailsForResultEntry(@PathVariable Long specimenNo){
        return ResponseEntity.ok(registrationService.getSpecimenDetailsForResultEntry(specimenNo));
    }

    @GetMapping("/get-color-code/{specimenNo}/{patientId}/{testCode}/{facilityId}")
    public ResponseEntity<Map<String, String>> getRequestDetailStatus(@PathVariable String specimenNo, @PathVariable String patientId, @PathVariable String testCode, @PathVariable String facilityId){
        return ResponseEntity.ok(registrationService.getRequestDetailStatus(specimenNo, patientId, testCode, facilityId));
    }

    @GetMapping("/checkTestCodeStatus")
    public ResponseEntity<List<Map<String, Object>>> populateOrderTests(
        @RequestParam String orderId,
        @RequestParam String orderTypeCode,
        @RequestParam String sectionCode,
        @RequestParam String languageId,
        @RequestParam String facilityId,
        @RequestParam String applicationVersion,
        @RequestParam String testCode)
        throws IOException, InterruptedException {
        List<Map<String, Object>> response = populateOrderTestService.populateOrderTests(
            orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion,
            testCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/checkPromtResultStatus")
    public ResponseEntity<Map<String, String>> checkPromtResultAndDateStatus(
        @RequestParam String testCode, @RequestParam String languageId, @RequestParam String numericResult) {
        return ResponseEntity.ok(registrationService.checkPromtResultAndDateStatus(testCode,languageId,numericResult));
    }

    @GetMapping("/validate-perform-site")
    public ResponseEntity<String> validatePerformSite(
            @RequestParam String facilityId,
            @RequestParam String languageId,
            @RequestParam String sectionCode,
            @RequestParam(required = false) String performSiteCode,
            @RequestParam String userId) throws IOException, InterruptedException {
        String processedPerformSiteCode = (performSiteCode == null || performSiteCode.isBlank()) ? null : performSiteCode;
        registrationService.whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, processedPerformSiteCode, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/update-billed-yn")
    public ResponseEntity<String> updateOrderLineBilledYn(
            @RequestParam String orderId,
            @RequestParam String orderTypeCode,
            @RequestParam String testCode,
            @RequestParam String billedYn,
            @RequestParam String stat,
            @RequestParam String applicationVersion) {

        String result = insertReflexTestService.updateOrderLineBilledYn(orderId, orderTypeCode, testCode, billedYn, stat, applicationVersion);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/past-dates/{patientId}/{specimenNo}/{sectionCode}")
    public ResponseEntity<List<Map<String, String>>> getPreviousDate(
            @PathVariable String patientId,
            @PathVariable String specimenNo,
            @PathVariable String sectionCode,
            @RequestParam("specimenRegisteredDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime specRegdDateTime) {
        return ResponseEntity.ok(registrationService.previousDate(patientId,specimenNo,sectionCode,specRegdDateTime));
    }

    @GetMapping("/specimen-type-desc")
    public ResponseEntity<Map<String,Object>> getSpecimenTypeDesc(@RequestParam String specimenTypeCode,@RequestParam String languageId) {
        return ResponseEntity.ok(registrationService.getSpecimenTypeDesc(specimenTypeCode,languageId));
    }
    @PostMapping("/print-label")
    public ResponseEntity<String> printLabel(@RequestBody PrintLabelRequestDTO printLabelRequestDTO) throws IOException, InterruptedException {
        log.info("Received request to print label for specimenNo: {}", printLabelRequestDTO);
        String specimenNo = printLabelRequestDTO.getSpecimenNo();
        String facilityId = printLabelRequestDTO.getFacilityId();
        String languageId = printLabelRequestDTO.getLanguageId();
        String userId = printLabelRequestDTO.getUserId();
        String sourceCode = printLabelRequestDTO.getSourceCode();
        String sourceType = printLabelRequestDTO.getSourceType();
        String wsNo = printLabelRequestDTO.getWsNo()!=null?printLabelRequestDTO.getWsNo():CommonVariables.DEFAULT_WS_NO;
        List<TestCodesDTO> testCodes = printLabelRequestDTO.getTestCodes();
        String sectionCode = printLabelRequestDTO.getSectionCode();
        if (specimenNo == null || specimenNo.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid specimen number. It cannot be a null or blank");
        }
        if (facilityId == null || facilityId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid facility ID. It cannot be a null or blank");
        }
        if (languageId == null || languageId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid language ID. It cannot be a null or blank");
        }
        if (userId == null || userId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid user ID. It cannot be a null or blank");
        }
        if (sectionCode == null || sectionCode.isBlank()) { 
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),
                    "Invalid section code. It cannot be a null or blank");
        }
        return ResponseEntity.ok(
                registrationService.runC("rlrspclb", "P", 1, testCodes!=null ? testCodes.get(0).getTestCode() : null, facilityId, sectionCode, sourceType, sourceCode, userId, specimenNo, languageId, wsNo));
    }


    /**
     * Checks if the user has access to confidential test results based on calling form and test configuration.
     *
     * @param callingForm the form from which the request originates (e.g., RESULT, FRF, SRF)
     * @param userId      the user identifier
     * @param testCode    the test code
     * @param sectionCode the section code
     * @param facilityId  the facility identifier
     * @param languageId  the language identifier for error messages
     * @throws DataAccessException if database access fails
     * @throws BusinessException   if access is denied due to confidentiality rules
     */
    @GetMapping("/validateTestCode")
    public void checkConfidentialAccess(
            @RequestParam("callingForm") String callingForm,
            @RequestParam ("userId") String userId,
            @RequestParam ("testCode") String testCode,
            @RequestParam ("sectionCode") String sectionCode,
            @RequestParam("facilityId") String facilityId,
            @RequestParam ("languageId") String languageId
    ) throws DataAccessException, BusinessException {
        registrationService.checkConfidentialAccess(callingForm, userId, testCode, sectionCode, facilityId, languageId);
    }
}
