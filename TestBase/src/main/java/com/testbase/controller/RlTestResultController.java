package com.testbase.controller;

import com.emlis.common.constant.CommonVariables;
import com.testbase.dto.CheckResultCommentDTO;
import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestResultDTO;
import com.testbase.model.RlTestResult;
import com.testbase.service.RlTestResultService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing RLTestResult.
 */
@RestController
@RequestMapping("/api/rl-test-results")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class RlTestResultController {

    private final RlTestResultService rlTestResultService;

    public RlTestResultController(RlTestResultService rlTestResultService) {
        this.rlTestResultService = rlTestResultService;
    }

    /**
     * POST  /rl-test-results : Create a new RLTestResult.
     */
    @PostMapping
    public ResponseEntity<RlTestResultDTO> createRLTestResult(@RequestBody RlTestResultDTO rlTestResultDTO) {

        if(rlTestResultDTO.getModifiedAtWsNo() == null || rlTestResultDTO.getAddedAtWsNo() == null){
            rlTestResultDTO.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            rlTestResultDTO.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        RlTestResultDTO result = rlTestResultService.create(rlTestResultDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * GET  /rl-test-results : Get all the RLTestResults.
     */
    @GetMapping
    public Iterable<RlTestResultDTO> getAllRLTestResults() {
        return rlTestResultService.findAll();
    }

    @GetMapping("/getTestDetailsForEyeIcon")
    public ResponseEntity<TestResultDTO> getTestDetailsForEyeIcon(@RequestParam String testCode,
                                                                  @RequestParam String specimenNumber,
                                                                  @RequestParam String facilityId,
                                                                  @RequestParam String sex,
                                                                  @RequestParam String age,
                                                                  @RequestParam String groupTestCode,
                                                                  @RequestParam String languageId) throws IOException, InterruptedException {
        return ResponseEntity.ok(rlTestResultService.getTestDetailsForEyeIcon(testCode, specimenNumber, facilityId, sex, age, groupTestCode, languageId));
    }

    @GetMapping("/previousTestDetails")
    public ResponseEntity<List<Map<String, Object>>> getPreviousTestDetails(
            @RequestParam String specimenNumber,
            @RequestParam String patientId,
            @RequestParam String facilityId,
            @RequestParam String sortDirection) { // Default to 'asc'


        // Validate required parameters (basic validation)
        if (specimenNumber.isBlank() || patientId.isBlank() || facilityId.isBlank()) {
            return ResponseEntity.badRequest().body(Collections.singletonList(
                    Map.of("error", "specimenNumber, patientId, and facilityId are required and cannot be empty")));
        }

        // Call service method
        List<Map<String, Object>> results = rlTestResultService.getPreviousTestResultDetails(
                specimenNumber, patientId, facilityId, sortDirection.toLowerCase());

        return ResponseEntity.ok(results);
    }

	@GetMapping("/testCode/previous-comments")
	public ResponseEntity<Map<String, Object>> getPreviousTestDetailCommentsByTestCode(
			@RequestParam String specimenNumber, @RequestParam String patientId, @RequestParam String facilityId,
			@RequestParam String sortDirection, @RequestParam String testCode) {

		if (!sortDirection.equalsIgnoreCase("asc") && !sortDirection.equalsIgnoreCase("desc")) {
			Map<String, Object> errorResponse = new HashMap<>();
			errorResponse.put("error", "Invalid sortDirection. Allowed values: 'asc' or 'desc'");
			return ResponseEntity.badRequest().body(errorResponse);
		}

		if (specimenNumber.isBlank() || patientId.isBlank() || facilityId.isBlank()) {
			Map<String, Object> errorResponse = new HashMap<>();
			errorResponse.put("error", "specimenNumber, patientId, and facilityId are required and cannot be empty");
			return ResponseEntity.badRequest().body(errorResponse);
		}

		List<Map<String, Object>> results = rlTestResultService.getPreviousTestDetailCommentsByTestCode(specimenNumber, patientId, facilityId, sortDirection.toLowerCase(), testCode);
		return ResponseEntity.ok(Map.of("value", results));
	}

    @GetMapping("/test-result-desc/{testCode}")
    public RlTestResult getTestResultByTestCode(@PathVariable String testCode) {
        return rlTestResultService.getTestResultTestCode(testCode);
    }

    @GetMapping("/numeric-result/{specimenNo}/{facilityId}/{testCode}")
    public String checkNumericResult(@PathVariable String specimenNo, @PathVariable String facilityId, @PathVariable String testCode) {
        return rlTestResultService.checkNumericResult(specimenNo, facilityId, testCode);
    }

    @GetMapping("/result-comment/{specimenNo}/{facilityId}/{testCode}")
    public CheckResultCommentDTO checkResultComments(@PathVariable String specimenNo, @PathVariable String facilityId, @PathVariable String testCode) {
        return rlTestResultService.checkResultComments(specimenNo, facilityId, testCode);
    }

        @GetMapping("/get-test-results-for-specimenNo")
    public ResponseEntity<List<RlTestResult>> getValidTestResults(@RequestParam Long specimenNo) {
        List<RlTestResult> results = rlTestResultService.getValidTestResultsBySpecimenNo(specimenNo);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/testCount/{specimenNumber}/{bloodGroup}/{facilityId}")
    public ResponseEntity<Integer> getCount(@PathVariable("specimenNumber") String specimenNumber,
                            @PathVariable("bloodGroup") String bloodGroup,
                            @PathVariable("facilityId") String facilityId){
        return ResponseEntity.ok(rlTestResultService.getCountFromRlTestResult(facilityId, specimenNumber, bloodGroup));
    }

}

