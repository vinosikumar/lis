package com.result.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.result.model.RlRequestDetails;
import com.result.model.compositekeys.RlRequestDetailsId;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import java.sql.Date;
import java.util.Map;
import java.util.Optional;

/**
 * The interface Rl request details repository.
 */
public interface RlRequestDetailsRepository extends JpaRepository<RlRequestDetails, RlRequestDetailsId> {

	@Query("SELECT COUNT(r) " +  // Change COUNT(1) to COUNT(r)
		       "FROM RlRequestDetails r " +
		       "WHERE r.id.patientId = :patientId " +
		       "AND r.id.specimenNo = :specimenNo " +
		       "AND r.id.operatingFacilityId = :facilityId " +
		       "AND COALESCE(r.cancelledYn, 'N') = 'N' " + 
		       "AND (r.resultStatus IS NULL OR r.resultStatus NOT IN ('R', 'P'))")
	int getPendingResultCount(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	
	@Query("SELECT COALESCE(MAX(r.lineNo), 0) " +  
	           "FROM RlRequestDetails r " +
	           "WHERE r.id.patientId = :patientId " +
	           "AND r.id.specimenNo = :specimenNo " +
	           "AND r.id.operatingFacilityId = :facilityId")
	Long getMaxLineNo(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);
	
	@Query("""
		    SELECT COUNT(r) 
		    FROM RlRequestDetails r 
		    WHERE r.id.specimenNo = :specimenNo
		      AND r.id.operatingFacilityId = :facilityId
		      AND COALESCE(r.resultStatus, 'O') NOT IN ('R', 'P')
		      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
		""")
	int getLCount(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);
	
	@Query("""
		    SELECT COUNT(r)
		    FROM RlRequestDetails r
		    WHERE r.id.specimenNo = :specimenNo
		      AND r.id.operatingFacilityId = :facilityId
		      AND COALESCE(r.resultStatus, 'O') NOT IN ('O', 'H', 'A')
		      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
		""")
	int getKCount(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);
	
	@Query("""
		    SELECT COUNT(r)
		    FROM RlRequestDetails r
		    WHERE r.id.specimenNo = :specimenNo
		      AND r.id.operatingFacilityId = :facilityId
		      AND COALESCE(r.resultStatus, 'O') IN ('A')
		      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
		""")
	int getJCount(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

	
	@Query("""
		    SELECT COUNT(r)
		    FROM RlRequestDetails r
		    WHERE r.id.specimenNo = :specimenNo
		      AND r.id.operatingFacilityId = :facilityId
		      AND COALESCE(r.resultStatus, 'O') IN ('H')
		      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
		""")
	int getMCount(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);
	
	@Query(value = """
			SELECT COUNT(1)
			FROM RL_REQUEST_DETAIL
			WHERE specimen_no = :specimenNo
			AND operating_facility_id = :facilityId
			AND test_code = :testCode
			""", nativeQuery = true)
	int countBySpecimenNoAndFacilityIdAndTestCode(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("testCode") String testCode);
	
	@Query(value = "SELECT COALESCE(perf_physician_id, :consultantCode) " +
            "FROM RL_REQUEST_DETAIL " +
            "WHERE patient_id = :patientId " +
            "AND specimen_no = :specimenNo " +
            "AND test_code = :testCode " +
            "AND operating_facility_id = :facilityId", 
    nativeQuery = true)
	String findPerfPhysicianId(@Param("consultantCode") String consultantCode, @Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo, @Param("testCode") String testCode,
			@Param("facilityId") String facilityId);

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_REQUEST_DETAIL ( "
			+ "specimen_no, patient_id, test_code, group_test_yn, num_tests, num_essential, "
			+ "result_status, print_yn, numeric_result, numeric_prefix, line_no, order_line_no, "
			+ "billed_yn, base_rate, addl_blng_factor, discount_percent, effective_charge, "
			+ "gross_charge, discount_value, net_charge, blng_serv_code, section_code, "
			+ "cancelled_yn, cancelled_reason, referred_test_yn, referred_lab_code, date_sent, "
			+ "date_recd, added_by_id, modified_by_id, added_date, modified_date, "
			+ "released_by_id, released_date, result_printed_date, reflex_type, "
			+ "operating_facility_id, added_at_ws_no, added_facility_id, modified_at_ws_no, "
			+ "modified_facility_id, order_test_yn, perf_physician_id, bill_test_yn, "
			+ "serv_panel_ind, parent_reflex_test, process_date, cancel_code, "
			+ "reflex_susp_test_yn, reflex_non_perfm_test_yn, include_suspend_test_yn, "
			+ "test_attribute_for_order, donor_specimen_yn) " + "VALUES ( "
			+ ":specimenNo, :patientId, :testCode, :groupTestYn, NULL, :numEssential, "
			+ "'O', 'N', NULL, NULL, :lineNo, :orderLineNo, :billedYn, :baseRate, "
			+ ":addlBlngFactor, :discountPercent, :effectiveCharge, :grossCharge, "
			+ ":discountPercent, :netCharge, :blngServCode, :sectionCode, :cancelledYn, "
			+ ":cancelDesc, NULL, NULL, NULL, NULL, :user, :user, SYSDATE, SYSDATE, "
			+ "NULL, NULL, NULL, 'RO', :facilityId, :wsNo, :facilityId, :wsNo, :facilityId, "
			+ "'N', :perfPhysicianId, :billTestYn, :servPanelInd, :groupTestCode, SYSDATE, "
			+ ":cancelCode, :reflexSuspendTestYn, :reflexNonPerfmTestYn, "
			+ "DECODE(:cancelledYn, 'Y', 'N', 'N', 'Y', 'Y'), :testAttributeForOrder, :donorSpecimenYn) ", nativeQuery = true)
	void insertRequestDetail(@Param("specimenNo") String specimenNo, @Param("patientId") String patientId,
			@Param("testCode") String testCode, @Param("groupTestYn") String groupTestYn,
			@Param("numEssential") String numEssential, @Param("lineNo") String lineNo,
			@Param("orderLineNo") String orderLineNo, @Param("billedYn") String billedYn,
			@Param("baseRate") String baseRate, @Param("addlBlngFactor") String addlBlngFactor,
			@Param("discountPercent") String discountPercent, @Param("effectiveCharge") String effectiveCharge,
			@Param("grossCharge") String grossCharge, @Param("netCharge") String netCharge,
			@Param("blngServCode") String blngServCode, @Param("sectionCode") String sectionCode,
			@Param("cancelledYn") String cancelledYn, @Param("cancelDesc") String cancelDesc,
			@Param("user") String user, @Param("facilityId") String facilityId, @Param("wsNo") String wsNo,
			@Param("perfPhysicianId") String perfPhysicianId, @Param("billTestYn") String billTestYn,
			@Param("servPanelInd") String servPanelInd, @Param("groupTestCode") String groupTestCode,
			@Param("cancelCode") String cancelCode, @Param("reflexSuspendTestYn") String reflexSuspendTestYn,
			@Param("reflexNonPerfmTestYn") String reflexNonPerfmTestYn,
			@Param("testAttributeForOrder") String testAttributeForOrder,
			@Param("donorSpecimenYn") String donorSpecimenYn);


	@Query(value = "SELECT perf_physician_id FROM RL_REQUEST_DETAIL " +
			"WHERE patient_id = :patientId " +
			"AND specimen_no = :specimenNo " +
			"AND test_code = :testCode " +
			"AND operating_facility_id = :facilityId",
			nativeQuery = true)
	String findPerfPhysicianId(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("testCode") String testCode,
			@Param("facilityId") String facilityId
	);

	@Modifying
	@Transactional
	@Query(value = "UPDATE rl_request_detail " +
			"SET proc_code_scheme = :termSetId, " +
			"    proc_code_resulted = :termCode " +
			"WHERE patient_id = :patientId " +
			"AND specimen_no = :specimenNo " +
			"AND test_code = :testCode " +
			"AND operating_facility_id = :facilityId " +
			"AND proc_code_scheme IS NULL " +
			"AND proc_code_resulted IS NULL",
			nativeQuery = true)	
	void updateProcCodeDetails(@Param("termSetId") String termSetId,
							  @Param("termCode") String termCode,
							  @Param("patientId") String patientId,
							  @Param("specimenNo") String specimenNo,
							  @Param("testCode") String testCode,
							  @Param("facilityId") String facilityId);

	@Query(value = "SELECT TEST_CODE " +
			"FROM RL_REQUEST_DETAIL " +
			"WHERE SPECIMEN_NO = :specimenNo " +
			"AND OPERATING_FACILITY_ID = :facilityId " +
			"AND COALESCE(RESULT_STATUS, 'O') = 'R'",
	nativeQuery = true)
	List<String> findTestCodesBySpecimenNoAndFacilityId(Long specimenNo, String facilityId);
	@Lock(LockModeType.PESSIMISTIC_WRITE)  // Equivalent to FOR UPDATE
	@Transactional
	@Query("""
    SELECT r.resultStatus AS resultStatus, 
           r.billedYn AS billedYn, 
           r.lineNo AS lineNo, 
           r.orderLineNo AS orderLineNo, 
           COALESCE(r.billTestYn, 'N') AS billTestYn, 
           COALESCE(r.cancelledYn, 'N') AS cancelledYn, 
           COALESCE(r.testAttributeForOrder, '!!!!') AS testAttributeForOrder, 
           COALESCE(r.orderTestYn, 'N') AS orderTestYn, 
           r.releasedDate AS releasedDate, 
           COALESCE(r.groupTestYn, 'N') AS groupTestYn
    FROM RlRequestDetails r 
    WHERE r.id.patientId = :patientId 
      AND r.id.specimenNo = :specimenNo 
      AND r.id.testCode = :testCode 
      AND r.id.operatingFacilityId = :facilityId
""")
	Optional<Map<String, Object>> findRequestDetails(@Param("patientId") String patientId,
													 @Param("specimenNo") Long specimenNo,
													 @Param("testCode") String testCode,
													 @Param("facilityId") String facilityId);

	@Query(value = "SELECT r.RESULT_STATUS,1 FROM rl_request_detail r " +
			"WHERE r.PATIENT_ID = :patientId " +
			"AND r.SPECIMEN_NO = :specimenNo " +
			"AND r.TEST_CODE = :testCode " +
			"AND r.OPERATING_FACILITY_ID = :facilityId",
			nativeQuery = true)
	Optional<Object[]> findResultStatus(@Param("patientId") String patientId,
									  @Param("specimenNo") String specimenNo,
									  @Param("testCode") String testCode,
									  @Param("facilityId") String facilityId);

	@Query(value = "SELECT USERENV('SESSIONID') FROM DUAL", nativeQuery = true)
	String getSessionId();

	@Query(value = "SELECT TO_CHAR(SYSDATE, 'DD/MM/YYYY HH24:MI:SS') FROM DUAL", nativeQuery = true)
	Date getCurrentDateTime();
	
	@Query("SELECT r.reasonCode FROM RlRequestDetails r WHERE r.id.specimenNo = :specimenNo")
	String findReasonCodeBySpecimenNo(@Param("specimenNo") String specimenNo);
	@Query("SELECT 'Y' FROM RlRequestDetail rd " +
			"WHERE rd.id.patientId = :patientId " +
			"AND rd.id.specimenNo = :specimenNo " +
			"AND rd.id.testCode = :testCode " +
			"AND rd.id.operatingFacilityId = :facilityId")
	String checkIfTestExists(@Param("patientId") String patientId,
							 @Param("specimenNo") String specimenNo,
							 @Param("testCode") String testCode,
							 @Param("facilityId") String facilityId);

	@Query("SELECT COALESCE(MAX(r.lineNo), 0), COALESCE(MAX(r.lineNo), 0) + 1 " +
			"FROM RlRequestDetail r " +
			"WHERE r.id.patientId = :patientId " +
			"AND r.id.specimenNo = :specimenNo " +
			"AND r.id.operatingFacilityId = :facilityId")
	Object[] findMaxLineNumbers(@Param("patientId") String patientId,
								@Param("specimenNo") String specimenNo,
								@Param("facilityId") String facilityId);

	@Query("SELECT r.lineNo FROM RlRequestDetail r WHERE r.id.patientId = :patientId AND r.id.specimenNo = :specimenNo AND r.id.testCode = :testCode AND r.id.operatingFacilityId = :operatingFacilityId")
	Integer findLineNo(@Param("patientId") String patientId,
					  @Param("specimenNo") String specimenNo,
					  @Param("testCode") String testCode,
					  @Param("operatingFacilityId") String operatingFacilityId);


	@Query(value = "SELECT COUNT(1) FROM RL_REQUEST_DETAIL " +
			"WHERE PATIENT_ID = :patientId " +
			"AND SPECIMEN_NO = :specimenNo " +
			"AND OPERATING_FACILITY_ID = :facilityId " +
			"AND NVL(CANCELLED_YN,'N') = 'N' " +
			"AND (RESULT_STATUS IS NULL OR RESULT_STATUS NOT IN ('R','P'))",
			nativeQuery = true)
	Integer countPendingRequests(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId);

	@Query("SELECT r.billTestYn FROM RlRequestDetails r " +
			"WHERE r.id.patientId = :patientId " +
			"AND r.id.specimenNo = :specimenNo " +
			"AND r.id.operatingFacilityId = :facilityId " +
			"AND r.id.testCode = :testCode")
	String findBillTestYnByPatientAndSpecimenAndFacilityAndTestCode(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId,
			@Param("testCode") String testCode
	);

	@Query("SELECT r FROM RlRequestDetails r WHERE r.id.patientId = :patientId AND r.id.specimenNo = :specimenNo AND r.id.testCode = :testCode AND r.id.operatingFacilityId = :facilityId")
	Optional<RlRequestDetails> findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(@Param("patientId") String patientId,
												  @Param("specimenNo") String specimenNo,
												  @Param("testCode") String testCode,
												  @Param("facilityId") String facilityId);



}