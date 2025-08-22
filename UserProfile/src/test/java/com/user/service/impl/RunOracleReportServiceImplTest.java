package com.user.service.impl;


import com.user.config.PasswordEncryptionAndDecryption;
import com.user.repository.ApplUserRepository;
import com.user.repository.RunOracleReportRepository;
import com.user.repository.SmDbInfoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RunOracleReportServiceImplTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    @InjectMocks
    private RunOracleReportServiceImpl runOracleReportService;

    @Mock
    private SmDbInfoRepository smDbInfoRepository;

    @Mock
    private RunOracleReportRepository runOracleReportRepository;

    @Mock
    private ApplUserRepository applUserRepository;

    @BeforeEach
    void setUp() {
        // Only set field values - no mock configurations here
        ReflectionTestUtils.setField(runOracleReportService, "decryptionKey", "testKey");
        ReflectionTestUtils.setField(runOracleReportService, "connectString", "testDB");

        // Basic lenient setup for stored procedure (used in all successful cases)
        lenient().when(entityManager.createStoredProcedureQuery(anyString()))
                .thenReturn(storedProcedureQuery);
        lenient().when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(storedProcedureQuery);
    }


    @Test
    public void testGetReportServiceInfo_Success() {
        String printerId = "PRINTER123";
        String expectedServiceName = "ReportService1";
        String expectedServerIp = "192.168.1.100";
        String expectedErrorText = null;

        when(entityManager.createStoredProcedureQuery("AppPrint.GET_REPORT_SERVICE_INFO")).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter("P_PRINTER_ID", String.class, ParameterMode.IN))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter("P_REPORT_SERVICE", String.class, ParameterMode.OUT))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter("P_APP_SERVER_IP", String.class, ParameterMode.OUT))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT))
                .thenReturn(storedProcedureQuery);

        when(storedProcedureQuery.setParameter("P_PRINTER_ID", printerId)).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenReturn(true);

        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_SERVICE")).thenReturn(expectedServiceName);
        when(storedProcedureQuery.getOutputParameterValue("P_APP_SERVER_IP")).thenReturn(expectedServerIp);
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(expectedErrorText);

        Map<String, Object> result = runOracleReportService.getReportServiceInfo(printerId);

        assertNotNull(result);
        assertEquals(expectedServiceName, result.get("reportServiceName"));
        assertEquals(expectedServerIp, result.get("appServerIp"));
        assertNull(result.get("errorText"));

        verify(entityManager).createStoredProcedureQuery("AppPrint.GET_REPORT_SERVICE_INFO");
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_PRINTER_ID", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_REPORT_SERVICE", String.class, ParameterMode.OUT);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_APP_SERVER_IP", String.class, ParameterMode.OUT);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_ERROR_TEXT", String.class, ParameterMode.OUT);
        verify(storedProcedureQuery).setParameter("P_PRINTER_ID", printerId);
        verify(storedProcedureQuery).execute();
    }

    @Test
    void testUrlEncode_Success() throws UnsupportedEncodingException {
        String input = "test value";
        String expected = "test%20value";

        String result = runOracleReportService.urlEncode(input);
        assertEquals(expected, result);
    }

    @Test
    void testUrlEncode_UnsupportedEncodingException() {
        String input = "test value";

        try (var mocked = mockStatic(URLEncoder.class)) {
            mocked.when(() -> URLEncoder.encode(anyString(), eq("UTF-8")))
                    .thenThrow(new UnsupportedEncodingException("UTF-8 not supported"));

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> runOracleReportService.urlEncode(input));

            assertInstanceOf(UnsupportedEncodingException.class, exception.getCause());
            assertEquals("UTF-8 not supported", exception.getCause().getMessage());
        }
    }

    @Test
    void testRunOracleReport_Success() throws Exception {
        String userName = "testuser";
        String encryptedPassword = "ABCDEF";
        Map<String, Object> params = Map.of("param1", "val");

        when(applUserRepository.findPasswordByUsername(userName)).thenReturn(encryptedPassword);
        when(smDbInfoRepository.findReportServerInfo(anyString()))
                .thenReturn(new Object[]{new Object[]{"rep/", "url/", "N"}});
        when(runOracleReportRepository.findLanguageInfo(any(), any(), any()))
                .thenReturn(new Object[]{new Object[]{"en", "N"}});
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_SERVICE")).thenReturn("testService");
        when(storedProcedureQuery.getOutputParameterValue("P_APP_SERVER_IP")).thenReturn("127.0.0.1");
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(encryptedPassword, "testKey"))
                    .thenReturn("decryptedPass");

            String result = runOracleReportService.runOracleReport(
                    "F1", "M1", "D1", "myrep.rdf", "RP1",
                    userName, "P", "SC", "SN123",
                    "\\\\Q", "HP", "en", "P123", 1, params);

            assertNotNull(result);
            assertTrue(result.contains("DESNAME"));
            assertTrue(result.contains("Copies=1"));
        }
    }

    @Test
    void testRunOracleReport_PasswordNotFound() {
        when(applUserRepository.findPasswordByUsername(anyString())).thenReturn(null);

        assertThrows(RuntimeException.class, () ->
                runOracleReportService.runOracleReport(
                        "F1", "M1", "D1", "myrep.rdf", "RP1",
                        "testuser", "P", "SC", "SN123",
                        "\\\\Q", "HP", "en", "P123", 1, Map.of()));
    }

    @Test
    void testRunOracleReport_DecryptionFailure() {
        when(applUserRepository.findPasswordByUsername(anyString())).thenReturn("ABCDEF");

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(anyString(), anyString()))
                    .thenReturn("");

            assertThrows(RuntimeException.class, () ->
                    runOracleReportService.runOracleReport(
                            "F1", "M1", "D1", "myrep.rdf", "RP1",
                            "testuser", "P", "SC", "SN123",
                            "\\\\Q", "HP", "en", "P123", 1, Map.of()));
        }
    }

    @Test
    void testRunOracleReport_ShouldThrowExceptionWhenConnectStringIsMissing() {
        String userName = "testuser";
        String encryptedPassword = "ABCDEF";
        Map<String, Object> params = new HashMap<>();

        ReflectionTestUtils.setField(runOracleReportService, "connectString", null);

        when(applUserRepository.findPasswordByUsername(userName)).thenReturn(encryptedPassword);

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(eq(encryptedPassword), eq("testKey")))
                    .thenReturn("decryptedPassword");

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    runOracleReportService.runOracleReport(
                            "F1", "M1", "D1", "report.exe", "PRINTER001",
                            userName, "V", "SC", "123",
                            "queue1", "printer1", "EN", "PRN001",
                            1, params));

            assertEquals("Connect string is missing", exception.getMessage());
        }
    }

    @Test
    void testRunOracleReport_ShouldThrowExceptionWhenConnectStringIsEmpty() {
        String userName = "testuser";
        String encryptedPassword = "ABCDEF";
        Map<String, Object> params = new HashMap<>();

        ReflectionTestUtils.setField(runOracleReportService, "connectString", "");

        when(applUserRepository.findPasswordByUsername(userName)).thenReturn(encryptedPassword);

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(eq(encryptedPassword), eq("testKey")))
                    .thenReturn("decryptedPassword");

            RuntimeException exception = assertThrows(RuntimeException.class, () ->
                    runOracleReportService.runOracleReport(
                            "F1", "M1", "D1", "report.exe", "PRINTER001",
                            userName, "V", "SC", "123",
                            "queue1", "printer1", "EN", "PRN001",
                            1, params));

            assertEquals("Connect string is missing", exception.getMessage());
        }
    }

    @Test
    void testRunOracleReport_ShouldEncodePrinterNameWhenDestinationIsPrinter() throws Exception {
        String userName = "testuser";
        String encryptedPassword = "encrypted123";
        String printerName = "HP LaserJet";
        String expectedEncodedName = "HP%20LaserJet";

        when(applUserRepository.findPasswordByUsername(userName)).thenReturn(encryptedPassword);
        when(smDbInfoRepository.findReportServerInfo(anyString()))
                .thenReturn(new Object[]{new Object[]{"repServer", "urlPart", "N"}});
        when(runOracleReportRepository.findLanguageInfo(any(), any(), any()))
                .thenReturn(null);

        when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_SERVICE")).thenReturn("testService");
        when(storedProcedureQuery.getOutputParameterValue("P_APP_SERVER_IP")).thenReturn("127.0.0.1");
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(encryptedPassword, "testKey"))
                    .thenReturn("decryptedPass");

            String result = runOracleReportService.runOracleReport(
                    "F1", "M1", "D1", "report.exe", "PRINTER001",
                    userName, "P", "SC", "123",
                    null, // queueName is null to force printerName path
                    printerName, "EN", "PRN001",
                    1, new HashMap<>());

            assertNotNull(result);
            assertTrue(result.contains("DESNAME=" + expectedEncodedName + "+"),
                    "Result should contain encoded printer name");
        }
    }

    @Test
    void testRunOracleReport_ShouldHandleNullPrinterName() throws Exception {
        String userName = "testuser";
        String encryptedPassword = "encrypted123";

        when(applUserRepository.findPasswordByUsername(userName)).thenReturn(encryptedPassword);
        when(smDbInfoRepository.findReportServerInfo(anyString()))
                .thenReturn(new Object[]{new Object[]{"repServer", "urlPart", "N"}});
        when(runOracleReportRepository.findLanguageInfo(any(), any(), any()))
                .thenReturn(null);

        when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_SERVICE")).thenReturn("testService");
        when(storedProcedureQuery.getOutputParameterValue("P_APP_SERVER_IP")).thenReturn("127.0.0.1");
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(encryptedPassword, "testKey"))
                    .thenReturn("decryptedPass");

            String result = runOracleReportService.runOracleReport(
                    "F1", "M1", "D1", "report.exe", "PRINTER001",
                    userName, "P", "SC", "123",
                    null, // queueName is null
                    null, // printerName is null
                    "EN", "PRN001",
                    1, new HashMap<>());

            assertNotNull(result);
            assertTrue(result.contains("DESNAME=null+"),
                    "Result should handle null printer name");
        }
    }

    @Test
    void testRunOracleReport_ShouldAddCacheDestinationWhenTypeIsView() throws Exception {
        String userName = "testuser";
        String encryptedPassword = "encrypted123";
        String destinationType = "V";

        when(applUserRepository.findPasswordByUsername(userName)).thenReturn(encryptedPassword);
        when(smDbInfoRepository.findReportServerInfo(anyString()))
                .thenReturn(new Object[]{new Object[]{"repServer", "urlPart", "N"}});
        when(runOracleReportRepository.findLanguageInfo(any(), any(), any()))
                .thenReturn(null);

        when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any(ParameterMode.class)))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_SERVICE")).thenReturn("testService");
        when(storedProcedureQuery.getOutputParameterValue("P_APP_SERVER_IP")).thenReturn("127.0.0.1");
        when(storedProcedureQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

        try (MockedStatic<PasswordEncryptionAndDecryption> mockedStatic = mockStatic(PasswordEncryptionAndDecryption.class)) {
            mockedStatic.when(() -> PasswordEncryptionAndDecryption.decrypt(encryptedPassword, "testKey"))
                    .thenReturn("decryptedPass");

            String result = runOracleReportService.runOracleReport(
                    "F1", "M1", "D1", "report.exe", "PRINTER001",
                    userName, destinationType, "SC", "123",
                    null, null, "EN", "PRN001",
                    1, new HashMap<>());

            assertNotNull(result);
            assertTrue(result.contains("DESTYPE=CACHE+"),
                    "Result should contain CACHE destination type for view");
            assertFalse(result.contains("DESTYPE=PRINTER"),
                    "Result should not contain PRINTER destination type");
        }
    }
}
