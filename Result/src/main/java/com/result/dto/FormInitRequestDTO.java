package com.result.dto;

import java.time.LocalDate;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FormInitRequestDTO {

    private String facilityId;
    private String functionId;
    private String languageId;
    private String episodeType;
    private String patientId;
    private LocalDate specRegDate;
    private int years;
    private int months;
    private int days;
    private Long episodeId;
    private Long visitTrf;
    private String sourceCode;
    private String sourceType;
}

