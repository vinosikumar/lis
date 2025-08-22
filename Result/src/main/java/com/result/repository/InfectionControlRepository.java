package com.result.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.result.dto.InfectionControlDTO;
import com.result.model.InfectionControl;

public interface InfectionControlRepository extends JpaRepository<InfectionControl, String> {
	
	@Query(value = """
		    SELECT A.ORGANISM_COUNT, A.ORGANISM_CODE, A.ANTIBIOTIC_CODE, 
		           A.SENSITIVITY_IND, A.INFECT_DURATION, A.SOURCE_CODE, A.SOURCE_TYPE
		    FROM RL_INFECTION_CONTROL A
		    WHERE A.OPERATING_FACILITY_ID = :facilityId
		    AND A.SOURCE_CODE = :sourceCode
		    AND A.SOURCE_TYPE = :sourceType
		""", nativeQuery = true)
	List<InfectionControlDTO> findByFacilityAndSourceNative(@Param("facilityId") String facilityId,
			@Param("sourceCode") String sourceCode, @Param("sourceType") String sourceType);

	// Query to update total_report_count and organism_start_date (Equivalent to UPDATE)
    @Modifying
    @Query(value = "UPDATE RL_INFECTION_CONTROL " +
                   "SET total_report_count = :organismCount, " +
                   "organism_start_date = :reportDate " +
                   "WHERE operating_facility_id = :facilityId " +
                   "AND source_code = :sourceCode " +
                   "AND source_type = :sourceType " +
                   "AND organism_code = :organismCode " +
                   "AND NVL(antibiotic_code, '`') = NVL(:antibioticCode, NVL(antibiotic_code, '`')) " +
                   "AND NVL(sensitivity_ind, '`') = NVL(:sensitivityInd, NVL(sensitivity_ind, '`'))",
           nativeQuery = true)
	void updateTotalReportCount(@Param("organismCount") int organismCount, @Param("reportDate") String reportDate,
			@Param("facilityId") String facilityId, @Param("sourceCode") String sourceCode,
			@Param("sourceType") String sourceType, @Param("organismCode") String organismCode,
			@Param("antibioticCode") String antibioticCode, @Param("sensitivityInd") String sensitivityInd);
    
    @Modifying
    @Query(value = "DELETE FROM RL_INFECTION_STAT " +
                   "WHERE operating_facility_id = :facilityId " +
                   "AND source_code = :sourceCode " +
                   "AND source_type = :sourceType " +
                   "AND patient_id = :patientId " +
                   "AND specimen_no = :specimenNo",
           nativeQuery = true)
	void deleteByFacilityAndSource(@Param("facilityId") String facilityId, @Param("sourceCode") String sourceCode,
			@Param("sourceType") String sourceType, @Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo);

}
