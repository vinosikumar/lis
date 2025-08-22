package com.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class PopulateInterfacedRecsRequestDTO {
    private String transactionType;
    private String facilityId;
    private String episodeType;
    private String patientId;
    private Integer episodeId;
    private Integer visitId;
    private Integer encounterId;
    private Integer acctSeqNo;
    private String orderId;
    private Integer orderLineNum;
    private String subsModuleId;
    private String subsRegnNum;
    private Integer subsRegnLineNum;
    private String servPanelInd;
    private String servPanelCode;
    private String chargingStage;
    private String itemCode;
    private String itemDesc;
    private Integer servQty;
    private Integer chargeBasedAmt;
    private String physicianId;
    private LocalDateTime chargeDateTime;
    private Integer servedPanelQty;
    private String uomCode;
    private String practStaffInd;
    private String overriddenExclInclInd;
    private String actionReasonCode;
    private String user;
    private String wsNo;
    private String futureOrderYn = "N";
    private String futureOrderChargeLaterYn = "N";
    private String remarks;
    private String packageInd;
    private String dailyProcessChargeInd;
    private String bedTypeCode;
    private String tokenSeriesCode;
    private Integer tokenSerialNo;
    private String dispLocnCode;
    private String languageId;
    private String date;
}
