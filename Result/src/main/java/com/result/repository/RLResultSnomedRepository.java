package com.result.repository;

import com.result.dto.CSpecSnomedrsDTO;
import com.result.model.RLResultSnomed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RLResultSnomedRepository extends JpaRepository<RLResultSnomed, Long> {

	@Query("SELECT r.snomedCode, r.snomedCode2 " +
			"FROM RLResultSnomed r " +
			"WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.operatingFacilityId = :facilityId " +
			"AND r.testCode = :testCode " +
			"AND r.snomedCode IS NOT NULL")
	List<Object[]> findSnomedCodes(@Param("patientId") String patientId,
								   @Param("specimenNo") String specimenNo,
								   @Param("facilityId") String facilityId,
								   @Param("testCode") String testCode);

    @Query("SELECT COUNT(r) FROM RLResultSnomed r " +
            "WHERE r.patientId = :patientId " +
            "AND r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.groupTestCode = :groupTestCode " +
            "AND r.testCode = :testCode")
    int countByCriteria(@Param("patientId") String patientId,
                         @Param("specimenNo") String specimenNo,
                         @Param("facilityId") String facilityId,
                         @Param("groupTestCode") String groupTestCode,
                         @Param("testCode") String testCode);

	@Query("SELECT COUNT(r) FROM RLResultSnomed r " + "WHERE r.operatingFacilityId = :facilityId "
			+ "AND r.specimenNo = :specimenNo " + "AND r.patientId = :patientId "
			+ "AND r.groupTestCode = :groupTestCode " + "AND r.testCode = :testCode "
			+ "AND COALESCE(r.snomedCode, '!!!') = COALESCE(:snomedCode1, '!!!') "
			+ "AND COALESCE(r.snomedCode2, '!!!') = COALESCE(:snomedCode2, '!!!')")
	long countByCriteria(@Param("facilityId") String facilityId, @Param("specimenNo") Long specimenNo,
			@Param("patientId") String patientId, @Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode, @Param("snomedCode1") String snomedCode1,
			@Param("snomedCode2") String snomedCode2);

	@Query("SELECT new com.result.dto.CSpecSnomedrsDTO(a.snomedCode, a.snomedCode2, COALESCE(a.serialNo, 0)) " +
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

	@Query("SELECT COUNT(r) FROM RLResultSnomed r " +
			"WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.operatingFacilityId = :facilityId " +
			"AND r.snomedCode IN (" +
			"SELECT s.snomedCode FROM RlSnomedCode s " +
			"WHERE COALESCE(s.opPrintYn, 'N') = 'Y'" +
			")")
	Long countByValues(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId);
}
