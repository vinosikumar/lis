package com.result.service;

import com.result.dto.FlPreQueryDto;

import java.io.IOException;
import java.util.Map;

public interface SpecUnitScreenLogonValService {

    void specimenUnitLogonValidation(FlPreQueryDto preQueryDto, Map<String,Object> result) throws IOException, InterruptedException;

    void populateQueryDetails(Map<String,Object> result,String unitNo,String facilityId,String userId,String unitSectionCode,String sectionCode, String languageId) throws IOException, InterruptedException;

    String[] getSpecimenNoForUnit(String specimenNo, String operatingFacilityId);

    String[] getSpecimenNoForUnitBt(String specimenNo, String operatingFacilityId);
}
