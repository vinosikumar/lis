package com.patient.repository;

import com.patient.model.IpEpisode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IpEpisodeRepository  extends JpaRepository<IpEpisode, String> {

    @Query(value = "SELECT *" +
            "FROM IP_EPISODE " +
            "WHERE FACILITY_ID = COALESCE(:facilityId, :defaultFacilityId) " +
            "AND PATIENT_ID = :patientId " +
            "AND EPISODE_ID = :episodeId", nativeQuery = true)
    Optional<IpEpisode> findIpDetails(@Param("facilityId") String  facilityId,
                                      @Param("defaultFacilityId") String defaultFacilityId,
                                      @Param("patientId") String patientId,
                                      @Param("episodeId") Long episodeId);
    @Query(value = "SELECT PHYSICIAN_ID " +
            "FROM OP_VISIT " +
            "WHERE FACILITY_ID = COALESCE(:facilityId, :defaultFacilityId) " +
            "AND PATIENT_ID = :patientId " +
            "AND EPISODE_ID = :episodeId " +
            "AND VISIT_ID = :visitId", nativeQuery = true)
    String findOpPhysician(@Param("facilityId") String facilityId,
                           @Param("defaultFacilityId") String defaultFacilityId,
                           @Param("patientId") String patientId,
                           @Param("episodeId") Long episodeId,
                           @Param("visitId") Long visitId);
}
