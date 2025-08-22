package com.patient.repository;

import com.patient.dto.ShortNameAndStatusDTO;
import com.patient.model.ConsultantLangView;

import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConsultantLangViewRepository extends JpaRepository<ConsultantLangView, String> {
    @Query(value = "SELECT SHORT_NAME,STATUS FROM  RL_CONSULTANTS_LANG_VW WHERE " +
        " REF_CONSULTANT_ID = :physicianId AND  language_id = :languageId ", nativeQuery = true)
    String fetchConsultDescriptionName(@Param("physicianId") String physicianId,
                                       @Param("languageId") String languageId);

    @Query("SELECT new com.patient.dto.ShortNameAndStatusDTO(c.shortName, c.status) " +
            "FROM ConsultantLangView c " +
            "WHERE c.refConsultantId = :consultCode " +
            "AND c.languageId = :languageId")
    ShortNameAndStatusDTO fetchConsultDescription(@Param("consultCode") String consultCode,
                                                  @Param("languageId") String languageId);

    @Query(value = "SELECT SHORT_NAME, STATUS FROM SY_PHYSICIAN_MAST_LANG_VW " +
            "WHERE FACILITY_ID = COALESCE(:facilityId, :defaultFacilityId) " +
            "AND PHYSICIAN_ID = :consultCode " + 
            "AND language_id = :languageId", nativeQuery = true)
    Map<String,Object> findConsultantShortNameAndStatus(@Param("consultCode") String consultCode,
                                              @Param("languageId") String languageId,
                                              @Param("facilityId") String facilityId,
                                              @Param("defaultFacilityId") String defaultFacilityId);
    @Query(value = "SELECT SHORT_NAME, STATUS FROM RL_CONSULTANTS_HIS_LANG_VW " +
            "WHERE REF_CONSULTANT_ID = :consultCode " +
            "AND language_id = :languageId " +
            "AND (REF_SOURCE_CODE = :sourceCode " +
            "OR (:episodeType = 'H' " +
            "AND NVL(lab_pract_category, 'E') = 'H' " +
            "AND facility_id = NVL(:orderedFacilityId, :facilityId)))", nativeQuery = true)
    Map<String,Object> findConsultantHisShortNameAndStatus(
            @Param("consultCode") String consultCode,
            @Param("languageId") String languageId, 
            @Param("sourceCode") String sourceCode,
            @Param("episodeType") String episodeType,
            @Param("orderedFacilityId") String orderedFacilityId,
            @Param("facilityId") String facilityId);

    @Query(value = "SELECT LONG_NAME FROM RL_CONSULTANTS_LANG_VW WHERE REF_CONSULTANT_ID = :physicianId AND  language_id = :languageId", nativeQuery = true)
    String fetchPhysicianName(@Param("physicianId") String physicianId,
                              @Param("languageId") String languageId);



}
