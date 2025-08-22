package com.order.repository;

import com.order.model.ReferInTestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for RL_REFER_IN_TEST_CODE.
 */
@Repository
public interface ReferInTestCodeRepository extends JpaRepository<ReferInTestCode, String> {

  /**
   * Find by test code and operating facility id.
   *
   * @param testCode            the test code
   * @param operatingFacilityId the operating facility id
   * @return the ReferInTestCode
   */
  @Query("SELECT r FROM ReferInTestCode r WHERE r.testCode = :testCode AND r.operatingFacilityId = :operatingFacilityId")
  ReferInTestCode findByTestCodeAndOperatingFacilityId(
      @Param("testCode") String testCode,
      @Param("operatingFacilityId") String operatingFacilityId
  );

  /**
   * Find all by test code and operating facility id.
   *
   * @param testCode            the test code
   * @param operatingFacilityId the operating facility id
   * @return list of ReferInTestCode
   */
  @Query("SELECT r FROM ReferInTestCode r WHERE r.testCode = :testCode AND r.operatingFacilityId = :operatingFacilityId")
  List<ReferInTestCode> findAllByTestCodeAndOperatingFacilityId(
      @Param("testCode") String testCode,
      @Param("operatingFacilityId") String operatingFacilityId
  );

  /**
   * Gets status from refer in test code. This method implements the SQL query: SELECT
   * DECODE(EFF_STATUS,'E',NULL,'D','S','N'),DECODE(EFF_STATUS,'E',NULL,'D','S','N') FROM
   * RL_REFER_IN_TEST_CODE WHERE OPERATING_FACILITY_ID = :facilityId AND TEST_CODE = :testCode
   *
   * @param testCode   the test code
   * @param facilityId the facility id
   * @return Object array with two status values
   */
  @Query(value = """
      SELECT 
          DECODE(EFF_STATUS,'E',NULL,'D','S','N') as V_STAT,
          DECODE(EFF_STATUS,'E',NULL,'D','S','N') as ND_STATUS
      FROM 
          RL_REFER_IN_TEST_CODE 
      WHERE 
          OPERATING_FACILITY_ID = :facilityId
      AND 
          TEST_CODE = :testCode
      """, nativeQuery = true)
  Object[] getStatusFromReferInTestCode(@Param("testCode") String testCode,
      @Param("facilityId") String facilityId);
} 