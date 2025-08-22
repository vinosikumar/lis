package com.order.repository;

import com.order.dto.TestCodeDto;
import com.order.model.RLTestCodeLangVW;
import com.order.model.ReferInTestCode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for RL_REQUEST_HEADER.
 */
@Repository
public interface RLTestCodeLangVWRepository extends JpaRepository<RLTestCodeLangVW, Long> {

    /**
     * Find long desc and added date optional.
     *
     * @param testCode    the test code
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the optional
     */
    @Query("SELECT v FROM RLTestCodeLangVW v WHERE v.testCode = :testCode AND v.sectionCode = :sectionCode AND v.languageId = :languageId")
    Optional<RLTestCodeLangVW> findLongDescAndAddedDate(
        @Param("testCode") String testCode,
        @Param("sectionCode") String sectionCode,
        @Param("languageId") String languageId
    );

    /**
     * Gets v status.
     *
     * @param specimenNo the specimen no
     * @param facilityId the facility id
     * @return the v status
     */
    @Query("SELECT 'Y' " +
        "FROM RequestHeader r " +
        "WHERE r.specimenNo = :specimenNo " +
        "AND r.operatingFacilityId = :facilityId")
	String getVStatus(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

	@Query(value = """
			    SELECT
			        LONG_DESC,
			        GROUP_TEST_YN,
			        NVL(PROMPT_RESULT_YN, 'N'),
			        RESULT_NAME_TEXT,
			        ERROR_WARNING_FLAG,
			        REFERRED_TEST_YN,
			        SEQ_NO,
			        SPECIMEN_TYPE_CODE,
			        NUMERIC_RESULT_YN,
			        PATIENT_MARKER_YN,
			        STATUS,
			        NVL(reflex_test_yn, 'N'),
			        STATUS,
			        NVL(SYSTEM_DEFINED_YN, 'N'),
			        NVL(interval_test_yn, 'N'),
			        NVL(SYSTEM_DEFINED_IND, '!!!'),
			        NVL(ALIQUOT_LABEL_YN, 'N'),
			        NVL(NO_OF_ALIQUOT_LABELS, 0),
			        NVL(SLIDE_LABEL_YN, 'N'),
			        NVL(NO_OF_SLIDE_LABELS, 0),
			        NVL(inhibit_report_yn, 'N')
			    FROM
			        RL_TEST_CODE_LANG_VW
			    WHERE
			        TEST_CODE = :testCode
			    AND SECTION_CODE = :sectionCode
			    AND language_id = :languageId
			""", nativeQuery = true)
	RLTestCodeLangVW findByTestCodeAndSectionCode(@Param("testCode") String testCode,
			@Param("sectionCode") String sectionCode, @Param("languageId") String languageId);

	/**
	 * Find by test code and section code and language id.
	 *
	 * @param testCode    the test code
	 * @param sectionCode the section code
	 * @param languageId  the language id
	 * @return the RLTestCodeLangVW
	 */
	@Query(value = """
			    SELECT
			        LONG_DESC,
			        GROUP_TEST_YN,
			        NVL(PROMPT_RESULT_YN, 'N'),
			        RESULT_NAME_TEXT,
			        ERROR_WARNING_FLAG,
			        REFERRED_TEST_YN,
			        SEQ_NO,
			        SPECIMEN_TYPE_CODE,
			        NUMERIC_RESULT_YN,
			        PATIENT_MARKER_YN,
			        STATUS,
			        NVL(reflex_test_yn, 'N'),
			        STATUS,
			        NVL(SYSTEM_DEFINED_YN, 'N'),
			        NVL(interval_test_yn, 'N'),
			        NVL(SYSTEM_DEFINED_IND, '!!!'),
			        NVL(ALIQUOT_LABEL_YN, 'N'),
			        NVL(NO_OF_ALIQUOT_LABELS, 0),
			        NVL(SLIDE_LABEL_YN, 'N'),
			        NVL(NO_OF_SLIDE_LABELS, 0),
			        NVL(inhibit_report_yn, 'N')
			    FROM
			        RL_TEST_CODE_LANG_VW
			    WHERE
			        TEST_CODE = :testCode
			    AND SECTION_CODE = :sectionCode
			    AND language_id = :languageId
			""", nativeQuery = true)
	RLTestCodeLangVW findByTestCodeAndSectionCodeAndLanguageId(@Param("testCode") String testCode,
			@Param("sectionCode") String sectionCode, @Param("languageId") String languageId);
			
	/**
	 * Gets status from refer in test code.
	 * This method implements the SQL query:
	 * SELECT DECODE(EFF_STATUS,'E',NULL,'D','S','N'),DECODE(EFF_STATUS,'E',NULL,'D','S','N')
	 * FROM RL_REFER_IN_TEST_CODE 
	 * WHERE OPERATING_FACILITY_ID = :facilityId
	 * AND TEST_CODE = :testCode
	 *
	 * @param testCode   the test code
	 * @param facilityId the facility id
	 * @return Object array with two status values
	 */
	@Query(value = """
			SELECT 
			    DECODE(EFF_STATUS,'E',NULL,'D','S','N') as V_STAT,
			    DECODE(EFF_STATUS,'E',NULL,'D','S','N') as ND_STATUS
			FROM 
			    RL_REFER_IN_TEST_CODE 
			WHERE 
			    OPERATING_FACILITY_ID = :facilityId
			AND 
			    TEST_CODE = :testCode
			""", nativeQuery = true)
	ReferInTestCode getStatusFromReferInTestCode(@Param("testCode") String testCode,
			@Param("facilityId") String facilityId);

	@Query("SELECT NEW com.order.dto.TestCodeDto( " +
			"t.longDesc, t.groupTestYn, COALESCE(t.promptResultYn, 'N'), " +
			"t.resultNameText, t.errorWarningFlag, t.referredTestYn, " +
			"t.seqNo, t.specimenTypeCode, t.numericResultYn, t.patientMarkerYn, " +
			"t.status, COALESCE(t.reflexTestYn, 'N'), t.status, " +
			"COALESCE(t.systemDefinedYn, 'N'), COALESCE(t.intervalTestYn, 'N'), " +
			"COALESCE(t.systemDefinedInd, '!!!'), COALESCE(t.aliquotLabelYn, 'N'), " +
			"COALESCE(t.noOfAliquotLabels, 0), COALESCE(t.slideLabelYn, 'N'), " +
			"COALESCE(t.noOfSlideLabels, 0), COALESCE(t.inhibitReportYn, 'N'), " +
			"t.testCode" +
			") " +
			"FROM RLTestCodeLangVW t " +
			"WHERE t.testCode = :vTestCode " +
			"AND t.sectionCode = :ndSectionCode " +
			"AND t.languageId = :languageId")
    TestCodeDto findTestDetails(@Param("vTestCode") String vTestCode,
                                @Param("ndSectionCode") String ndSectionCode,
                                @Param("languageId") String languageId);

	@Query("SELECT NEW com.order.dto.TestCodeDto( " +
			"t.longDesc, t.groupTestYn, COALESCE(t.promptResultYn, 'N'), " +
			"t.resultNameText, t.errorWarningFlag, t.referredTestYn, " +
			"t.seqNo, t.specimenTypeCode, t.numericResultYn, t.patientMarkerYn, " +
			"t.status, COALESCE(t.reflexTestYn, 'N'), t.status, " +
			"COALESCE(t.systemDefinedYn, 'N'), COALESCE(t.intervalTestYn, 'N'), " +
			"COALESCE(t.systemDefinedInd, '!!!'), COALESCE(t.aliquotLabelYn, 'N'), " +
			"COALESCE(t.noOfAliquotLabels, 0), COALESCE(t.slideLabelYn, 'N'), " +
			"COALESCE(t.noOfSlideLabels, 0), COALESCE(t.inhibitReportYn, 'N'), " +
			"t.testCode" +
			") " +
			"FROM RLTestCodeLangVW t " +
			"WHERE t.testCode IN :testCodes " +
			"AND t.sectionCode = :ndSectionCode " +
			"AND t.languageId = :languageId")
	List<TestCodeDto> findTestDetailsForCodesIn(@Param("testCodes") List<String> testCodes,
												@Param("ndSectionCode") String sectionCode,
												@Param("languageId") String languageId);


}
