package com.registration.dto;

import lombok.Data;
import java.util.List;

@Data
public class PrintLabelRequestDTO {
    private String orderId;
    private String categoryCode;
    private String sectionCode;
    private String languageId;
    private String facilityId;
    private String wsNo;
    private String specimenNo;
    private String userId;
    private String sourceCode;
    private String sourceType;
    private List<TestCodesDTO> testCodes;
}
