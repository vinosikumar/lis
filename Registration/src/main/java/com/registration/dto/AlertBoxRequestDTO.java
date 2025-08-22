package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertBoxRequestDTO {
    private String patientId;
    private String episodeType;
    private String facilityId;
    private String languageId;
    private String episodeId;
    private String pBlInterfaced;
    private String pBlInstalled;
}