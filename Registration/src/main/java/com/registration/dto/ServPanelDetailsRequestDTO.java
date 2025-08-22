package com.registration.dto;

import lombok.Data;
import java.util.Date;

@Data
public class ServPanelDetailsRequestDTO {
	private String facilityId;
	private String moduleId;
	private String key;
	private Integer keyLineNo;
	private String episodeType;
	private String patientId;
	private Integer episodeId;
	private Integer visitId;
	private Integer encounterId;
	private Integer acctSeqNo;
	private Date serviceDate;
	private String itemCode;
	private String servPanelInd;
	private String servPanelCode;
	private Integer servQty;
	private Double chargeBasedAmt;
	private String practStaffInd;
	private String practStaffId;
	private String exclInclActionInd;
	private String actionReasonCode;
	private String languageId;
}
