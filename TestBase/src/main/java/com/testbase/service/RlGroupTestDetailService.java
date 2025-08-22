package com.testbase.service;

import com.testbase.dto.RlGroupTestDetailDTO;

import java.util.List;

/**
 * Service interface for managing RL_GROUP_TEST_DETAIL.
 * <p>
 * Provides methods for creating, updating, retrieving, and deleting RL_GROUP_TEST_DETAIL entities.
 * </p>
 */
public interface RlGroupTestDetailService {

    /**
     * Creates a new RL_GROUP_TEST_DETAIL entry.
     *
     * @param rlGroupTestDetailDTO the DTO containing details for the new group test detail.
     * @return the created group test detail as a DTO.
     */
    RlGroupTestDetailDTO createGroupTestDetail(RlGroupTestDetailDTO rlGroupTestDetailDTO);

    /**
     * Updates an existing RL_GROUP_TEST_DETAIL entry.
     *
     * @param rlGroupTestDetailDTO the DTO containing updated details for the group test detail.
     * @return the updated group test detail as a DTO.
     * @throws RuntimeException if the group test detail is not found by its code.
     */
    RlGroupTestDetailDTO updateGroupTestDetail(RlGroupTestDetailDTO rlGroupTestDetailDTO);

    /**
     * Retrieves a single RL_GROUP_TEST_DETAIL entry by its group test code.
     *
     * @param groupTestCode the code of the group test detail to retrieve.
     * @return the retrieved group test detail as a DTO.
     * @throws RuntimeException if the group test detail is not found by its code.
     */
    RlGroupTestDetailDTO getGroupTestDetailByGroupTestCode(String groupTestCode);

    /**
     * Retrieves all RL_GROUP_TEST_DETAIL entries.
     *
     * @return a list of all group test details as DTOs.
     */
    List<RlGroupTestDetailDTO> getAllGroupTestDetails();

    /**
     * Deletes an RL_GROUP_TEST_DETAIL entry by its group test code.
     *
     * @param groupTestCode the code of the group test detail to delete.
     */
    void deleteGroupTestDetail(String groupTestCode);
}
