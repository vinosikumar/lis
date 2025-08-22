package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClinicalHistoryTabDTO {

    private String clinicalText;
    private String clinicalTextCode;
    private Integer serialNo;
}
