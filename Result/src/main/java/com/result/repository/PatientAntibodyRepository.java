package com.result.repository;

import com.result.model.BtPatientAntibody;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientAntibodyRepository extends JpaRepository<BtPatientAntibody, String> {

    @Query(value = "SELECT COUNT(*) FROM BT_PATIENT_ANTIBODY  WHERE PATIENT_ID = :patientId", nativeQuery = true)
    int countAntibodiesByPatientId(@Param("patientId") String patientId);
}