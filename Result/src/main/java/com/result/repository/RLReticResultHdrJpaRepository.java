package com.result.repository;

import com.result.model.RLReticResultHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RLReticResultHdrJpaRepository extends JpaRepository<RLReticResultHdr, Long> {

    @Query(value = "SELECT 'T' FROM RL_RETIC_REF_HDR WHERE RETIC_TEST_CODE = :testCode", nativeQuery = true)
    Optional<String> findReticRequest(@Param("testCode") String testCode);

    @Query(value = "SELECT 'Y' FROM RL_RETIC_RESULT_HDR WHERE PATIENT_ID = :patientId AND SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    Optional<String> findReticRequestFound(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);
}
