package com.emlis.common.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.emlis.common.dto.TestCodeDTO;
import com.emlis.common.dto.TestCodeInsertTestResultDto;
import com.emlis.common.dto.TextBlockYnDto;
import com.emlis.common.model.TestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for RL_TEST_CODE.
 */
@Repository
public interface TestCodeRepository extends JpaRepository<TestCode, String> {

	TestCode findByTestCode(String testCode);

	@Query("SELECT t.specimenReqd FROM TestCode t WHERE t.testCode IN :testCodes AND t.sectionCode = :sectionCode")
	List<String> findSpecimenRequiredByTestCodeAndSectionCode(@Param("testCodes") List<String> testCodes,
			@Param("sectionCode") String sectionCode);

	@Query(value = """
			    SELECT NVL(physician_low_value, low_value_normal) AS vAgeRangeLow,
			           NVL(physician_high_value, high_value_normal) AS vAgeRangeHigh
			    FROM RL_TEST_CODE
			    WHERE test_code = :testCode
			""", nativeQuery = true)
	Map<String, Object> getTestCodeDetails(@Param("testCode") String testCode);

	@Query(value = "SELECT LOW_VALUE_CRITICAL as lowValueCritical, HIGH_VALUE_CRITICAL as highValueCritical FROM RL_TEST_CODE rtc WHERE TEST_CODE = :testCode", nativeQuery = true)
	Map<String, Object> findCriticalValuesByTestCode(@Param("testCode") String testCode);	
	
	@Query(value = "SELECT NVL(PROFILE_YN, 'N') AS profileYn, NVL(ESSENTIAL_YN, 'N') AS essentialYn FROM RL_TEST_CODE WHERE TEST_CODE = :testCode", nativeQuery = true)
	Object[] findProfileAndEssentialYnByTestCode(@Param("testCode") String testCode);
	
	@Query(value = """
			SELECT NVL(group_test_yn, 'N'), NVL(inhibit_report_yn, 'N')
			FROM RL_TEST_CODE
			WHERE test_code = :testCode
			""", nativeQuery = true)
	Object[] findGroupTestAndInhibitYnByTestCode(@Param("testCode") String testCode);
	
	@Query(value = """
			SELECT NVL(CONFIDENTIAL_YN, 'N')
			FROM RL_TEST_CODE
			WHERE TEST_CODE = :testCode
			""", nativeQuery = true)
	String findConfidentialTestYnByTestCode(@Param("testCode") String testCode);

	@Query(value = """
			SELECT NVL(CULTURE_TEST_YN,'N') FROM RL_TEST_CODE WHERE TEST_CODE= :testCode
			""", nativeQuery = true)
	String findCultureTestYn(@Param("testCode") String testCode);
	

	@Query(value = "SELECT NVL(CONFIDENTIAL_YN,'N')  " +
			"      FROM RL_TEST_CODE WHERE TEST_CODE= :testCode " +
			"      AND SECTION_CODE = :sectionCode ", nativeQuery = true)
	Optional<String> findConfidentialYnByTestCodeAndSectionCode(@Param("testCode") String testCode,
																@Param("sectionCode") String sectionCode);

	@Query("SELECT t FROM TestCode t WHERE t.testCode = :lTestCode")
	TestCode findTestCodeByTestCode(@Param("lTestCode") String lTestCode);
	
	@Query(value = "SELECT NVL(PATIENT_MARKER_YN, 'N'), SEQ_NO FROM RL_TEST_CODE "
			+ "WHERE TEST_CODE = :testCode", nativeQuery = true)
	Object[] findPatientMarkerInfo(@Param("testCode") String testCode);
	
	@Query(value = """
			SELECT A.TEST_CODE, A.SEQ_NO, A.PATIENT_MARKER_YN, A.REFERRED_TEST_YN
			FROM RL_TEST_CODE A
			WHERE A.TEST_CODE IN (
			    SELECT TEST_CODE FROM RL_GROUP_TEST_DETAIL WHERE GROUP_TEST_CODE = :groupTestCode
			)
			""", nativeQuery = true)
	List<Object[]> findTestsByGroupTestCode(@Param("groupTestCode") String groupTestCode);
	
	@Query(value = """
			SELECT
			    NVL(group_test_yn, 'N') AS groupTestYn,
			    seq_no AS seqNo,
			    NVL(patient_marker_yn, 'N') AS patientMarker,
			    NVL(referred_test_yn, 'N') AS referredTestYn
			FROM RL_TEST_CODE
			WHERE test_code = :testCode
			""", nativeQuery = true)
	Object[] findTestDetailsByTestCode(@Param("testCode") String testCode);

	@Query("SELECT new com.emlis.common.dto.TestCodeDTO(" +
			"COALESCE(tc.groupTest, 'N'), COALESCE(tc.patientMarker, 'N'), " +
			"tc.seqNo, COALESCE(tc.referredTest, 'N'), COALESCE(tc.inhibitReport, 'N')) " +
			"FROM TestCode tc WHERE tc.testCode = :testCode")
	TestCodeDTO findTestCodeDetails(@Param("testCode") String testCode);

	@Query("SELECT COALESCE(r.reflexTest, 'N') FROM TestCode r WHERE r.testCode = :testCode")
	Optional<String> findReflexTestYn(@Param("testCode") String testCode);

	@Query("SELECT new com.emlis.common.dto.TestCodeInsertTestResultDto(a.testCode, a.seqNo, a.patientMarker, a.referredTest) " +
			"FROM TestCode a WHERE a.testCode IN " +
			"(SELECT g.id.testCode FROM RlGroupTestDetail g WHERE g.id.groupTestCode = :grpTestCd)")
	List<TestCodeInsertTestResultDto> findByGroupTestCode(@Param("grpTestCd") String grpTestCd);

	@Query("SELECT new com.emlis.common.dto.TextBlockYnDto(COALESCE(t.textBlock, 'N'), COALESCE(t.snomed, 'N')) FROM TestCode t WHERE t.testCode = :testCode")
	TextBlockYnDto findTextBlockYnByTestCode(@Param("testCode") String testCode);
	
	@Query(value = "SELECT NVL(PROFILE_YN, 'N') FROM RL_TEST_CODE WHERE TEST_CODE = :testCode", nativeQuery = true)
	String getProfileYnByTestCode(@Param("testCode") String testCode);

	@Query("""
                 SELECT COALESCE(r.intervalTest, 'N')
                 FROM TestCode r
                 WHERE r.testCode = :testCode
             """)
	String getIntervalTestYn(@Param("testCode") String testCode);

	@Query(value = """
			    SELECT COALESCE(TEXT_BLOCK_YN, 'N') 
			    FROM RL_TEST_CODE 
			    WHERE TEST_CODE = :testCode
			""", nativeQuery = true)
	String findTextBlockIsEnableByTestCode(@Param("testCode") String testCode);

	@Query("SELECT t.sectionCode FROM TestCode t WHERE t.testCode = :testCode")
	String findSectionCodeByTestCode(@Param("testCode") String testCode);

}
