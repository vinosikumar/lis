package com.order.repository;

import com.order.model.ReferInTestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * The interface Referral test code repository.
 */
@Repository
public interface ReferralTestCodeRepository extends JpaRepository<ReferInTestCode, String> {

    /**
     * Find test codes list.
     *
     * @param facilityId  the facility id
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the list
     */
    @Query(value = """
        SELECT A.TEST_CODE AS testCode, 
               B.LONG_DESC AS longDesc, 
               DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType
        FROM   RL_REFER_IN_TEST_CODE A, RL_TEST_CODE_LANG_VW B
        WHERE  B.TEST_CODE = A.TEST_CODE
        AND    A.OPERATING_FACILITY_ID = :facilityId
        AND    B.SECTION_CODE = :sectionCode
        AND    B.LANGUAGE_ID = :languageId
        AND    NVL(B.STATUS, '!') <> 'S'
        AND    NVL(A.EFF_STATUS, 'D') <> 'D'
        UNION
        SELECT A.TEST_CODE AS testCode, 
               B.LONG_DESC AS longDesc, 
               DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType
        FROM   RL_REFERRED_TEST_CODE A, RL_TEST_CODE_LANG_VW B
        WHERE  B.TEST_CODE = A.TEST_CODE
        AND    A.OPERATING_FACILITY_ID = :facilityId
        AND    B.SECTION_CODE = :sectionCode
        AND    NVL(B.STATUS, '!') <> 'S'
        AND    B.LANGUAGE_ID = :languageId
        UNION
        SELECT A.TEST_CODE AS testCode, 
               A.LONG_DESC AS longDesc, 
               DECODE(A.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType
        FROM   RL_TEST_CODE_LANG_VW A
        WHERE  A.SECTION_CODE = :sectionCode
        AND    A.LANGUAGE_ID = :languageId
        AND    NVL(A.SYSTEM_DEFINED_YN, 'N') = 'Y'
        AND    NVL(A.STATUS, '!') <> 'S'
        ORDER BY longDesc
    """, nativeQuery = true)
    List<Map<String, Object>> findTestCodes(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("languageId") String languageId
    );

	/**
	 * Find referred test codes by test code and facility id. This method checks if a test code exists
	 * in the refer out tables.
	 *
	 * @param testCode   the test code
	 * @param facilityId the facility id
	 * @return list of results
	 */
	@Query(value = """
			SELECT
			    'E' AS stat,
			    'E' AS detailStatus
			FROM
			    RL_REFERRED_TEST_CODE
			WHERE
			    TEST_CODE = :testCode
			AND
			    OPERATING_FACILITY_ID = :facilityId
			""", nativeQuery = true)
	List<Object[]> findReferredTestStatus(@Param("testCode") String testCode,
			@Param("facilityId") String facilityId);

	/**
	 * Gets status from referred test code. This method implements the SQL query: SELECT 'E', 'E' FROM
	 * RL_REFERRED_TEST_CODE WHERE OPERATING_FACILITY_ID = :facilityId AND TEST_CODE = :testCode
	 *
	 * @param testCode   the test code
	 * @param facilityId the facility id
	 * @return Object array with two status values
	 */
	@Query(value = """
			SELECT 
			    'E' as V_STAT, 
			    'E' as V_DETAIL_STATUS
			FROM 
			    RL_REFERRED_TEST_CODE 
			WHERE 
			    OPERATING_FACILITY_ID = :facilityId
			AND 
			    TEST_CODE = :testCode
			""", nativeQuery = true)
	List<String> getStatusFromReferredTestCode(@Param("testCode") String testCode,
			@Param("facilityId") String facilityId);

    @Query("SELECT " +
            "CASE " +
            "    WHEN r.effStatus = 'E' THEN NULL " +
            "    WHEN r.effStatus = 'D' THEN 'S' " +
            "    ELSE 'N' " +
            "END " +
            "FROM ReferInTestCode r " +
            "WHERE r.operatingFacilityId = :facilityId " +
            "AND r.testCode = :testCode")
    String getEffStatus(@Param("facilityId") String facilityId,
                        @Param("testCode") String testCode);

    @Query(value = "SELECT DECODE(A.EFF_STATUS,'E',NULL,'D','S','N') AS v_stat " +
            "FROM RL_REFER_IN_TEST_CODE A " +
            "JOIN RL_TESTS_FOR_SITE B " +
            "ON A.TEST_CODE = B.TEST_CODE " +
            "AND A.OPERATING_FACILITY_ID = B.FACILITY_ID " +
            "WHERE A.OPERATING_FACILITY_ID = :facilityId " +
            "AND A.TEST_CODE = :testCode " +
            "AND B.SITE_CODE = :siteCode",
            nativeQuery = true)
    String getEffStatus(@Param("facilityId") String facilityId,
                        @Param("testCode") String testCode,
                        @Param("siteCode") String siteCode);

	@Query(value = "SELECT COUNT(*) FROM RL_PATIENT_CLINICAL_TEXT " + "WHERE specimen_no = :specimenNo "
			+ "AND OPERATING_FACILITY_ID = :facilityId "
			+ "AND clinical_text_code = :clinicalTextCode", nativeQuery = true)
	int countBySpecimenNoAndFacilityIdAndClinicalTextCode(@Param("specimenNo") String specimenNo,
														  @Param("facilityId") String facilityId, @Param("clinicalTextCode") String clinicalTextCode);

}