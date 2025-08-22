package com.example.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import com.example.gateway.constant.FunctionID;
import com.example.gateway.security.JwtAuthenticationFilter;

/**
 * Security configuration for the EM-LIS Gateway using Spring WebFlux Security.
 * This class defines access control rules for different API endpoints
 * and integrates JWT-based authentication.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http, JwtAuthenticationFilter jwtAuthFilter) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(auth -> auth
                    .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // Registration endpoint - must be first
                .pathMatchers(HttpMethod.POST, "/api/gateway/userProfile/login").permitAll()
                .pathMatchers(HttpMethod.POST, "/api/gateway/userProfile/refreshToken/**").permitAll()
                .pathMatchers(HttpMethod.GET, "/api/gateway/system/version").permitAll()

                // Other public endpoints
                .pathMatchers(
                    "/actuator/**",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/webjars/**" ,
                    "/acknowledge/v3/api-docs/**",
                    "/testbase/v3/api-docs/**",
                    "/facility/v3/api-docs/**",
                    "/order/v3/api-docs/**",
                    "/patient/v3/api-docs/**",
                    "/registration/v3/api-docs/**",
                    "/userprofile/v3/api-docs/**",
                    "/result/v3/api-docs/**",
                    "/v3/api-docs","/api/gateway/swagger/**"
                ).permitAll()

                // UserProfile Service Endpoints
                .pathMatchers("/swagger-ui.html").permitAll()
                .pathMatchers("/api/gateway/userProfile/logout").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/pin/change").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/password/change").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/userProfile/validate").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/userProfile/responsibilities/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/userProfile/default-pref").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/system/version").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/resp-ids").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/menu-options/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/checkAssignment").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Registration Service Endpoints
                .pathMatchers("/api/gateway/registration/searchBySpecimenNo/**").hasAuthority(FunctionID.RL_SPEC_REG.getAuthority())
                .pathMatchers("/api/gateway/registration/searchBySpecimenNoAck/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/submitRegistration").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/validate/specRegdDateTime").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/validate/specRecdDateTime").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/registration/validate-perform-site").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())


                // Result Entry Service Endpoints
                .pathMatchers("/api/gateway/result-entry/list-of-specimens/**").hasAuthority(FunctionID.RL_RESULT_ENT_SPEC.getAuthority())
                .pathMatchers("/api/gateway/result-entry/patient-markers/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/patient-results/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/patient-details/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/investigation-details/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/first-review/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/previous-result/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/save").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/hold").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/get-images").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/upload-images").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/view-images").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/result-entry/delete-images").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/templates/save-template").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/templates/insert").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/templates/*").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/templates/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/templates/validate-templateCode").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/templates/save-status").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())



                 // Acknowledge Service Endpoints
                .pathMatchers("/api/gateway/acknowledge-and-verify/**").hasAuthority(FunctionID.RL_SPEC_VERIFY.getAuthority())
                .pathMatchers("/api/gateway/specimenDetailsForAckAndVerify/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/getCategoryYear").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Level One Review Service Endpoints
                .pathMatchers("/api/gateway/level-one-review/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Level Two Review Service Endpoints
                .pathMatchers("/api/gateway/level-two-review/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Order Service Endpoints
                .pathMatchers("/api/gateway/populate-order-tests/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/categoryFields/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/clinicalComments/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/UsersList/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/clinicalHistory/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/validate-orderId/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/referredTests/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/dept-instructions/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/hospitalOrdersList/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/testDetails/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/hospitalOrdersDetails/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/searchOrders/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/processRequestComment/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/processClinicalDesc/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/process-order/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/check-specimenNo/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/validate-gtt/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Patient Service Endpoints
                .pathMatchers("/api/gateway/patient/patient-details/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/name-prefix/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/birthPlaces/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/languages/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/marital-status/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/category-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/country-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/race-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/religion-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/ethnicity-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/area-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/town-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/region-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/postal-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/relationship-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/occupation-class-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/occupation-code/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/referrals/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/external-patient/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/referralPatientDetails/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/specimenCodeAndDescription/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/doctorData/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/save-new-patient-details/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/encounterLists/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/selectReferral/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/performSiteCodeAndDescription/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/externalPatientDetails/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/filterByDoctorName/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/orderListByEncounter/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/searchDoctorName/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/encounterOrdersDetails/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/sourceCodeAndDescription/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/EncounterByEpisodeId/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())
                .pathMatchers("/api/gateway/patient/getPatientChart/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Test Base Service Endpoints
                .pathMatchers("/api/gateway/test-codes/process-date-yn/**").hasAuthority(FunctionID.RL_LAB_OPEN.getAuthority())

                // Default: require authentication for any other endpoint
                .anyExchange().authenticated()
            )
            .addFilterAt(jwtAuthFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
            .build();
    }
} 