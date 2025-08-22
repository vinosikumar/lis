package com.user.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

/**
 * Service interface for managing Keycloak interactions.
 */
public interface KeycloakService {

    /**
     * Registers a user in the Keycloak system.
     *
     * @param username the username of the user to register
     * @param token the authentication token for the request
     * @return a String representing the ID or confirmation status of the registered user
     */
    String registerUser(String username, String token);

    /**
     * Registers a userName in the Keycloak system.
     *
     * @param userName the username of the user to register
     * @param password the password of the user to register
     * @return a String representing the ID or confirmation status of the registered user
     */
    ResponseEntity<Map<String, Object>> login(String userName, String password) throws IOException, InterruptedException;

    /**
     * Fetches the roles assigned to a user from the Keycloak system.
     *
     * @param userId the ID of the user whose roles are to be retrieved
     * @param token the authentication token for connecting to KeycloakList<String> fetchRolesFromKeycloak(String userId,String token);
     * @return a list of strings representing the roles assigned to the user
     */
    Map<String, List<String>> fetchRolesFromKeycloak(String userId, String token);

    String updatePassword(String username, String newPassword, String token);

    /**
     * Logs out a user by invalidating their session in Keycloak.
     *
     * @param refreshToken The refresh token to invalidate
     * @return A ResponseEntity indicating the success of the logout operation
     */
    ResponseEntity<Map<String, String>> logout(String refreshToken) throws IOException, InterruptedException;

    /**
     * Refreshes the authentication token for a given user using a refresh token.
     *
     * @param username     The username of the user requesting a new token.
     * @param refreshToken The refresh token used to obtain a new access token.
     * @return A map containing the new access token, refresh token, and expiration details.
     */
    Map<String, Object> refreshUserToken(String username, String refreshToken);
}

