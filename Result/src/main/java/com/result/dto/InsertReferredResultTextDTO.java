package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsertReferredResultTextDTO {
	private Long specimenNo;
	private String patientId;
	private String groupTestCode;
	private String testCode;
	private String facilityId;
	private String sectionCode;
	private String wsNo;
	private String userId;
    private RlTextResultDTO rlTextResultDTO;

}
