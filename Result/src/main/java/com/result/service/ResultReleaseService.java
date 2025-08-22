package com.result.service;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.result.dto.*;
import org.springframework.dao.DataAccessException;

import java.util.Map;

public interface ResultReleaseService {

	String getReferralLabDesc(String code);

//	Map<String, Object> resultChangeRecGroup(String groupTestCode, String testCode, String resultStatus, String mode);

	String getPrintStatus(String facilityId, String sectionCode);

	void updateRequestHeader(String patientId, String specimenNo, String facilityId, String user, String langId);

	String getCrUrlForWP(String applId);

	String checkShouldPrintYn(String specimenNo, String operatingFacilityId);

	Map<String, Object> checkReflexTestSuspended(String facilityId, String reflexTestCode, String groupYn);
	Map<String, Object> checkCancelCdForSuspend();
	int rlInsertOrder(String pHdrLine, String orderId, String ordTypeCode, String itemCode, String requestNum,
					  String requestLineNum, String pTechnician, String wsIp, String facilityId, String lBilledyn);
	void updateOrderLineStatusCan(String vOrderId, String vOrderTypeCode, String vTestCode,
								  String vDetailsCancelReason, String vMordStatus, String vUserId, String vfacilityId);
	Map<String, Object> getCatalogDetails(String testCode);
	void updateProcedureCoding(String patientId, String vSpecimenNo, String testCode, String facilityId,
							   String preqDetailsOrTestResult, String hmcYn, StringBuilder sb, String appVersion);
	Map<String,Object> insertReflexTest(String vSpecimenNo, String vGroupTestCode, String vParentTest, String lLineNo,
						  String lPrefPhysicianId, String vMode, String vRuleCode, String facilityId, String user, String clientIp, String appVersion,
						  String languageId, String wsNo,ValidationRequestDTO validationRequestDTO) throws ParseException, DataAccessException;
	Map<String, Object> interfaceCheckInstall(String facilityId);
	void insertMpPatientMarkers(String patientId, String reflexTestCode, String userId, String wsNo,
								String facilityId);

	public CheckInPatBloodGroupResponse checkInPatBloodGroup(String patientId) throws IOException, InterruptedException;
	Map<String, Object> getTestDetails(String lTestCode, String lSpecimenNo, String lBilledYn, String lMode,
			String lShouldBillYn, String lCancelledyn, String lTestAttribute, String vRelexYn, String pBlInstalled,
			String episodeType, String pChgPostMode, String linkedpatId, String patientId, String facilityId,
			String episodeNo, String tfrVisitNo, String specRegDate, String languageId, String consultantCode,
			String orderCatLog, String user, String wsNo, String sectionId) throws ParseException;

	String getPreferredPhysicianId(String consultantCode, String patientId, String specimenNo, String testCode,
								   String facilityId);
	int getRlModifyIndicator(String specimenNo, String facilityId);
	OrderCatalogResponseDTO createDtoForGetOrderCatalogDetails(String moduleId, String itemCode, String episodeType);
	UpdateRecordForCompletion blUpdIntRecForChrgStage(String facilityId, String moduleId, String ordRegnNum,
													   String ordRegnLineNum, String ordItemCode);
	 Map<String, Object> getPractitioner(String vfacilityId, String vUserId) throws DataAccessException;

	void processSpecimenLockDetails(String facilityId, String specimenNo, String patientId, String sectionCode,
									String functionId, String lockedBy, String lockedWsId, String addedAtWs, String addedFacilityId,
									String modifiedAtWs, String modifiedFacilityId, String mode);
	Map<String, Object> enableDisableButtons(String vMode,String functionId);
	OrderCatalogResponseDTO getOrderCatalogDetails(OrderCatalogRequestDTO request) throws DataAccessException;
	void checkResultCommentUnique(String detailCommentCode1, String cntrlCommentCode2, String cntrlCommentCode3,
								  String cntrlCommentCode4, String langId);
	Map<String, Object> checkResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
										  Long specimenNo, String vMode, String facilityId, String sourceCode, String sourceType, String userId,
										  String wsNo, Integer addWorkCount, String patientId, String languageId,String applicationVersion,String callingFunction)
			throws IOException, InterruptedException, ParseException;
	void insertSyBgRepGenRequest(String patientId, String specimenNo, String vDateTime, String sessionId,
								 String facilityId, String sectionCode, String urgencyIndicator, String user, String machineName,
								 String wsId, List<InvestigationResultDTO> testCodes) throws ParseException;
	void copyWpDocForCrRep(String baseUrl, Long specimenNo, String patientId, String facilityId);
	int checkPendingWordResult(String patientId, String specimenNo, String facilityId);
	String updateOrderStatus(String specimenNo, String facilityId, String orderTypeCode, String orderId,
							 String user);
	Map<String, Object> getInfectionDetails(String patientId, String specimenNo, String facilityId,
											String specRegdDateTime, String sourceType, String sourceCode, String user, String wsNo);
	Map<String,Object> rlCheckBarScanSetup(String functionId, String patientClass);
	Map<String, String> checkRlReports(String reportId);
	Map<String, Object> acceptProcNew(String facilityId, String sectionCode, String specimenNo, String userId, String wsNo,
									  List<InvestigationResultDTO> testCode, String languageId) throws IOException, InterruptedException;
	Map<String, Object> acceptProcInfeec(Date vDate, String facilityId, String sectionCode, String specimenNo,String userId, String languageId) throws IOException, InterruptedException;

	ValidateBeforeCommitOutput validateBeforeCommit(ValidateBeforeCommitInput validateBeforeCommitInput, String callingFunction) throws InterruptedException, IOException, ParseException;
	Map<String, Object> setItemProperty(String itemName, String property, Object value);

	void insertSmsInterface(SaveTransactionDTO saveTransactionDTO);
	public void flrInsertSmsInterface(SaveTransactionDTO saveTransactionDTO);

	Map<String, String> abnormalPathReview(String numericResultYn, Double lowValueNormal, Double highValueNormal, String numResult, String vMode) throws NumberFormatException;

	String checkPreviousResult(InvestigationResultDTO dto,String specimenNo, String testCode, String facilityId);

	Map<String, Object> SlrCheckResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
										  Long specimenNo,String facilityId, String sourceCode, String sourceType, String userId,
										  String wsNo, Integer addWorkCount, String patientId, String languageId,String servPanelInd,String applicationVersion)
			throws IOException, InterruptedException, ParseException;

	public Map<String, Object> flCheckResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
									String specimenNo, String facilityId, String sourceCode, String sourceType, String userId,
									String wsNo, String patientId,String applicationVersion,String languageId)
			throws IOException, InterruptedException, ParseException;

	String getErrorMessageByErrorCode(String errorCode, String languageId);
	ResultChangeOutput resultChangeRecGroup(String groupTestCode, String testCode, String resultStatus,
											String mode, String userId);
	Date processResultChange(String groupTestCode, String testCode, String vResultStatus, String mode, String userId);
	String updateOrderLineBilledYn(String orderId, String orderTypeCode, String testCode, String billedYn,
								   String servPanelInd, String blngServCode, String orderTestYn,String applicationVersion);
	Date processResultChangeForGroupTest(String groupTestCode, String testCode, String resultStatus, String mode, String userId);
	UpdateRecordForCompletion blUpdIntRecForCompletion(String facilityId, String moduleId, String ordRegnNum,
													   String ordRegnLineNum, String ordItemCode);
	void blInterfaceErrorHandler(String pErrorCode, String pErrorText, String sysMessageId, String languageId);


}
