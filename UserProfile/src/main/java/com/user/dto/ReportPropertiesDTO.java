package com.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportPropertiesDTO {
    private String dfltReportMode;
    private String reportClass;
    private String reportTool;
    private String executableName;
    private String dfltFileFormat;
    private String executionMode;
    private String onlineReportYn;
    private String facilityBasedYn;
    private String transactionBasedYn;
    private String reportGroupId;
}
