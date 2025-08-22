package com.result.repository;

import com.result.model.RlPatientMarkers;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RlPatientMarkersRepository extends JpaRepository<RlPatientMarkers, Long> {

    @Query("SELECT r FROM RlPatientMarkers r WHERE r.patientId = :patientId AND r.testCode = :testCode AND COALESCE(r.resultTypeInd, 'NM') = 'NM'")
    Optional<RlPatientMarkers> findForUpdateNM(@Param("patientId") String patientId, @Param("testCode") String testCode);

    @Query("SELECT r FROM RlPatientMarkers r WHERE r.patientId = :patientId AND r.testCode = :testCode AND COALESCE(r.resultTypeInd, 'NM') = 'RC'")
    Optional<RlPatientMarkers> findForUpdateRC(@Param("patientId") String patientId, @Param("testCode") String testCode);
    void deleteByPatientIdAndTestCodeAndResultTypeInd(String patientId, String testCode, String resultTypeInd);
    
    @Query(value = "SELECT COUNT(1) FROM RL_PATIENT_MARKERS " +
            "WHERE PATIENT_ID = :patientId " +
            "AND TEST_CODE = :testCode " +
            "AND NVL(RESULT_TYPE_IND, 'NM') = 'NM'", nativeQuery = true)
	int countByPatientIdAndTestCode(@Param("patientId") String patientId, @Param("testCode") String testCode);

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_PATIENT_MARKERS "
			+ "(PATIENT_ID, TEST_CODE, RESULT_TYPE_IND, ADDED_BY_ID, MODIFIED_BY_ID, "
			+ " ADDED_DATE, MODIFIED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, "
			+ " MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) "
			+ "VALUES (:patientId, :testCode, 'NM', :userId, :userId, SYSDATE, SYSDATE, "
			+ " :wsNo, :facilityId, :wsNo, :facilityId)", nativeQuery = true)
	void insertPatientMarker(@Param("patientId") String patientId, @Param("testCode") String testCode,
			@Param("userId") String userId, @Param("wsNo") String wsNo, @Param("facilityId") String facilityId);
	
	@Query(value = "SELECT COUNT(1) FROM RL_PATIENT_MARKERS " + "WHERE PATIENT_ID = :patientId "
			+ "AND TEST_CODE = :testCode " + "AND NVL(RESULT_TYPE_IND, 'NM') = 'RC'", nativeQuery = true)
	int countByPatientIdAndTestCodeForRC(@Param("patientId") String patientId, @Param("testCode") String testCode);
	
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_PATIENT_MARKERS " +
                   "(PATIENT_ID, TEST_CODE, RESULT_TYPE_IND, ADDED_BY_ID, MODIFIED_BY_ID, " +
                   "ADDED_DATE, MODIFIED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, " +
                   "MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
                   "VALUES (:patientId, :testCode, 'RC', :userId, :userId, SYSDATE, SYSDATE, " +
                   ":wsNo, :facilityId, :wsNo, :facilityId)", 
           nativeQuery = true)
    void insertPatientMarkerRc(@Param("patientId") String patientId,
                             @Param("testCode") String testCode,
                             @Param("userId") String userId,
                             @Param("wsNo") String wsNo,
                             @Param("facilityId") String facilityId);

	@Query(value = "SELECT COUNT(*) FROM RL_PATIENT_MARKERS WHERE PATIENT_ID = :patientId", nativeQuery = true)
	long countByPatientId(@Param("patientId") String patientId);


	@Modifying
	@Transactional
	@Query(value = """
        INSERT INTO RL_PATIENT_MARKERS(
            PATIENT_ID, TEST_CODE, RESULT_TYPE_IND, TEST_RESULT,
            NUMERIC_PREFIX, RESULT_DATE_TIME, PREV_DELTA_RESULT,
            ADDED_BY_ID, ADDED_DATE,
            MODIFIED_BY_ID, MODIFIED_DATE, ADDED_AT_WS_NO,
            MODIFIED_AT_WS_NO, ADDED_FACILITY_ID, MODIFIED_FACILITY_ID,
            REQUEST_DATE_TIME, SPECIMEN_NO, OPERATING_FACILITY_ID)
        VALUES (
            :patientId, :testCode, 'NM', :numericResult,
            :numericPrefix, SYSDATE, NULL,
            :userId, SYSDATE,
            :userId, SYSDATE, :wsNo,
            :wsNo, :facilityId, :facilityId,
            :requestDateTime, :specimenNo, :facilityId)
        """, nativeQuery = true)
	void insertPatientMarkerNM(
			@Param("patientId") String patientId,
			@Param("testCode") String testCode,
			@Param("numericResult") String numericResult,
			@Param("numericPrefix") String numericPrefix,
			@Param("userId") String userId,
			@Param("wsNo") String wsNo,
			@Param("facilityId") String facilityId,
			@Param("requestDateTime") LocalDateTime requestDateTime,
			@Param("specimenNo") String specimenNo
	);

	@Modifying
	@Transactional
	@Query(value = """
        INSERT INTO RL_PATIENT_MARKERS (
            PATIENT_ID, TEST_CODE, RESULT_TYPE_IND,
            RESULT_COMMENT_CODE1, RESULT_COMMENT_DESC1, RESULT_DATE_TIME,
            PREV_DELTA_RESULT, ADDED_BY_ID, ADDED_DATE, MODIFIED_BY_ID, MODIFIED_DATE,
            ADDED_AT_WS_NO, MODIFIED_AT_WS_NO, ADDED_FACILITY_ID,
            MODIFIED_FACILITY_ID, REQUEST_DATE_TIME, SPECIMEN_NO,
            OPERATING_FACILITY_ID
        ) VALUES (
            :patientId, :testCode, 'RC',
            :resultCommentCode, :resultCommentDesc, SYSDATE,
            NULL, :user, SYSDATE, :user, SYSDATE,
            :wsNo, :wsNo, :facilityId,
            :facilityId, :reqDateTime, :specimenNo,
            :facilityId
        )
        """, nativeQuery = true)
	void insertCommentResultRecord(
			@Param("patientId") String patientId,
			@Param("testCode") String testCode,
			@Param("resultCommentCode") String resultCommentCode,
			@Param("resultCommentDesc") String resultCommentDesc,
			@Param("user") String user,
			@Param("wsNo") String wsNo,
			@Param("facilityId") String facilityId,
			@Param("reqDateTime") LocalDateTime reqDateTime,
			@Param("specimenNo") String specimenNo
	);
}

