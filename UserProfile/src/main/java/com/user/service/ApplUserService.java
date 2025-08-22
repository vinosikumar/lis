package com.user.service;

import com.user.dto.ApplUserDTO;

import java.util.List;

/**
 * Service interface for managing ApplUser entities.
 */
public interface ApplUserService {

    /**
     * Retrieves all users.
     *
     * @return a list of ApplUserDTO objects representing all users.
     */
    List<ApplUserDTO> getAllUsers();

    /**
     * Retrieves a user by ID.
     *
     * @param userId the ID of the user to retrieve.
     * @return the ApplUserDTO of the requested user.
     */
    ApplUserDTO getUserById(String userId);

    /**
     * Creates a new user.
     *
     * @param applUserDTO the user details to create.
     * @return the created ApplUserDTO.
     */
    ApplUserDTO createUser(ApplUserDTO applUserDTO);

    /**
     * Updates an existing user.
     *
     * @param userId  the ID of the user to update.
     * @param applUserDTO the updated user details.
     * @return the updated ApplUserDTO.
     */
    ApplUserDTO updateUser(String userId, ApplUserDTO applUserDTO);

    /**
     * Deletes a user by ID.
     *
     * @param userId the ID of the user to delete.
     */
    void deleteUser(String userId);
}
