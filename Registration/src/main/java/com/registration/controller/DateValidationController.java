package com.registration.controller;

import com.registration.service.RegistrationService;
import java.time.format.DateTimeParseException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dates")
public class DateValidationController {

    private final RegistrationService registrationService;

    public DateValidationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /**
     * Validates and compares the registration date and received date.
     *
     * @param specRegdDateTime Registration date and time (format: "dd/MM/yyyy HH:mm")
     * @param specRecdDateTime Received date and time (format: "dd/MM/yyyy HH:mm")
     * @return ResponseEntity with success message or an appropriate error
     */
    @PostMapping("/validate/specRegdDateTime")
    public ResponseEntity<String> validateAndCompareDates(
        @RequestParam String specRegdDateTime,
        @RequestParam String specRecdDateTime,
        @RequestParam String languageId) throws DateTimeParseException{

        registrationService.validateAndCompareDates(specRegdDateTime, specRecdDateTime,languageId);

        return ResponseEntity.ok("Dates validated successfully.");
    }
    /**
     * Validates and compares the received date and collected date via request parameters.
     *
     * @param specRecdDateTime  Received date and time (format: "dd/MM/yyyy HH:mm")
     * @param specColltdDateTime Collected date and time (format: "dd/MM/yyyy HH:mm")
     * @return ResponseEntity with success message or an appropriate error
     */

    @PostMapping("/validate/specRecdDateTime")
    public ResponseEntity<String> validateSpecRecDates(
        @RequestParam String specRecdDateTime,
        @RequestParam String specColltdDateTime,
        @RequestParam String languageId) {

        registrationService.validatespecRecDates(specRecdDateTime, specColltdDateTime,languageId);
        return ResponseEntity.ok("Dates validated successfully.");

    }
}
