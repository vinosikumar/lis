package com.first_review.service.impl;

import com.emlis.common.service.RecordGroupRedisService;
import com.first_review.enums.YesOrNoValue;
import com.first_review.repository.AccEntityLangRepository;
import com.first_review.service.ModificationReasonCodeService;
import com.first_review.dto.ModificationReasonDetailsDTO;
import com.first_review.exception.BusinessException;
import com.first_review.exception.ErrorCodes;
import com.first_review.repository.RlReasonCodeLangVWRepository;
import com.first_review.repository.SmMessageViewRepository;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class ModificationReasonCodeServiceImpl implements ModificationReasonCodeService {

    private final RlReasonCodeLangVWRepository rlReasonCodeLangVWRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final AccEntityLangRepository accEntityLangRepository;
    private final RecordGroupRedisService recordGroupRedisService;
    private static final String FUNCTION = "FUNCTION";
    private static final String FUN1 = "FUN1";
    private static final String DERIVE1 = "DERIVE1";
    private static final String DERIVE = "DERIVE";


    @Override
    public Map<String, Object> getModificationReasonCodeDetails(String languageId, String searchKey) {
        List<ModificationReasonDetailsDTO> reasonDetails = null;
        Map<String, Object> finalResult = new HashMap<>();
        if (StringUtils.isNotBlank(searchKey)) {
            String uppercaseSearchKey = searchKey.toUpperCase();
            validateRemarkCode(uppercaseSearchKey, languageId);
            reasonDetails = rlReasonCodeLangVWRepository.searchModificationDetails(
                    languageId, uppercaseSearchKey + "%");
        } else {
            reasonDetails = rlReasonCodeLangVWRepository.getModificationDetails(languageId);
        }
        finalResult.put("value", reasonDetails);
        return finalResult;
    }

    public void validateRemarkCode(String remarkCode, String languageId) {
        if (remarkCode != null && !remarkCode.isEmpty()) {
            Map<String, String> result = getModifyReasonDescription(remarkCode, languageId);
            String status = result.get("status");

            if ("N".equals(status)) {
                throw new BusinessException(ErrorCodes.ERROR_RL7149,
                        ErrorCodes.ERROR_RL7149 + ": " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7149, languageId));
            } else if ("S".equals(status)) {
                throw new BusinessException(ErrorCodes.ERROR_RL7150,
                        ErrorCodes.ERROR_RL7150 + ": " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7150, languageId));
            }
        }
    }

    public Map<String, String> getModifyReasonDescription(String remarkCode, String languageId) {
        Map<String, String> response = new HashMap<>();

        try {
            Map<String, Object> result = rlReasonCodeLangVWRepository.findModifyReasonDescription(
                    remarkCode, languageId);

            if (result != null && !result.isEmpty()) {
                response.put("remarkText", result.get("remarkText") != null ? result.get("remarkText").toString() : null);
                response.put("status", result.get("status") != null ? result.get("status").toString() : null);
            } else {
                response.put("status", "N");
            }

        } catch (EmptyResultDataAccessException e) {
            response.put("status", "N");
        } catch (Exception e) {
            throw new BusinessException(ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + ": " + getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId));
        }

        return response;
    }

    public String getErrorMessageByErrorCode(String errorCode, String languageId) {
        String errorMessage;
        try {
            errorMessage = smMessageViewRepository.getErrorMessage(errorCode, languageId);
        } catch (Exception e) {
            log.error(
                    "Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e
            );
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }

    @Override
    public Map<String, Object> handleCloseButtonInModify(String clinicalDescription, String code, String callingForm, String userId, String languageId) throws DataAccessException {
        log.debug("Entered handleCloseButtonInModify with clinicalDescription: {}, code: {}, callingForm: {}, userId: {}", clinicalDescription, code, callingForm, userId);

        Long sequenceNumber = null;
        Map<String, Object> responseMap = new HashMap<>();
        String modifyFlagYn = YesOrNoValue.NO.getValue();

        if (code != null || clinicalDescription != null) {
            log.debug("Non-null code or clinical description detected.");

            if (sequenceNumber == null) {
                log.debug("Generating new sequence number.");
                sequenceNumber = accEntityLangRepository.getSequenceNumber();
                modifyFlagYn = YesOrNoValue.YES.getValue();
                modifyRecordGroup(callingForm, userId);
                deriveModifyRecordGroup(callingForm, userId);
            }

        } else if (clinicalDescription == null && code == null) {
            if (modifyFlagYn.equalsIgnoreCase(YesOrNoValue.YES.getValue())) {
                log.error("Clinical description and code are both null after modification. Throwing BusinessException.");
                throw new BusinessException(ErrorCodes.ERROR_RL7151, ErrorCodes.ERROR_RL7151 + "- " + getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7151, languageId));
            }
        }

//        responseMap.put("HoldButton", "enabled");
        responseMap.put("sequenceNumber", sequenceNumber);

        log.debug("Exiting hanldeCloseButtonInModify with response: {}", responseMap);
        return responseMap;
    }

    private void modifyRecordGroup(String callingForm, String userId) throws DataAccessException {
        log.debug("Entered modifyRecordGroup with callingForm: {}, userId: {}", callingForm, userId);

        String currentDate = String.valueOf(new Date());

        boolean functionExists = recordGroupRedisService.groupExists(FUNCTION, callingForm, userId, currentDate);
        if (functionExists) {
            log.debug("Deleting existing FUNCTION group for callingForm: {}, userId: {}", callingForm, userId);
            recordGroupRedisService.deleteAllRecordRow(FUNCTION, callingForm, userId, currentDate);
        }

        boolean fun1Exists = recordGroupRedisService.groupExists(FUN1, callingForm, userId, currentDate);
        List<Map<String, Object>> fun1Map = recordGroupRedisService.fetchAllRecordRow(FUN1, callingForm, userId, currentDate);
        int fun1Size = fun1Map.size();

        if (fun1Exists && fun1Size > 0) {
            log.debug("FUN1 group exists with {} rows. Starting transfer of rows.", fun1Size);

            AtomicInteger loopCount = new AtomicInteger(1);
            fun1Map.forEach(row -> {
                int currentIndex = loopCount.getAndIncrement();
                Map<String, Object> fetchedRow = recordGroupRedisService.fetchRecordRow(FUN1, callingForm, userId, currentDate, currentIndex);
                recordGroupRedisService.addRowToRecordGroup(FUNCTION, callingForm, userId, currentDate, fetchedRow);
                log.debug("Transferred row at index {} from FUN1 to FUNCTION", currentIndex);			});
        } else {
            log.debug("No rows to transfer. FUN1 group either does not exist or is empty.");
        }

    }
    private void deriveModifyRecordGroup(String callingForm, String userId) throws  DataAccessException{
        log.debug("Entered deriveModifyRecordGroup with callingForm: {}, userId: {}", callingForm, userId);

        String currentDate = String.valueOf(new Date());

        boolean deriveGroupExist = recordGroupRedisService.groupExists(DERIVE, callingForm, userId, currentDate);
        if (deriveGroupExist) {
            log.debug("Deleting existing DERIVE group for callingForm: {}, userId: {}", callingForm, userId);
            recordGroupRedisService.deleteAllRecordRow(DERIVE, callingForm, userId, currentDate);
        }

        boolean deriveGroup1Exist = recordGroupRedisService.groupExists(DERIVE1, callingForm, userId, currentDate);
        List<Map<String, Object>> rowCountListDerive1 = recordGroupRedisService.fetchAllRecordRow(DERIVE1, callingForm, userId, currentDate);
        int derive1Size = rowCountListDerive1.size();

        if (deriveGroup1Exist && derive1Size > 0) {
            log.debug("DERIVE1 group exists with {} rows. Starting data transfer to DERIVE group.", derive1Size);

            AtomicInteger loopCount = new AtomicInteger(1);
            rowCountListDerive1.forEach(row -> {
                int currentIndex = loopCount.getAndIncrement();
                Map<String, Object> fetchedRow = recordGroupRedisService.fetchRecordRow(DERIVE1, callingForm, userId, currentDate, currentIndex);
                recordGroupRedisService.addRowToRecordGroup(DERIVE, callingForm, userId, currentDate, fetchedRow);
                log.debug("Transferred row at index {} from DERIVE1 to DERIVE", currentIndex);
            });
        } else {
            log.debug("No rows to transfer. DERIVE1 group either does not exist or is empty.");
        }

    }

}
