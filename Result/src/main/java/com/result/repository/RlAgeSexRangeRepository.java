package com.result.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.result.dto.CriticalRangeDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.result.model.RlAgeSexRange;

public interface RlAgeSexRangeRepository extends JpaRepository<RlAgeSexRange, String> {
	
//	
//	//Working
//
//	@Query("SELECT " + "COALESCE(r.PHYSICIAN_AGE_LOW_VALUE, r.LOW_VALUE_NORMAL) AS lowValueNormal, "
//			+ "COALESCE(r.PHYSICIAN_AGE_HIGH_VALUE, r.HIGH_VALUE_NORMAL) AS highValueNormal, "
//			+ "COALESCE(r.LOW_VALUE_CRITICAL, :lowValueCritical) AS lowValueCritical, "
//			+ "COALESCE(r.HIGH_VALUE_CRITICAL, :highValueCritical) AS highValueCritical " + "FROM RlAgeSexRange r "
//			+ "WHERE r.TEST_CODE = :testCode " + "AND r.TEST_METHOD_CODE = :testMethodCode "
//			+ "AND r.SEQ_NO = :intervalSeqNo " + "AND r.SEX = :sex "
//			+ "AND :ageInDays BETWEEN r.CALC_MIN_AGE_IN_DAYS AND r.CALC_MAX_AGE_IN_DAYS")
//	Map<String, Object> findPhysicianValueByTestCodeAndSex(@Param("testCode") String testCode,
//			@Param("testMethodCode") String testMethodCode, @Param("intervalSeqNo") int intervalSeqNo,
//			@Param("sex") String sex, @Param("ageInDays") int ageInDays,
//			@Param("lowValueCritical") Double lowValueCritical, @Param("highValueCritical") Double highValueCritical);
//	
//	//Working
//	@Query("SELECT " + "COALESCE(r.physicianAgeLowValue, r.lowValueNormal) AS lowValueNormal, "
//			+ "COALESCE(r.physicianAgeHighValue, r.highValueNormal) AS highValueNormal, "
//			+ "r.lowValueCritical AS lowValueCritical, " + "r.highValueCritical AS highValueCritical "
//			+ "FROM RlAgeSexRange r " + "WHERE r.testCode = :testCode " + "AND r.testMethodCode = :testMethodCode "
//			+ "AND r.seqNo = :intervalSeqNo " + "AND r.sex = :sex "
//			+ "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
//	Map<String, Object> findPhysicianValueWithCriticalCheck(@Param("testCode") String testCode,
//			@Param("testMethodCode") String testMethodCode, @Param("intervalSeqNo") Integer intervalSeqNo,
//			@Param("sex") String sex, @Param("ageInDays") int ageInDays);
//
//	
//	
//	//*******************************************************************************************//
//	
//	
//
//	@Query(value = "SELECT COALESCE(PHYSICIAN_AGE_LOW_VALUE, LOW_VALUE_NORMAL) AS LOW_VALUE, "
//			+ "COALESCE(PHYSICIAN_AGE_HIGH_VALUE, HIGH_VALUE_NORMAL) AS HIGH_VALUE, "
//			+ "COALESCE(LOW_VALUE_CRITICAL, :lowValueCritical) AS LOW_VALUE_CRITICAL, "
//			+ "COALESCE(HIGH_VALUE_CRITICAL, :highValueCritical) AS HIGH_VALUE_CRITICAL " + "FROM RL_AGE_SEX_RANGE "
//			+ "WHERE TEST_CODE = :testCode " + "AND SEX = :sex "
//			+ "AND AGE BETWEEN :minAge AND :maxAge", nativeQuery = true)
//	List<Object[]> getAgeRangeForTestCode(@Param("testCode") String testCode, @Param("sex") String sex,
//			@Param("minAge") int minAge, @Param("maxAge") int maxAge,
//			@Param("lowValueCritical") Double lowValueCritical, @Param("highValueCritical") Double highValueCritical);
//	@Query("SELECT COALESCE(r.lowValueNormal, r.physicianLowValue), "
//			+ "COALESCE(r.highValueNormal, r.physicianHighValue) " + "FROM RlAgeSexRange r "
//			+ "WHERE r.testCode = :testCode " + "AND r.sex = :sex "
//			+ "AND :minAge BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays "
//			+ "AND :maxAge BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
//	List<Object[]> getAgeRangeForTestCode(@Param("testCode") String testCode, @Param("sex") String sex,
//			@Param("minAge") int minAge, @Param("maxAge") int maxAge);
//
//
//
//	
//	@Query("SELECT "
//	        + "NVL(r.PHYSICIAN_AGE_LOW_VALUE, :lowValueNormal) AS lowValueNormal, "
//	        + "NVL(r.PHYSICIAN_AGE_HIGH_VALUE, :highValueNormal) AS highValueNormal, "
//	        + "NVL(r.LOW_VALUE_CRITICAL, :lowValueCritical) AS lowValueCritical, "
//	        + "NVL(r.HIGH_VALUE_CRITICAL, :highValueCritical) AS highValueCritical "
//	        + "FROM RlAgeSexRange r "
//	        + "WHERE r.TEST_CODE = :testCode "
//	        + "AND r.SEX = :sex "
//	        + "AND :ageInDays BETWEEN r.CALC_MIN_AGE_IN_DAYS AND r.CALC_MAX_AGE_IN_DAYS")
//	Map<String, Object> findPhysicianValues(
//	    @Param("testCode") String testCode,
//	    @Param("sex") String sex,
//	    @Param("ageInDays") int ageInDays,
//	    @Param("lowValueNormal") Double lowValueNormal,
//	    @Param("highValueNormal") Double highValueNormal,
//	    @Param("lowValueCritical") Double lowValueCritical,
//	    @Param("highValueCritical") Double highValueCritical);
//
//	 
//
//
//	    
//	    @Query("SELECT COALESCE(r.physicianAgeLowValue, r.lowValueNormal) AS lowValueNormal, " +
//	            "COALESCE(r.physicianAgeHighValue, r.highValueNormal) AS highValueNormal, " +
//	            "COALESCE(r.lowValueCritical, :lowValueCritical) AS lowValueCritical, " +
//	            "COALESCE(r.highValueCritical, :highValueCritical) AS highValueCritical " +
//	            "FROM RlAgeSexRange r " +
//	            "WHERE r.testCode = :testCode " +
//	            "AND r.sex = :sex " +
//	            "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
//	     Map<String, Object> findPhysicianValue(
//	             @Param("testCode") String testCode,
//	             @Param("sex") String sex,
//	             @Param("ageInDays") int ageInDays,
//	             @Param("lowValueCritical") BigDecimal lowValueCritical,
//	             @Param("highValueCritical") BigDecimal highValueCritical);
//	    
//	    @Query("SELECT COALESCE(r.physicianAgeLowValue, :lowValueNormal), " +
//	    	       "COALESCE(r.physicianAgeHighValue, :highValueNormal), " +
//	    	       "r.lowValueCritical, r.highValueCritical " +
//	    	       "FROM RL_Age_Sex_Range r " +
//	    	       "WHERE r.testCode = :testCode " +
//	    	       "AND r.testMethodCode = :testMethodCode " +
//	    	       "AND r.seqNo = :intervalSeqNo " +
//	    	       "AND r.sex = :sex " +
//	    	       "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
//	    	Map<String, Object> findPhysicianValuesByTestMethodCodeAndSex(
//	    	    @Param("testCode") String testCode, 
//	    	    @Param("testMethodCode") String testMethodCode,
//	    	    @Param("intervalSeqNo") String intervalSeqNo,
//	    	    @Param("sex") String sex, 
//	    	    @Param("ageInDays") int ageInDays, 
//	    	    @Param("lowValueNormal") double lowValueNormal, 
//	    	    @Param("highValueNormal") double highValueNormal, 
//	    	    @Param("lowValueCritical") double lowValueCritical, 
//	    	    @Param("highValueCritical") double highValueCritical);
//	    
//	    
////	    @Query("SELECT COALESCE(r.physicianAgeLowValue, :lowValueNormal), " +
////	    	       "COALESCE(r.physicianAgeHighValue, :highValueNormal), " +
////	    	       "r.lowValueCritical, r.highValueCritical " +
////	    	       "FROM RL_Age_Sex_Range r " +
////	    	       "WHERE r.testCode = :testCode " +
////	    	       "AND r.testMethodCode = :testMethodCode " +
////	    	       "AND r.seqNo = :intervalSeqNo " +
////	    	       "AND r.sex = :sex " +
////	    	       "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
////	    	Map<String, Object> findPhysicianValueWithCriticalCheck(
////	    	    @Param("testCode") String testCode, 
////	    	    @Param("testMethodCode") String testMethodCode,
////	    	    @Param("intervalSeqNo") String intervalSeqNo,
////	    	    @Param("sex") String sex, 
////	    	    @Param("ageInDays") int ageInDays,
////	    	    @Param("lowValueNormal") double lowValueNormal, 
////	    	    @Param("highValueNormal") double highValueNormal);
//	    
//	    
//
//	    @Query("SELECT COALESCE(r.physicianAgeLowValue, :lowValueNormal), " +
//	    	       "COALESCE(r.physicianAgeHighValue, :highValueNormal), " +
//	    	       "COALESCE(r.lowValueCritical, :lowValueCritical), " +
//	    	       "COALESCE(r.highValueCritical, :highValueCritical) " +
//	    	       "FROM RL_Age_Sex_Range r " +
//	    	       "WHERE r.testCode = :testCode " +
//	    	       "AND r.sex = :sex " +
//	    	       "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
//	    	Map<String, Object> findPhysicianValueWithoutCriticalCheck(
//	    	    @Param("testCode") String testCode,
//	    	    @Param("intervalSeqNo") String intervalSeqNo,
//	    	    @Param("sex") String sex,
//	    	    @Param("ageInDays") int ageInDays,
//	    	    @Param("lowValueNormal") double lowValueNormal,
//	    	    @Param("highValueNormal") double highValueNormal,
//	    	    @Param("lowValueCritical") double lowValueCritical,
//	    	    @Param("highValueCritical") double highValueCritical);
//	    
//	    
//	    @Query("SELECT COALESCE(r.physicianAgeLowValue, :lowValueNormal), " +
//	    	       "COALESCE(r.physicianAgeHighValue, :highValueNormal), " +
//	    	       "COALESCE(r.lowValueCritical, :lowValueCritical), " +
//	    	       "COALESCE(r.highValueCritical, :highValueCritical) " +
//	    	       "FROM RL_Age_Sex_Range_Facility r " +
//	    	       "WHERE r.testCode = :testCode " +
//	    	       "AND r.operatingFacilityId = :facilityId " +
//	    	       "AND r.testMethodCode = :testMethodCode " +
//	    	       "AND r.seqNo = :intervalSeqNo " +
//	    	       "AND r.sex = :sex " +
//	    	       "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
//	    	Map<String, Object> findPhysicianValueWithoutCriticalCheck(
//	    	    @Param("testCode") String testCode,
//	    	    @Param("testMethodCode") String testMethodCode,
//	    	    @Param("intervalSeqNo") String intervalSeqNo,
//	    	    @Param("sex") String sex,
//	    	    @Param("ageInDays") int ageInDays,
//	    	    @Param("facilityId") String facilityId,
//	    	    @Param("lowValueNormal") double lowValueNormal,
//	    	    @Param("highValueNormal") double highValueNormal,
//	    	    @Param("lowValueCritical") double lowValueCritical,
//	    	    @Param("highValueCritical") double highValueCritical);
//	    
//	    @Query("SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, :lowValueNormal), NVL(PHYSICIAN_AGE_HIGH_VALUE, :highValueNormal), " +
//	    	       "NVL(low_value_critical, :lowValueCritical), NVL(high_value_critical, :highValueCritical) " +
//	    	       "FROM RL_AGE_SEX_RANGE_FACILITY " +
//	    	       "WHERE TEST_CODE = :testCode " +
//	    	       "AND OPERATING_FACILITY_ID = :facilityId " +
//	    	       "AND SEX = :sex " +
//	    	       "AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS")
//	    	Map<String, Object> findPhysicianValueWithoutTestMethodCode(
//	    	        String testCode, String sex, int ageInDays, String facilityId, 
//	    	        double lowValueNormal, double highValueNormal, 
//	    	        double lowValueCritical, double highValueCritical);
//	    
//	    @Query("SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, :lowValueNormal), NVL(PHYSICIAN_AGE_HIGH_VALUE, :highValueNormal), " +
//	    	       "low_value_critical, high_value_critical " +
//	    	       "FROM RL_AGE_SEX_RANGE_FACILITY " +
//	    	       "WHERE TEST_CODE = :testCode " +
//	    	       "AND OPERATING_FACILITY_ID = :facilityId " +
//	    	       "AND test_method_code = :testMethodCode " +
//	    	       "AND seq_no = :seqNo " +
//	    	       "AND SEX = :sex " +
//	    	       "AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS")
//	    	Map<String, Object> findPhysicianValueWithCriticalCheck(
//	    	        String testCode, String testMethodCode, String seqNo, String sex, int ageInDays, 
//	    	        String facilityId, double lowValueNormal, double highValueNormal, 
//	    	        double lowValueCritical, double highValueCritical);
//
//	    @Query("SELECT NVL(PHYSICIAN_AGE_LOW_VALUE, :lowValueNormal) AS lowValue, " +
//	    	       "NVL(PHYSICIAN_AGE_HIGH_VALUE, :highValueNormal) AS highValue, " +
//	    	       "NVL(low_value_critical, :lowValueCritical) AS lowValueCritical, " +
//	    	       "NVL(high_value_critical, :highValueCritical) AS highValueCritical " +
//	    	       "FROM RL_AGE_SEX_RANGE_FACILITY " +
//	    	       "WHERE TEST_CODE = :testCode " +
//	    	       "AND SEX = :sex " +
//	    	       "AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS " +
//	    	       "AND OPERATING_FACILITY_ID = :facilityId")
//	    	Map<String, Object> findPhysicianValueWithoutCriticalCheckNoMethodCode(
//	    	        String testCode, String sex, int ageInDays, String facilityId, 
//	    	        double lowValueNormal, double highValueNormal, 
//	    	        double lowValueCritical, double highValueCritical);
//
//		Map<String, Object> findPhysicianValueWithCriticalCheckNoMethodCode(String testCode, String sex, int ageInDays,
//				String facilityId, double lowValueNormal, double highValueNormal, double lowValueCritical,
//				double highValueCritical);

