package com.result.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.result.dto.TextResultDto;
import com.result.model.RlOleResultText;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RlOleResultTextRepository extends JpaRepository<RlOleResultText, Long> {
	Optional<RlOleResultText> findByOperatingFacilityIdAndPatientIdAndSpecimenNoAndTestCodeAndSerialNo(String facility,
			String patientId, Long specimenNo, String testCode, int serialNo);

	@Query("select r from RlOleResultText r where r.patientId=:patientId and r.specimenNo=:specimenNo and r.operatingFacilityId=:operatingFacilityId and r.groupTestCode=:groupTestCode and r.testCode=:testCode ")
	RlOleResultText getRlOleResText(String patientId, Long specimenNo, String operatingFacilityId, String groupTestCode,
			String testCode);

	@Query("""
		    SELECT new com.result.dto.TextResultDto(
		        r.resultFileId, r.templateName, r.testCode, r.groupTestCode, r.serialNo
		    )
		    FROM RlOleResultText r
		    WHERE r.patientId = :patientId
		      AND r.specimenNo = :specimenNo
		      AND r.operatingFacilityId = :facilityId
		      AND (
		          r.groupTestCode IN (
		              SELECT d.id.testCode
		              FROM RlRequestDetail d
		              WHERE d.id.patientId = :patientId
		                AND d.id.specimenNo = :specimenNo
		                AND d.id.operatingFacilityId = :facilityId
		                AND (d.resultStatus = 'R' OR d.resultStatus IS NULL)
		          )
		          OR
		          r.groupTestCode IN (
		              SELECT t.testCode
		              FROM RlTestCode t
		              WHERE (t.profileYn = 'Y' OR t.profileYn IS NULL)
		          )
		      )
		    """)
		List<TextResultDto> findDocuments(String patientId, Long specimenNo, String facilityId);

	@Transactional
	@Modifying
	@Query("UPDATE RlOleResultText r " +
			"SET r.compressNoteContentYn = :compressYn, " +
			"r.resultDataHtmlCompress = :compressData " +
			"WHERE r.operatingFacilityId = :facility " +
			"AND r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.testCode = :testCode " +
			"AND r.serialNo = 1")
	int updateResultText(@Param("compressYn") String compressYn,
						 @Param("compressData") String compressData,
						 @Param("facility") String facility,
						 @Param("patientId") String patientId,
						 @Param("specimenNo") String specimenNo,
						 @Param("testCode") String testCode);


}
