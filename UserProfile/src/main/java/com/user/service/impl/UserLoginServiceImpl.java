package com.user.service.impl;

import static com.user.config.PasswordEncryptionAndDecryption.encrypt;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.user.config.PasswordEncryptionAndDecryption;
import com.user.dto.UserDefaultPrefDto;
import com.user.exception.BusinessException;
import com.user.exception.InvalidInputException;
import com.user.exception.ResourceNotFoundException;
import com.user.model.UserDefaultPref;
import com.user.repository.InstallationRepository;
import com.user.repository.KeycloakRepository;
import com.user.repository.RLUserDeptRepository;
import com.user.repository.ResponsibilityRepository;
import com.user.repository.SectionRepository;
import com.user.repository.UserDefaultPrefRepository;
import com.user.repository.UserLoginRepository;
import com.user.service.KeycloakService;
import com.user.service.UserLoginService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of the UserLoginService interface that provides functionalities
 * for user validation from a data source.
 *
 * This service interacts with the UserLoginRepository for database operations
 * and handles encryption of user credentials during the validation process. It
 * also includes error handling for database and unexpected exceptions.
 */
@Service
@Slf4j
public class UserLoginServiceImpl implements UserLoginService {


	private final UserLoginRepository userLoginRepository;
	private final UserDefaultPrefRepository userDefaultPrefRepository;
	private final ResponsibilityRepository responsibilityRepository;
	private final ObjectMapper objectMapper;
	private final RLUserDeptRepository rlUserDeptRepository;
	private final SectionRepository sectionRepository;
	private final InstallationRepository installationRepository;
	private final KeycloakService keycloakService;
	private final KeycloakRepository keycloakRepository;
    private static final String RL_RESULT_ENT_SPEC_FUNCTION_ID = "RL_RESULT_ENT_SPEC";
    private static final String TEXT_EDITOR_FUNCTION_ID = "TEXT_EDITOR";
    private static final String TEXT_EDITOR_FUNCTION_NAME = "Text Result Template";
	@Value("${decrypt.key}")
    private String decryptionKey;

	public UserLoginServiceImpl(UserLoginRepository userLoginRepository,
			UserDefaultPrefRepository userDefaultPrefRepository, ResponsibilityRepository responsibilityRepository,
			ObjectMapper objectMapper, RLUserDeptRepository rlUserDeptRepository, SectionRepository sectionRepository,
			InstallationRepository installationRepository, @Lazy KeycloakService keycloakService,
			KeycloakRepository keycloakRepository) {
		this.userLoginRepository = userLoginRepository;
		this.userDefaultPrefRepository = userDefaultPrefRepository;
		this.responsibilityRepository = responsibilityRepository;
		this.objectMapper = objectMapper;
		this.rlUserDeptRepository = rlUserDeptRepository;
		this.sectionRepository = sectionRepository;
		this.installationRepository = installationRepository;
		this.keycloakService = keycloakService;
		this.keycloakRepository = keycloakRepository;
	}
    /**
     * Validates a user's credentials against the Oracle database.
     *
     * This method encrypts the provided password and verifies the user's credentials
     * using the userLoginRepository. If the credentials match, the user is considered valid.
     *
     * @param userId the unique ID of the user to validate
     * @param password the plaintext password of the user
     * @return {@code true} if the user's credentials are valid; {@code false} otherwise
     */
    @Override
    public boolean validateUserWithOracle(String userId, String password) {
        log.info("Validating user with ID: {}", userId);
        String encryptedPassword = encrypt(password);
        long count = userLoginRepository.validateUser(userId, encryptedPassword);
        if (count > 0) {
            log.info("User validation successful for ID: {}", userId);
            return true;
        } else {
            log.warn("User validation failed for ID: {}", userId);
            return false;
        }
    }

