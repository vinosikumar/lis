package com.order.repository;

import com.order.dto.ClinicalTextDto;
import com.order.model.ClinicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface Clinical record repository.
 */
@Repository
public interface ClinicalRecordRepository extends JpaRepository<ClinicalRecord, String> {

  /**
   * Gets clinical record.
   *
   * @param specimenId the specimen id
   * @param facilityId the facility id
   * @param patientId  the patient id
   * @return the clinical record
   */
  @Query("SELECT c " +
      "FROM ClinicalRecord c " +
      "WHERE c.operatingFacilityId = :facilityId " +
      "AND c.specimenNo = :specimenId " +
      "AND c.patientId = :patientId")
  Optional<ClinicalRecord> getClinicalRecord(@Param("specimenId") Long specimenId,
                                            @Param("facilityId") String facilityId,
                                            @Param("patientId") String patientId);

  /**
   * Populate clinical history list.
   *
   * @param patientId  the patient id
   * @param specimenNo the specimen no
   * @param facilityId the facility id
   * @return the list
   */
  @Query("SELECT DISTINCT r.specimenNo " +
      "FROM ClinicalRecord r " +
      "WHERE r.patientId = :patientId " +
      "AND r.specimenNo <> COALESCE(:headerSpecimenNo, 0) " +
      "AND r.operatingFacilityId = :facilityId " +
      "ORDER BY r.specimenNo")
  List<String> populateClinicalHistory(@Param("patientId") String patientId,
                                       @Param("headerSpecimenNo") Long specimenNo,
                                       @Param("facilityId") String facilityId);

  /**
   * Gets comments for patient.
   *
   * @param specimenNo the specimen no
   * @param patientId  the patient id
   * @return the comments for patient
   */
  @Query("SELECT DISTINCT new com.order.dto.ClinicalTextDto(r.clinicalTextCode, r.clinicalText) " +
		  "FROM ClinicalRecord r " +
		  "WHERE r.specimenNo = :specimenNo " +
		  "AND r.patientId = :patientId " +
		  "ORDER BY r.clinicalTextCode")
  List<ClinicalTextDto> getCommentsForPatient(@Param("specimenNo") Long specimenNo,
                                        @Param("patientId") String patientId);

	@Query(value = """
			    SELECT COUNT(*) FROM RL_PATIENT_CLINICAL_TEXT
			    WHERE specimen_no = :specimenNo
			    AND OPERATING_FACILITY_ID = :facilityId
			    AND clinical_text_code = :clinicalTextCode
			""", nativeQuery = true)
	int countBySpecimenNoAndFacilityIdAndClinicalTextCode(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("clinicalTextCode") String clinicalTextCode);

	@Query(value = """
			    SELECT long_desc, clinical_text, NVL(status, '!')
			    FROM RL_CLINICAL_TEXT_CODE_LANG_VW
			    WHERE section_code = :sectionCode
			    AND clinical_text_code = :clinicalTextCode
			    AND language_id = :languageId
			""", nativeQuery = true)
	Object[] findClinicalDescription(@Param("sectionCode") String sectionCode,
			@Param("clinicalTextCode") String clinicalTextCode, @Param("languageId") String languageId);

	@Query("""
			    SELECT COALESCE(MAX(c.serialNo), 1) 
			    FROM ClinicalRecord c 
			    WHERE c.specimenNo = :specimenNo 
			    AND c.operatingFacilityId = :facilityId
			""")
	int findMaxSerialNo(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

	@Query("""
			    SELECT COUNT(c) 
			    FROM ClinicalRecord c 
			    WHERE c.specimenNo = :specimenNo 
			    AND c.operatingFacilityId = :facilityId 
			    AND c.clinicalTextCode = '1'
			""")
	int countBySpecimenNoAndFacilityIdAndClinicalTextCode(
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId
	);
}