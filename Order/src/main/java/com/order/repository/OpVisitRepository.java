package com.order.repository;

import com.order.dto.OpVisitDetailsDTO;
import com.order.model.OpVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OpVisitRepository extends JpaRepository<OpVisit, Long> {

    @Query("""
            SELECT new com.order.dto.OpVisitDetailsDTO(
                   v.physicianId, v.clinicCode, v.encounterId, v.patientClass, 
                   v.visitRegnDateTime, COALESCE(v.aeVisitYn, 'N')) 
            FROM OpVisit v
            WHERE v.facilityId = :facilityId
            AND v.patientId = :patientId 
            AND v.episodeId = :episodeId 
            AND v.visitId = :visitId
            """)
    Optional<OpVisitDetailsDTO> findVisitDetails(
            @Param("facilityId") String facilityId,
            @Param("patientId") String patientId,
            @Param("episodeId") String episodeId,
            @Param("visitId") String visitId);

    @Query(value = "SELECT MAX_PERIOD_AHEAD_REGN_OP FROM RL_PARAM_FOR_FACILITY WHERE OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    int findMaxPeriodAheadRegnOp(@Param("facilityId") String facilityId);

    @Query(value = "SELECT MAX_PERIOD_AHEAD_REGN_AE FROM RL_PARAM_FOR_FACILITY WHERE OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
    int findMaxPeriodAheadRegnAe(@Param("facilityId") String facilityId);
}
