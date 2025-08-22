package com.result.repository;

import com.result.dto.CSpecRsTxtDTO;
import com.result.model.RlResultText;
import com.result.model.RlTestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RlResultTextRepository extends JpaRepository<RlResultText, Long> {
	@Query("SELECT COUNT(r) FROM RlResultText r " + "WHERE r.patientId = :patientId "
			+ "AND r.specimenNo = :specimenNo " + "AND r.operatingFacilityId = :operatingFacilityId "
			+ "AND r.groupTestCode = :groupTestCode " + "AND r.testCode = :testCode")
	Long countTestsByPatientSpecimenAndFacility(@Param("specimenNo") Long specimenNo,
			@Param("patientId") String patientId, @Param("operatingFacilityId") String operatingFacilityId,
			@Param("groupTestCode") String groupTestCode, @Param("testCode") String testCode);

	@Query("SELECT r FROM RlResultText r " + "WHERE r.patientId = :patientId " + "AND r.specimenNo = :specimenNo "
			+ "AND r.operatingFacilityId = :operatingFacilityId " + "AND r.groupTestCode = :groupTestCode "
			+ "AND r.testCode = :testCode")
	List<RlResultText> getTextDetail(@Param("specimenNo") Long specimenNo, @Param("patientId") String patientId,
			@Param("operatingFacilityId") String operatingFacilityId, @Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);

	@Query("SELECT COALESCE(MAX(r.serialNo), 0) FROM RlResultText r " + "WHERE r.patientId = :patientId "
			+ "AND r.specimenNo = :specimenNo " + "AND r.operatingFacilityId = :facilityId "
			+ "AND r.groupTestCode = :groupTestCode " + "AND r.testCode = :testCode")
	Long findMaxSerialNo(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId, @Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);

	@Query("SELECT r.resultTextCode " + "FROM RlResultText r " + "WHERE r.patientId = :patientId "
			+ "AND r.specimenNo = :specimenNo " + "AND r.operatingFacilityId = :facilityId "
			+ "AND r.testCode = :testCode " + "AND r.resultTextCode IS NOT NULL")
	List<String> findResultTextCodes(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("testCode") String testCode);

	@Query("SELECT r FROM RlResultText r WHERE r.patientId = :patientId " + "AND r.specimenNo = :specimenNo "
			+ "AND r.operatingFacilityId = :facilityId " + "AND r.groupTestCode = :groupTestCode "
			+ "AND r.testCode = :testCode")
	List<RlResultText> findByCriteria(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId, @Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);

    @Query("SELECT COUNT(r) FROM RlResultText r " +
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

	@Query("SELECT new com.result.dto.CSpecRsTxtDTO(a.resultTextCode, COALESCE(a.serialNo, 0)) " +
			"FROM RlResultText a " +
			"WHERE a.patientId = :patientId " +
			"AND a.specimenNo = :specimenNo " +
			"AND a.operatingFacilityId = :operatingFacilityId " +
			"AND a.groupTestCode = :groupTestCode " +
			"AND a.testCode = :testCode")
	List<CSpecRsTxtDTO> findResultTextByFilters(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);

	@Query("SELECT COUNT(r) FROM RlResultText r " +
			"WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.operatingFacilityId = :facilityId " +
			"AND r.groupTestCode = :groupTestCode " +
			"AND r.testCode = :testCode " +
			"AND ((:reflexTextCode IS NULL AND r.resultTextCode IS NULL) OR r.resultTextCode = :reflexTextCode)")
	int countByAllFields(@Param("patientId") String patientId,
						  @Param("specimenNo") String specimenNo,
						  @Param("facilityId") String facilityId,
						  @Param("groupTestCode") String groupTestCode,
						  @Param("testCode") String testCode,
						  @Param("reflexTextCode") String reflexTextCode);

	@Query("SELECT COUNT(r) FROM RlResultText r WHERE r.patientId = :patientId AND r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId AND r.groupTestCode = :groupTestCode AND r.testCode = :testCode")
	int countByPatientSpecimenFacilityGroupTestAndTestCode(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode
	);

	List<RlResultText> findBySpecimenNoAndTestCode(Long valueOf, String testCode);

	Optional<RlResultText> findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(Long specimenNo, String testCode,
			String groupTestCode, String resultTextCode, String patientId);
}
