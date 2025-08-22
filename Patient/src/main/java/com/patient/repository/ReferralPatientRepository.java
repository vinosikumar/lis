package com.patient.repository;


import com.patient.model.ReferralPatientMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ReferralPatientRepository extends JpaRepository<ReferralPatientMaster, String> {

    @Query(value = """
            SELECT
                DECODE(:language, 'en', short_name, NVL(short_name_loc_lang, short_name)) AS short_name,
                SEX,
                DATE_OF_BIRTH,
                'R' AS ref,
                REF_SOURCE_CODE,
                ACTUAL_PATIENT_ID,
                NVL(actual_dob_yn, 'N') AS actual_dob_yn,
                NATIONALITY_CODE,
                NVL(STATUS, '!') AS status
            FROM RL_PATIENT_MAST
            WHERE PATIENT_ID = :patientId
        """, nativeQuery = true)
    List<Map<String, Object>> getReferralPatientDetails(@Param("patientId") String patientId, @Param("language") String language);

    @Query(value = "SELECT DECODE(:languageId, 'en', short_name, SHORT_NAME_LOC_LANG) " +
            "FROM RL_PATIENT_MAST " +
            "WHERE patient_id = :patientId",
            nativeQuery = true)
    String findPatientNameForEpisodeType(@Param("languageId") String languageId,
                                         @Param("patientId") String patientId);

    @Query(value = "  select DECODE(:languageId,'en',short_name,SHORT_NAME_LOC_LANG), " +
            "    ACTUAL_PATIENT_ID,SEX,DATE_OF_BIRTH,NATIONALITY_CODE,LOCATION,REF_SOURCE_CODE,RACE_CODE, REGN_DATE " +
            "      FROM RL_PATIENT_MAST " +
            "     WHERE PATIENT_ID = :patientId ",
            nativeQuery = true)
    List<Object[]> getReferralPatientDetailsForAckAndVerify(@Param("patientId") String patientId,
                                                            @Param("languageId") String languageId);

    @Query(value = "SELECT DATE_OF_BIRTH as dob, SEX as sex FROM RL_PATIENT_MAST mpm WHERE PATIENT_ID =  :patientId ", nativeQuery = true)
    Optional<Map<String, Object>> findReferralByPatientId(@Param("patientId") String patientId);

    @Query(value = "SELECT DATE_OF_BIRTH from RL_PATIENT_MAST where PATIENT_ID = :patientId", nativeQuery = true)
    Optional<String> getDateOfBirth(@Param("patientId") String patientId);

}