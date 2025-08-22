package com.testbase.repository;


import com.testbase.model.RlAgeSexRangeFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RlAgeSexRangeFacilityRepository extends JpaRepository<RlAgeSexRangeFacility, String> {

    @Query(value = """
        SELECT PHYSICIAN_AGE_LOW_VALUE,
               PHYSICIAN_AGE_HIGH_VALUE, 
               LOW_VALUE_CRITICAL, 
               HIGH_VALUE_CRITICAL,
        FROM RL_AGE_SEX_RANGE_FACILITY
        WHERE TEST_CODE = :testCode
          AND OPERATING_FACILITY_ID = :facilityId
          AND TEST_METHOD_CODE = :testMethodCode
          AND SEQ_NO = :intervalSeqNo
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Object[] fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
            @Param("testCode") String testCode,
            @Param("facilityId") String facilityId,
            @Param("testMethodCode") String testMethodCode,
            @Param("intervalSeqNo") Long intervalSeqNo,
            @Param("sex") String sex,
            @Param("age") String age
    );

    @Query(value = """
        SELECT PHYSICIAN_AGE_LOW_VALUE, 
               PHYSICIAN_AGE_HIGH_VALUE,
               LOW_VALUE_CRITICAL, 
               HIGH_VALUE_CRITICAL,
        FROM RL_AGE_SEX_RANGE
        WHERE TEST_CODE = :testCode
          AND TEST_METHOD_CODE = :testMethodCode
          AND SEQ_NO = :intervalSeqNo
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Optional<Object[]> fetchAgeSexRangeDataWhenNoDataFound(
            @Param("testCode") String testCode,
            @Param("testMethodCode") String testMethodCode,
            @Param("intervalSeqNo") Long intervalSeqNo,
            @Param("sex") String sex,
            @Param("age") String age
    );

    @Query(value = """
        SELECT PHYSICIAN_AGE_LOW_VALUE,
               PHYSICIAN_AGE_HIGH_VALUE,
               LOW_VALUE_CRITICAL, 
               HIGH_VALUE_CRITICAL, 
        FROM RL_AGE_SEX_RANGE_FACILITY
        WHERE TEST_CODE = :testCode
          AND OPERATING_FACILITY_ID = :facilityId
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Object[] fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
            @Param("testCode") String testCode,
            @Param("facilityId") String facilityId,
            @Param("sex") String sex,
            @Param("age") String age
    );

    @Query(value = """
        SELECT PHYSICIAN_AGE_LOW_VALUE, 
               PHYSICIAN_AGE_HIGH_VALUE,
               LOW_VALUE_CRITICAL, 
               HIGH_VALUE_CRITICAL
        FROM RL_AGE_SEX_RANGE
        WHERE TEST_CODE = :testCode
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Object[] fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(
            @Param("testCode") String testCode,
            @Param("sex") String sex,
            @Param("age") String age
    );



}

