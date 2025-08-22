package com.result.repository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import com.emlis.common.dto.SectionDTO;
import com.result.dto.SectionControlDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlSectionCtl;

@Repository
public interface RlSectionCtlRepository extends JpaRepository<RlSectionCtl, Long> {
	@Query("SELECT COALESCE(r.reportOnlyOnCompYn, 'N') FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
	String getPrintStatus(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query("SELECT COALESCE(r.printUrgentYn, 'N') " + "FROM RlSectionCtl r "
			+ "WHERE r.operatingFacilityId = :facilityId " + "AND r.sectionCode = :sectionCode")
	String getPrintUrgentYn(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query("SELECT tatCutoffPercent r FROM RlSectionCtl r WHERE r.sectionCode = :sectionCode")
	Integer findtatCutOffPercent(@Param("sectionCode") String sectionCode);
	
	@Query("SELECT COALESCE(categoryUsedYn, 'N'), COALESCE(userPrintCodeYn, 'N') FROM RlSectionCtl r WHERE  r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
	Map<String, Object> getCategoryUsedandUserprint(@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode);

			@Query("SELECT COALESCE(r.specimenLockYn, 'N') FROM RlSectionCtl r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
	String getSpecimenLockYn(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query("select r from RlSectionCtl r where r.notifiFreqForEnc=:notifiFreqForEnc and r.operatingFacilityId=:operatingFacilityId ")
	RlSectionCtl getRlSectionCtl(String notifiFreqForEnc, String operatingFacilityId);
	Optional<RlSectionCtl> findBySectionCodeAndOperatingFacilityId(String sectionCode,String facilityId);

	@Query(value = "SELECT * FROM RL_SECTION_CTL WHERE SECTION_CODE = :sectionCode AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	RlSectionCtl findBySectionCodeAndFacilityId(@Param("sectionCode") String sectionCode, @Param("facilityId") String facilityId);
	
	@Query("SELECT COALESCE(r.includeSampleCategory, 'N'), COALESCE(r.autoCopyGrossText, 'N') " +
		       "FROM RlSectionCtl r " +
		       "WHERE r.sectionCode = :ndSectionCode")
		Object[] findSectionControlValues(String ndSectionCode);

	@Query(value = """
    SELECT REVIEW_RESULT_YN AS reviewResult, EDITOR_TEXTUAL_RESULT_YN AS sectionWord, NVL(REPORT_ENTIRE_SPEC_YN, 'N') AS reportEntireSpec
    FROM RL_SECTION_CTL
    WHERE OPERATING_FACILITY_ID = :facilityId
      AND SECTION_CODE = :sectionCode
    """, nativeQuery = true)
	SectionDTO findSectionCtlDetails(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);


	@Query(value = "SELECT REVIEW_RESULT_YN, EDITOR_TEXTUAL_RESULT_YN, NVL(REPORT_ENTIRE_SPEC_YN, 'N') " +
			"FROM RL_SECTION_CTL WHERE OPERATING_FACILITY_ID = :facilityId AND SECTION_CODE = :sectionCode", nativeQuery = true)
	Object[] getSectionCtlDetails(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query("SELECT r.editorTextualResultYn FROM RlSectionCtl r " +
			"WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
	String findEditorTextualResultYnByFacilityIdAndSectionCode(@Param("facilityId") String facilityId,
															   @Param("sectionCode") String sectionCode);

	@Query(value = "SELECT DISPLAY_MARKERS_YN FROM RL_SECTION_CTL WHERE SECTION_CODE = :sectionCode AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	String getDiplayMarkersFlag(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query("SELECT new com.result.dto.SectionControlDTO(" +
			"       COALESCE(r.includeSampleCategory, 'N'), " +
			"       COALESCE(r.autoCopyGrossText, 'N')) " +
			"FROM RlSectionCtl r " +
			"WHERE r.sectionCode = :sectionCode AND r.operatingFacilityId =:operatingFacilityId ")
	Optional<SectionControlDTO> findSectionControlDTOBySectionCode(@Param("sectionCode") String sectionCode,@Param("operatingFacilityId") String operatingFacilityId);

	@Query("SELECT r.enableSlideImgYn from RlSectionCtl r WHERE r.sectionCode = :sectionCode AND r.operatingFacilityId <> 'DF'")
	String getEnableDisableHistoImgButton(@Param("sectionCode") String sectionCode);

	@Query("SELECT r.editorTextualResultYn FROM RlSectionCtl r WHERE r.sectionCode = :sectionCode AND r.operatingFacilityId = :operatingFacilityId")
	String getEditorTextualResultYn(
			@Param("sectionCode") String sectionCode,
			@Param("operatingFacilityId") String operatingFacilityId
	);

	@Query("SELECT r.imageFileHomeIdr FROM RlSectionCtl r WHERE r.sectionCode = :sectionCode AND r.operatingFacilityId =:facilityId")
	String getFilePath(@Param("facilityId") String facilityId,@Param("sectionCode") String sectionCode);
}
