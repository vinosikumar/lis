package com.first_review.service;

import com.first_review.dto.DetailBlockDTO;
import org.springframework.dao.DataAccessException;

public interface InvestigationDetailService {
    String resultCommentCriticalCheck(String testCode, String pResultCommentCode) throws DataAccessException;

    String checkNumResultChangedYn(DetailBlockDTO detailBlk, String vNumResultChangedYn);
    public void getProitityStatTime(String specimenNo, String facilityId, String patientId, String sectionCode, String urgentIndicator) throws DataAccessException;
}
