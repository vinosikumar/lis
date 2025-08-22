package com.testbase.client;

import com.testbase.config.ApiEndpoints;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Service for making API calls to external services.
 * Uses Java's HttpClient to send GET requests with necessary headers.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiService {

    private final ApiEndpoints apiEndpoints;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private static final String GATEWAY_HEADER = "X-Gateway-Type";
    private static final String GATEWAY_VALUE = "spring-cloud";

    public HttpResponse<String> makeApiCallForGet(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header(GATEWAY_HEADER, GATEWAY_VALUE)
                .header("Origin", apiEndpoints.getTestbase())
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}