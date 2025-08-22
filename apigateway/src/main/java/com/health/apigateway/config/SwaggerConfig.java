package com.health.apigateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import jakarta.servlet.http.HttpServletRequest;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.function.Supplier;

/**
 * Configuration class for Swagger/OpenAPI documentation.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Configures the OpenAPI documentation with basic information and security scheme.
     *
     * @return An OpenAPI object with the API's title, version, description, and security schemes.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("EM_LIS")
                        .version("1.0")
                        .description("API documentation for em-lis application"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .name("bearer-key")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer-key"));
    }

    /**
     * Defines the public API group for OpenAPI documentation.
     *
     * @return A GroupedOpenApi object configured for the public API.
     */
    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("public")
                .pathsToMatch("/**")
                .build();
    }

    /**
     * Determines the server URL dynamically based on the current HTTP request.
     *
     * @return The dynamically constructed server URL as a String.
     * @throws IllegalStateException if the request context is not available.
     */
    private String determineServerUrl() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("Request context is not available to determine the server URL.");
        }

        HttpServletRequest request = attributes.getRequest();
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();

        StringBuilder serverUrl = new StringBuilder();
        serverUrl.append(scheme).append("://").append(serverName);

        if ((scheme.equals("http") && serverPort != 80) || (scheme.equals("https") && serverPort != 443)) {
            serverUrl.append(":").append(serverPort);
        }

        if (contextPath != null && !contextPath.isEmpty()) {
            serverUrl.append(contextPath);
        }

        return serverUrl.toString();
    }

    /**
     * Provides a Supplier for the server URL, allowing it to be used elsewhere in the application.
     *
     * @return A Supplier<String> bean that provides the server URL.
     */
    @Bean
    public Supplier<String> serverUrlSupplier() {
        return this::determineServerUrl;
    }

    /**
     * Registers a custom filter that dynamically adds the server URL to the OpenAPI specification.
     *
     * @return The FilterRegistrationBean for the OpenAPIServerUrlFilter.
     */
    @Bean
    public FilterRegistrationBean<OpenAPIServerUrlFilter> openApiServerUrlFilter(OpenAPIServerUrlFilter filter) {
        FilterRegistrationBean<OpenAPIServerUrlFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(filter);
        registrationBean.addUrlPatterns("/v3/api-docs/*");
        registrationBean.setOrder(2);
        return registrationBean;
    }
}