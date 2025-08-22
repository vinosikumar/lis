package com.first_review.service.impl;
import com.emlis.common.dto.AgeRangeResponseDTO;
import com.emlis.common.dto.RlTestResultDTO;
import com.emlis.common.enums.Sex;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.*;
import com.emlis.common.repository.SmMessageViewRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.first_review.client.ApiService;
import com.first_review.config.ApiEndpoints;
import com.first_review.constant.FirstReviewVariables;
import com.first_review.dto.InvestigationDetailsDTO;
import com.first_review.dto.PreUpdateDTO;
import com.first_review.exception.BusinessException;
import com.first_review.exception.ErrorCodes;
import com.first_review.exception.ErrorCodes;
import com.first_review.exception.ResourceNotFoundException;
import com.first_review.repository.*;

import com.first_review.service.FirstReviewService;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.util.UriComponentsBuilder;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class FirstReviewServiceImpl implements FirstReviewService {
    private final RlOutstWorkGroupLangVwRepository rlOutstWorkGroupLangVwRepository;
    private final ApiEndpoints apiEndpoints;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final ClinicalSectionRepository clinicalSectionRepository;
    private final RlRequestDetailRepository rlRequestDetailRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private static final String YES = "Y";
    private static final String NO = "N";
    private final TestCodeRepository testCodeRepository;
    private final AllowableCommentCodeRepository allowableCommentCodeRepository;
    private final AgeSexRangeRepository ageSexRangeRepository;
    private final RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
    private final RlParamRepository rlParamRepository;
    private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    private static final String PREFIX_NEGATIVE = "-";
    private static final String PREFIX_LESS_THAN = "<";
    private static final String PREFIX_GREATER_THAN = ">";
    private final SmMessageViewRepository smMessageViewRepository;
    private final FirstReviewRepository firstReviewRepository;


    @Override
    public List<Map<String, Object>> getAllUsersMarker(String facility, String languageId)
            throws IOException, InterruptedException {


        List<Map<String, Object>> uppercaseResult = rlOutstWorkGroupLangVwRepository.getListOfUserMarker(facility,
                languageId);
        return uppercaseResult.stream().map(this::convertKeysToCamelCase).collect(Collectors.toList());
    }

    private Map<String, Object> convertKeysToCamelCase(Map<String, Object> map) {
        Map<String, Object> camelCaseMap = new LinkedHashMap<>();
        map.forEach((key, value) -> {
            String camelCaseKey = toCamelCase(key);
            camelCaseMap.put(camelCaseKey, value);
        });
        return camelCaseMap;
    }

    private String toCamelCase(String key) {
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

    @Override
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

        List<Map<String, Object>> currentSpecimenHistoryMap = objectMapper.readValue(responseMap.body(), List.class);
        return currentSpecimenHistoryMap;
    }


    @Override
    public Map<String, List<String>> getClinicalTextCodeAndDescription(String sectionCode, String languageId) {
        log.info("Entering into getClinicalTextCodeAndDescription from Order Service - Section Code: {}, Language ID: {}", sectionCode, languageId);

        List<Object[]> clinicalData = clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId);
        if (clinicalData == null || clinicalData.isEmpty()) {
            log.warn("No clinical text codes and descriptions found for Section Code: {}, Language ID: {}", sectionCode, languageId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No clinical text codes and descriptions found for the given section code and language ID.");
        }

        Map<String, List<String>> clinicalTextCodeMap = new LinkedHashMap<>();
        for (Object[] formattedData : clinicalData) {
            String key = (String) formattedData[0];
            String value1 = (String) formattedData[1];
            String value2 = (String) formattedData[2];

            clinicalTextCodeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(value1);
            clinicalTextCodeMap.get(key).add(value2);
        }
        log.info("Returning clinical text codes and descriptions map with size: {}", clinicalTextCodeMap.size());
        return clinicalTextCodeMap;
    }
    
    private void validatePathVariable(String value, String variableName) {
        if (value == null || value.isBlank()) {
            log.warn("Invalid {} received", value);
            throw new IllegalArgumentException(variableName + " cannot be null or blank.");
        }
    }


    private void validateQueryParams(String value, String variableName) {
        if (value == null || value.isBlank()) {
            log.error("Invalid {} received.It cannot be null or empty", value);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                    variableName + " cannot be null or empty");
        }
    }


    @Override
    public double calcNumericResult(String numericResultYn, String numericPrefix, Double numericResult, int noOfDecimals, int significantDigit) {
        double finalResult = 0.0;
        if ("Y".equalsIgnoreCase(numericResultYn)) {
            if (numericPrefix != null && numericResult != null) {

                double nNumericResult = 0.0;
                double cNumericResult = 0.0;

                switch (numericPrefix) {
                    case "+":
                        nNumericResult = numericResult * 1;
                        cNumericResult = nNumericResult;
                        break;
                    case "-":
                        nNumericResult = numericResult;
                        cNumericResult = numericResult * -1;
                        break;
                    case ">":
                        nNumericResult = numericResult;
                        cNumericResult = numericResult + 1;
                        break;
                    case "<":
                        nNumericResult = numericResult;
                        cNumericResult = numericResult - 1;
                        break;
                    default:
                        nNumericResult = numericResult; // Default case
                        cNumericResult = numericResult;
                        break;
                }
                finalResult = nNumericResult;
                // Handling decimal precision & significant digits
                if (noOfDecimals != 0 || significantDigit != 0) {
                    Map<String, Object> significantDecimalDigits = checkSignificantDecimalDigits(nNumericResult,
                            noOfDecimals, significantDigit);

                    Object finalResultObj = significantDecimalDigits.get("finalResult");
                    if (finalResultObj instanceof Number) {
                        finalResult = ((Number) finalResultObj).doubleValue();
                    } else if (finalResultObj instanceof String) {
                        finalResult = Double.parseDouble((String) finalResultObj);
                    }
                    boolean significantDigitsApplied = Boolean.parseBoolean(
                            String.valueOf(significantDecimalDigits.get("significantDigitsApplied")));

                }
                String getLeadingZeros = getLeadingZeros(numericResult);
            }
        }
        return finalResult;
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

    public static String getLeadingZeros(double finalResult) {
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
    public String getRequestDetailStatus(String specimenNo, String patientId, String testCode, String facilityId){
        log.debug("Fetching request detail status for SpecimenNo: {}, PatientId: {}, TestCode: {}, FacilityId: {}", specimenNo, patientId, testCode, facilityId);
        String vStat = null;
        Integer vCount = null;

        List<Object[]> requestDetailStatus = rlRequestDetailRepository.requestDetailStatus(specimenNo, patientId, testCode, facilityId);
        for(Object[] value : requestDetailStatus){
            vStat = value[0].toString();
            break;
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

    private String getTotalAgeInDays(String patientId) throws IOException, InterruptedException {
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
    public String storeAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment)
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
                highLowInd = FirstReviewVariables.L;  // Assuming L is the low value indicator
            } else if (numericResult < dto.getAgeRangeLow()) {
                highLowInd = FirstReviewVariables.L;
            } else if (numericResult.equals(dto.getAgeRangeHigh()) && ">".equals(dto.getNumericPrefix())) {
                highLowInd = FirstReviewVariables.H;  // Assuming H is the high value indicator
            } else if (numericResult > dto.getAgeRangeHigh()) {
                highLowInd = FirstReviewVariables.H;
            } else {
                highLowInd = null;
            }
        }

        // Handle reference range comment increment
        if (incrRefRangeComment > 0) {
            dto.setTestRefRangeComment(reportRefComment);
        }

        return highLowInd;
    }

    private void setAgeRangeFromTestCode(RlTestResultDTO dto) {
        Optional<TestCode> range = Optional.ofNullable(testCodeRepository.findByTestCode(dto.getTestCode()));
        range.ifPresent(r -> {
            dto.setAgeRangeLow(Double.valueOf(Optional.ofNullable(r.getPhysicianLowValue()).orElse(r.getLowValueNormal())));
            dto.setAgeRangeHigh(Double.valueOf(Optional.ofNullable(r.getPhysicianHighValue()).orElse(r.getHighValueNormal())));
        });
    }
    private Double parseNumericResult(String result, String prefix) {
        if (StringUtils.isBlank(result)) return null;
        try {
            double value = Double.parseDouble(result);
            return "-".equals(prefix) ? -1 * value : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void getMdroYn(RlTestResultDTO dto) {
        if (dto.getResultCommentCode1() != null) {
            String mdroYn = allowableCommentCodeRepository
                    .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode1(), dto.getTestCode());
            dto.setNdMdroYn1(mdroYn != null ? mdroYn : "N");
        }
        if (dto.getResultCommentCode2() != null) {
            String mdroYn = allowableCommentCodeRepository
                    .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode2(), dto.getTestCode());
            dto.setNdMdroYn2(mdroYn != null ? mdroYn : "N");
        }
        if (dto.getResultCommentCode3() != null) {
            String mdroYn = allowableCommentCodeRepository
                    .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode3(), dto.getTestCode());
            dto.setNdMdroYn3(mdroYn != null ? mdroYn : "N");
        }
        if (dto.getResultCommentCode4() != null) {
            String mdroYn = allowableCommentCodeRepository
                    .findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode4(), dto.getTestCode());
            dto.setNdMdroYn4(mdroYn != null ? mdroYn : "N");
        }
    }
    /**
     * Procedure : GET_GROUP_TEST_DESC
     * Retrieves the description and status for a given group test code and language ID.
     * @param groupTestCode The test code to look up. Must not be null or empty.
     * @param languageId The language identifier for the description. Must not be null or empty.
     *
     * @return A Map containing two entries:
     *         - "vStat": Status of the operation ("Y" for success, "N" for failure)
     *         - "vLongDesc": The long description of the test code, or null if not found
     *
     * @throws ResourceNotFoundException If no test is found for the given group test code
     */
    private Map<String, String> getGroupTestDesc(String groupTestCode,String languageId) {
        log.debug("Retrieving test description for group test code: {}, languageId: {}", groupTestCode, languageId);


        Map<String, String> result = new HashMap<>();
        result.put("vStat", "N");
        result.put("vLongDesc", null);

        if (groupTestCode == null || groupTestCode.trim().isEmpty()||languageId == null || languageId.trim().isEmpty()) {
            log.warn("Invalid group test code provided");
            return result;
        }
        Object[] data = firstReviewRepository.findGroupTestDescription(groupTestCode,languageId);
        if (data == null || data.length < 2) {
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"No test found for group test code: ");
        }
        else{
            result.put("vLongDesc", (String) data[0]);
            result.put("vStat", "Y");
        }
       return result;
    }





    //ADD_ZERO_AFTER_RESULT
    private Map<String, Object> addZeroAfterResult(double numericResult, int noOfDecimals, String roundResultYn) {
        Map<String, Object> resultMap = new HashMap<>();

        double numericResultValue = numericResult;
        int existDecimals = 0;
        int decimalPosition = 0;
        StringBuilder result = new StringBuilder(String.format("%.10f", numericResult));

        String[] parts = String.valueOf(numericResult).split("\\.");
        if (parts.length > 1) {
            existDecimals = parts[1].length();
        }

        if ("Y".equalsIgnoreCase(roundResultYn)) {
            numericResultValue = Math.round(numericResultValue * Math.pow(10, noOfDecimals))
                    / Math.pow(10, noOfDecimals);
            numericResult = numericResultValue;
        }

        decimalPosition = existDecimals;

        for (int i = decimalPosition; i < noOfDecimals; i++) {
            if (decimalPosition == 0) {
                result.append(".");
            }
            result.append("0");
            decimalPosition++;
        }

        if (result.length() > 10) {
            result.setLength(10);
        }

        resultMap.put("formattedResult", result.toString());
        return resultMap;
    }

    private Long getIntervalSequenceNumber(String specimenNumber, String testCode, String facilityId) {
        return rlIntervalTestSpecimensRepository.findIntervalSeqNo(Long.valueOf(specimenNumber), facilityId, testCode);
    }

    //GET_AGE_RANGE_IN_RESULT
    public Map<String, Object> getAgeRangeInResult(String sex, String age, String testCode, String specimenNumber,
                                                   String facilityId, String numericPrefix, double numericResult)
            throws IOException, InterruptedException, IllegalArgumentException {

        // Retrieve test details for the given testCode
        TestCode testDetails = getDetailsByTestCode(testCode);
        Double physicianLowValue = testDetails != null && testDetails.getPhysicianLowValue() != null ? Double.valueOf(testDetails.getPhysicianLowValue()) : null;
        Double physicianHighValue = testDetails != null && testDetails.getPhysicianHighValue() != null ? Double.valueOf(testDetails.getPhysicianHighValue()) : null;
        String ageRangeLow = "", ageRangeHigh = "";
        String sexRangeYN = testDetails.getAgeSexRange();
        String testDetailsTestCode = testDetails.getTestCode();
        String testMethodCode = testDetails.getTestMethod();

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

            // Fetch age range for the specified sex
            if ("M".equalsIgnoreCase(sex) || "F".equalsIgnoreCase(sex) || "U".equalsIgnoreCase(sex)) {
                ageRangeReports = getAgeRangeForReporting(testCode, testMethodCode, intervalSequenceNumber, sex, age,
                        facilityId);
                ageRangeLow = ageRangeReports.get("vLowValue").toString();
                ageRangeHigh = ageRangeReports.get("vHighValue").toString();
            }

            // Check if valid age range reports are found
            if ("Y".equals(ageRangeReports.get("status"))) {
                ageRangeLow = ageRangeReports.get("vLowValue").toString();
                ageRangeHigh = ageRangeReports.get("vHighValue").toString();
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
            ageRangeLow = ageDetails[0] != null ? ageDetails[0].toString() : null;
            ageRangeHigh = ageDetails[1] != null ? ageDetails[1].toString() : null;
            if (ageDetails[0] == null && ageDetails[1] == null) {
                ageRangeLow = String.valueOf(physicianLowValue);
                ageRangeHigh = String.valueOf(physicianHighValue);
            }

        }
        double l_numeric_result;
        if (PREFIX_NEGATIVE.equals(numericPrefix)) {
            l_numeric_result = numericResult * -1;
        } else {
            l_numeric_result = numericResult;
        }


        // Convert String to double, handling potential NumberFormatException
        double ageRangeLowVal = 0.0;
        double ageRangeHighVal = 0.0;
        if (ageRangeLow != null && ageRangeHigh != null) {
            ageRangeLowVal = ageRangeLow.isEmpty() ? 0.0 : Double.parseDouble(ageRangeLow);
            ageRangeHighVal = ageRangeHigh.isEmpty() ? 0.0 : Double.parseDouble(ageRangeHigh);
        }
        char v_high_low_ind;
        Map<String, Object> ndValue = rlParamRepository.getRlParamData();

        if (Double.compare(l_numeric_result, ageRangeLowVal) == 0 && PREFIX_LESS_THAN.equals(numericPrefix)) {
            v_high_low_ind = (char) ndValue.get("lowValueInd");
        } else if (l_numeric_result < ageRangeLowVal) {
            v_high_low_ind = (char) ndValue.get("lowValueInd");
        } else if (Double.compare(l_numeric_result, ageRangeHighVal) == 0 && PREFIX_GREATER_THAN.equals(numericPrefix)) {
            v_high_low_ind = (char) ndValue.get("highValueInd");
        } else if (l_numeric_result > ageRangeHighVal) {
            v_high_low_ind = (char) ndValue.get("highValueInd");
        } else {
            v_high_low_ind = ' ';
        }


        // Add the retrieved age range values to the result map
        ageRangeDetails.put("ageRangeLow", ageRangeLow);
        ageRangeDetails.put("ageRangeHigh", ageRangeHigh);
        ageRangeDetails.put("highLowIndicator", v_high_low_ind);
        ageRangeDetails.put("vStatus", ageRangeReports.get("status"));
        // Log the final age range details
        log.debug("Age range details for testCode: {}: Low: {}, High: {}", testCode, ageRangeLow, ageRangeHigh);

        return ageRangeDetails;
    }

    private TestCode getDetailsByTestCode(String testCode) {
        return testCodeRepository.findByTestCode(testCode);
    }

    //GET_AGE_RANGE_FOR_REPORTING
    private Map<String, Object> getAgeRangeForReporting(String testCode, String testMethodCode,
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
                                    .fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age);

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
    public InvestigationDetailsDTO getInvestigationDetails(String specimenNo, String languageId, String userId)
            throws IOException, InterruptedException {
        validateInputParams(new Object[][] { { "Specimen number", specimenNo }, { "LanguageId", specimenNo } });
        Map<String, String> specimenDetailsMap = getSpecimenDetails(specimenNo);
        String patientId = specimenDetailsMap.get("patientId");
        String facilityId = specimenDetailsMap.get("facilityId");
        String sectionCode = specimenDetailsMap.get("sectionCode");
        LocalDateTime specimenRegisteredDate = convertToLocalDateTime(specimenDetailsMap.get("specimenRegisteredTime"));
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
                    exceptionMessage.get(ErrorKeyWord.ERROR_CODE) + "- "+ exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
        }
        log.debug("API call successful. Response body: {}", rlTestResultResponse.body());
        List<Map<String, Object>> rlTestResultMap = objectMapper.readValue(rlTestResultResponse.body(),
                new TypeReference<>() {
                });
        List<Map<String, String>> previousDate = getPreviousSpecimenDates(patientId, specimenNo, facilityId,
                sectionCode, specimenRegisteredDate);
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
            for (int i = 1; i < previousDate
                    .size(); i++) { /* Skip the first previous specimenNo for the given patientId */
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
        for (Map<String, Object> result : rlTestResultMap) {
            String testCode = result.get("testCode").toString();
            String groupTestCode = result.get("groupTestCode").toString();
            log.debug("Processing testCode: {}", testCode);
            String resultCommentCode1 = result.get("resultCommentCode1") != null ? result.get("resultCommentCode1").toString() : null;
            String resultCommentCode2 = result.get("resultCommentCode2") != null ? result.get("resultCommentCode2").toString() : null;
            String resultCommentCode3 = result.get("resultCommentCode3") != null ? result.get("resultCommentCode3").toString() : null;
            String resultCommentCode4 = result.get("resultCommentCode4") != null ? result.get("resultCommentCode4").toString() : null;
            String resultCommentDesc1 = result.get("resultCommentDesc1") != null ? result.get("resultCommentDesc1").toString() : null;
            String resultCommentDesc2 = result.get("resultCommentDesc2") != null ? result.get("resultCommentDesc2").toString() : null;
            String resultCommentDesc3 = result.get("resultCommentDesc3") != null ? result.get("resultCommentDesc3").toString() : null;
            String resultCommentDesc4 = result.get("resultCommentDesc4") != null ? result.get("resultCommentDesc4").toString() : null;
            PreUpdateDTO value = getPreUpdateDTO(result, facilityId, resultCommentCode1, patientId);
            investigationDetailService.preUpdate(value, sectionCode, facilityId, userId, String.valueOf(1));
            Map<String, Object> postQueryResult = postQuery(specimenNo, patientId, result.get("testCode").toString(), facilityId, languageId, resultCommentCode1);
            String groupCode = postQueryResult.get("code") != null ? postQueryResult.get("code").toString() : null;
            InvestigationDTO investigationDTO = new InvestigationDTO();
            investigationDTO.setTest(testCode);
            investigationDTO.setGroup(groupTestCode);
            investigationDTO.setGroupCode(groupCode);
            investigationDTO.setColorCodeForGroup(postQueryResult.get("colorCodeForGroup") != null
                    ? postQueryResult.get("colorCodeForGroup").toString()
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
            investigationDTO.setResultCommentCriticalCheck(postQueryResult.get("resultCommentCriticalCheck") != null ? postQueryResult.get("resultCommentCriticalCheck").toString() : null);
            previousResultsMap.computeIfPresent(testCode, (key, previousResult) -> {
                investigationDTO.setPreviousSpecimen(firstKey);
                investigationDTO.setPreviousSpecimenRegistered(firstKeyDate);
                investigationDTO.setPreviousResult(previousResult.get("prevNumericResult"));
                investigationDTO.setPreviousNumeric(previousResult.get("prevNumericPrefix"));
                return previousResult;
            });
            if (TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForGroup"))
                    && TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForTest"))) {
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
                String addWork = result.get("addWorkCount") != null ? result.get("addWorkCount").toString() : null;
                investigationDTO.setResultCommentCode1(resultCommentCode1);
                investigationDTO.setResultCommentCode2(resultCommentCode2);
                investigationDTO.setResultCommentCode3(resultCommentCode3);
                investigationDTO.setResultCommentCode4(resultCommentCode4);
                investigationDTO.setResultCommentDesc1(resultCommentDesc1);
                investigationDTO.setResultCommentDesc2(resultCommentDesc2);
                investigationDTO.setResultCommentDesc3(resultCommentDesc3);
                investigationDTO.setResultCommentDesc4(resultCommentDesc4);
                investigationDTO.setAddWork(addWork);
            }
            investigationList.add(investigationDTO);
            log.debug("Created InvestigationDTO: {}", investigationDTO);
        }
        investigationDetailsDTO.setInvestigationDetailsList(investigationList);
        investigationDetailsDTO.setSpecimenDetailsList(previousSpecimenDetailsList);
        log.debug("Total number of investigations fetched: {}", investigationList.size());
        investigationDetailsDTO.setEnableDisableModify(getUserDepartmentModifyResult(userId, facilityId, sectionCode, languageId));
        return investigationDetailsDTO;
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

    private Map<String, String> getSpecimenDetails(String specimenNo) throws IOException, InterruptedException {
        String specimenDetailsUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
                .pathSegment("api", "registration", "specimen-details", specimenNo).toUriString();
        HttpResponse<String> specimenDetailsResponse = apiService.makeApiCallForGet(specimenDetailsUrl);
        return objectMapper.readValue(specimenDetailsResponse.body(), new TypeReference<>() {
        });
    }

    /**
     * Procedure : GET_TEST_CODE_DESC
     * Retrieves and processes test code details for a given test code, specimen, language, and facility.
     *
     * @param testCode    The test code to look up
     * @param specimenNo  The specimen number associated with the test
     * @param languageId  The language identifier for localization
     * @param facilityId  The facility identifier
     * @return "Y" if the operation is successful, "N" if an error occurs
     * @throws IOException              If an I/O error occurs during the operation
     * @throws InterruptedException     If the operation is interrupted
     * @throws BusinessException        If no data is found for the given parameters
     */
    private String getTestCodeDesc(String testCode,String specimenNo, String languageId,String facilityId)throws IOException, InterruptedException{
        String mtableName = "RL_TEST_CODE";
        int testUnits=0;
        String vStat = "Y";
        try {
        String longDesc= firstReviewRepository.findLongDescByTestCodeAndLanguage(testCode,languageId);
        Map<String, Object> testCodeDetails=firstReviewRepository.findTestCodeDetails(testCode);
        if (testCodeDetails != null) {
                testUnits = (Integer) testCodeDetails.get("testUnits");
                String shortDesc = firstReviewRepository.findShortDescByUomCode(testUnits);
            if (shortDesc != null) {
                testUnits = (Integer) testCodeDetails.get("testUnits");
            }
        }
            int intervalSeqNo = 1;
            String testMethodCode = firstReviewRepository.findTestMethodCode(testCode, facilityId);
            int intervalTestYn = firstReviewRepository.checkIntervalSpecimen(specimenNo, facilityId,testCode);
        } catch (EmptyResultDataAccessException e) {
            log.error("No data found for patientId: {}", specimenNo, e);
            vStat = "N";
            throw new BusinessException(ErrorCodes.ERROR_SY0127, ErrorCodes.ERROR_SY0127 + "- "
                    + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
        }

        return vStat;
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
    public InvestigationDetailsDTO getInvestigationDetails(String specimenNo, String languageId, String userId)
            throws IOException, InterruptedException {
        validateInputParams(new Object[][] { { "Specimen number", specimenNo }, { "LanguageId", specimenNo } });
        Map<String, String> specimenDetailsMap = getSpecimenDetails(specimenNo);
        String patientId = specimenDetailsMap.get("patientId");
        String facilityId = specimenDetailsMap.get("facilityId");
        String sectionCode = specimenDetailsMap.get("sectionCode");
        LocalDateTime specimenRegisteredDate = convertToLocalDateTime(specimenDetailsMap.get("specimenRegisteredTime"));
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
                    exceptionMessage.get(ErrorKeyWord.ERROR_CODE) + "- "+ exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
        }
        log.debug("API call successful. Response body: {}", rlTestResultResponse.body());
        List<Map<String, Object>> rlTestResultMap = objectMapper.readValue(rlTestResultResponse.body(),
                new TypeReference<>() {
                });
        List<Map<String, String>> previousDate = getPreviousSpecimenDates(patientId, specimenNo, facilityId,
                sectionCode, specimenRegisteredDate);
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
            for (int i = 1; i < previousDate
                    .size(); i++) { /* Skip the first previous specimenNo for the given patientId */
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
        for (Map<String, Object> result : rlTestResultMap) {
            String testCode = result.get("testCode").toString();
            String groupTestCode = result.get("groupTestCode").toString();
            log.debug("Processing testCode: {}", testCode);
            String resultCommentCode1 = result.get("resultCommentCode1") != null ? result.get("resultCommentCode1").toString() : null;
            String resultCommentCode2 = result.get("resultCommentCode2") != null ? result.get("resultCommentCode2").toString() : null;
            String resultCommentCode3 = result.get("resultCommentCode3") != null ? result.get("resultCommentCode3").toString() : null;
            String resultCommentCode4 = result.get("resultCommentCode4") != null ? result.get("resultCommentCode4").toString() : null;
            String resultCommentDesc1 = result.get("resultCommentDesc1") != null ? result.get("resultCommentDesc1").toString() : null;
            String resultCommentDesc2 = result.get("resultCommentDesc2") != null ? result.get("resultCommentDesc2").toString() : null;
            String resultCommentDesc3 = result.get("resultCommentDesc3") != null ? result.get("resultCommentDesc3").toString() : null;
            String resultCommentDesc4 = result.get("resultCommentDesc4") != null ? result.get("resultCommentDesc4").toString() : null;
            PreUpdateDTO value = getPreUpdateDTO(result, facilityId, resultCommentCode1, patientId);
            investigationDetailService.preUpdate(value, sectionCode, facilityId, userId, String.valueOf(1));
            Map<String, Object> postQueryResult = postQuery(specimenNo, patientId, result.get("testCode").toString(), facilityId, languageId, resultCommentCode1);
            String groupCode = postQueryResult.get("code") != null ? postQueryResult.get("code").toString() : null;
            InvestigationDTO investigationDTO = new InvestigationDTO();
            investigationDTO.setTest(testCode);
            investigationDTO.setGroup(groupTestCode);
            investigationDTO.setGroupCode(groupCode);
            investigationDTO.setColorCodeForGroup(postQueryResult.get("colorCodeForGroup") != null
                    ? postQueryResult.get("colorCodeForGroup").toString()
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
            investigationDTO.setResultCommentCriticalCheck(postQueryResult.get("resultCommentCriticalCheck") != null ? postQueryResult.get("resultCommentCriticalCheck").toString() : null);
            previousResultsMap.computeIfPresent(testCode, (key, previousResult) -> {
                investigationDTO.setPreviousSpecimen(firstKey);
                investigationDTO.setPreviousSpecimenRegistered(firstKeyDate);
                investigationDTO.setPreviousResult(previousResult.get("prevNumericResult"));
                investigationDTO.setPreviousNumeric(previousResult.get("prevNumericPrefix"));
                return previousResult;
            });
            if (TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForGroup"))
                    && TestStatusEnum.COMPLETED.getValue().equals(postQueryResult.get("colorCodeForTest"))) {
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
                String addWork = result.get("addWorkCount") != null ? result.get("addWorkCount").toString() : null;
                investigationDTO.setResultCommentCode1(resultCommentCode1);
                investigationDTO.setResultCommentCode2(resultCommentCode2);
                investigationDTO.setResultCommentCode3(resultCommentCode3);
                investigationDTO.setResultCommentCode4(resultCommentCode4);
                investigationDTO.setResultCommentDesc1(resultCommentDesc1);
                investigationDTO.setResultCommentDesc2(resultCommentDesc2);
                investigationDTO.setResultCommentDesc3(resultCommentDesc3);
                investigationDTO.setResultCommentDesc4(resultCommentDesc4);
                investigationDTO.setAddWork(addWork);
            }
            investigationList.add(investigationDTO);
            log.debug("Created InvestigationDTO: {}", investigationDTO);
        }
        investigationDetailsDTO.setInvestigationDetailsList(investigationList);
        investigationDetailsDTO.setSpecimenDetailsList(previousSpecimenDetailsList);
        log.debug("Total number of investigations fetched: {}", investigationList.size());
        investigationDetailsDTO.setEnableDisableModify(getUserDepartmentModifyResult(userId, facilityId, sectionCode, languageId));
        return investigationDetailsDTO;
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

    private Map<String, String> getSpecimenDetails(String specimenNo) throws IOException, InterruptedException {
        String specimenDetailsUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
                .pathSegment("api", "registration", "specimen-details", specimenNo).toUriString();
        HttpResponse<String> specimenDetailsResponse = apiService.makeApiCallForGet(specimenDetailsUrl);
        return objectMapper.readValue(specimenDetailsResponse.body(), new TypeReference<>() {
        });
    }

}
