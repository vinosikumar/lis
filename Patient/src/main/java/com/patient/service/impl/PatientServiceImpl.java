package com.patient.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.patient.constant.DateTimeFormat;
import com.patient.repository.OperationalModulesRepository;
import com.patient.client.ApiService;
import com.patient.config.ApiEndpoints;
import com.patient.constant.EpisodeType;
import com.patient.constant.Variables;
import com.patient.dto.*;
import com.patient.exception.*;
import com.patient.model.*;
import com.patient.repository.*;
import com.patient.service.DuplicatePatientMasterService;
import com.patient.service.PatientCountryAndLanguageService;
import com.patient.service.PatientService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;


/**
 * Service implementation for managing {@link Patient} entities.
 * This service handles business logic related to {@link Patient} creation, update, retrieval,
 * deletion, and listing, while utilizing the {@link PatientRepository} for persistence operations.
 *
 * @see PatientService
 * @see Patient
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final DuplicatePatientMasterService duplicatePatientMasterService;
    private final PatientCountryAndLanguageService patientCountryAndLanguageService;
    private final MpEpisodeTypeVwRepository mpEpisodeTypeVwRepository;
    private final ConsultDescriptionRepository consultDescriptionRepository;
    private final ConsultantLangViewRepository consultantLangViewRepository;
    private final ExternalPatientRepository externalPatientRepository;
    private final ReferralDetailRepository referralDetailRepository;
    private final PersonAddressRepository personAddressRepository;
    private final PersonContactRepository personContactRepository;
    private final BirthPlaceLangRepository birthPlaceLangRepository;
    private final LanguageRepository languageRepository;
    private final MaritalStatusLangRepository maritalStatusLangRepository;
    private final PatCategoryLangRepository patCategoryLangRepository;
    private final PatientCountryAndLanguageRepository patientCountryAndLanguageRepository;
    private final MPRaceLangRepository mpRaceLangRepository;
    private final MPReligionLangRepository mpReligionLangRepository;
    private final MPEthnicGroupLangRepository mpEthnicGroupLangRepository;
    private final MPResAreaLangRepository mpResAreaLangRepository;
    private final MPResTownLangRepository mpResTownLangRepository;
    private final MPRegionLangRepository mpRegionLangRepository;
    private final MPPostalLangRepository mpPostalLangRepository;
    private final MPRelationshipLangRepository mpRelationshipLangRepository;
    private final MPOccupationClassLangRepository mpOccupationClassLangRepository;
    private final MPOccupationLangRepository mpOccupationLangRepository;
    private final ReferralRepository referralRepository;
    private final MPNamePrefixRepository mpNamePrefixRepository;
    private final LimitedEncounterViewRepository limitedEncounterViewRepository;
    private final IpNursingUnitLangRepository ipNursingUnitLangRepository;
    private final OpClinicLangRepository opClinicLangRepository;
    private final IpAdmissionTypeLangVwRepository ipAdmissionTypeLangVwRepository;
    private final OpVisitTypeLangVwRepository opVisitTypeLangVwRepository;
    private final DuplicatePatientRepository duplicatePatientRepository;
    private final UserDeptSiteRepository userDeptSiteRepository;
    private final PerformSiteLanguageViewRepository performSiteLanguageViewRepository;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final ReferralPatientRepository referralPatientRepository;
    private final MpPatientMastRepository mpPatientMastRepository;
    private final JdbcTemplate jdbcTemplate;
    private final ReferralLanguageRepository referralLanguageRepository;
    private final IpEpisodeRepository ipEpisodeRepository;
    private final PatientBlgrpRhAntRepository patientBlgrpRhAntRepository;
    private final RLParamRepository rlParamRepository;
    private final DescriptionRepository descriptionRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final CaExtIntParamRepository caExtIntParamRepository;
    private final SmApplUserRepository smApplUserRepository;
    private final BlAmReferralRepository blAmReferralRepository;
    private final OperationalModulesRepository operationalModulesRepository;
    private final RLParamRepository rLParamRepository;
    public static final String DEFAULT_LANGUAGE_ID = "en";
    private static final String DOB_FORMAT = "yyyy-MM-dd HH:mm:ss.S";
    private final OPClinicRepository opClinicRepository;
    private final BdDonorQPHdrRepository bdDonorQPHdrRepository;
    private final ApiEndpoints apiEndpoints;
    private static final String NOT_FOUND = " not found ";
    static final String PATIENT_ID_NOT_FOUND_MESSAGE = "Patient with ID ";
    static final String DOB_NOT_FOUND ="not found or has no DOB";
    static final String UNKNOWN="Unknown";
    static final String CONTENT ="content";
    // Add new constants for commonly used strings
    private static final String LANGUAGE_ID_EN = "en";
    private static final String MODULE_RL = "RL";
    private static final String MODULE_RD = "RD";
    private static final String MODULE_BD = "BD";
    private static final String EPISODE_TYPE_I = "I";
    private static final String EPISODE_TYPE_O = "O";
    private static final String EPISODE_TYPE_R = "R";
    private static final String EPISODE_TYPE_H = "H";
    private static final String PATIENT_ID = "patientId";
    private static final String EPISODE_TYPE = "episodeType";
    private static final String ERROR_MESSAGE = "errorMessage";
    private static final String INVALID_MODULE_ID = "Invalid module ID: ";
    private static final String INVALID_LANGUAGE_ID = "Invalid languageId: ";
    // Add more constants for commonly used strings
    private static final String SOURCE_CODE = "sourceCode";
    private static final String SOURCE_DESCRIPTION = "sourceDescription";
    private static final String SOURCE_TYPE = "sourceType";
    private static final String ORDER_TYPE_CODE = "orderTypeCode";
    private static final String PATIENT_NAME = "patientName";
    private static final String PATIENT_CLASS = "patientClass";
    private static final String URGENCY_INDICATOR = "urgencyIndicator";
    private static final String PHYSICIAN_CODE = "physicianCode";
    private static final String PHYSICIAN_NAME = "physicianName";
    private static final String CONSULTANT_NAME = "ConsultantName";
    private static final String CONSULTANT_CODE = "ConsultantCode";
    private static final String EPISODE_NUMBER = "episodeNumber";
    private static final String VISIT_TFR_NUMBER = "visitTFRNumber";
    private static final String ROOM_NUMBER = "roomNumber";
    private static final String BED_NUMBER = "bedNumber";
    private static final String PHYSICIAN_ID = "physicianId";
    private static final String ORDERING_FACILITY_NAME = "orderingFacilityName";
    private static final String TYPE = "type";
    private static final String SUMMARY = "summary";
    private static final String STAT_COUNT = "statCount";
    private static final String URGENT_COUNT = "urgentCount";
    private static final String ROUTINE_COUNT = "routineCount";
    // Add more constants for additional duplicated strings
    private static final String V_STATUS = "vStatus";
    private static final String COUNTRY_CODE = "countryCode";
    private static final String PERFORM_SITE_DESCRIPTION = "performSiteDescription";
    private static final String SITE_STATUS = "siteStatus";
    private static final String DEFAULT_WS_NO = "CSCINDAE751749";
    private static final String COLLECTION_DATE_TIME = "collectionDateTime";
    private static final String LANGUAGE_ID_NULL_ERROR = "Language ID must not be null or empty";
    private static final String SOURCE_PER_PREFIX = "sourcePerPrefix";
    private static final String PER_SER_GRP_CODE = "perSerGrpCode";
    private static final String PERSON_ID = "personId";
    private static final String REF_SOURCE_DESC = "refSourceDesc";
    private static final String SHORT_DESC = "shortDesc";
    private static final String CATEGORY_CODE = "categoryCode";
    private static final String RACE_CODE = "raceCode";
    private static final String RELIGION_CODE = "religionCode";
    private static final String ETHNIC_CODE = "ethnicCode";
    private static final String TOWN_CODE = "townCode";
    private static final String AREA_CODE = "areaCode";
    private static final String REGION_CODE = "regionCode";
    private static final String POSTAL_CODE = "postalCode";
    private static final String EPISODE_ID = "episodeId";
    private static final String DOCTOR_NAME = "doctorName";
    public static final String ALERT = "isAlert";
    public static final String MESSAGE = "message";

    private static final String SHORT_NAME = "SHORT_NAME";
    private static final String STATUS = "STATUS";

    /**
     * Handles HTTP GET requests to retrieve the details of a patient by their unique ID.
     *
     * @param patientId the unique identifier of the patient whose details are to be retrieved.
     *                  It is passed as a path variable in the URL.
     *
     *                  <p>Referred procedure: FETCH_IN_OUT_PATIENT_DTL</p>
     * @return a map containing key-value pairs representing the details of the patient.
     * For example, it might include keys such as "name", "age", and "address".
     */
    @Override
    public Map<String, Object> fetchInOutPatientDetails(String patientId, String languageId) {
        Map<String, Object> patientMap = new HashMap<>();
        log.info("Fetching details for patientId: {}", patientId);

        if (patientId == null || patientId.isBlank()) {
            String errorMessage = ErrorCodes.ERROR_RL3084+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084,languageId);
            log.error("ErrorCode: {} Error Message: {}", ErrorCodes.ERROR_RL3084, errorMessage);
            throw new InvalidPatientIdException(HttpStatus.NOT_FOUND.toString(), errorMessage);
        }

        List<Patient> patientDetails = patientRepository.fetchPatientsByPatientId(patientId);

        if(patientDetails.size() > 1){
            throw new BusinessException(ErrorCodes.ERROR_RL3080, ErrorCodes.ERROR_RL3080 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080,languageId));
        } else if (!patientDetails.isEmpty()) {
            populatePatientDetails(patientDetails.get(0), languageId, patientMap);
        } else {
            log.warn("No patient details found for patientId: {}", patientId);

            String correctPatientId = duplicatePatientMasterService.getCorrectPatientId(patientId);
            if (correctPatientId == null) {
                String errorMessage = ErrorCodes.ERROR_RL3084+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084,languageId);
                log.error("ErrorCode: {} Error Message: {}", ErrorCodes.ERROR_RL3084, errorMessage);
                throw new InvalidPatientIdException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }

            List<Patient> correctedPatientDetails = patientRepository.fetchPatientsByPatientId(correctPatientId);
            if(correctedPatientDetails.size() > 1){
                throw new BusinessException(ErrorCodes.ERROR_RL3080, ErrorCodes.ERROR_RL3080 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080,languageId));
            } else if (!correctedPatientDetails.isEmpty()) {
                populatePatientDetails(correctedPatientDetails.get(0), languageId, patientMap);
            } else {
                String errorMessage = ErrorCodes.ERROR_RL3084+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084,languageId);
                log.error("Corrected Patient ID not found: {}", correctPatientId);
                throw new InvalidPatientIdException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
        }

        return patientMap;
    }

    public void populatePatientDetails(Patient patient, String languageId, Map<String, Object> patientMap) {
        if (patient == null) {
            log.error("Retrieved patient details are null.");
            throw new RuntimeException("Retrieved patient details are null.");
        }

        String patientNationalityCode = patient.getNationalityCode();
        String patientLanguageId = patient.getPrimaryLanguageId();
        String effectiveLanguageId = (patientLanguageId == null ? LANGUAGE_ID_EN : patientLanguageId);
        String patientNationality = patientCountryAndLanguageService.getNationality(
            patientNationalityCode,
            effectiveLanguageId
        );

        String patientName = LANGUAGE_ID_EN.equals(languageId)
            ? patient.getShortName()
            : (patient.getShortNameLocLang() != null ? patient.getShortNameLocLang() : patient.getShortName());

        String patientRaceCode = patient.getRaceCode();
        String patientRaceDesc = descriptionRepository.findRaceDescription(patientRaceCode,languageId);

        patientMap.put(PATIENT_ID, patient.getPatientId());
        patientMap.put(PATIENT_NAME, patientName.toUpperCase());
        patientMap.put("patientDOB", calculateAndDisplayAge(patient.getDateOfBirth()));
        patientMap.put("patientGender", patient.getSex());
        patientMap.put("patientNationality", patientNationality);
        patientMap.put("patientRaceCode", patientRaceCode);
        patientMap.put("patientRaceDescription", patientRaceDesc);
        patientMap.put("actualDOB", patient.getDateOfBirth());
        patientMap.put("RegnDate", patient.getRegnDate());

        log.info("Patient details populated for patientId: {}", patient.getPatientId());
    }


    /**
     * Calculates and displays the age in years, months, and days based on the provided date of birth.
     *
     * <p>The method computes the age using the current date and the given date of birth.
     * If the age is less than a month, it calculates the total number of days instead of years and months.</p>
     *
     * <p>Referred procedure: DISP_AGE</p>
     *
     * @param dateOfBirth the date of birth to calculate the age from.
     * @return a string representing the age in the format "X Years Y Months Z Days"
     * (e.g., "5Y 3M 20D" for 5 years, 3 months, and 20 days).
     */

    @Override
    public String calculateAndDisplayAge(Date dateOfBirth) {
        if (dateOfBirth == null) {
            log.warn("Date of birth is null, cannot calculate age.");
            return "Invalid Date of Birth";
        }
        log.info("Calculating age for date of birth: {}", dateOfBirth);

        LocalDate localDateOfBirth = dateOfBirth.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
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
     * Retrieves the episode type for a given patient class and order ID.
     *
     * <p>This method determines the episode type based on the patient class and the presence of an order ID.
     * If the `orderId` is not null and the episode type data is "R", the episode type is set to "H".
     * Otherwise, it uses the retrieved episode type data.</p>
     *
     * <p>Referred procedure for this method: GET_ORDER_DETAILS</p>
     *
     * @param patientClass the class of the patient (e.g., outpatient, inpatient).
     * @param orderId      the identifier of the order; can be null.
     * @return a map containing the episode type with the key "episodeType".
     */

    @Override
    public Map<String, Object> getEpisodeType(String patientClass, String orderId) {
        Map<String, Object> episodeTypeMap = new HashMap<>();

        if (patientClass == null || patientClass.isEmpty()) {
            log.warn("Received null or empty patientClass: {}", patientClass);
            throw new IllegalArgumentException("Patient class cannot be null or empty");
        }

        // Fetch episode type data from the repository
        String episodeTypeData = mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass(patientClass);

        if (episodeTypeData == null) {
            log.warn("No episode type data found for patientClass: {}", patientClass);
            throw new RuntimeException("No episode type data found for patient class: " + patientClass);
        }

        // Determine the episode type based on orderId
        String episodeType = (orderId != null && episodeTypeData.equals(EPISODE_TYPE_R)) ? EPISODE_TYPE_H : episodeTypeData;

        episodeTypeMap.put(EPISODE_TYPE, episodeType);
        log.debug("Successfully retrieved episode type: {}", episodeType);

        return episodeTypeMap;
    }


    /**
     * Retrieves the consultant description based on the provided facility ID, physician ID, language ID, and episode type.
     *
     * <p>This method fetches the consultant's name depending on the episode type. For episode types "I" and "O",
     * it queries the `consultDescriptionRepository`. For episode types "R" and "H", it queries the
     * `consultantLangViewRepository`. If the consultant name cannot be retrieved, it throws an
     * {@code InvalidCodeException} with the appropriate error message.</p>
     *
     * <p>Referred procedure: GET_CONSULT_DESC</p>
     *
     * @param facilityId  the ID of the facility where the consultation is taking place.
     * @param physicianId the ID of the physician for whom the consultant description is retrieved.
     * @param languageId  the ID of the language for fetching the description.
     * @param episodeType the type of the episode (e.g., "I", "O", "R", "H").
     * @return a map containing the consultant's name with the key "ConsultantName".
     * If no consultant name is found, the method throws an exception.
     * @throws InvalidCodeException if the consultant name cannot be retrieved for the given inputs.
     */

    @Override
    public Map<String, Object> getConsultDescription(String facilityId, String physicianId, String languageId, String episodeType) {
        validateLanguage(languageId);
        Map<String, Object> consultDescription = new HashMap<>();
        if (physicianId == null || "null".equalsIgnoreCase(physicianId)) {
            consultDescription.put(CONSULTANT_NAME, null);
            log.debug("Physician ID is null, returning consultantName as null.");
            return consultDescription;
        }
        String consultName = null;

        // Handle 'I' or 'O' episode types
        if (EPISODE_TYPE_I.equals(episodeType) || EPISODE_TYPE_O.equals(episodeType)) {
            consultName = consultDescriptionRepository.fetchConsultDescription(facilityId, physicianId, languageId);
            if (consultName == null) {
                String errorMessage = ErrorCodes.ERROR_RL3117+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3117,languageId);
                log.error("ErrorCode: {} , Error Message: {}", ErrorCodes.ERROR_RL3117, errorMessage);
                throw new InvalidCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
            consultDescription.put(CONSULTANT_NAME, consultName);
            log.info("Successfully fetched consultant name for 'I' or 'O' episodeType: {}", consultName);
            return consultDescription;
        }
        // Handle 'R' or 'H' episode types
        if (EPISODE_TYPE_R.equals(episodeType) || EPISODE_TYPE_H.equals(episodeType)) {
            consultName = consultantLangViewRepository.fetchConsultDescriptionName(physicianId, languageId);
            if (consultName == null) {
                String errorMessage = ErrorCodes.ERROR_RL3117+"- "+getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3117,languageId);
                log.error("ErrorCode: {} , Error Message: {}", ErrorCodes.ERROR_RL3117, errorMessage);
                throw new InvalidCodeException(HttpStatus.NOT_FOUND.toString(), errorMessage);
            }
            consultDescription.put(CONSULTANT_NAME, consultName);
            log.debug("Successfully fetched consultant name for 'R' or 'H' episodeType: {}", consultName);
            return consultDescription;
        }

        // Default case for other episode types
        consultDescription.put(CONSULTANT_NAME, null);
        log.debug("No consultant name found for episodeType: {}", episodeType);

        return consultDescription;
    }


    /**
     * Processes the referral details based on the provided module ID, referral code, language ID, and source patient ID.
     * <p>
     * This method handles the referral details retrieval based on different module IDs (e.g., "RL", "RD", "BD") and
     * either fetches default referral details or referral details based on the provided referral code. It also sets flags
     * for insertion or update based on the conditions.
     * </p>
     *
     * @param moduleId        the module ID (e.g., "RL", "RD", "BD") to specify the type of referral details to process.
     * @param referralCode    the referral code used to fetch specific referral details (can be null).
     * @param languageId      the language ID used to fetch language-specific referral details.
     * @param sourcePatientId the source patient ID (can be null) for setting flags or generating person ID.
     * @return a {@link Map} containing the referral details, flags, and any error messages. If any error occurs,
     * an "errorMessage" key will be included in the map with a relevant message.
     */

    @Override
    public Map<String, Object> processReferralDetails(String moduleId, String referralCode, String languageId, String sourcePatientId) {
        validateLanguage(languageId);
        Map<String, Object> resultMap = new HashMap<>();

        // Null or invalid parameter checks
        if (moduleId == null || moduleId.isEmpty()) {
            log.warn(INVALID_MODULE_ID + "{}", moduleId);
            resultMap.put(ERROR_MESSAGE, INVALID_MODULE_ID + moduleId);
            return resultMap;
        }
        if (languageId == null || languageId.isEmpty()) {
            log.warn(INVALID_LANGUAGE_ID + "{}", languageId);
            resultMap.put(ERROR_MESSAGE, INVALID_LANGUAGE_ID + languageId);
            return resultMap;
        }

        // Process based on moduleId
        if (Arrays.asList(MODULE_RL, MODULE_RD, MODULE_BD).contains(moduleId)) {

            // Handle case when referralCode is null or empty
            if (referralCode == null || referralCode.isEmpty()) {
                // Default values when referralCode is null
                Map<String, Object> defaultReferral = referralDetailRepository.findDefaultReferralDetails(languageId);

                if (defaultReferral != null) {
                    populateParameters(resultMap, defaultReferral);
                } else {
                    // Log the error and return a message in the result map
                    log.warn("Referral source cannot be null and no default referral found for languageId: {} and moduleId: {}", languageId, moduleId);
                    resultMap.put(ERROR_MESSAGE, "Referral source cannot be null and no default referral found.");
                }
            } else {
                // Logic based on the moduleId when referralCode is provided
                Map<String, Object> referralDetails = fetchReferralDetailsByModule(moduleId, referralCode, languageId);
                if (referralDetails != null) {
                    populateParameters(resultMap, referralDetails);
                } else {
                    // Log the error and return a message in the result map
                    log.warn("No referral details found for referralCode: {} and moduleId: {}", referralCode, moduleId);
                    resultMap.put(ERROR_MESSAGE, "No referral details found for the provided code and module.");
                }
            }

            // Handling the insert/update flags for non-BD modules
            if (!"BD".equalsIgnoreCase(moduleId) && resultMap.get(SOURCE_PER_PREFIX) != null && sourcePatientId == null) {
                setInsertUpdateFlags(resultMap, "T", "MP_EXT_PERSON.SOURCE_PERSON_ID");
            }

            // Handling the insert/update flags based on perSerGrpCode
            if (resultMap.get(PER_SER_GRP_CODE) != null) {
                setInsertUpdateFlags(resultMap, "F", "MP_EXT_PERSON.PERSON_ID");
            } else if (resultMap.get(PER_SER_GRP_CODE) == null && sourcePatientId != null && resultMap.get(SOURCE_PER_PREFIX) != null) {
                String personId = resultMap.get(SOURCE_PER_PREFIX) + sourcePatientId;
                resultMap.put(PERSON_ID, personId);
                resultMap.put(PER_SER_GRP_CODE, resultMap.get(SOURCE_PER_PREFIX));
            }
        } else {
            // Invalid module ID handling
            log.warn("Invalid module ID: {}", moduleId);
            resultMap.put(ERROR_MESSAGE, INVALID_MODULE_ID + moduleId);
        }

        return resultMap;
    }


    /**
     * Fetches referral details based on the provided module ID, referral code, and language ID.
     * <p>
     * This method queries the referral details repository to retrieve the corresponding referral details based on the
     * module ID. It handles different modules like "RL", "RD", and "BD" to fetch details accordingly.
     * </p>
     *
     * @param moduleId     the module ID to specify the type of referral details (e.g., "RL", "RD", "BD").
     * @param referralCode the referral code used to fetch specific referral details.
     * @param languageId   the language ID used to fetch language-specific referral details.
     * @return a {@link Map} containing the referral details for the given module ID, or null if no details are found.
     */
    private Map<String, Object> fetchReferralDetailsByModule(String moduleId, String referralCode, String languageId) {
        switch (moduleId.toUpperCase()) {
            case MODULE_RL:
                return referralDetailRepository.findReferralDetailsForRL(referralCode, languageId);
            case MODULE_RD:
                return referralDetailRepository.findReferralDetailsForRD(referralCode, languageId);
            case MODULE_BD:
                return referralDetailRepository.findReferralDetailsForBD(referralCode, languageId);
            default:
                return Collections.emptyMap();
        }
    }

    /**
     * Populates the result map with referral details.
     * <p>
     * This method sets the referral details such as description, source person prefix, and person service group code
     * into the provided result map.
     * </p>
     *
     * @param resultMap       the map to populate with the referral details.
     * @param referralDetails the referral details map containing values like description, source person prefix, etc.
     */
    private void populateParameters(Map<String, Object> resultMap, Map<String, Object> referralDetails) {
        if (referralDetails != null) {
            // Safe fetching of values from referralDetails and put them into resultMap
            resultMap.put(REF_SOURCE_DESC, referralDetails.getOrDefault(SHORT_DESC, "Default Description"));
            resultMap.put(SOURCE_PER_PREFIX, referralDetails.getOrDefault(SOURCE_PER_PREFIX, UNKNOWN));
            resultMap.put(PER_SER_GRP_CODE, referralDetails.getOrDefault(PER_SER_GRP_CODE, "Unknown Group Code"));

            // personId is always set to null in the current logic, so it remains unchanged
            resultMap.put(PERSON_ID, null);

            // Optionally, log the values populated for debugging
            log.debug("Populated parameters: refSourceDesc = {}, sourcePerPrefix = {}, perSerGrpCode = {}, personId = null",
                resultMap.get(REF_SOURCE_DESC), resultMap.get(SOURCE_PER_PREFIX), resultMap.get(PER_SER_GRP_CODE));
        } else {
            // If referralDetails is null, log the issue and set default values
            log.warn("Referral details map is null. Using default values.");

            resultMap.put(REF_SOURCE_DESC, "Default Description");
            resultMap.put(SOURCE_PER_PREFIX, UNKNOWN);
            resultMap.put(PER_SER_GRP_CODE, "Unknown Group Code");
            resultMap.put(PERSON_ID, null);
        }
    }


    /**
     * Sets the insert/update flags in the result map.
     * <p>
     * This method sets flags for insert or update based on the provided flag value and item key.
     * </p>
     *
     * @param resultMap the map to which the flags should be added.
     * @param flag      the flag value to set (e.g., "T" for true, "F" for false).
     * @param item      the item key for which the flag should be set (e.g., "MP_EXT_PERSON.SOURCE_PERSON_ID").
     */
    private void setInsertUpdateFlags(Map<String, Object> resultMap, String flag, String item) {
        resultMap.put("flag_" + item, flag);
    }

    /**
     * Saves an external patient's details into the database.
     * <p>
     * This method maps the provided {@link ExternalPatientDTO} object to an {@link ExternalPatient} entity
     * and persists it in the database using the {@link ExternalPatientRepository}.
     * </p>
     *
     * @param externalPatientDTO an {@link ExternalPatientDTO} object containing the details of the external patient
     *                           to be saved, including name prefix, first name, second name, third name, family name,
     *                           and sex.
     * @throws IllegalArgumentException if the {@code request} parameter is null or contains invalid data.
     */

    @Override
    public void saveExternalPatient(ExternalPatientDTO externalPatientDTO,String languageId) {
        validateLanguage(languageId);

        validateExternalPatient(externalPatientDTO,languageId);

        ExternalPatient patient = new ExternalPatient();
        BeanUtils.copyProperties(externalPatientDTO, patient);
        // Set required fields
        patient.setActiveYn("Y");
        patient.setSuspendYn("N");
        patient.setDeceasedYn("N");
        patient.setRegnDate(new Date());
        patient.setAddedDate(new Date());
        patient.setAddedAtWsNo(DEFAULT_WS_NO);
        patient.setModifiedDate(new Date());
        patient.setModifiedAtWsNo(DEFAULT_WS_NO);
        patient.setPersonPhotoInDbYn("N");
        // Save the patient
        externalPatientRepository.save(patient);
    }

    /**
     * Validates the fields of an ExternalPatientDTO object.
     * <p>
     * This method checks if the mandatory fields in the given `ExternalPatientDTO`
     * are non-null and not empty. If a field validation fails, it throws a validation
     * error using the `throwValidationError` method.
     *
     * @param externalPatientDTO the data transfer object containing external patient details
     * @throws InvalidCodeException if a mandatory field is missing or invalid
     */
    public void validateExternalPatient(ExternalPatientDTO externalPatientDTO,String languageId) {

        if (externalPatientDTO.getFirstName() == null || externalPatientDTO.getFirstName().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_MP0501, getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0501,languageId));
        }
        if (externalPatientDTO.getSecondName() == null || externalPatientDTO.getSecondName().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_MP0514, getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0514,languageId));

        }
        if (externalPatientDTO.getThirdName() == null || externalPatientDTO.getThirdName().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_MP0525, getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0525,languageId));
        }
        if (externalPatientDTO.getSex() == null || externalPatientDTO.getSex().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_SY1470, getErrorMessageByErrorCode(ErrorCodes.ERROR_SY1470,languageId));
        }
        if (externalPatientDTO.getDateOfBirth() == null) {
            throw new InvalidCodeException(ErrorCodes.ERROR_SY1470, getErrorMessageByErrorCode(ErrorCodes.ERROR_SY1470,languageId));
        }
        if (externalPatientDTO.getRaceCode() == null || externalPatientDTO.getRaceCode().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_SY1470, getErrorMessageByErrorCode(ErrorCodes.ERROR_SY1470,languageId));
        }
        if (externalPatientDTO.getNationalityCode() == null || externalPatientDTO.getNationalityCode().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_MP0309, getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0309,languageId));
        }
        if (externalPatientDTO.getAltId4No() == null || externalPatientDTO.getAltId4No().isEmpty()) {
            throw new InvalidCodeException(ErrorCodes.ERROR_MP0519, getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0519,languageId));
        }
    }

    /**
     * Saves a person's address details into the database.
     * <p>
     * This method maps the properties of the provided {@link PersonAddressDTO} object
     * to a {@link PersonAddress} entity and persists it using the {@link PersonAddressRepository}.
     * </p>
     *
     * @param personAddressDTO a {@link PersonAddressDTO} object containing the address details of the person
     *                         to be saved, including fields like street, city, state, zip code, and country.
     * @throws IllegalArgumentException if the {@code personAddressDTO} parameter is null or contains invalid data.
     */

    @Override
    public void savePersonAddress(PersonAddressDTO personAddressDTO) {
        PersonAddress personAddress = new PersonAddress();
        BeanUtils.copyProperties(personAddressDTO, personAddress);

        personAddress.setAddedDate(LocalDateTime.now());
        personAddress.setAddedAtWsNo(DEFAULT_WS_NO);
        personAddress.setModifiedDate(LocalDateTime.now());
        personAddress.setModifiedAtWsNo(DEFAULT_WS_NO);
        personAddressRepository.save(personAddress);
    }

    /**
     * Saves a person's contact details into the database.
     * <p>
     * This method maps the properties of the provided {@link PersonContactDTO} object
     * to a {@link PersonContact} entity and persists it using the {@link PersonContactRepository}.
     * </p>
     *
     * @param personContact1DTO a {@link PersonContactDTO} object containing the contact details of the person
     *                          to be saved, including fields like phone number, email, and other contact-related information.
     * @throws IllegalArgumentException if the {@code personContactDTO} parameter is null or contains invalid data.
     */

    @Override
    public void savePersonContactKin(PersonContact1DTO personContact1DTO) {
        if (personContact1DTO == null) {
            throw new IllegalArgumentException("PersonContact1DTO cannot be null");
        }
        Optional<PersonContact> existingEntity = personContactRepository.findByPersonId(personContact1DTO.getPersonId());

        PersonContact personContactKin;
        if (existingEntity.isPresent()) {
            // Update existing entity with new values
            personContactKin = existingEntity.get();
        } else {
            // Create a new entity if not present
            personContactKin = new PersonContact();
            personContactKin.setPersonId(personContact1DTO.getPersonId());
        }
        personContactKin.setContact1Name(personContact1DTO.getContact1Name());
        personContactKin.setContact1Relation(personContact1DTO.getContact1Relation());
        personContactKin.setContact1NatIdNo(personContact1DTO.getContact1NatIdNo());
        personContactKin.setContact1BirthDate(personContact1DTO.getContact1BirthDate());
        personContactKin.setJob1Title(personContact1DTO.getJob1Title());
        personContactKin.setContact1OthAltIdType(personContact1DTO.getContact1OthAltIdType());
        personContactKin.setContact1OthAltIdNo(personContact1DTO.getContact1OthAltIdNo());
        personContactKin.setContact1AltId1No(personContact1DTO.getContact1AltId1No());
        personContactKin.setContact1AltId2No(personContact1DTO.getContact1AltId2No());
        personContactKin.setContact1AltId3No(personContact1DTO.getContact1AltId3No());
        personContactKin.setContact1AltId4No(personContact1DTO.getContact1AltId4No());
        personContactKin.setAddr1Line1(personContact1DTO.getAddr1Line1());
        personContactKin.setAddr1Line2(personContact1DTO.getAddr1Line2());
        personContactKin.setAddr1Line3(personContact1DTO.getAddr1Line3());
        personContactKin.setAddr1Line4(personContact1DTO.getAddr1Line4());
        personContactKin.setContact1ResAreaCode(personContact1DTO.getContact1ResAreaCode());
        personContactKin.setContact1ResTownCode(personContact1DTO.getContact1ResTownCode());
        personContactKin.setContact1ResRegionCode(personContact1DTO.getContact1ResRegionCode());
        personContactKin.setPostal1Code(personContact1DTO.getPostal1Code());
        personContactKin.setCountry1Code(personContact1DTO.getCountry1Code());
        personContactKin.setRes1TelNo(personContact1DTO.getRes1TelNo());
        personContactKin.setContact1MobTelNo(personContact1DTO.getContact1MobTelNo());
        personContactKin.setOff1TelNo(personContact1DTO.getOff1TelNo());
        personContactKin.setContact1EmailId(personContact1DTO.getContact1EmailId());
        personContactKin.setAddedById(personContact1DTO.getAddedById());
        personContactKin.setAddedFacilityId(personContact1DTO.getAddedFacilityId());
        personContactKin.setModifiedById(personContact1DTO.getModifiedById());
        personContactKin.setModifiedFacilityId(personContact1DTO.getModifiedFacilityId());

        personContactKin.setContact1Role("MGR");
        personContactKin.setContact2Role("MGR");
        personContactKin.setAddedDate(LocalDateTime.now());
        personContactKin.setAddedAtWsNo(DEFAULT_WS_NO);
        personContactKin.setModifiedDate(LocalDateTime.now());
        personContactKin.setModifiedAtWsNo(DEFAULT_WS_NO);

        personContactRepository.save(personContactKin);
    }

    /**
     * Saves a person's employee contact details into the database.
     * <p>
     * This method maps the properties of the provided {@link PersonContactDTO} object
     * to a {@link PersonContact} entity and persists it using the {@link PersonContactRepository}.
     * </p>
     *
     * @param personContact2DTO a {@link PersonContactDTO} object containing the contact details of the person
     *                          to be saved, including fields like phone number, email, and other contact-related information.
     * @throws IllegalArgumentException if the {@code personContactDTO} parameter is null or contains invalid data.
     */
    @Override
    public void savePersonContactEmployee(PersonContact2DTO personContact2DTO) {
        if (personContact2DTO == null) {
            throw new IllegalArgumentException("personContact2DTO cannot be null");
        }
        // Check if the entity already exists
        Optional<PersonContact> existingEntity = personContactRepository.findByPersonId(personContact2DTO.getPersonId());

        if (!existingEntity.isPresent()) {
            throw new EntityNotFoundException("PersonContact with ID " + personContact2DTO.getPersonId() + NOT_FOUND);
        }

        PersonContact personContactEmployee = existingEntity.get();


        // Manually map fields from PersonContact2DTO to PersonContact entity
        personContactEmployee.setPersonId(personContact2DTO.getPersonId());
        personContactEmployee.setOrganizationName(personContact2DTO.getOrganizationName());
        personContactEmployee.setPersonEmployeeId(personContact2DTO.getPersonEmployeeId());
        personContactEmployee.setContact3Name(personContact2DTO.getContact3Name());
        personContactEmployee.setEmploymentStatus(personContact2DTO.getEmploymentStatus());
        personContactEmployee.setOcpnClassCode(personContact2DTO.getOcpnClassCode());
        personContactEmployee.setOcpnCode(personContact2DTO.getOcpnCode());
        personContactEmployee.setOcpnDesc(personContact2DTO.getOcpnDesc());

        // Mapping address fields
        personContactEmployee.setAddr3Line1(personContact2DTO.getAddr3Line1());
        personContactEmployee.setAddr3Line2(personContact2DTO.getAddr3Line2());
        personContactEmployee.setAddr3Line3(personContact2DTO.getAddr3Line3());
        personContactEmployee.setAddr3Line4(personContact2DTO.getAddr3Line4());
        personContactEmployee.setContact3ResAreaCode(personContact2DTO.getContact3ResAreaCode());
        personContactEmployee.setContact3ResTownCode(personContact2DTO.getContact3ResTownCode());
        personContactEmployee.setContact3ResRegionCode(personContact2DTO.getContact3ResRegionCode());
        personContactEmployee.setPostal3Code(personContact2DTO.getPostal3Code());
        personContactEmployee.setCountry3Code(personContact2DTO.getCountry3Code());
        personContactEmployee.setRes3TelNo(personContact2DTO.getRes3TelNo());
        personContactEmployee.setOff3TelNo(personContact2DTO.getOff3TelNo());

        // Mapping added and modified information
        personContactEmployee.setAddedById(personContact2DTO.getAddedById());
        personContactEmployee.setAddedFacilityId(personContact2DTO.getAddedFacilityId());
        personContactEmployee.setModifiedById(personContact2DTO.getModifiedById());
        personContactEmployee.setModifiedFacilityId(personContact2DTO.getModifiedFacilityId());

        personContactEmployee.setContact1Role("MGR");
        personContactEmployee.setContact2Role("MGR");
        personContactEmployee.setAddedDate(LocalDateTime.now());
        personContactEmployee.setAddedAtWsNo(DEFAULT_WS_NO);
        personContactEmployee.setModifiedDate(LocalDateTime.now());
        personContactEmployee.setModifiedAtWsNo(DEFAULT_WS_NO);

        personContactRepository.save(personContactEmployee);
    }


    /**
     * Retrieves the details of birthplaces based on the provided language identifier.
     * <p>
     * This method queries the {@link BirthPlaceLangRepository} to fetch birthplace details, maps the results
     * to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter birthplace details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "birthPlaces" mapped to a list of maps,
     * where each map contains "birthPlaceCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     */

    @Override
    public Map<String, Object> getBirthPlaceDetails(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Fetch birthplace details from the repository
        List<Object[]> results = birthPlaceLangRepository.findBirthPlaceDetails(languageId);

        // Check if results are empty and log
        if (results == null || results.isEmpty()) {
            log.warn("No birth place details found for languageId: {}", languageId);
            response.put("birthPlaces", Collections.emptyList());
        } else {
            // Convert the results into a list of maps
            List<Map<String, String>> birthPlaces = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("birthPlaceCode", (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Add the list to the response map
            response.put("birthPlaces", birthPlaces);
        }

        log.debug("Exiting from getBirthPlaceDetails with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    /**
     * Retrieves the details of all active languages.
     * <p>
     * This method queries the {@link LanguageRepository} to fetch active language details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @return a {@link Map} containing the key "languageDetails" mapped to a list of maps,
     * where each map contains "languageCode" and "shortDesc" as key-value pairs.
     * @throws RuntimeException if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getActiveLanguages() {
        Map<String, Object> response = new HashMap<>();
        // Fetch all active languages from the repository
        List<Object[]> results = languageRepository.getAllActiveLanguages();

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No active languages found.");
            response.put("languageDetails", Collections.emptyList());
        } else {
            // Process results to map them into a list of maps
            List<Map<String, String>> languageDetails = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("languageCode", (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Add the list to the response map
            response.put("languageDetails", languageDetails);
        }

        log.debug("Exiting from getActiveLanguages with {} entries.", response.size());
        return response;
    }


    /**
     * Retrieves marital status details based on the provided language identifier.
     * <p>
     * This method queries the {@link MaritalStatusLangRepository} to fetch marital status details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter marital status details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "martialStatus" mapped to a list of maps,
     * where each map contains "MartialStatusCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getMartialStatus(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Fetch marital status details from the repository
        List<Object[]> results = maritalStatusLangRepository.findMartialStatusDetails(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No marital status details found for languageId: {}", languageId);
            response.put("martialStatus", Collections.emptyList());
        } else {
            // Map the results into a list of maps
            List<Map<String, String>> martialStatus = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();

                    // Handle null checks and casting
                    String martialStatusCode = (row[0] != null) ? row[0].toString() : null;
                    map.put("MartialStatusCode", martialStatusCode);

                    String shortDesc = (row[1] != null) ? row[1].toString() : null;
                    map.put(SHORT_DESC, shortDesc);

                    return map;
                })
                .toList();

            // Add marital status list to the response
            response.put("martialStatus", martialStatus);
        }

        log.debug("Exiting from getMartialStatus from Patient Service with {} entries.", response.size());
        return response;
    }


    /**
     * Retrieves category code details based on the provided language identifier.
     * <p>
     * This method queries the {@link PatCategoryLangRepository} to fetch category code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter category code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "categoryCode" mapped to a list of maps,
     * where each map contains "categoryCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getCategoryCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Fetch category code details from the repository
        List<Object[]> results = patCategoryLangRepository.findCategoryCode(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No category code details found for languageId: {}", languageId);
            response.put(CATEGORY_CODE, Collections.emptyList());
        } else {
            // Map the results into a list of maps
            List<Map<String, String>> categoryCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(CATEGORY_CODE, (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Add category code list to the response
            response.put(CATEGORY_CODE, categoryCode);
        }

        log.debug("Exiting from getCategoryCode from Patient Service with {} entries.", response.size());
        return response;
    }


    /**
     * Retrieves country code details based on the provided language identifier.
     * <p>
     * This method queries the {@link PatientCountryAndLanguageRepository} to fetch country code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter country code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "countryCode" mapped to a list of maps,
     * where each map contains "countryCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getCountryCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();
        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch country codes from repository
        List<Object[]> results = patientCountryAndLanguageRepository.findCountryCode(languageId);

        if (results == null || results.isEmpty()) {
            log.warn("No country code details found for languageId: {}", languageId);
            response.put(COUNTRY_CODE, Collections.emptyList());
        } else {
            // Map the results to the desired format
            List<Map<String, String>> countryCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(COUNTRY_CODE, (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Log the size of the final mapped result
            log.debug("Mapped {} country codes into the response.", countryCode.size());

            // Prepare the response

            response.put(COUNTRY_CODE, countryCode);
        }
        // Log the response size before exiting
        log.debug("Exiting from getCountryCode method with {} entries.", response.size());

        return response;
    }


    /**
     * Retrieves race code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPRaceLangRepository} to fetch race code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter race code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "raceCode" mapped to a list of maps,
     * where each map contains "raceCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getRaceCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch race codes from the repository
        List<Object[]> results = mpRaceLangRepository.findRaceCode(languageId);

        // Check if results are empty
        if (results == null || results.isEmpty()) {
            log.warn("No race codes found for languageId: {}", languageId);
            response.put(RACE_CODE, Collections.emptyList());
        } else {
            // Process the results into a list of maps
            List<Map<String, String>> raceCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(RACE_CODE, (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Add the processed list to the response map
            response.put(RACE_CODE, raceCode);
        }

        log.debug("Exiting from getRaceCode from Patient Service with {} entries.", response.size());
        return response;
    }


    /**
     * Retrieves religion code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPReligionLangRepository} to fetch religion code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter religion code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key RACE_CODE mapped to a list of maps,
     * where each map contains RACE_CODE and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getReligionCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch religion codes from the repository
        List<Object[]> results = mpReligionLangRepository.findReligionCode(languageId);

        // Check if results are empty
        if (results == null || results.isEmpty()) {
            log.warn("No religion codes found for languageId: {}", languageId);
            response.put(RELIGION_CODE, Collections.emptyList());
        } else {
            // Process the results into a list of maps
            List<Map<String, String>> religionCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(RELIGION_CODE, (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Add the processed list to the response map
            response.put(RELIGION_CODE, religionCode);
        }

        log.debug("Exiting from getReligionCode with {} entries for languageId: {}",
            response.size(), languageId);
        return response;
    }


    /**
     * Retrieves ethnic group code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPEthnicGroupLangRepository} to fetch ethnic group code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter ethnic group code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "ethnicCode" mapped to a list of maps,
     * where each map contains "ethnicCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getEthnicCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch ethnic codes from the repository
        List<Object[]> results = mpEthnicGroupLangRepository.findEthnicCode(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No ethnic codes found for languageId: {}", languageId);
            response.put(ETHNIC_CODE, Collections.emptyList());
        } else {
            // Process results into a list of maps
            List<Map<String, String>> ethnicCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(ETHNIC_CODE, (String) row[0]);
                    map.put(SHORT_DESC, (String) row[1]);
                    return map;
                })
                .toList();

            // Add the processed list to the response map
            response.put(ETHNIC_CODE, ethnicCode);
        }

        log.debug("Exiting from getEthnicCode with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    @Override
    public Map<String, Object> getAreaCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate the input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch area codes from the repository
        List<Object[]> results = mpResAreaLangRepository.findResAreaCode(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No area codes found for languageId: {}", languageId);
            response.put(AREA_CODE, Collections.emptyList());
        } else {
            // Process results into a list of maps
            List<Map<String, String>> areaCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(AREA_CODE, row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();

            // Add the processed list to the response
            response.put(AREA_CODE, areaCode);
        }

        log.debug("Exiting from getAreaCode with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    /**
     * Retrieves area code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPResAreaLangRepository} to fetch area code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter area code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "areaCode" mapped to a list of maps,
     * where each map contains "areaCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getTownCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate the input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch town codes from the repository
        List<Object[]> results = mpResTownLangRepository.findResTownCode(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No town codes found for languageId: {}", languageId);
            response.put(TOWN_CODE, Collections.emptyList());
        } else {
            // Process results into a list of maps
            List<Map<String, String>> townCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("townCode", row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();

            // Add the processed list to the response
            response.put("townCode", townCode);
        }

        log.debug("Exiting from getTownCode with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    /**
     * Retrieves region code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPRegionLangRepository} to fetch region code details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter region code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "regionCode" mapped to a list of maps,
     * where each map contains "regionCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getRegionCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate the input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch region codes from the repository
        List<Object[]> results = mpRegionLangRepository.findRegionCode(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No region codes found for languageId: {}", languageId);
            response.put(REGION_CODE, Collections.emptyList());
        } else {
            // Process results into a list of maps
            List<Map<String, String>> regionCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(REGION_CODE, row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();

            // Add the processed list to the response
            response.put("regionCode", regionCode);
        }

        log.info("Exiting from getRegionCode with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    /**
     * Retrieves postal code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPPostalLangRepository} to fetch postal code details,
     * processes the results into a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter postal code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "postalCode" mapped to a list of maps,
     * where each map contains "postalCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */


    @Override
    public Map<String, Object> getPostalCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate the input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch postal codes from the repository
        List<Object[]> results = mpPostalLangRepository.findPostalCode(languageId);

        // Check if results are null or empty
        if (results == null || results.isEmpty()) {
            log.warn("No postal codes found for languageId: {}", languageId);
            response.put(POSTAL_CODE, Collections.emptyList());
        } else {
            // Process results into a list of maps
            List<Map<String, String>> postalCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(POSTAL_CODE, row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();

            // Add the processed list to the response
            response.put("postalCode", postalCode);
        }

        log.debug("Exiting from getPostalCode with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    /**
     * Retrieves relationship code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPRelationshipLangRepository} to fetch relationship code details,
     * processes the results into a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter relationship code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "relationshipCode" mapped to a list of maps,
     * where each map contains "relationshipCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getRelationshipCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();
        final String RELATIONSHIP_CODE = "relationshipCode";

        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch relationship codes from the repository
        List<Object[]> results = mpRelationshipLangRepository.findRelationshipCode(languageId);

        // Check for empty results and populate response
        if (results == null || results.isEmpty()) {
            log.warn("No relationship codes found for languageId: {}", languageId);
            response.put(RELATIONSHIP_CODE, Collections.emptyList());
        } else {
            // Map results into a list of maps
            List<Map<String, String>> relationshipCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put(RELATIONSHIP_CODE, row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();

            response.put(RELATIONSHIP_CODE, relationshipCode);
        }

        log.debug("Exiting from getRelationshipCode with {} entries for languageId: {}", response.size(), languageId);
        return response;
    }


    /**
     * Retrieves occupation class code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPOccupationClassLangRepository} to fetch occupation class code details,
     * processes the results into a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter occupation class code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "occupationClassCode" mapped to a list of maps,
     * where each map contains "occupationClassCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getOccupationClassCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch occupation class codes from the repository
        List<Object[]> results = mpOccupationClassLangRepository.findOccupationClassCode(languageId);

        // Process results
        List<Map<String, String>> occupationClassCode;
        if (results == null || results.isEmpty()) {
            log.warn("No occupation class codes found for languageId: {}", languageId);
            occupationClassCode = Collections.emptyList();
        } else {
            occupationClassCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("occupationClassCode", row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();
        }

        // Populate the response
        response.put("occupationClassCode", occupationClassCode);
        log.debug("Exiting from getOccupationClassCode with {} entries for languageId: {}", occupationClassCode.size(), languageId);
        return response;
    }


    /**
     * Retrieves occupation code details based on the provided language identifier.
     * <p>
     * This method queries the {@link MPOccupationLangRepository} to fetch occupation code details,
     * processes the results into a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @param languageId the language identifier used to filter occupation code details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @return a {@link Map} containing the key "occupationCode" mapped to a list of maps,
     * where each map contains "occupationCode" and "shortDesc" as key-value pairs.
     * @throws IllegalArgumentException if {@code languageId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getOccupationCode(String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        // Validate input
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        // Fetch occupation codes from the repository
        List<Object[]> results = mpOccupationLangRepository.findOccupationCode(languageId);

        // Process results
        List<Map<String, String>> occupationCode;
        if (results == null || results.isEmpty()) {
            log.warn("No occupation codes found for languageId: {}", languageId);
            occupationCode = Collections.emptyList();
        } else {
            occupationCode = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("occupationCode", row[0] != null ? row[0].toString() : null);
                    map.put(SHORT_DESC, row[1] != null ? row[1].toString() : null);
                    return map;
                })
                .toList();
        }

        // Populate the response
        response.put("occupationCode", occupationCode);
        log.info("Exiting from getOccupationCode with {} entries for languageId: {}", occupationCode.size(), languageId);
        return response;
    }


    /**
     * Retrieves a list of referral details based on the provided language identifier and module ID.
     * <p>
     * This method queries the {@link ReferralRepository} to fetch referral details, filtering based on
     * the given {@code languageId} and {@code moduleId}.
     * </p>
     *
     * @param languageId the language identifier used to filter referral details.
     *                   Typically, this corresponds to a specific language code (e.g., "en", "fr").
     * @param moduleId   the module identifier used to filter the referral details.
     *                   This helps in fetching referral details specific to a module.
     * @return a {@link List} of maps where each map contains referral details, such as referral code
     * and description, corresponding to the given language and module.
     * @throws IllegalArgumentException if {@code languageId} or {@code moduleId} is null or empty.
     * @throws RuntimeException         if an error occurs while fetching data from the repository.
     */

    @Override
    public List<Map<String, Object>> getReferralList(String languageId, String moduleId) {
        validateLanguage(languageId);
        // Validate inputs
        if (languageId == null || languageId.trim().isEmpty()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        if (moduleId == null || moduleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Module ID must not be null or empty.");
        }

        // Fetch referral list from the repository
        List<Map<String, Object>> referralList = referralRepository.getReferralList(languageId, moduleId);

        // Check if referral list is empty
        if (referralList == null || referralList.isEmpty()) {
            log.warn("No referral list found for languageId: {} and moduleId: {}", languageId, moduleId);
            return Collections.emptyList();
        } else {
            log.debug("Successfully retrieved referral list with {} entries for languageId: {} and moduleId: {}.", referralList.size(), languageId, moduleId);
        }

        return referralList;
    }

    /**
     * Retrieves the details of all name  prefix.
     * <p>
     * This method queries the {@link MPNamePrefixRepository} to fetch active name prefix details,
     * maps the results to a list of key-value pairs, and returns them as part of a response map.
     * </p>
     *
     * @return a {@link Map} containing the key "namePrefixDetails" mapped to a list of maps,
     * where each map contains "namePrefix" , "namePrefixLocLang" and prefixSex as key-value pairs.
     * @throws RuntimeException if an error occurs while fetching data from the repository.
     */

    @Override
    public Map<String, Object> getNamePrefix() {

        List<Object[]> results = mpNamePrefixRepository.getNamePrefix();
        Map<String, Object> response = new HashMap<>();

        if (results != null) {
            List<Map<String, String>> namePrefixDetails = results.stream()
                .map(row -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("namePrefix", (String) row[0]);
                    map.put("namePrefixLocLang", (String) row[1]);
                    String prefixSex = (row[2] != null) ? row[2].toString() : null;
                    map.put("prefixSex", prefixSex);
                    return map;
                })
                .toList();

            response.put("namePrefixDetails", namePrefixDetails);
        } else {
            log.warn("No name prefix details found.");
            response.put("namePrefixDetails", Collections.emptyList());
        }
        return response;
    }

    /**
     * Calls the stored procedure `GENERATE_PATIENT_ID` to generate a patient ID based on the provided request parameters.
     *
     * <p>The method uses {@link JdbcTemplate} to execute the stored procedure. It prepares the
     * callable statement, sets the input parameters, registers the output parameters,
     * and retrieves the results. Any errors reported by the procedure are thrown as runtime exceptions.
     * </p>
     *
     * @param patientIdRequest an instance of {@link PatientIdRequest} containing the input parameters required
     *                         for the procedure:
     *                         <ul>
     *                           <li>P_PAT_SER_GRP_CODE: Patient Service Group Code</li>
     *                           <li>P_SITE_OR_FACILITY_ID: Site or Facility ID</li>
     *                           <li>P_ALT_ID1_NO: Alternate ID (optional)</li>
     *                           <li>P_COMBINED_REL_LEVEL_CODE: Combined Relationship Level Code (optional)</li>
     *                           <li>P_SEX_IND: Sex Indicator (optional)</li>
     *                         </ul>
     * @return the generated patient ID as a {@link String}.
     * @throws RuntimeException if the stored procedure returns an error message in its output parameters.
     */

    @Override
    public String generatePatientId(PatientIdRequest patientIdRequest) {
        String procedureCall = "{ call GENERATE_PATIENT_ID(?, ?, ?, ?, ?, ?, ?) }";
        return jdbcTemplate.execute(
            connection -> {
                CallableStatement callableStatement = connection.prepareCall(procedureCall);
                // Set IN parameters
                callableStatement.setString(1, patientIdRequest.getPatSerGrpCode());
                callableStatement.setString(2, patientIdRequest.getSiteOrFacilityId());
                callableStatement.setString(3, patientIdRequest.getAltId1No());
                callableStatement.setString(4, patientIdRequest.getCombinedRelLevelCode());
                callableStatement.setString(5, patientIdRequest.getSexInd());

                // Register OUT parameters
                callableStatement.registerOutParameter(6, Types.VARCHAR);
                callableStatement.registerOutParameter(7, Types.VARCHAR);

                return callableStatement;
            },
            (CallableStatement callableStatement) -> {
                callableStatement.execute();
                // Handle OUT parameters
                String returnValue = callableStatement.getString(6);
                String errorMsg = callableStatement.getString(7);

                // Check for errors
                if (errorMsg != null && !errorMsg.isEmpty()) {
                    throw new RuntimeException("Error: " + errorMsg);
                }

                return returnValue;
            }
        );
    }


    @Override
    public String getSiteOrFacility(String patSerGrpCode, String facilityId) {
        // Default value
        String lCtl = "U";
        String resolvedFacilityId = facilityId;

            // Fetch control value
            lCtl = patientRepository.findPatNoCtrlByPatSerGrpCode(patSerGrpCode)
                .orElse(lCtl);

            if (!"U".equals(lCtl)) {
                // Fetch site ID if lCtl is not 'U'
                resolvedFacilityId = patientRepository.findSiteId()
                    .orElseThrow(() -> new RuntimeException("Site ID not found"));
            }


        return resolvedFacilityId;
    }


    /**
     * Retrieves a list of encounters for a given facility and patient ID with language-specific details.
     *
     * @param facilityId the ID of the facility
     * @param patientId  the ID of the patient
     * @param languageId the language ID for fetching localized data
     * @param pageable   pagination details (page number and size)
     * @return a list of maps containing encounter details
     * @throws InvalidPatientIdException if the patient name cannot be found for the given patient ID
     */

    public Map<String, Object> getEncountersByFacilityIdAndPatientId(String facilityId, String patientId, String languageId, Pageable pageable) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        log.info("Fetching encounters for facilityId: {}, patientId: {}, languageId: {}", facilityId, patientId, languageId);

        // Fetch encounters using repository
        Page<LimitedEncounterView> limitedEncounterViews;
        try {
            limitedEncounterViews = limitedEncounterViewRepository.findByFacilityIdAndPatientId(facilityId, patientId, pageable);
            log.debug("Fetched {} encounters for patientId: {} (Page: {}, Size: {})",
                    limitedEncounterViews.getContent().size(), patientId, pageable.getPageNumber(), pageable.getPageSize());
        } catch (Exception e) {
            log.error("Error fetching encounters for patientId: {} and facilityId: {}", patientId, facilityId, e);
            throw new RuntimeException("Failed to fetch encounters");
        }

        // Fetch patient name and handle error if null
        String patientName;
        try {
            patientName = getPatientName(patientId, languageId);
            if (patientName == null) {
                String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1037,languageId);
                log.error("Patient name {} is null", patientId);
                throw new InvalidPatientIdException(ErrorCodes.ERROR_RL1037, ErrorCodes.ERROR_RL1037 + "- "+ errorMessage);
            }
        } catch (InvalidPatientIdException e) {
            log.error("Error fetching patient {} in getEncountersByFacilityIdAndPatientId", patientId, e);
            throw new InvalidPatientIdException(ErrorCodes.ERROR_RL1037, ErrorCodes.ERROR_RL1037 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1037,languageId));
        }

        // Process and transform encounters
        List<Map<String, Object>> encounterList = limitedEncounterViews.getContent().stream()
                .map(encounter -> {
                    Map<String, Object> encounterMap = new HashMap<>();
                    try {
                        encounterMap.put("RegistrationDateTime", encounter.getRegnDateTime() != null
                                ? LocalDateTime.ofInstant(encounter.getRegnDateTime().toInstant(), ZoneId.systemDefault()).format(formatter)
                                : null);
                        encounterMap.put(EPISODE_TYPE, encounter.getEncounterType());
                        encounterMap.put(EPISODE_ID, encounter.getEpisodeId());
                        encounterMap.put(SOURCE_CODE, encounter.getSourceCode());
                        encounterMap.put(SOURCE_DESCRIPTION, getSourceDescription(encounter.getEncounterType(), facilityId, encounter.getSourceCode(), languageId));
                        encounterMap.put("doctorId", encounter.getPhysicianCode());
                        encounterMap.put(DOCTOR_NAME, getPhysicianName(encounter.getEncounterType(), facilityId, encounter.getPhysicianCode(), languageId));
                        encounterMap.put(VISIT_TFR_NUMBER, encounter.getVisitId());
                        encounterMap.put("ADMtypeCode", encounter.getVstAdmTypeCode());
                        encounterMap.put("admTypeCodeDescription", getAdmTypeCodeDescription(encounter.getEncounterType(), encounter.getVstAdmTypeCode(), languageId, facilityId));
                        encounterMap.put(PATIENT_NAME, patientName);

                        String episodeType = encounter.getEncounterType();
                        String patientClass = determinePatientClass(episodeType);
                        String ndEpisodeType = determineEpisodeType(patientClass);

                        encounterMap.put(PATIENT_CLASS, patientClass);
                        encounterMap.put("ndEpisodeType", ndEpisodeType);
                    } catch (Exception e) {
                        log.error("Error processing encounter with episodeId: {}", encounter.getEpisodeId(), e);
                        throw new RuntimeException("Error processing encounter data");
                    }
                    return encounterMap;
                }).toList();

        // Prepare the paginated response
        return preparePaginatedResponse(limitedEncounterViews.getTotalElements(),limitedEncounterViews.getNumber(),limitedEncounterViews.getTotalPages(),limitedEncounterViews.getSize(),encounterList);
    }



    /**
     * Determines the patient class based on episode type.
     *
     * @param episodeType the episode type
     * @return the patient class
     */
    public String determinePatientClass(String episodeType) {
        if (episodeType != null) {
            switch (episodeType) {
                case "I":
                    return "IP";
                case "O":
                    return "OP";
                case "H":
                    return "XT";
                default:
                    return UNKNOWN;
            }
        }
        return UNKNOWN;
    }

    /**
     * Determines the episode type based on patient class.
     *
     * @param patientClass the patient class
     * @return the derived episode type
     */
    private  static final String OUTPATIENT = "Outpatient";
    private static final String REFFERAL="Referral";
    private static final String INPATIENT ="Inpatient";

    public String determineEpisodeType(String patientClass) {
        if (patientClass == null) {
            return OUTPATIENT;
        }
        switch (patientClass) {
            case "IP":
                return INPATIENT;
            case "XT":
                return REFFERAL;
            default:
                return OUTPATIENT;
        }
    }

    /**
     * Fetches the source description based on encounter type, facility, and source code.
     *
     * @param encounterType the type of encounter (e.g., "I" for inpatient, "O" for outpatient)
     * @param facilityId    the ID of the facility
     * @param sourceCode    the source code related to the encounter
     * @param languageId    the language ID for translation
     * @return the source description based on the encounter type, or null if not found
     */
    public String getSourceDescription(String encounterType, String facilityId, String sourceCode, String languageId) {
        log.info("Fetching source description for encounterType: {}, facilityId: {}, sourceCode: {}, languageId: {}",
            encounterType, facilityId, sourceCode, languageId);

        Map<EpisodeType, Function<String, String>> encounterTypeToDescription = Map.of(
            EpisodeType.INPATIENT, source -> ipNursingUnitLangRepository.getSourceDescription(facilityId, source, languageId),
            EpisodeType.OUTPATIENT, source -> opClinicLangRepository.findSourceDescription(facilityId, source, languageId),
            EpisodeType.EXTERNAL_PATIENT, source -> referralLanguageRepository.getSourceDescriptionForReferral(sourceCode, languageId),
            EpisodeType.REFERRAL_PATIENT, source -> referralLanguageRepository.getSourceDescriptionForReferral(sourceCode, languageId)
        );


        try {
            // Fetch the corresponding description based on encounter type
            Function<String, String> descriptionFetcher = encounterTypeToDescription.get(encounterType.toUpperCase());

            if (descriptionFetcher != null) {
                String description = descriptionFetcher.apply(sourceCode);
                log.info("Successfully fetched source description: {}", description);
                return description;
            } else {
                log.warn("Encounter type {} not found. Returning null.", encounterType);
                return null;
            }
        } catch (Exception e) {
            log.error("An error occurred while fetching source description for encounterType: {}, sourceCode: {}, error: {}",
                encounterType, sourceCode, e.getMessage(), e);
            throw new RuntimeException("Error fetching source description", e);
        }
    }

    /**
     * Fetches the physician name based on episode type, facility, and physician code.
     *
     * @param episodeType   the type of episode (e.g., "I" for inpatient, "O" for outpatient)
     * @param facilityId    the ID of the facility
     * @param physicianCode the code for the physician
     * @param languageId    the language ID for translation
     * @return the physician name, or null if not found or not applicable
     */
    public String getPhysicianName(String episodeType, String facilityId, String physicianCode, String languageId) {
        // Log input parameters for tracing
        log.info("Fetching physician name for episodeType: {}, facilityId: {}, physicianCode: {}, languageId: {}",
            episodeType, facilityId, physicianCode, languageId);


        try {
            if (episodeType.equalsIgnoreCase("I") || episodeType.equalsIgnoreCase("O")) {
                String physicianName = consultDescriptionRepository.getDoctorName(facilityId, physicianCode, languageId);
                if (physicianName != null) {
                    log.info("Successfully fetched physician name: {}", physicianName);
                } else {
                    log.warn("Physician name not found for physicianCode: {}, returning null.", physicianCode);
                }
                return physicianName;
            } else {
                log.info("Episode type {} does not require a physician name, returning null.", episodeType);
                return null;
            }
        } catch (Exception e) {
            log.error("An error occurred while fetching physician name for episodeType: {}, physicianCode: {}, error: {}",
                episodeType, physicianCode, e.getMessage(), e);
            throw new RuntimeException("Error fetching physician name", e);
        }
    }

    /**
     * Fetches the admission type code description based on episode type and admission type code.
     *
     * @param episodeType    the type of episode (e.g., "I" for inpatient, "O" for outpatient)
     * @param vstAdmTypeCode the admission type code
     * @param languageId     the language ID for translation
     * @param facilityId     the ID of the facility (used for outpatient type)
     * @return the description of the admission type, or null if not found or not applicable
     */
    public String getAdmTypeCodeDescription(String episodeType, String vstAdmTypeCode, String languageId, String facilityId) {
        log.info("Fetching admission type code description for episodeType: {}, vstAdmTypeCode: {}, languageId: {}, facilityId: {}",
            episodeType, vstAdmTypeCode, languageId, facilityId);

        try {
            String admTypeCodeDescription = null;

            // Check if the episode type is "I" (Inpatient)
            if (episodeType.equalsIgnoreCase("I")) {
                admTypeCodeDescription = ipAdmissionTypeLangVwRepository.findAdmissionTypeDesc(vstAdmTypeCode, languageId);
                if (admTypeCodeDescription != null) {
                    log.info("Successfully fetched admission type description for inpatient: {}", admTypeCodeDescription);
                } else {
                    log.warn("Admission type description not found for inpatient, vstAdmTypeCode: {}, returning null.", vstAdmTypeCode);
                }

                // Check if the episode type is "O" (Outpatient)
            } else if (episodeType.equalsIgnoreCase("O")) {
                admTypeCodeDescription = opVisitTypeLangVwRepository.findVisitDesc(facilityId, vstAdmTypeCode, languageId);
                if (admTypeCodeDescription != null) {
                    log.info("Successfully fetched admission type description for outpatient: {}", admTypeCodeDescription);
                } else {
                    log.warn("Admission type description not found for outpatient, vstAdmTypeCode: {}, returning null.", vstAdmTypeCode);
                }

            } else {
                log.info("Episode type {} does not require admission type description, returning null.", episodeType);
            }

            return admTypeCodeDescription;
        } catch (Exception e) {
            log.error("An error occurred while fetching admission type code description for episodeType: {}, vstAdmTypeCode: {}, error: {}",
                episodeType, vstAdmTypeCode, e.getMessage(), e);
            throw new RuntimeException("Error fetching admission type code description", e); // Or custom exception
        }
    }


    /**
     * Fetches the patient's name based on the provided patient ID and language ID.
     * If the patient name is not found using the provided patient ID, it attempts to fetch it using the corrected patient ID.
     *
     * @param patientId  the ID of the patient
     * @param languageId the language ID for translation
     * @return the name of the patient
     * @throws RuntimeException if the patient ID is null or if no patient name is found
     */
    public String getPatientName(String patientId, String languageId) {
        // Log input parameters for tracing
        log.info("Fetching patient name for patientId: {}, languageId: {}", patientId, languageId);

        if (patientId == null) {
            log.error("Patient ID is null. Unable to fetch patient name.");
            throw new ResourceNotFoundException(ErrorCodes.ERROR_RL1037, ErrorCodes.ERROR_RL1037 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1037,languageId));
        }

        try {
            String patientName = patientRepository.getPatientName(languageId, patientId);
            if (patientName == null) {
                log.warn("Patient name not found for patientId: {}, attempting to fetch using corrected patient ID.", patientId);
                String correctPatientId = duplicatePatientRepository.getCorrectPatientId(patientId);
                if (correctPatientId != null) {
                    patientName = patientRepository.getPatientName(languageId, correctPatientId);
                    if (patientName != null) {
                        log.info("Successfully fetched patient name using corrected patient ID: {}", correctPatientId);
                    } else {
                        log.warn("Patient name still not found using corrected patient ID: {}", correctPatientId);
                    }
                } else {
                    log.warn("No corrected patient ID found for patientId: {}", patientId);
                }
            } else {
                log.info("Successfully fetched patient name for patientId: {}", patientId);
            }

            return patientName;
        } catch (Exception e) {
            log.error("An error occurred while fetching patient name for patientId: {}, error: {}", patientId, e.getMessage(), e);
            throw new RuntimeException("Error fetching patient name", e); // Or custom exception
        }
    }

    /**
     * This method handles the selection of a referral based on the provided parameters.
     * It computes the patient class based on episode type and returns referral details.
     * <p>
     * Referred Procedure - WHEN_SELECT_AS_REFERRAL
     *
     * @param patientId          the patient ID
     * @param episodeType        the episode type
     * @param episodeId          the episode ID
     * @param visitId            the visit ID
     * @param facilityId         the facility ID
     * @param performSiteCode    the perform site code
     * @param languageId         the language ID
     * @param specimenNumber     the specimen number
     * @param applicationVersion the application version
     * @return a map containing referral details and patient information
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the thread is interrupted during execution
     */
    public Map<String, Object> whenSelectAsReferral(String patientId, String episodeType, String episodeId, String visitId, String facilityId, String performSiteCode, String languageId, String specimenNumber, String applicationVersion, String sectionCode) throws IOException, InterruptedException {
        // Initialize the return map
        Map<String, Object> selectReferral;
        // Logging the input parameters
        log.info("Processing referral for patientId: {}, episodeType: {}, episodeId: {}, visitId: {}, facilityId: {}, performSiteCode: {}, languageId: {}, specimenNumber: {}, applicationVersion: {}, sectionCode: {}",
            patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode);

        // Default values
        String episodeTypeNew = "H";
        String sourceType = "";

        if (episodeTypeNew.equalsIgnoreCase("I")) {
            sourceType = "W";
        } else if (episodeTypeNew.equalsIgnoreCase("O")) {
            sourceType = "C";
        } else if (episodeTypeNew.equalsIgnoreCase("H") || episodeTypeNew.equalsIgnoreCase("R")) {
            sourceType = "E";
        }

        // Determine patient class based on episode type
        String patientClass = determinePatientClass(episodeTypeNew);

        // Determine the new episode type description
        String ndEpisodeType = determineEpisodeType(patientClass);

        // Fetch referral details and patient information
        try {
            selectReferral = paramValueOut(patientId, facilityId, performSiteCode, specimenNumber, languageId, applicationVersion);
            selectReferral.putAll(fetchInOutPatientDetails(patientId, languageId));
            selectReferral.put("modifiedEpisodeType", ndEpisodeType);
            selectReferral.put(SOURCE_TYPE, sourceType);
        } catch (Exception e) {
            log.error("Error occurred while fetching referral details for patientId: {}", patientId, e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Error processing referral details", e); // You can create a custom exception for more context
        }

        HttpResponse<String> orderURLForOrderTypeCode = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/getSectionDescriptionAndOrderTypeCode/" + sectionCode);
        if (orderURLForOrderTypeCode.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to fetch order type code for sectionCode: {}", sectionCode);
            throw new RuntimeException("Failed to fetch order type code");
        }
        Map<String, Object> orderTypeCodeMap = objectMapper.readValue(orderURLForOrderTypeCode.body(), new TypeReference<Map<String, Object>>() {});
        selectReferral.put(ORDER_TYPE_CODE, orderTypeCodeMap.get(ORDER_TYPE_CODE));

        // Log the successful referral details
        log.info("Referral details successfully fetched for patientId: {}", patientId);
        return selectReferral;
    }

    /**
     * This method makes an API call to fetch form-init data and returns a map of referral fields
     * with relevant patient and episode information.
     *
     * @param patientId          the patient ID
     * @param facilityId         the facility ID
     * @param performSiteCode    the perform site code
     * @param specimenNumber     the specimen number
     * @param languageId         the language ID
     * @param applicationVersion the application version
     * @return a map containing referral fields
     * @throws IOException          if an I/O error occurs while reading the response
     * @throws InterruptedException if the thread is interrupted during execution
     */

    public Map<String, Object> paramValueOut(String patientId,String facilityId, String performSiteCode, String specimenNumber, String languageId, String applicationVersion) throws IOException, InterruptedException {

        // Initialize the referral fields map
        Map<String, Object> referralFields = new HashMap<>();

        try {
            // Log the start of the API call
            log.debug("Making API call to fetch form-init data for specimenNumber: {}, facilityId: {}, languageId: {}, applicationVersion: {}", specimenNumber, facilityId, languageId, applicationVersion);

            // Make the API call to retrieve form-init data
            HttpResponse<String> orderURL = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/form-init/" + specimenNumber + "/" + facilityId + "/" + languageId + "/" + applicationVersion);

            // Parse the API response
            Map<String, Object> dateCollection = objectMapper.readValue(orderURL.body(), Map.class);

            // Log the retrieved data
            log.debug("Form-init data retrieved: {}", dateCollection);

            // Prepare the referral fields map
            String trainingType = "ENC"; // Assuming "ENC" is a fixed value for transaction type
            referralFields.put("TrainingType", trainingType);
            referralFields.put(PATIENT_ID, patientId);
            // Set episodeId and visitId to null as per the method logic
            referralFields.put(EPISODE_ID, null);
            referralFields.put("visitId", null);
            referralFields.put("facilityId", facilityId);
            referralFields.put("performSiteCode", performSiteCode);

            // Populate the referral fields with data from the API response or default to empty string
            referralFields.put(COLLECTION_DATE_TIME, dateCollection.getOrDefault(COLLECTION_DATE_TIME, " "));
            referralFields.put("receivedDateTime", dateCollection.getOrDefault("receivedDateTime", " "));
            referralFields.put("registerDateTime", dateCollection.getOrDefault("registerDateTime", " "));

            log.debug("Referral fields populated: {}", referralFields);
        } catch (IOException | InterruptedException e) {
            log.error("Error occurred while making API call or parsing the response: ", e);
            throw e;
        }

        return referralFields;
    }

    /**
     * Retrieves a list of perform site descriptions and codes based on the location access type
     * and user-specific criteria. The method interacts with multiple repositories and an API service
     * to fetch and map the necessary information.
     *
     * @param facilityId  the facility ID
     * @param languageId  the language ID
     * @param userId      the user ID
     * @param sectionCode the section code
     * @return a map containing the perform site descriptions and codes
     * @throws IOException          if an I/O error occurs during the API call
     * @throws InterruptedException if the thread is interrupted during execution
     */

    public List<Map<String, Object>> getPerformSiteCodeDescriptionList(
            String facilityId, String languageId, String userId, String sectionCode)
            throws IOException, InterruptedException {

        validateLanguage(languageId);
        List<Object[]> performSiteLists = new ArrayList<>();
        List<Map<String, Object>> result = new ArrayList<>();

        try {
            log.debug("Making API call to fetch location access type for facilityId: {}, sectionCode: {}, userId: {}",
                    facilityId, sectionCode, userId);

            HttpResponse<String> orderURL = apiService.makeApiCallForGet(
                    apiEndpoints.getOrder() + "api/order/getNdLocation/" + facilityId + "/" + sectionCode + "/" + userId);
            String locationAccessType = orderURL.body();

            log.debug("Location access type retrieved: {}", locationAccessType);

            if ("AA".equalsIgnoreCase(locationAccessType) || "SA".equalsIgnoreCase(locationAccessType)) {
                performSiteLists = performSiteLanguageViewRepository.findPerformSiteDescriptionsandCode(facilityId, languageId);
            } else if ("AS".equalsIgnoreCase(locationAccessType) || "SS".equalsIgnoreCase(locationAccessType)) {
                performSiteLists = userDeptSiteRepository.findSiteDescriptionsByFacilityAndUserSection(facilityId, languageId, userId, sectionCode);
            } else {
                performSiteLists = Collections.emptyList();
            }

            log.debug("Perform site list fetched: {}", performSiteLists);

            // Convert list of Object[] to list of Map<String, Object>
            for (Object[] performSite : performSiteLists) {
                Map<String, Object> performSiteMap = new HashMap<>();
                performSiteMap.put(PERFORM_SITE_DESCRIPTION, performSite[0] != null ? performSite[0].toString() : null);
                performSiteMap.put(SITE_STATUS, performSite[1] != null ? performSite[1].toString() : null);
                result.add(performSiteMap);
            }

        } catch (IOException | InterruptedException e) {
            log.error("Error occurred while making the API call or fetching the perform site data:", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Error occurred while making the API call or fetching the perform site data.");
        }

        return result;
    }

    /**
     * Filters encounters based on the doctor name and returns a list of encounters
     * matching the provided doctor name.
     *
     * @param facilityId the facility ID
     * @param patientId  the patient ID
     * @param languageId the language ID
     * @param doctorName the name of the doctor to filter encounters by
     * @param pageable   the pagination information
     * @return a list of encounters filtered by doctor name
     */

    public Map<String, Object> getFilteredEncountersByDoctorName(String facilityId, String patientId, String languageId, String doctorName, Pageable pageable) {
        validateLanguage(languageId);
        log.debug("Fetching encounters for patientId: {}, facilityId: {}, languageId: {}, doctorName: {}", patientId, facilityId, languageId, doctorName);

        // Fetch paginated encounters
        Map<String, Object> paginatedEncounters = getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        List<Map<String, Object>> encounters = (List<Map<String, Object>>) paginatedEncounters.get(CONTENT);

        // Log the total encounters fetched
        log.debug("Total encounters fetched: {}", encounters.size());

        // Filter encounters based on the doctor name
        List<Map<String, Object>> filteredEncounters = encounters.stream()
                .filter(encounter -> {
                    String encounterDoctorName = (String) encounter.get(DOCTOR_NAME);
                    return encounterDoctorName != null && encounterDoctorName.trim().toLowerCase().contains(doctorName);
                })
                .toList();

        // Handle pagination for the filtered results
        int totalRecords = filteredEncounters.size();
        int totalPages = (int) Math.ceil((double) totalRecords / pageable.getPageSize());
        int fromIndex = Math.min((int) pageable.getOffset(), totalRecords);
        int toIndex = Math.min(fromIndex + pageable.getPageSize(), totalRecords);

        if (fromIndex > toIndex) {
            throw new RuntimeException("Page index out of bounds");
        }

        List<Map<String, Object>> paginatedFilteredEncounters = filteredEncounters.subList(fromIndex, toIndex);

        // Prepare the paginated response
        Map<String, Object> response = preparePaginatedResponse(totalRecords,pageable.getPageNumber(),totalPages,pageable.getPageSize(),paginatedFilteredEncounters);

        log.debug("Returning {} filtered encounters for page: {}", filteredEncounters.size(), pageable.getPageNumber());
        return response;

    }


    /**
     * Retrieves the order list by encounter for a given patient, facility, and other parameters.
     * It makes calls to the Facility service and Order service, processes the response,
     * and returns a list of orders with additional custom fields.
     *
     * @param patientId          The ID of the patient.
     * @param facilityId         The ID of the facility.
     * @param applicationVersion The version of the application making the request.
     * @param orderTypeCode      The type of the order.
     * @param page               The page number for pagination.
     * @param size               The size of the page for pagination.
     * @param sort               The sort criteria.
     * @return A list of maps representing orders associated with the given patient encounter.
     * @throws IOException          If there is an issue with input/output operations.
     * @throws InterruptedException If the thread is interrupted while waiting for an API response.
     */

    @Override
    public Map<String, Object> getOrderListByEncounter(
            String patientId,
            String facilityId,
            String applicationVersion,
            String orderTypeCode,
            int page,
            int size,
            String sort
    ) throws IOException, InterruptedException {
        int statCount = 0;
        int urgentCount = 0;
        int routineCount = 0;

        log.debug("Fetching registration parameters for facilityId: {}", facilityId);

        // Fetch regPossBeforeCollYn and regPossBeforeDispYn from the Facility service
        String regPossBeforeCollYnUrl = apiEndpoints.getFacility() + "api/facility/" + facilityId;
        HttpResponse<String> regPossBeforeCollYnResponse = apiService.makeApiCallForGet(regPossBeforeCollYnUrl);
        Map<String, Object> responseMap = objectMapper.readValue(regPossBeforeCollYnResponse.body(), Map.class);

        String regPossBeforeCollYn = responseMap.getOrDefault("regPossibleBeforeCollYn", "N").toString();
        String regPossBeforeDispYn = responseMap.getOrDefault("regPossibleBeforeDispYn", "N").toString();

        log.debug("Registration parameters fetched: regPossBeforeCollYn: {}, regPossBeforeDispYn: {}", regPossBeforeCollYn, regPossBeforeDispYn);

        // Build OrderListByEncounter URL
        String orderListByEncounterUrl = apiEndpoints.getOrder() + "api/order/orderListByEncounter/"
                + patientId + "/"
                + facilityId + "/"
                + regPossBeforeCollYn + "/"
                + regPossBeforeDispYn + "/"
                + applicationVersion + "/"
                + orderTypeCode + "/"
                + page + "/"
                + size + "/"
                + sort;

        log.debug("Fetching order list from Order service with URL: {}", orderListByEncounterUrl);

        // Fetch order list from Order service
        HttpResponse<String> orderListByEncounterResponse = apiService.makeApiCallForGet(orderListByEncounterUrl);

        // Deserialize response as a map
        Map<String, Object> orderResponse = objectMapper.readValue(orderListByEncounterResponse.body(), Map.class);

        // Extract totalRecords and content
        int totalRecords = (int) orderResponse.getOrDefault("totalRecords", 0);
        List<Map<String, Object>> fullOrderList = (List<Map<String, Object>>) orderResponse.get(CONTENT);

        log.debug("Fetched {} orders from Order service", fullOrderList.size());

        // Process each order entry
        for (Map<String, Object> orderMap : fullOrderList) {
            // Map patientClass to episodeType
            String patientClass = orderMap.get(PATIENT_CLASS).toString();
            String patientClassValue = switch (patientClass) {
                case "IP" -> INPATIENT;
                case "XT" -> REFFERAL;
                default -> OUTPATIENT;
            };
            orderMap.put(EPISODE_TYPE, patientClassValue);

            // Map SourceType to type
            String sourceType = orderMap.get(SOURCE_TYPE).toString();
            String sourceTypeValue = switch (sourceType) {
                case "W", "N" -> "Ward";
                case "C" -> "Clinic";
                case "D" -> "Department";
                default -> REFFERAL;
            };

            orderMap.put(TYPE, sourceTypeValue);

            String urgencyIndr = orderMap.get(URGENCY_INDICATOR).toString();

            // Increment the respective urgency count
            if ("S".equals(urgencyIndr)) {
                statCount++;
            } else if ("U".equals(urgencyIndr)) {
                urgentCount++;
            } else if ("R".equals(urgencyIndr)) {
                routineCount++;
            }
        }

        // Create response summary
        Map<String, Object> countMap = new HashMap<>();
        countMap.put(STAT_COUNT, statCount);
        countMap.put(URGENT_COUNT, urgentCount);
        countMap.put(ROUTINE_COUNT, routineCount);

        Map<String, Object> paginatedResponse = preparePaginatedResponse(totalRecords,page, (int) Math.ceil((double) totalRecords / size),size,fullOrderList);
        paginatedResponse.put(SUMMARY, countMap);

        return paginatedResponse;
    }



    /**
     * Retrieves a list of orders filtered by the doctor name for a specific patient and facility.
     * It fetches the orders from the encounter list and filters them based on the provided doctor name.
     *
     * @param doctorName         The name of the doctor.
     * @param patientId          The ID of the patient.
     * @param facilityId         The ID of the facility.
     * @param applicationVersion The version of the application making the request.
     * @param orderTypeCode      The type of the order.
     * @param page               The page number for pagination.
     * @param size               The size of the page for pagination.
     * @param sort               The sort criteria.
     * @return A list of orders filtered by the doctor name.
     * @throws IOException          If there is an issue with input/output operations.
     * @throws InterruptedException If the thread is interrupted while waiting for an API response.
     */


    public Map<String, Object> getOrdersByDoctorName(String doctorName, String patientId, String facilityId, String applicationVersion, String orderTypeCode, int page, int size, String sort) throws IOException, InterruptedException {
        log.debug("Fetching orders by doctor name: {} for patientId: {} and facilityId: {}", doctorName, patientId, facilityId);

        // Fetch the order list by encounter using the provided method
        Map<String, Object> allEncountersResponse = getOrderListByEncounter(patientId, facilityId, applicationVersion, orderTypeCode, 0, Integer.MAX_VALUE, sort);
        List<Map<String, Object>> allEncounters = (List<Map<String, Object>>) allEncountersResponse.get(CONTENT);

        log.debug("Fetched {} total encounters for patientId: {} from facilityId: {}", allEncounters.size(), patientId, facilityId);

        // Filter orders by doctor name
        List<Map<String, Object>> filteredEncounters = allEncounters.stream()
            .filter(encounter -> {
                String encounterDoctorName = (String) encounter.get(DOCTOR_NAME);
                return encounterDoctorName != null && encounterDoctorName.trim().toLowerCase().contains(doctorName);
            })
            .toList();

        log.debug("Filtered {} encounters by doctor name: {}", filteredEncounters.size(), doctorName);

        // Handle pagination for the filtered results
        int totalRecords = filteredEncounters.size();
        int totalPages = (int) Math.ceil((double) totalRecords / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalRecords);


        List<Map<String, Object>> paginatedContent = filteredEncounters.subList(fromIndex, toIndex);

        // Prepare the paginated response
        Map<String, Object> paginatedResponse = preparePaginatedResponse(totalRecords,page,totalPages,size,paginatedContent);
        log.debug("Returning paginated response with {} encounters for page: {}", paginatedContent.size(), page);

        return paginatedResponse;
    }

    /**
     * Links order details for the provided parameters.
     *
     * <p>This method fetches order details by making an API call to the specified URL
     * constructed using input parameters. It performs validations on the data
     * retrieved and enriches the response by adding derived fields. The method
     * handles potential issues with data formats, missing fields, and business rule violations.
     *
     * @param specimenNo         The specimen number for the order.
     * @param orderId            The order ID to retrieve details for.
     * @param languageId         The language ID for localized content.
     * @param orderTypeCode      The type code of the order.
     * @param applicationVersion The version of the application making the request.
     * @param facilityId         The ID of the facility associated with the order.
     * @param sectionCode        The section code for categorization of the order.
     * @return A map containing enriched order details including the previous specimen presence status.
     * @throws IOException          If an I/O error occurs during the API call or response parsing.
     * @throws InterruptedException If the thread executing the API call is interrupted.
     * @throws RuntimeException     If validation checks fail or the retrieved data violates business rules.
     */
    public Map<String, Object> orderDetailsLinking(String specimenNo, String orderId, String languageId,
                                                   String orderTypeCode, String applicationVersion,
                                                   String facilityId, String sectionCode, String userId) throws IOException, InterruptedException {
        validateLanguage(languageId);
        log.info("Starting orderDetailsLinking for specimenNo: {}, orderId: {}, languageId: {}, orderTypeCode: {}, applicationVersion: {}, facilityId: {}, sectionCode: {}",
            specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode);

        String orderDetailsByEncounterURL = String.join("/",
            apiEndpoints.getOrder() + "api/order/hospitalOrdersDetails",
            facilityId,
            specimenNo,
            orderId,
            languageId,
            orderTypeCode,
            applicationVersion,
            sectionCode,
            userId);

        try {
            // Make API call and deserialize response
            log.debug("Making API call to URL: {}", orderDetailsByEncounterURL);

            Map<String, Object> orderDetailsMap = objectMapper.readValue(
                apiService.makeApiCallForGet(orderDetailsByEncounterURL).body(),
                Map.class
            );

            log.debug("API response successfully deserialized for orderId: {}", orderId);

            // Add previous specimen presence status
            Object previousSpecimenPresent = checkPreviousSpecimen(orderId, specimenNo, facilityId, sectionCode);
            orderDetailsMap.put("previousSpecimenPresent", previousSpecimenPresent);

            log.debug("Added previousSpecimenPresent status: {}", previousSpecimenPresent);

            // Parse and validate startDateTime using Streams
            Optional.ofNullable(orderDetailsMap.get("startDateTime"))
                .map(Object::toString)
                .map(startDateTime -> {
                    try {
                        log.debug("Parsing startDateTime: {}", startDateTime);
                        return OffsetDateTime.parse(startDateTime).toLocalDate();
                    } catch (DateTimeParseException e) {
                        log.error("Invalid date format for startDateTime: {}", startDateTime, e);
                        throw new RuntimeException("Invalid date format for startDateTime: " + startDateTime, e);
                    }
                })
                .filter(inputDate -> inputDate.isAfter(LocalDate.now()))
                .ifPresent(inputDate -> {
                    log.error("Start dateTime is invalid (after current date): {}", inputDate);
                    throw new BusinessException(ErrorCodes.ERROR_RL7041, ErrorCodes.ERROR_RL7041 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041,languageId));
                });

            // Validate regPossBeforeCollYn and collectionDateTime
            String regPossBeforeCollYn = Optional.ofNullable(orderDetailsMap.get("regPossBeforeCollYn"))
                .map(Object::toString)
                .orElse("N");

            log.debug("regPossBeforeCollYn: {}", regPossBeforeCollYn);

            if ("N".equals(regPossBeforeCollYn) && orderDetailsMap.get(COLLECTION_DATE_TIME) == null) {
                String errorMessage = ErrorCodes.ERROR_RL7040 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040,languageId);
                log.error("Validation failed: {}", errorMessage);
                throw new BusinessException(ErrorCodes.ERROR_RL7040, errorMessage);
            }
            return orderDetailsMap;

        } catch (IOException e) {
            log.error("IOException occurred while calling URL: {}", orderDetailsByEncounterURL, e);
            throw new RuntimeException("Failed to fetch order details " + e);
        }
    }


    /**
     * Checks if a previous specimen request exists for a given patient, specimen number, facility, and section code.
     *
     * @param patientId      the ID of the patient.
     * @param specimenNumber the unique number of the specimen.
     * @param facilityId     the ID of the facility where the request was made.
     * @param sectionCode    the code of the section associated with the specimen.
     * @return a string indicating whether a previous specimen request is present.
     */
    public String checkPreviousSpecimen(String patientId, String specimenNumber, String facilityId, String sectionCode) {
        log.info("Checking for previous specimen request for patientId: {}, specimenNumber: {}, facilityId: {}, sectionCode: {}",
            patientId, specimenNumber, facilityId, sectionCode);

        Integer previousSpecimenPresentCount;
        try {
            previousSpecimenPresentCount = rlRequestHeaderRepository.previousSpecimen(patientId, specimenNumber, facilityId, sectionCode);
            log.debug("Fetched previous specimen count: {}", previousSpecimenPresentCount);
        } catch (Exception e) {
            log.error("Error checking for previous specimen for patientId: {}, specimenNumber: {}, facilityId: {}, sectionCode: {}",
                patientId, specimenNumber, facilityId, sectionCode, e);
            throw new IllegalStateException("Error checking previous specimen", e);
        }

        String previousSpecimenPresent = "";
        if (previousSpecimenPresentCount > 0) {
            previousSpecimenPresent = "OLD REQUEST PRESENT";
        } else {
            log.info("No previous specimen request found for patientId: {}, specimenNumber: {}, facilityId: {}, sectionCode: {}",
                patientId, specimenNumber, facilityId, sectionCode);
        }

        return previousSpecimenPresent;
    }

    /**
     * Retrieves the patient's name based on the patient ID, language ID, and episode type.
     *
     * @param patientId   the ID of the patient.
     * @param languageId  the ID of the language for the patient name.
     * @param episodeType the episode type for the patient (e.g., "I", "O", "H").
     * @return the patient's name.
     */
    public String getPatientName(String patientId, String languageId, String episodeType) {
        validateLanguage(languageId);
        String patientName = null;

        try {
            log.info("Fetching patient name for patientId: {}, languageId: {}, episodeType: {}",
                patientId, languageId, episodeType);

            if(episodeType.equalsIgnoreCase(INPATIENT)){
                episodeType = "I";
            } else if (episodeType.equalsIgnoreCase(OUTPATIENT)) {
                episodeType = "O";
            }

            if (episodeType.equalsIgnoreCase("I") || episodeType.equalsIgnoreCase("O") || episodeType.equalsIgnoreCase("H")) {
                patientName = mpPatientMastRepository.findPatientName(languageId, patientId);
            } else {
                patientName = referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId);
            }

            if (patientName != null) {
                log.debug("Successfully retrieved patient name for patientId: {}", patientId);
            } else {
                log.warn("Patient name not found for patientId: {}", patientId);
            }

        } catch (Exception e) {
            log.error("Error occurred while fetching patient name for patientId: {}: {}", patientId, e.getMessage());
            throw new RuntimeException("Error retrieving patient name" + e);
        }

        return patientName;
    }

    public String findPatientName(String patientId, String languageId, String episodeType) {
        String patientName = null;

        log.info("Fetching patient name for patientId: {}, languageId: {}, episodeType: {}",
                patientId, languageId, episodeType);

        if (episodeType.equalsIgnoreCase(EpisodeType.INPATIENT.getCode()) || episodeType.equalsIgnoreCase(EpisodeType.OUTPATIENT.getCode()) || episodeType.equalsIgnoreCase(EpisodeType.REFERRAL_PATIENT.getCode())) {
            patientName = mpPatientMastRepository.findPatientName(languageId, patientId);
        } else {
            patientName = referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId);
        }
        log.debug(" retrieving patient name for patientId: {} ,{}", patientId,patientName);
        return patientName;
    }

    public Map<String, Object> getReferralPatientDetails(String patientId, String languageId) {
        validateLanguage(languageId);
        // Fetch the query result
        List<Object[]> result = referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId);

        // Validate the result
        if (result == null || result.isEmpty() || result.get(0) == null) {
            throw new BusinessException(ErrorCodes.ERROR_RL3079, ErrorCodes.ERROR_RL3079 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3079,languageId));
        }
        if (result.size() > 1) {
            log.error("Multiple referral records found for patientId: {}", patientId);
            throw new BusinessException(ErrorCodes.ERROR_RL3080, ErrorCodes.ERROR_RL3080 + "- "+ getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080,languageId));
        }
        // Extract the first Object[] from the list
        Object[] queryResult = result.get(0);

        // Map the result to a DTO or Map
        Map<String, Object> referralPatientDetails = new HashMap<>();

        referralPatientDetails.put(PATIENT_NAME, queryResult[0] != null && queryResult.length >= 0 ? queryResult[0].toString() : null);
        referralPatientDetails.put("referralNumber", queryResult[1] != null && queryResult.length >= 1  ? queryResult[1].toString() : null);
        referralPatientDetails.put("patientGender", queryResult[2] != null && queryResult.length >= 2  ? queryResult[2].toString() : null);
        referralPatientDetails.put("dateOfBirth", queryResult[3] != null  && queryResult.length >= 3 ?queryResult[3].toString() : null);
        referralPatientDetails.put("actualDOB", queryResult[3] != null && queryResult.length >= 3 ? queryResult[3] : null);
        referralPatientDetails.put("patientDOB", calculateAndDisplayAge(queryResult[3] != null && queryResult.length >= 3 ? (Date) queryResult[3] : null));

        String nationalityDesc = patientCountryAndLanguageService.getNationality(queryResult[4] != null ? queryResult[4].toString() : null, (languageId == null ? DEFAULT_LANGUAGE_ID : languageId));
        referralPatientDetails.put("patientNationality", nationalityDesc);
        referralPatientDetails.put("location", queryResult[5] != null ? queryResult[5].toString() : null);
        referralPatientDetails.put("refSourceCode", queryResult[6] != null ? queryResult[6].toString() : null);
        String referralDesc = getReferralDescriptionForAckAndVerify(queryResult[6] != null ? queryResult[6].toString() : null,(languageId == null ? DEFAULT_LANGUAGE_ID: languageId));
        referralPatientDetails.put("refSourceDescription", referralDesc);
        referralPatientDetails.put("patientRaceCode", queryResult[7] != null ? queryResult[7].toString() : null);
        referralPatientDetails.put("RegnDate", queryResult[8] != null ? queryResult[8].toString() : null);
        String raceDesc = descriptionRepository.findRaceDescription(queryResult[7] != null ? queryResult[7].toString() : null,(languageId == null ? DEFAULT_LANGUAGE_ID : languageId));
        referralPatientDetails.put("patientRaceDescription", raceDesc);

        return referralPatientDetails;
    }

    public Map<String, Object> getSourceDescriptionForAckAndVerify(String episodeType, String facilityId, String sourceCode, String languageId) {
        validateLanguage(languageId);
        String sourceDescription;
        Map<String, Object> sourceDescriptionMap = new HashMap<>();
        if (episodeType.equalsIgnoreCase("R") || episodeType.equalsIgnoreCase("H")) {
            sourceDescription = getReferralDescriptionForAckAndVerify(sourceCode, languageId);
            sourceDescriptionMap.put(SOURCE_DESCRIPTION, sourceDescription);

        } else if (episodeType.equalsIgnoreCase("I")) {
            sourceDescription = getWardForAckAndVerify(facilityId, sourceCode, languageId);
            sourceDescriptionMap.put(SOURCE_DESCRIPTION, sourceDescription);
        } else if (episodeType.equalsIgnoreCase("O")) {
            sourceDescription = getClinicDescriptionForAckAndVerify(facilityId, sourceCode, languageId);
            sourceDescriptionMap.put(SOURCE_DESCRIPTION, sourceDescription);
        } else {
            sourceDescriptionMap.put(SOURCE_DESCRIPTION, null);
        }

        return sourceDescriptionMap;
    }

    //PROCEDURE: GET_WARD
    public String getWardForAckAndVerify(String facilityId, String sourceCode, String languageId) {
        validateLanguage(languageId);
        String sourceDescription;
        sourceDescription = ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode, languageId);
        return sourceDescription;
    }

    //PROCEDURE: GET_CLINIC
    public String getClinicDescriptionForAckAndVerify(String facilityId, String sourceCode, String languageId) {
        validateLanguage(languageId);
        String sourceDescription;
        sourceDescription = opClinicLangRepository.findSourceDescription(facilityId, sourceCode, languageId);
        return sourceDescription;
    }

    //PROCEDURE: GET_REFERRAL
    public String getReferralDescriptionForAckAndVerify(String sourceCode, String languageId) {
        validateLanguage(languageId);
        String sourceDescription;
        sourceDescription = referralLanguageRepository.getSourceDescriptionForReferral(sourceCode, languageId);
        return sourceDescription;
    }

    //get_site_desc

	public Map<String, Object> getSiteDescriptionForAckAndVerify(String performSiteCode, String sectionCode,
            String facilityId, String languageId, String userId) throws IOException, InterruptedException {
        validateLanguage(languageId);
        Map<String, Object> siteDescriptionMap = new HashMap<>();
		String lStatus = null;
        String vStatus="N";
        String siteDescription;
		String locationAccessType = null;
        Object[] siteDescriptionAndStatusAll = performSiteLanguageViewRepository.getPerformSiteDescriptionForAckAndVerify(facilityId, performSiteCode, languageId);
        Object[] siteDescriptionAndStatus = null;
        if (siteDescriptionAndStatusAll != null && siteDescriptionAndStatusAll.length > 0) {
            siteDescriptionAndStatus = (Object[]) siteDescriptionAndStatusAll[0];
        }

        if (siteDescriptionAndStatus != null) {
            siteDescription = siteDescriptionAndStatus[0].toString();
            lStatus = siteDescriptionAndStatus[1].toString();
            siteDescriptionMap.put(PERFORM_SITE_DESCRIPTION, siteDescription);
            siteDescriptionMap.put(SITE_STATUS, lStatus);
            vStatus = "Z";
            siteDescriptionMap.put(V_STATUS, vStatus);

        }
        log.debug("Making API call to fetch location access type for facilityId: {}, sectionCode: {}, userId: {}",
                facilityId, sectionCode, userId);

        HttpResponse<String> orderURL = apiService.makeApiCallForGet(
                apiEndpoints.getOrder() + "api/order/getNdLocation/" + facilityId + "/" + sectionCode + "/" + userId);
		if (null != orderURL)
			locationAccessType = orderURL.body();
		if ("AS".equalsIgnoreCase(locationAccessType) || "SS".equalsIgnoreCase(locationAccessType)) {

			siteDescriptionAndStatus = performSiteLanguageViewRepository.getPerformSiteDescriptionForASAndSS(facilityId,
					languageId, userId, sectionCode, performSiteCode);

            if (siteDescriptionAndStatus != null && siteDescriptionAndStatus.length > 0) {
                Object[] siteDescriptionAndStatusNew = (Object[]) siteDescriptionAndStatus[0];

                if (siteDescriptionAndStatusNew != null && siteDescriptionAndStatusNew.length > 0) {
                    siteDescription = siteDescriptionAndStatusNew[0] != null ? siteDescriptionAndStatusNew[0].toString() : null;
                    lStatus = siteDescriptionAndStatusNew[1] != null ? siteDescriptionAndStatusNew[1].toString() : null;
                    siteDescriptionMap.put(PERFORM_SITE_DESCRIPTION, siteDescription);
                    siteDescriptionMap.put(SITE_STATUS, lStatus);

                    siteDescriptionMap.put(V_STATUS, vStatus);
                }
            }
		}
		vStatus = lStatus;
        String errorMessage = null;
        siteDescriptionMap.put(V_STATUS, vStatus == null ? "N" : vStatus);
		if ("N".equals(siteDescriptionMap.get(V_STATUS))) {
            errorMessage = ErrorCodes.ERROR_RL6028  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6028, languageId);
            throw new BusinessException(ErrorCodes.ERROR_RL6028, errorMessage);
		} else if ("S".equals(siteDescriptionMap.get(V_STATUS))) {
            errorMessage = ErrorCodes.ERROR_RL6029  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6029, languageId);
            throw new BusinessException(ErrorCodes.ERROR_RL6029, errorMessage);
        } else if ("Z".equals(siteDescriptionMap.get(V_STATUS))) {
            errorMessage = ErrorCodes.ERROR_RL6033  + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6033, languageId);
            throw new BusinessException(ErrorCodes.ERROR_RL6033, errorMessage);
		}
        return siteDescriptionMap;
    }

    public String getErrorMessageByErrorCode(String errorCode, String languageId) {
        validateLanguage(languageId);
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
     * Retrieves a filtered encounter details for a specific patient and episode in a facility.
     *
     * This method fetches a list of encounters for the specified facility and patient,
     * then filters the encounters based on the provided episode ID.
     * The method also fetches facility name and order type code from external services to
     * enrich the encounter data. Finally, it adds patient details to the response, if available.
     *
     * @param facilityId The ID of the facility where the encounter occurred.
     * @param patientId The ID of the patient.
     * @param languageId The ID of the language preference.
     * @param episodeId The ID of the episode to filter by.
     * @param pageable Pagination information for fetching encounters.
     * @param sectionCode The code of the section to retrieve order type description.
     * @return A map containing the filtered encounter details, including patient and facility information.
     */


    @SneakyThrows
    public Map<String, Object> getEncounterByEpisodeId(String facilityId, String patientId, String languageId, String episodeId, Pageable pageable, String sectionCode) {
        validateLanguage(languageId);
        Map<String, Object> encounters = getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);

        if (encounters == null || !encounters.containsKey(CONTENT) || encounters.get(CONTENT) == null) {
            log.error("No encounters found for patientId: {}, facilityId: {}. Response: {}", patientId, facilityId, encounters);
            throw new RuntimeException("No encounters found for the given patient and facility");
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> encounterList = (List<Map<String, Object>>) encounters.get(CONTENT);

        if (encounterList == null || encounterList.isEmpty()) {
            log.error("Encounter list is null or empty for patientId: {}, facilityId: {}", patientId, facilityId);
            throw new IllegalArgumentException("No encounters found for the given patient and facility");
        }

        Map<String, Object> fullEncounter = encounterList.stream()
                .filter(encounter -> episodeId.equals(String.valueOf(encounter.get(EPISODE_ID)))) // Convert episodeId to String for comparison
                .findFirst()
                .orElseThrow(() -> {
                    log.error("No encounter found with episodeId: {} in the provided encounter list", episodeId);
                    return new RuntimeException("Encounter with episodeId " + episodeId + NOT_FOUND);
                });

        Map<String, Object> filteredEncounter = new LinkedHashMap<>();
        filteredEncounter.put("episodeNo", fullEncounter.get(EPISODE_ID));
        filteredEncounter.put("episodeTypeShort", fullEncounter.get(EPISODE_TYPE));
        filteredEncounter.put(EPISODE_TYPE, fullEncounter.get("ndEpisodeType"));
        filteredEncounter.put("consultantCode", fullEncounter.get("doctorId"));
        filteredEncounter.put(CONSULTANT_NAME, fullEncounter.get(DOCTOR_NAME));
        filteredEncounter.put(SOURCE_CODE, fullEncounter.get(SOURCE_CODE));
        filteredEncounter.put(SOURCE_DESCRIPTION, fullEncounter.get(SOURCE_DESCRIPTION));
        filteredEncounter.put("tfrVisitNo", fullEncounter.get(VISIT_TFR_NUMBER));

        String sourceType = getSourceType(patientId, (Long) fullEncounter.get(EPISODE_ID), fullEncounter.get(SOURCE_CODE).toString());
        String listElementValue = switch (sourceType) {
            case "N" -> "W";
            case "R" -> "E";
            default -> sourceType;
        };

        String listDataUrlForSourceTypeDescription = String.format(
                "%sapi/order/list-item/%s/%s/%s/%s", apiEndpoints.getOrder(),
                "RL_SPEC_REG", languageId, listElementValue, "SOURCE_TYPE");

        String sourceTypeValue = apiService.makeApiCallForGet(listDataUrlForSourceTypeDescription).body();
        filteredEncounter.put(SOURCE_TYPE, sourceTypeValue);

        HttpResponse<String> facilityURL = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/facility-name/" + facilityId);
        if (facilityURL.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to fetch facility name for facilityId: {}", facilityId);
            throw new RuntimeException("Failed to fetch facility name");
        }
        String facilityDescription = facilityURL.body();
        filteredEncounter.put(ORDERING_FACILITY_NAME, facilityDescription);

        HttpResponse<String> orderURLForOrderTypeCode = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/getSectionDescriptionAndOrderTypeCode/" + sectionCode);
        if (orderURLForOrderTypeCode.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to fetch order type code for sectionCode: {}", sectionCode);
            throw new RuntimeException("Failed to fetch order type code");
        }
        Map<String, Object> orderTypeCodeMap = objectMapper.readValue(orderURLForOrderTypeCode.body(), new TypeReference<Map<String, Object>>() {});
        filteredEncounter.put(ORDER_TYPE_CODE, orderTypeCodeMap.get(ORDER_TYPE_CODE));

        Map<String, Object> patientDetails = fetchInOutPatientDetails(patientId, languageId);
        if (!patientDetails.isEmpty()) {
            filteredEncounter.putAll(patientDetails);
        }
        return filteredEncounter;
    }

    public String getSourceType(String patientId, Long episodeId, String sourceCode) {
        String sourceType = ipNursingUnitLangRepository.getSourceType(patientId, episodeId, sourceCode);
        return sourceType != null ? sourceType : "";
    }

    /**
     * Processes the result block for patient-related details.
     * PROCEDURE NAME : EXECUTE QUERY FOR RLLKPADT BLOCK AND SOME PART OF EXECUTE QUERY FOR RLLKPADT BLOCK
     * This method fetches and processes various patient-related information including
     * episode type, blood group, referral patient details, in/out patient details, and
     * facility details. It makes API calls to retrieve necessary information based on
     * the provided parameters and constructs a response map with all the relevant data.
     *
     * @param specimenNo The specimen number associated with the patient.
     * @param facilityId The identifier for the facility where the patient is being treated.
     * @param languageId The language identifier for the response.
     * @param defaultFacilityId The default facility identifier for fetching additional details.
     * @return A map containing the processed data, including patient details, episode information,
     *         blood group, facility details, and more.
     *
     * @throws Exception If any error occurs during the API call or data fetching.
     */

    @SneakyThrows
    public Map<String, Object> processResultBlock(String specimenNo, String facilityId, String languageId, String defaultFacilityId, String userId, String sectionCode) {
        validateLanguage(languageId);
        if (specimenNo == null) {
            log.error("Specimen Number cannot be null or empty");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Specimen number cannot be null or empty");
        }
        if (facilityId == null) {
            log.error("Facility Id cannot be null or empty");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Facility ID cannot be null or empty");
        }
        if (languageId == null) {
            log.error("Language Id cannot be null or empty");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Language Id cannot be null or empty");
        }
        if (defaultFacilityId == null) {
            log.error("Default Facility Id cannot be null or empty");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Default Facility Id number cannot be null or empty");
        }
        Map<String, Object> response = new HashMap<>();
        Optional<RequestHeader> requestHeader = rlRequestHeaderRepository.findByPersonId(specimenNo,facilityId);
        String patientId = requestHeader.get().getPatientId();
        String episodeType = requestHeader.get().getEpisodeType();

        if(episodeType.equalsIgnoreCase(Variables.VAR_E)){
            episodeType  = EpisodeType.EXTERNAL_PATIENT.getCode();
        } else if (episodeType.equalsIgnoreCase(Variables.VAR_R)) {
            episodeType = EpisodeType.REFERRAL_PATIENT.getCode();
        }

        EpisodeType episodeTypeEnum = EpisodeType.fromCode(episodeType);
        switch (episodeTypeEnum) {
            case INPATIENT:
                episodeTypeEnum =EpisodeType.INPATIENT;
                break;
            case OUTPATIENT:
                episodeTypeEnum = EpisodeType.OUTPATIENT;
                break;
            case EXTERNAL_PATIENT:
                episodeTypeEnum = EpisodeType.EXTERNAL_PATIENT;
                break;
            case REFERRAL_PATIENT:
                episodeTypeEnum = EpisodeType.REFERRAL_PATIENT;
                break;
            default:
                throw new IllegalArgumentException("Unknown EpisodeType code: " + episodeType);
        }
        String listDataUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "list-item", "RL_SPEC_REG", languageId, episodeType, "EPISODE_TYPE")
                .toUriString();
        log.debug("Making API call to: {}", listDataUrl);
        HttpResponse<String> episodeTypeDescResponse = apiService.makeApiCallForGet(listDataUrl);
        log.debug("API Response Status: {}, Body: {}", episodeTypeDescResponse.statusCode(), episodeTypeDescResponse.body());

        if(requestHeader.isPresent()) {
            Long episodeNumber = requestHeader.get().getEpisodeNo();
            Long tfrVisitNo = requestHeader.get().getTfrVisitNo();
            if (List.of(EpisodeType.INPATIENT, EpisodeType.OUTPATIENT, EpisodeType.REFERRAL_PATIENT).contains(episodeTypeEnum)) {
                response.putAll(fetchInOutPatientDetails(patientId, languageId));
             } else if (EpisodeType.EXTERNAL_PATIENT.equals(episodeTypeEnum)) {
                response.put(PATIENT_ID, patientId);
                response.putAll(getReferralPatientDetails(patientId, languageId));
             }

            boolean chartFlag = patientChartAccess(facilityId, userId, sectionCode);

            response.putAll(getBloodGroup(patientId,languageId));
            response.put(EPISODE_TYPE, episodeTypeDescResponse.body());

            Date date = (Date) response.get("actualDOB");
            if(date!=null){
            OffsetDateTime offsetDateTime = date.toInstant().atOffset(ZoneId.systemDefault().getRules().getOffset(date.toInstant()));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateTimeFormat.dateTimeFormat);
            String formattedDate = offsetDateTime.format(formatter);
            response.put("actualDOB", formattedDate);
            }
            else{
                throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"actualDOB not found in response");
            }
            date = requestHeader.get().getSpecRegdDateTime();
            if(date!=null) {
                SimpleDateFormat formatter1 = new SimpleDateFormat(DateTimeFormat.dateTimeFormat);
                String formattedDate1 = formatter1.format(date);
                response.put("specRegDate", formattedDate1);
            }
            else{
                throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"specRegDate not found in response");
            }

            response.put(EPISODE_NUMBER, requestHeader.get().getEpisodeNo());
            response.put(SOURCE_TYPE, getSourceDescBySourceType(requestHeader.get().getSourceType() != null ? requestHeader.get().getSourceType() : null));
            response.put(SOURCE_CODE, requestHeader.get().getSourceCode());
            response.put(SOURCE_DESCRIPTION, getSourceDescription(episodeType, facilityId,requestHeader.get().getSourceCode(), languageId));
            response.put(VISIT_TFR_NUMBER, tfrVisitNo);
            response.put(CONSULTANT_CODE, requestHeader.get().getConsultantCode());
            if (requestHeader != null && requestHeader.isPresent() && requestHeader.get().getEncounterId() != null) {
                String encounterId = requestHeader.get().getEncounterId().toString();
                response.put("encounterId", encounterId);
                String encounterTypeByEncounterId = limitedEncounterViewRepository.findEncounterTypeByEncounterId(encounterId);
                response.put("encounterType", "I".equals(encounterTypeByEncounterId) ? INPATIENT : OUTPATIENT);
            } else {
                response.put("encounterId", null);
                response.put("encounterType", null);
            }
            String consultantName=consultantLangViewRepository.fetchPhysicianName(requestHeader.get().getConsultantCode(),languageId);
            if(consultantName!=null){
                response.put(CONSULTANT_NAME,consultantName);
            }

            response.put("enableDisablePatientChart", chartFlag);
            Map<String, Object> ipOpDetails = getIpOpDetails(patientId, episodeNumber,  episodeType, tfrVisitNo,  facilityId,  defaultFacilityId, languageId);
            response.putAll(ipOpDetails);

            String facilityURL = UriComponentsBuilder.fromUriString(apiEndpoints.getFacility())
                    .pathSegment("api", "facility", "facility-name", facilityId)
                    .toUriString();
            log.debug("Making API call to: {}", facilityURL);
            HttpResponse<String> facilityDescription = apiService.makeApiCallForGet(facilityURL);
            log.debug("API Response Status: {}, Body: {}", facilityDescription.statusCode(), facilityDescription.body());
            response.put(ORDERING_FACILITY_NAME, facilityDescription.body());
        }
        return response;
    }

    /**
     * Retrieves the source description label for a given source type value
     * from the SM_LIST_ITEM table via the repository.
     * This method returns the corresponding LIST_ELMT_LABEL for the provided
     * sourceType where ITEM is hardcoded as 'SOURCE_TYPE' and FUNCTION_ID
     * is 'RL_RESULT_ENT_SPEC'.
     *
     * @param sourceType the source type code (LIST_ELMT_VALUE) to look up
     * @return the descriptive label (LIST_ELMT_LABEL) if found, or null if input is null
     */
    private String getSourceDescBySourceType(String sourceType){
        if(sourceType == null){
            log.debug("Source type is null; cannot retrieve label.");
            return null;
        }
        log.info("Fetching source label for sourceType: {}", sourceType);
        String label = rlRequestHeaderRepository.findLabelByValueAndItemAndFunctionId(sourceType);
        if (label == null) {
            log.warn("No label found for sourceType: {}", sourceType);
        } else {
            log.debug("Found label: '{}' for sourceType: {}", label, sourceType);
        }
        return label;
    }

    /**
     * Retrieves inpatient or outpatient details for a patient.
     * PROCEDURE NAME : get_ip_op_dtl
     *
     * This method fetches patient details based on the episode type. If the episode type is "I" (Inpatient),
     * it retrieves details like room number, bed number, and physician information for the inpatient episode.
     * If the episode type is not "I" (Outpatient), it fetches the physician details for the outpatient episode.
     * The data is fetched from the repository and returned in a map.
     *
     * @param patientId The unique identifier for the patient.
     * @param episodeNo The episode number associated with the patient's treatment.
     * @param episodeType The type of episode (e.g., "I" for inpatient or "O" for outpatient).
     * @param visitTrf The transfer visit number, used when the episode type is outpatient.
     * @param facilityId The identifier for the facility where the patient is being treated.
     * @param defaultFacilityId The default facility identifier.
     * @param languageId The language identifier for the response.
     * @return A map containing inpatient or outpatient details, including physician information,
     *         room/bed details (for inpatient), and physician name.
     *
     * @throws RuntimeException If inpatient details are not found when the episode type is "I".
     */

    public Map<String, Object> getIpOpDetails(String patientId, Long episodeNo, String episodeType, Long visitTrf, String facilityId, String defaultFacilityId,String languageId) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();

        if (EpisodeType.INPATIENT.getCode().equals(episodeType))
        {
            Optional<IpEpisode> details = ipEpisodeRepository.findIpDetails(facilityId, defaultFacilityId, patientId, episodeNo);
            if (details.isPresent()) {
                response.put(ROOM_NUMBER, details.get().getCurRoomNum());
                response.put(BED_NUMBER, details.get().getCurBedNum());
                response.put(PHYSICIAN_ID, details.get().getCurPhysicianId());
                response.put(PHYSICIAN_NAME,getPhysicianName(episodeType, facilityId, details.get().getCurPhysicianId(),  languageId));

            }
        } else {
            String physicianId = ipEpisodeRepository.findOpPhysician(facilityId, defaultFacilityId, patientId, episodeNo, visitTrf);
            response.put(PHYSICIAN_ID, physicianId);
            response.put(PHYSICIAN_NAME, getPhysicianName(episodeType, facilityId, physicianId,  languageId));
        }

        return response;
    }

    public Map<String, Object> getAllPatientDetails(String patientId, String languageId, String episodeType) {
        validateLanguage(languageId);
        Map<String, Object> response = new HashMap<>();
        if (List.of(EpisodeType.OUTPATIENT.getCode(), EpisodeType.INPATIENT.getCode(), EpisodeType.REFERRAL_PATIENT.getCode()).contains(episodeType)) {
            response.putAll(fetchInOutPatientDetails(patientId, languageId));
        } else if (EpisodeType.EXTERNAL_PATIENT.getCode().equals(episodeType)) {
            response.put(PATIENT_ID, patientId);
            response.putAll(getReferralPatientDetails(patientId, languageId));
        }
        return response;
    }

    /**
     * Retrieves the blood group details for a patient.
     * PROCEDURE NAME : EXECUTE QUERY FOR BLDGRP BLOCK
     *
     * This method fetches the blood group information, including the blood group, rhesus code,
     * and phenotype details for the specified patient. It retrieves this data from the repository
     * and returns it in a map. If no blood group information is found for the patient, the
     * map will contain null values for the relevant fields.
     *
     * @param patientId The unique identifier for the patient.
     * @param languageId The language identifier for the phenotype description.
     * @return A map containing the patient's blood group details, including the blood group,
     *         rhesus code, phenotype code, and phenotype description. If no data is found,
     *         the map will contain null values for these fields.
     */

    public Map<String, Object> getBloodGroup(String patientId,String languageId){
        validateLanguage(languageId);
        Optional<BtPatientBlgrpRhAnt> bloodGroupByPersonId = patientBlgrpRhAntRepository.findBloodGroupByPersonId(patientId);
        Map<String, Object> response = new HashMap<>();

        if(bloodGroupByPersonId.isPresent()){
            response.put("bloodGroup", bloodGroupByPersonId.get().getBloodGroup());
            response.put("rhesusCode", bloodGroupByPersonId.get().getRhesusCode());
            response.put("rhPhenoTypeCode", bloodGroupByPersonId.get().getRhPhenoTypeCode());
            response.put("rhPhenoTypeCodeDescription", getPhenotypeDescription(bloodGroupByPersonId.get().getRhPhenoTypeCode(),languageId));
        } else {
            response.put("bloodGroup", null);
            response.put("rhesusCode", null);
            response.put("rhPhenoTypeCode", null);
            response.put("rhPhenoTypeCodeDescription", null);
        }
        return response;
    }

    /**
     * Retrieves the phenotype description based on the provided phenotype code.
     * PROCEDURE NAME : POST_QUERY FOR BLDGRP BLOCK
     *
     * This method fetches the phenotype description using the provided `rhPhenoTypeCode`
     * and `languageId`. It first checks if the phenotype code is not null, then it fetches
     * the section code from the repository and uses it to look up the phenotype description
     * in the repository. If no description is found, it returns null.
     *
     * @param rhPhenoTypeCode The code representing the phenotype.
     * @param languageId The language identifier for the description.
     * @return The description of the phenotype if found, or null if not found or if input parameters are invalid.
     */

    public String getPhenotypeDescription(String rhPhenoTypeCode, String languageId) {
        validateLanguage(languageId);
        String rhPhenoTypeCodeDescription = null;
            if (rhPhenoTypeCode != null) {
                String sectionCode = rlParamRepository.findSectionCode();
                if (sectionCode != null) {
                    rhPhenoTypeCodeDescription = rlParamRepository.findPhenotypeDescription(rhPhenoTypeCode, sectionCode, languageId);
                    return rhPhenoTypeCodeDescription;
                }
            }
        return rhPhenoTypeCodeDescription;
    }

    public String getTotalDaysFromDOB(String patientId) {
        String formattedAge = null;
        String dob = null;

        // Attempt to find patient details by patientId from the main repository
        Optional<Patient> patientDetailsForIO = patientRepository.findByPatientId(patientId);

        // If the patient is found in the primary repository
        if (patientDetailsForIO.isPresent()) {
            dob = patientDetailsForIO.get().getDateOfBirth().toString();
        } else {
            // If not found, try fetching from the referral repository
            Optional<String> patientDetails = referralPatientRepository.getDateOfBirth(patientId);
            if (patientDetails.isPresent()) {
                dob = patientDetails.get();
            }
        }

        // If DOB is found, calculate the formatted age
        if (dob != null) {
            // Define the expected date format
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DOB_FORMAT);

            // Parse the DOB to LocalDateTime first to handle the time part
            LocalDateTime dateTimeOfBirth = LocalDateTime.parse(dob, formatter);

            // Convert to LocalDate by extracting just the date part
            LocalDate dateOfBirth = dateTimeOfBirth.toLocalDate();

            // Get the current date
            LocalDate currentDate = LocalDate.now();

            // Calculate the period between DOB and current date
            Period period = Period.between(dateOfBirth, currentDate);

            // Format the result as "42Y 1M 5D"
            formattedAge = String.format("%dY %dM %dD", period.getYears(), period.getMonths(), period.getDays());
        } else {
            // If DOB is not found, throw an exception with a message
            throw new BusinessException(HttpStatus.NOT_FOUND.value() + "",
                    PATIENT_ID_NOT_FOUND_MESSAGE + patientId + DOB_NOT_FOUND);
        }

        return formattedAge;
    }

    /**
     * Retrieves the clinical comment descriptions for a specific patient and specimen.
     *
     * This method queries the `RequestHeader` repository to fetch the clinical comment descriptions
     * associated with the provided `patientId` and `specimenNo`. If the `RequestHeader` is found,
     * it adds the comments to the response map; otherwise, it returns null for each comment description.
     *
     * @param specimenNo The specimen number associated with the request.
     * @return A map containing the clinical comment descriptions. The map will have the keys:
     *         - "commentDesc1" for the first clinical comment description,
     *         - "commentDesc2" for the second clinical comment description,
     *         - "commentDesc3" for the third clinical comment description.
     *         If no request header is found, all values will be null.
     */

    public Map<String, Object> getClinicalCommentsDescription (String specimenNo,String facilityId) {
        Map<String, Object> response = new HashMap<>();
        Optional<RequestHeader> requestHeader = rlRequestHeaderRepository.findByPersonId(specimenNo, facilityId);
        if(requestHeader.isPresent()) {
            response.put("commentDesc1", requestHeader.get().getRequestCommentDesc1());
            response.put("commentDesc2", requestHeader.get().getRequestCommentDesc2());
            response.put("commentDesc3", requestHeader.get().getRequestCommentDesc3());
        } else {
            response.put("commentDesc1", null);
            response.put("commentDesc2", null);
            response.put("commentDesc3", null);
        }
        return response;
    }

    public Map<String, Object> getTotalDaysFromDob(String patientId) {
        Map<String, Object> patientDetails = new HashMap<>();
        // Attempt to find patient details by patientId from the repository
        Optional<Patient> optionalPatient = patientRepository.findByPatientId(patientId);
        String dobString;
        String  sex;

        Optional<Map<String, Object>> referralPatientMaster = referralPatientRepository.findReferralByPatientId(patientId);

        if (optionalPatient.isPresent()) {

            Patient patient = optionalPatient.get();
            dobString = (patient.getDateOfBirth() != null) ? patient.getDateOfBirth().toString() : null;
            sex = patient.getSex();

        } else if (referralPatientMaster.isPresent()) {
            Map<String, Object> referralPatientMasterData = referralPatientMaster.get();
            dobString = referralPatientMasterData.get("dob") != null ? referralPatientMasterData.get("dob").toString() : null;
            sex = referralPatientMasterData.get("sex") != null ? referralPatientMasterData.get("sex").toString() : null;

        } else {
            throw new BusinessException(HttpStatus.NOT_FOUND.value() + "",
                    PATIENT_ID_NOT_FOUND_MESSAGE + patientId + DOB_NOT_FOUND);
        }

        // Define possible date formats
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DOB_FORMAT);

        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDateTime.parse(dobString, formatter).toLocalDate();
        } catch (DateTimeParseException e) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.value() + "",
                "Invalid date format for patient DOB: " + dobString);
        }

        // Calculate the total days between DOB and current date
        long totalDays = ChronoUnit.DAYS.between(dateOfBirth, LocalDate.now());

        // Store results in map
        patientDetails.put("dateOfBirth", totalDays);
        patientDetails.put("sex", sex != null ? sex : UNKNOWN);

        return patientDetails;
    }

    @Override
    public String getBtSectionCode(){
        return rlParamRepository.getBtSectionCode();
    }

    //GET_BLOOD_RHESUS_ANTIBODY
    @Override
    public BloodTestDTO getBloodRhesusAntibody(){
        BloodTestDTO allBloodTestParams = rlParamRepository.findAllBloodTestParams();
        if(allBloodTestParams == null){
            return new BloodTestDTO();
        }
        return allBloodTestParams;
    }

    /**
     * Retrieves the patient chart information including a constructed URL and a flag indicating access permission.
     *
     * <p>This method checks the episode type to ensure it's valid for processing (either "I" for inpatient or "O" for outpatient).
     * Then it fetches required configuration details from the database such as application server URL and user credentials.
     * Using these, it constructs a patient history URL and checks whether the patient chart should be enabled or disabled
     * based on the user and section code.</p>
     *
     * @param patientId     The unique identifier of the patient.
     * @param respId        The responsibility ID of the user requesting the chart.
     * @param facilityId    The facility ID where the request is being made.
     * @param encounterId   The encounter ID related to the patient's visit.
     * @param episodeType   The episode type (I = Inpatient, O = Outpatient).
     * @param loginUser     The login username of the person requesting the chart.
     * @param wsNo          The workstation number (not currently used in this method).
     * @param specimenNo    The specimen number associated with the patient.
     * @param langId        The language ID for localization of content.
     * @param sectionCode   The section code used to determine access permissions.
     * @return A map containing:
     *         <ul>
     *             <li><b>URL</b>: The constructed URL for accessing patient history</li>
     *             <li><b>enableDisablePatientChart</b>: Boolean flag indicating if the patient chart is accessible</li>
     *         </ul>
     * @throws BusinessException if the facility or user is not found or any unexpected error occurs.
     */
    @Override
    public Map<String, Object> getPatientChart(String patientId, String respId, String facilityId, String encounterId,
                                  String episodeType, String loginUser, String wsNo, String specimenNo, String langId, String sectionCode) {

        Map<String, Object> patientChartMap = new HashMap<>();
    	 String finalUrl ="";
        try {
            String appServerURL;
            String patHistFuncURL;
            String applUserPassword;

            if ("I".equals(episodeType) || "O".equals(episodeType)) {
                Optional<CaExtIntParam> caObj = caExtIntParamRepository.findByFacilityId(facilityId);
                if (!caObj.isPresent()) {
                    throw new BusinessException(HttpStatus.NOT_FOUND.value() + "",
                            "FacilityId " + facilityId + NOT_FOUND);
                }
                appServerURL = caObj.get().getAppServerUrl();
                patHistFuncURL = caObj.get().getPatHistFuncUrl();

                Optional<SmApplUser> smAppObj = smApplUserRepository.findByApplUserId(loginUser);
                if (!smAppObj.isPresent()) {
                    throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "User " + loginUser + NOT_FOUND);
                }
                applUserPassword = smAppObj.get().getApplUserPassword();

                // Construct URL using UriComponentsBuilder
                 finalUrl = UriComponentsBuilder.fromUriString(appServerURL + patHistFuncURL)
                        .queryParam("p_login_user", loginUser)
                        .queryParam("p_user_password", applUserPassword)
                        .queryParam("p_resp_id", respId)
                        .queryParam("p_patient_id", patientId)
                        .queryParam("p_facility_id", facilityId)
                        .queryParam("p_encounter_id", encounterId)
                        .queryParam("mode", "V")
                        .queryParam("accession_type", "RL")
                        .queryParam("accession_number", specimenNo)
                        .queryParam("locale", langId)
                        .toUriString();
                 patientChartMap.put("URL", finalUrl);
                 boolean chartFlag = patientChartAccess(facilityId, loginUser, sectionCode);
                 patientChartMap.put("enableDisablePatientChart", chartFlag);
            }
        } catch (Exception e) {
            log.error("An error occurred while fetching patient chart for patientId: {}, error: {}", patientId,
                    e.getMessage(), e);
            throw new BusinessException(HttpStatus.NOT_FOUND.value() + "","Error fetching patient chart");
        }

        return patientChartMap;
    }

    /**
     * Retrieves the patient chart access flag for a user based on the section code, facility ID, and user ID.
     * <p>
     * If no flag is found, it defaults to {@code Variables.VAR_N}.
     *
     * @param facilityId  the ID of the facility
     * @param userId      the ID of the user
     * @param sectionCode the section code representing a chart section
     * @return a string flag indicating patient chart access ("Y", "N", etc.)
     * @throws DataAccessException if there is an error accessing the data source
     */

    private String rlPatientChartAccess(String facilityId, String userId, String sectionCode) throws DataAccessException {

        String patientChart = userDeptSiteRepository.getPatientChartFlag(sectionCode, facilityId, userId);

        if (patientChart == null) {
            log.warn("No patient chart flag found for userId: {}, facilityId: {}, sectionCode: {}. Defaulting to '{}'.",
                    userId, facilityId, sectionCode, Variables.VAR_N);
            patientChart = Variables.VAR_N;
        } else {
            log.debug("Retrieved patient chart flag: '{}' for userId: {}, facilityId: {}, sectionCode: {}",
                    patientChart, userId, facilityId, sectionCode);
        }

        return patientChart;
    }

    /**
     * Determines whether the patient chart section should be enabled or disabled for a specific user
     * based on their access rights retrieved from the database.
     *
     * @param facilityId  the ID of the facility
     * @param userId      the ID of the user
     * @param sectionCode the code identifying the patient chart section
     * @return {@code true} if access is allowed; {@code false} otherwise
     */
    boolean patientChartAccess(String facilityId, String userId, String sectionCode) throws DataAccessException{
        String patChartKey = rlPatientChartAccess(facilityId, userId, sectionCode);
        boolean enableDisablePatientChart = Variables.VAR_Y.equalsIgnoreCase(patChartKey);
        log.info("Access flag: '{}'. Patient chart access is {}", patChartKey, enableDisablePatientChart ? "ENABLED" : "DISABLED");
        return enableDisablePatientChart;
    }


    @Override
    public String getTotalDaysOfFromDOB(String patientId)  throws  IOException,InterruptedException{
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DOB_FORMAT);
        LocalDate currentDate = LocalDate.now();

        String dob = Stream.of(
                        patientRepository.findByPatientId(patientId).map(Patient::getDateOfBirth).map(Object::toString),
                        referralPatientRepository.getDateOfBirth(patientId)
                )
                .filter(Optional::isPresent)
                .map(Optional::get)
                .findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND.value() + "",
                        PATIENT_ID_NOT_FOUND_MESSAGE + patientId + DOB_NOT_FOUND));

        return String.valueOf(ChronoUnit.DAYS.between(LocalDate.parse(dob, formatter), currentDate));

    }

    public String getAppPrintBrowser(String wsNo) {
        String procedureCall = "{ call APPPRINT.get_browser(?,?,?) }";
        try {
            return jdbcTemplate.execute(connection -> {
                CallableStatement callableStatement = connection.prepareCall(procedureCall);
                // Set IN parameters
                callableStatement.setString(1, wsNo);

                // Register OUT parameters
                callableStatement.registerOutParameter(2, Types.VARCHAR);
                callableStatement.registerOutParameter(3, Types.VARCHAR);

                return callableStatement;
            }, (CallableStatement callableStatement) -> {
                try {
                    callableStatement.execute();
                    // Handle OUT parameters
                    String browser = callableStatement.getString(2);
                    String errorMsg = callableStatement.getString(3);

                    // Check for errors
                    if (errorMsg != null && !errorMsg.isEmpty()) {
                        throw new BusinessException("Error: " , errorMsg);
                    }

                    return browser;
                } catch (SQLException e) {
                    throw new BusinessException("SQL Exception: " , e.getMessage());
                }
            });
        } catch (Exception e) {
            throw new BusinessException("Database operation failed: " , e.getMessage());
        }
    }


    //GET_CONSULT_DESC
    @Override
    public Map<String, String> getConsultantDescription(String vConsultCode, String vSourceCode, String episodeType, String facilityId, String languageId) {
        validateLanguage(languageId);

        Map<String, String> getConsultDescMap = new HashMap<>();
        if (vConsultCode == null || "null".equalsIgnoreCase(vConsultCode)) {
            getConsultDescMap.put("vShortName", null);
            getConsultDescMap.put("vStat", null);
            log.debug("Consultant Code is null, returning vShortName and vStat as null.");
            return getConsultDescMap;
        }
        String physicianRequired = getPhysicianRequired(null, facilityId, vSourceCode);
        String ndHmcYn = getndHmcYNData();
        ShortNameAndStatusDTO consultDescription = null;
        Map<String, Object> consultQuery = new HashMap<>();
        if (shouldFetchConsultDescription(episodeType, physicianRequired)) {
            consultQuery = consultantLangViewRepository.findConsultantShortNameAndStatus(vConsultCode, languageId,
                    facilityId, facilityId);
            if (consultQuery != null) {
                consultDescription = new ShortNameAndStatusDTO(
                        (String) consultQuery.get(SHORT_NAME),
                        (String) consultQuery.get(STATUS));
            }
        } else if (shouldFetchFromConsultantLangView(episodeType, ndHmcYn)) {
            if (Variables.VAR_Y.equals(ndHmcYn)) {
                consultDescription = consultantLangViewRepository.fetchConsultDescription(vConsultCode, languageId);
            } else {
                consultQuery = consultantLangViewRepository.findConsultantHisShortNameAndStatus(vConsultCode,
                        languageId, vSourceCode, episodeType, facilityId, facilityId);
                consultDescription = createShortNameAndStatusFromQuery(consultQuery);
            }

        } else if (shouldFetchFromShortNameAndStatus(episodeType, physicianRequired)) {
            consultQuery = consultantLangViewRepository.findConsultantShortNameAndStatus(vConsultCode, languageId,
                    facilityId, facilityId);
            consultDescription = createShortNameAndStatusFromQuery(consultQuery);
        }

        validateConsultDescription(consultDescription, languageId);

        getConsultDescMap.put("vShortName", consultDescription != null ? consultDescription.getShortName() : null);
        getConsultDescMap.put("vStat", consultDescription != null ? consultDescription.getStatus() : null);

        return getConsultDescMap;
    }

    /**
     * Determines if fetchConsultDescriptionByFacilityIdAndLanguageId should be used.
     */
    boolean shouldFetchConsultDescription(String episodeType, String physicianRequired) {
        return (Variables.VAR_I.equals(episodeType) || (Variables.VAR_O.equals(episodeType)
            && Variables.VAR_N.equals(physicianRequired)));
    }

    /**
     * Determines if fetchConsultDescription from consultantLangViewRepository should be used.
     */
    boolean shouldFetchFromConsultantLangView(String episodeType, String ndHmcYn) {
        return (Variables.VAR_R.equals(episodeType) || Variables.VAR_H.equals(episodeType));
    }

    /**
     * Determines if findConsultantShortNameAndStatus should be used.
     */
    boolean shouldFetchFromShortNameAndStatus(String episodeType, String physicianRequired) {
		return (Variables.VAR_O.equals(episodeType) && Variables.VAR_Y.equals(physicianRequired));
	}

    /**
     * Validates the fetched consult description and throws an exception if invalid.
     */
    void validateConsultDescription(ShortNameAndStatusDTO consultDescription,
        String languageId) {
        if (consultDescription == null || (consultDescription.getShortName() == null
            && consultDescription.getStatus() == null)) {
            String errorMessage =
                ErrorCodes.ERROR_RL3117 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3117,
                    languageId);
            log.error(Variables.LOG_ERROR_FORMAT, Variables.VAR_ERROR_CODE, ErrorCodes.ERROR_RL3117,
                Variables.VAR_ERROR_MESSAGE, errorMessage);
            throw new InvalidCodeException(String.valueOf(HttpStatus.NOT_FOUND.value()),
                errorMessage);
        }
    }

    public String getPhysicianRequired(String orderedFacilityId, String parameterFacilityId, String sourceCode) {
        String physicianRequired = null;
        log.debug("Entering getPhysicianRequired method with parameters: orderedFacilityId={}, parameterFacilityId={}, sourceCode={}",
                orderedFacilityId, parameterFacilityId, sourceCode);
        physicianRequired = opClinicRepository.findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode);
        if (physicianRequired == null) {
            log.warn("PhysicianRequired value is null for orderedFacilityId: {}, parameterFacilityId: {}, sourceCode: {}",
                    orderedFacilityId, parameterFacilityId, sourceCode);
            physicianRequired = "N";  // Default to "N" if no value is found
        } else {
            log.debug("Successfully retrieved PhysicianRequired value: {}", physicianRequired);
        }
        return physicianRequired;
    }

    public String getndHmcYNData() {
        String ndHmcYN = null;
        log.debug("Entering getndHmcYNData method to retrieve ndHmcYn value");
        ndHmcYN = rlParamRepository.findRlParamDetails();
        if (ndHmcYN == null) {
            log.warn("ndHmcYn value is null, defaulting to 'N'");
            ndHmcYN = "N";  // Set a default value if no value is found
        } else {
            log.debug("Successfully retrieved ndHmcYn value: {}", ndHmcYN);
        }
        return ndHmcYN;
    }

    Map<String, Object> preparePaginatedResponse(long totalRecords, long currentPage,
        long totalPages, long pagesize,
        List<Map<String, Object>> content) {        // Prepare the paginated response
        Map<String, Object> response = new HashMap<>();
        response.put("totalRecords", totalRecords);
        response.put("currentPage", currentPage);
        response.put("totalPages", totalPages);
        response.put("pageSize", pagesize);
        response.put(CONTENT, content);
        return response;
    }

    /**
     * Validates that the language ID is not null or empty.
     *
     * @param languageId the language identifier to validate
     * @throws IllegalArgumentException if the language ID is null or empty
     */
    private void validateLanguage(String languageId) {
        if (languageId == null || languageId.isEmpty() || languageId.isBlank()) {
            log.error("Language ID validation failed: {}", LANGUAGE_ID_NULL_ERROR);
            throw new IllegalArgumentException(LANGUAGE_ID_NULL_ERROR);
        }
    }

    /* PROCEDURE NAME : BL_INTERFACE_CHECK_INSTALL */
    public Map<String, Object> interfaceCheckInstall(String facilityId) {
        Map<String, Object> headerDet = new HashMap<>();
        String pBlInstalled = "N";
        String pBlInterfaced = "N";
        String pErrorFlag = "N";
        String pErrCode = null;
        String pErrorMesg = null;

        try {
            // Check if Billing Module is installed
            String pOperationModules = operationalModulesRepository.getOperationalModulesProcedure(
                facilityId);
            if (pOperationModules != null && pOperationModules.contains("BL|")) {
                pBlInstalled = "Y";
            }

            // If BL is installed, check if it's interfaced
            if ("Y".equals(pBlInstalled)) {
                try {
                    pBlInterfaced = rLParamRepository.findBlInterfaced(facilityId, facilityId);
                } catch (Exception e) {
                    pBlInterfaced = "N";
                    pErrorFlag = "Y";
                    pErrorMesg = e.getMessage();
                }
            }

            // Set the return values
            headerDet.put("BL_INSTALLED", pBlInstalled);
            headerDet.put("BL_INTERFACED", pBlInterfaced);
            headerDet.put("ERROR_FLAG", pErrorFlag);
            headerDet.put("ERR_CODE", pErrCode);
            headerDet.put("ERROR_MESG", pErrorMesg);

            // If both installed and interfaced, get BL version
            if ("Y".equals(pBlInstalled) && "Y".equals(pBlInterfaced)) {
                try {
                    // Using SELECT to call the function since it's a function, not a procedure
                    String blVersion = jdbcTemplate.queryForObject(
                        "SELECT IBAEHIS.BL_PROC_FOR_GEN_INFO.GET_BL_VERSION FROM DUAL",
                        String.class
                    );
                    headerDet.put("BL_VERSION", blVersion);
                } catch (Exception e) {
                    log.error("Error retrieving BL version", e);
                    pErrorFlag = "Y";
                    pErrorMesg = "Error retrieving BL version: " + e.getMessage();
                    headerDet.put("ERROR_FLAG", pErrorFlag);
                    headerDet.put("ERROR_MESG", pErrorMesg);
                }
            }

        } catch (Exception e) {
            pErrorFlag = "Y";
            pErrorMesg = e.getMessage();
            headerDet.put("ERROR_FLAG", pErrorFlag);
            headerDet.put("ERROR_MESG", pErrorMesg);
        }
        return headerDet;
    }

    /* WHEN VALIDATE ITEM - Patient Id */
    public Map<String, Object> whenValidateItemPatientId(String patientId, String languageId,
        String facilityId) {

    	Map<String, Object> errorMap = new HashMap<>();
        String pBlInstalled = null;
        String pBlInterfaced = null;
        Map<String, Object> interfaceCheckInsMap = interfaceCheckInstall(facilityId);
        pBlInstalled =
            interfaceCheckInsMap != null ? (String) interfaceCheckInsMap.get("BL_INSTALLED") : null;
        pBlInterfaced =
            interfaceCheckInsMap != null ? (String) interfaceCheckInsMap.get("BL_INTERFACED")
                : null;

        // Equivalent of NVL in SQL (handle null values)
        String isInstalled = pBlInstalled != null ? pBlInstalled : "N";
        String isInterfaced = pBlInterfaced != null ? pBlInterfaced : "N";
        Map<String, Object> returnMap = new HashMap<>();
        if ("Y".equals(isInstalled) && "Y".equals(isInterfaced)) {
            Map<String, Object> referralDet = checkLinkedPatientYn(patientId);
            String sourceCode =
                referralDet != null ? (String) referralDet.get("vSourceCode") : null;
            String foundYn = referralDet != null ? (String) referralDet.get("foundYn") : "N";
            if ("Y".equals(foundYn)) {
                String errorMessage = ErrorCodes.ERROR_RL7074 + "- "
                    + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7074, languageId);
                errorMap.put(ALERT, true);
                errorMap.put(MESSAGE, errorMessage);
                errorMap.put("pBlInstalled", pBlInstalled);
                errorMap.put("pBlInterfaced", pBlInterfaced);
                returnMap.put("alert", errorMap);
                return returnMap;
            }
        }
        errorMap.put(ALERT, false);
        errorMap.put(MESSAGE, null);
        errorMap.put("pBlInstalled", pBlInstalled);
        errorMap.put("pBlInterfaced", pBlInterfaced);
        returnMap.put("alert", errorMap);
        return returnMap;
    }

    /* PROCEUDRE NAME : CHECK_LINKED_PATIENT_YN */
    public Map<String, Object> checkLinkedPatientYn(String patientId) {

        String vFoundYn = "N";
        String vSourceCode = null;
        Map<String, Object> returnMap = new HashMap<>();
        Map<String, Object> referralDet = blAmReferralRepository.findReferralDetailsByLinkedPatientId(
            patientId);
        if (referralDet != null) {
            vFoundYn = (String) referralDet.get("foundYn");
            vSourceCode = (String) referralDet.get("referralCode");
        } else {
            vFoundYn = "N";
        }
        returnMap.put("vFoundYn", vFoundYn);
        returnMap.put("vSourceCode", vSourceCode);
        return returnMap;
    }


    // Procedure Name - INSERT_BLOOD_RHES_DONOR_PAT
    public void insertBloodRhesDonorTest(String facilityId, String languageId, String sectionCode, String specimenNumber, String patientId, String userId,String wsNo ) throws IOException, InterruptedException {

      String operationalModules =   operationalModulesRepository.getOperationalModulesProcedure( facilityId);
      Integer lCount = 0;
      String ndRhesusTestYn;
      Map<String, Object> patientBloodGroupDetails = new HashMap<>();
      String vStatus;
      String unitNumber = "", productId = "";
      String donorId = "";

      Map<String, Object> xmTestDetails = getXmTestCode(languageId);
      String btSectionCode = xmTestDetails.get("vBtSectionCode")!=null?xmTestDetails.get("vBtSectionCode").toString():"%";
      String bloodGroup = xmTestDetails.get("vBloodGroupTest")!=null?xmTestDetails.get("vBloodGroupTest").toString():null;


        if (operationalModules.contains("BT|") && operationalModules.contains("BD|")) {
            if(sectionCode.equalsIgnoreCase(btSectionCode)){

                Integer bCount = getCount(specimenNumber, facilityId, bloodGroup );
                Integer rCount = getCount(specimenNumber, facilityId, bloodGroup );

                if(lCount>0){
                    ndRhesusTestYn="Y";
                }

                if(bCount>0&&rCount>0){
                    patientBloodGroupDetails = checkInPatientBloodGroup(patientId);
                    vStatus = patientBloodGroupDetails.get("status")!=null?patientBloodGroupDetails.get("status").toString():"N";

                    if(!vStatus.equalsIgnoreCase("Y")){

                        Date donationDate = bdDonorQPHdrRepository.getDonationDate(unitNumber, productId, facilityId, donorId);

                        Object[] rhesusValue = bdDonorQPHdrRepository.getBloodGroupRelatedData(donorId, donationDate, facilityId);

                        Object[] eachRhesus = (Object[]) rhesusValue[0]!=null? (Object[]) rhesusValue[0] :null;


                        BtPatientBlgrpRhAnt dto = new BtPatientBlgrpRhAnt();
                        dto.setPatientId(patientId);
                        dto.setBloodGroup(bloodGroup);
                        dto.setRhesusCode(eachRhesus[1].toString());
                        dto.setAntibodyCode1(null);
                        dto.setDonorId(donorId);
                        dto.setAddedDate(LocalDateTime.now());
                        dto.setModifiedDate(LocalDateTime.now());
                        dto.setAddedById(userId);
                        dto.setModifiedById(userId);
                        dto.setAddedAtWsNo(wsNo);
                        dto.setAddedFacilityId(facilityId);
                        dto.setModifiedAtWsNo(wsNo);
                        dto.setModifiedFacilityId(facilityId);

                        patientBlgrpRhAntRepository.save(dto);
                    }
                }
            }
        }
    }

    Map<String, Object> getXmTestCode(String languageId){
        Map<String, Object> testCodeDetails = new HashMap<>();
        try {
            Object[] details = rlParamRepository.getXmTestCodeDetails();
            if (details != null) {
                Object[] eachTestDetail = (Object[]) details[0];


                testCodeDetails.put("xMatchTestCode", eachTestDetail[0] != null ? eachTestDetail[0].toString() : null);
                testCodeDetails.put("vBtSectionCode", eachTestDetail[1] != null ? eachTestDetail[1].toString() : null);
                testCodeDetails.put("vBloodGroupTest", eachTestDetail[2] != null ? eachTestDetail[2].toString() : null);
                testCodeDetails.put("rhesusTest", eachTestDetail[3] != null ? eachTestDetail[3].toString() : null);
                testCodeDetails.put("vHmcYn", eachTestDetail[4] != null ? eachTestDetail[4].toString() : null);
            }
            return testCodeDetails;
        }catch(Exception e){
            throw new BusinessException(ErrorCodes.ERROR_RL7035, ErrorCodes.ERROR_RL7035 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7035, languageId));
        }

    }

    Integer getCount(String specimenNumber, String facilityId, String bloodGroup) throws IOException, InterruptedException {

        String testBaseUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
                .pathSegment("api","rl-test-results", "testCount", specimenNumber, bloodGroup, facilityId ).toUriString();

        HttpResponse<String> finalCount = apiService.makeApiCallForGet(testBaseUrl);
        return Integer.parseInt(finalCount.body().trim());
    }

    Map<String, Object> checkInPatientBloodGroup(String patientId){
        String status= "N";
        Map<String, Object> btPatientDetails  = new HashMap<>();
       Optional<BtPatientBlgrpRhAnt> patientBlgrpRhAntData = patientBlgrpRhAntRepository.findBloodGroupByPersonId(patientId);
       if(patientBlgrpRhAntData.isPresent()) {
           btPatientDetails.put("bloodGroup", patientBlgrpRhAntData.get().getBloodGroup());
           btPatientDetails.put("rhesusCode", patientBlgrpRhAntData.get().getRhesusCode());
           btPatientDetails.put("antibody", patientBlgrpRhAntData.get().getAntibodyCode1());
           btPatientDetails.put("status", "Y");
       }else{
           btPatientDetails.put("bloodGroup", null);
           btPatientDetails.put("rhesusCode", null);
           btPatientDetails.put("antibody",null);
           btPatientDetails.put("status", "N");
       }

       return btPatientDetails;


    }

    ShortNameAndStatusDTO createShortNameAndStatusFromQuery(Map<String, Object> consultQuery) {
        if (consultQuery == null) return null;
        String shortName = consultQuery.get(SHORT_NAME) != null ? consultQuery.get(SHORT_NAME).toString() : null;
        String status = consultQuery.get(STATUS) != null ? consultQuery.get(STATUS).toString() : null;
        return new ShortNameAndStatusDTO(
                shortName,
                status);
    }
    
	/**
	 * PROCEDURE : GET_RELIGION
	 * Retrieves religion details (description and status) for a given religion code
	 * and language ID.
	 * <p>
	 * This method queries the database using a native query to fetch data from the
	 * {@code MP_RELIGION_LANG_VW} view. If a matching record is found, it returns a
	 * map containing the description and status. If no record is found, it returns
	 * a map with {@code null} description and {@code "N"} as the status.
	 * </p>
	 *
	 * @param code       the religion code to search for (RELGN_CODE)
	 * @param languageId the language ID for localization (LANGUAGE_ID)
	 * @return a {@code Map<String, Object>} containing the keys:
	 *         <ul>
	 *         <li>{@code "description"} – the long description of the religion</li>
	 *         <li>{@code "status"} – the status of the religion record; returns "N"
	 *         if not found</li>
	 *         </ul>
	 */
	private Map<String, Object> getReligionDetails (String code, String languageId) throws IndexOutOfBoundsException {
		log.info("Fetching religion details for code: {} and languageId: {}", code, languageId);
		Optional<Object[]> resultOpt = mpReligionLangRepository.findReligionDescriptionAndStatus(code, languageId);
		Map<String, Object> resultMap = new HashMap<>();
		if (resultOpt.isPresent()) {
			Object[] row = resultOpt.get();
	        if (row != null && row.length >= 2) {
				resultMap.put("description", row[0] != null ? row[0].toString() : null);
				resultMap.put("status", row[1] != null ? row[1].toString() : "N");
				log.info("Fetched religion data: {}", resultMap);
			}
		} else {
			log.warn("No religion data found for code: {} and languageId: {}", code, languageId);
			resultMap.put("description", null);
			resultMap.put("status", "N");
		}
		return resultMap;
	}

}
