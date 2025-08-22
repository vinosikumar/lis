package com.health.apigateway.controller;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import com.health.apigateway.exception.ErrorKeyWord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller class to handle Acknowledge-related requests via the API Gateway.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class AcknowledgeController {
    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;
    @Autowired
    private ApiEndpoints apiEndpoints;
    /**
     * Forward POST request to Acknowledge Microservice
     */
    @PostMapping("/acknowledge/verify")
    public ResponseEntity<Map<String, String>>  forwardCommitForm(@RequestBody Map<String, Object> verifyRequest)
            throws IOException, InterruptedException {

        String url = String.format("%sapi/acknowledge/commit", apiEndpoints.getAcknowledge());
        log.info("Forwarding request for Acknowledge service URL: {}", url);

        Map<String, String> headers = Map.of("Content-Type", "application/json");
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "POST", objectMapper.writeValueAsString(verifyRequest), headers);
        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", String.valueOf(response.statusCode()));
                        put("ErrorMessage", response.body());
                    }});
        }
        log.info("Acknowledge Response: {}", response.body());
        Map<String, String> responseBody = new HashMap<>(){{
            put("message", response.body());
        }};

        return ResponseEntity.ok(responseBody);
    }
    /**
     * Retrieves a list of specimens for acknowledge and verify.
     *
     * @param facilityId      the facility ID.
     * @param userId          the user ID.
     * @param sectionCode     the section code.
     * @param performSiteCode the perform site code.
     * @param languageId      the language ID for localization.
     * @param page            the page number for pagination (default is 0).
     * @param size            the number of records per page (default is 10).
     * @param sort            the field to sort by (default is "PATIENT_ID").
     * @return a ResponseEntity containing a list of specimens or an error message in case of failure.
     *
     * This method forwards the request to the registration service, fetches the specimen data,
     * and returns the response.
     */


    @GetMapping("/acknowledge-and-verify/{facilityId}/{userId}/{sectionCode}/{performSiteCode}/{languageId}")
    public ResponseEntity<Map<String, Object>> getAllSpecimensForAcknowledgeAndVerify(
            @PathVariable("facilityId") String facilityId,
            @PathVariable("userId") String userId,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("performSiteCode") String performSiteCode,
            @PathVariable("languageId") String languageId,
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String sort) throws IOException, InterruptedException {

        String queryParams = String.format("?page=%d&size=%d&sort=%s", page, size, sort);

        String url = String.format("%sapi/acknowledge/acknowledge-and-verify/%s/%s/%s/%s/%s%s",
                apiEndpoints.getAcknowledge(), facilityId, userId, sectionCode, performSiteCode, languageId, queryParams);
        log.info("Enter the Patient service {}", url);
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
        Map<String, Object> referralResults = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.info("Specimen List response {} ", referralResults);
        return ResponseEntity.ok(referralResults);
    }

    /**
     * Retrieves specimen details for acknowledgment and verification.
     *
     * <p>This method forwards a GET request to the specified URL endpoint and retrieves
     * the specimen details in a map format. The response is parsed into a Map object
     * and returned as a ResponseEntity.</p>
     *
     * @param specimenNumber the unique identifier of the specimen
     * @param facilityId the ID of the facility where the specimen is processed
     * @param languageId the language ID for localization
     * @param performSiteCode the code of the site performing the operation
     * @param categoryNumber the category number of the specimen
     * @return a ResponseEntity containing the specimen details as a Map
     * @throws IOException if an I/O error occurs while forwarding the request or reading the response
     * @throws InterruptedException if the request is interrupted during execution
     */


    @GetMapping("specimenDetailsForAckAndVerify/{specimenNumber}/{sectionCode}/{facilityId}/{languageId}/{performSiteCode}/{categoryNumber}/{userId}")
    public ResponseEntity<Map<String, Object>> getSpecimenDetailsForAckAndVerify(
            @PathVariable("specimenNumber") String specimenNumber,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("facilityId") String facilityId,
            @PathVariable("languageId") String languageId,
            @PathVariable("performSiteCode") String performSiteCode,
            @PathVariable("categoryNumber") String categoryNumber,
            @PathVariable("userId") String userId) throws IOException, InterruptedException {


        // Construct the URL and forward the request to the service
        String url = String.format("%sapi/acknowledge/specimenDetailsForAckAndVerify/%s/%s/%s/%s/%s/%s/%s",
                apiEndpoints.getAcknowledge(), specimenNumber, sectionCode, facilityId, languageId, performSiteCode, categoryNumber, userId);

        log.info(" Enter the acknowledge service {}", url);

        // Make the GET request and capture the response
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        // Check if the response is not OK (status code != 200)
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            // Convert the error response to a Map if it's not OK
            Map<String, Object> errorResponse = objectMapper.readValue(httpResponse.body(), Map.class);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        // Process the response if the status code is OK (200)
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), Map.class);
        log.info("Specimen details response {}", responseMap);
        return ResponseEntity.ok(responseMap);

    }


    @GetMapping("getCategoryYear")
    public ResponseEntity<Map<String, String>> getCategoryYear(
        @RequestParam String categoryCode,
        @RequestParam String sectionCode,
        @RequestParam String languageId,
        @RequestParam String facilityId) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getAcknowledge())
            .pathSegment("api", "acknowledge", "getCategoryYear");
        if (categoryCode != null) {
            uriBuilder.queryParam("categoryCode", categoryCode);
        }
        if (sectionCode != null) {
            uriBuilder.queryParam("sectionCode", sectionCode);
        }
        if (languageId != null) {
            uriBuilder.queryParam("languageId", languageId);
        }
        if (facilityId != null) {
            uriBuilder.queryParam("facilityId", facilityId);
        }
        String url = uriBuilder.toUriString();

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> errorMessage = getExceptionMessage(httpResponse.body());
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorMessage);
        }

        Map<String, String> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("acknowledge response: {}", responseMap);

        return ResponseEntity.ok(responseMap);
    }

    // Helper method to parse the exception message into a Map
    private Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
        return objectMapper.readValue(responseBody, new TypeReference<>() {});
    }



}
