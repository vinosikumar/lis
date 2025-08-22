package com.result.service.impl;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


import com.emlis.common.constant.CommonVariables;
import com.emlis.common.model.RlGroupTestDetail;
import com.emlis.common.model.TestCode;
import com.emlis.common.model.compositekeys.RlGroupTestDetailId;
import com.emlis.common.repository.RlTestDetailRepository;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.result.dto.*;
import com.result.enums.AllowedCallingForm;
import com.result.enums.ExitForms;
import com.result.model.*;
import com.result.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.HoldAndSaveConstants;
import com.result.constant.Variables;
import com.result.enums.Status;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.compositekeys.RlSpecimenLockDetailsId;
import com.result.service.HoldAndSaveService;
import com.result.service.ReleaseButtonService;
import com.result.service.ResultEntryErrorService;
import com.result.service.ResultEntryService;
import com.result.service.ResultReleaseService;
import com.result.service.ValidationAndReflexTests;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HoldAndSaveServiceimpl implements HoldAndSaveService {
	@Autowired
	private ApiEndpoints apiEndpoints;

	private final ApiService apiService;
	private final BTCheckForBloodGroupRepository bloodGroupRepository;
	private final BtCheckForRehsusRepository btCheckForRehsusRepository;
	private final RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;
	private final TestCodeRepository testCodeRepository;
	private final SpecimenImgDetailsRepository imgDetailsRepository; 
	private final BtParamSceenPatinetRepository sceenPatinetRepository; 
	private final RlParamRepository rlParamRepository;
	private final PatientRbcPhenotypeRepository phenotypeRepository;
	private final RlSectionCtlRepository rlSectionCtlRepository;
	private final RlRequestHeaderRepository rlRequestHeaderRepository;
	private final SyUserLangVwRepository syUserLangVwRepository;
	private final RlTestDetailRepository rlTestDetailRepository;
	private final ReferInTestCodeRepository referInTestCodeRepository;
	private final ObjectMapper objectMapper;
	@Lazy
	@Autowired
	private  ResultEntryService entryService;
	private final SmFunctionControlRepository smFunctionControlRepository;
	private final RlResultOrganismRepository rlResultOrganismRepository;
	private final BdParamDonorRepository bdParamDonorRepository;
	private final RlPatientClinicalTextRepository rlPatientClinicalTextRepository;
	private final ValidationAndReflexTests validationAndReflexTests;
	private final RlTestCodeRepository rlTestCodeRepository;
	private final ResultEntryErrorService resultEntryErrorService;

	@Lazy
	@Autowired
	private ReleaseButtonService releaseButtonService;
	private final HelperService helperService;
	@Lazy
	@Autowired
	private ResultReleaseService resultReleaseService;
	private final RlRequestDetailRepository rlRequestDetailRepository;
	private final RecordGroupRedisService recordGroupRedisService;
	private final ResultEntryRepository resultEntryRepository;
	private final RlTestResultRepository rlTestResultRepository;
	private static final String CONTROL_ICON = "EQ";
	private static final String FUNCTION_ID = "RL_RESULT_ENT_SPEC";

	@Autowired
	@Lazy
	private ResultEntryService resultEntryService;

	private JdbcTemplate jdbcTemplate;

	private final RlResultTextRepository rlResultTextRepository;
	
	/**
	 * Procedure: PB_SAVE
	 * This function is written for the purpose of save on result entry page
	 * @throws ParseException 
	 */
	
	@Override
	public HoldTabResponseDTO saveResultEntry(HoldTabRequestDTO holdTabRequestDTO)
			throws IOException, InterruptedException, ParseException {
		HoldTabResponseDTO holdTabResponseDTO = null;
		holdTabResponseDTO = getStatusHold(holdTabRequestDTO);
		String callingForm = holdTabRequestDTO.getCallingForm().toUpperCase();
		Set<String> validValues = new HashSet<>();
		validValues.add(HoldAndSaveConstants.RLIOSWRG);
		validValues.add(HoldAndSaveConstants.RLIOSOVD);
		validValues.add(HoldAndSaveConstants.RLIOSWRK);
		validValues.add(HoldAndSaveConstants.RLIDSBRD);
		saveTransactionSaveHold(holdTabRequestDTO);
		if (validValues.contains(callingForm)) {
			getRlSpecLockDetails(holdTabRequestDTO, "D", holdTabRequestDTO.getWorkStationNo());
		} else {
			getRlSpecLockDetails(holdTabRequestDTO, "D", holdTabRequestDTO.getWorkStationNo());
			holdTabResponseDTO.setEnableDisableButton(setEnableDisableButtonValues("RD"));
			getTriggerChangeMode(holdTabRequestDTO);
		}
		return holdTabResponseDTO;
	}

	/**
	 * Procedure: WHEN-BUTTON-PRESSED This method will take the request body and
	 * call the lock details procedure
	 * @throws ParseException 
	 */
	@Override
	@Transactional(rollbackFor = {Exception.class})
	public HoldTabResponseDTO getHoldTheSpecimen(HoldTabRequestDTO holdTabRequestDTO, String callingFunction)
			throws IOException, InterruptedException, ParseException {
		/*
		 * Out put is not yet define will do a code cleanup when everything done and
		 * tested
		 */
		Long specimenNumber = helperService.parseLongSafe(holdTabRequestDTO.getSpecimenNo(), null);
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
		List<InvestigationDTO> filteredList = holdTabRequestDTO.getInvestigationDetailsList().stream()
				.filter(testCodeAndGroupCode -> {
					RlTestResult testResultDetails =  getExistingTestResult(testCodeAndGroupCode, specimenNumber, holdTabRequestDTO.getPatientId());

					testCodeAndGroupCode.setRlTestResult(testResultDetails);

					boolean changed = isTextBlockChanged(testCodeAndGroupCode, specimenNumber) ||
							isChanged(testResultDetails, testCodeAndGroupCode);

					boolean isStatusNotRorP = testCodeAndGroupCode.getStatus() == null || !List.of(Variables.R, Variables.P).contains(testCodeAndGroupCode.getStatus());

					return changed || isStatusNotRorP;
				})
				.collect(Collectors.toList());
		List<InvestigationDTO> originalList = holdTabRequestDTO.getInvestigationDetailsList();
		holdTabRequestDTO.setInvestigationDetailsList(filteredList);
		HoldTabResponseDTO holdTabResponseDTO = null;
		String sectionCode = holdTabRequestDTO.getSectionCode();
		holdTabResponseDTO = getStatusHold(holdTabRequestDTO);
		String callingForm = null;
		if(holdTabRequestDTO.getCallingForm() != null){
			 callingForm = holdTabRequestDTO.getCallingForm().toUpperCase();
		}
		Set<String> validValues = new HashSet<>();
		validValues.add(HoldAndSaveConstants.RLIOSWRG);
		validValues.add(HoldAndSaveConstants.RLIOSOVD);
		validValues.add(HoldAndSaveConstants.RLIOSWRK);
		validValues.add(HoldAndSaveConstants.RLIDSBRD);
		if(holdTabRequestDTO.getWorkStationNo() == null){
			holdTabRequestDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}
		if(!holdTabRequestDTO.getInvestigationDetailsList().isEmpty()) {
			saveTrancsctionHold(holdTabRequestDTO, callingFunction);
			if (validValues.contains(callingForm)) {
				getRlSpecLockDetails(holdTabRequestDTO, "D", holdTabRequestDTO.getWorkStationNo());
			} else {
				getRlSpecLockDetails(holdTabRequestDTO, "D", holdTabRequestDTO.getWorkStationNo());
				holdTabResponseDTO.setEnableDisableButton(setEnableDisableButtonValues("RD"));
			}
		}

		long nearCrossTat = phenotypeRepository.findNearCrossTat();
		if (nearCrossTat > 0) {
			Map<String,Integer> mp=getRlNearExceedTat(sectionCode);
			holdTabResponseDTO.setTotal(mp.get("p_total").toString());
		}
		updateHC(originalList, specimenNumber, holdTabRequestDTO.getPatientId());
		return holdTabResponseDTO;
	}

	private RlTestResult getExistingTestResult(InvestigationDTO testCodeAndGroupCode, Long specimenNumber, String patientId) {
		String groupOrTest = testCodeAndGroupCode.getGroup() == null
				? testCodeAndGroupCode.getTest()
				: testCodeAndGroupCode.getGroup();

		return rlTestResultRepository.getTestResultDetails(
				testCodeAndGroupCode.getTest(),
				specimenNumber,
				patientId,
				groupOrTest
		);
	}

	void updateHC(List<InvestigationDTO> investigationDTOS,Long specimenNumber, String patientId) {
		for(InvestigationDTO testCodeAndGroupCode : investigationDTOS) {
			RlTestResult testResultDetails = getExistingTestResult(testCodeAndGroupCode, specimenNumber, patientId);
			testResultDetails.setHideResultComments(testCodeAndGroupCode.getHc());
			rlTestResultRepository.save(testResultDetails);
		}
	}

	boolean isChanged(RlTestResult rlTestResult, InvestigationDTO investigationDTO) {
			return  !nvl(rlTestResult.getNumericPrefix()).equals(nvl(investigationDTO.getNumericPrefix())) ||
					!nvl(rlTestResult.getNumericResult()).equals(nvl(investigationDTO.getNumericResult())) ||
					!nvl(rlTestResult.getResultCommentCode1()).equals(nvl(investigationDTO.getResultCommentCode1())) ||
					!nvl(rlTestResult.getResultCommentCode2()).equals(nvl(investigationDTO.getResultCommentCode2())) ||
					!nvl(rlTestResult.getResultCommentCode3()).equals(nvl(investigationDTO.getResultCommentCode3())) ||
					!nvl(rlTestResult.getResultCommentCode4()).equals(nvl(investigationDTO.getResultCommentCode4()));
	}

	private String nvl(String value) {
		return StringUtils.hasText(value) ? value : "";
	}

	boolean isTextBlockChanged(InvestigationDTO testCodeAndGroupCode, Long specimenNumber) {
		int currentSize = testCodeAndGroupCode.getRlTextResultDTOList() != null ? testCodeAndGroupCode.getRlTextResultDTOList().size() : 0;
		if(currentSize == 0) return false;
		List<RlResultText> existingTextResult = rlResultTextRepository.findBySpecimenNoAndTestCode(specimenNumber, testCodeAndGroupCode.getTest());
		int existingSize = existingTextResult != null ? existingTextResult.size() : 0;
		return  existingSize != currentSize;
	}

	/**
	 * Procedure: SET_STATUS_HOLD This procedure will set the status in DB as H
	 * @throws ParseException 
	 */
	@Override
	public HoldTabResponseDTO getStatusHold(HoldTabRequestDTO holdTabRequestDTO) throws IOException, InterruptedException, ParseException {
		String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
		recordGroupRedisService.createRecordGroup(HoldAndSaveConstants.REL_TESTS_GROUP, "Result", holdTabRequestDTO.getUser(), currentDate);
		HoldTabResponseDTO holdTabResponseDTO = new HoldTabResponseDTO();
		String status=null;
		List<InvestigationDTO> investigationDTOs = holdTabRequestDTO.getInvestigationDetailsList();
		String facilityId = holdTabRequestDTO.getFacilityId();
		int i=1;
		String modifyResultYN = resultEntryRepository.findModifyResultYn(facilityId,holdTabRequestDTO.getUser(),holdTabRequestDTO.getSectionCode());
		for (InvestigationDTO investigationDTO : investigationDTOs) {
			String testCode = investigationDTO.getTest();
			status = investigationDTO.getStatus();
			if ((status == null ? "O" : status).equals("O")) {
				status = "H";
				investigationDTO.setStatus(status);
				holdTabResponseDTO.setHoldStatus(status);
			}
			if ((status == null ? "O" : status).equals("O") || (status == null ? "O" : status).equals("H")) {
				String resultCommentCode = investigationDTO.getResultCommentCode1();
				TestCode testDetails = getDetailsByTestCode(testCode);
				String testMethodCode = testDetails.getTestMethod();
				Optional<ReferInTestCode> ndTestMethod = referInTestCodeRepository.findByTestCodeAndFacilityId(testCode,
						facilityId);// need to identify
				if (null != resultCommentCode) {
					getBloodGroupdRhesusCheck(holdTabRequestDTO,investigationDTO);
				}
				if (null != testMethodCode && ndTestMethod.isPresent())
					testMethodCode = ndTestMethod.get().getTestMethodCode();
			}
			holdTabResponseDTO=getSplitStatusHold(holdTabRequestDTO, investigationDTO, status , i, currentDate);
			i++;
		}
		if(holdTabRequestDTO.getInvestigationDetailsList() != null && !holdTabRequestDTO.getInvestigationDetailsList().isEmpty()) {
			getUpdateStatusHold(holdTabRequestDTO, currentDate);
			holdTabResponseDTO.setHoldStatus(status);
		}
		
		return holdTabResponseDTO;
	}
	/**
	 * @param holdTabRequestDTO
	 * @param currentDate
	 * @throws ParseException
	 */
	void getUpdateStatusHold(HoldTabRequestDTO holdTabRequestDTO, String currentDate) throws ParseException
	{
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String patientId = holdTabRequestDTO.getPatientId();
		String facilityId = holdTabRequestDTO.getFacilityId();
		List<Object[]> result = rlRequestDetailRepository.findRequestDetailsForUpdate(patientId, specimenNo,
				facilityId);
		String recGroupFlag="N";
		String reqHeaderFlag="N";
		String status= Variables.O;
		String testCode=null;
		for (Object[] res : result) {
			Character statusRes = res.length > 0 && res[0] != null ? (Character) res[0] : null;
			testCode = res.length > 1 ? (String) res[1] : null;
			String billedYn = res.length > 2 ? String.valueOf(res[2]) : null;
			Character canceledYn = res.length > 3 && res[3] != null ? (Character) res[3] : null;
			String testAttributeforOrder = res.length > 4 ? String.valueOf(res[4]) : null;
			String lineNo = res.length > 5 ? (String) res[5] : null;
			Integer orderLineNo = res.length > 6 && res[6] != null ? (Integer) res[6] : null;
			if (statusRes != null)
				status = String.valueOf(statusRes);
			if (!Arrays.asList(Variables.R, Variables.P).contains(status)) {
				recGroupFlag="Y";
			}
			else
			{
				recGroupFlag = "N";
				for(InvestigationDTO investigationDTO : holdTabRequestDTO.getInvestigationDetailsList()) {
					String groupCode = investigationDTO.getGroup();
					if(groupCode == null) {
						groupCode = investigationDTO.getTest();
					}
					if(testCode !=null && groupCode != null && testCode.equals(groupCode)) {
						recGroupFlag = "Y";
						break;
					}
				}
			}
			if ("Y".equals(recGroupFlag) && "Y".equals(billedYn) && "Y".equals(holdTabRequestDTO.getBillYn())
					&& "Y".equals(holdTabRequestDTO.getPBlInstalled())) {
				Map<String, Object> getTestDetails = resultReleaseService.getTestDetails(testCode, specimenNo, billedYn,
						testCode, reqHeaderFlag, billedYn, testAttributeforOrder, reqHeaderFlag, reqHeaderFlag,
						reqHeaderFlag, reqHeaderFlag, billedYn, patientId, facilityId, testAttributeforOrder, lineNo,
						status, specimenNo, testCode, patientId, facilityId, recGroupFlag, reqHeaderFlag);
			}
			if(Variables.Y.equals(recGroupFlag)) {
				getUpdateStatusDB(testCode, specimenNo, patientId, facilityId, holdTabRequestDTO, Variables.H);
				reqHeaderFlag = "Y";
			}
		}
		if(Variables.Y.equals(reqHeaderFlag)) {
			setRlRequestHeaderStatus(holdTabRequestDTO, reqHeaderFlag, Variables.H, testCode);

		}

	}

	/**
	 * Split the status hold function to update request header detail table
	 * 
	 * @param holdTabRequestDTO
	 * @param reqHeaderFlag
	 * @param status
	 * @param testCode
	 */
	void setRlRequestHeaderStatus(HoldTabRequestDTO holdTabRequestDTO, String reqHeaderFlag, String status,
			String testCode) {
		String facilityId = holdTabRequestDTO.getFacilityId();
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		if ("Y".equals(reqHeaderFlag == null ? "N" : reqHeaderFlag)) {
			Optional<RequestHeader> res = rlRequestHeaderRepository.lockStatusForUpdate(Long.parseLong(specimenNo),
					facilityId);
			if (res.isPresent()) {
				RequestHeader header = res.get();
				header.setStatus("H");
				rlRequestHeaderRepository.save(header);
			} else {
				throw new BusinessException(ErrorCodes.ERROR_RL3244, ErrorCodes.ERROR_RL3244 + "- "+ entryService
						.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, holdTabRequestDTO.getLanguageId()));
			}
			Optional<String> orderId = rlRequestHeaderRepository.findOrderIdBySpecimenNo(Long.parseLong(specimenNo));
			Optional<String> orderTypeCode = rlRequestHeaderRepository
					.findOrderTypeCodeBySpecimenNo(Long.parseLong(specimenNo));
			String version = holdTabRequestDTO.getVersion();
			if (orderId.isPresent() && "4.1".equals((version == null ? "2.1" : version)) || orderTypeCode.isPresent()) {
				String vStat = entryService.updateOrderLineStatus(status, testCode,
						Long.parseLong(specimenNo), facilityId, orderId.get(), orderTypeCode.get(),
						holdTabRequestDTO.getUser(), null);
				if ("E".equals(vStat == null ? "Y" : vStat)) {
					throw new BusinessException(ErrorCodes.ERROR_RL3244, ErrorCodes.ERROR_RL3244 + "- "+ entryService
							.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, holdTabRequestDTO.getLanguageId()));
				}
			}
		}
	}
	void getUpdateStatusDB(String testCode, String specimenNo, String patientId, String facilityId,
			HoldTabRequestDTO holdTabRequestDTO,String status) {
		rlRequestDetailRepository.updateStatusBySpecimentAndTestCode(patientId, Long.parseLong(specimenNo), testCode,
				facilityId);
		Optional<String> orderId = rlRequestHeaderRepository.findOrderIdBySpecimenNo(Long.parseLong(specimenNo));
		Optional<String> orderTypeCode = rlRequestHeaderRepository
				.findOrderTypeCodeBySpecimenNo(Long.parseLong(specimenNo));
		String version = holdTabRequestDTO.getVersion();
		if (orderId.isPresent() && "4.1".equals((version == null ? "2.1" : version)) || orderTypeCode.isPresent()) {
			String vStat = entryService.updateOrderLineStatus(status, testCode, Long.parseLong(specimenNo),
					facilityId, orderId.get(), orderTypeCode.get(), holdTabRequestDTO.getUser(), null);
			if ("E".equals(vStat == null ? "Y" : vStat)) {
				throw new BusinessException(ErrorCodes.ERROR_RL3244, ErrorCodes.ERROR_RL3244 + "- "+ entryService
						.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, holdTabRequestDTO.getLanguageId()));
			}
		}

	}
	
	HoldTabResponseDTO getSplitStatusHold(HoldTabRequestDTO holdTabRequestDTO,
																								InvestigationDTO investigationDTO, String status, int i, String currentDate) throws IOException, InterruptedException {
		HoldTabResponseDTO holdTabResponseDTO = new HoldTabResponseDTO();
		String patientId=holdTabRequestDTO.getPatientId();
		String specimenNo=holdTabRequestDTO.getSpecimenNo();
		String facilityId=holdTabRequestDTO.getFacilityId();
		String testCode=investigationDTO.getTest();
		String groupTestCode=investigationDTO.getGroup();
		String resultChangesYn = isTextBlockChanged(investigationDTO, helperService.safeCastObjectToLong(specimenNo, null))
									|| isChanged(investigationDTO.getRlTestResult(), investigationDTO)
										? Variables.Y: Variables.N;
		Map<String, Object> modifyYn=syUserLangVwRepository.findResultAndPrintDraft(holdTabRequestDTO.getFacilityId(), holdTabRequestDTO.getUser(), holdTabRequestDTO.getSectionCode());
		String modifyresultYn = modifyYn.get("MODIFY_RESULT_YN") != null ? String.valueOf(modifyYn.get("MODIFY_RESULT_YN"))
				: "N";
		String ndModifiedFalgYn = StringUtils.hasText(holdTabRequestDTO.getRemarkText()) ? Variables.Y : Variables.N;
		if ("Y".equals(resultChangesYn) && ("Y".equals(modifyresultYn)) && ("Y".equals(ndModifiedFalgYn)
				&& (("R".equals(status == null ? "O" : status)) || "P".equals((status == null ? "O" : status))))) {
			Map<String,Object> row=new HashMap<>();
			row.put("Recnum", i);
			row.put(HoldAndSaveConstants.GROUPTESTCODE, investigationDTO.getGroupCode());
			row.put(HoldAndSaveConstants.TESTCODE, investigationDTO.getTest());
			row.put(HoldAndSaveConstants.STATUS, status);
			recordGroupRedisService.addRowToRecordGroup(HoldAndSaveConstants.REL_TESTS_GROUP, "Result", holdTabRequestDTO.getUser(), currentDate, row);

			status = Variables.H;
			investigationDTO.setStatus(status);
			holdTabResponseDTO.setHoldStatus(status);
			getRemarkText(holdTabRequestDTO, investigationDTO);
		}
		return holdTabResponseDTO;
	}

 void getRemarkText(HoldTabRequestDTO holdTabRequestDTO,InvestigationDTO investigationDTO) {
		RlTestResult rlTestResult = investigationDTO.getRlTestResult();
		String releasedBy = null;
		Date releasedDate = null;
		if(rlTestResult != null) {
			releasedBy = rlTestResult.getReleasedById();
			releasedDate = rlTestResult.getReleasedDate();
		}

		String patientId=holdTabRequestDTO.getPatientId();
		String groupTestCode=investigationDTO.getGroup();
		String testCode=investigationDTO.getTest();
		String remarkCode = holdTabRequestDTO.getRemarkCode();
		String remarkText=holdTabRequestDTO.getRemarkText();
		String numericPrefix=investigationDTO.getNumericPrefix();
		String numericResult=investigationDTO.getNumericResult();
		String modifyInd = Variables.Y;
		String operatingFacilityId = holdTabRequestDTO.getFacilityId();

		Long modifyLogSeq=resultEntryRepository.getNextModifyLogSequenceNo();
		
		String wsNo = holdTabRequestDTO.getWorkStationNo();

		String facilityId = holdTabRequestDTO.getFacilityId();

		String userId = holdTabRequestDTO.getUser();

		if (StringUtils.hasText(remarkText)) {
			// numeric prefix condition we need to write after confirmation
			entryService.insertOrUpdateModifyReason(Long.parseLong(holdTabRequestDTO.getSpecimenNo()), patientId,
					groupTestCode, testCode, remarkCode, remarkText, releasedBy, releasedDate, numericPrefix,
					numericResult, modifyInd, operatingFacilityId, wsNo, facilityId,
					userId);
		}
	}

	/**
	 * Procedure : BLOOD_GROUP_RHESUS_CHECK
	 * @param vResultCommentCode
	 * @return
	 */
	@Override
	public List<String> getBloodGroupdRhesusCheck(HoldTabRequestDTO holdTabRequestDTO,
			InvestigationDTO investigationDTO) throws IOException, InterruptedException {
		String patientId = holdTabRequestDTO.getPatientId();
		String ndSectionCode = holdTabRequestDTO.getSectionCode();
		Optional<RlParam> rlParam = rlParamRepository.findBloodGroupTestAndRhesusTestAndRhPhenoTypeTestAndHmcYn();
		String ndBloodGrouptest = null;
		String ndRhesusTest=null;
		String vResultCommentCode=investigationDTO.getResultCommentCode1();
		String btSectionCode = null;
		String ndRhPhenoTypeTest=null;
		String testCode=investigationDTO.getTest();
		String ndHmcYn=null;
		List<String> res=new ArrayList<>();
		if (rlParam.isPresent()) {
			ndBloodGrouptest = rlParam.get().getBloodGroupTest();
			ndRhesusTest = rlParam.get().getRhesusTest();
			btSectionCode = rlParam.get().getBtSectionCode();
			ndHmcYn = rlParam.get().getHmcYn();
		}
		
		if (btSectionCode != null && btSectionCode.equals(ndSectionCode) && null != vResultCommentCode) {
			String screenPatintId = sceenPatinetRepository.findScreenPatientId();
			String screenDonorId = bdParamDonorRepository.findScreenDonorIds();
			if (!patientId.equals(screenPatintId) && patientId.equals(screenDonorId)) {

				CheckInPatBloodGroupResponse checkPatBlood = resultReleaseService.checkInPatBloodGroup(patientId);
				res=getSplitBloodGroupRhesusCheck(testCode, ndBloodGrouptest, checkPatBlood, vResultCommentCode,
						ndRhesusTest, ndHmcYn, holdTabRequestDTO, ndRhPhenoTypeTest);
			}
		}
		return res;
	}
	
	List<String> getSplitBloodGroupRhesusCheck(String testCode, String ndBloodGrouptest,
			CheckInPatBloodGroupResponse checkPatBlood, String vResultCommentCode, String ndRhesusTest, String ndHmcYn,
			HoldTabRequestDTO holdTabRequestDTO,String ndRhPhenoTypeTest ) throws IOException,InterruptedException {
		String bloodGroup;
		String vCommentDesc1=null;
		String rhesusCode;
		String rhPhenoTypeCode;
		List<String> res=new ArrayList<>();
		if (testCode.equals(ndBloodGrouptest)) {
			String vStat = checkForBloodGroup(vResultCommentCode);
			String lCode = checkPatBlood.getBloodGroup();
			bloodGroup = checkPatBlood.getBloodGroup();
			rhesusCode = checkPatBlood.getBloodGroup();
			rhPhenoTypeCode = checkPatBlood.getRhPhenoTypeCode();
			if (null != bloodGroup && "Y".equals((vStat)) && !vResultCommentCode.equals(lCode)) {
				vResultCommentCode = null;
				vCommentDesc1 = null;
				throw new BusinessException(ErrorCodes.ERROR_RL7175, ErrorCodes.ERROR_RL7175 + "- "+ entryService
						.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7175, holdTabRequestDTO.getLanguageId()));
			} else if (testCode.equals(ndRhesusTest)) {
				String vStatRhesus = chechForRehsus(vResultCommentCode);
				lCode = rhesusCode;
				if (null != rhesusCode && "Y".equals(vStatRhesus) && !vResultCommentCode.equals(lCode)) {
					vResultCommentCode = null;
					vCommentDesc1 = null;
					throw new BusinessException(ErrorCodes.ERROR_RL7175, ErrorCodes.ERROR_RL7175 + "- "+ entryService
							.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7175, holdTabRequestDTO.getLanguageId()));
				}
			} else if (testCode.equals(ndRhPhenoTypeTest) && "N".equals(ndHmcYn == null ? "N" : ndHmcYn)) {
				lCode = rhPhenoTypeCode;
				vStat = (rhPhenoTypeCode == null) ? "N" : "Y";
				if (null != rhPhenoTypeCode && "Y".equals(vStat) && !vResultCommentCode.equals(lCode)) {
					throw new BusinessException(ErrorCodes.ERROR_RL7176, ErrorCodes.ERROR_RL7176 + "- "+ entryService
							.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7176, holdTabRequestDTO.getLanguageId()));
				}

			}
		}
		res.add(vCommentDesc1);
		res.add(vResultCommentCode);
		return res;
	}

	/**
	 * procedure: check_for_blood_group
	 * @param vResultCommentCode
	 * @return a string
	 */
	@Override
	public String checkForBloodGroup(String vResultCommentCode) throws DataAccessException {
		try {
			long count = bloodGroupRepository.countByBloodGroup(vResultCommentCode);
			return count == 0 ? "N" : "Y";
		} catch (DataAccessException ex) {
			log.error("Database error while checking blood group for code {}: {}", vResultCommentCode, ex.getMessage(), ex);
			throw ex;
		}
	}


	/**
	 * procedure: check_for_rhesus
	 * @param vResultCommentCode
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	@Override
	public String chechForRehsus(String vResultCommentCode) throws DataAccessException {
		try {
			long count = btCheckForRehsusRepository.countByRhesusCode(vResultCommentCode);
			return count == 0 ? "N" : "Y";
		} catch (DataAccessException ex) {
			log.error("Database error while checking rhesus code {}: {}", vResultCommentCode, ex.getMessage(), ex);
			throw ex;
		}
	}

	/**
	 * Procedure: RL_SPEC_LOCK_DETAILS
	 * This procedure will check the SpecLock Details
	 */
	@Transactional
	@Override
	public void getRlSpecLockDetails(Object holdTabRequestD, String patientMode, String wsNo) throws IOException {
		if (holdTabRequestD instanceof HoldTabRequestDTO) {
			HoldTabRequestDTO holdTabRequestDTO = (HoldTabRequestDTO) holdTabRequestD;
			String specimenLockYn = "N";
			String patinetId = holdTabRequestDTO.getPatientId();
			String patinetSpecimenNo = holdTabRequestDTO.getSpecimenNo();
			String patientFacilityId = holdTabRequestDTO.getFacilityId();
			String patientAddedAtWs = wsNo;
			String user = holdTabRequestDTO.getUser();
			String patientSection = holdTabRequestDTO.getSectionCode();
			String patientLockedBy = user;
			try {
				specimenLockYn = getspecimenLockYnCode(holdTabRequestDTO.getFacilityId(),
						holdTabRequestDTO.getSectionCode());
			} catch (InterruptedException e) {
				log.warn("Exception :{}" + e);
				Thread.currentThread().interrupt();
				specimenLockYn = "N";
			}
			if ("P".equals(patientMode) && "Y".equals(specimenLockYn)) {
				RlSpecimenLockDetails lockDetails = new RlSpecimenLockDetails();
				RlSpecimenLockDetailsId id = new RlSpecimenLockDetailsId();
				lockDetails.setPatientId(patinetId);
				id.setSpecimenNo(patinetSpecimenNo);
				id.setOperatingFacilityId(patientFacilityId);
				lockDetails.setRlSpecimenLockDetailsId(id);
				lockDetails.setAddedAtWsNo(patientAddedAtWs);
				lockDetails.setAddedById(user);
				lockDetails.setAddedDate(LocalDateTime.now());
				lockDetails.setModifiedDate(LocalDateTime.now());
				lockDetails.setSectionCode(patientSection);
				lockDetails.setLockedById(patientLockedBy);

				rlSpecimenLockDetailsRepository.save(lockDetails);
			} else if ("D".equals(patientMode)) {
				rlSpecimenLockDetailsRepository.deleteLockDetails(patientFacilityId, patinetId, patinetSpecimenNo);
			}
		}
		else if(holdTabRequestD instanceof LevelOneReviewSaveRequestDTO)
		{
			LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO=(LevelOneReviewSaveRequestDTO) holdTabRequestD;
			String specimenLockYn = "N";
			String patinetId = levelOneReviewSaveRequestDTO.getPatientId();
			String patinetSpecimenNo = levelOneReviewSaveRequestDTO.getSpecimenNo();
			String patientFacilityId = levelOneReviewSaveRequestDTO.getFacilityId();
			String patientAddedAtWs = levelOneReviewSaveRequestDTO.getAddedAtWsId();
			String user = levelOneReviewSaveRequestDTO.getUser();
			String patientSection = levelOneReviewSaveRequestDTO.getSectionCode();
			String patientLockedBy = levelOneReviewSaveRequestDTO.getLockedBy();
			try {
				specimenLockYn = getspecimenLockYnCode(levelOneReviewSaveRequestDTO.getFacilityId(),
						levelOneReviewSaveRequestDTO.getSectionCode());
			} catch (InterruptedException e) {
				log.warn("Exception :{}" + e);
				Thread.currentThread().interrupt();
				specimenLockYn = "N";
			}
			if ("P".equals(patientMode) && "Y".equals(specimenLockYn)) {
				RlSpecimenLockDetails lockDetails = new RlSpecimenLockDetails();
				RlSpecimenLockDetailsId id = new RlSpecimenLockDetailsId();
				lockDetails.setPatientId(patinetId);
				id.setSpecimenNo(patinetSpecimenNo);
				id.setOperatingFacilityId(patientFacilityId);
				lockDetails.setRlSpecimenLockDetailsId(id);
				lockDetails.setAddedAtWsNo(patientAddedAtWs);
				lockDetails.setAddedById(user);
				lockDetails.setAddedDate(LocalDateTime.now());
				lockDetails.setModifiedDate(LocalDateTime.now());
				lockDetails.setSectionCode(patientSection);
				lockDetails.setLockedById(patientLockedBy);

				rlSpecimenLockDetailsRepository.save(lockDetails);
			} else if ("D".equals(patientMode)) {
				rlSpecimenLockDetailsRepository.deleteLockDetails(patientFacilityId, patinetId, patinetSpecimenNo);
			}
		}
	}

	/**
	 * Procedure:
	 * 
	 * @param patientFacilityId
	 * @param patientSection
	 * @return
	 * @throws IOException
	 * @throws InterruptedException
	 */
	public String getspecimenLockYnCode(String patientFacilityId, String patientSection)
			throws IOException, InterruptedException {
		String testCodeDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
				.pathSegment("api", "order", "getSpecimenLock", patientFacilityId, patientSection).toUriString();
		HttpResponse<String> testCodeDescResponse = apiService.makeApiCallForGet(testCodeDescUrl);
		
		String specimenLockYnObj = testCodeDescResponse.body();

		// Convert the value to a string, defaulting to "N" if it's null
		return (specimenLockYnObj != null) ? specimenLockYnObj : "N";
	}

	void getTriggerChangeMode(HoldTabRequestDTO holdTabRequestDTO) throws IOException,InterruptedException
	{
		String facilityId = holdTabRequestDTO.getFacilityId();
		String specimenNo = holdTabRequestDTO.getSpecimenNo();
		String sectionCode = holdTabRequestDTO.getSectionCode();
		String patientId = holdTabRequestDTO.getPatientId();
		String languageId= holdTabRequestDTO.getLanguageId();
		Map<String, Object> sectionDesc = getSectionDesc(sectionCode, facilityId);
		String pOperationalModules = entryService.getOperationalModules(facilityId);
		InterfaceFlagsDTO interfaceFlagsDTO = entryService.getInterfaceFlags(pOperationalModules, facilityId);
		getCategoryUsed(facilityId, sectionCode);
		String pHaadColour = smFunctionControlRepository.getpHaadColourYn();
		if (null == pHaadColour) {
			pHaadColour = "N";
		}
		PatientDetailsDTO detailsDTO = entryService.postQueryPatientDetails(specimenNo, facilityId, languageId,
				facilityId, holdTabRequestDTO.getEpisodeType(), holdTabRequestDTO.getUser(), holdTabRequestDTO.getSectionCode());
		String episodeType = detailsDTO.getEpisodeType();
		if ("Y".equals(pHaadColour)) {
			getPatHaadDetails(patientId, facilityId, episodeType);
		}
		getKeyEntryQuery(holdTabRequestDTO);
		if (null != holdTabRequestDTO.getWorkGroupCode())
			getNextSpecimenNo(sectionCode, pHaadColour, facilityId, pHaadColour, holdTabRequestDTO.getWorkGroupCode());

	}

	/**
	 * procedures: GET_SECTION_DESC
	 */
	public Map<String, Object> getSectionDesc(String sectionCode, String facilityId) throws IOException, InterruptedException {
        String testCodeDescUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "section-desc", sectionCode, facilityId)
                .toUriString();
        HttpResponse<String> testCodeDescResponse = apiService.makeApiCallForGet(testCodeDescUrl);
        log.debug("Received response from Test Code Description API. Status Code: {}, Body: {}",
				testCodeDescResponse.statusCode(), testCodeDescResponse.body());
        return objectMapper.readValue(testCodeDescResponse.body(), new TypeReference<>() {});
    }
	/**
	 * 
	 * @param key we have hard code it as it to RD
	 * @return
	 */
	EnableDisableButtonDTO setEnableDisableButtonValues(String key) {
		EnableDisableButtonDTO button = new EnableDisableButtonDTO();
		if ("RD".equals(key)) {
			button.setDigitalPathImageVisible(false);
			button.setRealeaseButton(false);
			button.setRequestDetailsButton(false);
		}
		return button;
	}

	private Map<String, Object> getTestCodeDesc(String testCode) throws IOException, InterruptedException {
		log.debug("Starting GET_TEST_CODE_DESC procedure for TestCode: {}", testCode);
		String testCodeDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getTestbase())
				.pathSegment("api", "test-codes", "get-test-code-desc", testCode).toUriString();
		HttpResponse<String> testCodeDescResponse = apiService.makeApiCallForGet(testCodeDescUrl);
		log.debug("Received response from Test Code Description API. Status Code: {}, Body: {}",
				testCodeDescResponse.statusCode(), testCodeDescResponse.body());
		Map<String, Object> testCodeDesc = objectMapper.readValue(testCodeDescResponse.body(), new TypeReference<>() {
		});
		log.debug("Successfully retrieved Test Code Description for TestCode: {}. Description: {}", testCode,
				testCodeDesc);
		return testCodeDesc;
	}
	
	TestCode getDetailsByTestCode(String testCode) {
		return testCodeRepository.findByTestCode(testCode);
	}

	/**
     * Procedures : CHECK_PREVIOUS_RESULT
     */
	@Override
	public String checkPreviousResultYn(Object holdRequestDTO, Object investigation)
			throws IOException, InterruptedException {
		String vStat = "Y";
		if (holdRequestDTO instanceof HoldTabRequestDTO) {
			HoldTabRequestDTO holdTabRequestDTO = (HoldTabRequestDTO) holdRequestDTO;
			InvestigationDTO investigationDTO = (InvestigationDTO) investigation;
			String facilityId = holdTabRequestDTO.getFacilityId();
			String testCode = investigationDTO.getTest();
			String specimenNo = holdTabRequestDTO.getSpecimenNo();
			String numericPrefix = investigationDTO.getCompletedNumericPrefix();
			String numericPrefixVal = (numericPrefix == null ? "+" : numericPrefix);
			String resultCommentCode2 = investigationDTO.getResultCommentCode2();
			String resultCommentCode4 = investigationDTO.getResultCommentCode4();
			String resultCommentCode3 = investigationDTO.getResultCommentCode3();
			String organismBlockChangedYn = "";
			String ndImageDate = holdTabRequestDTO.getImageDate();
			String numericResult = investigationDTO.getNumericResult();
			String resultCommentCode1 = investigationDTO.getResultCommentCode1();
			String resultCommentDesc1 = investigationDTO.getResultCommentDesc1();
			String resultCommentDesc2 = investigationDTO.getResultCommentDesc2();
			String resultCommentDesc3 = investigationDTO.getResultCommentDesc3();
			String resultCommentDesc4 = investigationDTO.getResultCommentDesc4();
			if ("+".equals(numericPrefixVal) && "!!!!!".equals(numericResult) && "!!!!".equals(resultCommentCode1)
					&& "!!!!".equals(resultCommentCode2) && "!!!!".equals(resultCommentCode3)
					&& resultCommentCode4.equals("!!!!") && "!!!!".equals(resultCommentDesc1)
					&& "!!!!".equals(resultCommentDesc2) && "!!!!".equals(resultCommentDesc3)
					&& "!!!!".equals(resultCommentDesc4)) {
				vStat = "N";
			}
			if ("Y".equals(organismBlockChangedYn)) {
				String lOrgResultFinalYn = null;
				lOrgResultFinalYn = checkOrganismResultFinalYn(Long.parseLong(specimenNo), testCode, facilityId);

				if ("N".equals(lOrgResultFinalYn == null ? "N" : lOrgResultFinalYn)) {
					vStat = "N";
				} else if ("Y".equals(lOrgResultFinalYn)) {
					vStat = "Y";
				}
			}
			String ndImageDate1 = null;
			if (specimenNo != null)
				ndImageDate1 = getImageDate(Long.parseLong(specimenNo), testCode, facilityId);

			if (!(ndImageDate1 == null ? "!!!" : ndImageDate1).equals(ndImageDate == null ? "!!!" : ndImageDate)
					&& "N".equals(vStat)) {
				vStat = "Y";
			}

		}
		if (holdRequestDTO instanceof LevelOneReviewSaveRequestDTO) {
			LevelOneReviewSaveRequestDTO holdTabRequestDTO = (LevelOneReviewSaveRequestDTO) holdRequestDTO;
			InvestigationDTO investigationDTO = (InvestigationDTO) investigation;
			String facilityId = holdTabRequestDTO.getFacilityId();
			String testCode = investigationDTO.getTest();
			String specimenNo = holdTabRequestDTO.getSpecimenNo();
			String numericPrefix = investigationDTO.getCompletedNumericPrefix();
			String numericPrefixVal = (numericPrefix == null ? "+" : numericPrefix);
			String resultCommentCode2 = investigationDTO.getResultCommentCode2();
			String resultCommentCode4 = investigationDTO.getResultCommentCode4();
			String resultCommentCode3 = investigationDTO.getResultCommentCode3();
			String organismBlockChangedYn = "";
			String ndImageDate = holdTabRequestDTO.getImageDate();
			String numericResult = investigationDTO.getNumericResult();
			String resultCommentCode1 = investigationDTO.getResultCommentCode1();
			String resultCommentDesc1 = investigationDTO.getResultCommentDesc1();
			String resultCommentDesc2 = investigationDTO.getResultCommentDesc2();
			String resultCommentDesc3 = investigationDTO.getResultCommentDesc3();
			String resultCommentDesc4 = investigationDTO.getResultCommentDesc4();
			if ("+".equals(numericPrefixVal) && "!!!!!".equals(numericResult) && "!!!!".equals(resultCommentCode1)
					&& "!!!!".equals(resultCommentCode2) && "!!!!".equals(resultCommentCode3)
					&& resultCommentCode4.equals("!!!!") && "!!!!".equals(resultCommentDesc1)
					&& "!!!!".equals(resultCommentDesc2) && "!!!!".equals(resultCommentDesc3)
					&& "!!!!".equals(resultCommentDesc4)) {
				vStat = "N";
			}
			if ("Y".equals(organismBlockChangedYn)) {
				String lOrgResultFinalYn = null;
				lOrgResultFinalYn = checkOrganismResultFinalYn(Long.parseLong(specimenNo), testCode, facilityId);

				if ("N".equals(lOrgResultFinalYn == null ? "N" : lOrgResultFinalYn)) {
					vStat = "N";
				} else if ("Y".equals(lOrgResultFinalYn)) {
					vStat = "Y";
				}
			}
			String ndImageDate1 = null;
			if (specimenNo != null)
				ndImageDate1 = getImageDate(Long.parseLong(specimenNo), testCode, facilityId);

			if (!(ndImageDate1 == null ? "!!!" : ndImageDate1).equals(ndImageDate == null ? "!!!" : ndImageDate)
					&& "N".equals(vStat)) {
				vStat = "Y";
			}
		}
		return vStat;
	}

    	/**
    	 * Procedure : CHECK_ORGANISM_RESULT_FINAL_YN
    	 * @param specimenNo
    	 * @param testCode
    	 * @param facilityId
    	 * @return
    	 */
		String checkOrganismResultFinalYn(Long specimenNo, String testCode, String facilityId) {
			int vCount = 0;
			String vFinalYn = "N";
			String cultureTetsYn = testCodeRepository.findCultureTestYn(testCode);

			String rlReleaseTypeInd = rlRequestHeaderRepository.findReleaseTypeIndById(specimenNo);

			String releaseType = rlReleaseTypeInd != null ? rlReleaseTypeInd : "S";

			if ("Y".equals(null == cultureTetsYn ? "N" : cultureTetsYn)) {
				vCount = rlResultOrganismRepository
						.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(cultureTetsYn, null,
								facilityId, testCode, testCode);
			}
			if (vCount == 0) {
				vFinalYn = "X";
			}
			if (vCount > 0 && !"F".equals(releaseType)) {
				vFinalYn = "N";
			} else if (vCount > 0 && "F".equals(releaseType)) {
				vFinalYn = "Y";
			}
			return vFinalYn;
		}

		// getImageDate
		String getImageDate(Long specimenNo, String testCode, String facilityId)
				throws IOException, InterruptedException {
			return imgDetailsRepository.getImageDateBySpecimenNumber(specimenNo.toString(), testCode, facilityId);
		}

		/**
		 * RL_NEAR_EXCEED_TAT
		 */
		@Override
		public Map<String, Integer> getRlNearExceedTat(String sectionCode) throws IOException, InterruptedException {
			String pTestCode = null;
			String pNearCrossCount = "A";
			String pStage="O";
			return getRlRequestHeaderDetails(pStage,sectionCode, pTestCode, pNearCrossCount);
		}

		/**
		 * procedures: RL_GET_REQ_HEADER_DETAILS
		 */
		public Map<String, Integer> getRlRequestHeaderDetails(String pStage,String sectionCode, String pTestCode,String pNearCrossCount) {
			Integer ltatCutOffPercent = rlSectionCtlRepository.findtatCutOffPercent(sectionCode);
			String vSpecNo;
			String vTestCode;

		TestCode testCodeOutput;
		Double averageTat;
		String averageTatUnit;
		Double lTestCutoffPercent;
		Map<String, Integer> mp = new HashMap<>();
		int lCrossedTestCutoff1 = 0;
		int lNearingCutoff1 = 0;
		int lCrossedTestCutoff3 = 0;
		int lNearingCutoff3 = 0;

		List<RlReportHeaderTypeDTO> reportHeader = new ArrayList<>();
		if (null != pTestCode) {
			int index = pTestCode.indexOf('#');
			vSpecNo = (index != -1) ? pTestCode.substring(0, index) : pTestCode;

				vTestCode = (index != -1) ? pTestCode.substring(0, index) : pTestCode;
			} else {
				vSpecNo = null;
				vTestCode = null;
			}
			List<RequestHeader> outerLoopResults = rlRequestHeaderRepository.getListofRequestHeader(sectionCode,
					vTestCode,vSpecNo ,pStage);
			for (RequestHeader result : outerLoopResults) {
				List<Map<String, Object>> details = rlRequestHeaderRepository
						.findBySpecimenNoAndResultStatusAndTestCode(result.getSpecimenNo(), sectionCode, vTestCode);

			for (Map<String, Object> detail : details) {
				String testCode = (String) detail.get("Test_Code");
				testCodeOutput = testCodeRepository.findByTestCode(testCode);
				if (null != testCodeOutput) {
					averageTat = testCodeOutput.getAverageTat() != null ? Double.valueOf(testCodeOutput.getAverageTat()) : null;
					averageTatUnit = testCodeOutput.getAverageTatUnit();

					if (averageTat != null) {
						lTestCutoffPercent = (averageTat / 100) * ltatCutOffPercent;
						// RL_NEAR_CROSSED_COUNT
						mp = getRlNearCrossedCount(result.getSpecRecdDateTime(), averageTat, averageTatUnit,
								lTestCutoffPercent);

					}
					String groupTestYn = (String) detail.get("GROUP_TEST_YN");
					if (null != averageTat && "Y".equals(groupTestYn)) {
						List<RlGroupTestDetail> testDetails = rlTestDetailRepository.findByGroupTestCode(testCode);
						for (RlGroupTestDetail testDetail : testDetails) {
							RlGroupTestDetailId id = testDetail.getId();
							testCodeOutput = testCodeRepository.findByTestCode(id.getTestCode());
							averageTat = testCodeOutput.getAverageTat() != null ? Double.valueOf(testCodeOutput.getAverageTat()) : null;
							averageTatUnit = testCodeOutput.getAverageTatUnit();
							if (null != averageTat) {
								lTestCutoffPercent = (averageTat / 100) * ltatCutOffPercent;
								mp = getRlNearCrossedCount(result.getSpecRecdDateTime(), averageTat, averageTatUnit,
										lTestCutoffPercent);
							}
							lCrossedTestCutoff1 = mp.get("l_crossed_test_cutoff1");
							lNearingCutoff1 = mp.get("l_nearing_cutoff1");
							if (lCrossedTestCutoff1 > 0 || lNearingCutoff1 > 0) {
								break;
							}
						}
					}
					if (pNearCrossCount == "A" && (lCrossedTestCutoff1 > 0 || lNearingCutoff1 > 0)) {
						RlReportHeaderTypeDTO headerTypeDTO = new RlReportHeaderTypeDTO(result.getSpecimenNo(),
								result.getSpecRecdDateTime(), result.getPatientId(), result.getEpisodeType(),
								result.getSourceCode(), result.getCategoryCode(), result.getCategoryYear(),
								result.getCategoryNumber(), result.getDonorSpecimen(), result.getUrgentIndicator());
						reportHeader.add(headerTypeDTO);
					} else if (pNearCrossCount == "N" && lNearingCutoff1 > 0) {
						RlReportHeaderTypeDTO headerTypeDTO = new RlReportHeaderTypeDTO(result.getSpecimenNo(),
								result.getSpecRecdDateTime(), result.getPatientId(), result.getEpisodeType(),
								result.getSourceCode(), result.getCategoryCode(), result.getCategoryYear(),
								result.getCategoryNumber(), result.getDonorSpecimen(), result.getUrgentIndicator());
						reportHeader.add(headerTypeDTO);
					} else if (pNearCrossCount == "C" && lCrossedTestCutoff1 > 0) {
						RlReportHeaderTypeDTO headerTypeDTO = new RlReportHeaderTypeDTO(result.getSpecimenNo(),
								result.getSpecRecdDateTime(), result.getPatientId(), result.getEpisodeType(),
								result.getSourceCode(), result.getCategoryCode(), result.getCategoryYear(),
								result.getCategoryNumber(), result.getDonorSpecimen(), result.getUrgentIndicator());
						reportHeader.add(headerTypeDTO);

						} else if ("T".equals(pNearCrossCount) && (lCrossedTestCutoff1 > 0 || lNearingCutoff1 > 0)) {
							log.info("Testting", result.getSpecimenNo());
						}

				}
				if (lCrossedTestCutoff1 > 0) {
					lCrossedTestCutoff3 = lCrossedTestCutoff1;
				} else
					lCrossedTestCutoff3 = 0;
				if (lNearingCutoff3 > 0)
					lNearingCutoff3 = lNearingCutoff1;
				else
					lNearingCutoff3 = 0;
				lCrossedTestCutoff1 = 0;
				lNearingCutoff1 = 0;

			}
			if ("T".equals(pNearCrossCount) || "A".equals(pNearCrossCount)) {
				if (lCrossedTestCutoff1 > 0 && lNearingCutoff1 > 0)
					break;

				} else if ("C".equals(pNearCrossCount)) {
					if (lCrossedTestCutoff1 > 0)
						break;
				} else if ("N".equals(pNearCrossCount) && lNearingCutoff1 > 0)
						break;
				
			}
			if ("T".equals(pNearCrossCount)) {
				
			}
			return mp;
		}
		

	/**
	 * procedure: RL_NEAR_CROSSED_COUNT
	 */
	Map<String, Integer> getRlNearCrossedCount(Date specDate, Double averagetTat, String avergaeTatUnit,
			Double lTestCutoffPercent) {
		int lCrossedtestCutOff = 0;
		int lNearingCutoff = 0;
		Map<String, Integer> result = new HashMap<>();
		Date latestspecDate = new Date();
		long sysDate = latestspecDate.getTime();
		Date latestNearingDate = new Date();
		if ("MIN".equals(avergaeTatUnit)) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(specDate);
			calendar.add(Calendar.MINUTE, (int) (averagetTat / 1440));
			latestspecDate = calendar.getTime();
		} else if ("HRS".equals(avergaeTatUnit)) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(specDate);
			calendar.add(Calendar.HOUR, (int) (60 / 1440 * averagetTat));
			latestspecDate = calendar.getTime();
		} else if ("DAY".equals(avergaeTatUnit)) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(specDate);
			calendar.add(Calendar.DAY_OF_MONTH, (int) Math.floor(averagetTat));
			latestspecDate = calendar.getTime();
		}
		if (sysDate > specDate.getTime()) {
			lCrossedtestCutOff++;
		} else {
			if ("MIN".equals(avergaeTatUnit)) {
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(specDate);
				calendar.add(Calendar.MINUTE, (int) (averagetTat / 1440));
				latestNearingDate = calendar.getTime();
			} else if ("HRS".equals(avergaeTatUnit)) {
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(specDate);
				calendar.add(Calendar.HOUR, (int) (60 / 1440 * averagetTat));
				latestNearingDate = calendar.getTime();
			} else if ("DAY".equals(avergaeTatUnit)) {
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(specDate);
				calendar.add(Calendar.DAY_OF_MONTH, (int) Math.floor(averagetTat));
				latestNearingDate = calendar.getTime();
			}
			if (sysDate >= latestNearingDate.getTime()) {
				lNearingCutoff++;
			}
		}
		result.put("l_crossed_test_cutoff1", lCrossedtestCutOff);
		result.put("l_nearing_cutoff1", lNearingCutoff);
		result.put("p_total", lNearingCutoff + lCrossedtestCutOff);
		return result;
	}

	/**
	 * procedure: GET_USER_DEPT_MODIFY_RESULT
	 */
	@Override
	public void getUserDeptModifyResult(String facilityId, String user, String sectionCode, String languageId)
			throws IOException {
		Map<String, Object> resultAndDraft = syUserLangVwRepository.findResultAndPrintDraft(facilityId, user,
				sectionCode);
		if (null == resultAndDraft || resultAndDraft.isEmpty()) {
			log.error("Result and Draft Null");
			throw new BusinessException(ErrorCodes.ERROR_RL1021,
					ErrorCodes.ERROR_RL1021 + "- "+ entryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1021, languageId));
		}
		if (resultAndDraft.size() > 2) {
			log.error("Result and Draft is more than 1");
			throw new BusinessException(ErrorCodes.ERROR_RL3129,
					ErrorCodes.ERROR_RL3129 + "- "+ entryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3129, languageId));
		}
	}

	/**
	 * procedure: PAT_HAAD_DTLS
	 * 
	 */
	@Override
	public void getPatHaadDetails(String patientId, String facilityId, String episodeType) {
		String ret = null;
		if (null != patientId && episodeType != "R") {
			ret = getMrHaadDetails(patientId, facilityId); // will look into it ;
		}
		if (null != ret) {
			getRlHaadDetails(ret);
		}
	}

	/**
	 * procedure: RL_HAAD_DTLS
	 * 
	 * @param it will take the ret param as string
	 */
	void getRlHaadDetails(String ret) {
		String firstDisease = getSubstringBeforeDelimiter(ret, "|");

		// Remaining part after first disease
		String remain1 = getSubstringAfterDelimiter(ret, "|");

		// Second disease
		String secondDisease = getSubstringBeforeDelimiter(remain1, "|");

		// Remaining part after second disease
		String remain2 = getSubstringAfterDelimiter(remain1, "|");

		// Third disease
		String thirdDisease = getSubstringBeforeDelimiter(remain2, "|");

		// Remaining part after third disease
		String remain3 = getSubstringAfterDelimiter(remain2, "|");

		// Fourth disease
		String fourthDisease = getSubstringBeforeDelimiter(remain3, "|");

		// Remaining part after fourth disease
		String remain4 = getSubstringAfterDelimiter(remain3, "|");

		// Fifth disease (if any)
		String fifthDisease = getSubstringBeforeDelimiter(remain4, "|");
		String P_DIS_1 = getDiseaseFromColumn(firstDisease);
		String M_COL_1 = getColorCodeFromColumn(firstDisease);

		String P_DIS_2 = getDiseaseFromColumn(secondDisease);
		String M_COL_2 = getColorCodeFromColumn(secondDisease);

		String P_DIS_3 = getDiseaseFromColumn(thirdDisease);
		String M_COL_3 = getColorCodeFromColumn(thirdDisease);

		String P_DIS_4 = getDiseaseFromColumn(fourthDisease);
		String M_COL_4 = getColorCodeFromColumn(fourthDisease);

		String P_DIS_5 = getDiseaseFromColumn(fifthDisease);
		String M_COL_5 = getColorCodeFromColumn(fifthDisease);

		// Call to the procedure RL_GET_COLOR_CODE (you can implement your own method)
		// RL_GET_COLOR_CODE(M_COL_1, M_COL_2, M_COL_3, M_COL_4, M_COL_5); // TODO

		// Assigning color codes to the output variables (P_COL_X)
		String P_COL_1 = M_COL_1;
		String P_COL_2 = M_COL_2;
		String P_COL_3 = M_COL_3;
		String P_COL_4 = M_COL_4;
		String P_COL_5 = M_COL_5;
	}

	public static String getSubstringBeforeDelimiter(String str, String delimiter) {
		if (str != null && str.contains(delimiter)) {
			return str.substring(0, str.indexOf(delimiter));
		} else {
			return str; // Return the string as is if no delimiter is found
		}
	}

	// Helper method to extract substring after delimiter
	public static String getSubstringAfterDelimiter(String str, String delimiter) {
		if (str != null && str.contains(delimiter)) {
			return str.substring(str.indexOf(delimiter) + delimiter.length());
		} else {
			return ""; // Return an empty string if no delimiter is found
		}
	}

	public static String getDiseaseFromColumn(String columnValue) {
		int delimiterIndex = columnValue.indexOf("~");
		if (delimiterIndex > 0) {
			return columnValue.substring(0, delimiterIndex);
		} else {
			return columnValue; // Return the full string if no delimiter is found
		}
	}

	// Helper method to extract the last 6 characters (color code) from column
	public static String getColorCodeFromColumn(String columnValue) {
		int length = columnValue.length();
		if (length >= 6) {
			return columnValue.substring(length - 6); // Extract the last 6 characters
		} else {
			return columnValue; // If less than 6 characters, return the full string
		}
	}

	/**
	 * procedure: MR_HAAD_DTLS(DB)
	 * 
	 * @param this function have two paramater patientId and faclityId
	 * @return string value that will contain the ret
	 */
	String getMrHaadDetails(String patientId, String facilityId) {

		String procedureCall = "{call MR_HAAD_DTLS(?,?)}";

		return jdbcTemplate.execute(connection -> {
			CallableStatement callableStatement = connection.prepareCall(procedureCall);
			callableStatement.setString(1, patientId);
			callableStatement.setString(2, facilityId);

			callableStatement.registerOutParameter(3, Types.VARCHAR);
			callableStatement.registerOutParameter(4, Types.VARCHAR);
			return callableStatement;

		}, (CallableStatement callableStatement) -> {
			callableStatement.execute();
			String returnValue = callableStatement.getString(3);
			String errorMsg = callableStatement.getString(4);
			if (errorMsg != null && !errorMsg.isEmpty()) {
				throw new RuntimeException("Error: " + errorMsg);
			}

				return returnValue;
			});
		}

		/**
		 * procedure: KEY-ENTQRY
		 * 
		 */

		void getKeyEntryQuery(HoldTabRequestDTO holdTabRequestDTO)
				throws IOException, InterruptedException {
			String patientId=holdTabRequestDTO.getPatientId();
			String sectionCode=holdTabRequestDTO.getSectionCode();
			String facilityId=holdTabRequestDTO.getFacilityId();
			String languageId=holdTabRequestDTO.getLanguageId();
			String specimenNo=holdTabRequestDTO.getSpecimenNo();
			String user=holdTabRequestDTO.getUser();
			List<InvestigationDTO> investigationDTO=holdTabRequestDTO.getInvestigationDetailsList();
			if (null != patientId) {
				getClearinEnterQuery(sectionCode, facilityId, languageId);

			}
			getUserDeptModifyResult(facilityId, user, sectionCode, languageId);
			Optional<RequestHeader> requestHeader = rlRequestHeaderRepository.findById(Long.parseLong(specimenNo));
			String donorSpecimenYn = null;
			Date specReqdTime = null;
			if (requestHeader.isPresent()) {
				specReqdTime = requestHeader.get().getSpecRecdDateTime();
				donorSpecimenYn = requestHeader.get().getDonorSpecimen();

			}

			if (null != specReqdTime) {
				if ((donorSpecimenYn == null ? "N" : donorSpecimenYn).equals(YesOrNoValue.YES.toString())) {
					if ((donorSpecimenYn == null ? "N" : donorSpecimenYn).equals(YesOrNoValue.YES.toString())) {
						entryService.displayPrevResult(specimenNo);
					}
				} else
					entryService.displayPrevResult(specimenNo);
			}
			getKeyNxtBlock(investigationDTO, patientId, facilityId, user, sectionCode);

		}

		/**
		 * procedures: clear_in_enter_query
		 */

		void getClearinEnterQuery(String sectionCode, String facilityId, String languageId)
				throws IOException, InterruptedException {
			Map<String, Object> sectionDesc = getSectionDesc(sectionCode, facilityId);
			String pOperationalModules = entryService.getOperationalModules(facilityId);
			InterfaceFlagsDTO interfaceFlagsDTO = entryService.getInterfaceFlags(pOperationalModules, facilityId);
			Map<String, Object> categoryUsed = getCategoryUsed(facilityId, sectionCode);
			AccEntityResponse entityResponse = entryService.getEntityDetails(facilityId, languageId);
			if ("N".equals(entityResponse.getStatus())) {
				throw new BusinessException(ErrorCodes.ERROR_RL7048,
						ErrorCodes.ERROR_RL7048 + "- "+ entryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7048, languageId));
			}
		}

		/**
		 * procedures: get_category_used
		 */
		@Override
        public Map<String, Object> getCategoryUsed(String facilityId, String sectionCode) {
			Map<String, Object> categoryUsed = rlSectionCtlRepository.getCategoryUsedandUserprint(facilityId,
					sectionCode);
			return categoryUsed;
		}

		/**
		 * procedures: KEY-NXTBLK
		 */
		void getKeyNxtBlock(List<InvestigationDTO> investigationDTOs, String patientId, String facilityId,
				String user, String sectionCode) {

			if (null != patientId) {
				getCheckResulted(investigationDTOs, "DOWN", facilityId, user, sectionCode);
			}
		}

		/**
		 * procedures: CHECK_RESULTED
		 * 
		 * Need to check with client and will fix this procedure as Discuss with satya
		 */
		void getCheckResulted(List<InvestigationDTO> investigationDTOs, String key, String facilityId,
				String user, String sectionCode) {
			int vNextRecord = 0;
			int vRecordNum = 0;
			Map<String, Object> modifyYn = syUserLangVwRepository.findResultAndPrintDraft(facilityId, user,
					sectionCode);
			String modifyresultYn = String.valueOf(modifyYn.get("MODIFY_RESULT_YN"));
			int size = investigationDTOs.size();
			int ndFirstTime = 0;
			String ndModifiedFlag = "N";
			if ("Y".equals(modifyresultYn) && "Y".equals(ndModifiedFlag == null ? "N" : ndModifiedFlag)) {
				vNextRecord = 0;
				if ("DOWN".equals(key)) {
					for (InvestigationDTO investigation : investigationDTOs) {
						if (0 != ndFirstTime) {
							ndFirstTime++;
						}
						ndFirstTime = 1;
						if ("O".equals(investigation.getStatus()) && "Y".equals(ndModifiedFlag)) {
							break;
						}
					}
				}
			}
		}

		/**
		 * procedure: GET_NEXT_SPECIMEN_NO
		 * 
		 */
		List<String> getNextSpecimenNo(String sectionCode, String rspNo, String facilityId,
				String performSiteCode, String workGroupCode) {
			Optional<SpecimenPriorityDTO> specimenPriorityDTO = rlRequestHeaderRepository.findNextSpecimen(sectionCode,
					rspNo, facilityId, performSiteCode, workGroupCode);
			List<String> str = new ArrayList<>();
			if (specimenPriorityDTO.isPresent()) {
				str.add(specimenPriorityDTO.get().getPriority());
				str.add(specimenPriorityDTO.get().getSpecimenNo().toString());
				return str;
			}
			return Collections.emptyList();
		}

	/**
	 * PROCEDURE: CONTROL_ICON
	 *
	 * @param vMode the mode to control
	 * @return always null
	 */
	String controlIcon(String vMode) {
		log.debug("Control icon called with mode: {}", vMode);
		return null;
	}


	/**
	 * PROCEDURE: NEW_FORM_OPEN
	 *
	 * Initializes and opens a new form based on the provided section, facility, language, user, and form details.
	 * Configures UI properties, validates operational modules, category usage, and entity details.
	 *
	 * @param sectionCode      the section code
	 * @param facilityId       the facility ID
	 * @param languageId       the language ID
	 * @param callingForm      the name of the calling form
	 * @param userId           the user ID
	 * @param performSiteCode  the performing site code
	 * @param workGroupCode    the workgroup code
	 * @param functionName     the function name
	 * @param priority         the priority
	 * @return a map containing item properties like text, notify, addImage, and servPanelDetails
	 * @throws IOException if an I/O error occurs
	 * @throws InterruptedException if the operation is interrupted
	 */
	public void newFormOpen(String sectionCode, String facilityId, String languageId,
							String callingForm, String userId, String performSiteCode,
							String workGroupCode, String functionName, String priority)
			throws IOException, InterruptedException {


		log.debug("Opening new form with sectionCode: {}, facilityId: {}, languageId: {}, callingForm: {}, userId: {}, performSiteCode: {}, workGroupCode: {}, callingFunction: {}, priority: {}",
				sectionCode, facilityId, languageId, callingForm, userId, performSiteCode, workGroupCode, functionName, priority);

		Map<String, Object> itemProperties = new HashMap<>();
		itemProperties.put("text", "notEnabled");
		itemProperties.put("notify", "notEnabled");
		itemProperties.put("addImage", "notEnabled");

		String operationalModules = entryService.getOperationalModules(facilityId);

		InterfaceFlagsDTO dto = resultEntryService.getInterfaceFlags(operationalModules, facilityId);
		if (dto.getBlYn() != YesOrNoValue.NO.getValue()) {
			itemProperties.put("servPanelDetails", "visible");
		} else {
			itemProperties.put("servPanelDetails", "notVisible");
		}

		getCategoryUsed(facilityId, sectionCode);

		AccEntityResponse response = resultEntryService.getEntityDetails(facilityId, languageId);
		String status = response.getStatus() != null ? response.getStatus().toString() : null;
		if (status != null && status.equals(String.valueOf(YesOrNoValue.NO.getValue()))) {
			log.error("Entity status check failed with ERROR_RL7048 for facilityId: {}, languageId: {}", facilityId, languageId);
			throw new BusinessException(ErrorCodes.ERROR_RL7048,
					ErrorCodes.ERROR_RL7048 + "- "+ entryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7048, languageId));
		}

		Set<String> allowedForms = AllowedCallingForm.getAllowedFormNames();

		if (callingForm != null && allowedForms.contains(callingForm.toUpperCase())) {
			log.debug("Calling form {} is allowed. Initializing result entry form.", callingForm);
			SpecimenListRequestDto requestDto = SpecimenListRequestDto.builder()
					.facilityId(facilityId)
					.languageId(languageId)
					.userId(userId)
					.performSiteCode(performSiteCode)
					.workGroupCode(workGroupCode)
					.callingFunction(functionName)
					.priority(priority)
					.build();
			resultEntryService.resultEntryFormInit(requestDto,null);
		} else {
			log.debug("Calling form {} is not in allowed list. Controlling icon.", callingForm);
			controlIcon(CONTROL_ICON);
		}
	}
	/**
	 * Handles the cancel button flow logic for a specimen form.
	 * <p>
	 * This method performs operations such as unlocking the specimen, disabling buttons,
	 * re-opening the form, and checking for TAT (Turnaround Time) thresholds.
	 * </p>
	 *
	 * @param requestDto the request data containing facility, specimen, patient, user, and form details
	 * @return a map containing the results of the operation, including flags like "showTatCount"
	 * @throws IOException if an error occurs while retrieving machine name or system resources
	 * @throws InterruptedException if the process is interrupted
	 */
	public Map<String, Object> cancelButtonFlow(CancelButtonFlowRequestDto requestDto) throws IOException, InterruptedException {
		log.info("Starting form trigger handling for specimen: {}", requestDto.getSpecimenNo());
		Map<String, Object> result = new HashMap<>();
		String workStation = requestDto.getWsNo();
		String enableDisableYn = YesOrNoValue.NO.getValue();

		if (isExitForm(requestDto.getCallingForm())) {
			resultReleaseService.processSpecimenLockDetails(
					requestDto.getFacilityId(),
					requestDto.getSpecimenNo(),
					requestDto.getPatientId(),
					requestDto.getSectionCode(),
					FUNCTION_ID,
					requestDto.getUserId(),
					workStation, workStation,
					requestDto.getFacilityId(), workStation,
					requestDto.getFacilityId(), "D"
			);
			return result;
		}

		if (requestDto.getPatientId() != null) {
			resultReleaseService.processSpecimenLockDetails(
					requestDto.getFacilityId(),
					requestDto.getSpecimenNo(),
					requestDto.getPatientId(),
					requestDto.getSectionCode(),
					FUNCTION_ID,
					requestDto.getUserId(),
					workStation, workStation,
					requestDto.getFacilityId(), workStation,
					requestDto.getFacilityId(), "D"
			);
		}

		resultReleaseService.enableDisableButtons("RD",FUNCTION_ID);
		newFormOpen(
				requestDto.getSectionCode(),
				requestDto.getFacilityId(),
				requestDto.getLanguageId(),
				requestDto.getCallingForm(),
				requestDto.getUserId(),
				requestDto.getPerformSiteCode(),
				requestDto.getWorkGroupCode(),
				requestDto.getFunctionName(),
				requestDto.getPriority()
		);

		Long nearCrossedTat = smFunctionControlRepository.getTatCount() != null ? smFunctionControlRepository.getTatCount() : 0L;
		if (nearCrossedTat > 0) {
			getRlNearExceedTat(requestDto.getSectionCode());
		} else {
			result.put("showTatCount", false);
		}

		return result;
	}

	/**
	 * Checks if the calling form requires immediate exit
	 */
	boolean isExitForm(String formName) {
		if (formName == null) return false;

		Set<String> exitForms = ExitForms.getExitFormNames();

		return exitForms.contains(formName.toUpperCase());
	}



	public void saveTransactionSaveHold(HoldTabRequestDTO requestDTO) throws IOException, InterruptedException, ParseException{

		List<InvestigationResultDTO> investigationResultDTOs = new ArrayList<>();
		for(InvestigationDTO investigationDTO : requestDTO.getInvestigationDetailsList()){
			InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
			investigationResultDTO.setGroupCode(investigationDTO.getGroup());
			investigationResultDTO.setTestCode(investigationDTO.getTest());
			investigationResultDTO.setStatus(investigationDTO.getStatus());
			investigationResultDTO.setNumericPrefix(investigationDTO.getNumericPrefix());
			investigationResultDTO.setNumericResult(investigationDTO.getNumericResult());
			investigationResultDTO.setResultCommentCode1(investigationDTO.getResultCommentCode1());
			investigationResultDTO.setResultCommentCode2(investigationDTO.getResultCommentCode2());
			investigationResultDTO.setResultCommentCode3(investigationDTO.getResultCommentCode3());
			investigationResultDTO.setResultCommentCode4(investigationDTO.getResultCommentCode4());
			investigationResultDTO.setResultCommentDesc1(investigationDTO.getResultCommentDesc1());
			investigationResultDTO.setResultCommentDesc2(investigationDTO.getResultCommentDesc2());
			investigationResultDTO.setResultCommentDesc3(investigationDTO.getResultCommentDesc3());
			investigationResultDTO.setResultCommentDesc4(investigationDTO.getResultCommentDesc4());
			investigationResultDTOs.add(investigationResultDTO);
		}
		for(InvestigationResultDTO investigationResultDTO : investigationResultDTOs){
			saveInvestigation(requestDTO, investigationResultDTO, investigationResultDTOs);
		}
	}
	
	@Transactional
	public void saveInvestigation(HoldTabRequestDTO requestDTO, InvestigationResultDTO investigationResultDTO, List<InvestigationResultDTO> testCodes) throws IOException, InterruptedException, ParseException {
		String lSpecimenNo=requestDTO.getSpecimenNo();
		String lPatientId=requestDTO.getPatientId();
		String facilityId=requestDTO.getFacilityId();
		String languageId=requestDTO.getLanguageId();
		String sectionCode=requestDTO.getSectionCode();
		String performSiteCode=requestDTO.getPerformSiteCode();
		String applicationVersion=requestDTO.getVersion();
		String userId=requestDTO.getUser();
		String ndUpdReqHdrYn = null;
		String ndPrintResultYn = null;
		String orderId = null;
		String orderTypeCode = null;
		String encounterId = null;
		String numericResult = investigationResultDTO.getNumericResult();
		String ndInsertSpecimenForPrint = null;
		String sourceType = null;
		if (lSpecimenNo!=null) {
			ndUpdReqHdrYn = Variables.N;

		log.info("Performing validation for PatientId: {}", lPatientId);
		ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
                validationRequestDTO.setPatientId(lPatientId);
                validationRequestDTO.setFacilityId(facilityId);
                validationRequestDTO.setApplicationVersion(applicationVersion);
                validationRequestDTO.setPerformSiteCode(performSiteCode);
                validationRequestDTO.setSectionCode(sectionCode);
                validationRequestDTO.setLanguageId(languageId);
                validationRequestDTO.setUserId(userId);
                validationRequestDTO.setListOfTestCodes(testCodes);
                if (!(numericResult != null ? numericResult : Variables.EXCLAMATORY).equals(numericResult)) {
                    releaseButtonService.rlFunction(validationRequestDTO);
                }
				validationAndReflexTests.rlDerive(validationRequestDTO);
				Map<String, Object> checkResultStatus = resultReleaseService.checkResultStatus(testCodes,null,
                        Long.parseLong(lSpecimenNo),Variables.R,facilityId, validationRequestDTO.getSourceCode(),sourceType, validationRequestDTO.getUserId(), requestDTO.getWorkStationNo(),null,
                        lPatientId, languageId,applicationVersion,null);
				orderId = String.valueOf(checkResultStatus.get("orderId"));
				orderTypeCode = String.valueOf(checkResultStatus.get("orderTypeCode"));
				encounterId = String.valueOf(checkResultStatus.get("encounterId"));
                if (ndUpdReqHdrYn.equals(Variables.Y)) {
                    resultReleaseService.updateRequestHeader(lPatientId, lSpecimenNo, facilityId, validationRequestDTO.getUserId(),languageId);
                }
				String ndIntervalTestYn = resultEntryService.checkIntervalSpecimen(lSpecimenNo, facilityId);
            	log.info("Preparing final transaction data for specimenNo={}", lSpecimenNo);
				prepareSaveTransaction(requestDTO, ndIntervalTestYn, ndPrintResultYn, ndInsertSpecimenForPrint,
						lSpecimenNo, facilityId, sectionCode, languageId, lPatientId, orderId, orderTypeCode, encounterId);
			}
		log.info("completed save and hold for specimenNo={}", lSpecimenNo);
	}

	public void prepareSaveTransaction(HoldTabRequestDTO requestDTO,String ndIntervalTestYn, String ndPrintResultYn, String ndInsertSpecimenForPrint, String lSpecimenNo, String facilityId, String sectionCode, String languageId, String lPatientId, String orderId, String orderTypeCode, String encounterId) {
		String lStat = null;
		int pSmsNotiDepFaci = 0;
		SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
		saveTransactionDTO.setUserId(requestDTO.getUser());
		saveTransactionDTO.setSpecimenNo(requestDTO.getSpecimenNo());
		saveTransactionDTO.setFacilityId(requestDTO.getFacilityId());
		saveTransactionDTO.setSectionCode(requestDTO.getSectionCode());
		saveTransactionDTO.setLanguageId(requestDTO.getLanguageId());
		saveTransactionDTO.setPatientId(requestDTO.getPatientId());
		saveTransactionDTO.setOrderId(orderId);
		saveTransactionDTO.setOrderTypeCode(orderTypeCode);
		saveTransactionDTO.setEncounterId(encounterId);
		if (requestDTO.getHistologicalMarkerCode() != null) {
			updateSampleMarkerCode(requestDTO.getPatientId(), Long.parseLong(requestDTO.getSpecimenNo()),
					requestDTO.getHistologicalMarkerCode(), requestDTO.getFacilityId(), requestDTO.getWorkStationNo(),
					requestDTO.getUser());
		}
		if(requestDTO.getComments() != null) {
			updateClinicalComments(requestDTO.getComments(), requestDTO.getPatientId(), requestDTO.getSpecimenNo(), requestDTO.getFacilityId(), requestDTO.getUser(), requestDTO.getWorkStationNo());
		}
		if (ndIntervalTestYn.equals(Variables.Y)) {

            if (orderId !=null){
                lStat = resultReleaseService.updateOrderStatus(lSpecimenNo, facilityId, orderTypeCode, orderId, saveTransactionDTO.getUserId());

                if (Variables.E.equals(lStat)){
                    throw new BusinessException(ErrorCodes.ERROR_RL3244,
                            ErrorCodes.ERROR_RL3244 + "- " + resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId));
                }
			}
            pSmsNotiDepFaci = resultEntryRepository.countSmsNotifDepFaci();
            if (pSmsNotiDepFaci>0){
                resultReleaseService.insertSmsInterface(saveTransactionDTO);
            }
		}
	}
	/**
	 * procedures: update_sample_marker_code
	 * @param patientId
	 * @param specimenNo
	 * @param anatomyUserMarkerCode
	 * @param facilityId
	 * @param wsNo
	 * @param userId
	 */
	@Transactional
	public void updateSampleMarkerCode(String patientId, Long specimenNo, String anatomyUserMarkerCode, String facilityId, String wsNo, String userId) {
        String existingMarkerCode = rlRequestHeaderRepository.findAnatomyUserMarkerCode(patientId, specimenNo, facilityId);

        if ((existingMarkerCode == null ? "!" : existingMarkerCode).equals(anatomyUserMarkerCode == null ? "!" : anatomyUserMarkerCode)) {
            return;
        }

        rlRequestHeaderRepository.updateAnatomyUserMarkerCode(anatomyUserMarkerCode, patientId, specimenNo, facilityId, wsNo, userId);
    }
	public void updateClinicalComments(List<ClinicalCommentDTO> comments, String patientId, String specimenNo, String facilityId, String userId, String workStationNo) {
		for(ClinicalCommentDTO comment : comments) {
			RlPatientClinicalText rlPatientClinicalText = new RlPatientClinicalText();
			rlPatientClinicalText.setPatientId(patientId);
			rlPatientClinicalText.setSpecimenNo(Long.parseLong(specimenNo));
			rlPatientClinicalText.setOperatingFacilityId(facilityId);
			rlPatientClinicalText.setAddedById(userId);
			rlPatientClinicalText.setAddedDate(new Date());
			rlPatientClinicalText.setModifiedById(userId);
			rlPatientClinicalText.setModifiedDate(new Date());
			rlPatientClinicalText.setClinicalText(comment.getClinicalText());
			rlPatientClinicalText.setClinicalTextCode(comment.getClinicalTextCode());
			rlPatientClinicalText.setModifiedAtWsNo(workStationNo);
			rlPatientClinicalText.setAddedAtWsNo(workStationNo);
			rlPatientClinicalTextRepository.save(rlPatientClinicalText);
		}
	}
	/**
	 * COMMIT_FORM_PROC
	 */
    @Override
	public void saveTrancsctionHold(HoldTabRequestDTO holdTabRequestDTO, String callingFunction) throws IOException, InterruptedException, ParseException{
		SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
		saveTransactionDTO.setUserId(holdTabRequestDTO.getUser());
		saveTransactionDTO.setSpecimenNo(holdTabRequestDTO.getSpecimenNo());
		saveTransactionDTO.setFacilityId(holdTabRequestDTO.getFacilityId());
		saveTransactionDTO.setSectionCode(holdTabRequestDTO.getSectionCode());
		saveTransactionDTO.setLanguageId(holdTabRequestDTO.getLanguageId());
		saveTransactionDTO.setPatientId(holdTabRequestDTO.getPatientId());
		saveTransactionDTO.setPerformSiteCode(holdTabRequestDTO.getPerformSiteCode());
		saveTransactionDTO.setApplicationVersion(holdTabRequestDTO.getVersion());
		saveTransactionDTO.setPrioritySpecimen(holdTabRequestDTO.isPrioritySpecimen());
		saveTransactionDTO.setNotifyRecords(holdTabRequestDTO.getNotifyRecords());
		saveTransactionDTO.setClinicalHistory(holdTabRequestDTO.getComments());
		saveTransactionDTO.setHistologicalMarkerCode(holdTabRequestDTO.getHistologicalMarkerCode());
		saveTransactionDTO.setHistologicalMarkerDesc(holdTabRequestDTO.getHistologicalMarkerDesc());
		saveTransactionDTO.setModifiedText(holdTabRequestDTO.getRemarkText());
		saveTransactionDTO.setModifiedCode(holdTabRequestDTO.getRemarkCode());
		saveTransactionDTO.setWorkStationNo(holdTabRequestDTO.getWorkStationNo());
		List<InvestigationResultDTO> investigationResultDTOs = new ArrayList<>();
		Optional<RlRequestHeader> rlRequestHeader = rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(helperService.parseLongSafe(saveTransactionDTO.getSpecimenNo(), null), saveTransactionDTO.getFacilityId());
		Set<String> testCodes = holdTabRequestDTO.getInvestigationDetailsList().stream().map(InvestigationDTO::getTest).collect(Collectors.toSet());
		List<RlTestCode> testCodeList = rlTestCodeRepository.findAllByTestCodeIn(testCodes);
		Map<String,RlTestCode> testCodeMap = testCodeList.stream().collect(Collectors.toMap(RlTestCode::getTestCode, Function.identity()));

		for(InvestigationDTO investigationDTO : holdTabRequestDTO.getInvestigationDetailsList()) {
			InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
			investigationResultDTO.setGroupCode(
					investigationDTO.getGroup() == null ? investigationDTO.getTest() : investigationDTO.getGroup());
			investigationResultDTO.setTestCode(investigationDTO.getTest());
			investigationResultDTO.setStatus(investigationDTO.getStatus());
			investigationResultDTO.setNumericResult(investigationDTO.getNumericResult());
			investigationResultDTO.setNumericPrefix(investigationDTO.getNumericPrefix());
			investigationResultDTO.setResultCommentCode1(investigationDTO.getResultCommentCode1());
			investigationResultDTO.setResultCommentCode2(investigationDTO.getResultCommentCode2());
			investigationResultDTO.setResultCommentCode3(investigationDTO.getResultCommentCode3());
			investigationResultDTO.setResultCommentCode4(investigationDTO.getResultCommentCode4());
			investigationResultDTO.setResultCommentDesc1(investigationDTO.getResultCommentDesc1());
			investigationResultDTO.setResultCommentDesc2(investigationDTO.getResultCommentDesc2());
			investigationResultDTO.setResultCommentDesc3(investigationDTO.getResultCommentDesc3());
			investigationResultDTO.setResultCommentDesc4(investigationDTO.getResultCommentDesc4());
			investigationResultDTO.setRlTextResultDTOList(investigationDTO.getRlTextResultDTOList());
			investigationResultDTO.setAddWorkCount(investigationDTO.getAddWorkCount());
			investigationResultDTO.setRuleCode(investigationDTO.getRuleCode());
			investigationResultDTO.setReflexBeforeReleaseYn(investigationDTO.getReflexBeforeReleaseYn());
			investigationResultDTO.setHc(investigationDTO.getHc());
			//Setting RLTestcode before itself so no need to call testService again and again
			investigationResultDTO.setRlTestCode(testCodeMap.get(investigationDTO.getTest()));

			rlRequestHeader.ifPresent(investigationResultDTO::setRlRequestHeader);
			investigationResultDTOs.add(investigationResultDTO);
			saveTransactionDTO.setTestCodeDto(investigationResultDTO);			


		}
		callingFunction = "HOLD";
		saveTransactionDTO.setTestCodes(investigationResultDTOs);
		String prioritySpecimen = saveTransactionDTO.isPrioritySpecimen()
                ? YesOrNoValue.YES.getValue()
                : YesOrNoValue.NO.getValue();
        rlRequestHeaderRepository.updatePriorityStatus(prioritySpecimen, saveTransactionDTO.getSpecimenNo());
        releaseButtonService.saveClinicalHistoryData(saveTransactionDTO);
		releaseButtonService.saveTransaction(saveTransactionDTO, callingFunction);
	}
}
