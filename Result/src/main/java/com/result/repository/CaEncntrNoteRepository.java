package com.result.repository;

import java.util.Optional;

import com.result.dto.CompressNoteDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.CaEncountrNote;

public interface CaEncntrNoteRepository extends JpaRepository<CaEncountrNote, String> {
	@Query("SELECT n FROM CaEncountrNote n WHERE n.accessionNum = :contrModAccessionNum ORDER BY n.accessionNum DESC")
	Optional<CaEncountrNote> findTopByContrModAccessionNumOrderByAccessionNumDesc(
			@Param("contrModAccessionNum") String contrModAccessionNum);

	@Query("SELECT new com.result.dto.CompressNoteDto(c.compressNoteContentYn, c.compressNoteContent) " +
			"FROM CaEncountrNote c " +
			"WHERE c.facilityId = :facilityId " +
			"AND c.accessionNum = CONCAT(:pFacility, :facilityId, :pSpecimenNo, :pTestCode, :pLineNo) " +
			"AND c.accessionNum = (" +
			"   SELECT MAX(c2.accessionNum) " +
			"   FROM CaEncountrNote c2 " +
			"   WHERE c2.accessionNum = CONCAT(:pFacility, :facilityId, :pSpecimenNo, :pTestCode, :pLineNo)" +
			")")
	CompressNoteDto findCompressNoteContent(@Param("facilityId") String facilityId,
											@Param("pFacility") String pFacility,
											@Param("pSpecimenNo") String pSpecimenNo,
											@Param("pTestCode") String pTestCode,
											@Param("pLineNo") Integer pLineNo);

	@Query("SELECT new com.result.dto.CompressNoteDto(c.compressNoteContentYn, c.compressNoteContent) " +
			"FROM CaEncountrNote c " +
			"WHERE c.facilityId = :facilityId " +
			"AND c.accessionNum = CONCAT(:facilityId, :specimenNo, :testCode, :lineNo) " +
			"AND c.markedInErrorById IS NULL " +
			"AND c.accessionNum = (" +
			"    SELECT MAX(c2.accessionNum) " +
			"    FROM CaEncountrNote c2 " +
			"    WHERE c2.accessionNum = CONCAT(:facilityId, :specimenNo, :testCode, :lineNo)" +
			")")
	CompressNoteDto findCompressNoteContentIgnoreError(@Param("facilityId") String facilityId,
													   @Param("specimenNo") String specimenNo,
													   @Param("testCode") String testCode,
													   @Param("lineNo") Integer lineNo);


	@Query(value = """
			SELECT
				accession_num
						              INTO
				v_accession_num
			FROM
				ca_encntr_note
			WHERE
				facility_id = :lOrdFacilityId
				AND contr_mod_accession_num = :contrModAccession
			""", nativeQuery = true)
	String findAccessionNumber(@Param("lOrdFacilityId") String lOrdFacilityId,
							   @Param("contrModAccession") String contrModAccession);


	@Query(value = """
			SELECT
				accession_num
			FROM
				ca_encntr_note
			WHERE
				facility_id = :lOrdFacilityId
				AND MARKED_IN_ERROR_BY_ID IS NULL
				AND ROWNUM = 1
				AND contr_mod_accession_num = :contrModAccession
			""", nativeQuery = true)
	String findAccessionNumberWithRowNum(@Param("lOrdFacilityId") String lOrdFacilityId,
										 @Param("contrModAccession") String contrModAccession);

}
