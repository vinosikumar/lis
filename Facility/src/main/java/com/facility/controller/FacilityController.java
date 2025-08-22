package com.facility.controller;

import com.facility.exception.ResourceNotFoundException;
import com.facility.service.FacilityService;
import com.facility.service.RlParamForFacilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/facility")
@RequiredArgsConstructor
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@Slf4j
public class FacilityController {

    private final RlParamForFacilityService rlParamForFacilityService;
    private final FacilityService facilityService;

    /**
     * Retrieves the parameters associated with a specific facility.
     * <p>
     * This method handles GET requests to the endpoint "/{facilityId}" and returns a map containing
     * the parameters for the given facility identified by the provided facility ID.
     *
     * @param facilityId the unique identifier of the facility
     * @return a {@link Map<String, String>} containing the parameters associated with the specified facility
     */
    @GetMapping("/{facilityId}")
    public Map<String, String> getParamsFromFacility(@PathVariable String facilityId) {
        log.debug("Fetching parameters for facilityId: {}", facilityId);

        if (facilityId == null || facilityId.isBlank()) {
            log.warn("facility ID is missing in the request.");
            throw new IllegalArgumentException("facility ID is required.");
        }

        Map<String, String> params = rlParamForFacilityService.getParamsForFacility(facilityId);
        if (params == null || params.isEmpty()) {
            log.warn("No parameters found for facilityId: {}", facilityId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "No parameters found for facilityId");
        }

        log.debug("Successfully retrieved parameters for facilityId: {}", facilityId);
        return params;
    }


    /**
     * Retrieves the description of a perform site based on multiple input parameters.
     * <p>
     * This method handles GET requests to the endpoint "/{facilityId}/{languageId}/{sectionCode}/{performSiteCode}/{ndLocAccessType}/{userId}"
     * and returns a map containing the perform site description based on the provided values.
     *
     * @param facilityId      the unique identifier of the facility
     * @param languageId      the identifier of the language
     * @param sectionCode     the section code for the perform site
     * @param performSiteCode the unique identifier of the perform site
     * @param ndLocAccessType the access type for the location
     * @param userId          the unique identifier of the user
     * @return a {@link Map<String, Object>} containing the perform site description and related data
     */
    @GetMapping("/{facilityId}/{languageId}/{sectionCode}/{performSiteCode}/{ndLocAccessType}/{userId}")
    public Map<String, Object> getPerformSiteDescription(
        @PathVariable("facilityId") String facilityId,
        @PathVariable("languageId") String languageId,
        @PathVariable("sectionCode") String sectionCode,
        @PathVariable("performSiteCode") String performSiteCode,
        @PathVariable("ndLocAccessType") String ndLocAccessType,
        @PathVariable("userId") String userId) {

        // Validate input parameters
        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.warn("Invalid facility ID: {}", facilityId);
            throw new IllegalArgumentException("Facility ID must not be null or empty.");
        }
        if (languageId == null || languageId.trim().isEmpty()) {
            log.warn("Invalid language ID: {}", languageId);
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }
        if (sectionCode == null || sectionCode.trim().isEmpty()) {
            log.warn("Invalid section code: {}", sectionCode);
            throw new IllegalArgumentException("Section code must not be null or empty.");
        }
        if (performSiteCode == null || performSiteCode.trim().isEmpty()) {
            log.warn("Invalid perform site code: {}", performSiteCode);
            throw new IllegalArgumentException("Perform site code must not be null or empty.");
        }
        if (ndLocAccessType == null || ndLocAccessType.trim().isEmpty()) {
            log.warn("Invalid ND location access type: {}", ndLocAccessType);
            throw new IllegalArgumentException("ND location access type must not be null or empty.");
        }
        if (userId == null || userId.trim().isEmpty()) {
            log.warn("Invalid user ID: {}", userId);
            throw new IllegalArgumentException("User ID must not be null or empty.");
        }

        log.debug("Fetching perform site description for facilityId: {}, languageId: {}, sectionCode: {}, " +
                "performSiteCode: {}, ndLocAccessType: {}, userId: {}",
            facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId);

        // Fetch the result
        Map<String, Object> result = facilityService.getPerformSiteDescription(facilityId, languageId, sectionCode, performSiteCode, ndLocAccessType, userId);

        // Validate the response
        if (result == null || result.isEmpty()) {
            log.warn("No perform site description found for facilityId: {}", facilityId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),"No perform site description found for the provided parameters.");
        }

        return result;
    }


    /**
     * Retrieves the name of a facility based on its ID.
     * <p>
     * This method handles GET requests to the endpoint "/facility-name/{facilityId}" and
     * returns the name of the facility associated with the provided facility ID.
     *
     * @param facilityId the unique identifier of the facility whose name is to be retrieved
     * @return the name of the facility as a {@link String}
     */
    @GetMapping("/facility-name/{facilityId}")
    public String getFacilityNameByFacilityId(@PathVariable("facilityId") String facilityId) {
        // Validate input
        if (facilityId == null || facilityId.trim().isEmpty()) {
            log.warn("Invalid facility ID: {}", facilityId);
            throw new IllegalArgumentException("Facility ID must not be null or empty.");
        }

        log.debug("Fetching facility name for facilityId: {}", facilityId);

        // Fetch the result from the service
        String facilityName = facilityService.getFacilityNameByFacilityId(facilityId);

        // Check if the result is null or empty
        if (facilityName == null || facilityName.trim().isEmpty()) {
            log.warn("No facility name found for facilityId: {}", facilityId);
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(),"Facility name not found for the given facility ID.");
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
    @GetMapping("/getPerformSiteDesc/{facilityId}/{siteCode}/{languageId}")
    public String getSiteLangDetails(
        @PathVariable String facilityId,
        @PathVariable String siteCode,
        @PathVariable String languageId) {
        return facilityService.getSiteLangDetails(facilityId, siteCode, languageId);
    }
}
