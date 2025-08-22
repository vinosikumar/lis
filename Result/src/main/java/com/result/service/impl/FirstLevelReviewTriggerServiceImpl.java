package com.result.service.impl;

import com.emlis.common.dto.OrderDetailsDTO;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.RlParamForFacility;
import com.result.repository.*;
import com.result.service.*;
import com.result.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
@Slf4j
@RequiredArgsConstructor
public class FirstLevelReviewTriggerServiceImpl implements FirstLevelReviewTriggerService {

    private final RlSpecimenAnatomyDtlsRepository rlSpecimenAnatomyDtlsRepository;
    private final OperationalModulesRepository operationalModulesRepository;
    private final RlParamForFacilityRepository rlParamForFacilityRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final SyUserLangVwRepository syUserLangVwRepository;
    @Autowired
    @Lazy
    public ResultEntryService resultEntryService;
    private final ResultEntrySpecimenScan resultEntrySpecimenScan;
    private final SpecimenScanService specimenScanService;
    private final SpecUnitScreenLogonValService specUnitScreenLogonValService;
    @Autowired
    @Lazy
    public LevelOneReviewService levelOneReviewService;
    private final ResultReleaseService resultReleaseService;
    private final HelperService helperService;
    private final ValidationAndReflexTests validationAndReflexTests;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final ResultEntryRepository resultEntryRepository;
    private final ApiEndpoints apiEndpoints;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final RlParamRepository rlParamRepository;
    private final SmFunctionControlRepository smFunctionControlRepository;
	private final SmMessageViewRepository smMessageViewRepository;

    static final String ERR_CODE="ERR_CODE";
    static final String ERR_TEXT="ERR_TEXT";

