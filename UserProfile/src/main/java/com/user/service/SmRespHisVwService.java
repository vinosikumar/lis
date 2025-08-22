package com.user.service;

import com.user.dto.SmRespHisVwDTO;

import java.util.List;

/**
 * Service interface for managing SM_RESP_HIS_VW entities.
 * Provides methods for creating, reading, updating, and deleting response history view details.
 */
public interface SmRespHisVwService {

    /**
     * Creates a new response history view detail.
     *
     * @param smRespHisVwDTO the SmRespHisVwDTO containing the details of the response history view to create.
     * @return the created SmRespHisVwDTO.
     */
    SmRespHisVwDTO create(SmRespHisVwDTO smRespHisVwDTO);

    /**
     * Updates an existing response history view detail.
     *
     * @param respId the ID of the response history view detail to update.
     * @param smRespHisVwDTO the updated SmRespHisVwDTO.
     * @return the updated SmRespHisVwDTO.
     * @throws RuntimeException if no response history view detail is found with the given ID.
     */
    SmRespHisVwDTO update(String respId, SmRespHisVwDTO smRespHisVwDTO);

    /**
     * Deletes a response history view detail by its ID.
     *
     * @param respId the ID of the response history view detail to delete.
     * @throws RuntimeException if no response history view detail is found with the given ID.
     */
    void delete(String respId);

    /**
     * Retrieves a response history view detail by its ID.
     *
     * @param respId the ID of the response history view detail to retrieve.
     * @return the SmRespHisVwDTO representing the response history view detail.
     * @throws RuntimeException if no response history view detail is found with the given ID.
     */
    SmRespHisVwDTO getById(String respId);

    /**
     * Retrieves all response history view details.
     *
     * @return a list of SmRespHisVwDTO representing all response history view details.
     */
    List<SmRespHisVwDTO> getAll();
}
