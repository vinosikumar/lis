package com.registration.service;

import java.io.IOException;

public interface PostInsertDetailBlkService {
    void postinsertDetailBlock(String patientId, String specimenNo, String testCode, String facilityId, String userId, String sectionCode, String workStationNumber) throws IOException, InterruptedException;
}
