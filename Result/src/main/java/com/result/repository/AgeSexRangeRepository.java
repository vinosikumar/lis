package com.result.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.AgeSexRange;

public interface AgeSexRangeRepository extends JpaRepository<AgeSexRange, String> {

    @Query(value = "SELECT PHYSICIAN_AGE_LOW_VALUE, PHYSICIAN_AGE_HIGH_VALUE , " +
            "                                      low_value_critical, high_value_critical " +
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

    @Query(value = "SELECT PHYSICIAN_AGE_LOW_VALUE , PHYSICIAN_AGE_HIGH_VALUE, " +
            "                                      low_value_critical, high_value_critical " +
            "                  FROM RL_AGE_SEX_RANGE " +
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
    
	@Query("""
			    SELECT a.lowValueCritical as lowValueCritical, a.highValueCritical as highValueCritical
			    FROM AgeSexRange a
			    WHERE a.testCode = :testCode
			      AND a.testMethodCode = :testMethodCode
			      AND a.seqNo = :seqNo
			      AND a.sex = :sex
			      AND :age BETWEEN a.calcMinAgeInDays AND a.calcMaxAgeInDays
			""")
	List<Object[]> findCriticalRange(@Param("testCode") String testCode, @Param("testMethodCode") String testMethodCode,
			@Param("seqNo") int seqNo, @Param("sex") String sex, @Param("age") int age);

	@Query("""
			SELECT new map(a.lowValueCritical as lowValueCritical, a.highValueCritical as highValueCritical)
			FROM AgeSexRange a
			WHERE a.testCode = :testCode
			  AND a.sex = :sex
			  AND :age BETWEEN a.calcMinAgeInDays AND a.calcMaxAgeInDays
			""")
	List<Map<String, Object>> findCriticalRange(@Param("testCode") String testCode, @Param("sex") String sex,
			@Param("age") int age);

	@Query(value = """
			SELECT COUNT(*)
			FROM SM_SITE_PARAM A
			JOIN SM_FUNCTION_CONTROL B ON A.CUSTOMER_ID = B.SITE_ID
			WHERE B.MODULE_ID = 'RL'
			  AND B.FUNCTIONALITY_ID = 'RL_AGE_SEX_RANGE_FACI'
			""", nativeQuery = true)
	int countNewAgeSexRangeFunction();
}
