package com.result.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.result.model.RlRequestDetail;
import com.result.model.RlRequestDetailId;

@Repository
public interface RlRequestDetailRepository extends JpaRepository<RlRequestDetail, RlRequestDetailId> {

	@Query("SELECT d FROM RlRequestDetail d WHERE d.id.patientId = :patientId " + "AND d.id.specimenNo = :specimenNo "
			+ "AND d.id.testCode = :testCode " + "AND d.id.operatingFacilityId = :facilityId")
	Optional<RlRequestDetail> findByPatientIdAndSpecimenNoAndTestCodeAndOperatingFacilityId(
			@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo,
			@Param("testCode") String testCode, @Param("facilityId") String facilityId);
	
	
	
	@Modifying
	@Transactional
	@Query(value = "SELECT r.RESULT_STATUS, TEST_CODE, " + "COALESCE(r.BILLED_YN, 'N') AS billTestYn, "
			+ "r.BILLED_YN, " + "COALESCE(r.CANCELLED_YN, 'N') AS cancelledYn, "
			+ "COALESCE(r.TEST_ATTRIBUTE_FOR_ORDER, '!!!!') AS testAttributeForOrder, " + "r.LINE_NO, r.ORDER_LINE_NO "
			+ "FROM RL_REQUEST_DETAIL r " + "WHERE PATIENT_ID = :patientId "
			+ "AND SPECIMEN_NO = :specimenNo "
			+ "AND OPERATING_FACILITY_ID = :facilityId "
			+ "AND COALESCE(r.RESULT_STATUS, 'O') IN ('O', 'R', 'P', 'H') "
			+ "AND COALESCE(r.CANCELLED_YN, 'N') = 'N'", nativeQuery = true)
	List<Object[]> findRequestDetailsForUpdate(@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);
	
	@Modifying
	@Transactional
	@Query("UPDATE RlRequestDetail d SET resultStatus='H' WHERE d.id.patientId = :patientId AND d.id.specimenNo = :specimenNo AND d.id.testCode = :testCode AND d.id.operatingFacilityId = :facilityId")
	void updateStatusBySpecimentAndTestCode(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo,
			@Param("testCode") String testCode, @Param("facilityId") String facilityId);
	
	@Query(value = """
			SELECT RESULT_STATUS,TEST_CODE,COALESCE (bill_test_yn,'N') bill_test_yn,
			billed_yn,COALESCE (CANCELLED_YN,'N') CANCELLED_YN,
			COALESCE (TEST_ATTRIBUTE_FOR_ORDER,'!!!!') TEST_ATTRIBUTE_FOR_ORDER,
			line_no,order_line_no FROM RL_REQUEST_DETAIL
			WHERE PATIENT_ID = :patientId AND SPECIMEN_NO = :specimenNo
			 AND OPERATING_FACILITY_ID = :facilityId
			 AND COALESCE (result_status, 'O') IN ('O', 'R', 'P','H','A')
			 FOR UPDATE OF RESULT_STATUS
			""", nativeQuery = true)
	List<Object[]> findRequestStatusAndTestCode(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("patientId") String patientId);



	@Query("SELECT COALESCE(r.resultStatus, 'O') " +
			"FROM RlRequestDetail r " +
			"WHERE r.id.patientId = :patientId " +
			"AND r.id.specimenNo = :specimenNo " +
			"AND r.id.testCode = :testCode " +
			"AND r.id.operatingFacilityId = :facilityId")
	List<Object[]> requestDetailStatus(@Param("specimenNo") String specimenNo, @Param("patientId") String patientId, @Param("testCode") String testCode, @Param("facilityId") String facilityId);


	@Query("SELECT COALESCE(r.resultStatus, 'O') FROM RlRequestDetail r WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId AND r.id.testCode = :groupTestCode")
	String findResultStatusOrDefault(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId, @Param("groupTestCode") String groupTestCode);

	@Query(value = "SELECT GROUP_TEST_YN " +
			"FROM RL_REQUEST_DETAIL " +
			"WHERE TEST_CODE = :groupTestCode AND SPECIMEN_NO = :specimenNo",
			nativeQuery = true)
	String isGroupTestEnabled(@Param("groupTestCode") String groupTestCode,
							  @Param("specimenNo") String specimenNo);
}

