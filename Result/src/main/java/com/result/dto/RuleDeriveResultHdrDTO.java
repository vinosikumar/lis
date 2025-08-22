package com.result.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RuleDeriveResultHdrDTO {
    private String deriveCode;
    private String deriveTestCode;
    private String deriveTestValue;
    private String component;
    private String numericPrefix;
    private Long deriveSeqNo;

}
