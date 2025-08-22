package com.result.repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.CriticalRangeDTO;
import com.result.dto.TestReviewFlagsDTO;
import com.result.model.RlTestCode;

@Repository
public interface RlTestCodeRepository extends JpaRepository<RlTestCode, String> {
	Optional<RlTestCode> findByTestCode(String testCode);

	List<RlTestCode> findAllByTestCodeIn(Collection<String> testCodes);

	@Query(value = """
			    SELECT COUNT(1)
			    FROM RL_TEST_CODE A, OR_ORDER_CATALOG B
			    WHERE A.test_code = B.contr_msr_panel_id
			    AND B.contr_mod_id = 'RL'
			    AND B.order_category = 'LB'
			    AND A.test_code IN (
			        SELECT test_code
			        FROM RL_GROUP_TEST_DETAIL
			        WHERE group_test_code = :pItemCode
			    )
			    AND ( NVL(A.inhibit_report_yn, 'N') <> 'Y'
			        OR NVL(B.dept_only_yn, 'N') <> 'Y')
			""", nativeQuery = true)
	int getTestCodeCount(@Param("pItemCode") String pItemCode);

	@Query("SELECT COALESCE(r.status, '~') FROM RlTestCode r WHERE r.testCode = :testCode")
	String findStatusByTestCode(@Param("testCode") String testCode);

	@Query(value = "SELECT COALESCE(STATUS, '~') FROM RL_TEST_CODE WHERE TEST_CODE = :testCode", nativeQuery = true)
	String findStatusWithTestCode(@Param("testCode") String testCode);
	
	@Query("SELECT new com.result.dto.CriticalRangeDTO(r.lowValueCritical, r.highValueCritical, COALESCE(r.criticalRangeYn, 'N')) FROM RlTestCode r WHERE r.testCode = :testCode")
	Optional<CriticalRangeDTO> findCriticalRangeByTestCode(@Param("testCode") String testCode);

	@Query(value = "SELECT NVL(CONFIDENTIAL_YN,'N')  " +
			"      FROM RL_TEST_CODE WHERE TEST_CODE= :testCode " +
			"      AND SECTION_CODE = :sectionCode ", nativeQuery = true)
	    String findConfidentialYn(
	        @Param("testCode") String testCode,
	        @Param("sectionCode") String sectionCode
	    );
    @Query("""
            SELECT new com.result.dto.TestReviewFlagsDTO(
                COALESCE(t.techReviewYn, 'N'),
                COALESCE(t.commentReviewYn, 'N'),
                COALESCE(t.commentReviewYn, 'N'),
                COALESCE(t.deltaCheckYn, 'N'),
                COALESCE(t.commentReviewYn, 'N'),
                COALESCE(t.deltaCheckYn, 'N'),
                COALESCE(t.qltyReviewYn, 'N'),
                COALESCE(t.specimenTypeCode, 'N'),
                t.pathReview
            )
            FROM RlTestCode t
            WHERE t.testCode IN (
                SELECT tr.id.testCode 
                FROM RlTestResult tr 
                WHERE tr.id.specimenNo = :specimenNo
                AND tr.id.operatingFacilityId = :facilityId
                AND tr.id.patientId = :patientId
            )
            """)
    List<TestReviewFlagsDTO> findTestReviewFlags(
        @Param("specimenNo") String specimenNo,
        @Param("facilityId") String facilityId, 
        @Param("patientId") String patientId
    );

	@Query(value = "SELECT COUNT(*) FROM RL_TEST_RULE WHERE TEST_CODE IN (:testCodes)", nativeQuery = true)
	int countMatchingTestCodes(@Param("testCodes") List<String> testCodes);

	@Query(value = "SELECT SHORT_DESC, GROUP_TEST_YN, STATUS " +
			"FROM RL_TEST_CODE_LANG_VW " +
			"WHERE TEST_CODE = :testCode AND LANGUAGE_ID = :languageId", nativeQuery = true)
	Object[] getTestCodeDescription(@Param("testCode") String testCode,
									@Param("languageId") String languageId);

