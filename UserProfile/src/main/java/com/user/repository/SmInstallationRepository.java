package com.user.repository;

import com.user.model.SmInstallation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing the VersionID entity from the database.
 *
 * Provides methods for querying the system's version information stored in the database.
 */
@Repository
public interface SmInstallationRepository extends JpaRepository<SmInstallation, Long> {

    /**
     * Retrieves the current version number from the database.
     *
     * This method executes a native SQL query to fetch the version number from the SM_INSTALLATION table.
     *
     * @return the version number of the system as a string
     */
    @Query(value = "SELECT VERSION_NO, COPYRIGHTS_DTLS FROM SM_INSTALLATION", nativeQuery = true)
    Object[] findVersionAndCopyrightInfo();

}

