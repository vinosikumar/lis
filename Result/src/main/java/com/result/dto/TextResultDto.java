package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TextResultDto {
    private String resultFileId;
    private String templateName;
    private String testCode;
    private String groupTestCode;
    private Integer serialNo;
}
