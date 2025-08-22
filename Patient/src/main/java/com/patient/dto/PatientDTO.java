package com.patient.dto;

import lombok.Data;

@Data
public class PatientDTO {

    private String patientId;
    private String patientName;
    private String patientGender;
    private String patientDOB;
    private String patientNationality;

}
