package com.first_review.repository;

import com.first_review.dto.CriticalRangeDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.first_review.model.RlAgeSexRangeFacility;

import java.util.Optional;

@Repository
public interface RlAgeSexRangeFacilityRepository extends JpaRepository<RlAgeSexRangeFacility, String> {

    @Query(value = """
        SELECT PHYSICIAN_AGE_LOW_VALUE,
               PHYSICIAN_AGE_HIGH_VALUE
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
        FROM RL_AGE_SEX_RANGE
        WHERE TEST_CODE = :testCode
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
   Optional<Object[]> fetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(
            @Param("testCode") String testCode,
            @Param("sex") String sex,
            @Param("age") String age
    );

    @Query(value = """
    SELECT NVL(LOW_VALUE_CRITICAL, :defaultLow) AS lowValueCritical, NVL(HIGH_VALUE_CRITICAL, :defaultHigh) AS highValueCritical
    FROM RL_AGE_SEX_RANGE_FACILITY
    WHERE TEST_CODE = :testCode
      AND FACILITY_ID = :facilityId
      AND TEST_METHOD_CODE = :testMethodCode
      AND SEQ_NO = :intervalSeqNo
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
      AND LOW_VALUE_CRITICAL IS NOT NULL
      AND HIGH_VALUE_CRITICAL IS NOT NULL
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithDefaultsByTestMethod(@Param("testCode") String testCode,
                                                            @Param("facilityId") String facilityId,
                                                            @Param("testMethodCode") String testMethodCode,
                                                            @Param("intervalSeqNo") Integer intervalSeqNo,
                                                            @Param("sex") String sex,
                                                            @Param("ageInDays") Integer ageInDays,
                                                            @Param("defaultLow") Double defaultLow,
                                                            @Param("defaultHigh") Double defaultHigh);

    @Query(value = """
    SELECT NVL(LOW_VALUE_CRITICAL, :defaultLow) AS lowValueCritical, NVL(HIGH_VALUE_CRITICAL, :defaultHigh) AS highValueCritical
    FROM RL_AGE_SEX_RANGE_FACILITY
    WHERE TEST_CODE = :testCode
      AND FACILITY_ID = :facilityId
      AND TEST_METHOD_CODE IS NULL
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
      AND LOW_VALUE_CRITICAL IS NOT NULL
      AND HIGH_VALUE_CRITICAL IS NOT NULL
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithDefaultsWithoutTestMethod(@Param("testCode") String testCode,
                                                                 @Param("facilityId") String facilityId,
                                                                 @Param("sex") String sex,
                                                                 @Param("ageInDays") Integer ageInDays,
                                                                 @Param("defaultLow") Double defaultLow,
                                                                 @Param("defaultHigh") Double defaultHigh);

    @Query(value = """
    SELECT LOW_VALUE_CRITICAL AS lowValueCritical, HIGH_VALUE_CRITICAL AS highValueCritical
    FROM RL_AGE_SEX_RANGE_FACILITY
    WHERE TEST_CODE = :testCode
      AND FACILITY_ID = :facilityId
      AND TEST_METHOD_CODE = :testMethodCode
      AND SEQ_NO = :intervalSeqNo
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithoutDefaultsByTestMethod(@Param("testCode") String testCode,
                                                               @Param("facilityId") String facilityId,
                                                               @Param("testMethodCode") String testMethodCode,
                                                               @Param("intervalSeqNo") Integer intervalSeqNo,
                                                               @Param("sex") String sex,
                                                               @Param("ageInDays") Integer ageInDays);

    @Query(value = """
    SELECT LOW_VALUE_CRITICAL AS lowValueCritical, HIGH_VALUE_CRITICAL AS highValueCritical
    FROM RL_AGE_SEX_RANGE_FACILITY
    WHERE TEST_CODE = :testCode
      AND FACILITY_ID = :facilityId
      AND TEST_METHOD_CODE IS NULL
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithoutDefaultsWithoutTestMethod(@Param("testCode") String testCode,
                                                                    @Param("facilityId") String facilityId,
                                                                    @Param("sex") String sex,
                                                                    @Param("ageInDays") Integer ageInDays);




}

