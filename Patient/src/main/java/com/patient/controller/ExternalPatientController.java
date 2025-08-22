package com.patient.controller;


import com.patient.dto.ExternalPatientSearchDTO;
import com.patient.exception.ResourceNotFoundException;
import com.patient.service.ExternalPatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
/**
 * Controller responsible for handling API requests related to external patients.
 * Provides endpoints to fetch, search, and retrieve detailed information about external patients.
 * Integrates with the ExternalPatientService for business logic and data retrieval.
 */
@Slf4j
@RestController
@RequestMapping("/api/external-patient")
public class ExternalPatientController {
    private final ExternalPatientService externalPatientService;

    public ExternalPatientController(ExternalPatientService externalPatientService) {
        this.externalPatientService = externalPatientService;
    }

    /**
     * Fetches all external patients with optional filters applied.
     *
     * @param languageId an optional parameter to filter patients by language ID
     * @param inActive   an optional parameter to filter inactive patients
     * @param suspended  an optional parameter to filter suspended patients
     * @param deceased   an optional parameter to filter deceased patients
     * @return a ResponseEntity containing a list of ExternalPatientSearchDTO objects or an empty list in case of an no content found or error
     */

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllPersons(
        @RequestParam(value = "languageId", required = false) String languageId,
        @RequestParam(value = "inActive", required = false) String inActive,
        @RequestParam(value = "suspended", required = false) String suspended,
        @RequestParam(value = "deceased", required = false) String deceased,
        @RequestParam(value = "searchFilter", required = false) String searchFilter,
        @RequestParam(required = false) int page,
        @RequestParam(required = false) int size,
        @RequestParam(required = false) String sort
            ) {

		log.debug("Fetching all external patients with filters - languageId: {}, inActive: {}, suspended: {}, deceased: {}, searchFilter: {}",languageId, inActive, suspended, deceased, searchFilter);

		String[] sortParams = sort.split(",");
		String sortBy = sortParams[0];
		Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
				? Sort.Direction.DESC
				: Sort.Direction.ASC;
		Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

		// Call the service to fetch the results
		Map<String, Object> results = externalPatientService.getAllExternalPersons(languageId, inActive, suspended,
				deceased, searchFilter, pageable);

		log.debug("Fetched {} external patients successfully.", results.size());
		return ResponseEntity.ok(results);
    }


    /**
     * Searches for external patients based on the provided filter criteria.
     *
     * @param personId   the unique identifier of the person, optional for filtering
     * @param contactNo  the contact number of the person, optional for filtering
     * @param personName the name of the person, optional for filtering
     * @param languageId the language identifier, optional for filtering
     * @param inActive   the status indicating whether the person is inactive, optional for filtering
     * @param suspended  the status indicating whether the person is suspended, optional for filtering
     * @param deceased   the status indicating whether the person is deceased, optional for filtering
     * @return a ResponseEntity containing a list of ExternalPatientSearchDTO objects matching
     * the search criteria; in case of an error, it returns an empty list with a 500 status code
     */
    @GetMapping("/search")
    public ResponseEntity<List<ExternalPatientSearchDTO>> searchExternalPatients(
        @RequestParam(value = "personId", required = false) String personId,
        @RequestParam(value = "contactNo", required = false) String contactNo,
        @RequestParam(value = "personName", required = false) String personName,
        @RequestParam(value = "languageId", required = false) String languageId,
        @RequestParam(value = "inActive", required = false) String inActive,
        @RequestParam(value = "suspended", required = false) String suspended,
        @RequestParam(value = "deceased", required = false) String deceased) {

        log.debug("Searching external patients with filters - personId: {}, contactNo: {}, personName: {}, languageId: {}, inActive: {}, suspended: {}, deceased: {}",
            personId, contactNo, personName, languageId, inActive, suspended, deceased);

        // Fetch the results from the service
        List<ExternalPatientSearchDTO> results = externalPatientService.searchExternalPatients(
            personId, contactNo, personName, languageId, inActive, suspended, deceased);

        log.debug("Found {} external patients matching the search criteria.", results.size());
        return ResponseEntity.ok(results);
    }


