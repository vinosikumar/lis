package com.acknowledge.repository;

import com.acknowledge.model.SectionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;


@Repository
public interface SectionDetailRepository extends JpaRepository<SectionDetail, String> {

  /**
   * Lock category record string.
   *
   * @param facilityId   the facility id
   * @param categoryCode the category code
   * @param sectionCode  the section code
   * @return the string
   */
  @Query(value = "SELECT 'x' FROM RL_CATEGORY_CODE " +
          "WHERE OPERATING_FACILITY_ID = :facilityId " +
          "AND category_code = :categoryCode " +
          "AND section_code = :sectionCode " +
          "FOR UPDATE OF next_category_number NOWAIT",
          nativeQuery = true)
  String lockCategoryRecord(@Param("facilityId") String facilityId,
                            @Param("categoryCode") String categoryCode,
                            @Param("sectionCode") String sectionCode);

  /**
   * Update next category number.
   *
   * @param nextCategoryNo the next category no
   * @param facilityId     the facility id
   * @param categoryCode   the category code
   * @param sectionCode    the section code
   */
  @Modifying
  @Transactional
  @Query(value = "UPDATE RL_CATEGORY_CODE " +
          "SET next_category_number = :nextCategoryNo, " +
          "MODIFIED_AT_WS_NO = :wsNo, " +
          "MODIFIED_BY_ID = :user, " +
          "MODIFIED_DATE = SYSDATE " +
          "WHERE OPERATING_FACILITY_ID = :facilityId " +
          "AND category_code = :categoryCode " +
          "AND SECTION_CODE = :sectionCode",
          nativeQuery = true)
  void updateNextCategoryNumber(@Param("nextCategoryNo") Long nextCategoryNo,
                                @Param("facilityId") String facilityId,
                                @Param("categoryCode") String categoryCode,
                                @Param("sectionCode") String sectionCode,
                                @Param("wsNo") String wsNo,
                                @Param("user") String user);

  /**
   * Get category details object [ ].
   *
   * @param facilityId   the facility id
   * @param languageId   the language id
   * @param categoryCode the category code
   * @param sectionCode  the section code
   * @return the object [ ]
   */
  @Query(value = "SELECT CAST(NVL(next_category_number, 1) AS NUMBER(38,0)) as next_category_number ,NVL(def_category_number, 1) as def_category_number, reset_num_interval " +
          "FROM rl_category_code_lang_vw " +
          "WHERE operating_facility_id = :facilityId " +
          "AND language_id = :languageId " +
          "AND category_code = :categoryCode " +
          "AND section_code = :sectionCode " +
          "FOR UPDATE", nativeQuery = true)
  Object[] getCategoryDetails(
          @Param("facilityId") String facilityId,
          @Param("languageId") String languageId,
          @Param("categoryCode") String categoryCode,
          @Param("sectionCode") String sectionCode
  );

  @Query(value = "SELECT short_desc, NVL (status, '!'), NVL (print_spec_label_yn, 'N'), " +
          "          reset_num_interval " +
          "     FROM rl_category_code_lang_vw " +
          "    WHERE operating_facility_id = :facilityId " +
          "      AND language_id = :languageId  " +
          "      AND category_code = :categoryCode " +
          "      AND section_code = :sectionCode ", nativeQuery = true)
  Object[] getCategoryDetailsForCategoryYear(@Param("categoryCode") String categoryCode,
                              @Param("sectionCode") String sectionCode,
                              @Param("languageId") String languageId,
                              @Param("facilityId") String facilityId);

  /**
   * Gets category count.
   *
   * @param categoryCode  the category code
   * @param resetInterval the reset interval
   * @return the category count
   */
  @Query(value = "SELECT COUNT(*) " +
          "FROM rl_request_header a, rl_category_code_lang_vw b " +
          "WHERE a.category_code = :categoryCode " +
          "AND a.category_year = CASE b.reset_num_interval " +
          "WHEN 'DD' THEN TO_CHAR(SYSDATE, 'MMYY') " +
          "WHEN 'MM' THEN TO_CHAR(SYSDATE, 'MMYY') " +
          "WHEN 'YY' THEN TO_CHAR(SYSDATE, 'YY') END " +
          "AND SUBSTR(a.category_number, 1, 2) = CASE b.reset_num_interval " +
          "WHEN 'DD' THEN TO_CHAR(SYSDATE, 'DD') " +
          "ELSE SUBSTR(a.category_number, 1, 2) END " +
          "AND b.reset_num_interval = :resetInterval " +
          "AND a.category_code = b.category_code", nativeQuery = true)
  int getCategoryCount(
          @Param("categoryCode") String categoryCode,
          @Param("resetInterval") String resetInterval
  );

