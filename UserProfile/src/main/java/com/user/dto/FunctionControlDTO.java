package com.user.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for SM_FUNCTION_CONTROL.
 * <p>
 * This DTO is used for transferring SM_FUNCTION_CONTROL data between layers.
 * </p>
 */
@Data
public class FunctionControlDTO {

    private String siteId;
    private String moduleId;
    private String functionalityId;
    private String functionalityDesc;
    private String key1;
    private String value1;
    private String key2;
    private String value2;
    private String key3;
    private String value3;
    private String key4;
    private String value4;
    private String key5;
    private String value5;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;

}