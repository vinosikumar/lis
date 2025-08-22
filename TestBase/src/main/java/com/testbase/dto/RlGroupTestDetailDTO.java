package com.testbase.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object (DTO) for RL_GROUP_TEST_DETAIL.
 * <p>
 * Used to transfer group test detail information between layers.
 * </p>
 */
@Data
public class RlGroupTestDetailDTO {

    private String groupTestCode;
    private String testCode;
    private String addedById;
    private String modifiedById;
    private Date addedDate;
    private Date modifiedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;

}