    /**
     * Fetches a list of menu IDs associated with a given responsibility name and username.
     * The method uses the responsibility name and username to fetch the relevant responsibility IDs
     * from the repository, filters them based on specific conditions, and retrieves the corresponding
     * menu IDs for applicable responsibility IDs.
     *
     * @param respName the name of the responsibility to fetch related menu IDs for
     * @param username the username of the user whose responsibilities are being queried
     * @return a list of menu IDs associated with the given responsibility name and username
     * @throws ResourceNotFoundException if no responsibilities or menu IDs are found for the provided parameters
     */
    @Override
    public List<String> getMenuIdsByRespNameAndUserId(String respName, String username) {
        log.info("Fetching responsibility IDs for responsibility Name: {} and username: {}", respName, username);
        List<String> respIds = userLoginRepository.findRespIdsByRespNameAndUserId(respName, username);

        if (respIds == null || respIds.isEmpty()) {
            log.warn("No responsibilities found for username: {} and responsibility Name: {}", username, respName);
            throw new ResourceNotFoundException("No responsibilities found for username: " + username + " and responsibility name: " + respName);
        }
        log.debug("Found {} responsibility IDs for responsibility Name: {} and username: {}", respIds.size(), respName, username);
        List<String> menuIds = new ArrayList<>();
        for (String respId : respIds) {
            log.debug("Processing responsibility ID: {}", respId);
                if ("RL_MANAGER".equalsIgnoreCase("RL_MANAGER")) {
                    log.info("Fetching menu ID for responsibility ID: {}", respId);
                    String menuId = responsibilityRepository.findMenuIdByResponsibilityId("RL_MANAGER");
                    if (menuId != null) {
                        menuIds.add(menuId);
                        log.debug("Menu ID: {} added for responsibility ID: {}", menuId, respId);
                    } else {
                        log.warn("No menu ID found for responsibility ID: {}", respId);
                    }
                } else {
                    log.debug("Skipping responsibility ID: {} as it does not match 'rl manager'", respId);
                }
        }
        if (menuIds.isEmpty()) {
            log.warn("No menu IDs found for responsibility name: {} and username: {}", respName, username);
            throw new ResourceNotFoundException("No menu IDs found for responsibility name: " + respName);
        }
        log.info("Successfully fetched menu IDs for responsibility Name: {} and username: {}", respName, username);
        return menuIds;
    }

    /**
     * Fetches the roles, including facility, responsibility, and function IDs, for a given user ID
     * from the Oracle database. The method retrieves user access details, processes them into a
     * structured format, and returns a nested map representing facilities, responsibilities, and functions.
     *
     * @param userId the unique identifier of the user whose access details are to be fetched.
     * @return a map containing the user's facilities, responsibilities, and function IDs in a structured format.
     */
    @Override
    public Map<String, Object> fetchRolesFromOracleDB(String userId) {
        log.info("Fetching facility, responsibility, and function IDs for userId: {}", userId);
        Map<String, Object> formattedResponse = new HashMap<>();
        List<Object[]> results = userLoginRepository.fetchUserAccessDetails(userId);

        if (results == null || results.isEmpty()) {
            log.debug("No Facility/Responsibility assigned for this user: {}", userId);
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "No Facility/Responsibility assigned for this user");
        }

        log.debug("Retrieved {} records for userId: {}", results.size(), userId);
        Map<String, Map<String, Object>> facilityMap = new LinkedHashMap<>();
        boolean showTextEditor = false;

