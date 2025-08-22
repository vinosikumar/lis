package com.patient.controller;


import com.emlis.common.constant.CommonVariables;
import com.patient.config.ApiEndpoints;
import com.patient.client.ApiService;
import com.patient.constant.Variables;
import com.patient.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;


import com.patient.exception.ResourceNotFoundException;
import com.patient.service.ExternalPatientService;
import com.patient.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PatientController handles HTTP requests related to patient operations.
 * It provides endpoints to create, update, fetch, list, and delete patient records.
 */
@RestController
@RequestMapping("/api/patient")
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@Slf4j
public class PatientController {

    private final PatientService patientService;
    private final ExternalPatientService externalPatientService;

    private final ApiService apiService;
    private ApiEndpoints apiEndpoints;

    /**
     * Constructor-based dependency injection of PatientService.
     *
     * @param patientService the service to handle patient-related business logic.
     **/

    public PatientController(PatientService patientService, ExternalPatientService externalPatientService, ApiService apiService, ObjectMapper objectMapper,ApiEndpoints apiEndpoints) {

        this.patientService = patientService;
        this.externalPatientService = externalPatientService;
        this.apiService = apiService;
        this.apiEndpoints = apiEndpoints;
    }


    /**
     * Handles HTTP GET requests to retrieve the details of a patient by their unique ID.
     *
     * @param patientId the unique identifier of the patient whose details are to be retrieved.
     *                  It is passed as a path variable in the URL.
     * @return a map containing key-value pairs representing the details of the patient.
     * For example, it might include keys such as "name", "age", and "address".
     */
    @GetMapping("patient-details/{patientId}/{patientClass}/{orderId}/{facilityId}/{consultantCode}/{languageId}")
    public ResponseEntity<Map<String, Object>> getPatientDetails(
        @PathVariable String patientId,
        @PathVariable String patientClass,
        @PathVariable String facilityId,
        @PathVariable String consultantCode,
        @PathVariable String languageId,
        @PathVariable String orderId) throws IOException, InterruptedException {

        log.debug("Fetching patient details for patientId: {}, patientClass: {}, orderId: {}, facilityId: {}, consultantCode: {}, languageId: {}",
            patientId, patientClass, orderId, facilityId, consultantCode, languageId);

        // Input validation
        if (patientId == null || patientId.trim().isEmpty()) {
            log.warn("Invalid patient ID: {}", patientId);
            throw new IllegalArgumentException("Patient ID must not be null or empty.");
        }
        if (patientClass == null || patientClass.trim().isEmpty()) {
            log.warn("Invalid patient Class: {}", patientClass);
            throw new IllegalArgumentException("Patient class must not be null or empty.");
        }
        if (orderId == null || orderId.trim().isEmpty()) {
            log.warn("Invalid order ID: {}", orderId);
            throw new IllegalArgumentException("Order ID must not be null or empty.");
        }
        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.warn("Invalid facility ID: {}", facilityId);
            throw new IllegalArgumentException("Facility ID must not be null or empty.");
        }
        if (consultantCode == null || consultantCode.trim().isEmpty()) {
            log.warn("Invalid consultant Code: {}", consultantCode);
            throw new IllegalArgumentException("Consultant code must not be null or empty.");
        }
        if (languageId == null || languageId.trim().isEmpty()) {
            log.warn("Invalid language ID: {}", languageId);
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }

        Map<String, Object> patientDetailMap = new HashMap<>();

        // Fetch patient details
        Map<String, Object> inOutPatientDetails = patientService.fetchInOutPatientDetails(patientId, languageId);
        if (inOutPatientDetails == null || inOutPatientDetails.isEmpty()) {
            log.warn("Patient details not found");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Patient details not found for ID: " + patientId);
        }
        patientDetailMap.putAll(inOutPatientDetails);

        // Fetch episode type details
        Map<String, Object> episodeDetails = patientService.getEpisodeType(patientClass, orderId);
        if (episodeDetails == null || !episodeDetails.containsKey("episodeType")) {
            log.warn("Episode type details not found");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Episode type details not found");
        }
        patientDetailMap.putAll(episodeDetails);

