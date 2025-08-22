package com.result.repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.RlInfectionStatDTO;
import com.result.model.RlInfectionStat;

import jakarta.transaction.Transactional;

@Repository
public interface RlInfectionStatRepository extends JpaRepository<RlInfectionStat, String> {

	@Query(value = """
			SELECT patient_id, specimen_no, organism_report_date, rowid
			FROM RL_INFECTION_STAT
			WHERE operating_facility_id = :facilityId
			AND source_code = :sourceCode
			AND source_type = :sourceType
			AND organism_code = :organismCode
			AND COALESCE(antibiotic_code, '`') = COALESCE(:antibioticCode, COALESCE(antibiotic_code, '`'))
			AND COALESCE(sensitivity_ind, '`') = COALESCE(:sensitivityInd, COALESCE(sensitivity_ind, '`'))
			AND COALESCE(include_report_yn, 'N') = 'Y'
			""", nativeQuery = true)
	List<RlInfectionStatDTO> getInfectionStats(@Param("facilityId") String facilityId,
			@Param("sourceCode") String sourceCode, @Param("sourceType") String sourceType,
			@Param("organismCode") String organismCode, @Param("antibioticCode") String antibioticCode,
			@Param("sensitivityInd") String sensitivityInd);

//	Optional<Object[]> dates = rlInfectionStatRepository.findReportAndAddedDate(facilityId, sourceCode, sourceType,
//			organismCode, antibioticCode, sensitivityInd, patientId,organismReportDate, vSpecDate);

	@Query(value = "SELECT NVL(MIN(organism_report_date), :specDate), " + "NVL(MIN(added_date), :specDate)"
			+ "FROM RL_INFECTION_STAT " + "WHERE operating_facility_id = :facilityId "
			+ "AND source_code = :sourceCode " + "AND source_type = :sourceType " + "AND organism_code = :organismCode "
			+ "AND NVL(antibiotic_code, '`') = NVL(:antibioticCode, NVL(antibiotic_code, '`')) "
			+ "AND NVL(sensitivity_ind, '`')  = NVL(:sensitivityInd, NVL(sensitivity_ind, '`')) "
			+ "AND patient_id = :patientId", nativeQuery = true)
	Optional<Object[]> findReportAndAddedDate(@Param("facilityId") String facilityId,
			@Param("sourceCode") String sourceCode, @Param("sourceType") String sourceType,
			@Param("organismCode") String organismCode, @Param("antibioticCode") String antibioticCode,
			@Param("sensitivityInd") String sensitivityInd, @Param("patientId") String patientId,
			@Param("specDate") String specDate);

	// Query to update include_report_yn (Equivalent to UPDATE)
	@Modifying
	@Query(value = "UPDATE RL_INFECTION_STAT " + "SET include_report_yn = 'Y' "
			+ "WHERE operating_facility_id = :facilityId " + "AND patient_id = :patientId "
			+ "AND organism_report_date = :reportDate " + "AND source_code = :sourceCode "
			+ "AND source_type = :sourceType " + "AND organism_code = :organismCode "
			+ "AND NVL(antibiotic_code, '`') = NVL(:antibioticCode, NVL(antibiotic_code, '`')) "
			+ "AND NVL(sensitivity_ind, '`')  = NVL(:sensitivityInd, NVL(sensitivity_ind, '`')) "
			+ "AND added_date = :addedDate", nativeQuery = true)
	void updateIncludeReport(@Param("facilityId") String facilityId, @Param("patientId") String patientId,
			@Param("reportDate") String reportDate, @Param("sourceCode") String sourceCode,
			@Param("sourceType") String sourceType, @Param("organismCode") String organismCode,
			@Param("antibioticCode") String antibioticCode, @Param("sensitivityInd") String sensitivityInd,
			@Param("addedDate") String addedDate);

