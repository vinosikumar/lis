package com.registration.repository;

import com.registration.dto.RequestDetailDto;
import com.registration.dto.RlRequestDetailDto;
import com.registration.model.RlRequestDetail;
import com.registration.model.compositekeys.RlRequestDetailId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RlRequestDetailRepository extends JpaRepository<RlRequestDetail, RlRequestDetailId> {

    @Query("""
    SELECT
        r.id.operatingFacilityId, 
        r.id.specimenNo, 
        r.id.patientId, 
        r.id.testCode, 
        r.groupTestYn, 
        r.numTests, 
        r.numEssential, 
        r.resultStatus, 
        r.printYn, 
        r.numericResult, 
        r.numericPrefix, 
        r.lineNo, 
        r.orderLineNo, 
        r.billedYn, 
        r.toBeBilledYn, 
        r.baseRate, 
        r.additionalBillingFactor, 
        r.discountPercent, 
        r.effectiveCharge, 
        r.grossCharge, 
        r.discountValue, 
        r.netCharge, 
        r.billingServiceCode, 
        r.performingPhysicianId, 
        r.sectionCode, 
        r.cancelledYn, 
        r.cancelledReason, 
        r.cancelCode, 
        r.cancelRemarks, 
        r.reflexType, 
        r.referredTestYn, 
        r.referredLabCode, 
        r.dateSent, 
        r.dateReceived, 
        r.releasedById, 
        r.releasedDate, 
        r.resultPrintedDate, 
        r.processDate, 
        r.processedYn, 
        r.orderTestYn, 
        r.includeSuspendTestYn, 
        r.parentReflexTest, 
        r.billTestYn, 
        r.reflexNonPerformTestYn, 
        r.reflexSuspendTestYn, 
        r.servicePanelIndicator, 
        r.billReversedForCancelledTestYn, 
        r.reasonCode, 
        r.hideTestYn, 
        r.averageTat, 
        r.reasonDescription, 
        r.reasonDate, 
        r.averageTatUnit, 
        r.cancellationDateTime, 
        r.cancelledById, 
        r.testAttributeForOrder, 
        r.procedureCodeScheme, 
        r.procedureCodeResulted, 
        r.alteredGroupYn, 
        r.preliminaryReleaseYn, 
        r.preliminaryReleaseIndicator, 
        r.addedById, 
        r.donorSpecimenYn, 
        r.modifiedById, 
        r.addedDate, 
        r.modifiedDate, 
        r.addedAtWsNo, 
        r.addedFacilityId, 
        r.modifiedAtWsNo, 
        r.modifiedFacilityId, 
        r.dataLifeCycleFlag
    FROM RlRequestDetail r
    WHERE r.id.specimenNo = :specimenNo 
    AND r.id.operatingFacilityId = :facilityId
    AND r.id.testCode = :testCode
    """)
    Object[] findRequestDetailsByCriteria(
            @Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode
    );

    @Modifying
    @Query("UPDATE RlRequestDetail r SET r.procedureCodeScheme = :procCodeScheme, r.procedureCodeResulted = :procCodeResulted WHERE r.id.patientId = :patientId AND r.id.specimenNo = :specimenNo AND r.id.testCode = :testCode AND r.id.operatingFacilityId = :facilityId AND r.procedureCodeScheme IS NULL AND r.procedureCodeResulted IS NULL")
    int updateProcCodeForRequestDetail(String procCodeScheme, String procCodeResulted, String patientId, Long specimenNo, String testCode, String facilityId);

    @Query(value = """
        SELECT TEST_CODE 
        FROM RL_REQUEST_DETAIL
        WHERE PATIENT_ID = :patientId
          AND SPECIMEN_NO = :specimenNo
          AND OPERATING_FACILITY_ID = :facilityId
          AND NVL(GROUP_TEST_YN, 'N') != 'Y'
        UNION
        SELECT TEST_CODE 
        FROM RL_GROUP_TEST_DETAIL
        WHERE GROUP_TEST_CODE IN (
            SELECT TEST_CODE 
            FROM RL_REQUEST_DETAIL
            WHERE PATIENT_ID = :patientId
              AND SPECIMEN_NO = :specimenNo
              AND OPERATING_FACILITY_ID = :facilityId
              AND NVL(GROUP_TEST_YN, 'N') = 'Y'
        )
    """, nativeQuery = true)
    List<String> findTestCodes(
        @Param("patientId") String patientId,
        @Param("specimenNo") String specimenNo,
        @Param("facilityId") String facilityId);

    @Query(value = """
    SELECT SPECIMEN_NO, TEST_CODE, NVL(GROUP_TEST_YN, 'N') AS GROUP_TEST_YN
    FROM RL_REQUEST_DETAIL
    WHERE
        SPECIMEN_NO = :specimenNo
        AND OPERATING_FACILITY_ID = :facilityId
        AND NVL(REFLEX_TYPE, '!!') NOT IN ('RO', 'RR', 'OO')
        AND NVL(CANCELLED_YN, 'N') <> 'Y'
    """, nativeQuery = true)
    List<Object[]> findRequestDetails(@Param("specimenNo") String specimenNo,
                                      @Param("facilityId") String facilityId);

    @Query("SELECT COUNT(r) FROM RlRequestDetail r WHERE r.id.specimenNo = :specimenNo AND r.id.testCode = :testCode")
    int countBySpecimenNoAndTestCode(@Param("specimenNo") String specimenNo, @Param("testCode") String testCode);

    @Query("SELECT COALESCE(r.resultStatus, 'O'), COALESCE(r.testAttributeForOrder, '!!!!') " +
            "FROM RlRequestDetail r " +
            "WHERE r.id.patientId = :patientId " +
            "AND r.id.specimenNo = :specimenNo " +
            "AND r.id.testCode = :testCode " +
            "AND r.id.operatingFacilityId = :facilityId")
    List<Object[]> requestDetailStatus(@Param("specimenNo") String specimenNo, @Param("patientId") String patientId, @Param("testCode") String testCode, @Param("facilityId") String facilityId);

    @Query("SELECT COUNT(r) FROM RlRequestDetail r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.testCode = :reflexTestCode " +
            "AND r.id.operatingFacilityId = :facilityId")
    int countBySpecimenNoAndTestCodeAndFacilityId(
            @Param("specimenNo") String specimenNo,
            @Param("reflexTestCode") String reflexTestCode,
            @Param("facilityId") String facilityId);

    @Query("SELECT COALESCE(MAX(r.lineNo), 0) FROM RlRequestDetail r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId")
    int findMaxLineNo(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);


  @Query("SELECT r FROM RlRequestDetail r WHERE r.id.specimenNo = :specimenNo "
      + "AND r.id.patientId = :patientId "
      + "AND r.id.testCode = :testCode " + "AND r.id.operatingFacilityId = :operatingFacilityId")
  RlRequestDetail findBySpecimenNoAndPatientIdAndTestCodeAndFacilityId(
      @Param("specimenNo") Integer specimenNo,
      @Param("patientId") String patientId, @Param("testCode") String testCode,
      @Param("operatingFacilityId") String operatingFacilityId);


    /**
     * Counts the number of active (non-cancelled) request details for a given specimen number and facility.
     *
     * @param specimenNo The specimen number to check
     * @param facilityId The facility ID
     * @return The count of active request details
     */
    @Query(value = """
        SELECT COUNT(1)
        FROM RL_REQUEST_DETAIL
        WHERE SPECIMEN_NO = :specimenNo
        AND OPERATING_FACILITY_ID = :facilityId
        AND COALESCE(cancelled_yn, 'N') <> 'Y'
    """, nativeQuery = true)
    Long countActiveTests(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

    @Query(value = "SELECT COUNT(*) FROM RL_REQUEST_DETAIL WHERE SPECIMEN_NO = :specimenNo AND COALESCE(RESULT_STATUS, 'O') NOT IN ('R', 'P') AND COALESCE(CANCELLED_YN, 'N') <> 'Y'", nativeQuery = true)
    Integer countActiveRequestDetails(@Param("specimenNo") String specimenNo);

    @Query(value = "SELECT COUNT(*) FROM RL_REQUEST_DETAIL WHERE SPECIMEN_NO = :specimenNo AND COALESCE(RESULT_STATUS, 'O') <> 'O' AND COALESCE(CANCELLED_YN, 'N') <> 'Y'", nativeQuery = true)
    Integer countNonOpenRequestDetails(@Param("specimenNo") String specimenNo);

    @Query(value = "SELECT NVL(SPECNO_UNIQUE_IN_ENTPR_YN,'N')  " +
            "    FROM RL_PARAM ", nativeQuery = true)
    String getSpecimenUnique();

    @Query("SELECT COUNT(r) FROM RlRequestDetail r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    int getCount(@Param("specimenNo") String specimenNo,
                  @Param("facilityId") String facilityId,
                  @Param("testCode") String testCode);

    @Modifying
    @Transactional
    @Query(value = "UPDATE RL_REQUEST_DETAIL SET order_line_no = NVL(:orderLineNo, order_line_no) " +
            "WHERE patient_id = :patientId AND specimen_no = :specimenNo " +
            "AND operating_facility_id = :facilityId AND test_code = :testCode", nativeQuery = true)
    int updateOrderLineNo(
            @Param("orderLineNo") Long orderLineNo,
            @Param("patientId") String patientId,
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("testCode") String testCode
    );


    @Query(value = "SELECT PERF_PHYSICIAN_ID  FROM RL_REQUEST_DETAIL rrd WHERE SPECIMEN_NO  = :specimenNo AND TEST_CODE = :testCode", nativeQuery = true)
    String getPerfPhysicianId(@Param("specimenNo") String specimenNo,
                              @Param("testCode") String testCode);

    @Query(value = "SELECT NVL(REFLEX_TEST_YN, 'N') FROM RL_TEST_CODE_LANG_VW rtclv  WHERE TEST_CODE = :testCode AND SECTION_CODE  = :sectionCode AND LANGUAGE_ID = :languageId ", nativeQuery = true)
    String getReflexTestYnValue(@Param("testCode") String testCode,
                                @Param("sectionCode") String sectionCode,
                                @Param("languageId") String languageId);


    @Query(value = "SELECT SPECIMEN_NO, TEST_CODE, NVL(GROUP_TEST_YN, 'N') AS GROUP_TEST_YN " +
            "FROM RL_REQUEST_DETAIL " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND NVL(REFLEX_TYPE, '!!') NOT IN ('RO', 'RR', 'OO') " +
            "AND NVL(CANCELLED_YN, 'N') <> 'Y'",
            nativeQuery = true)
    List<Object[]> findRequestDetails(@Param("specimenNo") Long specimenNo,
                                      @Param("facilityId") String facilityId);

    @Query( value =  "SELECT rrd.LINE_NO  FROM RL_REQUEST_DETAIL rrd  WHERE SPECIMEN_NO = :specimenNo and TEST_CODE = :testCode " , nativeQuery = true)
    Integer getLineNum(@Param("specimenNo") Long specimenNo,
                   @Param("testCode") String testCode);

}
