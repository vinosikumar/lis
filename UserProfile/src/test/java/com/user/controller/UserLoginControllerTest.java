package com.user.controller;

import com.user.dto.UserDefaultPrefDto;
import com.user.exception.BusinessException;
import com.user.exception.ResourceNotFoundException;
import com.user.service.FunctionControlService;
import com.user.service.KeycloakService;
import com.user.service.UserLoginService;
import com.user.service.impl.FunctionControlServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserLoginControllerTest {

    @Mock
    private UserLoginService userLoginService;

    @Mock
    private KeycloakService keycloakService;

    @Mock
    private FunctionControlService functionControlService;

    @InjectMocks
    private UserLoginController userLoginController;

    @Test
    void registerUserInKeycloak_ShouldReturnSuccess_WhenValidInput() {
        String username = "testuser";
        String token = "Bearer abc123";
        String expectedResponse = "User registered successfully";

        when(keycloakService.registerUser(username, token)).thenReturn(expectedResponse);
        ResponseEntity<String> response = userLoginController.registerUserInKeycloak(username, token);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(keycloakService, times(1)).registerUser(username, token);
    }

    @Test
    void login_ShouldReturnTokens_WhenValidCredentials() throws IOException, InterruptedException {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("username", "validuser");
        requestBody.put("password", "validpass");

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("access_token", "token123");

        when(keycloakService.login("validuser", "validpass")).thenReturn(ResponseEntity.ok(expectedResponse));

        ResponseEntity<Map<String, Object>> response = userLoginController.login(requestBody);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("token123", response.getBody().get("access_token"));
    }

    @Test
    void login_ShouldThrowException_WhenUsernameTooShort() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("username", "ab"); // < 3 characters
        requestBody.put("password", "pass");

        assertThrows(BusinessException.class, () -> {
            userLoginController.login(requestBody);
        });
    }

    @Test
    void login_ShouldThrowException_WhenPasswordIsNull() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("username", "demo");
        requestBody.put("password", null);

        assertThrows(BusinessException.class, () -> {
            userLoginController.login(requestBody);
        });
    }

    @Test
    void logout_ShouldSucceed_WithValidRefreshToken() throws IOException, InterruptedException {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("refresh_token", "validRefreshToken");

        when(keycloakService.logout("validRefreshToken")).thenReturn(ResponseEntity.ok(Map.of("status", "success")));

        ResponseEntity<Map<String, String>> response = userLoginController.logout(requestBody);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("success", response.getBody().get("status"));
    }

    @Test
    void logout_ShouldThrowException_WhenPRefreshTokenIsNull() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("refresh_token", null);

        assertThrows(BusinessException.class, () -> {
            userLoginController.logout(requestBody);
        });
    }

    @Test
    void getMenuIdsForRlManager_ShouldReturnMenuIds_WhenFound() {
        String respName = "ADMIN";
        String username = "adminuser";
        List<String> expectedMenuIds = List.of("M1", "M2", "M3");

        when(userLoginService.getMenuIdsByRespNameAndUserId(respName, username)).thenReturn(expectedMenuIds);

        ResponseEntity<List<String>> response = userLoginController.getMenuIdsForRlManager(respName, username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, response.getBody().size());
    }

    @Test
    void getMenuIdsForRlManager_ShouldThrowException_WhenNotFound() {
        String respName = "INVALID";
        String username = "nonexistent";

        when(userLoginService.getMenuIdsByRespNameAndUserId(respName, username)).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> {
            userLoginController.getMenuIdsForRlManager(respName, username);
        });
    }

    @Test
    void getUserDefaultSettings_ShouldReturnPreferences_WhenUserExists() {
        String userId = "user1";
        UserDefaultPrefDto expectedPrefs = new UserDefaultPrefDto();
        expectedPrefs.setUserId(userId);

        when(userLoginService.getUserDefaultSettingsById(userId)).thenReturn(expectedPrefs);

        ResponseEntity<UserDefaultPrefDto> response = userLoginController.getUserDefaultSettings(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(userId, response.getBody().getUserId());
    }

    @Test
    void createUserDefaultSettings_ShouldReturnSuccess_WhenValidInput() {
        Map<String, Object> expectedResponse = Map.of("status", "success");

        when(userLoginService.createUserDefaultSettingsById(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString())).thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = userLoginController.createUserDefaultSettings(
                "user1", "resp1", "fac1", "en", "mod1", "func1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("success", response.getBody().get("status"));
    }

    @Test
    void refreshToken_ShouldReturnNewTokens_WhenValid() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("username", "user1");
        requestBody.put("refreshToken", "refresh123");

        Map<String, Object> expectedResponse = Map.of("access_token", "newToken");

        when(keycloakService.refreshUserToken("user1", "refresh123")).thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = userLoginController.refreshToken(requestBody);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("newToken", response.getBody().get("access_token"));
    }

    @Test
    void refreshToken_ShouldThrowException_WhenInvalidRequest() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("username", null);

        assertThrows(BusinessException.class, () -> {
            userLoginController.refreshToken(requestBody);
        });
    }

    @Test
    void createUserDefaultSettings_ShouldReturnBadRequest_WhenServiceThrowsException() {
        String userId = "testUser";
        String respId = "RESP001";
        String facilityId = "FAC001";
        String languageId = "en";
        String moduleId = "MOD001";
        String functionId = "FUNC001";

        String errorMessage = "Database connection failed";

        when(userLoginService.createUserDefaultSettingsById(
                userId, respId, facilityId, languageId, moduleId, functionId))
                .thenThrow(new RuntimeException(errorMessage));

        ResponseEntity<Map<String, Object>> response =
                userLoginController.createUserDefaultSettings(
                        userId, respId, facilityId, languageId, moduleId, functionId);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("400", responseBody.get("ErrorCode"));
        assertEquals(errorMessage, responseBody.get("ErrorMessage"));

        verify(userLoginService, times(1))
                .createUserDefaultSettingsById(
                        userId, respId, facilityId, languageId, moduleId, functionId);
    }

    @Test
    void refreshToken_ShouldReturnUnauthorized_WhenServiceThrowsException() {
        String username = "testUser";
        String refreshToken = "validRefreshToken";
        Map<String, Object> requestBody = Map.of(
                "username", username,
                "refreshToken", refreshToken
        );

        String errorMessage = "Token refresh failed";

        when(keycloakService.refreshUserToken(username, refreshToken))
                .thenThrow(new RuntimeException(errorMessage));

        ResponseEntity<Map<String, Object>> response =
                userLoginController.refreshToken(requestBody);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        Map<String, Object> responseBody = response.getBody();
        assertNotNull(responseBody);
        assertEquals("Failed to refresh token: " + errorMessage, responseBody.get("error"));

        verify(keycloakService, times(1)).refreshUserToken(username, refreshToken);

    }

    @Test
    void checkUserAssignment_ShouldReturnValidationResult_WhenValidInput() {
        String userId = "user123";
        String facilityId = "facility456";
        String sectionCode = "SECTION_01";
        String languageId = "en";
        String applicationVersion = "1.0.0";
        String expectedResponse = "VALID_USER";

        UserLoginService userLoginService = mock(UserLoginService.class);
        KeycloakService keycloakService = mock(KeycloakService.class);
        FunctionControlServiceImpl functionControlService = mock(FunctionControlServiceImpl.class);

        UserLoginController userLoginController = new UserLoginController(userLoginService, keycloakService, functionControlService);

        when(functionControlService.checkUserAssignment(
                userId, facilityId, sectionCode, languageId, applicationVersion))
                .thenReturn(expectedResponse);

        ResponseEntity<String> response = userLoginController.checkUserAssignment(
                userId, facilityId, sectionCode, languageId, applicationVersion);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(functionControlService, times(1))
                .checkUserAssignment(userId, facilityId, sectionCode, languageId, applicationVersion);
    }


}