package com.result.repository;

import com.result.model.ResultOrganism;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ResultOrganismRepository extends JpaRepository<ResultOrganism, Long> {

    @Query("SELECT COUNT(r) FROM ResultOrganism r " +
            "WHERE r.patientId = :patientId " +
            "AND r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.groupTestCode = :groupTestCode " +
            "AND r.testCode = :testCode")
    int countByCriteria(@Param("patientId") String patientId,
                         @Param("specimenNo") String specimenNo,
                         @Param("facilityId") String facilityId,
                         @Param("groupTestCode") String groupTestCode,
                         @Param("testCode") String testCode);

}
