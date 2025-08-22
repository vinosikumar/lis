package com.registration.service;

import com.registration.dto.SubmitRegistrationRequestDTO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface PostFormsCommitService {

    void postFormsCommit(SubmitRegistrationRequestDTO registrationRequest, String languageId) throws IOException, InterruptedException ;

    Map<String, Object> genNumericSeries(String alphaSeq, int vSeq);
    void insRlTestResForDupTest(String patientId, String specimenNo, String sectionCode, List<String> listOfTestCode, String facilityId, String languageId);
  
}
