package com.registration.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SpecimenDetailsDTO {

    private Long nextSpecimenNo;  // COALESCE result could be null or Integer
    private String labelGenDirectRegn;
    private String sectionCode;
    private Integer specimenPrefix;
}