	// Query to fetch organism count and report date (Equivalent to SELECT INTO)
	@Query(value = "SELECT COUNT(1), NVL(MIN(organism_report_date), :specDate) " + "FROM RL_INFECTION_STAT "
			+ "WHERE operating_facility_id = :facilityId " + "AND source_code = :sourceCode "
			+ "AND source_type = :sourceType " + "AND organism_code = :organismCode "
			+ "AND NVL(antibiotic_code, '`') = NVL(:antibioticCode, NVL(antibiotic_code, '`')) "
			+ "AND NVL(sensitivity_ind, '`') = NVL(:sensitivityInd, NVL(sensitivity_ind, '`')) "
			+ "AND NVL(include_report_yn, 'N') = 'Y'", nativeQuery = true)
	Optional<Object[]> findOrganismCountAndReportDate(@Param("facilityId") String facilityId,
			@Param("sourceCode") String sourceCode, @Param("sourceType") String sourceType,
			@Param("organismCode") String organismCode, @Param("antibioticCode") String antibioticCode,
			@Param("sensitivityInd") String sensitivityInd, @Param("specDate") String specDate);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM RL_INFECTION_STAT " + "WHERE operating_facility_id = :facilityId "
			+ "AND source_code = :sourceCode " + "AND source_type = :sourceType " + "AND organism_code = :organismCode "
			+ "AND COALESCE(antibiotic_code, '`') = COALESCE(:antibioticCode, antibiotic_code, '`') "
			+ "AND COALESCE(sensitivity_ind, '`') = COALESCE(:sensitivityInd, sensitivity_ind, '`') "
			+ "AND organism_report_date < (CAST(:specDate AS DATE) + 1) - :infectDuration", nativeQuery = true)
	void deleteOldRecords(@Param("facilityId") String facilityId, @Param("sourceCode") String sourceCode,
			@Param("sourceType") String sourceType, @Param("organismCode") String organismCode,
			@Param("antibioticCode") String antibioticCode, @Param("sensitivityInd") String sensitivityInd,
			@Param("infectDuration") int infectDuration, @Param("specDate") String specDate);

	@Query(value = "SELECT COUNT(*) FROM RL_INFECTION_STAT " + "WHERE operating_facility_id = :facilityId "
			+ "AND patient_id = :patientId " + "AND organism_report_date > (TRUNC(SYSDATE) - :infectDuration) "
			+ "AND organism_code = :organismCode "
			+ "AND NVL(antibiotic_code, '`') = NVL(:antibioticCode, NVL(antibiotic_code, '`')) "
			+ "AND NVL(sensitivity_ind, '`') = NVL(:sensitivityInd, NVL(sensitivity_ind, '`'))", nativeQuery = true)
	int countInfectionStatus(@Param("facilityId") String facilityId, @Param("patientId") String patientId,
			@Param("organismCode") String organismCode, @Param("antibioticCode") String antibioticCode,
			@Param("sensitivityInd") String sensitivityInd, @Param("infectDuration") int infectDuration);

	@Query(value = "SELECT COUNT(*) FROM RL_INFECTION_STAT " + "WHERE operating_facility_id = :facilityId "
			+ "AND patient_id = :patientId " + "AND organism_report_date = :organismReportDate "
			+ "AND organism_code = :organismCode " + "AND specimen_no = :specimenNo", nativeQuery = true)
	int countByFacilityAndPatient(@Param("facilityId") String facilityId, @Param("patientId") String patientId,
			@Param("organismReportDate") String organismReportDate, @Param("organismCode") String organismCode,
			@Param("specimenNo") String specimenNo);

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_INFECTION_STAT "
			+ "(operating_facility_id, source_type, source_code, organism_code, antibiotic_code, "
			+ "sensitivity_ind, organism_report_count, organism_report_date, "
			+ "include_report_yn, specimen_no, patient_id, group_test_code, test_code, "
			+ "added_date, added_by_id, added_at_ws_no, added_facility_id) " + "VALUES "
			+ "(:facilityId, :sourceType, :sourceCode, :organismCode, :antibioticCode, "
			+ ":sensitivityInd, 1, :specDate, :includeReportYn, "
			+ ":specimenNo, :patientId, :groupTestCode, :testCode, "
			+ "CURRENT_TIMESTAMP, :user, :wsNo, :addedFacilityId)", nativeQuery = true)
	void insertInfectionStat(@Param("facilityId") String facilityId, @Param("sourceType") String sourceType,
			@Param("sourceCode") String sourceCode, @Param("organismCode") String organismCode,
			@Param("antibioticCode") String antibioticCode, @Param("sensitivityInd") String sensitivityInd,
			@Param("specDate") String specDate, @Param("includeReportYn") String includeReportYn,
			@Param("specimenNo") String specimenNo, @Param("patientId") String patientId,
			@Param("groupTestCode") String groupTestCode, @Param("testCode") String testCode,
			@Param("user") String user, @Param("wsNo") String wsNo, @Param("addedFacilityId") String addedFacilityId);
	
	@Query(value = "SELECT rl_infection_ctl_seq.nextval FROM DUAL", nativeQuery = true)
	Long getNextSequenceValue();

}
