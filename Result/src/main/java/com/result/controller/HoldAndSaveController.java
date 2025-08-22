package com.result.controller;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;

import javax.validation.Valid;

import com.emlis.common.constant.CommonVariables;
import com.result.constant.Variables;
import com.result.dto.CancelButtonFlowRequestDto;
import com.result.service.LevelOneReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.result.dto.HoldTabRequestDTO;
import com.result.dto.HoldTabResponseDTO;
import com.result.exception.ResourceNotFoundException;
import com.result.service.HoldAndSaveService;

import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/result-hold-save")
//@CrossOrigin(origins = {"*"}, maxAge = -1, allowCredentials = "false")
@Slf4j
@RequiredArgsConstructor
public class HoldAndSaveController {

	private final HoldAndSaveService holdAndSaveService;
	private final LevelOneReviewService levelOneReviewService;
	@PostMapping("/specimen-hold")
	public ResponseEntity<HoldTabResponseDTO> setHoldTabForSpecimen(
			@RequestBody @Valid HoldTabRequestDTO holdTabRequestDTO,
			@RequestParam(required = false) String callingFunction) throws IOException, InterruptedException, ParseException {
		HoldTabResponseDTO result = null;
		if(holdTabRequestDTO.getWorkStationNo() == null){
			holdTabRequestDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}
		if (!StringUtils.isBlank(holdTabRequestDTO.getSpecimenNo())) {
			result = holdAndSaveService.getHoldTheSpecimen(holdTabRequestDTO, callingFunction);
		} else {
			log.info("Invalid Specimen Number:{} ");
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					"Specimen Number cannot be null or blank.");
		}
		return ResponseEntity.ok(result);
	}
	
	@PostMapping("/specimen-save")
	public ResponseEntity<HoldTabResponseDTO> setSaveResultSpecimen(
			@RequestBody @Valid HoldTabRequestDTO holdTabRequestDTO) throws IOException, InterruptedException, ParseException {
		HoldTabResponseDTO result = null;

		if(holdTabRequestDTO.getWorkStationNo() == null){
			holdTabRequestDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}
		if (!StringUtils.isBlank(holdTabRequestDTO.getSpecimenNo())) {
			result = levelOneReviewService.getWhenButtonPressed(holdTabRequestDTO);

		} else {
			log.info("Invalid Specimen Number:{} ");
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
					"Specimen Number cannot be null or blank.");
		}
		return ResponseEntity.ok(result);
	}

	/**
	 * API endpoint to handle the cancel button flow.
	 *
	 * @param requestDto the request data containing specimen and user details
	 * @return a map containing the result of the cancel operation
	 * @throws IOException if an I/O error occurs during processing
	 * @throws InterruptedException if the operation is interrupted
	 */
	@PostMapping("/cancelButton")
	public Map<String, Object> handleCancelButtonFlow(@RequestBody CancelButtonFlowRequestDto requestDto) throws IOException, InterruptedException {
		log.info("Received cancel button flow request: {}", requestDto);
		if(requestDto.getWsNo() == null){
			requestDto.setWsNo(CommonVariables.DEFAULT_WS_NO);
		}
		return holdAndSaveService.cancelButtonFlow(requestDto);
	}
}
