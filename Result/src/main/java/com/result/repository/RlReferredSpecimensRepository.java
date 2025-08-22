package com.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.RlReferredSpecimens;

public interface RlReferredSpecimensRepository extends JpaRepository<RlReferredSpecimens, String> {

	@Query("SELECT r FROM RlReferredSpecimens r " + "WHERE r.specimenNo = :specimenNo "
			+ "AND r.patientId = :patientId "
			+ "AND r.testCode = CASE WHEN :groupTestCode = :testCode THEN :testCode ELSE :groupTestCode END "
			+ "AND r.operatingFacilityId = :facilityId " + "AND r.sectionCode = :sectionCode")
	Optional<RlReferredSpecimens> findSpecimenDetails(@Param("specimenNo") Long specimenNo,
			@Param("patientId") String patientId, @Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode, @Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode);
	
	@Query("SELECT r FROM RlReferredSpecimens r " +
	           "WHERE r.specimenNo = :specimenNo " +
	           "AND r.patientId = :patientId " +
	           "AND r.testCode = :testCode " +
	           "AND r.operatingFacilityId = :operatingFacilityId")
	RlReferredSpecimens findReferredSpecimen(
	            @Param("specimenNo") Long specimenNo,
	            @Param("patientId") String patientId,
	            @Param("testCode") String testCode,
	            @Param("operatingFacilityId") String operatingFacilityId);

	@Query("SELECT COUNT(r) FROM RlReferredSpecimens r " +
			"WHERE r.operatingFacilityId = :facilityId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.testCode = :testCode " +
			"AND r.sectionCode = :sectionCode")
	int countReferredSpecimens(@Param("facilityId") String facilityId,
								@Param("specimenNo") String specimenNo,
								@Param("testCode") String testCode,
								@Param("sectionCode") String sectionCode);

	@Query("SELECT COUNT(r) FROM RlReferredSpecimens r " +
			"WHERE r.operatingFacilityId = :operatingFacilityId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.patientId = :patientId " +
			"AND r.testCode = :testCode " +
			"AND r.sentDate IS NOT NULL")
	int countReferredSpecimensWhenDateIsNotNull(@Param("operatingFacilityId") String operatingFacilityId,
								@Param("specimenNo") String specimenNo,
								@Param("patientId") String patientId,
								@Param("testCode") String testCode);

}


