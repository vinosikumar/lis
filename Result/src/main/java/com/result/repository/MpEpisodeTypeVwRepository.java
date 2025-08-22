package com.result.repository;

import com.result.dto.EpisodeDto;
import com.result.model.MpEpisodeTypeVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Map;

public interface MpEpisodeTypeVwRepository extends JpaRepository<MpEpisodeTypeVw, Long> {

    @Query("SELECT new com.result.dto.EpisodeDto(e.episodeType, e.blEpisodeType, 'Y') FROM MpEpisodeTypeVw e WHERE e.patientClass = :patientClass")
    EpisodeDto findEpisodeDetailsByPatientClass(@Param("patientClass") String patientClass);
}
