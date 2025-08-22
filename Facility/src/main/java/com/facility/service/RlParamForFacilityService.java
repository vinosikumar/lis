package com.facility.service;

import java.util.Map;

public interface RlParamForFacilityService {

  /**
   * Gets params for facility.
   *
   * @param facilityId the facility id
   * @return the params for facility
   */
  Map<String, String> getParamsForFacility(String facilityId);

  Map<String, String> getFacilityParamsAsMap(String orderedFacilityId, String lSpecimenNoLen);

  String checkParentFacilityExists(String parentFacilityId);

}
