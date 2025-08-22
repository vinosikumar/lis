//package com.example.gateway.config;
//
//import java.util.function.Supplier;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.server.ServerWebExchange;
//import org.springframework.web.server.WebFilter;
//
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.info.Info;
//import io.swagger.v3.oas.models.security.SecurityRequirement;
//import io.swagger.v3.oas.models.security.SecurityScheme;
//
//@Configuration
//public class SwaggerConfig {
//
//    /**
//     * Configures the OpenAPI documentation with basic information and security scheme.
//     *
//     * @return An OpenAPI object with the API's title, version, description, and security schemes.
//     */
//    @Bean
//    public OpenAPI customOpenAPI() {
//        return new OpenAPI()
//                .info(new Info().title("EM_LIS")
//                        .version("1.0")
//                        .description("API documentation for EM-LIS application"))
//                .components(new io.swagger.v3.oas.models.Components()
//                        .addSecuritySchemes("bearer-key",
//                                new SecurityScheme()
//                                        .name("bearer-key")
//                                        .type(SecurityScheme.Type.HTTP)
//                                        .scheme("bearer")
//                                        .bearerFormat("JWT")))
//                .addSecurityItem(new SecurityRequirement().addList("bearer-key"));
//    }
//
//    /**
//     * Determines the server URL dynamically based on the current HTTP request in WebFlux.
//     *
//     * @param exchange ServerWebExchange containing request details
//     * @return The dynamically constructed server URL as a String.
//     */
//    private String determineServerUrl(ServerWebExchange exchange) {
//        String scheme = exchange.getRequest().getURI().getScheme();
//        String host = exchange.getRequest().getHeaders().getHost().getHostName();
//        int port = exchange.getRequest().getHeaders().getHost().getPort();
//
//        StringBuilder serverUrl = new StringBuilder();
//        serverUrl.append(scheme).append("://").append(host);
//
//        if ((scheme.equals("http") && port != 80) || (scheme.equals("https") && port != 443)) {
//            serverUrl.append(":").append(port);
//        }
//
//        return serverUrl.toString();
//    }
//
//    /**
//     * Registers a WebFlux filter to handle OpenAPI requests.
//     *
//     * @return A WebFilter for modifying OpenAPI requests.
//     */
//    @Bean
//    public WebFilter openApiWebFilter() {
//        return (exchange, chain) -> {
//            if (exchange.getRequest().getURI().getPath().startsWith("/v3/api-docs")) {
//                exchange.getResponse().getHeaders().add("Access-Control-Allow-Origin", "*");
//            }
//            return chain.filter(exchange);
//        };
//    }
//}
