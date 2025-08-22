package com.health.apigateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;

/**
 * A servlet filter that dynamically sets the server URL in the OpenAPI specification.
 * This filter is used to ensure that the OpenAPI documentation reflects the correct server URL
 * based on the incoming HTTP request.
 */
@Component
public class OpenAPIServerUrlFilter implements Filter {

    private final Supplier<String> serverUrlSupplier;
    private final OpenAPI openAPI;

    /**
     * Constructor for OpenAPIServerUrlFilter.
     *
     * @param serverUrlSupplier A Supplier<String> that provides the server URL.
     * @param openAPI           The OpenAPI object to dynamically configure.
     */
    public OpenAPIServerUrlFilter(Supplier<String> serverUrlSupplier, OpenAPI openAPI) {
        this.serverUrlSupplier = serverUrlSupplier;
        this.openAPI = openAPI;
    }

    /**
     * Filters HTTP requests to dynamically set the server URL in the OpenAPI specification.
     * If the incoming request is an instance of HttpServletRequest, it updates the OpenAPI servers
     * with the dynamically determined server URL provided by the serverUrlSupplier.
     *
     * @param request  the incoming ServletRequest, expected to be an HttpServletRequest
     * @param response the outgoing ServletResponse
     * @param chain    the FilterChain object to pass the request and response to the next filter in the chain
     * @throws IOException      if an I/O error occurs during the filtering process
     * @throws ServletException if a servlet-specific error occurs during the filtering process
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            String serverUrl = serverUrlSupplier.get();
            openAPI.setServers(List.of(new Server().url(serverUrl)));
        }
        chain.doFilter(request, response);
    }
}
