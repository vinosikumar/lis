package com.acknowledge.repository;

import com.acknowledge.model.ReferredSpecimen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Referred specimen repository.
 */
public interface ReferredSpecimenRepository extends JpaRepository<ReferredSpecimen, Long> {

    /**
     * Count by facility specimen test section long.
     *
     * @param facilityId  the facility id
     * @param specimenNo  the specimen no
     * @param testCode    the test code
     * @param sectionCode the section code
     * @return the long
     */
    @Query("SELECT COUNT(rs) FROM ReferredSpecimen rs " +
            "WHERE rs.operatingFacilityId = :facilityId " +
            "AND rs.specimenNo = :specimenNo " +
            "AND rs.testCode = :testCode " +
            "AND rs.sectionCode = :sectionCode")
    long countByFacilitySpecimenTestSection(
            @Param("facilityId") String facilityId,
            @Param("specimenNo") Long specimenNo,
            @Param("testCode") String testCode,
            @Param("sectionCode") String sectionCode);
}