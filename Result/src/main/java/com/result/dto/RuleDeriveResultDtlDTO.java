package com.result.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RuleDeriveResultDtlDTO {
    private String testCode;
    private String component;
    private Long seqNo;
    private String operator1;
    private String value;
    private String numericPrefix;
}
