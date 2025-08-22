//package com.example.gateway.config;
//
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.info.Info;
//import io.swagger.v3.oas.models.info.Contact;
//import io.swagger.v3.oas.models.info.License;
//import io.swagger.v3.oas.models.Components;
//import io.swagger.v3.oas.models.security.SecurityScheme;
//import io.swagger.v3.oas.models.security.SecurityRequirement;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * Configuration class for OpenAPI documentation setup in the EM-LIS Gateway Service.
// * It customizes API metadata and security schemes for Swagger UI.
// */
////@Configuration
//public class OpenApiConfig {
//
////    @Bean
//    public OpenAPI customOpenAPI() {
//        return new OpenAPI()
//                .info(new Info()
//                        .title("EM-LIS Gateway API Documentation")
//                        .version("1.0")
//                        .description("API documentation for EM-LIS Gateway Service")
//                        .contact(new Contact()
//                                .name("EM-LIS Team")
//                                .email("support@em-lis.com"))
//                        .license(new License()
//                                .name("EM-LIS License")
//                                .url("http://em-lis.com/license")))
//                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
//                .components(new Components()
//                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
//                                .type(SecurityScheme.Type.HTTP)
//                                .scheme("bearer")
//                                .bearerFormat("JWT")));
//    }
//} 