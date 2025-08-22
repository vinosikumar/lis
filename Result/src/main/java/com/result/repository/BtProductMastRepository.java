package com.result.repository;

import com.result.dto.ProductCodeDescDto;
import com.result.model.BtProductMast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface BtProductMastRepository extends JpaRepository<BtProductMast,String> {

    @Query("SELECT DISTINCT new com.result.dto.ProductCodeDescDto(b.longDesc, b.productCode) " +
            "FROM BtProductMast b JOIN BtLabScreenGroupDtl a ON a.productCode = b.productCode " +
            "WHERE a.unitNo = :unitNo " +
            "AND a.performingFacilityId = :facilityId " +
            "AND a.specimenNo IS NOT NULL")
    List<ProductCodeDescDto> findDistinctProductDescriptionsBTLab(
            @Param("unitNo") String unitNo,
            @Param("facilityId") String facilityId
    );

    @Query("SELECT DISTINCT new com.result.dto.ProductCodeDescDto(b.longDesc, b.productCode) " +
            "FROM BtProductMast b JOIN BdLabScreenGroupDtl a ON a.productCode = b.productCode " +
            "WHERE a.unitNo = :unitNo " +
            "AND a.performingFacilityId = :facilityId " +
            "AND a.specimenNo IS NOT NULL")
    List<ProductCodeDescDto> findDistinctProductDescriptionsBdLab(
            @Param("unitNo") String unitNo,
            @Param("facilityId") String facilityId
    );


    @Query(value = """
    SELECT DISTINCT
        s.short_name AS shortName,
        s.section_code AS sectionCode
    FROM rl_section_code s
    JOIN bt_lab_screen_group_dtl a ON a.section_code = s.section_code
    WHERE a.unit_no = :unitNo
      AND a.performing_facility_id = :facilityId
      AND a.specimen_no IS NOT NULL
      AND s.section_code IN (
            SELECT u.section_code
            FROM rl_user_dept u
            WHERE u.operating_facility_id = :facilityId
              AND u.user_id = :userId
      )
    ORDER BY s.section_code
    """, nativeQuery = true)
    List<Map<String, Object>> findBtSectionCodesAsMap(
            @Param("unitNo") String unitNo,
            @Param("facilityId") String facilityId,
            @Param("userId") String userId
    );

    @Query(value = """
    SELECT DISTINCT
        s.short_name AS shortName,
        s.section_code AS sectionCode
    FROM rl_section_code s
    JOIN bd_lab_screen_group_dtl a ON a.section_code = s.section_code
    WHERE a.unit_no = :unitNo
      AND a.performing_facility_id = :facilityId
      AND a.specimen_no IS NOT NULL
      AND s.section_code IN (
            SELECT u.section_code
            FROM rl_user_dept u
            WHERE u.operating_facility_id = :facilityId
              AND u.user_id = :userId
      )
    ORDER BY s.section_code
    """, nativeQuery = true)
    List<Map<String, Object>> findBdSectionCodesAsMap(
            @Param("unitNo") String unitNo,
            @Param("facilityId") String facilityId,
            @Param("userId") String userId
    );

}
