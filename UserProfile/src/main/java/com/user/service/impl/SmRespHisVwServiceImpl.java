package com.user.service.impl;

import com.user.dto.SmRespHisVwDTO;
import com.user.model.SmRespHisVw;
import com.user.repository.SmRespHisVwRepository;
import com.user.service.SmRespHisVwService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for managing SM_RESP_HIS_VW entities.
 * Provides methods for creating, reading, updating, and deleting response history records.
 */
@Service
public class SmRespHisVwServiceImpl implements SmRespHisVwService {

    private final SmRespHisVwRepository smRespHisVwRepository;

    /**
     * Constructor for SmRespHisVwServiceImpl.
     *
     * @param smRespHisVwRepository the repository used to access the SM_RESP_HIS_VW data.
     */
    public SmRespHisVwServiceImpl(SmRespHisVwRepository smRespHisVwRepository) {
        this.smRespHisVwRepository = smRespHisVwRepository;
    }

    /**
     * Creates a new response history record.
     *
     * @param smRespHisVwDTO the SmRespHisVwDTO to create.
     * @return the created SmRespHisVwDTO.
     */
    @Override
    public SmRespHisVwDTO create(SmRespHisVwDTO smRespHisVwDTO) {
        SmRespHisVw entity = new SmRespHisVw();
        BeanUtils.copyProperties(smRespHisVwDTO, entity);
        SmRespHisVw savedEntity = smRespHisVwRepository.save(entity);
        SmRespHisVwDTO result = new SmRespHisVwDTO();
        BeanUtils.copyProperties(savedEntity, result);
        return result;
    }

    /**
     * Updates an existing response history record.
     *
     * @param respId the ID of the response history record to update.
     * @param smRespHisVwDTO the updated SmRespHisVwDTO.
     * @return the updated SmRespHisVwDTO.
     * @throws RuntimeException if no response history record is found with the given ID.
     */
    @Override
    public SmRespHisVwDTO update(String respId, SmRespHisVwDTO smRespHisVwDTO) {
        Optional<SmRespHisVw> optionalEntity = smRespHisVwRepository.findById(respId);
        if (optionalEntity.isEmpty()) {
            throw new RuntimeException("Entity not found for ID: " + respId);
        }
        SmRespHisVw entity = optionalEntity.get();
        BeanUtils.copyProperties(smRespHisVwDTO, entity, "respId");
        SmRespHisVw updatedEntity = smRespHisVwRepository.save(entity);
        SmRespHisVwDTO result = new SmRespHisVwDTO();
        BeanUtils.copyProperties(updatedEntity, result);
        return result;
    }

    /**
     * Deletes a response history record by its ID.
     *
     * @param respId the ID of the response history record to delete.
     * @throws RuntimeException if the response history record is not found.
     */
    @Override
    public void delete(String respId) {
        smRespHisVwRepository.deleteById(respId);
    }

    /**
     * Retrieves a response history record by its ID.
     *
     * @param respId the ID of the response history record to retrieve.
     * @return the SmRespHisVwDTO representing the response history record.
     * @throws RuntimeException if no response history record is found with the given ID.
     */
    @Override
    public SmRespHisVwDTO getById(String respId) {
        SmRespHisVw entity = smRespHisVwRepository.findById(respId)
                .orElseThrow(() -> new RuntimeException("Entity not found for ID: " + respId));
        SmRespHisVwDTO result = new SmRespHisVwDTO();
        BeanUtils.copyProperties(entity, result);
        return result;
    }

    /**
     * Retrieves all response history records.
     *
     * @return a list of SmRespHisVwDTO representing all response history records.
     */
    @Override
    public List<SmRespHisVwDTO> getAll() {
        return smRespHisVwRepository.findAll().stream()
                .map(entity -> {
                    SmRespHisVwDTO dto = new SmRespHisVwDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                }).collect(Collectors.toList());
    }
}
