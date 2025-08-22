package com.user.service;

import com.user.dto.SmRespLangVwDTO;

import java.util.List;

/**
 * Service interface for managing SM_RESP_LANG_VW data.
 * <p>
 * This interface defines the contract for CRUD operations related to the SM_RESP_LANG_VW entity.
 * It provides methods for creating, updating, deleting, and retrieving records.
 * </p>
 */
public interface SmRespLangVwService {

    /**
     * Creates a new SM_RESP_LANG_VW record.
     *
     * @param dto the data transfer object containing details of the record to be created.
     * @return the created SM_RESP_LANG_VW record as a DTO.
     */
    SmRespLangVwDTO create(SmRespLangVwDTO dto);

    /**
     * Updates an existing SM_RESP_LANG_VW record.
     *
     * @param dto the data transfer object containing updated details of the record.
     * @return the updated SM_RESP_LANG_VW record as a DTO.
     */
    SmRespLangVwDTO update(SmRespLangVwDTO dto);

    /**
     * Deletes an SM_RESP_LANG_VW record by its ID.
     *
     * @param respId the ID of the record to delete.
     */
    void delete(String respId);

    /**
     * Retrieves an SM_RESP_LANG_VW record by its ID.
     *
     * @param respId the ID of the record to retrieve.
     * @return the retrieved SM_RESP_LANG_VW record as a DTO.
     */
    SmRespLangVwDTO getById(String respId);

    /**
     * Retrieves all SM_RESP_LANG_VW records.
     *
     * @return a list of all SM_RESP_LANG_VW records as DTOs.
     */
    List<SmRespLangVwDTO> getAll();
}
