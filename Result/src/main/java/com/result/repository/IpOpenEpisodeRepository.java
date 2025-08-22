package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.IpOpenEpisode;

public interface IpOpenEpisodeRepository extends JpaRepository<IpOpenEpisode, String> {

	String findOpenEpisodeIdByFacilityIdAndPatientId(String facilityId, String patientId);

	@Query("SELECT e.openEpisodeId FROM IpOpenEpisode e WHERE e.facilityId = :facilityId AND e.patientId = :patientId")
	String findOpenEpisodeId(@Param("facilityId") String facilityId, @Param("patientId") String patientId);
}
