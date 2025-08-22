package com.registration.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.registration.model.RlReferredSpecimens;
import com.registration.model.compositekeys.RlReferredSpecimensId;

public interface RlReferredSpecimensRepository extends JpaRepository<RlReferredSpecimens, RlReferredSpecimensId> {

	@Query("SELECT r FROM RlReferredSpecimens r " + 
			"WHERE r.id.specimenNo = :specimenNo " +
			"AND r.patientId = :patientId " +
			"AND r.id.testCode = CASE WHEN :groupTestCode = :testCode THEN :testCode ELSE :groupTestCode END " +
			"AND r.id.operatingFacilityId = :facilityId " + 
			"AND r.sectionCode = :sectionCode")
	Optional<RlReferredSpecimens> findSpecimenDetails(@Param("specimenNo") Long specimenNo,
			@Param("patientId") String patientId, @Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode, @Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode);
	
	@Query("SELECT r FROM RlReferredSpecimens r " +
	           "WHERE r.id.specimenNo = :specimenNo " +
	           "AND r.patientId = :patientId " +
	           "AND r.id.testCode = :testCode " +
	           "AND r.id.operatingFacilityId = :operatingFacilityId")
	RlReferredSpecimens findReferredSpecimen(
	            @Param("specimenNo") Long specimenNo,
	            @Param("patientId") String patientId,
	            @Param("testCode") String testCode,
	            @Param("operatingFacilityId") String operatingFacilityId);

	@Query("SELECT COUNT(r) FROM RlReferredSpecimens r " +
			"WHERE r.id.operatingFacilityId = :facilityId " +
			"AND r.id.specimenNo = :specimenNo " +
			"AND r.id.testCode = :testCode " +
			"AND r.sectionCode = :sectionCode")
	int countReferredSpecimens(@Param("facilityId") String facilityId,
								@Param("specimenNo") String specimenNo,
								@Param("testCode") String testCode,
								@Param("sectionCode") String sectionCode);

}


