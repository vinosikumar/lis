package com.patient.repository;
import com.patient.model.UserDeptSites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserDeptSiteRepository extends JpaRepository<UserDeptSites, String> {

    @Query(value = "SELECT b.long_desc,B.site_code " +
            "FROM   RL_USER_DEPT_SITES A,RL_SITES_lang_vw B " +
            "WHERE  A.OPERATING_FACILITY_ID = :facilityId " +
            "and b.language_id = :languageId " +
            " AND    A.USER_ID = :userId " +
            "AND    A.SECTION_CODE = :sectionCode " +
            "AND    A.OPERATING_FACILITY_ID = B.FACILITY_ID " +
            "AND    A.SITE_CODE    = B.SITE_CODE " +
            "AND    nvl(B.status,'!') <> 'S'", nativeQuery = true)
    List<Object[]> findSiteDescriptionsByFacilityAndUserSection(
            @Param("facilityId") String facilityId,
            @Param("languageId") String languageId,
            @Param("userId") String userId,
            @Param("sectionCode") String sectionCode);

    @Query(value = " SELECT NVL(PAT_CHART_YN,'N') " +
            "     FROM RL_USER_DEPT " +
            "    WHERE SECTION_CODE = :sectionCode " +
            "    AND OPERATING_FACILITY_ID = :facilityId" +
            "    AND USER_ID = :userId ", nativeQuery = true)
    String getPatientChartFlag(@Param("sectionCode") String sectionCode,
                               @Param("facilityId") String facilityId,
                               @Param("userId") String userId
                               );

}