  /**
   * Check duplicate category number int.
   *
   * @param categoryNumber the category number
   * @param categoryYear   the category year
   * @param categoryCode   the category code
   * @param facilityId     the facility id
   * @return the int
   */
  @Query(value = "SELECT COUNT(1) " +
          "FROM RL_REQUEST_HEADER " +
          "WHERE category_number = :categoryNumber " +
          "AND category_year = :categoryYear " +
          "AND category_code = :categoryCode " +
          "AND operating_facility_id = :facilityId", nativeQuery = true)
  int checkDuplicateCategoryNumber(
          @Param("categoryNumber") String categoryNumber,
          @Param("categoryYear") String categoryYear,
          @Param("categoryCode") String categoryCode,
          @Param("facilityId") String facilityId
  );

  /**
   * Get category series details object [ ].
   *
   * @param facilityId   the facility id
   * @param categoryCode the category code
   * @param sectionCode  the section code
   * @return the object [ ]
   */
  @Query(value = "SELECT NVL(next_category_number, NVL(def_category_number, 1)), reset_num_interval " +
          "FROM rl_category_code_lang_vw " +
          "WHERE operating_facility_id = :facilityId " +
          "AND category_code = :categoryCode " +
          "AND section_code = :sectionCode " +
          "FOR UPDATE", nativeQuery = true)
  Object[] getCategorySeriesDetails(
          @Param("facilityId") String facilityId,
          @Param("categoryCode") String categoryCode,
          @Param("sectionCode") String sectionCode
  );

  /**
   * Gets category series count.
   *
   * @param categoryCode  the category code
   * @param resetInterval the reset interval
   * @param facilityId    the facility id
   * @return the category series count
   */
  @Query(value = "SELECT COUNT(*) " +
          "FROM rl_request_header " +
          "WHERE category_code = :categoryCode " +
          "AND category_year = CASE :resetInterval " +
          "WHEN 'DD' THEN TO_CHAR(SYSDATE, 'MMYY') " +
          "WHEN 'MM' THEN TO_CHAR(SYSDATE, 'MMYY') " +
          "WHEN 'YY' THEN TO_CHAR(SYSDATE, 'YY') END " +
          "AND SUBSTR(category_number, 1, 2) = CASE :resetInterval " +
          "WHEN 'DD' THEN TO_CHAR(SYSDATE, 'DD') " +
          "ELSE SUBSTR(category_number, 1, 2) END " +
          "AND operating_facility_id = :facilityId", nativeQuery = true)
  int getCategorySeriesCount(
          @Param("categoryCode") String categoryCode,
          @Param("resetInterval") String resetInterval,
          @Param("facilityId") String facilityId
  );

  /**
   * Gets request count.
   *
   * @param facilityId  the facility id
   * @param sectionCode the section code
   * @return the request count
   */
  @Query(value = "SELECT COUNT(*) " +
          "FROM RL_SPECIMENS_FOR_VERIFY " +
          "WHERE OPERATING_FACILITY_ID = :facilityId " +
          "AND SECTION_CODE = :sectionCode", nativeQuery = true)
  Long getRequestCount(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

  @Query(value = "SELECT " +
          "SHORT_NAME AS shortName, " +
          "SPECIMEN_PREFIX AS specimenPrefix, " +
          "STATUS AS status, " +
          "NVL(SECTION_IND, '!!!!') AS sectionInd " +
          "FROM RL_SECTION_CODE " +
          "WHERE SECTION_CODE = :sectionCode",
          nativeQuery = true)
  Map<String, Object> findSectionDetailsBySectionCode(@Param("sectionCode") String sectionCode);

  @Query(value = """
    SELECT B.LONG_DESC, B.SITE_CODE
    FROM RL_USER_DEPT_SITES A, RL_SITES_LANG_VW B
    WHERE A.OPERATING_FACILITY_ID = :facilityId
      AND B.LANGUAGE_ID = :languageId
      AND A.USER_ID = :userId
      AND A.SECTION_CODE = :sectionCode
      AND A.OPERATING_FACILITY_ID = B.FACILITY_ID
      AND A.SITE_CODE = B.SITE_CODE
      AND NVL(B.STATUS, '!') <> 'S'
    """, nativeQuery = true)
  List<Object[]> findPerfSiteDetails(
          @Param("facilityId") String facilityId,
          @Param("languageId") String languageId,
          @Param("sectionCode") String sectionCode,
          @Param("userId") String userId);


}