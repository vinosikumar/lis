package com.registration.repository;

import com.registration.model.BdLabScreenTestHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BdLabScreenTestHdrRepository extends JpaRepository<BdLabScreenTestHdr, Long> {

    @Query(value = """
    SELECT 'x'
    FROM BD_LAB_SCREEN_TEST_HDR
    WHERE UNIT_NO = :unitNo
    AND PRODUCT_CODE = :productCode
    AND SAMPLE_TYPE = :sampleType
    FOR UPDATE
""", nativeQuery = true)
    String findBdLabScreenTestHdrForUpdate(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("sampleType") String sampleType
    );

    @Query(value = """
    UPDATE BD_LAB_SCREEN_TEST_HDR
    SET status = 'RR'
    WHERE UNIT_NO = :unitNo
    AND PRODUCT_CODE = :productCode
    AND SAMPLE_TYPE = :sampleType
""", nativeQuery = true)
    @Modifying
    void updateBdLabScreenTestHdrStatus(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("sampleType") String sampleType
    );

    @Query(value = """
    SELECT 'x'
    FROM BT_LAB_SCREEN_TEST_HDR
    WHERE UNIT_NO = :unitNo
    AND PRODUCT_CODE = :productCode
    FOR UPDATE
""", nativeQuery = true)
    String findBtLabScreenTestHdrForUpdate(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode
    );

    @Query(value = """
    UPDATE BT_LAB_SCREEN_TEST_HDR
    SET status = 'RR'
    WHERE UNIT_NO = :unitNo
    AND PRODUCT_CODE = :productCode
""", nativeQuery = true)
    @Modifying
    void updateBtLabScreenTestHdrStatus(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode
    );

}
