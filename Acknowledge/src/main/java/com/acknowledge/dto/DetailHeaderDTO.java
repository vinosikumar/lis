package com.acknowledge.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class DetailHeaderDTO {
    private Long specimenNo;
    private String patientId;
    private String testCode;
    private String episodeType;
    private Date specRegdDateTime;
    private String orderId;
    private String urgentIndicator;
    private String sourceType;
    private String requestCheck;
    private String categoryCode;
    private String categoryYear;
    private String categoryNumber;
    private String sourceCode;
    private String orderTypeCode;
    private String cancelled;
    private Date specColltdDateTime;
    private String groupTestYn;
}