package com.registration.service;

import com.registration.dto.SubmitRegistrationRequestDTO;
import com.registration.model.RlIntervalTestTemp;

import java.io.IOException;
import java.util.Map;

public interface InsertReflexTestService {

    Map<String, Object> insertReflexTest(String specimenNo, String testCode, SubmitRegistrationRequestDTO registrationRequest, String vMode, String vPhysicianId, String facilityId, String languageId) throws IOException, InterruptedException;
    void insertBtRequest(SubmitRegistrationRequestDTO registrationRequest, String languageId,String testCode);
    void updatePatientReOrderTest(String vTestCode, Integer vReOrderPeriod, String vGroupTestYn, String patientId, String userId, String facilityId, String updatePatientReOrderTest);
    void insertAnalyerTestBalert(String lSpecimenNo, String lTestCode, String lMode, String facilityId, String userId, String workStationNumber);
    void updateProcedureCoding(String patientId, Long specimenNo, String testCode, String facilityId, String reqDetOrTestResult, String hmcYn);
    String checkTestsInRg(String vInsMode, String vRecType, String vParentTest, String vGroupTest, String vTest, SubmitRegistrationRequestDTO registrationRequest);
    String getCatalogFromTests(String vTestCode)throws IOException, InterruptedException;

    void updateOrderLineParentChildL(String orderTypeCode,
                                     String catalogCode,
                                     String parentOrderId,
                                     String cancelReason,
                                     String userId)throws IOException, InterruptedException;
    Map<String, String> fetchTestComments(String testCode, String sectionCode);
    void insertMpPatientMarker(String pId, String tCode, String facilityId, String workStationNumber);
    void rlInsertSnomedLocal(SubmitRegistrationRequestDTO registrationRequestDTO, String groupTestCode, String testCode, String functionId);
    void rlInsertPromptResultText(SubmitRegistrationRequestDTO registrationRequest, String groupTestCode, String testCode);
    Map<String, String> getCatalogDetails(String catalogCode);
    Map<String, Object> getXmTestCode(String languageId);
    String updateOrderLineBilledYn(String vOrderId, String vOrderTypeCode, String vTestCode, String vBilledYn, String vStat, String applicationVersion);
    
    int rlInsertOrder(String pHdrLine, String orderId, String ordTypeCode, String itemCode, String requestNum,
            String requestLineNum, String pTechnician, String facilityId, String lBilledyn, String workStationNumber)
            throws IOException, InterruptedException;
}
