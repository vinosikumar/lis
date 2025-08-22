package com.acknowledge.filter;

import com.acknowledge.config.ApiEndpoints;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A security filter that restricts direct access to services.
 * Ensures that requests come either from the API Gateway or allowed services.
 */
//@Slf4j
//@Component
//@Order(1)
//@RequiredArgsConstructor
public class GatewayAuthFilter{ 

//implements Filter {

//    private static final String GATEWAY_HEADER = "X-Gateway-Type";
//    private static final String GATEWAY_VALUE = "spring-cloud";
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    private final ApiEndpoints apiEndpoints;
//
//    @Override
//    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
//            throws IOException, ServletException {
//
//        HttpServletRequest httpRequest = (HttpServletRequest) request;
//        HttpServletResponse httpResponse = (HttpServletResponse) response;
//
//        String requestURI = httpRequest.getRequestURI();
//        String origin = httpRequest.getHeader("Origin");
//        String gatewayHeader = httpRequest.getHeader(GATEWAY_HEADER);
//
//        // Allow requests from Gateway with proper header
//        if (GATEWAY_VALUE.equals(gatewayHeader)) {
//            chain.doFilter(request, response);
//            return;
//        }
//
//        // Allow service-to-service calls
//        List<String> allowedServices = Arrays.asList(
//                apiEndpoints.getOrder(),
//                apiEndpoints.getResult(),
//                apiEndpoints.getUserprofile(),
//                apiEndpoints.getGateway(),
//                apiEndpoints.getFacility(),
//                apiEndpoints.getPatient(),
//                apiEndpoints.getRegistration(),
//                apiEndpoints.getTestbase()
//                // Add other allowed services as needed
//        );
//
//        if (origin != null && allowedServices.contains(origin)) {
//            chain.doFilter(request, response);
//            return;
//        }
//
//        // Block unauthorized access
//        log.warn("Unauthorized access attempt to {} - Missing or invalid gateway header", requestURI);
//
//        Map<String, Object> errorResponse = new HashMap<>();
//        errorResponse.put("errorCode", 401);
//        errorResponse.put("message", "Access denied - Service must be accessed through gateway or authorized services");
//
//        httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//        httpResponse.setContentType("application/json");
//        httpResponse.getWriter().write(objectMapper.writeValueAsString(errorResponse));
//    }
}