        for (Object[] result : results) {
            String facilityId = result[1].toString();
            String facilityName = result[2].toString();
            String respId = result[3].toString();
            String respName = result[4].toString();
            String moduleId = result[8].toString();
            String moduleName = result[9].toString();
            String functionId = result[10].toString();
            String optionDescriptor = result[11].toString();

            log.debug("Processing row - Facility: {}, Responsibility: {}, Module: {}, Function: {}, OptionDescriptor: {}", facilityId, respId, moduleId, functionId, optionDescriptor);

            List<Map<String, Object>> sectionDetails = getSectionDetailsMap(facilityId, userId);

            facilityMap.computeIfAbsent(facilityId, f -> {
                Map<String, Object> facility = new HashMap<>();
                facility.put("facilityName", facilityName);
                facility.put("sectionDetails", sectionDetails);
                facility.put("responsibility", new LinkedHashMap<String, Map<String, Object>>());
                return facility;
            });

            Map<String, Object> facility = facilityMap.get(facilityId);
            Map<String, Map<String, Object>> responsibilityMap = objectMapper.convertValue(
                    facility.getOrDefault("responsibility", new LinkedHashMap<>()),
                    new TypeReference<Map<String, Map<String, Object>>>() {}
            );

            responsibilityMap.computeIfAbsent(respId, r -> {
                Map<String, Object> responsibility = new HashMap<>();
                responsibility.put("respName", respName);
                responsibility.put("moduleIds", new LinkedHashMap<String, Map<String, Object>>());
                return responsibility;
            });

            facility.put("responsibility", responsibilityMap);
            Map<String, Object> responsibility = responsibilityMap.get(respId);

            Map<String, Map<String, Object>> moduleMap = objectMapper.convertValue(
                    responsibility.getOrDefault("moduleIds", new LinkedHashMap<>()),
                    new TypeReference<Map<String, Map<String, Object>>>() {}
            );

            moduleMap.computeIfAbsent(moduleId, m -> {
                Map<String, Object> module = new HashMap<>();
                module.put("moduleName", moduleName);
                module.put("functionIds", new ArrayList<Map<String, String>>());
                return module;
            });

            responsibility.put("moduleIds", moduleMap);
            Map<String, Object> module = moduleMap.get(moduleId);

            List<Map<String, String>> functionList = objectMapper.convertValue(
                    module.getOrDefault("functionIds", new ArrayList<>()),
                    new TypeReference<List<Map<String, String>>>() {}
            );

            // Add function ID and Name if not already present
            Map<String, String> functionEntry = new HashMap<>();
            functionEntry.put("functionId", functionId);
            functionEntry.put("functionName", optionDescriptor);

            if (!functionList.contains(functionEntry)) {
                functionList.add(functionEntry);
            }

            // ✅ Add TEXT_EDITOR only if RL_RESULT_ENT_SPEC with exact match functionName is found
            if (RL_RESULT_ENT_SPEC_FUNCTION_ID.equals(functionId)) {
                boolean textEditorExists = functionList.stream()
                        .anyMatch(fn -> TEXT_EDITOR_FUNCTION_ID.equalsIgnoreCase(fn.get("functionId")));

                if (!textEditorExists) {
                    Map<String, String> textEditorEntry = new HashMap<>();
                    textEditorEntry.put("functionId", TEXT_EDITOR_FUNCTION_ID);
                    textEditorEntry.put("functionName", TEXT_EDITOR_FUNCTION_NAME);
                    functionList.add(textEditorEntry);
                    showTextEditor = true;
                }
            }

            module.put("functionIds", functionList);
        }

        // Check if sectionDetails is empty for all facilities
        boolean isSectionDetailsEmpty = facilityMap.values().stream()
                .map(facility -> (List<Map<String, Object>>) facility.get("sectionDetails"))
                .allMatch(sectionDetails -> sectionDetails == null || sectionDetails.isEmpty());

