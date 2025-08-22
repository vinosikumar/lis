package com.result.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.result.constant.DateTimeFormat;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.model.compositekeys.RlDeltaPercentageId;
import com.result.exception.BusinessException;
import com.result.repository.*;
import com.result.utils.DateUtils;
import com.result.utils.NumericResultPrefixEvaluator;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.enums.YesOrNoValue;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.service.*;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LevelOneReviewServiceImpl implements LevelOneReviewService {

	private final ApiService apiService;
	private final ObjectMapper objectMapper;

	@Autowired
	private ApiEndpoints apiEndpoints;
	@Autowired
	@Lazy
	private  HoldAndSaveService holdAndSaveService;
	@Autowired
	@Lazy
	private ResultEntryService resultEntryService;
	private final RlResultModifyReasonRepository rlResultModifyReasonRepository;
	private final SyUserLangVwRepository syUserLangVwRepository;
	private final RlRequestDetailRepository rlRequestDetailRepository2;
	private final ResultReleaseService resultReleaseService;
	private final SmFunctionControlRepository smFunctionControlRepository;
	private final PatientRbcPhenotypeRepository phenotypeRepository;
	private final RlRequestHeaderRepository rlRequestHeaderRepository;
	private final RlSectionCtlRepository rlSectionCtlRepository;
    private final RlTechnicianReviewRepository rlTechnicianReviewRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RLResultLogRepository rlResultLogRepository;
	private final PrEncounterRepository prEncounterRepository;
    private final OrOrderRepository orOrderRepository;
    private final SmsNotiCresRepository smsNotiCresRepository;
    private final RlTestFunctionRepository rlTestFunctionRepository;
    private final GroupService groupService;
    private final ValidationAndReflexTestsImpl validationAndReflexTestsImpl;
	private final RlTestCodeRepository rlTestCodeRepository;
	private final RlAgeSexRangeRepository rlAgeSexRangeRepository;
	private final RlReferredTestCodeRepository rlReferredTestCodeRepository;
	private final RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
	private final RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
	private final RlRequestDetailsRepository rlRequestDetailsRepository;
	private final AllowableCommentCodeRepository allowableCommentCodeRepository;
	private final RlDeltaPercentageRepository rlDeltaPercentageRepository;
	private final RlRequestDetailRepository rlRequestDetailRepository;
	private final RlTestResultRepository rlTestResultRepository;
	private final ResultEntryRepository resultEntryRepository;
	private final RlResultTextRepository rlResultTextRepository;
	@Autowired
	@Lazy
	private ReleaseButtonService releaseButtonService;
	private static final String PATIENT_MODE = "D";
	private static final String DONOR_SPECIMEN_YN="donorSpecYn";
	private static final String VSTAT = "vStat";
	LevelOneReviewSaveButtons buttons=new LevelOneReviewSaveButtons();
	private static final String YES = "Y";
	private static final String NO = "N";
	private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss.S";
	private final ResultReleaseServiceImpl resultReleaseServiceImpl;
	private final HelperService helperService;
	private final RecordGroupRedisService recordGroupRedisService;
	private final RlOleResultTextRepository rlOleResultTextRepository;
	private final RlNotifyDetailsRepository rlNotifyDetailsRepository;
	private final SpecimenImgDetailsRepository specimenImgDetailsRepository;
	private final ResultEntryErrorService resultEntryErrorService;
	/**
	 * Trigger: WHEN-BUTTON-PRESSED
	 */
	@Override
	public HoldTabResponseDTO getWhenButtonPressed(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException,ParseException {
		HoldTabResponseDTO holdTabResponseDTO = new HoldTabResponseDTO();
		String billedErrorYn = "N";
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
        String markerCode = holdTabRequestDTO.getHistologicalMarkerCode();
        if (markerCode != null && !markerCode.isBlank()) {
			markerCode = markerCode.toUpperCase();
			holdTabRequestDTO.setHistologicalMarkerCode(markerCode);
            String longDesc = resultEntryErrorService.getLongDescByUserMarker(
					markerCode,
                    holdTabRequestDTO.getFacilityId(),
                    holdTabRequestDTO.getLanguageId()
            );
            holdTabRequestDTO.setHistologicalMarkerDesc(longDesc);
        }
		if (null != specimenNo) {
			doSaveWithoutRelease(holdTabRequestDTO);
			SaveTransactionDTO saveTransactionDTO = objectMapper.convertValue(holdTabRequestDTO, SaveTransactionDTO.class);
			if(saveTransactionDTO == null) {
				saveTransactionDTO = new SaveTransactionDTO();
			}
			saveTransactionDTO.setClinicalHistory(holdTabRequestDTO.getComments());
			saveTransactionDTO.setSpecimenNo(holdTabRequestDTO.getSpecimenNo());
			saveTransactionDTO.setFacilityId(holdTabRequestDTO.getFacilityId());
			saveTransactionDTO.setUserId(holdTabRequestDTO.getUser());
			releaseButtonService.saveClinicalHistoryData(saveTransactionDTO);
		}
		holdTabResponseDTO.setEnableDisableButtons(buttons);
		if (StringUtils.isNotBlank(holdTabRequestDTO.getHistologicalMarkerCode())
				&& StringUtils.isNotBlank(holdTabRequestDTO.getSpecimenNo())) {
			holdAndSaveService.updateSampleMarkerCode(holdTabRequestDTO.getPatientId(),
					helperService.parseLongSafe(holdTabRequestDTO.getSpecimenNo(), null),
					holdTabRequestDTO.getHistologicalMarkerCode(), holdTabRequestDTO.getFacilityId(),
					holdTabRequestDTO.getWorkStationNo(), holdTabRequestDTO.getUser());
		}
		saveNotifyRecords(holdTabRequestDTO);
		return holdTabResponseDTO;
	}

	/**
	 * procedure : SAVE_WITHOUT_RELEASE
	 */
	 void doSaveWithoutRelease(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException,ParseException {
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String sectionCode = holdTabRequestDTO.getSectionCode();
		String patientId = holdTabRequestDTO.getPatientId();
		String facilityId = holdTabRequestDTO.getFacilityId();
		String user = holdTabRequestDTO.getUser();
		String sourceCode = holdTabRequestDTO.getSourceCode();
		String sourceType = holdTabRequestDTO.getSourceType();
		String workCount = holdTabRequestDTO.getWorkCount();
		holdTabRequestDTO.setAddedAtWsId(holdTabRequestDTO.getWorkStationNo());
		String wsNo = holdTabRequestDTO.getWorkStationNo();
		String modifiedYn = null;
		Set<String> testCodes = holdTabRequestDTO.getInvestigationDetailsList().stream().map(InvestigationDTO::getTest).collect(Collectors.toSet());
		List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
		Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));
		List<InvestigationDTO> res = holdTabRequestDTO.getInvestigationDetailsList();
		Long specimen = helperService.parseLongSafe(specimenNo, 0L);

		for (InvestigationDTO inves : res) {
			String status = inves.getStatus();
			String testCode = inves.getTest();
			String groupTestCode = inves.getGroup();
			if(StringUtils.isBlank(groupTestCode)){
				groupTestCode = testCode;
			}
			log.debug("Processing Rl test result to update for test code :{}", testCode);
			inves.setRlTestCode(testCodeMap.get(testCode));
			String vStat = holdAndSaveService.checkPreviousResultYn(holdTabRequestDTO, inves);
			if ("Y".equals(vStat)) {
				resultEntryService.updateWorkloadStat(facilityId, testCode, Integer.getInteger(workCount), sourceCode,
						sourceType, user, wsNo);
			}
			int lCount = resultReleaseService.getRlModifyIndicator(specimenNo, facilityId);
			if (lCount > 0 && "Y".equals(vStat) && "R".equals((status == null ? "O" : status))
					&& "P".equals((status == null ? "O" : status))) {
				modifiedYn = "Y";
			}
			InsertReferredResultTextDTO insertReferredResultTextDTO = new InsertReferredResultTextDTO();
			insertReferredResultTextDTO.setSpecimenNo(helperService.parseLongSafe(specimenNo, null));
			insertReferredResultTextDTO.setPatientId(patientId);
			insertReferredResultTextDTO.setGroupTestCode(groupTestCode);
			insertReferredResultTextDTO.setTestCode(testCode);
			insertReferredResultTextDTO.setFacilityId(facilityId);
			insertReferredResultTextDTO.setSectionCode(sectionCode);
			insertReferredResultTextDTO.setWsNo(holdTabRequestDTO.getWorkStationNo());
			insertReferredResultTextDTO.setUserId(user);
			List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimen, testCode);
			rlResultTextRepository.deleteAllInBatch(existingTextResult);
			if(inves.getRlTextResultDTOList() != null) {
				Long latestSerialNo = rlResultTextRepository.findMaxSerialNo(patientId, specimen, facilityId,
						groupTestCode, testCode);
				for (RlTextResultDTO textResultDto : inves.getRlTextResultDTOList()) {
					textResultDto.setSerialNo(++latestSerialNo);
					insertReferredResultTextDTO.setRlTextResultDTO(textResultDto);
					resultReleaseServiceImpl.insertReferredResultText(insertReferredResultTextDTO);
				}
			}


			getdoSaveWithoutReleaseSplit(holdTabRequestDTO, vStat, inves, groupTestCode);
			saveTestResult(inves,holdTabRequestDTO);
		}

		getSaveBillingPurpose(holdTabRequestDTO);
		
		buttons.setPbCompute(false);
	}


	 String checkPreviousResult(InvestigationDTO dto, String specimenNo, String testCode, String facilityId) {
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
		ndImageDate1 = specimenImgDetailsRepository.getImageDateBySpecimenNumber(specimenNo, dto.getTest(),
				facilityId);

		// Compare image dates using the default "!!!" if null.
		if (!nvl(ndImageDate1, "!!!").equals(nvl(dto.getNdImageDate(), "!!!"))) {
			if ("N".equals(vStat)) {
				vStat = "Y";
			}
		}
		return vStat;
	}

	 static String nvl(String value, String defaultValue) {
		return (value == null || value.isEmpty()) ? defaultValue : value;
	}

	/**
	 * From here added for billing purpose when "SAVE" Button is pressed
	 * 
	 * @param holdTabRequestDTO
	 */

	 void getSaveBillingPurpose(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException,ParseException {
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String patientId = holdTabRequestDTO.getPatientId();
		String facilityId = holdTabRequestDTO.getFacilityId();
		String billedYn = holdTabRequestDTO.getBillYn();
		String pblInstalled = holdTabRequestDTO.getPBlInstalled();
		List<Object[]> result = rlRequestDetailRepository2.findRequestStatusAndTestCode(specimenNo, facilityId,
				patientId);

		for (Object[] res : result) {
			if (res == null || res.length < 3) {
				log.debug("Skipping incomplete row: {}", res);
				continue;
			}
			String testCode = helperService.safeCastObjectToString(res[1]);
			String billTestYn = helperService.safeCastObjectToString(res[2]);
			if ("Y".equals(billTestYn) && "Y".equals(billedYn != null ? billedYn : "N") && "Y".equals(pblInstalled)) {
				Map<String, Object> getTestDetails = resultReleaseService.getTestDetails(testCode, specimenNo, billedYn,
						testCode, pblInstalled, billedYn, pblInstalled, pblInstalled, pblInstalled, pblInstalled,
						pblInstalled, pblInstalled, patientId, facilityId, pblInstalled, pblInstalled, billTestYn,
						specimenNo, testCode, patientId, facilityId, billedYn, pblInstalled);
			}
		}
		getSaveCallingForm(holdTabRequestDTO);

	}

	/**
	 * calling this function and based on calling form we are calling lock details
	 * 
	 * @param holdTabRequestDTO
	 * @throws IOException
	 */
	 void getSaveCallingForm(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException {
		String patientId = holdTabRequestDTO.getPatientId();
		String facilityId = holdTabRequestDTO.getFacilityId();
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String languageId = holdTabRequestDTO.getLanguageId();
		String sectionCode = holdTabRequestDTO.getSectionCode();
		Set<String> validValues = new HashSet<>();
		String callingForm = holdTabRequestDTO.getCallingForm().toUpperCase();

		validValues.add("RLIDSBRD");
		if (validValues.contains(callingForm)) {
			holdAndSaveService.getRlSpecLockDetails(holdTabRequestDTO, PATIENT_MODE, holdTabRequestDTO.getWorkStationNo());
		} else {
			holdAndSaveService.getRlSpecLockDetails(holdTabRequestDTO, PATIENT_MODE, holdTabRequestDTO.getWorkStationNo());
		}
		String pHaadColour = smFunctionControlRepository.getpHaadColourYn();
		PatientDetailsDTO detailsDTO = resultEntryService.postQueryPatientDetails(specimenNo, facilityId, languageId,
				facilityId,holdTabRequestDTO.getEpisodeType(), holdTabRequestDTO.getUser(), holdTabRequestDTO.getSectionCode());
		String episodeType = detailsDTO.getEpisodeType();
		if ("Y".equals(pHaadColour)) {
			holdAndSaveService.getPatHaadDetails(patientId, facilityId, episodeType);
		}
		getCheckSetupForViewImgBut(sectionCode, specimenNo,facilityId);
		getSaveCallingFormSplit(holdTabRequestDTO);
	}

	private void getSaveCallingFormSplit(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException {
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String facilityId = holdTabRequestDTO.getFacilityId();
		String sectionCode = holdTabRequestDTO.getSectionCode();
		long nearCrossTat = phenotypeRepository.findNearCrossTat();
		if (nearCrossTat > 0) {
			Map<String, Integer> mp = holdAndSaveService.getRlNearExceedTat(sectionCode);

		} else {
			buttons.setPbNearCrossTatCount(false);
		}
		getModifiedIndicator(holdTabRequestDTO);
		getCountPendingSpecimen(holdTabRequestDTO,specimenNo, facilityId);
	}
	/**
	 * procedure : MODIFIED_INDICATOR
	 */
	public void getModifiedIndicator(HoldTabRequestDTO holdTabRequestDTO) {
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String facilityId = holdTabRequestDTO.getFacilityId();
		if (null != specimenNo) {
			buttons.setNdModifiedInd(false);
		} else {
			int cnt = resultReleaseService.getRlModifyIndicator(specimenNo, facilityId);
			if (cnt > 0) {
				buttons.setNdModifiedInd(true);
			} else {
				buttons.setNdModifiedInd(false);
			}
		}
	}
	
	 void getCountPendingSpecimen(HoldTabRequestDTO holdTabRequestDTO, String specimenNo,
			String facilityId) throws IOException,InterruptedException {
		String sectionCode=holdTabRequestDTO.getSectionCode();
		String user=holdTabRequestDTO.getUser();
		String languageId=holdTabRequestDTO.getLanguageId();
		Map<String, Object> getDonorsepcimenYn = rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId);
		String donorSpecimenYn=null;
		if (null != specimenNo) {
			String hideDonorDetails = smFunctionControlRepository.getHideDonorDetails();
			if ("Y".equals(hideDonorDetails == null ? "N" : hideDonorDetails)) {
				if (null != getDonorsepcimenYn.get(DONOR_SPECIMEN_YN))
					donorSpecimenYn = getDonorsepcimenYn.get(DONOR_SPECIMEN_YN).toString();
				getHideDonorDetails(donorSpecimenYn);
				if ("N".equals(donorSpecimenYn == null ? "N" : donorSpecimenYn)) {
					resultEntryService.displayPrevResult(specimenNo);
				}
			} else {
				resultEntryService.displayPrevResult(specimenNo);
			}
		} else {
			holdAndSaveService.getRlSpecLockDetails(holdTabRequestDTO, PATIENT_MODE, holdTabRequestDTO.getWorkStationNo());
			getEnterQuery(sectionCode,facilityId,user,languageId,specimenNo);
		}
	}
	/**
	 * Trigger: ENTER_QUERY
	 */
	 void getEnterQuery(String sectionCode, String facilityId, String user, String languageId, String specimenNo)
			throws IOException,InterruptedException {
		getLocAccessType(sectionCode, facilityId, user);
		buttons.setPbMediaType(false);
		holdAndSaveService.getUserDeptModifyResult(facilityId, user, sectionCode, languageId);
		Map<String, Object> modifyYn = syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode);
		String modifyresultYn = helperService.safeCastObjectToString(modifyYn.get("MODIFY_RESULT_YN"));
		if ("N".equals(modifyresultYn)) {
			buttons.setPdModifyResult(false);
		}
		setEnableDraftCopy(facilityId,user,sectionCode);
		Map<String, Object> getSpecRegdDateTime = rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId);
		String sepcRegdDateTime = getSpecRegdDateTime.get("specimenRegistered").toString();
		if (null != sepcRegdDateTime) {
			String hideDonorDetails = smFunctionControlRepository.getHideDonorDetails();
			String donorSpecimenYn=null;
			if ("Y".equals(hideDonorDetails == null ? "N" : hideDonorDetails)) {
				if (null != getSpecRegdDateTime.get(DONOR_SPECIMEN_YN))
					donorSpecimenYn = getSpecRegdDateTime.get(DONOR_SPECIMEN_YN).toString();
				getHideDonorDetails(donorSpecimenYn);
				if ("N".equals(donorSpecimenYn == null ? "N" : donorSpecimenYn)) {
					resultEntryService.displayPrevResult(specimenNo);
				}
			} else {
				resultEntryService.displayPrevResult(specimenNo);
			}
		}
	}
	/**
	 * procedures: GET_LOC_ACCESS_TYPE
	 */
	
	 String getLocAccessType(String sectionCode,String facilityId,String user)
	{
		String vAccessRight = rlRequestHeaderRepository.findLocationAccessBySectionCodeAndUser(facilityId, user,
				sectionCode);
		if ("SA".equals(vAccessRight) || "SS".equals(vAccessRight)) {
			setEnableDisableSite("Y");
		} else {
			setEnableDisableSite("N");
		}
		return null;
	}
	/**
	 * procedure : ENABLE_DESABLE_SITE
	 * @author tarique10D
	 * @param key
	 */
	private void setEnableDisableSite(String key) {
		if ("Y".equals(key)) {
			buttons.setPerformSiteCode(true);
			buttons.setPerformSiteCodeinsetAllowed(true);
			buttons.setPerformSiteCodeNavigate(true);
			buttons.setPerformSiteCodeQueryAbleProperty(true);
		} else {
			buttons.setPerformSiteCode(false);
			buttons.setPerformSiteCodeinsetAllowed(false);
			buttons.setPerformSiteCodeNavigate(false);
			buttons.setPerformSiteCodeQueryAbleProperty(false);
		}
	}

	/**
	 * procedures: ENABLE_DESABLE_DRAFT_COPY
	 * setting values for draft copy and navigator 
	 */
	 void setEnableDraftCopy(String facilityId, String user, String sectionCode) {
		Map<String, Object> printDraftQ = syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode);
		String printDraftYn = helperService.safeCastObjectToString(printDraftQ.get("PRINT_DRAFT_REPORT_YN"));
		if ("N".equals(printDraftYn)) {
			buttons.setPbDraftCopy(false);
			buttons.setPbDraftCopyNavigate(false);
		} else {
			buttons.setPbDraftCopy(true);
			buttons.setPbDraftCopyNavigate(true);
		}
	}

	/**
	 * procedure : HIDE_DONOR_DETAILS
	 * @param donorSpecimenYn
	 */
    public void getHideDonorDetails(String donorSpecimenYn) {
		if ("Y".equals(donorSpecimenYn == null ? "N" : donorSpecimenYn)) {
			buttons.setPatientId(false);
			buttons.setLongName(false);
			buttons.setAgeYears(false);
			buttons.setAgeMonths(false);
			buttons.setAgeDays(false);
			buttons.setSex(false);
			buttons.setDobLegend(false);
			buttons.setPbPatDetails(false);
			buttons.setViewPrevResult(false);
			buttons.setPbPastNumericResult(false);
			buttons.setPbRequest(false);
			buttons.setPbUserPopMenu(false);
		} else {
			buttons.setPatientId(true);
			buttons.setLongName(true);
			buttons.setAgeYears(true);
			buttons.setAgeMonths(true);
			buttons.setAgeDays(true);
			buttons.setSex(true);
			buttons.setDobLegend(true);
			buttons.setPbPatDetails(true);
			buttons.setViewPrevResult(true);
			buttons.setPbPastNumericResult(true);
			buttons.setPbRequest(true);
			buttons.setPbUserPopMenu(true);
		}
	}

	/**
	 * procedures: CHECK_SETUP_FOR_VIEW_IMG_BUT waiting for staya confirmation with
	 * krishna
	 */

    public void getCheckSetupForViewImgBut(String sectionCode, String specimenNo, String facilityId) {
		Optional<RlSectionCtl> getEnableSlideImg = rlSectionCtlRepository.findBySectionCodeAndOperatingFacilityId(sectionCode,facilityId);
		if (getEnableSlideImg.isPresent()) {
			String enableSlideImgYn = getEnableSlideImg.get().getEnableSlideImgYn();
			if ("Y".equals(enableSlideImgYn)) {
				Map<String, Object> getCategoryDetails = rlRequestHeaderRepository
						.getCategoryDetailsBySpecNumber(specimenNo);
				String categoryCode = (String) getCategoryDetails.get("categoryCode");
				String categoryNumber = (String) getCategoryDetails.get("categoryNumber");
				String categoryYear = (String) getCategoryDetails.get("categoryYear");
				if (StringUtils.isBlank(categoryYear) && StringUtils.isBlank(categoryNumber)
						&& StringUtils.isBlank(categoryCode)) {
					buttons.setPbDigitalPathImgEnable(true);
					buttons.setPbDigitalPathImgVisible(true);
				} else {
					buttons.setPbDigitalPathImgVisible(false);
				}
			} else {
				buttons.setPbDigitalPathImgVisible(false);
			}
		}
	}

	/**
	 * Split the function for Procedure doSaveWithoutRelease()
	 * 
	 * @param holdTabRequestDTO
	 * @param vStat
	 * @param inves
	 */
	 void getdoSaveWithoutReleaseSplit(HoldTabRequestDTO holdTabRequestDTO, String vStat,
			InvestigationDTO inves, String groupTestCode) {
		String facilityId = holdTabRequestDTO.getFacilityId();
		String user = holdTabRequestDTO.getUser();
		String sectionCode = holdTabRequestDTO.getSectionCode();
		String status = inves.getStatus();
		String testCode = inves.getTest();
		String modifyAbnormalResultYn = holdTabRequestDTO.getModifyAbnormalResultYn();
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(inves.getTest(), specimenNo, groupTestCode);
		inves.setNumericResult0(rlTestResult.getNumericResult());
		inves.setNumericPrefix0(StringUtils.isBlank(rlTestResult.getNumericPrefix()) ? "": rlTestResult.getNumericPrefix());
		inves.setResultCommentCode10(rlTestResult.getResultCommentCode1());
		inves.setResultCommentCode20(rlTestResult.getResultCommentCode2());
		inves.setResultCommentCode30(rlTestResult.getResultCommentCode3());
		inves.setResultCommentCode40(rlTestResult.getResultCommentCode4());
		inves.setResultCommentDesc10(rlTestResult.getResultCommentDesc1());
		inves.setResultCommentDesc20(rlTestResult.getResultCommentCode2());
		inves.setResultCommentDesc30(rlTestResult.getResultCommentDesc3());
		inves.setResultCommentDesc40(rlTestResult.getResultCommentDesc4());
		String statusVal = checkPreviousResult(inves, String.valueOf(specimenNo), testCode, facilityId);
		Map<String, Object> modifyYn = syUserLangVwRepository.findResultAndPrintDraft(facilityId, user, sectionCode);
		String modifyresultYn = helperService.safeCastObjectToString(modifyYn.get("MODIFY_RESULT_YN"));
		String modifyComponentsInd = null;
		String oldNumericPrefix = null;
		String oldNumericResult = null;
		String patientId = holdTabRequestDTO.getPatientId();
		String remarkText = holdTabRequestDTO.getRemarkText();
		if ("Y".equals(statusVal)) {
			if ("Y".equals(modifyresultYn)
					&& "R".equals((status == null ? "O" : status)) || "P".equals((status == null ? "O" : status))) {
				if (StringUtils.isNotBlank(remarkText)) {
					if (!(inves.getNumericPrefix() == null ? "+" : inves.getNumericPrefix()).equals(inves.getNumericPrefix0())
							|| !(inves.getNumericResult() == null ? "+" : inves.getNumericResult())
									.equals(inves.getNumericResult0())) {
						modifyComponentsInd = "NM";
						oldNumericPrefix = inves.getNumericPrefix0();
						oldNumericResult = inves.getNumericResult0();
					}
					String remarkCode = (holdTabRequestDTO.getRemarkCode() != null && !holdTabRequestDTO.getRemarkCode().trim().isEmpty())
							? holdTabRequestDTO.getRemarkCode()
							: null;
					resultEntryService.insertOrUpdateModifyReason(Long.parseLong(specimenNo), patientId,
							groupTestCode, inves.getTest(), remarkCode, remarkText, rlTestResult.getReleasedById(), rlTestResult.getReleasedDate(),
							oldNumericPrefix, oldNumericResult, modifyComponentsInd, facilityId, holdTabRequestDTO.getWorkStationNo(), facilityId,
							user);
				}
			}
		}
	}


	 void saveTestResult(InvestigationDTO investigationDTO,HoldTabRequestDTO holdTabRequestDTO) throws IOException, InterruptedException {
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String facilityId = holdTabRequestDTO.getFacilityId();
		String patientId = holdTabRequestDTO.getPatientId();
		String groupCode = StringUtils.isNotBlank(investigationDTO.getGroup()) ? investigationDTO.getGroup() : investigationDTO.getTest();
		RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(investigationDTO.getTest(),specimenNo, groupCode);
		RlTestCode rlTestCode = investigationDTO.getRlTestCode();
		if(rlTestResult == null) {
			log.debug("RL test result is null for test code: {}", investigationDTO.getTest());
			rlTestResult = new RlTestResult();
		}

		Map<String ,Object> patientData = resultEntryService.getDaysAndGenderForPatient(patientId);

		String age = helperService.safeCastObjectToString(patientData.get("dateOfBirth"));
		String sex = patientData.get("sex") != null ? patientData.get("sex").toString() : Variables.U;

		Double numericResultVal = helperService.parseDoubleSafe(investigationDTO.getNumericResult(), 0.0);
		Map<String, Object> highOrLowIndicator = resultEntryService.getAgeRangeInResult(sex, age, investigationDTO.getTest(), specimenNo, facilityId, investigationDTO.getNumericPrefix(), numericResultVal, patientId);

		String ageRangeHighObj = helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeHigh"));
		BigDecimal ageRangeHigh = helperService.parseBigDecimalSafe(ageRangeHighObj, null);

		String ageRangeLowObj = helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeLow"));
		BigDecimal ageRangeLow = helperService.parseBigDecimalSafe(ageRangeLowObj, null);

		if (ageRangeHigh != null) {
			rlTestResult.setAgeRangeHigh(ageRangeHigh);
		}
		if (ageRangeLow != null) {
			rlTestResult.setAgeRangeLow(ageRangeLow);
		}
		BigDecimal lowValueCritical = null;
		BigDecimal highValueCritical = null;
		if(Variables.Y.equals(rlTestCode.getAgeSexRangeYn())) {
			lowValueCritical = helperService.parseBigDecimalSafe(helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeLowCritical")),null);
			highValueCritical = helperService.parseBigDecimalSafe(helperService.safeCastObjectToString(highOrLowIndicator.get("ageRangeHighCritical")),null);

		} else {
			lowValueCritical =  rlTestCode.getLowValueCritical() != null ? BigDecimal.valueOf(rlTestCode.getLowValueCritical()) : null;
			highValueCritical = rlTestCode.getHighValueCritical() != null ? BigDecimal.valueOf(rlTestCode.getHighValueCritical()) : null;
		}


		rlTestResult.setResultCommentCode1(checkEmptyString(investigationDTO.getResultCommentCode1()));
		rlTestResult.setResultCommentCode2(checkEmptyString(investigationDTO.getResultCommentCode2()));
		rlTestResult.setResultCommentCode3(checkEmptyString(investigationDTO.getResultCommentCode3()));
		rlTestResult.setResultCommentCode4(checkEmptyString(investigationDTO.getResultCommentCode4()));

		rlTestResult.setResultCommentDesc1(checkEmptyString(investigationDTO.getResultCommentDesc1()));
		rlTestResult.setResultCommentDesc2(checkEmptyString(investigationDTO.getResultCommentDesc2()));
		rlTestResult.setResultCommentDesc3(checkEmptyString(investigationDTO.getResultCommentDesc3()));
		rlTestResult.setResultCommentDesc4(checkEmptyString(investigationDTO.getResultCommentDesc4()));
		rlTestResult.setHideResultComments(checkEmptyString(investigationDTO.getHc()));
		rlTestResult.setHighLowInd(helperService.safeCastObjectToString(highOrLowIndicator.get("highLowIndicator")));
		rlTestResult.setLowValueCritical(lowValueCritical);
		rlTestResult.setHighValueCritical(highValueCritical);
		rlTestResult.setModifiedById(holdTabRequestDTO.getUser());
		rlTestResult.setModifiedAtWsNo(holdTabRequestDTO.getWorkStationNo());
		rlTestResult.setNumericResult(checkEmptyString(investigationDTO.getNumericResult()));
		rlTestResult.setNumericPrefix(checkEmptyString(investigationDTO.getNumericPrefix()));
		rlTestResult.setAddWorkCount(investigationDTO.getAddWorkCount());

		rlTestResult.setModifiedDate(new Date());
		log.debug("Going to update RL test result for test code :{}", investigationDTO.getTest());
		rlTestResultRepository.save(rlTestResult);
	}

	public void saveNotifyRecords(HoldTabRequestDTO dto) {
		String wsNo = dto.getWorkStationNo();
		List<NotifyRecord> incomingList = dto.getNotifyRecords();
		List<RLNotifyDetails> existingList = rlNotifyDetailsRepository
				.findBySpecimenNoOrdered(dto.getSpecimenNo());

		// If incoming list is null or empty, delete all existing and return
		if (incomingList == null || incomingList.isEmpty()) {
			rlNotifyDetailsRepository.deleteAllInBatch(existingList);
			return;
		}

		int incomingCount = incomingList.size();
		int existingCount = existingList.size();

		// Loop through incoming and update or insert accordingly
		for (int i = 0; i < incomingCount; i++) {
			NotifyRecord record = incomingList.get(i);

			if (i < existingCount) {
				RLNotifyDetails existing = existingList.get(i);

				rlNotifyDetailsRepository.updateNotifyDetailByMatch(
						dto.getPatientId(),
						record.getResultNotifyCode(),
						record.getNotifyText(),
						record.getUserId(),
						record.getApplUserId(),
						record.getNotifyDateTime(),
						dto.getUser(),
						wsNo,
						dto.getFacilityId(),
						dto.getSpecimenNo(),
						existing.getNotifyBy(),
						existing.getNotifyTo(),
						existing.getNotifyCode(),
						existing.getNotifyText()
				);

			} else {
				// Insert new record
				rlNotifyDetailsRepository.insertNotifyDetail(
						dto.getFacilityId(),
						dto.getSpecimenNo(),
						dto.getPatientId(),
						record.getResultNotifyCode(),
						record.getNotifyText(),
						record.getUserId(),
						record.getApplUserId(),
						record.getNotifyDateTime(),
						dto.getUser(),
						wsNo,
						dto.getFacilityId()
				);
			}
		}

		// Delete extra existing records if any
		if (existingCount > incomingCount) {
			List<RLNotifyDetails> toDelete = existingList.subList(incomingCount, existingCount);
			rlNotifyDetailsRepository.deleteAllInBatch(toDelete);
		}
	}

	 String checkEmptyString(String value) {
		return StringUtils.isNotBlank(value) ? value : null;
	}

	


    // Procedure name: update_sample_marker_code

    public void updateSampleMarkerCode(String patientId, Long specimenNo, String anatomyUserMarkerCode, String facilityId, String wsNo, String userId) {
        String existingMarkerCode = rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId);

        if ((existingMarkerCode == null ? "!" : existingMarkerCode).equals(anatomyUserMarkerCode == null ? "!" : anatomyUserMarkerCode)) {
            return;
        }

        rlRequestHeaderRepository.updateAnatomyUserMarkerCode(anatomyUserMarkerCode, patientId, specimenNo, facilityId, wsNo, userId);
    }

    // Procedure name: delete_from_review

    public void deleteFromReview(Long specimenNo, String facilityId, String patientId, String languageId) {

        try {
            rlTechnicianReviewRepository.deleteFromReview(specimenNo, facilityId, patientId);
        } catch (PersistenceException ex) {
            String errorMessage = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7080, languageId);
            throw new CannotAcquireLockException(ErrorCodes.ERROR_RL7080 + "- " + errorMessage);
        }

    }

    // Procedure name: INSERT_RESULT_LOG
	@Override
    public void insertResultLog(String patientId, Long specimenNo, String groupTestCode,
                                String testCode, String sectionCode, String statInd,
                                String numericPrefix, String numericResult, String resultComment,
                                String resultStatus, String facilityId, String wsNo, String userId) throws DataAccessException{

            rlResultLogRepository.insertResultLog(
                    patientId, specimenNo, groupTestCode, testCode, sectionCode, statInd,
                    numericPrefix, numericResult, resultComment, resultStatus, facilityId, wsNo, userId
            );

    }

    // Procedure name: INSERT_SMS_INTERFACE

    @SneakyThrows
    public void insertSmsInterface(String sectionCode, String facilityId, String specimenNo, String patientId, String languageId, String userId, String wsNo) {

        RlSectionCtl rlSectionCtl = rlSectionCtlRepository.findBySectionCodeAndFacilityId(sectionCode, facilityId);
        RlRequestHeader rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(specimenNo, sectionCode, patientId, facilityId);

        if (rlSectionCtl != null && rlRequestHeader != null) {
            Long notifiFreqForEnc = rlSectionCtl.getNotifiFreqForEnc() != null ? rlSectionCtl.getNotifiFreqForEnc() : 0;
            String admittingPractitionerYn = rlSectionCtl.getAdmittingPractitionerYn() != null ? rlSectionCtl.getAdmittingPractitionerYn() : Variables.N;
            String attendingPractitionerYn = rlSectionCtl.getAttendingPractitionerYn() != null ? rlSectionCtl.getAttendingPractitionerYn() : Variables.N;
            String orderingPractitionerYn = rlSectionCtl.getOrderingPractitionerYn() != null ? rlSectionCtl.getOrderingPractitionerYn() : Variables.N;
            String status = rlRequestHeader.getStatus();
            String encounterId = String.valueOf(rlRequestHeader.getEncounterId());
            String orderId = rlRequestHeader.getOrderId();
            String episodeType = rlRequestHeader.getEpisodeType();
            String sourceType = rlRequestHeader.getSourceType();
            String sourceCode = rlRequestHeader.getSourceCode();

            String url = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                    .pathSegment("api", "patient", "findPatientName")
                    .pathSegment(patientId, languageId, episodeType)
                    .toUriString();
            log.debug("Generated URL for source description API call: {}", url);
            HttpResponse<String> response = apiService.makeApiCallForGet(url);
            log.debug("Received response with status code: {}", response.statusCode());
            String patientName = response.body();

            if ((admittingPractitionerYn.equals(Variables.Y) || attendingPractitionerYn.equals(Variables.Y) || orderingPractitionerYn.equals(Variables.Y)) &&
                 notifiFreqForEnc > 0 &&
                 episodeType != null && (episodeType.equals(Variables.I) || episodeType.equals(Variables.O) || episodeType.equals(Variables.H)) &&
                 status != null && (status.equals(Variables.R) || status.equals(Variables.P))) {

                PrEncounter prEncounter = prEncounterRepository.findByPatientIdAndEncounterIdAndFacilityIdWithVisitStatus(
                        patientId, encounterId, facilityId);

                if (prEncounter == null) {
                    prEncounter = prEncounterRepository.findByPatientIdAndEncounterIdAndFacilityIdWithoutVisitStatus(
                            patientId, encounterId, facilityId);
                }
                OrOrder orOrder = orOrderRepository.findByPatientIdAndOrderIdAndFacilityId(patientId, orderId, facilityId);

                String attendPractitionerId = prEncounter.getAttendPractitionerId() != null ? prEncounter.getAttendPractitionerId() : null;
                String admitPractitionerId = prEncounter.getAdmitPractitionerId() != null ? prEncounter.getAdmitPractitionerId() : null;
                String ordPractId = orOrder.getOrdPractId() != null ? orOrder.getOrdPractId() : null;

                String url1 = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
                        .pathSegment("api", "rl-test-results", "get-test-results-for-specimenNo")
                        .queryParam("specimenNo", specimenNo)
                        .toUriString();

                log.debug("Generated URL for getTestResultsForSpecimenNo: {}", url1);
                HttpResponse<String> responseBody = apiService.makeApiCallForGet(url1);


                log.debug("Successfully fetched Test Results for specimenNumber: {}", specimenNo);

                List<Map<String, Object>> rlTestResultList = objectMapper.readValue(responseBody.body(), List.class);

                for (Map<String, Object> testResult : rlTestResultList) {
                    Map<String, Object> idMap = (Map<String, Object>) testResult.get("id");

                    log.info("Processing TestCode: {}" , idMap.get("testCode"));
                    String testCode = (String) idMap.get("testCode");
                    String numericResult = (String) testResult.get("numericResult");
                    String criticalValueYn = (String) testResult.get("criticalValue");
                    String testUnits = (String) testResult.get("testUnits");
                    String releasedDateStr = (String) testResult.get("releasedDate");
                    SimpleDateFormat sdf = new SimpleDateFormat(DateTimeFormat.releaseDateTimeFormat, Locale.ENGLISH);
                    Date releasedDate = sdf.parse(releasedDateStr);

                    Object[] countResult = smsNotiCresRepository.countByFacilityIdAndTestCodeAndEncounterIdAndPatientId(
                            facilityId, testCode, encounterId, patientId
                    );

                    if (countResult.length == 0 || !(countResult[0] instanceof Object[])) {
                        log.error("Insufficient data or invalid result structure for countResult");
                        continue;
                    }

                    Object[] innerCountResult = (Object[]) countResult[0];

                    int count = innerCountResult[0] != null ? ((Number) innerCountResult[0]).intValue() : 0;
                    LocalDateTime lastReleasedDate = innerCountResult[1] != null ? (LocalDateTime) innerCountResult[1] : null;
                    LocalDateTime releasedLocalDate = releasedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();


                    if (count == 0 && numericResult != null && criticalValueYn != null && criticalValueYn.equals("Y")) {
                        addSmsNotiCres(
                                facilityId, ordPractId, patientName, patientId, sourceType, sourceCode, encounterId,
                                sectionCode, specimenNo, releasedLocalDate, testCode, numericResult, testUnits,orderingPractitionerYn,
                                attendPractitionerId, admittingPractitionerYn, admitPractitionerId, attendingPractitionerYn, userId, wsNo
                        );
                    } else if (
                            lastReleasedDate != null &&
                            ChronoUnit.DAYS.between(lastReleasedDate.toLocalDate(), releasedLocalDate.toLocalDate()) > notifiFreqForEnc &&
                            criticalValueYn != null && criticalValueYn.equals("Y") && numericResult != null) {
                        addSmsNotiCres(
                                facilityId, ordPractId, patientName, patientId, sourceType, sourceCode, encounterId,
                                sectionCode, specimenNo, releasedLocalDate, testCode, numericResult, testUnits, orderingPractitionerYn,
                                attendPractitionerId, admittingPractitionerYn, admitPractitionerId, attendingPractitionerYn, userId, wsNo
                        );
                    }
                }
            }
        }
    }

    public void addSmsNotiCres(String facilityId, String practitionerId, String patientName, String patientId, String sourceType, String sourceCode,
                               String encounterId, String sectionCode, String specimenNo, LocalDateTime releasedDate, String testCode, String numericResult,
                               String testUnits, String orderingPractitionerYn, String attendPractitionerId, String admittingPractitionerYn, String admitPractitionerId,
                               String attendingPractitionerYn, String userId, String wsNo) {
        if (orderingPractitionerYn != null && orderingPractitionerYn.equals("Y") && practitionerId != null) {
			smsNotiCresRepository.insertSmsNotiCres(
                    facilityId, practitionerId, patientName, patientId, sourceType, sourceCode, encounterId, sectionCode, specimenNo, releasedDate, testCode, numericResult, testUnits, userId, wsNo
            );
        }

        if (attendingPractitionerYn != null && attendingPractitionerYn.equals("Y") && attendPractitionerId != null) {
			smsNotiCresRepository.insertSmsNotiCres(
                    facilityId, attendPractitionerId, patientName, patientId, sourceType, sourceCode, encounterId, sectionCode, specimenNo, releasedDate, testCode, numericResult, testUnits, userId, wsNo
            );
        }

        if (admittingPractitionerYn != null && admittingPractitionerYn.equals("Y") && admitPractitionerId != null) {
			smsNotiCresRepository.insertSmsNotiCres(
                    facilityId, admitPractitionerId, patientName, patientId, sourceType, sourceCode, encounterId, sectionCode, specimenNo, releasedDate, testCode, numericResult, testUnits, userId, wsNo
            );
        }
    }

    // Procedure name: HIDE_DONOR_DETAILS

    public Map<String, Boolean> hideDonorDetails(String ndDonorSpecimenYn) {
        Map<String, Boolean> result = new HashMap<>();

        boolean isDonorSpecimen = "Y".equals(ndDonorSpecimenYn);

        addFieldProperties(result, "patientId", !isDonorSpecimen, !isDonorSpecimen);
        addFieldProperties(result, "patientName", !isDonorSpecimen, !isDonorSpecimen);
        addFieldProperties(result, "ageYrs", !isDonorSpecimen, !isDonorSpecimen);
        addFieldProperties(result, "ageMonths", !isDonorSpecimen, !isDonorSpecimen);
        addFieldProperties(result, "ageDays", !isDonorSpecimen, !isDonorSpecimen);
        addFieldProperties(result, "gender", !isDonorSpecimen, !isDonorSpecimen);
        addFieldProperties(result, "age", !isDonorSpecimen, !isDonorSpecimen);

        addFieldProperties(result, "patientDetails", null, !isDonorSpecimen);
        addFieldProperties(result, "viewPreviousResult", null, !isDonorSpecimen);
        addFieldProperties(result, "pastNumericResult", null, !isDonorSpecimen);
        addFieldProperties(result, "requestButton", null, !isDonorSpecimen);
        addFieldProperties(result, "userPopMenu", null, !isDonorSpecimen);
        return result;
    }

    public void addFieldProperties(Map<String, Boolean> result, String fieldName, Boolean visible, Boolean enable) {
        if (visible != null) {
            result.put(fieldName + ".visible", visible);
        }
        if (enable != null) {
            result.put(fieldName + ".enable", enable);
        }
    }

    // Procedure name: UPDATE_USER_INPUT_REC_GROUP

    public void updateUserInputRecGroup(String recName, String userId, String functionName, String currentDate,String specimenNo, String patientId, String groupTestCode,
                                        String testCode, String techReviewYn, String pathReviewYn,
                                        String userTechReviewYn, String userPathReviewYn, String mode) {

        if (!recordGroupRedisService.groupExists(recName, userId, functionName, currentDate)) {
            return;
        }

        RecordGroup recordGroup = new RecordGroup(recName);
        List<Map<String, Object>> rows = recordGroupRedisService.fetchAllRecordRow(recName, userId, functionName, currentDate);

		for (Map<String, Object> rowMap : rows) {
			String rowKey = (String) rowMap.get("rowKey");

			RecordRow row = (RecordRow) recordGroupRedisService.fetchRecordRow(recName, functionName, userId, currentDate, Integer.parseInt(rowKey));

            String rowSpecimenNo = (String) row.getColumnValue("Specimen_no");
            String rowPatientId = (String) row.getColumnValue("Patient_id");
            String rowTestCode = (String) row.getColumnValue("Test_code");

            if (Objects.equals(rowSpecimenNo, specimenNo) && rowPatientId.equals(patientId) && rowTestCode.equals(testCode)) {
                if (Variables.T.equals(mode)) {
                    row.setColumnValue("Tech_Review_YN", techReviewYn);
                    row.setColumnValue("User_Tech_Review_YN", userTechReviewYn);
                    break;
                }
                if (Variables.P.equals(mode)) {
                    row.setColumnValue("Path_Review_YN", pathReviewYn);
                    row.setColumnValue("User_Path_Review_YN", userPathReviewYn);
                    break;
                }
            }
        }
    }

    //Procedure name : COMPUTE_RESULT_BY_FORMULA

    public ValidationRequestDTO computeResultByFormula(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException{
        double vNoOfDecimal;
        int vSignificantDigit;
        int vTestResult = 0;
        List<InvestigationResultDTO> listOfTestCodes = validationRequestDTO.getListOfTestCodes();
        for(InvestigationResultDTO testCodeRequestDTO : listOfTestCodes) {
            Map<String, Object> testCodeDetailsFromRlTestCode = validationAndReflexTestsImpl.getTestCodeDescFromRlTestCode(testCodeRequestDTO.getTestCode());
            String functionYn = testCodeDetailsFromRlTestCode.get("function").toString();
            if (YesOrNoValue.YES.getValue().equalsIgnoreCase(functionYn)){
                testCodeRequestDTO.setNumericResult(null);
                Double formulaResult = null;
                List<String> formulaFunctions = rlTestFunctionRepository.findFormulaFunctionByTestCode(testCodeRequestDTO.getTestCode());
                for(String formulaFunction : formulaFunctions){
					Map<String, Double> testResultsMap = validationAndReflexTestsImpl.checkFormulaStringFor2ndLevelReview("RESULT", validationRequestDTO, testCodeRequestDTO.getTestCode(), formulaFunction);
					ValidationAndReflexTestsImpl.controlBlockNdFormulaString = formulaFunction;
					formulaResult = validationAndReflexTestsImpl.calculateFormulaString(vTestResult, validationRequestDTO.getUserId());
                }
                if(formulaResult == null) {
                    testCodeRequestDTO.setNumericResult(null);
                } else {
                    String roundDecimal = testCodeDetailsFromRlTestCode.get("roundDecimal").toString();
                    vNoOfDecimal = Double.parseDouble(testCodeDetailsFromRlTestCode.get("noOfDecimals").toString());
                    vSignificantDigit = Integer.parseInt(testCodeDetailsFromRlTestCode.get("significantDigit").toString());
                    formulaResult = validationAndReflexTestsImpl.checkRoundOfDecimalForReview(formulaResult, roundDecimal, vNoOfDecimal);
                    testCodeRequestDTO.setNumericResult(validationAndReflexTestsImpl.checkSignificantDecimalDigits(formulaResult, vNoOfDecimal,vSignificantDigit));
                }
                if(testCodeRequestDTO.getNumericResult() != null && Double.parseDouble(testCodeRequestDTO.getNumericResult()) < 0) {
                    testCodeRequestDTO.setNumericResult(String.valueOf(Math.abs(Double.parseDouble(testCodeRequestDTO.getNumericResult()))));
                    testCodeRequestDTO.setNumericPrefix("-");
                }
                else {
                    testCodeRequestDTO.setNumericPrefix(null);
                }
            }
        }
        return validationRequestDTO;
    }

    //Procedure: RLTTECRV.MODIFIED_INDICATOR
    public Boolean isModifiedIndicatorVisible(Long specimenNo, String facilityId) {
        boolean isModifiedIndVisible = false;
        if (specimenNo == null) {
            return isModifiedIndVisible;
        }
        int count = getModifyIndicatorCount(specimenNo, facilityId);
		log.debug("Modified Indicator count: {}", count);
        isModifiedIndVisible = count > 0;
		log.debug("Modified Indicator visible: {}", isModifiedIndVisible);
        return isModifiedIndVisible;
    }

    //Procedure: RLTTECRV.RL_MODIFY_INDICATOR
    private int getModifyIndicatorCount(Long pSpecimenNo, String facilityId) {
        if (pSpecimenNo == null || facilityId == null) {
			log.debug("pSpecimenNo or facilityId is null: {} {}", pSpecimenNo, facilityId);
            return 0;
        }
        return rlResultModifyReasonRepository.getModifyIndicatorCount(pSpecimenNo, facilityId);
    }

    //Procedure: RLTTECRV.COUNT_PENDING_SPECIMEN
    public int countPendingSpecimen(String workgroupCode, String assignTo, Long specimenNo,
                                    String facilityId, String sectionCode, String patientId,
                                    String categoryCode, String categoryYear, String categoryNumber) {
        int specimenCount;
        String pAssignTo = smFunctionControlRepository.getAssignToValue();
		log.debug("pAssignTo value: {}", pAssignTo);
        if (workgroupCode == null) {
            if(assignTo != null && specimenNo == null) {
				log.debug("assignTo value and specimenNo is null: {} {}", assignTo, specimenNo);
				specimenCount = "N".equals(pAssignTo)
						? rlTechnicianReviewRepository.countByAssignTo(facilityId, sectionCode, assignTo)
						: rlTechnicianReviewRepository.countByAssignToOrSpecimenInUsers(facilityId, sectionCode, assignTo);
            }
            else if (assignTo != null && specimenNo != null) {
				log.debug("assignTo value and specimenNo is not null: {} {}", assignTo, specimenNo);
				specimenCount = "N".equals(pAssignTo)
						? rlTechnicianReviewRepository.countByAssignToAndSpecimenNo(facilityId, sectionCode, assignTo, specimenNo)
						: rlTechnicianReviewRepository.countByAssignToOrSpecimenInUsersWithSpecimenNo(facilityId, sectionCode, assignTo, specimenNo);
            }
            else if (assignTo == null && specimenNo != null) {
				log.debug("assignTo value is null and specimenNo is not null: {} {}", assignTo, specimenNo);
                specimenCount = rlTechnicianReviewRepository.countBySpecimenNo(facilityId, sectionCode, specimenNo, patientId);
            }
            else {
				log.debug("assignTo value is null and specimenNo is null: {} {}", assignTo, specimenNo);
                specimenCount = rlTechnicianReviewRepository.countBySpecimenNo(facilityId, sectionCode, specimenNo, patientId);
            }
            if (categoryCode != null && categoryYear != null && categoryNumber != null) {
				log.debug("categoryCode, categoryYear, categoryNumber is not null: {} {} {}", categoryCode, categoryYear, categoryNumber);
                Long categorySpecimenNo = getSpecimenFromCategory(categoryNumber, categoryYear, categoryCode, facilityId);
                if (categorySpecimenNo != null) {
                    specimenCount = rlTechnicianReviewRepository.countByCategory(facilityId, sectionCode, categorySpecimenNo, patientId, categoryCode, categoryYear, categoryNumber);
                }
            }
        } else {
			log.debug("workgroupCode is not null: {}", workgroupCode);
            specimenCount = rlTechnicianReviewRepository.countByWorkgroup(facilityId, sectionCode, workgroupCode);
        }
		log.debug("specimenCount: {}", specimenCount);
        return specimenCount;
    }

    //Procedure: RLTTECRV.GET_SPECIMEN_FROM_CATEGORY
    public Long getSpecimenFromCategory(String categoryNumber, String categoryYear, String categoryCode, String facilityId) {
        return rlRequestHeaderRepository.findSpecimenNoByCategory(categoryNumber, categoryYear, categoryCode, facilityId)
                .orElse(null);
    }

	// Procedure name : RL_HAAD_DTLS (DB Procedure)

	public RlHaadDtlsResponseDTO processRlHaadDtls(String ret) {
		RlHaadDtlsResponseDTO response = new RlHaadDtlsResponseDTO();
		if(ret != null) {
			// Split the input string into disease parts
			String[] diseases = ret.split("\\|", 5);

			// Extract disease names and codes
			for (int i = 0; i < diseases.length; i++) {
				String disease = diseases[i];
				if (disease.contains("~")) {
					String[] parts = disease.split("~");

					if (parts.length >= 2) {
						String diseaseName = parts[0];
						String diseaseCode = parts[1];

						switch (i) {
							case 0:
								response.setPDis1(diseaseName);
								response.setPCol1(diseaseCode);
								break;
							case 1:
								response.setPDis2(diseaseName);
								response.setPCol2(diseaseCode);
								break;
							case 2:
								response.setPDis3(diseaseName);
								response.setPCol3(diseaseCode);
								break;
							case 3:
								response.setPDis4(diseaseName);
								response.setPCol4(diseaseCode);
								break;
							case 4:
								response.setPDis5(diseaseName);
								response.setPCol5(diseaseCode);
								break;
						}
					}
				}
			}

			String[] colorCodes = {
					response.getPCol1(),
					response.getPCol2(),
					response.getPCol3(),
					response.getPCol4(),
					response.getPCol5()
			};
			processColorCodes(colorCodes);
			response.setPCol1(colorCodes[0]);
			response.setPCol2(colorCodes[1]);
			response.setPCol3(colorCodes[2]);
			response.setPCol4(colorCodes[3]);
			response.setPCol5(colorCodes[4]);
		}
		return response;

	}

	// Procedure name: rl_get_color_code

	public void processColorCodes(String[] colorCodes) {
		for (int i = 0; i < colorCodes.length; i++) {
			if (colorCodes[i] != null && colorCodes[i].length() >= 6) {
				colorCodes[i] = transformColorCode(colorCodes[i]);
			}
		}
	}

	 String transformColorCode(String colorCode) {
		try {
			String red = colorCode.substring(0, 2);
			String green = colorCode.substring(2, 4);
			String blue = colorCode.substring(4, 6);

			int r = Integer.parseInt(red);
			int g = Integer.parseInt(green);
			int b = Integer.parseInt(blue);

			return String.format("r%02dg%02db%02d", r, g, b);
		} catch (Exception e) {
			return colorCode;
		}
	}

	/**
	 * Procedure : DELTA_REVIEW_COMMENT
	 * Processes delta review comments for a specific patient's test result.
	 * Depending on whether a delta is found, this method will either update or insert
	 * delta detail comments.
	 *
	 * @param patientId              the ID of the patient
	 * @param testCode               the code of the test being reviewed
	 * @param resultCommentCode1     the first result comment code
	 * @param resultCommentCode2     the second result comment code
	 * @param resultCommentCode3     the third result comment code
	 * @param resultCommentCode4     the fourth result comment code
	 * @param specimenRegisteredDate the date the specimen was registered
	 * @param facilityId             the ID of the facility where the test was conducted
	 * @param userId                 the ID of the user performing the action
	 */
	@Override
	public void deltaReviewComment(String patientId, String testCode, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4, Date specimenRegisteredDate, String facilityId, String userId, String wsNo) throws DataAccessException {
		Map<String, Object> deltaCommentMap = getDeltaComment(patientId, testCode);
		String mDeltaFoundYn = deltaCommentMap.get("deltaFoundYn").toString();
		if(YesOrNoValue.YES.getValue().equals(mDeltaFoundYn)){
			updateDeltaDetailsComment(patientId, testCode, specimenRegisteredDate, resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4, facilityId, userId, wsNo);
		}
		else {
			insertDeltaDetailsComment(patientId, testCode, specimenRegisteredDate, resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4, facilityId, userId, wsNo);
		}
	}

	/**
	 * Procedure : GET_DELTA_COMMENT
	 * Retrieves delta comment information for a given patient's test.
	 * Checks if a modified date exists for the patient and test code, indicating
	 * whether a delta value is found. Returns a map containing the result.
	 *
	 * @param patientId the ID of the patient
	 * @param testCode  the code of the test to check for delta changes
	 * @return a map containing:
	 *         - "deltaFoundYn": "Y" if a delta is found, "N" otherwise
	 *         - "specDate": the date the delta was last modified (if found)
	 */
	 Map<String, Object> getDeltaComment(String patientId, String testCode) {
		Date modifiedDate = rlDeltaPercentageRepository.getModifiedDate(patientId, testCode);
		Map<String, Object> deltaCommentMap = new HashMap<>();
		deltaCommentMap.put("deltaFoundYn", modifiedDate != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue());
		deltaCommentMap.put("specDate", modifiedDate);
		return deltaCommentMap;
	}

	/**
	 * Procedure : UPDATE_DELTA_DETAILS_COMMENT
	 * Updates existing delta detail comments for a specific patient's test.
	 * This method is called when a delta value has already been detected for the given test.
	 *
	 * @param patientId          the ID of the patient
	 * @param testCode           the code of the test
	 * @param specimenRegDate    the date the specimen was registered
	 * @param resultCommentCode1 the first result comment code
	 * @param resultCommentCode2 the second result comment code
	 * @param resultCommentCode3 the third result comment code
	 * @param resultCommentCode4 the fourth result comment code
	 * @param facilityId         the ID of the facility where the test was conducted
	 * @param userId             the ID of the user performing the update
	 */
	 void updateDeltaDetailsComment(String patientId, String testCode, Date specimenRegDate, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4, String facilityId, String userId, String wsNo) {
		rlDeltaPercentageRepository.updateDeltaPercentageForDeltaDetailComments(
				resultCommentCode1,
				resultCommentCode2,
				resultCommentCode3,
				resultCommentCode4,
				specimenRegDate,
				userId,
				new Date(),
				wsNo,
				facilityId,
				patientId,
				testCode
		);
	}

	/**
	 * Procedure : INSERT_DELTA_DETAILS_COMMENT
	 * Inserts a new delta detail comment record for a specific patient's test.
	 * This method is called when no prior delta value exists for the given test.
	 *
	 * @param patientId          the ID of the patient
	 * @param testCode           the code of the test
	 * @param specimenRegDate    the date the specimen was registered
	 * @param resultCommentCode1 the first result comment code
	 * @param resultCommentCode2 the second result comment code
	 * @param resultCommentCode3 the third result comment code
	 * @param resultCommentCode4 the fourth result comment code
	 * @param facilityId         the ID of the facility where the test was conducted
	 * @param userId             the ID of the user performing the insertion
	 */
	 void insertDeltaDetailsComment(String patientId, String testCode, Date specimenRegDate, String resultCommentCode1, String resultCommentCode2, String resultCommentCode3, String resultCommentCode4, String facilityId, String userId, String workStationNo) {
		RlDeltaPercentageId rlDeltaPercentageId = new RlDeltaPercentageId();
		rlDeltaPercentageId.setPatientId(patientId);
		rlDeltaPercentageId.setTestCode(testCode);
		RlDeltaPercentage insertRlDeltaPercentage = new RlDeltaPercentage();
		insertRlDeltaPercentage.setId(rlDeltaPercentageId);
		insertRlDeltaPercentage.setResultCommentCode1(resultCommentCode1);
		insertRlDeltaPercentage.setResultCommentCode2(resultCommentCode2);
		insertRlDeltaPercentage.setResultCommentCode3(resultCommentCode3);
		insertRlDeltaPercentage.setResultCommentCode4(resultCommentCode4);
		insertRlDeltaPercentage.setSpecimenDate(specimenRegDate);
		insertRlDeltaPercentage.setAddedById(userId);
		insertRlDeltaPercentage.setModifiedById(userId);
		insertRlDeltaPercentage.setAddedDate(new Date());
		insertRlDeltaPercentage.setModifiedDate(new Date());
		insertRlDeltaPercentage.setAddedAtWsNo(workStationNo);
		insertRlDeltaPercentage.setAddedFacilityId(facilityId);
		insertRlDeltaPercentage.setModifiedAtWsNo(workStationNo);
		insertRlDeltaPercentage.setModifiedFacilityId(facilityId);
		rlDeltaPercentageRepository.save(insertRlDeltaPercentage);
	}



	/**
	 * Procedure : CRITICAL_REVIEW - 1st level review
	 * Performs a critical review of a test result based on its numeric value, the test code, patient details, and other conditions.
	 * If the result is within a critical range, it sets flags and provides comments accordingly.
	 *
	 * Procedure name : Critical Review (1st level review)
	 * @param mode The mode of operation (e.g., "R" for review). Used to determine if the result has been changed.
	 * @param testCode The code for the test being reviewed.
	 * @param sex The sex of the patient (e.g., "M" for male, "F" for female).
	 * @param ageInDays The age of the patient in days.
	 * @param numericResult The numeric test result to be evaluated.
	 * @param numericPrefix A prefix indicating whether the numeric result is positive or negative (e.g., "-" for negative).
	 * @param parameterStopCriStr Optional parameter that may indicate if critical values should stop further processing (can be null).
	 * @param facilityId The ID of the medical facility performing the test.
	 * @param specimenNo The specimen number associated with the test.
	 * @param status The current status of the test result (e.g., "O" for ordered, "H" for handled).
	 * @param criticalValueYn A flag indicating whether the test result is critical (can be null if not provided).
	 *
	 * @return A map containing the following key-value pairs:
	 *         - "status": The updated status of the test result (e.g., "R" for reviewed).
	 *         - "vCriticalValueYn": A flag indicating if the test result is within a critical range ("Y" or "N").
	 *         - "resultCommentDesc2": Description for the second comment (if applicable).
	 *         - "resultCommentDesc3": Description for the third comment (if applicable).
	 *         - "resultCommentDesc4": Description for the fourth comment (if applicable).
	 */

	@Override
	public Map<String, Object> criticalReview(String mode, String testCode, String sex, Integer ageInDays,
											  Double numericResult, String numericPrefix, Optional<String> parameterStopCriStr,
											  String facilityId, String specimenNo, String status, String criticalValueYn) throws DataAccessException {

		Map<String, Object> result = new HashMap<>();
		String vCriticalValueYn = Variables.N;
		String resultCommentCode2 = null;
		String resultCommentCode3 = null;
		String resultCommentCode4 = null;
		String resultCommentDesc2 = "";
		String resultCommentDesc3 = "";
		String resultCommentDesc4 = "";
		String stopCriStr = Optional.ofNullable(parameterStopCriStr)
                .flatMap(opt -> opt)
                .orElse(Variables.N);

		Double lowValueCritical = null;
		Double highValueCritical = null;
		String ndCriticalValueYn = null;
		if (criticalValueYn == null && numericResult != null && (Variables.O.equals(status) || Variables.H.equals(status))) {

			Optional<CriticalRangeDTO> criticalRangeOptional = rlTestCodeRepository.findCriticalRangeByTestCode(testCode);
			if (criticalRangeOptional.isPresent()) {
				CriticalRangeDTO criticalRange = criticalRangeOptional.get();
				lowValueCritical = criticalRange.getLowValueCritical() != null ? criticalRange.getLowValueCritical() : 0.0;
				highValueCritical = criticalRange.getHighValueCritical() != null ? criticalRange.getHighValueCritical() : 0.0;
				String criticalRangeYn = criticalRange.getCriticalRangeYn();

				if ("Y".equals(criticalRangeYn)) {
					String criticalValueCheck = smFunctionControlRepository.findCriticalValueChk().orElse(Variables.N);
					int pNewAgeSexRangeFun = smFunctionControlRepository.getAgeSexRangeFunctionalityCount();
					String ndTestMethodCode = rlReferredTestCodeRepository.findTestMethodCode(testCode, facilityId).orElse(null);
					Integer ndIntervalSeqNo = rlIntervalTestSpecimensRepository.findIntervalSeqNo(specimenNo, facilityId, testCode);

					CriticalRangeDTO effectiveRange = fetchEffectiveCriticalRange(
							testCode, sex, ageInDays, facilityId, specimenNo, criticalValueCheck,
							pNewAgeSexRangeFun, ndTestMethodCode, lowValueCritical, highValueCritical
					);

					if (effectiveRange != null) {
						lowValueCritical = effectiveRange.getLowValueCritical();
						highValueCritical = effectiveRange.getHighValueCritical();
					}
				}

				double adjustedNumericResult = "-".equals(numericPrefix) ? numericResult * -1 : numericResult;

				if ((adjustedNumericResult == lowValueCritical && "<".equals(numericPrefix)) ||
						(adjustedNumericResult < lowValueCritical) ||
						(adjustedNumericResult == highValueCritical && ">".equals(numericPrefix)) ||
						(adjustedNumericResult > highValueCritical)) {
					vCriticalValueYn = Variables.Y;
				}

				if ("Y".equals(vCriticalValueYn)) {
					if ("Y".equals(stopCriStr)) {
						resultCommentDesc2 = null;
						resultCommentDesc3 = null;
						resultCommentDesc4 = null;
					} else {
						resultCommentDesc2 = Variables.CRITICAL_COMMENT_LINE;
						resultCommentDesc3 = Variables.CRITICAL_COMMENT_MSG;
						resultCommentDesc4 = Variables.CRITICAL_COMMENT_LINE;
					}

					if (Variables.R.equals(mode)) {
						result.put("resultChangedYn", Variables.Y);
					}
				} else {
					if (resultCommentCode2 == null && Variables.CRITICAL_COMMENT_LINE.equals(resultCommentDesc2)) {
						resultCommentDesc2 = "";
					}
					if (resultCommentCode3 == null && Variables.CRITICAL_COMMENT_MSG.equals(resultCommentDesc3)) {
						resultCommentDesc3 = "";
					}
					if (resultCommentCode4 == null && Variables.CRITICAL_COMMENT_LINE.equals(resultCommentDesc4)) {
						resultCommentDesc4 = "";
					}
				}

				if (Variables.R.equals(mode)) {
					if (Variables.Y.equals(Optional.ofNullable(ndCriticalValueYn).orElse(Variables.N))) {
						status = Variables.R;
					}
				}
			}
		}

		result.put("status", status);
		result.put("vCriticalValueYn", vCriticalValueYn);
		result.put("resultCommentDesc2", resultCommentDesc2);
		result.put("resultCommentDesc3", resultCommentDesc3);
		result.put("resultCommentDesc4", resultCommentDesc4);
		result.put("lowValueCritical", lowValueCritical);
		result.put("highValueCritical", highValueCritical);

		return result;
	}

    CriticalRangeDTO fetchEffectiveCriticalRange(String testCode, String sex, Integer ageInDays, String facilityId,
													 String specimenNo, String criticalValueCheck, int pNewAgeSexRangeFun,
													 String ndTestMethodCode, Double defaultLow, Double defaultHigh) {
		Integer ndIntervalSeqNo = rlIntervalTestSpecimensRepository.findIntervalSeqNo(specimenNo, facilityId, testCode);

		try {
			if (pNewAgeSexRangeFun == 0) {
				if (Variables.N.equals(criticalValueCheck)) {
					return ndTestMethodCode != null
							? rlAgeSexRangeRepository.findWithDefaultsByTestMethod(testCode, ndTestMethodCode, ndIntervalSeqNo, sex, ageInDays, defaultLow, defaultHigh)
							.orElse(null)
							: rlAgeSexRangeRepository.findWithDefaultsWithoutTestMethod(testCode, sex, ageInDays, defaultLow, defaultHigh)
							.orElse(null);
				} else {
					return ndTestMethodCode != null
							? rlAgeSexRangeRepository.findWithoutDefaultsByTestMethod(testCode, ndTestMethodCode, ndIntervalSeqNo, sex, ageInDays)
							.orElse(null)
							: rlAgeSexRangeRepository.findWithoutDefaultsWithoutTestMethod(testCode, sex, ageInDays)
							.orElse(null);
				}
			} else {
				if (Variables.N.equals(criticalValueCheck)) {
					return ndTestMethodCode != null
							? rlAgeSexRangeFacilityRepository.findWithDefaultsByTestMethod(testCode, facilityId, ndTestMethodCode, ndIntervalSeqNo, sex, ageInDays, defaultLow, defaultHigh)
							.orElseGet(() -> rlAgeSexRangeRepository.findWithDefaultsByTestMethod(testCode, ndTestMethodCode, ndIntervalSeqNo, sex, ageInDays, defaultLow, defaultHigh).orElse(null))
							: rlAgeSexRangeFacilityRepository.findWithDefaultsWithoutTestMethod(testCode, facilityId, sex, ageInDays, defaultLow, defaultHigh)
							.orElseGet(() -> rlAgeSexRangeRepository.findWithDefaultsWithoutTestMethod(testCode, sex, ageInDays, defaultLow, defaultHigh).orElse(null));
				} else {
					return ndTestMethodCode != null
							? rlAgeSexRangeFacilityRepository.findWithoutDefaultsByTestMethod(testCode, facilityId, ndTestMethodCode, ndIntervalSeqNo, sex, ageInDays)
							.orElseGet(() -> rlAgeSexRangeRepository.findWithoutDefaultsByTestMethod(testCode, ndTestMethodCode, ndIntervalSeqNo, sex, ageInDays).orElse(null))
							: rlAgeSexRangeFacilityRepository.findWithoutDefaultsWithoutTestMethod(testCode, facilityId, sex, ageInDays)
							.orElseGet(() -> rlAgeSexRangeRepository.findWithoutDefaultsWithoutTestMethod(testCode, sex, ageInDays).orElse(null));
				}
			}
		} catch (Exception e) {
			log.warn("Exception while fetching critical range for testCode [{}]: {}", testCode, e.getMessage(), e);
			return null;
		}
   }


	/**
	 * Procedure name : GET_REQUEST_STATUS (1st level review)
	 * Retrieves the status of a request for a given patient and specimen.
	 * If there are no pending requests, it returns a flag indicating success.
	 * If there are pending requests, it returns a flag indicating failure.
	 *
	 * @param patientId The unique ID of the patient.
	 * @param specimenNo The specimen number associated with the request.
	 * @param facilityId The ID of the facility where the request is being processed.
	 * @param languageId The language ID for error messages.
	 *
	 * @return A string indicating the request status:
	 *         - "Y" if there are no pending requests.
	 *         - "N" if there are pending requests.
	 *
	 * @throws BusinessException if an error occurs while accessing the data or if there are specific database-related issues.
	 */

	public String getRequestStatus(String patientId, Long specimenNo, String facilityId, String languageId) {
		try {
			Integer count = rlRequestDetailsRepository.countPendingRequests(
					patientId, specimenNo, facilityId);

			return (count == null || count == 0) ? Variables.Y : Variables.N;

		} catch (EmptyResultDataAccessException e){
			throw new BusinessException(ErrorCodes.ERROR_RL1078,
					ErrorCodes.ERROR_RL1078 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
		}
		catch (Exception e) {
			if (e.getMessage().contains("ORA-00054")) {
				throw new BusinessException(ErrorCodes.ERROR_SY0128,
						ErrorCodes.ERROR_SY0128 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0128, languageId));

			} else {
				throw new BusinessException(ErrorCodes.ERROR_SY0127,
						ErrorCodes.ERROR_SY0127 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
			}
		}
	}

	/**
	 * Procedure name : UPDATE_REQUEST_HEADER (1st level review)
	 * Updates the request header based on the patient's specimen and various input parameters.
	 * Depending on the request status, it updates the header to a "resulted" or "other" status
	 * and performs any necessary follow-up actions, such as inserting results into the send reference
	 * results table if applicable.
	 *
	 * @param patientId The unique ID of the patient.
	 * @param specimenNo The specimen number associated with the request.
	 * @param facilityId The ID of the facility where the request is processed.
	 * @param userId The ID of the user performing the update.
	 * @param languageId The language ID for error messages.
	 * @param wsNo The worksite number associated with the request.
	 * @param sectionCode The section code of the request.
	 * @param locationAccessType The type of location access.
	 * @param performSiteCode The code of the site performing the action.
	 *
	 * @throws BusinessException if an error occurs during the update or database-related issues:
	 *         - Error code `ERROR_RL1078` if no header information is found.
	 *         - Error code `ERROR_SY0128` for lock-related issues (e.g., "ORA-00054").
	 *         - Error code `ERROR_SY0127` for other general exceptions.
	 */

	@Transactional
	public void updateRequestHeader(String patientId, Long specimenNo, String facilityId, String userId, String languageId, String wsNo, String sectionCode, String locationAccessType,
									String performSiteCode) {
		try {
			Long maxDtlLineNo = rlRequestHeaderRepository.findMaxDtlLineNo(
					specimenNo, facilityId, sectionCode, locationAccessType, performSiteCode);
			String requestStatus = getRequestStatus(patientId, specimenNo, facilityId, languageId);

			Object[] headerInfo = rlRequestHeaderRepository.findRequestHeaderForUpdate(
					patientId, specimenNo, facilityId);

			if (headerInfo == null || headerInfo.length == 0) {
				throw new BusinessException(ErrorCodes.ERROR_RL1078,
						ErrorCodes.ERROR_RL1078 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
			}

			Object[] innerResult = (headerInfo != null && headerInfo.length > 0) ? (Object[]) headerInfo[0] : null;

			String currentStatus = innerResult[0] != null ? innerResult[0].toString() : null;
			String resultsSentYn = innerResult[1] != null ? innerResult[1].toString() : null;


			if (Variables.Y.equals(requestStatus)) {
				rlRequestHeaderRepository.updateToResultedStatus(
						patientId, specimenNo, facilityId,
						maxDtlLineNo, userId, wsNo);

				if (Variables.N.equals(resultsSentYn)) {
					insertIntoSendReflResult(patientId, specimenNo);
				}
			} else {
				rlRequestHeaderRepository.updateToOtherStatus(
						patientId, specimenNo, facilityId,
						maxDtlLineNo, userId, wsNo);
			}

		} catch (EmptyResultDataAccessException e){
			throw new BusinessException(ErrorCodes.ERROR_RL1078,
					ErrorCodes.ERROR_RL1078 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
		} catch (Exception e) {
			if (e.getMessage().contains("ORA-00054") ||
					e.getMessage().contains("Lock wait timeout")) {
				throw new BusinessException(ErrorCodes.ERROR_SY0128,
						ErrorCodes.ERROR_SY0128 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0128, languageId));
			} else {
				throw new BusinessException(ErrorCodes.ERROR_SY0127,
						ErrorCodes.ERROR_SY0127 +"- "+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));			}
		}
	}

	private void insertIntoSendReflResult(String patientId, Long specimenNo) {
		//This method returns null since the logical lines are commented out as per pl/sql procedure named: insert_into_send_refl_result
	}

	public void getMdroYn(com.emlis.common.dto.RlTestResultDTO dto) {
		if (dto.getResultCommentCode1() != null) {
			String mdroYn = allowableCommentCodeRepository
					.findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode1(), dto.getTestCode());
			dto.setNdMdroYn1(mdroYn != null ? mdroYn : "N");
		}
		if (dto.getResultCommentCode2() != null) {
			String mdroYn = allowableCommentCodeRepository
					.findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode2(), dto.getTestCode());
			dto.setNdMdroYn2(mdroYn != null ? mdroYn : "N");
		}
		if (dto.getResultCommentCode3() != null) {
			String mdroYn = allowableCommentCodeRepository
					.findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode3(), dto.getTestCode());
			dto.setNdMdroYn3(mdroYn != null ? mdroYn : "N");
		}
		if (dto.getResultCommentCode4() != null) {
			String mdroYn = allowableCommentCodeRepository
					.findMdroYnByAllowableCommentCodeAndTestCode(dto.getResultCommentCode4(), dto.getTestCode());
			dto.setNdMdroYn4(mdroYn != null ? mdroYn : "N");
		}
	}


	/*public String flStoreAgeRangeInResult(RlTestResultDTO dto, boolean ageSexRangeEnabled, String sex, int incrRefRangeComment)
			throws IOException, InterruptedException {

		String totalAgeInDays = resultEntryService.getTotalAgeInDays(dto.getPatientId());
		String vStat = "N";
		Long lowValueNormal = null;
		Long highValueNormal = null;
		String highLowInd = null;
		String reportRefComment = null;

		// Handle reference range comment increment
		if (incrRefRangeComment > 0) {
			reportRefComment = dto.getTestRefRangeComment();
		}

		// Main condition check for high_low_ind and status
		if (dto.getHighLowInd() == null && dto.getNumericResult() != null
				&& ("O".equals(dto.getStatus()) || "H".equals(dto.getStatus()))) {

			String value = ageSexRangeEnabled ? YES : NO;

			if (YES.equalsIgnoreCase(value)) {
				String normalizedSex = (sex == null || sex.isEmpty()) ? "M" : sex;
				if (Arrays.asList(Sex.M, Sex.F, Sex.U).contains(normalizedSex)) {
					AgeRangeResponseDTO ageRangeResult = (AgeRangeResponseDTO) flGetAgeRangeForReporting(
							dto.getTestCode(),
							dto.getNdTestMethodCode(),
							dto.getNdIntervalSeqNo(),
							dto.getAddedFacilityId(),
							sex,
							totalAgeInDays
					);

					if (ageRangeResult != null && "Y".equalsIgnoreCase(ageRangeResult.getStatus())) {
						dto.setAgeRangeLow(ageRangeResult.getLowValue());
						dto.setAgeRangeHigh(ageRangeResult.getHighValue());
						dto.setTestRefRangeComment(null);
					} else {
						dto.setTestRefRangeComment(dto.getTestRefRangeComment());
						resultEntryService.setAgeRangeFromTestCode(dto);
					}
				}
			} else {
				resultEntryService.setAgeRangeFromTestCode(dto);
			}
		}

		// Handle test reference range comment
		if (dto.getAgeRangeLow() != null || dto.getAgeRangeHigh() != null) {
			dto.setTestRefRangeComment(null);
		} else {
			dto.setTestRefRangeComment(dto.getTestRefRangeComment());
		}

		Double numericResult = resultEntryService.parseNumericResult(dto.getNumericResult(), dto.getNumericPrefix());
		// Determine high/low indicator
		if (numericResult != null && dto.getAgeRangeLow() != null && dto.getAgeRangeHigh() != null) {
			if (numericResult.equals(dto.getAgeRangeLow()) && "<".equals(dto.getNumericPrefix())) {
				highLowInd = Variables.L;  // Assuming L is the low value indicator
			} else if (numericResult < dto.getAgeRangeLow()) {
				highLowInd = Variables.L;
			} else if (numericResult.equals(dto.getAgeRangeHigh()) && ">".equals(dto.getNumericPrefix())) {
				highLowInd = Variables.H;  // Assuming H is the high value indicator
			} else if (numericResult > dto.getAgeRangeHigh()) {
				highLowInd = Variables.H;
			} else {
				highLowInd = null;
			}
		}

		// Handle reference range comment increment
		if (incrRefRangeComment > 0) {
			dto.setTestRefRangeComment(reportRefComment);
		}

		return highLowInd;
	}*/




	/**
	 * PL/SQL Procedure: CHECK_CLINICAL_COMMENTS
	 * <p>
	 * Checks if a given value matches (or does not match) a set of clinical comment codes.
	 * Equivalent logic of PL/SQL:
	 * - If op is 'EQ' -> check if value is in (comment1, comment2, comment3)
	 * - Else -> check if value is NOT in (comment1, comment2, comment3)
	 *
	 * @param operator Comparison op: 'EQ' for equals, any other for not equals
	 * @param value    The value to compare
	 * @param comment1 First comment code (nullable)
	 * @param comment2 Second comment code (nullable)
	 * @param comment3 Third comment code (nullable)
	 * @return "Y" if condition satisfied, otherwise "N"
	 */
	@Override
	public String checkClinicalComments(String operator, String value, String comment1, String comment2, String comment3) {

		List<String> comments = Arrays.asList(
				Objects.requireNonNullElse(comment1, Variables.ZYXW),
				Objects.requireNonNullElse(comment2, Variables.ZYXW),
				Objects.requireNonNullElse(comment3, Variables.ZYXW)
		);

		boolean conditionMatched;
		if (Variables.EQ.equalsIgnoreCase(operator)) {
			conditionMatched = comments.contains(value);
		} else {
			conditionMatched = !comments.contains(value);
		}

		return conditionMatched ? Variables.Y : Variables.N;
	}

	/* PROCEDURE NAME : UPDATE_INTERVAL_TESTS first level review */
	@Override
	public void updateIntervalTest(Long testSpecimenNo, String groupTestCode, String testCode, String status,
								   String mode, String facilityId, Long specimenNo) throws DataAccessException {
		mode = (mode == null) ? Variables.N : mode;

		if ("R".equalsIgnoreCase(mode)) {

			// Step 1: Get interval_test_specimen_no (equivalent to l_d_no)
			Long intervalTestSpecimenNo = rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNum(
					specimenNo, testCode, groupTestCode, facilityId
			);

			if (intervalTestSpecimenNo == null) {
				// Log or handle this gracefully
				return;
			}

			// Step 2: Update status for current specimen
			rlIntervalTestSpecimensRepository.updateTestSpecimenStatus(
					status, testSpecimenNo, facilityId, testCode);

			List<IntervalTestSpecimenDto> resultsC3 = rlIntervalTestSpecimensRepository
					.findMatchingSpecimens(testSpecimenNo, facilityId, Long.valueOf(specimenNo));  // Assumes this excludes current specimen

			for (IntervalTestSpecimenDto cnt : resultsC3) {
				String resultStatus = rlRequestDetailRepository.findResultStatusOrDefault(
                        cnt.getSpecimenNo(), facilityId, cnt.getGroupTestCode());

				if (resultStatus != null && !resultStatus.equals(cnt.getStatus())) {
					rlIntervalTestSpecimensRepository.updateStatusBySpecimenNoAndFacilityIdAndTestCode(
							status, cnt.getSpecimenNo(), facilityId, cnt.getTestCode());
				}
			}
		}
	}




	/**
	 * procedures: CHECK_SAT_BLOCK_STATUS_NULL for First Level Review
	 * <p>
	 * This method sequentially calls multiple service methods to evaluate if any of the blocks
	 * (SNOMD, text-based, or OGSM) are active (i.e., returning a 'Y' status).
	 * If any such block is active, it updates the `matSatNullYn` flag accordingly.
	 * <p>
	 * Additionally, if the final OGSM block is active and the `resultReleaseTypeInd`
	 * is not equal to 'F', it considers the record blocked (returns 'Y').
	 *
	 * @param matSatNullYn         the initial SAT block flag (usually 'Y' or 'N')
	 * @param facilityId           the identifier of the facility (e.g., test center or lab)
	 * @param languageId           the language context used for querying localized data
	 * @param testCode             the specific test code for which the block check is performed
	 * @param resultReleaseTypeInd indicator of the result release type (e.g., 'F' for Final)
	 * @return updated SAT block status flag ('Y' for blocked, 'N' for not blocked)
	 */
	 String flCheckStatBlockStatusNull(String matSatNullYn, String facilityId, String languageId,
											  String testCode, String resultReleaseTypeInd) {
		String vStat = resultEntryService.postQuerySnomdBlock(matSatNullYn, matSatNullYn, matSatNullYn, matSatNullYn, facilityId,
				languageId);
		if (Variables.Y.equals(vStat)) {
			matSatNullYn = Variables.N;
		}
		Map<String, String> result = resultEntryService.postQueryTextBlock(vStat, testCode, languageId, vStat, facilityId);
		vStat = result.get(VSTAT);
		if (Variables.Y.equals(vStat)) {
			matSatNullYn = Variables.N;
		}
		vStat = resultEntryService.postQueryForOgsmBlock(facilityId, vStat, languageId);
		if (Variables.Y.equals(vStat)) {
			matSatNullYn = Variables.N;
			if (!Variables.F.equals(resultReleaseTypeInd)) {
				matSatNullYn = Variables.Y;
			}
		}
		return matSatNullYn;
	}




	/* PROCEDURE NAME : BL_INTERFACE_DETAIL_INSERT first level review */
	public void flBlInterfaceDetailsInsert(String longDesc, String vPrefPhysicianId, String vBillingTxn,
										 Integer vNdLineNum, Integer ndOrderId, String vRelexYn, String episodeType, String pBlInstalled,
										 String testCode, String chgMode, String linkedpatId, String patientId, Integer episodeNo, Integer tfrVisitNo,
										 String facilityId, String specRegDate, String languageId, String consultantCode, String orderCatLog,
										 String specimenNo, String sectionCode, String catalogCode, String user, String wsNo, String billYn) throws ParseException {

		String lEpisodeType = episodeType;
		Integer vOrderId = null;
		Integer pOrderLineNum = null;
		String testCatalogCode = null;
		Integer vVisitId = null;
		Integer vEpisodeNo = null;
		String vPatientId = null;
		OrderCatalogRequestDTO requestDto = new OrderCatalogRequestDTO();
		OrderCatalogResponseDTO responseDto = new OrderCatalogResponseDTO();
		ServiceStringDetailsResponseDTO servicStringDetails = new ServiceStringDetailsResponseDTO();
		ServicePanelDetailsResponsDTO catalogDet = new ServicePanelDetailsResponsDTO();
		requestDto.setModuleId("RL");
		requestDto.setItemCode(testCode);
		requestDto.setEpisodeType(lEpisodeType);
		String reasonCode = rlRequestDetailsRepository.findReasonCodeBySpecimenNo(specimenNo);

		responseDto = resultReleaseService.getOrderCatalogDetails(requestDto);
		if (responseDto.getErrorText() != null || responseDto.getErrCode() != null
				|| responseDto.getSysMessageId() != null) {
			log.error("Failed to fetch order catalog details");
		}
		if (Variables.Y.equals(pBlInstalled) && Variables.Y.equals(billYn)) {
			String pChangeStage = responseDto.getChargingStage();
			if ("RST".equals(pChangeStage)) {
				pChangeStage = "CMP";
			}
			if ("S".equals(responseDto.getServPanelInd()) || "L".equals(responseDto.getServPanelInd())) {
				if (Arrays.asList(Variables.CMP, Variables.RST, Variables.ORD, Variables.REG).contains(vBillingTxn)) {
					if (ndOrderId != null) {
						vOrderId = ndOrderId;
						pOrderLineNum = vNdLineNum;
						testCatalogCode = responseDto.getOrderCatalogCode();
					} else {
						testCatalogCode = testCode;
					}
				} else if (Arrays.asList(Variables.REG).contains(vBillingTxn)) {
					if (ndOrderId != null) {
						vOrderId = ndOrderId;
						pOrderLineNum = vNdLineNum;
						testCatalogCode = responseDto.getOrderCatalogCode();
					} else {
						testCatalogCode = testCode;
					}
				}

				if (Variables.R.equals(lEpisodeType) && Variables.B.equals(chgMode)) {
					vPatientId = linkedpatId;
					vEpisodeNo = 0;
					vVisitId = 0;
				} else {
					vPatientId = patientId;
					vEpisodeNo = episodeNo;
					vVisitId = tfrVisitNo;
				}

				String vStat = resultReleaseServiceImpl.recGroupExist("BILLING_PANEL") ? Variables.Y : Variables.N;
				String vPanelStr = null;
				if (Variables.Y.equals(vStat)) {
					vPanelStr = resultReleaseServiceImpl.fetchRecGroup("BILLING_PANEL");
				}
			}
		}

		String vStat = resultReleaseServiceImpl.recGroupExist("BILLING_PANEL") ? Variables.Y : Variables.N;
		String vPanelStr = null;
		if ("Y".equals(vStat)) {
			vPanelStr = resultReleaseServiceImpl.fetchRecGroup("BILLING_PANEL");
			System.out.println("Panel String: " + vPanelStr);
		}
		if ("S".equals(catalogDet.getPanelStr())) { // Test Status : Completed

			String serviceString = vPanelStr;
			servicStringDetails = resultReleaseServiceImpl.getServiceStringDetails(serviceString);
		}

		String pOrderId01 = rlRequestHeaderRepository.findOrderId(specimenNo, facilityId, sectionCode);
		if (pOrderId01 != null) {
			testCatalogCode = responseDto.getOrderCatalogCode();
		} else {
			testCatalogCode = testCode;
		}

		PopulateInterfacedRecsRequestDTO request = new PopulateInterfacedRecsRequestDTO();
		request.setTransactionType(vBillingTxn);
		request.setFacilityId(facilityId);
		request.setEpisodeType(episodeType);
		request.setEpisodeId(episodeNo);
		request.setVisitId(String.valueOf(tfrVisitNo));
		request.setEncounterId(0);
		request.setAcctSeqNo(0);
		request.setOrderId(vOrderId);
		request.setOrderLineNum(pOrderLineNum);
		request.setSubsModuleId(Variables.RL);
		request.setSubsRegnNum(specimenNo);
		request.setSubsRegnLineNum(vNdLineNum);
		request.setServPanelInd(responseDto.getServPanelInd());
		request.setServPanelCode(vPanelStr);
		request.setChargingStage(null);
		request.setItemCode(testCatalogCode);
		request.setItemDesc(longDesc);
		request.setServQty(1);
		request.setPhysicianId(vPrefPhysicianId);
		SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_FORMAT);
		Date parsedDate = formatter.parse(specRegDate); // Convert String to Date
		request.setChargeDateTime(parsedDate);
		request.setServedPanelQty(1);
		request.setUomCode(null);
		request.setPractStaffInd(Variables.P);
		request.setOverriddenExclInclInd(catalogDet.getExclInclInd());
		request.setActionReasonCode(reasonCode);
		request.setUser(user);
		request.setWsNo(wsNo);
		request.setFutureOrderYn(null);
		request.setDailyProcessChargeInd(Variables.S);
		request.setBedTypeCode("9");
		PopulateInterfacedRecsResponseDTO populateInterfaceResponse = resultReleaseServiceImpl.populateInterfacedRecs(request); // Test Status :
		// Completed
		// Tested
		// working
		if (populateInterfaceResponse.getErrorText() != null || populateInterfaceResponse.getErrCode() != null
				|| populateInterfaceResponse.getSysMessageId() != null) {
			log.error("Failed to fetch order catalog details");
		}
	}

	boolean isTextBlockChanged(InvestigationResultDTO testCodeAndGroupCode, Long specimenNumber) {
		int currentSize = testCodeAndGroupCode.getRlTextResultDTOList() != null ? testCodeAndGroupCode.getRlTextResultDTOList().size() : 0;
		if(currentSize == 0) return false;
		List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCodeAndGroupCode.getTestCode());
		int existingSize = existingTextResult != null ? existingTextResult.size() : 0;
		return  existingSize != currentSize;
	}

	//procedure used : VALIDATE_BEFORE_COMMIT for first level review
	public ValidateBeforeCommitOutput validateBeforeCommit(ValidateBeforeCommitInput validateBeforeCommitInput, String callingFunction) throws InterruptedException, IOException, ParseException {
		Long specimenNo = validateBeforeCommitInput.getSpecimenNo();
		String patientId = validateBeforeCommitInput.getPatientId();
		String sectionCode = validateBeforeCommitInput.getSectionCode();
		String facilityId = validateBeforeCommitInput.getFacilityId();
		String remarkCode = validateBeforeCommitInput.getRemarkCode();
		String remarkText = validateBeforeCommitInput.getRemarkText();
		String user = validateBeforeCommitInput.getUser();
		String operatingFacilityId = validateBeforeCommitInput.getOperatingFacilityId();
		Long modifyLogSeqNo = validateBeforeCommitInput.getModifyLogSeqNo();
		String essentialYn = validateBeforeCommitInput.getEssentialYn();
		RequestHeader reqHead = rlRequestHeaderRepository.getRequestHeaderBySpecimenNo(specimenNo);
		Optional<RlRequestHeader> rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(validateBeforeCommitInput.getSpecimenNo(), validateBeforeCommitInput.getFacilityId());

		String anatomyUserMarkerCode = reqHead.getAnatomyUserMarkerCode();
		Object[] obj = rlSectionCtlRepository.findSectionControlValues(sectionCode);
		String includeSampleCategory = obj[0].toString();
		Optional<String> parameterStopCriStr = smFunctionControlRepository.getStopCriticalStr();

		String mirrorNdIntervalTestYn = resultEntryService.checkIntervalSpecimen(String.valueOf(validateBeforeCommitInput.getSpecimenNo()), validateBeforeCommitInput.getOperatingFacilityId());
		if (Variables.Y.equalsIgnoreCase(includeSampleCategory) && anatomyUserMarkerCode == null) {
			throw new BusinessException(
					ErrorCodes.ERROR_RL7833,
					ErrorCodes.ERROR_RL7833 + "- " + resultReleaseServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7833, validateBeforeCommitInput.getLanguageId())
			);
		}
		ResultChangeOutput rcrOutput = resultReleaseServiceImpl.resultChangeRecGroup(" ", " ", Variables.O, Variables.C, validateBeforeCommitInput.getUser()); //By default empyt string is passing in the procedure
		String lModifyComponentsInd;
		String lOldNumericResult;
		String lOldNumericPrefix;
		List<InvestigationResultDTO> testCodes = validateBeforeCommitInput.getTestCodes();
		String ndAnalyzerResultYn = null;
		String vTechReviewYn = null;
		String vPathReviewYn = null;
		String vUserTechReviewYn = null;
		String vUserPathReviewYn = null;
		String mDeltaFoundYn = null;
		String mPrevDeltaResult = null;
		Date mSpecDate = new Date();
		String lvRuleReviewIndicator = null;
		String ndInsertAbnormalReviewYN = null;
		String ndInsertNormalReviewYN = null;
		Map<String, Object> applyTestRulesMap = new HashMap<>();
		Map<String, Object> testCodeDescFromRlTestCode;
		List<InvestigationResultDTO> investigationList = new ArrayList<>();
		for (InvestigationResultDTO value : testCodes) {
			if(value.getGroupCode() == null) {
				value.setGroupCode(value.getTestCode());
			}
			RlTestResult rlTestResult = rlTestResultRepository.getTestDetailsForEyeIcon(value.getTestCode(), specimenNo.toString(), value.getGroupCode());
			RlTestCode testCodeMaster = value.getRlTestCode();
			String status = value.getStatus();
			String testCode = value.getTestCode();
			String groupTestCode = value.getGroupCode();
			vPathReviewYn = value.getVPathReviewYN();
			vUserPathReviewYn = StringUtils.isNotBlank(value.getVPathReviewYN()) ? Variables.Y: Variables.N;
			String markedPathStatus = StringUtils.isNotBlank(value.getMarkedPathStatus()) ? value.getMarkedPathStatus() : rlTestResult.getMarkedPathStatus();
			testCodeDescFromRlTestCode = resultEntryService.getTestCodeDesc(testCode);
			String deltaOrgCheckYn = helperService.safeCastObjectToString(testCodeDescFromRlTestCode.get("deltaOrgCheck"));
			String deltaCommCheckYn = helperService.safeCastObjectToString( testCodeDescFromRlTestCode.get("deltaCommCheck"));
			CheckPreviousResultInputDTO dto = new CheckPreviousResultInputDTO();
			value.setNumericResult0(rlTestResult.getNumericResult());
			value.setNumericPrefix0(StringUtils.isBlank(rlTestResult.getNumericPrefix()) ? "": rlTestResult.getNumericPrefix());
			value.setResultCommentCode10(rlTestResult.getResultCommentCode1());
			value.setResultCommentCode20(rlTestResult.getResultCommentCode2());
			value.setResultCommentCode30(rlTestResult.getResultCommentCode3());
			value.setResultCommentCode40(rlTestResult.getResultCommentCode4());
			value.setResultCommentDesc10(rlTestResult.getResultCommentDesc1());
			value.setResultCommentDesc20(rlTestResult.getResultCommentCode2());
			value.setResultCommentDesc30(rlTestResult.getResultCommentDesc3());
			value.setResultCommentDesc40(rlTestResult.getResultCommentDesc4());
			value.setNdSatYn(isTextBlockChanged(value, specimenNo) ? Variables.Y : Variables.N);
			String prevResultChanged = resultReleaseService.checkPreviousResult(value, String.valueOf(specimenNo), testCode, facilityId);
			String resultChangedYn = prevResultChanged;
			if (Variables.Y.equals(resultChangedYn)) {
				if ("Y".equals(validateBeforeCommitInput.getNdModifyResultYn())
						&& Variables.Y.equals(validateBeforeCommitInput.getModifyAbnormalResultYn())
						&& (Variables.R.equals(value.getStatus())
						|| Variables.P.equals(value.getStatus()))
						&& (validateBeforeCommitInput.getRemarkText() != null)) {

					if (!(Objects.equals(value.getNumericPrefix(),
							rlTestResult.getNumericPrefix()))
							|| (Objects.equals(value.getNumericResult(),
							rlTestResult.getNumericResult()))) {
						lModifyComponentsInd = Variables.NM;
						lOldNumericPrefix = rlTestResult.getNumericPrefix();
						lOldNumericResult = rlTestResult.getNumericResult();
					} else {
						lModifyComponentsInd = null;
						lOldNumericPrefix = null;
						lOldNumericResult = null;
					}
					value.setModified(Variables.Y);
					value.setModifyLogSeqNo(resultEntryRepository.getNextModifyLogSequenceNo());
					resultEntryService.insertOrUpdateModifyReason(specimenNo, patientId,
							groupTestCode, testCode, remarkCode, remarkText, rlTestResult.getReleasedById(), rlTestResult.getReleasedDate(),
							lOldNumericPrefix, lOldNumericResult, lModifyComponentsInd, facilityId, validateBeforeCommitInput.getWsNo(), facilityId,
							user);
				}
			}
			String resultNullYn = resultEntryService.getCheckResultNull(value, patientId, String.valueOf(specimenNo), facilityId, null, validateBeforeCommitInput.getLanguageId());

			if(Variables.A.equals(status)) {
				prevResultChanged = Variables.Y;
				value.setStatus(Variables.R);
			}
			if(status == null) {
				prevResultChanged = Variables.Y;
				value.setStatus(Variables.R);
			}
			if (Variables.Y.equalsIgnoreCase(resultNullYn) && Variables.Y.equalsIgnoreCase(testCodeMaster.getEssential())) {
				value.setStatus(null);
				prevResultChanged = Variables.N;
			}


			if(Variables.Y.equals(prevResultChanged) && Variables.Y.equals(testCodeMaster.getNumericResultYn())){
				String numericResultStr = value.getNumericResult();
				if(StringUtils.isNotBlank(numericResultStr)){
					Double numericResult = Double.valueOf(numericResultStr);
					String numericPrefix = value.getNumericPrefix();
					Map<String,Object>  crticalReviewMap = 	criticalReview(Variables.R, testCode, validateBeforeCommitInput.getGender(), validateBeforeCommitInput.getTotalAgeInDays(), numericResult, numericPrefix, parameterStopCriStr,
							facilityId, specimenNo.toString(), value.getStatus(), rlTestResult.getCriticalValue());
					String lowValueCriticalObj  =  helperService.safeCastObjectToString(crticalReviewMap.get("lowValueCritical"));
					String highValueCriticalObj = helperService.safeCastObjectToString(crticalReviewMap.get("highValueCritical"));
					value.setLowValueCritical(helperService.parseBigDecimalSafe(lowValueCriticalObj, null));
					value.setHighValueCritical(helperService.parseBigDecimalSafe(highValueCriticalObj, null));
				}
			}
			if (value.getResultCommentCode1() != null) {
				HoldTabRequestDTO tabRequestDto = new HoldTabRequestDTO();
				InvestigationDTO investigationDTO = new InvestigationDTO();
				holdAndSaveService.getBloodGroupdRhesusCheck(tabRequestDto, investigationDTO);
			}
			value.setPreviousResultChangedYn(prevResultChanged);
			if (Variables.Y.equals(prevResultChanged)) {  //--------- A
				ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
				validationRequestDTO.setPatientId(patientId);
				validationRequestDTO.setSex(validateBeforeCommitInput.getGender());
				validationRequestDTO.setUserId(user);
				validationRequestDTO.setPerformSiteCode(validateBeforeCommitInput.getPerformSiteCode());
				validationRequestDTO.setSectionCode(sectionCode);
				validationRequestDTO.setSourceCode(validateBeforeCommitInput.getSourceCode());
				validationRequestDTO.setNation(validateBeforeCommitInput.getNationalityCode());
				validationRequestDTO.setSpecimenNo(String.valueOf(specimenNo));
				validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
				validationRequestDTO.setFacilityId(facilityId);
				validationRequestDTO.setLanguageId(validateBeforeCommitInput.getLanguageId());
				validationRequestDTO.setWsNo(validateBeforeCommitInput.getWsNo());
				validationRequestDTO.setApplicationVersion(Variables.APPLICATION_VERSION);
				validationRequestDTO.setRuleReviewIndicator(lvRuleReviewIndicator);
				value.setTestMethodCode(testCodeMaster.getTestMethod());
				rlRequestHeader.ifPresent(validationRequestDTO::setRlRequestHeader);
				applyTestRulesMap = validationAndReflexTestsImpl.flrApplyTestRules(testCode, validationRequestDTO.getSpecimenNo(), validationRequestDTO.getPatientId(), Variables.R, validationRequestDTO, value, DateUtils.getCurrentDate());
				lvRuleReviewIndicator = validationRequestDTO.getRuleReviewIndicator();
				boolean condition =
						(Variables.Y.equals(testCodeMaster.getTechPathReviewYn()) && (Variables.T.equals(rlTestResult.getTechStatus() != null ? rlTestResult.getTechStatus() : "*"))) ||
								(Variables.Y.equals(testCodeMaster.getDeltaPathReview()) && (Variables.D.equals(rlTestResult.getDeltaStatus() != null ? rlTestResult.getDeltaStatus() : "*"))) ||
								(Variables.Y.equals(testCodeMaster.getDeltaOrgPathReview()) && (Variables.D.equals(rlTestResult.getDeltaStatus() != null ? rlTestResult.getDeltaStatus() : "*"))) ||
								(Variables.Y.equals(testCodeMaster.getDeltaCommPathReview()) && (Variables.D.equals(rlTestResult.getDeltaStatus() != null ? rlTestResult.getDeltaStatus() : "*"))) ||
								(Variables.Y.equals(testCodeMaster.getQltyPathReview()) && (Variables.Q.equals(rlTestResult.getQltyStatus() != null ? rlTestResult.getQltyStatus() : "*"))) ||
								(Variables.Y.equals(testCodeMaster.getCommentPathReview()) && (Variables.C.equals(rlTestResult.getCmntStatus() != null ? rlTestResult.getCmntStatus() : "*"))) ||
								(Variables.Y.equals(testCodeMaster.getResultCommentPathReview()) && (Variables.S.equals(rlTestResult.getRsltStatus() != null ? rlTestResult.getRsltStatus() : "*"))) ||
								((Variables.A.equals(value.getRulePathReviewType() != null ? value.getRulePathReviewType() : Variables.X) &&
										(Variables.L.equals(value.getRuleStatus() != null ? value.getRuleStatus() : "*"))) ||
								(Variables.A.equals(rlTestResult.getMarkedPathStatus() != null ? rlTestResult.getMarkedPathStatus() : "!")) ||
								(Variables.Y.equals(value.getNdSpecRulePathReviewYn() != null ? value.getNdSpecRulePathReviewYn(): Variables.N) &&
										Variables.M.equals(value.getSpecRuleStatus() != null ? value.getSpecRuleStatus() : "*")) ||
								(Variables.Y.equals(testCodeMaster.getPreliminaryRelease() != null ? testCodeMaster.getPreliminaryRelease() : Variables.N) &&
										Variables.TR.equals(testCodeMaster.getPreliminaryReleaseInd() != null ? testCodeMaster.getPreliminaryReleaseInd() : "!!")));

				if (condition) {    //----------------B
					value.setStatus(Variables.A);
					value.setPathStatus(Variables.A);
					ndInsertAbnormalReviewYN = Variables.Y;
					if (Variables.Y.equals(testCodeMaster.getPreliminaryRelease() != null ? testCodeMaster.getPreliminaryRelease() : Variables.N) &&
							Variables.TR.equals(testCodeMaster.getPreliminaryReleaseInd() != null ? testCodeMaster.getPreliminaryReleaseInd() : "!!")) {
						value.setPreliminaryRelease(testCodeMaster.getPreliminaryRelease());
						value.setPreliminaryReleaseInd(testCodeMaster.getPreliminaryReleaseInd());
					}
				} else {

					String calcNumericResult = validationAndReflexTestsImpl.flCalcNumericResult(value.getNumericResult(), value.getNumericPrefix(), value.getNumericResult(), value.getNoOfDecimals(), value.getSignificantDigit());
					Map<String,Object> pathReviewMap = validationAndReflexTestsImpl.flrPathReview(Variables.R, testCodeMaster.getPathReview(),
							value.getRulePathReviewType(), markedPathStatus, testCodeMaster.getNumericResultYn(), testCodeMaster.getLowValueNormal(), testCodeMaster.getHighValueNormal(), value.getCalculatedNumericResult());
					String vPathStatus = helperService.safeCastObjectToString(pathReviewMap.get("vPathStatus"));
					String vDetailblkStatus = helperService.safeCastObjectToString(pathReviewMap.get("vDetailBlkStatus"));
					if(Variables.A.equals(vPathStatus)) {
						ndInsertAbnormalReviewYN = Variables.Y;
						value.setStatus(vDetailblkStatus);
						value.setPathStatus(Variables.A);
					}
					if(Variables.N.equals(vPathStatus)) {
						ndInsertNormalReviewYN = Variables.Y;
						value.setStatus(vDetailblkStatus);
						value.setPathStatus(Variables.N);
					}
					value.setNumericResult(calcNumericResult);
					if (Variables.Y.equals(vUserPathReviewYn) &&
							Variables.A.equals(vPathReviewYn)) {

						value.setStatus(Variables.A);
						value.setPathStatus(Variables.A);
						value.setMarkedPathStatus(Variables.A);
						value.setReviewMarkedUserId(user);
						value.setReviewMarkedDate(new Date());
						ndInsertAbnormalReviewYN = Variables.Y;
					} else if (Variables.Y.equals(vUserPathReviewYn) &&
							Variables.N.equals(vPathReviewYn)) {

						value.setStatus(Variables.A);
						value.setPathStatus(Variables.N);
						value.setMarkedPathStatus(Variables.N);
						value.setReviewMarkedUserId(user);
						value.setReviewMarkedDate(new Date());
						ndInsertNormalReviewYN = Variables.Y;
					}
					String numericResultYn = testCodeMaster.getNumericResultYn();
					String deltaCheckYn = testCodeMaster.getDeltaCheckYn();
					if (Variables.Y.equals(numericResultYn)) {  //----------- C
						if (Variables.Y.equals(deltaCheckYn)) {   //----------- D
							mDeltaFoundYn = Variables.N;
							mPrevDeltaResult = null;
							Map<String, Object> deltaStatusMap = validationAndReflexTestsImpl.getDeltaResult(patientId, testCode);
							mDeltaFoundYn = helperService.safeCastObjectToString(deltaStatusMap.get("mDeltaFoundYn"));
							Date mspecDate = deltaStatusMap.get("vModifiedDate") != null ? (Date) deltaStatusMap.get("vModifiedDate") : new Date();
							if (Variables.Y.equals(mDeltaFoundYn)) {
								validationAndReflexTestsImpl.updateDeltaDetails(patientId, testCode, mSpecDate, value.getNumericResult(), validationRequestDTO);
							} else {
								validationAndReflexTestsImpl.insertDeltaDetails(patientId, testCode, mSpecDate, value.getNumericResult(), validationRequestDTO);
							}
						}
					}
					if (Variables.Y.equals(deltaCommCheckYn == null ? Variables.N : deltaCommCheckYn)) {
						if (value.getResultCommentCode1() != null || value.getResultCommentCode2() != null
								|| value.getResultCommentCode3() != null || value.getResultCommentCode4() != null) {
							Date specimenRegisteredDateTime = convertLocalDateTimeToDate(validateBeforeCommitInput.getSpecimenRegisterDate());
							deltaReviewComment(patientId, testCode, value.getResultCommentCode1(), value.getResultCommentCode2(), value.getResultCommentCode3(), value.getResultCommentCode4(), specimenRegisteredDateTime, facilityId, user, validateBeforeCommitInput.getWsNo());
						}
					}
					if (Variables.Y.equals(deltaOrgCheckYn == null ? Variables.N : deltaOrgCheckYn)) {
						resultEntryService.getDeltaReviewOrganism(patientId, specimenNo.toString(), facilityId, testCode, groupTestCode, validationRequestDTO.getSpecimenRegisteredDate(), validationRequestDTO, validateBeforeCommitInput.getWsNo());
					}
					ReflexTextRequestDto requestDto = new ReflexTextRequestDto();
					requestDto.setResultComment1(value.getResultCommentCode1());
					requestDto.setResultComment2(value.getResultCommentCode2());
					requestDto.setResultComment3(value.getResultCommentCode3());
					requestDto.setResultComment4(value.getResultCommentCode4());
					requestDto.setPatientId(patientId);
					requestDto.setSpecimenNo(specimenNo.toString());
					requestDto.setFacilityId(facilityId);
					requestDto.setTestCode(value.getTestCode());
					requestDto.setGroupTestCode(groupTestCode);
					requestDto.setUserId(user);
					requestDto.setWsNo(validateBeforeCommitInput.getWsNo());
					requestDto.setRlTextResultDTOList(value.getRlTextResultDTOList());
					resultEntryService.insertReflexText(requestDto);
					value.setRlTextResultDTOList(requestDto.getRlTextResultDTOList());

					TextSnomedPairRequestDTO textSnomedPairRequestDTO = new TextSnomedPairRequestDTO();
					textSnomedPairRequestDTO.setSpecimenNo(specimenNo);
					textSnomedPairRequestDTO.setPatientId(patientId);
					textSnomedPairRequestDTO.setGroupTestCode(groupTestCode);
					textSnomedPairRequestDTO.setTestCode(testCode);
					textSnomedPairRequestDTO.setFacilityId(facilityId);
					textSnomedPairRequestDTO.setWsNo(validateBeforeCommitInput.getWsNo());
					resultReleaseServiceImpl.insertTextSnomedPair(textSnomedPairRequestDTO);

					if (Variables.R.equals(validateBeforeCommitInput.getStatus())) {
						InsertReferredResultTextDTO insertReferredResultTextDTO = new InsertReferredResultTextDTO();
						insertReferredResultTextDTO.setSpecimenNo(specimenNo);
						insertReferredResultTextDTO.setPatientId(patientId);
						insertReferredResultTextDTO.setGroupTestCode(testCode);
						insertReferredResultTextDTO.setTestCode(groupTestCode);
						insertReferredResultTextDTO.setFacilityId(facilityId);
						insertReferredResultTextDTO.setSectionCode(sectionCode);
						insertReferredResultTextDTO.setWsNo(validateBeforeCommitInput.getWsNo());
						insertReferredResultTextDTO.setUserId(user);
						resultReleaseServiceImpl.insertReferredResultText(insertReferredResultTextDTO);
					}

					if (Variables.Y.equals(mirrorNdIntervalTestYn)) {
						updateIntervalTest(specimenNo, value.getGroupCode(), value.getTestCode(), validateBeforeCommitInput.getStatus(), "R", validateBeforeCommitInput.getFacilityId(), specimenNo);
					}
					insertResultLog(patientId, specimenNo, groupTestCode,
							testCode, sectionCode, testCodeMaster.getStatisticsYn(),
							value.getNumericPrefix(), value.getNumericResult(), value.getResultCommentCode1(),
							value.getStatus(), facilityId, validateBeforeCommitInput.getWsNo(), user);
					if (Variables.Y.equals(validateBeforeCommitInput.getPatienMarkeryN())) {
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
						resultReleaseServiceImpl.updatePatientMarker(updatePatientMarker);
					}

					if (Variables.R.equals(value.getStatus())) {
						resultReleaseServiceImpl.checkAndUpdateG6pdSicc(value.getTestCode(), value.getResultCommentDesc1(), patientId);
					}
					if (Variables.R.equals(value.getStatus())) {
						resultReleaseServiceImpl.updateRlRulesOnSpecimen(String.valueOf(specimenNo), testCode, facilityId, validateBeforeCommitInput.getWsNo(), user);
					}
				}  //--------B
				value.setReviewedById(user);
				value.setReviewedDate(LocalDateTime.now());
				value.setTechReviewedBy(user);
				value.setTechReviewedDate(LocalDateTime.now());

				resultReleaseServiceImpl.resultChangeRecGroupFirstReview(groupTestCode, testCode, value.getStatus(), Variables.A, user);

				String textBlockYn = validateBeforeCommitInput.getTextBlockChangedYn() == null ? "N"
						: validateBeforeCommitInput.getTextBlockChangedYn();
				String ndUseEditorFeatureYn = validateBeforeCommitInput.getNdUseEditorFeatureYn();
				if ((Variables.Y.equals(textBlockYn)) && (ndUseEditorFeatureYn != null)) {
					RlOleResultText oleResultText = rlOleResultTextRepository.getRlOleResText(patientId, specimenNo,
							operatingFacilityId, groupTestCode, testCode);

					if (oleResultText != null) {
						resultReleaseServiceImpl.rlUpdTestNote(facilityId, patientId, specimenNo, testCode);
					}
				}
			}  //------------- A
			investigationList.add(value);
		}
		ValidateBeforeCommitOutput output = new ValidateBeforeCommitOutput();
		output.setInvestigationList(investigationList);
		if(Variables.A.equals(lvRuleReviewIndicator)){
			ndInsertAbnormalReviewYN = Variables.Y;
		}else if(Variables.N.equals(lvRuleReviewIndicator)){
			ndInsertNormalReviewYN = Variables.Y;
		}
		output.setNdInsertNormalReviewYn(ndInsertNormalReviewYN);
		output.setNdInsertAbnormalReviewYn(ndInsertAbnormalReviewYN);
		return output;
	}



	public String getCurrentDate() {
		log.debug("Getting Current Date");
		LocalDateTime dateTime = LocalDateTime.now();
		log.debug("Current DateTime: {}", dateTime);
		LocalDate currentDate = dateTime.toLocalDate();
		log.debug("Current Date: {}", currentDate);
		return currentDate.toString();
	}

	public static Date convertLocalDateTimeToDate(LocalDateTime localDateTime) {
		// Convert LocalDateTime to Instant
		return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
	}



	/**
	 * Sets the ND Modified Indicator based on the specimen number and facility ID.
	 * <p>
	 * If the specimen number is not null, the indicator is set to {@code false}.
	 * Otherwise, the method checks if there are any modification records for the
	 * given specimen and facility. If such records exist (count > 0), the indicator
	 * is set to {@code true}; otherwise, it is set to {@code false}.
	 * </p>
	 *
	 * @param pSpecimenNo the specimen number to evaluate
	 * @param pFacilityId the facility ID associated with the specimen
	 */
	public void getSLRModifiedIndicator(String pSpecimenNo, String pFacilityId) {
		if (pSpecimenNo != null) {
			buttons.setNdModifiedInd(false);
		} else {
			int cnt = resultReleaseServiceImpl.getRlModifyIndicator(pSpecimenNo, pFacilityId);
			if (cnt > 0) {
				buttons.setNdModifiedInd(true);
			} else {
				buttons.setNdModifiedInd(false);
			}
		}
	}


	/**
	 * Handles the logic triggered when a specific release button is pressed.
	 * <p>
	 * This method performs the following steps:
	 * <ul>
	 *     <li>Validates the input transaction data</li>
	 *     <li>Fetches required configuration flags from the repository</li>
	 *     <li>Delegates processing to the release button service</li>
	 *     <li>Builds and returns the response along with alert status</li>
	 * </ul>
	 * The method is transactional and supports rollback on specific checked and business exceptions.
	 *
	 * @param flrSaveTransactionDTO the DTO containing the transaction data to be processed (must not be null)
	 * @param callingFunction       the name or identifier of the calling function (must not be blank)
	 * @return a map containing the result of the transaction processing and an alert status
	 * @throws IOException          if an I/O error occurs during the processing
	 * @throws InterruptedException if the thread is interrupted during execution
	 * @throws ParseException       if there is an error parsing input data
	 * @throws BusinessException    if any business rule validation fails during processing
	 */
	@Override
	@org.springframework.transaction.annotation.Transactional(rollbackFor = {Exception.class})
	public Map<String, Object> whenButtonPressed(
			SaveTransactionDTO flrSaveTransactionDTO,
			String callingFunction)
			throws IOException, InterruptedException, ParseException, BusinessException {

		if (flrSaveTransactionDTO == null) {
			log.error("Test code is blank");
			throw new BusinessException(HttpStatus.BAD_REQUEST.toString(), "Test code cannot be null or empty.");
		}
		String markerCode = flrSaveTransactionDTO.getHistologicalMarkerCode();
		if (markerCode != null && !markerCode.isBlank()) {
			markerCode = markerCode.toUpperCase();
			flrSaveTransactionDTO.setHistologicalMarkerCode(markerCode);
			String longDesc = resultEntryErrorService.getLongDescByUserMarker(
					markerCode,
					flrSaveTransactionDTO.getFacilityId(),
					flrSaveTransactionDTO.getLanguageId()
			);
			flrSaveTransactionDTO.setHistologicalMarkerDesc(longDesc);
		}
		if(flrSaveTransactionDTO.getWorkStationNo() == null){
			flrSaveTransactionDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}

		Map<String, Object> result = new HashMap<>();

		log.info("Starting whenButtonPressed for function: {}", callingFunction);

		String pHaadColor = smFunctionControlRepository.getpHaadColourYn();
		String pHideDonorDtls = smFunctionControlRepository.getHideDonorDetails();

		Set<String> testCodes = flrSaveTransactionDTO.getTestCodes().stream().map(InvestigationResultDTO::getTestCode).collect(Collectors.toSet());
		List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
		Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));
		flrSaveTransactionDTO.getTestCodes().forEach(test -> {
			test.setRlTestCode(testCodeMap.get(test.getTestCode()));
			Double calculatedNumericResult = NumericResultPrefixEvaluator.calcNumericResultBasedOnPrefix(helperService.safeCastObjectToDouble(test.getNumericResult(), null),test.getNumericPrefix());
			test.setCalculatedNumericResult(calculatedNumericResult == null ? null : String.valueOf(calculatedNumericResult));
		});
		Map<String, Object> responseMap = releaseButtonService.flrSaveTransaction(
				flrSaveTransactionDTO, callingFunction, pHaadColor, pHideDonorDtls);

		String prioritySpecimen = flrSaveTransactionDTO.isPrioritySpecimen()
				? YesOrNoValue.YES.getValue()
				: YesOrNoValue.NO.getValue();
		rlRequestHeaderRepository.updatePriorityStatus(prioritySpecimen, flrSaveTransactionDTO.getSpecimenNo());
		result.putAll(responseMap);

		result.putAll(responseMap);

		log.info("Completed whenButtonPressed successfully.");

		return result;
	}



}
