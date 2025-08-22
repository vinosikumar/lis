package com.registration.repository;

import com.registration.model.TissueDescType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface TissueDescTypeRepository extends JpaRepository<TissueDescType, Long> {

    @Query("SELECT t.snomedCode FROM TissueDescType t WHERE t.tissueDescCode = :tissueDescCode")
    String findSnomedCodeByTissueDescCode(@Param("tissueDescCode") String tissueDescCode);

    @Query(value = "  SELECT episode_type as episodeType, bl_episode_type as blEpisodeType ,'Y' as foundYn " +
            "    FROM MP_EPISODE_TYPE_VW " +
            "    WHERE patient_class = :patientClass ", nativeQuery = true)
    Map<String, Object> getEpisodeTypeFromClass(@Param("patientClass") String patientClass);


    @Query(value = "SELECT DECODE(EFF_STATUS,'E',NULL,'D','S','N') as vStat, DECODE(EFF_STATUS,'E',NULL,'D','S','N') as ndStatus " +
            "                            FROM   RL_REFER_IN_TEST_CODE  " +
            "                            WHERE  OPERATING_FACILITY_ID = :facilityId" +
            "                            AND    TEST_CODE = :testCode", nativeQuery = true)
    Map<String, Object> getStatusDetails(@Param("facilityId") String facilityId,
                                         @Param("testCode") String testCode);

    @Query(value = "SELECT DECODE(EFF_STATUS,'E',NULL,'D','S','N') as vStat, DECODE(EFF_STATUS,'E',NULL,'D','S','N') as ndStatus " +
            "                    FROM   RL_REFER_IN_TEST_CODE A, RL_TESTS_FOR_SITE B " +
            "                    WHERE  A.OPERATING_FACILITY_ID = :facilityId " +
            "                    AND    A.TEST_CODE = :testCode " +
            "                    AND A.test_code = B.test_code " +
            "                    AND A.operating_facility_id = B.facility_id " +
            "                    AND B.site_code = :performSiteCode ", nativeQuery = true)
    Map<String, Object> getStatusDetailsWhenPerformSiteCode(@Param("testCode") String testCode,
                                                            @Param("performSiteCode") String performSiteCode,
                                                            @Param("facilityId")String facilityId);


}
