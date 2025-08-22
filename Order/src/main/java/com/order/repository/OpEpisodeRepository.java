package com.order.repository;

import com.order.model.OpEpisode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OpEpisodeRepository extends JpaRepository<OpEpisode, String> {

    /**
     * Find patient ID based on facility ID and episode ID.
     *
     * @param facilityId the facility ID
     * @param episodeId the episode ID
     * @return Optional of patient ID
     */
    @Query("""
           SELECT e.patientId FROM OpEpisode e 
           WHERE e.operatingFacilityId = :facilityId 
           AND e.episodeId = :episodeId
           """)
    String findPatientIdByFacilityAndEpisode(
            @Param("facilityId") String facilityId,
            @Param("episodeId") String episodeId);

    @Query("SELECT o.patientId, o.lastVisitId FROM OpEpisode o " +
            "WHERE o.operatingFacilityId = :facilityId " +
            "AND o.episodeId = :episodeId")
    Object[] findPatientIdAndLastVisitId(@Param("facilityId") String facilityId,
                                         @Param("episodeId") String episodeId);


}
