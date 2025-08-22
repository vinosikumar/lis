package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReflexTestsRgDTO {

    private String specimenNo;
    private String patientId;
    private String testCode;
    private String ruleCode;
    private String vExistYn;

}
