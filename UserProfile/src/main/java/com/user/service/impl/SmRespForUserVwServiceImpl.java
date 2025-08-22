package com.user.service.impl;

import com.user.dto.SmRespForUserVwDTO;
import com.user.model.SmRespForUserVw;
import com.user.repository.SmRespForUserVwRepository;
import com.user.service.SmRespForUserVwService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing SM_RESP_FOR_USER_VW data.
 * <p>
 * This class provides the business logic for CRUD operations on the SM_RESP_FOR_USER_VW entity.
 * It uses {@link SmRespForUserVwRepository} to interact with the database.
 * </p>
 */
@Service
public class SmRespForUserVwServiceImpl implements SmRespForUserVwService {

    private final SmRespForUserVwRepository repository;

    /**
     * Constructor for dependency injection.
     *
     * @param repository the repository for accessing SM_RESP_FOR_USER_VW data.
     */
    public SmRespForUserVwServiceImpl(SmRespForUserVwRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a new SM_RESP_FOR_USER_VW record.
     *
     * @param dto the data transfer object containing the data to be saved.
     * @return the saved {@link SmRespForUserVwDTO}.
     */
    @Override
    public SmRespForUserVwDTO create(SmRespForUserVwDTO dto) {
        SmRespForUserVw entity = new SmRespForUserVw();
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Updates an existing SM_RESP_FOR_USER_VW record.
     *
     * @param dto the data transfer object containing the updated data.
     * @return the updated {@link SmRespForUserVwDTO}.
     * @throws RuntimeException if the entity with the specified ID is not found.
     */
    @Override
    public SmRespForUserVwDTO update(SmRespForUserVwDTO dto) {
        SmRespForUserVw entity = repository.findById(dto.getApplUserId())
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        BeanUtils.copyProperties(dto, entity);
        entity = repository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Deletes an existing SM_RESP_FOR_USER_VW record by ID.
     *
     * @param applUserId the ID of the entity to be deleted.
     * @throws RuntimeException if the entity with the specified ID is not found.
     */
    @Override
    public void delete(String applUserId) {
        SmRespForUserVw entity = repository.findById(applUserId)
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        repository.delete(entity);
    }

    /**
     * Retrieves an SM_RESP_FOR_USER_VW record by ID.
     *
     * @param applUserId the ID of the entity to be retrieved.
     * @return the retrieved {@link SmRespForUserVwDTO}.
     * @throws RuntimeException if the entity with the specified ID is not found.
     */
    @Override
    public SmRespForUserVwDTO getById(String applUserId) {
        SmRespForUserVw entity = repository.findById(applUserId)
                .orElseThrow(() -> new RuntimeException("Entity not found"));
        SmRespForUserVwDTO dto = new SmRespForUserVwDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Retrieves all SM_RESP_FOR_USER_VW records.
     *
     * @return a list of {@link SmRespForUserVwDTO}.
     */
    @Override
    public List<SmRespForUserVwDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(entity -> {
                    SmRespForUserVwDTO dto = new SmRespForUserVwDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
