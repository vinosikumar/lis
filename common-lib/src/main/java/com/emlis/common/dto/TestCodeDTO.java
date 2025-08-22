package com.emlis.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TestCodeDTO {
    private String groupTestYn;
    private String patientMarkerYn;
    private Integer seqNo;
    private String referredTestYn;
    private String inhibitReportYn;
}
