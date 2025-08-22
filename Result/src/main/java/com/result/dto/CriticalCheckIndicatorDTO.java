package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class CriticalCheckIndicatorDTO {
    private String specimenNo;
    private String languageId;
    private String userId;
    private String testCode;
    private String groupTestCode;
    private String numericResult;
    private String numericPrefix;
    private String facilityId;
    private String patientId;
}
