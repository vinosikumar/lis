package com.user.service.impl;

import com.user.config.PasswordEncryptionAndDecryption;
import com.user.repository.*;
import com.user.service.RunOracleReportService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RunOracleReportServiceImpl implements RunOracleReportService {


    private final  SmDbInfoRepository smDbInfoRepository;
    private final RunOracleReportRepository runOracleReportRepository;
    private final ApplUserRepository applUserRepository;
    public static final String PRINTERURL = "DESTYPE=PRINTER+";

    private  final EntityManager entityManager;

    @Value("${decrypt.key}")
    private String decryptionKey;

    @Value("${connect.string}")
    private String connectString;

    @Override

    /**
     * Generates the Oracle Report URL based on various parameters.
     *
     * @param pfacilityId        The facility ID.
     * @param pmoduleId          The module ID.
     * @param pdocumentId        The document ID.
     * @param executableName     The report's executable name.
     * @param repServicePrinterId The report service printer ID.
     * @param userName           The username for authentication.
     * @param destinationType    The destination type (e.g., V, F, X, M).
     * @param sectionCode        The section code.
     * @param specimenNumber     The specimen number.
     * @param languageId         The language ID.
     * @return The generated report URL.
     */
    public String runOracleReport(
            String pfacilityId,
            String pmoduleId,
            String pdocumentId,
            String executableName,
            String repServicePrinterId,
            String userName,
            String destinationType,
            String sectionCode,
            String specimenNumber,
            String queueName,
            String printerName,
            String languageId,
            String printerId,
            int pNoOfCopies,
            Map<String, Object> params
    ) throws IOException, InterruptedException {
        log.debug("Generating Oracle Report URL for FacilityId: {}, ModuleId: {}, DocumentId: {}, ExecutableName: {}",
                pfacilityId, pmoduleId, pdocumentId, executableName);

        int formVersion = 7;
        String appServerIp = "";
        String reportServer = "";
        String vcUrlTemp = "";
        String repSSl;
        String lRepSer;
        String urlTemp;

        Map<String, Object> reportServiceInfo = new HashMap<>();
        if (formVersion > 6) {
            reportServiceInfo = getReportServiceInfo(repServicePrinterId);
        }
        reportServer = (String) reportServiceInfo.getOrDefault("reportServiceName", "");
        appServerIp = (String) reportServiceInfo.getOrDefault("appServerIp", "");

        // Fetch encrypted password
        String encryptedPassword = applUserRepository.findPasswordByUsername(userName);
        if (encryptedPassword == null || encryptedPassword.isEmpty()) {
            throw new RuntimeException("Encrypted password not found for user: " + userName);
        }

        // Decrypt password
        String decryptedPassword = PasswordEncryptionAndDecryption.decrypt(encryptedPassword, decryptionKey);
        if (decryptedPassword == null || decryptedPassword.isEmpty()) {
            throw new RuntimeException("Failed to decrypt password for user: " + userName);
        }

        // Validate connection string
        if (connectString == null || connectString.isEmpty()) {
            throw new RuntimeException("Connect string is missing");
        }

        // Construct database connection string
        String lConnString = String.format("%s/%s@%s", userName, decryptedPassword, connectString).toUpperCase();

        // Fetch report server info
        Object[] userData = smDbInfoRepository.findReportServerInfo("userid=" + lConnString);

        Object[] eachResult = userData!=null?(Object[]) userData[0]:null;
        lRepSer = eachResult[0]!=null?eachResult[0].toString():null;
        vcUrlTemp = eachResult[1]!=null?eachResult[1].toString():null;
        repSSl = eachResult[2]!=null?eachResult[2].toString():null;

        // Construct URL based on SSL setting
        urlTemp = ("Y".equals(repSSl) ? "https://" : "http://") + appServerIp + lRepSer +
                "server=" + reportServer + "+report=" + executableName + "+";

        String lFormUrl = urlTemp + vcUrlTemp;

        // Fetch language settings
        Object[] result = runOracleReportRepository.findLanguageInfo(pmoduleId, pdocumentId, languageId);
        if (result != null && result.length > 0) {
            Object[] eachResult1 = (Object[]) result[0];
            String initLanguageParamYn = eachResult1[1] != null ? eachResult1[1].toString() : "";

            if (!"Y".equals(initLanguageParamYn)) {
                lFormUrl += "+p_language_id=" + languageId + "+";
            }
        }

        // Add destination type parameter
        if ("V".equalsIgnoreCase(destinationType)) {
            lFormUrl += "DESTYPE=CACHE+";
        }
        
        if ("P".equalsIgnoreCase(destinationType)) {
            lFormUrl += PRINTERURL;
            if (queueName != null && queueName.startsWith("\\\\")) {
                lFormUrl += "DESNAME=" + urlEncode(queueName == null ? "null" : queueName) + "+";
            } else {
                lFormUrl += "DESNAME=" + urlEncode(printerName == null ? "null" : printerName) + "+";
            }
            lFormUrl += "Copies=" + urlEncode(String.valueOf(pNoOfCopies)) + "+";
        }
        // Add other necessary parameters
        lFormUrl += "PARAMFORM=NO+";
        lFormUrl += "P_FACILITY_ID=" + pfacilityId + "+";

        // Add format settings if not file-based
        if (!"F".equalsIgnoreCase(destinationType) && !"X".equalsIgnoreCase(destinationType) && !"M".equalsIgnoreCase(destinationType)) {
            if (!lFormUrl.toUpperCase().contains("DESFORMAT")) {
                lFormUrl += "DESFORMAT=PDF+";
            }
        }

        // Add final parameters
        lFormUrl += "RECURSIVE_LOAD=NO+";
        lFormUrl += "MAXIMIZE=YES";
		if (List.of("P", "F").contains(destinationType)) {
            if("P".equalsIgnoreCase(destinationType)){
			lFormUrl += "+closewindow=yes";
            }
		}
		String queryParams = params.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + urlEncode(String.valueOf(entry.getValue())))
                .collect(Collectors.joining("+"));



        lFormUrl = lFormUrl+"+"+queryParams;

        log.debug("Generated Oracle Report URL: {}", lFormUrl);
        return lFormUrl;
    }


    /**
     * Retrieves report service information based on the printer ID.
     *
     * @param printerId The printer ID.
     * @return A map containing report service name and app server IP.
     */

    public Map<String, Object> getReportServiceInfo(String printerId) {
        Map<String, Object> response = new HashMap<>();

        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("AppPrint.GET_REPORT_SERVICE_INFO");

        // Register input and output parameters
        query.registerStoredProcedureParameter("P_PRINTER_ID", String.class, ParameterMode.IN);
        query.registerStoredProcedureParameter("P_REPORT_SERVICE", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_APP_SERVER_IP", String.class, ParameterMode.OUT);
        query.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);

        // Set input parameter
        query.setParameter("P_PRINTER_ID", printerId);

        // Execute stored procedure
        query.execute();

        // Get output values
        response.put("reportServiceName", query.getOutputParameterValue("P_REPORT_SERVICE"));
        response.put("appServerIp", query.getOutputParameterValue("P_APP_SERVER_IP"));
        response.put("errorText", query.getOutputParameterValue("P_ERROR_TEXT"));

        return response;
    }

    String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

}





