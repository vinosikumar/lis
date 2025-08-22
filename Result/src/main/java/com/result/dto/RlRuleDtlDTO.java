package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlRuleDtlDTO{

    private String testCode;
    private String component;
    private String operator1;
    private String value;
    private String operator2;

}
