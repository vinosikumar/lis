package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlTextResultDTO {
	private String resultTextCode;
	private String resultTextDescription;
	private String operatingFacilityId;
	private String specimenNo;
	private String patientId;
	private String testCode;
	private String cancelRegisterYn;
	private String diagnosisYn;
	private String hideTextYn;
	private String groupTestCode;
	private Long serialNo;
    private String resultText;
}