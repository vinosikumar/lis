package com.registration.service;

import com.registration.dto.SampleTaskDtlDTO;
import com.registration.dto.SampleTaskHdrDTO;

public interface InsertSampleService {

    void insertSampleTaskHdr(SampleTaskHdrDTO dto);

    void insertSampleTaskDtl(SampleTaskDtlDTO dto);

    Long getTransactionSeq(Long specimenNo, String facilityId);
} 