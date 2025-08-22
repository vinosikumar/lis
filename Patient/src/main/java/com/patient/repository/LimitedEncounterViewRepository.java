package com.patient.repository;

import com.patient.model.LimitedEncounterView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface LimitedEncounterViewRepository extends JpaRepository<LimitedEncounterView, Long> {

    @Query("SELECT l FROM LimitedEncounterView l WHERE l.facilityId = :facilityId AND l.patientId = :patientId")
    Page<LimitedEncounterView> findByFacilityIdAndPatientId(@Param("facilityId") String facilityId,
                                                            @Param("patientId") String patientId,
                                                            Pageable pageable
    );

    @Query("SELECT e.encounterType FROM LimitedEncounterView e WHERE e.encounterId = :encounterId")
    String findEncounterTypeByEncounterId(@Param("encounterId") String encounterId);

}

