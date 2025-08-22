package com.user.controller;

import com.emlis.common.constant.CommonVariables;
import com.user.service.DocumentGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/documents")
public class GenerateDocumentController {

    private final DocumentGenerationService generateDocumentService;



    /**
     * Generates a document URL based on the provided parameters after validating them.
     *
     * @param facilityId    The ID of the facility where the document is being generated.
     * @param moduleId      The module ID related to the document.
     * @param userName      The name of the user requesting the document.
     * @param sectionCode   The section code related to the document.
     * @param specimenNumber The specimen number associated with the document.
     * @param languageId    The language ID for document localization.
     * @return ResponseEntity containing the generated document URL as a String.
     * @throws IllegalArgumentException If any required parameter is missing or empty.
     * @throws Exception If an error occurs during document generation.
     */
    @PostMapping("/generate-document")
    public ResponseEntity<String> generateDocument(
    		@RequestParam(required = false) String wsNo,
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String moduleId,
            @RequestParam(required = false) String reportId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String specimenNumber,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String destinationType,
            @RequestParam(required = false) Object[] locationArray,
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) Integer lNoOfCopies,
            @RequestBody Map<String, Object> additionalParams) throws Exception {

        // Validate query parameters
        if (isNullOrEmpty(facilityId) || isNullOrEmpty(moduleId) || isNullOrEmpty(reportId)
                || isNullOrEmpty(userName) || isNullOrEmpty(sectionCode)
                || isNullOrEmpty(specimenNumber) || isNullOrEmpty(languageId) || isNullOrEmpty(destinationType)) {
            throw new IllegalArgumentException("All query parameters must be provided and cannot be empty.");
        }

        if(wsNo==null){
            wsNo = CommonVariables.DEFAULT_WS_NO;
        }

        System.out.println("Additional Parameters: " + additionalParams);

        String documentUrl = generateDocumentService.generateDocument(wsNo,
                facilityId, moduleId, reportId, userName, sectionCode, specimenNumber, languageId,destinationType, locationArray, sessionId, lNoOfCopies, additionalParams);

        return ResponseEntity.ok(documentUrl);
    }


    /**
     * Utility method to check if a string is null or empty.
     *
     * @param value The string to check.
     * @return true if the string is null or empty, false otherwise.
     */
    boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}

