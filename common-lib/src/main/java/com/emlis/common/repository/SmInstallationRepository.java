package com.emlis.common.repository;

import com.emlis.common.model.SmInstallation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing SM Installation data.
 * <p>
 * This repository provides methods to interact with the database for the SM Installation entity.
 * It extends the JpaRepository to provide CRUD operations and custom queries specific to the SM Installation entity.
 * </p>
 */
@Repository
public interface SmInstallationRepository extends JpaRepository<SmInstallation, String> {

    @Query(value = "SELECT 'Y' FROM sm_installation FETCH FIRST 1 ROWS ONLY", nativeQuery = true)
    String checkSmInstallationTable();


}
