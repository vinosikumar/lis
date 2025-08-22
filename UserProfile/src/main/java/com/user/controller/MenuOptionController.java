package com.user.controller;

import com.user.exception.InvalidInputException;
import com.user.service.MenuOptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing `MenuOption`.
 */

@Slf4j
@RestController
@RequestMapping("/api/menu-options")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class MenuOptionController {

    private final MenuOptionService menuOptionService;

    public MenuOptionController(MenuOptionService menuOptionService) {
        this.menuOptionService = menuOptionService;
    }

    /**
     * Get all function IDs for a review transaction based on the menu ID.
     *
     * @param menuId the menu ID
     * @return a list of function IDs
     */

    @GetMapping("/{menuId}/function-ids")
    public ResponseEntity<List<String>> getFunctionIdsForReviewTransaction(@PathVariable String menuId) {

    log.info("Fetching function IDs for review transactions associated with menu ID: {}", menuId);

    if (menuId == null || menuId.trim().isEmpty()) {
        log.warn("Invalid menu ID: menu ID cannot be null or empty.");
        throw new InvalidInputException("Menu ID cannot be null or empty.");
    }

    List<String> functionIds = menuOptionService.getFunctionIdForReviewTransaction(menuId);

    if (functionIds.isEmpty()) {
        log.warn("No function IDs found for menu ID: {}", menuId);
        return ResponseEntity.noContent().build();
    }

    log.info("Successfully retrieved function IDs for review transactions for menu ID: {}", menuId);
    return ResponseEntity.ok(functionIds);

    }
}
