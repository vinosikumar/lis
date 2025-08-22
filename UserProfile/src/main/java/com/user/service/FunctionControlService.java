package com.user.service;

import com.user.dto.FunctionControlDTO;

import java.util.List;

/**
 * Service interface for managing FunctionControl.
 * <p>
 * This interface defines the contract for managing the FunctionControl entity,
 * including methods for CRUD operations such as creating, updating, deleting,
 * retrieving a single FunctionControl, and retrieving all FunctionControls.
 * </p>
 */
public interface FunctionControlService {

    /**
     * Creates a new FunctionControl.
     * <p>
     * This method is used to create a new FunctionControl record. It takes a FunctionControlDTO
     * containing the details of the FunctionControl to be created, saves it in the database,
     * and returns the created FunctionControlDTO.
     * </p>
     *
     * @param functionControlDTO the DTO containing the details for the FunctionControl to be created
     * @return the created FunctionControlDTO
     */
    FunctionControlDTO createFunctionControl(FunctionControlDTO functionControlDTO);

    /**
     * Updates an existing FunctionControl.
     * <p>
     * This method is used to update an existing FunctionControl record. It takes a FunctionControlDTO
     * with the updated details and saves the changes in the database, returning the updated FunctionControlDTO.
     * </p>
     *
     * @param functionControlDTO the DTO containing the updated details for the FunctionControl
     * @return the updated FunctionControlDTO
     */
    FunctionControlDTO updateFunctionControl(FunctionControlDTO functionControlDTO);

    /**
     * Deletes a FunctionControl by its siteId.
     * <p>
     * This method deletes the FunctionControl record identified by the provided siteId.
     * If no record is found, it may throw an exception.
     * </p>
     *
     * @param siteId the unique identifier of the FunctionControl to be deleted
     */
    void deleteFunctionControl(String siteId);

    /**
     * Retrieves a FunctionControl by its siteId.
     * <p>
     * This method retrieves a FunctionControl record identified by the provided siteId
     * and returns it as a FunctionControlDTO. If no record is found, it may throw an exception.
     * </p>
     *
     * @param siteId the unique identifier of the FunctionControl to retrieve
     * @return the FunctionControlDTO of the retrieved FunctionControl
     */
    FunctionControlDTO getFunctionControlById(String siteId);

    /**
     * Retrieves all FunctionControls.
     * <p>
     * This method retrieves all FunctionControl records from the database and returns them
     * as a list of FunctionControlDTOs.
     * </p>
     *
     * @return a list of FunctionControlDTOs representing all FunctionControls in the database
     */
    List<FunctionControlDTO> getAllFunctionControls();

    String checkUserAssignment(String userId, String facilityId, String sectionCode, String languageId, String version);


}
