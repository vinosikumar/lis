package com.facility.service;

import com.facility.dto.SiteParamDTO;

import java.util.List;

/**
 * Service interface for managing SiteParam.
 * <p>
 * This interface defines the contract for managing the SiteParam entity,
 * including methods for CRUD operations. It allows for creating, updating,
 * retrieving, and deleting SiteParam records.
 * </p>
 */
public interface SiteParamService {

    /**
     * Creates a new SiteParam.
     * <p>
     * This method is used to create a new SiteParam entity based on the provided DTO.
     * </p>
     *
     * @param siteParamDTO the SiteParamDTO containing the details for the new SiteParam
     * @return the created SiteParamDTO with updated information
     */
    SiteParamDTO createSiteParam(SiteParamDTO siteParamDTO);

    /**
     * Updates an existing SiteParam.
     * <p>
     * This method is used to update an existing SiteParam entity using the provided DTO.
     * The method checks if the SiteParam exists and updates the values accordingly.
     * </p>
     *
     * @param siteParamDTO the SiteParamDTO containing the updated information
     * @return the updated SiteParamDTO
     */
    SiteParamDTO updateSiteParam(SiteParamDTO siteParamDTO);

    /**
     * Deletes a SiteParam by its siteId.
     * <p>
     * This method deletes the SiteParam entity associated with the provided siteId.
     * </p>
     *
     * @param siteId the unique identifier of the SiteParam to delete
     */
    void deleteSiteParam(String siteId);

    /**
     * Retrieves a SiteParam by its siteId.
     * <p>
     * This method retrieves a SiteParam entity based on its unique siteId and converts it to a DTO.
     * </p>
     *
     * @param siteId the unique identifier of the SiteParam to retrieve
     * @return the corresponding SiteParamDTO
     * @throws IllegalArgumentException if the SiteParam with the given siteId is not found
     */
    SiteParamDTO getSiteParamById(String siteId);

    /**
     * Retrieves all SiteParam records.
     * <p>
     * This method retrieves all SiteParam entities from the data source and converts them into a list of DTOs.
     * </p>
     *
     * @return a list of all SiteParamDTOs
     */
    List<SiteParamDTO> getAllSiteParams();
    Integer getNewAgeSexRangeFun();
    String getCriticalValueCheck();
}