package com.facility.controller;

import com.emlis.common.constant.CommonVariables;
import com.facility.dto.SiteParamDTO;
import com.facility.service.SiteParamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing SiteParam.
 * <p>
 * This controller exposes RESTful endpoints for CRUD operations on the SiteParam entity.
 * It allows clients to create, update, delete, and retrieve SiteParam records.
 * </p>
 */
@RestController
@RequestMapping("/api/site-params")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class SiteParamController {

    private final SiteParamService siteParamService;

    /**
     * Constructor to initialize the SiteParamController with a SiteParamService.
     *
     * @param siteParamService the service used to manage SiteParam entities
     */
    public SiteParamController(SiteParamService siteParamService) {
        this.siteParamService = siteParamService;
    }

    /**
     * Creates a new SiteParam.
     * <p>
     * This endpoint accepts a SiteParamDTO object in the request body and uses the service
     * to create a new SiteParam record.
     * </p>
     *
     * @param siteParamDTO the SiteParamDTO to create
     * @return a ResponseEntity containing the created SiteParamDTO with a 201 Created status
     */
    @PostMapping
    public ResponseEntity<SiteParamDTO> createSiteParam(@RequestBody SiteParamDTO siteParamDTO) {

        if(siteParamDTO.getAddedAtWsNo()==null || siteParamDTO.getModifiedAtWsNo()==null){
            siteParamDTO.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            siteParamDTO.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        return new ResponseEntity<>(siteParamService.createSiteParam(siteParamDTO), HttpStatus.CREATED);
    }

    /**
     * Updates an existing SiteParam.
     * <p>
     * This endpoint accepts a SiteParamDTO object in the request body and uses the service
     * to update the existing SiteParam record.
     * </p>
     *
     * @param siteParamDTO the SiteParamDTO with updated details
     * @return a ResponseEntity containing the updated SiteParamDTO with a 200 OK status
     */
    @PutMapping
    public ResponseEntity<SiteParamDTO> updateSiteParam(@RequestBody SiteParamDTO siteParamDTO) {
        if(siteParamDTO.getAddedAtWsNo()==null || siteParamDTO.getModifiedAtWsNo()==null){
            siteParamDTO.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            siteParamDTO.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        return new ResponseEntity<>(siteParamService.updateSiteParam(siteParamDTO), HttpStatus.OK);
    }

    /**
     * Deletes a SiteParam by its siteId.
     * <p>
     * This endpoint deletes the SiteParam record associated with the specified siteId.
     * If the SiteParam exists, it will be deleted, and a 204 No Content status is returned.
     * </p>
     *
     * @param siteId the unique identifier of the SiteParam to delete
     * @return a ResponseEntity with a 204 No Content status if the deletion is successful
     */
    @DeleteMapping("/{siteId}")
    public ResponseEntity<Void> deleteSiteParam(@PathVariable String siteId) {
        siteParamService.deleteSiteParam(siteId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Retrieves a SiteParam by its siteId.
     * <p>
     * This endpoint retrieves the SiteParam record associated with the specified siteId.
     * If the SiteParam exists, it will return the details in a SiteParamDTO.
     * </p>
     *
     * @param siteId the unique identifier of the SiteParam to retrieve
     * @return a ResponseEntity containing the SiteParamDTO with a 200 OK status
     */
    @GetMapping("/{siteId}")
    public ResponseEntity<SiteParamDTO> getSiteParam(@PathVariable String siteId) {
        return new ResponseEntity<>(siteParamService.getSiteParamById(siteId), HttpStatus.OK);
    }

    /**
     * Retrieves all SiteParam records.
     * <p>
     * This endpoint retrieves a list of all SiteParam records.
     * </p>
     *
     * @return a ResponseEntity containing a list of SiteParamDTOs with a 200 OK status
     */
    @GetMapping
    public ResponseEntity<List<SiteParamDTO>> getAllSiteParams() {
        return new ResponseEntity<>(siteParamService.getAllSiteParams(), HttpStatus.OK);
    }

    @GetMapping("newAgeSexRange")
    public ResponseEntity<Integer> getNewAgeSexRange() {
        return new ResponseEntity<>(siteParamService.getNewAgeSexRangeFun(), HttpStatus.OK);
    }
    @GetMapping("criticalValueCheck")
    public ResponseEntity<String> getCriticalValueCheck() {
        return new ResponseEntity<>(siteParamService.getCriticalValueCheck(), HttpStatus.OK);
    }
}
