package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.DiffResultHeader;

import java.util.Optional;

@Repository
public interface DiffResultHeaderRepository extends JpaRepository<DiffResultHeader, Long>{

    @Query("SELECT COUNT(d) FROM DiffResultHeader d WHERE d.patientId = :patientId AND d.specimenNo = :specimenNo AND d.operatingFacilityId = :facilityId")
    int existsByPatientIdAndSpecimenNoAndFacilityId(String patientId, String specimenNo, String facilityId);

	@Query(value = "SELECT 'Y' FROM RL_DIFF_RESULT_HDR WHERE PATIENT_ID = :patientId AND SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	String findDiffRequestFound(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	@Query(value = "SELECT 'Y' FROM RL_DIFF_RESULT_HDR WHERE DIFF_TEST_CODE = :testCode ", nativeQuery = true)
	String findDiffRequest(@Param("testCode") String testCode);

	@Query("SELECT 'Y' FROM DiffResultHeader r " +
			"WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.operatingFacilityId = :facilityId")
	Optional<String> findRecord(@Param("patientId") String patientId,
								@Param("specimenNo") String specimenNo,
								@Param("facilityId") String facilityId);


}
