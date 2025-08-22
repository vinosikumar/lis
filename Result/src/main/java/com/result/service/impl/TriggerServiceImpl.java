package com.result.service.impl;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.emlis.common.service.HelperService;
import com.result.dto.AlertBoxDTO;
import com.result.repository.RlResultNotifyCodeLangVwRepository;
import com.result.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.emlis.common.dto.OrderDetailsDTO;
import com.emlis.common.repository.SectionCodeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.SpecimenDetailDTO;
import com.result.dto.SpecimenLockStatusDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.OperationalModulesRepository;
import com.result.repository.SmMessageViewRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
public class TriggerServiceImpl implements TriggerService {

    private final SpecimenScanService specimenScanService;
    private final SmMessageViewRepository smMessageViewRepository;
    private final SectionCodeRepository sectionCodeRepository;
    private final ResultEntrySpecimenScan resultEntrySpecimenScan;
    private final OperationalModulesRepository operationalModulesRepository;
    private final ViewPrintDraftCopyService viewPrintDraftCopyService;
    private final RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    // private final ResultEntryService resultEntryService;
    
    private final ApiEndpoints apiEndpoints;
    private final HelperService helperService;
    private final ResultReleaseService resultReleaseService;
    /**
     * procedure to trigger the result entry service
     * PRE-QUERY (HeaderBlk)
     * Form Name : RLTRESVL
     * 
     */
    @Override
    public Map<String, Object> preQuery(String facilityId, String userId, String performSiteCode, String languageId,
            String specimenNo, String workGroupCode, String requestFlag, String wsNo) throws IOException, InterruptedException {
        Map<String, Object> result = new HashMap<>();

        if (specimenNo != null) {
            if (!specimenNo.matches("\\d+")) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL1078 + "- " +
                        smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
            }
        }

