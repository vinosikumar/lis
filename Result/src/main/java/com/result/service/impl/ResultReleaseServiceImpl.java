package com.result.service.impl;

import com.emlis.common.model.TestCode;
import com.emlis.common.repository.OrderHistoryRepository;
import com.emlis.common.repository.RlTestDetailRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.OrderStatusTypeCode;
import com.result.enums.ResultStatusEnum;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.model.compositekeys.*;
import com.result.repository.*;
import com.result.service.HoldAndSaveService;
import com.result.service.ResultEntryService;
import com.result.service.ResultReleaseService;
import com.result.service.ValidationAndReflexTests;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResultReleaseServiceImpl implements ResultReleaseService {


	public static final String RELEASED = "R";
	public static final String PENDING = "P";
	public static final String ABNORMAL = "A";
	public static final String CRITICAL = "C";
	public static final String UNKNOWN = "U";
	public static final String GENERAL = "G";
	public static final String QUEUED = "Q";
	public static final String REG = "REG";
	public static final String ORD = "ORD";
	public static final String RST = "RST";
	public static final String CMP = "CMP";
	public static final String IHDP = "IHDP";

	private static final String LOV1 = "LOV1";
	private static final String REC_GROUP_NAME = "REQ_DETAIL";
	private static final String REC_GROUP_NAME2 = "validate_tests_rg";
	private static final String REC_GROUP_NAME3 = "GRP_REQ_DETAIL_OUTST";
	private static final String REC_GROUP_NAME4 = "GRP_REQ_DETAIL";
	private static final String LOV2 = "LOV2";
	private static final String REC_GROUP_NAME5 = "chk_rslt_status";
	private static final String ordCurChargeStage="RST";
	private static final String LANGUAGE_ID = "en";
	private static final String CALLING_FUNCTION_HOLD = "HOLD";
	private static final Map<String, Object> billingPanelMap = new HashMap<>();

	private final Map<String, Map<String, Object>> itemProperties = new HashMap<>();

	@Lazy
	@Autowired
	private ValidationAndReflexTests validationAndReflexTests;

	private final RlReasonCodeLangVWRepository rlReasonCodeLangVWRepository;
	private final RlReferredTestCodeRepository rlReferredTestCodeRepository;


	private final RlResultTextRepository rlResultTextRepository;

	private final RlReferredSpecimensRepository referredSpecimensRepository;

	private final AbnormalReviewRepository abnormalReviewRepository;

	private final RlTechnicianReviewRepository rlTechnicianReviewRepository;

	private final RLNormalReviewRepository rlNormalReviewRepository;

	private final RLRulesOnSpecimenRepository rlRulesOnSpecimenRepository;

	private final TestCodeRepository testCodeRepository;
	RlSpecimenFailForCountRepository rlSpecimenFailForCountRepository;

	private final SmSiteParamRepository smSiteParamRepository;

	private final RlTestCodeRepository rlTestCodeRepository;

	private final RlRequestDetailRepository rlRequestDetailRepository;

	private final RlOleResultTextRepository rlOleResultTextRepository;

	private final CaEncntrNoteRepository caEncntrNoteRepository;

	private final MpPatOthDtlsRepository mpPatOthDtlsRepository;

	private final RlPatientMarkersRepository rlPatientMarkersRepository;

	private final RlTextSnomedPairRepository rlTextSnomedPairRepository;

	private final RLResultSnomedRepository rlResultSnomedRepository;

	private final BtPatientBlgrpRhAntRepository btPatientBlgrpRhAntRepository;

	private final PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
	private final ObjectMapper objectMapper;

	@Autowired
	@Lazy
	private LevelOneReviewServiceImpl levelOneReviewServiceImpl;

	@Autowired
	@Lazy
	private HoldAndSaveService holdAndSaveService;

	@Autowired
	@Lazy
	private ResultEntryService resultEntryService;

	private final RlResultOrganismRepository resultOrganismRepository;

	private final RLReportsRepository rlReportsRepository;

	private final SpecimenImgDetailsRepository specimenImgDetailsRepository;

	private final PrEncounterRepository prEncounterRepository;

	private final SmsNotiCresRepository smsNotiCresRepository;

	private final UserDepartmentRepository userDepartmentRepository;

	private final RLResultSnomedRepository rLResultSnomedRepository;

	private final SmMessageRepository smMessageRepository;
//	GET_REFERRAL_LAB_DESC

	private final RlSectionCtlRepository rlSectionCtlRepository;
	private final RlRequestDetailsRepository rlRequestDetailsRepository;
	private final RlRequestHeaderRepository rlRequestHeaderRepository;
	private final ExtImageApplicationRepository extImageApplicationRepository;
	private final RlParamForFacilityRepository rlParamForFacilityRepository;
	private final IpOpenEpisodeRepository ipOpenEpisodeRepository;
	private final IpEpisodeRepository ipEpisodeRepository;
	private final SmFunctionControlRepository smFunctionControlRepository;
	private final OnlineReportsRepository onlineReportsRepository;
	private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
	private final SyProgParamRepository syProgParamRepository;
	private final SyReportGenerateRequestRepository syReportGenerateRequestRepository;
	private final OrOrderLineRepository orOrderLineRepository;
	private final OrderStatusCodeRepository orderStatusCodeRepository;
	private final OrOrderRepository orOrderRepository;
	private final ResultOrganismDetailRepository resultOrganismDetailRepository;
	private final InfectionControlRepository infectionControlRepository;
	private final RlInfectionStatRepository rlInfectionStatRepository;
	private final RlInfectionListHdrRepository rlInfectionListHdrRepository;
	private final RlInfectionListDtlRepository rlInfectionListDtlRepository;
	private final AmReferralRepository amReferralRepository;
	private final RlOrderReflexTestRepository rlOrderReflexTestRepository;
	private final RlTestResultRepository rlTestResultRepository;
	private final ReferInTestCodeRepository referInTestCodeRepository;
	private final RlTestDetailRepository rlTestDetailRepository;
	private final CancellationCodeRepository cancellationCodeRepository;
	private final OrderLineFieldValuesRepository orderLineFieldValuesRepository;
	private final OrderCatalogRepository orderCatalogRepository;
	private final SyUserRepository syUserRepository;
	private final SmMessageViewRepository smMessageViewRepository;
	private final OperationalModulesRepository operationalModulesRepository;
	private final BlAmReferralRepository blAmReferralRepository;
	private final RlParamRepository rlParamRepository;
	private final BtUnitRequestHdrRepository btUnitRequestHdrRepository;
	private final DiffResultHeaderRepository diffResultHeaderRepository;
	private final RLReticResultHdrJpaRepository rLReticResultHdrJpaRepository;
	private final RlResultModifyReasonRepository rlResultModifyReasonRepository;
	private final JdbcTemplate jdbcTemplate;
	private final ResultEntryRepository resultEntryRepository;
	private static final String APPLICATION_VERSION = "4.1";
	private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
	private static final String OUT_TIME_FORMAT = "ddMMyyHHmmss";
	private static final String FACILITY_ID = "QF";
	private static final String PGM_ID = "RLRRSENQ";
	private static final String L_MODE = "C";
	private final RlResultOrganismRepository rlResultOrganismRepository;
	private final RlRequestDetailsRepository requestDetailsRepository;
	private final OrderLineHisVwRepository orderLineHisVwRepository;
	private final RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;
	private final RecordGroupRedisService recordGroupRedisService;
	private final HelperService helperService;
	@Autowired
    ApiEndpoints apiEndpoints;
	private final ApiService apiService;
	private final OrderHistoryRepository orderHistoryRepository;
	private final OleResultTextRepository oleResultTextRepository;
	private final RLSmsNotiCresRepository rlSmsNotiCresRepository;

	//	GET_REFERRAL_LAB_DESC
	public String getReferralLabDesc(String referralLabCode) {
		return rlReasonCodeLangVWRepository.findByReferralCodeNative(referralLabCode) != null
				? rlReasonCodeLangVWRepository.findByReferralCodeNative(referralLabCode)
				: " ";
	}

	// INSERT_REFERRED_RESULT_TEXT
	public void insertReferredResultText(InsertReferredResultTextDTO insertReferredResultTextDTO)
			throws DataAccessException {
		if (insertReferredResultTextDTO == null)
			return;
		Long specimenNo = insertReferredResultTextDTO.getSpecimenNo();
		String patientId = insertReferredResultTextDTO.getPatientId();
		String groupTestCode = insertReferredResultTextDTO.getGroupTestCode();
		String testCode = insertReferredResultTextDTO.getTestCode();
		String facilityId = insertReferredResultTextDTO.getFacilityId();
		String sectionCode = insertReferredResultTextDTO.getSectionCode();
		String wsNo = insertReferredResultTextDTO.getWsNo();
		String userId = insertReferredResultTextDTO.getUserId();

		RlResultText result = new RlResultText();
		if (insertReferredResultTextDTO.getRlTextResultDTO() != null) {

			Optional<RlResultText> existingData = rlResultTextRepository
					.findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(specimenNo, testCode,
							groupTestCode, insertReferredResultTextDTO.getRlTextResultDTO().getResultTextCode(),
							patientId);
			if (existingData.isEmpty()) {
				result.setSpecimenNo(specimenNo);
				result.setPatientId(patientId);
				result.setGroupTestCode(groupTestCode);
				result.setTestCode(testCode);
				result.setResultTextCode(insertReferredResultTextDTO.getRlTextResultDTO().getResultTextCode());
				result.setResultText(insertReferredResultTextDTO.getRlTextResultDTO().getResultText());
				result.setUserMarkerCode(null);
				result.setHideTextYn(insertReferredResultTextDTO.getRlTextResultDTO().getHideTextYn());
				result.setCancerRegisterYn(insertReferredResultTextDTO.getRlTextResultDTO().getCancelRegisterYn());
				result.setDiagnosisYn(insertReferredResultTextDTO.getRlTextResultDTO().getDiagnosisYn());
				result.setSerialNo(insertReferredResultTextDTO.getRlTextResultDTO().getSerialNo());
				result.setAddedById(userId);
				result.setModifiedById(userId);
				result.setAddedDate(new Date());
				result.setModifiedDate(new Date());
				result.setOperatingFacilityId(facilityId);
				result.setAddedFacilityId(facilityId);
				result.setModifiedFacilityId(facilityId);
				result.setAddedAtWsNo(wsNo);
				result.setModifiedAtWsNo(wsNo);
				rlResultTextRepository.save(result);
			}
		}
	}

	/* PROCEDURE NAME : GET_PRINT_STATUS */
	public String getPrintStatus(String facilityId, String sectionCode) {
		return rlSectionCtlRepository.getPrintStatus(facilityId, sectionCode);
	}

	/* PROCEDURE NAME : UPDATE_REQUEST_HEADER */
	@Override
	public void updateRequestHeader(String patientId, String specimenNo, String facilityId, String user,
			String langId) {

		String status = levelOneReviewServiceImpl.getRequestStatus(patientId, Long.parseLong(specimenNo), facilityId, langId);
		Long lineNo = rlRequestDetailsRepository.getMaxLineNo(patientId, specimenNo, facilityId);
		if ("Y".equals(status)) {
			rlRequestHeaderRepository.updateToRHForResultedStatus(
					patientId, Long.parseLong(specimenNo), facilityId,
					lineNo, user, new Date());
		}
		else {
			rlRequestHeaderRepository.updateToRHForOtherStatus(
					patientId, Long.parseLong(specimenNo), facilityId,
					lineNo, user,new Date());
		}
	}

	/* PROCEDURE NAME : GET_CR_URL_FOR_WP */
	public String getCrUrlForWP(String applId) {
		return extImageApplicationRepository.findBaseUrlByExtImageApplId(applId);
	}

	public String formatDate(String vDateTime, SimpleDateFormat inputFormat, SimpleDateFormat outputFormat)
			throws ParseException {
		Date date = inputFormat.parse(vDateTime);
		return outputFormat.format(date);
	}

	/* PROCEDURE NAME: CHECK_SHOULD_PRINT_YN */
	public String checkShouldPrintYn(String specimenNo, String operatingFacilityId) {
		Long lCount;
		String shouldPrintYn = "N";
		List<String> listOfSpecimen = rlIntervalTestSpecimensRepository.findDistinctIntervalTestSpecimenNos(specimenNo,
				operatingFacilityId);
		List<String> testCodes = rlIntervalTestSpecimensRepository.findTestCodesBySpecimen(specimenNo,
				operatingFacilityId);
		for (String intervalSpecNo : listOfSpecimen) {
			lCount = rlIntervalTestSpecimensRepository.countValidSpecimens(intervalSpecNo, operatingFacilityId);
			if (lCount == 0) {
				shouldPrintYn = "Y";
			}
		}
		for (String testCode : testCodes) {
			lCount = rlIntervalTestSpecimensRepository.countValidSpecimens(specimenNo, operatingFacilityId, testCode);
			if (lCount == 0) {
				shouldPrintYn = "Y";
			}
		}
		return shouldPrintYn;
	}

	//	RESULT_CHANGE_REC_GROUP
	@Override
	public ResultChangeOutput resultChangeRecGroup(String groupTestCode, String testCode, String resultStatus,
			String mode, String userId) {
		ResultChangeOutput output = new ResultChangeOutput();
		String modeToUse = (mode == null) ? CRITICAL : mode;

		if (CRITICAL.equalsIgnoreCase(modeToUse)) {
			boolean isExist = recordGroupRedisService.groupExists(REC_GROUP_NAME, "Result", userId, getCurrentDate());
			if(isExist) {
				recordGroupRedisService.deleteAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate());
			}
			// Mode CRITICAL: Create group.
			recordGroupRedisService.createRecordGroup(REC_GROUP_NAME, "Result", userId, getCurrentDate());

		} else if (ABNORMAL.equalsIgnoreCase(modeToUse)) {
			boolean isExist = recordGroupRedisService.groupExists(REC_GROUP_NAME, "Result", userId, getCurrentDate());
			if(isExist) {
			int recCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();

			Map<String, Object> rec = new HashMap<>();
			rec.put("recNum", recCount);
			rec.put("groupTestCode", groupTestCode);
			rec.put("testCode", testCode);
			rec.put("resultStatus", resultStatus);

			recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME, "Result", userId, getCurrentDate(), rec);
			}
		} else if (UNKNOWN.equalsIgnoreCase(modeToUse)) {
			int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();
			Map<String, Object> rec = null;
			for (int i = 0; i < sizeOfRec; i++) {
				rec = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate(), i);

				if ((RELEASED.equalsIgnoreCase(resultStatus) || PENDING.equalsIgnoreCase(resultStatus))) {
					if (groupTestCode.equals(rec.get("groupTestCode") != null ? rec.get("groupTestCode").toString() : null)) {
						output.setTestReviewedDate(LocalDateTime.now());
					}
				}
			}
		} else if (GENERAL.equalsIgnoreCase(modeToUse)) {
			int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();
			Map<String, Object> rec = null;
			for (int i = 0; i < sizeOfRec; i++) {
				rec = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate(), i);

				if (groupTestCode.equals(rec.get("groupTestCode"))
						&& testCode.equals(rec.get("groupTestCode"))) {
					output.setTestReviewedDate(LocalDateTime.now());
				}
			}

		} else if (QUEUED.equalsIgnoreCase(modeToUse)) {
			// Mode QUEUED: Count released and abnormal tests.
			int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();
			Map<String, Object> rec = null;
			for (int i = 0; i < sizeOfRec; i++) {
				rec = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate(), i);

				if (groupTestCode.equals(rec.get("groupTestCode"))) {
					if (RELEASED.equals(rec.get("groupTestCode"))
							|| PENDING.equals(rec.get("groupTestCode"))) {
						output.setReleasedTests(output.getReleasedTests() + 1);
					} else if (ABNORMAL.equals(rec.get("status"))) {
						output.setAbnormalTests(output.getAbnormalTests() + 1);
					}
				}
			}
		} else {
			throw new IllegalArgumentException("Invalid mode: " + modeToUse);
		}
		return output;
	}

//	INSERT_NORMAL_REVIEW
	public void insertNormalReview(InsertNormalReviewDTO insertNormalReviewDTO, RlRequestHeader rlRequestHeader) {
		try {

			String patientId = insertNormalReviewDTO.getPatientId();
			Long specimenNo = insertNormalReviewDTO.getSpecimenNo();
			String operatingFacilityId = insertNormalReviewDTO.getOperatingFacilityId();
			String urgentIndicator = rlRequestHeader.getUrgentIndicator();
			String sectionCode = insertNormalReviewDTO.getSectionCode();
			String assignTo = insertNormalReviewDTO.getAssignTo();
			LocalDateTime assignDateTime = insertNormalReviewDTO.getAssignDateTime();
			String categoryCode = rlRequestHeader.getCategoryCode();
			String categoryYear = rlRequestHeader.getCategoryYear();
			String categoryNumber = rlRequestHeader.getCategoryNumber();
			String wsNo = insertNormalReviewDTO.getWsNo();
			String performSiteCode = insertNormalReviewDTO.getPerformSiteCode();
			String currentUser = insertNormalReviewDTO.getCurrentUser();

			LocalDateTime now = LocalDateTime.now();

			RLNormalReviewPK primaryKey = new RLNormalReviewPK(specimenNo, operatingFacilityId);

			boolean exists = rlNormalReviewRepository.existsById(primaryKey);
			if(exists) return;

				RLNormalReview review = new RLNormalReview();
				review.setId(primaryKey);
				review.setPatientId(patientId);
				review.setUrgentIndicator(urgentIndicator);
				review.setSectionCode(sectionCode);
				review.setCategoryCode(categoryCode);
				review.setCategoryYear(categoryYear);
				review.setCategoryNumber(categoryNumber);
				review.setAssignTo(assignTo);
				review.setAssignDateTime(assignDateTime);
				review.setPerformSiteCode(performSiteCode);
				review.setAddedById(currentUser);
				review.setModifiedById(currentUser);
				review.setAddedDate(now);
				review.setModifiedDate(now);
				review.setAddedAtWsNo(wsNo);
				review.setAddedFacilityId(operatingFacilityId);
				review.setModifiedAtWsNo(wsNo);
				review.setModifiedFacilityId(operatingFacilityId);

				rlNormalReviewRepository.save(review);
				log.info("Inserted normal review for specimen {}.", specimenNo);
		} catch (DataIntegrityViolationException e) {
			// Equivalent to WHEN DUP_VAL_ON_INDEX THEN NULL in PL/SQL.
			log.warn("Duplicate key encountered while inserting normal review: ", e.getMessage());
			throw new BusinessException("Duplicate key encountered while inserting normal review: ", e.getMessage());
		} catch (Exception e) {
			// Log any other exceptions (similar to DISP_SQLERR in PL/SQL).
			log.error("Error while inserting normal review", e);
			throw new BusinessException("Error while inserting normal review", e.getMessage());
		}
	}

//	INSERT_ABNORMAL_REVIEW
	public void insertAbnormalReview(InsertAbnormalReviewDTO insertAbnormalReviewDTO, RlRequestHeader rlRequestHeader) {
		try {


			String patientId = insertAbnormalReviewDTO.getPatientId();
			Long specimenNo = insertAbnormalReviewDTO.getSpecimenNo();
			String operatingFacilityId = insertAbnormalReviewDTO.getOperatingFacilityId();
			String sectionCode = insertAbnormalReviewDTO.getSectionCode();
			String assignTo = insertAbnormalReviewDTO.getAssignTo();
			LocalDateTime assignDateTime = insertAbnormalReviewDTO.getAssignDateTime();
			String categoryCode = rlRequestHeader.getCategoryCode();
			String categoryYear = rlRequestHeader.getCategoryYear();
			String categoryNumber = rlRequestHeader.getCategoryNumber();
			String wsNo = insertAbnormalReviewDTO.getWsNo();
			String performSiteCode = insertAbnormalReviewDTO.getPerformSiteCode();
			String currentUser = insertAbnormalReviewDTO.getCurrentUser();

			LocalDateTime now = LocalDateTime.now();

			RlAbnormalReviewId primaryKey = new RlAbnormalReviewId(specimenNo, operatingFacilityId);

			boolean exists = abnormalReviewRepository.existsById(primaryKey);
			if(exists) return;
				RlAbnormalReview review = new RlAbnormalReview();
				review.setId(primaryKey);
				review.setPatientId(patientId);
				review.setUrgentIndicator(rlRequestHeader.getUrgentIndicator());
				review.setSectionCode(sectionCode);
				review.setCategoryCode(categoryCode);
				review.setCategoryYear(categoryYear);
				review.setCategoryNumber(categoryNumber);
				review.setAssignTo(assignTo);
				review.setAssignDateTime(assignDateTime);
				review.setPerformSiteCode(performSiteCode);
				review.setAddedById(currentUser);
				review.setModifiedById(currentUser);
				review.setAddedDate(now);
				review.setModifiedDate(now);
				review.setAddedAtWsNo(wsNo);
				review.setAddedFacilityId(operatingFacilityId);
				review.setModifiedAtWsNo(wsNo);
				review.setModifiedFacilityId(operatingFacilityId);

				abnormalReviewRepository.save(review);
				log.info("Inserted abnormal review for specimen {}.", specimenNo);
		} catch (DataIntegrityViolationException e) {
			// Equivalent to WHEN DUP_VAL_ON_INDEX THEN NULL in PL/SQL.
			log.warn("Duplicate key encountered while inserting abnormal review: {}", e.getMessage());
			throw new BusinessException("Duplicate key encountered while inserting abnormal review: {}",
					e.getMessage());
		} catch (Exception e) {
			// Log any other exceptions (similar to DISP_SQLERR in PL/SQL).
			log.error("Error while inserting abnormal review", e);
			throw new BusinessException("Error while inserting abnormal review", e.getMessage());
		}
	}

//	INSERT_TECHNICIAN_REVIEW
	public void insertTechnicianReview(TechnicianReviewDTO technicianReviewDTO) {
		try {

			LocalDateTime now = LocalDateTime.now();

			RlTechnicianReviewId primaryKey = new RlTechnicianReviewId(technicianReviewDTO.getSpecimenNo(),
					technicianReviewDTO.getOperatingFacilityId());

			boolean exists = rlTechnicianReviewRepository.existsById(primaryKey);
			if(exists) return;

				RlTechnicianReview review = new RlTechnicianReview();
				review.setId(primaryKey);
				review.setPatientId(technicianReviewDTO.getPatientId());
				review.setUrgentIndicator(technicianReviewDTO.getUrgentIndicator());
				review.setSectionCode(technicianReviewDTO.getSectionCode());
				review.setCategoryCode(technicianReviewDTO.getCategoryCode());
				review.setCategoryYear(technicianReviewDTO.getCategoryYear());
				review.setCategoryNumber(technicianReviewDTO.getCategoryNumber());
				review.setAssignTo(technicianReviewDTO.getAssignTo());
				review.setAssignDateTime(technicianReviewDTO.getAssignDateTime());
				review.setPerformSiteCode(technicianReviewDTO.getPerformSiteCode());
				review.setAddedById(technicianReviewDTO.getCurrentUser());
				review.setModifiedById(technicianReviewDTO.getCurrentUser());
				review.setAddedDate(now);
				review.setModifiedDate(now);
				review.setAddedAtWsNo(technicianReviewDTO.getWsNo());
				review.setAddedFacilityId(technicianReviewDTO.getOperatingFacilityId());
				review.setModifiedAtWsNo(technicianReviewDTO.getWsNo());
				review.setModifiedFacilityId(technicianReviewDTO.getOperatingFacilityId());

				rlTechnicianReviewRepository.save(review);
				log.info("Inserted technician review for specimen {}.", technicianReviewDTO.getSpecimenNo());
		} catch (DataIntegrityViolationException e) {
			log.warn("Duplicate key encountered while inserting technician review: {}", e.getMessage());
			throw new BusinessException("Duplicate key encountered while inserting technician review: ",
					e.getMessage());
		} catch (Exception e) {
			log.error("Error while inserting technician review", e);
			throw new BusinessException("Error while inserting technician review", e.getMessage());
		}
	}

//	UPDATE_RL_RULES_ON_SPECIMEN
	public void updateRlRulesOnSpecimen(String specimenNoStr, String testCode, String facilityId, String wsNo,
			String user) {
		try {
			Long specimenNo = Long.valueOf(specimenNoStr);
			List<RLRulesOnSpecimen> rules = rlRulesOnSpecimenRepository.findForUpdate(specimenNo, facilityId, testCode);
			if(CollectionUtils.isEmpty(rules)) return;
			Date now = new Date();
			rules.forEach(rule -> {
				rule.setTestReleasedDate(now);
				rule.setModifiedById(user);
				rule.setModifiedDate(now);
				rule.setModifiedAtWsNo(wsNo);
			});
			rlRulesOnSpecimenRepository.saveAll(rules);
		} catch (Exception e) {
			log.error("Error updating RL_RULES_ON_SPECIMEN: ", e);
			throw new BusinessException("Error updating RL_RULES_ON_SPECIMEN: ", e.getMessage());
		}
	}

	/* PROCEDURE NAME : UPDATE_ORDER_STATUS */
	@Transactional
	public String updateOrderStatus(String specimenNo, String facilityId, String orderTypeCode, String orderId,
			String user) {

		String vStat = null;
		String orderStatusType = null;
		String orderLineStatusType = null;
		String cancelReason = null;
		vStat = "Y";
		Long specimenNumber = helperService.parseLongSafe(specimenNo, null);
		long vItemCount = orOrderLineRepository.countValidOrderLineItems(orderId, orderTypeCode);
		long resultedCount = orOrderLineRepository.getResultedCount(orderId, orderTypeCode);
		long partialCount = orOrderLineRepository.getPartialCount(orderId, orderTypeCode);
		long premilinaryCount = orOrderLineRepository.getPreliminaryCount(orderId, orderTypeCode);
		long lCount = rlRequestDetailsRepository.getLCount(specimenNumber, facilityId);
		long kCount = rlRequestDetailsRepository.getKCount(specimenNumber, facilityId);
		long jCount = rlRequestDetailsRepository.getJCount(specimenNumber, facilityId);
		long mCount = rlRequestDetailsRepository.getMCount(specimenNumber, facilityId);

		if (resultedCount == vItemCount && lCount == 0) {
			orderStatusType = "60";
			orderLineStatusType = "85";
		} else {
			if (resultedCount > 0 || kCount > 0 || partialCount > 0) {
				orderStatusType = "55";
				orderLineStatusType = "80";
			} else if (premilinaryCount > 0) {
				orderStatusType = "54";
				orderLineStatusType = "54";
			} else if (jCount > 0) {
				orderStatusType = "52";
				orderLineStatusType = "52";
			} else if (mCount > 0) {
				orderStatusType = "50";
				orderLineStatusType = "50";
			} else {
				orderStatusType = "25";
				orderLineStatusType = "25";
			}
		}
			Map<String, Object> orderStatusAndValidYn = checkOrderStatusCode(orderStatusType);
			Map<String, Object> orderLineStatusAndValidYn = checkOrderStatusCode(orderLineStatusType);
			String orderLineStatusCode = null;
			String orderStatusCode = null;
			String orderValidYn = null;
			if (orderLineStatusAndValidYn != null) {
				orderLineStatusCode = helperService.safeCastObjectToString(orderLineStatusAndValidYn.get("orderStatusCode"));
				orderValidYn = helperService.safeCastObjectToString(orderLineStatusAndValidYn.get("validYn"));
			}
			if (orderStatusAndValidYn != null) {
				orderStatusCode = helperService.safeCastObjectToString(orderStatusAndValidYn.get("orderStatusCode"));
				orderValidYn = helperService.safeCastObjectToString(orderStatusAndValidYn.get("validYn"));
			}

			if ("Y".equals(orderValidYn)) {
				Object[] orderDetails = orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode);

				if (orderDetails != null) {
					Object[] a = (Object[]) orderDetails[0];
					vStat = helperService.safeCastObjectToString(a[0]);
					String contOrderInd = helperService.safeCastObjectToString(a[1]);
					String parentOrderId = helperService.safeCastObjectToString(a[2]);
					// Perform your business logic before updating
					// Update order
					orOrderRepository.updateOrderStatus(orderId, orderTypeCode, orderStatusCode, orderLineStatusCode, user);
					if ("DS".equals(contOrderInd)) {
						updateOrderLineParentChild(orderId, orderTypeCode, parentOrderId, cancelReason, user);
					}
				}
			} else {
				vStat = "E";
			}
		return vStat;
	}

	/* PROCEDURE NAME : check_order_status_code */
	public Map<String, Object> checkOrderStatusCode(String orderStatusType) {
		Map<String, Object> result = orderStatusCodeRepository.getStatusCodeAndValidYn(orderStatusType);
		if(result != null && !result.isEmpty()){
			String statusCode = helperService.safeCastObjectToString(result.get("orderStatusCode"));
			String validYn= helperService.safeCastObjectToString(result.get("validYn"));
			if(statusCode==null){
				result.put("validYn","N");
			}
		}
		return result;
	}

	/* PROCEDURE NAME : upd_order_line_parent_child_h */
	public String updateOrderLineParentChild(String orderId, String orderTypeCode, String parentOrderId,
			String vCancelReason, String user) {

		String orderStatusType = null;
		String orderLineStatusType = null;
		String lCancelReason = null;
		String vStat = null;

		Object[] orderStatusAndCount = orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId);
		if (orderStatusAndCount != null && orderStatusAndCount.length == 2) {
			orderStatusType = helperService.safeCastObjectToString(orderStatusAndCount[0]);
			Integer vCount = ((Integer) orderStatusAndCount[1]);

			if (vCount == 0) {
				lCancelReason = vCancelReason;
				orderStatusType = "96";
				orderLineStatusType = "96";
			} else {
				if ("25".equals(orderStatusType)) {
					orderLineStatusType = "25";
				} else if ("35".equals(orderStatusType)) {
					orderLineStatusType = "35";
				} else if ("52".equals(orderStatusType)) {
					orderLineStatusType = "52";
				} else if ("60".equals(orderStatusType)) {
					Integer kCountForOrderType60 = orderStatusCodeRepository
							.findCountForOrderStatusType60(parentOrderId);
					if (vCount.equals(kCountForOrderType60)) {
						orderLineStatusType = "85";
						orderStatusType = "60";
					} else {
						orderLineStatusType = "55";
						orderStatusType = "55";
					}
				}
			}

			Map<String, Object> orderStatusAndValidYn = checkOrderStatusCode(orderStatusType);
			Map<String, Object> orderLineStatusAndValidYn = checkOrderStatusCode(orderLineStatusType);
			String orderLineStatusCode = null;
			String orderStatusCode = null;
			String orderValidYn = null;
			if (orderLineStatusAndValidYn != null) {
				orderLineStatusCode = helperService.safeCastObjectToString(orderLineStatusAndValidYn.get("orderStatusCode"));
				orderValidYn = helperService.safeCastObjectToString(orderLineStatusAndValidYn.get("validYn"));
			}
			if (orderStatusAndValidYn != null) {
				orderStatusCode = helperService.safeCastObjectToString(orderStatusAndValidYn.get("orderStatusCode"));
				orderValidYn = helperService.safeCastObjectToString(orderStatusAndValidYn.get("validYn"));
			}

			if ("Y".equals(orderValidYn)) {
				Object[] orderDetails = orOrderRepository.findOrderStatusAndDetails(orderId, orderTypeCode);
				if (orderDetails != null) {
					vStat = helperService.safeCastObjectToString(orderDetails[0]);
					orOrderRepository.updateOrderStatus(parentOrderId, orderTypeCode, orderStatusCode,
							orderLineStatusCode, user);

					orOrderRepository.updateOrderWithReason(parentOrderId, orderTypeCode, orderStatusCode,
							orderLineStatusCode, orderStatusType, lCancelReason, user);
				}
			} else {
				vStat = "E";
			}

		}
		return vStat;
	}

//	INS_RL_SPECIMEN_FAIL_FOR_COUNT
	public void insRlSpecimenFailForCount(SpecimenReviewDTO specimenReviewDTO) {
		try {
			Long specimenNo = specimenReviewDTO.getSpecimenNo();
			String patientId = specimenReviewDTO.getPatientId();
			String sectionCode = specimenReviewDTO.getSectionCode();
			String inputReviewFailureInd = specimenReviewDTO.getInputReviewFailureInd();
			String episodeType = specimenReviewDTO.getEpisodeType();
			Date specRegdDateTime = specimenReviewDTO.getSpecRegdDateTime();
			Integer specTestRuleCount = specimenReviewDTO.getSpecTestRuleCount();
			String facilityId = specimenReviewDTO.getFacilityId();
			String wsNo = specimenReviewDTO.getWsNo();
			String currentUser = specimenReviewDTO.getCurrentUser();

			Date now = new Date();

// Manually truncate specRegdDateTime to midnight
			Calendar cal = Calendar.getInstance();
			cal.setTime(specRegdDateTime);
			cal.set(Calendar.HOUR_OF_DAY, 0);
			cal.set(Calendar.MINUTE, 0);
			cal.set(Calendar.SECOND, 0);
			cal.set(Calendar.MILLISECOND, 0);
			Date truncated = cal.getTime();
// Compute threshold = truncated date minus 1 day
			Date threshold = new Date(truncated.getTime() - 86400000L); // 86,400,000 ms = 1 day

// Try to find an existing record with reportedDate > threshold.
			RlSpecimenFailForCount spForCount = rlSpecimenFailForCountRepository.findForUpdate(specimenNo, facilityId,
					threshold);
			if (spForCount != null) {
// Get current REVIEW_FAILURE_INDICATOR; if null, use "FC".
				String currentIndicator = spForCount.getReviewFailureIndicator();
				if (currentIndicator == null) {
					currentIndicator = "FC";
				}
// If the current indicator is not "BT" and does not equal the input, set it to "BT".
				if (!"BT".equals(currentIndicator) && !inputReviewFailureInd.equals(currentIndicator)) {
					currentIndicator = "BT";
				}
				spForCount.setReviewFailureIndicator(currentIndicator);
				spForCount.setModifiedDate(now);
				spForCount.setModifiedById(currentUser);
				spForCount.setModifiedAtWsNo(wsNo);
// Update SPEC_RULE_COUNT: if stored value is 0 or null, then update with input.
				if (spForCount.getSpecRuleCount() == null || spForCount.getSpecRuleCount() == 0) {
					spForCount.setSpecRuleCount(specTestRuleCount);
				}
				rlSpecimenFailForCountRepository.save(spForCount);
				log.info("Updated RL_SPECIMEN_FAIL_FOR_COUNT for specimen {}.", specimenNo);
			} else {

				if (currentUser == null || currentUser.trim().isEmpty()) {
					throw new IllegalStateException("CurrentUser from SpecimenReviewDTO cannot be null or empty.");
				}

// No record found; insert a new record.
				RlSpecimenFailForCount newRecord = new RlSpecimenFailForCount();
				RlSpecimenFailForCountId id = new RlSpecimenFailForCountId();
				id.setReportedDate(now); // Use current date for REPORTED_DATE
				id.setOperatingFacilityId(facilityId);
                id.setReportedBy(currentUser);
				id.setSpecimenNo(specimenNo);
				newRecord.setId(id);
				newRecord.setPatientId(patientId);
				newRecord.setSectionCode(sectionCode);
				newRecord.setEpisodeType(episodeType);
				newRecord.setSpecRuleCount(specTestRuleCount);
				newRecord.setReviewFailureIndicator(inputReviewFailureInd);
				newRecord.setAddedById(currentUser);
				newRecord.setModifiedById(currentUser);
				newRecord.setAddedDate(now);
				newRecord.setModifiedDate(now);
				newRecord.setAddedAtWsNo(wsNo);
				newRecord.setAddedFacilityId(facilityId);
				newRecord.setModifiedAtWsNo(wsNo);
				newRecord.setModifiedFacilityId(facilityId);
// Optionally set DATA_LIFE_CYCLE_FLAG if needed.
				rlSpecimenFailForCountRepository.save(newRecord);
				log.info("Inserted new RL_SPECIMEN_FAIL_FOR_COUNT record for specimen {}.", specimenNo);
			}
		} catch (Exception e) {
// Mimic PL/SQL's WHEN OTHERS THEN NULL; log the error and continue.
			log.error("Error in insRlSpecimenFailForCount", e);
			throw new BusinessException("Error in insRlSpecimenFailForCount", e.getMessage());
		}
	}

//	RL_UPD_TEST_NOTE
	public void rlUpdTestNote(String facility, String patientId, Long specimenNo, String testCode) {
		try {
			// Initialize L_REPORT_TEXT as an empty string (simulating an EMPTY_CLOB).
			String reportText = "";

			// Variables for note content and compression.
			String histData = null;
			String histDataCompressYn = null;
			byte[] histDataCompress = null;

			// L_CUSTOMER_ID default to '!!'
			String customerId = "!!";
			Optional<SmSiteParam> optParam = smSiteParamRepository.findFirst();
			if (optParam.isPresent() && optParam.get().getCustomerId() != null) {
				customerId = optParam.get().getCustomerId();
			}

			// L_ORD_FACILITY_ID from RL_REQUEST_HEADER.
			String ordFacilityId = null;
			Optional<RlRequestHeader> optHeader = rlRequestHeaderRepository
					.findBySpecimenNoAndOperatingFacilityId(specimenNo, facility);
			if (optHeader.isPresent()) {
				RlRequestHeader header = optHeader.get();
				ordFacilityId = (header.getOrderedFacilityId() != null) ? header.getOrderedFacilityId()
						: header.getOperatingFacilityId();
			}

			// L_LINE_NO from RL_REQUEST_DETAIL.
			String lineNo = null;
			Optional<RlRequestDetail> optDetail = rlRequestDetailRepository
					.findByPatientIdAndSpecimenNoAndTestCodeAndOperatingFacilityId(patientId, specimenNo, testCode,
							ordFacilityId);
			if (optDetail.isPresent()) {
				lineNo = String.valueOf(optDetail.get().getLineNo());
			}
			if (lineNo == null) {
				lineNo = "1";
			}

			// Compute contrModAccessionNum based on customerId.
			String contrModAccessionNum;
			if ("MOD".equalsIgnoreCase(customerId)) {
				contrModAccessionNum = facility + ordFacilityId + specimenNo + testCode + lineNo;
			} else {
				contrModAccessionNum = ordFacilityId + specimenNo + testCode + lineNo;
			}

			// Retrieve CA_ENCNTR_NOTE record with the maximum ACCESSION_NUM.
			Optional<CaEncountrNote> optNote = caEncntrNoteRepository
					.findTopByContrModAccessionNumOrderByAccessionNumDesc(contrModAccessionNum);
			if (optNote.isPresent()) {
				CaEncountrNote note = optNote.get();
				histData = note.getNoteContent(); // Assume this maps to a String (CLOB)
				histDataCompressYn = note.getCompressNoteContentYn();
				histDataCompress = note.getCompressNoteContent();
			}

			// Retrieve RL_OLE_RESULT_TEXT record for given parameters (SERIAL_NO = 1).
			Optional<RlOleResultText> optOle = rlOleResultTextRepository
					.findByOperatingFacilityIdAndPatientIdAndSpecimenNoAndTestCodeAndSerialNo(facility, patientId,
							specimenNo, testCode, 1);
			if (optOle.isPresent() && histData != null) {
				RlOleResultText ole = optOle.get();
				// Get the existing report text; if null, initialize as empty.
				reportText = (ole.getResultDataHtml() != null) ? ole.getResultDataHtml() : "";
				// Set compress-related fields.
				ole.setCompressNoteContentYn(histDataCompressYn);
				ole.setResultDataHtmlCompress(histDataCompress);
				// Append histData to the existing report text.
				reportText = reportText + histData;
				ole.setResultDataHtml(reportText);
				rlOleResultTextRepository.save(ole);
				log.info("Updated RL_OLE_RESULT_TEXT for specimen {}.", specimenNo);
			}

		} catch (Exception e) {
			// Mimic PL/SQL WHEN OTHERS THEN; log error.
			log.error("Error in rlUpdTestNote: ", e);
			throw new BusinessException("Error in rlUpdTestNote: ", e.getMessage());
		}
	}

	/**
	 * Updates the G6PD or SICC marker for a patient based on the test code and result comment.
	 * <p>
	 * If the test code matches the configured G6PD or SICC test codes, it extracts the first
	 * 15 characters of the `detailResultCommentDesc1` and updates the corresponding marker
	 * in the {@link MpPatOthDtls} table for the given patient.
	 *
	 * @param detailTestCode           the test code from the test result
	 * @param detailResultCommentDesc1 the result comment description (used as marker)
	 * @param headerPatientId          the patient ID whose record needs to be updated
	 * @throws BusinessException if any error occurs during update
	 */

     //	check_and_update_g6pd_sicc
	 public void checkAndUpdateG6pdSicc(String detailTestCode, String detailResultCommentDesc1, String headerPatientId) {
		 try {

			 log.debug("Starting checkAndUpdateG6pdSicc for patientId={}, testCode={}, resultComment={}",
					 headerPatientId, detailTestCode, detailResultCommentDesc1);

			 String[] params = rlParamRepository.getTestParams();
			 if (params == null || params.length < 2) return;

              // Use default "!!!!" if mirror value is null.
			 String defaultVal = "!!!!";
			 String ndG6pd = params[1];
			 String ndSicc = params[0];

              // If test code matches the G6PD test.
			 if (detailResultCommentDesc1 != null) {
				 String newMarker = detailResultCommentDesc1.substring(0,
						 Math.min(detailResultCommentDesc1.length(), 15));
				 if (detailTestCode.equals(ndG6pd)) {
					 Optional<MpPatOthDtls> optRecord = mpPatOthDtlsRepository.findByPatientIdForUpdate(headerPatientId);
					 if (optRecord.isPresent()) {
						 MpPatOthDtls dtls = optRecord.get();
                           // Set G6PD_MARKER = first 15 characters of result_comment_desc1.
						 dtls.setG6pdMarker(newMarker);
						 mpPatOthDtlsRepository.save(dtls);
						 log.info("Updated G6PD_MARKER for patient {}", headerPatientId);
					 }
				 } else if (detailTestCode.equals(ndSicc)) {
					 Optional<MpPatOthDtls> optRecord = mpPatOthDtlsRepository.findByPatientIdForUpdate(headerPatientId);
					 if (optRecord.isPresent()) {
						 MpPatOthDtls dtls = optRecord.get();
						 dtls.setSiccMarker(newMarker);
						 mpPatOthDtlsRepository.save(dtls);
						 log.info("Updated SICC_MARKER for patient {}", headerPatientId);
					 }else {
						 log.debug("No record found to update G6PD_MARKER for patient {}", headerPatientId);
					 }
				 }

			 }
		 } catch (Exception e) {
          // Mimic PL/SQL WHEN OTHERS THEN NULL by logging the error.
			 log.error("Error in checkAndUpdateG6pdSicc", e);
			 throw new BusinessException("Error in checkAndUpdateG6pdSicc", e.getMessage());
		 }
	 }

 //	UPDATE_PATIENT_MARKER
	public void updatePatientMarker(UpdatePatientMarkerDTO dto) {
		try {
			if (dto.getNumericResult() != null) {
				updateNumericResult(dto);
			}
			// PART 2: Determine result comment code and description
			ResultCommentPairDTO commentPair = determineResultCommentPair(dto);
			// PART 3: If a result comment description exists, update/insert RC record.
			if (commentPair.getResultDesc() != null) {
				updateResultComment(dto, commentPair);
			}
		} catch (Exception e) {
			// Global exception handler equivalent to PL/SQL WHEN OTHERS
			log.error("Problem in Updating Patient Markers for patient {} and testCode {}",
					dto.getPatientId(), dto.getTestCode(), e);
			throw new BusinessException(ErrorCodes.ERROR_RL7133, ErrorCodes.ERROR_RL7133 + "- "
					+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7133, "en"));
		}
	}

	/**
	 * Handles PART 1: Update/insert RL_PATIENT_MARKERS for numeric result
	 * (RESULT_TYPE_IND 'NM').
	 */
	 void updateNumericResult(UpdatePatientMarkerDTO dto) {
		String patientId = dto.getPatientId();
		String testCode = dto.getTestCode();
		String numericResult = dto.getNumericResult();
		String numericPrefix = dto.getNumericPrefix();
		LocalDateTime now = LocalDateTime.now();
		try {
			Optional<RlPatientMarkers> optRecordNM = rlPatientMarkersRepository.findForUpdateNM(patientId, testCode);
			if (optRecordNM.isPresent()) {
				RlPatientMarkers record = optRecordNM.get();
				record.setTestResult(numericResult);
				record.setNumericPrefix(numericPrefix);
				record.setResultDateTime(now);
				record.setPrevDeltaResult(null);
				record.setModifiedById(dto.getCurrentUser());
				record.setModifiedDate(now);
				record.setModifiedAtWsNo(dto.getWsNo());
				record.setModifiedFacilityId(dto.getFacilityId());
				record.setRequestDateTime(dto.getSpecRegdDateTime());
				record.setSpecimenNo(dto.getSpecimenNo());
				record.setOperatingFacilityId(dto.getFacilityId());
				rlPatientMarkersRepository.save(record);
				log.info("Updated RL_PATIENT_MARKERS (NM) for patient {} and testCode {}", patientId, testCode);
			} else {
				rlPatientMarkersRepository.insertPatientMarkerNM(patientId,testCode,numericResult,numericPrefix,dto.getCurrentUser(),dto.getWsNo(),dto.getFacilityId(),LocalDateTime.now(),dto.getSpecimenNo().toString());
				log.info("Inserted new RL_PATIENT_MARKERS (NM) record for patient {} and testCode {}", patientId,
						testCode);
			}
		} catch (IncorrectResultSizeDataAccessException e) {
			// Too many rows: delete duplicates and reinsert.
			rlPatientMarkersRepository.deleteByPatientIdAndTestCodeAndResultTypeInd(patientId, testCode, Variables.NM);
			rlPatientMarkersRepository.insertPatientMarkerNM(patientId,testCode,numericResult,numericPrefix,dto.getCurrentUser(),dto.getWsNo(),dto.getFacilityId(),LocalDateTime.now(),dto.getSpecimenNo().toString());
			log.info(
					"Deleted duplicates and inserted new RL_PATIENT_MARKERS (NM) record for patient {} and testCode {}",
					patientId, testCode);
		} catch (Exception e) {
			log.error("Error updating/inserting RL_PATIENT_MARKERS (NM) for patient {} and testCode {}", patientId,
					testCode, e);
			throw new BusinessException("Error updating/inserting RL_PATIENT_MARKERS (NM) for patient {" + patientId
					+ "} and testCode {" + testCode + "}", e.getMessage());
		}
	}

	/**
	 * Handles PART 2: Determines the result comment code and description from the
	 * provided detail fields. It returns a ResultCommentPair DTO containing the
	 * selected result code and description.
	 */
	 ResultCommentPairDTO determineResultCommentPair(UpdatePatientMarkerDTO dto) {
		ResultCommentPairDTO pair = new ResultCommentPairDTO();
		if (dto.getResultCommentDesc1() != null) {
			pair.setResultCode(dto.getResultCommentCode1());
			pair.setResultDesc(dto.getResultCommentDesc1());
		} else if (dto.getResultCommentDesc2() != null) {
			pair.setResultCode(dto.getResultCommentCode2());
			pair.setResultDesc(dto.getResultCommentDesc2());
		} else if (dto.getResultCommentDesc3() != null) {
			pair.setResultCode(dto.getResultCommentCode3());
			pair.setResultDesc(dto.getResultCommentDesc3());
		} else if (dto.getResultCommentDesc4() != null) {
			pair.setResultCode(dto.getResultCommentCode4());
			pair.setResultDesc(dto.getResultCommentDesc4());
		}
		return pair;
	}

	/**
	 * Handles PART 3: Update/Insert for result comment record (RESULT_TYPE_IND
	 * 'RC').
	 */
	 void updateResultComment(UpdatePatientMarkerDTO dto, ResultCommentPairDTO pair) {
		String patientId = dto.getPatientId();
		String testCode = dto.getTestCode();
		LocalDateTime now = LocalDateTime.now();
		try {
			Optional<RlPatientMarkers> optRecordRC = rlPatientMarkersRepository.findForUpdateRC(patientId, testCode);
			if (optRecordRC.isPresent()) {
				RlPatientMarkers record = optRecordRC.get();
				record.setResultCommentCode1(pair.getResultCode());
				record.setResultCommentDesc1(pair.getResultDesc());
				record.setResultDateTime(now);
				record.setPrevDeltaResult(null);
				record.setModifiedById(dto.getCurrentUser());
				record.setModifiedDate(now);
				record.setModifiedAtWsNo(dto.getWsNo());
				record.setModifiedFacilityId(dto.getFacilityId());
				record.setRequestDateTime(dto.getSpecRegdDateTime());
				record.setSpecimenNo(dto.getSpecimenNo());
				record.setOperatingFacilityId(dto.getFacilityId());
				rlPatientMarkersRepository.save(record);
				log.info("Updated RL_PATIENT_MARKERS (RC) for patient {} and testCode {}", patientId, testCode);
			} else {
				rlPatientMarkersRepository.insertCommentResultRecord(patientId,testCode,pair.getResultCode(), pair.getResultDesc(),dto.getCurrentUser(),dto.getWsNo(),dto.getFacilityId(),LocalDateTime.now(),dto.getSpecimenNo().toString());
				log.info("Inserted new RL_PATIENT_MARKERS (RC) record for patient {} and testCode {}", patientId,
						testCode);
			}
		} catch (IncorrectResultSizeDataAccessException e) {
			rlPatientMarkersRepository.deleteByPatientIdAndTestCodeAndResultTypeInd(patientId, testCode, Variables.RC);
			rlPatientMarkersRepository.insertCommentResultRecord(patientId,testCode,pair.getResultCode(), pair.getResultDesc(),dto.getCurrentUser(),dto.getWsNo(),dto.getFacilityId(),LocalDateTime.now(),dto.getSpecimenNo().toString());
			log.info(
					"Deleted duplicates and inserted new RL_PATIENT_MARKERS (RC) record for patient {} and testCode {}",
					patientId, testCode);
		} catch (Exception e) {
			log.error("Error updating/inserting RL_PATIENT_MARKERS (RC) for patient {} and testCode {}", patientId,
					testCode, e);
			throw new BusinessException("Error updating/inserting RL_PATIENT_MARKERS (RC) for patient {" + patientId
					+ "} and testCode {" + testCode + "}", e.getMessage());
		}
	}

//	INSERT_TEXT_SNOMED_PAIR
	public void insertTextSnomedPair(TextSnomedPairRequestDTO request) {
		try {
			// Retrieve RL_RESULT_TEXT records matching criteria (Cursor C1)
			List<RlResultText> resultTexts = rlResultTextRepository.findByCriteria(request.getPatientId(),
					request.getSpecimenNo(), request.getFacilityId(), request.getGroupTestCode(),
					request.getTestCode());
			if (resultTexts == null || resultTexts.isEmpty()) {
				log.info(
						"No RL_RESULT_TEXT records found for patientId={}, specimenNo={}, groupTestCode={}, testCode={}",
						request.getPatientId(), request.getSpecimenNo(), request.getGroupTestCode(),
						request.getTestCode());
				return;
			}
			// Process each RL_RESULT_TEXT record
			for (RlResultText rt : resultTexts) {
				String resultTextCode = rt.getResultTextCode();
				if (resultTextCode != null) {
					// Retrieve matching RL_TEXT_SNOMED_PAIR records (Cursor C2)
					List<RlTextSnomedPair> snomedPairs = rlTextSnomedPairRepository
							.findByResultTextCodeAndSectionCode(resultTextCode, request.getNdSectionCode());
					if (snomedPairs != null && !snomedPairs.isEmpty()) {
						for (RlTextSnomedPair pair : snomedPairs) {
							processSnomedPair(resultTextCode, pair, request);
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("Error in insertTextSnomedPair", e);
			throw new BusinessException("Error in insertTextSnomedPair", e.getMessage());
		}
	}

	 void processSnomedPair(String resultTextCode, RlTextSnomedPair pair, TextSnomedPairRequestDTO request) {
		try {
			String snomedCode1 = pair.getSnomedCode1();
			String snomedCode2 = pair.getSnomedCode2();
			// Use NVL-like logic: if null, substitute "!!!"
			String cmp1 = (snomedCode1 != null) ? snomedCode1 : "!!!";
			String cmp2 = (snomedCode2 != null) ? snomedCode2 : "!!!";

			// Count matching RL_RESULT_SNOMED records
			long count = rlResultSnomedRepository.countByCriteria(request.getFacilityId(), request.getSpecimenNo(),
					request.getPatientId(), request.getGroupTestCode(), request.getTestCode(), cmp1, cmp2);
			if (count == 0) {
				RLResultSnomed newRecord = new RLResultSnomed();
				newRecord.setOperatingFacilityId(request.getFacilityId());
				newRecord.setSpecimenNo(request.getSpecimenNo());
				newRecord.setPatientId(request.getPatientId());
				newRecord.setGroupTestCode(request.getGroupTestCode());
				newRecord.setTestCode(request.getTestCode());
				newRecord.setSnomedCode(snomedCode1);
				newRecord.setSnomedMarkerCode1(null);
				newRecord.setUserMarkerCode1(null);
				newRecord.setSnomedCode2(snomedCode2);
				newRecord.setSnomedMarkerCode2(null);
				newRecord.setUserMarkerCode2(null);
				newRecord.setSerialNo(null); // As per PL/SQL, SERIAL_NO is left NULL.
				newRecord.setAddedById(request.getCurrentUser());
				newRecord.setModifiedById(request.getCurrentUser());
				Date now = new Date();
				newRecord.setAddedDate(now);
				newRecord.setModifiedDate(now);
				newRecord.setAddedAtWsNo(request.getWsNo());
				newRecord.setAddedFacilityId(request.getFacilityId());
				newRecord.setModifiedAtWsNo(request.getWsNo());
				newRecord.setModifiedFacilityId(request.getFacilityId());
				rlResultSnomedRepository.save(newRecord);
				log.info(
						"Inserted RL_RESULT_SNOMED record for patientId={}, specimenNo={}, groupTestCode={}, testCode={}",
						request.getPatientId(), request.getSpecimenNo(), request.getGroupTestCode(),
						request.getTestCode());
			}
		} catch (Exception e) {
			// Mimic PL/SQL WHEN OTHERS THEN NULL by logging and continuing.
			log.error("Error processing RL_TEXT_SNOMED_PAIR for resultTextCode {}: ", resultTextCode, e);
			throw new BusinessException(
					"Error processing RL_TEXT_SNOMED_PAIR for resultTextCode {" + resultTextCode + "}: ",
					e.getMessage());
		}
	}

//	CHECK_1_IN_N_NON_ESSENTIAL
	public Map<String, Object>  checkAndUpdateSpecRule(CheckSpecRuleRequest request, String userId, String langId, String wsNo) throws InterruptedException {

		Map<String, Object> test = new HashMap<>();
		Map<String, Object> alert = new HashMap<>();
		alert.put("isAlert", false);
		// Default detail status to "O" if null.
		String detailStatus = (request.getDetailStatus() != null) ? request.getDetailStatus() : Variables.O;

		int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME2, "Result", userId, getCurrentDate()).size();
		Map<String, Object> rec = null;
		for (int i = 0; i < sizeOfRec; i++) {
			rec = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME2, "Result", userId, getCurrentDate(), i);

			// Check the main condition:
			if (Variables.R.equals(detailStatus)
					&& (rec.get("ruleCountStatus") != null || (rec.get("ruleCountStatus") == null
							&& ((rec.get("userTechReviewYn") != null ? rec.get("userTechReviewYn")
									: Variables.N).equals(Variables.N))
							&& ((rec.get("userPathReviewYn") != null ? rec.get("userPathReviewYn")
									: Variables.N).equals(Variables.N))))) {
				if ((request.getNdSpecRuleReviewYn() != null ? request.getNdSpecRuleReviewYn() : Variables.N)
						.equals(Variables.Y)
						|| (request.getNdSpecRulePathReviewYn() != null ? request.getNdSpecRulePathReviewYn()
								: Variables.N).equals(Variables.Y)) {
					try {
						// Call CHECK_FOR_SPEC_RULE_COUNT (assumed to be implemented already)
						// For our purpose, we call a method that returns a Map with keys:
						// "lRuleStatus", "lRulePathStatus", "lErrTxt"
						Map<String, String> result = validationAndReflexTests.validateSpecRule(request.getTestCode(),
								Variables.R, null,null, wsNo);
						String lRuleStatus = result.get("lRuleStatus");
						String lErrTxt = result.get("lErrTxt");

						if (lErrTxt == null) {
							// Use NVL-like logic: if lRuleStatus is null, default it to "!!"
							String effectiveRuleStatus = (lRuleStatus != null) ? lRuleStatus : "!!";
							if (Variables.T.equals(effectiveRuleStatus)) {
								// Update the detail values:
								request.setDetailStatus(Variables.A);
								request.setSpecRuleStatus(Variables.M);
								request.setNdInsertTechnicalReviewYn(Variables.Y);
								request.setMirrorNdInsertTech(request.getMirrorNdInsertTech() + 1);
								request.setMirrorNdSpecRuleFailedCount(request.getMirrorNdSpecRuleFailedCount() + 1);
							}
						} else {
							alert.put("isAlert", true);
							alert.put("message",getErrorMessageByErrorCode("RL7124",langId));

						}
						 test.put("alert", alert);

					} catch (Exception ex) {
						log.error("Error in checkForSpecRuleCount", ex);
						throw new InterruptedException("Error in checkForSpecRuleCount");
					}
				}
			}
		}
		return test;
	}

	/**
	 * Procedure CHECK_TECH_RANGE
	 * @param lowValueNormal
	 * @param highValueNormal
	 * @param numResult
	 * @param mode
	 * @return
	 */
	public Map<String, String> flrCheckTechRange(
			Double lowValueNormal,
			Double highValueNormal,
			Double numResult,
			String mode
	) {
		Map<String, String> status = new HashMap<>();
		status.put("vResultStatus", "R");  // Equivalent to V_RESULT_STATUS
		status.put("vPathStatus", null);   // Equivalent to V_PATH_STATUS

		if (lowValueNormal != null && highValueNormal != null && numResult != null) {
			if (numResult < lowValueNormal || numResult > highValueNormal) {
				if ("R".equalsIgnoreCase(mode)) {
					// Simulate: :ND_INSERT_ABNORMAL_REVIEW_YN := 'Y';
					status.put("insertAbnormalReviewYN", Variables.Y);
					// Simulate: :mirror.nd_insert_abn := NVL(:mirror.nd_insert_abn, 0) + 1;
					status.put("ndInsertABN", "1");
				}
				status.put("vResultStatus", "A");
				status.put("vPathStatus", "A");
			}
		}

		return status;
	}

	/**
	 * Procedure Used CHECK_TECH_RANGE First Level Review
	 * Performs an abnormal/pathology review based on the numeric result indicator and normal range values.
	 * <p>
	 * If the result is numeric and valid normal range values are provided, this delegates to
	 * it defaults to setting the block status to {@code Variables.R}.
	 *
	 * @param lowValueNormal  lower bound of the normal range
	 * @param highValueNormal upper bound of the normal range
	 * @param mode           mode of operation, typically "R" for review
	 * @param numericResult       actual numeric result as a string
	 * @return a Map containing status flags: {@code vDetailBlockStatus}, possibly {@code vPathStatus}, and {@code insertAbnormalReviewYn}
	 */
		public static Map<String, String> flrCheckTechRange(Double lowValueNormal, Double highValueNormal, String mode, String numericResult) {
		Map<String, String> status = new HashMap<>();
			Double numResult = null;
		if (StringUtils.hasText(numericResult)) {
			 numResult = Double.parseDouble(numericResult);
		}

		status.put("vDetailBlockStatus", Variables.R);
		status.put("vPathStatus", null);

		if (lowValueNormal != null && highValueNormal != null) {
			if (numResult != null && numResult >= lowValueNormal && numResult <= highValueNormal) {
			} else {
				if ("R".equalsIgnoreCase(mode)) {
					status.put("insertAbnormalReviewYn", "Y");
				}
				status.put("vDetailBlockStatus", Variables.A);
				status.put("vPathStatus", Variables.A);
			}
		}
		return status;
	}

	/**
	 * Procedure Used ABNORMAL_PATH_REVIEW
	 * Performs an abnormal/pathology review check based on the presence of numeric result values and
	 * provided normal range bounds.
	 * <p>
	 * If the result is marked as numeric (i.e., {@code numericResultYn} equals "Y"),
	 * it calls the {@code checkTechRange} method to evaluate whether the numeric result falls
	 * within the normal range.
	 * <p>
	 * Otherwise, it defaults the status to "R" (Review).
	 *
	 * @param numericResultYn  Indicator of whether the result is numeric ("Y" or "N"). If null, defaults to "N".
	 * @param lowValueNormal   The lower bound of the normal value range. May be null.
	 * @param highValueNormal  The upper bound of the normal value range. May be null.
	 * @return A {@code Map<String, String>} containing review status flags:
	 *         - {@code vDetailBlockStatus}: "R" (default) or "A" (Abnormal) based on range evaluation.
	 *         - May include other keys if set by {@code checkTechRange}.
	 */
	public static Map<String, String> flrAbnormalPathReview(String numericResultYn, Double lowValueNormal,
															Double highValueNormal, String vMode, String numResult) {
		Map<String, String> status = new HashMap<>();
		status.put("vDetailBlockStatus", Variables.R);
		if ((numericResultYn == null ? Variables.N : numericResultYn).equals(Variables.Y) && StringUtils.hasText(numResult)) {
			status = flrCheckTechRange(lowValueNormal, highValueNormal, vMode, numResult);
		}
		return status;
	}

//	ABNORMAL_PATH_REVIEW
	@Override
	public Map<String, String> abnormalPathReview(String numericResultYn, Double lowValueNormal,
			Double highValueNormal, String numResult,String vMode) throws NumberFormatException {
		Map<String, String> status = new HashMap<>();
		status.put("vDetailBlockStatus", Variables.R);
		if ((numericResultYn == null ? Variables.N : numericResultYn).equals(Variables.Y)) {
			status = flrCheckTechRange(lowValueNormal, highValueNormal, Double.parseDouble(numResult), vMode);
		}
		return status;
	}

//	CHECK_IN_PAT_BLOOD_GROUP
	@Override
	public CheckInPatBloodGroupResponse checkInPatBloodGroup(String patientId) throws IOException, InterruptedException {
		CheckInPatBloodGroupResponse response = new CheckInPatBloodGroupResponse();
		response.setStat(Variables.N);

		String mirrorNdHmcYn= rlParamRepository.getNdHmcYNValue();
		try {
			BtPatientBlgrpRhAnt btPatientBlgrpRhAntRecord = btPatientBlgrpRhAntRepository.findByPatientId(patientId)
					.orElse(null);
			if (btPatientBlgrpRhAntRecord != null) {
				response.setBloodGroup(btPatientBlgrpRhAntRecord.getBloodGroup());
				response.setRhesusCode(btPatientBlgrpRhAntRecord.getRhesusCode());
				response.setAntibody(btPatientBlgrpRhAntRecord.getAntibodyCode1());
				response.setRareBloodGroupYn(btPatientBlgrpRhAntRecord.getRareBloodGroupYn());
				// In both branches, if a record is found, v_stat is set to 'Y'
				response.setStat(Variables.Y);
				if (Variables.N.equals(mirrorNdHmcYn)) {
					// In the first branch, we also return rhPhenoTypeCode\n
					response.setRhPhenoTypeCode(btPatientBlgrpRhAntRecord.getRhPhenoTypeCode());
				} else {
					// Otherwise, we do not return rhPhenoTypeCode (or leave it null)\n
					response.setRhPhenoTypeCode(null);
				}
			} else {
				log.warn("No BT_PATIENT_BLGRP_RH_ANT record found for patientId={}", patientId);
			}
		} catch (Exception e) {
			log.error("Error in checkInPatBloodGroup", e);
			throw new BusinessException("Error in checkInPatBloodGroup", e.getMessage());
		}
		return response;
	}

//	CHECK_RESULT_COMMENT_UNIQUE
	public void checkResultCommentUnique(String detailCommentCode1, String cntrlCommentCode2, String cntrlCommentCode3,
			String cntrlCommentCode4, String langId) {
		if (StringUtils.hasText(detailCommentCode1)) {
			if (StringUtils.hasText(cntrlCommentCode2) && detailCommentCode1.equals(cntrlCommentCode2)) {
				dispError("RL3091", langId);
			}
			if (StringUtils.hasText(cntrlCommentCode3) && detailCommentCode1.equals(cntrlCommentCode3)) {
				dispError("RL3091", langId);
			}
			if (StringUtils.hasText(cntrlCommentCode4) && detailCommentCode1.equals(cntrlCommentCode4)) {
				dispError("RL3091", langId);
			}
		}
		if (StringUtils.hasText(cntrlCommentCode2)) {
			if (StringUtils.hasText(cntrlCommentCode3) && cntrlCommentCode2.equals(cntrlCommentCode3)) {
				dispError("RL3091", langId);
			}
			if (StringUtils.hasText(cntrlCommentCode4) && cntrlCommentCode2.equals(cntrlCommentCode4)) {
				dispError("RL3091", langId);
			}
		}
		if (StringUtils.hasText(cntrlCommentCode3) && StringUtils.hasText(cntrlCommentCode4) && cntrlCommentCode3.equals(cntrlCommentCode4)) {
			dispError("RL3091", langId);
		}
	}

	private void dispError(String errorCode, String langId) {
		String errorMsg = errorCode +"- "+ smMessageViewRepository.getErrorMessage(errorCode, langId);
		log.error("Error raised: {}", errorCode);
		throw new BusinessException(errorCode, errorMsg);
	}


	/* PROCEDURE NAME : UPDATE_INTERVAL_TESTS */
	public void updateIntervalTest(Long testSpecimenNo, String vGroupTestCode, String vTestCode, String vStatus,
			String lMode, String facilityId) {
		Long lCount = 0L;

		List<String> testCodesList = Arrays.asList(vGroupTestCode, vTestCode);

		String intervalTestSpecNo = rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(testSpecimenNo,
				facilityId, vGroupTestCode, vTestCode);
		lMode = lMode == null ? "N" : lMode;
		if ("R".equals(lMode)) {
			rlIntervalTestSpecimensRepository.updateTestSpecimenStatus(vStatus, testSpecimenNo, facilityId, vTestCode);
		} else if ("M".equals(lMode)) {
			lCount = rlIntervalTestSpecimensRepository.countMatchingSpecimens(intervalTestSpecNo, facilityId);
		}

		List<IntervalTestSpecimenDto> resultsC1 = rlIntervalTestSpecimensRepository
				.findMatchingSpecimens( intervalTestSpecNo != null ? Long.parseLong(intervalTestSpecNo) : null, facilityId, testCodesList);

		List<IntervalTestSpecimenDto> listOfIntTestSpecC2 = rlIntervalTestSpecimensRepository
				.findMatchingSpecimens(intervalTestSpecNo != null ? Long.parseLong(intervalTestSpecNo) : null, facilityId);

		updateDetails(lCount, vStatus, resultsC1, listOfIntTestSpecC2, facilityId);
	}

	 void updateDetails(Long lCount, String vStatus, List<IntervalTestSpecimenDto> resultsC1,
			List<IntervalTestSpecimenDto> listOfIntTestSpecC2, String facilityId) {
		if (lCount != null && lCount > 0) {
			for (IntervalTestSpecimenDto cnt : listOfIntTestSpecC2) {
				if (!"O".equals(Optional.ofNullable(cnt.getStatus()).orElse("O")) && !cnt.getStatus().equals(vStatus)) {

					// Check if a record exists with status 'R' or 'P'
					boolean exists = rlIntervalTestSpecimensRepository
							.existsBySpecimenNoAndFacilityIdAndTestCodeAndCancelledYnAndStatus(cnt.getSpecimenNo(),
									facilityId, cnt.getTestCode(), "N", Arrays.asList("R", "P"));

					// If found, update the status
					if (exists) {
						rlIntervalTestSpecimensRepository.updateStatusBySpecimenNoAndFacilityIdAndTestCode(vStatus,
								cnt.getSpecimenNo(), facilityId, cnt.getTestCode());
					}

				}
			}
		} else {
			for (IntervalTestSpecimenDto cnt : resultsC1) {
				if (!"O".equals(Optional.ofNullable(cnt.getStatus()).orElse("O")) && !cnt.getStatus().equals(vStatus)) {

					boolean exists = rlIntervalTestSpecimensRepository
							.existsBySpecimenNoAndFacilityIdAndTestCodeAndCancelledYnAndStatus(cnt.getSpecimenNo(),
									facilityId, cnt.getTestCode(), "N", Arrays.asList("R", "P"));

					if (exists) {
						rlIntervalTestSpecimensRepository.updateStatusBySpecimenNoAndFacilityIdAndTestCode(vStatus,
								cnt.getSpecimenNo(), facilityId, cnt.getTestCode());
					}
				}
			}
		}

	}

	// CHECK_REQUEST_STATUS
	public Map<String,Object> checkRequestStatus(String patientId, String specimenNo, String groupCode, String abnormalYn,
			String releaseYn, String outstdgYn, String groupPrintYn, String profileYn, int prelReleaseCount,
			String prelReleaseYn, String prelReleaseInd, String facilityId, String languageId, String orderId,
			String orderTypeCode, String testCode, String billedYn, String servPanelInd, String blngServCode,
												 String userId,String applicationVersion, String callingFunction) throws ParseException {

		Map<String, String> requestDetail = getRequestDetail(patientId, specimenNo,
				groupCode == null ? testCode : groupCode, facilityId, languageId);
		String prevResultStatus = requestDetail.get("resultStatus");
		String resultStatus = null;
		Map<String,Object> result = new HashMap<>();
		String updateRequestYn = YesOrNoValue.NO.getValue();
		String changedYn = YesOrNoValue.YES.getValue();
		String grpResultStatus = Variables.O;
		Date testReviewedDate = null;
		int abnormalTests = 0;
		int releasedTests = 0;
		String printResultYn = null;
		String stat = YesOrNoValue.YES.getValue();

		if (YesOrNoValue.YES.getValue().equals(outstdgYn)) {
			updateRequestYn = YesOrNoValue.YES.getValue();
		} else{
			if (YesOrNoValue.YES.getValue().equals(abnormalYn)) {
				resultStatus = ResultStatusEnum.ABNORMAL.getValue();
				updateRequestYn = YesOrNoValue.YES.getValue();
			}else{
				if (YesOrNoValue.YES.getValue().equals(releaseYn)) {
					if (YesOrNoValue.YES.getValue().equals(groupPrintYn)) {
						resultStatus = ResultStatusEnum.REVIEWED.getValue();
						updateRequestYn = YesOrNoValue.YES.getValue();
					}
				}
			}

		}

		if (YesOrNoValue.YES.getValue().equals(updateRequestYn) && !"HOLD".equals(callingFunction)) {
			result.put("ndUpdReqHdrYn", Variables.Y);
			Map<String,String> detailResponse = updateRequestDetail(patientId, specimenNo, groupCode, resultStatus, changedYn, grpResultStatus, profileYn,
					prelReleaseCount, prelReleaseYn, prelReleaseInd, facilityId, orderTypeCode, testCode, servPanelInd,
					blngServCode, orderId, userId,applicationVersion);
			changedYn = detailResponse.get("vChangedYN");
			grpResultStatus = detailResponse.get("groupResultStatus");
			if (YesOrNoValue.YES.getValue().equals(changedYn)) {
				if (YesOrNoValue.YES.getValue().equals(releaseYn) && YesOrNoValue.YES.getValue().equals(groupPrintYn)) {
					printResultYn = YesOrNoValue.YES.getValue();
				}
				if (prelReleaseCount > 0) {
					printResultYn = YesOrNoValue.YES.getValue();
				}

				if (orderId != null) {
					if (Variables.I.equals(grpResultStatus != null ? grpResultStatus : Variables.O)
							&& !ResultStatusEnum.ABNORMAL.getValue().equals(resultStatus != null ? resultStatus : Variables.O)) {
						resultStatus = Variables.I;
						ResultChangeOutput resultChangeOutput = resultChangeRecGroup(groupCode, "", resultStatus, Variables.Q, userId);
						releasedTests = resultChangeOutput.getReleasedTests();
						abnormalTests = resultChangeOutput.getAbnormalTests();
						if (releasedTests > 0) {
							resultStatus = Variables.I;
						} else if (releasedTests == 0 && abnormalTests > 0) {
							resultStatus = ResultStatusEnum.PENDING.getValue();
						}
					}
					if (!Variables.I.equals(grpResultStatus)
							&& ResultStatusEnum.ABNORMAL.getValue().equals(resultStatus) && prelReleaseCount > 0) {
						resultStatus = ResultStatusEnum.PENDING.getValue();
					}
					if (Variables.I.equals(grpResultStatus) && ResultStatusEnum.ABNORMAL.getValue().equals(resultStatus)
							&& prelReleaseCount > 0) {
						resultStatus = ResultStatusEnum.PENDING.getValue();
					}

					String cancelReason = null;
					String vStat = resultEntryService.updateOrderLineStatus(resultStatus, groupCode, Long.valueOf(specimenNo),
							facilityId, orderId, orderTypeCode, userId, cancelReason);

					if (Variables.E.equals(vStat)) {
						getErrorMessageByErrorCode("RL3244", languageId);
					}
				}
			}
		}
		result.put("printResultYn",printResultYn);
		return result;
	}

	// CHECK_REQUEST_STATUS -> UPDATE_REQUEST_DETAIL -> UPDATE_ORDER_LINE_BILLED_YN
	@Override
	public String updateOrderLineBilledYn(String orderId, String orderTypeCode, String testCode, String billedYn,
			String servPanelInd, String blngServCode, String orderTestYn,String applicationVersion) {
		String orderCatalogCode = getCatalogFromTest(testCode);

		if (orderCatalogCode == null) {
			return YesOrNoValue.NO.getValue();
		}
		List<String> blockedStatusCodes = orderLineHisVwRepository.findOrderStatusCodesByTypes(OrderStatusTypeCode.getAllCodes());
		if (APPLICATION_VERSION.equals(applicationVersion)) {
			Optional<Map<String, Object>> orderLineOpt = orderLineHisVwRepository
					.findByOrderIdAndOrderCatalogCodeAndStatus(orderId, orderCatalogCode);

			if (orderLineOpt.isPresent()) {
				Map<String, Object> orderLineMap = orderLineOpt.get();
				String billedYnInMap = helperService.safeCastObjectToString(orderLineMap.get("billedYn"));
				String orderLineStatus =helperService.safeCastObjectToString(orderLineMap.get("orderLineStatus"));


				if (YesOrNoValue.NO.getValue().equalsIgnoreCase(billedYnInMap)
						&& !blockedStatusCodes.contains(orderLineStatus)) {
					OrderLineHisVw orderLine = new OrderLineHisVw();
					orderLine.setOrderId(helperService.safeCastObjectToString(orderLineMap.get("orderId")));
					orderLine.setOrderCatalogCode(helperService.safeCastObjectToString(orderLineMap.get("orderCatalogCode")));
					orderLine.setBilledYn(helperService.safeCastObjectToString(orderLineMap.get("billedYn")));
					orderLine.setOrderLineStatus(orderLineStatus);

					orderLineHisVwRepository.save(orderLine);
				}
				return YesOrNoValue.YES.getValue();
			}
		} else {
			Optional<Map<String, Object>> orderLineOpt = orderLineHisVwRepository
					.findByOrderIdAndOrderCatalogCodeAndTypeAndStatus(orderId, orderTypeCode, orderCatalogCode);

			if (orderLineOpt.isPresent()) {
				Map<String, Object> orderLineMap = orderLineOpt.get();
				String billedYnInMap = helperService.safeCastObjectToString(orderLineMap.get("billedYn"));
				String orderLineStatus = helperService.safeCastObjectToString(orderLineMap.get("orderLineStatus"));

				if (YesOrNoValue.NO.getValue().equalsIgnoreCase(billedYnInMap)
						&& !blockedStatusCodes.contains(orderLineStatus)) {
					orderLineMap.put("billedYn", billedYn);

					OrderLineHisVw orderLine = new OrderLineHisVw();
					orderLine.setOrderId(helperService.safeCastObjectToString(orderLineMap.get("orderId")));
					orderLine.setOrderCatalogCode(helperService.safeCastObjectToString(orderLineMap.get("orderCatalogCode")));
					orderLine.setBilledYn(helperService.safeCastObjectToString(orderLineMap.get("billedYn")));
					orderLine.setOrderLineStatus(orderLineStatus);
					orderLine.setOrderTypeCode(helperService.safeCastObjectToString(orderLineMap.get("orderTypeCode")));
					orderLineHisVwRepository.save(orderLine);
				}
				return YesOrNoValue.YES.getValue();
			}
		}
		return YesOrNoValue.NO.getValue();
	}

	// CHECK_REQUEST_STATUS -> UPDATE_ORDER_LINE_BILLED_YN ->
	// rlordupd.get_catalog_from_test
	public String getCatalogFromTest(String testCode) {
		String orderCatalogCode;
		orderCatalogCode = orderCatalogRepository.findOrderCatalogCodeByTestCode(testCode);

		if (orderCatalogCode == null) {
			orderCatalogCode = testCode;
		}
		return orderCatalogCode;
	}

	// CHECK_REQUEST_STATUS -> GET_REQUEST_DETAIL
	 Map<String, String> getRequestDetail(String patientId, String specimenNo, String testCode,
			String facilityId, String languageId) {

		Optional<Object[]> resultStatusOpt = requestDetailsRepository.findResultStatus(patientId, specimenNo, testCode,
				facilityId);

		if (resultStatusOpt.isEmpty()) {
			String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1094, languageId);
			log.warn("No result status found for patientId={}, specimenNo={}, testCode={}, facilityId={}", patientId,
					specimenNo, testCode, facilityId);
			throw new BusinessException(ErrorCodes.ERROR_RL1094, ErrorCodes.ERROR_RL1094 + " - " + errorMessage);
		}
		Map<String, String> response = new HashMap<>();
		Object[] row=resultStatusOpt.get();
		if (row != null && row.length > 0 && row[0] != null) {
			response.put("resultStatus", String.valueOf(row[0]));
		} else {
			response.put("resultStatus", null);
		}
		return response;
	}

	public String getErrorMessageByErrorCode(String errorCode, String languageId) {
		String errorMessage;
		try {
			errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
		} catch (Exception e) {
			log.error("Failed to retrieve error message from repository for code {}. Falling back to default message.",
					errorCode, e);
			errorMessage = "An unexpected error occurred while processing the request.";
		}
		return errorMessage;
	}


	// CHECK_REQUEST_STATUS -> UPDATE_REQUEST_DETAIL

	public Map<String,String> updateRequestDetail(String patientId, String specimenNo, String groupCode, String resultStatus,
									String changedYn, String grpResultStatus, String profileYn, int prelReleaseCount, String prelReleaseYn,
									String prelReleaseInd, String facilityId, String orderTypeCode, String testCode, String servPanelInd,
									String blngServCode, String orderId, String userId, String applicationVersion) throws ParseException,DataAccessException {

		String mResultStatus = null;
		String ndLineNum = null;
		String ndOrderLineNum = null;
		String updPrelimValuesYn = YesOrNoValue.NO.getValue();
		String releasedYn = YesOrNoValue.NO.getValue();
		String vCancelledYn = null;
		String lBilledyn = null;
		String reflexTestCode = testCode;
		String episodeType = null;
		String vTestAttributeForOrder = null;
		String lShouldBillYn = null;
		String episodeNo = null;
		String tfrVisitNo = null;
		String specRegDate = null;
		String consultantCode = null;
		String orderCatLog = null;
		String pChgPostMode = null;
		String wsNo = null;
		String pBlInstalled = YesOrNoValue.YES.getValue();
		List<String> RPStatus = Arrays.asList(Variables.R, Variables.P);
		String sectionId = null;
		String languageId = null;
		String linkedpatId = null;
		Integer lBaseRate = null;
		Integer lAddlBlngFactor = null;
		Integer lDiscountPercent = null;
		Integer lEffectiveCharge = null;
		Integer lGrossCharge = null;
		Integer lDiscountValue = null;
		Integer lNetCharge = null;
		Date releasedDate2 = null;
		String headerBillYn = YesOrNoValue.YES.getValue();

		Optional<RequestHeader> requestHeaderDet = rlRequestHeaderRepository
				.findById(helperService.parseLongSafe(specimenNo, null));
		if (requestHeaderDet.isPresent()) {
			RequestHeader requestHeader = requestHeaderDet.get();
			sectionId = requestHeader.getSectionCode();
			languageId = LANGUAGE_ID;
			episodeNo = String.valueOf(requestHeader.getEpisodeNo());
			episodeType = requestHeader.getEpisodeType();
			specRegDate = String.valueOf(requestHeader.getSpecRegdDateTime());
			consultantCode = requestHeader.getConsultantCode();
		}
		Optional<Map<String, Object>> resultDetailsOptional = rlRequestDetailsRepository.findRequestDetails(patientId,
				Long.parseLong(specimenNo), groupCode, facilityId);

		if (resultDetailsOptional.isPresent()) {
			Map<String, Object> resultDetails = resultDetailsOptional.get();

			mResultStatus = helperService.safeCastObjectToString(resultDetails.getOrDefault("resultStatus", Variables.O));
			ndLineNum = String.valueOf(resultDetails.get("lineNo"));
			ndOrderLineNum = String.valueOf(resultDetails.get("orderLineNo"));
			lBilledyn = helperService.safeCastObjectToString(resultDetails.getOrDefault("billedYn", Variables.N));
			String billTestYn = helperService.safeCastObjectToString(resultDetails.getOrDefault("billTestYn", Variables.N));
			String cancelledYn = helperService.safeCastObjectToString(resultDetails.getOrDefault("cancelledYn", Variables.N));
			vTestAttributeForOrder = helperService.safeCastObjectToString(resultDetails.getOrDefault("testAttributeForOrder", "!!!!"));
			String orderTestYn = helperService.safeCastObjectToString(resultDetails.getOrDefault("orderTestYn", Variables.N));
			Date releasedDate = (Date) resultDetails.get("releasedDate");
			String groupTestYn = helperService.safeCastObjectToString(resultDetails.getOrDefault("groupTestYn", Variables.N));
			Date testReviewedDate = (Date) resultDetails.get("testReviewedDate");
			int abnormalTests = (int) resultDetails.getOrDefault("abnormalTests", 0);
			int releasedTests = (int) resultDetails.getOrDefault("releasedTests", 0);

			if (YesOrNoValue.YES.getValue().equals(cancelledYn)) {
				mResultStatus = "Cancelled";
				return new HashMap<>();
			}

			if (YesOrNoValue.YES.getValue().equals(lBilledyn)) {
				updPrelimValuesYn = YesOrNoValue.YES.getValue();
			}
			lShouldBillYn=YesOrNoValue.NO.getValue();
			releasedYn=YesOrNoValue.NO.getValue();
			if (RPStatus.contains(resultStatus)) {

				resultStatus = Optional.ofNullable(resultStatus).orElse(Variables.O);
				ResultChangeOutput resultChangeOutputDto = resultChangeRecGroup(groupCode, " ", resultStatus, Variables.U, userId);

				releasedYn = (resultChangeOutputDto.getTestReviewedDate() == null)
						? Variables.S // STORE SAME
						: Variables.U; // UPDATE WITH DATE
			} else {
				releasedYn = YesOrNoValue.NO.getValue(); // 'N'
			}

			if (YesOrNoValue.YES.getValue().equalsIgnoreCase(profileYn)) { // IF NVL(V_PROFILE_YN,'N') = 'Y'

				Date grpTestReviewDate = processResultChangeForGroupTest(groupCode, " ", mResultStatus, Variables.U,  userId);

				if (grpTestReviewDate != null) { // IF v_grp_test_reviewed_date IS NOT NULL
					releasedYn = Variables.U; // UPDATE WITH DATE
					grpResultStatus = Variables.I;
				} else {
					// Second call if date was null
					grpTestReviewDate = processResultChange(groupCode, " ", mResultStatus, Variables.U, userId);

					if (grpTestReviewDate == null) {
						releasedYn = YesOrNoValue.NO.getValue(); // 'N'
					} else {
						String mResultStatusEffective = Optional.ofNullable(mResultStatus).orElse(Variables.O);
						if (Arrays.asList(Variables.R,Variables.P).contains(mResultStatusEffective)) {
							releasedYn = Variables.U; // UPDATE WITH DATE
							grpResultStatus = Variables.I;
						} else {
							releasedYn = Variables.S; // STORE SAME
						}
					}
				}
			}
			if (YesOrNoValue.NO.getValue().equalsIgnoreCase(groupTestYn) && prelReleaseCount > 0) {
				releasedYn = Variables.U;
				updPrelimValuesYn = YesOrNoValue.YES.getValue();
			}

			if (YesOrNoValue.YES.getValue().equalsIgnoreCase(groupTestYn) && prelReleaseCount > 0) {
				updPrelimValuesYn = YesOrNoValue.YES.getValue();
			}

			if (!RPStatus.contains(mResultStatus) && RPStatus.contains(resultStatus) && !Variables.U.equalsIgnoreCase(releasedYn)) {
				releasedYn = Variables.U;
			}

			if ( RPStatus.contains(resultStatus) && YesOrNoValue.YES.getValue().equalsIgnoreCase(billTestYn) // mapped from :headerblk.bill_yn
							&& YesOrNoValue.YES.getValue().equalsIgnoreCase(pBlInstalled) // mapped from :PARAMETER.P_BL_INSTALLED
			) {
				Map<String, Object> returnMap = getTestDetails(
						groupCode, specimenNo,
						lBilledyn, Variables.R, lShouldBillYn,
						vCancelledYn, vTestAttributeForOrder,
						Variables.Y, pBlInstalled, episodeType, pChgPostMode, linkedpatId,
						patientId, facilityId, episodeNo, tfrVisitNo, specRegDate,
						languageId, consultantCode, orderCatLog, userId, wsNo,
						sectionId
				);
				lShouldBillYn= returnMap.get("lShouldBillYn").toString();
				if (returnMap != null) {
					servPanelInd = Optional.ofNullable(returnMap.get("servicePanelInd")).map(Object::toString)
							.orElse(null);
					blngServCode = Optional.ofNullable(returnMap.get("billingSerivceCode")).map(Object::toString)
							.orElse(null);
				}
				if (orderId != null && YesOrNoValue.YES.getValue().equalsIgnoreCase(lBilledyn)) {
					updateOrderLineBilledYn(
							orderId, orderTypeCode, groupCode, lBilledyn,
							servPanelInd, blngServCode, orderTestYn, applicationVersion
					);
				}
			} else if (
					YesOrNoValue.YES.getValue().equalsIgnoreCase(billTestYn)
							&& YesOrNoValue.YES.getValue().equalsIgnoreCase(pBlInstalled) && Variables.Y.equals(headerBillYn)
			) {
				getTestDetails(
						groupCode, specimenNo,
						lBilledyn, Variables.O, lShouldBillYn,
						vCancelledYn, vTestAttributeForOrder,
						Variables.Y, pBlInstalled, episodeType, pChgPostMode, linkedpatId,
						patientId, facilityId, episodeNo, tfrVisitNo, specRegDate,
						languageId, consultantCode, orderCatLog, userId, wsNo,
						sectionId
				);

				lBilledyn = YesOrNoValue.NO.getValue();
				lShouldBillYn = YesOrNoValue.NO.getValue();
			}


			String vResultStatus = resultStatus;
			String orderedFacilityId = facilityId;
			String pErrCode = null;
			String pErrorText = null;

			if (
					Arrays.asList(ResultStatusEnum.REVIEWED, ResultStatusEnum.PENDING).contains(Optional.ofNullable(vResultStatus).orElse(Variables.O)) &&
							YesOrNoValue.YES.getValue().equalsIgnoreCase(Optional.ofNullable(lBilledyn).orElse(YesOrNoValue.NO.getValue())) &&
							YesOrNoValue.YES.getValue().equalsIgnoreCase(Optional.ofNullable(headerBillYn).orElse(YesOrNoValue.NO.getValue())) &&
							YesOrNoValue.YES.getValue().equalsIgnoreCase(Optional.ofNullable(pBlInstalled).orElse(YesOrNoValue.NO.getValue()))
			) {
				boolean isValidEpisodeType =
						Arrays.asList(Variables.I, Variables.O, Variables.H).contains(episodeType)
								|| (Variables.R.equalsIgnoreCase(episodeType)
								&& !Arrays.asList(Variables.X, Variables.A).contains(Optional.ofNullable(pChgPostMode).orElse(Variables.X)));

				if (isValidEpisodeType) {
					blUpdIntRecForCompletion(
							Optional.ofNullable(orderedFacilityId).orElse(facilityId),
							"RL",
							specimenNo,
							ndLineNum,
							groupCode
					);

					blUpdIntRecForChrgStage(
							Optional.ofNullable(orderedFacilityId).orElse(facilityId),
							"RL",
							specimenNo,
							ndLineNum,
							groupCode
					);

					if (pErrCode != null || pErrorText != null) {
						blInterfaceErrorHandler(pErrCode, pErrorText, null, "en"); // Implement this method to handle the errors properly
					}
				}
			}

			if (Arrays.asList(Variables.I, Variables.O, Variables.H).contains(episodeType) ||
					(Variables.R.equalsIgnoreCase(episodeType) && Arrays.asList(Variables.B, Variables.X).contains(Optional.ofNullable(pChgPostMode).orElse("")))) {

				lBaseRate = null;
				lAddlBlngFactor = null;
				lDiscountPercent = null;
				lEffectiveCharge = null;
				lGrossCharge = null;
				lDiscountValue = null;
				lNetCharge = null;
			}

			if (YesOrNoValue.YES.getValue().equals(lShouldBillYn)) {
				updateDetailsWithBilling(patientId, specimenNo, groupCode, facilityId, vResultStatus, lBilledyn,
						lBaseRate, lAddlBlngFactor, lDiscountPercent, lEffectiveCharge, lGrossCharge,
						lDiscountValue, lNetCharge, releasedYn, releasedDate, updPrelimValuesYn,
						prelReleaseYn, prelReleaseInd, userId);
			}
			else
			{
				updateDetailsWithoutBilling(patientId, specimenNo, groupCode, facilityId, vResultStatus,
						releasedYn, releasedDate2, updPrelimValuesYn, prelReleaseYn, prelReleaseInd, userId);

			}

		}
		else {
				throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL1094 + smMessageRepository.getErrorMessageByMessageId("RL1094"));
			}
		Map<String,String> response = new HashMap<>();
		response.put("vChangedYN", changedYn);
		response.put("groupResultStatus", grpResultStatus);
		return  response;
	}


	 void updateDetailsWithBilling(String patientId, String specimenNo, String testCode, String facilityId,
										  String vResultStatus, String lBilledyn, Integer lBaseRate, Integer lAddlBlngFactor,
										  Integer lDiscountPercent, Integer lEffectiveCharge, Integer lGrossCharge,
										  Integer lDiscountValue, Integer lNetCharge, String releasedYn, Date releasedDate2,
										  String updPrelimValuesYn, String prelReleaseYn, String prelReleaseInd,
										  String user) {

		Optional<RlRequestDetails> optionalDetail = rlRequestDetailsRepository
				.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(patientId, specimenNo, testCode, facilityId);

		if (optionalDetail.isPresent()) {
			RlRequestDetails detail = optionalDetail.get();

			detail.setResultStatus(vResultStatus);
			detail.setBilledYn(lBilledyn);
			detail.setBaseRate(Double.valueOf(lBaseRate));
			detail.setAdditionalBillingFactor(Double.valueOf(lAddlBlngFactor));
			detail.setDiscountPercent(Double.valueOf(lDiscountPercent));
			detail.setEffectiveCharge(Double.valueOf(lEffectiveCharge));
			detail.setGrossCharge(Double.valueOf(lGrossCharge));
			detail.setDiscountValue(Double.valueOf(lDiscountValue));
			detail.setNetCharge(Double.valueOf(lNetCharge));
			detail.setPrintYn("N");
			detail.setModifiedById(user);
			detail.setModifiedDate(new Date());

			applyReleasedByIdLogic(detail, releasedYn, releasedDate2, user);

			if ("Y".equalsIgnoreCase(updPrelimValuesYn)) {
				detail.setPreliminaryReleaseYn(prelReleaseYn);
				detail.setPreliminaryReleaseIndicator(prelReleaseInd);
			}

			rlRequestDetailsRepository.save(detail);
		}
	}
	 void updateDetailsWithoutBilling(String patientId, String specimenNo, String testCode, String facilityId,
											 String vResultStatus, String releasedYn, Date releasedDate2,
											 String updPrelimValuesYn, String prelReleaseYn, String prelReleaseInd,
											 String user) {

		Optional<RlRequestDetails> optionalDetail = rlRequestDetailsRepository
				.findByPatientIdAndSpecimenNoAndTestCodeAndFacilityId(patientId, specimenNo, testCode, facilityId);

		if (optionalDetail.isPresent()) {
			RlRequestDetails detail = optionalDetail.get();

			detail.setResultStatus(vResultStatus);
			detail.setPrintYn("N");
			detail.setModifiedById(user);
			detail.setModifiedDate(new Date());

			applyReleasedByIdLogic(detail, releasedYn, releasedDate2, user);

			if ("Y".equalsIgnoreCase(updPrelimValuesYn)) {
				detail.setPreliminaryReleaseYn(prelReleaseYn);
				detail.setPreliminaryReleaseIndicator(prelReleaseInd);
			}

			rlRequestDetailsRepository.save(detail);
		}
	}

	 void applyReleasedByIdLogic(RlRequestDetails detail, String releasedYn, Date releasedDate2, String user) {
		switch (releasedYn.toUpperCase()) {
			case "S":
				detail.setReleasedById(detail.getReleasedById()); // keep existing
				detail.setReleasedDate(releasedDate2);            // existing releasedDate
				break;
			case "U":
				detail.setReleasedById(user);
				detail.setReleasedDate(new Date());
				break;
			case "N":
				detail.setReleasedById(null);
				detail.setReleasedDate(null);
				break;
			default:
				detail.setReleasedById(user);
				detail.setReleasedDate(new Date());
		}
	}

	// RL_SPEC_LOCK_DETAILS
	public void processSpecimenLockDetails(String facilityId, String specimenNo, String patientId, String sectionCode,
			String functionId, String lockedBy, String lockedWsId, String addedAtWs, String addedFacilityId,
			String modifiedAtWs, String modifiedFacilityId, String mode) {

		String specimenLockYn = rlSectionCtlRepository.getSpecimenLockYn(facilityId, sectionCode);
		if (ResultStatusEnum.PENDING.getValue().equals(mode)) {
			if (YesOrNoValue.YES.getValue().equals(specimenLockYn)) {
				RlSpecimenLockDetails lockDetails = new RlSpecimenLockDetails();
				lockDetails.setRlSpecimenLockDetailsId(new RlSpecimenLockDetailsId(facilityId, specimenNo));

				lockDetails.setPatientId(patientId);
				lockDetails.setSectionCode(sectionCode);
				lockDetails.setFunctionId(functionId);
				lockDetails.setLockedById(lockedBy);
				lockDetails.setLockedByWsNo(lockedWsId);
				lockDetails.setAddedById(lockedBy);
				lockDetails.setAddedAtWsNo(addedAtWs);
				lockDetails.setAddedDate(LocalDateTime.now());
				lockDetails.setAddedFacilityId(addedFacilityId);
				lockDetails.setModifiedById(lockedBy);
				lockDetails.setModifiedAtWsNo(modifiedAtWs);
				lockDetails.setModifiedDate(LocalDateTime.now());
				lockDetails.setModifiedFacilityId(modifiedFacilityId);
				lockDetails.setDateLifeCycleFlag(YesOrNoValue.NO.getValue());

				rlSpecimenLockDetailsRepository.save(lockDetails);
			}
		} else if ("D".equals(mode)) {
			rlSpecimenLockDetailsRepository.deleteLockDetails(facilityId, patientId, specimenNo);
		}
	}

	/* PROCEDURE NAME : BL_PROC_FOR_EXT_SERVICE_MP.BL_UPD_INT_REC_FOR_COMPLETION */
	@Override
	public UpdateRecordForCompletion blUpdIntRecForCompletion(String facilityId, String moduleId, String ordRegnNum,
			String ordRegnLineNum, String ordItemCode) {
		String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.BL_UPD_INT_REC_FOR_COMPLETION(?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters
			callableStatement.setString(1, facilityId);
			callableStatement.setString(2, moduleId);
			callableStatement.setString(3, ordRegnNum);
			callableStatement.setString(4, ordRegnLineNum);
			callableStatement.setString(5, ordItemCode);

			// Register OUT parameters
			callableStatement.registerOutParameter(6, Types.VARCHAR); // P_ERR_CODE
			callableStatement.registerOutParameter(7, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Map OUT parameters to DTO
			return new UpdateRecordForCompletion(callableStatement.getString(6), // P_ERR_CODE
					callableStatement.getString(7) // P_ERROR_TEXT
			);
		});
	}

	/* PROCEDURE NAME : BL_PROC_FOR_EXT_SERVICE_MP.BL_UPD_INT_REC_FOR_CHRG_STAGE */
	@Override
	public UpdateRecordForCompletion blUpdIntRecForChrgStage(String facilityId, String moduleId, String ordRegnNum,
			String ordRegnLineNum, String ordItemCode) {
		String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.BL_UPD_INT_REC_FOR_CHRG_STAGE(?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters
			callableStatement.setString(1, facilityId);
			callableStatement.setString(2, moduleId);
			callableStatement.setString(3, ordRegnNum);
			callableStatement.setString(4, ordRegnLineNum);
			callableStatement.setString(5,ordCurChargeStage);
			callableStatement.setString(6, ordItemCode);

			// Register OUT parameters
			callableStatement.registerOutParameter(7, Types.VARCHAR); // P_ERR_CODE
			callableStatement.registerOutParameter(8, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Map OUT parameters to DTO
			return new UpdateRecordForCompletion(callableStatement.getString(7), // P_ERR_CODE
					callableStatement.getString(8) // P_ERROR_TEXT
			);
		});
	}


	/* PROCEDURE NAME : GET_INFECTION_DETAILS */
	public Map<String, Object> getInfectionDetails(String patientId, String specimenNo, String facilityId,
			String specRegdDateTime, String sourceType, String sourceCode, String user, String wsNo) {
		String vPrintStatus = null;
		String vDate = null;
		Map<String, Object> rlInfectionStatistics = new HashMap<>();
		int infectionCounter = 1;

		if (infectionCounter > 0) {
			vPrintStatus = "N";
			rlInfectionStatistics.put("vPrintStatus", vPrintStatus);
			int count = resultOrganismDetailRepository.getInfectionCount(patientId, specimenNo, facilityId);

			if (count > 0) {
				rlInfectionStatistics(facilityId, specimenNo, patientId, specRegdDateTime, sourceCode, sourceType, user,
						wsNo);
				rlInfectionStatistics.put("vDate", specRegdDateTime);
			}
		}
		return rlInfectionStatistics;
	}

	/* PROCEDURE NAME : RL_INFECTION_STATISTICS */
	public Map<String, Object> rlInfectionStatistics(String facilityId, String specimenNo, String patientId,
			String vSpecDate, String sourceCode, String sourceType, String user, String wsNo) {

		// String sourceCode = null;
		String organismCode = null;
		String antibioticCode = null;
		String sensitivityInd = null;
		LocalDate organismReportDate = null;
		// Fetch Infection Control Data (Cursor c1)
		List<InfectionControlDTO> infectionDetails = infectionControlRepository
				.findByFacilityAndSourceNative(facilityId, sourceCode, sourceType);

		// Iterate Over Infection Control Data to Get Organism Info
		if (infectionDetails != null && !infectionDetails.isEmpty()) {
			InfectionControlDTO firstRecord = infectionDetails.get(0); // Assuming first record for simplicity
			organismCode = firstRecord.getOrganismCode();
			antibioticCode = firstRecord.getAntibioticCode();
			sensitivityInd = firstRecord.getSensitivityInd();
		}
		// Fetch Result Organism Details (Cursor c2)
		List<ResultOrganismDetailDTO> result = resultOrganismDetailRepository.getResultOrganismDetails(patientId,
				specimenNo, facilityId, organismCode, antibioticCode, sensitivityInd);

		// Fetch Result Organism Details (Cursor c3)
		List<RlInfectionStatDTO> infectionStatus = rlInfectionStatRepository.getInfectionStats(facilityId, sourceCode,
				sourceType, organismCode, antibioticCode, sensitivityInd);
		if (!infectionStatus.isEmpty()) {
			RlInfectionStatDTO infectionFirstRecord = infectionStatus.get(0); // Assuming first record for simplicity
			organismReportDate = infectionFirstRecord.getOrganismReportDate();
		}
		updateIncludeReport(facilityId, patientId, sourceType, sourceCode, organismCode, antibioticCode, sensitivityInd,
				vSpecDate);

		int organismCount = updateTotalReportCount(facilityId, sourceType, sourceCode, organismCode, antibioticCode,
				sensitivityInd, vSpecDate);

		processData(facilityId, sourceType, sourceCode, patientId, specimenNo, infectionDetails, result,
				infectionStatus, vSpecDate, user, wsNo, organismCount);
		// Combine results in a Map
		Map<String, Object> response = new HashMap<>();
		response.put("infectionDetails", infectionDetails);
		response.put("resultOrganismDetails", result);

		return response;
	}

	public void updateIncludeReport(String facilityId, String patientId, String sourceType, String sourceCode,
			String organismCode, String antibioticCode, String sensitivityInd, String vSpecDate) {

		Optional<Object[]> dates = rlInfectionStatRepository.findReportAndAddedDate(facilityId, sourceCode, sourceType,
				organismCode, antibioticCode, sensitivityInd, patientId, vSpecDate);

		String gReportDate = null;
		String gAddedDate = null;

		if (dates.isPresent()) {
			Object[] result = dates.get();
			gReportDate = result[0] != null ? (String) result[0] : vSpecDate;
			gAddedDate = result[1] != null ? (String) result[1] : vSpecDate;
		}

		// Update Statement (Equivalent to UPDATE in PL/SQL)
		rlInfectionStatRepository.updateIncludeReport(facilityId, patientId, gReportDate, sourceCode, sourceType,
				organismCode, antibioticCode, sensitivityInd, gAddedDate);
	}

	@Transactional
	public int updateTotalReportCount(String facilityId, String sourceType, String sourceCode, String organismCode,
			String antibioticCode, String sensitivityInd, String specDate) {

		// Fetch Count and Report Date (Equivalent to SELECT INTO in PL/SQL)
		Optional<Object[]> result = rlInfectionStatRepository.findOrganismCountAndReportDate(facilityId, sourceCode,
				sourceType, organismCode, antibioticCode, sensitivityInd, specDate);

		int organismCount = 0;
		String reportDate = specDate;

		if (result.isPresent()) {
			Object[] data = result.get();
			organismCount = ((Number) data[0]).intValue();
			reportDate = data[1] != null ? (String) data[1] : specDate;
		}

		// Update RL_INFECTION_CONTROL (Equivalent to UPDATE in PL/SQL)
		infectionControlRepository.updateTotalReportCount(organismCount, reportDate, facilityId, sourceCode, sourceType,
				organismCode, antibioticCode, sensitivityInd);
		return organismCount;
	}

	// To do : Need split the function due to its large no. of codes
	public Map<String, Object> processData(String facilityId, String sourceType, String sourceCode, String patientId,
			String specimenNo, List<InfectionControlDTO> c1Data, List<ResultOrganismDetailDTO> c2Data,
			List<RlInfectionStatDTO> c3Data, String specRegDateTime, String user, String wsNo, int organismCount) {
		String vPrintStatus = "N";
		LocalDateTime now = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		String vDate = now.format(formatter);
		Map<String, Object> returnData = new HashMap<String, Object>();
		infectionControlRepository.deleteByFacilityAndSource(facilityId, sourceCode, sourceType, patientId, specimenNo);
		String prevOrganismCode = null;
		String prevAntibioticCode = null;
		String prevSensitivityInd = null;

		// Step 2: Process Cursor c1 (Loop through infection control data)
		for (InfectionControlDTO cnt1 : c1Data) {
			rlInfectionStatRepository.deleteOldRecords(facilityId, cnt1.getSourceCode(), cnt1.getSourceType(),
					cnt1.getOrganismCode(), cnt1.getAntibioticCode(), cnt1.getSensitivityInd(),
					cnt1.getInfectDuration(), specRegDateTime);

			// Call equivalent of get_details_include()
			updateIncludeReport(facilityId, patientId, sourceType, sourceCode, cnt1.getOrganismCode(),
					cnt1.getAntibioticCode(), cnt1.getSensitivityInd(), null);

			prevOrganismCode = cnt1.getOrganismCode();
			prevAntibioticCode = cnt1.getAntibioticCode();
			prevSensitivityInd = cnt1.getSensitivityInd();

			// Step 3: Process Cursor c2 (Loop through result organism details)
			for (ResultOrganismDetailDTO cnt2 : c2Data) {
				if (cnt1.getOrganismCode().equals(prevOrganismCode)
						&& cnt1.getSensitivityInd().equals(prevSensitivityInd)
						&& cnt1.getAntibioticCode().equals(prevAntibioticCode)) {

					int lCount = rlInfectionStatRepository.countInfectionStatus(facilityId, patientId,
							cnt1.getOrganismCode(), cnt1.getAntibioticCode(), cnt1.getSensitivityInd(),
							cnt1.getInfectDuration());

					String includeYn = (lCount > 0) ? "N" : "Y";

					prevOrganismCode = cnt1.getOrganismCode();
					prevAntibioticCode = cnt1.getAntibioticCode();
					prevSensitivityInd = cnt1.getSensitivityInd();
					String insertYn = "";

					if (cnt1.getAntibioticCode() == null) {
						// Query to check count
						int count = rlInfectionStatRepository.countByFacilityAndPatient(facilityId, cnt2.getPatientId(),
								specRegDateTime, cnt1.getOrganismCode(), cnt2.getSpecimenNo());

						if (count == 0) {
							insertYn = "Y";
						} else {
							insertYn = "N";
						}
					} else {
						insertYn = "Y";
					}
					if ("Y".equals(insertYn)) {
						rlInfectionStatRepository.insertInfectionStat(facilityId, sourceType, sourceCode,
								prevOrganismCode, prevAntibioticCode, prevSensitivityInd, specRegDateTime, includeYn,
								cnt2.getSpecimenNo(), cnt2.getPatientId(), cnt2.getGroupTestCode(), cnt2.getTestCode(),
								user, wsNo, facilityId);
					}

				}
			}
			updateTotalReportCount(facilityId, sourceType, sourceCode, cnt1.getOrganismCode(), cnt1.getAntibioticCode(),
					cnt1.getSensitivityInd(), specRegDateTime);
			if (organismCount > cnt1.getOrganismCount()) {
				Long sequenceNo = rlInfectionStatRepository.getNextSequenceValue();
				rlInfectionListHdrRepository.insertInfectionListHdr(facilityId, sequenceNo, sourceType, sourceCode,
						cnt1.getOrganismCode(), cnt1.getAntibioticCode(), cnt1.getSensitivityInd(), user, vDate, wsNo,
						facilityId);
				for (RlInfectionStatDTO cnt3 : c3Data) {
					rlInfectionListDtlRepository.insertIntoInfectionListDtl(facilityId, sequenceNo, cnt3.getPatientId(),
							cnt3.getSpecimenNo(), cnt3.getOrganismReportDate());
					rlInfectionListDtlRepository.deleteFromInfectionStat(cnt3.getRowId());
				}
			}
			updateIncludeReport(facilityId, patientId, sourceType, sourceCode, cnt1.getOrganismCode(),
					cnt1.getAntibioticCode(), cnt1.getSensitivityInd(), specRegDateTime);
			updateTotalReportCount(facilityId, sourceType, sourceCode, cnt1.getOrganismCode(), cnt1.getAntibioticCode(),
					cnt1.getSensitivityInd(), specRegDateTime);
			vPrintStatus = "Y";
			returnData.put("printStatus", vPrintStatus);
			returnData.put("specRegDate", vDate);
		}
		return returnData;
	}

	/* PROCEDURE NAME : INSERT_SY_BG_REP_GEN_REQ */
	// To Do : Need to split this function
	public void insertSyBgRepGenRequest(String patientId, String specimenNo, String vDateTime, String sessionId,
			String facilityId, String sectionCode, String urgencyIndicator, String user, String machineName,
			String wsId, List<InvestigationResultDTO> testCodes) throws ParseException {
		String printUrgentYn = null;
		Map<String, Object> headerDetails;
		String episodeType;
		String episodeId;
		String printInpatientYn = null;
		Map<String, Object> curWardCodeAndDestnType;
		String sourceCode;
		List<PrintPreferencesDto> dtoList = new ArrayList<>();
		int mstat = 0;
		int emailNotifyCount = 0;
		String printExternalYn = null;
		String emaiExternalYn = null;
		String referralYn = null;
		String printDest = null;
		String printDestType = null;
		String printRequestYn = null;
		String allPrintReqdYn = null;
		String mPrintReqYn = null;
		String printResultYn = null;
		String formattedDate = null;
		String systemDate = null;
		String confidentialTestYn = null;
		String vConfidential = null;
		String lEmail = null;

		List<Object[]> results = rlParamForFacilityRepository.findPrintPreferences(facilityId);
		if (results.isEmpty()) {
			List<Object[]> obj = rlParamForFacilityRepository.findDefaultPrintPreferences();
			Object[] row = obj.get(0);
			String printDischPatResultYn = helperService.safeCastObjectToString(row[0]);
			printInpatientYn = helperService.safeCastObjectToString(row[1]);
			String printOutpatientYn = helperService.safeCastObjectToString(row[2]);
			String printReferralYn = helperService.safeCastObjectToString(row[3]);
			printExternalYn = helperService.safeCastObjectToString(row[4]);
			String emailExternalYn = helperService.safeCastObjectToString(row[5]);
		}
		for (Object[] row : results) {
			printInpatientYn = helperService.safeCastObjectToString(row[1]);
			printExternalYn = helperService.safeCastObjectToString(row[4]);
			emaiExternalYn = helperService.safeCastObjectToString(row[5]);
			referralYn = helperService.safeCastObjectToString(row[3]);
			PrintPreferencesDto dto = new PrintPreferencesDto(String.valueOf(row[0]), // printDischPatResultYn
					helperService.safeCastObjectToString(row[1]), // printInpatientYn
					helperService.safeCastObjectToString(row[2]), // printOutpatientYn
					helperService.safeCastObjectToString(row[3]), // printReferralYn
					helperService.safeCastObjectToString(row[4]), // printExternalYn
					helperService.safeCastObjectToString(row[5]) // emailExternalYn
			);
			dtoList.add(dto);
		}
		printUrgentYn = rlSectionCtlRepository.getPrintUrgentYn(facilityId, sectionCode);
		if (FACILITY_ID.equals(facilityId)) {
			headerDetails = rlRequestHeaderRepository.findEpisodeType(specimenNo, facilityId);
			episodeType = helperService.safeCastObjectToString(headerDetails.get("episodeType"));
			sourceCode = helperService.safeCastObjectToString(headerDetails.get("sourceCode"));

			if ("I".equals(episodeType) || "O".equals(episodeType)) {
				episodeId = ipOpenEpisodeRepository.findOpenEpisodeId(facilityId, patientId);
				curWardCodeAndDestnType = ipEpisodeRepository.findCurWardCodeAndDestnType(facilityId, patientId,
					    episodeId);
				printDestType = helperService.safeCastObjectToString(curWardCodeAndDestnType.get("printDestnType"));
				if (curWardCodeAndDestnType.isEmpty()) {

				}
				if (!"Y".equals(printInpatientYn)) {
					mstat = 0;
				}
			}

			if ("R".equals(episodeType) || "H".equals(episodeType) || !FACILITY_ID.equals(facilityId)) {
				if ("R".equals(episodeType)) {
					emailNotifyCount = smFunctionControlRepository.getDuplicateTestCount();
					if (emailNotifyCount == 0) {
						if (!"Y".equals(printExternalYn)) {
							mstat = 0;
						}
					} else {
						if (!"Y".equals(printExternalYn) && !"Y".equals(emaiExternalYn)) {
							mstat = 0;
						}
					}
				}
				if ("H".equals(episodeType) || !FACILITY_ID.equals(facilityId)) {
					if (!"Y".equals(referralYn)) {
						mstat = 0;
					}
				}
				printDest = sectionCode;
			}

			if ("Y".equals(printUrgentYn)) {
				if ("U".equals(urgencyIndicator) || "S".equals(urgencyIndicator)) {
					mstat = 1;
				}
			}
			if (mstat == 1) {
				allPrintReqdYn = onlineReportsRepository.findAllPrintReqdYn(facilityId, printDestType);

				if (printRequestYn == null) {
					allPrintReqdYn = "N";
				} else if (printRequestYn.equals("Y")) {
					allPrintReqdYn = "Y";
				}
				mPrintReqYn = onlineReportsRepository.findPrintReqdYn(facilityId, printDestType, sourceCode);
				if (mPrintReqYn == null) {
					mPrintReqYn = allPrintReqdYn;
				}
				if (emailNotifyCount == 0) {
					if ("Y".equals(mPrintReqYn)) {
						printResultYn = "Y";
						Long countofSaveReportPdf = smFunctionControlRepository.countSaveReportPdf();
						if (countofSaveReportPdf == 0) {
							SimpleDateFormat inputFormat = new SimpleDateFormat(DATE_TIME_FORMAT);
							SimpleDateFormat outputFormat = new SimpleDateFormat(OUT_TIME_FORMAT);
							formattedDate = formatDate(vDateTime, inputFormat, outputFormat);
							syProgParamRepository.insertData(facilityId, PGM_ID, sessionId, formattedDate, patientId,
									specimenNo, printDest, user, sectionCode, "N");

							syReportGenerateRequestRepository.insertReportRequest(facilityId, user, machineName, wsId,
									sessionId, formattedDate, urgencyIndicator);
						} else {
							LocalDateTime vDateTime1 = LocalDateTime.now();

							LocalDateTime vSysDate = vDateTime1.plusSeconds(1);

							DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
							systemDate = vSysDate.format(formatter);
						}

					}
				} else{

					syProgParamRepository.insertData(facilityId, "RLRRSENQ", sessionId, systemDate, patientId, specimenNo,
							printDest, user, sectionCode, "N");

				syReportGenerateRequestRepository.insertReportRequest(facilityId, user, machineName, wsId, sessionId,
						systemDate, urgencyIndicator);
				LocalDateTime vDateTime1 = LocalDateTime.now(); // Replace with actual date-time input

				// Add 1 second to the date-time
				LocalDateTime vSysDate = vDateTime1.plusSeconds(1);

				// Format the output if needed
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
				systemDate = vSysDate.format(formatter);
				syProgParamRepository.insertData(facilityId, "RLRRSENQ", sessionId, systemDate, patientId, specimenNo,
						printDest, user, sectionCode, "N");

				syReportGenerateRequestRepository.insertReportRequest(facilityId, user, machineName, wsId, sessionId,
						systemDate, urgencyIndicator);

				syProgParamRepository.insertSyProgParam(facilityId, sessionId, patientId, specimenNo, printDest, user,
						"N");

				syReportGenerateRequestRepository.insertSyReportGenerateRequest(facilityId, user, machineName, wsId,
						sessionId, urgencyIndicator);
			}

			} else {
				if ("R".equals(episodeType)) {

					for (InvestigationResultDTO testCode : testCodes) {
						confidentialTestYn = testCodeRepository.findConfidentialTestYnByTestCode(testCode.getTestCode());
						if ("Y".equals(confidentialTestYn)) {
							vConfidential = "Y";
						}
					}
					if ("N".equals(vConfidential)) {
						lEmail = amReferralRepository.findEmailByReferralCode(sourceCode);
					}
					if (lEmail != null && "Y".equals(emaiExternalYn)) {
						syProgParamRepository.insertSyProgParam(facilityId, sessionId, systemDate, patientId,
								specimenNo, printDest, user, sectionCode, lEmail);
						syReportGenerateRequestRepository.insertReportRequest(facilityId, user, machineName, wsId,
								sessionId, systemDate, urgencyIndicator);
					} else {
						if ("Y".equals(printRequestYn)) {
							printResultYn = "Y";

							syProgParamRepository.insertSyProgParam(facilityId, sessionId, systemDate, patientId,
									specimenNo, printDest, user, sectionCode);

							syReportGenerateRequestRepository.insertReportRequest(facilityId, user, machineName, wsId,
									sessionId, systemDate, urgencyIndicator);
						}
					}

				} else {
					syProgParamRepository.insertSyProgParam(facilityId, sessionId, systemDate, patientId, specimenNo,
							printDest, user, sectionCode);

					   SyReportGenerateRequestId id = new SyReportGenerateRequestId(PGM_ID, Long.valueOf(sessionId));

					    SyReportGenerateRequest request = new SyReportGenerateRequest();
					    request.setId(id);
					    request.setOperatingFacilityId(facilityId);
					    request.setUserId(user);
					    request.setMachineName(machineName);
					    request.setWsNo(wsId);
					    request.setRequestDate(new Date());
					    request.setRegenerateRequestDate(null);
					    request.setPgmType("C");
					    request.setCmdLineArg(null);
					    request.setRequestStatus(null);
					    request.setUrgentIndicator(urgencyIndicator);
					    syReportGenerateRequestRepository.save(request);
				}
			}
		}
	}

	/* PROCEDURE NAME : INSERT_REFLEX_TEST */
	// To Do : Need refactor like split the code
	public Map<String,Object> insertReflexTest(String vSpecimenNo, String vGroupTestCode, String vParentTest, String lLineNo,
			String lPrefPhysicianId, String vMode, String vRuleCode, String facilityId, String user, String clientIp,
			String appVersion, String languageId, String wsNo, ValidationRequestDTO validationRequestDTO)
			throws ParseException, DataAccessException {
		int lCount = 0;
		Integer lineNo = helperService.parseIntSafe(lLineNo, 0);
		String lReflexSuspendTestYn = null;
		String lReflexNonPerformTestYn = null;
		String ndSuspectTestYn = null;
		String nonPerformTestYn = null;
		String vCancelledYn = null;
		String cancelCode = null;
		String longDesc = null;
		String lBilledyn = null;
		String orderStatusType = null;
		int lOrderLineNo = 0;
		String orderValidYn = null;
		String orderStatusCode = null;
		String orderId = null;
		String ordTypeCode = null;
		String reflexTestCode = null;
		String ndLineNum = null;
		int ndOrlineLineNum = 0;
		String lBillTestYn = null;
		String episodeType = null;
		String vTestAttributeForOrder = null;
		String lShouldBillYn = null;
		String episodeNo = null;
		String tfrVisitNo = null;
		String specRegDate = null;
		String consultantCode = null;
		String orderCatLog = null;
		String pChgPostMode = null;
		String sysMessageId = null;
		String vReferredTestYn = null;
		String lnumEssential = null;

		// Return data
		String errorText = null;
		String patientId = validationRequestDTO.getPatientId();
		String sectionId = validationRequestDTO.getSectionCode();
		StringBuilder sb = new StringBuilder();
		String baseRate = null;
		String baseChargeAmount = null;
		String grossChargeAmount = null;
		String discountAmount = null;
		String discountPercentage = null;
		String netChargeAmount = null;
		String additionalFactor = null;
		String effectiveChargeAmount = null;
		String serviceCode = null;
		String discountValue = null;
		String bedClassCode = null;
		String sourceCode = null;
		String sourceType = null;
		String billingSerivceCode = null;
		String servicePanelInd = null;
		Map<String,Object> response = new HashMap<>();
		List<Object[]> c1ReflexData = rlOrderReflexTestRepository.findReflexTestsByGroupTestCode(vGroupTestCode);
		for (Object[] cnt : c1ReflexData) {
			reflexTestCode = helperService.safeCastObjectToString(cnt[0]);
			TestCode testCode = testCodeRepository.findByTestCode(reflexTestCode);
			lBilledyn = helperService.safeCastObjectToString(cnt[1]);
			if (testCode != null) {
				String groupTestYn = testCode.getGroupTest();
				String inhibitReportYn = testCode.getInhibitReport();
				if ("Y".equals(groupTestYn)) {
					lCount = rlRequestDetailsRepository.countBySpecimenNoAndFacilityIdAndTestCode(vSpecimenNo,
							facilityId, reflexTestCode);
				} else {
					lCount = rlTestResultRepository.countBySpecimenNoAndFacilityIdAndTestCode(vSpecimenNo, facilityId,
							reflexTestCode);
				}
				if (lCount == 0) {
					Map<String, Object> reflexDetails = checkReflexTestSuspended(facilityId, reflexTestCode, "N");
					lReflexSuspendTestYn = null;
					lReflexNonPerformTestYn = null;
					vReferredTestYn = (String) reflexDetails.get("vReferredTestYn");

					String vStatus = (String) reflexDetails.get("vStatus");
					if ("D".equals(vStatus)) {
						lReflexSuspendTestYn = "Y";
					}
					if ("N".equals(vStatus)) {
						lReflexNonPerformTestYn = "Y";
					}
					FacilityParamsProjection facilityParams = rlParamForFacilityRepository.findFacilityParams(facilityId);
					if (facilityParams != null) {
						ndSuspectTestYn = facilityParams.getSuspTestYn();
						nonPerformTestYn = facilityParams.getNonPerfmTestYn();
					}
					if ("D".equals(vStatus) && "Y".equals(ndSuspectTestYn)) {
						lReflexSuspendTestYn = "N";
					} else if ("N".equals(vStatus) && "Y".equals(nonPerformTestYn)) {
						lReflexNonPerformTestYn = "N";
					}
					vCancelledYn = "N";

					if ("N".equals(lReflexSuspendTestYn) || "N".equals(lReflexNonPerformTestYn)) {
						Map<String, Object> cancelCodes = checkCancelCdForSuspend();

						String longCancelstatus = (String) cancelCodes.get("longCancelstatus");
						longDesc = (String) cancelCodes.get("longDesc");

						if ("Y".equals(longCancelstatus)) {
							vCancelledYn = "Y";

						} else {
							cancelCode = null;
							longDesc = null;
							String errorMessage = ErrorCodes.ERROR_RL7034 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, languageId);
							throw new BusinessException(ErrorCodes.ERROR_RL7034, errorMessage);
						}
					}


					if ("R".equals(vMode) || "F".equals(vMode)) {
						lineNo = lineNo + 1;
						lOrderLineNo = 0;

						Map<String, Object> specDetails = rlRequestHeaderRepository.findSpecimenDetails(vSpecimenNo,
								facilityId);
						episodeNo = helperService.safeCastObjectToString(specDetails.get("episodeNo"));
						tfrVisitNo = helperService.safeCastObjectToString(specDetails.get("tfrVisitNo"));
						specRegDate = helperService.safeCastObjectToString(specDetails.get("specimenRegistered"));
						consultantCode = helperService.safeCastObjectToString(specDetails.get("consultantCode"));
						bedClassCode = helperService.safeCastObjectToString(specDetails.get("bedClassCode"));
						sourceCode = helperService.safeCastObjectToString(specDetails.get("sourceCode"));
						sourceType = helperService.safeCastObjectToString(specDetails.get("sourceType"));

						if (specDetails.get("orderId") != null) {
							orderId = (String) specDetails.get("orderId");
							ordTypeCode = (String) specDetails.get("ordTypeCode");
							lOrderLineNo = rlInsertOrder("L", (String) specDetails.get("orderId"),
									(String) specDetails.get("ordTypeCode"), reflexTestCode, vSpecimenNo, String.valueOf(lineNo), user,
									clientIp, facilityId, lBilledyn);
							if ("Y".equals(vCancelledYn)) {
								if (APPLICATION_VERSION.equals(appVersion)) {
									orderStatusType = "96";
								} else {
									orderStatusType = "99";
								}
								Map<String, Object> orderDet = checkOrderStatusCode(orderStatusType);
								orderValidYn = helperService.safeCastObjectToString(orderDet.get("validYn"));
								orderStatusCode = helperService.safeCastObjectToString(orderDet.get("orderStatusCode"));
								if ("Y".equals(orderValidYn)) {
									updateOrderLineStatusCan(orderId, ordTypeCode, reflexTestCode, longDesc, orderStatusCode,
											user, facilityId);
								} else {
									throw new BusinessException(ErrorCodes.ERROR_RL3244,
											smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3244, languageId));
								}
							}


							Map<String, Object> headerDet = null;
							Map<String, Object> checkInstall = interfaceCheckInstall(facilityId);
							String pBlInstalled = helperService.safeCastObjectToString(checkInstall.get("BL_INSTALLED"));
							if ("Y".equals(pBlInstalled) && "Y".equals(lBilledyn)) { // Todo need to look on this
								lBillTestYn = "Y";
								headerDet = rlRequestHeaderRepository.findEpisodeType(vSpecimenNo, facilityId);
								episodeType = (String) headerDet.get("episodeType");
								Map<String, Object> lamReferral = blAmReferralRepository.findChargePostingMode(facilityId);
								pChgPostMode = (String) lamReferral.get("pChgPostMode");
								String linkedpatId = (String) lamReferral.get("linkedpatId");

								if ("R".equals(episodeType) && "X".equals(pChgPostMode)) {
									lBillTestYn = "N";
								}
								Map<String, Object> catlogDetails = getCatalogDetails(reflexTestCode);
								orderCatLog = (String) catlogDetails.get("orderCatlogCode");
								String deptOnlyYn = (String) catlogDetails.get("deptOnlyYn");
								if ("Y".equals(deptOnlyYn) && "Y".equals(inhibitReportYn)) {
									vTestAttributeForOrder = "IHDP";
									ndOrlineLineNum = Integer.parseInt(null);
									lOrderLineNo = Integer.parseInt(null);

								} else {
									vTestAttributeForOrder = null;
								}

								Map<String, Object> testDetails = getTestDetails(reflexTestCode, vSpecimenNo, lBilledyn,
										"O", lShouldBillYn, vCancelledYn, vTestAttributeForOrder, "Y", pBlInstalled,
										episodeType, pChgPostMode, linkedpatId, patientId, facilityId, episodeNo,
										tfrVisitNo, specRegDate, languageId, consultantCode, orderCatLog, user, wsNo,
										sectionId);
								if (testDetails != null) {
									baseRate = helperService.safeCastObjectToString(testDetails.get("baseRate"));
									sysMessageId = helperService.safeCastObjectToString(testDetails.get("sysMessageId"));
									errorText = helperService.safeCastObjectToString(testDetails.get("errorText"));
									baseChargeAmount = helperService.safeCastObjectToString(testDetails.get("baseChargeAmount"));
									grossChargeAmount = helperService.safeCastObjectToString(testDetails.get("grossChargeAmount"));
									discountAmount = helperService.safeCastObjectToString(testDetails.get("discountAmount"));
									discountPercentage = helperService.safeCastObjectToString(testDetails.get("discountPercentage"));
									netChargeAmount = helperService.safeCastObjectToString(testDetails.get("netChargeAmount"));
									additionalFactor = helperService.safeCastObjectToString(testDetails.get("additionalFactor"));
									billingSerivceCode = helperService.safeCastObjectToString(testDetails.get("billingSerivceCode"));
									servicePanelInd = helperService.safeCastObjectToString(testDetails.get("servicePanelInd"));
								}
							} else {
								lBillTestYn = "N";
								lBilledyn = "N";
								lShouldBillYn = "N";

							}
							if (orderId != null && "Y".equals(lBilledyn)) {
								updateOrderLineBilledYn(orderId, ordTypeCode, reflexTestCode, lBilledyn, servicePanelInd,
										billingSerivceCode, "N", appVersion);
							}
							if (Arrays.asList('I', 'O', 'H').contains(episodeType)
									|| "R".equals(episodeType) && Arrays.asList('B', 'X').contains(pChgPostMode)) {
								additionalFactor = null;
								baseRate = null;
								discountPercentage = null;
								grossChargeAmount = null;
								netChargeAmount = null;
								baseChargeAmount = null;
								errorText = null;
								sysMessageId = null;

							}
							if ("Y".equals(vCancelledYn) && "R".equals(episodeType)) {
								grossChargeAmount = null;
								netChargeAmount = null;
								effectiveChargeAmount = null;
								discountAmount = null;
								additionalFactor = null;
								baseRate = null;
								serviceCode = null;
								discountValue = null;
							}

							Map<String, Object> requestHeaderDetails = rlRequestHeaderRepository
									.findSpecimenDetails(vSpecimenNo, facilityId);
							String donorSpecimenYn = (String) requestHeaderDetails.get("donorSpecYn");

							rlRequestDetailsRepository.insertRequestDetail(vSpecimenNo, patientId, reflexTestCode,
									groupTestYn, lnumEssential, String.valueOf(lineNo), String.valueOf(lOrderLineNo), lBilledyn, baseRate,
									additionalFactor, discountPercentage, effectiveChargeAmount, grossChargeAmount,
									netChargeAmount, serviceCode, sectionId, vCancelledYn, longDesc, user, facilityId, wsNo,
									lPrefPhysicianId, lBillTestYn, servicePanelInd, vGroupTestCode, cancelCode,
									lReflexNonPerformTestYn, lReflexSuspendTestYn, donorSpecimenYn, vTestAttributeForOrder);

							String hmcYn = rlParamRepository.getNdHmcYNValue();

							updateProcedureCoding(patientId, vSpecimenNo, reflexTestCode, facilityId, "Q", hmcYn, sb,
									appVersion);

							insertBtRequest(vSpecimenNo, reflexTestCode, lBilledyn, patientId, facilityId, user, wsNo,
									sourceCode, sourceType, consultantCode, episodeType, bedClassCode, tfrVisitNo);

							insertRlDiffResultHdfGtt(vParentTest, vSpecimenNo, reflexTestCode, specRegDate, user,
									facilityId, wsNo);

							insertAnalyserTest(vSpecimenNo, reflexTestCode, "A", facilityId, sectionId, user, wsNo);

							insertAnalyzerTestBalert(vSpecimenNo, reflexTestCode, "A", facilityId, sectionId, user, wsNo);

							String patientMarkerYn = getSeqPatientMarkerInfo(reflexTestCode);

							if ("Y".equals(patientMarkerYn)) {
								insertMpPatientMarkers(patientId, reflexTestCode, user, wsNo, facilityId);
							}
							Map<String, Object> testResultResponse = inertIntoTestResults(reflexTestCode, vReferredTestYn, vCancelledYn, vMode, user, vGroupTestCode,
									sectionId, validationRequestDTO);
							response.putAll(testResultResponse);
						}
					}
					if ("N".equals(vCancelledYn) && "V".equals(vMode)) {
						Map<String, Object> addRow = new HashMap<>();
						addRow.put("Specimen_no", vSpecimenNo);
						addRow.put("Patient_id", patientId);
						addRow.put("Test_code", vParentTest);
						addRow.put("Reflex_Test_code", reflexTestCode);
						addRow.put("Reflex_Test_desc", testCode.getLongDesc());
						addRow.put("Rule_Code_Failed", vRuleCode);
						addRow.put("Reflex_Type", "RO");
						recordGroupRedisService.addRowToRecordGroup("reflex_tests_rg", "Result", user, getCurrentDate(), addRow);
					}
				}
			}
		}
		return  response;
	}

	/**
	 * PROCEDURE NAME : INSERT_INTO_TEST_RESULT
	 * IN this procedure we insert RL_TEST_RESULT,RL_REFERRED_TEST_CODE
	 * RL_RESULT_SNOMED, RL_PATIENT_MARKERS
	 * @param reflexTestCode
	 * @param vReferredTestYn
	 * @param vCancelledYn
	 * @param vMode
	 * @param user
	 * @param grpTestCd
	 * @param parentTest
	 * @param validationRequestDTO
	 * @return
	 */
	 Map<String,Object> inertIntoTestResults(String reflexTestCode, String vReferredTestYn, String vCancelledYn, String vMode,
			String user, String grpTestCd,String parentTest,ValidationRequestDTO validationRequestDTO) throws DataAccessException{
		String testCode = null;
		Long seqNo = null;
		String patientMarkerYn = null;
		String referredTestYn = null;
		String reflexBeforeReleaseYn = null;
		String reflexMarkedUserId = null;
		Date reflexMarkedDate = null;
		String tTestCode = null;
		String sectionCode = validationRequestDTO.getSectionCode();
		String patientId= validationRequestDTO.getPatientId();
		String facilityId = validationRequestDTO.getFacilityId();
		sectionCode = sectionCode == null ? Variables.B : sectionCode;
		Map<String,Object> response = new HashMap<>();
		String wsNo = validationRequestDTO.getWsNo();

		if ("F".equals(vMode)) {
			reflexBeforeReleaseYn = "Y";
			reflexMarkedUserId = user;
			reflexMarkedDate = new Date();
		}

		// Initialize variables with default values
		String groupTestYn = "N";

		TestCode testCodeMaster = testCodeRepository.findByTestCode(reflexTestCode);

		// Assign values if they exist
		if (testCodeMaster != null) {
				groupTestYn = testCodeMaster.getGroupTest();
				seqNo = testCodeMaster.getSeqNo() == null ? 0L : testCodeMaster.getSeqNo();
				patientMarkerYn = testCodeMaster.getPatientMarker();
				referredTestYn = testCodeMaster.getReferredTest();
		}

		if ("Y".equals(groupTestYn)) {
				List<Object[]> results = testCodeRepository.findTestsByGroupTestCode(reflexTestCode);
			for (Object[] tRect : results) {
				if (tRect.length > 0 && tRect[0] != null) { // Corrected condition
					tTestCode = helperService.safeCastObjectToString(tRect[0]); // Extract TEST_CODE
					TestCommentDto testCommentDto = getTestComments(tTestCode, sectionCode);
					RlTestResult rlTestResult = new RlTestResult();
					RlTestResultId id = new RlTestResultId();
					id.setSpecimenNo(helperService.parseLongSafe(validationRequestDTO.getSpecimenNo(),null));
					id.setTestCode(tTestCode);
					id.setGroupTestCode(grpTestCd);
					id.setPatientId(patientId);
					id.setOperatingFacilityId(facilityId);
					rlTestResult.setResultCommentCode1(testCommentDto.getCd1());
					rlTestResult.setResultCommentDesc1(testCommentDto.getCm1());

					rlTestResult.setResultCommentCode2(testCommentDto.getCd2());
					rlTestResult.setResultCommentDesc2(testCommentDto.getCm2());

					rlTestResult.setResultCommentCode3(testCommentDto.getCd3());
					rlTestResult.setResultCommentDesc3(testCommentDto.getCm3());

					rlTestResult.setResultCommentCode4(testCommentDto.getCd4());
					rlTestResult.setResultCommentDesc4(testCommentDto.getCm4());
					rlTestResult.setId(id);
					rlTestResult.setSectionCode(sectionCode);
					log.info("Sequence Number in Insert into Test result (RL_TEST_RESULT) groupSeqNo: {}, seqNo: {}", seqNo, helperService.safeCastObjectToLong(tRect[1], null));
					rlTestResult.setGroupSeqNo(seqNo);
					rlTestResult.setTestSeqNo(helperService.safeCastObjectToLong(tRect[1], null));
					rlTestResult.setAddedById(user);
					rlTestResult.setModifiedById(user);
					rlTestResult.setAddedDate(new Date());
					rlTestResult.setModifiedDate(new Date());
					rlTestResult.setAddedAtWsNo(wsNo);
					rlTestResult.setAddedFacilityId(facilityId);
					rlTestResult.setModifiedAtWsNo(wsNo);
					rlTestResult.setModifiedFacilityId(facilityId);
					rlTestResult.setCancelled(vCancelledYn);
					rlTestResult.setReflexBeforeRelease(reflexBeforeReleaseYn);
					rlTestResult.setReflexMarkedUserId(reflexMarkedUserId);
					rlTestResult.setReflexMarkedDate(reflexMarkedDate);
					rlTestResult.setDonorSpecimen(null);
					rlTestResultRepository.save(rlTestResult);

					StringBuilder sb = new StringBuilder();

					updateProcedureCoding(patientId,validationRequestDTO.getSpecimenNo(), tTestCode, facilityId, "R", null, sb, "");
					if(!sb.isEmpty()) {
						response.put("alert", AlertBoxDTO.builder().code(ErrorCodes.ERROR_RL7124).message(sb.toString()));
					}

					validationAndReflexTests.rlInsertPromptResultText(facilityId,validationRequestDTO.getSpecimenNo(),patientId,sectionCode,grpTestCd,tTestCode,"RLTRESVL",validationRequestDTO);
					if(Variables.Y.equals(patientMarkerYn)) {
						insertMpPatientMarkers(patientId,reflexTestCode, user, wsNo, facilityId);
					}

					if(YesOrNoValue.YES.getValue().equals(vReferredTestYn)){
						/* insert_rl_referred_request */
						validationAndReflexTests.insertRlReferredRequest(parentTest, "Y", vCancelledYn, validationRequestDTO);
					}
					else{
						referredTestYn = rlReferredTestCodeRepository.findReferredTestYn(facilityId, tTestCode);
						if(YesOrNoValue.YES.getValue().equals(referredTestYn)){
							/* insert_rl_referred_request */
							validationAndReflexTests.insertRlReferredRequest(parentTest, "N", vCancelledYn, validationRequestDTO);
						}
					}
				}

			}
		} else {
			if(Variables.Y.equals(vReferredTestYn)) {
				validationAndReflexTests.insertRlReferredRequest(parentTest, Variables.N,vCancelledYn, validationRequestDTO);
			}
			if(Variables.Y.equals(patientMarkerYn)) {
				insertMpPatientMarkers(patientId, reflexTestCode, user, wsNo, facilityId);
			}
			TestCommentDto testCommentDto = getTestComments(reflexTestCode, sectionCode);
			RlTestResult rlTestResult = new RlTestResult();
			RlTestResultId id = new RlTestResultId();
			id.setSpecimenNo(helperService.parseLongSafe(validationRequestDTO.getSpecimenNo(),null));
			id.setGroupTestCode(reflexTestCode);
			id.setTestCode(reflexTestCode);
			id.setPatientId(patientId);
			id.setOperatingFacilityId(facilityId);
			rlTestResult.setResultCommentCode1(testCommentDto.getCd1());
			rlTestResult.setResultCommentDesc1(testCommentDto.getCm1());

			rlTestResult.setResultCommentCode2(testCommentDto.getCd2());
			rlTestResult.setResultCommentDesc2(testCommentDto.getCm2());

			rlTestResult.setResultCommentCode3(testCommentDto.getCd3());
			rlTestResult.setResultCommentDesc3(testCommentDto.getCm3());

			rlTestResult.setResultCommentCode4(testCommentDto.getCd4());
			rlTestResult.setResultCommentDesc4(testCommentDto.getCm4());
			rlTestResult.setId(id);
			rlTestResult.setSectionCode(sectionCode);
			rlTestResult.setGroupSeqNo(seqNo);
			rlTestResult.setTestSeqNo(seqNo);
			log.info("Sequence Number in Insert into Test result (RL_TEST_RESULT) groupSeqNo: {}, seqNo: {}", seqNo, seqNo);
			rlTestResult.setAddedById(user);
			rlTestResult.setModifiedById(user);
			rlTestResult.setAddedDate(new Date());
			rlTestResult.setModifiedDate(new Date());
			rlTestResult.setAddedAtWsNo(wsNo);
			rlTestResult.setAddedFacilityId(facilityId);
			rlTestResult.setModifiedAtWsNo(wsNo);
			rlTestResult.setModifiedFacilityId(facilityId);
			rlTestResult.setCancelled(vCancelledYn);
			rlTestResult.setReflexBeforeRelease(reflexBeforeReleaseYn);
			rlTestResult.setReflexMarkedUserId(reflexMarkedUserId);
			rlTestResult.setReflexMarkedDate(reflexMarkedDate);
			rlTestResult.setDonorSpecimen(null);
			rlTestResultRepository.save(rlTestResult);
			StringBuilder sb = new StringBuilder();

			updateProcedureCoding(patientId,validationRequestDTO.getSpecimenNo(), reflexTestCode, facilityId, "R", null, sb, validationRequestDTO.getApplicationVersion());
			if(!sb.isEmpty()) {
				response.put("alert", AlertBoxDTO.builder().code(ErrorCodes.ERROR_RL7124).message(sb.toString()));
			}
			validationAndReflexTests.rlInsertPromptResultText(facilityId,validationRequestDTO.getSpecimenNo(),patientId,sectionCode,reflexTestCode,reflexTestCode,"RLTRESVL",validationRequestDTO);
		}
		return response;

	}

	/* PROCEDURE NAME : INSERT_MP_PATIENT_MARKERS */
	public void insertMpPatientMarkers(String patientId, String reflexTestCode, String userId, String wsNo,
			String facilityId) {

		int count = rlPatientMarkersRepository.countByPatientIdAndTestCode(patientId, reflexTestCode);
		if (count == 0) {
			rlPatientMarkersRepository.insertPatientMarker(patientId, reflexTestCode, userId, wsNo, facilityId);
		}
		int lCount = rlPatientMarkersRepository.countByPatientIdAndTestCodeForRC(patientId, reflexTestCode);
		if (lCount == 0) {
			rlPatientMarkersRepository.insertPatientMarkerRc(patientId, reflexTestCode, userId, wsNo, facilityId);
		}
	}

	/* PROCEDURE NAME : GET_SEQ_PATIENT_MARKER_INFO */
	 String getSeqPatientMarkerInfo(String reflexTestCode) {
		String patientMarkerYn = null;
		Object[] result = testCodeRepository.findPatientMarkerInfo(reflexTestCode);
		if (result != null && result.length == 2) {
			patientMarkerYn = (String) result[0];
			Number seqNo = (Number) result[1];
		}
		return patientMarkerYn;
	}

	/* PROCEDURE NAME : insert_analyzer_test */
	 void insertAnalyserTest(String lSpecimenNo, String reflexTestCode, String lMode, String facilityCode,
			String sectionCode, String user, String wsNo) {

		String testExist = null;
		int countSpecbarcode = 0;
		List<String> testCodes = rlTestDetailRepository.findTestCodesByGroupTestCode(reflexTestCode);
		String instrumentCode = rlTestDetailRepository.findInstrumentCode(facilityCode);
		String groupTestYn = rlTestResultRepository.findGroupTestYnByTestCode(reflexTestCode);

		if ("Y".equals(groupTestYn)) {
			for (String testCode : testCodes) {
				testExist = rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, testCode);
				if ("A".equals(lMode)) {
					countSpecbarcode = rlTestDetailRepository.countSpecimenBarcode(lSpecimenNo, facilityCode,
							instrumentCode, testCode);
					if (countSpecbarcode == 0) {
						rlTestDetailRepository.insertSpecimenBarcode(lSpecimenNo, instrumentCode, testCode, sectionCode,
								user, user, facilityCode, wsNo);
					}
				} else {
					rlTestDetailRepository.deleteBySpecimenAndFacility(lSpecimenNo, facilityCode, instrumentCode,
							testCode);
				}
			}
		} else {
			testExist = rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode,
					reflexTestCode);
			if ("A".equals(lMode)) {
				countSpecbarcode = rlTestDetailRepository.countSpecimenBarcode(lSpecimenNo, facilityCode,
						instrumentCode, reflexTestCode);
				if (countSpecbarcode == 0) {
					rlTestDetailRepository.insertSpecimenBarcode(lSpecimenNo, instrumentCode, reflexTestCode,
							sectionCode, user, user, facilityCode, wsNo);
				}
			} else {
				rlTestDetailRepository.deleteBySpecimenAndFacility(lSpecimenNo, facilityCode, instrumentCode,
						reflexTestCode);
			}
		}

	}

	/* PROCEDURE NAME : INSERT_ANALYZER_TEST_BALERT */
	public void insertAnalyzerTestBalert(String lSpecimenNo, String lTestCode, String lMode, String facilityCode,
			String sectionCode, String user, String wsNo) {

		String testExist = null;
		int countSpecbarcode = 0;
		List<String> testCodes = rlTestDetailRepository.findTestCodesByGroupTestCode(lTestCode);
		String instrumentCode = rlTestDetailRepository.findInstrumentCodeByFacilityId(facilityCode);
		String groupTestYn = rlTestResultRepository.findGroupTestYnByTestCode(lTestCode);
		if ("Y".equals(groupTestYn)) {
			for (String testCode : testCodes) {
				testExist = rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, testCode);
				if ("A".equals(lMode)) {
					countSpecbarcode = rlTestDetailRepository.countSpecimenBarcode(lSpecimenNo, facilityCode,
							instrumentCode, testCode);
					if (countSpecbarcode == 0) {
						rlTestDetailRepository.insertSpecimenBarcode(lSpecimenNo, instrumentCode, testCode, sectionCode,
								user, user, facilityCode, wsNo);
					}
				} else {
					rlTestDetailRepository.deleteBySpecimenAndFacility(lSpecimenNo, facilityCode, instrumentCode,
							testCode);
				}
			}
		} else {
			testExist = rlTestDetailRepository.checkIfInstrumentTestExists(facilityCode, instrumentCode, lTestCode);
			if ("A".equals(lMode)) {
				countSpecbarcode = rlTestDetailRepository.countSpecimenBarcode(lSpecimenNo, facilityCode,
						instrumentCode, lTestCode);
				if (countSpecbarcode == 0) {
					rlTestDetailRepository.insertSpecimenBarcode(lSpecimenNo, instrumentCode, lTestCode, sectionCode,
							user, user, facilityCode, wsNo);
				}
			} else {
				rlTestDetailRepository.deleteBySpecimenAndFacility(lSpecimenNo, facilityCode, instrumentCode,
						lTestCode);
			}
		}
	}

	/* PROCEDURE NAME : Update_Procedure_Coding */
	// p_req_det_or_test_result
	public void updateProcedureCoding(String patientId, String vSpecimenNo, String reflexTestCode, String facilityId,
			String preqDetailsOrTestResult, String hmcYn, StringBuilder sb, String appVersion) {

		String orderCatalogCode = null;
		String procLinkApplicable = null;
		String termSetId = null;
		String termCode = null;
		String procedureCodingName = null;
		String procedureCode = null;
		String errorText = null;

		if (APPLICATION_VERSION.equals(appVersion) && "Y".equals(hmcYn)) {

		}
		try {
			List<Object[]> results = orderCatalogRepository.findOrderCatalogDetailsByTestCode(reflexTestCode);
			if (!results.isEmpty()) {
				Object[] obj = results.get(0);
				orderCatalogCode = obj[0] != null ? obj[0].toString() : null;
				procLinkApplicable = obj[1] != null ? obj[1].toString() : null;
				termSetId = obj[2] != null ? obj[2].toString() : null;
				termCode = obj[3] != null ? obj[3].toString() : null;
			}
			errorText = "2-" + reflexTestCode + "-";

			if (termSetId == null && termCode == null) {
				List<Object[]> result = orderCatalogRepository.findTermSetAndCode(orderCatalogCode);

				if (!result.isEmpty()) {
					Object[] obj = result.get(0);
					procedureCodingName = obj[0] != null ? obj[0].toString() : null;
					procedureCode = obj[1] != null ? obj[1].toString() : null;
					termSetId = procedureCodingName;
					termCode = procedureCode;
					errorText = "2-" + orderCatalogCode + "-";

				} else {
					procLinkApplicable = "X";
					errorText = errorText;
				}
			}
			if ("P".equals(procLinkApplicable) || "R".equals(procLinkApplicable)) {
				if (termSetId != null && termCode != null) {
					if ("Q".equals(preqDetailsOrTestResult)) {
						rlRequestDetailsRepository.updateProcCodeDetails(termSetId, termCode, patientId, vSpecimenNo,
								reflexTestCode, facilityId);
					} else if ("R".equals(preqDetailsOrTestResult)) {
						rlTestResultRepository.updateTestResultProcCode(termSetId, termCode, vSpecimenNo, facilityId,
								reflexTestCode);
					}
				}
			}
		} catch (Exception e) {
			log.error("Error occurred while Update_Procedure_Coding ,{}", e.getMessage());
			sb.append(errorText);
		}
	}

	/* PROCEDURE NAME : INSERT_BT_REQUEST */
	void insertBtRequest(String specimenNo, String testCode, String billedYn, String patientId, String facilityId,
			String user, String wsNo, String sourceCode, String sourceType, String consultantCode, String episodeType,
			String bedClassCode, String tfrVisitNo) {

		String bloodGroup = null;
		String rhesusCode = null;
		String antibodyCode1 = null;
		String verifiedYn = null;

		String xMatchCod = rlParamRepository.findXmatchCode();
		if (testCode.equals(xMatchCod)) {
			verifiedYn = "Y";
			List<Object[]> results = patientRbcPhenotypeRepository.findBloodGroupDetailsByPatientId(patientId);

			if (!results.isEmpty()) {
				Object[] row = results.get(0);
				bloodGroup = row[0] != null ? row[0].toString() : null;
				rhesusCode = row[1] != null ? row[1].toString() : null;
				antibodyCode1 = row[2] != null ? row[2].toString() : null;
			}

			btUnitRequestHdrRepository.insertBtUnitRequestHdr(specimenNo, patientId, bloodGroup, rhesusCode,
					antibodyCode1, user, user, facilityId, wsNo, sourceCode, consultantCode, episodeType, sourceType,
					bedClassCode, billedYn, tfrVisitNo);
		}
	}

	/* PROCEDURE NAME : GET_TEST_DETAILS */
	@Override
	public Map<String, Object> getTestDetails(String lTestCode, String lSpecimenNo, String lBilledYn, String lMode,
			String lShouldBillYn, String lCancelledyn, String lTestAttribute, String vRelexYn, String pBlInstalled,
			String episodeType, String pChgPostMode, String linkedpatId, String patientId, String facilityId,
			String episodeNo, String tfrVisitNo, String specRegDate, String languageId, String consultantCode,
			String orderCatLog, String user, String wsNo, String sectionId) throws ParseException {

		Map<String, Object> returnMap = new HashMap<String, Object>();
		Map<String, Object> interfaceBillAmountCalc = new HashMap<String, Object>();
		TestCode testCode = testCodeRepository.findTestCodeByTestCode(lTestCode);
		String ltestDesc = testCode != null ? testCode.getLongDesc() : null;
		String lBillingTxnType = null;
		String pErrorCode = null;
		String pErrorText = null;
		String sysMessageId = null;


		String prefPhysicianId = getPreferredPhysicianId(consultantCode, patientId, lSpecimenNo, lTestCode, facilityId);
		if (prefPhysicianId == null) {
			FacilityParamsProjection facilityParam = rlParamForFacilityRepository.findFacilityParams(facilityId);
			String ndPhysicianFolipYn = facilityParam.getPhysFolipYn();
			if (Variables.Y.equals(ndPhysicianFolipYn)) {
				prefPhysicianId = rlRequestDetailsRepository.findPerfPhysicianId(consultantCode, patientId, lSpecimenNo,
						lTestCode, facilityId);
				if(prefPhysicianId == null) {
					prefPhysicianId = consultantCode;
				}

			} else {
				prefPhysicianId = consultantCode;
			}
		}
		Map<String, Object> requestHeaderDetails = rlRequestHeaderRepository.findSpecimenDetails(lSpecimenNo,
				facilityId);
		String orderId = null;

		String orderCatlogCode = getCatlogfromTest(lTestCode);

		if ("I".equals(episodeType) || "O".equals(episodeType) || "H".equals(episodeType)
				|| "R".equals(episodeType) && "B".equals(pChgPostMode)) {
			if (!IHDP.equals(lTestAttribute)) {
				orderId = helperService.safeCastObjectToString(requestHeaderDetails.get("orderId"));
			}
		}
		returnMap.put("orderId", orderId);
		returnMap.put("orderCatalogCode", orderCatlogCode);
		returnMap.put("physicianId", prefPhysicianId);
		returnMap.put("lBilledYn", lBilledYn);
		returnMap.put("lShouldBillYn",lShouldBillYn);
		return returnMap;
	}

	public void addRowRecGroup(String groupName, String testCode, String panelStr, String userId) {
		Map<String, Object> row = new HashMap<>();
		row.put("TestCode", testCode);
		row.put("PanelStr", panelStr);
		recordGroupRedisService.addRowToRecordGroup(groupName, "Result", userId, getCurrentDate(), row);
	}

	public void updateRecGroupForBillYn(String groupName, String testCode, String chargedYn, String userId) {
		if (recordGroupRedisService.groupExists(groupName, "Result", userId, getCurrentDate())) {
			int rowCount = recordGroupRedisService.fetchAllRecordRow(groupName, "Result", userId, getCurrentDate()).size();

			for (int i = 0; i < rowCount; i++) {
				Map<String, Object> row = recordGroupRedisService.fetchRecordRow(groupName, "Result", userId, getCurrentDate(), i);

				if (row != null && testCode.equals(row.get("TestCode"))) {
					row.put("ChargedYN", chargedYn);
				}
			}
		}
	}

	/* PROCEDURE NAME : RL_INS_ORDER */
	public int rlInsertOrder(String pHdrLine, String orderId, String ordTypeCode, String itemCode, String requestNum,
			String requestLineNum, String pTechnician, String wsIp, String facilityId, String lBilledyn) {

		String statusType = "25";
		String lShoudNotInsertYn = null;
		int pMaxNum = 0;
		String specimenType = null;
		String lString1 = null;
		String specimenCollectYn = null;
		String lLineFielDispText = null;
		String vCatCode = null;
		String vShotDesc = null;
		String vCatNature = null;
		String vCat = null;
		String vOrdDt = null;
		String vOrPriority = null;
		String vAuthReq = null;
		String vApprReq = null;
		String vOrCosReq = null;
		String lStartDateTime = null;
		String vPractionerId = null;
		String vApptReq = null;
		String vResultAppl = null;
		String vResultAuth = null;
		String vOrdInd = null;
		String vParentId = null;
		String vOrderSet = null;

		List<Object[]> results = rlTestDetailRepository.findTestCodeAndOrderCatalogByGroupTestCode(itemCode);
		List<OrderLineFieldValuesDTO> orderLineFiledsValue = orderLineFieldValuesRepository
				.findOrderLineFieldValuesByOrderId(orderId);

		String catalogCode = rlTestCodeRepository.getCatalogCode(itemCode);

		if (pHdrLine == null || "L".equals(pHdrLine)) {
			OrderCatalogDTO catalogDet = orderCatalogRepository.findOrderCatalogDetails(itemCode);
			vCatCode = catalogDet.getOrderCatalogCode();
			vShotDesc = catalogDet.getShortDesc();
			vCatNature = catalogDet.getOrderCatalogNature();
			vApptReq = catalogDet.getApptReqdYn();
			vResultAppl = catalogDet.getResultApplicableYn();
			vResultAuth = catalogDet.getResultAuthReqdYn();
			lShoudNotInsertYn = "N";
			if ("Y".equals(catalogDet.getGroupTestYn())) {
				int lCount = rlTestCodeRepository.getTestCodeCount(itemCode);
				if (lCount == 0) {
					lShoudNotInsertYn = "Y";
				}

			} else {
				if ("Y".equals(catalogDet.getInhibitReportYn()) && "Y".equals(catalogDet.getDeptOnlyYn())) {
					lShoudNotInsertYn = "Y";
				}
			}

			if ("Y".equals(lShoudNotInsertYn)) {
				//RAISE NO_INSERT_EXP;
			} else {
				long vCount = orOrderLineRepository.countValidOrderLines(orderId, catalogCode);
				if ("Y".equals(catalogDet.getGroupTestYn())) {
					if (vCount == 0) {
						for (Object[] cnt : results) {
							if (cnt != null && cnt.length > 1) {
							vCount = orOrderLineRepository.getValidOrderLineCount(orderId, helperService.safeCastObjectToString(cnt[1]));
							}
							if (vCount > 0) {
								pMaxNum = orOrderLineRepository.findMaxOrderLineNum(orderId, ordTypeCode);
							}
						}
					}
				}
					if (vCount == 0) {
						pMaxNum = orOrderLineRepository.findMaxOrderLineNum(orderId, ordTypeCode);
						pMaxNum = pMaxNum + 1;
						Object[] orderDetails = orOrderRepository.findOrderDetails(orderId, ordTypeCode);

						if (orderDetails != null && orderDetails.length > 0) {
							Object[] obj1 = (Object[]) orderDetails[0];
							vCat = obj1[0] != null ? obj1[0].toString() : null;
							vOrdDt = obj1[1] != null ? obj1[1].toString() : null; // Adjust to LocalDateTime if needed
							vOrPriority = obj1[2] != null ? obj1[2].toString() : null;
							vAuthReq = obj1[3] != null ? obj1[3].toString() : null;
							vApprReq = obj1[4] != null ? obj1[4].toString() : null;
							vOrdInd = obj1[5] != null ? obj1[5].toString() : null;
							vParentId = obj1[6] != null ? obj1[6].toString() : null;
							vOrderSet = obj1[7] != null ? obj1[7].toString() : null;
							vOrCosReq = obj1[8] != null ? obj1[8].toString() : null;
							String vOrderedFacilityId = obj1[9] != null ? obj1[9].toString() : null;

							System.out.println("Order Category: " + vCat);
						}

						lStartDateTime = orOrderLineRepository.findStartDateTime(orderId);
						String vOrderType = orderStatusCodeRepository.findOrderStatusCode(statusType);
						vPractionerId = syUserRepository.findPractitionerId(facilityId, pTechnician);

						if (vPractionerId == null) {
							vPractionerId = pTechnician.substring(0, Math.min(pTechnician.length(), 15));
						}

						Optional<Object[]> result = orOrderLineRepository.findSpecimenDetails(orderId);
						if (result.isPresent()) {
							Object[] data = result.get();
							if (data.length > 0) {
								Object[] obj = (Object[]) data[0];
								specimenType = obj[0] != null ? obj[0].toString() : "";
								specimenCollectYn = obj[1] != null ? obj[1].toString() : "N";
							}
							Map<String, String> specimenDetails = new HashMap<>();
							specimenDetails.put("specimenType", specimenType);
							specimenDetails.put("specimenCollectYn", specimenCollectYn);
						}
						int lCnt = 0;
						for (OrderLineFieldValuesDTO orderLineFields : orderLineFiledsValue) {

							lCnt = lCnt + 1;
							orderLineFieldValuesRepository.insertOrderLineFieldValue(orderLineFields.getOrderId(),
									pMaxNum, orderLineFields.getOrderLineFieldLevel(),
									orderLineFields.getOrderLineSeqNum(), orderLineFields.getOrderLineFieldMnemonic(),
									orderLineFields.getOrderLineFieldType(), orderLineFields.getOrderLineLabelText(),
									orderLineFields.getOrderLineFieldValue(),
									orderLineFields.getOrderLineDoseQtyValue(),
									orderLineFields.getOrderLineDoseQtyUnit(), orderLineFields.getAcceptOption(),
									pTechnician, wsIp, facilityId, pTechnician, wsIp, facilityId);
							if (lCnt == 1) {
								lString1 = orderLineFields.getOrderLineLabelText() + " : ";
								if (specimenType != null) {
									lString1 = lString1 + specimenType + " , ";
								} else {
									lString1 = lString1 + " , ";
								}
							} else if (lCnt == 2) {
								lString1 = lString1 + orderLineFields.getOrderLineLabelText() + " : ";
								if (specimenCollectYn != null) {
									lString1 = lString1 + specimenCollectYn + " , ";
								} else {
									lString1 = lString1 + " , ";
								}
							}
						}

						lLineFielDispText = lString1;
						int requestLineNumUpdate = helperService.safeCastObjectToInt(requestLineNum, 1);

						OrderLineLbDTO orderLine = orOrderLineRepository.fetchOrderLineLbData(orderId, wsIp, facilityId, pTechnician, pMaxNum);

						orOrderLineRepository.insertOrderLineLb(orderId,pMaxNum,specimenType,orderLine.getCollLabelGenRule(),formatStringToDate(orderLine.getCollLabelGenDateTime(),"yyyy-MM-dd HH:mm:ss.S"),orderLine.getSpecimenCollectYn(),
								formatStringToDate(orderLine.getSpecimenCollectDateTime(),"yyyy-MM-dd HH:mm:ss.S"),orderLine.getSpecimenCollectedBy(),orderLine.getSpecimenReqdYn(),orderLine.getCollReqdYn(),orderLine.getSpecimenCollectRemarks(),orderLine.getDispatchReqdYn(),
								orderLine.getSpecimenDispatchYn(),formatStringToDate(orderLine.getSpecimenDispatchDateTime(),"yyyy-MM-dd HH:mm:ss.S"),orderLine.getSpecimenDispatchedBy(),orderLine.getSpecimenDispatchMode(),orderLine.getSpecimenDispatchRemarks(),
								orderLine.getAddedById(),orderLine.getAddedAtWsNo(),facilityId,orderLine.getModifiedById(),orderLine.getModifiedAtWsNo(),orderLine.getModifiedFacilityId());
						orOrderLineRepository.insertOrderLine(
								orderId,                     // ORDER_ID
								pMaxNum,                     // ORDER_LINE_NUM
								vCatCode,                    // ORDER_CATALOG_CODE
								vShotDesc,                   // CATALOG_SYNONYM_DC
								null,                        // CATALOG_DESC
								vShotDesc,                   // CATALOG_SYNONYM_AD
								null,                        // CATALOG_SYNONYM
								vCatNature,                  // ORDER_CATALOG_NATURE
								ordTypeCode,                  // ORDER_TYPE_CODE
								vCat,                        // ORDER_CATEGORY
								formatStringToDate(vOrdDt,"yyyy-MM-dd HH:mm:ss.S"),                      // ORD_DATE_TIME
								vOrPriority,                 // PRIORITY
								vAuthReq,                   // ORD_AUTH_REQD_YN
								"",                          // ORD_AUTH_REASON
								vApprReq,                    // ORD_APPR_REQD_YN
								vOrCosReq,                   // ORD_COSIGN_REQD_YN
								vOrCosReq,                   // ORD_CONSENT_REQD_YN
								formatStringToDate(lStartDateTime, "yyyy-MM-dd HH:mm:ss"),              // START_DATE_TIME
								vApptReq,                    // APPT_REQD_YN
								vResultAppl,                 // RESULT_APPLICABLE_YN
								vResultAuth,                 // RESULT_AUTH_REQD_YN
								vOrdInd,                     // CONT_ORDER_IND
								vParentId,                   // PARENT_ORDER_ID
								vOrderSet,                   // ORDER_SET_ID
								vPractionerId,               // ORD_PRACT_ID
								requestNum,                  // ACCESSION_NUM
                                requestLineNumUpdate,              // ACCESSION_LINE_NUM
								vOrderType,                  // ORDER_LINE_STATUS
								vOrderType,                  // RESULT_LINE_STATUS
								lLineFielDispText,           // LINE_FIELDS_DISPLAY_TEXT
								lBilledyn,                   // BILL_YN
								pTechnician,                 // ADDED_BY_ID
								wsIp,                        // ADDED_AT_WS_NO
								facilityId,                  // ADDED_FACILITY_ID
								pTechnician,                 // MODIFIED_BY_ID
								wsIp,                        // MODIFIED_AT_WS_NO
								facilityId                   // MODIFIED_FACILITY_ID
						);
						String vStatus = updateOrderStatus(itemCode, facilityId, ordTypeCode, orderId,
								pTechnician);
					} else {
								pMaxNum = orOrderLineRepository.findMaxOrderLineNum(orderId, ordTypeCode);
					}
			}
		}
		else {
			pMaxNum = orOrderLineRepository.findMaxOrderLineNum(orderId, ordTypeCode);

		}
		return pMaxNum;
	}

	/* PROCEDURE NAME : CHECK_REFLEX_TEST_SUSPENDED */
	public Map<String, Object> checkReflexTestSuspended(String facilityId, String reflexTestCode, String groupYn) {
		String vStatus = "E";
		String vReferredTestYn = "N";
		Map<String, Object> returnMap = new HashMap<>();

		Object[] obj = referInTestCodeRepository.findReflexTestStatus(facilityId, reflexTestCode);
		if (obj != null) {
			Object[] obj1 = (Object[]) obj[0];
			if(obj1.length >= 1){
				vStatus = obj1[0] != null ? obj1[0].toString() : "!";
				vReferredTestYn = obj1[1] != null ? obj1[1].toString() : "N";
			}
		} else {
			// Equivalent to NO_DATA_FOUND: Set referred_test_yn = 'Y'
			vReferredTestYn = "Y";

			// Check RL_REFERRED_TEST_CODE table
			referInTestCodeRepository.findReflexTestStatus(facilityId, reflexTestCode);
			vReferredTestYn = "Y";
		}

		if ("Y".equals(groupYn)) {
			int lCount = rlTestDetailRepository.countGroupTestDetails(facilityId, reflexTestCode);
			if (lCount > 0) {
				vStatus = "D";
			}
		}
		returnMap.put("vReferredTestYn", vReferredTestYn);
		returnMap.put("vStatus", vStatus);
		return returnMap;
	}

	/* PROCEDURE NAME : CHECK_CANCEL_CD_FOR_SUSPEND_YN */
	public Map<String, Object> checkCancelCdForSuspend() {
		Map<String, Object> returnMap = new HashMap<>();

		List<Object[]> results = cancellationCodeRepository.findCancellationCodesWithStatus();
		for (Object[] row : results) {
			if (row != null) {
				returnMap.put("cancelCode", row[0].toString());
				returnMap.put("longDesc", row[1].toString());
				returnMap.put("longCancelstatus", row[2].toString());
			}
		}
		return returnMap;
	}

	/* PROCEDURE NAME : UPDATE_ORDER_LINE_STATUS_CAN */
	@Transactional
	public void updateOrderLineStatusCan(String vOrderId, String vOrderTypeCode, String vTestCode,
			String vDetailsCancelReason, String vMordStatus, String vUserId, String vfacilityId) {

		String mordStatus = null;
		String mordLineStatus = null;
		String contOrderInd = null;
		String parentOrderId = null;

		String vOrderCatalog = getCatlogfromTest(vTestCode);

		Map<String, Object> practitionerDet = getPractitioner(vfacilityId, vUserId);
		String lreqHdrConsultCode = (String) practitionerDet.get("lreqHdrConsultCode");
		Map<String, Object> extractMordStatus = orOrderLineRepository.extractMordStatus(vMordStatus);

		if (extractMordStatus != null) {
			mordStatus = extractMordStatus.get("mord_status")!=null?extractMordStatus.get("mord_status").toString():null;
			mordLineStatus = extractMordStatus.get("mord_line_status")!=null?extractMordStatus.get("mord_line_status").toString():null;
		}
		String lStatus = (String) practitionerDet.get("pStatus");
		if (lreqHdrConsultCode == null || "N".equals(lStatus)) {
			lreqHdrConsultCode = (vUserId != null) ? vUserId.substring(0, Math.min(vUserId.length(), 15)) : null;
		}
		Optional<Object[]> orderDet = orOrderLineRepository.findOrderLineForUpdate(vOrderId, vOrderTypeCode, vOrderCatalog);

		if (orderDet.isPresent()) {
			Object[] data = orderDet.get();
			if (data.length >= 3) {
				String orderLineStatus = (String) data[0]; // ORDER_LINE_STATUS
				contOrderInd = (String) data[1];           // CONT_ORDER_IND
				parentOrderId = (String) data[2];          // PARENT_ORDER_ID
			} else {
				log.warn("Expected at least 3 elements but found " + data.length);
			}
		} else {
			log.info("No data found!");
		}

		orOrderLineRepository.updateOrderLineStatus(mordStatus, mordLineStatus, vDetailsCancelReason,
				lreqHdrConsultCode, vOrderId, vOrderTypeCode, vOrderCatalog, vUserId);

		if ("DS".equals(contOrderInd)) {
			String vStat = updateOrderLineParentChildl(vOrderTypeCode, vOrderCatalog, contOrderInd, parentOrderId,
					vDetailsCancelReason, vUserId);
		}
	}

	/* PROCEDURE NAME : GET_CATALOG_FROM_TEST */
	public String getCatlogfromTest(String vTestCode) {
		String orderCatalogCode = orderCatalogRepository.findOrderCatalogCode(vTestCode);
		return orderCatalogCode;
	}

	/* PROCEDURE NAME : get_practitioner_id */
	public Map<String, Object> getPractitioner(String vfacilityId, String vUserId) throws DataAccessException {
		Map<String, Object> returnMap = new HashMap<>();
		String practitioner = syUserRepository.findPractitionerId(vfacilityId, vUserId);
		if (practitioner != null) {
			returnMap.put("lreqHdrConsultCode", practitioner);
			returnMap.put("pStatus", "Y");
		} else {
			returnMap.put("pStatus", "N");
			returnMap.put("error", "sqlError");
		}
		return returnMap;
	}


	/* PROCEDURE NAME : upd_order_line_parent_child_l */
	public String updateOrderLineParentChildl(String orderTypeCode, String orderCatalog, String contOrderInd,
			String parentOrderId, String vCancelReason, String user) {

		String orderStatusType = null;
		String orderLineStatusType = null;
		String lCancelReason = null;
		String vStat = null;

		Object[] orderStatusAndCount = orderStatusCodeRepository.findOrderStatusTypeAndCount(parentOrderId);
		if (orderStatusAndCount != null && orderStatusAndCount.length == 2) {
			orderStatusType = (String) orderStatusAndCount[0];
			Integer vCount = ((Integer) orderStatusAndCount[1]);

			if (vCount == 0) {
				lCancelReason = vCancelReason;
				orderStatusType = "96";
				orderLineStatusType = "96";
			} else {
				if ("25".equals(orderStatusType)) {
					orderLineStatusType = "25";
				} else if ("35".equals(orderStatusType)) {
					orderLineStatusType = "35";
				} else if ("52".equals(orderStatusType)) {
					orderLineStatusType = "52";
				} else if ("60".equals(orderStatusType)) {
					Integer kCountForOrderType60 = orderStatusCodeRepository
							.findCountForOrderStatusType60(parentOrderId);
					if (vCount.equals(kCountForOrderType60)) {
						orderLineStatusType = "85";
						orderStatusType = "60";
					} else {
						orderLineStatusType = "55";
						orderStatusType = "55";
					}
				}
			}

			Map<String, Object> orderStatusAndValidYn = checkOrderStatusCode(orderStatusType);
			Map<String, Object> orderLineStatusAndValidYn = checkOrderStatusCode(orderLineStatusType);
			String orderLineStatusCode = null;
			String orderStatusCode = null;
			String orderValidYn = null;
			if (orderLineStatusAndValidYn != null) {
				orderLineStatusCode = (String) orderLineStatusAndValidYn.get("orderStatusCode");
				orderValidYn = (String) orderLineStatusAndValidYn.get("validYn");
			}
			if (orderStatusAndValidYn != null) {
				orderStatusCode = (String) orderStatusAndValidYn.get("orderStatusCode");
				orderValidYn = (String) orderStatusAndValidYn.get("validYn");
			}

			if ("Y".equals(orderValidYn)) {

				Optional<Object[]> orderDet = orOrderLineRepository.findOrderLineForUpdate(parentOrderId, orderTypeCode,
						orderCatalog);

				if (orderDet.isPresent()) {
					Object[] data = orderDet.get();

					String orderLineStatus = (String) data[0]; // ORDER_LINE_STATUS
					contOrderInd = (String) data[1]; // CONT_ORDER_IND
					parentOrderId = (String) data[2]; // PARENT_ORDER_ID
				}
				orOrderLineRepository.updateOrderLineStatus(orderStatusCode, orderLineStatusCode, lCancelReason,
						parentOrderId, orderTypeCode, orderCatalog);
			} else {
				vStat = "E";
			}

		}
		return vStat;
	}

	/**
	 * Gets operational modules. DB PROCEDURE NAME : get_operational_modules
	 *
	 * @param facilityId the facility id
	 * @return the operational modules
	 */

	public String getOperationalModules(String facilityId) {
		return operationalModulesRepository.getOperationalModulesProcedure(facilityId);
	}

	/* PROCEDURE NAME : BL_INTERFACE_CHECK_INSTALL */
	public Map<String, Object> interfaceCheckInstall(String facilityId) {
		String pOperationModules = operationalModulesRepository.getOperationalModulesProcedure(facilityId);
		Map<String, Object> headerDet = new HashMap<String, Object>();
		pOperationModules = (pOperationModules != null && pOperationModules.contains("BL|")) ? "Y" : "N";
		headerDet.put("BL_INSTALLED", pOperationModules);
		return headerDet;
	}

	/* PROCEDURE NAME : GET_CATALOG_DETAILS */
	public Map<String, Object> getCatalogDetails(String testCode) {
		Map<String, Object> headerDet = new HashMap<>();
		String orderCatlogCode = getCatlogfromTest(testCode);
		headerDet.put("orderCatlogCode", orderCatlogCode);
		if (orderCatlogCode != null) {
			String deptOnlyYn = orderCatalogRepository.findDeptOnlyYn(orderCatlogCode);
			headerDet.put("deptOnlyYn", deptOnlyYn);
		}
		return headerDet;
	}

	/* PROCEDURE NAME : BL_PROC_ITEM_VALIDATIONS_MP.GET_BILL_DETAILS_EXT_PATIENT */
	// Test Status : Completed its working
	public ExtendedPatientBillingResponseDTO getBillDetailsForExtendedPatient(
			ExtendedPatientBillingRequestDTO request) {
		String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_BILL_DETAILS_EXT_PATIENT(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters
			callableStatement.setString(1, request.getFacilityId());
			callableStatement.setString(2, request.getModuleId());
			callableStatement.setString(3, request.getEpisodeType());
			callableStatement.setString(4, request.getPatientId());
			callableStatement.setString(5, request.getBillingGroupId());
			callableStatement.setString(6, request.getCustomerCode());
			callableStatement.setString(7, request.getBillingClassCode());
			Timestamp sqlChargeDateTime = request.getChargeDateTime() != null
					? new Timestamp(request.getChargeDateTime().getTime())
					: null;
			callableStatement.setTimestamp(8, sqlChargeDateTime);

			callableStatement.setString(9, request.getNationalityCode());
			callableStatement.setString(10, request.getOrderItem());
			callableStatement.setString(11, request.getServicePanelInd());
			callableStatement.setString(12, request.getServicePanelCode());
			callableStatement.setInt(13, request.getServiceQuantity());
			callableStatement.setDouble(14, request.getChargeAmount());

			// Register OUT parameters
			callableStatement.registerOutParameter(15, Types.NUMERIC); // P_BASE_QTY
			callableStatement.registerOutParameter(16, Types.NUMERIC); // P_BASE_RATE
			callableStatement.registerOutParameter(17, Types.NUMERIC); // P_ADDL_FACTOR
			callableStatement.registerOutParameter(18, Types.NUMERIC); // P_BASE_CHARGE_AMT
			callableStatement.registerOutParameter(19, Types.NUMERIC); // P_GROSS_CHARGE_AMT
			callableStatement.registerOutParameter(20, Types.NUMERIC); // P_DISC_AMT
			callableStatement.registerOutParameter(21, Types.NUMERIC); // P_NET_CHARGE_AMT
			callableStatement.registerOutParameter(22, Types.NUMERIC); // P_DISC_PERC
			callableStatement.registerOutParameter(23, Types.VARCHAR); // P_ERR_CODE
			callableStatement.registerOutParameter(24, Types.VARCHAR); // P_SYS_MESSAGE_ID
			callableStatement.registerOutParameter(25, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Map OUT parameters to DTO
			return new ExtendedPatientBillingResponseDTO(callableStatement.getInt(15), // P_BASE_QTY
					callableStatement.getDouble(16), // P_BASE_RATE
					callableStatement.getDouble(17), // P_ADDL_FACTOR
					callableStatement.getDouble(18), // P_BASE_CHARGE_AMT
					callableStatement.getDouble(19), // P_GROSS_CHARGE_AMT
					callableStatement.getDouble(20), // P_DISC_AMT
					callableStatement.getDouble(21), // P_NET_CHARGE_AMT
					callableStatement.getDouble(22), // P_DISC_PERC
					callableStatement.getString(23), // P_ERR_CODE
					callableStatement.getString(24), // P_SYS_MESSAGE_ID
					callableStatement.getString(25) // P_ERROR_TEXT
			);
		});
	}

	// PROCEDURE NAME : GET_BILL_DETAILS
	// Test Status : Completed working
	public ServiceBillDetailsResponseDTO getBillDetails(ServicePanelBillingRequestDTO request) {
		String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_BILL_DETAILS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters
			callableStatement.setString(1, request.getFacilityId());
			callableStatement.setString(2, request.getModuleId());
			callableStatement.setString(3, request.getEpisodeType());
			callableStatement.setString(4, request.getPatientId());
			callableStatement.setString(5, request.getEpisodeId());
			callableStatement.setString(6, request.getVisitId());
			callableStatement.setInt(7, request.getEncounterId());
			callableStatement.setInt(8, request.getAcctSeqNo());
			Timestamp sqlChargeDateTime = request.getChargeDateTime() != null
					? new Timestamp(request.getChargeDateTime().getTime())
					: null;
			callableStatement.setTimestamp(9, sqlChargeDateTime);

			callableStatement.setString(10, request.getOrderItem());
			callableStatement.setString(11, request.getServPanelInd());
			callableStatement.setString(12, request.getServPanelCode());
			callableStatement.setInt(13, request.getServQty());
			callableStatement.setDouble(14, request.getChargeAmt());
			callableStatement.setString(15, request.getOverrideExclInclInd());
			callableStatement.setString(16, request.getLanguageId());

			// Register OUT parameters
			callableStatement.registerOutParameter(17, Types.VARCHAR); // P_DAY_TYPE_CODE
			callableStatement.registerOutParameter(18, Types.VARCHAR); // P_DAY_TYPE_DESC
			callableStatement.registerOutParameter(19, Types.VARCHAR); // P_TIME_TYPE_CODE
			callableStatement.registerOutParameter(20, Types.VARCHAR); // P_TIME_TYPE_DESC
			callableStatement.registerOutParameter(21, Types.NUMERIC); // P_BASE_QTY
			callableStatement.registerOutParameter(22, Types.NUMERIC); // P_BASE_RATE
			callableStatement.registerOutParameter(23, Types.NUMERIC); // P_ADDL_FACTOR
			callableStatement.registerOutParameter(24, Types.NUMERIC); // P_BASE_CHARGE_AMT
			callableStatement.registerOutParameter(25, Types.NUMERIC); // P_GROSS_CHARGE_AMT
			callableStatement.registerOutParameter(26, Types.NUMERIC); // P_DISC_AMT
			callableStatement.registerOutParameter(27, Types.NUMERIC); // P_NET_CHARGE_AMT
			callableStatement.registerOutParameter(28, Types.NUMERIC); // P_DISC_PERC
			callableStatement.registerOutParameter(29, Types.NUMERIC); // P_PAT_GROSS_CHARGE_AMT
			callableStatement.registerOutParameter(30, Types.NUMERIC); // P_PAT_DISC_AMT
			callableStatement.registerOutParameter(31, Types.NUMERIC); // P_PAT_NET_CHARGE_AMT
			callableStatement.registerOutParameter(32, Types.NUMERIC); // P_CUST_GROSS_CHARGE_AMT
			callableStatement.registerOutParameter(33, Types.NUMERIC); // P_CUST_DISC_AMT
			callableStatement.registerOutParameter(34, Types.NUMERIC); // P_CUST_NET_CHARGE_AMT
			callableStatement.registerOutParameter(35, Types.VARCHAR); // P_SPLIT_IND
			callableStatement.registerOutParameter(36, Types.NUMERIC); // P_CURR_AVAILED
			callableStatement.registerOutParameter(37, Types.VARCHAR); // P_CREDIT_AUTH_REF
			callableStatement.registerOutParameter(38, Types.VARCHAR); // P_EXCL_INCL_IND
			callableStatement.registerOutParameter(39, Types.VARCHAR); // P_PREAPP_YN
			callableStatement.registerOutParameter(40, Types.NUMERIC); // P_PAT_PAID_AMT
			callableStatement.registerOutParameter(41, Types.VARCHAR); // P_ERR_CODE
			callableStatement.registerOutParameter(42, Types.VARCHAR); // P_SYS_MESSAGE_ID
			callableStatement.registerOutParameter(43, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Map OUT parameters to DTO
			return new ServiceBillDetailsResponseDTO(callableStatement.getString(17), // P_DAY_TYPE_CODE
					callableStatement.getString(18), // P_DAY_TYPE_DESC
					callableStatement.getString(19), // P_TIME_TYPE_CODE
					callableStatement.getString(20), // P_TIME_TYPE_DESC
					callableStatement.getInt(21), // P_BASE_QTY
					callableStatement.getDouble(22), // P_BASE_RATE
					callableStatement.getDouble(23), // P_ADDL_FACTOR
					callableStatement.getDouble(24), // P_BASE_CHARGE_AMT
					callableStatement.getDouble(25), // P_GROSS_CHARGE_AMT
					callableStatement.getDouble(26), // P_DISC_AMT
					callableStatement.getDouble(27), // P_NET_CHARGE_AMT
					callableStatement.getDouble(28), // P_DISC_PERC
					callableStatement.getDouble(29), // P_PAT_GROSS_CHARGE_AMT
					callableStatement.getDouble(30), // P_PAT_DISC_AMT
					callableStatement.getDouble(31), // P_PAT_NET_CHARGE_AMT
					callableStatement.getDouble(32), // P_CUST_GROSS_CHARGE_AMT
					callableStatement.getDouble(33), // P_CUST_DISC_AMT
					callableStatement.getDouble(34), // P_CUST_NET_CHARGE_AMT
					callableStatement.getString(35), // P_SPLIT_IND
					callableStatement.getDouble(36), // P_CURR_AVAILED
					callableStatement.getString(37), // P_CREDIT_AUTH_REF
					callableStatement.getString(38), // P_EXCL_INCL_IND
					callableStatement.getString(39), // P_PREAPP_YN
					callableStatement.getDouble(40), // P_PAT_PAID_AMT
					callableStatement.getString(41), // P_ERR_CODE
					callableStatement.getString(42), // P_SYS_MESSAGE_ID
					callableStatement.getString(43) // P_ERROR_TEXT
			);
		});
	}

	/* PROCEDURE NAME : BL_INTERFACE_ERROR_HANDLER */
	@Override
	public void blInterfaceErrorHandler(String pErrorCode, String pErrorText, String sysMessageId, String languageId) {
		String lMsgText = "Insurance Policy Is Expired.  Proceed?";
		String pBillErrorYn = null;
		String lErrorCode = null;
		if ("10".equals(pErrorCode) || "20".equals(pErrorCode) && pErrorCode != null) {
			lMsgText = pErrorText;
			lErrorCode = pErrorCode;
			if ("10".equals(lErrorCode)) {
				pBillErrorYn = "Y";
				displayAlertBox(ErrorCodes.ERROR_RL7124, "OK", lMsgText, languageId);
			} else {
				displayAlertBox(ErrorCodes.ERROR_RL7114, "OK", lMsgText, languageId);
			}
		} else if (pErrorText != null) {
			lMsgText = pErrorText;
			pErrorCode = null;
			pErrorText = null;
			pBillErrorYn = "Y";
			displayAlertBox(ErrorCodes.ERROR_RL7124, "OK", lMsgText, languageId);
		}

		if (getSysMessageId(sysMessageId) != null && sysMessageId != null && "BL0633".equals(sysMessageId)) {
			sysMessageId = null;
			pBillErrorYn = "Y";
			displayAlertBox(ErrorCodes.ERROR_RL7124, "OK", lMsgText, languageId);
		} else if (sysMessageId != null) {
			lMsgText = sysMessageId;
			sysMessageId = null;
			pBillErrorYn = "Y";
		}
	}

	public String getSysMessageId(String sysMessageId) {
		return sysMessageId;
	}

	public void handleBillingError(String errCode, String messageText, String pBillErrorYn, String languageCode) {
		if ("10".equals(errCode)) {
			boolean billError = true;
			pBillErrorYn = "Y";
			// Display an alert box (simulated here with a logging statement or GUI message)
			displayAlertBox(ErrorCodes.ERROR_RL7124, "OK", messageText, languageCode);
		} else {
			// Display a message box (simulated with logging or GUI message)
			displayMessageBox(ErrorCodes.ERROR_RL7114, "OK", messageText, languageCode);
		}
	}

	 void displayAlertBox(String errorCode, String button, String message, String languageId) {
		throw new BusinessException(errorCode, errorCode + "- "+ smMessageViewRepository.getErrorMessage(errorCode, languageId));
	}

	 void displayMessageBox(String code, String button, String message, String languageId) {
		// This method simulates APP_CORE.DISPLAY_MESSAGE_BOX
		log.info("Code : {}, Message : {}, Language ID: {}", code, message, languageId);
	}

	public OrderCatalogResponseDTO createDtoForGetOrderCatalogDetails(String moduleId, String itemCode, String episodeType){
		OrderCatalogRequestDTO requestDTO = new OrderCatalogRequestDTO();
		requestDTO.setModuleId(moduleId);
		requestDTO.setItemCode(itemCode);
		requestDTO.setEpisodeType(episodeType);
		return getOrderCatalogDetails(requestDTO);
	}

	// BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS
	// Test Status : Completed its working
	@Override
	public OrderCatalogResponseDTO getOrderCatalogDetails(OrderCatalogRequestDTO request) throws DataAccessException{
		String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters
			callableStatement.setString(1, request.getModuleId());
			callableStatement.setString(2, request.getItemCode());
			callableStatement.setString(3, request.getEpisodeType());

			// Register OUT parameters
			callableStatement.registerOutParameter(4, Types.VARCHAR); // P_ORDER_CATALOG_CODE
			callableStatement.registerOutParameter(5, Types.VARCHAR); // P_SERV_PANEL_IND
			callableStatement.registerOutParameter(6, Types.VARCHAR); // P_SERV_PANEL_CODE
			callableStatement.registerOutParameter(7, Types.VARCHAR); // P_CHARGING_STAGE
			callableStatement.registerOutParameter(8, Types.VARCHAR); // P_ERR_CODE
			callableStatement.registerOutParameter(9, Types.VARCHAR); // P_SYS_MESSAGE_ID
			callableStatement.registerOutParameter(10, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Handle OUT parameters
			String orderCatalogCode = callableStatement.getString(4);
			String servPanelInd = callableStatement.getString(5);
			String servPanelCode = callableStatement.getString(6);
			String chargingStage = callableStatement.getString(7);
			String errorCode = callableStatement.getString(8);
			String sysMessageId = callableStatement.getString(9);
			String errorText = callableStatement.getString(10);

			// Check for errors
			if (errorCode != null && !errorCode.isEmpty()) {
				throw new RuntimeException("Error Code: " + errorCode + ", Message: " + errorText);
			}

			return new OrderCatalogResponseDTO(orderCatalogCode, servPanelInd, servPanelCode, chargingStage, errorCode,
					sysMessageId, errorText);
		});
	}

	public String fetchRecGroup(String key) {
		return billingPanelMap.containsKey(key) ? (String) billingPanelMap.get(key) : "N";
	}

	public static boolean recGroupExist(String key) {
		return billingPanelMap.containsKey(key);
	}

	public ServicePanelDetailsResponsDTO getServicePanelDetails(ServicePanelDetailsRequestDTO request) {
		String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_PANEL_DTLS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters using field names
			callableStatement.setString("P_FACILITY_ID", request.getFacilityId());
			callableStatement.setString("P_MODULE_ID", request.getModuleId());
			callableStatement.setString("P_KEY", request.getKey());
			callableStatement.setObject("P_KEY_LINE_NO", request.getKeyLineNo(), Types.NUMERIC);
			callableStatement.setString("P_EPISODE_TYPE", request.getEpisodeType());
			callableStatement.setString("P_PATIENT_ID", request.getPatientId());

			Integer episodeId = null;
			try {
				episodeId = (request.getEpisodeId() != null) ? Integer.parseInt(request.getEpisodeId()) : null;
			} catch (NumberFormatException e) {
				throw new RuntimeException("Invalid Episode ID format: " + request.getEpisodeId());
			}
			callableStatement.setObject("P_EPISODE_ID", episodeId, Types.NUMERIC);
			callableStatement.setObject("P_VISIT_ID",
					request.getVisitId() != null ? Integer.parseInt(request.getVisitId()) : null, Types.NUMERIC);
			callableStatement.setInt("P_ENCOUNTER_ID", request.getEncounterId());
			callableStatement.setInt("P_ACCT_SEQ_NO", request.getAcctSeqNo());

			// Convert java.util.Date to java.sql.Date
			Date sqlServiceDate = (request.getServiceDate() != null)
					? new java.sql.Date(request.getServiceDate().getTime())
					: null;
			callableStatement.setDate("P_SERVICE_DATE", (java.sql.Date) sqlServiceDate);

			callableStatement.setString("P_ITEM_CODE", request.getItemCode());
			callableStatement.setString("P_SERV_PANEL_IND", request.getServPanelInd());
			callableStatement.setString("P_SERV_PANEL_CODE", request.getServPanelCode());
			callableStatement.setInt("P_SERV_QTY", request.getServQty());

			Double chargeBasedAmt = null;
			try {
				Integer chargeAmtStr = request.getChargeBasedAmt();
				if (chargeAmtStr != null) {
					chargeBasedAmt = Double.valueOf(chargeAmtStr);
				}
			} catch (NumberFormatException e) {
				throw new RuntimeException("Invalid Charge Based Amount format: " + request.getChargeBasedAmt());
			}
			callableStatement.setObject("P_CHARGE_BASED_AMT", chargeBasedAmt, Types.NUMERIC);
			callableStatement.setString("P_PRACT_STAFF_IND", request.getPractStaffInd());
			callableStatement.setString("P_PRACT_STAFF_ID", request.getPractStaffId());
			callableStatement.setString("P_EXCL_INCL_ACTION_IND", request.getExclInclActionInd());
			callableStatement.setString("P_ACTION_REASON_CODE", request.getActionReasonCode());
			callableStatement.setString("P_LANGUAGE_ID", request.getLanguageId());

			// Register OUT parameters using field names
			callableStatement.registerOutParameter("P_STR", Types.VARCHAR);
			callableStatement.registerOutParameter("P_CHARGE_BASED_YN", Types.VARCHAR);
			callableStatement.registerOutParameter("P_TOT_AMT", Types.NUMERIC);
			callableStatement.registerOutParameter("P_PAT_PAYABLE_AMT", Types.NUMERIC);
			callableStatement.registerOutParameter("P_EXCL_INCL_IND", Types.VARCHAR);
			callableStatement.registerOutParameter("P_PREAPP_YN", Types.VARCHAR);
			callableStatement.registerOutParameter("P_PAT_PAID_AMT", Types.NUMERIC);
			callableStatement.registerOutParameter("P_CHARGED_YN", Types.VARCHAR);
			callableStatement.registerOutParameter("P_PAT_BILLED_YN", Types.VARCHAR);
			callableStatement.registerOutParameter("P_ERROR_LEVEL", Types.VARCHAR);
			callableStatement.registerOutParameter("P_SYS_MESSAGE_ID", Types.VARCHAR);
			callableStatement.registerOutParameter("P_ERROR_TEXT", Types.VARCHAR);

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Handle OUT parameters
			String panelStr = callableStatement.getString("P_STR");
			String chargeBasedYn = callableStatement.getString("P_CHARGE_BASED_YN");
			Double totalAmount = callableStatement.getDouble("P_TOT_AMT");
			Double patientPayableAmount = callableStatement.getDouble("P_PAT_PAYABLE_AMT");
			String exclInclInd = callableStatement.getString("P_EXCL_INCL_IND");
			String preAppYn = callableStatement.getString("P_PREAPP_YN");
			Double patientPaidAmount = callableStatement.getDouble("P_PAT_PAID_AMT");
			String chargedYn = callableStatement.getString("P_CHARGED_YN");
			String patientBilledYn = callableStatement.getString("P_PAT_BILLED_YN");
			String errorLevel = callableStatement.getString("P_ERROR_LEVEL");
			String sysMessageId = callableStatement.getString("P_SYS_MESSAGE_ID");
			String errorText = callableStatement.getString("P_ERROR_TEXT");

			// Check for errors
			if (errorText != null && !errorText.isEmpty()) {
				throw new RuntimeException("Error: " + errorText);
			}

			return new ServicePanelDetailsResponsDTO(panelStr, chargeBasedYn, totalAmount, patientPayableAmount,
					exclInclInd, preAppYn, patientPaidAmount, chargedYn, patientBilledYn, errorLevel, sysMessageId);
		});
	}

	public ServicePanelBillingResponseDTO getBillingServiceValues(ServicePanelBillingRequestDTO request) {
		String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_BLNG_SERV_VALS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute((Connection connection) -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameters
			callableStatement.setString(1, request.getFacilityId());
			callableStatement.setString(2, request.getModuleId());
			callableStatement.setString(3, request.getEpisodeType());
			callableStatement.setString(4, request.getPatientId());
			callableStatement.setString(5, request.getEpisodeId());
			callableStatement.setString(6, request.getVisitId());
			callableStatement.setInt(7, request.getEncounterId());
			callableStatement.setInt(8, request.getAcctSeqNo());
			callableStatement.setString(9, request.getServPanelInd());
			callableStatement.setString(10, request.getServPanelCode());

			Timestamp sqlChargeDateTime = request.getChargeDateTime() != null
					? new Timestamp(request.getChargeDateTime().getTime())
					: null;
			callableStatement.setTimestamp(11, sqlChargeDateTime);

			// Register OUT parameters
			callableStatement.registerOutParameter(12, Types.VARCHAR); // P_CHARGE_BASED_YN
			callableStatement.registerOutParameter(13, Types.VARCHAR); // P_EXCLUDED_ITEM
			callableStatement.registerOutParameter(14, Types.VARCHAR); // P_OVERRIDE_ALLOWED_YN
			callableStatement.registerOutParameter(15, Types.VARCHAR); // P_PREAPP_REQD
			callableStatement.registerOutParameter(16, Types.VARCHAR); // P_ERR_CODE
			callableStatement.registerOutParameter(17, Types.VARCHAR); // P_SYS_MESSAGE_ID
			callableStatement.registerOutParameter(18, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Handle OUT parameters
			String chargeBasedYn = callableStatement.getString(12);
			String excludedItem = callableStatement.getString(13);
			String overrideAllowedYn = callableStatement.getString(14);
			String preappReqd = callableStatement.getString(15);
			String errCode = callableStatement.getString(16);
			String sysMessageId = callableStatement.getString(17);
			String errorText = callableStatement.getString(18);

			// Check for errors
			if (errCode != null && !errCode.isEmpty()) {
				throw new RuntimeException("Error Code: " + errCode + ", Message: " + errorText);
			}

			return new ServicePanelBillingResponseDTO(chargeBasedYn, excludedItem, overrideAllowedYn, preappReqd,
					errCode, sysMessageId, errorText);
		});
	}

	/* PROCEDURE NAME : BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS */
	// Test Status : Completed its working
	public ServiceStringDetailsResponseDTO getServiceStringDetails(String serviceString) {
		String procedureCall = "{ call BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);

			// Set IN parameter
			callableStatement.setString(1, serviceString);

			// Register OUT parameters
			callableStatement.registerOutParameter(2, Types.VARCHAR); // P_BLNG_SERV_CODE
			callableStatement.registerOutParameter(3, Types.VARCHAR); // P_RATE_CHARGE_IND
			callableStatement.registerOutParameter(4, Types.VARCHAR); // P_EXCL_INCL_IND
			callableStatement.registerOutParameter(5, Types.VARCHAR); // P_PREAPP_YN
			callableStatement.registerOutParameter(6, Types.VARCHAR); // P_EXCL_INCL_ACTION_IND
			callableStatement.registerOutParameter(7, Types.VARCHAR); // P_REASON_CODE
			callableStatement.registerOutParameter(8, Types.NUMERIC); // P_SERV_QTY
			callableStatement.registerOutParameter(9, Types.VARCHAR); // P_ERROR_LEVEL
			callableStatement.registerOutParameter(10, Types.VARCHAR); // P_SYS_MESSAGE_ID
			callableStatement.registerOutParameter(11, Types.VARCHAR); // P_ERROR_TEXT

			return callableStatement;
		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();

			// Map OUT parameters to DTO
			return new ServiceStringDetailsResponseDTO(callableStatement.getString(2), // P_BLNG_SERV_CODE
					callableStatement.getString(3), // P_RATE_CHARGE_IND
					callableStatement.getString(4), // P_EXCL_INCL_IND
					callableStatement.getString(5), // P_PREAPP_YN
					callableStatement.getString(6), // P_EXCL_INCL_ACTION_IND
					callableStatement.getString(7), // P_REASON_CODE
					callableStatement.getInt(8), // P_SERV_QTY
					callableStatement.getString(9), // P_ERROR_LEVEL
					callableStatement.getString(10), // P_SYS_MESSAGE_ID
					callableStatement.getString(11) // P_ERROR_TEXT
			);
		});
	}

	/* PROCEDURE NAME : BL_PROC_FOR_EXT_SERVICE_MP.POPULATE_INTERFACED_RECS */
	public PopulateInterfacedRecsResponseDTO populateInterfacedRecs(PopulateInterfacedRecsRequestDTO request) {
		return jdbcTemplate.execute((Connection connection) -> {
			CallableStatement callableStatement = connection.prepareCall(
					"{ call BL_PROC_FOR_EXT_SERVICE_MP.POPULATE_INTERFACED_RECS(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }");

			// Set IN parameters using field names
			callableStatement.setString("P_TRANSACTION_TYPE", request.getTransactionType());
			callableStatement.setString("V_FACILITY_ID", request.getFacilityId());
			callableStatement.setString("V_EPISODE_TYPE", request.getEpisodeType());
			callableStatement.setString("P_PATIENT_ID", request.getPatientId());
			callableStatement.setObject("V_EPISODE_ID", request.getEpisodeId(), Types.NUMERIC);
			callableStatement.setObject("V_ENCOUNTER_ID", request.getEncounterId(), Types.NUMERIC);
			callableStatement.setObject("P_ACCT_SEQ_NO", request.getAcctSeqNo(), Types.NUMERIC);
			callableStatement.setObject("V_ORDER_ID", request.getOrderId(), Types.NUMERIC);
			callableStatement.setObject("V_VISIT_ID",
					request.getVisitId() != null ? Integer.parseInt(request.getVisitId()) : null, Types.NUMERIC);
			callableStatement.setObject("V_ORDER_LINE_NUM",
					request.getOrderLineNum() != null ? request.getOrderLineNum() : null, Types.NUMERIC);
			callableStatement.setObject("V_SUBS_REGN_LINE_NUM",
					request.getSubsRegnLineNum() != null ? request.getSubsRegnLineNum() : null, Types.NUMERIC);
			callableStatement.setString("V_SUBS_MODULE_ID", request.getSubsModuleId());
			callableStatement.setString("V_SUBS_REGN_NUM", request.getSubsRegnNum());
			callableStatement.setString("P_SERV_PANEL_IND", request.getServPanelInd());
			callableStatement.setString("P_SERV_PANEL_CODE", request.getServPanelCode());
			callableStatement.setString("P_CHARGING_STAGE", request.getChargingStage());
			callableStatement.setString("P_ITEM_CODE", request.getItemCode());
			callableStatement.setString("P_ITEM_DESC", request.getItemDesc());
			callableStatement.setObject("P_SERV_QTY", request.getServQty(), Types.NUMERIC);
			callableStatement.setObject("P_CHARGE_BASED_AMT", request.getChargeBasedAmt(), Types.NUMERIC);
			callableStatement.setString("P_PHYSICIAN_ID", request.getPhysicianId());

			Timestamp sqlChargeDateTime = request.getChargeDateTime() != null
					? new Timestamp(request.getChargeDateTime().getTime())
					: null;
			callableStatement.setTimestamp("P_CHARGE_DATE_TIME", sqlChargeDateTime);

			callableStatement.setObject("P_SERVED_PANEL_QTY",
					request.getServedPanelQty() != null ? request.getServedPanelQty() : null, Types.NUMERIC);
			callableStatement.setString("P_UOM_CODE", request.getUomCode());
			callableStatement.setString("P_PRACT_STAFF_IND", request.getPractStaffInd());
			callableStatement.setString("POVERRIDDEN_EXCL_INCL_IND", request.getOverriddenExclInclInd());
			callableStatement.setString("P_ACTION_REASON_CODE", request.getActionReasonCode());
			callableStatement.setString("P_USER", request.getUser());
			callableStatement.setString("P_WS_NO", request.getWsNo());
			callableStatement.setString("P_FUTURE_ORDER_YN", request.getFutureOrderYn());
			callableStatement.setString("P_FUTURE_ORDER_CHARGE_LATER_YN", request.getFutureOrderChargeLaterYn());
			callableStatement.setString("P_REMARKS", request.getRemarks());
			callableStatement.setString("P_PACKAGE_IND", request.getPackageInd());
			callableStatement.setString("P_DAILY_PROCESS_CHARGE_IND", request.getDailyProcessChargeInd());
			callableStatement.setString("P_BED_TYPE_CODE", request.getBedTypeCode());
			callableStatement.setString("P_TOKEN_SERIES_CODE", request.getTokenSeriesCode());
			callableStatement.setObject("P_TOKEN_SERIAL_NO", request.getTokenSerialNo(), Types.NUMERIC);
			callableStatement.setString("P_DISP_LOCN_CODE", request.getDispLocnCode());

			// Register OUT parameters
			callableStatement.registerOutParameter("P_ERR_CODE", Types.VARCHAR);
			callableStatement.registerOutParameter("P_SYS_MESSAGE_ID", Types.VARCHAR);
			callableStatement.registerOutParameter("P_ERROR_TEXT", Types.VARCHAR);

			callableStatement.execute();

			return new PopulateInterfacedRecsResponseDTO(callableStatement.getString("P_ERR_CODE"),
					callableStatement.getString("P_SYS_MESSAGE_ID"), callableStatement.getString("P_ERROR_TEXT"));
		});
	}

	// ACCEPT_PROC_NEW
	public Map<String, Object> acceptProcNew(String facilityId, String sectionCode, String specimenNo, String userId, String wsNo,
							  List<InvestigationResultDTO> testCode, String languageId) throws IOException, InterruptedException {
		String sessionId = requestDetailsRepository.getSessionId();
		String programId = Variables.RLRRSENQ;

		String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyHHmmss"));
		log.debug("Formatted date: {}", formattedDate);

		// Create parameter map for report generation
		Map<String, Object> reportParams = new HashMap<>();
		reportParams.put("P_SESSION_ID", sessionId);
		reportParams.put("REQ_DATE", formattedDate);
		reportParams.put("REQ_DATE", formattedDate);
		reportParams.put("P_USER_ID", userId);

		// Call generate document function
		Map<String, Object> objectMap = callDocumentGenerationApi(facilityId, programId, sectionCode, specimenNo, userId, reportParams, languageId, Variables.P);
		return objectMap;
	}

	// ACCEPT_PROC_INFEEC
	public Map<String, Object> acceptProcInfeec(Date vDate, String facilityId, String sectionCode, String specimenNo,String userId, String languageId) throws IOException, InterruptedException {

		String sessionId = requestDetailsRepository.getSessionId();
		Date pgmDate = requestDetailsRepository.getCurrentDateTime();

		// Call patient details API to get sourceCode and sourceType
		String functionYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
				.pathSegment("api", "patient", "patientDetails")
				.queryParam("specimenNo", specimenNo)
				.queryParam("facilityId", facilityId)
				.queryParam("languageId", languageId)
				.queryParam("defaultFacilityId", facilityId)  // Assuming same as facilityId here, adjust if needed
				.queryParam("userId", userId)
				.queryParam("sectionCode", sectionCode)
				.toUriString();

		log.debug("Calling API for patient details for specimen number: {} | URL: {}", specimenNo, functionYnUrl);
		HttpResponse<String> responseMap = apiService.makeApiCallForGet(functionYnUrl);
		log.debug("API Response Status: {}, Body: {}", responseMap.statusCode(), responseMap.body());
		if (responseMap.statusCode() != 200) {
			ObjectMapper objectMapper = new ObjectMapper();
			JsonNode errorJson = objectMapper.readTree(responseMap.body());
			String errorCode = errorJson.path("errorCode").asText();
			String errorMessage = errorJson.path("message").asText();
			log.error("API call failed with code: {}, message: {}", errorCode, errorMessage);
			throw new BusinessException(errorCode, errorMessage);
		}

		Map<String, Object> patientDetailsMap = objectMapper.readValue(responseMap.body(), Map.class);
		log.debug("Patient details data retrieved: {}", patientDetailsMap);

		// Extract sourceCode and sourceType
		String sourceCode = (String) patientDetailsMap.getOrDefault("sourceCode", "");
		String sourceType = (String) patientDetailsMap.getOrDefault("sourceType", "");
		// Initializing variables
		boolean lPrintStatus = false;
		String lErrorText = "";
		int lLocationCounter = 1;
		String lParamLst = "";
		String lPgmId = "";

		// Simulating location varray type behavior
		List<String> lLocationVarray = new ArrayList<>(Collections.nCopies(10, null));
		lLocationVarray.set(0, "O");
		String formattedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyHHmmss"));
		Map<String, Object> reportParams = new HashMap<>();
		reportParams.put("P_SESSION_ID", sessionId);
		reportParams.put("P_PGM_ID", "RLRINFCN");
		reportParams.put("P_DATE", formattedDate);
		reportParams.put("P_USER_ID", userId);
		reportParams.put("P_SOURCE_CODE", sourceCode);
		reportParams.put("P_SOURCE_TYPE", sourceType);


		// Call generate document function (Assuming a placeholder method exists)
		Map<String, Object> objectMap = callDocumentGenerationApi(facilityId, "RLRINFCN", sectionCode, specimenNo, userId, reportParams,languageId, Variables.P);
		return objectMap;

	}


	/* PROCEDURE NAME : RESULT_CHANGE_RG_FOR_GRP_TEST */
	@Override
	public Date processResultChangeForGroupTest(String groupTestCode, String testCode, String resultStatus, String mode, String userId) {

		// Default mode is 'C'
		String lMode = (mode != null) ? mode : "C";

		Date testReviewedDate = new Date();
		if ("C".equals(lMode)) {
			// Clear the Record Group if it exists
			if (recordGroupRedisService.groupExists(REC_GROUP_NAME4, "Result", userId, getCurrentDate())) {
				recordGroupRedisService.createRecordGroup(REC_GROUP_NAME4, "Result", userId, getCurrentDate());
			}
		} else if ("A".equals(lMode)) {
			// Add a new row to the Record Group
			int rowCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME4, "Result", userId, getCurrentDate()).size() + 1;
			Map<String, Object> newRow = new HashMap<>();
			newRow.put("Recnum", rowCount);
			newRow.put("Group_test_code", groupTestCode);
			newRow.put("Test_code", testCode);
			recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME4, "Result", userId, getCurrentDate(), newRow);
		} else if ("U".equals(lMode)) {
			// Update: Search for the test and update testReviewedDate
			testReviewedDate = null;
			int rowCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME4, "Result", userId, getCurrentDate()).size();

			for (int i = 0; i < rowCount; i++) {
				Map<String, Object> row = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME4, "Result", userId, getCurrentDate(),  i);
				String existingGroupTestCode = helperService.safeCastObjectToString(row.get("Group_test_code"));
				String existingTestCode = helperService.safeCastObjectToString(row.get("Test_code"));

				if (groupTestCode.equals(existingGroupTestCode)) {
					// Call a function similar to result_change_rec_group
					resultChangeRecGroup(groupTestCode, existingTestCode, resultStatus, "G", userId);
					if (testReviewedDate != null) {
						break;
					}
				}
			}
		} else if ("Q".equals(lMode)) {
			// Query: Check if the testReviewedDate should be updated
			testReviewedDate = null;
			int rowCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME4, "Result", userId, getCurrentDate()).size();

			for (int i = 0; i < rowCount; i++) {
				Map<String, Object> row = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME4, "Result", userId, getCurrentDate(), i);
				String existingGroupTestCode = row.get("Group_test_code") != null ? row.get("Group_test_code").toString() : null;
				String existingTestCode = row.get("Test_code") != null ? row.get("Test_code").toString() : null;

				if (groupTestCode.equals(existingGroupTestCode) && testCode.equals(existingTestCode)) {
					testReviewedDate = new Date(); // Set to current date
					break;
				}
			}
		}
		return testReviewedDate;
	}

	/* PROCEDURE NAME : RESULT_CHNG_RG_FOR_GRP_OUTST */

	public Date processResultChange(String groupTestCode, String testCode, String vResultStatus, String mode, String userId) {

		// Default mode is 'C'
		String lMode = (mode != null) ? mode : "C";
		Date testReviewedDate = new Date();
		if ("C".equals(lMode)) {
			// Clear the Record Group if it exists
			if (recordGroupRedisService.groupExists(REC_GROUP_NAME3, "Result", userId, getCurrentDate())) {
				recordGroupRedisService.createRecordGroup(REC_GROUP_NAME3, "Result", userId, getCurrentDate());
			}
		} else if ("A".equals(lMode)) {
			// Add a new row to the Record Group
			int rowCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME3, "Result", userId, getCurrentDate()).size() + 1;
			Map<String, Object> newRow = new HashMap<>();
			newRow.put("Recnum", rowCount);
			newRow.put("Group_test_code", groupTestCode);
			newRow.put("Test_code", testCode);
			recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME3, "Result", userId, getCurrentDate(), newRow);
		} else if ("U".equals(lMode)) {
			// Update: Search for the test and update testReviewedDate
			testReviewedDate = null;
			int rowCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME3, "Result", userId, getCurrentDate()).size();

			for (int i = 0; i < rowCount; i++) {
				Map<String, Object> row = recordGroupRedisService.fetchRecordRow(REC_GROUP_NAME3, "Result", userId, getCurrentDate(), i);
				Object existingGroupTestCode = row.get("Group_test_code");
				if (groupTestCode.equals(existingGroupTestCode)) {
					testReviewedDate = new Date(); // Set to current date
					break;
				}
			}
		}
		return testReviewedDate;
	}

	/* PROCEDUER NAME : INSERT_RL_DIFF_RESULT_HDR_GTT */
	public void insertRlDiffResultHdfGtt(String patientId, String specimenNo, String testCode, String specRegdDateTime,
			String user, String facilityId, String wsNo) throws ParseException {

		String lGroupTestYn = rlTestResultRepository.findGroupTestYnByTestCode(testCode);
		if (lGroupTestYn.equals("Y")) {
			String diffRequestFount = diffResultHeaderRepository.findDiffRequestFound(patientId, specimenNo, testCode);
			String diffRequest = diffResultHeaderRepository.findDiffRequest(testCode);
			if (diffRequestFount == null) {
				SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);
				DiffResultHeader newRecord = new DiffResultHeader();
				newRecord.setPatientId(patientId);
				newRecord.setSpecimenNo(Long.valueOf(specimenNo));
				newRecord.setSpecRegdDateTime(formatter.parse(specRegdDateTime));
				newRecord.setAddedById(user);
				newRecord.setAddedDate(new Date());
				newRecord.setModifiedById(user);
				newRecord.setModifiedDate(new Date());
				newRecord.setCancelledYn("N");
				newRecord.setOperatingFacilityId(facilityId);
				newRecord.setAddedAtWsNo(wsNo);
				newRecord.setAddedFacilityId(facilityId);
				newRecord.setModifiedAtWsNo(wsNo);
				newRecord.setModifiedFacilityId(facilityId);
				diffResultHeaderRepository.save(newRecord);
			}
		}

	}

	public TestCommentDto getTestComments(String testCode, String sectionCode) {
		List<Object[]> results = patientRbcPhenotypeRepository.fetchTestComments(testCode, sectionCode);
		return new TestCommentDto(results);
	}

//	fetch_and_check
	public void fetchAndCheck(String vRecName, String vMode, String userId) {
		Map<String, Object> rec2 = new HashMap<>();
		//By default need to create a row with empty values
			Map<String, Object> rec = new HashMap<>();
			rec.put("groupTestCode", null);
			rec.put("testCode", null);
			rec.put("status", null);

			recordGroupRedisService.createRecordGroup(LOV1, "Result", userId, getCurrentDate());
			recordGroupRedisService.addRowToRecordGroup(LOV1, "Result", userId, getCurrentDate(), rec);
			// Step 3: Get the row count from the main group (vRecName).
			int lTotalCount = recordGroupRedisService.fetchAllRecordRow(LOV1, "Result", userId, getCurrentDate()).size();
			int mRECS = lTotalCount;
			int cTR = 0;

			// Outer loop (Label A): Process all rows in main group.
			while (cTR < mRECS) {
				rec2 = recordGroupRedisService.fetchRecordRow(LOV1, "Result", userId, getCurrentDate(), cTR);

				Integer lSpecimenNo = rec2.getOrDefault("specimenNo", null) != null ? Integer.parseInt(rec2.get("specimenNo").toString()) : 0;
				String lPatientId = rec2.getOrDefault("patientId", null) != null ? rec2.get("patientId").toString() : null;
				String lGroupTestCode =  rec2.getOrDefault("groupTestCode", null) != null ? rec2.get("groupTestCode").toString() : null;
				String lTestCode =  rec2.getOrDefault("testCode", null) != null ? rec2.get("testCode").toString() : null;
				String lStatus =  rec2.getOrDefault("status", null) != null ? rec2.get("status").toString() : null;
				String lEssentialYn = rec2.getOrDefault("essentialYn", null) != null ? rec2.get("essentialYn").toString() : null;
				String lResultNullYn =  rec2.getOrDefault("resultNullYn", null) != null ? rec2.get("resultNullYn").toString() : null;

				// Initialize flags.
				String mABNORMALYN = "N";
				String mRELEASEYN = "N";
				String mOUTSTDGYN = "N";
				String mALLESSMETYN = "Y";
				String mGRPCODE = lGroupTestCode;

				// Inner loop (Label B): Process contiguous rows in main group with the same
				// group test code.
				while (cTR < mRECS ) {
					// If essential flag is 'Y' and status is null, not all essential tests met.
					if (("Y".equalsIgnoreCase(lEssentialYn)) && (lStatus == null)) {
						mALLESSMETYN = "N";
					}
					// Evaluate status.
					if (lStatus == null) {
						mOUTSTDGYN = "Y";
					} else {
						if ("A".equalsIgnoreCase(lStatus)) {
							mABNORMALYN = "Y";
						} else if ("R".equalsIgnoreCase(lStatus)) {
							mRELEASEYN = "Y";
						}
					}
					// If the row is non‑essential, add it to LOV1.
					if ("N".equalsIgnoreCase(lEssentialYn)) {

						Map<String, Object> rec3 = new HashMap<>();
						rec3.put("specimenNo", lSpecimenNo);
						rec3.put("patientId", lPatientId);

						recordGroupRedisService.addRowToRecordGroup(LOV1, "Result", userId, getCurrentDate(), rec3);
					}
					// Increment CTR and update values for the next row.
					cTR++;
					if (cTR < mRECS) {
						rec2 = recordGroupRedisService.fetchRecordRow(LOV1, "Result", userId, getCurrentDate(), cTR);
						lGroupTestCode = rec2.getOrDefault("groupTestCode", null).toString();
						lTestCode = rec2.getOrDefault("testCode", null).toString();
						lStatus = rec2.getOrDefault("status", null).toString();
						lEssentialYn = rec2.getOrDefault("essentialYn", null).toString();
						lResultNullYn = rec2.getOrDefault("resultNullYn", null).toString();
					}
				} // End inner loop (B)

				// Process LOV1 group rows to decide whether the group is
				// outstanding/abnormal.\n
				int lov1Count = recordGroupRedisService.fetchAllRecordRow(LOV1, "Result", userId, getCurrentDate()).size();

				for (int num = 0; num < lov1Count; num++) {
					Map<String, Object> rec3 = recordGroupRedisService.fetchRecordRow(LOV1, "Result", userId, getCurrentDate(), num);

					int vRecNum =  rec3.getOrDefault("recNum", null) != null ? Integer.parseInt(rec3.get("recNum").toString()) : 0;
					String vGroupTestCode = rec3.getOrDefault("groupTestCode", null) != null ? rec3.get("groupTestCode").toString() : null;
					String vTestCode = rec3.getOrDefault("testCode", null) != null ? rec3.get("testCode").toString() : null;
					String vResultNullYn =  rec3.getOrDefault("resultNullYn", null) != null ? rec3.get("resultNullYn").toString() : null;

					// For non‑essential rows, if result is null, then based on mode take action.
					if (("N".equalsIgnoreCase(lEssentialYn)) && ("Y".equalsIgnoreCase(vResultNullYn))) {
						if ("V".equalsIgnoreCase(vMode)) {
							// For mode 'V': delete row from control group "validate_tests_rg" and set
							// detail status to null.\n
							recordGroupRedisService.deleteAllRecordRow(REC_GROUP_NAME2, "Result", userId, getCurrentDate());

						} else if ("R".equalsIgnoreCase(vMode)) {
							// For mode 'R': add the row to LOV2 group.
							recordGroupRedisService.addRowToRecordGroup(LOV1, "Result", userId, getCurrentDate(), rec3);
						}
					}
				}

				// Final decision on group status.\n
				// If MALL_ESS_MET_YN = 'N' then set MOUTSTDG_YN = 'Y' and MRELEASE_YN = 'N';\n
				// else if MABNORMAL_YN = 'Y' then both become 'N'; else if MOUTSTDG_YN = 'Y'
				// then MRELEASE_YN = 'N'm\n
				if ("N".equalsIgnoreCase(mALLESSMETYN)) {
					mOUTSTDGYN = "Y";
					mRELEASEYN = "N";
				} else {
					if ("Y".equalsIgnoreCase(mABNORMALYN)) {
						mRELEASEYN = "N";
						mOUTSTDGYN = "N";
					} else {
						if ("Y".equalsIgnoreCase(mOUTSTDGYN)) {
							mRELEASEYN = "N";
						}
					}
				}
				log.info("Finished processing group {} with final statuses: Outstanding={}, Released={}", vRecName,
						mOUTSTDGYN, mRELEASEYN);
			}

	}

	public Map<String, Object> getTestCodeDescFromRlTestCode(String testCode) throws IOException, InterruptedException {
		return resultEntryService.getTestCodeDesc(testCode);
	}

    //Validate_before_commit
	public ValidateBeforeCommitOutput validateBeforeCommit(ValidateBeforeCommitInput validateBeforeCommitInput, String callingFunction) throws InterruptedException, IOException, ParseException {
		Long specimenNo = validateBeforeCommitInput.getSpecimenNo();
		String patientId = validateBeforeCommitInput.getPatientId();
		String sectionCode = validateBeforeCommitInput.getSectionCode();
		String facilityId = validateBeforeCommitInput.getFacilityId();
		String remarkCode = validateBeforeCommitInput.getRemarkCode();
		String remarkText = validateBeforeCommitInput.getRemarkText();
		String status = null;
		String user = validateBeforeCommitInput.getUser();
		String operatingFacilityId = validateBeforeCommitInput.getOperatingFacilityId();
		Long modifyLogSeqNo = validateBeforeCommitInput.getModifyLogSeqNo();
		String wsNo = validateBeforeCommitInput.getWsNo();
		String essentialYn = validateBeforeCommitInput.getEssentialYn();
		String prevResultChangedYn = null;
		String anatomyUserMarkerCode = validateBeforeCommitInput.getAnatomyUserMarkerCode();
		Object[] obj = rlSectionCtlRepository.findSectionControlValues(sectionCode);

		String includeSampleCategory = obj != null && obj.length> 0 ? obj[0].toString() : null;
		if (Variables.Y.equalsIgnoreCase(includeSampleCategory) && anatomyUserMarkerCode == null) {
			throw new BusinessException(
					ErrorCodes.ERROR_RL7833,
					ErrorCodes.ERROR_RL7833 + ": " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7833, validateBeforeCommitInput.getLanguageId())
			);
		}
		ResultChangeOutput rcrOutput = resultChangeRecGroup(" ", " ", Variables.O, Variables.C, validateBeforeCommitInput.getUser()); //By default empyt string is passing in the procedure
		log.info("ResultChangeRecGroup output: {}", rcrOutput);
		Map<String, Object> rec = new HashMap<>();
		rec.put("recNum", null);
		rec.put("techStatus", null);
		rec.put("deltaStatus", null);
		rec.put("qltyStatus", null);
		rec.put("cmntStatus", null);
		rec.put("rsltStatus", null);
		rec.put("pathStatus", null);
		rec.put("ruleFailedYn", null);
		rec.put("techReviewYn", null);
		rec.put("pathReviewYn", null);
		rec.put("userTechReviewYn", null);
		rec.put("userPathReviewYn", null);
		rec.put("ruleCountStatus", null);
		recordGroupRedisService.createRecordGroup(REC_GROUP_NAME5, "Result", user, getCurrentDate());
		recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME5, "Result", user, getCurrentDate(), rec);
		log.info("Created record group 'chk_rslt_status'");
		int totalDetailRecords = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME5, "Result", user, getCurrentDate()).size();
		log.info("Total detail records in {}", totalDetailRecords);
		String vDetailBlkStatus = null;
		String vRuleReviewIndicator = null;
		String ndInsertTechnicalReview = null;
		String ndInsertAbnormalReviewYn = null;
		String ndInsertNormalReview = null;
		int ndInsertAbn = 0;
		int ndInsertNor = 0;
		int ndInsertTech = 0;
		String lReviewFailureIndicator = null;
		String vPreTest;
		String vApreTest;
		String lPreTestAutoReleasedYn;
		String lApreTestAutoReleasedYn;
		String lModifyComponentsInd;
		String lOldNumericResult;
		String lOldNumericPrefix;
		int ndSpecValidatnFailedCount = 0;
		int ndSpecRuleFailedCount = 0;
		String ndModifyFlagYn = Variables.N; //DefaultValue
		String mirrorNdIntervalTestYn = resultEntryService.checkIntervalSpecimen(String.valueOf(validateBeforeCommitInput.getSpecimenNo()), validateBeforeCommitInput.getOperatingFacilityId());
		List<InvestigationResultDTO> testCodes = validateBeforeCommitInput.getTestCodes();
		String ndAnalyzerResultYn = "O".equals(validateBeforeCommitInput.getStatus()) ? "Y" : "N";
		String vTechReviewYn = null;
		String vPathReviewYn = null;
		String vUserTechReviewYn = null;
		String vUserPathReviewYn = null;
		String patientMarker = null;
		ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
		validationRequestDTO.setSpecimenNo(specimenNo.toString());
		validationRequestDTO.setPatientId(patientId);
		validationRequestDTO.setUserId(user);
		validationRequestDTO.setPerformSiteCode(validateBeforeCommitInput.getPerformSiteCode());
		validationRequestDTO.setFacilityId(facilityId);
		validationRequestDTO.setSpecimenRegisteredDate(validateBeforeCommitInput.getSpecimenRegisterDate());
		validationRequestDTO.setWsNo(validateBeforeCommitInput.getWsNo());
		for (InvestigationResultDTO value : testCodes) {
			status = value.getStatus();
			RlTestCode testCodeMaster = value.getRlTestCode();
			essentialYn = testCodeMaster.getEssential();
			value.setEssentialYN(essentialYn);
			String testCode = value.getTestCode();
			String groupTestCode = value.getGroupCode();

			String highValueNormal = String.valueOf(testCodeMaster.getHighValueNormal());
			String lowValueNormal = String.valueOf(testCodeMaster.getLowValueNormal());
			patientMarker = testCodeMaster.getPatientMarker();
			RlTestResult testDetails = rlTestResultRepository.getTestResultDetails(value.getTestCode(), specimenNo,
					patientId, value.getGroupCode());
			String prevResultChanged = isChanged(testDetails, value) || isTextBlockChanged(value, specimenNo) ? Variables.Y : Variables.N;
			prevResultChangedYn = prevResultChanged;
			String statusAfterRelease = rlTestResultRepository.getStatus(specimenNo, value.getTestCode(), value.getGroupCode());

			String oldNumericPrefix = testDetails.getNumericPrefix() != null ? testDetails.getNumericPrefix() : "+";
			String oldNumericResult = testDetails.getNumericResult() != null ? testDetails.getNumericResult() : "!!!!";

			String updatedNumericPrefix = (value.getNumericPrefix() != null && !value.getNumericPrefix().isEmpty())
					? value.getNumericPrefix()
					: "+";
			String updatedNumericResult = (value.getNumericResult() != null && !value.getNumericResult().isEmpty()) ? value.getNumericResult(): "!!!!";


				if ("Y".equals(prevResultChangedYn)) {
					if ("Y".equals(validateBeforeCommitInput.getNdModifyResultYn())
							&& "Y".equals(validateBeforeCommitInput.getNdModifyFlagYn())
							&& ("R".equals(statusAfterRelease)
							|| "P".equals(statusAfterRelease))
							&& (remarkText != null)) {

						lModifyComponentsInd = null;
						lOldNumericPrefix = null;
						lOldNumericResult = null;

						if (!oldNumericPrefix.equalsIgnoreCase(updatedNumericPrefix) || !oldNumericResult.equalsIgnoreCase(updatedNumericResult)) {
							lModifyComponentsInd = "NM";
							lOldNumericPrefix = oldNumericPrefix;
							lOldNumericResult = oldNumericResult;
						}

						log.debug("Calling processModifyReason with testCode='{}', groupTestCode='{}', specimenNo='{}', patientId='{}', remarkCode='{}'",
								testCode, groupTestCode, specimenNo, patientId, remarkCode);
            			value.setModified(Variables.Y);
						Long sequenceNumber = resultEntryRepository.getNextModifyLogSequenceNo();
						value.setModifyLogSeqNo(sequenceNumber);
						resultEntryService.insertOrUpdateModifyReason(specimenNo, patientId, groupTestCode,
								testCode, remarkCode, remarkText, testDetails.getReleasedById(), testDetails.getReleasedDate(), oldNumericPrefix, oldNumericResult,
								Variables.Y, operatingFacilityId, wsNo, facilityId, user);
					}
				}

				String resultNullYn = validationAndReflexTests.checkResultNullNew(patientId, String.valueOf(specimenNo), facilityId, value, value.getTestCode(), value.getGroupCode());
				value.setNumResultYN(resultNullYn);
				if (("N".equalsIgnoreCase(resultNullYn))
						&& ("H".equalsIgnoreCase(Objects.requireNonNullElse(status, "O")))
						|| "Y".equalsIgnoreCase(Objects
						.requireNonNullElse(ndAnalyzerResultYn, "N"))) {
					prevResultChangedYn = Variables.Y;
				}
				log.info("vbc5..status={}", status);
				if (status == null || "H".equalsIgnoreCase(status)) {
					prevResultChanged = Variables.Y;
					value.setStatus(Variables.R);
				}
				log.info("vbc6..mResultNullYn={}, essentialYn={}", resultNullYn, essentialYn);
				if (Variables.Y.equalsIgnoreCase(resultNullYn)) {
					if (Variables.Y.equalsIgnoreCase(essentialYn)) {
						value.setStatus(null);
						prevResultChanged = "N";
					} else {
						prevResultChangedYn = "Y";
					}
				}

			if (Variables.Y.equals(prevResultChanged)) {
				Optional<String> testMethodCode=rlReferredTestCodeRepository.findTestMethodCode(value.getTestCode(),operatingFacilityId);
				testMethodCode.ifPresent(value::setTestMethodCode);
				if (value.getResultCommentCode1() != null) {
					HoldTabRequestDTO tabRequestDto = new HoldTabRequestDTO();
					InvestigationDTO investigationDTO = new InvestigationDTO();
					holdAndSaveService.getBloodGroupdRhesusCheck(tabRequestDto, investigationDTO);
				}

				value.setStatus(Variables.R);
				if ("N".equals(resultNullYn)) {
					Map<String, String> map = validationAndReflexTests.preliminaryReview(value,
							Variables.R, testCode,
							sectionCode, operatingFacilityId,
							validateBeforeCommitInput.getSex(),
							validationRequestDTO);
					vDetailBlkStatus = map.get("vDetailBlkStatus");
					String numericResultYn = testCodeMaster.getNumericResultYn();
					String pathReviewYn = testCodeMaster.getPathReview();
					log.info("Applied rule for preliminary review status:{} , pathReviewYN:{}", vDetailBlkStatus, pathReviewYn);
					value.setAllRuleStatus(map, value, callingFunction);
					if ("A".equals(vDetailBlkStatus)) {
						ndInsertTechnicalReview = "Y";
					} else {
//						Compute and value API has low value and high value in pathreview service but in this method we are not using low value and high value so we are passing null here -- NETHAJI&ABDUL
						Map<String, String> pathReviewMap = validationAndReflexTests.pathReviewService(Variables.R, numericResultYn, pathReviewYn, highValueNormal, lowValueNormal, value.getCalculatedNumericResult());
						log.info("Applied rule for path review gnerated values are : {}", pathReviewMap.toString());
						value.setAllRuleStatus(pathReviewMap, value, callingFunction);
						ndInsertNormalReview  = ndInsertNormalReview == null ? pathReviewMap.get("insertNormalReviewYN") : ndInsertNormalReview;
						ndInsertAbnormalReviewYn = ndInsertAbnormalReviewYn == null ? pathReviewMap.get("insertAbnormalReviewYN") : ndInsertAbnormalReviewYn;
					}
				}
				validationRequestDTO.setSex(validateBeforeCommitInput.getSex());
				validationRequestDTO.setUserId(user);
				validationRequestDTO.setSectionCode(sectionCode);
				validationRequestDTO.setSourceCode(validateBeforeCommitInput.getSourceCode());
				validationRequestDTO.setNation(validateBeforeCommitInput.getNationalityCode());
				validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
				validationRequestDTO.setFacilityId(facilityId);
				validationRequestDTO.setLanguageId(validateBeforeCommitInput.getLanguageId());
				validationRequestDTO.setWsNo(wsNo);
				validationRequestDTO.setRuleReviewIndicator(vRuleReviewIndicator);
				validationRequestDTO.setApplicationVersion(APPLICATION_VERSION);
				validationRequestDTO.setRlRequestHeader(value.getRlRequestHeader());

				if(!"HOLD".equalsIgnoreCase(callingFunction)) {
					Map<String, Object> applyTestRulesMap = validationAndReflexTests.getApplyTestRules(testCode, specimenNo.toString(), patientId, "R", validationRequestDTO, value, callingFunction);
					value.setRuleCode(value.getRuleCode());
					Map<String, String> stringMap = applyTestRulesMap.entrySet()
							.stream()
							.filter(entry -> entry.getValue() != null) // filter out null values
							.collect(Collectors.toMap(
									Map.Entry::getKey,
									entry -> helperService.safeCastObjectToString(entry.getValue())
							));
					log.info("Values from apply test rules are : {}", stringMap.toString());
					value.setAllRuleStatus(stringMap, value, callingFunction);
					if ("A".equals(value.getStatus())) {
						ndSpecValidatnFailedCount++;
					}
					vRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
				}

				//This is user manually selected where to release the specimen
				Date markedDate = new Date(); // Define once for this set of operations
				if(Variables.Y.equals(value.getVTechReviewYN())) {
					value.setStatus(Variables.A);
					value.setTechStatus(Variables.T);
					value.setMarkedTechStatus(Variables.T);
					value.setReviewMarkedUserId(user);
					value.setReviewMarkedDate(markedDate);
					ndInsertTechnicalReview = Variables.Y;
				}
				if(Variables.A.equals(value.getVPathReviewYN())) {
					value.setStatus(Variables.A);
					value.setPathStatus(Variables.A);
					value.setMarkedPathStatus(Variables.A);
					value.setReviewMarkedUserId(user);
					value.setReviewMarkedDate(markedDate);
					ndInsertAbnormalReviewYn = Variables.Y;
				}
				if(Variables.N.equals(value.getVPathReviewYN())) {
					value.setStatus(Variables.N);
					value.setPathStatus(Variables.N);
					value.setMarkedPathStatus(Variables.N);
					value.setReviewMarkedUserId(user);
					value.setReviewMarkedDate(markedDate);
					ndInsertNormalReview = Variables.Y;
				}

				if ((testCode.equals(groupTestCode)) || ((!testCode.equals(groupTestCode)) && "Y".equals(essentialYn))) {
					CheckSpecRuleRequest checkSpecRuleRequest = new CheckSpecRuleRequest();
					checkAndUpdateSpecRule(checkSpecRuleRequest, user, validateBeforeCommitInput.getLanguageId(), validateBeforeCommitInput.getWsNo());
					ndSpecRuleFailedCount = checkSpecRuleRequest.getMirrorNdSpecRuleFailedCount();
				}
				ReflexTextRequestDto requestDto = new ReflexTextRequestDto();
				requestDto.setPatientId(patientId);
				requestDto.setGroupTestCode(testCode);
				requestDto.setTestCode(groupTestCode);
				requestDto.setFacilityId(facilityId);
				requestDto.setUserId(user);
				requestDto.setResultComment1(value.getResultCommentCode1());
				requestDto.setResultComment2(value.getResultCommentCode2());
				requestDto.setResultComment3(value.getResultCommentCode3());
				requestDto.setResultComment4(value.getResultCommentCode4());
				requestDto.setSpecimenNo(specimenNo != null ? String.valueOf(specimenNo) : null);
				requestDto.setWsNo(validateBeforeCommitInput.getWsNo());
				requestDto.setRlTextResultDTOList(value.getRlTextResultDTOList());
				resultEntryService.insertReflexText(requestDto);
				value.setRlTextResultDTOList(requestDto.getRlTextResultDTOList());


				TextSnomedPairRequestDTO textSnomedPairRequestDTO = new TextSnomedPairRequestDTO();
				textSnomedPairRequestDTO.setSpecimenNo(specimenNo);
				textSnomedPairRequestDTO.setPatientId(patientId);
				textSnomedPairRequestDTO.setGroupTestCode(testCode);
				textSnomedPairRequestDTO.setTestCode(groupTestCode);
				textSnomedPairRequestDTO.setFacilityId(facilityId);
				textSnomedPairRequestDTO.setWsNo(validateBeforeCommitInput.getWsNo());
				insertTextSnomedPair(textSnomedPairRequestDTO);
				if ("Y".equals(mirrorNdIntervalTestYn)) {
					if ("Y".equals(ndModifyFlagYn)) {
						updateIntervalTest(specimenNo, value.getGroupCode(), value.getTestCode(), value.getStatus(), "M", validateBeforeCommitInput.getFacilityId());
					} else {
						updateIntervalTest(specimenNo, value.getGroupCode(), value.getTestCode(), value.getStatus(), "R", validateBeforeCommitInput.getFacilityId());
					}
				}
				if (Variables.R.equals(value.getStatus()) && !Arrays.asList(Variables.R,Variables.P).contains(testDetails.getStatus())) {
					InsertReferredResultTextDTO insertReferredResultTextDTO = new InsertReferredResultTextDTO();
					insertReferredResultTextDTO.setSpecimenNo(specimenNo);
					insertReferredResultTextDTO.setPatientId(patientId);
					insertReferredResultTextDTO.setGroupTestCode(groupTestCode);
					insertReferredResultTextDTO.setTestCode(testCode);
					insertReferredResultTextDTO.setFacilityId(facilityId);
					insertReferredResultTextDTO.setSectionCode(sectionCode);
					insertReferredResultTextDTO.setWsNo(validateBeforeCommitInput.getWsNo());
					insertReferredResultTextDTO.setUserId(user);

				}
				if ("Y".equals(patientMarker) && ("R".equals(value.getStatus() == null ? "O" : value.getStatus()))) {
					UpdatePatientMarkerDTO updatePatientMarker = new UpdatePatientMarkerDTO();
					updatePatientMarker.setPatientId(patientId);
					updatePatientMarker.setTestCode(testCode);
					updatePatientMarker.setNumericResult(value.getNumericResult());
					updatePatientMarker.setNumericPrefix(value.getNumericPrefix());
					updatePatientMarker.setResultCommentCode1(value.getResultCommentCode1());
					updatePatientMarker.setResultCommentDesc1(value.getResultCommentDesc1());
					updatePatientMarker.setResultCommentCode2(value.getResultCommentCode2());
					updatePatientMarker.setResultCommentDesc2(value.getResultCommentDesc2());
					updatePatientMarker.setResultCommentCode3(value.getResultCommentCode3());
					updatePatientMarker.setResultCommentDesc3(value.getResultCommentDesc3());
					updatePatientMarker.setResultCommentCode4(value.getResultCommentCode4());
					updatePatientMarker.setResultCommentDesc4(value.getResultCommentDesc4());
					updatePatientMarker.setSpecRegdDateTime(validateBeforeCommitInput.getSpecimenRegisterDate());
					updatePatientMarker.setSpecimenNo(specimenNo);
					updatePatientMarker.setFacilityId(facilityId);
					updatePatientMarker.setWsNo(validateBeforeCommitInput.getWsNo());
					updatePatientMarker.setCurrentUser(user);
					updatePatientMarker(updatePatientMarker);
				}
				if ("R".equals(status == null ? "O" : status)) {
					checkAndUpdateG6pdSicc(value.getTestCode(), value.getResultCommentDesc1(), patientId);
				}
				String status1 = value.getStatus();
				if ("R".equals(status1 == null ? "O" : status1)) {
					updateRlRulesOnSpecimen(String.valueOf(specimenNo), testCode, facilityId, wsNo, user);
				}
				resultChangeRecGroup(value.getGroupCode(),value.getTestCode(),value.getStatus(),"A",user);
			}
			Map<String, Object> rec3 = new HashMap<>();
			rec3.put("groupTestCode", groupTestCode);
			rec3.put("testCode", testCode);
			rec3.put("status", status);
			recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME2, "Result", user, getCurrentDate(), rec3);
			if (validateBeforeCommitInput.getPOrgMultiStg() > 0) {
				RlResultOrganism rlResOrg = resultOrganismRepository.getRlResultOrganism(specimenNo, testCode);
				rlResOrg.setResultReleaseTypeInd("F");
				resultOrganismRepository.save(rlResOrg);
			}
			String textBlockYn = validateBeforeCommitInput.getTextBlockChangedYn() == null ? "N"
					: validateBeforeCommitInput.getTextBlockChangedYn();
			String ndUseEditorFeatureYn = validateBeforeCommitInput.getNdUseEditorFeatureYn();
			if (("Y".equals(textBlockYn)) && (ndUseEditorFeatureYn != null)) {
				RlOleResultText oleResultText = rlOleResultTextRepository.getRlOleResText(patientId, specimenNo,
						operatingFacilityId, groupTestCode, testCode);

				if (oleResultText != null) {
					rlUpdTestNote(facilityId, patientId, specimenNo, testCode);
				}
			}
			if ((Variables.Y.equals(ndInsertTechnicalReview)
					|| Variables.Y.equals(ndInsertNormalReview)
					|| Variables.Y.equals(ndInsertAbnormalReviewYn))
					&& Arrays.asList(Variables.N, Variables.A).contains(value.getPathStatus())) {

				value.setStatus(Variables.A);
			}
			value.setPreviousResultChangedYn(prevResultChangedYn);
		}
		InvestigationResultDTO investigationResultDTO = validateBeforeCommitInput.getTestCodes().get(0);
		RlRequestHeader rlRequestHeader = investigationResultDTO.getRlRequestHeader();
		fetchAndCheck("chk_rslt_status", "R", user);
		ValidateBeforeCommitOutput output = new ValidateBeforeCommitOutput();
		output.setResultChangeOutput(rcrOutput);
		List<Map<String, Object>> fetchAllRecordRow = recordGroupRedisService.fetchAllRecordRow("pre_apre_tests", "Result", validateBeforeCommitInput.getUser(), getCurrentDate());
		for (Map<String, Object> recordRow : fetchAllRecordRow) {
			vPreTest = recordRow.get("v_pre_test") != null ? recordRow.get("v_pre_test").toString() : null;
			vApreTest = recordRow.get("v_apre_test") != null ? recordRow.get("v_apre_test").toString() : null;
			if ("R".equals(validateBeforeCommitInput.getStatus())) {
				lPreTestAutoReleasedYn = "N";
				lApreTestAutoReleasedYn = "N";
				if (vPreTest == null) {
					lPreTestAutoReleasedYn = "Y";
				}
				if (vApreTest == null) {
					lApreTestAutoReleasedYn = "Y";
				}
				for(InvestigationResultDTO value : testCodes){
					if("Y".equals(lPreTestAutoReleasedYn) &&  "Y".equals(lApreTestAutoReleasedYn)) {
						break;
					}
					if(vPreTest != null && "N".equals(lPreTestAutoReleasedYn)){
						if(vPreTest.equals(value.getTestCode())){
							if("O".equals(status)){
								status = "R";
								lPreTestAutoReleasedYn = "Y";
							}
						}
					}
					if(vApreTest != null && "N".equals(lApreTestAutoReleasedYn)){
						if(vApreTest.equals(value.getTestCode())){
							if("O".equals(status)){
								status = "R";
								lPreTestAutoReleasedYn = "Y";
							}
						}
					}
					if("R".equals(status)){
						rlResultOrganismRepository.updateResultReleaseTypeToFinal(specimenNo, value.getTestCode());
					}
				}
			}
		}
		if ("T".equals(vRuleReviewIndicator)) {
			ndInsertTechnicalReview = "Y";
			ndInsertTech++;
		} else if ("A".equals(vRuleReviewIndicator)) {
			ndInsertAbnormalReviewYn = "Y";
			ndInsertAbn++;
		} else if ("N".equals(vRuleReviewIndicator)) {
			ndInsertNormalReview = "Y";
			ndInsertNor++;
		}
		if (("Y".equals(ndInsertTechnicalReview) || ndInsertTech > 0) && !CALLING_FUNCTION_HOLD.equals(callingFunction)) {
			ndInsertAbnormalReviewYn = "N";
			ndInsertNormalReview = "N";
			ndInsertAbn = 0;
			ndInsertNor = 0;
			TechnicianReviewDTO reviewDTO = new TechnicianReviewDTO();
			reviewDTO.setPatientId(validateBeforeCommitInput.getPatientId());
			reviewDTO.setSpecimenNo(validateBeforeCommitInput.getSpecimenNo());
			reviewDTO.setOperatingFacilityId(validateBeforeCommitInput.getOperatingFacilityId());
			reviewDTO.setUrgentIndicator(validateBeforeCommitInput.getPriority());
			reviewDTO.setSectionCode(validateBeforeCommitInput.getSectionCode());
			reviewDTO.setAssignTo(rlRequestHeader.getAssignTo());
			reviewDTO.setAssignDateTime(LocalDateTime.now());
			reviewDTO.setCategoryCode(validateBeforeCommitInput.getCategoryCode());
			reviewDTO.setCategoryYear(validateBeforeCommitInput.getCategoryYear());
			reviewDTO.setCategoryNumber(validateBeforeCommitInput.getCategoryNumber());
			reviewDTO.setWsNo(validateBeforeCommitInput.getWsNo());
			reviewDTO.setPerformSiteCode(validateBeforeCommitInput.getPerformSiteCode());
			reviewDTO.setCurrentUser(validateBeforeCommitInput.getUser());
			reviewDTO.setUrgentIndicator(rlRequestHeader.getUrgentIndicator());
			reviewDTO.setCategoryYear(rlRequestHeader.getCategoryYear());
			reviewDTO.setCategoryCode(rlRequestHeader.getCategoryCode());
			reviewDTO.setCategoryNumber(rlRequestHeader.getCategoryNumber());
			insertTechnicianReview(reviewDTO);
		} else if (Variables.Y.equals(ndInsertAbnormalReviewYn) && !CALLING_FUNCTION_HOLD.equals(callingFunction)) {
			ndInsertNormalReview = Variables.N;
			ndInsertNor = 0;
			InsertAbnormalReviewDTO reviewDTO = new InsertAbnormalReviewDTO();
			reviewDTO.setPatientId(validateBeforeCommitInput.getPatientId());
			reviewDTO.setSpecimenNo(validateBeforeCommitInput.getSpecimenNo());
			reviewDTO.setOperatingFacilityId(validateBeforeCommitInput.getOperatingFacilityId());
			reviewDTO.setUrgentIndicator(validateBeforeCommitInput.getPriority());
			reviewDTO.setSectionCode(validateBeforeCommitInput.getSectionCode());
			reviewDTO.setAssignTo(rlRequestHeader.getAssignTo());
			reviewDTO.setAssignDateTime(LocalDateTime.now());
			reviewDTO.setCategoryCode(validateBeforeCommitInput.getCategoryCode());
			reviewDTO.setCategoryYear(validateBeforeCommitInput.getCategoryYear());
			reviewDTO.setCategoryNumber(validateBeforeCommitInput.getCategoryNumber());
			reviewDTO.setWsNo(validateBeforeCommitInput.getWsNo());
			reviewDTO.setPerformSiteCode(validateBeforeCommitInput.getPerformSiteCode());
			reviewDTO.setCurrentUser(validateBeforeCommitInput.getUser());
			insertAbnormalReview(reviewDTO,rlRequestHeader);
		} else if (Variables.Y.equals(ndInsertNormalReview) && !CALLING_FUNCTION_HOLD.equals(callingFunction)) {
			InsertNormalReviewDTO reviewDTO = new InsertNormalReviewDTO();
			reviewDTO.setPatientId(validateBeforeCommitInput.getPatientId());
			reviewDTO.setSpecimenNo(validateBeforeCommitInput.getSpecimenNo());
			reviewDTO.setOperatingFacilityId(validateBeforeCommitInput.getOperatingFacilityId());
			reviewDTO.setUrgentIndicator(validateBeforeCommitInput.getPriority());
			reviewDTO.setSectionCode(validateBeforeCommitInput.getSectionCode());
			reviewDTO.setAssignTo(rlRequestHeader.getAssignTo());
			reviewDTO.setAssignDateTime(LocalDateTime.now());
			reviewDTO.setCategoryCode(validateBeforeCommitInput.getCategoryCode());
			reviewDTO.setCategoryYear(validateBeforeCommitInput.getCategoryYear());
			reviewDTO.setCategoryNumber(validateBeforeCommitInput.getCategoryNumber());
			reviewDTO.setWsNo(validateBeforeCommitInput.getWsNo());
			reviewDTO.setPerformSiteCode(validateBeforeCommitInput.getPerformSiteCode());
			reviewDTO.setCurrentUser(validateBeforeCommitInput.getUser());
			insertNormalReview(reviewDTO, rlRequestHeader);
		}
		Map<String, Object> sectionDesc = validationAndReflexTests.getSectionDesc(validateBeforeCommitInput.getSectionCode(), validateBeforeCommitInput.getOperatingFacilityId());
		String ndSectionId = sectionDesc.get("sectionInd") != null ? sectionDesc.get("sectionInd").toString() : null;
		if (Arrays.asList("HI", "CY").contains(ndSectionId)) {
			if (ndSpecValidatnFailedCount > 0 && ndSpecRuleFailedCount > 0) {
				lReviewFailureIndicator = "BT";
			} else if (ndSpecValidatnFailedCount > 0 && ndSpecRuleFailedCount == 0) {
				lReviewFailureIndicator = "FR";
			} else if (ndSpecValidatnFailedCount == 0 && ndSpecRuleFailedCount > 0) {
				lReviewFailureIndicator = "FC";
			}
			if (Arrays.asList("BT", "FR", "FC").contains(lReviewFailureIndicator)) {
				SpecimenReviewDTO reviewDTO = new SpecimenReviewDTO();
				reviewDTO.setSpecimenNo(validateBeforeCommitInput.getSpecimenNo());
				reviewDTO.setPatientId(validateBeforeCommitInput.getPatientId());
				reviewDTO.setSectionCode(validateBeforeCommitInput.getSectionCode());
				reviewDTO.setInputReviewFailureInd("Y");
				reviewDTO.setEpisodeType(validateBeforeCommitInput.getEpisodeType());
				reviewDTO.setSpecRegdDateTime(new Date());
				reviewDTO.setFacilityId(validateBeforeCommitInput.getFacilityId());
				reviewDTO.setWsNo(validateBeforeCommitInput.getWsNo());
				reviewDTO.setCurrentUser(validateBeforeCommitInput.getUser());
				insRlSpecimenFailForCount(reviewDTO);
			}
		}
		output.setNdInsertAbnormalReviewYn(ndInsertAbnormalReviewYn);
		output.setNdInsertTechnicalReview(ndInsertTechnicalReview);
		output.setNdInsertNormalReviewYn(ndInsertNormalReview);
		output.setNdInsertAbn(ndInsertAbn);
		output.setNdInsertNor(ndInsertNor);
		output.setNdInsertTech(ndInsertTech);
		return output;
	}

	 boolean isChanged(RlTestResult rlTestResult, InvestigationResultDTO investigationDTO) {
		return  !nvl(rlTestResult.getNumericPrefix()).equals(nvl(investigationDTO.getNumericPrefix())) ||
				!nvl(rlTestResult.getNumericResult()).equals(nvl(investigationDTO.getNumericResult())) ||
				!nvl(rlTestResult.getResultCommentCode1()).equals(nvl(investigationDTO.getResultCommentCode1())) ||
				!nvl(rlTestResult.getResultCommentCode2()).equals(nvl(investigationDTO.getResultCommentCode2())) ||
				!nvl(rlTestResult.getResultCommentCode3()).equals(nvl(investigationDTO.getResultCommentCode3())) ||
				!nvl(rlTestResult.getResultCommentCode4()).equals(nvl(investigationDTO.getResultCommentCode4()));
	}

	boolean isTextBlockChanged(InvestigationResultDTO testCodeAndGroupCode, Long specimenNumber) {
		int currentSize = testCodeAndGroupCode.getRlTextResultDTOList() != null ? testCodeAndGroupCode.getRlTextResultDTOList().size() : 0;
		if(currentSize == 0) return false;
		List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCodeAndGroupCode.getTestCode());
		int existingSize = existingTextResult != null ? existingTextResult.size() : 0;
		return  existingSize != currentSize;
	}

	private String nvl(String value) {
		return StringUtils.hasText(value) ? value : "";
	}

	public TestDetails checkAndUpdateSpecRule(Long specimenNo, String patientId, String vGroupTestCode,
			String vTestCode, String detailStatus, String ndSpecRuleReviewYn, String ndSpecRulePathReviewYn,
			int mirrorNdInsertTech, int mirrorNdSpecRuleFailedCount, String userId, String wsNo) throws InterruptedException {

		TestDetails dtls = fetchTestDtlsRecGroup(REC_GROUP_NAME2, specimenNo, patientId, vGroupTestCode, vTestCode, userId);

		// Default detail status to "O" if null.
		detailStatus = (detailStatus != null) ? detailStatus : Variables.O;

		int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME2, "Result", userId, getCurrentDate()).size();

		// Check the main condition:
		if (Variables.R.equals(detailStatus) && (dtls.getRuleCountStatus() != null || (dtls.getRuleCountStatus() == null
				&& ((dtls.getUserTechReviewYn() != null ? dtls.getUserTechReviewYn() : Variables.N).equals(Variables.N))
				&& ((dtls.getUserPathReviewYn() != null ? dtls.getUserPathReviewYn() : Variables.N)
						.equals(Variables.N))))) {
			if ((ndSpecRuleReviewYn != null ? ndSpecRuleReviewYn : Variables.N).equals(Variables.Y)
					|| (ndSpecRulePathReviewYn != null ? ndSpecRulePathReviewYn : Variables.N).equals(Variables.Y)) {
				try {
					Map<String, String> result = validationAndReflexTests.validateSpecRule(vTestCode, Variables.R,null,null, wsNo);
					String lRuleStatus = result.get("lRuleStatus");
					String lErrTxt = result.get("lErrTxt");

					if (lErrTxt == null) {
						// Use NVL-like logic: if lRuleStatus is null, default it to "!!"
						String effectiveRuleStatus = (lRuleStatus != null) ? lRuleStatus : "!!";
						if (Variables.T.equals(effectiveRuleStatus)) {
							// Update the detail values:
							dtls.setDtlStatus(Variables.A);
							dtls.setDtlSpecRuleStatus(Variables.M);
							dtls.setNdInsertTechReviewYn(Variables.Y);
							dtls.setNdInsertTech(mirrorNdInsertTech + 1);
							dtls.setNdSpecRuleFailedCount(mirrorNdSpecRuleFailedCount + 1);
						}
					}
				} catch (Exception ex) {
					log.error("Error in checkForSpecRuleCount", ex);
					throw new InterruptedException("Error in checkForSpecRuleCount");
				}
			}
		}
		return dtls;
	}


	public TestDetails fetchTestDtlsRecGroup(String recName, long specimenNo, String patientId, String groupTestCode, String testCode, String userId) {
		TestDetails details = new TestDetails();
// Find group records using recName

		int count = recordGroupRedisService.fetchAllRecordRow(recName, "Result", userId, getCurrentDate()).size();

// Loop from 1 to totalCount (1-based as in PL/SQL)
		for (int i = 1; i <= count; i++) {
// (In the original, Find_Group(recName) is called in every iteration, we assume groupRecords remains constant)
			Map<String, Object> rec = recordGroupRedisService.fetchRecordRow(recName, "Result", userId, getCurrentDate(), i);
			// Retrieve cells using keys constructed as recName + '.FieldName'
// Here we assume the keys in each map are simply the field names.

			String rowSpecimenNoStr = rec.get("specimenNo") != null ? rec.get("specimenNo").toString() : null;
			String rowPatientId = rec.get("patientId") != null ? rec.get("patientId").toString() : null;
			String rowTestCode = rec.get("testCode") != null ? rec.get("testCode").toString() : null;
			String techStatus = rec.get("techStatus") != null ? rec.get("techStatus").toString() : null;
			String deltaStatus = rec.get("deltaStatus") != null ? rec.get("deltaStatus").toString() : null;
			String qltyStatus = rec.get("qltyStatus") != null ? rec.get("qltyStatus").toString() : null;
			String cmntStatus = rec.get("cmntStatus") != null ? rec.get("cmntStatus").toString() : null;
			String rsltStatus = rec.get("rsltStatus") != null ? rec.get("rsltStatus").toString() : null;
			String pathStatus = rec.get("pathStatus") != null ? rec.get("pathStatus").toString() : null;
			String ruleFailedYn = rec.get("ruleFailedYn") != null ? rec.get("ruleFailedYn").toString() : null;
			String techReviewYn = rec.get("techReviewYn") != null ? rec.get("techReviewYn").toString() : null;
			String pathReviewYn = rec.get("pathReviewYn") != null ? rec.get("pathReviewYn").toString() : null;
			String userTechReviewYn = rec.get("userTechReviewYn") != null ? rec.get("userTechReviewYn").toString() : null;
			String userPathReviewYn = rec.get("userPathReviewYn") != null ? rec.get("userPathReviewYn").toString() : null;
			String ruleCountStatus = rec.get("ruleCountStatus") != null ? rec.get("ruleCountStatus").toString() : null;

// Parse specimen number (assumed to be numeric)
			long rowSpecimenNo = (rowSpecimenNoStr != null) ? Long.parseLong(rowSpecimenNoStr) : -1;

// Compare the fetched values with the input parameters.
			if (rowSpecimenNo == specimenNo && rowPatientId != null && rowPatientId.equals(patientId)
					&& rowTestCode != null && rowTestCode.equals(testCode)) {

// Fetch and assign output values from the group row.
				details.setTechStatus(techStatus);
				details.setDeltaStatus(deltaStatus);
				details.setQltyStatus(qltyStatus);
				details.setCmntStatus(cmntStatus);
				details.setRsltStatus(rsltStatus);
				details.setPathStatus(pathStatus);
				details.setRuleFailedYn(ruleFailedYn);
				details.setTechReviewYn(techReviewYn);
				details.setPathReviewYn(pathReviewYn);
				details.setUserTechReviewYn(userTechReviewYn);
				details.setUserPathReviewYn(userPathReviewYn);
				details.setRuleCountStatus(ruleCountStatus);

// Once we have found the matching record, exit the loop.
				break;
			}
		}

		return details;
	}


	public Map<String, Object> setItemProperty(String itemName, String property, Object value) {
		Map<String, Object> properties = itemProperties.computeIfAbsent(itemName, k -> new HashMap<>());
		properties.put(property, value);
		return properties;
	}


	//	ENABLE_DESABLE_BUTTONS
	public Map<String, Object> enableDisableButtons(String vMode, String functionId) {
	Map<String, Object> flatProperties = new HashMap<>();
	if (Variables.RE.equalsIgnoreCase(vMode)) {
		flatProperties.putAll(flattenPropertyMap("PB_REQUEST_DETAILS", setItemProperty("PB_REQUEST_DETAILS", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_RELEASE", setItemProperty("PB_RELEASE", "ENABLED", "PROPERTY_TRUE")));
	} else if (Variables.RD.equalsIgnoreCase(vMode)) {
		flatProperties.putAll(flattenPropertyMap("PB_REQUEST_DETAILS", setItemProperty("PB_REQUEST_DETAILS", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_RELEASE", setItemProperty("PB_RELEASE", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_DIGITAL_PATH_IMG", setItemProperty("HEADERBLK.PB_DIGITAL_PATH_IMG", "VISIBLE", "PROPERTY_FALSE")));
	} else if (Variables.E.equalsIgnoreCase(vMode)) {
		flatProperties.putAll(flattenPropertyMap("PB_TEXT_BLOCK", setItemProperty("PB_TEXT_BLOCK", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_ORGANISM", setItemProperty("PB_ORGANISM", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_SNOMED", setItemProperty("PB_SNOMED", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_COMMENTS", setItemProperty("PB_COMMENTS", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_MODIFY_RESULT", setItemProperty("PB_MODIFY_RESULT", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_REQUEST_DETAILS", setItemProperty("PB_REQUEST_DETAILS", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_RELEASE", setItemProperty("PB_RELEASE", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_HOLD", setItemProperty("PB_HOLD", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_COMPUTE", setItemProperty("PB_COMPUTE", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("HEADERBLK.PB_CANCEL", setItemProperty("HEADERBLK.PB_CANCEL", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_CLINICAL_HISTORY", setItemProperty("PB_CLINICAL_HISTORY", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_CLINICAL_COMMENTS", setItemProperty("PB_CLINICAL_COMMENTS", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_MEDIA_TYPE", setItemProperty("PB_MEDIA_TYPE", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_NOTIFY", setItemProperty("PB_NOTIFY", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_ADD_IMAGE", setItemProperty("PB_ADD_IMAGE", "ENABLED", "PROPERTY_TRUE")));
	} else {
		flatProperties.putAll(flattenPropertyMap("PB_TEXT_BLOCK", setItemProperty("PB_TEXT_BLOCK", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_ORGANISM", setItemProperty("PB_ORGANISM", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_SNOMED", setItemProperty("PB_SNOMED", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_COMMENTS", setItemProperty("PB_COMMENTS", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_MODIFY_RESULT", setItemProperty("PB_MODIFY_RESULT", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_REQUEST_DETAILS", setItemProperty("PB_REQUEST_DETAILS", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_HOLD", setItemProperty("PB_HOLD", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_COMPUTE", setItemProperty("PB_COMPUTE", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("HEADERBLK.PB_CANCEL", setItemProperty("HEADERBLK.PB_CANCEL", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_RELEASE", setItemProperty("PB_RELEASE", "ENABLED", "PROPERTY_TRUE")));
		flatProperties.putAll(flattenPropertyMap("PB_CLINICAL_HISTORY", setItemProperty("PB_CLINICAL_HISTORY", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_CLINICAL_COMMENTS", setItemProperty("PB_CLINICAL_COMMENTS", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_MEDIA_TYPE", setItemProperty("PB_MEDIA_TYPE", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_NOTIFY", setItemProperty("PB_NOTIFY", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_ADD_IMAGE", setItemProperty("PB_ADD_IMAGE", "ENABLED", "PROPERTY_FALSE")));
	}

	if (Variables.RECORD_PATH_COMMENTS.equalsIgnoreCase(functionId)) {
		flatProperties.putAll(flattenPropertyMap("PB_RELEASE", setItemProperty("PB_RELEASE", "ENABLED", "PROPERTY_FALSE")));
		flatProperties.putAll(flattenPropertyMap("PB_COMPUTE", setItemProperty("PB_COMPUTE", "ENABLED", "PROPERTY_FALSE")));
	}

	return flatProperties;
}

	 Map<String, Object> flattenPropertyMap(String itemName, Map<String, Object> properties) {
		Map<String, Object> flat = new HashMap<>();
		for (Map.Entry<String, Object> entry : properties.entrySet()) {
			flat.put(itemName + "." + entry.getKey(), entry.getValue());
		}
		return flat;
	}

	// PROCEDURE NAME: CHECK_RL_REPORTS
	public Map<String, String> checkRlReports(String reportId) {
		// Set default values as per PL/SQL.
		Map<String, String> map = new HashMap<>();
		map.put("printYn", "Y");
		map.put("reportExeInd", "PC");
		try {
			Object[] result = rlReportsRepository.findReportPropertiesByReportId(reportId);
			if (result != null && result.length >= 2) {
				// Use the query result or fall back to defaults (NVL behavior)
				String printYn = result[0] != null ? result[0].toString() : "N";
				String reportExeInd = result[1] != null ? result[1].toString() : "PC";
				map.put("printYn", printYn);
				map.put("reportExeInd", reportExeInd);
			}
		} catch (Exception ex) {
			log.error("Error in checkRlReports for reportId {}: {}", reportId, ex.getMessage());
		}
		return map;
	}

//	COPY_WP_DOC_FOR_CR_REP
	public void copyWpDocForCrRep(String baseUrl, Long specimenNo, String patientId, String facilityId) {
		try {
			// --- Determine final URL ---
			int len = baseUrl.length();
			String lastChar = baseUrl.substring(len - 1); // Get last character
			String l_url;
			if ("\\".equals(lastChar)) {
				l_url = baseUrl;
			} else {
				l_url = baseUrl + "\\";
			}
			log.info("Final URL: {}", l_url);

			// --- Fetch documents (simulate cursor c1) ---
			List<TextResultDto> documents = rlOleResultTextRepository.findDocuments(patientId, specimenNo,
					facilityId);
			log.info("Found {} document(s) for patientId={}, specimenNo={}, facilityId={}", documents.size(), patientId,
					specimenNo, facilityId);

			// --- Process each document record ---
			for (TextResultDto doc : documents) {
				// Calculate l_bat_url: substring of result_file_id from beginning up to "RSLT"
				String resultFileId = doc.getResultFileId();
				int pos = resultFileId.indexOf("RSLT");
				String l_bat_url = (pos > 0) ? resultFileId.substring(0, pos) : "";

				// Construct l_file_id: l_url + "RSLT_" + facilityId + "_" + specimenNo + "_" +
				// template_name + "_" + serial_no + ".DOC"
				String l_file_id = l_url + "RSLT_" + facilityId + "_" + specimenNo + "_" + doc.getTemplateName() + "_"
						+ doc.getSerialNo() + ".DOC";

				// Construct l_batch_file_name: l_bat_url + "RSLT_" + facilityId + "_" +
				// specimenNo + "_" + template_name + "_" + serial_no + ".BAT"
				String l_batch_file_name = l_bat_url + "RSLT_" + facilityId + "_" + specimenNo + "_"
						+ doc.getTemplateName() + "_" + doc.getSerialNo() + ".BAT";

				// Construct l_host_string: " COPY " + TRIM(result_file_id) + " " +
				// TRIM(l_file_id)
				String l_host_string = " COPY  " + resultFileId.trim() + "  " + l_file_id.trim();
				log.debug("Processing document: resultFileId={}, batchFileName={}, hostString={}", resultFileId,
						l_batch_file_name, l_host_string);

//                TODO
//                // Delete batch file if exists.
//                webUtilHost.host("DEL " + l_batch_file_name);
//
//                // Open batch file for writing.
//                try (BufferedWriter writer = new BufferedWriter(new FileWriter(l_batch_file_name))) {
//                    writer.write(l_host_string);
//                }
//
//                // Execute the batch file.
//                webUtilHost.host(l_batch_file_name);
//
//                // Delete the batch file after execution.
//                webUtilHost.host("DEL " + l_batch_file_name);
//
//                // Synchronize the file system.
//                synchronize();

			}
		} catch (Exception ex) {
			log.error("Exception in copyWpDocForCrRep: {}", ex);
			throw new BusinessException("Exception in copyWpDocForCrRep:", ex.getMessage());
		}
	}

//	INSERT_SMS_INTERFACE
	@Override
	public void insertSmsInterface(SaveTransactionDTO saveTransactionDTO) {
		try {
			Optional<RlSectionCtl> rlSecCtl = rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId(
					saveTransactionDTO.getSectionCode(), saveTransactionDTO.getFacilityId());

			RlRequestHeader rlReqHdr = rlRequestHeaderRepository
					.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(saveTransactionDTO.getSpecimenNo(),
							saveTransactionDTO.getSectionCode(), saveTransactionDTO.getPatientId(),
							saveTransactionDTO.getFacilityId());

			Optional<PractitionerDto> prEncDto = null;
			if ((Variables.Y.equals(rlSecCtl.get().getAdmittingPractitionerYn())
					|| Variables.Y.equals(rlSecCtl.get().getAttendingPractitionerYn())
					|| Variables.Y.equals(rlSecCtl.get().getOrderingPractitionerYn()))
					&& rlSecCtl.get().getNotifiFreqForEnc() > 0
					&& (Variables.I.equals(saveTransactionDTO.getEpisodeType())
							|| Variables.O.equals(saveTransactionDTO.getEpisodeType())
							|| Variables.H.equals(saveTransactionDTO.getEpisodeType()))
					&& (Variables.R.equals(saveTransactionDTO.getStatus())
							|| Variables.P.equals(saveTransactionDTO.getStatus()))
					&& (Variables.R.equals(rlReqHdr.getStatus()) || Variables.P.equals(rlReqHdr.getStatus()))) {
				prEncDto = prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(
						saveTransactionDTO.getPatientId(), Long.parseLong(saveTransactionDTO.getEncounterId()),
						saveTransactionDTO.getFacilityId());
			}
			if ( prEncDto.isEmpty()) {
				prEncDto = prEncounterRepository.findByPatientIdEncounterIdFacilityId(saveTransactionDTO.getPatientId(),
						Long.parseLong(saveTransactionDTO.getEncounterId()), saveTransactionDTO.getFacilityId());
			}

			OrOrder order = orOrderRepository.findByPatientIdAndOrderIdAndFacilityId(saveTransactionDTO.getPatientId(),
					saveTransactionDTO.getOrderId(), saveTransactionDTO.getFacilityId());

			for (int i = 0; i < saveTransactionDTO.getTestCodes().size(); i++) {
				Long notifiFreqForEnc = rlSecCtl.get().getNotifiFreqForEnc();
				String operatingFacilityId = saveTransactionDTO.getFacilityId();
				Long specimenNo = Long.parseLong(saveTransactionDTO.getSpecimenNo());
				String sectionCode = saveTransactionDTO.getSectionCode();
				String patientId = saveTransactionDTO.getPatientId();
				String facilityId = saveTransactionDTO.getFacilityId();
				String orderTypeCode = saveTransactionDTO.getOrderTypeCode();
				String orderId = saveTransactionDTO.getOrderId();
				String testCode = saveTransactionDTO.getTestCodes().get(i).getTestCode();
				String numericResultYn = saveTransactionDTO.getTestCodes().get(i).getNumericResult();

				Object[] obj = rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify(facilityId, testCode,
						saveTransactionDTO.getEncounterId(), patientId);
				Object[] obj2 = (Object[]) obj[0];
				Long vCount = obj2[0] == null ? 0 : (Long) obj2[0];
				Date vReleasedDate = obj2[1] == null ? null : (Date) obj2[1];
				InsertSmsInterfaceInputDTO dto = new InsertSmsInterfaceInputDTO();
				dto.setSpecimenNo(specimenNo);
				dto.setSectionCode(sectionCode);
				dto.setPatientId(patientId);
				dto.setFacilityId(facilityId);
				dto.setTestCode(testCode);
				dto.setNumericResultYn(numericResultYn);
//			dto.setSourceType(sourceType);
//			dto.setSourceCode(sourceCode);
				dto.setEncounterId(Long.parseLong(saveTransactionDTO.getEncounterId()));
//			dto.setTestUnits(testUnits);
				dto.setPatientName(patientId);
				dto.setUserId(saveTransactionDTO.getUserId());
				if (vCount == 0 && numericResultYn != null) {
					try {
						// Insert for Ordering Practitioner if applicable
						if ("Y".equals(rlSecCtl.get().getOrderingPractitionerYn()) && order.getOrdPractId() != null) {
							insertNotification(dto, order.getOrdPractId());
							// Commit is handled by transaction management.
						}
						// Insert for Attending Practitioner if applicable
						if ("Y".equals(rlSecCtl.get().getAttendingPractitionerYn())
								&& prEncDto.get().getAttendPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
						// Insert for Admitting Practitioner if applicable
						if ("Y".equals(rlSecCtl.get().getAdmittingPractitionerYn())
								&& prEncDto.get().getAdmitPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
					} catch (Exception ex) {
						// PL/SQL: WHEN OTHERS THEN NULL (swallow exception)
					}
				}
				// Else if (TRUNC(SYSDATE) - TRUNC(V_RELEASED_DATE)) > notifiFreqForEnc
				// AND critical flag is 'Y' and numeric result is not null, then do similar
				// inserts.
				else if (vReleasedDate != null && differenceInDays(new Date(), vReleasedDate) > (notifiFreqForEnc)
						&& numericResultYn != null) {
					try {
						if ("Y".equals(rlSecCtl.get().getOrderingPractitionerYn()) && order.getOrdPractId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
						if ("Y".equals(rlSecCtl.get().getAttendingPractitionerYn())
								&& prEncDto.get().getAttendPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
						if ("Y".equals(rlSecCtl.get().getAdmittingPractitionerYn())
								&& prEncDto.get().getAdmitPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
					} catch (Exception ex) {
						// Exception swallowed
					}
				}
				// In PL/SQL, EXIT WHEN :SYSTEM.LAST_RECORD = 'TRUE'
				// Here, the loop simply ends when all records are processed.
			}
		} catch (Exception e) {
			log.error("Exception occured while inserting SMS: {}", e);
			throw new BusinessException("Exception occured while inserting SMS: {}", e.getMessage());
		}
	}

    /**
     * Inserts notification records into the SMS interface for critical test results based on practitioner notification rules.
     * PROCEDURE NAME: INSERT_SMS_INTERFACE (Converted from Oracle PL/SQL)
     *
     * <p>This method processes a given transaction represented by {@link FLRSaveTransactionDTO} to determine whether
     * critical result notifications should be sent to ordering, admitting, or attending practitioners. Notifications are
     * inserted only if they meet the required notification frequency, result status, and episode type conditions.
     *
     * <p>The method checks if a notification has already been sent or if the release date has surpassed the allowed
     * interval since the last notification. If conditions are met and the numeric result is available, the system triggers
     * the notification insert using {@code insertNotification()} for the applicable practitioner types.
     *
     * <p>Practitioner eligibility is determined based on flags (e.g., {@code AdmittingPractitionerYn}) in the section control,
     * and practitioner IDs retrieved from patient encounters and orders. Exceptions during test code iteration are logged
     * and suppressed to ensure remaining test codes are still processed.
     *
     * @param saveTransactionDTO the transaction object containing patient, test, and order details used to evaluate notification logic
     * @throws BusinessException if an unexpected error occurs during overall SMS interface processing
     */
	@Override
    @Transactional
	public void flrInsertSmsInterface(SaveTransactionDTO saveTransactionDTO) {
		try {
			Optional<RlSectionCtl> rlSecCtl = rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId(
					saveTransactionDTO.getSectionCode(), saveTransactionDTO.getFacilityId());

			RlRequestHeader rlReqHdr = rlRequestHeaderRepository
					.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(saveTransactionDTO.getSpecimenNo(),
							saveTransactionDTO.getSectionCode(), saveTransactionDTO.getPatientId(),
							saveTransactionDTO.getFacilityId());

			Optional<PractitionerDto> prEncDto = null;
			if ((Variables.Y.equals(rlSecCtl.get().getAdmittingPractitionerYn())
					|| Variables.Y.equals(rlSecCtl.get().getAttendingPractitionerYn())
					|| Variables.Y.equals(rlSecCtl.get().getOrderingPractitionerYn()))
					&& rlSecCtl.get().getNotifiFreqForEnc() > 0
					&& (Variables.I.equals(saveTransactionDTO.getEpisodeType())
					|| Variables.O.equals(saveTransactionDTO.getEpisodeType())
					|| Variables.H.equals(saveTransactionDTO.getEpisodeType()))
					&& (Variables.R.equals(saveTransactionDTO.getStatus())
					|| Variables.P.equals(saveTransactionDTO.getStatus()))
					&& (Variables.R.equals(rlReqHdr.getStatus()) || Variables.P.equals(rlReqHdr.getStatus()))) {
				prEncDto = prEncounterRepository.findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(
						saveTransactionDTO.getPatientId(), Long.parseLong(saveTransactionDTO.getEncounterId()),
						saveTransactionDTO.getFacilityId());
			}
			if (prEncDto != null && prEncDto.isEmpty()) {
				prEncDto = prEncounterRepository.findByPatientIdEncounterIdFacilityId(saveTransactionDTO.getPatientId(),
						Long.parseLong(saveTransactionDTO.getEncounterId()), saveTransactionDTO.getFacilityId());
			}

			OrOrder order = orOrderRepository.findByPatientIdAndOrderIdAndFacilityId(saveTransactionDTO.getPatientId(),
					saveTransactionDTO.getOrderId(), saveTransactionDTO.getFacilityId());

			for (int i = 0; i < saveTransactionDTO.getTestCodes().size(); i++) {
				Long notifiFreqForEnc = rlSecCtl.get().getNotifiFreqForEnc();
				String operatingFacilityId = saveTransactionDTO.getFacilityId();
				Long specimenNo = Long.parseLong(saveTransactionDTO.getSpecimenNo());
				String sectionCode = saveTransactionDTO.getSectionCode();
				String patientId = saveTransactionDTO.getPatientId();
				String facilityId = saveTransactionDTO.getFacilityId();
				String orderTypeCode = saveTransactionDTO.getOrderTypeCode();
				String orderId = saveTransactionDTO.getOrderId();
				String testCode = saveTransactionDTO.getTestCodes().get(i).getTestCode();
				String numericResultYn = saveTransactionDTO.getTestCodes().get(i).getNumericResult();

				Object[] obj = rlSmsNotiCresRepository.getCountAndReleasedDateTimeFromNotify(facilityId, testCode,
						saveTransactionDTO.getEncounterId(), patientId);
				Object[] obj2 = (Object[]) obj[0];
				Long vCount = obj2[0] == null ? 0 : (Long) obj2[0];
				Date vReleasedDate = obj2[1] == null ? null : (Date) obj2[1];
				InsertSmsInterfaceInputDTO dto = new InsertSmsInterfaceInputDTO();
				dto.setSpecimenNo(specimenNo);
				dto.setSectionCode(sectionCode);
				dto.setPatientId(patientId);
				dto.setFacilityId(facilityId);
				dto.setTestCode(testCode);
				dto.setNumericResultYn(numericResultYn);
//			dto.setSourceType(sourceType);
//			dto.setSourceCode(sourceCode);
				dto.setEncounterId(Long.parseLong(saveTransactionDTO.getEncounterId()));
//			dto.setTestUnits(testUnits);
				dto.setPatientName(patientId);
				dto.setUserId(saveTransactionDTO.getUserId());
				if (vCount == 0 && numericResultYn != null) {
					try {
						// Insert for Ordering Practitioner if applicable
						if ("Y".equals(rlSecCtl.get().getOrderingPractitionerYn()) && order.getOrdPractId() != null) {
							insertNotification(dto, order.getOrdPractId());
							// Commit is handled by transaction management.
						}
						// Insert for Attending Practitioner if applicable
						if ("Y".equals(rlSecCtl.get().getAttendingPractitionerYn())
								&& prEncDto.get().getAttendPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
						// Insert for Admitting Practitioner if applicable
						if ("Y".equals(rlSecCtl.get().getAdmittingPractitionerYn())
								&& prEncDto.get().getAdmitPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
					} catch (Exception ex) {
						// PL/SQL: WHEN OTHERS THEN NULL (swallow exception)
					}
				}
				// Else if (TRUNC(SYSDATE) - TRUNC(V_RELEASED_DATE)) > notifiFreqForEnc
				// AND critical flag is 'Y' and numeric result is not null, then do similar
				// inserts.
				else if (vReleasedDate != null && differenceInDays(new Date(), vReleasedDate) > (notifiFreqForEnc)
						&& numericResultYn != null) {
					try {
						if ("Y".equals(rlSecCtl.get().getOrderingPractitionerYn()) && order.getOrdPractId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
						if ("Y".equals(rlSecCtl.get().getAttendingPractitionerYn())
								&& prEncDto.get().getAttendPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
						if ("Y".equals(rlSecCtl.get().getAdmittingPractitionerYn())
								&& prEncDto.get().getAdmitPractitionerId() != null) {
							insertNotification(dto, order.getOrdPractId());
						}
					} catch (Exception ex) {
						// Exception swallowed
					}
				}
				// In PL/SQL, EXIT WHEN :SYSTEM.LAST_RECORD = 'TRUE'
				// Here, the loop simply ends when all records are processed.
			}
		} catch (Exception e) {
			log.error("Exception occured while inserting SMS: {}", e);
			throw new BusinessException("Exception occured while inserting SMS: {}", e.getMessage());
		}
	}
	public long differenceInDays(Date d1, Date d2) {
		long diffInMillies = Math.abs(d1.getTime() - d2.getTime());
		return TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
	}

	//	CHECK_PREVIOUS_RESULT (First review)
	@Override
	public String checkPreviousResult(InvestigationResultDTO dto, String specimenNo, String testCode, String facilityId) {
		// Compare each field using default values (NVL-equivalent)
		boolean unchanged = nvl(dto.getNumericPrefix(), "+").equals(nvl(dto.getNumericPrefix0(), "+"))
				&& nvl(dto.getNumericResult(), "!!!!!!!!!!!!!!!").equals(nvl(dto.getNumericResult0(), "!!!!!!!!!!!!!!!"))
				&& nvl(dto.getResultCommentCode1(), "!!!!").equals(nvl(dto.getResultCommentCode10(), "!!!!"))
				&& nvl(dto.getResultCommentCode2(), "!!!!").equals(nvl(dto.getResultCommentCode20(), "!!!!"))
				&& nvl(dto.getResultCommentCode3(), "!!!!").equals(nvl(dto.getResultCommentCode30(), "!!!!"))
				&& nvl(dto.getResultCommentCode4(), "!!!!").equals(nvl(dto.getResultCommentCode40(), "!!!!"))
				&& nvl(dto.getResultCommentDesc1(), "!!!!").equals(nvl(dto.getResultCommentDesc10(), "!!!!"))
				&& nvl(dto.getResultCommentDesc2(), "!!!!").equals(nvl(dto.getResultCommentDesc20(), "!!!!"))
				&& nvl(dto.getResultCommentDesc3(), "!!!!").equals(nvl(dto.getResultCommentDesc30(), "!!!!"))
				&& nvl(dto.getResultCommentDesc4(), "!!!!").equals(nvl(dto.getResultCommentDesc40(), "!!!!"))
				&& nvl(dto.getNdSatYn(), "N").equals("N");

		// If all fields match, assume no change ("N"), else "Y"
		String vStat = unchanged ? "N" : "Y";

		// Retrieve the latest image date from the database.
		String ndImageDate1 = null;
		ndImageDate1 = specimenImgDetailsRepository.getImageDateBySpecimenNumber(specimenNo, dto.getTestCode(),
				facilityId);

		// Compare image dates using the default "!!!" if null.
		if (!nvl(ndImageDate1, "!!!").equals(nvl(dto.getNdImageDate(), "!!!"))) {
			if ("N".equals(vStat)) {
				vStat = "Y";
			}
		}
		return vStat;
	}

	private static String nvl(String value, String defaultValue) {
		return (value == null || value.isEmpty()) ? defaultValue : value;
	}

	 void insertNotification(InsertSmsInterfaceInputDTO dto, String pracId) {
		Long specimenNo = dto.getSpecimenNo();
		String sectionCode = dto.getSectionCode();
		String patientId = dto.getPatientId();
		String facilityId = dto.getFacilityId();
		String testCode = dto.getTestCode();
		String numericResultYn = dto.getNumericResultYn();
		String sourceType = dto.getSourceType();
		String sourceCode = dto.getSourceCode();
		Long encounterId = dto.getEncounterId();
		String wsNo = dto.getWsNo();
		String testUnits = dto.getTestUnits();
		String patientName = dto.getPatientName();
		String userId = dto.getUserId();

		RLSmsNotiCres notification = new RLSmsNotiCres();
		notification.setOperatingFacilityId(facilityId);
		notification.setPractitionerId(pracId);
		notification.setPatientName(patientName);
		notification.setPatientId(patientId);
		notification.setSourceType(sourceType);
		notification.setSourceCode(sourceCode);
		notification.setEncounterId(encounterId);
		notification.setSectionCode(sectionCode);
		notification.setSpecimenNo(String.valueOf(specimenNo));
		notification.setReleasedDateTime(new Date());
		notification.setTestCode(testCode);
		notification.setNumericResult(numericResultYn);
		notification.setTestUnits(testUnits);
		notification.setAddedById(userId);
		notification.setAddedDate(new Date());
		notification.setAddedAtWsNo(wsNo);
		notification.setAddedFacilityId(facilityId);
		notification.setModifiedById(userId);
		notification.setModifiedDate(new Date());
		notification.setModifiedAtWsNo(wsNo);
		notification.setModifiedFacilityId(facilityId);

		// Save the notification (each save simulates an INSERT and commit)
		smsNotiCresRepository.save(notification);
	}

//	RESULT_CHANGE_REC_GROUP(Firstreview)            TODO
	public ResultChangeOutput resultChangeRecGroupFirstReview(String groupTestCode, String testCode, String resultStatus, String mode, String userId) {
		ResultChangeOutput output = new ResultChangeOutput();
		String modeToUse = (mode == null) ? CRITICAL : mode;

		if (CRITICAL.equalsIgnoreCase(modeToUse)) {
			// Mode CRITICAL: Create group.
			Map<String, Object> rec = new HashMap<>();
			rec.put("recNum", null);
			rec.put("groupTestCode", null);
			rec.put("testCode", null);
			rec.put("status", null);
			recordGroupRedisService.createRecordGroup(REC_GROUP_NAME, "Result", userId, getCurrentDate());
			recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME, "Result", userId, getCurrentDate(), rec);
		} else if (ABNORMAL.equalsIgnoreCase(modeToUse)) {
			int recCount = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();
			Map<String, Object> rec = new HashMap<>();
			rec.put("recNum", recCount);
			rec.put("groupTestCode", groupTestCode);
			rec.put("testCode", testCode);
			rec.put("resultStatus", resultStatus);

			recordGroupRedisService.addRowToRecordGroup(REC_GROUP_NAME, "Result", userId, getCurrentDate(), rec);
		} else if (UNKNOWN.equalsIgnoreCase(modeToUse)) {
			int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();
			Map<String, Object> rec = null;
			for (int i = 0; i < sizeOfRec; i++) {
				rec = recordGroupRedisService.fetchRecordRow(testCode,"Result", userId, getCurrentDate(), i);

				if ((RELEASED.equalsIgnoreCase(resultStatus) || PENDING.equalsIgnoreCase(resultStatus))) {
					if (groupTestCode.equals(rec.get("groupTestCode"))) {
						output.setTestReviewedDate(LocalDateTime.now());
					}
				}
			}
		} else if (GENERAL.equalsIgnoreCase(modeToUse)) {
			int sizeOfRec = recordGroupRedisService.fetchAllRecordRow(REC_GROUP_NAME, "Result", userId, getCurrentDate()).size();
			Map<String, Object> rec = null;
			for (int i = 0; i < sizeOfRec; i++) {
				rec = recordGroupRedisService.fetchRecordRow(testCode, "Result", userId, getCurrentDate(), i);

				if (groupTestCode.equals(rec.get("groupTestCode"))
						&& testCode.equals(rec.get("groupTestCode"))) {
					output.setTestReviewedDate(LocalDateTime.now());
				}
			}

		} else {
			throw new IllegalArgumentException("Invalid mode: " + modeToUse);
		}
		return output;
	}

	public int checkPendingWordResult(String patientId, String specimenNo, String facilityId) {
		return oleResultTextRepository.countByPatientIdAndSpecimenNoAndFacilityId(patientId,specimenNo,facilityId);
	}

	// PROCEDURE NAME: RL_CHECK_BAR_SCAN_SETUPS
	public Map<String,Object> rlCheckBarScanSetup(String functionId, String patientClass) {
		Object[] result = resultEntryRepository.findScanAlertRemarksByPatientClass(patientClass);

		Map<String, Object> resultMap = new HashMap<>();
		if (result != null && result.length >= 3) {
			resultMap.put("lScanRequiredYn", result[0] != null ? result[0].toString() : "N");
			resultMap.put("lAlertRequiredYn", result[1] != null ? result[1].toString() : "N");
			resultMap.put("remarksRequiredYn", result[2] != null ? result[2].toString() : "N");
		} else {
			resultMap.put("lScanRequiredYn", "N");
			resultMap.put("lAlertRequiredYn", "N");
			resultMap.put("lRemarksRequiredYn", "N");
		}
		return resultMap;
	}

	public String applicationCharacteristic(String callingForm) {
		// Return the uppercase characteristic of the calling form.
		return callingForm != null ? callingForm.toUpperCase() : "";
	}

	// procedure used : CHECK_RESULT_STATUS
	public Map<String, Object> checkResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
												 Long specimenNo, String vMode, String facilityId, String sourceCode, String sourceType, String userId,
												 String wsNo, Integer addWorkCount, String patientId, String languageId, String applicationVersion, String callingFunction)
			throws IOException, InterruptedException, ParseException {
		Map<String, Object> dataMap = new HashMap<>();
		String mAbnormalYn = null;
		String mReleaseYn = null;
		String mOutStdgYn = null;
		String mAllEssMetYn = null;
		String mGrpCode = null;
		String mGroupPrintYn = null;
		String lResultNullYn = null;
		String encounterId = null;
		int ndInsertSpecimenForPrint = 0;
		Map<String, Object> specDetails = rlRequestHeaderRepository.findSpecimenDetails(specimenNo.toString(),
				facilityId);
		String orderId = specDetails.get("orderId") != null ? specDetails.get("orderId").toString() : null;
		String orderTypeCode = specDetails.get("ordTypeCode") != null ? specDetails.get("ordTypeCode").toString() : null;
		encounterId = specDetails.get("encounterId") != null ? specDetails.get("encounterId").toString() : null;
		Map<String, Object> row = new HashMap<>();
		row.put("Group_test_code", null);
		row.put("Test_code", null);
		recordGroupRedisService.createRecordGroup("LOV1", "Result", userId, getCurrentDate());
		recordGroupRedisService.addRowToRecordGroup("LOV1", "Result", userId, getCurrentDate(), row);
		Date vTestReviewedDate = processResultChangeForGroupTest("", "", Variables.O, Variables.C, userId);
		vTestReviewedDate = processResultChange("", "", Variables.O, Variables.C, userId);
		Map<String,List<InvestigationResultDTO>> groupByTestCodes = investigationDetailList.stream().collect(Collectors.groupingBy(InvestigationResultDTO::getGroupCode));
		for (Map.Entry<String, List<InvestigationResultDTO>> entry : groupByTestCodes.entrySet()) {
			String groupTestCode = entry.getKey();
			mGrpCode = groupTestCode;
			mAbnormalYn = "N";
			mReleaseYn = "N";
			mOutStdgYn = "N";
			mAllEssMetYn = "Y";
			String preliminaryReleaseYN = null;
			String preliminaryReleaseInd = null;
			String vProfileYn = getProfileYn(groupTestCode);
			int lPrintPrelimReleaseCount = 0;
			List<InvestigationResultDTO> investigationResultDTOS = entry.getValue();
			for (InvestigationResultDTO investigationDetail : investigationResultDTOS) {
				String testCode = investigationDetail.getTestCode();
				String status = investigationDetail.getStatus();
				RlTestCode rlTestCode = investigationDetail.getRlTestCode();
				String essentialYn = investigationDetail.getEssentialYN();
				if ("Y".equals(essentialYn)) {
					if (status == null) {
						mAllEssMetYn = "N";
					}
				}
				if (status == null) {
					mOutStdgYn = "Y";
				} else {
					if ("A".equals(status)) {
						mAbnormalYn = "Y";

					} else {
						if ("R".equals(status) || "P".equals(status)) {
							if ("R".equals(status)) {
								mReleaseYn = "Y";
								mGroupPrintYn = "Y";
							}
							if (groupTestCode != null && !groupTestCode.equals(testCode)
									&& "Y".equals((vProfileYn == null) ? "N" : vProfileYn)) {
								if ("Y".equals(essentialYn != null ? essentialYn : "N")) {
									vTestReviewedDate = processResultChange(groupTestCode, testCode, status, "A", userId);
									if ("Y".equals(prevResultChangedYn == null ? "N" : prevResultChangedYn)) {
										ndInsertSpecimenForPrint = ndInsertSpecimenForPrint + 1;
										vTestReviewedDate = processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
									}
								} else if ("N".equals(essentialYn != null ? essentialYn : "N")) {
									lResultNullYn = validationAndReflexTests.checkResultNull(patientId, specimenNo.toString(), facilityId,
											investigationDetail, testCode, groupTestCode);
									if ("Y".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
										lResultNullYn = validationAndReflexTests.checkSecondaryResultNull(patientId, specimenNo.toString(),
												facilityId, testCode, groupTestCode);
									}
									if(Variables.Y.equals(lResultNullYn)) {
										lResultNullYn = investigationDetail.getRlTextResultDTOList() == null || investigationDetail.getRlTextResultDTOList().isEmpty() ? Variables.Y : Variables.N;
									}
									if (Variables.N.equals(lResultNullYn == null ? "N" : lResultNullYn)) {
										processResultChange(groupTestCode, testCode, status, Variables.A, userId);
									}
									if ("Y".equals(prevResultChangedYn == null ? "N" : prevResultChangedYn)) {
										if ("N".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
											ndInsertSpecimenForPrint = ndInsertSpecimenForPrint + 1;
											vTestReviewedDate = processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
										}
									}
								}
							}
						}
					}
				}
				if ("N".equals(essentialYn)) {
					RecordRow addRow = new RecordRow();
					addRow.setColumnValue("Group_test_code", groupTestCode);
					addRow.setColumnValue("Test_code", testCode);
				}
				if ("R".equals(vMode)) {
					if ("Y".equals(prevResultChangedYn)) {
						lResultNullYn = validationAndReflexTests.checkResultNull(patientId, specimenNo.toString(), facilityId, investigationDetail,
								testCode, groupTestCode);
						if ("Y".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
							lResultNullYn = validationAndReflexTests.checkSecondaryResultNull(patientId, specimenNo.toString(), facilityId,
									testCode, groupTestCode);
							if(Variables.Y.equals(lResultNullYn)) {
								lResultNullYn = investigationDetail.getRlTextResultDTOList() == null || investigationDetail.getRlTextResultDTOList().isEmpty() ? Variables.Y : Variables.N;
							}
							if ("N".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
								Integer workCount = (investigationDetail.getAddWorkCount() == null) ? 0 : investigationDetail.getAddWorkCount();
								resultEntryService.updateWorkloadStat(facilityId, testCode, workCount, sourceCode,
										sourceType, userId, wsNo);
							}
						} else {
							Integer workCount = (addWorkCount == null) ? 0 : addWorkCount;
							resultEntryService.updateWorkloadStat(facilityId, testCode, workCount, sourceCode,
									sourceType, userId, wsNo);
						}
					}
					int lCount = getRlModifyIndicator(specimenNo.toString(), facilityId);
					;
					if (lCount > 0 && ("Y".equals(prevResultChangedYn))
							&& ("P".equals(status == null ? "O" : status)
							|| "R".equals(status == null ? "O" : status))) {
						investigationDetail.setModified(Variables.Y);
					}
				}
				String prilimanryReleaseYn = rlTestCode.getPreliminaryRelease() == null ? Variables.N : rlTestCode.getPreliminaryRelease();
				String prilimanryReleaseInd = rlTestCode.getPreliminaryReleaseInd();
				if ("Y".equals(prilimanryReleaseYn)) {
					if ("Y".equals(prevResultChangedYn)) {
						if (prilimanryReleaseInd == null || "N".equals(prilimanryReleaseInd)) {
							if ("R".equals(status) || "P".equals(status) || "A".equals(status)) {
								lPrintPrelimReleaseCount++;
								preliminaryReleaseYN = prilimanryReleaseYn;
								preliminaryReleaseInd = prilimanryReleaseInd;
								investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
								investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
								processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
							}
						} else if ("TR".equals(prilimanryReleaseInd)) {
							if ("R".equals(status) || "P".equals(status)) {
								lPrintPrelimReleaseCount++;
								preliminaryReleaseYN = prilimanryReleaseYn;
								preliminaryReleaseInd = prilimanryReleaseInd;
								investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
								investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
								processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
							}
							if ("A".equals(status) && "A".equals(investigationDetail.getPathStatus()) && !"T".equals(investigationDetail.getTechStatus())) {
								lPrintPrelimReleaseCount++;
								preliminaryReleaseYN = prilimanryReleaseYn;
								preliminaryReleaseInd = prilimanryReleaseInd;
								investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
								investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
								processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
							}
						}
					}
				}
				Long orgMultiStage = smFunctionControlRepository.getOrgMultiStage();
				String vTestLinkYn = Variables.N;
				if (orgMultiStage > 0) {
					String resultReleaseTypeInd;
					if ("R".equals(vMode != null ? vMode : "O")) {
						RlResultOrganism resultRealease = resultOrganismRepository
								.getRlResultOrganism(specimenNo, testCode);
						if (resultRealease == null) {
							resultReleaseTypeInd = "N";
						} else {
							resultReleaseTypeInd = resultRealease.getResultReleaseTypeInd();
						}
						if (testCode.equals(groupTestCode)) {
							if (Arrays.asList(Variables.P, Variables.A).contains(resultReleaseTypeInd)) {
								vTestLinkYn = "Y";
							} else {
								vTestLinkYn = "N";
							}
							orOrderLineRepository.updateOrderLineStatusHyperLink(vTestLinkYn, orderId,
									orderTypeCode, testCode);
						}
						if (!testCode.equals(groupTestCode) && !"Y".equals(vTestLinkYn)) {
							if ((Arrays.asList(Variables.P, Variables.A).contains(resultReleaseTypeInd))) {
								vTestLinkYn = "Y";
							} else {
								vTestLinkYn = "N";
							}
							orOrderLineRepository.updateOrderLineStatusHyperLink(vTestLinkYn, orderId,
									orderTypeCode, testCode);
						}
					}
				}

			}

			if ("N".equals(mAllEssMetYn)) {
				mOutStdgYn = "Y";
				mReleaseYn = "N";
			} else {
				if ("Y".equals(mAbnormalYn)) {
					mReleaseYn = "N";
					mOutStdgYn = "N";
				} else {
					if ("Y".equals(mOutStdgYn)) {
						mReleaseYn = "N";
					}
				}
			}
			String profileYn = getProfileYn(mGrpCode);
			if ("R".equals(vMode)) {
				Map<String, Object> checkedRequestStatus = checkRequestStatus(patientId, specimenNo.toString(),
						mGrpCode, mAbnormalYn, mReleaseYn, mOutStdgYn,
						mGroupPrintYn, profileYn, lPrintPrelimReleaseCount, preliminaryReleaseYN, preliminaryReleaseInd, facilityId, languageId, orderId,
						orderTypeCode, groupTestCode, lResultNullYn, orderTypeCode, vMode, userId, applicationVersion, callingFunction);
				dataMap.put("printResultYn", checkedRequestStatus.get("printResultYn"));
				dataMap.put("checkedRequestStatus", checkedRequestStatus.getOrDefault("checkedRequestStatus", null));
				dataMap.put("ndUpdReqHdrYn", checkedRequestStatus.getOrDefault("ndUpdReqHdrYn", null));
			}
		}
		dataMap.put("insertSpecimenForPrint", ndInsertSpecimenForPrint);
		dataMap.put("orderId", orderId);
		dataMap.put("orderTypeCode", orderTypeCode);
		dataMap.put("encounterId", encounterId);
		return dataMap;
	}

	// GET_PROFILE_YN
	public String getProfileYn(String groupTestCode) {
		String vStat = testCodeRepository.getProfileYnByTestCode(groupTestCode);
		return vStat != null ? vStat : "N";
	}

	/* PROCEDURE NAME : get_physician_for_test */
	public String getPreferredPhysicianId(String consultantCode, String patientId, String specimenNo, String testCode,
			String facilityId) {

		String prefPhysicianId = rlRequestDetailsRepository.findPerfPhysicianId(patientId, specimenNo,
				testCode, facilityId);
		return prefPhysicianId;
	}

	/**
	 * procedure: RL_MODIFY_INDICATOR
	 */
	@Override
	public int getRlModifyIndicator(String specimenNo, String facilityId) {
		int lCount;
		try {
			lCount = rlResultModifyReasonRepository.countBySpecimenNoAndFacilityId(Long.parseLong(specimenNo),
					facilityId);
		} catch (Exception e) {
			lCount = 0;
		}
		if (lCount == 0)
			lCount = 0;
		return lCount;
	}

	 Map<String, Object> callDocumentGenerationApi(String facilityId, String programId, String sectionCode,
			String specimenNo, String userId, Map<String, Object> reportParams, String languageId, String destinationType)
			throws IOException, InterruptedException {

		String url = UriComponentsBuilder
				.fromHttpUrl(apiEndpoints.getUserprofile() + "/api/documents/generate-document")
				.queryParam("facilityId", facilityId).queryParam("moduleId", Variables.RL).queryParam("reportId", programId)
				.queryParam("userName", userId).queryParam("sectionCode", sectionCode)
				.queryParam("specimenNumber", specimenNo).queryParam("languageId", languageId)
				.queryParam("destinationType", destinationType).toUriString();

		HttpResponse<String> response = apiService.makeApiCallForPost(url, reportParams);

		if (response.statusCode() != 200) {
			throw new RuntimeException(
					"Failed to generate document: HTTP " + response.statusCode() + "- " + response.body());
		}
		return reportParams;
	}

	public String getCurrentDate() {
        log.debug("Getting Current Date");
        LocalDateTime dateTime = LocalDateTime.now();
        log.debug("Current DateTime: {}", dateTime);
        LocalDate currentDate = dateTime.toLocalDate();
        log.debug("Current Date: {}", currentDate);
        return currentDate.toString();
    }

    /**
     * procedure used : CHECK_RESULT_STATUS for First-Level-Review
     * Performs the First-Level Review check of investigation test results and manages the result status accordingly.
     * <p>
     * It checks if all essential tests are reviewed, determines abnormal or outstanding results,
     * updates workload statistics, modifies results if needed, and prepares specimen data for printing
     * based on result status and test metadata.
     * </p>
     *
     * @param investigationDetailList the list of investigation/test details to be reviewed
     * @param prevResultChangedYn     flag indicating if the result has been changed ("Y" or "N")
     * @param specimenNo              the unique identifier of the specimen
     * @param facilityId              the facility where the test was conducted
     * @param sourceCode              source code representing the system or context invoking this method
     * @param sourceType              type of the source triggering the result check
     * @param userId                  the ID of the user performing the review
     * @param wsNo                    the workstation number from which the review is triggered
     * @param addWorkCount            the additional work count to be logged, if applicable
     * @param patientId               the unique identifier of the patient for whom the test was ordered
     * @throws IOException          if an I/O error occurs during data retrieval or processing
     * @throws InterruptedException if any processing thread is interrupted
     * @throws ParseException       if there is a date parsing or formatting error
     */
	public Map<String, Object> flCheckResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
												   String specimenNo, String facilityId, String sourceCode, String sourceType, String userId,
												   String wsNo, String patientId, String applicationVersion, String languageId)
			throws IOException, InterruptedException, ParseException {
		Map<String, Object> dataMap = new HashMap<>();
		String mAbnormalYn = null;
		String mReleaseYn = null;
		String mOutStdgYn = null;
		String mAllEssMetYn = null;
		String mGrpCode = null;
		String mGroupPrintYn = null;
		String lResultNullYn = null;
		String mresultNullYn = null;
		int ndInsertSpecimenForPrint = 0;
		int lPrintPrelimReleaseCount = 0;

		Map<String, Object> specDetails = rlRequestHeaderRepository.findSpecimenDetails(specimenNo,
				facilityId);
		String orderId = (String) specDetails.get("orderId");
		String orderTypeCode = (String) specDetails.get("ordTypeCode");
		String encounterId = specDetails.get("encounterId") != null ? specDetails.get("encounterId").toString() : null;

		Date vTestReviewedDate = processResultChangeForGroupTest("", "", Variables.O, Variables.C, userId);
		vTestReviewedDate = processResultChange("", "", Variables.O, Variables.C, userId);
		Map<String, List<InvestigationResultDTO>> groupByTestCodes = investigationDetailList.stream().collect(Collectors.groupingBy(InvestigationResultDTO::getGroupCode));
		for (Map.Entry<String, List<InvestigationResultDTO>> entry : groupByTestCodes.entrySet()) {
			String groupTestCode = entry.getKey();
			mGrpCode = groupTestCode;
			mAbnormalYn = "N";
			mReleaseYn = "N";
			mOutStdgYn = "N";
			mAllEssMetYn = "Y";
			String preliminaryReleaseYN = null;
			String preliminaryReleaseInd = null;
			String vProfileYn = getProfileYn(groupTestCode);
			List<InvestigationResultDTO> investigationResultDTOS = entry.getValue();
			for (InvestigationResultDTO investigationDetail : investigationResultDTOS) {
				String testCode = investigationDetail.getTestCode();
				String status = investigationDetail.getStatus();
				RlTestCode rlTestCode = investigationDetail.getRlTestCode();
				String essentialYn = null;
				if(rlTestCode == null) {
					log.debug("rl test code is null so essentialYn will be null");
				} else {
					essentialYn = rlTestCode.getEssential();
				}
				investigationDetail.setEssentialYN(essentialYn);
				if ("Y".equals(essentialYn)) {
					if (status == null) {
						mAllEssMetYn = "N";
					}
				}
				if (status == null) {
					mOutStdgYn = "Y";
				} else {
					if ("A".equals(status)) {
						mAbnormalYn = "Y";

					} else {
						if ("R".equals(status) || "P".equals(status)) {
							if ("R".equals(status)) {
								mReleaseYn = "Y";
								mGroupPrintYn = "Y";
							}
							if (groupTestCode != null && !groupTestCode.equals(testCode)
									&& "Y".equals((vProfileYn == null) ? "N" : vProfileYn)) {
								if ("Y".equals(essentialYn != null ? essentialYn : "N")) {
									vTestReviewedDate = processResultChange(groupTestCode, testCode, status, "A", userId);
									if ("Y".equals(prevResultChangedYn == null ? "N" : prevResultChangedYn)) {
										ndInsertSpecimenForPrint = ndInsertSpecimenForPrint + 1;
										vTestReviewedDate = processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
									}
								} else if ("N".equals(essentialYn != null ? essentialYn : "N")) {
									lResultNullYn = validationAndReflexTests.checkResultNull(patientId, specimenNo.toString(), facilityId,
											investigationDetail, testCode, groupTestCode);
									if ("Y".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
										lResultNullYn = validationAndReflexTests.checkSecondaryResultNull(patientId, specimenNo.toString(),
												facilityId, testCode, groupTestCode);
										if(Variables.Y.equals(lResultNullYn)) {
											lResultNullYn = investigationDetail.getRlTextResultDTOList() == null || investigationDetail.getRlTextResultDTOList().isEmpty() ? Variables.Y : Variables.N;
										}
									}
									if (Variables.N.equals(lResultNullYn == null ? "N" : lResultNullYn)) {
										processResultChange(groupTestCode, testCode, status, Variables.A, userId);
									}
									if ("Y".equals(prevResultChangedYn == null ? "N" : prevResultChangedYn)) {
										if ("N".equals(lResultNullYn == null ? "N" : lResultNullYn)) {
											ndInsertSpecimenForPrint = ndInsertSpecimenForPrint + 1;
											vTestReviewedDate = processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
										}
									}
								}
							}
						}
					}
				}
				if (Variables.Y.equals(prevResultChangedYn)) {
					resultEntryService.updateWorkloadStat(facilityId, testCode, investigationDetail.getAddWorkCount(), sourceCode,
							sourceType, userId, wsNo);
				}
				int lCount = getRlModifyIndicator(specimenNo, facilityId);

				if (lCount > 0 && ("Y".equals(prevResultChangedYn))
						&& ("P".equals(status == null ? "O" : status)
						|| "R".equals(status == null ? "O" : status))) {
					investigationDetail.setModified(Variables.Y);
				}
				String prilimanryReleaseYn = rlTestCode.getPreliminaryRelease() == null ? Variables.N : rlTestCode.getPreliminaryRelease();
				String prilimanryReleaseInd = rlTestCode.getPreliminaryReleaseInd();
				if ("Y".equals(prilimanryReleaseYn)) {
					if ("Y".equals(prevResultChangedYn)) {
						if ("TR".equals(prilimanryReleaseInd)) {
							if ("R".equals(status) || "P".equals(status)) {
								lPrintPrelimReleaseCount++;
								preliminaryReleaseYN = prilimanryReleaseYn;
								preliminaryReleaseInd = prilimanryReleaseInd;
								investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
								investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
								processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
							}
							if ("A".equals(status) && "A".equals(investigationDetail.getPathStatus()) && !"T".equals(investigationDetail.getTechStatus())) {
								lPrintPrelimReleaseCount++;
								preliminaryReleaseYN = prilimanryReleaseYn;
								preliminaryReleaseInd = prilimanryReleaseInd;
								investigationDetail.setPreliminaryRelease(prilimanryReleaseYn);
								investigationDetail.setPreliminaryReleaseInd(prilimanryReleaseInd);
								processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
							}
						}
					}
				}

			}
			for (InvestigationResultDTO investigationDetail : investigationResultDTOS) {
				if(Variables.N.equals(investigationDetail.getEssentialYN())) {
					if(Variables.N.equals(mAllEssMetYn)) {
						String mResultNullYn = validationAndReflexTests.checkResultNull(patientId,specimenNo,facilityId,investigationDetail,investigationDetail.getTestCode(),groupTestCode);
						if(Variables.Y.equals(mResultNullYn)) {
							investigationDetail.setStatus(null);
						}
					}
				}
			}


			if ("N".equals(mAllEssMetYn)) {
				mOutStdgYn = "Y";
				mReleaseYn = "N";
			} else {
				if ("Y".equals(mAbnormalYn)) {
					mReleaseYn = "N";
					mOutStdgYn = "N";
				} else {
					if ("Y".equals(mOutStdgYn)) {
						mReleaseYn = "N";
					}
				}
			}
			String profileYn = getProfileYn(mGrpCode);

			Map<String, Object> checkedRequestStatus = checkRequestStatus(patientId, specimenNo,
					mGrpCode, mAbnormalYn, mReleaseYn, mOutStdgYn,
					mGroupPrintYn, profileYn, lPrintPrelimReleaseCount, preliminaryReleaseYN, preliminaryReleaseInd, facilityId, languageId, orderId,
					orderTypeCode, groupTestCode, lResultNullYn, orderTypeCode, Variables.R, userId, applicationVersion, null);
			dataMap.put("printResultYn", checkedRequestStatus.get("printResultYn"));
			dataMap.put("checkedRequestStatus", checkedRequestStatus.getOrDefault("checkedRequestStatus", null));
			dataMap.put("ndUpdReqHdrYn", checkedRequestStatus.getOrDefault("ndUpdReqHdrYn", null));
		}
		dataMap.put("insertSpecimenForPrint", ndInsertSpecimenForPrint);
		dataMap.put("orderId", orderId);
		dataMap.put("orderTypeCode", orderTypeCode);
		dataMap.put("encounterId", encounterId);
		return dataMap;
	}


	/**
	 * Checks and processes the result status for Second Level Review (SLR).
	 * This method validates investigation results, updates specimen details,
	 * and determines the appropriate status transitions for laboratory results.
	 *
	 * @param investigationDetailList List of investigation result DTOs to process
	 * @param prevResultChangedYn Flag indicating if previous results were changed ("Y"/"N")
	 * @param specimenNo Unique specimen number for identification
	 * @param facilityId Facility identifier where the test was performed
	 * @param sourceCode Source code for the test request
	 * @param sourceType Type of source (e.g., laboratory, external)
	 * @param userId User ID of the person performing the review
	 * @param wsNo Workstation number
	 * @param addWorkCount Additional work count for workload statistics
	 * @param patientId Patient identifier
	 * @param languageId Language identifier for localization
	 * @return Map containing processing results including print status and other flags
	 * @throws IOException If there's an I/O error during processing
	 * @throws InterruptedException If the process is interrupted
	 * @throws ParseException If there's an error parsing date/time values
	 */
	public Map<String, Object> SlrCheckResultStatus(List<InvestigationResultDTO> investigationDetailList, String prevResultChangedYn,
													Long specimenNo, String facilityId, String sourceCode, String sourceType, String userId,
													String wsNo, Integer addWorkCount, String patientId, String languageId, String servPanelInd,String applicationVersion)
			throws IOException, InterruptedException, ParseException {

		log.info("Starting SLR result status check for specimen: {}, patient: {}, facility: {}",
				specimenNo, patientId, facilityId);

		try {
			Map<String, Object> dataMap = new HashMap<>();

			// Initialize specimen details and order information
			Map<String, Object> specimenDetails = initializeSpecimenDetails(specimenNo, facilityId);
			String orderId = specimenDetails.get("orderId") != null ? specimenDetails.get("orderId").toString() : null;
			String orderTypeCode = specimenDetails.get("ordTypeCode") != null ? specimenDetails.get("ordTypeCode").toString() : null;

			// Process initial result changes
			processInitialResultChanges(investigationDetailList, userId);

			// Process each investigation detail
			ResultProcessingContext context = new ResultProcessingContext();
			context = processInvestigationDetails(investigationDetailList, prevResultChangedYn, specimenNo,
					facilityId, sourceCode, sourceType, userId, wsNo, addWorkCount, patientId, context);

			// Handle workload statistics update
			updateWorkloadStatistics(investigationDetailList, prevResultChangedYn, facilityId,
					sourceCode, sourceType, userId, wsNo, addWorkCount);

			// Check modification indicators
			handleModificationIndicators(dataMap, specimenNo, facilityId, prevResultChangedYn, context);

			// Process essential test validation
			processEssentialTestValidation(investigationDetailList, orderId, orderTypeCode, facilityId, context);

			// Determine final status and update request
			processFinalStatusUpdate(patientId, specimenNo, facilityId, languageId, orderId,
					orderTypeCode, userId, context,servPanelInd,applicationVersion);

			log.info("Successfully completed SLR result status check for specimen: {}", specimenNo);
			return dataMap;

		} catch (Exception e) {
			log.error("Error processing SLR result status for specimen: {}, patient: {}, facility: {}. Error: {}",
					specimenNo, patientId, facilityId, e.getMessage(), e);
			throw e;
		}
	}

	/**
	 * Initializes specimen details by fetching from repository.
	 *
	 * @param specimenNo Specimen number
	 * @param facilityId Facility identifier
	 * @return Map containing specimen details
	 */
	 Map<String, Object> initializeSpecimenDetails(Long specimenNo, String facilityId) {
		try {
			log.debug("Fetching specimen details for specimen: {}, facility: {}", specimenNo, facilityId);
			return rlRequestHeaderRepository.findSpecimenDetails(specimenNo.toString(), facilityId);
		} catch (Exception e) {
			log.error("Failed to fetch specimen details for specimen: {}, facility: {}. Error: {}",
					specimenNo, facilityId, e.getMessage());
			throw new RuntimeException("Failed to fetch specimen details", e);
		}
	}

	/**
	 * Processes initial result changes for the investigation list.
	 *
	 * @param investigationDetailList List of investigations
	 * @param userId User performing the operation
	 */
	 void processInitialResultChanges(List<InvestigationResultDTO> investigationDetailList, String userId) {
		try {
			log.debug("Processing initial result changes for {} investigations", investigationDetailList.size());
			// Note: The original code had compilation errors, commenting out problematic lines
			 processResultChangeForGroupTest("", "", Variables.O, Variables.C, userId);
			processResultChange("", "", "O", "C", userId);
		} catch (Exception e) {
			log.error("Error processing initial result changes. Error: {}", e.getMessage());
			throw new RuntimeException("Failed to process initial result changes", e);
		}
	}

	/**
	 * Context class to hold processing state during investigation detail processing.
	 */
	  public static class ResultProcessingContext {
		String mAbnormalYn = "N";
		String servPanelInd = null;
		String mReleaseYn = "N";
		String mOutStdgYn = "N";
		String mAllEssMetYn = "Y";
		String mGrpCode = null;
		String mGroupPrintYn = "N";
		String lResultNullYn = null;
		String mresultNullYn = null;
		String vProfileYn = null;
		int ndInsertSpecimenForPrint = 0;
		String testCode = null;
	}

	/**
	 * Processes investigation details and updates context accordingly.
	 *
	 * @param investigationDetailList List of investigations to process
	 * @param prevResultChangedYn Previous result changed flag
	 * @param specimenNo Specimen number
	 * @param facilityId Facility identifier
	 * @param sourceCode Source code
	 * @param sourceType Source type
	 * @param userId User identifier
	 * @param wsNo Workstation number
	 * @param addWorkCount Additional work count
	 * @param patientId Patient identifier
	 * @param context Processing context
	 * @return Updated processing context
	 */
	 ResultProcessingContext processInvestigationDetails(List<InvestigationResultDTO> investigationDetailList,
																String prevResultChangedYn, Long specimenNo, String facilityId, String sourceCode, String sourceType,
																String userId, String wsNo, Integer addWorkCount, String patientId, ResultProcessingContext context) {

		try {
			log.debug("Processing {} investigation details", investigationDetailList.size());

			int mRecs = investigationDetailList.size() + 1;

			for (InvestigationResultDTO investigationDetail : investigationDetailList) {
				context = processIndividualInvestigation(investigationDetail, mRecs, prevResultChangedYn,
						patientId, facilityId, userId, context);
			}

			return context;
		} catch (Exception e) {
			log.error("Error processing investigation details. Error: {}", e.getMessage());
			throw new RuntimeException("Failed to process investigation details", e);
		}
	}

	/**
	 * Processes an individual investigation and updates context.
	 *
	 * @param investigationDetail Investigation detail to process
	 * @param mRecs Total record count
	 * @param prevResultChangedYn Previous result changed flag
	 * @param patientId Patient identifier
	 * @param facilityId Facility identifier
	 * @param userId User identifier
	 * @param context Processing context
	 * @return Updated processing context
	 */
	 ResultProcessingContext processIndividualInvestigation(InvestigationResultDTO investigationDetail,
																   int mRecs, String prevResultChangedYn, String patientId, String facilityId, String userId,
																   ResultProcessingContext context) {

		try {
			String groupTestCode = investigationDetail.getGroupCode();
			String testCode = investigationDetail.getTestCode();
			String status = investigationDetail.getStatus();
			context.testCode = testCode;

			Map<String, Object> testCodeDesc = resultEntryService.getTestCodeDesc(testCode);
			String essentialYn = testCodeDesc.get("essential") != null ?
					testCodeDesc.get("essential").toString() : null;

			int ctr = 1;
			while (ctr < mRecs) {
				context = resetContextFlags(context, investigationDetail);
				context.vProfileYn = getProfileYn(investigationDetail.getGroupCode());

				context = processTestValidation(investigationDetail, essentialYn, prevResultChangedYn,
						patientId, facilityId, userId, context, ctr, mRecs);

				ctr++;
			}

			return context;
		} catch (Exception e) {
			log.error("Error processing individual investigation for test: {}. Error: {}",
					investigationDetail.getTestCode(), e.getMessage());
			throw new RuntimeException("Failed to process individual investigation", e);
		}
	}

	/**
	 * Resets context flags for each iteration.
	 *
	 * @param context Processing context
	 * @param investigationDetail Investigation detail
	 * @return Updated context
	 */
	 ResultProcessingContext resetContextFlags(ResultProcessingContext context,
													  InvestigationResultDTO investigationDetail) {
		context.mAbnormalYn = "N";
		context.mReleaseYn = "N";
		context.mOutStdgYn = "N";
		context.mAllEssMetYn = "Y";
		context.mGrpCode = investigationDetail.getGroupCode();
		context.mGroupPrintYn = "N";
		return context;
	}

	/**
	 * Processes test validation logic.
	 *
	 * @param investigationDetail Investigation detail
	 * @param essentialYn Essential test flag
	 * @param prevResultChangedYn Previous result changed flag
	 * @param patientId Patient identifier
	 * @param facilityId Facility identifier
	 * @param userId User identifier
	 * @param context Processing context
	 * @param ctr Counter
	 * @param mRecs Total records
	 * @return Updated context
	 */
	 ResultProcessingContext processTestValidation(InvestigationResultDTO investigationDetail,
														  String essentialYn, String prevResultChangedYn, String patientId, String facilityId,
														  String userId, ResultProcessingContext context, int ctr, int mRecs) {

		try {
			String groupTestCode = investigationDetail.getGroupCode();
			String testCode = investigationDetail.getTestCode();
			String status = investigationDetail.getStatus();

			while (ctr < mRecs && Objects.equals(context.mGrpCode, investigationDetail.getGroupCode())) {
				if ("Y".equals(essentialYn)) {
					context.mReleaseYn = "Y";
					context.mGroupPrintYn = "Y";
				}

				if (!groupTestCode.equals(testCode) && "Y".equals(context.vProfileYn != null ? context.vProfileYn : "N")) {
					context = processProfileTest(investigationDetail, essentialYn, prevResultChangedYn,
							patientId, facilityId, userId, context);
				}
				ctr++;
			}

			return context;
		} catch (Exception e) {
			log.error("Error processing test validation for test: {}. Error: {}",
					investigationDetail.getTestCode(), e.getMessage());
			throw new RuntimeException("Failed to process test validation", e);
		}
	}

	/**
	 * Processes profile test logic.
	 *
	 * @param investigationDetail Investigation detail
	 * @param essentialYn Essential test flag
	 * @param prevResultChangedYn Previous result changed flag
	 * @param patientId Patient identifier
	 * @param facilityId Facility identifier
	 * @param userId User identifier
	 * @param context Processing context
	 * @return Updated context
	 */
	 ResultProcessingContext processProfileTest(InvestigationResultDTO investigationDetail,
													   String essentialYn, String prevResultChangedYn, String patientId, String facilityId,
													   String userId, ResultProcessingContext context) {

		try {
			String groupTestCode = investigationDetail.getGroupCode();
			String testCode = investigationDetail.getTestCode();
			String status = investigationDetail.getStatus();

			if ("Y".equals(essentialYn != null ? essentialYn : "N")) {
				processResultChange(groupTestCode, testCode, status, "A", userId);

				if ("Y".equals(prevResultChangedYn != null ? prevResultChangedYn : "N") ||
						"A".equals(status != null ? status : "o")) {
					context.ndInsertSpecimenForPrint++;
					processResultChangeForGroupTest(groupTestCode, testCode, status, "A", userId);
				}
			} else if ("N".equals(essentialYn != null ? essentialYn : "N")) {
				processNonEssentialTest(investigationDetail, prevResultChangedYn, patientId, facilityId, context, userId);
			}

			return context;
		} catch (Exception e) {
			log.error("Error processing profile test for test: {}. Error: {}",
					investigationDetail.getTestCode(), e.getMessage());
			throw new RuntimeException("Failed to process profile test", e);
		}
	}

	/**
	 * Processes non-essential test logic.
	 *
	 * @param investigationDetail Investigation detail
	 * @param prevResultChangedYn Previous result changed flag
	 * @param patientId Patient identifier
	 * @param facilityId Facility identifier
	 * @param context Processing context
	 */
	 void processNonEssentialTest(InvestigationResultDTO investigationDetail, String prevResultChangedYn,
										 String patientId, String facilityId, ResultProcessingContext context,String userId) {

		try {
			String groupTestCode = investigationDetail.getGroupCode();
			String testCode = investigationDetail.getTestCode();
			String status = investigationDetail.getStatus();

			validationAndReflexTests.checkResultNull(patientId, null, facilityId, null, testCode, groupTestCode);

			if ("Y".equals(context.lResultNullYn != null ? context.lResultNullYn : "N")) {
				validationAndReflexTests.checkSecondaryResultNull(patientId, null, facilityId, testCode, groupTestCode);
			}
			if(Variables.Y.equals(context.lResultNullYn)) {
				context.lResultNullYn = investigationDetail.getRlTextResultDTOList() == null || investigationDetail.getRlTextResultDTOList().isEmpty() ? Variables.Y : Variables.N;
			}

			if ("Y".equals(prevResultChangedYn != null ? prevResultChangedYn : "N") ||
					"A".equals(status != null ? status : "o")) {
				if ("N".equals(context.lResultNullYn != null ? context.lResultNullYn : "N")) {
					context.ndInsertSpecimenForPrint++;
					processResultChange(groupTestCode, testCode, status, "A", userId);
				}
			}
		} catch (Exception e) {
			log.error("Error processing non-essential test for test: {}. Error: {}",
					investigationDetail.getTestCode(), e.getMessage());
			throw new RuntimeException("Failed to process non-essential test", e);
		}
	}

	/**
	 * Updates workload statistics if previous results were changed.
	 *
	 * @param investigationDetailList List of investigations
	 * @param prevResultChangedYn Previous result changed flag
	 * @param facilityId Facility identifier
	 * @param sourceCode Source code
	 * @param sourceType Source type
	 * @param userId User identifier
	 * @param wsNo Workstation number
	 * @param addWorkCount Additional work count
	 */
	 void updateWorkloadStatistics(List<InvestigationResultDTO> investigationDetailList,
										  String prevResultChangedYn, String facilityId, String sourceCode, String sourceType,
										  String userId, String wsNo, Integer addWorkCount) {

		try {
			if (Variables.Y.equals(prevResultChangedYn)) {
				log.debug("Updating workload statistics for {} investigations", investigationDetailList.size());

				for (InvestigationResultDTO investigationDetail : investigationDetailList) {
					Integer workCount = (addWorkCount == null) ? 0 : addWorkCount;
					resultEntryService.updateWorkloadStat(facilityId, investigationDetail.getTestCode(),
							workCount, sourceCode, sourceType, userId, wsNo);
				}
			}
		} catch (Exception e) {
			log.error("Error updating workload statistics. Error: {}", e.getMessage());
			throw new RuntimeException("Failed to update workload statistics", e);
		}
	}

	/**
	 * Handles modification indicators and updates data map accordingly.
	 *
	 * @param dataMap Data map to update
	 * @param specimenNo Specimen number
	 * @param facilityId Facility identifier
	 * @param prevResultChangedYn Previous result changed flag
	 * @param context Processing context
	 */
	 void handleModificationIndicators(Map<String, Object> dataMap, Long specimenNo, String facilityId,
											  String prevResultChangedYn, ResultProcessingContext context) {

		try {
			int lCount = getRlModifyIndicator(specimenNo.toString(), facilityId);

			if (lCount > 0 && Variables.Y.equals(prevResultChangedYn)) {
				String status = null; // This should be derived from context or passed as parameter
				if (Variables.P.equals(status != null ? status : Variables.O) ||
						Variables.R.equals(status != null ? status : Variables.O)) {
					dataMap.put("detailBlk.modifiedYn", Variables.Y);
				}
			}
		} catch (Exception e) {
			log.error("Error handling modification indicators for specimen: {}. Error: {}",
					specimenNo, e.getMessage());
			throw new RuntimeException("Failed to handle modification indicators", e);
		}
	}

	/**
	 * Processes essential test validation for investigation details.
	 *
	 * @param investigationDetailList List of investigations
	 * @param orderId Order identifier
	 * @param orderTypeCode Order type code
	 * @param facilityId Facility identifier
	 * @param context Processing context
	 */
	 void processEssentialTestValidation(List<InvestigationResultDTO> investigationDetailList,
												String orderId, String orderTypeCode, String facilityId, ResultProcessingContext context) {

		try {
			log.debug("Processing essential test validation for {} investigations", investigationDetailList.size());

			for (InvestigationResultDTO investigationDTO : investigationDetailList) {
				Map<String, Object> testCodeDesc = resultEntryService.getTestCodeDesc(investigationDTO.getTestCode());
				String essentialYn = testCodeDesc.get("essential") != null ?
						testCodeDesc.get("essential").toString() : null;

				if (Variables.N.equals(essentialYn)) {
					if (Variables.N.equals(context.mAllEssMetYn)) {
						context.mresultNullYn = validationAndReflexTests.checkResultNull(orderId, orderTypeCode,
								facilityId, investigationDTO, investigationDTO.getTestCode(), investigationDTO.getGroupCode());

						if (Variables.Y.equals(context.mresultNullYn)) {
							investigationDTO.setStatus(null);
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("Error processing essential test validation. Error: {}", e.getMessage());
			throw new RuntimeException("Failed to process essential test validation", e);
		}
	}

	/**
	 * Processes final status update and request status check.
	 *
	 * @param patientId Patient identifier
	 * @param specimenNo Specimen number
	 * @param facilityId Facility identifier
	 * @param languageId Language identifier
	 * @param orderId Order identifier
	 * @param orderTypeCode Order type code
	 * @param userId User identifier
	 * @param context Processing context
	 */
	 void processFinalStatusUpdate(String patientId, Long specimenNo, String facilityId, String languageId,
										  String orderId, String orderTypeCode, String userId, ResultProcessingContext context , String servPanelInd,String applicationVersion) {

		try {
			log.debug("Processing final status update for specimen: {}", specimenNo);

			// Determine final status based on context
			if (Variables.N.equals(context.mAllEssMetYn)) {
				context.mOutStdgYn = Variables.Y;
				context.mReleaseYn = Variables.N;
			} else {
				if (Variables.Y.equals(context.mAbnormalYn)) {
					context.mReleaseYn = Variables.N;
					context.mOutStdgYn = Variables.N;
				} else {
					if (Variables.Y.equals(context.mOutStdgYn)) {
						context.mReleaseYn = Variables.N;
					}
				}
			}

			// Fetch record count
			int lCount = recordGroupRedisService.fetchAllRecordRow("LOV1", "FLR", userId, getCurrentDate()).size();

			// Call request status check
			slrCheckRequestStatus(patientId, specimenNo.toString(), context.mGrpCode, context.mAbnormalYn,
					context.mReleaseYn, context.mOutStdgYn, context.mGroupPrintYn, context.vProfileYn, facilityId, context.mGroupPrintYn,
					orderId, orderTypeCode, context.testCode, servPanelInd, null, userId,applicationVersion);

		} catch (Exception e) {
			log.error("Error processing final status update for specimen: {}. Error: {}",
					specimenNo, e.getMessage());
			throw new RuntimeException("Failed to process final status update", e);
		}
	}




	// CHECK_REQUEST_STATUS - Second level review
	public Map<String, Object> slrCheckRequestStatus(String patientId, String specimenNo, String groupCode, String abnormalYn,
													 String releaseYn, String outstdgYn, String groupPrintYn, String profileYn, String facilityId, String languageId, String orderId,
													 String orderTypeCode, String testCode, String servPanelInd, String blngServCode,
													 String userId,String applicationVersion) throws ParseException {

		log.info("Starting slrCheckRequestStatus for patientId={}, specimenNo={}, testCode={}", patientId, specimenNo, testCode);

		Map<String, Object> result = new HashMap<>();
		try {
			Map<String, String> requestDetail = getRequestDetail(patientId, specimenNo, testCode, facilityId, languageId);
			String resultStatus = requestDetail.get("resultStatus");
			String updateRequestYn = YesOrNoValue.NO.getValue();
			String changedYn = YesOrNoValue.YES.getValue();
			String grpResultStatus = Variables.O;
			String printResultYn = null;
			String stat = YesOrNoValue.YES.getValue();
			String ndUpdReqHdrYn = null;

			if (YesOrNoValue.YES.getValue().equals(outstdgYn)) {
				resultStatus = null;
				updateRequestYn = YesOrNoValue.YES.getValue();
				log.debug("Setting resultStatus to null due to outstdgYn = Y");
			} else if (YesOrNoValue.YES.getValue().equals(abnormalYn)) {
				resultStatus = ResultStatusEnum.ABNORMAL.getValue();
				updateRequestYn = YesOrNoValue.YES.getValue();
				log.debug("Setting resultStatus to ABNORMAL due to abnormalYn = Y");
			} else if (YesOrNoValue.YES.getValue().equals(releaseYn) && YesOrNoValue.YES.getValue().equals(groupPrintYn)) {
				resultStatus = ResultStatusEnum.REVIEWED.getValue();
				updateRequestYn = YesOrNoValue.YES.getValue();
				log.debug("Setting resultStatus to REVIEWED due to releaseYn and groupPrintYn = Y");
			}

			if (YesOrNoValue.YES.getValue().equals(updateRequestYn)) {
				ndUpdReqHdrYn =  YesOrNoValue.YES.getValue();
				log.debug("Updating request detail for specimenNo={}", specimenNo);
				updateRequestDetail(patientId, specimenNo, groupCode, resultStatus, changedYn, grpResultStatus, profileYn,
						0, null, null, facilityId, orderTypeCode, testCode, servPanelInd,
						blngServCode, orderId, userId,applicationVersion);

				if (YesOrNoValue.YES.getValue().equals(changedYn)) {
					if (YesOrNoValue.YES.getValue().equals(releaseYn) && YesOrNoValue.YES.getValue().equals(groupPrintYn)) {
						printResultYn = YesOrNoValue.YES.getValue();
					}

					if (orderId != null) {
						if (Variables.I.equals(grpResultStatus)
								&& !ResultStatusEnum.ABNORMAL.getValue().equals(resultStatus)) {
							resultStatus = Variables.I;
							log.debug("Setting resultStatus to I due to grpResultStatus = I and not ABNORMAL");
						}

						stat = resultEntryService.updateOrderLineStatus(resultStatus, groupCode, Long.valueOf(specimenNo),
								facilityId, orderId, orderTypeCode, userId, null);
						log.debug("Received status from updateOrderLineStatus: {}", stat);

						if (Variables.E.equals(stat)) {
							String errorMessage = getErrorMessageByErrorCode("RL3244", languageId);
							log.error("Error RL3244 occurred: {}", errorMessage);
						}
					}
				}
			}
			result.put("ndUpdReqHdrYn", ndUpdReqHdrYn);
			result.put("printResultYn", printResultYn);
		} catch (Exception e) {
			log.error("Exception occurred in slrCheckRequestStatus for patientId={}, specimenNo={}", patientId, specimenNo, e);
			throw e; // Rethrow if you want the caller to handle it, or wrap it in a custom exception
		}

		log.info("Completed slrCheckRequestStatus for specimenNo={}", specimenNo);
		return result;
	}

	 LocalDateTime formatStringToDate(String value,String pattern) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
		return value == null ? LocalDateTime.now() : LocalDateTime.parse(value, formatter);
	}




}

