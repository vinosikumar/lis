package com.patient.repository;

import com.patient.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for performing CRUD operations on {@link Patient} entities.
 * This interface extends {@link JpaRepository}, which provides built-in methods
 * for common database operations such as save, findById, findAll, delete, etc.
 *
 * @see JpaRepository
 * @see Patient
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, String> {

    Optional<Patient> findByPatientId(String patientId);

    @Query(value = "SELECT * FROM MP_PATIENT_MAST WHERE PATIENT_ID = :patientId", nativeQuery = true)
    List<Patient> fetchPatientsByPatientId(@Param("patientId") String patientId);

    @Query(value = "SELECT p.pat_no_ctrl FROM mp_pat_ser_grp p WHERE p.pat_ser_grp_code = :patSerGrpCode", nativeQuery = true)
    Optional<String> findPatNoCtrlByPatSerGrpCode(@Param("patSerGrpCode") String patSerGrpCode);

    @Query(value = "SELECT s.site_id FROM sm_site_param s", nativeQuery = true)
    Optional<String> findSiteId();



  @Query(value = " select DECODE(:languageId,'en',short_name,SHORT_NAME_LOC_LANG)   " +
          "               FROM MP_PATIENT_MAST" +
          "           WHERE PATIENT_ID = :patientId", nativeQuery = true)
  String getPatientName(@Param("languageId") String languageId,
                        @Param("patientId") String patientId);

}

