package com.facility.service.impl;

import com.facility.exception.ResourceNotFoundException;
import com.facility.model.RlParamForFacility;
import com.facility.repository.RlParamForFacilityRepository;
import com.facility.service.RlParamForFacilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class RlParamForFacilityImpl implements RlParamForFacilityService {

    private final RlParamForFacilityRepository rlParamForFacilityRepository;

    public RlParamForFacilityImpl(RlParamForFacilityRepository rlParamForFacilityRepository) {
        this.rlParamForFacilityRepository = rlParamForFacilityRepository;
    }

  /**
   * Retrieves facility parameters for a given facility ID.
   *
   * <p>This method fetches parameters associated with the specified facility ID from the repository
   * and maps them to a key-value pair structure.</p>
   *
   * <p>Referred procedure: GET_INTERFACE_FLAGS</p>
   *
   * @param facilityId the ID of the facility whose parameters are to be fetched.
   * @return a map containing the facility parameters, where:
   *
   *    regPossibleBeforeCollYn: Indicates if registration is possible before collection
   *    regPossibleBeforeDispYn: Indicates if registration is possible before dispatch.
   *
   */

  @Override
  public Map<String, String> getParamsForFacility(String facilityId){
    Map<String, String> paramFacilityMap = new HashMap<>();
    Optional<RlParamForFacility> byFacilityId = rlParamForFacilityRepository.getByOperatingFacilityId(facilityId);

    if(byFacilityId.isPresent()){
      paramFacilityMap.put("regPossibleBeforeCollYn", byFacilityId.get().getRegPossibleBeforeCollYn());
      paramFacilityMap.put("regossibleBeforeDispYn", byFacilityId.get().getRegPossibleBeforeDispYn());
    }
    else{
      paramFacilityMap.put("regPossibleBeforeCollYn", null);
      paramFacilityMap.put("regossibleBeforeDispYn", null);
    }
    return paramFacilityMap;
  }

  public Map<String, String> getFacilityParamsAsMap(String orderedFacilityId, String lSpecimenNoLen) {
    List<String> result = rlParamForFacilityRepository.findParentFacilityIdAndSpecimenLength(lSpecimenNoLen, orderedFacilityId);
      return Map.of(
          "parentFacilityId", result.get(0),
          "specimenLength", result.get(1)
      );
  }

  public String checkParentFacilityExists(String parentFacilityId) {
    return rlParamForFacilityRepository.findParentFacilityIdExists(parentFacilityId);
  }
}
