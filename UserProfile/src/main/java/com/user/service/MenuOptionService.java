package com.user.service;

import java.util.List;

/**
 * Service interface for `MenuOption`.
 */
public interface MenuOptionService {

    /**
     * Get all function IDs for a review transaction based on the menu ID.
     *
     * @param menuId the menu ID
     * @return a list of function IDs
     */
    List<String> getFunctionIdForReviewTransaction(String menuId);
}
