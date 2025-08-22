package com.registration.service;

import java.util.Map;

public interface PreInsertHeaderService {

    Map<String,Object> genTaskSequence(String specimenNo, String facilityId, String sampleId);

    void updateNextTransSeq(long vSeqNo, String specimenNo, String facilityId);
    String referredTestYn(String facilityId, String testCode);

    void updateSectionRequestCount(String facilityId, String sectionCode);

    Map<String, Object> selUpdDocNum(String facilityId);
}
