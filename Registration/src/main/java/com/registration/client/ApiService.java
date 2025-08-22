package com.registration.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.config.ApiEndpoints;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for making HTTP API calls.
 * Provides utility methods for sending GET and POST requests using {@link HttpClient}.
 */
@Slf4j
@Service
public class ApiService {

    private static final String GATEWAY_HEADER = "X-Gateway-Type";
    private static final String GATEWAY_VALUE = "spring-cloud";

    private final HttpClient httpClient;

    private final ApiEndpoints apiEndpoints;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Default constructor initializing the HTTP client.
     */
    public ApiService(ApiEndpoints apiEndpoints) {
        this.apiEndpoints = apiEndpoints;
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Makes an HTTP GET request to the specified URL.
     *
     * @param url The URL to which the GET request is sent.
     * @return The HTTP response containing the response body as a string.
     * @throws IOException          If an I/O error occurs during the request.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    public HttpResponse<String> makeApiCallForGet(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header(GATEWAY_HEADER, GATEWAY_VALUE)
            .header("Origin", apiEndpoints.getRegistration())
            .GET()
            .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Makes an HTTP POST request to the specified URL with the provided request body.
     *
     * @param url         The URL to which the POST request is sent.
     * @param requestBody The JSON string representing the request payload.
     * @return The HTTP response containing the response body as a string.
     * @throws IOException          If an I/O error occurs during the request.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    public HttpResponse<String> makeApiCallForPost(String url, String requestBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header(GATEWAY_HEADER, GATEWAY_VALUE)
            .header("Origin", apiEndpoints.getRegistration())
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Makes an HTTP Put request to the specified URL.
     *
     * @param url The URL to which the Put request is sent.
     * @return The HTTP response containing the response body as a string.
     * @throws IOException          If an I/O error occurs during the request.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    public HttpResponse<String> makeApiCallForPut(String url, Object requestBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header(GATEWAY_HEADER, GATEWAY_VALUE)
            .header("Origin", apiEndpoints.getRegistration())
            .PUT(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
            .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
