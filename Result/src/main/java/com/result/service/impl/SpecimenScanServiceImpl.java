package com.result.service.impl;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.emlis.common.service.HelperService;
import com.result.constant.Variables;
import com.result.dto.EpisodeDto;
import com.result.dto.HistoImageButtonDto;
import com.result.dto.SectionControlDTO;
import com.result.model.RequestHeader;
import com.result.model.RlTechnicianReview;
import com.result.repository.*;
import com.result.service.ResultEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.emlis.common.dto.OrderDetailsDTO;
import com.emlis.common.repository.OrderHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.dto.SpecimenDetailDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.BtPatientBlgrpRhAnt;
import com.result.repository.AbnormalReviewRepository;
import com.result.repository.BlAmReferralRepository;
import com.result.repository.BtPatientBlgrpRhAntRepository;
import com.result.repository.OrderStatusCodeRepository;
import com.result.repository.RLNormalReviewRepository;
import com.result.repository.RlCategoryCodeRepository;
import com.result.repository.RlRequestHeaderRepository;
import com.result.repository.RlTechnicianReviewRepository;
import com.result.repository.RlTestResultRepository;
import com.result.repository.SmMessageViewRepository;
import com.result.repository.UserDepartmentRepository;
import com.result.repository.UserDeptViewResultsRepository;
import com.result.service.SpecimenScanService;

import io.micrometer.common.util.StringUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
public class SpecimenScanServiceImpl implements SpecimenScanService {
    private final RlCategoryCodeRepository rlCategoryCodeRepository;
    private final RlTechnicianReviewRepository rlTechnicianReviewRepository;
    private final RLNormalReviewRepository rlNormalReviewRepository;
    private final AbnormalReviewRepository abnormalReviewRepository;
    private final BlAmReferralRepository blAmReferralRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final BtPatientBlgrpRhAntRepository btPatientBlgrpRhAntRepository;
    private final UserDeptViewResultsRepository userDeptViewResultsRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final OrderStatusCodeRepository orderStatusCodeRepository;
    private final BtLabScreenGroupDtlRepository btLabScreenGroupDtlRepository;
    private final BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final RlSampleDetailsRepository rlSampleDetailsRepository;
    private final MpEpisodeTypeVwRepository mpEpisodeTypeVwRepository;
    private final HelperService helperService;
    private final RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;

    @Autowired
    @Lazy
    public ResultEntryService resultEntryService;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final ApiEndpoints apiEndpoints;
    private static final String VAR_Y = "Y";
    private static final String VAR_N = "N";
    private static final String CHARGE_POSTING_MODE="CHARGE_POSTING_MODE";
    private static final String LINKED_PATIENT_ID="LINKED_PATIENT_ID";
    private static final String BLNG_GRP_ID="BLNG_GRP_ID";
    private static final String BLNG_CLASS_CODE="BLNG_CLASS_CODE";
    private static final String CUST_CODE="CUST_CODE";
    private static final String ERR_CODE="ERR_CODE";
    private static final String ERR_TEXT="ERR_TEXT";
    /**
     * procedures: get_category_desc
     * categorycode check for result entry
     * 
     * @param facilityId
     * @param categoryCode
     * @param sectionCode
     * @return
     */
    public String getCategoryDesc(String facilityId, String categoryCode, String sectionCode) {
        String vStat = rlCategoryCodeRepository.findStatusByFacilityAndCategoryAndSection(facilityId, categoryCode,
                sectionCode);
		return vStat != null ? vStat : VAR_N;
    }

    /**
     * procedures: SPECIMEN_IN_TEC_REV
     * check if specimen is in technician review
     * 
     * @param specimenNo
     * @param facilityId
     * @return
     */
    public String getSpecimenInTecRev(Long specimenNo, String facilityId) {
		Integer vStat = rlTechnicianReviewRepository.existsBySpecimenNoAndFacilityId(specimenNo, facilityId);

		return vStat == 1 ? VAR_Y : VAR_N;
    }

    /**
     * procedures: SPECIMEN_IN_NOR_REV
     * check if specimen is in normal review
     * 
     * @param specimenNo
     * @param facilityId
     * @return
     */
    @Override
    public String getSpecimenInNormalRev(Long specimenNo, String facilityId) {
		Integer foundYn = rlNormalReviewRepository.existsBySpecimenNoAndFacilityId(specimenNo, facilityId);
		return foundYn == 1 ? VAR_Y : VAR_N;
	}

