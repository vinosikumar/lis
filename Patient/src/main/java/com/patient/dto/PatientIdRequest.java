package com.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PatientIdRequest {

    private String patSerGrpCode;
    private String siteOrFacilityId;
    private String altId1No;
    private String combinedRelLevelCode;
    private String sexInd;
}
