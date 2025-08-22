package com.result.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.result.model.RlInfectionListDtl;
import jakarta.transaction.Transactional;

public interface RlInfectionListDtlRepository extends JpaRepository<RlInfectionListDtl, Long> {

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_INFECTION_LIST_DTL (OPERATING_FACILITY_ID, SEQUENCE_NO, PATIENT_ID, SPECIMEN_NO, ORGANISM_REPORT_DATE) "
			+ "VALUES (:facilityId, :sequenceNo, :patientId, :specimenNo, :organismReportDate)", nativeQuery = true)
	void insertIntoInfectionListDtl(@Param("facilityId") String facilityId, @Param("sequenceNo") Long sequenceNo,
			@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("organismReportDate") LocalDate localDate);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM RL_INFECTION_STAT WHERE ROWID = :rowId", nativeQuery = true)
	void deleteFromInfectionStat(@Param("rowId") String rowId);

}
