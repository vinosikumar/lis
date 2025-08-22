package com.result.repository;

import com.result.dto.SpecimenProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.BdLabScreenGroupDtl;

import java.util.List;

/**
 * Repository interface for the BD_LAB_SCREEN_GROUP_DTL table.
 */
@Repository
public interface BdLabScreenGroupDtlRepository extends JpaRepository<BdLabScreenGroupDtl, Long> {
    
    /**
     * Finds the sample type for a specific unit/product/facility/section combination.
     * Maps to the cursor used in GET_BD_SAMPLE_TYPE procedure.
     *
     * @param unitNo The unit number
     * @param productCode The product code
     * @param facilityId The facility ID (performing facility ID)
     * @param sectionCode The section code
     * @return A list of sample types ordered by added date descending
     */
    @Query("SELECT b.sampleType FROM BdLabScreenGroupDtl b " +
           "WHERE b.unitNo = :unitNo " +
           "AND b.productCode = :productCode " +
           "AND b.performingFacilityId = :facilityId " +
           "AND b.sectionCode = :sectionCode " +
           "AND COALESCE(b.status, 'RO') NOT IN ('RR') " +
           "AND b.specimenNo IS NOT NULL " +
           "ORDER BY b.addedDate DESC")
    List<String> findSampleType(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode);

    @Query("SELECT specimenNo FROM BdLabScreenGroupDtl " +
            "WHERE unitNo = :unitNo AND performingFacilityId = :performingFacilityId " +
            "AND specimenNo IS NOT NULL")
    List<Long> getSpecimenNoByUnitNoAndPerformingFacilityId(String unitNo, String performingFacilityId);

    @Query(value = """
            SELECT DISTINCT A.SECTION_CODE
            FROM   BD_LAB_SCREEN_GROUP_DTL A
            WHERE  A.UNIT_NO = :unitNo
              AND  A.PERFORMING_FACILITY_ID = :facilityId
              AND  A.SPECIMEN_NO IS NOT NULL
              AND  NVL(A.STATUS, 'RO') NOT IN ('RR')
              AND  A.SPECIMEN_NO IN (
                   SELECT SPECIMEN_NO
                   FROM   RL_TECHNICIAN_REVIEW
                   WHERE  SPECIMEN_NO = A.SPECIMEN_NO
                     AND  OPERATING_FACILITY_ID = A.OPERATING_FACILITY_ID)
              AND  A.SECTION_CODE IN (
                   SELECT SECTION_CODE
                   FROM   RL_USER_DEPT
                   WHERE  OPERATING_FACILITY_ID = :facilityId
                     AND  USER_ID = USER)
            ORDER BY A.SECTION_CODE
            """, nativeQuery = true)
    List<String> findDistinctSectionCodes(
            @Param("unitNo") String unitNo,
            @Param("facilityId") String facilityId
    );

    @Query(value = """
        SELECT DISTINCT specimen_no AS specimenNo,
               DECODE(status, 'RO', 1, 'RG', 2, 'RR', 3, 4) AS statusOrder
        FROM bd_lab_screen_group_dtl
        WHERE unit_no = :unitNo
          AND product_code = :productCode
          AND performing_facility_id = :facilityId
          AND section_code = :sectionCode
          AND (sample_type = :sampleType OR sample_type IN ('PT', 'DM', 'RS', 'AM'))
          AND specimen_no IS NOT NULL
        ORDER BY DECODE(status, 'RO', 1, 'RG', 2, 'RR', 3, 4)
        """, nativeQuery = true)
    List<SpecimenProjection> findDistinctSpecimens(
            @Param("unitNo") String unitNo,
            @Param("productCode") String productCode,
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("sampleType") String sampleType
    );

    @Query("SELECT unitNo FROM BdLabScreenGroupDtl WHERE specimenNo = :specimenNo AND performingFacilityId =:facilityId")
    List<String> getUnitNoBySpecimenNoAndFacilityId(String specimenNo,String facilityId);
} 