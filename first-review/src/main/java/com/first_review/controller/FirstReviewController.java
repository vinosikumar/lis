package com.first_review.controller;

import com.first_review.exception.ResourceNotFoundException;
import com.first_review.service.FirstReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/first-review")
@Slf4j
@RequiredArgsConstructor
public class FirstReviewController {

    private final FirstReviewService firstReviewService;

    /**
     * Gets user marker for specimen.
     *
     * @param facilityId  the facility id
     * @param languageId  the language id
     * @return the list of user marker for specimen
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/user-marker")
    public ResponseEntity<List<Map<String, Object>>> getUserMarkerCode(
            @RequestParam(required = true) String facilityId, @RequestParam(required = true) String languageId)
            throws IOException, InterruptedException {
        List<Map<String, Object>> userMarker = null;
        if (facilityId != null) {
            userMarker = firstReviewService.getAllUsersMarker(facilityId, languageId);
        } else {
            log.warn("Invalid facilityId received: {}", facilityId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),
                    "Facility ID cannot be null or blank.");
        }
        return ResponseEntity.ok(userMarker);
    }

    @GetMapping("/previousSpecimenHistory")
    public ResponseEntity<Map<String, Object>> getPreviousSpecimenHistory(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String sectionCode) {
        log.info("Received request for clinical history with specimenId: {}, patientId: {}, languageId: {}, sectionCode: {}",
                specimenNo, patientId, languageId, sectionCode);
        Map<String, Object> clinicalHistory = firstReviewService.getPreviousSpecimenHistory(patientId, specimenNo, facilityId, languageId, sectionCode);
        return ResponseEntity.ok(clinicalHistory);
    }

    @GetMapping("/currentSpecimenHistory")
    public ResponseEntity<List<Map<String, Object>>> getCurrentSpecimenHistory(
            @RequestParam String specimenNo,
            @RequestParam String patientId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String sectionCode) {

        log.info("Fetching current clinical history for specimenNo: {}", specimenNo);
        List<Map<String, Object>> clinicalHistory = firstReviewService.getCurrentSpecimenHistory(specimenNo,patientId,languageId,sectionCode);

        if (clinicalHistory.isEmpty()) {
            log.warn("No clinical history found for specimenNo: {}", specimenNo);
            return ResponseEntity.noContent().build();
        }

        log.info("Successfully fetched clinical history for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(clinicalHistory);
    }


    @GetMapping("clinicalHistory/{sectionCode}/{languageId}")
    public Map<String, List<String>> getClinicalTextCodeAndDesc(@PathVariable("sectionCode") String sectionCode,
                                                                @PathVariable("languageId") String languageId) {

        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "Language Id");

        log.info("Fetching clinical history for sectionCode: {}, languageId: {}", sectionCode, languageId);
        Map<String, List<String>> result = firstReviewService.getClinicalTextCodeAndDescription(sectionCode, languageId);
        log.debug("Clinical history fetched successfully for sectionCode: {}, languageId: {}", sectionCode, languageId);
        return result;
    }

    private void validatePathVariable(String value, String variableName) {
        if (value == null || value.isBlank()) {
            log.warn("Invalid {} received", value);
            throw new IllegalArgumentException(variableName + " cannot be null or blank.");
        }
    }
}
