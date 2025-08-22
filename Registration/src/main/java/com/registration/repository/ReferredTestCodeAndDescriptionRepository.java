package com.registration.repository;

import com.registration.dto.ReferredRequestDto;
import com.registration.model.RlReferredTestCode;
import com.registration.model.compositekeys.RlReferredTestCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

/**
 * The interface Referred test code and description repository.
 */
@Repository
public interface ReferredTestCodeAndDescriptionRepository extends JpaRepository<RlReferredTestCode, RlReferredTestCodeId> {

  /**
   * Find test codes list.
   *
   * @param operatingFacilityId the operating facility id
   * @param sectionCode         the section code
   * @param languageId          the language id
   * @param siteCode            the site code
   * @return the list
   */
  @Query(value = """
      SELECT A.TEST_CODE, B.LONG_DESC, DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS TEST_TYPE
      FROM RL_REFER_IN_TEST_CODE A
      JOIN RL_TEST_CODE_LANG_VW B ON B.TEST_CODE = A.TEST_CODE
      JOIN RL_TESTS_FOR_SITE C ON A.TEST_CODE = C.TEST_CODE AND A.OPERATING_FACILITY_ID = C.FACILITY_ID
      WHERE A.OPERATING_FACILITY_ID = :operatingFacilityId
        AND C.SITE_CODE = :siteCode
        AND B.SECTION_CODE = :sectionCode
        AND B.LANGUAGE_ID = :languageId
        AND NVL(B.STATUS, '!') <> 'S'
        AND NVL(A.EFF_STATUS, 'D') <> 'D'
      UNION
      SELECT A.TEST_CODE, B.LONG_DESC, DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS TEST_TYPE
      FROM RL_REFERRED_TEST_CODE A
      JOIN RL_TEST_CODE_LANG_VW B ON B.TEST_CODE = A.TEST_CODE
      WHERE A.OPERATING_FACILITY_ID = :operatingFacilityId
        AND B.SECTION_CODE = :sectionCode
        AND NVL(B.STATUS, '!') <> 'S'
        AND B.LANGUAGE_ID = :languageId
      UNION
      SELECT A.TEST_CODE, A.LONG_DESC, DECODE(A.GROUP_TEST_YN, 'Y', 'G', 'I') AS TEST_TYPE
      FROM RL_TEST_CODE_LANG_VW A
      WHERE A.SECTION_CODE = :sectionCode
        AND A.LANGUAGE_ID = :languageId
        AND NVL(A.SYSTEM_DEFINED_YN, 'N') = 'Y'
        AND NVL(A.STATUS, '!') <> 'S'
      ORDER BY 2
      """, nativeQuery = true)
  List<Map<String, Object>> findTestCodes(
      @Param("operatingFacilityId") String operatingFacilityId,
      @Param("sectionCode") String sectionCode,
      @Param("languageId") String languageId,
      @Param("siteCode") String siteCode

  );

  @Query(value = " SELECT 'Y' as L_REFD_TEST_YN " +
          "       FROM DUAL" +
          "      WHERE 0 < ( SELECT NVL(COUNT(*),0) " +
          "                FROM RL_REFERRED_TEST_CODE" +
          "               WHERE OPERATING_FACILITY_ID = :facilityId" +
          "               AND TEST_CODE = :testCode)", nativeQuery = true)
  String getReferredTest(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

  @Query("SELECT 'E' " +
      "FROM RlReferredTestCode a " +
      "WHERE a.id.operatingFacilityId = :facilityId " +
      "AND a.id.testCode = :testCode")
  String getVStat(@Param("facilityId") String facilityId,
      @Param("testCode") String testCode);

  @Query("SELECT 'Y' FROM RlReferredTestCode r " +
          "WHERE r.id.operatingFacilityId = :facilityId AND r.id.testCode = :testCode")
  List<String> getReferredTestYnDirect(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

  @Query("SELECT new com.registration.dto.ReferredRequestDto(r.id.referredLabCode, r.units, r.leadTime) " +
          "FROM RlReferredTestCode r " +
          "WHERE r.id.operatingFacilityId = :facilityId " +
          "AND r.id.testCode = :testCode")
  ReferredRequestDto fetchReferredTestDetails(@Param("facilityId") String facilityId, @Param("testCode") String testCode);


}