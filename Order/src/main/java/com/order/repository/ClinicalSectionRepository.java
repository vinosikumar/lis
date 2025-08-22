package com.order.repository;

import com.order.dto.ClinicalDescDTO;
import com.order.dto.ClinicalDescriptionDTO;
import com.order.model.ClinicalSection;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The interface Clinical section repository.
 */
@Repository
public interface ClinicalSectionRepository extends JpaRepository<ClinicalSection, String> {

  /**
   * Gets clinical history.
   *
   * @param clinicalTextCode the clinical text code
   * @param languageId       the language id
   * @param sectionCode      the section code
   * @return the clinical history
   */
  @Query("SELECT c " +
      "FROM ClinicalSection c " +
      "WHERE c.sectionCode = :sectionCode " +
      "AND c.clinicalTextCode = :clinicalTextCode " +
      "AND c.languageId = :languageId")
  Optional<ClinicalSection> getClinicalHistory(@Param("clinicalTextCode") String clinicalTextCode,
                                              @Param("languageId") String languageId,
                                              @Param("sectionCode") String sectionCode);

  /**
   * Gets clinical text code and description.
   *
   * @param sectionCode the section code
   * @param languageId  the language id
   * @return the clinical text code and description
   */
  @Query(value = "SELECT clinical_text_code, long_desc, clinical_text " +
          "FROM RL_CLINICAL_TEXT_CODE_LANG_VW " +
          "WHERE section_code = :sectionCode " +
          "AND language_id = :languageId " +
          "AND NVL(status, '!') <> 'S' " +
          "ORDER BY long_desc", nativeQuery = true)
  List<Object[]> getClinicalTextCodeAndDescription(@Param("sectionCode") String sectionCode,
                                                   @Param("languageId") String languageId);


  /**
   * Gets clinical description.
   *
   * @param clinicalTextCode the clinical text code
   * @param sectionCode      the section code
   * @param languageId       the language id
   * @return the clinical description
   */
  @Query("SELECT r.longDesc FROM ClinicalSection r " +
      "WHERE r.clinicalTextCode = :clinicalTextCode " +
      "AND r.sectionCode = :sectionCode " +
      "AND r.languageId = :languageId")
  String getClinicalDescription(@Param("clinicalTextCode") String clinicalTextCode, @Param("sectionCode") String sectionCode, @Param("languageId") String languageId);

  /**
   * Find by clinical text code optional.
   *
   * @param sectionCode      the section code
   * @param clinicalTextCode the clinical text code
   * @param languageId       the language id
   * @return the optional
   */
  @Query("SELECT new com.order.dto.ClinicalDescDTO(c.longDesc, c.clinicalText, COALESCE(c.status, '!')) " +
          "FROM ClinicalSection c " +
          "WHERE c.sectionCode = :sectionCode " +
          "AND c.clinicalTextCode = :clinicalTextCode " +
          "AND c.languageId = :languageId")
  Optional<ClinicalDescDTO> findByClinicalTextCode(
          @Param("sectionCode") String sectionCode,
          @Param("clinicalTextCode") String clinicalTextCode,
          @Param("languageId") String languageId);
  

    @Query("SELECT new com.order.dto.ClinicalDescriptionDTO(r.longDesc, r.clinicalText || ' ' || COALESCE(r.status, '!')) " +
        "FROM ClinicalSection r " +
        "WHERE r.clinicalTextCode = :clinicalTextCode " +
        "  AND r.sectionCode = :sectionCode " +
        "  AND r.languageId = :languageId")
    Optional<ClinicalDescriptionDTO> getClinicalDescAsString(@Param("clinicalTextCode") String clinicalTextCode,
                                                             @Param("sectionCode") String sectionCode,
                                                             @Param("languageId") String languageId);

  @Query(value = "SELECT STATUS " +
          "FROM RL_CLINICAL_TEXT_CODE_LANG_VW " +
          "WHERE CLINICAL_TEXT_CODE = :clinicalTextCode " +
          "AND SECTION_CODE = :sectionCode " +
          "AND LANGUAGE_ID = :languageId",
          nativeQuery = true)
  String findStatusByClinicalTextCodeAndSectionCodeAndLanguageId(
          @Param("clinicalTextCode") String clinicalTextCode,
          @Param("sectionCode") String sectionCode,
          @Param("languageId") String languageId);

  @Transactional
  @Modifying
  @Query("INSERT INTO ClinicalSection (sectionCode, clinicalTextCode, shortDesc, longDesc, clinicalText, " +
          "addedById, modifiedById, addedDate, modifiedDate, addedAtWsNo, addedFacilityId, modifiedAtWsNo, modifiedFacilityId) " +
          "VALUES (:sectionCode, :clinicalTextCode, :shortDesc, :longDesc, :clinicalText, :user, :user, CURRENT_TIMESTAMP, " +
          "CURRENT_TIMESTAMP, :wsNo, :facilityId, :wsNo, :facilityId)")
  void insertClinicalSection(@Param("sectionCode") String sectionCode,
                             @Param("clinicalTextCode") String clinicalTextCode,
                             @Param("shortDesc") String shortDesc,
                             @Param("longDesc") String longDesc,
                             @Param("clinicalText") String clinicalText,
                             @Param("user") String user,
                             @Param("wsNo") String wsNo,
                             @Param("facilityId") String facilityId);


  @Query(value = """
    SELECT 
        long_desc AS "longDesc", 
        clinical_text AS "clinical_text", 
        NVL(status, '!') AS "status"
    FROM 
        RL_CLINICAL_TEXT_CODE_LANG_VW
    WHERE 
        section_code = :sectionCode
        AND clinical_text_code = :clinicalTextCode
        AND language_id = :languageId
    """,
          nativeQuery = true)
  Map<String, Object> findClinicalText(
          @Param("sectionCode") String sectionCode,
          @Param("clinicalTextCode") String clinicalTextCode,
          @Param("languageId") String languageId);

}
