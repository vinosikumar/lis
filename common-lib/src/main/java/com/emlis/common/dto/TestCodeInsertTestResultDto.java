package com.emlis.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCodeInsertTestResultDto {
    
    private String testCode;
    private Integer seqNo;
    private String patientMarkerYn;
    private String referredTestYn;
    
}