package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServicePanelDetailsRequestDTO {
    private String facilityId;
    private String moduleId;
    private String key;
    private Integer keyLineNo;
    private String episodeType;
    private String patientId;
    private String episodeId;
    private String visitId;
    private Integer encounterId;
    private Integer acctSeqNo;
    private Date serviceDate;
    private String itemCode;
    private String servPanelInd;
    private String servPanelCode;
    private Integer servQty;
    private Integer chargeBasedAmt;
    private String practStaffInd;
    private String practStaffId;
    private String exclInclActionInd;
    private String actionReasonCode;
    private String languageId;
}
