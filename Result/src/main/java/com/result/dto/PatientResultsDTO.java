package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientResultsDTO {
    private String specimenNo;
    private String patientId;
    private String patientName;
    private String gender;
    private String birthDate;
    private String sourceId;
    private String doctorId;
    private List<String> clinicalComments;
    private String clinicalCommentsSpecimenSite;
}