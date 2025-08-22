package com.result.repository;


import com.result.model.AnalyzerRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnalyzerRequestRepository extends JpaRepository<AnalyzerRequest, Long> {

    @Query("SELECT r.specimenNo FROM AnalyzerRequest r " +
            "WHERE r.operatingFacilityId = :facilityId " +
            "AND r.specimenNo = :specimenNo " +
            "AND r.instrumentCode IS NULL")
    List<String> findSpecimenNo(@Param("facilityId") String facilityId,
                                @Param("specimenNo") String specimenNo);

}