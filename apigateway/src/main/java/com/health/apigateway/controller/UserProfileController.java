package com.health.apigateway.controller;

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
 * This controller handles the forwarding of user profile-related requests to appropriate backend services.
 * It acts as a gateway service to facilitate communication with user management, validation, and menu options services.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class UserProfileController {

    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;

    @Autowired
    private ApiEndpoints apiEndpoints;

    /**
     * Forwards a user registration request to an external service.
     *
     * @param username the username of the user to be registered
     * @param authorizationHeader the Authorization header containing the bearer token
     * @return a ResponseEntity containing the response from the external service, or an error message in case of failure
     */
    @PostMapping("/userprofile/register")
    public ResponseEntity<String> forwardRegisterUser(
            @RequestParam String username,
            @RequestHeader("Authorization") String authorizationHeader) throws IOException, InterruptedException {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.error("Invalid Authorization header");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }

        String urlTemplate = "%sapi/user/register?username=%s";

        String url = String.format(urlTemplate, apiEndpoints.getUserprofile(), username);
        log.info("Entering the user registration service: " + url);

        String bearerToken = authorizationHeader.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", null, headers);
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("User registration response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());

    }

    /**
     * Forwards a request to the validate-user service to validate user credentials.
     *
     * @param userId the ID of the user being validated
     * @param password the password of the user being validated
     * @param authorizationHeader the Authorization header containing the Bearer token for authentication
     * @return a ResponseEntity containing the result of the forwarded request, or an error message in case of failure
     */
    @GetMapping("/userprofile/validate")
    public ResponseEntity<String> forwardValidateUserRequest(
            @RequestParam String userId,
            @RequestParam String password,
            @RequestHeader("Authorization") String authorizationHeader) throws IOException, InterruptedException {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.error("Invalid Authorization header");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }
        String urlTemplate = "%sapi/user/validate?userId=%s&password=%s";

        String url = String.format(urlTemplate, apiEndpoints.getUserprofile(), userId, password);
        log.info("Forwarding request to validate-user service: {}", url);

        String bearerToken = authorizationHeader.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, headers);
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Received response from validate-user service: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Retrieves menu details for a specific responsibility by forwarding a GET request
     * to the user profile service. This method handles communication with an external
     * service and processes the response.
     *
     * @param responsibilityId the ID of the responsibility for which menu details are to be retrieved
     * @return a ResponseEntity containing the menu details as a String if the request
     *         is successful, or an error message if an exception occurs
     */
    @GetMapping("/userprofile/responsibilities/{responsibilityId}/menu")
    public ResponseEntity<Map<String, Object>> forwardGetMenuDetailsByResponsibilityId(@PathVariable String responsibilityId) throws IOException, InterruptedException {

        String urlTemplate = "%sapi/responsibilities/%s/menu";
        String url = String.format(urlTemplate, apiEndpoints.getUserprofile(), responsibilityId);
        log.info("Enter the userProfile service: {}" , url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> menuDetails = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("UserProfile response: {}", menuDetails);
        return ResponseEntity.ok(menuDetails);
    }

    /**
     * Retrieves function IDs for review transaction by forwarding the request to the MenuOption service.
     *
     * @param menuId the ID of the menu for which to retrieve function IDs.
     * @return a ResponseEntity containing the response from the MenuOption service, or an error message if an exception occurs.
     */
    @GetMapping("/menu-options/{menuId}/function-ids")
    public ResponseEntity<String> forwardGetFunctionIdsForReviewTransaction(@PathVariable String menuId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/menu-options/%s/function-ids";
        String url = String.format(urlTemplate, apiEndpoints.getUserprofile(), menuId);
        log.info(" Entering MenuOption service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info(" MenuOption response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets menu ids for rl manager.
     *
     * @param respName the resp name
     * @param username the username
     * @return the menu ids for rl manager, or an error message if an exception occurs.
     */
    @GetMapping("/resp-ids")
    public ResponseEntity<List<String>> getMenuIdsForRlManager(@RequestParam String respName, @RequestParam String username) throws IOException, InterruptedException {

        log.info("Fetching menu IDs for responsibility name: {} and username: {}", respName, username);

        String urlTemplate = "%sapi/user/resp-ids?respName=%s&username=%s";
        String url = String.format(urlTemplate, apiEndpoints.getUserprofile(), respName, username);
        log.info("Forwarding request to user service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(httpResponse.body()));
        }
        List<String> menuIds = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Received menu IDs: {}", menuIds);
        return ResponseEntity.ok(menuIds);
    }

    /**
     * Forwards the request to change a user's password.
     *
     * @param requestDto The request body containing the old password, new password, and user ID.
     * @param token The authorization token from the request header.
     * @return A ResponseEntity containing the response from the password change service.
     */

    @PutMapping("/password/change")
    public ResponseEntity<String> forwardChangePassword(@RequestBody Map<String, Object> requestDto,
                                                        @RequestHeader("Authorization") String token) throws IOException, InterruptedException {
        if (token == null || !token.startsWith("Bearer ")) {
            log.error("Invalid Authorization header");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }

        String url = apiEndpoints.getUserprofile() + "/api/security/password/change";
        log.info("Forwarding password change request to: {}", url);

        String bearerToken = token.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);

        String requestBody = objectMapper.writeValueAsString(requestDto);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "PUT", requestBody, headers);

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(httpResponse.body());
        }

        log.info("Password change response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Forwards the request to change a user's PIN.
     *
     * @param requestDto The request body containing the necessary information to change the PIN.
     * @param token The authorization token from the request header.
     * @return A ResponseEntity containing the response from the PIN change service.
     */
    @PutMapping("/pin/change")
    public ResponseEntity<String> forwardChangePin(@RequestBody Map<String, Object> requestDto,
                                                   @RequestHeader("Authorization") String token) throws IOException, InterruptedException {
        if (token == null || !token.startsWith("Bearer ")) {
            log.error("Invalid Authorization header");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }

        String url = apiEndpoints.getUserprofile() + "/api/security/pin/change";
        log.info("Forwarding PIN change request to: {}", url);

        String bearerToken = token.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);

        String requestBody = objectMapper.writeValueAsString(requestDto);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "PUT", requestBody, headers);

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(httpResponse.body());
        }

        log.info("PIN change response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Forwards the request to get the system version.
     *
     //* @param token The authorization token from the request header.
     * @return A ResponseEntity containing the response from the backend service.
     */
    @GetMapping("/system/version")
    public ResponseEntity<String> forwardGetVersion() throws IOException, InterruptedException {

        String url = apiEndpoints.getUserprofile() + "api/system/version";
        log.info("Forwarding version request to: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(httpResponse.body());
        }

        log.info("Version response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Forwards a request to the validate-user login service to validate user credentials.
     *
     * @param userId the ID of the user being validated
     * @param password the password of the user being validated
     * @param authorizationHeader the Authorization header containing the Bearer token for authentication
     * @return a ResponseEntity containing the result of the forwarded request, or an error message in case of failure
     */
    @PostMapping("/userprofile/login")
    public ResponseEntity<Map<String, Object>> forwardValidateUserLoginRequest(
            @RequestParam String userId,
            @RequestParam String password,
            @RequestHeader("Authorization") String authorizationHeader) throws IOException, InterruptedException {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.error("Invalid Authorization header.");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                .pathSegment("api", "user", "login");
        if (userId != null) {
            uriBuilder.queryParam("userId", userId);
        }
        if (password != null) {
            uriBuilder.queryParam("password", password);
        }
        String url = uriBuilder.toUriString();
        log.info("Forwarding request to validate-user login service: {}", url);

        String bearerToken = authorizationHeader.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);

        HttpResponse<String> userRolesResponse = apiAdapter.forwardRequest(url, "POST", null, headers);
        if (userRolesResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(userRolesResponse.statusCode())
                    .body(new HashMap<>() {
                        {
                            put("ErrorCode", String.valueOf(userRolesResponse.statusCode()));
                            put("ErrorMessage", userRolesResponse.body());
                        }
                    });
        }
        Map<String, Object> userRolesResp = objectMapper.readValue(userRolesResponse.body(), new TypeReference<>() {});
        log.info("Received response from validate-user login service: {}", userRolesResponse.body());
        return ResponseEntity.ok(userRolesResp);
    }

    /**
     * Forwards a user registration request to an external service.
     *
     * @param username the username of the user to be registered
     * @param password the password of the user to be registered
     * @return a ResponseEntity containing the response from the external service, or an error message in case of failure
     */
    @PostMapping("/userprofile/registerUser")
    public ResponseEntity<String> forwardRegisterUserName(
            @RequestParam String username,
            @RequestParam String password) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                .pathSegment("api", "user", "registerUserName")
                .queryParam("username", username)
                .queryParam("password", password);

        String url = uriBuilder.toUriString();

        log.debug("Forwarding user registration request to: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", null, Map.of(
                "Content-Type", "application/x-www-form-urlencoded"
        ));

        // Handle success cases (both 200 OK and 201 Created)
        if (httpResponse.statusCode() == HttpStatus.OK.value() || httpResponse.statusCode() == HttpStatus.CREATED.value()) {
            log.debug("User Registration successful: {}", httpResponse.body());
            return ResponseEntity.ok(httpResponse.body());
        }

        // Handle errors
        String errorMessage = httpResponse.body().isEmpty() ? "Unknown error occurred." : httpResponse.body();
        log.error("User registration failed: {} - {}", httpResponse.statusCode(), errorMessage);

        return ResponseEntity.status(httpResponse.statusCode()).body(errorMessage);
    }




    /**
     * Retrieves the default preferences of a user from an external service.
     *
     * @param userId              the user ID whose default preferences are to be retrieved
     * @param authorizationHeader the Authorization header containing the bearer token
     * @return a ResponseEntity containing user default preferences
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the request is interrupted
     */
    @GetMapping("/userprofile/default-pref")
    public ResponseEntity<Map<String, Object>> getUserDefaultPref(
            @RequestParam String userId,
            @RequestHeader("Authorization") String authorizationHeader) throws IOException, InterruptedException {

        log.debug("Fetching default preferences for user: {}", userId);

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.error("Invalid Authorization Header");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                .pathSegment("api", "user", "default-pref")
                .queryParam("userId", userId);

        String url = uriBuilder.toUriString();
        log.debug("Forwarding request to fetch user default preferences: {}", url);

        String bearerToken = authorizationHeader.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, headers);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to fetch user default preferences: Status {} - {}", response.statusCode(), response.body());
            return ResponseEntity.status(response.statusCode())
                    .body(Map.of("ErrorCode", String.valueOf(response.statusCode()), "ErrorMessage", response.body()));
        }

        Map<String, Object> responseBody = objectMapper.readValue(response.body(), new TypeReference<>() {});
        log.debug("Successfully fetched user default preferences for user {}: {}", userId, responseBody);
        return ResponseEntity.ok(responseBody);
    }

    /**
     * Creates default preferences for a user in an external service.
     *
     * @param userId              the user ID
     * @param respId              the responsibility ID
     * @param facilityId          the facility ID
     * @param languageId          the language ID
     * @param moduleId            the module ID
     * @param functionId          the function ID
     * @param authorizationHeader the Authorization header containing the bearer token
     * @return a ResponseEntity containing the result of the operation
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the request is interrupted
     */
    @PostMapping("/userprofile/create-defaultPref")
    public ResponseEntity<Map<String, Object>> createUserDefaultPref(@RequestParam String userId,
                                                                     @RequestParam String respId,
                                                                     @RequestParam String facilityId,
                                                                     @RequestParam String languageId,
                                                                     @RequestParam String moduleId,
                                                                     @RequestParam String functionId,
                                                                     @RequestHeader("Authorization") String authorizationHeader) throws IOException, InterruptedException {

        log.debug("Creating default preferences for user: {}", userId);
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            log.error("Invalid Authorization Header.");
            throw new IllegalArgumentException("Error: Missing or invalid Authorization header.");
        }

        if (userId.isBlank() || respId.isBlank() || facilityId.isBlank() ||
                languageId.isBlank() || moduleId.isBlank() || functionId.isBlank()) {
            log.error("Missing required parameters in request");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("ErrorCode", "400", "ErrorMessage", "Missing required parameters"));
        }

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                .pathSegment("api", "user", "create-defaultPref")
                .queryParam("userId", userId)
                .queryParam("respId", respId)
                .queryParam("facilityId", facilityId)
                .queryParam("languageId", languageId)
                .queryParam("moduleId", moduleId)
                .queryParam("functionId", functionId);

        String url = uriBuilder.toUriString();
        log.debug("Forwarding request to create user default preferences: {}", url);

        String bearerToken = authorizationHeader.substring(7);
        Map<String, String> headers = Map.of("Authorization", "Bearer " + bearerToken);
        HttpResponse<String> response = apiAdapter.forwardRequest(url, "POST", null, headers);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to create user default preferences: Status {} - {}", response.statusCode(), response.body());
            return ResponseEntity.status(response.statusCode())
                    .body(Map.of("ErrorCode", String.valueOf(response.statusCode()), "ErrorMessage", response.body()));
        }

        log.debug("Successfully created user default preferences for user {}: {}", userId, response.body());
        return ResponseEntity.ok(Map.of("value", response.body()));
    }

    @GetMapping("/checkAssignment")
    public ResponseEntity<String> checkUserAssignmentGateway(
        @RequestParam String userId,
        @RequestParam String facilityId,
        @RequestParam String sectionCode,
        @RequestParam String languageId,
        @RequestParam String applicationVersion) throws IOException, InterruptedException {

        String urlTemplate = "%sapi/user/checkAssignment?userId=%s&facilityId=%s&sectionCode=%s&languageId=%s&applicationVersion=%s";
        String url = String.format(urlTemplate, apiEndpoints.getUserprofile(), userId, facilityId, sectionCode, languageId, applicationVersion);

        log.info("Forwarding request to Order Service for user assignment check: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            log.error("Order service returned error: Status {} - Response: {}", httpResponse.statusCode(), httpResponse.body());
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(httpResponse.body());
        }


        log.info("Order service response for user assignment check: {}", httpResponse.body());

        return ResponseEntity.ok(httpResponse.body());
    }
}
