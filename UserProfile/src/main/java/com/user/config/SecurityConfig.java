//package com.user.config;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
//
///**
// * Security configuration for the application using Spring Security.
// *
// * This class is responsible for defining the security filter chain, configuring
// * settings such as CORS, CSRF, authentication, authorization, and session management.
// * It also integrates the application with an OAuth2 resource server using JWT tokens
// * for authentication and authorization, and applies a custom JWT authentication converter
// * for extracting authorities.
// */
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private final JwtAuthConverter jwtAuthConverter;
//
//    /**
//     * Configures the security filter chain for the application.
//     *
//     * This method sets up the security configuration using Spring Security's {@link HttpSecurity}.
//     * It disables CSRF protection, allows CORS, configures request authorization for specific endpoints,
//     * integrates with an OAuth2 resource server using JWT authentication, and sets the session management
//     * policy to stateless to support token-based authentication.
//     *
//     * @param http the HttpSecurity object provided by Spring Security, used to configure security settings
//     *             such as CORS, CSRF, request authorization, session management, and OAuth2 resource server integration.
//     * @return the configured {@link SecurityFilterChain} object.
//     * @throws Exception if an error occurs during the security configuration process.
//     */
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        return http
//            .csrf(csrf -> csrf.disable())
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers("/api/user/login").permitAll()
//                .requestMatchers("/api/user/refreshToken").permitAll()  // Make refresh token endpoint public
//                .requestMatchers("/actuator/**").permitAll().requestMatchers("/userprofile/v3/api-docs/**").permitAll()
//                .requestMatchers("/api/system/version").permitAll()
//                .anyRequest().authenticated()
//            )
//            .oauth2ResourceServer(oauth2 -> oauth2.jwt())
//            .build();
//    }
//}
