package com.result.repository;

import com.result.model.RlWorkloadStatHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Repository
public interface RlWorkloadStatHdrRepository extends JpaRepository<RlWorkloadStatHdr, String> {
//    @Query(value = "SELECT COUNT(*) FROM RL_WORKLOAD_STAT_HDR WHERE OPERATING_FACILITY_ID = :facilityId AND TRANS_DATE = :transDate AND TEST_CODE = :testCode",nativeQuery = true)
//    int countByFacilityIdAndTransDateAndTestCode(
//            @Param("facilityId") String facilityId,
//            @Param("transDate") LocalDateTime transDate,
//            @Param("testCode") String testCode
//    );
//
//    @Modifying
//    @Transactional
//    @Query(value = "INSERT INTO RL_WORKLOAD_STAT_HDR (OPERATING_FACILITY_ID, TRANS_DATE, TEST_CODE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, ADDED_BY_ID, ADDED_DATE) " +
//            "VALUES (:facilityId, TRUNC(TO_TIMESTAMP(:transDate, 'YYYY-MM-DD HH24:MI:SS.FF')), :testCode, :wsNo, :facilityId, :userId, SYSTIMESTAMP)",
//            nativeQuery = true)
//    void insertWorkloadStatHdr(
//            @Param("facilityId") String facilityId,
//            @Param("transDate") String transDate,
//            @Param("testCode") String testCode,
//            @Param("wsNo") String wsNo,
//            @Param("userId") String userId
//    );

    @Query(value = "SELECT COUNT(1) FROM RL_WORKLOAD_STAT_HDR WHERE OPERATING_FACILITY_ID = :facilityId " +
            "AND TRUNC(TRANS_DATE) = TRUNC(TO_TIMESTAMP(:transDate, 'YYYY-MM-DD HH24:MI:SS.FF')) " +
            "AND TEST_CODE = :testCode",
            nativeQuery = true)
    int countByFacilityIdAndTransDateAndTestCode(
            @Param("facilityId") String facilityId,
            @Param("transDate") String transDate,
            @Param("testCode") String testCode
    );

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_WORKLOAD_STAT_HDR (OPERATING_FACILITY_ID, TRANS_DATE, TEST_CODE, ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID) " +
            "VALUES (:facilityId, TRUNC(TO_TIMESTAMP(:transDate, 'YYYY-MM-DD HH24:MI:SS.FF')), :testCode, :userId , SYSTIMESTAMP, :wsNo, :facilityId)",
            nativeQuery = true)
    void insertWorkloadStatHdr(
            @Param("facilityId") String facilityId,
            @Param("transDate") String transDate,
            @Param("testCode") String testCode,
            @Param("userId") String userId,
            @Param("wsNo") String wsNo

    );
}