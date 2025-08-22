package com.result.dto;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentDTO {

    private String facilityId;
    private String patientId;
    private String specimenNo;
    private String sectionCode;
    private String userId;
    private String inhibitAlertResponse;
    private String languageId;
    private String inhibitResponse;
    private String wsNo;

}
