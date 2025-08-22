package com.patient.repository;

import com.patient.model.OpClinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OPClinicRepository extends JpaRepository<OpClinic, String> {

    @Query("SELECT 'Y' FROM OpClinic c WHERE c.facilityId = COALESCE(:orderedFacilityId, :parameterFacilityId) AND c.clinicCode = :sourceCode")
    String findPhysRequired(@Param("orderedFacilityId") String orderedFacilityId,
                            @Param("parameterFacilityId") String parameterFacilityId,
                            @Param("sourceCode") String sourceCode);
}
