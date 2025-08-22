package com.facility.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for UserFacility.
 */
@Data
public class UserFacilityDTO {
    private String applUserId;
    private String applUserName;
    private String facilityId;
    private String facilityName;
    private Date accessEffDateFrom;
    private Date accessEffDateTo;
    private String remarks;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;

}
