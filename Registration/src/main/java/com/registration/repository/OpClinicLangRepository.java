package com.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.registration.model.OpClinicLang;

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
      @Param("sourceCode") String sourceCode, @Param("languageId") String languageId);
}