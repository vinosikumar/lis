package com.first_review.controller;

import com.first_review.exception.BusinessException;
import com.first_review.service.ModificationReasonCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/first-review")
@Slf4j
@RequiredArgsConstructor
public class ModifyController {

    private final ModificationReasonCodeService resultEntryService;

    @GetMapping("/modification-reason-code")
    public ResponseEntity<Map<String, Object>> getModificationReasonCodeDetails(
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String searchKey) throws IOException, InterruptedException {


        Map<String, Object> response = resultEntryService.getModificationReasonCodeDetails(languageId, searchKey);


        return ResponseEntity.ok(response);
    }
    /**
     * Endpoint to handle close button action in modify form.
     *
     * @param clinicalDescription optional clinical description
     * @param code                optional code
     * @param callingForm         name of the calling form
     * @param userId              user ID
     * @param languageId          language ID
     * @return response map with hold button status and sequence number
     */
    @GetMapping("/modify/close")
    public ResponseEntity<Map<String, Object>> handleCloseButton(
            @RequestParam String clinicalDescription,
            @RequestParam String code,
            @RequestParam String callingForm,
            @RequestParam String userId,
            @RequestParam String languageId) throws IOException, InterruptedException {
        validateRequestParams(userId, "userId");
        validateRequestParams(languageId, "languageId");
        validateRequestParams(callingForm, "callingForm");

        Map<String, Object> response = resultEntryService.handleCloseButtonInModify(
                clinicalDescription, code, callingForm, userId, languageId);

        return ResponseEntity.ok(response);
    }
    private void validateRequestParams(String paramValue, String paramName) {
        if (paramValue == null || paramValue.trim().isEmpty()) {
            log.error("Validation failed: {} is missing or empty.", paramName);
            throw new BusinessException("ERROR_MISSING_PARAM", paramName + " cannot be null or empty.");
        }
    }

}
