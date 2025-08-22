package com.order.dto;

import lombok.Data;

/**
 * DTO for transferring order history data.
 */
@Data
public class OrderHistoryDTO {

    private String orderId;
    private String orderTypeCode;
    private String patientId;
    private Long episodeId;
    private String sourceType;
    private String sourceCode;
    private String resultStatus;
    private Long episodeVisitNum;
    private String ordPractId;
    private String parentOrderId;
    private String canReason;
    private String patientClass;
    private Long encounterId;
    private String orderingFacilityId;
    private String performingFacilityId;
    private String contOrderInd;
    private String performingDeptlocType;
    private String performingDeptlocCode;
    private String performingPractId;
    private String priority;
    private String orderStatus;

}