package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.result.model.SyReportGenerateRequest;
import com.result.model.compositekeys.SyReportGenerateRequestId;

import jakarta.transaction.Transactional;

public interface SyReportGenerateRequestRepository extends JpaRepository<SyReportGenerateRequest, SyReportGenerateRequestId> {

	@Query("INSERT INTO SyReportGenerateRequest (operatingFacilityId, userId, machineName, wsNo, id.pgmId, id.sessionId, requestDate, regenerateRequestDate, pgmType, cmdLineArg, requestStatus, urgentIndicator) "
            + "VALUES (:facilityId, :userId, :machineName, :wsNo, 'RLRRSENQ', :sessionId, :requestDate, NULL, 'C', NULL, NULL, :urgentIndicator)")
	void insertReportRequest(@Param("facilityId") String facilityId, @Param("userId") String userId,
			@Param("machineName") String machineName, @Param("wsNo") String wsNo, @Param("sessionId") String sessionId,
			@Param("requestDate") String requestDate, @Param("urgentIndicator") String urgentIndicator);
	
	@Modifying
    @Transactional
    @Query(value = "INSERT INTO SY_REPORT_GENERATE_REQUEST " +
            "(OPERATING_FACILITY_ID, USER_ID, MACHINE_NAME, WS_NO, PGM_ID, SESSION_ID, " +
            "REQUEST_DATE, REGENERATE_REQUEST_DATE, PGM_TYPE, CMD_LINE_ARG, REQUEST_STATUS, URGENT_INDICATOR) " +
            "VALUES (:facilityId, :user, :machineName, :wsNo, 'RLRRSENQ', " +
            ":sessionId, SYSDATE + (2/86400), NULL, 'C', NULL, NULL, :urgentIndicator)", nativeQuery = true)
	void insertSyReportGenerateRequest(String facilityId, String user, String machineName, String wsNo,
			String sessionId, String urgentIndicator);
}
