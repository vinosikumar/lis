package com.result.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicePanelBillingRequestDTO {
    private String facilityId;
    private String moduleId;
    private String episodeType;
    private String patientId;
    private String episodeId;
    private String visitId;
    private Integer encounterId;
    private Integer acctSeqNo;
    private String servPanelInd;
    private String servPanelCode;
    private Date chargeDateTime;



    private String orderItem;
    private Integer servQty;
    private Double chargeAmt;
    private String overrideExclInclInd;
    private String languageId;
}
