package com.health.apigateway.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class TestBaseController {

    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;

    @Autowired
    private ApiEndpoints apiEndpoints;

    @GetMapping("/test-codes/process-date-yn")
    public ResponseEntity<Map<String, String>> getProcessDateYn(@RequestParam String testCode) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
            .pathSegment("api", "test-codes", "process-date-yn")
            .queryParam("testCode", testCode);

        String url = uriBuilder.toUriString();

        log.debug("Forwarding request for Test Code service URL: {}", url);

        HttpResponse<String> response = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (response.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", String.valueOf(response.statusCode()));
                    put("ErrorMessage", response.body());
                }});
        }

        log.debug("Test Code service response: {}", response.body());

        Map<String, String> responseBody = new HashMap<>() {{
            put("Date", response.body());
        }};
        return ResponseEntity.ok(responseBody);
    }
}
