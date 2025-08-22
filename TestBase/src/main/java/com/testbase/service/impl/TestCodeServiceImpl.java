package com.testbase.service.impl;

import com.testbase.constant.Sex;
import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestCodeDTO;
import com.testbase.dto.TestCodeDescriptionDTO;
import com.testbase.exception.BusinessException;
import com.testbase.exception.EntityNotFoundException;
import com.testbase.exception.ErrorCodes;
import com.testbase.exception.ResourceNotFoundException;
import com.testbase.model.RlTestResult;
import com.testbase.model.TestCode;
import com.testbase.repository.*;
import com.testbase.service.TestCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service implementation for managing TestCodes.
 * <p>
 * This class provides CRUD operations for the TestCode entity.
 * </p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TestCodeServiceImpl implements TestCodeService {

    @PersistenceContext
    private EntityManager entityManager;

    private final TestCodeRepository testCodeRepository;
    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;
    private final SmMessageRepository smMessageRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final SyUomRepository syUomRepository;
    private final RLReferInTestCodeRepository rlReferInTestCodeRepository;

    /**
     * Creates a new TestCode entity.
     *
     * @param testCodeDTO the DTO containing details for the new TestCode.
     * @return the created TestCode as a DTO.
     */
    @Override
    public TestCodeDTO createTestCode(TestCodeDTO testCodeDTO) {
        TestCode testCode = new TestCode();
        BeanUtils.copyProperties(testCodeDTO, testCode);
        testCode = testCodeRepository.save(testCode);
        BeanUtils.copyProperties(testCode, testCodeDTO);
        return testCodeDTO;
    }

    /**
     * Updates an existing TestCode entity.
     *
     * @param testCodeDTO the DTO containing updated details for the TestCode.
     * @return the updated TestCode as a DTO.
     * @throws RuntimeException if the TestCode is not found by the given ID.
     */
    @Override
    public TestCodeDTO updateTestCode(TestCodeDTO testCodeDTO) {
        TestCode testCode = testCodeRepository.findById(testCodeDTO.getTestCode())
                .orElseThrow(() -> new RuntimeException("TestCode not found"));
        BeanUtils.copyProperties(testCodeDTO, testCode);
        testCode = testCodeRepository.save(testCode);
        BeanUtils.copyProperties(testCode, testCodeDTO);
        return testCodeDTO;
    }

    /**
     * Deletes a TestCode entity by its ID.
     *
     * @param testCode the ID of the TestCode to delete.
     */
    @Override
    public void deleteTestCode(String testCode) {
        testCodeRepository.deleteById(testCode);
    }

    /**
     * Retrieves a single TestCode entity by its ID.
     *
     * @param testCode the ID of the TestCode to retrieve.
     * @return the retrieved TestCode as a DTO.
     * @throws RuntimeException if the TestCode is not found by the given ID.
     */
    @Override
    public TestCodeDTO getTestCodeById(String testCode) {
        TestCode testCodeEntity = testCodeRepository.findById(testCode)
                .orElseThrow(() -> new RuntimeException("TestCode not found"));
        TestCodeDTO testCodeDTO = new TestCodeDTO();
        BeanUtils.copyProperties(testCodeEntity, testCodeDTO);
        return testCodeDTO;
    }

    /**
     * Retrieves all TestCode entities.
     *
     * @return a list of all TestCodes as DTOs.
     */
    @Override
    public List<TestCodeDTO> getAllTestCodes() {
        return testCodeRepository.findAll().stream().map(testCode -> {
            TestCodeDTO testCodeDTO = new TestCodeDTO();
            BeanUtils.copyProperties(testCode, testCodeDTO);
            return testCodeDTO;
        }).collect(Collectors.toList());
    }

    /**
     * Checks if the provided test code has interval test logic or group test details.
     *
     * @param testCode The test code to be checked for interval test logic and group test details.
     * @return A string representing the status: "Y" if interval test logic or group test details are found, "N" otherwise.
     */

    @Override
    public String checkForIntervalTests(String testCode) {
        log.debug("Fetching test code details from repository for test code: {}", testCode);

        String status = "N";

        // Check if testCode has interval test logic
        TestCode rlTestCode = testCodeRepository.findByTestCode(testCode);
        if (rlTestCode != null ) {
            if ("Y".equals(rlTestCode.getIntervalTest())) {
                log.info("Interval test logic found for test code: {}", testCode);
                status = "Y";
            } else {
                log.info("No interval test logic found for test code: {}", testCode);
            }
        } else {
                log.warn("Test code {} not found in the database.", testCode);
        }

        // Check for group test details
        log.debug("Checking group test details for test code: {}", testCode);
        long count = rlGroupTestDetailRepository.countByGroupTestCode(testCode);

        if (count > 0) {
            log.info("Group test details found for test code: {}", testCode);
            status = "Y";
        } else {
            log.info("No group test details found for test code: {}", testCode);
        }

        log.info("Interval test check completed for test code {}: Status = {}", testCode, status);
        return status;
    }

    @Override
    public String checkSpecimenRequirement(List<String> testCodes, String sectionCode) {
        String specimenRequiredYn = "N";
        List<String> specimenRequiredValues;
        specimenRequiredValues = testCodeRepository.findSpecimenRequiredByTestCodeAndSectionCode(testCodes, sectionCode);
        if (specimenRequiredValues.contains("Y")) {
            String errorMessage = ErrorCodes.ERROR_RL7800+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7800);
            log.error(ErrorCodes.ERROR_RL7800,  errorMessage);
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),  errorMessage);
        }
        return specimenRequiredYn;
    }

    private String getErrorMessageByErrorCode(String errorCode) {
        String errorMessage;
        try {
            errorMessage = smMessageRepository.getErrorMessageByMessageId(errorCode);
        } catch (Exception e) {
            log.error("Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e);
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }

    /**
     * Retrieves investigation results based on the given specimen number and facility ID.
     * This method executes a native SQL query using the provided specimen number and facility ID
     * to fetch test codes and group test codes from the RL_TEST_RESULT table. It processes the
     * results and returns them as a list of {@code RlTestResultDTO}.
     * @param specimenNo the specimen number to filter the investigation results
     * @param facilityId the facility ID to filter the investigation results
     * @return a list of {@code RlTestResultDTO} containing the test codes and group test codes
     * @throws ResourceNotFoundException if no investigation details are found for the given specimen number and facility ID
     * @throws IllegalArgumentException if the input parameters are null or invalid
     */
    @Override
    public List<RlTestResultDTO> getInvestigationResult(String specimenNo, String facilityId) {
        List<RlTestResultDTO> testResultList = rlTestResultRepository.findTestResultsBySpecimenNoAndFacilityId(Long.parseLong(specimenNo), facilityId);
        log.debug("Number of records fetched: {}", testResultList.size());
        if (testResultList.isEmpty()) {
            String errorMessage = ErrorCodes.ERROR_RL3173+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3173);
            log.error("Investigation details not found for specimenNo: {} and facilityId: {}. Error: {}", specimenNo, facilityId, errorMessage);
            throw new ResourceNotFoundException(
                    String.valueOf(HttpStatus.NOT_FOUND.value()),
                    errorMessage
            );
        }
        log.debug("Investigation Results: {}", testResultList);
        return testResultList;
    }

    /**
     * Fetches the function-related details for a given test code.
     * This method retrieves a {@code TestCodeDTO} object from the repository based on the provided test code.
     * The {@code TestCodeDTO} contains information such as function flags and other related data
     * associated with the test code.
     * @param testCode the test code for which function-related details are to be retrieved
     * @return a {@code TestCodeDTO} containing the function details for the given test code
     */
    @Override
    public TestCodeDTO getFunctionYnForInvestigationTab(String testCode) {
        log.debug("Fetching functionYn for testCode: {}", testCode);
        TestCodeDTO testCodeDTO = testCodeRepository.getFunctionYnForTestCode(testCode);
        if (testCodeDTO == null){
            return new TestCodeDTO();
        }
        log.debug("Retrieved TestCodeDTO: {}", testCodeDTO);
        return testCodeDTO;
    }
    
    /**
     * Retrieves the test code description details for the given test code.
     * Procedure: GET_TEST_CODE_DESC
     * @param testCode the test code for which the description details are required.
     * @return a {@link TestCodeDescriptionDTO} containing the details of the test code.
     */
    @Override
    public TestCodeDescriptionDTO getTestCodeDesc(String testCode) {
        log.debug("Fetching details for testCode: {}", testCode);
        TestCodeDescriptionDTO testCodeDesc = testCodeRepository.getTestCodeDesc(testCode);
        if(testCodeDesc == null){
            return new TestCodeDescriptionDTO();
        }
        return testCodeDesc;
    }

    /**
     * Retrieves the previous test results for a given specimen number and facility ID.
     *
     * @param specimenNo the specimen number for which previous results are retrieved
     * @param facilityId the facility ID where the specimen was processed
     * @return a list of {@link RlTestResult} objects containing previous test results
     */
    @Override
    public List<RlTestResult> displayPrevResult(String specimenNo, String facilityId) {
        return rlTestResultRepository.getPreviousResult(specimenNo, facilityId);
    }
    /**
     * Retrieves test result details for a given specimen number, patient ID, and facility ID.
     *
     * @param specimenNo the specimen number associated with the test results
     * @param patientId the patient ID linked to the test results
     * @param facilityId the facility ID where the test was conducted
     * @return a list of {@link RlTestResult} objects containing test result details
     */
    @Override
    public List<RlTestResult> getTestResultDetails(String specimenNo, String patientId, String facilityId) {
        return rlTestResultRepository.getTestResultDetails(specimenNo, patientId, facilityId);
    }

    @Override
    public List<Map<String, Object>> getListOfPastNumericResults(String patientId, String testCode) {
        List<Object[]> resultList = rlTestResultRepository.fetchListOfPastNumericResults(patientId, testCode);
        return resultList.stream()
                .map(this::convertRowToMap)
                .toList();
    }

     Map<String, Object> convertRowToMap(Object[] row) {
        Map<String, Object> pastNumericResults = new HashMap<>();
        if (row == null || row.length < 5) {
            return pastNumericResults;
        }
        pastNumericResults.put("numericPrefix", row[0] != null ? row[0] : null);
        pastNumericResults.put("numericResult", row[1] != null ? row[1] : null);
        pastNumericResults.put("orderedFacilityId", row[2] != null ? row[2] : null);
        pastNumericResults.put("specimenNo", row[3] != null ? row[3] : null);
        pastNumericResults.put("specRegdDateTime", row[4]!=null ? convertToLocalDateTime(row[4].toString()) : null);
        return pastNumericResults;
    }

     String convertToLocalDateTime(String dateTimeStr) {
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, inputFormatter);
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return dateTime.format(outputFormatter);
    }

    @Override
    public Map<String, Object> getGraphPastNumericResult(String testCode, String sex, String age, String languageId) {
        Map<String, Object> disAgeRange = new HashMap<>();
        String lowValue = null, highValue = null;

        if (Sex.M.name().equalsIgnoreCase(sex) || Sex.F.name().equalsIgnoreCase(sex)) {
            disAgeRange = getAgeRangeForReporting(testCode, sex, age);
        }

        if ("y".equalsIgnoreCase((String) disAgeRange.get("status"))) {
            lowValue = disAgeRange.getOrDefault("vLowValue","").toString();
            highValue = disAgeRange.getOrDefault("vHighValue", "").toString();
            disAgeRange.put("vLowValue", lowValue);
            disAgeRange.put("vHighValue", highValue);

            String testUnitDesc = getTestUnitDesc(testCode, languageId);
            disAgeRange.put("testUnitDesc", testUnitDesc);
        } else {
            Object[] testLowAndHighAll = rlTestResultRepository.getRangeValue(testCode);


            if (testLowAndHighAll != null && testLowAndHighAll.length > 0) {
                Object[] testLowAndHigh = (Object[]) testLowAndHighAll[0];
                lowValue = testLowAndHigh[0] != null ? testLowAndHigh[0].toString() : null;
                highValue = testLowAndHigh[1] != null ? testLowAndHigh[1].toString() : null;
            }
            disAgeRange.put("vLowValue", lowValue);
            disAgeRange.put("vHighValue", highValue);


            Object[] unitDescriptionAll = rlTestResultRepository.getUnitsDescription(testCode, languageId);

            if (unitDescriptionAll != null && unitDescriptionAll.length > 0) {
                Object[] unitDescription= (Object[])unitDescriptionAll[0];
                disAgeRange.put("unitDescription", unitDescription[0] != null ? unitDescription[0].toString() : null);
            }
        }

        Object[] testReportingRange = rlTestResultRepository.reportingTestRange(testCode);
        if (testReportingRange != null && testReportingRange.length > 0 && testReportingRange[0] instanceof Object[] currValue) {
            disAgeRange.put("reportingLow", currValue.length == 2 && currValue[0] != null ? currValue[0].toString() : null);
            disAgeRange.put("reportingHigh", currValue.length == 2 && currValue[1] != null ? currValue[1].toString() : null);
        }

        disAgeRange.put("lowValue", lowValue!= null ? lowValue : "");
        disAgeRange.put("highValue", highValue!= null ? highValue : "");
        disAgeRange.put("vLowValue", disAgeRange.get("lowValue"));
        disAgeRange.put("vHighValue", disAgeRange.get("highValue"));

        return disAgeRange;
    }

    //GET_AGE_RANGE_FOR_REPORTING
    public Map<String, Object> getAgeRangeForReporting(String testCode, String sex, String age) {
        int ageInDays = convertAgeToDays(age);
        Object[] ageRangeReporting = rlTestResultRepository.currentApplicationTestRange(testCode, sex, String.valueOf(ageInDays));
        Map<String, Object> ageRangeMap = new HashMap<>();
        if (ageRangeReporting != null && ageRangeReporting.length > 0 && ageRangeReporting[0] instanceof Object[] currValue) {
            if (currValue.length == 2) {
                ageRangeMap.put("vLowValue", currValue[0]);
                ageRangeMap.put("vHighValue", currValue[1]);
                ageRangeMap.put("status", "Y");
            } else {
                ageRangeMap.put("status", "N");
                ageRangeMap.put("vLowValue", null);
                ageRangeMap.put("vHighValue", null);
            }
        }
        return ageRangeMap;
    }

    //GET_TEST_UNIT_DESC
    public String getTestUnitDesc(String testCode, String languageId) {
        String testUnitDesc = rlTestResultRepository.getShortDesc(testCode, languageId);
        if (testUnitDesc == null || testUnitDesc.isEmpty()) {
            testUnitDesc = testCode;
        }
        return testUnitDesc;
    }
    /**
     * Converts age format "24Y 10M 15D" to total days.
     */
     int convertAgeToDays(String formattedAge) {
        int years = 0, months = 0, days = 0;

        String[] parts = formattedAge.split(" ");
        for (String part : parts) {
            if (part.endsWith("Y")) {
                years = Integer.parseInt(part.replace("Y", ""));
            } else if (part.endsWith("M")) {
                months = Integer.parseInt(part.replace("M", ""));
            } else if (part.endsWith("D")) {
                days = Integer.parseInt(part.replace("D", ""));
            }
        }

        return (years * 365) + (months * 30) + days;
    }

    //GET_TEST_CODE_DESC remaining lines
    public Map<String, Object> getDetails(String testCode, String facilityId){
        Map<String, Object> getDetailsMap = new HashMap<>();
        String testUnits  = getTestCodeDesc(testCode).getTestUnits();
        String testUnitDesc = syUomRepository.findShortDescByUomCode(testUnits);
        if(testUnitDesc == null){
            testUnitDesc = testUnits;
        }
        String testMethodCode = rlReferInTestCodeRepository.findTestMethodCodeByTestCodeAndOperatingFacilityId(testCode, facilityId);
        getDetailsMap.put("testUnitDesc",testUnitDesc);
        getDetailsMap.put("testMethodCode",testMethodCode);
        return getDetailsMap;
    }
}
