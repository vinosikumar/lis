package com.first_review.service;

import org.springframework.dao.DataAccessException;

import java.util.Map;

public interface ModificationReasonCodeService {
    Map<String, Object> getModificationReasonCodeDetails(String languageId, String searchKey);
    Map<String, Object> handleCloseButtonInModify(String clinicalDescription, String code, String callingForm, String userId, String languageId) throws DataAccessException;

}
