package com.order.repository;

import com.order.model.MpEpisodeTypeVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Map;

@Repository
public interface MpEpisodeTypeVwRepository extends JpaRepository<MpEpisodeTypeVw, Long> {
    @Query("SELECT episodeType " +
            "FROM MpEpisodeTypeVw e " +
            "WHERE e.patientClass = :patientClass")
    String findEpisodeTypeByPatientClass(@Param("patientClass") String patientClass);

    @Query("SELECT new map(e.episodeType as episodeType, e.blEpisodeType as blEpisodeType, 'Y' as foundYn) " +
            "FROM MpEpisodeTypeVw e " +
            "WHERE e.patientClass = :patientClass")
    Map<String, Object> findEpisodeDetailsByPatientClass(@Param("patientClass") String patientClass);

    @Query(value = "SELECT bl_episode_type " +
            "     FROM MP_EPISODE_TYPE_VW " +
            "     WHERE patient_class = :patientClass ", nativeQuery = true)
    String getBlEpisodeType(@Param("patientClass") String patientClass);
}
