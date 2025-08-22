package com.first_review.repository;

import com.emlis.common.model.SampleDetails;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SampleDetailsRepository extends JpaRepository<SampleDetails, Long> {

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM SampleDetails s " +
            "WHERE s.specimenNo = :specimenNo " +
            "AND s.operatingFacilityId = :operatingFacilityId " +
            "AND COALESCE(s.sampleIndicator, 'NA') <> 'NA'")
    boolean existsValidSample(@Param("specimenNo") Long specimenNo,
                              @Param("operatingFacilityId") String operatingFacilityId);
}