    /**
     * Performs an advanced search for external patients based on the provided search criteria.
     *
     * @param searchCriteria a map containing the key-value pairs used to filter and search for patients.
     * @return a ResponseEntity containing a list of ExternalPatientSearchDTO objects that match the search criteria.
     * If an error occurs during the search, a 500 status is returned with an empty list.
     */
	@PostMapping("/advanced-search")
	public ResponseEntity<Map<String, Object>> searchPatients(
			@RequestBody Map<String, Object> searchCriteria,
		        @RequestParam(required = false) int page,
		        @RequestParam(required = false) int size,
			@RequestParam(required = false) String sort) {
        log.debug("Advanced search for external patients with criteria: {}", searchCriteria);

        String[] sortParams = sort.split(",");
        String sortBy = sortParams[0];
        Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        // Perform the search operation
        Map<String, Object> results = externalPatientService.searchPatients(searchCriteria, pageable);

        log.debug("Found {} external patients based on advanced search criteria.", results.size());
        return ResponseEntity.ok(results);
    }


    /**
     * Fetches the details of a person using their unique identifier. Provides optional language support.
     *
     * @param personId   The unique identifier of the person whose details are being requested.
     * @param languageId (Optional) The language identifier for retrieving details in a specific language. If not provided, defaults to the system's primary language.
     * @return A ResponseEntity containing a map of person details. The response will contain a 200 status code on success,
     * a 404 status code if the ID is not found, or a 500 status code in case of an internal server error.
     */
    @GetMapping("/{personId}")
    public ResponseEntity<Map<String, Object>> getPersonDetails(
        @PathVariable String personId,
        @RequestParam(value = "languageId", required = false) String languageId) {
        log.debug("Fetching details for person with ID: {}", personId);

        // Validate input fields
        if (personId == null || personId.trim().isEmpty()) {
            log.warn("Invalid Person ID: {}", personId);
            throw new IllegalArgumentException("Person ID cannot be null or empty.");
        }
        // Fetch the person details
        Map<String, Object> details = externalPatientService.getPersonDetails(personId, languageId);

        log.debug("Successfully fetched details for person ID: {}", personId);
        return ResponseEntity.ok(details);
    }


    /**
     * Controller method to fetch referral patient details from an external service.
     *
     * @param patientId          The unique identifier for the patient.
     * @param languageId         The language preference identifier.
     * @param sourceType         The type of source requesting the details.
     * @param facilityId         The identifier of the facility requesting the details.
     * @param applicationVersion the application version
     * @param specimenNumber     the specimen number
     * @param sectionCode        the section code
     * @return A ResponseEntity containing the referral patient details as a map if successful, or an error message in case of an exception.
     * @throws IOException          If an I/O error occurs while fetching the referral details.
     * @throws InterruptedException If the request is interrupted while fetching the referral details.
     */
    @GetMapping("/referralPatientDetails/{patientId}/{languageId}/{sourceType}/{facilityId}/{applicationVersion}/{specimenNumber}/{sectionCode}")