    public void preQuery(FlPreQueryDto flPreQueryDto,Map<String,Object> result, String requestFlag) throws IOException, InterruptedException {
        Long specimen =  flPreQueryDto.getSpecimenNo();
        String workGroupCode  = flPreQueryDto.getWorkGroupCode();
		String specimenNo = helperService.safeCastObjectToString(specimen);
        String facilityId = flPreQueryDto.getFacilityId();
        String userId = flPreQueryDto.getUserId();
        String languageId = flPreQueryDto.getLanguageId();
        specimenScanService.checkConfidentialAccess(specimen,facilityId,userId,languageId);
        if(StringUtils.hasText(workGroupCode)) {
            getWorkGroupDesc(facilityId,flPreQueryDto.getSectionCode(),workGroupCode,userId,languageId);
        }
        if(flPreQueryDto.getSpecimenOrUnitNo() != null && flPreQueryDto.getSpecimenNo() == null) {
            setValuesBasedOnOperationModules(flPreQueryDto,result);
        }
        String locAccessType = (String) result.get("locAccessType");
        if(locAccessType != null && List.of("SA","SS").contains(locAccessType)) {
            if(flPreQueryDto.getSiteCode() == null) {
                throwBusinessException(ErrorCodes.ERROR_009150,languageId);
            }
        }
        if(StringUtils.hasText(workGroupCode)) {
            getWorkGroupDesc(facilityId,flPreQueryDto.getSectionCode(),workGroupCode,userId,languageId);
        }

        result.put("operatingFacilityId", flPreQueryDto.getFacilityId());
        SpecimenDetailDTO specimenDetailDTO = specimenScanService.flGetSpecimenNo(specimen,facilityId,userId,flPreQueryDto.getSectionCode(),locAccessType,languageId);
        if (specimenDetailDTO != null) {
            result.put("specimenNo", specimen);
            result.put("facilityId", facilityId);
            result.put("userId", userId);
            result.put("sectionCode", flPreQueryDto.getSectionCode());
            result.put("performSiteCode", locAccessType);
            result.put("languageId", languageId);
            result.put("patientId", specimenDetailDTO.getPatientId());
            result.put("orderId", specimenDetailDTO.getOrderId());
            result.put("episodeType", specimenDetailDTO.getEpisodeType());
        }
        int count  = levelOneReviewService.countPendingSpecimen(workGroupCode, flPreQueryDto.getAssignTo(),
                    specimen,facilityId,flPreQueryDto.getSectionCode(),
                    flPreQueryDto.getPatientId(),flPreQueryDto.getCategoryCode(),
                    flPreQueryDto.getCategoryYear(),flPreQueryDto.getCategoryNumber());
		String statusLock = specimenScanService.checkSpecimenLock(facilityId, specimenNo);
		String wsNo = flPreQueryDto.getWorkStationNo();
		SpecimenLockStatusDTO lockCheckNew = resultEntrySpecimenScan.checkSpecimenLock(facilityId, specimenNo);
		if (Variables.L.equals(lockCheckNew.getStatus())) {
			if (requestFlag == null) {
				String errorMessage = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7791, languageId);
				String finalMessage = errorMessage.replace("%1", specimenNo).replace("%2", lockCheckNew.getUserId())
						.replace("%3", wsNo);
				throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
						ErrorCodes.ERROR_RL7791 + "- " + finalMessage);
			}
		} else if (Variables.N.equals(lockCheckNew.getStatus())
				&& Variables.L.equals(statusLock == null ? "N" : statusLock)) {
			throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL7137 + "- "
					+ smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7137, languageId));
		}
        result.put("ndSpecimenCount", count);
    }


    void setValuesBasedOnOperationModules(FlPreQueryDto flPreQueryDto, Map<String, Object> result) throws IOException, InterruptedException {
        String lFag;
        String operationModules = resultEntryService.getOperationalModules(flPreQueryDto.getFacilityId());
        if(operationModules == null) {
            return;
        }
        boolean isBdOperationModule = operationModules.contains("BD");
        boolean isBtOperationModule = operationModules.contains("Bt");

        if(isBdOperationModule || isBtOperationModule) {
            try {
                Long specUnitNo = Long.parseLong(flPreQueryDto.getSpecimenOrUnitNo());
                Map<String, Object> specimenResult = resultEntrySpecimenScan.checkValidSpecimen(specUnitNo, flPreQueryDto.getFacilityId());
                result.putAll(specimenResult);
                String status = (String) specimenResult.get("status");
                if (Variables.Y.equals(status)) {
                    lFag = Variables.VAR_B;
                } else {
                    lFag = Variables.U;
                }
            } catch (Exception e) {
                log.error("Error while checkValidSpecimen : {}", e.getMessage());
                lFag = Variables.U;
            }
        } else  {
            lFag = Variables.S;
        }
        if(Variables.U.equals(lFag)) {
            flPreQueryDto.setSKeyOperation("8");
            specUnitScreenLogonValService.specimenUnitLogonValidation(flPreQueryDto,result);
        }
    }

    public SpecimenDetailsDTO postQuery(FlPreQueryDto flPreQueryDto,Map<String,Object> result) throws IOException, InterruptedException {

        Long specimenNo  = flPreQueryDto.getSpecimenNo();
        String facilityId = flPreQueryDto.getFacilityId();
        String languageId = flPreQueryDto.getLanguageId();
        String userId = flPreQueryDto.getUserId();

        String vStat = checkSpecimenLock(specimenNo,facilityId);

        //Calling procedure SPECIMEN_LOCK_CHECK_NEW
        SpecimenLockStatusDTO specimenLockStatusDTO = resultEntrySpecimenScan.checkSpecimenLock(flPreQueryDto.getFacilityId(),flPreQueryDto.getSpecimenNo().toString());
        Boolean orderCompleted = Boolean.FALSE;
        String vStat1 = specimenLockStatusDTO.getStatus();
        String[] buttons = new String[] { Variables.OK };
        String errorCode = "";
        String errorMessage = "";
            if(Variables.L.equals(vStat1)) {
            errorMessage = formatMessage(getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7791,languageId),specimenNo.toString(),specimenLockStatusDTO.getUserId(),specimenLockStatusDTO.getWsNo());
            errorCode = ErrorCodes.ERROR_RL7791;
            throw new BusinessException(errorCode,errorCode + "- " +errorMessage);
        }
        else if(Variables.L.equals(vStat) && Variables.N.equals(vStat1)) {
            errorMessage = formatMessage(getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7775,languageId),specimenNo.toString());
            errorCode = ErrorCodes.ERROR_RL7775;
            throw new BusinessException(errorCode,errorCode + "- " +errorMessage);
        }
        String siteCode = flPreQueryDto.getSiteCode();
        SpecimenDetailDTO specimenDetailDTO = specimenScanService.flGetSpecimenNo(specimenNo,facilityId,userId,flPreQueryDto.getSectionCode(),siteCode,languageId);
        String patientId=specimenDetailDTO.getPatientId();
        flPreQueryDto.setPatientId(patientId);
        result.put("episodeType",specimenDetailDTO.getEpisodeType());

        String wsNo = flPreQueryDto.getWorkStationNo();
        resultReleaseService.processSpecimenLockDetails(facilityId,specimenNo.toString(),specimenDetailDTO.getPatientId(),
                flPreQueryDto.getSectionCode(),Variables.FIRST_LEVEL_REVIEW,
                userId,
                wsNo,wsNo,facilityId,wsNo,facilityId,Variables.P);

        int infectionCounter = 0;
        int ndBloodCounter = 0;
        String recordCommittedYN = Variables.Y;
        String modifyAbnormalResultYN = Variables.N;
        enableBBComments(result,patientId);
        if(StringUtils.hasText(siteCode)) {
           Map<String,Object> siteDescMap = specimenScanService.getSiteDescription(facilityId,languageId,flPreQueryDto.getSectionCode(),siteCode,userId);
           String siteDescStat = (String) siteDescMap.get("vStat");
           if(Variables.Z.equals(siteDescStat)) {
               throwBusinessException(ErrorCodes.ERROR_RL6033,languageId);
           }
        }
        long vCount = 0L;

       String reportingFacilityId = specimenDetailDTO.getReportingFacilityId();
       String operatingFacilityId = specimenDetailDTO.getOperatingFacilityId();

        if("RLPATHLB".equals(flPreQueryDto.getCallingFrom())) {
            vCount = rlRequestHeaderRepository.countByConditionsWithReportingFacilityId(specimenDetailDTO.getOperatingFacilityId(),specimenNo,userId,specimenDetailDTO.getReportingFacilityId());
        }
        else {
            if(specimenDetailDTO.getReportingFacilityId() == null)
                vCount = rlRequestHeaderRepository.countSpecimenNoByOperatingFacilityId(specimenDetailDTO.getOperatingFacilityId(),specimenNo);
            else
                vCount = rlRequestHeaderRepository.countBySpecimenWithDefaults(operatingFacilityId,specimenNo,userId,facilityId);
        }
        if(vCount == 0L) {
            throwBusinessException(ErrorCodes.ERROR_RL7809, languageId);
        }
        //Need to get clarify regarding :MIRROR.ND_ASSIGN_TO
        String pAssignTo = resultEntryRepository.getParamAssignTo();
        pAssignTo = pAssignTo != null ? pAssignTo :"N";
        if(Variables.Y.equals(pAssignTo)) {
        }

        if(StringUtils.hasText(specimenDetailDTO.getSpecimenTypeCode())) {
            Map<String,Object> specimenTypeDescMap = getSpecimenTypeDesc(specimenDetailDTO.getSpecimenTypeCode(),languageId);
            specimenDetailDTO.setSpecimenTypeDesc((String) specimenTypeDescMap.getOrDefault("specimenDesc",null));
        }
        if(List.of(Variables.O,Variables.I,Variables.H).contains(specimenDetailDTO.getEpisodeType())) {

        }
        getInterfaceFlags(facilityId,result);
        if(Variables.Y.equals(helperService.safeCastObjectToString(result.get("orYN")))  && specimenDetailDTO.getOrderId() != null) {
            OrderDetailsDTO  orderDetailsDTO = specimenScanService.getOrderDetails(specimenDetailDTO);
            String[] orderStatusType = specimenScanService.checkOrderStatusType(orderDetailsDTO.getOrderStatus());
            if(orderStatusType[1].equals(Variables.N)) {
                throwBusinessException(ErrorCodes.ERROR_RL3244, languageId);
            }
           String vType =  specimenScanService.getOrderCodesHdr(orderStatusType[0]);
            if(Variables.X.equals(vType)) {
                errorCode = ErrorCodes.ERROR_RL7161;
                errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7161,languageId);
                result.put("orderCancelledAlert", Boolean.TRUE);
            }
            else if(Variables.C.equals(vType)) {
                orderCompleted = Boolean.TRUE;
            }
        }
        String ndIntervalTestYn = resultEntryService.checkIntervalSpecimen(specimenNo.toString(),facilityId);
        setSpecimenAttribute(result,specimenDetailDTO.getUrgentIndicator());
        String sampleStat = specimenScanService.checkSampleExist(specimenNo,facilityId);
        result.put("enableSampleDetails", !Variables.N.equals(sampleStat));

        //Not in Scope now
