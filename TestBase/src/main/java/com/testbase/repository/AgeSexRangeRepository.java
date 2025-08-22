package com.testbase.repository;

import com.testbase.model.AgeSexRange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface AgeSexRangeRepository extends JpaRepository<AgeSexRange, String> {

    @Query(value = " SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, low_value_normal)," +
        "                   NVL(PHYSICIAN_AGE_HIGH_VALUE, high_value_normal), " +
        "                   low_value_critical, high_value_critical " +
        "                   FROM RL_AGE_SEX_RANGE " +
        "                   WHERE TEST_CODE = :testCode " +
        "                            AND test_method_code = :testMethodCode " +
        "                            AND seq_no = :intervalSequenceNumber " +
        "                            AND SEX     = :sex        " +
        "                            AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS ", nativeQuery = true)
    Object[] getAgeRangeValuesForCriticalValueCheckN(@Param("testCode") String testCode,
                               @Param("testMethodCode") String testMethodCode,
                               @Param("intervalSequenceNumber") Long intervalSequenceNumber,
                               @Param("sex") String sex, @Param("age") String age);

    @Query(value = " SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, low_value_normal)," +
            "                  NVL(PHYSICIAN_AGE_HIGH_VALUE, high_value_normal), " +
            "                  low_value_critical, high_value_critical " +
            "                  FROM RL_AGE_SEX_RANGE " +
            "                  WHERE TEST_CODE = :testCode " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS", nativeQuery = true)
    Object[] getAgeRangeValuesWhenTestMethodCodeNull(@Param("testCode") String testCode,
                                                     @Param("sex") String sex,
                                                     @Param("age") String age);

    @Query(value = " SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, low_value_normal)," +
            "                  NVL(PHYSICIAN_AGE_HIGH_VALUE, high_value_normal), " +
            "                  low_value_critical, high_value_critical " +
            "                  FROM RL_AGE_SEX_RANGE " +
            "                  WHERE TEST_CODE = :testCode " +
            "                        AND test_method_code = :testMethodCode " +
            "                        AND seq_no = :intervalSequenceNumber " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS ", nativeQuery = true)
    Object[]  getAgeRangeValuesForCriticalValueCheckY(@Param("testCode") String testCode,
                                                     @Param("testMethodCode") String testMethodCode,
                                                     @Param("intervalSequenceNumber") Long intervalSequenceNumber,
                                                     @Param("sex") String sex, @Param("age") String age);

    @Query(value = " SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, low_value_normal)," +
            "                  NVL(PHYSICIAN_AGE_HIGH_VALUE, high_value_normal), " +
            "                  low_value_critical, high_value_critical  " +
            "                  FROM RL_AGE_SEX_RANGE " +
            "                  WHERE TEST_CODE = :testCode " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS", nativeQuery = true)
    Object[] getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(@Param("testCode") String testCode,
                                                                         @Param("sex") String sex,
                                                                         @Param("age") String age);

    @Query(value = """
    SELECT 
        a.LOW_VALUE_CRITICAL AS lowValueCritical,
        a.HIGH_VALUE_CRITICAL AS highValueCritical
    FROM 
        RL_AGE_SEX_RANGE a
    WHERE 
        a.TEST_CODE = :testCode
        AND a.SEX = :sex
        AND :age BETWEEN a.CALC_MIN_AGE_IN_DAYS AND a.CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    List<Map<String, Object>> findCriticalRange(@Param("testCode") String testCode, @Param("sex") String sex,
                                                @Param("age") String age);
}
