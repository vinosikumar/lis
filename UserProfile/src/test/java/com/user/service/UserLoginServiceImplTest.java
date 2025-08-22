package com.user.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.user.config.PasswordEncryptionAndDecryption;
import com.user.exception.BusinessException;
import com.user.exception.InvalidInputException;
import com.user.exception.ResourceNotFoundException;
import com.user.model.UserDefaultPref;
import com.user.repository.*;
import com.user.service.impl.UserLoginServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.*;

import static com.user.config.PasswordEncryptionAndDecryption.encrypt;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

class UserLoginServiceImplTest {

    @InjectMocks
    private UserLoginServiceImpl userLoginService;

    @Mock private UserLoginRepository userLoginRepository;
    @Mock private SectionRepository sectionRepository;
    @Mock private ObjectMapper objectMapper;
    @Mock private InstallationRepository installationRepository;
    @Mock private KeycloakRepository keycloakRepository;
    @Mock private KeycloakService keycloakService;
    @Mock private UserDefaultPrefRepository userDefaultPrefRepository;
    @Mock private ResponsibilityRepository responsibilityRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testValidateUserWithOracle_ValidUser() {
        String userId = "testUser";
        String password = "testPassword";
        String encryptedPassword = encrypt(password);

        when(userLoginRepository.validateUser(userId, encryptedPassword)).thenReturn(1L);

        boolean isValid = userLoginService.validateUserWithOracle(userId, password);

        assertTrue(isValid);
        verify(userLoginRepository, times(1)).validateUser(userId, encryptedPassword);
    }

    @Test
    void testValidateUserWithOracle_InvalidUser() {
        String userId = "testUser";
        String password = "testPassword";
        String encryptedPassword = encrypt(password);

        when(userLoginRepository.validateUser(userId, encryptedPassword)).thenReturn(0L);

        boolean isValid = userLoginService.validateUserWithOracle(userId, password);

        assertFalse(isValid);
        verify(userLoginRepository, times(1)).validateUser(userId, encryptedPassword);
    }

    @Test
    void testGetMenuIdsByRespNameAndUserId_Found() {
        String respName = "testResp";
        String username = "testUser";
        List<String> respIds = List.of("RL_MANAGER");
        String menuId = "menu1";

        when(userLoginRepository.findRespIdsByRespNameAndUserId(respName, username)).thenReturn(respIds);
        when(responsibilityRepository.findMenuIdByResponsibilityId("RL_MANAGER")).thenReturn(menuId);

        List<String> menuIds = userLoginService.getMenuIdsByRespNameAndUserId(respName, username);

        assertNotNull(menuIds);
        assertEquals(1, menuIds.size());
        assertEquals(menuId, menuIds.get(0));
        verify(userLoginRepository, times(1)).findRespIdsByRespNameAndUserId(respName, username);
        verify(responsibilityRepository, times(1)).findMenuIdByResponsibilityId("RL_MANAGER");
    }

