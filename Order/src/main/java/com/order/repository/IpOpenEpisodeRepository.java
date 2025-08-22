package com.order.repository;

import com.order.model.IpOpenEpisode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IpOpenEpisodeRepository extends JpaRepository<IpOpenEpisode, String> {

    String findByFacilityIdAndPatientId(String facilityId, String patientId);
}
