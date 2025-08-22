package com.patient.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for MP_COUNTRY_LANG_VW.
 */
@Data
public class PatientCountryAndLanguageDTO {
    private String countryCode;
    private String languageId;
    private Long orderBy;
    private String longName;
    private String shortName;
    private String longDesc;
    private Date effectiveDateFrom;
    private Date effectiveDateTo;
    private String effectiveStatus;
}

