package com.result.service;

import com.result.dto.SequenceTypesProjection;

import java.util.Map;

public interface FirstLevelReviewFormService {

    SequenceTypesProjection getHistoSeqType();

    Map<String,Object> getScreenPatientId(String operationModules);

    public String getScreenDonorId(String operationalModules);
}