    @Query(value = """
    SELECT NVL(LOW_VALUE_CRITICAL, :defaultLow) AS lowValueCritical, NVL(HIGH_VALUE_CRITICAL, :defaultHigh) AS highValueCritical
    FROM RL_AGE_SEX_RANGE
    WHERE TEST_CODE = :testCode
      AND TEST_METHOD_CODE = :testMethodCode
      AND SEQ_NO = :intervalSeqNo
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
      AND LOW_VALUE_CRITICAL IS NOT NULL
      AND HIGH_VALUE_CRITICAL IS NOT NULL
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithDefaultsByTestMethod(@Param("testCode") String testCode,
                                                            @Param("testMethodCode") String testMethodCode,
                                                            @Param("intervalSeqNo") Integer intervalSeqNo,
                                                            @Param("sex") String sex,
                                                            @Param("ageInDays") Integer ageInDays,
                                                            @Param("defaultLow") Double defaultLow,
                                                            @Param("defaultHigh") Double defaultHigh);

    @Query(value = """
    SELECT NVL(LOW_VALUE_CRITICAL, :defaultLow) AS lowValueCritical, NVL(HIGH_VALUE_CRITICAL, :defaultHigh) AS highValueCritical
    FROM RL_AGE_SEX_RANGE
    WHERE TEST_CODE = :testCode
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
      AND TEST_METHOD_CODE IS NULL
      AND LOW_VALUE_CRITICAL IS NOT NULL
      AND HIGH_VALUE_CRITICAL IS NOT NULL
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithDefaultsWithoutTestMethod(@Param("testCode") String testCode,
                                                                 @Param("sex") String sex,
                                                                 @Param("ageInDays") Integer ageInDays,
                                                                 @Param("defaultLow") Double defaultLow,
                                                                 @Param("defaultHigh") Double defaultHigh);

    @Query(value = """
    SELECT LOW_VALUE_CRITICAL AS lowValueCritical, HIGH_VALUE_CRITICAL AS highValueCritical
    FROM RL_AGE_SEX_RANGE
    WHERE TEST_CODE = :testCode
      AND TEST_METHOD_CODE = :testMethodCode
      AND SEQ_NO = :intervalSeqNo
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithoutDefaultsByTestMethod(@Param("testCode") String testCode,
                                                               @Param("testMethodCode") String testMethodCode,
                                                               @Param("intervalSeqNo") Integer intervalSeqNo,
                                                               @Param("sex") String sex,
                                                               @Param("ageInDays") Integer ageInDays);

    @Query(value = """
    SELECT LOW_VALUE_CRITICAL AS lowValueCritical, HIGH_VALUE_CRITICAL AS highValueCritical
    FROM RL_AGE_SEX_RANGE
    WHERE TEST_CODE = :testCode
      AND SEX = :sex
      AND :ageInDays BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
      AND TEST_METHOD_CODE IS NULL
    """, nativeQuery = true)
    Optional<CriticalRangeDTO> findWithoutDefaultsWithoutTestMethod(@Param("testCode") String testCode,
                                                                    @Param("sex") String sex,
                                                                    @Param("ageInDays") Integer ageInDays);

    @Query("SELECT r FROM RlAgeSexRange r " +
            "WHERE r.testCode = :testCode " +
            "AND r.testMethodCode = :testMethodCode " +
            "AND r.seqNo = :seqNo " +
            "AND r.sex = :sex " +
            "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
    Optional<RlAgeSexRange> findByTestCodeAndTestMethodCodeAndSeqNoAndSexAndAgeInRange(
            @Param("testCode") String testCode,
            @Param("testMethodCode") String testMethodCode,
            @Param("seqNo") int seqNo,
            @Param("sex") String sex,
            @Param("ageInDays") Integer ageInDays);

    @Query("SELECT r FROM RlAgeSexRange r " +
            "WHERE r.testCode = :testCode " +
            "AND r.sex = :sex " +
            "AND :ageInDays BETWEEN r.calcMinAgeInDays AND r.calcMaxAgeInDays")
    Optional<RlAgeSexRange> findByTestCodeAndSexAndAgeInRange(
            @Param("testCode") String testCode,
            @Param("sex") String sex,
            @Param("ageInDays") Integer ageInDays);

}
