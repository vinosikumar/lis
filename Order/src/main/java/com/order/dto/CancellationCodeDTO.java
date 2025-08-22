package com.order.dto;


import lombok.Data;

import java.util.Date;

/**
 * DTO for CancellationCode entity.
 */
@Data
public class CancellationCodeDTO {

    private String cancelCode;
    private String longDesc;
    private String shortDesc;
    private String reasonForOrdDiscCanInd;
    private String addedById;
    private Date addedDate;
    private String modifiedById;
    private Date modifiedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String status;

}

