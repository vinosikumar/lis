package com.result.repository;

import com.result.model.RLSampleDetails;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RlSampleDetailsRepository extends JpaRepository<RLSampleDetails,Long> {

    @Query("""
    SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
    FROM RLSampleDetails s
    WHERE s.specimenNo = :specimenNo
      AND s.operatingFacilityId = :operatingFacilityId
      AND COALESCE(s.sampleIndicator, 'NA') <> 'NA'
""")
    boolean existsValidSample(@Param("specimenNo") Long specimenNo,
                              @Param("operatingFacilityId") String operatingFacilityId);
}
