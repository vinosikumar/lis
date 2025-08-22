package com.result.controller;

import com.emlis.common.constant.CommonVariables;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.constant.Variables;
import com.result.dto.HoldTabRequestDTO;
import com.result.dto.LevelOneReviewSaveRequestDTO;
import com.result.service.ViewPrintDraftCopyService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;

@RestController
@RequestMapping("/api/result-entry")
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@Slf4j
@RequiredArgsConstructor
public class ViewPrintDraftCopyController {

    private final ViewPrintDraftCopyService viewPrintDraftCopyService;
	private final ObjectMapper objectMapper;

	/**
	 * Handles the request to generate and retrieve the draft copy of a document.
	 *
	 * @param holdTabRequestDTO the request data containing necessary details for generating the draft copy
	 * @return ResponseEntity containing the document URL as a string
	 * @throws IOException if an I/O error occurs during processing
	 * @throws InterruptedException if the thread executing is interrupted
	 * @throws ParseException if an error occurs while parsing data
	 */
	@PostMapping("/viewPrintDraft")
	public ResponseEntity<String> viewPrintDraftCopyDocument(@RequestBody HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException, ParseException {
		StringBuilder stringBuilder = new StringBuilder();
		if(holdTabRequestDTO.getWorkStationNo() == null){
			holdTabRequestDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}
		if(Variables.FIRST_LEVEL_REVIEW.equals(holdTabRequestDTO.getCallingFunction())) {
			stringBuilder.append(viewPrintDraftCopyService.saveWithoutRelViewDraft(objectMapper.convertValue(holdTabRequestDTO, LevelOneReviewSaveRequestDTO.class)));
		} else {
			stringBuilder.append(viewPrintDraftCopyService.viewPrintDraftCopyDocument(holdTabRequestDTO));
		}
		return ResponseEntity.ok(stringBuilder.toString());
	}
}
