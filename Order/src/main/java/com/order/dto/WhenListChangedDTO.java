package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WhenListChangedDTO {
    private String episodeType;
    private String orderId;
    private String sourceType;
    private String facilityId;
    private String patientId;
    private String visitId;
    private String specimenNo;
    private String applicationVersion;
    private String sectionCode;
    private String userId;
    private String ndLocAccessType;
    private String languageId;
    private String episodeId;
    private String workStationNo;
}
