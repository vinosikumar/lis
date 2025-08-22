package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TextSnomedPairRequestDTO {
	private String patientId;
	private Long specimenNo;
	private String groupTestCode;
	private String testCode;
	private String facilityId;
	private String ndSectionCode;
	private String wsNo;
	private String currentUser;
}
