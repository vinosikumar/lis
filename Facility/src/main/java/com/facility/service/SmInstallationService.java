package com.facility.service;

import com.facility.dto.SmInstallationDTO;

import java.util.List;

/**
 * Service interface for managing SM Installation.
 * <p>
 * This interface defines the contract for managing SM Installation data,
 * including CRUD operations such as creating, updating, retrieving, and deleting SM Installations.
 * </p>
 */
public interface SmInstallationService {

    /**
     * Creates a new SM Installation.
     * <p>
     * This method accepts an {@link SmInstallationDTO} object, performs the necessary operations
     * to create the SM Installation in the database, and returns the created {@link SmInstallationDTO}.
     * </p>
     *
     * @param smInstallationDTO the DTO containing the data to create the SM Installation
     * @return the created {@link SmInstallationDTO} with the updated data
     */
    SmInstallationDTO createSmInstallation(SmInstallationDTO smInstallationDTO);

    /**
     * Updates an existing SM Installation.
     * <p>
     * This method receives an updated {@link SmInstallationDTO}, checks if the corresponding SM Installation
     * exists, and updates the database with the new data. It then returns the updated {@link SmInstallationDTO}.
     * </p>
     *
     * @param smInstallationDTO the DTO containing the updated data for the SM Installation
     * @return the updated {@link SmInstallationDTO}
     */
    SmInstallationDTO updateSmInstallation(SmInstallationDTO smInstallationDTO);

    /**
     * Deletes an SM Installation by its product ID.
     * <p>
     * This method deletes the SM Installation record corresponding to the given product ID from the database.
     * </p>
     *
     * @param productId the product ID of the SM Installation to delete
     */
    void deleteSmInstallation(String productId);

    /**
     * Retrieves an SM Installation by its product ID.
     * <p>
     * This method fetches the SM Installation record from the database corresponding to the given product ID
     * and returns it as a {@link SmInstallationDTO}.
     * </p>
     *
     * @param productId the product ID of the SM Installation to retrieve
     * @return the {@link SmInstallationDTO} corresponding to the given product ID
     */
    SmInstallationDTO getSmInstallationById(String productId);

    /**
     * Retrieves all SM Installations.
     * <p>
     * This method fetches all SM Installation records from the database and returns them as a list of
     * {@link SmInstallationDTO} objects.
     * </p>
     *
     * @return a list of {@link SmInstallationDTO} objects representing all SM Installations
     */
    List<SmInstallationDTO> getAllSmInstallations();
}
