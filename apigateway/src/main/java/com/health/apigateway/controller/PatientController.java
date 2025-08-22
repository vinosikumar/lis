package com.health.apigateway.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import jakarta.validation.Path;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Controller class to handle patient-related requests via the API Gateway.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class PatientController {

    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;
    @Autowired
    private ApiEndpoints apiEndpoints;

    /**
     * Forwards the request to the Patient service to fetch patient details.
     *
     * @param patientId      ID of the patient.
     * @param patientClass   Class of the patient.
     * @param orderId        Order ID.
     * @param facilityId     Facility ID.
     * @param consultantCode Consultant code.
     * @param languageId     Language ID.
     * @return ResponseEntity with the patient details in a Map format.
     */
    @GetMapping("/patient/patient-details/{patientId}/{patientClass}/{orderId}/{facilityId}/{consultantCode}/{languageId}")
    public ResponseEntity<Map<String, Object>> forwardGetPatientDetails(@PathVariable String patientId,
                                                                        @PathVariable String patientClass,
                                                                        @PathVariable String facilityId,
                                                                        @PathVariable String consultantCode,
                                                                        @PathVariable String languageId,
                                                                        @PathVariable String orderId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/patient-details/%s/%s/%s/%s/%s/%s", apiEndpoints.getPatient(), patientId, patientClass, orderId, facilityId, consultantCode, languageId);
        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Patient response: {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch marital status.
     *
     * @return ResponseEntity with the name prefix in a Map format.
     */
    @GetMapping("/name-prefix")
    public ResponseEntity<Map<String, Object>> getNamePrefix() throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/name-prefix", apiEndpoints.getPatient());
        log.info("Enter Name Prefix Service with URL: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        log.info("Response from Name Prefix Service: {}", httpResponse.body());
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch birthplaces.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the birthplaces in a Map format.
     */
    @GetMapping("/birthPlaces")
    public ResponseEntity<Map<String, Object>> getBirthPlaces(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/birth-details?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info(" Entering Patient Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info(" Patient Service response: {}", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch active languages.
     *
     * @return ResponseEntity with the active languages in a Map format.
     */
    @GetMapping("/languages")
    public ResponseEntity<Map<String, Object>> getActiveLanguages() throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/language", apiEndpoints.getPatient());
        log.info("Enter Language Service with URL: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        log.info("Response from Language Service: {}", httpResponse.body());
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch marital status.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the marital status in a Map format.
     */
    @GetMapping("/patient/marital-status")
    public ResponseEntity<Map<String, Object>> forwardGetMaritalStatus(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/marital-status?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Marital Status service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Marital Status response {} ", responseMap);
        return ResponseEntity.ok(responseMap);

    }

    /**
     * Forwards the request to the Patient service to fetch category codes.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the category codes in a Map format.
     */
    @GetMapping("/patient/category-code")
    public ResponseEntity<Map<String, Object>> forwardGetCategoryCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/category-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Category Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(),new TypeReference<>() {});
        log.info("Category Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch country codes.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the country codes in a Map format.
     */
    @GetMapping("/patient/country-code")
    public ResponseEntity<Map<String, Object>> forwardGetCountryCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/country-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Country Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Country Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch race codes.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the race codes in a Map format.
     */
    @GetMapping("/patient/race-code")
    public ResponseEntity<Map<String, Object>> forwardGetRaceCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/race-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Race Code service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Race Code response: {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch religion codes.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the religion codes in a Map format.
     */
    @GetMapping("/patient/religion-code")
    public ResponseEntity<Map<String, Object>> forwardGetReligionCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/religion-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Religion Code service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Religion Code response: {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch ethnicity codes.
     *
     * @param languageId Language ID.
     * @return ResponseEntity with the ethnicity codes in a Map format.
     */
    @GetMapping("/patient/ethnicity-code")
    public ResponseEntity<Map<String, Object>> forwardGetEthnicityCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/ethnic-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the ethnic Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("ethnic Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }


    /**
     * Forwards the request to the Patient service to fetch area codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the area codes in a Map format.
     */
    @GetMapping("/patient/area-code")
    public ResponseEntity<Map<String, Object>> forwardGetAreaCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/area-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Area Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Area Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch town codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the town codes in a Map format.
     */
    @GetMapping("/patient/town-code")
    public ResponseEntity<Map<String, Object>> forwardGetTownCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/town-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Town Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Town Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch region codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the region codes in a Map format.
     */
    @GetMapping("/patient/region-code")
    public ResponseEntity<Map<String, Object>> forwardGetRegionCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/region-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Region Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Region Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch postal codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the postal codes in a Map format.
     */
    @GetMapping("/patient/postal-code")
    public ResponseEntity<Map<String, Object>> forwardGetPostalCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/postal-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Postal Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Postal Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch relationship codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the relationship codes in a Map format.
     */
    @GetMapping("/patient/relationship-code")
    public ResponseEntity<Map<String, Object>> forwardGetRelationshipCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/relationship-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Relationship Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Relationship Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch occupation class codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the occupation class codes in a Map format.
     */
    @GetMapping("/patient/occupation-class-code")
    public ResponseEntity<Map<String, Object>> forwardGetOccupationClassCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/occupation-class-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Occupation Class Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Occupation Class Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch occupation codes.
     *
     * @param languageId The language ID.
     * @return ResponseEntity containing the occupation codes in a Map format.
     */
    @GetMapping("/patient/occupation-code")
    public ResponseEntity<Map<String, Object>> forwardGetOccupationCode(@RequestParam String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/occupation-code?languageId=%s", apiEndpoints.getPatient(), languageId);
        log.info("Entering the Occupation Code service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Occupation Code response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards the request to the Patient service to fetch referrals.
     *
     * @param languageId The language ID.
     * @param moduleId   The module ID.
     * @return ResponseEntity containing a list of referrals in a Map format.
     */
    @GetMapping("/patient/referrals")
    public ResponseEntity<List<Map<String, Object>>> forwardGetReferralList(
        @RequestParam String languageId,
        @RequestParam String moduleId
    ) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/referrals?languageId=%s&moduleId=%s", apiEndpoints.getPatient(), languageId, moduleId);
        log.info("Entering the Referrals service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(
                    new HashMap<>() {{
                        put("ErrorCode", httpResponse.statusCode());
                        put("ErrorMessage", httpResponse.body());
                    }}
                ));
        }
        List<Map<String, Object>> referralResults = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Referral List response: {} ", referralResults);
        return ResponseEntity.ok(referralResults);
    }


    /**
     * Forwards a GET request to fetch all external patients with optional query parameters.
     *
     * @param languageId an optional query parameter specifying the language ID to filter the patients.
     * @param inActive   an optional query parameter to filter patients based on their active status.
     * @param suspended  an optional query parameter to filter patients based on their suspended status.
     * @param deceased   an optional query parameter to filter patients based on their deceased status.
     * @return a ResponseEntity containing a list of external patients as objects or an empty list if an error occurs.
     */
    @GetMapping("/external-patient/all")
    public ResponseEntity<Map<String, Object>> forwardGetAllPersons(
        @RequestParam(value = "languageId", required = false) String languageId,
        @RequestParam(value = "inActive", required = false) String inActive,
        @RequestParam(value = "suspended", required = false) String suspended,
        @RequestParam(value = "deceased", required = false) String deceased,
        @RequestParam(value = "searchFilter", required = false) String searchFilter,
        @RequestParam(required = false) int page,
        @RequestParam(required = false) int size,
        @RequestParam(required = false) String sort) throws IOException, InterruptedException {

        StringBuilder urlBuilder = new StringBuilder(apiEndpoints.getPatient() + "api/external-patient/all?");
        if (searchFilter != null) urlBuilder.append("searchFilter=").append(searchFilter).append("&");
        if (languageId != null) urlBuilder.append("languageId=").append(languageId).append("&");
        if (inActive != null) urlBuilder.append("inActive=").append(inActive).append("&");
        if (suspended != null) urlBuilder.append("suspended=").append(suspended).append("&");
        if (deceased != null) urlBuilder.append("deceased=").append(deceased).append("&");
        urlBuilder.append("page=").append(page).append("&");
        urlBuilder.append("size=").append(size).append("&");
        urlBuilder.append("sort=").append(sort).append("&");

        String url = urlBuilder.toString().replaceAll("&$", ""); // Remove trailing '&' if present

        log.info("Forwarding request to fetch all external patients: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        if (responseMap.isEmpty()) {
            log.warn("No external patients found with the provided filters.");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forwards a request to search for external patients based on the provided search parameters.
     * The method constructs a URL with encoded query parameters, forwards it to the external
     * patient search API, and returns the parsed response.
     *
     * @param searchParams a map containing the search parameters as key-value pairs.
     *                     The keys and values are expected to represent query parameters
     *                     in the external search endpoint.
     * @return a ResponseEntity containing a list of external patient objects if the request
     * is successful, or an empty list with a 500 status code if an error occurs.
     */

    @GetMapping("external-patient/search")
    public ResponseEntity<List<Object>> forwardSearchExternalPatients(
        @RequestParam Map<String, String> searchParams) throws IOException, InterruptedException {
        String url = String.format("%sapi/external-patient/search?%s",
            apiEndpoints.getPatient(),
            searchParams.entrySet().stream()
                .map(entry -> entry.getKey() + "=" +
                    URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8)
                        .replace("+", "%20") // Replace '+' (space) with '%20'
                        .replace("%2C", "%2C")) // Ensure ',' is '%2C'
                .collect(Collectors.joining("&")));

        log.info("Forwarding request to search external patients: {}", url);
        // Forward the request and parse the response
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(httpResponse.body()));
        }
        List<Object> responseList = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        return ResponseEntity.ok(responseList);
    }


    /**
     * Handles the forwarding of an advanced search request for external patients to an external service.
     * This method receives search criteria, forwards the request to an external service, and returns the
     * response as a list of results.
     *
     * @param searchCriteria a map containing the search parameters and their corresponding values to be used
     *                       for the advanced search.
     * @return a ResponseEntity containing a list of objects representing the search results if successful,
     * or an empty list with a 500 status code in case of errors or exceptions.
     */
    @PostMapping("external-patient/advanced-search")
    public ResponseEntity<Map<String, Object>> forwardAdvancedSearch(@RequestBody Map<String, Object> searchCriteria,
                                                                     @RequestParam(required = false) int page,
                                                                     @RequestParam(required = false) int size,
                                                                     @RequestParam(required = false) String sort) throws IOException, InterruptedException {
        String url = String.format("%sapi/external-patient/advanced-search?page=%d&size=%d&sort=%s", apiEndpoints.getPatient(), page, size, sort);
        log.info("Forwarding request for advanced search with criteria: {}", searchCriteria);
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", objectMapper.writeValueAsString(searchCriteria), headers);
        log.info("Raw response from external service: {}", httpResponse.body());
        Map<String, Object> responseList = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        if (responseList.isEmpty()) {
            log.warn("No external patients found with the provided filters.");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(responseList);
    }


    /**
     * Forwards a request to retrieve details of a person identified by the given person ID.
     *
     * @param personId   The ID of the person whose details are to be retrieved.
     * @param languageId An optional parameter specifying the language ID for the response. If not provided, the default language will be used.
     * @return A ResponseEntity containing a map with the person's details on success, or an error message in case of failure.
     */
    @GetMapping("external-patient/{personId}")
    public ResponseEntity<Map<String, Object>> forwardGetPersonDetails(@PathVariable String personId,
                                                                       @RequestParam(value = "languageId", required = false) String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/external-patient/%s?languageId=%s", apiEndpoints.getPatient(), personId, languageId);
        log.info("Forwarding request to get details for person ID: {}", personId);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Controller method to fetch referral patient details from an external API.
     *
     * @param patientId  The unique identifier for the patient.
     * @param languageId The language preference identifier.
     * @param sourceType The type of source requesting the details.
     * @param facilityId The identifier of the facility requesting the details.
     * @return A ResponseEntity containing the referral patient details as a map if successful,
     * or an error message if an exception occurs.
     */
    @GetMapping("/referralPatientDetails/{patientId}/{languageId}/{sourceType}/{facilityId}/{applicationVersion}/{specimenNumber}/{sectionCode}")
    public ResponseEntity<Map<String, Object>> getReferralPatientDetails(@PathVariable String patientId,
                                                                         @PathVariable String languageId,
                                                                         @PathVariable String sourceType,
                                                                         @PathVariable String facilityId,
                                                                         @PathVariable String applicationVersion,
                                                                         @PathVariable String specimenNumber,
                                                                         @PathVariable String sectionCode
    ) throws IOException, InterruptedException {
        String url = String.format("%sapi/external-patient/referralPatientDetails/%s/%s/%s/%s/%s/%s/%s", apiEndpoints.getPatient(), patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);
        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(),new TypeReference<>() {});
        log.info("Patient response: {}", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Controller method to fetch specimen code and description based on the provided language ID and test code.
     *
     * @param languageId The language preference identifier.
     * @param testCode   The unique identifier for the test.
     * @return A ResponseEntity containing a list of maps with specimen code and description if successful,
     * or an error message in case of an exception.
     */

    @GetMapping("/specimenCodeAndDescription/{languageId}/{testCode}")
    public ResponseEntity<List<Map<String, String>>> getSpecimenTypeAndDescription(@PathVariable String languageId,
                                                                                   @PathVariable String testCode) throws IOException, InterruptedException {
        String url = String.format("%sapi/external-patient/specimenCodeAndDescription/%s/%s",
            apiEndpoints.getPatient(), languageId, testCode);
        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(
                    new HashMap<>() {{
                        put("ErrorCode", String.valueOf(httpResponse.statusCode()));
                        put("ErrorMessage", httpResponse.body());
                    }}
                ));
        }
        List<Map<String, String>> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Patient response: {}", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Controller method to fetch doctor details based on various parameters.
     *
     * @param facilityId          The identifier for the facility making the request.
     * @param parameterFacilityId The identifier for the facility used as a parameter.
     * @param orderedFacilityId   The identifier for the facility where the order was placed.
     * @param languageId          The language preference identifier.
     * @param sourceType          The type of source requesting the details.
     * @param sourceCode          The code of the source requesting the details.
     * @param episodeType         The type of episode for which the details are being fetched.
     * @return A ResponseEntity containing a list of doctor details as Object arrays if successful,
     * or an error message in case of an exception.
     */


    @GetMapping("/doctorData/{facilityId}/{parameterFacilityId}/{orderedFacilityId}/{languageId}/{sourceType}/{sourceCode}/{episodeType}")
    public ResponseEntity<List<Map<String, Object>>> getDoctorDetailsLOV(@PathVariable String facilityId,
                                                                         @PathVariable String parameterFacilityId,
                                                                         @PathVariable String orderedFacilityId,
                                                                         @PathVariable String languageId,
                                                                         @PathVariable String sourceType,
                                                                         @PathVariable String sourceCode,
                                                                         @PathVariable String episodeType) throws IOException, InterruptedException {
        String url = String.format("%sapi/external-patient/doctorData/%s/%s/%s/%s/%s/%s/%s",
            apiEndpoints.getPatient(), facilityId, parameterFacilityId, orderedFacilityId, languageId, sourceType, sourceCode, episodeType);
        log.info("Enter the Patient service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(
                    new HashMap<>() {{
                        put("ErrorCode", httpResponse.statusCode());
                        put("ErrorMessage", httpResponse.body());
                    }}
                ));
        }
        List<Map<String, Object>> referralResults = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Referral List response {} ", referralResults);
        return ResponseEntity.ok(referralResults);
    }

    /**
     * API Gateway to forward the new patient details to the patient service.
     *
     * @param newPatientRequestWrapper the object containing the details of the patient to be saved.
     * @return a {@link ResponseEntity} containing a success message indicating that the patient details were saved successfully.
     */
    @PostMapping("/save-new-patient-details")
    public ResponseEntity<String> savePatientDetails(@RequestBody Object newPatientRequestWrapper,@RequestParam(required = false) String languageId) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/save-new-patient-details?languageId=%s", apiEndpoints.getPatient(),languageId);
        log.info("Enter the Patient service {}", url);
        // Convert the request object to JSON for the API call
        String requestBody = objectMapper.writeValueAsString(newPatientRequestWrapper);

        // Forward the request using apiAdapter
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", requestBody, headers);
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("New Patient response: {}", httpResponse.body());

        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Handles GET requests to fetch the encounter lists for a patient.
     *
     * @param patientId   the ID of the patient for whom encounters are to be fetched
     * @param facilityId  the ID of the facility where the encounters occurred
     * @param languageId  the language preference for the data (e.g., localization)
     * @param page        the page number for pagination (default is 0 if not provided)
     * @param size        the size of each page for pagination (default is 10 if not provided)
     * @param sort        the sorting criteria (e.g., "fieldName,asc" or "fieldName,desc"); optional
     * @return a ResponseEntity containing the list of encounters as a JSON object, or an error message in case of failure
     */


    @GetMapping("encounterLists/{patientId}/{facilityId}/{languageId}")
    public ResponseEntity<Map<String, Object>> getEncounterLists(
            @PathVariable String patientId,
            @PathVariable String facilityId,
            @PathVariable String languageId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) throws IOException, InterruptedException {

        Pattern pattern = Pattern.compile("^[A-Za-z0-9]+$");

        if (!pattern.matcher(patientId).matches()) {
            throw new NumberFormatException("RL1037: Invalid Patient Number");
        }
        String queryParams = String.format("?page=%d&size=%d&sort=%s", page, size, sort);
        String url = String.format("%sapi/patient/encounterLists/%s/%s/%s%s",
                apiEndpoints.getPatient(), patientId, facilityId, languageId, queryParams);

        log.info("Forwarding request to Patient service: {}", url);

        // Forward the request to the patient service
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            // Handle error response from the patient service
            Map<String, Object> errorMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("errorCode").toString() + ": " + errorMap.get("message").toString();
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "ErrorCode", httpResponse.statusCode(),
                            "ErrorMessage", errorMessage
                    ));
        }

        // Parse the response body as a Map containing paginated data
        Map<String, Object> paginatedResponse = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Encounter List response from Patient service: {}", paginatedResponse);

        return ResponseEntity.ok(paginatedResponse);
    }



    /**
     * Handles GET requests to select referral information based on various path parameters.
     * It constructs a URL to forward the request to a patient service, processes the response,
     * and returns the response as a Map.
     *
     * @param patientId The unique identifier for the patient.
     * @param episodeType The type of the episode (e.g., inpatient, outpatient).
     * @param episodeId The unique identifier for the episode.
     * @param visitId The unique identifier for the visit.
     * @param facilityId The unique identifier for the healthcare facility.
     * @param performSiteCode The code representing the site where the procedure was performed.
     * @param languageId The language ID for the response.
     * @param specimenNumber The unique specimen number.
     * @param applicationVersion The version of the application making the request.
     * @return A ResponseEntity containing a Map of the response data, or an error message if an exception occurs.
     * @throws IOException If an I/O error occurs while processing the response.
     * @throws InterruptedException If the thread is interrupted during the process.
     */

    @GetMapping("/selectReferral/{patientId}/{episodeType}/{episodeId}/{visitId}/{facilityId}/{performSiteCode}/{languageId}/{specimenNumber}/{applicationVersion}/{sectionCode}")
    public ResponseEntity<Map<String, Object>> selectReferral(@PathVariable String patientId,
                                                              @PathVariable String episodeType,
                                                              @PathVariable String episodeId,
                                                              @PathVariable String visitId,
                                                              @PathVariable String facilityId,
                                                              @PathVariable String performSiteCode,
                                                              @PathVariable String languageId,
                                                              @PathVariable String specimenNumber,
                                                              @PathVariable String applicationVersion,
                                                              @PathVariable String sectionCode
    ) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/selectReferral/%s/%s/%s/%s/%s/%s/%s/%s/%s/%s", apiEndpoints.getPatient(), patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion,sectionCode);
        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Patient response: {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Handles GET requests to fetch perform site code and description information based on various path parameters.
     * It constructs a URL to forward the request to a patient service, processes the response,
     * and returns the response as a Map.
     *
     * @param facilityId The unique identifier for the healthcare facility.
     * @param languageId The language ID for the response.
     * @param userId The unique identifier for the user making the request.
     * @param sectionCode The section code for which the perform site details are requested.
     * @return A ResponseEntity containing a Map of the response data, or an error message if an exception occurs.
     * @throws IOException If an I/O error occurs while processing the response.
     * @throws InterruptedException If the thread is interrupted during the process.
     */

    @GetMapping("/performSiteCodeAndDescription/{facilityId}/{languageId}/{userId}/{sectionCode}")
    public ResponseEntity<?>  getPerformSite(@PathVariable String facilityId,
                                                              @PathVariable String languageId,
                                                              @PathVariable String userId,
                                                              @PathVariable String sectionCode
    ) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/performSiteCodeAndDescription/%s/%s/%s/%s", apiEndpoints.getPatient(), facilityId, languageId, userId, sectionCode);
        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", httpResponse.statusCode());
                        put("ErrorMessage", httpResponse.body());
                    }});
        }
        List<Map<String, Object>> responseList = objectMapper.readValue(
                httpResponse.body(), new TypeReference<List<Map<String, Object>>>() {});
        log.info("Patient response: {} ", responseList);
        return ResponseEntity.ok(responseList);
    }

    /**
     * Handles GET requests to fetch external patient details based on various path parameters.
     * It constructs a URL to forward the request to a patient service, processes the response,
     * and returns the response as a Map.
     *
     * @param patientId          The unique identifier for the patient.
     * @param languageId         The language ID for the response.
     * @param sourceType         The source type from which the patient details are requested.
     * @param facilityId         The unique identifier for the healthcare facility.
     * @param applicationVersion The version of the application making the request.
     * @param specimenNumber     The unique specimen number.
     * @param sectionCode        the section code
     * @return A ResponseEntity containing a Map of the response data, or an error message if an exception occurs.
     * @throws IOException          If an I/O error occurs while processing the response.
     * @throws InterruptedException If the thread is interrupted during the process.
     */
    @GetMapping("/externalPatientDetails/{patientId}/{languageId}/{sourceType}/{facilityId}/{applicationVersion}/{specimenNumber}/sectionCode")
    public ResponseEntity<Map<String, Object>> patientDetails( @PathVariable String patientId,
                                                               @PathVariable String languageId,
                                                               @PathVariable String sourceType,
                                                               @PathVariable String facilityId,
                                                               @PathVariable String applicationVersion,
                                                               @PathVariable String specimenNumber,
                                                               @PathVariable String sectionCode
    ) throws IOException, InterruptedException {
        String url = String.format("%sapi/patient/externalPatientDetails/%s/%s/%s/%s/%s/%s/%s", apiEndpoints.getPatient(), patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);
        log.info(" Enter the Patient service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new HashMap<>() {{
                        put("ErrorCode", httpResponse.statusCode());
                        put("ErrorMessage", httpResponse.body());
                    }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Patient response: {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Handles GET requests to fetch encounter lists filtered by doctor name based on various path parameters.
     * It constructs a URL to forward the request to a patient service, processes the response,
     * and returns the encounter list as a List of Maps. Pagination is supported via page and size query parameters.
     *
     * @param facilityId The unique identifier for the healthcare facility.
     * @param patientId The unique identifier for the patient.
     * @param languageId The language ID for the response.
     * @param doctorName The name of the doctor to filter encounters by.
     * @param page The page number for pagination (default is 0).
     * @param size The size of each page (default is 10).
     * @return A ResponseEntity containing a List of Maps with encounter data, or an error message if an exception occurs.
     * @throws IOException If an I/O error occurs while processing the response.
     * @throws InterruptedException If the thread is interrupted during the process.
     */

    @GetMapping("/filterByDoctorName/{facilityId}/{patientId}/{languageId}/{doctorName}")
    public ResponseEntity<Map<String, Object>> getEncounterListsByDoctorName( @PathVariable String facilityId,
                                                                                    @PathVariable String patientId,
                                                                                    @PathVariable String languageId,
                                                                                    @PathVariable String doctorName,
                                                                                    @RequestParam(required = false) Integer page,
                                                                                    @RequestParam(required = false) Integer size,
                                                                                    @RequestParam(required = false) String sort) throws IOException, InterruptedException {

        doctorName = URLEncoder.encode(doctorName.trim().toLowerCase(), StandardCharsets.UTF_8).replace("+", "%20");
        String queryParams = String.format("?page=%d&size=%d&sort=%s", page, size, sort);

        String url = String.format("%sapi/patient/filterByDoctorName/%s/%s/%s/%s%s",
                apiEndpoints.getPatient(), facilityId, patientId, languageId, doctorName, queryParams);
        log.info("Enter the Patient service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, Object> errorMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("errorCode").toString() + ": " + errorMap.get("message").toString();
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "ErrorCode", httpResponse.statusCode(),
                            "ErrorMessage", errorMessage
                    ));
        }
        Map<String, Object> filteredEncounters = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Encounter List response: {} ", filteredEncounters);
        return ResponseEntity.ok(filteredEncounters);
    }


    /**
     * Handles GET requests to fetch order lists for a specific patient encounter based on various path parameters.
     * It constructs a URL to forward the request to a patient service, processes the response,
     * and returns the order list as a List of Maps. Pagination and sorting are supported via query parameters.
     *
     * @param patientId The unique identifier for the patient.
     * @param facilityId The unique identifier for the healthcare facility.
     * @param applicationVersion The version of the application making the request.
     * @param orderTypeCode The code for the order type to filter the results.
     * @param page The page number for pagination (default is 0).
     * @param size The size of each page (default is 10).
     * @param sort The sorting order for the results (optional).
     * @return A ResponseEntity containing a List of Maps with order data, or an error message if an exception occurs.
     * @throws IOException If an I/O error occurs while processing the response.
     * @throws InterruptedException If the thread is interrupted during the process.
     */
    @GetMapping("/orderListByEncounter/{patientId}/{facilityId}/{applicationVersion}/{orderTypeCode}")
    public ResponseEntity<Map<String, Object>> getOrderListsForEncounter(  @PathVariable String patientId,
                                                                                 @PathVariable String facilityId,
                                                                                 @PathVariable String applicationVersion,
                                                                                 @PathVariable String orderTypeCode,
                                                                                 @RequestParam(required = false ) int page,
                                                                                 @RequestParam(required = false ) int size,
                                                                                 @RequestParam(required = false) String sort) throws IOException, InterruptedException {
        String queryParams = String.format("?page=%d&size=%d&sort=%s", page, size, sort);
        String url = String.format("%sapi/patient/orderListByEncounter/%s/%s/%s/%s%s",
                apiEndpoints.getPatient(), patientId, facilityId, applicationVersion, orderTypeCode, queryParams);
        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, Object> errorMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("errorCode").toString() + ": " + errorMap.get("message").toString();

            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "ErrorCode", httpResponse.statusCode(),
                        "ErrorMessage", errorMessage
                ));
        }
        Map<String, Object> ordersResponse= objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Orders List response: {}", ordersResponse);
        return ResponseEntity.ok(ordersResponse);
    }

    /**
     * Handles GET requests to search for order lists based on doctor name, filtered by various path parameters.
     * It constructs a URL to forward the request to a patient service, processes the response,
     * and returns the order list as a List of Maps. Pagination and sorting are supported via query parameters.
     *
     * @param doctorName The name of the doctor to filter order lists by.
     * @param patientId The unique identifier for the patient.
     * @param facilityId The unique identifier for the healthcare facility.
     * @param applicationVersion The version of the application making the request.
     * @param orderTypeCode The code for the order type to filter the results.
     * @param page The page number for pagination (default is 0).
     * @param size The size of each page (default is 10).
     * @param sort The sorting order for the results (optional).
     * @return A ResponseEntity containing a List of Maps with order data, or an error message if an exception occurs.
     * @throws IOException If an I/O error occurs while processing the response.
     * @throws InterruptedException If the thread is interrupted during the process.
     */

    @GetMapping("/searchDoctorName/{doctorName}/{patientId}/{facilityId}/{applicationVersion}/{orderTypeCode}")
    public ResponseEntity<Map<String, Object>> getOrderListsByDoctorName(  @PathVariable String doctorName,
                                                                                 @PathVariable String patientId,
                                                                                 @PathVariable String facilityId,
                                                                                 @PathVariable String applicationVersion,
                                                                                 @PathVariable String orderTypeCode,
                                                                                 @RequestParam(required = false ) int page,
                                                                                 @RequestParam(required = false ) int size,
                                                                                 @RequestParam(required = false) String sort) throws IOException, InterruptedException {
        doctorName = URLEncoder.encode(doctorName.trim().toLowerCase(), StandardCharsets.UTF_8).replace("+", "%20");

        String queryParams = String.format("?page=%d&size=%d&sort=%s", page, size, sort);
        String url = String.format("%sapi/patient/searchDoctorName/%s/%s/%s/%s/%s%s",
                apiEndpoints.getPatient(), doctorName, patientId, facilityId, applicationVersion, orderTypeCode, queryParams);

        log.info("Enter the Patient service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, Object> errorMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
            String errorMessage = errorMap.get("errorCode").toString() + ": " + errorMap.get("message").toString();
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "ErrorCode", httpResponse.statusCode(),
                            "ErrorMessage", errorMessage
                    ));
        }
        Map<String, Object> filteredOrders = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Orders List response: {} ", filteredOrders);
        return ResponseEntity.ok(filteredOrders);
    }

    @GetMapping("/encounterOrdersDetails/{facilityId}/{specimenNo}/{orderId}/{languageId}/{orderTypeCode}/{applicationVersion}/{sectionCode}/{userId}")
    public ResponseEntity<Map<String, Object>> getOrderDetailsByEncounters(
            @PathVariable String facilityId,
            @PathVariable String specimenNo,
            @PathVariable String orderId,
            @PathVariable String languageId,
            @PathVariable String orderTypeCode,
            @PathVariable String applicationVersion,
            @PathVariable String sectionCode,
            @PathVariable String userId
    ) throws IOException, InterruptedException {
        String hospitalOrdersDetailsUrl = apiEndpoints.getPatient() + "api/patient/encounterOrdersDetails/"
            + facilityId + "/"
            + specimenNo + "/"
            + orderId + "/"
            + languageId + "/"
            + orderTypeCode + "/"
            + applicationVersion + "/"
            + sectionCode + "/"
            + userId;
        HttpResponse<String> hospitalOrdersDetailsResponse = apiAdapter.forwardRequest(hospitalOrdersDetailsUrl, "GET", null, Map.of());
        if (hospitalOrdersDetailsResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", hospitalOrdersDetailsResponse.statusCode());
                    put("ErrorMessage", hospitalOrdersDetailsResponse.body());
                }});
        }
        Map<String, Object> hospitalOrdersDetailsMap = objectMapper.readValue(hospitalOrdersDetailsResponse.body(), new TypeReference<>() {});
        log.info("Order response {}", hospitalOrdersDetailsMap);
        return ResponseEntity.ok(hospitalOrdersDetailsMap);
    }

    /**
     * This endpoint retrieves source code and description for a specific episode type, facility ID,
     * and language ID by forwarding the request to an external patient service API.
     *
     * @param episodeType  The type of episode (e.g., 'I' for inpatient, 'O' for outpatient, etc.)
     * @param facilityId   The ID of the facility (could be a hospital or clinic)
     * @param languageId   The language ID for localization
     * @return ResponseEntity containing the source code and description in a Map format.
     * @throws IOException if there is an issue reading the response from the external service
     * @throws InterruptedException if the request is interrupted
     */

    @GetMapping("/sourceCodeAndDescription/{episodeType}/{facilityId}/{languageId}")
    public ResponseEntity<Map<String, Object>> getSourceCodeAndDescription(
            @PathVariable  String episodeType,
            @PathVariable  String facilityId,
            @PathVariable  String languageId)throws IOException, InterruptedException {

        String url = String.format("%sapi/external-patient/sourceCodeAndDescription/%s/%s/%s", apiEndpoints.getPatient(), episodeType, facilityId, languageId);
        log.info(" Enter the Patient service {}", url);
        HttpResponse<String> hospitalOrdersDetailsResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (hospitalOrdersDetailsResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", hospitalOrdersDetailsResponse.statusCode());
                    put("ErrorMessage", hospitalOrdersDetailsResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(url, new TypeReference<>() {});
        log.info("Patient response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

    /**
     * Forward get encounter by episode id response entity.
     *
     * @param facilityId  the facility id
     * @param patientId   the patient id
     * @param languageId  the language id
     * @param episodeId   the episode id
     * @param sectionCode the section code
     * @param page        the page
     * @param size        the size
     * @param sort        the sort
     * @return the response entity
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/patient/EncounterByEpisodeId/{facilityId}/{patientId}/{languageId}/{episodeId}/{sectionCode}")
    public ResponseEntity<Map<String, Object>> forwardGetEncounterByEpisodeId(
            @PathVariable String facilityId,
            @PathVariable String patientId,
            @PathVariable String languageId,
            @PathVariable String episodeId,
            @PathVariable String sectionCode,
            @RequestParam Integer page,
            @RequestParam Integer size,
            @RequestParam String sort) throws IOException, InterruptedException {

        // Construct the downstream service URL
        String url = String.format(
                "%sapi/patient/EncounterByEpisodeId/%s/%s/%s/%s/%s?page=%d&size=%d&sort=%s",
                apiEndpoints.getPatient(), facilityId, patientId, languageId, episodeId, sectionCode, page, size, sort);

        log.info("Forwarding request to Patient service: {}", url);

        // Forward the request using the API adapter
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(httpResponse.statusCode())
                    .body(new HashMap<>() {{
                        put("ErrorCode", httpResponse.statusCode());
                        put("ErrorMessage", httpResponse.body());
                    }});
        }

        // Parse the response body into a Map
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Patient service response: {}", responseMap);

        return ResponseEntity.ok(responseMap);
    }
    
    @GetMapping("/patient/getPatientChart")
	public ResponseEntity<String> getPatientChart(@RequestParam(required = true) String patientId, @RequestParam String respId,
			@RequestParam String facilityId, @RequestParam String encounterId, @RequestParam String episodeType,
			@RequestParam String loginUser, @RequestParam String wsNo, @RequestParam String specimenNo,
			@RequestParam String langId) throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "getPatientChart");

		if (patientId != null) {
			uriBuilder.queryParam("patientId", patientId);
		}
		if (respId != null) {
			uriBuilder.queryParam("respId", respId);
		}
		if (facilityId != null) {
			uriBuilder.queryParam("facilityId", facilityId);
		}
		if (encounterId != null) {
			uriBuilder.queryParam("encounterId", encounterId);
		}
		if (episodeType != null) {
			uriBuilder.queryParam("episodeType", episodeType);
		}
		if (loginUser != null) {
			uriBuilder.queryParam("loginUser", loginUser);
		}
		if (specimenNo != null) {
			uriBuilder.queryParam("specimenNo", specimenNo);
		}
		if (langId != null) {
			uriBuilder.queryParam("langId", langId);
		}
		if (wsNo != null) {
			uriBuilder.queryParam("wsNo", wsNo);
		}

		String url = uriBuilder.toUriString();
		log.info("Entering the Postal Code service {}", url);
		HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
		if (httpResponse.statusCode() != HttpStatus.OK.value()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(httpResponse.body());
		}

		log.info("Postal Code response {} ", httpResponse.statusCode());
		return ResponseEntity.ok(httpResponse.body());
	}

}
