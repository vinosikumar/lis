package com.acknowledge.repository;

import com.acknowledge.model.MpPatientMast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MpPatientMastRepository extends JpaRepository<MpPatientMast, String> {
    @Query(value = """
        SELECT
            DECODE(:languageId,'en',short_name,SHORT_NAME_LOC_LANG),
            SEX,
            DATE_OF_BIRTH,
            NVL(actual_dob_yn, 'N')
        FROM MP_PATIENT_MAST
        WHERE PATIENT_ID = :patientId
    """, nativeQuery = true)
    List<Object[]> fetchInOutPatientDetails(@Param("patientId") String patientId, @Param("languageId") String languageId);
}
