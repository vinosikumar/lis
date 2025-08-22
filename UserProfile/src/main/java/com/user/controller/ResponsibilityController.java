package com.user.controller;

import com.user.dto.MenuOptionDTO;
import com.user.exception.InvalidInputException;
import com.user.exception.ResourceNotFoundException;
import com.user.service.ResponsibilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for managing `Responsibility`.
 */

@Slf4j
@RestController
@RequestMapping("/api/responsibilities")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class ResponsibilityController {

    private final ResponsibilityService responsibilityService;

    public ResponsibilityController(ResponsibilityService responsibilityService) {
        this.responsibilityService = responsibilityService;
    }

    /**
     * Retrieves menu details for a given responsibility ID.
     *
     * @param responsibilityId the responsibility ID
     * @return the menu details
     */

    @GetMapping("/{responsibilityId}/menu")
    public ResponseEntity<MenuOptionDTO> getMenuDetailsByResponsibilityId(@PathVariable String responsibilityId) {

        if (responsibilityId == null || responsibilityId.trim().isEmpty()) {
            log.warn("Invalid responsibility ID: Responsibility ID cannot be null or empty.");
            throw new InvalidInputException("Responsibility ID cannot be null or empty.");
        }

        log.info("Fetching menu details for responsibility ID: {}", responsibilityId);

        // Call the service to get menu details
        MenuOptionDTO menuOptionDTO = responsibilityService.getMenuDetailsByResponsibilityId(responsibilityId);

        if (menuOptionDTO != null) {
            log.info("Menu details fetched successfully for responsibility ID: {}", responsibilityId);
            return ResponseEntity.ok(menuOptionDTO);
        } else {
            log.warn("No menu details found for responsibility ID: {}", responsibilityId);
            throw new ResourceNotFoundException("No menu details found for responsibility ID: " + responsibilityId);
        }
    }
}