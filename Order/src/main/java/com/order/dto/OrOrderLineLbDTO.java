package com.order.dto;

import lombok.Data;

import java.util.Date;

/**
 * DTO class for transferring data related to OR_ORDER_LINE_LB.
 */
@Data
public class OrOrderLineLbDTO {
    private String orderId;
    private Long orderLineNum;
    private String specimenType;
    private String collLabelGenRule;
    private Date collLabelGenDateTime;
    private String specimenCollect;
    private Date specimenCollectDateTime;
    private String specimenCollectedBy;
    private String specimenReqd;
    private String collReqd;
    private String specimenCollectRemarks;
    private String dispatchReqd;
    private String specimenDispatch;
    private Date specimenDispatchDateTime;
    private String specimenDispatchedBy;
    private String specimenDispatchMode;
    private String specimenDispatchRemarks;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
}

