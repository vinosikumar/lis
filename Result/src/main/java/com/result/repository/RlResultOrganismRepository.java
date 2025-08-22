package com.result.repository;

import com.result.model.RlResultOrganism;
import com.result.model.compositekeys.RlResultOrganismId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;


public interface RlResultOrganismRepository extends JpaRepository<RlResultOrganism, RlResultOrganismId> {

	@Query(value = "SELECT COUNT(*) FROM RL_RESULT_ORGANISM WHERE PATIENT_ID = :patientId AND SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId AND GROUP_TEST_CODE = :groupTestCode AND TEST_CODE = :testCode", nativeQuery = true)
	int countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId,
			@Param("groupTestCode") String groupTestCode, @Param("testCode") String testCode);
	@Query("select r from RlResultOrganism r where r.id.specimenNo=:specimenNo and r.id.testCode=:testCode")
	RlResultOrganism getRlResultOrganism(Long specimenNo, String testCode);

	@Modifying
	@Transactional
	@Query("UPDATE RlResultOrganism r " +
			"SET r.resultReleaseTypeInd = 'F' " +
			"WHERE r.id.specimenNo = :specimenNo " +
			"AND r.id.testCode = :testCode")
	int updateResultReleaseTypeToFinal(@Param("specimenNo") Long specimenNo,
									   @Param("testCode") String testCode);
}