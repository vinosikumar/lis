package com.result.service;

import java.io.IOException;
import java.util.Map;

public interface TriggerService {
    Map<String, Object> preQuery(String facilityId, String userId, String performSiteCode, String languageId, String specimenNo,String workGroupCode, String requestFlag, String wsNo) throws IOException, InterruptedException;
    Map<String, Object> postQuery(String facilityId, String userId, String performSiteCode, String languageId, String specimenNo, String workStationNo) throws IOException, InterruptedException;
    public String getSectionCodeBySpecimen(Long specimenNo,String languageId);
}
