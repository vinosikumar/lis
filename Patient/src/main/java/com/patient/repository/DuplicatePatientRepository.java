package com.patient.repository;

import com.patient.model.DuplicatePatient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for performing CRUD operations on the DR_DUP_PATIENT_MAST table.
 */
@Repository
public interface DuplicatePatientRepository extends JpaRepository<DuplicatePatient, String> {

    Optional<DuplicatePatient> findByDuplicatePatientId(String patientId);

  @Query(value = "   SELECT CORRECT_PATIENT_ID " +
          "                    FROM DR_DUP_PATIENT_MAST " +
          "                    WHERE DUPLICATE_PATIENT_ID = :patientId", nativeQuery = true)
  String getCorrectPatientId(@Param("patientId") String patientId);

}
