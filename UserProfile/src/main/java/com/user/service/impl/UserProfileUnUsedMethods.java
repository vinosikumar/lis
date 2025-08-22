package com.user.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.user.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class UserProfileUnUsedMethods {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String tokenUrl;

    @Value("${jwt.auth.converter.resource-id}")
    private String clientId;


    //Service: keyCloakServiceImpl

    private ResponseEntity<Map<String, Object>> generateUserToken(String userName, String password) {
        try {
            Map<String, Object> userTokens = getUserAccessToken(userName, password, tokenUrl, clientId);
            return ResponseEntity.ok(userTokens);
        }
        catch (InterruptedException ie) {
            Thread.currentThread().interrupt(); // Properly re-interrupt the thread
            log.error("Thread interrupted while fetching user access token", ie);
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "Thread interrupted while generating user token.");
        }
        catch (Exception e) {
            log.error("Failed to fetch user access token.", e);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(),"Failed to generate user token.");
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

}
