package com.testbase.service.impl;

import com.testbase.dto.RlGroupTestDetailDTO;
import com.testbase.model.RlGroupTestDetail;
import com.testbase.repository.RlGroupTestDetailRepository;
import com.testbase.service.RlGroupTestDetailService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * Implementation of the {@link RlGroupTestDetailService} interface.
 * <p>
 * Provides CRUD operations for the RL_GROUP_TEST_DETAIL entity.
 * </p>
 */
@Service
public class RlGroupTestDetailServiceImpl implements RlGroupTestDetailService {

    private final RlGroupTestDetailRepository rlGroupTestDetailRepository;

    /**
     * Constructor for dependency injection of {@link RlGroupTestDetailRepository}.
     *
     * @param rlGroupTestDetailRepository the repository for RL_GROUP_TEST_DETAIL entity.
     */
    public RlGroupTestDetailServiceImpl(RlGroupTestDetailRepository rlGroupTestDetailRepository) {
        this.rlGroupTestDetailRepository = rlGroupTestDetailRepository;
    }

    /**
     * Creates a new group test detail.
     *
     * @param rlGroupTestDetailDTO the DTO containing details of the group test to create.
     * @return the created group test detail as a DTO.
     */
    @Override
    public RlGroupTestDetailDTO createGroupTestDetail(RlGroupTestDetailDTO rlGroupTestDetailDTO) {
        RlGroupTestDetail entity = new RlGroupTestDetail();
        BeanUtils.copyProperties(rlGroupTestDetailDTO, entity);
        entity = rlGroupTestDetailRepository.save(entity);
        RlGroupTestDetailDTO resultDTO = new RlGroupTestDetailDTO();
        BeanUtils.copyProperties(entity, resultDTO);
        return resultDTO;
    }

    /**
     * Updates an existing group test detail.
     *
     * @param rlGroupTestDetailDTO the DTO containing updated details of the group test.
     * @return the updated group test detail as a DTO.
     * @throws RuntimeException if the group test detail is not found by its group test code.
     */
    @Override
    public RlGroupTestDetailDTO updateGroupTestDetail(RlGroupTestDetailDTO rlGroupTestDetailDTO) {
        RlGroupTestDetail entity = rlGroupTestDetailRepository.findById(rlGroupTestDetailDTO.getGroupTestCode())
                .orElseThrow(() -> new IllegalArgumentException("Group Test Detail not found"));
        BeanUtils.copyProperties(rlGroupTestDetailDTO, entity);
        entity = rlGroupTestDetailRepository.save(entity);
        RlGroupTestDetailDTO resultDTO = new RlGroupTestDetailDTO();
        BeanUtils.copyProperties(entity, resultDTO);
        return resultDTO;
    }

    /**
     * Retrieves a group test detail by its group test code.
     *
     * @param groupTestCode the code of the group test to retrieve.
     * @return the group test detail as a DTO.
     * @throws RuntimeException if no group test detail is found with the specified group test code.
     */
    @Override
    public RlGroupTestDetailDTO getGroupTestDetailByGroupTestCode(String groupTestCode) {
        RlGroupTestDetail entity = rlGroupTestDetailRepository.findById(groupTestCode)
                .orElseThrow(() -> new IllegalArgumentException("Group Test Detail not found"));
        RlGroupTestDetailDTO resultDTO = new RlGroupTestDetailDTO();
        BeanUtils.copyProperties(entity, resultDTO);
        return resultDTO;
    }

    /**
     * Retrieves all group test details.
     *
     * @return a list of all group test details as DTOs.
     */
    @Override
    public List<RlGroupTestDetailDTO> getAllGroupTestDetails() {
        return rlGroupTestDetailRepository.findAll()
                .stream()
                .map(entity -> {
                    RlGroupTestDetailDTO dto = new RlGroupTestDetailDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Deletes a group test detail by its group test code.
     *
     * @param groupTestCode the code of the group test to delete.
     */
    @Override
    public void deleteGroupTestDetail(String groupTestCode) {
        if(groupTestCode == null) {
            throw new IllegalArgumentException("Group Test Code cannot be null");
        }
        rlGroupTestDetailRepository.deleteById(groupTestCode);
    }
}