        // Extract episodeType and fetch consult description
        String episodeType = String.valueOf(episodeDetails.get("episodeType"));
        Map<String, Object> consultDescription = patientService.getConsultDescription(facilityId, consultantCode, languageId, episodeType);
        if (consultDescription == null || consultDescription.isEmpty()) {
            log.warn("Consultant description not found");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"Consultant description not found");
        }
        patientDetailMap.putAll(consultDescription);

        // Make external API call to fetch episode type description
        String listDataUrl = String.format(
            "%sapi/order/list-item/%s/%s/%s/%s", apiEndpoints.getOrder(),
            "RL_SPEC_REG", languageId, episodeType, "EPISODE_TYPE");

        log.debug("Making API call to: {}", listDataUrl);
        HttpResponse<String> episodeTypeDescResponse = apiService.makeApiCallForGet(listDataUrl);
        if (episodeTypeDescResponse == null || episodeTypeDescResponse.body() == null) {
            log.warn("Episode type description not available.");
            throw new InterruptedException("Episode type description not available");
        }

        patientDetailMap.put("episodeTypeShort", episodeType);
        patientDetailMap.put("episodeType", episodeTypeDescResponse.body().toString());

        log.debug("Successfully fetched patient details for patientId: {}", patientId);
        return ResponseEntity.ok(patientDetailMap);
    }

    /**
     * Fetches the episode type based on the provided patient class and order ID.
     *
     * @param patientClass the class of the patient (e.g., inpatient or outpatient)
     * @param orderId      the order ID associated with the patient
     * @return ResponseEntity containing the episode type as a String or an error response
     * @throws IllegalArgumentException  if either patientClass or orderId is null or empty
     * @throws ResourceNotFoundException if no episode type is found for the given parameters
     */
    @GetMapping("/episode-type/{patientClass}/{orderId}")
    public ResponseEntity<Object> getEpisodeType(@PathVariable String patientClass, @PathVariable String orderId) {
        log.debug("Fetching episode type for patientClass: {} and orderId: {}", patientClass, orderId);

        // Validate inputs
        if (patientClass == null || patientClass.trim().isEmpty() || orderId == null || orderId.trim().isEmpty()) {
            log.warn("Invalid input - patientClass or orderId is null or empty: patientClass: {}, orderId: {}", patientClass, orderId);
            throw new IllegalArgumentException("Both patientClass and orderId must not be null or empty.");
        }

        // Fetch episode type
        Map<String, Object> episodeTypeMap = patientService.getEpisodeType(patientClass, orderId);

        if (episodeTypeMap == null || !episodeTypeMap.containsKey("episodeType")) {
            log.warn("No episode type found for patientClass: {} and orderId: {}", patientClass, orderId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Episode type not found for the given parameters.");
        }

        String episodeType = String.valueOf(episodeTypeMap.get("episodeType"));
        log.debug("Successfully fetched episode type: {} for patientClass: {} and orderId: {}", episodeType, patientClass, orderId);

        return ResponseEntity.ok(episodeType);
    }


    /**
     * Handles the HTTP POST request to fetch referral details based on the provided module ID, referral code,
     * language ID, and source patient ID.
     *
     * @param requestBody a {@link Map} containing the following keys:
     *                    <ul>
     *                    <li>"moduleId" - the module ID (e.g., "RL", "RD", "BD") to specify the type of referral details.</li>
     *                    <li>"referralCode" - the referral code used to fetch specific referral details (can be null).</li>
     *                    <li>"languageId" - the language ID used to fetch language-specific referral details.</li>
     *                    <li>"sourcePatientId" - the source patient ID (can be null) used for setting flags or generating person ID.</li>
     *                    </ul>
     * @return a {@link ResponseEntity} containing a {@link Map} with the referral details or an error message.
     * The response will have a status code of 200 OK if successful, or 400/500 for errors.
     */

    @PostMapping("/fetch-referral-details")
    public ResponseEntity<Object> fetchReferralDetails(@RequestBody Map<String, String> requestBody) {
        log.info("Fetching referral details with request body: {}", requestBody);

        // Extract parameters
        String moduleId = requestBody.get("moduleId");
        String referralCode = requestBody.get("referralCode");
        String languageId = requestBody.get("languageId");
        String sourcePatientId = requestBody.get("sourcePatientId");

        // Validate input
        if (moduleId == null || moduleId.isBlank()) {
            log.warn("Module ID is missing in the request.");
            throw new IllegalArgumentException("Module ID is required.");
        }
        if (referralCode == null || referralCode.isBlank()) {
            log.warn("Referral Code is missing in the request.");
            throw new IllegalArgumentException("Referral Code is required.");
        }
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }
        if (sourcePatientId == null || sourcePatientId.isBlank()) {
            log.warn("Source Patient ID is missing in the request.");
            throw new IllegalArgumentException("Source Patient ID is required.");
        }

        // Process referral details
        Map<String, Object> referralDetails = patientService.processReferralDetails(moduleId, referralCode, languageId, sourcePatientId);

        if (referralDetails == null || referralDetails.isEmpty()) {
            log.warn("No referral details found for the provided input.");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Referral details not found for the given parameters.");
        }

        log.info("Successfully fetched referral details for moduleId: {}", moduleId);
        return ResponseEntity.ok(referralDetails);
    }


    /**
     * Saves the details of a new external patient.
     *
     * @param newPatientRequestWrapper the {@link NewPatientRequestWrapper} object containing the details of the patient to be saved.
     * @return a {@link ResponseEntity} containing a success message indicating that the patient details were saved successfully.
     */


    @PostMapping("/save-new-patient-details")
    public ResponseEntity<String> savePatientDetails(@RequestBody NewPatientRequestWrapper newPatientRequestWrapper,@RequestParam("languageId") String languageId) {
        // Extract external patient details
        ExternalPatientDTO externalPatientDTO = newPatientRequestWrapper.getExternalPatient();

        // Generate facility ID and patient ID
        String addedFacilityId = patientService.getSiteOrFacility(
            externalPatientDTO.getPerSerGrpCode(),
            externalPatientDTO.getAddedFacilityId()
        );

        PatientIdRequest patientIdRequest = new PatientIdRequest(
            externalPatientDTO.getPerSerGrpCode(),
            addedFacilityId,
            externalPatientDTO.getAltId1No(),
            null,
            externalPatientDTO.getSex()
        );

        String patientId = patientService.generatePatientId(patientIdRequest);
        log.info("Patient Id" + patientId);
        externalPatientDTO.setPersonId(patientId);
        patientService.saveExternalPatient(externalPatientDTO,languageId);

        // Handle address
        PersonAddressDTO address = newPatientRequestWrapper.getPersonAddress();
        address.setPersonId(patientId);
        if(address.getAddedAtWsNo()==null || address.getModifiedAtWsNo()==null){
            address.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            address.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        patientService.savePersonAddress(address);

        // Handle contacts
        PersonContact1DTO contact1 = newPatientRequestWrapper.getPersonContact1();
        if(contact1.getAddedAtWsNo()==null || contact1.getModifiedAtWsNo()==null){
            contact1.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            contact1.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        contact1.setPersonId(patientId);
        patientService.savePersonContactKin(contact1);

        PersonContact2DTO contact2 = newPatientRequestWrapper.getPersonContact2();
        contact2.setPersonId(patientId);
        patientService.savePersonContactEmployee(contact2);


        log.debug("New patient details saved successfully!");

        return ResponseEntity.ok("New Patient details saved successfully!.Patient Id Generated as " +patientId);
    }


    /**
     * Retrieves the birthplace details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the birthplace details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with birthplace details in the specified language.
     */
    @GetMapping("/birth-details")
    public ResponseEntity<Object> getBirthPlaces(@RequestParam("languageId") String languageId) {
        log.debug("Fetching birth place details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch birthplace details
        Map<String, Object> response = patientService.getBirthPlaceDetails(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No birth place details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Birth place details not found for the provided language ID.");
        }

        log.debug("Successfully fetched birth place details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the list of active languages.
     *
     * @return a {@link ResponseEntity} containing a map with the list of active languages.
     */
    @GetMapping("/language")
    public ResponseEntity<Object> getActiveLanguages() {
        log.debug("Fetching active languages");

        // Fetch active languages
        Map<String, Object> languages = patientService.getActiveLanguages();

        if (languages == null || languages.isEmpty()) {
            log.warn("No active languages found.");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No active languages found.");
        }

        log.debug("Successfully fetched active languages.");
        return ResponseEntity.ok(languages);
    }

    /**
     * Retrieves the list of name prefix.
     *
     * @return a {@link ResponseEntity} containing a map with the list of name prefix.
     */
    @GetMapping("/name-prefix")
    public ResponseEntity<Map<String, Object>> getNamePrefix() {
        log.debug("Fetching name prefixes");

        // Fetch name prefixes
        Map<String, Object> namePrefix = patientService.getNamePrefix();

        if (namePrefix == null || namePrefix.isEmpty()) {
            log.warn("No name prefixes found.");
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No name prefixes found.");
        }

        log.debug("Successfully fetched name prefixes.");
        return ResponseEntity.ok(namePrefix);
    }

    /**
     * Retrieves marital status details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the marital status details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with marital status details in the specified language.
     */
    @GetMapping("/marital-status")
    public ResponseEntity<Object> getMartialStatus(@RequestParam("languageId") String languageId) {
        log.debug("Fetching marital status for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch marital status details
        Map<String, Object> response = patientService.getMartialStatus(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No marital status details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No marital status details found for the provided language ID.");
        }

        log.debug("Successfully fetched marital status details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves category code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the category code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with category code details in the specified language.
     */
    @GetMapping("/category-code")
    public ResponseEntity<Object> getCategoryCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching category code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch category code details
        Map<String, Object> response = patientService.getCategoryCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No category code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No category code details found for the provided language ID.");
        }

        log.debug("Successfully fetched category code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves country code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the country code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with country code details in the specified language.
     */
    @GetMapping("/country-code")
    public ResponseEntity<Object> getCountryCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching country code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch country code details
        Map<String, Object> response = patientService.getCountryCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No country code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No country code details found for the provided language ID.");
        }

        log.debug("Successfully fetched country code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves race code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the race code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with race code details in the specified language.
     */
    @GetMapping("/race-code")
    public ResponseEntity<Object> getRaceCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching race code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch race code details
        Map<String, Object> response = patientService.getRaceCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No race code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No race code details found for the provided language ID.");
        }

        log.debug("Successfully fetched race code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves religion code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the religion code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with religion code details in the specified language.
     */
    @GetMapping("/religion-code")
    public ResponseEntity<Object> getReligionCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching religion code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch religion code details
        Map<String, Object> response = patientService.getReligionCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No religion code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No religion code details found for the provided language ID.");
        }

        log.debug("Successfully fetched religion code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves ethnic code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the ethnic code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with ethnic code details in the specified language.
     */
    @GetMapping("/ethnic-code")
    public ResponseEntity<Object> getEthnicCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching ethnic code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch ethnic code details
        Map<String, Object> response = patientService.getEthnicCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No ethnic code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No ethnic code details found for the provided language ID.");
        }

        log.debug("Successfully fetched ethnic code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves area code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the area code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with area code details in the specified language.
     */
    @GetMapping("/area-code")
    public ResponseEntity<Object> getAreaCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching area code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch area code details
        Map<String, Object> response = patientService.getAreaCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No area code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No area code details found for the provided language ID.");
        }

        log.debug("Successfully fetched area code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves town code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the town code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with town code details in the specified language.
     */
    @GetMapping("/town-code")
    public ResponseEntity<Object> getTownCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching town code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch town code details
        Map<String, Object> response = patientService.getTownCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No town code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No town code details found for the provided language ID.");
        }

        log.debug("Successfully fetched town code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves region code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the region code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with region code details in the specified language.
     */
    @GetMapping("/region-code")
    public ResponseEntity<Object> getRegionCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching region code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch region code details
        Map<String, Object> response = patientService.getRegionCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No region code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No region code details found for the provided language ID.");
        }

        log.debug("Successfully fetched region code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves postal code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the postal code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with postal code details in the specified language.
     */
    @GetMapping("/postal-code")
    public ResponseEntity<Object> getPostalCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching postal code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch postal code details
        Map<String, Object> response = patientService.getPostalCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No postal code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No postal code details found for the provided language ID.");
        }

        log.debug("Successfully fetched postal code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves relationship code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the relationship code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with relationship code details in the specified language.
     */
    @GetMapping("/relationship-code")
    public ResponseEntity<Object> getRelationshipCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching relationship code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch relationship code details
        Map<String, Object> response = patientService.getRelationshipCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No relationship code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No relationship code details found for the provided language ID.");
        }

        log.debug("Successfully fetched relationship code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves occupation class code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the occupation class code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with occupation class code details in the specified language.
     */
    @GetMapping("/occupation-class-code")
    public ResponseEntity<Object> getOccupationClassCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching occupation class code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch occupation class code details
        Map<String, Object> response = patientService.getOccupationClassCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No occupation class code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No occupation class code details found for the provided language ID.");
        }

        log.debug("Successfully fetched occupation class code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves occupation code details based on the specified language ID.
     *
     * @param languageId the ID of the language for which the occupation code details are to be fetched.
     * @return a {@link ResponseEntity} containing a map with occupation code details in the specified language.
     */
    @GetMapping("/occupation-code")
    public ResponseEntity<Object> getOccupationCode(@RequestParam("languageId") String languageId) {
        log.debug("Fetching occupation code details for languageId: {}", languageId);

        // Validate input
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }

        // Fetch occupation code details
        Map<String, Object> response = patientService.getOccupationCode(languageId);

        if (response == null || response.isEmpty()) {
            log.warn("No occupation code details found for languageId: {}", languageId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No occupation code details found for the provided language ID.");
        }

        log.debug("Successfully fetched occupation code details for languageId: {}", languageId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a list of referral details based on the specified language ID and module ID.
     *
     * @param languageId the ID of the language for which the referral list is to be fetched.
     * @param moduleId   the ID of the module for which the referral list is to be fetched.
     * @return a {@link ResponseEntity} containing a list of referral details in the specified language and module.
     */
    @GetMapping("/referrals")
    public ResponseEntity<Object> getReferralList(
        @RequestParam("languageId") String languageId,
        @RequestParam("moduleId") String moduleId
    ) {
        log.debug("Fetching referral list for languageId: {} and moduleId: {}", languageId, moduleId);

        // Validate input parameters
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing or blank in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }
        if (moduleId == null || moduleId.isBlank()) {
            log.warn("Module ID is missing or blank in the request.");
            throw new IllegalArgumentException("Module ID is required.");
        }

        // Fetch referral list
        List<Map<String, Object>> referralResults = patientService.getReferralList(languageId, moduleId);

        if (referralResults == null || referralResults.isEmpty()) {
            log.warn("No referral details found for languageId: {} and moduleId: {}", languageId, moduleId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "No referral details found for the provided languageId and moduleId.");
        }

        log.debug("Successfully fetched referral list for languageId: {} and moduleId: {}", languageId, moduleId);
        return ResponseEntity.ok(referralResults);

    }

    /**
     * Retrieves the consult description based on the provided parameters such as facility ID, physician ID,
     * language ID, and episode type.
     *
     * @param facilityId  The ID of the facility. Must be non-null and non-blank.
     * @param physicianId The ID of the physician. Must be non-null and non-blank.
     * @param languageId  The language ID. Must be non-null and non-blank.
     * @param episodeType The episode type. Must be non-null and non-blank.
     * @return A {@link ResponseEntity} containing the consult description as a map of key-value pairs,
     * with a status code of 200 OK if successful. If any parameter is invalid, returns a
     * `400 BAD_REQUEST` with an error message. If no consult description is found, returns a
     * `404 NOT_FOUND`. For unexpected errors, a `500 INTERNAL_SERVER_ERROR` is returned.
     * @throws IllegalArgumentException  If any of the input parameters are missing or invalid.
     * @throws ResourceNotFoundException If no consult description is found for the provided parameters.
     * @throws RuntimeException          If an unexpected error occurs while processing the request.
     * @see ResponseEntity
     */

    @GetMapping("/consult-description/{facilityId}/{physicianId}/{languageId}/{episodeType}")
    public ResponseEntity<Object> getConsultDescription(
        @PathVariable String facilityId,
        @PathVariable String physicianId,
        @PathVariable String languageId,
        @PathVariable String episodeType) {

        log.debug("Fetching consult description for facilityId: {}, physicianId: {}, languageId: {}, episodeType: {}",
            facilityId, physicianId, languageId, episodeType);

        // Validate input parameters
        if (facilityId == null || facilityId.isBlank()) {
            log.warn("Facility ID is missing or empty in the request.");
            throw new IllegalArgumentException("Facility ID is required.");
        }
        if (physicianId == null || physicianId.isBlank()) {
            log.warn("Physician ID is missing or empty in the request.");
            throw new IllegalArgumentException("Physician ID is required.");
        }
        if (languageId == null || languageId.isBlank()) {
            log.warn("Language ID is missing or empty in the request.");
            throw new IllegalArgumentException("Language ID is required.");
        }
        if (episodeType == null || episodeType.isBlank()) {
            log.warn("Episode Type is missing or empty in the request.");
            throw new IllegalArgumentException("Episode Type is required.");
        }

        // Fetch consult description
        Map<String, Object> consultDescription = patientService.getConsultDescription(facilityId, physicianId, languageId, episodeType);

        if (consultDescription == null || consultDescription.isEmpty()) {
            log.warn("No consult description found for facilityId: {}, physicianId: {}, languageId: {}, episodeType: {}",
                facilityId, physicianId, languageId, episodeType);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"No consult description found for the provided parameters.");
        }

        log.debug("Successfully fetched consult description for facilityId: {}, physicianId: {}, languageId: {}, episodeType: {}",
            facilityId, physicianId, languageId, episodeType);
        return ResponseEntity.ok(consultDescription);

    }

    /**
     * Fetches a paginated list of patient encounters based on patient ID, facility ID, and language ID.
     *
     * @param patientId  the ID of the patient
     * @param facilityId the ID of the facility
     * @param languageId the language preference for the response
     * @param page       the page number for pagination (0-based)
     * @param size       the size of the page for pagination
     * @param sort       the sort criteria in the format "field,asc|desc" (e.g., "date,desc")
     * @return a ResponseEntity containing a list of encounters as a map
     */
    @GetMapping("encounterLists/{patientId}/{facilityId}/{languageId}")
    public ResponseEntity<Map<String, Object>> getEncounterLists(
        @PathVariable String patientId,
        @PathVariable String facilityId,
        @PathVariable String languageId,
        @RequestParam(required = false, defaultValue = "0") Integer page,
        @RequestParam(required = false, defaultValue = "10") Integer size,
        @RequestParam(required = false) String sort) {

        log.info("Fetching encounter lists for patientId: {}, facilityId: {}, languageId: {}, page: {}, size: {}, sort: {}",
            patientId, facilityId, languageId, page, size, sort);

        Map<String, String> columnToFieldMap = Map.ofEntries(
                Map.entry("ENCOUNTER_ID", "encounterId"),
                Map.entry("FACILITY_ID", "facilityId"),
                Map.entry("PATIENT_ID", "patientId"),
                Map.entry("EPISODE_ID", "episodeId"),
                Map.entry("VISIT_ID", "visitId"),
                Map.entry("REGN_DATE_TIME", "regnDateTime"),
                Map.entry("ENCOUNTER_TYPE", "encounterType"),
                Map.entry("PATIENT_CLASS", "patientClass"),
                Map.entry("SOURCE_CODE", "sourceCode"),
                Map.entry("VST_ADM_TYPE_CODE", "vstAdmTypeCode"),
                Map.entry("PHYSICIAN_CODE", "physicianCode")
        );



        // Provide default sorting if sort is null
        String sortBy = "patientId";


        Sort.Direction direction = Sort.Direction.ASC;

        if (sort != null && !sort.equalsIgnoreCase("null")) {
            String[] sortParams = sort.split(",");
            String requestedSort  = sortParams[0];
            sortBy = columnToFieldMap.getOrDefault(requestedSort,requestedSort);

            direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

       Map<String, Object> encountersMap = patientService.getEncountersByFacilityIdAndPatientId(
            facilityId, patientId, languageId, pageable);

        return ResponseEntity.ok(encountersMap);
    }


    /**
     * Fetches referral details for a specific patient and episode.
     *
     * @param patientId          the ID of the patient
     * @param episodeType        the type of the episode (e.g., "IP", "OP")
     * @param episodeId          the ID of the episode
     * @param visitId            the ID of the visit
     * @param facilityId         the ID of the facility
     * @param performSiteCode    the performing site code
     * @param languageId         the language preference for the response
     * @param specimenNumber     the number of the specimen
     * @param applicationVersion the version of the application
     * @return a ResponseEntity containing a map of referral details
     * @throws IOException          if an I/O error occurs during processing
     * @throws InterruptedException if the operation is interrupted
     */
    @GetMapping("/selectReferral/{patientId}/{episodeType}/{episodeId}/{visitId}/{facilityId}/{performSiteCode}/{languageId}/{specimenNumber}/{applicationVersion}/{sectionCode}")
    public ResponseEntity<Map<String, Object>> getSelectReferralDetails(
        @PathVariable String patientId,
        @PathVariable String episodeType,
        @PathVariable String episodeId,
        @PathVariable String visitId,
        @PathVariable String facilityId,
        @PathVariable String performSiteCode,
        @PathVariable String languageId,
        @PathVariable String specimenNumber,
        @PathVariable String applicationVersion,
        @PathVariable String sectionCode) {

        log.debug("Fetching referral details for patientId: {}, episodeType: {}, episodeId: {}, visitId: {}, facilityId: {}, performSiteCode: {}, languageId: {}, specimenNumber: {}, applicationVersion: {}, sectionCode: {}",
            patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode);

        try {
            Map<String, Object> referralFieldsMap = patientService.whenSelectAsReferral(
                patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode);

            log.info("Successfully fetched referral details for patientId: {}, episodeId: {}", patientId, episodeId);
            return ResponseEntity.ok(referralFieldsMap);
        } catch (IOException | InterruptedException e) {
            log.error("Error fetching referral details for patientId: {}, episodeId: {}, visitId: {}", patientId, episodeId, visitId, e);
            throw new RuntimeException("Failed to fetch referral details");
        }
    }

    /**
     * Fetches perform site codes and descriptions based on the given parameters.
     *
     * @param facilityId  the ID of the facility
     * @param languageId  the language preference for the response
     * @param userId      the ID of the user requesting the data
     * @param sectionCode the code representing the section
     * @return a ResponseEntity containing a map of perform site codes and descriptions
     * @throws IOException          if an I/O error occurs during processing
     * @throws InterruptedException if the operation is interrupted
     */
    @GetMapping("/performSiteCodeAndDescription/{facilityId}/{languageId}/{userId}/{sectionCode}")
    public ResponseEntity<List<Map<String, Object>>> getPerformSiteLists(
        @PathVariable String facilityId,
        @PathVariable String languageId,
        @PathVariable String userId,
        @PathVariable String sectionCode) throws IOException, InterruptedException {

        log.info("Fetching perform site codes and descriptions for facilityId: {}, languageId: {}, userId: {}, sectionCode: {}",
            facilityId, languageId, userId, sectionCode);
        List<Map<String, Object>> performSiteLists = patientService.getPerformSiteCodeDescriptionList(
            facilityId, languageId, userId, sectionCode);
        log.debug("Successfully fetched perform site codes and descriptions for facilityId: {}, sectionCode: {}", facilityId, sectionCode);
        return ResponseEntity.ok(performSiteLists);

    }

    /**
     * Fetches external referral patient details and additional in/out patient details.
     *
     * @param patientId          the ID of the patient
     * @param languageId         the language preference for the response
     * @param sourceType         the source type of the referral
     * @param facilityId         the facility ID
     * @param applicationVersion the version of the application
     * @param specimenNumber     the specimen number
     * @return a ResponseEntity containing a map of referral patient details
     */
    @GetMapping("/externalPatientDetails/{patientId}/{languageId}/{sourceType}/{facilityId}/{applicationVersion}/{specimenNumber}/{sectionCode}")
    public ResponseEntity<Map<String, Object>> getReferralPatientDetails(
        @PathVariable String patientId,
        @PathVariable String languageId,
        @PathVariable String sourceType,
        @PathVariable String facilityId,
        @PathVariable String applicationVersion,
        @PathVariable String specimenNumber,
        @PathVariable String sectionCode) throws IOException, InterruptedException {

        log.info("Fetching referral patient details for patientId: {}, languageId: {}, sourceType: {}, facilityId: {}, applicationVersion: {}, specimenNumber: {}, sectionCode:{}",
            patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);


        Map<String, Object> referralDetails = externalPatientService.getReferralPatientDetails(
            patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);

        Map<String, Object> inOutPatientDetails = patientService.fetchInOutPatientDetails(patientId, languageId);
        log.debug("Successfully fetched in/out patient details for patientId: {}", patientId);

        referralDetails.putAll(inOutPatientDetails);
        return ResponseEntity.ok(referralDetails);

    }

    /**
     * Fetches a paginated list of encounters filtered by doctor name for a given facility and patient.
     *
     * @param facilityId the ID of the facility
     * @param patientId  the ID of the patient
     * @param languageId the language preference for the response
     * @param doctorName the name of the doctor to filter encounters
     * @param page       the page number for pagination
     * @param size       the number of records per page
     * @return a ResponseEntity containing a list of filtered encounters
     */
    @GetMapping("/filterByDoctorName/{facilityId}/{patientId}/{languageId}/{doctorName}")
    public ResponseEntity<Map<String, Object>> getEncountersFilteredByDoctorName(
            @PathVariable String facilityId,
            @PathVariable String patientId,
            @PathVariable String languageId,
            @PathVariable String doctorName,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) String sort) {

        log.info("Fetching encounters for facilityId: {}, patientId: {}, languageId: {}, doctorName: {}, page: {}, size: {}",
                facilityId, patientId, languageId, doctorName, page, size);

        doctorName = doctorName.trim().toLowerCase();

        Map<String, String> columnToFieldMap = Map.ofEntries(
                Map.entry("ENCOUNTER_ID", "encounterId"),
                Map.entry("FACILITY_ID", "facilityId"),
                Map.entry("PATIENT_ID", "patientId"),
                Map.entry("EPISODE_ID", "episodeId"),
                Map.entry("VISIT_ID", "visitId"),
                Map.entry("REGN_DATE_TIME", "regnDateTime"),
                Map.entry("ENCOUNTER_TYPE", "encounterType"),
                Map.entry("PATIENT_CLASS", "patientClass"),
                Map.entry("SOURCE_CODE", "sourceCode"),
                Map.entry("VST_ADM_TYPE_CODE", "vstAdmTypeCode"),
                Map.entry("PHYSICIAN_CODE", "physicianCode")
        );

        // Provide default sorting if sort is null
        String sortBy = "patientId";


        Sort.Direction direction = Sort.Direction.ASC;

        if (sort != null && !sort.equalsIgnoreCase("null")) {
            String[] sortParams = sort.split(",");
            String requestedSort  = sortParams[0];
            sortBy = columnToFieldMap.getOrDefault(requestedSort,requestedSort);

            direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Map<String, Object> filteredEncounters = patientService.getFilteredEncountersByDoctorName(
                facilityId, patientId, languageId, doctorName, pageable);
        log.debug("Successfully fetched {} encounters filtered by doctorName: {}", filteredEncounters.size(), doctorName);
        return ResponseEntity.ok(filteredEncounters);

    }


    /**
     * Retrieves a paginated and sorted list of orders for a specific encounter based on patient and facility details.
     *
     * @param patientId          the ID of the patient
     * @param facilityId         the ID of the facility
     * @param applicationVersion the version of the application
     * @param orderTypeCode      the type code of the order
     * @param page               the page number for pagination
     * @param size               the number of records per page
     * @param sort               the sorting criteria in the format "field,order" (e.g., "orderDate,asc")
     * @return a ResponseEntity containing a list of orders
     * @throws IOException          if an I/O error occurs during processing
     * @throws InterruptedException if the thread processing is interrupted
     */
    @GetMapping("/orderListByEncounter/{patientId}/{facilityId}/{applicationVersion}/{orderTypeCode}")
    public ResponseEntity<Map<String, Object>> getOrderListByEncounter(
        @PathVariable String patientId,
        @PathVariable String facilityId,
        @PathVariable String applicationVersion,
        @PathVariable String orderTypeCode,
        @RequestParam(required = false) int page,
        @RequestParam(required = false) int size,
        @RequestParam(required = false) String sort) throws IOException, InterruptedException {

        log.debug("Fetching order list by encounter for patientId: {}, facilityId: {}, applicationVersion: {}, orderTypeCode: {}, page: {}, size: {}, sort: {}",
            patientId, facilityId, applicationVersion, orderTypeCode, page, size, sort);
        // Provide a default sort field if `sort` is null
        String defaultSort = "ORD_DATE_TIME";
        String sortField = (sort != null && !sort.equalsIgnoreCase("null")) ? sort : defaultSort;

        // Call the service method with the sort parameter
        Map<String, Object> orders = patientService.getOrderListByEncounter(
            patientId, facilityId, applicationVersion, orderTypeCode, page, size, sortField);

        log.debug("Successfully fetched {} orders for patientId: {}", orders.get("content"), patientId);
        return ResponseEntity.ok(orders);

    }


    /**
     * Retrieves a paginated and sorted list of orders filtered by doctor name for a specific patient and facility.
     *
     * @param doctorName         the name of the doctor
     * @param patientId          the ID of the patient
     * @param facilityId         the ID of the facility
     * @param applicationVersion the version of the application
     * @param orderTypeCode      the type code of the order
     * @param page               the page number for pagination
     * @param size               the number of records per page
     * @param sort               the sorting criteria in the format "field,order" (e.g., "orderDate,asc")
     * @return a ResponseEntity containing a list of orders filtered by doctor name
     * @throws IOException          if an I/O error occurs during processing
     * @throws InterruptedException if the thread processing is interrupted
     */
    @GetMapping("/searchDoctorName/{doctorName}/{patientId}/{facilityId}/{applicationVersion}/{orderTypeCode}")
    public ResponseEntity<Map<String, Object>> getOrdersByDoctorName(
        @PathVariable String doctorName,
        @PathVariable String patientId,
        @PathVariable String facilityId,
        @PathVariable String applicationVersion,
        @PathVariable String orderTypeCode,
        @RequestParam(required = false, defaultValue = "0") int page,
        @RequestParam(required = false, defaultValue = "10") int size,
        @RequestParam(required = false) String sort) throws IOException, InterruptedException {

        doctorName = doctorName.trim().toLowerCase();

        // Provide a default sort field if `sort` is null
        String defaultSort = "ORD_DATE_TIME";
        String sortParam = (sort != null) ? sort : defaultSort;

        // Pass the sortParam to the service method
        Map<String, Object> filteredOrders = patientService.getOrdersByDoctorName(
            doctorName, patientId, facilityId, applicationVersion, orderTypeCode, page, size, sortParam);

        log.debug("Successfully fetched {} orders for doctorName: {}", filteredOrders.size(), doctorName);
        return ResponseEntity.ok(filteredOrders);
    }

    /**
     * Fetches encounter order details for the specified parameters.
     *
     * @param facilityId         The ID of the facility.
     * @param specimenNo         The specimen number.
     * @param orderId            The order ID.
     * @param languageId         The language ID.
     * @param orderTypeCode      The order type code.
     * @param applicationVersion The application version.
     * @param sectionCode        The section code.
     * @return ResponseEntity containing the encounter order details as a map.
     * @throws IOException              If an I/O error occurs during processing.
     * @throws InterruptedException     If the operation is interrupted.
     * @throws IllegalArgumentException If any of the required parameters are invalid.
     * @throws RuntimeException         If an error occurs during the business logic processing.
     */
    @GetMapping("/encounterOrdersDetails/{facilityId}/{specimenNo}/{orderId}/{languageId}/{orderTypeCode}/{applicationVersion}/{sectionCode}/{userId}")
    public ResponseEntity<Map<String, Object>> getEncounterOrdersDetails(
        @PathVariable String facilityId,
        @PathVariable String specimenNo,
        @PathVariable String orderId,
        @PathVariable String languageId,
        @PathVariable String orderTypeCode,
        @PathVariable String applicationVersion,
        @PathVariable String sectionCode,
        @PathVariable String userId) throws IOException, InterruptedException {

        log.debug("Parameters - facilityId: {}, specimenNo: {}, orderId: {}, languageId: {}, orderTypeCode: {}, applicationVersion: {}, sectionCode: {}",
            facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, sectionCode);

        Map<String, Object> orderDetails = patientService.orderDetailsLinking(
            specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, userId);
        return ResponseEntity.ok(orderDetails);
    }

    /**
     * Fetches the name of a patient based on the patient ID, language ID, and episode type.
     *
     * @param patientId   the ID of the patient.
     * @param languageId  the ID of the language for the patient name.
     * @param episodeType the episode type related to the patient.
     * @return a {@link ResponseEntity} containing the patient name.
     */

    @GetMapping("/patientName/{patientId}/{languageId}/{episodeType}")
    public ResponseEntity<String> getPatientName(@PathVariable String patientId, @PathVariable String languageId,
                                                 @PathVariable String episodeType) {
        return ResponseEntity.ok(patientService.getPatientName(patientId, languageId, episodeType));
    }

    @GetMapping("/findPatientName/{patientId}/{languageId}/{episodeType}")
    public ResponseEntity<String> findPatientName(@PathVariable String patientId, @PathVariable String languageId,
                                                 @PathVariable String episodeType) {
        return ResponseEntity.ok(patientService.findPatientName(patientId, languageId, episodeType));
    }

    @GetMapping("/inOutPatientDetails/{patientId}/{languageId}")
    public ResponseEntity<Map<String, Object>> getInOutPatientDetails(@PathVariable String patientId, @PathVariable String languageId) {
        return ResponseEntity.ok(patientService.fetchInOutPatientDetails(patientId, languageId));
    }

    @GetMapping("/referralPatientDetailsForAckAndVerify/{patientId}/{languageId}")
    public ResponseEntity<Map<String, Object>> getPatientDetails(
        @PathVariable String patientId,
        @PathVariable String languageId) {
        Map<String, Object> fererralPatientDetails = patientService.getReferralPatientDetails(patientId, languageId);
        return ResponseEntity.ok(fererralPatientDetails);
    }

    @GetMapping("/get-patient-details")
    public ResponseEntity<Map<String, Object>> getAllPatientDetails(@RequestParam String patientId, @RequestParam String languageId, @RequestParam String episodeType) {
        Map<String, Object> patientDetails = patientService.getAllPatientDetails(patientId, languageId, episodeType);
        return ResponseEntity.ok(patientDetails);
    }


    @GetMapping("/sourceDescriptionForAckandVerify/{episodeType}/{sourceCode}/{facilityId}/{languageId}")
    public ResponseEntity<Map<String, Object>> getSourceDescriptionAckAndVerify(
        @PathVariable String episodeType,
        @PathVariable String sourceCode,
        @PathVariable String facilityId,
        @PathVariable String languageId) {
        Map<String, Object> sourceDescription = patientService.getSourceDescriptionForAckAndVerify(episodeType, facilityId, sourceCode, languageId);
        return ResponseEntity.ok(sourceDescription);
    }


    @GetMapping("performSiteDescriptionForAckAndVerify/{performSiteCode}/{sectionCode}/{facilityId}/{languageId}/{userId}")
    public ResponseEntity<Map<String, Object>> getPerformSiteDescriptionForAckAndVerify(
        @PathVariable String performSiteCode,
        @PathVariable String sectionCode,
        @PathVariable String facilityId,
        @PathVariable String languageId,
        @PathVariable String userId) throws IOException, InterruptedException {
        Map<String, Object> performSiteDescription = patientService.getSiteDescriptionForAckAndVerify(performSiteCode, sectionCode, facilityId, languageId, userId);
        return ResponseEntity.ok(performSiteDescription);
    }

    /**
     * Get encounter details by episodeId
     *
     * @param facilityId The facility ID
     * @param patientId  The patient ID
     * @param languageId The language ID
     * @param episodeId  The episode ID
     * @param page       the page
     * @param size       the size
     * @param sort       the sort
     * @return Encounter details as JSON
     */
    @GetMapping("/EncounterByEpisodeId/{facilityId}/{patientId}/{languageId}/{episodeId}/{sectionCode}")
    public ResponseEntity<Map<String, Object>> getEncounterByEpisodeId(
            @PathVariable String facilityId,
            @PathVariable String patientId,
            @PathVariable String languageId,
            @PathVariable String episodeId,
            @PathVariable String sectionCode,
            @RequestParam Integer page,
            @RequestParam Integer size,
            @RequestParam String sort) {

            log.info("Fetching encounter lists for patientId: {}, facilityId: {}, languageId: {}, page: {}, size: {}, sort: {}",
                    patientId, facilityId, languageId, page, size, sort);

            // Provide default sorting if sort is null
            String sortBy = "patientId";
            Sort.Direction direction = Sort.Direction.ASC;

            if (sort != null && !sort.equalsIgnoreCase("null")) {
                String[] sortParams = sort.split(",");
                sortBy = sortParams[0];
                direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;
            }

            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

            Map<String, Object> encounterDetails = patientService.getEncounterByEpisodeId(
                    facilityId, patientId, languageId, episodeId, pageable, sectionCode);

            return ResponseEntity.ok(encounterDetails);
    }

    /**
     * Gets patient details result.
     *
     * @param specimenNo        the specimen no
     * @param facilityId        the facility id
     * @param languageId        the language id
     * @param defaultFacilityId the default facility id
     * @return the patient details result
     */
    @GetMapping("/patientDetails")
    public ResponseEntity<Map<String, Object>> getPatientDetailsResult(@RequestParam(required = false) String specimenNo,
                                                                       @RequestParam(required = false) String facilityId,
                                                                       @RequestParam(required = false) String languageId,
                                                                       @RequestParam(required = false) String defaultFacilityId,
                                                                       @RequestParam(required = false) String userId,
                                                                       @RequestParam("sectionCode") String sectionCode) {
        return ResponseEntity.ok(patientService.processResultBlock(specimenNo, facilityId, languageId, defaultFacilityId, userId, sectionCode));
    }

    /**
     * Gets clinical comments description.
     *
     * @param specimenNo the specimen no
     * @return the clinical comments description
     */
    @GetMapping("/clinicalCommentsDescription")
    public ResponseEntity<Map<String, Object>> getClinicalCommentsDescription(@RequestParam(required = false) String specimenNo,
                                                                              @RequestParam(required = false) String facilityId) {

        if (specimenNo == null || specimenNo.isBlank()) {
            log.warn("Invalid Specimen No:{} received.Specimen No cannot be null or blank.", specimenNo);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Specimen No cannot be null or blank.");
        }
       return ResponseEntity.ok(patientService.getClinicalCommentsDescription(specimenNo,facilityId));
    }

    @GetMapping("getTotalDaysFromDOB")
    public ResponseEntity<String> getTotalDaysFromDOB(@RequestParam("patientId")String patientId){
        String totalDays = "";
        if(patientId!=null) {
             totalDays = patientService.getTotalDaysFromDOB(patientId);
        }
        return ResponseEntity.ok(totalDays);

    }

	@GetMapping("/getTotalDaysAndGenderFromDOB")
	public ResponseEntity<Map<String, Object>> getTotalDaysAndGenderFromDOB(
			@RequestParam("patientId") String patientId) {
		if (patientId == null || patientId.isBlank()) {
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Patient Id cannot be null or blank.");
		}

		Map<String, Object> patientDetails = patientService.getTotalDaysFromDob(patientId);

		return ResponseEntity.ok(patientDetails);
	}
	
    @GetMapping("/bt-section-code")
    public String getBtSectionCode() {
        return patientService.getBtSectionCode();
    }

    @GetMapping("/blood-rhesus-antibody")
    public BloodTestDTO getBloodRhesusAntibody(){
        return patientService.getBloodRhesusAntibody();
    }

	@GetMapping("/getPatientChart")
	public ResponseEntity<Map<String, Object>> getPatientChart(
	        @RequestParam(required = true) String patientId,
	        @RequestParam String respId,
	        @RequestParam String facilityId,
	        @RequestParam String encounterId,
	        @RequestParam String episodeType,
	        @RequestParam String loginUser,
	        @RequestParam String wsNo,
	        @RequestParam String specimenNo,
	        @RequestParam String langId,
            @RequestParam String sectionCode) {

        if(wsNo==null){
            wsNo = CommonVariables.DEFAULT_WS_NO;
        }

	    Map<String, Object> patientDetails = patientService.getPatientChart(patientId, respId, facilityId, encounterId,
	                                                           episodeType, loginUser, wsNo, specimenNo, langId, sectionCode);

	    return ResponseEntity.ok(patientDetails);
	}

    @GetMapping("getTotalDaysOfFromDOBToCurrentDay")
    public ResponseEntity<String> getTotalDaysOfFromDOB(@RequestParam("patientId")String patientId) throws IOException,InterruptedException {

        if(patientId==null || patientId.isEmpty() ) {
            log.warn("Invalid patient ID: {}, patientId");
            throw new IllegalArgumentException("Patient ID must not be null or empty.");

        }
       String totalDays = patientService.getTotalDaysOfFromDOB(patientId);

        return ResponseEntity.ok(totalDays);

    }

    @GetMapping("/get-consultant-description")
    public ResponseEntity<Map<String, String>> getConsultantDescription(
            @RequestParam String consultantCode,
            @RequestParam String sourceCode,
            @RequestParam String episodeType,
            @RequestParam String facilityId,
            @RequestParam String languageId) {
        return ResponseEntity.ok(patientService.getConsultantDescription(consultantCode, sourceCode, episodeType, facilityId, languageId));
    }

    @PostMapping("/insert-blood-rhes-donor-test")
    public ResponseEntity<Void> insertBloodRhesDonorTest(
    @RequestParam String facilityId,
    @RequestParam String languageId,
    @RequestParam String sectionCode,
    @RequestParam String specimenNumber,
    @RequestParam String patientId,
    @RequestParam String userId,
    @RequestParam String wsNo) throws IOException, InterruptedException {

        if(wsNo==null){
            wsNo = CommonVariables.DEFAULT_WS_NO;
        }
    
    patientService.insertBloodRhesDonorTest(facilityId, languageId, sectionCode, specimenNumber, patientId,  userId, wsNo);
    return ResponseEntity.ok().build();
}

}
