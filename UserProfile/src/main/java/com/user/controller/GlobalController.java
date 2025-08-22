package com.user.controller;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.user.service.GlobalService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/global")
@Slf4j
@RequiredArgsConstructor
public class GlobalController {

	private final GlobalService globalService;

	@PostMapping("/errorCodeDefinition")
	public ResponseEntity<List<Map<String, String>>> getErrorCodeDefinition(@RequestParam String lang,
			@RequestParam String screen, @RequestBody List<String> data) {

		log.info(
				"Entered into getErrorCodeDefinition method from screen '{}' and for language '{}' with error codes: {}",
				screen, lang, data);

		return globalService.getErrorCodeDefinition(lang, screen, data);
	}
}
