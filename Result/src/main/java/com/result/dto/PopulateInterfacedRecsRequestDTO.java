package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PopulateInterfacedRecsRequestDTO {
	private String transactionType;
	private String facilityId;
	private String episodeType;
	private String patientId;
	private Integer episodeId;
	private String visitId;
	private Integer encounterId;
	private Integer acctSeqNo;
	private Integer orderId;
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
	private Double chargeBasedAmt;
	private String physicianId;
	private Date chargeDateTime;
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
}
