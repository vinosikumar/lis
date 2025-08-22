package com.user.service.impl;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTClaimsSet;
import com.user.exception.JwtEncryptionException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.SecureRandom;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

class JwtGenerateServiceTest {

    private JwtGenerateService jwtService;
    private final String rawSecret = "3cfa76ef14937c1c0ea519f8fc057a80fcd04a7420f8e8bcd0a7567c272e007c";
    private String base64Secret;

    @BeforeEach
    void setUp() throws Exception {
        jwtService = spy(new JwtGenerateService());
        base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        // Inject secretKey using reflection
        Field secretKeyField = JwtGenerateService.class.getDeclaredField("secretKey");
        secretKeyField.setAccessible(true);
        secretKeyField.set(jwtService, base64Secret);
    }

    private void setEncryptionKey(String key) throws Exception {
        Field field = JwtGenerateService.class.getDeclaredField("encryptionKey");
        field.setAccessible(true);
        field.set(jwtService, key);
    }

    @Test
    void testCreateSignedJWT_ValidInput_CreatesProperJWT() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "admin");
        String subject = "testUser";
        Date expiration = new Date(System.currentTimeMillis() + 3600000);

        String token = jwtService.createSignedJWT(claims, subject, expiration);
        assertNotNull(token);
        Claims parsedClaims = Jwts.parserBuilder()
                .setSigningKey(jwtService.getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        assertEquals(subject, parsedClaims.getSubject());
        assertEquals("admin", parsedClaims.get("role"));
        assertTrue(parsedClaims.getExpiration().after(new Date()));
    }

    @Test
    void testBuildToken_ValidInput_ReturnsEncryptedJWT() throws Exception {
        JWT mockJwt = mock(JWT.class);
        JWTClaimsSet mockClaimsSet = mock(JWTClaimsSet.class);

        Map<String, Object> jwtClaims = new HashMap<>();
        jwtClaims.put("email", "test@example.com");
        jwtClaims.put("preferred_username", "testuser");

        when(mockJwt.getJWTClaimsSet()).thenReturn(mockClaimsSet);
        when(mockClaimsSet.getClaims()).thenReturn(jwtClaims);
        when(mockClaimsSet.getExpirationTime()).thenReturn(new Date(System.currentTimeMillis() + 3600000));

        Map<String, Object> roles = new HashMap<>();
        roles.put("function_id", List.of("FUNC_1", "FUNC_2"));

        Map<String, Object> facilityMap = new HashMap<>();
        facilityMap.put("FAC_001", Map.of("name", "Main Hospital"));
        roles.put("facility", facilityMap);

        doReturn("signed.jwt.token").when(jwtService).createSignedJWT(anyMap(), eq("testuser"), any(Date.class));
        doReturn("encrypted.jwt.token").when(jwtService).encryptJWT("signed.jwt.token");

        String result = jwtService.buildToken(mockJwt, roles);

        assertEquals("encrypted.jwt.token", result);
    }

    @Test
    void testBuildToken_WhenJwtThrowsException_ThrowsJwtEncryptionException() throws Exception {
        JWT mockJwt = mock(JWT.class);
        when(mockJwt.getJWTClaimsSet()).thenThrow(new RuntimeException("Simulated JWT error"));

        Map<String, Object> roles = new HashMap<>();

        JwtEncryptionException exception = assertThrows(
                JwtEncryptionException.class,
                () -> jwtService.buildToken(mockJwt, roles)
        );

        assertTrue(exception.getMessage().contains("Error extracting claims from access token"));
        assertEquals("Simulated JWT error", exception.getCause().getMessage());
    }

    @Test
    void testEncryptJWT_Success_ReturnsEncryptedToken() throws Exception {
        JwtGenerateService jwtService = spy(new JwtGenerateService());

        byte[] encryptionKey = new byte[32];
        new SecureRandom().nextBytes(encryptionKey);

        doReturn(encryptionKey).when(jwtService).getEncryptionKey();

        String signedJwt = "sample.signed.jwt";

        String encryptedJwt = jwtService.encryptJWT(signedJwt);

        assertNotNull(encryptedJwt);
        assertTrue(encryptedJwt.split("\\.").length == 5);
    }

    @Test
    void testEncryptJWT_WhenEncryptionFails_ThrowsJwtEncryptionException() throws Exception {
        JwtGenerateService jwtService = spy(new JwtGenerateService());

        doThrow(new RuntimeException("Key generation failed"))
                .when(jwtService).getEncryptionKey();

        String signedJwt = "sample.signed.jwt";

        JwtEncryptionException exception = assertThrows(
                JwtEncryptionException.class,
                () -> jwtService.encryptJWT(signedJwt)
        );

        assertTrue(exception.getMessage().contains("Error encrypting JWT"));
        assertEquals("Key generation failed", exception.getCause().getMessage());
    }

    @Test
    void testGetEncryptionKey_ValidKey_Returns32ByteArray() throws Exception {
        setEncryptionKey("12345678901234567890123456789012");

        var method = JwtGenerateService.class.getDeclaredMethod("getEncryptionKey");
        method.setAccessible(true);
        byte[] result = (byte[]) method.invoke(jwtService);

        assertNotNull(result);
        assertEquals(32, result.length);
    }


    @Test
    void testGetEncryptionKey_InvalidKey_ThrowsException() throws Exception {
        setEncryptionKey("short-key");

        Exception exception = assertThrows(Exception.class, () -> {
            jwtService.getClass()
                    .getDeclaredMethod("getEncryptionKey")
                    .setAccessible(true);
            jwtService.getClass()
                    .getDeclaredMethod("getEncryptionKey")
                    .invoke(jwtService);
        });

        Throwable cause = exception.getCause();
        assertNotNull(cause);
        assertTrue(cause instanceof IllegalArgumentException);
        assertEquals("Encryption key must be exactly 32 bytes (256-bit) for A256GCM!", cause.getMessage());
    }

    @Test
    void testExtractResponsibilities_WithValidNestedStructure_AddsFunctionIds() {
        Map<String, Object> function1 = Map.of("functionId", "FUNC_1");
        Map<String, Object> function2 = Map.of("functionId", "FUNC_2");
        List<Map<String, Object>> functionList = List.of(function1, function2);

        Map<String, Object> module = new HashMap<>();
        module.put("functionIds", functionList);

        Map<String, Object> moduleIds = new HashMap<>();
        moduleIds.put("MOD_1", module);

        Map<String, Object> responsibility = new HashMap<>();
        responsibility.put("moduleIds", moduleIds);

        Map<String, Object> responsibilities = new HashMap<>();
        responsibilities.put("RESP_1", responsibility);

        Map<String, Object> facility = new HashMap<>();
        facility.put("responsibility", responsibilities);

        Set<String> functionIds = new HashSet<>();

        testExtractResponsibilitiesWrapper(facility, functionIds);

        assertEquals(Set.of("FUNC_1", "FUNC_2"), functionIds);
    }

    @Test
    void testExtractResponsibilities_NullResponsibilities_DoesNothing() {
        Map<String, Object> facility = new HashMap<>(); // no "responsibility" key
        Set<String> functionIds = new HashSet<>();

        testExtractResponsibilitiesWrapper(facility, functionIds);

        assertTrue(functionIds.isEmpty());
    }

    @Test
    void testExtractModuleIds_NullModuleIds_DoesNothing() throws Exception {
        Set<String> functionIds = new HashSet<>();
        Map<String, Object> responsibility = new HashMap<>(); // no "moduleIds"

        var method = JwtGenerateService.class.getDeclaredMethod("extractModuleIds", Map.class, Set.class);
        method.setAccessible(true);
        method.invoke(jwtService, responsibility, functionIds);

        assertTrue(functionIds.isEmpty());
    }

    @Test
    void testExtractFunctionList_NullFunctionList_DoesNothing() throws Exception {
        Set<String> functionIds = new HashSet<>();

        var method = JwtGenerateService.class.getDeclaredMethod("extractFunctionList", List.class, Set.class);
        method.setAccessible(true);
        method.invoke(jwtService, null, functionIds);

        assertTrue(functionIds.isEmpty());
    }

    void testExtractResponsibilitiesWrapper(Map<String, Object> facility, Set<String> functionIds) {
        jwtService.extractResponsibilities(facility, functionIds);
    }

    @Test
    void testAddExistingRoles_WithNonNullRoles_AddsToFunctionIds() throws Exception {
        Map<String, Object> roles = new HashMap<>();
        roles.put("roles", List.of("FUNC_A", "FUNC_B"));

        Set<String> functionIds = new HashSet<>();

        Method method = JwtGenerateService.class.getDeclaredMethod("addExistingRoles", Map.class, Set.class);
        method.setAccessible(true);

        method.invoke(jwtService, roles, functionIds);

        assertEquals(Set.of("FUNC_A", "FUNC_B"), functionIds);
    }

}
