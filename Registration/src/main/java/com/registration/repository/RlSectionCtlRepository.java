package com.registration.repository;


import com.registration.dto.SpecimenDetailsDTO;
import com.registration.model.RlSectionCtl;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Map;
import java.util.Optional;

@Repository
public interface RlSectionCtlRepository extends JpaRepository<RlSectionCtl, String> {

  @Query("SELECT r.nextSpecimenNo " +
      "FROM RlSectionCtl r " +
      "WHERE r.operatingFacilityId = :facilityId " +
      "AND r.sectionCode = :sectionCode")
  //@Lock(LockModeType.PESSIMISTIC_WRITE)
  Long findNextSpecimenNoForUpdate(@Param("facilityId") String facilityId,
                                      @Param("sectionCode") String sectionCode);

  @Query("SELECT COALESCE(r.allowDuplicateTestsInRegn, 'N') " +
          "FROM RlSectionCtl r " +
          "WHERE r.operatingFacilityId = :facilityId " +
          "AND r.sectionCode = :sectionCode")
  String getAllowDuplicateTestInRegistered(@Param("facilityId") String facilityId,
                                           @Param("sectionCode") String sectionCode);

  @Query("SELECT COALESCE(r.chkUniqSpecTypeInRegnYn, 'N') " +
          "FROM RlSectionCtl r " +
          "WHERE r.operatingFacilityId = :facilityId " +
          "AND r.sectionCode = :sectionCode")
  String checkUniqueSpecimenTypeInRegisteredYn(@Param("facilityId") String facilityId,
                                               @Param("sectionCode") String sectionCode);



  @Query("SELECT 'x' " +
          "FROM RlSectionCtl r " +
          "WHERE r.operatingFacilityId = :facilityId " +
          "AND r.sectionCode = :sectionCode")
  String findCharForFacilityAndSection(@Param("facilityId") String facilityId,
                                       @Param("sectionCode") String sectionCode);


  @Modifying
  @Transactional
  @Query(value = "UPDATE RL_SECTION_CTL " +
          "SET next_specimen_no = :lSpecimenNo, " +
          "last_num_date_time = :sysDate, " +
          "modified_by_id = :userId, " +
          "modified_date = :sysDate, " +
          "modified_facility_id = :vFacilityId " +
          "WHERE OPERATING_FACILITY_ID = :vFacilityId " +
          "AND SECTION_CODE = :vSectionCode", nativeQuery = true)
  void updateSpecimenDetails(@Param("lSpecimenNo") Long lSpecimenNo,
                             @Param("vFacilityId") String vFacilityId,
                             @Param("vSectionCode") String vSectionCode,
                             @Param("userId") String userId,
                             @Param("sysDate") LocalDateTime sysDate);

  @Query("SELECT new com.registration.dto.SpecimenDetailsDTO(" +
      "COALESCE(a.nextSpecimenNo, a.defaultSpecimenNo), " +
      "a.labelGenDirectRegnYn, " +
      "b.sectionCode, " +
      "b.specimenPrefix) " +
      "FROM RlSectionCtl a " +
      "JOIN SectionCode b ON a.sectionCode = b.sectionCode " +
      "WHERE a.operatingFacilityId = :facilityId " +
      "AND b.orderTypeCode = :orderTypeCode")
  Optional<SpecimenDetailsDTO> findSpecimenDetailsForNonUnique(
      @Param("facilityId") String facilityId,
      @Param("orderTypeCode") String orderTypeCode);

  @Query(value = "SELECT CURR_REQUEST_COUNT AS currRequestCount, "
      + "MAX_NO_OF_REQUESTS AS maxNoOfRequests, "
      + "DISPLAY_MARKERS_YN AS displayMarkersYn, "
      + "NVL(ALLOW_DUPLICATE_TESTS_IN_REGN, 'N') AS allowDuplicateTestsInRegn, "
      + "NVL(CHK_UNIQ_SPEC_TYPE_IN_REGN_YN, 'N') AS chkUniqSpecTypeInRegnYn "
      + "FROM RL_SECTION_CTL "
      + "WHERE operating_facility_id = :facilityId "
      + "AND SECTION_CODE = :sectionCode", nativeQuery = true)
  Map<String, Object> findSectionControlDetails(@Param("facilityId") String facilityId,
      @Param("sectionCode") String sectionCode);

