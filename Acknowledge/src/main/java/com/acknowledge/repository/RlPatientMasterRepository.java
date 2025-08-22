package com.acknowledge.repository;

import com.acknowledge.model.RlPatientMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RlPatientMasterRepository  extends JpaRepository<RlPatientMaster, String> {

    @Query(value = """
        SELECT DECODE(:languageId,'en',short_name,SHORT_NAME_LOC_LANG),
               ACTUAL_PATIENT_ID,
               SEX ,
               NVL(ACTUAL_DOB_YN, 'N'),
               DATE_OF_BIRTH
        FROM RL_PATIENT_MAST
        WHERE PATIENT_ID = :patientId
        """, nativeQuery = true)
    List<Object[]> fetchReferralPatientDetails(@Param("patientId") String patientId,
                                               @Param("languageId") String languageId);

}
