package com.user.service.impl;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response;

import com.user.exception.ErrorCodes;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import static com.user.config.PasswordEncryptionAndDecryption.decrypt;
import com.user.exception.BusinessException;
import com.user.exception.ResourceNotFoundException;
import com.user.repository.KeycloakRepository;
import com.user.repository.UserDefaultPrefRepository;
import com.user.service.KeycloakService;
import com.user.service.UserLoginService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for Keycloak-related operations.
 */
@Service
@Slf4j
public class KeycloakServiceImpl implements KeycloakService {

    private final KeycloakRepository keycloakRepository;
    private final UserLoginService userLoginService;
    private final JwtGenerateService jwtGenerateService;
    private final UserDefaultPrefRepository userDefaultPrefRepository;

    @Value("${keycloak.auth-server-url}")
    private String keycloakServerUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${jwt.auth.converter.resource-id}")
    private String clientId;

    @Value("${decrypt.key}")
    private String decryptionKey;

    @Value("${keycloak.user.register.adminName}")
    private String userRegAdminName;

    @Value("${keycloak.user.register.adminPassword}")
    private String userRegAdminPassword;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String tokenUrl;

    private static final String GMAIL = "@gmail.com";

    public KeycloakServiceImpl(KeycloakRepository keycloakRepository, UserLoginService userLoginService, JwtGenerateService jwtGenerateService, UserDefaultPrefRepository userDefaultPrefRepository) {
        this.keycloakRepository = keycloakRepository;
        this.userLoginService = userLoginService;
        this.jwtGenerateService = jwtGenerateService;
        this.userDefaultPrefRepository = userDefaultPrefRepository;
    }

    /**
     * Registers a user in Keycloak and assigns roles based on database records.
     *
     * @param username the username of the user.
     * @param token    the token for Keycloak authorization.
     * @return a success message.
     */
    @Transactional
    public String registerUser(String username, String token) {

        log.info("Starting user registration process for username: {}", username);

        // Use the helper method to create the Keycloak instance.
        Keycloak authenticatedKeycloak = getKeycloakInstance(token);

        List<Map<String, Object>> userRecords = keycloakRepository.findUserDetailsAndRoles(username);
        if (userRecords.isEmpty()) {
            log.warn("No user or roles found in the database for username: {}", username);
            throw new ResourceNotFoundException("User not found in Oracle database or no matching roles.");
        }

        String encryptedPassword = (String) userRecords.get(0).get("password");
        String decryptedPassword = decrypt(encryptedPassword, decryptionKey);

        UserRepresentation user = createUserRepresentation(username, decryptedPassword, userRecords);

        Response response = authenticatedKeycloak.realm(realm).users().create(user);
        if (response.getStatus() == 409) {
            log.error("User already exists in Keycloak with username: {}", username);
            throw new IllegalStateException("Conflict: User already exists in Keycloak");
        } else if (response.getStatus() != 201) {
            log.error("Failed to register user in Keycloak. Status code: {}", response.getStatus());
            throw new RuntimeException("Failed to register user in Keycloak: " + response.getStatus());
        }

        String userId = extractUserIdFromResponse(response);
        response.close();

        assignRolesToUser(authenticatedKeycloak, userId, userRecords);
        assignRealmManagementRole(authenticatedKeycloak, userId);

        log.info("User registration successful for username: {}", username);
        return "User registered successfully in Keycloak with multiple client roles.";
    }

    // Extracted method to build the Keycloak instance.
    public Keycloak getKeycloakInstance(String token) {
        String bearer = token.replace("Bearer ", "");
        return KeycloakBuilder.builder()
                .serverUrl(keycloakServerUrl)
                .realm(realm)
                .authorization(bearer)
                .build();
    }



