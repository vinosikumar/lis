package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GraphPastNumericResultDTO {
    private String patientId;
    private String patientName;
    private String testCode;
    private String testCodeDescription;
    private String testUnitDescription;
    private String currentApplicationTestRangeLow;
    private String currentApplicationTestRangeHigh;
    private String ReportingTestRangeLow;
    private String ReportingTestRangeHigh;
}
