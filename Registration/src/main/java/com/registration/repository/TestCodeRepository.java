package com.registration.repository;

import com.registration.dto.*;
import com.registration.model.TestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import java.util.Optional;


/**
 * Repository interface for managing TestCode entities.
 * Extends JpaRepository to provide CRUD operations and custom query methods.
 */
@Repository
public interface TestCodeRepository extends JpaRepository<TestCode, Long> {

    /**
     * Retrieves the long description from the RL_TEST_CODE table based on the provided test code and section code.
     *
     * @param testCode the unique identifier for the test
     * @param sectionCode the unique identifier for the section
     * @return the long description associated with the specified test code and section code, or null if no match is found
     */
    @Query(value = "SELECT LONG_DESC FROM RL_TEST_CODE WHERE TEST_CODE = :testCode AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String findLongDescriptionByTestCodeAndSection(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

    @Query("SELECT a.testCode " +
            "FROM TestCode a " +
            "JOIN RlGroupTestDetail b ON b.testCode = a.testCode " +
            "WHERE b.groupTestCode = :testCode " +
            "AND COALESCE(a.intervalTestYn, 'N') = 'Y' " +
            "ORDER BY a.testCode")
    List<String> findTestCodesByGroupTestCode(@Param("testCode") String groupTestCode);

    @Query(value = "SELECT TEST_CODE, SPECIMEN_TYPE_CODE " +
        "FROM RL_TEST_CODE " +
        "WHERE TEST_CODE = :testCode " +
        "AND SPECIMEN_TYPE_CODE IS NOT NULL " +
        "UNION " +
        "SELECT TEST_CODE, SPECIMEN_TYPE_CODE " +
        "FROM RL_SPECIMEN_TYPE_FOR_TEST " +
        "WHERE TEST_CODE = :testCode " +
        "AND SPECIMEN_TYPE_CODE IS NOT NULL",
        nativeQuery = true)
    List<Object[]> findTestCodesAndSpecimenTypes(@Param("testCode") String testCode);

    @Query(value = "SELECT TEST_CODE, SPECIMEN_TYPE_CODE " +
        "FROM RL_TEST_CODE " +
        "WHERE TEST_CODE = :testCode " +
        "AND SPECIMEN_TYPE_CODE IS NOT NULL " +
        "UNION " +
        "SELECT TEST_CODE, SPECIMEN_TYPE_CODE " +
        "FROM RL_SPECIMEN_TYPE_FOR_TEST " +
        "WHERE TEST_CODE = :testCode " +
        "AND SPECIMEN_TYPE_CODE IS NOT NULL",
        nativeQuery = true)
    List<Object[]> findTestCodesAndSpecimenTypesCode(@Param("testCode") String testCode);

    @Query("SELECT COALESCE(r.reflexTestYn, 'N') FROM TestCode r WHERE r.testCode = :testCode")
    String findReflexTestYnByTestCode(@Param("testCode") String testCode);

    @Query("SELECT new com.registration.dto.GetTestDescAndGroupTestDTO( " +
            "COALESCE(r.groupTestYn, 'N'), r.longDesc, COALESCE(r.inhibitReportYn, 'N')) " +
            "FROM TestCode r " +
            "WHERE r.testCode = :reflexTestCode")
    GetTestDescAndGroupTestDTO findTestDetailsByTestCode(@Param("reflexTestCode") String reflexTestCode);

    @Query("SELECT COALESCE(r.groupTestYn, 'N') FROM TestCode r WHERE r.testCode = :testCode")
    String findGroupTestYnByTestCode(@Param("testCode") String testCode);

    @Query("""
        SELECT r.groupTestYn 
        FROM TestCode r 
        WHERE r.testCode = :testCode
    """)
    String findGroupTestByTestCode(@Param("testCode") String testCode);

    @Query(value = "SELECT A.TEST_CODE, B.chk_for_dupl_behind_period " +
            "FROM RL_TEST_CODE A, OR_ORDER_CATALOG B " +
            "WHERE A.TEST_CODE = :testCode " +
            "AND B.contr_mod_id = 'RL' " +
            "AND B.contr_msr_panel_id = A.test_code " +
            "AND B.order_category = 'LB' " +
            "AND A.group_test_yn = 'Y'",
            nativeQuery = true)
    Map<String, Object> findTestDetails(@Param("testCode") String testCode);

    @Query("SELECT new com.registration.dto.GetSeqPatientMarkerInfoDTO(COALESCE(t.patientMarkerYn, 'N'), t.seqNo) " +
            "FROM TestCode t " +
            "WHERE t.testCode = :testCode")
    Optional<GetSeqPatientMarkerInfoDTO> findTestCodeDetailsForSeqPatient(@Param("testCode") String testCode);

    @Query("SELECT t FROM TestCode t WHERE t.testCode = :testCode")
    TestCode findByTestCode(@Param("testCode") String testCode);


    @Query("SELECT new com.registration.dto.ListOfTestCodeDTO( " +
            "    t.testCode, " +
            "    t.seqNo, " +
            "    t.patientMarkerYn, " +
            "    t.referredTestYn, " +
            "    COALESCE(t.snomedYn, 'N') " +
            ") " +
            "FROM TestCode t " +
            "WHERE t.testCode IN ( " +
            "    SELECT g.testCode FROM RlGroupTestDetail g " +
            "    WHERE g.groupTestCode = :groupTestCode " +
            ")")
    List<ListOfTestCodeDTO> findByGroupTestCode(@Param("groupTestCode") String groupTestCode);

    @Query("SELECT t.subSectionCode FROM TestCode t WHERE t.testCode = :testCode AND t.sectionCode = :sectionCode")
    Optional<String> findSubSectionCodeByTestCodeAndSectionCode(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

    @Query("SELECT new com.registration.dto.TextBlockYnDto(COALESCE(t.textBlockYn, 'N'), COALESCE(t.snomedYn, 'N')) FROM TestCode t WHERE t.testCode = :testCode")
    TextBlockYnDto findTextBlockYnByTestCode(@Param("testCode") String testCode);

    @Query("SELECT t.specimenTypeCode FROM TestCode t WHERE t.testCode = :testCode")
    String findSpecimenTypeCodeByTestCode(@Param("testCode") String testCode);
    
	@Query(value = """
			SELECT COALESCE(group_test_yn, 'N') as group_test_yn, COALESCE(interval_test_yn, 'N') as interval_test_yn
			FROM RL_TEST_CODE
			WHERE test_code = :testCode
			""", nativeQuery = true)
	Map<String, Object> findGroupTestAndIntervalTestYn(@Param("testCode") String testCode);

	@Query(value = """
			SELECT count(*)
			FROM RL_TEST_CODE A , RL_GROUP_TEST_DETAIL B
			WHERE B.group_test_code = :testCode
			AND B.test_code = A.test_code
			AND COALESCE(interval_test_yn, 'N') = 'Y'
			""", nativeQuery = true)
	Long getCountOfTestCode(@Param("testCode") String testCode);

    @Query(value = "SELECT LONG_DESC, REFERRAL_PREFIX, STATUS " + "FROM RL_REFERRAL_LANG_VW "
            + "WHERE  REFERRAL_CODE = :sourceCode "
            + "AND (entity_id is null OR NVL(APPLICABLE_TO_REF_EXT_BOTH,'B') in ('E','B')) "
            + "AND language_id = :languageId", nativeQuery = true)
    Map<String, Object> getDescAndReferralPrefixAndStatus(@Param("sourceCode") String sourceCode,
                                                          @Param("languageId") String languageId);

    @Query(value = "SELECT LONG_DESC, REFERRAL_PREFIX, STATUS " + "FROM RL_REFERRAL_LANG_VW "
            + "WHERE REFERRAL_CODE = :sourceCode " +
            " AND ENTITY_ID = :facilityId"
            + "AND NVL((APPLICABLE_TO_REF_EXT_BOTH,'B') in ('R','B') "
            + "AND language_id = :languageId", nativeQuery = true)
    Map<String, Object> getDescAndStatus(@Param("sourceCode") String sourceCode,
                                         @Param("facilityId") String facilityId,
                                         @Param("languageId") String languageId);

    @Query(value = "SELECT LONG_DESC, REFERRAL_PREFIX, STATUS as STATUS " + "FROM RL_REFERRAL_LANG_VW "
            + "WHERE  REFERRAL_CODE = :sourceCode "
            + "AND language_id = :languageId", nativeQuery = true)
    Map<String, Object> getDescAndReferralAndStatus(@Param("sourceCode") String sourceCode,
                                                    @Param("languageId") String languageId);

    @Query(value = "SELECT CLINIC_CODE, LONG_DESC, DECODE(EFF_STATUS,'E',NULL,'D','S') as STATUS, DEPT_CODE " +
            " FROM OP_CLINIC_LANG_vw WHERE FACILITY_ID = :facilityId " +
            " AND CLINIC_CODE = :sourceCode " +
            " AND language_id = :languageId ", nativeQuery = true)
    Map<String, Object> getClinicalCodeAndStatus(@Param("facilityId") String facilityId,
                                                 @Param("sourceCode") String sourceCode,
                                                 @Param("languageId") String languageId);

    @Query(value = "SELECT NURSING_UNIT_CODE, LONG_DESC,DECODE(EFF_STATUS,'E',NULL,'D','S') as STATUS, DEPT_CODE " +
            " FROM  IP_NURSING_UNIT_LANG_VW " +
            " WHERE FACILITY_ID = :facilityId " +
            " AND NURSING_UNIT_CODE = :sourceCode" +
            " AND language_id = :languageId", nativeQuery = true)
    Map<String, Object> getNursingUnitCodeAndDept(@Param("facilityId") String facilityId,
                                                  @Param("sourceCode") String sourceCode,
                                                  @Param("languageId") String languageId);


    /**
     * Retrieves test code details including group_test_yn, seq_no, and SNOMED_YN values
     * for a given test code.
     *
     * @param testCode The test code to query
     * @return Map containing group_test_yn, seq_no, and snomed_yn fields
     */
    @Query(value = "SELECT " +
            "NVL(group_test_yn, 'N') AS group_test_yn, " +
            "seq_no, " +
            "NVL(SNOMED_YN, 'N') AS snomed_yn " +
            "FROM RL_TEST_CODE " +
            "WHERE test_code = :testCode",
            nativeQuery = true)
    Map<String, Object> findTestCodeDetails(@Param("testCode") String testCode);

  @Query("SELECT t FROM TestCode t WHERE t.testCode = :testCode")
  TestCode findByPromptResultYnAndProcessDateYn(@Param("testCode") String testCode);

    @Query("SELECT new com.registration.dto.InsRlTestResForDupTestDTO( " +
            "t.testCode, t.seqNo, t.patientMarkerYn, t.referredTestYn, COALESCE(t.snomedYn, 'N') ) " +
            "FROM TestCode t " +
            "WHERE t.testCode IN ( " +
            "  SELECT g.testCode FROM RlGroupTestDetail g " +
            "  WHERE g.groupTestCode = :grpTestCd" +
            ")")
    List<InsRlTestResForDupTestDTO> findDuplicateTestByGroupTestCode(@Param("grpTestCd") String grpTestCd);

    @Query("SELECT COALESCE(r.processDateYn, 'N') FROM TestCode r WHERE r.testCode = :testCode")
    String findProcessDateYnByTestCode(@Param("testCode") String testCode);

    @Query("SELECT t.testCode FROM TestCode t JOIN RlGroupTestDetail g ON g.testCode = t.testCode " +
            "WHERE g.groupTestCode = :groupTestCode " +
            "AND COALESCE(t.intervalTestYn, 'N') = 'Y' " +
            "ORDER BY t.testCode")
    List<String> findTestCodesByGroupTestCodeAndIntervalTestYn(@Param("groupTestCode") String groupTestCode);

    @Query(value = "SELECT t.TEST_CODE, t.SEQ_NO, " +
           "t.PATIENT_MARKER_YN, t.REFERRED_TEST_YN, " +
           "COALESCE(t.SNOMED_YN, 'N') " +
           "FROM RL_TEST_CODE t JOIN RL_GROUP_TEST_DETAIL g ON t.TEST_CODE = g.TEST_CODE " +
           "WHERE g.GROUP_TEST_CODE = :groupTestCode", nativeQuery = true)
    List<Object[]> getTestsForGroupTest(@Param("groupTestCode") String groupTestCode);

    @Query("SELECT new com.registration.dto.UpdateIntervalDTO(COALESCE(t.groupTestYn, 'N'), COALESCE(t.intervalTestYn, 'N')) FROM TestCode t WHERE t.testCode = :testCode")
    UpdateIntervalDTO findTestYns(@Param("testCode") String testCode);

    @Query(value = "SELECT SYSDATE FROM DUAL", nativeQuery = true)
    LocalDateTime getServerDate();
    
	@Query(value = """
			SELECT
			    next_category_number,
			    NVL(def_category_number, 1) AS def_category_number,
			    reset_num_interval
			FROM
			    rl_category_code
			WHERE
			    operating_facility_id = :facilityId
			    AND category_code = :categoryCode
			    AND section_code = :sectionCode
			FOR UPDATE OF next_category_number NOWAIT
			""", nativeQuery = true)
	List<Object[]> findCategoryInfoForUpdate(@Param("facilityId") String facilityId,
			@Param("categoryCode") String categoryCode, @Param("sectionCode") String sectionCode);
	
	@Query(value = """
			SELECT COUNT(1)
			FROM rl_request_header a
			WHERE a.category_code = :categoryCode
			  AND a.category_year = CASE
			        WHEN :resetNumInterval = 'DD' THEN TO_CHAR(SYSDATE, 'MMYY')
			        WHEN :resetNumInterval = 'MM' THEN TO_CHAR(SYSDATE, 'MMYY')
			        WHEN :resetNumInterval = 'YY' THEN SUBSTR(a.category_year, 1, 2) || TO_CHAR(SYSDATE, 'YY')
			      END
			  AND SUBSTR(a.category_number, 1, 2) = CASE
			        WHEN :resetNumInterval = 'DD' THEN TO_CHAR(SYSDATE, 'DD')
			        ELSE SUBSTR(a.category_number, 1, 2)
			      END
			  AND a.operating_facility_id = :facilityId
			""", nativeQuery = true)
	long countRequestHeaderWithReset(@Param("categoryCode") String categoryCode,
			@Param("resetNumInterval") String resetNumInterval, @Param("facilityId") String facilityId);

    @Query(value = " SELECT INTERVAL_TEST_YN  FROM RL_TEST_CODE WHERE TEST_CODE = :testCode ", nativeQuery = true)
    String getIntervalTest(@Param("testCode")String testCode);

    @Query(value = " SELECT NVL(GROUP_TEST_YN,'N') as groupTestYn, CONFIDENTIAL_YN as confidentialTestYn " +
            "  FROM RL_TEST_CODE WHERE TEST_CODE= :testCode ", nativeQuery = true)
    Map<String, Object> getConfidentialTestDetails(@Param("testCode") String testCode);

    @Query(value = "   SELECT CONFIDENTIAL_YN as confidentialYn " +
            "      FROM RL_TEST_CODE WHERE TEST_CODE= :testCode ", nativeQuery = true)
    String checkConfidential(@Param("testCode" ) String testCode);

}

