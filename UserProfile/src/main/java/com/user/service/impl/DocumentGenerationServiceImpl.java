package com.user.service.impl;


import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.user.exception.BusinessException;
import com.user.model.SyPrintDriver;
import com.user.repository.SyPrintDriverRepository;
import com.user.service.DocumentGenerationService;
import com.user.service.RunOracleReportService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import oracle.jdbc.OracleConnection;
import oracle.sql.ARRAY;
import oracle.sql.ArrayDescriptor;
import oracle.sql.STRUCT;
import oracle.sql.StructDescriptor;


@RequiredArgsConstructor
@Service
@Slf4j
public class DocumentGenerationServiceImpl implements DocumentGenerationService {

    private final RunOracleReportService runOracleReportService;
    private final SyPrintDriverRepository syPrintDriverRepository;
    private final JdbcTemplate jdbcTemplate;
    private  final EntityManager entityManager;
    @Value("${decrypt.key}")
    private String decryptionKey;

    @Value("${connect.string}")
    private String connectString;
    /**
     * Constants used throughout the DocumentGenerationService implementation.
     * Centralizing these values helps avoid magic strings and improves maintainability.
     */
    private static final String FACILITY_BASED_YN = "P_FACILITY_BASED_YN";
    private static final String P_EXECUTABLE_NAME = "P_EXECUTABLE_NAME";
    private static final String P_ONLINE_PRINTER_NAME = "P_ONLINE_PRINTER_NAME";
    private static final String P_PRINTER_IDS = "P_PRINTER_IDS";
    private static final String P_PRINTER_NAMES = "P_PRINTER_NAMES";
    private static final String P_PRINTER_TYPES = "P_PRINTER_TYPES";
    private static final String P_QUEUE_NAMES = "P_QUEUE_NAMES";
    private static final String P_NO_OF_COPIES = "P_NO_OF_COPIES";
    private static final String P_ERROR_TEXT = "P_ERROR_TEXT";
    private static final String P_FACILITY_ID = "P_FACILITY_ID";
    private static final String P_MODULE_ID = "P_MODULE_ID";
    private static final String P_REPORT_ID = "P_REPORT_ID";
    private static final String P_DFLT_REPORT_MODE = "P_DFLT_REPORT_MODE";
    private static final String P_REPORT_CLASS = "P_REPORT_CLASS";
    private static final String P_REPORT_TOOL = "P_REPORT_TOOL";
    private static final String P_DFLT_FILE_FORMAT = "P_DFLT_FILE_FORMAT";
    private static final String P_EXECUTION_MODE = "P_EXECUTION_MODE";
    private static final String P_ONLINE_REPORT_YN = "P_ONLINE_REPORT_YN";
    private static final String P_TRANSACTION_BASED_YN = "P_TRANSACTION_BASED_YN";
    private static final String P_REPORT_GROUP_ID = "P_REPORT_GROUP_ID";
    private static final String P_ONLINE_PRINT_FILE_NAME = "P_ONLINE_PRINT_FILE_NAME";
    private static final String P_WS_NO = "P_WS_NO";
    private static final String P_DOCUMENT_ID = "P_DOCUMENT_ID";
    private static final String P_LOCATION_VARRAY = "P_LOCATION_VARRAY";

    private final DataSource dataSource;

