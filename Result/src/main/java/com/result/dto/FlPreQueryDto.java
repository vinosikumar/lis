package com.result.dto;

import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FlPreQueryDto {
    private String userId;
    private String facilityId;
    private String specimenOrUnitNo;
    private String sKeyOperation;
    private String languageId;
    private String unitSectionCode;
    private String sectionCode;
    private Long specimenNo;
    private String workGroupCode;
    private String siteCode;
    private String assignTo;
    private String patientId;
    private String categoryCode;
    private String categoryYear;
    private String categoryNumber;
    private String performSiteCode;
    private String callingFrom;
    private String appVersion;
    private String workStationNo;

}
