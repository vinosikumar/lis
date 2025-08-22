package com.user.service.impl;

import com.user.dto.SmMenuHdrLangVwDTO;
import com.user.model.SmMenuHdrLangVw;
import com.user.repository.SmMenuHdrLangVwRepository;
import com.user.service.SmMenuHdrLangVwService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing SMMenuHdrLangVw entities.
 * Provides methods to create, read, update, and delete menu header language view records.
 */
@Service
public class SmMenuHdrLangVwServiceImpl implements SmMenuHdrLangVwService {

    private final SmMenuHdrLangVwRepository repository;

    /**
     * Constructor for SmMenuHdrLangVwServiceImpl.
     *
     * @param repository the repository used to access the SMMenuHdrLangVw data.
     */
    public SmMenuHdrLangVwServiceImpl(SmMenuHdrLangVwRepository repository) {
        this.repository = repository;
    }

    /**
     * Retrieves all menu header language view records.
     *
     * @return a list of SmMenuHdrLangVwDTO representing all menu header language view records.
     */
    @Override
    public List<SmMenuHdrLangVwDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a menu header language view record by its ID.
     *
     * @param menuId the ID of the menu header language view to retrieve.
     * @return the SmMenuHdrLangVwDTO representing the menu header language view record.
     * @throws RuntimeException if no menu header language view record is found with the given ID.
     */
    @Override
    public SmMenuHdrLangVwDTO getById(String menuId) {
        SmMenuHdrLangVw entity = repository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu not found with ID: " + menuId));
        return convertToDTO(entity);
    }

    /**
     * Creates a new menu header language view record.
     *
     * @param dto the SmMenuHdrLangVwDTO to create.
     * @return the created SmMenuHdrLangVwDTO.
     */
    @Override
    public SmMenuHdrLangVwDTO create(SmMenuHdrLangVwDTO dto) {
        SmMenuHdrLangVw entity = new SmMenuHdrLangVw();
        BeanUtils.copyProperties(dto, entity);
        SmMenuHdrLangVw savedEntity = repository.save(entity);
        return convertToDTO(savedEntity);
    }

    /**
     * Updates an existing menu header language view record.
     *
     * @param menuId the ID of the menu header language view to update.
     * @param dto the updated SmMenuHdrLangVwDTO.
     * @return the updated SmMenuHdrLangVwDTO.
     * @throws RuntimeException if no menu header language view record is found with the given ID.
     */
    @Override
    public SmMenuHdrLangVwDTO update(String menuId, SmMenuHdrLangVwDTO dto) {
        SmMenuHdrLangVw existingEntity = repository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu not found with ID: " + menuId));
        BeanUtils.copyProperties(dto, existingEntity, "menuId");
        SmMenuHdrLangVw updatedEntity = repository.save(existingEntity);
        return convertToDTO(updatedEntity);
    }

    /**
     * Deletes a menu header language view record by its ID.
     *
     * @param menuId the ID of the menu header language view to delete.
     * @throws RuntimeException if no menu header language view record is found with the given ID.
     */
    @Override
    public void delete(String menuId) {
        if (!repository.existsById(menuId)) {
            throw new RuntimeException("Menu not found with ID: " + menuId);
        }
        repository.deleteById(menuId);
    }

    /**
     * Converts a SmMenuHdrLangVw entity to a SmMenuHdrLangVwDTO.
     *
     * @param entity the SmMenuHdrLangVw entity to convert.
     * @return the corresponding SmMenuHdrLangVwDTO.
     */
    private SmMenuHdrLangVwDTO convertToDTO(SmMenuHdrLangVw entity) {
        SmMenuHdrLangVwDTO dto = new SmMenuHdrLangVwDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
