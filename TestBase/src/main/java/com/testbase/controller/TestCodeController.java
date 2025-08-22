package com.testbase.controller;

import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestCodeDTO;
import com.testbase.dto.TestCodeDescriptionDTO;
import com.testbase.exception.EntityNotFoundException;
import com.testbase.model.RlTestResult;
import com.testbase.service.ProcessDateService;
import com.testbase.service.ProcessDateService;
import com.testbase.service.TestCodeService;
import com.testbase.service.impl.ProcessDateServiceImpl;
import com.testbase.service.impl.ProcessDateServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing TestCodes.
 * Handles CRUD operations for TestCode entities.
 */
@Slf4j
@RestController
@RequestMapping("/api/test-codes")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class TestCodeController {

    private final TestCodeService testCodeService;
    private final ProcessDateService processDateService;

    /**
     * Constructor for TestCodeController.
     *
     * @param testCodeService the service to handle TestCode operations
     */
    public TestCodeController(TestCodeService testCodeService, ProcessDateService processDateService) {
        this.testCodeService = testCodeService;
        this.processDateService = processDateService;
    }

    /**
     * Creates a new TestCode.
     *
     * @param testCodeDTO the DTO containing the details of the TestCode to be created
     * @return the created TestCode wrapped in a ResponseEntity
     */
    @PostMapping
    public ResponseEntity<TestCodeDTO> createTestCode(@RequestBody TestCodeDTO testCodeDTO) {
        return ResponseEntity.ok(testCodeService.createTestCode(testCodeDTO));
    }

    /**
     * Updates an existing TestCode.
     *
     * @param testCodeDTO the DTO containing the updated details of the TestCode
     * @return the updated TestCode wrapped in a ResponseEntity
     */
    @PutMapping
    public ResponseEntity<TestCodeDTO> updateTestCode(@RequestBody TestCodeDTO testCodeDTO) {
        return ResponseEntity.ok(testCodeService.updateTestCode(testCodeDTO));
    }

    /**
     * Deletes a TestCode by its ID.
     *
     * @param id the ID of the TestCode to be deleted
     * @return a ResponseEntity with no content if the deletion is successful
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestCode(@PathVariable String id) {
        testCodeService.deleteTestCode(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieves a TestCode by its ID.
     *
     * @param id the ID of the TestCode to retrieve
     * @return the retrieved TestCode wrapped in a ResponseEntity
     */
    @GetMapping("/{id}")
    public ResponseEntity<TestCodeDTO> getTestCodeById(@PathVariable String id) {
        return ResponseEntity.ok(testCodeService.getTestCodeById(id));
    }

    /**
     * Retrieves all TestCodes.
     *
     * @param testCode the test code
     * @return a list of all TestCodes wrapped in a ResponseEntity
     */
    @GetMapping("/check-interval/{testCode}")
    public ResponseEntity<String> checkForIntervalTests(@PathVariable String testCode) {
        log.info("Checking for interval tests with test code: {}", testCode);

        // Validate the input
        if (testCode == null || testCode.trim().isEmpty()) {
            log.warn("Invalid test code: test code cannot be null or empty.");
            throw new IllegalArgumentException("Test code cannot be null or empty.");
        }

        // Call the service method to check for interval test
        String status = testCodeService.checkForIntervalTests(testCode);

        log.info("Successfully checked for interval tests with test code: {}. Result: {}", testCode, status);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/check-specimen")
    public ResponseEntity<String> checkSpecimenRequired(@RequestBody Map<String, Object> requestBody) {
        try {

            Object testCodeObject = requestBody.get("testCode");
            String sectionCode = (String) requestBody.get("sectionCode");

            if (!(testCodeObject instanceof List)) {
                return ResponseEntity.badRequest().body("Test Code must be a list.");
            }

            @SuppressWarnings("unchecked")
            List<String> testCodes = (List<String>) testCodeObject;

            if (testCodes.isEmpty() || sectionCode == null) {
                return ResponseEntity.badRequest().body("Test Code list and Section Code are required.");
            }

            // Call the service to check if specimen is required
            String specimenRequiredYn =  testCodeService.checkSpecimenRequirement(testCodes, sectionCode);

            // Return success response
            return ResponseEntity.ok(specimenRequiredYn);
        } catch (EntityNotFoundException e) {
            // Handle the custom exception
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }

    @GetMapping("investigation-details/{specimenNo}/{facilityId}")
    public ResponseEntity<List<RlTestResultDTO>> getInvestigationResult(@PathVariable String specimenNo, @PathVariable String facilityId){
        return ResponseEntity.ok(testCodeService.getInvestigationResult(specimenNo, facilityId));
    }

    @GetMapping("investigation-details/{testCode}")
    public ResponseEntity<TestCodeDTO> getFunctionYnForInvestigationTab(@PathVariable String testCode){
        return ResponseEntity.ok(testCodeService.getFunctionYnForInvestigationTab(testCode));
    }

    @GetMapping("get-test-code-desc/{testCode}")
	public ResponseEntity<TestCodeDescriptionDTO> getTestCodeDesc(@PathVariable String testCode) {
		return ResponseEntity.ok(testCodeService.getTestCodeDesc(testCode));
	}

    @GetMapping("/display-previous-result/{specimenNo}/{facilityId}")
    public ResponseEntity<List<RlTestResult>> displayPrevResult(
            @PathVariable String specimenNo,
            @PathVariable String facilityId) {
        return ResponseEntity.ok(testCodeService.displayPrevResult(specimenNo, facilityId));
    }
    @GetMapping("/test-result/{specimenNo}/{patientId}/{facilityId}")
    public ResponseEntity<List<RlTestResult>> getTestResultDetails(
            @PathVariable String specimenNo,
            @PathVariable String patientId,
            @PathVariable String facilityId) {
        return ResponseEntity.ok(testCodeService.getTestResultDetails(specimenNo, patientId, facilityId));
    }

    @GetMapping("list-of-pastNumericResults")
    public ResponseEntity<List<Map<String, Object>>> getListOfPastNumericResults(@RequestParam String patientId, @RequestParam String testCode) {
        return ResponseEntity.ok(testCodeService.getListOfPastNumericResults(patientId, testCode));
    }
    @GetMapping("/graphPastNumericResult")
    public ResponseEntity<Map<String, Object>> getGraphPastNumericResult(@RequestParam String testCode,
                                                                         @RequestParam("sex") String sex,
                                                                         @RequestParam String age,
                                                                         @RequestParam String languageId){
        Map<String, Object> graphPastNumericResult=testCodeService.getGraphPastNumericResult(testCode,sex,age,languageId);
        return ResponseEntity.ok(graphPastNumericResult);
    }
    @GetMapping("/process-date-yn")
    public String getProcessDateYn(@RequestParam String testCode) {
        return processDateService.getProcessDateYn(testCode);
    }

    @GetMapping("/test-method/{testCode}/{facilityId}")
    public Map<String, Object> getTestDetails(@PathVariable String testCode, @PathVariable String facilityId) {
        return testCodeService.getDetails(testCode, facilityId);
    }


}
