package com.health.apigateway.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class LevelTwoReviewController {
    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;
    @Autowired
    private ApiEndpoints apiEndpoints;

    @PostMapping("level-two-review/compute")
    public ResponseEntity<List<Object>> forwardComputeButton(
            @RequestBody Object computeRequest) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
                .pathSegment("api", "level-two-review", "compute");

        String finalUrl = uriBuilder.toUriString();
        log.info("Forwarding request to Compute Button Service: {}", finalUrl);

        String requestBody = objectMapper.writeValueAsString(computeRequest);

        Map<String, String> headers = Map.of("Content-Type", "application/json");

        HttpResponse<String> response = apiAdapter.forwardRequest(finalUrl, "POST", requestBody, headers);

        if (response.statusCode() != HttpStatus.OK.value()) {
            log.warn("Request Compute Button Service returned error: {}", response.body());
            return ResponseEntity.status(response.statusCode()).body(Collections.emptyList());
        }

        List<Object> responseBody = objectMapper.readValue(response.body(), List.class);
        log.info("Request Compute Button Service response: {}", responseBody);

        return ResponseEntity.ok(responseBody);
    }
}

