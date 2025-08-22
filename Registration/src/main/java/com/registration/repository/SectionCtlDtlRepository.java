package com.registration.repository;

import com.registration.dto.SpecimenDetailsDTO;
import com.registration.dto.SpecimenPrefixAndSpecimenNoDTO;
import com.registration.model.SectionCtlDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository for RL_SECTION_CTL_DTL.
 */
@Repository
public interface SectionCtlDtlRepository extends JpaRepository<SectionCtlDtl, Long> {


  @Query("SELECT s.specimenPrefix " +
      "FROM SectionCtlDtl s " +
      "WHERE s.operatingFacilityId =  :facilityId " +
      "AND s.sectionCode = :sectionCode")
  Long findSpecimenPrefix(@Param("facilityId") String facilityId,
                            @Param("sectionCode") String sectionCode);

  @Query(value = "SELECT new com.dto.registration.SpecimenDetailsDTO(NVL(a.next_specimen_no, a.default_specimen_no) AS v_specimen_no, " +
      "a.label_gen_direct_regn_yn AS l_lb_specimen_generate_yn, " +
      "b.section_code AS v_section_code, " +
      "a.specimen_prefix AS l_specimen_prefix, " +
      "a.SPECIMEN_PREFIX || RPAD(SUBSTR(TO_CHAR(SYSDATE,'YYYY'), 3, 2), :vSpecimenNoLen - LENGTH(a.specimen_prefix), '0') AS l_dflt_specimen_no) " +
      "FROM RL_SECTION_CTL_DTL a, RL_SECTION_CODE b " +
      "WHERE a.section_code = b.section_code " +
      "AND a.operating_facility_id = :vFacilityId " +
      "AND b.order_type_code = :vOrderTypeCode " +
      "FOR UPDATE OF a.next_specimen_no NOWAIT",
      nativeQuery = true)
  SpecimenDetailsDTO findSpecimenDetailsForUnique(@Param("vSpecimenNoLen") Long vSpecimenNoLen,
                                        @Param("vFacilityId") String vFacilityId,
                                        @Param("vOrderTypeCode") String vOrderTypeCode);

//  @Query(value = "SELECT new com.registration.dto.SpecimenPrefixAndSpecimenNoDTO(r.specimen_prefix, " +
//      "r.specimen_prefix || RPAD(SUBSTR(TO_CHAR(SYSDATE, 'YYYY'), 3, 2), :specimenLength - LENGTH(r.specimen_prefix), '0') )" +
//      "FROM RL_SECTION_CTL_DTL r " +
//      "WHERE r.operating_facility_id = :facilityId " +
//      "AND r.section_code = :sectionCode", nativeQuery = true)
//  SpecimenPrefixAndSpecimenNoDTO findSpecimenPrefixAndSpecimenNo(@Param("facilityId") String facilityId,
//                                                                 @Param("sectionCode") String sectionCode,
//                                                                 @Param("specimenLength") Integer specimenLength);

  @Query("SELECT CAST(s.specimenPrefix AS STRING) || RPAD(SUBSTR(TO_CHAR(SYSDATE, 'YYYY'), 3, 2), :specimenLength - LENGTH(CAST(s.specimenPrefix AS STRING)), '0') " +
          "FROM SectionCtlDtl s " +
          "WHERE s.operatingFacilityId = :facilityId " +
          "AND s.sectionCode = :sectionCode")
  Optional<String> findSpecimenNo(@Param("facilityId") String facilityId,
                                 @Param("sectionCode") String sectionCode,
                                 @Param("specimenLength") Long specimenLength);


  @Query("SELECT 'x' " +
      "FROM SectionCtlDtl r " +
      "WHERE r.operatingFacilityId = :facilityId " +
      "AND r.sectionCode = :sectionCode")
  String findCharForFacilityAndSection(@Param("facilityId") String facilityId,
                                       @Param("sectionCode") String sectionCode);

  @Modifying
  @Transactional
  @Query("UPDATE SectionCtlDtl r " +
      "SET r.nextSpecimenNo = :specimenNo, " +
      "r.lastNumDateTime = :CURRENT_TIMESTAMP, " +
      "r.modifiedById = :CURRENT_USER, " +
      "r.modifiedDate = :CURRENT_TIMESTAMP, " +
      "r.modifiedAtWsNo = :wsNo, " +
      "r.modifiedFacilityId = :facilityId " +
      "WHERE r.operatingFacilityId = :facilityId " +
      "AND r.sectionCode = :sectionCode")
  void updateSpecimenDetails(@Param("specimenNo") Long specimenNo,
                             @Param("wsNo") String wsNo,
                             @Param("facilityId") String facilityId,
                             @Param("sectionCode") String sectionCode,
                             @Param("CURRENT_USER") String userId,
                             @Param("CURRENT_TIMESTAMP") LocalDateTime currentTimeStamp);

  @Query(value = "    SELECT specimen_prefix " +
          "                FROM RL_SECTION_CTL_DTL " +
          "               WHERE operating_facility_id = :facilityId " +
          "                WHERE operating_facility_id = :facilityId " +
          "                AND SECTION_CODE = :sectionCode ", nativeQuery = true)
  Long findSpecimenPrefixOnlyWithParameterFacilityId(@Param("facilityId") String facilityId,
                                                       @Param("sectionCode") String sectionCode);


}