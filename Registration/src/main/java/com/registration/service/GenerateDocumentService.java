package com.registration.service;

import java.io.IOException;

public interface GenerateDocumentService {
	String submitToReportServer(String vProgramId, Integer vNoofCopies, String lModuleId, String testCode,
            String wsNo,
            String facilityId, String sectionCode, String sourceType, String sourceCode, String userId,
            String specimenNo, String languageId) throws IOException, InterruptedException;

    String submitToReportServerReqSlip(String vProgramId, String wsNo, String facilityId, String sectionCode,
            String languageId,
            String userId,
            String specimenNo) throws IOException, InterruptedException;
}
