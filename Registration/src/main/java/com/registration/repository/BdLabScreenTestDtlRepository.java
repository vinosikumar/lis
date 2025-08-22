package com.registration.repository;

import com.registration.model.BdLabScreenTestDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface BdLabScreenTestDtlRepository extends JpaRepository<BdLabScreenTestDtl, Long> {

    /**
     * Update specimen for non-HMC
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE BD_LAB_SCREEN_TEST_DTL SET STATUS = :status, CANCELLED_YN = :cancelledYn, " +
           "CANCEL_CODE = :cancelCode, UNIT_NO = :unitNo, PRODUCT_CODE = :productCode, " +
           "OPERATING_FACILITY_ID = :facilityId, SECTION_CODE = :sectionCode, " +
           "TEST_CODE = :testCode, SAMPLE_TYPE = :sampleType " +
           "WHERE SPECIMEN_NO = :specimenNo", nativeQuery = true)
    int updateSpecimenForNonHmc(
            @Param("specimenNo") String specimenNo,
            @Param("status") String status,
            @Param("cancelledYn") String cancelledYn,
            @Param("cancelCode") String cancelCode,
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("testCode") String testCode,
            @Param("sampleType") String sampleType);

    /**
     * Update specimen for HMC
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE BD_LAB_SCREEN_TEST_DTL SET STATUS = :status, UNIT_NO = :unitNo, " +
           "PRODUCT_CODE = :productCode, OPERATING_FACILITY_ID = :facilityId, " +
           "SECTION_CODE = :sectionCode, TEST_CODE = :testCode " +
           "WHERE SPECIMEN_NO = :specimenNo", nativeQuery = true)
    int updateSpecimenForHmc(
            @Param("specimenNo") String specimenNo,
            @Param("status") String status,
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("testCode") String testCode);
}