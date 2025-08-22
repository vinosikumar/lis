package com.patient.repository;

import com.patient.dto.ShortNameAndStatusDTO;
import com.patient.model.ConsultantDescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface ConsultDescriptionRepository extends JpaRepository<ConsultantDescription, String> {
    @Query(value = "SELECT SHORT_NAME" +
        "      FROM   SY_PHYSICIAN_MAST_LANG_VW" +
        "      WHERE  FACILITY_ID = :facilityId " +
        "      AND    PHYSICIAN_ID = :physicianId " +
        "      AND    language_id = :languageId ", nativeQuery = true)
    String fetchConsultDescription(@Param("facilityId") String facilityId, @Param("physicianId") String physicianId,
                                   @Param("languageId") String languageId);

    @Query(value = "SELECT physician_id, short_name, long_name " +
        "FROM   sy_physician_mast_lang_vw " +
        "WHERE  FACILITY_ID = NVL(:facilityId, :parameterFacilityId) " +
        "AND    status IS NULL " +
        "AND    language_id = :languageId " +
        "AND    :sourceType = 'W' " +
        "UNION " +
        "SELECT a.physician_id, short_name, long_name " +
        "FROM   sy_physician_mast_lang_vw a, oa_physician_for_clinic b " +
        "WHERE  A.FACILITY_ID = NVL(:facilityId, :parameterFacilityId) " +
        "AND    B.FACILITY_ID = NVL(:facilityId, :parameterFacilityId) " +
        "AND    a.physician_id = b.physician_id " +
        "AND    b.clinic_code = :sourceCode " +
        "AND    a.status IS NULL " +
        "AND    a.language_id = :languageId " +
        "AND    :sourceType IN ('C') " +
        "AND    :mPhysReqd = 'Y' " +
        "UNION " +
        "SELECT ref_consultant_id, short_name, '' " +
        "FROM   rl_consultants_lang_vw " +
        "WHERE  NVL(status, 'E') <> 'S' " +
        "AND    language_id = :languageId " +
        "AND    :sourceType = 'E' " +
        "AND    NVL(:ndHmcYn, 'N') = 'Y' " +
        "UNION " +
        "SELECT ref_consultant_id, short_name, '' " +
        "FROM   rl_consultants_his_lang_vw " +
        "WHERE  NVL(status, 'E') <> 'S' " +
        "AND    language_id = :languageId " +
        "AND    :sourceType = 'E' " +
        "AND    NVL(:ndHmcYn, 'N') = 'N' " +
        "AND    (ref_source_code = :sourceCode OR " +
        "        (:episodeType = 'H' AND " +
        "         NVL(lab_pract_category, 'E') = 'H' AND " +
        "         facility_id = NVL(:orderedFacilityId, :parameterFacilityId))) " +
        "UNION " +
        "SELECT physician_id, short_name, long_name " +
        "FROM   sy_physician_mast_lang_vw " +
        "WHERE  FACILITY_ID = NVL(:facilityId, :parameterFacilityId) " +
        "AND    language_id = :languageId " +
        "AND    status IS NULL " +
        "AND    :sourceType = 'C' " +
        "ORDER BY 2",
        nativeQuery = true)
    List<Object[]> fetchPhysicianDetails(@Param("facilityId") String facilityId,
                                         @Param("parameterFacilityId") String parameterFacilityId,
                                         @Param("languageId") String languageId,
                                         @Param("sourceType") String sourceType,
                                         @Param("sourceCode") String sourceCode,
                                         @Param("mPhysReqd") String mPhysReqd,
                                         @Param("ndHmcYn") String ndHmcYn,
                                         @Param("episodeType") String episodeType,
                                         @Param("orderedFacilityId") String orderedFacilityId);


    @Query(value = "SELECT physician_id, short_name " +
        "FROM sy_physician_mast_lang_vw " +
        "WHERE facility_id = COALESCE(:facilityId, :parameterFacilityId) " +
        "AND status IS NULL " +
        "AND language_id = :languageId " +
        "AND :sourceType = 'W' " +
        "UNION " +
        "SELECT a.physician_id AS physicianId, a.short_name AS shortName " +
        "FROM sy_physician_mast_lang_vw a, oa_physician_for_clinic b " +
        "WHERE a.facility_id = COALESCE(:facilityId, :parameterFacilityId) " +
        "AND b.facility_id = COALESCE(:facilityId, :parameterFacilityId) " +
        "AND a.physician_id = b.physician_id " +
        "AND b.clinic_code = :sourceCode " +
        "AND a.status IS NULL " +
        "AND a.language_id = :languageId " +
        "AND :sourceType IN ('C') " +
        "AND :mPhysReqd = 'Y' " +
        "UNION " +
        "SELECT ref_consultant_id AS physicianId, short_name AS shortName " +
        "FROM rl_consultants_lang_vw " +
        "WHERE COALESCE(status, 'E') <> 'S' " +
        "AND language_id = :languageId " +
        "AND :sourceType = 'E' " +
        "AND COALESCE(:ndHmcYn, 'N') = 'Y' " +
        "UNION " +
        "SELECT ref_consultant_id AS physicianId, short_name AS shortName " +
        "FROM rl_consultants_his_lang_vw " +
        "WHERE COALESCE(status, 'E') <> 'S' " +
        "AND language_id = :languageId " +
        "AND :sourceType = 'E' " +
        "AND COALESCE(:ndHmcYn, 'N') = 'N' " +
        "AND (ref_source_code = :sourceCode " +
        "OR (:episodeType = 'H' " +
        "AND COALESCE(lab_pract_category, 'E') = 'H' " +
        "AND facility_id = COALESCE(:orderedFacilityId, :parameterFacilityId))) " +
        "UNION " +
        "SELECT physician_id AS physicianId, short_name AS shortName " +
        "FROM sy_physician_mast_lang_vw " +
        "WHERE facility_id = COALESCE(:facilityId, :parameterFacilityId) " +
        "AND language_id = :languageId " +
        "AND status IS NULL " +
        "AND :sourceType = 'C' " +
        "ORDER BY 2 ",
        nativeQuery = true)
    List<Object[]> findPhysiciansforSourceTypeWC(
        @Param("facilityId") String facilityId,
        @Param("parameterFacilityId") String parameterFacilityId,
        @Param("languageId") String languageId,
        @Param("sourceType") String sourceType,
        @Param("mPhysReqd") String mPhysReqd,
        @Param("sourceCode") String sourceCode,
        @Param("ndHmcYn") String ndHmcYn,
        @Param("episodeType") String episodeType,
        @Param("orderedFacilityId") String orderedFacilityId
    );
    @Query(value = "SELECT SHORT_NAME " +
            "            FROM SY_PHYSICIAN_MAST_LANG_VW " +
            "           WHERE FACILITY_ID = :facilityId " +
            "             AND PHYSICIAN_ID = :physicianCode " +
            "             and LANGUAGE_ID= :languageId", nativeQuery = true)
    String getDoctorName(@Param("facilityId") String facilityId,
                         @Param("physicianCode")String physicianCode,
                         @Param("languageId") String languageId);


    @Query("SELECT new com.patient.dto.ShortNameAndStatusDTO(c.shortName, c.status) " +
            "FROM ConsultantDescription c " +
            "WHERE c.facilityId = :facilityId " +
            "AND c.physicianId = :consultCode " +
            "AND c.languageId = :languageId")
    ShortNameAndStatusDTO fetchConsultDescriptionByFacilityIdAndLanguageId(@Param("facilityId") String facilityId,
                                                                           @Param("consultCode") String physicianId,
                                                                           @Param("languageId") String languageId);


}

