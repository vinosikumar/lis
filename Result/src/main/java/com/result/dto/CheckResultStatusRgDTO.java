package com.result.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckResultStatusRgDTO {

    private String specimenNo;
    private String patientId;
    private String groupTestCode;
    private String testCode;
    private String status;
    private String pathStatus;
    private String essential;
    private String mResultNull;

}
