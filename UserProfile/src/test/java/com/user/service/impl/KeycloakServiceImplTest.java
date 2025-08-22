package com.user.service.impl;


import com.user.exception.BusinessException;
import com.user.exception.ErrorCodes;
import com.user.exception.ResourceNotFoundException;
import com.user.repository.KeycloakRepository;
import com.user.repository.UserDefaultPrefRepository;
import com.user.service.UserLoginService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import javax.ws.rs.core.Response;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class KeycloakServiceImplTest {

    @Mock private KeycloakRepository keycloakRepository;
    @Mock private UserLoginService userLoginService;
    @Mock private JwtGenerateService jwtGenerateService;
    @Mock private UserDefaultPrefRepository userDefaultPrefRepository;
    @Mock private Keycloak keycloak;
    @Mock private RealmResource realmResource;
    @Mock private UsersResource usersResource;
    @Mock private UserResource userResource;
    @Mock private Response response;
    @Mock private ClientsResource clientsResource;
    @Mock private ClientResource clientResource;
    @Mock private ClientRepresentation clientRepresentation;
    @Mock private RolesResource rolesResource;
    @Mock private RoleResource roleResource;
    @Mock private RoleRepresentation roleRepresentation;
    @Mock private RoleMappingResource roleMappingResource;
    @Mock private RoleScopeResource roleScopeResource;
    @Mock private URI uri;
    @Mock private UserRepresentation userRepresentation;
    @Mock private HttpClient httpClientMock;
    @Mock private HttpResponse<String> httpResponseMock;

    private final String realm = "your-realm-name";


    @Spy
    @InjectMocks
    private KeycloakServiceImpl keycloakService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void registerUserSuccess(){
        String username = "username";
        String token = "token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> record1 = new HashMap<>();
        record1.put("username", "john.doe");
        record1.put("password", "123123123");
        record1.put("role", "Laboratory");
        record1.put("respId", 101);
        record1.put("facilityId", 1001);
        record1.put("facilityName", "Lab Central");
        List<Map<String, Object>> expectedResult = List.of(record1);
        when(keycloakService.getKeycloakInstance("token")).thenReturn(keycloak);
        when(keycloakRepository.findUserDetailsAndRoles(anyString())).thenReturn(expectedResult);
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.clients()).thenReturn(clientsResource);
        when(clientsResource.get(clientRepresentation.getId())).thenReturn(clientResource);
        when(clientResource.roles()).thenReturn(rolesResource);
        when(rolesResource.get(anyString())).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenReturn(roleRepresentation);
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(keycloak.realm(anyString()).users().create(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(201);
        when(response.getLocation()).thenReturn(uri);
        when(uri.getPath()).thenReturn("dummy-uri-path");
        List<ClientRepresentation> clientRepresentationList = List.of(clientRepresentation);
        when(clientsResource.findByClientId(any())).thenReturn(clientRepresentationList);
        when(usersResource.get(anyString())).thenReturn(userResource);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.clientLevel(clientRepresentation.getId())).thenReturn(roleScopeResource);
        doNothing().when(roleScopeResource).add(List.of());
        String registerUser = keycloakService.registerUser(username, token);
        assertEquals("User registered successfully in Keycloak with multiple client roles.", registerUser);
    }

    @Test
    void registerUserFailureWhenUserRecordIsEmpty(){
        String username = "username";
        String token = "token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        List<Map<String, Object>> expectedResult = List.of();
        when(keycloakService.getKeycloakInstance("token")).thenReturn(keycloak);
        when(keycloakRepository.findUserDetailsAndRoles(anyString())).thenReturn(expectedResult);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> keycloakService.registerUser(username, token));
        assertEquals("User not found in Oracle database or no matching roles.", resourceNotFoundException.getMessage());
    }

    @Test
    void registerUserFailureWhenUserIsAlreadyExists(){
        String username = "username";
        String token = "token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> record1 = new HashMap<>();
        record1.put("username", "john.doe");
        record1.put("password", "123123123");
        record1.put("role", "Laboratory");
        record1.put("respId", 101);
        record1.put("facilityId", 1001);
        record1.put("facilityName", "Lab Central");
        List<Map<String, Object>> expectedResult = List.of(record1);
        when(keycloakService.getKeycloakInstance("token")).thenReturn(keycloak);
        when(keycloakRepository.findUserDetailsAndRoles(anyString())).thenReturn(expectedResult);
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.clients()).thenReturn(clientsResource);
        when(clientsResource.get(clientRepresentation.getId())).thenReturn(clientResource);
        when(clientResource.roles()).thenReturn(rolesResource);
        when(rolesResource.get(anyString())).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenReturn(roleRepresentation);
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(keycloak.realm(anyString()).users().create(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(409);
        IllegalStateException illegalStateException = assertThrows(IllegalStateException.class, () -> keycloakService.registerUser(username, token));
        assertEquals("Conflict: User already exists in Keycloak", illegalStateException.getMessage());
    }

    @Test
    void registerUserFailureWhenUserRegisteredFailedInKeycloak(){
        String username = "username";
        String token = "token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> record1 = new HashMap<>();
        record1.put("username", "john.doe");
        record1.put("password", "123123123");
        record1.put("role", "Laboratory");
        record1.put("respId", 101);
        record1.put("facilityId", 1001);
        record1.put("facilityName", "Lab Central");
        List<Map<String, Object>> expectedResult = List.of(record1);
        when(keycloakService.getKeycloakInstance("token")).thenReturn(keycloak);
        when(keycloakRepository.findUserDetailsAndRoles(anyString())).thenReturn(expectedResult);
        when(keycloak.realm(anyString())).thenReturn(realmResource);
        when(realmResource.clients()).thenReturn(clientsResource);
        when(clientsResource.get(clientRepresentation.getId())).thenReturn(clientResource);
        when(clientResource.roles()).thenReturn(rolesResource);
        when(rolesResource.get(anyString())).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenReturn(roleRepresentation);
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(keycloak.realm(anyString()).users().create(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(404);
        RuntimeException runtimeException = assertThrows(RuntimeException.class, () -> keycloakService.registerUser(username, token));
        assertEquals("Failed to register user in Keycloak: " + response.getStatus(), runtimeException.getMessage());
    }

    @Test
    void fetchRolesFromKeycloakSuccess() {
        String username = "john.doe";
        String token = "dummy-token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        when(userRepresentation.getId()).thenReturn("user-id-123");
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.search(eq(username), eq(0), eq(1))).thenReturn(List.of(userRepresentation));
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        Map<String, List<String>> attributes = new HashMap<>();
        attributes.put("roles_id", List.of("101", "102"));
        attributes.put("roles_name", List.of("Laboratory", "Radiology"));
        attributes.put("facility_id", List.of("2001", "2002"));
        attributes.put("facility_name", List.of("Lab Central", "Scan Center"));
        when(userRepresentation.getAttributes()).thenReturn(attributes);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        Map<String, List<String>> result = keycloakService.fetchRolesFromKeycloak(username, token);
        assertNotNull(result);
        assertEquals(2, result.get("roles_id").size());
        assertEquals("Laboratory", result.get("role_name").get(0));
        assertEquals("Scan Center", result.get("facility_name").get(1));
        mockedStatic.close();
    }

    @Test
    void fetchRolesFromKeycloakFailureWhenUserListIsEmpty() {
        String username = "john.doe";
        String token = "dummy-token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        when(userRepresentation.getId()).thenReturn("user-id-123");
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.search(eq(username), eq(0), eq(1))).thenReturn(List.of());
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        Map<String, List<String>> attributes = new HashMap<>();
        attributes.put("roles_id", List.of("101", "102"));
        attributes.put("roles_name", List.of("Laboratory", "Radiology"));
        attributes.put("facility_id", List.of("2001", "2002"));
        attributes.put("facility_name", List.of("Lab Central", "Scan Center"));
        when(userRepresentation.getAttributes()).thenReturn(attributes);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> keycloakService.fetchRolesFromKeycloak(username, token));
        assertEquals("User not found in Keycloak.", resourceNotFoundException.getMessage());
        mockedStatic.close();
    }

    @Test
    void fetchRolesFromKeycloakFailureWhenUserRepresentationIsEmpty() {
        String username = "john.doe";
        String token = "dummy-token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        when(userRepresentation.getId()).thenReturn("user-id-123");
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.search(eq(username), eq(0), eq(1))).thenReturn(List.of(userRepresentation));
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        when(userRepresentation.getAttributes()).thenReturn(null);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> keycloakService.fetchRolesFromKeycloak(username, token));
        assertEquals("No roles assigned to the user.", resourceNotFoundException.getMessage());
        mockedStatic.close();
    }

    @Test
    void updatePasswordSuccess() {
        String userName = "userName";
        String newPassword = "newPassword";
        String token = "token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        when(userRepresentation.getId()).thenReturn("user-id-123");
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.searchByUsername(eq(userName), eq(true))).thenReturn(List.of(userRepresentation));
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        String updatePassword = keycloakService.updatePassword(userName, newPassword, token);
        assertEquals("Password updated successfully.", updatePassword);
        mockedStatic.close();
    }

    @Test
    void updatePasswordFailureWhenUserRepresentationIsEmpty(){
        String userName = "userName";
        String newPassword = "newPassword";
        String token = "token";
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        when(userRepresentation.getId()).thenReturn("user-id-123");
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.searchByUsername(eq(userName), eq(true))).thenReturn(List.of());
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> keycloakService.updatePassword(userName, newPassword, token));
        assertEquals("User not found in Keycloak.", resourceNotFoundException.getMessage());
        mockedStatic.close();
    }

    @Test
    void loginSuccess() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminName", "dummyUser");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminPassword", "dummyPassword");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        String userName = "userName";
        String password = "��";
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2023-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2025-12-31 23:59:59.0");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        String dummyToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String responseBody = "{ \"access_token\": \"" + dummyToken + "\" }";
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.search(eq(userName))).thenReturn(List.of(userRepresentation));
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(responseBody);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponseMock);
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        ResponseEntity<Map<String, Object>> login = keycloakService.login(userName, password);
        Map<String, Object> loginBody = login.getBody();
        assertNotNull(loginBody);
        mockedStatic.close();
        mockedHttpClientStatic.close();
    }

    @Test
    void loginFailureWhenUserRecordsIsEmpty() {
        String userName = "userName";
        String password = "��";
        when(keycloakRepository.validateUserName(anyString())).thenReturn(null);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals("Invalid Userid/Password", businessException.getExceptionMessage());
    }

    @Test
    void loginFailureWhenPasswordNotMatch() {
        String userName = "userName";
        String password = "password";
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2023-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2025-12-31 23:59:59.0");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals("Invalid Userid/Password", businessException.getExceptionMessage());
    }

    @Test
    void loginFailureWhenEffStatusEqualsD() {
        String userName = "userName";
        String password = "��";
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "D");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals("Invalid Userid/Password", businessException.getExceptionMessage());
    }

    @Test
    void loginFailureWhenCurrentTimeIsBeforeGivenTime() {
        String userName = "userName";
        String password = "��";
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2099-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2025-12-31 23:59:59.0");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals(ErrorCodes.ERROR_SM1043 + "- " + "Invalid date Effective Dates", businessException.getExceptionMessage());
    }

    @Test
    void loginFailureWhenCurrentTimeIsAfterGivenTime() {
        String userName = "userName";
        String password = "��";
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2023-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2022-12-31 23:59:59.0");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals(ErrorCodes.ERROR_SM1043 + "- " + "Invalid date Effective Dates", businessException.getExceptionMessage());
    }

    @Test
    void loginFailureWhenFailedToFetchAdminToken() throws IOException, InterruptedException {
        String userName = "userName";
        String password = "��";
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminName", "dummyUser");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminPassword", "dummyPassword");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2023-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2025-12-31 23:59:59.0");
        String dummyToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String responseBody = "{ \"access_token\": \"" + dummyToken + "\" }";
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        when(httpResponseMock.statusCode()).thenReturn(400);
        when(httpResponseMock.body()).thenReturn(responseBody);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponseMock);
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals("Failed to verify user in Keycloak. Please contact support.", businessException.getExceptionMessage());
        mockedHttpClientStatic.close();
    }

    @Test
    void loginSuccessByCreatingNewUser() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminName", "dummyUser");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminPassword", "dummyPassword");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        String userName = "userName";
        String password = "��";
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2023-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2025-12-31 23:59:59.0");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        String dummyToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String responseBody = "{ \"access_token\": \"" + dummyToken + "\" }";
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.search(eq(userName))).thenReturn(List.of());
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        when(httpResponseMock.statusCode()).thenReturn(201);
        when(httpResponseMock.body()).thenReturn(responseBody);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenAnswer(invocation -> {
                    HttpRequest request = invocation.getArgument(0);

                    if (request.uri().toString().contains("/protocol/openid-connect/token")) {
                        HttpResponse<String> tokenResponse = mock(HttpResponse.class);
                        when(tokenResponse.statusCode()).thenReturn(200);
                        when(tokenResponse.body()).thenReturn("{\"access_token\": \"" + dummyToken + "\"}");
                        return tokenResponse;
                    } else if (request.uri().toString().contains("/admin/realms/")) {
                        // Mock user creation request
                        HttpResponse<String> createUserResponse = mock(HttpResponse.class);
                        when(createUserResponse.statusCode()).thenReturn(201);
                        when(createUserResponse.body()).thenReturn("");
                        return createUserResponse;
                    } else {
                        throw new IllegalArgumentException("Unexpected request: " + request.uri());
                    }
                });
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        ResponseEntity<Map<String, Object>> login = keycloakService.login(userName, password);
        Map<String, Object> loginBody = login.getBody();
        assertNotNull(loginBody);
        mockedStatic.close();
        mockedHttpClientStatic.close();
    }

    @Test
    void loginFailureByCreatingNewUser() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "keycloakServerUrl", "http://111.11.11.111:1111/");
        ReflectionTestUtils.setField(keycloakService, "realm", "dummy");
        ReflectionTestUtils.setField(keycloakService, "decryptionKey", "7aa:qER[PP=00a0+");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminName", "dummyUser");
        ReflectionTestUtils.setField(keycloakService, "userRegAdminPassword", "dummyPassword");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        String userName = "userName";
        String password = "��";
        Map<String, Object> dummyUserData = new HashMap<>();
        dummyUserData.put("userName", "john.doe");
        dummyUserData.put("password", "123123123");
        dummyUserData.put("firstLogin", "Y");
        dummyUserData.put("effStatus", "ACTIVE");
        dummyUserData.put("effDateFrom", "2023-01-01 00:00:00.0");
        dummyUserData.put("effDateTo", "2025-12-31 23:59:59.0");
        when(keycloakRepository.validateUserName(anyString())).thenReturn(dummyUserData);
        String dummyToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String responseBody = "{ \"access_token\": \"" + dummyToken + "\" }";
        Map<String, List<String>> mockedAttributes = new HashMap<>();
        mockedAttributes.put("roles_id", List.of("101", "102"));
        mockedAttributes.put("roles_name", List.of("Doctor", "Nurse"));
        mockedAttributes.put("facility_id", List.of("2001", "2002"));
        mockedAttributes.put("facility_name", List.of("Apollo", "Fortis"));
        when(userRepresentation.getAttributes()).thenReturn(mockedAttributes);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        when(usersResource.search(eq(userName))).thenReturn(List.of());
        when(usersResource.get("user-id-123")).thenReturn(userResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(keycloak.realm("dummy")).thenReturn(realmResource);
        when(httpResponseMock.statusCode()).thenReturn(201);
        when(httpResponseMock.body()).thenReturn(responseBody);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenAnswer(invocation -> {
                    HttpRequest request = invocation.getArgument(0);

                    if (request.uri().toString().contains("/protocol/openid-connect/token")) {
                        HttpResponse<String> tokenResponse = mock(HttpResponse.class);
                        when(tokenResponse.statusCode()).thenReturn(200);
                        when(tokenResponse.body()).thenReturn("{\"access_token\": \"" + dummyToken + "\"}");
                        return tokenResponse;
                    } else if (request.uri().toString().contains("/admin/realms/")) {
                        // Mock user creation request
                        HttpResponse<String> createUserResponse = mock(HttpResponse.class);
                        when(createUserResponse.statusCode()).thenReturn(409);
                        when(createUserResponse.body()).thenReturn("");
                        return createUserResponse;
                    } else {
                        throw new IllegalArgumentException("Unexpected request: " + request.uri());
                    }
                });
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        MockedStatic<KeycloakBuilder> mockedStatic = Mockito.mockStatic(KeycloakBuilder.class);
        KeycloakBuilder builderMock = mock(KeycloakBuilder.class);
        mockedStatic.when(KeycloakBuilder::builder).thenReturn(builderMock);
        when(builderMock.serverUrl(anyString())).thenReturn(builderMock);
        when(builderMock.realm(anyString())).thenReturn(builderMock);
        when(builderMock.authorization(anyString())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(keycloak);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.login(userName, password));
        assertEquals("User registration failed.", businessException.getExceptionMessage());
        mockedStatic.close();
        mockedHttpClientStatic.close();
    }

    @Test
    void refreshUserTokenSuccess() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        String userName = "userName";
        String refreshToken = "refreshToken";
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        String referresh = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String responseBody = "{ \"access_token\": \"" + referresh + "\" }";
        when(httpResponseMock.body()).thenReturn(responseBody);
        Map<String, Object> refreshUserToken = keycloakService.refreshUserToken(userName, refreshToken);
        assertNotNull(refreshUserToken);
        mockedHttpClientStatic.close();
    }

    @Test
    void refreshUserTokenFailure() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        String userName = "userName";
        String refreshToken = "refreshToken";
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(400);
        String referresh = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String responseBody = "{ \"access_token\": \"" + referresh + "\" }";
        when(httpResponseMock.body()).thenReturn(responseBody);
        BusinessException businessException = assertThrows(BusinessException.class, () -> keycloakService.refreshUserToken(userName, refreshToken));
        assertEquals("Failed to refresh token.", businessException.getExceptionMessage());
        mockedHttpClientStatic.close();
    }

    @Test
    void logoutSuccess() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        String refreshToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(204);
        ResponseEntity<Map<String, String>> logout = keycloakService.logout(refreshToken);
        Map<String, String> logoutBody = logout.getBody();
        assertNotNull(logoutBody);
        assertEquals("Logged out successfully", logoutBody.get("message"));
        mockedHttpClientStatic.close();
    }

    @Test
    void logoutFailure() throws IOException, InterruptedException {
        ReflectionTestUtils.setField(keycloakService, "clientId", "clientDummy");
        ReflectionTestUtils.setField(keycloakService, "tokenUrl", "http://111.11.111.111:1111/dummy/mydummy");
        String refreshToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJzdWIiOiJ1c2VyLTEyMyIsIm5hbWUiOiJKb2huIERvZSIsImlhdCI6MTY5ODAwMDAwMH0."
                + "sFLKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        MockedStatic<HttpClient> mockedHttpClientStatic = mockStatic(HttpClient.class);
        mockedHttpClientStatic.when(HttpClient::newHttpClient).thenReturn(httpClientMock);
        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(404);
        ResponseEntity<Map<String, String>> logout = keycloakService.logout(refreshToken);
        Map<String, String> logoutBody = logout.getBody();
        assertNotNull(logoutBody);
        assertEquals("Failed to logout user", logoutBody.get("message"));
        mockedHttpClientStatic.close();
    }

    @Test
    void testUpdatePasswordInKeycloak_success() {
        String testRealm = "test-realm";
        String userId = "test-user-id";
        String newPassword = "newSecurePassword123";

        ReflectionTestUtils.setField(keycloakService, "realm", testRealm);

        when(keycloak.realm(testRealm)).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
        when(usersResource.get(userId)).thenReturn(userResource);
        doNothing().when(userResource).resetPassword(any(CredentialRepresentation.class));

        ResponseEntity<String> response = keycloakService.updatePasswordInKeycloak(keycloak, userId, newPassword);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Password updated successfully.", response.getBody());

        ArgumentCaptor<CredentialRepresentation> captor = ArgumentCaptor.forClass(CredentialRepresentation.class);
        verify(userResource).resetPassword(captor.capture());

        CredentialRepresentation creds = captor.getValue();
        assertNotNull(creds);
        assertEquals(newPassword, creds.getValue());
        assertFalse(creds.isTemporary());
        assertEquals(CredentialRepresentation.PASSWORD, creds.getType());
    }

    @Test
    void testIsPasswordSameInKeycloak_exceptionThrown_returnsFalse() throws Exception {
        String userName = "testuser";
        String password = "wrongpass";

        when(httpClientMock.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Simulated connection error"));

        boolean result = keycloakService.isPasswordSameInKeycloak(userName, password);

        assertFalse(result);
    }


}
