package com.result.repository;


import com.result.dto.CriticalRangeDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlAgeSexRangeFacility;

import java.util.List;
import java.util.Map;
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

    @Query(value = """
        SELECT PHYSICIAN_AGE_LOW_VALUE, 
               PHYSICIAN_AGE_HIGH_VALUE,
        FROM RL_AGE_SEX_RANGE
        WHERE TEST_CODE = :testCode
          AND SEX = :sex
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Optional<Object[]> flfetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(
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


	@Query("""
			SELECT new map(r.lowValueCritical as lowValueCritical, r.highValueCritical as highValueCritical)
			FROM RlAgeSexRangeFacility r
			WHERE r.testCode = :testCode
			  AND r.operatingFacilityId = :facilityId
			  AND r.testMethodCode = :testMethodCode
			  AND r.seqNo = :seqNo
			  AND r.sex = :sex
			  AND :age BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays
			""")
	List<Map<String, Object>> findFacilityCriticalRange(@Param("testCode") String testCode,
			@Param("facilityId") String facilityId, @Param("testMethodCode") String testMethodCode,
			@Param("seqNo") int seqNo, @Param("sex") String sex, @Param("age") int age);

	@Query("""
			SELECT new map(
			    r.lowValueCritical as lowValueCritical,
			    r.highValueCritical as highValueCritical
			)
			FROM RlAgeSexRangeFacility r
			WHERE r.testCode = :testCode
			  AND r.operatingFacilityId = :facilityId
			  AND r.sex = :sex
			  AND :age BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays
			""")
	List<Map<String, Object>> findCriticalRangeWithoutTestMethodCode(@Param("testCode") String testCode,
			@Param("facilityId") String facilityId, @Param("sex") String sex, @Param("age") int age);

	@Query("SELECT r FROM RlAgeSexRangeFacility r " +
			"WHERE r.testCode = :testCode " +
			"AND r.operatingFacilityId = :facilityId " +
			"AND r.testMethodCode = :testMethodCode " +
			"AND r.seqNo = :seqNo " +
			"AND r.sex = :sex " +
			"AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
	Optional<RlAgeSexRangeFacility> findRangeValuesByTestDetailsAndAge(
			@Param("testCode") String testCode,
			@Param("facilityId") String facilityId,
			@Param("testMethodCode") String testMethodCode,
			@Param("seqNo") int seqNo,
			@Param("sex") String sex,
			@Param("ageInDays") Integer ageInDays);

	@Query("SELECT r.lowValueNormal, r.highValueNormal " +
			"FROM RlAgeSexRangeFacility r " +
			"WHERE r.testCode = :testCode " +
			"AND r.operatingFacilityId = :facilityId " +
			"AND r.sex = :sex " +
			"AND :age BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
	Optional<Object[]> findNormalRangeValues(@Param("testCode") String testCode,
											 @Param("facilityId") String facilityId,
											 @Param("sex") String sex,
											 @Param("age") Integer age);

}
