package com.facility.service;


import java.util.List;
import java.util.Map;

/**
 * Service interface for UserFacility.
 */
public interface FacilityService {

    List<String> getFacilityIds(String respId, String applUserId);

    Map<String, Object> getPerformSiteDescription(String facilityId, String languageId, String sectionCode, String performSiteCode, String ndLocAccessType, String userId);

    String getFacilityNameByFacilityId(String facilityId);

    String getSiteLangDetails(String facilityId, String siteCode, String languageId);

}
