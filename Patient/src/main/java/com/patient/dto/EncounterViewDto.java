package com.patient.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class EncounterViewDto {

    private String facilityId;
    private String patientId;
    private Long episodeId;
    private Long visitId;
    private Long encounterId;
    private Date regnDateTime;
    private String encounterType;
    private String patientClass;
    private String sourceCode;
    private String vstAdmTypeCode;
    private String physicianCode;
}
