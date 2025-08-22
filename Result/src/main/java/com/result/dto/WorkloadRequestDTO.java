package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkloadRequestDTO {
    private String groupTestCode;
    private String testCode;
    private String remarkCode;
    private String remarkText;
    private String previousNumericPrefix;
    private String previousNumericResult;
    private String numericPrefix;
    private String numericResult;
    private String resultCommentCode1;
    private String resultCommentDesc1;
    private Long workCount;
}