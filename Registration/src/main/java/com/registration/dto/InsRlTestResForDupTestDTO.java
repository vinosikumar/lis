package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InsRlTestResForDupTestDTO {

    private String testCode;
    private Integer seqNo;
    private String patientMarkerYn;
    private String referredTestYn;
    private String snomedYn;

}