    /**
     * Creates a UserRepresentation object with user details and attributes.
     *
     * @param username    the username.
     * @param password    the decrypted password.
     * @param userRecords the records containing roles and facilities.
     * @return the UserRepresentation object.
     */
    private UserRepresentation createUserRepresentation(String username, String password, List<Map<String, Object>> userRecords) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEnabled(true);
        user.setEmail(username + "@gmail.com");

        Map<String, List<String>> attributes = new HashMap<>();
        attributes.put("roles_name", userRecords.stream().map(record -> (String) record.get("role")).distinct().sorted().collect(Collectors.toList()));
        attributes.put("roles_id", userRecords.stream().map(record -> record.get("respId").toString()).distinct().sorted().collect(Collectors.toList()));
        attributes.put("facility_id", userRecords.stream().map(record -> record.get("facilityId").toString()).distinct().sorted().collect(Collectors.toList()));
        attributes.put("facility_name", userRecords.stream().map(record -> record.get("facilityName").toString()).distinct().sorted().collect(Collectors.toList()));

        user.setAttributes(attributes);

        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setTemporary(false);
        credentials.setType(CredentialRepresentation.PASSWORD);
        credentials.setValue(password);

        user.setCredentials(Collections.singletonList(credentials));
        return user;
    }

    /**
     * Extracts user ID from the Keycloak response.
     *
     * @param response the Keycloak response.
     * @return the user ID.
     */
    private String extractUserIdFromResponse(Response response) {
        return response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
    }

    /**
     * Assigns roles to the user in Keycloak.
     *
     * @param keycloak    the Keycloak instance.
     * @param userId      the user ID.
     * @param userRecords the records containing roles.
     */
    private void assignRolesToUser(Keycloak keycloak, String userId, List<Map<String, Object>> userRecords) {
        ClientRepresentation client = keycloak.realm(realm).clients().findByClientId(clientId).get(0);
        String clientUUID = client.getId();

        for (Map<String, Object> record : userRecords) {
            String roleName = (String) record.get("role");
            RoleRepresentation role = keycloak.realm(realm).clients().get(clientUUID).roles().get(roleName).toRepresentation();
            keycloak.realm(realm).users().get(userId).roles().clientLevel(clientUUID).add(Collections.singletonList(role));
        }
    }

    /**
     * Assigns the 'view-clients' role to the user from realm-management.
     *
     * @param keycloak the Keycloak instance.
     * @param userId   the user ID.
     */
    private void assignRealmManagementRole(Keycloak keycloak, String userId) {
        ClientRepresentation realmManagementClient = keycloak.realm(realm).clients().findByClientId("realm-management").get(0);
        String realmManagementClientUUID = realmManagementClient.getId();

        RoleRepresentation viewClientsRole = keycloak.realm(realm).clients()
                .get(realmManagementClientUUID).roles().get("view-clients").toRepresentation();

        keycloak.realm(realm).users().get(userId).roles().clientLevel(realmManagementClientUUID).add(Collections.singletonList(viewClientsRole));
    }

    /**
     * Fetches roles and associated attributes from Keycloak for the given user.
     *
     * @param username the username of the user whose roles are to be fetched
     * @param token the token used for Keycloak authorization
     * @return a map containing lists of roles and facility attributes with keys "roles_id", "role_name", "facility_id", and "facility_name"
     * @throws RuntimeException if an error occurs while fetching roles or if the user or roles are not found
     */

    public Map<String, List<String>> fetchRolesFromKeycloak(String username, String token) {
        log.info("Fetching roles for user ID: {}", username);
        Keycloak authenticatedKeycloak = KeycloakBuilder.builder()
                .serverUrl(keycloakServerUrl)
                .realm(realm)
                .authorization("Bearer " + token)
                .build();

        // Fetch Keycloak User ID
        List<UserRepresentation> users = authenticatedKeycloak.realm(realm).users().search(username, 0, 1);
        if (users.isEmpty()) {
            log.warn("User not found in Keycloak for username: {}", username);
            throw new ResourceNotFoundException("User not found in Keycloak.");
        }
        String keycloakUserId = users.get(0).getId();

        // Fetch attributes from the user
        UserRepresentation userRepresentation = authenticatedKeycloak.realm(realm).users().get(keycloakUserId).toRepresentation();
        Map<String, List<String>> attributes = userRepresentation.getAttributes();
        if (attributes == null || attributes.isEmpty()) {
            log.warn("No roles found for user ID: {}", username);
            throw new ResourceNotFoundException("No roles assigned to the user.");
        }

        // Prepare lists for roles_id, role_name, and facility_id
        List<String> rolesIdList = attributes.getOrDefault("roles_id", new ArrayList<>());
        List<String> rolesNameList = attributes.getOrDefault("roles_name", new ArrayList<>());
        List<String> facilityIdList = attributes.getOrDefault("facility_id", new ArrayList<>());
        List<String> facilityNameList = attributes.getOrDefault("facility_name", new ArrayList<>());

        // Ensure that the lists are of the same size for correct mapping
        int size = Math.max(rolesIdList.size(), Math.max(rolesNameList.size(), facilityIdList.size()));
        for (int i = 0; i < size; i++) {
            if (i >= rolesIdList.size()) {
                rolesIdList.add("");
            }
            if (i >= rolesNameList.size()) {
                rolesNameList.add("");
            }
            if (i >= facilityIdList.size()) {
                facilityIdList.add("");
            }
            if (i >= facilityNameList.size()) {
                facilityNameList.add("");
            }
        }

        // Build the final response
        Map<String, List<String>> response = new HashMap<>();

        response.put("roles_id", rolesIdList);
        response.put("role_name", rolesNameList);
        response.put("facility_id", facilityIdList);
        response.put("facility_name", facilityNameList);

        log.info("Roles successfully fetched for username: {}", username);
        log.info("Response from Keycloak: {}", response);
        return response;
    }

    /**
     * Updates the password for a Keycloak user.
     *
     * @param username The username of the user whose password is to be updated.
     * @param newPassword The new password to be set for the user.
     * @param token The authorization token required to authenticate with Keycloak.
     * @return A success message indicating the password was updated successfully.
     * @throws ResourceNotFoundException If the user is not found in Keycloak.
     */
    public String updatePassword(String username, String newPassword, String token) {
        log.info("Starting password update process for username: {}", username);

        // Build Keycloak instance using the provided token
        Keycloak authenticatedKeycloak = KeycloakBuilder.builder()
            .serverUrl(keycloakServerUrl)
            .realm(realm)
            .authorization(token)
            .build();

        // Fetch the user from Keycloak
        List<UserRepresentation> users = authenticatedKeycloak.realm(realm).users().searchByUsername(username,true);
        if (users.isEmpty()) {
            log.warn("User not found in Keycloak for username: {}", username);
            throw new ResourceNotFoundException("User not found in Keycloak.");
        }

        String userId = users.get(0).getId();

        // Create a new CredentialRepresentation for the new password
        CredentialRepresentation newCredential = new CredentialRepresentation();
        newCredential.setTemporary(false);
        newCredential.setType(CredentialRepresentation.PASSWORD);
        newCredential.setValue(newPassword);

        // Update the user's password in Keycloak
        authenticatedKeycloak.realm(realm).users().get(userId).resetPassword(newCredential);

        log.info("Password updated successfully for username: {}", username);

        return "Password updated successfully.";
    }

    /**
     * Registers a userName in Keycloak
     *
     * @param username the username of the user.
     * @param password the password of the user.
     * @return a success message.
     */
    @Transactional
    public ResponseEntity<Map<String, Object>> login(String username, String password) throws IOException, InterruptedException {
        String userName = username.equals(username.toLowerCase()) ? username.toUpperCase() : username;
        Map<String, Object> userRecords = keycloakRepository.validateUserName(userName);

        // Step 1: Check if the username exists in the database
        if (userRecords == null || userRecords.isEmpty()) {
            log.warn("User not found in the database for userName: {}", userName);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Invalid Userid/Password");
        }
        // Step 2: Retrieve the stored encrypted password and decrypt it
        String encryptedPassword = userRecords.get("password").toString();
        String decryptedPassword = decrypt(encryptedPassword, decryptionKey);

        // Convert password to uppercase if it's in lowercase
        String normalizedPassword = password.equals(password.toLowerCase()) ?
                password.toUpperCase() : password;

        if(!normalizedPassword.equals(decryptedPassword)) {
            log.debug("Password does not match with database for user: {}", userName);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Invalid Userid/Password");
        }

        // Step 3: Check if user is disabled
        String effStatus = userRecords.get("effStatus").toString();
        log.debug("effStatus: {}", effStatus);
        if ("D".equals(effStatus)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Invalid Userid/Password");
        }

        // Step 4: Effective Date Check
        String userEffDateFrom = (userRecords.get("effDateFrom") != null) ? userRecords.get("effDateFrom").toString() : null;
        String userEffDateTo = (userRecords.get("effDateTo") != null) ? userRecords.get("effDateTo").toString() : null;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");

        LocalDateTime dateFromTime = null;
        LocalDateTime dateToTime = null;
        LocalDateTime currentDateTime = LocalDateTime.now();

        log.debug("currentDate: {}", currentDateTime);

        // Parse Effective From Date
        if (userEffDateFrom != null) {
            dateFromTime = LocalDateTime.parse(userEffDateFrom, formatter);
            log.debug("dateFrom: {}", dateFromTime);
        }

        // Parse Effective To Date (if not null)
        if (userEffDateTo != null && !userEffDateTo.equalsIgnoreCase("null")) {
            dateToTime = LocalDateTime.parse(userEffDateTo, formatter);
            log.debug("dateTo: {}", dateToTime);
        }
        // Effective Date Validation
        if (dateFromTime != null && currentDateTime.isBefore(dateFromTime)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), ErrorCodes.ERROR_SM1043 + "- " + "Invalid date Effective Dates");
        }

        if (dateToTime != null && currentDateTime.isAfter(dateToTime)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), ErrorCodes.ERROR_SM1043 + "- " + "Invalid date Effective Dates");
        }

        // Step 5: Fetch admin access token from Keycloak
        ResponseEntity<String> tokenResponse = getAdminAccessToken(userRegAdminName, userRegAdminPassword, tokenUrl, clientId);
        if (!tokenResponse.getStatusCode().is2xxSuccessful()) {
            log.error("Failed to fetch admin token. Response: {}", tokenResponse.getBody());
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),"Failed to verify user in Keycloak. Please contact support.");
        }
        String accessToken = tokenResponse.getBody();

        // Step 6: Check if the user exists in Keycloak
        Keycloak authenticatedKeycloak = KeycloakBuilder.builder()
                .serverUrl(keycloakServerUrl)
                .realm(realm)
                .authorization(accessToken)
                .build();

        List<UserRepresentation> users = authenticatedKeycloak.realm(realm).users().search(userName);

        if (!users.isEmpty()) {
            UserRepresentation keycloakUser = users.get(0);
            String keycloakUserId = keycloakUser.getId();

            if (!isPasswordSameInKeycloak(keycloakUserId, normalizedPassword)) {
                log.debug("Updating password in Keycloak for user: {}", userName);
                ResponseEntity<String> updateResponse = updatePasswordInKeycloak(authenticatedKeycloak, keycloakUserId, normalizedPassword);
                if (!updateResponse.getStatusCode().is2xxSuccessful()) {
                    throw new BusinessException(updateResponse.getStatusCode().toString(), "Failed to update password in Keycloak.");
                }
                log.debug("Password updated successfully in Keycloak for user: {}", userName);
            } else {
                log.debug("Password already matches in Keycloak for user: {}", userName);
            }
        } else {
            // Step 6: If user does not exist in Keycloak, register in Keycloak
            ResponseEntity<String> registrationResponse = registerNewUser(accessToken,keycloakServerUrl,realm,userName, decryptedPassword);
            if (!registrationResponse.getStatusCode().is2xxSuccessful()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),"User registration failed.");
            }
        }

        // Step 7: Fetch user's access token & refresh token
        Map<String, Object> userTokens;
        try {
            userTokens = new HashMap<>(getUserAccessToken(userName, normalizedPassword, tokenUrl, clientId));

        }  catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            log.error("Thread was interrupted while fetching user access token.", ie);
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Thread interrupted while generating user token.");}
        catch (Exception e) {
            log.error("Failed to fetch user access token.", e);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),"Failed to generate user token.");
        }

        Map<String, Object> userRoles = userLoginService.fetchRolesFromOracleDB(userName);
        userTokens.put("roles", userRoles);

        try {
            JWT jwt = JWTParser.parse((String) userTokens.get("access_token"));
            String apiToken = jwtGenerateService.buildToken(jwt, userRoles);
            userTokens.put("api_token", apiToken);
        } catch (Exception e) {
            log.error("Failed to parse JWT token", e);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Failed to process authentication token");
        }

        userTokens.put("default_pref_availability", checkDefaultPref(userName));
        //check first login
        userTokens.put("first_login", userRecords.get("firstLogin"));
        String machineName = userDefaultPrefRepository.getSysHostName();
        userTokens.put("Host_Name", machineName);
        return ResponseEntity.ok(userTokens);
    }


    /**
     * Updates the user's password in Keycloak if the username exists.
     */
     ResponseEntity<String> updatePasswordInKeycloak(Keycloak authenticatedKeycloak, String userId, String newPassword) {
        log.debug("Updating password in Keycloak for user ID: {}", userId);

        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setTemporary(false);
        credentials.setType(CredentialRepresentation.PASSWORD);
        credentials.setValue(newPassword);

        authenticatedKeycloak.realm(realm).users().get(userId).resetPassword(credentials);

        log.debug("Password successfully updated for user: {}", userId);
        return ResponseEntity.ok("Password updated successfully.");
    }

    boolean isPasswordSameInKeycloak(String userName, String password) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(tokenUrl + "/protocol/openid-connect/token"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            "client_id=my-client-id&grant_type=password&username=" + userName + "&password=" + password))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200; // If 200, password is correct
        }
        catch (InterruptedException ie) {
            Thread.currentThread().interrupt(); // Properly re-interrupt the thread
            log.error("Thread interrupted while fetching user access token", ie);
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Thread interrupted while generating user token.");
        }
        catch (Exception e) {
            log.error("Error while checking password in Keycloak", e);
            return false;
        }
    }

    /**
     * Registers a new user in Keycloak if they exist in the database but not in Keycloak.
     */
    private ResponseEntity<String> registerNewUser(String accessToken, String keycloakServerUrl, String realm, String userName, String password) {
        log.debug("Registering user in Keycloak: {}", userName);

        // Create user representation
        UserRepresentation user = createUserRepresentationNew(userName, password);

        // Convert UserRepresentation to JSON
        ObjectMapper objectMapper = new ObjectMapper();
        String userJson;
        try {
            userJson = objectMapper.writeValueAsString(user);
        } catch (JsonProcessingException e) {
            log.error("Failed to convert user object to JSON", e);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),"Failed to process user data.");
        }

        // Create HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(keycloakServerUrl + "admin/realms/" + realm + "/users"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .POST(HttpRequest.BodyPublishers.ofString(userJson))
                .build();

        // Send request
        HttpClient client = HttpClient.newHttpClient();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == HttpStatus.CONFLICT.value()) {
                log.error("User already exists in Keycloak: {}", userName);
                return ResponseEntity.status(HttpStatus.CONFLICT).body("User already exists");
            } else if (response.statusCode() != HttpStatus.CREATED.value()) {
                log.error("Failed to register user in Keycloak. Status: {}, Error: {}", response.statusCode(), response.body());
                throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),"Failed User Registration. Details: " + response.body());
            }

            log.debug("User registration successful for userName: {}", userName);
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully.");

        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("Exception occurred while registering user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while calling Keycloak API.");
        }

    }


    private ResponseEntity<String> getAdminAccessToken(String userRegAdminName, String userRegAdminPassword, String tokenUrl, String clientId) throws InterruptedException, IOException {
        String requestUrl = UriComponentsBuilder.fromUriString(tokenUrl)
                .path("/protocol/openid-connect/token")
                .toUriString();
        log.debug("Requesting Keycloak token from URL: {}", requestUrl);

        // Format for application/x-www-form-urlencoded
        String requestBody = "grant_type=password" +
                "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                "&username=" + URLEncoder.encode(userRegAdminName, StandardCharsets.UTF_8) +
                "&password=" + URLEncoder.encode(userRegAdminPassword, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(requestUrl))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to fetch token. Response: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body("Failed to register user. Please contact support" + response.body());
        }
        Map<String, Object> responseMap = new ObjectMapper().readValue(response.body(), new TypeReference<Map<String, Object>>() {});
        return ResponseEntity.ok(responseMap.get("access_token").toString());
    }

    private UserRepresentation createUserRepresentationNew(String userName, String password) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(userName);
        user.setEnabled(true);
        user.setEmail(userName + GMAIL);

        CredentialRepresentation credentials = new CredentialRepresentation();
        credentials.setTemporary(false);
        credentials.setType(CredentialRepresentation.PASSWORD);
        credentials.setValue(password);

        user.setCredentials(Collections.singletonList(credentials));
        return user;
    }

    @Override
    public ResponseEntity<Map<String, String>> logout(String refreshToken) throws IOException, InterruptedException {
        log.debug("Logging out user with refresh token");
        Map<String, String> responseMap = new HashMap<>();

        String requestUrl = UriComponentsBuilder.fromUriString(tokenUrl)
                .path("/protocol/openid-connect/logout")
                .toUriString();

        String requestBody = "client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                "&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(requestUrl))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == HttpStatus.NO_CONTENT.value()) {
            log.debug("User logged out successfully");
            responseMap.put("message", "Logged out successfully");
            return ResponseEntity.ok(responseMap);
        } else {
            log.error("Failed to logout user. Status code: {}", response.statusCode());
            responseMap.put("message", "Failed to logout user");
            return ResponseEntity.status(response.statusCode()).body(responseMap);
        }
    }

    private Map<String, Object> getUserAccessToken(String userName, String password, String tokenUrl, String clientId) throws InterruptedException, IOException {
        String requestUrl = UriComponentsBuilder.fromUriString(tokenUrl)
                .path("/protocol/openid-connect/token")
                .toUriString();

        log.debug("Requesting user token from URL: {}", requestUrl);

        String requestBody = "grant_type=password" +
                "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                "&username=" + URLEncoder.encode(userName, StandardCharsets.UTF_8) +
                "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(requestUrl))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.error("Failed to fetch user token. Status Code: {} - Response: {}", response.statusCode(), response.body());
            throw new RuntimeException("Failed to authenticate user. Please check credentials.");
        }

        Map<String, Object> responseMap = new ObjectMapper().readValue(response.body(), new TypeReference<>() {});

        String accessToken = responseMap.get("access_token") != null ? responseMap.get("access_token").toString() : "";
        String refreshToken = responseMap.get("refresh_token") != null ? responseMap.get("refresh_token").toString() : "";
        String refreshExpire = responseMap.get("refresh_expires_in") != null ? responseMap.get("refresh_expires_in").toString() : "";
        String notBeforePolicy = responseMap.get("not-before-policy") != null ? responseMap.get("not-before-policy").toString() : "";
        String scope = responseMap.get("scope") != null ? responseMap.get("scope").toString() : "";
        String tokenType = responseMap.get("token_type") != null ? responseMap.get("token_type").toString() : "";
        String sessionState = responseMap.get("session_state") != null ? responseMap.get("session_state").toString() : "";
        String expiresIn = responseMap.get("expires_in") != null ? responseMap.get("expires_in").toString() : "";


        if (accessToken.isEmpty()) {
            throw new RuntimeException("Access token not found in response.");
        }

        log.debug("Token retrieved successfully for user: {}", userName);

        // Construct Map<String, String>
        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put("access_token", accessToken);
        tokenMap.put("refresh_token", refreshToken);
        tokenMap.put("refresh_expires_in", refreshExpire);
        tokenMap.put("not-before-policy", notBeforePolicy);
        tokenMap.put("scope", scope);
        tokenMap.put("token_type", tokenType);
        tokenMap.put("session_state", sessionState);
        tokenMap.put("expires_in", expiresIn);

        // Convert map to JSON string format
        return tokenMap;
    }

    /**
     * Refreshes the authentication token for a user using a refresh token.
     * If the refresh token is expired, it prompts the user to log in again.
     *
     * @param username     The username of the user requesting a new token.
     * @param refreshToken The refresh token used to obtain a new access token.
     * @return A map containing the new access token, refresh token, API token, and expiration details.
     * @throws BusinessException If the token refresh process fails or if the refresh token is expired.
     */
    public Map<String, Object> refreshUserToken(String username, String refreshToken) {
        try {
            String requestUrl = UriComponentsBuilder.fromUriString(tokenUrl)
                    .path("/protocol/openid-connect/token")
                    .toUriString();

            log.debug("Requesting token refresh from URL: {}", requestUrl);

            String requestBody = "grant_type=refresh_token" +
                    "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8) +
                    "&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(requestUrl))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != HttpStatus.OK.value()) {
                log.error("Failed to refresh token. Status: {} - Response: {}", response.statusCode(), response.body());
                
                // If refresh token is expired, try to get new tokens with username/password
                if (response.statusCode() == HttpStatus.BAD_REQUEST.value()) {
                    log.info("Refresh token expired, attempting to get new tokens with credentials");
                    throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Refresh token expired. Please login again.");
                }
                
                throw new BusinessException(String.valueOf(response.statusCode()), 
                    "Failed to refresh token: ");
            }

            Map<String, Object> responseMap = new ObjectMapper().readValue(response.body(), new TypeReference<>() {});
            
            Map<String, Object> userRoles = userLoginService.fetchRolesFromOracleDB(username);
            
            JWT jwt = JWTParser.parse((String) responseMap.get("access_token"));
            String apiToken = jwtGenerateService.buildToken(jwt, userRoles);
            responseMap.put("api_token", apiToken);

            log.debug("Token refresh successful for user: {}", username);
            return responseMap;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Properly re-interrupt the thread
            log.error("Thread was interrupted while refreshing token for user {}: {}", username, e.getMessage());
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Thread interrupted while refreshing token.");
        } catch (Exception e) {
            log.error("Error refreshing token for user {}: {}", username, e.getMessage());
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Failed to refresh token.");
        }

    }

    /**
     * Checks whether a user's default preferences exist in the system.
     *
     * This method queries the database to determine if the user has an existing default preference entry
     * in the {@code SM_USER_DFLT_PREF} table.
     *
     * @param userId The unique identifier of the user.
     * @return {@code true} if a default preference exists, otherwise {@code false}.
     */
    public boolean checkDefaultPref(String userId) {
        Integer result = userDefaultPrefRepository.checkDefaultPrefExists(userId);
        log.debug("checkDefaultPref result: {}", result);
        return result != null && result == 1; // Convert to boolean
    }
}
