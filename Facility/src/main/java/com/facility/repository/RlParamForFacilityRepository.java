package com.facility.repository;

import com.facility.model.RlParamForFacility;
import org.springframework.data.jpa.repository.JpaRepository;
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
     * Retrieves the {@link RlParamForFacility} entity associated with the given operating facility ID.
     *
     * @param facilityId the ID of the facility
     * @return an {@link Optional} containing the {@link RlParamForFacility} if found, or an empty {@link Optional} if not found
     */
    Optional<RlParamForFacility> getByOperatingFacilityId(@Param("facilityId") String facilityId);

  @Query(value = "SELECT NVL(Parent_Facility_Id, Operating_Facility_Id) AS parentFacilityId, " +
      "NVL(SPECIMEN_LENGTH, :specimenLength) AS specimenLength " +
      "FROM RL_PARAM_FOR_FACILITY " +
      "WHERE Operating_Facility_Id = :orderedFacilityId",
      nativeQuery = true)
  List<String> findParentFacilityIdAndSpecimenLength(@Param("specimenLength") String lSpecimenNoLen,
                                                     @Param("orderedFacilityId") String orderedFacilityId);

  @Query("SELECT 'Y' " +
      "FROM RlParamForFacility r " +
      "WHERE r.operatingFacilityId = :parentFacilityId")
  String findParentFacilityIdExists(@Param("parentFacilityId") String parentFacilityId);


}