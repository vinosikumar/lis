package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCodesDTO {
    private String testCode;
    private String processDate;
    private String longDesc;
    private String groupTestYn;
    private String promptResultYn;
    private String resultNameText;
    private String errorWarningFlag;
    private String referredTestYn;
    private Integer seqNo;
    private String specimenTypeCode;
    private String numericResultYn;
    private String patientMarkerYn;
    private String status;
    private String reflexTestYn;
    private String detailblkNdStatus;
    private String systemDefinedYn;
    private String intervalTestYn;
    private String systemDefinedInd;
    private String aliquotLabelYn;
    private Integer noOfAliquotLabels;
    private String slideLabelYn;
    private Integer noOfSlideLabels;
    private String inhibitReportYn;
    private Integer orderLineNo;
    private String numericPrefix;
    private String numericResult;
}