  @Query("SELECT COALESCE(r.verifyRequestYn, 'N') FROM RlSectionCtl r "
      + "WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
  Optional<String> findVerifyRequestYn(@Param("facilityId") String facilityId,
      @Param("sectionCode") String sectionCode);
  
  @Query(value = "SELECT COALESCE(label_gen_direct_regn_yn, 'N') as label_gen_direct_regn_yn, COALESCE(category_used_yn, 'N'), " +
          "COALESCE(request_slip_yn, 'N'), COALESCE(print_prev_results_yn, 'N'), " +
          "COALESCE(AUTO_GEN_CATEGORY_YN, 'N'), COALESCE(print_spec_label_always, 'N') as PRINT_LABEL_YN" +
          " FROM RL_SECTION_CTL " +
          "WHERE OPERATING_FACILITY_ID = :facilityId " +
          "AND section_code = :sectionCode", nativeQuery = true)
  Map<String, Object> findSectionControlFlags(@Param("facilityId") String facilityId,
          @Param("sectionCode") String sectionCode);
  
  @Query(value = "SELECT short_desc, NVL (status, '!'), NVL (print_spec_label_yn, 'N') as printSpecimenLabelForCategoryYN, " +
          "          reset_num_interval " +
          "     FROM rl_category_code_lang_vw " +
          "    WHERE operating_facility_id = :facilityId " +
          "      AND language_id = :languageId  " +
          "      AND category_code = :categoryCode " +
          "      AND section_code = :sectionCode ", nativeQuery = true)
  Map<String,Object> getCategoryDetailsForCategoryYear(@Param("categoryCode") String categoryCode,
                              @Param("sectionCode") String sectionCode,
                              @Param("languageId") String languageId,
                              @Param("facilityId") String facilityId);@Query(value = """
       SELECT A.TEST_CODE, 
              B.PROMPT_RESULT_YN, 
              B.RESULT_NAME_TEXT, 
              B.ERROR_WARNING_FLAG
       FROM RL_GROUP_TEST_DETAIL A
       JOIN RL_TEST_CODE B ON A.TEST_CODE = B.TEST_CODE
       WHERE A.GROUP_TEST_CODE = :groupTestCode
       ORDER BY B.SEQ_NO
       """, nativeQuery = true)
  List<Object[]> findTestDetailsByGroupTestCode(@Param("groupTestCode") String groupTestCode);

  @Query(value = "SELECT NVL(ALLOW_DUPLICATE_TESTS_IN_REGN, 'N') " +
          "FROM RL_SECTION_CTL " +
          "WHERE operating_facility_id = :facilityId " +
          "AND SECTION_CODE = :sectionCode", nativeQuery = true)
  String getAllowDuplicateTestsValue(@Param("facilityId") String facilityId,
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

    /**
     * Count requests in RL_SPECIMENS_FOR_VERIFY.
     *
     * @param facilityId   the operating facility ID
     * @param sectionCode  the section code
     * @return the count of requests
     */
    @Query(value = "SELECT COUNT(*) FROM RL_SPECIMENS_FOR_VERIFY " +
            "WHERE OPERATING_FACILITY_ID = :facilityId AND SECTION_CODE = :sectionCode", 
            nativeQuery = true)
    int countRequestsForVerify(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode);

    /**
     * Updates the current request count for a specific section in a facility.
     * This is a direct SQL update that increments the CURR_REQUEST_COUNT by 1.
     *
     * @param facilityId   the operating facility ID
     * @param sectionCode  the section code
     * @return the number of rows affected
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE RL_SECTION_CTL SET CURR_REQUEST_COUNT = CASE " +
            "WHEN COALESCE(CURR_REQUEST_COUNT, 0) < 999 THEN COALESCE(CURR_REQUEST_COUNT, 0) + 1 " +
            "ELSE 999 END " +
            "WHERE OPERATING_FACILITY_ID = :facilityId AND SECTION_CODE = :sectionCode", nativeQuery = true)
    int updateSectionRequestCount(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode);

    /**
     * Insert a new record in RL_SECTION_CTL table if it doesn't exist.
     *
     * @param facilityId   the operating facility ID
     * @param sectionCode  the section code
     * @param userId       the user ID for adding and modifying
     * @return the number of rows affected
     */
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_SECTION_CTL (OPERATING_FACILITY_ID, SECTION_CODE, CURR_REQUEST_COUNT, " +
            "ADDED_BY_ID, ADDED_DATE, MODIFIED_BY_ID, MODIFIED_DATE) " +
            "SELECT :facilityId, :sectionCode, 1, :userId, CURRENT_TIMESTAMP, :userId, CURRENT_TIMESTAMP " +
            "WHERE NOT EXISTS (SELECT 1 FROM RL_SECTION_CTL WHERE OPERATING_FACILITY_ID = :facilityId AND SECTION_CODE = :sectionCode)", 
            nativeQuery = true)
    int insertRlSectionCtlIfNotExists(
            @Param("facilityId") String facilityId, 
            @Param("sectionCode") String sectionCode,
            @Param("userId") String userId);

    /**
     * Log an error using RL_LOG_ERROR procedure.
     *
     * @param facilityId   the operating facility ID
     * @param sectionCode  the section code
     * @param specimenNo   the specimen number
     * @param orderId      the order ID
     * @param errorCode    the error code
     * @param errorMessage the error message
     */
    @Modifying
    @Transactional
    @Query(value = "CALL RL_LOG_ERROR(:facilityId, 'RLTREQST', 'UPDATE_SECTION_REQUEST_COUNT', :errorCode, " +
            "'Table Locked:RL_SECTION_CTL,DEPT:' || :sectionCode || ',SPECIMEN:' || :specimenNo || ',ORDERID=' || :orderId, NULL, NULL)",
            nativeQuery = true)
    void logError(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("specimenNo") String specimenNo,
            @Param("orderId") String orderId,
            @Param("errorCode") String errorCode);}