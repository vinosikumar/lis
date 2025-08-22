package com.result.repository;

import com.result.model.RLResultLog;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RLResultLogRepository extends JpaRepository<RLResultLog, Long> {
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_RESULT_LOG " +
            "(USERID, PATIENT_ID, SPECIMEN_NO, GROUP_TEST_CODE, " +
            "TEST_CODE, SECTION_CODE, STATISTIC_IND, LOG_DATE_TIME, NUMERIC_PREFIX, " +
            "NUMERIC_RESULT, RESULT_COMMENT_CODE, RESULT_STATUS, " +
            "ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, " +
            "OPERATING_FACILITY_ID, " +
            "ADDED_AT_WS_NO, ADDED_FACILITY_ID, " +
            "MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
            "VALUES (:userId, :patientId, :specimenNo, :groupTestCode, " +
            ":testCode, :sectionCode, :statInd, SYSTIMESTAMP, :numericPrefix, " +
            ":numericResult, :resultComment, :resultStatus, " +
            ":userId, :userId, SYSTIMESTAMP, SYSTIMESTAMP, " +
            ":facilityId, " +
            ":wsNo, :facilityId, " +
            ":wsNo, :facilityId)",
            nativeQuery = true)
    void insertResultLog(
            @Param("patientId") String patientId,
            @Param("specimenNo") Long specimenNo,
            @Param("groupTestCode") String groupTestCode,
            @Param("testCode") String testCode,
            @Param("sectionCode") String sectionCode,
            @Param("statInd") String statInd,
            @Param("numericPrefix") String numericPrefix,
            @Param("numericResult") String numericResult,
            @Param("resultComment") String resultComment,
            @Param("resultStatus") String resultStatus,
            @Param("facilityId") String facilityId,
            @Param("wsNo") String wsNo,
            @Param("userId") String userId
    );
}
