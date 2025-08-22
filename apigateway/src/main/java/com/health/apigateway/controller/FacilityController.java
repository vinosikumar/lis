package com.health.apigateway.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class FacilityController {

    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;
    @Autowired
    private ApiEndpoints apiEndpoints;

    @GetMapping("/facility/{facilityId}")
    public ResponseEntity<Map<String, Object>> forwardGetMenuDetailsByResponsibilityId(@PathVariable String facilityId) throws IOException, InterruptedException {
        String url = String.format("%sapi/facility/%s", apiEndpoints.getFacility(), facilityId);
        log.info(" Enter the Facility service {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {
        });
        log.info(" Facility response {} ", responseMap);
        return ResponseEntity.ok(responseMap);
    }

}