    @Test
    void testGetMenuIdsByRespNameAndUserId_NotFound() {
        String respName = "testResp";
        String username = "testUser";

        when(userLoginRepository.findRespIdsByRespNameAndUserId(respName, username)).thenReturn(new ArrayList<>());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            userLoginService.getMenuIdsByRespNameAndUserId(respName, username);
        });

        assertEquals("No responsibilities found for username: testUser and responsibility name: testResp", exception.getMessage());
        verify(userLoginRepository, times(1)).findRespIdsByRespNameAndUserId(respName, username);
    }

    @Test
    void testGetMenuIdsByRespNameAndUserId_NoMenuIds() {
        String respName = "testResp";
        String username = "testUser";
        List<String> respIds = List.of("RL_MANAGER");

        when(userLoginRepository.findRespIdsByRespNameAndUserId(respName, username)).thenReturn(respIds);
        when(responsibilityRepository.findMenuIdByResponsibilityId("RL_MANAGER")).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            userLoginService.getMenuIdsByRespNameAndUserId(respName, username);
        });

        assertEquals("No menu IDs found for responsibility name: testResp", exception.getMessage());
        verify(userLoginRepository, times(1)).findRespIdsByRespNameAndUserId(respName, username);
        verify(responsibilityRepository, times(1)).findMenuIdByResponsibilityId("RL_MANAGER");
    }


    @Test
    void fetchRolesFromOracleDBSuccess(){
        String user = "userId";
        List<Object[]> dummyResponseValue1 = new ArrayList<>();
        dummyResponseValue1.add(new Object[] {
                "USER001",
                "FAC123",
                "City Hospital",
                "RESP01",
                "Lab Technician",
                "MENU001",
                "SUBMENU001",
                "SUBMENU002",
                "MOD123",
                "Laboratory Module",
                "FUNC001",
                "Access Patient Records"
        });
        List<Map<String, Object>> dummyResponseValue2 = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        dummyResponseValue2.add(row1);
        when(userLoginRepository.fetchUserAccessDetails(user)).thenReturn(dummyResponseValue1);
        when(sectionRepository.findSectionDetailsByUserAndFacility(anyString(), anyString())).thenReturn(dummyResponseValue2);
        when(objectMapper.convertValue(any(), any(TypeReference.class))).thenAnswer(invocation -> {
            TypeReference<?> typeRef = invocation.getArgument(1);
            String typeName = typeRef.getType().getTypeName();
            if (typeName.contains("Map") && !typeName.contains("List")) {
                return new HashMap<String, Map<String, Object>>();
            } else if (typeName.contains("List") && typeName.contains("Map")) {
                return new ArrayList<Map<String, String>>();
            }
            return null;
        });
        when(installationRepository.getInstallationStatus()).thenReturn("Y");
        assertNotNull(userLoginService.fetchRolesFromOracleDB(user));
    }

    @Test
    void fetchRolesFromOracleDBFailureWhenResultListIsEmpty(){
        String user = "userId";
        when(userLoginRepository.fetchUserAccessDetails(user)).thenReturn(new ArrayList<>());
        assertThrows(BusinessException.class, () -> {
            userLoginService.fetchRolesFromOracleDB(user);
        });
    }

    @Test
    void getUserDefaultSettingsByIdSuccess(){
        String user = "userId";
        UserDefaultPref dummyUserDefaultPref = new UserDefaultPref(
                "dummy_user_id",
                "RESP001",
                "FAC001",
                "EN",
                "MOD001",
                "FUNC001"
        );
        List<Object[]> dummyUserDetails = new ArrayList<>();
        dummyUserDetails.add(new Object[] {
                "City Hospital",
                "Lab Technician",
                "English (US)",
                "Laboratory Module"
        });
        when(userLoginRepository.getUserDefaultSettingsById(user)).thenReturn(dummyUserDefaultPref);
        when(userLoginRepository.getUserDetailsNamesByID(anyString(), anyString(), anyString(), anyString())).thenReturn(dummyUserDetails);
        assertNotNull(userLoginService.getUserDefaultSettingsById(user));
    }

    @Test
    void getUserDefaultSettingsByIdFailureWhenUserIdIsNull(){
        InvalidInputException invalidInputException = assertThrows(InvalidInputException.class, () ->
                userLoginService.getUserDefaultSettingsById(null)
        );
        assertEquals("User ID should not be null or empty.", invalidInputException.getMessage());
    }

    @Test
    void getUserDefaultSettingsByIdFailureWhenUserDefaultPrefNull(){
        String user = "userId";
        when(userLoginRepository.getUserDefaultSettingsById(user)).thenReturn(null);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () ->
                userLoginService.getUserDefaultSettingsById(user)
        );
        assertEquals("User ID does not exist.", resourceNotFoundException.getMessage());
    }

    @Test
    void createUserDefaultSettingsByIdSuccess() throws IOException, InterruptedException {
        String userId = "userId";
        String respId = "respId";
        String facilityId = "facility";
        String languageId = "languageId";
        String moduleId = "moduleId";
        String functionId = "functionId";
        ReflectionTestUtils.setField(userLoginService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> loginResponseMap = new HashMap<>();
        Map<String, Object> roleMap = new HashMap<>();
        Map<String, Object> facilityMap = new HashMap<>();
        Map<String, Object> facilityData = new HashMap<>();
        facilityData.put("sectionDetails", List.of("sectionDetail1", "sectionDetail2"));
        roleMap.put("facility", facilityMap);
        facilityMap.put("facility", facilityData);
        loginResponseMap.put("accessToken", "dummy_token");
        loginResponseMap.put("roles", roleMap);
        ResponseEntity<Map<String, Object>> dummyResponse = new ResponseEntity<>(loginResponseMap, HttpStatus.OK);
        when(keycloakService.login(anyString(), anyString())).thenReturn(dummyResponse);
        when(userDefaultPrefRepository.existsByUserId(userId)).thenReturn(Boolean.TRUE);
        when(userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId)).thenReturn(1);
        Map<String, Object> userDefaultSettingsById = userLoginService.createUserDefaultSettingsById(userId, respId, facilityId, languageId, moduleId, functionId);
        assertNotNull(userDefaultSettingsById);
        assertEquals("User default preferences updated successfully.", userDefaultSettingsById.get("value"));
    }

    @Test
    void createUserDefaultSettingsByIdSuccessForNewUser() throws IOException, InterruptedException {
        String userId = "userId";
        String respId = "respId";
        String facilityId = "facility";
        String languageId = "languageId";
        String moduleId = "moduleId";
        String functionId = "functionId";
        ReflectionTestUtils.setField(userLoginService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> loginResponseMap = new HashMap<>();
        Map<String, Object> roleMap = new HashMap<>();
        Map<String, Object> facilityMap = new HashMap<>();
        Map<String, Object> facilityData = new HashMap<>();
        facilityData.put("sectionDetails", List.of("sectionDetail1", "sectionDetail2"));
        roleMap.put("facility", facilityMap);
        facilityMap.put("facility", facilityData);
        loginResponseMap.put("accessToken", "dummy_token");
        loginResponseMap.put("roles", roleMap);
        ResponseEntity<Map<String, Object>> dummyResponse = new ResponseEntity<>(loginResponseMap, HttpStatus.OK);
        when(keycloakService.login(anyString(), anyString())).thenReturn(dummyResponse);
        when(userDefaultPrefRepository.existsByUserId(userId)).thenReturn(Boolean.FALSE);
        when(userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId)).thenReturn(1);
        when(userDefaultPrefRepository.save(any(UserDefaultPref.class))).thenReturn(new UserDefaultPref());
        Map<String, Object> userDefaultSettingsById = userLoginService.createUserDefaultSettingsById(userId, respId, facilityId, languageId, moduleId, functionId);
        assertNotNull(userDefaultSettingsById);
        assertEquals("User default preferences created successfully.", userDefaultSettingsById.get("value"));
    }

    @Test
    void createUserDefaultSettingsByIdFailureWhenFacilityDataIsNotFound() throws IOException, InterruptedException {
        String userId = "userId";
        String respId = "respId";
        String facilityId = "facility";
        String languageId = "languageId";
        String moduleId = "moduleId";
        String functionId = "functionId";
        ReflectionTestUtils.setField(userLoginService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> loginResponseMap = new HashMap<>();
        Map<String, Object> roleMap = new HashMap<>();
        Map<String, Object> facilityMap = new HashMap<>();
        roleMap.put("facility", facilityMap);
        facilityMap.put("facility", null);
        loginResponseMap.put("accessToken", "dummy_token");
        loginResponseMap.put("roles", roleMap);
        ResponseEntity<Map<String, Object>> dummyResponse = new ResponseEntity<>(loginResponseMap, HttpStatus.OK);
        when(keycloakService.login(anyString(), anyString())).thenReturn(dummyResponse);
        when(userDefaultPrefRepository.existsByUserId(userId)).thenReturn(Boolean.TRUE);
        when(userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId)).thenReturn(1);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> userLoginService.createUserDefaultSettingsById(userId, respId, facilityId, languageId, moduleId, functionId));
        assertEquals("Facility data not found for this facility", resourceNotFoundException.getMessage());
    }

    @Test
    void createUserDefaultSettingsByIdFailureWhenSectionDetailsIsNotFound() throws IOException, InterruptedException {
        String userId = "userId";
        String respId = "respId";
        String facilityId = "facility";
        String languageId = "languageId";
        String moduleId = "moduleId";
        String functionId = "functionId";
        ReflectionTestUtils.setField(userLoginService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> loginResponseMap = new HashMap<>();
        Map<String, Object> roleMap = new HashMap<>();
        Map<String, Object> facilityMap = new HashMap<>();
        Map<String, Object> facilityData = new HashMap<>();
        facilityData.put("sectionDetails", List.of());
        roleMap.put("facility", facilityMap);
        facilityMap.put("facility", facilityData);
        loginResponseMap.put("accessToken", "dummy_token");
        loginResponseMap.put("roles", roleMap);
        ResponseEntity<Map<String, Object>> dummyResponse = new ResponseEntity<>(loginResponseMap, HttpStatus.OK);
        when(keycloakService.login(anyString(), anyString())).thenReturn(dummyResponse);
        when(userDefaultPrefRepository.existsByUserId(userId)).thenReturn(Boolean.TRUE);
        when(userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId)).thenReturn(1);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> userLoginService.createUserDefaultSettingsById(userId, respId, facilityId, languageId, moduleId, functionId));
        assertEquals("No department is found for this facility.", resourceNotFoundException.getMessage());
    }

    @Test
    void createUserDefaultSettingsByIdFailureWhenRowsUpdatedisZero() throws IOException, InterruptedException {
        String userId = "userId";
        String respId = "respId";
        String facilityId = "facility";
        String languageId = "languageId";
        String moduleId = "moduleId";
        String functionId = "functionId";
        ReflectionTestUtils.setField(userLoginService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> loginResponseMap = new HashMap<>();
        Map<String, Object> roleMap = new HashMap<>();
        Map<String, Object> facilityMap = new HashMap<>();
        Map<String, Object> facilityData = new HashMap<>();
        facilityData.put("sectionDetails", List.of("sectionDetail1", "sectionDetail2"));
        roleMap.put("facility", facilityMap);
        facilityMap.put("facility", facilityData);
        loginResponseMap.put("accessToken", "dummy_token");
        loginResponseMap.put("roles", roleMap);
        ResponseEntity<Map<String, Object>> dummyResponse = new ResponseEntity<>(loginResponseMap, HttpStatus.OK);
        when(keycloakService.login(anyString(), anyString())).thenReturn(dummyResponse);
        when(userDefaultPrefRepository.existsByUserId(userId)).thenReturn(Boolean.TRUE);
        when(userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId)).thenReturn(0);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> userLoginService.createUserDefaultSettingsById(userId, respId, facilityId, languageId, moduleId, functionId));
        assertEquals("Failed to update user preferences.", resourceNotFoundException.getMessage());
    }

    @Test
    void createUserDefaultSettingsByIdFailureWhenFacilityIdIsInvalid() throws IOException, InterruptedException {
        String userId = "userId";
        String respId = "respId";
        String facilityId = "facility";
        String languageId = "languageId";
        String moduleId = "moduleId";
        String functionId = "functionId";
        ReflectionTestUtils.setField(userLoginService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> loginResponseMap = new HashMap<>();
        Map<String, Object> roleMap = new HashMap<>();
        Map<String, Object> facilityMap = new HashMap<>();
        Map<String, Object> facilityData = new HashMap<>();
        facilityData.put("sectionDetails", List.of("sectionDetail1", "sectionDetail2"));
        roleMap.put("facility", facilityMap);
        facilityMap.put("InvalidFacilityId", facilityData);
        loginResponseMap.put("accessToken", "dummy_token");
        loginResponseMap.put("roles", roleMap);
        ResponseEntity<Map<String, Object>> dummyResponse = new ResponseEntity<>(loginResponseMap, HttpStatus.OK);
        when(keycloakService.login(anyString(), anyString())).thenReturn(dummyResponse);
        when(userDefaultPrefRepository.existsByUserId(userId)).thenReturn(Boolean.TRUE);
        when(userDefaultPrefRepository.updateUserDefaultPref(userId, respId, facilityId, languageId, moduleId, functionId)).thenReturn(0);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> userLoginService.createUserDefaultSettingsById(userId, respId, facilityId, languageId, moduleId, functionId));
        assertEquals("Facility id " + facilityId + " is not supported.", resourceNotFoundException.getMessage());
    }
}
