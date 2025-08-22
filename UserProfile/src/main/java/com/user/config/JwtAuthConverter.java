//package com.user.config;
//
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.core.convert.converter.Converter;
//import org.springframework.lang.NonNull;
//import org.springframework.security.authentication.AbstractAuthenticationToken;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.jwt.JwtClaimNames;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
//import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
//import org.springframework.stereotype.Component;
//
//import java.util.Collection;
//import java.util.Map;
//import java.util.Set;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
//
///**
// * A converter that transforms a {@link Jwt} object into an {@link AbstractAuthenticationToken}.
// *
// * This component processes JSON Web Tokens (JWTs) to extract granted authorities, including
// * both default authorities from JWT claims and resource-specific roles, to construct
// * authentication tokens. It uses the {@link JwtGrantedAuthoritiesConverter} for default
// * authorities conversion and handles custom configurations such as principal attribute
// * and resource identifier for extracting roles.
// */
//
//@Component
//public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {
//    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter =
//            new JwtGrantedAuthoritiesConverter();
//
//    @Value("${jwt.auth.converter.principle-attribute}")
//    private String principleAttribute;
//    @Value("${jwt.auth.converter.resource-id}")
//    private String resourceId;
//
//    /**
//     * Converts a {@link Jwt} to an {@link AbstractAuthenticationToken}.
//     *
//     * This method processes the given {@link Jwt} to extract the granted authorities
//     * from both the default authorities derived from the JWT claims as well as resource-specific roles.
//     * It then creates and returns a {@link JwtAuthenticationToken} with the extracted authorities and
//     * principal claim name.
//     *
//     * @param jwt the JSON Web Token (JWT) object containing authentication and authorization claims.
//     * @return an {@link AbstractAuthenticationToken} instance containing the JWT, derived authorities,
//     *         and the principal claim name.
//     */
//
//    @Override
//    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
//        Collection<GrantedAuthority> authorities = Stream.concat(
//                jwtGrantedAuthoritiesConverter.convert(jwt).stream(),
//                extractResourceRoles(jwt).stream()
//        ).collect(Collectors.toSet());
//
//        return new JwtAuthenticationToken(
//                jwt,
//                authorities,
//                getPrincipleClaimName(jwt)
//        );
//    }
//
//    /**
//     * Retrieves the name of the principal claim from the provided JWT.
//     *
//     * This method determines the principal claim name to be used for authentication
//     * based on the current configuration. If a custom principal attribute is defined
//     * (`principleAttribute`), it is used as the claim name. Otherwise, the default
//     * "sub" claim name is used.
//     *
//     * @param jwt the JSON Web Token (JWT) from which the principal claim name is extracted.
//     * @return the principal claim name as a string.
//     */
//
//    private String getPrincipleClaimName(Jwt jwt) {
//        String claimName = JwtClaimNames.SUB;
//        if (principleAttribute != null) {
//            claimName = principleAttribute;
//        }
//        return jwt.getClaim(claimName);
//    }
//
//    /**
//     * Extracts resource-specific roles from the provided JWT.
//     *
//     * This method retrieves roles from the "resource_access" claim of the given JWT
//     * for a specific resource defined by the `resourceId` field. The roles are mapped
//     * to instances of {@link SimpleGrantedAuthority} with the "ROLE_" prefix.
//     *
//     * @param jwt the JSON Web Token (JWT) from which the resource roles are extracted.
//     *            It is expected to contain the "resource_access" claim with role information.
//     * @return a collection of {@link GrantedAuthority} objects representing the roles
//     *         associated with the specified resource. If no roles are found, an empty
//     *         collection is returned.
//     */
//
//    private Collection<? extends GrantedAuthority> extractResourceRoles(Jwt jwt) {
//        Map<String, Object> resourceAccess;
//        Map<String, Object> resource;
//        Collection<String> resourceRoles;
//        if (jwt.getClaim("resource_access") == null) {
//            return Set.of();
//        }
//        resourceAccess = jwt.getClaim("resource_access");
//
//        if (resourceAccess.get(resourceId) == null) {
//            return Set.of();
//        }
//        resource = (Map<String, Object>) resourceAccess.get(resourceId);
//
//        resourceRoles = (Collection<String>) resource.get("roles");
//        return resourceRoles
//                .stream()
//                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
//                .collect(Collectors.toSet());
//    }
//}