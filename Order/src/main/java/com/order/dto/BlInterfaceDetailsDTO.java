package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlInterfaceDetailsDTO {
    private String longDesc;
    private String vPrefPhysicianId;
    private String vBillingTxn;
    private Integer vNdLineNum;
    private String ndOrderId;
    private String vRelexYn;
    private String episodeType;
    private String pBlInstalled;
    private String testCode;
    private String chgMode;
    private String linkedpatId;
    private String patientId;
    private Integer episodeNo;
    private Integer tfrVisitNo;
    private String facilityId;
    private String specRegDate;
    private String languageId;
    private String consultantCode;
    private String orderCatLog;
    private String specimenNo;
    private String sectionCode;
    private String catalogCode;
    private String user;
    private String wsNo;
    private String blEpisodeType;
    private String lTestCatalogCode;
    private String sourceCode;
    private Integer episodeId;
}