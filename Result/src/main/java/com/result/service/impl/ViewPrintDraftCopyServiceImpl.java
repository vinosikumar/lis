package com.result.service.impl;

import com.emlis.common.service.HelperService;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.DocumentDTO;
import com.result.dto.HoldTabRequestDTO;
import com.result.dto.InvestigationDTO;
import com.result.dto.LevelOneReviewSaveRequestDTO;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.model.SyProgParam;
import com.result.model.SyReportGenerateRequest;
import com.result.model.compositekeys.SyProgParamId;
import com.result.model.compositekeys.SyReportGenerateRequestId;
import com.result.repository.*;
import com.result.service.HoldAndSaveService;
import com.result.service.ViewPrintDraftCopyService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ViewPrintDraftCopyServiceImpl implements ViewPrintDraftCopyService {

    private final SmFunctionControlRepository smFunctionControlRepository;
    @Lazy
    @Autowired
    private HoldAndSaveService holdAndSaveService;
    private final RlTestResultRepository rlTestResultRepository;
    private final ReportGenerateRequestRepository reportGenerateRequestRepository;
    private final RlParamRepository rlParamRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final IpEpisodeRepository ipEpisodeRepository;
    private final IpOpenEpisodeRepository ipOpenEpisodeRepository;
    private final OnlineReportsRepository onlineReportsRepository;
    private final SyProgParamRepository syProgParamRepository;
    private final UserDeptViewResultsRepository userDeptViewResultsRepository;
    private static final String MODULE_ID = "RL";
    private static final String REPORT_ID = "RLRRSENQ";
    private final ApiService apiService;
    private final ApiEndpoints apiEndpoints;
    private final ResultReleaseServiceImpl resultReleaseService;
    private final RlReferredTestCodeRepository rlReferredTestCodeRepository;
    private final HelperService helperService;

    @Autowired
    @Lazy
    private ResultEntryServiceImpl resultEntryService;

    /**
     * Trigger: WHEN-BUTTON-PRESSED - PB_DRAFT_COPY
     * <p>
     * Generates and retrieves the draft copy of a document based on the provided request details.
     *
     * @param holdTabRequestDTO the request object containing parameters required for generating the draft copy
     * @return the document URL as a string
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the operation is interrupted
     * @throws ParseException       if parsing issues occur
     * @throws BusinessException    if an issue occurs while processing inhibit test inclusion
     */
    @Override
    public String viewPrintDraftCopyDocument(HoldTabRequestDTO holdTabRequestDTO)
            throws IOException, InterruptedException, ParseException {

        Optional<String> pReviewReport = smFunctionControlRepository.getReviewReportValue();
        String parameterReviewReport = "";
        String inhibitResponse = holdTabRequestDTO.getInhibitResponse();
        String languageId = holdTabRequestDTO.getLanguageId();
        String facilityId = holdTabRequestDTO.getFacilityId();
        String patientId = holdTabRequestDTO.getPatientId();
        String sectionCode = holdTabRequestDTO.getSectionCode();
        String userId = holdTabRequestDTO.getUser();
        String inhibitAlertResponse = holdTabRequestDTO.getInhibitResponse();

        log.debug("Calling holdAndSaveService.getStatusHold with HoldTabRequestDTO.");
        parameterReviewReport = pReviewReport.orElse("N");
        holdAndSaveService.getHoldTheSpecimen(holdTabRequestDTO, holdTabRequestDTO.getCallingFunction());

        return getDocumentUrl(DocumentDTO.builder()
                .inhibitAlertResponse(inhibitAlertResponse)
                .facilityId(facilityId)
                .patientId(patientId)
                .specimenNo(holdTabRequestDTO.getSpecimenNo())
                .userId(userId)
                .sectionCode(sectionCode)
                .languageId(languageId)
                .inhibitResponse(inhibitResponse)
                .wsNo(holdTabRequestDTO.getWorkStationNo())
                .build());
    }
    /**
     * Generates and returns the document URL for the specified document details.
     * <p>
     * This method determines whether to include inhibit tests in the report
     * and whether to generate the report as a PDF draft view, based on system control settings.
     * It validates necessary parameters and throws an exception if required conditions are not met.
     * </p>
     *
     * @param documentDTO the DocumentDTO containing information needed to generate the document URL
     * @return the URL string pointing to the generated report document
     * @throws IOException if an input or output error occurs during URL generation
     * @throws ParseException if an error occurs during parsing of data
     * @throws InterruptedException if the thread generating the document URL is interrupted
     * @throws BusinessException if inhibit tests inclusion is required but inhibitResponse is null
     */
     String getDocumentUrl(DocumentDTO documentDTO) throws IOException, ParseException, InterruptedException {
        String documentUrl = "";
        String inhibitAlertValue = "V";
        String languageId = documentDTO.getLanguageId();
        String facilityId = documentDTO.getFacilityId();
        String patientId = documentDTO.getPatientId();
        String sectionCode = documentDTO.getSectionCode();
        String userId = documentDTO.getUserId();
        String inhibitAlertResponse = documentDTO.getInhibitResponse();
        String specimenNo = documentDTO.getSpecimenNo();
        String inhibitResponse = documentDTO.getInhibitResponse();
        String workStationNumber = documentDTO.getWsNo();
        String machineName = documentDTO.getWsNo();

        Long viewDraftInPdf = smFunctionControlRepository.getViewDraftInPdf() != null
                ? smFunctionControlRepository.getViewDraftInPdf()
                : 0L;

        Long includeInhibit = smFunctionControlRepository.getInhibitTestInReport() != null
                ? smFunctionControlRepository.getInhibitTestInReport()
                : 0L;
        if (viewDraftInPdf == 0) {
            if (includeInhibit == 0) {
                documentUrl = previewResultReport(facilityId, patientId, specimenNo,
                        sectionCode, userId, inhibitAlertResponse, workStationNumber, languageId, machineName);
            } else if (includeInhibit > 0) {
                    Long lInhibitCount = rlTestResultRepository.getLInhibitCount(specimenNo);

                    if (lInhibitCount > 0 && inhibitResponse == null) {
                        log.error("Inhibit test inclusion required, but inhibitResponse is null.");
                        throw new BusinessException(HttpStatus.NOT_FOUND.value() + "",
                                "Do you want to include Inhibit tests in the report?");
                    }

                    if ("Y".equals(inhibitResponse)) {
                        inhibitAlertValue = "VY";
                    } else if ("N".equalsIgnoreCase(inhibitResponse)) {
                        inhibitAlertValue = "VN";
                    }

                    documentUrl = previewResultReport(facilityId, patientId, specimenNo,
                            sectionCode, userId, inhibitAlertValue, workStationNumber, languageId, machineName);

            }
        } else {
            documentUrl = previewResultReport(facilityId, patientId, specimenNo,
                    sectionCode, userId, inhibitAlertValue, workStationNumber, languageId, machineName);
        }
        return documentUrl;
    }

    /**
     * Procedure Name: SAVE_WITHOUT_REL_VIEW_DRAFT
     * <p>
     * Saves the level one review draft without releasing the view.
     * This method processes a LevelOneReviewSaveRequestDTO object, checks previous results,
     * updates workload status if necessary, evaluates modification indicators,
     * and finally generates and returns a document URL.
     * </p>
     *
     * @param levelOneReviewSaveRequestDTO the DTO containing all necessary details for saving the review draft
     * @return a URL string pointing to the generated document related to the review draft
     * @throws IOException if an input or output exception occurs during processing
     * @throws InterruptedException if the thread executing the method is interrupted
     * @throws ParseException if an error occurs while parsing data within the method
     */
    @Override
    public String saveWithoutRelViewDraft(LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO)
            throws IOException, InterruptedException, ParseException {
        String specimenNo = levelOneReviewSaveRequestDTO.getSpecimenNo();
        String facilityId = levelOneReviewSaveRequestDTO.getFacilityId();
        String user = levelOneReviewSaveRequestDTO.getUser();
        String sourceCode = levelOneReviewSaveRequestDTO.getSourceCode();
        String sourceType = levelOneReviewSaveRequestDTO.getSourceType();
        String workCount = levelOneReviewSaveRequestDTO.getWorkCount();
        String wsNo = levelOneReviewSaveRequestDTO.getAddedAtWsId();
        String testMethodCode = levelOneReviewSaveRequestDTO.getTestMethodCode();
        String inhibitAlertResponse = levelOneReviewSaveRequestDTO.getInhibitResponse();
        String languageId = levelOneReviewSaveRequestDTO.getLanguageId();
        String patientId = levelOneReviewSaveRequestDTO.getPatientId();
        String sectionCode = levelOneReviewSaveRequestDTO.getSectionCode();
        String inhibitResponse = levelOneReviewSaveRequestDTO.getInhibitResponse();
        String userId = levelOneReviewSaveRequestDTO.getUser();

        List<InvestigationDTO> res = levelOneReviewSaveRequestDTO.getInvestigationDetailsList();

        for (InvestigationDTO inves : res)
        {
            String status = inves.getStatus();
            String testCode = inves.getTest();
            String vStat = holdAndSaveService.checkPreviousResultYn(levelOneReviewSaveRequestDTO, inves);

            // Check and update if previous result exists
            if ("Y".equals(vStat))
            {
                resultEntryService.updateWorkloadStat(facilityId, testCode, Integer.valueOf(workCount), sourceCode,
                        sourceType, user, wsNo);
            }

            // Check for modified status
            int lCount = resultReleaseService.getRlModifyIndicator(specimenNo, facilityId);
            if (lCount > 0 && Variables.Y.equals(vStat) && Arrays.asList(Variables.R,Variables.P).contains(status))
            {
               inves.setModifiedYn(Variables.Y);
            }
            String ndtestMethodCode = rlReferredTestCodeRepository.flFindTestMethodCode(testCode, facilityId);
            if (testMethodCode == null)
            {
                levelOneReviewSaveRequestDTO.setTestMethodCode(ndtestMethodCode);
            }

        }
        return getDocumentUrl(DocumentDTO.builder()
                .inhibitAlertResponse(inhibitAlertResponse)
                .facilityId(facilityId)
                .patientId(patientId)
                .specimenNo(levelOneReviewSaveRequestDTO.getSpecimenNo())
                .userId(userId)
                .sectionCode(sectionCode)
                .languageId(languageId)
                .inhibitResponse(inhibitResponse)
                .wsNo(levelOneReviewSaveRequestDTO.getWorkStationNo())
                .build());

    }






    /**
     * Retrieves session details for a given facility ID.
     *
     * @param facilityId the ID of the facility for which session details are required
     * @return a list containing the session ID and user ID
     * @throws NullPointerException if session details are not found or improperly formatted
     * @throws ClassCastException if type conversion fails
     */
     List<String> getSessionId(String facilityId) {

        Object[] userSessionDetails = rlTestResultRepository.getSessionDetails(facilityId);
        Object[] sessionDetails = (Object[]) userSessionDetails[0];

        Long sessionId = ((BigDecimal) sessionDetails[0]).longValue();
        String userId = sessionDetails[1] != null ? sessionDetails[1].toString() : null;
        List<String> userEnvironmentDetails = new ArrayList<>();
        userEnvironmentDetails.add(sessionId.toString());
        userEnvironmentDetails.add(userId);

        return userEnvironmentDetails;
    }



    /**
     *
     * Procedure : PREVIEW_RESULT_REPORT
     *
     * Generates a preview of the result report for a given patient and specimen.
     *
     * @param facilityId         the ID of the facility
     * @param patientId          the ID of the patient
     * @param specimenNumber     the specimen number
     * @param sectionCode        the section code
     * @param userId             the user ID initiating the request
     * @param inhibitAlertValue  the inhibit alert value
     * @param wsNumber           the workstation number
     * @param languageId         the language ID
     * @param machineName        the machine name
     * @return the URL of the generated report
     * @throws IOException         if an I/O error occurs
     * @throws InterruptedException if the operation is interrupted
     * @throws ParseException      if there is an error parsing the date
     */

     String previewResultReport(String facilityId, String patientId, String specimenNumber,
                                       String sectionCode, String userId, String inhibitAlertValue,
                                       String wsNumber, String languageId, String machineName)
            throws IOException, InterruptedException, ParseException {

        List<String> sessionDetails = getSessionId(facilityId);
        String sessionId = String.valueOf(sessionDetails.get(0));
        String pgmId = "RLRRSENQ";
        String url;

        Date date = new Date(); // Example date
        String formattedDate = formatDate(date);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        SimpleDateFormat newFormat = new SimpleDateFormat("yyMMddHHmmss");
        String finalFormattedDate = newFormat.format(date);
        Date requestDate = reportGenerateRequestRepository.findMaxRequestDateByPgmIdAndSessionId(pgmId, sessionId);

        if (requestDate != null) {
            // Convert Date to LocalDateTime and add the required minutes
            LocalDateTime requestDateTime = new Timestamp(requestDate.getTime()).toLocalDateTime();
            LocalDateTime updatedRequestDateTime = requestDateTime.plus((long) (0.001 * 24 * 60), ChronoUnit.MINUTES);

            // Convert back to Date
            Date updatedRequestDate = Timestamp.valueOf(updatedRequestDateTime);

            url = insertSyBgDraftReportReview(patientId, specimenNumber, finalFormattedDate, String.valueOf(updatedRequestDate), sessionId, facilityId,
                    sectionCode, userId, inhibitAlertValue, wsNumber, languageId, machineName);
        } else {
            url = insertSyBgDraftReportReview(patientId, specimenNumber,finalFormattedDate, formattedDate, sessionId, facilityId,
                    sectionCode, userId, inhibitAlertValue, wsNumber, languageId, machineName);
        }

        return url;
    }


    public static String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        return sdf.format(date);
    }


    /**
     *
     * Procedure: INSERT_SY_BG_DRAFT_REP_PREVIEW
     *
     * Inserts a draft report review for a given patient and specimen.
     *
     * @param patientId         the ID of the patient
     * @param specimenNumber    the specimen number
     * @param formattedDate     the formatted date for the request
     * @param sessionId         the session ID
     * @param facilityId        the ID of the facility
     * @param sectionCode       the section code
     * @param userId            the user ID initiating the request
     * @param inhibitAlertValue the inhibit alert value
     * @param wsNumber          the workstation number
     * @param languageId        the language ID
     * @param machineName       the machine name
     * @return the URL of the generated report
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the operation is interrupted
     */

    @Transactional
    public String insertSyBgDraftReportReview(String patientId, String specimenNumber, String newDate, String formattedDate,
                                               String sessionId, String facilityId, String sectionCode,
                                               String userId, String inhibitAlertValue, String wsNumber,
                                               String languageId, String machineName)
            throws IOException, InterruptedException, ParseException {


        String printDischPatResultYn, printInPatientYn, printOutPatientYn, printReferralYn, printExternalYn;
        String url = "";
        String episodeType, printDestinationType, allPrintRequiredYn = "N", printDestination, mPrintRequiredYn;
        String parameterFacilityId = "QF";
        long mStatus = 1;

        // Fetch print details
        Object[] printDetailsFromRLParamForFacility = rlParamRepository.getPrintDetails(facilityId);
        Object[] printDetailsFromRlParam = rlParamRepository.getPrintDetailsWhileNoDataFound(facilityId);

        Object[] printDetails = (Object[]) printDetailsFromRLParamForFacility[0] !=null? (Object[]) printDetailsFromRLParamForFacility[0] :null;

        if (printDetails.length > 0) {
            printDischPatResultYn = printDetails[0] != null ? printDetails[0].toString() : null;
            printInPatientYn = printDetails[1] != null ? printDetails[1].toString() : null;
            printOutPatientYn = printDetails[2] != null ? printDetails[2].toString() : null;
            printReferralYn = printDetails[3] != null ? printDetails[3].toString() : null;
            printExternalYn = printDetails[4] != null ? printDetails[4].toString() : null;
        } else {
            Object[] printDetailsWhileNoDataFound = (Object[]) printDetailsFromRlParam[0] != null ? (Object[]) printDetailsFromRlParam[0] :null;
            printDischPatResultYn = printDetailsWhileNoDataFound[0] != null ? printDetailsWhileNoDataFound[0].toString() : null;
            printInPatientYn = printDetailsWhileNoDataFound[1] != null ? printDetailsWhileNoDataFound[1].toString() : null;
            printOutPatientYn = printDetailsWhileNoDataFound[2] != null ? printDetailsWhileNoDataFound[2].toString() : null;
            printReferralYn = printDetailsWhileNoDataFound[3] != null ? printDetailsWhileNoDataFound[3].toString() : null;
            printExternalYn = printDetailsWhileNoDataFound[4] != null ? printDetailsWhileNoDataFound[4].toString() : null;
        }

        // Fetch episode type details
        Map<String, Object> headerDetails = rlRequestHeaderRepository.findEpisodeType(specimenNumber, facilityId);
        episodeType = headerDetails.get("episodeType").toString();
        String sourceCode = headerDetails.get("sourceCode").toString();
        printDestinationType = headerDetails.get("sourceType").toString();
        String urgentIndicator = headerDetails.get("urgentIndicator").toString();
        printDestination = sourceCode;

        // Determine status based on episode type
        if (episodeType.equalsIgnoreCase("I") || episodeType.equalsIgnoreCase("O")) {
            String mEpisodeId = ipOpenEpisodeRepository.findOpenEpisodeId(facilityId, patientId);
            Map<String, Object> ipEpisodeDetails = ipEpisodeRepository.findCurWardCodeAndDestnTypeForPrint(facilityId, patientId, mEpisodeId);

            if (!"Y".equalsIgnoreCase(printInPatientYn)) {
                mStatus = 0;
            }

            if (ipEpisodeDetails == null) {
                if (episodeType.equalsIgnoreCase("I") && !"Y".equalsIgnoreCase(printDischPatResultYn)) {
                    mStatus = 0;
                } else if (episodeType.equalsIgnoreCase("O") && !"Y".equalsIgnoreCase(printOutPatientYn)) {
                    mStatus = 0;
                }
            }

        }

        if (episodeType.equalsIgnoreCase("R") || episodeType.equalsIgnoreCase("H") || !facilityId.equalsIgnoreCase(parameterFacilityId)) {
            if (episodeType.equalsIgnoreCase("R") && !"Y".equalsIgnoreCase(printExternalYn)) {
                mStatus = 0;
            } else if ((episodeType.equalsIgnoreCase("H") || !facilityId.equalsIgnoreCase(parameterFacilityId)) && !"Y".equalsIgnoreCase(printReferralYn)) {
                mStatus = 0;
            }
        }

        // Check urgent print requirement
        String lPrintUrgentYn = rlSectionCtlRepository.getPrintUrgentYn(facilityId, sectionCode);
        if ("Y".equalsIgnoreCase(lPrintUrgentYn) && ("U".equalsIgnoreCase(urgentIndicator) || "S".equalsIgnoreCase(urgentIndicator))) {
            mStatus = 1;
        }

        // Determine printing requirements
        if (mStatus == 1) {
            allPrintRequiredYn = onlineReportsRepository.findPrintReqdYn(facilityId, printDestinationType, sourceCode);
            allPrintRequiredYn = allPrintRequiredYn != null ? allPrintRequiredYn : "N";

            mPrintRequiredYn = onlineReportsRepository.getMPrintRequiredYn(facilityId, printDestinationType, sourceCode);
            mPrintRequiredYn = mPrintRequiredYn != null ? mPrintRequiredYn : allPrintRequiredYn;
        }

        log.info("REQ_DATE received: {}", newDate);

        insertDataToSyParam(patientId, specimenNumber, newDate, sessionId, facilityId, sectionCode, userId, inhibitAlertValue, printDestination);

        // Set parameters
        setParamValue("D", null);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        // Convert String to Date
        Date date = dateFormat.parse(formattedDate);

        String trimmedMachineName = machineName.length() > 15 ? machineName.substring(0, 15) : machineName;
        insertIntoReportGenerate(facilityId, userId, trimmedMachineName, wsNumber, sessionId, date, urgentIndicator);

          if (mStatus == 1) {
            url = acceptProcedureReview(facilityId, userId, sectionCode, specimenNumber, languageId, sessionId,newDate );
            setParamValue(null, null);
        }

        return url;
    }



    public void insertDataToSyParam(String patientId, String specimenNumber, String newDate, String sessionId,
                                    String facilityId, String sectionCode, String userId,
                                    String inhibitAlertValue, String printDestination) {

        if (sessionId == null || sessionId.isBlank()) {
            throw new BusinessException(HttpStatus.NOT_FOUND.value()+"", "Session ID is required");
        }
        Long convertedSessionId = helperService.convertStringToLong(sessionId);
        syProgParamRepository.insertIfNotExists(facilityId, REPORT_ID, convertedSessionId, newDate, patientId, specimenNumber, printDestination, userId, sectionCode, YesOrNoValue.NO.getValue(), null, inhibitAlertValue);

    }


    public void insertIntoReportGenerate(String facilityId, String userId, String machineName, String wsNumber, String sessionId, Date date, String urgentIndicator){


        SyReportGenerateRequest syReportGenerateRequest = new SyReportGenerateRequest();
        syReportGenerateRequest.setId(new SyReportGenerateRequestId());

        syReportGenerateRequest.setOperatingFacilityId(facilityId);
        syReportGenerateRequest.setUserId(userId);
        syReportGenerateRequest.setMachineName(machineName);
        syReportGenerateRequest.setWsNo(wsNumber);
        syReportGenerateRequest.getId().setPgmId(REPORT_ID);
        syReportGenerateRequest.getId().setSessionId(Long.valueOf(sessionId));
        syReportGenerateRequest.setRequestDate(date);
        syReportGenerateRequest.setRegenerateRequestDate(null);
        syReportGenerateRequest.setPgmType("C");
        syReportGenerateRequest.setCmdLineArg(null);
        syReportGenerateRequest.setRequestStatus(null);
        syReportGenerateRequest.setRequestStatus(null);
        syReportGenerateRequest.setUrgentIndicator(urgentIndicator);

        reportGenerateRequestRepository.save(syReportGenerateRequest);

    }

    private void setParamValue(String param7, String param8){
        String vParam7 = param7;
        String vParam8 = param8;

    }


    /**
     * Procedure: ACCEPT_PROC_PREVIEW
     *
     * Accepts a procedure review for a given specimen and facility.
     *
     * @param facilityId    the ID of the facility
     * @param userId        the ID of the user initiating the request
     * @param sectionCode   the section code
     * @param specimenNumber the specimen number
     * @param languageId    the language ID
     * @return the URL of the accepted procedure
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the operation is interrupted
     */
     String acceptProcedureReview(String facilityId, String userId, String sectionCode,
                                         String specimenNumber, String languageId, String sessionId, String reqDate)
            throws IOException, InterruptedException {

        // Call acceptProcedure and return the URL
        String url = acceptProcedure(specimenNumber, facilityId, userId, sectionCode, languageId, sessionId, userId, reqDate);
        return url;
    }

     String acceptProcedure(String specimenNumber, String facilityId, String userName, String sectionCode, String languageId, String sessionId, String userId, String reqDate)
            throws IOException, InterruptedException {

        Object[] sessionData = userDeptViewResultsRepository.getSessionDetails()!=null?userDeptViewResultsRepository.getSessionDetails():null;

        String generateDocumentUrl;
        Map<String, Object> parameterData = new HashMap<>();

        // Add parameters to request body
        parameterData.put("session_id", sessionId);
        parameterData.put("REQ_DATE", reqDate);
        parameterData.put("USER_ID", userId);
        parameterData.put("OPERATING_FACILITY_ID", facilityId);
        parameterData.put("P_SPECIMEN_NO", specimenNumber);

        // Build URL
        String url = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
                .pathSegment("api", "documents", "generate-document")
                .queryParam("facilityId", facilityId)
                .queryParam("moduleId", MODULE_ID)
                .queryParam("reportId", REPORT_ID)
                .queryParam("userName", userName)
                .queryParam("sectionCode", sectionCode)
                .queryParam("specimenNumber", specimenNumber)
                .queryParam("languageId", languageId)
                .queryParam("destinationType", Variables.V)
                .queryParam("lNoOfCopies", 1)
                .toUriString();

        // Make a POST request with request body
        HttpResponse<String> response = apiService.makeApiCallForPost(url, parameterData);

        if (response == null || response.body() == null || response.body().trim().isEmpty()) {
            log.error("API response is empty or null for specimenNumber: {}", specimenNumber);
            throw new BusinessException(HttpStatus.NOT_FOUND.value() + "", "Failed to generate document URL.");
        }

        generateDocumentUrl = response.body();
        log.debug("Generated document URL: {}", generateDocumentUrl);

        return generateDocumentUrl;
    }



}
