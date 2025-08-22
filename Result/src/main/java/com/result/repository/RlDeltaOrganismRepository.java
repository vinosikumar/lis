package com.result.repository;

import com.result.model.RlDeltaOrganism;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface RlDeltaOrganismRepository extends JpaRepository<RlDeltaOrganism, Long> {


    @Modifying
    @Query("UPDATE RlDeltaOrganism r " +
            "SET r.sensitivityInd = :sensitivityInd, " +
            "    r.specimenDate = :specimenDate, " +
            "    r.modifiedById = :modifiedById, " +
            "    r.modifiedDate = :modifiedDate, " +
            "    r.modifiedAtWsNo = :wsNo, " +
            "    r.modifiedFacilityId = :facilityId " +
            "WHERE r.patientId = :patientId " +
            "AND r.testCode = :testCode " +
            "AND r.organismCode = :organismCode " +
            "AND r.antibioticCode = :antibioticCode")
    int updateOrganismRecord(@Param("sensitivityInd") String sensitivityInd,
                             @Param("specimenDate") Date specimenDate,
                             @Param("modifiedById") String modifiedById,
                             @Param("modifiedDate") Date modifiedDate,
                             @Param("wsNo") String wsNo,
                             @Param("facilityId") String facilityId,
                             @Param("patientId") String patientId,
                             @Param("testCode") String testCode,
                             @Param("organismCode") String organismCode,
                             @Param("antibioticCode") String antibioticCode);


    @Query("SELECT r.modifiedDate, r.sensitivityInd " +
            "FROM RlDeltaOrganism r " +
            "WHERE r.patientId = :patientId " +
            "AND r.testCode = :testCode " +
            "AND r.antibioticCode = :antibioticCode " +
            "AND r.modifiedDate = (SELECT MAX(r2.modifiedDate) " +
            "                      FROM RlDeltaOrganism r2 " +
            "                      WHERE r2.patientId = :patientId " +
            "                      AND r2.testCode = :testCode " +
            "                      AND r2.antibioticCode = :antibioticCode)")
    Object[] findLatestModifiedDateAndSensitivityInd(
            @Param("patientId") String patientId,
            @Param("testCode") String testCode,
            @Param("antibioticCode") String antibioticCode);



}
