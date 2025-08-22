package com.first_review.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.first_review.model.AgeSexRange;

public interface AgeSexRangeRepository extends JpaRepository<AgeSexRange, String> {

    @Query(value = "SELECT PHYSICIAN_AGE_LOW_VALUE, PHYSICIAN_AGE_HIGH_VALUE , " +
            "                  FROM RL_AGE_SEX_RANGE " +
            "                  WHERE TEST_CODE = :testCode " +
            "                              AND test_method_code = :testMethodCode " +
            "                              AND seq_no = :intervalSequenceNumber " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS ", nativeQuery = true)
    Object[] getAgeRangeValuesForCriticalValueCheckN(@Param("testCode") String testCode,
                                                     @Param("testMethodCode") String testMethodCode,
                                                     @Param("intervalSequenceNumber") Long intervalSequenceNumber,
                                                     @Param("sex") String sex, @Param("age") String age);

    @Query(value = "SELECT PHYSICIAN_AGE_LOW_VALUE , PHYSICIAN_AGE_HIGH_VALUE, "
            +

            "                  WHERE TEST_CODE = :testCode " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS", nativeQuery = true)
    Object[] getAgeRangeValuesWhenTestMethodCodeNull(@Param("testCode") String testCode,
                                                     @Param("sex") String sex,
                                                     @Param("age") String age);

    @Query(value = "  SELECT PHYSICIAN_AGE_LOW_VALUE, PHYSICIAN_AGE_HIGH_VALUE, " +
            "                                  low_value_critical, high_value_critical " +
            "                  FROM RL_AGE_SEX_RANGE " +
            "                  WHERE TEST_CODE = :testCode " +
            "                              AND test_method_code = :testMethodCode " +
            "                              AND seq_no = :intervalSequenceNumber " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS ", nativeQuery = true)
    Object[]  getAgeRangeValuesForCriticalValueCheckY(@Param("testCode") String testCode,
                                                      @Param("testMethodCode") String testMethodCode,
                                                      @Param("intervalSequenceNumber") Long intervalSequenceNumber,
                                                      @Param("sex") String sex, @Param("age") String age);

    @Query(value = "SELECT PHYSICIAN_AGE_LOW_VALUE, PHYSICIAN_AGE_HIGH_VALUE, " +
            "                                      low_value_critical, high_value_critical  " +
            "                  FROM RL_AGE_SEX_RANGE " +
            "                  WHERE TEST_CODE = :testCode " +
            "                        AND SEX     = :sex        " +
            "                        AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS", nativeQuery = true)
    Object[] getAgeRangeValuesForCriticalValueCheckYWhenTestMethodCodeNull(@Param("testCode") String testCode,
                                                                           @Param("sex") String sex,
                                                                           @Param("age") String age);


}
