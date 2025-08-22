package com.user.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

public interface GlobalService {

	ResponseEntity<List<Map<String, String>>> getErrorCodeDefinition(String lang, String screen, List<String> data);

}
