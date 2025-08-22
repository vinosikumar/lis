package com.facility.service.impl;

import com.facility.dto.SiteLangDetailsDTO;
import com.facility.enums.NdLocAccessType;
import com.facility.exception.ResourceNotFoundException;
import com.facility.repository.FacilityRepository;
import com.facility.repository.RlSitesLangVwRepository;
import com.facility.repository.RlUserDeptSiteRepository;
import com.facility.repository.SmFacilityParamRepository;
import com.facility.service.FacilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Implementation of the UserFacilityService.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FacilityServiceImpl implements FacilityService {

    private final FacilityRepository facilityRepository;
    private final RlSitesLangVwRepository rlSitesLangVwRepository;
    private final RlUserDeptSiteRepository rlUserDeptSiteRepository;
    private final SmFacilityParamRepository smFacilityParamRepository;


    @Override
    public List<String> getFacilityIds(String respId, String applUserId) {
        return facilityRepository.findFacilityIdsByUserIdAndResponsibility(respId, applUserId);
    }

    /**
     * Procedure: get_site_description
     * Retrieves the description and status of a performance site based on various input parameters.
     * The method fetches details such as the long description and status for the specified facility,
     * language, and site code. If additional access types are specified, it updates the description
     * and status accordingly.
     *
     * @param facilityId      the unique identifier of the facility
     * @param languageId      the language identifier for fetching the site description
     * @param sectionCode     the section code associated with the performance site
     * @param performSiteCode the code for the performance site
     * @param ndLocAccessType the access type for the location (e.g., AS, SS)
     * @param userId          the unique identifier of the user
     * @return a {@link Map} containing the performance site description ("performSiteDescription")
     * and its status ("vStat")
     */
    @Override
    public Map<String, Object> getPerformSiteDescription(String facilityId, String languageId, String sectionCode, String performSiteCode, String ndLocAccessType, String userId) {
        log.debug("Entering into getPerformSiteDescription() Method with parameters: facilityId={}, languageId={}, sectionCode={}, performSiteCode={}, ndLocAccessType={}, userId={}",
            facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId);
        String performSiteDescription;
        SiteLangDetailsDTO siteLangDetails = rlSitesLangVwRepository.findSiteLangDetails(facilityId, performSiteCode, languageId);
        if (siteLangDetails == null) {
            log.warn("No site language details found for facilityId: {}, performSiteCode: {}, languageId: {}", facilityId, performSiteCode, languageId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No site language details found for the provided parameters.");
        }
        performSiteDescription = siteLangDetails.getLongDesc();
        String lStat = siteLangDetails.getStatus();
        if (ndLocAccessType.equals(NdLocAccessType.AS.getValue()) || ndLocAccessType.equals(NdLocAccessType.SS.getValue())) {
            SiteLangDetailsDTO descriptionAndStatus = rlUserDeptSiteRepository.findDescriptionAndStatus(facilityId, sectionCode, performSiteCode, languageId, userId);
            if (descriptionAndStatus == null) {
                log.warn("No description and status found for facilityId: {}, sectionCode: {}, performSiteCode: {}, languageId: {}, userId: {}", facilityId, sectionCode, performSiteCode, languageId, userId);
                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No description and status found for the provided parameters.");
            }

            performSiteDescription = descriptionAndStatus.getLongDesc();
            lStat = descriptionAndStatus.getStatus();
        }
        String vStat = lStat;
        Map<String, Object> resultMap = Map.of(
            "performSiteDescription", performSiteDescription,
            "vStat", vStat
        );
        log.debug("Returning from getPerformSiteDescription() with result map: {}", resultMap);
        return resultMap;
    }

    /**
     * Procedure: GET_ORDERED_FACILITY_NAME
     * Retrieves the name of a facility based on the provided facility ID.
     * This method queries the repository to fetch the name of the facility associated with the given
     * facility ID.
     *
     * @param facilityId the unique identifier of the facility
     * @return the name of the facility as a {@link String}
     */
    @Override
    public String getFacilityNameByFacilityId(String facilityId) {
        String facilityName = smFacilityParamRepository.getFacilityNameByFacilityId(facilityId);

        if (facilityName == null || facilityName.trim().isEmpty()) {
            log.warn("No facility name found for facilityId: {}", facilityId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No facility found for the provided facility ID.");
        }
        return facilityName;
    }

    /**
     * Retrieves the site language details for a given facility, site, and language.
     *
     * @param facilityId the ID of the facility
     * @param siteCode the code of the site
     * @param languageId the ID of the language
     * @return a string containing site language details for the given parameters
     */
    @Override
    public String getSiteLangDetails(String facilityId, String siteCode, String languageId) {
        System.out.printf("facilityId=%s, siteCode=%s, languageId=%s%n", facilityId, siteCode, languageId);
        String longDesc = null;
        Map<String,Object> siteLangDetailmap = rlSitesLangVwRepository.findSiteDescription(facilityId, siteCode, languageId);
        if(siteLangDetailmap != null) {
            longDesc = siteLangDetailmap.get("longDesc").toString() != null ? siteLangDetailmap.get("longDesc").toString() : "";
        }
        return longDesc;
    }
}
