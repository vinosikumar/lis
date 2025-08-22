package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicePanelDetailsResponsDTO {

	private String panelStr;
	private String chargeBasedYn;
	private Double totalAmount;
	private Double patientPayableAmount;
	private String exclInclInd;
	private String preAppYn;
	private Double patientPaidAmount;
	private String chargedYn;
	private String patientBilledYn;
	private String errorLevel;
	private String sysMessageId;
}
