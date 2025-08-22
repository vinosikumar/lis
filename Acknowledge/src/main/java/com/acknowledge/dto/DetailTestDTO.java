package com.acknowledge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;


@Data
@AllArgsConstructor
public class DetailTestDTO {
    private String patientId;
    private Long specimenNo;
    private String testCode;
    private String groupTestYn;
    private String resultStatus;
    private String numericResult;
    private String numericPrefix;
    private String addedById;
    private Date addedDate;
    private String modifiedById;
    private Date modifiedDate;
    private String patientMarkerYn;
    private String cancelledYn;
    private String referredTestYn;
    private String includeSuspendTestYn;
    private String systemDefinedYn;
    private String systemDefinedInd;
    private String snomedYn;
    private String donorSpecimenYn;


}
