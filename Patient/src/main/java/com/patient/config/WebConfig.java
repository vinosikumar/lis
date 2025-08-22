// package com.patient.config;

// import lombok.RequiredArgsConstructor;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.servlet.config.annotation.CorsRegistry;
// import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// /**
//  * Configuration class for handling CORS (Cross-Origin Resource Sharing) settings.
//  * This ensures that specific origins are allowed to access the application endpoints.
//  */
// @Configuration
// @RequiredArgsConstructor
// public class WebConfig implements WebMvcConfigurer {

//     private final ApiEndpoints apiEndpoints;

//     @Override
//     public void addCorsMappings(CorsRegistry registry) {
//         // For internal patient endpoints
//         registry.addMapping("/api/patient/**")
//             .allowedOrigins(
//                 apiEndpoints.getGateway(),     
//                 apiEndpoints.getAcknowledge(), 
//                 apiEndpoints.getResult(),      
//                 apiEndpoints.getUserprofile(), 
//                 apiEndpoints.getFacility(),
//                 apiEndpoints.getOrder(),
//                 apiEndpoints.getRegistration(),
//                 apiEndpoints.getTestbase()
//             ) // Gateway URL
//             .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//             .allowedHeaders("*")
//             .exposedHeaders("X-Gateway-Type")
//             .allowCredentials(true);

//         // For external patient endpoints
//         registry.addMapping("/api/external-patient/**")
//             .allowedOrigins(
//                 apiEndpoints.getGateway(),     
//                 apiEndpoints.getAcknowledge(), 
//                 apiEndpoints.getResult(),      
//                 apiEndpoints.getUserprofile(), 
//                 apiEndpoints.getFacility(),
//                 apiEndpoints.getOrder(),
//                 apiEndpoints.getRegistration(),
//                 apiEndpoints.getTestbase()
//             )
//             .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//             .allowedHeaders("*")
//             .exposedHeaders("X-Gateway-Type")
//             .allowCredentials(true);
//     }
// }
