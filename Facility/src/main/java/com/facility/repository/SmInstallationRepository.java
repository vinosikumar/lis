package com.facility.repository;

import com.facility.model.SmInstallation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for accessing SM Installation data.
 * <p>
 * This repository provides methods to interact with the database for the SM Installation entity.
 * It extends the JpaRepository to provide CRUD operations and custom queries specific to the SM Installation entity.
 * </p>
 */
@Repository
public interface SmInstallationRepository extends JpaRepository<SmInstallation, String> {

    /**
     * Finds a SM Installation by its product ID.
     * <p>
     * This method allows retrieving a SM Installation record based on the unique product ID.
     * It returns an {@link Optional} containing the found SM Installation, or empty if no record is found.
     * </p>
     *
     * @param productId the unique product ID of the SM Installation to be retrieved
     * @return an {@link Optional} containing the SM Installation if found, or empty if no record matches the given product ID
     */
    Optional<SmInstallation> findByProductId(String productId);
}
