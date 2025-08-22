package com.registration.repository;

import com.registration.dto.IntervalTestSpecimenDTO;
import com.registration.dto.IntervalTestTempDTO;
import com.registration.model.RlIntervalTestTemp;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Repository
  public interface RlIntervalTestTempRepository extends JpaRepository<RlIntervalTestTemp, Long> {

  @Query(value = """
    SELECT * FROM RL_INTERVAL_TEST_TEMP
    WHERE OPERATING_FACILITY_ID = :facilityId
      AND USER_ID = :userId
      AND SESSION_ID = USERENV('SESSIONID')
    ORDER BY TEST_CODE
    """, nativeQuery = true)
  List<RlIntervalTestTemp> getIntervalTest(@Param("facilityId") String facilityId,
                                           @Param("userId") String userId);


  @Modifying
  @Transactional
  @Query(value = "INSERT INTO RL_INTERVAL_TEST_TEMP " +
          "(OPERATING_FACILITY_ID, USER_ID, SESSION_ID, GROUP_TEST_CODE, TEST_CODE, " +
          "SPECIMEN_NO, COLLECTION_DATE_TIME, SEQ_NO, TO_BE_CANCELLED_YN) " +
          "VALUES (:facilityId, :userId, USERENV('SESSIONID'), :groupTestCode, :testCode, " +
          ":specimenNo, :collectionDateTime, :seqNo, :toBeCancelledYn)",
          nativeQuery = true)
  void insertIntervalTestTemp(@Param("facilityId") String facilityId,
                              @Param("userId") String userId,
                              @Param("groupTestCode") String groupTestCode,
                              @Param("testCode") String testCode,
                              @Param("specimenNo") String specimenNo,
                              @Param("collectionDateTime") LocalDateTime collectionDateTime,
                              @Param("seqNo") int seqNo,
                              @Param("toBeCancelledYn") String toBeCancelledYn);


  @Transactional
  @Modifying
  @Query(value = """
    DELETE FROM RL_INTERVAL_TEST_TEMP
    WHERE OPERATING_FACILITY_ID = :facilityId
      AND USER_ID = :userId
      AND SESSION_ID = USERENV('SESSIONID')
      AND (:testCode IS NULL OR TEST_CODE = :testCode)
    """, nativeQuery = true)
  int deleteIntervalTestTemp(@Param("facilityId") String facilityId,
                             @Param("userId") String userId,
                             @Param("testCode") String testCode);


  @Query(value = "DELETE FROM RL_INTERVAL_TEST_TEMP " +
          "                WHERE OPERATING_FACILITY_ID = :facilityId" +
          "                AND user_id = :userId" +
          "                AND session_id = USERENV('sessionid') ", nativeQuery = true)

  void deleteRecordPostFormsCommit(@Param("facilityId")String facilityId,
                                  @Param("userId") String userId);


  @Query("SELECT new com.registration.dto.IntervalTestTempDTO(" +
      "itt.groupTestCode, itt.testCode, itt.specimenNo, itt.collectionDateTime) " +
      "FROM RlIntervalTestTemp itt " +
      "WHERE itt.operatingFacilityId = :facilityId " +
      "AND itt.userId = :userId " +
      "AND itt.specimenNo IS NULL " +
      "ORDER BY itt.specimenNo, itt.groupTestCode, itt.testCode, itt.seqNo")
  List<IntervalTestTempDTO> findIntervalTestTempRecords(
      @Param("facilityId") String facilityId,
      @Param("userId") String userId
  );

  @Query("SELECT 'X' " +
      "FROM RlIntervalTestTemp r " +
      "WHERE r.id = :rowId")
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  String findAndLockByRowId(@Param("rowId") Long rowId);

  @Modifying
  @Transactional
  @Query("UPDATE RlIntervalTestTemp r " +
      "SET r.specimenNo = :specimenNo " +
      "WHERE r.collectionDateTime = :collectionDateTime")
  void updateSpecimenNo(@Param("specimenNo") Long specimenNo, @Param("collectionDateTime") LocalDateTime collectionDateTime);



  @Modifying
  @Transactional
  @Query("UPDATE RlIntervalTestTemp r " +
      "SET r.toBeCancelledYn = 'Y' " +
      "WHERE r.operatingFacilityId = :facilityId " +
      "AND r.userId = FUNCTION('USER') " +
      "AND r.sessionId = FUNCTION('USERENV', 'SESSIONID') " +
      "AND r.testCode = :testCode")
  void updateTestTempTable(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

  @Modifying
  @Transactional
  @Query("DELETE FROM RlIntervalTestTemp r " +
      "WHERE r.operatingFacilityId = :facilityId " +
      "AND r.userId = FUNCTION('USER') " +
      "AND r.sessionId = FUNCTION('USERENV', 'SESSIONID') " +
      "AND r.testCode = :testCode")
  void deleteTestTempTable(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

  @Query(value = """
    SELECT 
        B.specimen_no,
        B.interval_test_specimen_no,
        B.group_test_code,
        B.test_code,
        NVL(B.specimen_collect_date_time, (:specColltdDateTime + 
            DECODE(A.duration_unit, 
                   'MTS', (A.duration_for_next_specs/ (24*60)),
                   'HRS', (A.duration_for_next_specs/(24)),
                   'DYS', A.duration_for_next_specs, 0)
        )),
        B.seq_no
    FROM rl_interval_test_desc A
    JOIN rl_interval_test_specimens B
        ON B.test_code = A.test_code AND A.seq_no = B.seq_no
    WHERE B.interval_test_specimen_no = :specimenNo
      AND B.operating_facility_id = :facilityId
    """, nativeQuery = true)
  List<Object[]> findIntervalTestSpecimensRaw(
          @Param("specimenNo") Long specimenNo,
          @Param("facilityId") String facilityId,
          @Param("specColltdDateTime") LocalDateTime specColltdDateTime);

  @Query(value = """
        SELECT COUNT(*)
        FROM RL_INTERVAL_TEST_TEMP
        WHERE OPERATING_FACILITY_ID = :facilityId
          AND USER_ID = :userId
          AND SPECIMEN_NO = :specimenNo
        """, nativeQuery = true)
  int countTempRecords(@Param("facilityId") String facilityId, @Param("specimenNo") Long specimenNo, String userId);

  @Modifying
  @Transactional
  @Query(value = """
        INSERT INTO RL_INTERVAL_TEST_TEMP (
            operating_facility_id, user_id, session_id, test_code, group_test_code,
            specimen_no, collection_date_time, seq_no, to_be_cancelled_yn
        ) VALUES (
            :facilityId, :userId, SYS_CONTEXT('USERENV', 'SESSIONID'), :testCode, :groupTestCode,
            :specimenNo, :collectDateTime, :seqNo, 'N'
        )
        """, nativeQuery = true)
  void insertIntoTemp(@Param("facilityId") String facilityId,
                      @Param("userId") String userId,
                      @Param("testCode") String testCode,
                      @Param("groupTestCode") String groupTestCode,
                      @Param("specimenNo") Long specimenNo,
                      @Param("collectDateTime") LocalDateTime collectDateTime,
                      @Param("seqNo") Integer seqNo);
}