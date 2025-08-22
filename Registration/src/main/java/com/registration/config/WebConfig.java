// package com.registration.config;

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
//         registry.addMapping("/api/registration/**")
//             .allowedOrigins(
//                 apiEndpoints.getGateway(),     
//                 apiEndpoints.getAcknowledge(), 
//                 apiEndpoints.getResult(),      
//                 apiEndpoints.getUserprofile(), 
//                 apiEndpoints.getFacility(),
//                 apiEndpoints.getPatient(),
//                 apiEndpoints.getOrder(),
//                 apiEndpoints.getTestbase()
//             )
//             .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//             .allowedHeaders("*")
//             .exposedHeaders("X-Gateway-Type")
//             .allowCredentials(true);
//     }
// }