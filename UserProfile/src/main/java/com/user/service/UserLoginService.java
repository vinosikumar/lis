package com.user.service;

import com.user.dto.UserDefaultPrefDto;

import java.util.List;
import java.util.Map;

/**
 * Service interface for managing user login functionality.
 * Provides methods for validating user credentials with an Oracle database.
 */
public interface UserLoginService {

    /**
     * Validates the user credentials by checking against an Oracle database.
     *
     * @param userId the ID of the user being validated
     * @param password the password associated with the user ID
     * @return true if the user credentials are valid, false otherwise
     */
    boolean validateUserWithOracle(String userId, String password);
    /**
     * Retrieves the list of menu IDs associated with a specific responsibility name and username.
     *
     * @param respName the name of the responsibility.
     * @param username the user ID of the associated user.
     * @return a list of menu IDs that match the given responsibility name and username.
     */
    List<String> getMenuIdsByRespNameAndUserId(String respName, String username);

    /**
     * Fetches the roles and access details of a user from the Oracle database.
     *
     * @param userId the ID of the user whose roles need to be fetched.
     * @return a map containing the user's facility, responsibility, and function details.
     */
    Map<String, Object> fetchRolesFromOracleDB(String userId);

    /**
     * Retrieves the default preferences of a user based on their user ID.
     *
     * @param userId the ID of the user whose default preferences are to be retrieved.
     * @return a {@link UserDefaultPrefDto} object containing the user's default settings.
     */
    UserDefaultPrefDto getUserDefaultSettingsById(String userId);

    /**
     * Creates default user settings with the provided parameters.
     *
     * @param userId      the ID of the user for whom default settings are to be created.
     * @param respId      the responsibility ID associated with the user.
     * @param facilityId  the facility ID where the user is assigned.
     * @param languageId  the preferred language ID of the user.
     * @param moduleId    the module ID related to the user settings.
     * @param functionId  the function ID defining user access.
     * @return a success message or relevant status message.
     */
    Map<String, Object> createUserDefaultSettingsById(String userId, String respId, String facilityId, String languageId, String moduleId, String functionId);

    String getApplicationVersion();
}
