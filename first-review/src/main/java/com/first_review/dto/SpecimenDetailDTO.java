package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecimenDetailDTO {

    private String patientId;
    private Long specimenNo;
    private String facilityId;
    private String sectionCode;
    private String userId;
    private String performSiteCode;
    private String sourceCode;
    private Date regDateTime;
    private String status;
    private String episodeType;
    private String reqCommCode1;
    private String reqCommCode2;
    private String reqCommCode3;
    private String reqCommDesc1;
    private String reqCommDesc2;
    private String reqCommDesc3;
    private String orderId;
    private String orderTypeCode;
    private String cancelled;
    private String categoryCode;
    private String categoryNumber;
    private String categoryYear;
}
