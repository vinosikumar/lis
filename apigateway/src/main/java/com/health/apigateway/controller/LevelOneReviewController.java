package com.health.apigateway.controller;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class LevelOneReviewController {

    private final APIAdapter apiAdapter;
    private final ObjectMapper objectMapper;
    @Autowired
    private ApiEndpoints apiEndpoints;
    
    @PostMapping("level-one-review/save")
	public ResponseEntity<Object> saveReview(@RequestBody Object levelOnerequest)
			throws IOException, InterruptedException {

		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getResult())
				.pathSegment("api", "level-one-review", "save");

		String finalUrl = uriBuilder.toUriString();
		log.info("Forwarding request to Request Specimen Service: {}", finalUrl);
		String requestBody = null;
		objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
		if (null != levelOnerequest)
			requestBody = objectMapper.writeValueAsString(levelOnerequest);
		
		Map<String, String> headers = Map.of("Content-Type", "application/json");

		HttpResponse<String> response = apiAdapter.forwardRequest(finalUrl, "POST", requestBody, headers);

		if (response.statusCode() != HttpStatus.OK.value()) {
			log.warn("Request Specimen Service returned error: {}", response.body());
			return ResponseEntity.status(response.statusCode())
					.body(objectMapper.readValue(response.body(), Map.class));
		}

		Object responseBody = objectMapper.readValue(response.body(), Map.class);
		log.info("Request Specimen Service response: {}", responseBody);

		return ResponseEntity.ok(responseBody);
	}

}