    /**
     * procedures: SPECIMEN_IN_ABN_REV
     * check if specimen is in abnormal review
     * 
     * @param specimenNo
     * @param facilityId
     * @return
     */
    public String getSpecimenInAbnRev(Long specimenNo, String facilityId) {
        Integer foundYn = abnormalReviewRepository.existsBySpecimenNoAndFacilityId(specimenNo, facilityId);
		return foundYn == 1 ? VAR_Y : VAR_N;
    }

    /**
     * procedure: GET_BL_REFERRAL_DTLS
     * get billing details for the referral
     * 
     * @param referalCode
     * @return
     */
    public Map<String, String> getBlRefferalDtls(String referalCode) {
        Map<String, String> resultReturn = new HashMap<>();
        Map<String, Object> result;
        result = blAmReferralRepository.getBlReferalDtls(referalCode);
        String chargePostingMode = result != null && result.get(CHARGE_POSTING_MODE) != null
                ? helperService.safeCastObjectToString(result.get(CHARGE_POSTING_MODE))
                : null;
        String linkedPatientId = result != null && result.get(LINKED_PATIENT_ID) != null
                ? (String) result.get(LINKED_PATIENT_ID)
                : null;
        String blngGrpId = result != null && result.get(BLNG_GRP_ID) != null ? (String) result.get(BLNG_GRP_ID)
                : null;
        String blngClassCode = result != null && result.get(BLNG_CLASS_CODE) != null
                ? (String) result.get(BLNG_CLASS_CODE)
                : null;
        String custCode = result != null && result.get(CUST_CODE) != null ? (String) result.get(CUST_CODE) : null;
        if ("B".equals(chargePostingMode) && linkedPatientId == null) {
            result.put(ERR_CODE, "10");
            result.put(ERR_TEXT, "RL7110");
        }
        if ("A".equals(chargePostingMode) &&
                (blngGrpId == null || blngClassCode == null || custCode == null)) {
            result.put(ERR_CODE, "10");
            result.put(ERR_TEXT, "RL7111");
        }
        if (result.isEmpty()) {
            result.put(ERR_CODE, "10");
            result.put(ERR_TEXT, "RL7112");
        }
        resultReturn.put(CHARGE_POSTING_MODE, chargePostingMode);
        resultReturn.put(LINKED_PATIENT_ID, linkedPatientId);
        resultReturn.put(BLNG_GRP_ID, blngGrpId);
        resultReturn.put(BLNG_CLASS_CODE, blngClassCode);
        resultReturn.put(CUST_CODE, custCode);
        resultReturn.put(ERR_CODE, result.get(ERR_CODE) != null ? (String) result.get(ERR_CODE) : null);
        resultReturn.put(ERR_TEXT, result.get(ERR_TEXT) != null ? (String) result.get(ERR_TEXT) : null);
        return resultReturn;
    }

    /**
     * procedures: CHECK_RH_PHENO_TYPE_TEST_STAT
     * check if the test is a rh phenotype test
     * 
     * @param testCode
     * @param specimenNo
     * @param facilityId
     * @return
     */
    public String checkRhPhenotypeTypeTestStat(String testCode, Long specimenNo, String facilityId) {
        String vStat = VAR_N;
        String status = rlTestResultRepository.findStatusBySpecimenAndFacilityAndTestCode(specimenNo, facilityId,
                testCode);
        if (List.of("R", "P").contains(status == null ? "O" : status)) {
            vStat = VAR_Y;
        }
        return vStat;
    }