	@Query(value = "SELECT LONG_DESC, STATUS FROM RL_TEST_CODE_LANG_VW " +
			"WHERE TEST_CODE = :testCode AND LANGUAGE_ID = :languageId",
			nativeQuery = true)
	Optional<Object[]> findLongDescAndStatus(@Param("testCode") String testCode,
								   @Param("languageId") String languageId);

	@Query(value = " SELECT ROUND_DECIMAL_YN as roundDecimalYn, NO_OF_DECIMALS  as noOfDecimals  FROM RL_TEST_CODE rtc   WHERE TEST_CODE  = :testCode  ", nativeQuery = true)
	Map<String, Object> getDecimalData(@Param("testCode") String testCode);



	@Query(value = "SELECT LONG_DESC, STATUS FROM RL_TEST_CODE_LANG_VW WHERE TEST_CODE = :testCode AND language_id = :languageId", nativeQuery = true)
	Object[] findGroupTestDescription(@Param("testCode") String testCode, @Param("languageId") String languageId);

	@Query(value = "SELECT LONG_DESC FROM RL_TEST_CODE_LANG_VW WHERE TEST_CODE = :testCode AND LANGUAGE_ID = :languageId", nativeQuery = true)
	String findLongDescByTestCodeAndLanguage(@Param("testCode") String testCode, @Param("languageId") String languageId);

	@Query(value = """
        SELECT 
            NVL(NUMERIC_RESULT_YN,'N') AS numericResultYn,
            NVL(RANGE_CHECK_YN,'N') AS rangeCheckYn,
            NVL(AGE_SEX_RANGE_YN,'N') AS ageSexRangeYn,
            NVL(NO_OF_DECIMALS,0) AS noOfDecimals,
            NVL(CULTURE_TEST_YN,'N') AS cultureTestYn,
            NVL(SIGNIFICANT_DIGIT,0) AS significantDigit,
            NVL(ESSENTIAL_YN,'N') AS essentialYn,
            NVL(LOW_VALUE_NORMAL,0) AS lowValueNormal,
            NVL(HIGH_VALUE_NORMAL,0) AS highValueNormal,
            REVIEW_INDICATOR AS reviewIndicator,
            NVL(DELTA_CHECK_YN,'N') AS deltaCheckYn,
            NVL(DELTA_PERCENTAGE,0) AS deltaPercentage,
            NVL(DELTA_VALIDITY_PERIOD,0) AS deltaValidityPeriod,
            DELTA_VAL_PERIOD_UNITS AS deltaValPeriodUnits,
            NVL(DELTA_ORG_CHECK_YN,'N') AS deltaOrgCheckYn,
            NVL(DELTA_ORG_PATH_REVIEW_YN,'N') AS deltaOrgPathReviewYn,
            NVL(DELTA_ORG_VALIDITY_PERIOD,0) AS deltaOrgValidityPeriod,
            DELTA_ORG_VAL_PERIOD_UNITS AS deltaOrgValPeriodUnits,
            NVL(DELTA_COMM_CHECK_YN,'N') AS deltaCommCheckYn,
            NVL(DELTA_COMM_PATH_REVIEW_YN,'N') AS deltaCommPathReviewYn,
            NVL(DELTA_COMM_VALIDITY_PERIOD,0) AS deltaCommValidityPeriod,
            DELTA_COMM_VAL_PERIOD_UNITS AS deltaCommValPeriodUnits,
            NVL(STATISTICS_YN,'N') AS statisticsYn,
            NVL(TEXT_BLOCK_YN,'N') AS textBlockYn,
            NVL(SNOMED_YN,'N') AS snomedYn,
            NVL(REFERRED_TEST_YN,'N') AS referredTestYn,
            NVL(PATIENT_MARKER_YN,'N') AS patientMarkerYn,
            NVL(GROUP_TEST_YN,'N') AS groupTestYn,
            NVL(VALIDATE_USER_ID_YN,'N') AS validateUserIdYn,
            NVL(TECH_REVIEW_YN,'N') AS techReviewYn,
            NVL(LOW_VALUE_TECHNICIAN,0) AS lowValueTechnician,
            NVL(HIGH_VALUE_TECHNICIAN,0) AS highValueTechnician,
            NVL(COMMENT_REVIEW_YN,'N') AS commentReviewYn,
            NVL(QLTY_REVIEW_YN,'N') AS qltyReviewYn,
            NVL(QLTY_VALIDITY_PERIOD,0) AS qltyValidityPeriod,
            QLTY_VAL_PERIOD_UNITS AS qltyValPeriodUnits,
            PATH_REVIEW_YN AS pathReviewYn,
            NVL(FUNCTION_YN,'N') AS functionYn,
            NVL(TECH_PATH_REVIEW_YN,'N') AS techPathReviewYn,
            NVL(DELTA_PATH_REVIEW_YN,'N') AS deltaPathReviewYn,
            NVL(QLTY_PATH_REVIEW_YN,'N') AS qltyPathReviewYn,
            NVL(COMMENT_PATH_REVIEW_YN,'N') AS commentPathReviewYn,
            NVL(RESULT_COMMENT_REVIEW_YN,'N') AS resultCommentReviewYn,
            NVL(RESULT_COMMENT_PATH_REVIEW_YN,'N') AS resultCommentPathReviewYn,
            NVL(ROUND_DECIMAL_YN,'N') AS roundDecimalYn,
            TEST_UNITS AS testUnits,
            NVL(DERIVE_RESULT_YN,'N') AS deriveResultYn,
            PHYSICIAN_LOW_VALUE AS physicianLowValue,
            PHYSICIAN_HIGH_VALUE AS physicianHighValue,
            NVL(SUSCEPTIBILITY_VALID_IND,'MA') AS susceptibilityValidInd,
            NVL(INHIBIT_REPORT_YN,'N') AS inhibitReportYn,
            NVL(SPEC_RULE_PATH_REVIEW_YN,'N') AS specRulePathReviewYn,
            NVL(PRELIMINARY_RELEASE_YN,'N') AS preliminaryReleaseYn,
            PRELIMINARY_RELEASE_IND AS preliminaryReleaseInd,
            USE_EDITOR_FEATURE_YN AS useEditorFeatureYn,
            NOTE_TYPE AS noteType,
            NVL(CRITICAL_RANGE_YN,'N') AS criticalRangeYn,
            REF_RANGE_COMMENT AS refRangeComment,
            CONFIDENTIAL_YN AS confidentialYn
        FROM RL_TEST_CODE
        WHERE TEST_CODE = :testCode
    """, nativeQuery = true)
	Map<String, Object> findTestCodeDetails(@Param("testCode") String testCode);

