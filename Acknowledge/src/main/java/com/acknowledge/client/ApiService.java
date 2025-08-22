package com.acknowledge.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import com.acknowledge.config.ApiEndpoints;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for making API calls to external services.
 * Uses Java's HttpClient to send GET requests with necessary headers.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiService {

    private final ApiEndpoints apiEndpoints;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private static final String GATEWAY_HEADER = "X-Gateway-Type";
    private static final String GATEWAY_VALUE = "spring-cloud";

    public HttpResponse<String> makeApiCallForGet(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header(GATEWAY_HEADER, GATEWAY_VALUE)
                .header("Origin", apiEndpoints.getAcknowledge())
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> makeApiCallForPost(String url, Object requestBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header(GATEWAY_HEADER, GATEWAY_VALUE)
                .header("Origin", apiEndpoints.getResult())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

}
