package com.registration.service.impl;

import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.*;
import com.registration.enums.EpisodeType;
import com.registration.enums.YesOrNoValue;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.exception.ResourceNotFoundException;
import com.registration.model.RequestHeader;
import com.registration.model.RlPatientClinicalText;
import com.registration.repository.*;
import com.registration.service.PreInsertHeaderBlkService;
import com.registration.service.PreinsertService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreInsertHeaderBlkServiceImpl implements PreInsertHeaderBlkService {

    private final RlDefaultTaskRepository rlDefaultTaskRepository;
    private final RLSampleTaskDetailsRepository rlSampleTaskDetailsRepository;
    private final RLAdequacyCodeRepository rlAdequacyCodeRepository;
    private final RLBlocksForSampleRepository rlBlocksForSampleRepository;
    private final RLSampleDetailsRepository rlSampleDetailsRepository;
    private final PostFormsCommitServiceImpl postFormsCommitService;
    private final PreInsertHeaderServiceImpl preInsertHeaderService;
    private final InsertSampleServiceImpl insertSampleServiceImpl;
    private final OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    private final OrOrderCatalogRepository orOrderCatalogRepository;
	private final PreinsertService preinsertService;
    private final RegistrationServiceImpl registrationServiceImpl;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final RLReportsRepository rLReportsRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final BlAmReferralRepository blAmReferralRepository;
    private final PreInsertServiceImpl preInsertServiceImpl;
	private final HelperService helperService;
	private final RlPatientClinicalTextRepository rlPatientClinicalTextRepository;

	private final String ANATOMY_SITE = "ANATOMY_SITE";
    private final String FIXATIVE = "FIXATIVE";
    private final String TISSUE_DESC = "TISSUE_DESC";
    private final String ANATOMY_SAMPLE_ID = "ANATOMY_SAMPLE_ID";
    private final String NO_OF_BLOCKS = "NO_OF_BLOCKS";
	private final ApiService apiService;
	private final ObjectMapper objectMapper;
	private final ApiEndpoints apiEndpoints;
	static final String EPISODE_TYPE_REVIEW = "R";
    static final String POST_MODE_BATCH = "B";
	private static final String POST_MODE_AUTO = "A"; // Add this constant
	private static final String APPLICATION_VERSION = "4.1";
	private static final String APPL_ORDER_STATUS_TYPE = "25";
	private static final String ORDER_STATUS_TYPE = "20";

    /**
     * Procedure name : INSERT_DEFAULT_TASKS_BL
     * Inserts default tasks for a given test code, anatomy site, sample ID, block sequence number, and section code.
     * This method checks if any default tasks exist for the provided parameters, and if so, processes each task.
     * It also manages transaction boundaries and handles potential errors.
     *
     * @param testCode      the test code to identify the tasks
     * @param anatomySite   the anatomy site for the test
     * @param sampleId      the sample ID to associate with the task
     * @param blockSeqNo    the block sequence number to associate with the task
     * @param sectionCode   the section code to identify the task
     * @return a string indicating whether default tasks exist ("Y" or "N")
     */
	@Transactional
	public String insertDefaultTasksBl(String testCode, String anatomySite, String sampleId, String blockSeqNo,
			String sectionCode, String user, String facilityId, String wsNo, String specimenNo) {
		String defaultExists = "N";
		try {
			List<Object[]> tasks = rlDefaultTaskRepository.findDefaultTasks(sectionCode, testCode, anatomySite);

			if (!tasks.isEmpty()) {
				defaultExists = "Y";

				for (Object[] task : tasks) {
					String taskCode = (String) task[0];
					String slideLevelCode = (String) task[1];
					SampleTaskHdrDTO dto = SampleTaskHdrDTO.builder().sampleId(sampleId)
							.blockSeq(Integer.valueOf(blockSeqNo)).taskCode(taskCode).transSeq(null).taskInd("BL")
							.taskCompYn("N").slideLvlCode(slideLevelCode).anatomySlideNo("").currentUser(user)
							.facilityId(facilityId).workstationNo(wsNo).specimenNo(specimenNo).build();
					insertSampleServiceImpl.insertSampleTaskHdr(dto);
				}
			}
		} catch (Exception e) {
			log.error("Error fetching default task for testCode: {}", testCode, e);
		}
		return defaultExists;
	}

    /**
     * Procedure : GEN_ALPHA_NUMERIC_SERIES
     * Generates an alphanumeric series based on the provided sequence number (vSeqNo).
     * The series is formed using the alphabet string defined in the `Variables` class,
     * with logic to prepend either 'A' or 'B' depending on the sequence number range.
     *
     * @param vSeqNo The sequence number used to generate the alphanumeric series.
     * @return A map containing two key-value pairs:
     *         - "vAlphaSeq" (String): The generated alphanumeric series.
     *         - "vStat" (String): A status value indicating whether the process was successful or not.
     *         - If an error occurs during the generation, the status ("vStat") will be set to "NO".
     */

    Map<String, Object> generateAlphaNumericSeries(int vSeqNo){
        Map<String, Object> generateAlphaNumericSeries = new HashMap<>();
        int vNo = 0;
        String vAlphaSeq = null;
        String vStat = YesOrNoValue.NO.getValue();
        String lString = Variables.VAR_ALPHABETS;
        try {
            vStat = YesOrNoValue.YES.getValue();
            if(vSeqNo >= 53 && vSeqNo <= 78){
                vNo = vSeqNo - 52;
                vAlphaSeq = Variables.VAR_B +  lString.substring(0, vNo);
            }
            else if (vSeqNo >= 27 && vSeqNo <= 52) {
                vNo = vSeqNo - 26;
                vAlphaSeq = Variables.VAR_A +  lString.substring(0, vNo);
            }
            else {
                vAlphaSeq = lString.substring(0, vNo);
            }
        }
        catch (Exception e){
            vStat = YesOrNoValue.NO.getValue();
        }
        generateAlphaNumericSeries.put("vAlphaSeq", vAlphaSeq);
        generateAlphaNumericSeries.put("vStat", vStat);
        return generateAlphaNumericSeries;
    }

    // Procedure name : get_transaction_seq

    public Long getTransactionSeq(Long specimenNo, String facilityId) {
        return rlRequestHeaderRepository.getTransactionSeq(specimenNo, facilityId);
    }


    /**
     * Procedure name : INSERT_DEFAULT_TASKS_SA
     * Inserts default tasks for a specific section, test, and anatomy site into the RL_SAMPLE_TASK_DETAILS table.
     * This method fetches the default tasks based on sectionCode, testCode, and anatomySiteCode, generates a sample ID,
     * retrieves a transaction sequence number, and inserts records into the RL_SAMPLE_TASK_DETAILS repository.
     *
     * @param sectionCode    The section code for the task.
     * @param testCode       The test code for the task.
     * @param anatomySiteCode The anatomy site code for the task.
     * @param seqNo          The sequence number for the task.
     * @param specimenNo     The specimen number associated with the task.
     * @param facilityId     The facility ID where the task is to be performed.
     * @param wsNo           The work station number where the task is assigned.
     * @param userId         The user ID of the person performing the task.
     */

    @Transactional
    public void insertDefaultTasksSA(String sectionCode, String testCode,
                                     String anatomySiteCode, Long seqNo,
                                     Long specimenNo, String facilityId,
                                     String wsNo, String userId) {

        // Get default tasks
        List<Object[]> tasks = rlDefaultTaskRepository.findDefaultSATasks(
                sectionCode, testCode, anatomySiteCode);

        for (Object[] task : tasks) {
            String taskCode = (String) task[0];
            String slideLevelCode = (String) task[1];

            // generate_alpha_sequence procedure
            String sampleId = "";
            Map<String, Object> generateAlphaSequence = postFormsCommitService.generateAlphaSequence(Math.toIntExact(seqNo));
            sampleId = (String) generateAlphaSequence.get("vAlphaSeq");

            Long transSeqNo = getTransactionSeq(specimenNo, facilityId);
            preInsertHeaderService.updateNextTransSeq(transSeqNo, String.valueOf(specimenNo), facilityId);

            rlSampleTaskDetailsRepository.insertSampleTaskDetail(
                    facilityId, specimenNo, sectionCode, sampleId,
                    taskCode, transSeqNo,
                    Variables.VAR_SA,
                    Variables.VAR_SA,
                    wsNo,
                    userId,
                    "",
                    "",
                    "",
                    "",
                    ""
            );

			SampleTaskHdrDTO dto = SampleTaskHdrDTO.builder().sampleId(sampleId)
					.blockSeq(0).taskCode(taskCode).transSeq(transSeqNo != null ? transSeqNo : null) // Convert Long to Integer
					.taskInd("SA")
					.taskCompYn("N")
					.slideLvlCode(slideLevelCode).anatomySlideNo("") 
					.currentUser(userId)
					.facilityId(facilityId)
					.workstationNo(wsNo) 
				    .specimenNo(specimenNo != null ? String.valueOf(specimenNo) : null)
					.build();
			insertSampleServiceImpl.insertSampleTaskHdr(dto);		
        }
    }

	/**
	 * Inserts sample assignment details into the system.
	 *
	 * @param dto the {@link SampleAssignmentDto} object containing all relevant
	 *            sample assignment details such as sample ID, test information,
	 *            and assignment metadata.
	 *
	 * This method typically handles the persistence of sample data required for
	 * test execution or lab workflows.
	 */
	@Transactional
	public void insertSampleDetails(SampleAssignmentDto dto) {
		String testCode = dto.getTestCode();
		String sampleId = dto.getSampleId();
		Long seqNo = Long.valueOf(dto.getSeqNo());
		String anatomyCode = dto.getAnatomyCode();
		String tissueDesc = dto.getTissueDesc();
		String fixativeCode = dto.getFixativeCode();
		Long noOfBlocks = dto.getNoOfBlocks();
		Long specimenNo = dto.getSpecimenNo();
		String facilityId = dto.getFacilityId();
		String sectionCode = dto.getSectionCode();
		String urgencyIndicator = dto.getUrgencyIndicator();
		String consultantCode = dto.getConsultantCode();
		String assignTo = dto.getAssignTo();
		String wsNo = dto.getWsNo();
		String userId = dto.getUserId();
		try {

			if (noOfBlocks != null && noOfBlocks > 0) {
				rlSampleDetailsRepository.insertSampleDetails(facilityId, specimenNo, sampleId, sectionCode, testCode,
						seqNo, tissueDesc, anatomyCode, fixativeCode, null, urgencyIndicator, consultantCode, null,
						null, null, null, null, assignTo, null, Variables.VAR_SA, null, userId, wsNo, null, noOfBlocks,
						Variables.VAR_Y);

				// Insert blocks
				Long blockSeqNo = 1L;
				for (long i = 1; i <= noOfBlocks; i++) {
					String alphaSeq = "";
					Map<String, Object> generateAlphaSequence = postFormsCommitService
							.generateAlphaSequence(Math.toIntExact(seqNo));
					alphaSeq = (String) generateAlphaSequence.get("vAlphaSeq");
					String regrossId = "$" + blockSeqNo + "@" + blockSeqNo + "#0";

					rlBlocksForSampleRepository.insertBlockForSample(facilityId, specimenNo, sampleId, blockSeqNo,
							alphaSeq, 1L, Variables.VAR_N, Variables.VAR_N, "", regrossId, Variables.VAR_BL, userId,
							wsNo);

					// INSERT_DEFAULT_TASKS_BL procedure
					insertDefaultTasksBl(testCode, anatomyCode, sampleId, String.valueOf(blockSeqNo), sectionCode,
							userId, facilityId, wsNo, String.valueOf(specimenNo));
					blockSeqNo++;
				}
			} else {

				String adequacyCode = rlAdequacyCodeRepository.findDefaultAdequacyCode().orElse(null);

				rlSampleDetailsRepository.insertSampleDetails(facilityId, specimenNo, sampleId, sectionCode, testCode,
						seqNo, tissueDesc, anatomyCode, fixativeCode, adequacyCode, urgencyIndicator, consultantCode,
						null, null, null, null, null, assignTo, null, Variables.VAR_SA, null, userId, wsNo, null, null,
						null);

				// INSERT_DEFAULT_TASKS_SA procedure
				insertDefaultTasksSA(sectionCode, testCode, anatomyCode, seqNo, specimenNo, facilityId, wsNo, userId);
			}
		} catch (Exception e) {
			throw new RuntimeException("Error inserting sample details: " + e.getMessage(), e);
		}
	}
	
	 /**
     * Implementation of SET_INS_PARAMS_HDR procedure.
     * Sets the appropriate parameters for a header record based on its status:
     * - For new records (INSERT), sets ADDED_BY_ID and ADDED_DATE
     * - For all records, sets MODIFIED_BY_ID and MODIFIED_DATE
     * 
     * @param recordStatus the current record status ("INSERT" or other)
     * @param userId the user ID 
     */
    public Map<String, Object> setInsParamsHdr(String recordStatus, String userId ) {
        log.debug("Entering into setInsParamsHdr() Method with recordStatus: {}", recordStatus);
        Map<String, Object> headerRecord = new HashMap<>();
        // Get current date from database using SYSDATE
        java.util.Date today = new Date();
        
        // If record status is INSERT, set added by ID and added date
        if ("INSERT".equals(recordStatus)) {
            headerRecord.put("ADDED_BY_ID", userId);
            headerRecord.put("ADDED_DATE", today);
        }
        // For all records, set modified by ID and modified date
        headerRecord.put("MODIFIED_BY_ID", userId);
        headerRecord.put("MODIFIED_DATE", today);
        log.debug("Exiting setInsParamsHdr() Method with updated headerRecord: {}", headerRecord);
        return headerRecord;
    }
    
	/* Trigger Name : PreInsert headerblk */
	@Transactional
	public PreInsertHeaderBlkResponseDto preInsertHeaderBlk(PreInsertHeaderBlkRequestDto preInsertHeaderBlkRequestDto, SubmitRegistrationRequestDTO registrationRequestDTO)
			throws IOException, InterruptedException {

		String appVersion = preInsertHeaderBlkRequestDto.getAppVersion();
		String specimenNo = preInsertHeaderBlkRequestDto.getSpecimenNo();
		String facilityId = preInsertHeaderBlkRequestDto.getFacilityId();
		String orderId = preInsertHeaderBlkRequestDto.getOrderId();
		String referralCode = preInsertHeaderBlkRequestDto.getReferralCode();
		String languageId = preInsertHeaderBlkRequestDto.getLanguageId();
		String userId = preInsertHeaderBlkRequestDto.getUserId();
		String orderTypeCode = preInsertHeaderBlkRequestDto.getOrderTypeCode();
		String patientId = preInsertHeaderBlkRequestDto.getPatientId();
		String performSiteCode = preInsertHeaderBlkRequestDto.getPerformSiteCode();
		String sectionCode = preInsertHeaderBlkRequestDto.getSectionCode();
		String ndLocAccessType = preInsertHeaderBlkRequestDto.getNdLocAccessType();
		String orderComment = preInsertHeaderBlkRequestDto.getOrderComment();
		preInsertHeaderBlkRequestDto.setRequestCheckFlag(registrationRequestDTO.getRequestCheckFlag());
		String requestCheckFlag = preInsertHeaderBlkRequestDto.getRequestCheckFlag();

		List<ClinicalCommentDTO> commentsDto = registrationRequestDTO.getComments();

		String pSysDateYn = YesOrNoValue.NO.getValue(); // From app_customize
		Integer pNextTransSeqNo = 0;
		String pSampleAnatomyEnteredYn = YesOrNoValue.NO.getValue();
		Date specRegDate = null;
		OrderRequestDto orderRequestDto = new OrderRequestDto();
		pSysDateYn = pSysDateYn != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
		if (YesOrNoValue.YES.getValue().equals(pSysDateYn)) {
			specRegDate = new Date();
		}
		if (preInsertHeaderBlkRequestDto.getPNextTransSeqNo() > 0) { // Need to clarify
			pNextTransSeqNo += 1;
		}
		String mirrorNdAction = YesOrNoValue.YES.getValue();
		int vCount = checkQuestionnaireExist(specimenNo, facilityId);
		String ndSpecNoNullYn = preInsertHeaderBlkRequestDto.getNdSpecNoNullYn() != null ? YesOrNoValue.YES.getValue() : YesOrNoValue.NO.getValue();
		if (YesOrNoValue.YES.getValue().equals(ndSpecNoNullYn) || vCount == 0) {
			if (orderId != null) {
				orderRequestDto.setOrderId(orderId);
				orderRequestDto.setSpecimenNo(specimenNo);
				orderRequestDto.setPatientId(patientId);
				orderRequestDto.setSectionCode(sectionCode);
				orderRequestDto.setFacilityId(facilityId);
				orderRequestDto.setOrderTypeCode(orderTypeCode);
				orderRequestDto.setOrderComment(orderComment);
				orderRequestDto.setUserId(userId);
				orderRequestDto.setPerformSiteCode(performSiteCode);
				orderRequestDto.setApplicationVersion(appVersion);
				orderRequestDto.setNdLocAccessType(ndLocAccessType);
				orderRequestDto.setLanguageId(languageId);
				orderRequestDto.setWsId(preInsertHeaderBlkRequestDto.getWsNo());
				orderRequestDto.setComments(commentsDto);
				callBuildOrQuestText(orderRequestDto);
			}
		} else {
			saveClinicalCommentsHistory(registrationRequestDTO);
		}
		String ndOrderSpecYn = YesOrNoValue.YES.getValue();
		// :ENTITY_ID IS NULL
		String ndLocalEntityId = "";
		if (facilityId != null) {
			ndLocalEntityId = facilityId;
		}
		String cancelledYn = YesOrNoValue.NO.getValue();

		Map<String, Object> interfaceCheckDetails = registrationServiceImpl.interfaceCheckInstall(facilityId);
		String donorSpecNo = null;
		donorSpecNo = rlRequestHeaderRepository.getDonorSpecimenValue(specimenNo);
		Map<String, Object> postMode = rLReportsRepository.getPostModeAndLinkedPatId(referralCode);
		String chgPostMode = postMode != null ? (String) postMode.get("CHARGE_POSTING_MODE") : null;
		String ndCustCode = postMode != null ? (String) postMode.get("customerCode") : null;
		PreInsertHeaderBlkResponseDto returnDto;

		returnDto = handleInsertDetailsSample(interfaceCheckDetails, preInsertHeaderBlkRequestDto, chgPostMode,
				ndLocalEntityId, ndCustCode);
		returnDto.setPNextTransSeqNo(pNextTransSeqNo == 0 ? null : pNextTransSeqNo);
		returnDto.setSpecRegDa(specRegDate);
		returnDto.setPSampleAnatomyEnteredYn(pSampleAnatomyEnteredYn);
		returnDto.setMirrorNdAction(mirrorNdAction);
		returnDto.setNdOrderSpecYn(ndOrderSpecYn);
		returnDto.setCancelledYn(cancelledYn);
		returnDto.setDonorSpecNo(donorSpecNo);
		returnDto.setSpecimenNo(specimenNo);
		returnDto.setRequestCheckFlag(requestCheckFlag);
		return returnDto;
	}

	void saveClinicalCommentsHistory(SubmitRegistrationRequestDTO registrationRequestDTO) throws DataAccessException {
		List<ClinicalCommentDTO> comments = registrationRequestDTO.getComments();
		if (comments == null) {
			comments = java.util.Collections.emptyList();
		}
		String facilityId = registrationRequestDTO.getOperatingFacilityId();
		Long specimenNo = helperService.convertStringToLong(registrationRequestDTO.getSpecimenNo());
		String patientId = registrationRequestDTO.getPatientId();
		Date now = new Date();

		List<String> clinicalTextCodeList = rlPatientClinicalTextRepository
				.getAllClinicalTextCodeBySpecimenNoAndPatientId(specimenNo, patientId);

		List<ClinicalCommentDTO> updatedComments = comments.stream()
				.filter(clinicalCommentDTO -> !clinicalTextCodeList.contains(clinicalCommentDTO.getClinicalTextCode()))
				.toList();

		int lSerialNo = rlPatientClinicalTextRepository.getMaxLineNo(specimenNo, facilityId, patientId);

		for(ClinicalCommentDTO updatedComment : comments){
			int count = rlPatientClinicalTextRepository.getCountForSpecificTextCode(specimenNo, patientId, updatedComment.getClinicalTextCode());
			String oldClinicalText = rlPatientClinicalTextRepository.getClinicalTextForUpdateForClinical(specimenNo, patientId, updatedComment.getClinicalTextCode());

			if(count > 0 && (updatedComment.getClinicalText() != null ? !updatedComment.getClinicalText().equalsIgnoreCase(oldClinicalText) : oldClinicalText != null)) {
				int rowsUpdated = rlPatientClinicalTextRepository.updateExistingRecords(
						updatedComment.getClinicalText(),
						registrationRequestDTO.getUser(),
						registrationRequestDTO.getWorkStationNo(),
						specimenNo,
						patientId,
						updatedComment.getClinicalTextCode()
				);
				if (rowsUpdated > 0) {
					log.debug("updated" + rowsUpdated);
				} else {
					log.debug("No update performed.");
				}
			}
		}

		if (!updatedComments.isEmpty()) {
			for (ClinicalCommentDTO dto : updatedComments) {
				String clinicalTextCode = dto.getClinicalTextCode();
				String clinicalTextInsert = dto.getClinicalText();

				if (clinicalTextInsert != null && clinicalTextCode != null) {
					RlPatientClinicalText rlPatientClinicalTextDTO = new RlPatientClinicalText();
					lSerialNo = lSerialNo + 1;
					rlPatientClinicalTextDTO.setClinicalText(clinicalTextInsert);
					rlPatientClinicalTextDTO.setClinicalTextCode(clinicalTextCode);
					rlPatientClinicalTextDTO.setAddedFacilityId(facilityId);
					rlPatientClinicalTextDTO.setModifiedFacilityId(facilityId);
					rlPatientClinicalTextDTO.setSpecimenNo(specimenNo);
					rlPatientClinicalTextDTO.setPatientId(patientId);
					rlPatientClinicalTextDTO.setAddedById(registrationRequestDTO.getUser());
					rlPatientClinicalTextDTO.setModifiedById(registrationRequestDTO.getUser());
					rlPatientClinicalTextDTO.setAddedAtWsNo(registrationRequestDTO.getWorkStationNo());
					rlPatientClinicalTextDTO.setSerialNo((long) lSerialNo);
					rlPatientClinicalTextDTO.setOperatingFacilityId(facilityId);
					rlPatientClinicalTextDTO.setAddedDate(now);
					rlPatientClinicalTextDTO.setModifiedDate(now);
					rlPatientClinicalTextDTO.setModifiedAtWsNo(registrationRequestDTO.getWorkStationNo());

					rlPatientClinicalTextRepository.save(rlPatientClinicalTextDTO);
					log.debug("Saved clinical text: {} for code: {}", clinicalTextInsert, clinicalTextCode);
				}
			}
		}


	}

	public PreInsertHeaderBlkResponseDto handleInsertDetailsSample(Map<String, Object> interfaceCheckDetails, PreInsertHeaderBlkRequestDto preInsertHeaderBlkRequestDto,
			String chgPostMode, String ndLocalEntityId, String ndCustCode) {
		String pBlInstalled = null;
		String pBlInterfaced = null;
		String donorSpecNo = null;
        String ndSpecTypeInitial = null;
		String tempSpNo = null;
		String extraCopiesTo = null;
		String customerTypeInd = null;
		String customerCode = null;
		Long encounterId = null;
		String patientClass = null;
		String requestCheck = null;
        String requestCheckFlag = preInsertHeaderBlkRequestDto.getRequestCheckFlag();

		PreInsertHeaderBlkResponseDto returnDto = new PreInsertHeaderBlkResponseDto();
		PreInsertHeaderBlkResponseDto orderStatusInfo = new PreInsertHeaderBlkResponseDto();
		PreInsertHeaderBlkResponseDto billingFlagDto = new PreInsertHeaderBlkResponseDto();

		String facilityId = preInsertHeaderBlkRequestDto.getFacilityId();
		String orderId = preInsertHeaderBlkRequestDto.getOrderId();
		String episodeType = preInsertHeaderBlkRequestDto.getEpisodeType();
		String specTypeCode = preInsertHeaderBlkRequestDto.getSpecTypeCode();
		String languageId = preInsertHeaderBlkRequestDto.getLanguageId();
		String userId = preInsertHeaderBlkRequestDto.getUserId();
		String orderTypeCode = preInsertHeaderBlkRequestDto.getOrderTypeCode();
		String sectionCode = preInsertHeaderBlkRequestDto.getSectionCode();
        String checkRequestFlag = preInsertHeaderBlkRequestDto.getRequestCheckFlag();
		if (interfaceCheckDetails != null) {
			pBlInstalled = (String) interfaceCheckDetails.get("BL_INSTALLED");
			pBlInterfaced = (String) interfaceCheckDetails.get("BL_INTERFACED");
			billingFlagDto = determineBillingFlags(pBlInstalled, pBlInterfaced,
					donorSpecNo, episodeType, chgPostMode, facilityId);
			if (orderId != null) {
				String headerSpecimenTypeCode = specTypeCode;
				ndSpecTypeInitial = (specTypeCode != null) ? specTypeCode : "!!!!";
				String specimenTypeCode = (headerSpecimenTypeCode != null) ? headerSpecimenTypeCode : "!!!!";

				if (!ndSpecTypeInitial.equals(specimenTypeCode)) {
					ndSpecTypeInitial = specimenTypeCode;
				}
			}
			String globalTempSpNo = null;
			tempSpNo = (globalTempSpNo != null) ? globalTempSpNo : "0"; // Default to "0" if null
			tempSpNo = String.valueOf(Integer.parseInt(tempSpNo) + 1);

			String verifyRequest = registrationServiceImpl.getSectionVerifyRequest(facilityId, sectionCode,
						languageId,requestCheckFlag);

				if (YesOrNoValue.YES.getValue().equalsIgnoreCase(verifyRequest)) {
					requestCheck = "V";
				} else if(YesOrNoValue.NO.getValue().equalsIgnoreCase(verifyRequest)) {
					requestCheck = "R";
				}else{
					requestCheck = "V";
				}

			// Get customer info
			PreInsertHeaderBlkResponseDto customerInfo = populateCustomerInfo(pBlInstalled, pBlInterfaced,
					episodeType, ndLocalEntityId, facilityId, chgPostMode, ndCustCode);
			customerTypeInd = customerInfo.getCustomerTypeInd();
			customerCode = customerInfo.getCustomerCode();
			
			RequestHeader requestHeader = rlRequestHeaderRepository.findSpecimenDetails(Long.valueOf(preInsertHeaderBlkRequestDto.getSpecimenNo()),
					facilityId);
			log.info("Before update the RequestHeader table {} ",requestHeader);
			if (requestHeader != null) {
				if (requestHeader.getEncounterId() != null && requestHeader.getSpecColltdDateTime() != null
						&& requestHeader.getPatientClass() != null) {
					// Get order status info
					orderStatusInfo = validateAndUpdateOrderStatus(orderId, orderTypeCode,
							preInsertHeaderBlkRequestDto.getAppVersion(), userId, languageId,
							requestHeader.getSpecColltdDateTime(), preInsertHeaderBlkRequestDto.getWsNo());

					if (EpisodeType.I.getValue().equals(episodeType) || EpisodeType.O.getValue().equals(episodeType)) {
						encounterId = requestHeader.getEncounterId();
						patientClass = requestHeader.getPatientClass();
					} else if (EpisodeType.R.getValue().equals(episodeType)
							|| EpisodeType.H.getValue().equals(episodeType)) {
						encounterId = null;
						patientClass = "XT";
					}
				}
			}
			if (facilityId == null) {
				String errorMessage = ErrorCodes.ERROR_RL3244 + "- "
						+ registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
				throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
			}
			insertSampleDetails(orderId, orderTypeCode, preInsertHeaderBlkRequestDto,
					userId, sectionCode, facilityId, preInsertHeaderBlkRequestDto.getConsultantCode());
			if (extraCopiesTo == null) {
				extraCopiesTo = preInsertServiceImpl.getCopyToPrintYn(episodeType, facilityId);
			}
		}
		
		// Set all values at once
		returnDto.setExtraCapies(extraCopiesTo);
		returnDto.setBillSampleTaskYn(billingFlagDto.getBillSampleTaskYn());
		returnDto.setCustomerCode(customerCode);
		returnDto.setEncounterId(encounterId);
		returnDto.setPatientClass(patientClass);
		returnDto.setCustomerTypeInd(customerTypeInd);
		returnDto.setBillYn(billingFlagDto.getBillYn());
		returnDto.setNdSpecTypeInitial(ndSpecTypeInitial);
		returnDto.setTempSpNo(tempSpNo);
		returnDto.setValidYn(orderStatusInfo.getValidYn());
		returnDto.setStatusCode(orderStatusInfo.getStatusCode());
		returnDto.setOrderStatusType(orderStatusInfo.getOrderStatusType());
		returnDto.setRequestCheck(requestCheck);
		return returnDto;
	}
	
	public void insertSampleDetails(String orderId, String orderTypeCode, PreInsertHeaderBlkRequestDto preInsertHeaderBlkRequestDto,
			String userId, String sectionCode, String facilityId, String consultantCode) {
		String ndUseSampleAnatomyInd = null; // Need to find this value
		if (orderId != null) {
			ndUseSampleAnatomyInd = ndUseSampleAnatomyInd != null ? ndUseSampleAnatomyInd : "!!";
			if (Variables.VAR_DS.equals(ndUseSampleAnatomyInd)) {
				insertSampleDetailsFromOrderHeader(preInsertHeaderBlkRequestDto);
			}
		} else {
			setInsParamsHdr(null, userId);
		}
	}

	public PreInsertHeaderBlkResponseDto determineBillingFlags(String pBlInstalled, String pBlInterfaced,
			String donorSpecNo, String episodeType, String chgPostMode, String facilityId) {
		String billYn = null;
		String billSampleTaskYn = null;
		if (YesOrNoValue.YES.getValue().equals(pBlInstalled) && YesOrNoValue.YES.getValue().equals(pBlInterfaced)
				) {
			if (episodeType.equals(EpisodeType.I.getValue()) || episodeType.equals(EpisodeType.O.getValue())
					|| episodeType.equals("H") || episodeType.equals(EpisodeType.R.getValue())
					|| POST_MODE_BATCH.equals(chgPostMode)) {
				billYn = YesOrNoValue.YES.getValue();
			}
			String ndBlSampleTaskYn = null;
			ndBlSampleTaskYn = rLReportsRepository.findBlSampleTaskYn(facilityId);
			ndBlSampleTaskYn = ndBlSampleTaskYn != null ? YesOrNoValue.YES.getValue() : "N";
			if (YesOrNoValue.YES.getValue().equals(ndBlSampleTaskYn)) {
				billSampleTaskYn = YesOrNoValue.YES.getValue();
			}
		} else {
			billYn = YesOrNoValue.NO.getValue();
			billSampleTaskYn = YesOrNoValue.NO.getValue();
		}
		PreInsertHeaderBlkResponseDto returnDto = new PreInsertHeaderBlkResponseDto();
		returnDto.setBillYn(billYn);
		returnDto.setBillSampleTaskYn(billSampleTaskYn);
		return returnDto;
	}
	
	public PreInsertHeaderBlkResponseDto validateAndUpdateOrderStatus(String orderId, String orderTypeCode, String appVersion,
			String userId, String languageId, LocalDateTime specColltdDateTime, String workStationNumber) {

		String orderStatusType = APPLICATION_VERSION.equals(appVersion) ? "25" : "20";

		Map<String, String> statusCheckResult = registrationServiceImpl.checkOrderStatusCode(orderStatusType);
		String validYn = statusCheckResult != null ? statusCheckResult.get("validYn") : null;
		String statusCode = statusCheckResult != null ? statusCheckResult.get("statusCode") : null;

		if ("Y".equals(validYn)) {
			registrationServiceImpl.updateOrderStatusReq(orderId, orderTypeCode, statusCode, workStationNumber,
					specColltdDateTime, userId);
		} else {
			String errorMessage = ErrorCodes.ERROR_RL3244 + "- "
					+ registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);
			throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND), errorMessage);
		}

		PreInsertHeaderBlkResponseDto responseDto = new PreInsertHeaderBlkResponseDto();
		responseDto.setValidYn(validYn);
		responseDto.setStatusCode(statusCode);
		responseDto.setOrderStatusType(orderStatusType);
		return responseDto;
	}

	
	public PreInsertHeaderBlkResponseDto populateCustomerInfo(String pBlInstalled, String pBlInterfaced,
			String episodeType, String ndLocalEntityId, String facilityId, String chgPostMode, String ndCustCode) {
		PreInsertHeaderBlkResponseDto returnDto = new PreInsertHeaderBlkResponseDto();

		if ("Y".equals(pBlInstalled) && "Y".equals(pBlInterfaced)) {
			if (EpisodeType.R.getValue().equals(episodeType)
					|| (EpisodeType.H.getValue().equals(episodeType) && !ndLocalEntityId.equals(facilityId))) {
				log.debug("Entering into if condition");
			}

			Map<String, Object> linkedPatIdDet = blAmReferralRepository.findChargePostingMode(facilityId);
			String linkedPatId = linkedPatIdDet != null ? (String) linkedPatIdDet.get("linkedpatId") : null;

			if (EPISODE_TYPE_REVIEW.equals(episodeType) && POST_MODE_BATCH.equals(String.valueOf(chgPostMode))) {
				returnDto.setCustomerTypeInd("P");
				returnDto.setCustomerCode(linkedPatId);
			} else if (EPISODE_TYPE_REVIEW.equals(episodeType) && POST_MODE_AUTO.equals(String.valueOf(chgPostMode))) {
				returnDto.setCustomerTypeInd("C");
				returnDto.setCustomerCode(ndCustCode);
			}
		}
		return returnDto;
	}
	
	// Procedure name : CHECK_QUESTIONNAIRE_EXIST
	public int checkQuestionnaireExist(String specimenNo, String facilityId) {
	    return rlSampleDetailsRepository.checkQuestionnaireExist(specimenNo, facilityId);
	}

	/**
	 * Inserts sample details based on the order header information.
	 *
	 * @param requestDto the {@link PreInsertHeaderBlkRequestDto} containing
	 *                   order header data required to generate and insert
	 *                   corresponding sample details.
	 *
	 * This method extracts relevant information from the order header and
	 * processes it to create and store associated sample details, which may
	 * be required for further processing or workflow execution.
	 */
	public void insertSampleDetailsFromOrderHeader(PreInsertHeaderBlkRequestDto requestDto) {

		String orderId = requestDto.getOrderId();
		String orderTypeCode = requestDto.getOrderTypeCode();
		Long specimenNo = Long.valueOf(requestDto.getSpecimenNo());
		String facilityId = requestDto.getFacilityId();
		String wsNo = requestDto.getWsNo();
		String userId = requestDto.getUserId();
		String sectionCode = requestDto.getSectionCode();
		String urgencyIndicator = requestDto.getUrgencyIndicator();
		String consultantCode = requestDto.getConsultantCode();
		String assignTo = requestDto.getAssignTo();
		log.debug(
				"Starting insertSampleDetailsFromOrderHeader for orderId: {}, orderTypeCode: {}, specimenNo: {}, facilityId: {}",
				orderId, orderTypeCode, specimenNo, facilityId);
		try {
			String orderStatus1 = APPLICATION_VERSION.equals(requestDto.getAppVersion()) ? "93" : "96";
			String orderStatus2 = "96";
			String orderStatus3 = "99";

			String vStat = "";
			String flexForTest = "";
			String anatomyCode = null;
			String fixativeCode = null;
			int seqNo = 0;
			String sampleId = null;
			String anatomySiteYn = YesOrNoValue.NO.getValue();
			String fixativeYn = YesOrNoValue.NO.getValue();
			String noOfBlocksYn = YesOrNoValue.NO.getValue();
			String tissueYn = YesOrNoValue.NO.getValue();
			String flexLineSampleIdYn = YesOrNoValue.NO.getValue();
			String flexLineBlocksYn = YesOrNoValue.NO.getValue();
			Integer orderLineSeqNum = null;
			Integer orderLineNum = null;
			String sampleIdYn = YesOrNoValue.NO.getValue();
			int sampleAlreadyAssigned = 0;
			String noOfBlocksStr = null;
			Long noOfBlocks = null;
			String anatomySampleId = null;
			String pFlexForOrderType = null;

			log.debug("Fetching order line field values for orderId: {}", orderId);
			List<FindSampleAssignedDTO> orderLineFieldValues = orderLineFieldValuesRepository
					.findOrderLineFieldsByOrderId(orderId);

			log.debug("Fetching all order line field values for orderId: {} and orderLineNum: {}", orderId,
					orderLineNum);
			List<FindSampleAssignedDTO> allOrderLineFieldValues = orderLineFieldValuesRepository
					.findAllOrderLineFieldsByOrderId(orderId, orderLineNum);

			String tissueDesc = null;
			log.debug("Checking sample ID flex for orderTypeCode: {} and orderId: {}", orderTypeCode, orderId);
			flexLineSampleIdYn = postFormsCommitService.checkSampleIdFlexForTest(orderTypeCode, orderId);

			log.debug("Finding if samples are already assigned");
			sampleAlreadyAssigned = postFormsCommitService.findSampleAssigned(orderLineFieldValues);
			log.debug("Opening catalog type for orderId: {} with status codes: {}, {}, {}", orderId, orderStatus1,
					orderStatus2, orderStatus3);
			List<Object[]> orderDetails = preInsertHeaderService.openCatalogType(orderId, orderStatus1, orderStatus2,
					orderStatus3, flexLineSampleIdYn);
			flexLineBlocksYn = checkBlocksFlexForTest(orderTypeCode, orderId);
			for (Object[] orderDetail : orderDetails) {
				String orderId2 = orderDetail[0] != null ? (String) orderDetail[0] : null;
				String testCode = orderDetail[4] != null ? (String) orderDetail[4] : null;
				anatomySiteYn = YesOrNoValue.NO.getValue();
				fixativeYn = YesOrNoValue.NO.getValue();
				noOfBlocksYn = YesOrNoValue.NO.getValue();

				// Check flex for test
				vStat = preinsertService.checkFlexForTest(orderTypeCode, testCode, "SA");
				flexForTest = "Y".equals(vStat) ? "EX" : "NE";

				if ("EX".equals(flexForTest)) {
					log.debug("Processing flex fields for testCode: {}", testCode);
					for (FindSampleAssignedDTO fieldValue : allOrderLineFieldValues) {
						String mnemonic = fieldValue.getOrderLineFieldMnemonic();
						String orderLineFieldValue = fieldValue.getOrderLineFieldValue();

						Map<String, Object> result =  processOrderLineMnemonic(mnemonic, orderLineFieldValue,
								fieldValue, flexLineBlocksYn);
						if(result != null) {
						anatomyCode = (String) result.get("anatomyCode");
						fixativeYn = (String) result.get("fixativeYn");
						noOfBlocks = (Long) result.get("noOfBlocks");
						orderLineSeqNum = (Integer) result.get("orderLineSeqNum");
						}
						SampleAssignmentDto sampleAssignmentDto = new SampleAssignmentDto(orderId, orderLineNum,
								orderLineSeqNum, testCode, sampleId, anatomySampleId, sampleAlreadyAssigned,
								anatomyCode, tissueDesc, fixativeCode, noOfBlocks, specimenNo, facilityId, sectionCode,
								urgencyIndicator, consultantCode, assignTo, wsNo, userId, seqNo);
						processSampleAssignment(sampleAssignmentDto);
						helperMethodforInsertSampleDetails(flexLineSampleIdYn, anatomySiteYn, fixativeYn,
								tissueYn, noOfBlocksYn, sampleAssignmentDto);
					}
				}
			}
			log.debug("Completed insertSampleDetailsFromOrderHeader for orderId: {}", orderId);
		} catch (Exception e) {
			log.error("Error in insertSampleDetailsFromOrderHeader for orderId: {}", orderId, e);
			throw new RuntimeException("Failed to insert sample details from order header", e);
		}
	}
	
	public Map<String, Object> processOrderLineMnemonic(String mnemonic, String orderLineFieldValue,
			FindSampleAssignedDTO fieldValue, String flexLineBlocksYn) {
		Map<String, Object> resultMap = new HashMap<>();

		String anatomyCode = null;
		String fixativeCode = null;
		String tissueDesc = null;
		String anatomySampleId = null;
		String sampleIdYn = YesOrNoValue.NO.getValue();
		String flexLineSampleIdYn = YesOrNoValue.NO.getValue();
		String tissueYn = YesOrNoValue.NO.getValue();
		String fixativeYn = YesOrNoValue.NO.getValue();
		String anatomySiteYn = YesOrNoValue.NO.getValue();
		String noOfBlocksYn = YesOrNoValue.NO.getValue();
		String noOfBlocksStr = null;
		Long noOfBlocks = null;
		Integer orderLineNum = null;
		Integer orderLineSeqNum = null;

		switch (mnemonic) {
		case "ANATOMY_SITE":
			if (orderLineFieldValue != null) {
				anatomySiteYn = YesOrNoValue.YES.getValue();
				anatomyCode = orderLineFieldValue;
			}
			break;

		case "FIXATIVE":
			if (orderLineFieldValue != null) {
				fixativeCode = orderLineFieldValue;
				fixativeYn = YesOrNoValue.YES.getValue();
			}
			break;

		case "TISSUE_DESC":
			if (orderLineFieldValue != null) {
				tissueDesc = orderLineFieldValue;
			}
			tissueYn = YesOrNoValue.YES.getValue();
			if (YesOrNoValue.YES.getValue().equals(flexLineBlocksYn)) {
			} else {
				noOfBlocksYn = YesOrNoValue.YES.getValue();
				noOfBlocksStr = "";
			}
			break;

		case "ANATOMY_SAMPLE_ID":
			flexLineSampleIdYn = YesOrNoValue.YES.getValue();
			sampleIdYn = YesOrNoValue.YES.getValue();
			anatomySampleId = orderLineFieldValue;
			orderLineNum = fieldValue.getOrderLineNum();
			orderLineSeqNum = fieldValue.getOrderLineSeqNum();
			break;

		case "NO_OF_BLOCKS":
			try {
				noOfBlocks = Long.parseLong(orderLineFieldValue);
			} catch (NumberFormatException e) {
				log.debug("Invalid number format for NO_OF_BLOCKS: {}", orderLineFieldValue);
				noOfBlocksStr = "";
			}
			noOfBlocksYn = YesOrNoValue.YES.getValue();
			break;
		}

		resultMap.put("anatomyCode", anatomyCode);
		resultMap.put("fixativeCode", fixativeCode);
		resultMap.put("tissueDesc", tissueDesc);
		resultMap.put("anatomySampleId", anatomySampleId);
		resultMap.put("sampleIdYn", sampleIdYn);
		resultMap.put("flexLineSampleIdYn", flexLineSampleIdYn);
		resultMap.put("tissueYn", tissueYn);
		resultMap.put("fixativeYn", fixativeYn);
		resultMap.put("anatomySiteYn", anatomySiteYn);
		resultMap.put("noOfBlocksYn", noOfBlocksYn);
		resultMap.put("noOfBlocksStr", noOfBlocksStr);
		resultMap.put("noOfBlocks", noOfBlocks);
		resultMap.put("orderLineNum", orderLineNum);
		resultMap.put("orderLineSeqNum", orderLineSeqNum);
		return resultMap;
	}

	
	public void helperMethodforInsertSampleDetails(String flexLineSampleIdYn, String anatomySiteYn, String fixativeYn,
			String tissueYn, String noOfBlocksYn, SampleAssignmentDto dto) {

		String orderId = dto.getOrderId();
		Integer orderLineNum = dto.getOrderLineNum();
		Integer orderLineSeqNum = dto.getOrderLineSeqNum();
		String testCode = dto.getTestCode();
		String sampleId = dto.getSampleId();
		String anatomySampleId = dto.getAnatomySampleId();
		int sampleAlreadyAssigned = dto.getSampleAlreadyAssigned();
		String anatomyCode = dto.getAnatomyCode();
		String tissueDesc = dto.getTissueDesc();
		String fixativeCode = dto.getFixativeCode();
		Long noOfBlocks = dto.getNoOfBlocks();
		Long specimenNo = dto.getSpecimenNo();
		String facilityId = dto.getFacilityId();
		String sectionCode = dto.getSectionCode();
		String urgencyIndicator = dto.getUrgencyIndicator();
		String consultantCode = dto.getConsultantCode();
		String assignTo = dto.getAssignTo();
		String wsNo = dto.getWsNo();
		String userId = dto.getUserId();
		int seqNo = dto.getSeqNo();

		if (YesOrNoValue.NO.getValue().equals(flexLineSampleIdYn) && YesOrNoValue.YES.getValue().equals(tissueYn)
				&& YesOrNoValue.YES.getValue().equals(anatomySiteYn) && YesOrNoValue.YES.getValue().equals(fixativeYn)
				&& YesOrNoValue.YES.getValue().equals(noOfBlocksYn)) {

			log.debug("Processing fields without sample ID flex for orderId: {}", orderId);

			anatomySiteYn = YesOrNoValue.NO.getValue();
			fixativeYn = YesOrNoValue.NO.getValue();
			tissueYn = YesOrNoValue.NO.getValue();
			noOfBlocksYn = YesOrNoValue.NO.getValue();

			// Procedure: GET_SAMPLE_SEQ_NO
			seqNo = registrationServiceImpl.getSampleSeqNo(specimenNo, facilityId);

			Map<String, Object> alphaSequenceResult = generateAlphaNumericSeries(seqNo);
			sampleId = alphaSequenceResult.get("vAlphaSeq") != null ? (String) alphaSequenceResult.get("vAlphaSeq")
					: null;
			SampleAssignmentDto sampleAssignmentDto = new SampleAssignmentDto(orderId, orderLineNum, orderLineSeqNum,
					testCode, sampleId, anatomySampleId, sampleAlreadyAssigned, anatomyCode, tissueDesc, fixativeCode,
					noOfBlocks, specimenNo, facilityId, sectionCode, urgencyIndicator, consultantCode, assignTo, wsNo,
					userId, seqNo);
			insertSampleDetails(sampleAssignmentDto);
			log.debug("Anatomy site :{}, fixativeYn :{}, tissueYn :{}, noOfBlocksYn :{}",anatomySiteYn,fixativeYn,tissueYn,noOfBlocksYn);
		}
	}

	public void processSampleAssignment(SampleAssignmentDto dto) {
		String orderId = dto.getOrderId();
		Integer orderLineNum = dto.getOrderLineNum();
		Integer orderLineSeqNum = dto.getOrderLineSeqNum();
		String testCode = dto.getTestCode();
		String sampleId = dto.getSampleId();
		String anatomySampleId = dto.getAnatomySampleId();
		int sampleAlreadyAssigned = dto.getSampleAlreadyAssigned();
		String anatomyCode = dto.getAnatomyCode();
		String tissueDesc = dto.getTissueDesc();
		String fixativeCode = dto.getFixativeCode();
		Long noOfBlocks = dto.getNoOfBlocks();
		Long specimenNo = dto.getSpecimenNo();
		String facilityId = dto.getFacilityId();
		String sectionCode = dto.getSectionCode();
		String urgencyIndicator = dto.getUrgencyIndicator();
		String consultantCode = dto.getConsultantCode();
		String assignTo = dto.getAssignTo();
		String wsNo = dto.getWsNo();
		String userId = dto.getUserId();
		int seqNo = dto.getSeqNo(); 

		log.debug("Processing complete set of fields for orderId: {}, orderLineNum: {}", dto.getOrderId(),
				dto.getOrderLineNum());

		if (dto.getAnatomySampleId() == null) {
			log.debug("Generating alpha numeric series for sample {}", dto.getSampleAlreadyAssigned());
			Map<String, Object> alphaSequenceResult = generateAlphaNumericSeries(dto.getSampleAlreadyAssigned());

			sampleId = alphaSequenceResult.get("vAlphaSeq") != null
					? (String) alphaSequenceResult.get("vAlphaSeq")
					: null;

			orderLineFieldValuesRepository.updateOrderLineFieldValue(dto.getOrderId(), dto.getOrderLineNum(),
					dto.getOrderLineSeqNum(), sampleId);
			SampleAssignmentDto sampleAssignmentDto = new SampleAssignmentDto(orderId, orderLineNum, orderLineSeqNum, testCode,
				    sampleId, anatomySampleId, sampleAlreadyAssigned, anatomyCode, tissueDesc, fixativeCode,
				    noOfBlocks, specimenNo, facilityId, sectionCode, urgencyIndicator, consultantCode,
				    assignTo, wsNo, userId, seqNo);
			insertSampleDetails(sampleAssignmentDto);

		} else {
			log.debug("Generating numeric series for anatomySampleId: {}", dto.getAnatomySampleId());
			SampleAssignmentDto sampleAssignmentDto = new SampleAssignmentDto(orderId, orderLineNum, orderLineSeqNum, testCode,
				    sampleId, anatomySampleId, sampleAlreadyAssigned, anatomyCode, tissueDesc, fixativeCode,
				    noOfBlocks, specimenNo, facilityId, sectionCode, urgencyIndicator, consultantCode,
				    assignTo, wsNo, userId, seqNo);
			insertSampleDetails(sampleAssignmentDto);
		}
	}

	/**
	 * Checks if blocks flex exists for a given test.
	 * Migrated from Forms procedure: Check_Blocks_Flex_For_Test
	 *
	 * @param orderTypeCode The order type code to check
	 * @param orderId The order ID to check against
	 * @return "Y" if blocks flex exists, "N" otherwise
	 */
	public String checkBlocksFlexForTest(String orderTypeCode, String orderId) {
		log.debug("Checking blocks flex for orderTypeCode: {} and orderId: {}", orderTypeCode, orderId);

		// Sanity checks for input parameters
		if (orderTypeCode == null || orderTypeCode.trim().isEmpty()) {
			log.warn("Sanity check failed: orderTypeCode is null or empty");
			return "N";
		}

		if (orderId == null || orderId.trim().isEmpty()) {
			log.warn("Sanity check failed: orderId is null or empty");
			return "N";
		}

		try {
			Integer count = orOrderCatalogRepository.countBlocksFlexForTest(orderTypeCode, orderId);
			return count != null && count >= 1 ? "Y" : "N";
		} catch (Exception e) {
			log.error("Error checking blocks flex for test: {}", e.getMessage());
			return "N"; // Match Forms OTHERS exception handling
		}
	}

	public void callBuildOrQuestText(OrderRequestDto orderRequestDto) throws IOException, InterruptedException {
	    String url = apiEndpoints.getOrder() + "api/order/buildOrQuestText";
	    String requestBody = objectMapper.writeValueAsString(orderRequestDto);
	    HttpResponse<String> response = apiService.makeApiCallForPost(url, requestBody);
	    if (response.statusCode() != HttpStatus.OK.value()) {
	        Map<String, Object> errorMap = objectMapper.readValue(response.body(), new TypeReference<>() {});
	        String errorMessage = errorMap.get("message").toString();
	        throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), errorMessage);
	    }
	    log.info("Successfully called buildOrQuestText API for specimenNo={}, responseCode={}", orderRequestDto.getSpecimenNo(), response.statusCode());
	}

}