    public ResponseEntity<Map<String, Object>> getReferralPatientDetails(
        @PathVariable String patientId,
        @PathVariable String languageId,
        @PathVariable String sourceType,
        @PathVariable String facilityId,
        @PathVariable String applicationVersion,
        @PathVariable String specimenNumber,
        @PathVariable String sectionCode) throws IOException, InterruptedException {

        log.debug("Fetching referral patient details with patientId: {}, languageId: {}, sourceType: {}, facilityId: {}, applicationVersion: {}, specimenNumber: {}, sectionCode: {}",
            patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);

        // Validate inputs directly in the method
        if (patientId == null || patientId.trim().isEmpty()) {
            log.warn("Invalid patient ID: {}", patientId);
            throw new IllegalArgumentException("Patient ID must not be null or empty.");
        }
        if (languageId == null || languageId.trim().isEmpty()) {
            log.warn("Invalid language ID: {}", languageId);
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }
        if (sourceType == null || sourceType.trim().isEmpty()) {
            log.warn("Invalid source Type: {}", sourceType);
            throw new IllegalArgumentException("Source Type must not be null or empty.");
        }
        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.warn("Invalid facility ID: {}", facilityId);
            throw new IllegalArgumentException("Facility ID must not be null or empty.");
          }
        if (applicationVersion == null || applicationVersion.trim().isEmpty()) {
            log.warn("Invalid application Version ID: {}", applicationVersion);
            throw new IllegalArgumentException("Application Version must not be null or empty.");
        }
        if (sectionCode == null || sectionCode.trim().isEmpty()) {
            log.warn("Invalid Section Code: {}", sectionCode);
            throw new IllegalArgumentException("Section Code must not be null or empty.");
        }


        // Fetch referral patient details
        Map<String, Object> referralDetails = externalPatientService.getReferralPatientDetails(
            patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);

