package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultOrganismDetailDTO {
	private String groupTestCode;
	private String testCode;
	private String specimenNo;
	private String patientId;
	private String antibioticCode;
	private String sensitivityInd;
}
