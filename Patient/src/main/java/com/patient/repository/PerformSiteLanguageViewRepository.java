package com.patient.repository;

import com.patient.model.PerformSiteLanguageView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PerformSiteLanguageViewRepository extends JpaRepository<PerformSiteLanguageView, String> {

    @Query("SELECT s.longDescription, s.siteCode " +
            "FROM PerformSiteLanguageView s " +
            "WHERE s.facilityId = :facilityId " +
            "AND s.languageId = :languageId " +
            "AND COALESCE(s.status, '!') <> 'S' " +
            "ORDER BY s.longDescription")
    List<Object[]> findPerformSiteDescriptionsandCode(
            @Param("facilityId") String facilityId,
            @Param("languageId") String languageId);

    @Query(value = "SELECT long_desc, NVL(status,'!') " +
            "            FROM RL_SITES_LANG_VW " +
            "            WHERE FACILITY_ID = :facilityId " +
            "            AND SITE_CODE = :performSiteCode AND LANGUAGE_ID= :languageId", nativeQuery = true)
    Object[] getPerformSiteDescriptionForAckAndVerify(String facilityId, String performSiteCode, String languageId);


    @Query(value = " SELECT b.long_desc,nvl(status,'!') " +
            "           FROM   RL_USER_DEPT_SITES A,RL_SITES_lang_vw B " +
            "           WHERE  A.OPERATING_FACILITY_ID = :facilityId " +
            "           AND language_id= :languageId " +
            "           AND    A.USER_ID = :userId " +
            "           AND    A.SECTION_CODE = :sectionCode " +
            "           AND    A.SITE_CODE    = :siteCode " +
            "           AND    A.OPERATING_FACILITY_ID = B.FACILITY_ID " +
            "           AND    A.SITE_CODE    = B.SITE_CODE ", nativeQuery = true)
    Object[] getPerformSiteDescriptionForASAndSS(@Param("facilityId") String facilityId,
                                                 @Param("languageId") String languageId,
                                                 @Param("userId") String userId,
                                                 @Param("sectionCode") String sectionCode,
                                                 @Param("siteCode") String siteCode);

}

