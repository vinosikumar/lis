package com.patient.repository;


import com.patient.model.MpPatientMast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MpPatientMastRepository extends JpaRepository<MpPatientMast, String> {

    @Query(value = "SELECT DECODE(:languageId, 'en', short_name, SHORT_NAME_LOC_LANG) " +
            "FROM MP_PATIENT_MAST " +
            "WHERE patient_id = :patientId",
            nativeQuery = true)
    String findPatientName(@Param("languageId") String languageId,
                           @Param("patientId") String patientId);
}

