package com.result.service.impl;

import com.emlis.common.model.SmListItemLang;
import com.emlis.common.repository.RlSectionDetailRepository;
import com.emlis.common.repository.SmListItemLangRepository;
import com.emlis.common.service.FormPropertyHandlerService;
import com.result.constant.Variables;
import com.result.dto.SpecimenListRequestDto;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.RedisException;
import com.result.repository.ResultEntryRepository;
import com.result.repository.RlRequestHeaderRepository;
import com.result.repository.SmMessageViewRepository;
import com.result.service.ResultEntryService;
import com.result.service.SpecimenListService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class SpecimenListServiceImpl implements SpecimenListService {

    private final RlSectionDetailRepository rlSectionDetailRepository;
    @Lazy
    @Autowired
    private ResultEntryService resultEntryService;
    private final SmListItemLangRepository smListItemLangRepository;
    private final FormPropertyHandlerService formPropertyHandlerService;
    private final SmMessageViewRepository smMessageViewRepository;
    private final ResultEntryRepository resultEntryRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private static String ndUrgentIndicator = "";
    private static int pStat = 0;
    private static int pRoutine = 0;
    private static int pUrgent = 0;

    /**
     * Customizes the application behavior by initializing the form with the provided request data.
     * APP_CUSTOMIZE
     * This method is intended to be invoked for customizing the application flow based on the provided
     * {@link SpecimenListRequestDto} object. It initializes the form with the data from the request
     * and ensures that any necessary preparation or customization is completed.
     *
     * @param requestDto The {@link SpecimenListRequestDto} containing the data to initialize the form.
     * @throws IOException If an I/O error occurs during the customization process.
     * @throws InterruptedException If the thread is interrupted during the customization process.
     */
    @Override
    public void appCustomize(SpecimenListRequestDto requestDto) throws IOException, InterruptedException {
        log.info("Starting app customization for request: {}", requestDto);
        newFormInit(requestDto);
        log.info("App customization completed successfully for request: {}", requestDto);
    }

    /**
     * Initializes the form based on the given {@link SpecimenListRequestDto} data.
     * PROCEDURE NAME: NEW_FORM_INIT
     * This method is responsible for initializing various settings and values required for the form,
     * including the section indicator, operational modules, location access type, and other related data.
     * It handles potential exceptions that may occur while retrieving data from the repositories or services.
     *
     * @param requestDto The {@link SpecimenListRequestDto} containing the data used to initialize the form.
     * @throws IOException If an I/O error occurs during the initialization process.
     * @throws InterruptedException If the thread is interrupted during the initialization process.
     */
    @Override
    public void newFormInit(SpecimenListRequestDto requestDto) throws IOException, InterruptedException {
        String lkSpecimenNo = null;
        String recSel = Variables.N;
        String pSectionInd = null;
        log.info("Initializing form with request: {}", requestDto);
        try {
            pSectionInd = rlSectionDetailRepository.findSectionIndOrDefault(requestDto.getSectionCode());
        } catch (Exception e) {
            pSectionInd = Variables.X;
            log.error("Failed to retrieve section indicator for section code {}. Using default value: {}",
                    requestDto.getSectionCode(), pSectionInd);
        }

        populateListsInCurrFunction(requestDto.getCallingFunction(), requestDto.getLanguageId());
        requestDto.setLocationAccess(resultEntryService.getLocationAccessType(requestDto.getFacilityId(),requestDto.getSectionCode(),requestDto.getUserId()));
        preQueryHeaderBlk(requestDto);
        postQueryHeaderBlk(requestDto);
        log.info("Form initialization completed for request: {}", requestDto);
    }


    /**
     * Handles post-query operations related to specimen registration and patient details.
     * HeaderBlk -> Post-Query
     * This method performs various tasks, including:
     * - Fetching patient details based on the episode type (inpatient, outpatient, or referral).
     * - Converting the specimen registration date to a local date-time format.
     * - Resolving the urgent indicator to a string representation and tracking different types of urgencies.
     * - Determining the donor specimen flag and fetching operational modules for the given facility.
     * - Retrieving unit numbers based on operational modules and specimen details.
     *
     * The method also includes detailed logging at each step to track the progress and data involved in these operations.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing the data to be processed,
     *                               including patient ID, episode type, specimen number, and facility ID.
     * @throws IOException If an I/O error occurs during the post-query operations.
     * @throws InterruptedException If the thread is interrupted during the post-query operations.
     */
    @Override
    public void postQueryHeaderBlk(SpecimenListRequestDto specimenListRequestDto) throws IOException, InterruptedException {

         log.info("Initializing postQueryHeaderBlk with request: {}", specimenListRequestDto);

        if (specimenListRequestDto.getEpisodeType() != null && List.of(Variables.O, Variables.I, Variables.H).contains(specimenListRequestDto.getEpisodeType())) {
            log.debug("Fetching inpatient/outpatient details for patientId={}, languageId={}", specimenListRequestDto.getPatientId(), specimenListRequestDto.getLanguageId());
            resultEntryRepository.fetchInOutPatientDetails(specimenListRequestDto.getPatientId(), specimenListRequestDto.getLanguageId());
        } else if (Variables.R.equals(specimenListRequestDto.getEpisodeType())) {
            log.debug("Fetching referral patient details for patientId={}", specimenListRequestDto.getPatientId());
            resultEntryRepository.fetchReferralPatientDetails(specimenListRequestDto.getPatientId());
        }

        log.debug("Converting specimen registration date: {}", specimenListRequestDto.getSpecRegDate());
        if (specimenListRequestDto.getSpecRegDate()!=null) {
            resultEntryService.convertToLocalDateTime(String.valueOf(specimenListRequestDto.getSpecRegDate()));
        }
        if (specimenListRequestDto.getUrgIndicator()!=null ) {
            switch (specimenListRequestDto.getUrgIndicator()) {
                case Variables.S:
                    ndUrgentIndicator = "Stat";
                    pStat++;
                    break;
                case Variables.R:
                    ndUrgentIndicator = "Routine";
                    pRoutine++;
                    break;
                case Variables.U:
                    ndUrgentIndicator = "Urgent";
                    pUrgent++;
                    break;
                default:
                    log.warn("Unknown urgent indicator: {}", specimenListRequestDto.getUrgIndicator());
            }
        }

        log.info("Urgent Indicator resolved to: {}", ndUrgentIndicator);
        String donorSpecimenYn = rlRequestHeaderRepository.findDonorSpecimenBySpecimenNo(specimenListRequestDto.getSpecimenNo());
        log.debug("Donor specimen flag for specimenNo {}: {}", specimenListRequestDto.getSpecimenNo(), donorSpecimenYn);

        if (Variables.Y.equals(donorSpecimenYn)) {
            String operationalModules = resultEntryService.getOperationalModules(specimenListRequestDto.getFacilityId());
            log.debug("Operational modules for facility {}: {}", specimenListRequestDto.getFacilityId(), operationalModules);

            String unitNumber = null;

            if (operationalModules.contains(Variables.BD)) {
                unitNumber = resultEntryService.getUnitNumber(specimenListRequestDto.getSpecimenNo(), specimenListRequestDto.getFacilityId());
                log.debug("Unit number from BD module: {}", unitNumber);
            }

            if (operationalModules.contains(Variables.BT) && unitNumber == null) {
                unitNumber = resultEntryService.getUnitNumber(specimenListRequestDto.getSpecimenNo(), specimenListRequestDto.getFacilityId());
                log.debug("Unit number from BT module: {}", unitNumber);
            }
        }
        log.info("Completed postQueryHeaderBlk for specimenNo={}", specimenListRequestDto.getSpecimenNo());
    }


    /**
     * Retrieves and validates site details for a given performSite, sectionCode, and facilityId.
     * PROCEDURE NAME: GET_SITE_DETAILS (RLKUPSC)
     * @param performSite the site being performed
     * @param sectionCode the code representing the section
     * @param facilityId  the ID of the facility
     * @param userId      the ID of the user
     * @param languageId  the language ID for localized error messages
     * @throws IOException           if an I/O error occurs
     * @throws InterruptedException  if the operation is interrupted
     * @throws BusinessException     if the site status is not valid (N, S, Z)
     */
    @Override
    public void getSiteDetails(String performSite, String sectionCode, String facilityId, String userId, String languageId)
            throws IOException, InterruptedException {

        log.info("Invoking getSiteDetails: performSite={}, sectionCode={}, facilityId={}, userId={}",
                performSite, sectionCode, facilityId, userId);

        if (performSite != null) {
            log.debug("Retrieving location access type for userId={} at facilityId={} and sectionCode={}",
                    userId, facilityId, sectionCode);
            String locationAccessType = resultEntryService.getLocationAccessType(facilityId, sectionCode, userId);

            log.debug("Fetching site description for performSite={}", performSite);
            String vStat = null;
            if (!performSite.isBlank()) {
                if (containsSpecialCharacters(performSite)) {
                    String errorMsg = ErrorCodes.ERROR_RL6028 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6028, languageId);
                    log.error("Perform Site has special characters. Error: {}", errorMsg);
                    throw new BusinessException(ErrorCodes.ERROR_RL6028, errorMsg);
                }
                Map<String, Object> siteDesc = resultEntryService.getSiteDescForResultEntry(
                        performSite, sectionCode, facilityId, languageId, locationAccessType, userId);

                vStat = (String) siteDesc.get("vStatus");
                log.debug("Retrieved vStatus: {}", vStat);
            }
            if (Variables.N.equals(vStat)) {
                String errorMsg = ErrorCodes.ERROR_RL6028 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6028, languageId);
                log.error("Site status is INACTIVE (N). Error: {}", errorMsg);
                throw new BusinessException(ErrorCodes.ERROR_RL6028, errorMsg);
            } else if (Variables.S.equals(vStat)) {
                String errorMsg = ErrorCodes.ERROR_RL6029 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6029, languageId);
                log.error("Site status is SUSPENDED (S). Error: {}", errorMsg);
                throw new BusinessException(ErrorCodes.ERROR_RL6029, errorMsg);
            } else if (Variables.Z.equals(vStat)) {
                String errorMsg = ErrorCodes.ERROR_RL6033 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6033, languageId);
                log.error("Site status is TERMINATED (Z). Error: {}", errorMsg);
                throw new BusinessException(ErrorCodes.ERROR_RL6033, errorMsg);
            }
        } else {
            log.debug("performSite is null. Skipping site details lookup.");
        }
        log.info("Completed getSiteDetails for performSite={}", performSite);
    }

    public boolean containsSpecialCharacters(String input) {
        if (input == null) return false;
        return !input.matches("^[a-zA-Z0-9]*$");
    }

    /**
     * Populates a map of list elements grouped by list references derived from the specified function ID.
     * Each list reference is constructed by appending "." and the item to the list reference prefix.
     *
     *  PROCEDURE NAME: Poplt_Lst_In_Curr_Function
     * @param functionId the function identifier used to fetch relevant list references
     * @param languageId the language ID used to filter localized list items
     * @return a map where each key is a listRef.item and the value is a list of label-value pairs
     */
    @Override
    public Map<String, Object> populateListsInCurrFunction(String functionId, String languageId) {
        log.info("Starting populateListsInCurrFunction for functionId={} and languageId={}", functionId, languageId);

        String listRefPrefix = functionId + "%";
        List<SmListItemLang> listItems = smListItemLangRepository.findByListRefLikeAndLanguageId(listRefPrefix, languageId);
        log.debug("Fetched {} items for functionId prefix {}", listItems.size(), listRefPrefix);

        Map<String, Object> resultMap = new HashMap<>();
        String currentListItem = " ";
        int listSrlNo = 1;

        for (SmListItemLang item : listItems) {
            String lvList = item.getListRef() + "." + item.getItem();
            log.debug("Processing list item: {}", lvList);

            if (!currentListItem.equals(lvList)) {
                currentListItem = lvList;
                listSrlNo = 1;
                clearList(resultMap, lvList);
                log.debug("Initialized new list for {}", lvList);
            }

            addListElement(resultMap, lvList, listSrlNo, item.getListElmtLabel(), item.getListElmtValue());
            listSrlNo++;
        }
        log.info("Completed populateListsInCurrFunction for functionId={}", functionId);
        return resultMap;
    }

    /**
     * Initializes an empty list for the specified list reference in the result map.
     *
     * @param resultMap the result map being populated
     * @param listRef   the list reference to initialize
     */
    private void clearList(Map<String, Object> resultMap, String listRef) {
        resultMap.put(listRef, new ArrayList<String>());
    }

    /**
     * Adds a formatted label-value string to the list associated with the list reference in the result map.
     *
     * @param resultMap the result map being populated
     * @param listRef   the list reference key
     * @param listSrlNo the current serial number (not used directly in output)
     * @param label     the label to include
     * @param value     the value to include
     */
    private void addListElement(Map<String, Object> resultMap, String listRef, int listSrlNo, String label, String value) {
        List<String> list = (List<String>) resultMap.computeIfAbsent(listRef, k -> new ArrayList<String>());
        String element = "Label: " + label + ", Value: " + value;
        list.add(element);
    }

    /**
     * Builds a dynamic SQL query for retrieving specimen information based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_DIFF_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from multiple tables
     * (such as `rl_diff_result_hdr`, `rl_diff_ref_hdr`, `rl_test_code`, `rl_request_header`, and `rl_test_result`)
     * based on various input parameters. The method also includes conditional logic for filtering results based on
     * the access type, workgroup code, and priority. The constructed `WHERE` clause is then set as a block property
     * for further use.
     *
     * The query construction considers different access types (`'SA'`, `'SS'`, `'AS'`, `'AA'`), and applies filters
     * for specimen status, cancellation status, section code, and perform site code. If a workgroup code is provided,
     * it further refines the query to include specimen data related to the specified workgroup.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               location access type, user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildDiffQuery(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String locAccessType = specimenListRequestDto.getLocationAccess();
        String userId = specimenListRequestDto.getUserId();
        String ndPerformSite = specimenListRequestDto.getPerformSiteCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        log.info("Starting buildDiffQuery; facilityId={}, sectionCode={}, locAccessType={}, userId={}",
                facilityId, sectionCode, locAccessType, userId);

        StringBuilder whereTxt = new StringBuilder()
                .append(" specimen_no in (")
                .append(" select a.specimen_no")
                .append(" from rl_diff_result_hdr a, rl_diff_ref_hdr b, rl_test_code c, rl_request_header d")
                .append(" where a.operating_facility_id = '").append(facilityId).append("'")
                .append(" and nvl(a.status, 'N') != 'R'")
                .append(" and nvl(a.cancelled_yn, 'N') = 'N'")
                .append(" and a.specimen_no = d.specimen_no")
                .append(" and c.test_code = b.diff_test_code")
                .append(" and c.section_code = '").append(sectionCode).append("'")
                .append(" and nvl(d.perform_site_code, '!!!!') = decode('").append(locAccessType).append("','SA','")
                .append(ndPerformSite).append("','SS','").append(ndPerformSite).append("')")
                .append(" UNION ")
                .append(" select a.specimen_no")
                .append(" from rl_diff_result_hdr a, rl_diff_ref_hdr b, rl_test_code c, rl_request_header d")
                .append(" where a.operating_facility_id = '").append(facilityId).append("'")
                .append(" and nvl(a.status, 'N') != 'R'")
                .append(" and nvl(a.cancelled_yn, 'N') = 'N'")
                .append(" and a.specimen_no = d.specimen_no")
                .append(" and c.test_code = b.diff_test_code")
                .append(" and c.section_code = '").append(sectionCode).append("'")
                .append(" and '").append(locAccessType).append("' = 'AS'")
                .append(" and nvl(perform_site_code, '!!!!') IN (")
                .append(" SELECT SITE_CODE FROM RL_USER_DEPT_SITES")
                .append(" WHERE OPERATING_FACILITY_ID = '").append(facilityId).append("'")
                .append(" AND USER_ID = USER")
                .append(" AND SECTION_CODE = '").append(sectionCode).append("')")
                .append(" and nvl(perform_site_code, '!') = nvl('").append(ndPerformSite).append("', nvl(perform_site_code, '!'))")
                .append(" UNION ")
                .append(" select a.specimen_no")
                .append(" from rl_diff_result_hdr a, rl_diff_ref_hdr b, rl_test_code c, rl_request_header d")
                .append(" where a.operating_facility_id = '").append(facilityId).append("'")
                .append(" and nvl(a.status, 'N') != 'R'")
                .append(" and nvl(a.cancelled_yn, 'N') = 'N'")
                .append(" and a.specimen_no = d.specimen_no")
                .append(" and c.test_code = b.diff_test_code")
                .append(" and c.section_code = '").append(sectionCode).append("'")
                .append(" and '").append(locAccessType).append("' = 'AA'")
                .append(" and nvl(perform_site_code, '!') = nvl('").append(ndPerformSite).append("', nvl(perform_site_code, '!'))")
                .append(")")
                .append(" and operating_facility_id = '").append(facilityId).append("'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            whereTxt.append(" and specimen_no in (")
                    .append(" select a.specimen_no")
                    .append(" from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.cancelled_yn, 'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !Variables.A.equals(ndPriority)) {
            whereTxt.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed Diff query WHERE clause:\n{}", whereTxt);

        try {
            formPropertyHandlerService.setBlockProperty(
                    Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereTxt.toString());
            log.info("Diff query WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildDiffQuery while setting Diff query WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL query for retrieving specimen information based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_RES_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from the `rl_outstanding_work` table,
     * filtering the results based on the provided facility ID, section code, location access type, workgroup code, and priority.
     * It also checks for cancellations and ensures that the specimen is not already reviewed by technicians or classified as abnormal or normal.
     * The constructed query includes conditions for filtering based on the perform site code and urgent indicator.
     *
     * Additionally, the query refines the result set further by considering the workgroup code if it is provided. It ensures that the specimens
     * belong to the correct workgroup and are not cancelled. The constructed `WHERE` clause is then set as a block property
     * for further use by the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               location access type, user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildResQuery(SpecimenListRequestDto specimenListRequestDto) {

        String pFacilityId = specimenListRequestDto.getFacilityId();
        String pSectionCode = specimenListRequestDto.getSectionCode();
        String pLocAccessType = specimenListRequestDto.getLocationAccess();
        String userId = specimenListRequestDto.getUserId();
        String ndPerformSite = specimenListRequestDto.getPerformSiteCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        log.info("Starting buildResQuery; facilityId={}, sectionCode={}, locAccessType={}, userId={}",
                pFacilityId, pSectionCode, pLocAccessType, userId);

        StringBuilder lWhereTxt = new StringBuilder()
                .append(" specimen_no in ( ")
                .append(" select /*+ INDEX(rl_outstanding_work rl_outstanding_work_i1) */ specimen_no ")
                .append(" from rl_outstanding_work ")
                .append(" where operating_facility_id = '").append(pFacilityId).append("' ")
                .append(" and specimen_no not in ( ")
                .append(" select specimen_no from rl_technician_review where operating_facility_id = '").append(pFacilityId).append("' ")
                .append(" union ")
                .append(" select specimen_no from rl_abnormal_review where operating_facility_id = '").append(pFacilityId).append("' ")
                .append(" union ")
                .append(" select specimen_no from rl_normal_review where operating_facility_id = '").append(pFacilityId).append("' ")
                .append(" ) ")
                .append(" and section_code = '").append(pSectionCode).append("' ");

        String performSiteCondition;
        if (Variables.SA.equals(pLocAccessType) || Variables.SS.equals(pLocAccessType)) {
            performSiteCondition = ndPerformSite != null ? ndPerformSite : "!!!!";
        } else {
            performSiteCondition = ndPerformSite != null ? ndPerformSite : "!!!!";
        }

        lWhereTxt.append(" and nvl(perform_site_code,'!!!!') = '")
                .append(performSiteCondition)
                .append("' ")
                .append(" ) and operating_facility_id = '").append(pFacilityId).append("' ");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            lWhereTxt.append(" and specimen_no in ( ")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b ")
                    .append(" where a.patient_id = rl_request_header.patient_id ")
                    .append(" and a.specimen_no = rl_request_header.specimen_no ")
                    .append(" and b.test_code = a.test_code ")
                    .append(" and nvl(a.CANCELLED_YN,'N') <> 'Y' ")
                    .append(" and a.operating_facility_id = '").append(pFacilityId).append("' ")
                    .append(" and a.operating_facility_id = b.operating_facility_id ")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("' ")
                    .append(" ) ");
        }

        if (!Variables.A.equals(ndPriority)) {
            lWhereTxt.append(" and URGENT_INDICATOR = '").append(ndPriority).append("' ");
        }

        lWhereTxt.append(" and nvl(CANCELLED_YN,'N') <> 'Y' ");

        log.debug("Constructed Res query WHERE clause:\n{}", lWhereTxt);

        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId,
                    Variables.ITEM_NAME, lWhereTxt);
            log.info("Res query WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildResQuery while setting Res query WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL query for retrieving technician review data based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_TECH_REVIEW_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from the `rl_technician_review` table,
     * filtering the results based on the provided facility ID, section code, location access type, user ID, workgroup code, and priority.
     * It handles different conditions for the `perform_site_code` based on the location access type, including 'SA', 'SS', 'AS', and 'AA'.
     * The query ensures that the technician reviews meet the required conditions and are not cancelled.
     *
     * The constructed query is designed to handle different access scenarios, such as technician reviews based on user site access,
     * and incorporates workgroup code and priority filters if provided. The final query `WHERE` clause is then set as a block property
     * for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               location access type, user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildTechReviewQuery(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String locAccessType = specimenListRequestDto.getLocationAccess();
        String userId = specimenListRequestDto.getUserId();
        String ndPerformSite = specimenListRequestDto.getPerformSiteCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        log.info("Starting buildTechReviewQuery; facilityId={}, sectionCode={}, locAccessType={}, userId={}",
                facilityId, sectionCode, locAccessType, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append("specimen_no in (")
                .append("select specimen_no from rl_technician_review ")
                .append("where operating_facility_id = '").append(facilityId).append("' ")
                .append("and section_code = '").append(sectionCode).append("' ")
                .append("and nvl(perform_site_code,'!!!!') = ")
                .append("decode('").append(locAccessType).append("','SA','").append(ndPerformSite).append("','SS','").append(ndPerformSite).append("') ")

                .append("union ")

                .append("select specimen_no from rl_technician_review ")
                .append("where operating_facility_id = '").append(facilityId).append("' ")
                .append("and section_code = '").append(sectionCode).append("' ")
                .append("and '").append(locAccessType).append("' = 'AS' ")
                .append("and nvl(perform_site_code,'!!!!') in ( ")
                .append("select site_code from rl_user_dept_sites ")
                .append("where operating_facility_id = '").append(facilityId).append("' ")
                .append("and user_id = '").append(userId).append("' ")
                .append("and section_code = '").append(sectionCode).append("') ")

                .append("and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite).append("', nvl(perform_site_code,'!')) ")

                .append("union ")

                .append("select specimen_no from rl_technician_review ")
                .append("where operating_facility_id = '").append(facilityId).append("' ")
                .append("and section_code = '").append(sectionCode).append("' ")
                .append("and '").append(locAccessType).append("' = 'AA' ")
                .append("and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite).append("', nvl(perform_site_code,'!')) ")
                .append(") ");

        whereClause.append("and operating_facility_id = '").append(facilityId).append("' ");
        whereClause.append("and nvl(CANCELLED_YN,'N') <> 'Y' ");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            whereClause.append("and specimen_no in ( ")
                    .append("select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b ")
                    .append("where a.patient_id = rl_request_header.patient_id ")
                    .append("and a.specimen_no = rl_request_header.specimen_no ")
                    .append("and b.test_code = a.test_code ")
                    .append("and nvl(a.CANCELLED_YN,'N') <> 'Y' ")
                    .append("and a.operating_facility_id = '").append(facilityId).append("' ")
                    .append("and a.operating_facility_id = b.operating_facility_id ")
                    .append("and b.outst_work_group_code = '").append(ndWorkgroupCode).append("' ")
                    .append(") ");
        }

        if (!Variables.A.equals(ndPriority)) {
            whereClause.append("and URGENT_INDICATOR = '").append(ndPriority).append("' ");
        }

        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("Technician review query WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildTechReviewQuery while setting Technician review query WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving abnormal review data based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_ABNR_REVIEW_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from the `rl_abnormal_review` table,
     * filtering the results based on the provided facility ID, section code, location access type, user ID, workgroup code, and priority.
     * It handles different conditions for the `perform_site_code` based on the location access type, including 'SA', 'SS', 'AS', and 'AA'.
     * The query ensures that only relevant records are retrieved, excluding cancelled records.
     *
     * The constructed query is designed to handle different access scenarios, such as abnormal reviews based on user site access,
     * and incorporates workgroup code and priority filters if provided. The final query `WHERE` clause is then set as a block property
     * for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               location access type, user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildAbnrReviewWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String locAccessType = specimenListRequestDto.getLocationAccess();
        String userId = specimenListRequestDto.getUserId();
        String ndPerformSite = specimenListRequestDto.getPerformSiteCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        log.info("Starting buildAbnrReviewWhereClause; facilityId={}, sectionCode={}, locAccessType={}, userId={}",
                facilityId, sectionCode, locAccessType, userId);

        StringBuilder whereClause = new StringBuilder();
        whereClause.append(" specimen_no in (")
                .append(" select specimen_no from rl_abnormal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and nvl(perform_site_code,'!!!!') = decode('").append(locAccessType)
                .append("','SA','").append(ndPerformSite).append("','SS','").append(ndPerformSite).append("')")

                .append(" union ")
                .append(" select specimen_no from rl_abnormal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and '").append(locAccessType).append("' = 'AS'")
                .append(" and nvl(perform_site_code,'!!!!') in (")
                .append(" select site_code from rl_user_dept_sites")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and user_id = user")
                .append(" and section_code = '").append(sectionCode).append("')")
                .append(" and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite)
                .append("', nvl(perform_site_code,'!'))")

                .append(" union ")
                .append(" select specimen_no from rl_abnormal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and '").append(locAccessType).append("' = 'AA'")
                .append(" and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite)
                .append("', nvl(perform_site_code,'!'))")
                .append(")")
                .append(" and operating_facility_id = '").append(facilityId).append("'")
                .append(" and nvl(CANCELLED_YN,'N') <> 'Y'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN,'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed AbnrReview WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("AbnrReview WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildAbnrReviewWhereClause while setting AbnrReview WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving normal review data based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_NORM_REVIEW_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from the `rl_normal_review` table,
     * filtering the results based on the provided facility ID, section code, location access type, user ID, workgroup code, and priority.
     * It handles different conditions for the `perform_site_code` based on the location access type, including 'SA', 'SS', 'AS', and 'AA'.
     * The query ensures that only relevant records are retrieved, excluding cancelled records.
     *
     * The constructed query is designed to handle different access scenarios, such as normal reviews based on user site access,
     * and incorporates workgroup code and priority filters if provided. The final query `WHERE` clause is then set as a block property
     * for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               location access type, user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildNormReviewWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String userId = specimenListRequestDto.getUserId();
        String locAccessType = specimenListRequestDto.getLocationAccess();
        String ndPerformSite = specimenListRequestDto.getPerformSiteCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in (")
                .append(" select specimen_no from rl_normal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and nvl(perform_site_code,'!!!!') = decode('").append(locAccessType)
                .append("','SA','").append(ndPerformSite).append("','SS','").append(ndPerformSite).append("')")

                .append(" union ")
                .append(" select specimen_no from rl_normal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and '").append(locAccessType).append("' = 'AS'")
                .append(" and nvl(perform_site_code,'!!!!') in (")
                .append(" select site_code from rl_user_dept_sites")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and user_id = user")
                .append(" and section_code = '").append(sectionCode).append("')")
                .append(" and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite)
                .append("', nvl(perform_site_code,'!'))")

                .append(" union ")
                .append(" select specimen_no from rl_normal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and '").append(locAccessType).append("' = 'AA'")
                .append(" and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite)
                .append("', nvl(perform_site_code,'!'))")
                .append(")")
                .append(" and operating_facility_id = '").append(facilityId).append("'")
                .append(" and nvl(CANCELLED_YN,'N') <> 'Y'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN,'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed NormReview WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("NormReview WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildNormReviewWhereClause while setting NormReview WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving historical request task data based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_HISTO_REQTASK_QRY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from the `rl_outstanding_work` table,
     * filtering the results based on the provided facility ID, section code, user ID, workgroup code, and priority.
     * The query excludes specimens that have already been reviewed in `rl_technician_review`, `rl_abnormal_review`,
     * or `rl_normal_review` tables and ensures the specimen is related to the given section code.
     *
     * If a workgroup code is provided, the query further filters the specimens based on their association with the given workgroup code.
     * If a priority is provided, it filters the specimens by the `URGENT_INDICATOR`.
     *
     * The final query `WHERE` clause is then set as a block property for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildHistoReqTaskWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String userId = specimenListRequestDto.getUserId();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        log.info("Starting buildHistoReqTaskWhereClause; facilityId={}, sectionCode={}, userId={}",
                facilityId, sectionCode, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in (")
                .append(" select specimen_no from rl_outstanding_work")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" and specimen_no not in (")
                .append(" select specimen_no from rl_technician_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" union ")
                .append(" select specimen_no from rl_abnormal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" union ")
                .append(" select specimen_no from rl_normal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(")")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(")")
                .append(" and operating_facility_id = '").append(facilityId).append("'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            log.debug("Adding workgroup filter: ndWorkgroupCode={}", ndWorkgroupCode);
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN,'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            log.debug("Adding priority filter: ndPriority={}", ndPriority);
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed HistoReqTask WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("HistoReqTask WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildHistoReqTaskWhereClause while setting HistoReqTask WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving histological sample details based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_HISTO_SAMDTLS_QRY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen data from the `rl_outstanding_work` and `rl_sample_details` tables,
     * filtering the results based on the provided facility ID, section code, user ID, workgroup code, and priority.
     * The query excludes specimens that have already been reviewed in the `rl_technician_review`, `rl_abnormal_review`,
     * or `rl_normal_review` tables and ensures the specimen is related to the given section code.
     *
     * If a workgroup code is provided, the query further filters the specimens based on their association with the given workgroup code.
     * If a priority is provided, it filters the specimens by the `URGENT_INDICATOR`.
     *
     * The final query `WHERE` clause is then set as a block property for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildHistoSampleDetailsWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String userId = specimenListRequestDto.getUserId();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();

        log.info("Starting buildHistoSampleDetailsWhereClause; facilityId={}, sectionCode={}, userId={}",
                facilityId, sectionCode, userId);
        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in (")
                .append(" select a.specimen_no")
                .append(" from rl_outstanding_work a, rl_sample_details b")
                .append(" where a.operating_facility_id = '").append(facilityId).append("'")
                .append(" and a.specimen_no = b.specimen_no")
                .append(" and a.specimen_no not in (")
                .append(" select specimen_no from rl_technician_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" union ")
                .append(" select specimen_no from rl_abnormal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(" union ")
                .append(" select specimen_no from rl_normal_review")
                .append(" where operating_facility_id = '").append(facilityId).append("'")
                .append(")")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(")")
                .append(" and operating_facility_id = '").append(facilityId).append("'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            log.debug("Adding workgroup filter: ndWorkgroupCode={}", ndWorkgroupCode);
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN, 'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            log.debug("Adding priority filter: ndPriority={}", ndPriority);
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed HistoSampleDetails WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("HistoSampleDetails WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildHistoSampleDetailsWhereClause while setting HistoSampleDetails WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving histological sample task details based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_HISTO_PERTASK_QRY
     * This method constructs a `WHERE` clause for a SQL query to retrieve specimen task data from the `rl_sample_task_dtl` and `rl_outstanding_work` tables,
     * filtering the results based on the provided facility ID, section code, user ID, workgroup code, and priority.
     * The query ensures that the specimen is associated with the given facility and section code.
     *
     * If a workgroup code is provided, the query further filters the specimens based on their association with the given workgroup code.
     * If a priority is provided, it filters the specimens by the `URGENT_INDICATOR`.
     *
     * The final query `WHERE` clause is then set as a block property for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildHistoPerTaskWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();
        String userId = specimenListRequestDto.getUserId();

        log.info("Starting buildHistoPerTaskWhereClause; facilityId={}, sectionCode={}, userId={}",
                facilityId, sectionCode, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in (")
                .append(" select a.specimen_no")
                .append(" from rl_sample_task_dtl a, rl_outstanding_work b")
                .append(" where a.specimen_no = b.specimen_no")
                .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                .append(" and a.operating_facility_id = b.operating_facility_id")
                .append(")")
                .append(" and section_code = '").append(sectionCode).append("'")
                .append(" and operating_facility_id = '").append(facilityId).append("'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            log.debug("Adding workgroup filter: ndWorkgroupCode={}", ndWorkgroupCode);
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN, 'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            log.debug("Adding priority filter: ndPriority={}", ndPriority);
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed HistoPerTask WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("HistoPerTask WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildHistoPerTaskWhereClause while setting HistoPerTask WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving histological gross sample details based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_HISTO_GROSS_QRY
     * This method constructs a `WHERE` clause for a SQL query to retrieve histological sample data from the `rl_outstanding_work` and `rl_sample_details` tables,
     * filtering the results based on the provided facility ID, section code, user ID, workgroup code, and priority.
     * The query ensures that the specimen is associated with the given facility, section code, and does not have certain sample indicators.
     *
     * If a workgroup code is provided, the query further filters the specimens based on their association with the given workgroup code.
     * If a priority is provided, it filters the specimens by the `URGENT_INDICATOR`.
     *
     * The final query `WHERE` clause is then set as a block property for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, section code,
     *                               user ID, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildHistoGrossWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();
        String userId = specimenListRequestDto.getUserId();

        log.info("Starting buildHistoGrossWhereClause; facilityId={}, sectionCode={}, userId={}",
                facilityId, sectionCode, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in (")
                .append(" select a.specimen_no")
                .append(" from rl_outstanding_work a, rl_sample_details b")
                .append(" where a.operating_facility_id = '").append(facilityId).append("'")
                .append(" and a.specimen_no = b.specimen_no")
                .append(" and nvl(b.sample_indicator, 'SA') not in ('NA','FL')")
                .append(" and a.specimen_no not in (")
                .append(" select specimen_no from rl_technician_review where operating_facility_id = '").append(facilityId).append("'")
                .append(" union ")
                .append(" select specimen_no from rl_abnormal_review where operating_facility_id = '").append(facilityId).append("'")
                .append(" union ")
                .append(" select specimen_no from rl_normal_review where operating_facility_id = '").append(facilityId).append("'")
                .append(")")
                .append(" and b.section_code = '").append(sectionCode).append("'")
                .append(")")
                .append(" and operating_facility_id = '").append(facilityId).append("'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            log.debug("Adding workgroup filter: ndWorkgroupCode={}", ndWorkgroupCode);
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN, 'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            log.debug("Adding priority filter: ndPriority={}", ndPriority);
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed HistoGross WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("HistoGross WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildHistoGrossWhereClause while setting HistoGross WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL `WHERE` clause for retrieving malaria-related sample details based on the provided {@link SpecimenListRequestDto}.
     *  PROCEDURE NAME: SET_MAL_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve malaria-related sample data from the `RL_OUTSTANDING_WORK`,
     * `RL_TEST_RESULT`, and `RL_REQUEST_DETAIL` tables, filtering the results based on the provided facility ID, malaria test code,
     * MPC test code, workgroup code, and priority.
     * The query ensures that the specimen is associated with the given facility, and meets the criteria for both the malaria and MPC tests.
     * It also supports additional filtering based on workgroup code and priority.
     * The final query `WHERE` clause is then set as a block property for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing data such as facility ID, malaria test code,
     *                               MPC test code, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildMalariaWhereClause(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String malariaTestCode = specimenListRequestDto.getMalariaTestCode();
        String mpcTestCode = specimenListRequestDto.getMpcTestCode();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();
        String ndPriority = specimenListRequestDto.getPriority();
        String userId = specimenListRequestDto.getUserId();

        log.info("Starting buildMalariaWhereClause; facilityId={}, malariaTestCode={}, mpcTestCode={}, userId={}",
                facilityId, malariaTestCode, mpcTestCode, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in (")
                .append(" SELECT A.specimen_no")
                .append(" FROM RL_OUTSTANDING_WORK A")
                .append(" WHERE A.operating_facility_id = '").append(facilityId).append("'")
                .append(" AND A.specimen_no IN (")
                .append("     SELECT specimen_no")
                .append("     FROM RL_TEST_RESULT")
                .append("     WHERE specimen_no = A.specimen_no")
                .append("     AND operating_facility_id = '").append(facilityId).append("'")
                .append("     AND test_code = '").append(mpcTestCode).append("'")
                .append("     AND NVL(status, 'O') IN ('O', 'H')")
                .append(" )")
                .append(" AND A.specimen_no IN (")
                .append("     SELECT specimen_no")
                .append("     FROM RL_REQUEST_DETAIL")
                .append("     WHERE specimen_no = A.specimen_no")
                .append("     AND operating_facility_id = '").append(facilityId).append("'")
                .append("     AND test_code = '").append(malariaTestCode).append("'")
                .append("     AND NVL(result_status, 'O') IN ('O', 'H')")
                .append(" ))")
                .append(" AND operating_facility_id = '").append(facilityId).append("'");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            log.debug("Adding workgroup filter: ndWorkgroupCode={}", ndWorkgroupCode);
            whereClause.append(" and specimen_no in (")
                    .append(" select a.specimen_no")
                    .append(" from rl_test_result a, rl_outst_work_group_dtl b")
                    .append(" where a.patient_id = rl_request_header.patient_id")
                    .append(" and a.specimen_no = rl_request_header.specimen_no")
                    .append(" and b.test_code = a.test_code")
                    .append(" and nvl(a.CANCELLED_YN, 'N') <> 'Y'")
                    .append(" and a.operating_facility_id = '").append(facilityId).append("'")
                    .append(" and a.operating_facility_id = b.operating_facility_id")
                    .append(" and b.outst_work_group_code = '").append(ndWorkgroupCode).append("')");
        }

        if (ndPriority != null && !ndPriority.equals(Variables.A)) {
            log.debug("Adding priority filter: ndPriority={}", ndPriority);
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("'");
        }

        log.debug("Constructed Malaria WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("Malaria WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildMalariaWhereClause while setting Malaria WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL query `WHERE` clause for retrieving reticulation-related sample details
     * based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_RET_QUERY
     * This method constructs a `WHERE` clause for a SQL query to retrieve reticulation-related sample data from
     * multiple tables (`RL_RETIC_RESULT_HDR`, `RL_RETIC_REF_HDR`, `RL_TEST_CODE`, `RL_REQUEST_HEADER`, `RL_USER_DEPT_SITES`),
     * filtering the results based on the provided facility ID, location access type, section code, workgroup code, and priority.
     *
     * The query considers various conditions including access types, workgroup filtering, and priority.
     * It uses UNION to combine results based on different access types ('SA', 'SS', 'AS', 'AA') and checks for corresponding
     * perform site codes based on user or facility-specific information.
     *
     * The final `WHERE` clause is set as a block property for further use in the application.
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing details such as facility ID, location access type,
     *                               section code, perform site code, workgroup code, and priority to construct the query.
     */
    @Override
    public void buildReticQuery(SpecimenListRequestDto specimenListRequestDto) {

        String pFacilityId = specimenListRequestDto.getFacilityId();
        String pLocAccessType = specimenListRequestDto.getLocationAccess();
        String pSectionCode = specimenListRequestDto.getSectionCode();
        String ndPerformSite = specimenListRequestDto.getPerformSiteCode();
        String ndPriority = specimenListRequestDto.getPriority();
        String userId = specimenListRequestDto.getUserId();
        String ndWorkgroupCode = specimenListRequestDto.getWorkGroupCode();

        log.info("Starting buildReticQuery; pFacilityId={}, pSectionCode={}, pLocAccessType={}, userId={}",
                pFacilityId, pSectionCode, pLocAccessType, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append(" specimen_no in ( ")
                .append("select a.specimen_no ")
                .append("from rl_retic_result_hdr a, rl_retic_ref_hdr b, rl_test_code c, rl_request_header d ")
                .append("where a.operating_facility_id = '").append(pFacilityId).append("' ")
                .append("and a.operating_facility_id = d.operating_facility_id ")
                .append("and a.specimen_no = d.specimen_no ")
                .append("and c.test_code = b.retic_test_code ")
                .append("and c.section_code = '").append(pSectionCode).append("' ")
                .append("and nvl(d.perform_site_code,'!!!!') = decode('").append(pLocAccessType).append("','SA','")
                .append(ndPerformSite).append("','SS','").append(ndPerformSite).append("') ")

                .append("UNION ")

                .append("select a.specimen_no ")
                .append("from rl_retic_result_hdr a, rl_retic_ref_hdr b, rl_test_code c, rl_request_header d ")
                .append("where a.operating_facility_id = '").append(pFacilityId).append("' ")
                .append("and a.operating_facility_id = d.operating_facility_id ")
                .append("and a.specimen_no = d.specimen_no ")
                .append("and c.test_code = b.retic_test_code ")
                .append("and c.section_code = '").append(pSectionCode).append("' ")
                .append("and '").append(pLocAccessType).append("' = 'AS' ")
                .append("and nvl(perform_site_code,'!!!!') IN ( ")
                .append("SELECT SITE_CODE FROM RL_USER_DEPT_SITES ")
                .append("WHERE OPERATING_FACILITY_ID = '").append(pFacilityId).append("' ")
                .append("AND USER_ID = USER ")
                .append("AND SECTION_CODE = '").append(pSectionCode).append("' ")
                .append(") ")
                .append("and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite).append("', nvl(perform_site_code,'!')) ")

                .append("UNION ")

                .append("select a.specimen_no ")
                .append("from rl_retic_result_hdr a, rl_retic_ref_hdr b, rl_test_code c, rl_request_header d ")
                .append("where a.operating_facility_id = '").append(pFacilityId).append("' ")
                .append("and a.operating_facility_id = d.operating_facility_id ")
                .append("and a.specimen_no = d.specimen_no ")
                .append("and c.test_code = b.retic_test_code ")
                .append("and c.section_code = '").append(pSectionCode).append("' ")
                .append("and '").append(pLocAccessType).append("' = 'AA' ")
                .append("and nvl(perform_site_code,'!') = nvl('").append(ndPerformSite).append("', nvl(perform_site_code,'!')) ")
                .append(") ")

                .append("and operating_facility_id = '").append(pFacilityId).append("' ");

        if (ndWorkgroupCode != null && !ndWorkgroupCode.isEmpty()) {
            log.debug("Adding workgroup filter: ndWorkgroupCode={}", ndWorkgroupCode);
            whereClause.append(" and specimen_no in ( ")
                    .append("select a.specimen_no from rl_test_result a, rl_outst_work_group_dtl b ")
                    .append("where a.patient_id = rl_request_header.patient_id ")
                    .append("and a.specimen_no = rl_request_header.specimen_no ")
                    .append("and b.test_code = a.test_code ")
                    .append("and nvl(a.CANCELLED_YN,'N') <> 'Y' ")
                    .append("and a.operating_facility_id = '").append(pFacilityId).append("' ")
                    .append("and a.operating_facility_id = b.operating_facility_id ")
                    .append("and b.outst_work_group_code = '").append(ndWorkgroupCode).append("' ")
                    .append(") ");
        }

        if (!Variables.A.equals(ndPriority)) {
            log.debug("Adding priority filter: ndPriority={}", ndPriority);
            whereClause.append(" and URGENT_INDICATOR = '").append(ndPriority).append("' ");
        }

        log.debug("Constructed Retic WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("Retic WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Exception in buildReticQuery while setting Retic WHERE clause in Redis for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    /**
     * Builds a dynamic SQL query `WHERE` clause for retrieving process sheet-related specimen details
     * based on the provided {@link SpecimenListRequestDto}.
     * PROCEDURE NAME: SET_PROCESS_SHEET_QRY
     * This method constructs a `WHERE` clause for a SQL query to retrieve process sheet-related specimen data
     * from the `RL_REQUEST_HEADER` and `RL_OUTSTANDING_WORK` tables. The query is filtered based on the provided
     * facility ID, location access type, section code, perform site code, and priority.
     *
     * The query considers various conditions, including the location access type (`'SA'`, `'SS'`, `'AS'`, `'AA'`)
     * and ensures that the perform site code matches the expected value based on the location access type. Additionally,
     * the query applies a priority filter if the priority is not equal to the constant value in `Variables.A`.
     *
     * The final `WHERE` clause is set as a block property for further use in the application.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing details such as facility ID, location access type,
     *                               section code, perform site code, and priority to construct the query.
     */
    @Override
    public void buildProcessSheetQuery(SpecimenListRequestDto specimenListRequestDto) {

        String facilityId = specimenListRequestDto.getFacilityId();
        String locAccessType = specimenListRequestDto.getLocationAccess();
        String sectionCode = specimenListRequestDto.getSectionCode();
        String performSite = specimenListRequestDto.getPerformSiteCode();
        String priority = specimenListRequestDto.getPriority();
        String userId = specimenListRequestDto.getUserId();

        log.info("Starting buildProcessSheetQuery; facilityId={}, locAccessType={}, sectionCode={}, userId={}",
                facilityId, locAccessType, sectionCode, userId);

        StringBuilder whereClause = new StringBuilder();

        whereClause.append("specimen_no IN (")
                .append("SELECT specimen_no FROM rl_request_header WHERE ")
                .append("specimen_no IN (")
                .append("SELECT specimen_no FROM rl_outstanding_work ")
                .append("WHERE operating_facility_id = '").append(facilityId).append("') ")
                .append("AND operating_facility_id = '").append(facilityId).append("' ")
                .append("AND section_code = '").append(sectionCode).append("' ")
                .append("AND NVL(perform_site_code, '!!!!') = ")
                .append("CASE '").append(locAccessType).append("' ")
                .append("WHEN 'SA' THEN '").append(performSite).append("' ")
                .append("WHEN 'SS' THEN '").append(performSite).append("' ")
                .append("END ")

                .append("UNION ")

                .append("SELECT specimen_no FROM rl_request_header WHERE ")
                .append("specimen_no IN (")
                .append("SELECT specimen_no FROM rl_outstanding_work ")
                .append("WHERE operating_facility_id = '").append(facilityId).append("') ")
                .append("AND operating_facility_id = '").append(facilityId).append("' ")
                .append("AND section_code = '").append(sectionCode).append("' ")
                .append("AND '").append(locAccessType).append("' = 'AS' ")
                .append("AND NVL(perform_site_code, '!!!!') IN (")
                .append("SELECT SITE_CODE FROM RL_USER_DEPT_SITES ")
                .append("WHERE OPERATING_FACILITY_ID = '").append(facilityId).append("' ")
                .append("AND USER_ID = USER ")
                .append("AND SECTION_CODE = '").append(sectionCode).append("') ")
                .append("AND NVL(perform_site_code, '!') = NVL('").append(performSite).append("', NVL(perform_site_code, '!')) ")

                .append("UNION ")

                .append("SELECT specimen_no FROM rl_request_header WHERE ")
                .append("specimen_no IN (")
                .append("SELECT specimen_no FROM rl_outstanding_work ")
                .append("WHERE operating_facility_id = '").append(facilityId).append("') ")
                .append("AND operating_facility_id = '").append(facilityId).append("' ")
                .append("AND section_code = '").append(sectionCode).append("' ")
                .append("AND '").append(locAccessType).append("' = 'AA' ")
                .append("AND NVL(perform_site_code, '!') = NVL('").append(performSite).append("', NVL(perform_site_code, '!'))")
                .append(") ")
                .append("AND operating_facility_id = '").append(facilityId).append("'");

        if (!Variables.A.equalsIgnoreCase(priority)) {
            log.debug("Adding priority filter: priority={}", priority);
            whereClause.append(" AND URGENT_INDICATOR = '").append(priority).append("'");
        }

        log.debug("Constructed Process Sheet WHERE clause:\n{}", whereClause);
        try {
            formPropertyHandlerService.setBlockProperty(Variables.FORM_NAME, Variables.BLOCK_NAME, userId, Variables.ITEM_NAME, whereClause);
            log.info("Process Sheet WHERE clause set successfully for userId={}", userId);
        } catch (Exception e) {
            log.error("Redis operation failed while setting process sheet query for userId={}", userId, e);
            throw new RedisException(HttpStatus.NOT_FOUND.toString(), "Failed to store query in Redis for userId: " + userId);
        }
    }

    @Override
    public String getErrorMessageByErrorCode(String errorCode, String languageId) {
        String errorMessage;
        try {
            errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
        } catch (Exception e) {
            log.error(
                    "Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e
            );
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }

    /**
     * Prepares and executes a query based on the function name provided in the {@link SpecimenListRequestDto}.
     * This method invokes different query-building methods depending on the specified function name
     * in the `SpecimenListRequestDto`. The supported function names correspond to specific query types
     * related to various specimen list functionalities.
     * PRE-QUERY - HeaderBlk
     * The method includes the following cases:
     * <ul>
     *     <li>"RES" - Builds a query for a 'RES' function using {@link #buildResQuery(SpecimenListRequestDto)}.</li>
     *     <li>"DIF" - Builds a query for a 'DIF' function using {@link #buildDiffQuery(SpecimenListRequestDto)}.</li>
     *     <li>"MAL" - Builds a query for a 'MAL' function using {@link #buildMalariaWhereClause(SpecimenListRequestDto)}.</li>
     *     <li>"RET" - Builds a query for a 'RET' function using {@link #buildReticQuery(SpecimenListRequestDto)}.</li>
     *     <li>"TEC" - Builds a query for a 'TEC' function using {@link #buildTechReviewQuery(SpecimenListRequestDto)}.</li>
     *     <li>"NOR" - Builds a query for a 'NOR' function using {@link #buildNormReviewWhereClause(SpecimenListRequestDto)}.</li>
     *     <li>"ABN" - Builds a query for a 'ABN' function using {@link #buildAbnrReviewWhereClause(SpecimenListRequestDto)}.</li>
     *     <li>"HSD", "HRT" - Builds a query for 'HSD' or 'HRT' functions using {@link #buildHistoReqTaskWhereClause(SpecimenListRequestDto)}.</li>
     *     <li>"HGS" - Builds a query for a 'HGS' function using {@link #buildHistoGrossWhereClause(SpecimenListRequestDto)}.</li>
     *     <li>"HPT" - Builds a query for a 'HPT' function using {@link #buildHistoPerTaskWhereClause(SpecimenListRequestDto)}.</li>
     *     <li>"PSH" - Builds a query for a 'PSH' function using {@link #buildProcessSheetQuery(SpecimenListRequestDto)}.</li>
     * </ul>
     *
     * If the provided function name does not match any supported query type, an {@link IllegalArgumentException}
     * is thrown, indicating that the query type is unsupported.
     *
     * @param specimenListRequestDto The {@link SpecimenListRequestDto} containing the function name
     *                               that determines which query-building method to invoke.
     * @throws IllegalArgumentException If the function name in the {@link SpecimenListRequestDto} is not supported.
     */
    public void preQueryHeaderBlk(SpecimenListRequestDto specimenListRequestDto) {

        switch (specimenListRequestDto.getCallingFunction()) {
            case Variables.RES:
                buildResQuery(specimenListRequestDto);
                break;
            case Variables.DIF:
                buildDiffQuery(specimenListRequestDto);
                break;
            case Variables.MAL:
                buildMalariaWhereClause(specimenListRequestDto);
                break;
            case Variables.RET:
                buildReticQuery(specimenListRequestDto);
                break;
            case Variables.FRF:
                buildTechReviewQuery(specimenListRequestDto);
                break;
            case Variables.SECOND_LEVEL_REVIEW:
                buildNormReviewWhereClause(specimenListRequestDto);
                break;
            case Variables.ABN:
                buildAbnrReviewWhereClause(specimenListRequestDto);
                break;
            case Variables.HSD, Variables.HRT:
                buildHistoReqTaskWhereClause(specimenListRequestDto);
                break;
            case Variables.HGS:
                buildHistoGrossWhereClause(specimenListRequestDto);
                break;
            case Variables.HPT:
                buildHistoPerTaskWhereClause(specimenListRequestDto);
                break;
            case Variables.PSH:
                buildProcessSheetQuery(specimenListRequestDto);
                break;
            default:
                throw new IllegalArgumentException("Unsupported query type: " + specimenListRequestDto.getCallingFunction());
        }
    }


}
