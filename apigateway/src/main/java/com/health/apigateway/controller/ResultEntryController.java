package com.health.apigateway.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import com.health.apigateway.exception.ErrorKeyWord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.text.ParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class ResultEntryController {
    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;
    @Autowired
    private ApiEndpoints apiEndpoints;
    /**
     * This method parses the provided JSON response body into a map of exception messages.
     * It uses the Jackson `ObjectMapper` to deserialize the JSON string into a `Map<String, String>`.
     *
     * @param responseBody The JSON string that represents the response body containing exception messages.
     * @return A map where the key is a string representing the exception type or code,
     *         and the value is the corresponding exception message.
     * @throws JsonProcessingException If there is an error in processing the JSON string.
     */
    private Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
        return objectMapper.readValue(responseBody, new TypeReference<>() {});
    }


    @GetMapping("result-entry/patient-markers")
    public ResponseEntity<Map<String, Object>> getPatientMarkers(@RequestParam String patientId) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "patient-markers");
        if (patientId != null) {
            uriBuilder.queryParam("patientId", patientId);
        }
        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Resultentry Details Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        Map<String, Object> patientMarkersResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.debug("Specimen List response: {}", patientMarkersResponse);
        return ResponseEntity.ok(patientMarkersResponse);
    }

    @GetMapping("result-entry/patient-results/{specimenNo}")
    public ResponseEntity<Map<String, Object>> getPatientResults(@PathVariable String specimenNo) throws IOException, InterruptedException {
        String url = String.format("%sapi/result-entry/patient-results/%s", apiEndpoints.getResult(), specimenNo);
        log.info("Forwarding request to Patient Results Service: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", String.valueOf(response.statusCode()));
                        put("ErrorMessage", response.body());
                    }});
        }

        Map<String, Object> patientResultsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Patient Results response: {}", patientResultsResponse);

        return ResponseEntity.ok(patientResultsResponse);
    }

    @GetMapping("result-entry/list-of-specimens")
    public ResponseEntity<Map<String, Object>> getSpecimenListForResultEntry(
            @RequestParam String facilityId,
            @RequestParam String sectionCode,
            @RequestParam String languageId,
            @RequestParam String userId,
            @RequestParam(required = false) String performSiteCode,
            @RequestParam(required = false) String workGroupCode,
            @RequestParam String functionName,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String loadingPageIdentification) throws IOException, InterruptedException {

        if (facilityId == null || facilityId.isEmpty() ||
                sectionCode == null || sectionCode.isEmpty() ||
                languageId == null || languageId.isEmpty() ||
                userId == null || userId.isEmpty() ||
                functionName == null || functionName.isEmpty()) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("ErrorCode", "400", "ErrorMessage", "Missing required parameters"));
        }

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "list-of-specimens")
                .queryParam("facilityId", facilityId)
                .queryParam("sectionCode", sectionCode)
                .queryParam("languageId", languageId)
                .queryParam("userId", userId)
                .queryParam("functionName", functionName);
        if (performSiteCode != null) {
            uriBuilder.queryParam("performSiteCode", performSiteCode);
        }
        if (workGroupCode != null) {
            uriBuilder.queryParam("workGroupCode", workGroupCode);
        }
        if (priority != null) {
            uriBuilder.queryParam("priority", priority);
        }
        if (searchKeyword != null) {
            uriBuilder.queryParam("searchKeyword", searchKeyword);
        }
        if (page != null) {
            uriBuilder.queryParam("page", page);
        }
        if (size != null) {
            uriBuilder.queryParam("size", size);
        }
        if (sort != null) {
            uriBuilder.queryParam("sort", sort);
        }
        uriBuilder.queryParam("loadingPageIdentification", loadingPageIdentification);
        
        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Specimen List Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", String.valueOf(response.statusCode()));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        Map<String, Object> specimenListResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Specimen List response: {}", specimenListResponse);
        return ResponseEntity.ok(specimenListResponse);
    }

	@GetMapping("result-entry/patient-details")
	public ResponseEntity<Map<String, Object>> getPatientDetails(@RequestParam(required = false) String specimenNo,
                                                                 @RequestParam(required = false) String facilityId,
			                                                     @RequestParam(required = false) String languageId,
                                                                 @RequestParam(required = false) String defaultFacilityId)
			throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "patient-details");
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (facilityId != null) {
            uriBuilder.queryParam("facilityId", facilityId);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        if (defaultFacilityId != null) {
            uriBuilder.queryParam("defaultFacilityId", defaultFacilityId);
        }
        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Patient Details Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", String.valueOf(response.statusCode()));
                    put("ErrorMessage", response.body());
                }});
        }

        Map<String, Object> patientDetailsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Patient Details response: {}", patientDetailsResponse);

        return ResponseEntity.ok(patientDetailsResponse);
    }
    
    @GetMapping("result-entry/investigation-details")
    public ResponseEntity<Map<String, Object>> getInvestigationDetails(
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String languageId) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "investigation-details");
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Investigation Details Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        Map<String, Object> investigationDetailsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Investigation Details response: {}", investigationDetailsResponse);
        return ResponseEntity.ok(Map.of("value", investigationDetailsResponse));
    }

    @GetMapping("result-entry/first-review/investigation-details")
    public ResponseEntity<Map<String, Object>> getFirstReviewInvestigationDetails(
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String languageId) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "first-review", "investigation-details");
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Investigation Details Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        Map<String, Object> investigationDetailsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Investigation Details response: {}", investigationDetailsResponse);
        return ResponseEntity.ok(Map.of("value", investigationDetailsResponse));
    }

    @GetMapping("result-entry/previous-result/{specimenNo}/{patientId}")
    public ResponseEntity<Map<String, Object>> getPreviousResult(
        @PathVariable String specimenNo, @PathVariable String patientId) throws IOException, InterruptedException {
        String url = String.format("%sapi/result-entry/previous-result/%s/%s",
            apiEndpoints.getResult(), specimenNo, patientId);
        log.info("Forwarding request to Previous Result Service: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", String.valueOf(response.statusCode()));
                    put("ErrorMessage", response.body());
                }});
        }

        Map<String, Object> previousResultResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Previous Result response: {}", previousResultResponse);

        return ResponseEntity.ok(previousResultResponse);
    }

	@GetMapping("result-entry/group-code")
	public ResponseEntity<List<Map<String, Object>>> getWorkGroupCode(@RequestParam(required = false) String facilityId,
			@RequestParam(required = false) String sectionCode, @RequestParam(required = false) String userId,
			@RequestParam(required = false) String languageId) throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult()).pathSegment("api",
				"result-entry", "group-code");

		if (facilityId != null) {
			uriBuilder.queryParam("facilityId", facilityId);
		}
		if (sectionCode != null) {
			uriBuilder.queryParam("sectionCode", sectionCode);
		}
		if (userId != null) {
			uriBuilder.queryParam("userId", userId);
		}
		if (languageId != null) {
			uriBuilder.queryParam("languageId", languageId);
		}

		String url = uriBuilder.toUriString();
		log.info("Forwarding request to Work Group Code Service: {}", url);
		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
		if (response.statusCode() != HttpStatus.OK.value()) {
			log.error("Error response from Work Group Code Service: {}", response.body());
			return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
		}
		List<Map<String, Object>> workGroupCodeResponse = objectMapper.readValue(response.body(),
				new TypeReference<>() {
				});
		log.info("Work Group Code response: {}", workGroupCodeResponse);
		return ResponseEntity.ok(workGroupCodeResponse);
	}

	@GetMapping("result-entry/histology-marker")
	public ResponseEntity<List<Map<String, Object>>> getHistologyMarker(
			@RequestParam(required = false) String facilityId, @RequestParam(required = false) String languageId)
			throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult()).pathSegment("api",
				"result-entry", "histology-marker");

		if (facilityId != null) {
			uriBuilder.queryParam("facilityId", facilityId);
		}
		if (languageId != null) {
			uriBuilder.queryParam("languageId", languageId);
		}

		String url = uriBuilder.toUriString();
		log.info("Forwarding request to Histology Marker Service: {}", url);

		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
		if (response.statusCode() != HttpStatus.OK.value()) {
			log.error("Error response from Histology Marker Service: {}", response.body());
			return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
		}
		List<Map<String, Object>> histologyMarkerResponse = objectMapper.readValue(response.body(),
				new TypeReference<List<Map<String, Object>>>() {
				});
		log.info("Histology Marker response: {}", histologyMarkerResponse);
		return ResponseEntity.ok(histologyMarkerResponse);
	}


	@GetMapping("result-entry/category-fields")
	public ResponseEntity<List<Map<String, Object>>> getFilteredCategories(
	        @RequestParam(required = false) String facilityId,
	        @RequestParam(required = false) String sectionCode,
	        @RequestParam(required = false) String languageId) throws IOException, InterruptedException {

	    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
	            .pathSegment("api", "result-entry", "categoryFields");
	    
	    if (facilityId != null && !facilityId.isBlank()) {
	        uriBuilder.queryParam("facilityId", facilityId);
	    }
	    if (sectionCode != null && !sectionCode.isBlank()) {
	        uriBuilder.queryParam("sectionCode", sectionCode);
	    }
	    if (languageId != null && !languageId.isBlank()) {
	        uriBuilder.queryParam("languageId", languageId);
	    }

	    String url = uriBuilder.toUriString();
	    log.info("Forwarding request to Specimen Details Service: {}", url);

	    HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

	    if (response.statusCode() != HttpStatus.OK.value()) {
	        log.error("Error response from Specimen Details Service: {}", response.body());
	        return ResponseEntity.status(response.statusCode()).body(List.of(Map.of(
	                "ErrorCode", String.valueOf(response.statusCode()),
	                "ErrorMessage", response.body()
	        )));
	    }

	    List<Map<String, Object>> specimenDetailsResponse = objectMapper.readValue(
	            response.body(),
	            new TypeReference<List<Map<String, Object>>>() {}
	    );

	    log.info("Specimen Details response: {}", specimenDetailsResponse);
	    return ResponseEntity.ok(specimenDetailsResponse);
	}
	
    @GetMapping("result-entry/previousSpecimenHistory")
    public ResponseEntity<Map<String, Object>> getPreviousSpecimenHistory(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String sectionCode) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "previousSpecimenHistory");
        if (patientId != null) {
            uriBuilder.queryParam("patientId", patientId);
        }
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (facilityId != null) {
            uriBuilder.queryParam("facilityId", facilityId);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        if (sectionCode != null) {
            uriBuilder.queryParam("sectionCode", sectionCode);
        }
        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Patient previous Specimen History Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", String.valueOf(response.statusCode()));
                        put("ErrorMessage", response.body());
                    }});
        }

        Map<String, Object> previousSpecimenHistoryResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Previous Specimen History response: {}", previousSpecimenHistoryResponse);

        return ResponseEntity.ok(previousSpecimenHistoryResponse);
    }


    @GetMapping("getTestDetailsForEyeIcon")
    public ResponseEntity<String> getTestDetailsForEyeIcon(@RequestParam String testCode,
                                                           @RequestParam String specimenNumber,
                                                           @RequestParam String facilityId,
                                                           @RequestParam String gender,
                                                           @RequestParam String patientId) throws IOException, InterruptedException {
        // Validate inputs
        ResponseEntity<String> validationResponse = validateTestDetailsParams(testCode, specimenNumber, facilityId, gender, patientId);
        if (validationResponse != null) {
            return validationResponse;
        }

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "getTestDetailsForEyeIcon")
                .queryParam("specimenNumber", specimenNumber)
                .queryParam("facilityId", facilityId)
                .queryParam("testCode", testCode)
                .queryParam("gender", gender)
                .queryParam("patientId", patientId);

        String url = uriBuilder.toUriString();
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(httpResponse.body());
        }

        log.info("Result entry service response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Validates request parameters for getTestDetailsForEyeIcon.
     * Returns ResponseEntity with an error message if validation fails, otherwise returns null.
     */
    private ResponseEntity<String> validateTestDetailsParams(String testCode, String specimenNumber, String facilityId, String gender, String patientId) {
        if (testCode == null || testCode.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Test code is required.");
        }
        if (specimenNumber == null || specimenNumber.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Specimen number is required.");
        }
        if (facilityId == null || facilityId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Facility ID is required.");
        }
        if (gender == null || gender.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Gender is required.");
        }
        if (patientId == null || patientId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Patient ID is required.");
        }
        return null;
    }


         @GetMapping("result-entry/clinicalCommentsDescription")
    public ResponseEntity<Map<String, Object>> getClinicalCommentsDescription(
                                                                @RequestParam(required = false) String specimenNo,
                                                                @RequestParam(required = false) String facilityId) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "clinicalCommentsDescription");

        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (facilityId != null) {
            uriBuilder.queryParam("facilityId", facilityId);
        }
        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Clinical Comments Description Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", String.valueOf(response.statusCode()));
                        put("ErrorMessage", response.body());
                    }});
        }
        Map<String, Object> clinicalComments = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Clinical Comments Description response: {}", clinicalComments);
        return ResponseEntity.ok(clinicalComments);
    }

    @GetMapping("result-entry/clinicalHistory")
    public ResponseEntity<List<Map<String, Object>>> getClinicalHistory(
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String patientId) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "clinicalHistory");

        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (patientId != null) {
            uriBuilder.queryParam("patientId", patientId);
        }

        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Clinical History Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Clinical History Service returned status: {}", response.statusCode());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Collections.emptyList());
        }

        List<Map<String, Object>> clinicalHistory = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Clinical History response: {}", clinicalHistory);

        return ResponseEntity.ok(clinicalHistory);
    }

    @GetMapping("result-entry/result-comments")
    public ResponseEntity<Map<String, Object>> getListOfResultComments(@RequestParam String sectionCode,
                                                                       @RequestParam String testCode,
                                                                       @RequestParam String languageId,
                                                                       @RequestParam(required = false) String searchKeyword) throws IOException, InterruptedException {

        if (sectionCode == null || sectionCode.isBlank() || testCode == null || testCode.isBlank() || languageId == null || languageId.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("ErrorCode", "400", "ErrorMessage", "Missing required parameters"));
        }
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "result-comments")
                .queryParam("sectionCode", sectionCode)
                .queryParam("testCode", testCode)
                .queryParam("languageId", languageId);
        if (searchKeyword != null) {
            uriBuilder.queryParam("searchKeyword", searchKeyword);
        }
        String url = uriBuilder.toUriString();
        log.info("Constructed URL for forwarding request: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        log.info("Response received from API endpoint with status code: {}", response.statusCode());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from API. Status code: {}, Body: {}", response.statusCode(), response.body());
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        List<Map<String, Object>> resultCommentsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Result comments response: {}", resultCommentsResponse);

        return ResponseEntity.ok(Map.of("value", resultCommentsResponse));
    }
    @GetMapping("/result-text-code")
    public ResponseEntity<Map<String, Object>> getTestResult(
            @RequestParam(required = false) String testCode,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String searchKeyword
    ) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "result-text-code");
        if (testCode != null) {
            uriBuilder.queryParam("testCode", testCode);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        if (searchKeyword != null) {
            uriBuilder.queryParam("searchKeyword", searchKeyword);
        }
        String url = uriBuilder.toUriString();
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        List<Map<String, Object>> resultTextCodeResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Result test code response: {}", resultTextCodeResponse);
        return ResponseEntity.ok(Map.of("value", resultTextCodeResponse));
    }
    
	@GetMapping("result-entry/numResult-high-low-indicator")
	public ResponseEntity<Map<String, Object>> getHighLowIndicator(@RequestParam(required = false) String numResult,
			@RequestParam(required = false) String testCode, @RequestParam(required = false) String numericPrefix,
			@RequestParam(required = false) String facilityId, @RequestParam(required = false) String patientId,
			@RequestParam(required = false) String specimenNumber) throws IOException, InterruptedException {

		// Build the URI dynamically
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-entry","numResult-high-low-indicator");

		if (numResult != null)
			uriBuilder.queryParam("numResult", numResult);
		if (testCode != null)
			uriBuilder.queryParam("testCode", testCode);
		if (facilityId != null)
			uriBuilder.queryParam("facilityId", facilityId);
		if (patientId != null)
			uriBuilder.queryParam("patientId", patientId);
		if (specimenNumber != null)
			uriBuilder.queryParam("specimenNumber", specimenNumber);

		uriBuilder.queryParam("numericPrefix", numericPrefix);

		String url = uriBuilder.toUriString();
		log.info("Forwarding request to High-Low Indicator API: {}", url);

		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

		// Handle non-200 responses
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE), "ErrorMessage",
							exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)));
		}

		// Parse JSON response into Map
		Map<String, Object> highLowIndicatorResponse = objectMapper.readValue(response.body(), new TypeReference<>() {
		});
		log.info("High-Low Indicator API Response: {}", highLowIndicatorResponse);

		return ResponseEntity.ok(highLowIndicatorResponse);
	}

    @GetMapping("result-entry/currentSpecimenHistory")
    public ResponseEntity<List<Map<String, Object>>> getCurrentSpecimenHistory(
            @RequestParam String specimenNo,
            @RequestParam String patientId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String sectionCode)throws IOException, InterruptedException {
        if (specimenNo == null || specimenNo.isBlank() || patientId == null || patientId.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Collections.emptyList());
        }
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "currentSpecimenHistory");

        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        if (patientId != null) {
            uriBuilder.queryParam("patientId", patientId);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        if (sectionCode != null) {
            uriBuilder.queryParam("sectionCode", sectionCode);
        }

        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Current Specimen History Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Current Specimen Service returned status: {}", response.statusCode());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Collections.emptyList());
        }

        List<Map<String, Object>> clinicalHistory = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Current Specimen History response: {}", clinicalHistory);

        return ResponseEntity.ok(clinicalHistory);
    }

    @GetMapping("result-entry/clinicalHistoryList")
    public ResponseEntity<List<Map<String, Object>>> getClinicalTextCodeDescAndText(
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String languageId) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "clinicalHistoryList");

        if (sectionCode != null) {
            uriBuilder.queryParam("sectionCode", sectionCode);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }

        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Clinical History List Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Clinical History List Service returned status: {}", response.statusCode());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Collections.emptyList());
        }

        List<Map<String, Object>> clinicalHistoryList = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Clinical History List response: {}", clinicalHistoryList);

        return ResponseEntity.ok(clinicalHistoryList);
    }
    
    @GetMapping("result-entry/investigation/specimen-details")
	public ResponseEntity<Map<String, Object>> fetchSpecimenDetails(@RequestParam(required = false) String specimenNo,
			@RequestParam(required = false) String facilityId,
			@RequestParam(required = false) String applicationVersion,
			@RequestParam(required = false) String languageId) throws IOException, InterruptedException {

		 UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
		            .pathSegment("api", "result-entry", "investigation", "specimen-details");

		    if (specimenNo != null) uriBuilder.queryParam("specimenNo", specimenNo);
		    if (facilityId != null) uriBuilder.queryParam("facilityId", facilityId);
		    if (applicationVersion != null) uriBuilder.queryParam("applicationVersion", applicationVersion);
		    if (languageId != null) uriBuilder.queryParam("languageId", languageId);

		String url = uriBuilder.toUriString();
		log.info("Forwarding request to Specimen Details Service: {}", url);

		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
		if (response.statusCode() != HttpStatus.OK.value()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new HashMap<>() {
				{
					put("ErrorCode", String.valueOf(response.statusCode()));
					put("ErrorMessage", response.body());
				}
			});
		}

		Map<String, Object> specimenDetailsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {
		});
		log.info("Specimen Details response: {}", specimenDetailsResponse);

		return ResponseEntity.ok(specimenDetailsResponse);
	}

    @GetMapping("/display-previous-result")
    public ResponseEntity<Map<String, Object>> displayPrevResult(@RequestParam(required = false) String specimenNo) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "display-previous-result");
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNo", specimenNo);
        }
        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Investigation Details Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        List<Map<String, Object>> investigationDetailsResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Investigation Details response: {}", investigationDetailsResponse);
        return ResponseEntity.ok(Map.of("value", investigationDetailsResponse));
    }


    @GetMapping("/result-entry/past-numeric-results")
    public ResponseEntity<Map<String, Object>> getPastNumericResults(@RequestParam String patientId,
                                                                     @RequestParam String episodeType,
                                                                     @RequestParam String testCode,
                                                                     @RequestParam String sectionCode,
                                                                     @RequestParam String languageId,
                                                                     @RequestParam String facilityId) throws IOException, InterruptedException {

        if(patientId == null || patientId.isBlank() || episodeType == null || episodeType.isBlank() || testCode == null || testCode.isBlank() ||
                sectionCode == null || sectionCode.isBlank() || languageId == null || languageId.isBlank() || facilityId == null || facilityId.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("ErrorCode", "400", "ErrorMessage", "Missing required parameters"));
        }
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "past-numeric-results")
                .queryParam("patientId", patientId)
                .queryParam("episodeType", episodeType)
                .queryParam("testCode", testCode)
                .queryParam("sectionCode", sectionCode)
                .queryParam("languageId", languageId)
                .queryParam("facilityId", facilityId);
        String url = uriBuilder.toUriString();
        log.debug("Forwarding request to Past Numeric Results : {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(response.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from past numeric results API. Status code: {}, Body: {}", response.statusCode(), response.body());
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
                            "ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)
                    ));
        }
        Map<String, Object> pastNumericResults = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.debug("Past Numeric Results response: {}", pastNumericResults);
        return ResponseEntity.ok(pastNumericResults);
    }
    @GetMapping("/previousTestResults")
    public ResponseEntity<Map<String, Object>> getPreviousTestResult(
            @RequestParam("specimenNumber") String specimenNo,
            @RequestParam("patientId") String patientId,
            @RequestParam("facilityId") String facilityId,
            @RequestParam("languageId") String languageId,
            @RequestParam("sortDirection") String sortDirection) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "previousTestResults");
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNumber", specimenNo);
        }
        if (languageId != null) {
            uriBuilder.queryParam("patientId", patientId);
        }
        if(facilityId!=null){
            uriBuilder.queryParam("facilityId", facilityId);
        }
        if(languageId!=null){
            uriBuilder.queryParam("languageId", languageId);
        }
        if(sortDirection!=null){
            uriBuilder.queryParam("sortDirection", sortDirection);
        }
        String url = uriBuilder.toUriString();
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        Map<String, Object> resultTextCodeResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Result test code response: {}", resultTextCodeResponse);
        return ResponseEntity.ok(Map.of("value", resultTextCodeResponse));
    }
    
    @GetMapping("/previousTestResultsComments")
    public ResponseEntity<Map<String, Object>> getPreviousTestResultComments(
            @RequestParam("specimenNumber") String specimenNo,
            @RequestParam("patientId") String patientId,
            @RequestParam("facilityId") String facilityId,
            @RequestParam("languageId") String languageId,
            @RequestParam(value = "sortDirection", required = false) String sortDirection,
            @RequestParam("testCode") String testCode) throws IOException, InterruptedException {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "previousTestResultsComments");
        if (specimenNo != null) {
            uriBuilder.queryParam("specimenNumber", specimenNo);
        }
        if (languageId != null) {
            uriBuilder.queryParam("patientId", patientId);
        }
        if(facilityId!=null){
            uriBuilder.queryParam("facilityId", facilityId);
        }
        if(languageId!=null){
            uriBuilder.queryParam("languageId", languageId);
        }
        if(sortDirection!=null){
            uriBuilder.queryParam("sortDirection", sortDirection);
        }
        if(testCode!=null){
            uriBuilder.queryParam("testCode", testCode);
        }
        String url = uriBuilder.toUriString();
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
                        put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
                    }});
        }
        Map<String, Object>resultTextCodeResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Result test code response: {}", resultTextCodeResponse);
        return ResponseEntity.ok(resultTextCodeResponse);
    }

    @GetMapping("result-entry/IsSpecimenNumberExists")
    public ResponseEntity<Map<String, Object>> validateSpecimen(
            @RequestParam String specimenNumber,
            @RequestParam String facilityId,
            @RequestParam String sectionCode,
            @RequestParam String languageId,
            @RequestParam String userId) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "IsSpecimenNumberExists")
                .queryParam("specimenNumber", specimenNumber)
                .queryParam("facilityId", facilityId)
                .queryParam("sectionCode", sectionCode)
                .queryParam("languageId", languageId)
                .queryParam("userId", userId);

        String url = uriBuilder.toUriString();

        log.info("Forwarding request to Specimen Validation Service: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        // Parse response body
        Map<String, Object> responseBody = objectMapper.readValue(response.body(), new TypeReference<>() {});

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Specimen Validation Service returned error: {}", responseBody);
            return ResponseEntity
                    .status(response.statusCode())
                    .body(responseBody);
        }

        log.info("Specimen Validation response: {}", responseBody);
        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/resultEntry/graphPastNumericResult")
    public ResponseEntity<Map<String, Object>> getGraphPastNumericResult(@RequestParam String patientId,
                                                                         @RequestParam String episodeType,
                                                                         @RequestParam String testCode,
                                                                         @RequestParam String sex,
                                                                         @RequestParam String age,
                                                                         @RequestParam String sectionCode,
                                                                         @RequestParam String languageId,
                                                                         @RequestParam String facilityId) throws IOException, InterruptedException {

        if(patientId == null || patientId.isEmpty() || episodeType == null || episodeType.isEmpty() || testCode == null || testCode.isBlank() ||sex==null ||sex.isEmpty() ||age==null
                ||age.isEmpty()||
                sectionCode == null || sectionCode.isEmpty() || languageId == null || languageId.isEmpty() || facilityId == null || facilityId.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("ErrorCode", "400", "ErrorMessage", "Missing required parameters"));
        }
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "graphPastNumericResult")
                .queryParam("patientId", patientId)
                .queryParam("episodeType", episodeType)
                .queryParam("testCode", testCode)
                .queryParam("sex", sex)
                .queryParam("age", age)
                .queryParam("sectionCode", sectionCode)
                .queryParam("languageId", languageId)
                .queryParam("facilityId", facilityId);

        String url = uriBuilder.toUriString();
        log.info("Requesting Past Numeric Result API with URL: {}", url);

        HttpResponse<String> numericResult = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (numericResult.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from past numeric results API. Status code: {}, Body: {}",
                    numericResult.statusCode(), numericResult.body());

            Map<String, String> exceptionMessage = getExceptionMessage(numericResult.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "ErrorCode", exceptionMessage.getOrDefault(ErrorKeyWord.ERROR_CODE, "UNKNOWN_ERROR"),
                            "ErrorMessage", exceptionMessage.getOrDefault(ErrorKeyWord.ERROR_MESSAGE, "An unexpected error occurred")
                    ));
        }

        Map<String, Object> graphNumericResult = objectMapper.readValue(numericResult.body(), new TypeReference<>() {});
        log.info("Graph Numeric Result retrieved successfully: {}", graphNumericResult);

        return ResponseEntity.ok(graphNumericResult);
    }
    @GetMapping("/result-entry/text-code")
    public ResponseEntity<Map<String, Object>> getTextCodeForPreviousResult(@RequestParam String patientId,
                                                                            @RequestParam String specimenNo,
                                                                            @RequestParam String testCode,
                                                                            @RequestParam String groupTestCode,
                                                                            @RequestParam String operatingFacilityId) throws IOException, InterruptedException {

        if (patientId == null || patientId.isBlank() || specimenNo == null || specimenNo.isBlank() || testCode == null || testCode.isBlank() ||
                groupTestCode == null || groupTestCode.isBlank() || operatingFacilityId == null || operatingFacilityId.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("ErrorCode", "400", "ErrorMessage", "Missing required parameters"));
        }
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "text-code")
                .queryParam("patientId", patientId)
                .queryParam("specimenNo", specimenNo)
                .queryParam("testCode", testCode)
                .queryParam("groupTestCode", groupTestCode)
                .queryParam("operatingFacilityId", operatingFacilityId);
        String url = uriBuilder.toUriString();
        log.debug("Forwarding request to text-code API: {}", url);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from text-code API:. Status code: {}, Body: {}", response.statusCode(), response.body());
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
                            "ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)
                    ));
        }
        List<Map<String, Object>> fetchTextCodeList = objectMapper.readValue(response.body(), new TypeReference<>() {
        });
        log.debug("text-code API response: {}", fetchTextCodeList);
        return ResponseEntity.ok(Map.of("value", fetchTextCodeList));
    }
    @GetMapping("result-entry/user-marker")
	public ResponseEntity<List<Map<String, Object>>> getUserMarkerForSpecimen(
			@RequestParam(required = false) String facilityId, @RequestParam(required = false) String languageId)
			throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult()).pathSegment("api",
				"result-entry", "user-marker");

		if (facilityId != null) {
			uriBuilder.queryParam("facilityId", facilityId);
		}
		if (languageId != null) {
			uriBuilder.queryParam("languageId", languageId);
		}

		String url = uriBuilder.toUriString();
		log.info("Forwarding request to User Marker Service: {}", url);

		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
		if (response.statusCode() != HttpStatus.OK.value()) {
			log.error("Error response from User Marker Service: {}", response.body());
			return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
		}
		List<Map<String, Object>> userMarkerResponse = objectMapper.readValue(response.body(),
				new TypeReference<List<Map<String, Object>>>() {
				});
		log.info("User Marker response: {}", userMarkerResponse);
		return ResponseEntity.ok(userMarkerResponse);
    }
    
	@GetMapping("result-entry/modification-reason-code")
	public ResponseEntity<Map<String, Object>> getModificationReasonCodeDetails(
			@RequestParam("languageId") String languageId) throws IOException, InterruptedException {
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-entry", "modification-reason-code");
		if (languageId != null) {
			uriBuilder.queryParam("languageId", languageId);
		}
		String url = uriBuilder.toUriString();
		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE), "ErrorMessage",
							exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)));
		}
		Map<String, Object> resultTextCodeResponse = objectMapper.readValue(response.body(), new TypeReference<>() {
		});
		log.info("Result test code response: {}", resultTextCodeResponse);
		return ResponseEntity.ok(resultTextCodeResponse);
	}
	
	/* Note: Need to add more fields in future to construct image name */
	@PostMapping("result-entry/upload-image")
	public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam(required = false) String specimenNo,
			@RequestParam(required = false) String languageId, @RequestParam(required = false) String testCode,
			@RequestParam(required = false) String userId, @RequestParam("file") MultipartFile file)
			throws IOException, InterruptedException {

		if (userId == null || file == null || file.isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("ErrorMessage", "Missing required parameters: userId or file"));
		}

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-entry", "upload-image");

		if (specimenNo != null)
			uriBuilder.queryParam("specimenNo", specimenNo);
		if (languageId != null)
			uriBuilder.queryParam("languageId", languageId);
		if (testCode != null)
			uriBuilder.queryParam("testCode", testCode);
		if (userId != null)
			uriBuilder.queryParam("userId", userId);
		String finalUrl = uriBuilder.toUriString();
		MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
		body.add("file", new ByteArrayResource(file.getBytes()) {
			@Override
			public String getFilename() {
				return file.getOriginalFilename();
			}
		});

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.MULTIPART_FORM_DATA);

		HttpResponse<String> response = apiAdapter.forwardMultipartRequest(finalUrl, "POST", body, headers);
		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE), "ErrorMessage",
							exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)));
		}
		return ResponseEntity.ok(Map.of("data", response.body()));
	}
	
	@GetMapping("result-entry/get-images")
	public ResponseEntity<Map<String, Object>> getImages(@RequestParam(required = false) String specimenNo,
			@RequestParam(required = false) String languageId, @RequestParam(required = false) String userId)
			throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-entry", "get-images");

		if (specimenNo != null)
			uriBuilder.queryParam("specimenNo", specimenNo);
		if (languageId != null)
			uriBuilder.queryParam("languageId", languageId);
		if (userId != null)
			uriBuilder.queryParam("userId", userId);

		String url = uriBuilder.toUriString();

		HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE), "ErrorMessage",
							exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)));
		}
		return ResponseEntity.ok(Map.of("data", response.body()));
	}

	@DeleteMapping("result-entry/delete-image")
	public ResponseEntity<Map<String, Object>> deleteImage(@RequestParam(required = false) String userId,
			@RequestParam(required = false) String imageName) throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-entry", "delete-image");

		if (userId != null)
			uriBuilder.queryParam("userId", userId);
		if (imageName != null)
			uriBuilder.queryParam("imageName", imageName);

		String url = uriBuilder.toUriString();

		HttpResponse<String> response = apiAdapter.forwardRequest(url, "DELETE", null, Map.of());

		if (response.statusCode() != HttpStatus.OK.value()) {
			Map<String, String> exceptionMessage = getExceptionMessage(response.body());
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE), "ErrorMessage",
							exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)));
		}
		return ResponseEntity.ok(Map.of("message", response.body()));
	}

    @GetMapping("result-entry/informed-by")
    public ResponseEntity<List<Map<String, Object>>> getNotifyByUser(
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String languageId)
            throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult()).pathSegment("api",
                "result-entry", "informed-by");

        if (facilityId != null) {
            uriBuilder.queryParam("facilityId", facilityId);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }

        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Notify by user Service: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from Notify by user Service: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
        }
        List<Map<String, Object>> notifyByResponse = objectMapper.readValue(response.body(),
                new TypeReference<List<Map<String, Object>>>() {
                });
        log.info("Notify By User response: {}", notifyByResponse);
        return ResponseEntity.ok(notifyByResponse);
    }

    @GetMapping("result-entry/informed-to")
    public ResponseEntity<List<Map<String, Object>>> getNotifyToUser(
            @RequestParam(required = false) String languageId)
            throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult()).pathSegment("api",
                "result-entry", "informed-to");

        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }

        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Notify to user Service: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from Notify to user Service: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
        }
        List<Map<String, Object>> notifyByResponse = objectMapper.readValue(response.body(),
                new TypeReference<List<Map<String, Object>>>() {
                });
        log.info("Notify to User response: {}", notifyByResponse);
        return ResponseEntity.ok(notifyByResponse);
    }

    @GetMapping("result-entry/notify-text-codes")
    public ResponseEntity<List<Map<String, Object>>> getNotifyTextCodes(
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String languageId)
            throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult()).pathSegment("api",
                "result-entry", "notify-text-codes");

        if (sectionCode != null) {
            uriBuilder.queryParam("sectionCode", sectionCode);
        }

        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }

        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Notify text codes Service: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from Notify text codes Service: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
        }
        List<Map<String, Object>> notifyByResponse = objectMapper.readValue(response.body(),
                new TypeReference<List<Map<String, Object>>>() {
                });
        log.info("Notify text codes response: {}", notifyByResponse);
        return ResponseEntity.ok(notifyByResponse);
    }

    @GetMapping("result-entry/notify")
    public ResponseEntity<Map<String, Object>> getNotify(
            @RequestParam String languageId,
            @RequestParam(required = false) String dateFormat,
            @RequestParam String userId) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "notify")
                .queryParam("languageId", languageId)
                .queryParam("dateFormat", dateFormat)
                .queryParam("userId", userId);

        String url = uriBuilder.toUriString();
        log.info("Forwarding request to Notify Service: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        Map<String, Object> responseBody = objectMapper.readValue(response.body(), new TypeReference<>() {});

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Notify Service returned error: {}", responseBody);
            return ResponseEntity.status(response.statusCode()).body(responseBody);
        }

        log.info("Notify Service response: {}", responseBody);
        return ResponseEntity.ok(responseBody);
    }


    @PostMapping("result-entry/confirm-notify")
    public ResponseEntity<String> forwardConfirmNotify(
            @RequestBody Object notifyRecords,
            @RequestParam String languageId,
            @RequestParam(required = false) String dateTimeFormat) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "confirm-notify")
                .queryParam("languageId", languageId)
                .queryParam("dateTimeFormat", dateTimeFormat);

        String finalUrl = uriBuilder.toUriString();
        log.info("Forwarding request to Confirm Notify Service: {}", finalUrl);

        String requestBody = objectMapper.writeValueAsString(notifyRecords);

        Map<String, String> headers = Map.of("Content-Type", "application/json");

        HttpResponse<String> response = apiAdapter.forwardRequest(finalUrl, "POST", requestBody, headers);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Confirm Notify Service returned error: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body(response.body());
        }

        log.info("Confirm Notify Service response: {}", response.body());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("result-entry/request")
    public ResponseEntity<Map<String, Object>> forwardRequestSpecimen(
            @RequestBody Object requestWrapper) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "request");

        String finalUrl = uriBuilder.toUriString();
        log.info("Forwarding request to Request Specimen Service: {}", finalUrl);

        String requestBody = objectMapper.writeValueAsString(requestWrapper);

        Map<String, String> headers = Map.of("Content-Type", "application/json");

        HttpResponse<String> response = apiAdapter.forwardRequest(finalUrl, "POST", requestBody, headers);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Request Specimen Service returned error: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body(objectMapper.readValue(response.body(), Map.class));
        }

        Map<String, Object> responseBody = objectMapper.readValue(response.body(), Map.class);
        log.info("Request Specimen Service response: {}", responseBody);

        return ResponseEntity.ok(responseBody);
    }


    /**
     * Controller method to retrieve the Who Done It report.
     *
     * @param specimenNumber The specimen number for which the document is requested.
     * @param languageId     The language ID for localized messages.
     * @param userId         The ID of the user making the request.
     * @param facilityId     The facility ID where the specimen is processed.
     * @param sectionCode    The section code related to the specimen.
     * @return ResponseEntity containing the report link or an error message.
     * @throws IOException          If an I/O error occurs while processing.
     * @throws InterruptedException If the operation is interrupted.
     */
    @GetMapping("whoDoneItDocumentUrl")
    public ResponseEntity<String> getWhoDoneItReport(@RequestParam String specimenNumber,
                                                     @RequestParam String languageId,
                                                     @RequestParam String userId,
                                                     @RequestParam String facilityId,
                                                     @RequestParam String sectionCode)
            throws IOException, InterruptedException {



        // Validate inputs
        validateRequestParam(specimenNumber, "specimenNumber");
        validateRequestParam(languageId, "languageId");
        validateRequestParam(userId, "userId");
        validateRequestParam(facilityId, "facilityId");
        validateRequestParam(sectionCode, "sectionCode");


        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "whoDoneItDocumentUrl")
                .queryParam("specimenNumber", specimenNumber)
                .queryParam("languageId", languageId)
                .queryParam("userId", userId)
                .queryParam("facilityId", facilityId)
                .queryParam("sectionCode", sectionCode);

        String url = uriBuilder.toUriString();
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            log.error("Error fetching report: {}", httpResponse.body());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(httpResponse.body());
        }

        return ResponseEntity.ok(httpResponse.body());
    }
    
    @PostMapping("result-entry/save")
	public ResponseEntity<Object> setSaveTabforSpecimen(@RequestBody Object holdRequest) throws IOException,InterruptedException{
    	UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-hold-save", "specimen-save");

		String finalUrl = uriBuilder.toUriString();
		log.info("Forwarding request to Request Specimen Service: {}", finalUrl);
		String requestBody = null;
		objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
		if (null != holdRequest)
			requestBody = objectMapper.writeValueAsString(holdRequest);
		
		Map<String, String> headers = Map.of("Content-Type", "application/json");

		HttpResponse<String> response = apiAdapter.forwardRequest(finalUrl, "POST", requestBody, headers);

		if (response.statusCode() != HttpStatus.OK.value()) {
			log.warn("Request Specimen Service returned error: {}", response.body());
			return ResponseEntity.status(response.statusCode())
					.body(objectMapper.readValue(response.body(), Map.class));
		}

		Object responseBody = objectMapper.readValue(response.body(), Map.class);
		log.info("Request Specimen Service response: {}", responseBody);

		return ResponseEntity.ok(responseBody);
	}
    
	@PostMapping("result-entry/hold")
	public ResponseEntity<Object> setHoldTabforSpecimen(@RequestBody Object holdRequest)
			throws IOException, InterruptedException {
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "result-hold-save", "specimen-hold");

		String finalUrl = uriBuilder.toUriString();
		log.info("Forwarding request to Request Specimen Service: {}", finalUrl);
		String requestBody = null;
		objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
		if (null != holdRequest)
			requestBody = objectMapper.writeValueAsString(holdRequest);

		Map<String, String> headers = Map.of("Content-Type", "application/json");

		HttpResponse<String> response = apiAdapter.forwardRequest(finalUrl, "POST", requestBody, headers);

		if (response.statusCode() != HttpStatus.OK.value()) {
			log.warn("Request Specimen Service returned error: {}", response.body());
			return ResponseEntity.status(response.statusCode())
					.body(objectMapper.readValue(response.body(), Map.class));
		}

		Object responseBody = objectMapper.readValue(response.body(), Map.class);
		log.info("Request Specimen Service response: {}", responseBody);

		return ResponseEntity.ok(responseBody);
	}

    /**
     * Validates a request parameter to ensure it is not null or empty.
     *
     * @param paramValue The value of the parameter.
     * @param paramName  The name of the parameter (for logging and error messages).
     */
    private void validateRequestParam(String paramValue, String paramName) {
        if (paramValue == null || paramValue.trim().isEmpty()) {
            throw new RuntimeException(paramName + " cannot be null or empty.");
        }
    }

    @PostMapping("viewPrintDraftCopy")
    public ResponseEntity<String> getViewDraftCopyReport(@RequestBody Map<String, Object> requestWrapper)
            throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "viewPrintDraft");

        String url = uriBuilder.toUriString();
        String requestBody = objectMapper.writeValueAsString(requestWrapper);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", requestBody, Map.of("Content-Type", "application/json"));

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            log.error("Error fetching report: {}", httpResponse.body());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(httpResponse.body());
        }
        return ResponseEntity.ok(httpResponse.body());
    }



    @PostMapping("/compute-and-validate")
    public ResponseEntity<Map<String, Object>> computeAndValidate(@RequestBody Map<String, Object> validationRequestDTO) throws IOException, ParseException, InterruptedException {
        log.info("Received request for computeAndValidate with payload: {}", validationRequestDTO);
        String uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "result-entry", "compute-and-validate")
                .toUriString();
        log.info("Constructed URI: {}", uriBuilder);
        String requestBody = objectMapper.writeValueAsString(validationRequestDTO);
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        log.info("Sending request to external API with payload: {}", requestBody);
        HttpResponse<String> response = apiAdapter.forwardRequest(uriBuilder, "POST", requestBody, headers);
        log.info("Received response with status code: {}", response.statusCode());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Request failed with status code: {} and response body: {}", response.statusCode(), response.body());
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
            errorResponse.put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
            log.error("Returning error response: {}", errorResponse);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        Map<String, Object> computeAndValidateResponse = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Successfully processed response: {}", computeAndValidateResponse);
        return ResponseEntity.ok(Map.of("value", computeAndValidateResponse));
    }





}