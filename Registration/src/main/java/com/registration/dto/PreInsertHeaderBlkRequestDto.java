package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PreInsertHeaderBlkRequestDto {

    private String appVersion;
    private String specimenNo;
    private String facilityId;
    private String orderId;
    private String episodeType;
    private String referralCode;
    private String specTypeCode;
    private String languageId;
    private String userId;
    private String orderTypeCode;
    private String urgencyIndicator;
    private String consultantCode;
    private String assignTo;
    private String wsNo;
    private String patientId;
    private String performSiteCode;
    private String sectionCode;
    private String ndLocAccessType;
    private String orderComment;
    private int pNextTransSeqNo;
    private String ndSpecNoNullYn;
    private String requestCheckFlag;
}