    /**
     * Generates a document URL based on the provided parameters.
     *
     * @param pFacilityId   The ID of the facility where the document is being generated.
     * @param pModuleId     The module ID associated with the document.
     * @param pDocumentId   The unique identifier of the document.
     * @param userName      The name of the user requesting the document.
     * @param sectionCode   The section code related to the document.
     * @param specimenNumber The specimen number associated with the document.
     * @param languageId    The language ID for document localization.
     * @return The generated document URL as a string.
     * @throws RuntimeException If any required parameter is missing or validation fails.
     */
    public String generateDocument(String wsNo, String pFacilityId, String pModuleId, String pDocumentId,
            String userName, String sectionCode, String specimenNumber, String languageId, String destinationType,
            Object[] locationArray, String sessionId, int lNoOfCopies, Map<String, Object> additionalParams)
            throws IOException, InterruptedException {

        String queueName=null;
        String printerName=null;
        log.debug("Received parameters - FacilityId: {}, ModuleId: {}, DocumentId: {}, UserName: {}, SectionCode: {}, SpecimenNumber: {}, LanguageId: {}",
                pFacilityId, pModuleId, pDocumentId, userName, sectionCode, specimenNumber, languageId);

        String lMessageText;
        String lExecutableName = "";
        String lFacilityBasedYn = "";
        Integer getFormVersion = 7;
        String reportPrinterId;
        String lGroupId=null;
        String lTransactionBasedYn=null;
        Map<String, Object> reportProperties = new HashMap<>();
        Map<String, Object> routingPrinterProperty = new HashMap<>();
        // Validate required parameters
        if (pDocumentId == null || pDocumentId.trim().isEmpty()) {
            lMessageText = "Document Name cannot be null or empty";
            log.debug("Validation failed: {}", lMessageText);
            throw new BusinessException(HttpStatus.NOT_FOUND.value()+"", lMessageText);
        }

        log.debug("Fetching report properties for documentId: {}", pDocumentId);

        // Get report properties for the given document
        if (getFormVersion > 6) {
            reportProperties = getReportProperties2T(pFacilityId, pModuleId, pDocumentId);
        }

        lFacilityBasedYn = String.valueOf(reportProperties.get(FACILITY_BASED_YN));
        lExecutableName = String.valueOf(reportProperties.get(P_EXECUTABLE_NAME));
        reportPrinterId = String.valueOf(reportProperties.get(P_ONLINE_PRINTER_NAME));
        lGroupId =String.valueOf(reportProperties.get(P_REPORT_GROUP_ID));
        lTransactionBasedYn = String.valueOf(reportProperties.get(P_TRANSACTION_BASED_YN));
        log.debug("Fetched report properties - FacilityBasedYn: {}, ExecutableName: {}, PrinterId: {}",
                lFacilityBasedYn, lExecutableName, reportPrinterId);

        // Validate facility-based reports
        if ("Y".equals(lFacilityBasedYn) && (pFacilityId == null || pFacilityId.trim().isEmpty())) {
            String errorMessage = "Facility Id cannot be null or empty for facility-based report";
            log.debug("Validation failed: {}", errorMessage);
            throw new BusinessException(HttpStatus.NOT_FOUND.value()+"", errorMessage);
        }
        if("P".equalsIgnoreCase(destinationType)){
            if(printerName==null || printerName.trim().isEmpty()){
                routingPrinterProperty = getRoutingPrinterProperty(wsNo, pFacilityId, pModuleId, pDocumentId,lGroupId,lFacilityBasedYn,lTransactionBasedYn,locationArray);
                printerNameAndQueueName(routingPrinterProperty, additionalParams, userName, destinationType,
                        sectionCode, specimenNumber, languageId, lExecutableName, pModuleId, wsNo, pFacilityId,sessionId);
            }
        }
        queueName  = routingPrinterProperty.get(P_QUEUE_NAMES) != null ? routingPrinterProperty.get(P_QUEUE_NAMES).toString() : null;
        printerName = routingPrinterProperty.get(P_PRINTER_NAMES) != null ? routingPrinterProperty.get(P_PRINTER_NAMES).toString() : null;
        String url = runOracleReportService.runOracleReport(pFacilityId, pModuleId, pDocumentId,
                lExecutableName, reportPrinterId,
                userName, destinationType,
                sectionCode, specimenNumber, queueName, printerName, languageId,null, lNoOfCopies, additionalParams);

        log.debug("Document generated successfully. URL: {}", url);

        return url;
    }
    /**
     * 
     * @param routingPrinterProperty
     * @param additionalParams
     * @param userName
     * @param destinationType
     * @param sectionCode
     * @param specimenNumber
     * @param languageId
     * @param lExecutableName
     * @param moduleId
     * @param wsNo
     * @param facilityId
     * @param sessionId
     * @throws IOException
     * @throws InterruptedException
     */
    void printerNameAndQueueName(Map<String, Object> routingPrinterProperty,
            Map<String, Object> additionalParams, String userName, String destinationType, String sectionCode,
            String specimenNumber, String languageId, String lExecutableName, String moduleId,String wsNo,String facilityId,String sessionId)
            throws IOException, InterruptedException {

        // Extract parameters from additionalParams
        String programDateTime = (String) additionalParams.get("PGM_DATE");
        String reportId = (String) additionalParams.get("P_PGM_ID");
        String documentId = (String) additionalParams.get("DOCUMENT_ID");

        // Extract properties from routingPrinterProperty
        PrinterInfo printerInfo = extractPrinterInfo(routingPrinterProperty);

        if (printerInfo.printerName != null && !"null".equals( printerInfo.printerName)) {
            processValidPrinters(printerInfo, sessionId, programDateTime, facilityId, moduleId,
                    wsNo, reportId, documentId, userName, destinationType, sectionCode,
                    specimenNumber, languageId, lExecutableName, additionalParams);
        }
    }
    /**
     * This method is used to extract the printer info
     * @param routingPrinterProperty
     * @return
     */
    PrinterInfo extractPrinterInfo(Map<String, Object> routingPrinterProperty) {
        String lPrinterNames = String.valueOf(routingPrinterProperty.get(P_PRINTER_NAMES));
        if (routingPrinterProperty.get(P_PRINTER_NAMES) == null) {
            return new PrinterInfo(null, null, null, 0);
        }

        String printerId = String.valueOf(routingPrinterProperty.get(P_PRINTER_IDS));
        String queueNames = String.valueOf(routingPrinterProperty.get(P_QUEUE_NAMES));
        String noOfCopies = String.valueOf(routingPrinterProperty.get(P_NO_OF_COPIES));

        PrinterInfo info = new PrinterInfo();
        info.printerId = parseSingleValue(printerId);
        info.printerName = parseSingleValue(lPrinterNames);
        info.queueName = parseSingleValue(queueNames);
        info.noCopies = parseNumberOfCopies(noOfCopies);
        log.info("info: {}", info);
        return info;
    }

