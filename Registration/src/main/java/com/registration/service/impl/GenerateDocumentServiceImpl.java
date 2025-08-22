package com.registration.service.impl;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.repository.InstrumentLabelPrintRepository;
import com.registration.repository.RlDupTestInsertRepository;
import com.registration.service.GenerateDocumentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class GenerateDocumentServiceImpl implements GenerateDocumentService {
	private final InstrumentLabelPrintRepository instrumentLabelPrintRepository;
	private final RlDupTestInsertRepository rlDupTestInsertRepository;
	private static final String RLRSPCLB = "RLRSPCLB";
	private static final String RLRSPCHS = "RLRSPCHS";
	
	private final ApiService apiService;
	private final ApiEndpoints apiEndpoints;
	private final ObjectMapper objectMapper;
	/**
     * procedure : SUBMIT_TO_REPORT_SERVER
     * this method is used to submit the report to the report server to print label 
     * @param vProgramId
     * @param vNoofCopies
     * @param lModuleId
     * @param testCode
     * @param wsNo
     * @param facilityId
     * @param sectionCode
     * @param sourceType
     * @param sourceCode
     * @param userId
     * @param specimenNo
     * @param languageId
     */
    @Override
    public String submitToReportServer(String vProgramId, Integer vNoofCopies,String lModuleId, String testCode, String wsNo,
            String facilityId, String sectionCode, String sourceType, String sourceCode, String userId,
            String specimenNo,String languageId) throws IOException, InterruptedException {
        String lTestCode = null;
        String lTrxInd = null;
        String lFacilityId = null;
        Integer lNoOfCopies = 0;
        String[] locationArray = new String[2]; 
        locationArray[0] = "O";
        locationArray[1] = "B";
        String sessionId = rlDupTestInsertRepository.getSessionId();
        log.info("session id: {}",sessionId);
        Date programDate = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("ddMMyyHHmmss");
        String formattedDate = dateFormat.format(programDate).toUpperCase();
        log.info("formatted date: {}",formattedDate);
        Map<String, Object> reportParams = new HashMap<>();
        reportParams.put("P_SESSION_ID", sessionId);
        reportParams.put("P_PGM_ID", vProgramId);
        reportParams.put("PGM_DATE", formattedDate);
        reportParams.put("P_FACILITY", facilityId);
        reportParams.put("P_SPEC_TYPE_CODE", sectionCode);
        reportParams.put("P_USER_ID", userId);
        reportParams.put("P_SPECIMEN_NO", specimenNo);
        if ("RLRALILB".equals(vProgramId) || "RLRSLILB".equals(vProgramId)) {
            lTestCode = "A*";
        } else {
            lTestCode = testCode;
        }
        reportParams.put("P_TEST_CODE", lTestCode);
        reportParams.put("P_WS_NO", wsNo);
        List<Object[]> result = instrumentLabelPrintRepository.findTransactionAndFacilityBasedYn(vProgramId);

        if (result == null || result.isEmpty()) {
            lTrxInd = "N";
            lFacilityId = "";
        } else {
            try {
                Object[] firstRow = result.get(0);
                if (firstRow == null || firstRow.length == 0) {
                    lTrxInd = "N";
                    lFacilityId = "";
                } else {
                    lTrxInd = (firstRow[0] != null) ? firstRow[0].toString() : "N";
                    lFacilityId = (firstRow.length > 1 && firstRow[1] != null) ? firstRow[1].toString() : "";
                }
            } catch (IndexOutOfBoundsException e) {
                log.error("Error accessing result data: {}", e.getMessage());
                lTrxInd = "N";
                lFacilityId = "";
            }
        }
        
        if (Variables.VAR_Y.equals(lTrxInd)) {
            if (Variables.VAR_Y.equals(lFacilityId)) {
                if (RLRSPCLB.equals(vProgramId)) {
                    lNoOfCopies = Objects.requireNonNullElse(instrumentLabelPrintRepository.findNumberOfCopies(wsNo, facilityId, sectionCode,
                            sourceType, sourceCode), 1);
                    lNoOfCopies = vNoofCopies * lNoOfCopies;
                } else if (RLRSPCHS.equals(vProgramId)) {
                    lNoOfCopies = Objects.requireNonNullElse(instrumentLabelPrintRepository.findNumberOfCopiesForRLRSPCHS(wsNo, facilityId,
                            sectionCode, sourceType, sourceCode),1);
                    lNoOfCopies = vNoofCopies * lNoOfCopies;
                }
            }
        }
        // GENERATE_DOCUMENT now make an idea how we can call user service 
        String url = generateDocument(wsNo,facilityId, lModuleId, vProgramId, userId, sectionCode, specimenNo, languageId,
                "P", lNoOfCopies == 0 ? 1 : lNoOfCopies, locationArray, sessionId, reportParams);
        log.info("Print specimen Label url: {}", url);
        return url;
    }
    // write a method to call user profile and call generate document
    /**
     * 
     * @param facilityId
     * @param reportId
     * @param userName
     * @param sectionCode
     * @param specimenNumber
     * @param languageId
     * @param destinationType
     * @return
     * @throws InterruptedException
     * @throws IOException
     */
	private String generateDocument(String wsNo,String facilityId,String moduleId, String reportId, String userName, String sectionCode,
			String specimenNumber, String languageId,String destinationType,Integer lNoOfCopies,Object[] locationArray,String sessionId,Map<String,Object> requestBody) throws InterruptedException,IOException{

		String url = UriComponentsBuilder.fromUriString(apiEndpoints.getUserprofile())
				.pathSegment("api", "documents", "generate-document").queryParam("facilityId", facilityId)
				.queryParam("moduleId", moduleId)
				.queryParam("reportId", reportId).queryParam("userName", userName)
				.queryParam("sectionCode", sectionCode).queryParam("specimenNumber", specimenNumber)
				.queryParam("languageId", languageId)
				.queryParam("destinationType", destinationType)
                .queryParam("locationArray", locationArray)
                .queryParam("lNoOfCopies", lNoOfCopies)
                .queryParam("wsNo", wsNo)
                .queryParam("sessionId", sessionId)
                .toUriString();
		String json = objectMapper.writeValueAsString(requestBody);
		HttpResponse<String> response=apiService.makeApiCallForPost(url, json);
		if (response.statusCode() == 200) {
            log.debug("API call successful. Response body: {}", response.body());
            return response.body();
        }
        log.error("API call failed. Response body: {}", response.body());
		return null;
	}
    /**
     * procedure : SUBMIT_TO_REP_SERVER_REQ_SLIP
     * this method is used to submit the report to the report server to print request slip
     */
    public String submitToReportServerReqSlip(String vProgramId,String wsNo,String facilityId,String sectionCode,String languageId,String userId,String specimenNo) throws IOException, InterruptedException
    {
        String[] locationArray=new String[2];
        locationArray[0]="O";
        String sessionId=rlDupTestInsertRepository.getSessionId();
        log.info("session id: {}",sessionId);
        Date programDate=new Date();
        SimpleDateFormat dateFormat=new SimpleDateFormat("ddMMyyHHmmss");
        String formattedDate=dateFormat.format(programDate).toUpperCase();
        log.info("formatted date: {}",formattedDate);
        Map<String,Object> reportParams=new HashMap<>();
        reportParams.put("P_SPECIMEN_NO", specimenNo);
        reportParams.put("P_MODULE_ID", "RL");
        reportParams.put("p_operating_facility_id", facilityId);
        reportParams.put("PGM_DATE", formattedDate);
        String url = generateDocument(wsNo, facilityId, "RL", vProgramId, userId, sectionCode, specimenNo, languageId,
                "P", 1, locationArray, sessionId, reportParams);
        log.info("Print request slip url: {}", url);
        return url;
    }
}
