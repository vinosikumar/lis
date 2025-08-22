package com.user.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.user.repository.SmMessageViewRepository;
import com.user.service.GlobalService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GlobalServiceImpl implements GlobalService {


	private final SmMessageViewRepository smMessageViewRepository;

	@Override
	public ResponseEntity<List<Map<String, String>>> getErrorCodeDefinition(String lang, String screen, List<String> data) {
		log.info("Entered into getErrorCodeDefinition method from screen " + screen + "and for language " + screen
				+ "with error codes :" + data);
		List<Map<String, String>> response = new ArrayList<>();
		try {
			if (!data.isEmpty()) {
				for (var i = 0; i < data.size(); i++) {
					String errorMsg = smMessageViewRepository.getErrorMessage(data.get(i), lang);
					Map<String, String> errorMap = new HashMap<>();
					if ((errorMsg != null) && (!errorMsg.isBlank()) && (!errorMsg.isEmpty())) {
						errorMap.put("error_code", data.get(i));
						errorMap.put("error_message", data.get(i)+"- "+errorMsg);
					} else {
						log.info("No data found for this ErrorCode :" + data.get(i));
						errorMap.put("error_code", data.get(i));
						errorMap.put("error_message", null);
					}
					response.add(errorMap);
				}
			}
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			log.error("Error while processing data: {}", e.getMessage(), e);
			Map<String, String> errorMap = new HashMap<>();
			errorMap.put("error_code", "ERROR");
			errorMap.put("error_message", "Error while processing data: " + e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(List.of(errorMap));
		}
	}

}
