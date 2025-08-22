package com.facility.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Data Transfer Object for RespFacility.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespFacilityDTO {

    private String respId;
    private String respName;
    private String facilityId;
    private String facilityName;
    private String remarks;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String currDb;
}
