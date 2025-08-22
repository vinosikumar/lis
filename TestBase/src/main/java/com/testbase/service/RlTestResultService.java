package com.testbase.service;

import com.testbase.dto.CheckResultCommentDTO;
import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestResultDTO;
import com.testbase.model.RlTestResult;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for managing RLTestResult.
 * <p>
 * Provides methods for creating, retrieving, updating, and deleting test result entries.
 * </p>
 */
public interface RlTestResultService {

    /**
     * Creates a new RLTestResult entry.
     *
     * @param rlTestResultDTO the DTO containing details for the new test result.
     * @return the created test result as a DTO.
     */
    RlTestResultDTO create(RlTestResultDTO rlTestResultDTO);

    /**
     * Retrieves all RLTestResult entries.
     *
     * @return an {@code Iterable} of all test result DTOs.
     */
    Iterable<RlTestResultDTO> findAll();

    TestResultDTO getTestDetailsForEyeIcon(String testCode, String specimenNumber, String facilityId, String sex, String age, String groupTestCode, String languageId)throws IOException, InterruptedException;

    List<Map<String, Object>> getPreviousTestResultDetails(String specimenNo, String patientId, String facilityId, String sortDirection);

	List<Map<String, Object>> getPreviousTestDetailCommentsByTestCode(String specimenNumber, String patientId,
			String facilityId, String lowerCase, String testCode);

    RlTestResult getTestResultTestCode(String testCode);
    String checkNumericResult(String specimenNo, String facilityId, String testCode);
    CheckResultCommentDTO checkResultComments(String specimenNo, String facilityId, String testCode);
    List<RlTestResult> getValidTestResultsBySpecimenNo(Long specimenNo);
    Integer getCountFromRlTestResult(String facilityId, String specimenNumber, String bloodGroup);
}
