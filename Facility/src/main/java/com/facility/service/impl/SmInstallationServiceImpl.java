package com.facility.service.impl;

import com.facility.dto.SmInstallationDTO;
import com.facility.model.SmInstallation;
import com.facility.repository.SmInstallationRepository;
import com.facility.service.SmInstallationService;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * Service Implementation for managing SM Installation.
 * <p>
 * This class implements the methods for CRUD operations on SM Installation data,
 * interacting with the repository and handling the conversion between entity and DTO.
 * </p>
 */
@Service
public class SmInstallationServiceImpl implements SmInstallationService {

    private final SmInstallationRepository smInstallationRepository;
    private static final String SM_INSTALLATION_NOT_FOUND_MSG = "SM Installation not found";
    /**
     * Constructor that initializes the SM Installation repository.
     *
     * @param smInstallationRepository the repository to manage SM Installation data
     */
    public SmInstallationServiceImpl(SmInstallationRepository smInstallationRepository) {
        this.smInstallationRepository = smInstallationRepository;
    }

    /**
     * Creates a new SM Installation.
     * <p>
     * This method receives an {@link SmInstallationDTO}, converts it to an entity,
     * saves the entity to the database, and returns the same DTO with the updated data.
     * </p>
     *
     * @param smInstallationDTO the DTO containing the data to create the SM Installation
     * @return the created {@link SmInstallationDTO} with the updated data
     */
    @Override
    public SmInstallationDTO createSmInstallation(SmInstallationDTO smInstallationDTO) {
        SmInstallation smInstallation = new SmInstallation();
        BeanUtils.copyProperties(smInstallationDTO, smInstallation);
        smInstallation = smInstallationRepository.save(smInstallation);
        BeanUtils.copyProperties(smInstallation, smInstallationDTO);
        return smInstallationDTO;
    }

    /**
     * Updates an existing SM Installation.
     * <p>
     * This method updates an existing SM Installation record. If the SM Installation is found,
     * it copies the properties from the DTO to the entity and saves the updated entity.
     * </p>
     *
     * @param smInstallationDTO the DTO containing the updated data for the SM Installation
     * @return the updated {@link SmInstallationDTO}
     * @throws RuntimeException if the SM Installation is not found
     */
    @Override
    public SmInstallationDTO updateSmInstallation(SmInstallationDTO smInstallationDTO) {
        SmInstallation smInstallation = smInstallationRepository.findByProductId(smInstallationDTO.getProductId())
                .orElseThrow(() -> new RuntimeException(SM_INSTALLATION_NOT_FOUND_MSG));
        BeanUtils.copyProperties(smInstallationDTO, smInstallation);
        smInstallation = smInstallationRepository.save(smInstallation);
        BeanUtils.copyProperties(smInstallation, smInstallationDTO);
        return smInstallationDTO;
    }

    /**
     * Deletes an SM Installation by its product ID.
     * <p>
     * This method deletes the SM Installation record with the given product ID from the database.
     * </p>
     *
     * @param productId the product ID of the SM Installation to delete
     * @throws RuntimeException if the SM Installation is not found
     */
    @Override
    public void deleteSmInstallation(String productId) {
        SmInstallation smInstallation = smInstallationRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException(SM_INSTALLATION_NOT_FOUND_MSG));
        smInstallationRepository.delete(smInstallation);
    }

    /**
     * Retrieves an SM Installation by its product ID.
     * <p>
     * This method fetches the SM Installation record by the product ID and converts it into a DTO.
     * </p>
     *
     * @param productId the product ID of the SM Installation to retrieve
     * @return the {@link SmInstallationDTO} corresponding to the given product ID
     * @throws RuntimeException if the SM Installation is not found
     */
    @Override
    public SmInstallationDTO getSmInstallationById(String productId) {
        SmInstallation smInstallation = smInstallationRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException(SM_INSTALLATION_NOT_FOUND_MSG));
        SmInstallationDTO smInstallationDTO = new SmInstallationDTO();
        BeanUtils.copyProperties(smInstallation, smInstallationDTO);
        return smInstallationDTO;
    }

    /**
     * Retrieves all SM Installations.
     * <p>
     * This method retrieves all SM Installation records from the database and converts each entity
     * into a DTO before returning the list.
     * </p>
     *
     * @return a list of {@link SmInstallationDTO} objects representing all SM Installations
     */
    @Override
    public List<SmInstallationDTO> getAllSmInstallations() {
        return smInstallationRepository.findAll()
                .stream()
                .map(smInstallation -> {
                    SmInstallationDTO smInstallationDTO = new SmInstallationDTO();
                    BeanUtils.copyProperties(smInstallation, smInstallationDTO);
                    return smInstallationDTO;
                }).toList();
    }
}
