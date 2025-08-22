package com.testbase.service;

import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestCodeDTO;
import com.testbase.dto.TestCodeDescriptionDTO;
import com.testbase.model.RlTestResult;

import java.util.List;
import java.util.Map;

/**
 * Service interface for managing TestCodes.
 * <p>
 * Provides methods for creating, updating, retrieving, and deleting test codes.
 * </p>
 */
public interface TestCodeService {

    /**
     * Creates a new TestCode entry.
     *
     * @param testCodeDTO the DTO containing details for the new test code.
     * @return the created test code as a DTO.
     */
    TestCodeDTO createTestCode(TestCodeDTO testCodeDTO);

    /**
     * Updates an existing TestCode entry.
     *
     * @param testCodeDTO the DTO containing updated details for the test code.
     * @return the updated test code as a DTO.
     * @throws RuntimeException if the test code is not found by its identifier.
     */
    TestCodeDTO updateTestCode(TestCodeDTO testCodeDTO);

    /**
     * Deletes a TestCode entry by its identifier.
     *
     * @param testCode the identifier of the test code to delete.
     */
    void deleteTestCode(String testCode);

    /**
     * Retrieves a TestCode entry by its identifier.
     *
     * @param testCode the identifier of the test code to retrieve.
     * @return the test code as a DTO.
     * @throws RuntimeException if the test code is not found by its identifier.
     */
    TestCodeDTO getTestCodeById(String testCode);

    /**
     * Retrieves all TestCode entries.
     *
     * @return a list of all test codes as DTOs.
     */
    List<TestCodeDTO> getAllTestCodes();

    /**
     * Check for interval tests string.
     *
     * @param testCode the test code
     * @return the string
     */
    String checkForIntervalTests(String testCode);
    String checkSpecimenRequirement(List<String> testCodes, String sectionCode);

    List<RlTestResultDTO> getInvestigationResult(String specimenNo, String facilityId);
    TestCodeDTO getFunctionYnForInvestigationTab(String testCode);
    
    TestCodeDescriptionDTO getTestCodeDesc(String testCode);
    List<RlTestResult> displayPrevResult(String specimenNo, String facilityId);
    List<RlTestResult> getTestResultDetails(String specimenNo, String patientId, String facilityId);

    List<Map<String, Object>> getListOfPastNumericResults(String patientId, String testCode);

    Map<String, Object> getGraphPastNumericResult(String testCode, String sex, String age, String languageId);
    Map<String, Object> getDetails(String testCode, String facilityId);
}