//        String anatomyStat = checkAnatomyExist(specimenNo,facilityId);
//        if(Variables.N.equals(anatomyStat)) {
//            result.put("enableAnatomyDetails", Boolean.FALSE);
//        } else {
//            result.put("enableAnatomyDetails", Boolean.TRUE);
//            result.put("visibleAnatomyDetails", Boolean.TRUE);
//            result.put("navigableAnatomyDetails", Boolean.TRUE);
//        }

        String billYn = getBillYn(specimenNo, facilityId);
        BillingInterfaceCheckDto billingInterfaceCheckDto = blInterfaceCheckInstall(facilityId);
        blInterfaceErrorHandler2(billingInterfaceCheckDto,null,languageId);
        if(Variables.R.equals(specimenDetailDTO.getEpisodeType()))  {
            if(Variables.Y.equals(billingInterfaceCheckDto.getBlInstalled()) && Variables.Y.equals(billYn)){
                 Map<String,String> blRefferalDtls = specimenScanService.getBlRefferalDtls(specimenDetailDTO.getSourceCode());
                 if("10".equals(blRefferalDtls.get(ERR_CODE)) && blRefferalDtls.get(ERR_TEXT) != null){
                      throwBusinessException(blRefferalDtls.get(ERR_TEXT), languageId);
                 }
            }
        }
       String clinicalStatus =  resultEntrySpecimenScan.checkClinicalCommExist(specimenNo,facilityId,specimenDetailDTO.getReqCommCode1(),specimenDetailDTO.getReqCommCode2(),specimenDetailDTO.getReqCommCode3());
       result.put("enableClinicalComments", !Variables.N.equals(clinicalStatus));
       String patientMarkerStatus=resultEntrySpecimenScan.checkPatientMarkersExist(patientId);
       result.put("enablePatientMarkers",!Variables.N.equals(patientMarkerStatus));
       result.put("enableDisableButtons" ,specimenScanService.enableDisableButtons(Variables.E));
        if(Variables.Y.equals(specimenDetailDTO.getDonorSpecimenYn()) && !StringUtils.hasText(flPreQueryDto.getSpecimenOrUnitNo())){
            String bdOperationalYN = (String) result.get("bdOperationalYN");
            String btOperationalYN = (String) result.get("btOperationalYN");
            String[] unitNoStatus;
            if(Variables.Y.equals(bdOperationalYN)) {
                unitNoStatus = specUnitScreenLogonValService.getSpecimenNoForUnit(specimenNo.toString(),facilityId);
                result.put("unitNo", unitNoStatus[0]);
            } else if(Variables.Y.equals(btOperationalYN)) {
                unitNoStatus = specUnitScreenLogonValService.getSpecimenNoForUnitBt(specimenNo.toString(), facilityId);
                result.put("unitNo", unitNoStatus[0]);
            }
        }
        String pHaadColor = smFunctionControlRepository.getpHaadColourYn();
        if(Variables.Y.equals(pHaadColor)) {

        }
        levelOneReviewService.getCheckSetupForViewImgBut(specimenDetailDTO.getSectionCode(),specimenNo.toString(),facilityId);
        SectionControlDTO sectionControlDTO = specimenScanService.getAutoGrossSample(specimenDetailDTO.getSectionCode(),facilityId);
        if(Variables.Y.equals(sectionControlDTO.getIncludeSampleCategory())) {
            result.put("histoUserMaekerDv", "*");
        }
        Map<String, Object> getOrderDetailsMap = getOrderDetails(specimenNo.toString(),facilityId,specimenDetailDTO.getOrderId(),flPreQueryDto.getAppVersion(),languageId,specimenDetailDTO.getOrderTypeCode());
        int lCount = resultReleaseService.getRlModifyIndicator(specimenNo.toString(),facilityId);
        boolean specModifyIndicator = lCount > 0;
        String status = helperService.safeCastObjectToString(result.get("status"));
        status = status == null ? Variables.O : status;

        Map<String, Object> printDraftFlag = syUserLangVwRepository.findResultAndPrintDraft(facilityId, userId,
                specimenDetailDTO.getSectionCode());
        String printDraftCopyFlag =
                printDraftFlag != null && printDraftFlag.get("PRINT_DRAFT_REPORT_YN") != null
                        ? String.valueOf(printDraftFlag.get("PRINT_DRAFT_REPORT_YN"))
                        : "N";

        SpecimenDetailsDTO specimenDetailsDTO =  SpecimenDetailsDTO.builder()
                .episodeType(specimenDetailDTO.getEpisodeType())
                .specModifyIndicator(specModifyIndicator ? "true": "false")
                .assignTo(specimenDetailDTO.getAssignTo())
                .categoryNumber(specimenDetailDTO.getCategoryNumber())
                .categoryYear(specimenDetailDTO.getCategoryYear())
                .categoryCode(specimenDetailDTO.getCategoryCode())
                .performSite((String) getOrderDetailsMap.get("performSiteCode"))
                .performSiteDesc((String) getOrderDetailsMap.get("performSiteDesc"))
                .priority(specimenDetailDTO.getUrgentIndicator())
                .specimenNo(specimenNo.toString())
                .priorityYn(!specModifyIndicator  && !List.of(Variables.R,Variables.P).contains(status) ? Variables.Y : Variables.N)
                .specimenRegistered(DateUtils.convertDateToLocalDateTime(specimenDetailDTO.getSpecRegdDateTime()))
                .specimenType(specimenDetailDTO.getSpecimenTypeCode())
                .specimenTypeDesc(specimenDetailDTO.getSpecimenTypeDesc())
                .totDays(DateUtils.getDayInYear(specimenDetailDTO.getSpecRegdDateTime()).toString())
                .unitNumber((String) result.get("unitNo"))
                .enablePatientMarkers(helperService.safeCastObjectToString(result.get("enablePatientMarkers")))
                .enableClinicalComments(helperService.safeCastObjectToString(result.get("enableClinicalComments")))
                .histologicalMarkerCode(specimenDetailDTO.getHistologicalMarkerCode())
                .histologicalMarkerDesc(specimenDetailDTO.getHistologicalMarkerDesc())
                .orderCompletedAlert(orderCompleted)
                .printDraftFlag(printDraftCopyFlag).build();

        result.put("specimenDetailsDTO", specimenDetailsDTO);
        return specimenDetailsDTO;
    }

    String getBillYn(Long specimenNo, String facilityId) {
        try{
            return rlRequestHeaderRepository.getBillYnStatus(specimenNo,facilityId);
        } catch (Exception e) {
            log.error("Exception occurred wile fetching billYn status so set default to null , specimenNo: {} , facilityId: {}",specimenNo,facilityId);
            return null;

        }
    }

    /**
     * Procedure GET_BLOOD_RHESUS_ANTIBODY
     * It sets nd_blood_group_test,nd_rhesus_test,nd_antibody_test,nd_bt_section,nd_g6pd_test
     * nd_sicc_test,nd_rh_pheno_type_test,nd_antibody_scrn_test,nd_antibody_pos_result,nd_hmc_yn
     * rbc_pheno_type_test FROM RL_PARAM
     * Basically it returns BloodTestDTO from patient service
     * @param result
     * @throws IOException
     * @throws InterruptedException
     */
    private void getBloodRhesusAntibody(Map<String,Object> result) throws IOException, InterruptedException {
        Map<String,Object> bloodRhesusAntiBody = validationAndReflexTests.getBloodRhesusAntibody();
        result.putAll(bloodRhesusAntiBody);
    }

    private String checkAnatomyExist(Long specimenNo,String facilityId) {
        boolean anatomyExist = rlSpecimenAnatomyDtlsRepository.existsBySpecimenNoAndOperatingFacilityId(specimenNo,facilityId);
        return  anatomyExist ? Variables.Y : Variables.N;
    }


    BillingInterfaceCheckDto blInterfaceCheckInstall(String facilityId)  {
        String operationModules = operationalModulesRepository.getOperationalModulesProcedure(facilityId);
        BillingInterfaceCheckDto billingInterfaceCheckDto = new BillingInterfaceCheckDto();
        billingInterfaceCheckDto.setBlInstalled(Variables.N);
        if(operationModules == null || !operationModules.contains("BL|")) return billingInterfaceCheckDto;
        try {
            String blInterfaceYn = rlParamForFacilityRepository.getBlYn(facilityId);
            billingInterfaceCheckDto.setBlInstalled(Variables.Y);
            billingInterfaceCheckDto.setBlInterfaced(StringUtils.hasText(blInterfaceYn) ? blInterfaceYn : Variables.N);
            return billingInterfaceCheckDto;
        } catch (Exception e) {
            log.error("Exception occurred while checking BL_INTERFACE_CHECK_INSTALL: {}",e.getMessage());
            billingInterfaceCheckDto.setErrorFlag(Variables.Y);
            return  billingInterfaceCheckDto;
        }
    }

    /**
     * Procedure BL_INTERFACE_ERROR_HANDLER2
     * @param billingInterfaceCheckDto
     * @param errorCode
     * @param languageId
     */
    private void blInterfaceErrorHandler2(BillingInterfaceCheckDto billingInterfaceCheckDto,String errorCode,String languageId) {
        String errorFlag = billingInterfaceCheckDto.getErrorFlag();
        if(Variables.Y.equals(errorFlag) && errorCode == null) {
            throwBusinessException(ErrorCodes.ERROR_RL7124,languageId);
        }
        else if(Variables.Y.equals(errorFlag)) {
           throwBusinessException(errorCode,languageId);
        }
    }

    private void setSpecimenAttribute(Map<String,Object> result, String urgentIndicator) {
            result.put("urgentIndicator", getSpecimenVisualAttribute(urgentIndicator));
    }

    void throwBusinessException(String errorCode, String languageId) {
        throw new BusinessException(errorCode,
                errorCode + "- "+ getErrorMessageByErrorCode(errorCode, languageId));
    }

    public String getSpecimenVisualAttribute(String urgentIndicator) {
        if ("U".equalsIgnoreCase(urgentIndicator)) {
            return "URGENT_VA";
        } else if ("S".equalsIgnoreCase(urgentIndicator)) {
            return "STAT_VA";
        } else if ("R".equalsIgnoreCase(urgentIndicator)) {
            return "ROUTINE_VA";
        } else {
            return null; // or a default value
        }
    }

    private void getWorkGroupDesc(String facilityId,String sectionCode, String workGroupCode, String userId,String languageId) throws IOException, InterruptedException {
        String vStat =  resultEntrySpecimenScan.getWorkGroupDesc(facilityId, sectionCode,workGroupCode,userId,languageId);
        vStat = vStat == null ? Variables.X : vStat;
        if(Variables.S.equals(vStat)) {
            log.info("Work Group Desc set to Null and throw error RL3176 vStat is {}",vStat);
            throwBusinessException(ErrorCodes.ERROR_RL3176,languageId);
        }
        if(Variables.N.equals(vStat)) {
            log.info("Work Group Desc set to Null and throw error RL3177 vStat is {}",vStat);
            throwBusinessException(ErrorCodes.ERROR_RL3177,languageId);
        }
    }

    /**
     * Procedure check_specimen_lock
     * @param specimenNo
     * @param facilityId
     * @return
     */
    String checkSpecimenLock(Long specimenNo, String facilityId) {
        try {
            rlTestResultRepository.findAndLockWithNowait(specimenNo.toString(), facilityId);
            return Variables.N;
        } catch (PessimisticLockingFailureException e) {
            log.debug("Could not acquire lock for specimenNo {} and facilityId {}: {}", specimenNo, facilityId, e.getMessage());
            return Variables.L;
        } catch (Exception e) {
            log.info("Unexpected error while checking lock for specimenNo {} and facilityId {}: {}", specimenNo, facilityId, e.getMessage());
            return Variables.L;
        }
    }

    String getErrorMessageByErrorCode(String errorCode, String languageId) {
        return  resultEntryService.getErrorMessageByErrorCode(errorCode, languageId);
    }

    private void enableBBComments (Map<String,Object> result,String patientId) {

    }

    String formatMessage(String template, String... args) {
        String formatted = template;
        for (int i = 0; i < args.length; i++) {
            formatted = formatted.replace("%" + (i + 1), args[i]);
        }
        return formatted;
    }

    Map<String,Object> getSpecimenTypeDesc(String specimenTypeCode, String languageId)
            throws IOException, InterruptedException {
        String specimenTypeDescUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getRegistration() + "/api/registration/specimen-type-desc")
                .queryParam("specimenTypeCode",specimenTypeCode).queryParam("languageId",languageId).toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(specimenTypeDescUrl);

        return objectMapper.readValue(response.body(), Map.class);
    }

     void getInterfaceFlags(String facilityId,Map<String,Object> result) {
        String operationModules = resultEntryService.getOperationalModules(facilityId);
        Function<String,String> checkModules = (value ) -> operationModules.contains(value) ? Variables.Y : Variables.N;
        result.put("orYN", checkModules.apply("OR|"));
        result.put("bdOperationalYN", checkModules.apply("BD|"));
        result.put("btOperationalYN", checkModules.apply("BT|"));
        setRLParams(result);
        setRlParamFacility(facilityId,result);
    }

    private void setRLParams(Map<String,Object> result) {
        result.putAll(rlParamRepository.getDefaultValueFOrInterfaceFlags());
    }

    void setRlParamFacility(String facilityId, Map<String, Object> result) {
        try {
            Object[] objects = rlParamForFacilityRepository.fetchFacilityParams(facilityId);
            if(objects != null && objects.length > 0) {
                Object[] obj1 = (Object[]) objects[0];
                result.put("blInterfaceYn", obj1[0]);
                result.put("reflexSuspTestYn", obj1[1]);
                result.put("reflexNonPerformTestYN", obj1[2]);
                result.put("ndPhysFolipYn", obj1[3]);
            }
        } catch (Exception e) {
            result.put("blInterfaceYn", Variables.N);
        }
    }

    @SuppressWarnings(value = "unchecked")
    Map<String,Object> getOrderDetails(String specimenNo, String facilityId, String orderId, String appVersion, String languageId, String orderTypeCode) throws IOException, InterruptedException {
        String orderDetailsUrl = UriComponentsBuilder
                .fromUriString(apiEndpoints.getOrder() + "/api/order/getOrderdetails-investigationTab")
                .queryParam("specimenNo", Long.valueOf(specimenNo)).queryParam("facilityId", facilityId)
                .queryParam("orderId", orderId).queryParam("applicationVersion", appVersion)
                .queryParam("languageId", languageId).queryParam("orderTypeCode", orderTypeCode).toUriString();

        HttpResponse<String> getOrderDetails = apiService.makeApiCallForGet(orderDetailsUrl);
        return objectMapper.readValue(getOrderDetails.body(), Map.class);
    }

}
