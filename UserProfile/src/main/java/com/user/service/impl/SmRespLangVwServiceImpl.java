package com.user.service.impl;

import com.user.dto.SmRespLangVwDTO;
import com.user.model.SmRespLangVw;
import com.user.repository.SmRespLangVwRepository;
import com.user.service.SmRespLangVwService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing SM_RESP_LANG_VW data.
 * <p>
 * This class provides the implementation of CRUD operations for the SM_RESP_LANG_VW entity.
 * It uses the repository layer to interact with the database and BeanUtils to map between
 * entities and DTOs.
 * </p>
 */
@Service
public class SmRespLangVwServiceImpl implements SmRespLangVwService {

    private final SmRespLangVwRepository repository;

    /**
     * Constructor to initialize SmRespLangVwServiceImpl with a repository instance.
     *
     * @param repository the repository layer for SM_RESP_LANG_VW operations.
     */
    public SmRespLangVwServiceImpl(SmRespLangVwRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a new SM_RESP_LANG_VW record.
     *
     * @param dto the data transfer object containing details of the record to be created.
     * @return the created SM_RESP_LANG_VW record as a DTO.
     */
    @Override
    public SmRespLangVwDTO create(SmRespLangVwDTO dto) {
        SmRespLangVw entity = new SmRespLangVw();
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Updates an existing SM_RESP_LANG_VW record.
     *
     * @param dto the data transfer object containing updated details of the record.
     * @return the updated SM_RESP_LANG_VW record as a DTO.
     */
    @Override
    public SmRespLangVwDTO update(SmRespLangVwDTO dto) {
        SmRespLangVw entity = repository.findById(dto.getRespId())
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Deletes an SM_RESP_LANG_VW record by its ID.
     *
     * @param respId the ID of the record to delete.
     */
    @Override
    public void delete(String respId) {
        SmRespLangVw entity = repository.findById(respId)
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        repository.delete(entity);
    }

    /**
     * Retrieves an SM_RESP_LANG_VW record by its ID.
     *
     * @param respId the ID of the record to retrieve.
     * @return the retrieved SM_RESP_LANG_VW record as a DTO.
     */
    @Override
    public SmRespLangVwDTO getById(String respId) {
        SmRespLangVw entity = repository.findById(respId)
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        SmRespLangVwDTO dto = new SmRespLangVwDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Retrieves all SM_RESP_LANG_VW records.
     *
     * @return a list of all SM_RESP_LANG_VW records as DTOs.
     */
    @Override
    public List<SmRespLangVwDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(entity -> {
                    SmRespLangVwDTO dto = new SmRespLangVwDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}