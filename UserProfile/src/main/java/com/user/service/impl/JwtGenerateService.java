package com.user.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.user.exception.JwtEncryptionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.DirectEncrypter;
import com.nimbusds.jwt.JWT;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for generating and encrypting JWT tokens.
 * This class creates a signed JWT and then encrypts it using JWE.
 */
@Slf4j
@Service
public class JwtGenerateService {
    @Value("${security.jwt.secret-key}")
    private String secretKey;  // Make sure this matches gateway's jwt.secret.key

    @Value("${security.jwt.encryption-key}")
    private String encryptionKey; // 16-byte Base64 key

    @Value("${security.roles.lab-open}")  // Default value if not set
    private String labOpenRole; // New function ID

    /**
     * Builds a JWT token by signing and encrypting it.
     *
     * @param accessToken The access token containing user claims.
     * @param roles The roles assigned to the user.
     * @return The encrypted JWT token.
     */
    public String buildToken(JWT accessToken, Map<String, Object> roles) {
        Set<String> functionIds = extractFunctionIds(roles);
        Map<String, Object> facilities = (Map<String, Object>) roles.get("facility");
        Set<String> facilityKeys = (facilities != null) ? facilities.keySet() : new HashSet<>();

        Map<String, Object> claims = new HashMap<>();
        try {
            Map<String, Object> accessTokenClaims = accessToken.getJWTClaimsSet().getClaims();
            claims.put("email", accessTokenClaims.get("email"));
            claims.put("roles", functionIds);
            claims.put("facility_id", facilityKeys);

            // Get expiration time from access token
            Date expiration = accessToken.getJWTClaimsSet().getExpirationTime();

            // Create Signed JWT (JWS) with expiration
            String signedJWT = createSignedJWT(claims,
                (String) accessTokenClaims.get("preferred_username"),
                expiration);

            // Encrypt Signed JWT (JWE)
            return encryptJWT(signedJWT);
        } catch (Exception e) {
            throw new JwtEncryptionException("Error extracting claims from access token", e);
        }
    }

    /**
     * Creates a signed JWT with the given claims.
     *
     * @param claims The claims to be included in the JWT.
     * @param subject The subject (username) of the JWT.
     * @param expiration The expiration date of the token.
     * @return The signed JWT.
     */
    String createSignedJWT(Map<String, Object> claims, String subject, Date expiration) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(expiration)
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Retrieves the signing key for JWT.
     *
     * @return The signing key.
     */
    Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Encrypts a JWT using AES encryption.
     *
     * @param jwt The signed JWT.
     * @return The encrypted JWT.
     */
    String encryptJWT(String jwt) {
        try {
            // Create JWE Header
            JWEHeader header = new JWEHeader(JWEAlgorithm.DIR, EncryptionMethod.A256GCM);

            // Create JWE Object with Signed JWT
            JWEObject jweObject = new JWEObject(header, new Payload(jwt));

            // Encrypt using AES with a 32-byte (256-bit) key
            jweObject.encrypt(new DirectEncrypter(getEncryptionKey()));

            // Return the final JWE token
            return jweObject.serialize();
        } catch (Exception e) {
            throw new JwtEncryptionException("Error encrypting JWT", e);
        }
    }

    /**
     * Retrieves the encryption key and ensures it is 32 bytes (256-bit).
     *
     * @return The encryption key as a byte array.
     */
    byte[] getEncryptionKey() {
        byte[] keyBytes = encryptionKey.getBytes(StandardCharsets.UTF_8);

        // Ensure encryption key is exactly 32 bytes (256-bit)
        if (keyBytes.length != 32) {
            throw new IllegalArgumentException("Encryption key must be exactly 32 bytes (256-bit) for A256GCM!");
        }

        return keyBytes;
    }

    /**
     * Extracts function IDs from the user's roles.
     *
     * @param roles The roles assigned to the user.
     * @return A set of function IDs.
     */
    private Set<String> extractFunctionIds(Map<String, Object> roles) {
        Set<String> functionIds = new LinkedHashSet<>();

        addExistingRoles(roles, functionIds);
        processFacilityRoles(roles, functionIds);

        // Add lab open role from environment config
        functionIds.add(labOpenRole);

        return functionIds;
    }

    /**
     * Extracts existing roles from the user roles map.
     *
     * @param roles The roles map.
     * @param functionIds The set to store extracted function IDs.
     */
    private void addExistingRoles(Map<String, Object> roles, Set<String> functionIds) {
        List<String> rolesList = (List<String>) roles.get("roles");
        if (rolesList != null) {
            functionIds.addAll(rolesList);
        }
    }

    /**
     * Processes facility roles and extracts function IDs.
     *
     * @param roles The roles map.
     * @param functionIds The set to store extracted function IDs.
     */
    private void processFacilityRoles(Map<String, Object> roles, Set<String> functionIds) {
        Map<String, Object> facilities = (Map<String, Object>) roles.get("facility");
        if (facilities != null) {
            facilities.forEach((facilityKey, facility) -> extractResponsibilities((Map<String, Object>) facility, functionIds));
        }
    }

    /**
     * Extracts responsibilities from a facility and adds function IDs.
     *
     * @param facility The facility map.
     * @param functionIds The set to store extracted function IDs.
     */
    void extractResponsibilities(Map<String, Object> facility, Set<String> functionIds) {
        Map<String, Object> responsibilities = (Map<String, Object>) facility.get("responsibility");
        if (responsibilities == null) return;

        responsibilities.forEach((respKey, responsibility) ->
                extractModuleIds((Map<String, Object>) responsibility, functionIds));
    }

    /**
     * Extracts module IDs from a responsibility and adds function IDs.
     *
     * @param responsibility The responsibility map.
     * @param functionIds The set to store extracted function IDs.
     */
    private void extractModuleIds(Map<String, Object> responsibility, Set<String> functionIds) {
        Map<String, Object> moduleIds = (Map<String, Object>) responsibility.get("moduleIds");
        if (moduleIds == null) return;

        moduleIds.forEach((moduleKey, module) ->
                extractFunctionList((List<Map<String, Object>>) ((Map<String, Object>) module).get("functionIds"), functionIds));
    }

    /**
     * Extracts function IDs from a function list.
     *
     * @param functionList The list of functions.
     * @param functionIds The set to store extracted function IDs.
     */
    private void extractFunctionList(List<Map<String, Object>> functionList, Set<String> functionIds) {
        if (functionList != null) {
            functionList.forEach(function -> functionIds.add((String) function.get("functionId")));
        }
    }
}
