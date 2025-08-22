package com.result.service.impl;

import com.result.constant.Variables;
import com.result.dto.ResultTextResponseDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.ResultTextCodeLangView;
import com.result.model.RlResultNotifyCodeLangVw;
import com.result.model.SmApplUserLangVw;
import com.result.repository.RLResultTextForTestRepository;
import com.result.repository.RlResultNotifyCodeLangVwRepository;
import com.result.repository.SmApplUserLangVwRepository;
import com.result.repository.SmMessageViewRepository;
import com.result.repository.SyUserLangVwRepository;
import com.result.service.ResultEntryErrorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Service
public class ResultEntryErrorServiceImpl implements ResultEntryErrorService {
    private final SmMessageViewRepository smMessageViewRepository;
    private final SyUserLangVwRepository syUserLangVwRepository;
    private final SmApplUserLangVwRepository smApplUserLangVwRepository;
    private final RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
    private final RLResultTextForTestRepository rlResultTextForTestRepository;

    @Override
    public String handleNotifyByError(String notifyBy, String notifyTo, String facilityId, String languageId) {
        if (notifyBy == null || notifyBy == "") {
            log.error("NotifyBy is null for notifyTo: {}, facilityId: {}", notifyTo, facilityId);
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7738, languageId);
            errorMessage = ErrorCodes.ERROR_RL7738 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        String status =  checkNotifyUser(notifyBy, facilityId, languageId);
        if (Variables.N.equalsIgnoreCase(status)) {
            log.error("Notify user check failed: status is 'N' for notifyBy: {}, facilityId: {}, languageId: {}",
                    notifyBy, facilityId, languageId);
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7736, languageId);
            errorMessage = ErrorCodes.ERROR_RL7736 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        if (notifyBy.equals(notifyTo)) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7732, languageId);
            errorMessage = ErrorCodes.ERROR_RL7732 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        return Variables.SUCCESS;
    }

    @Override
    public String handleNotifyToError(String notifyBy, String notifyTo, String facilityId, String languageId) {
        if (notifyTo == null || notifyTo == "") {
            log.error("Notification target (notifyTo) is null. notifyBy: {}, facilityId: {}", notifyBy, facilityId);
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7739, languageId);
            errorMessage = ErrorCodes.ERROR_RL7739 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        String status = checkNotifyInformTo(notifyTo, languageId);
        if (Variables.N.equalsIgnoreCase(status)) {
            log.error("Invalid notification user. checkNotifyInformTo returned 'N'. notifyTo: {}, facilityId: {}, languageId: {}",
                    notifyTo, facilityId, languageId);
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7737, languageId);
            errorMessage = ErrorCodes.ERROR_RL7737 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }else if (Variables.D.equalsIgnoreCase(status)) {
            log.error("Notification user is deactivated. Status 'D'. notifyTo: {}, facilityId: {}, languageId: {}",
                    notifyTo, facilityId, languageId);
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1022, languageId);
            errorMessage = ErrorCodes.ERROR_RL1022 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        if (notifyTo.equals(notifyBy)) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7732, languageId);
            errorMessage = ErrorCodes.ERROR_RL7732 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        log.debug("Notification user is valid. notifyTo: {}, facilityId: {}, languageId: {}", notifyTo, facilityId, languageId);
        return Variables.SUCCESS;
    }

    @Override
    public String handleNotifyCodeError(String notifyTextCode, String sectionCode, String languageId) {

        if (notifyTextCode != null && !notifyTextCode.isEmpty()) {
            Map<String, Object> resultMap = getNotifyText(notifyTextCode, sectionCode, languageId);
            if (resultMap != null && resultMap.get("status") != null) {
                String status = resultMap.get("status").toString();
                if (Variables.N.equalsIgnoreCase(status)) {
                    log.error("Invalid notification text code. getNotifyText returned status 'N'. notifyTextCode: {}, sectionCode: {}, languageId: {}",
                            notifyTextCode, sectionCode, languageId);
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7733, languageId);
                    errorMessage = ErrorCodes.ERROR_RL7733 + "- " + errorMessage;
                    throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
                }else if (Variables.S.equalsIgnoreCase(status)) {
                    log.error("Notification text code is suppressed. getNotifyText returned status 'S'. notifyTextCode: {}, sectionCode: {}, languageId: {}",
                            notifyTextCode, sectionCode, languageId);
                    String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7734, languageId);
                    errorMessage = ErrorCodes.ERROR_RL7734 + "- " + errorMessage;
                    throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
                }
            }
        }

        return Variables.SUCCESS;
    }

    /**
     * Handles notification errors based on the result text code, test code, and language ID.
     *
     * This method retrieves the result text using the provided parameters and checks the status.
     * If the status is 'N', it throws a `BusinessException` with error code `RL1087`,
     * and if the status is 'S', it throws a `BusinessException` with error code `RL1088`.
     *
     * @param resultTextCode The result text code to validate.
     * @param testCode The test code to fetch associated result text information.
     * @param languageId The language ID to retrieve the appropriate error messages.
     *
     * @return A success message if no errors occur (i.e., status is neither 'N' nor 'S').
     *
     * @throws BusinessException if the status is 'N' or 'S', an error with the corresponding error code will be thrown.
     *
     * @see BusinessException
     */
    @Override
    public String handleResultTextError(String resultTextCode, String testCode, String languageId) {
        ResultTextResponseDTO response = getResultText(resultTextCode, testCode, languageId);
        String status = response != null ? response.getStatus() : null;
        if (Variables.N.equalsIgnoreCase(status)) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1087, languageId);
            errorMessage = ErrorCodes.ERROR_RL1087 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        } else if (Variables.S.equalsIgnoreCase(status)) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1088, languageId);
            errorMessage = ErrorCodes.ERROR_RL1088 + "- " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), errorMessage);
        }
        return Variables.SUCCESS;
    }

    @Override
    public String checkDuplicateResultTextCodes(List<String> resultTextCodes, String languageId) {
        String status = checkDuplicateTextCode(resultTextCodes);
        if (Variables.Y.equalsIgnoreCase(status == null ? "N" : status)) {
            String errorMessage = getErrorMessageByErrorCode(ErrorCodes.ERROR_RL5123, languageId);
            errorMessage = ErrorCodes.ERROR_RL5123 + " - " + errorMessage;
            throw new BusinessException(String.valueOf(HttpStatus.CONFLICT.value()), errorMessage);
        }
        return Variables.SUCCESS;
    }

    /**
     * Retrieves result text information for a given test and result text code with respect to a specific language.
     * <p>
     * The logic first checks if the test code has any result text defined. If no result text is present (count = 0),
     * it fetches the result text without validation. Otherwise, it retrieves the result text with validation.
     * </p>
     * procedure name GET_RESULT_TEXT
     * @param resultTextCode the result text code to lookup
     * @param testCode       the test code associated with the result text
     * @param languageId     the language ID for localized result text
     * @return a {@link ResultTextResponseDTO} containing the result text information, or default values if not found
     */
    private ResultTextResponseDTO getResultText(String resultTextCode, String testCode, String languageId) {
        long count = 0;
        ResultTextResponseDTO response = new ResultTextResponseDTO();
        resultTextCode = StringUtils.hasText(resultTextCode) ? resultTextCode.toUpperCase() : resultTextCode;
        try {
            log.debug("Checking result text count for testCode: {}", testCode);
            count = rlResultTextForTestRepository.countResultTextByTestCode(testCode);
            log.debug("Result text count: {}", count);
        } catch (Exception e) {
            count = 0;
            log.error("Error while counting result text for testCode {}: {}", testCode, e.getMessage(), e);
        }

        try {
            List<Object[]> resultList;
            if (count == 0) {
                log.debug("Fetching result text without validation for testCode: {}, resultTextCode: {}, languageId: {}",
                        testCode, resultTextCode, languageId);
                resultList = rlResultTextForTestRepository
                        .findResultTextWithoutValidation(testCode, resultTextCode, languageId);
            } else {
                log.debug("Fetching result text with validation for testCode: {}, resultTextCode: {}, languageId: {}",
                        testCode, resultTextCode, languageId);
                resultList = rlResultTextForTestRepository
                        .findResultTextWithValidation(testCode, resultTextCode, languageId);
            }
            if (resultList != null && !resultList.isEmpty() && resultList.get(0).length > 0) {
                Object[] row = resultList.get(0);  // assuming you're expecting a single row
                response.setResultText(row.length > 0 && row[0] != null ? row[0].toString() : "");
                response.setShortDesc(row.length > 1 && row[1] != null ? row[1].toString() : "");
                response.setCancerRegisterYn(row.length > 2 && row[2] != null ? row[2].toString() : "");
                response.setStatus(row.length > 3 && row[3] != null ? row[3].toString() : "");
                response.setDiagnosisYn(row.length > 4 && row[4] != null ? row[4].toString() : "");
                log.debug("Result text retrieved successfully for resultTextCode: {}", resultTextCode);
                return response;
            } else {
                log.debug("No result text found for resultTextCode: {}", resultTextCode);
                //ResultTextResponseDTO response = new ResultTextResponseDTO();
                response.setStatus(Variables.N);
                return response;
            }
        } catch (EmptyResultDataAccessException e) {
            log.debug("Empty result from DB for resultTextCode: {} - {}", resultTextCode, e.getMessage());
            response.setStatus(Variables.N);
        }

        return response;
    }


    /**
     * Checks whether a user is eligible to receive notifications based on their user ID, facility ID, and language ID.
     *
     * <p>This method queries the SY_USER_LANG_VW view through the repository. If a valid user record exists
     * (i.e., count > 0), it returns 'Y' (Yes); otherwise, it returns 'N' (No).</p>
     * procedure name : CHECK_NOTIFY_USER
     * @param notifyTo   the user ID to check
     * @param facilityId the facility ID to filter the user
     * @param languageId the language ID to filter the user
     * @return "Y" if a valid user exists for notification, "N" otherwise
     */
    public String checkNotifyUser(String notifyTo, String facilityId, String languageId) {
        log.debug("Checking notify eligibility for notifyTo: {}, facilityId: {}, languageId: {}",
                notifyTo, facilityId, languageId);

        int count = syUserLangVwRepository.countValidNotifyUsers(notifyTo, facilityId, languageId);

        String result = count > 0 ? Variables.Y : Variables.N;
        log.debug("Notify check result for user {}: {}", notifyTo, result);

        return result;
    }

    /**
     * Checks if the given user (notifyTo) is eligible to be notified in the specified language.
     *
     * <p>This method checks for the existence of a user in the {@code SmApplUserLangVw} view with
     * the effective status 'E'. If the user is found and has status 'E', returns 'Y'. Otherwise,
     * returns the actual effective status or 'N' if not found.</p>
     * procedure name : CHECK_NOTIFY_INFORM_TO
     * @param notifyTo   the user ID to notify
     * @param languageId the language ID to check for the user
     * @return 'Y' if the user is active and eligible for notification, otherwise 'N' or actual status
     * @throws DataAccessException if a data access error occurs
     */
    public String checkNotifyInformTo(String notifyTo, String languageId) throws DataAccessException {
        log.debug("Checking notification eligibility for userId: {}, languageId: {}", notifyTo, languageId);

        String mstat = Variables.N;

        Optional<SmApplUserLangVw> userOpt = smApplUserLangVwRepository
                .findByApplUserIdAndLanguageId(notifyTo, languageId);

        if (userOpt.isPresent()) {
            String effStatus = userOpt.get().getEffStatus();
            log.debug("User found with effStatus: {}", effStatus);

            if (Variables.E.equalsIgnoreCase(effStatus)) {
                mstat = Variables.Y;
                log.info("User {} is eligible for notification.", notifyTo);
            } else {
                mstat = effStatus;
                log.info("User {} is not eligible (status: {}).", notifyTo, effStatus);
            }
        } else {
            log.warn("User {} not found for language {}", notifyTo, languageId);
            mstat = Variables.N;
        }

        log.debug("Final notification status for user {}: {}", notifyTo, mstat);
        return mstat;
    }

    private String getErrorMessageByErrorCode(String errorCode, String languageId) {
        String errorMessage;
        try {
            errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
        } catch (Exception e) {
            log.error("Failed to retrieve error message from repository for code {}. Falling back to default message.",
                    errorCode, e);
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }

    /**
     * Retrieves the notification text, short description, and status for the given notify code, section code, and language.
     *
     * <p>This method queries the `RlResultNotifyCodeLangVw` view to fetch the matching record based on the inputs.
     * If a matching record is found, its details are returned in a map. If not found, a map with status 'N' is returned.</p>
     * procedure name : GET_NOTIFY_TEXT
     * @param notifyTextCode the result notification code
     * @param sectionCode    the section code
     * @param languageId     the language ID
     * @return a map containing keys: "notifyText", "shortDesc", "status" or "STATUS"='N' if no match found
     * @throws DataAccessException in case of database access issues
     */
    public Map<String, Object> getNotifyText(String notifyTextCode, String sectionCode, String languageId)
            throws DataAccessException {

        log.debug("Fetching notify text for notifyTextCode: {}, sectionCode: {}, languageId: {}",
                notifyTextCode, sectionCode, languageId);

        Map<String, Object> result = new HashMap<>();

        Optional<RlResultNotifyCodeLangVw> optional = rlResultNotifyCodeLangVwRepository
                .findBySectionCodeAndResultNotifyCodeAndLanguageId(sectionCode, notifyTextCode, languageId);

        if (optional.isPresent()) {
            RlResultNotifyCodeLangVw notifyRecord = optional.get();
            result.put("notifyText", notifyRecord.getNotifyText());
            result.put("shortDesc", notifyRecord.getShortDesc());
            result.put("status", notifyRecord.getStatus());

            log.debug("Notify record found: notifyText={}, shortDesc={}, status={}",
                    notifyRecord.getNotifyText(), notifyRecord.getShortDesc(), notifyRecord.getStatus());
        } else {
            result.put("status", Variables.N);
            log.debug("No notify record found. Returning status=N");
        }

        return result;
    }

    /**
     * Checks whether the provided list of resultTextCodes contains any duplicates.
     * Procedure CHECK_DUP_TEXTBLK
     * @param resultTextCodes List of result text codes to check
     * @return "Y" if duplicates are found, "Y" otherwise
     */
     private String checkDuplicateTextCode(List<String> resultTextCodes) {
        log.debug("Checking for duplicate resultTextCodes in the provided list.");

        if (resultTextCodes == null || resultTextCodes.isEmpty()) {
            log.warn("Received null or empty list of resultTextCodes.");
            return Variables.N; // Treat empty or null as no duplicates
        }

        for (String code : resultTextCodes) {
            if (Collections.frequency(resultTextCodes, code) > 1) {
                log.info("Duplicate found for resultTextCode: {}", code);
                return Variables.Y;
            }
        }

        log.debug("No duplicates found in the resultTextCodes list.");
        return Variables.N;
    }
    /**
     * Retrieves the long description for the specified user marker code.
     *
     * <p>This method looks up the `long_desc` field from the `rl_user_marker_lang_vw` view
     * using the given facility ID, user marker code, and language ID. If no matching record
     * is found, it throws a {@link BusinessException} with a specific error code.</p>
     *
     * @param userMarkerCode the code representing the user marker; must not be null or empty
     * @param facilityId     the ID of the operating facility used to filter the data
     * @param languageId     the language identifier for retrieving the localized description
     * @return the long description if found, or {@code null} if the input is empty or null
     * @throws BusinessException if no data is found for the provided parameters
     */
    @Override
    public String getLongDescByUserMarker(String userMarkerCode, String facilityId, String languageId) throws DataAccessException {

        log.debug("Fetching long description for userMarkerCode: {}, facilityId: {}, languageId: {}",
                userMarkerCode, facilityId, languageId);

        if (userMarkerCode == null || userMarkerCode.isBlank()) {
            log.warn("Validation failed: userMarkerCode is null or blank");
            return null;
        }

        String longDesc = rlResultNotifyCodeLangVwRepository.findLongDescByFacilityCodeAndMarkerCode(
                    facilityId, userMarkerCode, languageId
            );
        if (longDesc == null || longDesc.isEmpty()) {
            log.error("No long description found for userMarkerCode: {}", userMarkerCode);
            throw new BusinessException(ErrorCodes.ERROR_RL7573, ErrorCodes.ERROR_RL7573 + "- "+
                getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7573, languageId));
        }
        log.debug("Successfully retrieved long description for userMarkerCode: {}", userMarkerCode);
        return longDesc;
    }
}
