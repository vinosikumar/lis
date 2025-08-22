package com.first_review.repository;

import com.emlis.common.model.RlRequestHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface FirstReviewRepository extends JpaRepository<RlRequestHeader, String> {

    @Query(value = "SELECT COUNT(1) AS total FROM BT_ANTIBODY_CODE_MAST WHERE antibody_code = :antibodyCode", nativeQuery = true)
    long countByAntibodyCode(@Param("antibodyCode") String antibodyCode);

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
            PHYSICIAN_LOW_VALUE AS physicianLowValue,x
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

    @Query(value = "SELECT short_desc FROM SY_UOM WHERE uom_code = :testUnits", nativeQuery = true)
    String findShortDescByUomCode(int testUnits);

    @Query(value = "SELECT test_method_code FROM RL_REFER_IN_TEST_CODE WHERE test_code = :testCode AND operating_facility_id = :facilityId", nativeQuery = true)
    String findTestMethodCode(String testCode, String facilityId);

    @Query(value = "SELECT NVL(seq_no, 1) FROM RL_INTERVAL_TEST_SPECIMENS " +
            "WHERE specimen_no = :specimenNo " +
            "AND operating_facility_id = :facilityId " +
            "AND test_code = :testCode " +
            "AND NVL(cancelled_yn, 'N') <> 'Y'", nativeQuery = true)
    Integer checkIntervalSpecimen(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId, @Param("testCode") String testCode);

}
