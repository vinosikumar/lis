package com.registration.repository;


import com.registration.dto.TestCodeDto;
import com.registration.dto.TestCodeLangDTO;
import com.registration.model.RLTestCodeLangVW;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface RLTestCodeLangVWRepository extends JpaRepository<RLTestCodeLangVW, Long> {

	@Query("SELECT new com.registration.dto.TestCodeLangDTO(" +
			"t.longDesc, t.groupTestYn, COALESCE(t.promptResultYn, 'N'), " +
			"t.resultNameText, t.errorWarningFlag, t.referredTestYn, t.seqNo, " +
			"t.specimenTypeCode, t.numericResultYn, t.patientMarkerYn, " +
			"t.status, COALESCE(t.reflexTestYn, 'N'), t.status, " +
			"COALESCE(t.systemDefinedYn, 'N'), COALESCE(t.intervalTestYn, 'N'), " +
			"COALESCE(t.systemDefinedInd, '!!!'), COALESCE(t.aliquotLabelYn, 'N'), " +
			"COALESCE(t.noOfAliquotLabels, 0), COALESCE(t.slideLabelYn, 'N'), " +
			"COALESCE(t.noOfSlideLabels, 0), COALESCE(t.inhibitReportYn, 'N')) " +
			"FROM RLTestCodeLangVW t " +
			"WHERE t.testCode = :testCode " +
			"AND t.sectionCode = :sectionCode " +
			"AND t.languageId = :languageId")
	Optional<TestCodeLangDTO> findTestCodeDetails(
			@Param("testCode") String testCode,
			@Param("sectionCode") String sectionCode,
			@Param("languageId") String languageId
	);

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
	String getVStatus(@Param("specimenNo") String specimenNo,
					  @Param("facilityId") String facilityId);

    @Query(value = "SELECT LONG_DESC, GROUP_TEST_YN, NVL(PROMPT_RESULT_YN,'N'), " +
        "RESULT_NAME_TEXT, ERROR_WARNING_FLAG, REFERRED_TEST_YN, " +
        "SEQ_NO, SPECIMEN_TYPE_CODE, NUMERIC_RESULT_YN, PATIENT_MARKER_YN, " +
        "STATUS, NVL(REFLEX_TEST_YN, 'N'), STATUS, " +
        "NVL(SYSTEM_DEFINED_YN,'N'), NVL(INTERVAL_TEST_YN, 'N'), " +
        "NVL(SYSTEM_DEFINED_IND,'!!!'), NVL(ALIQUOT_LABEL_YN,'N'), " +
        "NVL(NO_OF_ALIQUOT_LABELS,0), NVL(SLIDE_LABEL_YN,'N'), " +
        "NVL(NO_OF_SLIDE_LABELS,0), NVL(INHIBIT_REPORT_YN, 'N') " +
        "FROM RL_TEST_CODE_LANG_VW " +
        "WHERE TEST_CODE = :vTestCode " +
        "AND SECTION_CODE = :ndSectionCode " +
        "AND LANGUAGE_ID = :languageId",
        nativeQuery = true)
    List<Object[]> findTestDetailsNative(@Param("vTestCode") String vTestCode,
        @Param("ndSectionCode") String ndSectionCode,
        @Param("languageId") String languageId);

    /**
     * Finds the PROMPT_RESULT_YN value for the given test code, section code, and language ID.
     *
     * @param testCode    the test code
     * @param sectionCode the section code
     * @param languageId  the language ID
     * @return an Optional containing PROMPT_RESULT_YN
     */
    Optional<RLTestCodeLangVW> findByTestCodeAndSectionCodeAndLanguageId(
            String testCode, String sectionCode, String languageId
    );

	@Query("SELECT NEW com.registration.dto.TestCodeDto( " +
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
}
