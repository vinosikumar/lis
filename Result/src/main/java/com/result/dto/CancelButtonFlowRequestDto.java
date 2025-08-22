package com.result.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelButtonFlowRequestDto {
    private String facilityId;
    private String specimenNo;
    private String patientId;
    private String userId;
    private String sectionCode;
    private String callingForm;
    private String performSiteCode;
    private String workGroupCode;
    private String functionName;
    private String priority;
    private String languageId;
    private String wsNo;
}
