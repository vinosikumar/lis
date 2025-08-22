package com.result.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.result.dto.DropdownItem;
import com.result.dto.FormInitRequestDTO;

public interface PatientDemoGraphicsService {

    Map<String, Object> getAgeDetails(LocalDate dob, LocalDate specRegDate);

    Map<String, Object> getIpOpDetails(String patientId, Long episodeId, String epType, Long visitTrf,
                                       String orderedFacilityId, String defaultFacilityId);

    Map<String, Object> getMaritalStatusDetails(String vCode, String languageId);

    String getPhysicianName(String physicianId, String episodeType, String facilityId, String languageId);

    String getFacilityNameByFacilityId(String facilityId, String languageId);

    String getSourceDescription(String type, String code, String languageId, String orderedFacilityId,
                                String parameterFacilityId);

    Map<String, List<DropdownItem>> populateListInCurrentFunction(String functionId, String languageId);

    Map<String, Object> fetchInOutPatientDetails(String patientId, String languageId, LocalDate specRegDate);

    Map<String, Object> fetchReferralPatientDetails(String patientId, String languageId, LocalDate specRegDate);

    Map<String, Object> formInit(FormInitRequestDTO formInitRequestDTO);
}
