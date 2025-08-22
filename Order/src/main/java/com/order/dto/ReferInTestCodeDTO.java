package com.order.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ReferInTestCodeDTO {

    private String operatingFacilityId;
    private String testCode;
    private Double leadTime;
    private String remarks1;
    private String remarks2;
    private String remarks3;
    private String remarks4;
    private String units;
    private String effStatus;
    private String referredTestYn;
    private String addedById;
    private String modifiedById;
    private Date addedDate;
    private Date modifiedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String testMethodCode;

}

