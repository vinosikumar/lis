package com.health.apigateway.controller;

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
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RegistrationController handles operations related to registration processes through API forwarding.
 * It acts as a gateway to interact with the registration service by forwarding requests and retrieving responses.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class RegistrationController {

  private final APIAdapter apiAdapter;
  private final ObjectMapper objectMapper;

  @Autowired
  private ApiEndpoints apiEndpoints;

    private Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
        return objectMapper.readValue(responseBody, new TypeReference<>() {});
    }

  /**
   * Forwards a request to the registration service to retrieve details based on the provided specimen number,
   * facility ID, application version, and language ID. Returns the response map from the registration service.
   *
   * @param specimenNo the specimen number used to search in the registration service.
   * @param facilityId the ID of the facility associated with the request.
   * @param applicationVersion the version of the application initiating the request.
   * @param languageId the language ID for the response content.
   * @return a ResponseEntity containing a map with the details from the registration service or an error message in case of failure.
   */
  @GetMapping("/registration/searchBySpecimenNo/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/{userId}/{callingForm}")
  public ResponseEntity<Map<String, Object>> forwardGetMenuDetailsByResponsibilityId(@PathVariable String specimenNo, @PathVariable String facilityId, @PathVariable String applicationVersion, @PathVariable String languageId, @PathVariable String userId, @PathVariable String callingForm) throws IOException, InterruptedException {

    String urlTemplate = "%sapi/registration/searchBySpecimenNo/%s/%s/%s/%s/%s/%s";
    String url = String.format(urlTemplate, apiEndpoints.getRegistration(), specimenNo, facilityId, applicationVersion, languageId, userId, callingForm);
    log.info(" Forwarding request to Registration service: {}", url);

    HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
    if(httpResponse.statusCode() != HttpStatus.OK.value()){
      Map<String, Object> errorMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
      return ResponseEntity
          .status(HttpStatus.NOT_FOUND.value())
          .body(new HashMap<>() {{
            put("ErrorCode", HttpStatus.NOT_FOUND.value());
            put("ErrorMessage", errorMap.get("message"));
          }});
    }
    Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
    log.info(" Registration response {} ", responseMap);
    return ResponseEntity.ok(responseMap);
  }

  /**
   * Forwards a request to the registration service to retrieve details based on the provided specimen number,
   * facility ID, application version, and language ID. Returns the response map from the registration service for acknowledgement scenarios.
   *
   * @param specimenNo the specimen number used to search in the registration service.
   * @param facilityId the ID of the facility associated with the request.
   * @param applicationVersion the version of the application initiating the request.
   * @param languageId the language ID for the response content.
   * @return a ResponseEntity containing a map with the details from the registration service or an error message in case of failure.
   */
  @GetMapping("/registration/searchBySpecimenNoAck/{specimenNo}/{facilityId}/{applicationVersion}/{languageId}/{callingForm}")
  public ResponseEntity<Map<String, Object>> forwardGetMenuDetailsByResponsibilityIdAck(@PathVariable String specimenNo, @PathVariable String facilityId, @PathVariable String applicationVersion, @PathVariable String languageId, @PathVariable String callingForm) throws IOException, InterruptedException {

    String urlTemplate = "%sapi/registration/searchBySpecimenNoAck/%s/%s/%s/%s";
    String url = String.format(urlTemplate, apiEndpoints.getRegistration(), specimenNo, facilityId, applicationVersion, languageId);
    log.info(" Forwarding request to Registration service: {}", url);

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
    log.info(" Registration response {} ", responseMap);
    return ResponseEntity.ok(responseMap);
  }

  /**
   * Forwards a registration request to the registration service endpoint.
   * Handles the conversion of the request body to JSON format and manages
   * communication with the external API. Logs and returns appropriate
   * response codes based on success or failure scenarios.
   *
   * @param registrationRequestWrapper the request payload containing the registration details
   *                                   to be forwarded to the external registration service.
   * @return ResponseEntity containing the response from the registration service or an
   *         appropriate error message in case of failure.
   */
  @PostMapping("/submitRegistration")
  public ResponseEntity<Map<String, Object>> forwardSubmitRegistration(@RequestBody Object registrationRequestWrapper,@RequestParam String languageId) throws IOException, InterruptedException  {

    String urlTemplate = "%sapi/registration/submitRegistration?languageId=%s";
    String url = String.format(urlTemplate, apiEndpoints.getRegistration(),languageId);
    log.info("Entering the Registration service {}", url);

    // Convert the request object to JSON for the API call
    String requestBody = objectMapper.writeValueAsString(registrationRequestWrapper);

    // Forward the request using apiAdapter
    Map<String, String> headers = Map.of("Content-Type", "application/json");
    HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", requestBody, headers);
    if(httpResponse.statusCode() != HttpStatus.OK.value()){
        Map<String, String> exceptionMessage = getExceptionMessage(httpResponse.body());
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE));
        errorResponse.put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
      return ResponseEntity
          .status(HttpStatus.NOT_FOUND)
          .body(errorResponse);
    }
    Map<String, Object> resultMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
    log.debug("Submit Registration response {}", resultMap);
    return ResponseEntity.ok(resultMap);

  }

    @PostMapping("/validate/specRegdDateTime")
    public ResponseEntity<String> forwardValidateAndCompareDates(
        @RequestParam String specRegdDateTime,
        @RequestParam String specRecdDateTime,
        @RequestParam String languageId) throws IOException, InterruptedException {

        String encodedSpecRegdDateTime = URLEncoder.encode(specRegdDateTime, StandardCharsets.UTF_8.toString());
        String encodedSpecRecdDateTime = URLEncoder.encode(specRecdDateTime, StandardCharsets.UTF_8.toString());

        String urlTemplate = "%sapi/dates/validate/specRegdDateTime?specRegdDateTime=%s&specRecdDateTime=%s&languageId=%s";
        String url = String.format(urlTemplate, apiEndpoints.getRegistration(), encodedSpecRegdDateTime, encodedSpecRecdDateTime, languageId);
        log.info("Forwarding date validation request to Registration service: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }

        log.info("Date validation response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    @PostMapping("/validate/specRecdDateTime")
    public ResponseEntity<String> forwardValidateSpecRecDates(
        @RequestParam String specRecdDateTime,
        @RequestParam String specColltdDateTime,
        @RequestParam String languageId) throws IOException, InterruptedException {

        String encodedSpecRecdDateTime = URLEncoder.encode(specRecdDateTime, StandardCharsets.UTF_8.toString());
        String encodedSpecColltdDateTime = URLEncoder.encode(specColltdDateTime, StandardCharsets.UTF_8.toString());

        String urlTemplate = "%sapi/dates/validate/specRecdDateTime?specRecdDateTime=%s&specColltdDateTime=%s&languageId=%s";
        String url = String.format(urlTemplate, apiEndpoints.getRegistration(), encodedSpecRecdDateTime, encodedSpecColltdDateTime, languageId);
        log.info("Forwarding specRecdDateTime validation request to Registration service: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }

        log.info("SpecRecdDateTime validation response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

  @GetMapping("/checkTestCodeStatus")
  public ResponseEntity<String> forwardPopulateOrderTests(
      @RequestParam String orderId,
      @RequestParam String orderTypeCode,
      @RequestParam String sectionCode,
      @RequestParam String languageId,
      @RequestParam String facilityId,
      @RequestParam String applicationVersion,
      @RequestParam String testCode)
      throws IOException, InterruptedException {

    // Construct the target URL using UriComponentsBuilder
    String url = UriComponentsBuilder.fromHttpUrl(
            apiEndpoints.getRegistration() + "api/registration/checkTestCodeStatus")
        .queryParam("orderId", orderId)
        .queryParam("orderTypeCode", orderTypeCode)
        .queryParam("sectionCode", sectionCode)
        .queryParam("languageId", languageId)
        .queryParam("facilityId", facilityId)
        .queryParam("applicationVersion", applicationVersion)
        .queryParam("testCode", testCode)
        .toUriString();

    log.info("Forwarding populateOrderTests request to Registration service: {}", url);

    HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

    if (httpResponse.statusCode() != HttpStatus.OK.value()) {
      return ResponseEntity
          .status(HttpStatus.NOT_FOUND)
          .body(httpResponse.body());
    }

    log.info("populateOrderTests response: {}", httpResponse.body());
    return ResponseEntity.ok(httpResponse.body());
  }

  @GetMapping("/checkPromtResultStatus")
  public String checkPromptResultStatus(String testCode, String languageId, String numericResult)
      throws IOException, InterruptedException {
    // Construct the target URL using UriComponentsBuilder
    String url = UriComponentsBuilder.fromHttpUrl(
            apiEndpoints.getRegistration() + "api/registration/checkPromtResultStatus")
        .queryParam("testCode", testCode)
        .queryParam("languageId", languageId)
        .queryParam("numericResult", numericResult)
        .toUriString();

    log.info("Forwarding checkPromptResultStatus request to Registration service: {}", url);
    // Forward the request using the API Adapter
    HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
    if (httpResponse.statusCode() != HttpStatus.OK.value()) {
      return httpResponse.body();
    }
    log.info("checkPromptResultStatus response: {}", httpResponse.body());
    return httpResponse.body();
  }

    @GetMapping("/validate/perform-site")
    public ResponseEntity<Map<String, Object>> validatePerformSiteGateway(
            @RequestParam String facilityId,
            @RequestParam String languageId,
            @RequestParam String sectionCode,
            @RequestParam(required = false) String performSiteCode,
            @RequestParam String userId) throws IOException, InterruptedException {

        String processedPerformSiteCode = (performSiteCode == null || performSiteCode.isBlank()) ? null : performSiteCode;

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration())
                .pathSegment("api", "registration", "validate-perform-site")
                .queryParam("facilityId", facilityId)
                .queryParam("languageId", languageId)
                .queryParam("sectionCode", sectionCode)
                .queryParam("userId", userId);

        if (processedPerformSiteCode != null) {
            uriBuilder.queryParam("performSiteCode", processedPerformSiteCode);
        }
        String url = uriBuilder.toUriString();
        log.debug("Forwarding request to Validate Perform Site API: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.NO_CONTENT.value()) {
            log.error("Error response from Validate Perform Site API. Status code: {}, Body: {}", response.statusCode(), response.body());
            Map<String, String> exceptionMessage = getExceptionMessage(response.body());

            return ResponseEntity
                    .status(response.statusCode())
                    .body(Map.of(
                            "ErrorCode", exceptionMessage.get(ErrorKeyWord.ERROR_CODE),
                            "ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE)
                    ));
        }

        return ResponseEntity.noContent().build();
    }

}
