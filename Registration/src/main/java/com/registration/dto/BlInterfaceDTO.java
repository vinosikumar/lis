package com.registration.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class BlInterfaceDTO {

    private String facilityId;
    private String episodeType;
    private String patientId;
    private Integer episodeId;
    private Integer visitId;
    private String orderId;
    private String moduleId;
    private String specimenNo;
    private String userId;
    private String workStationNo;
    private String pBlInterfaced;
    private String chargePostMode;
    private String sourceCode;
    private String linkedPatientId;

}
