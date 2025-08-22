package com.registration.repository;

import com.registration.model.BtLabScreenTestDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
public interface BtLabScreenTestDtlRepository extends JpaRepository<BtLabScreenTestDtl, Long> {

    /**
     * Update specimen
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE BT_LAB_SCREEN_TEST_DTL SET STATUS = :status, CANCELLED_YN = :cancelledYn, " +
           "UNIT_NO = :unitNo, PRODUCT_CODE = :productCode, OPERATING_FACILITY_ID = :facilityId, " +
           "SECTION_CODE = :sectionCode, TEST_CODE = :testCode WHERE SPECIMEN_NO = :specimenNo", nativeQuery = true)
    int updateSpecimen(
            @Param("specimenNo") String specimenNo,
            @Param("status") String status,
            @Param("cancelledYn") String cancelledYn,
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("testCode") String testCode);

    @Query(value = """
    SELECT COUNT(1) 
    FROM BD_LAB_SCREEN_TEST_DTL 
    WHERE UNIT_NO = :unitNo
    AND PRODUCT_CODE = :productCode
    AND SAMPLE_TYPE = :sampleType
    AND NVL(cancelled_yn, 'N') <> 'Y'
    AND NVL(status,'OO') NOT IN ('RR')
""", nativeQuery = true)
    int countBdLabScreenTests(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("sampleType") String sampleType
    );

    @Query(value = """
    SELECT COUNT(1)
    FROM BT_LAB_SCREEN_TEST_DTL 
    WHERE UNIT_NO = :unitNo
    AND PRODUCT_CODE = :productCode
    AND NVL(cancelled_yn, 'N') <> 'Y'
    AND NVL(status,'OO') NOT IN ('RR')
""", nativeQuery = true)
    int countBtLabScreenTests(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode
    );
}