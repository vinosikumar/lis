package com.user.service;

import com.user.dto.SmRespForUserVwDTO;

import java.util.List;

/**
 * Service interface for managing SM_RESP_FOR_USER_VW data.
 * <p>
 * This interface defines the contract for CRUD operations on the SM_RESP_FOR_USER_VW entity.
 * Implementing classes should handle the business logic for these operations.
 * </p>
 */
public interface SmRespForUserVwService {

    /**
     * Creates a new SM_RESP_FOR_USER_VW record.
     *
     * @param dto the data transfer object containing the data to be saved.
     * @return the saved {@link SmRespForUserVwDTO}.
     */
    SmRespForUserVwDTO create(SmRespForUserVwDTO dto);

    /**
     * Updates an existing SM_RESP_FOR_USER_VW record.
     *
     * @param dto the data transfer object containing the updated data.
     * @return the updated {@link SmRespForUserVwDTO}.
     */
    SmRespForUserVwDTO update(SmRespForUserVwDTO dto);

    /**
     * Deletes an SM_RESP_FOR_USER_VW record by ID.
     *
     * @param applUserId the ID of the entity to be deleted.
     */
    void delete(String applUserId);

    /**
     * Retrieves an SM_RESP_FOR_USER_VW record by ID.
     *
     * @param applUserId the ID of the entity to be retrieved.
     * @return the retrieved {@link SmRespForUserVwDTO}.
     */
    SmRespForUserVwDTO getById(String applUserId);

    /**
     * Retrieves all SM_RESP_FOR_USER_VW records.
     *
     * @return a list of {@link SmRespForUserVwDTO}.
     */
    List<SmRespForUserVwDTO> getAll();
}