        String sectionCode = getSectionCodeBySpecimen(Long.parseLong(specimenNo),languageId);
        specimenScanService.checkConfidentialAccess(Long.parseLong(specimenNo), facilityId, userId, languageId);
        String lFlag = "U";
        if (specimenNo != null) {
            String operationalModules = operationalModulesRepository.getOperationalModulesProcedure(facilityId);
            if (operationalModules != null
                    && (operationalModules.contains("BD") || operationalModules.contains("BT"))) {
                Map<String, Object> checkValidSpecimen = resultEntrySpecimenScan
                        .checkValidSpecimen(Long.parseLong(specimenNo), facilityId);
                if (Variables.Y.equals(checkValidSpecimen.get("status"))) {
                    if (operationalModules != null
                            && (operationalModules.contains("BD") || operationalModules.contains("BT"))) {
                        lFlag = "B";
                    } else {
                        lFlag = "S";
                    }
                } else {
                    lFlag = "U";
                }
            }
        } else {
            lFlag = "U";

        }
        String locationAccessUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                    .pathSegment("api", "order", "getNdLocation", facilityId, sectionCode, userId).toUriString();
        HttpResponse<String> response = apiService.makeApiCallForGet(locationAccessUrl);
        String ndLocAccessType = response.body();
        if (("SA".equals(ndLocAccessType) || "SS".equals(ndLocAccessType)) && 
            (performSiteCode == null || performSiteCode.isEmpty())) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_009150+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_009150, languageId));
        }

        SpecimenDetailDTO specimenDetailDTO = specimenScanService.getSpecimenNo(Long.parseLong(specimenNo), facilityId,
                userId, sectionCode, performSiteCode);

        if (specimenDetailDTO != null && Variables.N.equals(specimenDetailDTO.getStatus())) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL1078+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
        }
        if (specimenDetailDTO != null && Variables.Y.equals(specimenDetailDTO.getCancelled())) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL3235+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3235, languageId));
        }
        if (specimenDetailDTO != null && specimenDetailDTO.getOrderId() != null) {
            OrderDetailsDTO orderDetailsDTO = specimenScanService.getOrderDetails(specimenDetailDTO);
            String[] orderStatusType = specimenScanService.checkOrderStatusType(orderDetailsDTO.getOrderStatus());
            if (orderStatusType != null && orderStatusType.length > 1 && "N".equals(orderStatusType[1])) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL3244 + "- " +
                        smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3244, languageId));
            }
            String orderCodesHdr = specimenScanService.getOrderCodesHdr(orderStatusType[0]);
            if ("X".equals(orderCodesHdr)) {
                AlertBoxDTO alertBox = new AlertBoxDTO();
                alertBox.setCode(ErrorCodes.ERROR_RL7161);
                alertBox.setMessage(ErrorCodes.ERROR_RL7161 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7161, languageId));
                alertBox.setOrderBy(1);
                result.put("orderCancelledAlert",alertBox);
            } else if ("C".equals(orderCodesHdr)) {
                AlertBoxDTO completeAlertBox = new AlertBoxDTO();
                completeAlertBox.setCode(ErrorCodes.ERROR_RL7173);
                completeAlertBox.setMessage(ErrorCodes.ERROR_RL7173 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7173, languageId));
                completeAlertBox.setOrderBy(1);
                result.put("orderCompletedAlert",completeAlertBox);
                AlertBoxDTO releseAlertBox = new AlertBoxDTO();
                releseAlertBox.setCode("true");
                releseAlertBox.setMessage(ErrorCodes.ERROR_RL1115 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1115, languageId));
                releseAlertBox.setOrderBy(2);
                result.put("alert", releseAlertBox);

            }
        }
        String histologicalMarkerCode = specimenDetailDTO.getHistologicalMarkerCode();
        String histologicalMarkerDesc = rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(facilityId, histologicalMarkerCode, languageId);
        if (specimenDetailDTO != null) {
            result.put("specimenNo", specimenNo);
            result.put("facilityId", facilityId);
            result.put("userId", userId);
            result.put("sectionCode", sectionCode);
            result.put("performSiteCode", performSiteCode);
            result.put("languageId", languageId);
            result.put("patientId", specimenDetailDTO.getPatientId());
            result.put("orderId", specimenDetailDTO.getOrderId());
            result.put("episodeType", specimenDetailDTO.getEpisodeType());
            result.put("histologicalMarkerCode", histologicalMarkerCode);
            result.put("histologicalMarkerDesc", histologicalMarkerDesc);
        }
        String failedStatus = specimenScanService.getSpecimenFoundInRev(Long.parseLong(specimenNo), facilityId);
        if("T".equals(failedStatus==null?"R":failedStatus)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL3186+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3186, languageId));
        }
        else if("A".equals(failedStatus==null?"R":failedStatus)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL3187+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3187, languageId));
        }
        else if("N".equals(failedStatus==null?"R":failedStatus)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL3188+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3188, languageId));
        }
        int specimenToBeVerified = specimenScanService.checkSpecimenToBeVerified(Long.parseLong(specimenNo), facilityId);
        if(specimenToBeVerified==0){
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL3173+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3173, languageId));
        }
        String statusLock = specimenScanService.checkSpecimenLock(facilityId, specimenNo);
        SpecimenLockStatusDTO lockCheckNew = resultEntrySpecimenScan.checkSpecimenLock(facilityId, specimenNo);
        if (Variables.L.equals(lockCheckNew.getStatus())) {
			if (requestFlag == null) {
				String errorMessage = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7791, languageId);
				String machineName = wsNo;
				String finalMessage = errorMessage.replace("%1", specimenNo).replace("%2", lockCheckNew.getUserId())
						.replace("%3", machineName);
				throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
						ErrorCodes.ERROR_RL7791 + "- " + finalMessage);
			}
        } else if (Variables.N.equals(lockCheckNew.getStatus())
                && Variables.L.equals(statusLock == null ? "N" : statusLock)) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL7137+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7137, languageId));
        }
        if (workGroupCode != null && !"null".equals(workGroupCode)) {
            String lStat = resultEntrySpecimenScan.getWorkGroupDesc(facilityId, sectionCode, workGroupCode, userId,
                    languageId);
            if ("S".equals(lStat == null ? "X" : lStat)) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL3176 + "- " +
                        smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3176, languageId));
            } else if ("N".equals(lStat == null ? "X" : lStat)) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL3177 + "- " +
                        smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3177, languageId));
            }
            log.info("lStat: {}", lStat);
        }
        return result;
    }
    /**
     * procedure to trigger the result entry service
     * POST-QUERY (FooterBlk)
     * Form Name : RLTRESVL
     * @param facilityId
     * @param userId
     * @param performSiteCode
     * @param languageId
     * @param specimenNo
     * @throws IOException
     * @throws InterruptedException
     */
    @Override   
    public Map<String, Object> postQuery(String facilityId, String userId, String performSiteCode, String languageId, String specimenNo, String workStationNo) throws IOException, InterruptedException{
        Map<String, Object> result = new HashMap<>();
        String sectionCode = getSectionCodeBySpecimen(Long.parseLong(specimenNo),languageId);
        if(performSiteCode!=null && !"null".equals(performSiteCode)){
            Map<String, Object> siteDescription = specimenScanService.getSiteDescription(facilityId, languageId,
                    sectionCode, performSiteCode, userId);
            String status = siteDescription != null && siteDescription.get("vStat") != null
                    ? siteDescription.get("vStat").toString()
                    : null;
            if ("Z".equals(status == null ? "N" : status)) {
                throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL6033 + "- " +
                        smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6033, languageId));
            }
        }
        SpecimenDetailDTO specimenDetailDTO = specimenScanService.getSpecimenNo(Long.parseLong(specimenNo), facilityId,
                userId, sectionCode, performSiteCode);
        if (specimenDetailDTO != null && Variables.N.equals(specimenDetailDTO.getStatus())) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL1078+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
        } else {
            result.put("registaredDate", specimenDetailDTO.getRegDateTime());
        }
        Map<String, Object> blInterfaceErrorHandler2 = resultEntrySpecimenScan.blInterfaceErrorHandler2(facilityId, languageId);

        String checkClinicalCommExist = resultEntrySpecimenScan.checkClinicalCommExist(Long.parseLong(specimenNo), facilityId, "","","");
        if (Variables.Y.equals(checkClinicalCommExist == null ? "N" : checkClinicalCommExist)) {

        }
        String checkPatientMarkersExist = resultEntrySpecimenScan.checkPatientMarkersExist("patientId");
        result.put("sectionCode", sectionCode);
        resultReleaseService.processSpecimenLockDetails(facilityId, specimenNo, specimenDetailDTO.getPatientId(), sectionCode, "RL_RESULT_ENT_SPEC", userId,
                workStationNo,workStationNo, facilityId, workStationNo, facilityId,Variables.P);
        return result;
    }
    @Override
    public String getSectionCodeBySpecimen(Long specimenNo,String languageId) {

		log.info("Fetching section code for specimenNo: {}", specimenNo);
		String sectionCode = null;
        String specimenNumber = specimenNo.toString();
        if(specimenNumber.length() == 1) {
            throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL1078+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
        }
        String specimenPrefix = specimenNumber.substring(0,2);
		log.debug("Extracted specimen prefix: {}", specimenPrefix);

		sectionCode = sectionCodeRepository.getSectionCode(specimenPrefix);

		if (sectionCode == null) {
			log.warn("Section code not found for specimen prefix: {}", specimenPrefix);
			throw new BusinessException(HttpStatus.NOT_FOUND.toString(),ErrorCodes.ERROR_RL1078+"- "+
                    smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1078, languageId));
		}

		log.info("Section code successfully fetched and mapped for specimenNo: {}", specimenNo);
		return sectionCode;
	}
}
