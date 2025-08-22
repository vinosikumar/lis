package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidateItemRequestDto {
    private String orderTypeCode;
    private String facilityId;
    private String specimenNo;
    private String languageId;
    private String episodeType;
    private String patientId;
    private String episodeId;
    private String countryCode;
    private String ndHmcYn;
    private int count;
    private String ndRefdUpYn;
    private String ndBtBdIndicator;
}