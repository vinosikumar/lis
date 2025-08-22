package com.registration.repository;

import com.registration.model.ReferInTestCode;
import com.registration.model.compositekeys.ReferInTestCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * Repository for RL_REFER_IN_TEST_CODE.
 */
@Repository
public interface ReferInTestCodeRepository extends JpaRepository<ReferInTestCode, ReferInTestCodeId> {


    @Query("SELECT COALESCE(r.effStatus, '!') FROM ReferInTestCode r " +
            "WHERE r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    String findEffStatus(@Param("facilityId") String facilityId,
                         @Param("testCode") String testCode);

    @Query(value = "SELECT DECODE(EFF_STATUS,'E',NULL,'D','S','N') as vStat, DECODE(EFF_STATUS,'E',NULL,'D','S','N')  as detailblkStatus" +
            "                            FROM   RL_REFER_IN_TEST_CODE " +
            "                            WHERE  OPERATING_FACILITY_ID = :facilityId " +
            "                            AND    TEST_CODE = :testCode ", nativeQuery = true)
    Map<String, Object> getTestDetails(@Param("facilityId") String facilityId,
                                       @Param("testCode")String testCode);

    @Query(value = "SELECT DECODE(EFF_STATUS,'E',NULL,'D','S','N')as vStat, DECODE(EFF_STATUS,'E',NULL,'D','S','N') as detailblkStatus " +
            "                    FROM   RL_REFER_IN_TEST_CODE A, RL_TESTS_FOR_SITE B " +
            "                    WHERE  A.OPERATING_FACILITY_ID = :facilityId " +
            "                    AND    A.TEST_CODE = :testCode " +
            "                    AND A.test_code = B.test_code " +
            "                    AND A.operating_facility_id = B.facility_id " +
            "                    AND B.site_code = :performSiteCode ", nativeQuery = true)
    Map<String, Object> getTestDataWhilePerformSiteNotNull(@Param("facilityId") String facilityId,
                                                           @Param("testCode")String testCode,
                                                           @Param("performSiteCode") String performSiteCode);

    @Query(value = """
   SELECT NVL(CHARGE_POSTING_MODE,'X') as chargePostingMode, LINKED_PATIENT_ID as linkedPatientId, BLNG_GRP_ID as billingGroupId, 
            BLNG_CLASS_CODE as billingClassCode, CUST_CODE  as custCode
            FROM   BL_AM_REFERRAL
            WHERE  REFERRAL_CODE = :referralCode 
            """, nativeQuery = true)
    Map<String, Object> getBlReferalDtls(@Param("referralCode") String referralCode);




}