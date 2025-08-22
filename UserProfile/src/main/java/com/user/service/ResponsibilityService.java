package com.user.service;

import com.user.dto.MenuOptionDTO;

/**
 * Service interface for `Responsibility`.
 */
public interface ResponsibilityService {

    /**
     * Retrieves menu details associated with the specified responsibility ID.
     *
     * @param responsibilityId the ID of the responsibility whose menu details are to be retrieved
     * @return a MenuOptionDTO object containing the menu details for the provided responsibility ID
     */
    MenuOptionDTO getMenuDetailsByResponsibilityId(String responsibilityId);
}

