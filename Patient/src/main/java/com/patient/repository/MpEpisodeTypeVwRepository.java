package com.patient.repository;

//import com.patient.dto.MpEpisodeTypeVwDto;

import com.patient.model.MpEpisodeTypeVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for the MP_EPISODE_TYPE_VW entity.
 */
@Repository
public interface MpEpisodeTypeVwRepository extends JpaRepository<MpEpisodeTypeVw, Long> {
    @Query("SELECT episodeType " +
        "FROM MpEpisodeTypeVw e " +
        "WHERE e.patientClass = :patientClass")
    String findEpisodeTypeByPatientClass(@Param("patientClass") String patientClass);

}

