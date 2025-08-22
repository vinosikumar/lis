package com.acknowledge.repository;

import com.acknowledge.dto.SectionControlDTO;
import com.acknowledge.model.RlSectionCtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * The interface Rl section ctl repository.
 */
@Repository
public interface RlSectionCtlRepository extends JpaRepository<RlSectionCtl, String> {

  /**
   * Find section control data section control dto.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @return the section control dto
   */
  @Query("SELECT NEW com.acknowledge.dto.SectionControlDTO(" +
      "s.maxNoOfRequests, s.currRequestCount, " +
      "COALESCE(s.allowDuplicateTestsInRegn, 'N'), " +
      "COALESCE(s.categoryUsedYn, 'N'), " +
      "COALESCE(s.autoGenCategoryYn, 'N'), " +
      "COALESCE(s.labelGenDirectRegnYn, 'N')) " +
      "FROM RlSectionCtl s " +
      "WHERE s.operatingFacilityId = :facilityId " +
      "AND s.sectionCode = :sectionCode")
  SectionControlDTO findSectionControlData(@Param("facilityId") String facilityId,
                                           @Param("sectionCode") String sectionCode);

  /**
   * Allow duplicate tests string.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @return the string
   */
  @Query(value = "SELECT    NVL(ALLOW_DUPLICATE_TESTS_IN_REGN,'N') " +
          "       FROM RL_SECTION_CTL  WHERE OPERATING_FACILITY_ID = :facilityId " +
          "          AND SECTION_CODE = :sectionCode", nativeQuery = true)
  String allowDuplicateTests(@Param("facilityId") String facilityId,
                            @Param("sectionCode") String sectionCode);

  /**
   * Update request count.
   *
   * @param facilityId   the facility id
   * @param sectionCode  the section code
   * @param requestCount the request count
   */
  @Modifying
  @Transactional
  @Query(value = """
        UPDATE RL_SECTION_CTL
        SET CURR_REQUEST_COUNT = :requestCount
        WHERE SECTION_CODE = :sectionCode
          AND OPERATING_FACILITY_ID = :facilityId
    """, nativeQuery = true)
  void updateRequestCount(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode, @Param("requestCount") Long requestCount);

  @Query(value = "SELECT " +
          "MAX_NO_OF_REQUESTS AS maxRequests, " +
          "CURR_REQUEST_COUNT AS currRequests, " +
          "NVL(ALLOW_DUPLICATE_TESTS_IN_REGN, 'N') AS allowDuplicateTestsInRegn, " +
          "NVL(CATEGORY_USED_YN, 'N') AS categoryUsedYn, " +
          "NVL(AUTO_GEN_CATEGORY_YN, 'N') AS autoGenCategoryYn, " +
          "NVL(LABEL_GEN_DIRECT_REGN_YN, 'N') AS labelGenDirectRegnYn " +
          "FROM RL_SECTION_CTL " +
          "WHERE OPERATING_FACILITY_ID = :facilityId " +
          "AND SECTION_CODE = :sectionCode",
          nativeQuery = true)
  Map<String, Object> findSectionControlSettings(@Param("facilityId") String facilityId,
                                                 @Param("sectionCode") String sectionCode);

  @Query(value = "SELECT NVL(SPECNO_UNIQUE_IN_ENTPR_YN,'N') " +
          "    FROM RL_PARAM ", nativeQuery = true)
  String getUniqueSpecicmen();

  @Query("SELECT r.verifyRequestYn FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
  String findVerifyRequestYnByFacilityIdAndSectionCode(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);



  @Query(value = "SELECT COALESCE(AUTO_GEN_CATEGORY_YN, 'N') FROM RL_SECTION_CTL " +
          "WHERE OPERATING_FACILITY_ID = :operatingFacilityId " +
          "AND SECTION_CODE = :sectionCode", nativeQuery = true)
  String findAllowDuplicateTests(@Param("operatingFacilityId") String operatingFacilityId,
                                 @Param("sectionCode") String sectionCode);

  @Query(value = "SELECT CAST(:categoryNumber AS NUMBER) FROM DUAL", nativeQuery = true)
  Long convertToNumber(@Param("categoryNumber") String categoryNumber);

  @Query("SELECT COALESCE(r.categoryUsedYn, 'N') FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
  String findCategoryUsedYn(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

  @Query("SELECT COALESCE(r.autoGenCategoryYn, 'N') FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
  String findAutoGenCategoryYn(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);
}