package com.user.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.user.dto.UserDefaultPrefDto;
import com.user.exception.BusinessException;
import com.user.exception.ResourceNotFoundException;
import com.user.service.FunctionControlService;
import com.user.service.KeycloakService;
import com.user.service.UserLoginService;
import com.user.service.impl.FunctionControlServiceImpl;

import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for managing user login and registration related operations.
 */

@Slf4j
@RestController
@RequestMapping("/api/user")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class UserLoginController {

    private final UserLoginService userLoginService;
    private final KeycloakService keycloakService;
    private final FunctionControlService functionControlService;


    public UserLoginController(UserLoginService userLoginService, KeycloakService keycloakService, FunctionControlServiceImpl functionControlService) {
        this.userLoginService = userLoginService;
        this.keycloakService = keycloakService;
        this.functionControlService = functionControlService;
    }


    /**
     * Registers a user in Keycloak.
     *
     * @param username the username of the user to be registered
     * @param token the authorization token required for the registration process
     * @return a ResponseEntity containing the result of the registration process
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerUserInKeycloak(@RequestParam String username, @RequestHeader("Authorization") String token) {
        log.info("Attempting to register user: {}", username);
        String result = keycloakService.registerUser(username, token);
        log.info("User registration successful for username: {}", username);
        return ResponseEntity.ok(result);
    }

    /**
     * Registers a userName in Keycloak.
     *
     * @param requestBody the request body containing username and password
     * @return ResponseEntity containing authentication details
     * @throws IOException if an I/O error occurs
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> requestBody) throws IOException, InterruptedException {
        String username = requestBody.get("username");
        String password = requestBody.get("password");
        if (username == null || username.length() < 3) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Username must be at least 3 characters long.");
        }
        if (password == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Password cannot be null.");
        }
        return keycloakService.login(username, password);
    }

    /**
     * Logs out a user by invalidating their session in Keycloak.
     *
     * @param requestBody containing the refresh token
     * @return ResponseEntity indicating the success of the logout operation
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody Map<String, String> requestBody) throws IOException, InterruptedException {
        String refreshToken = requestBody.get("refresh_token");
        if (refreshToken == null || refreshToken.isEmpty()) {
            log.debug("Refresh token is required for logout.");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Refresh token is required for logout.");
        }
        return keycloakService.logout(refreshToken);
    }

    /**
     * Validates a user's credentials against Keycloak and an Oracle database, and retrieves their roles from Oracle Database
     * if validation succeeds.
     *
     * @param userId the ID of the user being validated
     * @param password the password of the user being validated
     * @param jwt the JSON Web Token (JWT) containing the user's claims and authentication details
     * @return a {@link ResponseEntity} containing the user's roles if validation is successful
     */
//    @PostMapping("/login")
//    public ResponseEntity<Object> validateUserLogin(
//            @RequestParam String userId,
//            @RequestParam String password,
////            @RequestParam String sectionCode,
//            @AuthenticationPrincipal Jwt jwt) {
//
//        String keycloakUsername = jwt.getClaim("preferred_username");
//        log.info("Validating user login with ID: {}", userId);
//        if (!userId.equalsIgnoreCase(keycloakUsername)) {
//            log.warn("Username mismatch: Token userName '{}' does not match provided userId '{}'", keycloakUsername, userId);
//            throw new IllegalStateException("Invalid user credentials.");
//        }
//        boolean isUserValid = userLoginService.validateUserWithOracle(userId, password);
//        if (isUserValid) {
//            Map<String, Object> roles = userLoginService.fetchRolesFromOracleDB(userId);
//            log.info("UserId {} validated successfully with roles: {}", userId, roles);
//            return ResponseEntity.ok(roles);
//        } else {
//            log.warn("Invalid credentials for this userId: {}", userId);
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Invalid user credentials");
//        }
//    }

    /**
     * Validates a user's credentials against Keycloak and an Oracle database, and retrieves their roles if validation succeeds.
     *
     * @param userId the ID of the user being validated
     * @param password the password of the user being validated
     * @param jwt the JSON Web Token (JWT) containing the user's claims and authentication details
     * @return a {@link ResponseEntity} containing the user's roles if validation is successful
     */
//    @GetMapping("/validate")
//    public ResponseEntity<Object> validateUserWithRoles(
//            @RequestParam String userId,
//            @RequestParam String password,
//            @AuthenticationPrincipal Jwt jwt) {
//
//        String keycloakUsername = jwt.getClaim("preferred_username");
//        log.info("Validating user with ID: {}", userId);
//
//        if (!userId.equalsIgnoreCase(keycloakUsername)) {
//            log.warn("Username mismatch: Token username '{}' does not match provided userId '{}'", keycloakUsername, userId);
//            throw new IllegalStateException("Invalid user credentials");
//        }
//
//        boolean isUserValid = userLoginService.validateUserWithOracle(userId, password);
//        if (isUserValid) {
//            String token = jwt.getTokenValue();
//            Map<String, List<String>> roles = keycloakService.fetchRolesFromKeycloak(userId, token.replace("Bearer ", ""));
//            log.info("User {} validated successfully with roles: {}", userId, roles);
//            return ResponseEntity.ok(roles);
//        } else {
//            log.warn("Invalid credentials for userId: {}", userId);
//            throw new IllegalStateException("Invalid user credentials");
//        }
//    }


    /**
     * Retrieves a list of menu IDs associated with a specific responsibility name and username.
     *
     * @param respName the name of the responsibility for which menu IDs are being retrieved
     * @param username the username of the manager for whom menu IDs are being retrieved
     * @return a ResponseEntity containing a list of menu IDs associated with the given responsibility name and username
     */
    @GetMapping("/resp-ids")
    public ResponseEntity<List<String>> getMenuIdsForRlManager(@RequestParam String respName, @RequestParam String username) {
        log.info("Fetching menu IDs for responsibility name: {} and username: {}", respName, username);
        List<String> menuIds = userLoginService.getMenuIdsByRespNameAndUserId(respName, username);

        if (menuIds == null || menuIds.isEmpty()) {
            log.warn("No menu IDs found for responsibility name: {} and username: {}", respName, username);
            throw new ResourceNotFoundException("No menu IDs found for the specified responsibility and username.");
        }

        log.info("Successfully fetched {} menu IDs for responsibility name: {}", menuIds.size(), respName);
        return ResponseEntity.ok(menuIds);
    }

    /**
     * Retrieves the default preferences for a given user ID.
     *
     * @param userId the ID of the user whose default preferences are being retrieved
     * @return a ResponseEntity containing the user's default preference settings
     */
    @GetMapping("/default-pref")
    public ResponseEntity<UserDefaultPrefDto> getUserDefaultSettings(@RequestParam String userId) {
        log.debug("Fetching default preferences for user ID: {}", userId);
        UserDefaultPrefDto userDefaultPref = userLoginService.getUserDefaultSettingsById(userId);
        log.debug("Successfully retrieved default preferences for user ID: {}", userId);
        return ResponseEntity.ok(userDefaultPref);
    }

    /**
     * Creates default user settings based on the provided parameters.
     *
     * @param userId the ID of the user
     * @param respId the responsibility ID
     * @param facilityId the facility ID
     * @param languageId the language ID
     * @param moduleId the module ID
     * @param functionId the function ID
     * @return a ResponseEntity containing a success message
     */
    @PostMapping("/create-defaultPref")
    public ResponseEntity<Map<String, Object>> createUserDefaultSettings(@RequestParam String userId,
                                                                          @RequestParam String respId,
                                                                          @RequestParam String facilityId,
                                                                          @RequestParam String languageId,
                                                                          @RequestParam String moduleId,
                                                                          @RequestParam String functionId) {
        log.debug("Creating default settings for user ID: {}, respId: {}, facilityId: {}, languageId: {}, moduleId: {}, functionId: {}",
                  userId, respId, facilityId, languageId, moduleId, functionId);
        try {
            // Call the service and get the response with key "value"
            Map<String, Object> responseMap = userLoginService.createUserDefaultSettingsById(
                    userId, respId, facilityId, languageId, moduleId, functionId);
            log.debug("Successfully created default settings for user ID: {}", userId);
            return ResponseEntity.ok(responseMap);
        } catch (Exception e) {
            log.error("Error occurred while creating default settings for user ID: {} - {}",
                      userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(Map.of("ErrorCode", "400", "ErrorMessage", e.getMessage()));
        }
    }


    @GetMapping("/checkAssignment")
    public ResponseEntity<String> checkUserAssignment(
        @RequestParam String userId,
        @RequestParam String facilityId,
        @RequestParam String sectionCode,
        @RequestParam String languageId,
        @RequestParam String applicationVersion) {

        String userIdValidation = functionControlService.checkUserAssignment(userId, facilityId,sectionCode, languageId, applicationVersion);
        log.info("Validation successful for userId: {}", userId);
        return ResponseEntity.ok(userIdValidation);

    }

    /**
     * Refreshes the authentication token for a user.
     *
     * This endpoint accepts a JSON request body containing the username and the refresh token.
     * It returns a new set of access and refresh tokens if the refresh process is successful.
     *
     * @param requestBody A map containing "username" (String) and "refreshToken" (String).
     * @return ResponseEntity with a map containing the new access and refresh tokens.
     * @throws BusinessException If the token refresh process fails.
     */
    @PostMapping("/refreshToken")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestBody Map<String, Object> requestBody) {
        if (requestBody.get("username") == null || requestBody.get("refreshToken") == null) {
            throw new BusinessException("400", "Invalid Request");
        }
        String username = (String) requestBody.get("username");
        String refreshToken = (String) requestBody.get("refreshToken");

        log.debug("Refreshing token for user: {}", username);
        try {
            Map<String, Object> response = keycloakService.refreshUserToken(username, refreshToken);
            log.debug("Token refresh successful for user: {}", username);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error refreshing token for user {}: {}", username, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Failed to refresh token: " + e.getMessage()));
        }
    }

}
