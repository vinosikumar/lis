package com.result.service;

import com.result.dto.ResultTextResponseDTO;
import org.springframework.dao.DataAccessException;

import java.util.List;

public interface ResultEntryErrorService {
    String handleNotifyByError(String notifyBy, String notifyTo, String facilityId, String languageId );
    String handleNotifyToError(String notifyBy, String notifyTo, String facilityId, String languageId );
    String handleNotifyCodeError(String notifyTextCode, String sectionCode, String languageId);
    String handleResultTextError(String resultTextCode, String testCode, String languageId);
    String checkDuplicateResultTextCodes(List<String> resultTextCodes, String languageId);
    String getLongDescByUserMarker(String userMarkerCode, String facilityId, String languageId) throws DataAccessException;
}
