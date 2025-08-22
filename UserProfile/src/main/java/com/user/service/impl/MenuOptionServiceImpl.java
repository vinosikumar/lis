package com.user.service.impl;

import com.user.exception.ResourceNotFoundException;
import com.user.repository.MenuOptionRepository;
import com.user.service.MenuOptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of `MenuOptionService`.
 */
@Slf4j
@Service
public class MenuOptionServiceImpl implements MenuOptionService {

    private final MenuOptionRepository menuOptionRepository;

    public MenuOptionServiceImpl(MenuOptionRepository menuOptionRepository) {
        this.menuOptionRepository = menuOptionRepository;
    }

    /**
     * Retrieves a list of function IDs related to review transactions for a given menu ID.
     * The function analyzes the menu hierarchy, processes relevant submenus, and fetches appropriate function IDs.
     *
     * @param menuId the ID of the menu for which the function IDs are to be fetched.
     * @return a list of function IDs corresponding to the review transactions.
     * @throws ResourceNotFoundException if no submenus are found for the given menu ID or if the required submenus
     *         (e.g., RL_TRANSACTION, RL_REVIEW_TRN) are missing.
     */
    @Override
    public List<String> getFunctionIdForReviewTransaction(String menuId) {
        log.info("Fetching submenus for menu ID: {}", menuId);
        // Step 1: Fetch all submenus for the given `menuId`
        List<Object[]> subMenus = menuOptionRepository.findSubMenuDetailsByMenuId(menuId);

        if (subMenus.isEmpty()) {
            log.warn("No submenus found for menu ID: {}", menuId);
            throw new ResourceNotFoundException("No submenus found for menu ID: " + menuId);
        }

        // Step 2: Find RL_TRANSACTION in the submenu list
        Object[] rlTransaction = subMenus.stream()
                .filter(subMenu -> "RL_TRANSACTION".equals(String.valueOf(subMenu[4])))
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("RL_TRANSACTION not found under menu ID: {}", menuId);
                    return new ResourceNotFoundException("RL_TRANSACTION not found under menu ID: " + menuId);
                });

        String rlTransactionSubMenuId = String.valueOf(rlTransaction[4]); // Assuming index 4 contains submenu ID

        // Step 3: Fetch submenus under RL_TRANSACTION
        List<Object[]> transactionSubMenus = menuOptionRepository.findSubMenuDetailsByMenuId(rlTransactionSubMenuId);

        if (transactionSubMenus.isEmpty()) {
            log.warn("No submenus found under RL_TRANSACTION.");
            throw new ResourceNotFoundException("No submenus found under RL_TRANSACTION.");
        }

        // Step 4: Process RL_REVIEW_TRN, RL_SPEC_TRN, RL_RESULT_TRN submenus
        List<String> functionIds = new ArrayList<>();
        for (Object[] subMenu : transactionSubMenus) {
            String subMenuName = String.valueOf(subMenu[4]); // Assuming index 4 contains submenu name
            String subMenuId = String.valueOf(subMenu[4]);  // Assuming index 4 contains submenu ID

            if ("RL_REVIEW_TRN".equals(subMenuName)) {
                functionIds.addAll(processSubMenus(subMenuId, "RL_REVIEW_TRN", null));
            } else if ("RL_SPEC_TRN".equals(subMenuName)) {
                functionIds.addAll(processSubMenus(subMenuId, "RL_SPEC_TRN", List.of("Registration", "Acknowledge/Verify Specimens")));
            } else if ("RL_RESULT_TRN".equals(subMenuName)) {
                functionIds.addAll(processSubMenus(subMenuId, "RL_RESULT_TRN", List.of("By Specimen")));
            }
        }

        if (functionIds.isEmpty()) {
            log.warn("No relevant FUNCTION_IDs found for RL_REVIEW_TRN, RL_SPEC_TRN, or RL_RESULT_TRN.");
            throw new ResourceNotFoundException("No relevant FUNCTION_IDs found for RL_REVIEW_TRN, RL_SPEC_TRN, or RL_RESULT_TRN.");
        }

        log.info("Function IDs fetched successfully for menu ID: {}", menuId);
        return functionIds;
    }

    /**
     * Helper method to process submenus for a given transaction type.
     *
     * @param subMenuId       ID of the submenu
     * @param transactionType Type of the transaction (e.g., RL_REVIEW_TRN)
     * @param allowedIds      List of allowed FUNCTION_IDs, or null if all FUNCTION_IDs are allowed
     * @return List of FUNCTION_IDs
     */
    private List<String> processSubMenus(String subMenuId, String transactionType, List<String> allowedIds) {
        log.info("Processing submenus for transaction type: {}", transactionType);
        List<Object[]> subMenus = menuOptionRepository.findSubMenuDetailsByMenuId(subMenuId);

        if (subMenus.isEmpty()) {
            log.warn("No submenus found under {}.", transactionType);
            throw new ResourceNotFoundException("No submenus found under " + transactionType + ".");
        }

        List<String> functionIds = subMenus.stream()
                .map(subMenu -> String.valueOf(subMenu[8])) // Assuming index 8 contains FUNCTION_ID
                .filter(functionId -> allowedIds == null || allowedIds.contains(functionId)) // Apply filter if allowedIds is provided
                .collect(Collectors.toList());

        log.info("Function IDs for {}: {}", transactionType, functionIds);
        return functionIds;
    }
}