package com.result.controller;

import com.emlis.common.constant.CommonVariables;
import com.result.constant.Variables;
import com.result.dto.ValidateAndReflexDTO;
import com.result.dto.ValidateTestRgDTO;
import com.result.dto.ValidationRequestDTO;
import com.result.dto.ViewReflexReviewHdrDTO;
import com.result.service.ValidationAndReflexTests;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class ValidationAndReflexTestsController {

    private final ValidationAndReflexTests validationAndReflexTests;

    @PostMapping("/compute-and-validate")
    public ResponseEntity<ValidateAndReflexDTO> computeAndValidate(@RequestBody ValidationRequestDTO validationRequestDTO, @RequestParam(required = false) String callingFunction) throws IOException, ParseException, InterruptedException {

        if(validationRequestDTO.getWsNo() == null){
            validationRequestDTO.setWsNo(CommonVariables.DEFAULT_WS_NO);
        }

        if (Variables.FIRST_LEVEL_REVIEW.equals(callingFunction)) {
            return ResponseEntity.ok(validationAndReflexTests.flrWhenButtonPressed(validationRequestDTO));
        } else if( Variables.SECOND_LEVEL_REVIEW.equals(callingFunction)){
            return ResponseEntity.ok(validationAndReflexTests.slrWhenButtonPressed(validationRequestDTO));
        } else{
            return ResponseEntity.ok(validationAndReflexTests.whenButtonPressed(validationRequestDTO, callingFunction));
        }
    }
    /**
     * ok button API
     * @param userId
     * @param languageId
     * @return
     * @throws IOException
     */
    @GetMapping("/compute-and-validate/ok")
    public ResponseEntity<Map<String, Object>> computeAndValidateOk(@RequestParam(required = true) String userId,
            @RequestParam(required = true) String languageId) throws IOException {
        return ResponseEntity.ok(validationAndReflexTests.viewReflexReviewDetailsAlert(userId, languageId));
    }

    @PostMapping("/compute-and-validate/alertYes")
    public ResponseEntity<Map<String, Object>> computeAndValidateYesButton(@RequestBody ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException {
       if(validationRequestDTO.getWsNo()==null){
           validationRequestDTO.setWsNo(CommonVariables.DEFAULT_WS_NO);
       }
        return ResponseEntity.ok(validationAndReflexTests.whenAlertBoxClickedYes(validationRequestDTO));
    }

    @PostMapping("/update-reflex-review")
    public void updateReflexReview(@RequestBody ViewReflexReviewHdrDTO viewReflexReviewHdrDTO) {
        validationAndReflexTests.updatePathReviewStatusOnListChange(viewReflexReviewHdrDTO);
    }

    @PostMapping("/insert-validate-tests-rg")
    public void insertValidateTestsRg(@RequestBody ValidateTestRgDTO validateTestRgDTO) {
        validationAndReflexTests.insertValidateTestsRg(validateTestRgDTO);
    }
}
