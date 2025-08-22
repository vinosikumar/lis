package com.facility.controller;

import com.facility.dto.SmInstallationDTO;
import com.facility.service.SmInstallationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing SM Installation.
 * <p>
 * This controller exposes endpoints for creating, updating, retrieving, and deleting SM Installation data.
 * The API allows interaction with the SM_INSTALLATION data through HTTP methods such as POST, PUT, GET, and DELETE.
 * </p>
 */
@RestController
@RequestMapping("/api/sm-installations")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class SmInstallationController {

    private final SmInstallationService smInstallationService;

    /**
     * Constructs a SmInstallationController with the provided SmInstallationService.
     *
     * @param smInstallationService the service used to handle SM Installation operations
     */
    public SmInstallationController(SmInstallationService smInstallationService) {
        this.smInstallationService = smInstallationService;
    }

    /**
     * Creates a new SM Installation.
     * <p>
     * This endpoint accepts an SM Installation DTO in the request body, processes the creation,
     * and returns the created SM Installation DTO.
     * </p>
     *
     * @param smInstallationDTO the DTO representing the SM Installation to be created
     * @return the created SM Installation DTO
     */
    @PostMapping
    public SmInstallationDTO createSmInstallation(@RequestBody SmInstallationDTO smInstallationDTO) {
        return smInstallationService.createSmInstallation(smInstallationDTO);
    }

    /**
     * Updates an existing SM Installation.
     * <p>
     * This endpoint accepts an updated SM Installation DTO in the request body, processes the update,
     * and returns the updated SM Installation DTO.
     * </p>
     *
     * @param smInstallationDTO the DTO representing the updated SM Installation data
     * @return the updated SM Installation DTO
     */
    @PutMapping
    public SmInstallationDTO updateSmInstallation(@RequestBody SmInstallationDTO smInstallationDTO) {
        return smInstallationService.updateSmInstallation(smInstallationDTO);
    }

    /**
     * Deletes an SM Installation by its product ID.
     * <p>
     * This endpoint deletes the SM Installation associated with the provided product ID.
     * </p>
     *
     * @param productId the ID of the SM Installation to be deleted
     */
    @DeleteMapping("/{productId}")
    public void deleteSmInstallation(@PathVariable String productId) {
        smInstallationService.deleteSmInstallation(productId);
    }

    /**
     * Retrieves an SM Installation by its product ID.
     * <p>
     * This endpoint returns the SM Installation associated with the provided product ID.
     * </p>
     *
     * @param productId the ID of the SM Installation to retrieve
     * @return the SM Installation DTO associated with the provided product ID
     */
    @GetMapping("/{productId}")
    public SmInstallationDTO getSmInstallationById(@PathVariable String productId) {
        return smInstallationService.getSmInstallationById(productId);
    }

    /**
     * Retrieves all SM Installations.
     * <p>
     * This endpoint returns a list of all SM Installation DTOs.
     * </p>
     *
     * @return a list of all SM Installation DTOs
     */
    @GetMapping
    public List<SmInstallationDTO> getAllSmInstallations() {
        return smInstallationService.getAllSmInstallations();
    }
}
