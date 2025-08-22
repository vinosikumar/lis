package com.result.repository;

import com.result.model.BtLabScreenGroupDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BtLabScreenGroupDtlRepository extends JpaRepository<BtLabScreenGroupDtl,Long> {

    @Query("SELECT specimenNo FROM BtLabScreenGroupDtl " +
            "WHERE unitNo = :unitNo AND performingFacilityId = :performingFacilityId " +
            "AND specimenNo IS NOT NULL")
    List<Long> getSpecimenNoByUnitNoAndPerformingFacilityId(String unitNo, String performingFacilityId);


    @Query(value = """
            SELECT DISTINCT A.SECTION_CODE
            FROM   BT_LAB_SCREEN_GROUP_DTL A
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

    @Query("""
            SELECT DISTINCT specimenNo FROM BtLabScreenGroupDtl
            WHERE unitNo = :unitNo AND productCode = :productCode
            AND performingFacilityId = :facilityId
            AND sectionCode = :sectionCode AND specimenNo IS NOT NULL
            """)
    String getDistinctSpecimenNo(String unitNo,String productCode, String facilityId, String sectionCode);

    @Query("SELECT unitNo FROM BtLabScreenGroupDtl WHERE specimenNo = :specimenNo AND performingFacilityId =:facilityId")
    List<String> getUnitNoBySpecimenNoAndFacilityId(String specimenNo,String facilityId);
}