    /**
     * procedure: UPDATE_RH_PHENO_TYPE_TEST
     * update the rh phenotype test
     * 
     * @param testCode
     * @param specimenNo
     * @param facilityId
     * @return
     */
    public void updateRhPhenotypeTest(String rhPhenoTypeCode, String testCode, Long specimenNo, String facilityId,
            String patientId, String userId, String wsNo) {
        if (rhPhenoTypeCode != null) {
            Optional<BtPatientBlgrpRhAnt> btPatientBlgrpRhAnt = btPatientBlgrpRhAntRepository
                    .findByPatientId(patientId);
            BtPatientBlgrpRhAnt patient = btPatientBlgrpRhAnt.orElseGet(() -> {
                BtPatientBlgrpRhAnt newPatient = new BtPatientBlgrpRhAnt();
                newPatient.setPatientId(patientId);
                newPatient.setAddedDate(LocalDateTime.now());
                newPatient.setModifiedDate(LocalDateTime.now());
                newPatient.setAddedById(userId);
                newPatient.setModifiedById(userId);
                newPatient.setAddedAtWsNo(wsNo);
                newPatient.setModifiedAtWsNo(wsNo);
                newPatient.setAddedFacilityId(facilityId);
                newPatient.setModifiedFacilityId(facilityId);
                return newPatient;
            });
            if (patient.getRhPhenoTypeCode() == null) {
                patient.setRhPhenoTypeCode(rhPhenoTypeCode);
            }

            if (patient.getPhenoTypeReportedDate() == null) {
                patient.setPhenoTypeReportedDate(LocalDateTime.now());
            }

            btPatientBlgrpRhAntRepository.save(patient);
        }
    }
    /**
     * procedure: SPECIMEN_FOUND_IN_REV
     * Check if specimen is found in any review (abnormal, normal, or technician)
     * and return the appropriate status code
     * 
     * @param specimenNo the specimen number to check
     * @param facilityId the facility ID
     * @return status code: 'A' for abnormal review, 'N' for normal review,
     *         'T' for technician review, 'R' if not in any review
     */
    @Override
    public String getSpecimenFoundInRev(Long specimenNo, String facilityId) {
        String failedStatus;
        
        // Check if in abnormal review
        String foundYn = getSpecimenInAbnRev(specimenNo, facilityId);
        if (VAR_Y.equals(foundYn)) {
            failedStatus = "A";
        } else {
            // Check if in normal review
            foundYn = getSpecimenInNormalRev(specimenNo, facilityId);
            if (VAR_Y.equals(foundYn)) {
                failedStatus = "N";
            } else {
                // Check if in technician review
                foundYn = getSpecimenInTecRev(specimenNo, facilityId);
                if (VAR_Y.equals(foundYn)) {
                    failedStatus = "T";
                } else {
                    failedStatus = "R";
                }
            }
        }
        
        return failedStatus;
    }

    /**
     * procedure: CHECK_SPECIMEN_TO_BE_VERIFIED
     * Check if specimen is to be verified
     * 
     * @param specimenNo the specimen number to check
     * @param facilityId the facility ID
     * @return status code: 'Y' if specimen is to be verified, 'N' if not
     */
    @Override
    public int checkSpecimenToBeVerified(Long specimenNo, String facilityId) {
        int count = rlTestResultRepository.countBySpecimenNoAndFacility(specimenNo, facilityId);
        if (count == 0) {
            return 0;
        }
        return count;
    }

