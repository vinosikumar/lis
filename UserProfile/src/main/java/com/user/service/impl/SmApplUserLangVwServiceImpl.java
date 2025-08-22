package com.user.service.impl;

import com.user.dto.SmApplUserLangVwDTO;
import com.user.model.SmApplUserLangVw;
import com.user.repository.SmApplUserLangVwRepository;
import com.user.service.SmApplUserLangVwService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing SM_APPL_USER_LANG_VW data.
 * <p>
 * This service class provides the logic for CRUD operations on the SM_APPL_USER_LANG_VW data,
 * including creating, updating, deleting, and retrieving records from the repository.
 * </p>
 */
@Service
public class SmApplUserLangVwServiceImpl implements SmApplUserLangVwService {

    private final SmApplUserLangVwRepository repository;

    /**
     * Constructor for SmApplUserLangVwServiceImpl.
     *
     * @param repository the repository for accessing the SM_APPL_USER_LANG_VW data
     */
    public SmApplUserLangVwServiceImpl(SmApplUserLangVwRepository repository) {
        this.repository = repository;
    }

    /**
     * Create a new SM_APPL_USER_LANG_VW entry.
     *
     * @param dto the DTO containing the data to create a new entry
     * @return the created DTO
     */
    @Override
    public SmApplUserLangVwDTO create(SmApplUserLangVwDTO dto) {
        SmApplUserLangVw entity = new SmApplUserLangVw();
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Update an existing SM_APPL_USER_LANG_VW entry.
     *
     * @param dto the DTO containing the updated data
     * @return the updated DTO
     * @throws RuntimeException if the entity is not found
     */
    @Override
    public SmApplUserLangVwDTO update(SmApplUserLangVwDTO dto) {
        SmApplUserLangVw entity = repository.findById(dto.getApplUserId())
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Delete an existing SM_APPL_USER_LANG_VW entry by ID.
     *
     * @param applUserId the ID of the entity to delete
     * @throws RuntimeException if the entity is not found
     */
    @Override
    public void delete(String applUserId) {
        SmApplUserLangVw entity = repository.findById(applUserId)
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        repository.delete(entity);
    }

    /**
     * Retrieve a specific SM_APPL_USER_LANG_VW entry by ID.
     *
     * @param applUserId the ID of the entity to fetch
     * @return the DTO corresponding to the entity
     * @throws RuntimeException if the entity is not found
     */
    @Override
    public SmApplUserLangVwDTO getById(String applUserId) {
        SmApplUserLangVw entity = repository.findById(applUserId)
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        SmApplUserLangVwDTO dto = new SmApplUserLangVwDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Retrieve all SM_APPL_USER_LANG_VW entries.
     *
     * @return a list of DTOs corresponding to all entries in the repository
     */
    @Override
    public List<SmApplUserLangVwDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(entity -> {
                    SmApplUserLangVwDTO dto = new SmApplUserLangVwDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
