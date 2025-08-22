package com.registration.repository;

import com.registration.model.BtLabScreenGroupDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
public interface BtLabScreenGroupDtlRepository extends JpaRepository<BtLabScreenGroupDtl, Long> {

    @Modifying
    @Transactional
    @Query(value = "UPDATE BT_LAB_SCREEN_GROUP_DTL SET STATUS = :status, CANCELLED_YN = :cancelledYn, " +
           "CANCEL_CODE = :cancelCode, UNIT_NO = :unitNo, PRODUCT_CODE = :productCode, " +
           "OPERATING_FACILITY_ID = :facilityId, SECTION_CODE = :sectionCode, GROUP_TEST_CODE = :testCode " +
           "WHERE SPECIMEN_NO = :specimenNo", nativeQuery = true)
    int updateSpecimen(
            @Param("specimenNo") String specimenNo,
            @Param("status") String status,
            @Param("cancelledYn") String cancelledYn,
            @Param("cancelCode") String cancelCode,
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("testCode") String testCode);
}