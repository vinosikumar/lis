package com.result.repository;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.result.model.RLSmsNotiCres;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SmsNotiCresRepository extends JpaRepository<RLSmsNotiCres, Long> {

	@Query(value = "SELECT COUNT(*) AS count, MAX(RELEASED_DATE_TIME) AS releasedDate " + "FROM RL_SMS_NOTI_CRES "
			+ "WHERE OPERATING_FACILITY_ID = :facilityId " + "  AND TEST_CODE = :testCode "
			+ "  AND ENCOUNTER_ID = :encounterId " + "  AND PATIENT_ID = :patientId ", nativeQuery = true)
	List<Object[]> getCountAndReleasedDate(String facilityId, String testCode, String encounterId, String patientId);

	@Query(value = "SELECT COUNT(*), MAX(RELEASED_DATE_TIME) FROM RL_SMS_NOTI_CRES WHERE OPERATING_FACILITY_ID = :facilityId AND TEST_CODE = :testCode AND ENCOUNTER_ID = :encounterId AND PATIENT_ID = :patientId", nativeQuery = true)
	Object[] countByFacilityIdAndTestCodeAndEncounterIdAndPatientId(@Param("facilityId") String facilityId, @Param("testCode") String testCode, @Param("encounterId") String encounterId, @Param("patientId") String patientId);

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_SMS_NOTI_CRES " +
			"(OPERATING_FACILITY_ID, PRACTITIONER_ID, PATIENT_NAME, PATIENT_ID, " +
			"SOURCE_TYPE, SOURCE_CODE, ENCOUNTER_ID, SECTION_CODE, SPECIMEN_NO, " +
			"RELEASED_DATE_TIME, TEST_CODE, NUMERIC_RESULT, TEST_UNITS, " +
			"ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, " +
			"MODIFIED_BY_ID, MODIFIED_DATE, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
			"VALUES (:facilityId, :practitionerId, :patientName, :patientId, " +
			":sourceType, :sourceCode, :encounterId, :sectionCode, :specimenNo, " +
			":releasedDate, :testCode, :numericResult, :testUnits, " +
			":userId, SYSTIMESTAMP, :wsNo, :facilityId, " +
			":userId, SYSTIMESTAMP, :wsNo, :facilityId)",
			nativeQuery = true)
	void insertSmsNotiCres(
			@Param("facilityId") String facilityId,
			@Param("practitionerId") String practitionerId,
			@Param("patientName") String patientName,
			@Param("patientId") String patientId,
			@Param("sourceType") String sourceType,
			@Param("sourceCode") String sourceCode,
			@Param("encounterId") String encounterId,
			@Param("sectionCode") String sectionCode,
			@Param("specimenNo") String specimenNo,
			@Param("releasedDate") LocalDateTime releasedDate,
			@Param("testCode") String testCode,
			@Param("numericResult") String numericResult,
			@Param("testUnits") String testUnits,
			@Param("userId") String userId,
			@Param("wsNo") String wsNo
	);
}
