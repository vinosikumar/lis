package com.patient.repository;

import com.patient.model.IpNursingUnitLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IpNursingUnitLangRepository extends JpaRepository<IpNursingUnitLang, String> {




    @Query(value = "SELECT referral_code, long_desc  " +
            "FROM   rl_referral_lang_vw  " +
            "WHERE  NVL(status, '*') != 'S'  " +
            "AND    language_id = :languageId " +
            "AND    :sourceType = 'E'  " +
            "AND    :episodeType = 'R' " +
            "AND    (entity_id IS NULL OR NVL(APPLICABLE_TO_REF_EXT_BOTH, 'B') IN ('E', 'B')) " +
            "UNION " +
            "SELECT referral_code, long_desc  " +
            "FROM   rl_referral_lang_vw  " +
            "WHERE  NVL(status, '*') != 'S'  " +
            "AND    language_id = :languageId " +
            "AND    :sourceType = 'E'  " +
            "AND    :episodeType = 'H' " +
            "AND    entity_id = :facilityId " +
            "AND    NVL(APPLICABLE_TO_REF_EXT_BOTH, 'B') IN ('R', 'B') " +
            "UNION  " +
            "SELECT nursing_unit_code, long_desc  " +
            "FROM   ip_nursing_unit_lang_vw  " +
            "WHERE  FACILITY_ID = NVL(:facilityId, :facilityId) " +
            "AND    eff_status IS NULL " +
            "AND    language_id = :languageId " +
            "AND    :sourceType = 'W'  " +
            "UNION  " +
            "SELECT clinic_code, long_desc  " +
            "FROM   op_clinic_lang_vw  " +
            "WHERE  FACILITY_ID = NVL(:facilityId, :facilityId) " +
            "AND    NVL(eff_status, '*') != 'S'  " +
            "AND    language_id = :languageId " +
            "AND    :sourceType = 'C'  " +
            "ORDER BY long_desc",
            nativeQuery = true)
    List<Object[]> getSourceCodeAndDescription(@Param("episodeType") String episodeType,
                                               @Param("facilityId") String facilityId,
                                               @Param("languageId") String languageId,
                                               @Param("sourceType") String sourceType);


  @Query(value = "SELECT LONG_DESC " +
          "        FROM IP_NURSING_UNIT_LANG_VW  " +
          "       WHERE FACILITY_ID = :facilityId" +
          "           AND NURSING_UNIT_CODE   = :sourceCode" +
          "           and LANGUAGE_ID= :languageId", nativeQuery = true)
 String getSourceDescription (@Param("facilityId") String facilityId,
                              @Param("sourceCode") String sourceCode,
                              @Param("languageId") String languageId);

    @Query(value = "SELECT LONG_DESC " +
            "         FROM IP_NURSING_UNIT_LANG_VW " +
            "        WHERE FACILITY_ID = NVL(:facilityId, 'QF') " +
            "        AND nursing_unit_code = :sourceCode AND LANGUAGE_ID= :languageId", nativeQuery = true)

    String getSourceDescriptionForAckAndVerify(@Param("facilityId") String facilityId,
                                               @Param("sourceCode") String sourceCode,
                                               @Param("languageId") String languageId);

    @Query(value = """
        SELECT SOURCE_TYPE
        FROM OR_ORDER_HIS_VW
        WHERE PATIENT_ID = :patientId
        AND EPISODE_ID = :episodeId
        AND SOURCE_CODE = :sourceCode
        FETCH FIRST 1 ROWS ONLY
        """, nativeQuery = true)
    String getSourceType (@Param("patientId") String patientId,
                          @Param("episodeId") Long episodeId,
                          @Param("sourceCode") String sourceCode);
}
