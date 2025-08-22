package com.result.repository;

import com.result.model.RlWorkloadStatDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RlWorkloadStatDtlRepository extends JpaRepository<RlWorkloadStatDtl, String> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO RL_WORKLOAD_STAT_DTL (OPERATING_FACILITY_ID, TRANS_DATE, TEST_CODE, WORK_UNIT_ADD_FACTOR, SOURCE_CODE, SOURCE_TYPE, " +
            "ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID) " +
            "VALUES (:facilityId, TRUNC(TO_TIMESTAMP(:transDate, 'YYYY-MM-DD HH24:MI:SS.FF')), :testCode, :workCount, :sourceCode, :sourceType, " +
            ":userId, SYSTIMESTAMP, :wsNo, :facilityId)",
            nativeQuery = true)
    void insertWorkloadStatDtl(
            @Param("facilityId") String facilityId,
            @Param("transDate") String transDate,
            @Param("testCode") String testCode,
            @Param("workCount") Integer workCount,
            @Param("sourceCode") String sourceCode,
            @Param("sourceType") String sourceType,
            @Param("userId") String userId,
            @Param("wsNo") String wsNo
    );
}