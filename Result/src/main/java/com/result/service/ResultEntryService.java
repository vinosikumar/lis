package com.result.service;

import com.emlis.common.dto.SectionDTO;
import com.result.dto.*;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ResultEntryService {

	InvestigationDetailsDTO getInvestigationDetails(String specimenNo, String languageId, String userId, String wsNo)
			throws IOException, InterruptedException;

	String getSpecimenDescription(String specimenTypeCode, String languageId);

	Map<String, Object> getSpecimenDetails(String facilityId, String specimenNo, String appVersion, String languageCode)
			throws IOException, InterruptedException;

	Map<String, Object> getRegistrationDetailsForInvestigation(String facilityId, String specimenNo, String languageId,
			String applicationVersion, String patientId) throws IOException, InterruptedException;

	List<Map<String, Object>> getListOfWorkGroupCode(String facilityId, String sectionCode, String userId, String languageId);

	List<Map<String, Object>> getListOfHistologyMarker(String facilityId, String languageId);

	List<Map<String, Object>> getFilteredCategories(String facilityId, String sectionCode, String languageId);

	Map<String, Object> resultEntryFormInit(SpecimenListRequestDto request, Pageable pageable) throws IOException, InterruptedException;

	/**
	 * Post query patient details dto.
	 *
	 * @param specimenNo        the specimen no
	 * @param facilityId        the facility id
	 * @param languageId        the language id
	 * @param defaultFacilityId the default facility id
	 * @return the patient details dto
	 */
	PatientDetailsDTO postQueryPatientDetails(String specimenNo, String facilityId, String languageId,
			String defaultFacilityId, String episodeType, String userId, String sectionCode);

	List<ResultTextCodeDTO> getTestResult(String testCode, String languageId, String searchKeyword);

	/**
	 * Gets previous specimen history.
	 *
	 * @param patientId   the patient id
	 * @param specimenNo  the specimen no
	 * @param facilityId  the facility id
	 * @param languageId  the language id
	 * @param sectionCode the section code
	 * @return the previous specimen history
	 */
	Map<String, Object> getPreviousSpecimenHistory(String patientId, String specimenNo, String facilityId,
			String languageId, String sectionCode);

	TestResultDTO getTestDetailsForEyeIcon(String testCode, String specimenNumber, String facilityId, String sex,
			String patientId, String groupTestCode, String languageId) throws IOException, InterruptedException;

	Map<String, Object> getPatientMarkers(String patientId, String userId, String facilityId, String languageId, String sectionCode, String callingForm) throws IOException, InterruptedException;

	/**
	 * Gets clinical comments description.
	 *
	 * @param specimenNo the specimen no
	 * @return the clinical comments description
	 */
	Map<String, Object> getClinicalCommentsDescription(String specimenNo, String facilityId);

	/**
	 * Gets clinical history code and description.
	 *
	 * @param specimenNo the specimen no
	 * @param patientId  the patient id
	 * @return the clinical history code and description
	 */
	List<Map<String, Object>> getClinicalHistoryCodeAndDescription(String specimenNo, String patientId);

	List<ListOfResultCommentsDTO> getListOfResultComments(String sectionCode, String testCode, String languageId, String searchKeyword, String specimenNo);

	Map<String, Object> getHighORLowIndicatorBasedOnTestCode(String numResult, String testCode, String numericPrefix,
			String facilityId, String patientId, String specimenNumber, String userId, String languageId,
			String callingFunction, List<InvestigationResultDTO> investigationResultDTO)
			throws IOException, InterruptedException;

	/**
	 * Gets current specimen history.
	 *
	 * @param patientId   the patient id
	 * @param specimenNo  the specimen no
	 * @param languageId  the language id
	 * @param sectionCode the section code
	 * @return the current specimen history
	 */
	List<Map<String, Object>> getCurrentSpecimenHistory(String patientId, String specimenNo, String languageId,
			String sectionCode);

	/**
	 * Gets clinical text code desc and text.
	 *
	 * @param sectionCode the section code
	 * @param languageId  the language id
	 * @return the clinical text code desc and text
	 */
	List<Map<String, String>> getClinicalTextCodeDescAndText(String sectionCode, String languageId);

	List<Map<String, Object>> getPreviousResult(String patientId, String specimenNo, String facilityId, String languageId,
			String sortDirection) throws IOException, InterruptedException;

	Map<String, Object> fetchSpecimenDetailsForInvestigation(String specimenNo, String facilityId,
			String applicationVersion,String userId, String sectionCode,String languageId, String callingFunction, String requestFlag, String workStationNo) throws IOException, InterruptedException;

	GraphPastNumericResultDTO getGraphPastNumericResult(String patientId, String episodeType, String testCode,
			String sex, String age, String sectionCode, String languageId, String facilityId)
			throws InterruptedException, IOException;

	Map<String, Object> getPastNumericResultsFormInit(String patientId, String episodeType, String testCode,
			String sectionCode, String languageId, String facilityId) throws IOException, InterruptedException;

	List<ResultTextCodeDTO> getTextCodeForPreviousResult(String specimenNo, String patientId, String operatingFacilityId, String groupTestCode, String testCode,String userId, String languageId, String wsNo);

	List<Map<String, String>> getPreviousSpecimenDates(String patientId, String specimenNo, String facilityId,
			String sectionCode, LocalDateTime specimenRegisteredDate) throws IOException, InterruptedException;

	List<Map<String, Object>> displayPrevResult(String specimenNo) throws IOException, InterruptedException;

	List<PreviousSpecimenRecordsDTO> previousSpecimenRecords(String patientId, String specimenNo, String facilityId,
															 String sectionCode, LocalDateTime specimenRegisteredDate) throws IOException, InterruptedException;

	Map<String, Object> getPreviousResultComments(String patientId, String specimenNo, String facilityId,
			String languageId, String sortDirection, String testCode) throws IOException, InterruptedException;

	boolean validateSpecimenNumber(String specimenNumber, String facilityId, String sectionCode, String languageId,
			String userId);

	List<Map<String, Object>> getAllUsersMarker(String facility, String languageId)
			throws IOException, InterruptedException;

	Map<String, Object> getModificationReasonCodeDetails(String languageId, String searchKey);

	List<Map<String, Object>> getListOfNotifyByUser(String facilityId, String languageId);

	List<Map<String, Object>> getListOfNotifyToUser(String languageId);

	List<Map<String, Object>> getListOfNotifyTextCodes(String sectionCode, String languageId);

	NotifyDTO getNotifyData(String locale, String dateFormat, String userId);

	void validateNotifyResult(List<NotifyRecord> request, String languageId, String facilityId, String dateTimeFormat);

	Map<String, Object> getTestCodeDesc(String testCode) throws IOException, InterruptedException;

	String getUnitNumber(String specimenNo, String facilityId) throws IOException, InterruptedException;

	InvestigationDetailsDTO getFirstLevelReviewInvestigationDetails(String specimenNo, String languageId,String userId, String wsNo)
			throws IOException, InterruptedException;;

	Map<String, Object> requestSpecimen(WorkloadRequestWrapperDTO requestWrapper, String callingFunction);
    String whenValidateItemForWhoDoneIt(String specimenNumber, String languageId, String userId, String facilityId, String sectionCode) throws IOException, InterruptedException;

	  AccEntityResponse getEntityDetails(String facilityId, String languageId);

	  InterfaceFlagsDTO getInterfaceFlags(String operationalModules, String facilityId);
	
	  void insertOrUpdateModifyReason(Long specimenNo, String patientId, String groupTestCode, String testCode,
            String remarkCode, String remarkText, String releasedBy, Date releasedDate,
            String numericPrefix, String numericResult, String modifyInd,
            String operatingFacilityId, String wsNo, String facilityId, String userId);
	  String getOperationalModules(String facilityId);
	  String getErrorMessageByErrorCode(String errorCode,String languageId);
	  public void updateWorkloadStat(String facilityId, String testCode, Integer workCount,
					   String sourceCode, String sourceType, String userId, String wsNo);
	  String checkPreviousResult(String numericPrefix, String numericPrefix0, String numericResult,
				String numericResult0, String resultCommentCode1, String resultCommentCode10, String resultCommentCode2,
				String resultCommentCode20, String resultCommentCode3, String resultCommentCode30,
				String resultCommentCode4, String resultCommentCode40, String resultCommentDesc1,
				String resultCommentDesc10, String resultCommentDesc2, String resultCommentDesc20,
				String resultCommentDesc3, String resultCommentDesc30, String resultCommentDesc4,
				String resultCommentDesc40, String patientId, Long specimenNo, String facilityId, String groupTestCode,
				String testCode, String resultReleaseTypeInd);

	String checkPreviousResult(String patientId, String specimenNo, String facilityId, String testCode, String groupTestCode) throws IOException, InterruptedException;

	String updateOrderLineStatus(String mresultStatus, String groupTest, Long specimenNo, String facilityId,
			String orderId, String orderTypeCode, String userId, String cancelReason);


	Map<String, Object> getTestCodeDesc(String testCode, String sectionCode, String languageId);


	void insertDeltaDetailsOrg(String patientId, String testCode, String organismCode, String antibioticCode,
			String sensitivityInd, Object validationRequestDTO);

	Map<String, Object> getDeltaOrganism(String patientId, String specimenNo, String testCode, String antibioticCode);

	void updateDeltaDetailsOrg(String patientId, String specimenNo, Date specimenRegistered, String organismCode,
			String antibioticCode, String sensitivityInd, String userId, String facilityId, String testCode, String workStationNo);

	void validateNumericPrefix(String numericPrefix, String testCode, String languageId) throws IOException, InterruptedException;

	void validateResultComment(String testCode, String resultCommentCode, String sectionCode, String languageId, List<String> selectedComments);

	void whenValidateControlBlk(String facilityId, String userId, String sectionCode,
								String workGrpCode, String languageId) throws IOException, InterruptedException;

	Map<String, Object> searchResultBySpecimenNo(String facilityId, String userId, String performSiteCode,
												 String languageId, String specimenNo, String workGroupCode,String callingFunction,  String applicationVersion, String workStationNo) throws IOException, InterruptedException;

	Map<String, Object> whenClickCloseInComment(ResultCommentDTO resultCommentDTO);

	LocalDateTime convertToLocalDateTime(String dateTimeStr);

	String getLocationAccessType(String facilityId, String sectionCode, String userId)
			throws IOException, InterruptedException;

	Map<String, Object> getSiteDescForResultEntry(String performSiteCode, String sectionCode, String facilityId,
												  String languageId, String locationAccessType, String userId) throws IOException, InterruptedException;

	List<Map<String, Object>> handleCloseButtonInModify(String clinicalDescription, String code, String callingForm, String userId, String languageId, String specimenNo, String facilityId) throws DataAccessException, IOException, InterruptedException;

	String[] getUserSectionDesc(String sectionCode, String facilityId, String userId);

	/**
	 * Checks if the button should be enabled based on antibody count. PROCEDURE
	 * NAME : DISP_ANT_BTN
	 *
	 * @param patientId ID of the patient to check.
	 * @return true if the button should be enabled, false otherwise.
	 */
	boolean isAntibodyButtonEnabled(String patientId);

	/**
	 * Determines if the RBC Phenotype button should be enabled. PROCEDURE NAME :
	 * DISP_RBCPHENOTYPE_BTN
	 *
	 * @param patientId ID of the patient to check.
	 * @return true if the button should be enabled, false otherwise.
	 */
	boolean isRbcPhenotypeButtonEnabled(String patientId);
  
	void storeAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment)
			throws IOException, InterruptedException;

	Map<String, Object> checkSignificantDecimalDigits(double numericResult, int noOfDecimals, int significantDigits);

	/**
	 * Retrieves the age range for a given test based on sex, age, and other
	 * parameters.
	 *
	 * @param sex            the sex of the person (male, female, unknown)
	 * @param age            the age of the person
	 * @param testCode       the test code for which the age range needs to be
	 *                       fetched
	 * @param specimenNumber the specimen number
	 * @param facilityId     the facility ID
	 * @return a map containing the low and high values for the age range
	 * @throws IOException              if there is an issue with data retrieval
	 * @throws InterruptedException     if the thread is interrupted during
	 *                                  execution
	 * @throws IllegalArgumentException if invalid inputs (like sex) are provided
	 */
	Map<String, Object> getAgeRangeInResult(String sex, String age, String testCode, String specimenNumber,
			String facilityId, String numericPrefix, double numericResult, String patientId)
			throws IOException, InterruptedException, IllegalArgumentException;

	/**
	 * Sets default facility ID and workstation number based on provided parameters.
	 *
	 * @param parameterFacilityId the facility ID from the system parameter or session
	 * @param parameterWsNo       the workstation number from the system parameter or session
	 * @return a map containing the default facility ID and workstation number
	 */
	Map<String, String> setDefaultWsFacilityInsert(String parameterFacilityId, String parameterWsNo);
	
	Map<String, Object> getAgeRangeForCritical(String testCode, String testMethodCode, int intervalSeqNo,
													  String sex, int age, String facilityId);

	/**
	 * PROCEDURE NAME : GET_MDRO_YN,  Form Name : RLTRESVL
	 * Returns a map of MDRO flags for each provided comment code (up to 4).
	 *
	 * @param testCode           the test code
	 * @param resultCommentCode1 optional comment code 1
	 * @param resultCommentCode2 optional comment code 2
	 * @param resultCommentCode3 optional comment code 3
	 * @param resultCommentCode4 optional comment code 4
	 * @return Map with keys nd_mdro_yn1, nd_mdro_yn2, etc., and values as "Y" or
	 * "N"
	 */
	Map<String, String> getMdroFlags(String testCode, String resultCommentCode1, String resultCommentCode2,
			String resultCommentCode3, String resultCommentCode4);

	void insertReflexText(ReflexTextRequestDto requestDto) throws DataAccessException;

	Map<String, String> getResultCommentDescription(String testCode, String commentCode,
													String sectionCode, String languageId);

	String checkIntervalSpecimen(String specimenNo, String facilityId);

	Map<String, Object> postQuery(String specimenNo, String patientId, String testCode, String facilityId,
			String languageId, String resultCommentCode1,String status, String groupTestCode) throws IOException, InterruptedException;

	String postQuerySnomdBlock(String snomdCode, String snomedCode2, String userMarkerCode,
							   String userMarkerCode2, String facilityId, String languageId);

	Map<String, String> postQueryTextBlock(String resultTextCode, String testCode, String languageId,
										   String userMarkerCode, String facilityId);

	String postQueryForOgsmBlock(String organismCode, String anatomySiteCode,
								 String languageId);


	public String getTotalAgeInDays(String patientId) throws IOException, InterruptedException;

	public void setAgeRangeFromTestCode(RlTestResultDTO dto);

	public Double parseNumericResult(String result, String prefix);

	Map<String, Object> getAgeRangeForReporting(String testCode, String testMethodCode,
												Long intervalSequenceNumber, String sex, String age, String facilityId)
			throws IOException, InterruptedException;

	public Map<String, Object> flGetAgeRangeForReporting(String testCode, String testMethodCode,
														 Long intervalSequenceNumber, String sex, String age, String facilityId)
			throws IOException, InterruptedException;

	Map<String,Object> getDaysAndGenderForPatient(String patientId) throws IOException, InterruptedException;

	public String flStoreAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment)
			throws IOException, InterruptedException;


	SectionDTO getSectionDesc(SectionDTO sectionDTO, String callingFrom);

	String getCheckResultNull(InvestigationResultDTO investigationResultDTO, String patientId, String specimenNo, String facilityId,
							  String resultReleaseTypeInd,String languageId);

    void updatePriorityStatus(WorkloadRequestWrapperDTO workloadRequestWrapperDTO);

	Map<String, String> getDeltaReviewOrganism(String patientId, String specimenNo, String facilityId,
											   String testCode, String groupTestCode,LocalDateTime specRegdDate,Object validationRequestDTO, String  workStationNo);

	List<NotifyRecord> getNotifyRecords(String specimenNo, String locale, String dateFormat, String userId, String sectionCode);

	String getCriticalReview(Double numericResult, String numericPrefix, String criticalValueYn,
					  Double lowValueCritical, Double highValueCritical, Optional<String> parameterStopCriStr, String vFlag);

	void unlockSpecimen(String specimenNo, String sectionCode);
	String getLeadingZeros(double finalResult);
}


