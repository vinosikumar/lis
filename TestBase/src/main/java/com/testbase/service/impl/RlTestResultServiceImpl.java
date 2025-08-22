package com.testbase.service.impl;

import com.testbase.client.ApiService;
import com.testbase.config.ApiEndpoints;
import com.testbase.constant.Sex;
import com.testbase.dto.CheckResultCommentDTO;
import com.testbase.dto.RlTestResultDTO;
import com.testbase.dto.TestCodeDescriptionDTO;
import com.testbase.dto.TestResultDTO;
import com.testbase.exception.BusinessException;
import com.testbase.dto.FacilityParams;
import com.testbase.model.RlTestResult;
import com.testbase.model.SyUom;
import com.testbase.model.TestCode;
import com.testbase.repository.*;
import com.testbase.service.RlTestResultService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Implementation of the {@link RlTestResultService} interface.
 * <p>
 * Provides CRUD operations for the RL_TEST_RESULT entity.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RlTestResultServiceImpl implements RlTestResultService {

    private final RlTestResultRepository rlTestResultRepository;
    private final TestCodeRepository testCodeRepository;
    private final SyUomRepository syUomRepository;
    private final RlIntervalTestDescRepository rlIntervalTestDescRepository;
    private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    private final AgeSexRangeRepository ageSexRangeRepository;
    private final RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
    private final ApiService apiService;
    private static final String CRITICAL_VALUE_CHECK_N = "N";
    private static final String SIMPLE_DATE_FORMAT = "dd-MMM-yyyy";
    private static final String INTERVAL_TEST_Y = "Y";
    private static final String INTERVAL_TEST_N = "N";
    private static final String SEX_RANGE_Y = "Y";
    private static final String AGE_RANGE_REPORTS_STATUS = "Y";
    private static final String CRITICAL_VALUE_CHECK_Y = "Y";
    private static final String AGE_RANGE_REPORT_STATUS_Y = "Y";
    private static final String AGE_RANGE_REPORT_STATUS_N = "N";
    private final RLReferInTestCodeRepository rlReferInTestCodeRepository;

    @PersistenceContext
    private EntityManager entityManager;


    private final ApiEndpoints apiEndpoints;


    /**
     * Creates a new RL_TEST_RESULT entity.
     *
     * @param rlTestResultDTO the DTO containing details for the new test result.
     * @return the created test result as a DTO.
     */
    @Override
    public RlTestResultDTO create(RlTestResultDTO rlTestResultDTO) {
        RlTestResult rlTestResult = new RlTestResult();
        BeanUtils.copyProperties(rlTestResultDTO, rlTestResult);
        rlTestResult = rlTestResultRepository.save(rlTestResult);
        RlTestResultDTO resultDTO = new RlTestResultDTO();
        BeanUtils.copyProperties(rlTestResult, resultDTO);
        return resultDTO;
    }

    /**
     * Retrieves all RL_TEST_RESULT entities.
     *
     * @return an iterable collection of all test results as DTOs.
     */
    @Override
    public Iterable<RlTestResultDTO> findAll() {
        return StreamSupport.stream(rlTestResultRepository.findAll().spliterator(), false)
                .map(rlTestResult -> {
                    RlTestResultDTO dto = new RlTestResultDTO();
                    BeanUtils.copyProperties(rlTestResult, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves test details for an eye icon based on various parameters.
     *
     * @param testCode       The test code for the specific test.
     * @param specimenNumber The specimen number related to the test.
     * @param facilityId     The facility ID where the test was conducted.
     * @param sex            The sex of the patient.
     * @param age            The age of the patient.
     * @return TestResultDTO  The detailed test result wrapped in a DTO.
     * @throws IOException          If there's an error reading test details.
     * @throws InterruptedException If the thread is interrupted during execution.
     */
    public TestResultDTO getTestDetailsForEyeIcon(
            String testCode, String specimenNumber, String facilityId, String sex, String age, String groupTestCode, String languageId)
            throws IOException, InterruptedException {
        log.debug("Fetching test details for testCode: {}, specimenNumber: {}, facilityId: {}", testCode, specimenNumber, facilityId);

        RlTestResult testDetailsFromRlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(testCode, specimenNumber, groupTestCode);
        TestCodeDescriptionDTO testCodeDesc = testCodeRepository.getTestCodeDesc(testCode);
        TestResultDTO entireTestDetails = new TestResultDTO();
        String intervalTestDescription = "";
        String intervalTestYN = null;
        List<String> groupTypes = rlReferInTestCodeRepository.findGroupType(groupTestCode, languageId, facilityId);

        if (groupTypes != null && !groupTypes.isEmpty() && groupTypes.get(0) != null) {
            entireTestDetails.setGroupStatus(groupTypes.get(0));
        }

        if (testDetailsFromRlTestResult != null &&
                testDetailsFromRlTestResult.getId() != null &&
                testDetailsFromRlTestResult.getId().getTestCode() != null) {

            intervalTestYN = getIntervalTestYNValue(testDetailsFromRlTestResult.getId().getTestCode());
            entireTestDetails.setIntervalTestYn(intervalTestYN);
            log.debug("Interval test Y/N value: {}", intervalTestYN);
        }

        Long sequenceNumber = getIntervalSequenceNumber(specimenNumber, testCode, facilityId);
        log.debug("Interval sequence number: {}", sequenceNumber);

        String ageSexRangeYN = null;
        String criticalRangeYn = null;
        String lowValueCritical = null;
        String highValueCritical = null;

        TestCode testDetails = getDetailsByTestCode(testCode);
        if (testDetails != null) {
            ageSexRangeYN = testDetails.getAgeSexRange();
            log.debug("Age/Sex Range Y/N: {}", ageSexRangeYN);
            criticalRangeYn = testDetails.getCriticalRange();
            log.debug("Critical Range Y/N: {}", criticalRangeYn);
            lowValueCritical = String.valueOf(testDetails.getLowValueCritical());
            log.debug("low value range: {}", lowValueCritical);
            highValueCritical = String.valueOf(testDetails.getHighValueCritical());
            log.debug("high value range: {}", highValueCritical);
        }

        Map<String, Object> ageRangeReports = getAgeRangeInResult(sex, age, testCode, specimenNumber, facilityId);
        Map<String, Object> zeroPrefixRangeDetails = getZeroPrefixForRange(
                ageRangeReports.get("ageRangeLow") != null ? ageRangeReports.get("ageRangeLow").toString() : null,
                ageRangeReports.get("ageRangeHigh") != null ? ageRangeReports.get("ageRangeHigh").toString() : null,
                testCode);

        String vLowValueResult = zeroPrefixRangeDetails.get("lowValue") != null ? zeroPrefixRangeDetails.get("lowValue").toString() : null;
        String vHighValueResult = zeroPrefixRangeDetails.get("highValue") != null ? zeroPrefixRangeDetails.get("highValue").toString() : null;

        // Format low and high value
        vLowValueResult = ("0.00".equals(vLowValueResult) || vLowValueResult == null) ? null : "(" + vLowValueResult + ")";
        vHighValueResult = ("0.00".equals(vHighValueResult) || vHighValueResult == null) ? null : "(" + vHighValueResult + ")";

        String lReportRange = (vLowValueResult != null || vHighValueResult != null)
                ? (vLowValueResult != null ? vLowValueResult : "") + " - " + (vHighValueResult != null ? vHighValueResult : "")
                : " ";

        if (INTERVAL_TEST_Y.equalsIgnoreCase(intervalTestYN)) {
            intervalTestDescription = getIntervalTestDescription(testCode, sequenceNumber);
            log.debug("Interval test description: {}", intervalTestDescription);
        }

        if (testDetailsFromRlTestResult != null) {
            String formattedDate = "";
            Date releasedDateNew = testDetailsFromRlTestResult.getReleasedDate();
            SimpleDateFormat sdf = new SimpleDateFormat(SIMPLE_DATE_FORMAT, Locale.ENGLISH);
            if (releasedDateNew != null) {
                formattedDate = sdf.format(releasedDateNew);
                log.debug("Formatted released date: {}", formattedDate);
            }

            String groupCode = testDetailsFromRlTestResult.getId().getGroupTestCode();
            String currentTestCode = testDetailsFromRlTestResult.getId().getTestCode();
            entireTestDetails.setCriticalRange(null);
            if("Y".equals(criticalRangeYn)) {
                String lowRaw = null;
                String highRaw= null;
                List<Map<String, Object>> result = ageSexRangeRepository.findCriticalRange(testCode, sex, age);
                if(result != null && !result.isEmpty()) {
                    Map<String, Object> row = result.get(0);
                    lowRaw = row.get("lowValueCritical") != null ? row.get("lowValueCritical").toString() : null;
                    highRaw = row.get("highValueCritical") != null ? row.get("highValueCritical").toString() : null;
                } else {
                    lowRaw = lowValueCritical;
                    highRaw = highValueCritical;
                }
                lowRaw = ("0.00".equals(lowRaw) || lowRaw == null) ? null : "(" + lowRaw + ")";
                highRaw = ("0.00".equals(highRaw) || highRaw == null) ? null : "(" + highRaw + ")";

                String criticalRange = (lowRaw != null || highRaw != null)
                        ? (lowRaw != null ? lowRaw : "") + " - " + (highRaw != null ? highRaw : "")
                        : " ";
                entireTestDetails.setCriticalRange(criticalRange);
            }

            // Group test = test case
            if (groupCode.equalsIgnoreCase(currentTestCode)) {
                entireTestDetails.setTestCode(testCode);
                entireTestDetails.setTestDescription(getGroupTestCodeDescription(testCode));
                entireTestDetails.setTestUnits(getTestUnits(testCodeDesc.getTestUnits() != null ? testCodeDesc.getTestUnits() : null));
                entireTestDetails.setReportRange(lReportRange);
                entireTestDetails.setReleasedById(testDetailsFromRlTestResult.getReleasedById());
                entireTestDetails.setReleasedDate(formattedDate);

                if ("N".equalsIgnoreCase(intervalTestYN)) {
                    log.debug("Non-interval group test case");
                } else {
                    entireTestDetails.setIntervalDescription(intervalTestDescription);
                    log.debug("Interval group test case with description");
                }
                setReleasedTime(releasedDateNew, entireTestDetails);
            } else {
                // Group test != test case
                entireTestDetails.setGroupTestcode(groupCode);
                entireTestDetails.setGroupTestDescription(getGroupTestCodeDescription(groupCode));
                entireTestDetails.setTestCode(testCode);
                entireTestDetails.setTestDescription(getGroupTestCodeDescription(testCode));
                entireTestDetails.setTestUnits(getTestUnits(testCodeDesc.getTestUnits() != null ? testCodeDesc.getTestUnits() : null));
                entireTestDetails.setReportRange(lReportRange);
                entireTestDetails.setReleasedById(testDetailsFromRlTestResult.getReleasedById());
                entireTestDetails.setReleasedDate(formattedDate);

                if (INTERVAL_TEST_Y.equalsIgnoreCase(intervalTestYN)) {
                    entireTestDetails.setIntervalDescription(intervalTestDescription);
                    log.debug("Interval non-group test case");
                } else {
                    log.debug("Non-interval non-group test case");
                }

                setReleasedTime(releasedDateNew, entireTestDetails);
            }
        }

        log.info("Returning test result details for testCode: {}", testCode);
        return entireTestDetails;
    }

    /**
     * Converts the release date into a LocalTime and sets it in the DTO.
     *
     * @param releasedDate The released date from the test result.
     * @param testDetails  The test result DTO to set the release time.
     */
    private void setReleasedTime(Date releasedDate, TestResultDTO testDetails) {
        if (releasedDate != null) {
            LocalTime localTime = releasedDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime();
            testDetails.setReleasedTime(localTime.toString());
        } else {
            testDetails.setReleasedTime(null);
        }
    }

    /**
     * Retrieves the age range for a given test based on sex, age, and other parameters.
     * PROCEDURE NAME : GET_AGE_RANGE_IN_RESULT
     * @param sex            the sex of the person (male, female, unknown)
     * @param age            the age of the person
     * @param testCode       the test code for which the age range needs to be fetched
     * @param specimenNumber the specimen number
     * @param facilityId     the facility ID
     * @return a map containing the low and high values for the age range
     * @throws IOException              if there is an issue with data retrieval
     * @throws InterruptedException     if the thread is interrupted during execution
     * @throws IllegalArgumentException if invalid inputs (like sex) are provided
     */
    Map<String, Object> getAgeRangeInResult(String sex, String age, String testCode, String specimenNumber, String facilityId) throws IOException, InterruptedException, IllegalArgumentException {

        // Retrieve test details for the given testCode
        TestCode testDetails = getDetailsByTestCode(testCode);
        String ageRangeLow = null, ageRangeHigh = null;
        String sexRangeYN = null;
        String testDetailsTestCode = null;
        String testMethodCode = null;

        if (testDetails != null) {
            sexRangeYN = testDetails.getAgeSexRange();
            testDetailsTestCode = testDetails.getTestCode();
            testMethodCode = testDetails.getTestMethod();
        }

        // Fetch interval sequence number if applicable
        Long intervalSequenceNumber = getIntervalSequenceNumber(specimenNumber, testCode, facilityId) != null
                ? getIntervalSequenceNumber(specimenNumber, testCode, facilityId)
                : null;

        // Initialize maps for storing age range results
        Map<String, Object> ageRangeReports = new HashMap<>();
        Map<String, Object> ageRangeDetails = new HashMap<>();
        Object[] ageDetails = new Object[2];

        // Log starting the method execution
        log.debug("Fetching age range details for testCode: {}, specimenNumber: {}, sex: {}, age: {}, facilityId: {}", testCode, specimenNumber, sex, age, facilityId);

        // If age-sex range is enabled, proceed with fetching sex-specific data
        if (SEX_RANGE_Y.equalsIgnoreCase(sexRangeYN)) {
            Sex sexEnum= Sex.valueOf(sex.toUpperCase());

            // Normalize sex input
            switch (sexEnum) {
                case M:
                    sex = "M";
                    break;
                case F:
                    sex = "F";
                    break;
                case U:
                    sex = "U";
                    break;
                default:
                    sex = "M";
                    // Throw exception if the sex input is invalid
                    throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "Invalid sex input provided: " + sex);
            }

            // Fetch age range for the specified sex
            if ("M".equalsIgnoreCase(sex) || "F".equalsIgnoreCase(sex) || "U".equalsIgnoreCase(sex)) {
                ageRangeReports = getAgeRangeForReporting(testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);
            }

            // Check if valid age range reports are found
            if (AGE_RANGE_REPORTS_STATUS.equals(ageRangeReports.get("status"))) {
                ageRangeLow = ageRangeReports.get("vLowValue") != null ? ageRangeReports.get("vLowValue").toString() : null;
                ageRangeHigh = ageRangeReports.get("vHighValue")!= null ? ageRangeReports.get("vHighValue").toString() : null;
            } else {
                // Fetch default age range if no valid reports found
                Object[] ageDetailsAll = rlTestResultRepository.getAgeRange(testCode);
                if (ageDetailsAll != null) {
                    ageDetails = (Object[]) ageDetailsAll[0];
                    ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
                    ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;
                }
            }
        } else {
            // Fetch default age range when sex-based range is not applicable
            Object[] ageDetailsAll = rlTestResultRepository.getAgeRange(testCode);
            if (ageDetailsAll != null && ageDetailsAll.length >= 1) {
                ageDetails = (Object[]) ageDetailsAll[0];
                if (ageDetails.length ==2) {
                    ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
                    ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;
                }
            }
        }

        // Add the retrieved age range values to the result map
        ageRangeDetails.put("ageRangeLow", ageRangeLow);
        ageRangeDetails.put("ageRangeHigh", ageRangeHigh);

        // Log the final age range details
        log.debug("Age range details for testCode: {}: Low: {}, High: {}", testCode, ageRangeLow, ageRangeHigh);

        return ageRangeDetails;
    }


    /**
     * Retrieves the age range details for a given test code, test method, sex, age, and facility.
     *
     * @param testCode               The test code for which the range details are needed.
     * @param testMethodCode         The test method code associated with the test.
     * @param intervalSequenceNumber The sequence number for the interval.
     * @param sex                    The sex of the individual.
     * @param age                    The age of the individual.
     * @param facilityId             The ID of the facility.
     * @return A map containing the age range details including low and high values, critical values, and status.
     */

    Map<String, Object> getAgeRangeForReporting(String testCode, String testMethodCode, Long intervalSequenceNumber,
                                                        String sex, String age, String facilityId) throws IOException, InterruptedException {
        log.debug("Fetching age range details for Test Code: {}, Test Method Code: {}, Interval: {}, Sex: {}, Age: {}, Facility ID: {}",
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        Map<String, Object> ageRangeDetails = new HashMap<>();

        try {
            // Fetching test details for report range
            TestCode testDetailsForReportRange = getDetailsByTestCode(testCode);
            if(testDetailsForReportRange != null) {
                Double lowValueNormal = testDetailsForReportRange.getLowValueNormal();
                Double highValueNormal = testDetailsForReportRange.getHighValueNormal();
                Double lowValueCritical = testDetailsForReportRange.getLowValueCritical();
                Double highValueCritical = testDetailsForReportRange.getHighValueCritical();
                boolean isDataAvailable = false;

                log.debug("Fetched test details: lowValueNormal: {}, highValueNormal: {}, lowValueCritical: {}, highValueCritical: {}",
                        lowValueNormal, highValueNormal, lowValueCritical, highValueCritical);

                FacilityParams facilityParams = getFacilityParams();
                Integer newAgeSexRangeFun = facilityParams.getNewAgeSexRangeFun();
                String criticalValueCheck = facilityParams.getCriticalValueCheck();
                if (criticalValueCheck == null || criticalValueCheck.isBlank()) {
                    criticalValueCheck = CRITICAL_VALUE_CHECK_N;
                }
                log.debug("newAgeSexRangeFun: {}, criticalValueCheck: {}", newAgeSexRangeFun, criticalValueCheck);

                if (newAgeSexRangeFun == 0) {
                    log.info("Processing with newAgeSexRangeFun == 0");

                    if (criticalValueCheck.equalsIgnoreCase(CRITICAL_VALUE_CHECK_N)) {

                        if (testMethodCode != null) {
                            Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(testCode, testMethodCode, intervalSequenceNumber, sex, age);
                            Object[] ageDetails = null;
                            if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
                                Object[] firstRow = (Object[]) ageDetailsList[0];
                                if (firstRow.length >= 4) {
                                    ageDetails = firstRow;
                                    isDataAvailable = true;
                                } else {
                                    ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                                }
                            } else {
                                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                            }
                            log.debug("Fetched age details with testMethodCode: {}", ageDetails);
                            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
                            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
                            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
                            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
                            ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);

                        } else {
                            Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, sex, age);
                            Object[] ageDetails = null;
                            if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
                                Object[] firstRow = (Object[]) ageDetailsList[0];
                                if (firstRow.length >= 4) {
                                    ageDetails = firstRow;
                                    isDataAvailable = true;
                                } else {
                                    ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                                }
                            } else {
                                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                            }
                            log.debug("Fetched age details with null testMethodCode: {}", ageDetails);
                            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
                            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
                            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
                            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
                            ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);
                        }
                    } else if (criticalValueCheck.equalsIgnoreCase(CRITICAL_VALUE_CHECK_Y)) {

                        if (testMethodCode != null) {
                            Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(testCode, testMethodCode, intervalSequenceNumber, sex, age);
                            Object[] ageDetails = null;
                            if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
                                Object[] firstRow = (Object[]) ageDetailsList[0];
                                if (firstRow.length >= 4) {
                                    ageDetails = firstRow;
                                    isDataAvailable = true;
                                } else {
                                    ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                                }
                            } else {
                                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                            }
                            log.debug("Fetched age details with testMethodCode: {}", ageDetails);
                            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
                            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
                            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
                            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
                            ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);
                        }
                    } else {
                        log.warn("No valid critical value check found, proceeding with default values.");
                        Object[] ageDetailsList = ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(testCode, sex, age);
                        Object[] ageDetails = null;
                        if (ageDetailsList != null && ageDetailsList.length > 0 && ageDetailsList[0] instanceof Object[]) {
                            Object[] firstRow = (Object[]) ageDetailsList[0];
                            if (firstRow.length >= 4) {
                                ageDetails = firstRow;
                                isDataAvailable = true;
                            } else {
                                ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                            }
                        } else {
                            ageDetails = new Object[]{lowValueNormal, highValueNormal, lowValueCritical, highValueCritical};
                        }
                        log.debug("Fetched age details: {}", ageDetails);
                        ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
                        ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
                        ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
                        ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
                        ageRangeDetails.put("status", isDataAvailable ? AGE_RANGE_REPORT_STATUS_Y : AGE_RANGE_REPORT_STATUS_N);
                    }
                } else {

                    if (criticalValueCheck.equalsIgnoreCase(CRITICAL_VALUE_CHECK_N)) {

                        if (testMethodCode != null) {
                            Object[] ageDetails = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
                            log.debug("Fetched age details with testMethodCode: {}", ageDetails);
                            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
                            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
                            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : lowValueCritical);
                            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : highValueCritical);
                            ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_Y);

                            if (ageDetails == null) {
                                Optional<Object[]> ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFound(testCode, testMethodCode, intervalSequenceNumber, sex, age);
                                Object[] ageDetailsEach = ageDetailsWhenNoDataFound.get();
                                ageRangeDetails.put("vLowValue", ageDetailsEach[0] != null ? ageDetailsEach[0] : lowValueNormal);
                                ageRangeDetails.put("vHighValue", ageDetailsEach[1] != null ? ageDetailsEach[1] : highValueNormal);
                                ageRangeDetails.put("lowValueCritical", ageDetailsEach[2] != null ? ageDetailsEach[2] : lowValueCritical);
                                ageRangeDetails.put("highValueCritical", ageDetailsEach[3] != null ? ageDetailsEach[3] : highValueCritical);
                                ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_Y);
                            }
                        } else {
                            Object[] ageDetailsForN = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(testCode, facilityId, sex, age);
                            log.debug("Fetched age details with null testMethodCode: {}", ageDetailsForN);
                            ageRangeDetails.put("vLowValue", ageDetailsForN[0] != null ? ageDetailsForN[0] : lowValueNormal);
                            ageRangeDetails.put("vHighValue", ageDetailsForN[1] != null ? ageDetailsForN[1] : highValueNormal);
                            ageRangeDetails.put("lowValueCritical", ageDetailsForN[2] != null ? ageDetailsForN[2] : lowValueCritical);
                            ageRangeDetails.put("highValueCritical", ageDetailsForN[3] != null ? ageDetailsForN[3] : highValueCritical);
                            ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_Y);

                            if (ageDetailsForN == null) {
                                Object[] ageDetailsWhenNoDataFound = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age);
                                log.debug("Fetched age details when no data found: {}", ageDetailsWhenNoDataFound);
                                ageRangeDetails.put("vLowValue", ageDetailsWhenNoDataFound[0] != null ? ageDetailsWhenNoDataFound[0] : lowValueNormal);
                                ageRangeDetails.put("vHighValue", ageDetailsWhenNoDataFound[1] != null ? ageDetailsWhenNoDataFound[1] : highValueNormal);
                                ageRangeDetails.put("lowValueCritical", ageDetailsWhenNoDataFound[2] != null ? ageDetailsWhenNoDataFound[2] : lowValueCritical);
                                ageRangeDetails.put("highValueCritical", ageDetailsWhenNoDataFound[3] != null ? ageDetailsWhenNoDataFound[3] : highValueCritical);
                                ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_Y);
                            }
                        }
                    } else if (criticalValueCheck.equalsIgnoreCase(CRITICAL_VALUE_CHECK_Y)) {

                        if (testMethodCode != null) {
                            Object[] ageDetails = rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age);
                            log.debug("Fetched age details with testMethodCode: {}", ageDetails);
                            ageRangeDetails.put("vLowValue", ageDetails[0] != null ? ageDetails[0] : lowValueNormal);
                            ageRangeDetails.put("vHighValue", ageDetails[1] != null ? ageDetails[1] : highValueNormal);
                            ageRangeDetails.put("lowValueCritical", ageDetails[2] != null ? ageDetails[2] : null);
                            ageRangeDetails.put("highValueCritical", ageDetails[3] != null ? ageDetails[3] : null);
                            ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_Y);
                        }
                    }
                }
            } else {
                ageRangeDetails.put("vLowValue", null);
                ageRangeDetails.put("vHighValue", null);
                ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_N);
                ageRangeDetails.put("lowValueCritical", null);
                ageRangeDetails.put("highValueCritical", null);
            }

        } catch (Exception ex) {
            log.error("Exception occurred while fetching age range details: {}", ex.getMessage(), ex);
            ageRangeDetails.put("vLowValue", null);
            ageRangeDetails.put("vHighValue", null);
            ageRangeDetails.put("status", AGE_RANGE_REPORT_STATUS_N);
            ageRangeDetails.put("lowValueCritical", null);
            ageRangeDetails.put("highValueCritical", null);
        }

        log.info("Returning age range details: {}", ageRangeDetails);
        return ageRangeDetails;
    }


     FacilityParams getFacilityParams() throws IOException, InterruptedException {
        String newAgeSexRangeUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
                .pathSegment("api", "site-params", "newAgeSexRange")
                .toUriString();

        HttpResponse<String> response = apiService.makeApiCallForGet(newAgeSexRangeUrl);
        Integer newAgeSexRangeFun = Integer.valueOf(response.body());

        String criticalValueCheckUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
                .pathSegment("api", "site-params", "criticalValueCheck")
                .toUriString();

        HttpResponse<String> criticalCheckResponse = apiService.makeApiCallForGet(criticalValueCheckUrl);
        String criticalValueCheck = criticalCheckResponse.body();

        log.debug("Fetched Facility Parameters -> newAgeSexRangeFun: {}, criticalValueCheck: {}", newAgeSexRangeFun, criticalValueCheck);

        return new FacilityParams(newAgeSexRangeFun, criticalValueCheck);
    }


    /**
     * Retrieves the short description of the test unit based on the provided test unit code.
     * Logs information regarding the operation.
     *
     * @param testUnits The test unit code.
     * @return The short description of the test unit.
     */

    public String getTestUnits(String testUnits) {

        SyUom testUnitsDetails = syUomRepository.findByUomCode(testUnits);

        if (testUnitsDetails == null) {
            log.error("No test unit found for code: {}", testUnits);
            return null;
        }
        String shortDesc = testUnitsDetails.getShortDesc();
        return shortDesc;
    }

    /**
     * Retrieves the long description of a test group code based on the provided group test code.
     * Logs information regarding the operation.
     *
     * @param groupTestCode The group test code.
     * @return The long description of the test group.
     */

    public String getGroupTestCodeDescription(String groupTestCode) {

        TestCode testCodeValues = testCodeRepository.findByTestCode(groupTestCode);

        if (testCodeValues == null) {
            log.error("No group test found for code: {}", groupTestCode);
            return "Unknown";
        }

        String groupDescription = testCodeValues.getLongDesc();
        log.info("Found group test description: {}", groupDescription);
        return groupDescription;
    }

    /**
     * Retrieves the interval test 'Y/N' value for a given test code.
     * If the interval test is not available, returns "N" by default.
     * Logs information regarding the operation.
     *
     * @param testCode The test code.
     * @return The interval test 'Y' or 'N' value.
     */
    public String getIntervalTestYNValue(String testCode) {

        TestCode testCodeValues = testCodeRepository.findByTestCode(testCode);

        if (testCodeValues == null) {
            log.error("No test code found for: {}", testCode);
            return CRITICAL_VALUE_CHECK_N;
        }

        String intervalTestYN = testCodeValues.getIntervalTest() != null ? testCodeValues.getIntervalTest() : CRITICAL_VALUE_CHECK_N;
        return intervalTestYN;
    }

     Long getIntervalSequenceNumber(String specimenNumber, String testCode, String facilityId) {
        Long sequenceNumber = rlIntervalTestSpecimensRepository.findIntervalSeqNo(Long.valueOf(specimenNumber), facilityId, testCode);
        return sequenceNumber != null ? sequenceNumber : 1L;
    }

     String getIntervalTestDescription(String testCode, Long seqNumber) {

        String intervalTestDescription = rlIntervalTestDescRepository.findIntervalTestDescription(testCode, Math.toIntExact(seqNumber));
        return intervalTestDescription;

    }

     TestCode getDetailsByTestCode(String testCode) {
        TestCode testDescriptionDetails = testCodeRepository.findByTestCode(testCode);
        return testDescriptionDetails;
    }


    /**
     * Formats the given numeric string to include leading zeros and adjust its format based on its value.
     * Logs the operation steps for debugging and information purposes.
     * PROCEDURE NAME : GET_LEADING_ZEROS
     * @param finalResult The numeric string to format.
     * @return The formatted numeric string with leading zeros.
     * @throws IllegalArgumentException if the input string is not a valid numeric string.
     */
    public String getLeadingZeros(String finalResult) {
        try {
            // Convert the input string to a numeric value
            double finalResultDouble = Double.parseDouble(finalResult);
            double vFloor = Math.floor(finalResultDouble);
            String vResult = String.valueOf(Math.abs(finalResultDouble));

            if (finalResultDouble > 0) {
                if (vFloor == 0) {
                    if (finalResultDouble > 0) {
                        // Take the first 9 characters of the result
                        vResult = vResult.substring(0, Math.min(9, vResult.length()));
                        finalResult = "0" + vResult;
                    }
                } else if (vFloor < 0) {
                    if (finalResultDouble > 0 && finalResultDouble < 1) {
                        // Take the first 8 characters of the result
                        vResult = vResult.substring(0, Math.min(8, vResult.length()));
                        finalResult = "-0" + vResult;

                        if (Double.parseDouble(vResult) == 0) {
                            finalResult = "0";
                        }
                    }
                }
            } else {
                finalResult = "0";
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid input: finalResult must be a valid numeric string", e);
        }
        return finalResult;
    }

    /**
     * Retrieves the low and high values for the given test code and applies necessary formatting (leading zeros and decimals).
     * PROCEDURE NAME : get_zero_prefix_for_range
     * @param lowValue  The lower bound of the range as a string.
     * @param highValue The upper bound of the range as a string.
     * @param testCode  The test code to fetch the details for rounding and decimal precision.
     * @return A map containing formatted "lowValue" and "highValue".
     * @throws IllegalArgumentException if lowValue or highValue is invalid.
     */

     Map<String, Object> getZeroPrefixForRange(String lowValue, String highValue, String testCode) {
        String lowValueResult = null;
        String highValueResult = null;
        TestCode testCodeDetails = getDetailsByTestCode(testCode);
        String roundResultYn = null;
        Integer numberOfDecimals = 0;

        if(testCodeDetails != null) {
            roundResultYn = testCodeDetails.getRoundDecimal() != null ? testCodeDetails.getRoundDecimal() : null;
            numberOfDecimals = testCodeDetails.getNoOfDecimals() != null ? testCodeDetails.getNoOfDecimals() : 0;
        }

        Map<String, Object> ageRangeDetails = new HashMap<>();
        if (lowValue != null) {
            lowValueResult = getLeadingZeros(lowValue);
            lowValueResult = addZeroAfterResult(lowValueResult, numberOfDecimals, roundResultYn);
        }
        if (highValue != null) {
            highValueResult = getLeadingZeros(highValue);
            highValueResult = addZeroAfterResult(highValueResult, numberOfDecimals, roundResultYn);

        }
        ageRangeDetails.put("lowValue", lowValueResult);
        ageRangeDetails.put("highValue", highValueResult);
        return ageRangeDetails;
    }


    /**
     * Adjusts the numeric result to have the specified number of decimals, and applies rounding if required.
     * Logs the result after processing.
     * PROCEDURE NAME : ADD_ZERO_AFTER_RESULT
     * @param rRslt         The result to process (numeric string).
     * @param vNoOfDecimals  The required number of decimal places.
     * @param roundResultYn Flag indicating if rounding is needed ("Y" for yes).
     * @return The formatted numeric string with the specified decimals.
     * @throws IllegalArgumentException if the result is null or cannot be parsed as a number.
     */

    public String addZeroAfterResult(String rRslt, Integer vNoOfDecimals, String roundResultYn) {
        log.info("addZeroAfterResult called with rRslt='{}', vNoOfDecimals={}", rRslt, vNoOfDecimals);
        Integer lDecimalPosition = null;
        StringBuilder vResultBuilder = new StringBuilder(rRslt != null ? rRslt : "");
        String sql = getDecimalInfoQuery();
        log.debug("Executing decimal info SQL query: {}", sql);
        Object[] result = (Object[]) entityManager.createNativeQuery(sql)
                .setParameter("rRslt", rRslt)
                .getSingleResult();
        log.debug("Query result: {}", (Object) result);
        Integer lExistDecimals = result.length > 2 && result[1] != null ? Integer.parseInt(result[1].toString()) : null;
        Integer lInstDecimals = result.length > 2 && result[2] != null ? Integer.parseInt(result[2].toString()) : null;
        if (lInstDecimals != null && lInstDecimals == 0) {
            lExistDecimals = 0;
        }
        lDecimalPosition = lExistDecimals;
        if (lExistDecimals != null) {
            for (int i = lExistDecimals; i <= vNoOfDecimals - 1; i++) {
                if (lDecimalPosition == 0) {
                    vResultBuilder.append(".");
                }
                vResultBuilder.append("0");
                lDecimalPosition++;
            }
        }
        String vResult = vResultBuilder.toString();
        log.debug("Final result before length check: '{}'", vResult);
        if (vResult.length() > 10) {
            rRslt = vResult.substring(0, 10);
        } else {
            rRslt = vResult;
        }
        log.info("Returning result: '{}'", rRslt);
        return rRslt;
    }


    /**
     * Constructs a SQL query that extracts decimal-related information from a numeric string.
     * The query uses Oracle SQL functions to return:
     * The query is parameterized using a named bind variable {@code :rRslt}.
     *
     * @return A SQL query string that can be used to analyze the decimal structure of a numeric input.
     */
    private String getDecimalInfoQuery() {
        return "SELECT TO_NUMBER(:rRslt) - FLOOR(TO_NUMBER(:rRslt)), " +
                "LENGTH(SUBSTR(:rRslt, INSTR(:rRslt, '.') + 1)), " +
                "INSTR(:rRslt, '.') " +
                "FROM DUAL";
    }

    /**
     * Retrieves the previous test result details for a given specimen, patient, and facility.
     *
     * @param specimenNo   The specimen number.
     * @param patientId    The patient ID.
     * @param facilityId   The facility ID.
     * @param sortDirection Sorting direction (ASC/DESC).
     * @return List of Maps containing previous test result details.
     */
    public List<Map<String, Object>> getPreviousTestResultDetails(String specimenNo, String patientId, String facilityId, String sortDirection) {
        log.debug("Fetching previous test results for specimenNo: {}, patientId: {}, facilityId: {}, sortDirection: {}",
                specimenNo, patientId, facilityId, sortDirection);

        validateQueryParams(specimenNo, "Specimen Number");
        validateQueryParams(patientId, "Patient ID");
        validateQueryParams(facilityId, "Facility ID");

        Sort sort;
        if (sortDirection == null || sortDirection.isBlank() || "null".equals(sortDirection)) {
            // Default sort when sortDirection is not provided
            sort = Sort.by(Sort.Direction.ASC,
                    "groupSeqNo",
                    "id.groupTestCode",
                    "testSeqNo",
                    "id.testCode");
        } else {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
            sort = Sort.by(direction, "id.groupTestCode");
        }

        log.debug("Executing query to fetch previous test results...");
        List<RlTestResult> testDetailsAll = rlTestResultRepository.findPreviousTestResults(specimenNo, patientId, facilityId, sort);

        if (testDetailsAll.isEmpty()) {
            log.warn("No previous test results found for specimenNo: {}", specimenNo);
        }

        List<Map<String, Object>> testDetailsList = new ArrayList<>();

        for (RlTestResult testDetails : testDetailsAll) {
            if (testDetails != null) {
                Map<String, Object> previousTestResultDetails = new HashMap<>();
                previousTestResultDetails.put("testCode", testDetails.getId() != null ? testDetails.getId().getTestCode() : null);
                previousTestResultDetails.put("groupTestCode", testDetails.getId() != null ? testDetails.getId().getGroupTestCode() : null);
                previousTestResultDetails.put("numericPrefix", testDetails.getNumericPrefix());
                previousTestResultDetails.put("numericResult", testDetails.getNumericResult());
                previousTestResultDetails.put("commentResultDescription", testDetails.getResultCommentDesc1());
                previousTestResultDetails.put("commentResultCode", testDetails.getResultCommentCode1());
                previousTestResultDetails.put("techStatus", testDetails.getTechStatus());
                previousTestResultDetails.put("deltaStatus", testDetails.getDeltaStatus());
                previousTestResultDetails.put("qualityStatus", testDetails.getQltyStatus());
                previousTestResultDetails.put("commentStatus", testDetails.getCmntStatus());
                previousTestResultDetails.put("resultStatus", testDetails.getRsltStatus());
                previousTestResultDetails.put("pathStatus", testDetails.getPathStatus());
                previousTestResultDetails.put("sectionCode", testDetails.getSectionCode());
                previousTestResultDetails.put("isCommentEnable", "Y");
                if(testDetails.getResultCommentCode1() == null && testDetails.getResultCommentDesc1() == null){
                    previousTestResultDetails.put("isCommentEnable", "N");
                }
                testDetailsList.add(previousTestResultDetails);
            }
        }

        log.debug("Successfully fetched {} previous test results.", testDetailsList.size());
        return testDetailsList;
    }

    /**
     * Validates query parameters to ensure they are not null or empty.
     *
     * @param param The parameter value.
     * @param paramName The name of the parameter.
     */
    private void validateQueryParams(String param, String paramName) {
        if (param == null || param.isBlank()) {
            log.error("Validation failed: {} cannot be null or empty", paramName);
            throw new IllegalArgumentException(paramName + " cannot be null or empty");
        }
    }
    
    /**
     * Retrieves the previous test result details for a given specimen, patient, and facility.
     *
     * @param specimenNo   The specimen number.
     * @param patientId    The patient ID.
     * @param facilityId   The facility ID.
     * @param sortDirection Sorting direction (ASC/DESC).
     * @return List of Maps containing previous test result details.
     */
	public List<Map<String, Object>> getPreviousTestDetailCommentsByTestCode(String specimenNo, String patientId,
			String facilityId, String sortDirection, String testCode) {
		log.debug("Fetching previous test results for specimenNo: {}, patientId: {}, facilityId: {}, sortDirection: {}",
				specimenNo, patientId, facilityId, sortDirection);

		validateQueryParams(specimenNo, "Specimen Number");
		validateQueryParams(patientId, "Patient ID");
		validateQueryParams(facilityId, "Facility ID");

		Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
		Sort sort = Sort.by(direction, "id.groupTestCode"); // Dynamic sorting

		log.debug("Executing query to fetch previous test results...");
		List<RlTestResult> testDetailsComments = rlTestResultRepository.findPreviousTestResultCommentByTestCode(specimenNo, patientId, facilityId, sort, testCode);
		if (testDetailsComments == null || testDetailsComments.isEmpty()) {
			log.warn("No previous test results found for specimenNo: {}", specimenNo);
		}
        List<Map<String, Object>> previousTestResultDetailsList  = new ArrayList<>();
		if (testDetailsComments != null) {
            testDetailsComments.forEach(testDetailsComment -> addTestDetailsComments(testDetailsComment, previousTestResultDetailsList));
		}
		log.debug("Successfully fetched previous test results...");
		return previousTestResultDetailsList;
	}

    private static void addTestDetailsComments(RlTestResult testDetailsComment, List<Map<String, Object>> previousTestResultDetailsList) {
        Map<String, Object> previousTestResultDetails = new HashMap<>();
        if (testDetailsComment.getResultCommentCode2() != null) {
            previousTestResultDetails.put("resultCommentCode2", testDetailsComment.getResultCommentCode2());
        }
        if (testDetailsComment.getResultCommentDesc2() != null) {
            previousTestResultDetails.put("resultCommentDesc2", testDetailsComment.getResultCommentDesc2());
        }
        if (testDetailsComment.getResultCommentCode3() != null) {
            previousTestResultDetails.put("resultCommentCode3", testDetailsComment.getResultCommentCode3());
        }
        if (testDetailsComment.getResultCommentDesc3() != null) {
            previousTestResultDetails.put("resultCommentDesc3", testDetailsComment.getResultCommentDesc3());
        }
        if (testDetailsComment.getResultCommentCode4() != null) {
            previousTestResultDetails.put("resultCommentCode4", testDetailsComment.getResultCommentCode4());
        }
        if (testDetailsComment.getResultCommentDesc4() != null) {
            previousTestResultDetails.put("resultCommentDesc4", testDetailsComment.getResultCommentDesc4());
        }
        previousTestResultDetailsList.add(previousTestResultDetails);
    }

    @Override
    public RlTestResult getTestResultTestCode(String testCode){
        return rlTestResultRepository.getTestResultTestCode(testCode);
    }

    @Override
    public String checkNumericResult(String specimenNo, String facilityId, String testCode){
        return rlTestResultRepository.checkNumericResult(specimenNo, facilityId, testCode);
    }

    @Override
    public CheckResultCommentDTO checkResultComments(String specimenNo, String facilityId, String testCode){
        CheckResultCommentDTO testResultComments = rlTestResultRepository.findTestResultComments(specimenNo, facilityId, testCode);
        if(testResultComments == null){
            return new CheckResultCommentDTO();
        }
        return testResultComments;
    }

    public List<RlTestResult> getValidTestResultsBySpecimenNo(Long specimenNo) {
        if (specimenNo == null) {
            log.error("Specimen number cannot be null");
            throw new IllegalArgumentException("Specimen number cannot be null");
        }
        return rlTestResultRepository.findValidTestResults(specimenNo);
    }

    public  Integer getCountFromRlTestResult(String facilityId, String specimenNumber, String bloodGroup){

        Integer testCount = rlTestResultRepository.getCountForTestDetails(specimenNumber, bloodGroup, facilityId);
        return  testCount;
    }

}


