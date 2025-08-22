package com.user.service;

import java.io.IOException;
import java.util.Map;

public interface RunOracleReportService {

     String runOracleReport(String pfacilityId, String pmoduleId, String pdocumentId, String executableName,
               String repServicePrinterId, String userName, String destinationType, String sectionCode,
               String specimenNumber, String queueName, String printerName, String languageId, String printerId,
               int pNoOfCopies, Map<String, Object> params) throws IOException, InterruptedException;


}