    /**
     * procedure: check_confidential_access_1
     * Check if confidential access is allowed
     * @param specimenNo
     * @param facilityId
     * @param userId
     * @param languageId
     */
    @Override
    public void checkConfidentialAccess(Long specimenNo, String facilityId, String userId, String languageId) throws IOException, InterruptedException{
        List<Object[]> testCodeAndSectionCode = rlTestResultRepository
                .findTestCodeAndSectionCodeBySpecimenAndFacility(specimenNo, facilityId);
        String confidentialYn = "N";
        String pSectionCode = null;
        String viewConfidentialYn = null;
        for (Object[] testCodeAndSection : testCodeAndSectionCode) {
            String testCode = null;
            if (testCodeAndSection != null && testCodeAndSection.length > 0 && testCodeAndSection[0] != null) {
                testCode = testCodeAndSection[0].toString();
            }
            String sectionCode = null;
            if (testCodeAndSection != null && testCodeAndSection.length > 1 && testCodeAndSection[1] != null) {
                sectionCode = testCodeAndSection[1].toString();
            }
            confidentialYn = rlTestResultRepository.findConfidentialYnByTestCodeAndSectionCode(testCode, sectionCode);
            if ("Y".equals(confidentialYn)) {
                pSectionCode = sectionCode;
                break;
            }
        }
            if (VAR_Y.equals(confidentialYn)) {
                Optional<String> lViewConfResult = userDeptViewResultsRepository
                        .findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(pSectionCode, facilityId, userId);
                 viewConfidentialYn = lViewConfResult.orElse(VAR_N);
                if (VAR_N.equals(viewConfidentialYn)) {
                    throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
                        ErrorCodes.ERROR_RL7797 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7797, languageId));
                }
            }
    }
    /**
     * procedure: get_site_desc
     * Get the site description
     * @param facilityId
     * @param languageId
     * @param sectionCode
     * @param performSiteCode
     * @param userId
     * @return
     * @throws IOException
     * @throws InterruptedException
     */
    @Override
    public Map<String, Object> getSiteDescription(String facilityId, String languageId, String sectionCode,
            String performSiteCode, String userId) throws IOException, InterruptedException {
        Map<String, Object> result = new HashMap<>();

        if (StringUtils.isNotBlank(performSiteCode) && !"null".equalsIgnoreCase(performSiteCode.trim())) {

            String locationAccessUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                    .pathSegment("api", "order", "getNdLocation", facilityId, sectionCode, userId).toUriString();
            HttpResponse<String> response = apiService.makeApiCallForGet(locationAccessUrl);
            String ndLocAccessType = response.body();

            //Procedure : get_site_desc
            String getPerformSiteDescriptionUrl = UriComponentsBuilder
                    .fromUriString(apiEndpoints.getFacility())
                    .pathSegment("api", "facility", facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId)
                    .toUriString();

            HttpResponse<String> getSiteDescription = apiService.makeApiCallForGet(getPerformSiteDescriptionUrl);
            Map<String, Object> getSiteDescriptionResponse = objectMapper.readValue(getSiteDescription.body(), Map.class);
            String vStat = (String) getSiteDescriptionResponse.get("vStat");
            String performSiteDescription = (String) getSiteDescriptionResponse.get("performSiteDescription");
            result.put("performSiteDescription", performSiteDescription);
            result.put("vStat", vStat);
            return result;
        } else {
            result.put("performSiteDescription", null);
            result.put("vStat", null);
            return result;
        }
    }
    /**
	 * procedure GET_SPECIMEN_NO
	 * Retrieves specimen details for a given specimen number, facility ID, section code, and user access information.
	 * This method fetches the specimen details from the repository based on the provided inputs and updates the
	 * provided {@link SpecimenDetailDTO} object with the corresponding values.
	 *
	 * @param specimenDetailDTO The DTO object containing the specimen number, facility ID, section code, and other details
	 *                          used to fetch the specimen information.
	 * @return The updated {@link SpecimenDetailDTO} object with the specimen details, or with a status of "N"
	 *         if no details were found or an error occurred.
	 * @throws BusinessException If an error occurs during the retrieval of specimen details or during database interaction.
	 */
	@Override
	public SpecimenDetailDTO getSpecimenNo(Long specimenNo, String facilityId, String userId, String sectionCode,
            String performSiteCode) throws IOException, InterruptedException {
        SpecimenDetailDTO specimenDetailDTO = new SpecimenDetailDTO();

        String locAccessType = userDepartmentRepository.findSectionLocAccessType(
                facilityId,
                userId,
                sectionCode);

        List<Object[]> specimenDetails = rlRequestHeaderRepository.getSpecimenDetails(
                specimenNo,
                facilityId,
                sectionCode,
                locAccessType,
                performSiteCode);

        if (specimenDetails != null && !specimenDetails.isEmpty()) {
            Object[] details = specimenDetails.get(0);
            specimenDetailDTO.setSourceCode(helperService.getArrayIndexSafely(details, 0) != null ? helperService.getArrayIndexSafely(details, 0).toString() : null);
            specimenDetailDTO.setRegDateTime(helperService.getArrayIndexSafely(details, 1) != null ? (java.util.Date) helperService.getArrayIndexSafely(details, 1) : null);
            specimenDetailDTO.setPatientId(helperService.getArrayIndexSafely(details, 2) != null ? helperService.getArrayIndexSafely(details, 2).toString() : null);
            specimenDetailDTO.setStatus(helperService.getArrayIndexSafely(details, 3) != null ? helperService.getArrayIndexSafely(details, 3).toString() : null);
            specimenDetailDTO.setEpisodeType(helperService.getArrayIndexSafely(details, 4) != null ? helperService.getArrayIndexSafely(details, 4).toString() : null);
            specimenDetailDTO.setReqCommCode1(helperService.getArrayIndexSafely(details, 6) != null ? helperService.getArrayIndexSafely(details, 6).toString() : null);
            specimenDetailDTO.setReqCommCode2(helperService.getArrayIndexSafely(details, 7) != null ? helperService.getArrayIndexSafely(details, 7).toString() : null);
            specimenDetailDTO.setReqCommCode3(helperService.getArrayIndexSafely(details, 8) != null ? helperService.getArrayIndexSafely(details, 8).toString() : null);
            specimenDetailDTO.setReqCommDesc1(helperService.getArrayIndexSafely(details, 9) != null ? helperService.getArrayIndexSafely(details, 9).toString() : null);
            specimenDetailDTO.setReqCommDesc2(helperService.getArrayIndexSafely(details, 10) != null ? helperService.getArrayIndexSafely(details, 10).toString() : null);
            specimenDetailDTO.setReqCommDesc3(helperService.getArrayIndexSafely(details, 11) != null ? helperService.getArrayIndexSafely(details, 11).toString() : null);
            specimenDetailDTO.setOrderId(helperService.getArrayIndexSafely(details, 12) != null ? helperService.getArrayIndexSafely(details, 12).toString() : null);
            specimenDetailDTO.setOrderTypeCode(helperService.getArrayIndexSafely(details, 13) != null ? helperService.getArrayIndexSafely(details, 13).toString() : null);
            specimenDetailDTO.setCancelled(helperService.getArrayIndexSafely(details, 14) != null ? helperService.getArrayIndexSafely(details, 14).toString() : null);
            specimenDetailDTO.setCategoryCode(helperService.getArrayIndexSafely(details, 15) != null ? helperService.getArrayIndexSafely(details, 15).toString() : null);
            specimenDetailDTO.setCategoryNumber(helperService.getArrayIndexSafely(details, 16) != null ? helperService.getArrayIndexSafely(details, 16).toString() : null);
            specimenDetailDTO.setCategoryYear(helperService.getArrayIndexSafely(details, 17) != null ? helperService.getArrayIndexSafely(details, 17).toString() : null);
            specimenDetailDTO.setHistologicalMarkerCode(helperService.getArrayIndexSafely(details, 18) != null ? helperService.getArrayIndexSafely(details, 18).toString() : null);
        } else {
            specimenDetailDTO.setStatus("N");
        }

        return specimenDetailDTO;
    }
    /**
	 * Procedure CHECK_SPECIMEN_LOCK
	 * Checks whether a specimen is locked by attempting to find and lock it using the "NOWAIT" method.
	 * If the specimen is successfully locked, it returns "N" (not locked). Otherwise, the status will remain "N".
	 * If an exception occurs during the process, the status is set to "L".
	 *
	 * @param facilityId The facility ID where the specimen exists.
	 * @param specimenNo The specimen number to check for locking status.
	 * @return The status of the specimen lock: "N" if the specimen is not locked, "L" if there is a lock failure.
	 * @throws RuntimeException If an error occurs while interacting with the database, the status will be "L".
	 */
	@Override
    @Transactional
	public String checkSpecimenLock(String facilityId, String specimenNo) {
		String status = "N";
		try{
            List<String> results = rlTestResultRepository.findAndLockWithNowait(specimenNo, facilityId);
        }catch(Exception e){
            log.info("Error checking specimen lock: {}", e.getMessage());
            status = "L";
        }
        return status;
    }
    /**
	 * procedure GET_ORDER_DETAILS
	 * Retrieves order details based on the provided OrderDetailsDTO.
	 *
	 * This method fetches the order status from the repository and determines whether the order exists or not.
	 *
	 * @param orderDetailDTO The DTO containing order-related information such as orderId and orderTypeCode.
	 * @return OrderDetailsDTO populated with the order status and existence status.
	 * @throws BusinessException if there is an error while fetching the order details.
	 */
    @Override
	public OrderDetailsDTO getOrderDetails(SpecimenDetailDTO orderDetailDTO) throws IOException, InterruptedException{
        OrderDetailsDTO orderDTO = new OrderDetailsDTO();
        String orderStatus = orderHistoryRepository.findOrderStatus(orderDetailDTO.getOrderId(),
                orderDetailDTO.getOrderTypeCode());
        if (orderStatus != null) {
            orderDTO.setOrderStatus(orderStatus);
            orderDTO.setOrderExistsYn("Y");
        } else {
            orderDTO.setOrderExistsYn("N");
        }
        return orderDTO;
    }
    /**
     * Procedure: RLORDUPD.CHECK_ORDER_STATUS_TYPE
     * Checks the type of order status based on the provided status code.
     *
     * This method retrieves the order status type from the order status code repository
     * and returns "Y" if the status code is found, otherwise it returns "N".
     *
     * @param statusCode The status code to check.
     * @return "Y" if the status code is found, otherwise "N".
     */
    @Override
    public String[] checkOrderStatusType(String statusCode) {
        log.info("Checking order status Type for statusCode: {}", statusCode);

        String statusType = null;
        String validYn = "N";

        statusType = orderStatusCodeRepository.findOrderStatusTypeByCode(statusCode);
        log.info("Fetched statusCode: {}", statusType);

        if (statusType == null) {
            validYn = "N";
        } else {
            log.warn("No data found for statusCOde: {}, setting validYn to 'N'", statusCode);
            validYn = "Y";
        }

        log.info("Returning response with statusType: {}, validYn: {}", statusType, validYn);
        return new String[]{statusType, validYn};
    }
    /**
     * Procedure: RLORDUPD.get_order_codes_hdr
     * Retrieves the order codes header based on the provided order status type.
     *
     * This method maps the order status type to the corresponding order codes header.
     *
     * @param orderStatusType The order status type to map.
     * @return The order codes header, or null if an error occurs.
     */
    @Override
    public String getOrderCodesHdr(String orderStatusType) {
        String type = null;

        try {
            if ("60".equals(orderStatusType)) {
                type = "C";
            } else if ("55".equals(orderStatusType)) {
                type = "A";
            } else if (orderStatusType != null && orderStatusType.matches("99|93|95|96|97")) {
                type = "X";
            } else if ("25".equals(orderStatusType)) {
                type = "R";
            }
        } catch (Exception e) {
            log.error("Error occurred in getOrderCodesHdr");
        }

        return type;
    }

    /**
     *Procedure CHECK_UNIT_TECH_REV_BT
     */
    private String checkUnitTechRevBd(String unitNo,String facilityId,String userId) {
        List<Long> specimenNos = btLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId(unitNo,facilityId);
        List<String> sectionCodes = userDepartmentRepository.getSectionCodeByFacilityIdAndUserId(facilityId,userId);
        RlTechnicianReview rlTechnicianReview = rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(specimenNos,facilityId,sectionCodes);
        return  rlTechnicianReview.getSectionCode();
    }

    /**
     *Procedure CHECK_UNIT_TECH_REV_BD
     */
    private String checkUnitTechRevBt(String unitNo,String facilityId,String userId) {

        List<Long> specimenNos = bdLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId(unitNo,facilityId);
        List<String> sectionCodes = userDepartmentRepository.getSectionCodeByFacilityIdAndUserId(facilityId,userId);
        RlTechnicianReview rlTechnicianReview = rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(specimenNos,facilityId,sectionCodes);
        return  rlTechnicianReview.getSectionCode();

    }

    /**
     * Procedure GET_AUTO_GROSS_SAMPLE
     * @param sectionId
     * @return
     */
    public SectionControlDTO getAutoGrossSample(String sectionId,String facilityId) {
        return rlSectionCtlRepository.findSectionControlDTOBySectionCode(sectionId,facilityId).orElse(null);
    }

    /**
     * Procedure name : CHECK_SAMPLE_EXIST
     * checks if patient has sample or not  based
     * @Param specimenNo specimen_no
     * @Param operatingFacilityId  operating_facility_id
     * return boolean value
     * @throws DataAccessException if the operation is interrupted
     */

    @Override
    public String checkSampleExist(Long specimenNo,String operatingFacilityId) throws DataAccessException {
        boolean exists =  rlSampleDetailsRepository.existsValidSample(specimenNo, operatingFacilityId);
        return exists ? Variables.Y : Variables.N;
    }

    /**
     * PROCEDURE ENABLE_DISABLE_BUTTONS
     * @param mode
     * @return
     */
    public Map<String, Boolean> enableDisableButtons(String mode) {
        Map<String, Boolean> buttonStates = new HashMap<>();

        boolean isEditMode = "E".equalsIgnoreCase(mode);

        buttonStates.put("CLINICAL_HISTORY", isEditMode);
        buttonStates.put("TEXT_BLOCK", false);
        buttonStates.put("ORGANISM", false);
        buttonStates.put("SNOMED", false);
        buttonStates.put("COMMENTS", isEditMode);
        buttonStates.put("MODIFY_RESULT", isEditMode);
        buttonStates.put("REQUEST", isEditMode);
        buttonStates.put("RELEASE", true); // always true in both cases
        buttonStates.put("COMPUTE", isEditMode);
        buttonStates.put("SAVE", isEditMode);
        buttonStates.put("CANCEL", true); // always true
        buttonStates.put("MEDIA_TYPE", false); // always false
        buttonStates.put("UPLOAD", isEditMode);
        buttonStates.put("NOTIFY", isEditMode);

        return buttonStates;
    }

    /**
     * Procedure ENABLE_DISABLE_HISTO_IMG_BUT
     */
    private HistoImageButtonDto enableDisableHistoImgButton(String sectionCode) {
        String enableSlideImgYn  = rlSectionCtlRepository.getEnableDisableHistoImgButton(sectionCode);
        Boolean isButtonEnable =  enableSlideImgYn != null && enableSlideImgYn.equals("Y");
        return HistoImageButtonDto.builder().digitalPathImageEnable(isButtonEnable).digitalPathImageVisible(isButtonEnable).build();
    }

    //Procedure GET_SPECIMEN_NO for First-Review
    @Override
    public SpecimenDetailDTO flGetSpecimenNo(Long specimenNo, String facilityId, String userId, String sectionCode,
                                             String performSiteCode,String languageId) {

        String locAccessType = getLocAccessType(facilityId, userId, sectionCode);
        Optional<RequestHeader> optionalRequestHeader = rlRequestHeaderRepository.findRequestHeaderByCustomFilter(specimenNo,facilityId,sectionCode,locAccessType,performSiteCode);
        SpecimenDetailDTO specimenDetailDTO;
        if(optionalRequestHeader.isEmpty()) {
            specimenDetailDTO = new SpecimenDetailDTO();
            specimenDetailDTO.setStatus(Variables.N);
            return specimenDetailDTO;

        }
        RequestHeader requestHeader = optionalRequestHeader.get();
        specimenDetailDTO = objectMapper.convertValue(requestHeader, SpecimenDetailDTO.class);
        specimenDetailDTO.setHistologicalMarkerCode(requestHeader.getAnatomyUserMarkerCode());
        String histologicalMarkerDesc = rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(facilityId, requestHeader.getAnatomyUserMarkerCode(), languageId);
        specimenDetailDTO.setHistologicalMarkerDesc(histologicalMarkerDesc);
        EpisodeDto episodeDto = getEpisodeTypeFromClass(specimenDetailDTO.getPatientClass());
        if(episodeDto != null &&  Variables.N.equals(episodeDto.getFoundYn())) {
            log.error("foundYn is N while fetching get_episode_type_from_class procedure");
            throw new BusinessException(ErrorCodes.ERROR_RL7059,
                    ErrorCodes.ERROR_RL7059 + "- "+ resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7059, languageId));
        }
        return specimenDetailDTO;
    }

     String getLocAccessType (String facilityId, String userId, String sectionCode) {
        return userDepartmentRepository.findSectionLocAccessType(
                facilityId,
                userId,
                sectionCode);
    }

    /**
     * PROCEDURE get_episode_type_from_class
     * @param patientClass
     * @return
     */
    public EpisodeDto getEpisodeTypeFromClass(String patientClass) {
        try {
            return mpEpisodeTypeVwRepository.findEpisodeDetailsByPatientClass(patientClass);
        } catch (Exception e) {
            log.debug("Set foundYn to N after Exception : {}",e.getMessage());
            return EpisodeDto.builder().foundYn(Variables.N).build();
        }
    }

}
