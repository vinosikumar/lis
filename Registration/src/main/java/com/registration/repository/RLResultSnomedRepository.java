package com.registration.repository;


import com.registration.dto.CSpecSnomedrsDTO;
import com.registration.model.RLResultSnomed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RLResultSnomedRepository extends JpaRepository<RLResultSnomed, Long> {

	@Query("SELECT COUNT(r) FROM RLResultSnomed r WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo AND r.groupTestCode = :groupTestCode " +
			"AND r.testCode = :testCode AND r.operatingFacilityId = :operatingFacilityId")
	long countByPatientIdAndSpecimenNoAndGroupTestCodeAndTestCodeAndOperatingFacilityId(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode,
			@Param("operatingFacilityId") String operatingFacilityId);

	@Query("SELECT MAX(r.serialNo) FROM RLResultSnomed r WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo AND r.groupTestCode = :groupTestCode " +
			"AND r.testCode = :testCode AND r.operatingFacilityId = :operatingFacilityId")
	Optional<Integer> findMaxSerialNoByPatientIdAndSpecimenNoAndGroupTestCodeAndTestCodeAndOperatingFacilityId(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode,
			@Param("operatingFacilityId") String operatingFacilityId);

	@Query("SELECT new com.registration.dto.CSpecSnomedrsDTO(a.snomedCode, a.snomedCode2, COALESCE(a.serialNo, 0)) " +
			"FROM RLResultSnomed a " +
			"WHERE a.patientId = :patientId " +
			"AND a.specimenNo = :specimenNo " +
			"AND a.operatingFacilityId = :operatingFacilityId " +
			"AND a.groupTestCode = :groupTestCode " +
			"AND a.testCode = :testCode")
	List<CSpecSnomedrsDTO> findResultSnomedByFilters(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);

	@Query("SELECT COUNT(r) FROM RLResultSnomed r WHERE r.operatingFacilityId = :operatingFacilityId " +
			"AND r.specimenNo = :specimenNo AND r.testCode = :testCode AND r.snomedCode = :snomedCode")
	long countByOperatingFacilityIdAndSpecimenNoAndTestCodeAndSnomedCode(
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("specimenNo") String specimenNo,
			@Param("testCode") String testCode,
			@Param("snomedCode") String snomedCode);


}
