package com.result.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.RLNormalReview;
import com.result.model.compositekeys.RLNormalReviewPK;

public interface RLNormalReviewRepository extends JpaRepository<RLNormalReview, RLNormalReviewPK> {
    
    @Query(value = """
            SELECT CASE WHEN EXISTS (SELECT 1
            FROM RL_NORMAL_REVIEW
            WHERE SPECIMEN_NO = :specimenNo
            AND OPERATING_FACILITY_ID = :facilityId) THEN 1 ELSE 0 END
            FROM DUAL
            """, nativeQuery = true)
    Integer existsBySpecimenNoAndFacilityId(@Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId);

    @Modifying
    @Transactional
    @Query("DELETE FROM RLNormalReview r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId AND r.patientId = :patientId")
    int deleteBySpecimenNoAndFacilityIdAndPatientId(
            @Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId,
            @Param("patientId") String patientId);
}
