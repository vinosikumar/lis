package com.result.repository;

import com.result.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<RlResultOrganism, Long> {

    @Query(value = "SELECT organism_code, antibiotic_group_code FROM RL_RESULT_ORGANISM WHERE patient_id = ?1 AND specimen_no = ?2 AND operating_facility_id = ?3 AND test_code = ?4", nativeQuery = true)
    List<Object[]> findOrganisms(String patientId, String specimenNo, String facilityId, String testCode);

    @Query(value = "SELECT organism_code, antibiotic_group_code, antibiotic_code, sensitivity_ind FROM RL_RESULT_ORGANISM_DTL WHERE patient_id = ?1 AND specimen_no = ?2 AND operating_facility_id = ?3 AND test_code = ?4 ORDER BY organism_code", nativeQuery = true)
    List<Object[]> findOrganismDetails(String patientId, String specimenNo, String facilityId, String testCode);

}