        if (referralDetails == null || referralDetails.isEmpty()) {
            log.warn("No referral details found for patientId: {}", patientId);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"No referral details found for patient Id.");
        }

        log.debug("Successfully retrieved referral patient details for patientId: {}", patientId);
        return ResponseEntity.ok(referralDetails);
    }


    /**
     * Controller method to fetch specimen code and description data from an external service.
     *
     * @param languageId The language preference identifier.
     * @param testCode   The code of the test for which specimen data is requested.
     * @return A ResponseEntity containing a list of specimen code and description data if successful,
     * or an error message in case of an exception.
     */
    @GetMapping("/specimenCodeAndDescription/{languageId}/{testCode}")
    public ResponseEntity<List<Map<String, String>>> getSpecimenData(
        @PathVariable String languageId,
        @PathVariable String testCode) {
        log.debug("Fetching specimen data for languageId: {}, testCode: {}", languageId, testCode);

        // Input validation directly in the method
        if (languageId == null || languageId.trim().isEmpty()) {
            log.warn("Invalid language ID: {}", languageId);
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }
        if (testCode == null || testCode.trim().isEmpty()) {
            log.warn("Invalid test code: {}", testCode);
            throw new IllegalArgumentException("Test Code must not be null or empty.");
        }

        // Fetch specimen data from the external service
        List<Map<String, String>> specimenData = externalPatientService.fetchSpecimenData(languageId, testCode);

        if (specimenData == null || specimenData.isEmpty()) {
            log.warn("No specimen data found for testCode: {}", testCode);
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()),"No specimen data found for testCode.");
        }

        log.debug("Successfully retrieved {} specimen records for testCode: {}", specimenData.size(), testCode);
        return ResponseEntity.ok(specimenData);
    }


    /**
     * Controller method to fetch doctor details from an external service.
     *
     * @param facilityId          The identifier for the facility requesting the doctor details.
     * @param parameterFacilityId The parameter facility identifier used in the query.
     * @param orderedFacilityId   The ordered facility identifier used in the query.
     * @param languageId          The language preference identifier.
     * @param sourceType          The type of source requesting the details.
     * @param sourceCode          The code identifying the source.
     * @param episodeType         The type of episode for which doctor details are requested.
     * @return A ResponseEntity containing a list of doctor details if successful,
     * or an error message in case of an exception.
     * @throws Exception If an error occurs while fetching the doctor details.
     */
    @GetMapping("/doctorData/{facilityId}/{parameterFacilityId}/{orderedFacilityId}/{languageId}/{sourceType}/{sourceCode}/{episodeType}")
    public ResponseEntity<List<Map<String, Object>>> getDoctorDetails(@PathVariable String facilityId,
                                                                      @PathVariable String parameterFacilityId,
                                                                      @PathVariable String orderedFacilityId,
                                                                      @PathVariable String languageId,
                                                                      @PathVariable String sourceType,
                                                                      @PathVariable String sourceCode,
                                                                      @PathVariable String episodeType) throws Exception {
        log.debug("Fetching doctor details for facilityId: {}, parameterFacilityId: {}, orderedFacilityId: {}, languageId: {}, sourceType: {}, sourceCode: {}, episodeType: {}",
            facilityId, parameterFacilityId, orderedFacilityId, languageId, sourceType, sourceCode, episodeType);

        // Input validation directly in the method
        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.warn("Invalid facility ID: {}", facilityId);
            throw new IllegalArgumentException("Facility ID must not be null or empty.");
        }
        if (parameterFacilityId == null || parameterFacilityId.trim().isEmpty()) {
            log.warn("Invalid parameter Facility ID: {}", parameterFacilityId);
            throw new IllegalArgumentException("Parameter Facility ID must not be null or empty.");
        }
        if (orderedFacilityId == null || orderedFacilityId.trim().isEmpty()) {
            log.warn("Invalid ordered Facility ID: {}", orderedFacilityId);
            throw new IllegalArgumentException("Ordered Facility ID must not be null or empty.");
        }
        if (languageId == null || languageId.trim().isEmpty()) {
            log.warn("Invalid language ID: {}", languageId);
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }
        if (sourceType == null || sourceType.trim().isEmpty()) {
            log.warn("Invalid source Type: {}", sourceType);
            throw new IllegalArgumentException("Source Type must not be null or empty.");
        }
        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            log.warn("Invalid source Code: {}", sourceCode);
            throw new IllegalArgumentException("Source Code must not be null or empty.");
        }
        if (episodeType == null || episodeType.trim().isEmpty()) {
            log.warn("Invalid episode Type: {}", episodeType);
            throw new IllegalArgumentException("Episode Type must not be null or empty.");
        }

        // Fetch doctor details from the external service
        List<Map<String, Object>> doctorData = externalPatientService.getPhysicianDetails(facilityId, orderedFacilityId, parameterFacilityId, languageId, sourceType, sourceCode, episodeType);

        log.debug("Successfully retrieved doctor details for facilityId: {}", facilityId);
        return ResponseEntity.ok(doctorData);
    }


    /**
     * Retrieves source codes and descriptions for a given episode type, facility ID, and language ID.
     *
     * @param facilityId  The ID of the facility.
     * @param languageId  The ID of the language.
     * @return A ResponseEntity containing a map of source codes and descriptions.
     * @throws IllegalArgumentException if any of the inputs are invalid.
     */

    @GetMapping("/sourceCodeAndDescription/{episodeType}/{facilityId}/{languageId}")
    public ResponseEntity<Map<String, String>> getSourceCodeAndDescription(
            @PathVariable  String episodeType,
            @PathVariable  String facilityId,
            @PathVariable  String languageId) {

        log.debug("Received request to get source codes and descriptions with episodetype: {}, facilityId: {}, languageId: {}",
                episodeType, facilityId, languageId);

        Map<String, String> sourceCodeAndDescription = externalPatientService.getSourceCodeAndDescription(episodeType, facilityId, languageId);

        log.debug("Successfully retrieved {} entries for source codes and descriptions.", sourceCodeAndDescription.size());

        return ResponseEntity.ok(sourceCodeAndDescription);
    }



    @GetMapping("/ndHmcYn")
    public ResponseEntity<String> getNdHmcYnData() {
        try {
            String ndHmcYn = externalPatientService.getndHmcYNData();
            return ResponseEntity.ok(ndHmcYn);
        } catch (Exception e) {
            log.error("Failed to retrieve ndHmcYn value", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to retrieve ndHmcYn value");
        }
    }


    @GetMapping("/specNoUniqueLength")
    public ResponseEntity<Map<String, Object>> getSpecnoUniqueInEntprYnAndSpecimenLength() {
        return ResponseEntity.ok( externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength());
    }
}
