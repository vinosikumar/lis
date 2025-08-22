package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CRsTxtDTO {

    private String resultTextCode;
    private String resultText;
    private String cancerRegisterYn;
    private String diagnosisYn;

}