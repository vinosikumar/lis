package com.user.service;

import com.user.dto.SmMenuHdrLangVwDTO;

import java.util.List;

/**
 * Service interface for managing SMMenuHdrLangVw entities.
 * Provides methods for creating, reading, updating, and deleting menu header language view details.
 */
public interface SmMenuHdrLangVwService {

    /**
     * Retrieves all menu header language view details.
     *
     * @return a list of SmMenuHdrLangVwDTO representing all menu header language view details.
     */
    List<SmMenuHdrLangVwDTO> getAll();

    /**
     * Retrieves a menu header language view detail by its ID.
     *
     * @param menuId the ID of the menu header language view detail to retrieve.
     * @return the SmMenuHdrLangVwDTO representing the menu header language view detail.
     * @throws RuntimeException if no menu header language view detail is found with the given ID.
     */
    SmMenuHdrLangVwDTO getById(String menuId);

    /**
     * Creates a new menu header language view detail.
     *
     * @param dto the SmMenuHdrLangVwDTO containing the details of the menu header language view to create.
     * @return the created SmMenuHdrLangVwDTO.
     */
    SmMenuHdrLangVwDTO create(SmMenuHdrLangVwDTO dto);

    /**
     * Updates an existing menu header language view detail.
     *
     * @param menuId the ID of the menu header language view detail to update.
     * @param dto the updated SmMenuHdrLangVwDTO.
     * @return the updated SmMenuHdrLangVwDTO.
     * @throws RuntimeException if no menu header language view detail is found with the given ID.
     */
    SmMenuHdrLangVwDTO update(String menuId, SmMenuHdrLangVwDTO dto);

    /**
     * Deletes a menu header language view detail by its ID.
     *
     * @param menuId the ID of the menu header language view detail to delete.
     * @throws RuntimeException if no menu header language view detail is found with the given ID.
     */
    void delete(String menuId);
}
