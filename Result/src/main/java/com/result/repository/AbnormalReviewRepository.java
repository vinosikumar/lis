package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlAbnormalReview;
import com.result.model.compositekeys.RlAbnormalReviewId;

@Repository
public interface AbnormalReviewRepository extends JpaRepository<RlAbnormalReview, RlAbnormalReviewId> {
    /**
     * Check if a specimen exists in abnormal review for a given facility
     * 
     * @param specimenNo the specimen number to check
     * @param facilityId the facility ID
     * @return "Y" if the specimen exists in abnormal review, null otherwise
     */
	@Query(value = """
               SELECT CASE WHEN EXISTS (
                SELECT 1
                FROM RL_ABNORMAL_REVIEW
                WHERE SPECIMEN_NO = :specimenNo
                AND OPERATING_FACILITY_ID = :facilityId
            ) THEN 1 ELSE 0 END
            FROM DUAL
                     """, nativeQuery = true)
    Integer existsBySpecimenNoAndFacilityId(@Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId);
}