    String parseSingleValue(String valuesList) {
        if (valuesList == null) {
            return null;
        }

        int commaIndex = valuesList.indexOf(',');
        if (commaIndex == -1) {
            return valuesList;
        }

        return valuesList.substring(0, commaIndex);
    }
    /**
     * This method is used to parse the number of copies from the string
     * @param noOfCopies
     * @return
     */
    int parseNumberOfCopies(String noOfCopies) {
        if (noOfCopies == null) {
            return 1;
        }

        try {
            return Integer.parseInt(parseSingleValue(noOfCopies));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
    /**
     * This method is used to process the valid printers
     * @param printerInfo
     * @param sessionId
     * @param programDateTime
     * @param facilityId
     * @param moduleId
     * @param wsNo
     * @param reportId
     * @param documentId
     * @param userName
     * @param destinationType
     * @param sectionCode
     * @param specimenNumber
     * @param languageId
     * @param lExecutableName
     * @param additionalParams
     * @throws IOException
     * @throws InterruptedException
     */
    void processValidPrinters(PrinterInfo printerInfo, String sessionId, String programDateTime,
            String facilityId, String moduleId, String wsNo, String reportId, String documentId,
            String userName, String destinationType, String sectionCode, String specimenNumber,
            String languageId, String lExecutableName, Map<String, Object> additionalParams)
            throws IOException, InterruptedException {

        Map<String, String> validPrinters = getValidPrinters(sessionId, programDateTime,
                printerInfo.printerName, printerInfo.queueName, facilityId, moduleId,
                wsNo, reportId, documentId, userName);

        String validPrinterNames = validPrinters.get("validPrinterNames");
        log.info("validPrinterNames: {}", validPrinterNames);
        if (validPrinterNames != null) {
            runOracleReportService.runOracleReport(facilityId, moduleId, documentId,
                    lExecutableName, reportId, userName, destinationType,
                    sectionCode, specimenNumber, printerInfo.queueName,
                    printerInfo.printerName, languageId, printerInfo.printerId,printerInfo.noCopies, additionalParams);
        }
    }

    // Helper class to store printer information
    class PrinterInfo {
        String printerId;
        String printerName;
        String queueName;
        int noCopies;

        PrinterInfo() {
        }

        PrinterInfo(String printerId, String printerName, String queueName, int noCopies) {
            this.printerId = printerId;
            this.printerName = printerName;
            this.queueName = queueName;
            this.noCopies = noCopies;
        }
    }

    /**
     * Retrieves report properties for the given facility, module, and report ID.
     *
     * @param facilityId The facility ID associated with the report.
     * @param moduleId   The module ID under which the report falls.
     * @param reportId   The unique identifier of the report.
     * @return A map containing report properties.
     * @throws RuntimeException If the report properties are not defined.
     */
    public Map<String, Object> getReportProperties2T(String facilityId, String moduleId, String reportId) {
        Map<String, Object> response = new HashMap<>();

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("AppPrint.GET_REPORT_PROPERTIES_2T")
                .registerStoredProcedureParameter(P_FACILITY_ID, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_MODULE_ID, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_REPORT_ID, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_DFLT_REPORT_MODE, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_REPORT_CLASS, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_REPORT_TOOL, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_EXECUTABLE_NAME, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_DFLT_FILE_FORMAT, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_EXECUTION_MODE, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_ONLINE_REPORT_YN, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(FACILITY_BASED_YN, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_TRANSACTION_BASED_YN, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_REPORT_GROUP_ID, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_ONLINE_PRINT_FILE_NAME, String.class, ParameterMode.OUT)
                .registerStoredProcedureParameter(P_ONLINE_PRINTER_NAME, String.class, ParameterMode.OUT);

        query.setParameter(P_FACILITY_ID, facilityId);
        query.setParameter(P_MODULE_ID, moduleId);
        query.setParameter(P_REPORT_ID, reportId);

        query.execute();

        response.put(P_DFLT_REPORT_MODE, query.getOutputParameterValue(P_DFLT_REPORT_MODE));
        response.put(P_REPORT_CLASS, query.getOutputParameterValue(P_REPORT_CLASS));
        response.put(P_REPORT_TOOL, query.getOutputParameterValue(P_REPORT_TOOL));
        response.put(P_EXECUTABLE_NAME, query.getOutputParameterValue(P_EXECUTABLE_NAME));
        response.put(P_DFLT_FILE_FORMAT, query.getOutputParameterValue(P_DFLT_FILE_FORMAT));
        response.put(P_EXECUTION_MODE, query.getOutputParameterValue(P_EXECUTION_MODE));
        response.put(P_ONLINE_REPORT_YN, query.getOutputParameterValue(P_ONLINE_REPORT_YN));
        response.put(FACILITY_BASED_YN, query.getOutputParameterValue(FACILITY_BASED_YN));
        response.put(P_TRANSACTION_BASED_YN, query.getOutputParameterValue(P_TRANSACTION_BASED_YN));
        response.put(P_REPORT_GROUP_ID, query.getOutputParameterValue(P_REPORT_GROUP_ID));
        response.put(P_ONLINE_PRINT_FILE_NAME, query.getOutputParameterValue(P_ONLINE_PRINT_FILE_NAME));
        response.put(P_ONLINE_PRINTER_NAME, query.getOutputParameterValue(P_ONLINE_PRINTER_NAME));

        return response;
    }
    /**
     * Proceudre : AppPrint.GET_ROUTING_PRINTER_PROPERTY (DB)
     * This method is used to get the routing printer property
     * @param wsNo
     * @param facilityId
     * @param documentId
     * @param moduleId
     * @return
     */

    public Map<String, Object> getRoutingPrinterProperty(            
            String wsNo,
            String facilityId,
            String moduleId,
            String documentId,String groupId,String facilityBasedYn,String transactionBasedYn,Object[] locationArray) {

        Map<String, Object> response = new HashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            OracleConnection oracleConn = conn.unwrap(OracleConnection.class);

            // 1. Prepare the STRUCT for LOCATION_REC_TYPE
            StructDescriptor structDesc = StructDescriptor.createDescriptor("APPPRINT.LOCATION_REC_TYPE", oracleConn);
            STRUCT[] structArray = new STRUCT[10];
            for (int i = 0; i < 10; i++) {
                if (i == 0) {
                    if (locationArray != null && locationArray.length > 0) {
                        if (locationArray.length >= 2) {
                            structArray[i] = new STRUCT(structDesc, oracleConn,
                                    new Object[] { locationArray[0], locationArray[1] });
                        } else if (locationArray.length == 1) {
                            structArray[i] = new STRUCT(structDesc, oracleConn,
                                    new Object[] { locationArray[0], null });
                        }
                    }
                } else {
                    structArray[i] = new STRUCT(structDesc, oracleConn, new Object[] { null, null });
                }
            }

            // 2. Prepare the VARRAY
            ArrayDescriptor arrayDesc = ArrayDescriptor.createDescriptor("APPPRINT.LOCATION_VARRAY_TYPE", oracleConn);
            ARRAY locationVarray = new ARRAY(arrayDesc, oracleConn, structArray);

            String call = "{call APPPRINT.GET_ROUTING_PRINTER_PROPERTY(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
            try (CallableStatement stmt = conn.prepareCall(call)) {
                // Set IN parameters
                stmt.setString(1, wsNo);
                stmt.setString(2, facilityId);
                stmt.setString(3, moduleId);
                stmt.setString(4, documentId);
                stmt.setArray(5, locationVarray);

                // IN/OUT and IN parameters
                stmt.setString(6, facilityBasedYn); // P_FACILITY_BASED_YN (IN/OUT)
                stmt.setString(7, transactionBasedYn); // P_TRANSACTION_BASED_YN (IN)
                stmt.setString(8, groupId); // P_REPORT_GROUP_ID (IN/OUT)

                // Register OUT/INOUT parameters
                stmt.registerOutParameter(6, Types.VARCHAR); // P_FACILITY_BASED_YN (IN/OUT)
                stmt.registerOutParameter(8, Types.VARCHAR); // P_REPORT_GROUP_ID (IN/OUT)
                stmt.registerOutParameter(9, Types.VARCHAR); // P_PRINTER_IDS (OUT)
                stmt.registerOutParameter(10, Types.VARCHAR); // P_PRINTER_NAMES (OUT)
                stmt.registerOutParameter(11, Types.VARCHAR); // P_PRINTER_TYPES (OUT)
                stmt.registerOutParameter(12, Types.VARCHAR); // P_QUEUE_NAMES (OUT)
                stmt.registerOutParameter(13, Types.VARCHAR); // P_NO_OF_COPIES (OUT)
                stmt.registerOutParameter(14, Types.VARCHAR); // P_ERROR_TEXT (OUT)

                stmt.execute();

                // Get OUT/INOUT values
                response.put(FACILITY_BASED_YN, stmt.getString(6));
                response.put(P_REPORT_GROUP_ID, stmt.getString(8));
                response.put(P_PRINTER_IDS, stmt.getString(9));
                response.put(P_PRINTER_NAMES, stmt.getString(10));
                response.put(P_PRINTER_TYPES, stmt.getString(11));
                response.put(P_QUEUE_NAMES, stmt.getString(12));
                response.put(P_NO_OF_COPIES, stmt.getString(13));
                response.put(P_ERROR_TEXT, stmt.getString(14));
            }
        } catch (Exception e) {
            log.error("Error in getRoutingPrinterPropertyWithVarray", e);
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.value() + "", e.getMessage());
        }
        log.info("response: {}", response);
        return response;
    }

    /**
     * procedure: get_valid_printers
     * 
     * @param userInfo
     * @param sessionId
     * @param programDateTime
     * @param printerNames
     * @param queueNames
     * @param facilityId
     * @param moduleId
     * @param wsNo
     * @param reportId
     * @param documentId
     * @param userName
     */
    Map<String, String> getValidPrinters(String sessionId, String programDateTime,
            String printerNames, String queueNames, String facilityId,
            String moduleId, String wsNo, String reportId, String documentId, String userName) {
        Map<String, String> response = new HashMap<>();
        StringBuilder validPrinterNamesBuilder = new StringBuilder();

        if (printerNames == null) {
            return response;
        }

        processPrinters(sessionId, programDateTime, printerNames, queueNames, facilityId, moduleId,
                wsNo, reportId, documentId, userName, validPrinterNamesBuilder);

        String validPrinterNames = validPrinterNamesBuilder.length() > 0 ? validPrinterNamesBuilder.toString() : null;
        response.put("validPrinterNames", validPrinterNames);
        return response;
    }
    /**
     * This method is used to process the printers
     * @param sessionId
     * @param programDateTime
     * @param printerNames
     * @param queueNames
     * @param facilityId
     * @param moduleId
     * @param wsNo
     * @param reportId
     * @param documentId
     * @param userName
     * @param validPrinterNamesBuilder
     */
    void processPrinters(String sessionId, String programDateTime, String printerNames,
            String queueNames, String facilityId, String moduleId, String wsNo, String reportId,
            String documentId, String userName, StringBuilder validPrinterNamesBuilder) {

        String[] printerNameArray = splitCommaSeparatedString(printerNames);
        String[] queueNameArray = splitCommaSeparatedString(queueNames);

        for (int i = 0; i < printerNameArray.length && i < queueNameArray.length; i++) {
            String printerName = printerNameArray[i];
            String queueName = queueNameArray[i];

            validateAndProcessPrinter(sessionId, programDateTime, printerName, queueName,
                    facilityId, moduleId, wsNo, reportId, documentId, userName,
                    validPrinterNamesBuilder);
        }
    }

    String[] splitCommaSeparatedString(String input) {
        if (input == null || input.isEmpty()) {
            return new String[0];
        }
        return input.split(",");
    }

    @Transactional
    public void validateAndProcessPrinter(String sessionId, String programDateTime,
            String printerName, String queueName, String facilityId, String moduleId,
            String wsNo, String reportId, String documentId, String userName,
            StringBuilder validPrinterNamesBuilder) {

        if (printerName == null || queueName == null) {
            return;
        }

        // Handle queue names with backslashes
        if (queueName.length() >= 2 && queueName.substring(0, 2).equals("\\\\")) {
            printerName = queueName;
        }

        // Save printer information
        log.info("printerName: {} queueName: {}", printerName, queueName);
        SyPrintDriver syPrintDriver = createPrinterDriver(sessionId, programDateTime, printerName, queueName);
        syPrintDriverRepository.save(syPrintDriver);

        // Validate printer
        Integer noOfPages = validatePrinter(sessionId, programDateTime);
        log.info("noOfPages: {}", noOfPages);
        if (noOfPages == 1) {
            addToValidPrinterNames(validPrinterNamesBuilder, printerName, queueName);
        } else {
            registerError(sessionId, programDateTime, "Invalid Printer", facilityId,
                    moduleId, wsNo, reportId, documentId, "E", "0", "0", userName, "0");
        }
        log.info("sessionId: {} programDateTime: {}", sessionId, programDateTime);
        //syPrintDriverRepository.deleteBySessionIdAndAddDateTime(sessionId, programDateTime);
    }

    SyPrintDriver createPrinterDriver(String sessionId, String programDateTime,
            String printerName, String queueName) {
        SyPrintDriver syPrintDriver = new SyPrintDriver();
        syPrintDriver.setSessionId(sessionId);
        syPrintDriver.setAddDateTime(programDateTime);
        syPrintDriver.setPrinterDriver(printerName);
        syPrintDriver.setPrinterName(printerName);
        syPrintDriver.setDestPortName(queueName);
        syPrintDriver.setNumOfPages(1);
        syPrintDriver.setErrorText(null);
        return syPrintDriver;
    }
    /**
     * This method is used to validate the printer
     * @param sessionId
     * @param programDateTime
     * @return
     */
    Integer validatePrinter(String sessionId, String programDateTime){
        return syPrintDriverRepository.findById(sessionId)
                .filter(driver -> programDateTime.equals(driver.getAddDateTime()))
                .map(SyPrintDriver::getNumOfPages)
                .orElse(0);
    }
    /**
     * This method is used to add the valid printer names
     * @param validPrinterNamesBuilder
     * @param printerName
     * @param queueName
     */
    void addToValidPrinterNames(StringBuilder validPrinterNamesBuilder,
            String printerName, String queueName) {
        String nameToAdd = (queueName.length() >= 2 && queueName.substring(0, 2).equals("\\\\"))
                ? queueName
                : printerName;

        if (validPrinterNamesBuilder.length() == 0) {
            validPrinterNamesBuilder.append(nameToAdd);
        } else {
            validPrinterNamesBuilder.append(",").append(nameToAdd);
        }
    }

    /**
     * procedure: Appprint.REGISTER_ERROR (DB)
     * This method is used to register the error
     * @param sessionId
     * @param programDateTime
     * @param errorText
     * @param facilityId
     * @param moduleId
     * @param wsNo
     * @param reportId
     * @param reportFileName
     * @param locnType
     * @param locnCode
     * @param printerId
     * @param printerName
     * @param queueName
     */
    void registerError(String sessionId, String programDateTime, String errorText, String facilityId,
            String moduleId, String wsNo, String reportId, String reportFileName, String locnType, String locnCode,
            String printerId, String printerName, String queueName) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("Appprint.REGISTER_ERROR")
                .registerStoredProcedureParameter("P_SESSION_ID", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_PROGRAM_DATE_TIME", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_ERROR_TEXT, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_FACILITY_ID, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_MODULE_ID, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_WS_NO, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(P_REPORT_ID, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_REPORT_FILE_NAME", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_LOCN_TYPE", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_LOCN_CODE", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_PRINTER_ID", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_PRINTER_NAME", String.class, ParameterMode.IN)
                .registerStoredProcedureParameter("P_QUEUE_NAME", String.class, ParameterMode.IN);
        query.setParameter("P_SESSION_ID", sessionId);
        query.setParameter("P_PROGRAM_DATE_TIME", programDateTime);
        query.setParameter(P_ERROR_TEXT, errorText);
        query.setParameter(P_FACILITY_ID, facilityId);
        query.setParameter(P_MODULE_ID, moduleId);
        query.setParameter(P_WS_NO, wsNo);
        query.setParameter(P_REPORT_ID, reportId);
        query.setParameter("P_REPORT_FILE_NAME", reportFileName);
        query.setParameter("P_LOCN_TYPE", locnType);
        query.setParameter("P_LOCN_CODE", locnCode);
        query.setParameter("P_PRINTER_ID", printerId);
        query.setParameter("P_PRINTER_NAME", printerName);
        query.setParameter("P_QUEUE_NAME", queueName);
        query.execute();
    }
}


