package com.facility.service.impl;

import com.facility.dto.SiteParamDTO;
import com.facility.model.SiteParam;
import com.facility.repository.SiteParamRepository;
import com.facility.service.SiteParamService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of the SiteParamService interface.
 * <p>
 * This service class provides the actual logic for performing CRUD operations on the SiteParam entity.
 * It interacts with the SiteParamRepository to perform database operations and converts
 * between SiteParam entities and SiteParamDTOs.
 * </p>
 */
@Service
public class SiteParamServiceImpl implements SiteParamService {

    private final SiteParamRepository siteParamRepository;

    /**
     * Constructor to initialize the SiteParamServiceImpl with the SiteParamRepository.
     *
     * @param siteParamRepository the repository used to interact with the database
     */
    public SiteParamServiceImpl(SiteParamRepository siteParamRepository) {
        this.siteParamRepository = siteParamRepository;
    }

    /**
     * Creates a new SiteParam.
     * <p>
     * This method accepts a SiteParamDTO, converts it to a SiteParam entity, saves it to the repository,
     * and then returns the DTO with the updated information.
     * </p>
     *
     * @param siteParamDTO the SiteParamDTO to create
     * @return the created SiteParamDTO
     */
    @Override
    public SiteParamDTO createSiteParam(SiteParamDTO siteParamDTO) {
        SiteParam siteParam = new SiteParam();
        BeanUtils.copyProperties(siteParamDTO, siteParam);
        siteParam = siteParamRepository.save(siteParam);
        BeanUtils.copyProperties(siteParam, siteParamDTO);
        return siteParamDTO;
    }

    /**
     * Updates an existing SiteParam.
     * <p>
     * This method checks if the SiteParam with the given siteId exists. If it does, it updates the entity with
     * the provided values from the SiteParamDTO and saves it to the repository. If not, it throws an exception.
     * </p>
     *
     * @param siteParamDTO the SiteParamDTO with updated information
     * @return the updated SiteParamDTO
     * @throws IllegalArgumentException if the SiteParam with the given siteId is not found
     */
    @Override
    public SiteParamDTO updateSiteParam(SiteParamDTO siteParamDTO) {
        if(siteParamDTO.getSiteId() == null || siteParamDTO.getSiteId().isEmpty()) {
            throw new IllegalArgumentException("Site Id cannot be null or empty");
        }
        Optional<SiteParam> existingSiteParam = siteParamRepository.findBySiteId(siteParamDTO.getSiteId());
        if (existingSiteParam.isPresent()) {
            SiteParam siteParam = existingSiteParam.get();
            BeanUtils.copyProperties(siteParamDTO, siteParam);
            siteParam = siteParamRepository.save(siteParam);
            BeanUtils.copyProperties(siteParam, siteParamDTO);
            return siteParamDTO;
        } else {
            throw new IllegalArgumentException("SiteParam with siteId " + siteParamDTO.getSiteId() + " not found");
        }
    }

    /**
     * Deletes a SiteParam by its siteId.
     * <p>
     * This method deletes the SiteParam entity associated with the given siteId from the repository.
     * </p>
     *
     * @param siteId the unique identifier of the SiteParam to delete
     */
    @Override
    public void deleteSiteParam(String siteId) {
        if(siteId == null || siteId.isEmpty()) {
            throw new IllegalArgumentException("Site Id cannot be null or empty");
        }
        siteParamRepository.deleteById(siteId);
    }

    /**
     * Retrieves a SiteParam by its siteId.
     * <p>
     * This method checks if the SiteParam with the specified siteId exists. If it does, it converts
     * the entity to a DTO and returns it. If not, it throws an exception.
     * </p>
     *
     * @param siteId the unique identifier of the SiteParam to retrieve
     * @return the corresponding SiteParamDTO
     * @throws IllegalArgumentException if the SiteParam with the given siteId is not found
     */
    @Override
    public SiteParamDTO getSiteParamById(String siteId) {
        Optional<SiteParam> siteParam = siteParamRepository.findBySiteId(siteId);
        return siteParam.map(site -> {
            SiteParamDTO dto = new SiteParamDTO();
            BeanUtils.copyProperties(site, dto);
            return dto;
        }).orElseThrow(() -> new IllegalArgumentException("SiteParam with siteId " + siteId + " not found"));
    }

    /**
     * Retrieves all SiteParam records.
     * <p>
     * This method retrieves all SiteParam entities from the repository, converts them to DTOs,
     * and returns them as a list.
     * </p>
     *
     * @return a list of all SiteParamDTOs
     */
    @Override
    public List<SiteParamDTO> getAllSiteParams() {
        return siteParamRepository.findAll().stream()
                .map(site -> {
                    SiteParamDTO dto = new SiteParamDTO();
                    BeanUtils.copyProperties(site, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public Integer getNewAgeSexRangeFun() {
        return siteParamRepository.getNewAgeSexRangeFun();
    }

    public String getCriticalValueCheck()
    {
        return siteParamRepository.getCriticalValueCheck();
    }
}