package com.registration.service.impl;

import static com.registration.constant.Defaultvalues.APPLICATION_VERSION;

import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.service.CheckPolicyExpiredService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckPolicyExpiredServiceImpl implements CheckPolicyExpiredService {

	private final JdbcTemplate jdbcTemplate;
	private final RegistrationServiceImpl registrationServiceImpl;
    public static final String ALERT = "isAlert";
    public static final String MESSAGE = "message";
	public static final String ERROR_CODE = "errorCode";
    public static final String DB_ERROR_CODE ="errorCode";


    /**
    * Service to handle charge-based validations using the stored procedure BL_VALIDATE_CHARGE_BASED.
    * This service calls a database procedure to validate charge-based policies.
    *
    * Related DB Trigger: WHEN VALIDATE TRIGGER
    * Related Procedure: BL_CHECK_POLICY_EXPIRED
    */
    public Map<String, Object> blCheckPolicyExpired(String facilityId, String episodeType,
        String languageId,
        Long episodeId, Long visitId, String patientId) {
        try {
            Map<String, Object> responseMap = new HashMap<>();
            Map<String, Object> alertMap = new HashMap<>();
            Map<String, Object> resultMap = registrationServiceImpl.interfaceCheckInstall(facilityId);
            String blVersion = resultMap != null ? (String) resultMap.get("BL_VERSION") : null;
            String iEpisodeType = episodeType != null ? episodeType : "E";
            if (blVersion != null && blVersion.equals(APPLICATION_VERSION) && iEpisodeType.equals(
                "I")) {
                Map<String, Object> visitFinDetails = getEpisodeFinDetails(facilityId, languageId);
                alertMap.put(ALERT, visitFinDetails.get(ALERT));
                alertMap.put("sysMessageId", visitFinDetails.get("sysMessageId"));
                alertMap.put(MESSAGE, visitFinDetails.get(MESSAGE));
                responseMap.put("alert", alertMap);
            }
            if (blVersion != null && blVersion.equals(APPLICATION_VERSION) && iEpisodeType.equals(
                "O")) {
                Map<String, Object> visitFinDetails = getVisitFinDetails(facilityId, episodeId,
                    visitId, patientId,
                    languageId);
                alertMap.put(ALERT, visitFinDetails.get(ALERT));
                alertMap.put("sysMessageId", visitFinDetails.get("sysMessageId"));
                alertMap.put(MESSAGE, visitFinDetails.get(MESSAGE));
                responseMap.put("alert", alertMap);
            }
            return responseMap;
        } catch (Exception e) {
            log.error("Error checking policy expiry for facilityId: {} and episodeType: {}",
                facilityId, episodeType,
                e);
            String errorMessage = ErrorCodes.ERROR_BL0633 + "- "
                + registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_BL0633, languageId);
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);

        }
    }

    /* DATABASE PROCEDURE NAME : BL_PROC_ITEM_VALIDATIONS_MP.GET_VISIT_FIN_DTLS */
    public Map<String, Object> getVisitFinDetails(String facilityId, Long episodeId, Long visitId,
        String patientId,
        String languageId) {
        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate).withCatalogName(
                "BL_PROC_ITEM_VALIDATIONS_MP")
            .withProcedureName("GET_VISIT_FIN_DTLS") // Procedure name
            .declareParameters(new SqlParameter("P_FACILITY_ID", Types.VARCHAR),
                new SqlParameter("P_EPISODE_ID", Types.BIGINT),
                new SqlParameter("P_VISIT_ID", Types.BIGINT),
                new SqlOutParameter(ERROR_CODE, Types.VARCHAR),
                new SqlOutParameter("P_SYS_MESSAGE_ID", Types.VARCHAR),
                new SqlOutParameter("P_ERROR_TEXT", Types.VARCHAR),
                new SqlParameter("P_PATIENT_ID", Types.VARCHAR));

        // Set input parameters
        MapSqlParameterSource paramSource = new MapSqlParameterSource().addValue("P_FACILITY_ID",
                facilityId)
            .addValue("P_EPISODE_ID", episodeId).addValue("P_VISIT_ID", visitId)
            .addValue("P_PATIENT_ID", patientId);

        // Execute the stored procedure
        Map<String, Object> result = jdbcCall.execute(paramSource);

        String errCode = (String) result.get(ERROR_CODE);
        String sysMessageId = (String) result.get("P_SYS_MESSAGE_ID");
        String errorText = (String) result.get("P_ERROR_TEXT");

        if (sysMessageId != null) {
            String errorMessage = registrationServiceImpl.getErrorMessageByErrorCode(errCode, languageId);
            throw new BusinessException(errCode, errorMessage);
        }
        if (errCode.equals("10") && errorText != null) {
            String errorMessage = registrationServiceImpl.getErrorMessageByErrorCode(errCode, languageId);
            throw new BusinessException(errCode, errorMessage);
        }
        Map<String, Object> responseMap = new HashMap<>();
        sysMessageId = registrationServiceImpl.checkPolicyExpiry();
        if (sysMessageId != null) {
            String errorMessage = ErrorCodes.ERROR_RL7160 + "- "
                + registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, languageId);
            responseMap.put(ALERT, true);
            responseMap.put("sysMessageId", sysMessageId);
            responseMap.put(MESSAGE, errorMessage);
            return responseMap;
        }
        responseMap.put(ALERT, false);
        responseMap.put("sysMessageId", sysMessageId);
        responseMap.put(MESSAGE, null);
        return responseMap;
    }

    /* DATABASE PROCEDURE NAME : BL_PROC_ITEM_VALIDATIONS_MP.GET_EPISODE_FIN_DTLS */
    public Map<String, Object> getEpisodeFinDetails(String facilityId, String languageId) {
        Map<String, Object> responseMap = new HashMap<>();
        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate).withCatalogName(
                "BL_PROC_ITEM_VALIDATIONS_MP")
            .withProcedureName("GET_EPISODE_FIN_DTLS")
            .declareParameters(new SqlParameter("P_FACILITY_ID", Types.VARCHAR),
                new SqlParameter("P_EPISODE_ID", Types.BIGINT),
                new SqlOutParameter(DB_ERROR_CODE, Types.VARCHAR),
                new SqlOutParameter("P_SYS_MESSAGE_ID", Types.VARCHAR),
                new SqlOutParameter("P_ERROR_TEXT", Types.VARCHAR));
        Map<String, Object> result = jdbcCall
            .execute(new MapSqlParameterSource().addValue("P_FACILITY_ID", facilityId)
                .addValue("P_EPISODE_ID", 0));
        // Get output values
        String errCode = (String) result.get(ERROR_CODE);
        String sysMessageId = (String) result.get("P_SYS_MESSAGE_ID");
        String errorText = (String) result.get("P_ERROR_TEXT");
        // If there's an error, throw a BusinessException
        if (sysMessageId != null) {
            String errorMessage = registrationServiceImpl.getErrorMessageByErrorCode(errCode, languageId);
            throw new BusinessException(errCode, errorMessage);
        }
        if (errCode.equals("10") && errorText != null) {
            String errorMessage = registrationServiceImpl.getErrorMessageByErrorCode(errCode, languageId);
            throw new BusinessException(errCode, errorMessage);
        }
        sysMessageId = registrationServiceImpl.checkPolicyExpiry();
        if (sysMessageId != null) {
            String errorMessage = ErrorCodes.ERROR_RL7160 + "- "
                + registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, languageId);
            responseMap.put(ALERT, true);
            responseMap.put("sysMessageId", sysMessageId);
            responseMap.put("Message", errorMessage);
            return responseMap;
        }
        responseMap.put(ALERT, false);
        responseMap.put("sysMessageId", sysMessageId);
        responseMap.put("Message", null);
        return responseMap;
    }
}
