package com.facility.repository;

import com.facility.model.SmFacilityParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing and performing CRUD operations on the SmFacilityParam entity.
 * Extends {@link JpaRepository} to provide basic persistence operations.
 * <p>
 * This repository contains a custom query method to retrieve the facility name for a specific facility ID.
 */
@Repository
public interface SmFacilityParamRepository extends JpaRepository<SmFacilityParam, String> {

    /**
     * Retrieves the name of the facility based on the provided facility ID.
     *
     * @param facilityId the ID of the facility
     * @return the name of the facility associated with the given facility ID
     */
    @Query("SELECT s.facilityName " +
        "FROM SmFacilityParam s " +
        "WHERE s.facilityId = :facilityId")
    String getFacilityNameByFacilityId(@Param("facilityId") String facilityId);


}
