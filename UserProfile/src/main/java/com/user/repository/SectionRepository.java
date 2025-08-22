package com.user.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.user.model.Section;

@Repository
public interface SectionRepository extends JpaRepository<Section, String> {

    @Query(value = "SELECT short_name as sectionShortName, order_type_code as orderTypeCode FROM RL_SECTION_CODE WHERE section_code = :sectionCode", nativeQuery = true)
    Map<String, Object> getSectionShortNameAndOrderTypeCode(@Param("sectionCode") String sectionCode);

    @Query(value = """
    SELECT A.short_name as shortName, B.section_code as sectionCode, A.specimen_prefix AS specimenPrefix, A.order_type_code as orderTypeCode, B.default_section_yn as defaultSection 
    FROM RL_SECTION_CODE A, RL_USER_DEPT B 
    WHERE OPERATING_FACILITY_ID = :facilityId 
    AND B.user_id = :userId 
    AND A.section_code = B.section_code 
    AND A.section_Ind IN ('CC') 
    ORDER BY 1""", nativeQuery = true)
    List<Map<String, Object>> findSectionDetailsByUserAndFacility(@Param("facilityId") String facilityId, @Param("userId") String userId);
}
