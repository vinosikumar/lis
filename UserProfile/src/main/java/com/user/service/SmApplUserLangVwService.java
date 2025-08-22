package com.user.service;

import com.user.dto.SmApplUserLangVwDTO;

import java.util.List;

/**
 * Service interface for managing SM_APPL_USER_LANG_VW data.
 * <p>
 * This interface defines the contract for CRUD operations on SM_APPL_USER_LANG_VW data.
 * Implementing classes should provide the actual business logic for creating, updating, deleting,
 * and retrieving SM_APPL_USER_LANG_VW records.
 * </p>
 */
public interface SmApplUserLangVwService {

    /**
     * Create a new SM_APPL_USER_LANG_VW entry.
     *
     * @param dto the DTO containing the data to create the new entry
     * @return the created DTO
     */
    SmApplUserLangVwDTO create(SmApplUserLangVwDTO dto);

    /**
     * Update an existing SM_APPL_USER_LANG_VW entry.
     *
     * @param dto the DTO containing the updated data
     * @return the updated DTO
     */
    SmApplUserLangVwDTO update(SmApplUserLangVwDTO dto);

    /**
     * Delete an existing SM_APPL_USER_LANG_VW entry by ID.
     *
     * @param applUserId the ID of the entry to delete
     */
    void delete(String applUserId);

    /**
     * Retrieve a specific SM_APPL_USER_LANG_VW entry by ID.
     *
     * @param applUserId the ID of the entry to fetch
     * @return the DTO corresponding to the found entity
     */
    SmApplUserLangVwDTO getById(String applUserId);

    /**
     * Retrieve all SM_APPL_USER_LANG_VW entries.
     *
     * @return a list of DTOs corresponding to all entries in the repository
     */
    List<SmApplUserLangVwDTO> getAll();
}