	@Query(value = "SELECT NVL(physician_low_value, low_value_normal) AS lowValue, "
			+ "NVL(physician_high_value, high_value_normal) AS highValue " + "FROM RL_TEST_CODE "
			+ "WHERE test_code = :testCode", nativeQuery = true)
	Object[] getAgeRange(@Param("testCode") String testCode);


	@Query("SELECT r.shortDesc FROM RlTestCode r WHERE r.testCode = :testCode")
	String findShortDescByTestCode(@Param("testCode") String testCode);

	@Query(value = " SELECT A.ORDER_CATALOG_CODE  FROM RL_TEST_CODE A,  OR_ORDER_CATALOG B WHERE " +
			"    A.TEST_CODE = B.CONTR_MSR_PANEL_ID " +
			"    AND B.CONTR_MOD_ID = 'RL' " +
			"    AND B.ORDER_CATEGORY = 'LB' " +
			"    AND A.TEST_CODE = :testCode ", nativeQuery = true)
	String getCatalogCode(@Param("testCode") String testCode);

	@Query(value = "SELECT note_type FROM rl_test_code WHERE test_code = :testCode", nativeQuery = true)
  String findNoteTypeByTestCode(@Param("testCode") String testCode);

	@Query(value = "SELECT NUMERIC_RESULT_YN FROM RL_TEST_CODE WHERE TEST_CODE = :testCode", nativeQuery = true)
	String getNumericResultYn(@Param("testCode") String testCode);

}
