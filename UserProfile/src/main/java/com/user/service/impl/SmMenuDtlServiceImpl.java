package com.user.service.impl;

import com.user.dto.SmMenuDtlDTO;
import com.user.model.SmMenuDtl;
import com.user.repository.SmMenuDtlRepository;
import com.user.service.SmMenuDtlService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing SMMenuDtl entities.
 * Provides methods to create, read, update, and delete menu details.
 */
@Service
public class SmMenuDtlServiceImpl implements SmMenuDtlService {

    private final SmMenuDtlRepository repository;

    /**
     * Constructor for SmMenuDtlServiceImpl.
     *
     * @param repository the repository used to access the SMMenuDtl data.
     */
    public SmMenuDtlServiceImpl(SmMenuDtlRepository repository) {
        this.repository = repository;
    }

    /**
     * Retrieves all menu details.
     *
     * @return a list of SmMenuDtlDTO representing all menu details.
     */
    @Override
    public List<SmMenuDtlDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a menu detail by its ID.
     *
     * @param menuId the ID of the menu to retrieve.
     * @return the SmMenuDtlDTO representing the menu detail.
     * @throws RuntimeException if no menu detail is found with the given ID.
     */
    @Override
    public SmMenuDtlDTO getById(String menuId) {
        SmMenuDtl entity = repository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu detail not found with ID: " + menuId));
        return convertToDTO(entity);
    }

    /**
     * Creates a new menu detail.
     *
     * @param dto the SmMenuDtlDTO to create.
     * @return the created SmMenuDtlDTO.
     */
    @Override
    public SmMenuDtlDTO create(SmMenuDtlDTO dto) {
        SmMenuDtl entity = new SmMenuDtl();
        BeanUtils.copyProperties(dto, entity);
        SmMenuDtl savedEntity = repository.save(entity);
        return convertToDTO(savedEntity);
    }

    /**
     * Updates an existing menu detail.
     *
     * @param menuId the ID of the menu detail to update.
     * @param dto the updated SmMenuDtlDTO.
     * @return the updated SmMenuDtlDTO.
     * @throws RuntimeException if no menu detail is found with the given ID.
     */
    @Override
    public SmMenuDtlDTO update(String menuId, SmMenuDtlDTO dto) {
        SmMenuDtl existingEntity = repository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu detail not found with ID: " + menuId));
        BeanUtils.copyProperties(dto, existingEntity, "menuId");
        SmMenuDtl updatedEntity = repository.save(existingEntity);
        return convertToDTO(updatedEntity);
    }

    /**
     * Deletes a menu detail by its ID.
     *
     * @param menuId the ID of the menu detail to delete.
     * @throws RuntimeException if no menu detail is found with the given ID.
     */
    @Override
    public void delete(String menuId) {
        if (!repository.existsById(menuId)) {
            throw new RuntimeException("Menu detail not found with ID: " + menuId);
        }
        repository.deleteById(menuId);
    }

    /**
     * Converts a SmMenuDtl entity to a SmMenuDtlDTO.
     *
     * @param entity the SmMenuDtl entity to convert.
     * @return the corresponding SmMenuDtlDTO.
     */
    private SmMenuDtlDTO convertToDTO(SmMenuDtl entity) {
        SmMenuDtlDTO dto = new SmMenuDtlDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
