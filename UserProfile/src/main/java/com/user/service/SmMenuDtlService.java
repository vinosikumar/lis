package com.user.service;

import com.user.dto.SmMenuDtlDTO;

import java.util.List;

/**
 * Service interface for managing SMMenuDtl entities.
 * Provides methods for creating, reading, updating, and deleting menu details.
 */
public interface SmMenuDtlService {

    /**
     * Retrieves all menu details.
     *
     * @return a list of SmMenuDtlDTO representing all menu details.
     */
    List<SmMenuDtlDTO> getAll();

    /**
     * Retrieves a menu detail by its ID.
     *
     * @param menuId the ID of the menu detail to retrieve.
     * @return the SmMenuDtlDTO representing the menu detail.
     * @throws RuntimeException if no menu detail is found with the given ID.
     */
    SmMenuDtlDTO getById(String menuId);

    /**
     * Creates a new menu detail.
     *
     * @param dto the SmMenuDtlDTO containing the details of the menu to create.
     * @return the created SmMenuDtlDTO.
     */
    SmMenuDtlDTO create(SmMenuDtlDTO dto);

    /**
     * Updates an existing menu detail.
     *
     * @param menuId the ID of the menu detail to update.
     * @param dto the updated SmMenuDtlDTO.
     * @return the updated SmMenuDtlDTO.
     * @throws RuntimeException if no menu detail is found with the given ID.
     */
    SmMenuDtlDTO update(String menuId, SmMenuDtlDTO dto);

    /**
     * Deletes a menu detail by its ID.
     *
     * @param menuId the ID of the menu detail to delete.
     * @throws RuntimeException if no menu detail is found with the given ID.
     */
    void delete(String menuId);
}
