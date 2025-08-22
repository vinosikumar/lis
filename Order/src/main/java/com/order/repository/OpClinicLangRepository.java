package com.order.repository;

import com.order.dto.ClinicDetailsDTO;
import com.order.model.OpClinicLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Op clinic lang repository.
 */
@Repository
public interface OpClinicLangRepository extends JpaRepository<OpClinicLang, String> {


  /**
   * Gets op clinical when source equals c.
   *
   * @param facilityId the facility id
   * @param sourceCode the source code
   * @param languageId the language id
   * @return the op clinical when source equals c
   */
  @Query(value = "SELECT c FROM OpClinicLang c WHERE c.facilityId = :facilityId AND c.clinicCode = :sourceCode AND c.languageId = :languageId")
  OpClinicLang getOpClinicalWhenSourceEqualsC(@Param("facilityId") String facilityId,
                                              @Param("sourceCode") String sourceCode,
                                              @Param("languageId") String languageId);

  /**
   * Gets clinic details.
   *
   * @param facilityId the facility id
   * @param sourceCode the source code
   * @param languageId the language id
   * @return the clinic details
   */
  @Query("""
        SELECT new com.order.dto.ClinicDetailsDTO(
            o.longDesc, 
            CASE 
                WHEN o.effectiveStatus = 'E' THEN NULL 
                WHEN o.effectiveStatus = 'D' THEN 'S' 
                ELSE o.effectiveStatus 
            END,
            o.deptCode
        )
        FROM OpClinicLang o
        WHERE o.facilityId = :facilityId
          AND o.clinicCode = :sourceCode
          AND o.languageId = :languageId
    """)
  ClinicDetailsDTO getClinicDetails(
      @Param("facilityId") String facilityId,
      @Param("sourceCode") String sourceCode,
      @Param("languageId") String languageId
  );

}