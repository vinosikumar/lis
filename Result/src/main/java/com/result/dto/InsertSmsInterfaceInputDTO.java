package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsertSmsInterfaceInputDTO {
	private String notifiFreqForEnc;
	private String operatingFacilityId;
	private Long specimenNo;
	private String sectionCode;
	private String patientId;
	private String facilityId;
	private String orderTypeCode;
	private String orderId;
	private String testCode;
	private String criticalValueYn;
	private String numericResultYn;
	private String sourceType;
	private String sourceCode;
	private Long encounterId;
	private String wsNo;
	private String testUnits;
	private String patientName;
	private String userId;
}