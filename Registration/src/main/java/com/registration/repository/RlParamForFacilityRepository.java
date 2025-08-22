package com.registration.repository;

import com.registration.model.RlParamForFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for accessing and performing CRUD operations on the RlParamForFacility entity.
 * Extends {@link JpaRepository} to provide basic persistence operations.
 * <p>
 * This repository provides a method to retrieve a {@link RlParamForFacility} entity by its operating facility ID.
 */
@Repository
public interface RlParamForFacilityRepository extends JpaRepository<RlParamForFacility, String> {

    /**
     * Retrieves the document type code for a specific facility.
     *
     * @param facilityId the ID of the facility
     * @return the document type code
     */
    @Query("SELECT r.docTypeCode FROM RlParamForFacility r WHERE r.operatingFacilityId = :facilityId")
    String findDocTypeCodeByFacilityId(@Param("facilityId") String facilityId);
}