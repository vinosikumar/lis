package com.order.repository;


import com.order.model.IpEpisode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for the Episode entity.
 */
@Repository
public interface EpisodeRepository extends JpaRepository<IpEpisode, String> {

    /**
     * Find episode details based on facility ID and episode ID.
     *
     * @param facilityId the facility ID
     * @param episodeId the episode ID
     * @return the list of episode details
     */
    @Query("""
            SELECT e FROM IpEpisode e
            WHERE e.id.facilityId = :facilityId AND e.episodeId = :episodeId
            """)
    Optional<IpEpisode> findEpisodeDetails(@Param("facilityId") String facilityId, @Param("episodeId") Long episodeId);

    @Query(value = "SELECT ADDED_AT_WS_NO, MODIFIED_AT_WS_NO FROM PR_BARCODE_SCAN_DETAILS " +
            "WHERE OPERATING_FACILITY_ID = :facilityId AND SPECIMEN_NO = :specimenNo",
            nativeQuery = true)
    List<Object[]> findAddedAndModifiedAtWsNo(@Param("facilityId") String facilityId,
                                              @Param("specimenNo") Long specimenNo);


    @Query("""
       SELECT e.patientId FROM IpEpisode e
       WHERE e.id.facilityId = :facilityId
       AND e.episodeId = :episodeId
       """)
    String findPatientIdByFacilityAndEpisode(
            @Param("facilityId") String facilityId,
            @Param("episodeId") String episodeId);

}
