package com.acknowledge.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.acknowledge.constant.Variables;
import com.emlis.common.constant.CommonVariables;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.acknowledge.dto.SpecimenDto;
import com.acknowledge.dto.VerifyRequestDTO;
import com.acknowledge.service.AcknowledgeService;
import com.acknowledge.service.PostQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/acknowledge")
@RequiredArgsConstructor
@Slf4j
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class AcknowledgeController {

  private final AcknowledgeService acknowledgeService;
  private final PostQueryService postQueryService;

    /**
     * Commit form response entity.
     *
     * @param verifyRequest the verify request
     * @return the response entity
     */
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> commitForm(@RequestBody VerifyRequestDTO verifyRequest) {
        if(verifyRequest.getWorkStationNo() == null){
            verifyRequest.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
        }
        acknowledgeService.categoryNumberValidation(verifyRequest);
        String categoryNumber = acknowledgeService.commitFormProc(verifyRequest);
        Map<String, Object> result = new HashMap<>();
        result.put("value", "Generated Category Number: " + categoryNumber);
        return ResponseEntity.ok(result);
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
     */

    @GetMapping("/acknowledge-and-verify/{facilityId}/{userId}/{sectionCode}/{performSiteCode}/{languageId}")
    public ResponseEntity<Map<String, Object>> getAllSpecimensForAcknowledgeAndVerify(
            @PathVariable("facilityId") String facilityId,
            @PathVariable("userId") String userId,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("performSiteCode") String performSiteCode,
            @PathVariable("languageId") String languageId,
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String sort
    ) throws IOException, InterruptedException {

        validateInputs(facilityId, userId, sectionCode,  languageId, page, size, sort);

        // Parse sort parameter
        String[] sortParams = sort.split(",");
        String sortBy = sortParams[0];
        Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

       Map<String, Object> triggerValuesMap =   acknowledgeService.whenListChanged(sectionCode, languageId, userId, facilityId, performSiteCode);
       acknowledgeService.whenValidateItem(sectionCode, facilityId, userId, languageId);

        // Fetch specimens
        Map<String, Object> specimens = acknowledgeService.getAllSpecimensForAcknowledgeAndVerify(
                facilityId, userId, sectionCode, performSiteCode, languageId, pageable);

        log.info("Successfully retrieved {} specimens.", specimens.size());
        specimens.putAll(triggerValuesMap);
        return ResponseEntity.ok(specimens);
    }

    /**
     * Gets specimen details for ack and verify.
     *
     * @param specimenNumber  the specimen number
     * @param facilityId      the facility id
     * @param languageId      the language id
     * @param performSiteCode the perform site code
     * @return the specimen details for ack and verify
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("specimenDetailsForAckAndVerify/{specimenNumber}/{sectionCode}/{facilityId}/{languageId}/{performSiteCode}/{userId}")
    public ResponseEntity<Map<String, Object>> getSpecimenDetailsForAckAndVerify(
            @PathVariable("specimenNumber") String specimenNumber,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("facilityId") String facilityId,
            @PathVariable("languageId") String languageId,
            @PathVariable("performSiteCode") String performSiteCode,
            @PathVariable("userId") String userId,
            @RequestParam(required = false) String workStationNumber
    ) throws IOException, InterruptedException {

        if(workStationNumber == null){
            workStationNumber = CommonVariables.DEFAULT_WS_NO;
        }
        Map<String, Object> specimenDetails = acknowledgeService.getSpecimenDetailsForAckAndVerify(
                specimenNumber, sectionCode, facilityId, languageId, performSiteCode,  userId, workStationNumber
        );
        return ResponseEntity.ok(specimenDetails);
    }

    /**
     * Handles HTTP GET requests to retrieve the category year based on the provided inputs.
     *
     * @param categoryCode the unique identifier for the category.
     * @param sectionCode the code representing the section to which the category belongs.
     * @param languageId the identifier for the language in which the data is requested.
     * @param facilityId the unique identifier for the facility.
     * @return a ResponseEntity containing the category year as a string.
     *         The response status will be HTTP 200 (OK) if successful.
     * @throws com.acknowledge.exception.BusinessException if the input parameters are invalid or if any errors occur while processing.
     */

    @GetMapping("getCategoryYear")
    public ResponseEntity<Map<String, String>> getCategoryYear(
            @RequestParam("categoryCode") String categoryCode,
            @RequestParam("sectionCode") String sectionCode,
            @RequestParam("languageId") String languageId,	
            @RequestParam("facilityId") String facilityId) {
        Map<String, String> categoryYear = acknowledgeService.getCategoryYear(categoryCode, sectionCode, languageId, facilityId);
        return ResponseEntity.ok(categoryYear);
    }

    @GetMapping("insertAnalyzerRequest")
   public void  insertAnalyzerRequest(@RequestParam String facilityId,
                          @RequestParam String specimenNo,
                          @RequestParam String sectionCode,
                          @RequestParam String wsNo) throws IOException{
        if(wsNo==null){
            wsNo = CommonVariables.DEFAULT_WS_NO;
        }
        acknowledgeService.insertAnalyzerRequest(facilityId, specimenNo, sectionCode, wsNo);
    }

    @GetMapping("/validate-assign-user")
    public Map<String, Object> whenValidateItemForAssignTo(
            @RequestParam(required = false) String assignTo,
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String applicationVersion
    ) throws DataAccessException {
        return acknowledgeService.whenValidateItemForAssignTo(assignTo, specimenNo, sectionCode, facilityId, languageId, applicationVersion);
    }

    /**
     * Runs both pre-query and post-query operations when specimen button is pressed
     *
     * @param specimenDto the specimen data transfer object containing all necessary information
     * @return ResponseEntity containing combined results from pre-query and post-query operations
     */
    @PostMapping("/specimen-button")
    public ResponseEntity<Map<String, Object>> whenSpecimenButtonPressed(@RequestBody SpecimenDto specimenDto) throws IOException, InterruptedException {
        log.info("Processing specimen button press for specimen: {}", specimenDto.getSpecimenNo());
        Map<String, Object> result = postQueryService.whenSpecimenButtonPressed(specimenDto);
        return ResponseEntity.ok(result);
    }


    private void validateInputs(String facilityId, String userId, String sectionCode,
                                String languageId, int page, int size, String sort) {
        if (isNullOrEmpty(facilityId) || isNullOrEmpty(userId) || isNullOrEmpty(sectionCode) ||
                 isNullOrEmpty(languageId) || isNullOrEmpty(sort)) {
            throw new IllegalArgumentException("One or more required parameters are missing or blank.");
        }

        if (page < 0) {
            throw new IllegalArgumentException("Page number must be greater than or equal to 0.");
        }

        if (size <= 0) {
            throw new IllegalArgumentException("Size must be greater than 0.");
        }
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }


    @GetMapping("/validate-category-year")
    public ResponseEntity<Map<String, Object>> validateCategoryYear(
            @RequestParam(required = false) String categoryYear,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(required = false) String categoryNumber,
            @RequestParam String languageId) {

        Map<String, Object> response = acknowledgeService.whenValidateCategoryYear(categoryYear, categoryCode, categoryNumber, languageId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate-category-number")
    public ResponseEntity<Map<String, Object>> validateCategoryNumber(
            @RequestParam String facilityId,
            @RequestParam String sectionCode,
            @RequestParam(required = false) String categoryNumber,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(required = false) String categoryYear,
            @RequestParam String languageId) {

        Map<String, Object> response = acknowledgeService.whenValidateCategoryNumber(facilityId, sectionCode, categoryNumber, categoryCode, categoryYear, languageId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category-configuration")
    public Map<String, Object> categoryConfiguration(
            @RequestParam String sectionCode,
            @RequestParam String facilityId,
            @RequestParam String languageId,
            @RequestParam String userId) {

        return acknowledgeService.whenNewRecordInstance(sectionCode, facilityId, languageId, userId);
    }
    @GetMapping("/get-access-type")
    public ResponseEntity<Map<String, Object>> getLocAccessType(
            @RequestParam String sectionCode,
            @RequestParam String facilityId,
            @RequestParam String user) {
        Map<String, Object> result = acknowledgeService.getLocAccessType(sectionCode, facilityId, user);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/acknowledge-and-verifyBySpecimen/{facilityId}/{userId}/{performSiteCode}/{languageId}/{specimenNo}")
    public ResponseEntity<Map<String, Object>> getAllSpecimensForAcknowledgeAndVerify(
            @PathVariable("facilityId") String facilityId,
            @PathVariable("userId") String userId,
            @PathVariable("performSiteCode") String performSiteCode,
            @PathVariable("languageId") String languageId,
            @PathVariable("specimenNo") String specimenNo
    ) throws IOException, InterruptedException {

        // Fetch specimens
        Map<String, Object> specimens = acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen(
                facilityId, userId, performSiteCode, languageId, specimenNo);
        
        acknowledgeService.whenValidateItem(specimens.get("sectionCode").toString(), facilityId, userId, languageId);
        log.info("Successfully retrieved {} specimens.", specimens.size());
        return ResponseEntity.ok(specimens);
    }
}
