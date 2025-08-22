package com.result.repository;


import com.result.model.AgeRangeResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgeRangeRepository extends JpaRepository<AgeRangeResponse, Long> {

    @Query(value = """
        SELECT LOW_VALUE_NORMAL, HIGH_VALUE_NORMAL 
        FROM RL_AGE_SEX_RANGE_FACILITY 
        WHERE TEST_CODE = :testCode 
          AND OPERATING_FACILITY_ID = :facilityId
          AND (:testMethodCode IS NULL OR test_method_code = :testMethodCode)
          AND (:intervalSeqNo IS NULL OR seq_no = :intervalSeqNo)
          AND SEX = :sex 
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
        """, nativeQuery = true)
    Optional<Object[]> findAgeRangeFacility(
            @Param("testCode") String testCode,
            @Param("testMethodCode") String testMethodCode,
            @Param("intervalSeqNo") Integer intervalSeqNo,
            @Param("sex") String sex,
            @Param("age") Integer age,
            @Param("facilityId") String facilityId
    );

    @Query(value = """
        SELECT LOW_VALUE_NORMAL, HIGH_VALUE_NORMAL 
        FROM RL_AGE_SEX_RANGE 
        WHERE TEST_CODE = :testCode 
          AND (:testMethodCode IS NULL OR test_method_code = :testMethodCode)
          AND (:intervalSeqNo IS NULL OR seq_no = :intervalSeqNo)
          AND SEX = :sex 
          AND :age BETWEEN CALC_MIN_AGE_IN_DAYS AND CALC_MAX_AGE_IN_DAYS
        """, nativeQuery = true)
    Optional<Object[]> findAgeRange(
            @Param("testCode") String testCode,
            @Param("testMethodCode") String testMethodCode,
            @Param("intervalSeqNo") Integer intervalSeqNo,
            @Param("sex") String sex,
            @Param("age") Integer age
    );

    @Query(value = """
            SELECT COUNT(*) 
            FROM SM_SITE_PARAM A
            JOIN SM_FUNCTION_CONTROL B ON A.CUSTOMER_ID = B.SITE_ID
            WHERE B.MODULE_ID = 'RL'
              AND B.FUNCTIONALITY_ID = 'RL_AGE_SEX_RANGE_FACI'
            """, nativeQuery = true)
    int countAgeSexRangeFunctionality();

    @Query("SELECT a FROM AgeRangeResponse a " +
            "WHERE a.testCode = :testCode " +
            "AND a.facilityId = :facilityId " +
            "AND a.testMethodCode = :testMethodCode " +
            "AND a.seqNo = :seqNo " +
            "AND a.sex = :sex " +
            "AND :ageInDays BETWEEN a.calcMinAgeInDays AND a.calcMaxAgeInDays")
    Optional<AgeRangeResponse> findRangeValues(
            @Param("testCode") String testCode,
            @Param("facilityId") String facilityId,
            @Param("testMethodCode") String testMethodCode,
            @Param("seqNo") String seqNo,
            @Param("sex") String sex,
            @Param("ageInDays") Integer ageInDays);
}

