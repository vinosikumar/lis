package com.user.service.impl;

import com.user.dto.ApplUserDTO;
import com.user.exception.PropertyCopyException;
import com.user.exception.ResourceNotFoundException;
import com.user.model.ApplUser;
import com.user.repository.ApplUserRepository;
import com.user.service.ApplUserService;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the ApplUserService interface.
 * Provides the business logic for managing user data.
 */
@Service
public class ApplUserServiceImpl implements ApplUserService {

    private final ApplUserRepository applUserRepository;

    /**
     * Constructor for ApplUserServiceImpl.
     *
     * @param applUserRepository the repository to interact with the database.
     */
    public ApplUserServiceImpl(ApplUserRepository applUserRepository) {
        this.applUserRepository = applUserRepository;
    }

    /**
     * Retrieves all users from the database.
     *
     * @return a list of ApplUserDTO objects representing all users.
     */
    @Override
    public List<ApplUserDTO> getAllUsers() {
        List<ApplUser> users = applUserRepository.findAll();
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userId the ID of the user to retrieve.
     * @return an ApplUserDTO object representing the user.
     * @throws ResourceNotFoundException if the user with the given ID is not found.
     */
    @Override
    public ApplUserDTO getUserById(String userId) {
        ApplUser applUser = applUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found " + userId));
        return convertToDTO(applUser);
    }

    /**
     * Creates a new user from the given ApplUserDTO.
     *
     * @param applUserDTO the ApplUserDTO object containing the user details.
     * @return the created ApplUserDTO object.
     */
    @Override
    public ApplUserDTO createUser(ApplUserDTO applUserDTO) {
        ApplUser applUser = new ApplUser();
        try {
            BeanUtils.copyProperties(applUser, applUserDTO);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new PropertyCopyException("Error copy properties", e);
        }
        ApplUser savedUser = applUserRepository.save(applUser);
        return convertToDTO(savedUser);
    }

    /**
     * Updates an existing user by ID.
     *
     * @param userId  the ID of the user to update.
     * @param applUserDTO the ApplUserDTO object containing the updated user details.
     * @return the updated ApplUserDTO object.
     * @throws ResourceNotFoundException if the user with the given ID is not found.
     */
    @Override
    public ApplUserDTO updateUser(String userId, ApplUserDTO applUserDTO) {
        ApplUser existingUser = applUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
        try {
            BeanUtils.copyProperties(existingUser, applUserDTO);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new PropertyCopyException("Error copying properties", e);
        }
        ApplUser updatedUser = applUserRepository.save(existingUser);
        return convertToDTO(updatedUser);
    }

    /**
     * Deletes a user by ID.
     *
     * @param userId the ID of the user to delete.
     * @throws ResourceNotFoundException if the user with the given ID is not found.
     */
    @Override
    public void deleteUser(String userId) {
        ApplUser existingUser = applUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
        applUserRepository.delete(existingUser);
    }

    /**
     * Converts an ApplUser entity to an ApplUserDTO.
     *
     * @param applUser the ApplUser entity to convert.
     * @return an ApplUserDTO object.
     */
    private ApplUserDTO convertToDTO(ApplUser applUser) {
        ApplUserDTO applUserDTO = new ApplUserDTO();
        try {
            BeanUtils.copyProperties(applUserDTO, applUser);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new PropertyCopyException("Error copying properties", e);
        }
        return applUserDTO;
    }
}
