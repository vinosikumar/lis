package com.acknowledge.service.impl;

import java.io.IOException;
import java.net.BindException;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.*;

import com.acknowledge.enums.EpisodeType;
import com.acknowledge.enums.LocationAccessTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.acknowledge.client.ApiService;
import com.acknowledge.config.ApiEndpoints;
import com.acknowledge.dto.SpecimenDto;
import com.acknowledge.exception.BusinessException;
import com.acknowledge.exception.ErrorCodes;
import com.acknowledge.repository.IpNursingUnitLangRepository;
import com.acknowledge.repository.MpPatientMastRepository;
import com.acknowledge.repository.OpClinicLangViewRepository;
import com.acknowledge.repository.OrderHistoryRepository;
import com.acknowledge.repository.RlPatientMasterRepository;
import com.acknowledge.repository.RlReferralLangVwRepository;
import com.acknowledge.repository.RlRequestDetailRepository;
import com.acknowledge.repository.RlRequestHeaderRepository;
import com.acknowledge.repository.RlSpecimensForVerifyRepository;
import com.acknowledge.repository.SmFunctionControlRepository;
import com.acknowledge.repository.SmMessageViewRepository;
import com.acknowledge.service.PostQueryService;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostQueryServiceImpl implements PostQueryService {

    private final SmMessageViewRepository smMessageViewRepository;
    private final RlPatientMasterRepository rlPatientMasterRepository;
    private final MpPatientMastRepository mpPatientMastRepository;
    private final AcknowledgeServiceImpl acknowledgeService;
    private final RlReferralLangVwRepository rlReferralLangVwRepository;
    private final IpNursingUnitLangRepository ipNursingUnitLangRepository;
    private final OpClinicLangViewRepository opClinicLangViewRepository;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    public static final String VAR_S = "S";
    public static final String VAR_N = "N";
    public final RlRequestDetailRepository rlRequestDetailRepository;
    public final SmFunctionControlRepository smFunctionControlRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final RlSpecimensForVerifyRepository rlSpecimensForVerifyRepository;
    public static final String DATE_FORMAT_DDMMYYYY = "dd/MM/yyyy";
    
    private final ApiEndpoints apiEndpoints;


    /**
     * Procedure name : FETCH_REFERRAL_PATIENT_DTL
     * Fetches referral patient details based on the provided patient ID and language ID.
     * <p>
     * This method retrieves the patient details from the database. It throws a BusinessException
     * if no records or multiple records are found for the given patient ID.
     *
     * @param patientId  the ID of the patient
     * @param languageId the language ID used to retrieve the localized error message
     * @return a map containing patient details such as short name, actual patient ID, sex, actual DOB flag, and date of birth
     * @throws BusinessException if no patient is found or if multiple patients are found
     */

    public Map<String, Object> fetchReferralPatientDetails(String patientId, String languageId) {
        List<Object[]> result = rlPatientMasterRepository.fetchReferralPatientDetails(patientId, languageId);

        if (result.isEmpty()) {
            throw new BusinessException( ErrorCodes.ERROR_RL3084,  ErrorCodes.ERROR_RL3084 +"- "+ acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084, languageId));
        }
        if (result.size() > 1) {
            throw new BusinessException( ErrorCodes.ERROR_RL3080,  ErrorCodes.ERROR_RL3080 +"- "+ acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080, languageId));
        }

        Object[] patientDetails = result.get(0);

        Map<String, Object> patientDetailsMap = new LinkedHashMap<>();
        patientDetailsMap.put("shortName", patientDetails[0]);
        patientDetailsMap.put("actualPatientId", patientDetails[1]);
        patientDetailsMap.put("sex", patientDetails[2]);
        patientDetailsMap.put("actualDobYn", patientDetails[3]);
        patientDetailsMap.put("dateOfBirth", patientDetails[4]);

        return patientDetailsMap;
    }


    /**
     * Procedure name : FETCH_IN_OUT_PATIENT_DTL
     * Fetches in/out patient details based on the provided patient ID and language ID.
     * <p>
     * This method retrieves patient details from the database. It throws a BusinessException
     * if no records or multiple records are found for the given patient ID.
     *
     * @param patientId  the ID of the patient
     * @param languageId the language ID used to retrieve the localized error message
     * @return a map containing patient details such as short name, sex, date of birth, and actual DOB flag
     * @throws BusinessException if no patient is found or if multiple patients are found
     */

    public Map<String, Object> fetchInOutPatientDetails(String patientId, String languageId) {
        List<Object[]> result = mpPatientMastRepository.fetchInOutPatientDetails(patientId, languageId);

        if (result.isEmpty()) {
            throw new BusinessException( ErrorCodes.ERROR_RL3084,  ErrorCodes.ERROR_RL3084 +"- "+ acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084, languageId));
        }
        if (result.size() > 1) {
            throw new BusinessException( ErrorCodes.ERROR_RL3080,  ErrorCodes.ERROR_RL3080 +"- "+ acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080, languageId));
        }

        Object[] patientDetails = result.get(0);

        Map<String, Object> patientDetailsMap = new LinkedHashMap<>();
        patientDetailsMap.put("shortName", patientDetails[0]);
        patientDetailsMap.put("sex", patientDetails[1]);
        patientDetailsMap.put("dateOfBirth", patientDetails[2]);
        patientDetailsMap.put("actualDobYn", patientDetails[3]);

        return patientDetailsMap;
    }


    /**
     * Procedure name : GET_REFERRAL
     * Retrieves the referral description based on the provided source code and language ID.
     * <p>
     * This method fetches the referral description from the repository. If any exception occurs
     * during the process, it throws a BusinessException with a localized error message.
     *
     * @param sourceCode the source code of the referral
     * @param languageId the language ID used to retrieve the localized error message
     * @return the referral description as a string
     * @throws BusinessException if an exception occurs while fetching the referral description
     */

    public String getReferral(String sourceCode, String languageId) {
        try {
            return rlReferralLangVwRepository.findReferralDescription(sourceCode, languageId);
        } catch (Exception e) {
            throw new BusinessException(ErrorCodes.ERROR_SY0127,  ErrorCodes.ERROR_SY0127 +"- "+ acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
        }
    }

    /**
     * Procedure name : GET_WARD
     * Retrieves the ward description based on the provided source code, facility ID, and language ID.
     * <p>
     * This method fetches the ward description from the repository. If an exception occurs during the process,
     * it throws a BusinessException with a localized error message.
     *
     * @param sourceCode  the source code of the ward
     * @param facilityId  the ID of the facility
     * @param languageId  the language ID used to retrieve the localized error message
     * @return the ward description as a string
     * @throws BusinessException if an exception occurs while fetching the ward description
     */

    public String getWard(String sourceCode, String facilityId, String languageId) {
        try {
            return ipNursingUnitLangRepository.findWardDescription(facilityId, sourceCode, languageId);
        } catch (Exception e) {
            throw new BusinessException(ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " + acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
        }
    }

    /**
     * Procedure name : GET_CLINIC
     * Retrieves the clinic description based on the provided source code, facility ID, and language ID.
     * <p>
     * This method fetches the clinic description from the repository. If an exception occurs during the process,
     * it throws a BusinessException with a localized error message.
     *
     * @param sourceCode  the source code of the clinic
     * @param facilityId  the ID of the facility
     * @param languageId  the language ID used to retrieve the localized error message
     * @return the clinic description as a string
     * @throws BusinessException if an exception occurs while fetching the clinic description
     */

    public String getClinic(String sourceCode, String facilityId, String languageId) {
        try {
            return opClinicLangViewRepository.findClinicDescription(facilityId, sourceCode, languageId);
        } catch (Exception e) {
            throw new BusinessException(ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " +
                            acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
        }
    }

    public String getSpecimenVisualAttribute(String urgentIndicator) {
        if ("U".equalsIgnoreCase(urgentIndicator)) {
            return "URGENT_VA";
        } else if ("S".equalsIgnoreCase(urgentIndicator)) {
            return "STAT_VA";
        } else if ("R".equalsIgnoreCase(urgentIndicator)) {
            return "ROUTINE_VA";
        } else {
            return null;
        }
    }

    /**
     * Procedure name : SET_SPECIMEN_ATTRIBUTE
     * Sets the visual attribute for a specimen based on the urgent indicator.
     * <p>
     * This method determines the visual attribute using the urgent indicator
     * and returns a map containing the specimen number and the corresponding visual attribute.
     *
     * @param specimenNo       the specimen number
     * @param urgentIndicator  the indicator used to determine urgency
     * @return a map with keys "specimenNo" and "visualAttribute"
     */

    public Map<String, String> setSpecimenAttribute(String specimenNo,String urgentIndicator){
        String visualAttribute = getSpecimenVisualAttribute(urgentIndicator);
        Map<String, String> response = new HashMap<>();
        response.put("specimenNo", specimenNo);
        response.put("visualAttribute", visualAttribute);
        return response;
    }

    /**
     * Procedure name : get_site_desc
     * Retrieves the description of a performing site based on provided details such as facility ID,
     * language ID, section code, perform site code, and user ID.
     * <p>
     * If the perform site code is valid, this method makes API calls to:
     * <ul>
     *     <li>Fetch the location access type for the user</li>
     *     <li>Fetch the perform site description using the access type</li>
     * </ul>
     * The method returns a map containing the perform site description and status.
     * If the perform site code is blank or "null", it returns null values.
     *
     * @param facilityId        the ID of the facility
     * @param languageId        the language ID used to retrieve localized content
     * @param sectionCode       the code of the section
     * @param performSiteCode   the code of the performing site
     * @param userId            the ID of the user
     * @return a map containing "performSiteDescription" and "vStat"
     * @throws IOException if an I/O error occurs during the API call
     * @throws InterruptedException if the operation is interrupted during the API call
     */

    public  Map<String, Object> getSiteDescription(String facilityId, String languageId, String sectionCode, String performSiteCode, String userId) throws IOException, InterruptedException {

        Map<String, Object> result = new HashMap<>();

        if (StringUtils.isNotBlank(performSiteCode) && !"null".equalsIgnoreCase(performSiteCode.trim())) {

            String locationAccessUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                    .pathSegment("api", "order", "getNdLocation", facilityId, sectionCode, userId).toUriString();
            HttpResponse<String> response = apiService.makeApiCallForGet(locationAccessUrl);
            String ndLocAccessType = response.body();

            //Procedure : get_site_desc
            String getPerformSiteDescriptionUrl = UriComponentsBuilder
                    .fromUriString(apiEndpoints.getFacility())
                    .pathSegment("api", "facility", facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId)
                    .toUriString();

            HttpResponse<String> getSiteDescription = apiService.makeApiCallForGet(getPerformSiteDescriptionUrl);
            Map<String, Object> getSiteDescriptionResponse = objectMapper.readValue(getSiteDescription.body(), Map.class);
            String vStat = (String) getSiteDescriptionResponse.get("vStat");
            String performSiteDescription = (String) getSiteDescriptionResponse.get("performSiteDescription");
            result.put("performSiteDescription", performSiteDescription);
            result.put("vStat", vStat);
            return result;
        } else {
            result.put("performSiteDescription", null);
            result.put("vStat", null);
            return result;
        }
    }

    /**
     * Procedure name : DISP_AGE
     * Calculates and returns the age based on the provided date of birth.
     * <p>
     * The age is returned in the format "Y M D" (Years, Months, Days).
     * If the date of birth is null or in the future, an appropriate message is returned.
     *
     * @param dateOfBirth the date of birth to calculate age from
     * @return the calculated age as a formatted string, or "Invalid Date of Birth" if the input is invalid
     */

    public String calculateAndDisplayAge(Date dateOfBirth) {
        if (dateOfBirth == null) {
            log.warn("Date of birth is null, cannot calculate age.");
            return "Invalid Date of Birth";
        }
        log.info("Calculating age for date of birth: {}", dateOfBirth);

        LocalDate localDateOfBirth = Instant.ofEpochMilli(dateOfBirth.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate today = LocalDate.now();

        if (localDateOfBirth.isAfter(today)) {
            log.warn("Date of birth {} is in the future, invalid input.", dateOfBirth);
            return "Invalid Date of Birth";
        }

        Period period = Period.between(localDateOfBirth, today);
        int years = period.getYears();
        int months = period.getMonths();
        int days = period.getDays();

        if (years == 0 && months == 0) {
            long totalDays = today.toEpochDay() - localDateOfBirth.toEpochDay();
            days = (int) totalDays;
        }

        String age = years + "Y " + months + "M " + days + "D";
        log.info("Calculated age: {}", age);
        return age;

    }
    
    /**
     * Processes the acknowledgment workflow by executing the equivalent logic of the original PL/SQL procedure.
     * This method handles setting section codes, date conversions, patient detail retrieval, and various validations.
     *
     * @param specimenDto The DTO containing specimen and header information
     * @return A map containing all collected information from various sub-procedures
     * @throws BusinessException If any processing error occurs
     * HEADERBLOCK POSTQUERY
     */
    @Override
    public Map<String, Object> processPostQuery(SpecimenDto specimenDto) throws IOException, InterruptedException {
        String languageId = specimenDto.getLanguageId();
        Long specimenNoLong = null;


        if (specimenDto == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value() + "", "Specimen data is required");
        }
        if (specimenDto.getLanguageId() == null || specimenDto.getLanguageId().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value() + "", "Language ID is required");
        }

        if (specimenDto.getSpecimenNo() != null) {
            try {
                specimenNoLong = Long.valueOf(specimenDto.getSpecimenNo());
            } catch (NumberFormatException e) {
                log.error("Invalid specimen number format: {}", specimenDto.getSpecimenNo(), e);
                String errorMessage = "Invalid specimen number format:" + specimenDto.getSpecimenNo();
                throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", errorMessage);
            }
        } else {
            log.warn("Specimen number is null");
        }

        Map<String, Object> patientRelatedInfoMap = getPatientRelatedInfo(specimenDto, specimenNoLong, languageId);
        Map<String, Object> resultMap = new HashMap<>(patientRelatedInfoMap);

        Map<String, Object> performSiteMap = getValidatedPerformSiteInfo(specimenDto, languageId);
        resultMap.putAll(performSiteMap);


        Map<String, Object> specimenAttributeMap = getSpecimenAttributesInfo(specimenDto);
        resultMap.putAll(specimenAttributeMap);

        Map<String, Object> assignTo = getAssignToFlagInfo();
        resultMap.putAll(assignTo);

        Map<String, Object> categoryInfo = getCategoryInfo(specimenDto, resultMap.get("assignToFlag") != null ? resultMap.get("assignToFlag").toString() : null);
        resultMap.putAll(categoryInfo);

        Map<String, Object> ordersInfo = getOrderInfo(specimenDto.getOrderId(), specimenDto.getOrderTypeCode());
        resultMap.putAll(ordersInfo);

        return resultMap;
    }

    /**
     * Retrieves the "assignTo" flag information from the SM function control repository.
     * If no value is found, it defaults to "N".
     *
     * @return a map containing the key "assignToFlag" with its corresponding value.
     */
    private Map<String, Object> getAssignToFlagInfo() throws DataAccessException {
        Map<String, Object> assignToInfo = new HashMap<>();

        String assignTo = smFunctionControlRepository.getAssignToValue();
        assignTo = assignTo == null ? "N" : assignTo;

        assignToInfo.put("assignToFlag", assignTo);
        return assignToInfo;
    }



    /**
     * Retrieves specimen attributes based on the specimen number and urgent indicator
     * from the provided SpecimenDto.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @return a map containing the specimen attributes under the key "specimenAttributes"
     */
    private Map<String, Object> getSpecimenAttributesInfo(SpecimenDto specimenDto) {
        Map<String, Object> specimenAttributesInfo = new HashMap<>();

        if (specimenDto == null) {
            log.warn("SpecimenDto is null. Cannot retrieve specimen attributes.");
            return specimenAttributesInfo;
        }

        if (specimenDto.getSpecimenNo() != null) {
            Map<String, String> specimenAttributes = setSpecimenAttribute(
                    specimenDto.getSpecimenNo(),
                    specimenDto.getUrgentIndicator()
            );
            specimenAttributesInfo.put("specimenAttributes", specimenAttributes);
            log.debug("Specimen attributes retrieved for specimenNo: {}", specimenDto.getSpecimenNo());
        } else {
            log.info("Specimen number is null, skipping specimen attribute retrieval.");
        }

        return specimenAttributesInfo;
    }


    /**
     * Retrieves and validates perform site information based on the specimen data and language ID.
     * Throws a BusinessException if the status (vStat) in the perform site information is invalid.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @param languageId  the language ID to fetch error messages
     * @return a map containing the perform site information, or an empty map if no data is found
     * @throws IOException if an I/O error occurs during retrieval
     * @throws InterruptedException if the operation is interrupted
     */
     Map<String, Object> getValidatedPerformSiteInfo(SpecimenDto specimenDto, String languageId) throws IOException, InterruptedException {
        Map<String, Object> performSiteInfo = getPerformSiteInfo(specimenDto, languageId);

        if (performSiteInfo != null) {
            String vStat = performSiteInfo.get("vStat") != null ? performSiteInfo.get("vStat").toString() : null;

            if (vStat != null && !"Y".equals(vStat) && languageId != null) {
                String errorMessage = null;

                switch (vStat) {
                    case "N":
                        errorMessage = ErrorCodes.ERROR_RL6028  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6028, languageId);
                        log.error("vStat is 'N', throwing exception with error code {}: {}", ErrorCodes.ERROR_RL6028, errorMessage);
                        throw new BusinessException(ErrorCodes.ERROR_RL6028, errorMessage);
                    case "S":
                        errorMessage = ErrorCodes.ERROR_RL6029  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6029, languageId);
                        log.error("vStat is 'S', throwing exception with error code {}: {}", ErrorCodes.ERROR_RL6029, errorMessage);
                        throw new BusinessException(ErrorCodes.ERROR_RL6029, errorMessage);
                    case "Z":
                        errorMessage = ErrorCodes.ERROR_RL6033  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6033, languageId);
                        log.error("vStat is 'Z', throwing exception with error code {}: {}", ErrorCodes.ERROR_RL6033, errorMessage);
                        throw new BusinessException(ErrorCodes.ERROR_RL6033, errorMessage);
                    default:
                        log.warn("Unhandled vStat status: {}", vStat);
                }
            }
        }

        if (performSiteInfo == null) {
            log.warn("No perform site information found for specimenDto: {}", specimenDto);
        }

        return performSiteInfo != null ? performSiteInfo : Collections.emptyMap();
    }




    /**
     * Retrieves patient-related information based on the provided specimen data, episode type, and language ID.
     * It fetches patient details, calculates age, and provides source and cancelled status information.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @param specimenNoLong the specimen number as a Long
     * @param languageId the language ID to fetch localized information
     * @return a map containing the patient-related information, including patient details, age, source description, and cancellation status
     * @throws DataAccessException if an error occurs while fetching data from the data source
     */
    public Map<String, Object> getPatientRelatedInfo(SpecimenDto specimenDto, Long specimenNoLong, String languageId) throws DataAccessException {
        Map<String, Object> resultMap = new HashMap<>();

        String episodeType = specimenDto.getEpisodeType();
        Map<String, Object> patientDetails = null;

        // Fetch patient details based on episode type
        if (episodeType != null && specimenDto.getPatientId() != null && languageId != null) {
            if (EpisodeType.I.getValue().equals(episodeType) || EpisodeType.O.getValue().equals(episodeType) || EpisodeType.H.getValue().equals(episodeType)) {
                patientDetails = fetchInOutPatientDetails(specimenDto.getPatientId(), languageId);
                resultMap.put("patientDetails", patientDetails);
                log.info("Fetched in/out patient details for patient: {}", specimenDto.getPatientId());
            } else if (EpisodeType.R.getValue().equals(episodeType)) {
                patientDetails = fetchReferralPatientDetails(specimenDto.getPatientId(), languageId);
                resultMap.put("patientDetails", patientDetails);
                log.info("Fetched referral patient details for patient: {}", specimenDto.getPatientId());
            }
        } else {
            log.warn("EpisodeType or PatientId or LanguageId is missing. Cannot fetch patient details.");
        }

        // Calculate and display age if date of birth is available
        if (specimenDto.getDateOfBirth() != null) {
            String ageResult = calculateAndDisplayAge(specimenDto.getDateOfBirth());
            resultMap.put("calculatedAge", ageResult);
            log.info("Calculated age for patient: {}", specimenDto.getPatientId());
        } else {
            log.warn("Date of birth is missing for patient: {}", specimenDto.getPatientId());
        }

        // Fetch and add source description info
        Map<String, Object> sourceMap = getSourceDescriptionInfo(specimenDto, episodeType, languageId);
        resultMap.putAll(sourceMap);
        log.info("Added source description info to result map.");

        // Fetch and add cancelled status info
        Map<String, Object> cancelledStatus = getCancelledStatusInfo(specimenDto, specimenNoLong, languageId);
        resultMap.putAll(cancelledStatus);
        log.info("Added cancelled status info to result map.");

        return resultMap;
    }


    /**
     * Retrieves the cancellation status for a specimen based on patient ID, specimen number, facility ID, and test code.
     * If the specimen is cancelled (cancelledYn = "Y"), it throws a BusinessException with the corresponding error code.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @param specimenNoLong the specimen number as a Long
     * @param languageId the language ID to fetch localized error messages
     * @return a map containing the cancellation status ("cancelledYn") of the specimen
     * @throws BusinessException if the specimen is cancelled (cancelledYn = "Y")
     */
    private Map<String, Object> getCancelledStatusInfo(SpecimenDto specimenDto, Long specimenNoLong, String languageId) {
        Map<String, Object> cancelledStatusMap = new HashMap<>();

        // Check for required parameters
        if (specimenDto.getPatientId() != null &&
                specimenNoLong != null &&
                specimenDto.getFacilityId() != null &&
                specimenDto.getTestCode() != null) {

            String testCode = Optional.ofNullable(specimenDto.getTestCode())
                    .filter(list -> !list.isEmpty())
                    .map(list -> list.get(0).getTestCode())
                    .orElse(null);

            // Fetch cancellation status from the repository
            Optional<String> cancelledYn = rlRequestDetailRepository.findCancelledYn(
                    specimenDto.getPatientId(),
                    specimenNoLong,
                    specimenDto.getFacilityId(),
                    testCode
            );

            // Set cancellation status, defaulting to "N" if not found
            String cancelledValue = cancelledYn.orElse("N");
            cancelledStatusMap.put("cancelledYn", cancelledValue);

            // Log cancellation status
            log.info("Specimen cancellation status for specimen number {}: {}", specimenNoLong, cancelledValue);

            // If the specimen is cancelled, throw an exception
            if ("Y".equals(cancelledValue)) {
                String errorMessage = ErrorCodes.ERROR_RL3255 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3255, languageId);
                log.error("Specimen {} is cancelled. Error: {}", specimenNoLong, errorMessage);
                throw new BusinessException(ErrorCodes.ERROR_RL3255, errorMessage);
            }
        } else {
            // Log a warning if any required fields are missing
            log.warn("Missing required fields for cancellation status check: patientId, specimenNo, facilityId, or testCode");
        }

        return cancelledStatusMap;
    }


    /**
     * Retrieves the source description based on the episode type, source code, facility ID, and language ID.
     * It fetches source description for referral, ward, or clinic depending on the episode type.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @param episodeType the episode type (e.g., R, H, I, O)
     * @param languageId the language ID to fetch localized source descriptions
     * @return a map containing the source description for the given episode type and source code
     */
    private Map<String, Object> getSourceDescriptionInfo(SpecimenDto specimenDto, String episodeType, String languageId) {
        Map<String, Object> sourceDescriptionMap = new HashMap<>();
        String sourceDescription = null;

        // Check for valid episode type, source code, and language ID
        if (episodeType != null && specimenDto.getSourceCode() != null && languageId != null) {
            if (EpisodeType.R.getValue().equals(episodeType) || EpisodeType.H.getValue().equals(episodeType)) {
                // Fetch source description for referral or hospital episode type
                sourceDescription = getReferral(specimenDto.getSourceCode(), languageId);
                log.info("Fetching referral source description for source code: {}", specimenDto.getSourceCode());
            } else if (EpisodeType.I.getValue().equals(episodeType) && specimenDto.getFacilityId() != null) {
                // Fetch source description for ward episode type
                sourceDescription = getWard(specimenDto.getSourceCode(), specimenDto.getFacilityId(), languageId);
                log.info("Fetching ward source description for source code: {} and facility ID: {}", specimenDto.getSourceCode(), specimenDto.getFacilityId());
            }
        } else if (EpisodeType.O.getValue().equals(episodeType) && specimenDto.getFacilityId() != null) {
            // Fetch source description for clinic episode type
            sourceDescription = getClinic(specimenDto.getSourceCode(), specimenDto.getFacilityId(), languageId);
            log.info("Fetching clinic source description for source code: {} and facility ID: {}", specimenDto.getSourceCode(), specimenDto.getFacilityId());
        }

        // If source description is found, add to map
        if (sourceDescription != null) {
            sourceDescriptionMap.put("sourceDescription", sourceDescription);
            log.info("Source description retrieved: {}", sourceDescription);
        } else {
            log.warn("Source description not found for episode type: {} and source code: {}", episodeType, specimenDto.getSourceCode());
        }

        return sourceDescriptionMap;
    }

    /**
     * Retrieves category-related information based on the provided specimen data and assignment flag.
     * It checks whether the assignment flag is "Y" or "N" and fetches the category code and year accordingly.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @param assignTo the assignment flag indicating whether to fetch category info
     * @return a map containing the category code and year based on the assignment flag
     */
    private Map<String, Object> getCategoryInfo(SpecimenDto specimenDto, String assignTo) {
        Map<String, Object> categoryInfo = new HashMap<>();

        if (assignTo == null) {
            assignTo = "N";
            log.info("AssignTo value is null, defaulting to 'N'.");
        }

        // Logic to fetch category information based on assignTo flag
        if ("Y".equals(assignTo)) {
            // Fetch category info when assignTo is "Y"
            if (specimenDto.getCategoryNumber() != null) {
                if (specimenDto.getCategoryCode() != null) {
                    categoryInfo.put("categoryCode", specimenDto.getCategoryCode());
                    log.info("Category code added: {}", specimenDto.getCategoryCode());
                }
                if (specimenDto.getCategoryYear() != null) {
                    categoryInfo.put("categoryYear", specimenDto.getCategoryYear());
                    log.info("Category year added: {}", specimenDto.getCategoryYear());
                }
            }
        } else {
            // Fetch category info when assignTo is "N"
            if (specimenDto.getCategoryCode() != null) {
                categoryInfo.put("categoryCode", specimenDto.getCategoryCode());
            }
            if (specimenDto.getCategoryYear() != null) {
                categoryInfo.put("categoryYear", specimenDto.getCategoryYear());
            }
        }

        return categoryInfo;
    }

    /**
     * Retrieves information about the perform site based on the provided specimen data and language ID.
     * It checks the necessary fields such as facility ID, section code, and perform site code before retrieving the site description.
     *
     * @param specimenDto the specimen data transfer object containing specimen details
     * @param languageId the language ID to fetch localized information
     * @return a map containing the perform site information based on the provided inputs
     * @throws IOException if an error occurs while performing I/O operations
     * @throws InterruptedException if the thread is interrupted during execution
     */
     Map<String, Object> getPerformSiteInfo(SpecimenDto specimenDto, String languageId) throws IOException, InterruptedException {
        Map<String, Object> performSiteInfo = new HashMap<>();

        // Validate if necessary fields are not null before proceeding
        if (specimenDto.getPerformSiteCode() != null &&
                specimenDto.getFacilityId() != null &&
                languageId != null &&
                specimenDto.getSectionCode() != null &&
                specimenDto.getUserId() != null) {

            // Retrieve the perform site description based on the validated inputs
            performSiteInfo = getSiteDescription(
                    specimenDto.getFacilityId(),
                    languageId,
                    specimenDto.getSectionCode(),
                    specimenDto.getPerformSiteCode(),
                    specimenDto.getUserId()
            );
        } else {
            log.warn("Missing required fields to fetch perform site info: performSiteCode, facilityId, sectionCode, or userId.");
        }

        return performSiteInfo;
    }


    /**
     * Retrieves order information based on the provided order ID and order type code.
     * It fetches the order date from the repository and assumes the date is correctly formatted.
     * Additional information, such as the day of the year, is also included in the returned map.
     *
     * @param orderId The unique identifier of the order.
     * @param orderTypeCode The code representing the type of the order.
     * @return A map containing order-related information, including order date and day of the year.
     */
    private Map<String, Object> getOrderInfo(String orderId, String orderTypeCode)throws DataAccessException{
        Map<String, Object> orderInfo = new HashMap<>();

        if (orderId != null && orderTypeCode != null) {
            String orderTimeDate = orderHistoryRepository.getOrderDate(orderId, orderTypeCode);

            if (orderTimeDate != null) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_DDMMYYYY); // Correct pattern
                    Date oTDate = sdf.parse(orderTimeDate);

                    orderInfo.put("orderDate", orderTimeDate);
                    orderInfo.put("parsedOrderDate", oTDate);
                    orderInfo.put("dayInYear", getOrderTotalDays(orderId, orderTypeCode));
                } catch (Exception e) {
                    log.error("Error parsing order date: {}", e.getMessage());
                    orderInfo.put("orderDate", orderTimeDate);
                }
            }
        } else {
            log.warn("Skipping order date retrieval due to missing data");
        }

        return orderInfo;
    }


    /**
     * PRE-QUERY -- HEADERBLK
     * Executes pre-query validation for the header block based on the provided specimen data.
     * This includes checking user access to the location, verifying specimen number,
     * and populating appropriate response messages.
     *
     * @param specimenDto The specimen data transfer object containing required identifiers.
     * @return A map containing status, messages, and validation results.
     * @throws DataAccessException If there is an issue accessing data from the database.
     */
    @Override
    public Map<String, Object> preQuery(SpecimenDto specimenDto) throws DataAccessException {
        Map<String, Object> resultMap = new HashMap<>();

        String performSiteCode = specimenDto.getPerformSiteCode();
        String facilityId = specimenDto.getFacilityId();
        String sectionCode = specimenDto.getSectionCode();
        String specimenNo = specimenDto.getSpecimenNo();

        String locAccessType = rlRequestHeaderRepository.getLocationAccessType(facilityId, sectionCode, specimenDto.getUserId());
        resultMap.put("locAccessType", locAccessType);

        // Only proceed with specimen check if user has access
        if (locAccessType != null &&
                (locAccessType.equalsIgnoreCase(LocationAccessTypes.SA.getValue()) ||
                        locAccessType.equalsIgnoreCase(LocationAccessTypes.SS.getValue()))) {

            if (performSiteCode != null) {
                String specimenFromQuery = rlSpecimensForVerifyRepository.getSpecimenNoByFacIdAndSecCode(facilityId, sectionCode);

                if (specimenFromQuery != null) {
                    resultMap.put("specimensFoundFromQuery", specimenFromQuery);

                    if (specimenNo != null && specimenFromQuery.equals(specimenNo)) {
                        resultMap.put("specimenMatchStatus", "success");
                    } else {
                        resultMap.put("specimenMatchStatus", "failure");
                        resultMap.put("message", "Specimen number does not match");
                        log.error("Specimen mismatch: expected {}, but found {}", specimenFromQuery, specimenNo);
                    }
                } else {
                    log.error("No specimen found for facilityId: {} and sectionCode: {}", facilityId, sectionCode);
                }
            }
        }

        // Set default status and message if not already set
        resultMap.putIfAbsent("status", "success");
        resultMap.putIfAbsent("message", "Pre-query validation completed");

        return resultMap;
    }

    /**
     * Handles the complete workflow when specimen button is pressed
     * Calls both preQuery and postQuery operations and combines their results
     * 
     * @param specimenDto The specimen data transfer object containing all necessary information
     * @return Map containing combined results from both operations
     */
    @Override
    public Map<String, Object> whenSpecimenButtonPressed(SpecimenDto specimenDto) throws IOException, InterruptedException {
        Map<String, Object> resultMap = new HashMap<>();
        
        // Early validation - if specimenDto is null, return minimal response
        if (specimenDto == null) {
            resultMap.put("status", "error");
            resultMap.put("message", "Specimen data is missing");
            return resultMap;
        }
        
            // Execute preQuery - will handle its own null checks
            Map<String, Object> preQueryResults = preQuery(specimenDto);
            resultMap.put("preQuery", preQueryResults);
            
            boolean preQuerySuccess = "success".equals(preQueryResults.get("status"));
            
            // Execute postQuery - will handle its own null checks
            Map<String, Object> postQueryResults = processPostQuery(specimenDto);
            resultMap.put("postQuery", postQueryResults);
            
            boolean postQuerySuccess = "success".equals(postQueryResults.get("status"));
            
            // Set overall status based on component statuses
            resultMap.put("status", (preQuerySuccess || postQuerySuccess) ? "success" : "failure");
            return resultMap;

    }
      
     String getErrorMessageByErrorCode(String errorCode,String languageId) throws DataAccessException {
        String errorMessage;
        try {
          errorMessage = smMessageViewRepository.getErrorMessage(errorCode,languageId);
        } catch (Exception e) {
          log.error(
                  "Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e
          );
          errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }

    /**
     * Retrieves the total number of days since the given order date based on order ID and type code.
     *
     * @param orderId        the ID of the order
     * @param orderTypeCode  the type code of the order
     * @return the total number of days as a string
     * @throws DataAccessException if there is an error accessing data from the repository
     */
    private String getOrderTotalDays(String orderId, String orderTypeCode) throws DataAccessException {
        String orderDate = orderHistoryRepository.getOrderDate(orderId, orderTypeCode);
        return orderHistoryRepository.getTotalDays(orderDate);
    }


}
