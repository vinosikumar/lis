package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultTextResponseDTO {
    private String resultText;
    private String shortDesc;
    private String cancerRegisterYn;
    private String status;
    private String diagnosisYn;
}
