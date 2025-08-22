package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientMarkersDTO {
    private String patientId;
    private String patientName;
    private String gender;
    private String testCode;
    private String description;
    private String numResult;
    private String commentResult;
}