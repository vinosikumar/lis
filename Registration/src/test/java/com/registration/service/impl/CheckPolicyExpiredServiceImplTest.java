package com.registration.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import com.registration.constant.Defaultvalues;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class CheckPolicyExpiredServiceImplTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private RegistrationServiceImpl registrationServiceImpl;

    @InjectMocks
    private CheckPolicyExpiredServiceImpl service;

    @Captor
    private ArgumentCaptor<MapSqlParameterSource> paramCaptor;
    @Mock
    private SimpleJdbcCall simpleJdbcCall;

    @Mock
    private Map<String, Object> resultMap;



    @Test
    void blCheckPolicyExpired_inpatient_branch() {
        String facilityId = "FAC";
        String episodeType = "I";
        String languageId = "EN";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";

        Map<String, Object> interfaceResult = new HashMap<>();
        interfaceResult.put("BL_VERSION", Defaultvalues.APPLICATION_VERSION);

        Map<String, Object> episodeFinDetails = new HashMap<>();
        episodeFinDetails.put("isAlert", true);
        episodeFinDetails.put("sysMessageId", "MSG");
        episodeFinDetails.put("message", "Expired");

        when(registrationServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(interfaceResult);

        CheckPolicyExpiredServiceImpl spyService = spy(service);
        doReturn(episodeFinDetails).when(spyService).getEpisodeFinDetails(facilityId,languageId);

        Map<String, Object> result = spyService.blCheckPolicyExpired(facilityId, episodeType, languageId, episodeId, visitId, patientId);

        assertNotNull(result);
        assertTrue(result.containsKey("alert"));
        Map<String, Object> alert = (Map<String, Object>) result.get("alert");
        assertEquals(true, alert.get("isAlert"));
        assertEquals("MSG", alert.get("sysMessageId"));
        assertEquals("Expired", alert.get("message"));
    }

    @Test
    void blCheckPolicyExpired_outpatient_branch() {
        String facilityId = "FAC";
        String episodeType = "O";
        String languageId = "EN";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";

        Map<String, Object> interfaceResult = new HashMap<>();
        interfaceResult.put("BL_VERSION", Defaultvalues.APPLICATION_VERSION);

        Map<String, Object> visitFinDetails = new HashMap<>();
        visitFinDetails.put("isAlert", false);
        visitFinDetails.put("sysMessageId", null);
        visitFinDetails.put("message", null);

        when(registrationServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(interfaceResult);

        CheckPolicyExpiredServiceImpl spyService = spy(service);
        doReturn(visitFinDetails).when(spyService).getVisitFinDetails(facilityId, episodeId, visitId, patientId, languageId);

        Map<String, Object> result = spyService.blCheckPolicyExpired(facilityId, episodeType, languageId, episodeId, visitId, patientId);

        assertNotNull(result);
        assertTrue(result.containsKey("alert"));
        Map<String, Object> alert = (Map<String, Object>) result.get("alert");
        assertEquals(false, alert.get("isAlert"));
        assertNull(alert.get("sysMessageId"));
        assertNull(alert.get("message"));
    }

    @Test
    void blCheckPolicyExpired_nullEpisodeType_branch() {
        String facilityId = "FAC";
        String episodeType = null;
        String languageId = "EN";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";

        Map<String, Object> interfaceResult = new HashMap<>();
        interfaceResult.put("BL_VERSION", Defaultvalues.APPLICATION_VERSION);

        when(registrationServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(interfaceResult);

        Map<String, Object> result = service.blCheckPolicyExpired(facilityId, episodeType, languageId, episodeId, visitId, patientId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void blCheckPolicyExpired_differentBlVersion_branch() {
        String facilityId = "FAC";
        String episodeType = "I";
        String languageId = "EN";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";

        Map<String, Object> interfaceResult = new HashMap<>();
        interfaceResult.put("BL_VERSION", "DIFFERENT");

        when(registrationServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(interfaceResult);

        Map<String, Object> result = service.blCheckPolicyExpired(facilityId, episodeType, languageId, episodeId, visitId, patientId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }



    @Test
    void blCheckPolicyExpired_nullInterfaceResult_branch() {
        String facilityId = "FAC";
        String episodeType = "I";
        String languageId = "EN";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";

        when(registrationServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(null);

        Map<String, Object> result = service.blCheckPolicyExpired(facilityId, episodeType, languageId, episodeId, visitId, patientId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getVisitFinDetails_alert_false_branch() {
        String facilityId = "FAC";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";
        String languageId = "EN";

        // Prepare DB result: no error, no sysMessageId, no errorText
        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "0"); // Not "10"
        dbResult.put("P_SYS_MESSAGE_ID", null);
        dbResult.put("P_ERROR_TEXT", null);

        // Simulate no policy expiry
        when(registrationServiceImpl.checkPolicyExpiry()).thenReturn(null);

        // Use mockito-inline to mock SimpleJdbcCall construction
        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {

            Map<String, Object> result = service.getVisitFinDetails(facilityId, episodeId, visitId, patientId, languageId);

            assertNotNull(result);
            assertEquals(false, result.get("isAlert"));
            assertNull(result.get("sysMessageId"));
            assertNull(result.get("message"));
        }
    }


    @Test
    void getVisitFinDetails_alert_true_branch() {
        String facilityId = "FAC";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "0");
        dbResult.put("P_SYS_MESSAGE_ID", null);
        dbResult.put("P_ERROR_TEXT", null);

        when(registrationServiceImpl.checkPolicyExpiry()).thenReturn("EXPIRED");
        when(registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, languageId)).thenReturn("expired msg");

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            Map<String, Object> result = service.getVisitFinDetails(facilityId, episodeId, visitId, patientId, languageId);
            assertNotNull(result);
            assertEquals(true, result.get("isAlert"));
            assertEquals("EXPIRED", result.get("sysMessageId"));
            assertTrue(((String) result.get("message")).contains(ErrorCodes.ERROR_RL7160));
            assertTrue(((String) result.get("message")).contains("expired msg"));
        }
    }
    @Test
    void getVisitFinDetails_sysMessageId_error() {
        String facilityId = "FAC";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "ERR");
        dbResult.put("P_SYS_MESSAGE_ID", "SYSMSG");
        dbResult.put("P_ERROR_TEXT", "errtxt");

        when(registrationServiceImpl.getErrorMessageByErrorCode("ERR", languageId)).thenReturn("err msg");

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    service.getVisitFinDetails(facilityId, episodeId, visitId, patientId, languageId));
            assertEquals("ERR", ex.getErrorCode());
            assertEquals("err msg", ex.getExceptionMessage()); // <-- FIXED
        }
    }

    @Test
    void getVisitFinDetails_errorCode10_withErrorText() {
        String facilityId = "FAC";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "10");
        dbResult.put("P_SYS_MESSAGE_ID", null);
        dbResult.put("P_ERROR_TEXT", "errtxt");

        when(registrationServiceImpl.getErrorMessageByErrorCode("10", languageId)).thenReturn("err 10");

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    service.getVisitFinDetails(facilityId, episodeId, visitId, patientId, languageId));
            assertEquals("10", ex.getErrorCode());
            assertEquals("err 10", ex.getExceptionMessage()); // <-- FIXED
        }
    }

    @Test
    void getEpisodeFinDetails_sysMessageId_error() {
        String facilityId = "FAC";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "ERR");
        dbResult.put("P_SYS_MESSAGE_ID", "SYSMSG");
        dbResult.put("P_ERROR_TEXT", "errtxt");

        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), anyString())).thenReturn("err msg");

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    service.getEpisodeFinDetails(facilityId, languageId));
            assertEquals("ERR", ex.getErrorCode());
            assertEquals("err msg", ex.getExceptionMessage());
        }
    }

    @Test
    void getEpisodeFinDetails_errorCode10_withErrorText() {
        String facilityId = "FAC";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "10");
        dbResult.put("P_SYS_MESSAGE_ID", null);
        dbResult.put("P_ERROR_TEXT", "errtxt");

        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), anyString())).thenReturn("err 10");

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            BusinessException ex = assertThrows(BusinessException.class, () ->
                    service.getEpisodeFinDetails(facilityId, languageId));
            assertEquals("10", ex.getErrorCode());
            assertEquals("err 10", ex.getExceptionMessage());
        }
    }

    @Test
    void getEpisodeFinDetails_alert_true_branch() {
        String facilityId = "FAC";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "0");
        dbResult.put("P_SYS_MESSAGE_ID", null);
        dbResult.put("P_ERROR_TEXT", null);

        when(registrationServiceImpl.checkPolicyExpiry()).thenReturn("EXPIRED");
        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), anyString())).thenReturn("expired msg");

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            Map<String, Object> result = service.getEpisodeFinDetails(facilityId, languageId);
            assertNotNull(result);
            assertEquals(true, result.get("isAlert"));
            assertEquals("EXPIRED", result.get("sysMessageId"));
            assertTrue(((String) result.get("Message")).contains("expired msg"));
        }
    }

    @Test
    void getEpisodeFinDetails_alert_false_branch() {
        String facilityId = "FAC";
        String languageId = "EN";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("errorCode", "0");
        dbResult.put("P_SYS_MESSAGE_ID", null);
        dbResult.put("P_ERROR_TEXT", null);

        when(registrationServiceImpl.checkPolicyExpiry()).thenReturn(null);

        try (MockedConstruction<SimpleJdbcCall> ignored = mockConstruction(SimpleJdbcCall.class,
                (mock, context) -> {
                    when(mock.withCatalogName(anyString())).thenReturn(mock);
                    when(mock.withProcedureName(anyString())).thenReturn(mock);
                    when(mock.declareParameters(any(), any(), any(), any(), any())).thenReturn(mock);
                    when(mock.execute(any(MapSqlParameterSource.class))).thenReturn(dbResult);
                })) {
            Map<String, Object> result = service.getEpisodeFinDetails(facilityId, languageId);
            assertNotNull(result);
            assertEquals(false, result.get("isAlert"));
            assertNull(result.get("sysMessageId"));
            assertNull(result.get("Message"));
        }
    }

    @Test
    void blCheckPolicyExpired_shouldThrowBusinessException_onException() {
        String facilityId = "FAC";
        String episodeType = "I";
        String languageId = "EN";
        Long episodeId = 1L, visitId = 2L;
        String patientId = "PAT";

        // Simulate an exception in the try block (e.g., from interfaceCheckInstall)
        when(registrationServiceImpl.interfaceCheckInstall(facilityId))
                .thenThrow(new RuntimeException("Simulated error"));

        // Make sure error message lookup returns a value
        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), anyString()))
                .thenReturn("Policy check failed");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.blCheckPolicyExpired(facilityId, episodeType, languageId, episodeId, visitId, patientId)
        );

        assertEquals(String.valueOf(HttpStatus.NOT_FOUND.value()), ex.getErrorCode());
        assertNotNull(ex.getExceptionMessage());
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_BL0633));
        assertTrue(ex.getExceptionMessage().contains("Policy check failed"));
    }
}