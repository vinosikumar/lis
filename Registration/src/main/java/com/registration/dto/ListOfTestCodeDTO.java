package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListOfTestCodeDTO {

    private String testCode;
    private Integer seqNo;
    private String patientMarkerYn;
    private String referredTestYn;
    private String snomedYn;

}
