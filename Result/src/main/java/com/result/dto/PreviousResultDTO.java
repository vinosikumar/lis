package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class PreviousResultDTO {
    private String groupTestCode;
    private String testCode;
    private String numPrefix;
    private String numResult;
    private String commentResult;
    private String commentResultCode;
    private String failedInT;
    private String failedInD;
    private String failedInQ;
    private String failedInC;
    private String failedInS;
    private String pathStatus;
}