        if (isSectionDetailsEmpty) {
            log.warn("No department links found for any facility");
            throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "RL000-User is not linked to any Department");
        }

        String applicationVersion = getApplicationVersion();

        formattedResponse.put("userId", userId);
        formattedResponse.put("showTextEditor", showTextEditor);
        formattedResponse.put("facility", facilityMap);
        formattedResponse.put("applicationVersion", applicationVersion);

        log.info("Successfully fetched and formatted user access details for userId: {}", userId);
        return formattedResponse;
    }

    /**
     * Retrieves the default user settings for a given user ID.
     *
     * @param userId the user ID for which default settings are fetched.
     * @return a UserDefaultPrefDto object containing default preferences.
     */
    @Override
    public UserDefaultPrefDto getUserDefaultSettingsById(String userId) {
        log.debug("Fetching default settings for userId: {}", userId);
        if (userId == null || userId.isBlank()) {
            log.warn("Invalid userId: {}", userId);
            throw new InvalidInputException("User ID should not be null or empty.");
        }
        UserDefaultPref userDefaultPrefData = userLoginRepository.getUserDefaultSettingsById(userId);
        if (userDefaultPrefData == null) {
            log.warn("User ID does not exist: {}", userId);
            throw new ResourceNotFoundException("User ID does not exist.");
        }
        String respId = userDefaultPrefData.getRespId();
        String facilityId = userDefaultPrefData.getFacilityId();
        String languageId = userDefaultPrefData.getLanguageId();
        String moduleId = userDefaultPrefData.getModuleId();
        String functionId = userDefaultPrefData.getFunctionId();
        List<Object[]> userDetailsNames = userLoginRepository.getUserDetailsNamesByID(respId, facilityId, languageId, moduleId);
        log.debug("Successfully fetched default settings for userId: {}", userId);
        return mapToUserDefaultPrefDto(userId, respId, facilityId, languageId, moduleId, functionId, userDetailsNames);
    }

    private UserDefaultPrefDto mapToUserDefaultPrefDto(String userId, String respId, String facilityId,
                                                       String languageId, String moduleId, String functionId,
                                                       List<Object[]> userDetailsNames) {

        Object[] userDetail = userDetailsNames.stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("User details not found for given IDs."));
        UserDefaultPrefDto userDefaultPrefDto = new UserDefaultPrefDto();
        userDefaultPrefDto.setUserId(userId);
        userDefaultPrefDto.setRespId(respId);
        userDefaultPrefDto.setFacilityId(facilityId);
        userDefaultPrefDto.setLanguageId(languageId);
        userDefaultPrefDto.setModuleId(moduleId);
        userDefaultPrefDto.setFunctionId(functionId);
        userDefaultPrefDto.setFacilityName(userDetail[0] != null ? userDetail[0].toString() : "");
        userDefaultPrefDto.setRespName(userDetail[1] != null ? userDetail[1].toString() : "");
        userDefaultPrefDto.setLanguageName(userDetail[2] != null ? userDetail[2].toString() : "");
        userDefaultPrefDto.setModuleName(userDetail[3] != null ? userDetail[3].toString() : "");
        return userDefaultPrefDto;
    }

    /**
     * Creates or updates the default user settings for a given user ID.
     *
     * @param userId     the user ID
     * @param respId     the responsibility ID
     * @param facilityId the facility ID
     * @param languageId the language ID
     * @param moduleId   the module ID
     * @param functionId the function ID
     * @return a success message indicating whether the preferences were created or updated.
     */
    @Override
    @Transactional
    public Map<String, Object> createUserDefaultSettingsById(String userId, String respId, String facilityId,
                                                              String languageId, String moduleId, String functionId) {
        log.debug("Creating or updating default settings for userId: {}", userId);
        
        // Validate user via Keycloak
        Map<String, Object> userRecords = keycloakRepository.validateUserName(userId);
        String encryptedPassword = (userRecords.get("password") != null) ? userRecords.get("password").toString() : null;
        String decryptedPassword = PasswordEncryptionAndDecryption.decrypt(encryptedPassword, decryptionKey);
        
        try {
            ResponseEntity<Map<String, Object>> userDtls = keycloakService.login(userId, decryptedPassword);
            Map<String, Object> loginBody = userDtls.getBody();
            if (loginBody != null) {
                Map<String, Object> roles = (Map<String, Object>) loginBody.get("roles");
                if (roles != null) {
                    Map<String, Object> facilityMap = (Map<String, Object>) roles.get("facility");
                    if (facilityMap != null) {
                        // Check if the passed facilityId exists in the facility map
                        if (facilityMap.containsKey(facilityId)) {
                            Map<String, Object> facilityData = (Map<String, Object>) facilityMap.get(facilityId);
                            if (facilityData == null) {
                                throw new ResourceNotFoundException("Facility data not found for this facility");
                            }
                            List<Object> sectionDetails = (List<Object>) facilityData.get("sectionDetails");
                            if (sectionDetails == null || sectionDetails.isEmpty()) {
                                throw new ResourceNotFoundException("No department is found for this facility.");
                            }
                        } else {
                            throw new ResourceNotFoundException("Facility id " + facilityId + " is not supported.");
                        }
                    }
                }
            }
        } catch (IOException | InterruptedException | ClassCastException | NullPointerException e) {
            log.error("Error occurred in createUserDefaultSettingsById method: " + e.getMessage());
            Thread.currentThread().interrupt();
            throw new RuntimeException("Error during Keycloak authentication: " + e.getMessage());
        }
        
        // Update or create user default preferences
        String successMessage;
        if (userDefaultPrefRepository.existsByUserId(userId)) {
            log.debug("User exists, updating preferences for userId: {}", userId);
            int rowsUpdated = userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId);
            if (rowsUpdated == 0) {
                log.warn("Failed to update user preferences for userId: {}", userId);
                throw new ResourceNotFoundException("Failed to update user preferences.");
            }
            successMessage = "User default preferences updated successfully.";
        } else {
            log.debug("User does not exist, creating preferences for userId: {}", userId);
            UserDefaultPref userDefaultPref = new UserDefaultPref();
            userDefaultPref.setUserId(userId);
            userDefaultPref.setRespId(respId);
            userDefaultPref.setFacilityId(facilityId);
            userDefaultPref.setLanguageId(languageId);
            userDefaultPref.setModuleId(moduleId);
            userDefaultPref.setFunctionId(functionId);
            userDefaultPrefRepository.save(userDefaultPref);
            successMessage = "User default preferences created successfully.";
        }
        // Return the response using the key "value" to match API Gateway's response
        return Map.of("value", successMessage);
    }

    public String setUserSection(String facilityId,String userId) {

        String sectionCode = null;
        String status = null;
        int lCount = rlUserDeptRepository.countByUserIdAndFacilityId(facilityId,userId);

        if (lCount > 0) {
            status= "Y";

            try {
                sectionCode = rlUserDeptRepository.findSectionCodeByUserIdAndFacilityIdWithDefault(facilityId,userId);
                //sectionCode = foundSectionCode;
                return sectionCode;

            } catch (ResourceNotFoundException e) {
                status = "N";
                return null;
            }

        } else {
            status = "N";
            return null;
        }
    }

    public List<Map<String, Object>> getSectionDetailsMap(String facilityId, String userId) {
        log.debug("Fetching section details for facility: {} and user: {}", facilityId, userId);
        List<Map<String, Object>> sections = sectionRepository.findSectionDetailsByUserAndFacility(facilityId, userId);
        if (sections == null || sections.isEmpty()) {
            log.warn("Departments not available for User - {}", userId);
            return sections;
        }
        return sections.stream().map(this::mapSectionDetails).toList();
    }

    private Map<String, Object> mapSectionDetails(Map<String, Object> section) {
        Map<String, Object> details = new HashMap<>();
        details.put("sectionCode", getStringValue(section, "sectionCode"));
        details.put("specimenPrefix", getStringValue(section, "specimenPrefix"));
        details.put("departmentName", getStringValue(section, "shortName"));
        details.put("orderTypeCode", getStringValue(section, "orderTypeCode"));
        details.put("default_section", getDefaultSectionValue(section));
        return details;
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : "";
    }

    private String getDefaultSectionValue(Map<String, Object> section) {
        String defaultSection = getStringValue(section, "defaultSection");
        return defaultSection.isEmpty() ? "N" : defaultSection;
    }

    public String getApplicationVersion() {
        boolean isInstalled = smInstallationTabCheck();

        if (isInstalled) {
            return "4.1";
        } else {
            return "2.1";
        }
    }

    private boolean smInstallationTabCheck() {
        String queryResult = installationRepository.getInstallationStatus();
        return "Y".equalsIgnoreCase(queryResult);
    }

}
