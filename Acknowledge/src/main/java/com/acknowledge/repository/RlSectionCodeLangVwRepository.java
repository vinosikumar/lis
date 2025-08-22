package com.acknowledge.repository;

import com.acknowledge.model.RlSectionCodeLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RlSectionCodeLangVwRepository extends JpaRepository<RlSectionCodeLangVw, String > {

    @Query("SELECT r.shortName FROM RlSectionCodeLangVw r " +
            "WHERE r.sectionCode = :sectionCode " +
            "AND COALESCE(r.status, '!') <> 'S' " +
            "AND r.languageId = :languageId")
    String findShortNameBySectionCodeAndLanguageId(@Param("sectionCode") String sectionCode,
                                                   @Param("languageId") String languageId);
    @Query(value = "  SELECT A.short_name " +
            "         FROM RL_SECTION_CODE_LANG_VW A, RL_USER_DEPT B " +
            "         WHERE B.OPERATING_FACILITY_ID = :facilityId " +
            "         AND B.user_id = :userId" +
            "         AND A.section_code = B.section_code " +
            "         AND B.section_code = :sectionCode " +
            "         AND A.section_code = :sectionCode AND LANGUAGE_ID= :languageId ", nativeQuery = true)
    String findShortNameForUserSection(@Param("facilityId") String facilityId,
                                       @Param("userId") String userId,
                                       @Param("sectionCode") String sectionCode,
                                       @Param("languageId") String languageId);

    @Query(value = "SELECT VERIFY_STATUS_YN " +
            "     FROM   RL_USER_DEPT " +
            "     WHERE OPERATING_FACILITY_ID = :facilityId" +
            "     AND USER_ID = :userId" +
            "     AND SECTION_CODE = :sectionCode ", nativeQuery = true)
    String getVerifyStatus(@Param("facilityId") String facilityId,
                           @Param("userId") String userId,
                           @Param("sectionCode") String sectionCode);

}
