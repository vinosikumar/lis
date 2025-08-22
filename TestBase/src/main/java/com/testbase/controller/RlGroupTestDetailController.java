package com.testbase.controller;

import com.emlis.common.constant.CommonVariables;
import com.testbase.dto.RlGroupTestDetailDTO;
import com.testbase.service.RlGroupTestDetailService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing RL_GROUP_TEST_DETAIL.
 * Handles HTTP requests for creating, updating, retrieving, and deleting group test details.
 */
@RestController
@RequestMapping("/api/group-test-detail")
//@CrossOrigin(origins= {"*"}, maxAge = 4800, allowCredentials = "false" )
public class RlGroupTestDetailController {

    private final RlGroupTestDetailService rlGroupTestDetailService;

    /**
     * Constructor for RlGroupTestDetailController.
     *
     * @param rlGroupTestDetailService the service to handle RL_GROUP_TEST_DETAIL operations
     */
    public RlGroupTestDetailController(RlGroupTestDetailService rlGroupTestDetailService) {
        this.rlGroupTestDetailService = rlGroupTestDetailService;
    }

    /**
     * Creates a new group test detail.
     *
     * @param rlGroupTestDetailDTO the DTO containing group test detail information
     * @return the created group test detail
     */
    @PostMapping
    public RlGroupTestDetailDTO createGroupTestDetail(@RequestBody RlGroupTestDetailDTO rlGroupTestDetailDTO) {
        if(rlGroupTestDetailDTO.getAddedAtWsNo()==null || rlGroupTestDetailDTO.getModifiedAtWsNo() == null){
            rlGroupTestDetailDTO.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            rlGroupTestDetailDTO.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        return rlGroupTestDetailService.createGroupTestDetail(rlGroupTestDetailDTO);
    }

    /**
     * Updates an existing group test detail.
     *
     * @param rlGroupTestDetailDTO the DTO containing updated group test detail information
     * @return the updated group test detail
     */
    @PutMapping
    public RlGroupTestDetailDTO updateGroupTestDetail(@RequestBody RlGroupTestDetailDTO rlGroupTestDetailDTO) {

        if(rlGroupTestDetailDTO.getAddedAtWsNo()==null || rlGroupTestDetailDTO.getModifiedAtWsNo() == null){
            rlGroupTestDetailDTO.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
            rlGroupTestDetailDTO.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        return rlGroupTestDetailService.updateGroupTestDetail(rlGroupTestDetailDTO);
    }

    /**
     * Retrieves a specific group test detail by its code.
     *
     * @param groupTestCode the code of the group test detail to retrieve
     * @return the group test detail with the specified code
     */
    @GetMapping("/{groupTestCode}")
    public RlGroupTestDetailDTO getGroupTestDetail(@PathVariable String groupTestCode) {
        return rlGroupTestDetailService.getGroupTestDetailByGroupTestCode(groupTestCode);
    }

    /**
     * Retrieves all group test details.
     *
     * @return a list of all group test details
     */
    @GetMapping
    public List<RlGroupTestDetailDTO> getAllGroupTestDetails() {
        return rlGroupTestDetailService.getAllGroupTestDetails();
    }

    /**
     * Deletes a specific group test detail by its code.
     *
     * @param groupTestCode the code of the group test detail to delete
     */
    @DeleteMapping("/{groupTestCode}")
    public void deleteGroupTestDetail(@PathVariable String groupTestCode) {
        rlGroupTestDetailService.deleteGroupTestDetail(groupTestCode);
    }
}
